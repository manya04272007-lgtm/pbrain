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
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AiOverviewData
import com.example.data.GlobalCourseSearchRepository
import com.example.data.PbrainRepository
import com.example.data.aidb.AiCourseRepository
import com.example.data.aidb.PbrainAiDatabase
import kotlinx.coroutines.flow.first
import com.example.model.AiCourseTab
import com.example.model.AiLevel
import com.example.model.AiModule
import com.example.model.AiProgramCategory
import com.example.model.CompilerLanguage
import com.example.model.GlobalSearchCourseFilter
import com.example.model.Screen
import com.example.network.CodeExecutionResult
import com.example.ui.screens.AiCourseHubScreen
import com.example.ui.viewmodel.AiCourseViewModel
import com.example.ui.viewmodel.PbrainViewModel
import kotlin.math.abs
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
class AiCourseTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `verify Pbrain navigation routes ai topic to AiCourse`() {
    val vm = PbrainViewModel()
    val aiTopic = PbrainRepository.specializationTracks.first { it.id == "ai" }
    assertEquals(222, aiTopic.totalLessons)
    assertEquals("Beginner to Advanced", aiTopic.difficulty)

    vm.openTopic(aiTopic)
    assertTrue(vm.uiState.value.currentScreen is Screen.AiCourse)

    assertTrue(vm.navigateBack())
    assertEquals(Screen.Home, vm.uiState.value.currentScreen)
  }

  @Test
  fun `verify global search indexes AI lessons and practical projects`() {
    val rag = GlobalCourseSearchRepository.search("Retrieval-Augmented Generation", GlobalSearchCourseFilter.AI)
    assertTrue(
      rag.results.any {
        it.targetScreen == Screen.AiCourse(
          initialTab = AiCourseTab.LESSONS,
          initialLessonId = "ai_t_141"
        )
      }
    )

    val transformer = GlobalCourseSearchRepository.search("Transformer Neural Architecture", GlobalSearchCourseFilter.AI)
    assertTrue(
      transformer.results.any {
        it.targetScreen == Screen.AiCourse(
          initialTab = AiCourseTab.LESSONS,
          initialLessonId = "ai_t_111"
        )
      }
    )

    val project = GlobalCourseSearchRepository.search("Intelligent Rule & Retrieval Chatbot", GlobalSearchCourseFilter.AI)
    assertTrue(
      project.results.any {
        it.targetScreen == Screen.AiCourse(
          initialTab = AiCourseTab.PROJECTS,
          initialProjectId = "ai_proj_01"
        )
      }
    )
  }

  @Test
  fun `verify complete 222 AI lessons 30 programs 15 projects 12 practice 45 quizzes and 30 interview QAs`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val aiVm = AiCourseViewModel(app)

    val info = AiOverviewData.info
    assertTrue(info.introTopics.size >= 4)
    assertTrue(info.paradigmComparison.isNotEmpty())
    assertTrue(info.evolutionTimeline.isNotEmpty())
    assertTrue(info.pillarsOfAi.isNotEmpty())
    assertTrue(info.advantages.isNotEmpty())
    assertTrue(info.disadvantages.isNotEmpty())
    assertTrue(info.applications.isNotEmpty())
    assertTrue(info.pythonAndToolsSetup.isNotEmpty())

    // 222 Topics sequentially numbered 1..222 across all 15 modules & 3 levels
    assertEquals(222, aiVm.allLessons.size)
    assertEquals((1..222).toList(), aiVm.allLessons.map { it.number })
    assertEquals(222, aiVm.allLessons.map { it.id }.distinct().size)
    assertTrue(AiModule.entries.all { mod -> aiVm.allLessons.any { it.module == mod } })
    assertTrue(AiLevel.entries.all { lvl -> aiVm.allLessons.any { it.level == lvl } })

    assertTrue(
      aiVm.allLessons.all { lesson ->
        lesson.topicName.isNotBlank() &&
          lesson.introduction.isNotBlank() &&
          lesson.definition.isNotBlank() &&
          lesson.detailedExplanation.isNotBlank() &&
          lesson.completeConceptInfo.isNotBlank() &&
          lesson.importantTerminology.isNotEmpty() &&
          lesson.typesAndClassifications.isNotEmpty() &&
          lesson.workingPrinciples.isNotBlank() &&
          lesson.architectureComponents.isNotBlank() &&
          lesson.syntax.isNotBlank() &&
          lesson.exampleSummary.isNotBlank() &&
          lesson.workingProgram.isNotBlank() &&
          lesson.requiredLibraries.isNotEmpty() &&
          lesson.executionInstructions.isNotBlank() &&
          lesson.sampleInput.isNotBlank() &&
          lesson.expectedOutput.isNotBlank() &&
          lesson.lineByLineExplanation.isNotEmpty() &&
          lesson.realWorldApplications.isNotEmpty() &&
          lesson.advantages.isNotEmpty() &&
          lesson.disadvantages.isNotEmpty() &&
          lesson.practicalUseCases.isNotEmpty() &&
          lesson.importantNotes.isNotEmpty() &&
          lesson.interviewQuestions.isNotEmpty() &&
          lesson.practiceQuestions.isNotEmpty() &&
          lesson.mcqs.isNotEmpty() &&
          lesson.mcqs.all { mcq ->
            mcq.options.size == 4 && mcq.correctIndex in 0..3 && mcq.explanation.isNotBlank()
          }
      }
    )

    // 30 Programs across all 8 categories
    assertEquals(30, aiVm.allPrograms.size)
    assertEquals((1..30).toList(), aiVm.allPrograms.map { it.number })
    assertTrue(AiProgramCategory.entries.all { cat -> aiVm.allPrograms.any { it.category == cat } })
    assertTrue(aiVm.allPrograms.all { it.sourceCode.isNotBlank() && it.expectedOutput.isNotBlank() })

    // 15 Practical Projects across all 14 content sections
    assertEquals(15, aiVm.practicalProjects.size)
    assertEquals((1..15).toList(), aiVm.practicalProjects.map { it.number })
    assertTrue(
      aiVm.practicalProjects.all { proj ->
        proj.title.isNotBlank() &&
          proj.overview.isNotBlank() &&
          proj.objective.isNotBlank() &&
          proj.requiredTechnologies.isNotEmpty() &&
          proj.requiredLibraries.isNotEmpty() &&
          proj.datasetInfo.isNotBlank() &&
          proj.architecture.isNotBlank() &&
          proj.sourceCode.isNotBlank() &&
          proj.stepByStepExplanation.isNotEmpty() &&
          proj.sampleInput.isNotBlank() &&
          proj.expectedOutput.isNotBlank() &&
          proj.expectedResult.isNotBlank() &&
          proj.testingInstructions.isNotEmpty() &&
          proj.realWorldApplications.isNotEmpty() &&
          proj.possibleImprovements.isNotEmpty()
      }
    )

    // 12 Practice problems with 3 test cases each
    assertEquals(12, aiVm.practiceProblems.size)
    assertTrue(aiVm.practiceProblems.all { it.testCases.size >= 3 && it.starterCode.isNotBlank() })

    // 45 Quiz Questions (15 per level)
    assertEquals(45, aiVm.allQuizQuestions.size)
    AiLevel.entries.forEach { lvl ->
      assertEquals(15, aiVm.allQuizQuestions.count { it.level == lvl })
    }

    // 30 Interview Q&As + Career prep data
    assertEquals(30, aiVm.allInterviewQuestions.size)
    assertTrue(aiVm.interviewCategories.contains("All"))
    assertEquals(6, aiVm.careerRoles.size)
    assertTrue(aiVm.developerSkills.isNotEmpty())
    assertTrue(aiVm.learningRoadmapStages.isNotEmpty())
  }

  @Test
  fun `verify AiCourseViewModel navigation bookmarks persistence grading quizzes and compiler handoff`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = AiCourseViewModel(app) { _, stdin ->
      val nums = stdin.trim().split(Regex("\\s+")).mapNotNull { it.toIntOrNull() }
      if (nums.size == 4) {
        val dist = abs(nums[0] - nums[2]) + abs(nums[1] - nums[3])
        CodeExecutionResult(
          success = true,
          statusDescription = "Accepted",
          output = dist.toString(),
          compilerVersion = "Python 3.12"
        )
      } else {
        CodeExecutionResult(success = false, statusDescription = "Runtime Error", runtimeError = "Expected 4 ints")
      }
    }

    // Module & Next/Previous stepping
    vm.openModuleFromHome(AiModule.MODULE_9)
    assertEquals(AiCourseTab.LESSONS, vm.uiState.value.activeTab)
    assertEquals("ai_t_128", vm.uiState.value.selectedLessonId)
    assertTrue(vm.hasNextLesson("ai_t_128"))
    assertTrue(vm.hasPreviousLesson("ai_t_128"))

    vm.openNextLesson()
    assertEquals("ai_t_129", vm.uiState.value.selectedLessonId)
    vm.openPreviousLesson()
    assertEquals("ai_t_128", vm.uiState.value.selectedLessonId)

    // Bookmark & Completion persistence
    vm.toggleLessonBookmarked("ai_t_141")
    vm.toggleLessonCompleted("ai_t_141")
    delay(250L)
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertTrue(vm.uiState.value.progress.bookmarkedLessonIds.contains("ai_t_141"))
    assertTrue(vm.uiState.value.progress.completedLessonIds.contains("ai_t_141"))

    vm.openBookmarkedLessons()
    assertTrue(vm.uiState.value.bookmarkedOnlyFilter)
    assertEquals("ai_t_141", vm.uiState.value.selectedLessonId)

    // Practice grading with 3 test cases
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
    assertEquals(AiCourseTab.COMPILER, vm.uiState.value.activeTab)
    assertEquals(CompilerLanguage.PYTHON, vm.uiState.value.compilerState.selectedLanguage)
    assertEquals(proj1.sourceCode, vm.uiState.value.compilerState.code)

    // Second ViewModel instance reads persisted bookmark, completion & lastOpenedLessonId from DataStore
    val vmReloaded = AiCourseViewModel(app)
    delay(250L)
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertTrue(vmReloaded.uiState.value.progress.completedLessonIds.contains("ai_t_141"))
    assertTrue(vmReloaded.uiState.value.progress.bookmarkedLessonIds.contains("ai_t_141"))
  }

  @Test
  fun `AiCourseHubScreen navigates deep linked lesson bookmarks submits MCQ and opens projects`() {
    composeTestRule.setContent {
      AiCourseHubScreen(
        initialTab = AiCourseTab.LESSONS,
        initialLessonId = "ai_t_141",
        onNavigateBack = {}
      )
    }
    composeTestRule.waitForIdle()

    composeTestRule.onAllNodesWithText("Retrieval-Augmented Generation", substring = true)
      .onFirst()
      .performScrollTo()
      .assertIsDisplayed()

    // Toggle bookmark & completion
    composeTestRule.onNodeWithTag("ai_lesson_bookmark_btn").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("ai_lesson_complete_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    // Submit topic MCQ
    composeTestRule.onNodeWithTag("ai_lesson_mcq_0_opt_0").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ai_lesson_mcq_0_submit").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ai_lesson_mcq_0_feedback").performScrollTo().assertIsDisplayed()

    // Filter topics via search bar
    composeTestRule.onNodeWithTag("ai_lessons_search").performScrollTo().performTextInput("Transformer")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ai_topic_ai_t_111").performScrollTo().assertIsDisplayed()

    // Switch to 15 Projects tab and verify Project #1 renders
    composeTestRule.onNodeWithTag("ai_tab_projects").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ai_active_project_title").assertIsDisplayed()
    composeTestRule.onNodeWithTag("ai_project_run_button").performScrollTo().assertIsDisplayed()
  }

  @Test
  fun `verify PbrainAiDatabase Room entities seed all 15 modules 222 topics 30 programs and 15 projects with relations`() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<Application>()
    val db = Room.inMemoryDatabaseBuilder(context, PbrainAiDatabase::class.java)
      .allowMainThreadQueries()
      .build()
    try {
      val repo = AiCourseRepository(db.aiCourseDao())
      repo.ensureSeeded()

      val modulesWithTopics = repo.modulesWithTopics.first()
      assertEquals(15, modulesWithTopics.size)
      assertEquals((1..15).toList(), modulesWithTopics.map { it.module.moduleNumber })

      val allTopics = repo.allTopics.first()
      assertEquals(222, allTopics.size)
      assertEquals((1..222).toList(), allTopics.map { it.topicNumber })
      assertEquals(222, modulesWithTopics.sumOf { it.topics.size })

      // Verify round-trip domain conversion preserves rich nested lists via Moshi TypeConverters
      val ragEntity = db.aiCourseDao().getTopicById("ai_t_141")!!
      val ragDomain = ragEntity.toDomainModel()
      assertEquals("Retrieval-Augmented Generation (RAG)", ragDomain.topicName)
      assertTrue(ragDomain.importantTerminology.isNotEmpty())
      assertTrue(ragDomain.mcqs.isNotEmpty())

      // Verify state updates (completion, bookmark, last opened) and search
      repo.toggleTopicCompleted("ai_t_141")
      repo.toggleTopicBookmarked("ai_t_141")
      repo.markTopicOpened("ai_t_141")
      assertTrue(db.aiCourseDao().getTopicById("ai_t_141")!!.isCompleted)
      assertTrue(db.aiCourseDao().getTopicById("ai_t_141")!!.isBookmarked)
      assertEquals("ai_t_141", repo.lastOpenedTopic.first()?.id)
      assertEquals(1, repo.bookmarkedTopics.first().size)

      val searchMatches = repo.searchTopics("Retrieval-Augmented").first()
      assertTrue(searchMatches.any { it.id == "ai_t_141" })

      // Re-seeding is idempotent and preserves completion/bookmark progress
      repo.ensureSeeded()
      assertTrue(db.aiCourseDao().getTopicById("ai_t_141")!!.isCompleted)

      // Programs & Projects tables
      assertEquals(30, repo.allPrograms.first().size)
      assertEquals(15, repo.allProjects.first().size)
      repo.toggleProgramCompleted("ai_prog_01")
      repo.toggleProjectCompleted("ai_proj_01")
      assertTrue(db.aiCourseDao().getProgramById("ai_prog_01")!!.isCompleted)
      assertTrue(db.aiCourseDao().getProjectById("ai_proj_01")!!.isCompleted)
    } finally {
      db.close()
    }
  }
}
