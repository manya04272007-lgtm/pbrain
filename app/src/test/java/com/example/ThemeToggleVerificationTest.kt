package com.example

import android.app.Application
import android.content.res.Configuration
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.PbrainActivityTracker
import com.example.data.PbrainProfileDataStore
import com.example.model.PbrainThemeMode
import com.example.model.Screen
import com.example.ui.screens.CodingPracticeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProfileWhitePalette
import com.example.ui.screens.ProgressScreen
import com.example.ui.theme.MyApplicationTheme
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
class ThemeToggleVerificationTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private val testDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
    PbrainActivityTracker.resetInMemoryForTest()
  }

  @After
  fun tearDown() {
    PbrainActivityTracker.resetInMemoryForTest()
    Dispatchers.resetMain()
  }

  @Test
  fun `home header toggle cycles System Light Dark and persists across restart`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val store = PbrainProfileDataStore(app)
    val vm = runBlocking(Dispatchers.IO) {
      PbrainActivityTracker.bindStore(store)
      store.saveThemeMode(PbrainThemeMode.SYSTEM)
      PbrainViewModel().also {
        it.attachContext(app)
        delay(200L)
      }
    }

    assertEquals(PbrainThemeMode.SYSTEM, vm.uiState.value.themeMode)

    composeTestRule.setContent {
      val state by vm.uiState.collectAsStateWithLifecycle()
      val isDark = when (state.themeMode) {
        PbrainThemeMode.DARK -> true
        PbrainThemeMode.LIGHT -> false
        PbrainThemeMode.SYSTEM -> isSystemInDarkTheme()
      }
      MyApplicationTheme(darkTheme = isDark) {
        HomeScreen(viewModel = vm, uiState = state)
      }
    }
    composeTestRule.waitForIdle()

    // SYSTEM -> LIGHT
    composeTestRule.onNodeWithTag("home_theme_toggle_button").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    assertEquals(PbrainThemeMode.LIGHT, vm.uiState.value.themeMode)

    // LIGHT -> DARK
    composeTestRule.onNodeWithTag("home_theme_toggle_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(PbrainThemeMode.DARK, vm.uiState.value.themeMode)

    // Verify persistence in DataStore across fresh ViewModel instance
    val restoredVm = runBlocking(Dispatchers.IO) {
      delay(200L)
      PbrainViewModel().also {
        it.attachContext(app)
        delay(250L)
      }
    }
    assertEquals(PbrainThemeMode.DARK, restoredVm.uiState.value.themeMode)

    // DARK -> SYSTEM
    composeTestRule.onNodeWithTag("home_theme_toggle_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(PbrainThemeMode.SYSTEM, vm.uiState.value.themeMode)
  }

  @Test
  fun `home shortcuts and profile theme controls stay synchronized while Profile stays white`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val store = PbrainProfileDataStore(app)
    val vm = runBlocking(Dispatchers.IO) {
      PbrainActivityTracker.bindStore(store)
      store.saveAuthState(isLoggedIn = true, name = "Pbrain Developer", email = "")
      store.saveThemeMode(PbrainThemeMode.LIGHT)
      PbrainViewModel().also {
        it.attachContext(app)
        delay(200L)
      }
    }

    var observedSchemeBg: Color = Color.Unspecified
    composeTestRule.setContent {
      val state by vm.uiState.collectAsStateWithLifecycle()
      val isDark = when (state.themeMode) {
        PbrainThemeMode.DARK -> true
        PbrainThemeMode.LIGHT -> false
        PbrainThemeMode.SYSTEM -> isSystemInDarkTheme()
      }
      MyApplicationTheme(darkTheme = isDark) {
        observedSchemeBg = MaterialTheme.colorScheme.background
        when (state.currentScreen) {
          Screen.Profile -> ProfileScreen(viewModel = vm, uiState = state)
          else -> HomeScreen(viewModel = vm, uiState = state)
        }
      }
    }
    composeTestRule.waitForIdle()

    // Home renders 4 quick shortcuts
    composeTestRule.onNodeWithTag("home_shortcut_learn").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_shortcut_practice").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_shortcut_progress").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_shortcut_dsa").performScrollTo().assertIsDisplayed()
    assertTrue("Expected bright background in Light mode", observedSchemeBg.luminance() > 0.5f)

    // Navigate to Profile via fixed bottom bar & pick Dark mode from Profile settings
    composeTestRule.onNodeWithTag("nav_profile").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("profile_scroll_list")
      .performScrollToNode(hasTestTag("theme_settings_card"))
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("theme_option_DARK").performClick()
    composeTestRule.waitForIdle()

    assertEquals(PbrainThemeMode.DARK, vm.uiState.value.themeMode)
    assertTrue("Expected dark MaterialTheme background in Dark mode", observedSchemeBg.luminance() < 0.5f)
    assertEquals(Color.White, ProfileWhitePalette.BackgroundWhite)
    composeTestRule.onNodeWithTag("profile_screen_root").assertIsDisplayed()
  }

  @Test
  @Config(sdk = [36], qualifiers = "night")
  fun `system mode follows OS night configuration while Light overrides it`() {
    val vm = PbrainViewModel()
    val app = ApplicationProvider.getApplicationContext<Application>()
    assertEquals(
      Configuration.UI_MODE_NIGHT_YES,
      app.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
    )

    var resolvedDark = false
    composeTestRule.setContent {
      val state by vm.uiState.collectAsStateWithLifecycle()
      val isDark = when (state.themeMode) {
        PbrainThemeMode.DARK -> true
        PbrainThemeMode.LIGHT -> false
        PbrainThemeMode.SYSTEM -> isSystemInDarkTheme()
      }
      MyApplicationTheme(darkTheme = isDark) {
        resolvedDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
        HomeScreen(viewModel = vm, uiState = state)
      }
    }
    composeTestRule.waitForIdle()
    assertTrue("Expected SYSTEM mode to resolve dark on night configuration", resolvedDark)

    vm.setThemeMode(PbrainThemeMode.LIGHT)
    composeTestRule.waitForIdle()
    assertFalse("Expected LIGHT mode to override night configuration", resolvedDark)
  }

  @Test
  fun `learn practice and progress screens upgrade UI and adapt between light and dark modes`() {
    val vm = PbrainViewModel()
    vm.navigateTo(Screen.Learn)

    var themeBgLuminance = 1f
    composeTestRule.setContent {
      val state by vm.uiState.collectAsStateWithLifecycle()
      val isDark = when (state.themeMode) {
        PbrainThemeMode.DARK -> true
        PbrainThemeMode.LIGHT -> false
        PbrainThemeMode.SYSTEM -> isSystemInDarkTheme()
      }
      MyApplicationTheme(darkTheme = isDark) {
        themeBgLuminance = MaterialTheme.colorScheme.background.luminance()
        when (state.currentScreen) {
          Screen.Learn -> LearnScreen(viewModel = vm, uiState = state)
          is Screen.CodingPractice -> CodingPracticeScreen(viewModel = vm, uiState = state)
          Screen.Progress -> ProgressScreen(viewModel = vm, uiState = state)
          else -> HomeScreen(viewModel = vm, uiState = state)
        }
      }
    }
    composeTestRule.waitForIdle()

    // Learn Screen: overview + Basic/Intermediate/Advanced filters
    vm.setThemeMode(PbrainThemeMode.LIGHT)
    composeTestRule.waitForIdle()
    assertTrue(themeBgLuminance > 0.5f)
    composeTestRule.onNodeWithTag("learn_overview_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("learn_tier_basic").assertIsDisplayed()
    composeTestRule.onNodeWithTag("learn_tier_intermediate").assertIsDisplayed()
    composeTestRule.onNodeWithTag("learn_tier_advanced").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("learn_topics_list")
      .performScrollToNode(hasTestTag("topic_card_machine_learning"))
    composeTestRule.onNodeWithTag("topic_card_machine_learning").assertIsDisplayed()

    // Switch to Dark Mode on Learn
    vm.setThemeMode(PbrainThemeMode.DARK)
    composeTestRule.waitForIdle()
    assertTrue(themeBgLuminance < 0.5f)

    // Practice Screen: Run + Reset buttons work cleanly in Dark Mode
    vm.navigateTo(Screen.CodingPractice())
    composeTestRule.waitForIdle()
    val originalCode = vm.uiState.value.practiceCodeInput
    composeTestRule.onNodeWithTag("practice_lazy_list")
      .performScrollToNode(hasTestTag("code_editor_input"))
    composeTestRule.onNodeWithTag("code_editor_input").performTextReplacement("// edited code")
    composeTestRule.waitForIdle()
    assertEquals("// edited code", vm.uiState.value.practiceCodeInput)
    composeTestRule.onNodeWithTag("practice_lazy_list")
      .performScrollToNode(hasTestTag("run_code_button"))
    composeTestRule.onNodeWithTag("run_code_button").assertIsDisplayed()
    composeTestRule.onNodeWithTag("reset_code_button").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()
    assertEquals(originalCode, vm.uiState.value.practiceCodeInput)

    // Progress Screen: charts, achievements, history in Dark Mode and Light Mode
    vm.navigateTo(Screen.Progress)
    composeTestRule.waitForIdle()
    assertTrue(themeBgLuminance < 0.5f)
    composeTestRule.onNodeWithTag("progress_mastery_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("progress_lazy_list")
      .performScrollToNode(hasTestTag("progress_charts_card"))
    composeTestRule.onNodeWithTag("progress_charts_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("progress_lazy_list")
      .performScrollToNode(hasTestTag("progress_achievements_card"))
    composeTestRule.onNodeWithTag("progress_achievements_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("progress_lazy_list")
      .performScrollToNode(hasTestTag("progress_activity_history_card"))
    composeTestRule.onNodeWithTag("progress_activity_history_card").assertIsDisplayed()

    vm.setThemeMode(PbrainThemeMode.LIGHT)
    composeTestRule.waitForIdle()
    assertTrue(themeBgLuminance > 0.5f)
    composeTestRule.onNodeWithTag("progress_activity_history_card").assertIsDisplayed()
    composeTestRule.onNodeWithText("Recent Activity History").assertIsDisplayed()
  }
}
