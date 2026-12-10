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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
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
import com.example.model.CompilerLanguage
import com.example.model.CppCompilerUiState
import com.example.network.InteractiveExecutionPhase
import com.example.ui.components.CodeEditorHelpers
import com.example.ui.components.CodeSnippetView
import com.example.ui.components.CodeSyntaxVisualTransformation
import com.example.ui.components.CompilerErrorActionRow
import com.example.ui.components.CompilerHealthStatusStrip
import com.example.ui.components.InteractiveTerminalPanel
import com.example.ui.components.PbrainSearchBar
import com.example.ui.viewmodel.CppCourseUiState
import com.example.ui.viewmodel.CppCourseViewModel

@Composable
fun CppInterviewTab(
  viewModel: CppCourseViewModel,
  uiState: CppCourseUiState,
  modifier: Modifier = Modifier
) {
  val query = uiState.interviewSearchQuery.trim().lowercase()
  val filtered = remember(uiState.selectedInterviewCategory, query, viewModel.allInterviewQuestions) {
    viewModel.allInterviewQuestions.filter { iq ->
      val catOk = uiState.selectedInterviewCategory == "All" ||
        iq.category.equals(uiState.selectedInterviewCategory, ignoreCase = true)
      val qOk = query.isEmpty() ||
        iq.question.lowercase().contains(query) ||
        iq.answer.lowercase().contains(query) ||
        iq.category.lowercase().contains(query)
      catOk && qOk
    }
  }

  Column(modifier = modifier.fillMaxSize()) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(Color.White)
        .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      PbrainSearchBar(
        query = uiState.interviewSearchQuery,
        onQueryChange = { viewModel.onInterviewSearchChanged(it) },
        placeholderText = "Search 100 C++ interview questions..."
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .testTag("cpp_interview_categories_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        viewModel.interviewCategories.forEach { cat ->
          val selected = uiState.selectedInterviewCategory == cat
          FilterChip(
            selected = selected,
            onClick = { viewModel.selectInterviewCategory(cat) },
            label = { Text(cat, fontSize = 12.sp) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = Color(0xFFEDE9FE),
              selectedLabelColor = Color(0xFF5B21B6)
            ),
            modifier = Modifier.testTag("cpp_iq_cat_${cat.lowercase().replace(" ", "_")}")
          )
        }
      }
    }

    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .testTag("cpp_interview_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      items(filtered, key = { it.id }) { item ->
        val expanded = uiState.expandedInterviewIds.contains(item.id)
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = Color.White),
          border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { viewModel.toggleInterviewExpanded(item.id) }
            .testTag("cpp_iq_card_${item.id}")
        ) {
          Column(modifier = Modifier.padding(14.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFEDE9FE)) {
                Text(
                  text = "#${item.number} • ${item.category}",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF5B21B6),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
              }
              Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse answer" else "Expand answer",
                tint = Color(0xFF64748B)
              )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
              text = item.question,
              fontWeight = FontWeight.Bold,
              fontSize = 14.sp,
              color = Color(0xFF0F172A)
            )
            if (expanded) {
              Spacer(modifier = Modifier.height(8.dp))
              Text(
                text = item.answer,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = Color(0xFF334155)
              )
              item.codeExample?.let { snippet ->
                Spacer(modifier = Modifier.height(8.dp))
                CodeSnippetView(code = snippet)
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedButton(
                  onClick = {
                    viewModel.openCodeInCompiler(
                      title = "Interview #${item.number}: ${item.category}",
                      code = snippet
                    )
                  }
                ) {
                  Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Run Example", fontSize = 12.sp)
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun CppCompilerTab(
  viewModel: CppCourseViewModel,
  uiState: CppCourseUiState,
  modifier: Modifier = Modifier
) {
  val compilerState = uiState.compilerState
  val clipboardManager = LocalClipboardManager.current
  var copiedFeedback by remember { mutableStateOf(false) }
  var showSaveDialog by remember { mutableStateOf(false) }
  var saveTitle by remember(compilerState.selectedSampleTitle) {
    mutableStateOf(compilerState.selectedSampleTitle)
  }

  LaunchedEffect(copiedFeedback) {
    if (copiedFeedback) {
      kotlinx.coroutines.delay(1500)
      copiedFeedback = false
    }
  }

  var textFieldValue by remember {
    mutableStateOf(TextFieldValue(compilerState.code, TextRange(compilerState.code.length)))
  }

  LaunchedEffect(compilerState.code) {
    if (textFieldValue.text != compilerState.code) {
      val clamped = textFieldValue.selection.start.coerceIn(0, compilerState.code.length)
      textFieldValue = TextFieldValue(compilerState.code, TextRange(clamped))
    }
  }

  val syntaxVisual = remember { CodeSyntaxVisualTransformation(CompilerLanguage.CPP) }
  val lines = remember(compilerState.code) { compilerState.code.split('\n') }
  val lineNumbers = remember(lines.size) { (1..lines.size.coerceAtLeast(1)).joinToString("\n") }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 10.dp)
      .testTag("cpp_compiler_scroll"),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    CompilerHealthStatusStrip(testTagPrefix = "cpp_compiler")

    // Quick Sample Programs
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FilterChip(
        selected = compilerState.selectedSampleTitle == "Welcome to Pbrain C++",
        onClick = {
          viewModel.openCodeInCompiler(
            title = "Welcome to Pbrain C++",
            code = CppCompilerUiState.DEFAULT_CPP_PROGRAM,
            stdin = ""
          )
        },
        label = { Text("Welcome Demo", fontSize = 12.sp) },
        modifier = Modifier.testTag("cpp_sample_welcome")
      )
      viewModel.allPrograms.take(8).forEach { prog ->
        FilterChip(
          selected = compilerState.selectedSampleTitle == "#${prog.number} ${prog.title}",
          onClick = {
            viewModel.openCodeInCompiler("#${prog.number} ${prog.title}", prog.sourceCode, prog.sampleStdin)
          },
          label = { Text(prog.title, fontSize = 12.sp) }
        )
      }
    }

    // Saved C++ Programs Strip
    if (uiState.progress.savedPrograms.isNotEmpty()) {
      Text(
        text = "Saved C++ Programs (${uiState.progress.savedPrograms.size})",
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF065F46)
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .testTag("cpp_saved_programs_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        uiState.progress.savedPrograms.forEach { saved ->
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = Color(0xFFECFDF5),
            border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
            modifier = Modifier
              .clickable { viewModel.loadSavedProgram(saved) }
              .testTag("cpp_saved_chip_${saved.title}")
          ) {
            Row(
              modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(saved.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF065F46))
              Spacer(modifier = Modifier.width(4.dp))
              Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Delete saved program",
                tint = Color(0xFF047857),
                modifier = Modifier
                  .size(16.dp)
                  .clickable { viewModel.deleteSavedProgram(saved.id) }
              )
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
        onClick = { viewModel.runCompilerCode() },
        enabled = !compilerState.isRunning,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
        modifier = Modifier.testTag("cpp_compiler_run_button")
      ) {
        if (compilerState.isRunning) {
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
        modifier = Modifier.testTag("cpp_compiler_reset_button")
      ) {
        Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(17.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Reset")
      }

      OutlinedButton(
        onClick = { showSaveDialog = true },
        shape = RoundedCornerShape(10.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
        modifier = Modifier.testTag("cpp_compiler_save_button")
      ) {
        Icon(Icons.Default.BookmarkAdd, contentDescription = null, modifier = Modifier.size(17.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Save")
      }

      Spacer(modifier = Modifier.weight(1f))

      IconButton(
        onClick = { viewModel.clearCompilerOutput() },
        modifier = Modifier.testTag("cpp_compiler_clear_output_button")
      ) {
        Icon(Icons.Default.ClearAll, contentDescription = "Clear output", tint = Color(0xFF475569))
      }
    }

    val displayedStatus = if (copiedFeedback) "Code copied to clipboard." else compilerState.statusMessage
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
        modifier = Modifier.testTag("cpp_compiler_status_text")
      )
    }

    // Syntax-Highlighted C++ Code Editor Pane with Line Numbers
    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = Color(0xFF1E1E2E)),
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 230.dp, max = 330.dp)
    ) {
      Column(modifier = Modifier.fillMaxSize().padding(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(bottom = 6.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "main.cpp (${compilerState.compilerVersion})",
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF94A3B8),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
          )
          Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .clickable {
                  clipboardManager.setText(AnnotatedString(compilerState.code))
                  copiedFeedback = true
                }
                .testTag("cpp_compiler_copy_button")
            ) {
              Icon(Icons.Default.ContentCopy, contentDescription = "Copy code", tint = Color(0xFF38BDF8), modifier = Modifier.size(13.dp))
              Spacer(modifier = Modifier.width(3.dp))
              Text("Copy", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF38BDF8))
            }
            Row(
              verticalAlignment = Alignment.CenterVertically,
              modifier = Modifier
                .clickable { viewModel.clearCompilerCode() }
                .testTag("cpp_compiler_clear_code_button")
            ) {
              Icon(Icons.Default.DeleteOutline, contentDescription = "Clear code", tint = Color(0xFFFCA5A5), modifier = Modifier.size(14.dp))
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
              text = lineNumbers,
              style = TextStyle(
                fontFamily = FontFamily.Monospace,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = Color(0xFF64748B),
                textAlign = TextAlign.End
              ),
              modifier = Modifier.widthIn(min = 26.dp).padding(end = 10.dp)
            )
            Box(modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState())) {
              if (textFieldValue.text.isEmpty()) {
                Text(
                  text = "Write C++ code here...",
                  style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF475569))
                )
              }
              BasicTextField(
                value = textFieldValue,
                onValueChange = { incoming ->
                  val adjusted = CodeEditorHelpers.applyAutoIndentation(textFieldValue, incoming)
                  textFieldValue = adjusted
                  if (adjusted.text != compilerState.code) {
                    viewModel.updateCompilerCode(adjusted.text)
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
                  .testTag("cpp_compiler_code_editor")
              )
            }
          }
        }
      }
    }

    // Stdin Input
    OutlinedTextField(
      value = compilerState.stdin,
      onValueChange = { viewModel.updateCompilerStdin(it) },
      label = { Text("Custom Input (optional stdin for cin / scanf / getline)") },
      textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.5.sp),
      minLines = 2,
      maxLines = 4,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("cpp_compiler_stdin_input")
    )

    InteractiveTerminalPanel(
      session = compilerState.interactiveSession,
      languageName = "C++",
      isRunning = compilerState.isRunning,
      batchStdin = compilerState.stdin,
      onBatchStdinChange = { viewModel.updateCompilerStdin(it) },
      onSubmitInteractiveInput = { viewModel.submitInteractiveInput(it) },
      onSendEof = { viewModel.sendInteractiveEof() },
      onClearConsole = { viewModel.clearCompilerOutput() },
      batchStdinTestTag = "cpp_compiler_stdin_input",
      showBatchStdinEditor = false
    )

    // Compilation & Runtime Errors Card
    if (compilerState.compilerError.isNotBlank() || compilerState.runtimeError.isNotBlank()) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
        modifier = Modifier.fillMaxWidth().testTag("cpp_compiler_error_card")
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Icon(Icons.Default.ErrorOutline, contentDescription = "Error", tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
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
                .clickable { viewModel.clearCompilerOutput() }
                .padding(horizontal = 4.dp, vertical = 2.dp)
            )
          }
          if (compilerState.compilerError.isNotBlank()) {
            Text(compilerState.compilerError, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF7F1D1D))
          }
          if (compilerState.runtimeError.isNotBlank()) {
            Text(compilerState.runtimeError, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF7F1D1D))
          }
          CompilerErrorActionRow(
            isRunning = compilerState.isRunning,
            onRetryClick = { viewModel.runCompilerCode() },
            testTagPrefix = "cpp_compiler"
          )
        }
      }
    }

    // Program Output Card
    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
      modifier = Modifier.fillMaxWidth().testTag("cpp_compiler_output_card")
    ) {
      Column(modifier = Modifier.padding(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Terminal, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(17.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Program Output", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFFE2E8F0))
          }
          compilerState.executionTimeSeconds?.let { sec ->
            Text("Time: ${sec}s • Mem: ${compilerState.memoryKb ?: "-"} KB", fontSize = 11.sp, color = Color(0xFF93C5FD))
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
          Text(
            text = compilerState.programOutput.ifEmpty {
              when {
                compilerState.isRunning -> "Executing C++ program on Judge0..."
                compilerState.exitStatus == "0" -> "(Program completed with empty output)"
                else -> "Tap Run to compile and view C++ output here."
              }
            },
            fontFamily = FontFamily.Monospace,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            color = if (compilerState.programOutput.isNotEmpty()) Color(0xFF34D399) else Color(0xFF64748B)
          )
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }

  if (showSaveDialog) {
    AlertDialog(
      onDismissRequest = { showSaveDialog = false },
      title = { Text("Save C++ Program", fontWeight = FontWeight.Bold) },
      text = {
        OutlinedTextField(
          value = saveTitle,
          onValueChange = { saveTitle = it },
          label = { Text("Program Title") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth()
        )
      },
      confirmButton = {
        Button(onClick = {
          viewModel.saveCurrentProgram(saveTitle)
          showSaveDialog = false
        }) {
          Text("Save")
        }
      },
      dismissButton = {
        TextButton(onClick = { showSaveDialog = false }) { Text("Cancel") }
      }
    )
  }
}
