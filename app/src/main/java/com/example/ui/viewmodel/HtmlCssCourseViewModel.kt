package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.CssInterviewData
import com.example.data.CssLessonsPart1Data
import com.example.data.CssLessonsPart2Data
import com.example.data.CssLessonsPart3Data
import com.example.data.CssQuizData
import com.example.data.HtmlCssCodeEngine
import com.example.data.HtmlCssMiniProjectsData
import com.example.data.HtmlCssOverviewData
import com.example.data.HtmlCssPracticeData
import com.example.data.HtmlCssProgramsPart1Data
import com.example.data.HtmlCssProgramsPart2Data
import com.example.data.HtmlCssProgramsPart3Data
import com.example.data.HtmlCssProgressDataStore
import com.example.data.HtmlInterviewData
import com.example.data.HtmlLessonsPart1Data
import com.example.data.HtmlLessonsPart2Data
import com.example.data.HtmlLessonsPart3Data
import com.example.data.HtmlQuizData
import com.example.model.HtmlCssCourseProgress
import com.example.model.HtmlCssCourseTab
import com.example.model.HtmlCssEditorUiState
import com.example.model.HtmlCssInterviewCategory
import com.example.model.HtmlCssInterviewQuestion
import com.example.model.HtmlCssLesson
import com.example.model.HtmlCssLevel
import com.example.model.HtmlCssMiniProject
import com.example.model.HtmlCssOverviewInfo
import com.example.model.HtmlCssPracticalProgram
import com.example.model.HtmlCssPracticeEvaluation
import com.example.model.HtmlCssPracticeExercise
import com.example.model.HtmlCssPracticeType
import com.example.model.HtmlCssPreviewViewport
import com.example.model.HtmlCssProgramCategory
import com.example.model.HtmlCssQuizQuestion
import com.example.model.HtmlCssSavedPage
import com.example.model.HtmlCssTech
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class HtmlCssQuizSessionState(
  val tech: HtmlCssTech = HtmlCssTech.HTML,
  val level: HtmlCssLevel = HtmlCssLevel.BEGINNER,
  val retryWrongOnly: Boolean = false,
  val retryQuestionIds: List<String> = emptyList(),
  val currentIndex: Int = 0,
  val selectedOptionIndex: Int? = null,
  val isSubmitted: Boolean = false,
  val sessionCorrectCount: Int = 0,
  val sessionWrongIds: List<String> = emptyList(),
  val isFinished: Boolean = false
)

data class HtmlCssCourseUiState(
  val activeTab: HtmlCssCourseTab = HtmlCssCourseTab.HOME,
  val selectedLessonTech: HtmlCssTech = HtmlCssTech.HTML,
  val selectedLessonLevel: HtmlCssLevel? = null,
  val bookmarkedOnly: Boolean = false,
  val lessonSearchQuery: String = "",
  val selectedLessonId: String = "html_b_01",
  val selectedProgramTechFilter: HtmlCssTech? = null,
  val selectedProgramCategory: HtmlCssProgramCategory? = null,
  val programSearchQuery: String = "",
  val selectedProgramId: String? = null,
  val selectedProjectId: String? = null,
  val selectedPracticeType: HtmlCssPracticeType? = null,
  val selectedPracticeId: String = "hc_pr_01",
  val practiceHtmlInput: String = "",
  val practiceCssInput: String = "",
  val practiceEvaluation: HtmlCssPracticeEvaluation? = null,
  val practiceShowHint: Boolean = false,
  val practiceShowSolution: Boolean = false,
  val quizSession: HtmlCssQuizSessionState = HtmlCssQuizSessionState(),
  val selectedInterviewTech: HtmlCssTech? = null,
  val selectedInterviewCategory: HtmlCssInterviewCategory? = null,
  val interviewSearchQuery: String = "",
  val expandedInterviewIds: Set<String> = emptySet(),
  val editorState: HtmlCssEditorUiState = HtmlCssEditorUiState(
    renderedDocument = HtmlCssCodeEngine.buildCombinedDocument(
      HtmlCssEditorUiState.DEFAULT_HTML,
      HtmlCssEditorUiState.DEFAULT_CSS,
      HtmlCssPreviewViewport.MOBILE
    ),
    diagnostics = HtmlCssCodeEngine.validateHtmlAndCss(
      HtmlCssEditorUiState.DEFAULT_HTML,
      HtmlCssEditorUiState.DEFAULT_CSS
    )
  ),
  val progress: HtmlCssCourseProgress = HtmlCssCourseProgress()
)

class HtmlCssCourseViewModel(application: Application) : AndroidViewModel(application) {

  private val progressDataStore = HtmlCssProgressDataStore(application.applicationContext)

  val overviewInfo: HtmlCssOverviewInfo = HtmlCssOverviewData.info

  val htmlLessons: List<HtmlCssLesson> =
    HtmlLessonsPart1Data.lessons + HtmlLessonsPart2Data.lessons + HtmlLessonsPart3Data.lessons

  val cssLessons: List<HtmlCssLesson> =
    CssLessonsPart1Data.lessons + CssLessonsPart2Data.lessons + CssLessonsPart3Data.lessons

  val allLessons: List<HtmlCssLesson> = htmlLessons + cssLessons

  val allPrograms: List<HtmlCssPracticalProgram> =
    HtmlCssProgramsPart1Data.programs + HtmlCssProgramsPart2Data.programs + HtmlCssProgramsPart3Data.programs

  val miniProjects: List<HtmlCssMiniProject> = HtmlCssMiniProjectsData.projects

  val practiceExercises: List<HtmlCssPracticeExercise> = HtmlCssPracticeData.exercises

  val allQuizQuestions: List<HtmlCssQuizQuestion> = HtmlQuizData.questions + CssQuizData.questions

  val allInterviewQuestions: List<HtmlCssInterviewQuestion> =
    HtmlInterviewData.questions + CssInterviewData.questions

  private val _uiState = MutableStateFlow(HtmlCssCourseUiState())
  val uiState: StateFlow<HtmlCssCourseUiState> = _uiState.asStateFlow()

  private var resetHtmlTemplate: String = HtmlCssEditorUiState.DEFAULT_HTML
  private var resetCssTemplate: String = HtmlCssEditorUiState.DEFAULT_CSS

  init {
    val firstEx = practiceExercises.first()
    _uiState.update {
      it.copy(
        selectedPracticeId = firstEx.id,
        practiceHtmlInput = firstEx.starterHtml,
        practiceCssInput = firstEx.starterCss
      )
    }
    viewModelScope.launch {
      progressDataStore.progressFlow.collect { savedProgress ->
        _uiState.update { it.copy(progress = savedProgress) }
      }
    }
  }

  fun selectTab(tab: HtmlCssCourseTab) {
    _uiState.update { it.copy(activeTab = tab) }
  }

  // --- Syllabus & Lessons ---
  fun selectLessonTech(tech: HtmlCssTech) {
    val matching = allLessons.filter { it.tech == tech }
    _uiState.update { state ->
      val keepCurrent = matching.any { it.id == state.selectedLessonId }
      state.copy(
        selectedLessonTech = tech,
        selectedLessonId = if (keepCurrent) state.selectedLessonId else matching.first().id
      )
    }
  }

  fun selectLessonLevel(level: HtmlCssLevel?) {
    _uiState.update { it.copy(selectedLessonLevel = level) }
  }

  fun toggleBookmarkedFilter() {
    _uiState.update { it.copy(bookmarkedOnly = !it.bookmarkedOnly) }
  }

  fun onLessonSearchQueryChange(query: String) {
    _uiState.update { it.copy(lessonSearchQuery = query) }
  }

  fun openLesson(lessonId: String) {
    val lesson = allLessons.find { it.id == lessonId } ?: return
    _uiState.update {
      it.copy(
        activeTab = HtmlCssCourseTab.LESSONS,
        selectedLessonTech = lesson.tech,
        selectedLessonLevel = null,
        bookmarkedOnly = false,
        lessonSearchQuery = "",
        selectedLessonId = lessonId
      )
    }
    viewModelScope.launch { progressDataStore.setLastOpenedLesson(lessonId) }
  }

  fun resumeLastLesson() {
    val target = allLessons.find { it.id == _uiState.value.progress.lastOpenedLessonId } ?: allLessons.first()
    openLesson(target.id)
  }

  fun openLevelFromHome(tech: HtmlCssTech, level: HtmlCssLevel) {
    val first = allLessons.firstOrNull { it.tech == tech && it.level == level } ?: allLessons.first()
    _uiState.update {
      it.copy(
        activeTab = HtmlCssCourseTab.LESSONS,
        selectedLessonTech = tech,
        selectedLessonLevel = level,
        selectedLessonId = first.id
      )
    }
    viewModelScope.launch { progressDataStore.setLastOpenedLesson(first.id) }
  }

  fun toggleLessonCompleted(lessonId: String) {
    viewModelScope.launch { progressDataStore.toggleLessonCompleted(lessonId) }
  }

  fun toggleLessonBookmarked(lessonId: String) {
    viewModelScope.launch { progressDataStore.toggleLessonBookmarked(lessonId) }
  }

  fun openAdjacentLesson(delta: Int) {
    val state = _uiState.value
    val techList = allLessons.filter { it.tech == state.selectedLessonTech }
    val idx = techList.indexOfFirst { it.id == state.selectedLessonId }
    if (idx != -1) {
      val nextIdx = (idx + delta).coerceIn(0, techList.lastIndex)
      openLesson(techList[nextIdx].id)
    }
  }

  fun filteredLessons(): List<HtmlCssLesson> {
    val s = _uiState.value
    val q = s.lessonSearchQuery.trim().lowercase()
    return allLessons.filter { lesson ->
      val techOk = if (q.isNotEmpty()) true else lesson.tech == s.selectedLessonTech
      val levelOk = s.selectedLessonLevel == null || lesson.level == s.selectedLessonLevel
      val bookmarkOk = !s.bookmarkedOnly || s.progress.bookmarkedLessonIds.contains(lesson.id)
      val queryOk = q.isEmpty() ||
        lesson.topicName.lowercase().contains(q) ||
        lesson.introduction.lowercase().contains(q) ||
        lesson.definition.lowercase().contains(q) ||
        lesson.sectionTag.lowercase().contains(q)
      techOk && levelOk && bookmarkOk && queryOk
    }
  }

  // --- Practical Programs ---
  fun selectProgramTechFilter(tech: HtmlCssTech?) {
    _uiState.update { it.copy(selectedProgramTechFilter = tech) }
  }

  fun selectProgramCategory(category: HtmlCssProgramCategory?) {
    _uiState.update { it.copy(selectedProgramCategory = category) }
  }

  fun onProgramSearchChange(query: String) {
    _uiState.update { it.copy(programSearchQuery = query) }
  }

  fun selectProgram(programId: String?) {
    _uiState.update { it.copy(selectedProgramId = programId) }
  }

  fun toggleProgramCompleted(programId: String) {
    viewModelScope.launch { progressDataStore.toggleProgramCompleted(programId) }
  }

  fun filteredPrograms(): List<HtmlCssPracticalProgram> {
    val s = _uiState.value
    val q = s.programSearchQuery.trim().lowercase()
    return allPrograms.filter { p ->
      val techOk = s.selectedProgramTechFilter == null || p.techFocus == s.selectedProgramTechFilter
      val catOk = s.selectedProgramCategory == null || p.category == s.selectedProgramCategory
      val qOk = q.isEmpty() ||
        p.title.lowercase().contains(q) ||
        p.aim.lowercase().contains(q) ||
        p.category.label.lowercase().contains(q)
      techOk && catOk && qOk
    }
  }

  // --- Full Website Mini Projects ---
  fun selectProject(projectId: String?) {
    _uiState.update { it.copy(selectedProjectId = projectId) }
  }

  fun toggleProjectCompleted(projectId: String) {
    viewModelScope.launch { progressDataStore.toggleProjectCompleted(projectId) }
  }

  // --- Practice & Daily Challenges ---
  fun selectPracticeType(type: HtmlCssPracticeType?) {
    val list = if (type == null) practiceExercises else practiceExercises.filter { it.type == type }
    val first = list.firstOrNull()
    _uiState.update { state ->
      val keep = list.any { it.id == state.selectedPracticeId }
      if (keep || first == null) {
        state.copy(selectedPracticeType = type)
      } else {
        state.copy(
          selectedPracticeType = type,
          selectedPracticeId = first.id,
          practiceHtmlInput = first.starterHtml,
          practiceCssInput = first.starterCss,
          practiceEvaluation = null,
          practiceShowHint = false,
          practiceShowSolution = false
        )
      }
    }
  }

  fun selectPracticeExercise(exerciseId: String) {
    val ex = practiceExercises.find { it.id == exerciseId } ?: return
    _uiState.update {
      it.copy(
        selectedPracticeId = ex.id,
        practiceHtmlInput = ex.starterHtml,
        practiceCssInput = ex.starterCss,
        practiceEvaluation = null,
        practiceShowHint = false,
        practiceShowSolution = false
      )
    }
  }

  fun updatePracticeHtml(code: String) {
    _uiState.update { it.copy(practiceHtmlInput = code, practiceEvaluation = null) }
  }

  fun updatePracticeCss(code: String) {
    _uiState.update { it.copy(practiceCssInput = code, practiceEvaluation = null) }
  }

  fun togglePracticeHint() {
    _uiState.update { it.copy(practiceShowHint = !it.practiceShowHint) }
  }

  fun togglePracticeSolution() {
    _uiState.update { it.copy(practiceShowSolution = !it.practiceShowSolution) }
  }

  fun resetPracticeExercise() {
    val ex = practiceExercises.find { it.id == _uiState.value.selectedPracticeId } ?: return
    _uiState.update {
      it.copy(
        practiceHtmlInput = ex.starterHtml,
        practiceCssInput = ex.starterCss,
        practiceEvaluation = null
      )
    }
  }

  fun evaluateActivePractice() {
    val s = _uiState.value
    val ex = practiceExercises.find { it.id == s.selectedPracticeId } ?: return
    val result = HtmlCssCodeEngine.evaluatePracticeAttempt(ex, s.practiceHtmlInput, s.practiceCssInput)
    _uiState.update { it.copy(practiceEvaluation = result) }
    if (result.passed) {
      viewModelScope.launch {
        progressDataStore.markPracticeCompleted(ex.id, ex.type == HtmlCssPracticeType.DAILY_CHALLENGE)
      }
    }
  }

  // --- Quizzes (210 MCQs with Retry Wrong Mode) ---
  fun startQuizSession(tech: HtmlCssTech, level: HtmlCssLevel) {
    _uiState.update {
      it.copy(
        quizSession = HtmlCssQuizSessionState(
          tech = tech,
          level = level,
          retryWrongOnly = false
        )
      )
    }
  }

  fun startRetryWrongQuizSession() {
    val session = _uiState.value.quizSession
    val pool = session.sessionWrongIds.ifEmpty {
      _uiState.value.progress.wrongQuizIds.toList()
    }
    if (pool.isEmpty()) return
    _uiState.update {
      it.copy(
        quizSession = HtmlCssQuizSessionState(
          tech = session.tech,
          level = session.level,
          retryWrongOnly = true,
          retryQuestionIds = pool
        )
      )
    }
  }

  fun activeQuizQuestions(): List<HtmlCssQuizQuestion> {
    val qs = _uiState.value.quizSession
    return if (qs.retryWrongOnly && qs.retryQuestionIds.isNotEmpty()) {
      val set = qs.retryQuestionIds.toSet()
      allQuizQuestions.filter { set.contains(it.id) }
    } else {
      allQuizQuestions.filter { it.tech == qs.tech && it.level == qs.level }
    }
  }

  fun selectQuizOption(index: Int) {
    if (_uiState.value.quizSession.isSubmitted) return
    _uiState.update { it.copy(quizSession = it.quizSession.copy(selectedOptionIndex = index)) }
  }

  fun submitQuizAnswer() {
    val session = _uiState.value.quizSession
    if (session.isSubmitted || session.selectedOptionIndex == null) return
    val questions = activeQuizQuestions()
    val current = questions.getOrNull(session.currentIndex) ?: return
    val isCorrect = session.selectedOptionIndex == current.correctIndex

    val updatedCorrect = if (isCorrect) session.sessionCorrectCount + 1 else session.sessionCorrectCount
    val updatedWrongIds = if (isCorrect) session.sessionWrongIds else (session.sessionWrongIds + current.id).distinct()

    _uiState.update {
      it.copy(
        quizSession = session.copy(
          isSubmitted = true,
          sessionCorrectCount = updatedCorrect,
          sessionWrongIds = updatedWrongIds
        )
      )
    }
    viewModelScope.launch { progressDataStore.recordQuizResult(current.id, isCorrect) }
  }

  fun nextQuizQuestion() {
    val session = _uiState.value.quizSession
    val questions = activeQuizQuestions()
    if (session.currentIndex + 1 < questions.size) {
      _uiState.update {
        it.copy(
          quizSession = session.copy(
            currentIndex = session.currentIndex + 1,
            selectedOptionIndex = null,
            isSubmitted = false
          )
        )
      }
    } else {
      _uiState.update { it.copy(quizSession = session.copy(isFinished = true)) }
      if (!session.retryWrongOnly) {
        viewModelScope.launch {
          progressDataStore.updateQuizBestScore(session.tech, session.level, session.sessionCorrectCount)
        }
      }
    }
  }

  fun restartQuizSession() {
    val qs = _uiState.value.quizSession
    if (qs.retryWrongOnly && qs.sessionWrongIds.isNotEmpty()) {
      startRetryWrongQuizSession()
    } else {
      startQuizSession(qs.tech, qs.level)
    }
  }

  // --- Interview Q&A ---
  fun selectInterviewTech(tech: HtmlCssTech?) {
    _uiState.update { it.copy(selectedInterviewTech = tech) }
  }

  fun selectInterviewCategory(cat: HtmlCssInterviewCategory?) {
    _uiState.update { it.copy(selectedInterviewCategory = cat) }
  }

  fun onInterviewSearchChange(query: String) {
    _uiState.update { it.copy(interviewSearchQuery = query) }
  }

  fun toggleInterviewExpanded(id: String) {
    _uiState.update { state ->
      val next = if (state.expandedInterviewIds.contains(id)) {
        state.expandedInterviewIds - id
      } else {
        state.expandedInterviewIds + id
      }
      state.copy(expandedInterviewIds = next)
    }
  }

  fun filteredInterviewQuestions(): List<HtmlCssInterviewQuestion> {
    val s = _uiState.value
    val q = s.interviewSearchQuery.trim().lowercase()
    return allInterviewQuestions.filter { item ->
      val techOk = s.selectedInterviewTech == null || item.tech == s.selectedInterviewTech
      val catOk = s.selectedInterviewCategory == null || item.category == s.selectedInterviewCategory
      val qOk = q.isEmpty() ||
        item.question.lowercase().contains(q) ||
        item.answer.lowercase().contains(q)
      techOk && catOk && qOk
    }
  }

  // --- Real HTML & CSS Live Editor ---
  fun selectEditorCodeTab(tab: HtmlCssTech) {
    _uiState.update { it.copy(editorState = it.editorState.copy(activeCodeTab = tab)) }
  }

  fun updateEditorHtml(code: String) {
    _uiState.update {
      it.copy(editorState = it.editorState.copy(htmlCode = code, statusMessage = null))
    }
  }

  fun updateEditorCss(code: String) {
    _uiState.update {
      it.copy(editorState = it.editorState.copy(cssCode = code, statusMessage = null))
    }
  }

  fun runLivePreview() {
    val ed = _uiState.value.editorState
    val diagnostics = HtmlCssCodeEngine.validateHtmlAndCss(ed.htmlCode, ed.cssCode)
    val combinedDoc = HtmlCssCodeEngine.buildCombinedDocument(ed.htmlCode, ed.cssCode, ed.viewportMode)
    val errorCount = diagnostics.count { it.severity == com.example.model.HtmlCssDiagnosticSeverity.ERROR }
    val warnCount = diagnostics.count { it.severity == com.example.model.HtmlCssDiagnosticSeverity.WARNING }
    val msg = when {
      errorCount > 0 -> "Rendered with $errorCount HTML/CSS syntax error(s) — check diagnostics."
      warnCount > 0 -> "Live preview updated ($warnCount warning note(s))."
      else -> "Live preview rendered cleanly (${ed.viewportMode.label} viewport)."
    }
    _uiState.update {
      it.copy(
        editorState = ed.copy(
          renderedDocument = combinedDoc,
          diagnostics = diagnostics,
          runVersion = ed.runVersion + 1,
          statusMessage = msg
        )
      )
    }
  }

  fun setPreviewViewport(mode: HtmlCssPreviewViewport) {
    val ed = _uiState.value.editorState
    val combinedDoc = HtmlCssCodeEngine.buildCombinedDocument(ed.htmlCode, ed.cssCode, mode)
    _uiState.update {
      it.copy(
        editorState = ed.copy(
          viewportMode = mode,
          renderedDocument = combinedDoc,
          runVersion = ed.runVersion + 1,
          statusMessage = "Switched preview viewport to ${mode.label}."
        )
      )
    }
  }

  fun toggleFullScreenPreview(fullScreen: Boolean) {
    _uiState.update {
      it.copy(editorState = it.editorState.copy(isFullScreenPreview = fullScreen))
    }
  }

  fun openInLiveEditor(title: String, html: String, css: String) {
    resetHtmlTemplate = html
    resetCssTemplate = css
    val diagnostics = HtmlCssCodeEngine.validateHtmlAndCss(html, css)
    val ed = _uiState.value.editorState
    val combined = HtmlCssCodeEngine.buildCombinedDocument(html, css, ed.viewportMode)
    _uiState.update {
      it.copy(
        activeTab = HtmlCssCourseTab.EDITOR,
        editorState = ed.copy(
          selectedTitle = title,
          htmlCode = html,
          cssCode = css,
          renderedDocument = combined,
          diagnostics = diagnostics,
          runVersion = ed.runVersion + 1,
          statusMessage = "Loaded '$title' into Live Preview Studio."
        )
      )
    }
  }

  fun clearEditorCode() {
    val ed = _uiState.value.editorState
    val blankHtml = "<!DOCTYPE html>\n<html lang=\"en\">\n<body>\n  <h1>New Page</h1>\n</body>\n</html>"
    val blankCss = "body { font-family: system-ui, sans-serif; padding: 16px; }"
    _uiState.update {
      it.copy(
        editorState = ed.copy(
          htmlCode = blankHtml,
          cssCode = blankCss,
          diagnostics = HtmlCssCodeEngine.validateHtmlAndCss(blankHtml, blankCss),
          renderedDocument = HtmlCssCodeEngine.buildCombinedDocument(blankHtml, blankCss, ed.viewportMode),
          runVersion = ed.runVersion + 1,
          statusMessage = "Cleared editor to fresh minimal HTML5 starter."
        )
      )
    }
  }

  fun resetEditorCode() {
    val ed = _uiState.value.editorState
    val diagnostics = HtmlCssCodeEngine.validateHtmlAndCss(resetHtmlTemplate, resetCssTemplate)
    _uiState.update {
      it.copy(
        editorState = ed.copy(
          htmlCode = resetHtmlTemplate,
          cssCode = resetCssTemplate,
          diagnostics = diagnostics,
          renderedDocument = HtmlCssCodeEngine.buildCombinedDocument(resetHtmlTemplate, resetCssTemplate, ed.viewportMode),
          runVersion = ed.runVersion + 1,
          statusMessage = "Reset code back to '${ed.selectedTitle}'."
        )
      )
    }
  }

  fun saveCurrentPage(title: String) {
    val cleanTitle = title.trim().ifBlank { "My Webpage" }
    val ed = _uiState.value.editorState
    val page = HtmlCssSavedPage(
      id = "hc_saved_${System.currentTimeMillis()}",
      title = cleanTitle,
      htmlCode = ed.htmlCode,
      cssCode = ed.cssCode,
      savedAtMillis = System.currentTimeMillis()
    )
    viewModelScope.launch { progressDataStore.savePage(page) }
    _uiState.update {
      it.copy(editorState = ed.copy(selectedTitle = cleanTitle, statusMessage = "Saved '$cleanTitle' locally."))
    }
  }

  fun loadSavedPage(page: HtmlCssSavedPage) {
    openInLiveEditor(page.title, page.htmlCode, page.cssCode)
  }

  fun deleteSavedPage(pageId: String) {
    viewModelScope.launch { progressDataStore.deleteSavedPage(pageId) }
  }

  // --- Progress Stats Helpers ---
  fun completedLessonsCount(tech: HtmlCssTech): Int {
    val completed = _uiState.value.progress.completedLessonIds
    return allLessons.count { it.tech == tech && completed.contains(it.id) }
  }

  fun completedLessonsCountForLevel(tech: HtmlCssTech, level: HtmlCssLevel): Int {
    val completed = _uiState.value.progress.completedLessonIds
    return allLessons.count { it.tech == tech && it.level == level && completed.contains(it.id) }
  }

  fun totalLessonsForLevel(tech: HtmlCssTech, level: HtmlCssLevel): Int =
    allLessons.count { it.tech == tech && it.level == level }

  fun remainingLessonsCount(): Int =
    (allLessons.size - _uiState.value.progress.completedLessonIds.size).coerceAtLeast(0)

  fun overallCompletionPercent(): Int {
    val p = _uiState.value.progress
    val totalItems = allLessons.size + allPrograms.size + miniProjects.size + practiceExercises.size + allQuizQuestions.size
    val doneItems = p.completedLessonIds.size + p.completedProgramIds.size + p.completedProjectIds.size + p.completedPracticeIds.size + p.correctQuizIds.size
    return if (totalItems == 0) 0 else ((doneItems * 100f) / totalItems).toInt().coerceIn(0, 100)
  }
}
