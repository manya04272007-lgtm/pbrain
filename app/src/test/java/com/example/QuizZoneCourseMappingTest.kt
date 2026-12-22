package com.example

import com.example.data.mcqdb.TechnicalMcqSeedData
import com.example.data.quizzone.QuizZoneCategory
import com.example.data.quizzone.QuizZoneDifficulty
import com.example.data.quizzone.QuizZoneRepository
import com.example.ui.viewmodel.LearningProgressViewModel
import com.example.ui.viewmodel.QuizZoneStage
import com.example.ui.viewmodel.QuizZoneViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.random.Random

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class QuizZoneCourseMappingTest {

  private val mainDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(mainDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun fromIdResolvesAllCanonicalIdsNamesTagsCourseIdsAndAliases() {
    QuizZoneCategory.entries.forEach { category ->
      assertEquals(category, QuizZoneCategory.fromId(category.id))
      assertEquals(category, QuizZoneCategory.fromId(category.id.uppercase()))
      assertEquals(category, QuizZoneCategory.fromId(category.name))
      assertEquals(category, QuizZoneCategory.fromId(category.displayName))
      assertEquals(category, QuizZoneCategory.fromId(category.shortTag))
      assertEquals(category, QuizZoneCategory.fromId("  ${category.id}  "))
    }

    val aliasCases = mapOf(
      "c" to QuizZoneCategory.C_PROGRAMMING,
      "lang_c" to QuizZoneCategory.C_PROGRAMMING,
      "sub_c" to QuizZoneCategory.C_PROGRAMMING,
      "c++" to QuizZoneCategory.CPP,
      "cpp" to QuizZoneCategory.CPP,
      "lang_cpp" to QuizZoneCategory.CPP,
      "sub_cpp" to QuizZoneCategory.CPP,
      "lang_java" to QuizZoneCategory.JAVA,
      "sub_java" to QuizZoneCategory.JAVA,
      "py" to QuizZoneCategory.PYTHON,
      "lang_python" to QuizZoneCategory.PYTHON,
      "sub_python" to QuizZoneCategory.PYTHON,
      "js" to QuizZoneCategory.JAVASCRIPT,
      "html5" to QuizZoneCategory.HTML,
      "html/css" to QuizZoneCategory.HTML,
      "html_css" to QuizZoneCategory.HTML,
      "lang_html_css" to QuizZoneCategory.HTML,
      "sub_html_css" to QuizZoneCategory.HTML,
      "css3" to QuizZoneCategory.CSS,
      "sql_dbms" to QuizZoneCategory.DBMS,
      "r" to QuizZoneCategory.R_PROGRAMMING,
      "r_prog" to QuizZoneCategory.R_PROGRAMMING,
      "sub_r" to QuizZoneCategory.R_PROGRAMMING,
      "bash" to QuizZoneCategory.LINUX,
      "shell" to QuizZoneCategory.LINUX,
      "sub_linux" to QuizZoneCategory.LINUX,
      "dsa" to QuizZoneCategory.DATA_STRUCTURES,
      "sub_dsa" to QuizZoneCategory.DATA_STRUCTURES,
      "ai" to QuizZoneCategory.ARTIFICIAL_INTELLIGENCE,
      "sub_ai" to QuizZoneCategory.ARTIFICIAL_INTELLIGENCE,
      "ml" to QuizZoneCategory.MACHINE_LEARNING,
      "ds" to QuizZoneCategory.DATA_SCIENCE,
      "cf" to QuizZoneCategory.COMPUTER_FUNDAMENTALS,
      "cs" to QuizZoneCategory.COMPUTER_FUNDAMENTALS,
      "cyber" to QuizZoneCategory.CYBER_SECURITY,
      "sec" to QuizZoneCategory.CYBER_SECURITY,
      "security" to QuizZoneCategory.CYBER_SECURITY,
      "os" to QuizZoneCategory.OPERATING_SYSTEMS,
      "sub_os" to QuizZoneCategory.OPERATING_SYSTEMS,
      "cn" to QuizZoneCategory.COMPUTER_NETWORKS,
      "networks" to QuizZoneCategory.COMPUTER_NETWORKS
    )
    aliasCases.forEach { (alias, expected) ->
      assertEquals("Alias '$alias' should resolve to $expected", expected, QuizZoneCategory.fromId(alias))
    }

    assertNull(QuizZoneCategory.fromId(null))
    assertNull(QuizZoneCategory.fromId(""))
    assertNull(QuizZoneCategory.fromId("   "))
    assertNull(QuizZoneCategory.fromId("nonexistent_course_xyz"))
  }

  @Test
  fun learningProgressMappingsSupportBothQuizZoneAndTechMcqSubjectIds() {
    assertEquals("lang_c", LearningProgressViewModel.courseIdForMcqSubject(TechnicalMcqSeedData.SUBJECT_C))
    assertEquals("lang_c", LearningProgressViewModel.courseIdForMcqSubject(QuizZoneCategory.C_PROGRAMMING.id))
    assertEquals("lang_cpp", LearningProgressViewModel.courseIdForMcqSubject(TechnicalMcqSeedData.SUBJECT_CPP))
    assertEquals("lang_cpp", LearningProgressViewModel.courseIdForMcqSubject("c++"))
    assertEquals("lang_python", LearningProgressViewModel.courseIdForMcqSubject(TechnicalMcqSeedData.SUBJECT_PYTHON))
    assertEquals("lang_python", LearningProgressViewModel.courseIdForMcqSubject(QuizZoneCategory.PYTHON.id))
    assertEquals("lang_java", LearningProgressViewModel.courseIdForMcqSubject(TechnicalMcqSeedData.SUBJECT_JAVA))
    assertEquals("lang_java", LearningProgressViewModel.courseIdForMcqSubject(QuizZoneCategory.JAVA.id))
    assertEquals("lang_html_css", LearningProgressViewModel.courseIdForMcqSubject(TechnicalMcqSeedData.SUBJECT_HTML_CSS))
    assertEquals("lang_html_css", LearningProgressViewModel.courseIdForMcqSubject(QuizZoneCategory.JAVASCRIPT.id))
    assertEquals("r_programming", LearningProgressViewModel.courseIdForMcqSubject(TechnicalMcqSeedData.SUBJECT_R))
    assertEquals("r_programming", LearningProgressViewModel.courseIdForMcqSubject(QuizZoneCategory.R_PROGRAMMING.id))
    assertEquals("linux", LearningProgressViewModel.courseIdForMcqSubject(TechnicalMcqSeedData.SUBJECT_LINUX))
    assertEquals("linux", LearningProgressViewModel.courseIdForMcqSubject(TechnicalMcqSeedData.SUBJECT_OS))
    assertEquals("ai", LearningProgressViewModel.courseIdForMcqSubject(TechnicalMcqSeedData.SUBJECT_AI))
    assertEquals("machine_learning", LearningProgressViewModel.courseIdForMcqSubject(QuizZoneCategory.MACHINE_LEARNING.id))
    assertEquals("data_science", LearningProgressViewModel.courseIdForMcqSubject(QuizZoneCategory.DBMS.id))
    assertEquals("cyber_security", LearningProgressViewModel.courseIdForMcqSubject(QuizZoneCategory.CYBER_SECURITY.id))

    assertEquals("systems_dsa", LearningProgressViewModel.roadmapPathIdForMcqSubject(QuizZoneCategory.C_PROGRAMMING.id))
    assertEquals("systems_dsa", LearningProgressViewModel.roadmapPathIdForMcqSubject(QuizZoneCategory.DATA_STRUCTURES.id))
    assertEquals("systems_dsa", LearningProgressViewModel.roadmapPathIdForMcqSubject(TechnicalMcqSeedData.SUBJECT_DSA))
    assertEquals("systems_dsa", LearningProgressViewModel.roadmapPathIdForMcqSubject(QuizZoneCategory.COMPUTER_NETWORKS.id))
    assertEquals("full_stack", LearningProgressViewModel.roadmapPathIdForMcqSubject(QuizZoneCategory.HTML.id))
    assertEquals("full_stack", LearningProgressViewModel.roadmapPathIdForMcqSubject(QuizZoneCategory.CSS.id))
    assertEquals("full_stack", LearningProgressViewModel.roadmapPathIdForMcqSubject(QuizZoneCategory.JAVASCRIPT.id))
    assertEquals("full_stack", LearningProgressViewModel.roadmapPathIdForMcqSubject(QuizZoneCategory.JAVA.id))
    assertEquals("ai_engineer", LearningProgressViewModel.roadmapPathIdForMcqSubject(QuizZoneCategory.PYTHON.id))
    assertEquals("ai_engineer", LearningProgressViewModel.roadmapPathIdForMcqSubject(QuizZoneCategory.MACHINE_LEARNING.id))
    assertEquals("data_scientist", LearningProgressViewModel.roadmapPathIdForMcqSubject(QuizZoneCategory.R_PROGRAMMING.id))
    assertEquals("data_scientist", LearningProgressViewModel.roadmapPathIdForMcqSubject(QuizZoneCategory.SQL.id))
  }

  @Test
  fun openInitialCategorySwitchesCleanlyAcrossConfigAndResultWithoutHijackingActiveQuiz() {
    val vm = QuizZoneViewModel(
      repository = QuizZoneRepository(),
      store = null,
      random = Random(11),
      timerTickMillis = 60_000L
    )

    // Switch from HUB -> C_PROGRAMMING via short alias
    vm.openInitialCategoryIfProvided("c")
    assertEquals(QuizZoneStage.CONFIG, vm.uiState.value.stage)
    assertEquals(QuizZoneCategory.C_PROGRAMMING, vm.uiState.value.selectedCategory)

    // Apply stale difficulty/topic filter, then switch straight to PYTHON while still on CONFIG
    vm.selectDifficultyFilter(QuizZoneDifficulty.HARD)
    vm.selectTopicFilter("Pointers & Memory")
    vm.openInitialCategoryIfProvided("python")
    assertEquals(QuizZoneStage.CONFIG, vm.uiState.value.stage)
    assertEquals(QuizZoneCategory.PYTHON, vm.uiState.value.selectedCategory)
    assertEquals(QuizZoneRepository.TOPIC_ALL, vm.uiState.value.selectedTopic)
    assertNull(vm.uiState.value.selectedDifficulty)

    // Start active Python quiz -> attempting to open DBMS must NOT hijack the active session
    vm.startConfiguredQuiz()
    assertEquals(QuizZoneStage.ACTIVE, vm.uiState.value.stage)
    vm.openInitialCategoryIfProvided("dbms")
    assertEquals(QuizZoneStage.ACTIVE, vm.uiState.value.stage)
    assertEquals(QuizZoneCategory.PYTHON, vm.uiState.value.selectedCategory)

    // Submit -> from RESULT stage, switching to DBMS works cleanly
    vm.confirmSubmitQuiz()
    assertEquals(QuizZoneStage.RESULT, vm.uiState.value.stage)
    vm.openInitialCategoryIfProvided("dbms")
    assertEquals(QuizZoneStage.CONFIG, vm.uiState.value.stage)
    assertEquals(QuizZoneCategory.DBMS, vm.uiState.value.selectedCategory)

    // Return to hub clears lastAppliedInitialCategoryId so reopening DBMS works
    vm.returnToHub()
    assertEquals(QuizZoneStage.HUB, vm.uiState.value.stage)
    vm.openInitialCategoryIfProvided("linux")
    assertEquals(QuizZoneStage.CONFIG, vm.uiState.value.stage)
    assertEquals(QuizZoneCategory.LINUX, vm.uiState.value.selectedCategory)
  }

  @Test
  fun all19SubjectsIsolateQuestionsScoreCorrectlyReviewAndRetake() {
    val repo = QuizZoneRepository()
    val vm = QuizZoneViewModel(
      repository = repo,
      store = null,
      random = Random(2026),
      timerTickMillis = 60_000L
    )

    QuizZoneCategory.entries.forEach { category ->
      vm.openCategoryConfig(category)
      assertEquals(QuizZoneStage.CONFIG, vm.uiState.value.stage)
      assertEquals(category, vm.uiState.value.selectedCategory)
      assertEquals(QuizZoneRepository.TOPIC_ALL, vm.uiState.value.selectedTopic)
      assertNull(vm.uiState.value.selectedDifficulty)
      assertTrue(
        "Category ${category.id} must have matching questions",
        vm.uiState.value.availableMatchingCount >= 30
      )

      vm.selectRequestedCount(5)
      vm.startConfiguredQuiz()
      val activeState = vm.uiState.value
      assertEquals(QuizZoneStage.ACTIVE, activeState.stage)
      assertEquals(5, activeState.activeQuestions.size)
      assertTrue(
        "All questions in ${category.id} must belong to ${category.id}",
        activeState.activeQuestions.all { it.category == category }
      )

      // Q0: correct, Q1: wrong, Q2: correct, Q3-Q4: skipped
      val q0 = activeState.activeQuestions[0]
      val q1 = activeState.activeQuestions[1]
      val q2 = activeState.activeQuestions[2]
      vm.selectOption(q0.correctIndex)
      vm.nextQuestion()
      vm.selectOption((q1.correctIndex + 1) % 4)
      vm.nextQuestion()
      vm.selectOption(q2.correctIndex)

      vm.confirmSubmitQuiz()
      val result = vm.uiState.value.latestResult!!
      assertEquals(QuizZoneStage.RESULT, vm.uiState.value.stage)
      assertEquals(category.id, result.categoryId)
      assertEquals(category.displayName, result.categoryName)
      assertEquals(5, result.totalQuestions)
      assertEquals(2, result.correctAnswers)
      assertEquals(1, result.incorrectAnswers)
      assertEquals(2, result.unansweredCount)
      assertEquals(2, result.score)
      assertEquals(40, result.percentage)
      assertEquals(5, result.reviews.size)
      assertTrue(result.reviews[0].isCorrect)
      assertTrue(!result.reviews[1].isCorrect && !result.reviews[1].isSkipped)
      assertTrue(result.reviews[2].isCorrect)
      assertTrue(result.reviews[3].isSkipped)
      assertTrue(result.reviews[4].isSkipped)

      // Retake starts fresh quiz in the same category
      vm.retakeLastQuiz()
      val retakeState = vm.uiState.value
      assertEquals(QuizZoneStage.ACTIVE, retakeState.stage)
      assertEquals(category, retakeState.selectedCategory)
      assertEquals(5, retakeState.activeQuestions.size)
      assertEquals(0, retakeState.answeredCount)
      assertTrue(retakeState.activeQuestions.all { it.category == category })

      vm.returnToHub()
    }
  }
}
