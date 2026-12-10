package com.example.ui.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.backup.StorageAnalyzer
import com.example.data.backup.StorageBackupManager
import com.example.model.BackupSettingsUiState
import com.example.model.BackupSummaryMetadata
import com.example.model.StorageBreakdownUiState
import com.example.model.VerifiedBackupInspection
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class StorageBackupUiState(
  val isLoading: Boolean = true,
  val isBackupWorking: Boolean = false,
  val isRestoreWorking: Boolean = false,
  val isClearingCache: Boolean = false,
  val storageBreakdown: StorageBreakdownUiState = StorageBreakdownUiState(),
  val backupSettings: BackupSettingsUiState = BackupSettingsUiState(),
  val backups: List<BackupSummaryMetadata> = emptyList(),
  val showRestorePickerDialog: Boolean = false,
  val pendingRestoreInspection: VerifiedBackupInspection? = null,
  val statusMessage: String? = null,
  val statusIsError: Boolean = false
)

class StorageBackupViewModel(context: Context) : ViewModel() {

  private val appContext = context.applicationContext
  private val backupManager = StorageBackupManager.getInstance(appContext)

  private val _uiState = MutableStateFlow(StorageBackupUiState())
  val uiState: StateFlow<StorageBackupUiState> = _uiState.asStateFlow()

  init {
    viewModelScope.launch {
      backupManager.settingsFlow.collect { settings ->
        _uiState.update { it.copy(backupSettings = settings) }
      }
    }
    refreshAll()
  }

  fun refreshAll() {
    viewModelScope.launch(Dispatchers.IO) {
      val breakdown = runCatching { StorageAnalyzer.analyzeStorage(appContext) }
        .getOrElse { StorageBreakdownUiState() }
      val backups = runCatching { backupManager.listBackups() }
        .getOrElse { emptyList() }
      val settings = runCatching { backupManager.readSettings() }
        .getOrElse { _uiState.value.backupSettings }
      _uiState.update {
        it.copy(
          isLoading = false,
          storageBreakdown = breakdown,
          backups = backups,
          backupSettings = settings
        )
      }
    }
  }

  fun setAutoBackupEnabled(enabled: Boolean) {
    viewModelScope.launch(Dispatchers.IO) {
      backupManager.setAutoBackupEnabled(enabled)
      _uiState.update {
        it.copy(
          statusMessage = if (enabled) {
            "Automatic local backups enabled"
          } else {
            "Automatic local backups paused"
          },
          statusIsError = false
        )
      }
    }
  }

  fun triggerManualBackup() {
    if (_uiState.value.isBackupWorking) return
    _uiState.update { it.copy(isBackupWorking = true, statusMessage = null) }
    viewModelScope.launch(Dispatchers.IO) {
      val result = backupManager.runManualBackup()
      val breakdown = runCatching { StorageAnalyzer.analyzeStorage(appContext) }
        .getOrElse { _uiState.value.storageBreakdown }
      val backups = runCatching { backupManager.listBackups() }
        .getOrElse { _uiState.value.backups }
      _uiState.update {
        it.copy(
          isBackupWorking = false,
          storageBreakdown = breakdown,
          backups = backups,
          statusMessage = result.message,
          statusIsError = !result.success
        )
      }
    }
  }

  fun openRestorePicker() {
    _uiState.update { it.copy(showRestorePickerDialog = true) }
  }

  fun dismissRestorePicker() {
    _uiState.update { it.copy(showRestorePickerDialog = false) }
  }

  fun inspectBackupForRestore(backup: BackupSummaryMetadata) {
    viewModelScope.launch(Dispatchers.IO) {
      val inspection = backupManager.verifyBackupFile(backup.filePath)
      if (inspection.isValid) {
        _uiState.update {
          it.copy(
            showRestorePickerDialog = false,
            pendingRestoreInspection = inspection
          )
        }
      } else {
        _uiState.update {
          it.copy(
            showRestorePickerDialog = false,
            statusMessage = inspection.errorMessage ?: "Backup verification failed",
            statusIsError = true
          )
        }
      }
    }
  }

  fun inspectExternalBackupUri(uri: Uri) {
    viewModelScope.launch(Dispatchers.IO) {
      val inspection = backupManager.verifyImportedUri(uri)
      if (inspection.isValid) {
        _uiState.update {
          it.copy(
            showRestorePickerDialog = false,
            pendingRestoreInspection = inspection
          )
        }
      } else {
        _uiState.update {
          it.copy(
            showRestorePickerDialog = false,
            statusMessage = inspection.errorMessage ?: "Selected file failed verification",
            statusIsError = true
          )
        }
      }
    }
  }

  fun dismissRestoreVerificationDialog() {
    _uiState.update { it.copy(pendingRestoreInspection = null) }
  }

  fun confirmVerifiedRestore() {
    val inspection = _uiState.value.pendingRestoreInspection ?: return
    if (_uiState.value.isRestoreWorking) return
    _uiState.update { it.copy(isRestoreWorking = true) }
    viewModelScope.launch(Dispatchers.IO) {
      val result = backupManager.restoreFromVerifiedInspection(inspection)
      val breakdown = runCatching { StorageAnalyzer.analyzeStorage(appContext) }
        .getOrElse { _uiState.value.storageBreakdown }
      _uiState.update {
        it.copy(
          isRestoreWorking = false,
          pendingRestoreInspection = null,
          storageBreakdown = breakdown,
          statusMessage = result.message,
          statusIsError = !result.success
        )
      }
    }
  }

  fun clearTemporaryCache() {
    if (_uiState.value.isClearingCache) return
    _uiState.update { it.copy(isClearingCache = true) }
    viewModelScope.launch(Dispatchers.IO) {
      val clearResult = StorageAnalyzer.clearTemporaryCache(appContext)
      val breakdown = runCatching { StorageAnalyzer.analyzeStorage(appContext) }
        .getOrElse { _uiState.value.storageBreakdown }
      val msg = if (clearResult.deletedFilesCount == 0 && clearResult.freedBytes == 0L) {
        "Temporary cache is already clean (saved notes, programs & chats untouched)"
      } else {
        "Cleared ${StorageAnalyzer.formatBytes(clearResult.freedBytes)} across " +
          "${clearResult.deletedFilesCount} temporary cache file(s). Saved data untouched."
      }
      _uiState.update {
        it.copy(
          isClearingCache = false,
          storageBreakdown = breakdown,
          statusMessage = msg,
          statusIsError = false
        )
      }
    }
  }

  fun exportBackupToUri(backup: BackupSummaryMetadata, destinationUri: Uri) {
    viewModelScope.launch(Dispatchers.IO) {
      val result = backupManager.exportBackupToUri(backup.filePath, destinationUri)
      _uiState.update {
        it.copy(
          statusMessage = result.message,
          statusIsError = !result.success
        )
      }
    }
  }

  fun deleteBackupArchive(backup: BackupSummaryMetadata) {
    viewModelScope.launch(Dispatchers.IO) {
      val deleted = backupManager.deleteBackup(backup.filePath)
      val backups = backupManager.listBackups()
      val breakdown = StorageAnalyzer.analyzeStorage(appContext)
      _uiState.update {
        it.copy(
          backups = backups,
          storageBreakdown = breakdown,
          statusMessage = if (deleted) "Deleted backup ${backup.fileName}" else "Could not remove backup",
          statusIsError = !deleted
        )
      }
    }
  }

  fun clearStatusMessage() {
    _uiState.update { it.copy(statusMessage = null) }
  }

  companion object {
    fun factory(context: Context): ViewModelProvider.Factory {
      val appCtx = context.applicationContext
      return object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
          return StorageBackupViewModel(appCtx) as T
        }
      }
    }
  }
}
