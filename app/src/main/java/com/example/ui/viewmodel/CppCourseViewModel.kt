package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.network.Judge0CompilerClient
import kotlinx.coroutines.CancellationException
import com.example.data.CProgressDataStore
import com.example.data.CppHistoryAndOverviewData
import com.example.data.CppInterviewData
import com.example.data.CppLessonsAdvancedPart1
import com.example.data.CppLessonsAdvancedPart2
import com.example.data.CppLessonsBeginnerData
import com.example.data.CppLessonsIntermediateData
import com.example.data.CppPracticeAndQuizData
import com.example.data.CppProgramsPart1Data
import com.example.data.CppProgramsPart2Data
import com.example.model.CSavedProgram
import com.example.model.CompilerLanguage
import com.example.model.CppCompilerUiState
import com.example.model.CppCourseProgress
import com.example.model.CppCourseTab
import com.example.model.CppHistoryInfo
import com.example.model.CppInterviewQuestion
import com.example.model.CppLesson
import com.example.model.CppLevel
import com.example.model.CppPracticalProgram
import com.example.model.CppPracticeDifficulty
import com.example.model.CppPracticeHistoryEntry
import com.example.model.CppPracticeProblem
import com.example.model.CppProgramCategory
import com.example.model.CppQuizQuestion
import com.example.model.CppTestCaseEvaluation
import com.example.network.CodeExecutionResult
import com.example.network.InteractiveExecutionPhase
import com.example.network.InteractiveSessionState
import com.example.network.InteractiveStdinSessionRunner
import com.example.network.Judge0CompilerService
import java.util.UUID
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CppCourseUiState(
  val activeTab: CppCourseTab = CppCourseTab.HOME,
  // Lessons
  val selectedLessonLevel: CppLevel = CppLevel.BEGINNER,
  val selectedLessonId: String = "cpp_b_01",
  val lessonSearchQuery: String = "",
  val lessonMcqSelections: Map<String, Int> = emptyMap(),
  val lessonMcqSubmittedIds: Set<String> = emptySet(),
  // Programs
  val selectedProgramCategory: CppProgramCategory? = null,
  val selectedProgramId: String = "cpp_p_01",
  val programSearchQuery: String = "",
  // Practice
  val selectedPracticeDifficulty: CppPracticeDifficulty? = null,
  val selectedPracticeProblemId: String = "cpp_prac_01",
  val practiceCodeInput: String = "",
  val practiceStdinInput: String = "",
  val isPracticeRunning: Boolean = false,
  val practiceRunStatus: String = "",
  val practiceRunOutput: String = "",
  val practiceRunError: String = "",
  val practiceEvaluations: List<CppTestCaseEvaluation> = emptyList(),
  // Quiz
  val selectedQuizLevel: CppLevel = CppLevel.BEGINNER,
  val quizSelectedOptions: Map<String, Int> = emptyMap(),
  val quizSubmittedIds: Set<String> = emptySet(),
  // Interview
  val selectedInterviewCategory: String = "All",
  val interviewSearchQuery: String = "",
  val expandedInterviewIds: Set<String> = setOf("cpp_iq_01"),
  // C++ Compiler
  val compilerState: CppCompilerUiState = CppCompilerUiState(),
  val activeSampleCode: String = CppCompilerUiState.DEFAULT_CPP_PROGRAM,
  val activeSampleStdin: String = "",
  // Persisted Progress
  val progress: CppCourseProgress = CppCourseProgress()
)

class CppCourseViewModel(
  application: Application,
  private val compilerExecutor: suspend (code: String, stdin: String) -> CodeExecutionResult
) : AndroidViewModel(application) {

  constructor(application: Application) : this(
    application = application,
    compilerExecutor = { code, stdin ->
      Judge0CompilerService.executeProgram(
        language = CompilerLanguage.CPP,
        code = code,
        stdin = stdin
      )
    }
  )

  private val dataStore = CProgressDataStore(application.applicationContext)

  val historyInfo: CppHistoryInfo = CppHistoryAndOverviewData.info

  val beginnerLessons: List<CppLesson> = CppLessonsBeginnerData.lessons
  val intermediateLessons: List<CppLesson> = CppLessonsIntermediateData.lessons
  val advancedLessons: List<CppLesson> = CppLessonsAdvancedPart1.lessons + CppLessonsAdvancedPart2.lessons
  val allLessons: List<CppLesson> = beginnerLessons + intermediateLessons + advancedLessons

  val allPrograms: List<CppPracticalProgram> = CppProgramsPart1Data.programs + CppProgramsPart2Data.programs
  val practiceProblems: List<CppPracticeProblem> = CppPracticeAndQuizData.practiceProblems
  val allQuizQuestions: List<CppQuizQuestion> = CppPracticeAndQuizData.quizQuestions
  val allInterviewQuestions: List<CppInterviewQuestion> = CppInterviewData.questions
  val interviewCategories: List<String> = CppInterviewData.categories

  private val _uiState = MutableStateFlow(
    CppCourseUiState(
      practiceCodeInput = practiceProblems.firstOrNull()?.starterCode.orEmpty(),
      practiceStdinInput = practiceProblems.firstOrNull()?.sampleInput.orEmpty()
    )
  )
  val uiState: StateFlow<CppCourseUiState> = _uiState.asStateFlow()

  private var initializedLastLesson = false

  init {
    viewModelScope.launch {
      dataStore.cppProgressFlow.collect { savedProgress ->
        _uiState.update { state ->
          if (!initializedLastLesson) {
            initializedLastLesson = true
            val resumedLesson = allLessons.find { it.id == savedProgress.lastOpenedLessonId }
            if (resumedLesson != null) {
              state.copy(
                progress = savedProgress,
                selectedLessonId = resumedLesson.id,
                selectedLessonLevel = resumedLesson.level
              )
            } else {
              state.copy(progress = savedProgress)
            }
          } else {
            state.copy(progress = savedProgress)
          }
        }
      }
    }
    viewModelScope.launch {
      Judge0CompilerService.apiErrorEventsFlow.collect { apiError ->
        if (apiError.httpCode in setOf(401, 403, 429)) {
          _uiState.update { s ->
            val current = s.compilerState
            val stillActive = Judge0CompilerService.latestApiErrorFlow.value?.httpCode == apiError.httpCode
            if (stillActive &&
              !current.isRunning &&
              current.programOutput.isBlank() &&
              current.runtimeError.isBlank() &&
              current.compilerError.isBlank()
            ) {
              s.copy(
                compilerState = current.copy(
                  statusDescription = apiError.statusLabel,
                  runtimeError = apiError.userMessage,
                  statusMessage = apiError.statusLabel
                )
              )
            } else {
              s
            }
          }
        }
      }
    }
  }

  fun selectTab(tab: CppCourseTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun openLevelFromHome(level: CppLevel) {
    val firstForLevel = allLessons.firstOrNull { it.level == level } ?: return
    _uiState.update {
      it.copy(
        activeTab = CppCourseTab.LESSONS,
        selectedLessonLevel = level,
        selectedLessonId = firstForLevel.id
      )
    }
    viewModelScope.launch {
      dataStore.setLastOpenedCppLesson(firstForLevel.id)
    }
  }

  fun resumeLastLesson() {
    val lastId = _uiState.value.progress.lastOpenedLessonId
    val target = allLessons.find { it.id == lastId } ?: allLessons.first()
    _uiState.update {
      it.copy(
        activeTab = CppCourseTab.LESSONS,
        selectedLessonLevel = target.level,
        selectedLessonId = target.id
      )
    }
  }

  // ---- Lessons Actions ----
  fun selectLessonLevel(level: CppLevel) {
    val currentLesson = allLessons.find { it.id == _uiState.value.selectedLessonId }
    val nextLesson = if (currentLesson?.level == level) {
      currentLesson
    } else {
      allLessons.firstOrNull { it.level == level }
    }
    _uiState.update {
      it.copy(
        selectedLessonLevel = level,
        selectedLessonId = nextLesson?.id ?: it.selectedLessonId
      )
    }
    if (nextLesson != null) {
      viewModelScope.launch {
        dataStore.setLastOpenedCppLesson(nextLesson.id)
      }
    }
  }

  fun onLessonSearchChanged(query: String) {
    _uiState.update { it.copy(lessonSearchQuery = query) }
  }

  fun selectLesson(lessonId: String) {
    val lesson = allLessons.find { it.id == lessonId } ?: return
    initializedLastLesson = true
    _uiState.update {
      it.copy(
        selectedLessonLevel = lesson.level,
        selectedLessonId = lesson.id
      )
    }
    viewModelScope.launch {
      dataStore.setLastOpenedCppLesson(lesson.id)
    }
  }

  fun hasNextLesson(currentLessonId: String): Boolean {
    val index = allLessons.indexOfFirst { it.id == currentLessonId }
    return index >= 0 && index + 1 < allLessons.size
  }

  fun hasPreviousLesson(currentLessonId: String): Boolean {
    val index = allLessons.indexOfFirst { it.id == currentLessonId }
    return index > 0
  }

  fun openNextLesson() {
    val currentIndex = allLessons.indexOfFirst { it.id == _uiState.value.selectedLessonId }
    if (currentIndex >= 0 && currentIndex + 1 < allLessons.size) {
      val next = allLessons[currentIndex + 1]
      _uiState.update {
        it.copy(
          selectedLessonLevel = next.level,
          selectedLessonId = next.id
        )
      }
      viewModelScope.launch {
        dataStore.setLastOpenedCppLesson(next.id)
      }
    }
  }

  fun openPreviousLesson() {
    val currentIndex = allLessons.indexOfFirst { it.id == _uiState.value.selectedLessonId }
    if (currentIndex > 0) {
      val prev = allLessons[currentIndex - 1]
      _uiState.update {
        it.copy(
          selectedLessonLevel = prev.level,
          selectedLessonId = prev.id
        )
      }
      viewModelScope.launch {
        dataStore.setLastOpenedCppLesson(prev.id)
      }
    }
  }

  fun toggleLessonCompleted(lessonId: String) {
    viewModelScope.launch {
      dataStore.toggleCppLessonCompleted(lessonId)
    }
  }

  fun selectLessonMcqOption(lessonId: String, optionIndex: Int) {
    if (_uiState.value.lessonMcqSubmittedIds.contains(lessonId)) return
    _uiState.update {
      it.copy(lessonMcqSelections = it.lessonMcqSelections + (lessonId to optionIndex))
    }
  }

  fun submitLessonMcq(lesson: CppLesson) {
    val state = _uiState.value
    if (state.lessonMcqSubmittedIds.contains(lesson.id)) return
    if (state.lessonMcqSelections[lesson.id] == null) return
    _uiState.update {
      it.copy(lessonMcqSubmittedIds = it.lessonMcqSubmittedIds + lesson.id)
    }
  }

  // ---- Practical Programs Actions ----
  fun selectProgramCategory(category: CppProgramCategory?) {
    val matching = if (category == null) allPrograms else allPrograms.filter { it.category == category }
    val currentStillIn = matching.any { it.id == _uiState.value.selectedProgramId }
    _uiState.update {
      it.copy(
        selectedProgramCategory = category,
        selectedProgramId = if (currentStillIn) it.selectedProgramId else matching.firstOrNull()?.id ?: it.selectedProgramId
      )
    }
  }

  fun onProgramSearchChanged(query: String) {
    _uiState.update { it.copy(programSearchQuery = query) }
  }

  fun selectProgram(programId: String) {
    _uiState.update { it.copy(selectedProgramId = programId) }
  }

  fun toggleProgramCompleted(programId: String) {
    viewModelScope.launch {
      dataStore.toggleCppProgramCompleted(programId)
    }
  }

  // ---- Coding Practice Actions ----
  fun selectPracticeDifficulty(difficulty: CppPracticeDifficulty?) {
    val list = if (difficulty == null) practiceProblems else practiceProblems.filter { it.difficulty == difficulty }
    val keepCurrent = list.any { it.id == _uiState.value.selectedPracticeProblemId }
    if (keepCurrent) {
      _uiState.update { it.copy(selectedPracticeDifficulty = difficulty) }
    } else {
      val next = list.firstOrNull()
      _uiState.update {
        it.copy(
          selectedPracticeDifficulty = difficulty,
          selectedPracticeProblemId = next?.id ?: it.selectedPracticeProblemId,
          practiceCodeInput = next?.starterCode ?: it.practiceCodeInput,
          practiceStdinInput = next?.sampleInput ?: it.practiceStdinInput,
          practiceRunStatus = "",
          practiceRunOutput = "",
          practiceRunError = "",
          practiceEvaluations = emptyList()
        )
      }
    }
  }

  fun selectPracticeProblem(problemId: String) {
    val problem = practiceProblems.find { it.id == problemId } ?: return
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        selectedPracticeProblemId = problem.id,
        practiceCodeInput = problem.starterCode,
        practiceStdinInput = problem.sampleInput,
        practiceRunStatus = "",
        practiceRunOutput = "",
        practiceRunError = "",
        practiceEvaluations = emptyList()
      )
    }
  }

  fun updatePracticeCode(code: String) {
    if (_uiState.value.practiceRunError.isNotBlank()) {
      Judge0CompilerService.clearLatestApiError()
    }
    _uiState.update {
      it.copy(
        practiceCodeInput = code,
        practiceRunError = "",
        practiceRunStatus = if (it.practiceRunError.isNotBlank()) "" else it.practiceRunStatus
      )
    }
  }

  fun updatePracticeStdin(stdin: String) {
    if (_uiState.value.practiceRunError.isNotBlank()) {
      Judge0CompilerService.clearLatestApiError()
    }
    _uiState.update {
      it.copy(
        practiceStdinInput = stdin,
        practiceRunError = "",
        practiceRunStatus = if (it.practiceRunError.isNotBlank()) "" else it.practiceRunStatus
      )
    }
  }

  fun clearPracticeOutput() {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        practiceRunStatus = "",
        practiceRunOutput = "",
        practiceRunError = "",
        practiceEvaluations = emptyList()
      )
    }
  }

  fun resetPracticeProblemCode() {
    val problem = practiceProblems.find { it.id == _uiState.value.selectedPracticeProblemId } ?: return
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        practiceCodeInput = problem.starterCode,
        practiceStdinInput = problem.sampleInput,
        practiceRunStatus = "",
        practiceRunOutput = "",
        practiceRunError = "",
        practiceEvaluations = emptyList()
      )
    }
  }

  fun runPracticeCode() {
    val snapshot = _uiState.value
    if (snapshot.isPracticeRunning) return
    if (snapshot.practiceCodeInput.isBlank()) {
      _uiState.update {
        it.copy(
          practiceRunStatus = "Validation Error",
          practiceRunError = "Source code cannot be empty.",
          practiceRunOutput = ""
        )
      }
      return
    }

    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        isPracticeRunning = true,
        practiceRunStatus = "Running sample input on Judge0 GCC 14.1.0...",
        practiceRunOutput = "",
        practiceRunError = "",
        practiceEvaluations = emptyList()
      )
    }

    viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
      try {
        val result = compilerExecutor(snapshot.practiceCodeInput, snapshot.practiceStdinInput)
        val safeOutput = Judge0CompilerClient.capConsoleText(result.output)
        val safeErrText = Judge0CompilerClient.capConsoleText(
          listOf(result.compilerError, result.runtimeError).filter { it.isNotBlank() }.joinToString("\n"),
          maxChars = Judge0CompilerClient.MAX_DISPLAY_ERROR_CHARS,
          maxLines = Judge0CompilerClient.MAX_DISPLAY_ERROR_LINES
        )
        _uiState.update {
          it.copy(
            isPracticeRunning = false,
            practiceRunStatus = result.statusDescription.ifBlank { if (result.success) "Accepted" else "Failed" },
            practiceRunOutput = safeOutput,
            practiceRunError = safeErrText
          )
        }
      } catch (e: CancellationException) {
        throw e
      } catch (t: Throwable) {
        _uiState.update {
          it.copy(
            isPracticeRunning = false,
            practiceRunStatus = "Execution Error",
            practiceRunError = t.message?.takeIf { msg -> msg.isNotBlank() }
              ?: "C++ execution failed unexpectedly (${t::class.java.simpleName})."
          )
        }
      }
    }
  }

  fun submitPracticeCode() {
    val snapshot = _uiState.value
    if (snapshot.isPracticeRunning) return
    val problem = practiceProblems.find { it.id == snapshot.selectedPracticeProblemId } ?: return

    if (snapshot.practiceCodeInput.isBlank()) {
      _uiState.update {
        it.copy(
          practiceRunStatus = "Validation Error",
          practiceRunError = "Write C++ code before submitting against test cases.",
          practiceEvaluations = emptyList()
        )
      }
      return
    }

    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        isPracticeRunning = true,
        practiceRunStatus = "Grading ${problem.testCases.size} test cases on Judge0...",
        practiceRunOutput = "",
        practiceRunError = "",
        practiceEvaluations = emptyList()
      )
    }

    viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
      val evaluations = mutableListOf<CppTestCaseEvaluation>()
      var firstCompilerError = ""

      try {
        problem.testCases.forEachIndexed { index, testCase ->
          if (firstCompilerError.isNotEmpty()) {
            evaluations.add(
              CppTestCaseEvaluation(
                label = testCase.label,
                stdin = testCase.stdin,
                expectedOutput = testCase.expectedOutput,
                actualOutput = "",
                errorMessage = firstCompilerError,
                passed = false
              )
            )
            return@forEachIndexed
          }

          if (index > 0) {
            kotlinx.coroutines.delay(350L)
          }

          val res = compilerExecutor(snapshot.practiceCodeInput, testCase.stdin)
          if (res.compilerError.isNotBlank()) {
            firstCompilerError = res.compilerError
          }
          val err = listOf(res.compilerError, res.runtimeError).filter { it.isNotBlank() }.joinToString("\n")
          val normalizedActual = normalizeOutput(res.output)
          val normalizedExpected = normalizeOutput(testCase.expectedOutput)
          val passed = res.success && err.isBlank() && normalizedActual == normalizedExpected

          evaluations.add(
            CppTestCaseEvaluation(
              label = testCase.label,
              stdin = testCase.stdin,
              expectedOutput = testCase.expectedOutput,
              actualOutput = res.output.trimEnd(),
              errorMessage = err,
              passed = passed
            )
          )
        }

        val passedCount = evaluations.count { it.passed }
        val totalCount = evaluations.size
        val allPassed = totalCount > 0 && passedCount == totalCount

        _uiState.update {
          it.copy(
            isPracticeRunning = false,
            practiceEvaluations = evaluations,
            practiceRunStatus = if (allPassed) {
              "Accepted! All $passedCount/$totalCount test cases passed."
            } else {
              "Passed $passedCount/$totalCount test cases"
            },
            practiceRunError = firstCompilerError
          )
        }

        runCatching {
          dataStore.recordCppPracticeAttempt(
            CppPracticeHistoryEntry(
              problemId = problem.id,
              problemTitle = problem.title,
              passedCount = passedCount,
              totalCount = totalCount,
              timestampMillis = System.currentTimeMillis()
            )
          )
        }
      } catch (e: CancellationException) {
        throw e
      } catch (t: Throwable) {
        _uiState.update {
          it.copy(
            isPracticeRunning = false,
            practiceRunStatus = "Grading Error",
            practiceRunError = t.message?.takeIf { msg -> msg.isNotBlank() }
              ?: "Grading failed unexpectedly (${t::class.java.simpleName})."
          )
        }
      } finally {
        if (_uiState.value.isPracticeRunning) {
          _uiState.update { it.copy(isPracticeRunning = false) }
        }
      }
    }
  }

  private fun normalizeOutput(raw: String): String {
    return raw.replace("\r\n", "\n").lines().joinToString("\n") { it.trimEnd() }.trim()
  }

  // ---- Quiz Actions ----
  fun selectQuizLevel(level: CppLevel) {
    _uiState.update { it.copy(selectedQuizLevel = level) }
  }

  fun selectQuizOption(questionId: String, optionIndex: Int) {
    if (_uiState.value.quizSubmittedIds.contains(questionId)) return
    _uiState.update {
      it.copy(quizSelectedOptions = it.quizSelectedOptions + (questionId to optionIndex))
    }
  }

  fun submitQuizAnswer(question: CppQuizQuestion) {
    val state = _uiState.value
    if (state.quizSubmittedIds.contains(question.id)) return
    val selected = state.quizSelectedOptions[question.id] ?: return
    val isCorrect = selected == question.correctIndex

    _uiState.update {
      it.copy(quizSubmittedIds = it.quizSubmittedIds + question.id)
    }

    viewModelScope.launch {
      dataStore.recordCppQuizResult(question.id, isCorrect)
      val levelQuestions = allQuizQuestions.filter { it.level == question.level }
      val updatedCorrect = state.progress.correctQuizIds + if (isCorrect) setOf(question.id) else emptySet()
      val levelScore = levelQuestions.count { updatedCorrect.contains(it.id) }
      dataStore.updateCppQuizBestScore(question.level, levelScore)
    }
  }

  fun resetQuizLevel(level: CppLevel) {
    val levelIds = allQuizQuestions.filter { it.level == level }.map { it.id }.toSet()
    _uiState.update {
      it.copy(
        quizSelectedOptions = it.quizSelectedOptions - levelIds,
        quizSubmittedIds = it.quizSubmittedIds - levelIds
      )
    }
  }

  // ---- Interview Q&A Actions ----
  fun selectInterviewCategory(category: String) {
    _uiState.update { it.copy(selectedInterviewCategory = category) }
  }

  fun onInterviewSearchChanged(query: String) {
    _uiState.update { it.copy(interviewSearchQuery = query) }
  }

  fun toggleInterviewExpanded(questionId: String) {
    _uiState.update { state ->
      val updated = if (state.expandedInterviewIds.contains(questionId)) {
        state.expandedInterviewIds - questionId
      } else {
        state.expandedInterviewIds + questionId
      }
      state.copy(expandedInterviewIds = updated)
    }
  }

  // ---- C++ Online Compiler Actions ----
  fun openCodeInCompiler(title: String, code: String, stdin: String = "") {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update { state ->
      state.copy(
        activeTab = CppCourseTab.COMPILER,
        activeSampleCode = code,
        activeSampleStdin = stdin,
        compilerState = state.compilerState.copy(
          code = code,
          stdin = stdin,
          selectedSampleTitle = title,
          programOutput = "",
          compilerError = "",
          runtimeError = "",
          statusDescription = "",
          executionTimeSeconds = null,
          memoryKb = null,
          exitStatus = null,
          statusMessage = "Loaded \"$title\" into Pbrain C++ Compiler."
        )
      )
    }
  }

  fun updateCompilerCode(newCode: String) {
    val currentBefore = _uiState.value.compilerState
    if (currentBefore.compilerError.isNotBlank() || currentBefore.runtimeError.isNotBlank()) {
      Judge0CompilerService.clearLatestApiError()
    }
    _uiState.update { state ->
      val current = state.compilerState
      val hasError = current.compilerError.isNotBlank() || current.runtimeError.isNotBlank()
      state.copy(
        compilerState = current.copy(
          code = newCode,
          statusMessage = null,
          compilerError = if (hasError) "" else current.compilerError,
          runtimeError = if (hasError) "" else current.runtimeError,
          statusDescription = if (hasError) "" else current.statusDescription,
          exitStatus = if (hasError) null else current.exitStatus
        )
      )
    }
  }

  fun updateCompilerStdin(newStdin: String) {
    _uiState.update { state ->
      state.copy(compilerState = state.compilerState.copy(stdin = newStdin))
    }
  }

  fun clearCompilerCode() {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update { state ->
      state.copy(
        compilerState = state.compilerState.copy(
          code = "",
          programOutput = "",
          compilerError = "",
          runtimeError = "",
          statusDescription = "",
          executionTimeSeconds = null,
          memoryKb = null,
          exitStatus = null,
          interactiveSession = InteractiveSessionState(),
          statusMessage = "Editor cleared."
        )
      )
    }
  }

  fun clearCompilerOutput() {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update { state ->
      state.copy(
        compilerState = state.compilerState.copy(
          programOutput = "",
          compilerError = "",
          runtimeError = "",
          statusDescription = "",
          executionTimeSeconds = null,
          memoryKb = null,
          exitStatus = null,
          interactiveSession = InteractiveSessionState(),
          statusMessage = "Output cleared."
        )
      )
    }
  }

  fun resetCompilerCode() {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update { state ->
      state.copy(
        compilerState = state.compilerState.copy(
          code = state.activeSampleCode,
          stdin = state.activeSampleStdin,
          programOutput = "",
          compilerError = "",
          runtimeError = "",
          statusDescription = "",
          executionTimeSeconds = null,
          memoryKb = null,
          exitStatus = null,
          interactiveSession = InteractiveSessionState(),
          statusMessage = "Reset code to \"${state.compilerState.selectedSampleTitle}\"."
        )
      )
    }
  }

  fun runCompilerCode() {
    val current = _uiState.value.compilerState
    if (current.isRunning) return

    if (current.code.isBlank()) {
      _uiState.update { state ->
        state.copy(
          compilerState = state.compilerState.copy(
            isRunning = false,
            programOutput = "",
            compilerError = "Source code cannot be empty. Write or select a C++ program before clicking Run.",
            runtimeError = "",
            statusDescription = "Validation Error",
            executionTimeSeconds = null,
            memoryKb = null,
            exitStatus = null,
            interactiveSession = InteractiveSessionState(),
            statusMessage = "Validation failed — source code is empty."
          )
        )
      }
      return
    }

    Judge0CompilerService.clearLatestApiError()
    _uiState.update { state ->
      state.copy(
        compilerState = state.compilerState.copy(
          isRunning = true,
          programOutput = "",
          compilerError = "",
          runtimeError = "",
          statusDescription = "Compiling & running on Judge0...",
          executionTimeSeconds = null,
          memoryKb = null,
          exitStatus = null,
          interactiveSession = InteractiveSessionState(
            phase = InteractiveExecutionPhase.RUNNING,
            isRunning = true,
            statusSummary = "Executing C++..."
          ),
          statusMessage = "Submitting C++ code to Judge0 sandbox..."
        )
      )
    }

    viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.startSession(
          language = CompilerLanguage.CPP,
          rawCode = current.code,
          preFilledBatchStdin = current.stdin,
          executor = { _, code, stdin -> compilerExecutor(code, stdin) }
        )
        applyInteractiveSession(session)
      } catch (e: CancellationException) {
        throw e
      } catch (t: Throwable) {
        handleCompilerError(t)
      }
    }
  }

  fun submitInteractiveInput(inputLine: String) {
    val current = _uiState.value.compilerState
    if (current.isRunning || !current.interactiveSession.isWaitingForInput) return
    _uiState.update { state ->
      state.copy(
        compilerState = current.copy(
          isRunning = true,
          interactiveSession = current.interactiveSession.copy(
            phase = InteractiveExecutionPhase.RUNNING,
            isRunning = true,
            statusSummary = "Sending stdin..."
          ),
          statusMessage = "Sending input #${current.interactiveSession.pendingInputIndex}..."
        )
      )
    }
    viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.submitInput(
          language = CompilerLanguage.CPP,
          rawCode = current.code,
          currentSession = current.interactiveSession,
          userInput = inputLine,
          executor = { _, code, stdin -> compilerExecutor(code, stdin) }
        )
        applyInteractiveSession(session)
      } catch (e: CancellationException) {
        throw e
      } catch (t: Throwable) {
        handleCompilerError(t)
      }
    }
  }

  fun sendInteractiveEof() {
    val current = _uiState.value.compilerState
    if (current.isRunning || !current.interactiveSession.isWaitingForInput) return
    _uiState.update { state ->
      state.copy(
        compilerState = current.copy(
          isRunning = true,
          interactiveSession = current.interactiveSession.copy(
            phase = InteractiveExecutionPhase.RUNNING,
            isRunning = true,
            statusSummary = "Sending EOF..."
          )
        )
      )
    }
    viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.finishWithEof(
          language = CompilerLanguage.CPP,
          rawCode = current.code,
          currentSession = current.interactiveSession,
          executor = { _, code, stdin -> compilerExecutor(code, stdin) }
        )
        applyInteractiveSession(session)
      } catch (e: CancellationException) {
        throw e
      } catch (t: Throwable) {
        handleCompilerError(t)
      }
    }
  }

  private fun applyInteractiveSession(session: InteractiveSessionState) {
    val result = session.lastResult
    _uiState.update { state ->
      if (session.phase == InteractiveExecutionPhase.WAITING_FOR_INPUT) {
        state.copy(
          compilerState = state.compilerState.copy(
            isRunning = false,
            programOutput = result?.output.orEmpty(),
            compilerError = "",
            runtimeError = "",
            statusDescription = "Waiting for Input #${session.pendingInputIndex}",
            interactiveSession = session,
            statusMessage = session.statusSummary
          )
        )
      } else {
        val safeOutput = result?.output.orEmpty()
        val safeCompilerErr = result?.compilerError.orEmpty()
        val safeRuntimeErr = result?.runtimeError.orEmpty()
        state.copy(
          compilerState = state.compilerState.copy(
            isRunning = false,
            compilerVersion = result?.compilerVersion?.ifBlank { state.compilerState.compilerVersion }
              ?: state.compilerState.compilerVersion,
            programOutput = safeOutput,
            compilerError = safeCompilerErr,
            runtimeError = safeRuntimeErr,
            statusDescription = result?.statusDescription.orEmpty(),
            executionTimeSeconds = result?.executionTimeSeconds,
            memoryKb = result?.memoryKb,
            exitStatus = result?.exitStatus,
            interactiveSession = session,
            statusMessage = when {
              safeCompilerErr.isNotEmpty() -> "${result?.statusDescription?.ifBlank { "Compilation Error" } ?: "Compilation Error"} — fix errors below."
              safeRuntimeErr.isNotEmpty() -> result?.statusDescription?.ifBlank { "Program ended with runtime error." } ?: "Runtime Error"
              result?.success == true -> "${result.statusDescription.ifBlank { "Accepted" }} • ${result.executionTimeSeconds ?: "0"}s"
              else -> result?.statusDescription?.ifBlank { "Execution finished." } ?: "Execution finished."
            }
          )
        )
      }
    }
  }

  private fun handleCompilerError(t: Throwable) {
    val msg = t.message?.takeIf { it.isNotBlank() }
      ?: "C++ execution failed unexpectedly (${t::class.java.simpleName})."
    _uiState.update { state ->
      state.copy(
        compilerState = state.compilerState.copy(
          isRunning = false,
          statusDescription = "Execution Error",
          runtimeError = msg,
          interactiveSession = state.compilerState.interactiveSession.copy(
            phase = InteractiveExecutionPhase.ERROR,
            isRunning = false,
            errorDetail = msg,
            statusSummary = "Execution Error"
          ),
          statusMessage = "Execution failed — inspect error details below."
        )
      )
    }
  }

  fun saveCurrentProgram(titleInput: String) {
    val state = _uiState.value
    val title = titleInput.trim().ifBlank { "My C++ Program" }
    val saved = CSavedProgram(
      id = UUID.randomUUID().toString(),
      title = title,
      code = state.compilerState.code,
      stdin = state.compilerState.stdin,
      savedAtMillis = System.currentTimeMillis(),
      languageId = CompilerLanguage.CPP.id
    )
    viewModelScope.launch {
      dataStore.saveCppProgram(saved)
    }
    _uiState.update { s ->
      s.copy(
        compilerState = s.compilerState.copy(
          statusMessage = "Saved \"$title\" to C++ saved programs."
        )
      )
    }
  }

  fun loadSavedProgram(program: CSavedProgram) {
    openCodeInCompiler(program.title, program.code, program.stdin)
  }

  fun deleteSavedProgram(programId: String) {
    viewModelScope.launch {
      dataStore.deleteCppSavedProgram(programId)
    }
  }

  fun completedLessonsCountForLevel(level: CppLevel): Int {
    val levelIds = allLessons.filter { it.level == level }.map { it.id }.toSet()
    return _uiState.value.progress.completedLessonIds.count { levelIds.contains(it) }
  }

  fun totalLessonsForLevel(level: CppLevel): Int {
    return allLessons.count { it.level == level }
  }

  fun overallCompletionPercent(): Int {
    val p = _uiState.value.progress
    val totalUnits = allLessons.size + allPrograms.size + practiceProblems.size + allQuizQuestions.size
    if (totalUnits == 0) return 0
    val completedUnits = p.completedLessonIds.size +
      p.completedProgramIds.size +
      p.solvedPracticeIds.size +
      p.correctQuizIds.size
    return ((completedUnits.toFloat() / totalUnits.toFloat()) * 100f).toInt().coerceIn(0, 100)
  }
}
