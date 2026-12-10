package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStore
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.cppdb.CppLessonRepository
import com.example.data.cppdb.PbrainCppDatabase
import com.example.model.CppLevel
import com.example.ui.screens.CppCurriculumNavHost
import com.example.ui.viewmodel.CppLessonViewModel
import java.util.UUID
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
class CppCurriculumRoomNavTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  private lateinit var database: PbrainCppDatabase
  private lateinit var repository: CppLessonRepository
  private lateinit var viewModelStore: ViewModelStore
  private lateinit var roomExecutor: ExecutorService
  private val testDispatcher = UnconfinedTestDispatcher()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
    viewModelStore = ViewModelStore()
    roomExecutor = Executors.newSingleThreadExecutor()
    val context = ApplicationProvider.getApplicationContext<Context>()
    database = Room.inMemoryDatabaseBuilder(context, PbrainCppDatabase::class.java)
      .allowMainThreadQueries()
      .setQueryExecutor(roomExecutor)
      .setTransactionExecutor(roomExecutor)
      .build()
    repository = CppLessonRepository(database.cppLessonDao())
  }

  @After
  fun tearDown() {
    viewModelStore.clear()
    roomExecutor.shutdown()
    roomExecutor.awaitTermination(2, TimeUnit.SECONDS)
    database.close()
    Dispatchers.resetMain()
  }

  private fun createViewModel(): CppLessonViewModel {
    val provider = ViewModelProvider(
      viewModelStore,
      object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return CppLessonViewModel(repository) as T
        }
      }
    )
    return provider["cpp_nav_vm_${UUID.randomUUID()}", CppLessonViewModel::class.java]
  }

  @Test
  fun `Room seeds 3 tiers and 82 structured C++ lessons with relations and type converters`() = runBlocking(Dispatchers.IO) {
    repository.ensureSeeded()

    val tiers = withTimeout(3000) {
      repository.tiersWithLessons.first { it.size == 3 && it.sumOf { t -> t.lessons.size } == 82 }
    }

    assertEquals(listOf(CppLevel.BEGINNER, CppLevel.INTERMEDIATE, CppLevel.ADVANCED), tiers.map { it.tier.level })
    assertEquals(26, tiers.first { it.tier.level == CppLevel.BEGINNER }.lessons.size)
    assertEquals(23, tiers.first { it.tier.level == CppLevel.INTERMEDIATE }.lessons.size)
    assertEquals(33, tiers.first { it.tier.level == CppLevel.ADVANCED }.lessons.size)

    val firstLesson = tiers.first().sortedLessons.first()
    assertEquals("cpp_b_01", firstLesson.id)
    assertTrue(firstLesson.importantPoints.isNotEmpty())
    assertTrue(firstLesson.lineByLineExplanation.isNotEmpty())
    assertEquals(4, firstLesson.mcqOptions.size)

    val templateSearch = withTimeout(3000) {
      repository.searchLessons("Template").first { it.isNotEmpty() }
    }
    assertTrue(templateSearch.any { it.tierLevel == CppLevel.ADVANCED })
  }

  @Test
  fun `CppLessonViewModel updates completion bookmarks search and adjacent navigation reactively`() = runBlocking(Dispatchers.IO) {
    val vm = createViewModel()

    val loaded = withTimeout(3000) {
      vm.uiState.first { !it.isLoading && it.allLessons.size == 82 }
    }
    assertEquals(0, loaded.totalCompletedCount)

    vm.toggleLessonCompleted("cpp_b_01")
    vm.toggleLessonBookmarked("cpp_i_01")
    vm.markLessonOpened("cpp_a_01")

    val updated = withTimeout(3000) {
      vm.uiState.first { state ->
        state.totalCompletedCount == 1 &&
          state.allLessons.any { it.id == "cpp_i_01" && it.isBookmarked } &&
          state.lastOpenedLesson?.id == "cpp_a_01"
      }
    }
    assertNotNull(updated.lastOpenedLesson)
    assertEquals("cpp_a_01", updated.lastOpenedLesson?.id)

    vm.toggleBookmarkedOnly()
    val bookmarkedState = withTimeout(3000) {
      vm.uiState.first { it.showBookmarkedOnly && it.filteredSearchResults.size == 1 }
    }
    assertEquals("cpp_i_01", bookmarkedState.filteredSearchResults.first().id)

    val (prevOfInter1, nextOfInter1) = vm.adjacentLessonIds("cpp_i_01")
    assertEquals("cpp_b_26", prevOfInter1)
    assertEquals("cpp_i_02", nextOfInter1)
  }

  @Test
  fun `Compose NavHost traverses Tier Overview to Tier Lessons to Lesson Detail and pops cleanly`() {
    val vm = createViewModel()
    var compilerLaunchTitle: String? = null

    composeTestRule.setContent {
      CppCurriculumNavHost(
        lessonViewModel = vm,
        onTryInCompiler = { title, _, _ -> compilerLaunchTitle = title }
      )
    }

    composeTestRule.waitUntil(3000) { vm.uiState.value.allLessons.size == 82 }
    composeTestRule.waitForIdle()

    // 1. Tier Overview shows Beginner, Intermediate, Advanced cards
    composeTestRule.onNodeWithTag("cpp_nav_tier_beginner").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cpp_nav_tier_intermediate").assertIsDisplayed()
    composeTestRule.onNodeWithTag("cpp_tier_overview_list").performScrollToNode(hasTestTag("cpp_nav_tier_advanced"))
    composeTestRule.onNodeWithTag("cpp_nav_tier_advanced").assertIsDisplayed()

    // 2. Navigate to Intermediate Tier Lessons
    composeTestRule.onNodeWithTag("cpp_tier_overview_list").performScrollToNode(hasTestTag("cpp_nav_tier_intermediate"))
    composeTestRule.onNodeWithTag("cpp_nav_tier_intermediate").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cpp_tier_lessons_header").assertTextContains("Intermediate C++ Lessons", substring = true)
    composeTestRule.onNodeWithTag("cpp_nav_lesson_card_cpp_i_01").assertIsDisplayed()

    // 3. Navigate to Lesson Detail cpp_i_01
    composeTestRule.onNodeWithTag("cpp_nav_lesson_card_cpp_i_01").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cpp_active_lesson_title").assertTextContains("Arrays", substring = true)

    // Toggle Complete + Bookmark in Room from detail screen
    composeTestRule.onNodeWithTag("cpp_lesson_complete_btn").performClick()
    composeTestRule.onNodeWithTag("cpp_nav_detail_bookmark_btn").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.waitUntil(3000) {
      val item = vm.uiState.value.allLessons.first { it.id == "cpp_i_01" }
      item.isCompleted && item.isBookmarked
    }

    // Try in Compiler callback works from Room Lesson Detail
    composeTestRule.onNodeWithTag("cpp_lesson_try_compiler_btn").performScrollTo().performClick()
    assertEquals("Arrays", compilerLaunchTitle)

    // Next Lesson advances cleanly to cpp_i_02
    composeTestRule.onNodeWithTag("cpp_next_lesson_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cpp_active_lesson_title").assertTextContains("One-Dimensional", substring = true)

    // Back from detail returns to Intermediate Tier Lesson List (single pop, skipping cpp_i_01)
    composeTestRule.onNodeWithTag("cpp_nav_back_from_detail").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cpp_tier_lessons_screen").assertIsDisplayed()

    // Back to Tier Overview shows Resume card for cpp_i_02
    composeTestRule.onNodeWithTag("cpp_nav_back_to_tiers").performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("cpp_tier_overview_list").performScrollToNode(hasTestTag("cpp_nav_resume_card"))
    composeTestRule.onNodeWithTag("cpp_nav_resume_card").assertIsDisplayed()
    assertFalse(vm.uiState.value.isLoading)
  }
}
