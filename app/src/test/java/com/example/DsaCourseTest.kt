package com.example

import android.app.Application
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.GlobalCourseSearchRepository
import com.example.data.PbrainRepository
import com.example.data.dsa.DsaRepository
import com.example.data.dsa.DsaVisualizerEnginePart1
import com.example.data.dsa.DsaVisualizerEnginePart2
import com.example.model.CompilerLanguage
import com.example.model.DsaCourseTab
import com.example.model.DsaPracticeCategory
import com.example.model.DsaTopicId
import com.example.model.DsaVisSpeed
import com.example.model.GlobalSearchCourseFilter
import com.example.model.Screen
import com.example.network.CodeExecutionResult
import com.example.ui.navigation.AppNavigation
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.dsa.DsaCourseHubScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.DsaCourseViewModel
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
class DsaCourseTest {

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
  fun `all 15 DSA topics have all 14 curriculum sections and multi-language examples`() {
    val topics = DsaRepository.topics
    assertEquals(15, topics.size)
    assertEquals(DsaTopicId.entries.toSet(), topics.map { it.id }.toSet())

    val requiredLangs = setOf(
      CompilerLanguage.C,
      CompilerLanguage.CPP,
      CompilerLanguage.JAVA,
      CompilerLanguage.PYTHON
    )

    topics.forEach { topic ->
      assertTrue("${topic.id} introduction blank", topic.introduction.isNotBlank())
      assertTrue("${topic.id} definition blank", topic.definition.isNotBlank())
      assertTrue("${topic.id} features empty", topic.features.isNotEmpty())
      assertTrue("${topic.id} types empty", topic.types.isNotEmpty())
      assertTrue("${topic.id} advantages empty", topic.advantages.isNotEmpty())
      assertTrue("${topic.id} disadvantages empty", topic.disadvantages.isNotEmpty())
      assertTrue("${topic.id} applications empty", topic.applications.isNotEmpty())
      assertTrue("${topic.id} workingPrinciple blank", topic.workingPrinciple.isNotBlank())
      assertTrue("${topic.id} visualDemoCaption blank", topic.visualDemoCaption.isNotBlank())
      assertTrue("${topic.id} algorithmSteps empty", topic.algorithmSteps.isNotEmpty())
      assertTrue("${topic.id} pseudocode blank", topic.pseudocode.isNotBlank())
      assertTrue("${topic.id} timeComplexity blank", topic.timeComplexity.isNotBlank())
      assertTrue("${topic.id} spaceComplexity blank", topic.spaceComplexity.isNotBlank())
      assertEquals("${topic.id} missing languages", requiredLangs, topic.programmingExamples.map { it.language }.toSet())
      val javaEx = topic.programmingExamples.first { it.language == CompilerLanguage.JAVA }.code
      assertTrue("${topic.id} Java example must declare public class Main", javaEx.contains("public class Main"))
    }
  }

  @Test
  fun `all 37 practice problems (32 preserved plus 5 graph algorithm problems) exist across 8 categories in 4 languages`() {
    val problems = DsaRepository.practiceProblems
    assertEquals(37, problems.size)
    assertEquals((1..37).toList(), problems.map { it.number })
    assertEquals((1..37).map { "dsa_p$it" }, problems.map { it.id })

    assertEquals(5, problems.count { it.category == DsaPracticeCategory.ARRAYS })
    assertEquals(4, problems.count { it.category == DsaPracticeCategory.STRINGS })
    assertEquals(4, problems.count { it.category == DsaPracticeCategory.LINKED_LISTS })
    assertEquals(3, problems.count { it.category == DsaPracticeCategory.STACK })
    assertEquals(3, problems.count { it.category == DsaPracticeCategory.QUEUE })
    assertEquals(3, problems.count { it.category == DsaPracticeCategory.TREES })
    assertEquals(8, problems.count { it.category == DsaPracticeCategory.GRAPHS })
    assertEquals(7, problems.count { it.category == DsaPracticeCategory.SEARCHING_SORTING })

    val langs = listOf(CompilerLanguage.C, CompilerLanguage.CPP, CompilerLanguage.JAVA, CompilerLanguage.PYTHON)
    problems.forEach { prob ->
      assertTrue("${prob.id} missing test cases", prob.testCases.size >= 2)
      langs.forEach { lang ->
        assertTrue("${prob.id} starter blank for $lang", prob.starterCodeByLanguage[lang].orEmpty().isNotBlank())
        assertTrue("${prob.id} solution blank for $lang", prob.solutionCodeByLanguage[lang].orEmpty().isNotBlank())
      }
      assertTrue(
        "${prob.id} Java solution must use public class Main",
        prob.solutionCodeByLanguage[CompilerLanguage.JAVA].orEmpty().contains("public class Main")
      )
    }
  }

  @Test
  fun `every visualizer topic builds interactive multi-step trace and controls advance steps cleanly`() {
    DsaTopicId.entries.forEach { topicId ->
      val modes = DsaVisualizerEnginePart1.modesFor(topicId)
        .ifEmpty { DsaVisualizerEnginePart2.modesFor(topicId) }
        .ifEmpty { listOf("Default") }
      modes.forEach { mode ->
        val steps = DsaVisualizerEnginePart1.buildSteps(topicId, mode, "25", "23")
        assertTrue("$topicId / $mode produced fewer than 2 steps", steps.size >= 2)
      }
    }

    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = DsaCourseViewModel(app) { _, _, _ ->
      CodeExecutionResult(success = true, output = "89")
    }

    vm.openTopic(DsaTopicId.SORTING_ALGORITHMS)
    vm.selectVisualizerMode("Quick Sort")
    assertEquals(0, vm.uiState.value.visualizer.currentStepIndex)

    vm.nextStep()
    assertEquals(1, vm.uiState.value.visualizer.currentStepIndex)

    vm.previousStep()
    assertEquals(0, vm.uiState.value.visualizer.currentStepIndex)

    vm.setVisualizationSpeed(DsaVisSpeed.FAST)
    assertEquals(DsaVisSpeed.FAST, vm.uiState.value.visualizer.speed)

    vm.nextStep()
    vm.resetVisualization()
    assertEquals(0, vm.uiState.value.visualizer.currentStepIndex)
    assertFalse(vm.uiState.value.visualizer.isPlaying)
  }

  @Test
  fun `visual home displays cards, opens 14-section topic detail, and practice zone has zero MCQs`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = DsaCourseViewModel(app) { lang, _, stdin ->
      val expected = when {
        stdin.contains("-10") -> "-3"
        else -> "89"
      }
      CodeExecutionResult(success = true, language = lang, statusDescription = "Accepted", output = expected)
    }

    composeTestRule.setContent {
      DsaCourseHubScreen(onNavigateBack = {}, viewModel = vm)
    }
    composeTestRule.waitForIdle()

    // Verify Arrays card exists on Visual Home and open Topic Detail
    composeTestRule.onNodeWithTag("dsa_topic_card_arrays").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("dsa_explore_btn_arrays").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    assertEquals(DsaCourseTab.TOPIC_DETAIL, vm.uiState.value.activeTab)
    assertEquals(DsaTopicId.ARRAYS, vm.uiState.value.selectedTopicId)

    // Scroll to Visual Demonstration + controls + 14th section
    composeTestRule.onNodeWithTag("dsa_topic_detail_scroll")
      .performScrollToNode(hasTestTag("dsa_visualizer_stage"))
    composeTestRule.onNodeWithTag("dsa_visualizer_stage").assertIsDisplayed()
    composeTestRule.onNodeWithTag("dsa_vis_next_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(1, vm.uiState.value.visualizer.currentStepIndex)

    composeTestRule.onNodeWithTag("dsa_topic_detail_scroll")
      .performScrollToNode(hasTestTag("dsa_section_programming_examples"))
    composeTestRule.onNodeWithTag("dsa_section_programming_examples").assertIsDisplayed()

    // Switch to Practice Zone tab — strictly pure coding practice with zero RadioButtons / MCQs
    composeTestRule.onNodeWithTag("dsa_tab_practice").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(DsaCourseTab.PRACTICE, vm.uiState.value.activeTab)

    val radioButtons = composeTestRule.onAllNodes(
      SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
    ).fetchSemanticsNodes()
    assertEquals(0, radioButtons.size)

    // Load solution and run tests
    composeTestRule.onNodeWithTag("dsa_practice_solution_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_practice_test_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    assertEquals(2, vm.uiState.value.testCaseResults.size)
    assertTrue(vm.uiState.value.testCaseResults.all { it.passed })
    assertTrue(vm.uiState.value.solvedProblemIds.contains("dsa_p1"))
  }

  @Test
  fun `HomeScreen launcher, PbrainViewModel routing, and GlobalCourseSearch index DSA cleanly`() {
    val pbrainVm = PbrainViewModel()
    val dsaTopic = PbrainRepository.topics.first { it.id == "dsa" }
    pbrainVm.openTopic(dsaTopic)
    assertTrue(pbrainVm.uiState.value.currentScreen is Screen.DsaCourse)

    pbrainVm.navigateTo(Screen.Home)
    composeTestRule.setContent {
      HomeScreen(viewModel = pbrainVm, uiState = pbrainVm.uiState.value)
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_dsa_visual_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_dsa_open_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue(pbrainVm.uiState.value.currentScreen is Screen.DsaCourse)

    val dsaSearch = GlobalCourseSearchRepository.search("Binary Search", GlobalSearchCourseFilter.DSA)
    assertTrue(dsaSearch.results.isNotEmpty())
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h891dp")
  fun `full AppNavigation renders Home, Learn, Practice, all 15 DSA cards, animated Trees topic, and Practice editor`() {
    val pbrainVm = PbrainViewModel()
    composeTestRule.setContent {
      val uiState by pbrainVm.uiState.collectAsStateWithLifecycle()
      MyApplicationTheme(darkTheme = false) {
        AppNavigation(
          pbrainViewModel = pbrainVm,
          uiState = uiState,
          showStartingScreen = false,
          onStartingFinished = {}
        )
      }
    }
    composeTestRule.waitForIdle()

    // 1. HomeScreen displays prominent DSA Visual Studio launcher and opens DsaCourseHubScreen
    composeTestRule.onNodeWithTag("home_dsa_visual_card").performScrollTo().assertIsDisplayed()
    val launcherBounds = composeTestRule.onNodeWithTag("home_dsa_visual_card").getUnclippedBoundsInRoot()
    assertTrue("Home DSA card height must be > 0", launcherBounds.height.value > 0f)

    // Verify Practice Zone DSA card also renders on HomeScreen
    composeTestRule.onNodeWithTag("home_dsa_practice_card").performScrollTo().assertIsDisplayed()

    // Open DSA from HomeScreen launcher button
    composeTestRule.onNodeWithTag("home_dsa_visual_card").performScrollTo()
    val openBounds = composeTestRule.onNodeWithTag("home_dsa_open_button").performScrollTo().getUnclippedBoundsInRoot()
    composeTestRule.onNodeWithTag("home_dsa_open_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue(
      "Expected Screen.DsaCourse after click, got ${pbrainVm.uiState.value.currentScreen}, openBounds=$openBounds",
      pbrainVm.uiState.value.currentScreen is Screen.DsaCourse
    )
    composeTestRule.onNodeWithTag("dsa_course_hub_screen").assertIsDisplayed()

    // 2. Verify ALL 15 visual topic cards actually render with non-zero bounds inside DsaCourseHubScreen
    DsaTopicId.entries.forEach { topicId ->
      val cardTag = "dsa_topic_card_${topicId.id}"
      composeTestRule.onNodeWithTag(cardTag).performScrollTo().assertIsDisplayed()
      val bounds = composeTestRule.onNodeWithTag(cardTag).getUnclippedBoundsInRoot()
      assertTrue("$cardTag width should be > 0", bounds.width.value > 0f)
      assertTrue("$cardTag height should be > 0", bounds.height.value > 0f)
    }

    // 3. Click Trees topic card -> verify Topic Detail & animated Tree visualizer + 14 sections render
    composeTestRule.onNodeWithTag("dsa_explore_btn_trees").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_topic_detail_scroll")
      .performScrollToNode(hasTestTag("dsa_visualizer_stage"))
    composeTestRule.onNodeWithTag("dsa_visualizer_stage").assertIsDisplayed()
    val stageBounds = composeTestRule.onNodeWithTag("dsa_visualizer_stage").getUnclippedBoundsInRoot()
    assertTrue("Visualizer stage height must be > 0", stageBounds.height.value > 0f)
    composeTestRule.onNodeWithTag("dsa_vis_next_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_step_explanation_text").assertIsDisplayed()

    composeTestRule.onNodeWithTag("dsa_topic_detail_scroll")
      .performScrollToNode(hasTestTag("dsa_section_programming_examples"))
    composeTestRule.onNodeWithTag("dsa_section_programming_examples").assertIsDisplayed()
    composeTestRule.onNodeWithTag("dsa_example_lang_cpp").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    // 4. Switch to Practice Zone tab inside DsaCourseHubScreen -> verify editor renders with 0 MCQs
    composeTestRule.onNodeWithTag("dsa_tab_practice").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_practice_problem_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("dsa_practice_code_editor").performScrollTo().assertIsDisplayed()

    // 5. Navigate back to Home -> open Learn bottom bar -> filter "DSA" -> open DSA course
    pbrainVm.navigateTo(Screen.Home)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_learn").performClick()
    composeTestRule.waitForIdle()
    assertEquals(Screen.Learn, pbrainVm.uiState.value.currentScreen)
    composeTestRule.onNodeWithText("DSA").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("topic_card_dsa").assertIsDisplayed()
    composeTestRule.onNodeWithTag("topic_card_dsa").performClick()
    composeTestRule.waitForIdle()
    assertTrue(pbrainVm.uiState.value.currentScreen is Screen.DsaCourse)
    composeTestRule.onNodeWithTag("dsa_course_hub_screen").assertIsDisplayed()

    // 6. Navigate to Practice bottom bar -> tap DSA Practice banner -> lands on DsaPracticeTab
    pbrainVm.navigateTo(Screen.Home)
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_practice").performClick()
    composeTestRule.waitForIdle()
    assertTrue(pbrainVm.uiState.value.currentScreen is Screen.CodingPractice)
    composeTestRule.onNodeWithTag("practice_dsa_banner").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_practice_scroll").assertIsDisplayed()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h891dp")
  fun `output panel separates verdict from actual stdout across Accepted Wrong Answer Compile Runtime TLE and Custom Input`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    var nextResult = CodeExecutionResult(
      success = true,
      language = CompilerLanguage.PYTHON,
      compilerVersion = "Python (3.8.1)",
      statusId = 3,
      statusDescription = "Accepted",
      exitStatus = "0",
      output = "Line 1: 89\n  Indented: ok\n",
      executionTimeSeconds = "0.024",
      memoryKb = 3456
    )
    var capturedStdin = ""

    val vm = DsaCourseViewModel(app) { _, _, stdin ->
      capturedStdin = stdin
      nextResult
    }

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        com.example.ui.screens.dsa.DsaPracticeTab(
          viewModel = vm,
          uiState = vm.uiState.collectAsStateWithLifecycle().value
        )
      }
    }
    composeTestRule.waitForIdle()

    // 1. Accepted verdict MUST still display actual stdout verbatim (with indentation & line breaks)
    nextResult = CodeExecutionResult(
      success = true,
      language = CompilerLanguage.PYTHON,
      compilerVersion = "Python (3.8.1)",
      statusId = 3,
      statusDescription = "Accepted",
      exitStatus = "0",
      output = "  89\nLine2",
      executionTimeSeconds = "0.024"
    )
    // Use multiline problem ("Implement stack" dsa_p14) or dsa_p1; check Wrong Answer vs Accepted
    vm.selectPracticeProblem("dsa_p14")
    vm.loadSolutionCode()
    nextResult = nextResult.copy(output = "20\n20\n10")
    composeTestRule.onNodeWithTag("dsa_practice_run_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    assertEquals(com.example.ui.viewmodel.DsaExecutionVerdict.ACCEPTED, vm.uiState.value.verdict)
    assertEquals("20\n20\n10", vm.uiState.value.programOutput)
    composeTestRule.onNodeWithTag("dsa_practice_explanation_card").performScrollTo()
    composeTestRule.onNodeWithTag("dsa_output_verdict_badge").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("dsa_practice_stdout_text").assertIsDisplayed().assertTextEquals("20\n20\n10")
    composeTestRule.onNodeWithTag("dsa_output_verdict_badge").assertTextEquals("Accepted")

    // Check Execution Details shows time & exit code when available
    composeTestRule.onNodeWithTag("dsa_output_tab_details").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_execution_details_panel").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("dsa_detail_value_execution_time").performScrollTo().assertTextEquals("0.024 s")
    composeTestRule.onNodeWithTag("dsa_detail_value_exit_code").performScrollTo().assertTextEquals("0")

    // 2. Wrong Answer when Judge0 exits 0 cleanly but output differs from expected
    nextResult = CodeExecutionResult(
      success = true,
      language = CompilerLanguage.PYTHON,
      statusId = 3,
      statusDescription = "Accepted",
      exitStatus = "0",
      output = "  999\n    wrong",
      executionTimeSeconds = null
    )
    composeTestRule.onNodeWithTag("dsa_practice_run_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    assertEquals(com.example.ui.viewmodel.DsaExecutionVerdict.WRONG_ANSWER, vm.uiState.value.verdict)
    assertEquals("  999\n    wrong", vm.uiState.value.programOutput)
    composeTestRule.onNodeWithTag("dsa_practice_explanation_card").performScrollTo()
    composeTestRule.onNodeWithTag("dsa_output_verdict_badge").performScrollTo().assertTextEquals("Wrong Answer")
    composeTestRule.onNodeWithTag("dsa_practice_stdout_text").assertIsDisplayed().assertTextEquals("  999\n    wrong")

    // Check Execution Details omits Execution Time when null
    composeTestRule.onNodeWithTag("dsa_output_tab_details").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(null, vm.uiState.value.executionTimeSeconds)
    composeTestRule.onNodeWithTag("dsa_detail_value_execution_time").assertDoesNotExist()

    // 3. Compilation Error
    nextResult = CodeExecutionResult(
      success = false,
      language = CompilerLanguage.C,
      statusId = 6,
      statusDescription = "Compilation Error",
      exitStatus = "compile_error",
      compilerError = "main.c:4:5: error: expected ';' before 'return'"
    )
    composeTestRule.onNodeWithTag("dsa_practice_run_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(com.example.ui.viewmodel.DsaExecutionVerdict.COMPILATION_ERROR, vm.uiState.value.verdict)
    composeTestRule.onNodeWithTag("dsa_practice_explanation_card").performScrollTo()
    composeTestRule.onNodeWithTag("dsa_practice_error_panel").performScrollTo().assertIsDisplayed()

    // 4. Runtime Error
    nextResult = CodeExecutionResult(
      success = false,
      language = CompilerLanguage.PYTHON,
      statusId = 11,
      statusDescription = "Runtime Error (NZEC)",
      exitStatus = "11",
      runtimeError = "IndexError: pop from empty list"
    )
    composeTestRule.onNodeWithTag("dsa_practice_run_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(com.example.ui.viewmodel.DsaExecutionVerdict.RUNTIME_ERROR, vm.uiState.value.verdict)
    assertEquals("11", vm.uiState.value.exitCode)

    // 5. Time Limit Exceeded
    nextResult = CodeExecutionResult(
      success = false,
      language = CompilerLanguage.CPP,
      statusId = 5,
      statusDescription = "Time Limit Exceeded",
      exitStatus = "timeout",
      runtimeError = "Execution exceeded time limit (TLE).",
      executionTimeSeconds = "5.000"
    )
    composeTestRule.onNodeWithTag("dsa_practice_run_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(com.example.ui.viewmodel.DsaExecutionVerdict.TIME_LIMIT_EXCEEDED, vm.uiState.value.verdict)

    // 6. Custom Input Tab testing
    composeTestRule.onNodeWithTag("dsa_output_tab_custom_input").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    vm.updateStdinInput("3\nPUSH 77\nPEEK\nPOP")
    nextResult = CodeExecutionResult(
      success = true,
      language = CompilerLanguage.PYTHON,
      statusId = 3,
      statusDescription = "Accepted",
      exitStatus = "0",
      output = "77\n77",
      executionTimeSeconds = "0.019"
    )
    composeTestRule.onNodeWithTag("dsa_practice_run_custom_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals("3\nPUSH 77\nPEEK\nPOP", capturedStdin)
    assertEquals(com.example.ui.viewmodel.DsaExecutionVerdict.EXECUTED, vm.uiState.value.verdict)
    assertEquals("77\n77", vm.uiState.value.programOutput)
    composeTestRule.onNodeWithTag("dsa_practice_explanation_card").performScrollTo()
    composeTestRule.onNodeWithTag("dsa_output_verdict_badge").performScrollTo().assertTextEquals("Executed")
    composeTestRule.onNodeWithTag("dsa_practice_stdout_text").assertIsDisplayed().assertTextEquals("77\n77")

    // 7. Clear Output button resets output panel cleanly
    composeTestRule.onNodeWithTag("dsa_practice_clear_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals("", vm.uiState.value.programOutput)
    assertEquals(com.example.ui.viewmodel.DsaExecutionVerdict.IDLE, vm.uiState.value.verdict)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h891dp")
  fun `expandable test cases show Input Expected Output and Actual Output for C Cpp Java Python`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    // Test Array traversal (dsa_p3), String reversal (dsa_p6), Stack (dsa_p14), Queue (dsa_p17)
    val vm = DsaCourseViewModel(app) { lang, _, stdin ->
      val out = when {
        stdin == "5\n1 2 3 4 5" -> "5 4 3 2 1"
        stdin == "4\n10 20 30 40" -> "40 30 20 10"
        stdin == "algorithm" -> "mhtirogla"
        stdin == "pbrain" -> "niarbp"
        stdin == "5\nPUSH 10\nPUSH 20\nPEEK\nPOP\nPOP" -> "20\n20\n10"
        stdin == "3\nPOP\nPUSH 7\nPEEK" -> "EMPTY\n7"
        stdin == "5\nENQ 10\nENQ 20\nFRONT\nDEQ\nDEQ" -> "10\n10\n20"
        stdin == "3\nDEQ\nENQ 55\nFRONT" -> "EMPTY\n55"
        else -> "unexpected"
      }
      CodeExecutionResult(
        success = true,
        language = lang,
        compilerVersion = lang.defaultCompilerVersion,
        statusId = 3,
        statusDescription = "Accepted",
        exitStatus = "0",
        output = out,
        executionTimeSeconds = "0.015"
      )
    }

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        com.example.ui.screens.dsa.DsaPracticeTab(
          viewModel = vm,
          uiState = vm.uiState.collectAsStateWithLifecycle().value
        )
      }
    }
    composeTestRule.waitForIdle()

    // Run across C, C++, Java, Python for key DSA categories
    val checks = listOf(
      "dsa_p3" to CompilerLanguage.C,
      "dsa_p6" to CompilerLanguage.CPP,
      "dsa_p14" to CompilerLanguage.JAVA,
      "dsa_p17" to CompilerLanguage.PYTHON
    )
    checks.forEach { (problemId, lang) ->
      vm.selectPracticeProblem(problemId)
      vm.selectPracticeLanguage(lang)
      vm.loadSolutionCode()
      composeTestRule.onNodeWithTag("dsa_practice_test_btn").performScrollTo().performClick()
      composeTestRule.waitForIdle()
      assertEquals(com.example.ui.viewmodel.DsaExecutionVerdict.ACCEPTED, vm.uiState.value.verdict)
      assertEquals(2, vm.uiState.value.passedTestCasesCount)
      assertEquals(2, vm.uiState.value.totalTestCasesCount)
    }

    // Expand Test Case #1 card and verify Input, Expected Output, and Actual Output appear
    composeTestRule.onNodeWithTag("dsa_test_case_card_1").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_test_case_details_1").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Input (stdin)").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Expected Output").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Actual Output").performScrollTo().assertIsDisplayed()
  }
}
