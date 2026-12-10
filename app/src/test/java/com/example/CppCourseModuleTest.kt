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
import com.example.data.CppHistoryAndOverviewData
import com.example.data.CppInterviewData
import com.example.data.CppLessonsAdvancedPart1
import com.example.data.CppLessonsAdvancedPart2
import com.example.data.CppLessonsBeginnerData
import com.example.data.CppLessonsIntermediateData
import com.example.data.CppPracticeAndQuizData
import com.example.data.CppProgramsPart1Data
import com.example.data.CppProgramsPart2Data
import com.example.model.CSavedProgram
import com.example.model.CompilerLanguage
import com.example.model.CppCompilerUiState
import com.example.model.CppCourseTab
import com.example.model.CppLevel
import com.example.model.CppPracticeHistoryEntry
import com.example.model.Screen
import com.example.network.Judge0CompilerService
import com.example.ui.screens.CppCourseHubScreen
import com.example.ui.viewmodel.CppCourseViewModel
import com.example.ui.viewmodel.PbrainViewModel
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import com.example.data.cppdb.CppLessonRepository
import com.example.data.cppdb.PbrainCppDatabase
import com.example.ui.viewmodel.CppLessonViewModel
import java.util.UUID
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class CppCourseModuleTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private val testDispatcher = UnconfinedTestDispatcher()
  private lateinit var database: PbrainCppDatabase
  private lateinit var lessonRepository: CppLessonRepository
  private lateinit var viewModelStore: ViewModelStore
  private lateinit var roomExecutor: ExecutorService

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
    viewModelStore = ViewModelStore()
    roomExecutor = Executors.newSingleThreadExecutor()
    val context = ApplicationProvider.getApplicationContext<Context>()
    database = Room.inMemoryDatabaseBuilder(context, PbrainCppDatabase::class.java)
      .allowMainThreadQueries()
      .setQueryExecutor(roomExecutor)
      .setTransactionExecutor(roomExecutor)
      .build()
    lessonRepository = CppLessonRepository(database.cppLessonDao())
  }

  @After
  fun tearDown() {
    viewModelStore.clear()
    roomExecutor.shutdown()
    roomExecutor.awaitTermination(2, TimeUnit.SECONDS)
    database.close()
    Dispatchers.resetMain()
  }

  private fun createLessonViewModel(): CppLessonViewModel {
    val provider = ViewModelProvider(
      viewModelStore,
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return CppLessonViewModel(lessonRepository) as T
        }
      }
    )
    return provider["cpp_lesson_vm_${UUID.randomUUID()}", CppLessonViewModel::class.java]
  }

  @Test
  fun `1 verify 82 C++ lessons 100 programs 100 interview QAs and history standards`() {
    val beginner = CppLessonsBeginnerData.lessons
    val intermediate = CppLessonsIntermediateData.lessons
    val advanced = CppLessonsAdvancedPart1.lessons + CppLessonsAdvancedPart2.lessons
    val allLessons = beginner + intermediate + advanced

    assertEquals(26, beginner.size)
    assertEquals(23, intermediate.size)
    assertEquals(33, advanced.size)
    assertEquals(82, allLessons.size)
    assertEquals(82, allLessons.map { it.id }.toSet().size)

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

    val allPrograms = CppProgramsPart1Data.programs + CppProgramsPart2Data.programs
    assertEquals(100, allPrograms.size)
    assertEquals((1..100).toList(), allPrograms.map { it.number })
    assertTrue(allPrograms.all { it.sourceCode.contains("main(") && it.expectedOutput.isNotBlank() })

    val interview = CppInterviewData.questions
    assertEquals(100, interview.size)
    assertEquals((1..100).toList(), interview.map { it.number })

    val quizzes = CppPracticeAndQuizData.quizQuestions
    assertEquals(15, quizzes.count { it.level == CppLevel.BEGINNER })
    assertEquals(15, quizzes.count { it.level == CppLevel.INTERMEDIATE })
    assertEquals(15, quizzes.count { it.level == CppLevel.ADVANCED })

    val standards = CppHistoryAndOverviewData.info.standards.map { it.standardName }
    assertEquals(
      listOf("C++98", "C++03", "C++11", "C++14", "C++17", "C++20", "C++23", "C++26"),
      standards
    )
  }

  @Test
  fun `2 verify live Judge0 C++ execution welcome cin compile error runtime error and test cases`() = runBlocking(Dispatchers.IO) {
    // 1. Default Welcome to Pbrain C++
    val welcomeRes = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.CPP,
      code = CppCompilerUiState.DEFAULT_CPP_PROGRAM,
      stdin = ""
    )
    assertTrue("Welcome C++ failed: ${welcomeRes.compilerError} ${welcomeRes.runtimeError}", welcomeRes.success)
    assertEquals("Welcome to Pbrain C++", welcomeRes.output.trim())

    // 2. Custom cin + arithmetic (Program #3 Add Two Numbers)
    val addProg = CppProgramsPart1Data.programs.first { it.number == 3 }
    val addRes = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.CPP,
      code = addProg.sourceCode,
      stdin = addProg.sampleStdin
    )
    assertTrue("Add program failed: ${addRes.compilerError} ${addRes.runtimeError}", addRes.success)
    assertEquals(addProg.expectedOutput.trim(), addRes.output.trim())

    // 3. Program #99 Simple Calculator Project
    val calcProj = CppProgramsPart2Data.programs.first { it.number == 99 }
    val calcRes = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.CPP,
      code = calcProj.sourceCode,
      stdin = calcProj.sampleStdin
    )
    assertTrue("Calc project failed: ${calcRes.compilerError} ${calcRes.runtimeError}", calcRes.success)
    assertEquals(calcProj.expectedOutput.trim(), calcRes.output.trim())

    // 4. Compilation error detection
    val compileErrRes = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.CPP,
      code = """#include <iostream>
int main() { std::cout << "missing semi" return 0; }"""
    )
    assertFalse(compileErrRes.success)
    assertTrue("Expected compilerError text", compileErrRes.compilerError.isNotBlank())

    // 5. Runtime error (uncaught exception / SIGABRT)
    val runtimeErrRes = Judge0CompilerService.executeProgram(
      language = CompilerLanguage.CPP,
      code = """#include <stdexcept>
int main() { throw std::runtime_error("crash_test"); }"""
    )
    assertFalse(runtimeErrRes.success)
    assertTrue("Expected runtimeError text", runtimeErrRes.runtimeError.isNotBlank())

    // 6. Coding Practice multi-test-case grading via CppCourseViewModel
    val app = ApplicationProvider.getApplicationContext<Application>()
    val cppVm = CppCourseViewModel(app)
    cppVm.selectPracticeProblem("cpp_prac_01") // Sum of Two Integers
    cppVm.submitPracticeCode()

    val start = System.currentTimeMillis()
    while (cppVm.uiState.value.isPracticeRunning && System.currentTimeMillis() - start < 60_000) {
      kotlinx.coroutines.delay(250)
    }
    val graded = cppVm.uiState.value
    assertFalse("Practice run timed out", graded.isPracticeRunning)
    assertEquals(3, graded.practiceEvaluations.size)
    assertTrue("Expected all 3 test cases to pass: ${graded.practiceRunStatus}", graded.practiceEvaluations.all { it.passed })
  }

  @Test
  fun `3 verify C++ DataStore persistence for lessons programs quizzes saved code and practice`() = runBlocking(Dispatchers.IO) {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val store = CProgressDataStore(app)

    store.toggleCppLessonCompleted("cpp_b_03")
    store.setLastOpenedCppLesson("cpp_i_05")
    store.toggleCppProgramCompleted("cpp_p_24")
    store.recordCppQuizResult("cpp_q_b01", isCorrect = true)
    store.updateCppQuizBestScore(CppLevel.BEGINNER, 14)
    store.recordCppPracticeAttempt(
      CppPracticeHistoryEntry(
        problemId = "cpp_prac_02",
        problemTitle = "Even or Odd Classifier",
        passedCount = 3,
        totalCount = 3,
        timestampMillis = 123456L
      )
    )
    val savedProg = CSavedProgram(
      id = "saved_cpp_1",
      title = "Demo Saved C++",
      code = CppCompilerUiState.DEFAULT_CPP_PROGRAM,
      stdin = "",
      savedAtMillis = 999999L,
      languageId = CompilerLanguage.CPP.id
    )
    store.saveCppProgram(savedProg)

    val loaded = withTimeout(3000) {
      store.cppProgressFlow.first { p ->
        p.completedLessonIds.contains("cpp_b_03") &&
          p.completedProgramIds.contains("cpp_p_24") &&
          p.solvedPracticeIds.contains("cpp_prac_02") &&
          p.savedPrograms.any { it.id == "saved_cpp_1" }
      }
    }
    assertEquals("cpp_i_05", loaded.lastOpenedLessonId)
    assertTrue(loaded.correctQuizIds.contains("cpp_q_b01"))
    assertEquals(14, loaded.beginnerQuizBest)
    assertTrue(loaded.practiceHistory.any { it.problemId == "cpp_prac_02" })

    store.deleteCppSavedProgram("saved_cpp_1")
    store.setLastOpenedCppLesson("cpp_b_01")
    val afterDelete = withTimeout(3000) {
      store.cppProgressFlow.first { p -> p.savedPrograms.none { it.id == "saved_cpp_1" } }
    }
    assertTrue(afterDelete.savedPrograms.none { it.id == "saved_cpp_1" })
  }

  @Test
  fun `4 verify PbrainViewModel routes C++ card and UI navigates all C++ module tabs cleanly`() {
    val pbrainVm = PbrainViewModel()
    val cppTopic = pbrainVm.allTopics.first { it.id == "lang_cpp" }
    pbrainVm.openTopic(cppTopic)
    assertTrue(pbrainVm.uiState.value.currentScreen is Screen.CppCourse)

    val app = ApplicationProvider.getApplicationContext<Application>()
    val cppVm = CppCourseViewModel(app)
    val lessonVm = createLessonViewModel()

    composeTestRule.setContent {
      CppCourseHubScreen(
        initialTab = CppCourseTab.HOME,
        onNavigateBack = { pbrainVm.navigateBack() },
        cppCourseViewModel = cppVm,
        cppLessonViewModel = lessonVm
      )
    }
    composeTestRule.waitUntil(3000) { lessonVm.uiState.value.allLessons.size == 82 }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("cpp_course_progress_strip").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cpp_resume_lesson_button").assertIsDisplayed()

    // Switch to Lessons tab -> Tier Overview -> Beginner Tier -> Lesson 1 -> Next Lesson
    composeTestRule.onNodeWithTag("cpp_tab_lessons").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cpp_nav_tier_beginner").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cpp_nav_lesson_card_cpp_b_01").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("cpp_next_lesson_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals("cpp_b_02", lessonVm.uiState.value.lastOpenedLesson?.id)

    // Switch to Programs tab & test Run Program button opens C++ Compiler
    composeTestRule.onNodeWithTag("cpp_tab_programs").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cpp_program_run_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(CppCourseTab.COMPILER, cppVm.uiState.value.activeTab)

    // Verify Compiler controls
    composeTestRule.onNodeWithTag("cpp_compiler_run_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cpp_compiler_reset_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cpp_compiler_save_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cpp_compiler_stdin_input").performScrollTo().assertIsDisplayed()

    // Switch to Quiz tab & ensure explanation is hidden before submitting
    composeTestRule.onNodeWithTag("cpp_tab_quiz").performClick()
    composeTestRule.waitForIdle()
    assertEquals(0, composeTestRule.onAllNodesWithTag("cpp_quiz_cpp_q_b01_explanation").fetchSemanticsNodes().size)

    composeTestRule.onNodeWithTag("cpp_quiz_cpp_q_b01_opt_1").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("cpp_quiz_cpp_q_b01_submit").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(1, composeTestRule.onAllNodesWithTag("cpp_quiz_cpp_q_b01_explanation").fetchSemanticsNodes().size)

    // Switch to Interview Q&A tab
    composeTestRule.onNodeWithTag("cpp_tab_interview").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cpp_interview_list").assertIsDisplayed()

    // Back button returns to Home
    composeTestRule.onNodeWithTag("cpp_course_back_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(Screen.Home, pbrainVm.uiState.value.currentScreen)
  }
}
