package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CompilerLanguage
import com.example.ui.components.InteractiveTerminalPanel
import com.example.ui.components.PbrainCodeEditorCard
import com.example.ui.viewmodel.LinuxCourseUiState
import com.example.ui.viewmodel.LinuxCourseViewModel

@Composable
fun LinuxInterviewTab(
  viewModel: LinuxCourseViewModel,
  uiState: LinuxCourseUiState,
  modifier: Modifier = Modifier
) {
  val filtered = remember(
    viewModel.allInterviewQuestions,
    uiState.selectedInterviewCategory,
    uiState.interviewSearchQuery
  ) {
    val q = uiState.interviewSearchQuery.trim().lowercase()
    viewModel.allInterviewQuestions.filter { item ->
      val catOk = uiState.selectedInterviewCategory == "All" || item.category == uiState.selectedInterviewCategory
      val qOk = q.isEmpty() || item.question.lowercase().contains(q) || item.answer.lowercase().contains(q)
      catOk && qOk
    }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 1160.dp)
        .testTag("linux_interview_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
    item {
      OutlinedTextField(
        value = uiState.interviewSearchQuery,
        onValueChange = { viewModel.onInterviewSearchChanged(it) },
        placeholder = { Text("Search ${viewModel.allInterviewQuestions.size} Linux interview Q&As...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search interview questions") },
        trailingIcon = {
          if (uiState.interviewSearchQuery.isNotEmpty()) {
            IconButton(onClick = { viewModel.onInterviewSearchChanged("") }, modifier = Modifier.minimumInteractiveComponentSize()) {
              Icon(Icons.Default.Clear, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().testTag("linux_interview_search")
      )
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(viewModel.interviewCategories) { cat ->
          FilterChip(
            selected = uiState.selectedInterviewCategory == cat,
            onClick = { viewModel.selectInterviewCategory(cat) },
            label = { Text(cat) },
            modifier = Modifier.minimumInteractiveComponentSize()
          )
        }
      }
    }

    items(filtered, key = { it.id }) { item ->
      val expanded = uiState.expandedInterviewIds.contains(item.id)
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier
          .fillMaxWidth()
          .minimumInteractiveComponentSize()
          .clickable { viewModel.toggleInterviewExpanded(item.id) }
          .testTag("linux_iq_card_${item.id}")
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            LinuxPillBadge(
              text = "#${item.number} • ${item.category} • ${item.difficulty}",
              containerColor = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
            Icon(
              imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
              contentDescription = if (expanded) "Collapse answer" else "Expand answer",
              tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(item.question, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
          if (expanded) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(item.answer, fontSize = 13.sp, lineHeight = 19.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(modifier = Modifier.height(6.dp))
            Text("Key Takeaway: ${item.keyTakeaway}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.primary)
            item.commandOrCodeExample?.let { snippet ->
              Spacer(modifier = Modifier.height(6.dp))
              Text(snippet, fontFamily = FontFamily.Monospace, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.secondary)
            }
          }
        }
      }
    }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LinuxTerminalTab(
  viewModel: LinuxCourseViewModel,
  uiState: LinuxCourseUiState,
  modifier: Modifier = Modifier,
  onOpenCliSimulator: () -> Unit = {}
) {
  val t = uiState.terminalState
  val clipboard = LocalClipboardManager.current
  var saveTitle by rememberSaveable { mutableStateOf("") }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter
  ) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 1160.dp)
        .testTag("linux_terminal_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
    // Language Toggle: Bash 5.0.0 vs C GCC 14.1.0 + Open CLI Terminal
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f)
        ) {
          FilterChip(
            selected = t.selectedLanguage == CompilerLanguage.BASH,
            onClick = { viewModel.selectTerminalLanguage(CompilerLanguage.BASH) },
            label = { Text("Bash 5.0.0") },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_term_lang_bash")
          )
          FilterChip(
            selected = t.selectedLanguage == CompilerLanguage.C,
            onClick = { viewModel.selectTerminalLanguage(CompilerLanguage.C) },
            label = { Text("C (GCC 14.1.0)") },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_term_lang_c")
          )
          OutlinedButton(
            onClick = onOpenCliSimulator,
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_editor_open_cli_btn")
          ) {
            Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("CLI Shell", fontSize = 12.sp)
          }
        }
        IconButton(
          onClick = { clipboard.setText(AnnotatedString(t.code)) },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_terminal_copy_btn")
        ) {
          Icon(Icons.Default.ContentCopy, contentDescription = "Copy code")
        }
      }
    }

    // Quick Starter Samples for active language
    item {
      val samples = remember(t.selectedLanguage) {
        t.selectedLanguage.quickSamples()
      }
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(samples, key = { it.title }) { s ->
          FilterChip(
            selected = t.selectedSampleTitle == s.title,
            onClick = { viewModel.openCodeInCompiler(s.title, s.code, s.stdin, t.selectedLanguage) },
            label = { Text(s.title, fontSize = 11.5.sp) },
            modifier = Modifier.minimumInteractiveComponentSize()
          )
        }
      }
    }

    // Editor
    item {
      PbrainCodeEditorCard(
        code = t.code,
        onCodeChange = { viewModel.updateTerminalCode(it) },
        language = t.selectedLanguage,
        headerTitle = "${t.compilerVersion} • ${t.selectedSampleTitle}",
        editorTestTag = "linux_terminal_code_editor",
        minHeight = 200.dp,
        maxHeight = 400.dp
      )
    }

    // Single vs Batch Stdin Switch
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = if (t.isBatchMode) "Batch Multi-Test-Case Mode" else "Standard Input (stdin)",
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold
        )
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("Batch", fontSize = 12.sp)
          Switch(
            checked = t.isBatchMode,
            onCheckedChange = { viewModel.toggleTerminalBatchMode(it) },
            modifier = Modifier.testTag("linux_terminal_batch_toggle")
          )
        }
      }
      Spacer(modifier = Modifier.height(6.dp))
      if (!t.isBatchMode) {
        OutlinedTextField(
          value = t.stdin,
          onValueChange = { viewModel.updateTerminalStdin(it) },
          label = { Text("Custom stdin (Optional)") },
          textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
          minLines = 2,
          maxLines = 5,
          modifier = Modifier.fillMaxWidth().testTag("linux_terminal_stdin_editor")
        )
      } else {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          t.batchCases.forEach { bc ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              OutlinedTextField(
                value = bc.stdin,
                onValueChange = { viewModel.updateTerminalBatchCase(bc.id, it) },
                label = { Text(bc.label) },
                textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
                modifier = Modifier.weight(1f)
              )
              if (t.batchCases.size > 1) {
                IconButton(
                  onClick = { viewModel.removeTerminalBatchCase(bc.id) },
                  modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                  Icon(Icons.Default.Delete, contentDescription = "Remove batch input")
                }
              }
            }
          }
          OutlinedButton(
            onClick = { viewModel.addTerminalBatchCase("Input ${t.batchCases.size + 1}", "") },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_terminal_add_batch_btn")
          ) {
            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Add Test Case Input")
          }
        }
      }
    }

    // Action Bar: Run / Stop + Reset + Clear Console
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        Button(
          onClick = { if (t.isRunning) viewModel.cancelTerminalRun() else viewModel.runTerminalCode() },
          colors = ButtonDefaults.buttonColors(
            containerColor = if (t.isRunning) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary,
            contentColor = if (t.isRunning) MaterialTheme.colorScheme.onError else MaterialTheme.colorScheme.onTertiary
          ),
          modifier = Modifier
            .weight(1.3f)
            .minimumInteractiveComponentSize()
            .testTag(if (t.isRunning) "linux_terminal_stop_btn" else "linux_terminal_run_btn")
        ) {
          Icon(if (t.isRunning) Icons.Default.Stop else Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text(if (t.isRunning) "Stop Run" else if (t.isBatchMode) "Run Batch" else "Run Code", fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
          onClick = { viewModel.resetTerminalCode() },
          modifier = Modifier.weight(0.9f).minimumInteractiveComponentSize().testTag("linux_terminal_reset_btn")
        ) {
          Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Reset")
        }
        OutlinedButton(
          onClick = { viewModel.clearTerminalOutput() },
          modifier = Modifier.weight(0.9f).minimumInteractiveComponentSize().testTag("linux_terminal_clear_btn")
        ) {
          Text("Clear")
        }
      }
    }

    if (t.isRunning) {
      item {
        LinearProgressIndicator(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("linux_terminal_loading")
        )
      }
    }

    if (!t.isBatchMode) {
      item {
        InteractiveTerminalPanel(
          session = t.interactiveSession,
          languageName = t.selectedLanguage.displayName,
          isRunning = t.isRunning,
          batchStdin = t.stdin,
          onBatchStdinChange = { viewModel.updateTerminalStdin(it) },
          onSubmitInteractiveInput = { viewModel.submitInteractiveInput(it) },
          onSendEof = { viewModel.sendInteractiveEof() },
          onClearConsole = { viewModel.clearTerminalOutput() },
          batchStdinTestTag = "linux_terminal_stdin_editor",
          showBatchStdinEditor = false
        )
      }
    }

    // Console Output & Telemetry (Dark Terminal Output Surface)
    if (t.statusDescription.isNotBlank() || t.programOutput.isNotBlank() || t.compilerError.isNotBlank() || t.runtimeError.isNotBlank() || t.batchResults.isNotEmpty()) {
      item {
        val hasError = t.wasCancelledByUser || t.compilerError.isNotBlank() || t.runtimeError.isNotBlank()
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = Color(0xFF060A10)),
          border = BorderStroke(
            1.dp,
            if (hasError) Color(0xFFEF4444).copy(alpha = 0.65f) else Color(0xFF22C55E).copy(alpha = 0.45f)
          ),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("linux_terminal_output_panel")
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "Console • ${t.statusDescription.ifBlank { t.statusMessage.orEmpty() }}",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = if (hasError) Color(0xFFFCA5A5) else Color(0xFF86EFAC)
              )
              val telemetry = listOfNotNull(
                t.exitStatus?.let { "Exit $it" },
                t.executionTimeSeconds?.let { "${it}s" },
                t.memoryKb?.let { "${it}KB" }
              ).joinToString(" • ")
              if (telemetry.isNotBlank()) {
                Text(
                  text = telemetry,
                  fontFamily = FontFamily.Monospace,
                  fontSize = 11.sp,
                  color = Color(0xFF94A3B8)
                )
              }
            }

            if (t.programOutput.isNotBlank()) {
              Text(
                text = t.programOutput,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = Color(0xFFE2E8F0)
              )
            } else if (!hasError && t.batchResults.isEmpty() && !t.isRunning) {
              Text(
                text = "(Program exited cleanly with no stdout output.)",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.5.sp,
                color = Color(0xFF94A3B8)
              )
            }

            if (t.compilerError.isNotBlank()) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF2A0B10),
                border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.4f))
              ) {
                Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                  Text(
                    text = "SYNTAX / COMPILER ERROR",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFCA5A5)
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = t.compilerError,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = Color(0xFFFEE2E2)
                  )
                }
              }
            }

            if (t.runtimeError.isNotBlank()) {
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFF2A0B10),
                border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.4f))
              ) {
                Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                  Text(
                    text = "STDERR / RUNTIME ERROR",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFFCA5A5)
                  )
                  Spacer(modifier = Modifier.height(4.dp))
                  Text(
                    text = t.runtimeError,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = Color(0xFFFEE2E2)
                  )
                }
              }
            }

            t.batchResults.forEach { res ->
              Box(
                modifier = Modifier
                  .fillMaxWidth()
                  .background(Color(0xFF0F172A), RoundedCornerShape(8.dp))
                  .padding(8.dp)
              ) {
                Text(
                  text = "[${res.label}] ${if (res.passed) "OK" else "ERR"} -> ${res.actualOutput.ifBlank { res.errorMessage }}",
                  fontFamily = FontFamily.Monospace,
                  fontSize = 11.5.sp,
                  color = if (res.passed) Color(0xFF86EFAC) else Color(0xFFFCA5A5)
                )
              }
            }
          }
        }
      }
    }

    // Save Script Bar & Saved Scripts
    item {
      Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = saveTitle,
          onValueChange = { saveTitle = it },
          placeholder = { Text("Script title...") },
          singleLine = true,
          modifier = Modifier.weight(1f)
        )
        Button(
          onClick = { viewModel.saveCurrentScript(saveTitle); saveTitle = "" },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_terminal_save_btn")
        ) {
          Icon(Icons.Default.BookmarkAdd, contentDescription = "Save script")
        }
      }
    }

    if (uiState.progress.savedScripts.isNotEmpty()) {
      item {
        Text("Saved Scripts (${uiState.progress.savedScripts.size})", fontWeight = FontWeight.Bold, fontSize = 13.5.sp)
      }
      items(uiState.progress.savedScripts, key = { it.id }) { saved ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f).clickable { viewModel.loadSavedScript(saved) }) {
            Text(saved.title, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(saved.languageId.uppercase(), fontSize = 11.sp, color = MaterialTheme.colorScheme.secondary)
          }
          IconButton(onClick = { viewModel.deleteSavedScript(saved.id) }, modifier = Modifier.minimumInteractiveComponentSize()) {
            Icon(Icons.Default.Delete, contentDescription = "Delete saved script")
          }
        }
      }
    }
    }
  }
}
