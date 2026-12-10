package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CCourseProgress
import com.example.model.CSavedProgram
import com.example.model.CppCourseProgress
import com.example.model.CppLevel
import com.example.model.CppPracticeHistoryEntry
import com.example.model.PythonCourseProgress
import com.example.model.PythonLevel
import com.example.model.PythonPracticeHistoryEntry
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

internal val Context.cCourseDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "pbrain_c_course_progress"
)

@JsonClass(generateAdapter = true)
data class SavedProgramDto(
  val id: String,
  val title: String,
  val code: String,
  val stdin: String,
  val savedAtMillis: Long,
  val languageId: String = "c"
)

@JsonClass(generateAdapter = true)
data class CppPracticeHistoryDto(
  val problemId: String,
  val problemTitle: String,
  val passedCount: Int,
  val totalCount: Int,
  val timestampMillis: Long
)

class CProgressDataStore(private val context: Context) {

  private object Keys {
    val COMPLETED_LESSONS = stringSetPreferencesKey("c_completed_lessons")
    val COMPLETED_PROGRAMS = stringSetPreferencesKey("c_completed_programs")
    val ANSWERED_QUESTIONS = stringSetPreferencesKey("c_answered_questions")
    val CORRECT_QUESTIONS = stringSetPreferencesKey("c_correct_questions")
    val FINAL_TEST_BEST_SCORE = intPreferencesKey("c_final_test_best_score")
    val SAVED_PROGRAMS_JSON = stringPreferencesKey("c_saved_programs_json")

    // C++ Module Keys
    val CPP_COMPLETED_LESSONS = stringSetPreferencesKey("cpp_completed_lessons")
    val CPP_COMPLETED_PROGRAMS = stringSetPreferencesKey("cpp_completed_programs")
    val CPP_SOLVED_PRACTICE = stringSetPreferencesKey("cpp_solved_practice")
    val CPP_ANSWERED_QUIZZES = stringSetPreferencesKey("cpp_answered_quizzes")
    val CPP_CORRECT_QUIZZES = stringSetPreferencesKey("cpp_correct_quizzes")
    val CPP_QUIZ_BEST_BEGINNER = intPreferencesKey("cpp_quiz_best_beginner")
    val CPP_QUIZ_BEST_INTERMEDIATE = intPreferencesKey("cpp_quiz_best_intermediate")
    val CPP_QUIZ_BEST_ADVANCED = intPreferencesKey("cpp_quiz_best_advanced")
    val CPP_LAST_OPENED_LESSON = stringPreferencesKey("cpp_last_opened_lesson")
    val CPP_SAVED_PROGRAMS_JSON = stringPreferencesKey("cpp_saved_programs_json")
    val CPP_PRACTICE_HISTORY_JSON = stringPreferencesKey("cpp_practice_history_json")

    // Python Module Keys
    val PY_COMPLETED_LESSONS = stringSetPreferencesKey("py_completed_lessons")
    val PY_COMPLETED_PROGRAMS = stringSetPreferencesKey("py_completed_programs")
    val PY_COMPLETED_PROJECTS = stringSetPreferencesKey("py_completed_projects")
    val PY_SOLVED_PRACTICE = stringSetPreferencesKey("py_solved_practice")
    val PY_ANSWERED_QUIZZES = stringSetPreferencesKey("py_answered_quizzes")
    val PY_CORRECT_QUIZZES = stringSetPreferencesKey("py_correct_quizzes")
    val PY_QUIZ_BEST_BEGINNER = intPreferencesKey("py_quiz_best_beginner")
    val PY_QUIZ_BEST_INTERMEDIATE = intPreferencesKey("py_quiz_best_intermediate")
    val PY_QUIZ_BEST_ADVANCED = intPreferencesKey("py_quiz_best_advanced")
    val PY_LAST_OPENED_LESSON = stringPreferencesKey("py_last_opened_lesson")
    val PY_SAVED_PROGRAMS_JSON = stringPreferencesKey("py_saved_programs_json")
    val PY_PRACTICE_HISTORY_JSON = stringPreferencesKey("py_practice_history_json")
  }

  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val listType = Types.newParameterizedType(List::class.java, SavedProgramDto::class.java)
  private val savedProgramsAdapter = moshi.adapter<List<SavedProgramDto>>(listType)

  private val historyListType = Types.newParameterizedType(List::class.java, CppPracticeHistoryDto::class.java)
  private val cppPracticeHistoryAdapter = moshi.adapter<List<CppPracticeHistoryDto>>(historyListType)

  val progressFlow: Flow<CCourseProgress> = context.cCourseDataStore.data.map { prefs ->
    val savedJson = prefs[Keys.SAVED_PROGRAMS_JSON]
    val savedPrograms = if (savedJson.isNullOrBlank()) {
      emptyList()
    } else {
      runCatching {
        savedProgramsAdapter.fromJson(savedJson).orEmpty().map { dto ->
          CSavedProgram(
            id = dto.id,
            title = dto.title,
            code = dto.code,
            stdin = dto.stdin,
            savedAtMillis = dto.savedAtMillis,
            languageId = dto.languageId
          )
        }
      }.getOrDefault(emptyList())
    }

    CCourseProgress(
      completedLessonIds = prefs[Keys.COMPLETED_LESSONS].orEmpty(),
      completedProgramIds = prefs[Keys.COMPLETED_PROGRAMS].orEmpty(),
      answeredQuestionIds = prefs[Keys.ANSWERED_QUESTIONS].orEmpty(),
      correctQuestionIds = prefs[Keys.CORRECT_QUESTIONS].orEmpty(),
      finalTestBestScore = prefs[Keys.FINAL_TEST_BEST_SCORE] ?: 0,
      finalTestTotal = 10,
      savedPrograms = savedPrograms
    )
  }

  val cppProgressFlow: Flow<CppCourseProgress> = context.cCourseDataStore.data.map { prefs ->
    val savedPrograms = decodePrograms(prefs[Keys.CPP_SAVED_PROGRAMS_JSON]).map { dto ->
      CSavedProgram(
        id = dto.id,
        title = dto.title,
        code = dto.code,
        stdin = dto.stdin,
        savedAtMillis = dto.savedAtMillis,
        languageId = dto.languageId
      )
    }
    val practiceHistory = decodePracticeHistory(prefs[Keys.CPP_PRACTICE_HISTORY_JSON]).map { dto ->
      CppPracticeHistoryEntry(
        problemId = dto.problemId,
        problemTitle = dto.problemTitle,
        passedCount = dto.passedCount,
        totalCount = dto.totalCount,
        timestampMillis = dto.timestampMillis
      )
    }

    CppCourseProgress(
      completedLessonIds = prefs[Keys.CPP_COMPLETED_LESSONS].orEmpty(),
      completedProgramIds = prefs[Keys.CPP_COMPLETED_PROGRAMS].orEmpty(),
      solvedPracticeIds = prefs[Keys.CPP_SOLVED_PRACTICE].orEmpty(),
      answeredQuizIds = prefs[Keys.CPP_ANSWERED_QUIZZES].orEmpty(),
      correctQuizIds = prefs[Keys.CPP_CORRECT_QUIZZES].orEmpty(),
      beginnerQuizBest = prefs[Keys.CPP_QUIZ_BEST_BEGINNER] ?: 0,
      intermediateQuizBest = prefs[Keys.CPP_QUIZ_BEST_INTERMEDIATE] ?: 0,
      advancedQuizBest = prefs[Keys.CPP_QUIZ_BEST_ADVANCED] ?: 0,
      lastOpenedLessonId = prefs[Keys.CPP_LAST_OPENED_LESSON]?.ifBlank { null } ?: "cpp_b_01",
      savedPrograms = savedPrograms,
      practiceHistory = practiceHistory
    )
  }

  val pythonProgressFlow: Flow<PythonCourseProgress> = context.cCourseDataStore.data.map { prefs ->
    val savedPrograms = decodePrograms(prefs[Keys.PY_SAVED_PROGRAMS_JSON]).map { dto ->
      CSavedProgram(
        id = dto.id,
        title = dto.title,
        code = dto.code,
        stdin = dto.stdin,
        savedAtMillis = dto.savedAtMillis,
        languageId = dto.languageId
      )
    }
    val practiceHistory = decodePracticeHistory(prefs[Keys.PY_PRACTICE_HISTORY_JSON]).map { dto ->
      PythonPracticeHistoryEntry(
        problemId = dto.problemId,
        problemTitle = dto.problemTitle,
        passedCount = dto.passedCount,
        totalCount = dto.totalCount,
        timestampMillis = dto.timestampMillis
      )
    }

    PythonCourseProgress(
      completedLessonIds = prefs[Keys.PY_COMPLETED_LESSONS].orEmpty(),
      completedProgramIds = prefs[Keys.PY_COMPLETED_PROGRAMS].orEmpty(),
      completedProjectIds = prefs[Keys.PY_COMPLETED_PROJECTS].orEmpty(),
      solvedPracticeIds = prefs[Keys.PY_SOLVED_PRACTICE].orEmpty(),
      answeredQuizIds = prefs[Keys.PY_ANSWERED_QUIZZES].orEmpty(),
      correctQuizIds = prefs[Keys.PY_CORRECT_QUIZZES].orEmpty(),
      beginnerQuizBest = prefs[Keys.PY_QUIZ_BEST_BEGINNER] ?: 0,
      intermediateQuizBest = prefs[Keys.PY_QUIZ_BEST_INTERMEDIATE] ?: 0,
      advancedQuizBest = prefs[Keys.PY_QUIZ_BEST_ADVANCED] ?: 0,
      lastOpenedLessonId = prefs[Keys.PY_LAST_OPENED_LESSON]?.ifBlank { null } ?: "py_b_01",
      savedPrograms = savedPrograms,
      practiceHistory = practiceHistory
    )
  }

  // ---- C Course Persistence ----
  suspend fun toggleLessonCompleted(lessonId: String) {
    var completedNow = false
    context.cCourseDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_LESSONS].orEmpty().toMutableSet()
      completedNow = if (current.add(lessonId)) {
        true
      } else {
        current.remove(lessonId)
        false
      }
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

  suspend fun toggleProgramCompleted(programId: String) {
    context.cCourseDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_PROGRAMS].orEmpty().toMutableSet()
      if (!current.add(programId)) {
        current.remove(programId)
      }
      prefs[Keys.COMPLETED_PROGRAMS] = current
    }
  }

  suspend fun recordQuestionResult(questionId: String, isCorrect: Boolean) {
    context.cCourseDataStore.edit { prefs ->
      val answered = prefs[Keys.ANSWERED_QUESTIONS].orEmpty().toMutableSet()
      answered.add(questionId)
      prefs[Keys.ANSWERED_QUESTIONS] = answered

      val correct = prefs[Keys.CORRECT_QUESTIONS].orEmpty().toMutableSet()
      if (isCorrect) {
        correct.add(questionId)
      }
      prefs[Keys.CORRECT_QUESTIONS] = correct
    }
  }

  suspend fun updateFinalTestBestScore(score: Int) {
    context.cCourseDataStore.edit { prefs ->
      val existing = prefs[Keys.FINAL_TEST_BEST_SCORE] ?: 0
      if (score > existing) {
        prefs[Keys.FINAL_TEST_BEST_SCORE] = score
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
      prefs[Keys.SAVED_PROGRAMS_JSON] = savedProgramsAdapter.toJson(existing)
    }
  }

  suspend fun deleteSavedProgram(programId: String) {
    context.cCourseDataStore.edit { prefs ->
      val existing = decodePrograms(prefs[Keys.SAVED_PROGRAMS_JSON])
        .filterNot { it.id == programId }
      prefs[Keys.SAVED_PROGRAMS_JSON] = savedProgramsAdapter.toJson(existing)
    }
  }

  // ---- C++ Course Persistence ----
  suspend fun toggleCppLessonCompleted(lessonId: String) {
    var completedNow = false
    context.cCourseDataStore.edit { prefs ->
      val current = prefs[Keys.CPP_COMPLETED_LESSONS].orEmpty().toMutableSet()
      completedNow = if (current.add(lessonId)) {
        true
      } else {
        current.remove(lessonId)
        false
      }
      prefs[Keys.CPP_COMPLETED_LESSONS] = current
    }
    MasteryProgressTracker.setLessonCompleted(lessonId, completedNow)
  }

  suspend fun setLastOpenedCppLesson(lessonId: String) {
    context.cCourseDataStore.edit { prefs ->
      prefs[Keys.CPP_LAST_OPENED_LESSON] = lessonId
    }
  }

  suspend fun toggleCppProgramCompleted(programId: String) {
    context.cCourseDataStore.edit { prefs ->
      val current = prefs[Keys.CPP_COMPLETED_PROGRAMS].orEmpty().toMutableSet()
      if (!current.add(programId)) {
        current.remove(programId)
      }
      prefs[Keys.CPP_COMPLETED_PROGRAMS] = current
    }
  }

  suspend fun recordCppPracticeAttempt(entry: CppPracticeHistoryEntry) {
    context.cCourseDataStore.edit { prefs ->
      if (entry.totalCount > 0 && entry.passedCount == entry.totalCount) {
        val solved = prefs[Keys.CPP_SOLVED_PRACTICE].orEmpty().toMutableSet()
        solved.add(entry.problemId)
        prefs[Keys.CPP_SOLVED_PRACTICE] = solved
      }
      val existing = decodePracticeHistory(prefs[Keys.CPP_PRACTICE_HISTORY_JSON]).toMutableList()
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
      prefs[Keys.CPP_PRACTICE_HISTORY_JSON] = cppPracticeHistoryAdapter.toJson(existing.take(25))
    }
  }

  suspend fun recordCppQuizResult(questionId: String, isCorrect: Boolean) {
    context.cCourseDataStore.edit { prefs ->
      val answered = prefs[Keys.CPP_ANSWERED_QUIZZES].orEmpty().toMutableSet()
      answered.add(questionId)
      prefs[Keys.CPP_ANSWERED_QUIZZES] = answered

      val correct = prefs[Keys.CPP_CORRECT_QUIZZES].orEmpty().toMutableSet()
      if (isCorrect) {
        correct.add(questionId)
      }
      prefs[Keys.CPP_CORRECT_QUIZZES] = correct
    }
  }

  suspend fun updateCppQuizBestScore(level: CppLevel, score: Int) {
    context.cCourseDataStore.edit { prefs ->
      val key = when (level) {
        CppLevel.BEGINNER -> Keys.CPP_QUIZ_BEST_BEGINNER
        CppLevel.INTERMEDIATE -> Keys.CPP_QUIZ_BEST_INTERMEDIATE
        CppLevel.ADVANCED -> Keys.CPP_QUIZ_BEST_ADVANCED
      }
      val existing = prefs[key] ?: 0
      if (score > existing) {
        prefs[key] = score
      }
    }
  }

  suspend fun saveCppProgram(program: CSavedProgram) {
    context.cCourseDataStore.edit { prefs ->
      val existing = decodePrograms(prefs[Keys.CPP_SAVED_PROGRAMS_JSON]).toMutableList()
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
      prefs[Keys.CPP_SAVED_PROGRAMS_JSON] = savedProgramsAdapter.toJson(existing)
    }
  }

  suspend fun deleteCppSavedProgram(programId: String) {
    context.cCourseDataStore.edit { prefs ->
      val existing = decodePrograms(prefs[Keys.CPP_SAVED_PROGRAMS_JSON])
        .filterNot { it.id == programId }
      prefs[Keys.CPP_SAVED_PROGRAMS_JSON] = savedProgramsAdapter.toJson(existing)
    }
  }

  // ---- Python Course Persistence ----
  suspend fun togglePythonLessonCompleted(lessonId: String) {
    var completedNow = false
    context.cCourseDataStore.edit { prefs ->
      val current = prefs[Keys.PY_COMPLETED_LESSONS].orEmpty().toMutableSet()
      completedNow = if (current.add(lessonId)) {
        true
      } else {
        current.remove(lessonId)
        false
      }
      prefs[Keys.PY_COMPLETED_LESSONS] = current
    }
    MasteryProgressTracker.setLessonCompleted(lessonId, completedNow)
  }

  suspend fun setLastOpenedPythonLesson(lessonId: String) {
    context.cCourseDataStore.edit { prefs ->
      prefs[Keys.PY_LAST_OPENED_LESSON] = lessonId
    }
  }

  suspend fun togglePythonProgramCompleted(programId: String) {
    context.cCourseDataStore.edit { prefs ->
      val current = prefs[Keys.PY_COMPLETED_PROGRAMS].orEmpty().toMutableSet()
      if (!current.add(programId)) {
        current.remove(programId)
      }
      prefs[Keys.PY_COMPLETED_PROGRAMS] = current
    }
  }

  suspend fun togglePythonProjectCompleted(projectId: String) {
    context.cCourseDataStore.edit { prefs ->
      val current = prefs[Keys.PY_COMPLETED_PROJECTS].orEmpty().toMutableSet()
      if (!current.add(projectId)) {
        current.remove(projectId)
      }
      prefs[Keys.PY_COMPLETED_PROJECTS] = current
    }
  }

  suspend fun recordPythonPracticeAttempt(entry: PythonPracticeHistoryEntry) {
    context.cCourseDataStore.edit { prefs ->
      if (entry.totalCount > 0 && entry.passedCount == entry.totalCount) {
        val solved = prefs[Keys.PY_SOLVED_PRACTICE].orEmpty().toMutableSet()
        solved.add(entry.problemId)
        prefs[Keys.PY_SOLVED_PRACTICE] = solved
      }
      val existing = decodePracticeHistory(prefs[Keys.PY_PRACTICE_HISTORY_JSON]).toMutableList()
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
      prefs[Keys.PY_PRACTICE_HISTORY_JSON] = cppPracticeHistoryAdapter.toJson(existing.take(25))
    }
  }

  suspend fun recordPythonQuizResult(questionId: String, isCorrect: Boolean) {
    context.cCourseDataStore.edit { prefs ->
      val answered = prefs[Keys.PY_ANSWERED_QUIZZES].orEmpty().toMutableSet()
      answered.add(questionId)
      prefs[Keys.PY_ANSWERED_QUIZZES] = answered

      val correct = prefs[Keys.PY_CORRECT_QUIZZES].orEmpty().toMutableSet()
      if (isCorrect) {
        correct.add(questionId)
      }
      prefs[Keys.PY_CORRECT_QUIZZES] = correct
    }
  }

  suspend fun updatePythonQuizBestScore(level: PythonLevel, score: Int) {
    context.cCourseDataStore.edit { prefs ->
      val key = when (level) {
        PythonLevel.BEGINNER -> Keys.PY_QUIZ_BEST_BEGINNER
        PythonLevel.INTERMEDIATE -> Keys.PY_QUIZ_BEST_INTERMEDIATE
        PythonLevel.ADVANCED -> Keys.PY_QUIZ_BEST_ADVANCED
      }
      val existing = prefs[key] ?: 0
      if (score > existing) {
        prefs[key] = score
      }
    }
  }

  suspend fun savePythonProgram(program: CSavedProgram) {
    context.cCourseDataStore.edit { prefs ->
      val existing = decodePrograms(prefs[Keys.PY_SAVED_PROGRAMS_JSON]).toMutableList()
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
      prefs[Keys.PY_SAVED_PROGRAMS_JSON] = savedProgramsAdapter.toJson(existing)
    }
  }

  suspend fun deletePythonSavedProgram(programId: String) {
    context.cCourseDataStore.edit { prefs ->
      val existing = decodePrograms(prefs[Keys.PY_SAVED_PROGRAMS_JSON])
        .filterNot { it.id == programId }
      prefs[Keys.PY_SAVED_PROGRAMS_JSON] = savedProgramsAdapter.toJson(existing)
    }
  }

  private fun decodePrograms(json: String?): List<SavedProgramDto> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { savedProgramsAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }

  private fun decodePracticeHistory(json: String?): List<CppPracticeHistoryDto> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { cppPracticeHistoryAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }
}
