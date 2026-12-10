package com.example.model

enum class MLCourseTab(val label: String) {
  HOME("Home"),
  LESSONS("Lessons"),
  PROGRAMS("Programs"),
  PROJECTS("10 Projects"),
  PRACTICE("Practice"),
  QUIZ("Quizzes"),
  INTERVIEW("Interview Q&A"),
  COMPILER("Python Compiler")
}

enum class MLLevel(val label: String) {
  BEGINNER("Beginner"),
  INTERMEDIATE("Intermediate"),
  ADVANCED("Advanced")
}

enum class MLModule(
  val number: Int,
  val title: String,
  val shortLabel: String,
  val defaultLevel: MLLevel
) {
  MODULE_1(1, "Machine Learning Fundamentals", "M1: Fundamentals", MLLevel.BEGINNER),
  MODULE_2(2, "Types of Machine Learning", "M2: Learning Types", MLLevel.BEGINNER),
  MODULE_3(3, "Mathematics for Machine Learning", "M3: Math for ML", MLLevel.BEGINNER),
  MODULE_4(4, "Python for Machine Learning", "M4: Python for ML", MLLevel.BEGINNER),
  MODULE_5(5, "Machine Learning Libraries", "M5: ML Libraries", MLLevel.INTERMEDIATE),
  MODULE_6(6, "Data Preprocessing", "M6: Preprocessing", MLLevel.INTERMEDIATE),
  MODULE_7(7, "Supervised Learning", "M7: Supervised ML", MLLevel.INTERMEDIATE),
  MODULE_8(8, "Unsupervised Learning", "M8: Unsupervised ML", MLLevel.INTERMEDIATE),
  MODULE_9(9, "Model Evaluation", "M9: Model Evaluation", MLLevel.ADVANCED),
  MODULE_10(10, "Advanced Machine Learning", "M10: Advanced ML", MLLevel.ADVANCED),
  MODULE_11(11, "Practical Projects", "M11: ML Projects", MLLevel.ADVANCED)
}

data class MLHistoryTopic(
  val id: String,
  val number: Int,
  val title: String,
  val summary: String,
  val keyPoints: List<String>
)

data class MLComparisonRow(
  val aspect: String,
  val artificialIntelligence: String,
  val machineLearning: String,
  val deepLearning: String
)

data class MLEvolutionMilestone(
  val year: String,
  val milestoneName: String,
  val pioneers: String,
  val summary: String,
  val highlights: List<String>
)

data class MLHistoryInfo(
  val introTopics: List<MLHistoryTopic>,
  val aiMlDlComparison: List<MLComparisonRow>,
  val evolutionTimeline: List<MLEvolutionMilestone>,
  val features: List<Pair<String, String>>,
  val advantages: List<String>,
  val disadvantages: List<String>,
  val applications: List<Pair<String, String>>,
  val whyLearnMl: List<String>,
  val pythonAndEnvSetup: List<Pair<String, String>>
)

data class MLLineExplanation(
  val line: String,
  val explanation: String
)

data class MLClassificationItem(
  val name: String,
  val description: String
)

data class MLLessonInterviewQa(
  val question: String,
  val answer: String
)

data class MLLessonMcq(
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class MLLesson(
  val id: String,
  val number: Int,
  val module: MLModule,
  val level: MLLevel,
  val topicName: String,
  val introduction: String,
  val definition: String,
  val detailedExplanation: String,
  val importantConcepts: List<String>,
  val typesAndClassifications: List<MLClassificationItem>,
  val syntax: String,
  val exampleSummary: String,
  val workingProgram: String,
  val sampleInput: String,
  val sampleStdin: String = "",
  val expectedOutput: String,
  val lineByLineExplanation: List<MLLineExplanation>,
  val realWorldApplications: List<String>,
  val advantages: List<String>,
  val disadvantages: List<String>,
  val importantPoints: List<String>,
  val practicePrograms: List<String>,
  val interviewQuestions: List<MLLessonInterviewQa>,
  val mcqs: List<MLLessonMcq>
) {
  val primaryMcq: MLLessonMcq
    get() = mcqs.first()
}

enum class MLProgramCategory(val label: String) {
  FUNDAMENTALS("Fundamentals"),
  MATH_STATS("Math & Stats"),
  PYTHON_CORE("Python Core"),
  PREPROCESSING("Preprocessing"),
  SUPERVISED("Supervised ML"),
  UNSUPERVISED("Unsupervised ML"),
  EVALUATION("Evaluation & Tuning"),
  ADVANCED("Ensembles & NN")
}

data class MLStructuredProgram(
  val id: String,
  val number: Int,
  val title: String,
  val category: MLProgramCategory,
  val difficulty: String,
  val problemDescription: String,
  val sourceCode: String,
  val requiredInput: String,
  val sampleStdin: String,
  val expectedOutput: String,
  val explanation: String
)

data class MLPracticalProject(
  val id: String,
  val number: Int,
  val title: String,
  val difficulty: String,
  val projectIntroduction: String,
  val projectObjective: String,
  val requiredLibraries: List<String>,
  val datasetDetails: String,
  val sourceCode: String,
  val codeExplanation: List<String>,
  val sampleInput: String,
  val sampleStdin: String,
  val sampleOutput: String,
  val projectResult: String,
  val realWorldApplications: List<String>
)

enum class MLPracticeDifficulty(val label: String) {
  EASY("Easy"),
  MEDIUM("Medium"),
  HARD("Hard")
}

data class MLTestCase(
  val label: String,
  val stdin: String,
  val expectedOutput: String
)

data class MLTestCaseEvaluation(
  val label: String,
  val stdin: String,
  val expectedOutput: String,
  val actualOutput: String,
  val errorMessage: String,
  val passed: Boolean
)

data class MLPracticeProblem(
  val id: String,
  val title: String,
  val difficulty: MLPracticeDifficulty,
  val topicTag: String,
  val problemDescription: String,
  val inputFormat: String,
  val outputFormat: String,
  val sampleInput: String,
  val sampleOutput: String,
  val starterCode: String,
  val testCases: List<MLTestCase>
)

data class MLQuizQuestion(
  val id: String,
  val level: MLLevel,
  val topicTag: String,
  val question: String,
  val codeSnippet: String? = null,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class MLInterviewQuestion(
  val id: String,
  val number: Int,
  val category: String,
  val question: String,
  val answer: String,
  val codeExample: String? = null
)

data class MLPracticeHistoryEntry(
  val problemId: String,
  val problemTitle: String,
  val passedCount: Int,
  val totalCount: Int,
  val timestampMillis: Long
)

data class MLCourseProgress(
  val completedLessonIds: Set<String> = emptySet(),
  val completedProgramIds: Set<String> = emptySet(),
  val completedProjectIds: Set<String> = emptySet(),
  val solvedPracticeIds: Set<String> = emptySet(),
  val answeredQuizIds: Set<String> = emptySet(),
  val correctQuizIds: Set<String> = emptySet(),
  val beginnerQuizBest: Int = 0,
  val intermediateQuizBest: Int = 0,
  val advancedQuizBest: Int = 0,
  val lastOpenedLessonId: String = "ml_t_01",
  val practiceHistory: List<MLPracticeHistoryEntry> = emptyList(),
  val savedPrograms: List<CSavedProgram> = emptyList()
)
