package com.example.model

import androidx.compose.runtime.Immutable

enum class MindFreshDifficulty(val label: String, val pointsMultiplier: Int, val secondsPerChallenge: Int) {
  EASY("Easy", 10, 180),
  MEDIUM("Medium", 15, 150),
  HARD("Hard", 25, 120)
}

@Immutable
enum class MindFreshCategory(
  val title: String,
  val subtitle: String,
  val accentHex: Long,
  val surfaceHex: Long,
  val estimatedQuestions: Int
) {
  LOGIC_PUZZLES("Logic Puzzles", "Deduction, knights, truth & scheduling", 0xFF16A34A, 0xFFECFDF5, 100),
  NUMBER_PUZZLES("Number Puzzles", "Digits, divisibility & number tricks", 0xFF2563EB, 0xFFEFF6FF, 102),
  MATH_BRAIN_TEASERS("Math Brain Teasers", "Rates, clocks, ages & ratios", 0xFF7C3AED, 0xFFF5F3FF, 102),
  PATTERN_RECOGNITION("Pattern Recognition", "Letter-number & geometric growth", 0xFF0891B2, 0xFFECFEFF, 102),
  RIDDLES("Riddles", "Tech, science & clever lateral riddles", 0xFFE11D48, 0xFFFFF1F2, 104),
  MEMORY_CHALLENGES("Memory Challenges", "Working memory, sequences & match grid", 0xFF4F46E5, 0xFFEEF2FF, 102),
  MISSING_NUMBER_PUZZLES("Missing Number Puzzles", "Cross grids, triangles & circles", 0xFFD97706, 0xFFFFFBEB, 102),
  CODING_LOGIC_PUZZLES("Coding Logic Puzzles", "Trace loops, bits, recursion & complexity", 0xFF0F766E, 0xFFF0FDFA, 102),
  IQ_CHALLENGES("IQ Challenges", "Analogies, directions, calendars & logic", 0xFF9333EA, 0xFFFAF5FF, 102),
  DAILY_BRAIN_CHALLENGE("Daily Brain Challenge", "Fresh daily timed mix for bonus rewards", 0xFFEA580C, 0xFFFFF7ED, 102),
  SEQUENCE_PUZZLES("Sequence Puzzles", "Recurrence rules & next-term prediction", 0xFF0284C7, 0xFFF0F9FF, 102),
  ODD_ONE_OUT("Odd One Out", "Spot the hidden outlier across properties", 0xFFBE123C, 0xFFFFF1F2, 102),
  CRITICAL_THINKING("Critical Thinking", "Assumptions, flaws, validity & evidence", 0xFF1D4ED8, 0xFFEFF6FF, 102),
  MATHEMATICAL_REASONING("Mathematical Reasoning", "Bounds, invariants & combinatorics", 0xFF059669, 0xFFECFDF5, 102),
  VISUAL_PUZZLES("Visual Puzzles", "3D cubes, grids, mirrors & geometry", 0xFF6D28D9, 0xFFF5F3FF, 102)
}

@Immutable
data class MindFreshQuestion(
  val id: String,
  val category: MindFreshCategory,
  val difficulty: MindFreshDifficulty,
  val prompt: String,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
)

@Immutable
data class MindFreshCategoryStat(
  val attemptedCount: Int = 0,
  val correctCount: Int = 0,
  val challengesCompleted: Int = 0,
  val bestScorePercent: Int = 0,
  val pointsEarned: Int = 0
)

@Immutable
data class MindFreshSessionHistory(
  val id: String,
  val categoryName: String,
  val difficultyLabel: String,
  val correctCount: Int,
  val totalQuestions: Int,
  val scorePercent: Int,
  val pointsEarned: Int,
  val timeUsedSeconds: Int,
  val isDaily: Boolean = false,
  val timestampMillis: Long = System.currentTimeMillis()
)

@Immutable
data class MindFreshProgressData(
  val totalPoints: Int = 0,
  val completedChallenges: Int = 0,
  val overallBestScorePercent: Int = 0,
  val dailyStreak: Int = 0,
  val completedDailyDates: Set<String> = emptySet(),
  val seenQuestionIds: Set<String> = emptySet(),
  val categoryStats: Map<String, MindFreshCategoryStat> = emptyMap(),
  val history: List<MindFreshSessionHistory> = emptyList()
)
