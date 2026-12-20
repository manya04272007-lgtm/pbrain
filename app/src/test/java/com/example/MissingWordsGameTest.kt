package com.example

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.mindfresh.GridCoord
import com.example.data.mindfresh.MissingWordsDifficulty
import com.example.data.mindfresh.MissingWordsGameEngine
import com.example.data.mindfresh.MissingWordsProgress
import com.example.data.mindfresh.MissingWordsStore
import com.example.data.mindfresh.MissingWordsSubject
import com.example.data.mindfresh.MissingWordsWordBank
import com.example.data.mindfresh.WordDirection
import com.example.ui.screens.mindfresh.MissingWordsGameScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.FeedbackTone
import com.example.ui.viewmodel.MissingWordsScreenMode
import com.example.ui.viewmodel.MissingWordsViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xhdpi")
class MissingWordsGameTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun wordBank_has208GloballyUniqueWordsAndSentencesAcross13SubjectsAnd4Tiers() {
    val entries = MissingWordsWordBank.allEntries
    assertEquals(208, entries.size)
    assertEquals(52, MissingWordsWordBank.levels.size)
    assertEquals(13, MissingWordsSubject.entries.size)
    assertEquals(4, MissingWordsDifficulty.entries.size)

    val uniqueWords = entries.map { it.missingWord.uppercase() }.toSet()
    val uniqueSentences = entries.map { it.sentenceWithBlank.trim().lowercase() }.toSet()
    assertEquals("All 208 missing words must be unique", 208, uniqueWords.size)
    assertEquals("All 208 sentences must be unique", 208, uniqueSentences.size)
  }

  @Test
  fun gameEngine_buildsAll52BoardsWithHorizontalVerticalAndDiagonalPlacements() {
    val seenDirections = mutableSetOf<WordDirection>()

    MissingWordsWordBank.levels.forEach { level ->
      val board = MissingWordsGameEngine.buildBoard(level)
      assertEquals(4, board.placedWords.size)
      board.placedWords.forEach { placed ->
        seenDirections.add(placed.direction)
        val extracted = MissingWordsGameEngine.selectedString(board, placed.coords)
        assertEquals(
          "Level ${level.levelNumber} word mismatch",
          placed.entry.missingWord.uppercase(),
          extracted.uppercase()
        )
        placed.coords.forEach { coord ->
          assertTrue(coord.row in 0 until board.gridSize)
          assertTrue(coord.col in 0 until board.gridSize)
        }
      }
    }

    assertTrue("Expected horizontal placements", WordDirection.HORIZONTAL in seenDirections)
    assertTrue("Expected vertical placements", WordDirection.VERTICAL in seenDirections)
    assertTrue(
      "Expected diagonal placements",
      WordDirection.DIAGONAL_DOWN in seenDirections || WordDirection.DIAGONAL_UP in seenDirections
    )
  }

  @Test
  fun viewModel_handlesWrongAttemptHintAndLevelCompletionUnlock() {
    val vm = MissingWordsViewModel(store = null)
    vm.startLevel(1)
    assertEquals(MissingWordsScreenMode.PLAYING, vm.uiState.value.screenMode)

    val board = vm.uiState.value.currentBoard!!
    val firstWord = board.placedWords[0]

    // Request a hint first
    vm.requestHint()
    assertEquals(1, vm.uiState.value.totalHintsUsedInLevel)
    assertEquals(FeedbackTone.HINT, vm.uiState.value.feedbackTone)
    assertTrue(vm.uiState.value.hintHighlightCoords.isNotEmpty())

    // Pick a wrong coordinate to trigger wrong-attempt retry + helpful hint
    val wrongCoord = GridCoord(
      row = (firstWord.coords.first().row + 1) % board.gridSize,
      col = firstWord.coords.first().col
    )
    vm.toggleOrSelectTile(wrongCoord)
    vm.checkAnswer()
    assertEquals(1, vm.uiState.value.wrongAttemptsInLevel)
    assertEquals(FeedbackTone.ERROR, vm.uiState.value.feedbackTone)
    assertTrue(vm.uiState.value.selectedCoords.isEmpty())

    // Solve all 4 words
    board.placedWords.forEach { placed ->
      placed.coords.forEach { coord -> vm.toggleOrSelectTile(coord) }
      vm.checkAnswer()
    }

    val done = vm.uiState.value
    assertTrue("Celebration dialog should show", done.celebrationVisible)
    assertEquals("Well done, Programmer!", done.feedbackMessage)
    assertTrue("Level 1 completed", 1 in done.progress.completedLevels)
    assertTrue("Level 2 unlocked", 2 in done.progress.unlockedLevels)
    assertTrue("Earned score > 0", done.lastEarnedScore > 0)
    assertTrue("Earned stars in 1..5", done.lastEarnedStars in 1..5)
  }

  @Test
  fun composeUi_completingLevelShowsMascotCelebration() {
    val vm = MissingWordsViewModel(store = null)
    composeTestRule.setContent {
      MyApplicationTheme {
        MissingWordsGameScreen(
          viewModel = vm,
          onExitToHub = {}
        )
      }
    }

    // Start level 1 directly from the levels map
    composeTestRule.onNodeWithTag("mw_level_card_1").performScrollTo().assertIsDisplayed().performClick()
    composeTestRule.onNodeWithTag("mw_sentence_card").assertIsDisplayed()
    composeTestRule.onNodeWithTag("mw_hint_button").performScrollTo().assertIsDisplayed().performClick()
    composeTestRule.onNodeWithTag("mw_feedback_banner").assertIsDisplayed()

    // Solve all 4 words using drag/tap ViewModel events + real CHECK button taps
    val board = vm.uiState.value.currentBoard!!
    board.placedWords.forEach { placed ->
      composeTestRule.runOnIdle {
        placed.coords.forEachIndexed { idx, coord ->
          if (idx == 0) vm.beginDragAt(coord) else vm.extendDragTo(coord)
        }
      }
      composeTestRule.onNodeWithTag("mw_check_button").performScrollTo().performClick()
    }

    composeTestRule.waitUntil(timeoutMillis = 3_000L) {
      composeTestRule.onAllNodesWithText("Well done, Programmer!").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("mw_celebration_title").assertIsDisplayed()
    composeTestRule.onNodeWithTag("mw_next_level_button").assertIsDisplayed()
  }

  @Test
  fun selectionValidation_rejectsNonLinearCoordinatesAndAcceptsStraightLines() {
    val level = MissingWordsWordBank.levelByNumber(1)
    val board = MissingWordsGameEngine.buildBoard(level)
    val placed = board.placedWords.first()
    val target = placed.entry.missingWord

    // Valid placed straight line must pass
    assertTrue(MissingWordsGameEngine.isStraightContiguousLine(placed.coords))
    assertTrue(MissingWordsGameEngine.checkSelection(board, target, placed.coords))

    // Construct a guaranteed non-contiguous/bent line spelling the word (or synthetic L-shape)
    assertFalse(
      MissingWordsGameEngine.isStraightContiguousLine(
        listOf(GridCoord(0, 0), GridCoord(0, 1), GridCoord(1, 1))
      )
    )
    assertFalse(
      MissingWordsGameEngine.isStraightContiguousLine(
        listOf(GridCoord(0, 0), GridCoord(0, 2), GridCoord(0, 4))
      )
    )
    assertFalse(
      MissingWordsGameEngine.isStraightContiguousLine(
        listOf(GridCoord(0, 0), GridCoord(0, 1), GridCoord(0, 0))
      )
    )
    assertFalse(MissingWordsGameEngine.checkSelection(board, target, listOf(GridCoord(0, 0), GridCoord(2, 2))))

    // Also test ViewModel drag-back undo behavior
    val vm = MissingWordsViewModel(store = null)
    vm.startLevel(1)
    val p0 = vm.uiState.value.currentBoard!!.placedWords.first()
    vm.beginDragAt(p0.coords[0])
    vm.extendDragTo(p0.coords[1])
    assertEquals(2, vm.uiState.value.selectedCoords.size)
    vm.extendDragTo(p0.coords[0])
    assertEquals(1, vm.uiState.value.selectedCoords.size)
  }

  @Test
  fun wordBank_hasNoAnswerLeaksAndAll52LevelsMatchDisplayGridSize() {
    MissingWordsWordBank.allEntries.forEach { entry ->
      val withoutBlank = entry.sentenceWithBlank.replace("_____", "")
      val leakRegex = Regex("\\b${Regex.escape(entry.missingWord)}\\b", RegexOption.IGNORE_CASE)
      assertFalse(
        "Entry ${entry.id} leaks '${entry.missingWord}' inside sentence '${entry.sentenceWithBlank}'",
        leakRegex.containsMatchIn(withoutBlank)
      )
      assertTrue(
        "Entry ${entry.id} missing blank placeholder",
        entry.sentenceWithBlank.contains("_____")
      )
    }

    MissingWordsWordBank.levels.forEach { level ->
      val board = MissingWordsGameEngine.buildBoard(level)
      assertEquals(
        "Level ${level.levelNumber} displayGridSize mismatch",
        board.gridSize,
        level.displayGridSize
      )
    }
  }

  @Test
  fun dataStore_persistsAndReloadsProgressRoundTrip() = runBlocking {
    val context = ApplicationProvider.getApplicationContext<android.content.Context>()
    val writer = MissingWordsStore(context)
    val expected = MissingWordsProgress(
      completedLevels = setOf(1, 2),
      unlockedLevels = setOf(1, 2, 3, 14, 27, 40),
      bestStarsByLevel = mapOf(1 to 5, 2 to 4),
      bestScoreByLevel = mapOf(1 to 350, 2 to 320),
      totalScore = 670,
      totalWordsFound = 8
    )
    writer.saveProgress(expected)

    val reader = MissingWordsStore(context)
    val reloaded = reader.progressFlow.first()
    assertEquals(expected.completedLevels, reloaded.completedLevels)
    assertEquals(expected.unlockedLevels, reloaded.unlockedLevels)
    assertEquals(expected.bestStarsByLevel, reloaded.bestStarsByLevel)
    assertEquals(expected.bestScoreByLevel, reloaded.bestScoreByLevel)
    assertEquals(expected.totalScore, reloaded.totalScore)
    assertEquals(expected.totalWordsFound, reloaded.totalWordsFound)
  }
}
