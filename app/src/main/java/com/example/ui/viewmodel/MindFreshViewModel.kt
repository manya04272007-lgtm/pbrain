package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.mindfresh.MindFreshDataStore
import com.example.data.mindfresh.MindFreshPagedBatch
import com.example.data.mindfresh.MindFreshRepository
import com.example.data.mindfresh.db.MindFreshCacheRepository
import com.example.model.MindFreshCategory
import com.example.model.MindFreshCategoryStat
import com.example.model.MindFreshDifficulty
import com.example.model.MindFreshProgressData
import com.example.model.MindFreshQuestion
import com.example.model.MindFreshSessionHistory
import com.example.model.MindFreshTab
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class MindFreshViewMode {
  CATEGORY_HUB,
  CATEGORY_LOBBY,
  ACTIVE_CHALLENGE,
  SUMMARY,
  MEMORY_GAME,
  PROGRAMMING_MEMES,
  FIND_MISSING_WORDS
}

@Immutable
data class MindFreshUiState(
  val viewMode: MindFreshViewMode = MindFreshViewMode.CATEGORY_HUB,
  val selectedCategory: MindFreshCategory = MindFreshCategory.LOGIC_PUZZLES,
  val selectedDifficulty: MindFreshDifficulty = MindFreshDifficulty.MEDIUM,
  val isCategoryLoading: Boolean = false,
  val isStartingChallenge: Boolean = false,
  val errorMessage: String? = null,
  val categoryTotalQuestions: Int = MindFreshCategory.LOGIC_PUZZLES.estimatedQuestions,
  val previewBatch: List<MindFreshQuestion> = emptyList(),
  val previewPageIndex: Int = 0,
  val previewTotalPages: Int = 1,
  val hasNextPreviewPage: Boolean = false,
  val hasPreviousPreviewPage: Boolean = false,
  val challengeQuestions: List<MindFreshQuestion> = emptyList(),
  val currentIndex: Int = 0,
  val selectedOptionIndex: Int? = null,
  val isAnswerSubmitted: Boolean = false,
  val sessionCorrectCount: Int = 0,
  val sessionPointsEarned: Int = 0,
  val totalTimeSeconds: Int = MindFreshDifficulty.MEDIUM.secondsPerChallenge,
  val remainingSeconds: Int = MindFreshDifficulty.MEDIUM.secondsPerChallenge,
  val isTimerRunning: Boolean = false,
  val batchNumber: Int = 1,
  val lastSessionSummary: MindFreshSessionHistory? = null,
  val cachedCategoryCounts: Map<String, Int> = emptyMap(),
  val isOfflineCacheReady: Boolean = false,
  val progress: MindFreshProgressData = MindFreshProgressData()
)

class MindFreshViewModel(
  application: Application,
  private val dataStore: MindFreshDataStore? = MindFreshDataStore(application),
  private val enableAutoTimer: Boolean = true,
  private val previewLoader: (suspend (MindFreshCategory, MindFreshDifficulty?, Int, Int) -> MindFreshPagedBatch)? = null,
  private val challengeLoader: (suspend (MindFreshCategory, MindFreshDifficulty?, Set<String>, Int) -> List<MindFreshQuestion>)? = null,
  private val cacheRepository: MindFreshCacheRepository? = MindFreshCacheRepository.getInstance(application)
) : AndroidViewModel(application) {

  constructor(application: Application) : this(
    application = application,
    dataStore = MindFreshDataStore(application),
    enableAutoTimer = true
  )

  companion object {
    fun provideFactory(context: Context): ViewModelProvider.Factory {
      val app = context.applicationContext as Application
      return object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return MindFreshViewModel(app) as T
        }
      }
    }
  }

  private val _uiState = MutableStateFlow(MindFreshUiState())
  val uiState: StateFlow<MindFreshUiState> = _uiState.asStateFlow()

  // Separate lightweight StateFlow for 1-second timer ticks so ticking does NOT
  // force recomposition of the entire question card, options list, or LazyColumn.
  private val _remainingSecondsFlow = MutableStateFlow(MindFreshDifficulty.MEDIUM.secondsPerChallenge)
  val remainingSecondsFlow: StateFlow<Int> = _remainingSecondsFlow.asStateFlow()

  private var timerJob: Job? = null
  private var categoryLoadJob: Job? = null
  private var challengeLoadJob: Job? = null
  private var activeLoadingCategory: MindFreshCategory? = null
  private var hasAppliedInitialHomeTab = false
  private var lastAppliedHomeTab: MindFreshTab? = null

  init {
    if (cacheRepository != null) {
      viewModelScope.launch {
        cacheRepository.categoryCacheCountsFlow.collect { counts ->
          _uiState.update {
            it.copy(
              cachedCategoryCounts = counts,
              isOfflineCacheReady = counts.isNotEmpty()
            )
          }
        }
      }
    }
    if (dataStore != null) {
      viewModelScope.launch {
        dataStore.progressFlow
          .catch {
            val cached = cacheRepository?.getCachedProgressSnapshot() ?: MindFreshProgressData()
            emit(cached)
          }
          .collect { saved ->
            _uiState.update { it.copy(progress = saved) }
          }
      }
    }
  }

  fun applyHomeTabLink(tab: MindFreshTab?) {
    if (hasAppliedInitialHomeTab && lastAppliedHomeTab == tab) return
    hasAppliedInitialHomeTab = true
    lastAppliedHomeTab = tab

    val currentMode = _uiState.value.viewMode
    if (currentMode == MindFreshViewMode.ACTIVE_CHALLENGE) return

    when (tab) {
      null -> openHub()
      MindFreshTab.LOGIC_PUZZLES -> openCategory(MindFreshCategory.LOGIC_PUZZLES)
      MindFreshTab.MEMORY_GAME -> openMemoryGame()
      MindFreshTab.CODING_RIDDLES -> openCategory(MindFreshCategory.CODING_LOGIC_PUZZLES)
      MindFreshTab.PROGRAMMING_MEMES -> openProgrammingMemes()
    }
  }

  fun openHub() {
    stopTimer()
    categoryLoadJob?.cancel()
    challengeLoadJob?.cancel()
    activeLoadingCategory = null
    hasAppliedInitialHomeTab = false
    lastAppliedHomeTab = null
    _uiState.update {
      it.copy(
        viewMode = MindFreshViewMode.CATEGORY_HUB,
        isTimerRunning = false,
        isCategoryLoading = false,
        isStartingChallenge = false,
        errorMessage = null,
        previewBatch = emptyList(),
        challengeQuestions = emptyList()
      )
    }
  }

  fun openCategory(category: MindFreshCategory, pageIndex: Int = 0) {
    // Prevent duplicate concurrent requests for the same category & page.
    if (categoryLoadJob?.isActive == true && activeLoadingCategory == category &&
      _uiState.value.previewPageIndex == pageIndex
    ) {
      return
    }
    stopTimer()
    categoryLoadJob?.cancel()
    activeLoadingCategory = category

    val difficulty = _uiState.value.selectedDifficulty
    _uiState.update {
      it.copy(
        viewMode = MindFreshViewMode.CATEGORY_LOBBY,
        selectedCategory = category,
        isCategoryLoading = true,
        errorMessage = null,
        isTimerRunning = false,
        previewPageIndex = pageIndex,
        categoryTotalQuestions = MindFreshRepository.questionCountEstimate(category)
      )
    }

    categoryLoadJob = viewModelScope.launch {
      try {
        val batch = when {
          previewLoader != null -> previewLoader.invoke(category, difficulty, pageIndex, 5)
          cacheRepository != null -> cacheRepository.loadPreviewBatch(category, difficulty, pageIndex, 5)
          else -> MindFreshRepository.loadPreviewBatchAsync(category, difficulty, pageIndex, 5)
        }
        activeLoadingCategory = null
        _uiState.update { cur ->
          if (cur.selectedCategory != category) cur else cur.copy(
            isCategoryLoading = false,
            errorMessage = null,
            previewBatch = batch.questions,
            previewPageIndex = batch.pageIndex,
            previewTotalPages = batch.totalPages,
            hasNextPreviewPage = batch.hasNextPage,
            hasPreviousPreviewPage = batch.hasPreviousPage,
            categoryTotalQuestions = batch.totalCategoryQuestions
          )
        }
      } catch (e: TimeoutCancellationException) {
        activeLoadingCategory = null
        val fallbackBatch = MindFreshRepository.loadPreviewBatchAsync(category, difficulty, pageIndex, 5)
        _uiState.update { cur ->
          if (cur.selectedCategory != category) cur else cur.copy(
            isCategoryLoading = false,
            errorMessage = null,
            previewBatch = fallbackBatch.questions,
            previewPageIndex = fallbackBatch.pageIndex,
            previewTotalPages = fallbackBatch.totalPages,
            hasNextPreviewPage = fallbackBatch.hasNextPage,
            hasPreviousPreviewPage = fallbackBatch.hasPreviousPage,
            categoryTotalQuestions = fallbackBatch.totalCategoryQuestions
          )
        }
      } catch (e: CancellationException) {
        activeLoadingCategory = null
        throw e
      } catch (e: Exception) {
        activeLoadingCategory = null
        _uiState.update {
          it.copy(
            isCategoryLoading = false,
            errorMessage = e.message ?: "Unable to load puzzles right now. Tap Retry."
          )
        }
      }
    }
  }

  fun loadPreviewPage(pageIndex: Int) {
    val state = _uiState.value
    if (state.isCategoryLoading) return
    val clamped = pageIndex.coerceIn(0, (state.previewTotalPages - 1).coerceAtLeast(0))
    openCategory(state.selectedCategory, pageIndex = clamped)
  }

  fun retryCategoryLoad() {
    val cur = _uiState.value
    openCategory(cur.selectedCategory, pageIndex = cur.previewPageIndex)
  }

  fun openMemoryGame() {
    stopTimer()
    categoryLoadJob?.cancel()
    challengeLoadJob?.cancel()
    activeLoadingCategory = null
    _uiState.update {
      it.copy(
        viewMode = MindFreshViewMode.MEMORY_GAME,
        isTimerRunning = false,
        isCategoryLoading = false,
        isStartingChallenge = false,
        errorMessage = null
      )
    }
  }

  fun openProgrammingMemes() {
    stopTimer()
    categoryLoadJob?.cancel()
    _uiState.update {
      it.copy(
        viewMode = MindFreshViewMode.PROGRAMMING_MEMES,
        isTimerRunning = false,
        isCategoryLoading = false,
        errorMessage = null
      )
    }
  }

  fun openMissingWordsGame() {
    stopTimer()
    categoryLoadJob?.cancel()
    _uiState.update {
      it.copy(
        viewMode = MindFreshViewMode.FIND_MISSING_WORDS,
        isTimerRunning = false,
        isCategoryLoading = false,
        errorMessage = null
      )
    }
  }

  fun selectDifficulty(difficulty: MindFreshDifficulty) {
    val cur = _uiState.value
    if (cur.selectedDifficulty == difficulty) return
    _remainingSecondsFlow.value = difficulty.secondsPerChallenge
    _uiState.update {
      it.copy(
        selectedDifficulty = difficulty,
        totalTimeSeconds = difficulty.secondsPerChallenge,
        remainingSeconds = difficulty.secondsPerChallenge
      )
    }
    if (cur.viewMode == MindFreshViewMode.CATEGORY_LOBBY) {
      openCategory(cur.selectedCategory, pageIndex = 0)
    }
  }

  fun startChallenge(
    category: MindFreshCategory = _uiState.value.selectedCategory,
    difficulty: MindFreshDifficulty = _uiState.value.selectedDifficulty,
    questionCount: Int = 10,
    batchNumber: Int = 1
  ) {
    // Prevent duplicate concurrent challenge requests
    if (challengeLoadJob?.isActive == true || _uiState.value.isStartingChallenge) return
    stopTimer()
    _uiState.update {
      it.copy(
        isStartingChallenge = true,
        errorMessage = null
      )
    }

    val seen = _uiState.value.progress.seenQuestionIds
    val duration = difficulty.secondsPerChallenge

    challengeLoadJob = viewModelScope.launch {
      try {
        val challengeSet = when {
          challengeLoader != null -> challengeLoader.invoke(category, difficulty, seen, questionCount)
          cacheRepository != null -> cacheRepository.loadChallengeBatch(category, difficulty, seen, questionCount)
          else -> MindFreshRepository.loadChallengeBatchAsync(category, difficulty, seen, questionCount)
        }
        if (challengeSet.isEmpty()) {
          _uiState.update {
            it.copy(
              isStartingChallenge = false,
              errorMessage = "No puzzles returned for ${category.title}."
            )
          }
          return@launch
        }
        _remainingSecondsFlow.value = duration
        _uiState.update {
          it.copy(
            viewMode = MindFreshViewMode.ACTIVE_CHALLENGE,
            selectedCategory = category,
            selectedDifficulty = difficulty,
            isStartingChallenge = false,
            errorMessage = null,
            challengeQuestions = challengeSet,
            currentIndex = 0,
            selectedOptionIndex = null,
            isAnswerSubmitted = false,
            sessionCorrectCount = 0,
            sessionPointsEarned = 0,
            totalTimeSeconds = duration,
            remainingSeconds = duration,
            isTimerRunning = true,
            batchNumber = batchNumber,
            lastSessionSummary = null
          )
        }
        if (enableAutoTimer) {
          startTimerLoop()
        }
      } catch (e: TimeoutCancellationException) {
        _uiState.update {
          it.copy(
            isStartingChallenge = false,
            errorMessage = "Loading puzzles timed out. Please tap Start Challenge again."
          )
        }
      } catch (e: CancellationException) {
        _uiState.update { it.copy(isStartingChallenge = false) }
        throw e
      } catch (e: Exception) {
        _uiState.update {
          it.copy(
            isStartingChallenge = false,
            errorMessage = e.message ?: "Failed to prepare challenge batch. Please try again."
          )
        }
      }
    }
  }

  fun startNextChallengeBatch() {
    val cur = _uiState.value
    startChallenge(
      category = cur.selectedCategory,
      difficulty = cur.selectedDifficulty,
      questionCount = 10,
      batchNumber = cur.batchNumber + 1
    )
  }

  fun tickSecondForTest() {
    val cur = _uiState.value
    if (cur.viewMode != MindFreshViewMode.ACTIVE_CHALLENGE || !cur.isTimerRunning) return
    val nextSec = (_remainingSecondsFlow.value - 1).coerceAtLeast(0)
    _remainingSecondsFlow.value = nextSec
    if (nextSec == 0) {
      finishChallenge()
    }
  }

  private fun startTimerLoop() {
    timerJob = viewModelScope.launch {
      while (_uiState.value.viewMode == MindFreshViewMode.ACTIVE_CHALLENGE &&
        _uiState.value.isTimerRunning &&
        _remainingSecondsFlow.value > 0
      ) {
        delay(1_000L)
        tickSecondForTest()
      }
    }
  }

  fun selectOption(optionIndex: Int) {
    if (_uiState.value.isAnswerSubmitted) return
    _uiState.update { it.copy(selectedOptionIndex = optionIndex) }
  }

  fun submitAnswer() {
    val state = _uiState.value
    val question = state.challengeQuestions.getOrNull(state.currentIndex) ?: return
    val selected = state.selectedOptionIndex ?: return
    if (state.isAnswerSubmitted) return

    val isCorrect = selected == question.correctIndex
    val earnedNow = if (isCorrect) state.selectedDifficulty.pointsMultiplier else 0

    _uiState.update { cur ->
      val oldStats = cur.progress.categoryStats[question.category.name] ?: MindFreshCategoryStat()
      val updatedStat = oldStats.copy(
        attemptedCount = oldStats.attemptedCount + 1,
        correctCount = oldStats.correctCount + (if (isCorrect) 1 else 0),
        pointsEarned = oldStats.pointsEarned + earnedNow
      )
      val nextProgress = cur.progress.copy(
        seenQuestionIds = cur.progress.seenQuestionIds + question.id,
        totalPoints = cur.progress.totalPoints + earnedNow,
        categoryStats = cur.progress.categoryStats + (question.category.name to updatedStat)
      )
      persistProgress(nextProgress)
      cur.copy(
        isAnswerSubmitted = true,
        sessionCorrectCount = cur.sessionCorrectCount + (if (isCorrect) 1 else 0),
        sessionPointsEarned = cur.sessionPointsEarned + earnedNow,
        progress = nextProgress
      )
    }
  }

  fun nextQuestionOrFinish() {
    val state = _uiState.value
    if (state.currentIndex + 1 < state.challengeQuestions.size) {
      _uiState.update {
        it.copy(
          currentIndex = state.currentIndex + 1,
          selectedOptionIndex = null,
          isAnswerSubmitted = false
        )
      }
    } else {
      finishChallenge()
    }
  }

  fun finishChallenge() {
    stopTimer()
    val currentRemaining = _remainingSecondsFlow.value
    _uiState.update { cur ->
      val total = cur.challengeQuestions.size.coerceAtLeast(1)
      val scorePct = (cur.sessionCorrectCount * 100) / total
      val timeUsed = (cur.totalTimeSeconds - currentRemaining).coerceAtLeast(0)
      val speedBonus = if (scorePct >= 60 && currentRemaining > 20) 15 else 0
      val dailyBonus = if (cur.selectedCategory == MindFreshCategory.DAILY_BRAIN_CHALLENGE) 25 else 0
      val totalPointsSession = cur.sessionPointsEarned + speedBonus + dailyBonus
      val todayKey = MindFreshRepository.currentDateKey()
      val isDaily = cur.selectedCategory == MindFreshCategory.DAILY_BRAIN_CHALLENGE

      val summary = MindFreshSessionHistory(
        id = "mf_${System.currentTimeMillis()}",
        categoryName = cur.selectedCategory.title,
        difficultyLabel = cur.selectedDifficulty.label,
        correctCount = cur.sessionCorrectCount,
        totalQuestions = total,
        scorePercent = scorePct,
        pointsEarned = totalPointsSession,
        timeUsedSeconds = timeUsed,
        isDaily = isDaily
      )

      val oldCatStat = cur.progress.categoryStats[cur.selectedCategory.name] ?: MindFreshCategoryStat()
      val updatedCatStat = oldCatStat.copy(
        challengesCompleted = oldCatStat.challengesCompleted + 1,
        bestScorePercent = maxOf(oldCatStat.bestScorePercent, scorePct),
        pointsEarned = oldCatStat.pointsEarned + speedBonus + dailyBonus
      )

      val newDailyDates = if (isDaily) cur.progress.completedDailyDates + todayKey else cur.progress.completedDailyDates
      val newStreak = if (isDaily && !cur.progress.completedDailyDates.contains(todayKey)) {
        cur.progress.dailyStreak + 1
      } else {
        cur.progress.dailyStreak
      }

      val nextProgress = cur.progress.copy(
        totalPoints = cur.progress.totalPoints + speedBonus + dailyBonus,
        completedChallenges = cur.progress.completedChallenges + 1,
        overallBestScorePercent = maxOf(cur.progress.overallBestScorePercent, scorePct),
        dailyStreak = newStreak,
        completedDailyDates = newDailyDates,
        categoryStats = cur.progress.categoryStats + (cur.selectedCategory.name to updatedCatStat),
        history = (listOf(summary) + cur.progress.history).take(40)
      )
      persistProgress(nextProgress)
      cur.copy(
        viewMode = MindFreshViewMode.SUMMARY,
        isTimerRunning = false,
        remainingSeconds = currentRemaining,
        sessionPointsEarned = totalPointsSession,
        lastSessionSummary = summary,
        progress = nextProgress
      )
    }
  }

  fun clearProgress() {
    stopTimer()
    val empty = MindFreshProgressData()
    persistProgress(empty)
    _uiState.update { it.copy(progress = empty) }
  }

  private fun stopTimer() {
    timerJob?.cancel()
    timerJob = null
  }

  private fun persistProgress(data: MindFreshProgressData) {
    if (dataStore == null && cacheRepository == null) return
    viewModelScope.launch(Dispatchers.IO) {
      dataStore?.saveProgress(data)
      cacheRepository?.saveProgressSnapshot(data)
    }
  }

  override fun onCleared() {
    stopTimer()
    categoryLoadJob?.cancel()
    challengeLoadJob?.cancel()
    super.onCleared()
  }
}
