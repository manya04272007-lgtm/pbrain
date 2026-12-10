package com.example.ui.screens

import android.text.format.DateUtils
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Backup
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.backup.StorageAnalyzer
import com.example.model.BackupSettingsUiState
import com.example.model.BackupStatusState
import com.example.model.BackupSummaryMetadata
import com.example.model.BackupTriggerType
import com.example.model.StorageBreakdownUiState
import com.example.model.StorageCategory
import com.example.model.StorageCategoryUsage
import com.example.model.VerifiedBackupInspection
import com.example.ui.components.PbrainAdaptiveWorkspace
import com.example.ui.components.PbrainLogoMark
import com.example.ui.components.PbrainWindowWidthClass
import com.example.ui.components.pbrainHeaderLogoSize
import com.example.ui.viewmodel.StorageBackupUiState
import com.example.ui.viewmodel.StorageBackupViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StorageBackupScreen(
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
  storageBackupViewModel: StorageBackupViewModel = viewModel(
    factory = StorageBackupViewModel.factory(LocalContext.current)
  )
) {
  BackHandler { onNavigateBack() }

  val uiState by storageBackupViewModel.uiState.collectAsStateWithLifecycle()
  val snackbarHostState = remember { SnackbarHostState() }
  var pendingExportBackup by remember { mutableStateOf<BackupSummaryMetadata?>(null) }

  LaunchedEffect(uiState.statusMessage) {
    val msg = uiState.statusMessage
    if (!msg.isNullOrBlank()) {
      snackbarHostState.showSnackbar(msg)
      storageBackupViewModel.clearStatusMessage()
    }
  }

  val exportLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("application/json")
  ) { uri ->
    val target = pendingExportBackup
    pendingExportBackup = null
    if (uri != null && target != null) {
      storageBackupViewModel.exportBackupToUri(target, uri)
    }
  }

  val importLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.OpenDocument()
  ) { uri ->
    if (uri != null) {
      storageBackupViewModel.inspectExternalBackupUri(uri)
    }
  }

  PbrainAdaptiveWorkspace(
    currentScreen = com.example.model.Screen.StorageBackup,
    onNavigate = { target ->
      if (target != com.example.model.Screen.StorageBackup) {
        onNavigateBack()
      }
    },
    railContainerColor = ProfileWhitePalette.BackgroundWhite,
    railContentColor = ProfileWhitePalette.TextDark,
    railDividerColor = ProfileWhitePalette.BorderLightGrey,
    modifier = modifier
      .fillMaxSize()
      .background(ProfileWhitePalette.BackgroundWhite)
      .testTag("storage_backup_screen_root")
  ) { widthClass, _, bottomBar ->
    Scaffold(
      modifier = Modifier
        .fillMaxSize()
        .background(ProfileWhitePalette.BackgroundWhite),
      containerColor = ProfileWhitePalette.BackgroundWhite,
      snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
      topBar = {
        Column {
          TopAppBar(
            title = {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
              ) {
                PbrainLogoMark(
                  size = pbrainHeaderLogoSize(widthClass),
                  modifier = Modifier.testTag("storage_backup_header_logo")
                )
                Column {
                  Text(
                    text = "Storage & Backup",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = ProfileWhitePalette.TextDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                  Text(
                    text = "Free Verified Local Snapshots",
                    style = MaterialTheme.typography.labelSmall,
                    color = ProfileWhitePalette.IndigoAccent,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                }
              }
            },
            navigationIcon = {
              IconButton(
                onClick = onNavigateBack,
                modifier = Modifier.testTag("storage_backup_back_button")
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                  contentDescription = "Back",
                  tint = ProfileWhitePalette.TextDark
                )
              }
            },
            actions = {
              IconButton(
                onClick = { storageBackupViewModel.refreshAll() },
                modifier = Modifier.testTag("storage_refresh_button")
              ) {
                Icon(
                  imageVector = Icons.Default.Refresh,
                  contentDescription = "Refresh storage metrics",
                  tint = ProfileWhitePalette.BlueAccent
                )
              }
            },
            colors = TopAppBarDefaults.topAppBarColors(
              containerColor = ProfileWhitePalette.BackgroundWhite,
              titleContentColor = ProfileWhitePalette.TextDark,
              navigationIconContentColor = ProfileWhitePalette.TextDark
            )
          )
          HorizontalDivider(color = ProfileWhitePalette.BorderLightGrey, thickness = 1.dp)
        }
      },
      bottomBar = bottomBar
    ) { paddingValues ->
      val contentMaxWidth = if (widthClass == PbrainWindowWidthClass.EXPANDED) 920.dp else 680.dp
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(ProfileWhitePalette.BackgroundWhite)
          .padding(paddingValues),
        contentAlignment = Alignment.TopCenter
      ) {
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .background(ProfileWhitePalette.BackgroundWhite)
            .widthIn(max = contentMaxWidth)
            .testTag("storage_backup_scroll_list"),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
          // 1. Storage Dashboard
          item {
            StorageDashboardCard(
              breakdown = uiState.storageBreakdown,
              isLoading = uiState.isLoading
            )
          }

          // 2. Storage Cleaner
          item {
            StorageCleanerCard(
              breakdown = uiState.storageBreakdown,
              isClearingCache = uiState.isClearingCache,
              onClearCache = { storageBackupViewModel.clearTemporaryCache() }
            )
          }

          // 3. Backup Settings & Manual / Restore Actions
          item {
            BackupSettingsCard(
              uiState = uiState,
              onAutoBackupChanged = { storageBackupViewModel.setAutoBackupEnabled(it) },
              onManualBackupClick = { storageBackupViewModel.triggerManualBackup() },
              onRestoreBackupClick = { storageBackupViewModel.openRestorePicker() },
              onImportBackupFileClick = {
                importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
              },
              onExportLatestBackupClick = {
                val latestVerified = uiState.backups.firstOrNull { it.isIntegrityVerified }
                if (latestVerified != null) {
                  pendingExportBackup = latestVerified
                  exportLauncher.launch(latestVerified.fileName)
                }
              }
            )
          }

          // 4. Backup History Header
          item {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Column {
                Text(
                  text = "Verified Backup Archives (${uiState.backups.size})",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = ProfileWhitePalette.TextDark
                )
                Text(
                  text = "SHA-256 checksum verified before every restore",
                  style = MaterialTheme.typography.bodySmall,
                  color = ProfileWhitePalette.TextSecondary
                )
              }
            }
          }

          if (uiState.backups.isEmpty()) {
            item {
              EmptyBackupHistoryCard(
                onCreateFirstBackup = { storageBackupViewModel.triggerManualBackup() }
              )
            }
          } else {
            items(uiState.backups, key = { it.backupId }) { backup ->
              BackupArchiveCard(
                backup = backup,
                onRestore = { storageBackupViewModel.inspectBackupForRestore(backup) },
                onExport = {
                  pendingExportBackup = backup
                  exportLauncher.launch(backup.fileName)
                },
                onDelete = { storageBackupViewModel.deleteBackupArchive(backup) }
              )
            }
          }

          item { Spacer(modifier = Modifier.height(20.dp)) }
        }
      }
    }
  }

  // Restore Source Picker Dialog
  if (uiState.showRestorePickerDialog) {
    RestoreSourcePickerDialog(
      backups = uiState.backups,
      onDismiss = { storageBackupViewModel.dismissRestorePicker() },
      onSelectBackup = { storageBackupViewModel.inspectBackupForRestore(it) },
      onImportFromDevice = {
        storageBackupViewModel.dismissRestorePicker()
        importLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
      }
    )
  }

  // Pre-Restore Verification Preview Dialog
  val inspection = uiState.pendingRestoreInspection
  if (inspection != null) {
    RestoreVerificationDialog(
      inspection = inspection,
      isRestoring = uiState.isRestoreWorking,
      onConfirmRestore = { storageBackupViewModel.confirmVerifiedRestore() },
      onDismiss = { storageBackupViewModel.dismissRestoreVerificationDialog() }
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun StorageDashboardCard(
  breakdown: StorageBreakdownUiState,
  isLoading: Boolean
) {
  Card(
    shape = RoundedCornerShape(22.dp),
    colors = CardDefaults.cardColors(containerColor = ProfileWhitePalette.CardWhite),
    border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
    elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
    modifier = Modifier
      .fillMaxWidth()
      .animateContentSize()
      .testTag("storage_dashboard_card")
  ) {
    Column {
      // Blue-Purple Gradient Header
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .background(ProfileWhitePalette.BluePurpleGradient)
          .padding(18.dp)
      ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.2f),
                modifier = Modifier.size(40.dp)
              ) {
                Box(contentAlignment = Alignment.Center) {
                  Icon(
                    imageVector = Icons.Default.Storage,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                  )
                }
              }
              Spacer(modifier = Modifier.width(12.dp))
              Column {
                Text(
                  text = "Storage Dashboard",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                  color = Color.White
                )
                Text(
                  text = "Live on-device Pbrain workspace breakdown",
                  style = MaterialTheme.typography.bodySmall,
                  color = Color.White.copy(alpha = 0.88f)
                )
              }
            }
          }

          Row(
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Text(
              text = if (isLoading && breakdown.measuredAtMillis == 0L) {
                "Measuring..."
              } else {
                StorageAnalyzer.formatBytes(breakdown.totalUsedBytes)
              },
              style = MaterialTheme.typography.headlineMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color.White,
              modifier = Modifier.testTag("storage_total_value")
            )
            Text(
              text = "total used",
              style = MaterialTheme.typography.labelLarge,
              color = Color.White.copy(alpha = 0.86f),
              modifier = Modifier.padding(bottom = 4.dp)
            )
          }

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            HeaderMetricPill("User Data: ${StorageAnalyzer.formatBytes(breakdown.totalUserDataBytes)}")
            HeaderMetricPill("Cache: ${StorageAnalyzer.formatBytes(breakdown.temporaryCacheBytes)}")
            HeaderMetricPill("Backups: ${StorageAnalyzer.formatBytes(breakdown.backupArchivesBytes)}")
          }
        }
      }

      // White Body: Multi-Segment Progress Bar + Per-Category Progress Rows
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(ProfileWhitePalette.CardWhite)
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        Text(
          text = "Usage Distribution",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = ProfileWhitePalette.TextDark
        )

        MultiSegmentStorageBar(
          breakdown = breakdown,
          modifier = Modifier
            .fillMaxWidth()
            .height(14.dp)
            .testTag("storage_multi_progress_bar")
        )

        val categories = if (breakdown.categories.isNotEmpty()) {
          breakdown.categories
        } else {
          StorageCategory.entries.map { cat ->
            StorageCategoryUsage(
              category = cat,
              bytes = 0L,
              itemCount = 0,
              itemLabel = "0 items",
              fractionOfUserData = 0f
            )
          }
        }

        categories.forEach { usage ->
          StorageCategoryRow(usage = usage)
        }
      }
    }
  }
}

@Composable
private fun HeaderMetricPill(text: String) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = Color.White.copy(alpha = 0.2f),
    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
  ) {
    Text(
      text = text,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.SemiBold,
      color = Color.White,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
    )
  }
}

@Composable
private fun MultiSegmentStorageBar(
  breakdown: StorageBreakdownUiState,
  modifier: Modifier = Modifier
) {
  val total = (breakdown.totalUserDataBytes + breakdown.temporaryCacheBytes).coerceAtLeast(1L).toFloat()
  val segments = listOf(
    (breakdown.notesBytes / total) to categoryAccentColor(StorageCategory.NOTES),
    (breakdown.programsBytes / total) to categoryAccentColor(StorageCategory.PROGRAMS),
    (breakdown.chatHistoryBytes / total) to categoryAccentColor(StorageCategory.CHAT_HISTORY),
    (breakdown.otherDataBytes / total) to categoryAccentColor(StorageCategory.OTHER_DATA),
    (breakdown.temporaryCacheBytes / total) to ProfileWhitePalette.Amber
  )

  Canvas(
    modifier = modifier
      .clip(RoundedCornerShape(8.dp))
      .background(ProfileWhitePalette.DividerLightGrey)
  ) {
    val barWidth = size.width
    val barHeight = size.height
    var currentX = 0f
    segments.forEach { (fraction, color) ->
      if (fraction > 0f) {
        val segWidth = (fraction * barWidth).coerceAtLeast(6f).coerceAtMost(barWidth - currentX)
        if (segWidth > 0f) {
          drawRoundRect(
            color = color,
            topLeft = Offset(currentX, 0f),
            size = Size(segWidth, barHeight),
            cornerRadius = CornerRadius(4f, 4f)
          )
          currentX += segWidth + 2f
        }
      }
    }
  }
}

@Composable
private fun StorageCategoryRow(usage: StorageCategoryUsage) {
  val accent = categoryAccentColor(usage.category)
  val icon = categoryIcon(usage.category)
  val animatedFraction by animateFloatAsState(
    targetValue = usage.fractionOfUserData.coerceIn(0f, 1f),
    animationSpec = tween(durationMillis = 500),
    label = "cat_progress_${usage.category.name}"
  )
  val pct = (usage.fractionOfUserData * 100f).toInt().coerceIn(0, 100)

  Column(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("storage_category_${usage.category.name}"),
    verticalArrangement = Arrangement.spacedBy(6.dp)
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.weight(1f)
      ) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = accent.copy(alpha = 0.12f),
          modifier = Modifier.size(34.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = icon,
              contentDescription = usage.category.label,
              tint = accent,
              modifier = Modifier.size(18.dp)
            )
          }
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column {
          Text(
            text = usage.category.label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Bold,
            color = ProfileWhitePalette.TextDark
          )
          Text(
            text = usage.itemLabel,
            style = MaterialTheme.typography.labelSmall,
            color = ProfileWhitePalette.TextSecondary
          )
        }
      }

      Column(horizontalAlignment = Alignment.End) {
        Text(
          text = StorageAnalyzer.formatBytes(usage.bytes),
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = ProfileWhitePalette.TextDark
        )
        Text(
          text = "$pct%",
          style = MaterialTheme.typography.labelSmall,
          color = accent,
          fontWeight = FontWeight.SemiBold
        )
      }
    }

    LinearProgressIndicator(
      progress = { animatedFraction },
      color = accent,
      trackColor = ProfileWhitePalette.DividerLightGrey,
      strokeCap = StrokeCap.Round,
      modifier = Modifier
        .fillMaxWidth()
        .height(7.dp)
        .clip(RoundedCornerShape(6.dp))
    )
  }
}

@Composable
private fun StorageCleanerCard(
  breakdown: StorageBreakdownUiState,
  isClearingCache: Boolean,
  onClearCache: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = ProfileWhitePalette.CardWhite),
    border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("storage_cleaner_card")
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          ProfileSectionIconBadge(
            icon = Icons.Default.CleaningServices,
            tint = ProfileWhitePalette.Amber
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "Storage Cleaner",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = ProfileWhitePalette.TextDark
            )
            Text(
              text = "Temporary cache & orphaned temp files only",
              style = MaterialTheme.typography.bodySmall,
              color = ProfileWhitePalette.TextSecondary
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = ProfileWhitePalette.TintAmberBg,
          border = BorderStroke(1.dp, ProfileWhitePalette.Amber.copy(alpha = 0.35f))
        ) {
          Text(
            text = StorageAnalyzer.formatBytes(breakdown.temporaryCacheBytes),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = ProfileWhitePalette.Amber,
            modifier = Modifier
              .padding(horizontal = 10.dp, vertical = 6.dp)
              .testTag("temp_cache_size_text")
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = ProfileWhitePalette.TintGreenBg,
        border = BorderStroke(1.dp, ProfileWhitePalette.Emerald.copy(alpha = 0.25f))
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = Icons.Default.Shield,
            contentDescription = null,
            tint = ProfileWhitePalette.Emerald,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            text = "Protected Data: Saved programs, study notes, AI chat history, course progress, and backups are never deleted.",
            style = MaterialTheme.typography.bodySmall,
            color = ProfileWhitePalette.TextDark
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "${breakdown.cacheFileCount} temporary file(s) detected",
          style = MaterialTheme.typography.labelMedium,
          color = ProfileWhitePalette.TextSecondary
        )

        Button(
          onClick = onClearCache,
          enabled = !isClearingCache,
          colors = ButtonDefaults.buttonColors(
            containerColor = ProfileWhitePalette.Amber,
            contentColor = Color.White
          ),
          shape = RoundedCornerShape(12.dp),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("clear_cache_button")
        ) {
          if (isClearingCache) {
            CircularProgressIndicator(
              modifier = Modifier.size(16.dp),
              color = Color.White,
              strokeWidth = 2.dp
            )
            Spacer(modifier = Modifier.width(8.dp))
          } else {
            Icon(
              imageVector = Icons.Default.CleaningServices,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
          }
          Text(
            text = if (isClearingCache) "Cleaning..." else "Clear Cache",
            fontWeight = FontWeight.Bold
          )
        }
      }
    }
  }
}

@Composable
private fun BackupSettingsCard(
  uiState: StorageBackupUiState,
  onAutoBackupChanged: (Boolean) -> Unit,
  onManualBackupClick: () -> Unit,
  onRestoreBackupClick: () -> Unit,
  onImportBackupFileClick: () -> Unit,
  onExportLatestBackupClick: () -> Unit
) {
  val settings: BackupSettingsUiState = uiState.backupSettings
  val hasVerifiedArchive = uiState.backups.any { it.isIntegrityVerified }

  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = ProfileWhitePalette.CardWhite),
    border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("backup_settings_card")
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          ProfileSectionIconBadge(
            icon = Icons.Default.Backup,
            tint = ProfileWhitePalette.BlueAccent
          )
          Spacer(modifier = Modifier.width(12.dp))
          Column {
            Text(
              text = "Backup Settings",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = ProfileWhitePalette.TextDark
            )
            Text(
              text = "Free local snapshot archive & file export",
              style = MaterialTheme.typography.bodySmall,
              color = ProfileWhitePalette.TextSecondary
            )
          }
        }

        BackupStatusChip(
          status = if (uiState.isBackupWorking || uiState.isRestoreWorking) {
            BackupStatusState.IN_PROGRESS
          } else {
            settings.lastBackupStatus
          }
        )
      }

      // Automatic Backup Switch Row
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = ProfileWhitePalette.SoftSurface,
        border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
              text = "Automatic Backup",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Bold,
              color = ProfileWhitePalette.TextDark
            )
            Text(
              text = "Periodically saves verified snapshots of notes, programs, chats & progress",
              style = MaterialTheme.typography.bodySmall,
              color = ProfileWhitePalette.TextSecondary
            )
          }
          Switch(
            checked = settings.autoBackupEnabled,
            onCheckedChange = onAutoBackupChanged,
            colors = SwitchDefaults.colors(
              checkedThumbColor = Color.White,
              checkedTrackColor = ProfileWhitePalette.IndigoAccent
            ),
            modifier = Modifier.testTag("auto_backup_switch")
          )
        }
      }

      // Last Backup Date & Status Info
      Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Last Backup",
            style = MaterialTheme.typography.labelLarge,
            color = ProfileWhitePalette.TextSecondary
          )
          Text(
            text = formatBackupTimestamp(settings.lastBackupTimestampMillis),
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = ProfileWhitePalette.TextDark,
            modifier = Modifier.testTag("last_backup_time_text")
          )
        }

        Text(
          text = buildString {
            append(settings.lastBackupMessage)
            if (!settings.lastBackupChecksumShort.isNullOrBlank()) {
              append(" • SHA-256: ${settings.lastBackupChecksumShort}…")
            }
          },
          style = MaterialTheme.typography.bodySmall,
          color = ProfileWhitePalette.TextSecondary,
          modifier = Modifier.testTag("backup_status_detail_text")
        )
      }

      // Primary Actions: Manual Backup & Restore Backup
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        ProfileGradientActionButton(
          text = if (uiState.isBackupWorking) "Backing Up..." else "Manual Backup",
          icon = Icons.Default.Backup,
          onClick = { if (!uiState.isBackupWorking) onManualBackupClick() },
          modifier = Modifier
            .weight(1f)
            .testTag("manual_backup_button")
        )

        OutlinedButton(
          onClick = onRestoreBackupClick,
          enabled = !uiState.isRestoreWorking,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, ProfileWhitePalette.IndigoAccent),
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .testTag("restore_backup_button")
        ) {
          Icon(
            imageVector = Icons.Default.Restore,
            contentDescription = null,
            tint = ProfileWhitePalette.IndigoAccent,
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (uiState.isRestoreWorking) "Restoring..." else "Restore Backup",
            fontWeight = FontWeight.Bold,
            color = ProfileWhitePalette.IndigoAccent
          )
        }
      }

      // Free SAF Portability Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = onExportLatestBackupClick,
          enabled = hasVerifiedArchive,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .testTag("export_backup_button")
        ) {
          Icon(
            imageVector = Icons.Default.Download,
            contentDescription = null,
            tint = ProfileWhitePalette.TextDark,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Export JSON",
            color = ProfileWhitePalette.TextDark,
            fontWeight = FontWeight.SemiBold
          )
        }

        OutlinedButton(
          onClick = onImportBackupFileClick,
          shape = RoundedCornerShape(12.dp),
          border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .testTag("import_backup_button")
        ) {
          Icon(
            imageVector = Icons.Default.UploadFile,
            contentDescription = null,
            tint = ProfileWhitePalette.TextDark,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Import JSON",
            color = ProfileWhitePalette.TextDark,
            fontWeight = FontWeight.SemiBold
          )
        }
      }

      Text(
        text = "Free storage mode: Backups are stored in verified local device snapshots and optional Android OS Auto Backup (no paid cloud billing).",
        style = MaterialTheme.typography.labelSmall,
        color = ProfileWhitePalette.TextMuted
      )
    }
  }
}

@Composable
private fun BackupStatusChip(status: BackupStatusState) {
  val (bg, fg, icon) = when (status) {
    BackupStatusState.VERIFIED -> Triple(ProfileWhitePalette.TintGreenBg, ProfileWhitePalette.Emerald, Icons.Default.VerifiedUser)
    BackupStatusState.RESTORED -> Triple(ProfileWhitePalette.TintBlueBg, ProfileWhitePalette.BlueAccent, Icons.Default.CheckCircle)
    BackupStatusState.IN_PROGRESS -> Triple(ProfileWhitePalette.TintPurpleBg, ProfileWhitePalette.PurpleAccent, Icons.Default.AutoAwesome)
    BackupStatusState.ERROR -> Triple(ProfileWhitePalette.TintRoseBg, ProfileWhitePalette.Rose, Icons.Default.ErrorOutline)
    BackupStatusState.IDLE -> Triple(ProfileWhitePalette.SoftSurface, ProfileWhitePalette.TextSecondary, Icons.Default.History)
  }

  Surface(
    shape = RoundedCornerShape(10.dp),
    color = bg,
    border = BorderStroke(1.dp, fg.copy(alpha = 0.3f)),
    modifier = Modifier.testTag("backup_status_badge")
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        imageVector = icon,
        contentDescription = null,
        tint = fg,
        modifier = Modifier.size(14.dp)
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = status.label,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = fg
      )
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BackupArchiveCard(
  backup: BackupSummaryMetadata,
  onRestore: () -> Unit,
  onExport: () -> Unit,
  onDelete: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = ProfileWhitePalette.CardWhite),
    border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("backup_archive_${backup.backupId}")
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = ProfileWhitePalette.TintBlueBg,
            modifier = Modifier.size(36.dp)
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Default.FolderZip,
                contentDescription = null,
                tint = ProfileWhitePalette.BlueAccent,
                modifier = Modifier.size(20.dp)
              )
            }
          }
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = formatBackupTimestamp(backup.createdAtMillis),
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.Bold,
              color = ProfileWhitePalette.TextDark
            )
            Text(
              text = "${backup.triggerType.label} • ${StorageAnalyzer.formatBytes(backup.sizeBytes)}",
              style = MaterialTheme.typography.labelSmall,
              color = ProfileWhitePalette.TextSecondary
            )
          }
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (backup.isIntegrityVerified) ProfileWhitePalette.TintGreenBg else ProfileWhitePalette.TintRoseBg
        ) {
          Text(
            text = if (backup.isIntegrityVerified) "SHA-256 Verified" else "Unverified",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = if (backup.isIntegrityVerified) ProfileWhitePalette.Emerald else ProfileWhitePalette.Rose,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        ArchiveStatPill("${backup.notesCount} Notes")
        ArchiveStatPill("${backup.programsCount} Programs")
        ArchiveStatPill("${backup.chatSessionsCount} Chats")
        ArchiveStatPill("${backup.progressItemsCount} Progress")
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Checksum: ${backup.sha256Checksum.take(12)}…",
          style = MaterialTheme.typography.labelSmall,
          fontFamily = FontFamily.Monospace,
          color = ProfileWhitePalette.TextMuted
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
          if (backup.isIntegrityVerified) {
            IconButton(
              onClick = onExport,
              modifier = Modifier.testTag("export_archive_${backup.backupId}")
            ) {
              Icon(
                imageVector = Icons.Default.Download,
                contentDescription = "Export backup ${backup.fileName}",
                tint = ProfileWhitePalette.BlueAccent
              )
            }
          }
          IconButton(
            onClick = onDelete,
            modifier = Modifier.testTag("delete_archive_${backup.backupId}")
          ) {
            Icon(
              imageVector = Icons.Default.DeleteOutline,
              contentDescription = "Delete backup ${backup.fileName}",
              tint = ProfileWhitePalette.Rose
            )
          }
          Spacer(modifier = Modifier.width(4.dp))
          Button(
            onClick = onRestore,
            enabled = backup.isIntegrityVerified,
            colors = ButtonDefaults.buttonColors(
              containerColor = ProfileWhitePalette.IndigoAccent,
              contentColor = Color.White
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .defaultMinSize(minHeight = 40.dp)
              .testTag("restore_archive_${backup.backupId}")
          ) {
            Text("Restore", fontWeight = FontWeight.Bold)
          }
        }
      }
    }
  }
}

@Composable
private fun ArchiveStatPill(label: String) {
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = ProfileWhitePalette.SoftSurface,
    border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey)
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = ProfileWhitePalette.TextSecondary,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
    )
  }
}

@Composable
private fun EmptyBackupHistoryCard(onCreateFirstBackup: () -> Unit) {
  Surface(
    shape = RoundedCornerShape(16.dp),
    color = ProfileWhitePalette.SoftSurface,
    border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(18.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Icon(
        imageVector = Icons.Default.Backup,
        contentDescription = null,
        tint = ProfileWhitePalette.BlueAccent,
        modifier = Modifier.size(30.dp)
      )
      Text(
        text = "No verified backups yet",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = ProfileWhitePalette.TextDark
      )
      Text(
        text = "Create your first verified local backup to safeguard your notes, saved programs, and chat history.",
        style = MaterialTheme.typography.bodySmall,
        color = ProfileWhitePalette.TextSecondary
      )
      TextButton(onClick = onCreateFirstBackup) {
        Text("Create Backup Now", fontWeight = FontWeight.Bold, color = ProfileWhitePalette.IndigoAccent)
      }
    }
  }
}

@Composable
private fun RestoreSourcePickerDialog(
  backups: List<BackupSummaryMetadata>,
  onDismiss: () -> Unit,
  onSelectBackup: (BackupSummaryMetadata) -> Unit,
  onImportFromDevice: () -> Unit
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    containerColor = ProfileWhitePalette.CardWhite,
    title = {
      Text(
        text = "Select Backup to Verify & Restore",
        fontWeight = FontWeight.Bold,
        color = ProfileWhitePalette.TextDark
      )
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        val verified = backups.filter { it.isIntegrityVerified }
        if (verified.isEmpty()) {
          Text(
            text = "No local verified backups found yet. You can import a previously exported Pbrain JSON backup file.",
            style = MaterialTheme.typography.bodySmall,
            color = ProfileWhitePalette.TextSecondary
          )
        } else {
          verified.take(5).forEach { bk ->
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = ProfileWhitePalette.SoftSurface,
              border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey),
              modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSelectBackup(bk) }
                .testTag("picker_backup_${bk.backupId}")
            ) {
              Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = formatBackupTimestamp(bk.createdAtMillis),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = ProfileWhitePalette.TextDark
                  )
                  Text(
                    text = "${bk.triggerType.label} • ${bk.notesCount} notes, ${bk.programsCount} programs, ${bk.chatSessionsCount} chats",
                    style = MaterialTheme.typography.labelSmall,
                    color = ProfileWhitePalette.TextSecondary
                  )
                }
                Icon(
                  imageVector = Icons.Default.VerifiedUser,
                  contentDescription = null,
                  tint = ProfileWhitePalette.Emerald,
                  modifier = Modifier.size(18.dp)
                )
              }
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onImportFromDevice) {
        Text("Import JSON File", fontWeight = FontWeight.Bold, color = ProfileWhitePalette.BlueAccent)
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel", color = ProfileWhitePalette.TextSecondary)
      }
    }
  )
}

@Composable
private fun RestoreVerificationDialog(
  inspection: VerifiedBackupInspection,
  isRestoring: Boolean,
  onConfirmRestore: () -> Unit,
  onDismiss: () -> Unit
) {
  val summary = inspection.summary ?: return
  AlertDialog(
    onDismissRequest = { if (!isRestoring) onDismiss() },
    containerColor = ProfileWhitePalette.CardWhite,
    modifier = Modifier.testTag("restore_verification_dialog"),
    title = {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
          imageVector = Icons.Default.VerifiedUser,
          contentDescription = null,
          tint = ProfileWhitePalette.Emerald,
          modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
          text = "Backup Verified",
          fontWeight = FontWeight.Bold,
          color = ProfileWhitePalette.TextDark
        )
      }
    },
    text = {
      Column(
        modifier = Modifier.verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Text(
          text = "Integrity check passed (SHA-256: ${summary.sha256Checksum.take(12)}…). Ready to merge into your workspace.",
          style = MaterialTheme.typography.bodySmall,
          color = ProfileWhitePalette.TextSecondary
        )
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = ProfileWhitePalette.SoftSurface,
          border = BorderStroke(1.dp, ProfileWhitePalette.BorderLightGrey)
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Text(
              text = "Created: ${formatBackupTimestamp(summary.createdAtMillis)}",
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.Bold,
              color = ProfileWhitePalette.TextDark
            )
            Text(
              text = "• Notes & Bookmarks: ${summary.notesCount}",
              style = MaterialTheme.typography.bodySmall,
              color = ProfileWhitePalette.TextDark
            )
            Text(
              text = "• Saved Programs & Scripts: ${summary.programsCount}",
              style = MaterialTheme.typography.bodySmall,
              color = ProfileWhitePalette.TextDark
            )
            Text(
              text = "• AI Chat Sessions: ${summary.chatSessionsCount}",
              style = MaterialTheme.typography.bodySmall,
              color = ProfileWhitePalette.TextDark
            )
            Text(
              text = "• Course & Quiz Progress Records: ${summary.progressItemsCount}",
              style = MaterialTheme.typography.bodySmall,
              color = ProfileWhitePalette.TextDark
            )
          }
        }
        Text(
          text = "Duplicate Prevention: Existing notes, programs, chats, and progress records are preserved and deduplicated automatically.",
          style = MaterialTheme.typography.labelSmall,
          color = ProfileWhitePalette.Emerald,
          fontWeight = FontWeight.SemiBold
        )
      }
    },
    confirmButton = {
      Button(
        onClick = onConfirmRestore,
        enabled = !isRestoring,
        colors = ButtonDefaults.buttonColors(
          containerColor = ProfileWhitePalette.IndigoAccent,
          contentColor = Color.White
        ),
        modifier = Modifier.testTag("confirm_restore_button")
      ) {
        Text(if (isRestoring) "Restoring..." else "Restore Verified Data")
      }
    },
    dismissButton = {
      TextButton(
        onClick = onDismiss,
        enabled = !isRestoring
      ) {
        Text("Cancel", color = ProfileWhitePalette.TextSecondary)
      }
    }
  )
}

private fun categoryAccentColor(category: StorageCategory): Color = when (category) {
  StorageCategory.NOTES -> ProfileWhitePalette.BlueAccent
  StorageCategory.PROGRAMS -> ProfileWhitePalette.IndigoAccent
  StorageCategory.CHAT_HISTORY -> ProfileWhitePalette.PurpleAccent
  StorageCategory.OTHER_DATA -> ProfileWhitePalette.Emerald
}

private fun categoryIcon(category: StorageCategory): ImageVector = when (category) {
  StorageCategory.NOTES -> Icons.Default.Description
  StorageCategory.PROGRAMS -> Icons.Default.Code
  StorageCategory.CHAT_HISTORY -> Icons.Default.Forum
  StorageCategory.OTHER_DATA -> Icons.Default.Storage
}

private fun formatBackupTimestamp(timestampMillis: Long): String {
  if (timestampMillis <= 0L) return "Not backed up yet"
  val dateStr = SimpleDateFormat("MMM dd, yyyy • hh:mm a", Locale.US).format(Date(timestampMillis))
  val relative = DateUtils.getRelativeTimeSpanString(
    timestampMillis,
    System.currentTimeMillis(),
    DateUtils.MINUTE_IN_MILLIS
  )
  return "$dateStr ($relative)"
}
