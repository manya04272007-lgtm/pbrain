package com.example.data.backup

import android.content.Context
import com.example.ai.AiChatHistoryStore
import com.example.data.CourseDataStoresBackupBridge
import com.example.data.InterviewPrepDataStore
import com.example.data.MasteryProgressDataStore
import com.example.data.PbrainProfileDataStore
import com.example.data.cyber.CyberSecurityProgressDataStore
import com.example.data.dsa.DsaNotesProgressDataStore
import com.example.data.mindfresh.MindFreshDataStore
import com.example.data.progressdb.PbrainProgressDatabase
import com.example.data.quizzone.QuizZoneStore
import com.example.model.CacheClearResult
import com.example.model.StorageBreakdownUiState
import com.example.model.StorageCategory
import com.example.model.StorageCategoryUsage
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * Measures real storage consumption across Notes, Saved Programs, Chat History, Other User Data,
 * and Temporary Cache, and safely cleans only disposable cache files without ever deleting user data.
 */
object StorageAnalyzer {

  private const val BACKUPS_DIR_NAME = "backups"
  private const val PLOTS_DIR_NAME = "plots"
  private const val AVATARS_DIR_NAME = "avatars"

  private val moshi: Moshi by lazy {
    Moshi.Builder()
      .addLast(KotlinJsonAdapterFactory())
      .build()
  }

  suspend fun analyzeStorage(context: Context): StorageBreakdownUiState = withContext(Dispatchers.IO) {
    val appCtx = context.applicationContext

    // 1. Measure real item counts & serialized payload footprints per logical category
    val cyberProgress = CyberSecurityProgressDataStore(appCtx).readSnapshot()
    val dsaProgress = DsaNotesProgressDataStore(appCtx).readSnapshot()
    val courseSnapshot = CourseDataStoresBackupBridge(appCtx).readSnapshot()
    val chatSessions = AiChatHistoryStore(appCtx).readSessions()
    val profileBundle = PbrainProfileDataStore(appCtx).readInitialBundle()
    val masterySummary = MasteryProgressDataStore(appCtx).readSnapshot()
    val quizZoneState = QuizZoneStore(appCtx).readSnapshot()
    val mindFreshProgress = MindFreshDataStore(appCtx).readSnapshot()
    val interviewProgress = InterviewPrepDataStore(appCtx).readSnapshot()

    val progressDao = PbrainProgressDatabase.getInstance(appCtx).progressDao()
    val roomTopics = runCatching { progressDao.observeCompletedTopics().first() }.getOrDefault(emptyList())
    val roomQuizzes = runCatching { progressDao.observeQuizScores().first() }.getOrDefault(emptyList())

    // Notes logical bytes & counts
    val notesPayloadBytes = utf8Size(
      moshi.adapter(Any::class.java).toJson(
        mapOf(
          "cyberNotes" to cyberProgress.notes,
          "cyberBookmarks" to cyberProgress.bookmarkedIds.toList(),
          "dsaBookmarks" to dsaProgress.bookmarkedQuestionIds.toList(),
          "dsaCompletedQuestions" to dsaProgress.completedQuestionIds.toList(),
          "dsaCompletedTopics" to dsaProgress.completedTopicIds.toList()
        )
      )
    )
    val notesCount = cyberProgress.notes.size + dsaProgress.bookmarkedQuestionIds.size

    // Programs logical bytes & counts (+ generated plots PNGs)
    val programsPayloadBytes = utf8Size(
      moshi.adapter(Any::class.java).toJson(
        mapOf(
          "programs" to courseSnapshot.savedPrograms,
          "htmlPages" to courseSnapshot.savedHtmlCssPages,
          "dsScripts" to courseSnapshot.savedDataScienceScripts
        )
      )
    )
    val plotsDir = File(appCtx.filesDir, PLOTS_DIR_NAME)
    val plotsFileBytes = directorySizeBytes(plotsDir)
    val plotsFileCount = countFiles(plotsDir)
    val programsCount = courseSnapshot.savedPrograms.size +
      courseSnapshot.savedHtmlCssPages.size +
      courseSnapshot.savedDataScienceScripts.size

    // Chat History logical bytes & counts
    val chatPayloadBytes = utf8Size(
      moshi.adapter(Any::class.java).toJson(chatSessions)
    )
    val chatSessionsCount = chatSessions.size
    val totalChatMessages = chatSessions.sumOf { it.messages.size }

    // Other Data (Profile, Avatars, Course progress, Mastery, QuizZone, MindFresh, InterviewPrep, Room DB)
    val avatarsDir = File(appCtx.filesDir, AVATARS_DIR_NAME)
    val avatarFileBytes = directorySizeBytes(avatarsDir)
    val avatarCount = countFiles(avatarsDir)
    val userProgressDbBytes = measureUserProgressDbBytes(appCtx)
    val otherPayloadBytes = utf8Size(
      moshi.adapter(Any::class.java).toJson(
        mapOf(
          "profile" to profileBundle.profile,
          "telemetry" to profileBundle.telemetry,
          "courseSets" to courseSnapshot.courseSets,
          "mastery" to masterySummary.completedLessonIds.toList(),
          "masteryQuizzes" to masterySummary.quizScores.values.toList(),
          "quizZone" to quizZoneState.history,
          "mindFresh" to mindFreshProgress,
          "interview" to interviewProgress
        )
      )
    ) + userProgressDbBytes + avatarFileBytes

    val otherItemsCount = masterySummary.completedLessonsCount +
      masterySummary.quizzesCompletedCount +
      quizZoneState.history.size +
      roomTopics.size +
      roomQuizzes.size +
      avatarCount

    // 2. Measure actual persisted DataStore disk footprint to capture real protobuf overhead accurately
    val datastoreDir = File(appCtx.filesDir, "datastore")
    val datastoreDiskBytes = directorySizeBytes(datastoreDir)

    val logicalNotes = if (notesCount > 0 || dsaProgress.completedQuestionIds.isNotEmpty() || dsaProgress.completedTopicIds.isNotEmpty()) {
      notesPayloadBytes
    } else 0L
    val logicalPrograms = if (programsCount > 0 || plotsFileBytes > 0L) {
      programsPayloadBytes + plotsFileBytes
    } else 0L
    val logicalChat = if (chatSessionsCount > 0) chatPayloadBytes else 0L
    val logicalOther = otherPayloadBytes

    // Reconcile disk DataStore + DB + Avatars + Plots against logical weights so proportions stay exact
    // while total reflects real storage on device.
    val rawFileTotal = datastoreDiskBytes + userProgressDbBytes + avatarFileBytes + plotsFileBytes
    val logicalTotal = (logicalNotes + logicalPrograms + logicalChat + logicalOther).coerceAtLeast(1L)

    val finalNotesBytes: Long
    val finalProgramsBytes: Long
    val finalChatBytes: Long
    val finalOtherBytes: Long

    if (rawFileTotal > logicalTotal) {
      val overhead = rawFileTotal - logicalTotal
      finalNotesBytes = logicalNotes + (overhead * logicalNotes / logicalTotal)
      finalProgramsBytes = logicalPrograms + (overhead * logicalPrograms / logicalTotal)
      finalChatBytes = logicalChat + (overhead * logicalChat / logicalTotal)
      finalOtherBytes = (rawFileTotal - finalNotesBytes - finalProgramsBytes - finalChatBytes).coerceAtLeast(0L)
    } else {
      finalNotesBytes = logicalNotes
      finalProgramsBytes = logicalPrograms
      finalChatBytes = logicalChat
      finalOtherBytes = logicalOther
    }

    val totalUserDataBytes = finalNotesBytes + finalProgramsBytes + finalChatBytes + finalOtherBytes

    // 3. Measure Temporary Cache & Verified Backup Archives
    val cacheStats = measureCacheFiles(appCtx)
    val backupArchivesBytes = directorySizeBytes(File(appCtx.filesDir, BACKUPS_DIR_NAME))
    val totalUsedBytes = totalUserDataBytes + cacheStats.totalBytes + backupArchivesBytes

    val denom = totalUserDataBytes.coerceAtLeast(1L).toFloat()
    val categories = listOf(
      StorageCategoryUsage(
        category = StorageCategory.NOTES,
        bytes = finalNotesBytes,
        itemCount = notesCount,
        itemLabel = if (notesCount == 1) "1 note / bookmark" else "$notesCount notes & bookmarks",
        fractionOfUserData = (finalNotesBytes / denom).coerceIn(0f, 1f)
      ),
      StorageCategoryUsage(
        category = StorageCategory.PROGRAMS,
        bytes = finalProgramsBytes,
        itemCount = programsCount + plotsFileCount,
        itemLabel = buildString {
          append(if (programsCount == 1) "1 saved program" else "$programsCount saved programs")
          if (plotsFileCount > 0) append(" • $plotsFileCount plot${if (plotsFileCount > 1) "s" else ""}")
        },
        fractionOfUserData = (finalProgramsBytes / denom).coerceIn(0f, 1f)
      ),
      StorageCategoryUsage(
        category = StorageCategory.CHAT_HISTORY,
        bytes = finalChatBytes,
        itemCount = chatSessionsCount,
        itemLabel = "$chatSessionsCount session${if (chatSessionsCount == 1) "" else "s"} ($totalChatMessages msgs)",
        fractionOfUserData = (finalChatBytes / denom).coerceIn(0f, 1f)
      ),
      StorageCategoryUsage(
        category = StorageCategory.OTHER_DATA,
        bytes = finalOtherBytes,
        itemCount = otherItemsCount,
        itemLabel = "$otherItemsCount progress & profile records",
        fractionOfUserData = (finalOtherBytes / denom).coerceIn(0f, 1f)
      )
    )

    StorageBreakdownUiState(
      totalUsedBytes = totalUsedBytes,
      totalUserDataBytes = totalUserDataBytes,
      notesBytes = finalNotesBytes,
      programsBytes = finalProgramsBytes,
      chatHistoryBytes = finalChatBytes,
      otherDataBytes = finalOtherBytes,
      temporaryCacheBytes = cacheStats.totalBytes,
      cacheFileCount = cacheStats.fileCount,
      backupArchivesBytes = backupArchivesBytes,
      notesCount = notesCount,
      programsCount = programsCount,
      chatSessionsCount = chatSessionsCount,
      otherItemsCount = otherItemsCount,
      categories = categories,
      measuredAtMillis = System.currentTimeMillis()
    )
  }

  /**
   * Safely deletes ONLY disposable temporary cache files (cacheDir, codeCacheDir, externalCacheDir,
   * and orphaned .tmp files directly in filesDir excluding backups/datastore/databases/avatars/plots).
   * NEVER deletes saved programs, notes, chat history, backups, or databases.
   */
  suspend fun clearTemporaryCache(context: Context): CacheClearResult = withContext(Dispatchers.IO) {
    val appCtx = context.applicationContext
    var freedBytes = 0L
    var deletedCount = 0
    var failedCount = 0

    val cacheRoots = listOfNotNull(
      appCtx.cacheDir,
      appCtx.codeCacheDir,
      appCtx.externalCacheDir
    ).distinctBy { it.absolutePath }

    cacheRoots.forEach { root ->
      if (root.exists()) {
        val children = root.listFiles().orEmpty()
        children.forEach { child ->
          val result = deleteRecursivelyCounting(child)
          freedBytes += result.freedBytes
          deletedCount += result.deletedFilesCount
          failedCount += result.failedCount
        }
      }
    }

    // Also remove any orphaned *.tmp files directly inside filesDir (never inside protected subdirs)
    val protectedNames = setOf(BACKUPS_DIR_NAME, PLOTS_DIR_NAME, AVATARS_DIR_NAME, "datastore")
    appCtx.filesDir.listFiles().orEmpty().forEach { entry ->
      if (entry.isFile && entry.name.endsWith(".tmp", ignoreCase = true) && !protectedNames.contains(entry.name)) {
        val size = entry.length()
        if (runCatching { entry.delete() }.getOrDefault(false)) {
          freedBytes += size
          deletedCount++
        } else {
          failedCount++
        }
      }
    }

    CacheClearResult(
      freedBytes = freedBytes,
      deletedFilesCount = deletedCount,
      failedCount = failedCount
    )
  }

  private data class CacheStats(val totalBytes: Long, val fileCount: Int)

  private fun measureCacheFiles(context: Context): CacheStats {
    val cacheRoots = listOfNotNull(
      context.cacheDir,
      context.codeCacheDir,
      context.externalCacheDir
    ).distinctBy { it.absolutePath }

    var bytes = 0L
    var count = 0
    cacheRoots.forEach { root ->
      bytes += directorySizeBytes(root)
      count += countFiles(root)
    }

    context.filesDir.listFiles().orEmpty().forEach { entry ->
      if (entry.isFile && entry.name.endsWith(".tmp", ignoreCase = true)) {
        bytes += entry.length()
        count++
      }
    }
    return CacheStats(bytes, count)
  }

  private fun measureUserProgressDbBytes(context: Context): Long {
    val dbFile = context.getDatabasePath("pbrain_user_progress.db")
    val dbDir = dbFile.parentFile ?: return 0L
    if (!dbDir.exists()) return 0L
    return dbDir.listFiles().orEmpty()
      .filter { it.isFile && it.name.startsWith("pbrain_user_progress.db") }
      .sumOf { it.length() }
  }

  private fun deleteRecursivelyCounting(target: File): CacheClearResult {
    if (!target.exists()) return CacheClearResult(0L, 0, 0)
    if (target.isFile) {
      val len = target.length()
      return if (runCatching { target.delete() }.getOrDefault(false)) {
        CacheClearResult(len, 1, 0)
      } else {
        CacheClearResult(0L, 0, 1)
      }
    }
    var freed = 0L
    var deleted = 0
    var failed = 0
    target.listFiles().orEmpty().forEach { child ->
      val res = deleteRecursivelyCounting(child)
      freed += res.freedBytes
      deleted += res.deletedFilesCount
      failed += res.failedCount
    }
    runCatching { target.delete() }
    return CacheClearResult(freed, deleted, failed)
  }

  internal fun directorySizeBytes(dir: File?): Long {
    if (dir == null || !dir.exists()) return 0L
    if (dir.isFile) return dir.length()
    var sum = 0L
    dir.listFiles().orEmpty().forEach { child ->
      sum += if (child.isDirectory) directorySizeBytes(child) else child.length()
    }
    return sum
  }

  private fun countFiles(dir: File?): Int {
    if (dir == null || !dir.exists()) return 0
    if (dir.isFile) return 1
    var count = 0
    dir.listFiles().orEmpty().forEach { child ->
      count += if (child.isDirectory) countFiles(child) else 1
    }
    return count
  }

  private fun utf8Size(text: String?): Long {
    if (text.isNullOrEmpty() || text == "{}" || text == "[]") return 0L
    return text.toByteArray(Charsets.UTF_8).size.toLong()
  }

  fun formatBytes(bytes: Long): String {
    val safe = bytes.coerceAtLeast(0L)
    return when {
      safe < 1024L -> "$safe B"
      safe < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", safe / 1024.0)
      safe < 1024L * 1024L * 1024L -> String.format(Locale.US, "%.2f MB", safe / (1024.0 * 1024.0))
      else -> String.format(Locale.US, "%.2f GB", safe / (1024.0 * 1024.0 * 1024.0))
    }
  }
}
