package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.model.CompilerLanguage
import com.example.model.LanguageQuickSample
import com.example.network.CodeExecutionResult
import com.example.network.CompilerHealthSnapshot
import com.example.network.InteractiveExecutionPhase
import com.example.network.InteractiveSessionState
import com.example.network.InteractiveStdinSessionRunner
import com.example.network.Judge0ApiError
import com.example.network.Judge0CompilerClient
import com.example.network.Judge0CompilerService
import com.example.network.Judge0Config
import com.example.network.ResolvedJudge0Language
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class Judge0RunHistoryEntry(
  val id: String = UUID.randomUUID().toString(),
  val language: CompilerLanguage,
  val snippetTitle: String,
  val code: String,
  val stdin: String,
  val result: CodeExecutionResult,
  val timestampMillis: Long = System.currentTimeMillis()
)

data class Judge0PlaygroundUiState(
  val selectedLanguage: CompilerLanguage = CompilerLanguage.PYTHON,
  val supportedLanguages: Map<CompilerLanguage, ResolvedJudge0Language> = defaultLanguageCatalog(),
  val isSyncingLanguages: Boolean = false,
  val isCheckingHealth: Boolean = false,
  val languageSyncMessage: String? = null,
  val code: String = CompilerLanguage.PYTHON.starterCode,
  val stdin: String = CompilerLanguage.PYTHON.sampleStdin,
  val activePresetTitle: String = "Starter",
  val isExecuting: Boolean = false,
  val lastResult: CodeExecutionResult? = null,
  val validationError: String? = null,
  val latestApiError: Judge0ApiError? = null,
  val healthSnapshot: CompilerHealthSnapshot = CompilerHealthSnapshot(),
  val runHistory: List<Judge0RunHistoryEntry> = emptyList(),
  val endpointLabel: String = resolveEndpointLabel(),
  val interactiveSession: InteractiveSessionState = InteractiveSessionState()
) {
  val activeRuntime: ResolvedJudge0Language
    get() = supportedLanguages[selectedLanguage] ?: ResolvedJudge0Language(
      language = selectedLanguage,
      judge0Id = selectedLanguage.defaultJudge0Id,
      compilerVersionName = selectedLanguage.defaultCompilerVersion
    )

  companion object {
    fun defaultLanguageCatalog(): Map<CompilerLanguage, ResolvedJudge0Language> {
      return CompilerLanguage.entries.associateWith { lang ->
        ResolvedJudge0Language(
          language = lang,
          judge0Id = lang.defaultJudge0Id,
          compilerVersionName = lang.defaultCompilerVersion
        )
      }
    }

    fun resolveEndpointLabel(): String {
      val cfg = Judge0Config.fromEnvironment()
      return when {
        cfg.isPublicCeEndpoint -> "Judge0 CE Primary (ce.judge0.com)"
        cfg.isRapidApiEndpoint && cfg.apiKey.isBlank() -> "Judge0 CE Fallback"
        cfg.isRapidApiEndpoint -> "Judge0 RapidAPI"
        else -> cfg.baseUrl.removePrefix("https://").removePrefix("http://").trimEnd('/')
      }
    }
  }
}

class Judge0PlaygroundViewModel(
  private val codeExecutor: suspend (CompilerLanguage, String, String) -> CodeExecutionResult,
  private val languagesFetcher: suspend (Boolean) -> Result<Map<CompilerLanguage, ResolvedJudge0Language>>,
  private val observeApiErrors: Boolean = true,
  private val healthChecker: suspend (Boolean) -> CompilerHealthSnapshot = { force ->
    Judge0CompilerService.checkServerHealth(forceRefresh = force)
  }
) : ViewModel() {

  constructor() : this(
    codeExecutor = { language, code, stdin ->
      Judge0CompilerService.executeProgram(language = language, code = code, stdin = stdin)
    },
    languagesFetcher = { forceRefresh ->
      Judge0CompilerService.fetchSupportedLanguages(forceRefresh = forceRefresh)
    },
    observeApiErrors = true
  )

  private val _uiState = MutableStateFlow(Judge0PlaygroundUiState())
  val uiState: StateFlow<Judge0PlaygroundUiState> = _uiState.asStateFlow()

  init {
    if (observeApiErrors) {
      viewModelScope.launch {
        Judge0CompilerService.latestApiErrorFlow.collect { apiError ->
          _uiState.update { it.copy(latestApiError = apiError) }
        }
      }
      viewModelScope.launch {
        Judge0CompilerService.healthStateFlow.collect { snapshot ->
          _uiState.update { it.copy(healthSnapshot = snapshot) }
        }
      }
    }
  }

  fun selectLanguage(language: CompilerLanguage) {
    val current = _uiState.value
    if (current.selectedLanguage == language) return

    val matchesKnownTemplate = current.code.isBlank() ||
      CompilerLanguage.entries.any { lang ->
        current.code == lang.starterCode ||
          lang.quickSamples().any { sample -> sample.code == current.code }
      }

    val nextCode = if (matchesKnownTemplate) language.starterCode else current.code
    val nextStdin = if (matchesKnownTemplate) language.sampleStdin else current.stdin
    val nextPresetTitle = if (matchesKnownTemplate) "Starter" else "Custom Snippet"

    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        selectedLanguage = language,
        code = nextCode,
        stdin = nextStdin,
        activePresetTitle = nextPresetTitle,
        validationError = null,
        latestApiError = null,
        lastResult = null,
        interactiveSession = InteractiveSessionState()
      )
    }
  }

  fun applyPreset(sample: LanguageQuickSample) {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        code = sample.code,
        stdin = sample.stdin,
        activePresetTitle = sample.title,
        validationError = null,
        latestApiError = null,
        lastResult = null,
        interactiveSession = InteractiveSessionState()
      )
    }
  }

  fun updateCode(newCode: String) {
    _uiState.update {
      it.copy(
        code = newCode,
        validationError = null
      )
    }
  }

  fun updateStdin(newStdin: String) {
    _uiState.update { it.copy(stdin = newStdin) }
  }

  fun clearCode() {
    _uiState.update {
      it.copy(
        code = "",
        activePresetTitle = "Custom Snippet",
        validationError = null,
        interactiveSession = InteractiveSessionState()
      )
    }
  }

  fun resetToStarter() {
    val lang = _uiState.value.selectedLanguage
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        code = lang.starterCode,
        stdin = lang.sampleStdin,
        activePresetTitle = "Starter",
        validationError = null,
        latestApiError = null,
        lastResult = null,
        interactiveSession = InteractiveSessionState()
      )
    }
  }

  fun clearOutput() {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        lastResult = null,
        validationError = null,
        latestApiError = null,
        interactiveSession = InteractiveSessionState()
      )
    }
  }

  fun dismissApiError() {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update { it.copy(latestApiError = null) }
  }

  fun dismissSyncMessage() {
    _uiState.update { it.copy(languageSyncMessage = null) }
  }

  fun checkServerHealth(forceRefresh: Boolean = true) {
    if (_uiState.value.isCheckingHealth) return
    _uiState.update { it.copy(isCheckingHealth = true) }

    viewModelScope.launch(Dispatchers.IO) {
      try {
        val snapshot = healthChecker(forceRefresh)
        _uiState.update {
          it.copy(
            isCheckingHealth = false,
            healthSnapshot = snapshot
          )
        }
      } catch (e: CancellationException) {
        _uiState.update { it.copy(isCheckingHealth = false) }
        throw e
      } catch (t: Throwable) {
        _uiState.update {
          it.copy(
            isCheckingHealth = false,
            languageSyncMessage = "Health check failed: ${t.message ?: t.javaClass.simpleName}"
          )
        }
      }
    }
  }

  fun syncSupportedLanguages() {
    if (_uiState.value.isSyncingLanguages) return

    _uiState.update {
      it.copy(
        isSyncingLanguages = true,
        isCheckingHealth = true,
        languageSyncMessage = "Checking primary & backup compiler runtimes..."
      )
    }

    viewModelScope.launch(Dispatchers.IO) {
      try {
        val fetchResult = languagesFetcher(true)
        val snapshot = runCatching { healthChecker(true) }.getOrNull()
        fetchResult.fold(
          onSuccess = { resolvedMap ->
            val merged = _uiState.value.supportedLanguages.toMutableMap()
            merged.putAll(resolvedMap)
            _uiState.update {
              it.copy(
                supportedLanguages = merged,
                isSyncingLanguages = false,
                isCheckingHealth = false,
                healthSnapshot = snapshot ?: it.healthSnapshot,
                languageSyncMessage = "Synced ${resolvedMap.size} runtimes • Status: ${(snapshot ?: it.healthSnapshot).status.displayLabel}"
              )
            }
          },
          onFailure = { error ->
            val currentSnapshot = snapshot ?: _uiState.value.healthSnapshot
            val backupNote = if (currentSnapshot.backupAvailable == true) {
              " • ${currentSnapshot.backupName} auto-failover ready"
            } else {
              ""
            }
            _uiState.update {
              it.copy(
                isSyncingLanguages = false,
                isCheckingHealth = false,
                healthSnapshot = currentSnapshot,
                languageSyncMessage = "Primary sync failed (${error.message ?: "unreachable"})$backupNote"
              )
            }
          }
        )
      } catch (e: CancellationException) {
        _uiState.update { it.copy(isSyncingLanguages = false, isCheckingHealth = false) }
        throw e
      } catch (t: Throwable) {
        _uiState.update {
          it.copy(
            isSyncingLanguages = false,
            isCheckingHealth = false,
            languageSyncMessage = "Runtime sync failed: ${t.message ?: "Unexpected error"}"
          )
        }
      }
    }
  }

  fun runSnippet() {
    val snapshot = _uiState.value
    if (snapshot.isExecuting) return

    if (snapshot.code.isBlank()) {
      _uiState.update {
        it.copy(
          validationError = "Source code cannot be empty. Write or select a ${snapshot.selectedLanguage.displayName} snippet before running.",
          lastResult = null,
          interactiveSession = InteractiveSessionState(
            phase = InteractiveExecutionPhase.ERROR,
            errorDetail = "Source code cannot be empty.",
            statusSummary = "Validation Error"
          )
        )
      }
      return
    }

    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        isExecuting = true,
        validationError = null,
        latestApiError = null,
        interactiveSession = InteractiveSessionState(
          phase = InteractiveExecutionPhase.RUNNING,
          isRunning = true,
          statusSummary = "Executing ${snapshot.selectedLanguage.displayName}..."
        )
      )
    }

    viewModelScope.launch(Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.startSession(
          language = snapshot.selectedLanguage,
          rawCode = snapshot.code,
          preFilledBatchStdin = snapshot.stdin,
          executor = codeExecutor
        )
        applySessionResult(snapshot, session)
      } catch (e: CancellationException) {
        _uiState.update {
          it.copy(
            isExecuting = false,
            interactiveSession = it.interactiveSession.copy(isRunning = false)
          )
        }
        throw e
      } catch (t: Throwable) {
        handleExecutionFailure(snapshot, t)
      }
    }
  }

  fun submitInteractiveInput(inputLine: String) {
    val snapshot = _uiState.value
    if (snapshot.isExecuting || !snapshot.interactiveSession.isWaitingForInput) return

    _uiState.update {
      it.copy(
        isExecuting = true,
        validationError = null,
        interactiveSession = snapshot.interactiveSession.copy(
          phase = InteractiveExecutionPhase.RUNNING,
          isRunning = true,
          statusSummary = "Sending input #${snapshot.interactiveSession.pendingInputIndex}..."
        )
      )
    }

    viewModelScope.launch(Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.submitInput(
          language = snapshot.selectedLanguage,
          rawCode = snapshot.code,
          currentSession = snapshot.interactiveSession,
          userInput = inputLine,
          executor = codeExecutor
        )
        applySessionResult(snapshot, session)
      } catch (e: CancellationException) {
        _uiState.update {
          it.copy(
            isExecuting = false,
            interactiveSession = it.interactiveSession.copy(isRunning = false)
          )
        }
        throw e
      } catch (t: Throwable) {
        handleExecutionFailure(snapshot, t)
      }
    }
  }

  fun sendInteractiveEof() {
    val snapshot = _uiState.value
    if (snapshot.isExecuting || !snapshot.interactiveSession.isWaitingForInput) return

    _uiState.update {
      it.copy(
        isExecuting = true,
        interactiveSession = snapshot.interactiveSession.copy(
          phase = InteractiveExecutionPhase.RUNNING,
          isRunning = true,
          statusSummary = "Sending EOF..."
        )
      )
    }

    viewModelScope.launch(Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.finishWithEof(
          language = snapshot.selectedLanguage,
          rawCode = snapshot.code,
          currentSession = snapshot.interactiveSession,
          executor = codeExecutor
        )
        applySessionResult(snapshot, session)
      } catch (e: CancellationException) {
        _uiState.update {
          it.copy(
            isExecuting = false,
            interactiveSession = it.interactiveSession.copy(isRunning = false)
          )
        }
        throw e
      } catch (t: Throwable) {
        handleExecutionFailure(snapshot, t)
      }
    }
  }

  private fun applySessionResult(
    snapshot: Judge0PlaygroundUiState,
    session: InteractiveSessionState
  ) {
    val rawResult = session.lastResult
    val safeResult = rawResult?.copy(
      output = Judge0CompilerClient.capConsoleText(rawResult.output),
      compilerError = Judge0CompilerClient.capConsoleText(
        rawResult.compilerError,
        maxChars = Judge0CompilerClient.MAX_DISPLAY_ERROR_CHARS,
        maxLines = Judge0CompilerClient.MAX_DISPLAY_ERROR_LINES
      ),
      runtimeError = Judge0CompilerClient.capConsoleText(
        rawResult.runtimeError,
        maxChars = Judge0CompilerClient.MAX_DISPLAY_ERROR_CHARS,
        maxLines = Judge0CompilerClient.MAX_DISPLAY_ERROR_LINES
      )
    )

    if (session.phase == InteractiveExecutionPhase.WAITING_FOR_INPUT) {
      _uiState.update { current ->
        current.copy(
          isExecuting = false,
          lastResult = safeResult,
          interactiveSession = session
        )
      }
      return
    }

    val entry = safeResult?.let {
      Judge0RunHistoryEntry(
        language = snapshot.selectedLanguage,
        snippetTitle = snapshot.activePresetTitle,
        code = snapshot.code,
        stdin = snapshot.stdin.ifBlank { session.combinedStdin.trimEnd('\n') },
        result = it
      )
    }

    _uiState.update { current ->
      val updatedHistory = if (entry != null) {
        (listOf(entry) + current.runHistory)
          .take(MAX_RUN_HISTORY_ENTRIES)
          .mapIndexed { index, historyEntry ->
            if (index < MAX_HISTORY_ENTRIES_WITH_PLOTS) {
              historyEntry
            } else {
              historyEntry.copy(
                result = historyEntry.result.copy(
                  output = Judge0CompilerClient.capConsoleText(
                    historyEntry.result.output,
                    maxChars = HISTORY_ENTRY_TEXT_CAP_CHARS,
                    maxLines = 160
                  ),
                  generatedPlots = emptyList(),
                  plotlyCharts = emptyList(),
                  dataTables = emptyList()
                )
              )
            }
          }
      } else {
        current.runHistory
      }
      current.copy(
        isExecuting = false,
        lastResult = safeResult,
        interactiveSession = session,
        runHistory = updatedHistory
      )
    }
  }

  private fun handleExecutionFailure(snapshot: Judge0PlaygroundUiState, t: Throwable) {
    val msg = t.message?.takeIf { it.isNotBlank() }
      ?: "Program execution failed unexpectedly (${t::class.java.simpleName})."
    val failureResult = CodeExecutionResult(
      success = false,
      language = snapshot.selectedLanguage,
      compilerVersion = snapshot.activeRuntime.compilerVersionName,
      statusDescription = "Execution Error",
      friendlyErrorHeadline = com.example.network.Judge0ErrorHelper.FRIENDLY_RUNTIME_ERROR,
      runtimeError = msg
    )
    _uiState.update { current ->
      current.copy(
        isExecuting = false,
        lastResult = failureResult,
        interactiveSession = current.interactiveSession.copy(
          phase = InteractiveExecutionPhase.ERROR,
          isRunning = false,
          errorDetail = msg,
          statusSummary = "Execution Error",
          lastResult = failureResult
        )
      )
    }
  }

  fun restoreFromHistory(entry: Judge0RunHistoryEntry) {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        selectedLanguage = entry.language,
        code = entry.code,
        stdin = entry.stdin,
        activePresetTitle = entry.snippetTitle,
        lastResult = entry.result,
        validationError = null,
        latestApiError = null,
        interactiveSession = InteractiveSessionState()
      )
    }
  }

  fun retryHistoryEntry(entry: Judge0RunHistoryEntry) {
    if (_uiState.value.isExecuting) return
    restoreFromHistory(entry)
    runSnippet()
  }

  fun clearHistory() {
    _uiState.update { it.copy(runHistory = emptyList()) }
  }

  private companion object {
    const val MAX_RUN_HISTORY_ENTRIES = 8
    const val MAX_HISTORY_ENTRIES_WITH_PLOTS = 2
    const val HISTORY_ENTRY_TEXT_CAP_CHARS = 8_000
  }
}
