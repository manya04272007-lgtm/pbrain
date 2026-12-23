package com.example

import com.example.data.PbrainActivityTracker
import com.example.data.PbrainRepository
import com.example.data.practice.OutputMasterData
import com.example.data.practice.OutputMasterDifficulty
import com.example.data.practice.OutputMasterTopic
import com.example.data.practice.PbrainXpCalculator
import com.example.model.PbrainActivityTelemetry
import com.example.model.Screen
import com.example.network.CodeExecutionResult
import com.example.ui.components.PbrainBottomTab
import com.example.ui.components.activeBottomTabFor
import com.example.ui.viewmodel.OutputMasterViewModel
import com.example.ui.viewmodel.PbrainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class OutputMasterTest {

  @Before
  fun setUp() {
    PbrainActivityTracker.resetInMemoryForTest()
  }

  @Test
  fun outputMasterPreservesAllThreeLegacyChallengesAndCoversFourLevelsAndEightTopics() {
    val legacyIds = PbrainRepository.outputChallenges.map { it.id }.toSet()
    assertEquals(setOf("out1", "out2", "out3"), legacyIds)

    val allIds = OutputMasterData.allChallenges.map { it.id }.toSet()
    assertTrue("All 3 existing PbrainRepository.outputChallenges must be preserved", allIds.containsAll(legacyIds))

    val difficulties = OutputMasterData.allChallenges.map { it.difficulty }.toSet()
    assertEquals(OutputMasterDifficulty.entries.toSet(), difficulties)

    val topics = OutputMasterData.allChallenges.map { it.topic }.toSet()
    assertEquals(OutputMasterTopic.entries.toSet(), topics)

    val langs = OutputMasterData.allChallenges.map { it.languageLabel }.toSet()
    assertTrue(langs.containsAll(setOf("C", "C++", "Java", "Python", "R", "JavaScript", "SQL", "HTML & CSS", "Bash")))
  }

  @Test
  fun runCodeIsBlockedUntilPredictionIsSubmittedThenUnlocksExecution() = runBlocking {
    var executions = 0
    val vm = OutputMasterViewModel(
      codeExecutor = { lang, _, _ ->
        executions++
        CodeExecutionResult(success = true, language = lang, output = "7 3\n")
      }
    )

    val id = "om_c_swap_vars"
    vm.selectChallenge(id)

    // Attempt Run Code before prediction submission -> MUST be blocked
    vm.runChallengeCode(id)
    delay(60)
    assertEquals(0, executions)
    assertFalse(vm.uiState.value.canRunCurrentCode)
    assertTrue(vm.uiState.value.runResultById.isEmpty())

    // Pick draft option and submit prediction -> unlocks Run Code & awards 15 XP once
    vm.selectDraftOption(id, 0)
    vm.submitPrediction(id)
    assertTrue(vm.uiState.value.isCurrentPredictionSubmitted)
    assertTrue(vm.uiState.value.canRunCurrentCode)
    assertEquals(1, vm.uiState.value.currentStreak)
    assertEquals(15, vm.uiState.value.xpBreakdown.outputMasterXp)

    // Now Run Code executes via compiler service
    vm.runChallengeCode(id)
    delay(80)
    assertEquals(1, executions)
    val runRes = vm.uiState.value.runResultById[id]
    assertNotNull(runRes)
    assertTrue(runRes!!.isLiveExecution)
    assertTrue(runRes.matchedExpected)
    assertEquals("7 3", runRes.output)
  }

  @Test
  fun duplicateAndLegacyOutputIdsDoNotDoubleAwardXp() {
    // Seed legacy Web-format solvedPracticeIds entry for om_c_swap_vars
    val legacyTelemetry = PbrainActivityTelemetry(
      solvedPracticeIds = setOf("prac_mcq_outputChallenges_om_c_swap_vars"),
      outputMasterSolvedIds = emptySet(),
      successfulPrograms = 0
    )
    assertEquals(15, PbrainXpCalculator.computeBreakdown(legacyTelemetry).outputMasterXp)

    // Record canonical ID directly via tracker (simulates migrating/re-solving the same challenge)
    PbrainActivityTracker.recordOutputMasterSolved("om_c_swap_vars", "Arithmetic In-Place Swap", com.example.model.CompilerLanguage.C)
    PbrainActivityTracker.recordOutputMasterSolved("OM_C_SWAP_VARS", "Arithmetic In-Place Swap", com.example.model.CompilerLanguage.C)
    PbrainActivityTracker.recordOutputMasterSolved("prac_mcq_outputChallenges_om_c_swap_vars", "Arithmetic In-Place Swap", com.example.model.CompilerLanguage.C)

    val breakdown = PbrainXpCalculator.computeBreakdown(PbrainActivityTracker.telemetryFlow.value)
    assertEquals(1, breakdown.outputMasterSolvedCount)
    assertEquals(15, breakdown.outputMasterXp)
    assertEquals(0, breakdown.practiceSolvedCount)
    assertEquals(15, breakdown.totalXp)
  }

  @Test
  fun outputMasterRoutesIndependentlyUnderPracticeTabWithCleanBack() {
    val vm = PbrainViewModel()
    vm.navigateFromBottomBar(Screen.CodingPractice())
    vm.navigateTo(Screen.OutputMaster)

    assertEquals(Screen.OutputMaster, vm.uiState.value.currentScreen)
    assertEquals(PbrainBottomTab.PRACTICE, activeBottomTabFor(vm.uiState.value.currentScreen))

    val popped = vm.navigateBack()
    assertTrue(popped)
    assertEquals(Screen.CodingPractice(), vm.uiState.value.currentScreen)
  }
}
