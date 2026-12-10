package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.network.Judge0CompilerClient
import kotlinx.coroutines.CancellationException
import com.example.data.CCourseModulesPart1
import com.example.data.CCourseModulesPart2
import com.example.data.CCourseProgramsData
import com.example.data.CCourseTestsData
import com.example.data.CExtendedProgressDataStore
import com.example.data.CHistoryAndOverviewData
import com.example.data.CInterviewData
import com.example.data.CLessonsAdvancedPart1
import com.example.data.CLessonsAdvancedPart2
import com.example.data.CLessonsBeginnerPart1
import com.example.data.CLessonsBeginnerPart2
import com.example.data.CLessonsIntermediatePart1
import com.example.data.CLessonsIntermediatePart2
import com.example.data.CMiniProjectsData
import com.example.data.CPracticeAndQuizData
import com.example.data.CProgramsPart1Data
import com.example.data.CProgramsPart2Data
import com.example.data.CProgressDataStore
import com.example.model.CCompilerUiState
import com.example.model.CCourseProgress
import com.example.model.CCourseTab
import com.example.model.CExerciseLevel
import com.example.model.CExerciseQuestion
import com.example.model.CExtendedProgress
import com.example.model.CHistoryInfo
import com.example.model.CInterviewQuestion
import com.example.model.CLesson
import com.example.model.CLevel
import com.example.model.CMiniProject
import com.example.model.CModule
import com.example.model.CPracticalProgram
import com.example.model.CPracticeDifficulty
import com.example.model.CPracticeHistoryEntry
import com.example.model.CPracticeProblem
import com.example.model.CProgramCategory
import com.example.model.CQuestionType
import com.example.model.CQuizQuestion
import com.example.model.CSavedProgram
import com.example.model.CStructuredProgram
import com.example.model.CTestCaseEvaluation
import com.example.model.CompilerLanguage
import com.example.network.CodeExecutionResult
import com.example.network.InteractiveExecutionPhase
import com.example.network.InteractiveSessionState
import com.example.network.InteractiveStdinSessionRunner
import com.example.network.Judge0CompilerService
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CCourseUiState(
  val activeTab: CCourseTab = CCourseTab.HOME,
  // Classic Kannada C Curriculum & Dual-Mode Switches
  val useKannadaModulesMode: Boolean = false,
  val useClassicProgramsMode: Boolean = false,
  val useClassicPracticeTestMode: Boolean = false,
  val selectedModuleId: String = "m1",
  val selectedTopicId: String = "m1_t1",
  val lessonSearchQuery: String = "",
  val showKannadaMeanings: Boolean = true,
  val selectedProgramId: String = "cp_1",
  val programSearchQuery: String = "",
  val selectedExerciseLevel: CExerciseLevel = CExerciseLevel.BEGINNER,
  val selectedQuestionType: CQuestionType? = null,
  val selectedOptions: Map<String, Int> = emptyMap(),
  val fillBlankInputs: Map<String, String> = emptyMap(),
  val submittedQuestionIds: Set<String> = emptySet(),
  // Expanded 138-Lesson C Syllabus
  val selectedLessonLevel: CLevel = CLevel.BEGINNER,
  val selectedLessonId: String = "c_b_01",
  val lessonMcqSelections: Map<String, Int> = emptyMap(),
  val lessonMcqSubmittedIds: Set<String> = emptySet(),
  // Expanded 100 Practical Programs
  val selectedProgramCategory: CProgramCategory? = null,
  val selectedStructuredProgramId: String = "c_p_001",
  // 10 C Mini Projects
  val selectedProjectId: String = "c_proj_01",
  val projectSearchQuery: String = "",
  // 12 Live-Graded Coding Practice Problems
  val selectedPracticeDifficulty: CPracticeDifficulty? = null,
  val selectedPracticeProblemId: String = "c_prac_01",
  val practiceCodeInput: String = "",
  val practiceStdinInput: String = "",
  val isPracticeRunning: Boolean = false,
  val practiceRunStatus: String = "",
  val practiceRunOutput: String = "",
  val practiceRunError: String = "",
  val practiceEvaluations: List<CTestCaseEvaluation> = emptyList(),
  // 45 Topic Quizzes
  val selectedQuizLevel: CLevel = CLevel.BEGINNER,
  val quizSelectedOptions: Map<String, Int> = emptyMap(),
  val quizSubmittedIds: Set<String> = emptySet(),
  // 100 Interview Q&As
  val selectedInterviewCategory: String = "All",
  val interviewSearchQuery: String = "",
  val expandedInterviewIds: Set<String> = setOf("c_iq_001"),
  // Shared Multi-Language Judge0 Compiler
  val compilerState: CCompilerUiState = CCompilerUiState(),
  val activeSampleCode: String = CCompilerUiState.DEFAULT_C_PROGRAM,
  val activeSampleStdin: String = "",
  // Persisted Progress
  val progress: CCourseProgress = CCourseProgress(),
  val extendedProgress: CExtendedProgress = CExtendedProgress()
)

class CCourseViewModel(
  application: Application,
  private val practiceCompilerExecutor: suspend (code: String, stdin: String) -> CodeExecutionResult
) : AndroidViewModel(application) {

  constructor(application: Application) : this(
    application = application,
    practiceCompilerExecutor = { code, stdin ->
      Judge0CompilerService.executeProgram(
        language = CompilerLanguage.C,
        code = code,
        stdin = stdin
      )
    }
  )

  private val dataStore = CProgressDataStore(application.applicationContext)
  private val extendedDataStore = CExtendedProgressDataStore(application.applicationContext)

  // Classic Kannada C Curriculum (preserved for existing learners & tests)
  val modules: List<CModule> = CCourseModulesPart1.modules + CCourseModulesPart2.modules
  val programs: List<CPracticalProgram> = CCourseProgramsData.programs
  val allQuestions: List<CExerciseQuestion> = CCourseTestsData.questions
  val totalLessonsCount: Int = modules.sumOf { it.topics.size }
  val totalProgramsCount: Int = programs.size

  // Expanded Complete C Module Data
  val historyInfo: CHistoryInfo = CHistoryAndOverviewData.info
  val beginnerLessons: List<CLesson> = CLessonsBeginnerPart1.lessons + CLessonsBeginnerPart2.lessons
  val intermediateLessons: List<CLesson> = CLessonsIntermediatePart1.lessons + CLessonsIntermediatePart2.lessons
  val advancedLessons: List<CLesson> = CLessonsAdvancedPart1.lessons + CLessonsAdvancedPart2.lessons
  val allLessons: List<CLesson> = beginnerLessons + intermediateLessons + advancedLessons
  val allStructuredPrograms: List<CStructuredProgram> = CProgramsPart1Data.programs + CProgramsPart2Data.programs
  val miniProjects: List<CMiniProject> = CMiniProjectsData.projects
  val practiceProblems: List<CPracticeProblem> = CPracticeAndQuizData.practiceProblems
  val allQuizQuestions: List<CQuizQuestion> = CPracticeAndQuizData.quizQuestions
  val allInterviewQuestions: List<CInterviewQuestion> = CInterviewData.questions
  val interviewCategories: List<String> = CInterviewData.categories

  private val _uiState = MutableStateFlow(
    CCourseUiState(
      practiceCodeInput = practiceProblems.firstOrNull()?.starterCode.orEmpty(),
      practiceStdinInput = practiceProblems.firstOrNull()?.sampleInput.orEmpty()
    )
  )
  val uiState: StateFlow<CCourseUiState> = _uiState.asStateFlow()

  private var initializedLastLesson = false

  init {
    viewModelScope.launch {
      dataStore.progressFlow.collect { savedProgress ->
        _uiState.update { it.copy(progress = savedProgress) }
      }
    }
    viewModelScope.launch {
      extendedDataStore.extendedProgressFlow.collect { savedExt ->
        _uiState.update { state ->
          if (!initializedLastLesson) {
            initializedLastLesson = true
            val resumed = allLessons.find { it.id == savedExt.lastOpenedLessonId }
            if (resumed != null) {
              state.copy(
                extendedProgress = savedExt,
                selectedLessonId = resumed.id,
                selectedLessonLevel = resumed.level
              )
            } else {
              state.copy(extendedProgress = savedExt)
            }
          } else {
            state.copy(extendedProgress = savedExt)
          }
        }
      }
    }
    viewModelScope.launch {
      Judge0CompilerService.apiErrorEventsFlow.collect { apiError ->
        if (apiError.httpCode in setOf(401, 403, 429)) {
          _uiState.update { state ->
            val current = state.compilerState
            val stillActive = Judge0CompilerService.latestApiErrorFlow.value?.httpCode == apiError.httpCode
            if (stillActive &&
              !current.isRunning &&
              current.programOutput.isBlank() &&
              current.runtimeError.isBlank() &&
              current.compilerError.isBlank()
            ) {
              state.copy(
                compilerState = current.copy(
                  statusDescription = apiError.statusLabel,
                  runtimeError = apiError.userMessage,
                  statusMessage = apiError.statusLabel
                )
              )
            } else {
              state
            }
          }
        }
      }
    }
  }

  fun selectTab(tab: CCourseTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun toggleKannadaMeanings() {
    _uiState.update { it.copy(showKannadaMeanings = !it.showKannadaMeanings) }
  }

  fun setKannadaModulesMode(enabled: Boolean) {
    _uiState.update { it.copy(useKannadaModulesMode = enabled) }
  }

  fun setClassicProgramsMode(enabled: Boolean) {
    _uiState.update { it.copy(useClassicProgramsMode = enabled) }
  }

  fun setClassicPracticeTestMode(enabled: Boolean) {
    _uiState.update { it.copy(useClassicPracticeTestMode = enabled) }
  }

  // ---- Home & Expanded 138 Lessons Actions ----
  fun openLevelFromHome(level: CLevel) {
    val firstForLevel = allLessons.firstOrNull { it.level == level } ?: return
    _uiState.update {
      it.copy(
        activeTab = CCourseTab.LESSONS,
        useKannadaModulesMode = false,
        selectedLessonLevel = level,
        selectedLessonId = firstForLevel.id
      )
    }
    viewModelScope.launch { extendedDataStore.setLastOpenedCLesson(firstForLevel.id) }
  }

  fun resumeLastLesson() {
    val lastId = _uiState.value.extendedProgress.lastOpenedLessonId
    val target = allLessons.find { it.id == lastId } ?: allLessons.first()
    _uiState.update {
      it.copy(
        activeTab = CCourseTab.LESSONS,
        useKannadaModulesMode = false,
        selectedLessonLevel = target.level,
        selectedLessonId = target.id
      )
    }
  }

  fun selectLessonLevel(level: CLevel) {
    val current = allLessons.find { it.id == _uiState.value.selectedLessonId }
    val next = if (current?.level == level) current else allLessons.firstOrNull { it.level == level }
    _uiState.update {
      it.copy(selectedLessonLevel = level, selectedLessonId = next?.id ?: it.selectedLessonId)
    }
    if (next != null) viewModelScope.launch { extendedDataStore.setLastOpenedCLesson(next.id) }
  }

  fun selectStructuredLesson(lessonId: String) {
    val lesson = allLessons.find { it.id == lessonId } ?: return
    _uiState.update {
      it.copy(selectedLessonLevel = lesson.level, selectedLessonId = lesson.id)
    }
    viewModelScope.launch { extendedDataStore.setLastOpenedCLesson(lesson.id) }
  }

  fun openLesson(lessonId: String) {
    val lesson = allLessons.find { it.id == lessonId } ?: return
    initializedLastLesson = true
    _uiState.update {
      it.copy(
        activeTab = CCourseTab.LESSONS,
        useKannadaModulesMode = false,
        lessonSearchQuery = "",
        selectedLessonLevel = lesson.level,
        selectedLessonId = lesson.id
      )
    }
    viewModelScope.launch { extendedDataStore.setLastOpenedCLesson(lesson.id) }
  }

  fun hasNextLesson(currentLessonId: String): Boolean {
    val idx = allLessons.indexOfFirst { it.id == currentLessonId }
    return idx >= 0 && idx + 1 < allLessons.size
  }

  fun hasPreviousLesson(currentLessonId: String): Boolean =
    allLessons.indexOfFirst { it.id == currentLessonId } > 0

  fun openNextLesson() {
    val idx = allLessons.indexOfFirst { it.id == _uiState.value.selectedLessonId }
    if (idx >= 0 && idx + 1 < allLessons.size) {
      val next = allLessons[idx + 1]
      _uiState.update { it.copy(selectedLessonLevel = next.level, selectedLessonId = next.id) }
      viewModelScope.launch { extendedDataStore.setLastOpenedCLesson(next.id) }
    }
  }

  fun openPreviousLesson() {
    val idx = allLessons.indexOfFirst { it.id == _uiState.value.selectedLessonId }
    if (idx > 0) {
      val prev = allLessons[idx - 1]
      _uiState.update { it.copy(selectedLessonLevel = prev.level, selectedLessonId = prev.id) }
      viewModelScope.launch { extendedDataStore.setLastOpenedCLesson(prev.id) }
    }
  }

  fun toggleStructuredLessonCompleted(lessonId: String) {
    viewModelScope.launch { extendedDataStore.toggleStructuredLessonCompleted(lessonId) }
  }

  fun selectLessonMcqOption(lessonId: String, optionIndex: Int) {
    if (_uiState.value.lessonMcqSubmittedIds.contains(lessonId)) return
    _uiState.update { it.copy(lessonMcqSelections = it.lessonMcqSelections + (lessonId to optionIndex)) }
  }

  fun submitLessonMcq(lesson: CLesson) {
    val state = _uiState.value
    if (state.lessonMcqSubmittedIds.contains(lesson.id) || state.lessonMcqSelections[lesson.id] == null) return
    _uiState.update { it.copy(lessonMcqSubmittedIds = it.lessonMcqSubmittedIds + lesson.id) }
  }

  // ---- Classic Lessons Actions ----
  fun onLessonSearchChanged(query: String) {
    _uiState.update { it.copy(lessonSearchQuery = query) }
  }

  fun selectModule(moduleId: String) {
    val module = modules.find { it.id == moduleId } ?: return
    val firstTopic = module.topics.firstOrNull()?.id ?: _uiState.value.selectedTopicId
    _uiState.update { it.copy(selectedModuleId = moduleId, selectedTopicId = firstTopic) }
  }

  fun selectLessonTopic(moduleId: String, topicId: String) {
    _uiState.update { it.copy(selectedModuleId = moduleId, selectedTopicId = topicId) }
  }

  fun toggleLessonCompleted(lessonId: String) {
    viewModelScope.launch { dataStore.toggleLessonCompleted(lessonId) }
  }

  // ---- Structured 100 + Classic 20 Programs Actions ----
  fun selectProgramCategory(category: CProgramCategory?) {
    val matching = if (category == null) allStructuredPrograms else allStructuredPrograms.filter { it.category == category }
    val keep = matching.any { it.id == _uiState.value.selectedStructuredProgramId }
    _uiState.update {
      it.copy(
        selectedProgramCategory = category,
        selectedStructuredProgramId = if (keep) it.selectedStructuredProgramId else matching.firstOrNull()?.id ?: it.selectedStructuredProgramId
      )
    }
  }

  fun selectStructuredProgram(programId: String) {
    _uiState.update { it.copy(selectedStructuredProgramId = programId) }
  }

  fun toggleStructuredProgramCompleted(programId: String) {
    viewModelScope.launch { extendedDataStore.toggleStructuredProgramCompleted(programId) }
  }

  fun onProgramSearchChanged(query: String) {
    _uiState.update { it.copy(programSearchQuery = query) }
  }

  fun selectProgram(programId: String) {
    _uiState.update { it.copy(selectedProgramId = programId) }
  }

  fun toggleProgramCompleted(programId: String) {
    viewModelScope.launch { dataStore.toggleProgramCompleted(programId) }
  }

  // ---- Mini Projects Actions ----
  fun onProjectSearchChanged(query: String) {
    _uiState.update { it.copy(projectSearchQuery = query) }
  }

  fun selectProject(projectId: String) {
    _uiState.update { it.copy(selectedProjectId = projectId) }
  }

  fun toggleProjectCompleted(projectId: String) {
    viewModelScope.launch { extendedDataStore.toggleProjectCompleted(projectId) }
  }

  // ---- Live-Graded C Coding Practice Actions ----
  fun selectPracticeDifficulty(difficulty: CPracticeDifficulty?) {
    val list = if (difficulty == null) practiceProblems else practiceProblems.filter { it.difficulty == difficulty }
    val keep = list.any { it.id == _uiState.value.selectedPracticeProblemId }
    if (keep) {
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
    if (_uiState.value.practiceRunError.isNotBlank()) Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        practiceCodeInput = code,
        practiceRunError = "",
        practiceRunStatus = if (it.practiceRunError.isNotBlank()) "" else it.practiceRunStatus
      )
    }
  }

  fun updatePracticeStdin(stdin: String) {
    if (_uiState.value.practiceRunError.isNotBlank()) Judge0CompilerService.clearLatestApiError()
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
      it.copy(practiceRunStatus = "", practiceRunOutput = "", practiceRunError = "", practiceEvaluations = emptyList())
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
        it.copy(practiceRunStatus = "Validation Error", practiceRunError = "C source code cannot be empty.", practiceRunOutput = "")
      }
      return
    }
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        isPracticeRunning = true,
        practiceRunStatus = "Compiling & running on Judge0 GCC...",
        practiceRunOutput = "",
        practiceRunError = "",
        practiceEvaluations = emptyList()
      )
    }
    viewModelScope.launch(Dispatchers.IO) {
      try {
        val result = practiceCompilerExecutor(snapshot.practiceCodeInput, snapshot.practiceStdinInput)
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
              ?: "C execution failed unexpectedly (${t::class.java.simpleName})."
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
        it.copy(practiceRunStatus = "Validation Error", practiceRunError = "Write C code before submitting.", practiceEvaluations = emptyList())
      }
      return
    }
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        isPracticeRunning = true,
        practiceRunStatus = "Grading ${problem.testCases.size} test cases on Judge0 GCC...",
        practiceRunOutput = "",
        practiceRunError = "",
        practiceEvaluations = emptyList()
      )
    }
    viewModelScope.launch(Dispatchers.IO) {
      val evaluations = mutableListOf<CTestCaseEvaluation>()
      var firstCompilerError = ""
      try {
        problem.testCases.forEachIndexed { idx, tc ->
          if (firstCompilerError.isNotEmpty()) {
            evaluations.add(CTestCaseEvaluation(tc.label, tc.stdin, tc.expectedOutput, "", firstCompilerError, false))
            return@forEachIndexed
          }
          if (idx > 0) delay(350L)
          val res = practiceCompilerExecutor(snapshot.practiceCodeInput, tc.stdin)
          if (res.compilerError.isNotBlank()) firstCompilerError = res.compilerError
          val err = listOf(res.compilerError, res.runtimeError).filter { it.isNotBlank() }.joinToString("\n")
          val passed = res.success && err.isBlank() && normalizeOutput(res.output) == normalizeOutput(tc.expectedOutput)
          evaluations.add(CTestCaseEvaluation(tc.label, tc.stdin, tc.expectedOutput, res.output.trimEnd(), err, passed))
        }
        val passedCount = evaluations.count { it.passed }
        val total = evaluations.size
        _uiState.update {
          it.copy(
            isPracticeRunning = false,
            practiceEvaluations = evaluations,
            practiceRunStatus = if (total > 0 && passedCount == total) "Accepted! All $passedCount/$total test cases passed." else "Passed $passedCount/$total test cases",
            practiceRunError = firstCompilerError
          )
        }
        runCatching {
          extendedDataStore.recordPracticeAttempt(
            CPracticeHistoryEntry(problem.id, problem.title, passedCount, total, System.currentTimeMillis())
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
        if (_uiState.value.isPracticeRunning) _uiState.update { it.copy(isPracticeRunning = false) }
      }
    }
  }

  private fun normalizeOutput(raw: String): String =
    raw.replace("\r\n", "\n").lines().joinToString("\n") { it.trimEnd() }.trim()

  // ---- Topic Quiz Actions (45 Questions) ----
  fun selectQuizLevel(level: CLevel) {
    _uiState.update { it.copy(selectedQuizLevel = level) }
  }

  fun selectQuizOption(questionId: String, optionIndex: Int) {
    if (_uiState.value.quizSubmittedIds.contains(questionId)) return
    _uiState.update { it.copy(quizSelectedOptions = it.quizSelectedOptions + (questionId to optionIndex)) }
  }

  fun submitQuizAnswer(question: CQuizQuestion) {
    val state = _uiState.value
    if (state.quizSubmittedIds.contains(question.id)) return
    val selected = state.quizSelectedOptions[question.id] ?: return
    val isCorrect = selected == question.correctIndex
    _uiState.update { it.copy(quizSubmittedIds = it.quizSubmittedIds + question.id) }
    viewModelScope.launch {
      extendedDataStore.recordQuizResult(question.id, isCorrect)
      val levelQs = allQuizQuestions.filter { it.level == question.level }
      val updatedCorrect = state.extendedProgress.correctQuizIds + if (isCorrect) setOf(question.id) else emptySet()
      extendedDataStore.updateQuizBestScore(question.level, levelQs.count { updatedCorrect.contains(it.id) })
    }
  }

  fun resetQuizLevel(level: CLevel) {
    val ids = allQuizQuestions.filter { it.level == level }.map { it.id }.toSet()
    _uiState.update {
      it.copy(quizSelectedOptions = it.quizSelectedOptions - ids, quizSubmittedIds = it.quizSubmittedIds - ids)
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
    _uiState.update { s ->
      val updated = if (s.expandedInterviewIds.contains(questionId)) s.expandedInterviewIds - questionId else s.expandedInterviewIds + questionId
      s.copy(expandedInterviewIds = updated)
    }
  }

  // ---- Classic Practice & Final Test Actions ----
  fun selectExerciseLevel(level: CExerciseLevel) {
    _uiState.update { it.copy(selectedExerciseLevel = level) }
  }

  fun selectQuestionTypeFilter(type: CQuestionType?) {
    _uiState.update { it.copy(selectedQuestionType = type) }
  }

  fun selectQuestionOption(questionId: String, optionIndex: Int) {
    if (_uiState.value.submittedQuestionIds.contains(questionId)) return
    _uiState.update { it.copy(selectedOptions = it.selectedOptions + (questionId to optionIndex)) }
  }

  fun updateFillBlankInput(questionId: String, answer: String) {
    if (_uiState.value.submittedQuestionIds.contains(questionId)) return
    _uiState.update { it.copy(fillBlankInputs = it.fillBlankInputs + (questionId to answer)) }
  }

  fun submitQuestionAnswer(question: CExerciseQuestion) {
    val state = _uiState.value
    if (state.submittedQuestionIds.contains(question.id)) return
    val isCorrect = when (question.type) {
      CQuestionType.MCQ, CQuestionType.FIND_OUTPUT, CQuestionType.DEBUGGING -> {
        val selected = state.selectedOptions[question.id] ?: return
        selected == question.correctOptionIndex
      }
      CQuestionType.FILL_BLANK -> {
        val typed = state.fillBlankInputs[question.id]?.trim().orEmpty()
        if (typed.isEmpty()) return
        typed.equals(question.fillBlankAnswer?.trim().orEmpty(), ignoreCase = true)
      }
      CQuestionType.CODING_CHALLENGE -> true
    }
    _uiState.update { it.copy(submittedQuestionIds = it.submittedQuestionIds + question.id) }
    viewModelScope.launch {
      dataStore.recordQuestionResult(question.id, isCorrect)
      if (question.level == CExerciseLevel.FINAL_TEST) {
        val finalQs = allQuestions.filter { it.level == CExerciseLevel.FINAL_TEST }
        val updatedCorrect = state.progress.correctQuestionIds + if (isCorrect) setOf(question.id) else emptySet()
        dataStore.updateFinalTestBestScore(finalQs.count { updatedCorrect.contains(it.id) })
      }
    }
  }

  fun resetPracticeSessionForLevel(level: CExerciseLevel) {
    val ids = allQuestions.filter { it.level == level }.map { it.id }.toSet()
    _uiState.update {
      it.copy(submittedQuestionIds = it.submittedQuestionIds - ids, selectedOptions = it.selectedOptions - ids, fillBlankInputs = it.fillBlankInputs - ids)
    }
  }

  // ---- Interactive Multi-Language Judge0 Compiler Actions ----
  fun selectCompilerLanguage(language: CompilerLanguage) {
    val current = _uiState.value.compilerState
    if (current.selectedLanguage == language) return
    val shouldReplace = current.code.isBlank() ||
      current.code.trim() == CCompilerUiState.DEFAULT_C_PROGRAM.trim() ||
      CompilerLanguage.entries.any { it.starterCode.trim() == current.code.trim() }
    val nextCode = if (shouldReplace) language.starterCode else current.code
    val nextStdin = if (shouldReplace) language.sampleStdin else current.stdin
    val nextTitle = if (shouldReplace) "${language.displayName} Starter" else current.selectedSampleTitle
    Judge0CompilerService.clearLatestApiError()
    _uiState.update { state ->
      state.copy(
        activeSampleCode = if (shouldReplace) language.starterCode else state.activeSampleCode,
        activeSampleStdin = if (shouldReplace) language.sampleStdin else state.activeSampleStdin,
        compilerState = state.compilerState.copy(
          selectedLanguage = language, compilerVersion = language.defaultCompilerVersion,
          code = nextCode, stdin = nextStdin, selectedSampleTitle = nextTitle,
          programOutput = "", compilerError = "", runtimeError = "", statusDescription = "",
          executionTimeSeconds = null, memoryKb = null, exitStatus = null,
          generatedPlots = emptyList(), plotlyCharts = emptyList(), dataTables = emptyList(),
          statusMessage = "Switched compiler to ${language.displayName} (${language.defaultCompilerVersion})."
        )
      )
    }
  }

  fun openCodeInCompiler(title: String, code: String, stdin: String = "", language: CompilerLanguage = CompilerLanguage.C) {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update { state ->
      state.copy(
        activeTab = CCourseTab.COMPILER, activeSampleCode = code, activeSampleStdin = stdin,
        compilerState = state.compilerState.copy(
          selectedLanguage = language, compilerVersion = language.defaultCompilerVersion,
          code = code, stdin = stdin, selectedSampleTitle = title,
          programOutput = "", compilerError = "", runtimeError = "", statusDescription = "",
          executionTimeSeconds = null, memoryKb = null, exitStatus = null,
          generatedPlots = emptyList(), plotlyCharts = emptyList(), dataTables = emptyList(),
          statusMessage = "Loaded \"$title\" into ${language.displayName} Compiler."
        )
      )
    }
  }

  fun updateCompilerCode(newCode: String) {
    val before = _uiState.value.compilerState
    if (before.compilerError.isNotBlank() || before.runtimeError.isNotBlank()) Judge0CompilerService.clearLatestApiError()
    _uiState.update { state ->
      val cur = state.compilerState
      val hasErr = cur.compilerError.isNotBlank() || cur.runtimeError.isNotBlank()
      state.copy(
        compilerState = cur.copy(
          code = newCode, statusMessage = null,
          compilerError = if (hasErr) "" else cur.compilerError,
          runtimeError = if (hasErr) "" else cur.runtimeError,
          statusDescription = if (hasErr) "" else cur.statusDescription,
          exitStatus = if (hasErr) null else cur.exitStatus
        )
      )
    }
  }

  fun clearCompilerCode() {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(compilerState = it.compilerState.copy(
        code = "", programOutput = "", compilerError = "", runtimeError = "", statusDescription = "",
        executionTimeSeconds = null, memoryKb = null, exitStatus = null,
        generatedPlots = emptyList(), plotlyCharts = emptyList(), dataTables = emptyList(),
        interactiveSession = InteractiveSessionState(),
        statusMessage = "Editor cleared."
      ))
    }
  }

  fun updateCompilerStdin(newStdin: String) {
    _uiState.update { it.copy(compilerState = it.compilerState.copy(stdin = newStdin)) }
  }

  fun clearCompilerOutput() {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(compilerState = it.compilerState.copy(
        programOutput = "", compilerError = "", runtimeError = "", statusDescription = "",
        executionTimeSeconds = null, memoryKb = null, exitStatus = null,
        generatedPlots = emptyList(), plotlyCharts = emptyList(), dataTables = emptyList(),
        interactiveSession = InteractiveSessionState(),
        statusMessage = "Output cleared."
      ))
    }
  }

  fun resetCompilerCode() {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(compilerState = it.compilerState.copy(
        code = it.activeSampleCode, stdin = it.activeSampleStdin,
        programOutput = "", compilerError = "", runtimeError = "", statusDescription = "",
        executionTimeSeconds = null, memoryKb = null, exitStatus = null,
        generatedPlots = emptyList(), plotlyCharts = emptyList(), dataTables = emptyList(),
        interactiveSession = InteractiveSessionState(),
        statusMessage = "Reset code to \"${it.compilerState.selectedSampleTitle}\"."
      ))
    }
  }

  fun runCompilerCode() {
    val current = _uiState.value.compilerState
    if (current.isRunning) return
    if (current.code.isBlank()) {
      _uiState.update {
        it.copy(compilerState = it.compilerState.copy(
          isRunning = false, programOutput = "",
          compilerError = "Source code cannot be empty. Write or select a ${current.selectedLanguage.displayName} program before clicking Run.",
          runtimeError = "", statusDescription = "Validation Error",
          executionTimeSeconds = null, memoryKb = null, exitStatus = null,
          interactiveSession = InteractiveSessionState(),
          statusMessage = "Validation failed — source code is empty."
        ))
      }
      return
    }
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(compilerState = it.compilerState.copy(
        isRunning = true, programOutput = "", compilerError = "", runtimeError = "",
        statusDescription = "Submitting & polling Judge0...",
        executionTimeSeconds = null, memoryKb = null, exitStatus = null,
        generatedPlots = emptyList(), plotlyCharts = emptyList(), dataTables = emptyList(),
        interactiveSession = InteractiveSessionState(
          phase = InteractiveExecutionPhase.RUNNING,
          isRunning = true,
          statusSummary = "Executing ${current.selectedLanguage.displayName}..."
        ),
        statusMessage = "Submitting ${current.selectedLanguage.displayName} code to Judge0 sandbox..."
      ))
    }
    viewModelScope.launch(Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.startSession(
          language = current.selectedLanguage,
          rawCode = current.code,
          preFilledBatchStdin = current.stdin,
          executor = { lang, code, stdin -> Judge0CompilerService.executeProgram(lang, code, stdin) }
        )
        applyInteractiveSession(session)
      } catch (e: CancellationException) {
        _uiState.update { state -> state.copy(compilerState = state.compilerState.copy(isRunning = false)) }
        throw e
      } catch (t: Throwable) {
        handleCompilerError(t)
      }
    }
  }

  fun submitInteractiveInput(inputLine: String) {
    val current = _uiState.value.compilerState
    if (current.isRunning || !current.interactiveSession.isWaitingForInput) return
    _uiState.update {
      it.copy(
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
    viewModelScope.launch(Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.submitInput(
          language = current.selectedLanguage,
          rawCode = current.code,
          currentSession = current.interactiveSession,
          userInput = inputLine,
          executor = { lang, code, stdin -> Judge0CompilerService.executeProgram(lang, code, stdin) }
        )
        applyInteractiveSession(session)
      } catch (e: CancellationException) {
        _uiState.update { state -> state.copy(compilerState = state.compilerState.copy(isRunning = false)) }
        throw e
      } catch (t: Throwable) {
        handleCompilerError(t)
      }
    }
  }

  fun sendInteractiveEof() {
    val current = _uiState.value.compilerState
    if (current.isRunning || !current.interactiveSession.isWaitingForInput) return
    _uiState.update {
      it.copy(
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
    viewModelScope.launch(Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.finishWithEof(
          language = current.selectedLanguage,
          rawCode = current.code,
          currentSession = current.interactiveSession,
          executor = { lang, code, stdin -> Judge0CompilerService.executeProgram(lang, code, stdin) }
        )
        applyInteractiveSession(session)
      } catch (e: CancellationException) {
        _uiState.update { state -> state.copy(compilerState = state.compilerState.copy(isRunning = false)) }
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
            generatedPlots = result?.generatedPlots.orEmpty(),
            plotlyCharts = result?.plotlyCharts.orEmpty(),
            dataTables = result?.dataTables.orEmpty(),
            interactiveSession = session,
            statusMessage = when {
              safeCompilerErr.isNotEmpty() -> "${result?.statusDescription?.ifBlank { "Compilation Error" } ?: "Compilation Error"} — fix the errors below."
              safeRuntimeErr.isNotEmpty() -> result?.statusDescription?.ifBlank { "Program ended with runtime error." } ?: "Runtime Error"
              result?.success == true -> buildString {
                append("${result.statusDescription.ifBlank { "Accepted" }} • ${result.executionTimeSeconds ?: "0"}s")
                if (result.generatedPlots.isNotEmpty()) append(" • ${result.generatedPlots.size} plot(s)")
                if (result.plotlyCharts.isNotEmpty()) append(" • ${result.plotlyCharts.size} interactive chart(s)")
                if (result.dataTables.isNotEmpty()) append(" • ${result.dataTables.size} table(s)")
              }
              else -> result?.statusDescription?.ifBlank { "Execution finished (Status ${result.exitStatus ?: "?"})." } ?: "Execution finished."
            }
          )
        )
      }
    }
  }

  private fun handleCompilerError(t: Throwable) {
    val msg = t.message?.takeIf { it.isNotBlank() }
      ?: "Execution failed unexpectedly (${t::class.java.simpleName})."
    _uiState.update { state ->
      state.copy(
        compilerState = state.compilerState.copy(
          isRunning = false,
          statusDescription = "Execution Error",
          runtimeError = msg,
          generatedPlots = emptyList(),
          plotlyCharts = emptyList(),
          dataTables = emptyList(),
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
    val title = titleInput.trim().ifBlank { "My ${state.compilerState.selectedLanguage.displayName} Program" }
    val saved = CSavedProgram(
      id = UUID.randomUUID().toString(), title = title, code = state.compilerState.code,
      stdin = state.compilerState.stdin, savedAtMillis = System.currentTimeMillis(),
      languageId = state.compilerState.selectedLanguage.id
    )
    viewModelScope.launch { dataStore.saveProgram(saved) }
    _uiState.update { it.copy(compilerState = it.compilerState.copy(statusMessage = "Saved \"$title\" to your completed programs.")) }
  }

  fun loadSavedProgram(program: CSavedProgram) {
    val language = CompilerLanguage.fromId(program.languageId) ?: CompilerLanguage.C
    openCodeInCompiler(program.title, program.code, program.stdin, language)
  }

  fun deleteSavedProgram(programId: String) {
    viewModelScope.launch { dataStore.deleteSavedProgram(programId) }
  }

  fun completedLessonsCountForLevel(level: CLevel): Int {
    val ids = allLessons.filter { it.level == level }.map { it.id }.toSet()
    return _uiState.value.extendedProgress.completedLessonIds.count { ids.contains(it) }
  }

  fun totalLessonsForLevel(level: CLevel): Int = allLessons.count { it.level == level }

  fun overallCompletionPercent(): Int {
    val ext = _uiState.value.extendedProgress
    val totalUnits = allLessons.size + allStructuredPrograms.size + miniProjects.size + practiceProblems.size + allQuizQuestions.size
    if (totalUnits == 0) return 0
    val completedUnits = ext.completedLessonIds.size +
      ext.completedProgramIds.size +
      ext.completedProjectIds.size +
      ext.solvedPracticeIds.size +
      ext.correctQuizIds.size
    return ((completedUnits.toFloat() / totalUnits.toFloat()) * 100f).toInt().coerceIn(0, 100)
  }
}
