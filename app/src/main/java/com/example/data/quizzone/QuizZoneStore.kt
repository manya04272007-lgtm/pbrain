package com.example.data.quizzone

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

internal val Context.quizZoneDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "pbrain_quiz_zone_store"
)

data class QuizZonePersistedState(
  val history: List<QuizZoneResultRecord> = emptyList(),
  val inProgressSession: InProgressQuizSession? = null
)

class QuizZoneStore(context: Context) {

  private val appContext = context.applicationContext

  private object Keys {
    val HISTORY_JSON = stringPreferencesKey("quiz_zone_history_json")
    val IN_PROGRESS_JSON = stringPreferencesKey("quiz_zone_in_progress_json")
  }

  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val historyListType = Types.newParameterizedType(List::class.java, QuizZoneResultRecord::class.java)
  private val historyAdapter = moshi.adapter<List<QuizZoneResultRecord>>(historyListType)
  private val sessionAdapter = moshi.adapter(InProgressQuizSession::class.java)

  val stateFlow: Flow<QuizZonePersistedState> = appContext.quizZoneDataStore.data.map { prefs ->
    QuizZonePersistedState(
      history = decodeHistory(prefs[Keys.HISTORY_JSON]),
      inProgressSession = decodeSession(prefs[Keys.IN_PROGRESS_JSON])
    )
  }

  suspend fun readSnapshot(): QuizZonePersistedState = stateFlow.first()

  suspend fun saveInProgressSession(session: InProgressQuizSession?) {
    appContext.quizZoneDataStore.edit { prefs ->
      if (session == null) {
        prefs.remove(Keys.IN_PROGRESS_JSON)
      } else {
        prefs[Keys.IN_PROGRESS_JSON] = sessionAdapter.toJson(session)
      }
    }
  }

  suspend fun appendResultAndClearSession(result: QuizZoneResultRecord) {
    appContext.quizZoneDataStore.edit { prefs ->
      val current = decodeHistory(prefs[Keys.HISTORY_JSON]).toMutableList()
      if (current.none { it.sessionId == result.sessionId }) {
        current.add(0, result)
        val trimmed = current.take(100)
        prefs[Keys.HISTORY_JSON] = historyAdapter.toJson(trimmed)
      }
      prefs.remove(Keys.IN_PROGRESS_JSON)
    }
  }

  suspend fun clearHistory() {
    appContext.quizZoneDataStore.edit { prefs ->
      prefs.remove(Keys.HISTORY_JSON)
    }
  }

  suspend fun clearAll() {
    appContext.quizZoneDataStore.edit { prefs ->
      prefs.remove(Keys.HISTORY_JSON)
      prefs.remove(Keys.IN_PROGRESS_JSON)
    }
  }

  suspend fun restoreMergedState(
    incomingHistory: List<QuizZoneResultRecord>,
    incomingInProgress: InProgressQuizSession?
  ): Pair<Int, Int> {
    var added = 0
    var skipped = 0
    appContext.quizZoneDataStore.edit { prefs ->
      val current = decodeHistory(prefs[Keys.HISTORY_JSON]).toMutableList()
      val seenIds = current.map { it.sessionId }.toMutableSet()
      incomingHistory.forEach { rec ->
        if (seenIds.add(rec.sessionId)) {
          current.add(rec)
          added++
        } else {
          skipped++
        }
      }
      prefs[Keys.HISTORY_JSON] = historyAdapter.toJson(
        current.sortedByDescending { it.completedAtMillis }.take(100)
      )
      if (prefs[Keys.IN_PROGRESS_JSON].isNullOrBlank() && incomingInProgress != null) {
        prefs[Keys.IN_PROGRESS_JSON] = sessionAdapter.toJson(incomingInProgress)
      }
    }
    return added to skipped
  }

  private fun decodeHistory(json: String?): List<QuizZoneResultRecord> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
      historyAdapter.fromJson(json).orEmpty()
    }.getOrDefault(emptyList())
  }

  private fun decodeSession(json: String?): InProgressQuizSession? {
    if (json.isNullOrBlank()) return null
    return runCatching {
      sessionAdapter.fromJson(json)
    }.getOrNull()
  }
}
