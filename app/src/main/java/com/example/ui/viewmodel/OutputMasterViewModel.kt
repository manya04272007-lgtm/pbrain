package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PbrainActivityTracker
import com.example.data.practice.OutputMasterChallenge
import com.example.data.practice.OutputMasterData
import com.example.data.practice.OutputMasterDifficulty
import com.example.data.practice.OutputMasterTopic
import com.example.data.practice.PbrainXpBreakdown
import com.example.data.practice.PbrainXpCalculator
import com.example.model.CompilerLanguage
import com.example.network.CodeExecutionResult
import com.example.network.Judge0CompilerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class OutputRunState(
  val output: String,
  val expected: String,
  val matchedExpected: Boolean,
  val isLiveExecution: Boolean,
  val errorMessage: String = ""
)

data class OutputMasterUiState(
  val selectedLanguage: String = "All",
  val selectedDifficulty: OutputMasterDifficulty? = null,
  val selectedTopic: OutputMasterTopic? = null,
  val searchQuery: String = "",
  val filteredChallenges: List<OutputMasterChallenge> = OutputMasterData.allChallenges,
  val activeChallengeId: String = OutputMasterData.allChallenges.first().id,
  val draftSelectionById: Map<String, Int> = emptyMap(),
  val submittedPredictionById: Map<String, Int> = emptyMap(),
  val runResultById: Map<String, OutputRunState> = emptyMap(),
  val isRunningCode: Boolean = false,
  val currentStreak: Int = 0,
  val bestStreak: Int = 0,
  val statusBanner: String? = null,
  val solvedOutputIds: Set<String> = emptySet(),
  val xpBreakdown: PbrainXpBreakdown = PbrainXpCalculator.computeBreakdown(
    emptySet(),
    emptySet(),
    emptySet(),
    0
  )
) {
  val activeChallenge: OutputMasterChallenge
    get() = filteredChallenges.find { it.id == activeChallengeId }
      ?: filteredChallenges.firstOrNull()
      ?: OutputMasterData.allChallenges.first()

  val totalChallengesCount: Int get() = OutputMasterData.allChallenges.size

  val isCurrentPredictionSubmitted: Boolean
    get() = submittedPredictionById.containsKey(activeChallenge.id)

  val canRunCurrentCode: Boolean
    get() = isCurrentPredictionSubmitted && !isRunningCode
}

class OutputMasterViewModel(
  private val codeExecutor: suspend (CompilerLanguage, String, String) -> CodeExecutionResult = { lang, code, stdin ->
    Judge0CompilerService.executeProgram(language = lang, code = code, stdin = stdin)
  },
  private val recordSolvedCallback: (challengeId: String, title: String, language: CompilerLanguage) -> Unit = { id, title, lang ->
    PbrainActivityTracker.recordOutputMasterSolved(id, title, lang)
  }
) : ViewModel() {

  private val _uiState = MutableStateFlow(buildInitialState())
  val uiState: StateFlow<OutputMasterUiState> = _uiState.asStateFlow()

  private fun buildInitialState(): OutputMasterUiState {
    val t = PbrainActivityTracker.telemetryFlow.value
    val breakdown = PbrainXpCalculator.computeBreakdown(t)
    val mergedOutIds = (t.outputMasterSolvedIds.map { PbrainXpCalculator.canonicalOutputId(it) } +
      PbrainXpCalculator.extractLegacyOutputIds(t.solvedPracticeIds))
      .filter { it.isNotEmpty() }
      .toSet()
    return OutputMasterUiState(
      solvedOutputIds = mergedOutIds,
      xpBreakdown = breakdown
    )
  }

  fun refreshTelemetry() {
    val t = PbrainActivityTracker.telemetryFlow.value
    val breakdown = PbrainXpCalculator.computeBreakdown(t)
    val mergedOutIds = (t.outputMasterSolvedIds.map { PbrainXpCalculator.canonicalOutputId(it) } +
      PbrainXpCalculator.extractLegacyOutputIds(t.solvedPracticeIds))
      .filter { it.isNotEmpty() }
      .toSet()
    _uiState.update {
      it.copy(
        solvedOutputIds = it.solvedOutputIds + mergedOutIds,
        xpBreakdown = breakdown
      )
    }
  }

  private fun applyFilters(
    current: OutputMasterUiState,
    language: String = current.selectedLanguage,
    difficulty: OutputMasterDifficulty? = current.selectedDifficulty,
    topic: OutputMasterTopic? = current.selectedTopic,
    query: String = current.searchQuery
  ): OutputMasterUiState {
    val filtered = OutputMasterData.filter(language, difficulty, topic, query)
    val nextId = if (filtered.any { it.id == current.activeChallengeId }) {
      current.activeChallengeId
    } else {
      filtered.firstOrNull()?.id ?: current.activeChallengeId
    }
    return current.copy(
      selectedLanguage = language,
      selectedDifficulty = difficulty,
      selectedTopic = topic,
      searchQuery = query,
      filteredChallenges = filtered,
      activeChallengeId = nextId,
      statusBanner = null
    )
  }

  fun selectLanguage(language: String) {
    _uiState.update { applyFilters(it, language = language) }
  }

  fun selectDifficulty(difficulty: OutputMasterDifficulty?) {
    _uiState.update { applyFilters(it, difficulty = difficulty) }
  }

  fun selectTopic(topic: OutputMasterTopic?) {
    _uiState.update { applyFilters(it, topic = topic) }
  }

  fun onSearchQueryChange(query: String) {
    _uiState.update { applyFilters(it, query = query) }
  }

  fun resetFilters() {
    _uiState.update { applyFilters(it, language = "All", difficulty = null, topic = null, query = "") }
  }

  fun selectChallenge(challengeId: String) {
    _uiState.update { it.copy(activeChallengeId = challengeId, statusBanner = null) }
  }

  fun selectDraftOption(challengeId: String, optionIndex: Int) {
    if (_uiState.value.submittedPredictionById.containsKey(challengeId)) return
    _uiState.update {
      it.copy(
        draftSelectionById = it.draftSelectionById + (challengeId to optionIndex),
        statusBanner = null
      )
    }
  }

  fun submitPrediction(challengeId: String) {
    val challenge = OutputMasterData.allChallenges.find { it.id == challengeId } ?: return
    val current = _uiState.value
    if (current.submittedPredictionById.containsKey(challengeId)) return

    val draft = current.draftSelectionById[challengeId]
    if (draft == null) {
      _uiState.update { it.copy(statusBanner = "Pick an output prediction before submitting.") }
      return
    }

    val isCorrect = draft == challenge.correctOptionIndex
    val canonId = PbrainXpCalculator.canonicalOutputId(challenge.id)
    val alreadySolved = current.solvedOutputIds.contains(canonId)
    val nextStreak = if (isCorrect) current.currentStreak + 1 else 0
    val nextBest = maxOf(current.bestStreak, nextStreak)

    _uiState.update { state ->
      state.copy(
        submittedPredictionById = state.submittedPredictionById + (challengeId to draft),
        solvedOutputIds = if (isCorrect) state.solvedOutputIds + canonId else state.solvedOutputIds,
        currentStreak = nextStreak,
        bestStreak = nextBest,
        statusBanner = when {
          isCorrect && !alreadySolved -> "Exact prediction! +${PbrainXpCalculator.XP_PER_OUTPUT_MASTER} XP awarded. You can now run the code."
          isCorrect -> "Correct prediction! Already credited previously. Run Code unlocked."
          else -> "Not quite right. Review the explanation and click Run Code to verify."
        }
      )
    }

    if (isCorrect) {
      recordSolvedCallback(
        challenge.id,
        challenge.title,
        challenge.compilerLanguage ?: CompilerLanguage.PYTHON
      )
      refreshTelemetry()
    }
  }

  fun runChallengeCode(challengeId: String) {
    val challenge = OutputMasterData.allChallenges.find { it.id == challengeId } ?: return
    val current = _uiState.value

    if (!current.submittedPredictionById.containsKey(challengeId)) {
      _uiState.update {
        it.copy(statusBanner = "Submit your prediction first to unlock Run Code.")
      }
      return
    }

    val compilerLang = challenge.compilerLanguage
    if (compilerLang == null) {
      _uiState.update { state ->
        state.copy(
          runResultById = state.runResultById + (
            challengeId to OutputRunState(
              output = challenge.expectedOutput,
              expected = challenge.expectedOutput,
              matchedExpected = true,
              isLiveExecution = false
            )
          ),
          statusBanner = "Verified ${challenge.languageLabel} trace displayed below."
        )
      }
      return
    }

    viewModelScope.launch {
      _uiState.update { it.copy(isRunningCode = true, statusBanner = "Running snippet via PBrain Compiler...") }
      val exec = runCatching { codeExecutor(compilerLang, challenge.code, "") }
        .getOrElse { err ->
          CodeExecutionResult(
            success = false,
            language = compilerLang,
            runtimeError = err.message ?: "Execution failed"
          )
        }
      val actual = exec.output.trim().replace("\r\n", "\n")
      val expected = challenge.expectedOutput.trim().replace("\r\n", "\n")
      val errMsg = listOf(exec.compilerError, exec.runtimeError).firstOrNull { it.isNotBlank() }.orEmpty()

      _uiState.update { state ->
        state.copy(
          isRunningCode = false,
          runResultById = state.runResultById + (
            challengeId to OutputRunState(
              output = actual.ifBlank { if (errMsg.isNotBlank()) "Error" else "(empty)" },
              expected = expected,
              matchedExpected = exec.success && actual == expected,
              isLiveExecution = true,
              errorMessage = errMsg
            )
          ),
          statusBanner = if (exec.success) "Live execution complete!" else "Execution returned an error."
        )
      }
    }
  }
}
