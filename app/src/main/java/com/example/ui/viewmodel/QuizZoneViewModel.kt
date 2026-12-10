package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.quizzone.InProgressQuizSession
import com.example.data.quizzone.QuizZoneCategory
import com.example.data.quizzone.QuizZoneCategoryGroup
import com.example.data.quizzone.QuizZoneCategoryProgress
import com.example.data.quizzone.QuizZoneDifficulty
import com.example.data.quizzone.QuizZoneQuestion
import com.example.data.quizzone.QuizZoneRepository
import com.example.data.quizzone.QuizZoneResultRecord
import com.example.data.quizzone.QuizZoneStore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.random.Random

enum class QuizZoneHubTab(val label: String) {
  CATEGORIES("Categories"),
  PROGRESS("My Progress"),
  HISTORY("Score History")
}

enum class QuizZoneStage {
  HUB,
  CONFIG,
  ACTIVE,
  RESULT
}

enum class QuizReviewFilter(val label: String) {
  ALL("All"),
  INCORRECT("Incorrect"),
  CORRECT("Correct")
}

data class QuizZoneUiState(
  val stage: QuizZoneStage = QuizZoneStage.HUB,
  val hubTab: QuizZoneHubTab = QuizZoneHubTab.CATEGORIES,
  val categorySearchQuery: String = "",
  val selectedGroup: QuizZoneCategoryGroup = QuizZoneCategoryGroup.ALL,
  val selectedCategory: QuizZoneCategory = QuizZoneCategory.C_PROGRAMMING,
  val availableTopics: List<String> = listOf(QuizZoneRepository.TOPIC_ALL),
  val selectedTopic: String = QuizZoneRepository.TOPIC_ALL,
  val selectedDifficulty: QuizZoneDifficulty? = null,
  val requestedCount: Int = 10,
  val availableMatchingCount: Int = 30,
  val randomizeQuestions: Boolean = true,
  val activeQuestions: List<QuizZoneQuestion> = emptyList(),
  val currentIndex: Int = 0,
  val selectedAnswers: Map<String, Int> = emptyMap(),
  val totalDurationSeconds: Int = 600,
  val remainingSeconds: Int = 600,
  val activeSessionId: String = "",
  val activeSessionStartedAtMillis: Long = 0L,
  val showSubmitConfirmDialog: Boolean = false,
  val latestResult: QuizZoneResultRecord? = null,
  val reviewFilter: QuizReviewFilter = QuizReviewFilter.ALL,
  val history: List<QuizZoneResultRecord> = emptyList(),
  val savedInProgressSession: InProgressQuizSession? = null,
  val categoryProgress: Map<QuizZoneCategory, QuizZoneCategoryProgress> = emptyMap(),
  val statusMessage: String? = null
) {
  val currentQuestion: QuizZoneQuestion?
    get() = activeQuestions.getOrNull(currentIndex)

  val answeredCount: Int
    get() = activeQuestions.count { selectedAnswers.containsKey(it.id) }

  val unansweredCount: Int
    get() = (activeQuestions.size - answeredCount).coerceAtLeast(0)

  val totalQuizzesCompleted: Int
    get() = history.size

  val categoriesPracticedCount: Int
    get() = categoryProgress.values.count { it.isCompleted }

  val overallAveragePercentage: Int
    get() = if (history.isEmpty()) 0 else (history.sumOf { it.percentage } / history.size)

  val overallBestPercentage: Int
    get() = history.maxOfOrNull { it.percentage } ?: 0
}

class QuizZoneViewModel(
  private val repository: QuizZoneRepository = QuizZoneRepository(),
  private val store: QuizZoneStore? = null,
  private val random: Random = Random.Default,
  private val timerTickMillis: Long = 1000L
) : ViewModel() {

  private val _uiState = MutableStateFlow(
    QuizZoneUiState(
      categoryProgress = repository.computeCategoryProgress(emptyList())
    )
  )
  val uiState: StateFlow<QuizZoneUiState> = _uiState.asStateFlow()

  private var timerJob: Job? = null
  private var onQuizCompletedListener: ((QuizZoneResultRecord) -> Unit)? = null

  init {
    if (store != null) {
      viewModelScope.launch {
        store.stateFlow.collect { persisted ->
          _uiState.update { state ->
            state.copy(
              history = persisted.history,
              savedInProgressSession = persisted.inProgressSession,
              categoryProgress = repository.computeCategoryProgress(persisted.history)
            )
          }
        }
      }
    }
  }

  fun setOnQuizCompletedListener(listener: ((QuizZoneResultRecord) -> Unit)?) {
    onQuizCompletedListener = listener
  }

  fun openInitialCategoryIfProvided(categoryId: String?) {
    if (categoryId.isNullOrBlank()) return
    val cat = QuizZoneCategory.fromId(categoryId) ?: return
    if (_uiState.value.stage == QuizZoneStage.HUB) {
      openCategoryConfig(cat)
    }
  }

  fun selectHubTab(tab: QuizZoneHubTab) {
    _uiState.update { it.copy(hubTab = tab, stage = QuizZoneStage.HUB) }
  }

  fun onSearchQueryChanged(query: String) {
    _uiState.update { it.copy(categorySearchQuery = query) }
  }

  fun selectCategoryGroup(group: QuizZoneCategoryGroup) {
    _uiState.update { it.copy(selectedGroup = group) }
  }

  fun openCategoryConfig(category: QuizZoneCategory) {
    stopTimer()
    val topics = repository.topicsForCategory(category)
    val available = repository.countMatching(category, QuizZoneRepository.TOPIC_ALL, null)
    _uiState.update { state ->
      state.copy(
        stage = QuizZoneStage.CONFIG,
        selectedCategory = category,
        availableTopics = topics,
        selectedTopic = QuizZoneRepository.TOPIC_ALL,
        selectedDifficulty = null,
        requestedCount = minOf(10, available).coerceAtLeast(1),
        availableMatchingCount = available,
        statusMessage = null
      )
    }
  }

  fun selectTopicFilter(topic: String) {
    val state = _uiState.value
    val available = repository.countMatching(state.selectedCategory, topic, state.selectedDifficulty)
    _uiState.update {
      it.copy(
        selectedTopic = topic,
        availableMatchingCount = available,
        requestedCount = it.requestedCount.coerceIn(1, available.coerceAtLeast(1))
      )
    }
  }

  fun selectDifficultyFilter(difficulty: QuizZoneDifficulty?) {
    val state = _uiState.value
    val available = repository.countMatching(state.selectedCategory, state.selectedTopic, difficulty)
    _uiState.update {
      it.copy(
        selectedDifficulty = difficulty,
        availableMatchingCount = available,
        requestedCount = it.requestedCount.coerceIn(1, available.coerceAtLeast(1))
      )
    }
  }

  fun selectRequestedCount(count: Int) {
    val maxCount = _uiState.value.availableMatchingCount.coerceAtLeast(1)
    _uiState.update { it.copy(requestedCount = count.coerceIn(1, maxCount)) }
  }

  fun setRandomizeQuestions(randomize: Boolean) {
    _uiState.update { it.copy(randomizeQuestions = randomize) }
  }

  fun startConfiguredQuiz() {
    val state = _uiState.value
    val picked = repository.selectQuizQuestions(
      category = state.selectedCategory,
      topicFilter = state.selectedTopic,
      difficultyFilter = state.selectedDifficulty,
      requestedCount = state.requestedCount,
      randomize = state.randomizeQuestions,
      random = random
    )
    if (picked.isEmpty()) {
      _uiState.update {
        it.copy(statusMessage = "No matching questions for this topic/difficulty filter. Try All Topics.")
      }
      return
    }
    val durationSec = repository.recommendedDurationSeconds(picked)
    val now = System.currentTimeMillis()
    val sessionId = UUID.randomUUID().toString()

    _uiState.update {
      it.copy(
        stage = QuizZoneStage.ACTIVE,
        activeQuestions = picked,
        currentIndex = 0,
        selectedAnswers = emptyMap(),
        totalDurationSeconds = durationSec,
        remainingSeconds = durationSec,
        activeSessionId = sessionId,
        activeSessionStartedAtMillis = now,
        showSubmitConfirmDialog = false,
        reviewFilter = QuizReviewFilter.ALL,
        statusMessage = null
      )
    }
    persistActiveSessionSnapshot()
    startCountdownTimer()
  }

  fun resumeSavedQuiz() {
    val saved = _uiState.value.savedInProgressSession ?: return
    val category = QuizZoneCategory.fromId(saved.categoryId) ?: return
    val resolvedQuestions = repository.resolveQuestionsByIds(saved.questionIds)
    if (resolvedQuestions.isEmpty()) {
      discardSavedQuiz()
      return
    }
    val difficultyFilter = QuizZoneDifficulty.entries.firstOrNull { it.name == saved.difficultyFilterName }
    _uiState.update { state ->
      state.copy(
        stage = QuizZoneStage.ACTIVE,
        selectedCategory = category,
        availableTopics = repository.topicsForCategory(category),
        selectedTopic = saved.topicFilter,
        selectedDifficulty = difficultyFilter,
        randomizeQuestions = saved.randomizeQuestions,
        activeQuestions = resolvedQuestions,
        currentIndex = saved.currentIndex.coerceIn(0, resolvedQuestions.lastIndex),
        selectedAnswers = saved.selectedAnswers,
        totalDurationSeconds = saved.totalDurationSeconds.coerceAtLeast(60),
        remainingSeconds = saved.remainingSeconds.coerceAtLeast(1),
        activeSessionId = saved.sessionId,
        activeSessionStartedAtMillis = saved.startedAtMillis,
        showSubmitConfirmDialog = false,
        statusMessage = null
      )
    }
    startCountdownTimer()
  }

  fun discardSavedQuiz() {
    _uiState.update { it.copy(savedInProgressSession = null) }
    store?.let { s ->
      viewModelScope.launch { s.saveInProgressSession(null) }
    }
  }

  fun selectOption(optionIndex: Int) {
    if (optionIndex !in 0..3) return
    val state = _uiState.value
    if (state.stage != QuizZoneStage.ACTIVE) return
    val question = state.currentQuestion ?: return
    _uiState.update { current ->
      current.copy(
        selectedAnswers = current.selectedAnswers + (question.id to optionIndex)
      )
    }
    persistActiveSessionSnapshot()
  }

  fun nextQuestion() {
    val state = _uiState.value
    if (state.stage != QuizZoneStage.ACTIVE) return
    if (state.currentIndex + 1 < state.activeQuestions.size) {
      _uiState.update { it.copy(currentIndex = it.currentIndex + 1) }
      persistActiveSessionSnapshot()
    }
  }

  fun previousQuestion() {
    val state = _uiState.value
    if (state.stage != QuizZoneStage.ACTIVE) return
    if (state.currentIndex > 0) {
      _uiState.update { it.copy(currentIndex = it.currentIndex - 1) }
      persistActiveSessionSnapshot()
    }
  }

  fun jumpToQuestion(index: Int) {
    val state = _uiState.value
    if (state.stage != QuizZoneStage.ACTIVE) return
    if (index in state.activeQuestions.indices) {
      _uiState.update { it.copy(currentIndex = index) }
      persistActiveSessionSnapshot()
    }
  }

  fun requestSubmitConfirmation() {
    if (_uiState.value.stage != QuizZoneStage.ACTIVE) return
    _uiState.update { it.copy(showSubmitConfirmDialog = true) }
  }

  fun dismissSubmitConfirmation() {
    _uiState.update { it.copy(showSubmitConfirmDialog = false) }
  }

  fun confirmSubmitQuiz(timedOut: Boolean = false) {
    val state = _uiState.value
    if (state.stage != QuizZoneStage.ACTIVE || state.activeQuestions.isEmpty()) return

    stopTimer()
    val timeTaken = (state.totalDurationSeconds - state.remainingSeconds).coerceIn(0, state.totalDurationSeconds)
    val result = repository.evaluateQuiz(
      sessionId = state.activeSessionId.ifBlank { UUID.randomUUID().toString() },
      category = state.selectedCategory,
      topicFilter = state.selectedTopic,
      difficultyFilter = state.selectedDifficulty,
      questions = state.activeQuestions,
      selectedAnswers = state.selectedAnswers,
      timeTakenSeconds = timeTaken,
      timedOut = timedOut
    )

    _uiState.update { current ->
      val updatedHistory = listOf(result) + current.history
      current.copy(
        stage = QuizZoneStage.RESULT,
        showSubmitConfirmDialog = false,
        latestResult = result,
        reviewFilter = QuizReviewFilter.ALL,
        history = updatedHistory,
        savedInProgressSession = null,
        categoryProgress = repository.computeCategoryProgress(updatedHistory),
        statusMessage = if (timedOut) "Time's up! Your quiz has been submitted automatically." else null
      )
    }

    store?.let { s ->
      viewModelScope.launch { s.appendResultAndClearSession(result) }
    }
    onQuizCompletedListener?.invoke(result)
  }

  fun retakeLastQuiz() {
    startConfiguredQuiz()
  }

  fun openHistoryResultReview(record: QuizZoneResultRecord) {
    val category = QuizZoneCategory.fromId(record.categoryId) ?: _uiState.value.selectedCategory
    _uiState.update {
      it.copy(
        stage = QuizZoneStage.RESULT,
        selectedCategory = category,
        latestResult = record,
        reviewFilter = QuizReviewFilter.ALL,
        statusMessage = null
      )
    }
  }

  fun setReviewFilter(filter: QuizReviewFilter) {
    _uiState.update { it.copy(reviewFilter = filter) }
  }

  fun returnToHub(tab: QuizZoneHubTab = QuizZoneHubTab.CATEGORIES) {
    if (_uiState.value.stage == QuizZoneStage.ACTIVE) {
      persistActiveSessionSnapshot()
    }
    stopTimer()
    _uiState.update {
      it.copy(
        stage = QuizZoneStage.HUB,
        hubTab = tab,
        showSubmitConfirmDialog = false,
        statusMessage = null
      )
    }
  }

  fun handleBackAction(): Boolean {
    return when (_uiState.value.stage) {
      QuizZoneStage.ACTIVE -> {
        persistActiveSessionSnapshot()
        stopTimer()
        _uiState.update {
          it.copy(
            stage = QuizZoneStage.HUB,
            showSubmitConfirmDialog = false,
            statusMessage = "Quiz progress saved — tap Resume Quiz anytime."
          )
        }
        true
      }
      QuizZoneStage.CONFIG,
      QuizZoneStage.RESULT -> {
        returnToHub(QuizZoneHubTab.CATEGORIES)
        true
      }
      QuizZoneStage.HUB -> false
    }
  }

  fun clearHistory() {
    _uiState.update {
      it.copy(
        history = emptyList(),
        categoryProgress = repository.computeCategoryProgress(emptyList()),
        statusMessage = "Quiz history cleared"
      )
    }
    store?.let { s ->
      viewModelScope.launch { s.clearHistory() }
    }
  }

  fun tickOneSecond() {
    val current = _uiState.value
    if (current.stage != QuizZoneStage.ACTIVE || current.showSubmitConfirmDialog) return
    val nextRemaining = (current.remainingSeconds - 1).coerceAtLeast(0)
    _uiState.update { it.copy(remainingSeconds = nextRemaining) }
    if (nextRemaining <= 0) {
      confirmSubmitQuiz(timedOut = true)
    }
  }

  private fun startCountdownTimer() {
    stopTimer()
    timerJob = viewModelScope.launch {
      try {
        while (isActive && _uiState.value.stage == QuizZoneStage.ACTIVE) {
          delay(timerTickMillis)
          if (_uiState.value.stage == QuizZoneStage.ACTIVE && !_uiState.value.showSubmitConfirmDialog) {
            tickOneSecond()
          }
        }
      } catch (e: CancellationException) {
        throw e
      }
    }
  }

  private fun stopTimer() {
    timerJob?.cancel()
    timerJob = null
  }

  private fun persistActiveSessionSnapshot() {
    val state = _uiState.value
    if (state.stage != QuizZoneStage.ACTIVE || state.activeQuestions.isEmpty()) return
    val snapshot = InProgressQuizSession(
      sessionId = state.activeSessionId,
      categoryId = state.selectedCategory.id,
      topicFilter = state.selectedTopic,
      difficultyFilterName = state.selectedDifficulty?.name ?: "MIXED",
      questionIds = state.activeQuestions.map { it.id },
      currentIndex = state.currentIndex,
      selectedAnswers = state.selectedAnswers,
      remainingSeconds = state.remainingSeconds,
      totalDurationSeconds = state.totalDurationSeconds,
      randomizeQuestions = state.randomizeQuestions,
      startedAtMillis = state.activeSessionStartedAtMillis,
      savedAtMillis = System.currentTimeMillis()
    )
    _uiState.update { it.copy(savedInProgressSession = snapshot) }
    store?.let { s ->
      viewModelScope.launch { s.saveInProgressSession(snapshot) }
    }
  }

  override fun onCleared() {
    stopTimer()
    super.onCleared()
  }

  companion object {
    fun factory(context: Context): ViewModelProvider.Factory {
      val appCtx = context.applicationContext
      return object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return QuizZoneViewModel(
            repository = QuizZoneRepository(),
            store = QuizZoneStore(appCtx)
          ) as T
        }
      }
    }
  }
}
