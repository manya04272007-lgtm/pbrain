package com.example

import android.app.Application
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.model.CompilerLanguage
import com.example.model.CyberSecurityTab
import com.example.network.CodeExecutionResult
import com.example.ui.screens.cybersecurity.CyberSecurityCourseHubScreen
import com.example.ui.screens.cybersecurity.highlightCyberWalkthroughPython
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CyberSecurityViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h891dp")
class CyberAlgorithmWalkthroughUiTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private val testDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun `python walkthrough syntax highlighter styles base white keywords strings and light green comments`() {
    val sample = """
      import math
      # Calculate threshold
      def check_score(val):
          color = "#DC2626"
          if val > 10:
              return True
          return False
    """.trimIndent()

    val annotated = highlightCyberWalkthroughPython(sample)

    fun colorAt(token: String): Color? {
      val start = sample.indexOf(token)
      assertTrue("Token '$token' not found in sample", start >= 0)
      val end = start + token.length
      val matching = annotated.spanStyles.filter { it.start <= start && it.end >= end && it.item.color != Color.Unspecified }
      return matching.lastOrNull()?.item?.color
    }

    assertEquals(Color(0xFFFF7B72), colorAt("import"))
    assertEquals(Color(0xFFFF7B72), colorAt("def"))
    assertEquals(Color(0xFFFF7B72), colorAt("if"))
    assertEquals(Color(0xFFFF7B72), colorAt("return"))
    assertEquals(Color(0xFFFF7B72), colorAt("True"))
    assertEquals(Color(0xFF7EE787), colorAt("# Calculate threshold"))
    assertEquals(Color(0xFFA5D6FF), colorAt("\"#DC2626\""))
    assertEquals(Color(0xFFFFFFFF), colorAt("val"))
  }

  @Test
  fun `dark algorithm and code walkthrough sections render visibly on mobile in light theme and toggle cleanly`() {
    verifySectionsForTheme(darkTheme = false)
  }

  @Test
  fun `dark algorithm and code walkthrough sections render visibly on mobile in dark theme without affecting output`() {
    verifySectionsForTheme(darkTheme = true)
  }

  private fun verifySectionsForTheme(darkTheme: Boolean) {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = CyberSecurityViewModel(app) { _, _ ->
      CodeExecutionResult(
        success = true,
        language = CompilerLanguage.PYTHON,
        statusDescription = "Accepted",
        output = "Entropy check complete"
      )
    }

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = darkTheme, dynamicColor = false) {
        CyberSecurityCourseHubScreen(
          onNavigateBack = {},
          initialTab = CyberSecurityTab.PYTHON_LABS,
          viewModel = vm
        )
      }
    }
    composeTestRule.waitForIdle()

    fun scrollToLabNode(tag: String) {
      composeTestRule.onNodeWithTag("cyber_python_labs_list")
        .performScrollToNode(hasTestTag(tag))
      composeTestRule.waitForIdle()
    }

    // 0. Verify Header card, Python code & stdin editors, and Theory card render visibly
    scrollToLabNode("cyber_py_header_card")
    composeTestRule.onNodeWithTag("cyber_py_header_card").assertIsDisplayed()
    scrollToLabNode("cyber_py_runner_card")
    composeTestRule.onNodeWithTag("cyber_py_code_editor").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("cyber_py_stdin_editor").performScrollTo().assertIsDisplayed()
    scrollToLabNode("cyber_py_section_theory")
    composeTestRule.onNodeWithTag("cyber_py_section_theory").assertIsDisplayed()

    // 1. Verify Algorithm dark card & content
    scrollToLabNode("cyber_py_section_algorithm")
    composeTestRule.onNodeWithTag("cyber_py_section_algorithm").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cyber_py_algorithm_toggle").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("cyber_py_algorithm_heading", useUnmergedTree = true).assertIsDisplayed()
    composeTestRule.onNodeWithText("Algorithm", useUnmergedTree = true).assertIsDisplayed()
    composeTestRule.onNodeWithTag("cyber_py_algorithm_block").performScrollTo().assertIsDisplayed()
    val algoBounds = composeTestRule.onNodeWithTag("cyber_py_algorithm_block").getUnclippedBoundsInRoot()
    assertTrue("Algorithm block width should be > 200dp", (algoBounds.right - algoBounds.left) > 200.dp)
    assertTrue("Algorithm block height should be > 40dp", (algoBounds.bottom - algoBounds.top) > 40.dp)

    // Toggle Algorithm independently
    composeTestRule.onNodeWithTag("cyber_py_algorithm_toggle").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cyber_py_algorithm_block").assertDoesNotExist()
    composeTestRule.onNodeWithTag("cyber_py_algorithm_toggle").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cyber_py_algorithm_block").performScrollTo().assertIsDisplayed()

    // 2. Verify Code Walkthrough dark card, steps, line numbers & syntax-highlighted code
    scrollToLabNode("cyber_py_section_walkthrough")
    composeTestRule.onNodeWithTag("cyber_py_section_walkthrough").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cyber_py_walkthrough_toggle").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("cyber_py_walkthrough_heading", useUnmergedTree = true).assertIsDisplayed()
    composeTestRule.onNodeWithText("Code Walkthrough", useUnmergedTree = true).assertIsDisplayed()
    composeTestRule.onNodeWithTag("cyber_py_walkthrough_block").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("cyber_py_walkthrough_code_block").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("cyber_py_walkthrough_line_numbers").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("cyber_py_walkthrough_code_text").performScrollTo().assertIsDisplayed()
    val codeBounds = composeTestRule.onNodeWithTag("cyber_py_walkthrough_code_text").getUnclippedBoundsInRoot()
    assertTrue("Code text height should be > 80dp", (codeBounds.bottom - codeBounds.top) > 80.dp)

    // Toggle Code Walkthrough independently
    composeTestRule.onNodeWithTag("cyber_py_walkthrough_toggle").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cyber_py_walkthrough_block").assertDoesNotExist()
    composeTestRule.onNodeWithTag("cyber_py_walkthrough_toggle").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cyber_py_walkthrough_block").performScrollTo().assertIsDisplayed()

    // Verify Copy to Clipboard button in top-right corner of Code Walkthrough
    composeTestRule.onNodeWithTag("cyber_py_walkthrough_toggle").performScrollTo().assertIsDisplayed()
    val copyBtnNode = composeTestRule.onNodeWithTag("cyber_py_walkthrough_copy_btn")
    copyBtnNode.assertIsDisplayed()
    val headingBounds = composeTestRule.onNodeWithTag("cyber_py_walkthrough_heading", useUnmergedTree = true)
      .getUnclippedBoundsInRoot()
    val copyBounds = copyBtnNode.getUnclippedBoundsInRoot()
    assertTrue("Copy button should be in the top-right corner to the right of heading", copyBounds.left >= headingBounds.right)

    copyBtnNode.performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Copied", useUnmergedTree = true).assertIsDisplayed()
    composeTestRule.onNodeWithTag("cyber_py_walkthrough_block").assertIsDisplayed()

    val cm = app.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    val clipped = cm.primaryClip?.getItemAt(0)?.text?.toString()
    val expectedCode = vm.pythonLabs.first { it.id == vm.uiState.value.selectedPythonLabId }.sourceCode.trimEnd()
    assertEquals(expectedCode, clipped)

    // Existing Run / Output section remains completely intact
    scrollToLabNode("cyber_py_runner_card")
    composeTestRule.onNodeWithTag("cyber_py_run_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000L) {
      !vm.uiState.value.isPythonLabRunning && vm.uiState.value.pythonLabOutput.isNotBlank()
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cyber_py_output_card").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `cyber practice zone renders problem card editors and explanation visibly in dark theme`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = CyberSecurityViewModel(app) { _, _ ->
      CodeExecutionResult(
        success = true,
        language = CompilerLanguage.PYTHON,
        statusDescription = "Accepted",
        output = "OK"
      )
    }

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = true, dynamicColor = false) {
        CyberSecurityCourseHubScreen(
          onNavigateBack = {},
          initialTab = CyberSecurityTab.PRACTICE,
          viewModel = vm
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("cyber_codelab_problem_card").performScrollTo().assertIsDisplayed()
    val problemBounds = composeTestRule.onNodeWithTag("cyber_codelab_problem_card").getUnclippedBoundsInRoot()
    assertTrue("Problem card height should be > 60dp", (problemBounds.bottom - problemBounds.top) > 60.dp)

    composeTestRule.onNodeWithTag("cyber_codelab_stdin_editor").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("cyber_codelab_code_editor").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cyber_codelab_explanation_card").performScrollTo().assertIsDisplayed()
    val explanationBounds = composeTestRule.onNodeWithTag("cyber_codelab_explanation_card").getUnclippedBoundsInRoot()
    assertTrue("Explanation card height should be > 40dp", (explanationBounds.bottom - explanationBounds.top) > 40.dp)
  }
}
