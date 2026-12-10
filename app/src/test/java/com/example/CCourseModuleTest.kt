package com.example

import android.app.Application
import android.os.Looper
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.CExtendedProgressDataStore
import com.example.data.CHistoryAndOverviewData
import com.example.data.CInterviewData
import com.example.data.CLessonsAdvancedPart1
import com.example.data.CLessonsAdvancedPart2
import com.example.data.CLessonsBeginnerPart1
import com.example.data.CLessonsBeginnerPart2
import com.example.data.CLessonsIntermediatePart1
import com.example.data.CLessonsIntermediatePart2
import com.example.data.CMiniProjectsData
import com.example.data.CPracticeAndQuizData
import com.example.data.CProgramsPart1Data
import com.example.data.CProgramsPart2Data
import com.example.model.CCourseTab
import com.example.model.CLevel
import com.example.model.CPracticeHistoryEntry
import com.example.model.CProgramCategory
import com.example.model.CompilerLanguage
import com.example.network.Judge0CompilerService
import com.example.ui.screens.CCourseHubScreen
import com.example.ui.viewmodel.CCourseViewModel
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
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CCourseModuleTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `verify 22 intro topics lineage standards and 138 structured C lessons`() {
    val info = CHistoryAndOverviewData.info
    assertEquals(22, info.introTopics.size)
    assertEquals((1..22).toList(), info.introTopics.map { it.number })
    assertTrue(info.introTopics.all { it.title.isNotBlank() && it.summary.isNotBlank() && it.keyPoints.isNotEmpty() })
    assertTrue(info.languageLineage.isNotEmpty())
    assertTrue(info.standardsTimeline.size >= 7)
    assertTrue(info.features.isNotEmpty())
    assertTrue(info.advantages.isNotEmpty() && info.disadvantages.isNotEmpty())
    assertTrue(info.applications.isNotEmpty())
    assertTrue(info.studentImportance.isNotEmpty() && info.whyLearnC.isNotEmpty())
    assertTrue(info.gccAndIdeSetup.isNotEmpty())

    val beginner = CLessonsBeginnerPart1.lessons + CLessonsBeginnerPart2.lessons
    val intermediate = CLessonsIntermediatePart1.lessons + CLessonsIntermediatePart2.lessons
    val advanced = CLessonsAdvancedPart1.lessons + CLessonsAdvancedPart2.lessons
    val allLessons = beginner + intermediate + advanced

    assertEquals(52, beginner.size)
    assertEquals(32, intermediate.size)
    assertEquals(54, advanced.size)
    assertEquals(138, allLessons.size)
    assertEquals(138, allLessons.map { it.id }.toSet().size)

    allLessons.forEach { lesson ->
      assertTrue("Blank introduction in ${lesson.id}", lesson.introduction.isNotBlank())
      assertTrue("Blank definition in ${lesson.id}", lesson.definition.isNotBlank())
      assertTrue("Blank explanation in ${lesson.id}", lesson.detailedExplanation.isNotBlank())
      assertTrue("Empty points in ${lesson.id}", lesson.importantPoints.isNotEmpty())
      assertTrue("Blank syntax in ${lesson.id}", lesson.syntax.isNotBlank())
      assertTrue("Blank program in ${lesson.id}", lesson.workingProgram.isNotBlank())
      assertTrue("Blank expected output in ${lesson.id}", lesson.expectedOutput.isNotBlank())
      assertTrue("Empty line-by-line in ${lesson.id}", lesson.lineByLineExplanation.isNotEmpty())
      assertTrue("Empty applications in ${lesson.id}", lesson.realWorldApplications.isNotEmpty())
      assertTrue("Empty commonErrors in ${lesson.id}", lesson.commonErrors.isNotEmpty())
      assertTrue("Empty practiceQuestions in ${lesson.id}", lesson.practiceQuestions.isNotEmpty())
      assertEquals("Invalid MCQ options count in ${lesson.id}", 4, lesson.mcq.options.size)
      assertTrue("Invalid correctIndex in ${lesson.id}", lesson.mcq.correctIndex in 0..3)
    }
  }

  @Test
  fun `verify 100 programs 10 mini projects 12 practice problems 45 quizzes and 100 interview Qs`() {
    val programs = CProgramsPart1Data.programs + CProgramsPart2Data.programs
    assertEquals(100, programs.size)
    assertEquals((1..100).toList(), programs.map { it.number })
    CProgramCategory.entries.forEach { cat ->
      assertTrue("Missing programs for $cat", programs.any { it.category == cat })
    }
    assertTrue(programs.all { it.sourceCode.isNotBlank() && it.expectedOutput.isNotBlank() })

    val projects = CMiniProjectsData.projects
    assertEquals(10, projects.size)
    assertEquals((1..10).toList(), projects.map { it.number })
    assertTrue(projects.all {
      it.requirements.isNotEmpty() && it.sourceCode.isNotBlank() && it.stepByStepExplanation.isNotEmpty()
    })

    val practice = CPracticeAndQuizData.practiceProblems
    assertEquals(12, practice.size)
    assertTrue(practice.all { it.starterCode.isNotBlank() && it.testCases.size == 3 })

    val quizzes = CPracticeAndQuizData.quizQuestions
    assertEquals(45, quizzes.size)
    CLevel.entries.forEach { lvl ->
      assertEquals(15, quizzes.count { it.level == lvl })
    }

    val interview = CInterviewData.questions
    assertEquals(100, interview.size)
    assertEquals((1..100).toList(), interview.map { it.number })
    assertTrue(CInterviewData.categories.contains("All"))
    assertTrue(CInterviewData.categories.size >= 15)
  }

  @Test
  fun `verify live Judge0 C execution for programs file IO mini project error handling and practice grading`() = runBlocking {
    val prog2 = (CProgramsPart1Data.programs + CProgramsPart2Data.programs).first { it.number == 2 }
    val res2 = Judge0CompilerService.executeProgram(CompilerLanguage.C, prog2.sourceCode, prog2.sampleStdin)
    assertTrue("Program #2 failed: ${res2.compilerError} ${res2.runtimeError}", res2.success)
    assertEquals(prog2.expectedOutput.trim(), res2.output.trim())

    delay(250L)
    val fileProg = (CProgramsPart1Data.programs + CProgramsPart2Data.programs).first { it.id == "c_p_092" }
    val resFile = Judge0CompilerService.executeProgram(CompilerLanguage.C, fileProg.sourceCode, fileProg.sampleStdin)
    assertTrue("File I/O program failed: ${resFile.compilerError} ${resFile.runtimeError}", resFile.success)
    assertEquals(fileProg.expectedOutput.trim(), resFile.output.trim())

    delay(250L)
    val proj1 = CMiniProjectsData.projects.first { it.id == "c_proj_01" }
    val resProj = Judge0CompilerService.executeProgram(CompilerLanguage.C, proj1.sourceCode, proj1.sampleStdin)
    assertTrue("Mini project #1 failed: ${resProj.compilerError} ${resProj.runtimeError}", resProj.success)
    assertTrue(resProj.output.contains("Topper: Kiran (94.00)"))

    delay(250L)
    val badRes = Judge0CompilerService.executeProgram(
      CompilerLanguage.C,
      "#include <stdio.h>\nint main() { printf(\"hi\" return 0; }",
      ""
    )
    assertFalse("Invalid C syntax should fail", badRes.success)
    assertTrue(badRes.compilerError.isNotBlank() || badRes.runtimeError.isNotBlank())

    // Live CCourseViewModel practice grading against all 3 test cases for c_prac_01
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = CCourseViewModel(app)
    vm.selectPracticeProblem("c_prac_01")
    vm.submitPracticeCode()
    var waited = 0
    while (vm.uiState.value.isPracticeRunning && waited < 90) {
      Shadows.shadowOf(Looper.getMainLooper()).idle()
      delay(400L)
      waited++
    }
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertFalse(vm.uiState.value.isPracticeRunning)
    assertEquals(3, vm.uiState.value.practiceEvaluations.size)
    assertTrue(
      "Expected all 3 test cases to pass, status=${vm.uiState.value.practiceRunStatus}, evals=${vm.uiState.value.practiceEvaluations}",
      vm.uiState.value.practiceEvaluations.all { it.passed }
    )
  }

  @Test
  fun `verify CExtendedProgressDataStore persistence across lessons programs projects practice and quizzes`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val store = CExtendedProgressDataStore(app)

    store.toggleStructuredLessonCompleted("c_b_01")
    store.toggleStructuredProgramCompleted("c_p_001")
    store.toggleProjectCompleted("c_proj_01")
    store.recordPracticeAttempt(
      CPracticeHistoryEntry("c_prac_01", "Sum of Two Integers", 3, 3, System.currentTimeMillis())
    )
    store.recordQuizResult("c_qb_01", isCorrect = true)
    store.updateQuizBestScore(CLevel.BEGINNER, 12)

    val saved = withTimeout(3000) {
      store.extendedProgressFlow.first {
        it.completedLessonIds.contains("c_b_01") &&
          it.completedProgramIds.contains("c_p_001") &&
          it.completedProjectIds.contains("c_proj_01") &&
          it.solvedPracticeIds.contains("c_prac_01") &&
          it.correctQuizIds.contains("c_qb_01") &&
          it.beginnerQuizBest == 12
      }
    }
    assertTrue(saved.solvedPracticeIds.contains("c_prac_01"))
    assertEquals(12, saved.beginnerQuizBest)
  }

  @Test
  fun `verify CCourseHubScreen 8-tab navigation lessons MCQ hidden-explanation project launch and Kannada toggle`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = CCourseViewModel(app)

    composeTestRule.setContent {
      CCourseHubScreen(
        initialTab = CCourseTab.HOME,
        onNavigateBack = {},
        cCourseViewModel = vm
      )
    }
    composeTestRule.waitForIdle()

    // Home renders hero & 22-topic intro header
    composeTestRule.onNodeWithTag("c_resume_lesson_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("c_tab_lessons").performClick()
    composeTestRule.waitForIdle()

    // Lesson 1 starts hidden MCQ feedback until Check Answer is clicked
    composeTestRule.onNodeWithTag("c_active_lesson_title").performScrollTo().assertIsDisplayed()
    composeTestRule.onAllNodesWithTag("c_lesson_mcq_feedback").assertCountEquals(0)

    composeTestRule.onNodeWithTag("c_lesson_mcq_opt_0").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("c_lesson_mcq_submit").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("c_lesson_mcq_feedback").performScrollTo().assertIsDisplayed()

    // Navigate Next Lesson and verify topic changes
    composeTestRule.onNodeWithTag("c_next_lesson_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals("c_b_02", vm.uiState.value.selectedLessonId)

    // Switch to classic 13 Kannada modules and back
    composeTestRule.onNodeWithTag("c_mode_kannada_modules").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("c_module_chip_1").assertIsDisplayed()
    composeTestRule.onNodeWithTag("c_mode_full_lessons").performClick()
    composeTestRule.waitForIdle()

    // Navigate to Mini Projects and launch Project #1 into live C Compiler
    composeTestRule.onNodeWithTag("c_tab_projects").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("c_project_run_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(CCourseTab.COMPILER, vm.uiState.value.activeTab)
    assertTrue(vm.uiState.value.compilerState.code.contains("struct Student"))

    // Navigate to Interview Q&A tab
    composeTestRule.onNodeWithTag("c_tab_interview").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("c_interview_list").assertIsDisplayed()
    composeTestRule.onNodeWithTag("c_iq_card_c_iq_001").assertIsDisplayed()

    // Navigate to Quizzes tab
    composeTestRule.onNodeWithTag("c_tab_quiz").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("c_quiz_score_text").assertIsDisplayed()
    composeTestRule.onNodeWithTag("c_quiz_mode_classic").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Select Level or Final Test").assertIsDisplayed()
  }
}
