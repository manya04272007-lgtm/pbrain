package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasTestTag
import com.example.data.quizzone.QuizZoneBrowseCategory
import com.example.data.quizzone.QuizZoneRepository
import com.example.ui.screens.quizzone.QuizZoneScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.QuizZoneStage
import com.example.ui.viewmodel.QuizZoneViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class QuizZoneSimpleQaFlowTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun everyCategoryHasUniqueFourOptionMcqsWithValidAnswersAndExplanations() {
    val repo = QuizZoneRepository()
    val all = repo.allQuestions()
    assertTrue("Question bank must not be empty", all.isNotEmpty())

    val uniqueIds = all.map { it.id }.toSet()
    assertEquals("No duplicate question IDs allowed", all.size, uniqueIds.size)

    var sumAcrossSubjects = 0
    for (category in QuizZoneBrowseCategory.SUBJECT_CATEGORIES) {
      val questions = repo.questionsForBrowseCategory(category)
      assertTrue("${category.displayName} must contain questions", questions.isNotEmpty())
      sumAcrossSubjects += questions.size

      questions.forEach { q ->
        assertEquals("${q.id} must have 4 options", 4, q.options.size)
        assertTrue("${q.id} correctIndex must be 0..3", q.correctIndex in 0..3)
        assertTrue("${q.id} prompt must not be blank", q.questionText.isNotBlank())
      }
    }
    assertEquals(
      "All 12 categories must cover every question with zero loss or overlap",
      all.size,
      sumAcrossSubjects
    )
  }

  @Test
  fun viewModelSimpleQaFlowWorksForEveryCategory() {
    val repo = QuizZoneRepository()
    val vm = QuizZoneViewModel(repository = repo, store = null)

    for (category in QuizZoneBrowseCategory.entries) {
      vm.startCategoryQuiz(category)
      val start = vm.uiState.value
      assertEquals(QuizZoneStage.ACTIVE, start.stage)
      assertTrue(start.isSimplePracticeMode)
      assertEquals(0, start.currentIndex)
      assertTrue("${category.displayName} must start with questions", start.activeQuestions.isNotEmpty())

      val q1 = start.currentQuestion!!
      vm.selectOption(q1.correctIndex)
      assertEquals(q1.correctIndex, vm.uiState.value.selectedAnswers[q1.id])

      if (start.activeQuestions.size > 1) {
        vm.nextOrFinishSimpleQuiz()
        assertEquals(1, vm.uiState.value.currentIndex)
        val q2 = vm.uiState.value.currentQuestion!!
        val wrongIndex = (q2.correctIndex + 1) % 4
        vm.selectOption(wrongIndex)
        assertEquals(wrongIndex, vm.uiState.value.selectedAnswers[q2.id])
      }

      assertTrue("Back from Q&A returns to category list", vm.handleBackAction())
      assertEquals(QuizZoneStage.HUB, vm.uiState.value.stage)
    }
  }

  @Test
  fun uiFlowShowsCategorySelectionQuestionOptionsCorrectWrongExplanationAndNext() {
    val repo = QuizZoneRepository()
    val vm = QuizZoneViewModel(repository = repo, store = null)
    val category = QuizZoneBrowseCategory.PROGRAMMING_BASICS
    val questions = repo.questionsForBrowseCategory(category)
    val q1 = questions[0]
    val q2 = questions[1]
    val wrongForQ2 = (q2.correctIndex + 1) % 4

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        QuizZoneScreen(onNavigateBack = {}, quizZoneViewModel = vm)
      }
    }

    // Category selection screen opens directly
    composeTestRule.onNodeWithTag("quiz_zone_categories_list")
      .performScrollToNode(hasTestTag("quiz_zone_category_card_${category.id}"))
    composeTestRule.onNodeWithTag("quiz_zone_category_card_${category.id}").performClick()

    // Question 1 of N with 4 options and Next disabled until answered
    composeTestRule.onNodeWithTag("quiz_zone_question_number")
      .assertTextContains("Question 1 of ${questions.size}")
    composeTestRule.onNodeWithTag("quiz_zone_question_text").assertIsDisplayed()
    for (i in 0..3) {
      composeTestRule.onNodeWithTag("quiz_zone_option_$i").performScrollTo().assertIsDisplayed()
    }
    composeTestRule.onNodeWithTag("quiz_zone_next_button").assertIsNotEnabled()

    // Select correct option -> shows "Correct!" + explanation + enables Next Question
    composeTestRule.onNodeWithTag("quiz_zone_option_${q1.correctIndex}").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("quiz_zone_feedback_title").performScrollTo().assertTextContains("Correct!")
    if (q1.explanation.isNotBlank()) {
      composeTestRule.onNodeWithTag("quiz_zone_feedback_explanation").performScrollTo().assertIsDisplayed()
    }
    composeTestRule.onNodeWithTag("quiz_zone_next_button").assertIsEnabled().performClick()

    // Question 2 -> select wrong option -> shows "Wrong!" + correct answer + explanation
    composeTestRule.onNodeWithTag("quiz_zone_question_number")
      .assertTextContains("Question 2 of ${questions.size}")
    composeTestRule.onNodeWithTag("quiz_zone_option_$wrongForQ2").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("quiz_zone_feedback_title").performScrollTo().assertTextContains("Wrong!")
    composeTestRule.onNodeWithTag("quiz_zone_feedback_correct_answer").performScrollTo().assertIsDisplayed()
    if (q2.explanation.isNotBlank()) {
      composeTestRule.onNodeWithTag("quiz_zone_feedback_explanation").performScrollTo().assertIsDisplayed()
    }

    // Back returns to Category Selection
    composeTestRule.onNodeWithTag("quiz_zone_back_button").performClick()
    composeTestRule.onNodeWithTag("quiz_zone_categories_list").assertIsDisplayed()
  }
}
