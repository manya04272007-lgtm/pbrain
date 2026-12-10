package com.example

import android.app.Application
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.PbrainRepository
import com.example.data.cyber.CyberSecurityAssessmentsData
import com.example.data.cyber.CyberSecurityCoreData
import com.example.data.cyber.CyberSecurityLabsAndPracticeData
import com.example.model.CompilerLanguage
import com.example.model.CyberSecurityTab
import com.example.model.Screen
import com.example.network.CodeExecutionResult
import com.example.ui.screens.LearnScreen
import com.example.ui.screens.cybersecurity.CyberSecurityCourseHubScreen
import com.example.ui.viewmodel.CyberSecurityViewModel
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
class CyberSecurityModuleTest {

  private val testDispatcher = UnconfinedTestDispatcher()

  @get:Rule
  val composeTestRule = createComposeRule()

  @Before
  fun setUpMain() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDownMain() {
    Dispatchers.resetMain()
  }

  @Test
  fun `cyber security is inside programming languages and routes to CyberSecurityCourse`() {
    val langIds = PbrainRepository.programmingLanguages.map { it.id }
    assertTrue(langIds.containsAll(listOf("lang_c", "lang_cpp", "lang_python", "lang_java", "lang_html_css", "cyber_security")))

    val pbrainViewModel = PbrainViewModel()
    pbrainViewModel.onLearnFilterSelected("Languages")

    composeTestRule.setContent {
      LearnScreen(viewModel = pbrainViewModel, uiState = pbrainViewModel.uiState.value)
    }
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("learn_topics_list")
      .performScrollToNode(hasTestTag("topic_card_cyber_security"))
    composeTestRule.onNodeWithTag("topic_card_cyber_security").assertIsDisplayed()

    val cyberTopic = PbrainRepository.programmingLanguages.first { it.id == "cyber_security" }
    pbrainViewModel.openTopic(cyberTopic)
    assertTrue(pbrainViewModel.uiState.value.currentScreen is Screen.CyberSecurityCourse)
  }

  @Test
  fun `all 13 cyber security tabs render and switch cleanly`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = CyberSecurityViewModel(app) { _, _ ->
      CodeExecutionResult(success = true, language = CompilerLanguage.PYTHON, statusDescription = "Accepted", output = "OK")
    }

    composeTestRule.setContent {
      CyberSecurityCourseHubScreen(onNavigateBack = {}, viewModel = vm)
    }
    composeTestRule.waitForIdle()

    CyberSecurityTab.entries.forEach { tab ->
      composeTestRule.onNodeWithTag("cyber_tab_${tab.name.lowercase()}").performScrollTo().performClick()
      composeTestRule.waitForIdle()
      assertEquals(tab, vm.uiState.value.activeTab)
    }
  }

  @Test
  fun `cryptography workbench computes real SHA256 Base64 Caesar and password strength`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = CyberSecurityViewModel(app) { _, _ ->
      CodeExecutionResult(success = true, language = CompilerLanguage.PYTHON, output = "")
    }

    vm.selectHashAlgorithm("SHA-256")
    vm.updateCryptoInput("abc")
    assertEquals(
      "ba7816bf8f01cfea414140de5dae2223b00361a396177a9cb410ff61f20015ad",
      vm.uiState.value.cryptoHashHex
    )

    vm.updateCryptoInput("Hello")
    assertEquals("SGVsbG8=", vm.uiState.value.cryptoBase64Encoded)
    vm.updateBase64DecodeInput("SGVsbG8=")
    assertEquals("Hello", vm.uiState.value.cryptoBase64Decoded)

    vm.updateCryptoInput("abc")
    vm.updateCaesarShift(3)
    assertEquals("def", vm.uiState.value.cryptoCaesarOutput)

    vm.updatePasswordCheckInput("weak")
    assertEquals("Weak", vm.uiState.value.passwordStrengthLabel)
    vm.updatePasswordCheckInput("Cedar-Orbit-94-Signal!")
    assertTrue(vm.uiState.value.passwordEntropyBits >= 100)
  }

  private suspend fun awaitCondition(timeoutMs: Long = 5000L, condition: () -> Boolean) {
    val deadline = System.currentTimeMillis() + timeoutMs
    while (!condition() && System.currentTimeMillis() < deadline) {
      delay(30)
    }
  }

  @Test
  fun `quiz requires 4 options grades explanation and supports retake`(): Unit = runBlocking {
    assertTrue(CyberSecurityAssessmentsData.quizQuestions.all { it.options.size == 4 && it.explanation.isNotBlank() })
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = CyberSecurityViewModel(app) { _, _ ->
      CodeExecutionResult(success = true, language = CompilerLanguage.PYTHON, output = "")
    }
    vm.resetAllProgress()
    awaitCondition { vm.uiState.value.progress.bestQuizPercent == 0 && vm.uiState.value.progress.notes.isEmpty() }

    val q1 = vm.quizQuestions.first()
    vm.selectQuizOption(q1.id, q1.correctIndex)
    vm.submitQuizAnswer(q1.id)
    awaitCondition { vm.uiState.value.progress.bestQuizPercent == 100 }

    assertTrue(vm.uiState.value.quizSubmittedIds.contains(q1.id))
    assertEquals(100, vm.uiState.value.progress.bestQuizPercent)

    vm.retakeQuiz()
    awaitCondition { vm.uiState.value.progress.quizSubmittedIds.isEmpty() }
    assertTrue(vm.uiState.value.quizSubmittedIds.isEmpty())
  }

  @Test
  fun `notes CRUD practice drills python lab runner and progress reset work end to end`(): Unit = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = CyberSecurityViewModel(app) { code, _ ->
      CodeExecutionResult(
        success = code.isNotBlank(),
        language = CompilerLanguage.PYTHON,
        statusDescription = "Accepted",
        output = "Length=12 | Entropy=78.6 bits | Verdict=Strong"
      )
    }
    vm.resetAllProgress()
    awaitCondition { vm.uiState.value.progress.notes.isEmpty() && vm.uiState.value.progress.solvedPracticeIds.isEmpty() }

    // Notes CRUD
    vm.openNewNoteDialog()
    vm.updateNoteDraft(title = "SSH Check", tag = "Linux", content = "Set PermitRootLogin no")
    vm.saveNoteDraft()
    awaitCondition { vm.uiState.value.progress.notes.any { it.title == "SSH Check" } }
    val created = vm.uiState.value.progress.notes.firstOrNull { it.title == "SSH Check" }
    assertTrue(created != null)

    vm.togglePinNote(created!!.id)
    awaitCondition { vm.uiState.value.progress.notes.firstOrNull { it.id == created.id }?.isPinned == true }
    assertTrue(vm.uiState.value.progress.notes.first { it.id == created.id }.isPinned)

    // Practice Drill
    val drill = CyberSecurityLabsAndPracticeData.practiceChallenges.first()
    vm.selectPracticeOption(drill.id, drill.correctIndex)
    vm.submitPracticeAnswer(drill.id)
    awaitCondition { vm.uiState.value.progress.solvedPracticeIds.contains(drill.id) }
    assertTrue(vm.uiState.value.progress.solvedPracticeIds.contains(drill.id))

    // Python Lab execution
    vm.runActivePythonLab()
    awaitCondition {
      vm.uiState.value.pythonLabOutput.contains("Verdict=Strong") &&
        vm.uiState.value.progress.completedPythonLabIds.contains(vm.uiState.value.selectedPythonLabId)
    }
    assertTrue(vm.uiState.value.pythonLabOutput.contains("Verdict=Strong"))
    assertTrue(vm.uiState.value.progress.completedPythonLabIds.contains(vm.uiState.value.selectedPythonLabId))

    // Concept completion + Reset Progress
    val concept = CyberSecurityCoreData.concepts.first()
    vm.toggleConceptCompleted(concept.id)
    awaitCondition { vm.uiState.value.progress.completedConceptIds.contains(concept.id) }
    assertTrue(vm.uiState.value.progress.completedConceptIds.contains(concept.id))
    assertTrue(vm.overallCompletionPercent() > 0)

    vm.resetAllProgress()
    awaitCondition {
      !vm.uiState.value.progress.completedConceptIds.contains(concept.id) &&
        vm.uiState.value.progress.notes.isEmpty() &&
        vm.overallCompletionPercent() == 0
    }
    assertFalse(vm.uiState.value.progress.completedConceptIds.contains(concept.id))
    assertTrue(vm.uiState.value.progress.notes.isEmpty())
    assertEquals(0, vm.overallCompletionPercent())
  }
}
