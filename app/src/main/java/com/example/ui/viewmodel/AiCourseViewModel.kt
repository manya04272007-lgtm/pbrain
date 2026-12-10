package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.network.InteractiveExecutionPhase
import com.example.network.InteractiveSessionState
import com.example.network.InteractiveStdinSessionRunner
import com.example.network.Judge0CompilerClient
import kotlinx.coroutines.CancellationException
import com.example.data.AiInterviewAndCareerData
import com.example.data.AiLessonsM10M11Data
import com.example.data.AiLessonsM12M13Data
import com.example.data.AiLessonsM14M15Data
import com.example.data.AiLessonsM1M2Data
import com.example.data.AiLessonsM3M4Data
import com.example.data.AiLessonsM5Data
import com.example.data.AiLessonsM6Data
import com.example.data.AiLessonsM7Data
import com.example.data.AiLessonsM8Data
import com.example.data.AiLessonsM9Data
import com.example.data.AiOverviewData
import com.example.data.AiPracticeAndQuizData
import com.example.data.AiProgramsData
import com.example.data.AiProgressDataStore
import com.example.data.AiProjectsData
import com.example.data.aidb.AiCourseRepository
import com.example.data.aidb.AiModuleWithTopics
import com.example.data.aidb.PbrainAiDatabase
import com.example.model.AiCareerRoleInfo
import com.example.model.AiCourseOverviewInfo
import com.example.model.AiCourseProgress
import com.example.model.AiCourseTab
import com.example.model.AiInterviewQuestion
import com.example.model.AiLesson
import com.example.model.AiLevel
import com.example.model.AiModule
import com.example.model.AiPracticalProject
import com.example.model.AiPracticeDifficulty
import com.example.model.AiPracticeHistoryEntry
import com.example.model.AiPracticeProblem
import com.example.model.AiProgramCategory
import com.example.model.AiQuizQuestion
import com.example.model.AiStructuredProgram
import com.example.model.AiTestCaseEvaluation
import com.example.model.CCompilerUiState
import com.example.model.CSavedProgram
import com.example.model.CompilerLanguage
import com.example.network.CodeExecutionResult
import com.example.network.Judge0CompilerService
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

private const val DEFAULT_AI_PYTHON_CODE = """# AI in Python: Softmax Attention Score Calculator
import math

raw_scores = [float(x) for x in (input().strip() or "2.5 1.0 0.5").split()]
scaled = [s / math.sqrt(len(raw_scores)) for s in raw_scores]
max_s = max(scaled)
exps = [math.exp(s - max_s) for s in scaled]
total = sum(exps)
weights = [e / total for e in exps]

print("Scaled Logits:", [round(v, 3) for v in scaled])
print("Attention Weights:", [round(w, 4) for w in weights])
print(f"Top Attended Index: {weights.index(max(weights))}")"""

private const val DEFAULT_AI_PYTHON_STDIN = "2.5 1.0 0.5"

data class AiCourseUiState(
  val activeTab: AiCourseTab = AiCourseTab.HOME,
  val homeModuleSearchQuery: String = "",
  // 222 Structured Lessons across 15 Modules & 3 Levels
  val selectedLessonModule: AiModule? = AiModule.MODULE_1,
  val selectedLessonLevel: AiLevel? = null,
  val bookmarkedOnlyFilter: Boolean = false,
  val selectedLessonId: String = "ai_t_001",
  val lessonSearchQuery: String = "",
  val lessonMcqSelections: Map<String, Int> = emptyMap(),
  val lessonMcqSubmittedKeys: Set<String> = emptySet(),
  // 30 Practical Python AI Programs
  val selectedProgramCategory: AiProgramCategory? = null,
  val selectedProgramId: String = "ai_prog_01",
  val programSearchQuery: String = "",
  // 15 Practical AI Projects
  val selectedProjectId: String = "ai_proj_01",
  val projectSearchQuery: String = "",
  // 12 Live-Graded AI Coding Practice Problems
  val selectedPracticeDifficulty: AiPracticeDifficulty? = null,
  val selectedPracticeProblemId: String = "ai_prac_01",
  val practiceCodeInput: String = "",
  val practiceStdinInput: String = "",
  val isPracticeRunning: Boolean = false,
  val practiceRunStatus: String = "",
  val practiceRunOutput: String = "",
  val practiceRunError: String = "",
  val practiceEvaluations: List<AiTestCaseEvaluation> = emptyList(),
  // 45 Topic Quizzes (15 Beginner / 15 Intermediate / 15 Advanced)
  val selectedQuizLevel: AiLevel = AiLevel.BEGINNER,
  val quizSelectedOptions: Map<String, Int> = emptyMap(),
  val quizSubmittedIds: Set<String> = emptySet(),
  // 30 AI Interview Q&As + Career Prep
  val selectedInterviewCategory: String = "All",
  val interviewSearchQuery: String = "",
  val expandedInterviewIds: Set<String> = setOf("ai_iq_01"),
  // Shared Multi-Language Judge0 Python Compiler
  val compilerState: CCompilerUiState = CCompilerUiState(
    selectedLanguage = CompilerLanguage.PYTHON,
    compilerVersion = CompilerLanguage.PYTHON.defaultCompilerVersion,
    code = DEFAULT_AI_PYTHON_CODE,
    stdin = DEFAULT_AI_PYTHON_STDIN,
    selectedSampleTitle = "Softmax Attention Starter"
  ),
  val activeSampleCode: String = DEFAULT_AI_PYTHON_CODE,
  val activeSampleStdin: String = DEFAULT_AI_PYTHON_STDIN,
  val progress: AiCourseProgress = AiCourseProgress()
)

class AiCourseViewModel(
  application: Application,
  private val practiceCompilerExecutor: suspend (code: String, stdin: String) -> CodeExecutionResult
) : AndroidViewModel(application) {

  constructor(application: Application) : this(
    application = application,
    practiceCompilerExecutor = { code, stdin ->
      Judge0CompilerService.executeProgram(CompilerLanguage.PYTHON, code, stdin)
    }
  )

  private val progressDataStore = AiProgressDataStore(application.applicationContext)
  private val aiCourseRepository = AiCourseRepository(
    PbrainAiDatabase.getInstance(application.applicationContext).aiCourseDao()
  )

  val roomModulesWithTopics: StateFlow<List<AiModuleWithTopics>> =
    aiCourseRepository.modulesWithTopics.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList()
    )

  val overviewInfo: AiCourseOverviewInfo = AiOverviewData.info

  val allLessons: List<AiLesson> = AiCourseRepository.allCurriculumLessons()

  val allPrograms: List<AiStructuredProgram> = AiProgramsData.programs
  val practicalProjects: List<AiPracticalProject> = AiProjectsData.projects
  val practiceProblems: List<AiPracticeProblem> = AiPracticeAndQuizData.practiceProblems
  val allQuizQuestions: List<AiQuizQuestion> = AiPracticeAndQuizData.quizQuestions
  val allInterviewQuestions: List<AiInterviewQuestion> = AiInterviewAndCareerData.interviewQuestions
  val interviewCategories: List<String> =
    listOf("All") + allInterviewQuestions.map { it.category }.distinct()
  val careerRoles: List<AiCareerRoleInfo> = AiInterviewAndCareerData.careerRoles
  val developerSkills: List<Pair<String, List<String>>> = AiInterviewAndCareerData.developerSkills
  val learningRoadmapStages: List<Pair<String, String>> = AiInterviewAndCareerData.learningRoadmapStages

  private val _uiState = MutableStateFlow(
    AiCourseUiState(
      practiceCodeInput = practiceProblems.firstOrNull()?.starterCode.orEmpty(),
      practiceStdinInput = practiceProblems.firstOrNull()?.sampleInput.orEmpty()
    )
  )
  val uiState: StateFlow<AiCourseUiState> = _uiState.asStateFlow()

  private var initializedLastLesson = false

  init {
    viewModelScope.launch {
      aiCourseRepository.ensureSeeded()
    }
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
                selectedLessonLevel = null,
                bookmarkedOnlyFilter = false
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
            if (stillActive && !current.isRunning &&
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
            } else state
          }
        }
      }
    }
  }

  fun selectTab(tab: AiCourseTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun onHomeModuleSearchChanged(query: String) {
    _uiState.update { it.copy(homeModuleSearchQuery = query) }
  }

  // ---- Home & 222-Lesson Navigation Actions ----
  fun openLevelFromHome(level: AiLevel) {
    val firstForLevel = allLessons.firstOrNull { it.level == level } ?: return
    initializedLastLesson = true
    _uiState.update {
      it.copy(
        activeTab = AiCourseTab.LESSONS,
        lessonSearchQuery = "",
        selectedLessonLevel = level,
        selectedLessonModule = null,
        bookmarkedOnlyFilter = false,
        selectedLessonId = firstForLevel.id
      )
    }
    viewModelScope.launch {
      progressDataStore.setLastOpenedLesson(firstForLevel.id)
      aiCourseRepository.markTopicOpened(firstForLevel.id)
    }
  }

  fun openModuleFromHome(module: AiModule) {
    val firstForModule = allLessons.firstOrNull { it.module == module } ?: return
    initializedLastLesson = true
    _uiState.update {
      it.copy(
        activeTab = AiCourseTab.LESSONS,
        lessonSearchQuery = "",
        selectedLessonModule = module,
        selectedLessonLevel = null,
        bookmarkedOnlyFilter = false,
        selectedLessonId = firstForModule.id
      )
    }
    viewModelScope.launch {
      progressDataStore.setLastOpenedLesson(firstForModule.id)
      aiCourseRepository.markTopicOpened(firstForModule.id)
    }
  }

  fun openBookmarkedLessons() {
    val savedIds = _uiState.value.progress.bookmarkedLessonIds
    val firstSaved = allLessons.firstOrNull { savedIds.contains(it.id) }
    initializedLastLesson = true
    _uiState.update {
      it.copy(
        activeTab = AiCourseTab.LESSONS,
        lessonSearchQuery = "",
        selectedLessonModule = null,
        selectedLessonLevel = null,
        bookmarkedOnlyFilter = true,
        selectedLessonId = firstSaved?.id ?: it.selectedLessonId
      )
    }
  }

  fun resumeLastLesson() {
    val lastId = _uiState.value.progress.lastOpenedLessonId
    val target = allLessons.find { it.id == lastId } ?: allLessons.first()
    initializedLastLesson = true
    _uiState.update {
      it.copy(
        activeTab = AiCourseTab.LESSONS,
        lessonSearchQuery = "",
        selectedLessonModule = target.module,
        selectedLessonLevel = null,
        bookmarkedOnlyFilter = false,
        selectedLessonId = target.id
      )
    }
  }

  fun onLessonSearchChanged(query: String) {
    _uiState.update { it.copy(lessonSearchQuery = query) }
  }

  fun selectLessonModule(module: AiModule?) {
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
        bookmarkedOnlyFilter = false,
        selectedLessonId = next.id
      )
    }
    viewModelScope.launch {
      progressDataStore.setLastOpenedLesson(next.id)
      aiCourseRepository.markTopicOpened(next.id)
    }
  }

  fun selectLessonLevel(level: AiLevel?) {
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
        bookmarkedOnlyFilter = false,
        selectedLessonId = next.id
      )
    }
    viewModelScope.launch {
      progressDataStore.setLastOpenedLesson(next.id)
      aiCourseRepository.markTopicOpened(next.id)
    }
  }

  fun toggleBookmarkedOnlyFilter() {
    _uiState.update { state ->
      val nextFilter = !state.bookmarkedOnlyFilter
      val firstBookmarked = if (nextFilter) {
        allLessons.firstOrNull { state.progress.bookmarkedLessonIds.contains(it.id) }
      } else null
      state.copy(
        bookmarkedOnlyFilter = nextFilter,
        lessonSearchQuery = "",
        selectedLessonModule = if (nextFilter) null else state.selectedLessonModule,
        selectedLessonLevel = if (nextFilter) null else state.selectedLessonLevel,
        selectedLessonId = if (nextFilter && !state.progress.bookmarkedLessonIds.contains(state.selectedLessonId) && firstBookmarked != null) {
          firstBookmarked.id
        } else {
          state.selectedLessonId
        }
      )
    }
  }

  fun selectLesson(lessonId: String) {
    val lesson = allLessons.find { it.id == lessonId } ?: return
    _uiState.update { it.copy(selectedLessonId = lesson.id) }
    viewModelScope.launch {
      progressDataStore.setLastOpenedLesson(lesson.id)
      aiCourseRepository.markTopicOpened(lesson.id)
    }
  }

  fun openLesson(lessonId: String) {
    val lesson = allLessons.find { it.id == lessonId } ?: return
    initializedLastLesson = true
    _uiState.update {
      it.copy(
        activeTab = AiCourseTab.LESSONS,
        lessonSearchQuery = "",
        selectedLessonModule = lesson.module,
        selectedLessonLevel = null,
        bookmarkedOnlyFilter = false,
        selectedLessonId = lesson.id
      )
    }
    viewModelScope.launch {
      progressDataStore.setLastOpenedLesson(lesson.id)
      aiCourseRepository.markTopicOpened(lesson.id)
    }
  }

  fun openProject(projectId: String) {
    val project = practicalProjects.find { it.id == projectId } ?: return
    _uiState.update {
      it.copy(
        activeTab = AiCourseTab.PROJECTS,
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
          bookmarkedOnlyFilter = false,
          selectedLessonId = next.id
        )
      }
      viewModelScope.launch {
        progressDataStore.setLastOpenedLesson(next.id)
        aiCourseRepository.markTopicOpened(next.id)
      }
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
          bookmarkedOnlyFilter = false,
          selectedLessonId = prev.id
        )
      }
      viewModelScope.launch {
        progressDataStore.setLastOpenedLesson(prev.id)
        aiCourseRepository.markTopicOpened(prev.id)
      }
    }
  }

  fun toggleLessonCompleted(lessonId: String) {
    viewModelScope.launch {
      progressDataStore.toggleLessonCompleted(lessonId)
      aiCourseRepository.toggleTopicCompleted(lessonId)
    }
  }

  fun toggleLessonBookmarked(lessonId: String) {
    viewModelScope.launch {
      progressDataStore.toggleLessonBookmarked(lessonId)
      aiCourseRepository.toggleTopicBookmarked(lessonId)
    }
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

  // ---- 30 Structured AI Programs Actions ----
  fun selectProgramCategory(category: AiProgramCategory?) {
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
    viewModelScope.launch {
      progressDataStore.toggleProgramCompleted(programId)
      aiCourseRepository.toggleProgramCompleted(programId)
    }
  }

  // ---- 15 Practical AI Projects Actions ----
  fun onProjectSearchChanged(query: String) {
    _uiState.update { it.copy(projectSearchQuery = query) }
  }

  fun selectProject(projectId: String) {
    _uiState.update { it.copy(selectedProjectId = projectId) }
  }

  fun toggleProjectCompleted(projectId: String) {
    viewModelScope.launch {
      progressDataStore.toggleProjectCompleted(projectId)
      aiCourseRepository.toggleProjectCompleted(projectId)
    }
  }

  // ---- Live-Graded Python AI Coding Practice Actions ----
  fun selectPracticeDifficulty(difficulty: AiPracticeDifficulty?) {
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
      val evaluations = mutableListOf<AiTestCaseEvaluation>()
      var firstCompilerError = ""
      try {
        problem.testCases.forEachIndexed { idx, tc ->
          if (firstCompilerError.isNotEmpty()) {
            evaluations.add(AiTestCaseEvaluation(tc.label, tc.stdin, tc.expectedOutput, "", firstCompilerError, false))
            return@forEachIndexed
          }
          if (idx > 0) delay(350L)
          val res = practiceCompilerExecutor(snapshot.practiceCodeInput, tc.stdin)
          if (res.compilerError.isNotBlank()) firstCompilerError = res.compilerError
          val err = listOf(res.compilerError, res.runtimeError).filter { it.isNotBlank() }.joinToString("\n")
          val passed = res.success && err.isBlank() && normalizeOutput(res.output) == normalizeOutput(tc.expectedOutput)
          evaluations.add(AiTestCaseEvaluation(tc.label, tc.stdin, tc.expectedOutput, res.output.trimEnd(), err, passed))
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
            AiPracticeHistoryEntry(problem.id, problem.title, passedCount, total, System.currentTimeMillis())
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
  fun selectQuizLevel(level: AiLevel) {
    _uiState.update { it.copy(selectedQuizLevel = level) }
  }

  fun selectQuizOption(questionId: String, optionIndex: Int) {
    if (_uiState.value.quizSubmittedIds.contains(questionId)) return
    _uiState.update { it.copy(quizSelectedOptions = it.quizSelectedOptions + (questionId to optionIndex)) }
  }

  fun submitQuizAnswer(question: AiQuizQuestion) {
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

  fun resetQuizLevel(level: AiLevel) {
    val ids = allQuizQuestions.filter { it.level == level }.map { it.id }.toSet()
    _uiState.update {
      it.copy(
        quizSelectedOptions = it.quizSelectedOptions - ids,
        quizSubmittedIds = it.quizSubmittedIds - ids
      )
    }
  }

  // ---- 30 Interview Q&A Actions ----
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
      current.code.trim() == DEFAULT_AI_PYTHON_CODE.trim() ||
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
        activeTab = AiCourseTab.COMPILER,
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
    val title = titleInput.trim().ifBlank { "My AI ${state.compilerState.selectedLanguage.displayName} Script" }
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
      it.copy(compilerState = it.compilerState.copy(statusMessage = "Saved \"$title\" to your AI workspace."))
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
  fun completedLessonsCountForLevel(level: AiLevel): Int {
    val ids = allLessons.filter { it.level == level }.map { it.id }.toSet()
    return _uiState.value.progress.completedLessonIds.count { ids.contains(it) }
  }

  fun totalLessonsForLevel(level: AiLevel): Int = allLessons.count { it.level == level }

  fun completedLessonsCountForModule(module: AiModule): Int {
    val ids = allLessons.filter { it.module == module }.map { it.id }.toSet()
    return _uiState.value.progress.completedLessonIds.count { ids.contains(it) }
  }

  fun totalLessonsForModule(module: AiModule): Int = allLessons.count { it.module == module }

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
