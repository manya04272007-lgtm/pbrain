package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CPracticeDifficulty
import com.example.model.CompilerLanguage
import com.example.ui.components.PbrainCodeEditorCard
import com.example.ui.viewmodel.CCourseUiState
import com.example.ui.viewmodel.CCourseViewModel

@Composable
fun CCodingPracticeTab(
  viewModel: CCourseViewModel,
  uiState: CCourseUiState,
  modifier: Modifier = Modifier
) {
  val filteredProblems = remember(uiState.selectedPracticeDifficulty, viewModel.practiceProblems) {
    if (uiState.selectedPracticeDifficulty == null) viewModel.practiceProblems
    else viewModel.practiceProblems.filter { it.difficulty == uiState.selectedPracticeDifficulty }
  }

  val activeProblem = filteredProblems.find { it.id == uiState.selectedPracticeProblemId }
    ?: filteredProblems.firstOrNull()
    ?: viewModel.practiceProblems.first()

  val isSolved = uiState.extendedProgress.solvedPracticeIds.contains(activeProblem.id)
  var editorValue by remember(activeProblem.id) {
    mutableStateOf(TextFieldValue(uiState.practiceCodeInput, TextRange(uiState.practiceCodeInput.length)))
  }

  LaunchedEffect(uiState.practiceCodeInput) {
    if (editorValue.text != uiState.practiceCodeInput) {
      val clamped = editorValue.selection.start.coerceIn(0, uiState.practiceCodeInput.length)
      editorValue = TextFieldValue(uiState.practiceCodeInput, TextRange(clamped))
    }
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 1180.dp)
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(16.dp)
        .testTag("c_practice_scroll"),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FilterChip(
        selected = uiState.selectedPracticeDifficulty == null,
        onClick = { viewModel.selectPracticeDifficulty(null) },
        label = { Text("All (${viewModel.practiceProblems.size})", fontSize = 12.sp) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = Color(0xFFDBEAFE),
          selectedLabelColor = Color(0xFF1E40AF)
        ),
        modifier = Modifier.testTag("c_prac_diff_all")
      )
      CPracticeDifficulty.entries.forEach { diff ->
        FilterChip(
          selected = uiState.selectedPracticeDifficulty == diff,
          onClick = { viewModel.selectPracticeDifficulty(diff) },
          label = { Text(diff.label, fontSize = 12.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFFDBEAFE),
            selectedLabelColor = Color(0xFF1E40AF)
          ),
          modifier = Modifier.testTag("c_prac_diff_${diff.name.lowercase()}")
        )
      }
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      filteredProblems.forEach { prob ->
        val selected = prob.id == activeProblem.id
        val solved = uiState.extendedProgress.solvedPracticeIds.contains(prob.id)
        FilterChip(
          selected = selected,
          onClick = { viewModel.selectPracticeProblem(prob.id) },
          leadingIcon = if (solved) {
            {
              Icon(
                Icons.Default.CheckCircle,
                contentDescription = "Solved",
                tint = Color(0xFF059669),
                modifier = Modifier.size(16.dp)
              )
            }
          } else null,
          label = { Text("${prob.difficulty.label}: ${prob.title}", fontSize = 12.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFFDBEAFE),
            selectedLabelColor = Color(0xFF1E40AF)
          ),
          modifier = Modifier.testTag("c_prac_prob_${prob.id}")
        )
      }
    }

    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = activeProblem.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF0F172A),
            modifier = Modifier.weight(1f)
          )
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (isSolved) Color(0xFFDCFCE7) else Color(0xFFDBEAFE)
          ) {
            Text(
              text = if (isSolved) "Solved ✓" else activeProblem.topicTag,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = if (isSolved) Color(0xFF166534) else Color(0xFF1E40AF),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
        }
        Text(
          text = activeProblem.problemDescription,
          fontSize = 13.5.sp,
          lineHeight = 19.sp,
          color = Color(0xFF334155)
        )
        Text(text = "Input Format: ${activeProblem.inputFormat}", fontSize = 12.5.sp, color = Color(0xFF475569))
        Text(text = "Output Format: ${activeProblem.outputFormat}", fontSize = 12.5.sp, color = Color(0xFF475569))
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC),
          border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text("Sample Input:", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color(0xFF0F172A))
            Text(activeProblem.sampleInput, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF1E40AF))
            Spacer(modifier = Modifier.height(4.dp))
            Text("Sample Output:", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color(0xFF0F172A))
            Text(activeProblem.sampleOutput, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF065F46))
          }
        }
      }
    }

    PbrainCodeEditorCard(
      value = editorValue,
      onValueChange = { adjusted ->
        editorValue = adjusted
        viewModel.updatePracticeCode(adjusted.text)
      },
      language = CompilerLanguage.C,
      headerTitle = "main.c (${CompilerLanguage.C.defaultCompilerVersion})",
      editorTestTag = "c_prac_code_editor",
      headerActions = {
        Text(
          text = "Reset Starter",
          fontSize = 11.5.sp,
          color = Color(0xFF38BDF8),
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier
            .clickable { viewModel.resetPracticeProblemCode() }
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag("c_prac_reset_btn")
        )
      }
    )

    OutlinedTextField(
      value = uiState.practiceStdinInput,
      onValueChange = { viewModel.updatePracticeStdin(it) },
      label = { Text("Custom Test Input (stdin)") },
      textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.5.sp),
      minLines = 2,
      maxLines = 4,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("c_prac_stdin_input")
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      OutlinedButton(
        onClick = { viewModel.runPracticeCode() },
        enabled = !uiState.isPracticeRunning,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .weight(1f)
          .testTag("c_prac_run_button")
      ) {
        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Run Code", fontWeight = FontWeight.Bold)
      }
      Button(
        onClick = { viewModel.submitPracticeCode() },
        enabled = !uiState.isPracticeRunning,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .weight(1f)
          .testTag("c_prac_submit_button")
      ) {
        if (uiState.isPracticeRunning) {
          CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Grading...", fontWeight = FontWeight.Bold)
        } else {
          Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Submit Code", fontWeight = FontWeight.Bold)
        }
      }
    }

    if (uiState.practiceRunStatus.isNotBlank() || uiState.practiceRunOutput.isNotBlank() || uiState.practiceRunError.isNotBlank()) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("c_prac_result_card")
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = uiState.practiceRunStatus.ifBlank { "Execution Result" },
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = if (uiState.practiceRunStatus.startsWith("Accepted")) Color(0xFF34D399) else Color(0xFF93C5FD),
              modifier = Modifier.weight(1f)
            )
            Text(
              text = "Clear",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF38BDF8),
              modifier = Modifier
                .clickable { viewModel.clearPracticeOutput() }
                .padding(horizontal = 4.dp, vertical = 2.dp)
                .testTag("c_prac_clear_result")
            )
          }
          if (uiState.practiceRunError.isNotBlank()) {
            Text(
              text = uiState.practiceRunError,
              fontFamily = FontFamily.Monospace,
              fontSize = 12.sp,
              color = Color(0xFFFCA5A5)
            )
          }
          if (uiState.practiceRunOutput.isNotBlank()) {
            Text(
              text = uiState.practiceRunOutput,
              fontFamily = FontFamily.Monospace,
              fontSize = 12.5.sp,
              color = Color(0xFF34D399)
            )
          }
          uiState.practiceEvaluations.forEach { ev ->
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = if (ev.passed) Color(0xFF064E3B) else Color(0xFF7F1D1D),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                  Icon(
                    imageVector = if (ev.passed) Icons.Default.CheckCircle else Icons.Default.Cancel,
                    contentDescription = null,
                    tint = if (ev.passed) Color(0xFF6EE7B7) else Color(0xFFFCA5A5),
                    modifier = Modifier.size(16.dp)
                  )
                  Spacer(modifier = Modifier.width(6.dp))
                  Text(
                    text = "${ev.label}: ${if (ev.passed) "PASSED" else "FAILED"}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = Color.White
                  )
                }
                if (!ev.passed) {
                  Text(
                    "Expected: ${ev.expectedOutput}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.5.sp,
                    color = Color(0xFFFDE68A)
                  )
                  Text(
                    text = if (ev.errorMessage.isNotBlank()) "Error: ${ev.errorMessage}" else "Actual: ${ev.actualOutput}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.5.sp,
                    color = Color(0xFFFECACA)
                  )
                }
              }
            }
          }
        }
      }
    }

    if (uiState.extendedProgress.practiceHistory.isNotEmpty()) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("Recent Submissions", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
          uiState.extendedProgress.practiceHistory.take(5).forEach { entry ->
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
              Text(entry.problemTitle, fontSize = 12.5.sp, color = Color(0xFF334155))
              Text(
                text = "${entry.passedCount}/${entry.totalCount} Passed",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (entry.passedCount == entry.totalCount) Color(0xFF059669) else Color(0xFFD97706)
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
    }
  }
}
