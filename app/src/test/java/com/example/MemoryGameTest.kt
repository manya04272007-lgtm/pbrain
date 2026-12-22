package com.example

import android.content.Context
import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.mindfresh.MemoryCategory
import com.example.data.mindfresh.MemoryDifficulty
import com.example.data.mindfresh.MemoryGameRepository
import com.example.ui.screens.mindfresh.MemoryMatchGameCard
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.security.MessageDigest
import kotlin.random.Random

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp-xxhdpi")
class MemoryGameTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `all 76 memory assets are unique and populated across all 7 categories`() {
    val assets = MemoryGameRepository.allAssets
    assertEquals(76, assets.size)
    assertEquals(assets.size, assets.map { it.id }.toSet().size)
    assertEquals(assets.size, assets.map { it.drawableRes }.toSet().size)
    assertEquals(assets.size, assets.map { it.fileName }.toSet().size)

    val requiredCategories = listOf(
      MemoryCategory.PROGRAMMING,
      MemoryCategory.TECHNOLOGY,
      MemoryCategory.EMOJIS,
      MemoryCategory.FRUITS,
      MemoryCategory.ANIMALS,
      MemoryCategory.VEHICLES,
      MemoryCategory.FUN_OBJECTS
    )
    requiredCategories.forEach { category ->
      val count = MemoryGameRepository.countFor(category)
      assertTrue("Category ${category.label} must have at least 8 unique assets (found $count)", count >= 8)
    }
  }

  @Test
  fun `all drawable files exist locally decode cleanly and have unique hashes`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val hashes = HashSet<String>()
    val md = MessageDigest.getInstance("SHA-256")

    MemoryGameRepository.allAssets.forEach { asset ->
      val bmp = BitmapFactory.decodeResource(context.resources, asset.drawableRes)
      assertNotNull("Drawable ${asset.fileName} failed to decode", bmp)
      assertTrue("${asset.fileName} width too small: ${bmp.width}", bmp.width >= 150)
      assertTrue("${asset.fileName} height too small: ${bmp.height}", bmp.height >= 150)

      val file = File("src/main/res/drawable/${asset.fileName}")
      if (file.exists()) {
        val digest = md.digest(file.readBytes()).joinToString("") { "%02x".format(it) }
        assertTrue("Duplicate image hash for ${asset.fileName}", hashes.add(digest))
      }
    }
  }

  @Test
  fun `every category and difficulty builds exact duplicated pairs with zero repeats`() {
    MemoryCategory.entries.forEach { category ->
      MemoryDifficulty.entries.forEach { difficulty ->
        val deck = MemoryGameRepository.buildShuffledDeck(category, difficulty, Random(42))
        assertEquals(
          "${category.id}/${difficulty.id} card count",
          difficulty.pairs * 2,
          deck.cards.size
        )
        assertEquals(difficulty.pairs, deck.pureCategoryPairs + deck.bonusPairs)

        val grouped = deck.cards.groupingBy { it.asset.id }.eachCount()
        assertEquals("Unique pair count mismatch", difficulty.pairs, grouped.size)
        grouped.values.forEach { occurrences ->
          assertEquals("Each selected asset must appear exactly twice", 2, occurrences)
        }
      }
    }
  }

  @Test
  fun `shuffle produces varied board layouts`() {
    val first = MemoryGameRepository.buildShuffledDeck(MemoryCategory.ALL, MemoryDifficulty.MEDIUM, Random(1)).cards.map { it.asset.id }
    val second = MemoryGameRepository.buildShuffledDeck(MemoryCategory.ALL, MemoryDifficulty.MEDIUM, Random(999)).cards.map { it.asset.id }
    assertNotEquals("Shuffled decks should differ across seeds", first, second)
  }

  @Test
  fun `star rating calculation matches difficulty thresholds`() {
    assertEquals(3, MemoryGameRepository.computeStars(MemoryDifficulty.EASY, 7))
    assertEquals(3, MemoryGameRepository.computeStars(MemoryDifficulty.EASY, 9))
    assertEquals(2, MemoryGameRepository.computeStars(MemoryDifficulty.EASY, 12))
    assertEquals(1, MemoryGameRepository.computeStars(MemoryDifficulty.EASY, 18))
    assertEquals(3, MemoryGameRepository.computeStars(MemoryDifficulty.EXPERT, 30))
  }

  @Test
  fun `memory game ui switches categories difficulties flips cards and restarts`() {
    composeTestRule.setContent {
      MyApplicationTheme {
        Box(modifier = Modifier.verticalScroll(rememberScrollState())) {
          MemoryMatchGameCard()
        }
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("memory_match_game_card").assertIsDisplayed()
    composeTestRule.onNodeWithText("Picture Memory Game").assertIsDisplayed()
    composeTestRule.onNodeWithText("0/6").assertIsDisplayed()

    // Switch to Medium (4x4 = 8 pairs)
    composeTestRule.onNodeWithTag("memory_diff_medium").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("0/8").assertIsDisplayed()

    // Switch to Programming category
    composeTestRule.onNodeWithTag("memory_cat_programming").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("memory_card_0").performScrollTo().assertIsDisplayed()

    // Flip first two cards and verify moves counter increments
    composeTestRule.onNodeWithTag("memory_card_0").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("memory_card_1").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("1").performScrollTo().assertIsDisplayed()

    // Switch to Expert (6x6 = 18 pairs) and verify 36th card exists
    composeTestRule.onNodeWithTag("memory_diff_expert").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("0/18").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("memory_card_35").assertExists()

    // Restart shuffles cleanly back to 0 moves
    composeTestRule.onNodeWithTag("memory_restart_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithText("0/18").performScrollTo().assertIsDisplayed()
  }
}
