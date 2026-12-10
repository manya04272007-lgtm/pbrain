package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import androidx.compose.runtime.Immutable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ai.AudioRecorderHelper
import com.example.ai.FirebaseInterviewAiGateway
import com.example.ai.GeminiErrorKind
import com.example.ai.INTERVIEW_MODEL_ID
import com.example.ai.InterviewAiGateway
import com.example.ai.MAX_AI_RETRY_ATTEMPTS
import com.example.ai.classifyGeminiError
import com.example.ai.executeWithExponentialBackoff
import com.example.data.InterviewPrepDataStore
import com.example.data.InterviewPrepRepository
import com.example.data.interviewdb.InterviewPrepCacheRepository
import com.example.model.AptitudePracticeQuestion
import com.example.model.CompilerLanguage
import com.example.model.InterviewCodingChallenge
import com.example.model.InterviewDifficulty
import com.example.model.InterviewEvaluationResult
import com.example.model.InterviewHistoryEntry
import com.example.model.InterviewPrepProgressData
import com.example.model.InterviewPrepQuestion
import com.example.model.InterviewPrepTab
import com.example.model.MockInterviewTurn
import com.example.network.CodeExecutionResult
import com.example.network.Judge0CompilerService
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
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout

private const val CODING_EXEC_TIMEOUT_MS = 45_000L

@Immutable
data class InterviewPrepUiState(
  val activeTab: InterviewPrepTab = InterviewPrepTab.TECHNICAL,
  val selectedDifficulty: InterviewDifficulty? = null,
  val selectedTopic: String = "All",
  val technicalList: List<InterviewPrepQuestion> = InterviewPrepRepository.technicalQuestions,
  val hrList: List<InterviewPrepQuestion> = InterviewPrepRepository.hrQuestions,
  val aptitudeList: List<AptitudePracticeQuestion> = InterviewPrepRepository.aptitudeQuestions,
  val codingList: List<InterviewCodingChallenge> = InterviewPrepRepository.codingChallenges,
  val draftAnswers: Map<String, String> = emptyMap(),
  val evaluationsByQuestionId: Map<String, InterviewEvaluationResult> = emptyMap(),
  val evaluatingQuestionIds: Set<String> = emptySet(),
  val revealedModelAnswerIds: Set<String> = emptySet(),
  val aptitudeSelectedOptions: Map<String, Int> = emptyMap(),
  val aptitudeSubmittedIds: Set<String> = emptySet(),
  val activeCodingId: String = InterviewPrepRepository.codingChallenges.firstOrNull()?.id.orEmpty(),
  val selectedCodingLang: CompilerLanguage = CompilerLanguage.PYTHON,
  val codingDrafts: Map<String, String> = emptyMap(),
  val codingOutputs: Map<String, CodeExecutionResult> = emptyMap(),
  val codingPassedIds: Set<String> = emptySet(),
  val isCodingRunning: Boolean = false,
  val codingCacheNotice: String? = null,
  val revealedCodingSolutions: Set<String> = emptySet(),
  val revealedCodingHints: Set<String> = emptySet(),
  val mockRound: String = "Technical & DSA",
  val mockRole: String = "Software Engineer",
  val mockDifficulty: InterviewDifficulty = InterviewDifficulty.INTERMEDIATE,
  val mockTurns: List<MockInterviewTurn> = emptyList(),
  val currentMockQuestion: String? = null,
  val mockDraftAnswer: String = "",
  val isMockLoading: Boolean = false,
  val isVoiceRecording: Boolean = false,
  val isVoiceTranscribing: Boolean = false,
  val voiceRecordingTargetQuestionId: String? = null,
  val mockErrorMessage: String? = null,
  val mockErrorKind: GeminiErrorKind? = null,
  val mockCacheNotice: String? = null,
  val configuredMockModel: String = INTERVIEW_MODEL_ID,
  val cachedMockQuestionsCount: Int = 0,
  val progress: InterviewPrepProgressData = InterviewPrepProgressData()
)

class InterviewPrepViewModel(
  application: Application,
  private val aiGateway: InterviewAiGateway = FirebaseInterviewAiGateway(),
  private val codeExecutor: suspend (CompilerLanguage, String, String) -> CodeExecutionResult = { lang, code, stdin ->
    Judge0CompilerService.executeProgram(language = lang, code = code, stdin = stdin)
  },
  private val dataStore: InterviewPrepDataStore? = InterviewPrepDataStore(application),
  private val recorderFactory: (() -> AudioRecorderHelper)? = null,
  private val cacheRepository: InterviewPrepCacheRepository? = InterviewPrepCacheRepository.getInstance(application),
  private val retryDelayFn: suspend (Long) -> Unit = { delay(it) }
) : AndroidViewModel(application) {

  constructor(application: Application) : this(
    application = application,
    aiGateway = FirebaseInterviewAiGateway(),
    codeExecutor = { lang, code, stdin ->
      Judge0CompilerService.executeProgram(language = lang, code = code, stdin = stdin)
    },
    dataStore = InterviewPrepDataStore(application),
    recorderFactory = null
  )

  private sealed interface PendingMockAction {
    data object StartOrNextQuestion : PendingMockAction
    data class SubmitAnswer(
      val question: String,
      val answer: String,
      val viaVoice: Boolean
    ) : PendingMockAction
  }

  companion object {
    fun provideFactory(context: Context): ViewModelProvider.Factory {
      val app = context.applicationContext as Application
      return object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return InterviewPrepViewModel(app) as T
        }
      }
    }
  }

  private val _uiState = MutableStateFlow(
    InterviewPrepUiState(configuredMockModel = aiGateway.configuredModelId)
  )
  val uiState: StateFlow<InterviewPrepUiState> = _uiState.asStateFlow()

  private var audioRecorderHelper: AudioRecorderHelper? = null
  private var mockJob: Job? = null
  private var voiceTranscribeJob: Job? = null
  private var lastFailedMockAction: PendingMockAction? = null

  val technicalQuestions: List<InterviewPrepQuestion>
    get() = _uiState.value.technicalList
  val hrQuestions: List<InterviewPrepQuestion>
    get() = _uiState.value.hrList
  val aptitudeQuestions: List<AptitudePracticeQuestion>
    get() = _uiState.value.aptitudeList
  val codingChallenges: List<InterviewCodingChallenge>
    get() = _uiState.value.codingList

  init {
    if (dataStore != null) {
      viewModelScope.launch {
        dataStore.progressFlow
          .catch {
            val cached = cacheRepository?.getCachedProgressSnapshot() ?: InterviewPrepProgressData()
            emit(cached)
          }
          .collect { saved ->
            _uiState.update { it.copy(progress = saved) }
          }
      }
    }
    if (cacheRepository != null) {
      viewModelScope.launch(Dispatchers.IO) {
        cacheRepository.ensureSeeded()
      }
      viewModelScope.launch {
        cacheRepository.technicalQuestionsFlow.collect { list ->
          if (list.isNotEmpty()) _uiState.update { it.copy(technicalList = list) }
        }
      }
      viewModelScope.launch {
        cacheRepository.hrQuestionsFlow.collect { list ->
          if (list.isNotEmpty()) _uiState.update { it.copy(hrList = list) }
        }
      }
      viewModelScope.launch {
        cacheRepository.aptitudeQuestionsFlow.collect { list ->
          if (list.isNotEmpty()) _uiState.update { it.copy(aptitudeList = list) }
        }
      }
      viewModelScope.launch {
        cacheRepository.codingChallengesFlow.collect { list ->
          if (list.isNotEmpty()) _uiState.update { it.copy(codingList = list) }
        }
      }
      viewModelScope.launch {
        cacheRepository.cachedMockQuestionsCountFlow.collect { count ->
          _uiState.update { it.copy(cachedMockQuestionsCount = count) }
        }
      }
      viewModelScope.launch {
        cacheRepository.cachedCodingOutputsFlow.collect { cachedOutputs ->
          if (cachedOutputs.isNotEmpty()) {
            _uiState.update { cur ->
              cur.copy(codingOutputs = cachedOutputs + cur.codingOutputs)
            }
          }
        }
      }
    }
  }

  fun selectTab(tab: InterviewPrepTab) {
    _uiState.update { it.copy(activeTab = tab, selectedTopic = "All") }
  }

  fun selectDifficulty(difficulty: InterviewDifficulty?) {
    _uiState.update { it.copy(selectedDifficulty = difficulty) }
  }

  fun selectTopic(topic: String) {
    _uiState.update { it.copy(selectedTopic = topic) }
  }

  fun availableTopicsForActiveTab(): List<String> {
    val state = _uiState.value
    val raw = when (state.activeTab) {
      InterviewPrepTab.TECHNICAL -> state.technicalList.map { it.topic }
      InterviewPrepTab.HR -> state.hrList.map { it.topic }
      InterviewPrepTab.APTITUDE -> state.aptitudeList.map { it.topic }
      InterviewPrepTab.CODING -> state.codingList.map { it.topic }
      else -> emptyList()
    }
    return listOf("All") + raw.distinct()
  }

  fun filteredTextQuestions(tab: InterviewPrepTab): List<InterviewPrepQuestion> {
    val state = _uiState.value
    val source = if (tab == InterviewPrepTab.HR) state.hrList else state.technicalList
    return source.filter { q ->
      (state.selectedDifficulty == null || q.difficulty == state.selectedDifficulty) &&
        (state.selectedTopic == "All" || q.topic == state.selectedTopic)
    }
  }

  fun filteredAptitudeQuestions(): List<AptitudePracticeQuestion> {
    val state = _uiState.value
    return state.aptitudeList.filter { q ->
      (state.selectedDifficulty == null || q.difficulty == state.selectedDifficulty) &&
        (state.selectedTopic == "All" || q.topic == state.selectedTopic)
    }
  }

  fun filteredCodingChallenges(): List<InterviewCodingChallenge> {
    val state = _uiState.value
    return state.codingList.filter { c ->
      (state.selectedDifficulty == null || c.difficulty == state.selectedDifficulty) &&
        (state.selectedTopic == "All" || c.topic == state.selectedTopic)
    }
  }

  fun onDraftAnswerChanged(questionId: String, text: String) {
    _uiState.update { it.copy(draftAnswers = it.draftAnswers + (questionId to text)) }
  }

  fun toggleRevealModelAnswer(questionId: String) {
    _uiState.update { state ->
      val next = state.revealedModelAnswerIds.toMutableSet()
      if (!next.add(questionId)) next.remove(questionId)
      state.copy(revealedModelAnswerIds = next)
    }
  }

  fun evaluatePracticeAnswer(question: InterviewPrepQuestion, useAiFeedback: Boolean = false) {
    val draft = _uiState.value.draftAnswers[question.id].orEmpty().trim()
    if (draft.isBlank()) return

    if (!useAiFeedback) {
      val eval = InterviewPrepRepository.evaluateStructuredTextAnswer(question, draft)
      applyQuestionEvaluation(question, eval)
      return
    }

    if (_uiState.value.evaluatingQuestionIds.contains(question.id)) return
    _uiState.update { it.copy(evaluatingQuestionIds = it.evaluatingQuestionIds + question.id) }
    viewModelScope.launch {
      try {
        val eval = if (cacheRepository != null) {
          cacheRepository.evaluateAnswerWithCache(
            aiGateway = aiGateway,
            roundType = question.tab.label,
            targetRole = "Software Engineering Candidate",
            difficulty = question.difficulty,
            questionText = question.question,
            candidateAnswer = draft,
            knownQuestion = question,
            delayFn = retryDelayFn
          ).evaluation
        } else {
          try {
            val maxAttempts = if (aiGateway.handlesRetry) 1 else MAX_AI_RETRY_ATTEMPTS
            executeWithExponentialBackoff(maxAttempts = maxAttempts, delayFn = retryDelayFn) {
              aiGateway.evaluateAnswer(
                roundType = question.tab.label,
                targetRole = "Software Engineering Candidate",
                difficulty = question.difficulty,
                question = question.question,
                candidateAnswer = draft
              )
            }
          } catch (e: CancellationException) {
            throw e
          } catch (_: Exception) {
            InterviewPrepRepository.evaluateStructuredTextAnswer(question, draft)
          }
        }
        applyQuestionEvaluation(question, eval)
      } finally {
        _uiState.update { it.copy(evaluatingQuestionIds = it.evaluatingQuestionIds - question.id) }
      }
    }
  }

  private fun applyQuestionEvaluation(
    question: InterviewPrepQuestion,
    eval: InterviewEvaluationResult
  ) {
    _uiState.update { state ->
      val newHistory = listOf(
        InterviewHistoryEntry(
          id = "hist_${question.id}_${System.currentTimeMillis()}",
          categoryLabel = question.tab.label,
          topic = question.topic,
          difficultyLabel = question.difficulty.label,
          questionTitle = question.question,
          scorePercent = eval.scorePercent,
          passed = eval.scorePercent >= 60,
          feedbackSummary = eval.verdict
        )
      ) + state.progress.history
      val updatedProgress = state.progress.copy(
        completedQuestionIds = state.progress.completedQuestionIds + question.id,
        practiceScoreSum = state.progress.practiceScoreSum + eval.scorePercent,
        practiceEvaluationsCount = state.progress.practiceEvaluationsCount + 1,
        history = newHistory.take(50)
      )
      persistProgress(updatedProgress)
      state.copy(
        evaluationsByQuestionId = state.evaluationsByQuestionId + (question.id to eval),
        revealedModelAnswerIds = state.revealedModelAnswerIds + question.id,
        progress = updatedProgress
      )
    }
  }

  fun selectAptitudeOption(questionId: String, optionIndex: Int) {
    if (_uiState.value.aptitudeSubmittedIds.contains(questionId)) return
    _uiState.update {
      it.copy(aptitudeSelectedOptions = it.aptitudeSelectedOptions + (questionId to optionIndex))
    }
  }

  fun submitAptitudeAnswer(question: AptitudePracticeQuestion) {
    val selected = _uiState.value.aptitudeSelectedOptions[question.id] ?: return
    val isCorrect = selected == question.correctIndex
    _uiState.update { state ->
      val prevAttempted = state.progress.aptitudeAttemptedIds
      val prevCorrect = state.progress.aptitudeCorrectIds
      val newCorrect = if (isCorrect) prevCorrect + question.id else prevCorrect
      val entry = InterviewHistoryEntry(
        id = "hist_${question.id}_${System.currentTimeMillis()}",
        categoryLabel = "Aptitude",
        topic = question.topic,
        difficultyLabel = question.difficulty.label,
        questionTitle = question.question,
        scorePercent = if (isCorrect) 100 else 0,
        passed = isCorrect,
        feedbackSummary = if (isCorrect) "Solved accurately" else "Reviewed correct formula"
      )
      val updatedProgress = state.progress.copy(
        completedQuestionIds = state.progress.completedQuestionIds + question.id,
        aptitudeAttemptedIds = prevAttempted + question.id,
        aptitudeCorrectIds = newCorrect,
        history = (listOf(entry) + state.progress.history).take(50)
      )
      persistProgress(updatedProgress)
      state.copy(
        aptitudeSubmittedIds = state.aptitudeSubmittedIds + question.id,
        progress = updatedProgress
      )
    }
  }

  fun retryAptitudeQuestion(questionId: String) {
    _uiState.update { state ->
      state.copy(
        aptitudeSubmittedIds = state.aptitudeSubmittedIds - questionId,
        aptitudeSelectedOptions = state.aptitudeSelectedOptions - questionId
      )
    }
  }

  fun selectCodingChallenge(challengeId: String) {
    _uiState.update { it.copy(activeCodingId = challengeId) }
  }

  fun selectCodingLanguage(lang: CompilerLanguage) {
    _uiState.update { it.copy(selectedCodingLang = lang) }
  }

  fun currentCodingCode(challenge: InterviewCodingChallenge): String {
    val state = _uiState.value
    val key = "${challenge.id}_${state.selectedCodingLang.id}"
    return state.codingDrafts[key]
      ?: challenge.starterCodeByLang[state.selectedCodingLang]
      ?: challenge.starterCodeByLang[CompilerLanguage.PYTHON].orEmpty()
  }

  fun updateCodingDraft(challengeId: String, code: String) {
    val state = _uiState.value
    val key = "${challengeId}_${state.selectedCodingLang.id}"
    _uiState.update { it.copy(codingDrafts = it.codingDrafts + (key to code)) }
  }

  fun toggleCodingHint(challengeId: String) {
    _uiState.update { state ->
      val next = state.revealedCodingHints.toMutableSet()
      if (!next.add(challengeId)) next.remove(challengeId)
      state.copy(revealedCodingHints = next)
    }
  }

  fun toggleCodingSolution(challengeId: String) {
    _uiState.update { state ->
      val next = state.revealedCodingSolutions.toMutableSet()
      if (!next.add(challengeId)) next.remove(challengeId)
      state.copy(revealedCodingSolutions = next)
    }
  }

  fun runCodingChallenge(challenge: InterviewCodingChallenge) {
    val lang = _uiState.value.selectedCodingLang
    val source = currentCodingCode(challenge)
    if (source.isBlank() || _uiState.value.isCodingRunning) return

    _uiState.update { it.copy(isCodingRunning = true, codingCacheNotice = null) }
    viewModelScope.launch {
      try {
        var usedCachedFallback = false
        var fallbackNotice: String? = null

        val result = try {
          withContext(Dispatchers.IO) {
            withTimeout(CODING_EXEC_TIMEOUT_MS) {
              codeExecutor(lang, source, "")
            }
          }
        } catch (e: TimeoutCancellationException) {
          val cached = cacheRepository?.getCachedCodingOutput(challenge.id)
          if (cached != null) {
            usedCachedFallback = true
            fallbackNotice = "Compiler request timed out — loaded last Room-cached output for this challenge."
            cached
          } else {
            CodeExecutionResult(
              success = false,
              language = lang,
              compilerVersion = lang.defaultCompilerVersion,
              statusId = 0,
              statusDescription = "Execution Timed Out",
              output = "Network execution timed out after 45s. Please try again when connectivity improves."
            )
          }
        } catch (e: CancellationException) {
          throw e
        } catch (e: Exception) {
          val cached = cacheRepository?.getCachedCodingOutput(challenge.id)
          if (cached != null) {
            usedCachedFallback = true
            fallbackNotice = "Network error (${e.message?.take(40) ?: "offline"}) — loaded last Room-cached run output."
            cached
          } else {
            CodeExecutionResult(
              success = false,
              language = lang,
              compilerVersion = lang.defaultCompilerVersion,
              statusId = 0,
              statusDescription = "Execution Error",
              output = e.message ?: "Failed to execute solution"
            )
          }
        }

        if (!usedCachedFallback && result.success && cacheRepository != null) {
          cacheRepository.saveCodingExecutionResult(
            challengeId = challenge.id,
            language = lang,
            draftCode = source,
            result = result
          )
        }

        val normalizedOut = result.output.trim()
        val expectedOut = challenge.sampleOutput.trim()
        val passed = !usedCachedFallback && result.success && normalizedOut.contains(expectedOut)

        _uiState.update { state ->
          val nextPassed = if (passed) state.codingPassedIds + challenge.id else state.codingPassedIds
          val entry = if (!usedCachedFallback) {
            InterviewHistoryEntry(
              id = "hist_${challenge.id}_${System.currentTimeMillis()}",
              categoryLabel = "Coding (${lang.displayName})",
              topic = challenge.topic,
              difficultyLabel = challenge.difficulty.label,
              questionTitle = challenge.title,
              scorePercent = if (passed) 100 else 40,
              passed = passed,
              feedbackSummary = if (passed) "Expected output matched ($expectedOut)" else "Output mismatch — review edge cases"
            )
          } else {
            null
          }
          val updatedProgress = if (entry != null) {
            state.progress.copy(
              completedQuestionIds = if (passed) state.progress.completedQuestionIds + challenge.id else state.progress.completedQuestionIds,
              codingSolvedIds = if (passed) state.progress.codingSolvedIds + challenge.id else state.progress.codingSolvedIds,
              history = (listOf(entry) + state.progress.history).take(50)
            ).also { persistProgress(it) }
          } else {
            state.progress
          }
          state.copy(
            isCodingRunning = false,
            codingCacheNotice = fallbackNotice,
            codingOutputs = state.codingOutputs + (challenge.id to result),
            codingPassedIds = nextPassed,
            progress = updatedProgress
          )
        }
      } catch (e: CancellationException) {
        _uiState.update { it.copy(isCodingRunning = false) }
        throw e
      }
    }
  }

  fun setMockRound(round: String) {
    if (_uiState.value.isMockLoading) return
    _uiState.update { it.copy(mockRound = round, mockErrorMessage = null, mockErrorKind = null) }
  }

  fun setMockRole(role: String) {
    if (_uiState.value.isMockLoading) return
    _uiState.update { it.copy(mockRole = role, mockErrorMessage = null, mockErrorKind = null) }
  }

  fun setMockDifficulty(difficulty: InterviewDifficulty) {
    if (_uiState.value.isMockLoading) return
    _uiState.update { it.copy(mockDifficulty = difficulty, mockErrorMessage = null, mockErrorKind = null) }
  }

  fun onMockDraftChanged(text: String) {
    _uiState.update { it.copy(mockDraftAnswer = text, mockErrorMessage = null, mockErrorKind = null) }
  }

  fun startAiMockInterview() {
    val state = _uiState.value
    if (mockJob?.isActive == true || state.isMockLoading) return
    val priorPrompts = state.mockTurns
      .filter { it.isInterviewer && it.evaluation == null }
      .map { it.text }

    // Preserve ongoing mockTurns, currentMockQuestion, draft answer, and progress until request succeeds
    _uiState.update {
      it.copy(
        isMockLoading = true,
        mockErrorMessage = null,
        mockErrorKind = null,
        mockCacheNotice = null
      )
    }

    mockJob = viewModelScope.launch {
      try {
        val question = if (cacheRepository != null) {
          cacheRepository.generateMockQuestionOnlineAndCache(
            aiGateway = aiGateway,
            roundType = state.mockRound,
            targetRole = state.mockRole,
            difficulty = state.mockDifficulty,
            previousQuestions = priorPrompts,
            delayFn = retryDelayFn
          )
        } else {
          val maxAttempts = if (aiGateway.handlesRetry) 1 else MAX_AI_RETRY_ATTEMPTS
          executeWithExponentialBackoff(
            maxAttempts = maxAttempts,
            delayFn = retryDelayFn
          ) {
            aiGateway.generateMockQuestion(
              roundType = state.mockRound,
              targetRole = state.mockRole,
              difficulty = state.mockDifficulty,
              previousQuestions = priorPrompts
            )
          }
        }
        lastFailedMockAction = null
        val turn = MockInterviewTurn(
          id = "turn_${System.currentTimeMillis()}",
          isInterviewer = true,
          text = question
        )
        _uiState.update {
          it.copy(
            isMockLoading = false,
            currentMockQuestion = question,
            mockErrorMessage = null,
            mockErrorKind = null,
            mockTurns = listOf(turn)
          )
        }
      } catch (e: TimeoutCancellationException) {
        val classified = classifyGeminiError(e)
        lastFailedMockAction = PendingMockAction.StartOrNextQuestion
        _uiState.update {
          it.copy(
            isMockLoading = false,
            mockErrorKind = classified.errorKind,
            mockErrorMessage = classified.userFriendlyMessage
          )
        }
      } catch (e: CancellationException) {
        _uiState.update { it.copy(isMockLoading = false) }
        throw e
      } catch (e: Exception) {
        val classified = classifyGeminiError(e)
        lastFailedMockAction = PendingMockAction.StartOrNextQuestion
        _uiState.update {
          it.copy(
            isMockLoading = false,
            mockErrorKind = classified.errorKind,
            mockErrorMessage = classified.userFriendlyMessage
          )
        }
      }
    }
  }

  fun submitMockAnswer(viaVoice: Boolean = false) {
    val state = _uiState.value
    if (mockJob?.isActive == true || state.isMockLoading) return
    val question = state.currentMockQuestion ?: return
    val answer = state.mockDraftAnswer.trim()
    if (answer.isBlank()) return

    // Preserve mockDraftAnswer, mockTurns, currentMockQuestion, and progress while evaluating
    _uiState.update {
      it.copy(
        isMockLoading = true,
        mockErrorMessage = null,
        mockErrorKind = null,
        mockCacheNotice = null
      )
    }

    mockJob = viewModelScope.launch {
      try {
        val evaluation = if (cacheRepository != null) {
          cacheRepository.evaluateMockAnswerOnlineAndCache(
            aiGateway = aiGateway,
            roundType = state.mockRound,
            targetRole = state.mockRole,
            difficulty = state.mockDifficulty,
            questionText = question,
            candidateAnswer = answer,
            delayFn = retryDelayFn
          )
        } else {
          val maxAttempts = if (aiGateway.handlesRetry) 1 else MAX_AI_RETRY_ATTEMPTS
          executeWithExponentialBackoff(
            maxAttempts = maxAttempts,
            delayFn = retryDelayFn
          ) {
            aiGateway.evaluateAnswer(
              roundType = state.mockRound,
              targetRole = state.mockRole,
              difficulty = state.mockDifficulty,
              question = question,
              candidateAnswer = answer
            )
          }
        }
        lastFailedMockAction = null
        applyMockEvaluationSuccess(
          question = question,
          answer = answer,
          viaVoice = viaVoice,
          evaluation = evaluation,
          cacheNotice = null
        )
      } catch (e: TimeoutCancellationException) {
        val classified = classifyGeminiError(e)
        lastFailedMockAction = PendingMockAction.SubmitAnswer(question, answer, viaVoice)
        _uiState.update {
          it.copy(
            isMockLoading = false,
            mockErrorKind = classified.errorKind,
            mockErrorMessage = classified.userFriendlyMessage
          )
        }
      } catch (e: CancellationException) {
        _uiState.update { it.copy(isMockLoading = false) }
        throw e
      } catch (e: Exception) {
        val classified = classifyGeminiError(e)
        lastFailedMockAction = PendingMockAction.SubmitAnswer(question, answer, viaVoice)
        _uiState.update {
          it.copy(
            isMockLoading = false,
            mockErrorKind = classified.errorKind,
            mockErrorMessage = classified.userFriendlyMessage
          )
        }
      }
    }
  }

  fun retryMockAction() {
    if (mockJob?.isActive == true || _uiState.value.isMockLoading) return
    when (val action = lastFailedMockAction) {
      is PendingMockAction.SubmitAnswer -> {
        if (_uiState.value.mockDraftAnswer.isBlank()) {
          _uiState.update { it.copy(mockDraftAnswer = action.answer) }
        }
        submitMockAnswer(viaVoice = action.viaVoice)
      }
      PendingMockAction.StartOrNextQuestion, null -> startAiMockInterview()
    }
  }

  fun useOfflineMockFallback() {
    val state = _uiState.value
    if (mockJob?.isActive == true || state.isMockLoading) return
    val pendingSubmit = lastFailedMockAction as? PendingMockAction.SubmitAnswer
    val activeQuestion = state.currentMockQuestion
    val currentDraft = state.mockDraftAnswer.trim()

    _uiState.update {
      it.copy(
        isMockLoading = true,
        mockErrorMessage = null,
        mockErrorKind = null
      )
    }

    mockJob = viewModelScope.launch {
      try {
        if (pendingSubmit != null || (activeQuestion != null && currentDraft.isNotBlank())) {
          val qText = pendingSubmit?.question ?: activeQuestion!!
          val ansText = pendingSubmit?.answer ?: currentDraft
          val viaVoice = pendingSubmit?.viaVoice ?: false
          val offlineResult = if (cacheRepository != null) {
            cacheRepository.evaluateMockAnswerOffline(
              roundType = state.mockRound,
              targetRole = state.mockRole,
              difficulty = state.mockDifficulty,
              questionText = qText,
              candidateAnswer = ansText
            )
          } else {
            val wordCount = ansText.split(Regex("\\s+")).count { it.isNotBlank() }
            val score = if (wordCount >= 20) 76 else 58
            com.example.data.interviewdb.CachedEvaluationFetchResult(
              evaluation = InterviewEvaluationResult(
                scorePercent = score,
                verdict = if (score >= 70) "Solid Foundation (Offline Rubric)" else "Needs Deeper Structure (Offline Rubric)",
                strengths = listOf("Captured structured response offline ($wordCount words)."),
                improvements = listOf("Add explicit complexity trade-offs or STAR impact metrics."),
                idealAnswer = "Explain the core design, time/space complexity, and edge case handling concisely.",
                followUpQuestion = "What edge case could break this approach in production?"
              ),
              fromOfflineCache = true,
              statusNotice = "Evaluated offline with local interview rubric."
            )
          }
          lastFailedMockAction = null
          applyMockEvaluationSuccess(
            question = qText,
            answer = ansText,
            viaVoice = viaVoice,
            evaluation = offlineResult.evaluation,
            cacheNotice = offlineResult.statusNotice
          )
        } else {
          val priorPrompts = state.mockTurns
            .filter { it.isInterviewer && it.evaluation == null }
            .map { it.text }
          val offlineQ = if (cacheRepository != null) {
            cacheRepository.getOfflineCachedMockQuestion(
              roundType = state.mockRound,
              difficulty = state.mockDifficulty,
              previousQuestions = priorPrompts
            )
          } else {
            com.example.data.interviewdb.CachedMockQuestionFetchResult(
              question = InterviewPrepRepository.technicalQuestions.first().question,
              fromOfflineCache = true,
              statusNotice = "Loaded offline practice question."
            )
          }
          lastFailedMockAction = null
          val turn = MockInterviewTurn(
            id = "turn_${System.currentTimeMillis()}",
            isInterviewer = true,
            text = offlineQ.question
          )
          _uiState.update {
            it.copy(
              isMockLoading = false,
              currentMockQuestion = offlineQ.question,
              mockCacheNotice = offlineQ.statusNotice,
              mockTurns = listOf(turn)
            )
          }
        }
      } catch (e: CancellationException) {
        _uiState.update { it.copy(isMockLoading = false) }
        throw e
      } catch (e: Exception) {
        val classified = classifyGeminiError(e)
        _uiState.update {
          it.copy(
            isMockLoading = false,
            mockErrorKind = classified.errorKind,
            mockErrorMessage = classified.userFriendlyMessage
          )
        }
      }
    }
  }

  private fun applyMockEvaluationSuccess(
    question: String,
    answer: String,
    viaVoice: Boolean,
    evaluation: InterviewEvaluationResult,
    cacheNotice: String?
  ) {
    val candidateTurn = MockInterviewTurn(
      id = "user_${System.currentTimeMillis()}",
      isInterviewer = false,
      text = answer,
      viaVoice = viaVoice
    )
    val feedbackText = buildString {
      append("${evaluation.verdict} (${evaluation.scorePercent}/100)\n")
      append("Strengths: ${evaluation.strengths.joinToString("; ")}\n")
      append("Improve: ${evaluation.improvements.joinToString("; ")}")
    }
    val evalTurn = MockInterviewTurn(
      id = "eval_${System.currentTimeMillis() + 1}",
      isInterviewer = true,
      text = feedbackText,
      evaluation = evaluation
    )
    val nextQuestion = evaluation.followUpQuestion?.takeIf { it.isNotBlank() } ?: question

    _uiState.update { cur ->
      val entry = InterviewHistoryEntry(
        id = "hist_mock_${System.currentTimeMillis()}",
        categoryLabel = if (viaVoice) "Voice AI Mock" else "AI Mock",
        topic = cur.mockRound,
        difficultyLabel = cur.mockDifficulty.label,
        questionTitle = question,
        scorePercent = evaluation.scorePercent,
        passed = evaluation.scorePercent >= 60,
        feedbackSummary = evaluation.verdict
      )
      val updatedProgress = cur.progress.copy(
        mockSessionsCompleted = cur.progress.mockSessionsCompleted + 1,
        mockScoreSum = cur.progress.mockScoreSum + evaluation.scorePercent,
        history = (listOf(entry) + cur.progress.history).take(50)
      )
      persistProgress(updatedProgress)
      cur.copy(
        isMockLoading = false,
        mockDraftAnswer = "",
        mockErrorMessage = null,
        mockErrorKind = null,
        mockCacheNotice = cacheNotice,
        mockTurns = cur.mockTurns + candidateTurn + evalTurn,
        currentMockQuestion = nextQuestion,
        progress = updatedProgress
      )
    }
  }

  fun startVoiceRecording(targetQuestionId: String? = null) {
    if (_uiState.value.isVoiceRecording || _uiState.value.isVoiceTranscribing || voiceTranscribeJob?.isActive == true) {
      return
    }
    val helper = recorderFactory?.invoke() ?: AudioRecorderHelper(getApplication())
    val started = helper.startRecording()
    if (started.isSuccess) {
      audioRecorderHelper = helper
      _uiState.update {
        it.copy(
          isVoiceRecording = true,
          voiceRecordingTargetQuestionId = targetQuestionId,
          mockErrorMessage = null,
          mockErrorKind = null
        )
      }
    } else {
      helper.stopAndCleanup()
      _uiState.update {
        it.copy(
          isVoiceRecording = false,
          mockErrorMessage = started.exceptionOrNull()?.message ?: "Microphone capture could not start.",
          mockErrorKind = GeminiErrorKind.UNKNOWN
        )
      }
    }
  }

  fun stopVoiceRecordingAndTranscribe() {
    if (voiceTranscribeJob?.isActive == true || _uiState.value.isVoiceTranscribing) return
    val helper = audioRecorderHelper ?: return
    val targetId = _uiState.value.voiceRecordingTargetQuestionId
    _uiState.update { it.copy(isVoiceRecording = false, isVoiceTranscribing = true) }

    voiceTranscribeJob = viewModelScope.launch {
      try {
        val bytesResult = withContext(Dispatchers.IO) { helper.stopRecordingAndReadBytes() }
        audioRecorderHelper = null
        if (bytesResult.isFailure) {
          _uiState.update {
            it.copy(
              isVoiceTranscribing = false,
              mockErrorKind = GeminiErrorKind.UNKNOWN,
              mockErrorMessage = bytesResult.exceptionOrNull()?.message ?: "Audio recording empty."
            )
          }
          return@launch
        }
        val transcript = aiGateway.transcribeAudioAnswer(bytesResult.getOrThrow())
        _uiState.update { state ->
          if (targetId == null) {
            state.copy(
              isVoiceTranscribing = false,
              mockDraftAnswer = transcript
            )
          } else {
            val prev = state.draftAnswers[targetId].orEmpty()
            val merged = if (prev.isBlank()) transcript else "$prev $transcript"
            state.copy(
              isVoiceTranscribing = false,
              draftAnswers = state.draftAnswers + (targetId to merged)
            )
          }
        }
      } catch (e: TimeoutCancellationException) {
        val classified = classifyGeminiError(e)
        _uiState.update {
          it.copy(
            isVoiceTranscribing = false,
            mockErrorKind = classified.errorKind,
            mockErrorMessage = classified.userFriendlyMessage
          )
        }
      } catch (e: CancellationException) {
        _uiState.update { it.copy(isVoiceTranscribing = false) }
        throw e
      } catch (e: Exception) {
        val classified = classifyGeminiError(e)
        _uiState.update {
          it.copy(
            isVoiceTranscribing = false,
            mockErrorKind = classified.errorKind,
            mockErrorMessage = classified.userFriendlyMessage
          )
        }
      }
    }
  }

  fun resetInterviewProgress() {
    val clean = InterviewPrepProgressData()
    persistProgress(clean)
    _uiState.update { it.copy(progress = clean) }
  }

  private fun persistProgress(data: InterviewPrepProgressData) {
    if (dataStore == null && cacheRepository == null) return
    viewModelScope.launch(Dispatchers.IO) {
      dataStore?.saveProgress(data)
      cacheRepository?.saveProgressSnapshot(data)
    }
  }

  override fun onCleared() {
    mockJob?.cancel()
    voiceTranscribeJob?.cancel()
    audioRecorderHelper?.stopAndCleanup()
    audioRecorderHelper = null
    super.onCleared()
  }
}
