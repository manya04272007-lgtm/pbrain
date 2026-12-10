package com.example

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.height
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.quizzone.QuizZoneCategory
import com.example.model.CyberSecurityTab
import com.example.model.DsaTopicId
import com.example.model.Screen
import com.example.network.GeneratedPlotImage
import com.example.ui.components.MatplotlibPlotViewerDialog
import com.example.ui.screens.CodingPracticeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.LinuxTerminalSimulatorScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.cybersecurity.CyberSecurityCourseHubScreen
import com.example.ui.screens.dsa.DsaCourseHubScreen
import com.example.ui.screens.quizzone.QuizZoneScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CyberSecurityViewModel
import com.example.ui.viewmodel.DsaCourseViewModel
import com.example.ui.viewmodel.LinuxTerminalViewModel
import com.example.ui.viewmodel.PbrainViewModel
import java.io.ByteArrayOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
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
class FullHdResponsiveUpgradeTest {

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

  private fun createTestLandscapePlot(): GeneratedPlotImage {
    val bmp = Bitmap.createBitmap(1200, 750, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bmp)
    canvas.drawColor(AndroidColor.WHITE)
    val paint = Paint().apply {
      color = AndroidColor.rgb(37, 99, 235)
      strokeWidth = 8f
    }
    canvas.drawRect(80f, 80f, 1120f, 670f, paint)
    val baos = ByteArrayOutputStream()
    bmp.compress(Bitmap.CompressFormat.PNG, 100, baos)
    val b64 = android.util.Base64.encodeToString(baos.toByteArray(), android.util.Base64.NO_WRAP)
    return GeneratedPlotImage(
      id = "plot_fhd_test",
      index = 0,
      title = "Full HD Loss Curve",
      widthPx = 1200,
      heightPx = 750,
      pngBase64 = b64
    )
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h891dp")
  fun `mobile layout keeps bottom navigation bar and hides navigation rail`() {
    val vm = PbrainViewModel()
    composeTestRule.setContent {
      val uiState by vm.uiState.collectAsStateWithLifecycle()
      MyApplicationTheme(darkTheme = false) {
        HomeScreen(viewModel = vm, uiState = uiState)
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("pbrain_bottom_navigation").assertIsDisplayed()
    composeTestRule.onNodeWithTag("pbrain_navigation_rail").assertDoesNotExist()
    composeTestRule.onNodeWithTag("nav_home").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_learn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_practice").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_progress").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_profile").assertIsDisplayed()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w840dp-h1280dp")
  fun `tablet layout switches cleanly to NavigationRail`() {
    val vm = PbrainViewModel()
    composeTestRule.setContent {
      val uiState by vm.uiState.collectAsStateWithLifecycle()
      MyApplicationTheme(darkTheme = false) {
        HomeScreen(viewModel = vm, uiState = uiState)
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("pbrain_navigation_rail").assertIsDisplayed()
    composeTestRule.onNodeWithTag("pbrain_bottom_navigation").assertDoesNotExist()
    composeTestRule.onNodeWithTag("nav_home").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_learn").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_practice").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_progress").assertIsDisplayed()
    composeTestRule.onNodeWithTag("nav_profile").assertIsDisplayed()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w1366dp-h768dp")
  fun `laptop 1366x768 splits Linux Terminal side-by-side`() {
    val linuxVm = LinuxTerminalViewModel()
    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        LinuxTerminalSimulatorScreen(
          onNavigateBack = {},
          terminalViewModel = linuxVm
        )
      }
    }
    composeTestRule.waitForIdle()

    val missionBounds = composeTestRule.onNodeWithTag("linux_mission_card").getUnclippedBoundsInRoot()
    val terminalBounds = composeTestRule.onNodeWithTag("linux_terminal_viewport").getUnclippedBoundsInRoot()
    composeTestRule.onNodeWithTag("linux_command_input").assertIsDisplayed()

    assertTrue(
      "Expected mission card (${missionBounds.right}) left of terminal (${terminalBounds.left})",
      missionBounds.right.value <= terminalBounds.left.value + 8f
    )
  }

  @Test
  @Config(sdk = [36], qualifiers = "w1366dp-h768dp")
  fun `laptop 1366x768 fits MatplotlibPlotViewerDialog without vertical clipping`() {
    val plot = createTestLandscapePlot()
    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        MatplotlibPlotViewerDialog(
          plots = listOf(plot),
          initialIndex = 0,
          onDismiss = {}
        )
      }
    }
    composeTestRule.waitUntil(3000) {
      composeTestRule.onNodeWithTag("plot_viewer_image").let { node ->
        runCatching { node.assertIsDisplayed(); true }.getOrDefault(false)
      }
    }

    val canvasBounds = composeTestRule.onNodeWithTag("plot_viewer_canvas").getUnclippedBoundsInRoot()
    val imageBounds = composeTestRule.onNodeWithTag("plot_viewer_image").getUnclippedBoundsInRoot()
    assertTrue("Plot image height (${imageBounds.height}) must be > 150dp", imageBounds.height.value > 150f)
    assertTrue(
      "Plot image bottom (${imageBounds.bottom}) must stay within canvas bottom (${canvasBounds.bottom})",
      imageBounds.bottom.value <= canvasBounds.bottom.value + 4f
    )
  }

  @Test
  @Config(sdk = [36], qualifiers = "w1920dp-h1080dp")
  fun `full hd 1920x1080 HomeScreen works in light and dark themes with side-by-side hero and mastery`() {
    val vm = PbrainViewModel()
    composeTestRule.setContent {
      val uiState by vm.uiState.collectAsStateWithLifecycle()
      MyApplicationTheme(darkTheme = false) {
        HomeScreen(viewModel = vm, uiState = uiState)
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("pbrain_navigation_rail").assertIsDisplayed()
    val heroBounds = composeTestRule.onNodeWithTag("hero_banner_card").getUnclippedBoundsInRoot()
    val masteryBounds = composeTestRule.onNodeWithTag("home_mastery_card").getUnclippedBoundsInRoot()
    assertTrue(
      "Expected hero (${heroBounds.right}) left of mastery (${masteryBounds.left}) on 1920x1080",
      heroBounds.right.value <= masteryBounds.left.value + 8f
    )
  }

  @Test
  @Config(sdk = [36], qualifiers = "w1920dp-h1080dp")
  fun `full hd 1920x1080 HomeScreen dark mode preserves NavigationRail`() {
    val vm = PbrainViewModel()
    composeTestRule.setContent {
      val uiState by vm.uiState.collectAsStateWithLifecycle()
      MyApplicationTheme(darkTheme = true) {
        HomeScreen(viewModel = vm, uiState = uiState)
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("pbrain_navigation_rail").assertIsDisplayed()
    composeTestRule.onNodeWithTag("hero_banner_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_mastery_card").assertIsDisplayed()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w1920dp-h1080dp")
  fun `full hd 1920x1080 Learn Progress Profile and CodingPractice render rail and upgraded editor`() {
    val vm = PbrainViewModel()
    vm.navigateTo(Screen.Learn)
    composeTestRule.setContent {
      val uiState by vm.uiState.collectAsStateWithLifecycle()
      MyApplicationTheme(darkTheme = false) {
        when (uiState.currentScreen) {
          Screen.Learn -> LearnScreen(viewModel = vm, uiState = uiState)
          Screen.Progress -> ProgressScreen(viewModel = vm, uiState = uiState)
          Screen.Profile -> ProfileScreen(viewModel = vm, uiState = uiState)
          is Screen.CodingPractice -> CodingPracticeScreen(viewModel = vm, uiState = uiState)
          else -> HomeScreen(viewModel = vm, uiState = uiState)
        }
      }
    }
    composeTestRule.waitForIdle()

    // Learn
    composeTestRule.onNodeWithTag("pbrain_navigation_rail").assertIsDisplayed()
    composeTestRule.onNodeWithTag("learn_topics_list").assertIsDisplayed()
    val card1Bounds = composeTestRule.onNodeWithTag("topic_card_lang_c").getUnclippedBoundsInRoot()
    val card2Bounds = composeTestRule.onNodeWithTag("topic_card_lang_cpp").getUnclippedBoundsInRoot()
    assertTrue(
      "Expected multi-column topics on 1920x1080 (${card1Bounds.right} <= ${card2Bounds.left})",
      card1Bounds.right.value <= card2Bounds.left.value + 8f
    )

    // Progress
    composeTestRule.onNodeWithTag("nav_progress").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("pbrain_navigation_rail").assertIsDisplayed()
    composeTestRule.onNodeWithTag("progress_lazy_list").assertIsDisplayed()

    // Profile
    composeTestRule.onNodeWithTag("nav_profile").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("pbrain_navigation_rail").assertIsDisplayed()
    composeTestRule.onNodeWithTag("profile_screen_root").assertIsDisplayed()

    // CodingPractice with PbrainCodeEditorCard (Tab + Copy + code_editor_input)
    composeTestRule.onNodeWithTag("nav_practice").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("pbrain_navigation_rail").assertIsDisplayed()
    composeTestRule.onNodeWithTag("code_editor_input").assertIsDisplayed()
    composeTestRule.onNodeWithText("Tab").assertIsDisplayed()
    composeTestRule.onNodeWithText("Copy").assertIsDisplayed()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w1920dp-h1080dp")
  fun `full hd 1920x1080 DSA hub renders multi-column grid and split-pane practice editor`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val dsaVm = DsaCourseViewModel(app)
    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        DsaCourseHubScreen(onNavigateBack = {}, viewModel = dsaVm)
      }
    }
    composeTestRule.waitForIdle()

    val arraysBounds = composeTestRule
      .onNodeWithTag("dsa_topic_card_${DsaTopicId.ARRAYS.id}")
      .getUnclippedBoundsInRoot()
    val stringsBounds = composeTestRule
      .onNodeWithTag("dsa_topic_card_${DsaTopicId.STRINGS.id}")
      .getUnclippedBoundsInRoot()
    assertTrue(
      "Expected multi-column DSA grid on Full HD (${arraysBounds.right} <= ${stringsBounds.left})",
      arraysBounds.right.value <= stringsBounds.left.value + 8f
    )

    // Switch to Practice Zone -> split-pane editor + output panel
    composeTestRule.onNodeWithTag("dsa_tab_practice").performClick()
    composeTestRule.waitForIdle()
    val editorBounds = composeTestRule.onNodeWithTag("dsa_practice_code_editor").getUnclippedBoundsInRoot()
    val outputBounds = composeTestRule.onNodeWithTag("dsa_practice_output_card").getUnclippedBoundsInRoot()
    assertTrue(
      "Expected DSA editor (${editorBounds.right}) left of output/details pane (${outputBounds.left}) on Full HD",
      editorBounds.right.value <= outputBounds.left.value + 8f
    )
  }

  @Test
  @Config(sdk = [36], qualifiers = "w1920dp-h1080dp")
  fun `full hd 1920x1080 CyberSecurity Dashboard & Practice and QuizZone render expanded multi-column layouts`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val cyberVm = CyberSecurityViewModel(app)
    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        CyberSecurityCourseHubScreen(
          onNavigateBack = {},
          initialTab = CyberSecurityTab.DASHBOARD,
          viewModel = cyberVm
        )
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cyber_dashboard_list").assertIsDisplayed()

    composeTestRule.onNodeWithTag("cyber_tab_practice").performClick()
    composeTestRule.waitForIdle()
    val cyberEditor = composeTestRule.onNodeWithTag("cyber_codelab_code_editor").getUnclippedBoundsInRoot()
    val cyberPanel = composeTestRule.onNodeWithTag("cyber_codelab_explanation_card").getUnclippedBoundsInRoot()
    assertTrue(
      "Expected Cyber codelab editor (${cyberEditor.right}) left of explanation pane (${cyberPanel.left}) on Full HD",
      cyberEditor.right.value <= cyberPanel.left.value + 8f
    )
  }

  @Test
  @Config(sdk = [36], qualifiers = "w1920dp-h1080dp")
  fun `full hd 1920x1080 QuizZone uses 2-column category grid and PlotViewer fits Full HD cleanly`() {
    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        QuizZoneScreen(onNavigateBack = {})
      }
    }
    composeTestRule.waitForIdle()

    val firstCat = QuizZoneCategory.entries[0]
    val secondCat = QuizZoneCategory.entries[1]
    val b1 = composeTestRule.onNodeWithTag("quiz_zone_category_card_${firstCat.id}").getUnclippedBoundsInRoot()
    val b2 = composeTestRule.onNodeWithTag("quiz_zone_category_card_${secondCat.id}").getUnclippedBoundsInRoot()
    assertTrue(
      "Expected 2-column QuizZone grid on Full HD (${b1.right} <= ${b2.left})",
      b1.right.value <= b2.left.value + 8f
    )
  }

  @Test
  @Config(sdk = [36], qualifiers = "w1920dp-h1080dp")
  fun `full hd 1920x1080 MatplotlibPlotViewerDialog fits landscape plot without clipping`() {
    val plot = createTestLandscapePlot()
    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        MatplotlibPlotViewerDialog(
          plots = listOf(plot),
          initialIndex = 0,
          onDismiss = {}
        )
      }
    }
    composeTestRule.waitUntil(3000) {
      composeTestRule.onNodeWithTag("plot_viewer_image").let { node ->
        runCatching { node.assertIsDisplayed(); true }.getOrDefault(false)
      }
    }

    val canvasBounds = composeTestRule.onNodeWithTag("plot_viewer_canvas").getUnclippedBoundsInRoot()
    val imageBounds = composeTestRule.onNodeWithTag("plot_viewer_image").getUnclippedBoundsInRoot()
    assertTrue("Plot image height (${imageBounds.height}) must be > 300dp on Full HD", imageBounds.height.value > 300f)
    assertTrue(
      "Plot image bottom (${imageBounds.bottom}) must fit within canvas (${canvasBounds.bottom})",
      imageBounds.bottom.value <= canvasBounds.bottom.value + 4f
    )
  }
}
