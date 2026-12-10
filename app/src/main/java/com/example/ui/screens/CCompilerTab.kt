package com.example.ui.screens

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
import androidx.compose.foundation.layout.fillMaxHeight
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
import com.example.model.CCompilerUiState
import com.example.model.CPracticalProgram
import com.example.model.CSavedProgram
import com.example.model.CompilerLanguage
import com.example.network.InteractiveExecutionPhase
import com.example.ui.components.CodeEditorHelpers
import com.example.ui.components.CodeSyntaxVisualTransformation
import com.example.ui.components.CompilerErrorActionRow
import com.example.ui.components.CompilerHealthStatusStrip
import com.example.ui.components.GeneratedDataTablesCard
import com.example.ui.components.GeneratedPlotlyPreviewCard
import com.example.ui.components.GeneratedPlotsPreviewCard
import com.example.ui.components.InteractiveTerminalPanel
import com.example.ui.components.PythonMlRuntimeStrip

@Composable
fun CCompilerTab(
  compilerState: CCompilerUiState,
  samplePrograms: List<CPracticalProgram>,
  savedPrograms: List<CSavedProgram>,
  onSelectLanguage: (CompilerLanguage) -> Unit,
  onCodeChange: (String) -> Unit,
  onClearCodeClick: () -> Unit,
  onStdinChange: (String) -> Unit,
  onRunClick: () -> Unit,
  onResetClick: () -> Unit,
  onClearOutputClick: () -> Unit,
  onSelectSample: (title: String, code: String, stdin: String) -> Unit,
  onSaveProgram: (title: String) -> Unit,
  onLoadSavedProgram: (CSavedProgram) -> Unit,
  onDeleteSavedProgram: (String) -> Unit,
  onSubmitInteractiveInput: (String) -> Unit = {},
  onSendEof: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  var showSaveDialog by remember { mutableStateOf(false) }
  var saveTitleInput by remember(compilerState.selectedSampleTitle) {
    mutableStateOf(compilerState.selectedSampleTitle)
  }
  val clipboardManager = LocalClipboardManager.current
  var copiedFeedback by remember { mutableStateOf(false) }

  LaunchedEffect(copiedFeedback) {
    if (copiedFeedback) {
      kotlinx.coroutines.delay(1600)
      copiedFeedback = false
    }
  }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWide = maxWidth >= 720.dp

    Column(
      modifier = Modifier
        .fillMaxSize()
        .then(if (isWide) Modifier else Modifier.verticalScroll(rememberScrollState()))
        .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      CompilerHealthStatusStrip(testTagPrefix = "compiler")

      // Language Selector Strip (All 12 Compiler Languages)
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "Language",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF475569)
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("compiler_languages_row")
        ) {
          CompilerLanguage.entries.forEach { lang ->
            val selected = compilerState.selectedLanguage == lang
            FilterChip(
              selected = selected,
              onClick = { onSelectLanguage(lang) },
              label = { Text(lang.displayName, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFFDBEAFE),
                selectedLabelColor = Color(0xFF1E40AF)
              ),
              modifier = Modifier.testTag("compiler_lang_${lang.id}")
            )
          }
        }
      }

      // Language-Aware Sample Programs Selector Strip
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        val activeLang = compilerState.selectedLanguage
        Text(
          text = if (activeLang == CompilerLanguage.C) {
            "Sample C Programs"
          } else {
            "Sample ${activeLang.displayName} Programs"
          },
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF475569)
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("compiler_samples_row")
        ) {
          if (activeLang == CompilerLanguage.C) {
            samplePrograms.take(10).forEach { sample ->
              val title = "${sample.number}. ${sample.title}"
              val selected = compilerState.selectedSampleTitle == title ||
                compilerState.selectedSampleTitle == sample.title
              FilterChip(
                selected = selected,
                onClick = { onSelectSample(title, sample.sourceCode, sample.sampleStdin) },
                label = { Text(sample.title, fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = Color(0xFFDBEAFE),
                  selectedLabelColor = Color(0xFF1E40AF)
                )
              )
            }
          } else {
            activeLang.quickSamples().forEach { sample ->
              val title = "${activeLang.displayName}: ${sample.title}"
              val selected = compilerState.selectedSampleTitle == title ||
                compilerState.selectedSampleTitle == sample.title
              FilterChip(
                selected = selected,
                onClick = { onSelectSample(title, sample.code, sample.stdin) },
                label = { Text(sample.title, fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = Color(0xFFDBEAFE),
                  selectedLabelColor = Color(0xFF1E40AF)
                )
              )
            }
          }
        }
      }

      if (compilerState.selectedLanguage == CompilerLanguage.PYTHON) {
        PythonMlRuntimeStrip(
          code = compilerState.code,
          onLoadDatasetSample = onSelectSample
        )
      }

      // Saved Programs Strip (if any)
      if (savedPrograms.isNotEmpty()) {
        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Saved Programs (${savedPrograms.size})",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF065F46)
          )
          Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
          ) {
            savedPrograms.forEach { saved ->
              Surface(
                shape = RoundedCornerShape(20.dp),
                color = Color(0xFFECFDF5),
                border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
                modifier = Modifier.clickable { onLoadSavedProgram(saved) }
              ) {
                Row(
                  modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = saved.title,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF065F46)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Delete saved program",
                    tint = Color(0xFF047857),
                    modifier = Modifier
                      .size(16.dp)
                      .clickable { onDeleteSavedProgram(saved.id) }
                  )
                }
              }
            }
          }
        }
      }

      // Action Toolbar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Button(
          onClick = onRunClick,
          enabled = !compilerState.isRunning,
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
          modifier = Modifier.testTag("compiler_run_button")
        ) {
          if (compilerState.isRunning) {
            CircularProgressIndicator(
              color = Color.White,
              strokeWidth = 2.dp,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text("Running...", fontWeight = FontWeight.Bold)
          } else {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Run", fontWeight = FontWeight.Bold)
          }
        }

        OutlinedButton(
          onClick = onResetClick,
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
          modifier = Modifier.testTag("compiler_reset_button")
        ) {
          Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(17.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Reset")
        }

        OutlinedButton(
          onClick = { showSaveDialog = true },
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
          modifier = Modifier.testTag("compiler_save_button")
        ) {
          Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(17.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Save")
        }

        Spacer(modifier = Modifier.weight(1f))

        IconButton(
          onClick = onClearOutputClick,
          modifier = Modifier.testTag("compiler_clear_output_button")
        ) {
          Icon(
            imageVector = Icons.Default.ClearAll,
            contentDescription = "Clear output",
            tint = Color(0xFF475569)
          )
        }
      }

      val displayedStatus = if (copiedFeedback) {
        "Code copied to clipboard."
      } else {
        compilerState.statusMessage
      }

      if (!displayedStatus.isNullOrBlank()) {
        Text(
          text = displayedStatus,
          fontSize = 12.sp,
          fontWeight = FontWeight.Medium,
          color = when {
            copiedFeedback -> Color(0xFF059669)
            compilerState.interactiveSession.phase == InteractiveExecutionPhase.WAITING_FOR_INPUT -> Color(0xFFD97706)
            compilerState.compilerError.isNotEmpty() || compilerState.runtimeError.isNotEmpty() -> Color(0xFFDC2626)
            compilerState.exitStatus == "0" -> Color(0xFF059669)
            else -> Color(0xFF2563EB)
          },
          modifier = Modifier.testTag("compiler_status_text")
        )
      }

      // Responsive Editor + I/O Area
      if (isWide) {
        Row(
          modifier = Modifier
            .weight(1f)
            .fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          CodeEditorPane(
            language = compilerState.selectedLanguage,
            compilerVersion = compilerState.compilerVersion,
            code = compilerState.code,
            onCodeChange = onCodeChange,
            onCopyCode = {
              clipboardManager.setText(AnnotatedString(compilerState.code))
              copiedFeedback = true
            },
            onClearCode = onClearCodeClick,
            modifier = Modifier
              .weight(0.56f)
              .fillMaxHeight()
              .verticalScroll(rememberScrollState())
          )
          CompilerIOPane(
            compilerState = compilerState,
            onStdinChange = onStdinChange,
            onSubmitInteractiveInput = onSubmitInteractiveInput,
            onSendEof = onSendEof,
            onClearOutput = onClearOutputClick,
            onRetryClick = onRunClick,
            modifier = Modifier
              .weight(0.44f)
              .fillMaxHeight()
              .verticalScroll(rememberScrollState())
          )
        }
      } else {
        CodeEditorPane(
          language = compilerState.selectedLanguage,
          compilerVersion = compilerState.compilerVersion,
          code = compilerState.code,
          onCodeChange = onCodeChange,
          onCopyCode = {
            clipboardManager.setText(AnnotatedString(compilerState.code))
            copiedFeedback = true
          },
          onClearCode = onClearCodeClick,
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 230.dp, max = 330.dp)
        )
        CompilerIOPane(
          compilerState = compilerState,
          onStdinChange = onStdinChange,
          onSubmitInteractiveInput = onSubmitInteractiveInput,
          onSendEof = onSendEof,
          onClearOutput = onClearOutputClick,
          onRetryClick = onRunClick,
          modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))
      }
    }
  }

  if (showSaveDialog) {
    AlertDialog(
      onDismissRequest = { showSaveDialog = false },
      title = { Text("Save Program", fontWeight = FontWeight.Bold) },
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
          onSaveProgram(saveTitleInput)
          showSaveDialog = false
        }) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showSaveDialog = false }) {
          Text("Cancel")
        }
      }
    )
  }
}

@Composable
private fun CodeEditorPane(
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
    modifier = modifier,
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2E))
  ) {
    Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "${language.fileName} ($compilerVersion)",
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color(0xFF94A3B8),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text(
            text = "${lines.size} lines",
            fontSize = 11.sp,
            color = Color(0xFF64748B)
          )
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clickable { onCopyCode() }
              .padding(horizontal = 4.dp, vertical = 2.dp)
              .testTag("compiler_copy_code_button")
          ) {
            Icon(
              imageVector = Icons.Default.ContentCopy,
              contentDescription = "Copy code",
              tint = Color(0xFF38BDF8),
              modifier = Modifier.size(13.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
            Text(
              text = "Copy",
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF38BDF8)
            )
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .clickable { onClearCode() }
              .padding(horizontal = 4.dp, vertical = 2.dp)
              .testTag("compiler_clear_code_button")
          ) {
            Icon(
              imageVector = Icons.Default.DeleteOutline,
              contentDescription = "Clear code",
              tint = Color(0xFFFCA5A5),
              modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(2.dp))
            Text(
              text = "Clear",
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFFFCA5A5)
            )
          }
        }
      }

      // Synchronized Line Numbers + Syntax-Highlighted Code Editor with Auto-Indentation
      Box(
        modifier = Modifier
          .fillMaxSize()
          .background(Color(0xFF141622), RoundedCornerShape(10.dp))
          .border(1.dp, Color(0xFF334155), RoundedCornerShape(10.dp))
          .verticalScroll(editorScrollState)
          .padding(horizontal = 8.dp, vertical = 10.dp)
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
              .testTag("compiler_line_numbers")
          )

          Box(
            modifier = Modifier
              .weight(1f)
              .horizontalScroll(rememberScrollState())
          ) {
            if (textFieldValue.text.isEmpty()) {
              Text(
                text = "Write ${language.displayName} code here...",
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
                .heightIn(min = 160.dp)
                .testTag("compiler_code_editor")
            )
          }
        }
      }
    }
  }
}

@Composable
private fun CompilerIOPane(
  compilerState: CCompilerUiState,
  onStdinChange: (String) -> Unit,
  onSubmitInteractiveInput: (String) -> Unit,
  onSendEof: () -> Unit,
  onClearOutput: () -> Unit,
  onRetryClick: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier,
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    // Stdin Input Section
    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(12.dp)) {
        Text(
          text = "Input (stdin)",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF334155)
        )
        Spacer(modifier = Modifier.height(6.dp))
        OutlinedTextField(
          value = compilerState.stdin,
          onValueChange = onStdinChange,
          placeholder = { Text("Pre-fill stdin (optional), or leave blank for interactive prompts") },
          textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.5.sp),
          minLines = 2,
          maxLines = 4,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("compiler_stdin_input")
        )
      }
    }

    InteractiveTerminalPanel(
      session = compilerState.interactiveSession,
      languageName = compilerState.selectedLanguage.displayName,
      isRunning = compilerState.isRunning,
      batchStdin = compilerState.stdin,
      onBatchStdinChange = onStdinChange,
      onSubmitInteractiveInput = onSubmitInteractiveInput,
      onSendEof = onSendEof,
      onClearConsole = onClearOutput,
      batchStdinTestTag = "compiler_stdin_input",
      showBatchStdinEditor = false
    )

    // Compilation & Runtime Errors Card
    if (compilerState.compilerError.isNotBlank() || compilerState.runtimeError.isNotBlank()) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("compiler_error_card")
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(
              imageVector = Icons.Default.ErrorOutline,
              contentDescription = "Error",
              tint = Color(0xFFDC2626),
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = when {
                compilerState.compilerError.isNotBlank() -> "Compilation Error"
                compilerState.statusDescription.isNotBlank() -> compilerState.statusDescription
                else -> "Runtime Error"
              },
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
              modifier = Modifier
                .clickable { onClearOutput() }
                .padding(horizontal = 4.dp, vertical = 2.dp)
            )
          }
          if (compilerState.compilerError.isNotBlank()) {
            Text(
              text = compilerState.compilerError,
              fontFamily = FontFamily.Monospace,
              fontSize = 12.sp,
              color = Color(0xFF7F1D1D)
            )
          }
          if (compilerState.runtimeError.isNotBlank()) {
            Text(
              text = compilerState.runtimeError,
              fontFamily = FontFamily.Monospace,
              fontSize = 12.sp,
              color = Color(0xFF7F1D1D)
            )
          }
          CompilerErrorActionRow(
            isRunning = compilerState.isRunning,
            onRetryClick = onRetryClick,
            testTagPrefix = "compiler"
          )
        }
      }
    }

    // Output Card
    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("compiler_output_card")
    ) {
      Column(modifier = Modifier.padding(12.dp)) {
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
              modifier = Modifier.size(17.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Program Output",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFE2E8F0)
            )
          }
          Text(
            text = "Clear Output",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF38BDF8),
            modifier = Modifier
              .clickable { onClearOutput() }
              .padding(4.dp)
              .testTag("clear_output_text_btn")
          )
        }

        // Execution Status, Time & Memory Metadata Row
        if (compilerState.statusDescription.isNotBlank() ||
          compilerState.executionTimeSeconds != null ||
          compilerState.memoryKb != null
        ) {
          Spacer(modifier = Modifier.height(6.dp))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState())
              .testTag("compiler_metrics_row"),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            if (compilerState.statusDescription.isNotBlank()) {
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (compilerState.exitStatus == "0") Color(0xFF064E3B) else Color(0xFF1E293B)
              ) {
                Text(
                  text = "Status: ${compilerState.statusDescription}",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = if (compilerState.exitStatus == "0") Color(0xFF6EE7B7) else Color(0xFFCBD5E1),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
              }
            }
            compilerState.executionTimeSeconds?.let { sec ->
              Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF1E293B)) {
                Text(
                  text = "Time: ${sec}s",
                  fontSize = 11.sp,
                  color = Color(0xFF93C5FD),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
              }
            }
            compilerState.memoryKb?.let { kb ->
              Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF1E293B)) {
                Text(
                  text = "Memory: $kb KB",
                  fontSize = 11.sp,
                  color = Color(0xFFFDE047),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
              }
            }
          }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 90.dp)
            .background(Color(0xFF020617), RoundedCornerShape(8.dp))
            .padding(10.dp)
        ) {
          val hasRichOutput = compilerState.generatedPlots.isNotEmpty() ||
            compilerState.plotlyCharts.isNotEmpty() ||
            compilerState.dataTables.isNotEmpty()
          Text(
            text = compilerState.programOutput.ifEmpty {
              when {
                compilerState.isRunning -> "Executing ${compilerState.selectedLanguage.displayName} program on Judge0..."
                hasRichOutput -> buildString {
                  val parts = buildList {
                    if (compilerState.generatedPlots.isNotEmpty()) add("${compilerState.generatedPlots.size} plot(s)")
                    if (compilerState.plotlyCharts.isNotEmpty()) add("${compilerState.plotlyCharts.size} Plotly chart(s)")
                    if (compilerState.dataTables.isNotEmpty()) add("${compilerState.dataTables.size} table(s)")
                  }
                  append("Rendered ${parts.joinToString(", ")} below.")
                }
                compilerState.exitStatus == "0" -> "(Program completed with empty output)"
                else -> "Tap Run to compile and view program output here."
              }
            },
            fontFamily = FontFamily.Monospace,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            color = if (compilerState.programOutput.isNotEmpty() || hasRichOutput) Color(0xFF34D399) else Color(0xFF64748B)
          )
        }

        if (compilerState.generatedPlots.isNotEmpty()) {
          Spacer(modifier = Modifier.height(10.dp))
          GeneratedPlotsPreviewCard(plots = compilerState.generatedPlots)
        }

        if (compilerState.plotlyCharts.isNotEmpty()) {
          Spacer(modifier = Modifier.height(10.dp))
          GeneratedPlotlyPreviewCard(charts = compilerState.plotlyCharts)
        }

        if (compilerState.dataTables.isNotEmpty()) {
          Spacer(modifier = Modifier.height(10.dp))
          GeneratedDataTablesCard(tables = compilerState.dataTables)
        }
      }
    }
  }
}
