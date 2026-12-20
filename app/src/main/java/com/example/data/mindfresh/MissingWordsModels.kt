package com.example.data.mindfresh

import androidx.compose.runtime.Immutable

enum class MissingWordsDifficulty(
  val label: String,
  val gridSize: Int,
  val basePoints: Int,
  val tierOrder: Int
) {
  BEGINNER("Beginner", 5, 100, 0),
  INTERMEDIATE("Intermediate", 6, 150, 1),
  ADVANCED("Advanced", 7, 220, 2),
  EXPERT("Expert", 7, 300, 3)
}

enum class MissingWordsSubject(
  val id: String,
  val displayName: String,
  val shortLabel: String,
  val accentHex: Long
) {
  C("c", "C", "C", 0xFF2563EBL),
  CPP("cpp", "C++", "C++", 0xFF7C3AEDL),
  JAVA("java", "Java", "Java", 0xFFD97706L),
  PYTHON("python", "Python", "Py", 0xFF059669L),
  HTML("html", "HTML", "HTML", 0xFFE11D48L),
  CSS("css", "CSS", "CSS", 0xFF0284C7L),
  JAVASCRIPT("javascript", "JavaScript", "JS", 0xFFCA8A04L),
  R("r", "R", "R", 0xFF0369A1L),
  SQL("sql", "SQL", "SQL", 0xFF0F766EL),
  DSA("dsa", "DSA", "DSA", 0xFF0D9488L),
  LINUX("linux", "Linux", "CLI", 0xFF334155L),
  AI("ai", "AI", "AI", 0xFF6366F1L),
  ML("ml", "Machine Learning", "ML", 0xFF9333EAL)
}

enum class WordDirection(val dr: Int, val dc: Int, val label: String) {
  HORIZONTAL(0, 1, "left to right"),
  VERTICAL(1, 0, "top to bottom"),
  DIAGONAL_DOWN(1, 1, "diagonally down-right"),
  DIAGONAL_UP(-1, 1, "diagonally up-right")
}

@Immutable
data class GridCoord(val row: Int, val col: Int)

@Immutable
data class MissingWordEntry(
  val id: String,
  val subject: MissingWordsSubject,
  val difficulty: MissingWordsDifficulty,
  val sentenceWithBlank: String,
  val missingWord: String,
  val hint: String
)

@Immutable
data class MissingWordLevel(
  val levelNumber: Int,
  val subject: MissingWordsSubject,
  val difficulty: MissingWordsDifficulty,
  val words: List<MissingWordEntry>
) {
  val displayGridSize: Int
    get() = maxOf(difficulty.gridSize, words.maxOfOrNull { it.missingWord.length } ?: 5).coerceIn(5, 8)
}

@Immutable
data class PlacedWord(
  val entry: MissingWordEntry,
  val coords: List<GridCoord>,
  val direction: WordDirection
)

@Immutable
data class MissingWordBoard(
  val level: MissingWordLevel,
  val gridSize: Int,
  val letters: List<List<Char>>,
  val placedWords: List<PlacedWord>
)

@Immutable
data class MissingWordsProgress(
  val completedLevels: Set<Int> = emptySet(),
  val unlockedLevels: Set<Int> = setOf(1, 14, 27, 40),
  val bestStarsByLevel: Map<Int, Int> = emptyMap(),
  val bestScoreByLevel: Map<Int, Int> = emptyMap(),
  val totalScore: Int = 0,
  val totalWordsFound: Int = 0
) {
  val totalStars: Int
    get() = bestStarsByLevel.values.sum()
}
