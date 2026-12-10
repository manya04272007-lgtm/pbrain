package com.example.data.mindfresh.db

import android.content.Context
import android.util.Log
import com.example.data.mindfresh.MindFreshPagedBatch
import com.example.data.mindfresh.MindFreshRepository
import com.example.model.MindFreshCategory
import com.example.model.MindFreshDifficulty
import com.example.model.MindFreshProgressData
import com.example.model.MindFreshQuestion
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import kotlin.random.Random

private const val TAG = "MindFreshCacheRepo"
private const val CURRENT_BANK_VERSION = 1

class MindFreshCacheRepository(
  private val dao: MindFreshDao
) {

  private val categoryMutexes = ConcurrentHashMap<MindFreshCategory, Mutex>()

  private val moshi: Moshi by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
    Moshi.Builder()
      .add(KotlinJsonAdapterFactory())
      .build()
  }

  private val progressAdapter by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
    moshi.adapter(MindFreshProgressData::class.java)
  }

  val categoryCacheCountsFlow: Flow<Map<String, Int>> =
    dao.observeCategoryCacheMeta()
      .map { list -> list.associate { it.categoryName to it.questionCount } }
      .catch { emit(emptyMap()) }
      .flowOn(Dispatchers.IO)

  val progressSnapshotFlow: Flow<MindFreshProgressData?> =
    dao.observeProgressSnapshot()
      .map { entity ->
        val json = entity?.progressJson ?: return@map null
        runCatching { progressAdapter.fromJson(json) }.getOrNull()
      }
      .catch { emit(null) }
      .flowOn(Dispatchers.IO)

  fun observeCategoryQuestions(category: MindFreshCategory): Flow<List<MindFreshQuestion>> =
    dao.observeQuestionsByCategory(category)
      .map { rows -> rows.map { it.toDomainModel() } }
      .catch { emit(emptyList()) }
      .flowOn(Dispatchers.IO)

  suspend fun ensureCategoryCached(category: MindFreshCategory): Int = withContext(Dispatchers.IO) {
    val mutex = categoryMutexes.getOrPut(category) { Mutex() }
    mutex.withLock {
      val meta = dao.getCategoryCacheMeta(category.name)
      val existingCount = if (meta != null && meta.bankVersion >= CURRENT_BANK_VERSION && meta.questionCount > 0) {
        dao.countCategoryQuestions(category)
      } else {
        0
      }
      if (existingCount > 0) {
        return@withLock existingCount
      }

      val generated = MindFreshRepository.questionsFor(category)
      val now = System.currentTimeMillis()
      val entities = generated.mapIndexed { idx, q ->
        MindFreshQuestionEntity.fromDomainModel(
          question = q,
          orderIndex = idx,
          cachedAtMillis = now
        )
      }
      val newMeta = MindFreshCategoryCacheEntity(
        categoryName = category.name,
        questionCount = entities.size,
        bankVersion = CURRENT_BANK_VERSION,
        lastSyncedMillis = now
      )
      dao.replaceCategoryQuestions(category, newMeta, entities)
      entities.size
    }
  }

  suspend fun loadPreviewBatch(
    category: MindFreshCategory,
    difficulty: MindFreshDifficulty?,
    pageIndex: Int = 0,
    pageSize: Int = 5
  ): MindFreshPagedBatch = withContext(Dispatchers.IO) {
    try {
      val totalInCategory = ensureCategoryCached(category)
      val filteredCount = dao.countQuestions(category, difficulty)
      val effectiveDifficulty = if (filteredCount > 0) difficulty else null
      val totalPool = if (filteredCount > 0) filteredCount else totalInCategory

      val safePageSize = pageSize.coerceAtLeast(1)
      val totalPages = ((totalPool + safePageSize - 1) / safePageSize).coerceAtLeast(1)
      val clampedPage = pageIndex.coerceIn(0, totalPages - 1)
      val offset = clampedPage * safePageSize

      val paged = dao.getPagedQuestions(
        category = category,
        difficulty = effectiveDifficulty,
        limit = safePageSize,
        offset = offset
      ).map { it.toDomainModel() }

      MindFreshPagedBatch(
        questions = paged,
        pageIndex = clampedPage,
        pageSize = safePageSize,
        totalInFilteredPool = totalPool,
        totalCategoryQuestions = totalInCategory,
        totalPages = totalPages,
        hasNextPage = clampedPage + 1 < totalPages,
        hasPreviousPage = clampedPage > 0
      )
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.w(TAG, "Room preview query failed for ${category.name}; using repository fallback", e)
      MindFreshRepository.loadPreviewBatchAsync(category, difficulty, pageIndex, pageSize)
    }
  }

  suspend fun loadChallengeBatch(
    category: MindFreshCategory,
    difficulty: MindFreshDifficulty?,
    seenQuestionIds: Set<String>,
    count: Int = 10,
    dateKey: String = MindFreshRepository.currentDateKey(),
    randomSeed: Long = System.nanoTime()
  ): List<MindFreshQuestion> = withContext(Dispatchers.IO) {
    try {
      if (category == MindFreshCategory.DAILY_BRAIN_CHALLENGE) {
        ensureCategoryCached(MindFreshCategory.DAILY_BRAIN_CHALLENGE)
        val otherCats = MindFreshCategory.entries.filter { it != MindFreshCategory.DAILY_BRAIN_CHALLENGE }
        val dayHash = kotlin.math.abs(dateKey.hashCode())
        val bonusCatA = otherCats[dayHash % otherCats.size]
        val bonusCatB = otherCats[(dayHash + 5) % otherCats.size]
        ensureCategoryCached(bonusCatA)
        ensureCategoryCached(bonusCatB)

        val dailyPool = dao.getQuestionsForCategory(MindFreshCategory.DAILY_BRAIN_CHALLENGE, difficulty)
          .map { it.toDomainModel() }
        val bonusPoolA = dao.getPagedQuestions(bonusCatA, difficulty, limit = 25, offset = 0)
          .map { it.toDomainModel() }
        val bonusPoolB = dao.getPagedQuestions(bonusCatB, difficulty, limit = 25, offset = 0)
          .map { it.toDomainModel() }
        val combined = (dailyPool + bonusPoolA + bonusPoolB).ifEmpty {
          dao.getQuestionsForCategory(MindFreshCategory.DAILY_BRAIN_CHALLENGE, null).map { it.toDomainModel() }
        }
        val seed = dateKey.hashCode().toLong() + randomSeed
        val unseen = combined.filterNot { seenQuestionIds.contains(it.id) }.shuffled(Random(seed))
        val fallback = combined.filter { seenQuestionIds.contains(it.id) }.shuffled(Random(seed + 1))
        return@withContext (unseen + fallback).take(count)
      }

      ensureCategoryCached(category)
      val filtered = dao.getQuestionsForCategory(category, difficulty).map { it.toDomainModel() }
      val pool = filtered.ifEmpty {
        dao.getQuestionsForCategory(category, null).map { it.toDomainModel() }
      }
      val rnd = Random(randomSeed)
      val unseen = pool.filterNot { seenQuestionIds.contains(it.id) }.shuffled(rnd)
      val seen = pool.filter { seenQuestionIds.contains(it.id) }.shuffled(rnd)
      (unseen + seen).take(count)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.w(TAG, "Room challenge load failed for ${category.name}; using repository fallback", e)
      MindFreshRepository.loadChallengeBatchAsync(
        category = category,
        difficulty = difficulty,
        seenQuestionIds = seenQuestionIds,
        count = count,
        dateKey = dateKey,
        randomSeed = randomSeed
      )
    }
  }

  suspend fun saveProgressSnapshot(data: MindFreshProgressData) {
    withContext(Dispatchers.IO) {
      runCatching {
        dao.upsertProgressSnapshot(
          MindFreshProgressCacheEntity(
            snapshotKey = "default",
            progressJson = progressAdapter.toJson(data),
            updatedAtMillis = System.currentTimeMillis()
          )
        )
      }.onFailure { e ->
        if (e is CancellationException) throw e
        Log.w(TAG, "Failed to persist Mind Fresh snapshot to Room", e)
      }
    }
  }

  suspend fun getCachedProgressSnapshot(): MindFreshProgressData? = withContext(Dispatchers.IO) {
    runCatching {
      val json = dao.getProgressSnapshot()?.progressJson ?: return@runCatching null
      progressAdapter.fromJson(json)
    }.getOrNull()
  }

  companion object {
    @Volatile
    private var INSTANCE: MindFreshCacheRepository? = null

    @Volatile
    private var instanceAppRef: java.lang.ref.WeakReference<Context>? = null

    fun getInstance(context: Context): MindFreshCacheRepository {
      val appContext = context.applicationContext ?: context
      val existing = INSTANCE
      if (existing != null && instanceAppRef?.get() === appContext) {
        return existing
      }
      return synchronized(this) {
        val doubleChecked = INSTANCE
        if (doubleChecked != null && instanceAppRef?.get() === appContext) {
          doubleChecked
        } else {
          MindFreshCacheRepository(
            PbrainMindFreshDatabase.getInstance(appContext).mindFreshDao()
          ).also {
            INSTANCE = it
            instanceAppRef = java.lang.ref.WeakReference(appContext)
          }
        }
      }
    }
  }
}
