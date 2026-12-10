package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.network.Judge0CompilerClient
import kotlinx.coroutines.CancellationException
import com.example.data.MLHistoryAndOverviewData
import com.example.data.MLInterviewData
import com.example.data.MLLessonsPart1Data
import com.example.data.MLLessonsPart2Data
import com.example.data.MLLessonsPart3Data
import com.example.data.MLLessonsPart4Data
import com.example.data.MLLessonsPart5Data
import com.example.data.MLLessonsPart6Data
import com.example.data.MLLessonsPart7Data
import com.example.data.MLLessonsPart8Data
import com.example.data.MLLessonsPart9Data
import com.example.data.MLPracticeAndQuizData
import com.example.data.MLProgramsData
import com.example.data.MLProgressDataStore
import com.example.data.MLProjectsData
import com.example.model.CCompilerUiState
import com.example.model.CSavedProgram
import com.example.model.CompilerLanguage
import com.example.model.MLCourseProgress
import com.example.model.MLCourseTab
import com.example.model.MLHistoryInfo
import com.example.model.MLInterviewQuestion
import com.example.model.MLLesson
import com.example.model.MLLevel
import com.example.model.MLModule
import com.example.model.MLPracticalProject
import com.example.model.MLPracticeDifficulty
import com.example.model.MLPracticeHistoryEntry
import com.example.model.MLPracticeProblem
import com.example.model.MLProgramCategory
import com.example.model.MLQuizQuestion
import com.example.model.MLStructuredProgram
import com.example.model.MLTestCaseEvaluation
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

private const val DEFAULT_ML_PYTHON_CODE = """# Machine Learning in Python: Simple Linear Predictor
study_hours = [1.0, 2.0, 3.0, 4.0, 5.0]
exam_scores = [45.0, 55.0, 65.0, 75.0, 85.0]

xm = sum(study_hours) / len(study_hours)
ym = sum(exam_scores) / len(exam_scores)
slope = sum((x - xm) * (y - ym) for x, y in zip(study_hours, exam_scores)) / sum((x - xm) ** 2 for x in study_hours)
intercept = ym - slope * xm

test_hours = float(input().strip() or "6.0")
predicted = min(100.0, slope * test_hours + intercept)
print(f"Model: score = {slope:.2f} * hours + {intercept:.2f}")
print(f"Predicted Score for {test_hours:.1f} hours = {predicted:.2f}")"""

private const val DEFAULT_ML_PYTHON_STDIN = "6.0"

data class MLCourseUiState(
  val activeTab: MLCourseTab = MLCourseTab.HOME,
  // 100 Structured Lessons across 11 Modules & 3 Levels
  val selectedLessonModule: MLModule? = MLModule.MODULE_1,
  val selectedLessonLevel: MLLevel? = null,
  val selectedLessonId: String = "ml_t_01",
  val lessonSearchQuery: String = "",
  val lessonMcqSelections: Map<String, Int> = emptyMap(),
  val lessonMcqSubmittedKeys: Set<String> = emptySet(),
  // 30 Practical Python ML Programs
  val selectedProgramCategory: MLProgramCategory? = null,
  val selectedProgramId: String = "ml_p_01",
  val programSearchQuery: String = "",
  // 10 Practical ML Projects
  val selectedProjectId: String = "ml_proj_01",
  val projectSearchQuery: String = "",
  // 12 Live-Graded ML Coding Practice Problems
  val selectedPracticeDifficulty: MLPracticeDifficulty? = null,
  val selectedPracticeProblemId: String = "ml_prac_01",
  val practiceCodeInput: String = "",
  val practiceStdinInput: String = "",
  val isPracticeRunning: Boolean = false,
  val practiceRunStatus: String = "",
  val practiceRunOutput: String = "",
  val practiceRunError: String = "",
  val practiceEvaluations: List<MLTestCaseEvaluation> = emptyList(),
  // 45 Topic Quizzes (15 Beginner / 15 Intermediate / 15 Advanced)
  val selectedQuizLevel: MLLevel = MLLevel.BEGINNER,
  val quizSelectedOptions: Map<String, Int> = emptyMap(),
  val quizSubmittedIds: Set<String> = emptySet(),
  // 26 ML Interview Q&As
  val selectedInterviewCategory: String = "All",
  val interviewSearchQuery: String = "",
  val expandedInterviewIds: Set<String> = setOf("ml_iq_01"),
  // Shared Multi-Language Judge0 Python Compiler
  val compilerState: CCompilerUiState = CCompilerUiState(
    selectedLanguage = CompilerLanguage.PYTHON,
    compilerVersion = CompilerLanguage.PYTHON.defaultCompilerVersion,
    code = DEFAULT_ML_PYTHON_CODE,
    stdin = DEFAULT_ML_PYTHON_STDIN,
    selectedSampleTitle = "Linear Prediction Starter"
  ),
  val activeSampleCode: String = DEFAULT_ML_PYTHON_CODE,
  val activeSampleStdin: String = DEFAULT_ML_PYTHON_STDIN,
  // Persisted DataStore Progress
  val progress: MLCourseProgress = MLCourseProgress()
)

class MLCourseViewModel(
  application: Application,
  private val practiceCompilerExecutor: suspend (code: String, stdin: String) -> CodeExecutionResult
) : AndroidViewModel(application) {

  constructor(application: Application) : this(
    application = application,
    practiceCompilerExecutor = { code, stdin ->
      Judge0CompilerService.executeProgram(
        language = CompilerLanguage.PYTHON,
        code = code,
        stdin = stdin
      )
    }
  )

  private val progressDataStore = MLProgressDataStore(application.applicationContext)

  val historyInfo: MLHistoryInfo = MLHistoryAndOverviewData.info

  val allLessons: List<MLLesson> = (
    MLLessonsPart1Data.lessons +
      MLLessonsPart2Data.lessons +
      MLLessonsPart3Data.lessons +
      MLLessonsPart4Data.lessons +
      MLLessonsPart5Data.lessons +
      MLLessonsPart6Data.lessons +
      MLLessonsPart7Data.lessons +
      MLLessonsPart8Data.lessons +
      MLLessonsPart9Data.lessons
    ).sortedBy { it.number }

  val allPrograms: List<MLStructuredProgram> = MLProgramsData.programs
  val practicalProjects: List<MLPracticalProject> = MLProjectsData.projects
  val practiceProblems: List<MLPracticeProblem> = MLPracticeAndQuizData.practiceProblems
  val allQuizQuestions: List<MLQuizQuestion> = MLPracticeAndQuizData.quizQuestions
  val allInterviewQuestions: List<MLInterviewQuestion> = MLInterviewData.questions
  val interviewCategories: List<String> = MLInterviewData.categories

  private val _uiState = MutableStateFlow(
    MLCourseUiState(
      practiceCodeInput = practiceProblems.firstOrNull()?.starterCode.orEmpty(),
      practiceStdinInput = practiceProblems.firstOrNull()?.sampleInput.orEmpty()
    )
  )
  val uiState: StateFlow<MLCourseUiState> = _uiState.asStateFlow()

  private var initializedLastLesson = false

  init {
    viewModelScope.launch {
      progressDataStore.progressFlow.collect { saved ->
        _uiState.update { state ->
          if (!initializedLastLesson) {
            initializedLastLesson = true
            val resumed = allLessons.find { it.id == saved.lastOpenedLessonId }
            if (resumed != null) {
              state.copy(
                progress = saved,
                selectedLessonId = resumed.id,
                selectedLessonModule = resumed.module,
                selectedLessonLevel = null
              )
            } else {
              state.copy(progress = saved)
            }
          } else {
            state.copy(progress = saved)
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

  fun selectTab(tab: MLCourseTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  // ---- Home & 100-Lesson Navigation Actions ----
  fun openLevelFromHome(level: MLLevel) {
    val firstForLevel = allLessons.firstOrNull { it.level == level } ?: return
    initializedLastLesson = true
    _uiState.update {
      it.copy(
        activeTab = MLCourseTab.LESSONS,
        lessonSearchQuery = "",
        selectedLessonLevel = level,
        selectedLessonModule = null,
        selectedLessonId = firstForLevel.id
      )
    }
    viewModelScope.launch { progressDataStore.setLastOpenedLesson(firstForLevel.id) }
  }

  fun openModuleFromHome(module: MLModule) {
    val firstForModule = allLessons.firstOrNull { it.module == module } ?: return
    initializedLastLesson = true
    _uiState.update {
      it.copy(
        activeTab = MLCourseTab.LESSONS,
        lessonSearchQuery = "",
        selectedLessonModule = module,
        selectedLessonLevel = null,
        selectedLessonId = firstForModule.id
      )
    }
    viewModelScope.launch { progressDataStore.setLastOpenedLesson(firstForModule.id) }
  }

  fun resumeLastLesson() {
    val lastId = _uiState.value.progress.lastOpenedLessonId
    val target = allLessons.find { it.id == lastId } ?: allLessons.first()
    initializedLastLesson = true
    _uiState.update {
      it.copy(
        activeTab = MLCourseTab.LESSONS,
        lessonSearchQuery = "",
        selectedLessonModule = target.module,
        selectedLessonLevel = null,
        selectedLessonId = target.id
      )
    }
  }

  fun onLessonSearchChanged(query: String) {
    _uiState.update { it.copy(lessonSearchQuery = query) }
  }

  fun selectLessonModule(module: MLModule?) {
    val current = allLessons.find { it.id == _uiState.value.selectedLessonId }
    val next = if (module == null) {
      current ?: allLessons.first()
    } else if (current?.module == module) {
      current
    } else {
      allLessons.firstOrNull { it.module == module } ?: current ?: allLessons.first()
    }
    _uiState.update {
      it.copy(
        lessonSearchQuery = "",
        selectedLessonModule = module,
        selectedLessonLevel = if (module != null) null else it.selectedLessonLevel,
        selectedLessonId = next.id
      )
    }
    viewModelScope.launch { progressDataStore.setLastOpenedLesson(next.id) }
  }

  fun selectLessonLevel(level: MLLevel?) {
    val current = allLessons.find { it.id == _uiState.value.selectedLessonId }
    val next = if (level == null) {
      current ?: allLessons.first()
    } else if (current?.level == level) {
      current
    } else {
      allLessons.firstOrNull { it.level == level } ?: current ?: allLessons.first()
    }
    _uiState.update {
      it.copy(
        lessonSearchQuery = "",
        selectedLessonLevel = level,
        selectedLessonModule = if (level != null) null else it.selectedLessonModule,
        selectedLessonId = next.id
      )
    }
    viewModelScope.launch { progressDataStore.setLastOpenedLesson(next.id) }
  }

  fun selectLesson(lessonId: String) {
    val lesson = allLessons.find { it.id == lessonId } ?: return
    _uiState.update {
      it.copy(selectedLessonId = lesson.id)
    }
    viewModelScope.launch { progressDataStore.setLastOpenedLesson(lesson.id) }
  }

  fun openLesson(lessonId: String) {
    val lesson = allLessons.find { it.id == lessonId } ?: return
    initializedLastLesson = true
    _uiState.update {
      it.copy(
        activeTab = MLCourseTab.LESSONS,
        lessonSearchQuery = "",
        selectedLessonModule = lesson.module,
        selectedLessonLevel = null,
        selectedLessonId = lesson.id
      )
    }
    viewModelScope.launch { progressDataStore.setLastOpenedLesson(lesson.id) }
  }

  fun openProject(projectId: String) {
    val project = practicalProjects.find { it.id == projectId } ?: return
    _uiState.update {
      it.copy(
        activeTab = MLCourseTab.PROJECTS,
        projectSearchQuery = "",
        selectedProjectId = project.id
      )
    }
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
      _uiState.update {
        it.copy(
          lessonSearchQuery = "",
          selectedLessonModule = next.module,
          selectedLessonLevel = null,
          selectedLessonId = next.id
        )
      }
      viewModelScope.launch { progressDataStore.setLastOpenedLesson(next.id) }
    }
  }

  fun openPreviousLesson() {
    val idx = allLessons.indexOfFirst { it.id == _uiState.value.selectedLessonId }
    if (idx > 0) {
      val prev = allLessons[idx - 1]
      _uiState.update {
        it.copy(
          lessonSearchQuery = "",
          selectedLessonModule = prev.module,
          selectedLessonLevel = null,
          selectedLessonId = prev.id
        )
      }
      viewModelScope.launch { progressDataStore.setLastOpenedLesson(prev.id) }
    }
  }

  fun toggleLessonCompleted(lessonId: String) {
    viewModelScope.launch { progressDataStore.toggleLessonCompleted(lessonId) }
  }

  fun lessonMcqKey(lessonId: String, mcqIndex: Int): String = "${lessonId}_q$mcqIndex"

  fun selectLessonMcqOption(lessonId: String, mcqIndex: Int, optionIndex: Int) {
    val key = lessonMcqKey(lessonId, mcqIndex)
    if (_uiState.value.lessonMcqSubmittedKeys.contains(key)) return
    _uiState.update { it.copy(lessonMcqSelections = it.lessonMcqSelections + (key to optionIndex)) }
  }

  fun submitLessonMcq(lessonId: String, mcqIndex: Int) {
    val key = lessonMcqKey(lessonId, mcqIndex)
    val state = _uiState.value
    if (state.lessonMcqSubmittedKeys.contains(key) || state.lessonMcqSelections[key] == null) return
    _uiState.update { it.copy(lessonMcqSubmittedKeys = it.lessonMcqSubmittedKeys + key) }
  }

  // ---- 30 Structured ML Programs Actions ----
  fun selectProgramCategory(category: MLProgramCategory?) {
    val matching = if (category == null) allPrograms else allPrograms.filter { it.category == category }
    val keep = matching.any { it.id == _uiState.value.selectedProgramId }
    _uiState.update {
      it.copy(
        selectedProgramCategory = category,
        selectedProgramId = if (keep) it.selectedProgramId else matching.firstOrNull()?.id ?: it.selectedProgramId
      )
    }
  }

  fun selectProgram(programId: String) {
    _uiState.update { it.copy(selectedProgramId = programId) }
  }

  fun onProgramSearchChanged(query: String) {
    _uiState.update { it.copy(programSearchQuery = query) }
  }

  fun toggleProgramCompleted(programId: String) {
    viewModelScope.launch { progressDataStore.toggleProgramCompleted(programId) }
  }

  // ---- 10 Practical ML Projects Actions ----
  fun onProjectSearchChanged(query: String) {
    _uiState.update { it.copy(projectSearchQuery = query) }
  }

  fun selectProject(projectId: String) {
    _uiState.update { it.copy(selectedProjectId = projectId) }
  }

  fun toggleProjectCompleted(projectId: String) {
    viewModelScope.launch { progressDataStore.toggleProjectCompleted(projectId) }
  }

  // ---- Live-Graded Python ML Coding Practice Actions ----
  fun selectPracticeDifficulty(difficulty: MLPracticeDifficulty?) {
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
          practiceRunError = "Python source code cannot be empty.",
          practiceRunOutput = ""
        )
      }
      return
    }
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        isPracticeRunning = true,
        practiceRunStatus = "Running Python 3 on Judge0...",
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
              ?: "Python execution failed unexpectedly (${t::class.java.simpleName})."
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
          practiceRunError = "Write Python code before submitting.",
          practiceEvaluations = emptyList()
        )
      }
      return
    }
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        isPracticeRunning = true,
        practiceRunStatus = "Grading ${problem.testCases.size} test cases on Judge0 Python...",
        practiceRunOutput = "",
        practiceRunError = "",
        practiceEvaluations = emptyList()
      )
    }
    viewModelScope.launch(Dispatchers.IO) {
      val evaluations = mutableListOf<MLTestCaseEvaluation>()
      var firstCompilerError = ""
      try {
        problem.testCases.forEachIndexed { idx, tc ->
          if (firstCompilerError.isNotEmpty()) {
            evaluations.add(MLTestCaseEvaluation(tc.label, tc.stdin, tc.expectedOutput, "", firstCompilerError, false))
            return@forEachIndexed
          }
          if (idx > 0) delay(350L)
          val res = practiceCompilerExecutor(snapshot.practiceCodeInput, tc.stdin)
          if (res.compilerError.isNotBlank()) firstCompilerError = res.compilerError
          val err = listOf(res.compilerError, res.runtimeError).filter { it.isNotBlank() }.joinToString("\n")
          val passed = res.success && err.isBlank() && normalizeOutput(res.output) == normalizeOutput(tc.expectedOutput)
          evaluations.add(MLTestCaseEvaluation(tc.label, tc.stdin, tc.expectedOutput, res.output.trimEnd(), err, passed))
        }
        val passedCount = evaluations.count { it.passed }
        val total = evaluations.size
        _uiState.update {
          it.copy(
            isPracticeRunning = false,
            practiceEvaluations = evaluations,
            practiceRunStatus = if (total > 0 && passedCount == total) {
              "Accepted! All $passedCount/$total test cases passed."
            } else {
              "Passed $passedCount/$total test cases"
            },
            practiceRunError = firstCompilerError
          )
        }
        runCatching {
          progressDataStore.recordPracticeAttempt(
            MLPracticeHistoryEntry(problem.id, problem.title, passedCount, total, System.currentTimeMillis())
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

  private fun normalizeOutput(raw: String): String =
    raw.replace("\r\n", "\n").lines().joinToString("\n") { it.trimEnd() }.trim()

  // ---- 45 Topic Quizzes Actions ----
  fun selectQuizLevel(level: MLLevel) {
    _uiState.update { it.copy(selectedQuizLevel = level) }
  }

  fun selectQuizOption(questionId: String, optionIndex: Int) {
    if (_uiState.value.quizSubmittedIds.contains(questionId)) return
    _uiState.update { it.copy(quizSelectedOptions = it.quizSelectedOptions + (questionId to optionIndex)) }
  }

  fun submitQuizAnswer(question: MLQuizQuestion) {
    val state = _uiState.value
    if (state.quizSubmittedIds.contains(question.id)) return
    val selected = state.quizSelectedOptions[question.id] ?: return
    val isCorrect = selected == question.correctIndex
    _uiState.update { it.copy(quizSubmittedIds = it.quizSubmittedIds + question.id) }
    viewModelScope.launch {
      progressDataStore.recordQuizResult(question.id, isCorrect)
      val levelQs = allQuizQuestions.filter { it.level == question.level }
      val updatedCorrect = state.progress.correctQuizIds + if (isCorrect) setOf(question.id) else emptySet()
      progressDataStore.updateQuizBestScore(question.level, levelQs.count { updatedCorrect.contains(it.id) })
    }
  }

  fun resetQuizLevel(level: MLLevel) {
    val ids = allQuizQuestions.filter { it.level == level }.map { it.id }.toSet()
    _uiState.update {
      it.copy(
        quizSelectedOptions = it.quizSelectedOptions - ids,
        quizSubmittedIds = it.quizSubmittedIds - ids
      )
    }
  }

  // ---- 26 Interview Q&A Actions ----
  fun selectInterviewCategory(category: String) {
    _uiState.update { it.copy(selectedInterviewCategory = category) }
  }

  fun onInterviewSearchChanged(query: String) {
    _uiState.update { it.copy(interviewSearchQuery = query) }
  }

  fun toggleInterviewExpanded(questionId: String) {
    _uiState.update { s ->
      val updated = if (s.expandedInterviewIds.contains(questionId)) {
        s.expandedInterviewIds - questionId
      } else {
        s.expandedInterviewIds + questionId
      }
      s.copy(expandedInterviewIds = updated)
    }
  }

  // ---- Python Compiler Studio Actions ----
  fun selectCompilerLanguage(language: CompilerLanguage) {
    val current = _uiState.value.compilerState
    if (current.selectedLanguage == language) return
    val shouldReplace = current.code.isBlank() ||
      current.code.trim() == DEFAULT_ML_PYTHON_CODE.trim() ||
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
          selectedLanguage = language,
          compilerVersion = language.defaultCompilerVersion,
          code = nextCode,
          stdin = nextStdin,
          selectedSampleTitle = nextTitle,
          programOutput = "",
          compilerError = "",
          runtimeError = "",
          statusDescription = "",
          executionTimeSeconds = null,
          memoryKb = null,
          exitStatus = null,
          generatedPlots = emptyList(),
          statusMessage = "Switched compiler to ${language.displayName} (${language.defaultCompilerVersion})."
        )
      )
    }
  }

  fun openCodeInCompiler(
    title: String,
    code: String,
    stdin: String = "",
    language: CompilerLanguage = CompilerLanguage.PYTHON
  ) {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update { state ->
      state.copy(
        activeTab = MLCourseTab.COMPILER,
        activeSampleCode = code,
        activeSampleStdin = stdin,
        compilerState = state.compilerState.copy(
          selectedLanguage = language,
          compilerVersion = language.defaultCompilerVersion,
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
          generatedPlots = emptyList(),
          plotlyCharts = emptyList(),
          dataTables = emptyList(),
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
          code = newCode,
          statusMessage = null,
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
      it.copy(
        compilerState = it.compilerState.copy(
          code = "",
          programOutput = "",
          compilerError = "",
          runtimeError = "",
          statusDescription = "",
          executionTimeSeconds = null,
          memoryKb = null,
          exitStatus = null,
          generatedPlots = emptyList(),
          plotlyCharts = emptyList(),
          dataTables = emptyList(),
          interactiveSession = InteractiveSessionState(),
          statusMessage = "Editor cleared."
        )
      )
    }
  }

  fun updateCompilerStdin(newStdin: String) {
    _uiState.update { it.copy(compilerState = it.compilerState.copy(stdin = newStdin)) }
  }

  fun clearCompilerOutput() {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        compilerState = it.compilerState.copy(
          programOutput = "",
          compilerError = "",
          runtimeError = "",
          statusDescription = "",
          executionTimeSeconds = null,
          memoryKb = null,
          exitStatus = null,
          generatedPlots = emptyList(),
          plotlyCharts = emptyList(),
          dataTables = emptyList(),
          interactiveSession = InteractiveSessionState(),
          statusMessage = "Output cleared."
        )
      )
    }
  }

  fun resetCompilerCode() {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        compilerState = it.compilerState.copy(
          code = it.activeSampleCode,
          stdin = it.activeSampleStdin,
          programOutput = "",
          compilerError = "",
          runtimeError = "",
          statusDescription = "",
          executionTimeSeconds = null,
          memoryKb = null,
          exitStatus = null,
          generatedPlots = emptyList(),
          plotlyCharts = emptyList(),
          dataTables = emptyList(),
          interactiveSession = InteractiveSessionState(),
          statusMessage = "Reset code to \"${it.compilerState.selectedSampleTitle}\"."
        )
      )
    }
  }

  fun runCompilerCode() {
    val current = _uiState.value.compilerState
    if (current.isRunning) return
    if (current.code.isBlank()) {
      _uiState.update {
        it.copy(
          compilerState = it.compilerState.copy(
            isRunning = false,
            programOutput = "",
            compilerError = "Source code cannot be empty. Write or select a ${current.selectedLanguage.displayName} program before clicking Run.",
            runtimeError = "",
            statusDescription = "Validation Error",
            executionTimeSeconds = null,
            memoryKb = null,
            exitStatus = null,
            interactiveSession = InteractiveSessionState(
              phase = InteractiveExecutionPhase.ERROR,
              errorDetail = "Source code cannot be empty.",
              statusSummary = "Validation Error"
            ),
            statusMessage = "Validation failed — source code is empty."
          )
        )
      }
      return
    }
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        compilerState = it.compilerState.copy(
          isRunning = true,
          programOutput = "",
          compilerError = "",
          runtimeError = "",
          statusDescription = "Submitting & polling Judge0...",
          executionTimeSeconds = null,
          memoryKb = null,
          exitStatus = null,
          generatedPlots = emptyList(),
          plotlyCharts = emptyList(),
          dataTables = emptyList(),
          interactiveSession = InteractiveSessionState(
            phase = InteractiveExecutionPhase.RUNNING,
            isRunning = true,
            statusSummary = "Executing ${current.selectedLanguage.displayName}..."
          ),
          statusMessage = "Submitting ${current.selectedLanguage.displayName} code to Judge0 sandbox..."
        )
      )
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
            statusSummary = "Sending input #${current.interactiveSession.pendingInputIndex}..."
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
        val safeOutput = Judge0CompilerClient.capConsoleText(result?.output.orEmpty())
        val safeCompilerErr = Judge0CompilerClient.capConsoleText(
          result?.compilerError.orEmpty(),
          maxChars = Judge0CompilerClient.MAX_DISPLAY_ERROR_CHARS,
          maxLines = Judge0CompilerClient.MAX_DISPLAY_ERROR_LINES
        )
        val safeRuntimeErr = Judge0CompilerClient.capConsoleText(
          result?.runtimeError.orEmpty(),
          maxChars = Judge0CompilerClient.MAX_DISPLAY_ERROR_CHARS,
          maxLines = Judge0CompilerClient.MAX_DISPLAY_ERROR_LINES
        )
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
    val title = titleInput.trim().ifBlank { "My ML ${state.compilerState.selectedLanguage.displayName} Script" }
    val saved = CSavedProgram(
      id = UUID.randomUUID().toString(),
      title = title,
      code = state.compilerState.code,
      stdin = state.compilerState.stdin,
      savedAtMillis = System.currentTimeMillis(),
      languageId = state.compilerState.selectedLanguage.id
    )
    viewModelScope.launch { progressDataStore.saveProgram(saved) }
    _uiState.update {
      it.copy(compilerState = it.compilerState.copy(statusMessage = "Saved \"$title\" to your ML workspace."))
    }
  }

  fun loadSavedProgram(program: CSavedProgram) {
    val language = CompilerLanguage.fromId(program.languageId) ?: CompilerLanguage.PYTHON
    openCodeInCompiler(program.title, program.code, program.stdin, language)
  }

  fun deleteSavedProgram(programId: String) {
    viewModelScope.launch { progressDataStore.deleteSavedProgram(programId) }
  }

  // ---- Progress Counters ----
  fun completedLessonsCountForLevel(level: MLLevel): Int {
    val ids = allLessons.filter { it.level == level }.map { it.id }.toSet()
    return _uiState.value.progress.completedLessonIds.count { ids.contains(it) }
  }

  fun totalLessonsForLevel(level: MLLevel): Int = allLessons.count { it.level == level }

  fun completedLessonsCountForModule(module: MLModule): Int {
    val ids = allLessons.filter { it.module == module }.map { it.id }.toSet()
    return _uiState.value.progress.completedLessonIds.count { ids.contains(it) }
  }

  fun totalLessonsForModule(module: MLModule): Int = allLessons.count { it.module == module }

  fun overallCompletionPercent(): Int {
    val p = _uiState.value.progress
    val totalUnits = allLessons.size + allPrograms.size + practicalProjects.size + practiceProblems.size + allQuizQuestions.size
    if (totalUnits == 0) return 0
    val completedUnits = p.completedLessonIds.size +
      p.completedProgramIds.size +
      p.completedProjectIds.size +
      p.solvedPracticeIds.size +
      p.correctQuizIds.size
    return ((completedUnits.toFloat() / totalUnits.toFloat()) * 100f).toInt().coerceIn(0, 100)
  }
}
