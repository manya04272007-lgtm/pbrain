package com.example.ui.screens.quizzone

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.RemoveCircleOutline
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.quizzone.QuizZoneAnswerReview
import com.example.data.quizzone.QuizZoneDifficulty
import com.example.data.quizzone.QuizZoneResultRecord
import com.example.ui.viewmodel.QuizReviewFilter
import com.example.ui.viewmodel.QuizZoneUiState

private val OPTION_LABELS = listOf("A", "B", "C", "D")

@Composable
internal fun QuizZoneActiveContent(
  uiState: QuizZoneUiState,
  onSelectOption: (Int) -> Unit,
  onPrevious: () -> Unit,
  onNext: () -> Unit,
  onJumpTo: (Int) -> Unit,
  onRequestSubmit: () -> Unit,
  onConfirmSubmit: () -> Unit,
  onDismissSubmit: () -> Unit,
  modifier: Modifier = Modifier
) {
  val question = uiState.currentQuestion ?: return
  val total = uiState.activeQuestions.size
  val chosenOption = uiState.selectedAnswers[question.id]

  val timerUrgent = uiState.remainingSeconds <= 15
  val timerWarn = uiState.remainingSeconds in 16..60
  val timerBg = when {
    timerUrgent -> QuizZonePalette.RoseSoft
    timerWarn -> QuizZonePalette.AmberSoft
    else -> QuizZonePalette.BlueSoft
  }
  val timerFg = when {
    timerUrgent -> QuizZonePalette.Rose
    timerWarn -> QuizZonePalette.Amber
    else -> QuizZonePalette.Blue
  }

  val diffColor = when (question.difficulty) {
    QuizZoneDifficulty.EASY -> QuizZonePalette.Emerald
    QuizZoneDifficulty.MEDIUM -> QuizZonePalette.Blue
    QuizZoneDifficulty.HARD -> QuizZonePalette.Purple
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(QuizZonePalette.Background)
  ) {
    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      // Status Row: Question Number + Difficulty + Live Countdown Timer
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "Question ${uiState.currentIndex + 1} of $total",
            fontSize = 15.sp,
            fontWeight = FontWeight.ExtraBold,
            color = QuizZonePalette.TextPrimary,
            modifier = Modifier.testTag("quiz_zone_question_number")
          )
          Text(
            text = "${uiState.answeredCount} of $total answered",
            fontSize = 11.5.sp,
            color = QuizZonePalette.TextSecondary
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
          Surface(
            shape = RoundedCornerShape(20.dp),
            color = diffColor.copy(alpha = 0.12f)
          ) {
            Text(
              text = question.difficulty.label,
              fontSize = 11.5.sp,
              fontWeight = FontWeight.Bold,
              color = diffColor,
              modifier = Modifier
                .padding(horizontal = 10.dp, vertical = 5.dp)
                .testTag("quiz_zone_question_difficulty")
            )
          }

          Surface(
            shape = RoundedCornerShape(20.dp),
            color = timerBg,
            border = BorderStroke(1.dp, timerFg.copy(alpha = 0.35f))
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              Icon(Icons.Default.Timer, contentDescription = "Remaining time", tint = timerFg, modifier = Modifier.size(15.dp))
              Text(
                text = formatSeconds(uiState.remainingSeconds),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = timerFg,
                modifier = Modifier.testTag("quiz_zone_timer_text")
              )
            }
          }
        }
      }

      LinearProgressIndicator(
        progress = { ((uiState.currentIndex + 1).toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f) },
        color = QuizZonePalette.Purple,
        trackColor = QuizZonePalette.SoftSurface,
        modifier = Modifier
          .fillMaxWidth()
          .height(7.dp)
          .clip(RoundedCornerShape(4.dp))
      )

      // Question Palette (quick jump across questions)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        uiState.activeQuestions.forEachIndexed { idx, q ->
          val isCurrent = idx == uiState.currentIndex
          val pickedIdx = uiState.selectedAnswers[q.id]
          val isAnswered = pickedIdx != null
          val isCorrect = isAnswered && pickedIdx == q.correctIndex
          val pillBg = when {
            isCurrent -> QuizZonePalette.Purple
            isCorrect -> QuizZonePalette.EmeraldSoft
            isAnswered -> QuizZonePalette.RoseSoft
            else -> QuizZonePalette.SoftSurface
          }
          val pillFg = when {
            isCurrent -> Color.White
            isCorrect -> QuizZonePalette.Emerald
            isAnswered -> QuizZonePalette.Rose
            else -> QuizZonePalette.TextSecondary
          }
          Surface(
            shape = CircleShape,
            color = pillBg,
            border = BorderStroke(1.dp, if (isCurrent) QuizZonePalette.Purple else QuizZonePalette.Border),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .size(36.dp)
              .clip(CircleShape)
              .clickable { onJumpTo(idx) }
              .testTag("quiz_zone_nav_dot_$idx")
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text("${idx + 1}", fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = pillFg)
            }
          }
        }
      }

      // Main Question Card
      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = QuizZonePalette.CardSurface),
        border = BorderStroke(1.dp, QuizZonePalette.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = QuizZonePalette.PurpleSoft,
              modifier = Modifier.weight(1f, fill = false)
            ) {
              Text(
                text = question.topic,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = QuizZonePalette.Purple,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
            Spacer(Modifier.width(8.dp))
            Text(
              text = "Q${uiState.currentIndex + 1}",
              fontSize = 12.sp,
              fontWeight = FontWeight.ExtraBold,
              color = QuizZonePalette.Blue
            )
          }

          Text(
            text = question.questionText,
            fontSize = 16.sp,
            lineHeight = 23.sp,
            fontWeight = FontWeight.Bold,
            color = QuizZonePalette.TextPrimary,
            modifier = Modifier.testTag("quiz_zone_question_text")
          )

          if (!question.codeSnippet.isNullOrBlank()) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color(0xFF0F172A),
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = question.codeSnippet,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = Color(0xFFE2E8F0),
                modifier = Modifier.padding(12.dp)
              )
            }
          }
        }
      }

      // 4 Options (A, B, C, D) with immediate correctness highlighting
      val isQuestionAnswered = chosenOption != null
      val isChosenCorrect = chosenOption == question.correctIndex
      question.options.forEachIndexed { idx, optText ->
        val isSelected = chosenOption == idx
        val isCorrectOpt = idx == question.correctIndex
        val optBg = when {
          isQuestionAnswered && isCorrectOpt -> QuizZonePalette.EmeraldSoft
          isQuestionAnswered && isSelected && !isCorrectOpt -> QuizZonePalette.RoseSoft
          isSelected -> QuizZonePalette.BlueSoft
          else -> QuizZonePalette.CardSurface
        }
        val optBorder = when {
          isQuestionAnswered && isCorrectOpt -> QuizZonePalette.Emerald
          isQuestionAnswered && isSelected && !isCorrectOpt -> QuizZonePalette.Rose
          isSelected -> QuizZonePalette.Blue
          else -> QuizZonePalette.Border
        }
        val badgeBg = when {
          isQuestionAnswered && isCorrectOpt -> QuizZonePalette.Emerald
          isQuestionAnswered && isSelected && !isCorrectOpt -> QuizZonePalette.Rose
          isSelected -> QuizZonePalette.Blue
          else -> QuizZonePalette.SoftSurface
        }
        val badgeFg = if (isSelected || (isQuestionAnswered && isCorrectOpt)) Color.White else QuizZonePalette.TextPrimary

        Surface(
          shape = RoundedCornerShape(14.dp),
          color = optBg,
          border = BorderStroke(
            width = if (isSelected || (isQuestionAnswered && isCorrectOpt)) 2.dp else 1.dp,
            color = optBorder
          ),
          shadowElevation = if (isSelected || (isQuestionAnswered && isCorrectOpt)) 2.dp else 1.dp,
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(enabled = !isQuestionAnswered) { onSelectOption(idx) }
            .testTag("quiz_zone_option_$idx")
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Box(
              modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(badgeBg),
              contentAlignment = Alignment.Center
            ) {
              Text(
                text = OPTION_LABELS.getOrElse(idx) { "${idx + 1}" },
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = badgeFg
              )
            }
            Text(
              text = optText,
              fontSize = 14.sp,
              lineHeight = 20.sp,
              fontWeight = if (isSelected || (isQuestionAnswered && isCorrectOpt)) FontWeight.Bold else FontWeight.Medium,
              color = QuizZonePalette.TextPrimary,
              modifier = Modifier.weight(1f)
            )
            if (isQuestionAnswered && isCorrectOpt) {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Correct Answer",
                tint = QuizZonePalette.Emerald,
                modifier = Modifier.size(18.dp)
              )
            } else if (isQuestionAnswered && isSelected) {
              Icon(
                imageVector = Icons.Default.Cancel,
                contentDescription = "Incorrect Choice",
                tint = QuizZonePalette.Rose,
                modifier = Modifier.size(18.dp)
              )
            }
          }
        }
      }

      // Immediate feedback panel after each answer
      if (isQuestionAnswered) {
        val correctLetter = OPTION_LABELS.getOrElse(question.correctIndex) { "" }
        val correctText = question.options.getOrElse(question.correctIndex) { "" }
        val fbBg = if (isChosenCorrect) QuizZonePalette.EmeraldSoft else QuizZonePalette.RoseSoft
        val fbAccent = if (isChosenCorrect) QuizZonePalette.Emerald else QuizZonePalette.Rose
        Surface(
          shape = RoundedCornerShape(14.dp),
          color = fbBg,
          border = BorderStroke(1.5.dp, fbAccent.copy(alpha = 0.45f)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_zone_answer_feedback")
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Icon(
                imageVector = if (isChosenCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                contentDescription = if (isChosenCorrect) "Correct Answer" else "Incorrect Answer",
                tint = fbAccent,
                modifier = Modifier.size(19.dp)
              )
              Text(
                text = if (isChosenCorrect) "Correct Answer" else "Incorrect",
                fontSize = 14.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = fbAccent,
                modifier = Modifier.testTag("quiz_zone_feedback_title")
              )
            }
            if (!isChosenCorrect) {
              Text(
                text = "Correct Answer: $correctLetter. $correctText",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = QuizZonePalette.TextPrimary,
                modifier = Modifier.testTag("quiz_zone_feedback_correct_answer")
              )
              Text(
                text = "Explanation: ${question.explanation}",
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = QuizZonePalette.TextPrimary,
                modifier = Modifier.testTag("quiz_zone_feedback_explanation")
              )
            }
          }
        }
      }
    }

    // Bottom Action Bar: Previous | Next | Submit Quiz
    Surface(
      color = QuizZonePalette.CardSurface,
      shadowElevation = 8.dp,
      border = BorderStroke(1.dp, QuizZonePalette.Border)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 14.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        OutlinedButton(
          onClick = onPrevious,
          enabled = uiState.currentIndex > 0,
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("quiz_zone_prev_button")
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Question", modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(4.dp))
          Text("Prev", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
        }

        OutlinedButton(
          onClick = onNext,
          enabled = uiState.currentIndex + 1 < total,
          shape = RoundedCornerShape(12.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("quiz_zone_next_button")
        ) {
          Text("Next", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
          Spacer(Modifier.width(4.dp))
          Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Question", modifier = Modifier.size(16.dp))
        }

        Button(
          onClick = onRequestSubmit,
          shape = RoundedCornerShape(12.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = if (uiState.currentIndex + 1 >= total) QuizZonePalette.Emerald else QuizZonePalette.Purple
          ),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .testTag("quiz_zone_submit_button")
        ) {
          Text("Submit Quiz", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
        }
      }
    }
  }

  if (uiState.showSubmitConfirmDialog) {
    AlertDialog(
      onDismissRequest = onDismissSubmit,
      containerColor = QuizZonePalette.CardSurface,
      title = {
        Text(
          text = "Confirm Quiz Submission",
          fontWeight = FontWeight.Bold,
          color = QuizZonePalette.TextPrimary,
          modifier = Modifier.testTag("quiz_zone_submit_dialog")
        )
      },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "You have answered ${uiState.answeredCount} out of $total questions.",
            color = QuizZonePalette.TextPrimary,
            fontSize = 14.sp
          )
          if (uiState.unansweredCount > 0) {
            Text(
              text = "${uiState.unansweredCount} question${if (uiState.unansweredCount == 1) " is" else "s are"} unanswered. Unanswered questions count as 0 points.",
              color = QuizZonePalette.Amber,
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium
            )
          } else {
            Text(
              text = "All questions answered! Ready to grade your quiz and view detailed solutions?",
              color = QuizZonePalette.Emerald,
              fontSize = 13.sp,
              fontWeight = FontWeight.Medium
            )
          }
        }
      },
      confirmButton = {
        Button(
          onClick = onConfirmSubmit,
          colors = ButtonDefaults.buttonColors(containerColor = QuizZonePalette.Blue),
          modifier = Modifier.testTag("quiz_zone_confirm_submit_button")
        ) {
          Text("Confirm Submit", fontWeight = FontWeight.Bold)
        }
      },
      dismissButton = {
        TextButton(
          onClick = onDismissSubmit,
          modifier = Modifier.testTag("quiz_zone_cancel_submit_button")
        ) {
          Text("Keep Reviewing", fontWeight = FontWeight.Bold)
        }
      }
    )
  }
}

@Composable
internal fun QuizZoneResultContent(
  result: QuizZoneResultRecord,
  reviewFilter: QuizReviewFilter,
  onSelectReviewFilter: (QuizReviewFilter) -> Unit,
  onRetakeQuiz: () -> Unit,
  onBackToCategories: () -> Unit,
  modifier: Modifier = Modifier
) {
  val filteredReviews = remember(result, reviewFilter) {
    when (reviewFilter) {
      QuizReviewFilter.ALL -> result.reviews
      QuizReviewFilter.INCORRECT -> result.reviews.filter { !it.isCorrect && !it.isSkipped }
      QuizReviewFilter.SKIPPED -> result.reviews.filter { it.isSkipped }
      QuizReviewFilter.CORRECT -> result.reviews.filter { it.isCorrect }
    }
  }

  val scoreAccent = when {
    result.percentage >= 75 -> QuizZonePalette.Emerald
    result.percentage >= 50 -> QuizZonePalette.Blue
    else -> QuizZonePalette.Rose
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .background(QuizZonePalette.Background)
      .testTag("quiz_zone_result_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item(key = "result_summary") {
      Card(
        modifier = Modifier
          .fillMaxWidth()
          .testTag("quiz_zone_result_card"),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = QuizZonePalette.CardSurface),
        border = BorderStroke(1.dp, QuizZonePalette.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 3.dp)
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Box(
              modifier = Modifier
                .size(56.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(listOf(QuizZonePalette.Blue, QuizZonePalette.Purple))),
              contentAlignment = Alignment.Center
            ) {
              Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color.White, modifier = Modifier.size(30.dp))
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${result.categoryName} Results",
                fontSize = 17.sp,
                fontWeight = FontWeight.ExtraBold,
                color = QuizZonePalette.TextPrimary
              )
              Text(
                text = "${result.topicFilter} • ${result.difficultyFilterLabel} • Time ${formatSeconds(result.timeTakenSeconds)}",
                fontSize = 12.sp,
                color = QuizZonePalette.TextSecondary
              )
            }
            Text(
              text = "${result.percentage}%",
              fontSize = 24.sp,
              fontWeight = FontWeight.ExtraBold,
              color = scoreAccent,
              modifier = Modifier.testTag("quiz_zone_result_percentage")
            )
          }

          if (result.timedOut) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = QuizZonePalette.AmberSoft,
              border = BorderStroke(1.dp, QuizZonePalette.Amber.copy(alpha = 0.4f))
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
              ) {
                Icon(Icons.Default.Timer, contentDescription = "Timed out", tint = QuizZonePalette.Amber, modifier = Modifier.size(16.dp))
                Text(
                  text = "Time expired — quiz was submitted automatically once.",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = QuizZonePalette.Amber
                )
              }
            }
          }

          Surface(shape = RoundedCornerShape(12.dp), color = scoreAccent.copy(alpha = 0.08f)) {
            Text(
              text = result.performanceFeedback,
              fontSize = 13.sp,
              fontWeight = FontWeight.SemiBold,
              color = scoreAccent,
              modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .testTag("quiz_zone_result_feedback")
            )
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiniStatPill("Total", "${result.totalQuestions}", QuizZonePalette.PurpleSoft, QuizZonePalette.Purple, Modifier.weight(1f))
            MiniStatPill("Correct", "${result.correctAnswers}", QuizZonePalette.EmeraldSoft, QuizZonePalette.Emerald, Modifier.weight(1f))
            MiniStatPill("Wrong", "${result.incorrectAnswers}", QuizZonePalette.RoseSoft, QuizZonePalette.Rose, Modifier.weight(1f))
            MiniStatPill("Score", "${result.score}/${result.totalQuestions}", QuizZonePalette.BlueSoft, QuizZonePalette.Blue, Modifier.weight(1f))
          }
          if (result.unansweredCount > 0) {
            Text(
              text = "Unanswered / Skipped: ${result.unansweredCount}",
              fontSize = 12.sp,
              fontWeight = FontWeight.SemiBold,
              color = QuizZonePalette.Amber,
              modifier = Modifier.testTag("quiz_zone_result_skipped_note")
            )
          }

          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Button(
              onClick = onRetakeQuiz,
              shape = RoundedCornerShape(12.dp),
              colors = ButtonDefaults.buttonColors(containerColor = QuizZonePalette.Blue),
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .testTag("quiz_zone_retake_button")
            ) {
              Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Retake Quiz", fontWeight = FontWeight.Bold, maxLines = 1, softWrap = false)
            }

            OutlinedButton(
              onClick = onBackToCategories,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .testTag("quiz_zone_done_button")
            ) {
              Text("All Categories", fontWeight = FontWeight.Bold, color = QuizZonePalette.TextPrimary, maxLines = 1, softWrap = false)
            }
          }
        }
      }
    }

    item(key = "review_header") {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Detailed Question Review & Solutions",
          fontSize = 16.sp,
          fontWeight = FontWeight.ExtraBold,
          color = QuizZonePalette.TextPrimary
        )
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          QuizReviewFilter.entries.forEach { filter ->
            val count = when (filter) {
              QuizReviewFilter.ALL -> result.reviews.size
              QuizReviewFilter.INCORRECT -> result.incorrectAnswers
              QuizReviewFilter.SKIPPED -> result.unansweredCount
              QuizReviewFilter.CORRECT -> result.correctAnswers
            }
            val selected = reviewFilter == filter
            FilterChip(
              selected = selected,
              onClick = { onSelectReviewFilter(filter) },
              label = { Text("${filter.label} ($count)", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = QuizZonePalette.PurpleSoft,
                selectedLabelColor = QuizZonePalette.Purple
              ),
              modifier = Modifier.testTag("quiz_zone_review_filter_${filter.name.lowercase()}")
            )
          }
        }
      }
    }

    if (filteredReviews.isEmpty()) {
      item(key = "review_empty_filter") {
        Card(
          modifier = Modifier.fillMaxWidth().testTag("quiz_zone_review_empty"),
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = QuizZonePalette.SoftSurface),
          border = BorderStroke(1.dp, QuizZonePalette.Border)
        ) {
          Text(
            text = "No questions in the \"${reviewFilter.label}\" filter.",
            fontSize = 13.sp,
            color = QuizZonePalette.TextSecondary,
            modifier = Modifier.padding(16.dp)
          )
        }
      }
    } else {
      items(filteredReviews, key = { it.questionId + "_" + it.questionNumber }) { review ->
        ReviewSolutionCard(review = review)
      }
    }
  }
}

@Composable
private fun ReviewSolutionCard(review: QuizZoneAnswerReview) {
  val statusColor = when {
    review.isCorrect -> QuizZonePalette.Emerald
    review.isSkipped -> QuizZonePalette.Amber
    else -> QuizZonePalette.Rose
  }
  val statusLabel = when {
    review.isCorrect -> "Correct"
    review.isSkipped -> "Skipped"
    else -> "Incorrect"
  }

  Card(
    modifier = Modifier
      .fillMaxWidth()
      .testTag("quiz_zone_review_card_${review.questionNumber}"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = QuizZonePalette.CardSurface),
    border = BorderStroke(1.dp, QuizZonePalette.Border)
  ) {
    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Q${review.questionNumber} • ${review.topic} (${review.difficultyLabel})",
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Bold,
          color = QuizZonePalette.TextSecondary,
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f).padding(end = 8.dp)
        )
        Surface(shape = RoundedCornerShape(20.dp), color = statusColor.copy(alpha = 0.12f)) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
          ) {
            Icon(
              imageVector = when {
                review.isCorrect -> Icons.Default.CheckCircle
                review.isSkipped -> Icons.Default.RemoveCircleOutline
                else -> Icons.Default.Cancel
              },
              contentDescription = statusLabel,
              tint = statusColor,
              modifier = Modifier.size(14.dp)
            )
            Text(statusLabel, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = statusColor, maxLines = 1)
          }
        }
      }

      Text(review.questionText, fontSize = 14.5.sp, fontWeight = FontWeight.Bold, color = QuizZonePalette.TextPrimary)

      if (!review.codeSnippet.isNullOrBlank()) {
        Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFF0F172A), modifier = Modifier.fillMaxWidth()) {
          Text(
            text = review.codeSnippet,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.5.sp,
            color = Color(0xFFE2E8F0),
            modifier = Modifier.padding(10.dp)
          )
        }
      }

      review.options.forEachIndexed { idx, optText ->
        val isCorrectOpt = idx == review.correctIndex
        val isChosenWrong = idx == review.selectedIndex && !isCorrectOpt
        val bg = when {
          isCorrectOpt -> QuizZonePalette.EmeraldSoft
          isChosenWrong -> QuizZonePalette.RoseSoft
          else -> QuizZonePalette.SoftSurface
        }
        val border = when {
          isCorrectOpt -> QuizZonePalette.Emerald.copy(alpha = 0.5f)
          isChosenWrong -> QuizZonePalette.Rose.copy(alpha = 0.5f)
          else -> QuizZonePalette.Border
        }
        val tagText = when {
          isCorrectOpt && idx == review.selectedIndex -> "Your Correct Answer"
          isCorrectOpt -> "Correct Answer"
          isChosenWrong -> "Your Choice"
          else -> null
        }

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = bg,
          border = BorderStroke(1.dp, border),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(
              text = "${OPTION_LABELS.getOrElse(idx) { "" }}.",
              fontWeight = FontWeight.ExtraBold,
              fontSize = 12.5.sp,
              color = QuizZonePalette.TextPrimary
            )
            Text(
              text = optText,
              fontSize = 12.5.sp,
              color = QuizZonePalette.TextPrimary,
              modifier = Modifier.weight(1f)
            )
            if (tagText != null) {
              Text(
                text = tagText,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (isCorrectOpt) QuizZonePalette.Emerald else QuizZonePalette.Rose
              )
            }
          }
        }
      }

      Surface(
        shape = RoundedCornerShape(12.dp),
        color = QuizZonePalette.BlueSoft,
        border = BorderStroke(1.dp, QuizZonePalette.Blue.copy(alpha = 0.25f)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(10.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.Top
        ) {
          Icon(Icons.Default.Info, contentDescription = "Solution Explanation", tint = QuizZonePalette.Blue, modifier = Modifier.size(16.dp))
          Text(
            text = review.explanation,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            color = QuizZonePalette.TextPrimary,
            modifier = Modifier.weight(1f)
          )
        }
      }
    }
  }
}

@Composable
internal fun QuizZoneSimpleQuestionContent(
  uiState: QuizZoneUiState,
  onSelectOption: (Int) -> Unit,
  onNextQuestion: () -> Unit,
  modifier: Modifier = Modifier
) {
  val question = uiState.currentQuestion ?: return
  val total = uiState.activeQuestions.size
  val chosenOption = uiState.selectedAnswers[question.id]
  val isAnswered = chosenOption != null
  val isChosenCorrect = chosenOption == question.correctIndex
  val isLastQuestion = uiState.currentIndex + 1 >= total

  Column(
    modifier = modifier
      .fillMaxSize()
      .background(QuizZonePalette.Background)
  ) {
    Column(
      modifier = Modifier
        .weight(1f)
        .verticalScroll(rememberScrollState())
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      Text(
        text = "Question ${uiState.currentIndex + 1} of $total",
        fontSize = 15.sp,
        fontWeight = FontWeight.ExtraBold,
        color = QuizZonePalette.TextPrimary,
        modifier = Modifier.testTag("quiz_zone_question_number")
      )

      LinearProgressIndicator(
        progress = { ((uiState.currentIndex + 1).toFloat() / total.coerceAtLeast(1)).coerceIn(0f, 1f) },
        color = QuizZonePalette.Blue,
        trackColor = QuizZonePalette.SoftSurface,
        modifier = Modifier
          .fillMaxWidth()
          .height(6.dp)
          .clip(RoundedCornerShape(3.dp))
      )

      Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = QuizZonePalette.CardSurface),
        border = BorderStroke(1.dp, QuizZonePalette.Border),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
      ) {
        Column(
          modifier = Modifier.padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Text(
            text = question.questionText,
            fontSize = 16.5.sp,
            lineHeight = 24.sp,
            fontWeight = FontWeight.Bold,
            color = QuizZonePalette.TextPrimary,
            modifier = Modifier.testTag("quiz_zone_question_text")
          )

          if (!question.codeSnippet.isNullOrBlank()) {
            Surface(
              shape = RoundedCornerShape(12.dp),
              color = Color(0xFF0F172A),
              modifier = Modifier.fillMaxWidth()
            ) {
              Text(
                text = question.codeSnippet,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.5.sp,
                lineHeight = 19.sp,
                color = Color(0xFFE2E8F0),
                modifier = Modifier
                  .horizontalScroll(rememberScrollState())
                  .padding(12.dp)
              )
            }
          }
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        question.options.forEachIndexed { idx, optText ->
          val isSelected = chosenOption == idx
          val isCorrectOpt = idx == question.correctIndex
          val optBg = when {
            isAnswered && isCorrectOpt -> QuizZonePalette.EmeraldSoft
            isAnswered && isSelected && !isCorrectOpt -> QuizZonePalette.RoseSoft
            else -> QuizZonePalette.CardSurface
          }
          val optBorder = when {
            isAnswered && isCorrectOpt -> QuizZonePalette.Emerald
            isAnswered && isSelected && !isCorrectOpt -> QuizZonePalette.Rose
            else -> QuizZonePalette.Border
          }
          val badgeBg = when {
            isAnswered && isCorrectOpt -> QuizZonePalette.Emerald
            isAnswered && isSelected && !isCorrectOpt -> QuizZonePalette.Rose
            else -> QuizZonePalette.SoftSurface
          }
          val badgeFg = if (isAnswered && (isCorrectOpt || isSelected)) Color.White else QuizZonePalette.TextPrimary

          Surface(
            shape = RoundedCornerShape(14.dp),
            color = optBg,
            border = BorderStroke(
              width = if (isAnswered && (isCorrectOpt || isSelected)) 2.dp else 1.dp,
              color = optBorder
            ),
            modifier = Modifier
              .fillMaxWidth()
              .defaultMinSize(minHeight = 54.dp)
              .clip(RoundedCornerShape(14.dp))
              .clickable(enabled = !isAnswered) { onSelectOption(idx) }
              .testTag("quiz_zone_option_$idx")
          ) {
            Row(
              modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              Box(
                modifier = Modifier
                  .size(32.dp)
                  .clip(CircleShape)
                  .background(badgeBg),
                contentAlignment = Alignment.Center
              ) {
                Text(
                  text = OPTION_LABELS.getOrElse(idx) { "${idx + 1}" },
                  fontSize = 13.5.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = badgeFg
                )
              }
              Text(
                text = optText,
                fontSize = 14.5.sp,
                lineHeight = 20.sp,
                fontWeight = if (isAnswered && (isCorrectOpt || isSelected)) FontWeight.Bold else FontWeight.Medium,
                color = QuizZonePalette.TextPrimary,
                modifier = Modifier.weight(1f)
              )
              if (isAnswered && isCorrectOpt) {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = "Correct answer",
                  tint = QuizZonePalette.Emerald,
                  modifier = Modifier.size(20.dp)
                )
              } else if (isAnswered && isSelected) {
                Icon(
                  imageVector = Icons.Default.Cancel,
                  contentDescription = "Wrong answer",
                  tint = QuizZonePalette.Rose,
                  modifier = Modifier.size(20.dp)
                )
              }
            }
          }
        }
      }

      if (isAnswered) {
        val correctLetter = OPTION_LABELS.getOrElse(question.correctIndex) { "" }
        val correctText = question.options.getOrElse(question.correctIndex) { "" }
        val fbBg = if (isChosenCorrect) QuizZonePalette.EmeraldSoft else QuizZonePalette.RoseSoft
        val fbAccent = if (isChosenCorrect) QuizZonePalette.Emerald else QuizZonePalette.Rose

        Surface(
          shape = RoundedCornerShape(16.dp),
          color = fbBg,
          border = BorderStroke(1.5.dp, fbAccent.copy(alpha = 0.5f)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_zone_answer_feedback")
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Icon(
                imageVector = if (isChosenCorrect) Icons.Default.CheckCircle else Icons.Default.Cancel,
                contentDescription = if (isChosenCorrect) "Correct" else "Wrong",
                tint = fbAccent,
                modifier = Modifier.size(22.dp)
              )
              Text(
                text = if (isChosenCorrect) "Correct!" else "Wrong!",
                fontSize = 16.sp,
                fontWeight = FontWeight.ExtraBold,
                color = fbAccent,
                modifier = Modifier.testTag("quiz_zone_feedback_title")
              )
            }

            if (!isChosenCorrect) {
              Text(
                text = "Correct Answer: $correctLetter. $correctText",
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = QuizZonePalette.TextPrimary,
                modifier = Modifier.testTag("quiz_zone_feedback_correct_answer")
              )
            }

            if (question.explanation.isNotBlank()) {
              Text(
                text = "Explanation: ${question.explanation}",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = QuizZonePalette.TextPrimary,
                modifier = Modifier.testTag("quiz_zone_feedback_explanation")
              )
            }
          }
        }
      }
    }

    Surface(
      color = QuizZonePalette.CardSurface,
      shadowElevation = 8.dp,
      border = BorderStroke(1.dp, QuizZonePalette.Border)
    ) {
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 16.dp, vertical = 12.dp)
      ) {
        Button(
          onClick = onNextQuestion,
          enabled = isAnswered,
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(
            containerColor = QuizZonePalette.Blue
          ),
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .testTag("quiz_zone_next_button")
        ) {
          Text(
            text = if (isLastQuestion) "Finish Quiz" else "Next Question",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold
          )
          Spacer(Modifier.width(6.dp))
          Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
            contentDescription = null,
            modifier = Modifier.size(18.dp)
          )
        }
      }
    }
  }
}

@Composable
internal fun QuizZoneSimpleResultContent(
  result: QuizZoneResultRecord,
  onRestart: () -> Unit,
  onBackToCategories: () -> Unit,
  modifier: Modifier = Modifier
) {
  Box(
    modifier = modifier
      .fillMaxSize()
      .background(QuizZonePalette.Background)
      .padding(20.dp),
    contentAlignment = Alignment.Center
  ) {
    Card(
      shape = RoundedCornerShape(22.dp),
      colors = CardDefaults.cardColors(containerColor = QuizZonePalette.CardSurface),
      border = BorderStroke(1.dp, QuizZonePalette.Border),
      elevation = CardDefaults.cardElevation(defaultElevation = 3.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("quiz_zone_result_card")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        Box(
          modifier = Modifier
            .size(64.dp)
            .clip(CircleShape)
            .background(QuizZonePalette.EmeraldSoft),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = "Quiz completed",
            tint = QuizZonePalette.Emerald,
            modifier = Modifier.size(34.dp)
          )
        }

        Text(
          text = "Completed!",
          fontSize = 22.sp,
          fontWeight = FontWeight.ExtraBold,
          color = QuizZonePalette.TextPrimary
        )

        Text(
          text = result.categoryName,
          fontSize = 14.sp,
          fontWeight = FontWeight.Medium,
          color = QuizZonePalette.TextSecondary
        )

        Text(
          text = "${result.correctAnswers} / ${result.totalQuestions}",
          fontSize = 36.sp,
          fontWeight = FontWeight.ExtraBold,
          color = QuizZonePalette.Blue,
          modifier = Modifier.testTag("quiz_zone_result_percentage")
        )

        Spacer(Modifier.height(4.dp))

        Button(
          onClick = onRestart,
          shape = RoundedCornerShape(14.dp),
          colors = ButtonDefaults.buttonColors(containerColor = QuizZonePalette.Blue),
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .testTag("quiz_zone_retake_button")
        ) {
          Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(8.dp))
          Text("Try Again", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
          onClick = onBackToCategories,
          shape = RoundedCornerShape(14.dp),
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 52.dp)
            .testTag("quiz_zone_back_categories_button")
        ) {
          Text(
            text = "Choose Category",
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            color = QuizZonePalette.TextPrimary
          )
        }
      }
    }
  }
}

