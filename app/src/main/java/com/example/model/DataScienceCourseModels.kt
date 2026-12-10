package com.example.model

import com.example.network.GeneratedDataTable
import com.example.network.GeneratedPlotImage
import com.example.network.GeneratedPlotlyChart
import com.example.network.InteractiveSessionState

enum class DataScienceCourseTab(val label: String) {
  HOME("Home"),
  LESSONS("50 Lessons"),
  PROGRAMS("Code Examples"),
  PROJECTS("Projects"),
  PRACTICE("Practice"),
  QUIZ("150+ Quizzes"),
  INTERVIEW("Interview Q&A"),
  SANDBOX("Live Runner")
}

enum class DsLevel(val label: String) {
  BEGINNER("Beginner"),
  INTERMEDIATE("Intermediate"),
  ADVANCED("Advanced")
}

enum class DsModule(val title: String, val shortLabel: String) {
  FOUNDATIONS("Module 1: Foundations & Data Lifecycle", "Foundations"),
  MATH_STATS("Module 2: Math, Statistics & Linear Algebra", "Math & Stats"),
  PROGRAMMING_VIZ("Module 3: Python, R & Data Visualization", "Python/R/Viz"),
  ML_AI_PROJECTS("Module 4: ML, Deep Learning, Big Data & Projects", "ML, AI & Big Data")
}

enum class DsCodeLanguage(val label: String, val fileName: String) {
  PYTHON("Python", "analysis.py"),
  R("R", "analysis.R")
}

data class DsInfoTopic(
  val id: String,
  val title: String,
  val summary: String,
  val bulletPoints: List<String>
)

data class DsTimelineEntry(
  val era: String,
  val milestone: String,
  val details: String
)

data class DsStackComparisonRow(
  val tool: String,
  val primaryRole: String,
  val strength: String,
  val idealUseCase: String
)

data class DsOverviewInfo(
  val introHighlights: List<DsInfoTopic>,
  val historyTimeline: List<DsTimelineEntry>,
  val lifecycleStages: List<Pair<String, String>>,
  val roleResponsibilities: List<DsInfoTopic>,
  val stackComparison: List<DsStackComparisonRow>,
  val samplePipelinePython: String,
  val samplePipelineOutput: String
)

data class DsClassificationItem(
  val name: String,
  val description: String,
  val example: String
)

data class DsLineExplanation(
  val line: String,
  val explanation: String
)

data class DsLessonMcq(
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class DsLesson(
  val id: String,
  val number: Int,
  val module: DsModule,
  val level: DsLevel,
  val topicName: String,
  val introduction: String,
  val definition: String,
  val detailedExplanation: String,
  val classifications: List<DsClassificationItem> = emptyList(),
  val syntax: String,
  val primaryLanguage: DsCodeLanguage = DsCodeLanguage.PYTHON,
  val primaryCode: String,
  val secondaryLanguage: DsCodeLanguage? = null,
  val secondaryCode: String? = null,
  val expectedInput: String,
  val expectedOutput: String,
  val stepByStepExplanation: List<DsLineExplanation>,
  val realWorldApplications: List<String>,
  val advantages: List<String> = emptyList(),
  val disadvantages: List<String> = emptyList(),
  val importantPoints: List<String>,
  val practiceQuestions: List<String>,
  val mcq: DsLessonMcq
)

enum class DsProgramCategory(val label: String) {
  PYTHON_CORE("Python & EDA"),
  NUMPY_PANDAS("NumPy & Pandas"),
  VIZ_STATS("Stats & Visuals"),
  R_ANALYTICS("R Programming"),
  ML_DEEP_AI("ML, NLP & Time Series")
}

data class DsPracticalProgram(
  val id: String,
  val number: Int,
  val title: String,
  val language: DsCodeLanguage,
  val category: DsProgramCategory,
  val level: DsLevel,
  val aim: String,
  val code: String,
  val sampleInput: String,
  val expectedOutput: String,
  val stepByStepExplanation: List<DsLineExplanation>,
  val realWorldUse: String,
  val commonMistakes: List<String>,
  val practiceTask: String
)

data class DsMiniProject(
  val id: String,
  val number: Int,
  val title: String,
  val level: DsLevel,
  val domain: String,
  val problemStatement: String,
  val pipelineSteps: List<String>,
  val toolsUsed: List<String>,
  val code: String,
  val expectedOutput: String,
  val businessImpact: String
)

enum class DsPracticeType(val label: String) {
  TOPIC_EXERCISE("Topic Task"),
  ML_CHALLENGE("ML Pipeline")
}

data class DsPracticeExercise(
  val id: String,
  val number: Int,
  val title: String,
  val type: DsPracticeType,
  val language: DsCodeLanguage,
  val level: DsLevel,
  val topicTag: String,
  val prompt: String,
  val instructions: List<String>,
  val starterCode: String,
  val requiredTokens: List<String>,
  val expectedOutputPreview: String,
  val hint: String,
  val solutionCode: String
)

data class DsPracticeEvaluation(
  val exerciseId: String,
  val passed: Boolean,
  val summary: String,
  val passedChecks: List<String>,
  val missingChecks: List<String>
)

data class DsQuizQuestion(
  val id: String,
  val level: DsLevel,
  val module: DsModule,
  val topicTag: String,
  val question: String,
  val codeSnippet: String? = null,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

enum class DsInterviewCategory(val label: String) {
  STATISTICS("Statistics & Math"),
  PYTHON_PANDAS("Python & Pandas"),
  MACHINE_LEARNING("Machine Learning"),
  DEEP_LEARNING_AI("DL, NLP & Big Data"),
  CASE_STUDY("Business Case")
}

data class DsInterviewQuestion(
  val id: String,
  val number: Int,
  val category: DsInterviewCategory,
  val level: DsLevel,
  val question: String,
  val answer: String,
  val codeSnippet: String? = null
)

data class DsSavedScript(
  val id: String,
  val title: String,
  val language: DsCodeLanguage,
  val code: String,
  val stdin: String,
  val savedAtMillis: Long
)

data class DsSandboxUiState(
  val selectedTitle: String = "Pandas Summary Statistics",
  val language: DsCodeLanguage = DsCodeLanguage.PYTHON,
  val code: String = DEFAULT_PYTHON_CODE,
  val stdin: String = "",
  val isRunning: Boolean = false,
  val output: String = "",
  val errorMessage: String = "",
  val statusMessage: String? = null,
  val generatedPlots: List<GeneratedPlotImage> = emptyList(),
  val plotlyCharts: List<GeneratedPlotlyChart> = emptyList(),
  val dataTables: List<GeneratedDataTable> = emptyList(),
  val interactiveSession: InteractiveSessionState = InteractiveSessionState()
) {
  companion object {
    const val DEFAULT_PYTHON_CODE = """scores = [78, 85, 92, 88, 95, 72]
mean_val = sum(scores) / len(scores)
sorted_s = sorted(scores)
mid = len(sorted_s) // 2
median_val = (sorted_s[mid - 1] + sorted_s[mid]) / 2
variance = sum((x - mean_val) ** 2 for x in scores) / len(scores)
std_dev = variance ** 0.5
print(f"Count: {len(scores)}, Mean: {mean_val:.2f}")
print(f"Median: {median_val:.2f}, StdDev: {std_dev:.2f}")"""
  }
}

data class DataScienceCourseProgress(
  val completedLessonIds: Set<String> = emptySet(),
  val bookmarkedLessonIds: Set<String> = emptySet(),
  val completedProgramIds: Set<String> = emptySet(),
  val completedProjectIds: Set<String> = emptySet(),
  val completedPracticeIds: Set<String> = emptySet(),
  val answeredQuizIds: Set<String> = emptySet(),
  val correctQuizIds: Set<String> = emptySet(),
  val wrongQuizIds: Set<String> = emptySet(),
  val beginnerQuizBest: Int = 0,
  val intermediateQuizBest: Int = 0,
  val advancedQuizBest: Int = 0,
  val lastOpenedLessonId: String = "ds_t_01",
  val savedScripts: List<DsSavedScript> = emptyList()
)
