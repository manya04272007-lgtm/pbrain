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
import com.example.model.LinuxCourseProgress
import com.example.model.LinuxLevel
import com.example.model.LinuxPracticeHistoryEntry
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal val Context.linuxCourseDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "pbrain_linux_course_progress"
)

@JsonClass(generateAdapter = true)
data class LinuxPracticeHistoryDto(
  val problemId: String,
  val problemTitle: String,
  val passedCount: Int,
  val totalCount: Int,
  val timestampMillis: Long
)

@JsonClass(generateAdapter = true)
data class LinuxSavedScriptDto(
  val id: String,
  val title: String,
  val code: String,
  val stdin: String,
  val savedAtMillis: Long,
  val languageId: String = CompilerLanguage.BASH.id
)

class LinuxProgressDataStore(private val context: Context) {

  private object Keys {
    val COMPLETED_LESSONS = stringSetPreferencesKey("linux_completed_lessons")
    val BOOKMARKED_LESSONS = stringSetPreferencesKey("linux_bookmarked_lessons")
    val COMPLETED_PROGRAMS = stringSetPreferencesKey("linux_completed_programs")
    val COMPLETED_PROJECTS = stringSetPreferencesKey("linux_completed_projects")
    val SOLVED_PRACTICE = stringSetPreferencesKey("linux_solved_practice")
    val ANSWERED_QUIZZES = stringSetPreferencesKey("linux_answered_quizzes")
    val CORRECT_QUIZZES = stringSetPreferencesKey("linux_correct_quizzes")
    val QUIZ_BEST_BEGINNER = intPreferencesKey("linux_quiz_best_beginner")
    val QUIZ_BEST_INTERMEDIATE = intPreferencesKey("linux_quiz_best_intermediate")
    val QUIZ_BEST_ADVANCED = intPreferencesKey("linux_quiz_best_advanced")
    val QUIZ_BEST_EXPERT = intPreferencesKey("linux_quiz_best_expert")
    val LAST_OPENED_LESSON = stringPreferencesKey("linux_last_opened_lesson")
    val PRACTICE_HISTORY_JSON = stringPreferencesKey("linux_practice_history_json")
    val SAVED_SCRIPTS_JSON = stringPreferencesKey("linux_saved_scripts_json")
  }

  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val historyListType = Types.newParameterizedType(List::class.java, LinuxPracticeHistoryDto::class.java)
  private val practiceHistoryAdapter = moshi.adapter<List<LinuxPracticeHistoryDto>>(historyListType)

  private val savedScriptsListType = Types.newParameterizedType(List::class.java, LinuxSavedScriptDto::class.java)
  private val savedScriptsAdapter = moshi.adapter<List<LinuxSavedScriptDto>>(savedScriptsListType)

  val progressFlow: Flow<LinuxCourseProgress> = context.linuxCourseDataStore.data.map { prefs ->
    val practiceHistory = decodePracticeHistory(prefs[Keys.PRACTICE_HISTORY_JSON]).map { dto ->
      LinuxPracticeHistoryEntry(
        problemId = dto.problemId,
        problemTitle = dto.problemTitle,
        passedCount = dto.passedCount,
        totalCount = dto.totalCount,
        timestampMillis = dto.timestampMillis
      )
    }

    val savedScripts = decodeSavedScripts(prefs[Keys.SAVED_SCRIPTS_JSON]).map { dto ->
      CSavedProgram(
        id = dto.id,
        title = dto.title,
        code = dto.code,
        stdin = dto.stdin,
        savedAtMillis = dto.savedAtMillis,
        languageId = dto.languageId
      )
    }

    LinuxCourseProgress(
      completedLessonIds = prefs[Keys.COMPLETED_LESSONS].orEmpty(),
      bookmarkedLessonIds = prefs[Keys.BOOKMARKED_LESSONS].orEmpty(),
      completedProgramIds = prefs[Keys.COMPLETED_PROGRAMS].orEmpty(),
      completedProjectIds = prefs[Keys.COMPLETED_PROJECTS].orEmpty(),
      solvedPracticeIds = prefs[Keys.SOLVED_PRACTICE].orEmpty(),
      answeredQuizIds = prefs[Keys.ANSWERED_QUIZZES].orEmpty(),
      correctQuizIds = prefs[Keys.CORRECT_QUIZZES].orEmpty(),
      beginnerQuizBest = prefs[Keys.QUIZ_BEST_BEGINNER] ?: 0,
      intermediateQuizBest = prefs[Keys.QUIZ_BEST_INTERMEDIATE] ?: 0,
      advancedQuizBest = prefs[Keys.QUIZ_BEST_ADVANCED] ?: 0,
      expertQuizBest = prefs[Keys.QUIZ_BEST_EXPERT] ?: 0,
      lastOpenedLessonId = prefs[Keys.LAST_OPENED_LESSON]?.ifBlank { null } ?: "linux_t_001",
      practiceHistory = practiceHistory,
      savedScripts = savedScripts
    )
  }

  suspend fun toggleLessonCompleted(lessonId: String) {
    var completedNow = false
    context.linuxCourseDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_LESSONS].orEmpty().toMutableSet()
      completedNow = current.add(lessonId)
      if (!completedNow) {
        current.remove(lessonId)
      }
      prefs[Keys.COMPLETED_LESSONS] = current
    }
    MasteryProgressTracker.setLessonCompleted(lessonId, completedNow)
  }

  suspend fun toggleLessonBookmarked(lessonId: String) {
    context.linuxCourseDataStore.edit { prefs ->
      val current = prefs[Keys.BOOKMARKED_LESSONS].orEmpty().toMutableSet()
      if (!current.add(lessonId)) {
        current.remove(lessonId)
      }
      prefs[Keys.BOOKMARKED_LESSONS] = current
    }
  }

  suspend fun setLastOpenedLesson(lessonId: String) {
    context.linuxCourseDataStore.edit { prefs ->
      prefs[Keys.LAST_OPENED_LESSON] = lessonId
    }
  }

  suspend fun toggleProgramCompleted(programId: String) {
    context.linuxCourseDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_PROGRAMS].orEmpty().toMutableSet()
      if (!current.add(programId)) {
        current.remove(programId)
      }
      prefs[Keys.COMPLETED_PROGRAMS] = current
    }
  }

  suspend fun toggleProjectCompleted(projectId: String) {
    context.linuxCourseDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_PROJECTS].orEmpty().toMutableSet()
      if (!current.add(projectId)) {
        current.remove(projectId)
      }
      prefs[Keys.COMPLETED_PROJECTS] = current
    }
  }

  suspend fun recordPracticeAttempt(entry: LinuxPracticeHistoryEntry) {
    context.linuxCourseDataStore.edit { prefs ->
      if (entry.totalCount > 0 && entry.passedCount == entry.totalCount) {
        val solved = prefs[Keys.SOLVED_PRACTICE].orEmpty().toMutableSet()
        solved.add(entry.problemId)
        prefs[Keys.SOLVED_PRACTICE] = solved
      }
      val existing = decodePracticeHistory(prefs[Keys.PRACTICE_HISTORY_JSON]).toMutableList()
      existing.add(
        0,
        LinuxPracticeHistoryDto(
          problemId = entry.problemId,
          problemTitle = entry.problemTitle,
          passedCount = entry.passedCount,
          totalCount = entry.totalCount,
          timestampMillis = entry.timestampMillis
        )
      )
      prefs[Keys.PRACTICE_HISTORY_JSON] = practiceHistoryAdapter.toJson(existing.take(30))
    }
  }

  suspend fun recordQuizResult(questionId: String, isCorrect: Boolean) {
    context.linuxCourseDataStore.edit { prefs ->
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

  suspend fun updateQuizBestScore(level: LinuxLevel, score: Int) {
    context.linuxCourseDataStore.edit { prefs ->
      val key = when (level) {
        LinuxLevel.BEGINNER -> Keys.QUIZ_BEST_BEGINNER
        LinuxLevel.INTERMEDIATE -> Keys.QUIZ_BEST_INTERMEDIATE
        LinuxLevel.ADVANCED -> Keys.QUIZ_BEST_ADVANCED
        LinuxLevel.EXPERT -> Keys.QUIZ_BEST_EXPERT
      }
      val existing = prefs[key] ?: 0
      if (score > existing) {
        prefs[key] = score
      }
    }
  }

  suspend fun saveScript(program: CSavedProgram) {
    context.linuxCourseDataStore.edit { prefs ->
      val list = decodeSavedScripts(prefs[Keys.SAVED_SCRIPTS_JSON]).toMutableList()
      list.add(
        0,
        LinuxSavedScriptDto(
          id = program.id,
          title = program.title,
          code = program.code,
          stdin = program.stdin,
          savedAtMillis = program.savedAtMillis,
          languageId = program.languageId
        )
      )
      prefs[Keys.SAVED_SCRIPTS_JSON] = savedScriptsAdapter.toJson(list.take(30))
    }
  }

  suspend fun deleteSavedScript(scriptId: String) {
    context.linuxCourseDataStore.edit { prefs ->
      val list = decodeSavedScripts(prefs[Keys.SAVED_SCRIPTS_JSON]).filterNot { it.id == scriptId }
      prefs[Keys.SAVED_SCRIPTS_JSON] = savedScriptsAdapter.toJson(list)
    }
  }

  private fun decodePracticeHistory(json: String?): List<LinuxPracticeHistoryDto> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { practiceHistoryAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }

  private fun decodeSavedScripts(json: String?): List<LinuxSavedScriptDto> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { savedScriptsAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }
}
