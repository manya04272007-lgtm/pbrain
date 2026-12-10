package com.example

import android.app.Application
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.GlobalCourseSearchRepository
import com.example.data.MLHistoryAndOverviewData
import com.example.data.PbrainRepository
import com.example.model.CompilerLanguage
import com.example.model.GlobalSearchCourseFilter
import com.example.model.MLCourseTab
import com.example.model.MLLevel
import com.example.model.MLModule
import com.example.model.MLProgramCategory
import com.example.model.Screen
import com.example.network.CodeExecutionResult
import com.example.ui.screens.MLCourseHubScreen
import com.example.ui.viewmodel.MLCourseViewModel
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
class MLCourseTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `verify Pbrain navigation routes machine_learning topic to MachineLearningCourse`() {
    val vm = PbrainViewModel()
    val mlTopic = PbrainRepository.specializationTracks.first { it.id == "machine_learning" }
    assertEquals(100, mlTopic.totalLessons)
    assertEquals("Beginner to Advanced", mlTopic.difficulty)

    vm.openTopic(mlTopic)
    assertTrue(vm.uiState.value.currentScreen is Screen.MachineLearningCourse)

    assertTrue(vm.navigateBack())
    assertEquals(Screen.Home, vm.uiState.value.currentScreen)
  }

  @Test
  fun `verify global search indexes ML lessons and practical projects`() {
    val xgboost = GlobalCourseSearchRepository.search("XGBoost", GlobalSearchCourseFilter.MACHINE_LEARNING)
    assertTrue(
      xgboost.results.any {
        it.targetScreen == Screen.MachineLearningCourse(
          initialTab = MLCourseTab.LESSONS,
          initialLessonId = "ml_t_86"
        )
      }
    )

    val project = GlobalCourseSearchRepository.search("House Price Prediction", GlobalSearchCourseFilter.MACHINE_LEARNING)
    assertTrue(
      project.results.any {
        it.targetScreen == Screen.MachineLearningCourse(
          initialTab = MLCourseTab.PROJECTS,
          initialProjectId = "ml_proj_02"
        )
      }
    )
  }

  @Test
  fun `verify complete 100 ML lessons 30 programs 10 projects 12 practice 45 quizzes and 26 interview QAs`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val mlVm = MLCourseViewModel(app)

    val info = MLHistoryAndOverviewData.info
    assertTrue(info.introTopics.size >= 5)
    assertTrue(info.aiMlDlComparison.isNotEmpty())
    assertTrue(info.evolutionTimeline.isNotEmpty())
    assertTrue(info.features.isNotEmpty())
    assertTrue(info.advantages.isNotEmpty())
    assertTrue(info.disadvantages.isNotEmpty())
    assertTrue(info.applications.isNotEmpty())
    assertTrue(info.whyLearnMl.isNotEmpty())
    assertTrue(info.pythonAndEnvSetup.isNotEmpty())

    // 100 Topics sequentially numbered 1..100 across all 11 modules & 3 levels
    assertEquals(100, mlVm.allLessons.size)
    assertEquals((1..100).toList(), mlVm.allLessons.map { it.number })
    assertEquals(100, mlVm.allLessons.map { it.id }.distinct().size)
    assertTrue(MLModule.entries.all { mod -> mlVm.allLessons.any { it.module == mod } })
    assertTrue(MLLevel.entries.all { lvl -> mlVm.allLessons.any { it.level == lvl } })

    assertTrue(
      mlVm.allLessons.all { lesson ->
        lesson.topicName.isNotBlank() &&
          lesson.introduction.isNotBlank() &&
          lesson.definition.isNotBlank() &&
          lesson.detailedExplanation.isNotBlank() &&
          lesson.importantConcepts.isNotEmpty() &&
          lesson.typesAndClassifications.isNotEmpty() &&
          lesson.syntax.isNotBlank() &&
          lesson.workingProgram.isNotBlank() &&
          lesson.sampleInput.isNotBlank() &&
          lesson.expectedOutput.isNotBlank() &&
          lesson.lineByLineExplanation.isNotEmpty() &&
          lesson.realWorldApplications.isNotEmpty() &&
          lesson.advantages.isNotEmpty() &&
          lesson.disadvantages.isNotEmpty() &&
          lesson.importantPoints.isNotEmpty() &&
          lesson.practicePrograms.isNotEmpty() &&
          lesson.interviewQuestions.isNotEmpty() &&
          lesson.mcqs.isNotEmpty() &&
          lesson.mcqs.all { mcq ->
            mcq.options.size == 4 && mcq.correctIndex in 0..3 && mcq.explanation.isNotBlank()
          }
      }
    )

    // 30 Programs across all 8 categories
    assertEquals(30, mlVm.allPrograms.size)
    assertEquals((1..30).toList(), mlVm.allPrograms.map { it.number })
    assertTrue(MLProgramCategory.entries.all { cat -> mlVm.allPrograms.any { it.category == cat } })
    assertTrue(mlVm.allPrograms.all { it.sourceCode.isNotBlank() && it.expectedOutput.isNotBlank() })

    // 10 Practical Projects
    assertEquals(10, mlVm.practicalProjects.size)
    assertEquals((1..10).toList(), mlVm.practicalProjects.map { it.number })
    assertTrue(
      mlVm.practicalProjects.all { proj ->
        proj.title.isNotBlank() &&
          proj.projectIntroduction.isNotBlank() &&
          proj.projectObjective.isNotBlank() &&
          proj.requiredLibraries.isNotEmpty() &&
          proj.datasetDetails.isNotBlank() &&
          proj.sourceCode.isNotBlank() &&
          proj.codeExplanation.isNotEmpty() &&
          proj.sampleOutput.isNotBlank() &&
          proj.projectResult.isNotBlank() &&
          proj.realWorldApplications.isNotEmpty()
      }
    )

    // 12 Practice problems with 3 test cases each
    assertEquals(12, mlVm.practiceProblems.size)
    assertTrue(mlVm.practiceProblems.all { it.testCases.size >= 3 && it.starterCode.isNotBlank() })

    // 45 Quiz Questions (15 per level)
    assertEquals(45, mlVm.allQuizQuestions.size)
    MLLevel.entries.forEach { lvl ->
      assertEquals(15, mlVm.allQuizQuestions.count { it.level == lvl })
    }

    // 26 Interview Q&As
    assertEquals(26, mlVm.allInterviewQuestions.size)
    assertTrue(mlVm.interviewCategories.contains("All"))
  }

  @Test
  fun `verify MLCourseViewModel lesson stepping practice grading quiz scoring and compiler handoff`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = MLCourseViewModel(app) { _, stdin ->
      val nums = stdin.trim().split(Regex("\\s+")).mapNotNull { it.toDoubleOrNull() }.sorted()
      if (nums.isNotEmpty()) {
        val mean = nums.sum() / nums.size
        val med = if (nums.size % 2 == 1) nums[nums.size / 2] else (nums[nums.size / 2 - 1] + nums[nums.size / 2]) / 2.0
        CodeExecutionResult(
          success = true,
          statusDescription = "Accepted",
          output = String.format(java.util.Locale.US, "%.2f %.2f", mean, med),
          compilerVersion = "Python 3.12"
        )
      } else {
        CodeExecutionResult(success = false, statusDescription = "Runtime Error", runtimeError = "Empty input")
      }
    }

    // Module & Next/Previous stepping
    vm.openModuleFromHome(MLModule.MODULE_7)
    assertEquals(MLCourseTab.LESSONS, vm.uiState.value.activeTab)
    assertEquals("ml_t_54", vm.uiState.value.selectedLessonId)
    assertTrue(vm.hasNextLesson("ml_t_54"))
    assertTrue(vm.hasPreviousLesson("ml_t_54"))

    vm.openNextLesson()
    assertEquals("ml_t_55", vm.uiState.value.selectedLessonId)
    vm.openPreviousLesson()
    assertEquals("ml_t_54", vm.uiState.value.selectedLessonId)

    // Practice grading
    vm.submitPracticeCode()
    delay(900L)
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertFalse(vm.uiState.value.isPracticeRunning)
    assertEquals(3, vm.uiState.value.practiceEvaluations.size)
    assertTrue(vm.uiState.value.practiceEvaluations.all { it.passed })

    // Quiz scoring
    val q1 = vm.allQuizQuestions.first()
    vm.selectQuizOption(q1.id, q1.correctIndex)
    vm.submitQuizAnswer(q1)
    assertTrue(vm.uiState.value.quizSubmittedIds.contains(q1.id))

    // Compiler handoff defaults to Python
    val proj1 = vm.practicalProjects.first()
    vm.openCodeInCompiler(proj1.title, proj1.sourceCode, proj1.sampleStdin)
    assertEquals(MLCourseTab.COMPILER, vm.uiState.value.activeTab)
    assertEquals(CompilerLanguage.PYTHON, vm.uiState.value.compilerState.selectedLanguage)
    assertEquals(proj1.sourceCode, vm.uiState.value.compilerState.code)
  }

  @Test
  fun `MLCourseHubScreen navigates deep linked lesson submits MCQ and opens projects`() {
    composeTestRule.setContent {
      MLCourseHubScreen(
        initialTab = MLCourseTab.LESSONS,
        initialLessonId = "ml_t_86",
        onNavigateBack = {}
      )
    }
    composeTestRule.waitForIdle()

    composeTestRule.onAllNodesWithText("XGBoost", substring = true)
      .onFirst()
      .performScrollTo()
      .assertIsDisplayed()

    // Submit topic MCQ
    composeTestRule.onNodeWithTag("ml_lesson_mcq_0_opt_0").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ml_lesson_mcq_0_submit").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ml_lesson_mcq_0_feedback").performScrollTo().assertIsDisplayed()

    // Switch to 10 Projects tab and verify Project #1 renders
    composeTestRule.onNodeWithTag("ml_tab_projects").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ml_active_project_title").assertIsDisplayed()
    composeTestRule.onNodeWithTag("ml_project_run_button").performScrollTo().assertIsDisplayed()
  }
}
