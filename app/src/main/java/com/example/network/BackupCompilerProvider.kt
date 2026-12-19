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
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import okio.ByteString.Companion.encodeUtf8
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST

interface BackupCompilerExecutor {
  suspend fun verifySupportedLanguages(forceRefresh: Boolean = false): Set<CompilerLanguage>
  suspend fun isBackupReachable(forceRefresh: Boolean = false): Boolean
  suspend fun executeBackup(
    language: CompilerLanguage,
    rawCode: String,
    stdin: String,
    primaryFailureReason: String
  ): CodeExecutionResult?
  fun buildMissingCredentialsNotice(): String?
}

data class BackupCompilerSecretsConfig(
  val codapiApiKey: String = "",
  val jdoodleClientId: String = "",
  val jdoodleClientSecret: String = ""
) {
  val allSecrets: List<String>
    get() = listOf(codapiApiKey, jdoodleClientId, jdoodleClientSecret).filter { it.isNotBlank() }

  val hasJdoodleCredentials: Boolean
    get() = jdoodleClientId.isNotBlank() && jdoodleClientSecret.isNotBlank()

  val hasPartialJdoodleCredentials: Boolean
    get() = jdoodleClientId.isNotBlank() xor jdoodleClientSecret.isNotBlank()

  companion object {
    fun fromEnvironment(): BackupCompilerSecretsConfig {
      val codapi = sanitizeSecret(System.getenv("CODAPI_API_KEY").orEmpty())
        .ifBlank { sanitizeSecret(BuildConfig.CODAPI_API_KEY) }
      val jdId = sanitizeSecret(System.getenv("JDOODLE_CLIENT_ID").orEmpty())
        .ifBlank { sanitizeSecret(BuildConfig.JDOODLE_CLIENT_ID) }
      val jdSecret = sanitizeSecret(System.getenv("JDOODLE_CLIENT_SECRET").orEmpty())
        .ifBlank { sanitizeSecret(BuildConfig.JDOODLE_CLIENT_SECRET) }
      return BackupCompilerSecretsConfig(
        codapiApiKey = codapi,
        jdoodleClientId = jdId,
        jdoodleClientSecret = jdSecret
      )
    }

    internal fun sanitizeSecret(raw: String): String {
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
  }
}

sealed class BackupAttemptOutcome {
  data class Executed(val result: CodeExecutionResult) : BackupAttemptOutcome()
  data class UnsupportedLanguage(val reason: String) : BackupAttemptOutcome()
  data class MissingCredentials(val message: String) : BackupAttemptOutcome()
  data class ServiceUnavailable(val reason: String, val isNetworkError: Boolean = false) : BackupAttemptOutcome()
}

interface BackupCompilerProvider {
  val providerId: String
  val providerDisplayName: String
  suspend fun verifySupportedLanguages(forceRefresh: Boolean = false): Set<CompilerLanguage>
  suspend fun supportsLanguage(language: CompilerLanguage): Boolean
  suspend fun execute(
    language: CompilerLanguage,
    rawCode: String,
    stdin: String
  ): BackupAttemptOutcome
}

// =========================================================================
// 1. WANDBOX BACKUP PROVIDER (Keyless + Dynamic Compiler Catalog)
// =========================================================================

@JsonClass(generateAdapter = true)
data class WandboxCompilerDto(
  val name: String,
  val language: String,
  val version: String = "",
  @param:Json(name = "display-name") val displayName: String = ""
)

@JsonClass(generateAdapter = true)
data class WandboxCompileRequest(
  val compiler: String,
  val code: String,
  val stdin: String = "",
  val options: String = ""
)

@JsonClass(generateAdapter = true)
data class WandboxCompileResponse(
  val status: String? = null,
  val signal: String? = null,
  @param:Json(name = "compiler_output") val compilerOutput: String? = null,
  @param:Json(name = "compiler_error") val compilerError: String? = null,
  @param:Json(name = "compiler_message") val compilerMessage: String? = null,
  @param:Json(name = "program_output") val programOutput: String? = null,
  @param:Json(name = "program_error") val programError: String? = null,
  @param:Json(name = "program_message") val programMessage: String? = null
)

interface WandboxApi {
  @GET("api/list.json")
  suspend fun getCompilers(): Response<List<WandboxCompilerDto>>

  @POST("api/compile.json")
  suspend fun compile(@Body request: WandboxCompileRequest): Response<WandboxCompileResponse>
}

class WandboxBackupProvider(
  baseUrl: String = WANDBOX_BASE_URL,
  customOkHttpClient: OkHttpClient? = null,
  private val logger: Judge0Logger = SafeAndroidJudge0Logger,
  private val retryBaseDelayMs: Long = 500L
) : BackupCompilerProvider {

  override val providerId: String = "wandbox"
  override val providerDisplayName: String = "Wandbox Backup"

  private val api: WandboxApi = Retrofit.Builder()
    .baseUrl(baseUrl)
    .client(customOkHttpClient ?: BackupHttpShared.okHttpClient)
    .addConverterFactory(MoshiConverterFactory.create(BackupHttpShared.moshi))
    .build()
    .create(WandboxApi::class.java)

  private val resolvedCompilers = ConcurrentHashMap<CompilerLanguage, WandboxCompilerDto>()

  @Volatile
  private var lastCatalogFetchMs: Long = 0L

  override suspend fun verifySupportedLanguages(forceRefresh: Boolean): Set<CompilerLanguage> =
    withContext(Dispatchers.IO) {
      val now = System.currentTimeMillis()
      if (!forceRefresh && resolvedCompilers.isNotEmpty() && (now - lastCatalogFetchMs) < CATALOG_CACHE_TTL_MS) {
        return@withContext resolvedCompilers.keys.toSet()
      }

      try {
        val resp = executeWithSafeRetry(
          allowRetryOnSocketTimeout = true,
          maxAttempts = 2,
          retryBaseDelayMs = retryBaseDelayMs
        ) { api.getCompilers() }

        if (!resp.isSuccessful) {
          logger.w(TAG, "Wandbox /api/list.json returned HTTP ${resp.code()}")
          return@withContext resolvedCompilers.keys.toSet()
        }

        val catalog = resp.body().orEmpty()
        val mapped = mapCatalogToLanguages(catalog)
        resolvedCompilers.clear()
        resolvedCompilers.putAll(mapped)
        lastCatalogFetchMs = System.currentTimeMillis()
        mapped.keys
      } catch (e: CancellationException) {
        throw e
      } catch (t: Throwable) {
        logger.w(TAG, "Failed to verify Wandbox compilers: ${t.javaClass.simpleName}: ${t.localizedMessage}")
        resolvedCompilers.keys.toSet()
      }
    }

  override suspend fun supportsLanguage(language: CompilerLanguage): Boolean {
    if (resolvedCompilers.containsKey(language)) return true
    val verified = verifySupportedLanguages(forceRefresh = resolvedCompilers.isEmpty())
    return language in verified
  }

  override suspend fun execute(
    language: CompilerLanguage,
    rawCode: String,
    stdin: String
  ): BackupAttemptOutcome = withContext(Dispatchers.IO) {
    if (!supportsLanguage(language)) {
      return@withContext BackupAttemptOutcome.UnsupportedLanguage(
        "${language.displayName} is not listed in Wandbox /api/list.json."
      )
    }
    val compiler = resolvedCompilers[language]
      ?: return@withContext BackupAttemptOutcome.UnsupportedLanguage(
        "${language.displayName} has no active compiler mapping on Wandbox."
      )

    val normalizedCode = Judge0CompilerClient.normalizeSourceWhitespace(rawCode)
    val normalizedStdin = Judge0CompilerClient.normalizeStdinForExecution(language, stdin)
    val preparedCode = prepareCodeForWandbox(language, normalizedCode)

    val response = try {
      executeWithSafeRetry(
        allowRetryOnSocketTimeout = false,
        maxAttempts = 2,
        retryBaseDelayMs = retryBaseDelayMs
      ) {
        api.compile(
          WandboxCompileRequest(
            compiler = compiler.name,
            code = preparedCode,
            stdin = normalizedStdin
          )
        )
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: SocketTimeoutException) {
      logger.w(TAG, "Wandbox compile timed out for ${language.displayName}")
      return@withContext BackupAttemptOutcome.ServiceUnavailable(
        reason = "Wandbox execution timed out.",
        isNetworkError = true
      )
    } catch (e: IOException) {
      logger.w(TAG, "Wandbox network failure: ${e.javaClass.simpleName}")
      return@withContext BackupAttemptOutcome.ServiceUnavailable(
        reason = "Unable to reach Wandbox (${e.javaClass.simpleName}).",
        isNetworkError = true
      )
    } catch (t: Throwable) {
      return@withContext BackupAttemptOutcome.ServiceUnavailable(
        reason = "Wandbox request error: ${t.localizedMessage ?: t.javaClass.simpleName}"
      )
    }

    if (!response.isSuccessful) {
      val code = response.code()
      response.errorBody()?.close()
      logger.w(TAG, "Wandbox /api/compile.json returned HTTP $code")
      return@withContext BackupAttemptOutcome.ServiceUnavailable(
        reason = "Wandbox server returned HTTP $code."
      )
    }

    val body = response.body()
      ?: return@withContext BackupAttemptOutcome.ServiceUnavailable("Wandbox returned an empty JSON body.")

    BackupAttemptOutcome.Executed(
      mapWandboxResponse(
        language = language,
        compiler = compiler,
        rawCode = normalizedCode,
        body = body
      )
    )
  }

  private fun prepareCodeForWandbox(language: CompilerLanguage, normalizedCode: String): String {
    val prepared = Judge0CompilerClient.prepareSourceForExecution(language, normalizedCode)
    return if (language == CompilerLanguage.JAVA) {
      // Wandbox compiles Java inside `prog.java`, so any top-level `public class Main`
      // must be package-private `class Main` to avoid filename mismatch compiler errors.
      prepared.replace(
        Regex("(?m)^(\\s*)public\\s+((?:(?:abstract|final|sealed|non-sealed|static)\\s+)*class\\s+Main\\b)"),
        "$1$2"
      )
    } else {
      prepared
    }
  }

  private fun mapWandboxResponse(
    language: CompilerLanguage,
    compiler: WandboxCompilerDto,
    rawCode: String,
    body: WandboxCompileResponse
  ): CodeExecutionResult {
    val versionLabel = "${compiler.displayName.ifBlank { language.displayName }} (${compiler.version.ifBlank { compiler.name }}) • Wandbox"
    val rawStdout = body.programOutput.orEmpty()
    val rawProgErr = body.programError.orEmpty()
    val rawCompErr = body.compilerError.orEmpty()
    val rawCompMsg = body.compilerMessage.orEmpty()
    val statusStr = body.status?.trim().orEmpty()
    val signalStr = body.signal?.trim().orEmpty()
    val isZeroExit = statusStr == "0" || (statusStr.isEmpty() && signalStr.isEmpty() && rawCompErr.isBlank() && rawProgErr.isBlank())

    if (isZeroExit) {
      val extracted = UniversalGraphRenderingEngine.extractVisualOutput(language, rawStdout)
      val plotErr = extracted.plotErrorMessage.trim()
      val hasFatalPlotError = extracted.plots.isEmpty() && plotErr.isNotBlank()
      val combinedErr = listOf(rawProgErr.trim(), plotErr).filter { it.isNotBlank() }.joinToString("\n")
      return CodeExecutionResult(
        success = !hasFatalPlotError,
        language = language,
        compilerVersion = versionLabel,
        statusId = if (hasFatalPlotError) 11 else Judge0CompilerClient.STATUS_ACCEPTED,
        statusDescription = if (hasFatalPlotError) "Graph Render Error" else "Accepted (Backup)",
        exitStatus = if (hasFatalPlotError) "plot_error" else "0",
        output = Judge0CompilerClient.capConsoleText(extracted.cleanStdout),
        compilerError = "",
        runtimeError = Judge0CompilerClient.capConsoleText(
          combinedErr,
          Judge0CompilerClient.MAX_DISPLAY_ERROR_CHARS,
          Judge0CompilerClient.MAX_DISPLAY_ERROR_LINES
        ),
        generatedPlots = extracted.plots,
        plotlyCharts = extracted.plotlyCharts,
        dataTables = extracted.dataTables,
        executedProvider = providerDisplayName,
        usedBackupProvider = true,
        friendlyErrorHeadline = if (hasFatalPlotError) Judge0ErrorHelper.FRIENDLY_RUNTIME_ERROR else ""
      )
    }

    val compErrText = listOf(rawCompErr, rawCompMsg).firstOrNull { it.isNotBlank() }?.trim().orEmpty()
    val hasRuntimePhase = rawProgErr.isNotBlank() || body.programMessage?.isNotBlank() == true || signalStr.isNotBlank()
    val cleanStdout = UniversalGraphRenderingEngine.extractVisualOutput(language, rawStdout).cleanStdout

    if (compErrText.isNotBlank() && !hasRuntimePhase) {
      return CodeExecutionResult(
        success = false,
        language = language,
        compilerVersion = versionLabel,
        statusId = Judge0CompilerClient.STATUS_COMPILATION_ERROR,
        statusDescription = "Compilation Error",
        exitStatus = statusStr.ifBlank { "compile_error" },
        output = Judge0CompilerClient.capConsoleText(cleanStdout),
        compilerError = Judge0CompilerClient.capConsoleText(
          compErrText,
          Judge0CompilerClient.MAX_DISPLAY_ERROR_CHARS,
          Judge0CompilerClient.MAX_DISPLAY_ERROR_LINES
        ),
        runtimeError = "",
        executedProvider = providerDisplayName,
        usedBackupProvider = true,
        friendlyErrorHeadline = Judge0ErrorHelper.FRIENDLY_COMPILATION_ERROR
      )
    }

    val rawRuntime = buildString {
      if (rawProgErr.isNotBlank()) append(rawProgErr.trim())
      if (!body.programMessage.isNullOrBlank() && !rawProgErr.contains(body.programMessage.trim())) {
        if (isNotEmpty()) append("\n")
        append(body.programMessage.trim())
      }
      if (signalStr.isNotBlank()) {
        if (isNotEmpty()) append("\n")
        append("Terminated by signal: $signalStr")
      }
      if (isEmpty() && compErrText.isNotBlank()) append(compErrText)
      if (isEmpty()) append("Process exited with non-zero status ${statusStr.ifBlank { "1" }}.")
    }

    val formattedRuntime = UniversalGraphRenderingEngine.formatGraphOrRuntimeError(
      language = language,
      rawError = rawRuntime,
      sourceCode = rawCode,
      statusDescription = "Runtime Error"
    )

    return CodeExecutionResult(
      success = false,
      language = language,
      compilerVersion = versionLabel,
      statusId = 11,
      statusDescription = "Runtime Error",
      exitStatus = statusStr.ifBlank { "1" },
      output = Judge0CompilerClient.capConsoleText(cleanStdout),
      compilerError = "",
      runtimeError = Judge0CompilerClient.capConsoleText(
        formattedRuntime,
        Judge0CompilerClient.MAX_DISPLAY_ERROR_CHARS,
        Judge0CompilerClient.MAX_DISPLAY_ERROR_LINES
      ),
      executedProvider = providerDisplayName,
      usedBackupProvider = true,
      friendlyErrorHeadline = Judge0ErrorHelper.FRIENDLY_RUNTIME_ERROR
    )
  }

  internal fun mapCatalogToLanguages(catalog: List<WandboxCompilerDto>): Map<CompilerLanguage, WandboxCompilerDto> {
    val result = mutableMapOf<CompilerLanguage, WandboxCompilerDto>()
    for (lang in CompilerLanguage.entries) {
      val match = when (lang) {
        CompilerLanguage.C -> catalog.filter {
          it.language.equals("C", ignoreCase = true)
        }.sortedWith(
          compareByDescending<WandboxCompilerDto> { it.name.startsWith("gcc-", ignoreCase = true) }
            .thenByDescending { !it.name.contains("head", ignoreCase = true) }
            .thenByDescending { versionScore(it.version + " " + it.name) }
        ).firstOrNull()

        CompilerLanguage.CPP -> catalog.filter {
          it.language.equals("C++", ignoreCase = true)
        }.sortedWith(
          compareByDescending<WandboxCompilerDto> { it.name.startsWith("gcc-", ignoreCase = true) }
            .thenByDescending { !it.name.contains("head", ignoreCase = true) }
            .thenByDescending { versionScore(it.version + " " + it.name) }
        ).firstOrNull()

        CompilerLanguage.JAVA -> catalog.filter {
          it.language.equals("Java", ignoreCase = true)
        }.sortedByDescending { versionScore(it.version + " " + it.name) }.firstOrNull()

        CompilerLanguage.PYTHON -> catalog.filter {
          it.language.equals("Python", ignoreCase = true) &&
            (it.name.startsWith("cpython-3", ignoreCase = true) || it.version.startsWith("3"))
        }.sortedWith(
          compareByDescending<WandboxCompilerDto> { it.name.startsWith("cpython-3", ignoreCase = true) }
            .thenByDescending { !it.name.contains("head", ignoreCase = true) }
            .thenByDescending { versionScore(it.version + " " + it.name) }
        ).firstOrNull() ?: catalog.firstOrNull { it.language.equals("Python", ignoreCase = true) }

        CompilerLanguage.KOTLIN -> catalog.firstOrNull {
          it.language.equals("Kotlin", ignoreCase = true) || it.name.startsWith("kotlin", ignoreCase = true)
        }

        CompilerLanguage.JAVASCRIPT -> catalog.filter {
          it.language.equals("JavaScript", ignoreCase = true) || it.name.startsWith("nodejs", ignoreCase = true)
        }.sortedWith(
          compareByDescending<WandboxCompilerDto> { it.name.startsWith("nodejs", ignoreCase = true) }
            .thenByDescending { !it.name.contains("head", ignoreCase = true) }
            .thenByDescending { versionScore(it.version + " " + it.name) }
        ).firstOrNull()

        CompilerLanguage.CSHARP -> catalog.filter {
          it.language.equals("C#", ignoreCase = true) ||
            it.name.startsWith("mono", ignoreCase = true) ||
            it.name.startsWith("dotnet", ignoreCase = true)
        }.sortedWith(
          compareByDescending<WandboxCompilerDto> { it.name.startsWith("dotnet", ignoreCase = true) }
            .thenByDescending { !it.name.contains("head", ignoreCase = true) }
            .thenByDescending { versionScore(it.version + " " + it.name) }
        ).firstOrNull()

        CompilerLanguage.GO -> catalog.filter {
          it.language.equals("Go", ignoreCase = true)
        }.sortedWith(
          compareByDescending<WandboxCompilerDto> { !it.name.contains("head", ignoreCase = true) }
            .thenByDescending { versionScore(it.version + " " + it.name) }
        ).firstOrNull()

        CompilerLanguage.RUBY -> catalog.filter {
          it.language.equals("Ruby", ignoreCase = true)
        }.sortedWith(
          compareByDescending<WandboxCompilerDto> { !it.name.contains("head", ignoreCase = true) }
            .thenByDescending { versionScore(it.version + " " + it.name) }
        ).firstOrNull()

        CompilerLanguage.PHP -> catalog.filter {
          it.language.equals("PHP", ignoreCase = true)
        }.sortedWith(
          compareByDescending<WandboxCompilerDto> { !it.name.contains("head", ignoreCase = true) }
            .thenByDescending { versionScore(it.version + " " + it.name) }
        ).firstOrNull()

        CompilerLanguage.R -> catalog.filter {
          it.language.equals("R", ignoreCase = true)
        }.sortedWith(
          compareByDescending<WandboxCompilerDto> { !it.name.contains("head", ignoreCase = true) }
            .thenByDescending { versionScore(it.version + " " + it.name) }
        ).firstOrNull()

        CompilerLanguage.BASH -> catalog.filter {
          it.language.contains("Bash", ignoreCase = true) || it.name.equals("bash", ignoreCase = true)
        }.firstOrNull()
      }
      if (match != null) result[lang] = match
    }
    return result
  }

  private fun versionScore(raw: String): Long {
    val nums = Regex("\\d+").findAll(raw).mapNotNull { it.value.toLongOrNull() }.take(3).toList()
    return nums.getOrElse(0) { 0L } * 1_000_000L +
      nums.getOrElse(1) { 0L } * 1_000L +
      nums.getOrElse(2) { 0L }
  }

  companion object {
    private const val TAG = "WandboxBackup"
    const val WANDBOX_BASE_URL = "https://wandbox.org/"
    private const val CATALOG_CACHE_TTL_MS = 10 * 60_000L
  }
}

// =========================================================================
// 2. CODAPI BACKUP PROVIDER (Keyless Public Tier + Optional CODAPI_API_KEY)
// =========================================================================

@JsonClass(generateAdapter = true)
data class CodapiExecRequest(
  val sandbox: String,
  val command: String = "run",
  val files: Map<String, String>
)

@JsonClass(generateAdapter = true)
data class CodapiExecResponse(
  val id: String? = null,
  val ok: Boolean = false,
  val duration: Long? = null,
  val stdout: String? = null,
  val stderr: String? = null
)

interface CodapiApi {
  @POST("v1/exec")
  suspend fun exec(
    @Header("Authorization") authorization: String? = null,
    @Body request: CodapiExecRequest
  ): Response<CodapiExecResponse>
}

class CodapiBackupProvider(
  baseUrl: String = CODAPI_BASE_URL,
  private val secretsProvider: () -> BackupCompilerSecretsConfig = { BackupCompilerSecretsConfig.fromEnvironment() },
  customOkHttpClient: OkHttpClient? = null,
  private val logger: Judge0Logger = SafeAndroidJudge0Logger,
  private val retryBaseDelayMs: Long = 500L
) : BackupCompilerProvider {

  override val providerId: String = "codapi"
  override val providerDisplayName: String = "Codapi Backup"

  private val api: CodapiApi = Retrofit.Builder()
    .baseUrl(baseUrl)
    .client(customOkHttpClient ?: BackupHttpShared.okHttpClient)
    .addConverterFactory(MoshiConverterFactory.create(BackupHttpShared.moshi))
    .build()
    .create(CodapiApi::class.java)

  private val unsupportedSandboxes = ConcurrentHashMap.newKeySet<String>()

  override suspend fun verifySupportedLanguages(forceRefresh: Boolean): Set<CompilerLanguage> {
    if (forceRefresh) unsupportedSandboxes.clear()
    return sandboxMap.filterValues { it !in unsupportedSandboxes }.keys
  }

  override suspend fun supportsLanguage(language: CompilerLanguage): Boolean {
    val sandbox = sandboxMap[language] ?: return false
    return sandbox !in unsupportedSandboxes
  }

  override suspend fun execute(
    language: CompilerLanguage,
    rawCode: String,
    stdin: String
  ): BackupAttemptOutcome = withContext(Dispatchers.IO) {
    val sandbox = sandboxMap[language]
      ?: return@withContext BackupAttemptOutcome.UnsupportedLanguage("${language.displayName} is not mapped for Codapi.")
    if (sandbox in unsupportedSandboxes) {
      return@withContext BackupAttemptOutcome.UnsupportedLanguage("Codapi sandbox '$sandbox' is unavailable.")
    }

    val normalizedCode = Judge0CompilerClient.normalizeSourceWhitespace(rawCode)
    val normalizedStdin = Judge0CompilerClient.normalizeStdinForExecution(language, stdin)
    val basePreparedCode = Judge0CompilerClient.prepareSourceForExecution(language, normalizedCode)
    val preparedCode = if (language == CompilerLanguage.PYTHON && normalizedStdin.isNotEmpty()) {
      injectPythonStdin(basePreparedCode, normalizedStdin)
    } else {
      basePreparedCode
    }
    val secrets = secretsProvider()
    val authHeader = secrets.codapiApiKey.takeIf { it.isNotBlank() }?.let { "Bearer $it" }

    val fileKey = when (language) {
      CompilerLanguage.JAVA -> "Main.java"
      CompilerLanguage.KOTLIN -> "Main.kt"
      else -> ""
    }

    val response = try {
      executeWithSafeRetry(
        allowRetryOnSocketTimeout = false,
        maxAttempts = 2,
        retryBaseDelayMs = retryBaseDelayMs
      ) {
        api.exec(
          authorization = authHeader,
          request = CodapiExecRequest(
            sandbox = sandbox,
            command = "run",
            files = mapOf(fileKey to preparedCode)
          )
        )
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: SocketTimeoutException) {
      return@withContext BackupAttemptOutcome.ServiceUnavailable("Codapi request timed out.", isNetworkError = true)
    } catch (e: IOException) {
      return@withContext BackupAttemptOutcome.ServiceUnavailable(
        "Unable to reach Codapi (${e.javaClass.simpleName}).",
        isNetworkError = true
      )
    } catch (t: Throwable) {
      return@withContext BackupAttemptOutcome.ServiceUnavailable(
        "Codapi request error: ${t.localizedMessage ?: t.javaClass.simpleName}"
      )
    }

    if (!response.isSuccessful) {
      val code = response.code()
      val errText = runCatching { response.errorBody()?.string() }.getOrNull().orEmpty()
      if (code == 400 || code == 404) {
        if (errText.contains("unknown sandbox", ignoreCase = true) || code == 404) {
          unsupportedSandboxes.add(sandbox)
          return@withContext BackupAttemptOutcome.UnsupportedLanguage(
            "Codapi sandbox '$sandbox' is not enabled on server."
          )
        }
      }
      logger.w(TAG, "Codapi HTTP $code for sandbox=$sandbox")
      return@withContext BackupAttemptOutcome.ServiceUnavailable("Codapi server returned HTTP $code.")
    }

    val body = response.body()
      ?: return@withContext BackupAttemptOutcome.ServiceUnavailable("Codapi returned an empty body.")

    val rawStdout = body.stdout.orEmpty()
    val rawStderr = body.stderr.orEmpty()
    val durationStr = body.duration?.let { ms -> String.format("%.3f", ms / 1000.0) }
    val versionLabel = "${language.displayName} (Codapi $sandbox) • Codapi"

    if (body.ok) {
      val extracted = UniversalGraphRenderingEngine.extractVisualOutput(language, rawStdout)
      val plotErr = extracted.plotErrorMessage.trim()
      val hasFatalPlotError = extracted.plots.isEmpty() && plotErr.isNotBlank()
      val combinedErr = listOf(rawStderr.trim(), plotErr).filter { it.isNotBlank() }.joinToString("\n")
      return@withContext BackupAttemptOutcome.Executed(
        CodeExecutionResult(
          success = !hasFatalPlotError,
          language = language,
          compilerVersion = versionLabel,
          statusId = if (hasFatalPlotError) 11 else Judge0CompilerClient.STATUS_ACCEPTED,
          statusDescription = if (hasFatalPlotError) "Graph Render Error" else "Accepted (Backup)",
          exitStatus = if (hasFatalPlotError) "plot_error" else "0",
          output = Judge0CompilerClient.capConsoleText(extracted.cleanStdout),
          runtimeError = Judge0CompilerClient.capConsoleText(
            combinedErr,
            Judge0CompilerClient.MAX_DISPLAY_ERROR_CHARS,
            Judge0CompilerClient.MAX_DISPLAY_ERROR_LINES
          ),
          executionTimeSeconds = durationStr,
          submissionToken = body.id,
          generatedPlots = extracted.plots,
          plotlyCharts = extracted.plotlyCharts,
          dataTables = extracted.dataTables,
          executedProvider = providerDisplayName,
          usedBackupProvider = true,
          friendlyErrorHeadline = if (hasFatalPlotError) Judge0ErrorHelper.FRIENDLY_RUNTIME_ERROR else ""
        )
      )
    }

    val cleanErrStdout = UniversalGraphRenderingEngine.extractVisualOutput(language, rawStdout).cleanStdout
    val isCompileError = looksLikeCompileError(language, rawStderr)
    val errDetail = when {
      isCompileError -> rawStderr
      else -> UniversalGraphRenderingEngine.formatGraphOrRuntimeError(
        language = language,
        rawError = rawStderr,
        sourceCode = normalizedCode,
        statusDescription = "Runtime Error"
      )
    }.ifBlank { "Execution ended with non-zero status on Codapi." }

    BackupAttemptOutcome.Executed(
      CodeExecutionResult(
        success = false,
        language = language,
        compilerVersion = versionLabel,
        statusId = if (isCompileError) Judge0CompilerClient.STATUS_COMPILATION_ERROR else 11,
        statusDescription = if (isCompileError) "Compilation Error" else "Runtime Error",
        exitStatus = if (isCompileError) "compile_error" else "1",
        output = Judge0CompilerClient.capConsoleText(cleanErrStdout),
        compilerError = if (isCompileError) Judge0CompilerClient.capConsoleText(errDetail) else "",
        runtimeError = if (!isCompileError) Judge0CompilerClient.capConsoleText(errDetail) else "",
        executionTimeSeconds = durationStr,
        submissionToken = body.id,
        executedProvider = providerDisplayName,
        usedBackupProvider = true,
        friendlyErrorHeadline = if (isCompileError) {
          Judge0ErrorHelper.FRIENDLY_COMPILATION_ERROR
        } else {
          Judge0ErrorHelper.FRIENDLY_RUNTIME_ERROR
        }
      )
    )
  }

  internal fun injectPythonStdin(preparedCode: String, normalizedStdin: String): String {
    val stdinB64 = Judge0CompilerClient.encodeBase64(normalizedStdin)
    return buildString(preparedCode.length + stdinB64.length + 180) {
      appendLine("import sys as _pb_codapi_sys, io as _pb_codapi_io, base64 as _pb_codapi_b64")
      appendLine("""_pb_codapi_sys.stdin = _pb_codapi_io.StringIO(_pb_codapi_b64.b64decode("$stdinB64").decode("utf-8"))""")
      append(preparedCode)
    }
  }

  private fun looksLikeCompileError(language: CompilerLanguage, stderr: String): Boolean {
    if (stderr.isBlank()) return false
    return when (language) {
      CompilerLanguage.C, CompilerLanguage.CPP, CompilerLanguage.JAVA, CompilerLanguage.KOTLIN, CompilerLanguage.CSHARP, CompilerLanguage.GO ->
        stderr.contains(": error:", ignoreCase = true) ||
          stderr.contains("error:", ignoreCase = true) ||
          stderr.contains("Syntax error", ignoreCase = true) ||
          stderr.contains("cannot find symbol", ignoreCase = true)
      else -> false
    }
  }

  companion object {
    private const val TAG = "CodapiBackup"
    const val CODAPI_BASE_URL = "https://api.codapi.org/"

    val sandboxMap: Map<CompilerLanguage, String> = mapOf(
      CompilerLanguage.C to "c",
      CompilerLanguage.CPP to "cpp",
      CompilerLanguage.JAVA to "java",
      CompilerLanguage.PYTHON to "python",
      CompilerLanguage.KOTLIN to "kotlin",
      CompilerLanguage.JAVASCRIPT to "javascript",
      CompilerLanguage.CSHARP to "dotnet",
      CompilerLanguage.GO to "go",
      CompilerLanguage.RUBY to "ruby",
      CompilerLanguage.PHP to "php",
      CompilerLanguage.R to "r",
      CompilerLanguage.BASH to "sh"
    )
  }
}

// =========================================================================
// 3. OPTIONAL JDOODLE BACKUP PROVIDER (AI Studio Secrets Configured)
// =========================================================================

@JsonClass(generateAdapter = true)
data class JDoodleExecuteRequest(
  val clientId: String,
  val clientSecret: String,
  val script: String,
  val stdin: String = "",
  val language: String,
  val versionIndex: String = "0"
)

@JsonClass(generateAdapter = true)
data class JDoodleExecuteResponse(
  val output: String? = null,
  val error: String? = null,
  val statusCode: Int? = null,
  val memory: String? = null,
  val cpuTime: String? = null,
  val isExecutionSuccess: Boolean? = null,
  val isCompiled: Boolean? = null
)

interface JDoodleApi {
  @POST("v1/execute")
  suspend fun execute(@Body request: JDoodleExecuteRequest): Response<JDoodleExecuteResponse>
}

class JDoodleBackupProvider(
  baseUrl: String = JDOODLE_BASE_URL,
  private val secretsProvider: () -> BackupCompilerSecretsConfig = { BackupCompilerSecretsConfig.fromEnvironment() },
  customOkHttpClient: OkHttpClient? = null,
  private val logger: Judge0Logger = SafeAndroidJudge0Logger,
  private val retryBaseDelayMs: Long = 500L
) : BackupCompilerProvider {

  override val providerId: String = "jdoodle"
  override val providerDisplayName: String = "JDoodle Backup"

  private val api: JDoodleApi = Retrofit.Builder()
    .baseUrl(baseUrl)
    .client(customOkHttpClient ?: BackupHttpShared.okHttpClient)
    .addConverterFactory(MoshiConverterFactory.create(BackupHttpShared.moshi))
    .build()
    .create(JDoodleApi::class.java)

  fun hasCredentials(): Boolean = secretsProvider().hasJdoodleCredentials

  override suspend fun verifySupportedLanguages(forceRefresh: Boolean): Set<CompilerLanguage> {
    return if (hasCredentials()) languageMap.keys else emptySet()
  }

  override suspend fun supportsLanguage(language: CompilerLanguage): Boolean {
    return hasCredentials() && language in languageMap
  }

  override suspend fun execute(
    language: CompilerLanguage,
    rawCode: String,
    stdin: String
  ): BackupAttemptOutcome = withContext(Dispatchers.IO) {
    val secrets = secretsProvider()
    if (!secrets.hasJdoodleCredentials) {
      return@withContext BackupAttemptOutcome.MissingCredentials(
        "JDoodle backup requires JDOODLE_CLIENT_ID and JDOODLE_CLIENT_SECRET in AI Studio Secrets."
      )
    }
    val langSpec = languageMap[language]
      ?: return@withContext BackupAttemptOutcome.UnsupportedLanguage("${language.displayName} is not mapped for JDoodle.")

    val normalizedCode = Judge0CompilerClient.normalizeSourceWhitespace(rawCode)
    val preparedCode = Judge0CompilerClient.prepareSourceForExecution(language, normalizedCode)

    val response = try {
      executeWithSafeRetry(
        allowRetryOnSocketTimeout = false,
        maxAttempts = 2,
        retryBaseDelayMs = retryBaseDelayMs
      ) {
        api.execute(
          JDoodleExecuteRequest(
            clientId = secrets.jdoodleClientId,
            clientSecret = secrets.jdoodleClientSecret,
            script = preparedCode,
            stdin = Judge0CompilerClient.normalizeStdinForExecution(language, stdin),
            language = langSpec.first,
            versionIndex = langSpec.second
          )
        )
      }
    } catch (e: CancellationException) {
      throw e
    } catch (e: SocketTimeoutException) {
      return@withContext BackupAttemptOutcome.ServiceUnavailable("JDoodle timed out.", isNetworkError = true)
    } catch (e: IOException) {
      return@withContext BackupAttemptOutcome.ServiceUnavailable(
        "Unable to reach JDoodle (${e.javaClass.simpleName}).",
        isNetworkError = true
      )
    } catch (t: Throwable) {
      return@withContext BackupAttemptOutcome.ServiceUnavailable(
        Judge0ErrorHelper.redactAllSecrets(
          t.localizedMessage ?: t.javaClass.simpleName,
          secrets.allSecrets
        )
      )
    }

    if (!response.isSuccessful) {
      val code = response.code()
      response.errorBody()?.close()
      logger.w(TAG, "JDoodle HTTP $code")
      return@withContext if (code == 401 || code == 403) {
        BackupAttemptOutcome.MissingCredentials(
          "JDoodle rejected credentials (HTTP $code). Verify JDOODLE_CLIENT_ID and JDOODLE_CLIENT_SECRET in AI Studio Secrets."
        )
      } else {
        BackupAttemptOutcome.ServiceUnavailable("JDoodle returned HTTP $code.")
      }
    }

    val body = response.body()
      ?: return@withContext BackupAttemptOutcome.ServiceUnavailable("JDoodle returned empty body.")

    val rawOut = body.output.orEmpty()
    val compiledOk = body.isCompiled != false
    val execOk = body.isExecutionSuccess ?: (body.error.isNullOrBlank() && compiledOk)
    val versionLabel = "${language.displayName} • JDoodle"

    if (execOk && compiledOk) {
      val extracted = UniversalGraphRenderingEngine.extractVisualOutput(language, rawOut)
      val plotErr = extracted.plotErrorMessage.trim()
      val hasFatalPlotError = extracted.plots.isEmpty() && plotErr.isNotBlank()
      return@withContext BackupAttemptOutcome.Executed(
        CodeExecutionResult(
          success = !hasFatalPlotError,
          language = language,
          compilerVersion = versionLabel,
          statusId = if (hasFatalPlotError) 11 else Judge0CompilerClient.STATUS_ACCEPTED,
          statusDescription = if (hasFatalPlotError) "Graph Render Error" else "Accepted (Backup)",
          exitStatus = if (hasFatalPlotError) "plot_error" else "0",
          output = Judge0CompilerClient.capConsoleText(extracted.cleanStdout),
          runtimeError = plotErr,
          executionTimeSeconds = body.cpuTime,
          memoryKb = body.memory?.toIntOrNull(),
          generatedPlots = extracted.plots,
          plotlyCharts = extracted.plotlyCharts,
          dataTables = extracted.dataTables,
          executedProvider = providerDisplayName,
          usedBackupProvider = true,
          friendlyErrorHeadline = if (hasFatalPlotError) Judge0ErrorHelper.FRIENDLY_RUNTIME_ERROR else ""
        )
      )
    }

    val cleanErrOut = UniversalGraphRenderingEngine.extractVisualOutput(language, rawOut).cleanStdout
    val safeErr = Judge0ErrorHelper.redactAllSecrets(
      UniversalGraphRenderingEngine.formatGraphOrRuntimeError(
        language = language,
        rawError = body.error?.ifBlank { cleanErrOut } ?: cleanErrOut,
        sourceCode = normalizedCode,
        statusDescription = if (!compiledOk) "Compilation Error" else "Runtime Error"
      ),
      secrets.allSecrets
    )
    BackupAttemptOutcome.Executed(
      CodeExecutionResult(
        success = false,
        language = language,
        compilerVersion = versionLabel,
        statusId = if (!compiledOk) Judge0CompilerClient.STATUS_COMPILATION_ERROR else 11,
        statusDescription = if (!compiledOk) "Compilation Error" else "Runtime Error",
        exitStatus = if (!compiledOk) "compile_error" else "1",
        output = Judge0CompilerClient.capConsoleText(cleanErrOut),
        compilerError = if (!compiledOk) safeErr else "",
        runtimeError = if (compiledOk) safeErr else "",
        executionTimeSeconds = body.cpuTime,
        memoryKb = body.memory?.toIntOrNull(),
        executedProvider = providerDisplayName,
        usedBackupProvider = true,
        friendlyErrorHeadline = if (!compiledOk) {
          Judge0ErrorHelper.FRIENDLY_COMPILATION_ERROR
        } else {
          Judge0ErrorHelper.FRIENDLY_RUNTIME_ERROR
        }
      )
    )
  }

  companion object {
    private const val TAG = "JDoodleBackup"
    const val JDOODLE_BASE_URL = "https://api.jdoodle.com/"

    val languageMap: Map<CompilerLanguage, Pair<String, String>> = mapOf(
      CompilerLanguage.C to ("c" to "5"),
      CompilerLanguage.CPP to ("cpp17" to "1"),
      CompilerLanguage.JAVA to ("java" to "4"),
      CompilerLanguage.PYTHON to ("python3" to "4"),
      CompilerLanguage.KOTLIN to ("kotlin" to "3"),
      CompilerLanguage.JAVASCRIPT to ("nodejs" to "4"),
      CompilerLanguage.CSHARP to ("csharp" to "4"),
      CompilerLanguage.GO to ("go" to "4"),
      CompilerLanguage.RUBY to ("ruby" to "4"),
      CompilerLanguage.PHP to ("php" to "4"),
      CompilerLanguage.R to ("r" to "4"),
      CompilerLanguage.BASH to ("bash" to "4")
    )
  }
}

// =========================================================================
// 4. BACKUP COMPILER ROUTER & SAFE TRANSIENT RETRY
// =========================================================================

class BackupCompilerRouter(
  private val providers: List<BackupCompilerProvider> = listOf(
    JDoodleBackupProvider(),
    WandboxBackupProvider(),
    CodapiBackupProvider()
  ),
  private val secretsProvider: () -> BackupCompilerSecretsConfig = { BackupCompilerSecretsConfig.fromEnvironment() },
  private val logger: Judge0Logger = SafeAndroidJudge0Logger
) : BackupCompilerExecutor {

  override suspend fun verifySupportedLanguages(forceRefresh: Boolean): Set<CompilerLanguage> {
    val combined = mutableSetOf<CompilerLanguage>()
    for (provider in providers) {
      combined += provider.verifySupportedLanguages(forceRefresh = forceRefresh)
    }
    return combined
  }

  override suspend fun isBackupReachable(forceRefresh: Boolean): Boolean {
    return verifySupportedLanguages(forceRefresh = forceRefresh).isNotEmpty()
  }

  override fun buildMissingCredentialsNotice(): String? {
    val secrets = secretsProvider()
    return when {
      secrets.hasPartialJdoodleCredentials ->
        "JDoodle backup credentials incomplete: set both JDOODLE_CLIENT_ID and JDOODLE_CLIENT_SECRET in AI Studio Secrets."
      !secrets.hasJdoodleCredentials ->
        "Keyless backups active (Wandbox + Codapi). Optional higher-quota JDoodle backup requires JDOODLE_CLIENT_ID & JDOODLE_CLIENT_SECRET in AI Studio Secrets."
      else -> null
    }
  }

  internal fun orderProvidersForRequest(
    language: CompilerLanguage,
    rawCode: String
  ): List<BackupCompilerProvider> {
    val pythonNeedsMlOrPlot = language == CompilerLanguage.PYTHON && (
      PythonMlExecutionSupport.requiresMlRuntime(rawCode) ||
        PythonMlExecutionSupport.usesMatplotlibPlotting(rawCode) ||
        PythonMlExecutionSupport.usesPandasDataFrames(rawCode) ||
        PythonMlExecutionSupport.usesPlotlyPlotting(rawCode)
      )
    if (!pythonNeedsMlOrPlot) return providers
    return providers.sortedBy {
      when (it) {
        is JDoodleBackupProvider -> 0
        is CodapiBackupProvider -> 1
        is WandboxBackupProvider -> 2
        else -> 3
      }
    }
  }

  private fun isMissingLibraryError(result: CodeExecutionResult): Boolean {
    if (result.success) return false
    val err = result.runtimeError
    return err.contains("ModuleNotFoundError", ignoreCase = true) ||
      err.contains("No module named", ignoreCase = true) ||
      err.contains("there is no package called", ignoreCase = true)
  }

  override suspend fun executeBackup(
    language: CompilerLanguage,
    rawCode: String,
    stdin: String,
    primaryFailureReason: String
  ): CodeExecutionResult? {
    val needsStdin = stdin.isNotBlank()
    val diagnostics = mutableListOf<String>()
    val ordered = orderProvidersForRequest(language = language, rawCode = rawCode)
    var firstExecutedMissingLibFailure: CodeExecutionResult? = null

    for (provider in ordered) {
      if (!provider.supportsLanguage(language)) {
        continue
      }
      // Codapi /v1/exec does not accept interactive stdin streams cleanly except Python
      // where we inject sys.stdin = io.StringIO(...) safely.
      if (needsStdin && provider is CodapiBackupProvider && language != CompilerLanguage.PYTHON) {
        diagnostics += "Codapi skipped because custom stdin requires interactive stream."
        continue
      }

      logger.w(TAG, "Primary unavailable ($primaryFailureReason); routing ${language.displayName} to ${provider.providerDisplayName}.")
      when (val outcome = provider.execute(language = language, rawCode = rawCode, stdin = stdin)) {
        is BackupAttemptOutcome.Executed -> {
          val res = outcome.result
          if (!res.success && isMissingLibraryError(res)) {
            if (firstExecutedMissingLibFailure == null) {
              firstExecutedMissingLibFailure = res
            }
            diagnostics += "${provider.providerDisplayName} lacked required package/module."
            continue
          }
          return res
        }
        is BackupAttemptOutcome.UnsupportedLanguage -> {
          diagnostics += outcome.reason
        }
        is BackupAttemptOutcome.MissingCredentials -> {
          diagnostics += outcome.message
        }
        is BackupAttemptOutcome.ServiceUnavailable -> {
          diagnostics += outcome.reason
        }
      }
    }

    if (firstExecutedMissingLibFailure != null) {
      return firstExecutedMissingLibFailure
    }

    if (diagnostics.isNotEmpty()) {
      logger.w(TAG, "All backup providers unavailable for ${language.displayName}: ${diagnostics.joinToString(" | ")}")
    }
    return null
  }

  companion object {
    private const val TAG = "BackupRouter"
  }
}

internal object BackupHttpShared {
  val moshi: Moshi by lazy {
    Moshi.Builder()
      .addLast(KotlinJsonAdapterFactory())
      .build()
  }

  val okHttpClient: OkHttpClient by lazy {
    val secrets = BackupCompilerSecretsConfig.fromEnvironment()
    val logging = HttpLoggingInterceptor { msg ->
      SafeAndroidJudge0Logger.d("BackupHttp", Judge0ErrorHelper.redactAllSecrets(msg, secrets.allSecrets))
    }.apply {
      level = HttpLoggingInterceptor.Level.BASIC
      redactHeader("Authorization")
    }
    OkHttpClient.Builder()
      .connectionPool(ConnectionPool(4, 30, TimeUnit.SECONDS))
      .retryOnConnectionFailure(false)
      .connectTimeout(15, TimeUnit.SECONDS)
      .readTimeout(25, TimeUnit.SECONDS)
      .writeTimeout(15, TimeUnit.SECONDS)
      .addInterceptor(logging)
      .build()
  }
}

private val BACKUP_RETRYABLE_HTTP_CODES = setOf(429, 502, 503, 504, 530)

private suspend fun <T> executeWithSafeRetry(
  allowRetryOnSocketTimeout: Boolean,
  maxAttempts: Int,
  retryBaseDelayMs: Long,
  call: suspend () -> Response<T>
): Response<T> {
  var attempt = 0
  var lastResponse: Response<T>? = null
  while (attempt < maxAttempts) {
    attempt++
    val resp = try {
      call()
    } catch (e: CancellationException) {
      throw e
    } catch (e: SocketTimeoutException) {
      if (!allowRetryOnSocketTimeout || attempt >= maxAttempts) throw e
      val waitMs = computeSafeBackoff(attempt, retryBaseDelayMs)
      if (waitMs > 0L) delay(waitMs)
      continue
    } catch (e: IOException) {
      val preConnect = e is ConnectException || e is UnknownHostException
      if (!preConnect || attempt >= maxAttempts) throw e
      val waitMs = computeSafeBackoff(attempt, retryBaseDelayMs)
      if (waitMs > 0L) delay(waitMs)
      continue
    }

    if (resp.isSuccessful || resp.code() !in BACKUP_RETRYABLE_HTTP_CODES || attempt >= maxAttempts) {
      return resp
    }
    lastResponse = resp
    resp.errorBody()?.close()
    val waitMs = computeSafeBackoff(attempt, retryBaseDelayMs)
    if (waitMs > 0L) delay(waitMs)
  }
  return lastResponse!!
}

private fun computeSafeBackoff(attempt: Int, baseDelayMs: Long): Long {
  if (baseDelayMs <= 0L) return 0L
  val mult = 1L shl (attempt - 1).coerceIn(0, 3)
  val jitter = if (baseDelayMs >= 50L) Random.nextLong(30L, 150L) else 0L
  return minOf(baseDelayMs * mult + jitter, 3_500L)
}
