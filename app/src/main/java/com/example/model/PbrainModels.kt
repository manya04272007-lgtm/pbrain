package com.example.model

import androidx.compose.ui.graphics.Color
import com.example.ai.AiStudioTab
import com.example.ai.ThreeDSceneId
import com.example.ui.theme.PbrainIndigoPrimary

enum class TopicCategory(val displayName: String) {
  PROGRAMMING_LANGUAGES("Programming Languages"),
  LINUX("Linux"),
  R_PROGRAMMING("R Programming"),
  DATA_SCIENCE("Data Science"),
  MACHINE_LEARNING("Machine Learning"),
  ARTIFICIAL_INTELLIGENCE("Artificial Intelligence"),
  DSA("Data Structures & Algorithms"),
  CODING_PRACTICE("Coding Practice"),
  QUIZ("Quiz"),
  CAMPUS_INTERVIEW_PREP("Campus Interview Preparation"),
  STUDENT_PROFILE("Student Profile")
}

data class KeyConcept(
  val title: String,
  val description: String,
  val codeSnippet: String? = null
)

data class HomeTopicItem(
  val id: String,
  val title: String,
  val subtitle: String,
  val shortDescription: String = subtitle,
  val category: TopicCategory,
  val tag: String,
  val totalLessons: Int,
  val difficulty: String,
  val accentColor: Color = PbrainIndigoPrimary,
  val pillBackgroundColor: Color = Color(0xFFE0ECFF),
  val pillTextColor: Color = Color(0xFF1D4ED8),
  val keyConcepts: List<KeyConcept> = emptyList(),
  val practicalTips: List<String> = emptyList()
)

data class PracticeProblem(
  val id: String,
  val title: String,
  val topic: String,
  val difficulty: String,
  val description: String,
  val sampleInput: String,
  val sampleOutput: String,
  val starterCode: String,
  val solutionCode: String,
  val explanation: String
)

data class BugChallenge(
  val id: String,
  val title: String,
  val language: String,
  val buggyCode: String,
  val options: List<String>,
  val correctOptionIndex: Int,
  val explanation: String
)

data class OutputChallenge(
  val id: String,
  val title: String,
  val language: String,
  val code: String,
  val options: List<String>,
  val correctOptionIndex: Int,
  val explanation: String
)

data class QuizQuestion(
  val id: String,
  val topic: String,
  val mode: String = "MCQ", // "MCQ", "QUICK", "DAILY"
  val question: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

data class InterviewCard(
  val id: String,
  val category: String,
  val question: String,
  val answer: String,
  val keyTakeaway: String
)

data class LogicPuzzle(
  val id: String,
  val title: String,
  val prompt: String,
  val hint: String,
  val answer: String
)

data class CodingRiddle(
  val id: String,
  val question: String,
  val answer: String
)

data class ProgrammingMeme(
  val id: String,
  val title: String,
  val setup: String,
  val punchline: String,
  val tag: String
)

enum class PbrainThemeMode(val label: String, val subtitle: String) {
  SYSTEM("System", "Match Android system theme"),
  LIGHT("Light", "Crisp daylight developer UI"),
  DARK("Dark", "Midnight low-glare studio")
}

enum class ProfileActivityStatus(val label: String) {
  SUCCESS("Success"),
  FAILED("Failed"),
  PRACTICED("Practiced"),
  COMPLETED("Completed")
}

data class RecentCodingActivityItem(
  val id: String,
  val title: String,
  val languageId: String,
  val languageLabel: String,
  val status: ProfileActivityStatus,
  val durationSeconds: String? = null,
  val detail: String = "",
  val timestampMillis: Long = System.currentTimeMillis()
)

data class LanguageSkillStat(
  val language: CompilerLanguage,
  val displayName: String,
  val runsCount: Int,
  val successfulRuns: Int,
  val lessonsCompleted: Int,
  val progressFraction: Float,
  val levelLabel: String
)

data class ProfileBadgeMilestone(
  val id: String,
  val title: String,
  val description: String,
  val unlocked: Boolean,
  val progressLabel: String
)

data class ProfileAccountSettings(
  val defaultCompilerLanguage: CompilerLanguage = CompilerLanguage.PYTHON,
  val autoSaveCodeHistory: Boolean = true,
  val dailyPracticeReminders: Boolean = true
)

data class ProfilePrivacySettings(
  val hideEmailInHeader: Boolean = false,
  val privateActivityMode: Boolean = false,
  val analyticsTelemetryEnabled: Boolean = true,
  val securityPinEnabled: Boolean = false,
  val securityPinHash: String = ""
)

data class PbrainActivityTelemetry(
  val totalProgramsExecuted: Int = 0,
  val successfulPrograms: Int = 0,
  val failedPrograms: Int = 0,
  val totalPracticeSeconds: Long = 0L,
  val perLanguageTotalRuns: Map<String, Int> = emptyMap(),
  val perLanguageSuccessfulRuns: Map<String, Int> = emptyMap(),
  val activeDatesIso: Set<String> = emptySet(),
  val quizAttemptsCount: Int = 0,
  val quizScoreSumPercent: Int = 0,
  val solvedPracticeIds: Set<String> = emptySet(),
  val bugHunterSolvedIds: Set<String> = emptySet(),
  val outputMasterSolvedIds: Set<String> = emptySet(),
  val recentActivity: List<RecentCodingActivityItem> = emptyList()
)

data class StudentProfileData(
  val userId: String = "PB-DEV-0001",
  val name: String = "Pbrain Developer",
  val college: String = "",
  val degree: String = "Computer Science & Engineering",
  val email: String = "",
  val bio: String = "Building problem-solving fluency across algorithms, systems, and data science.",
  val targetRole: String = "Software & AI Engineer",
  val avatarPath: String? = null,
  val isLoggedIn: Boolean = true,
  val streakDays: Int = 0,
  val solvedProblemsCount: Int = 0,
  val completedCoursesCount: Int = 0,
  val quizAverageScore: Int = 0,
  val badges: List<String> = emptyList(),
  val learningGoal: String = "Learn, practice, and build rock-solid programming logic"
)

enum class PracticeMode(val label: String) {
  CODING_PROBLEMS("Coding Problems"),
  FIND_THE_BUG("Find the Bug"),
  GUESS_THE_OUTPUT("Guess the Output")
}

enum class QuizMode(val label: String) {
  PROGRAMMING_MCQS("Programming MCQs"),
  QUICK_QUIZ("Quick Quiz"),
  DAILY_CHALLENGE("Daily Challenge")
}

enum class MindFreshTab(val label: String) {
  LOGIC_PUZZLES("Logic Puzzles"),
  MEMORY_GAME("Memory Game"),
  CODING_RIDDLES("Coding Riddles"),
  PROGRAMMING_MEMES("Programming Memes")
}

sealed class Screen {
  data object Home : Screen()
  data object Learn : Screen()
  data class CCourse(
    val initialTab: CCourseTab = CCourseTab.HOME,
    val initialLessonId: String? = null
  ) : Screen()
  data class CppCourse(
    val initialTab: CppCourseTab = CppCourseTab.HOME,
    val initialLessonId: String? = null
  ) : Screen()
  data class PythonCourse(
    val initialTab: PythonCourseTab = PythonCourseTab.HOME,
    val initialLessonId: String? = null
  ) : Screen()
  data class JavaCourse(
    val initialTab: JavaCourseTab = JavaCourseTab.HOME,
    val initialLessonId: String? = null
  ) : Screen()
  data class HtmlCssCourse(
    val initialTab: HtmlCssCourseTab = HtmlCssCourseTab.HOME,
    val initialLessonId: String? = null
  ) : Screen()
  data class RCourse(
    val initialTab: RCourseTab = RCourseTab.HOME,
    val initialLessonId: String? = null
  ) : Screen()
  data class DataScienceCourse(
    val initialTab: DataScienceCourseTab = DataScienceCourseTab.HOME,
    val initialLessonId: String? = null
  ) : Screen()
  data class MachineLearningCourse(
    val initialTab: MLCourseTab = MLCourseTab.HOME,
    val initialLessonId: String? = null,
    val initialProjectId: String? = null
  ) : Screen()
  data class AiCourse(
    val initialTab: AiCourseTab = AiCourseTab.HOME,
    val initialLessonId: String? = null,
    val initialProjectId: String? = null
  ) : Screen()
  data class LinuxCourse(
    val initialTab: LinuxCourseTab = LinuxCourseTab.HOME,
    val initialLessonId: String? = null,
    val initialProjectId: String? = null
  ) : Screen()
  data class CyberSecurityCourse(
    val initialTab: CyberSecurityTab = CyberSecurityTab.INFO
  ) : Screen()
  data class DsaCourse(
    val initialTab: DsaCourseTab = DsaCourseTab.HOME,
    val initialTopicId: String? = null,
    val initialPracticeId: String? = null
  ) : Screen()
  data class TopicDetail(val topic: HomeTopicItem) : Screen()
  data class CodingPractice(val mode: PracticeMode = PracticeMode.CODING_PROBLEMS) : Screen()
  data object BugHunter : Screen()
  data object OutputMaster : Screen()
  data class Quiz(val mode: QuizMode = QuizMode.PROGRAMMING_MCQS) : Screen()
  data class QuizZone(val initialCategoryId: String? = null) : Screen()
  data class TechnicalMcqBank(val initialSubjectId: String? = null) : Screen()
  data class CodePlayground(val initialLanguage: CompilerLanguage = CompilerLanguage.PYTHON) : Screen()
  data class LearningRoadmap(val initialPathId: String? = null) : Screen()
  data object LinuxTerminal : Screen()
  data class MindFresh(val tab: MindFreshTab? = null) : Screen()
  data object Progress : Screen()
  data object InterviewPrep : Screen()
  data object Profile : Screen()
  data object StorageBackup : Screen()
  data class AiStudio(
    val initialTab: AiStudioTab = AiStudioTab.CHAT_AND_SEARCH,
    val initialSearchGrounding: Boolean = false,
    val initialPrompt: String? = null,
    val autoSendInitialPrompt: Boolean = false,
    val initial3DScene: ThreeDSceneId? = null
  ) : Screen()
}
