package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.ai.GeminiErrorKind
import com.example.ai.GeminiServiceException
import com.example.ai.INTERVIEW_MODEL_ID
import com.example.ai.InterviewAiGateway
import com.example.ai.MAX_AI_RETRY_ATTEMPTS
import com.example.ai.classifyGeminiError
import com.example.ai.executeWithExponentialBackoff
import com.example.ai.sanitizeAiErrorMessage
import com.example.model.InterviewDifficulty
import com.example.model.InterviewEvaluationResult
import com.example.model.InterviewPrepTab
import com.example.ui.screens.InterviewPrepScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.InterviewPrepViewModel
import com.example.ui.viewmodel.PbrainViewModel
import java.io.IOException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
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
class AiMockInterviewRetryTest {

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
  fun `classifyGeminiError distinguishes 503 vs 429 and redacts sensitive key patterns`() {
    val err503 = classifyGeminiError(IllegalStateException("HTTP 503 Service Unavailable - high demand"))
    assertEquals(GeminiErrorKind.SERVICE_UNAVAILABLE_503, err503.errorKind)
    assertEquals(503, err503.httpStatusCode)

    val err429 = classifyGeminiError(IllegalStateException("429 RESOURCE_EXHAUSTED quota exceeded"))
    assertEquals(GeminiErrorKind.RATE_LIMIT_429, err429.errorKind)
    assertEquals(429, err429.httpStatusCode)

    val sanitized = sanitizeAiErrorMessage("Failed calling api_key=secret123 AIzaSyTestFakeKey123456 Bearer tok_987")
    assertFalse(sanitized.contains("AIzaSyTestFakeKey123456"))
    assertFalse(sanitized.contains("secret123"))
    assertFalse(sanitized.contains("tok_987"))
    assertTrue(sanitized.contains("[REDACTED]"))
  }

  @Test
  fun `exponential backoff caps retries at 3 attempts with 503 and 429 distinct delays`() = runBlocking {
    val recordedDelays503 = mutableListOf<Long>()
    var attempts503 = 0
    var caught503: GeminiServiceException? = null
    try {
      executeWithExponentialBackoff(
        maxAttempts = MAX_AI_RETRY_ATTEMPTS,
        baseDelayMs = 1_000L,
        delayFn = { recordedDelays503 += it }
      ) {
        attempts503++
        throw IOException("HTTP 503 UNAVAILABLE")
      }
    } catch (e: GeminiServiceException) {
      caught503 = e
    }
    assertEquals(3, attempts503)
    assertEquals(listOf(1_000L, 2_000L), recordedDelays503)
    assertEquals(GeminiErrorKind.SERVICE_UNAVAILABLE_503, caught503?.errorKind)

    val recordedDelays429 = mutableListOf<Long>()
    var attempts429 = 0
    var caught429: GeminiServiceException? = null
    try {
      executeWithExponentialBackoff(
        maxAttempts = MAX_AI_RETRY_ATTEMPTS,
        baseDelayMs = 1_000L,
        delayFn = { recordedDelays429 += it }
      ) {
        attempts429++
        throw IllegalStateException("429 Too Many Requests")
      }
    } catch (e: GeminiServiceException) {
      caught429 = e
    }
    assertEquals(3, attempts429)
    assertEquals(listOf(2_000L, 4_000L), recordedDelays429)
    assertEquals(GeminiErrorKind.RATE_LIMIT_429, caught429?.errorKind)
  }

  @Test
  fun `viewmodel recovers from transient 503 within 3 retries, preserves progress on persistent failure, and blocks duplicate requests`() =
    runBlocking(Dispatchers.IO) {
      val app = ApplicationProvider.getApplicationContext<Application>()
      val delaysObserved = mutableListOf<Long>()
      var questionCallCount = 0
      var evalCallCount = 0
      var failQuestionCount = 2 // 2 transient 503s -> succeeds on 3rd attempt
      var alwaysFailEvalWith503 = false
      var alwaysFailWith429 = false
      val gate = CompletableDeferred<Unit>()
      var holdGate = false

      val gateway = object : InterviewAiGateway {
        override suspend fun generateMockQuestion(
          roundType: String,
          targetRole: String,
          difficulty: InterviewDifficulty,
          previousQuestions: List<String>
        ): String {
          questionCallCount++
          if (holdGate) gate.await()
          if (alwaysFailWith429) throw IllegalStateException("HTTP 429 RESOURCE_EXHAUSTED")
          if (failQuestionCount > 0) {
            failQuestionCount--
            throw IllegalStateException("HTTP 503 UNAVAILABLE")
          }
          return "Design a distributed rate limiter for campus API gateways."
        }

        override suspend fun evaluateAnswer(
          roundType: String,
          targetRole: String,
          difficulty: InterviewDifficulty,
          question: String,
          candidateAnswer: String
        ): InterviewEvaluationResult {
          evalCallCount++
          if (alwaysFailEvalWith503) throw IllegalStateException("HTTP 503 Service Unavailable")
          return InterviewEvaluationResult(
            scorePercent = 90,
            verdict = "Strong Architecture",
            strengths = listOf("Used sliding window + Redis atomic ops"),
            improvements = listOf("Mention multi-region replication latency"),
            idealAnswer = "Use Redis Lua token bucket with fail-open circuit breaker.",
            followUpQuestion = "How would you handle clock skew across gateway nodes?"
          )
        }

        override suspend fun transcribeAudioAnswer(audioBytes: ByteArray, mimeType: String): String = ""
      }

      val vm = InterviewPrepViewModel(
        application = app,
        aiGateway = gateway,
        dataStore = null,
        cacheRepository = null,
        retryDelayFn = { delaysObserved += it }
      )

      assertEquals(INTERVIEW_MODEL_ID, vm.uiState.value.configuredMockModel)

      // 1. Transient 503 (2 failures then success on 3rd attempt)
      vm.startAiMockInterview()
      delay(60L)
      assertEquals(3, questionCallCount)
      assertEquals(listOf(1_000L, 2_000L), delaysObserved)
      assertNull(vm.uiState.value.mockErrorMessage)
      assertEquals("Design a distributed rate limiter for campus API gateways.", vm.uiState.value.currentMockQuestion)
      assertEquals(1, vm.uiState.value.mockTurns.size)

      // 2. Persistent 503 while submitting answer preserves draft & turns, then recovers on retryMockAction()
      val draft = "I would use a token bucket backed by Redis Lua scripts."
      vm.onMockDraftChanged(draft)
      alwaysFailEvalWith503 = true
      evalCallCount = 0
      vm.submitMockAnswer(viaVoice = false)
      delay(60L)

      assertEquals(3, evalCallCount)
      assertFalse(vm.uiState.value.isMockLoading)
      assertEquals(GeminiErrorKind.SERVICE_UNAVAILABLE_503, vm.uiState.value.mockErrorKind)
      assertNotNull(vm.uiState.value.mockErrorMessage)
      assertEquals(draft, vm.uiState.value.mockDraftAnswer)
      assertEquals(1, vm.uiState.value.mockTurns.size)
      assertEquals(0, vm.uiState.value.progress.mockSessionsCompleted)

      alwaysFailEvalWith503 = false
      vm.retryMockAction()
      delay(60L)
      assertNull(vm.uiState.value.mockErrorMessage)
      assertEquals("", vm.uiState.value.mockDraftAnswer)
      assertEquals(3, vm.uiState.value.mockTurns.size)
      assertEquals(1, vm.uiState.value.progress.mockSessionsCompleted)

      // 3. Persistent 429 handles rate limit distinctly without wiping existing interview turns/progress
      questionCallCount = 0
      alwaysFailWith429 = true
      vm.startAiMockInterview()
      delay(60L)
      assertEquals(3, questionCallCount)
      assertEquals(GeminiErrorKind.RATE_LIMIT_429, vm.uiState.value.mockErrorKind)
      assertTrue(vm.uiState.value.mockErrorMessage?.contains("429") == true)
      assertEquals(3, vm.uiState.value.mockTurns.size)
      assertEquals(1, vm.uiState.value.progress.mockSessionsCompleted)

      // 4. Concurrent duplicate request prevention
      alwaysFailWith429 = false
      questionCallCount = 0
      holdGate = true
      vm.startAiMockInterview()
      vm.startAiMockInterview()
      delay(40L)
      assertEquals(1, questionCallCount)
      gate.complete(Unit)
      delay(40L)
      assertFalse(vm.uiState.value.isMockLoading)
    }

  @Test
  fun `mock interview UI renders 503 error card with Retry button and recovers when retried`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    var failAllAttempts = true

    val gateway = object : InterviewAiGateway {
      override suspend fun generateMockQuestion(
        roundType: String,
        targetRole: String,
        difficulty: InterviewDifficulty,
        previousQuestions: List<String>
      ): String {
        if (failAllAttempts) {
          throw IllegalStateException("HTTP 503 UNAVAILABLE")
        }
        return "Walk through how you debug memory leaks in JVM services."
      }

      override suspend fun evaluateAnswer(
        roundType: String,
        targetRole: String,
        difficulty: InterviewDifficulty,
        question: String,
        candidateAnswer: String
      ): InterviewEvaluationResult {
        return InterviewEvaluationResult(85, "Good", listOf("Clear"), listOf("Add heap metrics"), "Capture heap dump.", null)
      }

      override suspend fun transcribeAudioAnswer(audioBytes: ByteArray, mimeType: String): String = ""
    }

    val pbrainVm = PbrainViewModel()
    pbrainVm.attachContext(app)
    val interviewVm = InterviewPrepViewModel(
      application = app,
      aiGateway = gateway,
      dataStore = null,
      cacheRepository = null,
      retryDelayFn = { /* zero delay in test */ }
    )

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        InterviewPrepScreen(
          viewModel = pbrainVm,
          initialTab = InterviewPrepTab.AI_MOCK,
          interviewViewModel = interviewVm
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("start_ai_mock_button").performScrollTo().performClick()
    composeTestRule.waitUntil(3000) { interviewVm.uiState.value.mockErrorMessage != null }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("ai_mock_error_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("mock_error_message").performScrollTo().assertTextContains("503", substring = true)
    composeTestRule.onNodeWithTag("mock_retry_button").performScrollTo().assertIsDisplayed()

    failAllAttempts = false
    composeTestRule.onNodeWithTag("mock_retry_button").performScrollTo().performClick()
    composeTestRule.waitUntil(3000) { interviewVm.uiState.value.mockTurns.isNotEmpty() }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("ai_mock_error_card").assertDoesNotExist()
    composeTestRule.onNodeWithText("Walk through how you debug memory leaks in JVM services.").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("mock_answer_input").performScrollTo().assertIsDisplayed()
  }
}
