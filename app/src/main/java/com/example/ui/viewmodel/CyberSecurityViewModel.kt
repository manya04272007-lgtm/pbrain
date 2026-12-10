package com.example.ui.viewmodel

import android.app.Application
import android.util.Base64
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.MasteryProgressTracker
import com.example.data.cyber.CyberSecurityAssessmentsData
import com.example.data.cyber.CyberSecurityCodeSamplesPart2
import com.example.data.cyber.CyberSecurityCoreData
import com.example.data.cyber.CyberSecurityDashboardData
import com.example.data.cyber.CyberSecurityLabsAndPracticeData
import com.example.data.cyber.CyberSecurityPracticeDomainsData
import com.example.data.cyber.CyberSecurityProgressDataStore
import com.example.data.cyber.CyberSecuritySystemsAndCryptoData
import com.example.model.CompilerLanguage
import com.example.model.CyberCodeSample
import com.example.model.CyberConceptModule
import com.example.model.CyberCryptoConcept
import com.example.model.CyberDashboardCategory
import com.example.model.CyberDashboardSnapshot
import com.example.model.CyberDashboardStats
import com.example.model.CyberInformationZone
import com.example.model.CyberLevel
import com.example.model.CyberLinuxGuide
import com.example.model.CyberNetworkTopic
import com.example.model.CyberPracticeChallenge
import com.example.model.CyberPracticeDifficulty
import com.example.model.CyberPracticeDomain
import com.example.model.CyberPracticeSubMode
import com.example.model.CyberPythonLab
import com.example.model.CyberQaItem
import com.example.model.CyberQuizQuestion
import com.example.model.CyberSecurityProgress
import com.example.model.CyberSecurityTab
import com.example.model.CyberSecurityToolGuide
import com.example.model.CyberSimScenario
import com.example.model.CyberTimeRange
import com.example.network.CodeExecutionResult
import com.example.network.GeneratedDataTable
import com.example.network.GeneratedPlotImage
import com.example.network.GeneratedPlotlyChart
import com.example.network.Judge0CompilerService
import com.example.network.PythonMlExecutionSupport
import com.example.network.UniversalGraphRenderingEngine
import java.nio.charset.StandardCharsets
import java.security.MessageDigest
import kotlin.math.log2
import kotlin.math.roundToInt
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CyberSecurityUiState(
  val activeTab: CyberSecurityTab = CyberSecurityTab.INFO,
  val selectedLevelFilter: CyberLevel? = null,
  val conceptSearchQuery: String = "",
  val revealedToolSimIds: Set<String> = setOf("cs_tool_01"),
  val cidrPrefix: Int = 24,
  // Interactive Cryptography Workbench
  val cryptoInput: String = "PBrain-Defense-2025",
  val cryptoHashAlgorithm: String = "SHA-256",
  val cryptoHashHex: String = "",
  val cryptoBase64Encoded: String = "",
  val cryptoBase64DecodeInput: String = "",
  val cryptoBase64Decoded: String = "",
  val cryptoCaesarShift: Int = 3,
  val cryptoCaesarOutput: String = "",
  val passwordCheckInput: String = "Winter2025!",
  val passwordEntropyBits: Int = 0,
  val passwordStrengthLabel: String = "Moderate",
  val passwordFeedback: String = "",
  // Python Security Labs Runner
  val selectedPythonLabLevelFilter: CyberLevel? = null,
  val selectedPythonLabId: String = "cs_py_01",
  val pythonLabCode: String = "",
  val pythonLabStdin: String = "",
  val isPythonLabRunning: Boolean = false,
  val pythonLabStatus: String = "",
  val pythonLabOutput: String = "",
  val pythonLabError: String = "",
  val pythonLabPlotError: String = "",
  val pythonLabFriendlyErrorHeadline: String = "",
  val pythonLabCompilerVersion: String = "",
  val pythonLabExecTime: String? = null,
  val pythonLabMemoryKb: Int? = null,
  val pythonLabPlots: List<GeneratedPlotImage> = emptyList(),
  val pythonLabDataTables: List<GeneratedDataTable> = emptyList(),
  val pythonLabPlotlyCharts: List<GeneratedPlotlyChart> = emptyList(),
  // Practice Drills (existing)
  val selectedPracticeOptions: Map<String, Int> = emptyMap(),
  val submittedPracticeIds: Set<String> = emptySet(),
  // Upgraded 15-Category Practice Zone & Multi-Language Samples
  val selectedPracticeSubMode: CyberPracticeSubMode = CyberPracticeSubMode.DOMAINS,
  val selectedPracticeDifficulty: CyberPracticeDifficulty? = null,
  val selectedDomainId: String = "dom_01_network",
  val domainExerciseSelections: Map<String, Int> = emptyMap(),
  val domainExerciseSubmittedIds: Set<String> = emptySet(),
  val infoSearchQuery: String = "",
  val selectedInfoTopicId: String = "info_01_intro",
  val selectedCodeLanguageFilter: CompilerLanguage? = CompilerLanguage.PYTHON,
  val selectedCodeTopicFilter: String = "All",
  val selectedCodeDifficultyFilter: CyberPracticeDifficulty? = null,
  val selectedCodeSampleId: String = "cs_code_py_password",
  val codeSampleSource: String = "",
  val codeSampleStdin: String = "",
  val isShowingStarterSkeleton: Boolean = false,
  val isCodeSampleRunning: Boolean = false,
  val codeSampleStatus: String = "",
  val codeSampleOutput: String = "",
  val codeSampleError: String = "",
  val codeSampleCompilerError: String = "",
  val codeSampleRuntimeError: String = "",
  val codeSamplePlotError: String = "",
  val codeSampleFriendlyErrorHeadline: String = "",
  val codeSamplePlots: List<GeneratedPlotImage> = emptyList(),
  val codeSampleDataTables: List<GeneratedDataTable> = emptyList(),
  val codeSamplePlotlyCharts: List<GeneratedPlotlyChart> = emptyList(),
  val completedCodeSampleIds: Set<String> = emptySet(),
  // Analytics Dashboard & Interactive Simulation Zone
  val selectedTimeRange: CyberTimeRange = CyberTimeRange.H24,
  val selectedDashboardCategory: CyberDashboardCategory = CyberDashboardCategory.ALL,
  val selectedSimScenario: CyberSimScenario = CyberSimScenario.TRAFFIC_SPIKE,
  val isSimulationActive: Boolean = false,
  val simulationTick: Int = 0,
  val dashboardSnapshot: CyberDashboardSnapshot = CyberSecurityDashboardData.buildBaselineSnapshot(),
  val dashboardStats: CyberDashboardStats = dashboardSnapshot.computeStats(),
  // Quiz Zone
  val selectedQuizLevel: CyberLevel? = null,
  val selectedQuizTopicTag: String? = null,
  val currentQuizIndex: Int = 0,
  val quizSelections: Map<String, Int> = emptyMap(),
  val quizSubmittedIds: Set<String> = emptySet(),
  // Notes Zone
  val notesSearchQuery: String = "",
  val showNoteEditorDialog: Boolean = false,
  val editingNoteId: String? = null,
  val noteTitleDraft: String = "",
  val noteTagDraft: String = "Concepts",
  val noteContentDraft: String = "",
  // Viva & Interview
  val qaSearchQuery: String = "",
  val selectedQaCategory: String = "All",
  val expandedVivaIds: Set<String> = setOf("cs_viva_01"),
  val expandedInterviewIds: Set<String> = setOf("cs_int_01"),
  // Persisted progress
  val progress: CyberSecurityProgress = CyberSecurityProgress()
)

class CyberSecurityViewModel(
  application: Application,
  private val pythonExecutor: suspend (code: String, stdin: String) -> CodeExecutionResult,
  private val multiLangExecutor: suspend (language: CompilerLanguage, code: String, stdin: String) -> CodeExecutionResult = { lang, code, stdin ->
    if (lang == CompilerLanguage.PYTHON) pythonExecutor(code, stdin)
    else Judge0CompilerService.executeProgram(language = lang, code = code, stdin = stdin)
  }
) : AndroidViewModel(application) {

  constructor(
    application: Application,
    pythonExecutor: suspend (code: String, stdin: String) -> CodeExecutionResult
  ) : this(
    application = application,
    pythonExecutor = pythonExecutor,
    multiLangExecutor = { lang, code, stdin ->
      if (lang == CompilerLanguage.PYTHON) pythonExecutor(code, stdin)
      else Judge0CompilerService.executeProgram(language = lang, code = code, stdin = stdin)
    }
  )

  constructor(application: Application) : this(
    application = application,
    pythonExecutor = { code, stdin ->
      Judge0CompilerService.executeProgram(
        language = CompilerLanguage.PYTHON,
        code = code,
        stdin = stdin
      )
    },
    multiLangExecutor = { lang, code, stdin ->
      Judge0CompilerService.executeProgram(
        language = lang,
        code = code,
        stdin = stdin
      )
    }
  )

  private val dataStore = CyberSecurityProgressDataStore(application.applicationContext)

  val informationZone: CyberInformationZone = CyberSecurityCoreData.informationZone
  val concepts: List<CyberConceptModule> = CyberSecurityCoreData.concepts
  val tools: List<CyberSecurityToolGuide> = CyberSecurityCoreData.tools
  val linuxGuides: List<CyberLinuxGuide> = CyberSecuritySystemsAndCryptoData.linuxSecurityGuides
  val networkTopics: List<CyberNetworkTopic> = CyberSecuritySystemsAndCryptoData.networkingTopics
  val cryptoConcepts: List<CyberCryptoConcept> = CyberSecuritySystemsAndCryptoData.cryptoConcepts
  val pythonLabs: List<CyberPythonLab> = CyberSecurityLabsAndPracticeData.pythonLabs
  val practiceChallenges: List<CyberPracticeChallenge> = CyberSecurityLabsAndPracticeData.practiceChallenges
  val practiceDomains: List<CyberPracticeDomain> = CyberSecurityPracticeDomainsData.domains
  val codeSamples: List<CyberCodeSample> = CyberSecurityCodeSamplesPart2.allSamples
  val quizQuestions: List<CyberQuizQuestion> = CyberSecurityAssessmentsData.quizQuestions
  val quizTopics: List<String> = quizQuestions.map { it.topicTag }.distinct()
  val vivaQuestions: List<CyberQaItem> = CyberSecurityAssessmentsData.vivaQuestions
  val interviewQuestions: List<CyberQaItem> = CyberSecurityAssessmentsData.interviewQuestions

  private val _uiState = MutableStateFlow(CyberSecurityUiState())
  val uiState: StateFlow<CyberSecurityUiState> = _uiState.asStateFlow()
  private var simulationJob: Job? = null

  init {
    val firstLab = pythonLabs.firstOrNull()
    val firstSample = codeSamples.firstOrNull()
    _uiState.update { state ->
      val updated = computeWorkbenchValues(
        state.copy(
          pythonLabCode = firstLab?.sourceCode.orEmpty(),
          pythonLabStdin = firstLab?.sampleStdin.orEmpty(),
          selectedCodeSampleId = firstSample?.id ?: state.selectedCodeSampleId,
          codeSampleSource = firstSample?.sourceCode.orEmpty(),
          codeSampleStdin = firstSample?.sampleInput.orEmpty()
        )
      )
      evaluatePasswordState(updated)
    }

    viewModelScope.launch {
      dataStore.progressFlow.collect { saved ->
        _uiState.update { current ->
          current.copy(
            progress = saved,
            quizSelections = if (current.quizSelections.isEmpty()) saved.quizSelections else current.quizSelections,
            quizSubmittedIds = if (current.quizSubmittedIds.isEmpty()) saved.quizSubmittedIds else current.quizSubmittedIds
          )
        }
      }
    }
  }

  val codeSampleTopics: List<String> = listOf("All") + codeSamples.map { it.domainCategory }.distinct()

  fun updateInfoSearch(query: String) {
    _uiState.update { it.copy(infoSearchQuery = query) }
  }

  fun selectInfoTopic(topicId: String) {
    _uiState.update { it.copy(selectedInfoTopicId = topicId) }
  }

  fun selectTab(tab: CyberSecurityTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  fun selectLevelFilter(level: CyberLevel?) {
    _uiState.update { it.copy(selectedLevelFilter = level) }
  }

  fun updateConceptSearch(query: String) {
    _uiState.update { it.copy(conceptSearchQuery = query) }
  }

  fun toggleConceptCompleted(id: String) {
    viewModelScope.launch { dataStore.toggleConceptCompleted(id) }
  }

  fun toggleBookmark(id: String) {
    viewModelScope.launch { dataStore.toggleBookmark(id) }
  }

  fun toggleToolSimulation(toolId: String) {
    _uiState.update { state ->
      val next = state.revealedToolSimIds.toMutableSet()
      if (!next.add(toolId)) next.remove(toolId)
      state.copy(revealedToolSimIds = next)
    }
  }

  fun toggleToolCompleted(id: String) {
    viewModelScope.launch { dataStore.toggleToolCompleted(id) }
  }

  fun toggleLinuxCompleted(id: String) {
    viewModelScope.launch { dataStore.toggleLinuxCompleted(id) }
  }

  fun toggleNetworkCompleted(id: String) {
    viewModelScope.launch { dataStore.toggleNetworkCompleted(id) }
  }

  fun updateCidrPrefix(prefix: Int) {
    _uiState.update { it.copy(cidrPrefix = prefix.coerceIn(8, 32)) }
  }

  fun toggleCryptoCompleted(id: String) {
    viewModelScope.launch { dataStore.toggleCryptoCompleted(id) }
  }

  fun updateCryptoInput(text: String) {
    _uiState.update { computeWorkbenchValues(it.copy(cryptoInput = text)) }
  }

  fun selectHashAlgorithm(algorithm: String) {
    _uiState.update { computeWorkbenchValues(it.copy(cryptoHashAlgorithm = algorithm)) }
  }

  fun updateCaesarShift(shift: Int) {
    _uiState.update { computeWorkbenchValues(it.copy(cryptoCaesarShift = shift.coerceIn(1, 25))) }
  }

  fun updateBase64DecodeInput(encoded: String) {
    val decoded = runCatching {
      String(Base64.decode(encoded.trim(), Base64.DEFAULT), StandardCharsets.UTF_8)
    }.getOrElse { "Invalid Base64 input" }
    _uiState.update {
      it.copy(cryptoBase64DecodeInput = encoded, cryptoBase64Decoded = decoded)
    }
  }

  fun updatePasswordCheckInput(password: String) {
    _uiState.update { evaluatePasswordState(it.copy(passwordCheckInput = password)) }
  }

  fun selectPythonLabLevelFilter(level: CyberLevel?) {
    val matching = if (level == null) pythonLabs else pythonLabs.filter { it.level == level }
    val current = _uiState.value.selectedPythonLabId
    if (matching.any { it.id == current }) {
      _uiState.update { it.copy(selectedPythonLabLevelFilter = level) }
    } else {
      val firstMatch = matching.firstOrNull()
      _uiState.update {
        it.copy(
          selectedPythonLabLevelFilter = level,
          selectedPythonLabId = firstMatch?.id ?: it.selectedPythonLabId,
          pythonLabCode = firstMatch?.sourceCode ?: it.pythonLabCode,
          pythonLabStdin = firstMatch?.sampleStdin ?: it.pythonLabStdin,
          pythonLabStatus = "",
          pythonLabOutput = "",
          pythonLabError = "",
          pythonLabPlotError = "",
          pythonLabFriendlyErrorHeadline = "",
          pythonLabCompilerVersion = "",
          pythonLabExecTime = null,
          pythonLabMemoryKb = null,
          pythonLabPlots = emptyList(),
          pythonLabDataTables = emptyList(),
          pythonLabPlotlyCharts = emptyList()
        )
      }
    }
  }

  fun selectPythonLab(labId: String) {
    val lab = pythonLabs.firstOrNull { it.id == labId } ?: return
    _uiState.update {
      it.copy(
        selectedPythonLabId = lab.id,
        pythonLabCode = lab.sourceCode,
        pythonLabStdin = lab.sampleStdin,
        pythonLabStatus = "",
        pythonLabOutput = "",
        pythonLabError = "",
        pythonLabPlotError = "",
        pythonLabFriendlyErrorHeadline = "",
        pythonLabCompilerVersion = "",
        pythonLabExecTime = null,
        pythonLabMemoryKb = null,
        pythonLabPlots = emptyList(),
        pythonLabDataTables = emptyList(),
        pythonLabPlotlyCharts = emptyList()
      )
    }
  }

  fun updatePythonLabCode(code: String) {
    _uiState.update { it.copy(pythonLabCode = code) }
  }

  fun updatePythonLabStdin(stdin: String) {
    _uiState.update { it.copy(pythonLabStdin = stdin) }
  }

  fun loadSamplePythonLabStdin() {
    val lab = pythonLabs.firstOrNull { it.id == _uiState.value.selectedPythonLabId } ?: return
    _uiState.update { it.copy(pythonLabStdin = lab.sampleStdin) }
  }

  fun resetSelectedPythonLabCode() {
    val lab = pythonLabs.firstOrNull { it.id == _uiState.value.selectedPythonLabId } ?: return
    _uiState.update {
      it.copy(
        pythonLabCode = lab.sourceCode,
        pythonLabStdin = lab.sampleStdin,
        pythonLabStatus = "",
        pythonLabOutput = "",
        pythonLabError = "",
        pythonLabPlotError = "",
        pythonLabFriendlyErrorHeadline = "",
        pythonLabCompilerVersion = "",
        pythonLabExecTime = null,
        pythonLabMemoryKb = null,
        pythonLabPlots = emptyList(),
        pythonLabDataTables = emptyList(),
        pythonLabPlotlyCharts = emptyList()
      )
    }
  }

  fun runActivePythonLab() {
    val state = _uiState.value
    if (state.isPythonLabRunning) return
    val code = state.pythonLabCode
    val stdin = state.pythonLabStdin
    val labId = state.selectedPythonLabId
    val activeLab = pythonLabs.firstOrNull { it.id == labId }

    if (code.isBlank()) {
      _uiState.update {
        it.copy(
          pythonLabStatus = "Validation Error",
          pythonLabError = "Please enter Python code before executing.",
          pythonLabPlotError = "",
          pythonLabFriendlyErrorHeadline = "Empty Python Script",
          pythonLabOutput = "",
          pythonLabPlots = emptyList(),
          pythonLabDataTables = emptyList(),
          pythonLabPlotlyCharts = emptyList()
        )
      }
      return
    }

    _uiState.update {
      it.copy(
        isPythonLabRunning = true,
        pythonLabStatus = "Running...",
        pythonLabOutput = "",
        pythonLabError = "",
        pythonLabPlotError = "",
        pythonLabFriendlyErrorHeadline = "",
        pythonLabCompilerVersion = "",
        pythonLabExecTime = null,
        pythonLabMemoryKb = null,
        pythonLabPlots = emptyList(),
        pythonLabDataTables = emptyList(),
        pythonLabPlotlyCharts = emptyList()
      )
    }

    viewModelScope.launch {
      try {
        val result = pythonExecutor(code, stdin)
        val combinedErr = listOf(result.compilerError, result.runtimeError)
          .filter { it.isNotBlank() }
          .joinToString("\n")
        val usesPlotting = PythonMlExecutionSupport.usesMatplotlibPlotting(code)
        val plotErr = when {
          result.statusDescription.equals("Graph Render Error", ignoreCase = true) ->
            combinedErr.ifBlank { "Matplotlib failed to render a PNG figure from the script." }
          result.success && (usesPlotting || activeLab?.expectsGraph == true) &&
            result.generatedPlots.isEmpty() && result.plotlyCharts.isEmpty() && usesPlotting ->
            "No graph figure was captured. Verify your script draws to an axis and calls plt.show()."
          else -> ""
        }
        val baseStatus = result.statusDescription.ifBlank {
          if (result.success) "Accepted" else "Error"
        }
        val formattedStatus = if (result.success && combinedErr.isBlank()) {
          buildString {
            append(baseStatus)
            result.executionTimeSeconds?.takeIf { it.isNotBlank() }?.let { append(" • ${it}s") }
            if (result.generatedPlots.isNotEmpty()) append(" • ${result.generatedPlots.size} plot(s)")
            if (result.dataTables.isNotEmpty()) append(" • ${result.dataTables.size} table(s)")
          }
        } else {
          baseStatus
        }

        _uiState.update {
          it.copy(
            isPythonLabRunning = false,
            pythonLabStatus = formattedStatus,
            pythonLabOutput = result.output,
            pythonLabError = combinedErr,
            pythonLabPlotError = plotErr,
            pythonLabFriendlyErrorHeadline = result.friendlyErrorHeadline,
            pythonLabCompilerVersion = result.compilerVersion,
            pythonLabExecTime = result.executionTimeSeconds,
            pythonLabMemoryKb = result.memoryKb,
            pythonLabPlots = result.generatedPlots,
            pythonLabDataTables = result.dataTables,
            pythonLabPlotlyCharts = result.plotlyCharts
          )
        }
        if (result.success) {
          dataStore.markPythonLabCompleted(labId)
        }
      } catch (e: CancellationException) {
        _uiState.update { it.copy(isPythonLabRunning = false) }
        throw e
      } catch (t: Throwable) {
        _uiState.update {
          it.copy(
            isPythonLabRunning = false,
            pythonLabStatus = "Execution Error",
            pythonLabError = t.localizedMessage ?: "Failed to execute security lab.",
            pythonLabPlotError = "Graph could not be generated because execution failed.",
            pythonLabFriendlyErrorHeadline = "Execution Service Error"
          )
        }
      }
    }
  }

  fun togglePythonLabCompleted(id: String) {
    viewModelScope.launch { dataStore.togglePythonLabCompleted(id) }
  }

  fun selectPracticeOption(challengeId: String, optionIndex: Int) {
    _uiState.update { state ->
      if (state.submittedPracticeIds.contains(challengeId)) return@update state
      state.copy(selectedPracticeOptions = state.selectedPracticeOptions + (challengeId to optionIndex))
    }
  }

  fun submitPracticeAnswer(challengeId: String) {
    val state = _uiState.value
    val selected = state.selectedPracticeOptions[challengeId] ?: return
    val challenge = practiceChallenges.firstOrNull { it.id == challengeId } ?: return
    _uiState.update {
      it.copy(submittedPracticeIds = it.submittedPracticeIds + challengeId)
    }
    if (selected == challenge.correctIndex) {
      viewModelScope.launch { dataStore.markPracticeSolved(challengeId) }
    }
  }

  fun retryPracticeChallenge(challengeId: String) {
    _uiState.update {
      it.copy(
        selectedPracticeOptions = it.selectedPracticeOptions - challengeId,
        submittedPracticeIds = it.submittedPracticeIds - challengeId
      )
    }
  }

  fun selectQuizLevel(level: CyberLevel?) {
    _uiState.update { it.copy(selectedQuizLevel = level, currentQuizIndex = 0) }
  }

  fun selectQuizTopicTag(topicTag: String?) {
    _uiState.update { it.copy(selectedQuizTopicTag = topicTag, currentQuizIndex = 0) }
  }

  fun setQuizQuestionIndex(index: Int) {
    val filteredSize = filteredQuizQuestions().size.coerceAtLeast(1)
    _uiState.update { it.copy(currentQuizIndex = index.coerceIn(0, filteredSize - 1)) }
  }

  // ---- Analytics Dashboard & Interactive Simulation Zone ----
  fun selectDashboardTimeRange(range: CyberTimeRange) {
    simulationJob?.cancel()
    val snap = CyberSecurityDashboardData.buildBaselineSnapshot(range, _uiState.value.selectedDashboardCategory)
    _uiState.update {
      it.copy(
        selectedTimeRange = range,
        isSimulationActive = false,
        simulationTick = 0,
        dashboardSnapshot = snap,
        dashboardStats = snap.computeStats()
      )
    }
  }

  fun selectDashboardCategoryFilter(category: CyberDashboardCategory) {
    _uiState.update { s ->
      val updatedSnap = s.dashboardSnapshot.copy(categoryFilter = category)
      s.copy(
        selectedDashboardCategory = category,
        dashboardSnapshot = updatedSnap,
        dashboardStats = updatedSnap.computeStats()
      )
    }
  }

  fun selectSimulationScenario(scenario: CyberSimScenario) {
    _uiState.update { it.copy(selectedSimScenario = scenario) }
  }

  fun startSimulation() {
    if (_uiState.value.isSimulationActive) return
    stepSimulationOnce()
    simulationJob?.cancel()
    _uiState.update { it.copy(isSimulationActive = true) }
    simulationJob = viewModelScope.launch {
      repeat(5) {
        delay(1400L)
        if (!_uiState.value.isSimulationActive) return@launch
        stepSimulationOnce()
      }
      _uiState.update { it.copy(isSimulationActive = false) }
    }
  }

  fun stopSimulation() {
    simulationJob?.cancel()
    _uiState.update { it.copy(isSimulationActive = false) }
  }

  fun stepSimulationOnce() {
    _uiState.update { s ->
      val nextTick = s.simulationTick + 1
      val nextSnap = CyberSecurityDashboardData.applySimulationStep(s.dashboardSnapshot, s.selectedSimScenario, nextTick)
      s.copy(
        simulationTick = nextTick,
        dashboardSnapshot = nextSnap,
        dashboardStats = nextSnap.computeStats()
      )
    }
  }

  fun resetDashboardSimulation() {
    simulationJob?.cancel()
    val s = _uiState.value
    val baseline = CyberSecurityDashboardData.buildBaselineSnapshot(s.selectedTimeRange, s.selectedDashboardCategory)
    _uiState.update {
      it.copy(
        isSimulationActive = false,
        simulationTick = 0,
        dashboardSnapshot = baseline,
        dashboardStats = baseline.computeStats()
      )
    }
  }

  fun clearDashboardSimulation() {
    simulationJob?.cancel()
    val s = _uiState.value
    val cleared = CyberSecurityDashboardData.clearSnapshot(s.selectedTimeRange, s.selectedDashboardCategory)
    _uiState.update {
      it.copy(
        isSimulationActive = false,
        simulationTick = 0,
        dashboardSnapshot = cleared,
        dashboardStats = cleared.computeStats()
      )
    }
  }

  // ---- Upgraded 15-Category Practice Zone & Multi-Language Samples ----
  fun selectPracticeSubMode(mode: CyberPracticeSubMode) {
    _uiState.update { it.copy(selectedPracticeSubMode = mode) }
  }

  fun selectPracticeDifficultyFilter(difficulty: CyberPracticeDifficulty?) {
    val matching = if (difficulty == null) practiceDomains else practiceDomains.filter { it.difficulty == difficulty }
    _uiState.update { s ->
      val keep = matching.any { it.id == s.selectedDomainId }
      s.copy(
        selectedPracticeDifficulty = difficulty,
        selectedDomainId = if (keep) s.selectedDomainId else matching.firstOrNull()?.id ?: s.selectedDomainId
      )
    }
  }

  fun selectPracticeDomain(domainId: String) {
    _uiState.update { it.copy(selectedDomainId = domainId) }
  }

  fun selectDomainExerciseOption(domainId: String, optionIdx: Int) {
    _uiState.update { s ->
      if (s.domainExerciseSubmittedIds.contains(domainId)) return@update s
      s.copy(domainExerciseSelections = s.domainExerciseSelections + (domainId to optionIdx))
    }
  }

  fun submitDomainExercise(domainId: String) {
    if (_uiState.value.domainExerciseSelections[domainId] == null) return
    _uiState.update { it.copy(domainExerciseSubmittedIds = it.domainExerciseSubmittedIds + domainId) }
  }

  fun openDomainCodeSample(sampleId: String) {
    selectCodeSample(sampleId)
    _uiState.update {
      it.copy(
        activeTab = CyberSecurityTab.PRACTICE,
        selectedPracticeSubMode = CyberPracticeSubMode.CODE_LABS
      )
    }
  }

  fun filteredCodeSamples(
    language: CompilerLanguage? = _uiState.value.selectedCodeLanguageFilter,
    topic: String = _uiState.value.selectedCodeTopicFilter,
    difficulty: CyberPracticeDifficulty? = _uiState.value.selectedCodeDifficultyFilter
  ): List<CyberCodeSample> {
    return codeSamples.filter { s ->
      (language == null || s.language == language) &&
        (topic == "All" || s.domainCategory == topic) &&
        (difficulty == null || s.difficulty == difficulty)
    }
  }

  fun selectCodeSampleLanguageFilter(language: CompilerLanguage?) {
    val matching = filteredCodeSamples(language = language)
    val current = _uiState.value.selectedCodeSampleId
    if (matching.any { it.id == current }) {
      _uiState.update { it.copy(selectedCodeLanguageFilter = language) }
    } else {
      val next = matching.firstOrNull() ?: codeSamples.firstOrNull { language == null || it.language == language }
      _uiState.update {
        it.copy(
          selectedCodeLanguageFilter = language,
          selectedCodeTopicFilter = if (matching.isEmpty()) "All" else it.selectedCodeTopicFilter,
          selectedCodeDifficultyFilter = if (matching.isEmpty()) null else it.selectedCodeDifficultyFilter,
          selectedCodeSampleId = next?.id ?: it.selectedCodeSampleId,
          codeSampleSource = next?.sourceCode ?: it.codeSampleSource,
          codeSampleStdin = next?.sampleInput ?: it.codeSampleStdin,
          isShowingStarterSkeleton = false,
          codeSampleStatus = "",
          codeSampleOutput = "",
          codeSampleError = "",
          codeSampleCompilerError = "",
          codeSampleRuntimeError = "",
          codeSamplePlotError = "",
          codeSampleFriendlyErrorHeadline = "",
          codeSamplePlots = emptyList(),
          codeSampleDataTables = emptyList(),
          codeSamplePlotlyCharts = emptyList()
        )
      }
    }
  }

  fun selectCodeSampleTopicFilter(topic: String) {
    val matching = filteredCodeSamples(topic = topic)
    val current = _uiState.value.selectedCodeSampleId
    if (matching.any { it.id == current }) {
      _uiState.update { it.copy(selectedCodeTopicFilter = topic) }
    } else {
      val next = matching.firstOrNull()
      _uiState.update {
        it.copy(
          selectedCodeTopicFilter = topic,
          selectedCodeSampleId = next?.id ?: it.selectedCodeSampleId,
          codeSampleSource = next?.sourceCode ?: it.codeSampleSource,
          codeSampleStdin = next?.sampleInput ?: it.codeSampleStdin,
          isShowingStarterSkeleton = false,
          codeSampleStatus = "",
          codeSampleOutput = "",
          codeSampleError = "",
          codeSampleCompilerError = "",
          codeSampleRuntimeError = "",
          codeSamplePlotError = "",
          codeSampleFriendlyErrorHeadline = "",
          codeSamplePlots = emptyList(),
          codeSampleDataTables = emptyList(),
          codeSamplePlotlyCharts = emptyList()
        )
      }
    }
  }

  fun selectCodeSampleDifficultyFilter(difficulty: CyberPracticeDifficulty?) {
    val matching = filteredCodeSamples(difficulty = difficulty)
    val current = _uiState.value.selectedCodeSampleId
    if (matching.any { it.id == current }) {
      _uiState.update { it.copy(selectedCodeDifficultyFilter = difficulty) }
    } else {
      val next = matching.firstOrNull()
      _uiState.update {
        it.copy(
          selectedCodeDifficultyFilter = difficulty,
          selectedCodeSampleId = next?.id ?: it.selectedCodeSampleId,
          codeSampleSource = next?.sourceCode ?: it.codeSampleSource,
          codeSampleStdin = next?.sampleInput ?: it.codeSampleStdin,
          isShowingStarterSkeleton = false,
          codeSampleStatus = "",
          codeSampleOutput = "",
          codeSampleError = "",
          codeSampleCompilerError = "",
          codeSampleRuntimeError = "",
          codeSamplePlotError = "",
          codeSampleFriendlyErrorHeadline = "",
          codeSamplePlots = emptyList(),
          codeSampleDataTables = emptyList(),
          codeSamplePlotlyCharts = emptyList()
        )
      }
    }
  }

  fun selectCodeSample(sampleId: String) {
    val sample = codeSamples.firstOrNull { it.id == sampleId } ?: return
    _uiState.update {
      it.copy(
        selectedCodeSampleId = sample.id,
        codeSampleSource = sample.sourceCode,
        codeSampleStdin = sample.sampleInput,
        isShowingStarterSkeleton = false,
        codeSampleStatus = "",
        codeSampleOutput = "",
        codeSampleError = "",
        codeSampleCompilerError = "",
        codeSampleRuntimeError = "",
        codeSamplePlotError = "",
        codeSampleFriendlyErrorHeadline = "",
        codeSamplePlots = emptyList(),
        codeSampleDataTables = emptyList(),
        codeSamplePlotlyCharts = emptyList()
      )
    }
  }

  fun updateCodeSampleSource(source: String) {
    _uiState.update { it.copy(codeSampleSource = source) }
  }

  fun updateCodeSampleStdin(stdin: String) {
    _uiState.update { it.copy(codeSampleStdin = stdin) }
  }

  fun loadStarterSkeleton() {
    val sample = codeSamples.firstOrNull { it.id == _uiState.value.selectedCodeSampleId } ?: return
    val skeleton = sample.starterSkeleton.ifBlank { sample.sourceCode }
    _uiState.update {
      it.copy(
        codeSampleSource = skeleton,
        isShowingStarterSkeleton = true,
        codeSampleStatus = "",
        codeSampleOutput = "",
        codeSampleError = "",
        codeSampleCompilerError = "",
        codeSampleRuntimeError = "",
        codeSamplePlotError = "",
        codeSampleFriendlyErrorHeadline = "",
        codeSamplePlots = emptyList(),
        codeSampleDataTables = emptyList(),
        codeSamplePlotlyCharts = emptyList()
      )
    }
  }

  fun loadSampleProgram() {
    val sample = codeSamples.firstOrNull { it.id == _uiState.value.selectedCodeSampleId } ?: return
    _uiState.update {
      it.copy(
        codeSampleSource = sample.sourceCode,
        codeSampleStdin = sample.sampleInput,
        isShowingStarterSkeleton = false,
        codeSampleStatus = "",
        codeSampleOutput = "",
        codeSampleError = "",
        codeSampleCompilerError = "",
        codeSampleRuntimeError = "",
        codeSamplePlotError = "",
        codeSampleFriendlyErrorHeadline = "",
        codeSamplePlots = emptyList(),
        codeSampleDataTables = emptyList(),
        codeSamplePlotlyCharts = emptyList()
      )
    }
  }

  fun resetCodeSample() {
    val sample = codeSamples.firstOrNull { it.id == _uiState.value.selectedCodeSampleId } ?: return
    _uiState.update {
      it.copy(
        codeSampleSource = if (it.isShowingStarterSkeleton && sample.starterSkeleton.isNotBlank()) sample.starterSkeleton else sample.sourceCode,
        codeSampleStdin = sample.sampleInput,
        codeSampleStatus = "",
        codeSampleOutput = "",
        codeSampleError = "",
        codeSampleCompilerError = "",
        codeSampleRuntimeError = "",
        codeSamplePlotError = "",
        codeSampleFriendlyErrorHeadline = "",
        codeSamplePlots = emptyList(),
        codeSampleDataTables = emptyList(),
        codeSamplePlotlyCharts = emptyList()
      )
    }
  }

  fun clearCodeSampleOutput() {
    _uiState.update {
      it.copy(
        codeSampleStatus = "",
        codeSampleOutput = "",
        codeSampleError = "",
        codeSampleCompilerError = "",
        codeSampleRuntimeError = "",
        codeSamplePlotError = "",
        codeSampleFriendlyErrorHeadline = "",
        codeSamplePlots = emptyList(),
        codeSampleDataTables = emptyList(),
        codeSamplePlotlyCharts = emptyList()
      )
    }
  }

  fun runActiveCodeSample() {
    val s = _uiState.value
    if (s.isCodeSampleRunning) return
    val sample = codeSamples.firstOrNull { it.id == s.selectedCodeSampleId } ?: return
    val code = s.codeSampleSource
    if (code.isBlank()) {
      _uiState.update {
        it.copy(
          codeSampleStatus = "Validation Error",
          codeSampleError = "Source code cannot be empty.",
          codeSampleCompilerError = "Source code cannot be empty.",
          codeSampleRuntimeError = "",
          codeSamplePlotError = "",
          codeSampleFriendlyErrorHeadline = "Empty Source Code",
          codeSamplePlots = emptyList(),
          codeSampleDataTables = emptyList(),
          codeSamplePlotlyCharts = emptyList()
        )
      }
      return
    }
    _uiState.update {
      it.copy(
        isCodeSampleRunning = true,
        codeSampleStatus = "Running ${sample.language.defaultCompilerVersion}...",
        codeSampleOutput = "",
        codeSampleError = "",
        codeSampleCompilerError = "",
        codeSampleRuntimeError = "",
        codeSamplePlotError = "",
        codeSampleFriendlyErrorHeadline = "",
        codeSamplePlots = emptyList(),
        codeSampleDataTables = emptyList(),
        codeSamplePlotlyCharts = emptyList()
      )
    }
    viewModelScope.launch(Dispatchers.IO) {
      try {
        val result = multiLangExecutor(sample.language, code, s.codeSampleStdin)
        val err = listOf(result.compilerError, result.runtimeError).filter { it.isNotBlank() }.joinToString("\n")
        val expectsGraph = UniversalGraphRenderingEngine.expectingGraphOutput(sample.language, code)
        val plotErr = when {
          result.statusDescription.equals("Graph Render Error", ignoreCase = true) ->
            err.ifBlank { "Graph rendering failed to generate a valid PNG figure." }
          result.success && expectsGraph && result.generatedPlots.isEmpty() && result.plotlyCharts.isEmpty() ->
            "No graph figure was captured. Verify your script draws to a plotting device and shows or closes the figure cleanly."
          else -> ""
        }
        val baseStatus = result.statusDescription.ifBlank { if (result.success) "Accepted" else "Error" }
        val statusText = buildString {
          append(baseStatus)
          result.executionTimeSeconds?.takeIf { it.isNotBlank() }?.let { append(" • ${it}s") }
          if (result.generatedPlots.isNotEmpty()) append(" • ${result.generatedPlots.size} plot(s)")
          if (result.dataTables.isNotEmpty()) append(" • ${result.dataTables.size} table(s)")
        }
        _uiState.update { prev ->
          prev.copy(
            isCodeSampleRunning = false,
            codeSampleStatus = statusText,
            codeSampleOutput = result.output,
            codeSampleError = err,
            codeSampleCompilerError = result.compilerError,
            codeSampleRuntimeError = result.runtimeError,
            codeSamplePlotError = plotErr,
            codeSampleFriendlyErrorHeadline = result.friendlyErrorHeadline,
            codeSamplePlots = result.generatedPlots,
            codeSampleDataTables = result.dataTables,
            codeSamplePlotlyCharts = result.plotlyCharts,
            completedCodeSampleIds = if (result.success && err.isBlank()) {
              prev.completedCodeSampleIds + sample.id
            } else {
              prev.completedCodeSampleIds
            }
          )
        }
      } catch (e: CancellationException) {
        _uiState.update { it.copy(isCodeSampleRunning = false) }
        throw e
      } catch (t: Throwable) {
        val msg = t.localizedMessage ?: "Failed to execute security sample."
        val expectsGraph = UniversalGraphRenderingEngine.expectingGraphOutput(sample.language, code)
        _uiState.update {
          it.copy(
            isCodeSampleRunning = false,
            codeSampleStatus = "Execution Error",
            codeSampleError = msg,
            codeSampleRuntimeError = msg,
            codeSamplePlotError = if (expectsGraph) "Graph could not be generated because execution failed." else "",
            codeSampleFriendlyErrorHeadline = "Execution Service Error"
          )
        }
      }
    }
  }

  fun selectQuizOption(questionId: String, optionIndex: Int) {
    _uiState.update { state ->
      if (state.quizSubmittedIds.contains(questionId)) return@update state
      state.copy(quizSelections = state.quizSelections + (questionId to optionIndex))
    }
  }

  fun submitQuizAnswer(questionId: String) {
    val state = _uiState.value
    val selected = state.quizSelections[questionId] ?: return
    val nextSubmitted = state.quizSubmittedIds + questionId
    val totalAnswered = nextSubmitted.size.coerceAtLeast(1)
    val correctCount = quizQuestions.count { q ->
      nextSubmitted.contains(q.id) && state.quizSelections[q.id] == q.correctIndex
    }
    val pct = ((correctCount.toFloat() / totalAnswered.toFloat()) * 100f)
      .roundToInt()
      .coerceIn(0, 100)

    _uiState.update { it.copy(quizSubmittedIds = nextSubmitted) }

    viewModelScope.launch {
      dataStore.recordQuizAnswer(questionId, selected, pct)
      MasteryProgressTracker.recordQuizScore(
        quizId = "cyber_security_quiz",
        title = "Cyber Security Quiz",
        scorePercent = pct
      )
    }
  }

  fun retakeQuiz() {
    _uiState.update {
      it.copy(
        currentQuizIndex = 0,
        quizSelections = emptyMap(),
        quizSubmittedIds = emptySet()
      )
    }
    viewModelScope.launch { dataStore.clearCurrentQuizAnswersKeepBest() }
  }

  fun updateNotesSearch(query: String) {
    _uiState.update { it.copy(notesSearchQuery = query) }
  }

  fun openNewNoteDialog() {
    _uiState.update {
      it.copy(
        showNoteEditorDialog = true,
        editingNoteId = null,
        noteTitleDraft = "",
        noteTagDraft = "Concepts",
        noteContentDraft = ""
      )
    }
  }

  fun openEditNoteDialog(noteId: String) {
    val note = _uiState.value.progress.notes.firstOrNull { it.id == noteId } ?: return
    _uiState.update {
      it.copy(
        showNoteEditorDialog = true,
        editingNoteId = note.id,
        noteTitleDraft = note.title,
        noteTagDraft = note.tag,
        noteContentDraft = note.content
      )
    }
  }

  fun dismissNoteDialog() {
    _uiState.update { it.copy(showNoteEditorDialog = false, editingNoteId = null) }
  }

  fun updateNoteDraft(title: String? = null, tag: String? = null, content: String? = null) {
    _uiState.update {
      it.copy(
        noteTitleDraft = title ?: it.noteTitleDraft,
        noteTagDraft = tag ?: it.noteTagDraft,
        noteContentDraft = content ?: it.noteContentDraft
      )
    }
  }

  fun saveNoteDraft() {
    val s = _uiState.value
    if (s.noteTitleDraft.isBlank() && s.noteContentDraft.isBlank()) return
    viewModelScope.launch {
      dataStore.upsertNote(
        existingId = s.editingNoteId,
        title = s.noteTitleDraft,
        tag = s.noteTagDraft,
        content = s.noteContentDraft
      )
    }
    _uiState.update {
      it.copy(
        showNoteEditorDialog = false,
        editingNoteId = null,
        noteTitleDraft = "",
        noteContentDraft = ""
      )
    }
  }

  fun togglePinNote(noteId: String) {
    viewModelScope.launch { dataStore.togglePinNote(noteId) }
  }

  fun deleteNote(noteId: String) {
    viewModelScope.launch { dataStore.deleteNote(noteId) }
  }

  fun updateQaSearch(query: String) {
    _uiState.update { it.copy(qaSearchQuery = query) }
  }

  fun selectQaCategory(category: String) {
    _uiState.update { it.copy(selectedQaCategory = category) }
  }

  fun toggleVivaExpanded(id: String) {
    _uiState.update { state ->
      val next = state.expandedVivaIds.toMutableSet()
      if (!next.add(id)) next.remove(id)
      state.copy(expandedVivaIds = next)
    }
  }

  fun toggleVivaReviewed(id: String) {
    viewModelScope.launch { dataStore.toggleVivaReviewed(id) }
  }

  fun toggleInterviewExpanded(id: String) {
    _uiState.update { state ->
      val next = state.expandedInterviewIds.toMutableSet()
      if (!next.add(id)) next.remove(id)
      state.copy(expandedInterviewIds = next)
    }
  }

  fun toggleInterviewReviewed(id: String) {
    viewModelScope.launch { dataStore.toggleInterviewReviewed(id) }
  }

  fun resetAllProgress() {
    _uiState.update {
      it.copy(
        currentQuizIndex = 0,
        quizSelections = emptyMap(),
        quizSubmittedIds = emptySet(),
        selectedPracticeOptions = emptyMap(),
        submittedPracticeIds = emptySet()
      )
    }
    viewModelScope.launch {
      dataStore.resetAllProgress()
      MasteryProgressTracker.setLessonCompleted("cyber_security", false)
    }
  }

  fun overallCompletionPercent(progress: CyberSecurityProgress = _uiState.value.progress): Int {
    val total = (
      concepts.size + tools.size + linuxGuides.size + networkTopics.size +
        cryptoConcepts.size + pythonLabs.size + practiceChallenges.size +
        quizQuestions.size + vivaQuestions.size + interviewQuestions.size
      ).coerceAtLeast(1)
    val completed = (
      progress.completedConceptIds.size +
        progress.completedToolIds.size +
        progress.completedLinuxIds.size +
        progress.completedNetworkIds.size +
        progress.completedCryptoIds.size +
        progress.completedPythonLabIds.size +
        progress.solvedPracticeIds.size +
        progress.quizSubmittedIds.size +
        progress.reviewedVivaIds.size +
        progress.reviewedInterviewIds.size
      )
    return ((completed.toFloat() / total.toFloat()) * 100f).roundToInt().coerceIn(0, 100)
  }

  fun filteredQuizQuestions(
    level: CyberLevel? = _uiState.value.selectedQuizLevel,
    topicTag: String? = _uiState.value.selectedQuizTopicTag
  ): List<CyberQuizQuestion> {
    return quizQuestions.filter { q ->
      (level == null || q.level == level) && (topicTag == null || q.topicTag == topicTag)
    }
  }

  private fun computeWorkbenchValues(state: CyberSecurityUiState): CyberSecurityUiState {
    val bytes = state.cryptoInput.toByteArray(StandardCharsets.UTF_8)
    val algo = if (state.cryptoHashAlgorithm == "SHA-512") "SHA-512" else "SHA-256"
    val hex = runCatching {
      MessageDigest.getInstance(algo).digest(bytes).joinToString("") { "%02x".format(it) }
    }.getOrDefault("")
    val b64 = runCatching {
      Base64.encodeToString(bytes, Base64.NO_WRAP)
    }.getOrDefault("")
    val caesar = applyCaesarShift(state.cryptoInput, state.cryptoCaesarShift)
    val decodedB64 = if (state.cryptoBase64DecodeInput.isBlank()) {
      state.cryptoInput
    } else {
      runCatching {
        String(Base64.decode(state.cryptoBase64DecodeInput.trim(), Base64.DEFAULT), StandardCharsets.UTF_8)
      }.getOrElse { "Invalid Base64 input" }
    }
    return state.copy(
      cryptoHashHex = hex,
      cryptoBase64Encoded = b64,
      cryptoCaesarOutput = caesar,
      cryptoBase64Decoded = decodedB64
    )
  }

  private fun evaluatePasswordState(state: CyberSecurityUiState): CyberSecurityUiState {
    val pw = state.passwordCheckInput
    var pool = 0
    if (pw.any { it.isLowerCase() }) pool += 26
    if (pw.any { it.isUpperCase() }) pool += 26
    if (pw.any { it.isDigit() }) pool += 10
    if (pw.any { !it.isLetterOrDigit() }) pool += 32

    val bits = if (pool > 0 && pw.isNotEmpty()) {
      (pw.length * log2(pool.toDouble())).roundToInt()
    } else {
      0
    }
    val label = when {
      pw.length < 8 || bits < 40 -> "Weak"
      pw.length < 12 || bits < 60 -> "Moderate"
      bits < 85 -> "Strong"
      else -> "Very Strong"
    }
    val hints = mutableListOf<String>()
    if (pw.length < 12) hints.add("Use 12+ characters")
    if (pw.none { it.isUpperCase() }) hints.add("Add uppercase")
    if (pw.none { it.isDigit() }) hints.add("Add digits")
    if (pw.none { !it.isLetterOrDigit() }) hints.add("Add symbols")
    val feedback = if (hints.isEmpty()) {
      "Meets strong passphrase length and character variety."
    } else {
      "Suggestions: ${hints.joinToString(", ")}."
    }
    return state.copy(
      passwordEntropyBits = bits,
      passwordStrengthLabel = label,
      passwordFeedback = feedback
    )
  }

  private fun applyCaesarShift(input: String, shift: Int): String {
    val s = ((shift % 26) + 26) % 26
    return buildString(input.length) {
      for (ch in input) {
        when (ch) {
          in 'a'..'z' -> append('a' + (ch - 'a' + s) % 26)
          in 'A'..'Z' -> append('A' + (ch - 'A' + s) % 26)
          else -> append(ch)
        }
      }
    }
  }
}
