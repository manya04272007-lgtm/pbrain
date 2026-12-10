package com.example.model

enum class AiCourseTab(val label: String) {
  HOME("Home"),
  LESSONS("222 Topics"),
  PROGRAMS("AI Programs"),
  PROJECTS("15 Projects"),
  PRACTICE("Practice"),
  QUIZ("Quizzes"),
  INTERVIEW("Interview & Career"),
  COMPILER("Python Compiler")
}

enum class AiLevel(val label: String) {
  BEGINNER("Beginner"),
  INTERMEDIATE("Intermediate"),
  ADVANCED("Advanced")
}

enum class AiModule(
  val number: Int,
  val title: String,
  val shortLabel: String,
  val levelRangeLabel: String,
  val description: String
) {
  MODULE_1(1, "Artificial Intelligence Fundamentals", "M1: AI Fundamentals", "Beginner", "Core concepts, history, AI vs ML vs DL vs Data Science, applications & future"),
  MODULE_2(2, "Types and Branches of Artificial Intelligence", "M2: Types & Branches", "Beginner", "Reactive to Self-Aware AI, NLP, Vision, Robotics, Expert Systems & Agents"),
  MODULE_3(3, "Mathematics for Artificial Intelligence", "M3: Math for AI", "Beginner", "Linear algebra, matrices, probability, statistics, calculus & gradient descent"),
  MODULE_4(4, "Programming for Artificial Intelligence", "M4: Python for AI", "Beginner", "Python fundamentals, OOP, collections, file/exception handling & libraries"),
  MODULE_5(5, "Artificial Intelligence Libraries and Tools", "M5: Libraries & Tools", "Intermediate", "NumPy, Pandas, Scikit-learn, TensorFlow, PyTorch, OpenCV, NLTK & Hugging Face"),
  MODULE_6(6, "Machine Learning in Artificial Intelligence", "M6: ML in AI", "Intermediate", "Supervised, unsupervised, RL, trees, SVM, evaluation & overfitting"),
  MODULE_7(7, "Deep Learning and Neural Networks", "M7: Deep Learning", "Intermediate", "Perceptrons, backprop, CNNs, RNNs, LSTMs, Transformers & transfer learning"),
  MODULE_8(8, "Natural Language Processing (NLP)", "M8: NLP", "Intermediate", "Tokenization, lemmatization, NER, sentiment analysis, translation & speech"),
  MODULE_9(9, "Generative Artificial Intelligence", "M9: Generative AI", "Advanced", "LLMs, GPT, prompting, Chain-of-Thought, RAG, embeddings, agents & fine-tuning"),
  MODULE_10(10, "Computer Vision", "M10: Computer Vision", "Advanced", "Image processing, classification, object/face detection, segmentation & OCR"),
  MODULE_11(11, "Robotics and Intelligent Systems", "M11: Robotics", "Advanced", "Robot sensors, motion planning, autonomous navigation & human-robot interaction"),
  MODULE_12(12, "AI Ethics, Security and Responsible AI", "M12: Ethics & Safety", "Advanced", "Fairness, bias mitigation, data privacy, Explainable AI (XAI) & governance"),
  MODULE_13(13, "Advanced Artificial Intelligence", "M13: Advanced AI", "Advanced", "GANs, diffusion models, DRL, federated learning, Edge AI & foundation models"),
  MODULE_14(14, "Real-World Artificial Intelligence Projects", "M14: AI Projects", "Intermediate to Advanced", "Architectures for chatbots, spam detection, vision, RAG QA & recommenders"),
  MODULE_15(15, "AI Interview and Career Preparation", "M15: Interview & Career", "All Levels", "Technical interviews, coding rounds, roles, required skills & career roadmap")
}

data class AiHistoryTopic(
  val id: String,
  val number: Int,
  val title: String,
  val summary: String,
  val keyPoints: List<String>
)

data class AiComparisonRow(
  val aspect: String,
  val artificialIntelligence: String,
  val machineLearning: String,
  val deepLearning: String,
  val dataScience: String
)

data class AiEvolutionMilestone(
  val year: String,
  val milestoneName: String,
  val pioneers: String,
  val summary: String,
  val highlights: List<String>
)

data class AiCourseOverviewInfo(
  val introTopics: List<AiHistoryTopic>,
  val paradigmComparison: List<AiComparisonRow>,
  val evolutionTimeline: List<AiEvolutionMilestone>,
  val pillarsOfAi: List<Pair<String, String>>,
  val advantages: List<String>,
  val disadvantages: List<String>,
  val applications: List<Pair<String, String>>,
  val pythonAndToolsSetup: List<Pair<String, String>>
)

data class AiTermItem(
  val term: String,
  val meaning: String
)

data class AiClassificationItem(
  val name: String,
  val description: String
)

data class AiLineExplanation(
  val line: String,
  val explanation: String
)

data class AiLessonInterviewQa(
  val question: String,
  val answer: String
)

data class AiLessonMcq(
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class AiLesson(
  val id: String,
  val number: Int,
  val module: AiModule,
  val level: AiLevel,
  val topicName: String,
  val introduction: String,
  val definition: String,
  val detailedExplanation: String,
  val completeConceptInfo: String,
  val importantTerminology: List<AiTermItem>,
  val typesAndClassifications: List<AiClassificationItem>,
  val workingPrinciples: String,
  val architectureComponents: String,
  val syntax: String,
  val exampleSummary: String,
  val workingProgram: String,
  val requiredLibraries: List<String>,
  val executionInstructions: String,
  val sampleInput: String,
  val sampleStdin: String = "",
  val expectedOutput: String,
  val lineByLineExplanation: List<AiLineExplanation>,
  val realWorldApplications: List<String>,
  val advantages: List<String>,
  val disadvantages: List<String>,
  val practicalUseCases: List<String>,
  val importantNotes: List<String>,
  val interviewQuestions: List<AiLessonInterviewQa>,
  val practiceQuestions: List<String>,
  val mcqs: List<AiLessonMcq>
)

enum class AiProgramCategory(val label: String) {
  FUNDAMENTALS_AGENTS("Agents & Search"),
  MATH_NUMPY("Math & NumPy"),
  DATA_PANDAS("Data & Visualization"),
  MACHINE_LEARNING("ML & Scikit-learn"),
  DEEP_LEARNING("PyTorch & TensorFlow"),
  NLP_GENAI("NLP, RAG & LLMs"),
  COMPUTER_VISION("Vision & OpenCV"),
  ETHICS_SAFETY("Explainability & Ethics")
}

data class AiStructuredProgram(
  val id: String,
  val number: Int,
  val title: String,
  val category: AiProgramCategory,
  val difficulty: AiLevel,
  val requiredLibraries: List<String>,
  val problemDescription: String,
  val sourceCode: String,
  val executionInstructions: String,
  val requiredInput: String,
  val sampleStdin: String,
  val expectedOutput: String,
  val explanation: String
)

data class AiPracticalProject(
  val id: String,
  val number: Int,
  val title: String,
  val difficulty: String,
  val overview: String,
  val objective: String,
  val requiredTechnologies: List<String>,
  val requiredLibraries: List<String>,
  val datasetInfo: String,
  val architecture: String,
  val sourceCode: String,
  val stepByStepExplanation: List<String>,
  val sampleInput: String,
  val sampleStdin: String,
  val expectedOutput: String,
  val expectedResult: String,
  val testingInstructions: List<String>,
  val realWorldApplications: List<String>,
  val possibleImprovements: List<String>
)

enum class AiPracticeDifficulty(val label: String) {
  EASY("Easy"),
  MEDIUM("Medium"),
  HARD("Hard")
}

data class AiTestCase(
  val label: String,
  val stdin: String,
  val expectedOutput: String
)

data class AiTestCaseEvaluation(
  val label: String,
  val stdin: String,
  val expectedOutput: String,
  val actualOutput: String,
  val errorMessage: String,
  val passed: Boolean
)

data class AiPracticeProblem(
  val id: String,
  val title: String,
  val difficulty: AiPracticeDifficulty,
  val topicTag: String,
  val problemDescription: String,
  val inputFormat: String,
  val outputFormat: String,
  val sampleInput: String,
  val sampleOutput: String,
  val starterCode: String,
  val testCases: List<AiTestCase>
)

data class AiQuizQuestion(
  val id: String,
  val level: AiLevel,
  val topicTag: String,
  val question: String,
  val codeSnippet: String? = null,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class AiInterviewQuestion(
  val id: String,
  val number: Int,
  val category: String,
  val question: String,
  val answer: String,
  val codeExample: String? = null
)

data class AiCareerRoleInfo(
  val title: String,
  val focusArea: String,
  val coreSkills: List<String>,
  val roadmapStage: String
)

data class AiPracticeHistoryEntry(
  val problemId: String,
  val problemTitle: String,
  val passedCount: Int,
  val totalCount: Int,
  val timestampMillis: Long
)

data class AiCourseProgress(
  val completedLessonIds: Set<String> = emptySet(),
  val bookmarkedLessonIds: Set<String> = emptySet(),
  val completedProgramIds: Set<String> = emptySet(),
  val completedProjectIds: Set<String> = emptySet(),
  val solvedPracticeIds: Set<String> = emptySet(),
  val answeredQuizIds: Set<String> = emptySet(),
  val correctQuizIds: Set<String> = emptySet(),
  val beginnerQuizBest: Int = 0,
  val intermediateQuizBest: Int = 0,
  val advancedQuizBest: Int = 0,
  val lastOpenedLessonId: String = "ai_t_001",
  val practiceHistory: List<AiPracticeHistoryEntry> = emptyList(),
  val savedPrograms: List<CSavedProgram> = emptyList()
)
