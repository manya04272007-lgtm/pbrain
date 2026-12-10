package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch

internal val Context.masteryProgressDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "pbrain_mastery_progress"
)

@JsonClass(generateAdapter = true)
data class QuizScoreRecord(
  val quizId: String,
  val title: String,
  val bestScorePercent: Int,
  val latestScorePercent: Int,
  val attemptsCount: Int = 1,
  val updatedAtMillis: Long = System.currentTimeMillis()
)

enum class MasteryTier(
  val label: String,
  val minPercent: Int
) {
  EXPLORER("Explorer", 0),
  APPRENTICE("Apprentice", 15),
  BUILDER("Builder", 40),
  PROFICIENT("Proficient", 70),
  MASTER("Master", 90);

  companion object {
    fun fromPercent(percent: Int): MasteryTier {
      val clamped = percent.coerceIn(0, 100)
      return entries.lastOrNull { clamped >= it.minPercent } ?: EXPLORER
    }
  }
}

data class OverallMasterySummary(
  val completedLessonIds: Set<String> = emptySet(),
  val quizScores: Map<String, QuizScoreRecord> = emptyMap(),
  val totalCurriculumLessons: Int = MasteryProgressCalculator.DEFAULT_BASELINE_LESSONS,
  val lessonCompletionPercent: Int = 0,
  val averageQuizScorePercent: Int = 0,
  val overallMasteryPercent: Int = 0,
  val masteryTier: MasteryTier = MasteryTier.EXPLORER
) {
  val completedLessonsCount: Int
    get() = completedLessonIds.size

  val quizzesCompletedCount: Int
    get() = quizScores.size
}

object MasteryProgressCalculator {
  const val DEFAULT_BASELINE_LESSONS = 10

  fun computeSummary(
    completedLessonIds: Set<String>,
    quizScores: Map<String, QuizScoreRecord>,
    baselineTotalLessons: Int = DEFAULT_BASELINE_LESSONS
  ): OverallMasterySummary {
    val denominator = maxOf(baselineTotalLessons.coerceAtLeast(1), completedLessonIds.size)
    val lessonPercent = ((completedLessonIds.size.toFloat() / denominator.toFloat()) * 100f)
      .roundToInt()
      .coerceIn(0, 100)

    val avgQuizPercent = if (quizScores.isEmpty()) {
      0
    } else {
      quizScores.values
        .map { it.bestScorePercent.coerceIn(0, 100) }
        .average()
        .roundToInt()
        .coerceIn(0, 100)
    }

    val overallPercent = ((lessonPercent * 0.50f) + (avgQuizPercent * 0.50f))
      .roundToInt()
      .coerceIn(0, 100)

    return OverallMasterySummary(
      completedLessonIds = completedLessonIds,
      quizScores = quizScores,
      totalCurriculumLessons = denominator,
      lessonCompletionPercent = lessonPercent,
      averageQuizScorePercent = avgQuizPercent,
      overallMasteryPercent = overallPercent,
      masteryTier = MasteryTier.fromPercent(overallPercent)
    )
  }
}

class MasteryProgressDataStore(context: Context) {

  private val appContext = context.applicationContext

  private object Keys {
    val COMPLETED_LESSON_IDS = stringSetPreferencesKey("mastery_completed_lesson_ids")
    val QUIZ_SCORES_JSON = stringPreferencesKey("mastery_quiz_scores_json")
  }

  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val quizListType = Types.newParameterizedType(List::class.java, QuizScoreRecord::class.java)
  private val quizListAdapter = moshi.adapter<List<QuizScoreRecord>>(quizListType)

  val masteryFlow: Flow<OverallMasterySummary> = appContext.masteryProgressDataStore.data.map { prefs ->
    val completed = prefs[Keys.COMPLETED_LESSON_IDS].orEmpty()
    val scores = decodeQuizScores(prefs[Keys.QUIZ_SCORES_JSON])
    MasteryProgressCalculator.computeSummary(
      completedLessonIds = completed,
      quizScores = scores
    )
  }

  suspend fun readSnapshot(): OverallMasterySummary = masteryFlow.first()

  suspend fun setLessonCompleted(lessonId: String, completed: Boolean) {
    val normalized = lessonId.trim()
    if (normalized.isEmpty()) return
    appContext.masteryProgressDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_LESSON_IDS].orEmpty().toMutableSet()
      if (completed) {
        current.add(normalized)
      } else {
        current.remove(normalized)
      }
      prefs[Keys.COMPLETED_LESSON_IDS] = current
    }
  }

  suspend fun toggleLessonCompleted(lessonId: String): Boolean {
    val normalized = lessonId.trim()
    if (normalized.isEmpty()) return false
    var isNowCompleted = false
    appContext.masteryProgressDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_LESSON_IDS].orEmpty().toMutableSet()
      isNowCompleted = if (current.add(normalized)) {
        true
      } else {
        current.remove(normalized)
        false
      }
      prefs[Keys.COMPLETED_LESSON_IDS] = current
    }
    return isNowCompleted
  }

  suspend fun recordQuizScore(quizId: String, title: String, scorePercent: Int) {
    val normalizedId = quizId.trim().ifEmpty { return }
    val clamped = scorePercent.coerceIn(0, 100)
    appContext.masteryProgressDataStore.edit { prefs ->
      val currentMap = decodeQuizScores(prefs[Keys.QUIZ_SCORES_JSON]).toMutableMap()
      val existing = currentMap[normalizedId]
      val next = QuizScoreRecord(
        quizId = normalizedId,
        title = title.trim().ifBlank { existing?.title ?: normalizedId },
        bestScorePercent = maxOf(existing?.bestScorePercent ?: 0, clamped),
        latestScorePercent = clamped,
        attemptsCount = (existing?.attemptsCount ?: 0) + 1,
        updatedAtMillis = System.currentTimeMillis()
      )
      currentMap[normalizedId] = next
      prefs[Keys.QUIZ_SCORES_JSON] = encodeQuizScores(currentMap)
    }
  }

  suspend fun saveState(completedLessonIds: Set<String>, quizScores: Map<String, QuizScoreRecord>) {
    appContext.masteryProgressDataStore.edit { prefs ->
      prefs[Keys.COMPLETED_LESSON_IDS] = completedLessonIds
      prefs[Keys.QUIZ_SCORES_JSON] = encodeQuizScores(quizScores)
    }
  }

  suspend fun restoreMergedState(
    incomingLessons: Set<String>,
    incomingQuizScores: List<QuizScoreRecord>
  ): Int {
    var addedCount = 0
    appContext.masteryProgressDataStore.edit { prefs ->
      val currentLessons = prefs[Keys.COMPLETED_LESSON_IDS].orEmpty()
      val mergedLessons = currentLessons + incomingLessons
      addedCount += (mergedLessons.size - currentLessons.size)
      prefs[Keys.COMPLETED_LESSON_IDS] = mergedLessons

      val currentScores = decodeQuizScores(prefs[Keys.QUIZ_SCORES_JSON]).toMutableMap()
      incomingQuizScores.forEach { incoming ->
        val existing = currentScores[incoming.quizId]
        if (existing == null) {
          currentScores[incoming.quizId] = incoming
          addedCount++
        } else {
          currentScores[incoming.quizId] = existing.copy(
            bestScorePercent = maxOf(existing.bestScorePercent, incoming.bestScorePercent),
            attemptsCount = maxOf(existing.attemptsCount, incoming.attemptsCount),
            updatedAtMillis = maxOf(existing.updatedAtMillis, incoming.updatedAtMillis),
            latestScorePercent = if (incoming.updatedAtMillis > existing.updatedAtMillis) {
              incoming.latestScorePercent
            } else {
              existing.latestScorePercent
            }
          )
        }
      }
      prefs[Keys.QUIZ_SCORES_JSON] = encodeQuizScores(currentScores)
    }
    return addedCount
  }

  suspend fun clearAll() {
    appContext.masteryProgressDataStore.edit { prefs ->
      prefs.remove(Keys.COMPLETED_LESSON_IDS)
      prefs.remove(Keys.QUIZ_SCORES_JSON)
    }
  }

  private fun decodeQuizScores(json: String?): Map<String, QuizScoreRecord> {
    if (json.isNullOrBlank()) return emptyMap()
    return runCatching {
      quizListAdapter.fromJson(json).orEmpty().associateBy { it.quizId }
    }.getOrDefault(emptyMap())
  }

  private fun encodeQuizScores(scores: Map<String, QuizScoreRecord>): String {
    return quizListAdapter.toJson(scores.values.sortedByDescending { it.updatedAtMillis })
  }
}

object MasteryProgressTracker {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  @Volatile
  private var attachedStore: MasteryProgressDataStore? = null

  private var storeCollectJob: Job? = null

  private val _masteryFlow = MutableStateFlow(OverallMasterySummary())
  val masteryFlow: StateFlow<OverallMasterySummary> = _masteryFlow.asStateFlow()

  fun bindStore(store: MasteryProgressDataStore) {
    if (attachedStore === store) return
    attachedStore = store
    storeCollectJob?.cancel()
    storeCollectJob = scope.launch {
      val initial = store.readSnapshot()
      val mergedInMemory = mergeWithCurrent(_masteryFlow.value, initial)
      _masteryFlow.value = mergedInMemory
      if (mergedInMemory != initial) {
        store.saveState(mergedInMemory.completedLessonIds, mergedInMemory.quizScores)
      }
      store.masteryFlow.collect { snapshot ->
        _masteryFlow.value = snapshot
      }
    }
  }

  suspend fun reloadFromStore() {
    attachedStore?.let { store ->
      _masteryFlow.value = store.readSnapshot()
    }
  }

  fun setLessonCompleted(lessonId: String, completed: Boolean) {
    val normalized = lessonId.trim()
    if (normalized.isEmpty()) return
    _masteryFlow.updateAndGet { current ->
      val nextLessons = if (completed) {
        current.completedLessonIds + normalized
      } else {
        current.completedLessonIds - normalized
      }
      MasteryProgressCalculator.computeSummary(
        completedLessonIds = nextLessons,
        quizScores = current.quizScores
      )
    }
    attachedStore?.let { store ->
      scope.launch { store.setLessonCompleted(normalized, completed) }
    }
  }

  fun toggleLessonCompleted(lessonId: String): Boolean {
    val normalized = lessonId.trim()
    if (normalized.isEmpty()) return false
    var isNowCompleted = false
    _masteryFlow.updateAndGet { current ->
      val nextLessons = if (current.completedLessonIds.contains(normalized)) {
        isNowCompleted = false
        current.completedLessonIds - normalized
      } else {
        isNowCompleted = true
        current.completedLessonIds + normalized
      }
      MasteryProgressCalculator.computeSummary(
        completedLessonIds = nextLessons,
        quizScores = current.quizScores
      )
    }
    attachedStore?.let { store ->
      scope.launch { store.setLessonCompleted(normalized, isNowCompleted) }
    }
    return isNowCompleted
  }

  fun recordQuizScore(quizId: String, title: String, scorePercent: Int) {
    val normalizedId = quizId.trim()
    if (normalizedId.isEmpty()) return
    val clamped = scorePercent.coerceIn(0, 100)
    _masteryFlow.updateAndGet { current ->
      val existing = current.quizScores[normalizedId]
      val nextRecord = QuizScoreRecord(
        quizId = normalizedId,
        title = title.trim().ifBlank { existing?.title ?: normalizedId },
        bestScorePercent = maxOf(existing?.bestScorePercent ?: 0, clamped),
        latestScorePercent = clamped,
        attemptsCount = (existing?.attemptsCount ?: 0) + 1,
        updatedAtMillis = System.currentTimeMillis()
      )
      val nextScores = current.quizScores + (normalizedId to nextRecord)
      MasteryProgressCalculator.computeSummary(
        completedLessonIds = current.completedLessonIds,
        quizScores = nextScores
      )
    }
    attachedStore?.let { store ->
      scope.launch { store.recordQuizScore(normalizedId, title, clamped) }
    }
  }

  fun resetAll() {
    _masteryFlow.value = OverallMasterySummary()
    attachedStore?.let { store ->
      scope.launch { store.clearAll() }
    }
  }

  fun resetInMemoryForTest() {
    storeCollectJob?.cancel()
    storeCollectJob = null
    attachedStore = null
    _masteryFlow.value = OverallMasterySummary()
  }

  private fun mergeWithCurrent(
    inMemory: OverallMasterySummary,
    persisted: OverallMasterySummary
  ): OverallMasterySummary {
    if (inMemory.completedLessonIds.isEmpty() && inMemory.quizScores.isEmpty()) {
      return persisted
    }
    val mergedLessons = persisted.completedLessonIds + inMemory.completedLessonIds
    val mergedScores = persisted.quizScores.toMutableMap()
    inMemory.quizScores.forEach { (id, record) ->
      val existing = mergedScores[id]
      mergedScores[id] = if (existing == null) {
        record
      } else {
        record.copy(
          bestScorePercent = maxOf(existing.bestScorePercent, record.bestScorePercent),
          attemptsCount = maxOf(existing.attemptsCount, record.attemptsCount),
          updatedAtMillis = maxOf(existing.updatedAtMillis, record.updatedAtMillis)
        )
      }
    }
    return MasteryProgressCalculator.computeSummary(
      completedLessonIds = mergedLessons,
      quizScores = mergedScores
    )
  }
}
