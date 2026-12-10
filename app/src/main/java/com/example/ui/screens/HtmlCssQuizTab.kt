package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Replay
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.HtmlCssLevel
import com.example.model.HtmlCssTech
import com.example.ui.viewmodel.HtmlCssCourseUiState
import com.example.ui.viewmodel.HtmlCssCourseViewModel

@Composable
fun HtmlCssQuizTab(
  viewModel: HtmlCssCourseViewModel,
  uiState: HtmlCssCourseUiState,
  modifier: Modifier = Modifier
) {
  val session = uiState.quizSession
  val questions = viewModel.activeQuizQuestions()
  val current = questions.getOrNull(session.currentIndex)

  val bestScore = when (session.tech to session.level) {
    HtmlCssTech.HTML to HtmlCssLevel.BEGINNER -> uiState.progress.htmlBeginnerQuizBest
    HtmlCssTech.HTML to HtmlCssLevel.INTERMEDIATE -> uiState.progress.htmlIntermediateQuizBest
    HtmlCssTech.HTML to HtmlCssLevel.ADVANCED -> uiState.progress.htmlAdvancedQuizBest
    HtmlCssTech.CSS to HtmlCssLevel.BEGINNER -> uiState.progress.cssBeginnerQuizBest
    HtmlCssTech.CSS to HtmlCssLevel.INTERMEDIATE -> uiState.progress.cssIntermediateQuizBest
    else -> uiState.progress.cssAdvancedQuizBest
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
      .testTag("hc_quiz_scroll"),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    // Track Selector (HTML5 / CSS3)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      HtmlCssTech.entries.forEach { tech ->
        val selected = session.tech == tech
        FilterChip(
          selected = selected,
          onClick = { viewModel.startQuizSession(tech, session.level) },
          label = { Text("${tech.label} Quiz (105 MCQs)", fontSize = 12.5.sp, fontWeight = FontWeight.Bold) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = if (tech == HtmlCssTech.HTML) Color(0xFFFFE4E6) else Color(0xFFDBEAFE),
            selectedLabelColor = if (tech == HtmlCssTech.HTML) Color(0xFF9F1239) else Color(0xFF1E40AF)
          ),
          modifier = Modifier.testTag("hc_quiz_tech_${tech.name.lowercase()}")
        )
      }
    }

    // Difficulty Level Selector
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      HtmlCssLevel.entries.forEach { lvl ->
        val selected = session.level == lvl && !session.retryWrongOnly
        FilterChip(
          selected = selected,
          onClick = { viewModel.startQuizSession(session.tech, lvl) },
          label = { Text("${lvl.label} (35)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFFFE4E6), selectedLabelColor = Color(0xFF9F1239)),
          modifier = Modifier.testTag("hc_quiz_level_${lvl.name.lowercase()}")
        )
      }
    }

    // Score Header Card
    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = Color(0xFF881337)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = if (session.retryWrongOnly) "Retry Wrong Questions Mode" else "${session.tech.label} • ${session.level.label}",
              fontWeight = FontWeight.ExtraBold,
              fontSize = 15.sp,
              color = Color.White
            )
            Text(
              text = "Score: ${session.sessionCorrectCount} / ${questions.size} • Best: $bestScore/35",
              fontSize = 12.sp,
              color = Color(0xFFFFE4E6),
              modifier = Modifier.testTag("hc_quiz_score_text")
            )
          }
          OutlinedButton(
            onClick = { viewModel.restartQuizSession() },
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            border = BorderStroke(1.dp, Color(0xFFFDA4AF)),
            modifier = Modifier.testTag("hc_quiz_restart_top_button")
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
          trackColor = Color(0xFF9F1239)
        )
      }
    }

    if (session.isFinished || current == null) {
      val pct = if (questions.isEmpty()) 0 else ((session.sessionCorrectCount * 100f) / questions.size).toInt()
      val wrongPoolSize = session.sessionWrongIds.ifEmpty { uiState.progress.wrongQuizIds.toList() }.size

      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFFECDD3)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("hc_quiz_summary_card")
      ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFD97706), modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Text("Quiz Session Complete!", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = Color(0xFF0F172A))
          }
          Text(
            text = "You scored ${session.sessionCorrectCount} out of ${questions.size} ($pct%).",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF9F1239)
          )
          Text(
            text = "Total course MCQs mastered so far: ${uiState.progress.correctQuizIds.size} / ${viewModel.allQuizQuestions.size}.",
            fontSize = 13.sp,
            color = Color(0xFF475569)
          )
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            if (wrongPoolSize > 0) {
              OutlinedButton(
                onClick = { viewModel.startRetryWrongQuizSession() },
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                  .weight(1f)
                  .testTag("hc_quiz_retry_wrong_button")
              ) {
                Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Retry Wrong ($wrongPoolSize)", fontSize = 12.sp, fontWeight = FontWeight.Bold)
              }
            }
            Button(
              onClick = { viewModel.restartQuizSession() },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .weight(1f)
                .testTag("hc_quiz_restart_button")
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
        modifier = Modifier
          .fillMaxWidth()
          .testTag("hc_quiz_question_card")
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFFE4E6)) {
              Text(
                text = "Question ${session.currentIndex + 1} of ${questions.size} • ${current.topicTag}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF9F1239),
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

          Text(
            text = current.question,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            lineHeight = 22.sp,
            color = Color(0xFF0F172A)
          )

          current.codeSnippet?.let { snippet ->
            HtmlCssDarkCodeCard(label = "Code Snippet", code = snippet, tech = current.tech)
          }

          current.options.forEachIndexed { idx, optText ->
            val picked = session.selectedOptionIndex == idx
            val isCorrectOpt = idx == current.correctIndex
            val bgColor = when {
              session.isSubmitted && isCorrectOpt -> Color(0xFFECFDF5)
              session.isSubmitted && picked && !isCorrectOpt -> Color(0xFFFEF2F2)
              picked -> Color(0xFFFFE4E6)
              else -> Color(0xFFF8FAFC)
            }
            val borderColor = when {
              session.isSubmitted && isCorrectOpt -> Color(0xFF10B981)
              session.isSubmitted && picked && !isCorrectOpt -> Color(0xFFEF4444)
              picked -> Color(0xFFE11D48)
              else -> Color(0xFFE2E8F0)
            }

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = bgColor,
              border = BorderStroke(1.dp, borderColor),
              modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !session.isSubmitted) {
                  viewModel.selectQuizOption(idx)
                }
                .testTag("hc_quiz_opt_$idx")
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
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("hc_quiz_submit_button")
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
              modifier = Modifier
                .fillMaxWidth()
                .testTag("hc_quiz_feedback_card")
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
              modifier = Modifier
                .fillMaxWidth()
                .testTag("hc_quiz_next_button")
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
        modifier = Modifier
          .fillMaxWidth()
          .testTag("hc_quiz_retry_saved_wrong_btn")
      ) {
        Icon(Icons.Default.Replay, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("Practice $retryableCount Previously Missed Question(s)", fontSize = 12.5.sp)
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}
