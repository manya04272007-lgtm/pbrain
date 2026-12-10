package com.example.data.interviewdb

import android.content.Context
import android.util.Log
import com.example.ai.InterviewAiGateway
import com.example.ai.MAX_AI_RETRY_ATTEMPTS
import com.example.ai.classifyGeminiError
import com.example.ai.executeWithExponentialBackoff
import com.example.data.InterviewPrepRepository
import com.example.model.AptitudePracticeQuestion
import com.example.model.CompilerLanguage
import com.example.model.InterviewCodingChallenge
import com.example.model.InterviewDifficulty
import com.example.model.InterviewEvaluationResult
import com.example.model.InterviewPrepProgressData
import com.example.model.InterviewPrepQuestion
import com.example.model.InterviewPrepTab
import com.example.network.CodeExecutionResult
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

private const val TAG = "InterviewPrepCacheRepo"

data class CachedMockQuestionFetchResult(
  val question: String,
  val fromOfflineCache: Boolean,
  val statusNotice: String? = null
)

data class CachedEvaluationFetchResult(
  val evaluation: InterviewEvaluationResult,
  val fromOfflineCache: Boolean,
  val statusNotice: String? = null
)

class InterviewPrepCacheRepository(
  private val dao: InterviewPrepDao
) {

  private val seedMutex = Mutex()

  private val moshi: Moshi by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
    Moshi.Builder()
      .add(KotlinJsonAdapterFactory())
      .build()
  }

  private val progressAdapter by lazy(LazyThreadSafetyMode.SYNCHRONIZED) {
    moshi.adapter(InterviewPrepProgressData::class.java)
  }

  val technicalQuestionsFlow: Flow<List<InterviewPrepQuestion>> =
    dao.observeTextQuestionsByTab(InterviewPrepTab.TECHNICAL)
      .map { rows -> rows.map { it.toDomainModel() } }
      .catch { emit(InterviewPrepRepository.technicalQuestions) }
      .flowOn(Dispatchers.IO)

  val hrQuestionsFlow: Flow<List<InterviewPrepQuestion>> =
    dao.observeTextQuestionsByTab(InterviewPrepTab.HR)
      .map { rows -> rows.map { it.toDomainModel() } }
      .catch { emit(InterviewPrepRepository.hrQuestions) }
      .flowOn(Dispatchers.IO)

  val aptitudeQuestionsFlow: Flow<List<AptitudePracticeQuestion>> =
    dao.observeAptitudeQuestions()
      .map { rows -> rows.map { it.toDomainModel() } }
      .catch { emit(InterviewPrepRepository.aptitudeQuestions) }
      .flowOn(Dispatchers.IO)

  val codingChallengesFlow: Flow<List<InterviewCodingChallenge>> =
    dao.observeCodingChallenges()
      .map { rows -> rows.map { it.toDomainModel() } }
      .catch { emit(InterviewPrepRepository.codingChallenges) }
      .flowOn(Dispatchers.IO)

  val cachedMockQuestionsCountFlow: Flow<Int> =
    dao.observeCachedMockQuestionCount()
      .catch { emit(0) }
      .flowOn(Dispatchers.IO)

  val cachedCodingOutputsFlow: Flow<Map<String, CodeExecutionResult>> =
    dao.observeCodingOutputs()
      .map { rows ->
        rows.associate { row ->
          val lang = CompilerLanguage.fromId(row.languageId) ?: CompilerLanguage.PYTHON
          row.challengeId to CodeExecutionResult(
            success = row.success,
            language = lang,
            compilerVersion = row.compilerVersion,
            statusId = row.statusId,
            statusDescription = row.statusDescription,
            output = row.outputText
          )
        }
      }
      .catch { emit(emptyMap()) }
      .flowOn(Dispatchers.IO)

  suspend fun ensureSeeded() {
    withContext(Dispatchers.IO) {
      seedMutex.withLock {
        val now = System.currentTimeMillis()
        runCatching {
          if (dao.countTextQuestions() == 0) {
            val allText = (InterviewPrepRepository.technicalQuestions + InterviewPrepRepository.hrQuestions)
              .mapIndexed { idx, q -> InterviewTextQuestionEntity.fromDomainModel(q, idx, now) }
            dao.insertTextQuestions(allText)
          }
          if (dao.countAptitudeQuestions() == 0) {
            val aptEntities = InterviewPrepRepository.aptitudeQuestions
              .mapIndexed { idx, q -> InterviewAptitudeQuestionEntity.fromDomainModel(q, idx, now) }
            dao.insertAptitudeQuestions(aptEntities)
          }
          if (dao.countCodingChallenges() == 0) {
            val codingEntities = InterviewPrepRepository.codingChallenges
              .mapIndexed { idx, c -> InterviewCodingChallengeEntity.fromDomainModel(c, idx, now) }
            dao.insertCodingChallenges(codingEntities)
          }
          if (dao.countMockQuestions() == 0) {
            dao.insertMockQuestions(buildOfflineSeedMockQuestions(now))
          }
        }.onFailure { e ->
          if (e is CancellationException) throw e
          Log.w(TAG, "Failed to seed Room interview cache", e)
        }
      }
    }
  }

  suspend fun generateMockQuestionOnlineAndCache(
    aiGateway: InterviewAiGateway,
    roundType: String,
    targetRole: String,
    difficulty: InterviewDifficulty,
    previousQuestions: List<String>,
    delayFn: suspend (Long) -> Unit = { kotlinx.coroutines.delay(it) }
  ): String = withContext(Dispatchers.IO) {
    ensureSeeded()
    val maxAttempts = if (aiGateway.handlesRetry) 1 else MAX_AI_RETRY_ATTEMPTS
    val onlineQuestion = executeWithExponentialBackoff(
      maxAttempts = maxAttempts,
      delayFn = delayFn
    ) {
      aiGateway.generateMockQuestion(roundType, targetRole, difficulty, previousQuestions)
    }.trim()

    if (onlineQuestion.isBlank()) {
      throw com.example.ai.GeminiServiceException(
        errorKind = com.example.ai.GeminiErrorKind.SERVICE_UNAVAILABLE_503,
        userFriendlyMessage = "Gemini Mock Interviewer returned an empty question. Please tap Retry.",
        httpStatusCode = 503
      )
    }

    runCatching {
      dao.insertMockQuestion(
        CachedMockQuestionEntity(
          id = "mock_gemini_${onlineQuestion.hashCode()}_${roundType.hashCode()}",
          roundType = roundType,
          targetRole = targetRole,
          difficulty = difficulty,
          questionText = onlineQuestion,
          source = "gemini"
        )
      )
    }
    onlineQuestion
  }

  suspend fun getOfflineCachedMockQuestion(
    roundType: String,
    difficulty: InterviewDifficulty,
    previousQuestions: List<String>
  ): CachedMockQuestionFetchResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val candidates = runCatching {
      val exact = dao.getMockQuestionsForRoundAndDifficulty(roundType, difficulty)
      if (exact.isNotEmpty()) exact else dao.getMockQuestionsForRound(roundType).ifEmpty { dao.getAllCachedMockQuestions() }
    }.getOrElse { emptyList() }

    val previousNormalized = previousQuestions.map { it.trim().lowercase() }.toSet()
    val chosen = candidates.firstOrNull { !previousNormalized.contains(it.questionText.trim().lowercase()) }
      ?: candidates.firstOrNull()

    if (chosen != null) {
      CachedMockQuestionFetchResult(
        question = chosen.questionText,
        fromOfflineCache = true,
        statusNotice = "Loaded offline practice question from Room cache."
      )
    } else {
      CachedMockQuestionFetchResult(
        question = InterviewPrepRepository.technicalQuestions.first().question,
        fromOfflineCache = true,
        statusNotice = "Loaded offline practice question."
      )
    }
  }

  suspend fun generateOrFallbackMockQuestion(
    aiGateway: InterviewAiGateway,
    roundType: String,
    targetRole: String,
    difficulty: InterviewDifficulty,
    previousQuestions: List<String>,
    delayFn: suspend (Long) -> Unit = { kotlinx.coroutines.delay(it) }
  ): CachedMockQuestionFetchResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val onlineAttempt = try {
      val q = generateMockQuestionOnlineAndCache(
        aiGateway = aiGateway,
        roundType = roundType,
        targetRole = targetRole,
        difficulty = difficulty,
        previousQuestions = previousQuestions,
        delayFn = delayFn
      )
      Result.success(q)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.w(TAG, "AI mock question generation failed; using Room offline cache", e)
      Result.failure(classifyGeminiError(e))
    }

    val onlineQuestion = onlineAttempt.getOrNull()?.trim().orEmpty()
    if (onlineQuestion.isNotBlank()) {
      return@withContext CachedMockQuestionFetchResult(
        question = onlineQuestion,
        fromOfflineCache = false
      )
    }

    val err = onlineAttempt.exceptionOrNull()
    val reason = err?.message ?: "Offline mode"
    val offline = getOfflineCachedMockQuestion(roundType, difficulty, previousQuestions)
    offline.copy(statusNotice = "$reason — loaded cached interview question from local Room storage.")
  }

  suspend fun evaluateMockAnswerOnlineAndCache(
    aiGateway: InterviewAiGateway,
    roundType: String,
    targetRole: String,
    difficulty: InterviewDifficulty,
    questionText: String,
    candidateAnswer: String,
    delayFn: suspend (Long) -> Unit = { kotlinx.coroutines.delay(it) }
  ): InterviewEvaluationResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val cacheKey = buildEvaluationCacheKey(roundType, targetRole, difficulty, questionText, candidateAnswer)
    val maxAttempts = if (aiGateway.handlesRetry) 1 else MAX_AI_RETRY_ATTEMPTS
    val result = executeWithExponentialBackoff(
      maxAttempts = maxAttempts,
      delayFn = delayFn
    ) {
      aiGateway.evaluateAnswer(
        roundType = roundType,
        targetRole = targetRole,
        difficulty = difficulty,
        question = questionText,
        candidateAnswer = candidateAnswer
      )
    }

    runCatching {
      dao.insertEvaluation(
        CachedInterviewEvaluationEntity(
          cacheKey = cacheKey,
          roundType = roundType,
          targetRole = targetRole,
          difficulty = difficulty,
          questionText = questionText,
          scorePercent = result.scorePercent,
          verdict = result.verdict,
          strengths = result.strengths,
          improvements = result.improvements,
          idealAnswer = result.idealAnswer,
          followUpQuestion = result.followUpQuestion
        )
      )
    }
    result
  }

  suspend fun evaluateMockAnswerOffline(
    roundType: String,
    targetRole: String,
    difficulty: InterviewDifficulty,
    questionText: String,
    candidateAnswer: String,
    knownQuestion: InterviewPrepQuestion? = null
  ): CachedEvaluationFetchResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val cacheKey = buildEvaluationCacheKey(roundType, targetRole, difficulty, questionText, candidateAnswer)
    val exactCached = runCatching { dao.getEvaluationByKey(cacheKey) }.getOrNull()
    if (exactCached != null) {
      return@withContext CachedEvaluationFetchResult(
        evaluation = exactCached.toDomainModel(),
        fromOfflineCache = true,
        statusNotice = "Loaded your cached AI evaluation from local Room storage."
      )
    }

    if (knownQuestion != null) {
      val localEval = InterviewPrepRepository.evaluateStructuredTextAnswer(knownQuestion, candidateAnswer)
      return@withContext CachedEvaluationFetchResult(
        evaluation = localEval,
        fromOfflineCache = true,
        statusNotice = "Evaluated offline using local Room rubric."
      )
    }

    val prevQuestionEval = runCatching { dao.getLatestEvaluationForQuestion(questionText) }.getOrNull()
    val offlineFallback = buildOfflineMockEvaluation(
      candidateAnswer = candidateAnswer,
      questionText = questionText,
      difficulty = difficulty,
      cachedBenchmark = prevQuestionEval?.idealAnswer
    )
    CachedEvaluationFetchResult(
      evaluation = offlineFallback,
      fromOfflineCache = true,
      statusNotice = "Evaluated offline with Room-cached rubric feedback."
    )
  }

  suspend fun evaluateAnswerWithCache(
    aiGateway: InterviewAiGateway,
    roundType: String,
    targetRole: String,
    difficulty: InterviewDifficulty,
    questionText: String,
    candidateAnswer: String,
    knownQuestion: InterviewPrepQuestion? = null,
    delayFn: suspend (Long) -> Unit = { kotlinx.coroutines.delay(it) }
  ): CachedEvaluationFetchResult = withContext(Dispatchers.IO) {
    ensureSeeded()
    val aiAttempt = try {
      val res = evaluateMockAnswerOnlineAndCache(
        aiGateway = aiGateway,
        roundType = roundType,
        targetRole = targetRole,
        difficulty = difficulty,
        questionText = questionText,
        candidateAnswer = candidateAnswer,
        delayFn = delayFn
      )
      Result.success(res)
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      Log.w(TAG, "AI evaluation failed; checking Room cache fallback", e)
      Result.failure(classifyGeminiError(e))
    }

    val onlineResult = aiAttempt.getOrNull()
    if (onlineResult != null) {
      return@withContext CachedEvaluationFetchResult(
        evaluation = onlineResult,
        fromOfflineCache = false
      )
    }

    evaluateMockAnswerOffline(
      roundType = roundType,
      targetRole = targetRole,
      difficulty = difficulty,
      questionText = questionText,
      candidateAnswer = candidateAnswer,
      knownQuestion = knownQuestion
    )
  }

  suspend fun saveCodingExecutionResult(
    challengeId: String,
    language: CompilerLanguage,
    draftCode: String,
    result: CodeExecutionResult
  ) {
    withContext(Dispatchers.IO) {
      runCatching {
        dao.upsertCodingOutput(
          CachedInterviewCodingOutputEntity(
            challengeId = challengeId,
            languageId = language.id,
            draftCode = draftCode,
            success = result.success,
            compilerVersion = result.compilerVersion,
            statusId = result.statusId ?: 0,
            statusDescription = result.statusDescription,
            outputText = result.output
          )
        )
      }.onFailure { e ->
        if (e is CancellationException) throw e
        Log.w(TAG, "Failed to cache coding output in Room", e)
      }
    }
  }

  suspend fun getCachedCodingOutput(challengeId: String): CodeExecutionResult? = withContext(Dispatchers.IO) {
    runCatching {
      val row = dao.getCodingOutput(challengeId) ?: return@runCatching null
      val lang = CompilerLanguage.fromId(row.languageId) ?: CompilerLanguage.PYTHON
      CodeExecutionResult(
        success = row.success,
        language = lang,
        compilerVersion = row.compilerVersion,
        statusId = row.statusId,
        statusDescription = row.statusDescription,
        output = row.outputText
      )
    }.getOrNull()
  }

  suspend fun saveProgressSnapshot(data: InterviewPrepProgressData) {
    withContext(Dispatchers.IO) {
      runCatching {
        dao.upsertProgressCache(
          InterviewProgressCacheEntity(
            snapshotKey = "default",
            progressJson = progressAdapter.toJson(data)
          )
        )
      }.onFailure { e ->
        if (e is CancellationException) throw e
        Log.w(TAG, "Failed to persist Interview Prep snapshot in Room", e)
      }
    }
  }

  suspend fun getCachedProgressSnapshot(): InterviewPrepProgressData? = withContext(Dispatchers.IO) {
    runCatching {
      val json = dao.getProgressCache()?.progressJson ?: return@runCatching null
      progressAdapter.fromJson(json)
    }.getOrNull()
  }

  private fun buildEvaluationCacheKey(
    roundType: String,
    targetRole: String,
    difficulty: InterviewDifficulty,
    questionText: String,
    candidateAnswer: String
  ): String {
    val raw = "${roundType.trim().lowercase()}|${targetRole.trim().lowercase()}|${difficulty.name}|${questionText.trim().lowercase()}|${candidateAnswer.trim().lowercase()}"
    return "eval_${raw.hashCode()}"
  }

  private fun buildOfflineMockEvaluation(
    candidateAnswer: String,
    questionText: String,
    difficulty: InterviewDifficulty,
    cachedBenchmark: String?
  ): InterviewEvaluationResult {
    val words = candidateAnswer.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    val wordCount = words.size
    val hasComplexityOrMetric = Regex("""O\(|%|ms|latency|scalab|trade-off|edge|situation|result""", RegexOption.IGNORE_CASE)
      .containsMatchIn(candidateAnswer)

    val score = when {
      wordCount >= 40 && hasComplexityOrMetric -> 84
      wordCount >= 24 && hasComplexityOrMetric -> 76
      wordCount >= 18 -> 68
      wordCount >= 8 -> 56
      else -> 40
    }
    val verdict = when {
      score >= 80 -> "Strong Structured Answer (Offline Rubric)"
      score >= 60 -> "Solid Foundation (Offline Rubric)"
      else -> "Needs Deeper Structure (Offline Rubric)"
    }
    val strengths = buildList {
      if (wordCount >= 18) add("Clear explanation length ($wordCount words) suitable for an interview answer.")
      if (hasComplexityOrMetric) add("Included concrete engineering metrics, complexity, or outcome framing.")
      if (isEmpty()) add("Addressed the interview prompt concisely.")
    }
    val improvements = buildList {
      if (!hasComplexityOrMetric) add("Include concrete Big-O complexity, trade-offs, or measurable STAR impact.")
      if (wordCount < 24) add("Expand your reasoning with edge cases and a short real-world example.")
    }
    val ideal = cachedBenchmark?.takeIf { it.isNotBlank() }
      ?: "Offline Benchmark Guide for \"${questionText.take(80)}\": State the core mechanism clearly, walk through time/space trade-offs or STAR Situation-Task-Action-Result, and highlight at least one edge case."
    val followUp = "For ${difficulty.label} level: What failure mode or edge case would you test first for this solution?"

    return InterviewEvaluationResult(
      scorePercent = score,
      verdict = verdict,
      strengths = strengths,
      improvements = improvements,
      idealAnswer = ideal,
      followUpQuestion = followUp
    )
  }

  private fun buildOfflineSeedMockQuestions(now: Long): List<CachedMockQuestionEntity> {
    val entries = listOf(
      Triple("Technical & DSA", InterviewDifficulty.BEGINNER, "Explain how a HashMap handles key collisions and what happens to lookup complexity in the worst case."),
      Triple("Technical & DSA", InterviewDifficulty.INTERMEDIATE, "How would you detect a cycle in a singly linked list in O(1) extra space, and prove why your pointer speeds meet?"),
      Triple("Technical & DSA", InterviewDifficulty.ADVANCED, "Design a thread-safe LRU Cache supporting O(1) reads and writes under concurrent traffic."),
      Triple("HR Behavioral", InterviewDifficulty.BEGINNER, "Tell me about a project you built recently, why you chose that tech stack, and what you would improve next."),
      Triple("HR Behavioral", InterviewDifficulty.INTERMEDIATE, "Describe a time you had to resolve a disagreement with a teammate during a tight deadline."),
      Triple("HR Behavioral", InterviewDifficulty.ADVANCED, "Tell me about a high-stakes production bug or mistake you owned, and what engineering safeguard you built afterward."),
      Triple("Aptitude Reasoning", InterviewDifficulty.BEGINNER, "Two servers process 120 jobs in 6 minutes together. If Server A alone takes 10 minutes, how long does Server B take alone?"),
      Triple("Aptitude Reasoning", InterviewDifficulty.INTERMEDIATE, "You have 8 identical-looking coins where one is slightly heavier. What is the minimum weighings on a balance scale to guarantee finding it?"),
      Triple("Aptitude Reasoning", InterviewDifficulty.ADVANCED, "In a sliding-window rate limiter allowing 100 requests/minute across 4 distributed nodes, how do clock skew and burst edges affect accuracy?"),
      Triple("Coding Walkthrough", InterviewDifficulty.BEGINNER, "Walk through reversing an array in-place in O(N) time and O(1) space, including empty and single-element edge cases."),
      Triple("Coding Walkthrough", InterviewDifficulty.INTERMEDIATE, "Explain how you would validate balanced parentheses using a stack and handle unexpected characters safely."),
      Triple("Coding Walkthrough", InterviewDifficulty.ADVANCED, "Walk through Kadane's algorithm for maximum subarray sum and explain how you handle an array of all negative integers.")
    )
    return entries.mapIndexed { idx, (round, diff, prompt) ->
      CachedMockQuestionEntity(
        id = "seed_mock_${idx}_${round.hashCode()}_${diff.name}",
        roundType = round,
        targetRole = "Software Engineer",
        difficulty = diff,
        questionText = prompt,
        source = "seeded_offline",
        cachedAtMillis = now
      )
    }
  }

  companion object {
    @Volatile
    private var INSTANCE: InterviewPrepCacheRepository? = null

    @Volatile
    private var instanceAppRef: java.lang.ref.WeakReference<Context>? = null

    fun getInstance(context: Context): InterviewPrepCacheRepository {
      val appContext = context.applicationContext ?: context
      val existing = INSTANCE
      if (existing != null && instanceAppRef?.get() === appContext) {
        return existing
      }
      return synchronized(this) {
        val doubleChecked = INSTANCE
        if (doubleChecked != null && instanceAppRef?.get() === appContext) {
          doubleChecked
        } else {
          InterviewPrepCacheRepository(
            PbrainInterviewDatabase.getInstance(appContext).interviewPrepDao()
          ).also {
            INSTANCE = it
            instanceAppRef = java.lang.ref.WeakReference(appContext)
          }
        }
      }
    }
  }
}
