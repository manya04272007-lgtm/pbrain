package com.example

import android.app.Application
import android.graphics.BitmapFactory
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.example.data.mindfresh.DevMemeCategory
import com.example.data.mindfresh.DevMemesRepository
import com.example.ui.screens.mindfresh.DevMemesGalleryView
import com.example.ui.theme.MyApplicationTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [36], qualifiers = "w412dp-h915dp-xhdpi")
class DevMemesGalleryTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun repository_has32UniqueMemePicturesAcrossAll9CategoriesAndDecodableDrawables() {
    val items = DevMemesRepository.items
    assertEquals(32, items.size)
    assertEquals(32, items.map { it.id }.toSet().size)
    assertEquals(32, items.map { it.imageRes }.toSet().size)

    val expectedCategories = listOf(
      DevMemeCategory.PROGRAMMING,
      DevMemeCategory.JAVA,
      DevMemeCategory.PYTHON,
      DevMemeCategory.CPP,
      DevMemeCategory.DEBUGGING,
      DevMemeCategory.COLLEGE_LIFE,
      DevMemeCategory.EXAMS,
      DevMemeCategory.DEVELOPER_LIFE,
      DevMemeCategory.CODING_FAILS
    )
    expectedCategories.forEach { cat ->
      val count = DevMemesRepository.forCategory(cat).size
      assertTrue("Category ${cat.label} should have at least 2 unique memes, found $count", count >= 2)
    }

    val app = ApplicationProvider.getApplicationContext<Application>()
    items.forEach { item ->
      assertTrue("Caption blank for ${item.id}", item.caption.isNotBlank())
      assertTrue("Invalid ratio for ${item.id}", item.aspectRatio > 0.5f && item.aspectRatio < 2.5f)
      val bmp = BitmapFactory.decodeResource(app.resources, item.imageRes)
      assertNotNull("Failed to decode drawable for ${item.id}", bmp)
      assertTrue("Drawable too small for ${item.id}", bmp.width >= 200 && bmp.height >= 200)
      bmp.recycle()
    }
  }

  @Test
  fun galleryView_filtersByCategoryLikesAndOpensLightbox() {
    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        DevMemesGalleryView(onBackToHub = {})
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("dev_memes_staggered_grid").assertIsDisplayed()
    composeTestRule.onNodeWithTag("dev_memes_shuffle_button").assertIsDisplayed()

    // Filter to C/C++ category and confirm its card appears
    composeTestRule.onNodeWithTag("dev_meme_cat_cpp").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dev_meme_card_cpp_pointer_maze").assertIsDisplayed()

    // Open lightbox, navigate Next, toggle Like, close
    composeTestRule.onNodeWithTag("dev_meme_card_cpp_pointer_maze").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dev_meme_lightbox").assertIsDisplayed()
    composeTestRule.onNodeWithTag("dev_meme_lightbox_like").performClick()
    composeTestRule.onNodeWithTag("dev_meme_lightbox_next").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dev_meme_lightbox_close").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dev_meme_lightbox").assertDoesNotExist()
  }
}
