package com.example.model

import com.squareup.moshi.JsonClass

enum class CyberSecurityTab(val label: String, val badge: String) {
  INFO("Information Zone", "Overview"),
  PRACTICE("Practice Zone", "Coding"),
  DASHBOARD("Analytics Dashboard", "Analytics"),
  CONCEPTS("Concepts & Fundamentals", "Concepts"),
  TOOLS("Cyber Security Tools", "Tools"),
  LINUX_SEC("Linux Security", "Linux"),
  NETWORKING("Networking Basics", "Network"),
  CRYPTOGRAPHY("Cryptography", "Crypto"),
  PYTHON_LABS("Python Security Practicals", "Python"),
  QUIZ("Quiz Zone", "Quiz"),
  NOTES("Notes Zone", "Notes"),
  VIVA("Viva Questions", "Viva"),
  INTERVIEW("Campus Interview Q&A", "Interview"),
  PROGRESS("Progress Tracker", "Progress")
}

enum class CyberLevel(val label: String) {
  BEGINNER("Beginner"),
  INTERMEDIATE("Intermediate"),
  ADVANCED("Advanced")
}

data class CyberOverviewPillar(
  val title: String,
  val subtitle: String,
  val description: String
)

data class CyberRoadmapStage(
  val stageNumber: Int,
  val level: CyberLevel,
  val title: String,
  val focusTopics: List<String>,
  val outcome: String
)

data class CyberCareerRole(
  val roleTitle: String,
  val focusArea: String,
  val coreSkills: String
)

data class CyberInfoTopicDetail(
  val id: String,
  val number: Int,
  val title: String,
  val definition: String,
  val explanation: String,
  val features: List<String>,
  val advantages: List<String>,
  val applications: List<String>,
  val realWorldExamples: List<String>,
  val importantConcepts: List<String>
)

data class CyberInformationZone(
  val headline: String,
  val introduction: String,
  val safetyCharter: String,
  val pillars: List<CyberOverviewPillar>,
  val roadmapStages: List<CyberRoadmapStage>,
  val careerRoles: List<CyberCareerRole>,
  val defensiveRules: List<String>,
  val topics: List<CyberInfoTopicDetail> = emptyList()
)

data class CyberConceptModule(
  val id: String,
  val number: Int,
  val title: String,
  val level: CyberLevel,
  val domainTag: String,
  val definition: String,
  val explanation: String,
  val keyPrinciples: List<String>,
  val defensiveExample: String,
  val commonMistakes: List<String>
)

data class CyberSecurityToolGuide(
  val id: String,
  val name: String,
  val category: String,
  val level: CyberLevel,
  val purpose: String,
  val safeCommand: String,
  val simulatedOutput: String,
  val defensiveUseCases: List<String>,
  val safetyGuardrail: String
)

data class CyberLinuxGuide(
  val id: String,
  val title: String,
  val area: String,
  val level: CyberLevel,
  val summary: String,
  val safeCommands: List<String>,
  val sampleOutput: String,
  val hardeningChecklist: List<String>
)

data class CyberNetworkTopic(
  val id: String,
  val title: String,
  val protocolOrLayer: String,
  val keyPorts: String,
  val level: CyberLevel,
  val explanation: String,
  val inspectionExample: String,
  val defensiveControls: List<String>
)

data class CyberCryptoConcept(
  val id: String,
  val title: String,
  val category: String,
  val level: CyberLevel,
  val summary: String,
  val strengths: List<String>,
  val pitfallsToAvoid: List<String>,
  val sampleUsage: String
)

data class CyberLabQa(
  val question: String,
  val answer: String
)

data class CyberPythonLab(
  val id: String,
  val number: Int,
  val title: String,
  val level: CyberLevel,
  val defenseGoal: String,
  val sourceCode: String,
  val sampleStdin: String,
  val expectedOutput: String,
  val securityTakeaways: List<String>,
  val aim: String = "",
  val theory: String = "",
  val algorithm: List<String> = emptyList(),
  val explanationSteps: List<String> = emptyList(),
  val sampleInputDescription: String = "",
  val chartTypes: List<String> = emptyList(),
  val graphicalOutputSummary: String = "",
  val advantages: List<String> = emptyList(),
  val realWorldApplications: List<String> = emptyList(),
  val vivaQuestions: List<CyberLabQa> = emptyList(),
  val interviewQuestions: List<CyberLabQa> = emptyList(),
  val expectsGraph: Boolean = true
)

data class CyberPracticeChallenge(
  val id: String,
  val number: Int,
  val title: String,
  val level: CyberLevel,
  val scenarioType: String,
  val scenarioPrompt: String,
  val artifactSnippet: String,
  val options: List<String>,
  val correctIndex: Int,
  val remediationExplanation: String
)

data class CyberQuizQuestion(
  val id: String,
  val number: Int,
  val level: CyberLevel,
  val topicTag: String,
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class CyberQaItem(
  val id: String,
  val number: Int,
  val level: CyberLevel,
  val category: String,
  val question: String,
  val answer: String,
  val keyTakeaway: String
)

@JsonClass(generateAdapter = true)
data class CyberStudyNote(
  val id: String,
  val title: String,
  val tag: String,
  val content: String,
  val isPinned: Boolean = false,
  val updatedAtMillis: Long = System.currentTimeMillis()
)

data class CyberSecurityProgress(
  val completedConceptIds: Set<String> = emptySet(),
  val completedToolIds: Set<String> = emptySet(),
  val completedLinuxIds: Set<String> = emptySet(),
  val completedNetworkIds: Set<String> = emptySet(),
  val completedCryptoIds: Set<String> = emptySet(),
  val completedPythonLabIds: Set<String> = emptySet(),
  val solvedPracticeIds: Set<String> = emptySet(),
  val quizSelections: Map<String, Int> = emptyMap(),
  val quizSubmittedIds: Set<String> = emptySet(),
  val bestQuizPercent: Int = 0,
  val reviewedVivaIds: Set<String> = emptySet(),
  val reviewedInterviewIds: Set<String> = emptySet(),
  val notes: List<CyberStudyNote> = emptyList(),
  val bookmarkedIds: Set<String> = emptySet()
)
