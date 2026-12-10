package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.mindfresh.MindFreshDataStore
import com.example.data.mindfresh.MindFreshRepository
import com.example.model.MindFreshCategory
import com.example.model.MindFreshDifficulty
import com.example.model.MindFreshProgressData
import com.example.model.Screen
import com.example.ui.screens.MindFreshScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MindFreshViewMode
import com.example.ui.viewmodel.MindFreshViewModel
import com.example.ui.viewmodel.PbrainViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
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

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MindFreshModuleTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private val testDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
    MindFreshRepository.clearCacheForTest()
  }

  @After
  fun tearDown() {
    MindFreshRepository.clearCacheForTest()
    Dispatchers.resetMain()
  }

  @Test
  fun `all 15 mind fresh categories contain at least 100 unique non-duplicate questions and LRU cache caps memory`() {
    assertEquals(15, MindFreshCategory.entries.size)

    MindFreshCategory.entries.forEach { category ->
      val pool = MindFreshRepository.questionsFor(category)
      assertTrue(
        "Category ${category.title} expected >= 100 questions, got ${pool.size}",
        pool.size >= 100
      )

      val uniquePrompts = pool.map { it.prompt.trim().lowercase() }.toSet()
      assertTrue(
        "Category ${category.title} has duplicate prompts: ${uniquePrompts.size} unique out of ${pool.size}",
        uniquePrompts.size >= 100 && uniquePrompts.size == pool.size
      )

      val uniqueIds = pool.map { it.id }.toSet()
      assertEquals("Duplicate IDs in ${category.title}", pool.size, uniqueIds.size)

      MindFreshDifficulty.entries.forEach { diff ->
        assertTrue(
          "Category ${category.title} missing difficulty $diff",
          pool.any { it.difficulty == diff }
        )
      }

      pool.forEach { q ->
        assertEquals("Question ${q.id} options size != 4", 4, q.options.size)
        assertEquals("Question ${q.id} has duplicate options: ${q.options}", 4, q.options.toSet().size)
        assertTrue("Question ${q.id} invalid correctIndex", q.correctIndex in 0..3)
        assertTrue("Question ${q.id} blank explanation", q.explanation.isNotBlank())
        assertFalse("Question ${q.id} should not mention SQL", q.prompt.contains("SQL", ignoreCase = true))
      }
    }

    // Memory optimization: LRU cache evicts older banks above 4 categories
    assertTrue(
      "Expected bounded LRU cache <= 4 categories, was ${MindFreshRepository.cachedCategoryCountForTest()}",
      MindFreshRepository.cachedCategoryCountForTest() <= 4
    )
  }

  @Test
  fun `buildChallengeSet randomizes questions and prioritizes unseen items before repeating`() {
    val pool = MindFreshRepository.questionsFor(MindFreshCategory.LOGIC_PUZZLES)
    val firstBatch = MindFreshRepository.buildChallengeSet(
      category = MindFreshCategory.LOGIC_PUZZLES,
      difficulty = MindFreshDifficulty.EASY,
      seenQuestionIds = emptySet(),
      count = 10
    )
    assertEquals(10, firstBatch.size)

    val seenSet = firstBatch.map { it.id }.toSet()
    val secondBatch = MindFreshRepository.buildChallengeSet(
      category = MindFreshCategory.LOGIC_PUZZLES,
      difficulty = MindFreshDifficulty.EASY,
      seenQuestionIds = seenSet,
      count = 10
    )
    assertEquals(10, secondBatch.size)
    assertTrue(
      "Second batch repeated seen questions unnecessarily despite ${pool.size} total questions",
      secondBatch.none { it.id in seenSet }
    )
  }

  @Test
  fun `lazy category opening, pagination batches, duplicate request guard, and error retry never freeze`() =
    runBlocking {
      val app = ApplicationProvider.getApplicationContext<Application>()
      var loaderCalls = 0
      var shouldFail = true
      val gate = CompletableDeferred<Unit>()

      val vm = MindFreshViewModel(
        application = app,
        dataStore = null,
        enableAutoTimer = false,
        previewLoader = { cat, diff, page, size ->
          loaderCalls++
          if (shouldFail) {
            gate.await()
            throw IllegalStateException("Simulated transient batch error")
          }
          MindFreshRepository.loadPreviewBatchAsync(cat, diff, page, size)
        }
      )

      // Opening same category twice while active deduplicates into 1 call
      vm.openCategory(MindFreshCategory.NUMBER_PUZZLES, pageIndex = 0)
      vm.openCategory(MindFreshCategory.NUMBER_PUZZLES, pageIndex = 0)
      assertTrue(vm.uiState.value.isCategoryLoading)
      assertEquals(1, loaderCalls)

      // Complete error -> verifies clean error banner state without crash
      gate.complete(Unit)
      delay(50L)
      assertFalse(vm.uiState.value.isCategoryLoading)
      assertNotNull(vm.uiState.value.errorMessage)

      // Retry succeeds and loads paginated 5-item batch 0, then page 1
      shouldFail = false
      vm.retryCategoryLoad()
      delay(80L)
      assertNull(vm.uiState.value.errorMessage)
      assertEquals(5, vm.uiState.value.previewBatch.size)
      assertEquals(0, vm.uiState.value.previewPageIndex)
      assertTrue(vm.uiState.value.hasNextPreviewPage)

      vm.loadPreviewPage(1)
      delay(80L)
      assertEquals(1, vm.uiState.value.previewPageIndex)
      assertEquals(5, vm.uiState.value.previewBatch.size)
      assertTrue(vm.uiState.value.hasPreviousPreviewPage)
    }

  @Test
  fun `viewmodel timer countdown, answer scoring, daily bonus, and category persistence work accurately`() =
    runBlocking(Dispatchers.IO) {
      val app = ApplicationProvider.getApplicationContext<Application>()
      val store = MindFreshDataStore(app)
      store.saveProgress(MindFreshProgressData())

      val vm = MindFreshViewModel(
        application = app,
        dataStore = store,
        enableAutoTimer = false
      )

      vm.openCategory(MindFreshCategory.DAILY_BRAIN_CHALLENGE)
      delay(60L)
      vm.selectDifficulty(MindFreshDifficulty.HARD)
      delay(60L)
      vm.startChallenge(
        category = MindFreshCategory.DAILY_BRAIN_CHALLENGE,
        difficulty = MindFreshDifficulty.HARD,
        questionCount = 3
      )
      delay(80L)

      val startSecs = vm.remainingSecondsFlow.value
      assertEquals(MindFreshDifficulty.HARD.secondsPerChallenge, startSecs)

      vm.tickSecondForTest()
      assertEquals(startSecs - 1, vm.remainingSecondsFlow.value)

      // Answer Q1 right, Q2 wrong, Q3 right
      val q1 = vm.uiState.value.challengeQuestions[0]
      vm.selectOption(q1.correctIndex)
      vm.submitAnswer()
      assertEquals(1, vm.uiState.value.sessionCorrectCount)
      assertEquals(MindFreshDifficulty.HARD.pointsMultiplier, vm.uiState.value.sessionPointsEarned)

      vm.nextQuestionOrFinish()
      val q2 = vm.uiState.value.challengeQuestions[1]
      val wrongIdx = (q2.correctIndex + 1) % 4
      vm.selectOption(wrongIdx)
      vm.submitAnswer()
      assertEquals(1, vm.uiState.value.sessionCorrectCount)

      vm.nextQuestionOrFinish()
      val q3 = vm.uiState.value.challengeQuestions[2]
      vm.selectOption(q3.correctIndex)
      vm.submitAnswer()
      assertEquals(2, vm.uiState.value.sessionCorrectCount)

      // Finishing awards speed bonus (15) + daily bonus (25)
      vm.nextQuestionOrFinish()
      val state = vm.uiState.value
      assertEquals(MindFreshViewMode.SUMMARY, state.viewMode)
      assertEquals(66, state.lastSessionSummary?.scorePercent)
      // 2 * 25 + 15 speed bonus + 25 daily bonus = 90 points
      assertEquals(90, state.progress.totalPoints)
      assertEquals(1, state.progress.completedChallenges)
      assertEquals(1, state.progress.dailyStreak)
      assertEquals(66, state.progress.overallBestScorePercent)

      val dailyStat = state.progress.categoryStats[MindFreshCategory.DAILY_BRAIN_CHALLENGE.name]
      assertEquals(1, dailyStat?.challengesCompleted)
      assertEquals(3, dailyStat?.attemptedCount)
      assertEquals(2, dailyStat?.correctCount)
    }

  @Test
  fun `opening mind fresh hub loads zero question banks, paginates cleanly, runs challenge, and navigates back to home`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val pbrainVm = PbrainViewModel()
    pbrainVm.attachContext(app)
    pbrainVm.navigateTo(Screen.MindFresh())

    val mfVm = MindFreshViewModel(
      application = app,
      dataStore = null,
      enableAutoTimer = false
    )

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        MindFreshScreen(
          viewModel = pbrainVm,
          uiState = pbrainVm.uiState.value,
          mindFreshViewModel = mfVm
        )
      }
    }
    composeTestRule.waitForIdle()

    // Zero question banks generated just from opening the Mind Fresh Hub
    assertEquals(0, MindFreshRepository.cachedCategoryCountForTest())
    composeTestRule.onNodeWithTag("mindfresh_daily_banner").assertIsDisplayed()

    // Scroll smoothly to category #15 (Visual Puzzles) and verify Hub renders
    composeTestRule.onNodeWithTag("mind_fresh_screen_list")
      .performScrollToNode(hasTestTag("mindfresh_cat_visual_puzzles"))
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("mindfresh_cat_visual_puzzles").assertIsDisplayed()

    // Open Visual Puzzles -> only 1 category generated + paginated preview batch loads
    composeTestRule.onNodeWithTag("mindfresh_cat_visual_puzzles").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.waitUntil(timeoutMillis = 3_000L) {
      !mfVm.uiState.value.isCategoryLoading && mfVm.uiState.value.previewBatch.isNotEmpty()
    }
    assertEquals(1, MindFreshRepository.cachedCategoryCountForTest())
    composeTestRule.onNodeWithTag("mindfresh_page_indicator").assertTextContains("Page 1 of")

    // Paginate to Next Batch
    composeTestRule.onNodeWithTag("mindfresh_page_next_btn").performClick()
    composeTestRule.waitUntil(timeoutMillis = 3_000L) {
      !mfVm.uiState.value.isCategoryLoading && mfVm.uiState.value.previewPageIndex == 1
    }
    composeTestRule.onNodeWithTag("mindfresh_page_indicator").assertTextContains("Page 2 of")

    // Start Challenge -> Answer Q1 -> Verify feedback & points
    composeTestRule.onNodeWithTag("mindfresh_start_challenge_btn").assertIsDisplayed().performClick()
    composeTestRule.waitUntil(timeoutMillis = 3_000L) {
      mfVm.uiState.value.viewMode == MindFreshViewMode.ACTIVE_CHALLENGE
    }
    composeTestRule.waitForIdle()

    val firstQ = mfVm.uiState.value.challengeQuestions.first()
    composeTestRule.onNodeWithTag("mindfresh_timer_text").assertIsDisplayed()
    composeTestRule.onNodeWithTag("mindfresh_option_${firstQ.correctIndex}").performClick()
    composeTestRule.onNodeWithTag("mindfresh_submit_answer_btn").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("mindfresh_answer_feedback").assertIsDisplayed()
    composeTestRule.onNodeWithTag("mindfresh_session_points").assertTextContains("+15")

    // Navigate back: Arena -> Hub -> Home
    composeTestRule.onNodeWithTag("mind_fresh_back_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(MindFreshViewMode.CATEGORY_HUB, mfVm.uiState.value.viewMode)

    composeTestRule.onNodeWithTag("mind_fresh_back_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(Screen.Home, pbrainVm.uiState.value.currentScreen)
  }

  @Test
  fun `mind fresh screen opens cleanly with default viewModel factory and AndroidViewModelFactory without crashing`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val reflectedVm = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(app)
      .create(MindFreshViewModel::class.java)
    assertNotNull(reflectedVm)

    val pbrainVm = PbrainViewModel()
    pbrainVm.attachContext(app)
    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        MindFreshScreen(
          viewModel = pbrainVm,
          uiState = pbrainVm.uiState.value
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("mindfresh_daily_banner").assertIsDisplayed()
  }
}
