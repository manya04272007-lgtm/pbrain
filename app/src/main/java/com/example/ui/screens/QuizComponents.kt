package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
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
import com.example.data.quizdb.QuizAnswerEvaluation
import com.example.data.quizdb.QuizFormat
import com.example.data.quizdb.QuizOptionEntity
import com.example.data.quizdb.QuizQuestionWithOptions
import com.example.ui.theme.PbrainAmberAccent
import com.example.ui.theme.PbrainEmeraldTertiary
import com.example.ui.theme.PbrainIndigoPrimary
import com.example.ui.theme.PbrainRoseAccent

@Composable
internal fun QuizQuestionHeaderCard(
  item: QuizQuestionWithOptions,
  onDeleteCustom: () -> Unit
) {
  val q = item.question
  val (formatBg, formatFg) = when (q.format) {
    QuizFormat.MULTIPLE_CHOICE -> Color(0xFFEBF3FE) to Color(0xFF1D4ED8)
    QuizFormat.FILL_IN_THE_BLANK -> Color(0xFFFEF3C7) to Color(0xFFB45309)
    QuizFormat.CODE_DEBUGGING -> Color(0xFFFCE7F3) to Color(0xFFBE185D)
  }

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("question_card")
  ) {
    Column(modifier = Modifier.padding(18.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Surface(shape = RoundedCornerShape(6.dp), color = formatFg.copy(alpha = 0.16f)) {
            Text(
              text = q.format.label,
              style = MaterialTheme.typography.labelSmall,
              color = formatFg,
              fontWeight = FontWeight.Bold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
          Surface(shape = RoundedCornerShape(6.dp), color = MaterialTheme.colorScheme.surfaceVariant) {
            Text(
              text = q.topic,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
          Surface(shape = RoundedCornerShape(6.dp), color = PbrainIndigoPrimary.copy(alpha = 0.14f)) {
            Text(
              text = q.difficulty,
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Medium,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
        }
        if (q.isUserCreated) {
          IconButton(
            onClick = onDeleteCustom,
            modifier = Modifier
              .size(48.dp)
              .testTag("delete_question_button")
          ) {
            Icon(
              imageVector = Icons.Default.DeleteOutline,
              contentDescription = "Delete Custom Question",
              tint = PbrainRoseAccent,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }
      Spacer(modifier = Modifier.height(10.dp))
      Text(
        text = q.prompt,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
      )
    }
  }
}

@Composable
internal fun FillInBlankInputSection(
  value: String,
  isSubmitted: Boolean,
  evaluation: QuizAnswerEvaluation?,
  onValueChange: (String) -> Unit
) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Text(
      text = "Type your answer for the blank:",
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSurfaceVariant
    )
    OutlinedTextField(
      value = value,
      onValueChange = onValueChange,
      enabled = !isSubmitted,
      singleLine = true,
      placeholder = { Text("Enter keyword, operator, or function name...") },
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = MaterialTheme.colorScheme.surface,
        unfocusedContainerColor = MaterialTheme.colorScheme.surface,
        disabledContainerColor = MaterialTheme.colorScheme.surfaceVariant
      ),
      shape = RoundedCornerShape(14.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("fill_blank_answer_input")
    )
    if (isSubmitted && evaluation != null) {
      val bgColor = if (evaluation.isCorrect) PbrainEmeraldTertiary.copy(alpha = 0.14f) else PbrainRoseAccent.copy(alpha = 0.14f)
      val fgColor = if (evaluation.isCorrect) PbrainEmeraldTertiary else PbrainRoseAccent
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        modifier = Modifier
          .fillMaxWidth()
          .border(1.dp, fgColor, RoundedCornerShape(12.dp))
          .testTag("fill_blank_feedback_card")
      ) {
        Row(
          modifier = Modifier.padding(14.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          Icon(
            imageVector = if (evaluation.isCorrect) Icons.Default.CheckCircle else Icons.Default.Close,
            contentDescription = null,
            tint = fgColor,
            modifier = Modifier.size(20.dp)
          )
          Spacer(modifier = Modifier.width(10.dp))
          Column {
            Text(
              text = if (evaluation.isCorrect) "Correct Answer!" else "Incorrect",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = fgColor
            )
            Text(
              text = "Expected Answer: ${evaluation.expectedAnswer}",
              style = MaterialTheme.typography.bodyMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onSurface
            )
          }
        }
      }
    }
  }
}

@Composable
internal fun QuizOptionCard(
  index: Int,
  option: QuizOptionEntity,
  isSelected: Boolean,
  isSubmitted: Boolean,
  onSelect: () -> Unit
) {
  val isCorrect = option.isCorrect
  val backgroundColor = when {
    isSubmitted && isCorrect -> PbrainEmeraldTertiary.copy(alpha = 0.15f)
    isSubmitted && isSelected && !isCorrect -> PbrainRoseAccent.copy(alpha = 0.15f)
    isSelected -> MaterialTheme.colorScheme.primaryContainer
    else -> MaterialTheme.colorScheme.surface
  }
  val borderColor = when {
    isSubmitted && isCorrect -> PbrainEmeraldTertiary
    isSubmitted && isSelected && !isCorrect -> PbrainRoseAccent
    isSelected -> MaterialTheme.colorScheme.primary
    else -> MaterialTheme.colorScheme.outlineVariant
  }

  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = backgroundColor),
    modifier = Modifier
      .fillMaxWidth()
      .border(1.dp, borderColor, RoundedCornerShape(14.dp))
      .clickable(enabled = !isSubmitted) { onSelect() }
      .testTag("quiz_option_$index")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 12.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      RadioButton(
        selected = isSelected,
        onClick = { if (!isSubmitted) onSelect() },
        enabled = !isSubmitted,
        colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary)
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = option.optionText,
        style = MaterialTheme.typography.bodyMedium,
        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
        color = MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.weight(1f)
      )
      if (isSubmitted && isCorrect) {
        Icon(
          imageVector = Icons.Default.CheckCircle,
          contentDescription = "Correct",
          tint = PbrainEmeraldTertiary,
          modifier = Modifier.size(20.dp)
        )
      } else if (isSubmitted && isSelected && !isCorrect) {
        Icon(
          imageVector = Icons.Default.Close,
          contentDescription = "Incorrect",
          tint = PbrainRoseAccent,
          modifier = Modifier.size(20.dp)
        )
      }
    }
  }
}

@Composable
internal fun QuizResultView(
  score: Int,
  total: Int,
  onRetake: () -> Unit,
  onGoBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(24.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("quiz_result_card")
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
      ) {
        Box(
          modifier = Modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(PbrainAmberAccent.copy(alpha = 0.2f)),
          contentAlignment = Alignment.Center
        ) {
          Icon(
            imageVector = Icons.Default.EmojiEvents,
            contentDescription = null,
            tint = PbrainAmberAccent,
            modifier = Modifier.size(42.dp)
          )
        }
        Spacer(modifier = Modifier.height(16.dp))
        Text(
          text = "Quiz Completed!",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(8.dp))
        val percentage = ((score.toFloat() / total.coerceAtLeast(1).toFloat()) * 100f).toInt()
        Text(
          text = "Your Score: $score / $total ($percentage%)",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.SemiBold,
          color = if (percentage >= 70) PbrainEmeraldTertiary else PbrainAmberAccent
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
          text = if (percentage >= 80) {
            "Outstanding performance! You're building sharp programming logic."
          } else {
            "Good effort! Review the topic notes and try again to boost your score."
          },
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(24.dp))
        Button(
          onClick = onRetake,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("retake_quiz_button"),
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
        ) {
          Text("Retake Quiz")
        }
        Spacer(modifier = Modifier.height(10.dp))
        OutlinedButton(
          onClick = onGoBack,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("quiz_go_back_button")
        ) {
          Text("Go Back")
        }
      }
    }
  }
}

@Composable
internal fun EmptyQuizFilterCard(
  onShowAllFormats: () -> Unit,
  onAddQuestion: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier.padding(24.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Text(
        text = "No questions match this filter",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.onSurface
      )
      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = "Reset the format filter or add a new question to the Room database.",
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant
      )
      Spacer(modifier = Modifier.height(16.dp))
      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedButton(onClick = onShowAllFormats) { Text("All Formats") }
        Button(onClick = onAddQuestion) { Text("Add Question") }
      }
    }
  }
}
