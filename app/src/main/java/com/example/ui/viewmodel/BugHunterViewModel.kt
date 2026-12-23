package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.PbrainActivityTracker
import com.example.data.practice.BugHunterChallenge
import com.example.data.practice.BugHunterData
import com.example.data.practice.BugHunterDifficulty
import com.example.data.practice.BugHunterMode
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

data class BugTestResult(
  val label: String,
  val expected: String,
  val actual: String,
  val passed: Boolean,
  val errorMessage: String = ""
)

data class BugHunterUiState(
  val selectedLanguage: String = "All",
  val selectedDifficulty: BugHunterDifficulty? = null,
  val searchQuery: String = "",
  val activeMode: BugHunterMode = BugHunterMode.IDENTIFY_BUG,
  val filteredChallenges: List<BugHunterChallenge> = BugHunterData.allChallenges,
  val activeChallengeId: String = BugHunterData.allChallenges.first().id,
  val mcqSelections: Map<String, Int> = emptyMap(),
  val hintsRevealedById: Map<String, Int> = emptyMap(),
  val solutionRevealedIds: Set<String> = emptySet(),
  val editorCodeById: Map<String, String> = BugHunterData.allChallenges.associate { it.id to it.buggyCode },
  val testResultsById: Map<String, List<BugTestResult>> = emptyMap(),
  val isRunningTests: Boolean = false,
  val statusBanner: String? = null,
  val solvedBugIds: Set<String> = emptySet(),
  val xpBreakdown: PbrainXpBreakdown = PbrainXpCalculator.computeBreakdown(
    emptySet(),
    emptySet(),
    emptySet(),
    0
  )
) {
  val activeChallenge: BugHunterChallenge
    get() = filteredChallenges.find { it.id == activeChallengeId }
      ?: filteredChallenges.firstOrNull()
      ?: BugHunterData.allChallenges.first()

  val totalChallengesCount: Int get() = BugHunterData.allChallenges.size
}

class BugHunterViewModel(
  private val codeExecutor: suspend (CompilerLanguage, String, String) -> CodeExecutionResult = { lang, code, stdin ->
    Judge0CompilerService.executeProgram(language = lang, code = code, stdin = stdin)
  },
  private val recordSolvedCallback: (challengeId: String, title: String, language: CompilerLanguage, modeLabel: String) -> Unit = { id, title, lang, modeLabel ->
    PbrainActivityTracker.recordBugHunterSolved(id, title, lang, modeLabel)
  }
) : ViewModel() {

  private val _uiState = MutableStateFlow(buildInitialState())
  val uiState: StateFlow<BugHunterUiState> = _uiState.asStateFlow()

  private fun buildInitialState(): BugHunterUiState {
    val t = PbrainActivityTracker.telemetryFlow.value
    val breakdown = PbrainXpCalculator.computeBreakdown(t)
    val mergedBugIds = (t.bugHunterSolvedIds.map { PbrainXpCalculator.canonicalBugId(it) } +
      PbrainXpCalculator.extractLegacyBugIds(t.solvedPracticeIds))
      .filter { it.isNotEmpty() }
      .toSet()
    return BugHunterUiState(
      solvedBugIds = mergedBugIds,
      xpBreakdown = breakdown
    )
  }

  fun refreshTelemetry() {
    val t = PbrainActivityTracker.telemetryFlow.value
    val breakdown = PbrainXpCalculator.computeBreakdown(t)
    val mergedBugIds = (t.bugHunterSolvedIds.map { PbrainXpCalculator.canonicalBugId(it) } +
      PbrainXpCalculator.extractLegacyBugIds(t.solvedPracticeIds))
      .filter { it.isNotEmpty() }
      .toSet()
    _uiState.update {
      it.copy(
        solvedBugIds = it.solvedBugIds + mergedBugIds,
        xpBreakdown = breakdown
      )
    }
  }

  fun selectLanguage(language: String) {
    _uiState.update { current ->
      val filtered = BugHunterData.filter(language, current.selectedDifficulty, current.searchQuery)
      val nextId = if (filtered.any { it.id == current.activeChallengeId }) {
        current.activeChallengeId
      } else {
        filtered.firstOrNull()?.id ?: current.activeChallengeId
      }
      current.copy(
        selectedLanguage = language,
        filteredChallenges = filtered,
        activeChallengeId = nextId,
        statusBanner = null
      )
    }
  }

  fun selectDifficulty(difficulty: BugHunterDifficulty?) {
    _uiState.update { current ->
      val filtered = BugHunterData.filter(current.selectedLanguage, difficulty, current.searchQuery)
      val nextId = if (filtered.any { it.id == current.activeChallengeId }) {
        current.activeChallengeId
      } else {
        filtered.firstOrNull()?.id ?: current.activeChallengeId
      }
      current.copy(
        selectedDifficulty = difficulty,
        filteredChallenges = filtered,
        activeChallengeId = nextId,
        statusBanner = null
      )
    }
  }

  fun onSearchQueryChange(query: String) {
    _uiState.update { current ->
      val filtered = BugHunterData.filter(current.selectedLanguage, current.selectedDifficulty, query)
      val nextId = if (filtered.any { it.id == current.activeChallengeId }) {
        current.activeChallengeId
      } else {
        filtered.firstOrNull()?.id ?: current.activeChallengeId
      }
      current.copy(
        searchQuery = query,
        filteredChallenges = filtered,
        activeChallengeId = nextId
      )
    }
  }

  fun selectMode(mode: BugHunterMode) {
    _uiState.update { it.copy(activeMode = mode, statusBanner = null) }
  }

  fun selectChallenge(challengeId: String) {
    _uiState.update { current ->
      current.copy(activeChallengeId = challengeId, statusBanner = null)
    }
  }

  fun revealNextHint(challengeId: String) {
    val challenge = BugHunterData.allChallenges.find { it.id == challengeId } ?: return
    _uiState.update { current ->
      val shown = (current.hintsRevealedById[challengeId] ?: 0).coerceAtLeast(0)
      val next = (shown + 1).coerceAtMost(challenge.hints.size)
      current.copy(hintsRevealedById = current.hintsRevealedById + (challengeId to next))
    }
  }

  fun toggleSolution(challengeId: String) {
    _uiState.update { current ->
      val next = if (current.solutionRevealedIds.contains(challengeId)) {
        current.solutionRevealedIds - challengeId
      } else {
        current.solutionRevealedIds + challengeId
      }
      current.copy(solutionRevealedIds = next)
    }
  }

  fun updateEditorCode(challengeId: String, code: String) {
    _uiState.update { current ->
      current.copy(editorCodeById = current.editorCodeById + (challengeId to code))
    }
  }

  fun resetEditorCode(challengeId: String) {
    val challenge = BugHunterData.allChallenges.find { it.id == challengeId } ?: return
    _uiState.update { current ->
      current.copy(
        editorCodeById = current.editorCodeById + (challengeId to challenge.buggyCode),
        testResultsById = current.testResultsById - challengeId,
        statusBanner = "Code reset to buggy starter."
      )
    }
  }

  fun pickMcqOption(challengeId: String, optionIndex: Int) {
    val challenge = BugHunterData.allChallenges.find { it.id == challengeId } ?: return
    val currentSelection = _uiState.value.mcqSelections[challengeId]
    if (currentSelection != null) return // Lock answer once picked

    val isCorrect = optionIndex == challenge.correctOptionIndex
    val canonId = PbrainXpCalculator.canonicalBugId(challenge.id)
    val alreadySolved = _uiState.value.solvedBugIds.contains(canonId)

    _uiState.update { current ->
      val newSolved = if (isCorrect) current.solvedBugIds + canonId else current.solvedBugIds
      current.copy(
        mcqSelections = current.mcqSelections + (challengeId to optionIndex),
        solvedBugIds = newSolved,
        statusBanner = when {
          isCorrect && !alreadySolved -> "Bug identified! +${PbrainXpCalculator.XP_PER_BUG_HUNTER} XP awarded."
          isCorrect -> "Correct! Already credited previously."
          else -> "Not quite. Check the hint or inspect the verified fix."
        }
      )
    }

    if (isCorrect) {
      recordSolvedCallback(
        challenge.id,
        challenge.title,
        challenge.compilerLanguage ?: CompilerLanguage.PYTHON,
        "Find the Bug"
      )
      refreshTelemetry()
    }
  }

  fun runFixTests(challengeId: String) {
    val challenge = BugHunterData.allChallenges.find { it.id == challengeId } ?: return
    val userCode = _uiState.value.editorCodeById[challengeId].orEmpty()
    val compilerLang = challenge.compilerLanguage

    if (userCode.isBlank()) {
      _uiState.update { it.copy(statusBanner = "Please enter your fix before running tests.") }
      return
    }

    // For non-Judge0 markup/SQL challenges, verify normalized code against verified fix
    if (compilerLang == null || challenge.testCases.isEmpty()) {
      val normalize = { s: String -> s.replace(Regex("\\s+"), " ").trim() }
      val matched = normalize(userCode) == normalize(challenge.fixedCode)
      val canonId = PbrainXpCalculator.canonicalBugId(challenge.id)
      val alreadySolved = _uiState.value.solvedBugIds.contains(canonId)
      val singleResult = BugTestResult(
        label = "Static fix verification",
        expected = "Matches verified ${challenge.languageLabel} fix",
        actual = if (matched) "Exact fix verified" else "Differs from verified fix",
        passed = matched
      )
      _uiState.update { current ->
        current.copy(
          testResultsById = current.testResultsById + (challengeId to listOf(singleResult)),
          solvedBugIds = if (matched) current.solvedBugIds + canonId else current.solvedBugIds,
          statusBanner = when {
            matched && !alreadySolved -> "Fix verified! +${PbrainXpCalculator.XP_PER_BUG_HUNTER} XP awarded."
            matched -> "Fix verified! Already credited previously."
            else -> "Not matching yet. Try a hint or compare with the solution."
          }
        )
      }
      if (matched) {
        recordSolvedCallback(challenge.id, challenge.title, CompilerLanguage.PYTHON, "Fix the Code")
        refreshTelemetry()
      }
      return
    }

    viewModelScope.launch {
      _uiState.update { it.copy(isRunningTests = true, statusBanner = "Running test cases...") }
      val results = challenge.testCases.map { tc ->
        val exec = runCatching { codeExecutor(compilerLang, userCode, tc.stdin) }
          .getOrElse { err ->
            CodeExecutionResult(
              success = false,
              language = compilerLang,
              runtimeError = err.message ?: "Execution failed"
            )
          }
        val actual = exec.output.trim().replace("\r\n", "\n")
        val expected = tc.expectedOutput.trim().replace("\r\n", "\n")
        val errMsg = listOf(exec.compilerError, exec.runtimeError).firstOrNull { it.isNotBlank() }.orEmpty()
        BugTestResult(
          label = tc.label,
          expected = expected,
          actual = actual.ifBlank { if (errMsg.isNotBlank()) "Error" else "(empty)" },
          passed = exec.success && actual == expected,
          errorMessage = errMsg
        )
      }

      val allPassed = results.isNotEmpty() && results.all { it.passed }
      val canonId = PbrainXpCalculator.canonicalBugId(challenge.id)
      val alreadySolved = _uiState.value.solvedBugIds.contains(canonId)

      _uiState.update { current ->
        current.copy(
          isRunningTests = false,
          testResultsById = current.testResultsById + (challengeId to results),
          solvedBugIds = if (allPassed) current.solvedBugIds + canonId else current.solvedBugIds,
          statusBanner = when {
            allPassed && !alreadySolved -> "All tests passed! +${PbrainXpCalculator.XP_PER_BUG_HUNTER} XP awarded."
            allPassed -> "All tests passed! Already credited previously."
            else -> "${results.count { it.passed }}/${results.size} tests passed. Keep debugging!"
          }
        )
      }

      if (allPassed) {
        recordSolvedCallback(challenge.id, challenge.title, compilerLang, "Fix the Code")
        refreshTelemetry()
      }
    }
  }
}
