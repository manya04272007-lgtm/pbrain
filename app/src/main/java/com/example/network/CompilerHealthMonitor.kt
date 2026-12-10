package com.example.network

import com.example.model.CompilerLanguage
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.util.concurrent.TimeUnit

enum class CompilerConnectionStatus(val displayLabel: String) {
  PRIMARY_AVAILABLE("Primary Available"),
  BACKUP_AVAILABLE("Backup Available"),
  TEMPORARILY_UNAVAILABLE("Temporarily Unavailable")
}

data class CompilerHealthSnapshot(
  val status: CompilerConnectionStatus = CompilerConnectionStatus.PRIMARY_AVAILABLE,
  val primaryName: String = "Judge0 (Primary)",
  val primaryAvailable: Boolean? = null,
  val primaryStatusDetail: String = "Primary ready (unprobed)",
  val backupName: String = "Backup Compiler",
  val backupAvailable: Boolean? = null,
  val backupStatusDetail: String = "Verified on failover",
  val activeProviderLabel: String = "Judge0 (Primary)",
  val supportedBackupLanguages: Set<CompilerLanguage> = emptySet(),
  val credentialConfigNotice: String? = null,
  val lastCheckedMillis: Long = 0L
)

class CompilerHealthMonitor(
  private val configProvider: () -> Judge0Config = { Judge0Config.fromEnvironment() },
  private val logger: Judge0Logger = SafeAndroidJudge0Logger,
  private val cacheTtlMillis: Long = DEFAULT_HEALTH_CACHE_TTL_MS,
  private val primaryFailureCooldownMillis: Long = DEFAULT_PRIMARY_FAILURE_COOLDOWN_MS,
  private val probeHttpClient: OkHttpClient = defaultProbeHttpClient,
  private val clockMillis: () -> Long = { System.currentTimeMillis() }
) {

  @Volatile
  private var lastPrimaryFailureMillis: Long = 0L

  @Volatile
  private var lastPrimaryFailureReason: String = ""

  @Volatile
  private var lastFullProbeMillis: Long = 0L

  private val _healthState = MutableStateFlow(
    CompilerHealthSnapshot(
      primaryName = resolvePrimaryName(configProvider())
    )
  )
  val healthState: StateFlow<CompilerHealthSnapshot> = _healthState.asStateFlow()

  fun validatePrimaryConfiguration(config: Judge0Config = configProvider()): String? {
    if (config.baseUrl.isBlank()) {
      return "Invalid JUDGE0_BASE_URL configuration."
    }
    if (config.isRapidApiEndpoint && config.apiKey.isBlank()) {
      return "RapidAPI configured without JUDGE0_API_KEY; public Judge0 CE fallback active."
    }
    if (config.isRapidApiEndpoint && config.rapidApiHost.isBlank()) {
      return "RapidAPI host auto-derived from endpoint URL."
    }
    return null
  }

  fun reportPrimarySuccess(providerName: String = resolvePrimaryName(configProvider())) {
    lastPrimaryFailureMillis = 0L
    lastPrimaryFailureReason = ""
    val now = clockMillis()
    _healthState.update { current ->
      current.copy(
        status = CompilerConnectionStatus.PRIMARY_AVAILABLE,
        primaryName = providerName,
        primaryAvailable = true,
        primaryStatusDetail = "Connected and executing normally",
        activeProviderLabel = providerName,
        lastCheckedMillis = now
      )
    }
  }

  fun reportPrimaryUnavailable(
    reason: String,
    primaryName: String = resolvePrimaryName(configProvider())
  ) {
    val now = clockMillis()
    lastPrimaryFailureMillis = now
    lastPrimaryFailureReason = reason
    _healthState.update { current ->
      val nextStatus = if (current.backupAvailable == true) {
        CompilerConnectionStatus.BACKUP_AVAILABLE
      } else if (current.backupAvailable == false) {
        CompilerConnectionStatus.TEMPORARILY_UNAVAILABLE
      } else {
        current.status
      }
      current.copy(
        status = nextStatus,
        primaryName = primaryName,
        primaryAvailable = false,
        primaryStatusDetail = reason,
        lastCheckedMillis = now
      )
    }
  }

  fun reportBackupSuccess(
    backupProviderName: String,
    supportedLanguages: Set<CompilerLanguage>,
    missingCredentialsNote: String? = null
  ) {
    val now = clockMillis()
    _healthState.update { current ->
      val nextStatus = if (current.primaryAvailable == true) {
        CompilerConnectionStatus.PRIMARY_AVAILABLE
      } else {
        CompilerConnectionStatus.BACKUP_AVAILABLE
      }
      current.copy(
        status = nextStatus,
        backupName = backupProviderName,
        backupAvailable = true,
        backupStatusDetail = "Connected (${supportedLanguages.size} languages verified)",
        activeProviderLabel = backupProviderName,
        supportedBackupLanguages = supportedLanguages,
        credentialConfigNotice = missingCredentialsNote,
        lastCheckedMillis = now
      )
    }
  }

  fun reportBackupUnavailable(
    reason: String,
    missingCredentialsNote: String? = null
  ) {
    val now = clockMillis()
    _healthState.update { current ->
      val nextStatus = when {
        current.primaryAvailable == true -> CompilerConnectionStatus.PRIMARY_AVAILABLE
        else -> CompilerConnectionStatus.TEMPORARILY_UNAVAILABLE
      }
      current.copy(
        status = nextStatus,
        backupAvailable = false,
        backupStatusDetail = reason,
        credentialConfigNotice = missingCredentialsNote ?: current.credentialConfigNotice,
        lastCheckedMillis = now
      )
    }
  }

  fun reportAllUnavailable(reason: String, missingCredentialsNote: String? = null) {
    val now = clockMillis()
    _healthState.update { current ->
      current.copy(
        status = CompilerConnectionStatus.TEMPORARILY_UNAVAILABLE,
        primaryAvailable = false,
        backupAvailable = false,
        backupStatusDetail = reason,
        credentialConfigNotice = missingCredentialsNote ?: current.credentialConfigNotice,
        lastCheckedMillis = now
      )
    }
  }

  suspend fun checkHealth(
    backupExecutor: BackupCompilerExecutor?,
    forceRefresh: Boolean = false
  ): CompilerHealthSnapshot = withContext(Dispatchers.IO) {
    val now = clockMillis()
    if (!forceRefresh && lastFullProbeMillis > 0L && (now - lastFullProbeMillis) < cacheTtlMillis) {
      return@withContext _healthState.value
    }

    val config = configProvider()
    val primaryName = resolvePrimaryName(config)
    val configWarning = validatePrimaryConfiguration(config)
    val inFailureCooldown = lastPrimaryFailureMillis > 0L &&
      (now - lastPrimaryFailureMillis) < primaryFailureCooldownMillis

    val (primaryOk, primaryDetail) = if (inFailureCooldown && !forceRefresh) {
      false to (lastPrimaryFailureReason.ifBlank { "Primary submission gateway temporarily unavailable" })
    } else {
      probePrimaryEndpoint(config, configWarning)
    }

    var backupSupportedLangs: Set<CompilerLanguage> = emptySet()
    var backupOk = false
    var backupDetail = "No backup provider configured"
    val missingCredNote = backupExecutor?.buildMissingCredentialsNotice()

    if (backupExecutor != null) {
      try {
        backupSupportedLangs = backupExecutor.verifySupportedLanguages(forceRefresh = forceRefresh)
        backupOk = backupSupportedLangs.isNotEmpty() || backupExecutor.isBackupReachable(forceRefresh = forceRefresh)
        backupDetail = if (backupOk) {
          "Backup ready (${backupSupportedLangs.size} languages verified)"
        } else {
          "Backup providers currently unreachable"
        }
      } catch (e: CancellationException) {
        throw e
      } catch (t: Throwable) {
        logger.w(TAG, "Backup health check failed: ${t.localizedMessage}")
        backupOk = false
        backupDetail = "Backup check failed (${t.javaClass.simpleName})"
      }
    }

    val resolvedStatus = when {
      primaryOk -> CompilerConnectionStatus.PRIMARY_AVAILABLE
      backupOk -> CompilerConnectionStatus.BACKUP_AVAILABLE
      else -> CompilerConnectionStatus.TEMPORARILY_UNAVAILABLE
    }
    val activeLabel = when (resolvedStatus) {
      CompilerConnectionStatus.PRIMARY_AVAILABLE -> primaryName
      CompilerConnectionStatus.BACKUP_AVAILABLE -> "Backup Compiler (Auto-Failover Ready)"
      CompilerConnectionStatus.TEMPORARILY_UNAVAILABLE -> "Temporarily Unavailable"
    }

    lastFullProbeMillis = clockMillis()
    val updated = CompilerHealthSnapshot(
      status = resolvedStatus,
      primaryName = primaryName,
      primaryAvailable = primaryOk,
      primaryStatusDetail = primaryDetail,
      backupName = if (backupOk) "Wandbox / Codapi Backup" else "Backup Compiler",
      backupAvailable = backupOk,
      backupStatusDetail = backupDetail,
      activeProviderLabel = activeLabel,
      supportedBackupLanguages = backupSupportedLangs,
      credentialConfigNotice = missingCredNote,
      lastCheckedMillis = lastFullProbeMillis
    )
    _healthState.value = updated
    updated
  }

  private fun probePrimaryEndpoint(
    config: Judge0Config,
    configWarning: String?
  ): Pair<Boolean, String> {
    if (config.baseUrl.isBlank()) {
      return false to (configWarning ?: "Invalid Judge0 base URL")
    }
    val targetUrl = if (config.isRapidApiEndpoint && config.apiKey.isBlank()) {
      "${Judge0Config.PUBLIC_CE_BASE_URL}languages"
    } else {
      "${config.baseUrl.trimEnd('/')}/languages"
    }
    return try {
      val reqBuilder = Request.Builder().url(targetUrl).get()
      if (config.isRapidApiEndpoint && config.apiKey.isNotBlank()) {
        reqBuilder.header(Judge0AuthAndErrorInterceptor.HEADER_RAPIDAPI_KEY, config.apiKey)
        if (config.rapidApiHost.isNotBlank()) {
          reqBuilder.header(Judge0AuthAndErrorInterceptor.HEADER_RAPIDAPI_HOST, config.rapidApiHost)
        }
      } else if (!config.isPublicCeEndpoint && !config.isPublicExtraCeEndpoint && config.apiKey.isNotBlank()) {
        reqBuilder.header(Judge0AuthAndErrorInterceptor.HEADER_AUTH_TOKEN, config.apiKey)
        reqBuilder.header(Judge0AuthAndErrorInterceptor.HEADER_AUTHORIZATION, "Bearer ${config.apiKey}")
      }

      probeHttpClient.newCall(reqBuilder.build()).execute().use { resp ->
        if (resp.isSuccessful) {
          true to (configWarning ?: "Reachable (HTTP ${resp.code})")
        } else {
          false to "Primary unreachable (HTTP ${resp.code})"
        }
      }
    } catch (e: CancellationException) {
      throw e
    } catch (t: Throwable) {
      false to "Primary unreachable (${t.javaClass.simpleName})"
    }
  }

  companion object {
    private const val TAG = "CompilerHealthMonitor"
    private const val DEFAULT_HEALTH_CACHE_TTL_MS = 60_000L
    private const val DEFAULT_PRIMARY_FAILURE_COOLDOWN_MS = 120_000L

    private val defaultProbeHttpClient: OkHttpClient by lazy {
      OkHttpClient.Builder()
        .connectTimeout(8, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .writeTimeout(8, TimeUnit.SECONDS)
        .build()
    }

    fun resolvePrimaryName(config: Judge0Config): String {
      return when {
        config.isPublicCeEndpoint -> "Judge0 CE (Primary)"
        config.isPublicExtraCeEndpoint -> "Judge0 Extra-CE (Primary)"
        config.isRapidApiEndpoint && config.apiKey.isBlank() -> "Judge0 CE Fallback (Primary)"
        config.isRapidApiEndpoint -> "Judge0 RapidAPI (Primary)"
        else -> "Judge0 (${config.baseUrl.removePrefix("https://").removePrefix("http://").trimEnd('/')})"
      }
    }
  }
}
