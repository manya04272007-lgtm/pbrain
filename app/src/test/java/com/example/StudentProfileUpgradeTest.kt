package com.example

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.PbrainActivityTracker
import com.example.data.PbrainProfileDataStore
import com.example.model.CompilerLanguage
import com.example.model.PbrainActivityTelemetry
import com.example.model.Screen
import com.example.network.CodeExecutionResult
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.resolveProfileDisplayStats
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.LearningProgressUiState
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
class StudentProfileUpgradeTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private val testDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
    PbrainActivityTracker.resetInMemoryForTest()
  }

  @After
  fun tearDown() {
    PbrainActivityTracker.resetInMemoryForTest()
    Dispatchers.resetMain()
  }

  private fun scrollProfileTo(tag: String) {
    composeTestRule.onNodeWithTag("profile_scroll_list").performScrollToNode(hasTestTag(tag))
    composeTestRule.waitForIdle()
  }

  @Test
  fun `sample stats never persist into telemetry and seamlessly switch to Live Synced on real activity`() {
    val emptySample = resolveProfileDisplayStats(
      telemetry = PbrainActivityTelemetry(),
      quizAverageScore = 0,
      completedCoursesCount = 0
    )
    assertTrue(emptySample.isSamplePreview)
    assertEquals(18, emptySample.programsExecuted)
    assertEquals(16, emptySample.successfulPrograms)
    assertEquals(2, emptySample.failedPrograms)
    assertEquals("4h 20m", emptySample.practiceTimeLabel)

    val live = resolveProfileDisplayStats(
      telemetry = PbrainActivityTelemetry(
        totalProgramsExecuted = 3,
        successfulPrograms = 2,
        failedPrograms = 1,
        totalPracticeSeconds = 95L
      ),
      quizAverageScore = 90,
      completedCoursesCount = 1
    )
    assertFalse(live.isSamplePreview)
    assertEquals(3, live.programsExecuted)
    assertEquals(2, live.successfulPrograms)
    assertEquals(1, live.failedPrograms)
  }

  @Test
  fun `profile displays Sample Preview stats, Completed Courses, and preserves all settings`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val store = PbrainProfileDataStore(app)
    val vm = runBlocking(Dispatchers.IO) {
      PbrainActivityTracker.bindStore(store)
      PbrainActivityTracker.resetAllStatistics()
      store.saveAuthState(isLoggedIn = true, name = "Pbrain Student", email = "student@pbrain.edu")
      PbrainViewModel().also {
        it.attachContext(app)
        delay(200L)
      }
    }

    composeTestRule.setContent {
      val state by vm.uiState.collectAsStateWithLifecycle()
      MyApplicationTheme {
        ProfileScreen(
          viewModel = vm,
          uiState = state,
          progressUiState = LearningProgressUiState(isLoading = false, completedCourseIds = emptySet())
        )
      }
    }
    composeTestRule.waitForIdle()

    // Underlying telemetry remains untouched 0 (never saved sample metrics as real activity)
    assertEquals(0, vm.uiState.value.telemetry.totalProgramsExecuted)
    assertEquals(0L, vm.uiState.value.telemetry.totalPracticeSeconds)

    scrollProfileTo("profile_stats_sample_badge")
    composeTestRule.onNodeWithTag("profile_stats_sample_badge").assertTextContains("Sample Preview")
    composeTestRule.onNodeWithTag("stat_total_executed").assertTextContains("18")

    scrollProfileTo("profile_completed_courses_card")
    composeTestRule.onNodeWithTag("completed_courses_sample_badge").assertTextContains("Sample Preview")
    scrollProfileTo("completed_course_item_lang_python")
    composeTestRule.onNodeWithTag("completed_course_item_lang_python").assertIsDisplayed()

    // All existing profile sections & settings cards remain intact
    scrollProfileTo("language_skills_card")
    composeTestRule.onNodeWithTag("language_skills_card").assertIsDisplayed()
    scrollProfileTo("badges_card")
    composeTestRule.onNodeWithTag("badges_card").assertIsDisplayed()
    scrollProfileTo("recent_activity_card")
    composeTestRule.onNodeWithTag("recent_activity_card").assertIsDisplayed()
    scrollProfileTo("profile_storage_backup_card")
    composeTestRule.onNodeWithTag("profile_storage_backup_card").assertIsDisplayed()

    // Record real execution -> UI immediately switches to Live Synced
    PbrainActivityTracker.recordCodeExecution(
      language = CompilerLanguage.PYTHON,
      sourceCode = "print('live')",
      result = CodeExecutionResult(
        success = true,
        language = CompilerLanguage.PYTHON,
        statusDescription = "Accepted",
        output = "live\n"
      )
    )
    composeTestRule.waitForIdle()

    scrollProfileTo("profile_stats_live_badge")
    composeTestRule.onNodeWithTag("profile_stats_live_badge").assertTextContains("Live Synced")
    scrollProfileTo("stat_total_executed")
    composeTestRule.onNodeWithTag("stat_total_executed").assertTextContains("1")
    assertEquals(0, composeTestRule.onAllNodesWithTag("profile_stats_sample_badge").fetchSemanticsNodes().size)
  }

  @Test
  fun `completed courses card switches to Live Synced and navigates to tapped course`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = runBlocking(Dispatchers.IO) {
      PbrainViewModel().also {
        it.attachContext(app)
        delay(150L)
      }
    }

    composeTestRule.setContent {
      val state by vm.uiState.collectAsStateWithLifecycle()
      MyApplicationTheme {
        ProfileScreen(
          viewModel = vm,
          uiState = state,
          progressUiState = LearningProgressUiState(
            isLoading = false,
            completedCourseIds = setOf("lang_python", "dsa")
          )
        )
      }
    }
    composeTestRule.waitForIdle()

    scrollProfileTo("completed_courses_live_badge")
    composeTestRule.onNodeWithTag("completed_courses_live_badge").assertTextContains("Live Synced")
    assertEquals(0, composeTestRule.onAllNodesWithTag("completed_courses_sample_badge").fetchSemanticsNodes().size)

    scrollProfileTo("completed_course_item_dsa")
    composeTestRule.onNodeWithTag("completed_course_item_dsa").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(vm.uiState.value.currentScreen is Screen.DsaCourse)
  }
}
