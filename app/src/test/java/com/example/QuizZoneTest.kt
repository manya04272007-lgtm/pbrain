package com.example

import androidx.compose.runtime.collectAsState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.runtime.CompositionLocalProvider
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.test.core.app.ApplicationProvider
import com.example.data.MasteryProgressTracker
import com.example.data.quizzone.QuizZoneCategory
import com.example.data.quizzone.QuizZoneDifficulty
import com.example.data.quizzone.QuizZoneRepository
import com.example.data.quizzone.QuizZoneResultRecord
import com.example.data.quizzone.QuizZoneStore
import com.example.model.Screen
import com.example.ui.navigation.AppNavigation
import com.example.ui.screens.quizzone.QuizZoneScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.PbrainViewModel
import com.example.ui.viewmodel.QuizZoneHubTab
import com.example.ui.viewmodel.QuizZoneStage
import com.example.ui.viewmodel.QuizZoneViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QuizZoneTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private val mainDispatcher = UnconfinedTestDispatcher()
  private val testVmStore = ViewModelStore()

  private fun createManagedVm(
    vmStore: ViewModelStore = testVmStore,
    key: String,
    repository: QuizZoneRepository = QuizZoneRepository(),
    store: QuizZoneStore? = null,
    random: Random = Random(1),
    timerTickMillis: Long = 60_000L
  ): QuizZoneViewModel {
    val factory = object : ViewModelProvider.Factory {
      @Suppress("UNCHECKED_CAST")
      override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return QuizZoneViewModel(
          repository = repository,
          store = store,
          random = random,
          timerTickMillis = timerTickMillis
        ) as T
      }
    }
    return ViewModelProvider(vmStore, factory)[key, QuizZoneViewModel::class.java]
  }

  private fun clearStoreOnIo(store: QuizZoneStore) {
    runBlocking(Dispatchers.IO) {
      withTimeout(5_000L) {
        store.clearAll()
      }
    }
  }

  private fun awaitStoreState(
    store: QuizZoneStore,
    description: String,
    predicate: (com.example.data.quizzone.QuizZonePersistedState) -> Boolean
  ): com.example.data.quizzone.QuizZonePersistedState = runBlocking(Dispatchers.IO) {
    var latest: com.example.data.quizzone.QuizZonePersistedState? = null
    runCatching {
      withTimeout(5_000L) {
        while (true) {
          val snap = store.readSnapshot()
          latest = snap
          if (predicate(snap)) return@withTimeout snap
          delay(20L)
        }
        error("Unreachable")
      }
    }.getOrElse { err ->
      throw AssertionError("Timed out waiting for $description. Last snapshot: $latest", err)
    }
  }

  @Before
  fun setUp() {
    Dispatchers.setMain(mainDispatcher)
    MasteryProgressTracker.resetInMemoryForTest()
  }

  @After
  fun tearDown() {
    testVmStore.clear()
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    clearStoreOnIo(QuizZoneStore(context))
    Dispatchers.resetMain()
  }

  @Test
  fun all19CoursesExistWithLargeUniqueEasyMediumHardQuestionBanks() {
    val expectedNames = setOf(
      "C Programming",
      "C++",
      "Java",
      "Python",
      "JavaScript",
      "HTML",
      "CSS",
      "SQL",
      "DBMS",
      "R Programming",
      "Linux",
      "Data Structures",
      "Artificial Intelligence",
      "Machine Learning",
      "Data Science",
      "Computer Fundamentals",
      "Cyber Security",
      "Operating Systems",
      "Computer Networks"
    )
    val actualNames = QuizZoneCategory.entries.map { it.displayName }.toSet()
    assertEquals(19, QuizZoneCategory.entries.size)
    assertEquals(expectedNames, actualNames)

    val repo = QuizZoneRepository()
    val all = repo.allQuestions()
    assertTrue("Expected at least 2100 unique real questions, got ${all.size}", all.size >= 2100)

    // No duplicate IDs or duplicate normalized question texts across the entire bank
    assertEquals("Duplicate question IDs found", all.size, all.map { it.id }.toSet().size)
    assertEquals(
      "Duplicate question prompts found",
      all.size,
      all.map { it.questionText.trim().lowercase().replace(Regex("\\s+"), " ") }.toSet().size
    )

    QuizZoneCategory.entries.forEach { category ->
      val catQuestions = repo.questionsForCategory(category)
      assertTrue(
        "Category ${category.displayName} must have >= 30 questions, found ${catQuestions.size}",
        catQuestions.size >= 30
      )
      assertTrue(
        "Category ${category.displayName} must have Easy questions",
        catQuestions.any { it.difficulty == QuizZoneDifficulty.EASY }
      )
      assertTrue(
        "Category ${category.displayName} must have Medium questions",
        catQuestions.any { it.difficulty == QuizZoneDifficulty.MEDIUM }
      )
      assertTrue(
        "Category ${category.displayName} must have Hard questions",
        catQuestions.any { it.difficulty == QuizZoneDifficulty.HARD }
      )

      catQuestions.forEach { q ->
        assertEquals(category, q.category)
        assertEquals(4, q.options.size)
        assertEquals("Distinct options required in ${q.id}", 4, q.options.map { it.trim() }.toSet().size)
        assertTrue("Blank option in ${q.id}", q.options.all { it.isNotBlank() })
        assertTrue("Invalid correctIndex in ${q.id}", q.correctIndex in 0..3)
        assertTrue("Blank explanation in ${q.id}", q.explanation.isNotBlank())
        assertTrue("Blank topic in ${q.id}", q.topic.isNotBlank())
      }
    }
  }

  @Test
  fun topicDifficultyAndRandomSelectionWorkReliably() {
    val repo = QuizZoneRepository()

    val hardPython = repo.selectQuizQuestions(
      category = QuizZoneCategory.PYTHON,
      topicFilter = QuizZoneRepository.TOPIC_ALL,
      difficultyFilter = QuizZoneDifficulty.HARD,
      requestedCount = 10,
      randomize = true,
      random = Random(42)
    )
    assertEquals(10, hardPython.size)
    assertTrue(hardPython.all { it.category == QuizZoneCategory.PYTHON && it.difficulty == QuizZoneDifficulty.HARD })

    val topicPointers = repo.selectQuizQuestions(
      category = QuizZoneCategory.C_PROGRAMMING,
      topicFilter = "Pointers & Memory",
      difficultyFilter = null,
      requestedCount = 30,
      randomize = false
    )
    assertTrue(topicPointers.isNotEmpty())
    assertTrue(topicPointers.all { it.topic == "Pointers & Memory" })

    val seed1 = repo.selectQuizQuestions(QuizZoneCategory.SQL, requestedCount = 15, randomize = true, random = Random(1))
    val seed2 = repo.selectQuizQuestions(QuizZoneCategory.SQL, requestedCount = 15, randomize = true, random = Random(99))
    assertFalse("Different random seeds should produce distinct question orderings", seed1.map { it.id } == seed2.map { it.id })
  }

  @Test
  fun navigationPreservesAnswersConfirmGateBlocksEarlySubmitAndPersistsToDataStore() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val store = QuizZoneStore(context)
    clearStoreOnIo(store)

    val firstVmStore = ViewModelStore()
    val vm = createManagedVm(
      vmStore = firstVmStore,
      key = "first_quiz_vm",
      repository = QuizZoneRepository(),
      store = store,
      random = Random(7),
      timerTickMillis = 60_000L
    )

    try {
      vm.openCategoryConfig(QuizZoneCategory.JAVA)
      vm.selectRequestedCount(5)
      vm.startConfiguredQuiz()

      assertEquals(QuizZoneStage.ACTIVE, vm.uiState.value.stage)
      assertEquals(5, vm.uiState.value.activeQuestions.size)

      val q0 = vm.uiState.value.activeQuestions[0]
      val q1 = vm.uiState.value.activeQuestions[1]
      val q2 = vm.uiState.value.activeQuestions[2]

      // Answer Q0 correctly, Q1 wrongly, move next & back
      vm.selectOption(q0.correctIndex)
      vm.nextQuestion()
      assertEquals(1, vm.uiState.value.currentIndex)

      val wrongIdx = (q1.correctIndex + 1) % 4
      vm.selectOption(wrongIdx)
      vm.nextQuestion()
      assertEquals(2, vm.uiState.value.currentIndex)
      vm.selectOption(q2.correctIndex)

      vm.previousQuestion()
      assertEquals(1, vm.uiState.value.currentIndex)
      assertEquals(wrongIdx, vm.uiState.value.selectedAnswers[q1.id])

      vm.previousQuestion()
      assertEquals(0, vm.uiState.value.currentIndex)
      assertEquals(q0.correctIndex, vm.uiState.value.selectedAnswers[q0.id])

      // Verify in-progress session persisted cleanly in DataStore & can resume in fresh VM
      val persistedMid = awaitStoreState(store, "mid-quiz session persistence") {
        it.inProgressSession?.selectedAnswers?.size == 3 &&
          it.inProgressSession?.currentIndex == 0
      }
      assertNotNull(persistedMid.inProgressSession)
      assertEquals(3, persistedMid.inProgressSession!!.selectedAnswers.size)
    } finally {
      firstVmStore.clear()
    }

    val resumedVm = createManagedVm(
      key = "resumed_quiz_vm",
      repository = QuizZoneRepository(),
      store = store,
      random = Random(7),
      timerTickMillis = 60_000L
    )
    runBlocking(Dispatchers.IO) {
      withTimeout(5_000L) {
        resumedVm.uiState.first { it.savedInProgressSession?.selectedAnswers?.size == 3 }
      }
    }
    resumedVm.resumeSavedQuiz()
    assertEquals(QuizZoneStage.ACTIVE, resumedVm.uiState.value.stage)
    val q0 = resumedVm.uiState.value.activeQuestions[0]
    assertEquals(q0.correctIndex, resumedVm.uiState.value.selectedAnswers[q0.id])

    // Submit gate: requestSubmitConfirmation shows dialog without submitting
    resumedVm.requestSubmitConfirmation()
    assertTrue(resumedVm.uiState.value.showSubmitConfirmDialog)
    assertEquals(QuizZoneStage.ACTIVE, resumedVm.uiState.value.stage)

    // Dismiss confirmation
    resumedVm.dismissSubmitConfirmation()
    assertFalse(resumedVm.uiState.value.showSubmitConfirmDialog)
    assertEquals(QuizZoneStage.ACTIVE, resumedVm.uiState.value.stage)

    // Confirm submit
    resumedVm.requestSubmitConfirmation()
    resumedVm.confirmSubmitQuiz(timedOut = false)

    val resState = resumedVm.uiState.value
    assertEquals(QuizZoneStage.RESULT, resState.stage)
    val result = resState.latestResult!!
    assertEquals(5, result.totalQuestions)
    assertEquals(2, result.correctAnswers)
    assertEquals(1, result.incorrectAnswers)
    assertEquals(2, result.unansweredCount)
    assertEquals(40, result.percentage)

    val afterSubmit = awaitStoreState(store, "post-submit history persistence") {
      it.inProgressSession == null && it.history.size == 1
    }
    assertNull(afterSubmit.inProgressSession)
    assertEquals(1, afterSubmit.history.size)
    assertEquals(40, afterSubmit.history.first().percentage)

    // Retake resets selections
    resumedVm.retakeLastQuiz()
    assertEquals(QuizZoneStage.ACTIVE, resumedVm.uiState.value.stage)
    assertTrue(resumedVm.uiState.value.selectedAnswers.isEmpty())
    assertEquals(0, resumedVm.uiState.value.currentIndex)
  }

  @Test
  fun countdownTimerAutoSubmitsWhenRemainingSecondsReachesZero() {
    val vm = QuizZoneViewModel(
      repository = QuizZoneRepository(),
      store = null,
      random = Random(12),
      timerTickMillis = 60_000L
    )
    vm.openCategoryConfig(QuizZoneCategory.PYTHON)
    vm.selectDifficultyFilter(QuizZoneDifficulty.EASY)
    vm.selectRequestedCount(5)
    vm.startConfiguredQuiz()

    val q0 = vm.uiState.value.activeQuestions[0]
    vm.selectOption(q0.correctIndex)

    val initialRemaining = vm.uiState.value.remainingSeconds
    repeat(initialRemaining) {
      vm.tickOneSecond()
    }

    assertEquals(QuizZoneStage.RESULT, vm.uiState.value.stage)
    assertTrue(vm.uiState.value.latestResult!!.timedOut)
    assertEquals(1, vm.uiState.value.latestResult!!.correctAnswers)
  }

  @Test
  fun quizZoneEndToEndUiFlowCoversSelectionNavigationConfirmationResultsReviewAndRetake() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val store = QuizZoneStore(context)
    clearStoreOnIo(store)

    val vm = createManagedVm(
      key = "e2e_quiz_vm",
      repository = QuizZoneRepository(),
      store = store,
      random = Random(3),
      timerTickMillis = 60_000L
    )
    var recordedResult: QuizZoneResultRecord? = null

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        QuizZoneScreen(
          onNavigateBack = {},
          onRecordResult = { recordedResult = it },
          quizZoneViewModel = vm
        )
      }
    }

    // Hub renders all 16 categories (test search + card click for SQL)
    composeTestRule.onNodeWithTag("quiz_zone_summary_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quiz_zone_search_input").performTextInput("SQL")
    composeTestRule.onNodeWithTag("quiz_zone_categories_list")
      .performScrollToNode(hasTestTag("quiz_zone_category_card_sql"))
    composeTestRule.onNodeWithTag("quiz_zone_category_card_sql").performClick()

    // Config screen: choose Easy difficulty and 5 questions, start quiz
    composeTestRule.onNodeWithTag("quiz_zone_config_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quiz_zone_diff_easy").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("quiz_zone_count_5").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("quiz_zone_start_button").performScrollTo().performClick()

    // Active quiz: Q1 displayed, Prev disabled on Q1, select Option A, click Next -> Q2, click Prev -> Q1
    composeTestRule.onNodeWithTag("quiz_zone_question_number").assertTextContains("Question 1 of 5")
    composeTestRule.onNodeWithTag("quiz_zone_timer_text").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quiz_zone_option_0").performClick()
    composeTestRule.onNodeWithTag("quiz_zone_next_button").performClick()
    composeTestRule.onNodeWithTag("quiz_zone_question_number").assertTextContains("Question 2 of 5")
    composeTestRule.onNodeWithTag("quiz_zone_option_1").performClick()
    composeTestRule.onNodeWithTag("quiz_zone_prev_button").performClick()
    composeTestRule.onNodeWithTag("quiz_zone_question_number").assertTextContains("Question 1 of 5")

    // Submit Quiz requires confirmation dialog
    composeTestRule.onNodeWithTag("quiz_zone_submit_button").performClick()
    composeTestRule.onNodeWithTag("quiz_zone_submit_dialog").assertIsDisplayed()

    // Confirm submission
    composeTestRule.onNodeWithTag("quiz_zone_confirm_submit_button").performClick()

    // Verify Result screen metrics & detailed solutions & Retake button
    composeTestRule.onNodeWithTag("quiz_zone_result_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quiz_zone_result_percentage").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quiz_zone_result_feedback").assertIsDisplayed()
    assertNotNull(recordedResult)
    assertEquals("SQL", recordedResult!!.categoryName)
    assertEquals(5, recordedResult!!.totalQuestions)

    composeTestRule.onNodeWithTag("quiz_zone_result_list")
      .performScrollToNode(hasTestTag("quiz_zone_review_card_1"))
    composeTestRule.onNodeWithTag("quiz_zone_review_card_1").assertIsDisplayed()

    // Retake works cleanly
    composeTestRule.onNodeWithTag("quiz_zone_result_list")
      .performScrollToNode(hasTestTag("quiz_zone_retake_button"))
    composeTestRule.onNodeWithTag("quiz_zone_retake_button").performClick()
    composeTestRule.onNodeWithTag("quiz_zone_question_number").assertTextContains("Question 1 of 5")

    // Back from active saves progress and returns to Hub showing Resume + History tabs
    composeTestRule.onNodeWithTag("quiz_zone_back_button").performClick()
    composeTestRule.onNodeWithTag("quiz_zone_resume_banner").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quiz_zone_tab_${QuizZoneHubTab.HISTORY.name.lowercase()}").performClick()
    composeTestRule.onNodeWithTag("quiz_zone_history_list").assertIsDisplayed()
  }

  @Test
  fun homeScreenLaunchesQuizZoneAndBackReturnsToHome() {
    val pbrainVm = PbrainViewModel()
    composeTestRule.setContent {
      val currentUiState = pbrainVm.uiState.collectAsState().value
      MyApplicationTheme(darkTheme = false) {
        AppNavigation(
          pbrainViewModel = pbrainVm,
          uiState = currentUiState,
          showStartingScreen = false,
          onStartingFinished = {}
        )
      }
    }

    composeTestRule.onNodeWithTag("home_quiz_zone_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_quiz_zone_open_button").performClick()
    composeTestRule.onNodeWithText("PBrain Quiz Zone").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quiz_zone_back_button").performClick()
    composeTestRule.onNodeWithTag("home_content_list").assertIsDisplayed()
  }

  @Test
  fun emptyTopicDifficultyFilterBlocksStartAndAllowsResetWithoutFallback() {
    val vm = QuizZoneViewModel(
      repository = QuizZoneRepository(),
      store = null,
      random = Random(5),
      timerTickMillis = 60_000L
    )

    // Verified empty combination in bank: CPP -> Value Categories & Semantics -> EASY has 0 questions
    vm.openCategoryConfig(QuizZoneCategory.CPP)
    vm.selectTopicFilter("Value Categories & Semantics")
    vm.selectDifficultyFilter(QuizZoneDifficulty.EASY)

    assertEquals(0, vm.uiState.value.availableMatchingCount)
    assertEquals(0, vm.uiState.value.requestedCount)

    vm.startConfiguredQuiz()
    assertEquals(QuizZoneStage.CONFIG, vm.uiState.value.stage)
    assertTrue(vm.uiState.value.activeQuestions.isEmpty())
    assertNotNull(vm.uiState.value.statusMessage)

    // Reset restores valid matching count and clears warning
    vm.resetConfigFilters()
    assertTrue(vm.uiState.value.availableMatchingCount >= 30)
    assertEquals(10, vm.uiState.value.requestedCount)
    assertNull(vm.uiState.value.statusMessage)
  }

  @Test
  fun duplicateSubmitIsIgnoredHistoryRetakeSyncsFiltersAndOutOfRangeAnswerCountsSkipped() {
    val repo = QuizZoneRepository()
    var listenerCount = 0
    val vm = QuizZoneViewModel(
      repository = repo,
      store = null,
      random = Random(9),
      timerTickMillis = 60_000L
    )
    vm.setOnQuizCompletedListener { listenerCount++ }

    // Run a JavaScript HARD 5-question quiz
    vm.openCategoryConfig(QuizZoneCategory.JAVASCRIPT)
    vm.selectDifficultyFilter(QuizZoneDifficulty.HARD)
    vm.selectRequestedCount(5)
    vm.startConfiguredQuiz()
    val jsRecordQuestions = vm.uiState.value.activeQuestions
    assertEquals(5, jsRecordQuestions.size)
    assertTrue(jsRecordQuestions.all { it.category == QuizZoneCategory.JAVASCRIPT && it.difficulty == QuizZoneDifficulty.HARD })

    vm.selectOption(jsRecordQuestions[0].correctIndex)
    // Out-of-range index must be ignored
    vm.nextQuestion()
    vm.selectOption(99)
    assertFalse(vm.uiState.value.selectedAnswers.containsKey(jsRecordQuestions[1].id))

    // Double submit + timeout call must only grade and record once
    vm.confirmSubmitQuiz(timedOut = false)
    vm.confirmSubmitQuiz(timedOut = true)
    assertEquals(1, listenerCount)
    assertEquals(1, vm.uiState.value.history.size)
    val jsResult = vm.uiState.value.latestResult!!
    assertEquals(1, jsResult.correctAnswers)
    assertEquals(0, jsResult.incorrectAnswers)
    assertEquals(4, jsResult.unansweredCount)
    assertEquals(20, jsResult.percentage)

    // Switch to another category/topic filter, then open JS history record and Retake
    vm.openCategoryConfig(QuizZoneCategory.SQL)
    vm.selectTopicFilter("Queries & Filtering")
    vm.selectDifficultyFilter(QuizZoneDifficulty.EASY)

    vm.openHistoryResultReview(jsResult)
    assertEquals(QuizZoneCategory.JAVASCRIPT, vm.uiState.value.selectedCategory)
    assertEquals(QuizZoneDifficulty.HARD, vm.uiState.value.selectedDifficulty)
    assertEquals(5, vm.uiState.value.requestedCount)

    vm.retakeLastQuiz()
    assertEquals(QuizZoneStage.ACTIVE, vm.uiState.value.stage)
    assertEquals(5, vm.uiState.value.activeQuestions.size)
    assertTrue(vm.uiState.value.activeQuestions.all { it.category == QuizZoneCategory.JAVASCRIPT && it.difficulty == QuizZoneDifficulty.HARD })

    // Verify repository treats corrupted out-of-range answer indices as unanswered
    val eval = repo.evaluateQuiz(
      sessionId = "s_oor",
      category = QuizZoneCategory.JAVASCRIPT,
      topicFilter = QuizZoneRepository.TOPIC_ALL,
      difficultyFilter = QuizZoneDifficulty.HARD,
      questions = jsRecordQuestions.take(2),
      selectedAnswers = mapOf(jsRecordQuestions[0].id to -1, jsRecordQuestions[1].id to 7),
      timeTakenSeconds = 10,
      timedOut = false
    )
    assertEquals(0, eval.correctAnswers)
    assertEquals(0, eval.incorrectAnswers)
    assertEquals(2, eval.unansweredCount)
  }

  @Test
  fun lifecyclePauseAndResumePreservesSessionAndPreventsDuplicateTimersAndSubmits() {
    var listenerCalls = 0
    val vm = createManagedVm(
      key = "lifecycle_vm",
      repository = QuizZoneRepository(),
      store = null,
      random = Random(17),
      timerTickMillis = 60_000L
    )
    vm.setOnQuizCompletedListener { listenerCalls++ }

    vm.openCategoryConfig(QuizZoneCategory.PYTHON)
    vm.selectDifficultyFilter(QuizZoneDifficulty.EASY)
    vm.selectRequestedCount(5)
    vm.startConfiguredQuiz()

    val q0 = vm.uiState.value.activeQuestions[0]
    vm.selectOption(q0.correctIndex)
    vm.nextQuestion()
    val remainingBeforePause = vm.uiState.value.remainingSeconds
    assertEquals(1, vm.uiState.value.currentIndex)

    // Background pause saves snapshot and stops countdown
    vm.pauseCountdownForLifecycle()
    assertEquals(QuizZoneStage.ACTIVE, vm.uiState.value.stage)
    assertEquals(remainingBeforePause, vm.uiState.value.remainingSeconds)
    assertEquals(q0.correctIndex, vm.uiState.value.selectedAnswers[q0.id])
    assertEquals(1, vm.uiState.value.currentIndex)
    assertNotNull(vm.uiState.value.savedInProgressSession)

    // Returning to foreground resumes cleanly (idempotent if called multiple times)
    vm.resumeCountdownForLifecycle()
    vm.resumeCountdownForLifecycle()
    assertEquals(QuizZoneStage.ACTIVE, vm.uiState.value.stage)
    assertEquals(remainingBeforePause, vm.uiState.value.remainingSeconds)
    assertEquals(q0.correctIndex, vm.uiState.value.selectedAnswers[q0.id])
    assertEquals(1, vm.uiState.value.currentIndex)

    // Confirm dialog pauses timer across background/foreground and resumes on dismiss
    vm.requestSubmitConfirmation()
    vm.pauseCountdownForLifecycle()
    vm.resumeCountdownForLifecycle()
    assertTrue(vm.uiState.value.showSubmitConfirmDialog)
    vm.tickOneSecond()
    assertEquals(remainingBeforePause, vm.uiState.value.remainingSeconds)

    vm.dismissSubmitConfirmation()
    assertFalse(vm.uiState.value.showSubmitConfirmDialog)
    vm.tickOneSecond()
    assertEquals(remainingBeforePause - 1, vm.uiState.value.remainingSeconds)

    // Navigating back to Hub pauses and saves, resuming restores exact session
    assertTrue(vm.handleBackAction())
    assertEquals(QuizZoneStage.HUB, vm.uiState.value.stage)
    vm.resumeSavedQuiz()
    assertEquals(QuizZoneStage.ACTIVE, vm.uiState.value.stage)
    assertEquals(remainingBeforePause - 1, vm.uiState.value.remainingSeconds)
    assertEquals(q0.correctIndex, vm.uiState.value.selectedAnswers[q0.id])
    assertEquals(1, vm.uiState.value.currentIndex)

    // Drive real QuizZoneScreen LifecycleEventObserver through ON_PAUSE -> ON_STOP -> ON_RESUME
    val fakeOwner = object : LifecycleOwner {
      val registry = LifecycleRegistry(this)
      override val lifecycle: Lifecycle get() = registry
    }
    composeTestRule.runOnIdle { fakeOwner.registry.currentState = Lifecycle.State.RESUMED }
    composeTestRule.setContent {
      CompositionLocalProvider(LocalLifecycleOwner provides fakeOwner) {
        MyApplicationTheme(darkTheme = false) {
          QuizZoneScreen(
            onNavigateBack = {},
            onRecordResult = { listenerCalls++ },
            quizZoneViewModel = vm
          )
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.runOnIdle {
      fakeOwner.registry.handleLifecycleEvent(Lifecycle.Event.ON_PAUSE)
      fakeOwner.registry.handleLifecycleEvent(Lifecycle.Event.ON_STOP)
    }
    assertEquals(QuizZoneStage.ACTIVE, vm.uiState.value.stage)
    assertEquals(remainingBeforePause - 1, vm.uiState.value.remainingSeconds)
    assertEquals(q0.correctIndex, vm.uiState.value.selectedAnswers[q0.id])

    composeTestRule.runOnIdle {
      fakeOwner.registry.handleLifecycleEvent(Lifecycle.Event.ON_START)
      fakeOwner.registry.handleLifecycleEvent(Lifecycle.Event.ON_RESUME)
    }
    assertEquals(QuizZoneStage.ACTIVE, vm.uiState.value.stage)
    assertEquals(remainingBeforePause - 1, vm.uiState.value.remainingSeconds)
    assertEquals(q0.correctIndex, vm.uiState.value.selectedAnswers[q0.id])

    // Duplicate submits after final submit are ignored
    vm.confirmSubmitQuiz(timedOut = false)
    vm.confirmSubmitQuiz(timedOut = true)
    assertEquals(1, listenerCalls)
  }

  @Test
  fun immediateFeedbackShowsCorrectOrSolutionLocksAnswerAndAvoidsRepeats() {
    val vm = createManagedVm(
      key = "feedback_anti_repeat_vm",
      repository = QuizZoneRepository(),
      store = null,
      random = Random(23),
      timerTickMillis = 60_000L
    )

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        QuizZoneScreen(
          onNavigateBack = {},
          onRecordResult = {},
          quizZoneViewModel = vm
        )
      }
    }

    // Start a 10-question Cyber Security quiz (strict course isolation)
    vm.openCategoryConfig(QuizZoneCategory.CYBER_SECURITY)
    vm.selectRequestedCount(10)
    vm.startConfiguredQuiz()
    composeTestRule.waitForIdle()

    val firstBatch = vm.uiState.value.activeQuestions
    assertEquals(10, firstBatch.size)
    assertTrue(firstBatch.all { it.category == QuizZoneCategory.CYBER_SECURITY })
    val firstIds = firstBatch.map { it.id }.toSet()
    assertEquals(10, firstIds.size)

    // Q1: choose CORRECT option -> feedback displays "Correct Answer" and locks answer
    val q0 = firstBatch[0]
    composeTestRule.onNodeWithTag("quiz_zone_option_${q0.correctIndex}").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("quiz_zone_feedback_title").performScrollTo().assertTextContains("Correct Answer")

    val altIdx = (q0.correctIndex + 1) % 4
    vm.selectOption(altIdx)
    assertEquals(q0.correctIndex, vm.uiState.value.selectedAnswers[q0.id])

    // Q2: choose WRONG option -> feedback displays "Incorrect", "Correct Answer:", and "Explanation:"
    composeTestRule.onNodeWithTag("quiz_zone_next_button").performClick()
    val q1 = firstBatch[1]
    val wrongIdx = (q1.correctIndex + 1) % 4
    composeTestRule.onNodeWithTag("quiz_zone_option_$wrongIdx").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("quiz_zone_feedback_title").performScrollTo().assertTextContains("Incorrect")
    composeTestRule.onNodeWithTag("quiz_zone_feedback_correct_answer").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("quiz_zone_feedback_explanation").performScrollTo().assertIsDisplayed()

    // Submit and verify totals/correct/wrong/score
    vm.confirmSubmitQuiz(timedOut = false)
    val res = vm.uiState.value.latestResult!!
    assertEquals(10, res.totalQuestions)
    assertEquals(1, res.correctAnswers)
    assertEquals(1, res.incorrectAnswers)
    assertEquals(8, res.unansweredCount)
    assertEquals(1, res.score)

    // Retake must prioritize unseen questions from Cyber Security pool (zero overlap with first 10)
    vm.retakeLastQuiz()
    val secondBatch = vm.uiState.value.activeQuestions
    assertEquals(10, secondBatch.size)
    assertTrue(secondBatch.all { it.category == QuizZoneCategory.CYBER_SECURITY })
    val overlap = firstIds.intersect(secondBatch.map { it.id }.toSet())
    assertTrue("Expected zero repeated questions on consecutive attempt, overlap=$overlap", overlap.isEmpty())
  }
}
