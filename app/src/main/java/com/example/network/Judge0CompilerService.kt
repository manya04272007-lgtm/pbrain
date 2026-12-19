package com.example.network

import com.example.BuildConfig
import com.example.model.CompilerLanguage
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.IOException
import java.net.ConnectException
import java.net.SocketTimeoutException
import java.net.UnknownHostException
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.TimeUnit
import kotlin.random.Random
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import okhttp3.ConnectionPool
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import okio.ByteString.Companion.decodeBase64
import okio.ByteString.Companion.encodeUtf8
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class Judge0LanguageDto(
  val id: Int,
  val name: String
)

@JsonClass(generateAdapter = true)
data class Judge0SubmissionRequest(
  @param:Json(name = "language_id") val languageId: Int,
  @param:Json(name = "source_code") val sourceCode: String,
  val stdin: String? = null
)

@JsonClass(generateAdapter = true)
data class Judge0TokenResponse(
  val token: String? = null
)

@JsonClass(generateAdapter = true)
data class Judge0StatusDto(
  val id: Int,
  val description: String
)

@JsonClass(generateAdapter = true)
data class Judge0SubmissionResultDto(
  val token: String? = null,
  val stdout: String? = null,
  val stderr: String? = null,
  @param:Json(name = "compile_output") val compileOutput: String? = null,
  val message: String? = null,
  val time: String? = null,
  val memory: Double? = null,
  val status: Judge0StatusDto? = null
)

interface Judge0Api {
  @GET("languages")
  suspend fun getLanguages(): Response<List<Judge0LanguageDto>>

  @POST("submissions")
  suspend fun createSubmission(
    @Query("base64_encoded") base64Encoded: Boolean = true,
    @Query("wait") wait: Boolean = false,
    @Body request: Judge0SubmissionRequest
  ): Response<Judge0TokenResponse>

  @GET("submissions/{token}")
  suspend fun getSubmission(
    @Path("token") token: String,
    @Query("base64_encoded") base64Encoded: Boolean = true,
    @Query("fields")
    fields: String = "stdout,time,memory,stderr,token,compile_output,message,status"
  ): Response<Judge0SubmissionResultDto>
}

data class ResolvedJudge0Language(
  val language: CompilerLanguage,
  val judge0Id: Int,
  val compilerVersionName: String
)

data class CodeExecutionResult(
  val success: Boolean,
  val language: CompilerLanguage? = null,
  val compilerVersion: String = "",
  val statusId: Int? = null,
  val statusDescription: String = "",
  val exitStatus: String? = null,
  val output: String = "",
  val compilerError: String = "",
  val runtimeError: String = "",
  val executionTimeSeconds: String? = null,
  val memoryKb: Int? = null,
  val submissionToken: String? = null,
  val generatedPlots: List<GeneratedPlotImage> = emptyList(),
  val plotlyCharts: List<GeneratedPlotlyChart> = emptyList(),
  val dataTables: List<GeneratedDataTable> = emptyList(),
  val executedProvider: String = "Judge0 (Primary)",
  val usedBackupProvider: Boolean = false,
  val friendlyErrorHeadline: String = ""
)

data class Judge0Config(
  val baseUrl: String,
  val apiKey: String,
  val rapidApiHost: String
) {
  val isPublicCeEndpoint: Boolean
    get() = baseUrl.contains("ce.judge0.com", ignoreCase = true)

  val isPublicExtraCeEndpoint: Boolean
    get() = baseUrl.contains("extra-ce.judge0.com", ignoreCase = true)

  val isRapidApiEndpoint: Boolean
    get() = !isPublicCeEndpoint && !isPublicExtraCeEndpoint && baseUrl.contains("rapidapi.com", ignoreCase = true)

  companion object {
    const val PUBLIC_CE_BASE_URL = "https://ce.judge0.com/"
    const val PUBLIC_EXTRA_CE_BASE_URL = PythonMlExecutionSupport.EXTRA_CE_BASE_URL

    fun fromEnvironment(): Judge0Config {
      val envUrl = sanitizeBaseUrl(System.getenv("JUDGE0_BASE_URL").orEmpty())
      val buildUrl = sanitizeBaseUrl(BuildConfig.JUDGE0_BASE_URL)
      val resolvedUrl = envUrl.ifBlank { buildUrl }.ifBlank { PUBLIC_CE_BASE_URL }

      val envKey = sanitizeCredential(System.getenv("JUDGE0_API_KEY").orEmpty())
      val buildKey = sanitizeCredential(BuildConfig.JUDGE0_API_KEY)
      val resolvedKey = envKey.ifBlank { buildKey }

      val envHost = sanitizeRapidApiHost(System.getenv("JUDGE0_RAPIDAPI_HOST").orEmpty())
      val buildHost = sanitizeRapidApiHost(BuildConfig.JUDGE0_RAPIDAPI_HOST)
      val resolvedHost = envHost.ifBlank { buildHost }

      return Judge0Config(
        baseUrl = resolvedUrl,
        apiKey = resolvedKey,
        rapidApiHost = resolvedHost
      )
    }

    private fun sanitizeBaseUrl(raw: String): String {
      val cleaned = sanitizeCredential(raw)
      if (cleaned.isBlank()) return ""
      val lower = cleaned.lowercase()
      if (!lower.startsWith("http://") && !lower.startsWith("https://")) return ""
      val withTrailingSlash = if (cleaned.endsWith("/")) cleaned else "$cleaned/"
      return runCatching {
        withTrailingSlash.toHttpUrl()
        withTrailingSlash
      }.getOrDefault("")
    }

    private fun sanitizeCredential(raw: String): String {
      val trimmed = raw.trim()
      if (trimmed.isBlank()) return ""
      val upper = trimmed.uppercase()
      if (upper == "AI" ||
        upper == "NONE" ||
        upper == "NULL" ||
        upper == "UNSET" ||
        upper.startsWith("YOUR_") ||
        upper.contains("PLACEHOLDER")
      ) {
        return ""
      }
      return trimmed
    }

    private fun sanitizeRapidApiHost(raw: String): String {
      val cleaned = sanitizeCredential(raw)
      if (cleaned.isBlank() || !cleaned.contains('.')) return ""
      return cleaned
    }
  }
}

class Judge0CompilerClient(
  private val config: Judge0Config = Judge0Config.fromEnvironment(),
  private val pollIntervalMillis: Long = DEFAULT_POLL_INTERVAL_MS,
  private val maxPollAttempts: Int = DEFAULT_MAX_POLL_ATTEMPTS,
  customOkHttpClient: OkHttpClient? = null,
  val errorHelper: Judge0ErrorHelper = Judge0ErrorHelper.Default,
  private val retryBaseDelayMs: Long = DEFAULT_RETRY_BASE_DELAY_MS,
  private val maxRetryAfterWaitMs: Long = DEFAULT_MAX_RETRY_AFTER_WAIT_MS,
  private val enablePublicCeFallback: Boolean = (customOkHttpClient == null),
  private val publicCeFallbackOverride: Judge0CompilerClient? = null,
  private val extraCeClientOverride312: Judge0CompilerClient? = null,
  private val extraCeClientOverride311Dl: Judge0CompilerClient? = null,
  private val maxPollDurationMs: Long = DEFAULT_MAX_POLL_DURATION_MS,
  private val backupExecutor: BackupCompilerExecutor? = null,
  private val healthMonitor: CompilerHealthMonitor? = null
) {

  private val usesManagedInterceptor = customOkHttpClient == null

  @Volatile
  private var usePublicCeFallback = false

  private val publicCeFallbackClient: Judge0CompilerClient by lazy {
    publicCeFallbackOverride ?: Judge0CompilerClient(
      config = Judge0Config(
        baseUrl = Judge0Config.PUBLIC_CE_BASE_URL,
        apiKey = "",
        rapidApiHost = ""
      ),
      pollIntervalMillis = pollIntervalMillis,
      maxPollAttempts = maxPollAttempts,
      errorHelper = errorHelper,
      retryBaseDelayMs = retryBaseDelayMs,
      maxRetryAfterWaitMs = maxRetryAfterWaitMs,
      enablePublicCeFallback = false
    )
  }

  private val extraCeMlClient312: Judge0CompilerClient by lazy {
    extraCeClientOverride312 ?: Judge0CompilerClient(
      config = Judge0Config(
        baseUrl = Judge0Config.PUBLIC_EXTRA_CE_BASE_URL,
        apiKey = "",
        rapidApiHost = ""
      ),
      pollIntervalMillis = pollIntervalMillis,
      maxPollAttempts = maxPollAttempts,
      errorHelper = errorHelper,
      retryBaseDelayMs = retryBaseDelayMs,
      maxRetryAfterWaitMs = maxRetryAfterWaitMs,
      enablePublicCeFallback = false
    )
  }

  private val extraCeMlClient311Dl: Judge0CompilerClient by lazy {
    extraCeClientOverride311Dl ?: Judge0CompilerClient(
      config = Judge0Config(
        baseUrl = Judge0Config.PUBLIC_EXTRA_CE_BASE_URL,
        apiKey = "",
        rapidApiHost = ""
      ),
      pollIntervalMillis = pollIntervalMillis,
      maxPollAttempts = maxPollAttempts,
      errorHelper = errorHelper,
      retryBaseDelayMs = retryBaseDelayMs,
      maxRetryAfterWaitMs = maxRetryAfterWaitMs,
      enablePublicCeFallback = false
    )
  }

  private fun shouldRoutePythonMlToExtraCe(): Boolean {
    if (config.isPublicExtraCeEndpoint) return false
    if (extraCeClientOverride312 != null || extraCeClientOverride311Dl != null) return true
    return usesManagedInterceptor && (config.isPublicCeEndpoint || config.isRapidApiEndpoint)
  }

  private fun shouldBypassToPublicCe(): Boolean {
    if (!enablePublicCeFallback || config.isPublicCeEndpoint) return false
    if (usePublicCeFallback) return true
    if (config.isRapidApiEndpoint && config.apiKey.isBlank()) {
      usePublicCeFallback = true
      return true
    }
    return false
  }

  private fun shouldFallbackRapidApiHttpError(response: Response<*>): Boolean {
    if (!enablePublicCeFallback || config.isPublicCeEndpoint) return false
    if (response.code() in AUTH_OR_FORBIDDEN_HTTP_CODES) return true
    if (config.isRapidApiEndpoint && (response.code() == 400 || response.code() == 404)) {
      val headerMessage = response.headers()[Judge0AuthAndErrorInterceptor.HEADER_PBRAIN_ERROR_MESSAGE].orEmpty()
      if (headerMessage.contains("host", ignoreCase = true) ||
        headerMessage.contains("subscribed", ignoreCase = true) ||
        headerMessage.contains("rapidapi", ignoreCase = true) ||
        headerMessage.contains("API key", ignoreCase = true)
      ) {
        return true
      }
    }
    return false
  }

  private val authAndErrorInterceptor = Judge0AuthAndErrorInterceptor(
    configProvider = { config },
    errorHelper = errorHelper
  )

  private val httpLoggingInterceptor = HttpLoggingInterceptor { message ->
    SafeAndroidJudge0Logger.d("Judge0Http", Judge0ErrorHelper.redactSecrets(message, config.apiKey))
  }.apply {
    level = HttpLoggingInterceptor.Level.BASIC
    redactHeader(Judge0AuthAndErrorInterceptor.HEADER_RAPIDAPI_KEY)
    redactHeader(Judge0AuthAndErrorInterceptor.HEADER_AUTH_TOKEN)
    redactHeader(Judge0AuthAndErrorInterceptor.HEADER_AUTHORIZATION)
  }

  private val okHttpClient: OkHttpClient = customOkHttpClient ?: sharedBaseOkHttpClient.newBuilder()
    .addInterceptor(authAndErrorInterceptor)
    .addInterceptor(httpLoggingInterceptor)
    .build()

  private val api: Judge0Api = Retrofit.Builder()
    .baseUrl(config.baseUrl)
    .client(okHttpClient)
    .addConverterFactory(MoshiConverterFactory.create(sharedMoshi))
    .build()
    .create(Judge0Api::class.java)

  private val resolvedLanguageCache = ConcurrentHashMap<CompilerLanguage, ResolvedJudge0Language>()

  suspend fun fetchSupportedLanguages(forceRefresh: Boolean = false): Result<Map<CompilerLanguage, ResolvedJudge0Language>> {
    if (shouldBypassToPublicCe()) {
      return publicCeFallbackClient.fetchSupportedLanguages(forceRefresh)
    }
    if (!forceRefresh && resolvedLanguageCache.size == CompilerLanguage.entries.size) {
      return Result.success(resolvedLanguageCache.toMap())
    }

    return withContext(Dispatchers.IO) {
      try {
        val response = executeGetWithRetry(endpoint = "GET languages") { api.getLanguages() }
        if (!response.isSuccessful) {
          if (shouldFallbackRapidApiHttpError(response)) {
            errorHelper.logDiagnosticWarning(
              tag = "Judge0CompilerClient",
              message = "GET languages returned HTTP ${response.code()} on ${config.baseUrl}; switching to free public Judge0 CE.",
              apiKeyToRedact = config.apiKey
            )
            errorHelper.clearLatestError()
            usePublicCeFallback = true
            return@withContext publicCeFallbackClient.fetchSupportedLanguages(forceRefresh)
          }
          val apiError = extractOrRecordHttpError(response, endpoint = "GET languages")
          return@withContext Result.failure(IllegalStateException(apiError.userMessage))
        }
        val catalog = response.body().orEmpty()
        val mapped = resolveCatalogLanguages(catalog)
        resolvedLanguageCache.clear()
        resolvedLanguageCache.putAll(mapped)
        Result.success(mapped)
      } catch (e: Exception) {
        if (usesManagedInterceptor && e is IOException) {
          val tracked = errorHelper.latestError.value
          Result.failure(IllegalStateException(tracked?.userMessage ?: e.localizedMessage ?: "Network error", e))
        } else {
          val apiError = errorHelper.fromException(e, endpoint = "GET languages", apiKeyToRedact = config.apiKey)
          Result.failure(IllegalStateException(apiError.userMessage, e))
        }
      }
    }
  }

  suspend fun resolveLanguage(language: CompilerLanguage): ResolvedJudge0Language {
    if (shouldBypassToPublicCe()) {
      return publicCeFallbackClient.resolveLanguage(language)
    }
    resolvedLanguageCache[language]?.let { return it }

    // Default Judge0 CE host IDs and versions are already verified in CompilerLanguage,
    // avoiding unnecessary /languages requests that consume public rate-limit quota.
    if (config.isPublicCeEndpoint) {
      val verifiedCe = ResolvedJudge0Language(
        language = language,
        judge0Id = language.defaultJudge0Id,
        compilerVersionName = language.defaultCompilerVersion
      )
      resolvedLanguageCache[language] = verifiedCe
      return verifiedCe
    }

    val fetched = fetchSupportedLanguages(forceRefresh = false)
    if (fetched.isSuccess) {
      fetched.getOrNull()?.get(language)?.let { return it }
    }
    val fallback = ResolvedJudge0Language(
      language = language,
      judge0Id = language.defaultJudge0Id,
      compilerVersionName = language.defaultCompilerVersion
    )
    resolvedLanguageCache[language] = fallback
    return fallback
  }

  suspend fun executeProgramByLanguageId(
    languageIdKey: String?,
    code: String,
    stdin: String = ""
  ): CodeExecutionResult {
    val language = CompilerLanguage.fromId(languageIdKey)
      ?: return CodeExecutionResult(
        success = false,
        statusDescription = "Unsupported Language",
        runtimeError = "Unsupported programming language: \"${languageIdKey ?: ""}\". Supported languages: ${
          CompilerLanguage.entries.joinToString { it.displayName }
        }."
      )
    return executeProgram(language = language, code = code, stdin = stdin)
  }

  suspend fun executeProgram(
    language: CompilerLanguage,
    code: String,
    stdin: String = ""
  ): CodeExecutionResult {
    if (code.isBlank()) {
      return CodeExecutionResult(
        success = false,
        language = language,
        compilerVersion = language.defaultCompilerVersion,
        statusDescription = "Validation Error",
        compilerError = "Source code cannot be empty. Write or select a ${language.displayName} program before clicking Run.",
        friendlyErrorHeadline = "Validation error: Source code cannot be empty."
      )
    }

    var primaryResult: CodeExecutionResult? = null
    if (language == CompilerLanguage.PYTHON && shouldRoutePythonMlToExtraCe()) {
      val analysis = PythonMlExecutionSupport.analyzePythonCode(code)
      if (analysis.requiresMlRuntime) {
        val target = analysis.targetRuntime
        val mlClient = when (target) {
          MlRuntimeTarget.EXTRA_CE_PYTHON_ML_311_DL -> extraCeMlClient311Dl
          MlRuntimeTarget.EXTRA_CE_PYTHON_ML_312 -> extraCeMlClient312
          MlRuntimeTarget.STANDARD_PYTHON_CE -> null
        }
        if (mlClient != null) {
          primaryResult = mlClient.executeWithJudge0Id(
            judge0Id = target.judge0Id,
            compilerVersionName = target.versionLabel,
            language = CompilerLanguage.PYTHON,
            code = code,
            stdin = stdin
          )
        }
      }
    }

    if (primaryResult == null) {
      val resolved = try {
        resolveLanguage(language)
      } catch (_: Exception) {
        ResolvedJudge0Language(language, language.defaultJudge0Id, language.defaultCompilerVersion)
      }

      primaryResult = executeWithJudge0Id(
        judge0Id = resolved.judge0Id,
        compilerVersionName = resolved.compilerVersionName,
        language = language,
        code = code,
        stdin = stdin
      )
    }

    val finalResult = resolveWithBackupFailover(
      language = language,
      code = code,
      stdin = stdin,
      primaryResult = primaryResult
    )

    com.example.data.PbrainActivityTracker.recordCodeExecution(
      language = language,
      sourceCode = code,
      result = finalResult
    )
    return finalResult
  }

  private suspend fun resolveWithBackupFailover(
    language: CompilerLanguage,
    code: String,
    stdin: String,
    primaryResult: CodeExecutionResult
  ): CodeExecutionResult {
    if (!isServiceUnavailableForFailover(primaryResult)) {
      healthMonitor?.reportPrimarySuccess(CompilerHealthMonitor.resolvePrimaryName(config))
      return primaryResult
    }

    val failureReason = primaryResult.statusDescription.ifBlank { "Primary unavailable" }
    healthMonitor?.reportPrimaryUnavailable(
      reason = primaryResult.runtimeError.ifBlank { failureReason },
      primaryName = CompilerHealthMonitor.resolvePrimaryName(config)
    )

    val backup = backupExecutor ?: return primaryResult
    val backupResult = backup.executeBackup(
      language = language,
      rawCode = code,
      stdin = stdin,
      primaryFailureReason = failureReason
    )

    if (backupResult != null) {
      errorHelper.clearLatestError()
      val supportedBackup = backup.verifySupportedLanguages(forceRefresh = false)
      healthMonitor?.reportBackupSuccess(
        backupProviderName = backupResult.executedProvider,
        supportedLanguages = supportedBackup,
        missingCredentialsNote = backup.buildMissingCredentialsNotice()
      )
      return backupResult
    }

    val missingCredNote = backup.buildMissingCredentialsNotice()
    healthMonitor?.reportAllUnavailable(
      reason = "Primary ($failureReason) and backup providers are currently unavailable.",
      missingCredentialsNote = missingCredNote
    )
    val backupNote = missingCredNote?.let { "\nBackup info: $it" }.orEmpty()
    return primaryResult.copy(
      friendlyErrorHeadline = primaryResult.friendlyErrorHeadline.ifBlank {
        resolveFriendlyHeadlineForResult(primaryResult)
      },
      runtimeError = "${primaryResult.runtimeError}$backupNote".trim(),
      executedProvider = "${primaryResult.executedProvider} (Backup Unavailable)"
    )
  }

  private fun isServiceUnavailableForFailover(result: CodeExecutionResult): Boolean {
    if (result.success) return false
    if (isTransientContainerError(result)) return true
    if (result.statusId != null) return false
    val status = result.statusDescription.lowercase()
    return status.contains("server error") ||
      status.contains("network error") ||
      status.contains("timeout") ||
      status.contains("rate limit") ||
      status.contains("invalid api response") ||
      status.contains("authentication error") ||
      status.contains("access forbidden") ||
      status.contains("api error")
  }

  internal fun isTransientContainerError(result: CodeExecutionResult): Boolean {
    if (result.success) return false
    if (result.statusId == STATUS_INTERNAL_ERROR) return true
    val combined = "${result.statusDescription}\n${result.runtimeError}\n${result.compilerError}"
    return combined.contains("crun", ignoreCase = true) ||
      combined.contains("OCI runtime error", ignoreCase = true) ||
      combined.contains("Resource temporarily unavailable", ignoreCase = true)
  }

  private fun resolveFriendlyHeadlineForResult(result: CodeExecutionResult): String {
    val status = result.statusDescription.lowercase()
    return when {
      result.compilerError.isNotBlank() || status.contains("compilation") ->
        Judge0ErrorHelper.FRIENDLY_COMPILATION_ERROR
      status.contains("network") || status.contains("timeout") ->
        Judge0ErrorHelper.FRIENDLY_NETWORK_ERROR
      status.contains("server") ->
        Judge0ErrorHelper.FRIENDLY_SERVER_UNAVAILABLE
      status.contains("authentication") || status.contains("forbidden") ||
        status.contains("rate limit") || status.contains("api error") ->
        Judge0ErrorHelper.FRIENDLY_API_ERROR
      else -> Judge0ErrorHelper.FRIENDLY_RUNTIME_ERROR
    }
  }

  suspend fun executeWithExplicitLanguageId(
    judge0LanguageId: Int,
    compilerVersionName: String,
    code: String,
    stdin: String = ""
  ): CodeExecutionResult {
    if (code.isBlank()) {
      return CodeExecutionResult(
        success = false,
        language = null,
        compilerVersion = compilerVersionName,
        statusDescription = "Validation Error",
        compilerError = "Source code cannot be empty before running."
      )
    }
    val result = executeWithJudge0Id(
      judge0Id = judge0LanguageId,
      compilerVersionName = compilerVersionName,
      language = null,
      code = code,
      stdin = stdin
    )
    com.example.data.PbrainActivityTracker.recordCodeExecution(
      language = result.language ?: CompilerLanguage.entries.find { it.defaultJudge0Id == judge0LanguageId },
      sourceCode = code,
      result = result
    )
    return result
  }

  private suspend fun executeWithJudge0Id(
    judge0Id: Int,
    compilerVersionName: String,
    language: CompilerLanguage?,
    code: String,
    stdin: String,
    allowCompileTimeoutRetry: Boolean = true,
    allowTransientInternalRetry: Boolean = true
  ): CodeExecutionResult = withContext(Dispatchers.IO) {
    val resolvedLang = language ?: CompilerLanguage.entries.find { it.defaultJudge0Id == judge0Id }

    if (shouldBypassToPublicCe()) {
      errorHelper.clearAuthAndForbiddenErrors()
      val ceJudge0Id = resolvedLang?.defaultJudge0Id ?: judge0Id
      val ceVersion = resolvedLang?.defaultCompilerVersion ?: compilerVersionName
      return@withContext publicCeFallbackClient.executeWithJudge0Id(
        judge0Id = ceJudge0Id,
        compilerVersionName = ceVersion,
        language = resolvedLang,
        code = code,
        stdin = stdin,
        allowCompileTimeoutRetry = allowCompileTimeoutRetry,
        allowTransientInternalRetry = allowTransientInternalRetry
      )
    }

    try {
      val normalizedCode = normalizeSourceWhitespace(code)
      val normalizedStdin = normalizeStdinForExecution(resolvedLang, stdin)
      val preparedCode = prepareSourceForExecution(language = resolvedLang, rawCode = normalizedCode)
      val request = Judge0SubmissionRequest(
        languageId = judge0Id,
        sourceCode = encodeBase64(preparedCode),
        stdin = if (normalizedStdin.isEmpty()) null else encodeBase64(normalizedStdin)
      )

      val submitResponse = executeSubmissionWithoutDuplicateRetry(
        endpoint = "POST submissions"
      ) {
        api.createSubmission(
          base64Encoded = true,
          wait = false,
          request = request
        )
      }

      if (!submitResponse.isSuccessful) {
        if (shouldFallbackRapidApiHttpError(submitResponse)) {
          errorHelper.logDiagnosticWarning(
            tag = "Judge0CompilerClient",
            message = "POST submissions returned HTTP ${submitResponse.code()} on ${config.baseUrl}; falling back to free public Judge0 CE.",
            apiKeyToRedact = config.apiKey
          )
          errorHelper.clearLatestError()
          usePublicCeFallback = true
          val ceJudge0Id = resolvedLang?.defaultJudge0Id ?: judge0Id
          val ceVersion = resolvedLang?.defaultCompilerVersion ?: compilerVersionName
          return@withContext publicCeFallbackClient.executeWithJudge0Id(
            judge0Id = ceJudge0Id,
            compilerVersionName = ceVersion,
            language = resolvedLang,
            code = code,
            stdin = stdin,
            allowCompileTimeoutRetry = allowCompileTimeoutRetry,
            allowTransientInternalRetry = allowTransientInternalRetry
          )
        }
        val apiError = extractOrRecordHttpError(submitResponse, endpoint = "POST submissions")
        val stopMessage = "[POST submissions] Execution stopped with ${apiError.statusLabel}: ${apiError.userMessage}"
        if (apiError.category == Judge0ErrorCategory.SERVER_ERROR || apiError.category == Judge0ErrorCategory.RATE_LIMITED) {
          errorHelper.logDiagnosticWarning(
            tag = "Judge0Retry",
            message = stopMessage,
            apiKeyToRedact = config.apiKey
          )
        } else {
          errorHelper.logDiagnosticError(
            tag = "Judge0Retry",
            message = stopMessage,
            apiKeyToRedact = config.apiKey
          )
        }
        return@withContext CodeExecutionResult(
          success = false,
          language = resolvedLang ?: language,
          compilerVersion = compilerVersionName,
          statusDescription = apiError.statusLabel,
          runtimeError = apiError.userMessage
        )
      }

      val token = submitResponse.body()?.token?.trim().orEmpty()
      if (token.isEmpty()) {
        errorHelper.logDiagnosticError(
          tag = "Judge0CompilerClient",
          message = "[POST submissions] Server returned HTTP ${submitResponse.code()} without a submission token.",
          apiKeyToRedact = config.apiKey
        )
        return@withContext CodeExecutionResult(
          success = false,
          language = resolvedLang ?: language,
          compilerVersion = compilerVersionName,
          statusDescription = "Invalid API Response",
          runtimeError = "Judge0 did not return a submission token."
        )
      }

      val result = pollUntilComplete(
        token = token,
        language = resolvedLang ?: language,
        compilerVersion = compilerVersionName,
        sourceCode = normalizedCode
      )
      if (!result.success &&
        allowCompileTimeoutRetry &&
        result.statusId == STATUS_COMPILATION_ERROR &&
        result.compilerError.contains("Compilation time limit exceeded", ignoreCase = true)
      ) {
        errorHelper.logDiagnosticWarning(
          tag = "Judge0Retry",
          message = "Compilation time limit exceeded on token=$token; retrying single compile submission.",
          apiKeyToRedact = config.apiKey
        )
        delay(600L)
        return@withContext executeWithJudge0Id(
          judge0Id = judge0Id,
          compilerVersionName = compilerVersionName,
          language = resolvedLang ?: language,
          code = code,
          stdin = stdin,
          allowCompileTimeoutRetry = false,
          allowTransientInternalRetry = allowTransientInternalRetry
        )
      }
      if (!result.success && allowTransientInternalRetry && isTransientContainerError(result)) {
        errorHelper.logDiagnosticWarning(
          tag = "Judge0Retry",
          message = "Transient Judge0 internal/container error on token=$token (${result.statusDescription}); retrying single submission.",
          apiKeyToRedact = config.apiKey
        )
        delay(700L)
        return@withContext executeWithJudge0Id(
          judge0Id = judge0Id,
          compilerVersionName = compilerVersionName,
          language = resolvedLang ?: language,
          code = code,
          stdin = stdin,
          allowCompileTimeoutRetry = allowCompileTimeoutRetry,
          allowTransientInternalRetry = false
        )
      }
      result
    } catch (e: CancellationException) {
      throw e
    } catch (e: IOException) {
      val apiError = if (usesManagedInterceptor) {
        errorHelper.latestError.value?.takeIf { it.category == Judge0ErrorCategory.NETWORK || it.category == Judge0ErrorCategory.TIMEOUT }
          ?: errorHelper.fromException(e, endpoint = "Judge0 API", apiKeyToRedact = config.apiKey)
      } else {
        errorHelper.fromException(e, endpoint = "Judge0 API", apiKeyToRedact = config.apiKey)
      }
      CodeExecutionResult(
        success = false,
        language = resolvedLang ?: language,
        compilerVersion = compilerVersionName,
        statusDescription = apiError.statusLabel,
        runtimeError = apiError.userMessage
      )
    } catch (e: Exception) {
      val apiError = errorHelper.fromException(e, endpoint = "Judge0 API", apiKeyToRedact = config.apiKey)
      CodeExecutionResult(
        success = false,
        language = resolvedLang ?: language,
        compilerVersion = compilerVersionName,
        statusDescription = apiError.statusLabel,
        runtimeError = apiError.userMessage
      )
    } catch (t: Throwable) {
      val msg = t.localizedMessage ?: t.javaClass.simpleName
      CodeExecutionResult(
        success = false,
        language = resolvedLang ?: language,
        compilerVersion = compilerVersionName,
        statusDescription = if (t is OutOfMemoryError) "Output Too Large" else "Execution Error",
        runtimeError = if (t is OutOfMemoryError) {
          "Program output or graphics exceeded device memory limits. Reduce printed output or image size and run again."
        } else {
          "Execution failed safely: $msg"
        }
      )
    }
  }

  private suspend fun pollUntilComplete(
    token: String,
    language: CompilerLanguage?,
    compilerVersion: String,
    sourceCode: String
  ): CodeExecutionResult {
    var consecutiveErrors = 0
    var lastStatusDescription = "In Queue"
    val pollStartMs = System.currentTimeMillis()
    for (attempt in 1..maxPollAttempts) {
      val elapsedMs = System.currentTimeMillis() - pollStartMs
      if (attempt > 1 && maxPollDurationMs > 0L && elapsedMs >= maxPollDurationMs) {
        break
      }
      val baseWaitMs = when {
        attempt == 1 -> minOf(pollIntervalMillis, 650L)
        attempt <= 4 -> pollIntervalMillis
        else -> minOf(pollIntervalMillis * 2L, 1800L)
      }
      val cappedWaitMs = if (maxPollDurationMs > 0L) {
        minOf(baseWaitMs, (maxPollDurationMs - elapsedMs).coerceAtLeast(1L))
      } else {
        baseWaitMs
      }
      delay(cappedWaitMs)

      val remainingMs = if (maxPollDurationMs > 0L) {
        (maxPollDurationMs - (System.currentTimeMillis() - pollStartMs)).coerceAtLeast(0L)
      } else {
        Long.MAX_VALUE
      }
      if (attempt > 1 && maxPollDurationMs > 0L && remainingMs <= 0L) {
        break
      }

      val pollResp = try {
        executeGetWithRetry(
          endpoint = "GET submissions/$token",
          maxAttempts = 2,
          maxSleepCapMs = remainingMs
        ) {
          api.getSubmission(token = token, base64Encoded = true)
        }
      } catch (e: CancellationException) {
        throw e
      } catch (e: SocketTimeoutException) {
        consecutiveErrors++
        errorHelper.logDiagnosticWarning(
          tag = "Judge0Poll",
          message = "Poll timeout for existing token=$token ($consecutiveErrors/$MAX_CONSECUTIVE_POLL_TRANSIENT_ERRORS): ${e.localizedMessage}",
          apiKeyToRedact = config.apiKey
        )
        if (consecutiveErrors >= MAX_CONSECUTIVE_POLL_TRANSIENT_ERRORS) throw e
        continue
      } catch (e: IOException) {
        consecutiveErrors++
        errorHelper.logDiagnosticWarning(
          tag = "Judge0Poll",
          message = "Poll I/O error for existing token=$token ($consecutiveErrors/$MAX_CONSECUTIVE_POLL_TRANSIENT_ERRORS): ${e.localizedMessage}",
          apiKeyToRedact = config.apiKey
        )
        if (consecutiveErrors >= MAX_CONSECUTIVE_POLL_TRANSIENT_ERRORS) throw e
        continue
      }

      if (!pollResp.isSuccessful) {
        val code = pollResp.code()
        if (code in RETRYABLE_HTTP_CODES) {
          consecutiveErrors++
          errorHelper.logDiagnosticWarning(
            tag = "Judge0Poll",
            message = "Transient HTTP $code while polling existing token=$token ($consecutiveErrors/$MAX_CONSECUTIVE_POLL_TRANSIENT_ERRORS); will not re-submit duplicate.",
            apiKeyToRedact = config.apiKey
          )
          if (consecutiveErrors < MAX_CONSECUTIVE_POLL_TRANSIENT_ERRORS &&
            attempt < maxPollAttempts &&
            (maxPollDurationMs <= 0L || (System.currentTimeMillis() - pollStartMs) < maxPollDurationMs)
          ) {
            pollResp.errorBody()?.close()
            continue
          }
        }
        val apiError = extractOrRecordHttpError(pollResp, endpoint = "GET submissions/$token")
        errorHelper.logDiagnosticError(
          tag = "Judge0Poll",
          message = "Polling aborted for token=$token with HTTP ${pollResp.code()} (${apiError.statusLabel}).",
          apiKeyToRedact = config.apiKey
        )
        return CodeExecutionResult(
          success = false,
          language = language,
          compilerVersion = compilerVersion,
          statusDescription = apiError.statusLabel,
          runtimeError = apiError.userMessage,
          submissionToken = token
        )
      }

      consecutiveErrors = 0
      val body = pollResp.body() ?: continue
      val statusId = body.status?.id ?: 0
      val statusDesc = body.status?.description ?: "Unknown"
      lastStatusDescription = statusDesc

      // Judge0 status ID 1 = In Queue, 2 = Processing
      if (statusId == STATUS_IN_QUEUE || statusId == STATUS_PROCESSING || statusId == 0) {
        continue
      }

      errorHelper.clearLatestError()
      return withContext(Dispatchers.Default) {
        val stdout = decodeBase64Safely(body.stdout, maxEncodedChars = MAX_ENCODED_STDOUT_CHARS)
        val stderr = capConsoleText(
          decodeBase64Safely(body.stderr, maxEncodedChars = MAX_ENCODED_ERROR_CHARS),
          maxChars = MAX_DISPLAY_ERROR_CHARS,
          maxLines = MAX_DISPLAY_ERROR_LINES
        )
        val compileOutput = capConsoleText(
          decodeBase64Safely(body.compileOutput, maxEncodedChars = MAX_ENCODED_ERROR_CHARS),
          maxChars = MAX_DISPLAY_ERROR_CHARS,
          maxLines = MAX_DISPLAY_ERROR_LINES
        )
        val message = capConsoleText(
          decodeBase64Safely(body.message, maxEncodedChars = MAX_ENCODED_ERROR_CHARS),
          maxChars = MAX_DISPLAY_ERROR_CHARS,
          maxLines = MAX_DISPLAY_ERROR_LINES
        )
        val memoryKb = body.memory?.toInt()
        val timeStr = body.time?.trim()?.takeIf { it.isNotEmpty() }

        when (statusId) {
          STATUS_ACCEPTED -> {
            val extracted = UniversalGraphRenderingEngine.extractVisualOutput(language, stdout)
            val plotErr = extracted.plotErrorMessage.trim()
            val hasFatalPlotError = extracted.plots.isEmpty() && plotErr.isNotBlank()
            val combinedRuntimeErr = listOf(stderr, plotErr)
              .filter { it.isNotBlank() }
              .joinToString("\n")
            CodeExecutionResult(
              success = !hasFatalPlotError,
              language = language,
              compilerVersion = compilerVersion,
              statusId = statusId,
              statusDescription = if (hasFatalPlotError) "Graph Render Error" else statusDesc,
              exitStatus = "0",
              output = capConsoleText(extracted.cleanStdout, MAX_DISPLAY_STDOUT_CHARS, MAX_DISPLAY_STDOUT_LINES),
              compilerError = "",
              runtimeError = capConsoleText(combinedRuntimeErr, MAX_DISPLAY_ERROR_CHARS, MAX_DISPLAY_ERROR_LINES),
              executionTimeSeconds = timeStr,
              memoryKb = memoryKb,
              submissionToken = token,
              generatedPlots = extracted.plots,
              plotlyCharts = extracted.plotlyCharts,
              dataTables = extracted.dataTables
            )
          }

          STATUS_COMPILATION_ERROR -> {
            val compErr = compileOutput.ifBlank {
              stderr.ifBlank { message.ifBlank { "Compilation failed." } }
            }.trim()
            CodeExecutionResult(
              success = false,
              language = language,
              compilerVersion = compilerVersion,
              statusId = statusId,
              statusDescription = statusDesc,
              exitStatus = "compile_error",
              output = capConsoleText(stdout, MAX_DISPLAY_STDOUT_CHARS, MAX_DISPLAY_STDOUT_LINES),
              compilerError = capConsoleText(compErr, MAX_DISPLAY_ERROR_CHARS, MAX_DISPLAY_ERROR_LINES),
              runtimeError = "",
              executionTimeSeconds = timeStr,
              memoryKb = memoryKb,
              submissionToken = token,
              friendlyErrorHeadline = Judge0ErrorHelper.FRIENDLY_COMPILATION_ERROR
            )
          }

          STATUS_TIME_LIMIT_EXCEEDED -> {
            val cleanStdout = UniversalGraphRenderingEngine.extractVisualOutput(language, stdout).cleanStdout
            val timeoutRaw = buildString {
              append("Execution exceeded time limit (TLE).")
              if (stderr.isNotBlank()) append("\n$stderr")
              if (message.isNotBlank()) append("\n$message")
            }
            val timeoutDetail = UniversalGraphRenderingEngine.formatGraphOrRuntimeError(
              language = language,
              rawError = timeoutRaw,
              sourceCode = sourceCode,
              statusDescription = statusDesc
            )
            CodeExecutionResult(
              success = false,
              language = language,
              compilerVersion = compilerVersion,
              statusId = statusId,
              statusDescription = statusDesc,
              exitStatus = "timeout",
              output = capConsoleText(cleanStdout, MAX_DISPLAY_STDOUT_CHARS, MAX_DISPLAY_STDOUT_LINES),
              compilerError = "",
              runtimeError = capConsoleText(timeoutDetail, MAX_DISPLAY_ERROR_CHARS, MAX_DISPLAY_ERROR_LINES),
              executionTimeSeconds = timeStr,
              memoryKb = memoryKb,
              submissionToken = token,
              friendlyErrorHeadline = Judge0ErrorHelper.FRIENDLY_RUNTIME_ERROR
            )
          }

          else -> {
            val cleanStdout = UniversalGraphRenderingEngine.extractVisualOutput(language, stdout).cleanStdout
            val runtimeRaw = buildString {
              if (stderr.isNotBlank()) append(stderr.trim())
              if (message.isNotBlank()) {
                if (isNotEmpty()) append("\n")
                append(message.trim())
              }
              if (compileOutput.isNotBlank() && isEmpty()) {
                append(compileOutput.trim())
              }
              if (isEmpty()) {
                append("Execution ended with status: $statusDesc")
              }
            }
            val runtimeDetail = UniversalGraphRenderingEngine.formatGraphOrRuntimeError(
              language = language,
              rawError = runtimeRaw,
              sourceCode = sourceCode,
              statusDescription = statusDesc
            )
            CodeExecutionResult(
              success = false,
              language = language,
              compilerVersion = compilerVersion,
              statusId = statusId,
              statusDescription = statusDesc,
              exitStatus = statusId.toString(),
              output = capConsoleText(cleanStdout, MAX_DISPLAY_STDOUT_CHARS, MAX_DISPLAY_STDOUT_LINES),
              compilerError = "",
              runtimeError = capConsoleText(runtimeDetail, MAX_DISPLAY_ERROR_CHARS, MAX_DISPLAY_ERROR_LINES),
              executionTimeSeconds = timeStr,
              memoryKb = memoryKb,
              submissionToken = token,
              friendlyErrorHeadline = Judge0ErrorHelper.FRIENDLY_RUNTIME_ERROR
            )
          }
        }
      }
    }

    errorHelper.logDiagnosticWarning(
      tag = "Judge0Poll",
      message = "Polling timeout after ${System.currentTimeMillis() - pollStartMs}ms for token=$token (lastStatus=$lastStatusDescription).",
      apiKeyToRedact = config.apiKey
    )
    return CodeExecutionResult(
      success = false,
      language = language,
      compilerVersion = compilerVersion,
      statusDescription = "Polling Timeout",
      runtimeError = "Execution timed out waiting for the compiler server (last status: $lastStatusDescription). Try running again in a moment.",
      submissionToken = token
    )
  }

  internal fun resolveCatalogLanguages(catalog: List<Judge0LanguageDto>): Map<CompilerLanguage, ResolvedJudge0Language> {
    val result = mutableMapOf<CompilerLanguage, ResolvedJudge0Language>()
    for (lang in CompilerLanguage.entries) {
      val match = findBestLanguageMatch(lang, catalog)
      if (match != null) {
        result[lang] = ResolvedJudge0Language(
          language = lang,
          judge0Id = match.id,
          compilerVersionName = match.name
        )
      } else {
        result[lang] = ResolvedJudge0Language(
          language = lang,
          judge0Id = lang.defaultJudge0Id,
          compilerVersionName = lang.defaultCompilerVersion
        )
      }
    }
    return result
  }

  private fun findBestLanguageMatch(
    language: CompilerLanguage,
    catalog: List<Judge0LanguageDto>
  ): Judge0LanguageDto? {
    val candidates = when (language) {
      CompilerLanguage.C -> catalog.filter {
        it.name.startsWith("C (GCC", ignoreCase = true) ||
          it.name.startsWith("C (Clang", ignoreCase = true) ||
          it.name.equals("C", ignoreCase = true)
      }.sortedWith(
        compareByDescending<Judge0LanguageDto> { it.name.contains("GCC", ignoreCase = true) }
          .thenByDescending { extractVersionScore(it.name) }
      )

      CompilerLanguage.CPP -> catalog.filter {
        it.name.startsWith("C++ (", ignoreCase = true) || it.name.equals("C++", ignoreCase = true)
      }.sortedWith(
        compareByDescending<Judge0LanguageDto> { it.name.contains("GCC", ignoreCase = true) }
          .thenByDescending { extractVersionScore(it.name) }
      )

      CompilerLanguage.JAVA -> catalog.filter {
        it.name.startsWith("Java (", ignoreCase = true) || it.name.equals("Java", ignoreCase = true)
      }.sortedByDescending { extractVersionScore(it.name) }

      CompilerLanguage.PYTHON -> catalog.filter {
        it.name.startsWith("Python (3", ignoreCase = true) ||
          it.name.startsWith("Python 3", ignoreCase = true) ||
          it.name.startsWith("Python (", ignoreCase = true)
      }.sortedWith(
        compareByDescending<Judge0LanguageDto> { it.name.contains("3.") || it.name.contains("(3") }
          .thenByDescending { extractVersionScore(it.name) }
      )

      CompilerLanguage.KOTLIN -> catalog.filter {
        it.name.startsWith("Kotlin (", ignoreCase = true) || it.name.equals("Kotlin", ignoreCase = true)
      }.sortedByDescending { extractVersionScore(it.name) }

      CompilerLanguage.JAVASCRIPT -> catalog.filter {
        it.name.startsWith("JavaScript (Node", ignoreCase = true) ||
          it.name.startsWith("JavaScript (", ignoreCase = true)
      }.sortedByDescending { extractVersionScore(it.name) }

      CompilerLanguage.CSHARP -> catalog.filter {
        it.name.startsWith("C# (", ignoreCase = true) || it.name.equals("C#", ignoreCase = true)
      }.sortedWith(
        compareByDescending<Judge0LanguageDto> { it.name.contains("Mono", ignoreCase = true) || it.name.contains(".NET", ignoreCase = true) }
          .thenByDescending { extractVersionScore(it.name) }
      )

      CompilerLanguage.GO -> catalog.filter {
        it.name.startsWith("Go (", ignoreCase = true) || it.name.equals("Go", ignoreCase = true)
      }.sortedByDescending { extractVersionScore(it.name) }

      CompilerLanguage.RUBY -> catalog.filter {
        it.name.startsWith("Ruby (", ignoreCase = true) || it.name.equals("Ruby", ignoreCase = true)
      }.sortedByDescending { extractVersionScore(it.name) }

      CompilerLanguage.PHP -> catalog.filter {
        it.name.startsWith("PHP (", ignoreCase = true) || it.name.equals("PHP", ignoreCase = true)
      }.sortedByDescending { extractVersionScore(it.name) }

      CompilerLanguage.R -> catalog.filter {
        it.name.startsWith("R (", ignoreCase = true) || it.name.equals("R", ignoreCase = true)
      }.sortedWith(
        // R (4.0.0) executes cleanly in ~0.2s on Judge0 CE whereas R (4.4.1) often exceeds the 5s default CPU limit
        compareByDescending<Judge0LanguageDto> { it.id == 80 || it.name.contains("4.0") }
          .thenByDescending { extractVersionScore(it.name) }
      )

      CompilerLanguage.BASH -> catalog.filter {
        it.name.startsWith("Bash (", ignoreCase = true) || it.name.equals("Bash", ignoreCase = true)
      }.sortedWith(
        compareByDescending<Judge0LanguageDto> { it.id == 46 }
          .thenByDescending { extractVersionScore(it.name) }
      )
    }
    return candidates.firstOrNull()
  }

  private fun extractVersionScore(name: String): Long {
    val nums = Regex("\\d+").findAll(name).mapNotNull { it.value.toLongOrNull() }.take(3).toList()
    val major = nums.getOrElse(0) { 0L }
    val minor = nums.getOrElse(1) { 0L }
    val patch = nums.getOrElse(2) { 0L }
    return major * 1_000_000L + minor * 1_000L + patch
  }

  private fun extractOrRecordHttpError(response: Response<*>, endpoint: String): Judge0ApiError {
    val headerMsg = response.headers()[Judge0AuthAndErrorInterceptor.HEADER_PBRAIN_ERROR_MESSAGE]
    val headerStatus = response.headers()[Judge0AuthAndErrorInterceptor.HEADER_PBRAIN_ERROR_STATUS]
    val isRapidApi = config.isRapidApiEndpoint

    if (!headerMsg.isNullOrBlank() && !headerStatus.isNullOrBlank()) {
      val category = response.headers()[Judge0AuthAndErrorInterceptor.HEADER_PBRAIN_ERROR_CATEGORY]
        ?.let { name -> runCatching { Judge0ErrorCategory.valueOf(name) }.getOrNull() }
        ?: Judge0ErrorCategory.UNKNOWN
      return Judge0ApiError(
        httpCode = response.code(),
        category = category,
        statusLabel = headerStatus,
        userMessage = headerMsg,
        retryAfterSeconds = errorHelper.parseRetryAfterSeconds(response.headers()[Judge0AuthAndErrorInterceptor.HEADER_RETRY_AFTER]),
        endpoint = endpoint
      )
    }

    val rawBody = runCatching { response.errorBody()?.string() }.getOrNull()
    return errorHelper.recordHttpError(
      code = response.code(),
      rawBody = rawBody,
      retryAfterHeader = response.headers()[Judge0AuthAndErrorInterceptor.HEADER_RETRY_AFTER],
      endpoint = endpoint,
      isRapidApi = isRapidApi,
      hasApiKey = config.apiKey.isNotBlank(),
      apiKeyToRedact = config.apiKey
    )
  }

  /**
   * Executes a submission POST safely: retries up to [maxAttempts] ONLY on gateway/rate-limit
   * HTTP responses (429/502/503/504) or pre-request connection failures (`ConnectException` /
   * `UnknownHostException`) where no submission token was created. Socket/stream timeouts after
   * sending the request are NOT retried to prevent duplicate Judge0 submissions.
   */
  private suspend fun <T> executeSubmissionWithoutDuplicateRetry(
    endpoint: String,
    maxAttempts: Int = DEFAULT_MAX_SUBMIT_ATTEMPTS,
    call: suspend () -> Response<T>
  ): Response<T> {
    var attempt = 0
    var lastResponse: Response<T>? = null
    while (attempt < maxAttempts) {
      attempt++
      val response = try {
        call()
      } catch (e: CancellationException) {
        throw e
      } catch (e: IOException) {
        val isPreConnectFailure = e is ConnectException || e is UnknownHostException
        if (!isPreConnectFailure || attempt >= maxAttempts) {
          errorHelper.logDiagnosticWarning(
            tag = "Judge0Retry",
            message = "[$endpoint] Not retrying POST after ${e.javaClass.simpleName} on attempt $attempt/$maxAttempts to avoid duplicate submission.",
            apiKeyToRedact = config.apiKey
          )
          throw e
        }
        val waitMs = computeBackoffMs(attempt = attempt, retryAfterSeconds = null, capMs = Long.MAX_VALUE)
        errorHelper.logDiagnosticWarning(
          tag = "Judge0Retry",
          message = "[$endpoint] Pre-connect ${e.javaClass.simpleName} on attempt $attempt/$maxAttempts; retrying safely in ${waitMs}ms.",
          apiKeyToRedact = config.apiKey
        )
        delay(waitMs)
        continue
      }

      if (response.isSuccessful) {
        if (attempt > 1) {
          errorHelper.logDiagnosticInfo(
            tag = "Judge0Retry",
            message = "[$endpoint] Submission succeeded cleanly on retry attempt $attempt/$maxAttempts.",
            apiKeyToRedact = config.apiKey
          )
        }
        errorHelper.clearLatestError()
        return response
      }

      if (response.code() !in RETRYABLE_HTTP_CODES) {
        return response
      }

      lastResponse = response
      if (attempt < maxAttempts) {
        val retryAfterSec = errorHelper.parseRetryAfterSeconds(
          response.headers()[Judge0AuthAndErrorInterceptor.HEADER_RETRY_AFTER]
        )
        val waitMs = computeBackoffMs(attempt = attempt, retryAfterSeconds = retryAfterSec, capMs = Long.MAX_VALUE)
        errorHelper.logDiagnosticWarning(
          tag = "Judge0Retry",
          message = "[$endpoint] Gateway returned HTTP ${response.code()} on attempt $attempt/$maxAttempts (no token created); retrying in ${waitMs}ms.",
          apiKeyToRedact = config.apiKey
        )
        response.errorBody()?.close()
        delay(waitMs)
      }
    }
    errorHelper.logDiagnosticWarning(
      tag = "Judge0Retry",
      message = "[$endpoint] Exhausted all $maxAttempts safe submission attempts (last HTTP ${lastResponse?.code()}).",
      apiKeyToRedact = config.apiKey
    )
    return lastResponse!!
  }

  /**
   * Executes idempotent GET calls (status polling or language catalog) with bounded retries,
   * exponential backoff + jitter, error-body cleanup, and poll deadline respect.
   */
  private suspend fun <T> executeGetWithRetry(
    endpoint: String,
    maxAttempts: Int = DEFAULT_MAX_GET_ATTEMPTS,
    maxSleepCapMs: Long = Long.MAX_VALUE,
    call: suspend () -> Response<T>
  ): Response<T> {
    var attempt = 0
    var lastResponse: Response<T>? = null
    while (attempt < maxAttempts) {
      attempt++
      val response = try {
        call()
      } catch (e: CancellationException) {
        throw e
      } catch (e: IOException) {
        if (attempt >= maxAttempts) throw e
        val waitMs = computeBackoffMs(attempt = attempt, retryAfterSeconds = null, capMs = maxSleepCapMs)
        errorHelper.logDiagnosticWarning(
          tag = "Judge0Retry",
          message = "[$endpoint] GET ${e.javaClass.simpleName} on attempt $attempt/$maxAttempts; retrying in ${waitMs}ms.",
          apiKeyToRedact = config.apiKey
        )
        if (waitMs > 0L) delay(waitMs)
        continue
      }

      if (response.isSuccessful) {
        if (attempt > 1) {
          errorHelper.logDiagnosticInfo(
            tag = "Judge0Retry",
            message = "[$endpoint] Recovered cleanly on GET attempt $attempt/$maxAttempts.",
            apiKeyToRedact = config.apiKey
          )
        }
        errorHelper.clearLatestError()
        return response
      }

      if (response.code() !in RETRYABLE_HTTP_CODES) {
        return response
      }

      lastResponse = response
      if (attempt < maxAttempts) {
        val retryAfterSec = errorHelper.parseRetryAfterSeconds(
          response.headers()[Judge0AuthAndErrorInterceptor.HEADER_RETRY_AFTER]
        )
        val waitMs = computeBackoffMs(attempt = attempt, retryAfterSeconds = retryAfterSec, capMs = maxSleepCapMs)
        errorHelper.logDiagnosticWarning(
          tag = "Judge0Retry",
          message = "[$endpoint] Transient HTTP ${response.code()} on GET attempt $attempt/$maxAttempts; retrying in ${waitMs}ms.",
          apiKeyToRedact = config.apiKey
        )
        response.errorBody()?.close()
        if (waitMs > 0L) delay(waitMs)
      }
    }
    return lastResponse!!
  }

  private fun computeBackoffMs(attempt: Int, retryAfterSeconds: Long?, capMs: Long): Long {
    val exponential = if (retryBaseDelayMs <= 0L) {
      0L
    } else {
      val multiplier = 1L shl (attempt - 1).coerceIn(0, 4)
      minOf(retryBaseDelayMs * multiplier, MAX_BACKOFF_DELAY_MS)
    }
    val jitter = if (retryBaseDelayMs >= 100L) Random.nextLong(50L, 250L) else 0L
    val computed = if (retryAfterSeconds != null && maxRetryAfterWaitMs > 0L) {
      minOf(retryAfterSeconds * 1000L + 150L, maxRetryAfterWaitMs)
    } else {
      exponential + jitter
    }
    return minOf(computed, capMs).coerceAtLeast(0L)
  }

  companion object {
    const val STATUS_IN_QUEUE = 1
    const val STATUS_PROCESSING = 2
    const val STATUS_ACCEPTED = 3
    const val STATUS_WRONG_ANSWER = 4
    const val STATUS_TIME_LIMIT_EXCEEDED = 5
    const val STATUS_COMPILATION_ERROR = 6
    const val STATUS_INTERNAL_ERROR = 13

    private val RETRYABLE_HTTP_CODES = setOf(429, 502, 503, 504, 530)
    private val AUTH_OR_FORBIDDEN_HTTP_CODES = setOf(401, 403)
    private const val DEFAULT_MAX_SUBMIT_ATTEMPTS = 3
    private const val DEFAULT_MAX_GET_ATTEMPTS = 3
    private const val MAX_CONSECUTIVE_POLL_TRANSIENT_ERRORS = 3
    private const val DEFAULT_POLL_INTERVAL_MS = 900L
    private const val DEFAULT_MAX_POLL_ATTEMPTS = 45
    private const val DEFAULT_MAX_POLL_DURATION_MS = 45_000L
    private const val DEFAULT_RETRY_BASE_DELAY_MS = 1200L
    private const val MAX_BACKOFF_DELAY_MS = 6_000L
    private const val DEFAULT_MAX_RETRY_AFTER_WAIT_MS = 8_000L

    internal const val MAX_DISPLAY_STDOUT_CHARS = 24_000
    internal const val MAX_DISPLAY_STDOUT_LINES = 450
    internal const val MAX_DISPLAY_ERROR_CHARS = 12_000
    internal const val MAX_DISPLAY_ERROR_LINES = 200
    private const val MAX_ENCODED_STDOUT_CHARS = 12_000_000
    private const val MAX_ENCODED_ERROR_CHARS = 128_000

    private val sharedMoshi: Moshi by lazy {
      Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()
    }

    private val sharedBaseOkHttpClient: OkHttpClient by lazy {
      OkHttpClient.Builder()
        .connectionPool(ConnectionPool(5, 30, TimeUnit.SECONDS))
        .retryOnConnectionFailure(false)
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .build()
    }

    fun encodeBase64(text: String): String = text.encodeUtf8().base64()

    fun decodeBase64(base64: String?): String {
      if (base64.isNullOrBlank()) return ""
      val normalized = base64.replace("\n", "").replace("\r", "").trim()
      return normalized.decodeBase64()?.utf8() ?: base64
    }

    internal fun decodeBase64Safely(base64: String?, maxEncodedChars: Int = MAX_ENCODED_STDOUT_CHARS): String {
      if (base64.isNullOrBlank()) return ""
      val sliced = if (base64.length > maxEncodedChars) {
        val aligned = maxEncodedChars - (maxEncodedChars % 4)
        base64.substring(0, aligned.coerceAtLeast(0))
      } else {
        base64
      }
      return try {
        decodeBase64(sliced)
      } catch (_: OutOfMemoryError) {
        decodeBase64(sliced.take(65_536))
      }
    }

    internal fun capConsoleText(
      text: String,
      maxChars: Int = MAX_DISPLAY_STDOUT_CHARS,
      maxLines: Int = MAX_DISPLAY_STDOUT_LINES
    ): String {
      if (text.isEmpty()) return ""
      if (text.length <= maxChars) {
        var lineCount = 0
        var idx = -1
        while (true) {
          idx = text.indexOf('\n', idx + 1)
          if (idx < 0) break
          lineCount++
          if (lineCount >= maxLines) {
            return text.substring(0, idx) + "\n... (output truncated at $maxLines lines for UI responsiveness)"
          }
        }
        return text
      }
      val cutAt = minOf(text.length, maxChars)
      val newlineBoundary = text.lastIndexOf('\n', startIndex = cutAt - 1)
      val safeCut = if (newlineBoundary > maxChars / 2) newlineBoundary else cutAt
      return text.substring(0, safeCut) +
        "\n... (output truncated at $safeCut characters of ${text.length} for UI responsiveness)"
    }

    internal fun normalizeSourceWhitespace(raw: String): String {
      return raw
        .replace("\r\n", "\n")
        .replace('\r', '\n')
        .replace('\u00A0', ' ')
    }

    internal fun normalizeStdinForExecution(language: CompilerLanguage?, rawStdin: String): String {
      val normalized = normalizeSourceWhitespace(rawStdin)
      if (normalized.isEmpty()) return normalized
      return if (language == CompilerLanguage.BASH && !normalized.endsWith("\n")) {
        "$normalized\n"
      } else {
        normalized
      }
    }

    internal fun prepareSourceForExecution(language: CompilerLanguage?, rawCode: String): String {
      return when (language) {
        CompilerLanguage.JAVA -> prepareJavaSourceForJudge0(rawCode)
        CompilerLanguage.PYTHON, CompilerLanguage.R ->
          UniversalGraphRenderingEngine.prepareSourceForExecution(language, rawCode)
        else -> rawCode
      }
    }

    /**
     * Judge0 CE saves Java submissions as `Main.java` and executes `javac Main.java && java Main`.
     * When users write arbitrary Java code with custom class names (e.g., `public class HelloWorld`)
     * or a `package ...;` header, this normalizes the file so any valid Java entrypoint compiles
     * and runs cleanly while preserving all real syntax/compilation diagnostics.
     */
    internal fun prepareJavaSourceForJudge0(rawCode: String): String {
      val withoutPackage = rawCode.replace(
        Regex("(?m)^\\s*package\\s+[a-zA-Z_][a-zA-Z0-9_.]*\\s*;\\s*\\R?"),
        ""
      )
      val masked = maskCommentsAndStrings(withoutPackage)
      if (hasTopLevelClassNamed(masked, "Main")) {
        return withoutPackage
      }

      val topLevelEntryClass = findJavaEntryClassName(masked) ?: return withoutPackage

      val demotedPublic = withoutPackage.replace(
        Regex("(?m)^(\\s*)public\\s+((?:(?:abstract|final|sealed|non-sealed|static)\\s+)*(?:class|interface|enum|record)\\b)"),
        "$1$2"
      )
      return buildString(demotedPublic.length + 128) {
        append(demotedPublic.trimEnd())
        append("\n\npublic class Main {\n")
        append("    public static void main(String[] args) throws Exception {\n")
        append("        ").append(topLevelEntryClass).append(".main(args);\n")
        append("    }\n")
        append("}\n")
      }
    }

    private fun hasTopLevelClassNamed(maskedCode: String, targetName: String): Boolean {
      val classRegex = Regex("\\bclass\\s+([A-Za-z_][A-Za-z0-9_]*)\\b")
      var depth = 0
      var index = 0
      val length = maskedCode.length
      while (index < length) {
        val ch = maskedCode[index]
        if (depth == 0) {
          val match = classRegex.matchAt(maskedCode, index)
          if (match != null) {
            if (match.groupValues[1] == targetName) return true
            index = match.range.last + 1
            continue
          }
        }
        when (ch) {
          '{' -> depth++
          '}' -> if (depth > 0) depth--
        }
        index++
      }
      return false
    }

    private fun findJavaEntryClassName(maskedCode: String): String? {
      val mainMatch = Regex("\\bvoid\\s+main\\s*\\(").findAll(maskedCode)
        .firstOrNull { match ->
          val prefix = maskedCode.substring(maxOf(0, match.range.first - 64), match.range.first)
          Regex("\\bstatic\\b").containsMatchIn(prefix)
        } ?: return null
      val mainPos = mainMatch.range.first

      // Track brace depth across maskedCode and remember the active depth-0 class declaration
      // enclosing `mainPos`.
      val classRegex = Regex("\\bclass\\s+([A-Za-z_][A-Za-z0-9_]*)\\b")
      var depth = 0
      var activeTopLevelClass: String? = null
      var index = 0
      val length = maskedCode.length
      while (index < length && index <= mainPos) {
        val ch = maskedCode[index]
        if (depth == 0) {
          val match = classRegex.matchAt(maskedCode, index)
          if (match != null) {
            activeTopLevelClass = match.groupValues[1]
            index = match.range.last + 1
            continue
          }
        }
        when (ch) {
          '{' -> depth++
          '}' -> if (depth > 0) depth--
        }
        index++
      }
      return activeTopLevelClass
    }

    private fun maskCommentsAndStrings(code: String): String {
      val out = StringBuilder(code.length)
      var i = 0
      val n = code.length
      while (i < n) {
        val ch = code[i]
        when {
          ch == '/' && i + 1 < n && code[i + 1] == '/' -> {
            while (i < n && code[i] != '\n') {
              out.append(' ')
              i++
            }
          }
          ch == '/' && i + 1 < n && code[i + 1] == '*' -> {
            out.append("  ")
            i += 2
            while (i < n) {
              if (code[i] == '*' && i + 1 < n && code[i + 1] == '/') {
                out.append("  ")
                i += 2
                break
              }
              out.append(if (code[i] == '\n') '\n' else ' ')
              i++
            }
          }
          ch == '"' && i + 2 < n && code[i + 1] == '"' && code[i + 2] == '"' -> {
            out.append("   ")
            i += 3
            while (i < n) {
              if (code[i] == '"' && i + 2 < n && code[i + 1] == '"' && code[i + 2] == '"') {
                out.append("   ")
                i += 3
                break
              }
              out.append(if (code[i] == '\n') '\n' else ' ')
              i++
            }
          }
          ch == '"' || ch == '\'' -> {
            val quote = ch
            out.append(' ')
            i++
            while (i < n) {
              if (code[i] == '\\' && i + 1 < n) {
                out.append("  ")
                i += 2
                continue
              }
              val c = code[i]
              out.append(if (c == '\n') '\n' else ' ')
              i++
              if (c == quote) break
            }
          }
          else -> {
            out.append(ch)
            i++
          }
        }
      }
      return out.toString()
    }
  }
}

object Judge0CompilerService {
  val healthMonitor: CompilerHealthMonitor by lazy { CompilerHealthMonitor() }
  val backupRouter: BackupCompilerRouter by lazy { BackupCompilerRouter() }

  private val defaultClient by lazy {
    Judge0CompilerClient(
      backupExecutor = backupRouter,
      healthMonitor = healthMonitor
    )
  }

  val latestApiErrorFlow get() = Judge0ErrorHelper.Default.latestError
  val apiErrorEventsFlow get() = Judge0ErrorHelper.Default.errorEvents
  val apiErrorLogsFlow get() = Judge0ErrorHelper.Default.errorLogs
  val healthStateFlow get() = healthMonitor.healthState

  fun clearLatestApiError() = Judge0ErrorHelper.Default.clearLatestError()

  suspend fun checkServerHealth(forceRefresh: Boolean = false): CompilerHealthSnapshot =
    healthMonitor.checkHealth(backupExecutor = backupRouter, forceRefresh = forceRefresh)

  suspend fun fetchSupportedLanguages(forceRefresh: Boolean = false) =
    defaultClient.fetchSupportedLanguages(forceRefresh)

  suspend fun resolveLanguage(language: CompilerLanguage) =
    defaultClient.resolveLanguage(language)

  suspend fun executeProgram(
    language: CompilerLanguage,
    code: String,
    stdin: String = ""
  ): CodeExecutionResult = defaultClient.executeProgram(language = language, code = code, stdin = stdin)

  suspend fun executeProgramByLanguageId(
    languageIdKey: String?,
    code: String,
    stdin: String = ""
  ): CodeExecutionResult = defaultClient.executeProgramByLanguageId(
    languageIdKey = languageIdKey,
    code = code,
    stdin = stdin
  )

  suspend fun executeWithExplicitLanguageId(
    judge0LanguageId: Int,
    compilerVersionName: String,
    code: String,
    stdin: String = ""
  ): CodeExecutionResult = defaultClient.executeWithExplicitLanguageId(
    judge0LanguageId = judge0LanguageId,
    compilerVersionName = compilerVersionName,
    code = code,
    stdin = stdin
  )
}
