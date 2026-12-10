package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BookmarkAdd
import androidx.compose.material.icons.filled.ClearAll
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlaylistPlay
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.model.CompilerLanguage
import com.example.model.JavaCompilerUiState
import com.example.network.InteractiveExecutionPhase
import com.example.ui.components.CodeEditorHelpers
import com.example.ui.components.CodeSyntaxVisualTransformation
import com.example.ui.components.CompilerErrorActionRow
import com.example.ui.components.CompilerHealthStatusStrip
import com.example.ui.components.InteractiveTerminalPanel
import com.example.ui.viewmodel.JavaCourseUiState
import com.example.ui.viewmodel.JavaCourseViewModel

@Composable
fun JavaCompilerTab(
  viewModel: JavaCourseViewModel,
  uiState: JavaCourseUiState,
  modifier: Modifier = Modifier
) {
  val cs = uiState.compilerState
  val savedPrograms = uiState.progress.savedPrograms
  var showSaveDialog by remember { mutableStateOf(false) }
  var saveTitleInput by remember(cs.selectedSampleTitle) { mutableStateOf(cs.selectedSampleTitle) }
  val clipboardManager = LocalClipboardManager.current
  var copiedFeedback by remember { mutableStateOf(false) }

  LaunchedEffect(copiedFeedback) {
    if (copiedFeedback) {
      kotlinx.coroutines.delay(1600)
      copiedFeedback = false
    }
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 10.dp)
      .testTag("java_compiler_scroll"),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    // Version Header Strip
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = Color(0xFFFFFBEB),
      border = BorderStroke(1.dp, Color(0xFFFDE68A)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(cs.targetSpecVersion, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9A3412))
        Text("Engine: ${cs.compilerVersion}", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF475569))
      }
    }

    CompilerHealthStatusStrip(testTagPrefix = "java_compiler")

    // Quick Java Preset Samples
    Row(
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .testTag("java_compiler_samples_row")
    ) {
      val greetingSelected = cs.selectedSampleTitle == "Welcome Greeting (Scanner)"
      FilterChip(
        selected = greetingSelected,
        onClick = {
          viewModel.openCodeInCompiler(
            title = "Welcome Greeting (Scanner)",
            code = JavaCompilerUiState.DEFAULT_JAVA_PROGRAM,
            stdin = JavaCompilerUiState.DEFAULT_JAVA_STDIN
          )
        },
        label = { Text("Scanner Greeting", fontSize = 12.sp) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFFEF3C7), selectedLabelColor = Color(0xFF9A3412)),
        modifier = Modifier.testTag("java_sample_greeting")
      )
      viewModel.allPrograms.take(6).forEach { prog ->
        val label = "${prog.number}. ${prog.title}"
        FilterChip(
          selected = cs.selectedSampleTitle == label,
          onClick = { viewModel.openCodeInCompiler(label, prog.sourceCode, prog.sampleStdin) },
          label = { Text(prog.title, fontSize = 12.sp) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFFEF3C7), selectedLabelColor = Color(0xFF9A3412))
        )
      }
    }

    // Saved Programs
    if (savedPrograms.isNotEmpty()) {
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())
      ) {
        savedPrograms.forEach { saved ->
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFFECFDF5),
            border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
            modifier = Modifier.clickable { viewModel.loadSavedProgram(saved) }
          ) {
            Row(
              modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(saved.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF065F46))
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                Icons.Default.Close,
                contentDescription = "Delete saved Java program",
                tint = Color(0xFF047857),
                modifier = Modifier.size(16.dp).clickable { viewModel.deleteSavedProgram(saved.id) }
              )
            }
          }
        }
      }
    }

    // Action Toolbar
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
      Button(
        onClick = { viewModel.runCompilerCode() },
        enabled = !cs.isRunning && !cs.isBatchRunning,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        modifier = Modifier.testTag("java_compiler_run_button")
      ) {
        if (cs.isRunning) {
          CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Running...", fontWeight = FontWeight.Bold)
        } else {
          Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Run", fontWeight = FontWeight.Bold)
        }
      }
      OutlinedButton(
        onClick = { viewModel.resetCompilerCode() },
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = Modifier.testTag("java_compiler_reset_button")
      ) {
        Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(17.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Reset")
      }
      OutlinedButton(
        onClick = { showSaveDialog = true },
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = Modifier.testTag("java_compiler_save_button")
      ) {
        Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(17.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Save")
      }
      Spacer(modifier = Modifier.weight(1f))
      IconButton(
        onClick = { viewModel.clearCompilerOutput() },
        modifier = Modifier.testTag("java_compiler_clear_output_button")
      ) {
        Icon(Icons.Default.ClearAll, contentDescription = "Clear output", tint = Color(0xFF475569))
      }
    }

    val displayedStatus = if (copiedFeedback) "Java code copied to clipboard." else cs.statusMessage
    if (!displayedStatus.isNullOrBlank()) {
      Text(
        text = displayedStatus,
        fontSize = 12.sp,
        fontWeight = FontWeight.Medium,
        color = when {
          copiedFeedback -> Color(0xFF059669)
          cs.interactiveSession.phase == InteractiveExecutionPhase.WAITING_FOR_INPUT -> Color(0xFFD97706)
          cs.compilerError.isNotEmpty() || cs.runtimeError.isNotEmpty() -> Color(0xFFDC2626)
          cs.exitStatus == "0" -> Color(0xFF059669)
          else -> Color(0xFFD97706)
        },
        modifier = Modifier.testTag("java_compiler_status_text")
      )
    }

    JavaCodeEditorCard(
      code = cs.code,
      compilerVersion = cs.compilerVersion,
      onCodeChange = { viewModel.updateCompilerCode(it) },
      onCopyCode = {
        clipboardManager.setText(AnnotatedString(cs.code))
        copiedFeedback = true
      },
      onClearCode = { viewModel.clearCompilerCode() }
    )

    // Standard Stdin Card
    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(12.dp)) {
        Text("Input (stdin)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF334155))
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
          value = cs.stdin,
          onValueChange = { viewModel.updateCompilerStdin(it) },
          placeholder = { Text("Pre-fill stdin (optional), or leave blank for interactive prompts") },
          textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.5.sp),
          minLines = 2,
          maxLines = 4,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth().testTag("java_compiler_stdin_input")
        )
      }
    }

    InteractiveTerminalPanel(
      session = cs.interactiveSession,
      languageName = "Java",
      isRunning = cs.isRunning,
      batchStdin = cs.stdin,
      onBatchStdinChange = { viewModel.updateCompilerStdin(it) },
      onSubmitInteractiveInput = { viewModel.submitInteractiveInput(it) },
      onSendEof = { viewModel.sendInteractiveEof() },
      onClearConsole = { viewModel.clearCompilerOutput() },
      batchStdinTestTag = "java_compiler_stdin_input",
      showBatchStdinEditor = false
    )

    // Error Card
    if (cs.compilerError.isNotBlank() || cs.runtimeError.isNotBlank()) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
        modifier = Modifier.fillMaxWidth().testTag("java_compiler_error_card")
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.ErrorOutline, contentDescription = "Error", tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (cs.compilerError.isNotBlank()) "javac Compilation Error" else cs.statusDescription.ifBlank { "Runtime Exception" },
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = Color(0xFF991B1B),
              modifier = Modifier.weight(1f)
            )
            Text(
              text = "Dismiss",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFB91C1C),
              modifier = Modifier.clickable { viewModel.clearCompilerOutput() }.padding(4.dp)
            )
          }
          if (cs.compilerError.isNotBlank()) {
            Text(cs.compilerError, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF7F1D1D))
          }
          if (cs.runtimeError.isNotBlank()) {
            Text(cs.runtimeError, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF7F1D1D))
          }
          CompilerErrorActionRow(
            isRunning = cs.isRunning,
            onRetryClick = { viewModel.runCompilerCode() },
            testTagPrefix = "java_compiler"
          )
        }
      }
    }

    // Output Card
    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
      modifier = Modifier.fillMaxWidth().testTag("java_compiler_output_card")
    ) {
      Column(modifier = Modifier.padding(12.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Terminal, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(17.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Program Output", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE2E8F0))
          }
          Text(
            text = "Clear Output",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF38BDF8),
            modifier = Modifier.clickable { viewModel.clearCompilerOutput() }.padding(4.dp)
          )
        }
        if (cs.statusDescription.isNotBlank() || cs.executionTimeSeconds != null || cs.memoryKb != null) {
          Spacer(modifier = Modifier.height(6.dp))
          Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (cs.statusDescription.isNotBlank()) {
              Surface(shape = RoundedCornerShape(6.dp), color = if (cs.exitStatus == "0") Color(0xFF064E3B) else Color(0xFF1E293B)) {
                Text("Status: ${cs.statusDescription}", fontSize = 11.sp, color = if (cs.exitStatus == "0") Color(0xFF6EE7B7) else Color(0xFFCBD5E1), modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
              }
            }
            cs.executionTimeSeconds?.let { sec ->
              Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF1E293B)) {
                Text("Time: ${sec}s", fontSize = 11.sp, color = Color(0xFF93C5FD), modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
              }
            }
            cs.memoryKb?.let { kb ->
              Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF1E293B)) {
                Text("Memory: $kb KB", fontSize = 11.sp, color = Color(0xFFFDE047), modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp))
              }
            }
          }
        }
        Spacer(modifier = Modifier.height(8.dp))
        Box(
          modifier = Modifier.fillMaxWidth().heightIn(min = 84.dp).background(Color(0xFF020617), RoundedCornerShape(8.dp)).padding(10.dp)
        ) {
          Text(
            text = cs.programOutput.ifEmpty {
              when {
                cs.isRunning -> "Executing Java program on Judge0..."
                cs.exitStatus == "0" -> "(Program completed with empty output)"
                else -> "Tap Run to execute Main.java and view real output."
              }
            },
            fontFamily = FontFamily.Monospace,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            color = if (cs.programOutput.isNotEmpty()) Color(0xFF34D399) else Color(0xFF64748B)
          )
        }
      }
    }

    // Batch Input Runner Card
    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Batch Test Runner (separate cases with --- line)", fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
        OutlinedTextField(
          value = cs.batchInputsText,
          onValueChange = { viewModel.updateBatchInputsText(it) },
          textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
          minLines = 3,
          maxLines = 6,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.fillMaxWidth().testTag("java_batch_stdin_input")
        )
        OutlinedButton(
          onClick = { viewModel.runBatchInputs() },
          enabled = !cs.isRunning && !cs.isBatchRunning,
          modifier = Modifier.testTag("java_batch_run_button")
        ) {
          Icon(Icons.Default.PlaylistPlay, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (cs.isBatchRunning) "Running Batch..." else "Run All Batch Cases", fontWeight = FontWeight.SemiBold)
        }
        cs.batchResults.forEach { b ->
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (b.success) Color(0xFFECFDF5) else Color(0xFFFEF2F2),
            border = BorderStroke(1.dp, if (b.success) Color(0xFFA7F3D0) else Color(0xFFFCA5A5)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(8.dp)) {
              Text("Case #${b.caseIndex} (${b.stdin}) • ${if (b.success) "OK" else "Error"}", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color(0xFF0F172A))
              if (b.output.isNotBlank()) Text(b.output, fontFamily = FontFamily.Monospace, fontSize = 11.5.sp, color = Color(0xFF065F46))
              if (b.errorMessage.isNotBlank()) Text(b.errorMessage, fontFamily = FontFamily.Monospace, fontSize = 11.5.sp, color = Color(0xFF991B1B))
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }

  if (showSaveDialog) {
    AlertDialog(
      onDismissRequest = { showSaveDialog = false },
      title = { Text("Save Java Program", fontWeight = FontWeight.Bold) },
      text = {
        OutlinedTextField(
          value = saveTitleInput,
          onValueChange = { saveTitleInput = it },
          label = { Text("Program Name") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
      },
      confirmButton = {
        Button(onClick = {
          viewModel.saveCurrentProgram(saveTitleInput)
          showSaveDialog = false
        }) { Text("Save") }
      },
      dismissButton = {
        TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
      }
    )
  }
}

@Composable
private fun JavaCodeEditorCard(
  code: String,
  compilerVersion: String,
  onCodeChange: (String) -> Unit,
  onCopyCode: () -> Unit,
  onClearCode: () -> Unit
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
  val syntaxVisual = remember { CodeSyntaxVisualTransformation(CompilerLanguage.JAVA) }
  val lines = remember(code) { code.ifEmpty { "" }.split('\n') }
  val lineNumbersText = remember(lines.size) { (1..lines.size.coerceAtLeast(1)).joinToString("\n") }

  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2E)),
    modifier = Modifier.fillMaxWidth().heightIn(min = 230.dp, max = 330.dp)
  ) {
    Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
      Row(modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text("Main.java ($compilerVersion)", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF94A3B8), maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("${lines.size} lines", fontSize = 11.sp, color = Color(0xFF64748B))
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onCopyCode() }.padding(2.dp).testTag("java_compiler_copy_button")) {
            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Java code", tint = Color(0xFF38BDF8), modifier = Modifier.size(13.dp))
            Spacer(modifier = Modifier.width(3.dp))
            Text("Copy", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF38BDF8))
          }
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.clickable { onClearCode() }.padding(2.dp).testTag("java_compiler_clear_code_button")) {
            Icon(Icons.Default.DeleteOutline, contentDescription = "Clear Java code", tint = Color(0xFFFCA5A5), modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(2.dp))
            Text("Clear", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFFFCA5A5))
          }
        }
      }
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color(0xFF141622), RoundedCornerShape(10.dp))
          .border(1.dp, Color(0xFF334155), RoundedCornerShape(10.dp))
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 8.dp, vertical = 10.dp)
      ) {
        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
          Text(
            text = lineNumbersText,
            style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF64748B), textAlign = TextAlign.End),
            modifier = Modifier.widthIn(min = 26.dp).padding(end = 10.dp)
          )
          Box(modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState())) {
            BasicTextField(
              value = textFieldValue,
              onValueChange = { incoming ->
                val adjusted = CodeEditorHelpers.applyAutoIndentation(textFieldValue, incoming)
                textFieldValue = adjusted
                if (adjusted.text != code) onCodeChange(adjusted.text)
              },
              textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFFF8FAFC)),
              cursorBrush = SolidColor(Color(0xFFFBBF24)),
              visualTransformation = syntaxVisual,
              modifier = Modifier.fillMaxWidth().widthIn(min = 240.dp).heightIn(min = 160.dp).testTag("java_compiler_code_editor")
            )
          }
        }
      }
    }
  }
}
