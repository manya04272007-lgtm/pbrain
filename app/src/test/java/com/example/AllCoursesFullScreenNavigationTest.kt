package com.example

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.model.AiCourseTab
import com.example.model.CCourseTab
import com.example.model.CppCourseTab
import com.example.model.CyberSecurityTab
import com.example.model.DataScienceCourseTab
import com.example.model.DsaCourseTab
import com.example.model.HomeTopicItem
import com.example.model.HtmlCssCourseTab
import com.example.model.JavaCourseTab
import com.example.model.LinuxCourseTab
import com.example.model.MLCourseTab
import com.example.model.PythonCourseTab
import com.example.model.RCourseTab
import com.example.model.Screen
import com.example.model.TopicCategory
import com.example.ui.components.PbrainBottomTab
import com.example.ui.components.activeBottomTabFor
import com.example.ui.screens.cybersecurity.CyberSecurityCourseHubScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CyberSecurityViewModel
import com.example.ui.viewmodel.PbrainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AllCoursesFullScreenNavigationTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private val allCourses: List<Triple<String, TopicCategory, Screen>> = listOf(
    Triple("lang_c", TopicCategory.PROGRAMMING_LANGUAGES, Screen.CCourse(initialTab = CCourseTab.HOME)),
    Triple("lang_cpp", TopicCategory.PROGRAMMING_LANGUAGES, Screen.CppCourse(initialTab = CppCourseTab.HOME)),
    Triple("lang_python", TopicCategory.PROGRAMMING_LANGUAGES, Screen.PythonCourse(initialTab = PythonCourseTab.HOME)),
    Triple("lang_java", TopicCategory.PROGRAMMING_LANGUAGES, Screen.JavaCourse(initialTab = JavaCourseTab.HOME)),
    Triple("lang_html_css", TopicCategory.PROGRAMMING_LANGUAGES, Screen.HtmlCssCourse(initialTab = HtmlCssCourseTab.HOME)),
    Triple("r_programming", TopicCategory.R_PROGRAMMING, Screen.RCourse(initialTab = RCourseTab.HOME)),
    Triple("data_science", TopicCategory.DATA_SCIENCE, Screen.DataScienceCourse(initialTab = DataScienceCourseTab.HOME)),
    Triple("machine_learning", TopicCategory.MACHINE_LEARNING, Screen.MachineLearningCourse(initialTab = MLCourseTab.HOME)),
    Triple("ai", TopicCategory.ARTIFICIAL_INTELLIGENCE, Screen.AiCourse(initialTab = AiCourseTab.HOME)),
    Triple("linux", TopicCategory.LINUX, Screen.LinuxCourse(initialTab = LinuxCourseTab.HOME)),
    Triple("cyber_security", TopicCategory.PROGRAMMING_LANGUAGES, Screen.CyberSecurityCourse(initialTab = CyberSecurityTab.INFO)),
    Triple("dsa", TopicCategory.DSA, Screen.DsaCourse(initialTab = DsaCourseTab.HOME))
  )

  private fun topicFor(id: String, category: TopicCategory) = HomeTopicItem(
    id = id,
    title = id,
    subtitle = "Course $id",
    category = category,
    tag = "Core",
    totalLessons = 10,
    difficulty = "Beginner"
  )

  @Test
  fun everyCourseOpensItsOwnIsolatedCourseHubAndReturnsToLearn() {
    val vm = PbrainViewModel()
    val visitedRoutes = mutableSetOf<Screen>()

    allCourses.forEach { (id, category, expectedScreen) ->
      vm.navigateFromBottomBar(Screen.Learn)
      assertEquals(Screen.Learn, vm.uiState.value.currentScreen)

      vm.openTopic(topicFor(id, category))
      val activeScreen = vm.uiState.value.currentScreen
      assertEquals("Course $id should open its dedicated full-screen route", expectedScreen, activeScreen)
      assertNotEquals("Course $id must never redirect to Practice Zone", Screen.CodingPractice(), activeScreen)
      assertEquals("Course $id belongs under LEARN tab semantics", PbrainBottomTab.LEARN, activeBottomTabFor(activeScreen))
      assertTrue("Each course must resolve to a distinct screen route", visitedRoutes.add(activeScreen))

      assertTrue("Back from $id should succeed", vm.navigateBack())
      assertEquals("Back from $id should return to Learn", Screen.Learn, vm.uiState.value.currentScreen)
    }

    assertEquals(12, visitedRoutes.size)
  }

  @Test
  fun switchingDirectlyBetweenCoursesIsolatesCurrentScreenWithoutLeakage() {
    val vm = PbrainViewModel()
    vm.navigateFromBottomBar(Screen.Learn)

    var previous: Screen = Screen.Learn
    allCourses.forEach { (id, category, expectedScreen) ->
      vm.openTopic(topicFor(id, category))
      val current = vm.uiState.value.currentScreen
      assertEquals(expectedScreen, current)
      assertNotEquals(previous, current)
      previous = current
    }
  }

  @Test
  fun cyberSecurityResetsStalePracticeTabAndUnwindsBackToInfoBeforeExiting() {
    val vm = CyberSecurityViewModel(ApplicationProvider.getApplicationContext<Application>())
    var currentInitialTab by mutableStateOf(CyberSecurityTab.PRACTICE)
    var exitedToCaller by mutableStateOf(false)

    composeTestRule.setContent {
      MyApplicationTheme {
        CyberSecurityCourseHubScreen(
          initialTab = currentInitialTab,
          viewModel = vm,
          onNavigateBack = { exitedToCaller = true }
        )
      }
    }

    composeTestRule.waitForIdle()
    assertEquals(CyberSecurityTab.PRACTICE, vm.uiState.value.activeTab)
    composeTestRule.onNodeWithTag("cyber_back_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue("Back from explicit PRACTICE entry exits to caller", exitedToCaller)

    // Re-opening from Learn with initialTab = INFO must clear stale PRACTICE tab.
    exitedToCaller = false
    currentInitialTab = CyberSecurityTab.INFO
    composeTestRule.waitForIdle()
    assertEquals(CyberSecurityTab.INFO, vm.uiState.value.activeTab)

    // Moving to PRACTICE inside the course then pressing Back unwinds to INFO first.
    composeTestRule.onNodeWithTag("cyber_tab_practice").performClick()
    composeTestRule.waitForIdle()
    assertEquals(CyberSecurityTab.PRACTICE, vm.uiState.value.activeTab)
    composeTestRule.onNodeWithTag("cyber_back_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(CyberSecurityTab.INFO, vm.uiState.value.activeTab)
    assertFalse("Back from in-course PRACTICE should unwind to INFO before leaving", exitedToCaller)

    // Pressing Back from INFO exits cleanly back to Learn.
    composeTestRule.onNodeWithTag("cyber_back_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue("Back from Cyber Security INFO should exit to Learn", exitedToCaller)
  }
}
