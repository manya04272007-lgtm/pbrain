package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.InterviewPrepProgressData
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

private val Context.interviewPrepDataStore by preferencesDataStore(name = "pbrain_interview_prep_store")

class InterviewPrepDataStore(context: Context) {

  private val appContext: Context = context.applicationContext

  private val moshi: Moshi by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
    Moshi.Builder()
      .add(KotlinJsonAdapterFactory())
      .build()
  }

  private val progressAdapter by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
    moshi.adapter(InterviewPrepProgressData::class.java)
  }

  private companion object {
    val KEY_PROGRESS_JSON = stringPreferencesKey("interview_prep_progress_json")
  }

  val progressFlow: Flow<InterviewPrepProgressData> =
    appContext.interviewPrepDataStore.data
      .map { prefs ->
        val json = prefs[KEY_PROGRESS_JSON]
        if (json.isNullOrBlank()) {
          InterviewPrepProgressData()
        } else {
          try {
            progressAdapter.fromJson(json) ?: InterviewPrepProgressData()
          } catch (_: Exception) {
            InterviewPrepProgressData()
          }
        }
      }
      .catch { emit(InterviewPrepProgressData()) }
      .flowOn(Dispatchers.IO)

  suspend fun readSnapshot(): InterviewPrepProgressData = progressFlow.first()

  suspend fun saveProgress(data: InterviewPrepProgressData) {
    withContext(Dispatchers.IO) {
      appContext.interviewPrepDataStore.edit { prefs ->
        prefs[KEY_PROGRESS_JSON] = progressAdapter.toJson(data)
      }
    }
  }

  suspend fun restoreMergedProgress(incoming: InterviewPrepProgressData): Int {
    var added = 0
    withContext(Dispatchers.IO) {
      appContext.interviewPrepDataStore.edit { prefs ->
        val current = prefs[KEY_PROGRESS_JSON]?.let { json ->
          runCatching { progressAdapter.fromJson(json) }.getOrNull()
        } ?: InterviewPrepProgressData()

        val seenHistory = current.history.map { it.id }.toMutableSet()
        val mergedHistory = current.history.toMutableList()
        incoming.history.forEach { entry ->
          if (seenHistory.add(entry.id)) {
            mergedHistory.add(entry)
            added++
          }
        }

        val mergedCompleted = current.completedQuestionIds + incoming.completedQuestionIds
        val mergedAptAttempted = current.aptitudeAttemptedIds + incoming.aptitudeAttemptedIds
        val mergedAptCorrect = current.aptitudeCorrectIds + incoming.aptitudeCorrectIds
        val mergedCodingSolved = current.codingSolvedIds + incoming.codingSolvedIds
        added += (mergedCompleted.size - current.completedQuestionIds.size) +
          (mergedCodingSolved.size - current.codingSolvedIds.size)

        val merged = InterviewPrepProgressData(
          completedQuestionIds = mergedCompleted,
          aptitudeAttemptedIds = mergedAptAttempted,
          aptitudeCorrectIds = mergedAptCorrect,
          codingSolvedIds = mergedCodingSolved,
          mockSessionsCompleted = maxOf(current.mockSessionsCompleted, incoming.mockSessionsCompleted),
          mockScoreSum = maxOf(current.mockScoreSum, incoming.mockScoreSum),
          practiceScoreSum = maxOf(current.practiceScoreSum, incoming.practiceScoreSum),
          practiceEvaluationsCount = maxOf(current.practiceEvaluationsCount, incoming.practiceEvaluationsCount),
          history = mergedHistory.sortedByDescending { it.timestampMillis }.take(60)
        )
        prefs[KEY_PROGRESS_JSON] = progressAdapter.toJson(merged)
      }
    }
    return added
  }
}
