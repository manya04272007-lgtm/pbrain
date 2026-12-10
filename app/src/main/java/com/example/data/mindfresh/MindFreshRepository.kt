package com.example.data.mindfresh

import androidx.compose.runtime.Immutable
import com.example.model.MindFreshCategory
import com.example.model.MindFreshDifficulty
import com.example.model.MindFreshQuestion
import java.time.LocalDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.random.Random

@Immutable
data class MindFreshPagedBatch(
  val questions: List<MindFreshQuestion>,
  val pageIndex: Int,
  val pageSize: Int,
  val totalInFilteredPool: Int,
  val totalCategoryQuestions: Int,
  val totalPages: Int,
  val hasNextPage: Boolean,
  val hasPreviousPage: Boolean
)

object MindFreshRepository {

  private const val MAX_CACHED_CATEGORIES = 4

  // Bounded LRU cache so opening Hub loads 0 categories and opening several categories
  // automatically evicts older banks to keep memory usage flat.
  private val categoryCache = object : LinkedHashMap<MindFreshCategory, List<MindFreshQuestion>>(
    MAX_CACHED_CATEGORIES + 1,
    0.75f,
    true
  ) {
    override fun removeEldestEntry(
      eldest: MutableMap.MutableEntry<MindFreshCategory, List<MindFreshQuestion>>?
    ): Boolean = size > MAX_CACHED_CATEGORIES
  }

  private val cacheLock = Any()

  fun questionCountEstimate(category: MindFreshCategory): Int {
    synchronized(cacheLock) {
      categoryCache[category]?.let { return it.size }
    }
    return category.estimatedQuestions
  }

  fun cachedCategoryCountForTest(): Int = synchronized(cacheLock) { categoryCache.size }

  fun clearCacheForTest() {
    synchronized(cacheLock) {
      categoryCache.clear()
    }
  }

  private fun generateCategoryBank(category: MindFreshCategory): List<MindFreshQuestion> {
    return when (category) {
      MindFreshCategory.LOGIC_PUZZLES -> MindFreshBankPart1.logicPuzzles()
      MindFreshCategory.NUMBER_PUZZLES -> MindFreshBankPart1.numberPuzzles()
      MindFreshCategory.MATH_BRAIN_TEASERS -> MindFreshBankPart1.mathBrainTeasers()
      MindFreshCategory.PATTERN_RECOGNITION -> MindFreshBankPart1.patternRecognition()
      MindFreshCategory.RIDDLES -> MindFreshBankPart1.riddles()
      MindFreshCategory.MEMORY_CHALLENGES -> MindFreshBankPart2.memoryChallenges()
      MindFreshCategory.MISSING_NUMBER_PUZZLES -> MindFreshBankPart2.missingNumberPuzzles()
      MindFreshCategory.CODING_LOGIC_PUZZLES -> MindFreshBankPart2.codingLogicPuzzles()
      MindFreshCategory.IQ_CHALLENGES -> MindFreshBankPart2.iqChallenges()
      MindFreshCategory.DAILY_BRAIN_CHALLENGE -> MindFreshBankPart2.dailyChallengeBank()
      MindFreshCategory.SEQUENCE_PUZZLES -> MindFreshBankPart3.sequencePuzzles()
      MindFreshCategory.ODD_ONE_OUT -> MindFreshBankPart3.oddOneOut()
      MindFreshCategory.CRITICAL_THINKING -> MindFreshBankPart3.criticalThinking()
      MindFreshCategory.MATHEMATICAL_REASONING -> MindFreshBankPart3.mathematicalReasoning()
      MindFreshCategory.VISUAL_PUZZLES -> MindFreshBankPart3.visualPuzzles()
    }
  }

  fun questionsFor(category: MindFreshCategory): List<MindFreshQuestion> {
    synchronized(cacheLock) {
      categoryCache[category]?.let { return it }
    }
    val generated = generateCategoryBank(category)
    synchronized(cacheLock) {
      categoryCache[category]?.let { return it }
      categoryCache[category] = generated
      return generated
    }
  }

  suspend fun loadPreviewBatchAsync(
    category: MindFreshCategory,
    difficulty: MindFreshDifficulty?,
    pageIndex: Int = 0,
    pageSize: Int = 5
  ): MindFreshPagedBatch = withContext(Dispatchers.Default) {
    val allInCat = questionsFor(category)
    val filtered = allInCat
      .filter { difficulty == null || it.difficulty == difficulty }
      .ifEmpty { allInCat }
    val safePageSize = pageSize.coerceAtLeast(1)
    val totalPages = ((filtered.size + safePageSize - 1) / safePageSize).coerceAtLeast(1)
    val clampedPage = pageIndex.coerceIn(0, totalPages - 1)
    val fromIdx = clampedPage * safePageSize
    val toIdx = minOf(fromIdx + safePageSize, filtered.size)
    MindFreshPagedBatch(
      questions = filtered.subList(fromIdx, toIdx).toList(),
      pageIndex = clampedPage,
      pageSize = safePageSize,
      totalInFilteredPool = filtered.size,
      totalCategoryQuestions = allInCat.size,
      totalPages = totalPages,
      hasNextPage = clampedPage + 1 < totalPages,
      hasPreviousPage = clampedPage > 0
    )
  }

  suspend fun loadChallengeBatchAsync(
    category: MindFreshCategory,
    difficulty: MindFreshDifficulty?,
    seenQuestionIds: Set<String>,
    count: Int = 10,
    dateKey: String = currentDateKey(),
    randomSeed: Long = System.nanoTime()
  ): List<MindFreshQuestion> = withContext(Dispatchers.Default) {
    buildChallengeSet(
      category = category,
      difficulty = difficulty,
      seenQuestionIds = seenQuestionIds,
      count = count,
      dateKey = dateKey,
      randomSeed = randomSeed
    )
  }

  fun buildChallengeSet(
    category: MindFreshCategory,
    difficulty: MindFreshDifficulty?,
    seenQuestionIds: Set<String>,
    count: Int = 10,
    dateKey: String = currentDateKey(),
    randomSeed: Long = System.nanoTime()
  ): List<MindFreshQuestion> {
    if (category == MindFreshCategory.DAILY_BRAIN_CHALLENGE) {
      // Mix daily bank + two deterministic rotating categories for the date
      // without materializing all 15 banks at once.
      val otherCats = MindFreshCategory.entries.filter { it != MindFreshCategory.DAILY_BRAIN_CHALLENGE }
      val dayHash = kotlin.math.abs(dateKey.hashCode())
      val bonusCatA = otherCats[dayHash % otherCats.size]
      val bonusCatB = otherCats[(dayHash + 5) % otherCats.size]

      val combinedPool = (questionsFor(MindFreshCategory.DAILY_BRAIN_CHALLENGE) +
        questionsFor(bonusCatA).take(25) +
        questionsFor(bonusCatB).take(25))
        .filter { difficulty == null || it.difficulty == difficulty }

      val seed = dateKey.hashCode().toLong() + randomSeed
      val unseen = combinedPool.filterNot { seenQuestionIds.contains(it.id) }.shuffled(Random(seed))
      val fallback = combinedPool.filter { seenQuestionIds.contains(it.id) }.shuffled(Random(seed + 1))
      return (unseen + fallback).take(count)
    }

    val pool = questionsFor(category)
      .filter { difficulty == null || it.difficulty == difficulty }
      .ifEmpty { questionsFor(category) }

    val rnd = Random(randomSeed)
    val unseen = pool.filterNot { seenQuestionIds.contains(it.id) }.shuffled(rnd)
    val seen = pool.filter { seenQuestionIds.contains(it.id) }.shuffled(rnd)
    return (unseen + seen).take(count)
  }

  fun currentDateKey(): String = try {
    LocalDate.now().toString()
  } catch (_: Throwable) {
    "2026-01-01"
  }
}
