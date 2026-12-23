package com.example

import com.example.data.PbrainRepository
import com.example.data.practice.BugHunterData
import com.example.data.practice.CodingPracticeHubHelper
import com.example.data.practice.HubChallengeCategory
import com.example.data.practice.OutputMasterData
import com.example.data.practice.PbrainXpCalculator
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
import com.example.model.PbrainActivityTelemetry
import com.example.model.PracticeMode
import com.example.model.PythonCourseTab
import com.example.model.RCourseTab
import com.example.model.Screen
import com.example.ui.components.PbrainBottomTab
import com.example.ui.components.activeBottomTabFor
import com.example.ui.viewmodel.PbrainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.time.LocalDate

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CodingPracticeHubTest {

  @Test
  fun allThirteenLanguageRoutesOpenExactPracticeTabs() {
    val routes = CodingPracticeHubHelper.languageRoutes
    assertEquals(13, routes.size)
    val byId = routes.associateBy { it.id }

    assertEquals(Screen.CCourse(CCourseTab.PRACTICE), byId["c"]!!.targetScreen)
    assertEquals(Screen.CppCourse(CppCourseTab.PRACTICE), byId["cpp"]!!.targetScreen)
    assertEquals(Screen.PythonCourse(PythonCourseTab.PRACTICE), byId["python"]!!.targetScreen)
    assertEquals(Screen.JavaCourse(JavaCourseTab.PRACTICE), byId["java"]!!.targetScreen)
    assertEquals(Screen.HtmlCssCourse(HtmlCssCourseTab.PRACTICE), byId["html_css"]!!.targetScreen)
    assertEquals(Screen.RCourse(RCourseTab.PRACTICE), byId["r"]!!.targetScreen)
    assertEquals(Screen.QuizZone(initialCategoryId = "sql"), byId["sql_dbms"]!!.targetScreen)
    assertEquals(Screen.DsaCourse(DsaCourseTab.PRACTICE), byId["dsa"]!!.targetScreen)
    assertEquals(Screen.LinuxCourse(LinuxCourseTab.PRACTICE), byId["linux"]!!.targetScreen)
    assertEquals(Screen.CyberSecurityCourse(CyberSecurityTab.PRACTICE), byId["cyber"]!!.targetScreen)
    assertEquals(Screen.DataScienceCourse(DataScienceCourseTab.PRACTICE), byId["data_science"]!!.targetScreen)
    assertEquals(Screen.MachineLearningCourse(MLCourseTab.PRACTICE), byId["ml"]!!.targetScreen)
    assertEquals(Screen.AiCourse(AiCourseTab.PRACTICE), byId["ai"]!!.targetScreen)
  }

  @Test
  fun dailyChallengeIsDeterministicAndBackedByRealProblems() {
    val d1 = CodingPracticeHubHelper.dailyChallenge(LocalDate.of(2026, 12, 22))
    val d1Again = CodingPracticeHubHelper.dailyChallenge(LocalDate.of(2026, 12, 22))
    assertEquals(d1, d1Again)
    assertTrue(PbrainRepository.practiceProblems.any { it.id == d1.id })
  }

  @Test
  fun freshAccountShowsZeroXpZeroBadgesAndNoFakeProgress() {
    val empty = PbrainActivityTelemetry()
    val xp = PbrainXpCalculator.computeBreakdown(empty)
    assertEquals(0, xp.totalXp)
    assertEquals(0, CodingPracticeHubHelper.totalSolved(xp))
    val badges = CodingPracticeHubHelper.achievementsFor(empty)
    assertEquals(4, badges.size)
    assertTrue(badges.none { it.unlocked })
  }

  @Test
  fun activeUserStatsReuseUnifiedXpCalculatorWithoutDoubleCounting() {
    val telemetry = PbrainActivityTelemetry(
      successfulPrograms = 4,
      activeDatesIso = setOf("2026-12-20", "2026-12-21", "2026-12-22"),
      solvedPracticeIds = setOf("prob1", "prac_mcq_bugChallenges_bug_c_1", "prac_mcq_outputChallenges_out_c_1"),
      bugHunterSolvedIds = setOf("bug_c_1"),
      outputMasterSolvedIds = setOf("out_c_1")
    )
    val xp = PbrainXpCalculator.computeBreakdown(telemetry)
    // 1*25 + 1*20 + 1*15 + 4*5 = 80
    assertEquals(80, xp.totalXp)
    assertEquals(3, CodingPracticeHubHelper.totalSolved(xp))

    val badges = CodingPracticeHubHelper.achievementsFor(telemetry)
    assertTrue(badges.all { it.unlocked })
  }

  @Test
  fun liveSearchAndFiltersMatchAllRealChallengeBanks() {
    val expectedTotal = PbrainRepository.practiceProblems.size +
      BugHunterData.allChallenges.size +
      OutputMasterData.allChallenges.size
    assertEquals(expectedTotal, CodingPracticeHubHelper.totalCatalogCount())

    val expertRec = CodingPracticeHubHelper.filterCatalog("Recursion", "All", "Expert")
    assertTrue(expertRec.isNotEmpty())
    assertTrue(expertRec.any { it.category == HubChallengeCategory.OUTPUT_MASTER })

    val pythonBugs = CodingPracticeHubHelper.filterCatalog("bug", "Python", "All")
    assertTrue(pythonBugs.isNotEmpty())
    assertTrue(pythonBugs.all { it.languageLabel.equals("Python", ignoreCase = true) })

    val noMatch = CodingPracticeHubHelper.filterCatalog("zzz_nonexistent_xyz", "All", "All")
    assertTrue(noMatch.isEmpty())
  }

  @Test
  fun hubNavigatesToBugHunterOutputMasterCodingAndDsaWithCleanBack() {
    val vm = PbrainViewModel()
    vm.navigateFromBottomBar(Screen.Home)
    assertEquals(PbrainBottomTab.HOME, activeBottomTabFor(vm.uiState.value.currentScreen))

    vm.navigateTo(Screen.BugHunter)
    assertEquals(Screen.BugHunter, vm.uiState.value.currentScreen)
    assertEquals(PbrainBottomTab.PRACTICE, activeBottomTabFor(vm.uiState.value.currentScreen))
    assertTrue(vm.navigateBack())
    assertEquals(Screen.Home, vm.uiState.value.currentScreen)

    vm.navigateTo(Screen.OutputMaster)
    assertEquals(Screen.OutputMaster, vm.uiState.value.currentScreen)
    assertEquals(PbrainBottomTab.PRACTICE, activeBottomTabFor(vm.uiState.value.currentScreen))
    assertTrue(vm.navigateBack())
    assertEquals(Screen.Home, vm.uiState.value.currentScreen)

    vm.navigateTo(Screen.CodingPractice(PracticeMode.CODING_PROBLEMS))
    assertEquals(Screen.CodingPractice(PracticeMode.CODING_PROBLEMS), vm.uiState.value.currentScreen)
    assertTrue(vm.navigateBack())
    assertEquals(Screen.Home, vm.uiState.value.currentScreen)

    vm.navigateTo(Screen.DsaCourse(initialTab = DsaCourseTab.PRACTICE))
    assertEquals(Screen.DsaCourse(initialTab = DsaCourseTab.PRACTICE), vm.uiState.value.currentScreen)
    assertTrue(vm.navigateBack())
    assertEquals(Screen.Home, vm.uiState.value.currentScreen)
    assertFalse(vm.navigateBack())

    // Search result pre-selection handoff (Bug Hunter & Output Master) is single-use
    vm.requestBugHunterChallenge("bug_sql_null")
    assertEquals("bug_sql_null", vm.consumePendingBugHunterChallengeId())
    assertEquals(null, vm.consumePendingBugHunterChallengeId())

    vm.requestOutputMasterChallenge("om_py_fib_recursion")
    assertEquals("om_py_fib_recursion", vm.consumePendingOutputMasterChallengeId())
    assertEquals(null, vm.consumePendingOutputMasterChallengeId())
  }
}
