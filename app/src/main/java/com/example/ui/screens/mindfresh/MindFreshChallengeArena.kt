package com.example.ui.screens.mindfresh

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.MindFreshDifficulty
import com.example.model.MindFreshQuestion
import com.example.ui.viewmodel.MindFreshUiState
import kotlinx.coroutines.flow.StateFlow

@Composable
fun MindFreshCategoryLobbyView(
  uiState: MindFreshUiState,
  onSelectDifficulty: (MindFreshDifficulty) -> Unit,
  onStartChallenge: () -> Unit,
  onLoadPreviewPage: (Int) -> Unit,
  onRetryLoad: () -> Unit,
  onBackToHub: () -> Unit
) {
  val category = uiState.selectedCategory
  val accent = Color(category.accentHex)
  val totalPool = uiState.categoryTotalQuestions
  val stat = uiState.progress.categoryStats[category.name]

  Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, accent.copy(alpha = 0.28f)),
      modifier = Modifier.fillMaxWidth().testTag("mindfresh_lobby_card")
    ) {
      Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
          Box(
            modifier = Modifier
              .size(48.dp)
              .clip(RoundedCornerShape(14.dp))
              .background(Color(category.surfaceHex)),
            contentAlignment = Alignment.Center
          ) {
            Icon(iconForCategory(category), contentDescription = null, tint = accent, modifier = Modifier.size(26.dp))
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(category.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
            Text("$totalPool+ unique puzzles • ${category.subtitle}", fontSize = 12.sp, color = Color(0xFF64748B))
          }
        }

        if (stat != null && stat.attemptedCount > 0) {
          val acc = (stat.correctCount * 100) / stat.attemptedCount
          Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFF8FAFC), modifier = Modifier.fillMaxWidth()) {
            Row(
              modifier = Modifier.padding(12.dp),
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text("Best: ${stat.bestScorePercent}%", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = accent)
              Text("Accuracy: $acc%", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color(0xFF334155))
              Text("Points: +${stat.pointsEarned}", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF059669))
            }
          }
        }

        Text("Select Difficulty Level", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          MindFreshDifficulty.entries.forEach { diff ->
            val selected = uiState.selectedDifficulty == diff
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = if (selected) accent else Color.White,
              border = BorderStroke(1.dp, if (selected) accent else Color(0xFFE5E7EB)),
              modifier = Modifier
                .weight(1f)
                .clickable(enabled = !uiState.isStartingChallenge) { onSelectDifficulty(diff) }
                .testTag("mindfresh_diff_${diff.name.lowercase()}")
            ) {
              Column(
                modifier = Modifier.padding(vertical = 10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
              ) {
                Text(diff.label, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = if (selected) Color.White else Color(0xFF0F172A))
                Text("${diff.secondsPerChallenge}s • +${diff.pointsMultiplier}pts", fontSize = 10.sp, color = if (selected) Color.White.copy(alpha = 0.88f) else Color(0xFF64748B))
              }
            }
          }
        }

        if (uiState.errorMessage != null) {
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFFEF2F2),
            border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
            modifier = Modifier.fillMaxWidth().testTag("mindfresh_error_banner")
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(uiState.errorMessage, fontSize = 12.sp, color = Color(0xFF991B1B))
              }
              OutlinedButton(
                onClick = onRetryLoad,
                modifier = Modifier.testTag("mindfresh_retry_btn")
              ) {
                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Retry", fontSize = 11.5.sp)
              }
            }
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedButton(onClick = onBackToHub, modifier = Modifier.testTag("mindfresh_lobby_back_btn")) {
            Text("All Categories")
          }
          Button(
            onClick = onStartChallenge,
            enabled = !uiState.isStartingChallenge,
            colors = ButtonDefaults.buttonColors(containerColor = accent),
            modifier = Modifier.weight(1f).testTag("mindfresh_start_challenge_btn")
          ) {
            if (uiState.isStartingChallenge) {
              CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
              Spacer(modifier = Modifier.width(8.dp))
              Text("Preparing...", fontWeight = FontWeight.Bold)
            } else {
              Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Start Challenge", fontWeight = FontWeight.Bold)
            }
          }
        }
      }
    }

    // Lightweight paginated question preview card (5 items per page — never renders all 100+)
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
      modifier = Modifier.fillMaxWidth().testTag("mindfresh_preview_pagination_card")
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text("Sample Bank Preview", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0F172A))
            Text(
              text = "Page ${uiState.previewPageIndex + 1} of ${uiState.previewTotalPages} (${uiState.previewBatch.size} items loaded)",
              fontSize = 11.5.sp,
              color = Color(0xFF64748B),
              modifier = Modifier.testTag("mindfresh_page_indicator")
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            OutlinedButton(
              onClick = { onLoadPreviewPage(uiState.previewPageIndex - 1) },
              enabled = !uiState.isCategoryLoading && uiState.hasPreviousPreviewPage,
              modifier = Modifier.testTag("mindfresh_page_prev_btn")
            ) {
              Text("Prev", fontSize = 11.5.sp)
            }
            OutlinedButton(
              onClick = { onLoadPreviewPage(uiState.previewPageIndex + 1) },
              enabled = !uiState.isCategoryLoading && uiState.hasNextPreviewPage,
              modifier = Modifier.testTag("mindfresh_page_next_btn")
            ) {
              Text("Next Batch", fontSize = 11.5.sp)
            }
          }
        }

        if (uiState.isCategoryLoading) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(vertical = 18.dp)
              .testTag("mindfresh_loading_indicator"),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
          ) {
            CircularProgressIndicator(modifier = Modifier.size(22.dp), color = accent, strokeWidth = 2.5.dp)
            Spacer(modifier = Modifier.width(10.dp))
            Text("Loading batch...", fontSize = 12.5.sp, color = Color(0xFF475569))
          }
        } else {
          uiState.previewBatch.forEachIndexed { idx, item ->
            val globalNum = uiState.previewPageIndex * 5 + idx + 1
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFFF8FAFC),
              border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                  text = "#$globalNum • ${item.difficulty.label}",
                  fontSize = 10.5.sp,
                  fontWeight = FontWeight.Bold,
                  color = accent
                )
                Text(
                  text = item.prompt,
                  fontSize = 12.sp,
                  color = Color(0xFF1E293B),
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun MindFreshTimerBadge(remainingSecondsFlow: StateFlow<Int>) {
  val remainingSeconds by remainingSecondsFlow.collectAsStateWithLifecycle()
  val mins = remainingSeconds / 60
  val secs = remainingSeconds % 60
  val timerLabel = String.format("%02d:%02d", mins, secs)
  val lowTime = remainingSeconds <= 20

  Surface(
    shape = RoundedCornerShape(10.dp),
    color = if (lowTime) Color(0xFFFEF2F2) else Color(0xFFEFF6FF)
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Icon(
        Icons.Default.Timer,
        contentDescription = "Countdown Timer",
        tint = if (lowTime) Color(0xFFDC2626) else Color(0xFF2563EB),
        modifier = Modifier.size(15.dp)
      )
      Spacer(modifier = Modifier.width(4.dp))
      Text(
        text = timerLabel,
        fontWeight = FontWeight.ExtraBold,
        color = if (lowTime) Color(0xFFDC2626) else Color(0xFF2563EB),
        modifier = Modifier.testTag("mindfresh_timer_text")
      )
    }
  }
}

@Composable
fun MindFreshChallengeArenaView(
  uiState: MindFreshUiState,
  remainingSecondsFlow: StateFlow<Int>,
  onSelectOption: (Int) -> Unit,
  onSubmitAnswer: () -> Unit,
  onNextQuestion: () -> Unit,
  onFinishEarly: () -> Unit
) {
  val question: MindFreshQuestion = uiState.challengeQuestions.getOrNull(uiState.currentIndex) ?: return

  val accent = Color(uiState.selectedCategory.accentHex)
  val totalQ = uiState.challengeQuestions.size.coerceAtLeast(1)

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "Question ${uiState.currentIndex + 1} / $totalQ",
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A),
            modifier = Modifier.testTag("mindfresh_question_counter")
          )
          MindFreshTimerBadge(remainingSecondsFlow = remainingSecondsFlow)
          Text(
            text = "+${uiState.sessionPointsEarned} pts",
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF059669),
            modifier = Modifier.testTag("mindfresh_session_points")
          )
        }

        LinearProgressIndicator(
          progress = { (uiState.currentIndex + 1).toFloat() / totalQ.toFloat() },
          modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)),
          color = accent,
          trackColor = Color(0xFFE2E8F0)
        )
      }
    }

    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
      modifier = Modifier.fillMaxWidth().testTag("mindfresh_active_question_card")
    ) {
      Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
          Text(uiState.selectedCategory.title, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = accent)
          Text("${question.difficulty.label} • Batch #${uiState.batchNumber}", fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF64748B))
        }

        Text(
          text = question.prompt,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A),
          modifier = Modifier.testTag("mindfresh_question_prompt")
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          question.options.forEachIndexed { idx, option ->
            val selected = uiState.selectedOptionIndex == idx
            val submitted = uiState.isAnswerSubmitted
            val isCorrectOpt = idx == question.correctIndex

            val bg = when {
              submitted && isCorrectOpt -> Color(0xFFECFDF5)
              submitted && selected && !isCorrectOpt -> Color(0xFFFEF2F2)
              selected -> Color(0xFFEEF2FF)
              else -> Color.White
            }
            val border = when {
              submitted && isCorrectOpt -> Color(0xFF059669)
              submitted && selected && !isCorrectOpt -> Color(0xFFDC2626)
              selected -> Color(0xFF4F46E5)
              else -> Color(0xFFE5E7EB)
            }

            Surface(
              shape = RoundedCornerShape(12.dp),
              color = bg,
              border = BorderStroke(1.dp, border),
              modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !submitted) { onSelectOption(idx) }
                .testTag("mindfresh_option_$idx")
            ) {
              Row(
                modifier = Modifier.padding(13.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(
                  text = option,
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = if (selected || (submitted && isCorrectOpt)) FontWeight.SemiBold else FontWeight.Normal,
                  color = Color(0xFF0F172A),
                  modifier = Modifier.weight(1f)
                )
                if (submitted && isCorrectOpt) {
                  Icon(Icons.Default.CheckCircle, contentDescription = "Correct", tint = Color(0xFF059669), modifier = Modifier.size(18.dp))
                } else if (submitted && selected) {
                  Icon(Icons.Default.Close, contentDescription = "Incorrect", tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                }
              }
            }
          }
        }

        if (uiState.isAnswerSubmitted) {
          val isRight = uiState.selectedOptionIndex == question.correctIndex
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (isRight) Color(0xFFECFDF5) else Color(0xFFFEF2F2),
            border = BorderStroke(1.dp, if (isRight) Color(0xFF10B981) else Color(0xFFEF4444)),
            modifier = Modifier.fillMaxWidth().testTag("mindfresh_answer_feedback")
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              val safeAnswer = question.options.getOrNull(question.correctIndex) ?: "Unavailable"
              Text(
                text = if (isRight) "Correct! +${uiState.selectedDifficulty.pointsMultiplier} Points" else "Incorrect — Correct answer: $safeAnswer",
                fontWeight = FontWeight.Bold,
                color = if (isRight) Color(0xFF065F46) else Color(0xFF991B1B)
              )
              Text(text = question.explanation, style = MaterialTheme.typography.bodySmall, color = Color(0xFF1E293B))
            }
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
          OutlinedButton(onClick = onFinishEarly) {
            Text("End")
          }
          if (!uiState.isAnswerSubmitted) {
            Button(
              onClick = onSubmitAnswer,
              enabled = uiState.selectedOptionIndex != null,
              colors = ButtonDefaults.buttonColors(containerColor = accent),
              modifier = Modifier.weight(1f).testTag("mindfresh_submit_answer_btn")
            ) {
              Text("Submit Answer", fontWeight = FontWeight.Bold)
            }
          } else {
            Button(
              onClick = onNextQuestion,
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F172A)),
              modifier = Modifier.weight(1f).testTag("mindfresh_next_question_btn")
            ) {
              Text(
                text = if (uiState.currentIndex + 1 < totalQ) "Next Puzzle" else "View Score & Rewards",
                fontWeight = FontWeight.Bold
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun MindFreshSummaryCard(
  uiState: MindFreshUiState,
  onPlayAgain: () -> Unit,
  onBackToHub: () -> Unit
) {
  val summary = uiState.lastSessionSummary ?: return
  val accent = Color(uiState.selectedCategory.accentHex)

  Card(
    shape = RoundedCornerShape(20.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
    modifier = Modifier.fillMaxWidth().testTag("mindfresh_summary_card")
  ) {
    Column(
      modifier = Modifier.padding(20.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(44.dp))
      Text("${summary.categoryName} Complete!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
      Text(
        text = "Score: ${summary.scorePercent}% (${summary.correctCount}/${summary.totalQuestions}) • Time: ${summary.timeUsedSeconds}s",
        style = MaterialTheme.typography.bodyMedium,
        color = Color(0xFF334155)
      )
      Surface(shape = RoundedCornerShape(12.dp), color = Color(0xFFECFDF5)) {
        Text(
          text = "Reward Earned: +${summary.pointsEarned} Brain Points",
          fontWeight = FontWeight.ExtraBold,
          color = Color(0xFF059669),
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
      }
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
        OutlinedButton(onClick = onBackToHub, modifier = Modifier.weight(1f).testTag("mindfresh_summary_hub_btn")) {
          Text("All Categories")
        }
        Button(
          onClick = onPlayAgain,
          enabled = !uiState.isStartingChallenge,
          colors = ButtonDefaults.buttonColors(containerColor = accent),
          modifier = Modifier.weight(1f).testTag("mindfresh_play_again_btn")
        ) {
          Text(if (uiState.isStartingChallenge) "Loading..." else "Next Batch")
        }
      }
    }
  }
}
