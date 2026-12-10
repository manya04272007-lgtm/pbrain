package com.example.model

enum class InterviewPrepTab(val label: String) {
  TECHNICAL("Technical"),
  HR("HR"),
  APTITUDE("Aptitude"),
  CODING("Coding"),
  AI_MOCK("AI Mock & Voice"),
  PROGRESS("Progress")
}

enum class InterviewDifficulty(val label: String) {
  BEGINNER("Beginner"),
  INTERMEDIATE("Intermediate"),
  ADVANCED("Advanced")
}

data class InterviewPrepQuestion(
  val id: String,
  val tab: InterviewPrepTab, // TECHNICAL or HR
  val topic: String,
  val difficulty: InterviewDifficulty,
  val question: String,
  val modelAnswer: String,
  val keyTakeaway: String,
  val expectedPoints: List<String>
)

data class AptitudePracticeQuestion(
  val id: String,
  val topic: String,
  val difficulty: InterviewDifficulty,
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String,
  val formulaTip: String
)

data class InterviewCodingChallenge(
  val id: String,
  val topic: String,
  val difficulty: InterviewDifficulty,
  val title: String,
  val problemStatement: String,
  val sampleInput: String,
  val sampleOutput: String,
  val constraints: String,
  val hint: String,
  val starterCodeByLang: Map<CompilerLanguage, String>,
  val referenceSolutionByLang: Map<CompilerLanguage, String>,
  val complexityAnalysis: String,
  val explanation: String
)

data class InterviewEvaluationResult(
  val scorePercent: Int,
  val verdict: String,
  val strengths: List<String>,
  val improvements: List<String>,
  val idealAnswer: String,
  val followUpQuestion: String? = null
)

data class MockInterviewTurn(
  val id: String,
  val isInterviewer: Boolean,
  val text: String,
  val viaVoice: Boolean = false,
  val evaluation: InterviewEvaluationResult? = null,
  val timestampMillis: Long = System.currentTimeMillis()
)

data class InterviewHistoryEntry(
  val id: String,
  val categoryLabel: String,
  val topic: String,
  val difficultyLabel: String,
  val questionTitle: String,
  val scorePercent: Int,
  val passed: Boolean,
  val feedbackSummary: String,
  val timestampMillis: Long = System.currentTimeMillis()
)

data class InterviewPrepProgressData(
  val completedQuestionIds: Set<String> = emptySet(),
  val aptitudeAttemptedIds: Set<String> = emptySet(),
  val aptitudeCorrectIds: Set<String> = emptySet(),
  val codingSolvedIds: Set<String> = emptySet(),
  val mockSessionsCompleted: Int = 0,
  val mockScoreSum: Int = 0,
  val practiceScoreSum: Int = 0,
  val practiceEvaluationsCount: Int = 0,
  val history: List<InterviewHistoryEntry> = emptyList()
)
