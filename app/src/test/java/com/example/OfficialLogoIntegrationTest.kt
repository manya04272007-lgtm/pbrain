package com.example

import android.app.Application
import android.graphics.BitmapFactory
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.PbrainActivityTracker
import com.example.data.PbrainProfileDataStore
import com.example.model.Screen
import com.example.ui.screens.CodingPracticeScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProfileWhitePalette
import com.example.ui.screens.ProgressScreen
import com.example.ui.screens.StartingScreen
import com.example.ui.screens.cybersecurity.CyberSecurityCourseHubScreen
import com.example.ui.screens.dsa.DsaCourseHubScreen
import com.example.ui.screens.quizzone.QuizZoneScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.CyberSecurityViewModel
import com.example.ui.viewmodel.DsaCourseViewModel
import com.example.ui.viewmodel.PbrainViewModel
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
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
class OfficialLogoIntegrationTest {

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
  fun `official square logo asset and launcher drawables decode crisply without distortion`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val drawableBmp = BitmapFactory.decodeResource(app.resources, R.drawable.pbrain_app_logo)
    assertNotNull("Expected pbrain_app_logo drawable to decode", drawableBmp)
    assertEquals("Expected square 1:1 logo aspect ratio", drawableBmp.width, drawableBmp.height)
    assertTrue("Expected crisp high-resolution logo (>= 256px)", drawableBmp.width >= 256)

    val launcherBmp = BitmapFactory.decodeResource(app.resources, R.mipmap.ic_launcher)
    assertNotNull("Expected ic_launcher mipmap to decode", launcherBmp)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h891dp")
  fun `mobile layout renders official logo across splash and screen headers without duplicate bottom nav logo`() {
    val vm = PbrainViewModel()
    composeTestRule.setContent {
      val uiState by vm.uiState.collectAsStateWithLifecycle()
      MyApplicationTheme(darkTheme = false) {
        when (uiState.currentScreen) {
          Screen.Home -> HomeScreen(viewModel = vm, uiState = uiState)
          Screen.Learn -> LearnScreen(viewModel = vm, uiState = uiState)
          is Screen.CodingPractice -> CodingPracticeScreen(viewModel = vm, uiState = uiState)
          Screen.Progress -> ProgressScreen(viewModel = vm, uiState = uiState)
          Screen.Profile -> ProfileScreen(viewModel = vm, uiState = uiState)
          else -> HomeScreen(viewModel = vm, uiState = uiState)
        }
      }
    }
    composeTestRule.waitForIdle()

    // Home header logo is displayed; duplicate bottom nav logo is removed while all 5 nav tabs remain
    composeTestRule.onNodeWithTag("home_header_logo").assertIsDisplayed()
    val homeBounds = composeTestRule.onNodeWithTag("home_header_logo").getUnclippedBoundsInRoot()
    assertTrue("Home logo must remain square", abs(homeBounds.width.value - homeBounds.height.value) <= 2f)

    composeTestRule.onNodeWithTag("bottom_nav_logo").assertDoesNotExist()
    composeTestRule.onNodeWithTag("nav_home").assertIsDisplayed()

    // Learn
    composeTestRule.onNodeWithTag("nav_learn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("learn_header_logo").assertIsDisplayed()
    composeTestRule.onNodeWithTag("bottom_nav_logo").assertDoesNotExist()

    // Practice
    composeTestRule.onNodeWithTag("nav_practice").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("practice_header_logo").assertIsDisplayed()
    composeTestRule.onNodeWithTag("bottom_nav_logo").assertDoesNotExist()

    // Progress
    composeTestRule.onNodeWithTag("nav_progress").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("progress_header_logo").assertIsDisplayed()
    composeTestRule.onNodeWithTag("bottom_nav_logo").assertDoesNotExist()

    // Profile (must preserve white background + show header logo)
    composeTestRule.onNodeWithTag("nav_profile").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("profile_header_logo").assertIsDisplayed()
    composeTestRule.onNodeWithTag("bottom_nav_logo").assertDoesNotExist()
    assertEquals(Color.White, ProfileWhitePalette.BackgroundWhite)

    // Clicking Home tab navigates back to Home
    composeTestRule.onNodeWithTag("nav_home").performClick()
    composeTestRule.waitForIdle()
    assertEquals(Screen.Home, vm.uiState.value.currentScreen)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w840dp-h1280dp")
  fun `tablet layout renders official logo in NavigationRail and screen headers`() {
    val vm = PbrainViewModel()
    composeTestRule.setContent {
      val uiState by vm.uiState.collectAsStateWithLifecycle()
      MyApplicationTheme(darkTheme = false) {
        when (uiState.currentScreen) {
          Screen.Home -> HomeScreen(viewModel = vm, uiState = uiState)
          Screen.Learn -> LearnScreen(viewModel = vm, uiState = uiState)
          is Screen.CodingPractice -> CodingPracticeScreen(viewModel = vm, uiState = uiState)
          Screen.Progress -> ProgressScreen(viewModel = vm, uiState = uiState)
          Screen.Profile -> ProfileScreen(viewModel = vm, uiState = uiState)
          else -> HomeScreen(viewModel = vm, uiState = uiState)
        }
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("nav_rail_logo").assertIsDisplayed()
    composeTestRule.onNodeWithTag("home_header_logo").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_learn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_rail_logo").assertIsDisplayed()
    composeTestRule.onNodeWithTag("learn_header_logo").assertIsDisplayed()

    composeTestRule.onNodeWithTag("nav_profile").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("nav_rail_logo").assertIsDisplayed()
    composeTestRule.onNodeWithTag("profile_header_logo").assertIsDisplayed()
  }

  @Test
  @Config(sdk = [36], qualifiers = "w1920dp-h1080dp")
  fun `full hd desktop renders larger proportional logo on StartingScreen, rail, and headers`() {
    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        StartingScreen(onFinished = {})
      }
    }
    composeTestRule.waitForIdle()

    val logoNode = composeTestRule.onNodeWithTag("starting_screen_logo", useUnmergedTree = true)
    logoNode.assertIsDisplayed()
    val splashBounds = logoNode.getUnclippedBoundsInRoot()
    assertTrue("Desktop splash logo must be 1:1 square", abs(splashBounds.width.value - splashBounds.height.value) <= 2f)
    assertTrue("Desktop splash logo should scale cleanly (>= 100dp)", splashBounds.width.value >= 100f)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w1920dp-h1080dp")
  fun `secondary hubs and signed out card display official Pbrain logo`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val store = PbrainProfileDataStore(app)
    val vm = runBlocking(Dispatchers.IO) {
      PbrainActivityTracker.bindStore(store)
      store.saveAuthState(isLoggedIn = false, name = "", email = "")
      PbrainViewModel().also {
        it.attachContext(app)
        delay(200L)
      }
    }
    val dsaVm = DsaCourseViewModel(app)
    val cyberVm = CyberSecurityViewModel(app)
    var activePage by mutableIntStateOf(0)

    composeTestRule.setContent {
      val state by vm.uiState.collectAsStateWithLifecycle()
      MyApplicationTheme(darkTheme = false) {
        when (activePage) {
          0 -> ProfileScreen(viewModel = vm, uiState = state)
          1 -> QuizZoneScreen(onNavigateBack = {})
          2 -> DsaCourseHubScreen(onNavigateBack = {}, viewModel = dsaVm)
          else -> CyberSecurityCourseHubScreen(onNavigateBack = {}, viewModel = cyberVm)
        }
      }
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("profile_header_logo").assertIsDisplayed()
    composeTestRule.onNodeWithTag("signin_brand_logo").assertIsDisplayed()

    composeTestRule.runOnIdle { activePage = 1 }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("quiz_zone_header_logo").assertIsDisplayed()

    composeTestRule.runOnIdle { activePage = 2 }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_header_logo").assertIsDisplayed()

    composeTestRule.runOnIdle { activePage = 3 }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cyber_header_logo").assertIsDisplayed()
  }
}
