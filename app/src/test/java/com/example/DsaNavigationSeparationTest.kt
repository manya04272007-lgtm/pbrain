package com.example

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.model.DsaCourseTab
import com.example.model.Screen
import com.example.ui.screens.dsa.DsaCourseHubScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.DsaCourseViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class DsaNavigationSeparationTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun openingDsaFromLearnResetsStalePracticeTabAndHandlesBackCleanly() {
    val vm = DsaCourseViewModel(ApplicationProvider.getApplicationContext<Application>())
    var currentInitialTab by mutableStateOf(DsaCourseTab.PRACTICE)
    var exitedToCaller by mutableStateOf(false)

    composeTestRule.setContent {
      MyApplicationTheme {
        DsaCourseHubScreen(
          initialTab = currentInitialTab,
          viewModel = vm,
          onNavigateBack = { exitedToCaller = true }
        )
      }
    }

    // 1. Visiting DSA Practice directly opens PRACTICE tab, and Back exits to caller.
    composeTestRule.waitForIdle()
    assertEquals(DsaCourseTab.PRACTICE, vm.uiState.value.activeTab)
    composeTestRule.onNodeWithTag("dsa_back_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue("Back from direct PRACTICE entry should return to caller", exitedToCaller)

    // 2. Re-opening DSA from Learn (initialTab = HOME) MUST reset stale PRACTICE tab to HOME.
    exitedToCaller = false
    currentInitialTab = DsaCourseTab.HOME
    composeTestRule.waitForIdle()
    assertEquals(DsaCourseTab.HOME, vm.uiState.value.activeTab)
    composeTestRule.onNodeWithTag("dsa_visual_home_scroll").assertIsDisplayed()

    // 3. Opening a lesson goes to TOPIC_DETAIL; Back returns to HOME (not exiting course).
    composeTestRule.onNodeWithTag("dsa_explore_btn_arrays").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(DsaCourseTab.TOPIC_DETAIL, vm.uiState.value.activeTab)
    composeTestRule.onNodeWithTag("dsa_back_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(DsaCourseTab.HOME, vm.uiState.value.activeTab)
    assertFalse("Back from topic detail should return to Course Hub HOME", exitedToCaller)

    // 4. Opening DSA Practice from inside Course Hub -> Back returns to HOME.
    composeTestRule.onNodeWithTag("dsa_home_open_practice_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(DsaCourseTab.PRACTICE, vm.uiState.value.activeTab)
    composeTestRule.onNodeWithTag("dsa_back_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(DsaCourseTab.HOME, vm.uiState.value.activeTab)
    assertFalse("Back from in-course DSA Practice should return to Course Hub HOME", exitedToCaller)

    // 5. Back from Course Hub HOME exits cleanly back to Learn.
    composeTestRule.onNodeWithTag("dsa_back_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue("Back from Course Hub HOME should exit to Learn", exitedToCaller)
  }

  @Test
  fun learnScreenDsaRouteAndPracticeZoneRouteAreDistinct() {
    val learnDsaRoute = Screen.DsaCourse()
    val practiceZoneRoute = Screen.CodingPractice()
    assertEquals(DsaCourseTab.HOME, learnDsaRoute.initialTab)
    assertTrue(learnDsaRoute != practiceZoneRoute)
  }
}
