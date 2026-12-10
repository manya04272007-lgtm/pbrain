package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.example.model.DataScienceCourseProgress
import com.example.model.DsCodeLanguage
import com.example.model.DsLevel
import com.example.model.DsSavedScript
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class SavedDsScriptDto(
  val id: String,
  val title: String,
  val languageName: String,
  val code: String,
  val stdin: String,
  val savedAtMillis: Long
)

class DataScienceProgressDataStore(private val context: Context) {

  private object Keys {
    val COMPLETED_LESSONS = stringSetPreferencesKey("ds_completed_lessons")
    val BOOKMARKED_LESSONS = stringSetPreferencesKey("ds_bookmarked_lessons")
    val COMPLETED_PROGRAMS = stringSetPreferencesKey("ds_completed_programs")
    val COMPLETED_PROJECTS = stringSetPreferencesKey("ds_completed_projects")
    val COMPLETED_PRACTICE = stringSetPreferencesKey("ds_completed_practice")
    val ANSWERED_QUIZZES = stringSetPreferencesKey("ds_answered_quizzes")
    val CORRECT_QUIZZES = stringSetPreferencesKey("ds_correct_quizzes")
    val WRONG_QUIZZES = stringSetPreferencesKey("ds_wrong_quizzes")
    val QUIZ_BEST_B = intPreferencesKey("ds_quiz_best_beginner")
    val QUIZ_BEST_I = intPreferencesKey("ds_quiz_best_intermediate")
    val QUIZ_BEST_A = intPreferencesKey("ds_quiz_best_advanced")
    val LAST_OPENED_LESSON = stringPreferencesKey("ds_last_opened_lesson")
    val SAVED_SCRIPTS_JSON = stringPreferencesKey("ds_saved_scripts_json")
  }

  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val savedListType = Types.newParameterizedType(List::class.java, SavedDsScriptDto::class.java)
  private val savedScriptsAdapter = moshi.adapter<List<SavedDsScriptDto>>(savedListType)

  val progressFlow: Flow<DataScienceCourseProgress> = context.cCourseDataStore.data.map { prefs ->
    val scripts = decodeScripts(prefs[Keys.SAVED_SCRIPTS_JSON]).map { dto ->
      val lang = runCatching { DsCodeLanguage.valueOf(dto.languageName) }.getOrDefault(DsCodeLanguage.PYTHON)
      DsSavedScript(
        id = dto.id,
        title = dto.title,
        language = lang,
        code = dto.code,
        stdin = dto.stdin,
        savedAtMillis = dto.savedAtMillis
      )
    }
    DataScienceCourseProgress(
      completedLessonIds = prefs[Keys.COMPLETED_LESSONS].orEmpty(),
      bookmarkedLessonIds = prefs[Keys.BOOKMARKED_LESSONS].orEmpty(),
      completedProgramIds = prefs[Keys.COMPLETED_PROGRAMS].orEmpty(),
      completedProjectIds = prefs[Keys.COMPLETED_PROJECTS].orEmpty(),
      completedPracticeIds = prefs[Keys.COMPLETED_PRACTICE].orEmpty(),
      answeredQuizIds = prefs[Keys.ANSWERED_QUIZZES].orEmpty(),
      correctQuizIds = prefs[Keys.CORRECT_QUIZZES].orEmpty(),
      wrongQuizIds = prefs[Keys.WRONG_QUIZZES].orEmpty(),
      beginnerQuizBest = prefs[Keys.QUIZ_BEST_B] ?: 0,
      intermediateQuizBest = prefs[Keys.QUIZ_BEST_I] ?: 0,
      advancedQuizBest = prefs[Keys.QUIZ_BEST_A] ?: 0,
      lastOpenedLessonId = prefs[Keys.LAST_OPENED_LESSON] ?: "ds_t_01",
      savedScripts = scripts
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

  suspend fun toggleProjectCompleted(projectId: String) {
    context.cCourseDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_PROJECTS].orEmpty().toMutableSet()
      if (!current.add(projectId)) current.remove(projectId)
      prefs[Keys.COMPLETED_PROJECTS] = current
    }
  }

  suspend fun markPracticeCompleted(exerciseId: String) {
    context.cCourseDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_PRACTICE].orEmpty().toMutableSet()
      current.add(exerciseId)
      prefs[Keys.COMPLETED_PRACTICE] = current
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

  suspend fun updateQuizBestScore(level: DsLevel, score: Int) {
    context.cCourseDataStore.edit { prefs ->
      val key = when (level) {
        DsLevel.BEGINNER -> Keys.QUIZ_BEST_B
        DsLevel.INTERMEDIATE -> Keys.QUIZ_BEST_I
        DsLevel.ADVANCED -> Keys.QUIZ_BEST_A
      }
      val existing = prefs[key] ?: 0
      if (score > existing) {
        prefs[key] = score
      }
    }
  }

  suspend fun saveScript(script: DsSavedScript) {
    context.cCourseDataStore.edit { prefs ->
      val existing = decodeScripts(prefs[Keys.SAVED_SCRIPTS_JSON]).toMutableList()
      existing.removeAll { it.id == script.id || it.title.equals(script.title, ignoreCase = true) }
      existing.add(
        0,
        SavedDsScriptDto(
          id = script.id,
          title = script.title,
          languageName = script.language.name,
          code = script.code,
          stdin = script.stdin,
          savedAtMillis = script.savedAtMillis
        )
      )
      prefs[Keys.SAVED_SCRIPTS_JSON] = savedScriptsAdapter.toJson(existing.take(40))
    }
  }

  suspend fun deleteSavedScript(scriptId: String) {
    context.cCourseDataStore.edit { prefs ->
      val existing = decodeScripts(prefs[Keys.SAVED_SCRIPTS_JSON]).filterNot { it.id == scriptId }
      prefs[Keys.SAVED_SCRIPTS_JSON] = savedScriptsAdapter.toJson(existing)
    }
  }

  private fun decodeScripts(json: String?): List<SavedDsScriptDto> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { savedScriptsAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }
}
