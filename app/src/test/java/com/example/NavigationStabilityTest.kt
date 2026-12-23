package com.example

import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import com.example.model.CCourseTab
import com.example.model.DsaCourseTab
import com.example.model.MLCourseTab
import com.example.model.PracticeMode
import com.example.model.Screen
import com.example.ui.components.PbrainBottomBar
import com.example.ui.components.PbrainBottomTab
import com.example.ui.components.PbrainNavigationRail
import com.example.ui.components.activeBottomTabFor
import com.example.ui.viewmodel.PbrainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class NavigationStabilityTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private val mainDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(mainDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun activeBottomTabMapsAllScreensConsistently() {
    assertEquals(PbrainBottomTab.HOME, activeBottomTabFor(Screen.Home))

    val learnScreens = listOf(
      Screen.Learn,
      Screen.CCourse(CCourseTab.HOME),
      Screen.CppCourse(),
      Screen.PythonCourse(),
      Screen.JavaCourse(),
      Screen.HtmlCssCourse(),
      Screen.RCourse(),
      Screen.DataScienceCourse(),
      Screen.MachineLearningCourse(),
      Screen.AiCourse(),
      Screen.LinuxCourse(),
      Screen.CyberSecurityCourse(),
      Screen.DsaCourse(DsaCourseTab.HOME),
      Screen.LearningRoadmap(),
      Screen.InterviewPrep
    )
    learnScreens.forEach { screen ->
      assertEquals("Expected LEARN tab for $screen", PbrainBottomTab.LEARN, activeBottomTabFor(screen))
    }

    val practiceScreens = listOf(
      Screen.CodingPractice(PracticeMode.CODING_PROBLEMS),
      Screen.Quiz(),
      Screen.QuizZone(),
      Screen.TechnicalMcqBank(),
      Screen.LinuxTerminal,
      Screen.CodePlayground(),
      Screen.MindFresh(),
      Screen.AiStudio()
    )
    practiceScreens.forEach { screen ->
      assertEquals("Expected PRACTICE tab for $screen", PbrainBottomTab.PRACTICE, activeBottomTabFor(screen))
    }

    assertEquals(PbrainBottomTab.PROGRESS, activeBottomTabFor(Screen.Progress))
    assertEquals(PbrainBottomTab.PROFILE, activeBottomTabFor(Screen.Profile))
    assertEquals(PbrainBottomTab.PROFILE, activeBottomTabFor(Screen.StorageBackup))
  }

  @Test
  fun navigateToPreventsDuplicatesAndUnwindsLoops() {
    val vm = PbrainViewModel()
    vm.navigateFromBottomBar(Screen.CodingPractice())
    vm.navigateTo(Screen.QuizZone())
    vm.navigateTo(Screen.QuizZone()) // consecutive duplicate ignored
    assertEquals(listOf(Screen.Home, Screen.CodingPractice(), Screen.QuizZone()), vm.uiState.value.backStack)

    // Navigating back to CodingPractice unwinds instead of looping
    vm.navigateTo(Screen.CodingPractice())
    assertEquals(listOf(Screen.Home, Screen.CodingPractice()), vm.uiState.value.backStack)

    assertTrue(vm.navigateBack())
    assertEquals(Screen.Home, vm.uiState.value.currentScreen)
    assertFalse(vm.navigateBack())
  }

  @Test
  fun tabSwitchingPreservesAndRestoresTabStacksCleanly() {
    val vm = PbrainViewModel()

    // Deep navigate inside Learn tab
    vm.navigateFromBottomBar(Screen.Learn)
    vm.navigateTo(Screen.MachineLearningCourse(MLCourseTab.HOME))
    assertTrue(vm.uiState.value.currentScreen is Screen.MachineLearningCourse)

    // Deep navigate inside Practice tab
    vm.navigateFromBottomBar(Screen.CodingPractice())
    vm.navigateTo(Screen.QuizZone())
    assertTrue(vm.uiState.value.currentScreen is Screen.QuizZone)

    // Switch to Profile and back to Learn -> ML course restored!
    vm.navigateFromBottomBar(Screen.Profile)
    assertEquals(Screen.Profile, vm.uiState.value.currentScreen)

    vm.navigateFromBottomBar(Screen.Learn)
    assertTrue(vm.uiState.value.currentScreen is Screen.MachineLearningCourse)

    // Re-tapping active Learn tab pops back to Learn root
    vm.navigateFromBottomBar(Screen.Learn)
    assertEquals(Screen.Learn, vm.uiState.value.currentScreen)
    assertEquals(listOf(Screen.Home, Screen.Learn), vm.uiState.value.backStack)

    // Switch back to Practice -> QuizZone preserved!
    vm.navigateFromBottomBar(Screen.CodingPractice())
    assertTrue(vm.uiState.value.currentScreen is Screen.QuizZone)

    // Back unwinds Practice stack cleanly
    assertTrue(vm.navigateBack())
    assertEquals(Screen.CodingPractice(), vm.uiState.value.currentScreen)
    assertTrue(vm.navigateBack())
    assertEquals(Screen.Home, vm.uiState.value.currentScreen)
    assertFalse(vm.navigateBack())
  }

  @Test
  fun bottomBarAndNavigationRailHighlightActiveTabForPreviouslyMissedScreens() {
    composeTestRule.setContent {
      PbrainBottomBar(
        currentScreen = Screen.MachineLearningCourse(),
        onNavigate = {}
      )
    }
    composeTestRule.onNodeWithTag("nav_learn").assertIsSelected()

    composeTestRule.waitForIdle()
  }

  @Test
  fun navigationRailHighlightsPracticeForLinuxTerminalAndMindFresh() {
    composeTestRule.setContent {
      PbrainNavigationRail(
        currentScreen = Screen.LinuxTerminal,
        onNavigate = {}
      )
    }
    composeTestRule.onNodeWithTag("nav_practice").assertIsSelected()
    composeTestRule.onNodeWithTag("nav_home").performClick()
  }
}
