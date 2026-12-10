package com.example

import android.app.Application
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.DataScienceOverviewData
import com.example.data.DataSciencePracticeAndProjectsData
import com.example.data.DataScienceQuizData
import com.example.data.PbrainRepository
import com.example.model.CompilerLanguage
import com.example.model.DataScienceCourseTab
import com.example.model.DsCodeLanguage
import com.example.model.DsInterviewCategory
import com.example.model.DsLevel
import com.example.model.DsModule
import com.example.model.DsProgramCategory
import com.example.model.Screen
import com.example.network.CodeExecutionResult
import com.example.ui.screens.DataScienceCourseHubScreen
import com.example.ui.viewmodel.DataScienceCourseViewModel
import com.example.ui.viewmodel.PbrainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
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
class DataScienceCourseModuleTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `verify Pbrain navigation routes data_science topic to DataScienceCourse`() {
    val vm = PbrainViewModel()
    val dsTopic = PbrainRepository.specializationTracks.first { it.id == "data_science" }
    assertEquals(50, dsTopic.totalLessons)
    assertEquals("Beginner to Advanced", dsTopic.difficulty)

    vm.openTopic(dsTopic)
    assertTrue(vm.uiState.value.currentScreen is Screen.DataScienceCourse)

    assertTrue(vm.navigateBack())
    assertEquals(Screen.Home, vm.uiState.value.currentScreen)
  }

  @Test
  fun `verify complete 50 Data Science topics overview programs projects practice quizzes and interviews`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val dsVm = DataScienceCourseViewModel(app)

    // Overview data
    val info = DataScienceOverviewData.info
    assertTrue(info.introHighlights.isNotEmpty())
    assertTrue(info.historyTimeline.isNotEmpty())
    assertEquals(6, info.lifecycleStages.size)
    assertTrue(info.roleResponsibilities.isNotEmpty())
    assertEquals(3, info.stackComparison.size)
    assertTrue(info.samplePipelinePython.isNotBlank())
    assertTrue(info.samplePipelineOutput.isNotBlank())

    // 50 Topics sequentially numbered 1..50 across all 4 modules
    assertEquals(50, dsVm.allLessons.size)
    assertEquals((1..50).toList(), dsVm.allLessons.map { it.number })
    assertEquals(50, dsVm.allLessons.map { it.id }.distinct().size)
    assertTrue(DsModule.entries.all { mod -> dsVm.allLessons.any { it.module == mod } })
    assertTrue(DsLevel.entries.all { lvl -> dsVm.allLessons.any { it.level == lvl } })
    assertTrue(
      dsVm.allLessons.all { lesson ->
        lesson.topicName.isNotBlank() &&
          lesson.introduction.isNotBlank() &&
          lesson.definition.isNotBlank() &&
          lesson.detailedExplanation.isNotBlank() &&
          lesson.syntax.isNotBlank() &&
          lesson.primaryCode.isNotBlank() &&
          lesson.expectedInput.isNotBlank() &&
          lesson.expectedOutput.isNotBlank() &&
          lesson.stepByStepExplanation.isNotEmpty() &&
          lesson.realWorldApplications.isNotEmpty() &&
          lesson.importantPoints.isNotEmpty() &&
          lesson.practiceQuestions.isNotEmpty() &&
          lesson.mcq.options.size == 4 &&
          lesson.mcq.correctIndex in 0..3 &&
          lesson.mcq.explanation.isNotBlank()
      }
    )

    // 12 Practical Programs covering all 3 languages & all 6 categories
    assertEquals(12, dsVm.allPrograms.size)
    assertEquals((1..12).toList(), dsVm.allPrograms.map { it.number })
    assertTrue(DsCodeLanguage.entries.all { lang -> dsVm.allPrograms.any { it.language == lang } })
    assertTrue(DsProgramCategory.entries.all { cat -> dsVm.allPrograms.any { it.category == cat } })
    assertTrue(
      dsVm.allPrograms.all { p ->
        p.title.isNotBlank() &&
          p.aim.isNotBlank() &&
          p.code.isNotBlank() &&
          p.expectedOutput.isNotBlank() &&
          p.stepByStepExplanation.isNotEmpty() &&
          p.realWorldUse.isNotBlank()
      }
    )

    // 4 Mini Projects
    assertEquals(4, dsVm.miniProjects.size)
    assertTrue(
      dsVm.miniProjects.all { pr ->
        pr.title.isNotBlank() &&
          pr.problemStatement.isNotBlank() &&
          pr.pipelineSteps.isNotEmpty() &&
          pr.code.isNotBlank() &&
          pr.expectedOutput.isNotBlank()
      }
    )

    // 6 Practice Exercises + grading engine
    assertEquals(6, dsVm.practiceExercises.size)
    dsVm.practiceExercises.forEach { ex ->
      val passEval = DataSciencePracticeAndProjectsData.evaluatePracticeAttempt(ex, ex.solutionCode)
      assertTrue("Expected solution to pass ${ex.id}: ${passEval.missingChecks}", passEval.passed)
      val emptyEval = DataSciencePracticeAndProjectsData.evaluatePracticeAttempt(ex, "")
      assertFalse(emptyEval.passed)
    }

    // 150 Quizzes (50 Beginner, 50 Intermediate, 50 Advanced)
    assertEquals(150, dsVm.allQuizQuestions.size)
    assertEquals(50, DataScienceQuizData.beginnerQuestions.size)
    assertEquals(50, DataScienceQuizData.intermediateQuestions.size)
    assertEquals(50, DataScienceQuizData.advancedQuestions.size)
    assertEquals(150, dsVm.allQuizQuestions.map { it.id }.distinct().size)
    assertTrue(
      dsVm.allQuizQuestions.all { q ->
        q.question.isNotBlank() &&
          q.options.size == 4 &&
          q.correctIndex in 0..3 &&
          q.explanation.isNotBlank()
      }
    )

    // 24 Interview Questions covering all 6 categories
    assertEquals(24, dsVm.allInterviewQuestions.size)
    assertEquals(24, dsVm.allInterviewQuestions.map { it.id }.distinct().size)
    assertTrue(DsInterviewCategory.entries.all { cat -> dsVm.allInterviewQuestions.any { it.category == cat } })
    assertTrue(dsVm.allInterviewQuestions.all { it.question.isNotBlank() && it.answer.isNotBlank() })
  }

  private suspend fun awaitMainLoopCondition(timeoutMs: Long = 3000L, predicate: () -> Boolean) {
    val deadline = System.currentTimeMillis() + timeoutMs
    while (!predicate() && System.currentTimeMillis() < deadline) {
      Shadows.shadowOf(Looper.getMainLooper()).idle()
      delay(40)
    }
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertTrue("Timed out waiting for expected state update", predicate())
  }

  @Test
  fun `verify ViewModel filtering persistence quiz retry wrong Python R and Live Runner`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val capturedCalls = mutableListOf<Pair<CompilerLanguage, String>>()
    val vm = DataScienceCourseViewModel(app) { language, code, _ ->
      capturedCalls.add(language to code)
      CodeExecutionResult(
        success = true,
        language = language,
        compilerVersion = language.defaultCompilerVersion,
        statusId = 3,
        statusDescription = "Accepted",
        output = "Mock Output for ${language.displayName}",
        executionTimeSeconds = "0.02"
      )
    }

    // Search & Module/Level filtering
    vm.onLessonSearchQueryChange("ARIMA")
    val arimaMatches = vm.filteredLessons()
    assertTrue(arimaMatches.any { it.id == "ds_t_48" })
    vm.onLessonSearchQueryChange("")

    vm.selectModule(DsModule.MATH_STATS)
    assertTrue(vm.filteredLessons().all { it.module == DsModule.MATH_STATS })
    vm.selectModule(null)

    // Bookmark & complete persistence
    vm.openLesson("ds_t_25")
    assertEquals("ds_t_25", vm.uiState.value.selectedLessonId)
    vm.toggleLessonBookmarked("ds_t_25")
    vm.toggleLessonCompleted("ds_t_25")
    awaitMainLoopCondition {
      vm.uiState.value.progress.bookmarkedLessonIds.contains("ds_t_25") &&
        vm.uiState.value.progress.completedLessonIds.contains("ds_t_25")
    }

    // Quiz wrong-answer retry flow
    vm.startQuizSession(DsLevel.INTERMEDIATE)
    assertEquals(50, vm.activeQuizQuestions().size)
    val q0 = vm.activeQuizQuestions().first()
    val wrongIdx = (q0.correctIndex + 1) % 4
    vm.selectQuizOption(wrongIdx)
    vm.submitQuizAnswer()
    assertTrue(vm.uiState.value.quizSession.sessionWrongIds.contains(q0.id))

    vm.startRetryWrongQuizSession()
    assertTrue(vm.uiState.value.quizSession.retryWrongOnly)
    assertEquals(listOf(q0.id), vm.activeQuizQuestions().map { it.id })

    // Verify Live Runner for Python and R (SQL completely removed)
    assertFalse(DsCodeLanguage.entries.any { it.name.contains("SQL", ignoreCase = true) })
    vm.openInLiveRunner("NumPy Mean Test", DsCodeLanguage.PYTHON, "print(10 + 20)")
    assertEquals(DataScienceCourseTab.SANDBOX, vm.uiState.value.activeTab)
    vm.runSandboxCode()
    awaitMainLoopCondition { !vm.uiState.value.sandboxState.isRunning && vm.uiState.value.sandboxState.output.isNotBlank() }
    assertEquals(CompilerLanguage.PYTHON, capturedCalls.last().first)
    assertTrue(vm.uiState.value.sandboxState.output.contains("Mock Output for Python"))

    vm.openInLiveRunner("R Vector Test", DsCodeLanguage.R, "cat(mean(c(10, 20, 30)))")
    vm.runSandboxCode()
    awaitMainLoopCondition { !vm.uiState.value.sandboxState.isRunning && vm.uiState.value.sandboxState.output.contains("R") }
    assertEquals(CompilerLanguage.R, capturedCalls.last().first)

    // Save script locally
    vm.saveCurrentScript("Cohort Revenue R")
    awaitMainLoopCondition {
      vm.uiState.value.progress.savedScripts.any { it.title == "Cohort Revenue R" }
    }
  }

  @Test
  fun `verify DataScienceCourseHubScreen UI renders all tabs lessons MCQ quiz and live runner`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = DataScienceCourseViewModel(app) { language, _, _ ->
      CodeExecutionResult(
        success = true,
        language = language,
        compilerVersion = language.defaultCompilerVersion,
        statusId = 3,
        statusDescription = "Accepted",
        output = "city | total_rev\nDelhi | 2000",
        executionTimeSeconds = "0.03"
      )
    }

    composeTestRule.setContent {
      DataScienceCourseHubScreen(
        initialTab = DataScienceCourseTab.HOME,
        onNavigateBack = {},
        dsViewModel = vm
      )
    }
    composeTestRule.waitForIdle()

    // Home Tab
    composeTestRule.onNodeWithTag("ds_progress_strip").assertIsDisplayed()
    composeTestRule.onNodeWithTag("ds_resume_button").assertIsDisplayed()

    // Lessons Tab & inline MCQ hidden feedback until submit
    composeTestRule.onNodeWithTag("ds_tab_lessons").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ds_active_lesson_title").performScrollTo().assertIsDisplayed()
    assertEquals(0, composeTestRule.onAllNodesWithTag("ds_lesson_mcq_feedback").fetchSemanticsNodes().size)

    composeTestRule.onNodeWithTag("ds_lesson_mcq_opt_0").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("ds_lesson_mcq_submit").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ds_lesson_mcq_feedback").performScrollTo().assertIsDisplayed()

    // Code Examples Tab
    composeTestRule.onNodeWithTag("ds_tab_programs").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ds_programs_list").assertIsDisplayed()

    // Projects Tab
    composeTestRule.onNodeWithTag("ds_tab_projects").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ds_projects_list").assertIsDisplayed()

    // Practice Tab
    composeTestRule.onNodeWithTag("ds_tab_practice").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ds_practice_check_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ds_practice_eval_card").performScrollTo().assertIsDisplayed()

    // Quiz Tab (hidden feedback until submit)
    composeTestRule.onNodeWithTag("ds_tab_quiz").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(0, composeTestRule.onAllNodesWithTag("ds_quiz_feedback_card").fetchSemanticsNodes().size)
    composeTestRule.onNodeWithTag("ds_quiz_opt_0").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("ds_quiz_submit_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ds_quiz_feedback_card").performScrollTo().assertIsDisplayed()

    // Interview Tab
    composeTestRule.onNodeWithTag("ds_tab_interview").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ds_interview_list").assertIsDisplayed()

    // Live Runner Tab (switch to R & run)
    composeTestRule.onNodeWithTag("ds_tab_sandbox").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ds_sandbox_lang_r").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ds_sandbox_editor").performScrollTo().performTextReplacement("cat('Delhi | total_rev 2000')")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ds_sandbox_run_button").performScrollTo().performClick()
    runBlocking {
      awaitMainLoopCondition {
        !vm.uiState.value.sandboxState.isRunning &&
          vm.uiState.value.sandboxState.output.contains("Delhi")
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ds_sandbox_output_card").performScrollTo().assertIsDisplayed()
  }
}
