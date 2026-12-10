package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.RHistoryAndSetupData
import com.example.data.RInterviewData
import com.example.data.RLessonsAdvancedPart1Data
import com.example.data.RLessonsAdvancedPart2Data
import com.example.data.RLessonsBeginnerData
import com.example.data.RLessonsIntermediatePart1Data
import com.example.data.RLessonsIntermediatePart2Data
import com.example.data.RPracticeAndQuizData
import com.example.data.RProgramsData
import com.example.data.RProgressDataStore
import com.example.model.CSavedProgram
import com.example.model.CompilerLanguage
import com.example.model.RCompilerUiState
import com.example.model.RCourseTab
import com.example.model.RLevel
import com.example.model.RPracticeHistoryEntry
import com.example.model.RProgramCategory
import com.example.model.Screen
import com.example.network.Judge0CompilerService
import com.example.ui.screens.RCourseHubScreen
import com.example.ui.viewmodel.PbrainViewModel
import com.example.ui.viewmodel.RCourseViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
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
class RCourseModuleTest {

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

  private fun normalize(raw: String): String {
    return raw.replace("\r\n", "\n").lines().joinToString("\n") { it.trimEnd() }.trim()
  }

  @Test
  fun `1 verify 94 R lessons 60 programs 10 practice 60 quizzes 50 interview QAs and history`() {
    val beginner = RLessonsBeginnerData.lessons
    val intermediate = RLessonsIntermediatePart1Data.lessons + RLessonsIntermediatePart2Data.lessons
    val advanced = RLessonsAdvancedPart1Data.lessons + RLessonsAdvancedPart2Data.lessons
    val allLessons = beginner + intermediate + advanced

    assertEquals(25, beginner.size)
    assertEquals(35, intermediate.size)
    assertEquals(34, advanced.size)
    assertEquals(94, allLessons.size)
    assertEquals((1..94).toList(), allLessons.map { it.number })
    assertEquals(94, allLessons.map { it.id }.toSet().size)

    allLessons.forEach { lesson ->
      assertTrue("${lesson.id} topic blank", lesson.topicName.isNotBlank())
      assertTrue("${lesson.id} intro blank", lesson.introduction.isNotBlank())
      assertTrue("${lesson.id} def blank", lesson.definition.isNotBlank())
      assertTrue("${lesson.id} detail blank", lesson.detailedExplanation.isNotBlank())
      assertTrue("${lesson.id} points empty", lesson.importantPoints.isNotEmpty())
      assertTrue("${lesson.id} syntax blank", lesson.syntax.isNotBlank())
      assertTrue("${lesson.id} example blank", lesson.exampleSummary.isNotBlank())
      assertTrue("${lesson.id} program blank", lesson.workingProgram.isNotBlank())
      assertTrue("${lesson.id} output blank", lesson.expectedOutput.isNotBlank())
      assertTrue("${lesson.id} line expl empty", lesson.lineByLineExplanation.isNotEmpty())
      assertTrue("${lesson.id} apps empty", lesson.realWorldApplications.isNotEmpty())
      assertTrue("${lesson.id} errors empty", lesson.commonErrors.isNotEmpty())
      assertTrue("${lesson.id} practice empty", lesson.practiceQuestions.isNotEmpty())
      assertEquals("${lesson.id} mcq options != 4", 4, lesson.mcq.options.size)
      assertTrue("${lesson.id} mcq expl blank", lesson.mcq.explanation.isNotBlank())
    }

    val programs = RProgramsData.programs
    assertEquals(60, programs.size)
    assertEquals((1..60).toList(), programs.map { it.number })
    assertEquals(60, programs.map { it.id }.toSet().size)
    assertTrue(programs.all { it.sourceCode.isNotBlank() && it.expectedOutput.isNotBlank() && it.explanation.isNotBlank() })
    RProgramCategory.entries.forEach { cat ->
      assertTrue("Missing category $cat in RProgramsData", programs.any { it.category == cat })
    }

    val practice = RPracticeAndQuizData.practiceProblems
    assertEquals(10, practice.size)
    assertTrue(practice.all { it.testCases.size == 3 && it.starterCode.isNotBlank() && it.hint.isNotBlank() })

    val quizzes = RPracticeAndQuizData.quizQuestions
    assertEquals(60, quizzes.size)
    assertEquals(20, quizzes.count { it.level == RLevel.BEGINNER })
    assertEquals(20, quizzes.count { it.level == RLevel.INTERMEDIATE })
    assertEquals(20, quizzes.count { it.level == RLevel.ADVANCED })
    assertTrue(quizzes.all { it.options.size == 4 && it.explanation.isNotBlank() })

    val interview = RInterviewData.questions
    assertEquals(50, interview.size)
    assertEquals((1..50).toList(), interview.map { it.number })
    assertEquals(50, interview.map { it.id }.toSet().size)
    assertTrue(RInterviewData.categories.containsAll(listOf("All", "Basics & Types", "Control Flow & Functions", "Data Structures", "Strings, Regex & Files", "OOP & Apply Family", "Statistics & Visualization")))

    val info = RHistoryAndSetupData.info
    assertEquals("R 4.6.2", info.currentStableVersion)
    assertEquals("October 29, 2026", info.currentReleaseDate)
    assertEquals("Diversified Portfolio", info.currentCodename)
    assertTrue(info.creatorsOverview.contains("Ross Ihaka"))
    assertTrue(info.creatorsOverview.contains("Robert Gentleman"))
    assertTrue(info.creatorsOverview.contains("University of Auckland"))
    assertTrue(info.relationshipWithS.contains("Bell Laboratories"))
    assertTrue(info.whatIsCran.contains("Comprehensive R Archive Network"))
    assertTrue(info.whatIsPosit.contains("Posit"))
    assertTrue(info.rVsRStudio.size >= 4)
    assertTrue(info.rVsPython.size >= 5)
    assertTrue(info.osInstallSteps.size >= 5)
    assertEquals(7, info.rstudioPanels.size)
    assertTrue(info.workflowSteps.size >= 4)
  }

  @Test
  fun `2 execute and verify all 60 practical R programs against live Judge0 R`() = runBlocking(Dispatchers.IO) {
    // Also verify default starter code in R Compiler
    val starterRes = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.R,
      code = RCompilerUiState.DEFAULT_R_PROGRAM,
      stdin = RCompilerUiState.DEFAULT_R_STDIN
    )
    assertTrue("Starter R program failed: ${starterRes.compilerError} ${starterRes.runtimeError}", starterRes.success)
    assertTrue(starterRes.output.contains("Mean: 86.4"))

    val mismatches = mutableListOf<String>()
    RProgramsData.programs.forEachIndexed { index, prog ->
      if (index > 0) delay(450L)
      val res = Judge0CompilerService.executeProgram(
        language = CompilerLanguage.R,
        code = prog.sourceCode,
        stdin = prog.sampleStdin
      )
      val actual = normalize(res.output)
      val expected = normalize(prog.expectedOutput)
      if (!res.success || res.compilerError.isNotBlank() || res.runtimeError.isNotBlank()) {
        mismatches.add("#${prog.number} (${prog.title}) FAILED (${res.statusDescription}): err=[${res.compilerError} ${res.runtimeError}] out=[$actual]")
      } else if (actual != expected) {
        mismatches.add("#${prog.number} (${prog.title}) OUTPUT MISMATCH:\n  expected=[$expected]\n  actual=[$actual]")
      }
    }

    assertTrue(
      "Found ${mismatches.size} failing/mismatched R practical programs:\n${mismatches.joinToString("\n")}",
      mismatches.isEmpty()
    )
  }

  @Test
  fun `3 execute and verify all 10 R practice problems, dynamic lessons, and error diagnostics on Judge0`() = runBlocking(Dispatchers.IO) {
    // Verify dynamic / runtime-dependent advanced lessons cleanly
    val dynamicLessonIds = listOf("r_l_73", "r_l_78", "r_l_79", "r_l_81", "r_l_82", "r_l_83", "r_l_84", "r_l_86", "r_l_90", "r_l_91", "r_l_92", "r_l_93", "r_l_94")
    val allLessons = RLessonsBeginnerData.lessons +
      RLessonsIntermediatePart1Data.lessons + RLessonsIntermediatePart2Data.lessons +
      RLessonsAdvancedPart1Data.lessons + RLessonsAdvancedPart2Data.lessons

    val lessonIssues = mutableListOf<String>()
    dynamicLessonIds.forEachIndexed { idx, lid ->
      if (idx > 0) delay(400L)
      val lesson = allLessons.first { it.id == lid }
      val res = Judge0CompilerService.executeProgram(CompilerLanguage.R, lesson.workingProgram, lesson.sampleStdin)
      val actual = normalize(res.output)
      val expected = normalize(lesson.expectedOutput)
      if (!res.success || res.runtimeError.isNotBlank()) {
        lessonIssues.add("$lid (${lesson.topicName}) FAILED: ${res.runtimeError} out=[$actual]")
      } else if (actual != expected) {
        lessonIssues.add("$lid (${lesson.topicName}) MISMATCH: expected=[$expected] vs actual=[$actual]")
      }
    }
    assertTrue("Dynamic lesson issues:\n${lessonIssues.joinToString("\n")}", lessonIssues.isEmpty())

    // Verify all 10 practice problems (3 test cases each)
    val pracFailures = mutableListOf<String>()
    RPracticeAndQuizData.practiceProblems.forEach { prob ->
      prob.testCases.forEach { tc ->
        delay(400L)
        val res = Judge0CompilerService.executeProgram(CompilerLanguage.R, prob.starterCode, tc.stdin)
        val actual = normalize(res.output)
        val expected = normalize(tc.expectedOutput)
        if (!res.success || res.runtimeError.isNotBlank() || actual != expected) {
          pracFailures.add("${prob.id} [${tc.label}] -> expected=[$expected], actual=[$actual], err=[${res.runtimeError}]")
        }
      }
    }
    assertTrue("Practice problem failures:\n${pracFailures.joinToString("\n")}", pracFailures.isEmpty())

    // Syntax error & Runtime error checks
    delay(400L)
    val syntaxErr = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.R,
      code = "x <- c(1, 2, \nprint(x)"
    )
    assertFalse(syntaxErr.success)
    assertTrue(
      "Expected R syntax error diagnostic",
      syntaxErr.runtimeError.isNotBlank() || syntaxErr.compilerError.isNotBlank()
    )

    delay(400L)
    val runtimeErr = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.R,
      code = "stop('Intentional R runtime failure')"
    )
    assertFalse(runtimeErr.success)
    assertTrue(
      "Expected stop() error message in runtimeError",
      runtimeErr.runtimeError.contains("Intentional R runtime failure")
    )
  }

  @Test
  fun `4 verify RProgressDataStore persistence for lessons bookmarks programs quizzes retry wrong and saved scripts`() = runBlocking(Dispatchers.IO) {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val store = RProgressDataStore(app)

    store.toggleLessonCompleted("r_l_05")
    store.toggleLessonBookmarked("r_l_12")
    store.setLastOpenedLesson("r_l_26")
    store.toggleProgramCompleted("r_p_10")
    store.recordQuizResult("r_q_b01", isCorrect = false)
    store.recordQuizResult("r_q_b02", isCorrect = true)
    store.updateQuizBestScore(RLevel.BEGINNER, 17)
    store.recordPracticeAttempt(
      RPracticeHistoryEntry(
        problemId = "r_prac_01",
        problemTitle = "Vector Sum and Rounded Mean",
        passedCount = 3,
        totalCount = 3,
        timestampMillis = 123456L
      )
    )
    val saved = CSavedProgram(
      id = "saved_r_1",
      title = "Demo Saved R Script",
      code = RCompilerUiState.DEFAULT_R_PROGRAM,
      stdin = "",
      savedAtMillis = 999888L,
      languageId = CompilerLanguage.R.id
    )
    store.saveProgram(saved)

    val loaded = withTimeout(3000) {
      store.progressFlow.first { p ->
        p.completedLessonIds.contains("r_l_05") &&
          p.bookmarkedLessonIds.contains("r_l_12") &&
          p.completedProgramIds.contains("r_p_10") &&
          p.wrongQuizIds.contains("r_q_b01") &&
          p.correctQuizIds.contains("r_q_b02") &&
          p.solvedPracticeIds.contains("r_prac_01") &&
          p.savedPrograms.any { it.id == "saved_r_1" }
      }
    }
    assertEquals("r_l_26", loaded.lastOpenedLessonId)
    assertEquals(17, loaded.beginnerQuizBest)
    assertTrue(loaded.practiceHistory.any { it.problemId == "r_prac_01" })

    // Fixing previously wrong quiz clears it from wrongQuizIds
    store.recordQuizResult("r_q_b01", isCorrect = true)
    store.deleteSavedProgram("saved_r_1")
    store.setLastOpenedLesson("r_l_01")
    val updated = withTimeout(3000) {
      store.progressFlow.first { p ->
        !p.wrongQuizIds.contains("r_q_b01") &&
          p.correctQuizIds.contains("r_q_b01") &&
          p.savedPrograms.none { it.id == "saved_r_1" }
      }
    }
    assertTrue(updated.savedPrograms.none { it.id == "saved_r_1" })
  }

  @Test
  fun `5 verify PbrainViewModel routes R card and Compose UI navigates all R module tabs cleanly`() {
    val pbrainVm = PbrainViewModel()
    val rTopic = pbrainVm.allTopics.first { it.id == "r_programming" }
    pbrainVm.openTopic(rTopic)
    assertTrue(pbrainVm.uiState.value.currentScreen is Screen.RCourse)

    val app = ApplicationProvider.getApplicationContext<Application>()
    val rVm = RCourseViewModel(app)

    composeTestRule.setContent {
      RCourseHubScreen(
        initialTab = RCourseTab.HOME,
        onNavigateBack = { pbrainVm.navigateBack() },
        rCourseViewModel = rVm
      )
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("r_course_progress_strip").assertIsDisplayed()
    composeTestRule.onNodeWithTag("r_resume_lesson_button").assertIsDisplayed()

    // Switch to Lessons tab & verify lesson navigation, bookmark, and hidden MCQ feedback
    composeTestRule.onNodeWithTag("r_tab_lessons").performClick()
    composeTestRule.waitForIdle()
    assertEquals(0, composeTestRule.onAllNodesWithTag("r_lesson_mcq_feedback").fetchSemanticsNodes().size)
    composeTestRule.onNodeWithTag("r_lesson_bookmark_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("r_next_lesson_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals("r_l_02", rVm.uiState.value.selectedLessonId)

    // Switch to Programs tab & launch in R Compiler
    composeTestRule.onNodeWithTag("r_tab_programs").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("r_program_run_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(RCourseTab.COMPILER, rVm.uiState.value.activeTab)

    // Verify Compiler controls & batch card
    composeTestRule.onNodeWithTag("r_compiler_run_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("r_compiler_reset_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("r_compiler_save_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("r_compiler_batch_run_button").performScrollTo().assertIsDisplayed()

    // Switch to Practice tab & verify hint toggle
    composeTestRule.onNodeWithTag("r_tab_practice").performClick()
    composeTestRule.waitForIdle()
    assertEquals(0, composeTestRule.onAllNodesWithTag("r_prac_hint_box").fetchSemanticsNodes().size)
    composeTestRule.onNodeWithTag("r_prac_hint_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(1, composeTestRule.onAllNodesWithTag("r_prac_hint_box").fetchSemanticsNodes().size)

    // Switch to Quiz tab & verify explanation strictly hidden before submit, then retry wrong
    composeTestRule.onNodeWithTag("r_tab_quiz").performClick()
    composeTestRule.waitForIdle()
    assertEquals(0, composeTestRule.onAllNodesWithTag("r_quiz_r_q_b01_explanation").fetchSemanticsNodes().size)

    composeTestRule.onNodeWithTag("r_quiz_r_q_b01_opt_0").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("r_quiz_r_q_b01_submit").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(1, composeTestRule.onAllNodesWithTag("r_quiz_r_q_b01_explanation").fetchSemanticsNodes().size)

    composeTestRule.onNodeWithTag("r_quiz_retry_wrong_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(rVm.uiState.value.retryWrongOnly)

    // Switch to Interview tab
    composeTestRule.onNodeWithTag("r_tab_interview").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("r_interview_list").assertIsDisplayed()

    // Back button returns to Home
    composeTestRule.onNodeWithTag("r_course_back_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(Screen.Home, pbrainVm.uiState.value.currentScreen)
  }
}
