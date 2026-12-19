package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LinuxLevel
import com.example.model.LinuxPracticeDifficulty
import com.example.ui.components.CodeSyntaxVisualTransformation
import com.example.ui.viewmodel.LinuxCourseUiState
import com.example.ui.viewmodel.LinuxCourseViewModel

@Composable
fun LinuxPracticeTab(
  viewModel: LinuxCourseViewModel,
  uiState: LinuxCourseUiState,
  modifier: Modifier = Modifier
) {
  val problems = remember(viewModel.practiceProblems, uiState.selectedPracticeDifficulty) {
    if (uiState.selectedPracticeDifficulty == null) viewModel.practiceProblems
    else viewModel.practiceProblems.filter { it.difficulty == uiState.selectedPracticeDifficulty }
  }
  val active = remember(problems, uiState.selectedPracticeProblemId) {
    problems.find { it.id == uiState.selectedPracticeProblemId } ?: problems.firstOrNull()
  }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("linux_practice_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          FilterChip(
            selected = uiState.selectedPracticeDifficulty == null,
            onClick = { viewModel.selectPracticeDifficulty(null) },
            label = { Text("All (${viewModel.practiceProblems.size})") },
            modifier = Modifier.minimumInteractiveComponentSize()
          )
        }
        items(LinuxPracticeDifficulty.entries) { diff ->
          FilterChip(
            selected = uiState.selectedPracticeDifficulty == diff,
            onClick = { viewModel.selectPracticeDifficulty(diff) },
            label = { Text(diff.label) },
            modifier = Modifier.minimumInteractiveComponentSize()
          )
        }
      }
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(problems, key = { it.id }) { p ->
          val solved = uiState.progress.solvedPracticeIds.contains(p.id)
          FilterChip(
            selected = active?.id == p.id,
            onClick = { viewModel.selectPracticeProblem(p.id) },
            label = { Text("${if (solved) "✓ " else ""}#${p.number} ${p.title}", maxLines = 1, fontSize = 12.sp) },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_prac_chip_${p.number}")
          )
        }
      }
    }

    if (active != null) {
      item {
        LinuxSectionCard(title = "#${active.number}: ${active.title} (${active.language.displayName})") {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            LinuxPillBadge(active.difficulty.label, MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.onSecondaryContainer)
            LinuxPillBadge(active.topicTag, MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.onPrimaryContainer)
          }
          Text(active.problemStatement, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
          Text("Input: ${active.inputFormat} | Output: ${active.outputFormat}", fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }

      item {
        OutlinedTextField(
          value = uiState.practiceCodeInput,
          onValueChange = { viewModel.updatePracticeCode(it) },
          label = { Text("${active.language.defaultCompilerVersion} Solution") },
          visualTransformation = remember(active.language) { CodeSyntaxVisualTransformation(active.language) },
          textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.5.sp),
          minLines = 7,
          maxLines = 14,
          modifier = Modifier.fillMaxWidth().testTag("linux_practice_code_editor")
        )
      }

      item {
        OutlinedTextField(
          value = uiState.practiceStdinInput,
          onValueChange = { viewModel.updatePracticeStdin(it) },
          label = { Text("Custom Stdin Test Input") },
          textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
          minLines = 2,
          maxLines = 4,
          modifier = Modifier.fillMaxWidth().testTag("linux_practice_stdin_editor")
        )
      }

      item {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(
            onClick = { viewModel.runPracticeCode() },
            enabled = !uiState.isPracticeRunning,
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("linux_practice_run_btn")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Run")
          }
          Button(
            onClick = { viewModel.runPracticeProblem() },
            enabled = !uiState.isPracticeRunning,
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.tertiary, contentColor = MaterialTheme.colorScheme.onTertiary),
            modifier = Modifier.weight(1.3f).minimumInteractiveComponentSize().testTag("linux_practice_grade_btn")
          ) {
            Icon(Icons.Default.Verified, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (uiState.isPracticeRunning) "Grading..." else "Grade Tests")
          }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(
            onClick = { viewModel.resetPracticeProblemCode() },
            modifier = Modifier.weight(1f).minimumInteractiveComponentSize().testTag("linux_practice_reset_btn")
          ) {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Reset")
          }
          OutlinedButton(
            onClick = { viewModel.clearPracticeOutput() },
            modifier = Modifier.weight(0.9f).minimumInteractiveComponentSize().testTag("linux_practice_clear_btn")
          ) {
            Text("Clear")
          }
          OutlinedButton(
            onClick = { viewModel.togglePracticeSolution() },
            modifier = Modifier.weight(1.1f).minimumInteractiveComponentSize().testTag("linux_practice_solution_btn")
          ) {
            Text(if (uiState.showPracticeSolution) "Hide Sol." else "Solution")
          }
        }
      }

      if (uiState.isPracticeRunning) {
        item {
          LinearProgressIndicator(
            modifier = Modifier
              .fillMaxWidth()
              .testTag("linux_practice_loading")
          )
        }
      }

      if (uiState.practiceRunStatus.isNotBlank() || uiState.practiceRunOutput.isNotBlank() || uiState.practiceRunError.isNotBlank()) {
        item {
          val isSuccessStatus = uiState.practiceRunStatus.startsWith("Accepted", ignoreCase = true)
          val hasErrorText = uiState.practiceRunError.isNotBlank()
          val isFatalError = hasErrorText && !isSuccessStatus
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF060A10)),
            border = BorderStroke(
              1.dp,
              when {
                isFatalError -> Color(0xFFEF4444).copy(alpha = 0.65f)
                hasErrorText -> Color(0xFFF59E0B).copy(alpha = 0.55f)
                else -> Color(0xFF22C55E).copy(alpha = 0.45f)
              }
            ),
            modifier = Modifier.fillMaxWidth().testTag("linux_practice_output_card")
          ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = "Execution Result • ${uiState.practiceRunStatus}",
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = when {
                  isFatalError -> Color(0xFFFCA5A5)
                  hasErrorText -> Color(0xFFFCD34D)
                  else -> Color(0xFF86EFAC)
                }
              )
              if (uiState.practiceRunOutput.isNotBlank()) {
                Text(
                  text = uiState.practiceRunOutput,
                  fontFamily = FontFamily.Monospace,
                  fontSize = 12.sp,
                  color = Color(0xFFE2E8F0)
                )
              } else if (!hasErrorText && uiState.practiceEvaluations.isEmpty() && !uiState.isPracticeRunning) {
                Text(
                  text = "(Completed with no stdout output.)",
                  fontFamily = FontFamily.Monospace,
                  fontSize = 11.5.sp,
                  color = Color(0xFF94A3B8)
                )
              }
              if (hasErrorText) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = if (isFatalError) Color(0xFF2A0B10) else Color(0xFF291D06),
                  border = BorderStroke(
                    1.dp,
                    if (isFatalError) Color(0xFFEF4444).copy(alpha = 0.4f) else Color(0xFFF59E0B).copy(alpha = 0.4f)
                  )
                ) {
                  Text(
                    text = if (isFatalError) uiState.practiceRunError else "Stderr note (exit 0):\n${uiState.practiceRunError}",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    color = if (isFatalError) Color(0xFFFEE2E2) else Color(0xFFFEF3C7),
                    modifier = Modifier.fillMaxWidth().padding(10.dp)
                  )
                }
              }
            }
          }
        }
      }

      items(uiState.practiceEvaluations) { eval ->
        Card(
          shape = RoundedCornerShape(12.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, if (eval.passed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
              Icon(
                imageVector = if (eval.passed) Icons.Default.CheckCircle else Icons.Default.Close,
                contentDescription = if (eval.passed) "Passed" else "Failed",
                tint = if (eval.passed) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error,
                modifier = Modifier.size(18.dp)
              )
              Text("${eval.label}: ${if (eval.passed) "PASSED" else "FAILED"}", fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }
            Text("Expected: ${eval.expectedOutput}", fontFamily = FontFamily.Monospace, fontSize = 11.5.sp)
            Text("Actual  : ${eval.actualOutput}", fontFamily = FontFamily.Monospace, fontSize = 11.5.sp)
            if (eval.errorMessage.isNotBlank()) {
              Text(
                text = if (eval.passed) "Stderr note: ${eval.errorMessage}" else "Error: ${eval.errorMessage}",
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = if (eval.passed) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error
              )
            }
          }
        }
      }

      if (uiState.showPracticeSolution) {
        item {
          LinuxCodeBlockCard(
            code = active.solutionCode,
            language = active.language,
            headerLabel = "Reference Solution"
          )
          Spacer(modifier = Modifier.height(6.dp))
          Text(active.explanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }
  }
}

@Composable
fun LinuxQuizTab(
  viewModel: LinuxCourseViewModel,
  uiState: LinuxCourseUiState,
  modifier: Modifier = Modifier
) {
  val questions = remember(viewModel.allQuizQuestions, uiState.selectedQuizLevel) {
    viewModel.allQuizQuestions.filter { it.level == uiState.selectedQuizLevel }
  }
  val bestScore = when (uiState.selectedQuizLevel) {
    LinuxLevel.BEGINNER -> uiState.progress.beginnerQuizBest
    LinuxLevel.INTERMEDIATE -> uiState.progress.intermediateQuizBest
    LinuxLevel.ADVANCED -> uiState.progress.advancedQuizBest
    LinuxLevel.EXPERT -> uiState.progress.expertQuizBest
  }

  LazyColumn(
    modifier = modifier.fillMaxSize().testTag("linux_quiz_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
        LinuxLevel.entries.forEach { lvl ->
          FilterChip(
            selected = uiState.selectedQuizLevel == lvl,
            onClick = { viewModel.selectQuizLevel(lvl) },
            label = { Text(lvl.label) },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_quiz_level_${lvl.name.lowercase()}")
          )
        }
      }
      Spacer(modifier = Modifier.height(6.dp))
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        LinuxPillBadge(
          text = "Best ${uiState.selectedQuizLevel.label}: $bestScore/${questions.size}",
          containerColor = MaterialTheme.colorScheme.primaryContainer,
          contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        )
        OutlinedButton(
          onClick = { viewModel.resetQuizLevel(uiState.selectedQuizLevel) },
          modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_quiz_reset_btn")
        ) {
          Text("Reset Level")
        }
      }
    }

    items(questions, key = { it.id }) { q ->
      val chosen = uiState.quizSelectedOptions[q.id]
      val submitted = uiState.quizSubmittedIds.contains(q.id)
      LinuxSectionCard(title = "Q${q.number} • ${q.moduleTag}") {
        Text(q.question, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = MaterialTheme.colorScheme.onSurface)
        q.options.forEachIndexed { idx, opt ->
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clickable(enabled = !submitted) { viewModel.selectQuizOption(q.id, idx) }
              .testTag("linux_quiz_opt_${q.id}_$idx")
          ) {
            RadioButton(selected = chosen == idx, onClick = { viewModel.selectQuizOption(q.id, idx) }, enabled = !submitted)
            Text(opt, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurface)
          }
        }
        Button(
          onClick = { viewModel.submitQuizAnswer(q) },
          enabled = !submitted && chosen != null,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_quiz_submit_${q.id}")
        ) {
          Text(if (submitted) "Submitted" else "Submit Answer")
        }
        if (submitted) {
          val ok = chosen == q.correctIndex
          Text(
            text = if (ok) "Correct! ${q.explanation}" else "Correct Answer: ${q.options.getOrNull(q.correctIndex).orEmpty()} — ${q.explanation}",
            fontSize = 12.sp,
            color = if (ok) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
          )
        }
      }
    }
  }
}
