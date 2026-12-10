package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CSavedProgram
import com.example.model.CompilerLanguage
import com.example.model.MLCourseProgress
import com.example.model.MLLevel
import com.example.model.MLPracticeHistoryEntry
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal val Context.mlCourseDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "pbrain_ml_course_progress"
)

@JsonClass(generateAdapter = true)
data class MLPracticeHistoryDto(
  val problemId: String,
  val problemTitle: String,
  val passedCount: Int,
  val totalCount: Int,
  val timestampMillis: Long
)

@JsonClass(generateAdapter = true)
data class MLSavedProgramDto(
  val id: String,
  val title: String,
  val code: String,
  val stdin: String,
  val savedAtMillis: Long,
  val languageId: String = CompilerLanguage.PYTHON.id
)

class MLProgressDataStore(private val context: Context) {

  private object Keys {
    val COMPLETED_LESSONS = stringSetPreferencesKey("ml_completed_lessons")
    val COMPLETED_PROGRAMS = stringSetPreferencesKey("ml_completed_programs")
    val COMPLETED_PROJECTS = stringSetPreferencesKey("ml_completed_projects")
    val SOLVED_PRACTICE = stringSetPreferencesKey("ml_solved_practice")
    val ANSWERED_QUIZZES = stringSetPreferencesKey("ml_answered_quizzes")
    val CORRECT_QUIZZES = stringSetPreferencesKey("ml_correct_quizzes")
    val QUIZ_BEST_BEGINNER = intPreferencesKey("ml_quiz_best_beginner")
    val QUIZ_BEST_INTERMEDIATE = intPreferencesKey("ml_quiz_best_intermediate")
    val QUIZ_BEST_ADVANCED = intPreferencesKey("ml_quiz_best_advanced")
    val LAST_OPENED_LESSON = stringPreferencesKey("ml_last_opened_lesson")
    val PRACTICE_HISTORY_JSON = stringPreferencesKey("ml_practice_history_json")
    val SAVED_PROGRAMS_JSON = stringPreferencesKey("ml_saved_programs_json")
  }

  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val historyListType = Types.newParameterizedType(List::class.java, MLPracticeHistoryDto::class.java)
  private val practiceHistoryAdapter = moshi.adapter<List<MLPracticeHistoryDto>>(historyListType)

  private val savedProgramsListType = Types.newParameterizedType(List::class.java, MLSavedProgramDto::class.java)
  private val savedProgramsAdapter = moshi.adapter<List<MLSavedProgramDto>>(savedProgramsListType)

  val progressFlow: Flow<MLCourseProgress> = context.mlCourseDataStore.data.map { prefs ->
    val practiceHistory = decodePracticeHistory(prefs[Keys.PRACTICE_HISTORY_JSON]).map { dto ->
      MLPracticeHistoryEntry(
        problemId = dto.problemId,
        problemTitle = dto.problemTitle,
        passedCount = dto.passedCount,
        totalCount = dto.totalCount,
        timestampMillis = dto.timestampMillis
      )
    }

    val savedPrograms = decodeSavedPrograms(prefs[Keys.SAVED_PROGRAMS_JSON]).map { dto ->
      CSavedProgram(
        id = dto.id,
        title = dto.title,
        code = dto.code,
        stdin = dto.stdin,
        savedAtMillis = dto.savedAtMillis,
        languageId = dto.languageId
      )
    }

    MLCourseProgress(
      completedLessonIds = prefs[Keys.COMPLETED_LESSONS].orEmpty(),
      completedProgramIds = prefs[Keys.COMPLETED_PROGRAMS].orEmpty(),
      completedProjectIds = prefs[Keys.COMPLETED_PROJECTS].orEmpty(),
      solvedPracticeIds = prefs[Keys.SOLVED_PRACTICE].orEmpty(),
      answeredQuizIds = prefs[Keys.ANSWERED_QUIZZES].orEmpty(),
      correctQuizIds = prefs[Keys.CORRECT_QUIZZES].orEmpty(),
      beginnerQuizBest = prefs[Keys.QUIZ_BEST_BEGINNER] ?: 0,
      intermediateQuizBest = prefs[Keys.QUIZ_BEST_INTERMEDIATE] ?: 0,
      advancedQuizBest = prefs[Keys.QUIZ_BEST_ADVANCED] ?: 0,
      lastOpenedLessonId = prefs[Keys.LAST_OPENED_LESSON]?.ifBlank { null } ?: "ml_t_01",
      practiceHistory = practiceHistory,
      savedPrograms = savedPrograms
    )
  }

  suspend fun toggleLessonCompleted(lessonId: String) {
    var completedNow = false
    context.mlCourseDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_LESSONS].orEmpty().toMutableSet()
      completedNow = current.add(lessonId)
      if (!completedNow) {
        current.remove(lessonId)
      }
      prefs[Keys.COMPLETED_LESSONS] = current
    }
    MasteryProgressTracker.setLessonCompleted(lessonId, completedNow)
  }

  suspend fun setLastOpenedLesson(lessonId: String) {
    context.mlCourseDataStore.edit { prefs ->
      prefs[Keys.LAST_OPENED_LESSON] = lessonId
    }
  }

  suspend fun toggleProgramCompleted(programId: String) {
    context.mlCourseDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_PROGRAMS].orEmpty().toMutableSet()
      if (!current.add(programId)) {
        current.remove(programId)
      }
      prefs[Keys.COMPLETED_PROGRAMS] = current
    }
  }

  suspend fun toggleProjectCompleted(projectId: String) {
    context.mlCourseDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_PROJECTS].orEmpty().toMutableSet()
      if (!current.add(projectId)) {
        current.remove(projectId)
      }
      prefs[Keys.COMPLETED_PROJECTS] = current
    }
  }

  suspend fun recordPracticeAttempt(entry: MLPracticeHistoryEntry) {
    context.mlCourseDataStore.edit { prefs ->
      if (entry.totalCount > 0 && entry.passedCount == entry.totalCount) {
        val solved = prefs[Keys.SOLVED_PRACTICE].orEmpty().toMutableSet()
        solved.add(entry.problemId)
        prefs[Keys.SOLVED_PRACTICE] = solved
      }
      val existing = decodePracticeHistory(prefs[Keys.PRACTICE_HISTORY_JSON]).toMutableList()
      existing.add(
        0,
        MLPracticeHistoryDto(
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
    context.mlCourseDataStore.edit { prefs ->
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

  suspend fun updateQuizBestScore(level: MLLevel, score: Int) {
    context.mlCourseDataStore.edit { prefs ->
      val key = when (level) {
        MLLevel.BEGINNER -> Keys.QUIZ_BEST_BEGINNER
        MLLevel.INTERMEDIATE -> Keys.QUIZ_BEST_INTERMEDIATE
        MLLevel.ADVANCED -> Keys.QUIZ_BEST_ADVANCED
      }
      val existing = prefs[key] ?: 0
      if (score > existing) {
        prefs[key] = score
      }
    }
  }

  suspend fun saveProgram(program: CSavedProgram) {
    context.mlCourseDataStore.edit { prefs ->
      val list = decodeSavedPrograms(prefs[Keys.SAVED_PROGRAMS_JSON]).toMutableList()
      list.add(
        0,
        MLSavedProgramDto(
          id = program.id,
          title = program.title,
          code = program.code,
          stdin = program.stdin,
          savedAtMillis = program.savedAtMillis,
          languageId = program.languageId
        )
      )
      prefs[Keys.SAVED_PROGRAMS_JSON] = savedProgramsAdapter.toJson(list.take(30))
    }
  }

  suspend fun deleteSavedProgram(programId: String) {
    context.mlCourseDataStore.edit { prefs ->
      val updated = decodeSavedPrograms(prefs[Keys.SAVED_PROGRAMS_JSON]).filterNot { it.id == programId }
      prefs[Keys.SAVED_PROGRAMS_JSON] = savedProgramsAdapter.toJson(updated)
    }
  }

  private fun decodePracticeHistory(json: String?): List<MLPracticeHistoryDto> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { practiceHistoryAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }

  private fun decodeSavedPrograms(json: String?): List<MLSavedProgramDto> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { savedProgramsAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }
}
