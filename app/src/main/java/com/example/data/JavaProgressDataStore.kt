package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.example.model.CSavedProgram
import com.example.model.JavaCourseProgress
import com.example.model.JavaLevel
import com.example.model.JavaPracticeHistoryEntry
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class JavaProgressDataStore(private val context: Context) {

  private object Keys {
    val JAVA_COMPLETED_LESSONS = stringSetPreferencesKey("java_completed_lessons")
    val JAVA_COMPLETED_PROGRAMS = stringSetPreferencesKey("java_completed_programs")
    val JAVA_COMPLETED_PROJECTS = stringSetPreferencesKey("java_completed_projects")
    val JAVA_EXPLORED_FRAMEWORKS = stringSetPreferencesKey("java_explored_frameworks")
    val JAVA_SOLVED_PRACTICE = stringSetPreferencesKey("java_solved_practice")
    val JAVA_ANSWERED_QUIZZES = stringSetPreferencesKey("java_answered_quizzes")
    val JAVA_CORRECT_QUIZZES = stringSetPreferencesKey("java_correct_quizzes")
    val JAVA_QUIZ_BEST_BEGINNER = intPreferencesKey("java_quiz_best_beginner")
    val JAVA_QUIZ_BEST_INTERMEDIATE = intPreferencesKey("java_quiz_best_intermediate")
    val JAVA_QUIZ_BEST_ADVANCED = intPreferencesKey("java_quiz_best_advanced")
    val JAVA_LAST_OPENED_LESSON = stringPreferencesKey("java_last_opened_lesson")
    val JAVA_SAVED_PROGRAMS_JSON = stringPreferencesKey("java_saved_programs_json")
    val JAVA_PRACTICE_HISTORY_JSON = stringPreferencesKey("java_practice_history_json")
  }

  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val savedListType = Types.newParameterizedType(List::class.java, SavedProgramDto::class.java)
  private val savedProgramsAdapter = moshi.adapter<List<SavedProgramDto>>(savedListType)

  private val historyListType = Types.newParameterizedType(List::class.java, CppPracticeHistoryDto::class.java)
  private val practiceHistoryAdapter = moshi.adapter<List<CppPracticeHistoryDto>>(historyListType)

  val javaProgressFlow: Flow<JavaCourseProgress> = context.cCourseDataStore.data.map { prefs ->
    val saved = decodePrograms(prefs[Keys.JAVA_SAVED_PROGRAMS_JSON]).map { dto ->
      CSavedProgram(
        id = dto.id,
        title = dto.title,
        code = dto.code,
        stdin = dto.stdin,
        savedAtMillis = dto.savedAtMillis,
        languageId = dto.languageId
      )
    }
    val history = decodeHistory(prefs[Keys.JAVA_PRACTICE_HISTORY_JSON]).map { dto ->
      JavaPracticeHistoryEntry(
        problemId = dto.problemId,
        problemTitle = dto.problemTitle,
        passedCount = dto.passedCount,
        totalCount = dto.totalCount,
        timestampMillis = dto.timestampMillis
      )
    }
    JavaCourseProgress(
      completedLessonIds = prefs[Keys.JAVA_COMPLETED_LESSONS].orEmpty(),
      completedProgramIds = prefs[Keys.JAVA_COMPLETED_PROGRAMS].orEmpty(),
      completedProjectIds = prefs[Keys.JAVA_COMPLETED_PROJECTS].orEmpty(),
      exploredFrameworkIds = prefs[Keys.JAVA_EXPLORED_FRAMEWORKS].orEmpty(),
      solvedPracticeIds = prefs[Keys.JAVA_SOLVED_PRACTICE].orEmpty(),
      answeredQuizIds = prefs[Keys.JAVA_ANSWERED_QUIZZES].orEmpty(),
      correctQuizIds = prefs[Keys.JAVA_CORRECT_QUIZZES].orEmpty(),
      beginnerQuizBest = prefs[Keys.JAVA_QUIZ_BEST_BEGINNER] ?: 0,
      intermediateQuizBest = prefs[Keys.JAVA_QUIZ_BEST_INTERMEDIATE] ?: 0,
      advancedQuizBest = prefs[Keys.JAVA_QUIZ_BEST_ADVANCED] ?: 0,
      lastOpenedLessonId = prefs[Keys.JAVA_LAST_OPENED_LESSON] ?: "java_b_01",
      savedPrograms = saved,
      practiceHistory = history
    )
  }

  suspend fun toggleJavaLessonCompleted(lessonId: String) {
    var completedNow = false
    context.cCourseDataStore.edit { prefs ->
      val current = prefs[Keys.JAVA_COMPLETED_LESSONS].orEmpty().toMutableSet()
      completedNow = current.add(lessonId)
      if (!completedNow) current.remove(lessonId)
      prefs[Keys.JAVA_COMPLETED_LESSONS] = current
    }
    MasteryProgressTracker.setLessonCompleted(lessonId, completedNow)
  }

  suspend fun setLastOpenedJavaLesson(lessonId: String) {
    context.cCourseDataStore.edit { prefs ->
      prefs[Keys.JAVA_LAST_OPENED_LESSON] = lessonId
    }
  }

  suspend fun toggleJavaProgramCompleted(programId: String) {
    context.cCourseDataStore.edit { prefs ->
      val current = prefs[Keys.JAVA_COMPLETED_PROGRAMS].orEmpty().toMutableSet()
      if (!current.add(programId)) current.remove(programId)
      prefs[Keys.JAVA_COMPLETED_PROGRAMS] = current
    }
  }

  suspend fun toggleJavaProjectCompleted(projectId: String) {
    context.cCourseDataStore.edit { prefs ->
      val current = prefs[Keys.JAVA_COMPLETED_PROJECTS].orEmpty().toMutableSet()
      if (!current.add(projectId)) current.remove(projectId)
      prefs[Keys.JAVA_COMPLETED_PROJECTS] = current
    }
  }

  suspend fun toggleJavaFrameworkExplored(frameworkId: String) {
    context.cCourseDataStore.edit { prefs ->
      val current = prefs[Keys.JAVA_EXPLORED_FRAMEWORKS].orEmpty().toMutableSet()
      if (!current.add(frameworkId)) current.remove(frameworkId)
      prefs[Keys.JAVA_EXPLORED_FRAMEWORKS] = current
    }
  }

  suspend fun recordJavaPracticeAttempt(entry: JavaPracticeHistoryEntry) {
    context.cCourseDataStore.edit { prefs ->
      if (entry.totalCount > 0 && entry.passedCount == entry.totalCount) {
        val solved = prefs[Keys.JAVA_SOLVED_PRACTICE].orEmpty().toMutableSet()
        solved.add(entry.problemId)
        prefs[Keys.JAVA_SOLVED_PRACTICE] = solved
      }
      val existing = decodeHistory(prefs[Keys.JAVA_PRACTICE_HISTORY_JSON]).toMutableList()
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
      prefs[Keys.JAVA_PRACTICE_HISTORY_JSON] = practiceHistoryAdapter.toJson(existing.take(25))
    }
  }

  suspend fun recordJavaQuizResult(questionId: String, isCorrect: Boolean) {
    context.cCourseDataStore.edit { prefs ->
      val answered = prefs[Keys.JAVA_ANSWERED_QUIZZES].orEmpty().toMutableSet()
      answered.add(questionId)
      prefs[Keys.JAVA_ANSWERED_QUIZZES] = answered

      val correct = prefs[Keys.JAVA_CORRECT_QUIZZES].orEmpty().toMutableSet()
      if (isCorrect) correct.add(questionId)
      prefs[Keys.JAVA_CORRECT_QUIZZES] = correct
    }
  }

  suspend fun updateJavaQuizBestScore(level: JavaLevel, score: Int) {
    context.cCourseDataStore.edit { prefs ->
      val key = when (level) {
        JavaLevel.BEGINNER -> Keys.JAVA_QUIZ_BEST_BEGINNER
        JavaLevel.INTERMEDIATE -> Keys.JAVA_QUIZ_BEST_INTERMEDIATE
        JavaLevel.ADVANCED -> Keys.JAVA_QUIZ_BEST_ADVANCED
      }
      val existing = prefs[key] ?: 0
      if (score > existing) {
        prefs[key] = score
      }
    }
  }

  suspend fun saveJavaProgram(program: CSavedProgram) {
    context.cCourseDataStore.edit { prefs ->
      val existing = decodePrograms(prefs[Keys.JAVA_SAVED_PROGRAMS_JSON]).toMutableList()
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
      prefs[Keys.JAVA_SAVED_PROGRAMS_JSON] = savedProgramsAdapter.toJson(existing)
    }
  }

  suspend fun deleteJavaSavedProgram(programId: String) {
    context.cCourseDataStore.edit { prefs ->
      val existing = decodePrograms(prefs[Keys.JAVA_SAVED_PROGRAMS_JSON])
        .filterNot { it.id == programId }
      prefs[Keys.JAVA_SAVED_PROGRAMS_JSON] = savedProgramsAdapter.toJson(existing)
    }
  }

  private fun decodePrograms(json: String?): List<SavedProgramDto> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { savedProgramsAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }

  private fun decodeHistory(json: String?): List<CppPracticeHistoryDto> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { practiceHistoryAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }
}
