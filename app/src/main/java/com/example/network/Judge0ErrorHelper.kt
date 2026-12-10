package com.example.network

import android.util.Log
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import javax.net.ssl.SSLException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class Judge0ErrorCategory {
  UNAUTHORIZED,
  FORBIDDEN,
  RATE_LIMITED,
  VALIDATION,
  SERVER_ERROR,
  NETWORK,
  TIMEOUT,
  UNKNOWN
}

data class Judge0ApiError(
  val httpCode: Int? = null,
  val category: Judge0ErrorCategory,
  val statusLabel: String,
  val userMessage: String,
  val technicalDetail: String = "",
  val retryAfterSeconds: Long? = null,
  val endpoint: String = "",
  val timestampMillis: Long = System.currentTimeMillis()
)

interface Judge0Logger {
  fun d(tag: String, message: String)
  fun w(tag: String, message: String)
  fun e(tag: String, message: String, throwable: Throwable? = null)
}

object SafeAndroidJudge0Logger : Judge0Logger {
  override fun d(tag: String, message: String) {
    runCatching { Log.d(tag, message) }.onFailure { println("D/$tag: $message") }
  }

  override fun w(tag: String, message: String) {
    runCatching { Log.w(tag, message) }.onFailure { println("W/$tag: $message") }
  }

  override fun e(tag: String, message: String, throwable: Throwable?) {
    runCatching {
      if (throwable != null) Log.e(tag, message, throwable) else Log.e(tag, message)
    }.onFailure {
      System.err.println("E/$tag: $message${throwable?.let { " (${it.message})" }.orEmpty()}")
    }
  }
}

class Judge0ErrorHelper(
  private val logger: Judge0Logger = SafeAndroidJudge0Logger,
  private val maxHistorySize: Int = 20
) {

  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val mapAdapter = moshi.adapter<Map<String, Any?>>(
    Types.newParameterizedType(Map::class.java, String::class.java, Any::class.java)
  )

  private val _latestError = MutableStateFlow<Judge0ApiError?>(null)
  val latestError: StateFlow<Judge0ApiError?> = _latestError.asStateFlow()

  private val _errorEvents = MutableSharedFlow<Judge0ApiError>(extraBufferCapacity = 16)
  val errorEvents: SharedFlow<Judge0ApiError> = _errorEvents.asSharedFlow()

  private val _errorLogs = MutableStateFlow<List<Judge0ApiError>>(emptyList())
  val errorLogs: StateFlow<List<Judge0ApiError>> = _errorLogs.asStateFlow()

  fun clearLatestError() {
    _latestError.value = null
  }

  fun clearRateLimitError() {
    if (_latestError.value?.category == Judge0ErrorCategory.RATE_LIMITED) {
      _latestError.value = null
    }
  }

  fun clearAuthAndForbiddenErrors() {
    val category = _latestError.value?.category
    if (category == Judge0ErrorCategory.FORBIDDEN || category == Judge0ErrorCategory.UNAUTHORIZED) {
      _latestError.value = null
    }
  }

  fun clearErrorLogs() {
    _errorLogs.value = emptyList()
    _latestError.value = null
  }

  internal fun logDiagnosticInfo(tag: String, message: String, apiKeyToRedact: String = "") {
    logger.d(tag, redactSecrets(message, apiKeyToRedact))
  }

  internal fun logDiagnosticWarning(tag: String, message: String, apiKeyToRedact: String = "") {
    logger.w(tag, redactSecrets(message, apiKeyToRedact))
  }

  internal fun logDiagnosticError(
    tag: String,
    message: String,
    throwable: Throwable? = null,
    apiKeyToRedact: String = ""
  ) {
    logger.e(tag, redactSecrets(message, apiKeyToRedact), throwable)
  }

  fun recordHttpError(
    code: Int,
    rawBody: String?,
    retryAfterHeader: String? = null,
    endpoint: String = "",
    isRapidApi: Boolean = false,
    hasApiKey: Boolean = false,
    apiKeyToRedact: String = ""
  ): Judge0ApiError {
    val apiError = parseHttpError(
      code = code,
      rawBody = rawBody,
      retryAfterHeader = retryAfterHeader,
      endpoint = endpoint,
      isRapidApi = isRapidApi,
      hasApiKey = hasApiKey,
      apiKeyToRedact = apiKeyToRedact
    )
    publishError(apiError)
    return apiError
  }

  fun parseHttpError(
    code: Int,
    rawBody: String?,
    retryAfterHeader: String? = null,
    endpoint: String = "",
    isRapidApi: Boolean = false,
    hasApiKey: Boolean = false,
    apiKeyToRedact: String = ""
  ): Judge0ApiError {
    val serverDetail = redactSecrets(extractServerMessage(rawBody), apiKeyToRedact)
    val retryAfterSeconds = parseRetryAfterSeconds(retryAfterHeader)

    return when (code) {
      401 -> {
        val authHint = when {
          isRapidApi && !hasApiKey ->
            "No RapidAPI key was supplied. Set JUDGE0_API_KEY in AI Studio Secrets before calling RapidAPI Judge0."
          !hasApiKey ->
            "This Judge0 endpoint requires authentication. Configure JUDGE0_API_KEY in AI Studio Secrets."
          isRapidApi ->
            "The X-RapidAPI-Key credential was rejected. Verify JUDGE0_API_KEY in AI Studio Secrets."
          else ->
            "The X-Auth-Token / Bearer credential was rejected. Verify JUDGE0_API_KEY in AI Studio Secrets."
        }
        val detailSuffix = if (serverDetail.isNotEmpty()) " Details: $serverDetail" else ""
        Judge0ApiError(
          httpCode = 401,
          category = Judge0ErrorCategory.UNAUTHORIZED,
          statusLabel = "Authentication Error (401)",
          userMessage = "$FRIENDLY_API_ERROR Judge0 API authentication failed (HTTP 401 Unauthorized). $authHint$detailSuffix",
          technicalDetail = serverDetail,
          endpoint = endpoint
        )
      }

      403 -> {
        val permHint = when {
          isRapidApi ->
            "Access was forbidden by RapidAPI. Ensure your JUDGE0_API_KEY has an active Judge0 CE subscription and JUDGE0_RAPIDAPI_HOST matches the endpoint."
          else ->
            "Access was forbidden by the Judge0 server. Verify API permissions, token scopes, or endpoint configuration."
        }
        val detailSuffix = if (serverDetail.isNotEmpty()) " Details: $serverDetail" else ""
        Judge0ApiError(
          httpCode = 403,
          category = Judge0ErrorCategory.FORBIDDEN,
          statusLabel = "Access Forbidden (403)",
          userMessage = "$FRIENDLY_API_ERROR Judge0 API access forbidden (HTTP 403). $permHint$detailSuffix",
          technicalDetail = serverDetail,
          endpoint = endpoint
        )
      }

      429 -> {
        val waitText = if (retryAfterSeconds != null && retryAfterSeconds > 0L) {
          "Please wait $retryAfterSeconds seconds before running again."
        } else {
          "Please wait a few moments before running again, or configure a dedicated JUDGE0_API_KEY in AI Studio Secrets."
        }
        val detailSuffix = if (serverDetail.isNotEmpty()) " Details: $serverDetail" else ""
        Judge0ApiError(
          httpCode = 429,
          category = Judge0ErrorCategory.RATE_LIMITED,
          statusLabel = "Rate Limit Exceeded (429)",
          userMessage = "$FRIENDLY_API_ERROR Judge0 API rate limit exceeded (HTTP 429 Too Many Requests). $waitText$detailSuffix",
          technicalDetail = serverDetail,
          retryAfterSeconds = retryAfterSeconds,
          endpoint = endpoint
        )
      }

      400, 422 -> {
        val detail = serverDetail.ifBlank { "Invalid language ID, encoding, or submission payload." }
        Judge0ApiError(
          httpCode = code,
          category = Judge0ErrorCategory.VALIDATION,
          statusLabel = "Invalid Request ($code)",
          userMessage = "$FRIENDLY_API_ERROR Compiler rejected the submission (HTTP $code): $detail",
          technicalDetail = serverDetail,
          endpoint = endpoint
        )
      }

      in 500..599 -> {
        val friendlyStatus = when (code) {
          502, 503, 504, 530 -> "Temporary Server Error ($code)"
          else -> "Server Error ($code)"
        }
        val baseFriendlyMessage = when (code) {
          502 -> "$FRIENDLY_SERVER_UNAVAILABLE The compiler server encountered a temporary gateway error (HTTP 502) after safe retries."
          503 -> "$FRIENDLY_SERVER_UNAVAILABLE The compiler execution service is temporarily busy (HTTP 503)."
          504 -> "$FRIENDLY_SERVER_UNAVAILABLE The compiler gateway timed out waiting for an execution worker (HTTP 504)."
          530 -> "$FRIENDLY_SERVER_UNAVAILABLE The primary compiler server is temporarily unreachable due to an upstream DNS or gateway outage (HTTP 530)."
          else -> "$FRIENDLY_SERVER_UNAVAILABLE Compiler execution service encountered a temporary server error (HTTP $code)."
        }
        val detailSuffix = if (serverDetail.isNotEmpty() && !isGenericProxyStatusText(serverDetail, code)) {
          " Details: $serverDetail"
        } else {
          ""
        }
        Judge0ApiError(
          httpCode = code,
          category = Judge0ErrorCategory.SERVER_ERROR,
          statusLabel = friendlyStatus,
          userMessage = "$baseFriendlyMessage$detailSuffix",
          technicalDetail = serverDetail,
          endpoint = endpoint
        )
      }

      else -> {
        val detailSuffix = if (serverDetail.isNotEmpty()) ": $serverDetail" else "."
        Judge0ApiError(
          httpCode = code,
          category = Judge0ErrorCategory.UNKNOWN,
          statusLabel = "API Error ($code)",
          userMessage = "$FRIENDLY_API_ERROR Compiler API returned HTTP $code$detailSuffix",
          technicalDetail = serverDetail,
          endpoint = endpoint
        )
      }
    }
  }

  fun fromException(
    throwable: Throwable,
    endpoint: String = "",
    apiKeyToRedact: String = ""
  ): Judge0ApiError {
    val safeMsg = redactSecrets(throwable.localizedMessage ?: throwable.javaClass.simpleName, apiKeyToRedact)
    val apiError = when (throwable) {
      is SocketTimeoutException -> Judge0ApiError(
        category = Judge0ErrorCategory.TIMEOUT,
        statusLabel = "Timeout Error",
        userMessage = "$FRIENDLY_NETWORK_ERROR Compiler request timed out (${safeMsg.ifBlank { "read timeout" }}).",
        technicalDetail = safeMsg,
        endpoint = endpoint
      )

      is UnknownHostException -> Judge0ApiError(
        category = Judge0ErrorCategory.NETWORK,
        statusLabel = "Network Error",
        userMessage = "$FRIENDLY_NETWORK_ERROR Unable to reach compiler server (${safeMsg.ifBlank { "host unreachable" }}).",
        technicalDetail = safeMsg,
        endpoint = endpoint
      )

      is ConnectException -> Judge0ApiError(
        category = Judge0ErrorCategory.NETWORK,
        statusLabel = "Network Error",
        userMessage = "$FRIENDLY_NETWORK_ERROR Connection refused by compiler service (${safeMsg.ifBlank { "connection failed" }}).",
        technicalDetail = safeMsg,
        endpoint = endpoint
      )

      is SSLException -> Judge0ApiError(
        category = Judge0ErrorCategory.NETWORK,
        statusLabel = "Network Error",
        userMessage = "$FRIENDLY_NETWORK_ERROR Secure TLS connection failed ($safeMsg).",
        technicalDetail = safeMsg,
        endpoint = endpoint
      )

      is IOException -> Judge0ApiError(
        category = Judge0ErrorCategory.NETWORK,
        statusLabel = "Network Error",
        userMessage = "$FRIENDLY_NETWORK_ERROR Communication failure (${safeMsg.ifBlank { "I/O failure" }}).",
        technicalDetail = safeMsg,
        endpoint = endpoint
      )

      else -> Judge0ApiError(
        category = Judge0ErrorCategory.UNKNOWN,
        statusLabel = "Execution Error",
        userMessage = "$FRIENDLY_API_ERROR Unexpected compiler service error: $safeMsg",
        technicalDetail = safeMsg,
        endpoint = endpoint
      )
    }

    publishError(apiError, throwable)
    return apiError
  }

  private fun publishError(apiError: Judge0ApiError, cause: Throwable? = null) {
    val logTag = "Judge0ApiError"
    val endpointPart = if (apiError.endpoint.isNotBlank()) " [${apiError.endpoint}]" else ""
    val logLine = "[${apiError.category.name}${apiError.httpCode?.let { " HTTP $it" }.orEmpty()}]$endpointPart ${apiError.userMessage}"

    when (apiError.category) {
      Judge0ErrorCategory.UNAUTHORIZED,
      Judge0ErrorCategory.FORBIDDEN -> logger.e(logTag, logLine, cause)
      Judge0ErrorCategory.RATE_LIMITED,
      Judge0ErrorCategory.SERVER_ERROR,
      Judge0ErrorCategory.NETWORK,
      Judge0ErrorCategory.TIMEOUT -> logger.w(logTag, logLine)
      Judge0ErrorCategory.VALIDATION,
      Judge0ErrorCategory.UNKNOWN -> logger.e(logTag, logLine, cause)
    }

    _latestError.value = apiError
    _errorEvents.tryEmit(apiError)
    _errorLogs.update { existing -> (listOf(apiError) + existing).take(maxHistorySize) }
  }

  internal fun extractServerMessage(rawBody: String?): String {
    val trimmed = rawBody?.trim().orEmpty()
    if (trimmed.isEmpty()) return ""

    if (trimmed.startsWith("{")) {
      val parsed = runCatching { mapAdapter.fromJson(trimmed) }.getOrNull()
      if (parsed != null) {
        val directKeys = listOf("message", "error", "detail", "error_description", "title")
        for (key in directKeys) {
          val value = parsed[key]?.toString()?.trim()
          if (!value.isNullOrBlank()) return value.take(240)
        }
        val flattened = parsed.entries.mapNotNull { (k, v) ->
          val text = when (v) {
            is List<*> -> v.filterNotNull().joinToString(", ")
            else -> v?.toString()
          }?.trim()
          if (!text.isNullOrBlank()) "$k: $text" else null
        }.joinToString("; ")
        if (flattened.isNotBlank()) return flattened.take(240)
      }
    }

    val lower = trimmed.lowercase()
    if (lower.startsWith("<!doctype") || lower.startsWith("<html") || lower.contains("<head>") || lower.contains("<body")) {
      val titleMatch = Regex("(?is)<title>(.*?)</title>").find(trimmed)
      val rawTitle = titleMatch?.groupValues?.getOrNull(1)
        ?.replace(Regex("\\s+"), " ")
        ?.trim()
        .orEmpty()
      return rawTitle.take(120)
    }

    return trimmed.replace(Regex("\\s+"), " ").take(240)
  }

  private fun isGenericProxyStatusText(detail: String, httpCode: Int): Boolean {
    val norm = detail.trim().lowercase()
    return norm == "$httpCode bad gateway" ||
      norm == "bad gateway" ||
      norm == "$httpCode service unavailable" ||
      norm == "service unavailable" ||
      norm == "$httpCode gateway time-out" ||
      norm == "$httpCode gateway timeout" ||
      norm.contains("cloudflare") && norm.contains("$httpCode")
  }

  internal fun parseRetryAfterSeconds(header: String?): Long? {
    val raw = header?.trim().orEmpty()
    if (raw.isEmpty()) return null
    return raw.toLongOrNull()?.coerceAtLeast(1L)
  }

  companion object {
    const val FRIENDLY_SERVER_UNAVAILABLE = "Server unavailable: Please try again shortly."
    const val FRIENDLY_NETWORK_ERROR = "Network error: Check your internet connection."
    const val FRIENDLY_COMPILATION_ERROR = "Compilation error: Check your program."
    const val FRIENDLY_RUNTIME_ERROR = "Runtime error: Check your program execution."
    const val FRIENDLY_API_ERROR = "API error: Compiler service connection failed."

    val Default: Judge0ErrorHelper by lazy { Judge0ErrorHelper() }

    fun redactSecrets(input: String, apiKey: String = ""): String {
      return redactAllSecrets(input, listOf(apiKey))
    }

    fun redactAllSecrets(input: String, secrets: List<String>): String {
      if (input.isBlank()) return ""
      var sanitized = input
      for (secret in secrets) {
        if (secret.isNotBlank()) {
          sanitized = sanitized.replace(secret, "***")
        }
      }
      sanitized = sanitized.replace(Regex("(?i)(bearer\\s+)[A-Za-z0-9._-]+"), "$1***")
      sanitized = sanitized.replace(
        Regex("(?i)(x-rapidapi-key|x-auth-token|api[_-]?key|client[_-]?secret|client[_-]?id)\\s*[:=]\\s*[^\\s,;\"']+"),
        "$1=***"
      )
      return sanitized
    }
  }
}
