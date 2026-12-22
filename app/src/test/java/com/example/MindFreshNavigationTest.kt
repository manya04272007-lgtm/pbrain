package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.model.MindFreshCategory
import com.example.model.MindFreshTab
import com.example.ui.screens.MindFreshScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.MindFreshViewMode
import com.example.ui.viewmodel.MindFreshViewModel
import com.example.ui.viewmodel.PbrainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class MindFreshNavigationTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private fun createViewModel(): MindFreshViewModel {
    val app = ApplicationProvider.getApplicationContext<Application>()
    return MindFreshViewModel(
      application = app,
      dataStore = null,
      enableAutoTimer = false,
      cacheRepository = null
    )
  }

  @Test
  fun `all 15 categories open independently and return cleanly to hub`() {
    val mfVm = createViewModel()
    assertEquals(15, MindFreshCategory.entries.size)

    MindFreshCategory.entries.forEach { cat ->
      mfVm.openCategory(cat)
      composeTestRule.waitForIdle()
      assertEquals(MindFreshViewMode.CATEGORY_LOBBY, mfVm.uiState.value.viewMode)
      assertEquals(cat, mfVm.uiState.value.selectedCategory)

      mfVm.openHub()
      assertEquals(MindFreshViewMode.CATEGORY_HUB, mfVm.uiState.value.viewMode)
    }
  }

  @Test
  fun `standalone mini games route to dedicated viewModes and reopen cleanly after hub`() {
    val mfVm = createViewModel()

    mfVm.applyHomeTabLink(MindFreshTab.MEMORY_GAME)
    assertEquals(MindFreshViewMode.MEMORY_GAME, mfVm.uiState.value.viewMode)
    mfVm.openHub()
    assertEquals(MindFreshViewMode.CATEGORY_HUB, mfVm.uiState.value.viewMode)

    // Re-opening the same Home tab after openHub must work again
    mfVm.applyHomeTabLink(MindFreshTab.MEMORY_GAME)
    assertEquals(MindFreshViewMode.MEMORY_GAME, mfVm.uiState.value.viewMode)
    mfVm.openHub()

    mfVm.applyHomeTabLink(MindFreshTab.LOGIC_PUZZLES)
    assertEquals(MindFreshViewMode.CATEGORY_LOBBY, mfVm.uiState.value.viewMode)
    assertEquals(MindFreshCategory.LOGIC_PUZZLES, mfVm.uiState.value.selectedCategory)
    mfVm.openHub()

    mfVm.applyHomeTabLink(MindFreshTab.CODING_RIDDLES)
    assertEquals(MindFreshViewMode.CATEGORY_LOBBY, mfVm.uiState.value.viewMode)
    assertEquals(MindFreshCategory.CODING_LOGIC_PUZZLES, mfVm.uiState.value.selectedCategory)
    mfVm.openHub()

    mfVm.applyHomeTabLink(MindFreshTab.PROGRAMMING_MEMES)
    assertEquals(MindFreshViewMode.PROGRAMMING_MEMES, mfVm.uiState.value.viewMode)
    mfVm.openHub()

    mfVm.openMissingWordsGame()
    assertEquals(MindFreshViewMode.FIND_MISSING_WORDS, mfVm.uiState.value.viewMode)
    mfVm.openHub()
    assertEquals(MindFreshViewMode.CATEGORY_HUB, mfVm.uiState.value.viewMode)
  }

  @Test
  fun `logic puzzles opens isolated screen without 15 category dashboard and back returns to hub`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val pbrainVm = PbrainViewModel()
    pbrainVm.attachContext(app)
    val mfVm = createViewModel()

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        MindFreshScreen(
          viewModel = pbrainVm,
          uiState = pbrainVm.uiState.value,
          mindFreshViewModel = mfVm
        )
      }
    }

    composeTestRule.onNodeWithTag("mind_fresh_top_bar_title").assertTextEquals("Mind Fresh Zone")
    assertTrue(composeTestRule.onAllNodesWithText("All 15 Mind Fresh Categories").fetchSemanticsNodes().isNotEmpty())

    mfVm.openCategory(MindFreshCategory.LOGIC_PUZZLES)
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("mind_fresh_top_bar_title").assertTextEquals("Logic Puzzles")
    assertTrue(composeTestRule.onAllNodesWithText("All 15 Mind Fresh Categories").fetchSemanticsNodes().isEmpty())
    composeTestRule.onNodeWithTag("mindfresh_lobby_card").assertIsDisplayed()

    composeTestRule.onNodeWithTag("mind_fresh_back_button").performClick()
    composeTestRule.waitForIdle()

    assertEquals(MindFreshViewMode.CATEGORY_HUB, mfVm.uiState.value.viewMode)
    composeTestRule.onNodeWithTag("mind_fresh_top_bar_title").assertTextEquals("Mind Fresh Zone")
    assertTrue(composeTestRule.onAllNodesWithText("All 15 Mind Fresh Categories").fetchSemanticsNodes().isNotEmpty())
  }

  @Test
  fun `memory game opens standalone without category dashboard or mcq lobby and clears tab on back`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val pbrainVm = PbrainViewModel()
    pbrainVm.attachContext(app)
    pbrainVm.selectMindFreshTab(MindFreshTab.MEMORY_GAME)
    val mfVm = createViewModel()

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        MindFreshScreen(
          viewModel = pbrainVm,
          uiState = pbrainVm.uiState.value,
          mindFreshViewModel = mfVm
        )
      }
    }

    composeTestRule.waitForIdle()
    assertEquals(MindFreshViewMode.MEMORY_GAME, mfVm.uiState.value.viewMode)
    composeTestRule.onNodeWithTag("mind_fresh_top_bar_title").assertTextEquals("Picture Memory Game")
    composeTestRule.onNodeWithTag("memory_match_game_card").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithText("All 15 Mind Fresh Categories").fetchSemanticsNodes().isEmpty())
    assertTrue(composeTestRule.onAllNodesWithText("Select Difficulty Level").fetchSemanticsNodes().isEmpty())

    composeTestRule.onNodeWithTag("mind_fresh_back_button").performClick()
    composeTestRule.waitForIdle()

    assertEquals(MindFreshViewMode.CATEGORY_HUB, mfVm.uiState.value.viewMode)
    assertEquals(null, pbrainVm.uiState.value.activeMindFreshTab)
    composeTestRule.onNodeWithTag("mind_fresh_top_bar_title").assertTextEquals("Mind Fresh Zone")
  }

  @Test
  fun `memory challenges lobby does not stack full memory grid and links to standalone memory game`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val pbrainVm = PbrainViewModel()
    pbrainVm.attachContext(app)
    val mfVm = createViewModel()

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        MindFreshScreen(
          viewModel = pbrainVm,
          uiState = pbrainVm.uiState.value,
          mindFreshViewModel = mfVm
        )
      }
    }

    mfVm.openCategory(MindFreshCategory.MEMORY_CHALLENGES)
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("mind_fresh_top_bar_title").assertTextEquals("Memory Challenges")
    composeTestRule.onNodeWithTag("mindfresh_lobby_card").assertIsDisplayed()
    assertTrue(composeTestRule.onAllNodesWithText("All 15 Mind Fresh Categories").fetchSemanticsNodes().isEmpty())
    assertEquals(0, composeTestRule.onAllNodesWithText("Picture Match").fetchSemanticsNodes().size)
    composeTestRule.onNodeWithTag("memory_lobby_open_game_btn").assertIsDisplayed().performClick()
    composeTestRule.waitForIdle()

    assertEquals(MindFreshViewMode.MEMORY_GAME, mfVm.uiState.value.viewMode)
    composeTestRule.onNodeWithTag("mind_fresh_top_bar_title").assertTextEquals("Picture Memory Game")
    composeTestRule.onNodeWithTag("memory_match_game_card").assertIsDisplayed()
  }

  @Test
  fun `dev memes opens isolated screen without 15 category dashboard`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val pbrainVm = PbrainViewModel()
    pbrainVm.attachContext(app)
    val mfVm = createViewModel()

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        MindFreshScreen(
          viewModel = pbrainVm,
          uiState = pbrainVm.uiState.value,
          mindFreshViewModel = mfVm
        )
      }
    }

    mfVm.openProgrammingMemes()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("mind_fresh_top_bar_title").assertTextEquals("Dev Memes")
    assertTrue(composeTestRule.onAllNodesWithText("All 15 Mind Fresh Categories").fetchSemanticsNodes().isEmpty())
  }
}
