package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.progressdb.PbrainProgressDatabase
import com.example.data.progressdb.ProgressTargetType
import com.example.data.progressdb.UserProgressRepository
import com.example.model.Screen
import com.example.ui.screens.CareerRoadmapScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.LearningProgressViewModel
import com.example.ui.viewmodel.PbrainViewModel
import java.util.UUID
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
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
class UserProgressRoomTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private lateinit var database: PbrainProgressDatabase
  private lateinit var repository: UserProgressRepository
  private lateinit var viewModelStore: ViewModelStore
  private lateinit var roomExecutor: ExecutorService
  private val testDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
    viewModelStore = ViewModelStore()
    roomExecutor = Executors.newSingleThreadExecutor()
    val context = ApplicationProvider.getApplicationContext<Context>()
    database = Room.inMemoryDatabaseBuilder(context, PbrainProgressDatabase::class.java)
      .allowMainThreadQueries()
      .setQueryExecutor(roomExecutor)
      .setTransactionExecutor(roomExecutor)
      .build()
    repository = UserProgressRepository(database.progressDao())
  }

  @After
  fun tearDown() {
    viewModelStore.clear()
    roomExecutor.shutdown()
    roomExecutor.awaitTermination(2, TimeUnit.SECONDS)
    database.close()
    Dispatchers.resetMain()
  }

  private fun createProgressViewModel(): LearningProgressViewModel {
    val provider = ViewModelProvider(
      viewModelStore,
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return LearningProgressViewModel(repository) as T
        }
      }
    )
    return provider["progress_vm_${UUID.randomUUID()}", LearningProgressViewModel::class.java]
  }

  @Test
  fun `seed populates initial defaults once and respects user unchecking without re-seeding`() =
    runBlocking(Dispatchers.IO) {
      repository.ensureSeeded()
      val initial = withTimeout(3000) {
        repository.completedTopicsFlow.first { it.isNotEmpty() }
      }
      assertTrue(initial.any { it.itemId == "fs_html_css" })
      assertTrue(initial.any { it.itemId == "ai_python_core" })
      assertTrue(initial.any { it.itemId == "lang_python" })

      // User unchecks fs_html_css
      val newState = repository.toggleRoadmapMilestoneCompleted(
        pathId = "full_stack",
        milestoneId = "fs_html_css",
        milestoneTitle = "Semantic HTML5 & Modern CSS Grid/Flexbox"
      )
      assertFalse(newState)

      // Calling ensureSeeded again must NOT re-add unchecked starter milestone
      repository.ensureSeeded()
      val afterSecondSeed = withTimeout(3000) {
        repository.completedTopicsFlow.first { list -> list.none { it.itemId == "fs_html_css" } }
      }
      assertFalse(afterSecondSeed.any { it.itemId == "fs_html_css" })
    }

  @Test
  fun `LearningProgressViewModel computes accurate percentage per learning path and persists across VM instances`() =
    runBlocking(Dispatchers.IO) {
      val vm1 = createProgressViewModel()
      val initialState = withTimeout(3000) {
        vm1.uiState.first { !it.isLoading && it.pathProgressList.isNotEmpty() }
      }

      // Initial starter completions: full_stack = 1/5 (20%), ai_engineer = 1/5 (20%), systems_dsa = 0/4 (0%), data_scientist = 0/2 (0%)
      assertEquals(20, initialState.progressForPath("full_stack")?.progressPercent)
      assertEquals(20, initialState.progressForPath("ai_engineer")?.progressPercent)
      assertEquals(0, initialState.progressForPath("systems_dsa")?.progressPercent)
      assertEquals(0, initialState.progressForPath("data_scientist")?.progressPercent)

      // Complete 1 milestone in data_scientist (1/2 -> 50%) and 2 more in full_stack (3/5 -> 60%)
      vm1.toggleRoadmapMilestoneCompleted("ds_r_core")
      vm1.toggleRoadmapMilestoneCompleted("fs_js_async")
      vm1.toggleRoadmapMilestoneCompleted("fs_java_backend")

      val updatedState = withTimeout(3000) {
        vm1.uiState.first { state ->
          state.progressForPath("data_scientist")?.progressPercent == 50 &&
            state.progressForPath("full_stack")?.progressPercent == 60
        }
      }
      assertEquals(1, updatedState.progressForPath("data_scientist")?.completedMilestones)
      assertEquals(3, updatedState.progressForPath("full_stack")?.completedMilestones)

      // Create a second ViewModel backed by the same Room database and verify state survived
      val vm2 = createProgressViewModel()
      val reloadedState = withTimeout(3000) {
        vm2.uiState.first { !it.isLoading && it.progressForPath("data_scientist")?.progressPercent == 50 }
      }
      assertEquals(60, reloadedState.progressForPath("full_stack")?.progressPercent)
      assertEquals(50, reloadedState.progressForPath("data_scientist")?.progressPercent)
    }

  @Test
  fun `quiz scores persist best and latest percentages and attach to corresponding courses and learning paths`() =
    runBlocking(Dispatchers.IO) {
      val vm = createProgressViewModel()
      withTimeout(3000) { vm.uiState.first { !it.isLoading } }

      // Record first Python course quiz attempt: 4/5 = 80%
      vm.recordQuizAttempt(
        targetType = ProgressTargetType.COURSE,
        targetId = "lang_python",
        title = "Python Quiz",
        correctAnswers = 4,
        totalQuestions = 5
      )
      // Record second attempt with lower score: 3/5 = 60% -> best should stay 80%, latest = 60%, attempts = 2
      vm.recordQuizAttempt(
        targetType = ProgressTargetType.COURSE,
        targetId = "lang_python",
        title = "Python Quiz",
        correctAnswers = 3,
        totalQuestions = 5
      )
      // Record Data Scientist roadmap quiz score: 9/10 = 90%
      vm.recordQuizAttempt(
        targetType = ProgressTargetType.ROADMAP_PATH,
        targetId = "data_scientist",
        title = "Data Scientist Assessment",
        correctAnswers = 9,
        totalQuestions = 10
      )

      val state = withTimeout(3000) {
        vm.uiState.first { it.quizScores.size >= 2 }
      }

      val pythonCourseProgress = state.courseProgressList.first { it.courseId == "lang_python" }
      assertEquals(80, pythonCourseProgress.bestQuizScorePercent)
      assertEquals(60, pythonCourseProgress.latestQuizScorePercent)
      assertEquals(2, pythonCourseProgress.quizAttemptsCount)

      // AI Engineer path links lang_python milestone, so it surfaces Python's quiz stats
      val aiPath = state.progressForPath("ai_engineer")
      assertEquals(80, aiPath?.bestQuizScorePercent)
      assertEquals(2, aiPath?.quizAttemptsCount)

      val dsPath = state.progressForPath("data_scientist")
      assertEquals(90, dsPath?.bestQuizScorePercent)
      assertEquals(90, dsPath?.latestQuizScorePercent)
      assertEquals(75, state.averageQuizScorePercent) // (60 + 90) / 2 = 75
    }

  @Test
  fun `ProgressScreen displays Room learning path percentages quiz scores and opens clicked roadmap`() =
    runBlocking(Dispatchers.IO) {
      val pbrainVm = PbrainViewModel()
      val progressVm = createProgressViewModel()

      progressVm.toggleRoadmapMilestoneCompleted("ds_r_core") // data_scientist -> 50%
      progressVm.recordQuizAttempt(
        targetType = ProgressTargetType.COURSE,
        targetId = "r_programming",
        title = "R Programming MCQ",
        correctAnswers = 9,
        totalQuestions = 10
      )

      withTimeout(3000) {
        progressVm.uiState.first { state ->
          !state.isLoading &&
            state.progressForPath("data_scientist")?.progressPercent == 50 &&
            state.quizScores.isNotEmpty()
        }
      }

      composeTestRule.setContent {
        MyApplicationTheme {
          val pbrainState = pbrainVm.uiState.collectAsStateWithLifecycle().value
          val progressState = progressVm.uiState.collectAsStateWithLifecycle().value
          ProgressScreen(
            viewModel = pbrainVm,
            uiState = pbrainState,
            progressUiState = progressState
          )
        }
      }
      composeTestRule.waitForIdle()

      composeTestRule.onNodeWithTag("progress_lazy_list")
        .performScrollToNode(hasTestTag("progress_path_card_full_stack"))
      composeTestRule.onNodeWithTag("progress_path_percent_full_stack")
        .assertIsDisplayed()
        .assertTextContains("20%")

      composeTestRule.onNodeWithTag("progress_lazy_list")
        .performScrollToNode(hasTestTag("progress_path_card_data_scientist"))
      composeTestRule.onNodeWithTag("progress_path_percent_data_scientist")
        .assertIsDisplayed()
        .assertTextContains("50%")

      composeTestRule.onNodeWithTag("progress_lazy_list")
        .performScrollToNode(hasTestTag("progress_quiz_card_r_programming"))
      composeTestRule.onNodeWithTag("progress_quiz_card_r_programming")
        .assertIsDisplayed()

      // Clicking a learning path card navigates to Screen.LearningRoadmap for that path
      composeTestRule.onNodeWithTag("progress_lazy_list")
        .performScrollToNode(hasTestTag("progress_path_card_data_scientist"))
      composeTestRule.onNodeWithTag("progress_path_card_data_scientist").performClick()
      composeTestRule.waitForIdle()
      assertEquals(Screen.LearningRoadmap(initialPathId = "data_scientist"), pbrainVm.uiState.value.currentScreen)
    }

  @Test
  fun `CareerRoadmapScreen updates Room-backed milestone progress bar when toggled`() {
    val progressVm = createProgressViewModel()
    composeTestRule.waitUntil(3000) { !progressVm.uiState.value.isLoading }

    composeTestRule.setContent {
      MyApplicationTheme {
        val progressState = progressVm.uiState.collectAsStateWithLifecycle().value
        CareerRoadmapScreen(
          initialPathId = "systems_dsa",
          completedMilestoneIds = progressState.completedRoadmapMilestoneIds,
          pathProgressMap = progressState.pathProgressList.associateBy { it.pathId },
          onToggleMilestoneCompleted = { milestoneId ->
            progressVm.toggleRoadmapMilestoneCompleted(milestoneId)
          },
          onOpenCodeExecution = {},
          onNavigateBack = {}
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("roadmap_progress_label")
      .assertTextContains("0% (0/4)", substring = true)

    composeTestRule.onNodeWithTag("roadmap_list")
      .performScrollToNode(hasTestTag("roadmap_toggle_sys_c_pointers"))
    composeTestRule.onNodeWithTag("roadmap_toggle_sys_c_pointers").performClick()

    composeTestRule.waitUntil(3000) {
      progressVm.uiState.value.progressForPath("systems_dsa")?.progressPercent == 25
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("roadmap_progress_label")
      .assertTextContains("25% (1/4)", substring = true)
  }
}
