package com.example

import android.app.Application
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.cyber.CyberSecurityAssessmentsData
import com.example.data.cyber.CyberSecurityCodeSamplesPart2
import com.example.data.cyber.CyberSecurityInfoTopicsData
import com.example.model.CompilerLanguage
import com.example.model.CyberDashboardCategory
import com.example.model.CyberPracticeDifficulty
import com.example.model.CyberSecurityTab
import com.example.model.CyberSimScenario
import com.example.model.CyberTimeRange
import com.example.network.CodeExecutionResult
import com.example.network.Judge0CompilerService
import com.example.ui.screens.cybersecurity.CyberSecurityCourseHubScreen
import com.example.ui.viewmodel.CyberSecurityViewModel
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
class CyberSecurityDashboardAndPracticeTest {

  private val testDispatcher = UnconfinedTestDispatcher()

  @get:Rule
  val composeTestRule = createComposeRule()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun `information zone contains all 16 required topics with 7 structured sections and renders cleanly`() {
    val topics = CyberSecurityInfoTopicsData.topics
    assertEquals(16, topics.size)
    topics.forEach { topic ->
      assertTrue("${topic.id} missing definition", topic.definition.isNotBlank())
      assertTrue("${topic.id} missing explanation", topic.explanation.isNotBlank())
      assertTrue("${topic.id} missing features", topic.features.isNotEmpty())
      assertTrue("${topic.id} missing advantages", topic.advantages.isNotEmpty())
      assertTrue("${topic.id} missing applications", topic.applications.isNotEmpty())
      assertTrue("${topic.id} missing realWorldExamples", topic.realWorldExamples.isNotEmpty())
      assertTrue("${topic.id} missing importantConcepts", topic.importantConcepts.isNotEmpty())
    }

    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = CyberSecurityViewModel(app) { _, _ ->
      CodeExecutionResult(success = true, language = CompilerLanguage.PYTHON, output = "OK")
    }

    composeTestRule.setContent {
      CyberSecurityCourseHubScreen(
        onNavigateBack = {},
        initialTab = CyberSecurityTab.INFO,
        viewModel = vm
      )
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("cyber_info_zone_list")
      .performScrollToNode(hasTestTag("cyber_info_topic_card_info_01_intro"))
    composeTestRule.onNodeWithTag("cyber_info_topic_card_info_01_intro").assertIsDisplayed()

    composeTestRule.onNodeWithTag("cyber_info_zone_list")
      .performScrollToNode(hasTestTag("cyber_info_search_input"))
    composeTestRule.onNodeWithTag("cyber_info_topic_chip_info_10_cryptography")
      .performScrollTo()
      .performClick()
    composeTestRule.waitForIdle()
    assertEquals("info_10_cryptography", vm.uiState.value.selectedInfoTopicId)
    composeTestRule.onNodeWithTag("cyber_info_zone_list")
      .performScrollToNode(hasTestTag("cyber_info_topic_card_info_10_cryptography"))
    composeTestRule.onNodeWithTag("cyber_info_topic_card_info_10_cryptography").assertIsDisplayed()
  }

  @Test
  fun `dashboard renders all 6 stat cards, 7 charts, disclaimer, filters, and simulation controls`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = CyberSecurityViewModel(app) { _, _ ->
      CodeExecutionResult(success = true, language = CompilerLanguage.PYTHON, output = "OK")
    }

    composeTestRule.setContent {
      CyberSecurityCourseHubScreen(
        onNavigateBack = {},
        initialTab = CyberSecurityTab.DASHBOARD,
        viewModel = vm
      )
    }
    composeTestRule.waitForIdle()

    fun scrollDashTo(tag: String) {
      composeTestRule.onNodeWithTag("cyber_dashboard_list")
        .performScrollToNode(hasTestTag(tag))
      composeTestRule.waitForIdle()
    }

    scrollDashTo("cyber_sim_disclaimer")
    composeTestRule.onNodeWithTag("cyber_sim_disclaimer").assertIsDisplayed()

    val statTags = listOf(
      "cyber_stat_network_events",
      "cyber_stat_detected_threats",
      "cyber_stat_blocked_connections",
      "cyber_stat_suspicious_logins",
      "cyber_stat_malware_analyzed",
      "cyber_stat_overall_risk"
    )
    statTags.forEach { tag ->
      scrollDashTo(tag)
      composeTestRule.onNodeWithTag(tag).assertIsDisplayed()
    }

    val snap = vm.uiState.value.dashboardSnapshot
    val stats = vm.uiState.value.dashboardStats
    assertEquals(snap.networkTraffic.sumOf { (it.incomingMb + it.outgoingMb).toInt() }, stats.totalNetworkEvents)
    assertEquals(snap.threatDetection.sumOf { it.detectedCount }, stats.detectedThreats)
    assertEquals(snap.firewallActivity.sumOf { it.blockedCount }, stats.blockedConnections)
    assertEquals(snap.loginActivity.sumOf { it.suspiciousCount }, stats.suspiciousLoginEvents)
    assertEquals(snap.malwareDistribution.sumOf { it.count }, stats.malwareSamplesAnalyzed)

    val chartTags = listOf(
      "cyber_chart_network_traffic",
      "cyber_chart_threat_detection",
      "cyber_chart_attack_stats",
      "cyber_chart_firewall_activity",
      "cyber_chart_malware_detection",
      "cyber_chart_login_activity",
      "cyber_chart_security_risk"
    )
    chartTags.forEach { tag ->
      scrollDashTo(tag)
      composeTestRule.onNodeWithTag(tag).assertIsDisplayed()
    }

    scrollDashTo("cyber_dash_range_d7")
    composeTestRule.onNodeWithTag("cyber_dash_range_d7").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(CyberTimeRange.D7, vm.uiState.value.selectedTimeRange)

    composeTestRule.onNodeWithTag("cyber_dash_cat_malware").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(CyberDashboardCategory.MALWARE, vm.uiState.value.selectedDashboardCategory)

    scrollDashTo("cyber_simulation_zone_card")
    val beforeTick = vm.uiState.value.simulationTick
    composeTestRule.onNodeWithTag("cyber_sim_scenario_suspicious_login").performScrollTo().performClick()
    assertEquals(CyberSimScenario.SUSPICIOUS_LOGIN, vm.uiState.value.selectedSimScenario)

    composeTestRule.onNodeWithTag("cyber_sim_step_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(beforeTick + 1, vm.uiState.value.simulationTick)

    composeTestRule.onNodeWithTag("cyber_sim_clear_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(0, vm.uiState.value.dashboardStats.totalNetworkEvents)
    assertEquals(0, vm.uiState.value.dashboardStats.detectedThreats)
    assertEquals("Idle (Cleared)", vm.uiState.value.dashboardStats.overallRiskLabel)

    composeTestRule.onNodeWithTag("cyber_sim_reset_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(vm.uiState.value.dashboardStats.totalNetworkEvents > 0)
  }

  @Test
  fun `practice zone is pure coding only with zero MCQs and all 23 multi-language exercises`() {
    val samples = CyberSecurityCodeSamplesPart2.allSamples
    assertEquals(23, samples.size)
    assertEquals(10, samples.count { it.language == CompilerLanguage.PYTHON })
    assertEquals(5, samples.count { it.language == CompilerLanguage.C })
    assertEquals(4, samples.count { it.language == CompilerLanguage.JAVA })
    assertEquals(4, samples.count { it.language == CompilerLanguage.BASH })
    samples.forEach { sample ->
      assertTrue("${sample.id} missing learningObjective", sample.learningObjective.isNotBlank())
      assertTrue("${sample.id} missing starterSkeleton", sample.starterSkeleton.isNotBlank())
      assertTrue("${sample.id} missing sourceCode", sample.sourceCode.isNotBlank())
      assertTrue("${sample.id} missing expectedOutput", sample.expectedOutput.isNotBlank())
      assertTrue("${sample.id} missing explanation", sample.explanation.isNotBlank())
    }

    val app = ApplicationProvider.getApplicationContext<Application>()
    var returnFailure = false
    val vm = CyberSecurityViewModel(
      application = app,
      pythonExecutor = { _, _ ->
        if (returnFailure) {
          CodeExecutionResult(
            success = false,
            language = CompilerLanguage.PYTHON,
            statusDescription = "Runtime Error (NZEC)",
            runtimeError = "SyntaxError: invalid syntax"
          )
        } else {
          CodeExecutionResult(
            success = true,
            language = CompilerLanguage.PYTHON,
            statusDescription = "Accepted",
            output = "Output matches expected result"
          )
        }
      },
      multiLangExecutor = { lang, _, _ ->
        if (returnFailure) {
          CodeExecutionResult(
            success = false,
            language = lang,
            statusDescription = "Compilation Error",
            compilerError = "error: expected ';' before 'return'"
          )
        } else {
          CodeExecutionResult(
            success = true,
            language = lang,
            statusDescription = "Accepted",
            output = "Program Output OK"
          )
        }
      }
    )

    composeTestRule.setContent {
      CyberSecurityCourseHubScreen(
        onNavigateBack = {},
        initialTab = CyberSecurityTab.PRACTICE,
        viewModel = vm
      )
    }
    composeTestRule.waitForIdle()

    // Ensure NO RadioButtons / MCQs exist inside the Practice Zone UI
    composeTestRule.onAllNodes(
      SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
    ).assertCountEquals(0)

    // Filter to Java samples
    composeTestRule.onNodeWithTag("cyber_codelab_lang_java").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(CompilerLanguage.JAVA, vm.uiState.value.selectedCodeLanguageFilter)
    assertTrue(vm.uiState.value.selectedCodeSampleId.startsWith("cs_code_java_"))

    // Switch back to Python and filter difficulty
    composeTestRule.onNodeWithTag("cyber_codelab_lang_python").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cyber_codelab_diff_hard").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(CyberPracticeDifficulty.HARD, vm.uiState.value.selectedCodeDifficultyFilter)
    composeTestRule.onNodeWithTag("cyber_codelab_diff_all").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    // Switch to Starter skeleton -> Load Sample -> Run Success -> Clear -> Run Error
    composeTestRule.onNodeWithTag("cyber_codelab_starter_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(vm.uiState.value.isShowingStarterSkeleton)

    composeTestRule.onNodeWithTag("cyber_codelab_load_sample_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertFalse(vm.uiState.value.isShowingStarterSkeleton)

    composeTestRule.onNodeWithTag("cyber_codelab_run_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cyber_codelab_output_card").performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("cyber_codelab_clear_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(vm.uiState.value.codeSampleOutput.isBlank())

    returnFailure = true
    composeTestRule.onNodeWithTag("cyber_codelab_run_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cyber_codelab_error_panel").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `quiz topics and 11 interview topics are complete and filterable`() {
    val questions = CyberSecurityAssessmentsData.quizQuestions
    assertEquals(24, questions.size)
    assertTrue(questions.all { it.options.size == 4 && it.explanation.isNotBlank() && it.topicTag.isNotBlank() })

    val interviews = CyberSecurityAssessmentsData.interviewQuestions
    val categories = interviews.map { it.category }.toSet()
    val requiredTopics = listOf(
      "Network Defense",
      "Firewall",
      "Encryption",
      "Authentication",
      "Malware",
      "Vulnerabilities",
      "Threat Detection",
      "SIEM",
      "Linux Security",
      "Ethical Hacking",
      "SOC / Incident Response"
    )
    requiredTopics.forEach { topic ->
      assertTrue("Missing interview topic: $topic", categories.contains(topic))
    }

    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = CyberSecurityViewModel(app) { _, _ ->
      CodeExecutionResult(success = true, language = CompilerLanguage.PYTHON, output = "")
    }
    vm.selectQuizTopicTag("Malware")
    assertTrue(vm.filteredQuizQuestions().isNotEmpty())
    assertTrue(vm.filteredQuizQuestions().all { it.topicTag == "Malware" })
  }

  @Test
  fun `execute representative Python C Java and Bash security samples via Judge0`(): Unit = runBlocking(Dispatchers.IO) {
    val representativeIds = listOf(
      "cs_code_py_ip",
      "cs_code_py_hash_gen",
      "cs_code_py_crypto",
      "cs_code_c_auth",
      "cs_code_c_files",
      "cs_code_java_password",
      "cs_code_java_encryption",
      "cs_code_bash_perms",
      "cs_code_bash_secinfo"
    )
    val failures = mutableListOf<String>()
    representativeIds.forEach { id ->
      val sample = CyberSecurityCodeSamplesPart2.allSamples.first { it.id == id }
      val result = Judge0CompilerService.executeProgram(
        language = sample.language,
        code = sample.sourceCode,
        stdin = sample.sampleInput
      )
      if (!result.success || result.output.isBlank()) {
        failures += "${sample.id} (${sample.language}): status=${result.statusDescription}, err=${result.compilerError} ${result.runtimeError}, out=${result.output}"
      }
      delay(350)
    }
    assertTrue("Sample execution failures:\n${failures.joinToString("\n")}", failures.isEmpty())
  }
}
