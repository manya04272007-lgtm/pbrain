package com.example.ui.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.quizzone.InProgressQuizSession
import com.example.data.quizzone.QuizZoneBrowseCategory
import com.example.data.quizzone.QuizZoneBrowseCategoryStats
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
  INCORRECT("Wrong"),
  SKIPPED("Skipped"),
  CORRECT("Correct")
}

data class QuizZoneUiState(
  val stage: QuizZoneStage = QuizZoneStage.HUB,
  val hubTab: QuizZoneHubTab = QuizZoneHubTab.CATEGORIES,
  val isBrowseMode: Boolean = true,
  val isSimplePracticeMode: Boolean = false,
  val selectedBrowseCategory: QuizZoneBrowseCategory = QuizZoneBrowseCategory.ALL_QUESTIONS,
  val categorySearchQuery: String = "",
  val questionSearchQuery: String = "",
  val selectedGroup: QuizZoneCategoryGroup = QuizZoneCategoryGroup.ALL,
  val selectedCategory: QuizZoneCategory = QuizZoneCategory.C_PROGRAMMING,
  val availableTopics: List<String> = listOf(QuizZoneRepository.TOPIC_ALL),
  val selectedTopic: String = QuizZoneRepository.TOPIC_ALL,
  val selectedDifficulty: QuizZoneDifficulty? = null,
  val requestedCount: Int = 10,
  val availableMatchingCount: Int = 0,
  val totalInSelectedCategory: Int = 0,
  val matchingQuestions: List<QuizZoneQuestion> = emptyList(),
  val difficultyCounts: Map<QuizZoneDifficulty, Int> = emptyMap(),
  val revealedQuestionIds: Set<String> = emptySet(),
  val revealAllAnswers: Boolean = false,
  val visibleBrowseCount: Int = 25,
  val filterHintMessage: String? = null,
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
  val browseCategoryStats: Map<QuizZoneBrowseCategory, QuizZoneBrowseCategoryStats> = emptyMap(),
  val statusMessage: String? = null
) {
  val currentQuestion: QuizZoneQuestion?
    get() = activeQuestions.getOrNull(currentIndex)

  val activeCategoryDisplayName: String
    get() = if (isBrowseMode) selectedBrowseCategory.displayName else selectedCategory.displayName

  val activeCategorySubtitle: String
    get() = if (isBrowseMode) selectedBrowseCategory.subtitle else selectedCategory.subtitle

  val answeredCount: Int
    get() = activeQuestions.count { selectedAnswers.containsKey(it.id) }

  val unansweredCount: Int
    get() = (activeQuestions.size - answeredCount).coerceAtLeast(0)

  val totalQuizzesCompleted: Int
    get() = history.size

  val categoriesPracticedCount: Int
    get() = categoryProgress.values.count { it.isCompleted }

  val browseCategoriesPracticedCount: Int
    get() = browseCategoryStats.entries.count { !it.key.isAll && it.value.isCompleted }

  val overallAveragePercentage: Int
    get() = if (history.isEmpty()) 0 else (history.sumOf { it.percentage } / history.size)

  val overallBestPercentage: Int
    get() = history.maxOfOrNull { it.percentage } ?: 0

  val totalBankQuestionsCount: Int
    get() = browseCategoryStats[QuizZoneBrowseCategory.ALL_QUESTIONS]?.totalQuestions
      ?: categoryProgress.values.sumOf { it.totalBankQuestions }
}

class QuizZoneViewModel(
  private val repository: QuizZoneRepository = QuizZoneRepository(),
  private val store: QuizZoneStore? = null,
  private val random: Random = Random.Default,
  private val timerTickMillis: Long = 1000L
) : ViewModel() {

  private val _uiState = MutableStateFlow(
    QuizZoneUiState(
      categoryProgress = repository.computeCategoryProgress(emptyList()),
      browseCategoryStats = repository.computeBrowseCategoryStats(emptyList())
    )
  )
  val uiState: StateFlow<QuizZoneUiState> = _uiState.asStateFlow()

  private var timerJob: Job? = null
  private var timerGeneration: Long = 0L
  private var onQuizCompletedListener: ((QuizZoneResultRecord) -> Unit)? = null
  private var lastAppliedInitialCategoryId: String? = null

  init {
    if (store != null) {
      viewModelScope.launch {
        store.stateFlow.collect { persisted ->
          _uiState.update { state ->
            state.copy(
              history = persisted.history,
              savedInProgressSession = persisted.inProgressSession,
              categoryProgress = repository.computeCategoryProgress(persisted.history),
              browseCategoryStats = repository.computeBrowseCategoryStats(persisted.history)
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
    if (categoryId.isNullOrBlank()) {
      lastAppliedInitialCategoryId = null
      return
    }
    val current = _uiState.value
    if (current.stage == QuizZoneStage.ACTIVE) return

    val legacyCat = QuizZoneCategory.fromId(categoryId)
    if (legacyCat != null) {
      val isSameAsLast = lastAppliedInitialCategoryId == legacyCat.id
      if (current.stage == QuizZoneStage.HUB || (!isSameAsLast && (current.isBrowseMode || current.selectedCategory != legacyCat))) {
        lastAppliedInitialCategoryId = legacyCat.id
        openCategoryConfig(legacyCat)
      } else if (!isSameAsLast) {
        lastAppliedInitialCategoryId = legacyCat.id
      }
      return
    }

    val browseCat = QuizZoneBrowseCategory.fromId(categoryId) ?: return
    val isSameAsLast = lastAppliedInitialCategoryId == browseCat.id
    if (current.stage == QuizZoneStage.HUB || (!isSameAsLast && (!current.isBrowseMode || current.selectedBrowseCategory != browseCat))) {
      lastAppliedInitialCategoryId = browseCat.id
      openBrowseCategory(browseCat)
    } else if (!isSameAsLast) {
      lastAppliedInitialCategoryId = browseCat.id
    }
  }

  fun startInitialCategoryDirectlyIfProvided(categoryId: String?) {
    if (categoryId.isNullOrBlank()) {
      lastAppliedInitialCategoryId = null
      return
    }
    val current = _uiState.value
    if (current.stage == QuizZoneStage.ACTIVE) return

    val legacyCat = QuizZoneCategory.fromId(categoryId)
    if (legacyCat != null) {
      val isSameAsLast = lastAppliedInitialCategoryId == legacyCat.id
      if (current.stage == QuizZoneStage.HUB || !isSameAsLast) {
        lastAppliedInitialCategoryId = legacyCat.id
        startLegacyCategoryQuiz(legacyCat)
      }
      return
    }

    val browseCat = QuizZoneBrowseCategory.fromId(categoryId) ?: return
    val isSameAsLast = lastAppliedInitialCategoryId == browseCat.id
    if (current.stage == QuizZoneStage.HUB || !isSameAsLast) {
      lastAppliedInitialCategoryId = browseCat.id
      startCategoryQuiz(browseCat)
    }
  }

  fun startCategoryQuiz(browseCategory: QuizZoneBrowseCategory) {
    stopTimer()
    val questions = repository.questionsForBrowseCategory(browseCategory)
    _uiState.update { state ->
      state.copy(
        stage = QuizZoneStage.ACTIVE,
        isBrowseMode = true,
        isSimplePracticeMode = true,
        selectedBrowseCategory = browseCategory,
        selectedTopic = QuizZoneRepository.TOPIC_ALL,
        selectedDifficulty = null,
        activeQuestions = questions,
        currentIndex = 0,
        selectedAnswers = emptyMap(),
        activeSessionId = UUID.randomUUID().toString(),
        activeSessionStartedAtMillis = System.currentTimeMillis(),
        totalDurationSeconds = 0,
        remainingSeconds = 0,
        showSubmitConfirmDialog = false,
        latestResult = null,
        statusMessage = null,
        filterHintMessage = null
      )
    }
  }

  fun startLegacyCategoryQuiz(category: QuizZoneCategory) {
    stopTimer()
    val questions = repository.questionsForCategory(category)
    _uiState.update { state ->
      state.copy(
        stage = QuizZoneStage.ACTIVE,
        isBrowseMode = false,
        isSimplePracticeMode = true,
        selectedCategory = category,
        selectedTopic = QuizZoneRepository.TOPIC_ALL,
        selectedDifficulty = null,
        activeQuestions = questions,
        currentIndex = 0,
        selectedAnswers = emptyMap(),
        activeSessionId = UUID.randomUUID().toString(),
        activeSessionStartedAtMillis = System.currentTimeMillis(),
        totalDurationSeconds = 0,
        remainingSeconds = 0,
        showSubmitConfirmDialog = false,
        latestResult = null,
        statusMessage = null,
        filterHintMessage = null
      )
    }
  }

  fun nextOrFinishSimpleQuiz() {
    val state = _uiState.value
    if (state.stage != QuizZoneStage.ACTIVE || state.activeQuestions.isEmpty()) return
    if (state.currentIndex + 1 < state.activeQuestions.size) {
      _uiState.update { it.copy(currentIndex = it.currentIndex + 1) }
    } else {
      confirmSubmitQuiz(timedOut = false)
    }
  }

  fun restartSimpleQuiz() {
    val state = _uiState.value
    if (state.isBrowseMode) {
      startCategoryQuiz(state.selectedBrowseCategory)
    } else {
      startLegacyCategoryQuiz(state.selectedCategory)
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

  fun openBrowseCategory(
    browseCategory: QuizZoneBrowseCategory,
    initialSearchQuery: String = ""
  ) {
    stopTimer()
    val basePool = repository.questionsForBrowseCategory(browseCategory)
    val topics = repository.topicsForBrowseCategory(browseCategory)
    val matches = repository.filterQuestions(
      browseCategory = browseCategory,
      topicFilter = QuizZoneRepository.TOPIC_ALL,
      difficultyFilter = null,
      searchQuery = initialSearchQuery
    )
    val diffCounts = repository.countByDifficulty(matches)
    _uiState.update { state ->
      state.copy(
        stage = QuizZoneStage.CONFIG,
        isBrowseMode = true,
        selectedBrowseCategory = browseCategory,
        questionSearchQuery = initialSearchQuery,
        availableTopics = topics,
        selectedTopic = QuizZoneRepository.TOPIC_ALL,
        selectedDifficulty = null,
        matchingQuestions = matches,
        difficultyCounts = diffCounts,
        totalInSelectedCategory = basePool.size,
        availableMatchingCount = matches.size,
        requestedCount = if (matches.isEmpty()) 0 else minOf(10, matches.size),
        revealedQuestionIds = emptySet(),
        revealAllAnswers = false,
        visibleBrowseCount = BROWSE_PAGE_SIZE,
        filterHintMessage = null,
        statusMessage = null
      )
    }
  }

  fun openAllQuestionsWithSearch() {
    openBrowseCategory(
      browseCategory = QuizZoneBrowseCategory.ALL_QUESTIONS,
      initialSearchQuery = _uiState.value.categorySearchQuery.trim()
    )
  }

  fun openCategoryConfig(category: QuizZoneCategory) {
    stopTimer()
    val basePool = repository.questionsForCategory(category)
    val topics = repository.topicsForCategory(category)
    val diffCounts = repository.countByDifficulty(basePool)
    _uiState.update { state ->
      state.copy(
        stage = QuizZoneStage.CONFIG,
        isBrowseMode = false,
        selectedCategory = category,
        questionSearchQuery = "",
        availableTopics = topics,
        selectedTopic = QuizZoneRepository.TOPIC_ALL,
        selectedDifficulty = null,
        matchingQuestions = basePool,
        difficultyCounts = diffCounts,
        totalInSelectedCategory = basePool.size,
        availableMatchingCount = basePool.size,
        requestedCount = if (basePool.isEmpty()) 0 else minOf(10, basePool.size),
        revealedQuestionIds = emptySet(),
        revealAllAnswers = false,
        visibleBrowseCount = BROWSE_PAGE_SIZE,
        filterHintMessage = null,
        statusMessage = null
      )
    }
  }

  fun onQuestionSearchChanged(query: String) {
    val state = _uiState.value
    val matches = computeMatches(
      state = state,
      topic = state.selectedTopic,
      difficulty = state.selectedDifficulty,
      searchQuery = query
    )
    val allDiffMatches = computeMatches(
      state = state,
      topic = state.selectedTopic,
      difficulty = null,
      searchQuery = query
    )
    _uiState.update {
      it.copy(
        questionSearchQuery = query,
        matchingQuestions = matches,
        difficultyCounts = repository.countByDifficulty(allDiffMatches),
        availableMatchingCount = matches.size,
        requestedCount = adjustedRequestedCount(it.requestedCount, matches.size),
        visibleBrowseCount = BROWSE_PAGE_SIZE,
        filterHintMessage = null,
        statusMessage = null
      )
    }
  }

  fun selectTopicFilter(topic: String) {
    val state = _uiState.value
    val resolvedTopic = repository.resolveTopicMatch(topic, state.availableTopics)
    var effectiveDifficulty = state.selectedDifficulty
    var hint: String? = null

    var matches = computeMatches(
      state = state,
      topic = resolvedTopic,
      difficulty = effectiveDifficulty,
      searchQuery = state.questionSearchQuery
    )

    if (matches.isEmpty() && effectiveDifficulty != null && resolvedTopic != QuizZoneRepository.TOPIC_ALL) {
      val anyDiffMatches = computeMatches(
        state = state,
        topic = resolvedTopic,
        difficulty = null,
        searchQuery = state.questionSearchQuery
      )
      if (anyDiffMatches.isNotEmpty()) {
        val prevDiffLabel = effectiveDifficulty.label
        effectiveDifficulty = null
        matches = anyDiffMatches
        hint = "Showing all difficulties for \"$resolvedTopic\" (no $prevDiffLabel questions in this topic)."
      }
    }

    val diffPool = computeMatches(
      state = state,
      topic = resolvedTopic,
      difficulty = null,
      searchQuery = state.questionSearchQuery
    )

    _uiState.update {
      it.copy(
        selectedTopic = resolvedTopic,
        selectedDifficulty = effectiveDifficulty,
        matchingQuestions = matches,
        difficultyCounts = repository.countByDifficulty(diffPool),
        availableMatchingCount = matches.size,
        requestedCount = adjustedRequestedCount(it.requestedCount, matches.size),
        visibleBrowseCount = BROWSE_PAGE_SIZE,
        filterHintMessage = hint,
        statusMessage = null
      )
    }
  }

  fun selectDifficultyFilter(difficulty: QuizZoneDifficulty?) {
    val state = _uiState.value
    var effectiveTopic = state.selectedTopic
    var hint: String? = null

    var matches = computeMatches(
      state = state,
      topic = effectiveTopic,
      difficulty = difficulty,
      searchQuery = state.questionSearchQuery
    )

    if (matches.isEmpty() && difficulty != null && effectiveTopic != QuizZoneRepository.TOPIC_ALL) {
      val allTopicMatches = computeMatches(
        state = state,
        topic = QuizZoneRepository.TOPIC_ALL,
        difficulty = difficulty,
        searchQuery = state.questionSearchQuery
      )
      if (allTopicMatches.isNotEmpty()) {
        val prevTopic = effectiveTopic
        effectiveTopic = QuizZoneRepository.TOPIC_ALL
        matches = allTopicMatches
        hint = "Switched to All Topics to show ${difficulty.label} questions (\"$prevTopic\" has none at this level)."
      }
    }

    val diffPool = computeMatches(
      state = state,
      topic = effectiveTopic,
      difficulty = null,
      searchQuery = state.questionSearchQuery
    )

    _uiState.update {
      it.copy(
        selectedTopic = effectiveTopic,
        selectedDifficulty = difficulty,
        matchingQuestions = matches,
        difficultyCounts = repository.countByDifficulty(diffPool),
        availableMatchingCount = matches.size,
        requestedCount = adjustedRequestedCount(it.requestedCount, matches.size),
        visibleBrowseCount = BROWSE_PAGE_SIZE,
        filterHintMessage = hint,
        statusMessage = null
      )
    }
  }

  fun resetConfigFilters() {
    val state = _uiState.value
    val basePool = computeBasePool(state)
    _uiState.update {
      it.copy(
        selectedTopic = QuizZoneRepository.TOPIC_ALL,
        selectedDifficulty = null,
        questionSearchQuery = "",
        matchingQuestions = basePool,
        difficultyCounts = repository.countByDifficulty(basePool),
        totalInSelectedCategory = basePool.size,
        availableMatchingCount = basePool.size,
        requestedCount = if (basePool.isEmpty()) 0 else minOf(10, basePool.size),
        visibleBrowseCount = BROWSE_PAGE_SIZE,
        filterHintMessage = null,
        statusMessage = null
      )
    }
  }

  fun toggleRevealQuestion(questionId: String) {
    _uiState.update { state ->
      val next = if (questionId in state.revealedQuestionIds) {
        state.revealedQuestionIds - questionId
      } else {
        state.revealedQuestionIds + questionId
      }
      state.copy(revealedQuestionIds = next)
    }
  }

  fun toggleRevealAllAnswers() {
    _uiState.update { state ->
      state.copy(
        revealAllAnswers = !state.revealAllAnswers,
        revealedQuestionIds = emptySet()
      )
    }
  }

  fun showMoreBrowseQuestions() {
    _uiState.update { state ->
      state.copy(visibleBrowseCount = state.visibleBrowseCount + BROWSE_PAGE_SIZE)
    }
  }

  fun selectRequestedCount(count: Int) {
    val available = _uiState.value.availableMatchingCount
    if (available <= 0) {
      _uiState.update { it.copy(requestedCount = 0) }
      return
    }
    _uiState.update { it.copy(requestedCount = count.coerceIn(1, available), statusMessage = null) }
  }

  fun setRandomizeQuestions(randomize: Boolean) {
    _uiState.update { it.copy(randomizeQuestions = randomize) }
  }

  fun startConfiguredQuiz() {
    stopTimer()
    val state = _uiState.value
    val pool = computeMatches(
      state = state,
      topic = state.selectedTopic,
      difficulty = state.selectedDifficulty,
      searchQuery = state.questionSearchQuery
    )
    val available = pool.size
    if (available <= 0 || state.requestedCount <= 0) {
      _uiState.update {
        it.copy(
          matchingQuestions = pool,
          availableMatchingCount = available,
          requestedCount = if (available <= 0) 0 else minOf(10, available),
          statusMessage = "No questions match the current filters. Try changing your search, topic, or difficulty."
        )
      }
      return
    }
    val effectiveCount = state.requestedCount.coerceIn(1, available)
    val activeCategoryId = if (state.isBrowseMode) state.selectedBrowseCategory.id else state.selectedCategory.id
    val recentlySeenIds = state.history
      .asSequence()
      .filter { it.categoryId == activeCategoryId }
      .flatMap { rec -> rec.reviews.asSequence().map { it.questionId } }
      .toSet()

    val picked = if (state.isBrowseMode) {
      repository.selectQuizQuestionsForBrowse(
        browseCategory = state.selectedBrowseCategory,
        topicFilter = state.selectedTopic,
        difficultyFilter = state.selectedDifficulty,
        searchQuery = state.questionSearchQuery,
        requestedCount = effectiveCount,
        randomize = state.randomizeQuestions,
        random = random,
        recentlySeenIds = recentlySeenIds
      )
    } else if (state.questionSearchQuery.isBlank()) {
      repository.selectQuizQuestions(
        category = state.selectedCategory,
        topicFilter = state.selectedTopic,
        difficultyFilter = state.selectedDifficulty,
        requestedCount = effectiveCount,
        randomize = state.randomizeQuestions,
        random = random,
        recentlySeenIds = recentlySeenIds
      )
    } else {
      val unseen = pool.filter { it.id !in recentlySeenIds }
      val seen = pool.filter { it.id in recentlySeenIds }
      val ordered = if (state.randomizeQuestions) {
        unseen.shuffled(random) + seen.shuffled(random)
      } else {
        unseen + seen
      }
      ordered.take(effectiveCount)
    }

    if (picked.isEmpty()) {
      _uiState.update {
        it.copy(
          availableMatchingCount = 0,
          requestedCount = 0,
          statusMessage = "No questions match the current filters. Try changing your search, topic, or difficulty."
        )
      }
      return
    }
    val durationSec = repository.recommendedDurationSeconds(picked)
    val now = System.currentTimeMillis()
    val sessionId = UUID.randomUUID().toString()

    _uiState.update {
      it.copy(
        stage = QuizZoneStage.ACTIVE,
        isSimplePracticeMode = false,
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
    val resolvedQuestions = repository.resolveQuestionsByIds(saved.questionIds)
    if (resolvedQuestions.isEmpty()) {
      discardSavedQuiz()
      return
    }

    val exactBrowseCat = QuizZoneBrowseCategory.entries.firstOrNull { it.id == saved.categoryId }
    val legacyCat = QuizZoneCategory.fromId(saved.categoryId)
    val useBrowseMode = resolveUseBrowseMode(saved.categoryId, _uiState.value.isBrowseMode)
    val browseCategory = exactBrowseCat ?: QuizZoneBrowseCategory.fromId(saved.categoryId) ?: QuizZoneBrowseCategory.ALL_QUESTIONS
    val resolvedLegacyCat = legacyCat ?: _uiState.value.selectedCategory

    stopTimer()
    val validQuestionMap = resolvedQuestions.associateBy { it.id }
    val sanitizedAnswers = saved.selectedAnswers.filter { (qId, idx) ->
      val q = validQuestionMap[qId]
      q != null && idx in q.options.indices
    }
    val difficultyFilter = QuizZoneDifficulty.entries.firstOrNull { it.name == saved.difficultyFilterName }
    val safeTotalDuration = saved.totalDurationSeconds.coerceAtLeast(60)
    val safeRemaining = saved.remainingSeconds.coerceIn(1, safeTotalDuration)

    val topics = if (useBrowseMode) {
      repository.topicsForBrowseCategory(browseCategory)
    } else {
      repository.topicsForCategory(resolvedLegacyCat)
    }
    val resolvedTopic = repository.resolveTopicMatch(saved.topicFilter, topics)
    val basePool = if (useBrowseMode) {
      repository.questionsForBrowseCategory(browseCategory)
    } else {
      repository.questionsForCategory(resolvedLegacyCat)
    }
    val matches = if (useBrowseMode) {
      repository.filterQuestions(browseCategory, resolvedTopic, difficultyFilter, "")
    } else {
      repository.filterQuestionsForLegacyCategory(resolvedLegacyCat, resolvedTopic, difficultyFilter, "")
    }
    val diffPool = if (useBrowseMode) {
      repository.filterQuestions(browseCategory, resolvedTopic, null, "")
    } else {
      repository.filterQuestionsForLegacyCategory(resolvedLegacyCat, resolvedTopic, null, "")
    }

    _uiState.update { state ->
      state.copy(
        stage = QuizZoneStage.ACTIVE,
        isBrowseMode = useBrowseMode,
        isSimplePracticeMode = false,
        selectedBrowseCategory = browseCategory,
        selectedCategory = resolvedLegacyCat,
        questionSearchQuery = "",
        availableTopics = topics,
        selectedTopic = resolvedTopic,
        selectedDifficulty = difficultyFilter,
        matchingQuestions = matches,
        difficultyCounts = repository.countByDifficulty(diffPool),
        totalInSelectedCategory = basePool.size,
        availableMatchingCount = matches.size,
        requestedCount = resolvedQuestions.size,
        randomizeQuestions = saved.randomizeQuestions,
        activeQuestions = resolvedQuestions,
        currentIndex = saved.currentIndex.coerceIn(0, resolvedQuestions.lastIndex),
        selectedAnswers = sanitizedAnswers,
        totalDurationSeconds = safeTotalDuration,
        remainingSeconds = safeRemaining,
        activeSessionId = saved.sessionId,
        activeSessionStartedAtMillis = saved.startedAtMillis,
        showSubmitConfirmDialog = false,
        filterHintMessage = null,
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
    val state = _uiState.value
    if (state.stage != QuizZoneStage.ACTIVE) return
    val question = state.currentQuestion ?: return
    if (optionIndex !in question.options.indices) return
    // Lock answer once chosen so immediate feedback ("Correct Answer" / solution) cannot be gamed
    if (state.selectedAnswers.containsKey(question.id)) return
    _uiState.update { current ->
      if (
        current.stage != QuizZoneStage.ACTIVE ||
        current.currentQuestion?.id != question.id ||
        current.selectedAnswers.containsKey(question.id)
      ) {
        current
      } else {
        current.copy(
          selectedAnswers = current.selectedAnswers + (question.id to optionIndex)
        )
      }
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
    resumeCountdownForLifecycle()
  }

  fun confirmSubmitQuiz(timedOut: Boolean = false) {
    stopTimer()
    var evaluatedResult: QuizZoneResultRecord? = null

    _uiState.update { current ->
      if (current.stage != QuizZoneStage.ACTIVE || current.activeQuestions.isEmpty()) {
        evaluatedResult = null
        current
      } else {
        val timeTaken = (current.totalDurationSeconds - current.remainingSeconds)
          .coerceIn(0, current.totalDurationSeconds)
        val result = if (current.isBrowseMode) {
          repository.evaluateQuizForBrowse(
            sessionId = current.activeSessionId.ifBlank { UUID.randomUUID().toString() },
            browseCategory = current.selectedBrowseCategory,
            topicFilter = current.selectedTopic,
            difficultyFilter = current.selectedDifficulty,
            questions = current.activeQuestions,
            selectedAnswers = current.selectedAnswers,
            timeTakenSeconds = timeTaken,
            timedOut = timedOut
          )
        } else {
          repository.evaluateQuiz(
            sessionId = current.activeSessionId.ifBlank { UUID.randomUUID().toString() },
            category = current.selectedCategory,
            topicFilter = current.selectedTopic,
            difficultyFilter = current.selectedDifficulty,
            questions = current.activeQuestions,
            selectedAnswers = current.selectedAnswers,
            timeTakenSeconds = timeTaken,
            timedOut = timedOut
          )
        }
        evaluatedResult = result
        val updatedHistory = if (current.history.any { it.sessionId == result.sessionId }) {
          current.history
        } else {
          listOf(result) + current.history
        }
        current.copy(
          stage = QuizZoneStage.RESULT,
          showSubmitConfirmDialog = false,
          latestResult = result,
          reviewFilter = QuizReviewFilter.ALL,
          history = updatedHistory,
          savedInProgressSession = null,
          categoryProgress = repository.computeCategoryProgress(updatedHistory),
          browseCategoryStats = repository.computeBrowseCategoryStats(updatedHistory),
          statusMessage = if (timedOut) "Time's up! Your quiz has been submitted automatically." else null
        )
      }
    }

    val result = evaluatedResult ?: return
    store?.let { s ->
      viewModelScope.launch { s.appendResultAndClearSession(result) }
    }
    onQuizCompletedListener?.invoke(result)
  }

  fun retakeLastQuiz() {
    val latest = _uiState.value.latestResult
    if (latest != null) {
      applyRecordContext(latest, nextStage = null)
    }
    startConfiguredQuiz()
  }

  fun openHistoryResultReview(record: QuizZoneResultRecord) {
    stopTimer()
    applyRecordContext(record, nextStage = QuizZoneStage.RESULT)
  }

  private fun applyRecordContext(record: QuizZoneResultRecord, nextStage: QuizZoneStage?) {
    val exactBrowseCat = QuizZoneBrowseCategory.entries.firstOrNull { it.id == record.categoryId }
    val legacyCat = QuizZoneCategory.fromId(record.categoryId)
    val useBrowseMode = resolveUseBrowseMode(record.categoryId, _uiState.value.isBrowseMode)
    val browseCat = exactBrowseCat ?: QuizZoneBrowseCategory.fromId(record.categoryId) ?: QuizZoneBrowseCategory.ALL_QUESTIONS
    val resolvedLegacyCat = legacyCat ?: _uiState.value.selectedCategory

    val topics = if (useBrowseMode) {
      repository.topicsForBrowseCategory(browseCat)
    } else {
      repository.topicsForCategory(resolvedLegacyCat)
    }
    val topic = repository.resolveTopicMatch(record.topicFilter, topics)
    val diff = QuizZoneDifficulty.entries.firstOrNull {
      it.label.equals(record.difficultyFilterLabel, ignoreCase = true)
    }
    val basePool = if (useBrowseMode) {
      repository.questionsForBrowseCategory(browseCat)
    } else {
      repository.questionsForCategory(resolvedLegacyCat)
    }
    val matches = if (useBrowseMode) {
      repository.filterQuestions(browseCat, topic, diff, "")
    } else {
      repository.filterQuestionsForLegacyCategory(resolvedLegacyCat, topic, diff, "")
    }
    val diffPool = if (useBrowseMode) {
      repository.filterQuestions(browseCat, topic, null, "")
    } else {
      repository.filterQuestionsForLegacyCategory(resolvedLegacyCat, topic, null, "")
    }

    _uiState.update { state ->
      state.copy(
        stage = nextStage ?: state.stage,
        isBrowseMode = useBrowseMode,
        selectedBrowseCategory = browseCat,
        selectedCategory = resolvedLegacyCat,
        questionSearchQuery = "",
        availableTopics = topics,
        selectedTopic = topic,
        selectedDifficulty = diff,
        matchingQuestions = matches,
        difficultyCounts = repository.countByDifficulty(diffPool),
        totalInSelectedCategory = basePool.size,
        availableMatchingCount = matches.size,
        requestedCount = if (matches.isEmpty()) 0 else record.totalQuestions.coerceIn(1, matches.size),
        latestResult = if (nextStage == QuizZoneStage.RESULT) record else state.latestResult,
        reviewFilter = if (nextStage == QuizZoneStage.RESULT) QuizReviewFilter.ALL else state.reviewFilter,
        filterHintMessage = null,
        statusMessage = null
      )
    }
  }

  private fun resolveUseBrowseMode(categoryId: String, currentIsBrowseMode: Boolean): Boolean {
    val exactBrowseCat = QuizZoneBrowseCategory.entries.firstOrNull { it.id == categoryId }
    val exactLegacyCat = QuizZoneCategory.entries.firstOrNull { it.id == categoryId }
    return when {
      exactBrowseCat != null && exactLegacyCat == null -> true
      exactLegacyCat != null && exactBrowseCat == null -> false
      exactBrowseCat != null && exactLegacyCat != null -> currentIsBrowseMode
      QuizZoneCategory.fromId(categoryId) != null -> false
      else -> true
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
    lastAppliedInitialCategoryId = null
    _uiState.update {
      it.copy(
        stage = QuizZoneStage.HUB,
        hubTab = tab,
        showSubmitConfirmDialog = false,
        filterHintMessage = null,
        statusMessage = null
      )
    }
  }

  fun handleBackAction(): Boolean {
    return when (_uiState.value.stage) {
      QuizZoneStage.ACTIVE -> {
        val wasSimple = _uiState.value.isSimplePracticeMode
        if (!wasSimple) {
          persistActiveSessionSnapshot()
        }
        stopTimer()
        _uiState.update {
          it.copy(
            stage = QuizZoneStage.HUB,
            isSimplePracticeMode = false,
            showSubmitConfirmDialog = false,
            statusMessage = if (wasSimple) null else "Quiz progress saved — tap Resume Quiz anytime."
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
        browseCategoryStats = repository.computeBrowseCategoryStats(emptyList()),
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
    val generation = ++timerGeneration
    timerJob = viewModelScope.launch {
      try {
        while (isActive && generation == timerGeneration && _uiState.value.stage == QuizZoneStage.ACTIVE) {
          delay(timerTickMillis)
          if (generation != timerGeneration) break
          if (_uiState.value.stage == QuizZoneStage.ACTIVE && !_uiState.value.showSubmitConfirmDialog) {
            tickOneSecond()
          }
        }
      } catch (e: CancellationException) {
        throw e
      }
    }
  }

  fun pauseCountdownForLifecycle() {
    if (_uiState.value.stage == QuizZoneStage.ACTIVE) {
      persistActiveSessionSnapshot()
    }
    stopTimer()
  }

  fun resumeCountdownForLifecycle() {
    val state = _uiState.value
    if (
      state.stage != QuizZoneStage.ACTIVE ||
      state.isSimplePracticeMode ||
      state.activeQuestions.isEmpty() ||
      state.showSubmitConfirmDialog
    ) {
      return
    }
    if (state.remainingSeconds <= 0) {
      confirmSubmitQuiz(timedOut = true)
      return
    }
    if (timerJob?.isActive != true) {
      startCountdownTimer()
    }
  }

  private fun stopTimer() {
    timerGeneration++
    timerJob?.cancel()
    timerJob = null
  }

  private fun persistActiveSessionSnapshot() {
    val state = _uiState.value
    if (state.stage != QuizZoneStage.ACTIVE || state.isSimplePracticeMode || state.activeQuestions.isEmpty()) return
    val snapshot = InProgressQuizSession(
      sessionId = state.activeSessionId,
      categoryId = if (state.isBrowseMode) state.selectedBrowseCategory.id else state.selectedCategory.id,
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

  private fun computeBasePool(state: QuizZoneUiState): List<QuizZoneQuestion> =
    if (state.isBrowseMode) {
      repository.questionsForBrowseCategory(state.selectedBrowseCategory)
    } else {
      repository.questionsForCategory(state.selectedCategory)
    }

  private fun computeMatches(
    state: QuizZoneUiState,
    topic: String,
    difficulty: QuizZoneDifficulty?,
    searchQuery: String
  ): List<QuizZoneQuestion> =
    if (state.isBrowseMode) {
      repository.filterQuestions(
        browseCategory = state.selectedBrowseCategory,
        topicFilter = topic,
        difficultyFilter = difficulty,
        searchQuery = searchQuery
      )
    } else {
      repository.filterQuestionsForLegacyCategory(
        category = state.selectedCategory,
        topicFilter = topic,
        difficultyFilter = difficulty,
        searchQuery = searchQuery
      )
    }

  private fun adjustedRequestedCount(current: Int, available: Int): Int = when {
    available <= 0 -> 0
    current <= 0 -> minOf(10, available)
    else -> current.coerceIn(1, available)
  }

  override fun onCleared() {
    stopTimer()
    super.onCleared()
  }

  companion object {
    const val BROWSE_PAGE_SIZE = 25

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
