package com.example

import android.app.Application
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.CssInterviewData
import com.example.data.CssQuizData
import com.example.data.HtmlCssCodeEngine
import com.example.data.HtmlCssMiniProjectsData
import com.example.data.HtmlCssOverviewData
import com.example.data.HtmlCssPracticeData
import com.example.data.HtmlCssProgramsPart1Data
import com.example.data.HtmlCssProgramsPart2Data
import com.example.data.HtmlCssProgramsPart3Data
import com.example.data.HtmlInterviewData
import com.example.data.HtmlQuizData
import com.example.data.PbrainRepository
import com.example.model.HtmlCssCourseTab
import com.example.model.HtmlCssDiagnosticSeverity
import com.example.model.HtmlCssLevel
import com.example.model.HtmlCssPreviewViewport
import com.example.model.HtmlCssTech
import com.example.model.Screen
import com.example.ui.screens.HtmlCssCourseHubScreen
import com.example.ui.viewmodel.HtmlCssCourseViewModel
import com.example.ui.viewmodel.PbrainViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class HtmlCssCourseModuleTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `verify Pbrain navigation preserves repository and routes lang_html_css to HtmlCssCourse`() {
    val vm = PbrainViewModel()
    val htmlCssTopic = PbrainRepository.programmingLanguages.first { it.id == "lang_html_css" }
    assertEquals(106, htmlCssTopic.totalLessons)
    assertEquals("Beginner to Advanced", htmlCssTopic.difficulty)

    vm.openTopic(htmlCssTopic)
    assertTrue(vm.uiState.value.currentScreen is Screen.HtmlCssCourse)

    assertTrue(vm.navigateBack())
    assertEquals(Screen.Home, vm.uiState.value.currentScreen)
  }

  @Test
  fun `verify complete HTML and CSS curriculum programs projects quizzes and interview banks`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val hcVm = HtmlCssCourseViewModel(app)

    // Overview data
    val info = HtmlCssOverviewData.info
    assertTrue(info.htmlHistoryTopics.isNotEmpty())
    assertTrue(info.htmlIntroTopics.isNotEmpty())
    assertTrue(info.cssHistoryTopics.isNotEmpty())
    assertTrue(info.cssIntroTopics.isNotEmpty())
    assertEquals(3, info.cssTypes.size)
    assertTrue(info.webTrioComparison.isNotEmpty())

    // 47 HTML + 59 CSS = 106 Lessons
    assertEquals(47, hcVm.htmlLessons.size)
    assertEquals(14, hcVm.htmlLessons.count { it.level == HtmlCssLevel.BEGINNER })
    assertEquals(19, hcVm.htmlLessons.count { it.level == HtmlCssLevel.INTERMEDIATE })
    assertEquals(14, hcVm.htmlLessons.count { it.level == HtmlCssLevel.ADVANCED })

    assertEquals(59, hcVm.cssLessons.size)
    assertEquals(19, hcVm.cssLessons.count { it.level == HtmlCssLevel.BEGINNER })
    assertEquals(22, hcVm.cssLessons.count { it.level == HtmlCssLevel.INTERMEDIATE })
    assertEquals(18, hcVm.cssLessons.count { it.level == HtmlCssLevel.ADVANCED })

    assertEquals(106, hcVm.allLessons.size)
    assertEquals(106, hcVm.allLessons.map { it.id }.distinct().size)
    assertTrue(
      hcVm.allLessons.all { lesson ->
        lesson.topicName.isNotBlank() &&
          lesson.introduction.isNotBlank() &&
          lesson.definition.isNotBlank() &&
          lesson.detailedExplanation.isNotBlank() &&
          lesson.syntax.isNotBlank() &&
          lesson.htmlCode.isNotBlank() &&
          lesson.expectedBrowserPreview.isNotBlank() &&
          lesson.mcq.options.size == 4
      }
    )

    // 120+ Practical Programs
    val programs = HtmlCssProgramsPart1Data.programs +
      HtmlCssProgramsPart2Data.programs +
      HtmlCssProgramsPart3Data.programs
    assertTrue("Expected at least 120 programs, got ${programs.size}", programs.size >= 120)
    assertEquals((1..programs.size).toList(), programs.map { it.number })
    assertTrue(
      programs.all { p ->
        p.title.isNotBlank() &&
          p.aim.isNotBlank() &&
          p.htmlCode.isNotBlank() &&
          p.explanation.isNotBlank() &&
          p.expectedBrowserPreview.isNotBlank()
      }
    )

    // 10 Mini Projects
    val projects = HtmlCssMiniProjectsData.projects
    assertEquals(10, projects.size)
    assertTrue(
      projects.all { pr ->
        pr.title.isNotBlank() && pr.htmlCode.isNotBlank() && pr.cssCode.isNotBlank() && pr.requirements.isNotEmpty()
      }
    )

    // Practice exercises
    assertEquals(10, HtmlCssPracticeData.exercises.size)

    // Quizzes: 100+ HTML + 100+ CSS
    assertTrue(HtmlQuizData.questions.size >= 100)
    assertTrue(CssQuizData.questions.size >= 100)
    assertTrue(hcVm.allQuizQuestions.all { it.options.size == 4 && it.correctIndex in 0..3 && it.explanation.isNotBlank() })
    assertEquals(hcVm.allQuizQuestions.size, hcVm.allQuizQuestions.map { it.id }.distinct().size)

    // Interview Q&A: 100+ HTML + 100+ CSS
    assertTrue(HtmlInterviewData.questions.size >= 100)
    assertTrue(CssInterviewData.questions.size >= 100)
    assertTrue(hcVm.allInterviewQuestions.all { it.question.isNotBlank() && it.answer.isNotBlank() })
    assertEquals(hcVm.allInterviewQuestions.size, hcVm.allInterviewQuestions.map { it.id }.distinct().size)
  }

  @Test
  fun `verify HtmlCssCodeEngine sandbox sanitization diagnostics and practice grading`() {
    val dirtyHtml = "<div><h1>Title</h1><script>alert('xss')</script><button onclick=\"hack()\">Go</button></div>"
    val css = "h1 { color: #e11d48; }"
    val doc = HtmlCssCodeEngine.buildCombinedDocument(dirtyHtml, css, HtmlCssPreviewViewport.TABLET)

    assertFalse(doc.contains("alert('xss')"))
    assertFalse(doc.contains("onclick="))
    assertTrue(doc.contains("Content-Security-Policy"))
    assertTrue(doc.contains("width=640"))
    assertTrue(doc.contains("<style>\nh1 { color: #e11d48; }\n</style>"))

    val brokenDiags = HtmlCssCodeEngine.validateHtmlAndCss(
      html = "<div><p>Unclosed",
      css = "body { color: red;\n.card { font-size 14px; }"
    )
    assertTrue(brokenDiags.any { it.severity == HtmlCssDiagnosticSeverity.ERROR && it.language == "HTML" })
    assertTrue(brokenDiags.any { it.severity == HtmlCssDiagnosticSeverity.ERROR && it.language == "CSS" })

    val firstEx = HtmlCssPracticeData.exercises.first()
    val passEval = HtmlCssCodeEngine.evaluatePracticeAttempt(firstEx, firstEx.solutionHtml, firstEx.solutionCss)
    assertTrue("Expected solution to pass practice checks: ${passEval.missingChecks}", passEval.passed)

    val failEval = HtmlCssCodeEngine.evaluatePracticeAttempt(firstEx, "<p>incomplete</p>", "")
    assertFalse(failEval.passed)
  }

  private suspend fun awaitMainLoopCondition(timeoutMs: Long = 3000L, predicate: () -> Boolean) {
    val deadline = System.currentTimeMillis() + timeoutMs
    while (!predicate() && System.currentTimeMillis() < deadline) {
      Shadows.shadowOf(Looper.getMainLooper()).idle()
      delay(40)
    }
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertTrue("Timed out waiting for expected state update", predicate())
  }

  @Test
  fun `verify ViewModel persistence bookmarks quiz retry wrong and live editor state`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = HtmlCssCourseViewModel(app)

    // Lesson bookmark & complete
    vm.openLesson("html_b_04")
    assertEquals("html_b_04", vm.uiState.value.selectedLessonId)
    vm.toggleLessonBookmarked("html_b_04")
    vm.toggleLessonCompleted("html_b_04")
    awaitMainLoopCondition {
      vm.uiState.value.progress.bookmarkedLessonIds.contains("html_b_04") &&
        vm.uiState.value.progress.completedLessonIds.contains("html_b_04")
    }

    // Quiz wrong-answer retry flow
    vm.startQuizSession(HtmlCssTech.HTML, HtmlCssLevel.BEGINNER)
    val q0 = vm.activeQuizQuestions().first()
    val wrongIdx = (q0.correctIndex + 1) % 4
    vm.selectQuizOption(wrongIdx)
    vm.submitQuizAnswer()
    assertTrue(vm.uiState.value.quizSession.sessionWrongIds.contains(q0.id))

    vm.startRetryWrongQuizSession()
    assertTrue(vm.uiState.value.quizSession.retryWrongOnly)
    assertEquals(listOf(q0.id), vm.activeQuizQuestions().map { it.id })

    // Live Editor custom code run, viewport, save & clear/reset
    vm.openInLiveEditor("Test Card", "<h1>Custom</h1>", "h1 { color: crimson; }")
    assertEquals(HtmlCssCourseTab.EDITOR, vm.uiState.value.activeTab)

    vm.updateEditorHtml("<h2>Updated Page</h2>")
    vm.runLivePreview()
    assertTrue(vm.uiState.value.editorState.renderedDocument.contains("<h2>Updated Page</h2>"))

    vm.setPreviewViewport(HtmlCssPreviewViewport.DESKTOP)
    assertEquals(HtmlCssPreviewViewport.DESKTOP, vm.uiState.value.editorState.viewportMode)
    assertTrue(vm.uiState.value.editorState.renderedDocument.contains("width=1024"))

    vm.saveCurrentPage("My Portfolio Draft")
    awaitMainLoopCondition {
      vm.uiState.value.progress.savedPages.any { it.title == "My Portfolio Draft" }
    }

    vm.clearEditorCode()
    assertTrue(vm.uiState.value.editorState.htmlCode.contains("New Page"))
    vm.resetEditorCode()
    assertTrue(vm.uiState.value.editorState.htmlCode.contains("<h1>Custom</h1>"))
  }

  @Test
  fun `verify HtmlCssCourseHubScreen UI lessons quiz hidden feedback and live editor preview`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = HtmlCssCourseViewModel(app)

    composeTestRule.setContent {
      HtmlCssCourseHubScreen(
        initialTab = HtmlCssCourseTab.HOME,
        onNavigateBack = {},
        htmlCssViewModel = vm
      )
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("html_css_progress_strip").assertIsDisplayed()
    composeTestRule.onNodeWithTag("html_css_resume_button").assertIsDisplayed()

    // Navigate to Lessons tab & test search + hidden MCQ feedback
    composeTestRule.onNodeWithTag("html_css_tab_lessons").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("hc_active_lesson_title").performScrollTo().assertIsDisplayed()
    assertEquals(0, composeTestRule.onAllNodesWithTag("hc_lesson_mcq_feedback").fetchSemanticsNodes().size)

    composeTestRule.onNodeWithTag("hc_lesson_mcq_opt_0").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("hc_lesson_mcq_submit").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("hc_lesson_mcq_feedback").performScrollTo().assertIsDisplayed()

    // Navigate to Quiz tab & confirm answer feedback is hidden until Submit
    composeTestRule.onNodeWithTag("html_css_tab_quiz").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(0, composeTestRule.onAllNodesWithTag("hc_quiz_feedback_card").fetchSemanticsNodes().size)
    composeTestRule.onNodeWithTag("hc_quiz_opt_0").performScrollTo().performClick()
    composeTestRule.onNodeWithTag("hc_quiz_submit_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("hc_quiz_feedback_card").performScrollTo().assertIsDisplayed()

    // Navigate to Live Editor tab & verify HTML/CSS tabs, Run, Viewport, and Fullscreen preview
    composeTestRule.onNodeWithTag("html_css_tab_editor").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("hc_editor_tab_html").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("hc_editor_tab_css").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(HtmlCssTech.CSS, vm.uiState.value.editorState.activeCodeTab)

    composeTestRule.onNodeWithTag("hc_editor_tab_html").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("hc_editor_code_input").performScrollTo().performTextReplacement("<section><h1>Live Heading</h1></section>")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("hc_editor_run_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()

    assertTrue(
      "Expected <h1>Live Heading</h1> in doc; html=${vm.uiState.value.editorState.htmlCode}",
      vm.uiState.value.editorState.renderedDocument.contains("<h1>Live Heading</h1>")
    )
    composeTestRule.onNodeWithTag("hc_live_webview_container").performScrollTo().assertIsDisplayed()

    composeTestRule.onNodeWithTag("hc_viewport_tablet").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(HtmlCssPreviewViewport.TABLET, vm.uiState.value.editorState.viewportMode)

    composeTestRule.onNodeWithTag("hc_editor_fullscreen_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("hc_fullscreen_preview_dialog").assertIsDisplayed()

    composeTestRule.onNodeWithTag("hc_editor_close_fullscreen_btn").performClick()
    composeTestRule.waitForIdle()
    assertFalse(vm.uiState.value.editorState.isFullScreenPreview)
  }
}
