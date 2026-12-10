package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.network.Judge0CompilerClient
import kotlinx.coroutines.CancellationException
import com.example.data.DataScienceInterviewData
import com.example.data.DataScienceLessonsPart1Data
import com.example.data.DataScienceLessonsPart2Data
import com.example.data.DataScienceLessonsPart3Data
import com.example.data.DataScienceLessonsPart4Data
import com.example.data.DataScienceLessonsPart5Data
import com.example.data.DataScienceOverviewData
import com.example.data.DataSciencePracticeAndProjectsData
import com.example.data.DataScienceProgramsData
import com.example.data.DataScienceProgressDataStore
import com.example.data.DataScienceQuizData
import com.example.model.CompilerLanguage
import com.example.model.DataScienceCourseProgress
import com.example.model.DataScienceCourseTab
import com.example.model.DsCodeLanguage
import com.example.model.DsInterviewCategory
import com.example.model.DsInterviewQuestion
import com.example.model.DsLesson
import com.example.model.DsLevel
import com.example.model.DsMiniProject
import com.example.model.DsModule
import com.example.model.DsOverviewInfo
import com.example.model.DsPracticalProgram
import com.example.model.DsPracticeEvaluation
import com.example.model.DsPracticeExercise
import com.example.model.DsPracticeType
import com.example.model.DsProgramCategory
import com.example.model.DsQuizQuestion
import com.example.model.DsSandboxUiState
import com.example.model.DsSavedScript
import com.example.network.CodeExecutionResult
import com.example.network.InteractiveExecutionPhase
import com.example.network.InteractiveSessionState
import com.example.network.InteractiveStdinSessionRunner
import com.example.network.Judge0CompilerService
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DsQuizSessionState(
  val level: DsLevel = DsLevel.BEGINNER,
  val retryWrongOnly: Boolean = false,
  val retryQuestionIds: List<String> = emptyList(),
  val currentIndex: Int = 0,
  val selectedOptionIndex: Int? = null,
  val isSubmitted: Boolean = false,
  val sessionCorrectCount: Int = 0,
  val sessionWrongIds: List<String> = emptyList(),
  val isFinished: Boolean = false
)

data class DataScienceCourseUiState(
  val activeTab: DataScienceCourseTab = DataScienceCourseTab.HOME,
  val selectedModule: DsModule? = null,
  val selectedLessonLevel: DsLevel? = null,
  val bookmarkedOnly: Boolean = false,
  val lessonSearchQuery: String = "",
  val selectedLessonId: String = "ds_t_01",
  val selectedProgramLangFilter: DsCodeLanguage? = null,
  val selectedProgramCategory: DsProgramCategory? = null,
  val programSearchQuery: String = "",
  val selectedProgramId: String? = null,
  val selectedProjectId: String? = null,
  val selectedPracticeType: DsPracticeType? = null,
  val selectedPracticeId: String = "ds_prac_01",
  val practiceCodeInput: String = "",
  val practiceEvaluation: DsPracticeEvaluation? = null,
  val practiceShowHint: Boolean = false,
  val practiceShowSolution: Boolean = false,
  val quizSession: DsQuizSessionState = DsQuizSessionState(),
  val selectedInterviewCategory: DsInterviewCategory? = null,
  val interviewSearchQuery: String = "",
  val expandedInterviewIds: Set<String> = setOf("ds_iq_01"),
  val sandboxState: DsSandboxUiState = DsSandboxUiState(),
  val progress: DataScienceCourseProgress = DataScienceCourseProgress()
)

class DataScienceCourseViewModel(
  application: Application,
  private val compilerExecutor: suspend (language: CompilerLanguage, code: String, stdin: String) -> CodeExecutionResult
) : AndroidViewModel(application) {

  constructor(application: Application) : this(
    application = application,
    compilerExecutor = { lang, code, stdin ->
      Judge0CompilerService.executeProgram(language = lang, code = code, stdin = stdin)
    }
  )

  private val progressDataStore = DataScienceProgressDataStore(application.applicationContext)

  val overviewInfo: DsOverviewInfo = DataScienceOverviewData.info

  val allLessons: List<DsLesson> =
    DataScienceLessonsPart1Data.lessons +
      DataScienceLessonsPart2Data.lessons +
      DataScienceLessonsPart3Data.lessons +
      DataScienceLessonsPart4Data.lessons +
      DataScienceLessonsPart5Data.lessons

  val allPrograms: List<DsPracticalProgram> = DataScienceProgramsData.programs
  val miniProjects: List<DsMiniProject> = DataSciencePracticeAndProjectsData.miniProjects
  val practiceExercises: List<DsPracticeExercise> = DataSciencePracticeAndProjectsData.practiceExercises
  val allQuizQuestions: List<DsQuizQuestion> = DataScienceQuizData.allQuestions
  val allInterviewQuestions: List<DsInterviewQuestion> = DataScienceInterviewData.questions

  private val _uiState = MutableStateFlow(DataScienceCourseUiState())
  val uiState: StateFlow<DataScienceCourseUiState> = _uiState.asStateFlow()

  private var resetTemplateCode: String = DsSandboxUiState.DEFAULT_PYTHON_CODE
  private var resetTemplateLang: DsCodeLanguage = DsCodeLanguage.PYTHON
  private var initializedLastLesson = false

  init {
    val firstEx = practiceExercises.first()
    _uiState.update {
      it.copy(
        selectedPracticeId = firstEx.id,
        practiceCodeInput = firstEx.starterCode
      )
    }
    viewModelScope.launch {
      progressDataStore.progressFlow.collect { savedProgress ->
        _uiState.update { state ->
          if (!initializedLastLesson) {
            initializedLastLesson = true
            val resumed = allLessons.find { it.id == savedProgress.lastOpenedLessonId }
            state.copy(
              progress = savedProgress,
              selectedLessonId = resumed?.id ?: state.selectedLessonId
            )
          } else {
            state.copy(progress = savedProgress)
          }
        }
      }
    }
  }

  fun selectTab(tab: DataScienceCourseTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  // --- Syllabus & Lessons ---
  fun selectModule(module: DsModule?) {
    _uiState.update { state ->
      val nextId = if (module != null) {
        val current = allLessons.find { it.id == state.selectedLessonId }
        if (current?.module == module) current.id
        else allLessons.firstOrNull { it.module == module }?.id ?: state.selectedLessonId
      } else {
        state.selectedLessonId
      }
      state.copy(selectedModule = module, selectedLessonId = nextId)
    }
  }

  fun selectLessonLevel(level: DsLevel?) {
    _uiState.update { state ->
      val nextId = if (level != null) {
        val matching = allLessons.filter {
          (state.selectedModule == null || it.module == state.selectedModule) && it.level == level
        }
        if (matching.any { it.id == state.selectedLessonId }) state.selectedLessonId
        else matching.firstOrNull()?.id ?: state.selectedLessonId
      } else {
        state.selectedLessonId
      }
      state.copy(selectedLessonLevel = level, selectedLessonId = nextId)
    }
  }

  fun toggleBookmarkedFilter() {
    _uiState.update { it.copy(bookmarkedOnly = !it.bookmarkedOnly) }
  }

  fun onLessonSearchQueryChange(query: String) {
    _uiState.update { it.copy(lessonSearchQuery = query) }
  }

  fun openLesson(lessonId: String) {
    val lesson = allLessons.find { it.id == lessonId } ?: return
    initializedLastLesson = true
    _uiState.update {
      it.copy(
        activeTab = DataScienceCourseTab.LESSONS,
        selectedModule = null,
        selectedLessonLevel = null,
        bookmarkedOnly = false,
        lessonSearchQuery = "",
        selectedLessonId = lesson.id
      )
    }
    viewModelScope.launch { progressDataStore.setLastOpenedLesson(lesson.id) }
  }

  fun resumeLastLesson() {
    val target = allLessons.find { it.id == _uiState.value.progress.lastOpenedLessonId } ?: allLessons.first()
    openLesson(target.id)
  }

  fun openModuleFromHome(module: DsModule) {
    val first = allLessons.firstOrNull { it.module == module } ?: allLessons.first()
    _uiState.update {
      it.copy(
        activeTab = DataScienceCourseTab.LESSONS,
        selectedModule = module,
        selectedLessonLevel = null,
        bookmarkedOnly = false,
        lessonSearchQuery = "",
        selectedLessonId = first.id
      )
    }
    viewModelScope.launch { progressDataStore.setLastOpenedLesson(first.id) }
  }

  fun openLevelFromHome(level: DsLevel) {
    val first = allLessons.firstOrNull { it.level == level } ?: allLessons.first()
    _uiState.update {
      it.copy(
        activeTab = DataScienceCourseTab.LESSONS,
        selectedModule = null,
        selectedLessonLevel = level,
        bookmarkedOnly = false,
        lessonSearchQuery = "",
        selectedLessonId = first.id
      )
    }
    viewModelScope.launch { progressDataStore.setLastOpenedLesson(first.id) }
  }

  fun toggleLessonCompleted(lessonId: String) {
    viewModelScope.launch { progressDataStore.toggleLessonCompleted(lessonId) }
  }

  fun toggleLessonBookmarked(lessonId: String) {
    viewModelScope.launch { progressDataStore.toggleLessonBookmarked(lessonId) }
  }

  fun openAdjacentLesson(delta: Int) {
    val state = _uiState.value
    val idx = allLessons.indexOfFirst { it.id == state.selectedLessonId }
    if (idx != -1) {
      val nextIdx = (idx + delta).coerceIn(0, allLessons.lastIndex)
      openLesson(allLessons[nextIdx].id)
    }
  }

  fun filteredLessons(): List<DsLesson> {
    val s = _uiState.value
    val q = s.lessonSearchQuery.trim().lowercase()
    return allLessons.filter { lesson ->
      val moduleOk = if (q.isNotEmpty()) true else (s.selectedModule == null || lesson.module == s.selectedModule)
      val levelOk = s.selectedLessonLevel == null || lesson.level == s.selectedLessonLevel
      val bookmarkOk = !s.bookmarkedOnly || s.progress.bookmarkedLessonIds.contains(lesson.id)
      val queryOk = q.isEmpty() ||
        lesson.topicName.lowercase().contains(q) ||
        lesson.introduction.lowercase().contains(q) ||
        lesson.definition.lowercase().contains(q) ||
        lesson.detailedExplanation.lowercase().contains(q) ||
        lesson.syntax.lowercase().contains(q) ||
        lesson.classifications.any {
          it.name.lowercase().contains(q) || it.description.lowercase().contains(q)
        } ||
        lesson.module.title.lowercase().contains(q)
      moduleOk && levelOk && bookmarkOk && queryOk
    }
  }

  // --- Practical Programs ---
  fun selectProgramLangFilter(lang: DsCodeLanguage?) {
    _uiState.update { it.copy(selectedProgramLangFilter = lang) }
  }

  fun selectProgramCategory(category: DsProgramCategory?) {
    _uiState.update { it.copy(selectedProgramCategory = category) }
  }

  fun onProgramSearchChange(query: String) {
    _uiState.update { it.copy(programSearchQuery = query) }
  }

  fun selectProgram(programId: String?) {
    _uiState.update { it.copy(selectedProgramId = programId) }
  }

  fun toggleProgramCompleted(programId: String) {
    viewModelScope.launch { progressDataStore.toggleProgramCompleted(programId) }
  }

  fun filteredPrograms(): List<DsPracticalProgram> {
    val s = _uiState.value
    val q = s.programSearchQuery.trim().lowercase()
    return allPrograms.filter { p ->
      val langOk = s.selectedProgramLangFilter == null || p.language == s.selectedProgramLangFilter
      val catOk = s.selectedProgramCategory == null || p.category == s.selectedProgramCategory
      val qOk = q.isEmpty() ||
        p.title.lowercase().contains(q) ||
        p.aim.lowercase().contains(q) ||
        p.category.label.lowercase().contains(q)
      langOk && catOk && qOk
    }
  }

  // --- Mini Projects ---
  fun selectProject(projectId: String?) {
    _uiState.update { it.copy(selectedProjectId = projectId) }
  }

  fun toggleProjectCompleted(projectId: String) {
    viewModelScope.launch { progressDataStore.toggleProjectCompleted(projectId) }
  }

  // --- Practice ---
  fun selectPracticeType(type: DsPracticeType?) {
    val list = if (type == null) practiceExercises else practiceExercises.filter { it.type == type }
    val first = list.firstOrNull()
    _uiState.update { state ->
      val keep = list.any { it.id == state.selectedPracticeId }
      if (keep || first == null) {
        state.copy(selectedPracticeType = type)
      } else {
        state.copy(
          selectedPracticeType = type,
          selectedPracticeId = first.id,
          practiceCodeInput = first.starterCode,
          practiceEvaluation = null,
          practiceShowHint = false,
          practiceShowSolution = false
        )
      }
    }
  }

  fun selectPracticeExercise(exerciseId: String) {
    val ex = practiceExercises.find { it.id == exerciseId } ?: return
    _uiState.update {
      it.copy(
        selectedPracticeId = ex.id,
        practiceCodeInput = ex.starterCode,
        practiceEvaluation = null,
        practiceShowHint = false,
        practiceShowSolution = false
      )
    }
  }

  fun updatePracticeCode(code: String) {
    _uiState.update { it.copy(practiceCodeInput = code, practiceEvaluation = null) }
  }

  fun togglePracticeHint() {
    _uiState.update { it.copy(practiceShowHint = !it.practiceShowHint) }
  }

  fun togglePracticeSolution() {
    _uiState.update { it.copy(practiceShowSolution = !it.practiceShowSolution) }
  }

  fun resetPracticeExercise() {
    val ex = practiceExercises.find { it.id == _uiState.value.selectedPracticeId } ?: return
    _uiState.update {
      it.copy(
        practiceCodeInput = ex.starterCode,
        practiceEvaluation = null
      )
    }
  }

  fun evaluateActivePractice() {
    val s = _uiState.value
    val ex = practiceExercises.find { it.id == s.selectedPracticeId } ?: return
    val result = DataSciencePracticeAndProjectsData.evaluatePracticeAttempt(ex, s.practiceCodeInput)
    _uiState.update { it.copy(practiceEvaluation = result) }
    if (result.passed) {
      viewModelScope.launch {
        progressDataStore.markPracticeCompleted(ex.id)
      }
    }
  }

  // --- Quizzes (150 MCQs with Retry Wrong Mode) ---
  fun startQuizSession(level: DsLevel) {
    _uiState.update {
      it.copy(
        quizSession = DsQuizSessionState(
          level = level,
          retryWrongOnly = false
        )
      )
    }
  }

  fun startRetryWrongQuizSession() {
    val session = _uiState.value.quizSession
    val pool = session.sessionWrongIds.ifEmpty {
      _uiState.value.progress.wrongQuizIds.toList()
    }
    if (pool.isEmpty()) return
    _uiState.update {
      it.copy(
        quizSession = DsQuizSessionState(
          level = session.level,
          retryWrongOnly = true,
          retryQuestionIds = pool
        )
      )
    }
  }

  fun activeQuizQuestions(): List<DsQuizQuestion> {
    val qs = _uiState.value.quizSession
    return if (qs.retryWrongOnly && qs.retryQuestionIds.isNotEmpty()) {
      val set = qs.retryQuestionIds.toSet()
      allQuizQuestions.filter { set.contains(it.id) }
    } else {
      allQuizQuestions.filter { it.level == qs.level }
    }
  }

  fun selectQuizOption(index: Int) {
    if (_uiState.value.quizSession.isSubmitted) return
    _uiState.update { it.copy(quizSession = it.quizSession.copy(selectedOptionIndex = index)) }
  }

  fun submitQuizAnswer() {
    val session = _uiState.value.quizSession
    if (session.isSubmitted || session.selectedOptionIndex == null) return
    val questions = activeQuizQuestions()
    val current = questions.getOrNull(session.currentIndex) ?: return
    val isCorrect = session.selectedOptionIndex == current.correctIndex

    val updatedCorrect = if (isCorrect) session.sessionCorrectCount + 1 else session.sessionCorrectCount
    val updatedWrongIds = if (isCorrect) session.sessionWrongIds else (session.sessionWrongIds + current.id).distinct()

    _uiState.update {
      it.copy(
        quizSession = session.copy(
          isSubmitted = true,
          sessionCorrectCount = updatedCorrect,
          sessionWrongIds = updatedWrongIds
        )
      )
    }
    viewModelScope.launch { progressDataStore.recordQuizResult(current.id, isCorrect) }
  }

  fun nextQuizQuestion() {
    val session = _uiState.value.quizSession
    val questions = activeQuizQuestions()
    if (session.currentIndex + 1 < questions.size) {
      _uiState.update {
        it.copy(
          quizSession = session.copy(
            currentIndex = session.currentIndex + 1,
            selectedOptionIndex = null,
            isSubmitted = false
          )
        )
      }
    } else {
      _uiState.update { it.copy(quizSession = session.copy(isFinished = true)) }
      if (!session.retryWrongOnly) {
        viewModelScope.launch {
          progressDataStore.updateQuizBestScore(session.level, session.sessionCorrectCount)
        }
      }
    }
  }

  fun restartQuizSession() {
    val qs = _uiState.value.quizSession
    if (qs.retryWrongOnly && qs.sessionWrongIds.isNotEmpty()) {
      startRetryWrongQuizSession()
    } else {
      startQuizSession(qs.level)
    }
  }

  // --- Interview Q&A ---
  fun selectInterviewCategory(cat: DsInterviewCategory?) {
    _uiState.update { it.copy(selectedInterviewCategory = cat) }
  }

  fun onInterviewSearchChange(query: String) {
    _uiState.update { it.copy(interviewSearchQuery = query) }
  }

  fun toggleInterviewExpanded(id: String) {
    _uiState.update { state ->
      val next = if (state.expandedInterviewIds.contains(id)) {
        state.expandedInterviewIds - id
      } else {
        state.expandedInterviewIds + id
      }
      state.copy(expandedInterviewIds = next)
    }
  }

  fun filteredInterviewQuestions(): List<DsInterviewQuestion> {
    val s = _uiState.value
    val q = s.interviewSearchQuery.trim().lowercase()
    return allInterviewQuestions.filter { item ->
      val catOk = s.selectedInterviewCategory == null || item.category == s.selectedInterviewCategory
      val qOk = q.isEmpty() ||
        item.question.lowercase().contains(q) ||
        item.answer.lowercase().contains(q)
      catOk && qOk
    }
  }

  // --- Live Sandbox Runner (Python & R) ---
  fun selectSandboxLanguage(language: DsCodeLanguage) {
    val sample = when (language) {
      DsCodeLanguage.PYTHON -> DsSandboxUiState.DEFAULT_PYTHON_CODE
      DsCodeLanguage.R -> """scores <- c(78, 85, 92, 88, 95, 72)
cat("Mean:", mean(scores), "| Median:", median(scores), "| SD:", round(sd(scores), 2), "\n")"""
    }
    openInLiveRunner(
      title = "${language.label} Data Science Starter",
      language = language,
      code = sample
    )
  }

  fun updateSandboxCode(code: String) {
    _uiState.update {
      it.copy(sandboxState = it.sandboxState.copy(code = code, statusMessage = null))
    }
  }

  fun updateSandboxStdin(stdin: String) {
    _uiState.update {
      it.copy(sandboxState = it.sandboxState.copy(stdin = stdin))
    }
  }

  fun openInLiveRunner(
    title: String,
    language: DsCodeLanguage,
    code: String,
    stdin: String = ""
  ) {
    resetTemplateCode = code
    resetTemplateLang = language
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        activeTab = DataScienceCourseTab.SANDBOX,
        sandboxState = DsSandboxUiState(
          selectedTitle = title,
          language = language,
          code = code,
          stdin = stdin,
          interactiveSession = InteractiveSessionState(),
          statusMessage = "Loaded '$title' (${language.label}) into Live Runner."
        )
      )
    }
  }

  fun resetSandboxCode() {
    _uiState.update {
      it.copy(
        sandboxState = it.sandboxState.copy(
          language = resetTemplateLang,
          code = resetTemplateCode,
          output = "",
          errorMessage = "",
          generatedPlots = emptyList(),
          plotlyCharts = emptyList(),
          dataTables = emptyList(),
          interactiveSession = InteractiveSessionState(),
          statusMessage = "Reset back to template."
        )
      )
    }
  }

  fun clearSandboxOutput() {
    _uiState.update {
      it.copy(
        sandboxState = it.sandboxState.copy(
          output = "",
          errorMessage = "",
          generatedPlots = emptyList(),
          plotlyCharts = emptyList(),
          dataTables = emptyList(),
          interactiveSession = InteractiveSessionState(),
          statusMessage = "Output cleared."
        )
      )
    }
  }

  fun runSandboxCode() {
    val sb = _uiState.value.sandboxState
    if (sb.isRunning) return
    if (sb.code.isBlank()) {
      _uiState.update {
        it.copy(
          sandboxState = sb.copy(
            errorMessage = "Source code cannot be empty.",
            generatedPlots = emptyList(),
            plotlyCharts = emptyList(),
            dataTables = emptyList(),
            interactiveSession = InteractiveSessionState(
              phase = InteractiveExecutionPhase.ERROR,
              errorDetail = "Source code cannot be empty.",
              statusSummary = "Validation Error"
            ),
            statusMessage = "Validation failed."
          )
        )
      }
      return
    }

    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        sandboxState = sb.copy(
          isRunning = true,
          output = "",
          errorMessage = "",
          generatedPlots = emptyList(),
          plotlyCharts = emptyList(),
          dataTables = emptyList(),
          interactiveSession = InteractiveSessionState(
            phase = InteractiveExecutionPhase.RUNNING,
            isRunning = true,
            statusSummary = "Executing ${sb.language.label}..."
          ),
          statusMessage = "Executing ${sb.language.label} on Judge0..."
        )
      )
    }

    val targetCompiler = when (sb.language) {
      DsCodeLanguage.PYTHON -> CompilerLanguage.PYTHON
      DsCodeLanguage.R -> CompilerLanguage.R
    }

    viewModelScope.launch(Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.startSession(
          language = targetCompiler,
          rawCode = sb.code,
          preFilledBatchStdin = sb.stdin,
          executor = compilerExecutor
        )
        applySandboxSession(session)
      } catch (e: CancellationException) {
        _uiState.update { state ->
          state.copy(sandboxState = state.sandboxState.copy(isRunning = false))
        }
        throw e
      } catch (t: Throwable) {
        handleSandboxError(t)
      }
    }
  }

  fun submitSandboxInteractiveInput(inputLine: String) {
    val sb = _uiState.value.sandboxState
    if (sb.isRunning || !sb.interactiveSession.isWaitingForInput) return
    val targetCompiler = when (sb.language) {
      DsCodeLanguage.PYTHON -> CompilerLanguage.PYTHON
      DsCodeLanguage.R -> CompilerLanguage.R
    }
    _uiState.update {
      it.copy(
        sandboxState = sb.copy(
          isRunning = true,
          interactiveSession = sb.interactiveSession.copy(
            phase = InteractiveExecutionPhase.RUNNING,
            isRunning = true,
            statusSummary = "Sending input #${sb.interactiveSession.pendingInputIndex}..."
          ),
          statusMessage = "Sending input #${sb.interactiveSession.pendingInputIndex}..."
        )
      )
    }
    viewModelScope.launch(Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.submitInput(
          language = targetCompiler,
          rawCode = sb.code,
          currentSession = sb.interactiveSession,
          userInput = inputLine,
          executor = compilerExecutor
        )
        applySandboxSession(session)
      } catch (e: CancellationException) {
        _uiState.update { state ->
          state.copy(sandboxState = state.sandboxState.copy(isRunning = false))
        }
        throw e
      } catch (t: Throwable) {
        handleSandboxError(t)
      }
    }
  }

  fun sendSandboxInteractiveEof() {
    val sb = _uiState.value.sandboxState
    if (sb.isRunning || !sb.interactiveSession.isWaitingForInput) return
    val targetCompiler = when (sb.language) {
      DsCodeLanguage.PYTHON -> CompilerLanguage.PYTHON
      DsCodeLanguage.R -> CompilerLanguage.R
    }
    _uiState.update {
      it.copy(
        sandboxState = sb.copy(
          isRunning = true,
          interactiveSession = sb.interactiveSession.copy(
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
          language = targetCompiler,
          rawCode = sb.code,
          currentSession = sb.interactiveSession,
          executor = compilerExecutor
        )
        applySandboxSession(session)
      } catch (e: CancellationException) {
        _uiState.update { state ->
          state.copy(sandboxState = state.sandboxState.copy(isRunning = false))
        }
        throw e
      } catch (t: Throwable) {
        handleSandboxError(t)
      }
    }
  }

  private fun applySandboxSession(session: InteractiveSessionState) {
    val result = session.lastResult
    _uiState.update { state ->
      if (session.phase == InteractiveExecutionPhase.WAITING_FOR_INPUT) {
        state.copy(
          sandboxState = state.sandboxState.copy(
            isRunning = false,
            output = result?.output.orEmpty(),
            errorMessage = "",
            interactiveSession = session,
            statusMessage = session.statusSummary
          )
        )
      } else {
        val safeOutput = Judge0CompilerClient.capConsoleText(result?.output.orEmpty().trimEnd())
        val err = Judge0CompilerClient.capConsoleText(
          listOfNotNull(result?.compilerError, result?.runtimeError)
            .filter { it.isNotBlank() }
            .joinToString("\n"),
          maxChars = Judge0CompilerClient.MAX_DISPLAY_ERROR_CHARS,
          maxLines = Judge0CompilerClient.MAX_DISPLAY_ERROR_LINES
        )
        state.copy(
          sandboxState = state.sandboxState.copy(
            isRunning = false,
            output = safeOutput,
            errorMessage = err,
            generatedPlots = result?.generatedPlots.orEmpty(),
            plotlyCharts = result?.plotlyCharts.orEmpty(),
            dataTables = result?.dataTables.orEmpty(),
            interactiveSession = session,
            statusMessage = when {
              err.isNotBlank() -> result?.statusDescription?.ifBlank { "Execution Error" } ?: "Execution Error"
              result?.success == true -> buildString {
                append("${result.statusDescription.ifBlank { "Accepted" }} • ${result.executionTimeSeconds ?: "0"}s")
                if (result.generatedPlots.isNotEmpty()) append(" • ${result.generatedPlots.size} plot(s)")
                if (result.plotlyCharts.isNotEmpty()) append(" • ${result.plotlyCharts.size} interactive chart(s)")
                if (result.dataTables.isNotEmpty()) append(" • ${result.dataTables.size} table(s)")
              }
              else -> result?.statusDescription?.ifBlank { "Finished" } ?: "Finished"
            }
          )
        )
      }
    }
  }

  private fun handleSandboxError(t: Throwable) {
    val msg = t.message?.takeIf { msg -> msg.isNotBlank() }
      ?: "Execution failed unexpectedly (${t::class.java.simpleName})."
    _uiState.update { state ->
      state.copy(
        sandboxState = state.sandboxState.copy(
          isRunning = false,
          errorMessage = msg,
          generatedPlots = emptyList(),
          plotlyCharts = emptyList(),
          dataTables = emptyList(),
          interactiveSession = state.sandboxState.interactiveSession.copy(
            phase = InteractiveExecutionPhase.ERROR,
            isRunning = false,
            errorDetail = msg,
            statusSummary = "Execution failed"
          ),
          statusMessage = "Execution failed"
        )
      )
    }
  }

  fun saveCurrentScript(title: String) {
    val cleanTitle = title.trim().ifBlank { "My DS Script" }
    val sb = _uiState.value.sandboxState
    val script = DsSavedScript(
      id = "ds_saved_${UUID.randomUUID()}",
      title = cleanTitle,
      language = sb.language,
      code = sb.code,
      stdin = sb.stdin,
      savedAtMillis = System.currentTimeMillis()
    )
    viewModelScope.launch { progressDataStore.saveScript(script) }
    _uiState.update {
      it.copy(sandboxState = sb.copy(selectedTitle = cleanTitle, statusMessage = "Saved '$cleanTitle' locally."))
    }
  }

  fun loadSavedScript(script: DsSavedScript) {
    openInLiveRunner(script.title, script.language, script.code, script.stdin)
  }

  fun deleteSavedScript(scriptId: String) {
    viewModelScope.launch { progressDataStore.deleteSavedScript(scriptId) }
  }

  // --- Progress Helpers ---
  fun completedLessonsCountForModule(module: DsModule): Int {
    val completed = _uiState.value.progress.completedLessonIds
    return allLessons.count { it.module == module && completed.contains(it.id) }
  }

  fun totalLessonsForModule(module: DsModule): Int =
    allLessons.count { it.module == module }

  fun completedLessonsCountForLevel(level: DsLevel): Int {
    val completed = _uiState.value.progress.completedLessonIds
    return allLessons.count { it.level == level && completed.contains(it.id) }
  }

  fun totalLessonsForLevel(level: DsLevel): Int =
    allLessons.count { it.level == level }

  fun remainingLessonsCount(): Int =
    (allLessons.size - _uiState.value.progress.completedLessonIds.size).coerceAtLeast(0)

  fun overallCompletionPercent(): Int {
    val p = _uiState.value.progress
    val totalItems = allLessons.size + allPrograms.size + miniProjects.size + practiceExercises.size + allQuizQuestions.size
    val doneItems = p.completedLessonIds.size + p.completedProgramIds.size + p.completedProjectIds.size + p.completedPracticeIds.size + p.correctQuizIds.size
    return if (totalItems == 0) 0 else ((doneItems * 100f) / totalItems).toInt().coerceIn(0, 100)
  }
}
