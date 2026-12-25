package com.example.model

import com.example.network.GeneratedDataTable
import com.example.network.GeneratedPlotImage
import com.example.network.GeneratedPlotlyChart
import com.example.network.InteractiveSessionState

enum class CCourseTab(val label: String) {
  HOME("Home"),
  LESSONS("Lessons"),
  PROGRAMS("Programs"),
  // Retained solely for source compatibility with external callers outside the authorized file list.
  PROJECTS("Mini Projects"),
  PRACTICE("Practice"),
  QUIZ("Quizzes"),
  INTERVIEW("Interview Q&A"),
  COMPILER("C Compiler");

  fun toPrimaryNavigationTab(): CCourseTab =
    if (this in navigationTabs) this else HOME

  companion object {
    val navigationTabs: List<CCourseTab> = listOf(HOME, LESSONS, PROGRAMS)
  }
}

enum class CExerciseLevel(val label: String) {
  BEGINNER("Beginner"),
  INTERMEDIATE("Intermediate"),
  ADVANCED("Advanced"),
  FINAL_TEST("Final C Test")
}

enum class CQuestionType(val label: String) {
  MCQ("MCQ"),
  FILL_BLANK("Fill in the Blank"),
  FIND_OUTPUT("Find the Output"),
  DEBUGGING("Debugging"),
  CODING_CHALLENGE("Coding Challenge")
}

data class CLessonTopic(
  val id: String,
  val title: String,
  val englishExplanation: String,
  val kannadaMeaning: String,
  val codeExample: String? = null,
  val expectedOutput: String? = null,
  val sampleStdin: String = ""
)

data class CModule(
  val id: String,
  val number: Int,
  val title: String,
  val kannadaTitle: String,
  val summary: String,
  val topics: List<CLessonTopic>
)

data class CPracticalProgram(
  val id: String,
  val number: Int,
  val title: String,
  val kannadaTitle: String,
  val sourceCode: String,
  val explanation: String,
  val kannadaMeaning: String,
  val sampleStdin: String = "",
  val expectedOutput: String
)

data class CExerciseQuestion(
  val id: String,
  val moduleTag: String,
  val level: CExerciseLevel,
  val type: CQuestionType,
  val prompt: String,
  val kannadaHint: String,
  val codeSnippet: String? = null,
  val options: List<String> = emptyList(), // For MCQ / Find Output / Debugging
  val correctOptionIndex: Int = 0,
  val fillBlankAnswer: String? = null, // For Fill in the Blank
  val starterCode: String? = null, // For Coding Challenge
  val expectedSampleOutput: String? = null,
  val explanation: String
)

data class CSavedProgram(
  val id: String,
  val title: String,
  val code: String,
  val stdin: String,
  val savedAtMillis: Long,
  val languageId: String = CompilerLanguage.C.id
)

data class CCompilerUiState(
  val selectedLanguage: CompilerLanguage = CompilerLanguage.C,
  val compilerVersion: String = CompilerLanguage.C.defaultCompilerVersion,
  val code: String = DEFAULT_C_PROGRAM,
  val stdin: String = "",
  val isRunning: Boolean = false,
  val programOutput: String = "",
  val compilerError: String = "",
  val runtimeError: String = "",
  val statusDescription: String = "",
  val executionTimeSeconds: String? = null,
  val memoryKb: Int? = null,
  val exitStatus: String? = null,
  val selectedSampleTitle: String = "Hello World",
  val statusMessage: String? = null,
  val generatedPlots: List<GeneratedPlotImage> = emptyList(),
  val plotlyCharts: List<GeneratedPlotlyChart> = emptyList(),
  val dataTables: List<GeneratedDataTable> = emptyList(),
  val interactiveSession: InteractiveSessionState = InteractiveSessionState()
) {
  companion object {
    const val DEFAULT_C_PROGRAM = """#include <stdio.h>

int main() {
    printf("Hello, Pbrain C Learner!\n");
    return 0;
}"""
  }
}

data class CCourseProgress(
  val completedLessonIds: Set<String> = emptySet(),
  val completedProgramIds: Set<String> = emptySet(),
  val answeredQuestionIds: Set<String> = emptySet(),
  val correctQuestionIds: Set<String> = emptySet(),
  val finalTestBestScore: Int = 0,
  val finalTestTotal: Int = 10,
  val savedPrograms: List<CSavedProgram> = emptyList()
)

// ---- Expanded Complete C Programming Module Models ----

enum class CLevel(val label: String) {
  BEGINNER("Beginner"),
  INTERMEDIATE("Intermediate"),
  ADVANCED("Advanced")
}

data class CHistoryTopic(
  val id: String,
  val number: Int,
  val title: String,
  val summary: String,
  val keyPoints: List<String>
)

data class CComparisonRow(
  val aspect: String,
  val bcpl: String,
  val bLang: String,
  val cLang: String
)

data class CStandardVersion(
  val year: String,
  val standardName: String,
  val officialName: String,
  val summary: String,
  val highlights: List<String>
)

data class CHistoryInfo(
  val introTopics: List<CHistoryTopic>,
  val languageLineage: List<CComparisonRow>,
  val standardsTimeline: List<CStandardVersion>,
  val features: List<Pair<String, String>>,
  val advantages: List<String>,
  val disadvantages: List<String>,
  val applications: List<Pair<String, String>>,
  val studentImportance: List<String>,
  val whyLearnC: List<String>,
  val gccAndIdeSetup: List<Pair<String, String>>
)

data class CLineExplanation(
  val line: String,
  val explanation: String
)

data class CLessonMcq(
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class CLesson(
  val id: String,
  val number: Int,
  val level: CLevel,
  val sectionTag: String,
  val topicName: String,
  val introduction: String,
  val definition: String,
  val detailedExplanation: String,
  val importantPoints: List<String>,
  val syntax: String,
  val exampleSummary: String,
  val workingProgram: String,
  val expectedOutput: String,
  val sampleStdin: String = "",
  val lineByLineExplanation: List<CLineExplanation>,
  val realWorldApplications: List<String>,
  val commonErrors: List<String>,
  val practiceQuestions: List<String>,
  val mcq: CLessonMcq
)

enum class CProgramCategory(val label: String) {
  BASIC("Basic"),
  CONDITIONAL("Conditional"),
  LOOP("Loop"),
  NUMBER("Number"),
  ARRAY("Array"),
  STRING("String"),
  FUNCTION("Function"),
  POINTER("Pointer"),
  STRUCT_UNION("Struct & Union"),
  ADVANCED("Advanced"),
  MINI_PROJECT("Mini Projects")
}

data class CStructuredProgram(
  val id: String,
  val number: Int,
  val title: String,
  val category: CProgramCategory,
  val difficulty: String,
  val problemDescription: String,
  val sourceCode: String,
  val requiredInput: String,
  val sampleStdin: String,
  val expectedOutput: String,
  val explanation: String
)

data class CMiniProject(
  val id: String,
  val number: Int,
  val title: String,
  val difficulty: String,
  val projectDescription: String,
  val requirements: List<String>,
  val sourceCode: String,
  val sampleStdin: String,
  val stepByStepExplanation: List<String>,
  val howToRun: String,
  val expectedOutput: String
)

enum class CPracticeDifficulty(val label: String) {
  EASY("Easy"),
  MEDIUM("Medium"),
  HARD("Hard")
}

data class CTestCase(
  val label: String,
  val stdin: String,
  val expectedOutput: String
)

data class CTestCaseEvaluation(
  val label: String,
  val stdin: String,
  val expectedOutput: String,
  val actualOutput: String,
  val errorMessage: String,
  val passed: Boolean
)

data class CPracticeProblem(
  val id: String,
  val title: String,
  val difficulty: CPracticeDifficulty,
  val topicTag: String,
  val problemDescription: String,
  val inputFormat: String,
  val outputFormat: String,
  val sampleInput: String,
  val sampleOutput: String,
  val starterCode: String,
  val testCases: List<CTestCase>
)

data class CQuizQuestion(
  val id: String,
  val level: CLevel,
  val topicTag: String,
  val question: String,
  val codeSnippet: String? = null,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class CInterviewQuestion(
  val id: String,
  val number: Int,
  val category: String,
  val question: String,
  val answer: String,
  val codeExample: String? = null
)

data class CPracticeHistoryEntry(
  val problemId: String,
  val problemTitle: String,
  val passedCount: Int,
  val totalCount: Int,
  val timestampMillis: Long
)

data class CExtendedProgress(
  val completedLessonIds: Set<String> = emptySet(),
  val completedProgramIds: Set<String> = emptySet(),
  val completedProjectIds: Set<String> = emptySet(),
  val solvedPracticeIds: Set<String> = emptySet(),
  val answeredQuizIds: Set<String> = emptySet(),
  val correctQuizIds: Set<String> = emptySet(),
  val beginnerQuizBest: Int = 0,
  val intermediateQuizBest: Int = 0,
  val advancedQuizBest: Int = 0,
  val lastOpenedLessonId: String = "c_b_01",
  val practiceHistory: List<CPracticeHistoryEntry> = emptyList()
)
