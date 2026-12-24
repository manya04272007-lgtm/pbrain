package com.example

import android.app.Application
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.test.core.app.ApplicationProvider
import com.example.data.dsa.DsaRepository
import com.example.data.dsanotes.DsaNotesRepository
import com.example.model.CompilerLanguage
import com.example.model.DsaCourseTab
import com.example.model.DsaNotesDifficulty
import com.example.model.DsaNotesDifficultyFilter
import com.example.model.DsaNotesSubView
import com.example.network.CodeExecutionResult
import com.example.ui.screens.dsa.DsaCourseHubScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.viewmodel.DsaCourseViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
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
class DsaNotesIntegrationTest {

  private val testDispatcher = UnconfinedTestDispatcher()

  @get:Rule
  val composeTestRule = createComposeRule()

  @Before
  fun setUp() {
    Dispatchers.setMain(testDispatcher)
  }

  @After
  fun tearDown() {
    Dispatchers.resetMain()
  }

  @Test
  fun `pdf fidelity - all 13 topics have complete notes and 4 runnable languages`() {
    val topics = DsaNotesRepository.topics
    assertEquals(13, topics.size)

    val expectedTitles = listOf(
      "Arrays & Hashing",
      "Two Pointers",
      "Sliding Window",
      "Stack & Queue",
      "Binary Search",
      "Linked List",
      "Trees",
      "Heap / Priority Queue",
      "Backtracking",
      "Graphs",
      "Dynamic Programming",
      "Greedy & Intervals",
      "Tries, Bits & Math"
    )
    assertEquals(expectedTitles, topics.map { it.title })
    assertEquals((1..13).toList(), topics.map { it.order })

    val requiredLangs = setOf(
      CompilerLanguage.C,
      CompilerLanguage.CPP,
      CompilerLanguage.JAVA,
      CompilerLanguage.PYTHON
    )

    topics.forEach { topic ->
      assertTrue("${topic.id} knowBeforeYouStart empty", topic.knowBeforeYouStart.isNotEmpty())
      assertTrue("${topic.id} introduction blank", topic.introduction.isNotBlank())
      assertTrue("${topic.id} definition blank", topic.definition.isNotBlank())
      assertTrue("${topic.id} detailedExplanation blank", topic.detailedExplanation.isNotBlank())
      assertTrue("${topic.id} importantConcepts empty", topic.importantConcepts.isNotEmpty())
      assertTrue("${topic.id} howItWorks blank", topic.howItWorks.isNotBlank())
      assertTrue("${topic.id} advantages empty", topic.advantages.isNotEmpty())
      assertTrue("${topic.id} applications empty", topic.applications.isNotEmpty())
      assertTrue("${topic.id} syntaxSummary blank", topic.syntaxSummary.isNotBlank())
      assertTrue("${topic.id} diagramCaption blank", topic.diagramCaption.isNotBlank())
      assertTrue("${topic.id} timeComplexity blank", topic.timeComplexity.isNotBlank())
      assertTrue("${topic.id} spaceComplexity blank", topic.spaceComplexity.isNotBlank())
      assertTrue("${topic.id} interviewPrepNotes empty", topic.interviewPrepNotes.isNotEmpty())
      assertEquals("${topic.id} missing languages", requiredLangs, topic.runnableExamples.map { it.language }.toSet())
      topic.runnableExamples.forEach { ex ->
        assertTrue("${topic.id}/${ex.language} source blank", ex.sourceCode.isNotBlank())
        assertTrue("${topic.id}/${ex.language} sampleInput blank", ex.sampleInput.isNotBlank())
        assertTrue("${topic.id}/${ex.language} expectedOutput blank", ex.expectedOutput.isNotBlank())
      }
      val javaEx = topic.runnableExamples.first { it.language == CompilerLanguage.JAVA }.sourceCode
      assertTrue("${topic.id} Java example must declare public class Main", javaEx.contains("public class Main"))
    }
  }

  @Test
  fun `pdf fidelity - all 123 questions match counts, difficulties, patterns, and 4 languages`() {
    val questions = DsaNotesRepository.questions
    assertEquals(123, questions.size)
    assertEquals((1..123).toList(), questions.map { it.globalNumber })

    val expectedCountsByOrder = mapOf(
      1 to 11,
      2 to 8,
      3 to 7,
      4 to 8,
      5 to 8,
      6 to 12,
      7 to 14,
      8 to 6,
      9 to 8,
      10 to 12,
      11 to 14,
      12 to 7,
      13 to 8
    )
    assertEquals(123, expectedCountsByOrder.values.sum())
    expectedCountsByOrder.forEach { (order, expectedCount) ->
      assertEquals(
        "Topic $order question count mismatch",
        expectedCount,
        questions.count { it.topicOrder == order }
      )
    }

    val requiredLangs = setOf(
      CompilerLanguage.C,
      CompilerLanguage.CPP,
      CompilerLanguage.JAVA,
      CompilerLanguage.PYTHON
    )

    questions.forEach { q ->
      assertTrue("${q.id} title blank", q.title.isNotBlank())
      assertTrue("${q.id} keyIdeaPattern blank", q.keyIdeaPattern.isNotBlank())
      assertTrue("${q.id} problemDescription blank", q.problemDescription.isNotBlank())
      assertTrue("${q.id} approach blank", q.approach.isNotBlank())
      assertTrue("${q.id} algorithmSteps empty", q.algorithmSteps.isNotEmpty())
      assertTrue("${q.id} sampleInput blank", q.sampleInput.isNotBlank())
      assertTrue("${q.id} expectedOutput blank", q.expectedOutput.isNotBlank())
      assertTrue("${q.id} explanation blank", q.explanation.isNotBlank())
      assertTrue("${q.id} timeComplexity blank", q.timeComplexity.isNotBlank())
      assertTrue("${q.id} spaceComplexity blank", q.spaceComplexity.isNotBlank())
      assertEquals("${q.id} missing languages", requiredLangs, q.codeByLanguage.keys)
      requiredLangs.forEach { lang ->
        assertTrue("${q.id}/$lang code blank", q.codeByLanguage[lang].orEmpty().isNotBlank())
      }
      val javaCode = q.codeByLanguage[CompilerLanguage.JAVA].orEmpty()
      assertTrue("${q.id} Java solution must declare public class Main", javaCode.contains("public class Main"))
    }

    // Spot check key PDF details including Easy/Med items and Final checklist
    val nge = DsaNotesRepository.questionById("q_04_05")
    assertEquals("Next Greater Element", nge.title)
    assertEquals(DsaNotesDifficulty.EASY_MEDIUM, nge.difficulty)
    assertTrue(nge.difficulty.matchesFilter(DsaNotesDifficultyFilter.EASY))
    assertTrue(nge.difficulty.matchesFilter(DsaNotesDifficultyFilter.MEDIUM))

    val cycle = DsaNotesRepository.questionById("q_06_03")
    assertEquals("Linked List Cycle (I & II)", cycle.title)
    assertEquals(DsaNotesDifficulty.EASY_MEDIUM, cycle.difficulty)

    assertEquals(4, DsaNotesRepository.finalInterviewChecklist.size)
    assertTrue(DsaNotesRepository.finalInterviewChecklist.last().contains("123"))

    // Verify existing DSA Practice Zone & 15 topics remain intact (32 preserved + 5 graph algorithms = 37)
    assertEquals(15, DsaRepository.topics.size)
    assertEquals(37, DsaRepository.practiceProblems.size)
  }

  @Test
  fun `viewmodel search, filters, bookmarks, completion, topic navigation, and live compiler runner work`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    var capturedLanguage: CompilerLanguage? = null
    var capturedStdin = ""
    var nextStdout = "0 1"
    var nextStderr = ""
    var nextSuccess = true

    val vm = DsaCourseViewModel(app) { lang, _, stdin ->
      capturedLanguage = lang
      capturedStdin = stdin
      CodeExecutionResult(
        success = nextSuccess,
        language = lang,
        statusDescription = if (nextSuccess) "Accepted" else "Compilation Error",
        exitStatus = if (nextSuccess) "0" else "1",
        output = nextStdout,
        compilerError = nextStderr,
        executionTimeSeconds = "0.018",
        memoryKb = 2048
      )
    }

    // Search & Filters
    val kadane = DsaNotesRepository.filterQuestions(query = "Kadane")
    assertEquals(1, kadane.size)
    assertEquals("q_01_08", kadane.first().id)

    val hardOnly = DsaNotesRepository.filterQuestions(difficultyFilter = DsaNotesDifficultyFilter.HARD)
    assertTrue(hardOnly.isNotEmpty())
    assertTrue(hardOnly.all { it.difficulty == DsaNotesDifficulty.HARD })

    // Bookmarks & completion
    vm.toggleNotesQuestionBookmarked("q_01_01")
    vm.toggleNotesQuestionCompleted("q_01_01")
    vm.toggleNotesTopicCompleted("arrays_hashing")
    assertTrue(vm.uiState.value.bookmarkedNotesQuestionIds.contains("q_01_01"))
    assertTrue(vm.uiState.value.completedNotesQuestionIds.contains("q_01_01"))
    assertTrue(vm.uiState.value.completedNotesTopicIds.contains("arrays_hashing"))

    val bookmarked = DsaNotesRepository.filterQuestions(
      bookmarkedOnly = true,
      bookmarkedIds = vm.uiState.value.bookmarkedNotesQuestionIds
    )
    assertEquals(listOf("q_01_01"), bookmarked.map { it.id })

    // Topic navigation (Prev / Next)
    vm.openNotesTopic("arrays_hashing")
    assertEquals(DsaCourseTab.NOTES, vm.uiState.value.activeTab)
    assertEquals(DsaNotesSubView.TOPIC_NOTES, vm.uiState.value.notesSubView)
    vm.openNextNotesTopic()
    assertEquals("two_pointers", vm.uiState.value.selectedNotesTopicId)
    vm.openPreviousNotesTopic()
    assertEquals("arrays_hashing", vm.uiState.value.selectedNotesTopicId)

    // Run Topic Example with Java & custom stdin
    vm.selectNotesRunnerLanguage(CompilerLanguage.JAVA)
    vm.updateNotesRunnerStdin("4\n2 7 11 15\n9")
    nextStdout = "0 1"
    vm.runNotesCode()
    assertEquals(CompilerLanguage.JAVA, capturedLanguage)
    assertEquals("4\n2 7 11 15\n9", capturedStdin)
    assertEquals("0 1", vm.uiState.value.notesRunner.stdout)
    assertEquals("", vm.uiState.value.notesRunner.stderr)

    // Open Question Detail & run C++ with simulated compiler error
    vm.openNotesQuestion("q_01_01")
    assertEquals(DsaNotesSubView.QUESTION_DETAIL, vm.uiState.value.notesSubView)
    vm.selectNotesRunnerLanguage(CompilerLanguage.CPP)
    nextSuccess = false
    nextStdout = ""
    nextStderr = "main.cpp:5:1: error: expected ';'"
    vm.runNotesCode()
    assertEquals(CompilerLanguage.CPP, capturedLanguage)
    assertEquals("main.cpp:5:1: error: expected ';'", vm.uiState.value.notesRunner.stderr)

    // Hierarchical Back within Notes
    assertTrue(vm.backWithinNotes())
    assertEquals(DsaNotesSubView.TOPIC_NOTES, vm.uiState.value.notesSubView)
    assertTrue(vm.backWithinNotes())
    assertEquals(DsaNotesSubView.CATALOG, vm.uiState.value.notesSubView)
    assertFalse(vm.backWithinNotes())
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h891dp")
  fun `ui flow - DSA Learning Notes renders separately from Practice Zone, navigates 13 topics and runs code`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = DsaCourseViewModel(app) { lang, _, _ ->
      CodeExecutionResult(
        success = true,
        language = lang,
        statusDescription = "Accepted",
        exitStatus = "0",
        output = "0 1",
        executionTimeSeconds = "0.014",
        memoryKb = 1920
      )
    }

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        DsaCourseHubScreen(onNavigateBack = {}, viewModel = vm)
      }
    }
    composeTestRule.waitForIdle()

    // Visual Home has BOTH separate CTAs: Practice Zone and DSA Learning Notes
    composeTestRule.onNodeWithTag("dsa_home_open_practice_btn").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("dsa_home_notes_card").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("dsa_home_open_notes_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    assertEquals(DsaCourseTab.NOTES, vm.uiState.value.activeTab)
    composeTestRule.onNodeWithTag("dsa_notes_screen").assertIsDisplayed()
    composeTestRule.onNodeWithTag("dsa_notes_header_banner").assertIsDisplayed()
    composeTestRule.onNodeWithTag("dsa_notes_progress_card").assertIsDisplayed()

    // Zero RadioButtons in Notes UI
    val radioButtons = composeTestRule.onAllNodes(
      SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.RadioButton)
    ).fetchSemanticsNodes()
    assertEquals(0, radioButtons.size)

    // Verify Final Checklist card is rendered
    composeTestRule.onNodeWithTag("dsa_notes_screen")
      .performScrollToNode(hasTestTag("dsa_notes_final_checklist_card"))
    composeTestRule.onNodeWithTag("dsa_notes_final_checklist_card").assertIsDisplayed()

    // Search for "Two Sum"
    composeTestRule.onNodeWithTag("dsa_notes_search_input").performScrollTo().performTextInput("Two Sum")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_notes_question_row_q_01_01").performScrollTo().assertIsDisplayed()

    // Clear search and open Topic 1 ("arrays_hashing")
    vm.updateNotesSearchQuery("")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("dsa_notes_screen")
      .performScrollToNode(hasTestTag("dsa_notes_topic_card_arrays_hashing"))
    composeTestRule.onNodeWithTag("dsa_notes_topic_card_arrays_hashing").performClick()
    composeTestRule.waitForIdle()

    assertEquals(DsaNotesSubView.TOPIC_NOTES, vm.uiState.value.notesSubView)
    composeTestRule.onNodeWithTag("dsa_notes_topic_detail").assertIsDisplayed()
    composeTestRule.onNodeWithTag("dsa_notes_topic_detail")
      .performScrollToNode(hasTestTag("dsa_notes_diagram_card"))
    composeTestRule.onNodeWithTag("dsa_notes_diagram_card").assertIsDisplayed()

    // Run Topic Example and verify stdout
    composeTestRule.onNodeWithTag("dsa_notes_topic_load_run_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue("Expected notesRunner.hasRun to be true", vm.uiState.value.notesRunner.hasRun)
    assertEquals("", vm.uiState.value.notesRunner.stderr)
    composeTestRule.onNodeWithTag("dsa_notes_stdout_text").performScrollTo().assertIsDisplayed().assertTextEquals("0 1")

    // Open Question Detail for q_01_01
    composeTestRule.onNodeWithTag("dsa_notes_topic_question_row_q_01_01").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    assertEquals(DsaNotesSubView.QUESTION_DETAIL, vm.uiState.value.notesSubView)
    composeTestRule.onNodeWithTag("dsa_notes_question_detail").assertIsDisplayed()
    val wasCompleted = vm.uiState.value.completedNotesQuestionIds.contains("q_01_01")
    composeTestRule.onNodeWithTag("dsa_notes_q_complete_btn").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(!wasCompleted, vm.uiState.value.completedNotesQuestionIds.contains("q_01_01"))

    // Verify TopBar back navigates Question -> Topic -> Catalog cleanly
    composeTestRule.onNodeWithTag("dsa_back_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(DsaNotesSubView.TOPIC_NOTES, vm.uiState.value.notesSubView)

    composeTestRule.onNodeWithTag("dsa_back_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(DsaNotesSubView.CATALOG, vm.uiState.value.notesSubView)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w1024dp-h768dp")
  fun `tablet layout renders DSA Learning Notes topic grid with valid bounds`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = DsaCourseViewModel(app) { lang, _, _ ->
      CodeExecutionResult(success = true, language = lang, output = "ok")
    }
    vm.openNotesCatalog()

    composeTestRule.setContent {
      MyApplicationTheme(darkTheme = false) {
        DsaCourseHubScreen(
          initialTab = DsaCourseTab.NOTES,
          onNavigateBack = {},
          viewModel = vm
        )
      }
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("dsa_notes_screen").assertIsDisplayed()
    val card1 = composeTestRule.onNodeWithTag("dsa_notes_topic_card_arrays_hashing").getUnclippedBoundsInRoot()
    val card2 = composeTestRule.onNodeWithTag("dsa_notes_topic_card_two_pointers").getUnclippedBoundsInRoot()
    assertTrue(card1.width.value > 0f && card1.height.value > 0f)
    assertTrue(card2.width.value > 0f && card2.height.value > 0f)
    composeTestRule.onNodeWithTag("dsa_notes_topic_card_tries_bits_math").performScrollTo().assertIsDisplayed()
  }
}
