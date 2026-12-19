package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.LinuxProgressDataStore
import com.example.data.LinuxTerminalEngine
import com.example.data.linuxdb.LinuxCourseRepository
import com.example.data.linuxdb.LinuxCurriculumCatalog
import com.example.model.CSavedProgram
import com.example.model.CompilerLanguage
import com.example.model.LinuxBatchInputCase
import com.example.model.LinuxCommandEntry
import com.example.model.LinuxCourseTab
import com.example.model.LinuxInterviewQuestion
import com.example.model.LinuxLesson
import com.example.model.LinuxLevel
import com.example.model.LinuxModule
import com.example.model.LinuxOverviewInfo
import com.example.model.LinuxPracticalProgram
import com.example.model.LinuxPracticalProject
import com.example.model.LinuxPracticeDifficulty
import com.example.model.LinuxPracticeHistoryEntry
import com.example.model.LinuxPracticeProblem
import com.example.model.LinuxProgramCategory
import com.example.model.LinuxQuizQuestion
import com.example.model.LinuxTestCaseResult
import com.example.network.CodeExecutionResult
import com.example.network.InteractiveExecutionPhase
import com.example.network.InteractiveSessionState
import com.example.network.InteractiveStdinSessionRunner
import com.example.network.Judge0CompilerClient
import com.example.network.Judge0CompilerService
import java.util.UUID
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class LinuxCourseViewModel(
  application: Application,
  private val repository: LinuxCourseRepository,
  private val progressDataStore: LinuxProgressDataStore,
  private val codeExecutor: suspend (CompilerLanguage, String, String) -> CodeExecutionResult
) : AndroidViewModel(application) {

  constructor(application: Application) : this(
    application = application,
    repository = LinuxCourseRepository(application.applicationContext),
    progressDataStore = LinuxProgressDataStore(application.applicationContext),
    codeExecutor = { lang, code, stdin ->
      Judge0CompilerService.executeProgram(language = lang, code = code, stdin = stdin)
    }
  )

  val overviewInfo: LinuxOverviewInfo = LinuxCurriculumCatalog.overviewInfo
  val allLessons: List<LinuxLesson> = LinuxCurriculumCatalog.allLessons
  val allCommands: List<LinuxCommandEntry> = LinuxCurriculumCatalog.allCommands
  val commandCategories: List<String> = LinuxCurriculumCatalog.commandCategories
  val allPrograms: List<LinuxPracticalProgram> = LinuxCurriculumCatalog.allPrograms
  val allProjects: List<LinuxPracticalProject> = LinuxCurriculumCatalog.allProjects
  val practiceProblems: List<LinuxPracticeProblem> = LinuxCurriculumCatalog.allPracticeProblems
  val allQuizQuestions: List<LinuxQuizQuestion> = LinuxCurriculumCatalog.allQuizQuestions
  val allInterviewQuestions: List<LinuxInterviewQuestion> = LinuxCurriculumCatalog.allInterviewQuestions
  val interviewCategories: List<String> = listOf("All") + allInterviewQuestions.map { it.category }.distinct()

  private val _uiState = MutableStateFlow(
    LinuxCourseUiState(
      practiceCodeInput = practiceProblems.firstOrNull()?.starterCode.orEmpty(),
      practiceStdinInput = practiceProblems.firstOrNull()?.testCases?.firstOrNull()?.stdin.orEmpty()
    )
  )
  val uiState: StateFlow<LinuxCourseUiState> = _uiState.asStateFlow()

  private val _roomLessons = MutableStateFlow(allLessons)
  val roomLessons: StateFlow<List<LinuxLesson>> = _roomLessons.asStateFlow()

  private var activeTerminalJob: Job? = null
  private var activePracticeJob: Job? = null
  private var initializedLastLesson = false

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
      _uiState.update { it.copy(isDatabaseReady = true) }
    }

    viewModelScope.launch {
      combine(
        progressDataStore.progressFlow,
        repository.observeAllTopics(),
        repository.observeAllProgramEntities(),
        repository.observeAllProjectEntities()
      ) { dsProgress, topicEntities, programEntities, projectEntities ->
        if (topicEntities.isNotEmpty()) {
          _roomLessons.value = topicEntities.map { it.toDomainModel() }
        }
        val mergedLessonsDone = dsProgress.completedLessonIds + topicEntities.filter { it.isCompleted }.map { it.id }
        val mergedBookmarks = dsProgress.bookmarkedLessonIds + topicEntities.filter { it.isBookmarked }.map { it.id }
        val mergedProgramsDone = dsProgress.completedProgramIds + programEntities.filter { it.isCompleted }.map { it.id }
        val mergedProjectsDone = dsProgress.completedProjectIds + projectEntities.filter { it.isCompleted }.map { it.id }
        val latestRoomOpened = topicEntities.filter { it.lastOpenedAtMillis > 0L }.maxByOrNull { it.lastOpenedAtMillis }?.id
        dsProgress.copy(
          completedLessonIds = mergedLessonsDone,
          bookmarkedLessonIds = mergedBookmarks,
          completedProgramIds = mergedProgramsDone,
          completedProjectIds = mergedProjectsDone,
          lastOpenedLessonId = latestRoomOpened ?: dsProgress.lastOpenedLessonId
        )
      }.collect { merged ->
        _uiState.update { state ->
          if (!initializedLastLesson) {
            initializedLastLesson = true
            val resumed = allLessons.find { it.id == merged.lastOpenedLessonId }
            if (resumed != null) {
              state.copy(
                progress = merged,
                selectedLessonId = resumed.id,
                selectedLessonModule = resumed.module,
                selectedLessonLevel = null
              )
            } else state.copy(progress = merged)
          } else {
            state.copy(progress = merged)
          }
        }
      }
    }
  }

  fun selectTab(tab: LinuxCourseTab) { _uiState.update { it.copy(activeTab = tab) } }

  fun openLevelFromHome(level: LinuxLevel) {
    val first = allLessons.firstOrNull { it.level == level } ?: return
    initializedLastLesson = true
    _uiState.update {
      it.copy(
        activeTab = LinuxCourseTab.LESSONS, lessonSearchQuery = "", bookmarkedOnly = false,
        selectedLessonLevel = level, selectedLessonModule = null, selectedLessonId = first.id
      )
    }
    recordLessonOpened(first.id)
  }

  fun openModuleFromHome(module: LinuxModule) {
    val first = allLessons.firstOrNull { it.module == module } ?: return
    initializedLastLesson = true
    _uiState.update {
      it.copy(
        activeTab = LinuxCourseTab.LESSONS, lessonSearchQuery = "", bookmarkedOnly = false,
        selectedLessonModule = module, selectedLessonLevel = null, selectedLessonId = first.id
      )
    }
    recordLessonOpened(first.id)
  }

  fun resumeLastLesson() {
    val target = allLessons.find { it.id == _uiState.value.progress.lastOpenedLessonId } ?: allLessons.first()
    openLesson(target.id)
  }

  fun onLessonSearchChanged(query: String) { _uiState.update { it.copy(lessonSearchQuery = query) } }

  fun toggleBookmarkedOnlyFilter() {
    _uiState.update { it.copy(bookmarkedOnly = !it.bookmarkedOnly, lessonSearchQuery = "") }
  }

  fun selectLessonModule(module: LinuxModule?) {
    val current = allLessons.find { it.id == _uiState.value.selectedLessonId }
    val next = when {
      module == null -> current ?: allLessons.first()
      current?.module == module -> current
      else -> allLessons.firstOrNull { it.module == module } ?: current ?: allLessons.first()
    }
    _uiState.update {
      it.copy(
        lessonSearchQuery = "", bookmarkedOnly = false, selectedLessonModule = module,
        selectedLessonLevel = if (module != null) null else it.selectedLessonLevel, selectedLessonId = next.id
      )
    }
    recordLessonOpened(next.id)
  }

  fun selectLessonLevel(level: LinuxLevel?) {
    val current = allLessons.find { it.id == _uiState.value.selectedLessonId }
    val next = when {
      level == null -> current ?: allLessons.first()
      current?.level == level -> current
      else -> allLessons.firstOrNull { it.level == level } ?: current ?: allLessons.first()
    }
    _uiState.update {
      it.copy(
        lessonSearchQuery = "", bookmarkedOnly = false, selectedLessonLevel = level,
        selectedLessonModule = if (level != null) null else it.selectedLessonModule, selectedLessonId = next.id
      )
    }
    recordLessonOpened(next.id)
  }

  fun selectLesson(lessonId: String) {
    val lesson = allLessons.find { it.id == lessonId } ?: return
    _uiState.update { it.copy(selectedLessonId = lesson.id) }
    recordLessonOpened(lesson.id)
  }

  fun openLesson(lessonId: String) {
    val lesson = allLessons.find { it.id == lessonId } ?: return
    initializedLastLesson = true
    _uiState.update {
      it.copy(
        activeTab = LinuxCourseTab.LESSONS, lessonSearchQuery = "", bookmarkedOnly = false,
        selectedLessonModule = lesson.module, selectedLessonLevel = null, selectedLessonId = lesson.id
      )
    }
    recordLessonOpened(lesson.id)
  }

  private fun recordLessonOpened(lessonId: String) {
    viewModelScope.launch {
      progressDataStore.setLastOpenedLesson(lessonId)
      repository.recordTopicOpened(lessonId)
    }
  }

  fun hasNextLesson(currentId: String): Boolean {
    val idx = allLessons.indexOfFirst { it.id == currentId }
    return idx >= 0 && idx + 1 < allLessons.size
  }

  fun hasPreviousLesson(currentId: String): Boolean = allLessons.indexOfFirst { it.id == currentId } > 0

  fun openNextLesson() {
    val idx = allLessons.indexOfFirst { it.id == _uiState.value.selectedLessonId }
    if (idx >= 0 && idx + 1 < allLessons.size) openLesson(allLessons[idx + 1].id)
  }

  fun openPreviousLesson() {
    val idx = allLessons.indexOfFirst { it.id == _uiState.value.selectedLessonId }
    if (idx > 0) openLesson(allLessons[idx - 1].id)
  }

  fun toggleLessonCompleted(lessonId: String) {
    viewModelScope.launch {
      progressDataStore.toggleLessonCompleted(lessonId)
      repository.toggleTopicCompleted(lessonId)
    }
  }

  fun toggleLessonBookmarked(lessonId: String) {
    viewModelScope.launch {
      progressDataStore.toggleLessonBookmarked(lessonId)
      repository.toggleTopicBookmarked(lessonId)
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

  // ---- Commands Reference ----
  fun selectCommandCategory(category: String) { _uiState.update { it.copy(selectedCommandCategory = category) } }
  fun onCommandSearchChanged(query: String) { _uiState.update { it.copy(commandSearchQuery = query) } }
  fun selectCommand(commandId: String) { _uiState.update { it.copy(selectedCommandId = commandId) } }

  // ---- 35 Practical Programs & 15 Capstone Projects ----
  fun selectProgramCategory(category: LinuxProgramCategory?) {
    val matching = if (category == null) allPrograms else allPrograms.filter { it.category == category }
    val keep = matching.any { it.id == _uiState.value.selectedProgramId }
    _uiState.update {
      it.copy(
        selectedProgramCategory = category,
        selectedProgramId = if (keep) it.selectedProgramId else matching.firstOrNull()?.id ?: it.selectedProgramId
      )
    }
  }

  fun selectProgram(programId: String) { _uiState.update { it.copy(selectedProgramId = programId) } }
  fun onProgramSearchChanged(query: String) { _uiState.update { it.copy(programSearchQuery = query) } }

  fun toggleProgramCompleted(programId: String) {
    viewModelScope.launch {
      progressDataStore.toggleProgramCompleted(programId)
      repository.toggleProgramCompleted(programId)
    }
  }

  fun onProjectSearchChanged(query: String) { _uiState.update { it.copy(projectSearchQuery = query) } }
  fun selectProject(projectId: String) { _uiState.update { it.copy(selectedProjectId = projectId) } }

  fun openProject(projectId: String) {
    val p = allProjects.find { it.id == projectId } ?: return
    _uiState.update { it.copy(activeTab = LinuxCourseTab.PROJECTS, projectSearchQuery = "", selectedProjectId = p.id) }
  }

  fun toggleProjectCompleted(projectId: String) {
    viewModelScope.launch {
      progressDataStore.toggleProjectCompleted(projectId)
      repository.toggleProjectCompleted(projectId)
    }
  }

  // ---- Live Multi-Test-Case Practice Grading ----
  fun selectPracticeDifficulty(difficulty: LinuxPracticeDifficulty?) {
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
          practiceStdinInput = next?.testCases?.firstOrNull()?.stdin.orEmpty(),
          showPracticeSolution = false,
          practiceRunStatus = "", practiceRunOutput = "", practiceRunError = "", practiceEvaluations = emptyList()
        )
      }
    }
  }

  fun selectPracticeProblem(problemId: String) {
    val p = practiceProblems.find { it.id == problemId } ?: return
    _uiState.update {
      it.copy(
        selectedPracticeProblemId = p.id,
        practiceCodeInput = p.starterCode,
        practiceStdinInput = p.testCases.firstOrNull()?.stdin.orEmpty(),
        showPracticeSolution = false,
        practiceRunStatus = "", practiceRunOutput = "", practiceRunError = "", practiceEvaluations = emptyList()
      )
    }
  }

  fun updatePracticeCode(code: String) { _uiState.update { it.copy(practiceCodeInput = code, practiceRunError = "") } }
  fun updatePracticeStdin(stdin: String) { _uiState.update { it.copy(practiceStdinInput = stdin) } }
  fun togglePracticeSolution() { _uiState.update { it.copy(showPracticeSolution = !it.showPracticeSolution) } }

  fun clearPracticeOutput() {
    _uiState.update { it.copy(practiceRunStatus = "", practiceRunOutput = "", practiceRunError = "", practiceEvaluations = emptyList()) }
  }

  fun resetPracticeProblemCode() {
    val p = practiceProblems.find { it.id == _uiState.value.selectedPracticeProblemId } ?: return
    _uiState.update {
      it.copy(
        practiceCodeInput = p.starterCode,
        practiceStdinInput = p.testCases.firstOrNull()?.stdin.orEmpty(),
        practiceRunStatus = "", practiceRunOutput = "", practiceRunError = "", practiceEvaluations = emptyList()
      )
    }
  }

  fun runPracticeCode() {
    val snap = _uiState.value
    if (snap.isPracticeRunning) return
    val problem = practiceProblems.find { it.id == snap.selectedPracticeProblemId } ?: return
    if (snap.practiceCodeInput.isBlank()) {
      _uiState.update { it.copy(practiceRunStatus = "Validation Error", practiceRunError = "Code cannot be empty.") }
      return
    }
    if (problem.language == CompilerLanguage.BASH) {
      val safetyError = LinuxTerminalEngine.validateCommandSafety(snap.practiceCodeInput)
      if (safetyError != null) {
        _uiState.update { it.copy(practiceRunStatus = "Blocked (Exit 126)", practiceRunOutput = "", practiceRunError = safetyError) }
        return
      }
    }
    _uiState.update {
      it.copy(isPracticeRunning = true, practiceRunStatus = "Running on ${problem.language.defaultCompilerVersion}...", practiceRunOutput = "", practiceRunError = "")
    }
    activePracticeJob = viewModelScope.launch(Dispatchers.IO) {
      try {
        val normalizedStdin = Judge0CompilerClient.normalizeStdinForExecution(problem.language, snap.practiceStdinInput)
        val res = codeExecutor(problem.language, snap.practiceCodeInput, normalizedStdin)
        val safeOut = Judge0CompilerClient.capConsoleText(res.output)
        val err = Judge0CompilerClient.capConsoleText(
          listOf(res.compilerError, res.runtimeError).filter { it.isNotBlank() }.joinToString("\n"),
          maxChars = Judge0CompilerClient.MAX_DISPLAY_ERROR_CHARS,
          maxLines = Judge0CompilerClient.MAX_DISPLAY_ERROR_LINES
        )
        val statusLabel = res.statusDescription.ifBlank { if (res.success) "Accepted" else "Failed" }
        _uiState.update {
          it.copy(
            isPracticeRunning = false,
            practiceRunStatus = if (res.success && err.isNotBlank()) "$statusLabel (with stderr)" else statusLabel,
            practiceRunOutput = safeOut,
            practiceRunError = err
          )
        }
      } catch (e: CancellationException) {
        _uiState.update { it.copy(isPracticeRunning = false) }
        throw e
      } catch (t: Throwable) {
        _uiState.update {
          it.copy(
            isPracticeRunning = false,
            practiceRunStatus = "Execution Error",
            practiceRunError = t.message?.takeIf { msg -> msg.isNotBlank() }
              ?: "Execution failed unexpectedly (${t::class.java.simpleName})."
          )
        }
      }
    }
  }

  fun runPracticeProblem() {
    val snap = _uiState.value
    if (snap.isPracticeRunning) return
    val problem = practiceProblems.find { it.id == snap.selectedPracticeProblemId } ?: return
    if (snap.practiceCodeInput.isBlank()) {
      _uiState.update { it.copy(practiceRunStatus = "Validation Error", practiceRunError = "Write code before grading.", practiceEvaluations = emptyList()) }
      return
    }
    if (problem.language == CompilerLanguage.BASH) {
      val safetyError = LinuxTerminalEngine.validateCommandSafety(snap.practiceCodeInput)
      if (safetyError != null) {
        _uiState.update { it.copy(practiceRunStatus = "Blocked (Exit 126)", practiceRunOutput = "", practiceRunError = safetyError, practiceEvaluations = emptyList()) }
        return
      }
    }
    _uiState.update {
      it.copy(isPracticeRunning = true, practiceRunStatus = "Grading ${problem.testCases.size} test cases (${problem.language.displayName})...", practiceRunOutput = "", practiceRunError = "", practiceEvaluations = emptyList())
    }
    activePracticeJob = viewModelScope.launch(Dispatchers.IO) {
      val results = mutableListOf<LinuxTestCaseResult>()
      var firstErr = ""
      try {
        problem.testCases.forEachIndexed { idx, tc ->
          if (firstErr.isNotEmpty()) {
            results.add(LinuxTestCaseResult(tc.label, tc.stdin, tc.expectedOutput, "", false, firstErr))
            return@forEachIndexed
          }
          if (idx > 0) delay(250L)
          val normalizedStdin = Judge0CompilerClient.normalizeStdinForExecution(problem.language, tc.stdin)
          val res = codeExecutor(problem.language, snap.practiceCodeInput, normalizedStdin)
          val err = listOf(res.compilerError, res.runtimeError).filter { it.isNotBlank() }.joinToString("\n")
          val isFatalSyntaxOrCompile = res.compilerError.isNotBlank() || isFatalBashOrRuntimeFailure(problem.language, res)
          if (isFatalSyntaxOrCompile) {
            firstErr = res.compilerError.ifBlank {
              res.runtimeError.ifBlank {
                "Execution failed (${res.statusDescription.ifBlank { res.exitStatus ?: "non-zero exit" }})"
              }
            }
          }
          // Determine pass strictly by exit success, no compile error, and matching output; harmless stderr must not fail a passing run.
          val passed = res.success && res.compilerError.isBlank() &&
            normalizeOutput(res.output) == normalizeOutput(tc.expectedOutput)
          results.add(
            LinuxTestCaseResult(tc.label, tc.stdin, tc.expectedOutput, res.output.trimEnd(), passed, err, res.executionTimeSeconds, res.memoryKb)
          )
        }
        val passedCount = results.count { it.passed }
        _uiState.update {
          it.copy(
            isPracticeRunning = false,
            practiceEvaluations = results,
            practiceRunStatus = if (passedCount == results.size) "Accepted! All $passedCount/${results.size} passed." else "Passed $passedCount/${results.size} test cases",
            practiceRunError = firstErr
          )
        }
        runCatching {
          progressDataStore.recordPracticeAttempt(
            LinuxPracticeHistoryEntry(problem.id, problem.title, passedCount, results.size, System.currentTimeMillis())
          )
        }
      } catch (e: CancellationException) {
        _uiState.update { it.copy(isPracticeRunning = false) }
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
      }
    }
  }

  private fun normalizeOutput(raw: String): String =
    raw.replace("\r\n", "\n").lines().joinToString("\n") { it.trimEnd() }.trim()

  // ---- Quizzes & Interview ----
  fun selectQuizLevel(level: LinuxLevel) { _uiState.update { it.copy(selectedQuizLevel = level) } }
  fun selectQuizOption(qId: String, optIdx: Int) {
    if (_uiState.value.quizSubmittedIds.contains(qId)) return
    _uiState.update { it.copy(quizSelectedOptions = it.quizSelectedOptions + (qId to optIdx)) }
  }

  fun submitQuizAnswer(q: LinuxQuizQuestion) {
    val state = _uiState.value
    if (state.quizSubmittedIds.contains(q.id)) return
    val sel = state.quizSelectedOptions[q.id] ?: return
    val ok = sel == q.correctIndex
    _uiState.update { it.copy(quizSubmittedIds = it.quizSubmittedIds + q.id) }
    viewModelScope.launch {
      progressDataStore.recordQuizResult(q.id, ok)
      val levelQs = allQuizQuestions.filter { it.level == q.level }
      val updatedCorrect = state.progress.correctQuizIds + if (ok) setOf(q.id) else emptySet()
      progressDataStore.updateQuizBestScore(q.level, levelQs.count { updatedCorrect.contains(it.id) })
    }
  }

  fun resetQuizLevel(level: LinuxLevel) {
    val ids = allQuizQuestions.filter { it.level == level }.map { it.id }.toSet()
    _uiState.update { it.copy(quizSelectedOptions = it.quizSelectedOptions - ids, quizSubmittedIds = it.quizSubmittedIds - ids) }
  }

  fun selectInterviewCategory(cat: String) { _uiState.update { it.copy(selectedInterviewCategory = cat) } }
  fun selectInterviewDifficulty(diff: String) { _uiState.update { it.copy(selectedInterviewDifficulty = diff) } }
  fun onInterviewSearchChanged(q: String) { _uiState.update { it.copy(interviewSearchQuery = q) } }
  fun toggleInterviewExpanded(qId: String) {
    _uiState.update { s ->
      val next = if (s.expandedInterviewIds.contains(qId)) s.expandedInterviewIds - qId else s.expandedInterviewIds + qId
      s.copy(expandedInterviewIds = next)
    }
  }

  // ---- Interactive Linux Terminal Compiler (Bash 5.0.0 & C GCC 14.1.0 + Batch + Stop/Cancel) ----
  fun selectTerminalLanguage(language: CompilerLanguage) {
    if (language != CompilerLanguage.BASH && language != CompilerLanguage.C) return
    val current = _uiState.value.terminalState
    if (current.selectedLanguage == language) return
    val shouldReplace = current.code.isBlank() ||
      current.code.trim() == CompilerLanguage.BASH.starterCode.trim() ||
      current.code.trim() == CompilerLanguage.C.starterCode.trim()
    val nextCode = if (shouldReplace) language.starterCode else current.code
    val nextStdin = if (shouldReplace) language.sampleStdin else current.stdin
    _uiState.update { s ->
      s.copy(
        activeSampleCode = if (shouldReplace) language.starterCode else s.activeSampleCode,
        activeSampleStdin = if (shouldReplace) language.sampleStdin else s.activeSampleStdin,
        terminalState = s.terminalState.copy(
          selectedLanguage = language,
          compilerVersion = language.defaultCompilerVersion,
          code = nextCode, stdin = nextStdin,
          selectedSampleTitle = if (shouldReplace) "${language.displayName} Starter" else current.selectedSampleTitle,
          programOutput = "", compilerError = "", runtimeError = "", statusDescription = "",
          executionTimeSeconds = null, memoryKb = null, exitStatus = null,
          batchResults = emptyList(), wasCancelledByUser = false,
          statusMessage = "Switched to ${language.defaultCompilerVersion}."
        )
      )
    }
  }

  fun openLessonInCompiler(lesson: LinuxLesson) {
    openCodeInCompiler("#${lesson.number}: ${lesson.topicName}", lesson.workingProgram, lesson.sampleStdin, lesson.codeLanguage)
  }

  fun openCodeInCompiler(title: String, code: String, stdin: String = "", language: CompilerLanguage = CompilerLanguage.BASH) {
    val safeLang = if (language == CompilerLanguage.C) CompilerLanguage.C else CompilerLanguage.BASH
    activeTerminalJob?.cancel()
    _uiState.update { s ->
      s.copy(
        activeTab = LinuxCourseTab.COMPILER,
        activeSampleCode = code,
        activeSampleStdin = stdin,
        terminalState = s.terminalState.copy(
          selectedLanguage = safeLang,
          compilerVersion = safeLang.defaultCompilerVersion,
          code = code, stdin = stdin, selectedSampleTitle = title,
          isRunning = false, isBatchMode = false, wasCancelledByUser = false,
          programOutput = "", compilerError = "", runtimeError = "", statusDescription = "",
          executionTimeSeconds = null, memoryKb = null, exitStatus = null, batchResults = emptyList(),
          statusMessage = "Loaded \"$title\" into Linux Terminal (${safeLang.defaultCompilerVersion})."
        )
      )
    }
  }

  fun updateTerminalCode(newCode: String) {
    _uiState.update { it.copy(terminalState = it.terminalState.copy(code = newCode, statusMessage = null)) }
  }

  fun clearTerminalCode() {
    _uiState.update {
      it.copy(terminalState = it.terminalState.copy(code = "", programOutput = "", compilerError = "", runtimeError = "", batchResults = emptyList(), statusMessage = "Editor cleared."))
    }
  }

  fun updateTerminalStdin(newStdin: String) {
    _uiState.update { it.copy(terminalState = it.terminalState.copy(stdin = newStdin)) }
  }

  fun toggleTerminalBatchMode(enabled: Boolean) {
    _uiState.update { it.copy(terminalState = it.terminalState.copy(isBatchMode = enabled, batchResults = emptyList())) }
  }

  fun addTerminalBatchCase(label: String, stdin: String) {
    _uiState.update { s ->
      val nextIdx = s.terminalState.batchCases.size + 1
      val cleanLabel = label.ifBlank { "Input $nextIdx" }
      val updated = s.terminalState.batchCases + LinuxBatchInputCase("tc_${UUID.randomUUID()}", cleanLabel, stdin)
      s.copy(terminalState = s.terminalState.copy(batchCases = updated))
    }
  }

  fun updateTerminalBatchCase(caseId: String, newStdin: String) {
    _uiState.update { s ->
      val updated = s.terminalState.batchCases.map { if (it.id == caseId) it.copy(stdin = newStdin) else it }
      s.copy(terminalState = s.terminalState.copy(batchCases = updated))
    }
  }

  fun removeTerminalBatchCase(caseId: String) {
    _uiState.update { s ->
      if (s.terminalState.batchCases.size <= 1) return@update s
      s.copy(terminalState = s.terminalState.copy(batchCases = s.terminalState.batchCases.filterNot { it.id == caseId }))
    }
  }

  fun clearTerminalOutput() {
    _uiState.update {
      it.copy(
        terminalState = it.terminalState.copy(
          programOutput = "", compilerError = "", runtimeError = "", statusDescription = "",
          executionTimeSeconds = null, memoryKb = null, exitStatus = null,
          batchResults = emptyList(), wasCancelledByUser = false,
          interactiveSession = InteractiveSessionState(),
          statusMessage = "Console cleared."
        )
      )
    }
  }

  fun resetTerminalCode() {
    _uiState.update { s ->
      s.copy(
        terminalState = s.terminalState.copy(
          code = s.activeSampleCode, stdin = s.activeSampleStdin,
          programOutput = "", compilerError = "", runtimeError = "", statusDescription = "",
          executionTimeSeconds = null, memoryKb = null, exitStatus = null,
          batchResults = emptyList(), wasCancelledByUser = false,
          interactiveSession = InteractiveSessionState(),
          statusMessage = "Reset code to \"${s.terminalState.selectedSampleTitle}\"."
        )
      )
    }
  }

  fun runTerminalCode() {
    val snap = _uiState.value.terminalState
    if (snap.isRunning) return
    if (snap.isBatchMode) {
      runBatchTerminalCases()
      return
    }
    if (snap.code.isBlank()) {
      _uiState.update {
        it.copy(
          terminalState = it.terminalState.copy(
            compilerError = "Source code cannot be empty.",
            statusDescription = "Validation Error",
            interactiveSession = InteractiveSessionState(
              phase = InteractiveExecutionPhase.ERROR,
              errorDetail = "Source code cannot be empty.",
              statusSummary = "Validation Error"
            ),
            statusMessage = "Write Bash or C code first."
          )
        )
      }
      return
    }
    if (snap.selectedLanguage == CompilerLanguage.BASH) {
      val safetyError = LinuxTerminalEngine.validateCommandSafety(snap.code)
      if (safetyError != null) {
        _uiState.update {
          it.copy(
            terminalState = it.terminalState.copy(
              programOutput = "",
              compilerError = "",
              runtimeError = safetyError,
              exitStatus = "126",
              statusDescription = "Blocked by Safety Guard",
              interactiveSession = InteractiveSessionState(
                phase = InteractiveExecutionPhase.ERROR,
                errorDetail = safetyError,
                statusSummary = "Blocked by Safety Guard"
              ),
              statusMessage = safetyError
            )
          )
        }
        return
      }
    }
    activeTerminalJob?.cancel()
    _uiState.update {
      it.copy(
        terminalState = it.terminalState.copy(
          isRunning = true, wasCancelledByUser = false, programOutput = "", compilerError = "", runtimeError = "",
          statusDescription = "Running on ${snap.selectedLanguage.defaultCompilerVersion}...",
          executionTimeSeconds = null, memoryKb = null, exitStatus = null, batchResults = emptyList(),
          interactiveSession = InteractiveSessionState(
            phase = InteractiveExecutionPhase.RUNNING,
            isRunning = true,
            statusSummary = "Executing ${snap.selectedLanguage.displayName}..."
          ),
          statusMessage = "Executing ${snap.selectedLanguage.displayName} in sandbox..."
        )
      )
    }
    activeTerminalJob = viewModelScope.launch(Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.startSession(
          language = snap.selectedLanguage,
          rawCode = snap.code,
          preFilledBatchStdin = snap.stdin,
          executor = codeExecutor
        )
        currentCoroutineContext().ensureActive()
        applyInteractiveSession(session)
      } catch (_: CancellationException) {
        _uiState.update { s ->
          s.copy(
            terminalState = s.terminalState.copy(
              isRunning = false, wasCancelledByUser = true, statusDescription = "Stopped by User",
              interactiveSession = s.terminalState.interactiveSession.copy(
                phase = InteractiveExecutionPhase.ERROR,
                isRunning = false,
                errorDetail = "Execution cancelled by user.",
                statusSummary = "Stopped by User"
              ),
              statusMessage = "Execution cancelled by user."
            )
          )
        }
      } catch (t: Throwable) {
        handleTerminalError(t)
      }
    }
  }

  fun submitInteractiveInput(inputLine: String) {
    val snap = _uiState.value.terminalState
    if (snap.isRunning || !snap.interactiveSession.isWaitingForInput) return
    _uiState.update {
      it.copy(
        terminalState = snap.copy(
          isRunning = true,
          interactiveSession = snap.interactiveSession.copy(
            phase = InteractiveExecutionPhase.RUNNING,
            isRunning = true,
            statusSummary = "Sending input #${snap.interactiveSession.pendingInputIndex}..."
          ),
          statusMessage = "Sending input #${snap.interactiveSession.pendingInputIndex}..."
        )
      )
    }
    activeTerminalJob = viewModelScope.launch(Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.submitInput(
          language = snap.selectedLanguage,
          rawCode = snap.code,
          currentSession = snap.interactiveSession,
          userInput = inputLine,
          executor = codeExecutor
        )
        currentCoroutineContext().ensureActive()
        applyInteractiveSession(session)
      } catch (_: CancellationException) {
        _uiState.update { s ->
          s.copy(
            terminalState = s.terminalState.copy(
              isRunning = false, wasCancelledByUser = true, statusDescription = "Stopped by User",
              interactiveSession = s.terminalState.interactiveSession.copy(
                phase = InteractiveExecutionPhase.ERROR,
                isRunning = false,
                errorDetail = "Execution cancelled by user.",
                statusSummary = "Stopped by User"
              ),
              statusMessage = "Execution cancelled by user."
            )
          )
        }
      } catch (t: Throwable) {
        handleTerminalError(t)
      }
    }
  }

  fun sendInteractiveEof() {
    val snap = _uiState.value.terminalState
    if (snap.isRunning || !snap.interactiveSession.isWaitingForInput) return
    _uiState.update {
      it.copy(
        terminalState = snap.copy(
          isRunning = true,
          interactiveSession = snap.interactiveSession.copy(
            phase = InteractiveExecutionPhase.RUNNING,
            isRunning = true,
            statusSummary = "Sending EOF..."
          )
        )
      )
    }
    activeTerminalJob = viewModelScope.launch(Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.finishWithEof(
          language = snap.selectedLanguage,
          rawCode = snap.code,
          currentSession = snap.interactiveSession,
          executor = codeExecutor
        )
        currentCoroutineContext().ensureActive()
        applyInteractiveSession(session)
      } catch (_: CancellationException) {
        _uiState.update { s ->
          s.copy(
            terminalState = s.terminalState.copy(
              isRunning = false, wasCancelledByUser = true, statusDescription = "Stopped by User",
              interactiveSession = s.terminalState.interactiveSession.copy(
                phase = InteractiveExecutionPhase.ERROR,
                isRunning = false,
                errorDetail = "Execution cancelled by user.",
                statusSummary = "Stopped by User"
              ),
              statusMessage = "Execution cancelled by user."
            )
          )
        }
      } catch (t: Throwable) {
        handleTerminalError(t)
      }
    }
  }

  private fun applyInteractiveSession(session: InteractiveSessionState) {
    val result = session.lastResult
    _uiState.update { s ->
      if (session.phase == InteractiveExecutionPhase.WAITING_FOR_INPUT) {
        s.copy(
          terminalState = s.terminalState.copy(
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
        val safeCompilerErr = result?.compilerError.orEmpty()
        val safeRuntimeErr = result?.runtimeError.orEmpty()
        s.copy(
          terminalState = s.terminalState.copy(
            isRunning = false,
            compilerVersion = result?.compilerVersion?.ifBlank { s.terminalState.compilerVersion }
              ?: s.terminalState.compilerVersion,
            programOutput = safeOutput,
            compilerError = safeCompilerErr,
            runtimeError = safeRuntimeErr,
            statusDescription = result?.statusDescription.orEmpty(),
            executionTimeSeconds = result?.executionTimeSeconds,
            memoryKb = result?.memoryKb,
            exitStatus = result?.exitStatus,
            interactiveSession = session,
            statusMessage = when {
              safeCompilerErr.isNotEmpty() -> "Compilation Error"
              safeRuntimeErr.isNotEmpty() -> result?.statusDescription?.ifBlank { "Runtime Error" } ?: "Runtime Error"
              result?.success == true -> "${result.statusDescription.ifBlank { "Accepted" }} • ${result.executionTimeSeconds ?: "0"}s"
              else -> result?.statusDescription?.ifBlank { "Exited (${result?.exitStatus ?: "?"})" } ?: "Execution finished."
            }
          )
        )
      }
    }
  }

  private fun handleTerminalError(t: Throwable) {
    val msg = t.message?.takeIf { msg -> msg.isNotBlank() }
      ?: "Execution failed unexpectedly (${t::class.java.simpleName})."
    _uiState.update { s ->
      s.copy(
        terminalState = s.terminalState.copy(
          isRunning = false,
          statusDescription = "Execution Error",
          runtimeError = msg,
          interactiveSession = s.terminalState.interactiveSession.copy(
            phase = InteractiveExecutionPhase.ERROR,
            isRunning = false,
            errorDetail = msg,
            statusSummary = "Execution Error"
          ),
          statusMessage = "Execution failed — inspect error details."
        )
      )
    }
  }

  fun runBatchTerminalCases() {
    val snap = _uiState.value.terminalState
    if (snap.isRunning || snap.code.isBlank() || snap.batchCases.isEmpty()) return
    if (snap.selectedLanguage == CompilerLanguage.BASH) {
      val safetyError = LinuxTerminalEngine.validateCommandSafety(snap.code)
      if (safetyError != null) {
        _uiState.update {
          it.copy(
            terminalState = it.terminalState.copy(
              programOutput = "",
              compilerError = "",
              runtimeError = safetyError,
              exitStatus = "126",
              statusDescription = "Blocked by Safety Guard",
              statusMessage = safetyError
            )
          )
        }
        return
      }
    }
    activeTerminalJob?.cancel()
    _uiState.update {
      it.copy(
        terminalState = it.terminalState.copy(
          isRunning = true, wasCancelledByUser = false, isBatchMode = true, batchResults = emptyList(),
          programOutput = "", compilerError = "", runtimeError = "",
          statusDescription = "Running ${snap.batchCases.size} batch inputs...",
          statusMessage = "Batch execution running..."
        )
      )
    }
    activeTerminalJob = viewModelScope.launch(Dispatchers.IO) {
      val collected = mutableListOf<LinuxTestCaseResult>()
      var firstErr = ""
      try {
        snap.batchCases.forEachIndexed { idx, bc ->
          if (firstErr.isNotEmpty()) {
            collected.add(LinuxTestCaseResult(bc.label, bc.stdin, "", "", false, firstErr))
            return@forEachIndexed
          }
          if (idx > 0) delay(200L)
          val normalizedStdin = Judge0CompilerClient.normalizeStdinForExecution(snap.selectedLanguage, bc.stdin)
          val res = codeExecutor(snap.selectedLanguage, snap.code, normalizedStdin)
          val err = listOf(res.compilerError, res.runtimeError).filter { it.isNotBlank() }.joinToString("\n")
          if (res.compilerError.isNotBlank() || isFatalBashOrRuntimeFailure(snap.selectedLanguage, res)) {
            firstErr = res.compilerError.ifBlank {
              res.runtimeError.ifBlank {
                "Execution failed (${res.statusDescription.ifBlank { res.exitStatus ?: "non-zero exit" }})"
              }
            }
          }
          val passed = res.success && res.compilerError.isBlank()
          collected.add(
            LinuxTestCaseResult(bc.label, bc.stdin, "", res.output.trimEnd(), passed, err, res.executionTimeSeconds, res.memoryKb)
          )
        }
        currentCoroutineContext().ensureActive()
        val passedCount = collected.count { it.passed }
        _uiState.update { s ->
          s.copy(
            terminalState = s.terminalState.copy(
              isRunning = false,
              batchResults = collected,
              compilerError = if (firstErr.isNotBlank() && collected.any { !it.passed }) firstErr else "",
              statusDescription = "Batch Complete ($passedCount/${collected.size} succeeded)",
              statusMessage = if (firstErr.isNotBlank()) "Batch stopped on error: ${firstErr.lineSequence().firstOrNull().orEmpty()}" else "Executed ${collected.size} batch test cases."
            )
          )
        }
      } catch (_: CancellationException) {
        _uiState.update { s ->
          s.copy(
            terminalState = s.terminalState.copy(
              isRunning = false, wasCancelledByUser = true, batchResults = collected,
              statusDescription = "Stopped by User", statusMessage = "Batch execution cancelled by user."
            )
          )
        }
      } catch (t: Throwable) {
        _uiState.update { s ->
          s.copy(
            terminalState = s.terminalState.copy(
              isRunning = false,
              batchResults = collected,
              runtimeError = t.message?.takeIf { msg -> msg.isNotBlank() }
                ?: "Batch execution failed unexpectedly (${t::class.java.simpleName}).",
              statusDescription = "Batch Error",
              statusMessage = "Batch execution failed."
            )
          )
        }
      }
    }
  }

  fun cancelTerminalRun() {
    activeTerminalJob?.cancel()
    _uiState.update { s ->
      s.copy(
        terminalState = s.terminalState.copy(
          isRunning = false, wasCancelledByUser = true,
          statusDescription = "Stopped by User", statusMessage = "Execution stopped by user."
        )
      )
    }
  }

  fun saveCurrentScript(titleInput: String) {
    val s = _uiState.value.terminalState
    val title = titleInput.trim().ifBlank { "Linux ${s.selectedLanguage.displayName} Script" }
    val item = CSavedProgram(UUID.randomUUID().toString(), title, s.code, s.stdin, System.currentTimeMillis(), s.selectedLanguage.id)
    viewModelScope.launch { progressDataStore.saveScript(item) }
    _uiState.update { it.copy(terminalState = it.terminalState.copy(statusMessage = "Saved \"$title\".")) }
  }

  fun loadSavedScript(script: CSavedProgram) {
    val lang = CompilerLanguage.fromId(script.languageId) ?: CompilerLanguage.BASH
    openCodeInCompiler(script.title, script.code, script.stdin, lang)
  }

  fun deleteSavedScript(scriptId: String) {
    viewModelScope.launch { progressDataStore.deleteSavedScript(scriptId) }
  }

  fun completedCountForModule(module: LinuxModule): Int {
    val ids = allLessons.filter { it.module == module }.map { it.id }.toSet()
    return _uiState.value.progress.completedLessonIds.count { ids.contains(it) }
  }

  fun totalCountForModule(module: LinuxModule): Int = allLessons.count { it.module == module }

  fun overallCompletionPercent(): Int {
    val p = _uiState.value.progress
    val total = allLessons.size + allPrograms.size + allProjects.size + practiceProblems.size + allQuizQuestions.size
    if (total == 0) return 0
    val done = p.completedLessonIds.size + p.completedProgramIds.size + p.completedProjectIds.size + p.solvedPracticeIds.size + p.correctQuizIds.size
    return ((done.toFloat() / total.toFloat()) * 100f).toInt().coerceIn(0, 100)
  }

  private fun isFatalBashOrRuntimeFailure(language: CompilerLanguage, res: CodeExecutionResult): Boolean {
    if (res.compilerError.isNotBlank()) return true
    if (res.success) return false
    // Any non-zero exit/syntax/runtime failure (especially Bash syntax error, unbound variable, command not found, or timeout)
    // prevents remaining identical test cases from succeeding meaningfully.
    val status = res.statusDescription.lowercase()
    val err = res.runtimeError.lowercase()
    return language == CompilerLanguage.BASH ||
      status.contains("error") ||
      status.contains("time limit") ||
      status.contains("memory") ||
      err.contains("syntax error") ||
      err.contains("command not found") ||
      err.contains("unbound variable") ||
      err.contains("permission denied") ||
      !res.success
  }
}
