package com.example.data.backup

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.BackupSettingsUiState
import com.example.model.BackupStatusState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

internal val Context.storageBackupPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
  name = "pbrain_storage_backup_prefs"
)

class StorageBackupPreferencesStore(context: Context) {

  private val appContext = context.applicationContext

  private object Keys {
    val AUTO_BACKUP_ENABLED = booleanPreferencesKey("auto_backup_enabled")
    val LAST_BACKUP_TIMESTAMP_MILLIS = longPreferencesKey("last_backup_timestamp_millis")
    val LAST_BACKUP_STATUS = stringPreferencesKey("last_backup_status")
    val LAST_BACKUP_MESSAGE = stringPreferencesKey("last_backup_message")
    val LAST_BACKUP_FILE_NAME = stringPreferencesKey("last_backup_file_name")
    val LAST_BACKUP_CHECKSUM_SHORT = stringPreferencesKey("last_backup_checksum_short")
  }

  val settingsFlow: Flow<BackupSettingsUiState> = appContext.storageBackupPrefsDataStore.data.map { prefs ->
    val status = prefs[Keys.LAST_BACKUP_STATUS]
      ?.let { raw -> runCatching { BackupStatusState.valueOf(raw) }.getOrNull() }
      ?: BackupStatusState.IDLE
    BackupSettingsUiState(
      autoBackupEnabled = prefs[Keys.AUTO_BACKUP_ENABLED] ?: true,
      lastBackupTimestampMillis = prefs[Keys.LAST_BACKUP_TIMESTAMP_MILLIS] ?: 0L,
      lastBackupStatus = status,
      lastBackupMessage = prefs[Keys.LAST_BACKUP_MESSAGE] ?: "No backup created yet",
      lastBackupFileName = prefs[Keys.LAST_BACKUP_FILE_NAME],
      lastBackupChecksumShort = prefs[Keys.LAST_BACKUP_CHECKSUM_SHORT]
    )
  }

  suspend fun readSnapshot(): BackupSettingsUiState = settingsFlow.first()

  suspend fun setAutoBackupEnabled(enabled: Boolean) {
    appContext.storageBackupPrefsDataStore.edit { prefs ->
      prefs[Keys.AUTO_BACKUP_ENABLED] = enabled
    }
  }

  suspend fun recordBackupOutcome(
    timestampMillis: Long,
    status: BackupStatusState,
    message: String,
    fileName: String? = null,
    checksumShort: String? = null,
    updateTimestamp: Boolean = true
  ) {
    appContext.storageBackupPrefsDataStore.edit { prefs ->
      if (updateTimestamp && timestampMillis > 0L) {
        prefs[Keys.LAST_BACKUP_TIMESTAMP_MILLIS] = timestampMillis
      }
      prefs[Keys.LAST_BACKUP_STATUS] = status.name
      prefs[Keys.LAST_BACKUP_MESSAGE] = message
      if (!fileName.isNullOrBlank()) {
        prefs[Keys.LAST_BACKUP_FILE_NAME] = fileName
      }
      if (!checksumShort.isNullOrBlank()) {
        prefs[Keys.LAST_BACKUP_CHECKSUM_SHORT] = checksumShort
      }
    }
  }
}
