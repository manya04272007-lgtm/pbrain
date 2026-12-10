package com.example.ui.screens.interview

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.model.AptitudePracticeQuestion
import com.example.model.InterviewDifficulty
import com.example.model.InterviewEvaluationResult
import com.example.model.InterviewPrepQuestion

@Composable
fun InterviewStructuredQuestionCard(
  question: InterviewPrepQuestion,
  draftAnswer: String,
  evaluation: InterviewEvaluationResult?,
  isEvaluating: Boolean,
  isModelAnswerRevealed: Boolean,
  isRecordingThisQuestion: Boolean,
  isTranscribing: Boolean,
  onDraftChange: (String) -> Unit,
  onEvaluateLocal: () -> Unit,
  onEvaluateWithAi: () -> Unit,
  onToggleRevealAnswer: () -> Unit,
  onStartVoice: () -> Unit,
  onStopVoice: () -> Unit
) {
  val context = LocalContext.current
  var micDenied by remember { mutableStateOf(false) }
  val micPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      micDenied = false
      onStartVoice()
    } else {
      micDenied = true
    }
  }

  val diffColor = when (question.difficulty) {
    InterviewDifficulty.BEGINNER -> Color(0xFF059669)
    InterviewDifficulty.INTERMEDIATE -> Color(0xFF2563EB)
    InterviewDifficulty.ADVANCED -> Color(0xFF7C3AED)
  }

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("interview_q_card_${question.id}")
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color(0xFFF1F5F9)
        ) {
          Text(
            text = question.topic,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF334155),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = diffColor.copy(alpha = 0.12f)
        ) {
          Text(
            text = question.difficulty.label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = diffColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      Text(
        text = question.question,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A)
      )

      OutlinedTextField(
        value = draftAnswer,
        onValueChange = onDraftChange,
        label = { Text("Practice your answer (type or use mic)") },
        minLines = 2,
        maxLines = 5,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("interview_answer_input_${question.id}")
      )

      if (micDenied) {
        Text(
          text = "Microphone permission denied. Type your answer above or enable Audio in system settings.",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFFB91C1C)
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Button(
          onClick = onEvaluateLocal,
          enabled = draftAnswer.isNotBlank() && !isEvaluating,
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
          modifier = Modifier.testTag("interview_check_btn_${question.id}")
        ) {
          Text("Check Answer", fontSize = 12.sp)
        }

        OutlinedButton(
          onClick = onEvaluateWithAi,
          enabled = draftAnswer.isNotBlank() && !isEvaluating
        ) {
          if (isEvaluating) {
            CircularProgressIndicator(modifier = Modifier.size(14.dp), strokeWidth = 2.dp)
          } else {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
          }
          Spacer(modifier = Modifier.width(4.dp))
          Text("AI Coach", fontSize = 12.sp)
        }

        OutlinedButton(
          onClick = {
            if (isRecordingThisQuestion) {
              onStopVoice()
            } else {
              val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
              ) == PackageManager.PERMISSION_GRANTED
              if (granted) onStartVoice() else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            }
          },
          enabled = !isTranscribing,
          modifier = Modifier.testTag("interview_voice_btn_${question.id}")
        ) {
          Icon(
            imageVector = if (isRecordingThisQuestion) Icons.Default.Stop else Icons.Default.Mic,
            contentDescription = if (isRecordingThisQuestion) "Stop Voice" else "Voice Practice",
            tint = if (isRecordingThisQuestion) Color(0xFFDC2626) else Color(0xFF4F46E5),
            modifier = Modifier.size(16.dp)
          )
        }
      }

      if (isTranscribing) {
        Text(
          text = "Transcribing your voice response...",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFF4F46E5)
        )
      }

      if (evaluation != null) {
        EvaluationFeedbackCard(evaluation = evaluation)
      }

      Text(
        text = if (isModelAnswerRevealed) "Hide Model Answer & Explanation" else "View Correct Model Answer & Key Takeaway",
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF4F46E5),
        modifier = Modifier
          .clickable { onToggleRevealAnswer() }
          .padding(vertical = 4.dp)
          .testTag("interview_reveal_answer_${question.id}")
      )

      AnimatedVisibility(visible = isModelAnswerRevealed) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = question.modelAnswer,
              style = MaterialTheme.typography.bodyMedium,
              color = Color(0xFF1E293B),
              modifier = Modifier.padding(12.dp)
            )
          }
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFFEF9C3),
            modifier = Modifier.fillMaxWidth()
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              verticalAlignment = Alignment.CenterVertically
            ) {
              Icon(
                Icons.Default.Lightbulb,
                contentDescription = null,
                tint = Color(0xFFD97706),
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = "Key Takeaway: ${question.keyTakeaway}",
                style = MaterialTheme.typography.labelSmall,
                color = Color(0xFF78350F)
              )
            }
          }
        }
      }
    }
  }
}

@Composable
fun AptitudeQuestionPracticeCard(
  question: AptitudePracticeQuestion,
  selectedIndex: Int?,
  isSubmitted: Boolean,
  onSelectOption: (Int) -> Unit,
  onSubmit: () -> Unit,
  onRetry: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("aptitude_card_${question.id}")
  ) {
    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = question.topic,
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF059669)
        )
        Text(
          text = question.difficulty.label,
          fontSize = 11.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color(0xFF475569)
        )
      }

      Text(
        text = question.question,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A)
      )

      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        question.options.forEachIndexed { idx, opt ->
          val isChosen = selectedIndex == idx
          val isCorrectChoice = idx == question.correctIndex
          val bgColor = when {
            isSubmitted && isCorrectChoice -> Color(0xFFECFDF5)
            isSubmitted && isChosen && !isCorrectChoice -> Color(0xFFFEF2F2)
            isChosen -> Color(0xFFEFF6FF)
            else -> Color.White
          }
          val borderColor = when {
            isSubmitted && isCorrectChoice -> Color(0xFF059669)
            isSubmitted && isChosen && !isCorrectChoice -> Color(0xFFDC2626)
            isChosen -> Color(0xFF2563EB)
            else -> Color(0xFFE5E7EB)
          }

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = bgColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier
              .fillMaxWidth()
              .clickable(enabled = !isSubmitted) { onSelectOption(idx) }
              .testTag("aptitude_opt_${question.id}_$idx")
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.SpaceBetween
            ) {
              Text(
                text = opt,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = if (isChosen || (isSubmitted && isCorrectChoice)) FontWeight.SemiBold else FontWeight.Normal,
                color = Color(0xFF0F172A),
                modifier = Modifier.weight(1f)
              )
              if (isSubmitted && isCorrectChoice) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF059669), modifier = Modifier.size(18.dp))
              }
            }
          }
        }
      }

      Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        if (!isSubmitted) {
          Button(
            onClick = onSubmit,
            enabled = selectedIndex != null,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
            modifier = Modifier.testTag("aptitude_submit_${question.id}")
          ) {
            Text("Check Solution")
          }
        } else {
          OutlinedButton(onClick = onRetry) {
            Text("Try Again")
          }
        }
      }

      AnimatedVisibility(visible = isSubmitted) {
        val isCorrect = selectedIndex == question.correctIndex
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (isCorrect) Color(0xFFECFDF5) else Color(0xFFFFFBEB),
          border = BorderStroke(1.dp, if (isCorrect) Color(0xFF10B981) else Color(0xFFF59E0B)),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("aptitude_explanation_${question.id}")
        ) {
          Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            val safeOption = question.options.getOrNull(question.correctIndex) ?: "Unavailable"
            Text(
              text = if (isCorrect) "Correct Answer!" else "Correct Option: $safeOption",
              fontWeight = FontWeight.Bold,
              color = if (isCorrect) Color(0xFF065F46) else Color(0xFF92400E)
            )
            Text(
              text = question.explanation,
              style = MaterialTheme.typography.bodySmall,
              color = Color(0xFF1E293B)
            )
            Text(
              text = "Shortcut Tip: ${question.formulaTip}",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF4338CA)
            )
          }
        }
      }
    }
  }
}

@Composable
fun EvaluationFeedbackCard(
  evaluation: InterviewEvaluationResult,
  modifier: Modifier = Modifier
) {
  Surface(
    modifier = modifier
      .fillMaxWidth()
      .testTag("interview_evaluation_feedback"),
    shape = RoundedCornerShape(12.dp),
    color = Color(0xFFF8FAFC),
    border = BorderStroke(1.dp, Color(0xFFDCEAFE))
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = evaluation.verdict,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF1E3A8A),
          fontSize = 13.sp
        )
        Text(
          text = "Score: ${evaluation.scorePercent}/100",
          fontWeight = FontWeight.ExtraBold,
          color = if (evaluation.scorePercent >= 70) Color(0xFF059669) else Color(0xFFD97706),
          fontSize = 13.sp
        )
      }
      evaluation.strengths.forEach { s ->
        Text(
          text = "+ $s",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFF065F46)
        )
      }
      evaluation.improvements.forEach { imp ->
        Text(
          text = "-> $imp",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFF92400E)
        )
      }
      Spacer(modifier = Modifier.height(2.dp))
    }
  }
}
