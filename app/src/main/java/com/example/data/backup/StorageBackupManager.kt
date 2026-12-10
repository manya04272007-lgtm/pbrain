package com.example.data.backup

import android.content.Context
import android.net.Uri
import com.example.model.BackupOperationResult
import com.example.model.BackupSettingsUiState
import com.example.model.BackupStatusState
import com.example.model.BackupSummaryMetadata
import com.example.model.BackupTriggerType
import com.example.model.RestoreOperationResult
import com.example.model.VerifiedBackupInspection
import java.io.File
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * Coordinates automatic scheduled local snapshots, manual verified backups, and verified
 * deduplicated restores across the Pbrain app lifecycle without paid services.
 */
class StorageBackupManager private constructor(context: Context) {

  private val appContext = context.applicationContext
  private val prefsStore = StorageBackupPreferencesStore(appContext)
  private val repository = StorageBackupRepository(appContext)
  private val mutex = Mutex()

  val settingsFlow: Flow<BackupSettingsUiState> = prefsStore.settingsFlow

  suspend fun readSettings(): BackupSettingsUiState = prefsStore.readSnapshot()

  suspend fun setAutoBackupEnabled(enabled: Boolean) {
    prefsStore.setAutoBackupEnabled(enabled)
  }

  suspend fun listBackups(): List<BackupSummaryMetadata> = repository.listVerifiedBackups()

  suspend fun runManualBackup(): BackupOperationResult = withContext(Dispatchers.IO) {
    mutex.withLock {
      executeVerifiedBackup(BackupTriggerType.MANUAL)
    }
  }

  /**
   * Runs an automatic verified backup if Automatic Backup is enabled and either no verified
   * backup exists yet or [intervalHours] have elapsed since the previous backup.
   */
  suspend fun runAutoBackupIfDue(
    intervalHours: Long = DEFAULT_AUTO_BACKUP_INTERVAL_HOURS,
    nowMillis: Long = System.currentTimeMillis()
  ): BackupOperationResult? = withContext(Dispatchers.IO) {
    mutex.withLock {
      val settings = prefsStore.readSnapshot()
      if (!settings.autoBackupEnabled) return@withLock null

      val existingBackups = repository.listVerifiedBackups()
      val hasVerifiedArchive = existingBackups.any { it.isIntegrityVerified }
      val elapsedMillis = nowMillis - settings.lastBackupTimestampMillis
      val intervalMillis = TimeUnit.HOURS.toMillis(intervalHours.coerceAtLeast(1L))

      if (!hasVerifiedArchive || settings.lastBackupTimestampMillis == 0L || elapsedMillis >= intervalMillis) {
        executeVerifiedBackup(BackupTriggerType.AUTO)
      } else {
        null
      }
    }
  }

  suspend fun verifyBackupFile(filePath: String): VerifiedBackupInspection {
    return repository.verifyBackupFile(File(filePath))
  }

  suspend fun verifyImportedUri(uri: Uri): VerifiedBackupInspection {
    return repository.inspectBackupFromUri(uri)
  }

  suspend fun restoreFromVerifiedInspection(inspection: VerifiedBackupInspection): RestoreOperationResult =
    withContext(Dispatchers.IO) {
      mutex.withLock {
        val archive = inspection.archive
        if (!inspection.isValid || archive == null) {
          val msg = inspection.errorMessage ?: "Backup verification failed; existing data untouched"
          prefsStore.recordBackupOutcome(
            timestampMillis = 0L,
            status = BackupStatusState.ERROR,
            message = msg,
            updateTimestamp = false
          )
          return@withLock RestoreOperationResult(success = false, message = msg)
        }

        val result = repository.restoreFromVerifiedArchive(archive)
        prefsStore.recordBackupOutcome(
          timestampMillis = System.currentTimeMillis(),
          status = if (result.success) BackupStatusState.RESTORED else BackupStatusState.ERROR,
          message = result.message,
          fileName = inspection.summary?.fileName,
          checksumShort = inspection.summary?.sha256Checksum?.take(8),
          updateTimestamp = false
        )
        result
      }
    }

  suspend fun restoreFromJson(rawJson: String): RestoreOperationResult = withContext(Dispatchers.IO) {
    mutex.withLock {
      val result = repository.restoreFromBackupJson(rawJson)
      prefsStore.recordBackupOutcome(
        timestampMillis = System.currentTimeMillis(),
        status = if (result.success) BackupStatusState.RESTORED else BackupStatusState.ERROR,
        message = result.message,
        updateTimestamp = false
      )
      result
    }
  }

  suspend fun exportBackupToUri(filePath: String, destinationUri: Uri): BackupOperationResult {
    return repository.exportBackupToUri(filePath, destinationUri)
  }

  suspend fun deleteBackup(filePath: String): Boolean = mutex.withLock {
    repository.deleteBackupFile(filePath)
  }

  private suspend fun executeVerifiedBackup(triggerType: BackupTriggerType): BackupOperationResult {
    val result = repository.createVerifiedBackup(triggerType)
    if (result.success && result.summary != null) {
      prefsStore.recordBackupOutcome(
        timestampMillis = result.summary.createdAtMillis,
        status = BackupStatusState.VERIFIED,
        message = result.message,
        fileName = result.summary.fileName,
        checksumShort = result.summary.sha256Checksum.take(8),
        updateTimestamp = true
      )
    } else {
      prefsStore.recordBackupOutcome(
        timestampMillis = 0L,
        status = BackupStatusState.ERROR,
        message = result.message,
        updateTimestamp = false
      )
    }
    return result
  }

  companion object {
    const val DEFAULT_AUTO_BACKUP_INTERVAL_HOURS = 12L

    @Volatile
    private var instance: StorageBackupManager? = null

    fun getInstance(context: Context): StorageBackupManager {
      val appCtx = context.applicationContext
      val current = instance
      if (current != null && current.appContext === appCtx) {
        return current
      }
      return synchronized(this) {
        val locked = instance
        if (locked != null && locked.appContext === appCtx) {
          locked
        } else {
          StorageBackupManager(appCtx).also { instance = it }
        }
      }
    }

    fun resetForTest() {
      synchronized(this) {
        instance = null
      }
    }
  }
}
