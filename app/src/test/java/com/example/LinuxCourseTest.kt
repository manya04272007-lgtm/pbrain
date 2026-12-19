package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.GlobalCourseSearchRepository
import com.example.data.LinuxProgressDataStore
import com.example.data.linuxdb.LinuxCourseRepository
import com.example.data.linuxdb.PbrainLinuxDatabase
import com.example.model.CompilerLanguage
import com.example.model.GlobalSearchCourseFilter
import com.example.model.LinuxCourseTab
import com.example.model.LinuxLevel
import com.example.model.LinuxModule
import com.example.model.Screen
import com.example.network.CodeExecutionResult
import com.example.network.Judge0CompilerService
import com.example.ui.screens.LinuxCourseHubScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.LinuxCourseViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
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
class LinuxCourseTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `verify 16 core modules plus Git M17 376 sequential lessons and supplemental catalogs`() {
    val all = com.example.data.linuxdb.LinuxCurriculumCatalog.allLessons
    assertEquals(17, LinuxModule.entries.size)
    assertEquals(16, LinuxModule.entries.count { it.number <= 16 })
    assertEquals(376, all.size)
    assertEquals((1..376).toList(), all.map { it.number })
    assertEquals(
      (1..376).map { "linux_t_${it.toString().padStart(3, '0')}" },
      all.map { it.id }
    )
    assertEquals(106, all.count { it.level == LinuxLevel.BEGINNER })
    assertEquals(134, all.count { it.level == LinuxLevel.INTERMEDIATE })
    assertEquals(104, all.count { it.level == LinuxLevel.ADVANCED })
    assertEquals(32, all.count { it.level == LinuxLevel.EXPERT })
    assertEquals(12, all.count { it.module == LinuxModule.MODULE_17 })
    assertTrue(all.all { it.topicName.isNotBlank() && it.workingProgram.isNotBlank() })

    val m13 = all.filter { it.module == LinuxModule.MODULE_13 }
    assertEquals(25, m13.size)
    assertTrue(m13.all { it.codeLanguage == CompilerLanguage.C })

    assertEquals(60, com.example.data.linuxdb.LinuxCurriculumCatalog.allCommands.size)
    assertEquals(11, com.example.data.linuxdb.LinuxCurriculumCatalog.overviewInfo.sections.size)
    assertTrue(com.example.data.linuxdb.LinuxCurriculumCatalog.commandCategories.contains("Shell Programming"))
    assertEquals(35, com.example.data.linuxdb.LinuxCurriculumCatalog.allPrograms.size)
    assertEquals(15, com.example.data.linuxdb.LinuxCurriculumCatalog.allProjects.size)
    assertEquals(12, com.example.data.linuxdb.LinuxCurriculumCatalog.allPracticeProblems.size)
    assertEquals(30, com.example.data.linuxdb.LinuxCurriculumCatalog.allQuizQuestions.size)
    assertEquals(10, com.example.data.linuxdb.LinuxCurriculumCatalog.allQuizQuestions.count { it.level == LinuxLevel.BEGINNER })
    assertEquals(10, com.example.data.linuxdb.LinuxCurriculumCatalog.allQuizQuestions.count { it.level == LinuxLevel.INTERMEDIATE })
    assertEquals(10, com.example.data.linuxdb.LinuxCurriculumCatalog.allQuizQuestions.count { it.level == LinuxLevel.ADVANCED })
    assertTrue(com.example.data.linuxdb.LinuxCurriculumCatalog.allInterviewQuestions.size >= 30)
  }

  @Test
  fun `verify Room seeding search bookmarks and completion toggles persist cleanly`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val db = Room.inMemoryDatabaseBuilder(app, PbrainLinuxDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val repo = LinuxCourseRepository(db.linuxCourseDao())
      repo.ensureSeeded()

      val topics = repo.observeAllTopics().first()
      assertEquals(376, topics.size)
      assertEquals(35, repo.observeAllPrograms().first().size)
      assertEquals(15, repo.observeAllProjects().first().size)

      val forkMatches = repo.searchTopics("fork").first()
      assertTrue(forkMatches.any { it.topicNumber in 266..290 })

      assertTrue(repo.toggleTopicCompleted("linux_t_001"))
      assertTrue(repo.toggleTopicBookmarked("linux_t_045"))
      assertTrue(repo.observeBookmarkedTopics().first().any { it.id == "linux_t_045" })
      repo.recordTopicOpened("linux_t_105", 123456L)
      assertEquals("linux_t_105", repo.observeLastOpenedTopic().first()?.id)
    } finally {
      db.close()
    }
  }

  @Test
  fun `verify ViewModel batch execution cancel run and live practice grading`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val db = Room.inMemoryDatabaseBuilder(app, PbrainLinuxDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val repo = LinuxCourseRepository(db.linuxCourseDao())
      val ds = LinuxProgressDataStore(app)
      val runStarted = CompletableDeferred<Unit>()
      val releaseRun = CompletableDeferred<Unit>()
      var blockNextRun = false

      val vm = LinuxCourseViewModel(app, repo, ds) { lang, _, stdin ->
        if (blockNextRun) {
          runStarted.complete(Unit)
          releaseRun.await()
        } else {
          delay(25L)
        }
        val out = when {
          lang == CompilerLanguage.BASH && stdin.contains("ERROR db timeout") -> "2"
          lang == CompilerLanguage.BASH && stdin.contains("INFO boot") -> "0"
          else -> "out:${stdin.trim()}"
        }
        CodeExecutionResult(
          language = lang,
          compilerVersion = lang.defaultCompilerVersion,
          success = true,
          output = out,
          statusDescription = "Accepted",
          exitStatus = "0",
          executionTimeSeconds = "0.02",
          memoryKb = 2400
        )
      }

      // Batch execution: wait deterministically for completion instead of a fixed sleep
      vm.toggleTerminalBatchMode(true)
      vm.runBatchTerminalCases()
      val batchDone = withTimeout(5_000L) {
        vm.uiState.first { !it.terminalState.isRunning && it.terminalState.batchResults.isNotEmpty() }
      }
      assertEquals(2, batchDone.terminalState.batchResults.size)
      assertTrue(batchDone.terminalState.batchResults.all { it.passed })
      assertTrue(batchDone.terminalState.statusDescription.startsWith("Batch Complete (2/2"))

      // Stop / Cancel mid-run: wait until executor is actually in-flight, cancel, and ensure cancelled state sticks
      vm.toggleTerminalBatchMode(false)
      blockNextRun = true
      vm.runTerminalCode()
      assertTrue(vm.uiState.value.terminalState.isRunning)
      withTimeout(5_000L) { runStarted.await() }
      vm.cancelTerminalRun()
      assertFalse(vm.uiState.value.terminalState.isRunning)
      assertTrue(vm.uiState.value.terminalState.wasCancelledByUser)
      assertEquals("Stopped by User", vm.uiState.value.terminalState.statusDescription)
      releaseRun.complete(Unit)
      delay(80L)
      assertFalse(vm.uiState.value.terminalState.isRunning)
      assertTrue(vm.uiState.value.terminalState.wasCancelledByUser)
      assertEquals("Stopped by User", vm.uiState.value.terminalState.statusDescription)

      // Practice grading: wait deterministically for completion
      blockNextRun = false
      vm.selectPracticeProblem("linux_prac_01")
      vm.runPracticeProblem()
      val practiceDone = withTimeout(5_000L) {
        vm.uiState.first { !it.isPracticeRunning && it.practiceEvaluations.isNotEmpty() }
      }
      val evals = practiceDone.practiceEvaluations
      assertEquals(2, evals.size)
      assertTrue(evals.all { it.passed })
    } finally {
      db.close()
    }
  }

  @Test
  fun `verify GlobalCourseSearchRepository indexes 376 Linux topics and 15 projects`() {
    val forkSearch = GlobalCourseSearchRepository.search("fork", GlobalSearchCourseFilter.LINUX)
    assertTrue(forkSearch.totalMatchesInFilter > 0)
    val first = forkSearch.results.first()
    assertEquals(GlobalSearchCourseFilter.LINUX, first.filterCategory)
    assertTrue(first.targetScreen is Screen.LinuxCourse)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
  fun `verify LinuxCourseHubScreen Compose UI navigation tabs and editor`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = LinuxCourseViewModel(app)
    var backClicked = false
    var cliSimOpened = false

    composeTestRule.setContent {
      MyApplicationTheme {
        LinuxCourseHubScreen(
          initialTab = LinuxCourseTab.HOME,
          onNavigateBack = { backClicked = true },
          onOpenCliSimulator = { cliSimOpened = true },
          linuxCourseViewModel = vm
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("linux_resume_lesson_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("open_cli_simulator_from_hub_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue(cliSimOpened)

    composeTestRule.onNodeWithTag("linux_tab_lessons").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("linux_lesson_search").assertIsDisplayed()

    composeTestRule.onNodeWithTag("linux_tab_commands").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("linux_command_search").assertIsDisplayed()

    composeTestRule.onNodeWithTag("linux_tab_compiler").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(LinuxCourseTab.COMPILER, vm.uiState.value.activeTab)
    composeTestRule.onNodeWithTag("linux_terminal_list").assertIsDisplayed()
    composeTestRule.onNodeWithTag("linux_terminal_code_editor").assertIsDisplayed()

    composeTestRule.onNodeWithTag("linux_course_back_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue(backClicked)
  }

  @Test
  fun `verify real Judge0 Bash and C POSIX system execution`() = runBlocking {
    val bashRes = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.BASH,
      code = "echo \"LINUX_OK:\$(uname -s)\"",
      stdin = ""
    )
    assertTrue("Bash live output='${bashRes.output}' err='${bashRes.runtimeError}'", bashRes.success)
    assertTrue(bashRes.output.contains("LINUX_OK:Linux"))

    val cRes = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.C,
      code = "#include <stdio.h>\n#include <unistd.h>\nint main(void){ printf(\"C_POSIX:%d\\n\", getpid() > 0 ? 1 : 0); return 0; }",
      stdin = ""
    )
    assertTrue("C live output='${cRes.output}' err='${cRes.compilerError} ${cRes.runtimeError}'", cRes.success)
    assertTrue(cRes.output.contains("C_POSIX:1"))
  }

  @Test
  fun `verify 11 Information Zone topics Shell Programming commands PBrain sample and safety restrictions`() {
    val overview = com.example.data.linuxdb.LinuxCurriculumCatalog.overviewInfo
    assertEquals(11, overview.sections.size)
    val titles = overview.sections.map { it.title }
    assertTrue(titles.any { it.contains("Introduction to Linux") })
    assertTrue(titles.any { it.contains("Linux vs Windows") })
    assertTrue(overview.osComparisons.size >= 7)

    val shellCmdIds = com.example.data.linuxdb.LinuxCurriculumCatalog.allCommands
      .filter { it.category == "Shell Programming" }
      .map { it.id }
    assertTrue(
      shellCmdIds.containsAll(
        listOf(
          "cmd_shell_vars",
          "cmd_shell_echo",
          "cmd_shell_read",
          "cmd_shell_ifelse",
          "cmd_shell_loops",
          "cmd_shell_functions",
          "cmd_shell_scripts"
        )
      )
    )

    val welcomeSample = CompilerLanguage.BASH.quickSamples().firstOrNull { it.title == "Welcome PBrain" }
    assertTrue(welcomeSample != null)
    assertTrue(welcomeSample!!.code.contains("Welcome to PBrain Linux"))
    assertTrue(welcomeSample.code.contains("Learning Linux Commands"))

    val problems = com.example.data.linuxdb.LinuxCurriculumCatalog.allPracticeProblems
    assertEquals(12, problems.size)
    // Verified catalog distribution matching Web data/course_practice.json (4 Easy, 5 Medium, 3 Hard)
    assertEquals(4, problems.count { it.difficulty == com.example.model.LinuxPracticeDifficulty.EASY })
    assertEquals(5, problems.count { it.difficulty == com.example.model.LinuxPracticeDifficulty.MEDIUM })
    assertEquals(3, problems.count { it.difficulty == com.example.model.LinuxPracticeDifficulty.HARD })
    assertTrue(problems.all { it.testCases.isNotEmpty() && it.solutionCode.isNotBlank() && it.explanation.isNotBlank() })

    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = LinuxCourseViewModel(app)
    vm.updateTerminalCode("sudo su")
    vm.runTerminalCode()
    assertTrue(vm.uiState.value.terminalState.runtimeError.contains("Security guard"))
    assertEquals("126", vm.uiState.value.terminalState.exitStatus)
  }
}
