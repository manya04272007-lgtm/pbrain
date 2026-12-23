package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.GlobalCourseSearchRepository
import com.example.data.MasteryProgressDataStore
import com.example.data.MasteryProgressTracker
import com.example.data.OverallMasterySummary
import com.example.data.PbrainActivityTracker
import com.example.data.PbrainProfileDataStore
import com.example.data.PbrainRepository
import com.example.data.backup.StorageBackupManager
import com.example.model.BugChallenge
import com.example.model.CodingRiddle
import com.example.model.CompilerLanguage
import com.example.model.GlobalSearchCourseFilter
import com.example.model.GlobalSearchResponse
import com.example.model.GlobalSearchResult
import com.example.model.HomeTopicItem
import com.example.model.InterviewCard
import com.example.model.InterviewPrepTab
import com.example.model.LogicPuzzle
import com.example.model.MindFreshTab
import com.example.model.OutputChallenge
import com.example.model.PbrainActivityTelemetry
import com.example.model.PbrainThemeMode
import com.example.model.PracticeMode
import com.example.model.PracticeProblem
import com.example.model.ProfileAccountSettings
import com.example.model.ProfilePrivacySettings
import com.example.model.ProgrammingMeme
import com.example.model.QuizMode
import com.example.model.QuizQuestion
import com.example.model.Screen
import com.example.model.StudentProfileData
import com.example.model.TopicCategory
import com.example.network.CodeExecutionResult
import com.example.network.InteractiveExecutionPhase
import com.example.network.InteractiveSessionState
import com.example.network.InteractiveStdinSessionRunner
import com.example.network.Judge0CompilerClient
import com.example.network.Judge0CompilerService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizUiState(
  val mode: QuizMode = QuizMode.PROGRAMMING_MCQS,
  val currentIndex: Int = 0,
  val selectedAnswerIndex: Int? = null,
  val isAnswerSubmitted: Boolean = false,
  val score: Int = 0,
  val isCompleted: Boolean = false
)

data class PbrainUiState(
  val currentScreen: Screen = Screen.Home,
  val backStack: List<Screen> = listOf(Screen.Home),
  val searchQuery: String = "",
  val globalSearchCourseFilter: GlobalSearchCourseFilter = GlobalSearchCourseFilter.ALL,
  val activeLearnFilter: String = "All",
  val profile: StudentProfileData = StudentProfileData(),
  val themeMode: PbrainThemeMode = PbrainThemeMode.SYSTEM,
  val accountSettings: ProfileAccountSettings = ProfileAccountSettings(),
  val privacySettings: ProfilePrivacySettings = ProfilePrivacySettings(),
  val telemetry: PbrainActivityTelemetry = PbrainActivityTelemetry(),
  val masterySummary: OverallMasterySummary = OverallMasterySummary(),
  val profileStatusMessage: String? = null,
  val completedTopicIds: Set<String> = emptySet(),
  val bookmarkedTopicIds: Set<String> = setOf("lang_python", "machine_learning"),
  val completedRoadmapMilestoneIds: Set<String> = setOf("fs_html_css", "ai_python_core"),
  val quizState: QuizUiState = QuizUiState(),
  val activePracticeMode: PracticeMode = PracticeMode.CODING_PROBLEMS,
  val activePracticeProblemId: String = "p1",
  val practiceCodeInput: String = "",
  val practiceStdinInput: String = "",
  val practiceLanguage: CompilerLanguage? = null, // null = Kotlin (default for problem starter code)
  val isPracticeCodeRunning: Boolean = false,
  val runOutputMessage: String? = null,
  val runOutputIsError: Boolean = false,
  val practiceGeneratedPlots: List<com.example.network.GeneratedPlotImage> = emptyList(),
  val practicePlotlyCharts: List<com.example.network.GeneratedPlotlyChart> = emptyList(),
  val practiceDataTables: List<com.example.network.GeneratedDataTable> = emptyList(),
  val practiceInteractiveSession: InteractiveSessionState = InteractiveSessionState(),
  val activeMindFreshTab: MindFreshTab? = null,
  val activeInterviewPrepTab: InterviewPrepTab = InterviewPrepTab.TECHNICAL,
  val showEditProfileDialog: Boolean = false,
  val showNotificationsDialog: Boolean = false
)

class PbrainViewModel internal constructor(
  private val codeExecutor: suspend (CompilerLanguage, String, String) -> CodeExecutionResult
) : ViewModel() {

  constructor() : this(
    codeExecutor = { language, code, stdin ->
      Judge0CompilerService.executeProgram(language = language, code = code, stdin = stdin)
    }
  )

  private val _uiState = MutableStateFlow(PbrainUiState())
  val uiState: StateFlow<PbrainUiState> = _uiState.asStateFlow()

  private var profileStore: PbrainProfileDataStore? = null
  private var masteryStore: MasteryProgressDataStore? = null
  private var profileCollectJob: Job? = null
  private var autoBackupChecked = false

  val programmingLanguages: List<HomeTopicItem> = PbrainRepository.programmingLanguages
  val specializationTracks: List<HomeTopicItem> = PbrainRepository.specializationTracks
  val allTopics: List<HomeTopicItem> = PbrainRepository.topics
  val practiceProblems: List<PracticeProblem> = PbrainRepository.practiceProblems
  val bugChallenges: List<BugChallenge> = PbrainRepository.bugChallenges
  val outputChallenges: List<OutputChallenge> = PbrainRepository.outputChallenges
  val quizQuestions: List<QuizQuestion> = PbrainRepository.quizQuestions
  val interviewCards: List<InterviewCard> = PbrainRepository.interviewPrepCards
  val logicPuzzles: List<LogicPuzzle> = PbrainRepository.logicPuzzles
  val codingRiddles: List<CodingRiddle> = PbrainRepository.codingRiddles
  val programmingMemes: List<ProgrammingMeme> = PbrainRepository.programmingMemes

  init {
    val initialProblem = practiceProblems.firstOrNull()
    if (initialProblem != null) {
      _uiState.update { it.copy(practiceCodeInput = initialProblem.starterCode) }
    }

    viewModelScope.launch {
      MasteryProgressTracker.masteryFlow.collect { mastery ->
        _uiState.update { state ->
          val resolvedQuizAvg = if (mastery.quizzesCompletedCount > 0) {
            mastery.averageQuizScorePercent
          } else {
            state.profile.quizAverageScore
          }
          state.copy(
            masterySummary = mastery,
            completedTopicIds = mastery.completedLessonIds,
            profile = state.profile.copy(
              completedCoursesCount = mastery.completedLessonsCount,
              quizAverageScore = resolvedQuizAvg
            )
          )
        }
      }
    }

    viewModelScope.launch {
      PbrainActivityTracker.telemetryFlow.collect { telemetry ->
        _uiState.update { state ->
          val avg = when {
            telemetry.quizAttemptsCount > 0 ->
              (telemetry.quizScoreSumPercent / telemetry.quizAttemptsCount).coerceIn(0, 100)
            state.masterySummary.quizzesCompletedCount > 0 ->
              state.masterySummary.averageQuizScorePercent
            else -> 0
          }
          state.copy(
            telemetry = telemetry,
            profile = state.profile.copy(
              streakDays = telemetry.activeDatesIso.size,
              solvedProblemsCount = telemetry.solvedPracticeIds.size,
              quizAverageScore = avg
            )
          )
        }
      }
    }

    viewModelScope.launch {
      PbrainActivityTracker.accountFlow.collect { account ->
        _uiState.update { it.copy(accountSettings = account) }
      }
    }

    viewModelScope.launch {
      PbrainActivityTracker.privacyFlow.collect { privacy ->
        _uiState.update { it.copy(privacySettings = privacy) }
      }
    }
  }

  fun attachContext(context: Context) {
    val appCtx = context.applicationContext
    if (masteryStore == null) {
      val mStore = MasteryProgressDataStore(appCtx)
      masteryStore = mStore
      MasteryProgressTracker.bindStore(mStore)
    }
    if (!autoBackupChecked) {
      autoBackupChecked = true
      viewModelScope.launch(Dispatchers.IO) {
        runCatching { StorageBackupManager.getInstance(appCtx).runAutoBackupIfDue() }
      }
    }
    if (profileStore != null) return
    val store = PbrainProfileDataStore(appCtx)
    profileStore = store
    PbrainActivityTracker.bindStore(store)
    profileCollectJob?.cancel()
    profileCollectJob = viewModelScope.launch {
      store.ensureUserIdInitialized()
      store.bundleFlow.collect { bundle ->
        _uiState.update { state ->
          val avg = when {
            bundle.telemetry.quizAttemptsCount > 0 ->
              (bundle.telemetry.quizScoreSumPercent / bundle.telemetry.quizAttemptsCount).coerceIn(0, 100)
            state.masterySummary.quizzesCompletedCount > 0 ->
              state.masterySummary.averageQuizScorePercent
            else -> 0
          }
          state.copy(
            profile = bundle.profile.copy(
              completedCoursesCount = maxOf(state.completedTopicIds.size, state.masterySummary.completedLessonsCount),
              streakDays = bundle.telemetry.activeDatesIso.size,
              solvedProblemsCount = bundle.telemetry.solvedPracticeIds.size,
              quizAverageScore = avg
            ),
            themeMode = bundle.themeMode,
            accountSettings = bundle.accountSettings,
            privacySettings = bundle.privacySettings,
            telemetry = bundle.telemetry
          )
        }
      }
    }
  }

  private var activeBottomTab: com.example.ui.components.PbrainBottomTab =
    com.example.ui.components.PbrainBottomTab.HOME
  private val tabBackStacks: MutableMap<com.example.ui.components.PbrainBottomTab, List<Screen>> =
    mutableMapOf()

  private var pendingBugHunterChallengeId: String? = null
  private var pendingOutputMasterChallengeId: String? = null

  fun requestBugHunterChallenge(challengeId: String) {
    pendingBugHunterChallengeId = challengeId
  }

  fun consumePendingBugHunterChallengeId(): String? =
    pendingBugHunterChallengeId.also { pendingBugHunterChallengeId = null }

  fun requestOutputMasterChallenge(challengeId: String) {
    pendingOutputMasterChallengeId = challengeId
  }

  fun consumePendingOutputMasterChallengeId(): String? =
    pendingOutputMasterChallengeId.also { pendingOutputMasterChallengeId = null }

  fun navigateTo(screen: Screen) {
    _uiState.update { state ->
      val newStack = when {
        screen is Screen.Home -> {
          activeBottomTab = com.example.ui.components.PbrainBottomTab.HOME
          listOf(Screen.Home)
        }
        state.backStack.lastOrNull() == screen -> state.backStack
        else -> {
          val existingIndex = state.backStack.indexOf(screen)
          if (existingIndex >= 0) {
            state.backStack.subList(0, existingIndex + 1).toList()
          } else {
            state.backStack + screen
          }
        }
      }
      if (newStack.size > 1) {
        tabBackStacks[activeBottomTab] = newStack
      } else {
        tabBackStacks.remove(activeBottomTab)
      }
      applyScreenState(state.copy(backStack = newStack, currentScreen = screen), screen, resetQuizIfNew = true)
    }
  }

  fun navigateFromBottomBar(screen: Screen) {
    val targetTab = com.example.ui.components.activeBottomTabFor(screen)
    _uiState.update { state ->
      val currentTab = activeBottomTab
      if (currentTab != targetTab) {
        if (currentTab != com.example.ui.components.PbrainBottomTab.HOME && state.backStack.size > 1) {
          tabBackStacks[currentTab] = state.backStack
        }
      }
      val newStack = when {
        targetTab == com.example.ui.components.PbrainBottomTab.HOME -> {
          tabBackStacks.remove(com.example.ui.components.PbrainBottomTab.HOME)
          listOf(Screen.Home)
        }
        targetTab == currentTab -> {
          // Re-tapping active tab pops cleanly back to that tab's root screen
          val rootStack = listOf(Screen.Home, screen)
          tabBackStacks[targetTab] = rootStack
          rootStack
        }
        else -> {
          val saved = tabBackStacks[targetTab]
          if (!saved.isNullOrEmpty() && saved.size > 1 && saved.firstOrNull() is Screen.Home) {
            saved
          } else {
            val fresh = listOf(Screen.Home, screen)
            tabBackStacks[targetTab] = fresh
            fresh
          }
        }
      }
      activeBottomTab = targetTab
      val targetScreen = newStack.last()
      val shouldResetQuiz = state.currentScreen != targetScreen
      applyScreenState(state.copy(backStack = newStack, currentScreen = targetScreen), targetScreen, resetQuizIfNew = shouldResetQuiz)
    }
  }

  fun openTopic(topic: HomeTopicItem) {
    when {
      topic.id == "lang_c" -> navigateTo(Screen.CCourse())
      topic.id == "lang_cpp" -> navigateTo(Screen.CppCourse())
      topic.id == "lang_python" -> navigateTo(Screen.PythonCourse())
      topic.id == "lang_java" -> navigateTo(Screen.JavaCourse())
      topic.id == "lang_html_css" -> navigateTo(Screen.HtmlCssCourse())
      topic.id == "r_programming" -> navigateTo(Screen.RCourse())
      topic.id == "data_science" -> navigateTo(Screen.DataScienceCourse())
      topic.id == "machine_learning" -> navigateTo(Screen.MachineLearningCourse())
      topic.id == "ai" -> navigateTo(Screen.AiCourse())
      topic.id == "linux" -> navigateTo(Screen.LinuxCourse())
      topic.id == "cyber_security" -> navigateTo(Screen.CyberSecurityCourse())
      topic.id == "dsa" || topic.category == TopicCategory.DSA -> navigateTo(Screen.DsaCourse())
      topic.category == TopicCategory.CAMPUS_INTERVIEW_PREP -> navigateTo(Screen.InterviewPrep)
      else -> navigateTo(Screen.TopicDetail(topic))
    }
  }

  fun navigateBack(): Boolean {
    val stack = _uiState.value.backStack
    return if (stack.size > 1) {
      val newStack = stack.dropLast(1)
      val previousScreen = newStack.last()
      if (newStack.size == 1 && previousScreen is Screen.Home) {
        tabBackStacks.remove(activeBottomTab)
        activeBottomTab = com.example.ui.components.PbrainBottomTab.HOME
      } else {
        tabBackStacks[activeBottomTab] = newStack
      }
      _uiState.update { state ->
        applyScreenState(
          state.copy(backStack = newStack, currentScreen = previousScreen),
          previousScreen,
          resetQuizIfNew = false
        )
      }
      true
    } else {
      false
    }
  }

  private fun applyScreenState(
    state: PbrainUiState,
    screen: Screen,
    resetQuizIfNew: Boolean
  ): PbrainUiState {
    return when (screen) {
      is Screen.CodingPractice -> state.copy(
        activePracticeMode = screen.mode
      )
      is Screen.Quiz -> if (resetQuizIfNew) {
        state.copy(quizState = QuizUiState(mode = screen.mode))
      } else {
        state
      }
      is Screen.MindFresh -> state.copy(
        activeMindFreshTab = screen.tab
      )
      else -> state
    }
  }

  fun openInterviewPrep(tab: InterviewPrepTab = InterviewPrepTab.TECHNICAL) {
    _uiState.update { it.copy(activeInterviewPrepTab = tab) }
    navigateTo(Screen.InterviewPrep)
  }

  fun onSearchQueryChanged(query: String) {
    _uiState.update { state ->
      state.copy(
        searchQuery = query,
        globalSearchCourseFilter = if (query.isBlank()) GlobalSearchCourseFilter.ALL else state.globalSearchCourseFilter
      )
    }
  }

  fun onGlobalSearchCourseFilterSelected(filter: GlobalSearchCourseFilter) {
    _uiState.update { it.copy(globalSearchCourseFilter = filter) }
  }

  fun getGlobalSearchResponse(): GlobalSearchResponse {
    val state = _uiState.value
    return GlobalCourseSearchRepository.search(
      rawQuery = state.searchQuery,
      activeFilter = state.globalSearchCourseFilter
    )
  }

  fun openGlobalSearchResult(result: GlobalSearchResult) {
    navigateTo(result.targetScreen)
  }

  fun onLearnFilterSelected(filter: String) {
    _uiState.update { it.copy(activeLearnFilter = filter) }
  }

  fun toggleNotificationsDialog(show: Boolean) {
    _uiState.update { it.copy(showNotificationsDialog = show) }
  }

  fun toggleTopicCompleted(topicId: String) {
    var nowCompleted = false
    _uiState.update { state ->
      val newCompleted = if (state.completedTopicIds.contains(topicId)) {
        nowCompleted = false
        state.completedTopicIds - topicId
      } else {
        nowCompleted = true
        state.completedTopicIds + topicId
      }
      val updatedProfile = state.profile.copy(
        completedCoursesCount = newCompleted.size
      )
      state.copy(
        completedTopicIds = newCompleted,
        profile = updatedProfile
      )
    }
    MasteryProgressTracker.setLessonCompleted(topicId, nowCompleted)
  }

  fun toggleTopicBookmarked(topicId: String) {
    _uiState.update { state ->
      val newBookmarked = if (state.bookmarkedTopicIds.contains(topicId)) {
        state.bookmarkedTopicIds - topicId
      } else {
        state.bookmarkedTopicIds + topicId
      }
      state.copy(bookmarkedTopicIds = newBookmarked)
    }
  }

  fun toggleRoadmapMilestoneCompleted(milestoneId: String) {
    _uiState.update { state ->
      val updated = if (state.completedRoadmapMilestoneIds.contains(milestoneId)) {
        state.completedRoadmapMilestoneIds - milestoneId
      } else {
        state.completedRoadmapMilestoneIds + milestoneId
      }
      state.copy(completedRoadmapMilestoneIds = updated)
    }
  }

  // Practice Actions
  fun selectPracticeMode(mode: PracticeMode) {
    _uiState.update { it.copy(activePracticeMode = mode) }
  }

  fun selectPracticeProblem(problemId: String) {
    val prob = practiceProblems.find { it.id == problemId } ?: return
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        activePracticeProblemId = problemId,
        practiceCodeInput = prob.starterCode,
        practiceLanguage = CompilerLanguage.KOTLIN,
        runOutputMessage = null,
        runOutputIsError = false,
        practiceGeneratedPlots = emptyList(),
        practicePlotlyCharts = emptyList(),
        practiceDataTables = emptyList(),
        practiceInteractiveSession = InteractiveSessionState()
      )
    }
  }

  fun selectPracticeLanguage(language: CompilerLanguage?) {
    val targetLang = language ?: CompilerLanguage.KOTLIN
    val current = _uiState.value
    val problem = practiceProblems.find { it.id == current.activePracticeProblemId }
    val isTemplateOrBlank = current.practiceCodeInput.isBlank() ||
      current.practiceCodeInput == problem?.starterCode ||
      CompilerLanguage.entries.any { it.starterCode == current.practiceCodeInput }

    val nextCode = if (targetLang == CompilerLanguage.KOTLIN && problem != null && isTemplateOrBlank) {
      problem.starterCode
    } else if (isTemplateOrBlank) {
      targetLang.starterCode
    } else {
      current.practiceCodeInput
    }
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        practiceLanguage = targetLang,
        practiceCodeInput = nextCode,
        runOutputMessage = null,
        runOutputIsError = false,
        practiceGeneratedPlots = emptyList(),
        practicePlotlyCharts = emptyList(),
        practiceDataTables = emptyList(),
        practiceInteractiveSession = InteractiveSessionState()
      )
    }
  }

  fun onCodeInputChange(newCode: String) {
    if (_uiState.value.runOutputIsError) {
      Judge0CompilerService.clearLatestApiError()
    }
    _uiState.update {
      if (it.runOutputIsError) {
        it.copy(practiceCodeInput = newCode, runOutputMessage = null, runOutputIsError = false)
      } else {
        it.copy(practiceCodeInput = newCode)
      }
    }
  }

  fun onPracticeStdinChange(newStdin: String) {
    _uiState.update { it.copy(practiceStdinInput = newStdin) }
  }

  fun clearRunOutput() {
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        runOutputMessage = null,
        runOutputIsError = false,
        practiceGeneratedPlots = emptyList(),
        practicePlotlyCharts = emptyList(),
        practiceDataTables = emptyList(),
        practiceInteractiveSession = InteractiveSessionState()
      )
    }
  }

  fun resetPracticeCode() {
    val current = _uiState.value
    val problem = practiceProblems.find { it.id == current.activePracticeProblemId }
    val resolvedLang = current.practiceLanguage ?: CompilerLanguage.KOTLIN
    val defaultCode = if (resolvedLang == CompilerLanguage.KOTLIN && problem != null) {
      problem.starterCode
    } else {
      resolvedLang.starterCode
    }
    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        practiceCodeInput = defaultCode,
        practiceStdinInput = "",
        runOutputMessage = null,
        runOutputIsError = false,
        practiceGeneratedPlots = emptyList(),
        practicePlotlyCharts = emptyList(),
        practiceDataTables = emptyList(),
        practiceInteractiveSession = InteractiveSessionState()
      )
    }
  }

  fun runPracticeCode() {
    val stateSnapshot = _uiState.value
    if (stateSnapshot.isPracticeCodeRunning) return

    val code = stateSnapshot.practiceCodeInput
    if (code.isBlank()) {
      _uiState.update {
        it.copy(
          runOutputMessage = "Validation Error: Source code cannot be empty before running.",
          runOutputIsError = true,
          practiceGeneratedPlots = emptyList(),
          practicePlotlyCharts = emptyList(),
          practiceDataTables = emptyList(),
          practiceInteractiveSession = InteractiveSessionState(
            phase = InteractiveExecutionPhase.ERROR,
            errorDetail = "Source code cannot be empty.",
            statusSummary = "Validation Error"
          )
        )
      }
      return
    }

    val problem = practiceProblems.find { it.id == stateSnapshot.activePracticeProblemId }
    val resolvedLang = stateSnapshot.practiceLanguage ?: CompilerLanguage.KOTLIN
    val isAttemptOnProblemStarter = resolvedLang == CompilerLanguage.KOTLIN &&
      problem != null &&
      isCodeForPracticeProblem(code, problem.id)

    Judge0CompilerService.clearLatestApiError()
    _uiState.update {
      it.copy(
        isPracticeCodeRunning = true,
        runOutputMessage = "Submitting & executing ${resolvedLang.displayName} on Judge0 sandbox...",
        runOutputIsError = false,
        practiceGeneratedPlots = emptyList(),
        practicePlotlyCharts = emptyList(),
        practiceDataTables = emptyList(),
        practiceInteractiveSession = InteractiveSessionState(
          phase = InteractiveExecutionPhase.RUNNING,
          isRunning = true,
          statusSummary = "Executing ${resolvedLang.displayName}..."
        )
      )
    }

    viewModelScope.launch(Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.startSession(
          language = resolvedLang,
          rawCode = code,
          preFilledBatchStdin = stateSnapshot.practiceStdinInput,
          executor = codeExecutor
        )
        applyPracticeSession(stateSnapshot, problem, resolvedLang, isAttemptOnProblemStarter, session)
      } catch (e: CancellationException) {
        _uiState.update {
          it.copy(
            isPracticeCodeRunning = false,
            practiceInteractiveSession = it.practiceInteractiveSession.copy(isRunning = false)
          )
        }
        throw e
      } catch (t: Throwable) {
        val msg = t.message?.takeIf { it.isNotBlank() } ?: t::class.java.simpleName
        _uiState.update { state ->
          state.copy(
            isPracticeCodeRunning = false,
            runOutputMessage = "Execution Error: $msg",
            runOutputIsError = true,
            practiceInteractiveSession = state.practiceInteractiveSession.copy(
              phase = InteractiveExecutionPhase.ERROR,
              isRunning = false,
              errorDetail = msg,
              statusSummary = "Execution Error"
            )
          )
        }
      }
    }
  }

  fun submitPracticeInteractiveInput(inputLine: String) {
    val stateSnapshot = _uiState.value
    if (stateSnapshot.isPracticeCodeRunning || !stateSnapshot.practiceInteractiveSession.isWaitingForInput) return
    val resolvedLang = stateSnapshot.practiceLanguage ?: CompilerLanguage.KOTLIN
    val problem = practiceProblems.find { it.id == stateSnapshot.activePracticeProblemId }
    val isAttemptOnProblemStarter = resolvedLang == CompilerLanguage.KOTLIN &&
      problem != null &&
      isCodeForPracticeProblem(stateSnapshot.practiceCodeInput, problem.id)

    _uiState.update {
      it.copy(
        isPracticeCodeRunning = true,
        practiceInteractiveSession = stateSnapshot.practiceInteractiveSession.copy(
          phase = InteractiveExecutionPhase.RUNNING,
          isRunning = true,
          statusSummary = "Sending input #${stateSnapshot.practiceInteractiveSession.pendingInputIndex}..."
        )
      )
    }

    viewModelScope.launch(Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.submitInput(
          language = resolvedLang,
          rawCode = stateSnapshot.practiceCodeInput,
          currentSession = stateSnapshot.practiceInteractiveSession,
          userInput = inputLine,
          executor = codeExecutor
        )
        applyPracticeSession(stateSnapshot, problem, resolvedLang, isAttemptOnProblemStarter, session)
      } catch (e: CancellationException) {
        _uiState.update {
          it.copy(
            isPracticeCodeRunning = false,
            practiceInteractiveSession = it.practiceInteractiveSession.copy(isRunning = false)
          )
        }
        throw e
      } catch (t: Throwable) {
        val msg = t.message?.takeIf { it.isNotBlank() } ?: t::class.java.simpleName
        _uiState.update { state ->
          state.copy(
            isPracticeCodeRunning = false,
            runOutputMessage = "Execution Error: $msg",
            runOutputIsError = true,
            practiceInteractiveSession = state.practiceInteractiveSession.copy(
              phase = InteractiveExecutionPhase.ERROR,
              isRunning = false,
              errorDetail = msg,
              statusSummary = "Execution Error"
            )
          )
        }
      }
    }
  }

  fun sendPracticeInteractiveEof() {
    val stateSnapshot = _uiState.value
    if (stateSnapshot.isPracticeCodeRunning || !stateSnapshot.practiceInteractiveSession.isWaitingForInput) return
    val resolvedLang = stateSnapshot.practiceLanguage ?: CompilerLanguage.KOTLIN
    val problem = practiceProblems.find { it.id == stateSnapshot.activePracticeProblemId }
    val isAttemptOnProblemStarter = resolvedLang == CompilerLanguage.KOTLIN &&
      problem != null &&
      isCodeForPracticeProblem(stateSnapshot.practiceCodeInput, problem.id)

    _uiState.update {
      it.copy(
        isPracticeCodeRunning = true,
        practiceInteractiveSession = stateSnapshot.practiceInteractiveSession.copy(
          phase = InteractiveExecutionPhase.RUNNING,
          isRunning = true,
          statusSummary = "Sending EOF..."
        )
      )
    }

    viewModelScope.launch(Dispatchers.IO) {
      try {
        val session = InteractiveStdinSessionRunner.finishWithEof(
          language = resolvedLang,
          rawCode = stateSnapshot.practiceCodeInput,
          currentSession = stateSnapshot.practiceInteractiveSession,
          executor = codeExecutor
        )
        applyPracticeSession(stateSnapshot, problem, resolvedLang, isAttemptOnProblemStarter, session)
      } catch (e: CancellationException) {
        _uiState.update {
          it.copy(
            isPracticeCodeRunning = false,
            practiceInteractiveSession = it.practiceInteractiveSession.copy(isRunning = false)
          )
        }
        throw e
      } catch (t: Throwable) {
        val msg = t.message?.takeIf { it.isNotBlank() } ?: t::class.java.simpleName
        _uiState.update { state ->
          state.copy(
            isPracticeCodeRunning = false,
            runOutputMessage = "Execution Error: $msg",
            runOutputIsError = true,
            practiceInteractiveSession = state.practiceInteractiveSession.copy(
              phase = InteractiveExecutionPhase.ERROR,
              isRunning = false,
              errorDetail = msg,
              statusSummary = "Execution Error"
            )
          )
        }
      }
    }
  }

  private fun applyPracticeSession(
    stateSnapshot: PbrainUiState,
    problem: PracticeProblem?,
    resolvedLang: CompilerLanguage,
    isAttemptOnProblemStarter: Boolean,
    session: InteractiveSessionState
  ) {
    if (session.phase == InteractiveExecutionPhase.WAITING_FOR_INPUT) {
      _uiState.update { state ->
        state.copy(
          isPracticeCodeRunning = false,
          runOutputMessage = session.statusSummary,
          runOutputIsError = false,
          practiceInteractiveSession = session
        )
      }
      return
    }

    val rawResult = session.lastResult ?: CodeExecutionResult(
      success = false,
      language = resolvedLang,
      statusDescription = "Execution Error",
      runtimeError = session.errorDetail
    )
    val safeOutput = Judge0CompilerClient.capConsoleText(rawResult.output)
    val safeCompilerErr = Judge0CompilerClient.capConsoleText(
      rawResult.compilerError,
      maxChars = Judge0CompilerClient.MAX_DISPLAY_ERROR_CHARS,
      maxLines = Judge0CompilerClient.MAX_DISPLAY_ERROR_LINES
    )
    val safeRuntimeErr = Judge0CompilerClient.capConsoleText(
      rawResult.runtimeError,
      maxChars = Judge0CompilerClient.MAX_DISPLAY_ERROR_CHARS,
      maxLines = Judge0CompilerClient.MAX_DISPLAY_ERROR_LINES
    )

    val formattedResult = buildString {
      appendLine("Status: ${rawResult.statusDescription.ifBlank { if (rawResult.success) "Accepted" else "Failed" }}")
      val timeText = rawResult.executionTimeSeconds?.let { "${it}s" } ?: "-"
      val memText = rawResult.memoryKb?.let { "$it KB" } ?: "-"
      appendLine("Compiler: ${rawResult.compilerVersion} | Time: $timeText | Memory: $memText")
      if (safeCompilerErr.isNotBlank()) {
        appendLine("\nCompilation Error:\n$safeCompilerErr")
      }
      if (safeRuntimeErr.isNotBlank()) {
        appendLine("\nRuntime Error:\n$safeRuntimeErr")
      }
      if (safeOutput.isNotBlank()) {
        appendLine("\nActual Output:\n${safeOutput.trimEnd()}")
        if (isAttemptOnProblemStarter && problem != null) {
          val expectedOut = problem.sampleOutput
          val matched = safeOutput.trim() == expectedOut.trim()
          appendLine(
            if (matched) "\n✓ Matches sample expected output ($expectedOut)"
            else "\nNote: Expected sample output is $expectedOut"
          )
        }
      } else if (rawResult.generatedPlots.isNotEmpty() || rawResult.plotlyCharts.isNotEmpty() || rawResult.dataTables.isNotEmpty()) {
        val parts = buildList {
          if (rawResult.generatedPlots.isNotEmpty()) add("${rawResult.generatedPlots.size} plot PNG(s)")
          if (rawResult.plotlyCharts.isNotEmpty()) add("${rawResult.plotlyCharts.size} Plotly chart(s)")
          if (rawResult.dataTables.isNotEmpty()) add("${rawResult.dataTables.size} table(s)")
        }
        appendLine("\nGenerated ${parts.joinToString(", ")} shown below.")
      } else if (rawResult.success) {
        appendLine("\n(Program completed with empty output)")
      }
    }.trimEnd()

    if (session.phase == InteractiveExecutionPhase.COMPLETED && rawResult.success) {
      PbrainActivityTracker.recordPracticeProblemSolved(
        problemId = stateSnapshot.activePracticeProblemId,
        title = problem?.title ?: "Practice Challenge",
        language = resolvedLang
      )
    }

    _uiState.update { state ->
      state.copy(
        isPracticeCodeRunning = false,
        runOutputMessage = formattedResult,
        runOutputIsError = !rawResult.success,
        practiceGeneratedPlots = rawResult.generatedPlots,
        practicePlotlyCharts = rawResult.plotlyCharts,
        practiceDataTables = rawResult.dataTables,
        practiceInteractiveSession = session
      )
    }
  }

  private fun isCodeForPracticeProblem(code: String, problemId: String): Boolean = when (problemId) {
    "p1" -> code.contains("twoSum")
    "p2" -> code.contains("isValid")
    "p3" -> code.contains("maxSubArray")
    else -> false
  }

  // Quiz Actions
  fun getActiveQuizQuestions(): List<QuizQuestion> {
    val modeKey = when (_uiState.value.quizState.mode) {
      QuizMode.PROGRAMMING_MCQS -> "MCQ"
      QuizMode.QUICK_QUIZ -> "QUICK"
      QuizMode.DAILY_CHALLENGE -> "DAILY"
    }
    val matching = quizQuestions.filter { it.mode == modeKey }
    return if (matching.size >= 2) quizQuestions.sortedByDescending { it.mode == modeKey } else quizQuestions
  }

  fun selectQuizMode(mode: QuizMode) {
    _uiState.update {
      it.copy(quizState = QuizUiState(mode = mode))
    }
  }

  fun selectQuizOption(index: Int) {
    if (_uiState.value.quizState.isAnswerSubmitted) return
    _uiState.update { state ->
      state.copy(quizState = state.quizState.copy(selectedAnswerIndex = index))
    }
  }

  fun submitQuizAnswer() {
    val state = _uiState.value.quizState
    if (state.selectedAnswerIndex == null || state.isAnswerSubmitted) return

    val activeQuestions = getActiveQuizQuestions()
    val currentQ = activeQuestions.getOrNull(state.currentIndex) ?: return
    val isCorrect = state.selectedAnswerIndex == currentQ.correctIndex
    val newScore = if (isCorrect) state.score + 1 else state.score

    _uiState.update {
      it.copy(
        quizState = it.quizState.copy(
          isAnswerSubmitted = true,
          score = newScore
        )
      )
    }
  }

  fun nextQuizQuestion() {
    val state = _uiState.value.quizState
    val activeQuestions = getActiveQuizQuestions()
    if (state.currentIndex + 1 < activeQuestions.size) {
      _uiState.update {
        it.copy(
          quizState = it.quizState.copy(
            currentIndex = state.currentIndex + 1,
            selectedAnswerIndex = null,
            isAnswerSubmitted = false
          )
        )
      }
    } else {
      val pct = (state.score.toFloat() / activeQuestions.size.coerceAtLeast(1) * 100).toInt()
      PbrainActivityTracker.recordQuizCompleted(
        title = state.mode.label,
        percentage = pct
      )
      MasteryProgressTracker.recordQuizScore(
        quizId = state.mode.name,
        title = state.mode.label,
        scorePercent = pct
      )
      _uiState.update {
        it.copy(
          quizState = it.quizState.copy(isCompleted = true),
          profile = it.profile.copy(quizAverageScore = pct)
        )
      }
    }
  }

  fun resetQuiz() {
    val mode = _uiState.value.quizState.mode
    _uiState.update {
      it.copy(quizState = QuizUiState(mode = mode))
    }
  }

  fun recordQuizScore(percentage: Int, quizId: String = _uiState.value.quizState.mode.name, title: String = "Technical Quiz") {
    val clamped = percentage.coerceIn(0, 100)
    PbrainActivityTracker.recordQuizCompleted(
      title = title,
      percentage = clamped
    )
    MasteryProgressTracker.recordQuizScore(
      quizId = quizId,
      title = title,
      scorePercent = clamped
    )
    _uiState.update { state ->
      state.copy(profile = state.profile.copy(quizAverageScore = clamped))
    }
  }

  // Mind Fresh
  fun selectMindFreshTab(tab: MindFreshTab) {
    _uiState.update { it.copy(activeMindFreshTab = tab) }
  }

  fun clearMindFreshTab() {
    _uiState.update { it.copy(activeMindFreshTab = null) }
  }

  // Profile Edit & Management
  fun toggleEditProfileDialog(show: Boolean) {
    _uiState.update { it.copy(showEditProfileDialog = show) }
  }

  fun updateStudentProfile(name: String, college: String, targetRole: String) {
    val current = _uiState.value.profile
    updateStudentProfile(
      name = name,
      email = current.email,
      college = college,
      degree = current.degree,
      targetRole = targetRole,
      bio = current.bio,
      learningGoal = current.learningGoal
    )
  }

  fun updateStudentProfile(
    name: String,
    email: String,
    college: String,
    degree: String,
    targetRole: String,
    bio: String,
    learningGoal: String
  ) {
    _uiState.update { state ->
      state.copy(
        profile = state.profile.copy(
          name = name.trim().ifBlank { state.profile.name },
          email = email.trim(),
          college = college.trim(),
          degree = degree.trim().ifBlank { state.profile.degree },
          targetRole = targetRole.trim().ifBlank { state.profile.targetRole },
          bio = bio.trim(),
          learningGoal = learningGoal.trim()
        ),
        showEditProfileDialog = false,
        profileStatusMessage = "Profile details saved"
      )
    }
    profileStore?.let { store ->
      viewModelScope.launch(Dispatchers.IO) {
        store.saveProfileDetails(
          name = name,
          email = email,
          college = college,
          degree = degree,
          targetRole = targetRole,
          bio = bio,
          learningGoal = learningGoal
        )
      }
    }
  }

  fun updateAvatarFromUri(context: Context, uri: Uri) {
    attachContext(context)
    val store = profileStore ?: PbrainProfileDataStore(context.applicationContext).also { profileStore = it }
    viewModelScope.launch(Dispatchers.IO) {
      val path = runCatching { store.importAvatarFromUri(uri) }.getOrNull()
      if (!path.isNullOrBlank()) {
        _uiState.update { state ->
          state.copy(
            profile = state.profile.copy(avatarPath = path),
            profileStatusMessage = "Profile photo updated"
          )
        }
      } else {
        _uiState.update { it.copy(profileStatusMessage = "Could not load selected image") }
      }
    }
  }

  fun removeAvatar(context: Context? = null) {
    context?.let { attachContext(it) }
    _uiState.update { state ->
      state.copy(
        profile = state.profile.copy(avatarPath = null),
        profileStatusMessage = "Profile photo removed"
      )
    }
    profileStore?.let { store ->
      viewModelScope.launch(Dispatchers.IO) { store.deleteAvatarFile() }
    }
  }

  fun setThemeMode(mode: PbrainThemeMode) {
    _uiState.update {
      it.copy(
        themeMode = mode,
        profileStatusMessage = "Theme set to ${mode.label}"
      )
    }
    profileStore?.let { store ->
      viewModelScope.launch(Dispatchers.IO) { store.saveThemeMode(mode) }
    }
  }

  fun cycleThemeMode() {
    val nextMode = when (_uiState.value.themeMode) {
      PbrainThemeMode.SYSTEM -> PbrainThemeMode.LIGHT
      PbrainThemeMode.LIGHT -> PbrainThemeMode.DARK
      PbrainThemeMode.DARK -> PbrainThemeMode.SYSTEM
    }
    setThemeMode(nextMode)
  }

  fun updateDefaultCompilerLanguage(language: CompilerLanguage) {
    val updated = _uiState.value.accountSettings.copy(defaultCompilerLanguage = language)
    _uiState.update {
      it.copy(
        accountSettings = updated,
        profileStatusMessage = "Default language set to ${language.displayName}"
      )
    }
    PbrainActivityTracker.updateAccountSettings(updated)
  }

  fun setAutoSaveCodeHistory(enabled: Boolean) {
    val updated = _uiState.value.accountSettings.copy(autoSaveCodeHistory = enabled)
    _uiState.update { it.copy(accountSettings = updated) }
    PbrainActivityTracker.updateAccountSettings(updated)
  }

  fun setDailyPracticeReminders(enabled: Boolean) {
    val updated = _uiState.value.accountSettings.copy(dailyPracticeReminders = enabled)
    _uiState.update { it.copy(accountSettings = updated) }
    PbrainActivityTracker.updateAccountSettings(updated)
  }

  fun setHideEmailInHeader(hidden: Boolean) {
    val updated = _uiState.value.privacySettings.copy(hideEmailInHeader = hidden)
    _uiState.update { it.copy(privacySettings = updated) }
    PbrainActivityTracker.updatePrivacySettings(updated)
  }

  fun setPrivateActivityMode(enabled: Boolean) {
    val updated = _uiState.value.privacySettings.copy(privateActivityMode = enabled)
    _uiState.update {
      it.copy(
        privacySettings = updated,
        profileStatusMessage = if (enabled) "Private mode active: recent history paused" else "Activity logging resumed"
      )
    }
    PbrainActivityTracker.updatePrivacySettings(updated)
  }

  fun setAnalyticsTelemetryEnabled(enabled: Boolean) {
    val updated = _uiState.value.privacySettings.copy(analyticsTelemetryEnabled = enabled)
    _uiState.update { it.copy(privacySettings = updated) }
    PbrainActivityTracker.updatePrivacySettings(updated)
  }

  fun enableSecurityPin(pin: String): Boolean {
    val cleaned = pin.trim()
    if (cleaned.length != 4 || !cleaned.all { it.isDigit() }) return false
    val hash = PbrainProfileDataStore.hashPin(cleaned)
    val updated = _uiState.value.privacySettings.copy(
      securityPinEnabled = true,
      securityPinHash = hash
    )
    _uiState.update {
      it.copy(
        privacySettings = updated,
        profileStatusMessage = "4-digit security PIN enabled"
      )
    }
    PbrainActivityTracker.updatePrivacySettings(updated)
    return true
  }

  fun disableSecurityPin() {
    val updated = _uiState.value.privacySettings.copy(
      securityPinEnabled = false,
      securityPinHash = ""
    )
    _uiState.update {
      it.copy(
        privacySettings = updated,
        profileStatusMessage = "Security PIN removed"
      )
    }
    PbrainActivityTracker.updatePrivacySettings(updated)
  }

  fun verifySecurityPin(pin: String): Boolean {
    val storedHash = _uiState.value.privacySettings.securityPinHash
    if (storedHash.isBlank()) return true
    return PbrainProfileDataStore.hashPin(pin.trim()) == storedHash
  }

  fun clearRecentCodingActivity() {
    PbrainActivityTracker.clearRecentActivity()
    _uiState.update { it.copy(profileStatusMessage = "Recent coding history cleared") }
  }

  fun resetAllProfileStats() {
    PbrainActivityTracker.resetAllStatistics()
    MasteryProgressTracker.resetAll()
    _uiState.update { state ->
      state.copy(
        telemetry = PbrainActivityTelemetry(),
        masterySummary = OverallMasterySummary(),
        completedTopicIds = emptySet(),
        profile = state.profile.copy(
          streakDays = 0,
          solvedProblemsCount = 0,
          completedCoursesCount = 0,
          quizAverageScore = 0,
          badges = emptyList()
        ),
        profileStatusMessage = "Coding statistics reset"
      )
    }
  }

  fun addPracticeTimeSeconds(seconds: Long) {
    PbrainActivityTracker.addPracticeSeconds(seconds)
  }

  fun logout(clearActivity: Boolean = false) {
    if (clearActivity) {
      PbrainActivityTracker.clearRecentActivity()
    }
    _uiState.update { state ->
      state.copy(
        profile = state.profile.copy(isLoggedIn = false),
        showEditProfileDialog = false,
        profileStatusMessage = "Signed out of your Pbrain profile"
      )
    }
    profileStore?.let { store ->
      viewModelScope.launch(Dispatchers.IO) {
        store.saveAuthState(isLoggedIn = false)
      }
    }
  }

  fun signIn(name: String, email: String) {
    val resolvedName = name.trim().ifBlank { _uiState.value.profile.name.ifBlank { "Pbrain Developer" } }
    val resolvedEmail = email.trim()
    _uiState.update { state ->
      state.copy(
        profile = state.profile.copy(
          isLoggedIn = true,
          name = resolvedName,
          email = resolvedEmail
        ),
        profileStatusMessage = "Welcome back, $resolvedName"
      )
    }
    profileStore?.let { store ->
      viewModelScope.launch(Dispatchers.IO) {
        store.saveAuthState(
          isLoggedIn = true,
          name = resolvedName,
          email = resolvedEmail
        )
      }
    }
  }

  fun continueAsGuest() {
    _uiState.update { state ->
      state.copy(
        profile = state.profile.copy(isLoggedIn = true),
        profileStatusMessage = "Active session restored"
      )
    }
    profileStore?.let { store ->
      viewModelScope.launch(Dispatchers.IO) {
        store.saveAuthState(isLoggedIn = true)
      }
    }
  }

  fun clearProfileStatusMessage() {
    _uiState.update { it.copy(profileStatusMessage = null) }
  }

  fun buildProfileExportSummary(completedCourseCount: Int): String {
    val state = _uiState.value
    val t = state.telemetry
    val p = state.profile
    val successRate = if (t.totalProgramsExecuted > 0) {
      (t.successfulPrograms * 100) / t.totalProgramsExecuted
    } else 0
    return buildString {
      appendLine("Pbrain Developer Profile Summary")
      appendLine("User ID: ${p.userId}")
      appendLine("Name: ${p.name}")
      if (p.email.isNotBlank()) appendLine("Email: ${p.email}")
      if (p.college.isNotBlank()) appendLine("Organization: ${p.college}")
      appendLine("Role Target: ${p.targetRole}")
      appendLine("Total Programs Executed: ${t.totalProgramsExecuted}")
      appendLine("Successful: ${t.successfulPrograms} | Failed: ${t.failedPrograms} ($successRate% pass)")
      appendLine("Total Coding Time: ${PbrainActivityTracker.formatPracticeDuration(t.totalPracticeSeconds)}")
      appendLine("Completed Courses: $completedCourseCount | Practice Solved: ${t.solvedPracticeIds.size}")
    }.trim()
  }

  fun getFilteredTopics(): List<HomeTopicItem> {
    val query = _uiState.value.searchQuery.trim().lowercase()
    if (query.isEmpty()) return allTopics
    return allTopics.filter { topic ->
      topic.title.lowercase().contains(query) ||
        topic.subtitle.lowercase().contains(query) ||
        topic.shortDescription.lowercase().contains(query) ||
        topic.tag.lowercase().contains(query) ||
        topic.category.displayName.lowercase().contains(query) ||
        topic.keyConcepts.any { it.title.lowercase().contains(query) || it.description.lowercase().contains(query) }
    }
  }
}
