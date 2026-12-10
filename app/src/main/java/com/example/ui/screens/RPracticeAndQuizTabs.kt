package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CompilerLanguage
import com.example.model.RLevel
import com.example.model.RPracticeDifficulty
import com.example.ui.components.CodeSnippetView
import com.example.ui.components.GeneratedPlotsPreviewCard
import com.example.ui.components.PbrainCodeEditorCard
import com.example.ui.viewmodel.RCourseUiState
import com.example.ui.viewmodel.RCourseViewModel

@Composable
fun RPracticeTab(
  viewModel: RCourseViewModel,
  uiState: RCourseUiState,
  modifier: Modifier = Modifier
) {
  val filteredProblems = remember(uiState.selectedPracticeDifficulty, viewModel.practiceProblems) {
    if (uiState.selectedPracticeDifficulty == null) viewModel.practiceProblems
    else viewModel.practiceProblems.filter { it.difficulty == uiState.selectedPracticeDifficulty }
  }

  val activeProblem = filteredProblems.find { it.id == uiState.selectedPracticeProblemId }
    ?: filteredProblems.firstOrNull()
    ?: viewModel.practiceProblems.first()

  val isSolved = uiState.progress.solvedPracticeIds.contains(activeProblem.id)
  var showHint by remember(activeProblem.id) { mutableStateOf(false) }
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
        .testTag("r_practice_scroll"),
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
        modifier = Modifier.testTag("r_prac_diff_all")
      )
      RPracticeDifficulty.entries.forEach { diff ->
        FilterChip(
          selected = uiState.selectedPracticeDifficulty == diff,
          onClick = { viewModel.selectPracticeDifficulty(diff) },
          label = { Text(diff.label, fontSize = 12.sp) },
          modifier = Modifier.testTag("r_prac_diff_${diff.name.lowercase()}")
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
        val solved = uiState.progress.solvedPracticeIds.contains(prob.id)
        FilterChip(
          selected = selected,
          onClick = { viewModel.selectPracticeProblem(prob.id) },
          leadingIcon = if (solved) {
            {
              Icon(Icons.Default.CheckCircle, contentDescription = "Solved", tint = Color(0xFF059669), modifier = Modifier.size(16.dp))
            }
          } else null,
          label = { Text("${prob.difficulty.label}: ${prob.title}", fontSize = 12.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFFEDE9FE),
            selectedLabelColor = Color(0xFF5B21B6)
          ),
          modifier = Modifier.testTag("r_prac_prob_${prob.id}")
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
            color = if (isSolved) Color(0xFFDCFCE7) else Color(0xFFEDE9FE)
          ) {
            Text(
              text = if (isSolved) "Solved ✓" else activeProblem.topicTag,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = if (isSolved) Color(0xFF166534) else Color(0xFF5B21B6),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
        }
        Text(text = activeProblem.problemDescription, fontSize = 13.5.sp, lineHeight = 19.sp, color = Color(0xFF334155))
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

        TextButton(
          onClick = { showHint = !showHint },
          contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
          modifier = Modifier.testTag("r_prac_hint_button")
        ) {
          Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(if (showHint) "Hide Hint" else "Show Hint", fontSize = 12.5.sp, color = Color(0xFFB45309))
        }
        if (showHint) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFFFFBEB),
            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
            modifier = Modifier.fillMaxWidth().testTag("r_prac_hint_box")
          ) {
            Text(
              text = activeProblem.hint,
              fontSize = 12.5.sp,
              color = Color(0xFF92400E),
              modifier = Modifier.padding(10.dp)
            )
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
      language = CompilerLanguage.R,
      headerTitle = "solution.R (${uiState.compilerState.compilerVersion})",
      editorTestTag = "r_prac_code_editor",
      headerActions = {
        Text(
          text = "Reset Starter",
          fontSize = 11.5.sp,
          color = Color(0xFF38BDF8),
          fontWeight = FontWeight.SemiBold,
          modifier = Modifier
            .clickable { viewModel.resetPracticeProblemCode() }
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag("r_prac_reset_btn")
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
        .testTag("r_prac_stdin_input")
    )

    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      OutlinedButton(
        onClick = { viewModel.runPracticeCode() },
        enabled = !uiState.isPracticeRunning,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.weight(1f).testTag("r_prac_run_button")
      ) {
        Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Run Code", fontWeight = FontWeight.Bold)
      }
      Button(
        onClick = { viewModel.submitPracticeCode() },
        enabled = !uiState.isPracticeRunning,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.weight(1f).testTag("r_prac_submit_button")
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
        modifier = Modifier.fillMaxWidth().testTag("r_prac_result_card")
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
            )
          }
          if (uiState.isPracticeRunning) {
            LinearProgressIndicator(
              color = Color(0xFF8B5CF6),
              trackColor = Color(0xFF1E293B),
              modifier = Modifier.fillMaxWidth()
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
                  Text("Expected: ${ev.expectedOutput}", fontFamily = FontFamily.Monospace, fontSize = 11.5.sp, color = Color(0xFFFDE68A))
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

    if (uiState.practiceGeneratedPlots.isNotEmpty()) {
      GeneratedPlotsPreviewCard(
        plots = uiState.practiceGeneratedPlots,
        engineLabel = "R"
      )
    }

    if (uiState.progress.practiceHistory.isNotEmpty()) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text("Recent Submissions", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
          uiState.progress.practiceHistory.take(5).forEach { entry ->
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RQuizTab(
  viewModel: RCourseViewModel,
  uiState: RCourseUiState,
  modifier: Modifier = Modifier
) {
  val levelQuestions = remember(uiState.selectedQuizLevel, viewModel.allQuizQuestions) {
    viewModel.allQuizQuestions.filter { it.level == uiState.selectedQuizLevel }
  }

  val wrongIdsInLevel = remember(levelQuestions, uiState.progress.wrongQuizIds, uiState.quizSubmittedIds, uiState.quizSelectedOptions) {
    levelQuestions.filter { q ->
      uiState.progress.wrongQuizIds.contains(q.id) ||
        (uiState.quizSubmittedIds.contains(q.id) && uiState.quizSelectedOptions[q.id] != q.correctIndex)
    }.map { it.id }.toSet()
  }

  val questions = remember(levelQuestions, uiState.retryWrongOnly, wrongIdsInLevel) {
    if (uiState.retryWrongOnly) levelQuestions.filter { wrongIdsInLevel.contains(it.id) }
    else levelQuestions
  }

  val submittedInLevel = levelQuestions.count { uiState.quizSubmittedIds.contains(it.id) }
  val correctInLevel = levelQuestions.count { q ->
    uiState.quizSubmittedIds.contains(q.id) &&
      uiState.quizSelectedOptions[q.id] == q.correctIndex
  }
  val bestScore = when (uiState.selectedQuizLevel) {
    RLevel.BEGINNER -> uiState.progress.beginnerQuizBest
    RLevel.INTERMEDIATE -> uiState.progress.intermediateQuizBest
    RLevel.ADVANCED -> uiState.progress.advancedQuizBest
  }

  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter
  ) {
    Column(
      modifier = Modifier
        .widthIn(max = 1040.dp)
        .fillMaxWidth()
        .verticalScroll(rememberScrollState())
        .padding(16.dp)
        .testTag("r_quiz_scroll"),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      RLevel.entries.forEach { level ->
        val selected = uiState.selectedQuizLevel == level
        FilterChip(
          selected = selected,
          onClick = { viewModel.selectQuizLevel(level) },
          label = { Text("${level.label} Quiz", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFFEDE9FE),
            selectedLabelColor = Color(0xFF5B21B6)
          ),
          modifier = Modifier.testTag("r_quiz_level_${level.name.lowercase()}")
        )
      }
    }

    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = Color(0xFF4C1D95)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.fillMaxWidth().padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${uiState.selectedQuizLevel.label} Score: $correctInLevel / ${levelQuestions.size}",
              fontWeight = FontWeight.ExtraBold,
              fontSize = 15.sp,
              color = Color.White,
              modifier = Modifier.testTag("r_quiz_score_text")
            )
            Text(
              text = "Answered: $submittedInLevel/${levelQuestions.size} • Saved Best: $bestScore/${levelQuestions.size}",
              fontSize = 12.sp,
              color = Color(0xFFDDD6FE)
            )
          }
        }
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          OutlinedButton(
            onClick = {
              if (uiState.retryWrongOnly) viewModel.toggleRetryWrongOnly()
              else viewModel.retryWrongQuizQuestions()
            },
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            border = BorderStroke(1.dp, Color(0xFFC4B5FD)),
            modifier = Modifier.testTag("r_quiz_retry_wrong_btn")
          ) {
            Icon(Icons.Default.Replay, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = if (uiState.retryWrongOnly) "Show All Questions" else "Retry Wrong (${wrongIdsInLevel.size})",
              color = Color.White,
              fontSize = 12.sp
            )
          }
          OutlinedButton(
            onClick = { viewModel.resetQuizLevel(uiState.selectedQuizLevel) },
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            border = BorderStroke(1.dp, Color(0xFFC4B5FD)),
            modifier = Modifier.testTag("r_quiz_reset_button")
          ) {
            Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Reset Level", color = Color.White, fontSize = 12.sp)
          }
        }
      }
    }

    if (questions.isEmpty()) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "No wrong answers recorded in ${uiState.selectedQuizLevel.label} yet! Tap 'Show All Questions' to answer questions.",
          fontSize = 13.5.sp,
          color = Color(0xFF64748B),
          modifier = Modifier.padding(16.dp)
        )
      }
    }

    questions.forEachIndexed { idx, q ->
      val selectedIdx = uiState.quizSelectedOptions[q.id]
      val submitted = uiState.quizSubmittedIds.contains(q.id)

      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth().testTag("r_quiz_card_${q.id}")
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(
              text = "Q${idx + 1}. ${q.topicTag}",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF7C3AED)
            )
            if (submitted) {
              val isRight = selectedIdx == q.correctIndex
              Text(
                text = if (isRight) "Correct ✓" else "Incorrect ✗",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (isRight) Color(0xFF059669) else Color(0xFFDC2626)
              )
            }
          }

          Text(text = q.question, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))

          q.codeSnippet?.let { code ->
            CodeSnippetView(code = code, language = CompilerLanguage.R)
          }

          q.options.forEachIndexed { optIdx, optText ->
            val picked = selectedIdx == optIdx
            val isCorrectOpt = optIdx == q.correctIndex
            val bg = when {
              submitted && isCorrectOpt -> Color(0xFFECFDF5)
              submitted && picked && !isCorrectOpt -> Color(0xFFFEF2F2)
              picked -> Color(0xFFEDE9FE)
              else -> Color(0xFFF8FAFC)
            }
            val border = when {
              submitted && isCorrectOpt -> Color(0xFF10B981)
              submitted && picked && !isCorrectOpt -> Color(0xFFEF4444)
              picked -> Color(0xFF7C3AED)
              else -> Color(0xFFE2E8F0)
            }

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = bg,
              border = BorderStroke(1.dp, border),
              modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !submitted) {
                  viewModel.selectQuizOption(q.id, optIdx)
                }
                .testTag("r_quiz_${q.id}_opt_$optIdx")
            ) {
              Text(
                text = "${'A' + optIdx}. $optText",
                fontSize = 13.sp,
                color = Color(0xFF0F172A),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
              )
            }
          }

          if (!submitted) {
            Button(
              onClick = { viewModel.submitQuizAnswer(q) },
              enabled = selectedIdx != null,
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.testTag("r_quiz_${q.id}_submit")
            ) {
              Text("Submit Answer", fontWeight = FontWeight.Bold)
            }
          } else {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = Color(0xFFF0FDF4),
              border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
              modifier = Modifier.fillMaxWidth().testTag("r_quiz_${q.id}_explanation")
            ) {
              Text(
                text = "Explanation: ${q.explanation}",
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = Color(0xFF065F46),
                modifier = Modifier.padding(10.dp)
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
