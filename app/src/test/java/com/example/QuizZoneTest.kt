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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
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

  @Before
  fun setUp() {
    Dispatchers.setMain(mainDispatcher)
    MasteryProgressTracker.resetInMemoryForTest()
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    runBlocking {
      QuizZoneStore(context).clearAll()
    }
  }

  @Test
  fun all16RequiredCategoriesExistWithAtLeast30UniqueAccurateQuestionsEach() {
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
      "Computer Fundamentals"
    )
    val actualNames = QuizZoneCategory.entries.map { it.displayName }.toSet()
    assertEquals(16, QuizZoneCategory.entries.size)
    assertEquals(expectedNames, actualNames)

    val repo = QuizZoneRepository()
    val all = repo.allQuestions()
    assertTrue("Expected at least 480 total questions, got ${all.size}", all.size >= 480)

    // No duplicate IDs or duplicate question texts across the entire bank
    assertEquals("Duplicate question IDs found", all.size, all.map { it.id }.toSet().size)
    assertEquals(
      "Duplicate question prompts found",
      all.size,
      all.map { it.questionText.trim().lowercase() }.toSet().size
    )

    QuizZoneCategory.entries.forEach { category ->
      val catQuestions = repo.questionsForCategory(category)
      assertTrue(
        "Category ${category.displayName} must have >= 30 questions, found ${catQuestions.size}",
        catQuestions.size >= 30
      )
      assertEquals(
        "Category ${category.displayName} must have Easy questions",
        10,
        catQuestions.count { it.difficulty == QuizZoneDifficulty.EASY }
      )
      assertEquals(
        "Category ${category.displayName} must have Medium questions",
        10,
        catQuestions.count { it.difficulty == QuizZoneDifficulty.MEDIUM }
      )
      assertEquals(
        "Category ${category.displayName} must have Hard questions",
        10,
        catQuestions.count { it.difficulty == QuizZoneDifficulty.HARD }
      )

      catQuestions.forEach { q ->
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
    runBlocking { store.clearAll() }

    val vm = QuizZoneViewModel(
      repository = QuizZoneRepository(),
      store = store,
      random = Random(7),
      timerTickMillis = 60_000L
    )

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
    val persistedMid = runBlocking { store.readSnapshot() }
    assertNotNull(persistedMid.inProgressSession)
    assertEquals(3, persistedMid.inProgressSession!!.selectedAnswers.size)

    val resumedVm = QuizZoneViewModel(
      repository = QuizZoneRepository(),
      store = store,
      random = Random(7),
      timerTickMillis = 60_000L
    )
    runBlocking {
      // Wait briefly if needed for initial collection
      store.stateFlow.first()
    }
    resumedVm.resumeSavedQuiz()
    assertEquals(QuizZoneStage.ACTIVE, resumedVm.uiState.value.stage)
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

    val afterSubmit = runBlocking { store.readSnapshot() }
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
    runBlocking { store.clearAll() }

    val vm = QuizZoneViewModel(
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
    composeTestRule.onNodeWithTag("quiz_zone_category_card_sql").performClick()

    // Config screen: choose Easy difficulty and 5 questions, start quiz
    composeTestRule.onNodeWithTag("quiz_zone_config_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quiz_zone_diff_easy").performClick()
    composeTestRule.onNodeWithTag("quiz_zone_count_5").performClick()
    composeTestRule.onNodeWithTag("quiz_zone_start_button").performClick()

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
}
