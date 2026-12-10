package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.quizdb.PbrainQuizDatabase
import com.example.data.quizdb.QuizAnswerEvaluation
import com.example.data.quizdb.QuizFormat
import com.example.data.quizdb.QuizQuestionWithOptions
import com.example.data.quizdb.QuizRepository
import com.example.model.QuizMode
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class QuizEngineUiState(
  val isLoading: Boolean = true,
  val selectedMode: QuizMode = QuizMode.PROGRAMMING_MCQS,
  val selectedFormatFilter: QuizFormat? = null,
  val questions: List<QuizQuestionWithOptions> = emptyList(),
  val currentIndex: Int = 0,
  val selectedOptionIndex: Int? = null,
  val fillBlankInput: String = "",
  val isAnswerSubmitted: Boolean = false,
  val lastEvaluation: QuizAnswerEvaluation? = null,
  val score: Int = 0,
  val isCompleted: Boolean = false,
  val showAddQuestionDialog: Boolean = false
) {
  val currentQuestion: QuizQuestionWithOptions?
    get() = questions.getOrNull(currentIndex)

  val canSubmit: Boolean
    get() {
      val q = currentQuestion ?: return false
      if (isAnswerSubmitted) return false
      return when (q.question.format) {
        QuizFormat.FILL_IN_THE_BLANK -> fillBlankInput.isNotBlank()
        QuizFormat.MULTIPLE_CHOICE, QuizFormat.CODE_DEBUGGING -> selectedOptionIndex != null
      }
    }
}

@OptIn(ExperimentalCoroutinesApi::class)
class QuizEngineViewModel(
  private val repository: QuizRepository
) : ViewModel() {

  private val modeFilterFlow = MutableStateFlow(QuizMode.PROGRAMMING_MCQS)
  private val formatFilterFlow = MutableStateFlow<QuizFormat?>(null)
  private var initializedInitialMode = false

  private val _uiState = MutableStateFlow(QuizEngineUiState())
  val uiState: StateFlow<QuizEngineUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      repository.ensureSeeded()
    }
    viewModelScope.launch {
      combine(modeFilterFlow, formatFilterFlow) { mode, format ->
        mode to format
      }.flatMapLatest { (mode, format) ->
        repository.observeQuestions(modeKeyFor(mode), format)
      }.collect { items ->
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

  fun setInitialMode(mode: QuizMode) {
    if (!initializedInitialMode || modeFilterFlow.value != mode) {
      initializedInitialMode = true
      selectMode(mode)
    }
  }

  fun selectMode(mode: QuizMode) {
    modeFilterFlow.value = mode
    _uiState.update {
      it.copy(
        selectedMode = mode,
        currentIndex = 0,
        selectedOptionIndex = null,
        fillBlankInput = "",
        isAnswerSubmitted = false,
        lastEvaluation = null,
        score = 0,
        isCompleted = false
      )
    }
  }

  fun selectFormatFilter(format: QuizFormat?) {
    formatFilterFlow.value = format
    _uiState.update {
      it.copy(
        selectedFormatFilter = format,
        currentIndex = 0,
        selectedOptionIndex = null,
        fillBlankInput = "",
        isAnswerSubmitted = false,
        lastEvaluation = null,
        score = 0,
        isCompleted = false
      )
    }
  }

  fun selectOption(index: Int) {
    if (_uiState.value.isAnswerSubmitted) return
    _uiState.update { it.copy(selectedOptionIndex = index) }
  }

  fun onFillBlankInputChange(value: String) {
    if (_uiState.value.isAnswerSubmitted) return
    _uiState.update { it.copy(fillBlankInput = value) }
  }

  fun submitAnswer() {
    val state = _uiState.value
    val item = state.currentQuestion ?: return
    if (!state.canSubmit) return

    val evaluation = repository.evaluateAnswer(
      item = item,
      selectedOptionIndex = state.selectedOptionIndex,
      typedAnswer = state.fillBlankInput
    )
    val newScore = if (evaluation.isCorrect) state.score + 1 else state.score

    _uiState.update {
      it.copy(
        isAnswerSubmitted = true,
        lastEvaluation = evaluation,
        score = newScore
      )
    }
  }

  fun nextQuestion(onQuizCompleted: (Int) -> Unit = {}) {
    val state = _uiState.value
    val total = state.questions.size
    if (total == 0) return

    if (state.currentIndex + 1 < total) {
      _uiState.update {
        it.copy(
          currentIndex = state.currentIndex + 1,
          selectedOptionIndex = null,
          fillBlankInput = "",
          isAnswerSubmitted = false,
          lastEvaluation = null
        )
      }
    } else {
      val percentage = ((state.score.toFloat() / total.toFloat()) * 100f).toInt().coerceIn(0, 100)
      _uiState.update {
        it.copy(isCompleted = true)
      }
      onQuizCompleted(percentage)
    }
  }

  fun resetQuiz() {
    _uiState.update {
      it.copy(
        currentIndex = 0,
        selectedOptionIndex = null,
        fillBlankInput = "",
        isAnswerSubmitted = false,
        lastEvaluation = null,
        score = 0,
        isCompleted = false
      )
    }
  }

  fun toggleAddQuestionDialog(show: Boolean) {
    _uiState.update { it.copy(showAddQuestionDialog = show) }
  }

  fun addCustomQuestion(
    topic: String,
    mode: QuizMode,
    format: QuizFormat,
    prompt: String,
    codeSnippet: String?,
    options: List<String>,
    correctIndex: Int,
    fillBlankAnswer: String,
    explanation: String,
    difficulty: String
  ) {
    viewModelScope.launch {
      repository.addQuestion(
        topic = topic,
        mode = modeKeyFor(mode),
        format = format,
        prompt = prompt,
        codeSnippet = codeSnippet,
        options = options,
        correctIndex = correctIndex,
        fillBlankAnswer = fillBlankAnswer,
        explanation = explanation,
        difficulty = difficulty
      )
      _uiState.update { it.copy(showAddQuestionDialog = false) }
    }
  }

  fun deleteQuestion(questionId: String) {
    viewModelScope.launch {
      repository.deleteQuestion(questionId)
      _uiState.update { state ->
        state.copy(
          selectedOptionIndex = null,
          fillBlankInput = "",
          isAnswerSubmitted = false,
          lastEvaluation = null
        )
      }
    }
  }

  companion object {
    fun modeKeyFor(mode: QuizMode): String = when (mode) {
      QuizMode.PROGRAMMING_MCQS -> "MCQ"
      QuizMode.QUICK_QUIZ -> "QUICK"
      QuizMode.DAILY_CHALLENGE -> "DAILY"
    }

    fun factory(context: Context): ViewModelProvider.Factory {
      val appContext = context.applicationContext
      return object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          val db = PbrainQuizDatabase.getInstance(appContext)
          val repo = QuizRepository(db.quizDao())
          return QuizEngineViewModel(repo) as T
        }
      }
    }
  }
}
