package com.example

import android.app.Application
import android.os.Looper
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.test.core.app.ApplicationProvider
import com.example.data.JavaFrameworksData
import com.example.data.JavaHistoryAndOverviewData
import com.example.data.JavaInterviewData
import com.example.data.JavaLessonsAdvancedPart1
import com.example.data.JavaLessonsAdvancedPart2
import com.example.data.JavaLessonsAdvancedPart3
import com.example.data.JavaLessonsAdvancedPart4
import com.example.data.JavaLessonsAdvancedPart5
import com.example.data.JavaLessonsAdvancedPart6
import com.example.data.JavaLessonsBeginnerPart1
import com.example.data.JavaLessonsBeginnerPart2
import com.example.data.JavaLessonsBeginnerPart3
import com.example.data.JavaLessonsIntermediatePart1
import com.example.data.JavaLessonsIntermediatePart2
import com.example.data.JavaLessonsIntermediatePart3
import com.example.data.JavaMiniProjectsData
import com.example.data.JavaPracticeProblemsData
import com.example.data.JavaProgramsPart1Data
import com.example.data.JavaProgramsPart2Data
import com.example.data.JavaProgressDataStore
import com.example.data.JavaQuizQuestionsData
import com.example.model.CSavedProgram
import com.example.model.CompilerLanguage
import com.example.model.JavaCompilerUiState
import com.example.model.JavaCourseTab
import com.example.model.JavaLevel
import com.example.model.JavaPracticeHistoryEntry
import com.example.model.JavaProgramCategory
import com.example.model.Screen
import com.example.network.Judge0CompilerService
import com.example.ui.components.CodeEditorHelpers
import com.example.ui.components.CodeSyntaxVisualTransformation
import com.example.ui.screens.JavaCourseHubScreen
import com.example.ui.viewmodel.JavaCourseViewModel
import com.example.ui.viewmodel.PbrainViewModel
import kotlinx.coroutines.delay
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
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class JavaCourseModuleTest {

  @get:Rule
  val composeTestRule = createComposeRule()

  @Test
  fun `verify 25 intro topics Java 25 LTS and Java 27 timeline and 188 structured lessons`() {
    val info = JavaHistoryAndOverviewData.info
    assertEquals(25, info.introTopics.size)
    assertEquals((1..25).toList(), info.introTopics.map { it.number })
    assertTrue(info.introTopics.all { it.title.isNotBlank() && it.summary.isNotBlank() && it.keyPoints.isNotEmpty() })

    val versionNames = info.versionsTimeline.map { it.version }
    assertTrue(versionNames.any { it.contains("8") })
    assertTrue(versionNames.any { it.contains("11") })
    assertTrue(versionNames.any { it.contains("17") })
    assertTrue(versionNames.any { it.contains("21") })
    assertTrue(versionNames.any { it.contains("25") && it.contains("LTS") })
    assertTrue(versionNames.any { it.contains("27") })
    assertTrue(info.defaultTargetVersion.contains("25"))
    assertTrue(info.latestFeatureVersion.contains("27"))
    assertTrue(info.ltsExplanation.isNotBlank())
    assertTrue(info.editions.any { it.edition.contains("SE") })
    assertTrue(info.editions.any { it.edition.contains("Jakarta EE") })
    assertTrue(info.editions.any { it.edition.contains("ME") })
    assertEquals(3, info.jdkJreJvmBreakdown.size)
    assertTrue(info.jvmArchitectureSteps.isNotEmpty())
    assertTrue(info.javaVsJavascript.isNotEmpty())
    assertTrue(info.features.isNotEmpty() && info.advantages.isNotEmpty() && info.disadvantages.isNotEmpty())
    assertTrue(info.applications.isNotEmpty() && info.careerOpportunities.isNotEmpty())
    assertTrue(info.whyStudentsLearn.isNotEmpty() && info.jdkAndIdeSetup.isNotEmpty())

    val beginner =
      JavaLessonsBeginnerPart1.lessons + JavaLessonsBeginnerPart2.lessons + JavaLessonsBeginnerPart3.lessons
    val intermediate =
      JavaLessonsIntermediatePart1.lessons + JavaLessonsIntermediatePart2.lessons + JavaLessonsIntermediatePart3.lessons
    val advanced =
      JavaLessonsAdvancedPart1.lessons + JavaLessonsAdvancedPart2.lessons + JavaLessonsAdvancedPart3.lessons +
        JavaLessonsAdvancedPart4.lessons + JavaLessonsAdvancedPart5.lessons + JavaLessonsAdvancedPart6.lessons
    val allLessons = beginner + intermediate + advanced

    assertEquals(48, beginner.size)
    assertEquals(40, intermediate.size)
    assertEquals(100, advanced.size)
    assertEquals(188, allLessons.size)
    assertEquals(188, allLessons.map { it.id }.toSet().size)

    allLessons.forEach { lesson ->
      assertTrue("Blank introduction in ${lesson.id}", lesson.introduction.isNotBlank())
      assertTrue("Blank definition in ${lesson.id}", lesson.definition.isNotBlank())
      assertTrue("Blank explanation in ${lesson.id}", lesson.detailedExplanation.isNotBlank())
      assertTrue("Empty points in ${lesson.id}", lesson.importantPoints.isNotEmpty())
      assertTrue("Blank syntax in ${lesson.id}", lesson.syntax.isNotBlank())
      assertTrue("Blank exampleSummary in ${lesson.id}", lesson.exampleSummary.isNotBlank())
      assertTrue("Blank program in ${lesson.id}", lesson.workingProgram.isNotBlank())
      assertTrue("Blank expectedOutput in ${lesson.id}", lesson.expectedOutput.isNotBlank())
      assertTrue("Empty lineByLine in ${lesson.id}", lesson.lineByLineExplanation.isNotEmpty())
      assertTrue("Empty applications in ${lesson.id}", lesson.realWorldApplications.isNotEmpty())
      assertTrue("Empty commonErrors in ${lesson.id}", lesson.commonErrors.isNotEmpty())
      assertTrue("Empty practiceQuestions in ${lesson.id}", lesson.practiceQuestions.isNotEmpty())
      assertEquals("Invalid MCQ options in ${lesson.id}", 4, lesson.mcq.options.size)
      assertTrue("Invalid correctIndex in ${lesson.id}", lesson.mcq.correctIndex in 0..3)
    }
  }

  @Test
  fun `verify 100 programs 10 projects 12 frameworks 12 practice 45 quizzes and 110 interview Qs`() {
    val programs = JavaProgramsPart1Data.programs + JavaProgramsPart2Data.programs
    assertEquals(100, programs.size)
    assertEquals((1..100).toList(), programs.map { it.number })
    JavaProgramCategory.entries.forEach { cat ->
      assertTrue("Missing programs for $cat", programs.any { it.category == cat })
    }
    assertTrue(programs.all { it.sourceCode.isNotBlank() && it.expectedOutput.isNotBlank() })

    val projects = JavaMiniProjectsData.projects
    assertEquals(10, projects.size)
    assertEquals((1..10).toList(), projects.map { it.number })
    assertTrue(projects.all {
      it.requirements.isNotEmpty() && it.sourceCode.isNotBlank() && it.stepByStepExplanation.isNotEmpty()
    })

    val frameworks = JavaFrameworksData.frameworks
    assertEquals(12, frameworks.size)
    assertEquals((1..12).toList(), frameworks.map { it.number })
    val fwNames = frameworks.joinToString(" ") { it.name }
    listOf("JDBC", "Servlet", "JSP", "Spring", "Spring Boot", "Hibernate", "Jakarta EE", "Android", "JavaFX", "Maven", "Gradle", "JUnit").forEach {
      assertTrue("Missing framework $it", fwNames.contains(it, ignoreCase = true))
    }
    assertTrue(frameworks.all { it.coreVsExternalNote.isNotBlank() && it.codeExample.isNotBlank() })

    val practice = JavaPracticeProblemsData.practiceProblems
    assertEquals(12, practice.size)
    assertTrue(practice.all { it.starterCode.isNotBlank() && it.testCases.size == 3 })

    val quizzes = JavaQuizQuestionsData.quizQuestions
    assertEquals(45, quizzes.size)
    JavaLevel.entries.forEach { lvl ->
      assertEquals(15, quizzes.count { it.level == lvl })
    }

    val interview = JavaInterviewData.questions
    assertEquals(110, interview.size)
    assertEquals((1..110).toList(), interview.map { it.number })
    assertTrue(JavaInterviewData.categories.contains("All"))
    assertTrue(JavaInterviewData.categories.size >= 20)
  }

  @Test
  fun `verify live Judge0 Java execution custom classes File IO serialization mini project errors and practice grading`() = runBlocking {
    // 1. Default Scanner greeting program
    val greetRes = Judge0CompilerService.executeProgram(
      CompilerLanguage.JAVA,
      JavaCompilerUiState.DEFAULT_JAVA_PROGRAM,
      JavaCompilerUiState.DEFAULT_JAVA_STDIN
    )
    assertTrue("Default Scanner demo failed: ${greetRes.compilerError} ${greetRes.runtimeError}", greetRes.success)
    assertTrue("Expected Welcome to Pbrain Manya in '${greetRes.output}'", greetRes.output.contains("Welcome to Pbrain Manya"))

    // 2. Package + custom public class normalization
    delay(250L)
    val customClassRes = Judge0CompilerService.executeProgram(
      CompilerLanguage.JAVA,
      """package com.pbrain.demo;
public class StudentPortal {
    public static void main(String[] args) {
        System.out.println("Normalized StudentPortal Running");
    }
}""",
      ""
    )
    assertTrue("Custom class normalization failed: ${customClassRes.compilerError}", customClassRes.success)
    assertEquals("Normalized StudentPortal Running", customClassRes.output.trim())

    // 3. NIO.2 File I/O (java_p_096) & Serialization (java_p_097)
    val programs = JavaProgramsPart1Data.programs + JavaProgramsPart2Data.programs
    delay(250L)
    val fileProg = programs.first { it.id == "java_p_096" }
    val resFile = Judge0CompilerService.executeProgram(CompilerLanguage.JAVA, fileProg.sourceCode, fileProg.sampleStdin)
    assertTrue("Java NIO.2 file program failed: ${resFile.compilerError} ${resFile.runtimeError}", resFile.success)
    assertEquals(fileProg.expectedOutput.trim(), resFile.output.trim())

    delay(250L)
    val serProg = programs.first { it.id == "java_p_097" }
    val resSer = Judge0CompilerService.executeProgram(CompilerLanguage.JAVA, serProg.sourceCode, serProg.sampleStdin)
    assertTrue("Java serialization program failed: ${resSer.compilerError} ${resSer.runtimeError}", resSer.success)
    assertEquals(serProg.expectedOutput.trim(), resSer.output.trim())

    // 4. Mini project #1
    delay(250L)
    val proj1 = JavaMiniProjectsData.projects.first { it.id == "java_proj_01" }
    val resProj = Judge0CompilerService.executeProgram(CompilerLanguage.JAVA, proj1.sourceCode, proj1.sampleStdin)
    assertTrue("Mini project #1 failed: ${resProj.compilerError} ${resProj.runtimeError}", resProj.success)
    assertTrue(resProj.output.contains("Topper: Kiran (95.0)"))

    // 5. Compilation error handling
    delay(250L)
    val badSyntax = Judge0CompilerService.executeProgram(
      CompilerLanguage.JAVA,
      "public class Main { public static void main(String[] args) { System.out.println(\"oops\" } }",
      ""
    )
    assertFalse("Invalid Java syntax should fail compilation", badSyntax.success)
    assertTrue(badSyntax.compilerError.isNotBlank() || badSyntax.runtimeError.isNotBlank())

    // 6. Runtime exception handling
    delay(250L)
    val runtimeErr = Judge0CompilerService.executeProgram(
      CompilerLanguage.JAVA,
      "public class Main { public static void main(String[] args) { System.out.println(10 / 0); } }",
      ""
    )
    assertFalse("Division by zero should fail at runtime", runtimeErr.success)
    assertTrue("Expected ArithmeticException in '${runtimeErr.runtimeError}'", runtimeErr.runtimeError.contains("ArithmeticException"))

    // 7. Live JavaCourseViewModel 3-case practice grading + batch stdin runner
    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = JavaCourseViewModel(app)
    vm.selectPracticeProblem("java_prac_01")
    vm.submitPracticeCode()
    var waited = 0
    while (vm.uiState.value.isPracticeRunning && waited < 90) {
      Shadows.shadowOf(Looper.getMainLooper()).idle()
      delay(400L)
      waited++
    }
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertFalse(vm.uiState.value.isPracticeRunning)
    assertEquals(3, vm.uiState.value.practiceEvaluations.size)
    assertTrue(
      "Expected all 3 Java practice test cases to pass, status=${vm.uiState.value.practiceRunStatus}, evals=${vm.uiState.value.practiceEvaluations}",
      vm.uiState.value.practiceEvaluations.all { it.passed }
    )

    vm.runBatchInputs()
    waited = 0
    while (vm.uiState.value.compilerState.isBatchRunning && waited < 90) {
      Shadows.shadowOf(Looper.getMainLooper()).idle()
      delay(400L)
      waited++
    }
    Shadows.shadowOf(Looper.getMainLooper()).idle()
    assertFalse(vm.uiState.value.compilerState.isBatchRunning)
    assertEquals(2, vm.uiState.value.compilerState.batchResults.size)
    assertTrue(vm.uiState.value.compilerState.batchResults.all { it.success && it.output.contains("Welcome to Pbrain") })
  }

  @Test
  fun `verify JavaProgressDataStore persistence across lessons programs projects frameworks practice quizzes and saved code`() = runBlocking {
    val app = ApplicationProvider.getApplicationContext<Application>()
    val store = JavaProgressDataStore(app)

    store.toggleJavaLessonCompleted("java_b_01")
    store.toggleJavaProgramCompleted("java_p_001")
    store.toggleJavaProjectCompleted("java_proj_01")
    store.toggleJavaFrameworkExplored("fw_jdbc")
    store.recordJavaPracticeAttempt(
      JavaPracticeHistoryEntry("java_prac_01", "Sum of Two Integers", 3, 3, System.currentTimeMillis())
    )
    store.recordJavaQuizResult("java_qb_01", isCorrect = true)
    store.updateJavaQuizBestScore(JavaLevel.BEGINNER, 14)
    val customProg = CSavedProgram(
      id = "saved_java_test_1",
      title = "Hello Java 25",
      code = "public class Main { public static void main(String[] a) { System.out.println(\"Hi\"); } }",
      stdin = "",
      savedAtMillis = System.currentTimeMillis(),
      languageId = CompilerLanguage.JAVA.id
    )
    store.saveJavaProgram(customProg)

    val saved = withTimeout(3000) {
      store.javaProgressFlow.first {
        it.completedLessonIds.contains("java_b_01") &&
          it.completedProgramIds.contains("java_p_001") &&
          it.completedProjectIds.contains("java_proj_01") &&
          it.exploredFrameworkIds.contains("fw_jdbc") &&
          it.solvedPracticeIds.contains("java_prac_01") &&
          it.correctQuizIds.contains("java_qb_01") &&
          it.beginnerQuizBest == 14 &&
          it.savedPrograms.any { p -> p.id == "saved_java_test_1" }
      }
    }
    assertEquals(14, saved.beginnerQuizBest)

    store.deleteJavaSavedProgram("saved_java_test_1")
    val afterDelete = withTimeout(3000) {
      store.javaProgressFlow.first { it.savedPrograms.none { p -> p.id == "saved_java_test_1" } }
    }
    assertFalse(afterDelete.savedPrograms.any { it.id == "saved_java_test_1" })
  }

  @Test
  fun `verify Pbrain routing JavaCourseHubScreen 9 tabs lessons MCQ Frameworks Interview Quiz and Compiler UI`() {
    val pbrainVm = PbrainViewModel()
    val javaTopic = pbrainVm.allTopics.first { it.id == "lang_java" }
    pbrainVm.openTopic(javaTopic)
    assertTrue(pbrainVm.uiState.value.currentScreen is Screen.JavaCourse)

    // Auto-indentation & Java syntax highlighter
    val prev = TextFieldValue("public class Main {", TextRange(19))
    val next = TextFieldValue("public class Main {\n", TextRange(20))
    val indented = CodeEditorHelpers.applyAutoIndentation(prev, next)
    assertEquals("public class Main {\n    ", indented.text)
    val highlighted = CodeSyntaxVisualTransformation(CompilerLanguage.JAVA)
      .filter(AnnotatedString("public sealed interface Shape permits Circle {}"))
    assertEquals("public sealed interface Shape permits Circle {}", highlighted.text.text)

    val app = ApplicationProvider.getApplicationContext<Application>()
    val vm = JavaCourseViewModel(app)

    composeTestRule.setContent {
      JavaCourseHubScreen(
        initialTab = JavaCourseTab.HOME,
        onNavigateBack = {},
        javaCourseViewModel = vm
      )
    }
    composeTestRule.waitForIdle()

    // Home displays resume CTA & Java 25 LTS badge
    composeTestRule.onNodeWithTag("java_resume_lesson_button").assertIsDisplayed()
    composeTestRule.onNodeWithText("Java 25 LTS").assertIsDisplayed()

    // Navigate to Lessons tab & test hidden-until-submit MCQ + Next Lesson
    composeTestRule.onNodeWithTag("java_tab_lessons").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("java_active_lesson_title").performScrollTo().assertIsDisplayed()
    composeTestRule.onAllNodesWithTag("java_lesson_mcq_feedback").assertCountEquals(0)
    composeTestRule.onNodeWithTag("java_lesson_mcq_opt_0").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("java_lesson_mcq_submit").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("java_lesson_mcq_feedback").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithTag("java_next_lesson_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals("java_b_02", vm.uiState.value.selectedLessonId)

    // Navigate to Frameworks tab and verify Core Java vs External Framework clarity
    composeTestRule.onNodeWithTag("java_tab_frameworks").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("java_active_fw_title").performScrollTo().assertIsDisplayed()
    composeTestRule.onNodeWithText("Core Java vs External Library").performScrollTo().assertIsDisplayed()

    // Navigate to Mini Projects and launch Project #1 into Compiler
    composeTestRule.onNodeWithTag("java_tab_projects").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("java_project_run_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals(JavaCourseTab.COMPILER, vm.uiState.value.activeTab)
    assertTrue(vm.uiState.value.compilerState.code.contains("record Student"))

    // Verify Compiler clear + empty validation
    composeTestRule.onNodeWithTag("java_compiler_clear_code_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertEquals("", vm.uiState.value.compilerState.code)
    composeTestRule.onNodeWithTag("java_compiler_run_button").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    assertTrue(vm.uiState.value.compilerState.compilerError.contains("empty", ignoreCase = true))

    // Navigate to Quizzes & verify hidden explanation until Submit Answer
    composeTestRule.onNodeWithTag("java_tab_quiz").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    val firstQuizId = vm.allQuizQuestions.first().id
    composeTestRule.onNodeWithTag("java_quiz_score_text").assertIsDisplayed()
    composeTestRule.onAllNodesWithTag("java_quiz_${firstQuizId}_explanation").assertCountEquals(0)
    composeTestRule.onNodeWithTag("java_quiz_${firstQuizId}_opt_0").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("java_quiz_${firstQuizId}_submit").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("java_quiz_${firstQuizId}_explanation").performScrollTo().assertIsDisplayed()

    // Navigate to Interview Q&A & verify search filters to Java 25 LTS question
    composeTestRule.onNodeWithTag("java_tab_interview").performScrollTo().performClick()
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("java_interview_list").assertIsDisplayed()
    composeTestRule.onNodeWithTag("java_interview_search").assertIsDisplayed()
    composeTestRule.onNodeWithTag("pbrain_search_input").performTextReplacement("Scoped Values")
    composeTestRule.waitForIdle()
    composeTestRule.onNodeWithTag("java_iq_card_java_iq_075").assertIsDisplayed()
  }
}
