package com.example.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.example.model.HtmlCssCourseProgress
import com.example.model.HtmlCssLevel
import com.example.model.HtmlCssSavedPage
import com.example.model.HtmlCssTech
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

data class SavedHtmlCssPageDto(
  val id: String,
  val title: String,
  val htmlCode: String,
  val cssCode: String,
  val savedAtMillis: Long
)

class HtmlCssProgressDataStore(private val context: Context) {

  private object Keys {
    val COMPLETED_LESSONS = stringSetPreferencesKey("html_css_completed_lessons")
    val BOOKMARKED_LESSONS = stringSetPreferencesKey("html_css_bookmarked_lessons")
    val COMPLETED_PROGRAMS = stringSetPreferencesKey("html_css_completed_programs")
    val COMPLETED_PROJECTS = stringSetPreferencesKey("html_css_completed_projects")
    val COMPLETED_PRACTICE = stringSetPreferencesKey("html_css_completed_practice")
    val COMPLETED_DAILY = stringSetPreferencesKey("html_css_completed_daily")
    val ANSWERED_QUIZZES = stringSetPreferencesKey("html_css_answered_quizzes")
    val CORRECT_QUIZZES = stringSetPreferencesKey("html_css_correct_quizzes")
    val WRONG_QUIZZES = stringSetPreferencesKey("html_css_wrong_quizzes")
    val HTML_QUIZ_BEST_B = intPreferencesKey("html_css_html_quiz_best_b")
    val HTML_QUIZ_BEST_I = intPreferencesKey("html_css_html_quiz_best_i")
    val HTML_QUIZ_BEST_A = intPreferencesKey("html_css_html_quiz_best_a")
    val CSS_QUIZ_BEST_B = intPreferencesKey("html_css_css_quiz_best_b")
    val CSS_QUIZ_BEST_I = intPreferencesKey("html_css_css_quiz_best_i")
    val CSS_QUIZ_BEST_A = intPreferencesKey("html_css_css_quiz_best_a")
    val LAST_OPENED_LESSON = stringPreferencesKey("html_css_last_opened_lesson")
    val SAVED_PAGES_JSON = stringPreferencesKey("html_css_saved_pages_json")
  }

  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val savedListType = Types.newParameterizedType(List::class.java, SavedHtmlCssPageDto::class.java)
  private val savedPagesAdapter = moshi.adapter<List<SavedHtmlCssPageDto>>(savedListType)

  val progressFlow: Flow<HtmlCssCourseProgress> = context.cCourseDataStore.data.map { prefs ->
    val pages = decodePages(prefs[Keys.SAVED_PAGES_JSON]).map { dto ->
      HtmlCssSavedPage(
        id = dto.id,
        title = dto.title,
        htmlCode = dto.htmlCode,
        cssCode = dto.cssCode,
        savedAtMillis = dto.savedAtMillis
      )
    }
    HtmlCssCourseProgress(
      completedLessonIds = prefs[Keys.COMPLETED_LESSONS].orEmpty(),
      bookmarkedLessonIds = prefs[Keys.BOOKMARKED_LESSONS].orEmpty(),
      completedProgramIds = prefs[Keys.COMPLETED_PROGRAMS].orEmpty(),
      completedProjectIds = prefs[Keys.COMPLETED_PROJECTS].orEmpty(),
      completedPracticeIds = prefs[Keys.COMPLETED_PRACTICE].orEmpty(),
      completedDailyChallengeIds = prefs[Keys.COMPLETED_DAILY].orEmpty(),
      answeredQuizIds = prefs[Keys.ANSWERED_QUIZZES].orEmpty(),
      correctQuizIds = prefs[Keys.CORRECT_QUIZZES].orEmpty(),
      wrongQuizIds = prefs[Keys.WRONG_QUIZZES].orEmpty(),
      htmlBeginnerQuizBest = prefs[Keys.HTML_QUIZ_BEST_B] ?: 0,
      htmlIntermediateQuizBest = prefs[Keys.HTML_QUIZ_BEST_I] ?: 0,
      htmlAdvancedQuizBest = prefs[Keys.HTML_QUIZ_BEST_A] ?: 0,
      cssBeginnerQuizBest = prefs[Keys.CSS_QUIZ_BEST_B] ?: 0,
      cssIntermediateQuizBest = prefs[Keys.CSS_QUIZ_BEST_I] ?: 0,
      cssAdvancedQuizBest = prefs[Keys.CSS_QUIZ_BEST_A] ?: 0,
      lastOpenedLessonId = prefs[Keys.LAST_OPENED_LESSON] ?: "html_b_01",
      savedPages = pages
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

  suspend fun markPracticeCompleted(exerciseId: String, isDaily: Boolean) {
    context.cCourseDataStore.edit { prefs ->
      val current = prefs[Keys.COMPLETED_PRACTICE].orEmpty().toMutableSet()
      current.add(exerciseId)
      prefs[Keys.COMPLETED_PRACTICE] = current
      if (isDaily) {
        val daily = prefs[Keys.COMPLETED_DAILY].orEmpty().toMutableSet()
        daily.add(exerciseId)
        prefs[Keys.COMPLETED_DAILY] = daily
      }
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

  suspend fun updateQuizBestScore(tech: HtmlCssTech, level: HtmlCssLevel, score: Int) {
    context.cCourseDataStore.edit { prefs ->
      val key = when (tech) {
        HtmlCssTech.HTML -> when (level) {
          HtmlCssLevel.BEGINNER -> Keys.HTML_QUIZ_BEST_B
          HtmlCssLevel.INTERMEDIATE -> Keys.HTML_QUIZ_BEST_I
          HtmlCssLevel.ADVANCED -> Keys.HTML_QUIZ_BEST_A
        }
        HtmlCssTech.CSS -> when (level) {
          HtmlCssLevel.BEGINNER -> Keys.CSS_QUIZ_BEST_B
          HtmlCssLevel.INTERMEDIATE -> Keys.CSS_QUIZ_BEST_I
          HtmlCssLevel.ADVANCED -> Keys.CSS_QUIZ_BEST_A
        }
      }
      val existing = prefs[key] ?: 0
      if (score > existing) {
        prefs[key] = score
      }
    }
  }

  suspend fun savePage(page: HtmlCssSavedPage) {
    context.cCourseDataStore.edit { prefs ->
      val existing = decodePages(prefs[Keys.SAVED_PAGES_JSON]).toMutableList()
      existing.removeAll { it.id == page.id || it.title.equals(page.title, ignoreCase = true) }
      existing.add(
        0,
        SavedHtmlCssPageDto(
          id = page.id,
          title = page.title,
          htmlCode = page.htmlCode,
          cssCode = page.cssCode,
          savedAtMillis = page.savedAtMillis
        )
      )
      prefs[Keys.SAVED_PAGES_JSON] = savedPagesAdapter.toJson(existing.take(40))
    }
  }

  suspend fun deleteSavedPage(pageId: String) {
    context.cCourseDataStore.edit { prefs ->
      val existing = decodePages(prefs[Keys.SAVED_PAGES_JSON]).filterNot { it.id == pageId }
      prefs[Keys.SAVED_PAGES_JSON] = savedPagesAdapter.toJson(existing)
    }
  }

  private fun decodePages(json: String?): List<SavedHtmlCssPageDto> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching { savedPagesAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyList())
  }
}
