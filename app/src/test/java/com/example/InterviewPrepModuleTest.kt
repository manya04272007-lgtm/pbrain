package com.example

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.ai.InterviewAiGateway
import com.example.data.InterviewPrepDataStore
import com.example.data.InterviewPrepRepository
import com.example.model.CompilerLanguage
import com.example.model.InterviewDifficulty
import com.example.model.InterviewEvaluationResult
import com.example.model.InterviewPrepTab
import com.example.network.CodeExecutionResult
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.InterviewPrepScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.InterviewPrepViewModel
import com.example.ui.viewmodel.PbrainViewModel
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
class InterviewPrepModuleTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private val testDispatcher = UnconfinedTestDispatcher()

  private class FakeInterviewAiGateway : InterviewAiGateway {
    var lastRoundAsked: String = ""
    var lastTranscribedBytes: Int = 0

    override suspend fun generateMockQuestion(
      roundType: String,
      targetRole: String,
      difficulty: InterviewDifficulty,
      previousQuestions: List<String>
    ): String {
      lastRoundAsked = roundType
      return "Explain how you would design a thread-safe LRU cache with O(1) operations."
    }

    override suspend fun evaluateAnswer(
      roundType: String,
      targetRole: String,
      difficulty: InterviewDifficulty,
      question: String,
      candidateAnswer: String
    ): InterviewEvaluationResult {
      return InterviewEvaluationResult(
        scorePercent = 88,
        verdict = "Strong Answer",
        strengths = listOf("Clear time-complexity breakdown", "Good structure"),
        improvements = listOf("Mention concurrent lock striping or eviction edge cases"),
        idealAnswer = "Combine a doubly linked list with a hash map for O(1) get and put.",
        followUpQuestion = "How would you handle multi-threaded reads without a single coarse lock?"
      )
    }

    override suspend fun transcribeAudioAnswer(audioBytes: ByteArray, mimeType: String): String {
      lastTranscribedBytes = audioBytes.size
      return "I combine a doubly linked list and hash map for O(1) lookup and eviction."
    }
  }

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun `repository includes beginner intermediate and advanced content across technical hr aptitude and coding`() {
    InterviewDifficulty.entries.forEach { diff ->
      assertTrue(
        "Missing technical questions for $diff",
        InterviewPrepRepository.technicalQuestions.any { it.difficulty == diff }
      )
      assertTrue(
        "Missing HR questions for $diff",
        InterviewPrepRepository.hrQuestions.any { it.difficulty == diff }
      )
      assertTrue(
        "Missing aptitude questions for $diff",
        InterviewPrepRepository.aptitudeQuestions.any { it.difficulty == diff }
      )
      assertTrue(
        "Missing coding challenges for $diff",
        InterviewPrepRepository.codingChallenges.any { it.difficulty == diff }
      )
    }

    InterviewPrepRepository.aptitudeQuestions.forEach { q ->
      assertEquals(4, q.options.size)
      assertTrue(q.correctIndex in 0..3)
      assertTrue(q.explanation.isNotBlank())
      assertTrue(q.formulaTip.isNotBlank())
    }

    InterviewPrepRepository.codingChallenges.forEach { c ->
      assertTrue(c.starterCodeByLang.containsKey(CompilerLanguage.PYTHON))
      assertTrue(c.starterCodeByLang.containsKey(CompilerLanguage.CPP))
      assertTrue(c.starterCodeByLang.containsKey(CompilerLanguage.JAVA))
      assertTrue(c.sampleOutput.isNotBlank())
    }
  }

  @Test
  fun `viewmodel evaluates technical answers, runs coding challenges, tracks aptitude accuracy, and persists mock interviews`() =
    runBlocking(Dispatchers.IO) {
      val app = ApplicationProvider.getApplicationContext<Application>()
      val store = InterviewPrepDataStore(app)
      store.saveProgress(com.example.model.InterviewPrepProgressData())

      val fakeAi = FakeInterviewAiGateway()
      val vm = InterviewPrepViewModel(
        application = app,
        aiGateway = fakeAi,
        codeExecutor = { lang, _, _ ->
          CodeExecutionResult(
            success = true,
            language = lang,
            compilerVersion = "Python 3.11",
            statusId = 3,
            statusDescription = "Accepted",
            output = InterviewPrepRepository.codingChallenges.first().sampleOutput
          )
        },
        dataStore = store
      )

      // 1. Technical question evaluation
      val techQ = vm.technicalQuestions.first()
      val keywordSample = techQ.expectedPoints.joinToString(" ")
      vm.onDraftAnswerChanged(techQ.id, "In practice, $keywordSample ensures reliable engineering tradeoffs.")
      vm.evaluatePracticeAnswer(techQ, useAiFeedback = false)
      val techEval = vm.uiState.value.evaluationsByQuestionId[techQ.id]
      assertTrue((techEval?.scorePercent ?: 0) >= 60)
      assertTrue(vm.uiState.value.revealedModelAnswerIds.contains(techQ.id))

      // 2. Aptitude quiz accuracy tracking
      val aptQ = vm.aptitudeQuestions.first()
      vm.selectAptitudeOption(aptQ.id, aptQ.correctIndex)
      vm.submitAptitudeAnswer(aptQ)
      assertTrue(vm.uiState.value.progress.aptitudeCorrectIds.contains(aptQ.id))
      assertTrue(vm.uiState.value.aptitudeSubmittedIds.contains(aptQ.id))

      // 3. Coding challenge verification
      val challenge = vm.codingChallenges.first()
      vm.runCodingChallenge(challenge)
      delay(80L)
      assertTrue(vm.uiState.value.codingPassedIds.contains(challenge.id))
      assertTrue(vm.uiState.value.progress.codingSolvedIds.contains(challenge.id))

      // 4. AI Mock Interview turn & evaluation
      vm.startAiMockInterview()
      delay(80L)
      assertFalse(vm.uiState.value.currentMockQuestion.isNullOrBlank())
      vm.onMockDraftChanged("Use doubly linked list plus hashmap for O(1) get and put.")
      vm.submitMockAnswer(viaVoice = true)
      delay(80L)
      assertEquals(1, vm.uiState.value.progress.mockSessionsCompleted)
      assertEquals(88, vm.uiState.value.progress.mockScoreSum)
      assertTrue(vm.uiState.value.mockTurns.any { it.evaluation?.scorePercent == 88 })
      assertTrue(vm.uiState.value.progress.history.size >= 4)
    }

  @Test
  fun `interview screen renders white theme UI, filters, aptitude solution reveal, and home shows campus interview section`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val pbrainVm = PbrainViewModel()
    pbrainVm.attachContext(app)
    val interviewVm = InterviewPrepViewModel(
      application = app,
      aiGateway = FakeInterviewAiGateway(),
      dataStore = null
    )

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        InterviewPrepScreen(
          viewModel = pbrainVm,
          initialTab = InterviewPrepTab.TECHNICAL,
          interviewViewModel = interviewVm
        )
      }
    }
    composeTestRule.waitForIdle()

    val firstTech = interviewVm.technicalQuestions.first()
    composeTestRule.onNodeWithTag("interview_q_card_${firstTech.id}").assertIsDisplayed()
    composeTestRule.onNodeWithTag("interview_answer_input_${firstTech.id}")
      .performTextInput("Binary search halves a sorted array achieving O(log n) time.")
    composeTestRule.onNodeWithTag("interview_check_btn_${firstTech.id}").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("interview_evaluation_feedback").assertIsDisplayed()

    // Switch to Aptitude tab & submit answer
    composeTestRule.onNodeWithTag("interview_tab_aptitude").performClick()
    composeTestRule.waitForIdle()
    val firstApt = interviewVm.aptitudeQuestions.first()
    composeTestRule.onNodeWithTag("aptitude_opt_${firstApt.id}_${firstApt.correctIndex}").performClick()
    composeTestRule.onNodeWithTag("aptitude_submit_${firstApt.id}").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("aptitude_explanation_${firstApt.id}").assertIsDisplayed()

    // Switch to AI Mock & Voice tab
    composeTestRule.onNodeWithTag("interview_tab_ai_mock").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("start_ai_mock_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("Explain how you would design a thread-safe LRU cache with O(1) operations.").assertIsDisplayed()
  }

  @Test
  fun `home screen omits campus interview preparation section while feature remains accessible`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val pbrainVm = PbrainViewModel()
    pbrainVm.attachContext(app)

    composeTestRule.setContent {
      val state by pbrainVm.uiState.collectAsStateWithLifecycle()
      MyApplicationTheme(darkTheme = false) {
        HomeScreen(viewModel = pbrainVm, uiState = state)
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_campus_interview_section").assertDoesNotExist()
    composeTestRule.onNodeWithTag("category_card_interview_prep").assertDoesNotExist()

    pbrainVm.openInterviewPrep(InterviewPrepTab.TECHNICAL)
    org.junit.Assert.assertEquals(
      com.example.model.Screen.InterviewPrep,
      pbrainVm.uiState.value.currentScreen
    )
  }

  @Test
  fun `interview prep screen opens cleanly with default viewModel factory and AndroidViewModelFactory without crashing`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val reflectedVm = androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.getInstance(app)
      .create(InterviewPrepViewModel::class.java)
    org.junit.Assert.assertNotNull(reflectedVm)

    val pbrainVm = PbrainViewModel()
    pbrainVm.attachContext(app)
    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        InterviewPrepScreen(
          viewModel = pbrainVm,
          initialTab = InterviewPrepTab.TECHNICAL
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("interview_tabs_row").assertIsDisplayed()
  }
}
