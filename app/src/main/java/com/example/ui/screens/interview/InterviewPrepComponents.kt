package com.example.ui.screens.interview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BusinessCenter
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.InterviewDifficulty
import com.example.model.InterviewPrepProgressData
import com.example.model.InterviewPrepTab
import com.example.ui.viewmodel.InterviewPrepUiState

@Composable
fun InterviewPrepHeaderBanner(
  progress: InterviewPrepProgressData,
  totalItemsCount: Int,
  modifier: Modifier = Modifier
) {
  val completedCount = progress.completedQuestionIds.size
  val fraction = if (totalItemsCount > 0) {
    (completedCount.toFloat() / totalItemsCount.toFloat()).coerceIn(0f, 1f)
  } else {
    0f
  }
  val readinessPercent = (fraction * 100).toInt()

  Card(
    modifier = modifier.fillMaxWidth(),
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Box(
          modifier = Modifier
            .size(44.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
              Brush.linearGradient(listOf(Color(0xFF2563EB), Color(0xFF7C3AED)))
            ),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.BusinessCenter,
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
          )
        }
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Campus Placement Studio",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
          )
          Text(
            text = "Technical • HR STAR • Aptitude • Coding • AI & Voice Mock",
            style = MaterialTheme.typography.bodySmall,
            color = Color(0xFF475569)
          )
        }
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFEFF6FF)
        ) {
          Text(
            text = "$readinessPercent%",
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF2563EB),
            fontSize = 13.sp,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
          )
        }
      }

      LinearProgressIndicator(
        progress = { fraction },
        modifier = Modifier
          .fillMaxWidth()
          .height(7.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = Color(0xFF4F46E5),
        trackColor = Color(0xFFE2E8F0)
      )

      Text(
        text = "$completedCount of $totalItemsCount core items practiced • ${progress.mockSessionsCompleted} AI/Voice mocks completed",
        style = MaterialTheme.typography.labelSmall,
        color = Color(0xFF64748B)
      )
    }
  }
}

@Composable
fun InterviewTabRow(
  activeTab: InterviewPrepTab,
  onSelectTab: (InterviewPrepTab) -> Unit,
  modifier: Modifier = Modifier
) {
  Row(
    modifier = modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState())
      .testTag("interview_tabs_row"),
    horizontalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    InterviewPrepTab.entries.forEach { tab ->
      val selected = activeTab == tab
      FilterChip(
        selected = selected,
        onClick = { onSelectTab(tab) },
        label = {
          Text(
            text = tab.label,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
          )
        },
        shape = RoundedCornerShape(18.dp),
        colors = FilterChipDefaults.filterChipColors(
          containerColor = Color.White,
          labelColor = Color(0xFF334155),
          selectedContainerColor = Color(0xFF2563EB),
          selectedLabelColor = Color.White
        ),
        border = FilterChipDefaults.filterChipBorder(
          enabled = true,
          selected = selected,
          borderColor = Color(0xFFE5E7EB),
          selectedBorderColor = Color(0xFF2563EB)
        ),
        modifier = Modifier.testTag("interview_tab_${tab.name.lowercase()}")
      )
    }
  }
}

@Composable
fun InterviewTopicAndDifficultyFilters(
  selectedDifficulty: InterviewDifficulty?,
  selectedTopic: String,
  topics: List<String>,
  onSelectDifficulty: (InterviewDifficulty?) -> Unit,
  onSelectTopic: (String) -> Unit
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      val allSelected = selectedDifficulty == null
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (allSelected) Color(0xFF0F172A) else Color.White,
        border = BorderStroke(1.dp, if (allSelected) Color(0xFF0F172A) else Color(0xFFE5E7EB)),
        modifier = Modifier
          .clickable { onSelectDifficulty(null) }
          .testTag("difficulty_filter_all")
      ) {
        Text(
          text = "All Levels",
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = if (allSelected) Color.White else Color(0xFF334155),
          modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
      }

      InterviewDifficulty.entries.forEach { diff ->
        val isSelected = selectedDifficulty == diff
        val activeColor = when (diff) {
          InterviewDifficulty.BEGINNER -> Color(0xFF059669)
          InterviewDifficulty.INTERMEDIATE -> Color(0xFF2563EB)
          InterviewDifficulty.ADVANCED -> Color(0xFF7C3AED)
        }
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = if (isSelected) activeColor else Color.White,
          border = BorderStroke(1.dp, if (isSelected) activeColor else Color(0xFFE5E7EB)),
          modifier = Modifier
            .clickable { onSelectDifficulty(diff) }
            .testTag("difficulty_filter_${diff.name.lowercase()}")
        ) {
          Text(
            text = diff.label,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (isSelected) Color.White else Color(0xFF334155),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
          )
        }
      }
    }

    if (topics.size > 1) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        topics.forEach { topic ->
          val isSelected = selectedTopic == topic
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isSelected) Color(0xFFEEF2FF) else Color.White,
            border = BorderStroke(1.dp, if (isSelected) Color(0xFF4F46E5) else Color(0xFFE5E7EB)),
            modifier = Modifier.clickable { onSelectTopic(topic) }
          ) {
            Text(
              text = topic,
              fontSize = 11.5.sp,
              fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
              color = if (isSelected) Color(0xFF4338CA) else Color(0xFF475569),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
            )
          }
        }
      }
    }
  }
}

@Composable
fun InterviewProgressAndHistorySection(
  uiState: InterviewPrepUiState,
  onResetProgress: () -> Unit
) {
  val p = uiState.progress
  val aptitudePct = if (p.aptitudeAttemptedIds.isNotEmpty()) {
    (p.aptitudeCorrectIds.size * 100) / p.aptitudeAttemptedIds.size
  } else 0
  val mockAvg = if (p.mockSessionsCompleted > 0) {
    p.mockScoreSum / p.mockSessionsCompleted
  } else 0

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
      modifier = Modifier.fillMaxWidth().testTag("interview_progress_summary_card")
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Interview Readiness & Metrics",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
          )
          OutlinedButton(
            onClick = onResetProgress,
            modifier = Modifier.testTag("interview_reset_progress_button")
          ) {
            Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Reset", fontSize = 12.sp)
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          ProgressMetricTile(
            label = "Practiced",
            value = "${p.completedQuestionIds.size}",
            accent = Color(0xFF2563EB),
            modifier = Modifier.weight(1f)
          )
          ProgressMetricTile(
            label = "Aptitude Acc.",
            value = "$aptitudePct%",
            accent = Color(0xFF059669),
            modifier = Modifier.weight(1f)
          )
          ProgressMetricTile(
            label = "Coding Solved",
            value = "${p.codingSolvedIds.size}",
            accent = Color(0xFF7C3AED),
            modifier = Modifier.weight(1f)
          )
          ProgressMetricTile(
            label = "Mock Avg",
            value = "$mockAvg%",
            accent = Color(0xFFD97706),
            modifier = Modifier.weight(1f)
          )
        }
      }
    }

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
      Icon(Icons.Default.History, contentDescription = null, tint = Color(0xFF475569), modifier = Modifier.size(18.dp))
      Text(
        text = "Recent Interview Practice History",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A)
      )
    }

    if (p.history.isEmpty()) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "No practice evaluations recorded yet. Answer Technical/HR prompts, Aptitude quizzes, Coding challenges, or start an AI Mock Interview to build your timeline.",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFF64748B),
          modifier = Modifier.padding(16.dp)
        )
      }
    } else {
      p.history.forEach { entry ->
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = Color.White),
          border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Text(
                text = "${entry.categoryLabel} • ${entry.topic} (${entry.difficultyLabel})",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF2563EB)
              )
              Row(verticalAlignment = Alignment.CenterVertically) {
                if (entry.passed) {
                  Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = Color(0xFF059669),
                    modifier = Modifier.size(14.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                }
                Text(
                  text = "${entry.scorePercent}%",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (entry.passed) Color(0xFF059669) else Color(0xFFD97706)
                )
              }
            }
            Text(
              text = entry.questionTitle,
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF0F172A),
              maxLines = 2
            )
            Text(
              text = entry.feedbackSummary,
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFF475569)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun ProgressMetricTile(
  label: String,
  value: String,
  accent: Color,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier,
    shape = RoundedCornerShape(12.dp),
    color = accent.copy(alpha = 0.08f),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.2f))
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(text = value, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp, color = accent)
      Text(text = label, fontSize = 10.5.sp, color = Color(0xFF475569), fontWeight = FontWeight.Medium)
    }
  }
}
