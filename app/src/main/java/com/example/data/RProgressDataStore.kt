package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.example.model.CSavedProgram
import com.example.model.RCourseProgress
import com.example.model.RLevel
import com.example.model.RPracticeHistoryEntry
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RProgressDataStore(private val context: Context) {

  private object Keys {
    val COMPLETED_LESSONS = stringSetPreferencesKey("r_completed_lessons")
    val BOOKMARKED_LESSONS = stringSetPreferencesKey("r_bookmarked_lessons")
    val COMPLETED_PROGRAMS = stringSetPreferencesKey("r_completed_programs")
    val SOLVED_PRACTICE = stringSetPreferencesKey("r_solved_practice")
    val ANSWERED_QUIZZES = stringSetPreferencesKey("r_answered_quizzes")
    val CORRECT_QUIZZES = stringSetPreferencesKey("r_correct_quizzes")
    val WRONG_QUIZZES = stringSetPreferencesKey("r_wrong_quizzes")
    val QUIZ_BEST_BEGINNER = intPreferencesKey("r_quiz_best_beginner")
    val QUIZ_BEST_INTERMEDIATE = intPreferencesKey("r_quiz_best_intermediate")
    val QUIZ_BEST_ADVANCED = intPreferencesKey("r_quiz_best_advanced")
    val LAST_OPENED_LESSON = stringPreferencesKey("r_last_opened_lesson")
    val SAVED_PROGRAMS_JSON = stringPreferencesKey("r_saved_programs_json")
    val PRACTICE_HISTORY_JSON = stringPreferencesKey("r_practice_history_json")
  }

  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val savedListType = Types.newParameterizedType(List::class.java, SavedProgramDto::class.java)
  private val savedProgramsAdapter = moshi.adapter<List<SavedProgramDto>>(savedListType)

  private val historyListType = Types.newParameterizedType(List::class.java, CppPracticeHistoryDto::class.java)
  private val practiceHistoryAdapter = moshi.adapter<List<CppPracticeHistoryDto>>(historyListType)

  val progressFlow: Flow<RCourseProgress> = context.cCourseDataStore.data.map { prefs ->
    val savedPrograms = decodePrograms(prefs[Keys.SAVED_PROGRAMS_JSON]).map { dto ->
      CSavedProgram(
        id = dto.id,
        title = dto.title,
        code = dto.code,
        stdin = dto.stdin,
        savedAtMillis = dto.savedAtMillis,
        languageId = dto.languageId
      )
    }
    val practiceHistory = decodePracticeHistory(prefs[Keys.PRACTICE_HISTORY_JSON]).map { dto ->
      RPracticeHistoryEntry(
        problemId = dto.problemId,
        problemTitle = dto.problemTitle,
        passedCount = dto.passedCount,
        totalCount = dto.totalCount,
        timestampMillis = dto.timestampMillis
      )
    }

    RCourseProgress(
      completedLessonIds = prefs[Keys.COMPLETED_LESSONS].orEmpty(),
      bookmarkedLessonIds = prefs[Keys.BOOKMARKED_LESSONS].orEmpty(),
      completedProgramIds = prefs[Keys.COMPLETED_PROGRAMS].orEmpty(),
      solvedPracticeIds = prefs[Keys.SOLVED_PRACTICE].orEmpty(),
      answeredQuizIds = prefs[Keys.ANSWERED_QUIZZES].orEmpty(),
      correctQuizIds = prefs[Keys.CORRECT_QUIZZES].orEmpty(),
      wrongQuizIds = prefs[Keys.WRONG_QUIZZES].orEmpty(),
      beginnerQuizBest = prefs[Keys.QUIZ_BEST_BEGINNER] ?: 0,
      intermediateQuizBest = prefs[Keys.QUIZ_BEST_INTERMEDIATE] ?: 0,
      advancedQuizBest = prefs[Keys.QUIZ_BEST_ADVANCED] ?: 0,
      lastOpenedLessonId = prefs[Keys.LAST_OPENED_LESSON]?.ifBlank { null } ?: "r_l_01",
      savedPrograms = savedPrograms,
      practiceHistory = practiceHistory
    )
  }

  suspend fun toggleLessonCompleted(lessonId: String) {
    var completedNow = false
    context.cCourseDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_LESSONS].orEmpty().toMutableSet()
      completedNow = current.add(lessonId)
      if (!completedNow) current.remove(lessonId)
      prefs[Keys.COMPLETED_LESSONS] = current
    }
    MasteryProgressTracker.setLessonCompleted(lessonId, completedNow)
  }

  suspend fun markLessonCompleted(lessonId: String) {
    context.cCourseDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_LESSONS].orEmpty().toMutableSet()
      current.add(lessonId)
      prefs[Keys.COMPLETED_LESSONS] = current
    }
    MasteryProgressTracker.setLessonCompleted(lessonId, true)
  }

  suspend fun toggleLessonBookmarked(lessonId: String) {
    context.cCourseDataStore.edit { prefs ->
      val current = prefs[Keys.BOOKMARKED_LESSONS].orEmpty().toMutableSet()
      if (!current.add(lessonId)) current.remove(lessonId)
      prefs[Keys.BOOKMARKED_LESSONS] = current
    }
  }

  suspend fun setLastOpenedLesson(lessonId: String) {
    context.cCourseDataStore.edit { prefs ->
      prefs[Keys.LAST_OPENED_LESSON] = lessonId
    }
  }

  suspend fun toggleProgramCompleted(programId: String) {
    context.cCourseDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_PROGRAMS].orEmpty().toMutableSet()
      if (!current.add(programId)) current.remove(programId)
      prefs[Keys.COMPLETED_PROGRAMS] = current
    }
  }

  suspend fun recordPracticeAttempt(entry: RPracticeHistoryEntry) {
    context.cCourseDataStore.edit { prefs ->
      val solved = prefs[Keys.SOLVED_PRACTICE].orEmpty().toMutableSet()
      if (entry.totalCount > 0 && entry.passedCount == entry.totalCount) {
        solved.add(entry.problemId)
      }
      prefs[Keys.SOLVED_PRACTICE] = solved

      val existing = decodePracticeHistory(prefs[Keys.PRACTICE_HISTORY_JSON]).toMutableList()
      existing.add(
        0,
        CppPracticeHistoryDto(
          problemId = entry.problemId,
          problemTitle = entry.problemTitle,
          passedCount = entry.passedCount,
          totalCount = entry.totalCount,
          timestampMillis = entry.timestampMillis
        )
      )
      prefs[Keys.PRACTICE_HISTORY_JSON] = practiceHistoryAdapter.toJson(existing.take(25))
    }
  }

  suspend fun recordQuizResult(questionId: String, isCorrect: Boolean) {
    context.cCourseDataStore.edit { prefs ->
      val answered = prefs[Keys.ANSWERED_QUIZZES].orEmpty().toMutableSet()
      answered.add(questionId)
      prefs[Keys.ANSWERED_QUIZZES] = answered

      val correct = prefs[Keys.CORRECT_QUIZZES].orEmpty().toMutableSet()
      val wrong = prefs[Keys.WRONG_QUIZZES].orEmpty().toMutableSet()
      if (isCorrect) {
        correct.add(questionId)
        wrong.remove(questionId)
      } else {
        wrong.add(questionId)
      }
      prefs[Keys.CORRECT_QUIZZES] = correct
      prefs[Keys.WRONG_QUIZZES] = wrong
    }
  }

  suspend fun updateQuizBestScore(level: RLevel, score: Int) {
    context.cCourseDataStore.edit { prefs ->
      val key = when (level) {
        RLevel.BEGINNER -> Keys.QUIZ_BEST_BEGINNER
        RLevel.INTERMEDIATE -> Keys.QUIZ_BEST_INTERMEDIATE
        RLevel.ADVANCED -> Keys.QUIZ_BEST_ADVANCED
      }
      val existing = prefs[key] ?: 0
      if (score > existing) {
        prefs[key] = score
      }
    }
  }

  suspend fun saveProgram(program: CSavedProgram) {
    context.cCourseDataStore.edit { prefs ->
      val existing = decodePrograms(prefs[Keys.SAVED_PROGRAMS_JSON]).toMutableList()
      existing.removeAll { it.id == program.id || it.title.equals(program.title, ignoreCase = true) }
      existing.add(
        0,
        SavedProgramDto(
          id = program.id,
          title = program.title,
          code = program.code,
          stdin = program.stdin,
          savedAtMillis = program.savedAtMillis,
          languageId = program.languageId
        )
      )
      prefs[Keys.SAVED_PROGRAMS_JSON] = savedProgramsAdapter.toJson(existing.take(40))
    }
  }

  suspend fun deleteSavedProgram(programId: String) {
    context.cCourseDataStore.edit { prefs ->
      val existing = decodePrograms(prefs[Keys.SAVED_PROGRAMS_JSON]).filterNot { it.id == programId }
      prefs[Keys.SAVED_PROGRAMS_JSON] = savedProgramsAdapter.toJson(existing)
    }
  }

  private fun decodePrograms(json: String?): List<SavedProgramDto> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { savedProgramsAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }

  private fun decodePracticeHistory(json: String?): List<CppPracticeHistoryDto> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { practiceHistoryAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }
}
