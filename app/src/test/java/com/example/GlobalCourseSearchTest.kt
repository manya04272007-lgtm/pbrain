package com.example

import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import com.example.data.GlobalCourseSearchRepository
import com.example.model.CCourseTab
import com.example.model.CppCourseTab
import com.example.model.DataScienceCourseTab
import com.example.model.GlobalSearchCourseFilter
import com.example.model.HtmlCssCourseTab
import com.example.model.JavaCourseTab
import com.example.model.PythonCourseTab
import com.example.model.RCourseTab
import com.example.model.Screen
import com.example.ui.screens.DataScienceCourseHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.viewmodel.PbrainViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class GlobalCourseSearchTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `global search indexes all programming and data science courses`() {
    val totalIndexed = GlobalCourseSearchRepository.totalIndexedCount()
    // 138 C + 82 C++ + 106 Python + 188 Java (+frameworks) + 106 HTML/CSS + 94 R + 50 DS + tracks
    assertTrue("Expected > 750 indexed entries, found $totalIndexed", totalIndexed > 750)
  }

  @Test
  fun `global search matches specific topics and keywords across every course`() {
    val dsArima = GlobalCourseSearchRepository.search("ARIMA")
    assertTrue(dsArima.results.any {
      it.filterCategory == GlobalSearchCourseFilter.DATA_SCIENCE &&
        it.targetScreen == Screen.DataScienceCourse(DataScienceCourseTab.LESSONS, "ds_t_48")
    })

    val htmlFlexbox = GlobalCourseSearchRepository.search("Flexbox")
    assertTrue(htmlFlexbox.results.any {
      it.filterCategory == GlobalSearchCourseFilter.HTML_CSS &&
        it.targetScreen is Screen.HtmlCssCourse &&
        (it.targetScreen as Screen.HtmlCssCourse).initialTab == HtmlCssCourseTab.LESSONS
    })

    val cMalloc = GlobalCourseSearchRepository.search("malloc")
    assertTrue(cMalloc.results.any {
      it.filterCategory == GlobalSearchCourseFilter.C &&
        it.targetScreen is Screen.CCourse &&
        (it.targetScreen as Screen.CCourse).initialTab == CCourseTab.LESSONS
    })

    val cppPolymorphism = GlobalCourseSearchRepository.search("Polymorphism", GlobalSearchCourseFilter.CPP)
    assertTrue(cppPolymorphism.results.any {
      it.filterCategory == GlobalSearchCourseFilter.CPP &&
        it.targetScreen is Screen.CppCourse &&
        (it.targetScreen as Screen.CppCourse).initialTab == CppCourseTab.LESSONS
    })

    val pyDecorators = GlobalCourseSearchRepository.search("Decorators", GlobalSearchCourseFilter.PYTHON)
    assertTrue(pyDecorators.results.any {
      it.filterCategory == GlobalSearchCourseFilter.PYTHON &&
        it.targetScreen is Screen.PythonCourse &&
        (it.targetScreen as Screen.PythonCourse).initialTab == PythonCourseTab.LESSONS
    })

    val javaHashMap = GlobalCourseSearchRepository.search("HashMap", GlobalSearchCourseFilter.JAVA)
    assertTrue(javaHashMap.results.any {
      it.filterCategory == GlobalSearchCourseFilter.JAVA &&
        it.targetScreen is Screen.JavaCourse &&
        (it.targetScreen as Screen.JavaCourse).initialTab == JavaCourseTab.LESSONS
    })

    val rGgplot = GlobalCourseSearchRepository.search("ggplot2", GlobalSearchCourseFilter.R)
    assertTrue(rGgplot.results.any {
      it.filterCategory == GlobalSearchCourseFilter.R &&
        it.targetScreen is Screen.RCourse &&
        (it.targetScreen as Screen.RCourse).initialTab == RCourseTab.LESSONS
    })

    val aiTransformer = GlobalCourseSearchRepository.search("Transformer")
    assertTrue(aiTransformer.results.any {
      it.filterCategory == GlobalSearchCourseFilter.AI &&
        it.targetScreen is Screen.AiCourse
    })
  }

  @Test
  fun `multi word queries and course filtering work accurately in ViewModel`() {
    val vm = PbrainViewModel()
    vm.onSearchQueryChanged("data science pandas")
    val response = vm.getGlobalSearchResponse()
    assertTrue(response.results.isNotEmpty())
    assertTrue(response.results.first().filterCategory == GlobalSearchCourseFilter.DATA_SCIENCE)

    vm.onGlobalSearchCourseFilterSelected(GlobalSearchCourseFilter.DATA_SCIENCE)
    val filtered = vm.getGlobalSearchResponse()
    assertTrue(filtered.results.all { it.filterCategory == GlobalSearchCourseFilter.DATA_SCIENCE })

    val firstResult = filtered.results.first()
    vm.openGlobalSearchResult(firstResult)
    assertEquals(firstResult.targetScreen, vm.uiState.value.currentScreen)

    vm.onSearchQueryChanged("")
    assertEquals(GlobalSearchCourseFilter.ALL, vm.uiState.value.globalSearchCourseFilter)
  }

  @Test
  fun `HomeScreen global search bar displays cross course results and navigates to deep linked lesson`() {
    val vm = PbrainViewModel()
    composeTestRule.setContent {
      val state by vm.uiState.collectAsState()
      HomeScreen(
        viewModel = vm,
        uiState = state
      )
    }
    composeTestRule.waitForIdle()

    // Initial state shows dashboard hero
    composeTestRule.onNodeWithTag("hero_banner_card").assertIsDisplayed()

    // Search for ARIMA (Data Science topic 48)
    composeTestRule.onNodeWithTag("pbrain_search_input").performTextInput("ARIMA")
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("global_search_results_section").assertIsDisplayed()
    composeTestRule.onNodeWithTag("global_search_result_ds_ds_t_48")
      .performScrollTo()
      .assertIsDisplayed()
      .performClick()
    composeTestRule.waitForIdle()

    assertEquals(
      Screen.DataScienceCourse(DataScienceCourseTab.LESSONS, "ds_t_48"),
      vm.uiState.value.currentScreen
    )
  }

  @Test
  fun `HomeScreen global search empty state suggestion chips and clear button restore home dashboard`() {
    val vm = PbrainViewModel()
    composeTestRule.setContent {
      val state by vm.uiState.collectAsState()
      HomeScreen(
        viewModel = vm,
        uiState = state
      )
    }
    composeTestRule.waitForIdle()

    // Unmatched query displays empty state with clickable suggestion chips
    composeTestRule.onNodeWithTag("pbrain_search_input").performTextInput("zzzzqwerty123")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("empty_search_card").assertIsDisplayed()

    composeTestRule.onNodeWithTag("search_suggestion_pandas").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals("Pandas", vm.uiState.value.searchQuery)
    composeTestRule.onNodeWithTag("global_search_filter_data_science").assertIsDisplayed()

    // Clear restores original Home dashboard
    composeTestRule.onNodeWithTag("clear_search_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals("", vm.uiState.value.searchQuery)
    composeTestRule.onNodeWithTag("hero_banner_card").assertIsDisplayed()
  }

  @Test
  fun `DataScienceCourseHubScreen opens deep linked lesson directly`() {
    composeTestRule.setContent {
      DataScienceCourseHubScreen(
        initialTab = DataScienceCourseTab.LESSONS,
        initialLessonId = "ds_t_48",
        onNavigateBack = {}
      )
    }
    composeTestRule.waitForIdle()
    composeTestRule.onAllNodesWithText("Topic #48", substring = true)
      .onFirst()
      .performScrollTo()
      .assertIsDisplayed()
    composeTestRule.onAllNodesWithText("Time Series Analysis", substring = true)
      .onFirst()
      .performScrollTo()
      .assertIsDisplayed()
  }
}
