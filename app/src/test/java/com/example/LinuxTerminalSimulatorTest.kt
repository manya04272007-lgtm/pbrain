package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.example.data.LinuxTerminalEngine
import com.example.data.PbrainRepository
import com.example.model.CompilerLanguage
import com.example.model.LinuxFsNode
import com.example.model.LinuxTerminalExecutionMode
import com.example.model.Screen
import com.example.network.CodeExecutionResult
import com.example.ui.components.LinuxTerminalAction
import com.example.ui.components.LinuxTerminalPhase
import com.example.ui.components.LinuxTerminalStateMachine
import com.example.ui.components.LinuxTerminalView
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LinuxTerminalSimulatorScreen
import com.example.ui.viewmodel.LinuxTerminalViewModel
import com.example.ui.viewmodel.PbrainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LinuxTerminalSimulatorTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `verify mock filesystem navigation listing and path resolution`() {
    var state = LinuxTerminalEngine.createInitialTerminalState()
    assertEquals("/home/student", state.absoluteWorkingDir())
    assertEquals("~", state.displayWorkingDir())

    val pwdRes = LinuxTerminalEngine.executeCommand(state, "pwd")
    assertEquals(0, pwdRes.exitCode)
    assertEquals("/home/student", pwdRes.outputText)
    state = pwdRes.nextState

    val lsRes = LinuxTerminalEngine.executeCommand(state, "ls -la")
    assertEquals(0, lsRes.exitCode)
    assertTrue(lsRes.outputText.contains(".bashrc"))
    assertTrue(lsRes.outputText.contains("projects/"))
    assertTrue(lsRes.outputText.contains("logs/"))
    state = lsRes.nextState

    val cdLogs = LinuxTerminalEngine.executeCommand(state, "cd logs")
    assertEquals(0, cdLogs.exitCode)
    assertEquals("/home/student/logs", cdLogs.nextState.absoluteWorkingDir())
    state = cdLogs.nextState

    val cdParent = LinuxTerminalEngine.executeCommand(state, "cd ..")
    assertEquals(0, cdParent.exitCode)
    assertEquals("/home/student", cdParent.nextState.absoluteWorkingDir())
    state = cdParent.nextState

    val cdPrev = LinuxTerminalEngine.executeCommand(state, "cd -")
    assertEquals(0, cdPrev.exitCode)
    assertEquals("/home/student/logs", cdPrev.nextState.absoluteWorkingDir())
  }

  @Test
  fun `verify file creation redirection piping grep chmod cp mv and rm`() {
    var state = LinuxTerminalEngine.createInitialTerminalState()

    state = LinuxTerminalEngine.executeCommand(state, "mkdir -p workspace/sub").nextState
    assertTrue(
      LinuxTerminalEngine.getNodeAt(state.root, listOf("home", "student", "workspace", "sub"))
        is LinuxFsNode.Directory
    )

    state = LinuxTerminalEngine.executeCommand(state, "echo \"first line\" > workspace/demo.txt").nextState
    state = LinuxTerminalEngine.executeCommand(state, "echo \"second line\" >> workspace/demo.txt").nextState
    val catRes = LinuxTerminalEngine.executeCommand(state, "cat workspace/demo.txt")
    assertEquals("first line\nsecond line", catRes.outputText)
    state = catRes.nextState

    val pipeRes = LinuxTerminalEngine.executeCommand(state, "cat logs/server.log | grep -i error | wc -l")
    assertEquals(0, pipeRes.exitCode)
    assertEquals("2", pipeRes.outputText.trim())
    state = pipeRes.nextState

    state = LinuxTerminalEngine.executeCommand(state, "cp workspace/demo.txt workspace/copy.txt").nextState
    state = LinuxTerminalEngine.executeCommand(state, "mv workspace/copy.txt workspace/renamed.txt").nextState
    assertTrue(
      LinuxTerminalEngine.getNodeAt(state.root, listOf("home", "student", "workspace", "renamed.txt"))
        is LinuxFsNode.File
    )

    state = LinuxTerminalEngine.executeCommand(state, "chmod 755 projects/deploy.sh").nextState
    val deployFile = LinuxTerminalEngine.getNodeAt(
      state.root,
      listOf("home", "student", "projects", "deploy.sh")
    ) as LinuxFsNode.File
    assertEquals("rwxr-xr-x", deployFile.permissions)

    val rmDirNoFlag = LinuxTerminalEngine.executeCommand(state, "rm workspace")
    assertEquals(1, rmDirNoFlag.exitCode)
    assertTrue(rmDirNoFlag.isError)

    val rmDirRecursive = LinuxTerminalEngine.executeCommand(rmDirNoFlag.nextState, "rm -r workspace")
    assertEquals(0, rmDirRecursive.exitCode)
    assertEquals(
      null,
      LinuxTerminalEngine.getNodeAt(rmDirRecursive.nextState.root, listOf("home", "student", "workspace"))
    )
  }

  @Test
  fun `verify command validation errors for unknown commands flags quotes and protected dirs`() {
    val state = LinuxTerminalEngine.createInitialTerminalState()

    val unknown = LinuxTerminalEngine.executeCommand(state, "foobar --help")
    assertEquals(127, unknown.exitCode)
    assertTrue(unknown.isError)
    assertTrue(unknown.outputText.contains("command not found"))

    val badFlag = LinuxTerminalEngine.executeCommand(state, "ls -z")
    assertEquals(2, badFlag.exitCode)
    assertTrue(badFlag.isError)

    val unclosedQuote = LinuxTerminalEngine.executeCommand(state, "echo \"unterminated")
    assertEquals(2, unclosedQuote.exitCode)
    assertTrue(unclosedQuote.isError)

    val protectedRm = LinuxTerminalEngine.executeCommand(state, "rm -rf /")
    assertEquals(1, protectedRm.exitCode)
    assertTrue(protectedRm.isError)
    assertTrue(protectedRm.outputText.contains("refusing"))
  }

  @Test
  fun `verify all 10 guided Linux practice missions complete accurately`() {
    val vm = LinuxTerminalViewModel()
    val commands = listOf(
      "pwd",
      "ls -la",
      "cd logs",
      "grep -i error server.log",
      "mkdir ~/workspace",
      "touch ~/workspace/hello.txt",
      "echo \"Hello Linux\" > ~/workspace/hello.txt",
      "cp ~/notes.txt ~/workspace/",
      "chmod +x ~/projects/deploy.sh",
      "rm ~/workspace/hello.txt"
    )
    commands.forEach { cmd ->
      vm.executeCommand(cmd)
    }

    val finalState = vm.uiState.value
    assertEquals(LinuxTerminalEngine.missions.size, finalState.completedCount)
    assertEquals(
      LinuxTerminalEngine.missions.map { it.id }.toSet(),
      finalState.terminalState.completedMissionIds
    )
  }

  @Test
  fun `verify ViewModel history navigation clear and reset sandbox`() {
    val vm = LinuxTerminalViewModel()
    vm.executeCommand("pwd")
    vm.executeCommand("ls -la")

    vm.navigateHistoryUp()
    assertEquals("ls -la", vm.uiState.value.commandInput)

    vm.navigateHistoryUp()
    assertEquals("pwd", vm.uiState.value.commandInput)

    vm.navigateHistoryDown()
    assertEquals("ls -la", vm.uiState.value.commandInput)

    vm.navigateHistoryDown()
    assertEquals("", vm.uiState.value.commandInput)

    vm.clearTerminal()
    assertEquals(1, vm.uiState.value.terminalState.outputLines.size)

    vm.resetSandbox()
    assertEquals(0, vm.uiState.value.completedCount)
    assertEquals(emptyList<String>(), vm.uiState.value.terminalState.commandHistory)
  }

  @Test
  fun `verify LinuxTerminalSimulatorScreen TextField input executes commands and updates output`() {
    val vm = LinuxTerminalViewModel()
    var navigatedBack = false

    composeTestRule.setContent {
      LinuxTerminalSimulatorScreen(
        onNavigateBack = { navigatedBack = true },
        terminalViewModel = vm
      )
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("linux_mission_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("linux_terminal_viewport").assertIsDisplayed()
    composeTestRule.onNodeWithTag("linux_command_input").assertIsDisplayed()

    composeTestRule.onNodeWithTag("linux_command_input").performTextInput("mkdir testlab")
    composeTestRule.onNodeWithTag("linux_run_command_button").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("linux_validation_banner").assertIsDisplayed()
    assertEquals("", vm.uiState.value.commandInput)

    composeTestRule.onNodeWithTag("linux_command_input").performTextInput("ls")
    composeTestRule.onNodeWithTag("linux_run_command_button").performClick()
    composeTestRule.waitForIdle()

    val outputContainsTestlab = vm.uiState.value.terminalState.outputLines.any {
      it.outputText.contains("testlab/")
    }
    assertTrue(outputContainsTestlab)

    composeTestRule.onNodeWithTag("linux_sim_back_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue(navigatedBack)
  }

  @Test
  fun `verify DetailScreen Linux topic navigates to LinuxTerminal`() {
    val pbrainVm = PbrainViewModel()
    val linuxTopic = PbrainRepository.topics.first { it.id == "linux" }

    composeTestRule.setContent {
      DetailScreen(
        topic = linuxTopic,
        viewModel = pbrainVm,
        isCompleted = false,
        isBookmarked = false
      )
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("open_linux_simulator_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(Screen.LinuxTerminal, pbrainVm.uiState.value.currentScreen)
    assertFalse(pbrainVm.uiState.value.backStack.isEmpty())
  }

  @Test
  fun `verify HomeScreen Linux simulator launcher navigates to LinuxTerminal`() {
    val pbrainVm = PbrainViewModel()
    composeTestRule.setContent {
      HomeScreen(
        viewModel = pbrainVm,
        uiState = pbrainVm.uiState.value
      )
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("home_linux_simulator_open_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(Screen.LinuxTerminal, pbrainVm.uiState.value.currentScreen)
  }

  @Test
  fun `verify rmdir locate sysinfo ps top jobs kill chown chaining variables and safety guard`() {
    var state = LinuxTerminalEngine.createInitialTerminalState()

    // rmdir on empty directory
    state = LinuxTerminalEngine.executeCommand(state, "mkdir empty_dir && rmdir empty_dir").nextState
    assertEquals(null, LinuxTerminalEngine.getNodeAt(state.root, listOf("home", "student", "empty_dir")))

    // Variables & chaining (&& and ||)
    val varRes = LinuxTerminalEngine.executeCommand(state, "COURSE=PBrain && echo \"Course: \$COURSE\"")
    assertEquals(0, varRes.exitCode)
    assertEquals("Course: PBrain", varRes.outputText)
    state = varRes.nextState

    // System inspection commands
    val sysRes = LinuxTerminalEngine.executeCommand(state, "uname -a; uptime; cal; df -h; du -sh logs; free -h")
    assertEquals(0, sysRes.exitCode)
    assertTrue(sysRes.outputText.contains("Linux"))
    assertTrue(sysRes.outputText.contains("load average"))
    assertTrue(sysRes.outputText.contains("Filesystem"))
    assertTrue(sysRes.outputText.contains("Mem:"))
    state = sysRes.nextState

    // locate
    val locateRes = LinuxTerminalEngine.executeCommand(state, "locate server.log")
    assertEquals(0, locateRes.exitCode)
    assertTrue(locateRes.outputText.contains("/home/student/logs/server.log"))
    state = locateRes.nextState

    // Process & background job simulation
    val bgRes = LinuxTerminalEngine.executeCommand(state, "sleep 30 &")
    assertEquals(0, bgRes.exitCode)
    assertTrue(bgRes.outputText.contains("[1]"))
    state = bgRes.nextState

    val jobsRes = LinuxTerminalEngine.executeCommand(state, "jobs -l")
    assertTrue(jobsRes.outputText.contains("sleep 30"))
    val psRes = LinuxTerminalEngine.executeCommand(jobsRes.nextState, "ps aux")
    assertTrue(psRes.outputText.contains("PID"))
    val topRes = LinuxTerminalEngine.executeCommand(psRes.nextState, "top")
    assertTrue(topRes.outputText.contains("top -"))
    val jobPid = topRes.nextState.simulatedJobs.first().pid
    val killRes = LinuxTerminalEngine.executeCommand(topRes.nextState, "kill -9 $jobPid")
    assertEquals(0, killRes.exitCode)
    assertTrue(killRes.nextState.simulatedJobs.isEmpty())

    // chown simulated learning
    val chownRes = LinuxTerminalEngine.executeCommand(killRes.nextState, "chown student:devs notes.txt")
    assertEquals(0, chownRes.exitCode)

    // Safety guard blocks dangerous operations
    val forkBomb = LinuxTerminalEngine.executeCommand(chownRes.nextState, ":(){ :|:& };:")
    assertEquals(126, forkBomb.exitCode)
    assertTrue(forkBomb.isError)
    assertTrue(forkBomb.outputText.contains("Security guard"))

    val mkfsBlock = LinuxTerminalEngine.executeCommand(forkBomb.nextState, "mkfs.ext4 /dev/sda1")
    assertEquals(126, mkfsBlock.exitCode)
    assertTrue(mkfsBlock.isError)
  }

  @OptIn(ExperimentalCoroutinesApi::class)
  @Test
  fun `verify Real Bash container mode stdout stderr separation safety block and UI toggle`(): Unit = runBlocking {
    val testDispatcher = UnconfinedTestDispatcher()
    Dispatchers.setMain(testDispatcher)
    try {
      val vm = LinuxTerminalViewModel { lang, code, _ ->
        assertEquals(CompilerLanguage.BASH, lang)
        if (code.contains("badcmd")) {
          CodeExecutionResult(
            language = CompilerLanguage.BASH,
            compilerVersion = "Bash 5.0.0",
            success = false,
            output = "partial-out",
            runtimeError = "bash: line 1: badcmd: command not found",
            exitStatus = "127",
            statusDescription = "Runtime Error"
          )
        } else {
          CodeExecutionResult(
            language = CompilerLanguage.BASH,
            compilerVersion = "Bash 5.0.0",
            success = true,
            output = "Hello from real GNU Bash",
            exitStatus = "0",
            statusDescription = "Accepted"
          )
        }
      }

      vm.setExecutionMode(LinuxTerminalExecutionMode.REAL_BASH_CONTAINER)
      assertEquals(LinuxTerminalExecutionMode.REAL_BASH_CONTAINER, vm.uiState.value.executionMode)

      // Blocked destructive rm -rf / before remote dispatch
      vm.executeCommand("rm -rf /")
      val blockedLine = vm.uiState.value.terminalState.outputLines.last()
      assertEquals(126, blockedLine.exitCode)
      assertTrue(blockedLine.isError)
      assertTrue(blockedLine.errorText.contains("Security guard"))

      // Successful remote execution
      vm.executeCommand("echo Hello")
      val okLine = vm.uiState.value.terminalState.outputLines.last()
      assertEquals("Hello from real GNU Bash", okLine.outputText)
      assertEquals("", okLine.errorText)
      assertEquals(LinuxTerminalExecutionMode.REAL_BASH_CONTAINER.badgeText, okLine.modeBadge)

      // Stdout + stderr separation
      vm.executeCommand("badcmd")
      val errLine = vm.uiState.value.terminalState.outputLines.last()
      assertEquals("partial-out", errLine.outputText)
      assertTrue(errLine.errorText.contains("badcmd: command not found"))
      assertEquals(127, errLine.exitCode)

      // Verify Compose UI mode chips & clear button
      composeTestRule.setContent {
        LinuxTerminalSimulatorScreen(onNavigateBack = {}, terminalViewModel = vm)
      }
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag("linux_mode_simulated_chip").assertIsDisplayed()
      composeTestRule.onNodeWithTag("linux_mode_real_chip").assertIsDisplayed()
      composeTestRule.onNodeWithTag("linux_dock_clear_button").performClick()
      composeTestRule.waitForIdle()
      assertEquals(1, vm.uiState.value.terminalState.outputLines.size)
    } finally {
      Dispatchers.resetMain()
    }
  }

  @Test
  fun `verify LinuxTerminalView Composable and LinuxTerminalStateMachine Run and Clear transitions`() {
    val stateMachine = LinuxTerminalStateMachine()
    assertEquals(LinuxTerminalPhase.Idle, stateMachine.state.value.phase)

    composeTestRule.setContent {
      LinuxTerminalView(stateMachine = stateMachine)
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("linux_terminal_view").assertIsDisplayed()
    composeTestRule.onNodeWithTag("linux_terminal_view_output").assertIsDisplayed()
    composeTestRule.onNodeWithTag("linux_terminal_view_input").assertIsDisplayed()
    composeTestRule.onNodeWithTag("linux_terminal_view_run_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("linux_terminal_view_clear_button").assertIsDisplayed()

    // Enter command & click Run -> OutputReady + directory prompt update
    composeTestRule.onNodeWithTag("linux_terminal_view_input").performTextInput("pwd")
    composeTestRule.onNodeWithTag("linux_terminal_view_run_button").performClick()
    composeTestRule.waitForIdle()

    val afterPwd = stateMachine.state.value
    assertEquals(LinuxTerminalPhase.OutputReady("pwd", 0), afterPwd.phase)
    assertEquals("", afterPwd.commandInput)
    assertTrue(afterPwd.outputEntries.any { it.command == "pwd" && it.output == "/home/student" })

    // Unknown command transitions to Error phase
    composeTestRule.onNodeWithTag("linux_terminal_view_input").performTextInput("unknowncmd")
    composeTestRule.onNodeWithTag("linux_terminal_view_run_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue(stateMachine.state.value.phase is LinuxTerminalPhase.Error)

    // Clear button clears output buffer and sets Cleared phase
    composeTestRule.onNodeWithTag("linux_terminal_view_clear_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(LinuxTerminalPhase.Cleared, stateMachine.state.value.phase)
    assertTrue(stateMachine.state.value.outputEntries.isEmpty())
    composeTestRule.onNodeWithTag("linux_terminal_view_empty_hint").assertIsDisplayed()

    // Reset restores initial welcome state
    stateMachine.dispatch(LinuxTerminalAction.ResetTerminal)
    assertEquals(LinuxTerminalPhase.Idle, stateMachine.state.value.phase)
    assertEquals(1, stateMachine.state.value.outputEntries.size)
  }
}
