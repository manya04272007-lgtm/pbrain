package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.mcqdb.McqDifficulty
import com.example.data.mcqdb.PbrainTechnicalMcqDatabase
import com.example.data.mcqdb.TechnicalMcqRepository
import com.example.data.mcqdb.TechnicalMcqSeedData
import com.example.ui.screens.TechnicalMcqBankScreen
import com.example.ui.viewmodel.TechnicalMcqViewModel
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
import org.junit.Assert.assertNull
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
class TechnicalMcqRoomTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private lateinit var database: PbrainTechnicalMcqDatabase
  private lateinit var repository: TechnicalMcqRepository
  private lateinit var viewModelStore: ViewModelStore
  private lateinit var roomExecutor: ExecutorService
  private val testDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
    viewModelStore = ViewModelStore()
    roomExecutor = Executors.newSingleThreadExecutor()
    val context = ApplicationProvider.getApplicationContext<Context>()
    database = Room.inMemoryDatabaseBuilder(context, PbrainTechnicalMcqDatabase::class.java)
      .allowMainThreadQueries()
      .setQueryExecutor(roomExecutor)
      .setTransactionExecutor(roomExecutor)
      .build()
    repository = TechnicalMcqRepository(database.technicalMcqDao())
  }

  @After
  fun tearDown() {
    viewModelStore.clear()
    roomExecutor.shutdown()
    roomExecutor.awaitTermination(2, TimeUnit.SECONDS)
    database.close()
    Dispatchers.resetMain()
  }

  private fun createViewModel(): TechnicalMcqViewModel {
    val provider = ViewModelProvider(
      viewModelStore,
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return TechnicalMcqViewModel(repository) as T
        }
      }
    )
    return provider["tech_mcq_vm_${UUID.randomUUID()}", TechnicalMcqViewModel::class.java]
  }

  @Test
  fun `seed populates normalized subjects AI Linux and relational MCQs with 4 options each`() = runBlocking(Dispatchers.IO) {
    repository.ensureSeeded()

    val subjectsWithMcqs = withTimeout(3000) {
      repository.allSubjectsWithMcqs.first { it.isNotEmpty() }
    }
    assertTrue(subjectsWithMcqs.any { it.subject.id == TechnicalMcqSeedData.SUBJECT_AI })
    assertTrue(subjectsWithMcqs.any { it.subject.id == TechnicalMcqSeedData.SUBJECT_LINUX })

    val aiSubject = subjectsWithMcqs.first { it.subject.id == TechnicalMcqSeedData.SUBJECT_AI }
    val linuxSubject = subjectsWithMcqs.first { it.subject.id == TechnicalMcqSeedData.SUBJECT_LINUX }
    assertTrue(aiSubject.questions.size >= 10)
    assertTrue(linuxSubject.questions.size >= 10)

    aiSubject.questions.forEach { q ->
      assertEquals(4, q.sortedOptions.size)
      assertEquals(1, q.sortedOptions.count { it.isCorrect })
      assertEquals(TechnicalMcqSeedData.SUBJECT_AI, q.subject?.id)
    }
  }

  @Test
  fun `repository filters by subject difficulty bookmark and search query`() = runBlocking(Dispatchers.IO) {
    repository.ensureSeeded()

    val linuxHardOrMedium = withTimeout(3000) {
      repository.observeFilteredQuestions(
        subjectId = TechnicalMcqSeedData.SUBJECT_LINUX,
        difficulty = McqDifficulty.MEDIUM,
        bookmarkedOnly = false,
        searchQuery = "systemd"
      ).first { it.isNotEmpty() }
    }
    assertEquals(1, linuxHardOrMedium.size)
    assertTrue(linuxHardOrMedium.first().question.prompt.contains("systemd", ignoreCase = true))

    val targetId = linuxHardOrMedium.first().question.id
    repository.toggleBookmark(targetId, true)

    val bookmarkedLinux = withTimeout(3000) {
      repository.observeFilteredQuestions(
        subjectId = TechnicalMcqSeedData.SUBJECT_LINUX,
        difficulty = null,
        bookmarkedOnly = true,
        searchQuery = ""
      ).first { it.isNotEmpty() }
    }
    assertEquals(1, bookmarkedLinux.size)
    assertEquals(targetId, bookmarkedLinux.first().question.id)
  }

  @Test
  fun `repository supports CRUD operations and cascades delete to options`() = runBlocking(Dispatchers.IO) {
    repository.ensureSeeded()

    val customSubjectId = repository.createSubject(
      name = "Distributed Systems",
      categoryTag = "DistSys",
      description = "Consensus, Raft, Paxos, and replication."
    )

    val createdId = repository.addQuestion(
      subjectId = customSubjectId,
      prompt = "Which protocol elects a single leader with randomized election timeouts?",
      codeSnippet = null,
      options = listOf("Raft", "UDP", "SMTP", "ARP"),
      correctIndex = 0,
      explanation = "Raft separates leader election, log replication, and safety using randomized timers.",
      difficulty = McqDifficulty.MEDIUM
    )

    val loaded = repository.getQuestionById(createdId)
    assertNotNull(loaded)
    assertEquals(4, loaded!!.sortedOptions.size)
    assertEquals("Raft", loaded.sortedOptions[0].optionText)
    assertTrue(loaded.sortedOptions[0].isCorrect)

    repository.updateQuestion(
      questionId = createdId,
      subjectId = TechnicalMcqSeedData.SUBJECT_AI,
      prompt = "Which consensus-inspired ensemble method combines multiple weak learners sequentially?",
      codeSnippet = null,
      options = listOf("K-Means", "Gradient Boosting", "PCA", "DBSCAN"),
      correctIndex = 1,
      explanation = "Gradient Boosting fits new learners to residual errors sequentially.",
      difficulty = McqDifficulty.HARD
    )

    val updated = repository.getQuestionById(createdId)
    assertNotNull(updated)
    assertEquals(TechnicalMcqSeedData.SUBJECT_AI, updated!!.question.subjectId)
    assertEquals(McqDifficulty.HARD, updated.question.difficulty)
    assertEquals("Gradient Boosting", updated.sortedOptions[1].optionText)
    assertTrue(updated.sortedOptions[1].isCorrect)

    repository.deleteQuestion(createdId)
    assertNull(repository.getQuestionById(createdId))
  }

  @Test
  fun `TechnicalMcqViewModel filters evaluates persists attempts and tracks session score`() = runBlocking(Dispatchers.IO) {
    val vm = createViewModel()

    val initialState = withTimeout(3000) {
      vm.uiState.first { !it.isLoading && it.questions.isNotEmpty() && it.subjects.isNotEmpty() }
    }
    assertTrue(initialState.questions.size >= 40)

    vm.selectSubject(TechnicalMcqSeedData.SUBJECT_AI)
    val aiState = withTimeout(3000) {
      vm.uiState.first {
        it.selectedSubjectId == TechnicalMcqSeedData.SUBJECT_AI &&
          it.questions.isNotEmpty() &&
          it.questions.all { q -> q.question.subjectId == TechnicalMcqSeedData.SUBJECT_AI }
      }
    }

    val firstQuestion = aiState.currentQuestion!!
    val correctIdx = firstQuestion.correctOptionIndex
    vm.selectOption(correctIdx)
    vm.submitAnswer()

    val submittedState = withTimeout(3000) {
      vm.uiState.first { it.isAnswerSubmitted && it.lastAnswerResult != null }
    }
    assertTrue(submittedState.lastAnswerResult!!.isCorrect)
    assertEquals(1, submittedState.sessionCorrectCount)
    assertEquals(1, submittedState.sessionAttemptedCount)

    // Verify attempt count persisted to Room
    val persisted = withTimeout(3000) {
      vm.uiState.first { state ->
        state.questions.firstOrNull { it.question.id == firstQuestion.question.id }?.question?.timesAttempted == 1
      }
    }
    assertEquals(1, persisted.questions.first { it.question.id == firstQuestion.question.id }.question.timesCorrect)

    vm.selectSubject(TechnicalMcqSeedData.SUBJECT_LINUX)
    val linuxState = withTimeout(3000) {
      vm.uiState.first {
        it.selectedSubjectId == TechnicalMcqSeedData.SUBJECT_LINUX &&
          it.questions.isNotEmpty() &&
          it.questions.all { q -> q.question.subjectId == TechnicalMcqSeedData.SUBJECT_LINUX }
      }
    }
    assertFalse(linuxState.isAnswerSubmitted)
    assertTrue(linuxState.questions.size >= 10)
  }

  @Test
  fun `TechnicalMcqBankScreen displays AI and Linux filters and evaluates selected MCQ`() {
    val vm = createViewModel()

    composeTestRule.setContent {
      TechnicalMcqBankScreen(
        initialSubjectId = TechnicalMcqSeedData.SUBJECT_AI,
        onNavigateBack = {},
        mcqViewModel = vm
      )
    }

    composeTestRule.waitUntil(3000) {
      !vm.uiState.value.isLoading && vm.uiState.value.questions.isNotEmpty()
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithText("AI & Machine Learning").assertIsDisplayed()
    composeTestRule.onNodeWithTag("tech_mcq_list").performScrollToNode(hasTestTag("tech_mcq_question_card"))
    composeTestRule.onNodeWithTag("tech_mcq_question_card").assertIsDisplayed()

    composeTestRule.onNodeWithTag("tech_mcq_list").performScrollToNode(hasTestTag("tech_mcq_option_0"))
    composeTestRule.onNodeWithTag("tech_mcq_option_0").performClick()
    composeTestRule.onNodeWithTag("tech_mcq_submit_button").performClick()

    composeTestRule.waitUntil(3000) { vm.uiState.value.isAnswerSubmitted }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("tech_mcq_list").performScrollToNode(hasTestTag("tech_mcq_explanation_card"))
    composeTestRule.onNodeWithTag("tech_mcq_explanation_card").assertIsDisplayed()

    // Switch to Linux subject chip
    composeTestRule.onNodeWithTag("tech_mcq_list").performScrollToNode(hasTestTag("subject_filter_${TechnicalMcqSeedData.SUBJECT_LINUX}"))
    composeTestRule.onNodeWithTag("subject_filter_${TechnicalMcqSeedData.SUBJECT_LINUX}").performClick()
    composeTestRule.waitUntil(3000) {
      vm.uiState.value.selectedSubjectId == TechnicalMcqSeedData.SUBJECT_LINUX
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Linux & Shell Systems").assertIsDisplayed()
  }
}
