package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CompilerLanguage
import com.example.model.DsCodeLanguage
import com.example.model.DsLevel
import com.example.model.DsPracticeType
import com.example.ui.components.PbrainCodeEditorCard
import com.example.ui.viewmodel.DataScienceCourseUiState
import com.example.ui.viewmodel.DataScienceCourseViewModel

@Composable
fun DataScienceProjectsTab(
  viewModel: DataScienceCourseViewModel,
  uiState: DataScienceCourseUiState,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter
  ) {
    LazyColumn(
      modifier = Modifier
        .widthIn(max = 1140.dp)
        .fillMaxWidth()
        .fillMaxHeight()
        .testTag("ds_projects_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
    item {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF064E3B)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.RocketLaunch, contentDescription = null, tint = Color(0xFF34D399), modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Real-World Data Science Capstone Projects", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
          }
          Text(
            text = "${uiState.progress.completedProjectIds.size}/${viewModel.miniProjects.size} completed • End-to-end architecture, baseline vs tuned code & business ROI.",
            fontSize = 12.sp,
            color = Color(0xFFD1FAE5)
          )
        }
      }
    }

    items(viewModel.miniProjects, key = { it.id }) { proj ->
      val expanded = uiState.selectedProjectId == proj.id
      val isDone = uiState.progress.completedProjectIds.contains(proj.id)

      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, if (expanded) Color(0xFF059669) else Color(0xFFE2E8F0)),
        modifier = Modifier
          .fillMaxWidth()
          .clickable { viewModel.selectProject(if (expanded) null else proj.id) }
          .testTag("ds_project_card_${proj.number}")
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Top) {
            Column(modifier = Modifier.weight(1f)) {
              Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFD1FAE5)) {
                Text(
                  text = "Project #${proj.number} • ${proj.level.label} • ${proj.domain}",
                  fontSize = 10.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF065F46),
                  modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(proj.title, fontWeight = FontWeight.ExtraBold, fontSize = 15.sp, color = Color(0xFF0F172A))
              Text(proj.problemStatement, fontSize = 12.5.sp, color = Color(0xFF475569), lineHeight = 18.sp)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
              if (isDone) {
                Icon(Icons.Default.CheckCircle, contentDescription = "Completed", tint = Color(0xFF059669), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
              }
              Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse" else "Expand",
                tint = Color(0xFF64748B)
              )
            }
          }

          if (expanded) {
            HorizontalDivider(color = Color(0xFFF1F5F9))
            Text("End-to-End Pipeline Architecture:", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF0F172A))
            proj.pipelineSteps.forEach { step ->
              Text(step, fontSize = 12.5.sp, color = Color(0xFF334155))
            }
            Row(
              modifier = Modifier.horizontalScroll(rememberScrollState()),
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              proj.toolsUsed.forEach { tool ->
                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFF1F5F9)) {
                  Text(tool, fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF334155), modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp))
                }
              }
            }
            DsDarkCodeCard(label = "Core Pipeline Prototype (Python)", code = proj.code, language = DsCodeLanguage.PYTHON)
            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFECFDF5), modifier = Modifier.fillMaxWidth()) {
              Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text("Expected Output:", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color(0xFF065F46))
                Text(proj.expectedOutput, fontFamily = FontFamily.Monospace, fontSize = 11.5.sp, color = Color(0xFF064E3B))
              }
            }
            Text("Business Impact: ${proj.businessImpact}", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF1D4ED8))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
              OutlinedButton(
                onClick = { viewModel.toggleProjectCompleted(proj.id) },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).testTag("ds_proj_done_${proj.number}")
              ) {
                Icon(
                  imageVector = if (isDone) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                  contentDescription = null,
                  tint = if (isDone) Color(0xFF059669) else Color(0xFF64748B),
                  modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isDone) "Completed" else "Mark Done", fontSize = 12.sp)
              }
              Button(
                onClick = {
                  viewModel.openInLiveRunner(
                    title = "Project #${proj.number}: ${proj.title}",
                    language = DsCodeLanguage.PYTHON,
                    code = proj.code
                  )
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1.3f).testTag("ds_proj_run_${proj.number}")
              ) {
                Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Run Project Prototype", fontSize = 12.sp, fontWeight = FontWeight.Bold)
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
fun DataSciencePracticeTab(
  viewModel: DataScienceCourseViewModel,
  uiState: DataScienceCourseUiState,
  modifier: Modifier = Modifier
) {
  val filtered = remember(uiState.selectedPracticeType, viewModel.practiceExercises) {
    if (uiState.selectedPracticeType == null) viewModel.practiceExercises
    else viewModel.practiceExercises.filter { it.type == uiState.selectedPracticeType }
  }
  val active = filtered.find { it.id == uiState.selectedPracticeId }
    ?: filtered.firstOrNull()
    ?: viewModel.practiceExercises.first()
  val isCompleted = uiState.progress.completedPracticeIds.contains(active.id)

  val syntaxLang = when (active.language) {
    DsCodeLanguage.R -> CompilerLanguage.R
    else -> CompilerLanguage.PYTHON
  }

  var codeField by remember(active.id) {
    mutableStateOf(TextFieldValue(uiState.practiceCodeInput, TextRange(uiState.practiceCodeInput.length)))
  }
  LaunchedEffect(uiState.practiceCodeInput) {
    if (codeField.text != uiState.practiceCodeInput) {
      val clamped = codeField.selection.start.coerceIn(0, uiState.practiceCodeInput.length)
      codeField = TextFieldValue(uiState.practiceCodeInput, TextRange(clamped))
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
        .testTag("ds_practice_scroll"),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FilterChip(
        selected = uiState.selectedPracticeType == null,
        onClick = { viewModel.selectPracticeType(null) },
        label = { Text("All (${viewModel.practiceExercises.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFD1FAE5), selectedLabelColor = Color(0xFF065F46)),
        modifier = Modifier.testTag("ds_practice_type_all")
      )
      DsPracticeType.entries.forEach { t ->
        FilterChip(
          selected = uiState.selectedPracticeType == t,
          onClick = { viewModel.selectPracticeType(t) },
          label = { Text(t.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFD1FAE5), selectedLabelColor = Color(0xFF065F46)),
          modifier = Modifier.testTag("ds_practice_type_${t.name.lowercase()}")
        )
      }
    }

    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      filtered.forEach { ex ->
        val selected = ex.id == active.id
        val done = uiState.progress.completedPracticeIds.contains(ex.id)
        FilterChip(
          selected = selected,
          onClick = { viewModel.selectPracticeExercise(ex.id) },
          leadingIcon = if (done) {
            { Icon(Icons.Default.CheckCircle, contentDescription = "Passed", tint = Color(0xFF059669), modifier = Modifier.size(16.dp)) }
          } else null,
          label = { Text("#${ex.number} ${ex.title}", fontSize = 12.sp) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFF059669), selectedLabelColor = Color.White),
          modifier = Modifier.testTag("ds_practice_ex_${ex.id}")
        )
      }
    }

    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "${active.type.label} • ${active.level.label} • ${active.topicTag}",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF065F46)
            )
            Text(active.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A))
          }
          Surface(shape = RoundedCornerShape(8.dp), color = if (isCompleted) Color(0xFFDCFCE7) else Color(0xFFF1F5F9)) {
            Text(
              text = if (isCompleted) "Passed ✓" else active.language.label,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = if (isCompleted) Color(0xFF166534) else Color(0xFF475569),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
        }
        Text(active.prompt, fontSize = 13.5.sp, lineHeight = 19.sp, color = Color(0xFF334155))
        Text("Steps:", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF0F172A))
        active.instructions.forEachIndexed { idx, step ->
          Text("${idx + 1}. $step", fontSize = 12.5.sp, color = Color(0xFF475569))
        }
      }
    }

    PbrainCodeEditorCard(
      value = codeField,
      onValueChange = { adjusted ->
        codeField = adjusted
        viewModel.updatePracticeCode(adjusted.text)
      },
      language = syntaxLang,
      headerTitle = "Your Code (${active.language.fileName})",
      editorTestTag = "ds_practice_code_editor",
      minHeight = 140.dp,
      accentColor = Color(0xFF34D399),
      headerColor = Color(0xFF34D399),
      headerActions = {
        Text(
          text = "Reset Starter",
          fontSize = 11.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color(0xFFFDE047),
          modifier = Modifier
            .clickable { viewModel.resetPracticeExercise() }
            .padding(horizontal = 4.dp, vertical = 2.dp)
            .testTag("ds_practice_reset_button")
        )
      }
    )

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      Button(
        onClick = { viewModel.evaluateActivePractice() },
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.weight(1f).testTag("ds_practice_check_button")
      ) {
        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Check Solution", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
      }
      OutlinedButton(
        onClick = {
          viewModel.openInLiveRunner(
            title = "Practice: ${active.title}",
            language = active.language,
            code = uiState.practiceCodeInput
          )
        },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.weight(1f).testTag("ds_practice_run_live_button")
      ) {
        Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Execute Live", fontWeight = FontWeight.SemiBold, fontSize = 12.5.sp)
      }
    }

    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
      OutlinedButton(
        onClick = { viewModel.togglePracticeHint() },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.weight(1f).testTag("ds_practice_hint_button")
      ) {
        Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(if (uiState.practiceShowHint) "Hide Hint" else "Show Hint", fontSize = 12.sp)
      }
      OutlinedButton(
        onClick = { viewModel.togglePracticeSolution() },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.weight(1f).testTag("ds_practice_solution_button")
      ) {
        Icon(Icons.Default.Visibility, contentDescription = null, tint = Color(0xFF2563EB), modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text(if (uiState.practiceShowSolution) "Hide Solution" else "View Solution", fontSize = 12.sp)
      }
      OutlinedButton(
        onClick = { viewModel.resetPracticeExercise() },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.testTag("ds_practice_reset_icon_btn")
      ) {
        Icon(Icons.Default.RestartAlt, contentDescription = "Reset code", modifier = Modifier.size(18.dp))
      }
    }

    if (uiState.practiceShowHint) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFFFFBEB),
        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text("Hint: ${active.hint}", fontSize = 13.sp, color = Color(0xFF92400E), modifier = Modifier.padding(12.dp))
      }
    }

    if (uiState.practiceShowSolution) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFDBEAFE)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text("Reference Solution & Expected Output", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E3A8A))
          DsDarkCodeCard(label = active.language.fileName, code = active.solutionCode, language = active.language)
          Text("Expected Output: ${active.expectedOutputPreview}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF065F46))
        }
      }
    }

    uiState.practiceEvaluation?.let { eval ->
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = if (eval.passed) Color(0xFFECFDF5) else Color(0xFFFEF2F2)),
        border = BorderStroke(1.dp, if (eval.passed) Color(0xFF10B981) else Color(0xFFEF4444)),
        modifier = Modifier.fillMaxWidth().testTag("ds_practice_eval_card")
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = if (eval.passed) Icons.Default.CheckCircle else Icons.Default.Cancel,
              contentDescription = null,
              tint = if (eval.passed) Color(0xFF059669) else Color(0xFFDC2626),
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(eval.summary, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = if (eval.passed) Color(0xFF065F46) else Color(0xFF991B1B))
          }
          eval.passedChecks.forEach { Text("✓ $it", fontSize = 12.sp, color = Color(0xFF047857)) }
          eval.missingChecks.forEach { Text("✗ $it", fontSize = 12.sp, color = Color(0xFFB91C1C)) }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
fun DataScienceQuizTab(
  viewModel: DataScienceCourseViewModel,
  uiState: DataScienceCourseUiState,
  modifier: Modifier = Modifier
) {
  val session = uiState.quizSession
  val questions = viewModel.activeQuizQuestions()
  val current = questions.getOrNull(session.currentIndex)

  val bestScore = when (session.level) {
    DsLevel.BEGINNER -> uiState.progress.beginnerQuizBest
    DsLevel.INTERMEDIATE -> uiState.progress.intermediateQuizBest
    DsLevel.ADVANCED -> uiState.progress.advancedQuizBest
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
        .testTag("ds_quiz_scroll"),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      DsLevel.entries.forEach { lvl ->
        val selected = session.level == lvl && !session.retryWrongOnly
        val lvlCount = viewModel.allQuizQuestions.count { it.level == lvl }
        FilterChip(
          selected = selected,
          onClick = { viewModel.startQuizSession(lvl) },
          label = { Text("${lvl.label} ($lvlCount MCQs)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFD1FAE5), selectedLabelColor = Color(0xFF065F46)),
          modifier = Modifier.testTag("ds_quiz_level_${lvl.name.lowercase()}")
        )
      }
    }

    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = Color(0xFF064E3B)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (session.retryWrongOnly) "Retry Missed Questions" else "Data Science • ${session.level.label} Quiz",
              fontWeight = FontWeight.ExtraBold,
              fontSize = 15.sp,
              color = Color.White
            )
            Text(
              text = "Score: ${session.sessionCorrectCount} / ${questions.size} • Best: $bestScore/50",
              fontSize = 12.sp,
              color = Color(0xFFD1FAE5),
              modifier = Modifier.testTag("ds_quiz_score_text")
            )
          }
          OutlinedButton(
            onClick = { viewModel.restartQuizSession() },
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            border = BorderStroke(1.dp, Color(0xFF6EE7B7)),
            modifier = Modifier.testTag("ds_quiz_restart_top_button")
          ) {
            Icon(Icons.Default.Refresh, contentDescription = "Restart quiz", tint = Color.White, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Restart", color = Color.White, fontSize = 12.sp)
          }
        }
        LinearProgressIndicator(
          progress = {
            if (questions.isEmpty()) 0f
            else ((session.currentIndex + if (session.isFinished || session.isSubmitted) 1 else 0).toFloat() / questions.size).coerceIn(0f, 1f)
          },
          modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
          color = Color(0xFFFDE047),
          trackColor = Color(0xFF065F46)
        )
      }
    }

    if (session.isFinished || current == null) {
      val pct = if (questions.isEmpty()) 0 else ((session.sessionCorrectCount * 100f) / questions.size).toInt()
      val wrongPoolSize = session.sessionWrongIds.ifEmpty { uiState.progress.wrongQuizIds.toList() }.size

      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
        modifier = Modifier.fillMaxWidth().testTag("ds_quiz_summary_card")
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Quiz Complete!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A))
          }
          Text(
            text = "You scored ${session.sessionCorrectCount} out of ${questions.size} ($pct%).",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF065F46)
          )
          Text(
            text = "Total Data Science MCQs mastered: ${uiState.progress.correctQuizIds.size} / ${viewModel.allQuizQuestions.size}.",
            fontSize = 13.sp,
            color = Color(0xFF475569)
          )
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (wrongPoolSize > 0) {
              OutlinedButton(
                onClick = { viewModel.startRetryWrongQuizSession() },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier.weight(1f).testTag("ds_quiz_retry_wrong_button")
              ) {
                Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Retry Wrong ($wrongPoolSize)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }
            }
            Button(
              onClick = { viewModel.restartQuizSession() },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f).testTag("ds_quiz_restart_button")
            ) {
              Text("Restart Quiz", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
            }
          }
        }
      }
    } else {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth().testTag("ds_quiz_question_card")
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFD1FAE5)) {
              Text(
                text = "Question ${session.currentIndex + 1} of ${questions.size} • ${current.topicTag}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF065F46),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
            if (session.isSubmitted) {
              val isRight = session.selectedOptionIndex == current.correctIndex
              Text(
                text = if (isRight) "Correct ✓" else "Incorrect ✗",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isRight) Color(0xFF059669) else Color(0xFFDC2626)
              )
            }
          }

          Text(current.question, fontSize = 15.sp, fontWeight = FontWeight.Bold, lineHeight = 22.sp, color = Color(0xFF0F172A))

          current.codeSnippet?.let { snippet ->
            DsDarkCodeCard(label = "Code Snippet", code = snippet, language = DsCodeLanguage.PYTHON)
          }

          current.options.forEachIndexed { idx, optText ->
            val picked = session.selectedOptionIndex == idx
            val isCorrectOpt = idx == current.correctIndex
            val bgColor = when {
              session.isSubmitted && isCorrectOpt -> Color(0xFFECFDF5)
              session.isSubmitted && picked && !isCorrectOpt -> Color(0xFFFEF2F2)
              picked -> Color(0xFFD1FAE5)
              else -> Color(0xFFF8FAFC)
            }
            val borderColor = when {
              session.isSubmitted && isCorrectOpt -> Color(0xFF10B981)
              session.isSubmitted && picked && !isCorrectOpt -> Color(0xFFEF4444)
              picked -> Color(0xFF059669)
              else -> Color(0xFFE2E8F0)
            }

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = bgColor,
              border = BorderStroke(1.dp, borderColor),
              modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !session.isSubmitted) { viewModel.selectQuizOption(idx) }
                .testTag("ds_quiz_opt_$idx")
            ) {
              Text(
                text = "${'A' + idx}. $optText",
                fontSize = 13.5.sp,
                color = Color(0xFF0F172A),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
              )
            }
          }

          if (!session.isSubmitted) {
            Button(
              onClick = { viewModel.submitQuizAnswer() },
              enabled = session.selectedOptionIndex != null,
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth().testTag("ds_quiz_submit_button")
            ) {
              Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Submit Answer", fontWeight = FontWeight.Bold)
            }
          } else {
            val isCorrect = session.selectedOptionIndex == current.correctIndex
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (isCorrect) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
              border = BorderStroke(1.dp, if (isCorrect) Color(0xFF10B981) else Color(0xFFEF4444)),
              modifier = Modifier.fillMaxWidth().testTag("ds_quiz_feedback_card")
            ) {
              Text(
                text = (if (isCorrect) "Correct! " else "Incorrect (Correct: ${'A' + current.correctIndex}). ") + current.explanation,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = if (isCorrect) Color(0xFF166534) else Color(0xFF991B1B),
                modifier = Modifier.padding(12.dp)
              )
            }

            Button(
              onClick = { viewModel.nextQuizQuestion() },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.fillMaxWidth().testTag("ds_quiz_next_button")
            ) {
              Text(
                text = if (session.currentIndex + 1 < questions.size) "Next Question" else "Finish Quiz",
                fontWeight = FontWeight.Bold
              )
              Spacer(modifier = Modifier.width(6.dp))
              Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
          }
        }
      }
    }

    val retryableCount = uiState.progress.wrongQuizIds.size
    if (retryableCount > 0 && !session.isFinished && !session.retryWrongOnly) {
      OutlinedButton(
        onClick = { viewModel.startRetryWrongQuizSession() },
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.fillMaxWidth().testTag("ds_quiz_retry_saved_wrong_btn")
      ) {
        Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Practice $retryableCount Previously Missed Question(s)", fontSize = 12.5.sp)
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
    }
  }
}
