package com.example

import androidx.test.core.app.ApplicationProvider
import com.example.data.PbrainActivityTracker
import com.example.data.PbrainProfileDataStore
import com.example.data.PbrainRepository
import com.example.data.practice.BugHunterData
import com.example.data.practice.BugHunterDifficulty
import com.example.data.practice.PbrainXpCalculator
import com.example.model.CompilerLanguage
import com.example.model.PbrainActivityTelemetry
import com.example.model.ProfileBackupDto
import com.example.model.Screen
import com.example.network.CodeExecutionResult
import com.example.ui.components.PbrainBottomTab
import com.example.ui.components.activeBottomTabFor
import com.example.ui.viewmodel.BugHunterViewModel
import com.example.ui.viewmodel.PbrainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class BugHunterAndXpMigrationTest {

  @Before
  fun setUp() {
    PbrainActivityTracker.resetInMemoryForTest()
  }

  @Test
  fun xpFormulaMatchesWebVectorsExactlyAndPreventsDoubleCounting() {
    // Vector 1: Fresh account -> 0 XP
    val fresh = PbrainXpCalculator.computeBreakdown(emptySet(), emptySet(), emptySet(), 0)
    assertEquals(0, fresh.totalXp)

    // Vector 2: Active user (2 practice, 2 bugs, 1 output, 25 successful runs capped at 20)
    // Expected: (2 * 25) + (2 * 20) + (1 * 15) + (20 * 5) = 50 + 40 + 15 + 100 = 205
    val active = PbrainXpCalculator.computeBreakdown(
      solvedPracticeIds = setOf("c_prac_01", "py_prac_02"),
      bugHunterSolvedIds = setOf("bug1", "bug_c_macro"),
      outputMasterSolvedIds = setOf("out1"),
      successfulPrograms = 25
    )
    assertEquals(205, active.totalXp)
    assertEquals(50, active.practiceXp)
    assertEquals(40, active.bugHunterXp)
    assertEquals(15, active.outputMasterXp)
    assertEquals(100, active.runXp)

    // Vector 3: Legacy Web + Android user with overlapping IDs across formats -> ZERO double counting
    // practice: "c_prac_01" (25)
    // bugs: "prac_mcq_bugChallenges_bug_c_1" + "bug_c_1" -> 1 unique bug (20); "bug1" -> 1 unique bug (20) => 40
    // outputs: "prac_mcq_outputChallenges_out_c_1" + "out_c_1" -> 1 unique output (15)
    // runs: 3 * 5 = 15
    // Total = 25 + 40 + 15 + 15 = 95
    val migrated = PbrainXpCalculator.computeBreakdown(
      solvedPracticeIds = setOf(
        "c_prac_01",
        "prac_mcq_bugChallenges_bug_c_1",
        "bug1",
        "prac_mcq_outputChallenges_out_c_1"
      ),
      bugHunterSolvedIds = setOf("bug_c_1", "BUG1"),
      outputMasterSolvedIds = setOf("out_c_1"),
      successfulPrograms = 3
    )
    assertEquals(1, migrated.practiceSolvedCount)
    assertEquals(2, migrated.bugHunterSolvedCount)
    assertEquals(1, migrated.outputMasterSolvedCount)
    assertEquals(95, migrated.totalXp)
  }

  @Test
  fun dataStoreMigratesLegacyUsersWithoutDataLoss() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val store = PbrainProfileDataStore(context)

    // Seed legacy telemetry containing pre-upgrade IDs inside solvedPracticeIds only
    val legacyTelemetry = PbrainActivityTelemetry(
      totalProgramsExecuted = 6,
      successfulPrograms = 4,
      failedPrograms = 2,
      totalPracticeSeconds = 120L,
      activeDatesIso = setOf("2026-12-20", "2026-12-21"),
      solvedPracticeIds = setOf(
        "py_prac_01",
        "prac_mcq_bugChallenges_bug_py_1",
        "bug2",
        "prac_mcq_outputChallenges_out_py_1"
      )
    )
    store.saveTelemetry(legacyTelemetry)

    val loaded = store.bundleFlow.first().telemetry
    // Original solvedPracticeIds, runs, and active dates preserved intact
    assertEquals(4, loaded.successfulPrograms)
    assertTrue(loaded.solvedPracticeIds.contains("py_prac_01"))
    assertTrue(loaded.solvedPracticeIds.contains("prac_mcq_bugChallenges_bug_py_1"))
    assertEquals(setOf("2026-12-20", "2026-12-21"), loaded.activeDatesIso)
    // Legacy bug & output IDs automatically migrated & canonicalized
    assertTrue(loaded.bugHunterSolvedIds.contains("bug_py_1"))
    assertTrue(loaded.bugHunterSolvedIds.contains("bug2"))
    assertTrue(loaded.outputMasterSolvedIds.contains("out_py_1"))

    // Verify backup merge preserves old + new IDs without losing anything
    store.restoreMergedBackup(
      ProfileBackupDto(
        solvedPracticeIds = listOf("dsa_1"),
        bugHunterSolvedIds = listOf("bug3"),
        outputMasterSolvedIds = listOf("out2")
      )
    )
    val merged = store.bundleFlow.first().telemetry
    assertTrue(merged.solvedPracticeIds.containsAll(listOf("py_prac_01", "dsa_1")))
    assertTrue(merged.bugHunterSolvedIds.containsAll(listOf("bug_py_1", "bug2", "bug3")))
    assertTrue(merged.outputMasterSolvedIds.containsAll(listOf("out_py_1", "out2")))
    assertEquals(
      2 * 25 + 3 * 20 + 2 * 15 + 4 * 5,
      PbrainXpCalculator.computeBreakdown(merged).totalXp
    )
  }

  @Test
  fun bugHunterPreservesAllLegacyChallengesAndSupportsFourLevels() {
    val legacyIds = PbrainRepository.bugChallenges.map { it.id }.toSet()
    val bugHunterIds = BugHunterData.allChallenges.map { it.id }.toSet()
    assertTrue("All existing PbrainRepository.bugChallenges must be preserved", bugHunterIds.containsAll(legacyIds))

    val levels = BugHunterData.allChallenges.map { it.difficulty }.toSet()
    assertEquals(BugHunterDifficulty.entries.toSet(), levels)

    val pythonExpert = BugHunterData.filter("Python", BugHunterDifficulty.EXPERT)
    assertTrue(pythonExpert.isNotEmpty())
  }

  @Test
  fun bugHunterViewModelGradingAndHintsAwardXpOncePerId() = runBlocking {
    val solvedLog = mutableListOf<String>()
    val vm = BugHunterViewModel(
      codeExecutor = { _, code, _ ->
        val ok = code.contains("i < 5")
        CodeExecutionResult(success = ok, output = if (ok) "150\n" else "999\n")
      },
      recordSolvedCallback = { id, title, lang, mode ->
        solvedLog.add(id)
        PbrainActivityTracker.recordBugHunterSolved(id, title, lang, mode)
      }
    )

    // Progressive hints
    vm.revealNextHint("bug1")
    assertEquals(1, vm.uiState.value.hintsRevealedById["bug1"])

    // Fail first Fix-the-Code attempt
    vm.runFixTests("bug1")
    delay(100)
    assertFalse(vm.uiState.value.testResultsById["bug1"]!!.first().passed)
    assertEquals(0, vm.uiState.value.xpBreakdown.bugHunterXp)

    // Pass Fix-the-Code attempt
    val fixed = BugHunterData.allChallenges.first { it.id == "bug1" }.fixedCode
    vm.updateEditorCode("bug1", fixed)
    vm.runFixTests("bug1")
    delay(100)
    assertTrue(vm.uiState.value.testResultsById["bug1"]!!.first().passed)
    assertEquals(20, vm.uiState.value.xpBreakdown.bugHunterXp)

    // Solving the exact same bug via MCQ afterward must NOT award duplicate XP
    vm.pickMcqOption("bug1", 0)
    assertEquals(20, vm.uiState.value.xpBreakdown.bugHunterXp)
    assertEquals(1, vm.uiState.value.solvedBugIds.size)
  }

  @Test
  fun bugHunterRoutesIndependentlyUnderPracticeTabWithCleanBack() {
    val vm = PbrainViewModel()
    vm.navigateFromBottomBar(Screen.CodingPractice())
    vm.navigateTo(Screen.BugHunter)

    assertEquals(Screen.BugHunter, vm.uiState.value.currentScreen)
    assertEquals(PbrainBottomTab.PRACTICE, activeBottomTabFor(vm.uiState.value.currentScreen))

    val popped = vm.navigateBack()
    assertTrue(popped)
    assertEquals(Screen.CodingPractice(), vm.uiState.value.currentScreen)
  }
}
