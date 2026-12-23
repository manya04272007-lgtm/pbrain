package com.example.data.backup

import android.content.Context
import android.net.Uri
import com.example.ai.AiChatHistoryStore
import com.example.data.CourseDataStoresBackupBridge
import com.example.data.InterviewPrepDataStore
import com.example.data.MasteryProgressDataStore
import com.example.data.MasteryProgressTracker
import com.example.data.PbrainActivityTracker
import com.example.data.PbrainProfileDataStore
import com.example.data.cyber.CyberSecurityProgressDataStore
import com.example.data.dsa.DsaNotesProgressDataStore
import com.example.data.mindfresh.MindFreshDataStore
import com.example.data.progressdb.CompletedTopicEntity
import com.example.data.progressdb.PbrainProgressDatabase
import com.example.data.progressdb.ProgressTargetType
import com.example.data.progressdb.QuizScoreEntity
import com.example.data.quizzone.QuizZoneStore
import com.example.model.BackupOperationResult
import com.example.model.BackupSummaryMetadata
import com.example.model.BackupTriggerType
import com.example.model.CyberSecurityBackupDto
import com.example.model.CyberSecurityProgress
import com.example.model.DsaNotesBackupDto
import com.example.model.DsaNotesProgress
import com.example.model.MasteryBackupDto
import com.example.model.PbrainBackupArchive
import com.example.model.PbrainBackupPayload
import com.example.model.ProfileBackupDto
import com.example.model.RecentActivityBackupDto
import com.example.model.RestoreOperationResult
import com.example.model.RoomCompletedTopicBackupDto
import com.example.model.RoomQuizScoreBackupDto
import com.example.model.VerifiedBackupInspection
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.io.File
import java.security.MessageDigest
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

/**
 * Free, verified local-snapshot and SAF JSON backup/restore repository.
 * Writes backups atomically via temporary staging files with SHA-256 checksum verification,
 * verifies integrity before restoring, and deduplicates all merged user records.
 */
class StorageBackupRepository(context: Context) {

  private val appContext = context.applicationContext

  private val moshi: Moshi = Moshi.Builder()
    .addLast(KotlinJsonAdapterFactory())
    .build()

  private val archiveAdapter = moshi.adapter(PbrainBackupArchive::class.java)
  private val payloadAdapter = moshi.adapter(PbrainBackupPayload::class.java)

  fun backupsDirectory(): File = File(appContext.filesDir, BACKUPS_DIR_NAME).apply { mkdirs() }

  suspend fun createVerifiedBackup(triggerType: BackupTriggerType): BackupOperationResult =
    withContext(Dispatchers.IO) {
      var tempFile: File? = null
      try {
        val now = System.currentTimeMillis()
        val shortId = UUID.randomUUID().toString().replace("-", "").take(6)
        val backupId = "bk_${now}_$shortId"
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(now))
        val targetFileName = "pbrain_backup_${stamp}_$shortId.json"

        val payload = gatherBackupPayload()
        val canonicalPayloadJson = payloadAdapter.toJson(payload)
        val checksum = sha256Hex(canonicalPayloadJson)

        val archive = PbrainBackupArchive(
          formatVersion = PbrainBackupArchive.CURRENT_FORMAT_VERSION,
          appId = appContext.packageName,
          backupId = backupId,
          createdAtMillis = now,
          triggerType = triggerType.name,
          sha256Checksum = checksum,
          payload = payload
        )
        val archiveJson = archiveAdapter.toJson(archive)

        val dir = backupsDirectory()
        tempFile = File(dir, ".staging_$backupId.tmp")
        tempFile.writeText(archiveJson, Charsets.UTF_8)

        // Verify staged file reads back cleanly and matches checksum before committing
        val stagedContent = tempFile.readText(Charsets.UTF_8)
        val inspection = verifyBackupJson(
          rawJson = stagedContent,
          fileNameOverride = targetFileName,
          filePathOverride = File(dir, targetFileName).absolutePath,
          fileSizeOverride = tempFile.length()
        )
        if (!inspection.isValid || inspection.summary == null) {
          runCatching { tempFile.delete() }
          return@withContext BackupOperationResult(
            success = false,
            message = inspection.errorMessage ?: "Backup verification failed before saving"
          )
        }

        val finalFile = File(dir, targetFileName)
        if (!tempFile.renameTo(finalFile)) {
          finalFile.writeText(stagedContent, Charsets.UTF_8)
          runCatching { tempFile.delete() }
        }

        // Verify final file exists & matches expected length
        if (!finalFile.exists() || finalFile.length() == 0L) {
          return@withContext BackupOperationResult(
            success = false,
            message = "Failed to finalize verified backup archive"
          )
        }

        pruneOldBackups(dir)

        val finalSummary = inspection.summary.copy(
          fileName = finalFile.name,
          filePath = finalFile.absolutePath,
          sizeBytes = finalFile.length()
        )
        BackupOperationResult(
          success = true,
          message = "Verified ${triggerType.label.lowercase()} backup saved (${StorageAnalyzer.formatBytes(finalFile.length())})",
          summary = finalSummary
        )
      } catch (t: Throwable) {
        tempFile?.let { runCatching { it.delete() } }
        BackupOperationResult(
          success = false,
          message = t.message?.takeIf { it.isNotBlank() } ?: "Backup failed unexpectedly"
        )
      }
    }

  suspend fun listVerifiedBackups(): List<BackupSummaryMetadata> = withContext(Dispatchers.IO) {
    val dir = backupsDirectory()
    dir.listFiles().orEmpty()
      .filter { it.isFile && it.name.endsWith(".json") && !it.name.startsWith(".") }
      .sortedByDescending { it.lastModified() }
      .mapNotNull { file ->
        val raw = runCatching { file.readText(Charsets.UTF_8) }.getOrNull() ?: return@mapNotNull null
        val inspection = verifyBackupJson(
          rawJson = raw,
          fileNameOverride = file.name,
          filePathOverride = file.absolutePath,
          fileSizeOverride = file.length()
        )
        if (inspection.isValid && inspection.summary != null) {
          inspection.summary
        } else {
          // Expose corrupted archive transparently as unverified so user can delete or inspect
          runCatching { archiveAdapter.fromJson(raw) }.getOrNull()?.let { parsed ->
            BackupSummaryMetadata(
              backupId = parsed.backupId.ifBlank { file.nameWithoutExtension },
              fileName = file.name,
              filePath = file.absolutePath,
              createdAtMillis = parsed.createdAtMillis.takeIf { it > 0L } ?: file.lastModified(),
              triggerType = runCatching { BackupTriggerType.valueOf(parsed.triggerType) }
                .getOrDefault(BackupTriggerType.MANUAL),
              sizeBytes = file.length(),
              sha256Checksum = parsed.sha256Checksum,
              notesCount = parsed.payload?.cyberSecuritySection?.notes?.size ?: 0,
              programsCount = parsed.payload?.savedPrograms?.size ?: 0,
              chatSessionsCount = parsed.payload?.chatSessions?.size ?: 0,
              progressItemsCount = 0,
              isIntegrityVerified = false
            )
          }
        }
      }
      .sortedByDescending { it.createdAtMillis }
  }

  suspend fun verifyBackupFile(file: File): VerifiedBackupInspection = withContext(Dispatchers.IO) {
    if (!file.exists() || !file.isFile) {
      return@withContext VerifiedBackupInspection(
        isValid = false,
        errorMessage = "Backup file not found"
      )
    }
    val raw = runCatching { file.readText(Charsets.UTF_8) }.getOrElse {
      return@withContext VerifiedBackupInspection(
        isValid = false,
        errorMessage = "Could not read backup file: ${it.message}"
      )
    }
    verifyBackupJson(
      rawJson = raw,
      fileNameOverride = file.name,
      filePathOverride = file.absolutePath,
      fileSizeOverride = file.length()
    )
  }

  suspend fun inspectBackupFromUri(uri: Uri): VerifiedBackupInspection = withContext(Dispatchers.IO) {
    val raw = runCatching {
      appContext.contentResolver.openInputStream(uri)?.use { stream ->
        stream.bufferedReader(Charsets.UTF_8).readText()
      }
    }.getOrNull()

    if (raw.isNullOrBlank()) {
      return@withContext VerifiedBackupInspection(
        isValid = false,
        errorMessage = "Selected file is empty or unreadable"
      )
    }
    verifyBackupJson(
      rawJson = raw,
      fileNameOverride = uri.lastPathSegment?.substringAfterLast('/') ?: "imported_backup.json",
      filePathOverride = uri.toString(),
      fileSizeOverride = raw.toByteArray(Charsets.UTF_8).size.toLong()
    )
  }

  suspend fun exportBackupToUri(filePath: String, destinationUri: Uri): BackupOperationResult =
    withContext(Dispatchers.IO) {
      val source = File(filePath)
      val inspection = verifyBackupFile(source)
      if (!inspection.isValid) {
        return@withContext BackupOperationResult(
          success = false,
          message = inspection.errorMessage ?: "Cannot export unverified backup"
        )
      }
      val bytes = source.readBytes()
      val written = runCatching {
        appContext.contentResolver.openOutputStream(destinationUri)?.use { out ->
          out.write(bytes)
          out.flush()
        } != null
      }.getOrDefault(false)

      if (written) {
        BackupOperationResult(
          success = true,
          message = "Exported verified backup (${StorageAnalyzer.formatBytes(bytes.size.toLong())})",
          summary = inspection.summary
        )
      } else {
        BackupOperationResult(
          success = false,
          message = "Unable to write backup file to selected destination"
        )
      }
    }

  suspend fun deleteBackupFile(filePath: String): Boolean = withContext(Dispatchers.IO) {
    val file = File(filePath)
    val backupsRoot = backupsDirectory().canonicalPath
    val targetCanonical = runCatching { file.canonicalPath }.getOrNull() ?: return@withContext false
    if (!targetCanonical.startsWith(backupsRoot)) return@withContext false
    runCatching { file.delete() }.getOrDefault(false)
  }

  fun verifyBackupJson(
    rawJson: String,
    fileNameOverride: String = "backup.json",
    filePathOverride: String = "",
    fileSizeOverride: Long? = null
  ): VerifiedBackupInspection {
    if (rawJson.isBlank()) {
      return VerifiedBackupInspection(isValid = false, errorMessage = "Backup content is empty")
    }
    val archive = runCatching { archiveAdapter.fromJson(rawJson) }.getOrNull()
      ?: return VerifiedBackupInspection(isValid = false, errorMessage = "Invalid backup JSON format")

    if (archive.formatVersion != PbrainBackupArchive.CURRENT_FORMAT_VERSION) {
      return VerifiedBackupInspection(
        isValid = false,
        errorMessage = "Unsupported backup format version (${archive.formatVersion})"
      )
    }

    val payload = archive.payload
      ?: return VerifiedBackupInspection(isValid = false, errorMessage = "Backup payload is missing")

    if (archive.sha256Checksum.isBlank()) {
      return VerifiedBackupInspection(isValid = false, errorMessage = "Backup checksum is missing")
    }

    val recomputedChecksum = sha256Hex(payloadAdapter.toJson(payload))
    if (!recomputedChecksum.equals(archive.sha256Checksum.trim(), ignoreCase = true)) {
      return VerifiedBackupInspection(
        isValid = false,
        errorMessage = "Backup checksum verification failed (file may be modified or corrupted)"
      )
    }

    val notesCount = payload.cyberSecuritySection.notes.size +
      payload.dsaNotesSection.bookmarkedQuestionIds.size
    val programsCount = payload.savedPrograms.size +
      payload.savedHtmlCssPages.size +
      payload.savedDataScienceScripts.size
    val chatCount = payload.chatSessions.size
    val progressCount = payload.masterySection.completedLessonIds.size +
      payload.masterySection.quizScores.size +
      payload.roomCompletedTopics.size +
      payload.roomQuizScores.size +
      payload.quizZoneHistory.size

    val summary = BackupSummaryMetadata(
      backupId = archive.backupId.ifBlank { fileNameOverride },
      fileName = fileNameOverride,
      filePath = filePathOverride,
      createdAtMillis = archive.createdAtMillis,
      triggerType = runCatching { BackupTriggerType.valueOf(archive.triggerType) }
        .getOrDefault(BackupTriggerType.MANUAL),
      sizeBytes = fileSizeOverride ?: rawJson.toByteArray(Charsets.UTF_8).size.toLong(),
      sha256Checksum = recomputedChecksum,
      notesCount = notesCount,
      programsCount = programsCount,
      chatSessionsCount = chatCount,
      progressItemsCount = progressCount,
      isIntegrityVerified = true
    )

    return VerifiedBackupInspection(
      isValid = true,
      summary = summary,
      archive = archive
    )
  }

  /**
   * Verifies the backup archive first; aborts cleanly on verification failure without modifying
   * any existing data. Merges all notes, saved programs, chat history, progress, and Room records
   * with strict duplicate prevention.
   */
  suspend fun restoreFromBackupFile(file: File): RestoreOperationResult = withContext(Dispatchers.IO) {
    val inspection = verifyBackupFile(file)
    if (!inspection.isValid || inspection.archive == null) {
      return@withContext RestoreOperationResult(
        success = false,
        message = inspection.errorMessage ?: "Backup verification failed; existing data untouched"
      )
    }
    restoreFromVerifiedArchive(inspection.archive)
  }

  suspend fun restoreFromBackupJson(rawJson: String): RestoreOperationResult = withContext(Dispatchers.IO) {
    val inspection = verifyBackupJson(rawJson)
    if (!inspection.isValid || inspection.archive == null) {
      return@withContext RestoreOperationResult(
        success = false,
        message = inspection.errorMessage ?: "Backup verification failed; existing data untouched"
      )
    }
    restoreFromVerifiedArchive(inspection.archive)
  }

  suspend fun restoreFromVerifiedArchive(archive: PbrainBackupArchive): RestoreOperationResult =
    withContext(Dispatchers.IO) {
      val canonicalCheck = archive.payload?.let { sha256Hex(payloadAdapter.toJson(it)) }
      if (archive.payload == null ||
        canonicalCheck == null ||
        !canonicalCheck.equals(archive.sha256Checksum.trim(), ignoreCase = true)
      ) {
        return@withContext RestoreOperationResult(
          success = false,
          message = "Integrity verification failed; existing data was not modified"
        )
      }

      val payload = archive.payload
      var duplicatesSkipped = 0
      var restoredProgressCount = 0

      // 1. Cyber Security Notes & Progress
      val cyberIncoming = CyberSecurityProgress(
        completedConceptIds = payload.cyberSecuritySection.completedConceptIds.toSet(),
        completedToolIds = payload.cyberSecuritySection.completedToolIds.toSet(),
        completedLinuxIds = payload.cyberSecuritySection.completedLinuxIds.toSet(),
        completedNetworkIds = payload.cyberSecuritySection.completedNetworkIds.toSet(),
        completedCryptoIds = payload.cyberSecuritySection.completedCryptoIds.toSet(),
        completedPythonLabIds = payload.cyberSecuritySection.completedPythonLabIds.toSet(),
        solvedPracticeIds = payload.cyberSecuritySection.solvedPracticeIds.toSet(),
        quizSelections = payload.cyberSecuritySection.quizSelections,
        quizSubmittedIds = payload.cyberSecuritySection.quizSubmittedIds.toSet(),
        bestQuizPercent = payload.cyberSecuritySection.bestQuizPercent,
        reviewedVivaIds = payload.cyberSecuritySection.reviewedVivaIds.toSet(),
        reviewedInterviewIds = payload.cyberSecuritySection.reviewedInterviewIds.toSet(),
        notes = payload.cyberSecuritySection.notes,
        bookmarkedIds = payload.cyberSecuritySection.bookmarkedIds.toSet()
      )
      val (restoredCyberNotes, skippedCyberNotes) =
        CyberSecurityProgressDataStore(appContext).restoreMergedProgress(cyberIncoming)
      duplicatesSkipped += skippedCyberNotes

      // 2. DSA Notes & Bookmarks
      val dsaAdded = DsaNotesProgressDataStore(appContext).restoreMergedProgress(
        DsaNotesProgress(
          completedQuestionIds = payload.dsaNotesSection.completedQuestionIds.toSet(),
          bookmarkedQuestionIds = payload.dsaNotesSection.bookmarkedQuestionIds.toSet(),
          completedTopicIds = payload.dsaNotesSection.completedTopicIds.toSet()
        )
      )
      val restoredNotesTotal = restoredCyberNotes + payload.dsaNotesSection.bookmarkedQuestionIds.size
        .coerceAtMost(dsaAdded)
      restoredProgressCount += dsaAdded

      // 3. Saved Programs, Scripts, HTML/CSS pages & Course Sets
      val (restoredPrograms, skippedPrograms) = CourseDataStoresBackupBridge(appContext).restoreMerged(
        com.example.data.CourseDataStoresBackupSnapshot(
          savedPrograms = payload.savedPrograms,
          savedHtmlCssPages = payload.savedHtmlCssPages,
          savedDataScienceScripts = payload.savedDataScienceScripts,
          courseSets = payload.courseSetsSection
        )
      )
      duplicatesSkipped += skippedPrograms

      // 4. AI Chat History
      val (restoredChats, skippedChats) =
        AiChatHistoryStore(appContext).restoreMergedSessions(payload.chatSessions)
      duplicatesSkipped += skippedChats

      // 5. Mastery Progress
      val masteryAdded = MasteryProgressDataStore(appContext).restoreMergedState(
        incomingLessons = payload.masterySection.completedLessonIds.toSet(),
        incomingQuizScores = payload.masterySection.quizScores
      )
      restoredProgressCount += masteryAdded
      MasteryProgressTracker.reloadFromStore()

      // 6. Profile & Telemetry
      PbrainProfileDataStore(appContext).restoreMergedBackup(payload.profileSection)
      PbrainActivityTracker.reloadFromStore()

      // 7. Quiz Zone, MindFresh, Interview Prep
      val (quizAdded, quizSkipped) = QuizZoneStore(appContext).restoreMergedState(
        incomingHistory = payload.quizZoneHistory,
        incomingInProgress = payload.quizZoneInProgress
      )
      restoredProgressCount += quizAdded
      duplicatesSkipped += quizSkipped
      restoredProgressCount += MindFreshDataStore(appContext).restoreMergedProgress(payload.mindFreshProgress)
      restoredProgressCount += InterviewPrepDataStore(appContext).restoreMergedProgress(payload.interviewPrepProgress)

      // 8. Room Progress Database (strict deduplication via PK + max score merge)
      val progressDao = PbrainProgressDatabase.getInstance(appContext).progressDao()
      val existingTopicKeys = progressDao.observeCompletedTopics().first().map { it.topicKey }.toSet()
      val newTopicEntities = payload.roomCompletedTopics
        .filter { !existingTopicKeys.contains(it.topicKey) }
        .map { dto ->
          CompletedTopicEntity(
            topicKey = dto.topicKey,
            targetType = runCatching { ProgressTargetType.valueOf(dto.targetTypeName) }
              .getOrDefault(ProgressTargetType.COURSE),
            parentId = dto.parentId,
            itemId = dto.itemId,
            title = dto.title,
            completedAtMillis = dto.completedAtMillis
          )
        }
      duplicatesSkipped += (payload.roomCompletedTopics.size - newTopicEntities.size).coerceAtLeast(0)
      if (newTopicEntities.isNotEmpty()) {
        progressDao.insertCompletedTopicsIgnore(newTopicEntities)
        restoredProgressCount += newTopicEntities.size
      }

      payload.roomQuizScores.forEach { dto ->
        val existing = progressDao.getQuizScoreByKey(dto.quizKey)
        if (existing == null) {
          progressDao.upsertQuizScore(
            QuizScoreEntity(
              quizKey = dto.quizKey,
              targetType = runCatching { ProgressTargetType.valueOf(dto.targetTypeName) }
                .getOrDefault(ProgressTargetType.GENERAL_QUIZ),
              targetId = dto.targetId,
              title = dto.title,
              bestScorePercent = dto.bestScorePercent,
              latestScorePercent = dto.latestScorePercent,
              correctAnswers = dto.correctAnswers,
              totalQuestions = dto.totalQuestions.coerceAtLeast(1),
              attemptsCount = dto.attemptsCount.coerceAtLeast(1),
              lastAttemptAtMillis = dto.lastAttemptAtMillis
            )
          )
          restoredProgressCount++
        } else {
          val mergedBest = maxOf(existing.bestScorePercent, dto.bestScorePercent)
          val mergedAttempts = maxOf(existing.attemptsCount, dto.attemptsCount)
          if (mergedBest > existing.bestScorePercent || mergedAttempts > existing.attemptsCount) {
            progressDao.upsertQuizScore(
              existing.copy(
                bestScorePercent = mergedBest,
                attemptsCount = mergedAttempts,
                lastAttemptAtMillis = maxOf(existing.lastAttemptAtMillis, dto.lastAttemptAtMillis)
              )
            )
          }
          duplicatesSkipped++
        }
      }

      val summaryMsg = buildString {
        append("Verified restore complete: ")
        append("$restoredNotesTotal notes, $restoredPrograms programs, $restoredChats chats")
        if (duplicatesSkipped > 0) {
          append(" ($duplicatesSkipped duplicate entries prevented)")
        }
      }

      RestoreOperationResult(
        success = true,
        message = summaryMsg,
        restoredNotesCount = restoredNotesTotal,
        restoredProgramsCount = restoredPrograms,
        restoredChatsCount = restoredChats,
        restoredProgressItemsCount = restoredProgressCount,
        duplicatesSkippedCount = duplicatesSkipped
      )
    }

  private suspend fun gatherBackupPayload(): PbrainBackupPayload {
    val cyber = CyberSecurityProgressDataStore(appContext).readSnapshot()
    val dsa = DsaNotesProgressDataStore(appContext).readSnapshot()
    val courseSnapshot = CourseDataStoresBackupBridge(appContext).readSnapshot()
    val chatSessions = AiChatHistoryStore(appContext).readSessions()
    val profileBundle = PbrainProfileDataStore(appContext).readInitialBundle()
    val mastery = MasteryProgressDataStore(appContext).readSnapshot()
    val quizZone = QuizZoneStore(appContext).readSnapshot()
    val mindFresh = MindFreshDataStore(appContext).readSnapshot()
    val interviewPrep = InterviewPrepDataStore(appContext).readSnapshot()

    val progressDao = PbrainProgressDatabase.getInstance(appContext).progressDao()
    val roomTopics = runCatching { progressDao.observeCompletedTopics().first() }.getOrDefault(emptyList())
    val roomQuizzes = runCatching { progressDao.observeQuizScores().first() }.getOrDefault(emptyList())

    val profileDto = ProfileBackupDto(
      userId = profileBundle.profile.userId,
      name = profileBundle.profile.name,
      college = profileBundle.profile.college,
      degree = profileBundle.profile.degree,
      email = profileBundle.profile.email,
      bio = profileBundle.profile.bio,
      targetRole = profileBundle.profile.targetRole,
      learningGoal = profileBundle.profile.learningGoal,
      themeModeName = profileBundle.themeMode.name,
      defaultCompilerLanguageId = profileBundle.accountSettings.defaultCompilerLanguage.id,
      autoSaveCodeHistory = profileBundle.accountSettings.autoSaveCodeHistory,
      dailyPracticeReminders = profileBundle.accountSettings.dailyPracticeReminders,
      hideEmailInHeader = profileBundle.privacySettings.hideEmailInHeader,
      privateActivityMode = profileBundle.privacySettings.privateActivityMode,
      analyticsTelemetryEnabled = profileBundle.privacySettings.analyticsTelemetryEnabled,
      totalProgramsExecuted = profileBundle.telemetry.totalProgramsExecuted,
      successfulPrograms = profileBundle.telemetry.successfulPrograms,
      failedPrograms = profileBundle.telemetry.failedPrograms,
      totalPracticeSeconds = profileBundle.telemetry.totalPracticeSeconds,
      perLanguageTotalRuns = profileBundle.telemetry.perLanguageTotalRuns,
      perLanguageSuccessfulRuns = profileBundle.telemetry.perLanguageSuccessfulRuns,
      activeDatesIso = profileBundle.telemetry.activeDatesIso.sorted(),
      quizAttemptsCount = profileBundle.telemetry.quizAttemptsCount,
      quizScoreSumPercent = profileBundle.telemetry.quizScoreSumPercent,
      solvedPracticeIds = profileBundle.telemetry.solvedPracticeIds.sorted(),
      bugHunterSolvedIds = profileBundle.telemetry.bugHunterSolvedIds.sorted(),
      outputMasterSolvedIds = profileBundle.telemetry.outputMasterSolvedIds.sorted(),
      recentActivity = profileBundle.telemetry.recentActivity.map {
        RecentActivityBackupDto(
          id = it.id,
          title = it.title,
          languageId = it.languageId,
          languageLabel = it.languageLabel,
          statusName = it.status.name,
          durationSeconds = it.durationSeconds,
          detail = it.detail,
          timestampMillis = it.timestampMillis
        )
      }
    )

    val cyberDto = CyberSecurityBackupDto(
      completedConceptIds = cyber.completedConceptIds.sorted(),
      completedToolIds = cyber.completedToolIds.sorted(),
      completedLinuxIds = cyber.completedLinuxIds.sorted(),
      completedNetworkIds = cyber.completedNetworkIds.sorted(),
      completedCryptoIds = cyber.completedCryptoIds.sorted(),
      completedPythonLabIds = cyber.completedPythonLabIds.sorted(),
      solvedPracticeIds = cyber.solvedPracticeIds.sorted(),
      quizSelections = cyber.quizSelections,
      quizSubmittedIds = cyber.quizSubmittedIds.sorted(),
      bestQuizPercent = cyber.bestQuizPercent,
      reviewedVivaIds = cyber.reviewedVivaIds.sorted(),
      reviewedInterviewIds = cyber.reviewedInterviewIds.sorted(),
      notes = cyber.notes,
      bookmarkedIds = cyber.bookmarkedIds.sorted()
    )

    val dsaDto = DsaNotesBackupDto(
      completedQuestionIds = dsa.completedQuestionIds.sorted(),
      bookmarkedQuestionIds = dsa.bookmarkedQuestionIds.sorted(),
      completedTopicIds = dsa.completedTopicIds.sorted()
    )

    return PbrainBackupPayload(
      profileSection = profileDto,
      cyberSecuritySection = cyberDto,
      dsaNotesSection = dsaDto,
      savedPrograms = courseSnapshot.savedPrograms,
      savedHtmlCssPages = courseSnapshot.savedHtmlCssPages,
      savedDataScienceScripts = courseSnapshot.savedDataScienceScripts,
      chatSessions = chatSessions,
      masterySection = MasteryBackupDto(
        completedLessonIds = mastery.completedLessonIds.sorted(),
        quizScores = mastery.quizScores.values.sortedBy { it.quizId }
      ),
      courseSetsSection = courseSnapshot.courseSets,
      quizZoneHistory = quizZone.history,
      quizZoneInProgress = quizZone.inProgressSession,
      mindFreshProgress = mindFresh,
      interviewPrepProgress = interviewPrep,
      roomCompletedTopics = roomTopics.map {
        RoomCompletedTopicBackupDto(
          topicKey = it.topicKey,
          targetTypeName = it.targetType.name,
          parentId = it.parentId,
          itemId = it.itemId,
          title = it.title,
          completedAtMillis = it.completedAtMillis
        )
      },
      roomQuizScores = roomQuizzes.map {
        RoomQuizScoreBackupDto(
          quizKey = it.quizKey,
          targetTypeName = it.targetType.name,
          targetId = it.targetId,
          title = it.title,
          bestScorePercent = it.bestScorePercent,
          latestScorePercent = it.latestScorePercent,
          correctAnswers = it.correctAnswers,
          totalQuestions = it.totalQuestions,
          attemptsCount = it.attemptsCount,
          lastAttemptAtMillis = it.lastAttemptAtMillis
        )
      }
    )
  }

  private fun pruneOldBackups(dir: File) {
    val files = dir.listFiles().orEmpty()
      .filter { it.isFile && it.name.endsWith(".json") && !it.name.startsWith(".") }
      .sortedByDescending { it.lastModified() }
    if (files.size > MAX_LOCAL_BACKUPS) {
      files.drop(MAX_LOCAL_BACKUPS).forEach { old ->
        runCatching { old.delete() }
      }
    }
  }

  private fun sha256Hex(input: String): String {
    val bytes = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
    return bytes.joinToString("") { "%02x".format(it) }
  }

  companion object {
    const val BACKUPS_DIR_NAME = "backups"
    const val MAX_LOCAL_BACKUPS = 10
  }
}
