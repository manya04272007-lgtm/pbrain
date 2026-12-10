package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MasteryProgressTracker
import com.example.data.PbrainActivityTracker
import com.example.data.dsa.DsaAdjacencyGraphParser
import com.example.data.dsa.DsaGraphAlgorithmEngine
import com.example.data.dsa.DsaGraphAlgorithmKind
import com.example.data.dsa.DsaNotesProgressDataStore
import com.example.data.dsa.DsaPracticeGraphResult
import com.example.data.dsa.DsaRepository
import com.example.data.dsa.DsaVisualizerEnginePart1
import com.example.data.dsa.DsaVisualizerEnginePart2
import com.example.data.dsanotes.DsaNotesRepository
import com.example.model.CompilerLanguage
import com.example.model.DsaCourseTab
import com.example.model.DsaDifficulty
import com.example.model.DsaInterviewQuestion
import com.example.model.DsaNotesDifficultyFilter
import com.example.model.DsaNotesRunnerState
import com.example.model.DsaNotesSubView
import com.example.model.DsaNotesTopic
import com.example.model.DsaPracticeCategory
import com.example.model.DsaPracticeProblem
import com.example.model.DsaTopicContent
import com.example.model.DsaTopicId
import com.example.model.DsaVisSpeed
import com.example.model.DsaVisualizerUiState
import com.example.network.CodeExecutionResult
import com.example.network.Judge0CompilerClient
import com.example.network.Judge0CompilerService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class DsaExecutionVerdict(val label: String) {
  IDLE(""),
  RUNNING("Running"),
  ACCEPTED("Accepted"),
  WRONG_ANSWER("Wrong Answer"),
  COMPILATION_ERROR("Compilation Error"),
  RUNTIME_ERROR("Runtime Error"),
  TIME_LIMIT_EXCEEDED("Time Limit Exceeded"),
  EXECUTED("Executed")
}

enum class DsaOutputTab(val label: String) {
  OUTPUT("Output"),
  GRAPH_DIAGRAM("Graph Diagram"),
  CUSTOM_INPUT("Custom Input"),
  TEST_CASES("Test Cases"),
  ERRORS("Errors"),
  DETAILS("Execution Details")
}

data class DsaTestCaseResult(
  val number: Int = 1,
  val name: String,
  val stdin: String = "",
  val passed: Boolean,
  val expectedOutput: String,
  val actualOutput: String,
  val errorMessage: String = "",
  val executionTimeSeconds: String? = null,
  val exitCode: String? = null,
  val statusLabel: String = if (passed) "Accepted" else "Wrong Answer"
)

data class DsaUiState(
  val activeTab: DsaCourseTab = DsaCourseTab.HOME,
  val selectedTopicId: DsaTopicId = DsaTopicId.ARRAYS,
  val selectedExampleLanguage: CompilerLanguage = CompilerLanguage.PYTHON,
  val visualizer: DsaVisualizerUiState = DsaVisualizerUiState(),
  val completedTopicIds: Set<DsaTopicId> = emptySet(),
  // Practice Zone state (Strictly coding only)
  val selectedPracticeCategory: DsaPracticeCategory? = null,
  val selectedPracticeDifficulty: DsaDifficulty? = null,
  val selectedPracticeLanguage: CompilerLanguage = CompilerLanguage.PYTHON,
  val activeProblemId: String = "dsa_p1",
  val codeInput: String = "",
  val stdinInput: String = "",
  val isShowingSolution: Boolean = false,
  val isCodeRunning: Boolean = false,
  val activeOutputTab: DsaOutputTab = DsaOutputTab.OUTPUT,
  val hasRunCode: Boolean = false,
  val verdict: DsaExecutionVerdict = DsaExecutionVerdict.IDLE,
  val executionStatus: String = "",
  val programOutput: String = "",
  val parsedGraphResult: DsaPracticeGraphResult = DsaPracticeGraphResult.Empty,
  val compilerError: String = "",
  val runtimeError: String = "",
  val executionTimeSeconds: String? = null,
  val memoryKb: Int? = null,
  val exitCode: String? = null,
  val compilerVersion: String = "",
  val executedProvider: String = "",
  val lastExecutedStdin: String = "",
  val passedTestCasesCount: Int = 0,
  val totalTestCasesCount: Int = 0,
  val testCaseResults: List<DsaTestCaseResult> = emptyList(),
  val solvedProblemIds: Set<String> = emptySet(),
  // DSA Learning Notes ("DSA NOTES & INTERVIEW PREPARATION") state
  val notesSubView: DsaNotesSubView = DsaNotesSubView.CATALOG,
  val selectedNotesTopicId: String = "arrays_hashing",
  val selectedNotesQuestionId: String = "q_01_01",
  val notesSearchQuery: String = "",
  val notesDifficultyFilter: DsaNotesDifficultyFilter = DsaNotesDifficultyFilter.ALL,
  val notesBookmarkedOnly: Boolean = false,
  val completedNotesQuestionIds: Set<String> = emptySet(),
  val bookmarkedNotesQuestionIds: Set<String> = emptySet(),
  val completedNotesTopicIds: Set<String> = emptySet(),
  val notesRunner: DsaNotesRunnerState = DsaNotesRunnerState(),
  val notesRunnerSourceKind: String = "TOPIC",
  val notesChecklistExpanded: Boolean = true
)

class DsaCourseViewModel(
  application: Application,
  private val codeExecutor: suspend (CompilerLanguage, String, String) -> CodeExecutionResult = { lang, code, stdin ->
    Judge0CompilerService.executeProgram(language = lang, code = code, stdin = stdin)
  }
) : AndroidViewModel(application) {

  constructor(application: Application) : this(
    application = application,
    codeExecutor = { lang, code, stdin ->
      Judge0CompilerService.executeProgram(language = lang, code = code, stdin = stdin)
    }
  )

  val allTopics: List<DsaTopicContent> = DsaRepository.topics
  val allProblems: List<DsaPracticeProblem> = DsaRepository.practiceProblems
  val allNotesTopics: List<DsaNotesTopic> = DsaNotesRepository.topics
  val allNotesQuestions: List<DsaInterviewQuestion> = DsaNotesRepository.questions

  private val notesDataStore = DsaNotesProgressDataStore(application)

  private val _uiState = MutableStateFlow(createInitialState())
  val uiState: StateFlow<DsaUiState> = _uiState.asStateFlow()

  private var playbackJob: Job? = null
  private var runJob: Job? = null
  private var notesRunJob: Job? = null

  init {
    viewModelScope.launch {
      try {
        notesDataStore.progressFlow.collectLatest { progress ->
          _uiState.update { state ->
            state.copy(
              completedNotesQuestionIds = progress.completedQuestionIds,
              bookmarkedNotesQuestionIds = progress.bookmarkedQuestionIds,
              completedNotesTopicIds = progress.completedTopicIds
            )
          }
        }
      } catch (ce: CancellationException) {
        throw ce
      } catch (_: Exception) {
        // Keep in-memory progress if DataStore is unavailable
      }
    }
  }

  private fun createInitialState(): DsaUiState {
    val firstTopic = DsaTopicId.ARRAYS
    val firstProblem = DsaRepository.practiceProblems.first()
    val defaultLang = CompilerLanguage.PYTHON
    val initialNotesTopic = DsaNotesRepository.topics.first()
    val initialTopicExample = initialNotesTopic.runnableExamples.firstOrNull { it.language == defaultLang }
      ?: initialNotesTopic.runnableExamples.first()
    return DsaUiState(
      selectedTopicId = firstTopic,
      visualizer = buildVisualizerState(firstTopic, mode = null, customValue = "42", customTarget = "23"),
      activeProblemId = firstProblem.id,
      selectedPracticeLanguage = defaultLang,
      codeInput = firstProblem.starterCodeByLanguage[defaultLang].orEmpty(),
      stdinInput = firstProblem.sampleInput,
      isShowingSolution = false,
      totalTestCasesCount = firstProblem.testCases.size,
      selectedNotesTopicId = initialNotesTopic.id,
      selectedNotesQuestionId = DsaNotesRepository.questions.first().id,
      notesRunner = DsaNotesRunnerState(
        sourceTitle = "${initialNotesTopic.title}: ${initialTopicExample.title}",
        selectedLanguage = initialTopicExample.language,
        codeInput = initialTopicExample.sourceCode,
        stdinInput = initialTopicExample.sampleInput,
        expectedOutput = initialTopicExample.expectedOutput
      ),
      notesRunnerSourceKind = "TOPIC"
    )
  }

  private fun buildVisualizerState(
    topicId: DsaTopicId,
    mode: String?,
    customValue: String,
    customTarget: String,
    speed: DsaVisSpeed = DsaVisSpeed.NORMAL
  ): DsaVisualizerUiState {
    val modes = DsaVisualizerEnginePart1.modesFor(topicId)
      .ifEmpty { DsaVisualizerEnginePart2.modesFor(topicId) }
    val resolvedMode = if (mode != null && modes.contains(mode)) mode else modes.firstOrNull().orEmpty()
    val steps = DsaVisualizerEnginePart1.buildSteps(topicId, resolvedMode, customValue, customTarget)
    return DsaVisualizerUiState(
      topicId = topicId,
      modeOptions = modes,
      selectedMode = resolvedMode,
      customValueInput = customValue,
      customTargetInput = customTarget,
      steps = steps,
      currentStepIndex = 0,
      isPlaying = false,
      speed = speed
    )
  }

  fun selectTab(tab: DsaCourseTab) {
    if (tab != DsaCourseTab.TOPIC_DETAIL) {
      pauseVisualization()
    }
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun openTopic(topicId: DsaTopicId) {
    pauseVisualization()
    val defaultVal = when (topicId) {
      DsaTopicId.STRINGS -> "PBRAIN"
      DsaTopicId.TIME_COMPLEXITY -> "16"
      DsaTopicId.SPACE_COMPLEXITY -> "5"
      else -> "42"
    }
    val defaultTarget = when (topicId) {
      DsaTopicId.BINARY_SEARCH_TREES -> "60"
      DsaTopicId.HASH_TABLES -> "17"
      else -> "23"
    }
    _uiState.update { state ->
      state.copy(
        activeTab = DsaCourseTab.TOPIC_DETAIL,
        selectedTopicId = topicId,
        visualizer = buildVisualizerState(
          topicId = topicId,
          mode = null,
          customValue = defaultVal,
          customTarget = defaultTarget,
          speed = state.visualizer.speed
        ),
        completedTopicIds = state.completedTopicIds + topicId
      )
    }
    MasteryProgressTracker.setLessonCompleted("dsa_${topicId.id}", true)
  }

  fun openPracticeForTopic(topic: DsaTopicContent) {
    pauseVisualization()
    val category = topic.relatedPracticeCategory
    val matchingProblem = if (category != null) {
      allProblems.firstOrNull { it.category == category }
    } else {
      null
    } ?: allProblems.first()

    _uiState.update { state ->
      val lang = state.selectedPracticeLanguage
      clearExecutionFields(
        state.copy(
          activeTab = DsaCourseTab.PRACTICE,
          selectedPracticeCategory = category,
          activeProblemId = matchingProblem.id,
          codeInput = matchingProblem.starterCodeByLanguage[lang].orEmpty(),
          stdinInput = matchingProblem.sampleInput,
          isShowingSolution = false,
          totalTestCasesCount = matchingProblem.testCases.size
        )
      )
    }
  }

  fun selectExampleLanguage(language: CompilerLanguage) {
    _uiState.update { it.copy(selectedExampleLanguage = language) }
  }

  // ===== Visualizer Playback Controls =====
  fun selectVisualizerMode(mode: String) {
    pauseVisualization()
    _uiState.update { state ->
      val v = state.visualizer
      state.copy(
        visualizer = buildVisualizerState(
          topicId = v.topicId,
          mode = mode,
          customValue = v.customValueInput,
          customTarget = v.customTargetInput,
          speed = v.speed
        )
      )
    }
  }

  fun updateVisualizerInputs(customValue: String? = null, customTarget: String? = null) {
    pauseVisualization()
    _uiState.update { state ->
      val v = state.visualizer
      val nextVal = customValue ?: v.customValueInput
      val nextTarget = customTarget ?: v.customTargetInput
      state.copy(
        visualizer = buildVisualizerState(
          topicId = v.topicId,
          mode = v.selectedMode,
          customValue = nextVal,
          customTarget = nextTarget,
          speed = v.speed
        )
      )
    }
  }

  fun startVisualization() {
    val vis = _uiState.value.visualizer
    if (vis.steps.isEmpty()) return
    if (vis.currentStepIndex >= vis.steps.lastIndex) {
      _uiState.update { it.copy(visualizer = it.visualizer.copy(currentStepIndex = 0)) }
    }
    playbackJob?.cancel()
    _uiState.update { it.copy(visualizer = it.visualizer.copy(isPlaying = true)) }
    playbackJob = viewModelScope.launch {
      while (true) {
        val current = _uiState.value.visualizer
        if (!current.isPlaying) break
        delay(current.speed.delayMillis)
        val latest = _uiState.value.visualizer
        if (latest.currentStepIndex < latest.steps.lastIndex) {
          _uiState.update { s ->
            s.copy(visualizer = s.visualizer.copy(currentStepIndex = s.visualizer.currentStepIndex + 1))
          }
        } else {
          _uiState.update { s ->
            s.copy(visualizer = s.visualizer.copy(isPlaying = false))
          }
          break
        }
      }
    }
  }

  fun pauseVisualization() {
    playbackJob?.cancel()
    playbackJob = null
    _uiState.update { it.copy(visualizer = it.visualizer.copy(isPlaying = false)) }
  }

  fun nextStep() {
    pauseVisualization()
    _uiState.update { state ->
      val v = state.visualizer
      val nextIdx = (v.currentStepIndex + 1).coerceAtMost((v.steps.size - 1).coerceAtLeast(0))
      state.copy(visualizer = v.copy(currentStepIndex = nextIdx))
    }
  }

  fun previousStep() {
    pauseVisualization()
    _uiState.update { state ->
      val v = state.visualizer
      val prevIdx = (v.currentStepIndex - 1).coerceAtLeast(0)
      state.copy(visualizer = v.copy(currentStepIndex = prevIdx))
    }
  }

  fun resetVisualization() {
    pauseVisualization()
    _uiState.update { state ->
      state.copy(visualizer = state.visualizer.copy(currentStepIndex = 0, isPlaying = false))
    }
  }

  fun setVisualizationSpeed(speed: DsaVisSpeed) {
    _uiState.update { state ->
      state.copy(visualizer = state.visualizer.copy(speed = speed))
    }
  }

  // ===== Practice Zone Actions (Strictly Coding Practice) =====
  fun filteredProblems(): List<DsaPracticeProblem> {
    val state = _uiState.value
    return allProblems.filter { prob ->
      val matchCat = state.selectedPracticeCategory == null || prob.category == state.selectedPracticeCategory
      val matchDiff = state.selectedPracticeDifficulty == null || prob.difficulty == state.selectedPracticeDifficulty
      matchCat && matchDiff
    }
  }

  fun selectPracticeCategory(category: DsaPracticeCategory?) {
    _uiState.update { state ->
      val next = allProblems.firstOrNull {
        (category == null || it.category == category) &&
          (state.selectedPracticeDifficulty == null || it.difficulty == state.selectedPracticeDifficulty)
      } ?: allProblems.firstOrNull { category == null || it.category == category }
        ?: allProblems.first()
      loadProblemIntoState(state.copy(selectedPracticeCategory = category), next)
    }
  }

  fun selectPracticeDifficulty(difficulty: DsaDifficulty?) {
    _uiState.update { state ->
      val next = allProblems.firstOrNull {
        (state.selectedPracticeCategory == null || it.category == state.selectedPracticeCategory) &&
          (difficulty == null || it.difficulty == difficulty)
      } ?: allProblems.firstOrNull { difficulty == null || it.difficulty == difficulty }
        ?: allProblems.first()
      loadProblemIntoState(state.copy(selectedPracticeDifficulty = difficulty), next)
    }
  }

  fun selectPracticeLanguage(language: CompilerLanguage) {
    if (language !in listOf(CompilerLanguage.C, CompilerLanguage.CPP, CompilerLanguage.JAVA, CompilerLanguage.PYTHON)) {
      return
    }
    _uiState.update { state ->
      val active = allProblems.firstOrNull { it.id == state.activeProblemId } ?: allProblems.first()
      val nextCode = if (state.isShowingSolution) {
        active.solutionCodeByLanguage[language].orEmpty()
      } else {
        active.starterCodeByLanguage[language].orEmpty()
      }
      clearExecutionFields(
        state.copy(
          selectedPracticeLanguage = language,
          codeInput = nextCode,
          totalTestCasesCount = active.testCases.size
        )
      )
    }
  }

  fun selectPracticeProblem(problemId: String) {
    val problem = allProblems.firstOrNull { it.id == problemId } ?: return
    _uiState.update { state -> loadProblemIntoState(state, problem) }
  }

  private fun loadProblemIntoState(state: DsaUiState, problem: DsaPracticeProblem): DsaUiState {
    val lang = state.selectedPracticeLanguage
    return clearExecutionFields(
      state.copy(
        activeProblemId = problem.id,
        codeInput = problem.starterCodeByLanguage[lang].orEmpty(),
        stdinInput = problem.sampleInput,
        isShowingSolution = false,
        totalTestCasesCount = problem.testCases.size
      )
    )
  }

  private fun clearExecutionFields(state: DsaUiState, resetTab: Boolean = true): DsaUiState {
    return state.copy(
      activeOutputTab = if (resetTab) DsaOutputTab.OUTPUT else state.activeOutputTab,
      hasRunCode = false,
      verdict = DsaExecutionVerdict.IDLE,
      executionStatus = "",
      programOutput = "",
      parsedGraphResult = DsaPracticeGraphResult.Empty,
      compilerError = "",
      runtimeError = "",
      executionTimeSeconds = null,
      memoryKb = null,
      exitCode = null,
      compilerVersion = "",
      executedProvider = "",
      lastExecutedStdin = "",
      passedTestCasesCount = 0,
      testCaseResults = emptyList()
    )
  }

  fun selectOutputTab(tab: DsaOutputTab) {
    _uiState.update { it.copy(activeOutputTab = tab) }
  }

  fun updateCodeInput(code: String) {
    _uiState.update { it.copy(codeInput = code) }
  }

  fun updateStdinInput(stdin: String) {
    _uiState.update { it.copy(stdinInput = stdin) }
  }

  fun loadSampleInput() {
    val problem = allProblems.firstOrNull { it.id == _uiState.value.activeProblemId } ?: return
    _uiState.update { it.copy(stdinInput = problem.sampleInput) }
  }

  fun loadStarterCode() {
    val state = _uiState.value
    val problem = allProblems.firstOrNull { it.id == state.activeProblemId } ?: return
    _uiState.update {
      it.copy(
        codeInput = problem.starterCodeByLanguage[state.selectedPracticeLanguage].orEmpty(),
        isShowingSolution = false
      )
    }
  }

  fun loadSolutionCode() {
    val state = _uiState.value
    val problem = allProblems.firstOrNull { it.id == state.activeProblemId } ?: return
    _uiState.update {
      it.copy(
        codeInput = problem.solutionCodeByLanguage[state.selectedPracticeLanguage].orEmpty(),
        isShowingSolution = true
      )
    }
  }

  fun resetPracticeCode() {
    val state = _uiState.value
    val problem = allProblems.firstOrNull { it.id == state.activeProblemId } ?: return
    _uiState.update {
      clearExecutionFields(
        it.copy(
          codeInput = problem.starterCodeByLanguage[state.selectedPracticeLanguage].orEmpty(),
          stdinInput = problem.sampleInput,
          isShowingSolution = false,
          totalTestCasesCount = problem.testCases.size
        )
      )
    }
  }

  fun clearPracticeOutput() {
    val totalCases = allProblems.firstOrNull { it.id == _uiState.value.activeProblemId }?.testCases?.size ?: 0
    _uiState.update {
      clearExecutionFields(
        it.copy(totalTestCasesCount = totalCases),
        resetTab = false
      )
    }
  }

  fun runPracticeCode() {
    val state = _uiState.value
    val problem = allProblems.firstOrNull { it.id == state.activeProblemId }
    val totalCases = problem?.testCases?.size ?: 0
    if (state.codeInput.isBlank()) {
      _uiState.update {
        it.copy(
          hasRunCode = true,
          verdict = DsaExecutionVerdict.COMPILATION_ERROR,
          executionStatus = DsaExecutionVerdict.COMPILATION_ERROR.label,
          compilerError = "Source code cannot be empty.",
          runtimeError = "",
          programOutput = "",
          parsedGraphResult = DsaPracticeGraphResult.Empty,
          executionTimeSeconds = null,
          memoryKb = null,
          exitCode = null,
          passedTestCasesCount = 0,
          totalTestCasesCount = totalCases,
          activeOutputTab = DsaOutputTab.ERRORS
        )
      }
      return
    }
    runJob?.cancel()
    runJob = viewModelScope.launch {
      _uiState.update {
        it.copy(
          isCodeRunning = true,
          hasRunCode = true,
          verdict = DsaExecutionVerdict.RUNNING,
          executionStatus = "Compiling & Running (${state.selectedPracticeLanguage.displayName})...",
          programOutput = "",
          parsedGraphResult = DsaPracticeGraphResult.Empty,
          compilerError = "",
          runtimeError = "",
          executionTimeSeconds = null,
          memoryKb = null,
          exitCode = null,
          compilerVersion = "",
          executedProvider = "",
          lastExecutedStdin = state.stdinInput,
          passedTestCasesCount = 0,
          totalTestCasesCount = totalCases,
          testCaseResults = emptyList()
        )
      }
      try {
        val result = codeExecutor(state.selectedPracticeLanguage, state.codeInput, state.stdinInput)
        val rawStdout = result.output.replace("\r\n", "\n")
        val compileErr = result.compilerError.trim()
        val runtimeErr = result.runtimeError.trim()
        val isCompileError = result.statusId == Judge0CompilerClient.STATUS_COMPILATION_ERROR ||
          compileErr.isNotBlank() ||
          result.statusDescription.contains("Compilation", ignoreCase = true)
        val isTle = !isCompileError && (
          result.statusId == Judge0CompilerClient.STATUS_TIME_LIMIT_EXCEEDED ||
            result.statusDescription.contains("Time Limit", ignoreCase = true) ||
            result.exitStatus.equals("timeout", ignoreCase = true)
          )
        val isRuntimeError = !isCompileError && !isTle && (
          !result.success ||
            runtimeErr.isNotBlank() ||
            (result.statusId != null && result.statusId != Judge0CompilerClient.STATUS_ACCEPTED)
          )

        val normalizedStdin = normalizeOutput(state.stdinInput)
        val matchedTestCase = problem?.testCases?.firstOrNull { normalizeOutput(it.stdin) == normalizedStdin }
        val expectedForStdin = when {
          problem == null -> null
          matchedTestCase != null -> matchedTestCase.expectedOutput
          normalizeOutput(problem.sampleInput) == normalizedStdin -> problem.expectedOutput
          else -> null
        }

        val verdict = when {
          isCompileError -> DsaExecutionVerdict.COMPILATION_ERROR
          isTle -> DsaExecutionVerdict.TIME_LIMIT_EXCEEDED
          isRuntimeError -> DsaExecutionVerdict.RUNTIME_ERROR
          expectedForStdin != null -> {
            if (normalizeOutput(rawStdout) == normalizeOutput(expectedForStdin)) {
              DsaExecutionVerdict.ACCEPTED
            } else {
              DsaExecutionVerdict.WRONG_ANSWER
            }
          }
          else -> DsaExecutionVerdict.EXECUTED
        }

        val matchedSample = verdict == DsaExecutionVerdict.ACCEPTED
        val passedCount = if (matchedSample) 1 else 0

        if (problem != null) {
          PbrainActivityTracker.recordCodeExecution(
            language = state.selectedPracticeLanguage,
            sourceCode = state.codeInput,
            result = result,
            titleOverride = "DSA: ${problem.title}"
          )
          if (matchedSample) {
            PbrainActivityTracker.recordPracticeProblemSolved(
              problemId = problem.id,
              title = problem.title,
              language = state.selectedPracticeLanguage
            )
          }
        }

        val nextTab = if ((isCompileError || isTle || isRuntimeError) && rawStdout.isBlank()) {
          DsaOutputTab.ERRORS
        } else {
          DsaOutputTab.OUTPUT
        }

        val preferredAlgo = problem?.let { DsaGraphAlgorithmEngine.algorithmForProblemId(it.id) }
          ?: DsaGraphAlgorithmKind.NONE
        val parsedGraph = runCatching {
          DsaAdjacencyGraphParser.parse(rawStdout, preferredAlgorithm = preferredAlgo)
        }.getOrElse { err ->
          DsaPracticeGraphResult.Error(
            message = err.message ?: "Unable to build graph diagram from output.",
            hint = "Ensure each row prints vertex -> neighbors (for example: A -> B C)."
          )
        }

        _uiState.update { latest ->
          latest.copy(
            isCodeRunning = false,
            hasRunCode = true,
            verdict = verdict,
            executionStatus = verdict.label,
            programOutput = rawStdout,
            parsedGraphResult = parsedGraph,
            compilerError = compileErr,
            runtimeError = runtimeErr,
            executionTimeSeconds = extractDisplayTime(result.executionTimeSeconds),
            memoryKb = result.memoryKb,
            exitCode = extractDisplayExitCode(result.exitStatus),
            compilerVersion = result.compilerVersion.ifBlank { state.selectedPracticeLanguage.defaultCompilerVersion },
            executedProvider = result.executedProvider,
            lastExecutedStdin = state.stdinInput,
            passedTestCasesCount = passedCount,
            totalTestCasesCount = totalCases,
            activeOutputTab = nextTab,
            solvedProblemIds = if (matchedSample && problem != null) {
              latest.solvedProblemIds + problem.id
            } else {
              latest.solvedProblemIds
            }
          )
        }
      } catch (ce: CancellationException) {
        throw ce
      } catch (e: Exception) {
        _uiState.update {
          it.copy(
            isCodeRunning = false,
            hasRunCode = true,
            verdict = DsaExecutionVerdict.RUNTIME_ERROR,
            executionStatus = DsaExecutionVerdict.RUNTIME_ERROR.label,
            parsedGraphResult = DsaPracticeGraphResult.Empty,
            runtimeError = e.message ?: "Unexpected execution error",
            activeOutputTab = DsaOutputTab.ERRORS
          )
        }
      }
    }
  }

  fun runAllTestCases() {
    val state = _uiState.value
    val problem = allProblems.firstOrNull { it.id == state.activeProblemId } ?: return
    if (state.codeInput.isBlank()) {
      _uiState.update {
        it.copy(
          hasRunCode = true,
          verdict = DsaExecutionVerdict.COMPILATION_ERROR,
          executionStatus = DsaExecutionVerdict.COMPILATION_ERROR.label,
          compilerError = "Source code cannot be empty.",
          runtimeError = "",
          programOutput = "",
          totalTestCasesCount = problem.testCases.size,
          passedTestCasesCount = 0,
          activeOutputTab = DsaOutputTab.ERRORS
        )
      }
      return
    }
    runJob?.cancel()
    runJob = viewModelScope.launch {
      _uiState.update {
        it.copy(
          isCodeRunning = true,
          hasRunCode = true,
          verdict = DsaExecutionVerdict.RUNNING,
          executionStatus = "Running ${problem.testCases.size} test cases...",
          programOutput = "",
          parsedGraphResult = DsaPracticeGraphResult.Empty,
          compilerError = "",
          runtimeError = "",
          executionTimeSeconds = null,
          memoryKb = null,
          exitCode = null,
          compilerVersion = "",
          executedProvider = "",
          passedTestCasesCount = 0,
          totalTestCasesCount = problem.testCases.size,
          testCaseResults = emptyList()
        )
      }
      try {
        val results = mutableListOf<DsaTestCaseResult>()
        var lastResult: CodeExecutionResult? = null
        var firstCompileErr = ""
        var firstRuntimeErr = ""
        var hasCompileError = false
        var hasTle = false
        var hasRuntimeError = false

        for ((index, tc) in problem.testCases.withIndex()) {
          val res = codeExecutor(state.selectedPracticeLanguage, state.codeInput, tc.stdin)
          lastResult = res
          val tcStdout = res.output.replace("\r\n", "\n")
          val tcCompileErr = res.compilerError.trim()
          val tcRuntimeErr = res.runtimeError.trim()
          val tcErr = listOf(tcCompileErr, tcRuntimeErr).filter { it.isNotBlank() }.joinToString("\n")
          val isCompileErr = res.statusId == Judge0CompilerClient.STATUS_COMPILATION_ERROR ||
            tcCompileErr.isNotBlank() ||
            res.statusDescription.contains("Compilation", ignoreCase = true)
          val isTle = !isCompileErr && (
            res.statusId == Judge0CompilerClient.STATUS_TIME_LIMIT_EXCEEDED ||
              res.statusDescription.contains("Time Limit", ignoreCase = true) ||
              res.exitStatus.equals("timeout", ignoreCase = true)
            )
          val isRuntimeErr = !isCompileErr && !isTle && (
            !res.success ||
              tcRuntimeErr.isNotBlank() ||
              (res.statusId != null && res.statusId != Judge0CompilerClient.STATUS_ACCEPTED)
            )
          val passed = !isCompileErr && !isTle && !isRuntimeErr &&
            normalizeOutput(tcStdout) == normalizeOutput(tc.expectedOutput)

          if (isCompileErr) {
            hasCompileError = true
            if (firstCompileErr.isBlank()) {
              firstCompileErr = tcCompileErr.ifBlank { tcErr.ifBlank { "Compilation failed." } }
            }
          }
          if (isTle) {
            hasTle = true
            if (firstRuntimeErr.isBlank()) firstRuntimeErr = tcRuntimeErr.ifBlank { "Execution exceeded time limit." }
          }
          if (isRuntimeErr) {
            hasRuntimeError = true
            if (firstRuntimeErr.isBlank()) firstRuntimeErr = tcRuntimeErr.ifBlank { tcErr }
          }

          val tcVerdict = when {
            isCompileErr -> DsaExecutionVerdict.COMPILATION_ERROR.label
            isTle -> DsaExecutionVerdict.TIME_LIMIT_EXCEEDED.label
            isRuntimeErr -> DsaExecutionVerdict.RUNTIME_ERROR.label
            passed -> DsaExecutionVerdict.ACCEPTED.label
            else -> DsaExecutionVerdict.WRONG_ANSWER.label
          }

          results += DsaTestCaseResult(
            number = index + 1,
            name = tc.name,
            stdin = tc.stdin,
            passed = passed,
            expectedOutput = tc.expectedOutput,
            actualOutput = tcStdout,
            errorMessage = tcErr,
            executionTimeSeconds = extractDisplayTime(res.executionTimeSeconds),
            exitCode = extractDisplayExitCode(res.exitStatus),
            statusLabel = tcVerdict
          )

          if (isCompileErr) {
            // Avoid redundant compiler invocations for remaining test cases when code does not compile.
            for (remIdx in (index + 1) until problem.testCases.size) {
              val remTc = problem.testCases[remIdx]
              results += DsaTestCaseResult(
                number = remIdx + 1,
                name = remTc.name,
                stdin = remTc.stdin,
                passed = false,
                expectedOutput = remTc.expectedOutput,
                actualOutput = tcStdout,
                errorMessage = tcErr,
                executionTimeSeconds = null,
                exitCode = extractDisplayExitCode(res.exitStatus),
                statusLabel = DsaExecutionVerdict.COMPILATION_ERROR.label
              )
            }
            break
          }
        }

        val passedCount = results.count { it.passed }
        val allPassed = passedCount == results.size && results.isNotEmpty()
        val aggregateVerdict = when {
          hasCompileError -> DsaExecutionVerdict.COMPILATION_ERROR
          hasTle -> DsaExecutionVerdict.TIME_LIMIT_EXCEEDED
          hasRuntimeError -> DsaExecutionVerdict.RUNTIME_ERROR
          allPassed -> DsaExecutionVerdict.ACCEPTED
          else -> DsaExecutionVerdict.WRONG_ANSWER
        }

        lastResult?.let { lastRes ->
          PbrainActivityTracker.recordCodeExecution(
            language = state.selectedPracticeLanguage,
            sourceCode = state.codeInput,
            result = lastRes.copy(success = allPassed),
            titleOverride = "DSA Tests: ${problem.title} ($passedCount/${results.size})"
          )
        }
        if (allPassed) {
          PbrainActivityTracker.recordPracticeProblemSolved(
            problemId = problem.id,
            title = problem.title,
            language = state.selectedPracticeLanguage
          )
        }

        val primaryStdout = results.firstOrNull { it.actualOutput.isNotEmpty() }?.actualOutput
          ?: results.firstOrNull()?.actualOutput.orEmpty()
        val primaryTime = results.firstOrNull { it.executionTimeSeconds != null }?.executionTimeSeconds
        val primaryExitCode = results.firstOrNull { !it.passed && it.exitCode != null }?.exitCode
          ?: results.lastOrNull { it.exitCode != null }?.exitCode

        val preferredAlgo = DsaGraphAlgorithmEngine.algorithmForProblemId(problem.id)
        val parsedGraph = runCatching {
          DsaAdjacencyGraphParser.parse(primaryStdout, preferredAlgorithm = preferredAlgo)
        }.getOrElse { err ->
          DsaPracticeGraphResult.Error(
            message = err.message ?: "Unable to build graph diagram from test output.",
            hint = "Ensure each vertex row uses arrow notation (for example: A -> B C)."
          )
        }

        _uiState.update { latest ->
          latest.copy(
            isCodeRunning = false,
            hasRunCode = true,
            verdict = aggregateVerdict,
            executionStatus = aggregateVerdict.label,
            programOutput = primaryStdout,
            parsedGraphResult = parsedGraph,
            compilerError = firstCompileErr,
            runtimeError = firstRuntimeErr,
            executionTimeSeconds = primaryTime,
            memoryKb = lastResult?.memoryKb,
            exitCode = primaryExitCode,
            compilerVersion = lastResult?.compilerVersion.orEmpty()
              .ifBlank { state.selectedPracticeLanguage.defaultCompilerVersion },
            executedProvider = lastResult?.executedProvider.orEmpty(),
            lastExecutedStdin = results.firstOrNull()?.stdin.orEmpty(),
            passedTestCasesCount = passedCount,
            totalTestCasesCount = results.size,
            testCaseResults = results,
            activeOutputTab = DsaOutputTab.TEST_CASES,
            solvedProblemIds = if (allPassed) latest.solvedProblemIds + problem.id else latest.solvedProblemIds
          )
        }
      } catch (ce: CancellationException) {
        throw ce
      } catch (e: Exception) {
        _uiState.update {
          it.copy(
            isCodeRunning = false,
            hasRunCode = true,
            verdict = DsaExecutionVerdict.RUNTIME_ERROR,
            executionStatus = DsaExecutionVerdict.RUNTIME_ERROR.label,
            parsedGraphResult = DsaPracticeGraphResult.Empty,
            runtimeError = e.message ?: "Unable to execute test cases",
            activeOutputTab = DsaOutputTab.ERRORS
          )
        }
      }
    }
  }

  private fun extractDisplayExitCode(exitStatus: String?): String? {
    val raw = exitStatus?.trim().orEmpty()
    if (raw.isEmpty()) return null
    return if (Regex("-?\\d+").matches(raw)) raw else null
  }

  private fun extractDisplayTime(rawTime: String?): String? {
    return rawTime?.trim()?.takeIf { it.isNotEmpty() }
  }

  private fun normalizeOutput(raw: String): String {
    return raw.replace("\r\n", "\n")
      .lines()
      .map { it.trimEnd() }
      .dropLastWhile { it.isEmpty() }
      .joinToString("\n")
      .trim()
  }

  fun overallMasteryPercent(): Int {
    val totalUnits = allTopics.size + allProblems.size
    val completed = _uiState.value.completedTopicIds.size + _uiState.value.solvedProblemIds.size
    return ((completed.toFloat() / totalUnits.coerceAtLeast(1).toFloat()) * 100f)
      .toInt()
      .coerceIn(0, 100)
  }

  // ===== DSA Learning Notes ("DSA NOTES & INTERVIEW PREPARATION") Actions =====

  fun openNotesCatalog() {
    pauseVisualization()
    _uiState.update {
      it.copy(
        activeTab = DsaCourseTab.NOTES,
        notesSubView = DsaNotesSubView.CATALOG
      )
    }
  }

  fun openNotesTopic(topicId: String) {
    pauseVisualization()
    notesRunJob?.cancel()
    val topic = DsaNotesRepository.topicById(topicId)
    val preferredLang = _uiState.value.notesRunner.selectedLanguage
    val example = topic.runnableExamples.firstOrNull { it.language == preferredLang }
      ?: topic.runnableExamples.first()
    _uiState.update { state ->
      state.copy(
        activeTab = DsaCourseTab.NOTES,
        notesSubView = DsaNotesSubView.TOPIC_NOTES,
        selectedNotesTopicId = topic.id,
        notesRunnerSourceKind = "TOPIC",
        notesRunner = DsaNotesRunnerState(
          sourceTitle = "${topic.title}: ${example.title}",
          selectedLanguage = example.language,
          codeInput = example.sourceCode,
          stdinInput = example.sampleInput,
          expectedOutput = example.expectedOutput
        )
      )
    }
  }

  fun openNextNotesTopic() {
    val next = DsaNotesRepository.nextTopic(_uiState.value.selectedNotesTopicId) ?: return
    openNotesTopic(next.id)
  }

  fun openPreviousNotesTopic() {
    val prev = DsaNotesRepository.previousTopic(_uiState.value.selectedNotesTopicId) ?: return
    openNotesTopic(prev.id)
  }

  fun openNotesQuestion(questionId: String) {
    pauseVisualization()
    notesRunJob?.cancel()
    val question = DsaNotesRepository.questionById(questionId)
    val preferredLang = _uiState.value.notesRunner.selectedLanguage
    val resolvedLang = if (question.codeByLanguage.containsKey(preferredLang)) {
      preferredLang
    } else {
      CompilerLanguage.PYTHON
    }
    _uiState.update { state ->
      state.copy(
        activeTab = DsaCourseTab.NOTES,
        notesSubView = DsaNotesSubView.QUESTION_DETAIL,
        selectedNotesTopicId = question.topicId,
        selectedNotesQuestionId = question.id,
        notesRunnerSourceKind = "QUESTION",
        notesRunner = DsaNotesRunnerState(
          sourceTitle = "#${question.globalNumber} ${question.title}",
          selectedLanguage = resolvedLang,
          codeInput = question.codeByLanguage[resolvedLang].orEmpty(),
          stdinInput = question.sampleInput,
          expectedOutput = question.expectedOutput
        )
      )
    }
  }

  fun openNextNotesQuestion() {
    val next = DsaNotesRepository.nextQuestionInTopic(_uiState.value.selectedNotesQuestionId) ?: return
    openNotesQuestion(next.id)
  }

  fun openPreviousNotesQuestion() {
    val prev = DsaNotesRepository.previousQuestionInTopic(_uiState.value.selectedNotesQuestionId) ?: return
    openNotesQuestion(prev.id)
  }

  fun backWithinNotes(): Boolean {
    return when (_uiState.value.notesSubView) {
      DsaNotesSubView.QUESTION_DETAIL -> {
        openNotesTopic(_uiState.value.selectedNotesTopicId)
        true
      }
      DsaNotesSubView.TOPIC_NOTES -> {
        _uiState.update { it.copy(notesSubView = DsaNotesSubView.CATALOG) }
        true
      }
      DsaNotesSubView.CATALOG -> false
    }
  }

  fun updateNotesSearchQuery(query: String) {
    _uiState.update { it.copy(notesSearchQuery = query) }
  }

  fun setNotesDifficultyFilter(filter: DsaNotesDifficultyFilter) {
    _uiState.update { it.copy(notesDifficultyFilter = filter) }
  }

  fun toggleNotesBookmarkedOnly() {
    _uiState.update { it.copy(notesBookmarkedOnly = !it.notesBookmarkedOnly) }
  }

  fun toggleNotesChecklistExpanded() {
    _uiState.update { it.copy(notesChecklistExpanded = !it.notesChecklistExpanded) }
  }

  fun toggleNotesQuestionCompleted(questionId: String) {
    _uiState.update { state ->
      val next = state.completedNotesQuestionIds.toMutableSet()
      if (!next.add(questionId)) next.remove(questionId)
      state.copy(completedNotesQuestionIds = next)
    }
    viewModelScope.launch {
      runCatching { notesDataStore.toggleQuestionCompleted(questionId) }
    }
  }

  fun toggleNotesQuestionBookmarked(questionId: String) {
    _uiState.update { state ->
      val next = state.bookmarkedNotesQuestionIds.toMutableSet()
      if (!next.add(questionId)) next.remove(questionId)
      state.copy(bookmarkedNotesQuestionIds = next)
    }
    viewModelScope.launch {
      runCatching { notesDataStore.toggleQuestionBookmarked(questionId) }
    }
  }

  fun toggleNotesTopicCompleted(topicId: String) {
    _uiState.update { state ->
      val next = state.completedNotesTopicIds.toMutableSet()
      if (!next.add(topicId)) next.remove(topicId)
      state.copy(completedNotesTopicIds = next)
    }
    viewModelScope.launch {
      runCatching { notesDataStore.toggleTopicCompleted(topicId) }
    }
  }

  fun selectNotesRunnerLanguage(language: CompilerLanguage) {
    if (language !in listOf(CompilerLanguage.C, CompilerLanguage.CPP, CompilerLanguage.JAVA, CompilerLanguage.PYTHON)) {
      return
    }
    val state = _uiState.value
    if (state.notesRunnerSourceKind == "QUESTION" || state.notesSubView == DsaNotesSubView.QUESTION_DETAIL) {
      loadQuestionIntoRunner(state.selectedNotesQuestionId, language)
    } else {
      loadTopicExampleIntoRunner(state.selectedNotesTopicId, language)
    }
  }

  fun loadTopicExampleIntoRunner(topicId: String, language: CompilerLanguage) {
    notesRunJob?.cancel()
    val topic = DsaNotesRepository.topicById(topicId)
    val example = topic.runnableExamples.firstOrNull { it.language == language }
      ?: topic.runnableExamples.first()
    _uiState.update { state ->
      state.copy(
        notesRunnerSourceKind = "TOPIC",
        notesRunner = DsaNotesRunnerState(
          sourceTitle = "${topic.title}: ${example.title}",
          selectedLanguage = example.language,
          codeInput = example.sourceCode,
          stdinInput = example.sampleInput,
          expectedOutput = example.expectedOutput
        )
      )
    }
  }

  fun loadQuestionIntoRunner(questionId: String, language: CompilerLanguage) {
    notesRunJob?.cancel()
    val question = DsaNotesRepository.questionById(questionId)
    val resolvedLang = if (question.codeByLanguage.containsKey(language)) {
      language
    } else {
      CompilerLanguage.PYTHON
    }
    _uiState.update { state ->
      state.copy(
        notesRunnerSourceKind = "QUESTION",
        notesRunner = DsaNotesRunnerState(
          sourceTitle = "#${question.globalNumber} ${question.title}",
          selectedLanguage = resolvedLang,
          codeInput = question.codeByLanguage[resolvedLang].orEmpty(),
          stdinInput = question.sampleInput,
          expectedOutput = question.expectedOutput
        )
      )
    }
  }

  fun updateNotesRunnerCode(code: String) {
    _uiState.update { state ->
      state.copy(notesRunner = state.notesRunner.copy(codeInput = code))
    }
  }

  fun updateNotesRunnerStdin(stdin: String) {
    _uiState.update { state ->
      state.copy(notesRunner = state.notesRunner.copy(stdinInput = stdin))
    }
  }

  fun clearNotesRunnerOutput() {
    _uiState.update { state ->
      state.copy(
        notesRunner = state.notesRunner.copy(
          hasRun = false,
          stdout = "",
          stderr = "",
          statusDescription = "",
          executionTimeSeconds = null,
          memoryKb = null,
          exitCode = null,
          executedProvider = ""
        )
      )
    }
  }

  fun resetNotesRunnerSample() {
    val state = _uiState.value
    if (state.notesRunnerSourceKind == "QUESTION" || state.notesSubView == DsaNotesSubView.QUESTION_DETAIL) {
      loadQuestionIntoRunner(state.selectedNotesQuestionId, state.notesRunner.selectedLanguage)
    } else {
      loadTopicExampleIntoRunner(state.selectedNotesTopicId, state.notesRunner.selectedLanguage)
    }
  }

  fun runNotesCode() {
    val runner = _uiState.value.notesRunner
    if (runner.codeInput.isBlank()) {
      _uiState.update { state ->
        state.copy(
          notesRunner = state.notesRunner.copy(
            isRunning = false,
            hasRun = true,
            stdout = "",
            stderr = "Source code cannot be empty.",
            statusDescription = "Error"
          )
        )
      }
      return
    }
    notesRunJob?.cancel()
    notesRunJob = viewModelScope.launch {
      _uiState.update { state ->
        state.copy(
          notesRunner = state.notesRunner.copy(
            isRunning = true,
            hasRun = true,
            stdout = "",
            stderr = "",
            statusDescription = "Compiling & Running (${runner.selectedLanguage.displayName})...",
            executionTimeSeconds = null,
            memoryKb = null,
            exitCode = null,
            executedProvider = ""
          )
        )
      }
      try {
        val result = codeExecutor(runner.selectedLanguage, runner.codeInput, runner.stdinInput)
        val rawStdout = result.output.replace("\r\n", "\n")
        val combinedErr = listOf(result.compilerError.trim(), result.runtimeError.trim())
          .filter { it.isNotBlank() }
          .joinToString("\n")
        val status = when {
          result.statusDescription.isNotBlank() -> result.statusDescription
          combinedErr.isNotBlank() -> "Error"
          result.success -> "Accepted"
          else -> "Failed"
        }

        PbrainActivityTracker.recordCodeExecution(
          language = runner.selectedLanguage,
          sourceCode = runner.codeInput,
          result = result,
          titleOverride = "DSA Notes: ${runner.sourceTitle.ifBlank { "Example" }}"
        )

        _uiState.update { state ->
          state.copy(
            notesRunner = state.notesRunner.copy(
              isRunning = false,
              hasRun = true,
              stdout = rawStdout,
              stderr = combinedErr,
              statusDescription = status,
              executionTimeSeconds = extractDisplayTime(result.executionTimeSeconds),
              memoryKb = result.memoryKb,
              exitCode = extractDisplayExitCode(result.exitStatus),
              executedProvider = result.executedProvider
            )
          )
        }
      } catch (ce: CancellationException) {
        throw ce
      } catch (e: Exception) {
        _uiState.update { state ->
          state.copy(
            notesRunner = state.notesRunner.copy(
              isRunning = false,
              hasRun = true,
              stdout = "",
              stderr = e.message ?: "Unexpected execution error",
              statusDescription = "Runtime Error"
            )
          )
        }
      }
    }
  }

  suspend fun executeStandaloneCode(language: CompilerLanguage, code: String): CodeExecutionResult {
    return codeExecutor(language, code, "")
  }

  suspend fun executeStandalonePython(code: String): CodeExecutionResult {
    return codeExecutor(CompilerLanguage.PYTHON, code, "")
  }

  override fun onCleared() {
    playbackJob?.cancel()
    runJob?.cancel()
    notesRunJob?.cancel()
    super.onCleared()
  }
}
