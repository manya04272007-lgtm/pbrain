package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LinuxTerminalEngine
import com.example.model.CompilerLanguage
import com.example.model.LinuxCommandDoc
import com.example.model.LinuxPracticeMission
import com.example.model.LinuxTerminalExecutionMode
import com.example.model.MockTerminalState
import com.example.model.TerminalLine
import com.example.network.CodeExecutionResult
import com.example.network.InteractiveExecutionPhase
import com.example.network.InteractiveSessionState
import com.example.network.InteractiveStdinSessionRunner
import com.example.network.Judge0CompilerService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LinuxTerminalUiState(
  val terminalState: MockTerminalState = LinuxTerminalEngine.createInitialTerminalState(),
  val commandInput: String = "",
  val historyCursor: Int = -1,
  val executionMode: LinuxTerminalExecutionMode = LinuxTerminalExecutionMode.SIMULATED_SANDBOX,
  val isExecutingRemote: Boolean = false,
  val pendingRemoteCommand: String? = null,
  val interactiveSession: InteractiveSessionState = InteractiveSessionState(),
  val missions: List<LinuxPracticeMission> = LinuxTerminalEngine.missions,
  val commandDocs: List<LinuxCommandDoc> = LinuxTerminalEngine.commandDocs,
  val selectedMissionId: String = LinuxTerminalEngine.missions.first().id,
  val revealedHintMissionId: String? = null,
  val showCheatSheetDialog: Boolean = false,
  val lastValidationSummary: String? = null,
  val lastValidationIsError: Boolean = false
) {
  val selectedMission: LinuxPracticeMission
    get() = missions.firstOrNull { it.id == selectedMissionId } ?: missions.first()

  val completedCount: Int
    get() = terminalState.completedMissionIds.size
}

class LinuxTerminalViewModel(
  private val codeExecutor: suspend (CompilerLanguage, String, String) -> CodeExecutionResult = { lang, code, stdin ->
    Judge0CompilerService.executeProgram(lang, code, stdin)
  }
) : ViewModel() {

  private val _uiState = MutableStateFlow(LinuxTerminalUiState())
  val uiState: StateFlow<LinuxTerminalUiState> = _uiState.asStateFlow()
  private var activeRemoteJob: Job? = null

  fun onCommandInputChanged(newValue: String) {
    _uiState.update { state ->
      state.copy(
        commandInput = newValue,
        historyCursor = -1
      )
    }
  }

  fun setExecutionMode(mode: LinuxTerminalExecutionMode) {
    if (_uiState.value.executionMode == mode) return
    activeRemoteJob?.cancel()
    _uiState.update { state ->
      val banner = TerminalLine(
        id = state.terminalState.nextLineId,
        outputText = when (mode) {
          LinuxTerminalExecutionMode.SIMULATED_SANDBOX ->
            "Switched to Simulation Sandbox (Stateful in-memory Linux VFS • Missions & cd/chmod/chown/jobs enabled)"
          LinuxTerminalExecutionMode.REAL_BASH_CONTAINER ->
            "Switched to Real GNU Bash 5.0 Shell (Isolated stateless Judge0 Linux container • Non-root)"
        },
        isSystemBanner = true
      )
      state.copy(
        executionMode = mode,
        isExecutingRemote = false,
        pendingRemoteCommand = null,
        interactiveSession = InteractiveSessionState(),
        terminalState = state.terminalState.copy(
          outputLines = state.terminalState.outputLines + banner,
          nextLineId = state.terminalState.nextLineId + 1L
        ),
        lastValidationSummary = mode.badgeText,
        lastValidationIsError = false
      )
    }
  }

  fun executeCurrentCommand() {
    executeCommand(_uiState.value.commandInput)
  }

  fun executeCommand(rawCommand: String) {
    val trimmed = rawCommand.trim()
    if (trimmed.isEmpty()) {
      _uiState.update {
        it.copy(
          lastValidationSummary = "Type a Linux command (for example 'pwd' or 'ls -la').",
          lastValidationIsError = true
        )
      }
      return
    }

    val current = _uiState.value
    if (current.executionMode == LinuxTerminalExecutionMode.REAL_BASH_CONTAINER) {
      executeRemoteBashCommand(trimmed)
      return
    }

    _uiState.update { state ->
      val result = LinuxTerminalEngine.executeCommand(state.terminalState, trimmed)
      val completedSet = result.nextState.completedMissionIds
      val nextSelectedMissionId = if (
        state.selectedMissionId in result.newlyCompletedMissionIds
      ) {
        state.missions.firstOrNull { it.id !in completedSet }?.id ?: state.selectedMissionId
      } else {
        state.selectedMissionId
      }

      state.copy(
        terminalState = result.nextState,
        commandInput = "",
        historyCursor = -1,
        selectedMissionId = nextSelectedMissionId,
        lastValidationSummary = result.validationSummary,
        lastValidationIsError = result.isError
      )
    }
  }

  private fun executeRemoteBashCommand(trimmed: String) {
    if (_uiState.value.isExecutingRemote) return
    val stateSnapshot = _uiState.value.terminalState
    val promptBefore = "container@bash5:~$ "
    val updatedHistory = stateSnapshot.commandHistory + trimmed

    if (trimmed == "clear") {
      val clearedLine = TerminalLine(
        id = stateSnapshot.nextLineId,
        outputText = "Terminal cleared • Real GNU Bash 5.0 Shell (Isolated Container)",
        isSystemBanner = true
      )
      _uiState.update {
        it.copy(
          terminalState = it.terminalState.copy(
            commandHistory = updatedHistory,
            outputLines = listOf(clearedLine),
            lastExitCode = 0,
            nextLineId = stateSnapshot.nextLineId + 1L
          ),
          commandInput = "",
          historyCursor = -1,
          lastValidationSummary = "Screen cleared (Exit 0)",
          lastValidationIsError = false
        )
      }
      return
    }

    val safetyViolation = LinuxTerminalEngine.validateCommandSafety(trimmed)
      ?: if (Regex("""\brm\b.*-[a-z]*r[a-z]*\s+/(\*|\s|$)""").containsMatchIn(trimmed.lowercase())) {
        "Security guard: refusing destructive root filesystem command in student shell."
      } else null

    if (safetyViolation != null) {
      val blockedLine = TerminalLine(
        id = stateSnapshot.nextLineId,
        prompt = promptBefore,
        commandText = trimmed,
        errorText = safetyViolation,
        isError = true,
        exitCode = 126,
        modeBadge = "Blocked"
      )
      _uiState.update {
        it.copy(
          terminalState = it.terminalState.copy(
            commandHistory = updatedHistory,
            outputLines = it.terminalState.outputLines + blockedLine,
            lastExitCode = 126,
            nextLineId = stateSnapshot.nextLineId + 1L
          ),
          commandInput = "",
          historyCursor = -1,
          lastValidationSummary = "Restricted command blocked (Exit 126)",
          lastValidationIsError = true
        )
      }
      return
    }

    _uiState.update {
      it.copy(
        isExecutingRemote = true,
        pendingRemoteCommand = trimmed,
        interactiveSession = InteractiveSessionState(
          phase = InteractiveExecutionPhase.RUNNING,
          isRunning = true,
          statusSummary = "Executing on real GNU Bash 5.0 container..."
        ),
        commandInput = "",
        historyCursor = -1,
        terminalState = it.terminalState.copy(commandHistory = updatedHistory),
        lastValidationSummary = "Executing on real GNU Bash 5.0 container...",
        lastValidationIsError = false
      )
    }

    activeRemoteJob?.cancel()
    activeRemoteJob = viewModelScope.launch {
      try {
        val script = "#!/usr/bin/env bash\n$trimmed\n"
        val session = InteractiveStdinSessionRunner.startSession(
          language = CompilerLanguage.BASH,
          rawCode = script,
          preFilledBatchStdin = "",
          executor = codeExecutor
        )
        applyRemoteSession(promptBefore, trimmed, session)
      } catch (e: CancellationException) {
        _uiState.update { state ->
          state.copy(
            isExecutingRemote = false,
            pendingRemoteCommand = null,
            interactiveSession = InteractiveSessionState(),
            lastValidationSummary = "Real Bash execution cancelled.",
            lastValidationIsError = true
          )
        }
        throw e
      } catch (t: Throwable) {
        handleRemoteFailure(promptBefore, trimmed, t)
      }
    }
  }

  fun submitInteractiveStdin(inputLine: String) {
    val current = _uiState.value
    val cmd = current.pendingRemoteCommand ?: return
    if (current.isExecutingRemote || !current.interactiveSession.isWaitingForInput) return

    _uiState.update {
      it.copy(
        isExecutingRemote = true,
        interactiveSession = current.interactiveSession.copy(
          phase = InteractiveExecutionPhase.RUNNING,
          isRunning = true,
          statusSummary = "Sending stdin #${current.interactiveSession.pendingInputIndex}..."
        ),
        lastValidationSummary = "Sending input #${current.interactiveSession.pendingInputIndex} to Bash...",
        lastValidationIsError = false
      )
    }

    activeRemoteJob = viewModelScope.launch {
      try {
        val script = "#!/usr/bin/env bash\n$cmd\n"
        val session = InteractiveStdinSessionRunner.submitInput(
          language = CompilerLanguage.BASH,
          rawCode = script,
          currentSession = current.interactiveSession,
          userInput = inputLine,
          executor = codeExecutor
        )
        applyRemoteSession("container@bash5:~$ ", cmd, session)
      } catch (e: CancellationException) {
        _uiState.update { state ->
          state.copy(
            isExecutingRemote = false,
            pendingRemoteCommand = null,
            interactiveSession = InteractiveSessionState(),
            lastValidationSummary = "Real Bash execution cancelled.",
            lastValidationIsError = true
          )
        }
        throw e
      } catch (t: Throwable) {
        handleRemoteFailure("container@bash5:~$ ", cmd, t)
      }
    }
  }

  fun sendInteractiveEof() {
    val current = _uiState.value
    val cmd = current.pendingRemoteCommand ?: return
    if (current.isExecutingRemote || !current.interactiveSession.isWaitingForInput) return

    _uiState.update {
      it.copy(
        isExecutingRemote = true,
        interactiveSession = current.interactiveSession.copy(
          phase = InteractiveExecutionPhase.RUNNING,
          isRunning = true,
          statusSummary = "Sending EOF..."
        )
      )
    }

    activeRemoteJob = viewModelScope.launch {
      try {
        val script = "#!/usr/bin/env bash\n$cmd\n"
        val session = InteractiveStdinSessionRunner.finishWithEof(
          language = CompilerLanguage.BASH,
          rawCode = script,
          currentSession = current.interactiveSession,
          executor = codeExecutor
        )
        applyRemoteSession("container@bash5:~$ ", cmd, session)
      } catch (e: CancellationException) {
        _uiState.update { state ->
          state.copy(
            isExecutingRemote = false,
            pendingRemoteCommand = null,
            interactiveSession = InteractiveSessionState(),
            lastValidationSummary = "Real Bash execution cancelled.",
            lastValidationIsError = true
          )
        }
        throw e
      } catch (t: Throwable) {
        handleRemoteFailure("container@bash5:~$ ", cmd, t)
      }
    }
  }

  private fun applyRemoteSession(
    promptBefore: String,
    trimmed: String,
    session: InteractiveSessionState
  ) {
    if (session.phase == InteractiveExecutionPhase.WAITING_FOR_INPUT) {
      _uiState.update { state ->
        state.copy(
          isExecutingRemote = false,
          pendingRemoteCommand = trimmed,
          interactiveSession = session,
          lastValidationSummary = session.statusSummary,
          lastValidationIsError = false
        )
      }
      return
    }

    val res = session.lastResult ?: CodeExecutionResult(
      success = false,
      language = CompilerLanguage.BASH,
      statusDescription = "Error",
      runtimeError = session.errorDetail
    )
    val stdout = buildString {
      if (session.enteredInputs.isNotEmpty()) {
        session.enteredInputs.forEach { entered ->
          appendLine("stdin> $entered")
        }
      }
      append(res.output.trimEnd('\n'))
    }.trimEnd('\n')
    val stderr = listOf(res.compilerError, res.runtimeError, res.friendlyErrorHeadline.orEmpty())
      .filter { it.isNotBlank() }
      .distinct()
      .joinToString("\n")
      .trimEnd('\n')
    val exitCode = res.exitStatus?.toIntOrNull() ?: if (res.success && stderr.isBlank()) 0 else 1
    val hasErr = !res.success || stderr.isNotBlank() || exitCode != 0
    val timing = res.executionTimeSeconds?.let { " • ${it}s" }.orEmpty()

    _uiState.update { state ->
      val nextId = state.terminalState.nextLineId
      val line = TerminalLine(
        id = nextId,
        prompt = promptBefore,
        commandText = trimmed,
        outputText = stdout,
        errorText = stderr,
        isError = hasErr,
        exitCode = exitCode,
        modeBadge = LinuxTerminalExecutionMode.REAL_BASH_CONTAINER.badgeText
      )
      state.copy(
        isExecutingRemote = false,
        pendingRemoteCommand = null,
        interactiveSession = session,
        terminalState = state.terminalState.copy(
          outputLines = state.terminalState.outputLines + line,
          lastExitCode = exitCode,
          nextLineId = nextId + 1L
        ),
        lastValidationSummary = if (!hasErr) {
          "Real Bash 5.0 • Exit $exitCode$timing"
        } else {
          "${res.statusDescription.ifBlank { "Error" }} • Exit $exitCode$timing"
        },
        lastValidationIsError = hasErr
      )
    }
  }

  private fun handleRemoteFailure(promptBefore: String, trimmed: String, t: Throwable) {
    _uiState.update { state ->
      val nextId = state.terminalState.nextLineId
      val errText = t.message?.takeIf { it.isNotBlank() } ?: "Execution error (${t::class.java.simpleName})."
      val line = TerminalLine(
        id = nextId,
        prompt = promptBefore,
        commandText = trimmed,
        errorText = errText,
        isError = true,
        exitCode = 1,
        modeBadge = "Bash 5.0"
      )
      state.copy(
        isExecutingRemote = false,
        pendingRemoteCommand = null,
        interactiveSession = InteractiveSessionState(
          phase = InteractiveExecutionPhase.ERROR,
          errorDetail = errText,
          statusSummary = "Real Bash error"
        ),
        terminalState = state.terminalState.copy(
          outputLines = state.terminalState.outputLines + line,
          lastExitCode = 1,
          nextLineId = nextId + 1L
        ),
        lastValidationSummary = "Real Bash error • Exit 1",
        lastValidationIsError = true
      )
    }
  }

  fun cancelRemoteCommand() {
    activeRemoteJob?.cancel()
  }

  fun navigateHistoryUp() {
    _uiState.update { state ->
      val history = state.terminalState.commandHistory
      if (history.isEmpty()) return@update state
      val nextCursor = if (state.historyCursor == -1) {
        history.lastIndex
      } else {
        (state.historyCursor - 1).coerceAtLeast(0)
      }
      state.copy(
        historyCursor = nextCursor,
        commandInput = history[nextCursor]
      )
    }
  }

  fun navigateHistoryDown() {
    _uiState.update { state ->
      val history = state.terminalState.commandHistory
      if (history.isEmpty() || state.historyCursor == -1) return@update state
      if (state.historyCursor >= history.lastIndex) {
        state.copy(historyCursor = -1, commandInput = "")
      } else {
        val nextCursor = state.historyCursor + 1
        state.copy(
          historyCursor = nextCursor,
          commandInput = history[nextCursor]
        )
      }
    }
  }

  fun insertCommandSnippet(snippet: String) {
    _uiState.update { state ->
      val nextInput = if (snippet.endsWith(" ") && state.commandInput.isBlank()) {
        snippet
      } else if (state.commandInput.isBlank() || snippet.contains(" ")) {
        snippet
      } else if (state.commandInput.endsWith(" ")) {
        state.commandInput + snippet
      } else {
        snippet
      }
      state.copy(
        commandInput = nextInput,
        historyCursor = -1
      )
    }
  }

  fun selectMission(missionId: String) {
    _uiState.update { state ->
      state.copy(
        selectedMissionId = missionId,
        revealedHintMissionId = null
      )
    }
  }

  fun toggleMissionHint(missionId: String) {
    _uiState.update { state ->
      val nextHint = if (state.revealedHintMissionId == missionId) null else missionId
      state.copy(revealedHintMissionId = nextHint)
    }
  }

  fun toggleCheatSheetDialog(show: Boolean) {
    _uiState.update { it.copy(showCheatSheetDialog = show) }
  }

  fun clearTerminal() {
    executeCommand("clear")
  }

  fun resetSandbox() {
    activeRemoteJob?.cancel()
    _uiState.update { state ->
      LinuxTerminalUiState(
        terminalState = LinuxTerminalEngine.createInitialTerminalState(),
        executionMode = state.executionMode,
        selectedMissionId = LinuxTerminalEngine.missions.first().id,
        lastValidationSummary = "Terminal and sandbox filesystem reset to initial state.",
        lastValidationIsError = false
      )
    }
  }
}
