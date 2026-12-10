package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.CareerRoadmapRepository
import com.example.model.CompilerLanguage
import com.example.model.Screen
import com.example.ui.navigation.AppNavigation
import com.example.ui.navigation.AppRoutes
import com.example.ui.screens.CareerRoadmapScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.PbrainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AppNavigationAndRoadmapTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `career roadmap repository contains Full Stack Developer AI Engineer and structured stages`() {
    val paths = CareerRoadmapRepository.paths
    assertTrue(paths.any { it.title == "Full Stack Developer" && it.stages.size >= 3 })
    assertTrue(paths.any { it.title == "AI Engineer" && it.stages.size >= 3 })
    assertTrue(paths.all { path ->
      path.stages.isNotEmpty() && path.stages.all { it.milestones.isNotEmpty() }
    })
  }

  @Test
  fun `career roadmap screen switches tracks and updates milestone completion progress`() {
    val vm = PbrainViewModel()
    var lastSelectedLang: CompilerLanguage? = null

    composeTestRule.setContent {
      MyApplicationTheme {
        val state = vm.uiState.collectAsStateWithLifecycle().value
        CareerRoadmapScreen(
          initialPathId = "full_stack",
          completedMilestoneIds = state.completedRoadmapMilestoneIds,
          onToggleMilestoneCompleted = { vm.toggleRoadmapMilestoneCompleted(it) },
          onOpenCodeExecution = { lastSelectedLang = it },
          onNavigateBack = {}
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("career_roadmap_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("roadmap_progress_label").assertTextContains("1/5", substring = true)

    // Switch to AI Engineer track
    composeTestRule.onNodeWithTag("roadmap_path_chip_ai_engineer").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("roadmap_progress_label").assertTextContains("1/5", substring = true)

    // Toggle second AI Engineer milestone completion
    composeTestRule.onNodeWithTag("roadmap_toggle_ai_stat_r").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("roadmap_progress_label").assertTextContains("2/5", substring = true)
    assertTrue(vm.uiState.value.completedRoadmapMilestoneIds.contains("ai_stat_r"))

    // Launch Code Runner for the track's language
    composeTestRule.onNodeWithTag("roadmap_open_runner_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(CompilerLanguage.PYTHON, lastSelectedLang)
  }

  @Test
  fun `AppNavigation transitions between Main Home Roadmap screen and Code Execution screen`() {
    val vm = PbrainViewModel()
    var navRouteSnapshot: String? = null

    composeTestRule.setContent {
      MyApplicationTheme {
        val state = vm.uiState.collectAsStateWithLifecycle().value
        val navController = rememberNavController()
        val currentBackStackEntry by navController.currentBackStackEntryAsState()
        navRouteSnapshot = currentBackStackEntry?.destination?.route
        AppNavigation(
          pbrainViewModel = vm,
          uiState = state,
          showStartingScreen = false,
          onStartingFinished = {},
          navController = navController
        )
      }
    }
    composeTestRule.waitForIdle()
    assertEquals(AppRoutes.MAIN, navRouteSnapshot)

    // 1. Navigate from HomeScreen Career Roadmaps card -> CareerRoadmapScreen
    composeTestRule.onNodeWithTag("home_roadmap_open_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(vm.uiState.value.currentScreen is Screen.LearningRoadmap)
    assertEquals(AppRoutes.ROADMAP_PATTERN, navRouteSnapshot)
    composeTestRule.onNodeWithTag("career_roadmap_screen").assertIsDisplayed()

    // 2. Navigate from CareerRoadmapScreen -> Judge0 Code Execution screen via navigation-compose
    composeTestRule.onNodeWithTag("roadmap_open_runner_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue(vm.uiState.value.currentScreen is Screen.CodePlayground)
    assertEquals(AppRoutes.CODE_EXECUTION_PATTERN, navRouteSnapshot)
    composeTestRule.onNodeWithTag("judge0_back_button").assertIsDisplayed()

    // 3. Navigate back from Code Execution screen -> CareerRoadmapScreen
    composeTestRule.onNodeWithTag("judge0_back_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue(vm.uiState.value.currentScreen is Screen.LearningRoadmap)
    assertEquals(AppRoutes.ROADMAP_PATTERN, navRouteSnapshot)
    composeTestRule.onNodeWithTag("career_roadmap_screen").assertIsDisplayed()

    // 4. Navigate back from CareerRoadmapScreen -> HomeScreen
    composeTestRule.onNodeWithTag("roadmap_back_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(Screen.Home, vm.uiState.value.currentScreen)
    assertEquals(AppRoutes.MAIN, navRouteSnapshot)
    composeTestRule.onNodeWithTag("home_content_list").assertIsDisplayed()
  }
}
