package com.example.network

import java.io.IOException
import okhttp3.Interceptor
import okhttp3.Response

class Judge0AuthAndErrorInterceptor(
  private val configProvider: () -> Judge0Config = { Judge0Config.fromEnvironment() },
  private val errorHelper: Judge0ErrorHelper = Judge0ErrorHelper.Default,
  private val logger: Judge0Logger = SafeAndroidJudge0Logger
) : Interceptor {

  override fun intercept(chain: Interceptor.Chain): Response {
    val originalRequest = chain.request()
    val config = configProvider()
    val requestHost = originalRequest.url.host
    val isPublicCe = requestHost.equals("ce.judge0.com", ignoreCase = true) ||
      requestHost.equals("extra-ce.judge0.com", ignoreCase = true)
    val isRapidApi = !isPublicCe && (
      requestHost.contains("rapidapi.com", ignoreCase = true) ||
        config.baseUrl.contains("rapidapi.com", ignoreCase = true)
      )

    val reqBuilder = originalRequest.newBuilder()
    if (originalRequest.header("Accept").isNullOrBlank()) {
      reqBuilder.header("Accept", "application/json")
    }
    if (originalRequest.body != null && originalRequest.header("Content-Type").isNullOrBlank()) {
      reqBuilder.header("Content-Type", "application/json")
    }

    val hasApiKey = config.apiKey.isNotBlank()
    if (hasApiKey && !isPublicCe) {
      if (isRapidApi) {
        val resolvedRapidApiHost = config.rapidApiHost.ifBlank {
          requestHost.ifBlank { DEFAULT_RAPIDAPI_HOST }
        }
        reqBuilder.header(HEADER_RAPIDAPI_KEY, config.apiKey)
        reqBuilder.header(HEADER_RAPIDAPI_HOST, resolvedRapidApiHost)
      } else {
        reqBuilder.header(HEADER_AUTH_TOKEN, config.apiKey)
        reqBuilder.header(HEADER_AUTHORIZATION, "Bearer ${config.apiKey}")
      }
    } else if (isRapidApi) {
      logger.w(
        TAG,
        "Targeting RapidAPI host ($requestHost) without JUDGE0_API_KEY configured in AI Studio Secrets."
      )
    }

    val authenticatedRequest = reqBuilder.build()
    val endpoint = "${authenticatedRequest.method} ${authenticatedRequest.url.encodedPath}"

    val response = try {
      chain.proceed(authenticatedRequest)
    } catch (e: IOException) {
      errorHelper.fromException(
        throwable = e,
        endpoint = endpoint,
        apiKeyToRedact = config.apiKey
      )
      throw e
    }

    if (!response.isSuccessful) {
      val peekedBody = runCatching {
        response.peekBody(MAX_ERROR_PEEK_BYTES).string()
      }.getOrNull()
      val retryAfterHeader = response.header(HEADER_RETRY_AFTER)

      val apiError = errorHelper.recordHttpError(
        code = response.code,
        rawBody = peekedBody,
        retryAfterHeader = retryAfterHeader,
        endpoint = endpoint,
        isRapidApi = isRapidApi,
        hasApiKey = hasApiKey,
        apiKeyToRedact = config.apiKey
      )

      return response.newBuilder()
        .header(HEADER_PBRAIN_ERROR_CATEGORY, apiError.category.name)
        .header(HEADER_PBRAIN_ERROR_STATUS, apiError.statusLabel)
        .header(HEADER_PBRAIN_ERROR_MESSAGE, sanitizeHeaderValue(apiError.userMessage))
        .build()
    }

    errorHelper.clearLatestError()
    return response
  }

  private fun sanitizeHeaderValue(raw: String): String {
    return raw.replace(Regex("[\\r\\n]+"), " ")
      .filter { ch -> ch == '\t' || (ch.code in 0x20..0x7E) }
      .take(450)
  }

  companion object {
    private const val TAG = "Judge0Interceptor"
    private const val DEFAULT_RAPIDAPI_HOST = "judge0-ce.p.rapidapi.com"
    private const val MAX_ERROR_PEEK_BYTES = 8_192L

    const val HEADER_RAPIDAPI_KEY = "X-RapidAPI-Key"
    const val HEADER_RAPIDAPI_HOST = "X-RapidAPI-Host"
    const val HEADER_AUTH_TOKEN = "X-Auth-Token"
    const val HEADER_AUTHORIZATION = "Authorization"
    const val HEADER_RETRY_AFTER = "Retry-After"

    const val HEADER_PBRAIN_ERROR_CATEGORY = "X-Pbrain-Error-Category"
    const val HEADER_PBRAIN_ERROR_STATUS = "X-Pbrain-Error-Status"
    const val HEADER_PBRAIN_ERROR_MESSAGE = "X-Pbrain-Error-Message"
  }
}
