package com.example.model

import com.example.network.GeneratedDataTable
import com.example.network.GeneratedPlotImage
import com.example.network.GeneratedPlotlyChart
import com.example.network.InteractiveSessionState

enum class PythonCourseTab(val label: String) {
  HOME("Home"),
  LESSONS("Lessons"),
  PROGRAMS("100+ Programs"),
  PROJECTS("Mini Projects"),
  PRACTICE("Practice"),
  QUIZ("Quizzes"),
  INTERVIEW("Interview Q&A"),
  COMPILER("Python Editor")
}

enum class PythonLevel(val label: String) {
  BEGINNER("Beginner"),
  INTERMEDIATE("Intermediate"),
  ADVANCED("Advanced")
}

data class PythonVersionInfo(
  val year: String,
  val versionName: String,
  val summary: String,
  val highlights: List<String>
)

data class PythonComparisonRow(
  val aspect: String,
  val python2: String,
  val python3: String
)

data class PythonHistoryInfo(
  val whatIsPython: String,
  val creatorOverview: String,
  val whyCreated: String,
  val milestones: List<Pair<String, String>>,
  val python2VsPython3: List<PythonComparisonRow>,
  val latestVersions: List<PythonVersionInfo>,
  val features: List<Pair<String, String>>,
  val advantages: List<String>,
  val disadvantages: List<String>,
  val applications: List<Pair<String, String>>,
  val whyStudentsLearn: List<String>,
  val careerOpportunities: List<Pair<String, String>>,
  val installationSteps: List<Pair<String, String>>
)

data class PythonLineExplanation(
  val line: String,
  val explanation: String
)

data class PythonLessonMcq(
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class PythonLesson(
  val id: String,
  val number: Int,
  val level: PythonLevel,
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
  val lineByLineExplanation: List<PythonLineExplanation>,
  val realWorldApplications: List<String>,
  val commonErrors: List<String>,
  val practiceQuestions: List<String>,
  val mcq: PythonLessonMcq
)

enum class PythonProgramCategory(val label: String) {
  BASIC("Basic"),
  CONDITIONAL("Conditional"),
  LOOP("Loop"),
  NUMBER("Number"),
  LIST("List"),
  STRING("String"),
  FUNCTION("Function"),
  DICT_SET("Dict & Set"),
  OOP("OOP"),
  ADVANCED("Advanced"),
  MINI_PROJECT("Mini Projects")
}

data class PythonPracticalProgram(
  val id: String,
  val number: Int,
  val title: String,
  val category: PythonProgramCategory,
  val difficulty: String,
  val problemDescription: String,
  val sourceCode: String,
  val requiredInput: String,
  val sampleStdin: String,
  val expectedOutput: String,
  val explanation: String
)

data class PythonMiniProject(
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

enum class PythonPracticeDifficulty(val label: String) {
  EASY("Easy"),
  MEDIUM("Medium"),
  HARD("Hard")
}

data class PythonTestCase(
  val label: String,
  val stdin: String,
  val expectedOutput: String
)

data class PythonTestCaseEvaluation(
  val label: String,
  val stdin: String,
  val expectedOutput: String,
  val actualOutput: String,
  val errorMessage: String,
  val passed: Boolean
)

data class PythonPracticeProblem(
  val id: String,
  val title: String,
  val difficulty: PythonPracticeDifficulty,
  val topicTag: String,
  val problemDescription: String,
  val inputFormat: String,
  val outputFormat: String,
  val sampleInput: String,
  val sampleOutput: String,
  val starterCode: String,
  val testCases: List<PythonTestCase>
)

data class PythonQuizQuestion(
  val id: String,
  val level: PythonLevel,
  val topicTag: String,
  val question: String,
  val codeSnippet: String? = null,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class PythonInterviewQuestion(
  val id: String,
  val number: Int,
  val category: String,
  val question: String,
  val answer: String,
  val codeExample: String? = null
)

data class PythonPracticeHistoryEntry(
  val problemId: String,
  val problemTitle: String,
  val passedCount: Int,
  val totalCount: Int,
  val timestampMillis: Long
)

data class PythonBatchInputResult(
  val caseIndex: Int,
  val stdin: String,
  val output: String,
  val errorMessage: String,
  val success: Boolean,
  val executionTimeSeconds: String? = null
)

data class PythonCompilerUiState(
  val compilerVersion: String = CompilerLanguage.PYTHON.defaultCompilerVersion,
  val code: String = DEFAULT_PYTHON_PROGRAM,
  val stdin: String = DEFAULT_PYTHON_STDIN,
  val isRunning: Boolean = false,
  val programOutput: String = "",
  val compilerError: String = "",
  val runtimeError: String = "",
  val statusDescription: String = "",
  val executionTimeSeconds: String? = null,
  val memoryKb: Int? = null,
  val exitStatus: String? = null,
  val selectedSampleTitle: String = "Welcome Greeting (input/print)",
  val statusMessage: String? = null,
  val batchInputsText: String = DEFAULT_BATCH_STDIN,
  val isBatchRunning: Boolean = false,
  val batchResults: List<PythonBatchInputResult> = emptyList(),
  val generatedPlots: List<GeneratedPlotImage> = emptyList(),
  val plotlyCharts: List<GeneratedPlotlyChart> = emptyList(),
  val dataTables: List<GeneratedDataTable> = emptyList(),
  val interactiveSession: InteractiveSessionState = InteractiveSessionState()
) {
  companion object {
    const val DEFAULT_PYTHON_PROGRAM = """name = input("Enter your name: ")
print("Welcome to Pbrain", name)"""
    const val DEFAULT_PYTHON_STDIN = "Manya"
    const val DEFAULT_BATCH_STDIN = "Manya\n---\nPbrain Student"
  }
}

data class PythonCourseProgress(
  val completedLessonIds: Set<String> = emptySet(),
  val completedProgramIds: Set<String> = emptySet(),
  val completedProjectIds: Set<String> = emptySet(),
  val solvedPracticeIds: Set<String> = emptySet(),
  val answeredQuizIds: Set<String> = emptySet(),
  val correctQuizIds: Set<String> = emptySet(),
  val beginnerQuizBest: Int = 0,
  val intermediateQuizBest: Int = 0,
  val advancedQuizBest: Int = 0,
  val lastOpenedLessonId: String = "py_b_01",
  val savedPrograms: List<CSavedProgram> = emptyList(),
  val practiceHistory: List<PythonPracticeHistoryEntry> = emptyList()
)
