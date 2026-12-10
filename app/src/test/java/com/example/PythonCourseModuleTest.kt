package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.CProgressDataStore
import com.example.data.PythonHistoryAndOverviewData
import com.example.data.PythonInterviewData
import com.example.data.PythonLessonsAdvancedPart1
import com.example.data.PythonLessonsAdvancedPart2
import com.example.data.PythonLessonsBeginnerPart1
import com.example.data.PythonLessonsBeginnerPart2
import com.example.data.PythonLessonsIntermediatePart1
import com.example.data.PythonLessonsIntermediatePart2
import com.example.data.PythonMiniProjectsData
import com.example.data.PythonPracticeAndQuizData
import com.example.data.PythonProgramsPart1Data
import com.example.data.PythonProgramsPart2Data
import com.example.model.CSavedProgram
import com.example.model.CompilerLanguage
import com.example.model.PythonCompilerUiState
import com.example.model.PythonCourseTab
import com.example.model.PythonLevel
import com.example.model.PythonPracticeHistoryEntry
import com.example.model.Screen
import com.example.network.Judge0CompilerService
import com.example.ui.screens.PythonCourseHubScreen
import com.example.ui.viewmodel.PbrainViewModel
import com.example.ui.viewmodel.PythonCourseViewModel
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
class PythonCourseModuleTest {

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
  fun `1 verify 106 Python lessons 100 programs 10 mini projects 100 interview QAs and history`() {
    val beginner = PythonLessonsBeginnerPart1.lessons + PythonLessonsBeginnerPart2.lessons
    val intermediate = PythonLessonsIntermediatePart1.lessons + PythonLessonsIntermediatePart2.lessons
    val advanced = PythonLessonsAdvancedPart1.lessons + PythonLessonsAdvancedPart2.lessons
    val allLessons = beginner + intermediate + advanced

    assertEquals(36, beginner.size)
    assertEquals(31, intermediate.size)
    assertEquals(39, advanced.size)
    assertEquals(106, allLessons.size)
    assertEquals(106, allLessons.map { it.id }.toSet().size)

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

    val allPrograms = PythonProgramsPart1Data.programs + PythonProgramsPart2Data.programs
    assertEquals(100, allPrograms.size)
    assertEquals((1..100).toList(), allPrograms.map { it.number })
    assertTrue(allPrograms.all { it.sourceCode.isNotBlank() && it.expectedOutput.isNotBlank() })

    val miniProjects = PythonMiniProjectsData.projects
    assertEquals(10, miniProjects.size)
    assertEquals((1..10).toList(), miniProjects.map { it.number })
    assertTrue(miniProjects.all { it.requirements.isNotEmpty() && it.stepByStepExplanation.isNotEmpty() && it.sourceCode.isNotBlank() })

    val interview = PythonInterviewData.questions
    assertEquals(100, interview.size)
    assertEquals((1..100).toList(), interview.map { it.number })
    assertTrue(PythonInterviewData.categories.containsAll(listOf("All", "Basics", "OOP", "NumPy", "Pandas", "Django", "Flask", "Advanced Python")))

    val quizzes = PythonPracticeAndQuizData.quizQuestions
    assertEquals(15, quizzes.count { it.level == PythonLevel.BEGINNER })
    assertEquals(15, quizzes.count { it.level == PythonLevel.INTERMEDIATE })
    assertEquals(15, quizzes.count { it.level == PythonLevel.ADVANCED })

    val info = PythonHistoryAndOverviewData.info
    assertTrue(info.creatorOverview.contains("Guido van Rossum"))
    assertTrue(info.creatorOverview.contains("1989"))
    assertTrue(info.creatorOverview.contains("1991"))
    assertTrue(info.python2VsPython3.size >= 5)
    assertTrue(info.latestVersions.isNotEmpty())
  }

  @Test
  fun `2 verify live Judge0 Python execution welcome stdin programs mini project error handling and grader`() = runBlocking(Dispatchers.IO) {
    // 1. Default Welcome Greeting with stdin = "Manya"
    val welcomeRes = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.PYTHON,
      code = PythonCompilerUiState.DEFAULT_PYTHON_PROGRAM,
      stdin = PythonCompilerUiState.DEFAULT_PYTHON_STDIN
    )
    assertTrue("Welcome Python failed: ${welcomeRes.compilerError} ${welcomeRes.runtimeError}", welcomeRes.success)
    assertEquals("Enter your name: Welcome to Pbrain Manya", welcomeRes.output.trim())

    // 2. Program #1 Hello World + #2 Add Two Numbers
    val prog1 = PythonProgramsPart1Data.programs.first { it.number == 1 }
    val res1 = Judge0CompilerService.executeProgram(CompilerLanguage.PYTHON, prog1.sourceCode, prog1.sampleStdin)
    assertTrue("Program #1 failed: ${res1.runtimeError}", res1.success)
    assertEquals(prog1.expectedOutput.trim(), res1.output.trim())

    delay(350L)
    val prog2 = PythonProgramsPart1Data.programs.first { it.number == 2 }
    val res2 = Judge0CompilerService.executeProgram(CompilerLanguage.PYTHON, prog2.sourceCode, prog2.sampleStdin)
    assertTrue("Program #2 failed: ${res2.runtimeError}", res2.success)
    assertEquals(prog2.expectedOutput.trim(), res2.output.trim())

    delay(350L)
    // 3. Mini Project #1 Smart Scientific Calculator
    val calcProj = PythonMiniProjectsData.projects.first { it.number == 1 }
    val calcRes = Judge0CompilerService.executeProgram(CompilerLanguage.PYTHON, calcProj.sourceCode, calcProj.sampleStdin)
    assertTrue("Calc Mini Project failed: ${calcRes.runtimeError}", calcRes.success)
    assertEquals(calcProj.expectedOutput.trim(), calcRes.output.trim())

    delay(350L)
    // 4. SyntaxError detection
    val syntaxErrRes = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.PYTHON,
      code = "def broken(:\n    print('oops')"
    )
    assertFalse(syntaxErrRes.success)
    assertTrue("Expected syntax error message", syntaxErrRes.runtimeError.isNotBlank() || syntaxErrRes.compilerError.isNotBlank())

    delay(350L)
    // 5. Runtime ZeroDivisionError detection
    val zeroDivRes = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.PYTHON,
      code = "print(10 / 0)"
    )
    assertFalse(zeroDivRes.success)
    assertTrue("Expected ZeroDivisionError in runtimeError", zeroDivRes.runtimeError.contains("ZeroDivisionError"))

    delay(350L)
    // 6. Coding Practice multi-test-case grading via PythonCourseViewModel
    val app = ApplicationProvider.getApplicationContext<Application>()
    val pyVm = PythonCourseViewModel(app)
    pyVm.selectPracticeProblem("py_prac_01")
    pyVm.submitPracticeCode()

    val start = System.currentTimeMillis()
    while (pyVm.uiState.value.isPracticeRunning && System.currentTimeMillis() - start < 60_000) {
      delay(250)
    }
    val graded = pyVm.uiState.value
    assertFalse("Python practice grading timed out", graded.isPracticeRunning)
    assertEquals(3, graded.practiceEvaluations.size)
    assertTrue("Expected all 3 Python test cases to pass: ${graded.practiceRunStatus}", graded.practiceEvaluations.all { it.passed })
  }

  @Test
  fun `3 verify Python DataStore persistence for lessons programs projects quizzes saved scripts and practice`() = runBlocking(Dispatchers.IO) {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val store = CProgressDataStore(app)

    store.togglePythonLessonCompleted("py_b_04")
    store.setLastOpenedPythonLesson("py_i_03")
    store.togglePythonProgramCompleted("py_p_10")
    store.togglePythonProjectCompleted("py_proj_02")
    store.recordPythonQuizResult("py_q_b01", isCorrect = true)
    store.updatePythonQuizBestScore(PythonLevel.BEGINNER, 13)
    store.recordPythonPracticeAttempt(
      PythonPracticeHistoryEntry(
        problemId = "py_prac_02",
        problemTitle = "Even or Odd Classifier",
        passedCount = 3,
        totalCount = 3,
        timestampMillis = 222333L
      )
    )
    val saved = CSavedProgram(
      id = "saved_py_1",
      title = "Demo Saved Python",
      code = PythonCompilerUiState.DEFAULT_PYTHON_PROGRAM,
      stdin = PythonCompilerUiState.DEFAULT_PYTHON_STDIN,
      savedAtMillis = 888999L,
      languageId = CompilerLanguage.PYTHON.id
    )
    store.savePythonProgram(saved)

    val loaded = withTimeout(3000) {
      store.pythonProgressFlow.first { p ->
        p.completedLessonIds.contains("py_b_04") &&
          p.completedProgramIds.contains("py_p_10") &&
          p.completedProjectIds.contains("py_proj_02") &&
          p.solvedPracticeIds.contains("py_prac_02") &&
          p.savedPrograms.any { it.id == "saved_py_1" }
      }
    }
    assertEquals("py_i_03", loaded.lastOpenedLessonId)
    assertTrue(loaded.correctQuizIds.contains("py_q_b01"))
    assertEquals(13, loaded.beginnerQuizBest)
    assertTrue(loaded.practiceHistory.any { it.problemId == "py_prac_02" })

    store.deletePythonSavedProgram("saved_py_1")
    store.setLastOpenedPythonLesson("py_b_01")
    val afterDelete = withTimeout(3000) {
      store.pythonProgressFlow.first { p -> p.savedPrograms.none { it.id == "saved_py_1" } }
    }
    assertTrue(afterDelete.savedPrograms.none { it.id == "saved_py_1" })
  }

  @Test
  fun `4 verify PbrainViewModel routes Python card and UI navigates all Python module tabs cleanly`() {
    val pbrainVm = PbrainViewModel()
    val pythonTopic = pbrainVm.allTopics.first { it.id == "lang_python" }
    pbrainVm.openTopic(pythonTopic)
    assertTrue(pbrainVm.uiState.value.currentScreen is Screen.PythonCourse)

    val app = ApplicationProvider.getApplicationContext<Application>()
    val pyVm = PythonCourseViewModel(app)

    composeTestRule.setContent {
      PythonCourseHubScreen(
        initialTab = PythonCourseTab.HOME,
        onNavigateBack = { pbrainVm.navigateBack() },
        pythonCourseViewModel = pyVm
      )
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("py_course_progress_strip").assertIsDisplayed()
    composeTestRule.onNodeWithTag("py_resume_lesson_button").assertIsDisplayed()

    // Switch to Lessons tab & advance Lesson 1 -> Lesson 2
    composeTestRule.onNodeWithTag("py_tab_lessons").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("py_next_lesson_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals("py_b_02", pyVm.uiState.value.selectedLessonId)

    // Switch to Mini Projects tab & launch in Python Compiler
    composeTestRule.onNodeWithTag("py_tab_projects").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("py_project_run_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(PythonCourseTab.COMPILER, pyVm.uiState.value.activeTab)

    // Verify Compiler controls
    composeTestRule.onNodeWithTag("py_compiler_run_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("py_compiler_reset_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("py_compiler_save_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("py_compiler_stdin_input").performScrollTo().assertIsDisplayed()

    // Switch to Quiz tab & ensure explanation hidden before submit
    composeTestRule.onNodeWithTag("py_tab_quiz").performClick()
    composeTestRule.waitForIdle()
    assertEquals(0, composeTestRule.onAllNodesWithTag("py_quiz_py_q_b01_explanation").fetchSemanticsNodes().size)

    composeTestRule.onNodeWithTag("py_quiz_py_q_b01_opt_1").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("py_quiz_py_q_b01_submit").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(1, composeTestRule.onAllNodesWithTag("py_quiz_py_q_b01_explanation").fetchSemanticsNodes().size)

    // Switch to Interview tab
    composeTestRule.onNodeWithTag("py_tab_interview").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("py_interview_list").assertIsDisplayed()

    // Back button returns to Home
    composeTestRule.onNodeWithTag("py_course_back_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(Screen.Home, pbrainVm.uiState.value.currentScreen)
  }
}
