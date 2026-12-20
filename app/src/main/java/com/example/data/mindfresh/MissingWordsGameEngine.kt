package com.example.data.mindfresh

import kotlin.math.max
import kotlin.random.Random

/**
 * Generates deterministic, solvable word-search boards for every level with guaranteed
 * horizontal, vertical, and diagonal word placements.
 */
object MissingWordsGameEngine {

  private const val FILLER_ALPHABET = "ABCDEFGHIJKLMNOPQRSTUVWXYZ"

  fun buildBoard(level: MissingWordLevel, seed: Long = level.levelNumber * 7919L): MissingWordBoard {
    val maxWordLen = level.words.maxOfOrNull { it.missingWord.length } ?: 5
    val baseGridSize = max(level.difficulty.gridSize, maxWordLen).coerceIn(5, 8)
    val preferredDirs = listOf(
      WordDirection.HORIZONTAL,
      WordDirection.VERTICAL,
      WordDirection.DIAGONAL_DOWN,
      WordDirection.DIAGONAL_UP
    )
    // Place longest words first for reliable non-conflicting placement while mixing H/V/D
    val sortedEntries = level.words.sortedByDescending { it.missingWord.length }

    for (extra in 0..2) {
      val gridSize = (baseGridSize + extra).coerceAtMost(8)
      val attempts = if (extra == 0) 24 else 16
      for (attempt in 0 until attempts) {
        val rng = Random(seed + extra * 1009L + attempt * 97L)
        val grid = Array(gridSize) { CharArray(gridSize) { '\u0000' } }
        val placedMap = LinkedHashMap<String, PlacedWord>()
        var allPlaced = true

        for (idx in sortedEntries.indices) {
          val entry = sortedEntries[idx]
          val word = entry.missingWord.uppercase()
          val dirOrder = buildList {
            add(preferredDirs[(idx + level.levelNumber + attempt) % preferredDirs.size])
            preferredDirs.forEach { d -> if (d !in this) add(d) }
          }
          val placed = placeWord(grid, gridSize, entry, word, dirOrder, rng)
          if (placed == null) {
            allPlaced = false
            break
          }
          placedMap[entry.id] = placed
        }

        if (allPlaced) {
          for (r in 0 until gridSize) {
            for (c in 0 until gridSize) {
              if (grid[r][c] == '\u0000') {
                grid[r][c] = FILLER_ALPHABET[rng.nextInt(FILLER_ALPHABET.length)]
              }
            }
          }
          val letters = grid.map { row -> row.toList() }
          val orderedPlaced = level.words.mapNotNull { placedMap[it.id] }
          return MissingWordBoard(
            level = level,
            gridSize = gridSize,
            letters = letters,
            placedWords = orderedPlaced
          )
        }
      }
    }
    error("Unable to place all words for level ${level.levelNumber}")
  }

  private fun placeWord(
    grid: Array<CharArray>,
    size: Int,
    entry: MissingWordEntry,
    word: String,
    dirOrder: List<WordDirection>,
    rng: Random
  ): PlacedWord? {
    for (dir in dirOrder) {
      val candidates = mutableListOf<List<GridCoord>>()
      for (r in 0 until size) {
        for (c in 0 until size) {
          val endR = r + dir.dr * (word.length - 1)
          val endC = c + dir.dc * (word.length - 1)
          if (endR !in 0 until size || endC !in 0 until size) continue

          var fits = true
          var overlaps = 0
          val coords = ArrayList<GridCoord>(word.length)
          for (i in word.indices) {
            val cr = r + dir.dr * i
            val cc = c + dir.dc * i
            val existing = grid[cr][cc]
            if (existing != '\u0000' && existing != word[i]) {
              fits = false
              break
            }
            if (existing == word[i]) overlaps++
            coords.add(GridCoord(cr, cc))
          }
          if (fits) {
            // Prioritize clean placements (slight bonus for crossing matching letters when helpful)
            candidates.add(coords)
          }
        }
      }
      if (candidates.isNotEmpty()) {
        val chosen = candidates[rng.nextInt(candidates.size)]
        chosen.forEachIndexed { i, coord ->
          grid[coord.row][coord.col] = word[i]
        }
        return PlacedWord(entry = entry, coords = chosen, direction = dir)
      }
    }
    return null
  }

  fun selectedString(board: MissingWordBoard, coords: List<GridCoord>): String =
    coords.mapNotNull { board.letters.getOrNull(it.row)?.getOrNull(it.col) }.joinToString("")

  fun isStraightContiguousLine(coords: List<GridCoord>): Boolean {
    if (coords.isEmpty()) return false
    if (coords.toSet().size != coords.size) return false
    if (coords.size == 1) return true
    val dr = coords[1].row - coords[0].row
    val dc = coords[1].col - coords[0].col
    val stepValid = (dr in -1..1) && (dc in -1..1) && (dr != 0 || dc != 0)
    if (!stepValid) return false
    for (i in 2 until coords.size) {
      if (coords[i].row - coords[i - 1].row != dr || coords[i].col - coords[i - 1].col != dc) {
        return false
      }
    }
    return true
  }

  fun checkSelection(board: MissingWordBoard, targetWord: String, coords: List<GridCoord>): Boolean {
    if (coords.size != targetWord.length) return false
    if (coords.any { it.row !in 0 until board.gridSize || it.col !in 0 until board.gridSize }) return false
    if (!isStraightContiguousLine(coords)) return false
    return selectedString(board, coords).equals(targetWord, ignoreCase = true)
  }

  fun checkSelection(targetWord: String, selectedLetters: String): Boolean =
    selectedLetters.equals(targetWord, ignoreCase = true)

  fun computeStars(hintsUsed: Int, wrongAttempts: Int): Int {
    val penalty = hintsUsed + wrongAttempts
    return when {
      penalty == 0 -> 5
      penalty == 1 -> 4
      penalty <= 3 -> 3
      penalty <= 5 -> 2
      else -> 1
    }
  }

  fun computeScore(
    difficulty: MissingWordsDifficulty,
    stars: Int,
    wordsFound: Int
  ): Int = difficulty.basePoints + (stars * 30) + (wordsFound * 25)
}
