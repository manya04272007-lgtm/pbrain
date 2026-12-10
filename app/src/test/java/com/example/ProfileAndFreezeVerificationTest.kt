package com.example

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.PbrainActivityTracker
import com.example.data.PbrainProfileDataStore
import com.example.model.CompilerLanguage
import com.example.model.PbrainThemeMode
import com.example.network.CodeExecutionResult
import com.example.network.Judge0CompilerClient
import com.example.network.Judge0CompilerService
import com.example.network.PythonMlExecutionSupport
import com.example.ui.screens.ProfileScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.Judge0PlaygroundViewModel
import com.example.ui.viewmodel.PbrainViewModel
import com.example.ui.viewmodel.RCourseViewModel
import java.io.File
import java.io.FileOutputStream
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
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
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
class ProfileAndFreezeVerificationTest {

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

  private fun scrollProfileTo(tag: String) {
    composeTestRule.onNodeWithTag("profile_scroll_list").performScrollToNode(hasTestTag(tag))
    composeTestRule.waitForIdle()
  }

  @Test
  fun `profile starts with real zeroed stats, updates persistently on edit and theme switch, and supports photo upload`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val store = PbrainProfileDataStore(app)
    val vm = runBlocking(Dispatchers.IO) {
      store.resetStatsForTestHelper(app)
      PbrainViewModel().also {
        it.attachContext(app)
        delay(250L)
      }
    }

    val initial = vm.uiState.value
    assertEquals(0, initial.telemetry.totalProgramsExecuted)
    assertEquals(0, initial.telemetry.successfulPrograms)
    assertEquals(0, initial.telemetry.failedPrograms)
    assertEquals(0L, initial.telemetry.totalPracticeSeconds)
    assertEquals(0, initial.profile.streakDays)
    assertEquals(0, initial.profile.solvedProblemsCount)
    assertEquals(0, initial.profile.quizAverageScore)
    assertTrue(initial.profile.userId.startsWith("PB-"))

    composeTestRule.setContent {
      val state by vm.uiState.collectAsStateWithLifecycle()
      val isDark = state.themeMode == PbrainThemeMode.DARK
      MyApplicationTheme(darkTheme = isDark) {
        ProfileScreen(viewModel = vm, uiState = state)
      }
    }
    composeTestRule.waitForIdle()

    // Verify Sample Preview badge + sample display stats render cleanly while underlying telemetry remains 0
    scrollProfileTo("profile_stats_sample_badge")
    composeTestRule.onNodeWithTag("profile_stats_sample_badge").assertTextContains("Sample Preview")
    scrollProfileTo("stat_total_executed")
    composeTestRule.onNodeWithTag("stat_total_executed").assertTextContains("18")
    composeTestRule.onNodeWithTag("stat_successful_programs").assertTextContains("16")
    composeTestRule.onNodeWithTag("stat_failed_programs").assertTextContains("2")
    composeTestRule.onNodeWithTag("stat_practice_time").assertTextContains("4h 20m")
    scrollProfileTo("profile_completed_courses_card")
    composeTestRule.onNodeWithTag("completed_courses_sample_badge").assertTextContains("Sample Preview")

    // Open Edit Profile Dialog and update personal information
    scrollProfileTo("edit_profile_button")
    composeTestRule.onNodeWithTag("edit_profile_button").performScrollTo().performClick()
    composeTestRule.waitUntil(3000) { vm.uiState.value.showEditProfileDialog }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("edit_name_field").performScrollTo().performTextReplacement("Ananya Rao")
    composeTestRule.onNodeWithTag("edit_email_field").performTextReplacement("ananya@pbrain.dev")
    composeTestRule.onNodeWithTag("edit_college_field").performTextReplacement("RV College of Engineering")
    composeTestRule.onNodeWithTag("edit_degree_field").performTextReplacement("B.E. Computer Science")
    composeTestRule.onNodeWithTag("edit_role_field").performTextReplacement("ML Systems Engineer")
    composeTestRule.onNodeWithTag("edit_bio_field").performTextReplacement("Passionate about compilers & AI.")
    composeTestRule.onNodeWithTag("edit_goal_field").performTextReplacement("Master DSA & R visualization")
    composeTestRule.onNodeWithTag("save_profile_button").performClick()
    composeTestRule.waitForIdle()

    assertEquals("Ananya Rao", vm.uiState.value.profile.name)
    assertEquals("ananya@pbrain.dev", vm.uiState.value.profile.email)
    assertEquals("RV College of Engineering", vm.uiState.value.profile.college)
    assertEquals("ML Systems Engineer", vm.uiState.value.profile.targetRole)

    // Avatar upload from local image Uri
    val tempImg = File(app.cacheDir, "sample_avatar_upload.png")
    val bmp = Bitmap.createBitmap(120, 90, Bitmap.Config.ARGB_8888).apply {
      eraseColor(AndroidColor.BLUE)
    }
    FileOutputStream(tempImg).use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
    val savedAvatarPath = runBlocking(Dispatchers.IO) {
      store.importAvatarFromUri(Uri.fromFile(tempImg))
    }
    assertNotNull(savedAvatarPath)
    assertTrue(File(savedAvatarPath!!).exists())

    // Switch theme to DARK & Default Language to R & Security PIN 4829
    scrollProfileTo("account_settings_card")
    scrollProfileTo("theme_option_DARK")
    composeTestRule.onNodeWithTag("theme_option_DARK").performClick()
    composeTestRule.waitForIdle()
    assertEquals(PbrainThemeMode.DARK, vm.uiState.value.themeMode)

    scrollProfileTo("default_lang_r")
    composeTestRule.onNodeWithTag("default_lang_r").performClick()
    composeTestRule.waitForIdle()
    assertEquals(CompilerLanguage.R, vm.uiState.value.accountSettings.defaultCompilerLanguage)

    // Set Security PIN via dialog
    scrollProfileTo("security_pin_row")
    composeTestRule.onNodeWithTag("security_pin_row").performScrollTo().performClick()
    composeTestRule.waitUntil(3000) {
      composeTestRule.onAllNodesWithTag("pin_input_field").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("pin_input_field").performTextInput("4829")
    composeTestRule.onNodeWithTag("confirm_pin_button").performClick()
    composeTestRule.waitForIdle()
    assertTrue(vm.uiState.value.privacySettings.securityPinEnabled)
    assertTrue(vm.verifySecurityPin("4829"))
    assertFalse(vm.verifySecurityPin("1111"))

    // Toggle Hide Email
    scrollProfileTo("switch_hide_email")
    composeTestRule.onNodeWithTag("switch_hide_email").performClick()
    composeTestRule.waitForIdle()
    scrollProfileTo("profile_header_email")
    composeTestRule.onNodeWithTag("profile_header_email").assertTextContains("••••", substring = true)

    // Wait briefly for DataStore writes to flush, then reload in a fresh ViewModel
    val reloadedVm = runBlocking(Dispatchers.IO) {
      delay(300L)
      PbrainActivityTracker.resetInMemoryForTest()
      PbrainViewModel().also {
        it.attachContext(app)
        delay(250L)
      }
    }

    assertEquals("Ananya Rao", reloadedVm.uiState.value.profile.name)
    assertEquals("ananya@pbrain.dev", reloadedVm.uiState.value.profile.email)
    assertEquals(PbrainThemeMode.DARK, reloadedVm.uiState.value.themeMode)
    assertEquals(CompilerLanguage.R, reloadedVm.uiState.value.accountSettings.defaultCompilerLanguage)
    assertTrue(reloadedVm.uiState.value.privacySettings.securityPinEnabled)
    assertTrue(reloadedVm.verifySecurityPin("4829"))
    assertEquals(savedAvatarPath, reloadedVm.uiState.value.profile.avatarPath)

    // Remove avatar cleans up file cleanly
    runBlocking(Dispatchers.IO) {
      reloadedVm.removeAvatar(app)
      delay(150L)
    }
    assertNull(reloadedVm.uiState.value.profile.avatarPath)
  }

  @Test
  fun `profile updates real stats, language skills, badges, private mode, reset, logout and sign-in`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val store = PbrainProfileDataStore(app)
    val vm = runBlocking(Dispatchers.IO) {
      store.resetStatsForTestHelper(app)
      PbrainViewModel().also {
        it.attachContext(app)
        delay(200L)
      }
    }

    composeTestRule.setContent {
      val state by vm.uiState.collectAsStateWithLifecycle()
      MyApplicationTheme {
        ProfileScreen(viewModel = vm, uiState = state)
      }
    }
    composeTestRule.waitForIdle()

      // Record 2 real successful runs (Python & R) and 1 failed run (C)
      PbrainActivityTracker.recordCodeExecution(
        language = CompilerLanguage.PYTHON,
        sourceCode = "print('Hello Pbrain')",
        result = CodeExecutionResult(
          success = true,
          language = CompilerLanguage.PYTHON,
          statusDescription = "Accepted",
          output = "Hello Pbrain\n",
          executionTimeSeconds = "0.18"
        )
      )
      PbrainActivityTracker.recordCodeExecution(
        language = CompilerLanguage.R,
        sourceCode = "barplot(1:4)",
        result = CodeExecutionResult(
          success = true,
          language = CompilerLanguage.R,
          statusDescription = "Accepted",
          executionTimeSeconds = "0.35"
        )
      )
      PbrainActivityTracker.recordCodeExecution(
        language = CompilerLanguage.C,
        sourceCode = "int main(){ return }",
        result = CodeExecutionResult(
          success = false,
          language = CompilerLanguage.C,
          statusDescription = "Compilation Error",
          compilerError = "expected expression"
        )
      )
      vm.addPracticeTimeSeconds(75L)
      composeTestRule.waitForIdle()

      scrollProfileTo("stat_total_executed")
      composeTestRule.onNodeWithTag("stat_total_executed").assertTextContains("3")
      composeTestRule.onNodeWithTag("stat_successful_programs").assertTextContains("2")
      composeTestRule.onNodeWithTag("stat_failed_programs").assertTextContains("1")
      composeTestRule.onNodeWithTag("stat_pass_rate_label").assertTextContains("66% (2/3)")

      scrollProfileTo("skill_row_python")
      composeTestRule.onNodeWithTag("skill_row_python").assertTextContains("1 runs", substring = true)
      scrollProfileTo("badge_item_first_run")
      composeTestRule.onNodeWithTag("badge_item_first_run").assertTextContains("(1/1)", substring = true)
      scrollProfileTo("recent_activity_item_0")
      composeTestRule.onNodeWithTag("recent_activity_item_0").assertIsDisplayed()

      // Private Mode pauses appending to recent activity
      scrollProfileTo("switch_private_activity")
      composeTestRule.onNodeWithTag("switch_private_activity").performClick()
      composeTestRule.waitForIdle()
      val countBeforePrivateRun = vm.uiState.value.telemetry.recentActivity.size
      PbrainActivityTracker.recordCodeExecution(
        language = CompilerLanguage.JAVA,
        sourceCode = "class Main { public static void main(String[] a){} }",
        result = CodeExecutionResult(success = true, language = CompilerLanguage.JAVA, statusDescription = "Accepted")
      )
      composeTestRule.waitForIdle()
      assertEquals(countBeforePrivateRun, vm.uiState.value.telemetry.recentActivity.size)
      assertEquals(4, vm.uiState.value.telemetry.totalProgramsExecuted)

      // Logout confirmation & sign back in
      scrollProfileTo("logout_button")
      composeTestRule.onNodeWithTag("logout_button").performClick()
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag("confirm_logout_button").performClick()
      composeTestRule.waitForIdle()

      composeTestRule.onNodeWithTag("profile_signed_out_card").assertIsDisplayed()
      assertFalse(vm.uiState.value.profile.isLoggedIn)

      composeTestRule.onNodeWithTag("signin_name_field").performTextReplacement("Dev Re-Signed")
      composeTestRule.onNodeWithTag("signin_submit_button").performClick()
      composeTestRule.waitForIdle()
      assertTrue(vm.uiState.value.profile.isLoggedIn)
      assertEquals("Dev Re-Signed", vm.uiState.value.profile.name)

    // Reset stats back to zero via confirmation dialog
    scrollProfileTo("reset_stats_button")
    composeTestRule.onNodeWithTag("reset_stats_button").performScrollTo().performClick()
    composeTestRule.waitUntil(3000) {
      composeTestRule.onAllNodesWithTag("confirm_reset_stats_button").fetchSemanticsNodes().isNotEmpty()
    }
    composeTestRule.onNodeWithTag("confirm_reset_stats_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(0, vm.uiState.value.telemetry.totalProgramsExecuted)
  }

  @Test
  fun `freeze prevention caps massive stdout fast and recovers ViewModels cleanly on Throwable`() =
    runBlocking(Dispatchers.IO) {
      val hugeStdout = buildString(180_000) {
        repeat(2000) { idx ->
          append("Line $idx: 0123456789abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ\n")
        }
      }
      val startNs = System.nanoTime()
      val extracted = PythonMlExecutionSupport.extractPlotsFromStdout(hugeStdout)
      val capped = Judge0CompilerClient.capConsoleText(extracted.cleanStdout)
      val elapsedMs = (System.nanoTime() - startNs) / 1_000_000L

      assertTrue("Expected linear-time extraction & capping (<500ms), took ${elapsedMs}ms", elapsedMs < 500L)
      assertTrue("Capped console output should stay compact (${capped.length})", capped.length <= Judge0CompilerClient.MAX_DISPLAY_STDOUT_CHARS + 160)

      val app = ApplicationProvider.getApplicationContext<Application>()
      val playgroundVm = Judge0PlaygroundViewModel(
        codeExecutor = { _, _, _ -> throw OutOfMemoryError("Simulated huge bitmap") },
        languagesFetcher = { Result.success(emptyMap()) }
      )
      playgroundVm.runSnippet()
      delay(150L)
      assertFalse("Playground isExecuting must reset cleanly after Throwable", playgroundVm.uiState.value.isExecuting)
      assertTrue(playgroundVm.uiState.value.lastResult?.runtimeError?.isNotBlank() == true)

      val rVm = RCourseViewModel(
        application = app,
        compilerExecutor = { _, _ -> throw IllegalStateException("Simulated socket failure") }
      )
      rVm.runCompilerCode()
      delay(150L)
      assertFalse("RCourseViewModel isRunning must reset cleanly after Throwable", rVm.uiState.value.compilerState.isRunning)
      val combinedError = rVm.uiState.value.compilerState.runtimeError + rVm.uiState.value.compilerState.compilerError
      assertTrue("Expected error message containing Simulated socket failure, was: $combinedError", combinedError.contains("Simulated socket failure"))
    }

  @Test
  fun `live Judge0 executes Python, C, Cpp, Java, R, and R Graph PNG while updating Profile telemetry`() =
    runBlocking(Dispatchers.IO) {
      val app = ApplicationProvider.getApplicationContext<Application>()
      val store = PbrainProfileDataStore(app)
      store.resetStatsForTestHelper(app)

      val vm = PbrainViewModel()
      vm.attachContext(app)
      delay(200L)

      val checks = listOf(
        Triple(CompilerLanguage.PYTHON, "print(sum([10, 20, 30]))", "60"),
        Triple(CompilerLanguage.C, "#include <stdio.h>\nint main(){ printf(\"C_OK_77\\n\"); return 0; }", "C_OK_77"),
        Triple(CompilerLanguage.CPP, "#include <iostream>\nint main(){ std::cout << \"CPP_OK_88\\n\"; return 0; }", "CPP_OK_88"),
        Triple(
          CompilerLanguage.JAVA,
          "public class Main { public static void main(String[] args){ System.out.println(\"JAVA_OK_99\"); } }",
          "JAVA_OK_99"
        ),
        Triple(
          CompilerLanguage.R,
          "barplot(c(12, 24, 18), names.arg=c('A','B','C'), col=c('#2563EB','#10B981','#F59E0B'), main='Test Bar')\ncat('R_PLOT_LIVE_OK\\n')",
          "R_PLOT_LIVE_OK"
        )
      )

      checks.forEachIndexed { idx, (lang, code, expectedOut) ->
        if (idx > 0) delay(450L)
        val res = Judge0CompilerService.executeProgram(lang, code)
        assertTrue(
          "${lang.displayName} live execution failed: ${res.compilerError} ${res.runtimeError}",
          res.success && res.output.contains(expectedOut)
        )
        if (lang == CompilerLanguage.R) {
          assertTrue("Expected real R graph PNG output", res.generatedPlots.isNotEmpty())
        }
      }

      delay(250L)
      val telemetry = vm.uiState.value.telemetry
      assertEquals(5, telemetry.totalProgramsExecuted)
      assertEquals(5, telemetry.successfulPrograms)
      assertEquals(0, telemetry.failedPrograms)
      assertTrue(telemetry.totalPracticeSeconds > 0L)
      assertEquals(1, telemetry.perLanguageSuccessfulRuns[CompilerLanguage.PYTHON.id])
      assertEquals(1, telemetry.perLanguageSuccessfulRuns[CompilerLanguage.C.id])
      assertEquals(1, telemetry.perLanguageSuccessfulRuns[CompilerLanguage.CPP.id])
      assertEquals(1, telemetry.perLanguageSuccessfulRuns[CompilerLanguage.JAVA.id])
      assertEquals(1, telemetry.perLanguageSuccessfulRuns[CompilerLanguage.R.id])
    }
}

private suspend fun PbrainProfileDataStore.resetStatsForTestHelper(app: Application) {
  PbrainActivityTracker.bindStore(this)
  PbrainActivityTracker.resetAllStatistics()
  saveAuthState(isLoggedIn = true, name = "Pbrain Developer", email = "")
  saveThemeMode(PbrainThemeMode.SYSTEM)
  saveProfileDetails(
    name = "Pbrain Developer",
    email = "",
    college = "",
    degree = "Computer Science & Engineering",
    targetRole = "Software & AI Engineer",
    bio = "Building problem-solving fluency across algorithms, systems, and data science.",
    learningGoal = "Learn, practice, and build rock-solid programming logic"
  )
  deleteAvatarFile()
  val initialPrivacy = PbrainActivityTracker.privacyFlow.value.copy(
    hideEmailInHeader = false,
    privateActivityMode = false,
    analyticsTelemetryEnabled = true,
    securityPinEnabled = false,
    securityPinHash = ""
  )
  savePrivacySettings(initialPrivacy)
  PbrainActivityTracker.updatePrivacySettings(initialPrivacy)
}
