package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.quizdb.PbrainQuizDatabase
import com.example.data.quizdb.QuizFormat
import com.example.data.quizdb.QuizRepository
import com.example.model.QuizMode
import com.example.ui.screens.QuizScreen
import com.example.ui.viewmodel.PbrainViewModel
import com.example.ui.viewmodel.QuizEngineViewModel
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
import org.junit.Assert.assertNotNull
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
class QuizEngineRoomTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private lateinit var database: PbrainQuizDatabase
  private lateinit var repository: QuizRepository
  private lateinit var viewModelStore: ViewModelStore
  private lateinit var roomExecutor: ExecutorService
  private val testDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
    viewModelStore = ViewModelStore()
    roomExecutor = Executors.newSingleThreadExecutor()
    val context = ApplicationProvider.getApplicationContext<Context>()
    database = Room.inMemoryDatabaseBuilder(context, PbrainQuizDatabase::class.java)
      .allowMainThreadQueries()
      .setQueryExecutor(roomExecutor)
      .setTransactionExecutor(roomExecutor)
      .build()
    repository = QuizRepository(database.quizDao())
  }

  @After
  fun tearDown() {
    viewModelStore.clear()
    roomExecutor.shutdown()
    roomExecutor.awaitTermination(2, TimeUnit.SECONDS)
    database.close()
    Dispatchers.resetMain()
  }

  private fun createQuizEngineViewModel(): QuizEngineViewModel {
    val provider = ViewModelProvider(
      viewModelStore,
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return QuizEngineViewModel(repository) as T
        }
      }
    )
    return provider["quiz_vm_${UUID.randomUUID()}", QuizEngineViewModel::class.java]
  }

  @Test
  fun `seed populates Room with Multiple Choice Fill in the Blank and Code Debugging formats`() = runBlocking(Dispatchers.IO) {
    repository.ensureSeeded()

    val all = withTimeout(3000) { repository.allQuestions.first { it.isNotEmpty() } }
    assertTrue(all.any { it.question.format == QuizFormat.MULTIPLE_CHOICE && it.options.size == 4 })
    assertTrue(all.any { it.question.format == QuizFormat.FILL_IN_THE_BLANK && it.options.isEmpty() })
    assertTrue(
      all.any {
        it.question.format == QuizFormat.CODE_DEBUGGING &&
          !it.question.codeSnippet.isNullOrBlank() &&
          it.options.size == 4
      }
    )

    val debugOnly = withTimeout(3000) {
      repository.observeQuestions("MCQ", QuizFormat.CODE_DEBUGGING).first { it.isNotEmpty() }
    }
    assertTrue(debugOnly.all { it.question.format == QuizFormat.CODE_DEBUGGING })
  }

  @Test
  fun `evaluateAnswer accurately grades Multiple Choice Fill in the Blank and Code Debugging`() = runBlocking(Dispatchers.IO) {
    repository.ensureSeeded()
    val all = withTimeout(3000) { repository.allQuestions.first { it.isNotEmpty() } }

    // Multiple Choice
    val mcq = all.first { it.question.format == QuizFormat.MULTIPLE_CHOICE }
    val correctMcqIdx = mcq.sortedOptions.indexOfFirst { it.isCorrect }
    val wrongMcqIdx = mcq.sortedOptions.indexOfFirst { !it.isCorrect }
    assertTrue(repository.evaluateAnswer(mcq, selectedOptionIndex = correctMcqIdx).isCorrect)
    assertFalse(repository.evaluateAnswer(mcq, selectedOptionIndex = wrongMcqIdx).isCorrect)

    // Fill in the Blank (case-insensitive + trimmed + aliases)
    val fill = all.first { it.question.id == "rq_fb_1" } // free / free()
    assertTrue(repository.evaluateAnswer(fill, typedAnswer = "  FREE  ").isCorrect)
    assertTrue(repository.evaluateAnswer(fill, typedAnswer = "free()").isCorrect)
    assertFalse(repository.evaluateAnswer(fill, typedAnswer = "malloc").isCorrect)

    // Code Debugging
    val debug = all.first { it.question.format == QuizFormat.CODE_DEBUGGING }
    val correctDbgIdx = debug.sortedOptions.indexOfFirst { it.isCorrect }
    assertTrue(repository.evaluateAnswer(debug, selectedOptionIndex = correctDbgIdx).isCorrect)
  }

  @Test
  fun `custom questions across formats persist in Room and cascade delete cleanly`() = runBlocking(Dispatchers.IO) {
    repository.ensureSeeded()

    val blankId = repository.addQuestion(
      topic = "C Pointers",
      mode = "MCQ",
      format = QuizFormat.FILL_IN_THE_BLANK,
      prompt = "Keyword to check pointer size: ______(ptr);",
      codeSnippet = null,
      options = emptyList(),
      correctIndex = 0,
      fillBlankAnswer = "sizeof",
      explanation = "sizeof returns size in bytes."
    )

    val debugId = repository.addQuestion(
      topic = "C Loops",
      mode = "QUICK",
      format = QuizFormat.CODE_DEBUGGING,
      prompt = "Fix infinite loop:",
      codeSnippet = "while (1) { }",
      options = listOf("Add break condition", "Remove braces", "Use int main", "Add return 1"),
      correctIndex = 0,
      fillBlankAnswer = "",
      explanation = "Unconditional while(1) requires a break or return."
    )

    val allAfterAdd = withTimeout(3000) {
      repository.allQuestions.first { items ->
        items.any { it.question.id == blankId } && items.any { it.question.id == debugId }
      }
    }

    val addedBlank = allAfterAdd.first { it.question.id == blankId }
    assertEquals("sizeof", addedBlank.question.correctAnswerText)
    assertTrue(repository.evaluateAnswer(addedBlank, typedAnswer = "SizeOf").isCorrect)

    val addedDebug = allAfterAdd.first { it.question.id == debugId }
    assertEquals(4, addedDebug.sortedOptions.size)
    assertEquals("while (1) { }", addedDebug.question.codeSnippet)

    repository.deleteQuestion(debugId)
    val afterDelete = withTimeout(3000) {
      repository.allQuestions.first { items -> items.none { it.question.id == debugId } }
    }
    assertFalse(afterDelete.any { it.question.id == debugId })
    assertEquals(0, database.quizDao().getQuestionWithOptionsById(debugId)?.options?.size ?: 0)
  }

  @Test
  fun `QuizEngineViewModel progresses through formats updates score and resets`() = runBlocking(Dispatchers.IO) {
    val vm = createQuizEngineViewModel()

    val loadedState = withTimeout(3000) {
      vm.uiState.first { !it.isLoading && it.questions.isNotEmpty() }
    }
    assertTrue(loadedState.questions.size >= 15)

    // Filter to Fill in the Blank
    vm.selectFormatFilter(QuizFormat.FILL_IN_THE_BLANK)
    val fillState = withTimeout(3000) {
      vm.uiState.first {
        it.selectedFormatFilter == QuizFormat.FILL_IN_THE_BLANK &&
          it.questions.isNotEmpty() &&
          it.questions.all { q -> q.question.format == QuizFormat.FILL_IN_THE_BLANK }
      }
    }
    val currentFill = fillState.currentQuestion
    assertNotNull(currentFill)

    vm.onFillBlankInputChange(currentFill!!.question.correctAnswerText)
    vm.submitAnswer()
    assertTrue(vm.uiState.value.isAnswerSubmitted)
    assertEquals(1, vm.uiState.value.score)

    // Filter to Code Debugging
    vm.selectFormatFilter(QuizFormat.CODE_DEBUGGING)
    val debugState = withTimeout(3000) {
      vm.uiState.first {
        it.selectedFormatFilter == QuizFormat.CODE_DEBUGGING &&
          it.questions.isNotEmpty() &&
          it.questions.all { q -> q.question.format == QuizFormat.CODE_DEBUGGING }
      }
    }
    val correctOptionIndex = debugState.currentQuestion!!.sortedOptions.indexOfFirst { it.isCorrect }
    vm.selectOption(correctOptionIndex)
    vm.submitAnswer()
    assertEquals(1, vm.uiState.value.score)

    // Complete remaining questions and record percentage
    var recordedPercent = -1
    val totalDebug = vm.uiState.value.questions.size
    for (i in 0 until totalDebug) {
      if (!vm.uiState.value.isAnswerSubmitted) {
        val idx = vm.uiState.value.currentQuestion!!.sortedOptions.indexOfFirst { it.isCorrect }
        vm.selectOption(idx)
        vm.submitAnswer()
      }
      vm.nextQuestion { pct -> recordedPercent = pct }
    }
    assertTrue(vm.uiState.value.isCompleted)
    assertEquals(100, recordedPercent)

    // Reset and switch mode
    vm.resetQuiz()
    assertFalse(vm.uiState.value.isCompleted)
    assertEquals(0, vm.uiState.value.score)

    vm.selectMode(QuizMode.DAILY_CHALLENGE)
    assertEquals(QuizMode.DAILY_CHALLENGE, vm.uiState.value.selectedMode)
  }

  @Test
  fun `QuizScreen renders Multiple Choice Fill in the Blank and Code Debugging formats interactively`() {
    val pbrainVm = PbrainViewModel()
    val engineVm = createQuizEngineViewModel()

    composeTestRule.setContent {
      QuizScreen(
        viewModel = pbrainVm,
        uiState = pbrainVm.uiState.value,
        quizEngineViewModel = engineVm
      )
    }

    composeTestRule.waitUntil(3000) { engineVm.uiState.value.questions.isNotEmpty() }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("quiz_question_list").performScrollToNode(hasTestTag("question_card"))
    composeTestRule.onNodeWithTag("question_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quiz_question_list").performScrollToNode(hasTestTag("quiz_option_0"))
    composeTestRule.onNodeWithTag("quiz_option_0").performClick()
    composeTestRule.onNodeWithTag("submit_answer_button").performClick()
    composeTestRule.onNodeWithTag("quiz_question_list").performScrollToNode(hasTestTag("explanation_card"))
    composeTestRule.onNodeWithTag("explanation_card").assertIsDisplayed()

    // Switch to Fill in the Blank format
    composeTestRule.onNodeWithTag("quiz_question_list").performScrollToNode(hasTestTag("format_filter_FILL_IN_THE_BLANK"))
    composeTestRule.onNodeWithTag("format_filter_FILL_IN_THE_BLANK").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("quiz_question_list").performScrollToNode(hasTestTag("fill_blank_answer_input"))
    composeTestRule.onNodeWithTag("fill_blank_answer_input").assertIsDisplayed()
    composeTestRule.onNodeWithTag("fill_blank_answer_input").performTextInput("free")
    composeTestRule.onNodeWithTag("submit_answer_button").performClick()
    composeTestRule.onNodeWithTag("quiz_question_list").performScrollToNode(hasTestTag("fill_blank_feedback_card"))
    composeTestRule.onNodeWithTag("fill_blank_feedback_card").assertIsDisplayed()

    // Switch to Code Debugging format
    composeTestRule.onNodeWithTag("quiz_question_list").performScrollToNode(hasTestTag("format_filter_CODE_DEBUGGING"))
    composeTestRule.onNodeWithTag("format_filter_CODE_DEBUGGING").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("quiz_question_list").performScrollToNode(hasTestTag("debugging_code_snippet"))
    composeTestRule.onNodeWithTag("debugging_code_snippet").assertIsDisplayed()
    composeTestRule.onNodeWithTag("quiz_question_list").performScrollToNode(hasTestTag("quiz_option_0"))
    composeTestRule.onNodeWithTag("quiz_option_0").assertIsDisplayed()
  }
}
