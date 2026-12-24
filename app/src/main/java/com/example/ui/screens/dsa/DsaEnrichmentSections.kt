package com.example.ui.screens.dsa

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DsaComplexityRow
import com.example.model.DsaDryRunRow
import com.example.model.DsaExerciseItem
import com.example.model.DsaQaItem
import com.example.model.DsaTerm

@Composable
internal fun DsaObjectivesCard(
  objectives: List<String>,
  accent: Color
) {
  DsaRichCard(title = "Learning Objectives", accent = accent, tag = "dsa_section_objectives") {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
      objectives.forEach { goal ->
        Row(
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = null,
            tint = Color(0xFF059669),
            modifier = Modifier
              .padding(top = 2.dp)
              .size(16.dp)
          )
          Text(goal, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF1E293B), modifier = Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
internal fun DsaDetailedExplanationCard(
  explanation: String,
  whyAndWhen: String,
  accent: Color
) {
  DsaRichCard(title = "Detailed Concept Explanation", accent = accent, tag = "dsa_section_detailed_explanation") {
    Text(explanation, fontSize = 13.5.sp, lineHeight = 21.sp, color = Color(0xFF1E293B))
    Spacer(modifier = Modifier.height(6.dp))
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = accent.copy(alpha = 0.08f),
      border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "Why & When to Use",
          fontSize = 12.5.sp,
          fontWeight = FontWeight.ExtraBold,
          color = accent
        )
        Text(whyAndWhen, fontSize = 12.8.sp, lineHeight = 19.sp, color = Color(0xFF1E293B))
      }
    }
  }
}

@Composable
internal fun DsaTerminologyCard(
  terms: List<DsaTerm>,
  accent: Color
) {
  DsaRichCard(title = "Important Terminology", accent = accent, tag = "dsa_section_terminology") {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      terms.forEachIndexed { idx, item ->
        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
          Text(item.term, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
          Text(item.definition, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF475569))
        }
        if (idx < terms.lastIndex) {
          HorizontalDivider(color = Color(0xFFE2E8F0))
        }
      }
    }
  }
}

@Composable
internal fun DsaStepByStepWorkingCard(
  steps: List<String>,
  accent: Color
) {
  DsaRichCard(title = "Step-by-Step Working", accent = accent, tag = "dsa_section_step_working") {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      steps.forEachIndexed { idx, line ->
        Row(
          verticalAlignment = Alignment.Top,
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = accent.copy(alpha = 0.14f)
          ) {
            Text(
              text = "${idx + 1}",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.ExtraBold,
              color = accent,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
          Text(line, fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF1E293B), modifier = Modifier.weight(1f))
        }
      }
    }
  }
}

@Composable
internal fun DsaVisualDiagramCard(
  asciiDiagram: String,
  caption: String,
  accent: Color
) {
  DsaRichCard(title = "Visual Diagram & Flowchart", accent = accent, tag = "dsa_section_visual_diagram") {
    Text(caption, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF475569))
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = Color(0xFF0F172A),
      modifier = Modifier.fillMaxWidth()
    ) {
      Text(
        text = asciiDiagram.trimIndent(),
        fontFamily = FontFamily.Monospace,
        fontSize = 11.5.sp,
        lineHeight = 17.sp,
        color = Color(0xFFE2E8F0),
        modifier = Modifier
          .horizontalScroll(rememberScrollState())
          .padding(14.dp)
      )
    }
  }
}

@Composable
internal fun DsaLineByLineCard(
  languageName: String,
  lines: List<String>,
  accent: Color
) {
  if (lines.isEmpty()) return
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = Color(0xFFF8FAFC),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("dsa_section_line_by_line")
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Text(
        text = "Line-by-Line Explanation ($languageName)",
        fontSize = 12.5.sp,
        fontWeight = FontWeight.ExtraBold,
        color = accent
      )
      lines.forEachIndexed { idx, explanation ->
        Text(
          text = "${idx + 1}. $explanation",
          fontSize = 12.2.sp,
          lineHeight = 18.sp,
          color = Color(0xFF334155)
        )
      }
    }
  }
}

@Composable
internal fun DsaDryRunTableCard(
  title: String,
  rows: List<DsaDryRunRow>,
  accent: Color
) {
  DsaRichCard(title = "Dry Run Trace — $title", accent = accent, tag = "dsa_section_dry_run") {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
    ) {
      Surface(color = accent.copy(alpha = 0.12f), shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)) {
        Row(modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp)) {
          Text("Step", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = accent, modifier = Modifier.width(64.dp))
          Text("State", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = accent, modifier = Modifier.width(156.dp))
          Text("Variables", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = accent, modifier = Modifier.width(136.dp))
          Text("Action", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = accent, modifier = Modifier.width(180.dp))
        }
      }
      rows.forEachIndexed { idx, row ->
        val bg = if (idx % 2 == 0) Color(0xFFFFFFFF) else Color(0xFFF8FAFC)
        Row(
          modifier = Modifier
            .background(bg)
            .padding(vertical = 8.dp, horizontal = 10.dp)
        ) {
          Text(row.step, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), modifier = Modifier.width(64.dp))
          Text(row.state, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF1E293B), modifier = Modifier.width(156.dp))
          Text(row.variables, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF334155), modifier = Modifier.width(136.dp))
          Text(row.action, fontSize = 11.5.sp, color = Color(0xFF475569), modifier = Modifier.width(180.dp))
        }
        HorizontalDivider(color = Color(0xFFE2E8F0))
      }
    }
  }
}

@Composable
internal fun DsaComplexityTableCard(
  rows: List<DsaComplexityRow>,
  accent: Color
) {
  DsaRichCard(title = "Best, Average & Worst Case Analysis", accent = accent, tag = "dsa_section_complexity_table") {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
    ) {
      Surface(color = Color(0xFFE0F2FE), shape = RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp)) {
        Row(modifier = Modifier.padding(vertical = 8.dp, horizontal = 10.dp)) {
          Text("Operation", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0369A1), modifier = Modifier.width(148.dp))
          Text("Best (Ω)", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF059669), modifier = Modifier.width(86.dp))
          Text("Average (Θ)", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF2563EB), modifier = Modifier.width(96.dp))
          Text("Worst (O)", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFE11D48), modifier = Modifier.width(96.dp))
          Text("Space", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFF7C3AED), modifier = Modifier.width(92.dp))
        }
      }
      rows.forEachIndexed { idx, row ->
        val bg = if (idx % 2 == 0) Color(0xFFFFFFFF) else Color(0xFFF8FAFC)
        Row(
          modifier = Modifier
            .background(bg)
            .padding(vertical = 8.dp, horizontal = 10.dp)
        ) {
          Text(row.operation, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), modifier = Modifier.width(148.dp))
          Text(row.best, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF059669), modifier = Modifier.width(86.dp))
          Text(row.average, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF2563EB), modifier = Modifier.width(96.dp))
          Text(row.worst, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFFE11D48), modifier = Modifier.width(96.dp))
          Text(row.space, fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = Color(0xFF7C3AED), modifier = Modifier.width(92.dp))
        }
        HorizontalDivider(color = Color(0xFFE2E8F0))
      }
    }
  }
}

@Composable
internal fun DsaCommonMistakesCard(mistakes: List<String>) {
  DsaRichCard(title = "Common Student Mistakes", accent = Color(0xFFD97706), tag = "dsa_section_common_mistakes") {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      mistakes.forEach { item ->
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFFFFBEB),
          border = BorderStroke(1.dp, Color(0xFFFDE68A)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Warning,
              contentDescription = null,
              tint = Color(0xFFD97706),
              modifier = Modifier
                .padding(top = 2.dp)
                .size(16.dp)
            )
            Text(item, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF78350F), modifier = Modifier.weight(1f))
          }
        }
      }
    }
  }
}

@Composable
internal fun DsaInterviewQaCard(
  qas: List<DsaQaItem>,
  accent: Color
) {
  DsaRichCard(title = "Interview Questions & Answers", accent = accent, tag = "dsa_section_interview_qas") {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      qas.forEachIndexed { idx, qa ->
        var expanded by remember(qa.question) { mutableStateOf(idx == 0) }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFFF8FAFC),
          border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable { expanded = !expanded }
        ) {
          Column(modifier = Modifier.padding(12.dp)) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 40.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = "Q${idx + 1}. ${qa.question}",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF0F172A),
                modifier = Modifier.weight(1f)
              )
              Icon(
                imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                contentDescription = if (expanded) "Collapse answer" else "Expand answer",
                tint = accent
              )
            }
            AnimatedVisibility(
              visible = expanded,
              enter = expandVertically() + fadeIn(),
              exit = shrinkVertically() + fadeOut()
            ) {
              Text(
                text = qa.answer,
                fontSize = 12.6.sp,
                lineHeight = 19.sp,
                color = Color(0xFF334155),
                modifier = Modifier.padding(top = 6.dp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun DsaPracticeExercisesCard(
  exercises: List<DsaExerciseItem>,
  accent: Color
) {
  DsaRichCard(title = "Practice Exercises", accent = accent, tag = "dsa_section_practice_exercises") {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
      exercises.forEach { ex ->
        var showHint by remember(ex.title) { mutableStateOf(false) }
        val diffColor = when (ex.difficulty.lowercase()) {
          "easy", "beginner" -> Color(0xFF059669)
          "hard", "advanced" -> Color(0xFFE11D48)
          else -> Color(0xFF2563EB)
        }
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFFF8FAFC),
          border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(ex.title, fontSize = 13.sp, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A), modifier = Modifier.weight(1f))
              Surface(shape = RoundedCornerShape(8.dp), color = diffColor.copy(alpha = 0.12f)) {
                Text(
                  text = ex.difficulty,
                  fontSize = 10.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = diffColor,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
              }
            }
            Text(ex.prompt, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF334155))
            TextButton(
              onClick = { showHint = !showHint },
              modifier = Modifier.defaultMinSize(minHeight = 48.dp)
            ) {
              Icon(Icons.Default.Lightbulb, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text(
                text = if (showHint) "Hide Hint" else "Show Hint",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFD97706)
              )
            }
            AnimatedVisibility(visible = showHint) {
              Text(
                text = "Hint: ${ex.hint}",
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = Color(0xFF78350F),
                modifier = Modifier
                  .fillMaxWidth()
                  .clip(RoundedCornerShape(8.dp))
                  .background(Color(0xFFFFFBEB))
                  .padding(8.dp)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
internal fun DsaKeyPointsAndSummaryCard(
  keyPoints: List<String>,
  summary: String,
  accent: Color
) {
  DsaRichCard(title = "Key Points & Lesson Summary", accent = accent, tag = "dsa_section_summary") {
    Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
      keyPoints.forEach { point ->
        Text("• $point", fontSize = 12.8.sp, lineHeight = 19.sp, color = Color(0xFF1E293B))
      }
    }
    Spacer(modifier = Modifier.height(6.dp))
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .clip(RoundedCornerShape(12.dp))
        .background(accent.copy(alpha = 0.08f))
        .padding(12.dp)
    ) {
      Text(summary, fontSize = 12.8.sp, lineHeight = 19.sp, fontWeight = FontWeight.Medium, color = Color(0xFF0F172A))
    }
  }
}

@Composable
private fun DsaRichCard(
  title: String,
  accent: Color,
  tag: String,
  content: @Composable () -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag(tag)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.ExtraBold,
        color = accent
      )
      content()
    }
  }
}
