package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.CCourseModulesPart1
import com.example.data.CCourseModulesPart2
import com.example.data.CCourseProgramsData
import com.example.data.CCourseTestsData
import com.example.data.PbrainRepository
import com.example.model.CCourseTab
import com.example.model.CExerciseLevel
import com.example.model.CQuestionType
import com.example.model.DsaCourseTab
import com.example.model.MindFreshTab
import com.example.model.PracticeMode
import com.example.model.QuizMode
import com.example.model.Screen
import com.example.ui.viewmodel.CCourseViewModel
import com.example.ui.viewmodel.PbrainViewModel
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.test.swipeUp
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import com.example.data.CProgressDataStore
import com.example.model.CompilerLanguage
import com.example.ui.components.CodeEditorHelpers
import com.example.ui.components.CodeSyntaxVisualTransformation
import com.example.ui.components.PbrainBottomBar
import com.example.ui.screens.CCompilerTab
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LearnScreen
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeout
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
class ExampleRobolectricTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `read string from context`() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val appName = context.getString(R.string.app_name)
    assertEquals("Pbrain", appName)
  }

  @Test
  fun `verify featured programming languages and tracks present in repository`() {
    val langIds = PbrainRepository.programmingLanguages.map { it.id }
    assertEquals(
      listOf("lang_c", "lang_cpp", "lang_python", "lang_java", "lang_html_css", "cyber_security"),
      langIds
    )

    val allIds = PbrainRepository.topics.map { it.id }
    assertTrue(allIds.contains("linux"))
    assertTrue(allIds.contains("r_programming"))
    assertTrue(allIds.contains("data_science"))
    assertTrue(allIds.contains("machine_learning"))
    assertTrue(allIds.contains("ai"))
    assertFalse(allIds.contains("sql_dbms"))
    assertTrue(allIds.contains("campus_prep"))
  }

  @Test
  fun `verify search filtering and zone navigation in ViewModel`() {
    val viewModel = PbrainViewModel()
    viewModel.onSearchQueryChanged("Python")
    val filtered = viewModel.getFilteredTopics()
    assertTrue(filtered.any { it.title == "Python" })

    viewModel.navigateTo(Screen.CodingPractice(PracticeMode.FIND_THE_BUG))
    assertEquals(PracticeMode.FIND_THE_BUG, viewModel.uiState.value.activePracticeMode)

    viewModel.navigateTo(Screen.Quiz(QuizMode.DAILY_CHALLENGE))
    assertEquals(QuizMode.DAILY_CHALLENGE, viewModel.uiState.value.quizState.mode)

    viewModel.navigateTo(Screen.MindFresh(MindFreshTab.MEMORY_GAME))
    assertEquals(MindFreshTab.MEMORY_GAME, viewModel.uiState.value.activeMindFreshTab)

    viewModel.navigateTo(Screen.CCourse())
    assertTrue(viewModel.uiState.value.currentScreen is Screen.CCourse)
  }

  @Test
  fun `verify complete C course curriculum programs and tests`() {
    val allModules = CCourseModulesPart1.modules + CCourseModulesPart2.modules
    assertEquals(13, allModules.size)
    assertEquals((1..13).toList(), allModules.map { it.number })
    assertTrue(allModules.all { mod ->
      mod.topics.isNotEmpty() && mod.topics.all {
        it.englishExplanation.isNotBlank() && it.kannadaMeaning.isNotBlank()
      }
    })

    val programs = CCourseProgramsData.programs
    assertEquals(20, programs.size)
    assertEquals((1..20).toList(), programs.map { it.number })

    val questions = CCourseTestsData.questions
    CExerciseLevel.entries.forEach { level ->
      assertTrue("Missing questions for $level", questions.any { it.level == level })
    }
    CQuestionType.entries.forEach { type ->
      assertTrue("Missing questions for $type", questions.any { it.type == type })
    }
    assertEquals(10, questions.count { it.level == CExerciseLevel.FINAL_TEST })
  }

  @Test
  fun `verify C compiler state transitions and progress tracking in CCourseViewModel`() = runBlocking(Dispatchers.IO) {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val cVm = CCourseViewModel(app)

    val sample = cVm.programs.first { it.number == 2 }
    cVm.openCodeInCompiler(sample.title, sample.sourceCode, sample.sampleStdin)

    assertEquals(CCourseTab.COMPILER, cVm.uiState.value.activeTab)
    assertEquals(sample.sourceCode, cVm.uiState.value.compilerState.code)
    assertEquals(sample.sampleStdin, cVm.uiState.value.compilerState.stdin)

    cVm.updateCompilerCode("int main() { return 0; }")
    assertEquals("int main() { return 0; }", cVm.uiState.value.compilerState.code)

    cVm.resetCompilerCode()
    assertEquals(sample.sourceCode, cVm.uiState.value.compilerState.code)

    cVm.clearCompilerOutput()
    assertEquals("", cVm.uiState.value.compilerState.programOutput)
    assertEquals("", cVm.uiState.value.compilerState.compilerError)

    val store = CProgressDataStore(app)
    store.markLessonCompleted("m1_t1")
    store.toggleProgramCompleted("cp_1")
    val savedProgress = withTimeout(3000) {
      store.progressFlow.first {
        it.completedLessonIds.contains("m1_t1") && it.completedProgramIds.contains("cp_1")
      }
    }
    assertTrue(savedProgress.completedLessonIds.contains("m1_t1"))
    assertTrue(savedProgress.completedProgramIds.contains("cp_1"))

    store.toggleLessonCompleted("m1_t1")
    val toggledOff = withTimeout(3000) {
      store.progressFlow.first { !it.completedLessonIds.contains("m1_t1") }
    }
    assertFalse(toggledOff.completedLessonIds.contains("m1_t1"))
  }

  @Test
  fun `verify multi-step backstack and unified topic routing in PbrainViewModel`() {
    val vm = PbrainViewModel()
    assertEquals(Screen.Home, vm.uiState.value.currentScreen)
    assertFalse(vm.navigateBack())

    vm.navigateFromBottomBar(Screen.Learn)
    assertEquals(Screen.Learn, vm.uiState.value.currentScreen)

    val cTopic = vm.allTopics.first { it.id == "lang_c" }
    vm.openTopic(cTopic)
    assertTrue(vm.uiState.value.currentScreen is Screen.CCourse)

    assertTrue(vm.navigateBack())
    assertEquals(Screen.Learn, vm.uiState.value.currentScreen)

    assertTrue(vm.navigateBack())
    assertEquals(Screen.Home, vm.uiState.value.currentScreen)

    vm.navigateFromBottomBar(Screen.Profile)
    val prepTopic = vm.allTopics.first { it.id == "campus_prep" }
    vm.openTopic(prepTopic)
    assertEquals(Screen.InterviewPrep, vm.uiState.value.currentScreen)
    assertTrue(vm.navigateBack())
    assertEquals(Screen.Profile, vm.uiState.value.currentScreen)

    vm.navigateFromBottomBar(Screen.Home)
    assertEquals(listOf(Screen.Home), vm.uiState.value.backStack)
  }

  @Test
  fun `verify bottom navigation bar and back button UI clicks`() {
    val vm = PbrainViewModel()
    composeTestRule.setContent {
      val state = vm.uiState.value
      PbrainBottomBar(
        currentScreen = state.currentScreen,
        onNavigate = { vm.navigateFromBottomBar(it) }
      )
    }

    composeTestRule.onNodeWithTag("nav_learn").performClick()
    composeTestRule.waitForIdle()
    assertEquals(Screen.Learn, vm.uiState.value.currentScreen)

    composeTestRule.onNodeWithTag("nav_practice").performClick()
    composeTestRule.waitForIdle()
    assertTrue(vm.uiState.value.currentScreen is Screen.CodingPractice)

    composeTestRule.onNodeWithTag("nav_progress").performClick()
    composeTestRule.waitForIdle()
    assertEquals(Screen.Progress, vm.uiState.value.currentScreen)

    composeTestRule.onNodeWithTag("nav_profile").performClick()
    composeTestRule.waitForIdle()
    assertEquals(Screen.Profile, vm.uiState.value.currentScreen)

    composeTestRule.onNodeWithTag("nav_home").performClick()
    composeTestRule.waitForIdle()
    assertEquals(Screen.Home, vm.uiState.value.currentScreen)
  }

  @Test
  fun `verify TopAppBar back button returns to previous screen`() {
    val vm = PbrainViewModel()
    vm.navigateFromBottomBar(Screen.Learn)
    composeTestRule.setContent {
      LearnScreen(
        viewModel = vm,
        uiState = vm.uiState.value
      )
    }

    composeTestRule.onNodeWithTag("learn_back_button").performClick()
    composeTestRule.waitForIdle()
    assertEquals(Screen.Home, vm.uiState.value.currentScreen)
  }

  @Test
  fun `verify HomeScreen scrolls smoothly down through all sections and back up`() {
    val vm = PbrainViewModel()
    composeTestRule.setContent {
      HomeScreen(
        viewModel = vm,
        uiState = vm.uiState.value
      )
    }
    composeTestRule.waitForIdle()

    // Top sections are visible initially
    composeTestRule.onNodeWithTag("pbrain_title_header").assertIsDisplayed()
    composeTestRule.onNodeWithTag("hero_banner_card").assertIsDisplayed()

    // Scroll down to Programming Languages, Practice Zone, Quiz Zone, Mind Fresh, and Your Progress
    composeTestRule.onNodeWithTag("programming_languages_row").performScrollTo()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("programming_languages_row").assertIsDisplayed()

    composeTestRule.onNodeWithTag("home_dsa_practice_card").performScrollTo()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_dsa_practice_card").assertIsDisplayed()

    composeTestRule.onNodeWithTag("home_quiz_zone_card").performScrollTo()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("home_quiz_zone_card").assertIsDisplayed()

    composeTestRule.onNodeWithTag("mind_fresh_card").performScrollTo()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("mind_fresh_card").assertIsDisplayed()

    composeTestRule.onNodeWithTag("your_progress_card").performScrollTo()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("your_progress_card").assertIsDisplayed()

    // Touch swipe down to scroll back up and confirm top sections remain accessible
    composeTestRule.onNodeWithTag("home_content_list").performTouchInput { swipeDown() }
    composeTestRule.onNodeWithTag("pbrain_title_header").performScrollTo()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("pbrain_title_header").assertIsDisplayed()

    // Touch swipe up over the page also scrolls down smoothly
    composeTestRule.onNodeWithTag("home_content_list").performTouchInput { swipeUp() }
    composeTestRule.waitForIdle()
  }

  @Test
  fun `verify main dashboard displays categorized learning cards and omits removed home sections`() {
    val vm = PbrainViewModel()
    composeTestRule.setContent {
      HomeScreen(
        viewModel = vm,
        uiState = vm.uiState.value
      )
    }
    composeTestRule.waitForIdle()

    val categoryTags = listOf(
      "category_card_languages",
      "category_card_ai",
      "category_card_linux"
    )
    categoryTags.forEach { tag ->
      composeTestRule.onNodeWithTag(tag).performScrollTo()
      composeTestRule.waitForIdle()
      composeTestRule.onNodeWithTag(tag).assertIsDisplayed()
    }

    val removedHomeTags = listOf(
      "category_card_interview_prep",
      "home_campus_interview_section",
      "quiz_zone_row",
      "card_programming_mcqs",
      "card_quick_quiz",
      "card_daily_challenge"
    )
    removedHomeTags.forEach { tag ->
      composeTestRule.onNodeWithTag(tag).assertDoesNotExist()
    }

    // Verify click navigation for each remaining categorized learning card
    composeTestRule.onNodeWithTag("category_card_languages").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(Screen.Learn, vm.uiState.value.currentScreen)
    assertEquals("Languages", vm.uiState.value.activeLearnFilter)

    composeTestRule.onNodeWithTag("category_card_ai").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    val aiScreen = vm.uiState.value.currentScreen
    assertTrue(aiScreen is Screen.AiCourse)

    composeTestRule.onNodeWithTag("category_card_linux").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    val linuxScreen = vm.uiState.value.currentScreen
    assertTrue(linuxScreen is Screen.LinuxCourse)
  }

  @Test
  fun `verify restored home practice zone omits hub and navigates all cards`() {
    val vm = PbrainViewModel()
    composeTestRule.setContent {
      HomeScreen(
        viewModel = vm,
        uiState = vm.uiState.value
      )
    }
    composeTestRule.waitForIdle()

    val removedHubTags = listOf(
      "coding_practice_hub_card",
      "hub_see_all_btn",
      "home_hub_quick_start_btn",
      "home_daily_challenge_card",
      "hub_coding_journey_card",
      "hub_search_input",
      "hub_lang_c",
      "hub_lang_python",
      "hub_lang_sql_dbms",
      "hub_lang_ai"
    )
    removedHubTags.forEach { tag ->
      composeTestRule.onNodeWithTag(tag).assertDoesNotExist()
    }

    composeTestRule.onNodeWithTag("practice_zone_row").assertDoesNotExist()
    composeTestRule.onNodeWithTag("card_coding_problems").assertDoesNotExist()
    composeTestRule.onNodeWithTag("card_find_bug").assertDoesNotExist()
    composeTestRule.onNodeWithTag("card_guess_output").assertDoesNotExist()

    composeTestRule.onNodeWithTag("home_dsa_practice_card").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(Screen.DsaCourse(initialTab = DsaCourseTab.PRACTICE), vm.uiState.value.currentScreen)

    // Verify all three practice modes remain accessible via dedicated Practice Zone routes
    vm.navigateTo(Screen.CodingPractice(PracticeMode.CODING_PROBLEMS))
    assertEquals(Screen.CodingPractice(PracticeMode.CODING_PROBLEMS), vm.uiState.value.currentScreen)
    vm.navigateTo(Screen.CodingPractice(PracticeMode.FIND_THE_BUG))
    assertEquals(Screen.CodingPractice(PracticeMode.FIND_THE_BUG), vm.uiState.value.currentScreen)
    vm.navigateTo(Screen.CodingPractice(PracticeMode.GUESS_THE_OUTPUT))
    assertEquals(Screen.CodingPractice(PracticeMode.GUESS_THE_OUTPUT), vm.uiState.value.currentScreen)
  }

  @Test
  @Config(sdk = [36], qualifiers = "w411dp-h891dp")
  fun `verify multi-language compiler UI controls syntax highlighting and auto indentation`() {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val cVm = CCourseViewModel(app)

    // Auto-indentation preserves leading spaces and adds 4 spaces after opening brace
    val prev = TextFieldValue("int main() {", TextRange(12))
    val next = TextFieldValue("int main() {\n", TextRange(13))
    val indented = CodeEditorHelpers.applyAutoIndentation(prev, next)
    assertEquals("int main() {\n    ", indented.text)
    assertEquals(17, indented.selection.start)

    // Syntax highlighter preserves exact character offsets
    val transformed = CodeSyntaxVisualTransformation(CompilerLanguage.PYTHON)
      .filter(AnnotatedString("def add(a): return a + 1"))
    assertEquals("def add(a): return a + 1", transformed.text.text)

    cVm.selectCompilerLanguage(CompilerLanguage.PYTHON)
    assertEquals(CompilerLanguage.PYTHON, cVm.uiState.value.compilerState.selectedLanguage)
    assertTrue(cVm.uiState.value.compilerState.code.contains("print"))

    composeTestRule.setContent {
      val state = cVm.uiState.value
      CCompilerTab(
        compilerState = state.compilerState,
        samplePrograms = cVm.programs,
        savedPrograms = state.progress.savedPrograms,
        onSelectLanguage = { cVm.selectCompilerLanguage(it) },
        onCodeChange = { cVm.updateCompilerCode(it) },
        onClearCodeClick = { cVm.clearCompilerCode() },
        onStdinChange = { cVm.updateCompilerStdin(it) },
        onRunClick = { cVm.runCompilerCode() },
        onResetClick = { cVm.resetCompilerCode() },
        onClearOutputClick = { cVm.clearCompilerOutput() },
        onSelectSample = { t, c, s -> cVm.openCodeInCompiler(t, c, s) },
        onSaveProgram = { cVm.saveCurrentProgram(it) },
        onLoadSavedProgram = { cVm.loadSavedProgram(it) },
        onDeleteSavedProgram = { cVm.deleteSavedProgram(it) }
      )
    }
    composeTestRule.waitForIdle()

    composeTestRule.onNodeWithTag("compiler_languages_row").assertIsDisplayed()
    composeTestRule.onNodeWithTag("compiler_line_numbers").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("compiler_code_editor").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("compiler_copy_code_button").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("compiler_clear_code_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals("", cVm.uiState.value.compilerState.code)

    // Running empty code shows immediate validation error
    composeTestRule.onNodeWithTag("compiler_run_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(cVm.uiState.value.compilerState.compilerError.contains("empty", ignoreCase = true))
  }
}
