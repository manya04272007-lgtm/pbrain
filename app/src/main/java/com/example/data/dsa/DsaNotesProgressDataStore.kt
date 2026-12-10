package com.example.data.dsa

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.DsaNotesProgress
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dsaNotesDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "pbrain_dsa_notes_progress"
)

class DsaNotesProgressDataStore(private val context: Context) {

  private object Keys {
    val COMPLETED_QUESTIONS = stringSetPreferencesKey("dsa_notes_completed_questions")
    val BOOKMARKED_QUESTIONS = stringSetPreferencesKey("dsa_notes_bookmarked_questions")
    val COMPLETED_TOPICS = stringSetPreferencesKey("dsa_notes_completed_topics")
  }

  val progressFlow: Flow<DsaNotesProgress> = context.dsaNotesDataStore.data.map { prefs ->
    DsaNotesProgress(
      completedQuestionIds = prefs[Keys.COMPLETED_QUESTIONS].orEmpty(),
      bookmarkedQuestionIds = prefs[Keys.BOOKMARKED_QUESTIONS].orEmpty(),
      completedTopicIds = prefs[Keys.COMPLETED_TOPICS].orEmpty()
    )
  }

  suspend fun readSnapshot(): DsaNotesProgress = progressFlow.first()

  suspend fun restoreMergedProgress(incoming: DsaNotesProgress): Int {
    var addedCount = 0
    context.dsaNotesDataStore.edit { prefs ->
      val currentQuestions = prefs[Keys.COMPLETED_QUESTIONS].orEmpty()
      val mergedQuestions = currentQuestions + incoming.completedQuestionIds
      addedCount += (mergedQuestions.size - currentQuestions.size)
      prefs[Keys.COMPLETED_QUESTIONS] = mergedQuestions

      val currentBookmarks = prefs[Keys.BOOKMARKED_QUESTIONS].orEmpty()
      val mergedBookmarks = currentBookmarks + incoming.bookmarkedQuestionIds
      addedCount += (mergedBookmarks.size - currentBookmarks.size)
      prefs[Keys.BOOKMARKED_QUESTIONS] = mergedBookmarks

      val currentTopics = prefs[Keys.COMPLETED_TOPICS].orEmpty()
      val mergedTopics = currentTopics + incoming.completedTopicIds
      addedCount += (mergedTopics.size - currentTopics.size)
      prefs[Keys.COMPLETED_TOPICS] = mergedTopics
    }
    return addedCount
  }

  suspend fun toggleQuestionCompleted(questionId: String) {
    context.dsaNotesDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_QUESTIONS].orEmpty().toMutableSet()
      if (!current.add(questionId)) {
        current.remove(questionId)
      }
      prefs[Keys.COMPLETED_QUESTIONS] = current
    }
  }

  suspend fun toggleQuestionBookmarked(questionId: String) {
    context.dsaNotesDataStore.edit { prefs ->
      val current = prefs[Keys.BOOKMARKED_QUESTIONS].orEmpty().toMutableSet()
      if (!current.add(questionId)) {
        current.remove(questionId)
      }
      prefs[Keys.BOOKMARKED_QUESTIONS] = current
    }
  }

  suspend fun toggleTopicCompleted(topicId: String) {
    context.dsaNotesDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_TOPICS].orEmpty().toMutableSet()
      if (!current.add(topicId)) {
        current.remove(topicId)
      }
      prefs[Keys.COMPLETED_TOPICS] = current
    }
  }
}
