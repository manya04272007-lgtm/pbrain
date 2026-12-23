package com.example

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.MasteryProgressDataStore
import com.example.data.MasteryProgressTracker
import com.example.data.MasteryTier
import com.example.data.PbrainActivityTracker
import com.example.model.Screen
import com.example.ui.screens.HomeScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.PbrainViewModel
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
class MasteryProgressTrackerTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private val testDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
    MasteryProgressTracker.resetInMemoryForTest()
    PbrainActivityTracker.resetInMemoryForTest()
  }

  @After
  fun tearDown() {
    MasteryProgressTracker.resetInMemoryForTest()
    PbrainActivityTracker.resetInMemoryForTest()
    Dispatchers.resetMain()
  }

  @Test
  fun `MasteryProgressDataStore persists completed lessons and quiz scores and computes mastery tiers`() =
    runBlocking(Dispatchers.IO) {
      val app = ApplicationProvider.getApplicationContext<Application>()
      val store = MasteryProgressDataStore(app)
      store.clearAll()

      val emptySnap = store.readSnapshot()
      assertEquals(0, emptySnap.completedLessonsCount)
      assertEquals(0, emptySnap.averageQuizScorePercent)
      assertEquals(0, emptySnap.overallMasteryPercent)
      assertEquals(MasteryTier.EXPLORER, emptySnap.masteryTier)

      // Complete 5 of 10 baseline lessons (50% lessons) and score 80% + 100% on two quizzes (90% quiz avg)
      listOf("lang_c", "lang_cpp", "lang_python", "lang_java", "r_programming").forEach { id ->
        store.setLessonCompleted(id, true)
      }
      store.recordQuizScore("PROGRAMMING_MCQS", "Programming MCQs", 80)
      store.recordQuizScore("QUICK_QUIZ", "Quick Quiz", 100)

      // Retake PROGRAMMING_MCQS with lower score; bestScorePercent remains 80, latest updates to 60
      store.recordQuizScore("PROGRAMMING_MCQS", "Programming MCQs", 60)

      // Read from a fresh DataStore wrapper to confirm disk persistence
      val freshStore = MasteryProgressDataStore(app)
      val snap = freshStore.readSnapshot()
      assertEquals(5, snap.completedLessonsCount)
      assertEquals(50, snap.lessonCompletionPercent)
      assertEquals(2, snap.quizzesCompletedCount)
      assertEquals(90, snap.averageQuizScorePercent)
      // Weighted: (50 * 0.5) + (90 * 0.5) = 70% -> Proficient
      assertEquals(70, snap.overallMasteryPercent)
      assertEquals(MasteryTier.PROFICIENT, snap.masteryTier)

      val mcqRec = snap.quizScores["PROGRAMMING_MCQS"]!!
      assertEquals(80, mcqRec.bestScorePercent)
      assertEquals(60, mcqRec.latestScorePercent)
      assertEquals(2, mcqRec.attemptsCount)

      // Toggle one lesson off cleanly
      val toggled = freshStore.toggleLessonCompleted("lang_c")
      assertFalse(toggled)
      assertEquals(4, freshStore.readSnapshot().completedLessonsCount)

      freshStore.clearAll()
    }

  @Test
  fun `PbrainViewModel persists lesson completions and quiz scores across restarts and updates HomeScreen mastery card`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val store = MasteryProgressDataStore(app)
    val reloadedVm = runBlocking(Dispatchers.IO) {
      store.clearAll()

      val vm = PbrainViewModel()
      vm.attachContext(app)
      delay(200L)

      vm.toggleTopicCompleted("lang_python")
      vm.toggleTopicCompleted("lang_c")
      vm.toggleTopicCompleted("machine_learning")
      vm.toggleTopicCompleted("ai")
      vm.recordQuizScore(percentage = 80, quizId = "PROGRAMMING_MCQS", title = "Programming MCQs")
      delay(300L)

      // Simulate restart with fresh ViewModel instance
      MasteryProgressTracker.resetInMemoryForTest()
      val freshVm = PbrainViewModel()
      freshVm.attachContext(app)
      delay(250L)
      freshVm
    }

    val mastery = reloadedVm.uiState.value.masterySummary
    assertEquals(4, mastery.completedLessonsCount)
    assertEquals(80, mastery.averageQuizScorePercent)
    // (40 * 0.5) + (80 * 0.5) = 60% -> Builder
    assertEquals(60, mastery.overallMasteryPercent)
    assertEquals(MasteryTier.BUILDER, mastery.masteryTier)

    composeTestRule.setContent {
      val state by reloadedVm.uiState.collectAsStateWithLifecycle()
      MyApplicationTheme(darkTheme = false) {
        HomeScreen(viewModel = reloadedVm, uiState = state)
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("home_mastery_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_mastery_level_badge", useUnmergedTree = true).assertTextContains("Builder")
    composeTestRule.onNodeWithTag("home_mastery_percent_text", useUnmergedTree = true).assertTextContains("60%")
    composeTestRule.onNodeWithTag("home_mastery_lessons_text", useUnmergedTree = true).assertTextContains("4 Lessons Completed")
    composeTestRule.onNodeWithTag("home_mastery_quiz_text", useUnmergedTree = true).assertTextContains("80% Quiz Avg")

    // Clicking mastery card opens ProgressScreen
    composeTestRule.onNodeWithTag("home_mastery_card").performClick()
    assertEquals(Screen.Progress, reloadedVm.uiState.value.currentScreen)

    // Bottom Your Progress card also reflects synced mastery
    reloadedVm.navigateBack()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("your_progress_card").performScrollTo().assertIsDisplayed()
    assertTrue(reloadedVm.uiState.value.completedTopicIds.contains("lang_python"))

    runBlocking(Dispatchers.IO) {
      store.clearAll()
    }
  }
}
