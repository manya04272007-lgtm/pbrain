package com.example.data.cyber

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CyberSecurityProgress
import com.example.model.CyberStudyNote
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.UUID
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.cyberSecurityDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "pbrain_cyber_security_progress"
)

class CyberSecurityProgressDataStore(context: Context) {

  private val appContext = context.applicationContext

  private object Keys {
    val COMPLETED_CONCEPTS = stringSetPreferencesKey("cs_completed_concepts")
    val COMPLETED_TOOLS = stringSetPreferencesKey("cs_completed_tools")
    val COMPLETED_LINUX = stringSetPreferencesKey("cs_completed_linux")
    val COMPLETED_NETWORK = stringSetPreferencesKey("cs_completed_network")
    val COMPLETED_CRYPTO = stringSetPreferencesKey("cs_completed_crypto")
    val COMPLETED_PYTHON_LABS = stringSetPreferencesKey("cs_completed_python_labs")
    val SOLVED_PRACTICE = stringSetPreferencesKey("cs_solved_practice")
    val QUIZ_SELECTIONS_JSON = stringPreferencesKey("cs_quiz_selections_json")
    val QUIZ_SUBMITTED_IDS = stringSetPreferencesKey("cs_quiz_submitted_ids")
    val BEST_QUIZ_PERCENT = intPreferencesKey("cs_best_quiz_percent")
    val REVIEWED_VIVA = stringSetPreferencesKey("cs_reviewed_viva")
    val REVIEWED_INTERVIEW = stringSetPreferencesKey("cs_reviewed_interview")
    val BOOKMARKS = stringSetPreferencesKey("cs_bookmarks")
    val NOTES_JSON = stringPreferencesKey("cs_notes_json")
  }

  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val notesListType = Types.newParameterizedType(List::class.java, CyberStudyNote::class.java)
  private val notesAdapter = moshi.adapter<List<CyberStudyNote>>(notesListType)

  private val selectionMapType = Types.newParameterizedType(
    Map::class.java,
    String::class.java,
    Integer::class.java
  )
  private val selectionAdapter = moshi.adapter<Map<String, Int>>(selectionMapType)

  val progressFlow: Flow<CyberSecurityProgress> = appContext.cyberSecurityDataStore.data.map { prefs ->
    CyberSecurityProgress(
      completedConceptIds = prefs[Keys.COMPLETED_CONCEPTS].orEmpty(),
      completedToolIds = prefs[Keys.COMPLETED_TOOLS].orEmpty(),
      completedLinuxIds = prefs[Keys.COMPLETED_LINUX].orEmpty(),
      completedNetworkIds = prefs[Keys.COMPLETED_NETWORK].orEmpty(),
      completedCryptoIds = prefs[Keys.COMPLETED_CRYPTO].orEmpty(),
      completedPythonLabIds = prefs[Keys.COMPLETED_PYTHON_LABS].orEmpty(),
      solvedPracticeIds = prefs[Keys.SOLVED_PRACTICE].orEmpty(),
      quizSelections = decodeSelections(prefs[Keys.QUIZ_SELECTIONS_JSON]),
      quizSubmittedIds = prefs[Keys.QUIZ_SUBMITTED_IDS].orEmpty(),
      bestQuizPercent = prefs[Keys.BEST_QUIZ_PERCENT] ?: 0,
      reviewedVivaIds = prefs[Keys.REVIEWED_VIVA].orEmpty(),
      reviewedInterviewIds = prefs[Keys.REVIEWED_INTERVIEW].orEmpty(),
      notes = decodeNotes(prefs[Keys.NOTES_JSON]),
      bookmarkedIds = prefs[Keys.BOOKMARKS].orEmpty()
    )
  }

  suspend fun toggleConceptCompleted(id: String) = toggleInSet(Keys.COMPLETED_CONCEPTS, id)
  suspend fun toggleToolCompleted(id: String) = toggleInSet(Keys.COMPLETED_TOOLS, id)
  suspend fun toggleLinuxCompleted(id: String) = toggleInSet(Keys.COMPLETED_LINUX, id)
  suspend fun toggleNetworkCompleted(id: String) = toggleInSet(Keys.COMPLETED_NETWORK, id)
  suspend fun toggleCryptoCompleted(id: String) = toggleInSet(Keys.COMPLETED_CRYPTO, id)
  suspend fun markPythonLabCompleted(id: String) = addToSet(Keys.COMPLETED_PYTHON_LABS, id)
  suspend fun togglePythonLabCompleted(id: String) = toggleInSet(Keys.COMPLETED_PYTHON_LABS, id)
  suspend fun markPracticeSolved(id: String) = addToSet(Keys.SOLVED_PRACTICE, id)
  suspend fun toggleVivaReviewed(id: String) = toggleInSet(Keys.REVIEWED_VIVA, id)
  suspend fun toggleInterviewReviewed(id: String) = toggleInSet(Keys.REVIEWED_INTERVIEW, id)
  suspend fun toggleBookmark(id: String) = toggleInSet(Keys.BOOKMARKS, id)

  suspend fun recordQuizAnswer(questionId: String, selectedOption: Int, bestPercent: Int) {
    appContext.cyberSecurityDataStore.edit { prefs ->
      val currentSelections = decodeSelections(prefs[Keys.QUIZ_SELECTIONS_JSON]).toMutableMap()
      currentSelections[questionId] = selectedOption
      prefs[Keys.QUIZ_SELECTIONS_JSON] = encodeSelections(currentSelections)

      val submitted = prefs[Keys.QUIZ_SUBMITTED_IDS].orEmpty().toMutableSet()
      submitted.add(questionId)
      prefs[Keys.QUIZ_SUBMITTED_IDS] = submitted

      val existingBest = prefs[Keys.BEST_QUIZ_PERCENT] ?: 0
      if (bestPercent > existingBest) {
        prefs[Keys.BEST_QUIZ_PERCENT] = bestPercent
      }
    }
  }

  suspend fun clearCurrentQuizAnswersKeepBest() {
    appContext.cyberSecurityDataStore.edit { prefs ->
      prefs.remove(Keys.QUIZ_SELECTIONS_JSON)
      prefs.remove(Keys.QUIZ_SUBMITTED_IDS)
    }
  }

  suspend fun upsertNote(existingId: String?, title: String, tag: String, content: String) {
    val cleanTitle = title.trim()
    val cleanContent = content.trim()
    val cleanTag = tag.trim().ifEmpty { "General" }
    if (cleanTitle.isEmpty() && cleanContent.isEmpty()) return

    appContext.cyberSecurityDataStore.edit { prefs ->
      val current = decodeNotes(prefs[Keys.NOTES_JSON]).toMutableList()
      val existingIndex = existingId?.let { id -> current.indexOfFirst { it.id == id } } ?: -1
      val now = System.currentTimeMillis()
      if (existingIndex >= 0) {
        val prev = current[existingIndex]
        current[existingIndex] = prev.copy(
          title = cleanTitle.ifEmpty { prev.title },
          tag = cleanTag,
          content = cleanContent,
          updatedAtMillis = now
        )
      } else {
        current.add(
          0,
          CyberStudyNote(
            id = "cs_note_${UUID.randomUUID().toString().take(8)}",
            title = cleanTitle.ifEmpty { "Security Note" },
            tag = cleanTag,
            content = cleanContent,
            isPinned = false,
            updatedAtMillis = now
          )
        )
      }
      prefs[Keys.NOTES_JSON] = encodeNotes(sortNotes(current))
    }
  }

  suspend fun togglePinNote(noteId: String) {
    appContext.cyberSecurityDataStore.edit { prefs ->
      val current = decodeNotes(prefs[Keys.NOTES_JSON]).map { note ->
        if (note.id == noteId) note.copy(isPinned = !note.isPinned) else note
      }
      prefs[Keys.NOTES_JSON] = encodeNotes(sortNotes(current))
    }
  }

  suspend fun deleteNote(noteId: String) {
    appContext.cyberSecurityDataStore.edit { prefs ->
      val current = decodeNotes(prefs[Keys.NOTES_JSON]).filterNot { it.id == noteId }
      prefs[Keys.NOTES_JSON] = encodeNotes(current)
    }
  }

  suspend fun readSnapshot(): CyberSecurityProgress = progressFlow.first()

  suspend fun restoreMergedProgress(incoming: CyberSecurityProgress): Pair<Int, Int> {
    var addedNotes = 0
    var skippedDuplicateNotes = 0
    appContext.cyberSecurityDataStore.edit { prefs ->
      fun mergeSet(key: Preferences.Key<Set<String>>, extra: Set<String>) {
        prefs[key] = prefs[key].orEmpty() + extra
      }
      mergeSet(Keys.COMPLETED_CONCEPTS, incoming.completedConceptIds)
      mergeSet(Keys.COMPLETED_TOOLS, incoming.completedToolIds)
      mergeSet(Keys.COMPLETED_LINUX, incoming.completedLinuxIds)
      mergeSet(Keys.COMPLETED_NETWORK, incoming.completedNetworkIds)
      mergeSet(Keys.COMPLETED_CRYPTO, incoming.completedCryptoIds)
      mergeSet(Keys.COMPLETED_PYTHON_LABS, incoming.completedPythonLabIds)
      mergeSet(Keys.SOLVED_PRACTICE, incoming.solvedPracticeIds)
      mergeSet(Keys.QUIZ_SUBMITTED_IDS, incoming.quizSubmittedIds)
      mergeSet(Keys.REVIEWED_VIVA, incoming.reviewedVivaIds)
      mergeSet(Keys.REVIEWED_INTERVIEW, incoming.reviewedInterviewIds)
      mergeSet(Keys.BOOKMARKS, incoming.bookmarkedIds)

      val mergedSelections = decodeSelections(prefs[Keys.QUIZ_SELECTIONS_JSON]).toMutableMap()
      incoming.quizSelections.forEach { (qId, choice) ->
        mergedSelections.putIfAbsent(qId, choice)
      }
      prefs[Keys.QUIZ_SELECTIONS_JSON] = encodeSelections(mergedSelections)

      val existingBest = prefs[Keys.BEST_QUIZ_PERCENT] ?: 0
      if (incoming.bestQuizPercent > existingBest) {
        prefs[Keys.BEST_QUIZ_PERCENT] = incoming.bestQuizPercent
      }

      val currentNotes = decodeNotes(prefs[Keys.NOTES_JSON]).toMutableList()
      val seenNoteIds = currentNotes.map { it.id }.toMutableSet()
      val seenContentKeys = currentNotes.map { noteContentKey(it) }.toMutableSet()

      incoming.notes.forEach { incomingNote ->
        val contentKey = noteContentKey(incomingNote)
        if (seenNoteIds.contains(incomingNote.id) || seenContentKeys.contains(contentKey)) {
          val idx = currentNotes.indexOfFirst {
            it.id == incomingNote.id || noteContentKey(it) == contentKey
          }
          if (idx >= 0 && incomingNote.updatedAtMillis > currentNotes[idx].updatedAtMillis) {
            currentNotes[idx] = incomingNote.copy(id = currentNotes[idx].id)
          }
          skippedDuplicateNotes++
        } else {
          currentNotes.add(incomingNote)
          seenNoteIds.add(incomingNote.id)
          seenContentKeys.add(contentKey)
          addedNotes++
        }
      }
      prefs[Keys.NOTES_JSON] = encodeNotes(sortNotes(currentNotes))
    }
    return addedNotes to skippedDuplicateNotes
  }

  private fun noteContentKey(note: CyberStudyNote): String {
    return "${note.title.trim().lowercase()}|${note.tag.trim().lowercase()}|${note.content.trim()}"
  }

  suspend fun resetAllProgress() {
    appContext.cyberSecurityDataStore.edit { prefs ->
      prefs.clear()
    }
  }

  private suspend fun toggleInSet(key: Preferences.Key<Set<String>>, itemId: String) {
    appContext.cyberSecurityDataStore.edit { prefs ->
      val next = prefs[key].orEmpty().toMutableSet()
      if (!next.add(itemId)) {
        next.remove(itemId)
      }
      prefs[key] = next
    }
  }

  private suspend fun addToSet(key: Preferences.Key<Set<String>>, itemId: String) {
    appContext.cyberSecurityDataStore.edit { prefs ->
      val next = prefs[key].orEmpty().toMutableSet()
      next.add(itemId)
      prefs[key] = next
    }
  }

  private fun sortNotes(notes: List<CyberStudyNote>): List<CyberStudyNote> {
    return notes.sortedWith(
      compareByDescending<CyberStudyNote> { it.isPinned }
        .thenByDescending { it.updatedAtMillis }
    )
  }

  private fun decodeNotes(json: String?): List<CyberStudyNote> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
      notesAdapter.fromJson(json).orEmpty()
    }.getOrDefault(emptyList())
  }

  private fun encodeNotes(notes: List<CyberStudyNote>): String = notesAdapter.toJson(notes)

  private fun decodeSelections(json: String?): Map<String, Int> {
    if (json.isNullOrBlank()) return emptyMap()
    return runCatching {
      selectionAdapter.fromJson(json).orEmpty()
    }.getOrDefault(emptyMap())
  }

  private fun encodeSelections(map: Map<String, Int>): String = selectionAdapter.toJson(map)
}
