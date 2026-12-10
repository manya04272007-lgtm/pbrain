package com.example

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.ai.AiChatHistoryStore
import com.example.ai.AiChatMessage
import com.example.ai.AiChatbotModel
import com.example.ai.AiGateway
import com.example.ai.AiStudioTab
import com.example.ai.AiTutorRole
import com.example.ai.GeminiErrorKind
import com.example.ai.GroundedAiResult
import com.example.ai.GroundingSource
import com.example.ai.LiveVoiceHandle
import com.example.ai.classifyGeminiError
import com.example.ai.sanitizeAiErrorMessage
import com.example.data.PbrainRepository
import com.example.model.Screen
import com.example.ui.screens.AiStudioScreen
import com.example.ui.screens.DetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.AiStudioViewModel
import com.example.ui.viewmodel.PbrainViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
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
class AiStudioTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private val testDispatcher = UnconfinedTestDispatcher()

  private class FakeAiGateway : AiGateway {
    var lastChatModel: AiChatbotModel? = null
    var lastChatRole: AiTutorRole? = null
    var lastHistorySize: Int = 0
    var lastPrompt: String? = null
    var voiceStopped = false
    var chatFailuresRemaining: Int = 0
    var searchFailuresRemaining: Int = 0
    var customSearchResult: GroundedAiResult? = null

    override fun streamChatReply(
      model: AiChatbotModel,
      role: AiTutorRole,
      history: List<AiChatMessage>,
      userPrompt: String
    ): Flow<String> = flow {
      if (chatFailuresRemaining > 0) {
        chatFailuresRemaining--
        throw IllegalStateException("HTTP 503 Service Unavailable")
      }
      lastChatModel = model
      lastChatRole = role
      lastHistorySize = history.size
      lastPrompt = userPrompt
      emit("Partial answer for $userPrompt")
      emit("Answer from ${model.modelId} (${role.label}): $userPrompt")
    }

    override suspend fun generateWithSearchGrounding(
      role: AiTutorRole,
      history: List<AiChatMessage>,
      userPrompt: String
    ): GroundedAiResult {
      if (searchFailuresRemaining > 0) {
        searchFailuresRemaining--
        throw IllegalStateException("Unable to resolve host: offline")
      }
      lastChatModel = AiChatbotModel.HYDROGEN
      lastChatRole = role
      lastHistorySize = history.size
      lastPrompt = userPrompt
      return customSearchResult ?: GroundedAiResult(
        text = "Grounded C23 update: typeof and nullptr are standardized.",
        sources = listOf(
          GroundingSource(
            title = "cppreference.com",
            uri = "https://en.cppreference.com/w/c/23",
            domain = "en.cppreference.com",
            snippet = "C23 introduces typeof, nullptr, and constexpr."
          ),
          GroundingSource(
            title = "ISO C Working Group WG14",
            uri = "https://www.open-std.org/jtc1/sc22/wg14/",
            domain = "open-std.org",
            snippet = "Official C language standardization committee updates."
          )
        ),
        searchEntryPointHtml = null,
        webSearchQueries = listOf("C23 features summary")
      )
    }

    override suspend fun transcribeAudio(audioBytes: ByteArray, mimeType: String): String {
      return "Explain how malloc works in C"
    }

    override suspend fun startLiveVoiceConversation(role: AiTutorRole): LiveVoiceHandle {
      return object : LiveVoiceHandle {
        override suspend fun sendTextPrompt(text: String) {}
        override suspend fun stop() {
          voiceStopped = true
        }
      }
    }
  }

  private lateinit var fakeGateway: FakeAiGateway
  private lateinit var aiViewModel: AiStudioViewModel

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
    fakeGateway = FakeAiGateway()
    aiViewModel = AiStudioViewModel(fakeGateway, retryDelayFn = {})
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun `verify multi-turn chatbot model selection and system instruction roles`() {
    assertEquals(AiChatbotModel.HYDROGEN, aiViewModel.uiState.value.selectedModel)

    aiViewModel.selectModel(AiChatbotModel.CARBON)
    aiViewModel.selectRole(AiTutorRole.DSA_COACH)
    aiViewModel.sendChatMessage("Explain merge sort")

    val messages = aiViewModel.uiState.value.chatMessages
    assertEquals(3, messages.size) // welcome + user + model
    assertEquals(AiChatbotModel.CARBON, fakeGateway.lastChatModel)
    assertEquals(AiTutorRole.DSA_COACH, fakeGateway.lastChatRole)
    assertTrue(messages.last().text.contains("gemini-3.8-flash"))
    assertFalse(messages.last().isStreaming)

    // Second turn checks history preservation + FLASH_LITE model
    aiViewModel.selectModel(AiChatbotModel.FLASH_LITE)
    aiViewModel.sendChatMessage("Time complexity?")
    assertEquals(AiChatbotModel.FLASH_LITE, fakeGateway.lastChatModel)
    assertEquals(3, fakeGateway.lastHistorySize)
    assertEquals(5, aiViewModel.uiState.value.chatMessages.size)
  }

  @Test
  fun `verify Google Search grounding uses gemini-3_8-flash and attaches sources`() {
    aiViewModel.selectModel(AiChatbotModel.ARGON)
    aiViewModel.toggleSearchGrounding(true)
    assertEquals(AiChatbotModel.HYDROGEN, aiViewModel.uiState.value.selectedModel)
    assertTrue(aiViewModel.uiState.value.searchGroundingEnabled)

    aiViewModel.sendChatMessage("What changed in C23?")
    val lastMsg = aiViewModel.uiState.value.chatMessages.last()
    assertTrue(lastMsg.usedSearchGrounding)
    assertEquals("cppreference.com", lastMsg.sources.first().title)
  }

  @Test
  fun `verify AiStudioScreen UI tabs chat input and grounding sources`() {
    val pbrainVm = PbrainViewModel()
    composeTestRule.setContent {
      AiStudioScreen(
        pbrainViewModel = pbrainVm,
        aiViewModel = aiViewModel
      )
    }

    composeTestRule.onNodeWithTag("ai_tab_CHAT_AND_SEARCH").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithTag("ai_tab_VOICE_LIVE").fetchSemanticsNodes().isEmpty())
    assertTrue(composeTestRule.onAllNodesWithTag("ai_tab_TRANSCRIBE").fetchSemanticsNodes().isEmpty())
    assertTrue(composeTestRule.onAllNodesWithTag("ai_chat_mic_button").fetchSemanticsNodes().isEmpty())

    composeTestRule.onNodeWithTag("search_grounding_toggle").performClick()
    composeTestRule.onNodeWithTag("ai_chat_input").performTextInput("C23 features")
    composeTestRule.onNodeWithTag("ai_send_button").performClick()
    composeTestRule.waitUntil(3000) {
      composeTestRule.onAllNodesWithText("cppreference.com").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("ai_chat_messages").performScrollToNode(hasText("cppreference.com"))
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("cppreference.com").assertIsDisplayed()
  }

  @Test
  fun `verify auto-sent Search Grounding initialPrompt and chat input remain functional`() {
    val pbrainVm = PbrainViewModel()
    composeTestRule.setContent {
      AiStudioScreen(
        pbrainViewModel = pbrainVm,
        initialTab = AiStudioTab.CHAT_AND_SEARCH,
        initialSearchGrounding = true,
        initialPrompt = "Latest Python 3.13 release features",
        autoSendInitialPrompt = true,
        aiViewModel = aiViewModel
      )
    }

    composeTestRule.waitUntil(3000) {
      composeTestRule.onAllNodesWithText("cppreference.com").fetchSemanticsNodes().isNotEmpty()
    }
    assertTrue(aiViewModel.uiState.value.searchGroundingEnabled)
    assertEquals(AiChatbotModel.HYDROGEN, aiViewModel.uiState.value.selectedModel)
    assertTrue(aiViewModel.uiState.value.chatMessages.any { it.isUser && it.text.contains("Python 3.13") })
    composeTestRule.onNodeWithTag("ai_chat_input").assertIsDisplayed()
    composeTestRule.onNodeWithTag("ai_send_button").assertIsDisplayed()
  }

  @Test
  fun `verify DetailScreen Search Docs and HomeScreen Search Mic route cleanly to AiStudio`() {
    val pbrainVm = PbrainViewModel()
    val aiTopic = PbrainRepository.topics.first { it.id == "ai" }

    composeTestRule.setContent {
      DetailScreen(
        topic = aiTopic,
        viewModel = pbrainVm,
        isCompleted = false,
        isBookmarked = false
      )
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("detail_ai_search_button").performScrollTo().performClick()
    val searchScreen = pbrainVm.uiState.value.currentScreen as? Screen.AiStudio
    assertTrue("Expected Screen.AiStudio with Search Grounding", searchScreen?.initialSearchGrounding == true)
    assertTrue(searchScreen?.autoSendInitialPrompt == true)
    assertTrue(searchScreen?.initialPrompt?.contains(aiTopic.title) == true)
  }

  @Test
  fun `verify HomeScreen search bar mic button navigates to Audio Transcription tab`() {
    val pbrainVm = PbrainViewModel()
    composeTestRule.setContent {
      HomeScreen(
        viewModel = pbrainVm,
        uiState = pbrainVm.uiState.value
      )
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("pbrain_search_mic_button").performClick()
    val screen = pbrainVm.uiState.value.currentScreen as? Screen.AiStudio
    assertEquals(AiStudioTab.TRANSCRIBE, screen?.initialTab)
  }

  @Test
  fun `verify Gemini 403 404 429 503 error classification and API key token redaction`() {
    val err403 = classifyGeminiError(IllegalStateException("HTTP 403 PERMISSION_DENIED AppCheck failed"))
    assertEquals(GeminiErrorKind.AUTH_OR_APP_CHECK, err403.errorKind)
    assertEquals(403, err403.httpStatusCode)

    val err404 = classifyGeminiError(IllegalStateException("HTTP 404 models/gemini-old is not found"))
    assertEquals(GeminiErrorKind.NOT_FOUND_404, err404.errorKind)
    assertEquals(404, err404.httpStatusCode)

    val err429 = classifyGeminiError(IllegalStateException("429 RESOURCE_EXHAUSTED quota exceeded"))
    assertEquals(GeminiErrorKind.RATE_LIMIT_429, err429.errorKind)
    assertEquals(429, err429.httpStatusCode)

    val err503 = classifyGeminiError(IllegalStateException("503 UNAVAILABLE overloaded"))
    assertEquals(GeminiErrorKind.SERVICE_UNAVAILABLE_503, err503.errorKind)
    assertEquals(503, err503.httpStatusCode)

    val rawSecretError =
      "Request failed with AIzaSyDummySecretKey123456, Authorization: Bearer ya29.secretTokenVal, " +
        "x-goog-api-key=secretHeaderVal&access_token=oauthSecret99"
    val sanitized = sanitizeAiErrorMessage(rawSecretError)
    assertFalse(sanitized.contains("AIzaSyDummySecretKey123456"))
    assertFalse(sanitized.contains("ya29.secretTokenVal"))
    assertFalse(sanitized.contains("secretHeaderVal"))
    assertFalse(sanitized.contains("oauthSecret99"))
    assertTrue(sanitized.contains("[REDACTED]"))
  }

  @Test
  fun `verify AiStudio chat error renders Retry button and recovers when retried`() {
    val pbrainVm = PbrainViewModel()
    fakeGateway.chatFailuresRemaining = 3 // exceeds MAX_AI_RETRY_ATTEMPTS so error card renders

    composeTestRule.setContent {
      AiStudioScreen(
        pbrainViewModel = pbrainVm,
        aiViewModel = aiViewModel
      )
    }

    composeTestRule.onNodeWithTag("ai_chat_input").performTextInput("Explain recursion")
    composeTestRule.onNodeWithTag("ai_send_button").performClick()

    composeTestRule.waitUntil(5000) {
      composeTestRule.onAllNodesWithText("Retry").fetchSemanticsNodes().isNotEmpty() ||
        aiViewModel.uiState.value.chatMessages.any { it.isError }
    }
    assertTrue(aiViewModel.uiState.value.chatMessages.any { it.isError && it.retryPrompt == "Explain recursion" })

    composeTestRule.onNodeWithTag("ai_chat_messages").performScrollToNode(hasTestTag("ai_chat_retry_button"))
    composeTestRule.onNodeWithTag("ai_chat_retry_button").assertIsDisplayed().performClick()
    composeTestRule.waitUntil(5000) {
      aiViewModel.uiState.value.chatMessages.any { !it.isError && it.text.contains("Explain recursion") }
    }
    assertTrue(
      aiViewModel.uiState.value.chatMessages.any {
        !it.isUser && !it.isError && it.text.contains("Answer from gemini-3.8-flash")
      }
    )
  }

  @Test
  fun `verify Dark Mode composables and white ProfileScreen render without crashing`() {
    val pbrainVm = PbrainViewModel()
    var activeIndex by mutableIntStateOf(0)
    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = true) {
        when (activeIndex) {
          0 -> HomeScreen(viewModel = pbrainVm, uiState = pbrainVm.uiState.value)
          1 -> LearnScreen(viewModel = pbrainVm, uiState = pbrainVm.uiState.value)
          2 -> AiStudioScreen(pbrainViewModel = pbrainVm, aiViewModel = aiViewModel)
          else -> ProfileScreen(viewModel = pbrainVm, uiState = pbrainVm.uiState.value)
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("hero_banner_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_mastery_card").performScrollTo().assertIsDisplayed()

    activeIndex = 1
    composeTestRule.waitForIdle()

    activeIndex = 2
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ai_tab_CHAT_AND_SEARCH").assertIsDisplayed()

    activeIndex = 3
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("profile_scroll_list").assertIsDisplayed()
  }

  @Test
  fun `verify default All Topics and Languages role handles Kannada Hindi Science and follow-ups`() {
    assertEquals(AiTutorRole.GENERAL_ASSISTANT, aiViewModel.uiState.value.selectedRole)
    assertTrue(AiTutorRole.GENERAL_ASSISTANT.systemInstruction.contains("Kannada"))
    assertTrue(AiTutorRole.GENERAL_ASSISTANT.systemInstruction.contains("Hindi"))
    assertTrue(AiTutorRole.GENERAL_ASSISTANT.systemInstruction.contains("mathematics", ignoreCase = true))

    val kannadaPrompt = "ಕನ್ನಡದಲ್ಲಿ ನ್ಯೂಟನ್ ಚಲನೆಯ ನಿಯಮಗಳನ್ನು ವಿವರಿಸಿ"
    aiViewModel.sendChatMessage(kannadaPrompt)
    assertEquals(AiTutorRole.GENERAL_ASSISTANT, fakeGateway.lastChatRole)
    assertEquals(kannadaPrompt, fakeGateway.lastPrompt)
    assertTrue(aiViewModel.uiState.value.chatMessages.last().text.contains(kannadaPrompt))

    val hindiFollowUp = "इसे सरल उदाहरण से समझाएं"
    aiViewModel.sendChatMessage(hindiFollowUp)
    assertEquals(3, fakeGateway.lastHistorySize)
    assertEquals(5, aiViewModel.uiState.value.chatMessages.size)
  }

  @Test
  fun `verify chat history new chat clear and copy workflow with persistence`() {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val store = AiChatHistoryStore(context)
    val persistentVm = AiStudioViewModel(
      aiGateway = fakeGateway,
      retryDelayFn = {},
      chatHistoryStore = store
    )
    val pbrainVm = PbrainViewModel()

    composeTestRule.setContent {
      AiStudioScreen(
        pbrainViewModel = pbrainVm,
        aiViewModel = persistentVm
      )
    }

    composeTestRule.onNodeWithTag("ai_chat_input").performTextInput("Explain photosynthesis")
    composeTestRule.onNodeWithTag("ai_send_button").performClick()
    composeTestRule.waitUntil(3000) {
      persistentVm.uiState.value.chatMessages.any { !it.isUser && it.text.contains("Explain photosynthesis") }
    }

    // Copy button renders on assistant response and works cleanly
    composeTestRule.onAllNodesWithTag("ai_copy_message_button").onFirst().performClick()
    composeTestRule.waitForIdle()

    // New chat archives current conversation to history and starts a fresh thread
    composeTestRule.onNodeWithTag("ai_new_chat_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(1, persistentVm.uiState.value.chatHistory.size)
    assertEquals("Explain photosynthesis", persistentVm.uiState.value.chatHistory.first().title)
    assertEquals(1, persistentVm.uiState.value.chatMessages.size)

    // Send a second conversation, open Chat History sheet, switch back to first thread
    composeTestRule.onNodeWithTag("ai_chat_input").performTextInput("Quadratic equation solver")
    composeTestRule.onNodeWithTag("ai_send_button").performClick()
    composeTestRule.waitUntil(3000) {
      persistentVm.uiState.value.chatMessages.any { !it.isUser && it.text.contains("Quadratic equation") }
    }
    composeTestRule.onNodeWithTag("ai_history_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("ai_history_sheet").assertIsDisplayed()

    val savedPhotosynthesisId = persistentVm.uiState.value.chatHistory.first {
      it.title.contains("Explain photosynthesis")
    }.id
    composeTestRule.onNodeWithTag("ai_history_item_$savedPhotosynthesisId").performClick()
    composeTestRule.waitForIdle()
    assertTrue(persistentVm.uiState.value.chatMessages.any { it.text.contains("Explain photosynthesis") })

    // Clear resets active thread
    composeTestRule.onNodeWithTag("ai_clear_chat_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(1, persistentVm.uiState.value.chatMessages.size)
  }

  @Test
  fun `verify AI Search displays multiple verified sources snippets links and unavailable error without fake URLs`() {
    val pbrainVm = PbrainViewModel()
    composeTestRule.setContent {
      AiStudioScreen(
        pbrainViewModel = pbrainVm,
        aiViewModel = aiViewModel
      )
    }

    // Test unavailable offline search shows clear error and no fake URLs
    fakeGateway.searchFailuresRemaining = 3
    composeTestRule.onNodeWithTag("search_grounding_toggle").performClick()
    composeTestRule.onNodeWithTag("ai_chat_input").performTextInput("Latest renewable energy stats")
    composeTestRule.onNodeWithTag("ai_send_button").performClick()
    composeTestRule.waitUntil(3000) {
      aiViewModel.uiState.value.chatMessages.any { it.isError }
    }
    val errMsg = aiViewModel.uiState.value.chatMessages.last()
    assertTrue(errMsg.isError)
    assertTrue(errMsg.sources.isEmpty())
    assertTrue(errMsg.text.contains("offline", ignoreCase = true))

    // Retry when search connectivity is restored -> renders multiple verified sources with descriptions and URLs
    composeTestRule.onNodeWithTag("ai_chat_messages").performScrollToNode(hasTestTag("ai_chat_retry_button"))
    composeTestRule.onNodeWithTag("ai_chat_retry_button").performClick()
    composeTestRule.waitUntil(3000) {
      composeTestRule.onAllNodesWithText("ISO C Working Group WG14").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("ai_chat_messages").performScrollToNode(hasText("ISO C Working Group WG14"))
    composeTestRule.onNodeWithText("ISO C Working Group WG14").assertIsDisplayed()
    composeTestRule.onNodeWithText("https://www.open-std.org/jtc1/sc22/wg14/").assertIsDisplayed()
    composeTestRule.onNodeWithText("Official C language standardization committee updates.").assertIsDisplayed()
  }
}
