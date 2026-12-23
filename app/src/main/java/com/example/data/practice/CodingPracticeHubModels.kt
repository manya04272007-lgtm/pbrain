package com.example.data.practice

import com.example.data.PbrainRepository
import com.example.model.AiCourseTab
import com.example.model.CCourseTab
import com.example.model.CppCourseTab
import com.example.model.CyberSecurityTab
import com.example.model.DataScienceCourseTab
import com.example.model.DsaCourseTab
import com.example.model.HtmlCssCourseTab
import com.example.model.JavaCourseTab
import com.example.model.LinuxCourseTab
import com.example.model.MLCourseTab
import com.example.model.PbrainActivityTelemetry
import com.example.model.PracticeMode
import com.example.model.PythonCourseTab
import com.example.model.RCourseTab
import com.example.model.Screen
import java.time.LocalDate

enum class HubChallengeCategory(val label: String) {
  CODING("Coding Problem"),
  BUG_HUNTER("Bug Hunter"),
  OUTPUT_MASTER("Output Master")
}

data class PracticeLanguageRoute(
  val id: String,
  val label: String,
  val shortCode: String,
  val accentHex: Long,
  val targetScreen: Screen
)

data class HubAchievement(
  val id: String,
  val title: String,
  val requirement: String,
  val unlocked: Boolean
)

data class HubChallengeEntry(
  val id: String,
  val title: String,
  val subtitle: String,
  val category: HubChallengeCategory,
  val languageLabel: String,
  val difficulty: String,
  val targetScreen: Screen,
  val practiceProblemId: String? = null
)

/**
 * Pure data & filtering layer for the redesigned Coding Practice Hub.
 * Pulls exclusively from real existing repositories and Phase 2's unified XP calculator
 * (zero dummy problems, zero fabricated XP or progress).
 */
object CodingPracticeHubHelper {

  /** All 12 planned programming/CS routes, each opening its exact existing Practice tab. */
  val languageRoutes: List<PracticeLanguageRoute> = listOf(
    PracticeLanguageRoute("c", "C", "C", 0xFF2563EB, Screen.CCourse(initialTab = CCourseTab.PRACTICE)),
    PracticeLanguageRoute("cpp", "C++", "C++", 0xFF7C3AED, Screen.CppCourse(initialTab = CppCourseTab.PRACTICE)),
    PracticeLanguageRoute("python", "Python", "Py", 0xFF059669, Screen.PythonCourse(initialTab = PythonCourseTab.PRACTICE)),
    PracticeLanguageRoute("java", "Java", "Ja", 0xFFD97706, Screen.JavaCourse(initialTab = JavaCourseTab.PRACTICE)),
    PracticeLanguageRoute("html_css", "HTML & CSS", "Web", 0xFFE11D48, Screen.HtmlCssCourse(initialTab = HtmlCssCourseTab.PRACTICE)),
    PracticeLanguageRoute("r", "R", "R", 0xFF0284C7, Screen.RCourse(initialTab = RCourseTab.PRACTICE)),
    PracticeLanguageRoute("sql_dbms", "SQL / DBMS", "SQL", 0xFF0D9488, Screen.QuizZone(initialCategoryId = "sql")),
    PracticeLanguageRoute("dsa", "DSA", "DSA", 0xFF4F46E5, Screen.DsaCourse(initialTab = DsaCourseTab.PRACTICE)),
    PracticeLanguageRoute("linux", "Linux", "CLI", 0xFF0369A1, Screen.LinuxCourse(initialTab = LinuxCourseTab.PRACTICE)),
    PracticeLanguageRoute("cyber", "Cyber", "Sec", 0xFF0F766E, Screen.CyberSecurityCourse(initialTab = CyberSecurityTab.PRACTICE)),
    PracticeLanguageRoute("data_science", "Data Sci", "DS", 0xFF047857, Screen.DataScienceCourse(initialTab = DataScienceCourseTab.PRACTICE)),
    PracticeLanguageRoute("ml", "ML", "ML", 0xFFBE123C, Screen.MachineLearningCourse(initialTab = MLCourseTab.PRACTICE)),
    PracticeLanguageRoute("ai", "AI", "AI", 0xFF6D28D9, Screen.AiCourse(initialTab = AiCourseTab.PRACTICE))
  )

  val difficultyFilters: List<String> = listOf("All", "Beginner", "Intermediate", "Advanced", "Expert")

  val allCatalogEntries: List<HubChallengeEntry> by lazy {
    val coding = PbrainRepository.practiceProblems.map { p ->
      HubChallengeEntry(
        id = p.id,
        title = p.title,
        subtitle = p.topic,
        category = HubChallengeCategory.CODING,
        languageLabel = "Multi-Lang",
        difficulty = normalizeDifficulty(p.difficulty),
        targetScreen = Screen.CodingPractice(PracticeMode.CODING_PROBLEMS),
        practiceProblemId = p.id
      )
    }
    val bugs = BugHunterData.allChallenges.map { b ->
      HubChallengeEntry(
        id = b.id,
        title = b.title,
        subtitle = b.topic,
        category = HubChallengeCategory.BUG_HUNTER,
        languageLabel = b.languageLabel,
        difficulty = b.difficulty.label,
        targetScreen = Screen.BugHunter
      )
    }
    val outputs = OutputMasterData.allChallenges.map { o ->
      HubChallengeEntry(
        id = o.id,
        title = o.title,
        subtitle = o.topic.label,
        category = HubChallengeCategory.OUTPUT_MASTER,
        languageLabel = o.languageLabel,
        difficulty = o.difficulty.label,
        targetScreen = Screen.OutputMaster
      )
    }
    coding + bugs + outputs
  }

  val availableLanguages: List<String> by lazy {
    listOf("All") + allCatalogEntries.map { it.languageLabel }.distinct().sorted()
  }

  fun normalizeDifficulty(raw: String): String {
    return when (raw.trim().lowercase()) {
      "easy", "beginner" -> "Beginner"
      "medium", "intermediate", "core" -> "Intermediate"
      "hard", "advanced" -> "Advanced"
      "expert" -> "Expert"
      else -> raw.ifBlank { "Intermediate" }
    }
  }

  /** Deterministic daily challenge from real existing practice problems. */
  fun dailyChallenge(date: LocalDate = LocalDate.now()): HubChallengeEntry {
    val pool = PbrainRepository.practiceProblems
    val idx = ((date.toEpochDay() % pool.size.toLong()) + pool.size) % pool.size
    val p = pool[idx.toInt()]
    return HubChallengeEntry(
      id = p.id,
      title = p.title,
      subtitle = p.topic,
      category = HubChallengeCategory.CODING,
      languageLabel = "Multi-Lang",
      difficulty = normalizeDifficulty(p.difficulty),
      targetScreen = Screen.CodingPractice(PracticeMode.CODING_PROBLEMS),
      practiceProblemId = p.id
    )
  }

  fun totalSolved(breakdown: PbrainXpBreakdown): Int =
    breakdown.practiceSolvedCount + breakdown.bugHunterSolvedCount + breakdown.outputMasterSolvedCount

  fun totalCatalogCount(): Int = allCatalogEntries.size

  fun achievements(breakdown: PbrainXpBreakdown, streakDays: Int): List<HubAchievement> {
    val solved = totalSolved(breakdown)
    return listOf(
      HubAchievement("first_solve", "First Solve", "1+ solved", solved >= 1),
      HubAchievement("bug_squasher", "Bug Squasher", "1+ bug fixed", breakdown.bugHunterSolvedCount >= 1),
      HubAchievement("output_trace", "Output Trace", "1+ predicted", breakdown.outputMasterSolvedCount >= 1),
      HubAchievement("streak_3", "Streak x3", "3+ active days", streakDays >= 3)
    )
  }

  fun achievementsFor(telemetry: PbrainActivityTelemetry): List<HubAchievement> {
    val breakdown = PbrainXpCalculator.computeBreakdown(telemetry)
    return achievements(breakdown, telemetry.activeDatesIso.size)
  }

  fun filterCatalog(
    query: String,
    language: String,
    difficulty: String
  ): List<HubChallengeEntry> {
    val q = query.trim().lowercase()
    return allCatalogEntries.filter { entry ->
      val langOk = language == "All" || entry.languageLabel.equals(language, ignoreCase = true)
      val diffOk = difficulty == "All" || entry.difficulty.equals(difficulty, ignoreCase = true)
      val queryOk = q.isEmpty() ||
        entry.title.lowercase().contains(q) ||
        entry.subtitle.lowercase().contains(q) ||
        entry.languageLabel.lowercase().contains(q) ||
        entry.category.label.lowercase().contains(q) ||
        entry.difficulty.lowercase().contains(q)
      langOk && diffOk && queryOk
    }
  }

  fun formatPracticeTime(seconds: Long): String {
    if (seconds <= 0L) return "0m"
    val mins = seconds / 60L
    if (mins < 60L) return "${mins}m"
    val hrs = mins / 60L
    val rem = mins % 60L
    return if (rem == 0L) "${hrs}h" else "${hrs}h ${rem}m"
  }
}
