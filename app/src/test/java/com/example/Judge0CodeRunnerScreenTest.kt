package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import com.example.model.CompilerLanguage
import com.example.model.Screen
import com.example.network.CodeExecutionResult
import com.example.network.Judge0CompilerService
import com.example.network.ResolvedJudge0Language
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.Judge0CodeRunnerScreen
import com.example.ui.viewmodel.Judge0PlaygroundViewModel
import com.example.ui.viewmodel.PbrainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class Judge0CodeRunnerScreenTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `verify language selection presets empty validation and run history on UI`() {
    var executedLang: CompilerLanguage? = null
    var executedCode = ""
    var executedStdin = ""

    val vm = Judge0PlaygroundViewModel(
      codeExecutor = { lang, code, stdin ->
        executedLang = lang
        executedCode = code
        executedStdin = stdin
        CodeExecutionResult(
          success = true,
          language = lang,
          compilerVersion = lang.defaultCompilerVersion,
          statusId = 3,
          statusDescription = "Accepted",
          exitStatus = "0",
          output = "42\n",
          executionTimeSeconds = "0.014",
          memoryKb = 4096,
          submissionToken = "tok-12345678"
        )
      },
      languagesFetcher = {
        Result.success(
          mapOf(
            CompilerLanguage.JAVA to ResolvedJudge0Language(
              language = CompilerLanguage.JAVA,
              judge0Id = 91,
              compilerVersionName = "Java (JDK 17.0.6 Synced)"
            )
          )
        )
      },
      observeApiErrors = false
    )

    var navigatedBack = false
    composeTestRule.setContent {
      Judge0CodeRunnerScreen(
        initialLanguage = CompilerLanguage.PYTHON,
        onNavigateBack = { navigatedBack = true },
        playgroundViewModel = vm
      )
    }
    composeTestRule.waitForIdle()

    // Verify core UI controls are visible
    composeTestRule.onNodeWithTag("judge0_languages_row").assertIsDisplayed()
    composeTestRule.onNodeWithTag("judge0_run_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("judge0_code_editor_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("judge0_code_editor").assertIsDisplayed()

    // Sync runtimes updates active version badge when Java is selected
    composeTestRule.onNodeWithTag("judge0_sync_languages_button").performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000) {
      !vm.uiState.value.isSyncingLanguages &&
        vm.uiState.value.supportedLanguages[CompilerLanguage.JAVA]?.compilerVersionName?.contains("Synced") == true
    }

    // Switch to Java and select Scanner Input preset
    composeTestRule.onNodeWithTag("judge0_languages_row").performScrollTo()
    composeTestRule.onNodeWithTag("judge0_lang_java").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(CompilerLanguage.JAVA, vm.uiState.value.selectedLanguage)

    composeTestRule.onNodeWithTag("judge0_presets_row").performScrollTo()
    composeTestRule.onNodeWithTag("judge0_preset_2").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals("6 7", vm.uiState.value.stdin)

    // Clear code and trigger validation error
    composeTestRule.onNodeWithTag("judge0_code_editor_card").performScrollTo()
    composeTestRule.onNodeWithTag("judge0_clear_code_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("judge0_run_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertNotNull(vm.uiState.value.validationError)
    composeTestRule.onNodeWithTag("judge0_validation_error_card").performScrollTo().assertIsDisplayed()

    // Reset to starter, run snippet, and verify stdout + telemetry + history
    composeTestRule.onNodeWithTag("judge0_reset_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertNull(vm.uiState.value.validationError)

    composeTestRule.onNodeWithTag("judge0_stdin_input").performScrollTo().performTextReplacement("10 32")
    composeTestRule.onNodeWithTag("judge0_run_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000) {
      !vm.uiState.value.isExecuting && vm.uiState.value.lastResult != null
    }
    composeTestRule.waitForIdle()

    assertEquals(CompilerLanguage.JAVA, executedLang)
    assertTrue(executedCode.contains("public class Main"))
    assertEquals("10 32", executedStdin)

    composeTestRule.onNodeWithTag("judge0_metrics_row").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("judge0_output_text").performScrollTo().assertTextContains("42", substring = true)
    composeTestRule.onNodeWithTag("judge0_history_card").performScrollTo().assertIsDisplayed()
    assertEquals(1, vm.uiState.value.runHistory.size)

    // Back button invokes callback
    composeTestRule.onNodeWithTag("judge0_back_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue(navigatedBack)
  }

  @Test
  fun `verify compilation error card displays when Judge0 returns error`() {
    val vm = Judge0PlaygroundViewModel(
      codeExecutor = { lang, _, _ ->
        CodeExecutionResult(
          success = false,
          language = lang,
          compilerVersion = lang.defaultCompilerVersion,
          statusId = 6,
          statusDescription = "Compilation Error",
          exitStatus = "compile_error",
          compilerError = "Main.java:2: error: ';' expected"
        )
      },
      languagesFetcher = { Result.success(emptyMap()) },
      observeApiErrors = false
    )

    var searchedErrorPrompt: String? = null
    composeTestRule.setContent {
      Judge0CodeRunnerScreen(
        initialLanguage = CompilerLanguage.JAVA,
        onNavigateBack = {},
        playgroundViewModel = vm,
        onAskAiWithSearch = { prompt -> searchedErrorPrompt = prompt }
      )
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("judge0_run_button").performScrollTo().performClick()
    composeTestRule.waitUntil(timeoutMillis = 3000) {
      !vm.uiState.value.isExecuting && vm.uiState.value.lastResult != null
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("judge0_error_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNode(
      hasText("';' expected", substring = true) and hasAnyAncestor(hasTestTag("judge0_error_card"))
    ).performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("judge0_explain_error_search_button").performScrollTo().performClick()
    assertNotNull(searchedErrorPrompt)
    assertTrue(searchedErrorPrompt!!.contains("Java"))
  }

  @Test
  fun `verify HomeScreen Judge0 launcher card navigates to CodePlayground`() {
    val pbrainVm = PbrainViewModel()
    composeTestRule.setContent {
      HomeScreen(
        viewModel = pbrainVm,
        uiState = pbrainVm.uiState.value
      )
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("home_judge0_runner_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_judge0_run_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    assertTrue(pbrainVm.uiState.value.currentScreen is Screen.CodePlayground)
  }

  @Test
  fun `live Judge0 API executes Python snippet with stdin cleanly`() = runBlocking(Dispatchers.IO) {
    val result = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.PYTHON,
      code = """
        a, b = map(int, input().split())
        print("Sum =", a + b)
      """.trimIndent(),
      stdin = "19 23"
    )
    assertTrue("Expected Judge0 Python execution to succeed, got: ${result.runtimeError} / ${result.compilerError}", result.success)
    assertEquals("Sum = 42", result.output.trim())
  }
}
