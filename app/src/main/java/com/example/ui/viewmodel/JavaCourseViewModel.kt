package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.network.Judge0CompilerClient
import kotlinx.coroutines.CancellationException
import com.example.data.JavaFrameworksData
import com.example.data.JavaHistoryAndOverviewData
import com.example.data.JavaInterviewData
import com.example.data.JavaLessonsAdvancedPart1
import com.example.data.JavaLessonsAdvancedPart2
import com.example.data.JavaLessonsAdvancedPart3
import com.example.data.JavaLessonsAdvancedPart4
import com.example.data.JavaLessonsAdvancedPart5
import com.example.data.JavaLessonsAdvancedPart6
import com.example.data.JavaLessonsBeginnerPart1
import com.example.data.JavaLessonsBeginnerPart2
import com.example.data.JavaLessonsBeginnerPart3
import com.example.data.JavaLessonsIntermediatePart1
import com.example.data.JavaLessonsIntermediatePart2
import com.example.data.JavaLessonsIntermediatePart3
import com.example.data.JavaMiniProjectsData
import com.example.data.JavaPracticeProblemsData
import com.example.data.JavaProgramsPart1Data
import com.example.data.JavaProgramsPart2Data
import com.example.data.JavaProgressDataStore
import com.example.data.JavaQuizQuestionsData
import com.example.model.CSavedProgram
import com.example.model.CompilerLanguage
import com.example.model.JavaBatchInputResult
import com.example.model.JavaCompilerUiState
import com.example.model.JavaCourseProgress
import com.example.model.JavaCourseTab
import com.example.model.JavaFrameworkCategory
import com.example.model.JavaFrameworkInfo
import com.example.model.JavaHistoryInfo
import com.example.model.JavaInterviewQuestion
import com.example.model.JavaLesson
import com.example.model.JavaLevel
import com.example.model.JavaMiniProject
import com.example.model.JavaPracticalProgram
import com.example.model.JavaPracticeDifficulty
import com.example.model.JavaPracticeHistoryEntry
import com.example.model.JavaPracticeProblem
import com.example.model.JavaProgramCategory
import com.example.model.JavaQuizQuestion
import com.example.model.JavaTestCaseEvaluation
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

data class JavaCourseUiState(
  val activeTab: JavaCourseTab = JavaCourseTab.HOME,
  val lessonSearchQuery: String = "",
  val selectedLessonLevel: JavaLevel = JavaLevel.BEGINNER,
  val selectedLessonId: String = "java_b_01",
  val lessonMcqSelections: Map<String, Int> = emptyMap(),
  val lessonMcqSubmittedIds: Set<String> = emptySet(),
  val programSearchQuery: String = "",
  val selectedProgramCategory: JavaProgramCategory? = null,
  val selectedProgramId: String = "java_p_001",
  val projectSearchQuery: String = "",
  val selectedProjectId: String = "java_proj_01",
  val selectedFrameworkCategory: JavaFrameworkCategory? = null,
  val selectedFrameworkId: String = "fw_jdbc",
  val selectedPracticeDifficulty: JavaPracticeDifficulty? = null,
  val selectedPracticeProblemId: String = "java_prac_01",
  val practiceCodeInput: String = "",
  val practiceStdinInput: String = "",
  val isPracticeRunning: Boolean = false,
  val practiceRunStatus: String = "",
  val practiceRunOutput: String = "",
  val practiceRunError: String = "",
  val practiceEvaluations: List<JavaTestCaseEvaluation> = emptyList(),
  val selectedQuizLevel: JavaLevel = JavaLevel.BEGINNER,
  val quizSelectedOptions: Map<String, Int> = emptyMap(),
  val quizSubmittedIds: Set<String> = emptySet(),
  val selectedInterviewCategory: String = "All",
  val interviewSearchQuery: String = "",
  val expandedInterviewIds: Set<String> = setOf("java_iq_001"),
  val compilerState: JavaCompilerUiState = JavaCompilerUiState(),
  val activeSampleCode: String = JavaCompilerUiState.DEFAULT_JAVA_PROGRAM,
  val activeSampleStdin: String = JavaCompilerUiState.DEFAULT_JAVA_STDIN,
  val progress: JavaCourseProgress = JavaCourseProgress()
)

class JavaCourseViewModel(
  application: Application,
  private val compilerExecutor: suspend (code: String, stdin: String) -> CodeExecutionResult
) : AndroidViewModel(application) {

  constructor(application: Application) : this(
    application = application,
    compilerExecutor = { code, stdin ->
      Judge0CompilerService.executeProgram(
        language = CompilerLanguage.JAVA,
        code = code,
        stdin = stdin
      )
    }
  )

  private val dataStore = JavaProgressDataStore(application.applicationContext)

  val historyInfo: JavaHistoryInfo = JavaHistoryAndOverviewData.info
  val beginnerLessons: List<JavaLesson> =
    JavaLessonsBeginnerPart1.lessons + JavaLessonsBeginnerPart2.lessons + JavaLessonsBeginnerPart3.lessons
  val intermediateLessons: List<JavaLesson> =
    JavaLessonsIntermediatePart1.lessons + JavaLessonsIntermediatePart2.lessons + JavaLessonsIntermediatePart3.lessons
  val advancedLessons: List<JavaLesson> =
    JavaLessonsAdvancedPart1.lessons + JavaLessonsAdvancedPart2.lessons + JavaLessonsAdvancedPart3.lessons +
      JavaLessonsAdvancedPart4.lessons + JavaLessonsAdvancedPart5.lessons + JavaLessonsAdvancedPart6.lessons
  val allLessons: List<JavaLesson> = beginnerLessons + intermediateLessons + advancedLessons
  val allPrograms: List<JavaPracticalProgram> = JavaProgramsPart1Data.programs + JavaProgramsPart2Data.programs
  val miniProjects: List<JavaMiniProject> = JavaMiniProjectsData.projects
  val frameworks: List<JavaFrameworkInfo> = JavaFrameworksData.frameworks
  val practiceProblems: List<JavaPracticeProblem> = JavaPracticeProblemsData.practiceProblems
  val allQuizQuestions: List<JavaQuizQuestion> = JavaQuizQuestionsData.quizQuestions
  val allInterviewQuestions: List<JavaInterviewQuestion> = JavaInterviewData.questions
  val interviewCategories: List<String> = JavaInterviewData.categories

  private val _uiState = MutableStateFlow(
    JavaCourseUiState(
      practiceCodeInput = practiceProblems.firstOrNull()?.starterCode.orEmpty(),
      practiceStdinInput = practiceProblems.firstOrNull()?.sampleInput.orEmpty()
    )
  )
  val uiState: StateFlow<JavaCourseUiState> = _uiState.asStateFlow()

  private var initializedLastLesson = false

  init {
    viewModelScope.launch {
      dataStore.javaProgressFlow.collect { saved ->
        _uiState.update { state ->
          if (!initializedLastLesson) {
            initializedLastLesson = true
            val resumed = allLessons.find { it.id == saved.lastOpenedLessonId }
            if (resumed != null) {
              state.copy(
                progress = saved,
                selectedLessonId = resumed.id,
                selectedLessonLevel = resumed.level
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

  fun selectTab(tab: JavaCourseTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  // ---- Home & 188 Lessons ----
  fun openLevelFromHome(level: JavaLevel) {
    val firstForLevel = allLessons.firstOrNull { it.level == level } ?: return
    _uiState.update {
      it.copy(
        activeTab = JavaCourseTab.LESSONS,
        selectedLessonLevel = level,
        selectedLessonId = firstForLevel.id
      )
    }
    viewModelScope.launch { dataStore.setLastOpenedJavaLesson(firstForLevel.id) }
  }

  fun resumeLastLesson() {
    val lastId = _uiState.value.progress.lastOpenedLessonId
    val target = allLessons.find { it.id == lastId } ?: allLessons.first()
    _uiState.update {
      it.copy(
        activeTab = JavaCourseTab.LESSONS,
        selectedLessonLevel = target.level,
        selectedLessonId = target.id
      )
    }
  }

  fun onLessonSearchChanged(query: String) {
    _uiState.update { it.copy(lessonSearchQuery = query) }
  }

  fun selectLessonLevel(level: JavaLevel) {
    val current = allLessons.find { it.id == _uiState.value.selectedLessonId }
    val next = if (current?.level == level) current else allLessons.firstOrNull { it.level == level }
    _uiState.update {
      it.copy(selectedLessonLevel = level, selectedLessonId = next?.id ?: it.selectedLessonId)
    }
    if (next != null) viewModelScope.launch { dataStore.setLastOpenedJavaLesson(next.id) }
  }

  fun selectLesson(lessonId: String) {
    val lesson = allLessons.find { it.id == lessonId } ?: return
    _uiState.update { it.copy(selectedLessonLevel = lesson.level, selectedLessonId = lesson.id) }
    viewModelScope.launch { dataStore.setLastOpenedJavaLesson(lesson.id) }
  }

  fun openLesson(lessonId: String) {
    val lesson = allLessons.find { it.id == lessonId } ?: return
    initializedLastLesson = true
    _uiState.update {
      it.copy(
        activeTab = JavaCourseTab.LESSONS,
        lessonSearchQuery = "",
        selectedLessonLevel = lesson.level,
        selectedLessonId = lesson.id
      )
    }
    viewModelScope.launch { dataStore.setLastOpenedJavaLesson(lesson.id) }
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
      viewModelScope.launch { dataStore.setLastOpenedJavaLesson(next.id) }
    }
  }

  fun openPreviousLesson() {
    val idx = allLessons.indexOfFirst { it.id == _uiState.value.selectedLessonId }
    if (idx > 0) {
      val prev = allLessons[idx - 1]
      _uiState.update { it.copy(selectedLessonLevel = prev.level, selectedLessonId = prev.id) }
      viewModelScope.launch { dataStore.setLastOpenedJavaLesson(prev.id) }
    }
  }

  fun toggleLessonCompleted(lessonId: String) {
    viewModelScope.launch { dataStore.toggleJavaLessonCompleted(lessonId) }
  }

  fun selectLessonMcqOption(lessonId: String, optionIndex: Int) {
    if (_uiState.value.lessonMcqSubmittedIds.contains(lessonId)) return
    _uiState.update { it.copy(lessonMcqSelections = it.lessonMcqSelections + (lessonId to optionIndex)) }
  }

  fun submitLessonMcq(lesson: JavaLesson) {
    val state = _uiState.value
    if (state.lessonMcqSubmittedIds.contains(lesson.id) || state.lessonMcqSelections[lesson.id] == null) return
    _uiState.update { it.copy(lessonMcqSubmittedIds = it.lessonMcqSubmittedIds + lesson.id) }
  }

  // ---- 100 Programs ----
  fun onProgramSearchChanged(query: String) {
    _uiState.update { it.copy(programSearchQuery = query) }
  }

  fun selectProgramCategory(category: JavaProgramCategory?) {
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

  fun toggleProgramCompleted(programId: String) {
    viewModelScope.launch { dataStore.toggleJavaProgramCompleted(programId) }
  }

  // ---- 10 Mini Projects ----
  fun onProjectSearchChanged(query: String) {
    _uiState.update { it.copy(projectSearchQuery = query) }
  }

  fun selectProject(projectId: String) {
    _uiState.update { it.copy(selectedProjectId = projectId) }
  }

  fun toggleProjectCompleted(projectId: String) {
    viewModelScope.launch { dataStore.toggleJavaProjectCompleted(projectId) }
  }

  // ---- 12 Frameworks ----
  fun selectFrameworkCategory(category: JavaFrameworkCategory?) {
    val matching = if (category == null) frameworks else frameworks.filter { it.category == category }
    val keep = matching.any { it.id == _uiState.value.selectedFrameworkId }
    _uiState.update {
      it.copy(
        selectedFrameworkCategory = category,
        selectedFrameworkId = if (keep) it.selectedFrameworkId else matching.firstOrNull()?.id ?: it.selectedFrameworkId
      )
    }
  }

  fun selectFramework(frameworkId: String) {
    _uiState.update { it.copy(selectedFrameworkId = frameworkId) }
  }

  fun toggleFrameworkExplored(frameworkId: String) {
    viewModelScope.launch { dataStore.toggleJavaFrameworkExplored(frameworkId) }
  }

  // ---- 12 Live-Graded Coding Practice Problems ----
  fun selectPracticeDifficulty(difficulty: JavaPracticeDifficulty?) {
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
          practiceRunStatus = "", practiceRunOutput = "", practiceRunError = "", practiceEvaluations = emptyList()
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
        practiceRunStatus = "", practiceRunOutput = "", practiceRunError = "", practiceEvaluations = emptyList()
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
        practiceRunStatus = "", practiceRunOutput = "", practiceRunError = "", practiceEvaluations = emptyList()
      )
    }
  }

  fun runPracticeCode() {
    val snapshot = _uiState.value
    if (snapshot.isPracticeRunning) return
    if (snapshot.practiceCodeInput.isBlank()) {
      _uiState.update {
        it.copy(practiceRunStatus = "Validation Error", practiceRunError = "Java source code cannot be empty.", practiceRunOutput = "")
      }
      return
    }
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        isPracticeRunning = true, practiceRunStatus = "Compiling & running on Judge0 Java...",
        practiceRunOutput = "", practiceRunError = "", practiceEvaluations = emptyList()
      )
    }
    viewModelScope.launch(Dispatchers.IO) {
      try {
        val res = compilerExecutor(snapshot.practiceCodeInput, snapshot.practiceStdinInput)
        val safeOutput = Judge0CompilerClient.capConsoleText(res.output)
        val safeErrText = Judge0CompilerClient.capConsoleText(
          listOf(res.compilerError, res.runtimeError).filter { it.isNotBlank() }.joinToString("\n"),
          maxChars = Judge0CompilerClient.MAX_DISPLAY_ERROR_CHARS,
          maxLines = Judge0CompilerClient.MAX_DISPLAY_ERROR_LINES
        )
        _uiState.update {
          it.copy(
            isPracticeRunning = false,
            practiceRunStatus = res.statusDescription.ifBlank { if (res.success) "Accepted" else "Failed" },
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
              ?: "Java execution failed unexpectedly (${t::class.java.simpleName})."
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
        it.copy(practiceRunStatus = "Validation Error", practiceRunError = "Write Java code before submitting.", practiceEvaluations = emptyList())
      }
      return
    }
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        isPracticeRunning = true,
        practiceRunStatus = "Grading ${problem.testCases.size} test cases on Judge0 Java...",
        practiceRunOutput = "", practiceRunError = "", practiceEvaluations = emptyList()
      )
    }
    viewModelScope.launch(Dispatchers.IO) {
      val evaluations = mutableListOf<JavaTestCaseEvaluation>()
      var firstCompilerError = ""
      try {
        problem.testCases.forEachIndexed { idx, tc ->
          if (firstCompilerError.isNotEmpty()) {
            evaluations.add(JavaTestCaseEvaluation(tc.label, tc.stdin, tc.expectedOutput, "", firstCompilerError, false))
            return@forEachIndexed
          }
          if (idx > 0) delay(350L)
          val res = compilerExecutor(snapshot.practiceCodeInput, tc.stdin)
          if (res.compilerError.isNotBlank()) firstCompilerError = res.compilerError
          val err = listOf(res.compilerError, res.runtimeError).filter { it.isNotBlank() }.joinToString("\n")
          val passed = res.success && err.isBlank() && normalizeOutput(res.output) == normalizeOutput(tc.expectedOutput)
          evaluations.add(JavaTestCaseEvaluation(tc.label, tc.stdin, tc.expectedOutput, res.output.trimEnd(), err, passed))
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
          dataStore.recordJavaPracticeAttempt(
            JavaPracticeHistoryEntry(problem.id, problem.title, passedCount, total, System.currentTimeMillis())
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

  // ---- 45 Quizzes ----
  fun selectQuizLevel(level: JavaLevel) {
    _uiState.update { it.copy(selectedQuizLevel = level) }
  }

  fun selectQuizOption(questionId: String, optionIndex: Int) {
    if (_uiState.value.quizSubmittedIds.contains(questionId)) return
    _uiState.update { it.copy(quizSelectedOptions = it.quizSelectedOptions + (questionId to optionIndex)) }
  }

  fun submitQuizAnswer(question: JavaQuizQuestion) {
    val state = _uiState.value
    if (state.quizSubmittedIds.contains(question.id)) return
    val selected = state.quizSelectedOptions[question.id] ?: return
    val isCorrect = selected == question.correctIndex
    _uiState.update { it.copy(quizSubmittedIds = it.quizSubmittedIds + question.id) }
    viewModelScope.launch {
      dataStore.recordJavaQuizResult(question.id, isCorrect)
      val levelQs = allQuizQuestions.filter { it.level == question.level }
      val updatedCorrect = state.progress.correctQuizIds + if (isCorrect) setOf(question.id) else emptySet()
      dataStore.updateJavaQuizBestScore(question.level, levelQs.count { updatedCorrect.contains(it.id) })
    }
  }

  fun resetQuizLevel(level: JavaLevel) {
    val ids = allQuizQuestions.filter { it.level == level }.map { it.id }.toSet()
    _uiState.update {
      it.copy(quizSelectedOptions = it.quizSelectedOptions - ids, quizSubmittedIds = it.quizSubmittedIds - ids)
    }
  }

  // ---- 110 Interview Q&As ----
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

  // ---- Real Working Java Compiler + Batch Stdin Runner ----
  fun openCodeInCompiler(title: String, code: String, stdin: String = "") {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update { state ->
      state.copy(
        activeTab = JavaCourseTab.COMPILER,
        activeSampleCode = code,
        activeSampleStdin = stdin,
        compilerState = state.compilerState.copy(
          code = code, stdin = stdin, selectedSampleTitle = title,
          programOutput = "", compilerError = "", runtimeError = "", statusDescription = "",
          executionTimeSeconds = null, memoryKb = null, exitStatus = null,
          batchResults = emptyList(),
          statusMessage = "Loaded \"$title\" into Java Compiler."
        )
      )
    }
  }

  fun updateCompilerCode(newCode: String) {
    val cur = _uiState.value.compilerState
    if (cur.compilerError.isNotBlank() || cur.runtimeError.isNotBlank()) Judge0CompilerService.clearLatestApiError()
    _uiState.update { state ->
      val c = state.compilerState
      val hasErr = c.compilerError.isNotBlank() || c.runtimeError.isNotBlank()
      state.copy(
        compilerState = c.copy(
          code = newCode, statusMessage = null,
          compilerError = if (hasErr) "" else c.compilerError,
          runtimeError = if (hasErr) "" else c.runtimeError,
          statusDescription = if (hasErr) "" else c.statusDescription,
          exitStatus = if (hasErr) null else c.exitStatus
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
        interactiveSession = InteractiveSessionState(),
        statusMessage = "Editor cleared."
      ))
    }
  }

  fun updateCompilerStdin(newStdin: String) {
    _uiState.update { it.copy(compilerState = it.compilerState.copy(stdin = newStdin)) }
  }

  fun updateBatchInputsText(text: String) {
    _uiState.update { it.copy(compilerState = it.compilerState.copy(batchInputsText = text)) }
  }

  fun clearCompilerOutput() {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(compilerState = it.compilerState.copy(
        programOutput = "", compilerError = "", runtimeError = "", statusDescription = "",
        executionTimeSeconds = null, memoryKb = null, exitStatus = null, batchResults = emptyList(),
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
        executionTimeSeconds = null, memoryKb = null, exitStatus = null, batchResults = emptyList(),
        interactiveSession = InteractiveSessionState(),
        statusMessage = "Reset code to \"${it.compilerState.selectedSampleTitle}\"."
      ))
    }
  }

  fun runCompilerCode() {
    val current = _uiState.value.compilerState
    if (current.isRunning || current.isBatchRunning) return
    if (current.code.isBlank()) {
      _uiState.update {
        it.copy(compilerState = it.compilerState.copy(
          isRunning = false, programOutput = "",
          compilerError = "Source code cannot be empty. Write or select a Java program before clicking Run.",
          runtimeError = "", statusDescription = "Validation Error",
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
        statusDescription = "Compiling & executing on Judge0 Java...",
        executionTimeSeconds = null, memoryKb = null, exitStatus = null,
        interactiveSession = InteractiveSessionState(
          phase = InteractiveExecutionPhase.RUNNING,
          isRunning = true,
          statusSummary = "Executing Java..."
        ),
        statusMessage = "Submitting Main.java to Judge0 sandbox..."
      ))
    }
    viewModelScope.launch(Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.startSession(
          language = CompilerLanguage.JAVA,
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
    if (current.isRunning || current.isBatchRunning || !current.interactiveSession.isWaitingForInput) return
    _uiState.update {
      it.copy(compilerState = current.copy(
        isRunning = true,
        interactiveSession = current.interactiveSession.copy(
          phase = InteractiveExecutionPhase.RUNNING,
          isRunning = true,
          statusSummary = "Sending stdin..."
        ),
        statusMessage = "Sending input #${current.interactiveSession.pendingInputIndex}..."
      ))
    }
    viewModelScope.launch(Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.submitInput(
          language = CompilerLanguage.JAVA,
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
    if (current.isRunning || current.isBatchRunning || !current.interactiveSession.isWaitingForInput) return
    _uiState.update {
      it.copy(compilerState = current.copy(
        isRunning = true,
        interactiveSession = current.interactiveSession.copy(
          phase = InteractiveExecutionPhase.RUNNING,
          isRunning = true,
          statusSummary = "Sending EOF..."
        )
      ))
    }
    viewModelScope.launch(Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.finishWithEof(
          language = CompilerLanguage.JAVA,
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
        state.copy(compilerState = state.compilerState.copy(
          isRunning = false,
          programOutput = result?.output.orEmpty(),
          compilerError = "",
          runtimeError = "",
          statusDescription = "Waiting for Input #${session.pendingInputIndex}",
          interactiveSession = session,
          statusMessage = session.statusSummary
        ))
      } else {
        val safeOutput = result?.output.orEmpty()
        val safeCompilerErr = result?.compilerError.orEmpty()
        val safeRuntimeErr = result?.runtimeError.orEmpty()
        state.copy(compilerState = state.compilerState.copy(
          isRunning = false,
          compilerVersion = result?.compilerVersion?.ifBlank { state.compilerState.compilerVersion }
            ?: state.compilerState.compilerVersion,
          programOutput = safeOutput, compilerError = safeCompilerErr, runtimeError = safeRuntimeErr,
          statusDescription = result?.statusDescription.orEmpty(),
          executionTimeSeconds = result?.executionTimeSeconds,
          memoryKb = result?.memoryKb,
          exitStatus = result?.exitStatus,
          interactiveSession = session,
          statusMessage = when {
            safeCompilerErr.isNotEmpty() -> "${result?.statusDescription?.ifBlank { "Compilation Error" } ?: "Compilation Error"} — fix errors below."
            safeRuntimeErr.isNotEmpty() -> result?.statusDescription?.ifBlank { "Runtime Error" } ?: "Runtime Error"
            result?.success == true -> "${result.statusDescription.ifBlank { "Accepted" }} • ${result.executionTimeSeconds ?: "0"}s"
            else -> result?.statusDescription?.ifBlank { "Execution finished" } ?: "Execution finished"
          }
        ))
      }
    }
  }

  private fun handleCompilerError(t: Throwable) {
    val msg = t.message?.takeIf { it.isNotBlank() }
      ?: "Java execution failed unexpectedly (${t::class.java.simpleName})."
    _uiState.update { state ->
      state.copy(compilerState = state.compilerState.copy(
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
      ))
    }
  }

  fun runBatchInputs() {
    val current = _uiState.value.compilerState
    if (current.isRunning || current.isBatchRunning || current.code.isBlank()) return
    val inputs = current.batchInputsText.split("\n---\n").map { it.trimEnd() }.ifEmpty { listOf("") }
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(compilerState = it.compilerState.copy(
        isBatchRunning = true, batchResults = emptyList(),
        statusMessage = "Running ${inputs.size} batch input sets..."
      ))
    }
    viewModelScope.launch(Dispatchers.IO) {
      val results = mutableListOf<JavaBatchInputResult>()
      try {
        inputs.forEachIndexed { idx, stdinCase ->
          if (idx > 0) delay(350L)
          val res = compilerExecutor(current.code, stdinCase)
          val err = Judge0CompilerClient.capConsoleText(
            listOf(res.compilerError, res.runtimeError).filter { it.isNotBlank() }.joinToString("\n"),
            maxChars = Judge0CompilerClient.MAX_DISPLAY_ERROR_CHARS,
            maxLines = Judge0CompilerClient.MAX_DISPLAY_ERROR_LINES
          )
          results.add(
            JavaBatchInputResult(
              idx + 1,
              stdinCase,
              Judge0CompilerClient.capConsoleText(res.output.trimEnd()),
              err,
              res.success && err.isBlank(),
              res.executionTimeSeconds
            )
          )
        }
        _uiState.update { state ->
          state.copy(compilerState = state.compilerState.copy(
            isBatchRunning = false, batchResults = results,
            statusMessage = "Batch run finished: ${results.count { it.success }}/${results.size} passed."
          ))
        }
      } catch (e: CancellationException) {
        throw e
      } catch (t: Throwable) {
        _uiState.update { state ->
          state.copy(compilerState = state.compilerState.copy(
            isBatchRunning = false,
            batchResults = results,
            runtimeError = t.message?.takeIf { msg -> msg.isNotBlank() }
              ?: "Batch execution failed unexpectedly (${t::class.java.simpleName}).",
            statusMessage = "Batch run aborted due to execution error."
          ))
        }
      } finally {
        if (_uiState.value.compilerState.isBatchRunning) {
          _uiState.update { it.copy(compilerState = it.compilerState.copy(isBatchRunning = false)) }
        }
      }
    }
  }

  fun saveCurrentProgram(titleInput: String) {
    val state = _uiState.value
    val title = titleInput.trim().ifBlank { "My Java Program" }
    val saved = CSavedProgram(
      id = UUID.randomUUID().toString(), title = title, code = state.compilerState.code,
      stdin = state.compilerState.stdin, savedAtMillis = System.currentTimeMillis(),
      languageId = CompilerLanguage.JAVA.id
    )
    viewModelScope.launch { dataStore.saveJavaProgram(saved) }
    _uiState.update { it.copy(compilerState = it.compilerState.copy(statusMessage = "Saved \"$title\" to Java workspace.")) }
  }

  fun loadSavedProgram(program: CSavedProgram) {
    openCodeInCompiler(program.title, program.code, program.stdin)
  }

  fun deleteSavedProgram(programId: String) {
    viewModelScope.launch { dataStore.deleteJavaSavedProgram(programId) }
  }

  fun completedLessonsCountForLevel(level: JavaLevel): Int {
    val ids = allLessons.filter { it.level == level }.map { it.id }.toSet()
    return _uiState.value.progress.completedLessonIds.count { ids.contains(it) }
  }

  fun totalLessonsForLevel(level: JavaLevel): Int = allLessons.count { it.level == level }

  fun overallCompletionPercent(): Int {
    val p = _uiState.value.progress
    val total = allLessons.size + allPrograms.size + miniProjects.size + frameworks.size + practiceProblems.size + allQuizQuestions.size
    if (total == 0) return 0
    val done = p.completedLessonIds.size + p.completedProgramIds.size + p.completedProjectIds.size +
      p.exploredFrameworkIds.size + p.solvedPracticeIds.size + p.correctQuizIds.size
    return ((done.toFloat() / total.toFloat()) * 100f).toInt().coerceIn(0, 100)
  }
}
