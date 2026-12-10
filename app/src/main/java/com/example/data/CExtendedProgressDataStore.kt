package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CExtendedProgress
import com.example.model.CLevel
import com.example.model.CPracticeHistoryEntry
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal val Context.cExtendedDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "pbrain_c_extended_progress"
)

@JsonClass(generateAdapter = true)
data class CPracticeHistoryDto(
  val problemId: String,
  val problemTitle: String,
  val passedCount: Int,
  val totalCount: Int,
  val timestampMillis: Long
)

class CExtendedProgressDataStore(private val context: Context) {

  private object Keys {
    val COMPLETED_LESSONS = stringSetPreferencesKey("c_full_completed_lessons")
    val COMPLETED_PROGRAMS = stringSetPreferencesKey("c_full_completed_programs")
    val COMPLETED_PROJECTS = stringSetPreferencesKey("c_completed_projects")
    val SOLVED_PRACTICE = stringSetPreferencesKey("c_solved_practice")
    val ANSWERED_QUIZZES = stringSetPreferencesKey("c_answered_quizzes")
    val CORRECT_QUIZZES = stringSetPreferencesKey("c_correct_quizzes")
    val QUIZ_BEST_BEGINNER = intPreferencesKey("c_quiz_best_beginner")
    val QUIZ_BEST_INTERMEDIATE = intPreferencesKey("c_quiz_best_intermediate")
    val QUIZ_BEST_ADVANCED = intPreferencesKey("c_quiz_best_advanced")
    val LAST_OPENED_LESSON = stringPreferencesKey("c_last_opened_lesson")
    val PRACTICE_HISTORY_JSON = stringPreferencesKey("c_practice_history_json")
  }

  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val historyListType = Types.newParameterizedType(List::class.java, CPracticeHistoryDto::class.java)
  private val practiceHistoryAdapter = moshi.adapter<List<CPracticeHistoryDto>>(historyListType)

  val extendedProgressFlow: Flow<CExtendedProgress> = context.cExtendedDataStore.data.map { prefs ->
    val practiceHistory = decodePracticeHistory(prefs[Keys.PRACTICE_HISTORY_JSON]).map { dto ->
      CPracticeHistoryEntry(
        problemId = dto.problemId,
        problemTitle = dto.problemTitle,
        passedCount = dto.passedCount,
        totalCount = dto.totalCount,
        timestampMillis = dto.timestampMillis
      )
    }

    CExtendedProgress(
      completedLessonIds = prefs[Keys.COMPLETED_LESSONS].orEmpty(),
      completedProgramIds = prefs[Keys.COMPLETED_PROGRAMS].orEmpty(),
      completedProjectIds = prefs[Keys.COMPLETED_PROJECTS].orEmpty(),
      solvedPracticeIds = prefs[Keys.SOLVED_PRACTICE].orEmpty(),
      answeredQuizIds = prefs[Keys.ANSWERED_QUIZZES].orEmpty(),
      correctQuizIds = prefs[Keys.CORRECT_QUIZZES].orEmpty(),
      beginnerQuizBest = prefs[Keys.QUIZ_BEST_BEGINNER] ?: 0,
      intermediateQuizBest = prefs[Keys.QUIZ_BEST_INTERMEDIATE] ?: 0,
      advancedQuizBest = prefs[Keys.QUIZ_BEST_ADVANCED] ?: 0,
      lastOpenedLessonId = prefs[Keys.LAST_OPENED_LESSON]?.ifBlank { null } ?: "c_b_01",
      practiceHistory = practiceHistory
    )
  }

  suspend fun toggleStructuredLessonCompleted(lessonId: String) {
    context.cExtendedDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_LESSONS].orEmpty().toMutableSet()
      if (!current.add(lessonId)) {
        current.remove(lessonId)
      }
      prefs[Keys.COMPLETED_LESSONS] = current
    }
  }

  suspend fun setLastOpenedCLesson(lessonId: String) {
    context.cExtendedDataStore.edit { prefs ->
      prefs[Keys.LAST_OPENED_LESSON] = lessonId
    }
  }

  suspend fun toggleStructuredProgramCompleted(programId: String) {
    context.cExtendedDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_PROGRAMS].orEmpty().toMutableSet()
      if (!current.add(programId)) {
        current.remove(programId)
      }
      prefs[Keys.COMPLETED_PROGRAMS] = current
    }
  }

  suspend fun toggleProjectCompleted(projectId: String) {
    context.cExtendedDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_PROJECTS].orEmpty().toMutableSet()
      if (!current.add(projectId)) {
        current.remove(projectId)
      }
      prefs[Keys.COMPLETED_PROJECTS] = current
    }
  }

  suspend fun recordPracticeAttempt(entry: CPracticeHistoryEntry) {
    context.cExtendedDataStore.edit { prefs ->
      if (entry.totalCount > 0 && entry.passedCount == entry.totalCount) {
        val solved = prefs[Keys.SOLVED_PRACTICE].orEmpty().toMutableSet()
        solved.add(entry.problemId)
        prefs[Keys.SOLVED_PRACTICE] = solved
      }
      val existing = decodePracticeHistory(prefs[Keys.PRACTICE_HISTORY_JSON]).toMutableList()
      existing.add(
        0,
        CPracticeHistoryDto(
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
    context.cExtendedDataStore.edit { prefs ->
      val answered = prefs[Keys.ANSWERED_QUIZZES].orEmpty().toMutableSet()
      answered.add(questionId)
      prefs[Keys.ANSWERED_QUIZZES] = answered

      val correct = prefs[Keys.CORRECT_QUIZZES].orEmpty().toMutableSet()
      if (isCorrect) {
        correct.add(questionId)
      }
      prefs[Keys.CORRECT_QUIZZES] = correct
    }
  }

  suspend fun updateQuizBestScore(level: CLevel, score: Int) {
    context.cExtendedDataStore.edit { prefs ->
      val key = when (level) {
        CLevel.BEGINNER -> Keys.QUIZ_BEST_BEGINNER
        CLevel.INTERMEDIATE -> Keys.QUIZ_BEST_INTERMEDIATE
        CLevel.ADVANCED -> Keys.QUIZ_BEST_ADVANCED
      }
      val existing = prefs[key] ?: 0
      if (score > existing) {
        prefs[key] = score
      }
    }
  }

  private fun decodePracticeHistory(json: String?): List<CPracticeHistoryDto> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { practiceHistoryAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }
}
