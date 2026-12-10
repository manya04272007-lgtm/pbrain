package com.example.model

import com.example.network.GeneratedPlotImage
import com.example.network.InteractiveSessionState

enum class RCourseTab(val label: String) {
  HOME("Home"),
  LESSONS("Lessons"),
  PROGRAMS("Programs"),
  PRACTICE("Practice"),
  QUIZ("Quizzes"),
  INTERVIEW("Interview Q&A"),
  COMPILER("R Compiler")
}

enum class RLevel(val label: String) {
  BEGINNER("Beginner"),
  INTERMEDIATE("Intermediate"),
  ADVANCED("Advanced")
}

data class RVersionInfo(
  val year: String,
  val versionName: String,
  val summary: String,
  val highlights: List<String>
)

data class RComparisonRow(
  val aspect: String,
  val leftCol: String,
  val rightCol: String
)

data class RRStudioPaneInfo(
  val paneName: String,
  val position: String,
  val role: String,
  val commonActions: List<String>
)

data class RHistoryInfo(
  val whatIsR: String,
  val fullFormAndMeaning: String,
  val creatorsOverview: String,
  val relationshipWithS: String,
  val whyDeveloped: String,
  val currentStableVersion: String,
  val currentReleaseDate: String,
  val currentCodename: String,
  val milestones: List<Pair<String, String>>,
  val versionHistory: List<RVersionInfo>,
  val whatIsCran: String,
  val whatIsRStudio: String,
  val whatIsPosit: String,
  val rVsRStudio: List<RComparisonRow>,
  val rVsPython: List<RComparisonRow>,
  val features: List<Pair<String, String>>,
  val advantages: List<String>,
  val disadvantages: List<String>,
  val applications: List<Pair<String, String>>,
  val roleInDataAndAi: List<Pair<String, String>>,
  val osInstallSteps: List<Pair<String, String>>,
  val rstudioPanels: List<RRStudioPaneInfo>,
  val workflowSteps: List<Pair<String, String>>
)

data class RLineExplanation(
  val line: String,
  val explanation: String
)

data class RLessonMcq(
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class RLesson(
  val id: String,
  val number: Int,
  val level: RLevel,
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
  val lineByLineExplanation: List<RLineExplanation>,
  val realWorldApplications: List<String>,
  val commonErrors: List<String>,
  val practiceQuestions: List<String>,
  val mcq: RLessonMcq
)

enum class RProgramCategory(val label: String) {
  BASIC("Basic"),
  CONTROL_FLOW("Control Flow"),
  FUNCTIONS("Functions"),
  VECTORS_MATRICES("Vectors & Matrices"),
  DATA_STRUCTURES("Lists, Factors & Data Frames"),
  STRINGS_FILES("Strings, Regex & Files"),
  STATISTICS("Statistics & Visualization")
}

data class RPracticalProgram(
  val id: String,
  val number: Int,
  val title: String,
  val category: RProgramCategory,
  val difficulty: String,
  val problemDescription: String,
  val sourceCode: String,
  val sampleStdin: String,
  val expectedOutput: String,
  val explanation: String
)

enum class RPracticeDifficulty(val label: String) {
  EASY("Easy"),
  MEDIUM("Medium"),
  HARD("Hard")
}

data class RTestCase(
  val label: String,
  val stdin: String,
  val expectedOutput: String
)

data class RTestCaseEvaluation(
  val label: String,
  val stdin: String,
  val expectedOutput: String,
  val actualOutput: String,
  val errorMessage: String,
  val passed: Boolean
)

data class RPracticeProblem(
  val id: String,
  val title: String,
  val difficulty: RPracticeDifficulty,
  val topicTag: String,
  val problemDescription: String,
  val inputFormat: String,
  val outputFormat: String,
  val sampleInput: String,
  val sampleOutput: String,
  val starterCode: String,
  val hint: String,
  val testCases: List<RTestCase>
)

data class RQuizQuestion(
  val id: String,
  val level: RLevel,
  val topicTag: String,
  val question: String,
  val codeSnippet: String? = null,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class RInterviewQuestion(
  val id: String,
  val number: Int,
  val category: String,
  val question: String,
  val answer: String,
  val codeExample: String? = null
)

data class RPracticeHistoryEntry(
  val problemId: String,
  val problemTitle: String,
  val passedCount: Int,
  val totalCount: Int,
  val timestampMillis: Long
)

data class RBatchInputResult(
  val caseIndex: Int,
  val stdin: String,
  val output: String,
  val errorMessage: String,
  val success: Boolean,
  val executionTimeSeconds: String? = null
)

data class RCompilerUiState(
  val compilerVersion: String = CompilerLanguage.R.defaultCompilerVersion,
  val code: String = DEFAULT_R_PROGRAM,
  val stdin: String = DEFAULT_R_STDIN,
  val isRunning: Boolean = false,
  val programOutput: String = "",
  val compilerError: String = "",
  val runtimeError: String = "",
  val statusDescription: String = "",
  val executionTimeSeconds: String? = null,
  val memoryKb: Int? = null,
  val exitStatus: String? = null,
  val selectedSampleTitle: String = "Vector Statistics Starter",
  val statusMessage: String? = null,
  val batchInputsText: String = DEFAULT_BATCH_STDIN,
  val isBatchRunning: Boolean = false,
  val batchResults: List<RBatchInputResult> = emptyList(),
  val generatedPlots: List<GeneratedPlotImage> = emptyList(),
  val interactiveSession: InteractiveSessionState = InteractiveSessionState()
) {
  companion object {
    const val DEFAULT_R_PROGRAM = """# Pbrain R Programming Starter
scores <- c(82, 91, 76, 95, 88)
cat("Scores:", scores, "\n")
cat("Mean:", mean(scores), "\n")
cat("Median:", median(scores), "\n")
cat("Max:", max(scores), "\n")"""
    const val DEFAULT_R_STDIN = ""
    const val DEFAULT_BATCH_STDIN = "10 20 30\n---\n5 15 25 35"
  }
}

data class RCourseProgress(
  val completedLessonIds: Set<String> = emptySet(),
  val bookmarkedLessonIds: Set<String> = emptySet(),
  val completedProgramIds: Set<String> = emptySet(),
  val solvedPracticeIds: Set<String> = emptySet(),
  val answeredQuizIds: Set<String> = emptySet(),
  val correctQuizIds: Set<String> = emptySet(),
  val wrongQuizIds: Set<String> = emptySet(),
  val beginnerQuizBest: Int = 0,
  val intermediateQuizBest: Int = 0,
  val advancedQuizBest: Int = 0,
  val lastOpenedLessonId: String = "r_l_01",
  val savedPrograms: List<CSavedProgram> = emptyList(),
  val practiceHistory: List<RPracticeHistoryEntry> = emptyList()
)
