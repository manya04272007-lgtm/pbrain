package com.example

import com.example.model.AiCourseTab
import com.example.model.CCourseTab
import com.example.model.CppCourseTab
import com.example.model.CyberSecurityTab
import com.example.model.DataScienceCourseTab
import com.example.model.DsaCourseTab
import com.example.model.HtmlCssCourseTab
import com.example.model.JavaCourseTab
import com.example.model.LinuxCourseTab
import com.example.model.MLCourseTab
import com.example.model.PythonCourseTab
import com.example.model.RCourseTab
import com.example.model.Screen
import com.example.model.TopicCategory
import com.example.ui.components.UniversalCourseCtaContainer
import com.example.ui.components.UniversalCourseHeroPrimary
import com.example.ui.components.UniversalCourseHeroSecondary
import com.example.ui.viewmodel.PbrainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class UniversalCourseDashboardTest {

  @Test
  fun universalBlueHeroTokensAreConsistent() {
    assertEquals(0xFF1E3A8AL, (UniversalCourseHeroPrimary.value shr 32).toLong())
    assertEquals(0xFF1D4ED8L, (UniversalCourseHeroSecondary.value shr 32).toLong())
    assertEquals(0xFFF59E0BL, (UniversalCourseCtaContainer.value shr 32).toLong())
  }

  @Test
  fun everyCourseOpensItsOwnDashboardHomeAndReturnsToPreviousScreen() {
    val vm = PbrainViewModel()
    val expectedRoutes = mapOf(
      "lang_c" to Screen.CCourse(initialTab = CCourseTab.HOME),
      "lang_cpp" to Screen.CppCourse(initialTab = CppCourseTab.HOME),
      "lang_python" to Screen.PythonCourse(initialTab = PythonCourseTab.HOME),
      "lang_java" to Screen.JavaCourse(initialTab = JavaCourseTab.HOME),
      "lang_html_css" to Screen.HtmlCssCourse(initialTab = HtmlCssCourseTab.HOME),
      "r_programming" to Screen.RCourse(initialTab = RCourseTab.HOME),
      "data_science" to Screen.DataScienceCourse(initialTab = DataScienceCourseTab.HOME),
      "machine_learning" to Screen.MachineLearningCourse(initialTab = MLCourseTab.HOME),
      "ai" to Screen.AiCourse(initialTab = AiCourseTab.HOME),
      "linux" to Screen.LinuxCourse(initialTab = LinuxCourseTab.HOME),
      "cyber_security" to Screen.CyberSecurityCourse(initialTab = CyberSecurityTab.INFO),
      "dsa" to Screen.DsaCourse(initialTab = DsaCourseTab.HOME)
    )

    expectedRoutes.forEach { (topicId, expectedScreen) ->
      vm.navigateFromBottomBar(Screen.Learn)
      val topic = vm.allTopics.firstOrNull { it.id == topicId }
      assertNotNull("Expected topic '$topicId' in PbrainViewModel.allTopics", topic)
      vm.openTopic(topic!!)
      assertEquals(
        "Course '$topicId' must open directly on its own full-screen Dashboard HOME tab",
        expectedScreen,
        vm.uiState.value.currentScreen
      )
      assertTrue("Back from '$topicId' should return to Learn", vm.navigateBack())
      assertEquals(Screen.Learn, vm.uiState.value.currentScreen)
    }
  }

  @Test
  fun allCourseTabEnumsExposeExpectedDashboardTabs() {
    assertTrue(CCourseTab.entries.containsAll(listOf(CCourseTab.HOME, CCourseTab.LESSONS, CCourseTab.PROGRAMS, CCourseTab.PROJECTS, CCourseTab.PRACTICE, CCourseTab.QUIZ, CCourseTab.INTERVIEW)))
    assertTrue(CppCourseTab.entries.containsAll(listOf(CppCourseTab.HOME, CppCourseTab.LESSONS, CppCourseTab.PROGRAMS, CppCourseTab.PRACTICE, CppCourseTab.QUIZ, CppCourseTab.INTERVIEW)))
    assertTrue(PythonCourseTab.entries.containsAll(listOf(PythonCourseTab.HOME, PythonCourseTab.LESSONS, PythonCourseTab.PROGRAMS, PythonCourseTab.PROJECTS, PythonCourseTab.PRACTICE, PythonCourseTab.QUIZ, PythonCourseTab.INTERVIEW)))
    assertTrue(JavaCourseTab.entries.containsAll(listOf(JavaCourseTab.HOME, JavaCourseTab.LESSONS, JavaCourseTab.PROGRAMS, JavaCourseTab.PROJECTS, JavaCourseTab.PRACTICE, JavaCourseTab.QUIZ, JavaCourseTab.INTERVIEW)))
    assertTrue(HtmlCssCourseTab.entries.containsAll(listOf(HtmlCssCourseTab.HOME, HtmlCssCourseTab.LESSONS, HtmlCssCourseTab.PROGRAMS, HtmlCssCourseTab.PROJECTS, HtmlCssCourseTab.PRACTICE, HtmlCssCourseTab.QUIZ, HtmlCssCourseTab.INTERVIEW)))
    assertTrue(RCourseTab.entries.containsAll(listOf(RCourseTab.HOME, RCourseTab.LESSONS, RCourseTab.PROGRAMS, RCourseTab.PRACTICE, RCourseTab.QUIZ, RCourseTab.INTERVIEW)))
    assertTrue(DataScienceCourseTab.entries.containsAll(listOf(DataScienceCourseTab.HOME, DataScienceCourseTab.LESSONS, DataScienceCourseTab.PROGRAMS, DataScienceCourseTab.PROJECTS, DataScienceCourseTab.PRACTICE, DataScienceCourseTab.QUIZ, DataScienceCourseTab.INTERVIEW)))
    assertTrue(MLCourseTab.entries.containsAll(listOf(MLCourseTab.HOME, MLCourseTab.LESSONS, MLCourseTab.PROGRAMS, MLCourseTab.PROJECTS, MLCourseTab.PRACTICE, MLCourseTab.QUIZ, MLCourseTab.INTERVIEW)))
    assertTrue(AiCourseTab.entries.containsAll(listOf(AiCourseTab.HOME, AiCourseTab.LESSONS, AiCourseTab.PROGRAMS, AiCourseTab.PROJECTS, AiCourseTab.PRACTICE, AiCourseTab.QUIZ, AiCourseTab.INTERVIEW)))
    assertTrue(LinuxCourseTab.entries.containsAll(listOf(LinuxCourseTab.HOME, LinuxCourseTab.LESSONS, LinuxCourseTab.PROGRAMS, LinuxCourseTab.PROJECTS, LinuxCourseTab.PRACTICE, LinuxCourseTab.QUIZ, LinuxCourseTab.INTERVIEW)))
    assertTrue(CyberSecurityTab.entries.containsAll(listOf(CyberSecurityTab.INFO, CyberSecurityTab.PRACTICE, CyberSecurityTab.QUIZ, CyberSecurityTab.INTERVIEW)))
    assertTrue(DsaCourseTab.entries.containsAll(listOf(DsaCourseTab.HOME, DsaCourseTab.TOPIC_DETAIL, DsaCourseTab.NOTES, DsaCourseTab.PRACTICE)))

    // Ensure non-empty topic catalog across all core categories
    val vm = PbrainViewModel()
    assertTrue(vm.allTopics.any { it.category == TopicCategory.DATA_SCIENCE })
    assertTrue(vm.allTopics.any { it.category == TopicCategory.MACHINE_LEARNING })
    assertTrue(vm.allTopics.any { it.category == TopicCategory.ARTIFICIAL_INTELLIGENCE })
  }
}
