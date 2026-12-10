package com.example.data.mindfresh

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.MindFreshProgressData
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.mindFreshDataStore by preferencesDataStore(name = "pbrain_mind_fresh_progress_store")

class MindFreshDataStore(context: Context) {

  private val appContext: Context = context.applicationContext

  private val moshi: Moshi by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
    Moshi.Builder()
      .add(KotlinJsonAdapterFactory())
      .build()
  }

  private val progressAdapter by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
    moshi.adapter(MindFreshProgressData::class.java)
  }

  private companion object {
    val KEY_MIND_FRESH_JSON = stringPreferencesKey("mind_fresh_progress_json")
  }

  val progressFlow: Flow<MindFreshProgressData> =
    appContext.mindFreshDataStore.data
      .map { prefs ->
        val json = prefs[KEY_MIND_FRESH_JSON]
        if (json.isNullOrBlank()) {
          MindFreshProgressData()
        } else {
          try {
            progressAdapter.fromJson(json) ?: MindFreshProgressData()
          } catch (_: Exception) {
            MindFreshProgressData()
          }
        }
      }
      .catch { emit(MindFreshProgressData()) }
      .flowOn(Dispatchers.IO)

  suspend fun readSnapshot(): MindFreshProgressData = progressFlow.first()

  suspend fun saveProgress(data: MindFreshProgressData) {
    withContext(Dispatchers.IO) {
      appContext.mindFreshDataStore.edit { prefs ->
        prefs[KEY_MIND_FRESH_JSON] = progressAdapter.toJson(data)
      }
    }
  }

  suspend fun restoreMergedProgress(incoming: MindFreshProgressData): Int {
    var added = 0
    withContext(Dispatchers.IO) {
      appContext.mindFreshDataStore.edit { prefs ->
        val current = prefs[KEY_MIND_FRESH_JSON]?.let { json ->
          runCatching { progressAdapter.fromJson(json) }.getOrNull()
        } ?: MindFreshProgressData()

        val seenIds = current.history.map { it.id }.toMutableSet()
        val mergedHistory = current.history.toMutableList()
        incoming.history.forEach { item ->
          if (seenIds.add(item.id)) {
            mergedHistory.add(item)
            added++
          }
        }

        val mergedStats = current.categoryStats.toMutableMap()
        incoming.categoryStats.forEach { (catKey, stat) ->
          val prev = mergedStats[catKey]
          mergedStats[catKey] = if (prev == null) {
            stat
          } else {
            prev.copy(
              attemptedCount = maxOf(prev.attemptedCount, stat.attemptedCount),
              correctCount = maxOf(prev.correctCount, stat.correctCount),
              challengesCompleted = maxOf(prev.challengesCompleted, stat.challengesCompleted),
              bestScorePercent = maxOf(prev.bestScorePercent, stat.bestScorePercent),
              pointsEarned = maxOf(prev.pointsEarned, stat.pointsEarned)
            )
          }
        }

        val merged = MindFreshProgressData(
          totalPoints = maxOf(current.totalPoints, incoming.totalPoints),
          completedChallenges = maxOf(current.completedChallenges, incoming.completedChallenges),
          overallBestScorePercent = maxOf(current.overallBestScorePercent, incoming.overallBestScorePercent),
          dailyStreak = maxOf(current.dailyStreak, incoming.dailyStreak),
          completedDailyDates = current.completedDailyDates + incoming.completedDailyDates,
          seenQuestionIds = current.seenQuestionIds + incoming.seenQuestionIds,
          categoryStats = mergedStats,
          history = mergedHistory.sortedByDescending { it.timestampMillis }.take(60)
        )
        prefs[KEY_MIND_FRESH_JSON] = progressAdapter.toJson(merged)
      }
    }
    return added
  }
}
