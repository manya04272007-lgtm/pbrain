package com.example.ai

import android.util.Log
import com.example.model.InterviewDifficulty
import com.example.model.InterviewEvaluationResult
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.content
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.withTimeout

private const val TAG = "InterviewAiService"
private const val INTERVIEW_AI_TIMEOUT_MS = 60_000L
const val INTERVIEW_MODEL_ID = "gemini-3.8-flash"
const val FALLBACK_INTERVIEW_MODEL_ID = "gemini-3.5-flash-lite"
const val MAX_AI_RETRY_ATTEMPTS = 3

enum class GeminiErrorKind {
  SERVICE_UNAVAILABLE_503,
  RATE_LIMIT_429,
  NOT_FOUND_404,
  TIMEOUT,
  NETWORK_OFFLINE,
  AUTH_OR_APP_CHECK,
  UNKNOWN
}

class GeminiServiceException(
  val errorKind: GeminiErrorKind,
  val userFriendlyMessage: String,
  val httpStatusCode: Int? = null,
  cause: Throwable? = null
) : IllegalStateException(userFriendlyMessage, cause)

fun sanitizeAiErrorMessage(raw: String?): String {
  if (raw.isNullOrBlank()) return ""
  return raw
    .replace(Regex("""AIza[0-9A-Za-z_-]{10,}"""), "[REDACTED]")
    .replace(Regex("""(?i)Bearer\s+[0-9A-Za-z._-]+"""), "Bearer [REDACTED]")
    .replace(Regex("""(?i)(api[_-]?key|x-goog-api-key|access_token|token|secret|key)\s*[=:]\s*[^\s&]+"""), "$1=[REDACTED]")
}

fun classifyGeminiError(error: Throwable): GeminiServiceException {
  if (error is GeminiServiceException) return error
  if (error is TimeoutCancellationException) {
    return GeminiServiceException(
      errorKind = GeminiErrorKind.TIMEOUT,
      userFriendlyMessage = "Gemini AI took too long to respond. Your interview progress is saved — please tap Retry.",
      cause = error
    )
  }

  val messageChain = StringBuilder()
  var current: Throwable? = error
  var depth = 0
  while (current != null && depth < 6) {
    messageChain.append(current::class.java.simpleName).append(' ')
    val sanitized = sanitizeAiErrorMessage(current.message)
    if (sanitized.isNotBlank()) {
      messageChain.append(sanitized).append(' ')
    }
    current = current.cause
    depth++
  }
  val combined = messageChain.toString().lowercase()

  return when {
    combined.contains("429") ||
      combined.contains("resource_exhausted") ||
      combined.contains("resource exhausted") ||
      combined.contains("rate limit") ||
      combined.contains("too many requests") ||
      combined.contains("quota") -> GeminiServiceException(
      errorKind = GeminiErrorKind.RATE_LIMIT_429,
      userFriendlyMessage = "Gemini AI rate limit reached (HTTP 429). Please wait a few seconds and tap Retry — your progress is saved.",
      httpStatusCode = 429,
      cause = error
    )

    combined.contains("503") ||
      combined.contains("service unavailable") ||
      combined.contains("unavailable") ||
      combined.contains("overloaded") ||
      combined.contains("high demand") ||
      combined.contains("serverbusy") -> GeminiServiceException(
      errorKind = GeminiErrorKind.SERVICE_UNAVAILABLE_503,
      userFriendlyMessage = "Gemini AI Mock Interviewer is temporarily busy (HTTP 503). Your progress is safe — please tap Retry in a moment.",
      httpStatusCode = 503,
      cause = error
    )

    combined.contains("401") ||
      combined.contains("403") ||
      combined.contains("appcheck") ||
      combined.contains("app check") ||
      combined.contains("permission_denied") ||
      combined.contains("forbidden") ||
      combined.contains("unauthenticated") -> GeminiServiceException(
      errorKind = GeminiErrorKind.AUTH_OR_APP_CHECK,
      userFriendlyMessage = "Gemini AI verification failed (403/App Check). You can tap Practice Offline or check Firebase App Check configuration.",
      httpStatusCode = 403,
      cause = error
    )

    combined.contains("404") ||
      combined.contains("not_found") ||
      combined.contains("not found") ||
      combined.contains("is not supported") ||
      combined.contains("model_not_found") -> GeminiServiceException(
      errorKind = GeminiErrorKind.NOT_FOUND_404,
      userFriendlyMessage = "Selected Gemini model is unavailable (HTTP 404). Please tap Retry to switch to the standard model.",
      httpStatusCode = 404,
      cause = error
    )

    combined.contains("timed out") || combined.contains("timeout") -> GeminiServiceException(
      errorKind = GeminiErrorKind.TIMEOUT,
      userFriendlyMessage = "Gemini AI request timed out. Please check your connection and tap Retry.",
      cause = error
    )

    combined.contains("unknownhost") ||
      combined.contains("unable to resolve host") ||
      combined.contains("failed to connect") ||
      combined.contains("connectexception") ||
      combined.contains("network") ||
      combined.contains("ioexception") -> GeminiServiceException(
      errorKind = GeminiErrorKind.NETWORK_OFFLINE,
      userFriendlyMessage = "Unable to reach Gemini AI right now. Check your internet connection and tap Retry, or practice offline.",
      cause = error
    )

    else -> GeminiServiceException(
      errorKind = GeminiErrorKind.UNKNOWN,
      userFriendlyMessage = "AI service could not complete that request right now. Your progress is safe — please tap Retry.",
      cause = error
    )
  }
}

suspend fun <T> executeWithExponentialBackoff(
  maxAttempts: Int = MAX_AI_RETRY_ATTEMPTS,
  baseDelayMs: Long = 1_000L,
  delayFn: suspend (Long) -> Unit = { delay(it) },
  block: suspend (attemptIndex: Int) -> T
): T {
  val safeMaxAttempts = maxAttempts.coerceAtLeast(1)
  var lastClassified: GeminiServiceException? = null

  for (attempt in 0 until safeMaxAttempts) {
    try {
      return block(attempt)
    } catch (e: TimeoutCancellationException) {
      val classified = classifyGeminiError(e)
      lastClassified = classified
      Log.w(TAG, "AI request timed out on attempt ${attempt + 1}/$safeMaxAttempts")
      if (attempt + 1 >= safeMaxAttempts) throw classified
      delayFn(baseDelayMs * (1L shl attempt))
    } catch (e: CancellationException) {
      throw e
    } catch (e: Exception) {
      val classified = classifyGeminiError(e)
      lastClassified = classified
      val retryable = when (classified.errorKind) {
        GeminiErrorKind.SERVICE_UNAVAILABLE_503,
        GeminiErrorKind.RATE_LIMIT_429,
        GeminiErrorKind.TIMEOUT,
        GeminiErrorKind.NETWORK_OFFLINE -> true
        GeminiErrorKind.NOT_FOUND_404,
        GeminiErrorKind.AUTH_OR_APP_CHECK,
        GeminiErrorKind.UNKNOWN -> false
      }
      Log.w(
        TAG,
        "AI request failed (${classified.errorKind}, http=${classified.httpStatusCode}) on attempt ${attempt + 1}/$safeMaxAttempts"
      )
      if (!retryable || attempt + 1 >= safeMaxAttempts) {
        throw classified
      }
      val multiplier = if (classified.errorKind == GeminiErrorKind.RATE_LIMIT_429) 2L else 1L
      val backoffMs = baseDelayMs * multiplier * (1L shl attempt)
      delayFn(backoffMs)
    }
  }

  throw lastClassified ?: GeminiServiceException(
    errorKind = GeminiErrorKind.SERVICE_UNAVAILABLE_503,
    userFriendlyMessage = "Gemini AI is temporarily unavailable. Please tap Retry.",
    httpStatusCode = 503
  )
}

interface InterviewAiGateway {
  val configuredModelId: String
    get() = INTERVIEW_MODEL_ID

  val handlesRetry: Boolean
    get() = false

  suspend fun generateMockQuestion(
    roundType: String,
    targetRole: String,
    difficulty: InterviewDifficulty,
    previousQuestions: List<String>
  ): String

  suspend fun evaluateAnswer(
    roundType: String,
    targetRole: String,
    difficulty: InterviewDifficulty,
    question: String,
    candidateAnswer: String
  ): InterviewEvaluationResult

  suspend fun transcribeAudioAnswer(
    audioBytes: ByteArray,
    mimeType: String = "audio/mp4"
  ): String
}

class FirebaseInterviewAiGateway(
  private val audioAiGateway: AiGateway = FirebaseAiGateway(),
  private val delayFn: suspend (Long) -> Unit = { delay(it) }
) : InterviewAiGateway {

  override val configuredModelId: String = INTERVIEW_MODEL_ID
  override val handlesRetry: Boolean = true

  private fun buildInterviewerModel(modelName: String): GenerativeModel {
    return Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
      modelName = modelName,
      systemInstruction = content {
        text(
          "You are a constructive, experienced Campus Placement & Software Engineering Mock Interviewer. " +
            "Ask concise, realistic placement interview questions suited to the candidate's selected round, role, and difficulty. " +
            "When evaluating responses, give accurate, actionable feedback and an ideal benchmark answer."
        )
      }
    )
  }

  private val interviewerModel: GenerativeModel by lazy {
    buildInterviewerModel(INTERVIEW_MODEL_ID)
  }

  private val fallbackInterviewerModel: GenerativeModel by lazy {
    buildInterviewerModel(FALLBACK_INTERVIEW_MODEL_ID)
  }

  override suspend fun generateMockQuestion(
    roundType: String,
    targetRole: String,
    difficulty: InterviewDifficulty,
    previousQuestions: List<String>
  ): String {
    val priorList = if (previousQuestions.isEmpty()) "None" else previousQuestions.joinToString("\n- ", prefix = "- ")
    val prompt = """
      Generate ONE realistic campus interview question.
      Round: $roundType
      Target Role: $targetRole
      Difficulty: ${difficulty.label}
      Avoid repeating these previous questions:
      $priorList
      
      Respond ONLY with the question itself (2-4 crisp sentences max), without preamble.
    """.trimIndent()

    var useFallbackModel = false
    val response = executeWithExponentialBackoff(
      maxAttempts = MAX_AI_RETRY_ATTEMPTS,
      delayFn = delayFn
    ) { attempt ->
      val activeModel = if (useFallbackModel && attempt > 0) {
        fallbackInterviewerModel
      } else {
        interviewerModel
      }
      try {
        withTimeout(INTERVIEW_AI_TIMEOUT_MS) {
          activeModel.generateContent(prompt)
        }
      } catch (e: Exception) {
        val kind = classifyGeminiError(e).errorKind
        if (kind == GeminiErrorKind.NOT_FOUND_404 && !useFallbackModel) {
          useFallbackModel = true
          return@executeWithExponentialBackoff withTimeout(INTERVIEW_AI_TIMEOUT_MS) {
            fallbackInterviewerModel.generateContent(prompt)
          }
        }
        if (kind == GeminiErrorKind.SERVICE_UNAVAILABLE_503 || kind == GeminiErrorKind.RATE_LIMIT_429) {
          useFallbackModel = true
        }
        throw e
      }
    }
    val text = response.text?.trim().orEmpty()
    if (text.isBlank()) {
      throw GeminiServiceException(
        errorKind = GeminiErrorKind.SERVICE_UNAVAILABLE_503,
        userFriendlyMessage = "Gemini Mock Interviewer returned an empty question. Please tap Retry.",
        httpStatusCode = 503
      )
    }
    return text
  }

  override suspend fun evaluateAnswer(
    roundType: String,
    targetRole: String,
    difficulty: InterviewDifficulty,
    question: String,
    candidateAnswer: String
  ): InterviewEvaluationResult {
    val prompt = """
      Evaluate this candidate's campus interview response.
      Round: $roundType
      Target Role: $targetRole
      Difficulty: ${difficulty.label}
      Interviewer Question: $question
      Candidate Answer: $candidateAnswer
      
      Respond strictly in this exact structured key-value format:
      SCORE: <integer 0-100>
      VERDICT: <short verdict like Strong Answer / Solid / Needs Refinement>
      STRENGTHS: <point 1> | <point 2>
      IMPROVEMENTS: <actionable tip 1> | <actionable tip 2>
      IDEAL_ANSWER: <clear concise benchmark answer the student should learn>
      FOLLOW_UP: <one sharp follow-up question from the interviewer>
    """.trimIndent()

    var useFallbackModel = false
    val response = executeWithExponentialBackoff(
      maxAttempts = MAX_AI_RETRY_ATTEMPTS,
      delayFn = delayFn
    ) { attempt ->
      val activeModel = if (useFallbackModel && attempt > 0) {
        fallbackInterviewerModel
      } else {
        interviewerModel
      }
      try {
        withTimeout(INTERVIEW_AI_TIMEOUT_MS) {
          activeModel.generateContent(prompt)
        }
      } catch (e: Exception) {
        val kind = classifyGeminiError(e).errorKind
        if (kind == GeminiErrorKind.NOT_FOUND_404 && !useFallbackModel) {
          useFallbackModel = true
          return@executeWithExponentialBackoff withTimeout(INTERVIEW_AI_TIMEOUT_MS) {
            fallbackInterviewerModel.generateContent(prompt)
          }
        }
        if (kind == GeminiErrorKind.SERVICE_UNAVAILABLE_503 || kind == GeminiErrorKind.RATE_LIMIT_429) {
          useFallbackModel = true
        }
        throw e
      }
    }

    val raw = response.text?.trim().orEmpty()
    if (raw.isBlank()) {
      throw GeminiServiceException(
        errorKind = GeminiErrorKind.SERVICE_UNAVAILABLE_503,
        userFriendlyMessage = "Gemini evaluation returned an empty response. Please tap Retry.",
        httpStatusCode = 503
      )
    }
    return parseStructuredEvaluation(raw)
  }

  override suspend fun transcribeAudioAnswer(audioBytes: ByteArray, mimeType: String): String {
    return executeWithExponentialBackoff(
      maxAttempts = MAX_AI_RETRY_ATTEMPTS,
      delayFn = delayFn
    ) {
      audioAiGateway.transcribeAudio(audioBytes, mimeType)
    }
  }

  companion object {
    fun parseStructuredEvaluation(raw: String): InterviewEvaluationResult {
      val lines = raw.lines()
      fun extract(prefix: String): String {
        return lines.firstOrNull { it.trim().startsWith(prefix, ignoreCase = true) }
          ?.substringAfter(":")
          ?.trim()
          .orEmpty()
      }

      val score = Regex("\\d+").find(extract("SCORE"))?.value?.toIntOrNull()?.coerceIn(0, 100) ?: 72
      val verdict = extract("VERDICT").ifBlank {
        when {
          score >= 80 -> "Strong Response"
          score >= 60 -> "Good Foundation"
          else -> "Needs Deeper Structure"
        }
      }
      val strengths = extract("STRENGTHS")
        .split("|")
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .ifEmpty { listOf("Addressed the core question directly.") }
      val improvements = extract("IMPROVEMENTS")
        .split("|")
        .map { it.trim() }
        .filter { it.isNotBlank() }
        .ifEmpty { listOf("Add specific technical depth, trade-offs, or measurable STAR results.") }
      val idealAnswer = extract("IDEAL_ANSWER").ifBlank { raw }
      val followUp = extract("FOLLOW_UP").takeIf { it.isNotBlank() }

      return InterviewEvaluationResult(
        scorePercent = score,
        verdict = verdict,
        strengths = strengths,
        improvements = improvements,
        idealAnswer = idealAnswer,
        followUpQuestion = followUp
      )
    }
  }
}
