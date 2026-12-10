package com.example.ai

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

internal val Context.aiChatHistoryDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "pbrain_ai_chat_history"
)

class AiChatHistoryStore(context: Context) {

  private val appContext = context.applicationContext

  private object Keys {
    val CHAT_SESSIONS_JSON = stringPreferencesKey("ai_chat_sessions_json")
  }

  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val sessionListType = Types.newParameterizedType(List::class.java, AiChatSession::class.java)
  private val sessionListAdapter = moshi.adapter<List<AiChatSession>>(sessionListType)

  val sessionsFlow: Flow<List<AiChatSession>> = appContext.aiChatHistoryDataStore.data.map { prefs ->
    decodeSessions(prefs[Keys.CHAT_SESSIONS_JSON])
  }

  suspend fun readSessions(): List<AiChatSession> = sessionsFlow.first()

  suspend fun saveAllSessions(sessions: List<AiChatSession>) {
    val sanitized = sessions
      .sortedByDescending { it.updatedAtMillis }
      .take(MAX_STORED_SESSIONS)
      .map { session ->
        session.copy(
          messages = session.messages.map { msg ->
            if (msg.isStreaming) msg.copy(isStreaming = false) else msg
          }
        )
      }
    appContext.aiChatHistoryDataStore.edit { prefs ->
      prefs[Keys.CHAT_SESSIONS_JSON] = encodeSessions(sanitized)
    }
  }

  suspend fun clearAllSessions() {
    appContext.aiChatHistoryDataStore.edit { prefs ->
      prefs.remove(Keys.CHAT_SESSIONS_JSON)
    }
  }

  /**
   * Merges incoming sessions without duplicating existing conversations.
   * Deduplicates by session id and normalized (title + first message + message count + message text signature).
   * Returns Pair(addedSessionsCount, skippedDuplicatesCount).
   */
  suspend fun restoreMergedSessions(incoming: List<AiChatSession>): Pair<Int, Int> {
    if (incoming.isEmpty()) return 0 to 0
    var addedCount = 0
    var skippedDuplicates = 0
    appContext.aiChatHistoryDataStore.edit { prefs ->
      val current = decodeSessions(prefs[Keys.CHAT_SESSIONS_JSON]).toMutableList()
      val seenIds = current.map { it.id }.toMutableSet()
      val seenSignatures = current.map { sessionSignature(it) }.toMutableSet()

      incoming.forEach { rawSession ->
        val cleanSession = rawSession.copy(
          messages = rawSession.messages.map { msg ->
            if (msg.isStreaming) msg.copy(isStreaming = false) else msg
          }
        )
        val sig = sessionSignature(cleanSession)
        if (seenIds.contains(cleanSession.id) || seenSignatures.contains(sig)) {
          val existingIdx = current.indexOfFirst {
            it.id == cleanSession.id || sessionSignature(it) == sig
          }
          if (existingIdx >= 0 && cleanSession.messages.size > current[existingIdx].messages.size) {
            current[existingIdx] = cleanSession
          }
          skippedDuplicates++
        } else {
          current.add(cleanSession)
          seenIds.add(cleanSession.id)
          seenSignatures.add(sig)
          addedCount++
        }
      }

      val mergedSorted = current
        .sortedByDescending { it.updatedAtMillis }
        .take(MAX_STORED_SESSIONS)
      prefs[Keys.CHAT_SESSIONS_JSON] = encodeSessions(mergedSorted)
    }
    return addedCount to skippedDuplicates
  }

  private fun sessionSignature(session: AiChatSession): String {
    val firstPrompt = session.messages.firstOrNull()?.text?.trim()?.lowercase().orEmpty()
    val lastText = session.messages.lastOrNull()?.text?.trim()?.lowercase().orEmpty()
    return "${session.title.trim().lowercase()}|$firstPrompt|$lastText|${session.messages.size}"
  }

  private fun decodeSessions(json: String?): List<AiChatSession> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
      sessionListAdapter.fromJson(json).orEmpty().sortedByDescending { it.updatedAtMillis }
    }.getOrDefault(emptyList())
  }

  private fun encodeSessions(sessions: List<AiChatSession>): String {
    return runCatching {
      sessionListAdapter.toJson(sessions)
    }.getOrDefault("[]")
  }

  companion object {
    private const val MAX_STORED_SESSIONS = 30
  }
}
