package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.ai.AiChatbotModel
import com.example.ai.AiChatMessage
import com.example.ai.AiGateway
import com.example.ai.AiStudioTab
import com.example.ai.AiTutorRole
import com.example.ai.GroundedAiResult
import com.example.ai.LiveVoiceHandle
import com.example.ai.ThreeDExplanationLang
import com.example.ai.ThreeDLearningCatalog
import com.example.ai.ThreeDSceneId
import com.example.model.Screen
import com.example.ui.screens.AiStudioScreen
import com.example.ui.screens.HomeScreen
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
@Config(sdk = [36], qualifiers = "w412dp-h915dp")
class ThreeDLearningFeatureTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private val testDispatcher = UnconfinedTestDispatcher()

  private class FakeAiGateway : AiGateway {
    var lastPrompt: String? = null

    override fun streamChatReply(
      model: AiChatbotModel,
      role: AiTutorRole,
      history: List<AiChatMessage>,
      userPrompt: String
    ): Flow<String> = flow {
      lastPrompt = userPrompt
      emit("Explaining: $userPrompt")
    }

    override suspend fun generateWithSearchGrounding(
      role: AiTutorRole,
      history: List<AiChatMessage>,
      userPrompt: String
    ): GroundedAiResult = GroundedAiResult("Grounded: $userPrompt", emptyList(), null, emptyList())

    override suspend fun transcribeAudio(audioBytes: ByteArray, mimeType: String): String = ""

    override suspend fun startLiveVoiceConversation(role: AiTutorRole): LiveVoiceHandle {
      return object : LiveVoiceHandle {
        override suspend fun sendTextPrompt(text: String) {}
        override suspend fun stop() {}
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
  fun `verify all six Three_js scenes and vendor assets are bundled offline with EN and KN content`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val assets = context.assets

    val requiredCoreAssets = listOf(
      "threejs/index.html",
      "threejs/engine.js",
      "threejs/scene_utils.js",
      "threejs/vendor/three.module.min.js",
      "threejs/vendor/three.core.min.js",
      "threejs/vendor/OrbitControls.js",
      "threejs/vendor/RoomEnvironment.js"
    )
    requiredCoreAssets.forEach { path ->
      val content = assets.open(path).bufferedReader().use { it.readText() }
      assertTrue("Asset $path should be non-empty", content.isNotBlank())
      if (!path.startsWith("threejs/vendor/")) {
        assertFalse("Offline asset $path must not fetch external CDNs", content.contains("https://cdn"))
        assertFalse("Offline asset $path must not reference unpkg", content.contains("unpkg.com"))
      }
      if (path == "threejs/index.html") {
        assertTrue("dock-container must include btn-fullscreen", content.contains("id=\"btn-fullscreen\""))
      }
      if (path == "threejs/engine.js") {
        assertTrue("engine.js must wire btn-fullscreen to requestFullscreen", content.contains("btn-fullscreen") && content.contains("requestFullscreen"))
      }
    }

    val expectedIds = listOf(
      ThreeDSceneId.COMPUTER_LAB,
      ThreeDSceneId.PROGRAMMING_VIZ,
      ThreeDSceneId.AI_ML,
      ThreeDSceneId.CYBER_SECURITY,
      ThreeDSceneId.NETWORKING,
      ThreeDSceneId.DSA_VIZ
    )
    assertEquals(expectedIds, ThreeDLearningCatalog.scenes.map { it.id })

    ThreeDLearningCatalog.scenes.forEach { spec ->
      assertTrue(spec.titleEn.isNotBlank())
      assertTrue(spec.titleKn.isNotBlank())
      assertTrue(spec.shortDescEn.isNotBlank())
      assertTrue(spec.shortDescKn.isNotBlank())
      assertTrue(spec.simpleExplanationEn.isNotBlank())
      assertTrue(spec.simpleExplanationKn.isNotBlank())
      assertTrue("Expected >= 3 EN takeaways for ${spec.id}", spec.takeawaysEn.size >= 3)
      assertTrue("Expected >= 3 KN takeaways for ${spec.id}", spec.takeawaysKn.size >= 3)
      assertTrue("Expected >= 3 camera presets for ${spec.id}", spec.cameraPresets.size >= 3)
      assertTrue("Expected >= 1 interactive action for ${spec.id}", spec.interactiveActions.isNotEmpty())

      val sceneJs = assets.open("threejs/scenes/${spec.id.jsKey}.js").bufferedReader().use { it.readText() }
      assertTrue("Scene JS for ${spec.id} must export createScene", sceneJs.contains("export function createScene"))
    }
  }

  @Test
  fun `verify 3D Learning Lab lazy-loads WebView only on launch and exposes camera controls`() {
    val pbrainVm = PbrainViewModel()
    composeTestRule.setContent {
      AiStudioScreen(
        pbrainViewModel = pbrainVm,
        initialTab = AiStudioTab.LEARNING_3D,
        aiViewModel = aiViewModel
      )
    }
    composeTestRule.waitForIdle()

    // Existing AI Chat & Search tab remains alongside 3D Learning Lab tab
    composeTestRule.onNodeWithTag("ai_tab_CHAT_AND_SEARCH").assertIsDisplayed()
    composeTestRule.onNodeWithTag("ai_tab_LEARNING_3D").assertIsDisplayed()

    // Lazy loading: WebView must NOT be created while viewing the 6-topic hub
    composeTestRule.onNodeWithTag("three_d_hub_root").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithTag("three_d_webview").fetchSemanticsNodes().isEmpty())

    // All 6 scene cards exist in the hub
    ThreeDLearningCatalog.scenes.forEach { spec ->
      composeTestRule.onNodeWithTag("three_d_hub_list")
        .performScrollToNode(hasTestTag("three_d_card_${spec.id.jsKey}"))
      composeTestRule.onNodeWithTag("three_d_card_${spec.id.jsKey}").assertIsDisplayed()
    }

    // Launch 3D Computer Lab -> WebView + interactive controls mount
    composeTestRule.onNodeWithTag("three_d_hub_list")
      .performScrollToNode(hasTestTag("three_d_launch_computer_lab"))
    composeTestRule.onNodeWithTag("three_d_launch_computer_lab").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("three_d_viewer_root").assertIsDisplayed()
    composeTestRule.onNodeWithTag("three_d_webview").assertExists()
    composeTestRule.onNodeWithTag("three_d_ctrl_rotate").assertIsDisplayed().performClick()
    composeTestRule.onNodeWithTag("three_d_ctrl_zoom_in").assertIsDisplayed().performClick()
    composeTestRule.onNodeWithTag("three_d_ctrl_zoom_out").assertIsDisplayed().performClick()
    composeTestRule.onNodeWithTag("three_d_ctrl_reset").assertIsDisplayed().performClick()
    composeTestRule.onNodeWithTag("three_d_preset_0").assertIsDisplayed().performClick()
    composeTestRule.onNodeWithTag("three_d_action_toggle_exploded").assertIsDisplayed().performClick()

    // Navigate back to hub -> WebView dismounts cleanly
    composeTestRule.onNodeWithTag("three_d_viewer_back_button").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("three_d_hub_root").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithTag("three_d_webview").fetchSemanticsNodes().isEmpty())
  }

  @Test
  fun `verify English and Kannada explanations toggle dynamically across all 3D scenes`() {
    val pbrainVm = PbrainViewModel()
    composeTestRule.setContent {
      AiStudioScreen(
        pbrainViewModel = pbrainVm,
        initialTab = AiStudioTab.LEARNING_3D,
        aiViewModel = aiViewModel
      )
    }
    composeTestRule.waitForIdle()

    // Toggle hub to Kannada
    composeTestRule.onNodeWithTag("three_d_lang_kn").performClick()
    composeTestRule.waitForIdle()
    assertEquals(ThreeDExplanationLang.KANNADA, aiViewModel.uiState.value.selected3DLang)
    composeTestRule.onNodeWithText("3D ಕಂಪ್ಯೂಟರ್ ಲ್ಯಾಬ್").assertIsDisplayed()

    // Launch AI & Machine Learning scene in Kannada
    composeTestRule.onNodeWithTag("three_d_hub_list")
      .performScrollToNode(hasTestTag("three_d_launch_ai_ml"))
    composeTestRule.onNodeWithTag("three_d_launch_ai_ml").performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("three_d_explanation_text")
      .assertTextContains("ನ್ಯೂರಲ್ ನೆಟ್‌ವರ್ಕ್", substring = true)
    composeTestRule.onNodeWithTag("three_d_action_toggle_backprop")
      .assertTextContains("ಬ್ಯಾಕ್‌ಪ್ರೊಪ್", substring = true)

    // Switch scenes and toggle back to English
    ThreeDLearningCatalog.scenes.forEach { spec ->
      composeTestRule.onNodeWithTag("three_d_switch_${spec.id.jsKey}").performScrollTo().performClick()
      composeTestRule.waitForIdle()
      assertEquals(spec.id, aiViewModel.uiState.value.selected3DScene)
    }

    composeTestRule.onNodeWithTag("three_d_lang_en").performClick()
    composeTestRule.waitForIdle()
    assertEquals(ThreeDExplanationLang.ENGLISH, aiViewModel.uiState.value.selected3DLang)
    composeTestRule.onNodeWithTag("three_d_explanation_text")
      .assertTextContains("Binary Search Tree", substring = true)
  }

  @Test
  fun `verify HomeScreen 3D Labs launcher and Ask Pbrain AI Tutor handoff preserve existing flows`() {
    val pbrainVm = PbrainViewModel()
    composeTestRule.setContent {
      HomeScreen(
        viewModel = pbrainVm,
        uiState = pbrainVm.uiState.value
      )
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("home_header_logo").assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_ai_chat_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_ai_search_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_ai_3d_labs_button").performScrollTo().performClick()

    val navigated = pbrainVm.uiState.value.currentScreen as? Screen.AiStudio
    assertEquals(AiStudioTab.LEARNING_3D, navigated?.initialTab)
  }

  @Test
  fun `verify Ask AI Tutor button inside 3D Cyber Security switches to Chat and sends prompt`() {
    val pbrainVm = PbrainViewModel()
    composeTestRule.setContent {
      AiStudioScreen(
        pbrainViewModel = pbrainVm,
        initialTab = AiStudioTab.LEARNING_3D,
        initial3DScene = ThreeDSceneId.CYBER_SECURITY,
        aiViewModel = aiViewModel
      )
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("three_d_viewer_root").assertIsDisplayed()
    composeTestRule.onNodeWithTag("three_d_ask_ai_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    assertEquals(AiStudioTab.CHAT_AND_SEARCH, aiViewModel.uiState.value.activeTab)
    assertTrue(fakeGateway.lastPrompt?.contains("3D Cyber Security") == true)
    composeTestRule.onNodeWithTag("ai_chat_input").assertIsDisplayed()
  }
}
