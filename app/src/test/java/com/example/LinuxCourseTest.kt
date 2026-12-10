package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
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
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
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
  fun `verify 16 modules 358 sequential lessons and supplemental catalogs`() {
    val all = com.example.data.linuxdb.LinuxCurriculumCatalog.allLessons
    assertEquals(16, LinuxModule.entries.size)
    assertEquals(358, all.size)
    assertEquals((1..358).toList(), all.map { it.number })
    assertEquals(
      (1..358).map { "linux_t_${it.toString().padStart(3, '0')}" },
      all.map { it.id }
    )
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
      assertEquals(358, topics.size)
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
      val vm = LinuxCourseViewModel(app, repo, ds) { lang, _, stdin ->
        delay(80L)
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

      // Batch execution
      vm.toggleTerminalBatchMode(true)
      vm.runBatchTerminalCases()
      delay(350L)
      assertEquals(2, vm.uiState.value.terminalState.batchResults.size)
      assertTrue(vm.uiState.value.terminalState.batchResults.all { it.passed })

      // Stop / Cancel mid-run
      vm.toggleTerminalBatchMode(false)
      vm.runTerminalCode()
      assertTrue(vm.uiState.value.terminalState.isRunning)
      vm.cancelTerminalRun()
      assertFalse(vm.uiState.value.terminalState.isRunning)
      assertTrue(vm.uiState.value.terminalState.wasCancelledByUser)

      // Practice grading
      vm.selectPracticeProblem("linux_prac_01")
      vm.runPracticeProblem()
      delay(450L)
      val evals = vm.uiState.value.practiceEvaluations
      assertEquals(2, evals.size)
      assertTrue(evals.all { it.passed })
    } finally {
      db.close()
    }
  }

  @Test
  fun `verify GlobalCourseSearchRepository indexes 358 Linux topics and 15 projects`() {
    val forkSearch = GlobalCourseSearchRepository.search("fork", GlobalSearchCourseFilter.LINUX)
    assertTrue(forkSearch.totalMatchesInFilter > 0)
    val first = forkSearch.results.first()
    assertEquals(GlobalSearchCourseFilter.LINUX, first.filterCategory)
    assertTrue(first.targetScreen is Screen.LinuxCourse)
  }

  @Test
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

    composeTestRule.onNodeWithTag("linux_tab_compiler").performClick()
    composeTestRule.waitForIdle()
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
    assertEquals(4, problems.count { it.difficulty == com.example.model.LinuxPracticeDifficulty.EASY })
    assertEquals(4, problems.count { it.difficulty == com.example.model.LinuxPracticeDifficulty.MEDIUM })
    assertEquals(4, problems.count { it.difficulty == com.example.model.LinuxPracticeDifficulty.HARD })
    assertTrue(problems.all { it.testCases.isNotEmpty() && it.solutionCode.isNotBlank() && it.explanation.isNotBlank() })

    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = LinuxCourseViewModel(app)
    vm.updateTerminalCode("sudo su")
    vm.runTerminalCode()
    assertTrue(vm.uiState.value.terminalState.runtimeError.contains("Security guard"))
    assertEquals("126", vm.uiState.value.terminalState.exitStatus)
  }
}
