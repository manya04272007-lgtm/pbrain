package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.CompilerLanguage
import com.example.model.LanguageQuickSample
import com.example.network.CodeExecutionResult
import com.example.network.CompilerConnectionStatus
import com.example.network.CompilerHealthSnapshot
import com.example.network.Judge0ApiError
import com.example.ui.components.PbrainLogoMark
import com.example.ui.components.CodeEditorHelpers
import com.example.ui.components.CodeSyntaxVisualTransformation
import com.example.ui.components.GeneratedDataTablesCard
import com.example.ui.components.GeneratedPlotlyPreviewCard
import com.example.ui.components.GeneratedPlotsPreviewCard
import com.example.ui.components.InteractiveTerminalPanel
import com.example.ui.components.PythonMlRuntimeStrip
import com.example.ui.viewmodel.Judge0PlaygroundUiState
import com.example.ui.viewmodel.Judge0PlaygroundViewModel
import com.example.ui.viewmodel.Judge0RunHistoryEntry
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Judge0CodeRunnerScreen(
  initialLanguage: CompilerLanguage = CompilerLanguage.PYTHON,
  onNavigateBack: () -> Unit,
  playgroundViewModel: Judge0PlaygroundViewModel = viewModel(),
  onAskAiWithSearch: ((String) -> Unit)? = null,
  onOpenVoiceTranscribe: (() -> Unit)? = null,
  modifier: Modifier = Modifier
) {
  BackHandler { onNavigateBack() }

  var initialized by rememberSaveable { mutableStateOf(false) }
  LaunchedEffect(initialLanguage) {
    if (!initialized) {
      playgroundViewModel.selectLanguage(initialLanguage)
      initialized = true
    }
  }

  val uiState by playgroundViewModel.uiState.collectAsStateWithLifecycle()
  val clipboardManager = LocalClipboardManager.current
  var copiedFeedbackMessage by remember { mutableStateOf<String?>(null) }

  LaunchedEffect(copiedFeedbackMessage) {
    if (copiedFeedbackMessage != null) {
      kotlinx.coroutines.delay(1800)
      copiedFeedbackMessage = null
    }
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    topBar = {
      TopAppBar(
        title = {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            PbrainLogoMark(
              size = 34.dp,
              modifier = Modifier.testTag("judge0_header_logo")
            )
            Column {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
              ) {
                Text(
                  text = "Judge0 Code Runner",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.ExtraBold,
                  color = MaterialTheme.colorScheme.onSurface,
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis
                )
                Surface(
                  shape = RoundedCornerShape(6.dp),
                  color = MaterialTheme.colorScheme.primaryContainer
                ) {
                  Text(
                    text = "LIVE API",
                    fontSize = 9.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                  )
                }
              }
              Text(
                text = "${uiState.activeRuntime.compilerVersionName} • ID #${uiState.activeRuntime.judge0Id}",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
              )
            }
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("judge0_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Navigate Back",
              tint = MaterialTheme.colorScheme.onSurface
            )
          }
        },
        actions = {
          if (onOpenVoiceTranscribe != null) {
            IconButton(
              onClick = onOpenVoiceTranscribe,
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("judge0_voice_transcribe_button")
            ) {
              Icon(
                imageVector = Icons.Default.Mic,
                contentDescription = "Voice Note & Transcribe",
                tint = Color(0xFF047857)
              )
            }
          }
          if (onAskAiWithSearch != null) {
            IconButton(
              onClick = {
                onAskAiWithSearch(
                  "Show the latest ${uiState.selectedLanguage.displayName} syntax reference and common pitfalls."
                )
              },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("judge0_ai_search_button")
            ) {
              Icon(
                imageVector = Icons.Default.Language,
                contentDescription = "Search Latest Language Docs",
                tint = Color(0xFF047857)
              )
            }
          }
          IconButton(
            onClick = { playgroundViewModel.syncSupportedLanguages() },
            enabled = !uiState.isSyncingLanguages,
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("judge0_sync_languages_button")
          ) {
            if (uiState.isSyncingLanguages) {
              CircularProgressIndicator(
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
              )
            } else {
              Icon(
                imageVector = Icons.Default.Sync,
                contentDescription = "Sync Judge0 Languages",
                tint = MaterialTheme.colorScheme.primary
              )
            }
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
      )
    }
  ) { paddingValues ->
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .navigationBarsPadding()
        .imePadding()
    ) {
      val isWide = maxWidth >= 720.dp

      Column(
        modifier = Modifier
          .align(Alignment.TopCenter)
          .widthIn(max = 1380.dp)
          .fillMaxSize()
          .then(if (isWide) Modifier else Modifier.verticalScroll(rememberScrollState()))
          .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        // Endpoint, Health & Sync Status Strip
        Judge0EndpointStatusBar(
          endpointLabel = uiState.endpointLabel,
          healthSnapshot = uiState.healthSnapshot,
          isCheckingHealth = uiState.isCheckingHealth,
          onCheckHealth = { playgroundViewModel.checkServerHealth(forceRefresh = true) },
          syncMessage = copiedFeedbackMessage ?: uiState.languageSyncMessage,
          onDismissSyncMessage = {
            copiedFeedbackMessage = null
            playgroundViewModel.dismissSyncMessage()
          }
        )

        // API Error Diagnostic Banner
        AnimatedVisibility(
          visible = uiState.latestApiError != null,
          enter = expandVertically() + fadeIn(),
          exit = shrinkVertically() + fadeOut()
        ) {
          uiState.latestApiError?.let { apiError ->
            Judge0ApiErrorBanner(
              apiError = apiError,
              onDismiss = { playgroundViewModel.dismissApiError() }
            )
          }
        }

        // Language Picker Strip
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Target Language (${CompilerLanguage.entries.size} Supported)",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
              text = "Judge0 #${uiState.activeRuntime.judge0Id}",
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.testTag("judge0_active_runtime_id")
            )
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .testTag("judge0_languages_row"),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            CompilerLanguage.entries.forEach { lang ->
              val selected = uiState.selectedLanguage == lang
              FilterChip(
                selected = selected,
                onClick = { playgroundViewModel.selectLanguage(lang) },
                label = {
                  Text(
                    text = lang.displayName,
                    fontSize = 12.5.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                  )
                },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier
                  .defaultMinSize(minHeight = 48.dp)
                  .testTag("judge0_lang_${lang.id}")
              )
            }
          }
        }

        // Quick Snippet Presets Strip
        val samples = remember(uiState.selectedLanguage) { uiState.selectedLanguage.quickSamples() }
        if (samples.isNotEmpty()) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "Quick Snippets",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .testTag("judge0_presets_row"),
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              samples.forEachIndexed { index, sample ->
                val isSelected = uiState.activePresetTitle == sample.title && uiState.code == sample.code
                FilterChip(
                  selected = isSelected,
                  onClick = { playgroundViewModel.applyPreset(sample) },
                  label = {
                    Text(
                      text = sample.title,
                      fontSize = 12.sp,
                      fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                    )
                  },
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                  ),
                  modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("judge0_preset_$index")
                )
              }
            }
          }
        }

        if (uiState.selectedLanguage == CompilerLanguage.PYTHON) {
          PythonMlRuntimeStrip(
            code = uiState.code,
            onLoadDatasetSample = { title, code, stdin ->
              playgroundViewModel.applyPreset(LanguageQuickSample(title = title, code = code, stdin = stdin))
            }
          )
        }

        // Execution Action Bar
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Button(
            onClick = { playgroundViewModel.runSnippet() },
            enabled = !uiState.isExecuting,
            colors = ButtonDefaults.buttonColors(
              containerColor = Color(0xFF059669),
              contentColor = Color.White
            ),
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("judge0_run_button")
          ) {
            if (uiState.isExecuting) {
              CircularProgressIndicator(
                color = Color.White,
                strokeWidth = 2.dp,
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(8.dp))
              Text("Executing...", fontWeight = FontWeight.Bold)
            } else {
              Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text("Run Code", fontWeight = FontWeight.Bold)
            }
          }

          OutlinedButton(
            onClick = { playgroundViewModel.resetToStarter() },
            shape = RoundedCornerShape(12.dp),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("judge0_reset_button")
          ) {
            Icon(
              imageVector = Icons.Default.RestartAlt,
              contentDescription = null,
              modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text("Reset")
          }

          Spacer(modifier = Modifier.weight(1f))

          IconButton(
            onClick = { playgroundViewModel.clearOutput() },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("judge0_clear_output_button")
          ) {
            Icon(
              imageVector = Icons.Default.ClearAll,
              contentDescription = "Clear Output",
              tint = Color(0xFF475569)
            )
          }
        }

        // Responsive Split (Tablet/Wide) vs Vertical Stack (Mobile)
        if (isWide) {
          Row(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(14.dp)
          ) {
            Judge0CodeEditorCard(
              language = uiState.selectedLanguage,
              compilerVersion = uiState.activeRuntime.compilerVersionName,
              code = uiState.code,
              onCodeChange = { playgroundViewModel.updateCode(it) },
              onCopyCode = {
                clipboardManager.setText(AnnotatedString(uiState.code))
                copiedFeedbackMessage = "Source code copied to clipboard."
              },
              onClearCode = { playgroundViewModel.clearCode() },
              modifier = Modifier
                .weight(0.55f)
                .fillMaxHeight()
            )

            Column(
              modifier = Modifier
                .weight(0.45f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState()),
              verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Judge0ExecutionPanels(
                uiState = uiState,
                onStdinChange = { playgroundViewModel.updateStdin(it) },
                onSubmitInteractiveInput = { playgroundViewModel.submitInteractiveInput(it) },
                onSendEof = { playgroundViewModel.sendInteractiveEof() },
                onClearOutput = { playgroundViewModel.clearOutput() },
                onRetryExecution = { playgroundViewModel.runSnippet() },
                onCopyOutput = { outputText ->
                  clipboardManager.setText(AnnotatedString(outputText))
                  copiedFeedbackMessage = "Output copied to clipboard."
                },
                onRestoreHistory = { playgroundViewModel.restoreFromHistory(it) },
                onRetryHistory = { playgroundViewModel.retryHistoryEntry(it) },
                onClearHistory = { playgroundViewModel.clearHistory() },
                onExplainErrorWithSearch = onAskAiWithSearch
              )
            }
          }
        } else {
          Judge0CodeEditorCard(
            language = uiState.selectedLanguage,
            compilerVersion = uiState.activeRuntime.compilerVersionName,
            code = uiState.code,
            onCodeChange = { playgroundViewModel.updateCode(it) },
            onCopyCode = {
              clipboardManager.setText(AnnotatedString(uiState.code))
              copiedFeedbackMessage = "Source code copied to clipboard."
            },
            onClearCode = { playgroundViewModel.clearCode() },
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 240.dp, max = 360.dp)
          )

          Judge0ExecutionPanels(
            uiState = uiState,
            onStdinChange = { playgroundViewModel.updateStdin(it) },
            onSubmitInteractiveInput = { playgroundViewModel.submitInteractiveInput(it) },
            onSendEof = { playgroundViewModel.sendInteractiveEof() },
            onClearOutput = { playgroundViewModel.clearOutput() },
            onRetryExecution = { playgroundViewModel.runSnippet() },
            onCopyOutput = { outputText ->
              clipboardManager.setText(AnnotatedString(outputText))
              copiedFeedbackMessage = "Output copied to clipboard."
            },
            onRestoreHistory = { playgroundViewModel.restoreFromHistory(it) },
            onRetryHistory = { playgroundViewModel.retryHistoryEntry(it) },
            onClearHistory = { playgroundViewModel.clearHistory() },
            onExplainErrorWithSearch = onAskAiWithSearch
          )

          Spacer(modifier = Modifier.height(12.dp))
        }
      }
    }
  }
}

@Composable
private fun Judge0EndpointStatusBar(
  endpointLabel: String,
  healthSnapshot: CompilerHealthSnapshot,
  isCheckingHealth: Boolean,
  onCheckHealth: () -> Unit,
  syncMessage: String?,
  onDismissSyncMessage: () -> Unit
) {
  val (badgeBg, badgeFg, dotColor) = when (healthSnapshot.status) {
    CompilerConnectionStatus.PRIMARY_AVAILABLE ->
      Triple(Color(0xFFECFDF5), Color(0xFF065F46), Color(0xFF10B981))
    CompilerConnectionStatus.BACKUP_AVAILABLE ->
      Triple(Color(0xFFFEF3C7), Color(0xFF92400E), Color(0xFFF59E0B))
    CompilerConnectionStatus.TEMPORARILY_UNAVAILABLE ->
      Triple(Color(0xFFFEF2F2), Color(0xFF991B1B), Color(0xFFEF4444))
  }

  Surface(
    shape = RoundedCornerShape(12.dp),
    color = MaterialTheme.colorScheme.surface,
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Icon(
          imageVector = Icons.Default.CloudDone,
          contentDescription = null,
          tint = dotColor,
          modifier = Modifier.size(16.dp)
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = endpointLabel,
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
          Text(
            text = "Active: ${healthSnapshot.activeProviderLabel}",
            fontSize = 10.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }
        Surface(
          shape = RoundedCornerShape(999.dp),
          color = badgeBg,
          border = BorderStroke(1.dp, dotColor.copy(alpha = 0.4f)),
          modifier = Modifier.testTag("judge0_health_status_badge")
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
          ) {
            Box(
              modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(dotColor)
            )
            Text(
              text = healthSnapshot.status.displayLabel,
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Bold,
              color = badgeFg
            )
          }
        }
        IconButton(
          onClick = onCheckHealth,
          enabled = !isCheckingHealth,
          modifier = Modifier
            .minimumInteractiveComponentSize()
            .testTag("judge0_health_check_button")
        ) {
          if (isCheckingHealth) {
            CircularProgressIndicator(
              strokeWidth = 2.dp,
              color = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(16.dp)
            )
          } else {
            Icon(
              imageVector = Icons.Default.Sync,
              contentDescription = "Check Compiler Server Health",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }
      if (!healthSnapshot.credentialConfigNotice.isNullOrBlank()) {
        Text(
          text = healthSnapshot.credentialConfigNotice,
          fontSize = 10.5.sp,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.testTag("judge0_backup_config_notice")
        )
      }
      if (!syncMessage.isNullOrBlank()) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(
            text = syncMessage,
            fontSize = 11.sp,
            color = if (syncMessage.contains("failed", ignoreCase = true)) Color(0xFFDC2626) else Color(0xFF059669),
            fontWeight = FontWeight.Medium,
            modifier = Modifier
              .weight(1f)
              .testTag("judge0_status_banner_text")
          )
          Icon(
            imageVector = Icons.Default.Close,
            contentDescription = "Dismiss status",
            tint = Color(0xFF64748B),
            modifier = Modifier
              .size(16.dp)
              .clickable { onDismissSyncMessage() }
          )
        }
      }
    }
  }
}

@Composable
private fun Judge0ApiErrorBanner(
  apiError: Judge0ApiError,
  onDismiss: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
    border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("judge0_api_error_banner")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(12.dp),
      verticalAlignment = Alignment.Top,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Icon(
        imageVector = Icons.Default.ErrorOutline,
        contentDescription = "API Error",
        tint = Color(0xFFDC2626),
        modifier = Modifier.size(20.dp)
      )
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = apiError.statusLabel,
          fontSize = 12.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF991B1B)
        )
        Text(
          text = apiError.userMessage,
          fontSize = 11.5.sp,
          color = Color(0xFF7F1D1D)
        )
      }
      IconButton(
        onClick = onDismiss,
        modifier = Modifier
          .size(32.dp)
          .testTag("judge0_dismiss_api_error_button")
      ) {
        Icon(
          imageVector = Icons.Default.Close,
          contentDescription = "Dismiss API error",
          tint = Color(0xFFB91C1C),
          modifier = Modifier.size(16.dp)
        )
      }
    }
  }
}

@Composable
private fun Judge0CodeEditorCard(
  language: CompilerLanguage,
  compilerVersion: String,
  code: String,
  onCodeChange: (String) -> Unit,
  onCopyCode: () -> Unit,
  onClearCode: () -> Unit,
  modifier: Modifier = Modifier
) {
  var textFieldValue by remember {
    mutableStateOf(TextFieldValue(text = code, selection = TextRange(code.length)))
  }

  LaunchedEffect(code) {
    if (textFieldValue.text != code) {
      val clamped = textFieldValue.selection.start.coerceIn(0, code.length)
      textFieldValue = TextFieldValue(text = code, selection = TextRange(clamped))
    }
  }

  val syntaxVisual = remember(language) { CodeSyntaxVisualTransformation(language) }
  val lines = remember(code) { code.ifEmpty { "" }.split('\n') }
  val lineNumbersText = remember(lines.size) {
    (1..lines.size.coerceAtLeast(1)).joinToString("\n")
  }
  val editorScrollState = rememberScrollState()

  Card(
    modifier = modifier.testTag("judge0_code_editor_card"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2E)),
    border = BorderStroke(1.dp, Color(0xFF334155))
  ) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(12.dp)
    ) {
      // Editor Header Strip
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(bottom = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f)
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFFF5F56)))
            Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFFFBD2E)))
            Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(0xFF27C93F)))
          }
          Text(
            text = "${language.fileName} • $compilerVersion",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFCBD5E1),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Text(
            text = "${lines.size} ln",
            fontSize = 11.sp,
            color = Color(0xFF64748B),
            modifier = Modifier.padding(end = 4.dp)
          )
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF2B2D42),
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .clickable { onCopyCode() }
              .testTag("judge0_copy_code_button")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "Copy Code",
                tint = Color(0xFF38BDF8),
                modifier = Modifier.size(13.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = "Copy",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF38BDF8)
              )
            }
          }
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFF2B2D42),
            modifier = Modifier
              .clip(RoundedCornerShape(8.dp))
              .clickable { onClearCode() }
              .testTag("judge0_clear_code_button")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                imageVector = Icons.Default.DeleteOutline,
                contentDescription = "Clear Code",
                tint = Color(0xFFFCA5A5),
                modifier = Modifier.size(13.dp)
              )
              Spacer(modifier = Modifier.width(3.dp))
              Text(
                text = "Clear",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFFFCA5A5)
              )
            }
          }
        }
      }

      // Line-Numbered Monospace Syntax-Highlighted Code Canvas
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color(0xFF141622), RoundedCornerShape(10.dp))
          .border(1.dp, Color(0xFF334155), RoundedCornerShape(10.dp))
          .verticalScroll(editorScrollState)
          .padding(horizontal = 10.dp, vertical = 10.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.Top
        ) {
          Text(
            text = lineNumbersText,
            style = TextStyle(
              fontFamily = FontFamily.Monospace,
              fontSize = 13.sp,
              lineHeight = 19.sp,
              color = Color(0xFF64748B),
              textAlign = TextAlign.End
            ),
            modifier = Modifier
              .widthIn(min = 26.dp)
              .padding(end = 10.dp)
              .testTag("judge0_line_numbers")
          )

          Box(
            modifier = Modifier
              .weight(1f)
              .horizontalScroll(rememberScrollState())
          ) {
            if (textFieldValue.text.isEmpty()) {
              Text(
                text = "Write ${language.displayName} snippet here...",
                style = TextStyle(
                  fontFamily = FontFamily.Monospace,
                  fontSize = 13.sp,
                  lineHeight = 19.sp,
                  color = Color(0xFF475569)
                )
              )
            }
            BasicTextField(
              value = textFieldValue,
              onValueChange = { incoming ->
                val adjusted = CodeEditorHelpers.applyAutoIndentation(textFieldValue, incoming)
                textFieldValue = adjusted
                if (adjusted.text != code) {
                  onCodeChange(adjusted.text)
                }
              },
              textStyle = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = Color(0xFFF8FAFC)
              ),
              cursorBrush = SolidColor(Color(0xFF38BDF8)),
              visualTransformation = syntaxVisual,
              modifier = Modifier
                .fillMaxWidth()
                .widthIn(min = 240.dp)
                .heightIn(min = 180.dp)
                .testTag("judge0_code_editor")
            )
          }
        }
      }
    }
  }
}

@Composable
private fun Judge0ExecutionPanels(
  uiState: Judge0PlaygroundUiState,
  onStdinChange: (String) -> Unit,
  onSubmitInteractiveInput: (String) -> Unit,
  onSendEof: () -> Unit,
  onClearOutput: () -> Unit,
  onRetryExecution: () -> Unit,
  onCopyOutput: (String) -> Unit,
  onRestoreHistory: (Judge0RunHistoryEntry) -> Unit,
  onRetryHistory: (Judge0RunHistoryEntry) -> Unit,
  onClearHistory: () -> Unit,
  onExplainErrorWithSearch: ((String) -> Unit)? = null
) {
  var stdinExpanded by rememberSaveable { mutableStateOf(true) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    // Collapsible Standard Input Card
    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(12.dp)) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { stdinExpanded = !stdinExpanded },
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = if (uiState.stdin.isBlank()) {
              "Standard Input (stdin)"
            } else {
              "Standard Input (stdin • ${uiState.stdin.lines().size} line${if (uiState.stdin.lines().size == 1) "" else "s"})"
            },
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
          Icon(
            imageVector = if (stdinExpanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
            contentDescription = if (stdinExpanded) "Collapse stdin" else "Expand stdin",
            tint = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
        AnimatedVisibility(visible = stdinExpanded) {
          Column {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedTextField(
              value = uiState.stdin,
              onValueChange = onStdinChange,
              placeholder = {
                Text(
                  text = "Pre-fill stdin (optional), or run without stdin to type inputs live...",
                  fontSize = 12.sp
                )
              },
              textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.5.sp),
              minLines = 2,
              maxLines = 4,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("judge0_stdin_input")
            )
          }
        }
      }
    }

    InteractiveTerminalPanel(
      session = uiState.interactiveSession,
      languageName = uiState.selectedLanguage.displayName,
      isRunning = uiState.isExecuting,
      batchStdin = uiState.stdin,
      onBatchStdinChange = onStdinChange,
      onSubmitInteractiveInput = onSubmitInteractiveInput,
      onSendEof = onSendEof,
      onClearConsole = onClearOutput,
      batchStdinTestTag = "judge0_stdin_input",
      showBatchStdinEditor = false
    )

    // Inline Validation Error Card (empty code, etc.)
    uiState.validationError?.let { valError ->
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("judge0_validation_error_card")
      ) {
        Row(
          modifier = Modifier.padding(12.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(
            imageVector = Icons.Default.ErrorOutline,
            contentDescription = "Validation Error",
            tint = Color(0xFFDC2626),
            modifier = Modifier.size(18.dp)
          )
          Text(
            text = valError,
            fontSize = 12.sp,
            color = Color(0xFF991B1B),
            modifier = Modifier.weight(1f)
          )
        }
      }
    }

    // Compilation & Runtime Diagnostic Error Card
    val result = uiState.lastResult
    if (result != null && (result.compilerError.isNotBlank() || result.runtimeError.isNotBlank())) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("judge0_error_card")
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.ErrorOutline,
              contentDescription = "Execution Error",
              tint = Color(0xFFDC2626),
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = when {
                result.compilerError.isNotBlank() -> "Compilation Error"
                result.statusDescription.isNotBlank() -> result.statusDescription
                else -> "Runtime Error"
              },
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = Color(0xFF991B1B),
              modifier = Modifier.weight(1f)
            )
            Text(
              text = "Clear",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFB91C1C),
              modifier = Modifier
                .clickable { onClearOutput() }
                .padding(horizontal = 4.dp, vertical = 2.dp)
            )
          }

          if (result.friendlyErrorHeadline.isNotBlank()) {
            Text(
              text = result.friendlyErrorHeadline,
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF991B1B),
              modifier = Modifier.testTag("judge0_friendly_error_headline")
            )
          }
          if (result.compilerError.isNotBlank()) {
            Text(
              text = result.compilerError,
              fontFamily = FontFamily.Monospace,
              fontSize = 12.sp,
              color = Color(0xFF7F1D1D)
            )
          }
          if (result.runtimeError.isNotBlank()) {
            Text(
              text = result.runtimeError,
              fontFamily = FontFamily.Monospace,
              fontSize = 12.sp,
              color = Color(0xFF7F1D1D)
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedButton(
              onClick = onRetryExecution,
              enabled = !uiState.isExecuting,
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, Color(0xFFDC2626)),
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("judge0_error_retry_button")
            ) {
              Icon(
                imageVector = Icons.Default.RestartAlt,
                contentDescription = null,
                tint = Color(0xFFB91C1C),
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Retry",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB91C1C)
              )
            }
            if (onExplainErrorWithSearch != null) {
              val errorSnippet = result.compilerError.ifBlank { result.runtimeError }.take(350)
              OutlinedButton(
                onClick = {
                  onExplainErrorWithSearch(
                    "Explain and fix this ${uiState.selectedLanguage.displayName} error using current official docs:\n$errorSnippet"
                  )
                },
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, Color(0xFF047857)),
                modifier = Modifier
                  .weight(1f)
                  .defaultMinSize(minHeight = 48.dp)
                  .testTag("judge0_explain_error_search_button")
              ) {
                Icon(
                  imageVector = Icons.Default.Language,
                  contentDescription = null,
                  tint = Color(0xFF047857),
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                  text = "Explain & Fix",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF047857)
                )
              }
            }
          }
        }
      }
    }

    // Execution Output Console Card (with inline Matplotlib/R PNGs, Plotly & DataFrames)
    Judge0ConsoleOutputCard(
      isExecuting = uiState.isExecuting,
      selectedLanguage = uiState.selectedLanguage,
      sourceCode = uiState.code,
      result = result,
      onCopyOutput = onCopyOutput,
      onClearOutput = onClearOutput
    )

    // Recent Run History Card
    if (uiState.runHistory.isNotEmpty()) {
      Judge0HistoryCard(
        history = uiState.runHistory,
        isExecuting = uiState.isExecuting,
        onRestore = onRestoreHistory,
        onRetry = onRetryHistory,
        onClearHistory = onClearHistory
      )
    }
  }
}

@Composable
private fun Judge0ConsoleOutputCard(
  isExecuting: Boolean,
  selectedLanguage: CompilerLanguage,
  sourceCode: String,
  result: CodeExecutionResult?,
  onCopyOutput: (String) -> Unit,
  onClearOutput: () -> Unit
) {
  val languageDisplayName = selectedLanguage.displayName
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("judge0_output_card")
  ) {
    Column(modifier = Modifier.padding(14.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
          Icon(
            imageVector = Icons.Default.Terminal,
            contentDescription = null,
            tint = Color(0xFF34D399),
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = "Execution Output",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFE2E8F0)
          )
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(10.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          if (result != null && result.output.isNotBlank()) {
            Text(
              text = "Copy",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF38BDF8),
              modifier = Modifier
                .clickable { onCopyOutput(result.output) }
                .padding(4.dp)
                .testTag("judge0_copy_output_button")
            )
          }
          Text(
            text = "Clear",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF94A3B8),
            modifier = Modifier
              .clickable { onClearOutput() }
              .padding(4.dp)
          )
        }
      }

      if (result != null) {
        Spacer(modifier = Modifier.height(8.dp))
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("judge0_metrics_row"),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          val isAccepted = result.success || result.exitStatus == "0"
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = if (isAccepted) Color(0xFF064E3B) else Color(0xFF7F1D1D)
          ) {
            Text(
              text = result.statusDescription.ifBlank { if (isAccepted) "Accepted" else "Error" },
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = if (isAccepted) Color(0xFF6EE7B7) else Color(0xFFFCA5A5),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }

          result.executionTimeSeconds?.let { sec ->
            Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF1E293B)) {
              Text(
                text = "Time: ${sec}s",
                fontSize = 11.sp,
                color = Color(0xFF93C5FD),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          }

          result.memoryKb?.let { kb ->
            Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF1E293B)) {
              Text(
                text = "Mem: $kb KB",
                fontSize = 11.sp,
                color = Color(0xFFFDE047),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          }

          if (result.executedProvider.isNotBlank()) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = if (result.usedBackupProvider) Color(0xFF78350F) else Color(0xFF1E293B),
              modifier = Modifier.testTag("judge0_result_provider_chip")
            ) {
              Text(
                text = result.executedProvider,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (result.usedBackupProvider) Color(0xFFFDE68A) else Color(0xFFA7F3D0),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          }

          result.submissionToken?.let { token ->
            Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF1E293B)) {
              Text(
                text = "Token: ${token.take(8)}",
                fontSize = 10.5.sp,
                color = Color(0xFFCBD5E1),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          }
        }
      }

      if (isExecuting) {
        Spacer(modifier = Modifier.height(8.dp))
        LinearProgressIndicator(
          color = Color(0xFF34D399),
          trackColor = Color(0xFF1E293B),
          modifier = Modifier.fillMaxWidth()
        )
      }

      Spacer(modifier = Modifier.height(10.dp))

      Box(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(min = 100.dp)
          .background(Color(0xFF020617), RoundedCornerShape(10.dp))
          .padding(12.dp)
      ) {
        val hasVisualOrTableOutput = result != null &&
          (result.output.isNotEmpty() || result.generatedPlots.isNotEmpty() || result.plotlyCharts.isNotEmpty() || result.dataTables.isNotEmpty())
        val consoleText = when {
          isExecuting -> "Submitting $languageDisplayName snippet to compiler service (Primary / Auto-Failover)..."
          result == null -> "Tap Run Code to compile and execute your snippet (Primary + Backup failover ready)."
          result.output.isNotEmpty() -> result.output
          result.generatedPlots.isNotEmpty() || result.plotlyCharts.isNotEmpty() || result.dataTables.isNotEmpty() -> {
            val parts = buildList {
              if (result.generatedPlots.isNotEmpty()) {
                val plotEngine = if (selectedLanguage == CompilerLanguage.R) "R" else "Matplotlib"
                add("${result.generatedPlots.size} $plotEngine plot(s)")
              }
              if (result.plotlyCharts.isNotEmpty()) {
                add("${result.plotlyCharts.size} interactive Plotly chart(s)")
              }
              if (result.dataTables.isNotEmpty()) {
                add("${result.dataTables.size} DataFrame table(s)")
              }
            }
            "Rendered ${parts.joinToString(", ")} below."
          }
          result.success -> "(Program completed with empty stdout)"
          else -> "(No stdout produced)"
        }
        val consoleColor = when {
          isExecuting -> Color(0xFF38BDF8)
          hasVisualOrTableOutput -> Color(0xFF34D399)
          else -> Color(0xFF64748B)
        }
        Text(
          text = consoleText,
          fontFamily = FontFamily.Monospace,
          fontSize = 12.5.sp,
          lineHeight = 18.sp,
          color = consoleColor,
          modifier = Modifier.testTag("judge0_output_text")
        )
      }

      if (result != null && result.generatedPlots.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        GeneratedPlotsPreviewCard(
          plots = result.generatedPlots,
          engineLabel = if (selectedLanguage == CompilerLanguage.R) "R" else "Matplotlib"
        )
      } else if (
        !isExecuting &&
        result != null &&
        result.success &&
        result.compilerError.isBlank() &&
        result.runtimeError.isBlank() &&
        selectedLanguage == CompilerLanguage.PYTHON &&
        com.example.network.PythonMlExecutionSupport.usesMatplotlibPlotting(sourceCode)
      ) {
        Spacer(modifier = Modifier.height(10.dp))
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
          border = BorderStroke(1.dp, Color(0xFFFDE68A)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("judge0_no_plot_hint_card")
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Info,
              contentDescription = "No plot rendered",
              tint = Color(0xFFD97706),
              modifier = Modifier.size(18.dp)
            )
            Text(
              text = "Matplotlib script completed without producing a figure. Draw an artist (plt.plot/bar/hist/scatter/pie) and call plt.show().",
              fontSize = 11.5.sp,
              lineHeight = 16.sp,
              color = Color(0xFF92400E)
            )
          }
        }
      }

      if (result != null && result.plotlyCharts.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        GeneratedPlotlyPreviewCard(charts = result.plotlyCharts)
      }

      if (result != null && result.dataTables.isNotEmpty()) {
        Spacer(modifier = Modifier.height(10.dp))
        GeneratedDataTablesCard(tables = result.dataTables)
      }
    }
  }
}

@Composable
private fun Judge0HistoryCard(
  history: List<Judge0RunHistoryEntry>,
  isExecuting: Boolean,
  onRestore: (Judge0RunHistoryEntry) -> Unit,
  onRetry: (Judge0RunHistoryEntry) -> Unit,
  onClearHistory: () -> Unit
) {
  val timeFormatter = remember { SimpleDateFormat("HH:mm:ss", Locale.getDefault()) }

  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("judge0_history_card")
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(
            imageVector = Icons.Default.History,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(18.dp)
          )
          Text(
            text = "Recent Runs (${history.size})",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
        Text(
          text = "Clear History",
          fontSize = 11.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier
            .clickable { onClearHistory() }
            .padding(4.dp)
            .testTag("judge0_clear_history_button")
        )
      }

      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

      history.forEachIndexed { index, entry ->
        val ok = entry.result.success
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable { onRestore(entry) }
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("judge0_history_item_$index"),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Icon(
            imageVector = if (ok) Icons.Default.CheckCircle else Icons.Default.ErrorOutline,
            contentDescription = if (ok) "Accepted" else "Failed",
            tint = if (ok) Color(0xFF10B981) else Color(0xFFEF4444),
            modifier = Modifier.size(18.dp)
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${entry.language.displayName} • ${entry.snippetTitle}",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onSurface,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = buildString {
                append(entry.result.statusDescription.ifBlank { if (ok) "Accepted" else "Error" })
                if (entry.result.executedProvider.isNotBlank()) {
                  append(" • ${entry.result.executedProvider}")
                }
                entry.result.executionTimeSeconds?.let { append(" • ${it}s") }
                append(" • ${timeFormatter.format(Date(entry.timestampMillis))}")
              },
              fontSize = 10.5.sp,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = MaterialTheme.colorScheme.primaryContainer,
            modifier = Modifier
              .defaultMinSize(minHeight = 36.dp)
              .clip(RoundedCornerShape(8.dp))
              .clickable(enabled = !isExecuting) { onRetry(entry) }
              .testTag("judge0_history_retry_$index")
          ) {
            Text(
              text = "Retry",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
            )
          }
          Text(
            text = "Restore",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
        }
      }
    }
  }
}
