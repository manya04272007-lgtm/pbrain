package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.mcqdb.McqAnswerResult
import com.example.data.mcqdb.McqDifficulty
import com.example.data.mcqdb.McqQuestionWithOptions
import com.example.data.mcqdb.PbrainTechnicalMcqDatabase
import com.example.data.mcqdb.SubjectQuestionStats
import com.example.data.mcqdb.TechnicalMcqRepository
import com.example.data.mcqdb.TechnicalSubjectEntity
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TechnicalMcqFilterState(
  val subjectId: String? = null,
  val difficulty: McqDifficulty? = null,
  val bookmarkedOnly: Boolean = false,
  val searchQuery: String = ""
)

data class TechnicalMcqUiState(
  val isLoading: Boolean = true,
  val subjects: List<TechnicalSubjectEntity> = emptyList(),
  val subjectStatsById: Map<String, SubjectQuestionStats> = emptyMap(),
  val selectedSubjectId: String? = null,
  val selectedDifficulty: McqDifficulty? = null,
  val bookmarkedOnly: Boolean = false,
  val searchQuery: String = "",
  val questions: List<McqQuestionWithOptions> = emptyList(),
  val currentIndex: Int = 0,
  val selectedOptionIndex: Int? = null,
  val isAnswerSubmitted: Boolean = false,
  val lastAnswerResult: McqAnswerResult? = null,
  val sessionCorrectCount: Int = 0,
  val sessionAttemptedCount: Int = 0,
  val isSessionCompleted: Boolean = false,
  val showEditorDialog: Boolean = false,
  val editingQuestion: McqQuestionWithOptions? = null,
  val errorMessage: String? = null
) {
  val currentQuestion: McqQuestionWithOptions?
    get() = questions.getOrNull(currentIndex)

  val selectedSubject: TechnicalSubjectEntity?
    get() = subjects.firstOrNull { it.id == selectedSubjectId }

  val canSubmit: Boolean
    get() = currentQuestion != null && !isAnswerSubmitted && selectedOptionIndex != null

  val sessionAccuracyPercent: Int
    get() = if (sessionAttemptedCount == 0) {
      0
    } else {
      ((sessionCorrectCount.toFloat() / sessionAttemptedCount.toFloat()) * 100f).toInt().coerceIn(0, 100)
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class TechnicalMcqViewModel(
  private val repository: TechnicalMcqRepository
) : ViewModel() {

  private val filterState = MutableStateFlow(TechnicalMcqFilterState())

  private val _uiState = MutableStateFlow(TechnicalMcqUiState())
  val uiState: StateFlow<TechnicalMcqUiState> = _uiState.asStateFlow()

  private var initialSubjectApplied = false

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
    }

    viewModelScope.launch {
      combine(
        repository.allSubjects,
        repository.subjectStats
      ) { subjects, stats ->
        subjects to stats.associateBy { it.subjectId }
      }.collect { (subjects, statsMap) ->
        _uiState.update { state ->
          state.copy(
            subjects = subjects,
            subjectStatsById = statsMap
          )
        }
      }
    }

    viewModelScope.launch {
      filterState
        .flatMapLatest { filter ->
          repository.observeFilteredQuestions(
            subjectId = filter.subjectId,
            difficulty = filter.difficulty,
            bookmarkedOnly = filter.bookmarkedOnly,
            searchQuery = filter.searchQuery
          )
        }
        .collect { items ->
          _uiState.update { state ->
            val safeIndex = if (items.isEmpty()) 0 else state.currentIndex.coerceIn(0, items.lastIndex)
            state.copy(
              isLoading = false,
              questions = items,
              currentIndex = safeIndex
            )
          }
        }
    }
  }

  fun setInitialSubject(subjectId: String?) {
    if (!initialSubjectApplied) {
      initialSubjectApplied = true
      if (subjectId != null) {
        selectSubject(subjectId)
      }
    }
  }

  fun selectSubject(subjectId: String?) {
    filterState.update { it.copy(subjectId = subjectId) }
    _uiState.update {
      it.copy(
        selectedSubjectId = subjectId,
        currentIndex = 0,
        selectedOptionIndex = null,
        isAnswerSubmitted = false,
        lastAnswerResult = null,
        isSessionCompleted = false
      )
    }
  }

  fun selectDifficulty(difficulty: McqDifficulty?) {
    filterState.update { it.copy(difficulty = difficulty) }
    _uiState.update {
      it.copy(
        selectedDifficulty = difficulty,
        currentIndex = 0,
        selectedOptionIndex = null,
        isAnswerSubmitted = false,
        lastAnswerResult = null,
        isSessionCompleted = false
      )
    }
  }

  fun toggleBookmarkedOnly() {
    val next = !filterState.value.bookmarkedOnly
    filterState.update { it.copy(bookmarkedOnly = next) }
    _uiState.update {
      it.copy(
        bookmarkedOnly = next,
        currentIndex = 0,
        selectedOptionIndex = null,
        isAnswerSubmitted = false,
        lastAnswerResult = null,
        isSessionCompleted = false
      )
    }
  }

  fun onSearchQueryChanged(query: String) {
    filterState.update { it.copy(searchQuery = query) }
    _uiState.update {
      it.copy(
        searchQuery = query,
        currentIndex = 0,
        selectedOptionIndex = null,
        isAnswerSubmitted = false,
        lastAnswerResult = null,
        isSessionCompleted = false
      )
    }
  }

  fun clearAllFilters() {
    filterState.value = TechnicalMcqFilterState()
    _uiState.update {
      it.copy(
        selectedSubjectId = null,
        selectedDifficulty = null,
        bookmarkedOnly = false,
        searchQuery = "",
        currentIndex = 0,
        selectedOptionIndex = null,
        isAnswerSubmitted = false,
        lastAnswerResult = null,
        isSessionCompleted = false
      )
    }
  }

  fun selectOption(optionIndex: Int) {
    if (_uiState.value.isAnswerSubmitted) return
    _uiState.update { it.copy(selectedOptionIndex = optionIndex) }
  }

  fun submitAnswer() {
    val state = _uiState.value
    val item = state.currentQuestion ?: return
    val optionIdx = state.selectedOptionIndex ?: return
    if (state.isAnswerSubmitted) return

    viewModelScope.launch {
      val evaluation = repository.submitAndRecordAnswer(item, optionIdx)
      _uiState.update { current ->
        current.copy(
          isAnswerSubmitted = true,
          lastAnswerResult = evaluation,
          sessionAttemptedCount = current.sessionAttemptedCount + 1,
          sessionCorrectCount = if (evaluation.isCorrect) current.sessionCorrectCount + 1 else current.sessionCorrectCount
        )
      }
    }
  }

  fun nextQuestion() {
    val state = _uiState.value
    val total = state.questions.size
    if (total == 0) return

    if (state.currentIndex + 1 < total) {
      _uiState.update {
        it.copy(
          currentIndex = state.currentIndex + 1,
          selectedOptionIndex = null,
          isAnswerSubmitted = false,
          lastAnswerResult = null
        )
      }
    } else {
      _uiState.update { it.copy(isSessionCompleted = true) }
    }
  }

  fun previousQuestion() {
    val state = _uiState.value
    if (state.currentIndex > 0) {
      _uiState.update {
        it.copy(
          currentIndex = state.currentIndex - 1,
          selectedOptionIndex = null,
          isAnswerSubmitted = false,
          lastAnswerResult = null,
          isSessionCompleted = false
        )
      }
    }
  }

  fun resetSession() {
    _uiState.update {
      it.copy(
        currentIndex = 0,
        selectedOptionIndex = null,
        isAnswerSubmitted = false,
        lastAnswerResult = null,
        sessionCorrectCount = 0,
        sessionAttemptedCount = 0,
        isSessionCompleted = false
      )
    }
  }

  fun toggleBookmark(questionId: String, currentlyBookmarked: Boolean) {
    viewModelScope.launch {
      repository.toggleBookmark(questionId, !currentlyBookmarked)
    }
  }

  fun openCreateDialog() {
    _uiState.update {
      it.copy(
        showEditorDialog = true,
        editingQuestion = null,
        errorMessage = null
      )
    }
  }

  fun openEditDialog(question: McqQuestionWithOptions) {
    _uiState.update {
      it.copy(
        showEditorDialog = true,
        editingQuestion = question,
        errorMessage = null
      )
    }
  }

  fun dismissEditorDialog() {
    _uiState.update {
      it.copy(
        showEditorDialog = false,
        editingQuestion = null,
        errorMessage = null
      )
    }
  }

  fun saveQuestion(
    subjectId: String,
    prompt: String,
    codeSnippet: String?,
    options: List<String>,
    correctIndex: Int,
    explanation: String,
    difficulty: McqDifficulty
  ) {
    val editingId = _uiState.value.editingQuestion?.question?.id
    viewModelScope.launch {
      runCatching {
        if (editingId == null) {
          repository.addQuestion(
            subjectId = subjectId,
            prompt = prompt,
            codeSnippet = codeSnippet,
            options = options,
            correctIndex = correctIndex,
            explanation = explanation,
            difficulty = difficulty
          )
        } else {
          repository.updateQuestion(
            questionId = editingId,
            subjectId = subjectId,
            prompt = prompt,
            codeSnippet = codeSnippet,
            options = options,
            correctIndex = correctIndex,
            explanation = explanation,
            difficulty = difficulty
          )
        }
      }.onSuccess {
        _uiState.update {
          it.copy(
            showEditorDialog = false,
            editingQuestion = null,
            errorMessage = null
          )
        }
      }.onFailure { throwable ->
        _uiState.update {
          it.copy(errorMessage = throwable.message ?: "Unable to save question.")
        }
      }
    }
  }

  fun addSubject(name: String, categoryTag: String, description: String) {
    viewModelScope.launch {
      runCatching {
        repository.createSubject(name = name, categoryTag = categoryTag, description = description)
      }.onFailure { throwable ->
        _uiState.update {
          it.copy(errorMessage = throwable.message ?: "Unable to create subject.")
        }
      }
    }
  }

  fun deleteQuestion(questionId: String) {
    viewModelScope.launch {
      repository.deleteQuestion(questionId)
      _uiState.update {
        it.copy(
          selectedOptionIndex = null,
          isAnswerSubmitted = false,
          lastAnswerResult = null
        )
      }
    }
  }

  fun clearError() {
    _uiState.update { it.copy(errorMessage = null) }
  }

  companion object {
    fun factory(context: Context): ViewModelProvider.Factory {
      val appContext = context.applicationContext
      return object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          val db = PbrainTechnicalMcqDatabase.getInstance(appContext)
          val repo = TechnicalMcqRepository(db.technicalMcqDao())
          return TechnicalMcqViewModel(repo) as T
        }
      }
    }
  }
}
