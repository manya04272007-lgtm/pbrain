package com.example.model

enum class DsaNotesDifficulty(val label: String) {
  EASY("Easy"),
  MEDIUM("Medium"),
  EASY_MEDIUM("Easy/Med"),
  HARD("Hard");

  fun matchesFilter(filter: DsaNotesDifficultyFilter): Boolean = when (filter) {
    DsaNotesDifficultyFilter.ALL -> true
    DsaNotesDifficultyFilter.EASY -> this == EASY || this == EASY_MEDIUM
    DsaNotesDifficultyFilter.MEDIUM -> this == MEDIUM || this == EASY_MEDIUM
    DsaNotesDifficultyFilter.HARD -> this == HARD
  }
}

enum class DsaNotesDifficultyFilter(val label: String) {
  ALL("All"),
  EASY("Easy"),
  MEDIUM("Medium"),
  HARD("Hard")
}

enum class DsaNotesSubView {
  CATALOG,
  TOPIC_NOTES,
  QUESTION_DETAIL
}

enum class DsaNotesDiagramType {
  ARRAYS_HASHING,
  TWO_POINTERS,
  SLIDING_WINDOW,
  STACK_QUEUE,
  BINARY_SEARCH,
  LINKED_LIST,
  TREES,
  HEAP_PRIORITY_QUEUE,
  BACKTRACKING,
  GRAPHS,
  DYNAMIC_PROGRAMMING,
  GREEDY_INTERVALS,
  TRIES_BITS_MATH
}

data class DsaNotesProgramExample(
  val language: CompilerLanguage,
  val title: String,
  val problemStatement: String,
  val sourceCode: String,
  val sampleInput: String,
  val expectedOutput: String,
  val stepByStepExplanation: String,
  val timeComplexity: String,
  val spaceComplexity: String
)

data class DsaNotesTopic(
  val id: String,
  val order: Int,
  val title: String,
  val subtitle: String,
  val knowBeforeYouStart: List<String>,
  val introduction: String,
  val definition: String,
  val detailedExplanation: String,
  val importantConcepts: List<String>,
  val howItWorks: String,
  val advantages: List<String>,
  val applications: List<String>,
  val syntaxSummary: String,
  val diagramType: DsaNotesDiagramType,
  val diagramCaption: String,
  val timeComplexity: String,
  val spaceComplexity: String,
  val interviewPrepNotes: List<String>,
  val runnableExamples: List<DsaNotesProgramExample>,
  val expectedQuestionCount: Int
)

data class DsaInterviewQuestion(
  val id: String,
  val topicId: String,
  val topicOrder: Int,
  val numberInTopic: Int,
  val globalNumber: Int,
  val title: String,
  val difficulty: DsaNotesDifficulty,
  val keyIdeaPattern: String,
  val problemDescription: String,
  val approach: String,
  val algorithmSteps: List<String>,
  val sampleInput: String,
  val expectedOutput: String,
  val explanation: String,
  val timeComplexity: String,
  val spaceComplexity: String,
  val codeByLanguage: Map<CompilerLanguage, String>
)

data class DsaNotesRunnerState(
  val sourceTitle: String = "",
  val selectedLanguage: CompilerLanguage = CompilerLanguage.PYTHON,
  val codeInput: String = "",
  val stdinInput: String = "",
  val expectedOutput: String = "",
  val isRunning: Boolean = false,
  val hasRun: Boolean = false,
  val stdout: String = "",
  val stderr: String = "",
  val statusDescription: String = "",
  val executionTimeSeconds: String? = null,
  val memoryKb: Int? = null,
  val exitCode: String? = null,
  val executedProvider: String = ""
)

data class DsaNotesProgress(
  val completedQuestionIds: Set<String> = emptySet(),
  val bookmarkedQuestionIds: Set<String> = emptySet(),
  val completedTopicIds: Set<String> = emptySet()
)
