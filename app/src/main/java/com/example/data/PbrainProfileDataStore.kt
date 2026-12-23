package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.CompilerLanguage
import com.example.model.LanguageSkillStat
import com.example.model.PbrainActivityTelemetry
import com.example.model.PbrainThemeMode
import com.example.model.ProfileAccountSettings
import com.example.model.ProfileActivityStatus
import com.example.model.ProfileBadgeMilestone
import com.example.model.ProfilePrivacySettings
import com.example.model.RecentCodingActivityItem
import com.example.model.StudentProfileData
import com.example.network.CodeExecutionResult
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.io.FileOutputStream
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit
import kotlin.math.min
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.updateAndGet
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal val Context.pbrainProfileDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "pbrain_profile_and_telemetry"
)

@JsonClass(generateAdapter = true)
data class RecentActivityDto(
  val id: String,
  val title: String,
  val languageId: String,
  val languageLabel: String,
  val statusName: String,
  val durationSeconds: String? = null,
  val detail: String = "",
  val timestampMillis: Long = 0L
)

data class PersistedProfileBundle(
  val profile: StudentProfileData = StudentProfileData(),
  val themeMode: PbrainThemeMode = PbrainThemeMode.SYSTEM,
  val accountSettings: ProfileAccountSettings = ProfileAccountSettings(),
  val privacySettings: ProfilePrivacySettings = ProfilePrivacySettings(),
  val telemetry: PbrainActivityTelemetry = PbrainActivityTelemetry()
)

class PbrainProfileDataStore(private val context: Context) {

  private val appContext = context.applicationContext

  private object Keys {
    val USER_ID = stringPreferencesKey("profile_user_id")
    val NAME = stringPreferencesKey("profile_name")
    val EMAIL = stringPreferencesKey("profile_email")
    val COLLEGE = stringPreferencesKey("profile_college")
    val DEGREE = stringPreferencesKey("profile_degree")
    val BIO = stringPreferencesKey("profile_bio")
    val TARGET_ROLE = stringPreferencesKey("profile_target_role")
    val LEARNING_GOAL = stringPreferencesKey("profile_learning_goal")
    val AVATAR_PATH = stringPreferencesKey("profile_avatar_path")
    val IS_LOGGED_IN = booleanPreferencesKey("profile_is_logged_in")

    val THEME_MODE = stringPreferencesKey("theme_mode")

    val DEFAULT_COMPILER_LANG = stringPreferencesKey("acc_default_compiler_lang")
    val AUTO_SAVE_HISTORY = booleanPreferencesKey("acc_auto_save_history")
    val PRACTICE_REMINDERS = booleanPreferencesKey("acc_practice_reminders")

    val HIDE_EMAIL = booleanPreferencesKey("priv_hide_email")
    val PRIVATE_ACTIVITY_MODE = booleanPreferencesKey("priv_private_activity_mode")
    val TELEMETRY_ENABLED = booleanPreferencesKey("priv_telemetry_enabled")
    val PIN_ENABLED = booleanPreferencesKey("priv_pin_enabled")
    val PIN_HASH = stringPreferencesKey("priv_pin_hash")

    val TOTAL_EXECUTIONS = intPreferencesKey("stat_total_executions")
    val SUCCESS_EXECUTIONS = intPreferencesKey("stat_success_executions")
    val FAILED_EXECUTIONS = intPreferencesKey("stat_failed_executions")
    val PRACTICE_SECONDS = longPreferencesKey("stat_practice_seconds")
    val LANG_TOTAL_JSON = stringPreferencesKey("stat_lang_total_json")
    val LANG_SUCCESS_JSON = stringPreferencesKey("stat_lang_success_json")
    val ACTIVE_DATES = stringSetPreferencesKey("stat_active_dates")
    val QUIZ_ATTEMPTS = intPreferencesKey("stat_quiz_attempts")
    val QUIZ_SCORE_SUM = intPreferencesKey("stat_quiz_score_sum")
    val SOLVED_PRACTICE_IDS = stringSetPreferencesKey("stat_solved_practice_ids")
    val BUG_HUNTER_SOLVED_IDS = stringSetPreferencesKey("stat_bug_hunter_solved_ids")
    val OUTPUT_MASTER_SOLVED_IDS = stringSetPreferencesKey("stat_output_master_solved_ids")
    val RECENT_ACTIVITY_JSON = stringPreferencesKey("stat_recent_activity_json")
  }

  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val langMapType = Types.newParameterizedType(
    Map::class.java,
    String::class.java,
    Integer::class.java
  )
  private val langMapAdapter = moshi.adapter<Map<String, Int>>(langMapType)

  private val recentListType = Types.newParameterizedType(List::class.java, RecentActivityDto::class.java)
  private val recentListAdapter = moshi.adapter<List<RecentActivityDto>>(recentListType)

  val bundleFlow: Flow<PersistedProfileBundle> = appContext.pbrainProfileDataStore.data.map { prefs ->
    val resolvedUserId = prefs[Keys.USER_ID]?.takeIf { it.isNotBlank() } ?: "PB-DEV-0001"
    val themeMode = prefs[Keys.THEME_MODE]
      ?.let { raw -> runCatching { PbrainThemeMode.valueOf(raw) }.getOrNull() }
      ?: PbrainThemeMode.SYSTEM

    val defaultLang = CompilerLanguage.fromId(prefs[Keys.DEFAULT_COMPILER_LANG]) ?: CompilerLanguage.PYTHON
    val accountSettings = ProfileAccountSettings(
      defaultCompilerLanguage = defaultLang,
      autoSaveCodeHistory = prefs[Keys.AUTO_SAVE_HISTORY] ?: true,
      dailyPracticeReminders = prefs[Keys.PRACTICE_REMINDERS] ?: true
    )

    val privacySettings = ProfilePrivacySettings(
      hideEmailInHeader = prefs[Keys.HIDE_EMAIL] ?: false,
      privateActivityMode = prefs[Keys.PRIVATE_ACTIVITY_MODE] ?: false,
      analyticsTelemetryEnabled = prefs[Keys.TELEMETRY_ENABLED] ?: true,
      securityPinEnabled = prefs[Keys.PIN_ENABLED] ?: false,
      securityPinHash = prefs[Keys.PIN_HASH].orEmpty()
    )

    val totalRuns = prefs[Keys.TOTAL_EXECUTIONS] ?: 0
    val successRuns = prefs[Keys.SUCCESS_EXECUTIONS] ?: 0
    val failedRuns = prefs[Keys.FAILED_EXECUTIONS] ?: 0
    val practiceSeconds = prefs[Keys.PRACTICE_SECONDS] ?: 0L
    val langTotal = decodeLangMap(prefs[Keys.LANG_TOTAL_JSON])
    val langSuccess = decodeLangMap(prefs[Keys.LANG_SUCCESS_JSON])
    val activeDates = prefs[Keys.ACTIVE_DATES].orEmpty()
    val quizAttempts = prefs[Keys.QUIZ_ATTEMPTS] ?: 0
    val quizScoreSum = prefs[Keys.QUIZ_SCORE_SUM] ?: 0
    val solvedPracticeIds = prefs[Keys.SOLVED_PRACTICE_IDS].orEmpty()
    val rawBugIds = prefs[Keys.BUG_HUNTER_SOLVED_IDS].orEmpty()
    val rawOutputIds = prefs[Keys.OUTPUT_MASTER_SOLVED_IDS].orEmpty()
    val migratedBugIds = rawBugIds + com.example.data.practice.PbrainXpCalculator.extractLegacyBugIds(solvedPracticeIds)
    val migratedOutputIds = rawOutputIds + com.example.data.practice.PbrainXpCalculator.extractLegacyOutputIds(solvedPracticeIds)
    val recentActivity = decodeRecentList(prefs[Keys.RECENT_ACTIVITY_JSON])

    val telemetry = PbrainActivityTelemetry(
      totalProgramsExecuted = totalRuns,
      successfulPrograms = successRuns,
      failedPrograms = failedRuns,
      totalPracticeSeconds = practiceSeconds,
      perLanguageTotalRuns = langTotal,
      perLanguageSuccessfulRuns = langSuccess,
      activeDatesIso = activeDates,
      quizAttemptsCount = quizAttempts,
      quizScoreSumPercent = quizScoreSum,
      solvedPracticeIds = solvedPracticeIds,
      bugHunterSolvedIds = migratedBugIds,
      outputMasterSolvedIds = migratedOutputIds,
      recentActivity = recentActivity
    )

    val storedAvatar = prefs[Keys.AVATAR_PATH]?.takeIf { path ->
      path.isNotBlank() && File(path).exists()
    }

    val quizAvg = if (quizAttempts > 0) (quizScoreSum / quizAttempts).coerceIn(0, 100) else 0
    val profile = StudentProfileData(
      userId = resolvedUserId,
      name = prefs[Keys.NAME] ?: "Pbrain Developer",
      college = prefs[Keys.COLLEGE] ?: "",
      degree = prefs[Keys.DEGREE] ?: "Computer Science & Engineering",
      email = prefs[Keys.EMAIL] ?: "",
      bio = prefs[Keys.BIO]
        ?: "Building problem-solving fluency across algorithms, systems, and data science.",
      targetRole = prefs[Keys.TARGET_ROLE] ?: "Software & AI Engineer",
      avatarPath = storedAvatar,
      isLoggedIn = prefs[Keys.IS_LOGGED_IN] ?: true,
      streakDays = activeDates.size,
      solvedProblemsCount = solvedPracticeIds.size,
      completedCoursesCount = 0,
      quizAverageScore = quizAvg,
      badges = emptyList(),
      learningGoal = prefs[Keys.LEARNING_GOAL]
        ?: "Learn, practice, and build rock-solid programming logic"
    )

    PersistedProfileBundle(
      profile = profile,
      themeMode = themeMode,
      accountSettings = accountSettings,
      privacySettings = privacySettings,
      telemetry = telemetry
    )
  }

  suspend fun ensureUserIdInitialized(): String {
    var assigned = ""
    appContext.pbrainProfileDataStore.edit { prefs ->
      val existing = prefs[Keys.USER_ID]
      if (existing.isNullOrBlank()) {
        val raw = UUID.randomUUID().toString().replace("-", "").uppercase(Locale.US)
        assigned = "PB-${raw.substring(0, 4)}-${raw.substring(4, 8)}"
        prefs[Keys.USER_ID] = assigned
      } else {
        assigned = existing
      }
    }
    return assigned
  }

  suspend fun saveProfileDetails(
    name: String,
    email: String,
    college: String,
    degree: String,
    targetRole: String,
    bio: String,
    learningGoal: String
  ) {
    appContext.pbrainProfileDataStore.edit { prefs ->
      if (prefs[Keys.USER_ID].isNullOrBlank()) {
        val raw = UUID.randomUUID().toString().replace("-", "").uppercase(Locale.US)
        prefs[Keys.USER_ID] = "PB-${raw.substring(0, 4)}-${raw.substring(4, 8)}"
      }
      prefs[Keys.NAME] = name.trim().ifBlank { "Pbrain Developer" }
      prefs[Keys.EMAIL] = email.trim()
      prefs[Keys.COLLEGE] = college.trim()
      prefs[Keys.DEGREE] = degree.trim().ifBlank { "Computer Science & Engineering" }
      prefs[Keys.TARGET_ROLE] = targetRole.trim().ifBlank { "Software & AI Engineer" }
      prefs[Keys.BIO] = bio.trim()
      prefs[Keys.LEARNING_GOAL] = learningGoal.trim()
    }
  }

  suspend fun saveAvatarPath(path: String?) {
    appContext.pbrainProfileDataStore.edit { prefs ->
      if (path.isNullOrBlank()) {
        prefs.remove(Keys.AVATAR_PATH)
      } else {
        prefs[Keys.AVATAR_PATH] = path
      }
    }
  }

  suspend fun importAvatarFromUri(uri: Uri): String? = withContext(Dispatchers.IO) {
    val resolver = appContext.contentResolver
    val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
    resolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(stream, null, bounds)
    } ?: return@withContext null

    if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return@withContext null

    var sampleSize = 1
    while (bounds.outWidth / sampleSize > 1024 || bounds.outHeight / sampleSize > 1024) {
      sampleSize *= 2
    }

    val decoded = resolver.openInputStream(uri)?.use { stream ->
      BitmapFactory.decodeStream(
        stream,
        null,
        BitmapFactory.Options().apply { inSampleSize = sampleSize }
      )
    } ?: return@withContext null

    val cropped = centerCropSquareAndScale(decoded, targetSize = 512)
    val avatarDir = File(appContext.filesDir, "avatars").apply { mkdirs() }
    avatarDir.listFiles()?.forEach { oldFile ->
      if (oldFile.name.startsWith("pbrain_avatar_")) {
        runCatching { oldFile.delete() }
      }
    }
    val outFile = File(avatarDir, "pbrain_avatar_${System.currentTimeMillis()}.jpg")
    FileOutputStream(outFile).use { fos ->
      cropped.compress(Bitmap.CompressFormat.JPEG, 88, fos)
      fos.flush()
    }
    if (cropped !== decoded) {
      decoded.recycle()
    }
    cropped.recycle()
    saveAvatarPath(outFile.absolutePath)
    outFile.absolutePath
  }

  suspend fun deleteAvatarFile() = withContext(Dispatchers.IO) {
    val avatarDir = File(appContext.filesDir, "avatars")
    avatarDir.listFiles()?.forEach { runCatching { it.delete() } }
    saveAvatarPath(null)
  }

  suspend fun saveThemeMode(mode: PbrainThemeMode) {
    appContext.pbrainProfileDataStore.edit { prefs ->
      prefs[Keys.THEME_MODE] = mode.name
    }
  }

  suspend fun saveAccountSettings(settings: ProfileAccountSettings) {
    appContext.pbrainProfileDataStore.edit { prefs ->
      prefs[Keys.DEFAULT_COMPILER_LANG] = settings.defaultCompilerLanguage.id
      prefs[Keys.AUTO_SAVE_HISTORY] = settings.autoSaveCodeHistory
      prefs[Keys.PRACTICE_REMINDERS] = settings.dailyPracticeReminders
    }
  }

  suspend fun savePrivacySettings(settings: ProfilePrivacySettings) {
    appContext.pbrainProfileDataStore.edit { prefs ->
      prefs[Keys.HIDE_EMAIL] = settings.hideEmailInHeader
      prefs[Keys.PRIVATE_ACTIVITY_MODE] = settings.privateActivityMode
      prefs[Keys.TELEMETRY_ENABLED] = settings.analyticsTelemetryEnabled
      prefs[Keys.PIN_ENABLED] = settings.securityPinEnabled
      prefs[Keys.PIN_HASH] = settings.securityPinHash
    }
  }

  suspend fun saveAuthState(
    isLoggedIn: Boolean,
    name: String? = null,
    email: String? = null
  ) {
    appContext.pbrainProfileDataStore.edit { prefs ->
      prefs[Keys.IS_LOGGED_IN] = isLoggedIn
      if (!name.isNullOrBlank()) {
        prefs[Keys.NAME] = name.trim()
      }
      if (email != null) {
        prefs[Keys.EMAIL] = email.trim()
      }
      if (prefs[Keys.USER_ID].isNullOrBlank()) {
        val raw = UUID.randomUUID().toString().replace("-", "").uppercase(Locale.US)
        prefs[Keys.USER_ID] = "PB-${raw.substring(0, 4)}-${raw.substring(4, 8)}"
      }
    }
  }

  suspend fun saveTelemetry(telemetry: PbrainActivityTelemetry) {
    appContext.pbrainProfileDataStore.edit { prefs ->
      prefs[Keys.TOTAL_EXECUTIONS] = telemetry.totalProgramsExecuted
      prefs[Keys.SUCCESS_EXECUTIONS] = telemetry.successfulPrograms
      prefs[Keys.FAILED_EXECUTIONS] = telemetry.failedPrograms
      prefs[Keys.PRACTICE_SECONDS] = telemetry.totalPracticeSeconds
      prefs[Keys.LANG_TOTAL_JSON] = langMapAdapter.toJson(telemetry.perLanguageTotalRuns)
      prefs[Keys.LANG_SUCCESS_JSON] = langMapAdapter.toJson(telemetry.perLanguageSuccessfulRuns)
      prefs[Keys.ACTIVE_DATES] = telemetry.activeDatesIso
      prefs[Keys.QUIZ_ATTEMPTS] = telemetry.quizAttemptsCount
      prefs[Keys.QUIZ_SCORE_SUM] = telemetry.quizScoreSumPercent
      prefs[Keys.SOLVED_PRACTICE_IDS] = telemetry.solvedPracticeIds
      prefs[Keys.BUG_HUNTER_SOLVED_IDS] = telemetry.bugHunterSolvedIds
      prefs[Keys.OUTPUT_MASTER_SOLVED_IDS] = telemetry.outputMasterSolvedIds
      prefs[Keys.RECENT_ACTIVITY_JSON] = recentListAdapter.toJson(
        telemetry.recentActivity.take(MAX_RECENT_ACTIVITY_ITEMS).map { item ->
          RecentActivityDto(
            id = item.id,
            title = item.title,
            languageId = item.languageId,
            languageLabel = item.languageLabel,
            statusName = item.status.name,
            durationSeconds = item.durationSeconds,
            detail = item.detail,
            timestampMillis = item.timestampMillis
          )
        }
      )
    }
  }

  suspend fun readInitialBundle(): PersistedProfileBundle {
    ensureUserIdInitialized()
    return bundleFlow.first()
  }

  suspend fun restoreMergedBackup(incoming: com.example.model.ProfileBackupDto) {
    appContext.pbrainProfileDataStore.edit { prefs ->
      val currentName = prefs[Keys.NAME]
      if ((currentName.isNullOrBlank() || currentName == "Pbrain Developer") && incoming.name.isNotBlank()) {
        prefs[Keys.NAME] = incoming.name
      }
      if (prefs[Keys.EMAIL].isNullOrBlank() && incoming.email.isNotBlank()) {
        prefs[Keys.EMAIL] = incoming.email
      }
      if (prefs[Keys.COLLEGE].isNullOrBlank() && incoming.college.isNotBlank()) {
        prefs[Keys.COLLEGE] = incoming.college
      }
      if (prefs[Keys.DEGREE].isNullOrBlank() && incoming.degree.isNotBlank()) {
        prefs[Keys.DEGREE] = incoming.degree
      }
      if (prefs[Keys.BIO].isNullOrBlank() && incoming.bio.isNotBlank()) {
        prefs[Keys.BIO] = incoming.bio
      }
      if (prefs[Keys.TARGET_ROLE].isNullOrBlank() && incoming.targetRole.isNotBlank()) {
        prefs[Keys.TARGET_ROLE] = incoming.targetRole
      }
      if (prefs[Keys.LEARNING_GOAL].isNullOrBlank() && incoming.learningGoal.isNotBlank()) {
        prefs[Keys.LEARNING_GOAL] = incoming.learningGoal
      }
      if (prefs[Keys.THEME_MODE].isNullOrBlank() && incoming.themeModeName.isNotBlank()) {
        prefs[Keys.THEME_MODE] = incoming.themeModeName
      }
      if (prefs[Keys.DEFAULT_COMPILER_LANG].isNullOrBlank() && incoming.defaultCompilerLanguageId.isNotBlank()) {
        prefs[Keys.DEFAULT_COMPILER_LANG] = incoming.defaultCompilerLanguageId
      }

      prefs[Keys.TOTAL_EXECUTIONS] = maxOf(prefs[Keys.TOTAL_EXECUTIONS] ?: 0, incoming.totalProgramsExecuted)
      prefs[Keys.SUCCESS_EXECUTIONS] = maxOf(prefs[Keys.SUCCESS_EXECUTIONS] ?: 0, incoming.successfulPrograms)
      prefs[Keys.FAILED_EXECUTIONS] = maxOf(prefs[Keys.FAILED_EXECUTIONS] ?: 0, incoming.failedPrograms)
      prefs[Keys.PRACTICE_SECONDS] = maxOf(prefs[Keys.PRACTICE_SECONDS] ?: 0L, incoming.totalPracticeSeconds)

      val currentLangTotal = decodeLangMap(prefs[Keys.LANG_TOTAL_JSON]).toMutableMap()
      incoming.perLanguageTotalRuns.forEach { (lang, count) ->
        currentLangTotal[lang] = maxOf(currentLangTotal[lang] ?: 0, count)
      }
      prefs[Keys.LANG_TOTAL_JSON] = langMapAdapter.toJson(currentLangTotal)

      val currentLangSuccess = decodeLangMap(prefs[Keys.LANG_SUCCESS_JSON]).toMutableMap()
      incoming.perLanguageSuccessfulRuns.forEach { (lang, count) ->
        currentLangSuccess[lang] = maxOf(currentLangSuccess[lang] ?: 0, count)
      }
      prefs[Keys.LANG_SUCCESS_JSON] = langMapAdapter.toJson(currentLangSuccess)

      prefs[Keys.ACTIVE_DATES] = prefs[Keys.ACTIVE_DATES].orEmpty() + incoming.activeDatesIso
      prefs[Keys.QUIZ_ATTEMPTS] = maxOf(prefs[Keys.QUIZ_ATTEMPTS] ?: 0, incoming.quizAttemptsCount)
      prefs[Keys.QUIZ_SCORE_SUM] = maxOf(prefs[Keys.QUIZ_SCORE_SUM] ?: 0, incoming.quizScoreSumPercent)
      prefs[Keys.SOLVED_PRACTICE_IDS] = prefs[Keys.SOLVED_PRACTICE_IDS].orEmpty() + incoming.solvedPracticeIds
      prefs[Keys.BUG_HUNTER_SOLVED_IDS] = prefs[Keys.BUG_HUNTER_SOLVED_IDS].orEmpty() + incoming.bugHunterSolvedIds
      prefs[Keys.OUTPUT_MASTER_SOLVED_IDS] = prefs[Keys.OUTPUT_MASTER_SOLVED_IDS].orEmpty() + incoming.outputMasterSolvedIds

      val currentRecent = decodeRecentList(prefs[Keys.RECENT_ACTIVITY_JSON]).map { item ->
        RecentActivityDto(
          id = item.id,
          title = item.title,
          languageId = item.languageId,
          languageLabel = item.languageLabel,
          statusName = item.status.name,
          durationSeconds = item.durationSeconds,
          detail = item.detail,
          timestampMillis = item.timestampMillis
        )
      }.toMutableList()
      val seenIds = currentRecent.map { it.id }.toMutableSet()
      val seenSig = currentRecent.map { "${it.title}|${it.languageId}|${it.timestampMillis}" }.toMutableSet()
      incoming.recentActivity.forEach { rec ->
        val sig = "${rec.title}|${rec.languageId}|${rec.timestampMillis}"
        if (seenIds.add(rec.id) && seenSig.add(sig)) {
          currentRecent.add(
            RecentActivityDto(
              id = rec.id,
              title = rec.title,
              languageId = rec.languageId,
              languageLabel = rec.languageLabel,
              statusName = rec.statusName,
              durationSeconds = rec.durationSeconds,
              detail = rec.detail,
              timestampMillis = rec.timestampMillis
            )
          )
        }
      }
      prefs[Keys.RECENT_ACTIVITY_JSON] = recentListAdapter.toJson(
        currentRecent.sortedByDescending { it.timestampMillis }.take(MAX_RECENT_ACTIVITY_ITEMS)
      )
    }
  }

  private fun decodeLangMap(json: String?): Map<String, Int> {
    if (json.isNullOrBlank()) return emptyMap()
    return runCatching { langMapAdapter.fromJson(json).orEmpty() }.getOrDefault(emptyMap())
  }

  private fun decodeRecentList(json: String?): List<RecentCodingActivityItem> {
    if (json.isNullOrBlank()) return emptyList()
    return runCatching {
      recentListAdapter.fromJson(json).orEmpty().map { dto ->
        val status = runCatching { ProfileActivityStatus.valueOf(dto.statusName) }
          .getOrDefault(ProfileActivityStatus.SUCCESS)
        RecentCodingActivityItem(
          id = dto.id,
          title = dto.title,
          languageId = dto.languageId,
          languageLabel = dto.languageLabel,
          status = status,
          durationSeconds = dto.durationSeconds,
          detail = dto.detail,
          timestampMillis = dto.timestampMillis
        )
      }
    }.getOrDefault(emptyList())
  }

  private fun centerCropSquareAndScale(source: Bitmap, targetSize: Int): Bitmap {
    val size = min(source.width, source.height).coerceAtLeast(1)
    val xOffset = ((source.width - size) / 2).coerceAtLeast(0)
    val yOffset = ((source.height - size) / 2).coerceAtLeast(0)
    val square = Bitmap.createBitmap(source, xOffset, yOffset, size, size)
    return if (size > targetSize) {
      Bitmap.createScaledBitmap(square, targetSize, targetSize, true).also {
        if (square !== source) square.recycle()
      }
    } else {
      square
    }
  }

  companion object {
    const val MAX_RECENT_ACTIVITY_ITEMS = 25

    fun hashPin(pin: String): String {
      val digest = MessageDigest.getInstance("SHA-256").digest("pbrain:$pin".toByteArray(Charsets.UTF_8))
      return digest.joinToString("") { "%02x".format(it) }
    }
  }
}

object PbrainActivityTracker {

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

  @Volatile
  private var attachedStore: PbrainProfileDataStore? = null

  private var storeCollectJob: Job? = null

  private val _telemetryFlow = MutableStateFlow(PbrainActivityTelemetry())
  val telemetryFlow: StateFlow<PbrainActivityTelemetry> = _telemetryFlow.asStateFlow()

  private val _privacyFlow = MutableStateFlow(ProfilePrivacySettings())
  val privacyFlow: StateFlow<ProfilePrivacySettings> = _privacyFlow.asStateFlow()

  private val _accountFlow = MutableStateFlow(ProfileAccountSettings())
  val accountFlow: StateFlow<ProfileAccountSettings> = _accountFlow.asStateFlow()

  fun bindStore(store: PbrainProfileDataStore) {
    if (attachedStore === store) return
    attachedStore = store
    storeCollectJob?.cancel()
    storeCollectJob = scope.launch {
      val initial = store.readInitialBundle()
      _telemetryFlow.value = initial.telemetry
      _privacyFlow.value = initial.privacySettings
      _accountFlow.value = initial.accountSettings
      store.bundleFlow.collect { bundle ->
        _privacyFlow.value = bundle.privacySettings
        _accountFlow.value = bundle.accountSettings
      }
    }
  }

  suspend fun reloadFromStore() {
    attachedStore?.let { store ->
      val refreshed = store.readInitialBundle()
      _telemetryFlow.value = refreshed.telemetry
      _privacyFlow.value = refreshed.privacySettings
      _accountFlow.value = refreshed.accountSettings
    }
  }

  fun updatePrivacySettings(settings: ProfilePrivacySettings) {
    _privacyFlow.value = settings
    attachedStore?.let { store ->
      scope.launch { store.savePrivacySettings(settings) }
    }
  }

  fun updateAccountSettings(settings: ProfileAccountSettings) {
    _accountFlow.value = settings
    attachedStore?.let { store ->
      scope.launch { store.saveAccountSettings(settings) }
    }
  }

  fun recordCodeExecution(
    language: CompilerLanguage?,
    sourceCode: String,
    result: CodeExecutionResult,
    titleOverride: String? = null
  ) {
    val privacy = _privacyFlow.value
    if (!privacy.analyticsTelemetryEnabled) return

    val resolvedLang = language ?: result.language ?: CompilerLanguage.PYTHON
    val today = currentIsoDate()
    val execSec = result.executionTimeSeconds?.toDoubleOrNull()
    val addedSeconds = if (execSec != null && execSec >= 1.0) execSec.toLong().coerceAtMost(300L) else 5L
    val shouldSaveHistory = _accountFlow.value.autoSaveCodeHistory && !privacy.privateActivityMode

    val firstCodeLine = sourceCode
      .lineSequence()
      .map { it.trim() }
      .firstOrNull { it.isNotEmpty() && !it.startsWith("#") && !it.startsWith("//") && !it.startsWith("/*") }
      ?.take(42)
      ?: "${resolvedLang.displayName} Program"

    val itemTitle = titleOverride?.takeIf { it.isNotBlank() }
      ?: if (result.generatedPlots.isNotEmpty()) {
        "${resolvedLang.displayName} Graph (${result.generatedPlots.size} plot${if (result.generatedPlots.size > 1) "s" else ""})"
      } else {
        "${resolvedLang.displayName}: $firstCodeLine"
      }

    val updated = _telemetryFlow.updateAndGet { current ->
      val newLangTotal = current.perLanguageTotalRuns.toMutableMap()
      newLangTotal[resolvedLang.id] = (newLangTotal[resolvedLang.id] ?: 0) + 1

      val newLangSuccess = current.perLanguageSuccessfulRuns.toMutableMap()
      if (result.success) {
        newLangSuccess[resolvedLang.id] = (newLangSuccess[resolvedLang.id] ?: 0) + 1
      }

      val newRecent = if (shouldSaveHistory) {
        val entry = RecentCodingActivityItem(
          id = "exec_${System.currentTimeMillis()}_${current.totalProgramsExecuted + 1}",
          title = itemTitle,
          languageId = resolvedLang.id,
          languageLabel = resolvedLang.displayName,
          status = if (result.success) ProfileActivityStatus.SUCCESS else ProfileActivityStatus.FAILED,
          durationSeconds = result.executionTimeSeconds?.let { "${it}s" },
          detail = result.statusDescription.ifBlank { if (result.success) "Accepted" else "Error" },
          timestampMillis = System.currentTimeMillis()
        )
        (listOf(entry) + current.recentActivity).take(PbrainProfileDataStore.MAX_RECENT_ACTIVITY_ITEMS)
      } else {
        current.recentActivity
      }

      current.copy(
        totalProgramsExecuted = current.totalProgramsExecuted + 1,
        successfulPrograms = current.successfulPrograms + if (result.success) 1 else 0,
        failedPrograms = current.failedPrograms + if (!result.success) 1 else 0,
        totalPracticeSeconds = current.totalPracticeSeconds + addedSeconds,
        perLanguageTotalRuns = newLangTotal,
        perLanguageSuccessfulRuns = newLangSuccess,
        activeDatesIso = current.activeDatesIso + today,
        recentActivity = newRecent
      )
    }

    persistAsync(updated)
  }

  fun recordPracticeProblemSolved(problemId: String, title: String, language: CompilerLanguage) {
    if (!_privacyFlow.value.analyticsTelemetryEnabled) return
    val today = currentIsoDate()
    val shouldSaveHistory = _accountFlow.value.autoSaveCodeHistory && !_privacyFlow.value.privateActivityMode

    val updated = _telemetryFlow.updateAndGet { current ->
      val newSolved = current.solvedPracticeIds + problemId
      val newRecent = if (shouldSaveHistory) {
        val entry = RecentCodingActivityItem(
          id = "solve_${problemId}_${System.currentTimeMillis()}",
          title = "Solved: $title",
          languageId = language.id,
          languageLabel = language.displayName,
          status = ProfileActivityStatus.PRACTICED,
          detail = "Practice challenge accepted",
          timestampMillis = System.currentTimeMillis()
        )
        (listOf(entry) + current.recentActivity).take(PbrainProfileDataStore.MAX_RECENT_ACTIVITY_ITEMS)
      } else {
        current.recentActivity
      }
      current.copy(
        solvedPracticeIds = newSolved,
        activeDatesIso = current.activeDatesIso + today,
        recentActivity = newRecent
      )
    }
    persistAsync(updated)
  }

  fun recordBugHunterSolved(
    challengeId: String,
    title: String,
    language: CompilerLanguage,
    modeLabel: String
  ) {
    if (!_privacyFlow.value.analyticsTelemetryEnabled) return
    val normId = com.example.data.practice.PbrainXpCalculator.canonicalBugId(challengeId)
    if (normId.isEmpty()) return
    val today = currentIsoDate()
    val shouldSaveHistory = _accountFlow.value.autoSaveCodeHistory && !_privacyFlow.value.privateActivityMode

    val updated = _telemetryFlow.updateAndGet { current ->
      val alreadySolved = current.bugHunterSolvedIds.any {
        com.example.data.practice.PbrainXpCalculator.canonicalBugId(it) == normId
      } || current.solvedPracticeIds.any {
        com.example.data.practice.PbrainXpCalculator.isBugLegacyId(
          com.example.data.practice.PbrainXpCalculator.normalizeId(it)
        ) && com.example.data.practice.PbrainXpCalculator.canonicalBugId(it) == normId
      }
      val newBugIds = current.bugHunterSolvedIds + normId
      val newRecent = if (shouldSaveHistory && !alreadySolved) {
        val entry = RecentCodingActivityItem(
          id = "bh_${normId}_${System.currentTimeMillis()}",
          title = "Bug Hunter: $title",
          languageId = language.id,
          languageLabel = language.displayName,
          status = ProfileActivityStatus.COMPLETED,
          detail = "$modeLabel (+${com.example.data.practice.PbrainXpCalculator.XP_PER_BUG_HUNTER} XP)",
          timestampMillis = System.currentTimeMillis()
        )
        (listOf(entry) + current.recentActivity).take(PbrainProfileDataStore.MAX_RECENT_ACTIVITY_ITEMS)
      } else {
        current.recentActivity
      }
      current.copy(
        bugHunterSolvedIds = newBugIds,
        activeDatesIso = current.activeDatesIso + today,
        recentActivity = newRecent
      )
    }
    persistAsync(updated)
  }

  fun recordOutputMasterSolved(
    challengeId: String,
    title: String,
    language: CompilerLanguage
  ) {
    if (!_privacyFlow.value.analyticsTelemetryEnabled) return
    val normId = com.example.data.practice.PbrainXpCalculator.canonicalOutputId(challengeId)
    if (normId.isEmpty()) return
    val today = currentIsoDate()
    val shouldSaveHistory = _accountFlow.value.autoSaveCodeHistory && !_privacyFlow.value.privateActivityMode

    val updated = _telemetryFlow.updateAndGet { current ->
      val alreadySolved = current.outputMasterSolvedIds.any {
        com.example.data.practice.PbrainXpCalculator.canonicalOutputId(it) == normId
      } || current.solvedPracticeIds.any {
        com.example.data.practice.PbrainXpCalculator.isOutputLegacyId(
          com.example.data.practice.PbrainXpCalculator.normalizeId(it)
        ) && com.example.data.practice.PbrainXpCalculator.canonicalOutputId(it) == normId
      }
      val newOutIds = current.outputMasterSolvedIds + normId
      val newRecent = if (shouldSaveHistory && !alreadySolved) {
        val entry = RecentCodingActivityItem(
          id = "om_${normId}_${System.currentTimeMillis()}",
          title = "Output Master: $title",
          languageId = language.id,
          languageLabel = language.displayName,
          status = ProfileActivityStatus.COMPLETED,
          detail = "Prediction verified (+${com.example.data.practice.PbrainXpCalculator.XP_PER_OUTPUT_MASTER} XP)",
          timestampMillis = System.currentTimeMillis()
        )
        (listOf(entry) + current.recentActivity).take(PbrainProfileDataStore.MAX_RECENT_ACTIVITY_ITEMS)
      } else {
        current.recentActivity
      }
      current.copy(
        outputMasterSolvedIds = newOutIds,
        activeDatesIso = current.activeDatesIso + today,
        recentActivity = newRecent
      )
    }
    persistAsync(updated)
  }

  fun recordQuizCompleted(title: String, percentage: Int) {
    if (!_privacyFlow.value.analyticsTelemetryEnabled) return
    val clamped = percentage.coerceIn(0, 100)
    val today = currentIsoDate()
    val shouldSaveHistory = _accountFlow.value.autoSaveCodeHistory && !_privacyFlow.value.privateActivityMode

    val updated = _telemetryFlow.updateAndGet { current ->
      val newRecent = if (shouldSaveHistory) {
        val entry = RecentCodingActivityItem(
          id = "quiz_${System.currentTimeMillis()}",
          title = "$title ($clamped%)",
          languageId = "quiz",
          languageLabel = "Quiz",
          status = ProfileActivityStatus.COMPLETED,
          detail = "Quiz score recorded",
          timestampMillis = System.currentTimeMillis()
        )
        (listOf(entry) + current.recentActivity).take(PbrainProfileDataStore.MAX_RECENT_ACTIVITY_ITEMS)
      } else {
        current.recentActivity
      }
      current.copy(
        quizAttemptsCount = current.quizAttemptsCount + 1,
        quizScoreSumPercent = current.quizScoreSumPercent + clamped,
        activeDatesIso = current.activeDatesIso + today,
        recentActivity = newRecent
      )
    }
    persistAsync(updated)
  }

  fun addPracticeSeconds(seconds: Long) {
    if (seconds <= 0L || !_privacyFlow.value.analyticsTelemetryEnabled) return
    val today = currentIsoDate()
    val updated = _telemetryFlow.updateAndGet { current ->
      current.copy(
        totalPracticeSeconds = current.totalPracticeSeconds + seconds,
        activeDatesIso = current.activeDatesIso + today
      )
    }
    persistAsync(updated)
  }

  fun clearRecentActivity() {
    val updated = _telemetryFlow.updateAndGet { it.copy(recentActivity = emptyList()) }
    persistAsync(updated)
  }

  fun resetAllStatistics() {
    val reset = PbrainActivityTelemetry()
    _telemetryFlow.value = reset
    persistAsync(reset)
  }

  fun resetInMemoryForTest() {
    storeCollectJob?.cancel()
    storeCollectJob = null
    attachedStore = null
    _telemetryFlow.value = PbrainActivityTelemetry()
    _privacyFlow.value = ProfilePrivacySettings()
    _accountFlow.value = ProfileAccountSettings()
  }

  private fun persistAsync(telemetry: PbrainActivityTelemetry) {
    attachedStore?.let { store ->
      scope.launch { store.saveTelemetry(telemetry) }
    }
  }

  private fun currentIsoDate(): String {
    return SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
  }

  fun formatPracticeDuration(totalSeconds: Long): String {
    if (totalSeconds <= 0L) return "0m"
    val hours = TimeUnit.SECONDS.toHours(totalSeconds)
    val minutes = TimeUnit.SECONDS.toMinutes(totalSeconds) % 60
    val seconds = totalSeconds % 60
    return when {
      hours > 0 -> "${hours}h ${minutes}m"
      minutes > 0 -> "${minutes}m ${seconds}s"
      else -> "${seconds}s"
    }
  }

  fun computeLanguageSkills(
    telemetry: PbrainActivityTelemetry,
    completedCourseIds: Set<String>
  ): List<LanguageSkillStat> {
    data class TrackDef(val lang: CompilerLanguage, val courseId: String)
    val tracks = listOf(
      TrackDef(CompilerLanguage.PYTHON, "lang_python"),
      TrackDef(CompilerLanguage.C, "lang_c"),
      TrackDef(CompilerLanguage.CPP, "lang_cpp"),
      TrackDef(CompilerLanguage.JAVA, "lang_java"),
      TrackDef(CompilerLanguage.R, "r_programming"),
      TrackDef(CompilerLanguage.KOTLIN, "lang_kotlin")
    )
    return tracks.map { track ->
      val runs = telemetry.perLanguageTotalRuns[track.lang.id] ?: 0
      val success = telemetry.perLanguageSuccessfulRuns[track.lang.id] ?: 0
      val completedCourse = if (completedCourseIds.contains(track.courseId)) 1 else 0
      // Real mastery score capped at 100%: 10 successful runs or mix of runs + completed course
      val fraction = ((success * 0.10f) + (runs * 0.02f) + (completedCourse * 0.25f)).coerceIn(0f, 1f)
      val level = when {
        fraction >= 0.8f -> "Proficient"
        fraction >= 0.45f -> "Intermediate"
        runs > 0 || completedCourse > 0 -> "Practicing"
        else -> "Not started"
      }
      LanguageSkillStat(
        language = track.lang,
        displayName = track.lang.displayName,
        runsCount = runs,
        successfulRuns = success,
        lessonsCompleted = completedCourse,
        progressFraction = fraction,
        levelLabel = level
      )
    }
  }

  fun computeBadges(
    telemetry: PbrainActivityTelemetry,
    completedCoursesCount: Int,
    skills: List<LanguageSkillStat>
  ): List<ProfileBadgeMilestone> {
    val activeLanguages = skills.count { it.successfulRuns > 0 }
    return listOf(
      ProfileBadgeMilestone(
        id = "first_run",
        title = "First Execution",
        description = "Run your first program cleanly",
        unlocked = telemetry.successfulPrograms >= 1,
        progressLabel = "${telemetry.successfulPrograms.coerceAtMost(1)}/1"
      ),
      ProfileBadgeMilestone(
        id = "code_runner_10",
        title = "Compiler Veteran",
        description = "Execute 10 programs across tracks",
        unlocked = telemetry.totalProgramsExecuted >= 10,
        progressLabel = "${telemetry.totalProgramsExecuted.coerceAtMost(10)}/10"
      ),
      ProfileBadgeMilestone(
        id = "polyglot_3",
        title = "Polyglot Coder",
        description = "Succeed in 3+ languages",
        unlocked = activeLanguages >= 3,
        progressLabel = "${activeLanguages.coerceAtMost(3)}/3"
      ),
      ProfileBadgeMilestone(
        id = "problem_solver_5",
        title = "Problem Solver",
        description = "Solve 5 practice challenges",
        unlocked = telemetry.solvedPracticeIds.size >= 5,
        progressLabel = "${telemetry.solvedPracticeIds.size.coerceAtMost(5)}/5"
      ),
      ProfileBadgeMilestone(
        id = "quiz_master",
        title = "Quiz Explorer",
        description = "Complete 1+ technical quiz",
        unlocked = telemetry.quizAttemptsCount >= 1,
        progressLabel = "${telemetry.quizAttemptsCount.coerceAtMost(1)}/1"
      ),
      ProfileBadgeMilestone(
        id = "course_finisher",
        title = "Track Finisher",
        description = "Complete a structured course",
        unlocked = completedCoursesCount >= 1,
        progressLabel = "${completedCoursesCount.coerceAtMost(1)}/1"
      )
    )
  }
}
