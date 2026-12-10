package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.example.model.CompilerLanguage
import com.example.model.LinuxTerminalExecutionMode
import com.example.network.CodeExecutionResult
import com.example.network.ConsoleEntryType
import com.example.network.InteractiveExecutionPhase
import com.example.network.InteractiveSessionState
import com.example.network.InteractiveStdinProbe
import com.example.network.InteractiveStdinSessionRunner
import com.example.ui.components.InteractiveTerminalPanel
import com.example.ui.viewmodel.Judge0PlaygroundViewModel
import com.example.ui.viewmodel.LinuxTerminalViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class InteractiveStdinCompilerTest {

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
  fun `probe detects interactive input constructs across C Cpp Java Python R and Bash`() {
    assertTrue(InteractiveStdinProbe.inspectNeedsInput(CompilerLanguage.C, "scanf(\"%d\", &n);"))
    assertTrue(InteractiveStdinProbe.inspectNeedsInput(CompilerLanguage.CPP, "std::cin >> x;"))
    assertTrue(InteractiveStdinProbe.inspectNeedsInput(CompilerLanguage.JAVA, "Scanner sc = new Scanner(System.in);"))
    assertTrue(InteractiveStdinProbe.inspectNeedsInput(CompilerLanguage.PYTHON, "name = input(\"Name: \")"))
    assertTrue(InteractiveStdinProbe.inspectNeedsInput(CompilerLanguage.R, "val <- readline(prompt = \"Enter: \")"))
    assertTrue(InteractiveStdinProbe.inspectNeedsInput(CompilerLanguage.BASH, "read -p \"Number: \" num"))
    assertFalse(InteractiveStdinProbe.inspectNeedsInput(CompilerLanguage.PYTHON, "print(1 + 2)"))
    assertFalse(InteractiveStdinProbe.inspectNeedsInput(CompilerLanguage.BASH, "cat <<'EOF'\nread\nEOF"))
  }

  @Test
  fun `multi-step interactive stdin collects multiple sequential inputs across languages`() = runBlocking {
    val languagesWithSamples = listOf(
      CompilerLanguage.PYTHON to "a = int(input('Enter first number: '))\nb = int(input('Enter second number: '))\nprint('Sum =', a + b)",
      CompilerLanguage.C to "#include <stdio.h>\nint main(){int a,b;printf(\"Enter first number: \");scanf(\"%d\",&a);printf(\"Enter second number: \");scanf(\"%d\",&b);printf(\"Sum = %d\\n\",a+b);}",
      CompilerLanguage.CPP to "#include <iostream>\nusing namespace std;\nint main(){int a,b;cout<<\"Enter first number: \";cin>>a;cout<<\"Enter second number: \";cin>>b;cout<<\"Sum = \"<<(a+b)<<endl;}",
      CompilerLanguage.JAVA to "import java.util.*;\npublic class Main{public static void main(String[] a){Scanner s=new Scanner(System.in);System.out.print(\"Enter first number: \");int x=s.nextInt();System.out.print(\"Enter second number: \");int y=s.nextInt();System.out.println(\"Sum = \"+(x+y));}}",
      CompilerLanguage.R to "a <- as.numeric(readline(\"Enter first number: \"))\nb <- as.numeric(readline(\"Enter second number: \"))\ncat(\"Sum =\", a + b, \"\\n\")",
      CompilerLanguage.BASH to "read -p \"Enter first number: \" a\nread -p \"Enter second number: \" b\necho \"Sum = $((a + b))\""
    )

    languagesWithSamples.forEach { (language, code) ->
      var recordedFinalStdin = ""
      val fakeExecutor: suspend (CompilerLanguage, String, String) -> CodeExecutionResult = { lang, _, stdin ->
        recordedFinalStdin = stdin
        val lines = stdin.split("\n").filter { it.isNotEmpty() }
        when (lines.size) {
          0 -> CodeExecutionResult(
            success = true,
            language = lang,
            output = "Enter first number: \n${InteractiveStdinProbe.WAIT_MARKER}\n",
            statusDescription = "Accepted",
            executedProvider = "Judge0 (Primary)"
          )
          1 -> CodeExecutionResult(
            success = true,
            language = lang,
            output = "Enter first number: \nEnter second number: \n${InteractiveStdinProbe.WAIT_MARKER}\n",
            statusDescription = "Accepted",
            executedProvider = "Judge0 (Primary)"
          )
          else -> {
            val sum = lines[0].toInt() + lines[1].toInt()
            CodeExecutionResult(
              success = true,
              language = lang,
              output = "Enter first number: \nEnter second number: \nSum = $sum\n",
              statusDescription = "Accepted",
              exitStatus = "0",
              executionTimeSeconds = "0.012",
              memoryKb = 2048,
              executedProvider = "Judge0 (Primary)"
            )
          }
        }
      }

      val step1 = InteractiveStdinSessionRunner.startSession(
        language = language,
        rawCode = code,
        preFilledBatchStdin = "",
        executor = fakeExecutor
      )
      assertEquals("Expected $language to pause at input #1", InteractiveExecutionPhase.WAITING_FOR_INPUT, step1.phase)
      assertEquals(1, step1.pendingInputIndex)
      assertTrue(step1.activePromptText.contains("Enter first number"))

      val step2 = InteractiveStdinSessionRunner.submitInput(
        language = language,
        rawCode = code,
        currentSession = step1,
        userInput = "12",
        executor = fakeExecutor
      )
      assertEquals("Expected $language to pause at input #2", InteractiveExecutionPhase.WAITING_FOR_INPUT, step2.phase)
      assertEquals(2, step2.pendingInputIndex)
      assertEquals(listOf("12"), step2.enteredInputs)
      assertTrue(step2.activePromptText.contains("Enter second number"))

      val step3 = InteractiveStdinSessionRunner.submitInput(
        language = language,
        rawCode = code,
        currentSession = step2,
        userInput = "30",
        executor = fakeExecutor
      )
      assertEquals("Expected $language to complete after 2nd input", InteractiveExecutionPhase.COMPLETED, step3.phase)
      assertEquals(listOf("12", "30"), step3.enteredInputs)
      assertEquals("12\n30\n", recordedFinalStdin)
      assertTrue(step3.lastResult?.output?.contains("Sum = 42") == true)
      assertTrue(step3.entries.any { it.type == ConsoleEntryType.PROMPT && it.text.contains("Enter first number") })
      assertTrue(step3.entries.any { it.type == ConsoleEntryType.USER_INPUT && it.text == "12" })
      assertTrue(step3.entries.any { it.type == ConsoleEntryType.USER_INPUT && it.text == "30" })
      assertTrue(step3.entries.any { it.type == ConsoleEntryType.OUTPUT && it.text.contains("Sum = 42") })
    }
  }

  @Test
  fun `compilation error transitions directly to ERROR phase without waiting for input`() = runBlocking {
    val failingExecutor: suspend (CompilerLanguage, String, String) -> CodeExecutionResult = { lang, _, _ ->
      CodeExecutionResult(
        success = false,
        language = lang,
        statusId = 6,
        statusDescription = "Compilation Error",
        exitStatus = "1",
        compilerError = "main.c:3:5: error: expected ';' before 'scanf'",
        executedProvider = "Judge0 (Primary)"
      )
    }

    val state = InteractiveStdinSessionRunner.startSession(
      language = CompilerLanguage.C,
      rawCode = "int main() { printf(\"hi\") scanf(\"%d\", &x); }",
      preFilledBatchStdin = "",
      executor = failingExecutor
    )

    assertEquals(InteractiveExecutionPhase.ERROR, state.phase)
    assertFalse(state.isWaitingForInput)
    assertTrue(state.errorDetail.contains("expected ';'"))
    assertTrue(state.entries.any { it.type == ConsoleEntryType.ERROR && it.text.contains("Compilation Error") })
  }

  @Test
  fun `pre-filled batch stdin runs raw source once without instrumentation loop`() = runBlocking {
    var invocationCount = 0
    var receivedCode = ""
    var receivedStdin = ""
    val rawCode = "a = int(input())\nprint(a * 2)"

    val executor: suspend (CompilerLanguage, String, String) -> CodeExecutionResult = { lang, code, stdin ->
      invocationCount++
      receivedCode = code
      receivedStdin = stdin
      CodeExecutionResult(
        success = true,
        language = lang,
        output = "42\n",
        statusDescription = "Accepted",
        exitStatus = "0",
        executedProvider = "Judge0 (Primary)"
      )
    }

    val session = InteractiveStdinSessionRunner.startSession(
      language = CompilerLanguage.PYTHON,
      rawCode = rawCode,
      preFilledBatchStdin = "21\n",
      executor = executor
    )

    assertEquals(1, invocationCount)
    assertTrue(receivedCode.contains(rawCode))
    assertEquals("21\n", receivedStdin)
    assertEquals(InteractiveExecutionPhase.COMPLETED, session.phase)
    assertEquals("42", session.lastResult?.output?.trim())
  }

  @Test
  fun `InteractiveTerminalPanel UI handles multiple sequential inputs cleanly`() {
    var sessionState by mutableStateOf(InteractiveSessionState())
    val pythonCode = "x = int(input('Enter X: '))\ny = int(input('Enter Y: '))\nprint('Total =', x + y)"

    val fakeExecutor: suspend (CompilerLanguage, String, String) -> CodeExecutionResult = { lang, _, stdin ->
      val lines = stdin.split("\n").filter { it.isNotEmpty() }
      when (lines.size) {
        0 -> CodeExecutionResult(
          success = true,
          language = lang,
          output = "Enter X: \n${InteractiveStdinProbe.WAIT_MARKER}\n",
          statusDescription = "Accepted"
        )
        1 -> CodeExecutionResult(
          success = true,
          language = lang,
          output = "Enter X: \nEnter Y: \n${InteractiveStdinProbe.WAIT_MARKER}\n",
          statusDescription = "Accepted"
        )
        else -> {
          val total = lines[0].toInt() + lines[1].toInt()
          CodeExecutionResult(
            success = true,
            language = lang,
            output = "Enter X: \nEnter Y: \nTotal = $total\n",
            statusDescription = "Accepted",
            exitStatus = "0",
            executionTimeSeconds = "0.011"
          )
        }
      }
    }

    sessionState = runBlocking {
      InteractiveStdinSessionRunner.startSession(
        language = CompilerLanguage.PYTHON,
        rawCode = pythonCode,
        preFilledBatchStdin = "",
        executor = fakeExecutor
      )
    }

    composeTestRule.setContent {
      InteractiveTerminalPanel(
        session = sessionState,
        languageName = "Python",
        isRunning = false,
        batchStdin = "",
        onBatchStdinChange = {},
        onSubmitInteractiveInput = { inputVal ->
          sessionState = runBlocking {
            InteractiveStdinSessionRunner.submitInput(
              language = CompilerLanguage.PYTHON,
              rawCode = pythonCode,
              currentSession = sessionState,
              userInput = inputVal,
              executor = fakeExecutor
            )
          }
        },
        onSendEof = {
          sessionState = runBlocking {
            InteractiveStdinSessionRunner.finishWithEof(
              language = CompilerLanguage.PYTHON,
              rawCode = pythonCode,
              currentSession = sessionState,
              executor = fakeExecutor
            )
          }
        },
        onClearConsole = { sessionState = InteractiveSessionState() },
        batchStdinTestTag = "test_batch_stdin"
      )
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNode(
      hasText("Input #1") and hasAnyAncestor(hasTestTag("interactive_terminal_status_badge")),
      useUnmergedTree = true
    ).assertIsDisplayed()
    composeTestRule.onNodeWithTag("interactive_stdin_textfield").assertIsDisplayed().performTextInput("15")
    composeTestRule.onNodeWithTag("interactive_stdin_send_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNode(
      hasText("Input #2") and hasAnyAncestor(hasTestTag("interactive_terminal_status_badge")),
      useUnmergedTree = true
    ).assertIsDisplayed()
    composeTestRule.onNodeWithTag("interactive_stdin_textfield").performTextInput("27")
    composeTestRule.onNodeWithTag("interactive_stdin_send_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNode(
      hasText("Completed") and hasAnyAncestor(hasTestTag("interactive_terminal_status_badge")),
      useUnmergedTree = true
    ).assertIsDisplayed()
    composeTestRule.onNodeWithText("Total = 42", substring = true).assertIsDisplayed()
  }

  @Test
  fun `Judge0PlaygroundViewModel and LinuxTerminalViewModel real Bash interactive stdin flow`() {
    val playgroundVm = Judge0PlaygroundViewModel(
      codeExecutor = { lang, _, stdin ->
        if (stdin.isBlank()) {
          CodeExecutionResult(
            success = true,
            language = lang,
            output = "Enter a number: \n${InteractiveStdinProbe.WAIT_MARKER}\n",
            statusDescription = "Accepted",
            executedProvider = "Judge0 (Primary)"
          )
        } else {
          val n = stdin.trim().toInt()
          CodeExecutionResult(
            success = true,
            language = lang,
            output = "Enter a number: \nSquare = ${n * n}\n",
            statusDescription = "Accepted",
            exitStatus = "0",
            executedProvider = "Judge0 (Primary)"
          )
        }
      },
      languagesFetcher = { Result.success(emptyMap()) },
      observeApiErrors = false
    )

    playgroundVm.selectLanguage(CompilerLanguage.C)
    playgroundVm.updateCode("#include <stdio.h>\nint main(){int n;printf(\"Enter a number: \");scanf(\"%d\",&n);printf(\"Square = %d\\n\",n*n);}")
    playgroundVm.updateStdin("")
    playgroundVm.runSnippet()

    val startWaitDeadline = System.currentTimeMillis() + 3000
    while (playgroundVm.uiState.value.isExecuting && System.currentTimeMillis() < startWaitDeadline) {
      Thread.sleep(20)
    }
    assertEquals(InteractiveExecutionPhase.WAITING_FOR_INPUT, playgroundVm.uiState.value.interactiveSession.phase)

    playgroundVm.submitInteractiveInput("9")
    val finishWaitDeadline = System.currentTimeMillis() + 3000
    while (playgroundVm.uiState.value.isExecuting && System.currentTimeMillis() < finishWaitDeadline) {
      Thread.sleep(20)
    }
    assertEquals(InteractiveExecutionPhase.COMPLETED, playgroundVm.uiState.value.interactiveSession.phase)
    assertTrue(playgroundVm.uiState.value.lastResult?.output?.contains("Square = 81") == true)

    // Linux real Bash shell interactive read command
    val linuxVm = LinuxTerminalViewModel(
      codeExecutor = { lang, _, stdin ->
        if (stdin.isBlank()) {
          CodeExecutionResult(
            success = true,
            language = lang,
            output = "Enter your name: \n${InteractiveStdinProbe.WAIT_MARKER}\n",
            statusDescription = "Accepted"
          )
        } else {
          CodeExecutionResult(
            success = true,
            language = lang,
            output = "Enter your name: \nHello ${stdin.trim()}\n",
            statusDescription = "Accepted",
            exitStatus = "0"
          )
        }
      }
    )
    linuxVm.setExecutionMode(LinuxTerminalExecutionMode.REAL_BASH_CONTAINER)
    linuxVm.executeCommand("read -p \"Enter your name: \" u && echo \"Hello \$u\"")

    val bashStartDeadline = System.currentTimeMillis() + 3000
    while (linuxVm.uiState.value.isExecutingRemote && System.currentTimeMillis() < bashStartDeadline) {
      Thread.sleep(20)
    }
    assertEquals(InteractiveExecutionPhase.WAITING_FOR_INPUT, linuxVm.uiState.value.interactiveSession.phase)

    linuxVm.submitInteractiveStdin("Alice")
    val bashEndDeadline = System.currentTimeMillis() + 3000
    while (linuxVm.uiState.value.isExecutingRemote && System.currentTimeMillis() < bashEndDeadline) {
      Thread.sleep(20)
    }
    assertEquals(InteractiveExecutionPhase.COMPLETED, linuxVm.uiState.value.interactiveSession.phase)
    val lastLine = linuxVm.uiState.value.terminalState.outputLines.last()
    assertTrue(lastLine.outputText.contains("Hello Alice"))
    assertTrue(lastLine.outputText.contains("stdin> Alice"))
  }
}
