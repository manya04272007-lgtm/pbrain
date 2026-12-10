package com.example.ui.screens.interview

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ai.GeminiErrorKind
import com.example.model.CompilerLanguage
import com.example.model.InterviewCodingChallenge
import com.example.model.InterviewDifficulty
import com.example.ui.components.CodeSyntaxVisualTransformation
import com.example.ui.components.PrismHighlightTheme
import com.example.ui.viewmodel.InterviewPrepUiState
import com.example.ui.viewmodel.InterviewPrepViewModel

@Composable
fun CodingInterviewSection(
  challenges: List<InterviewCodingChallenge>,
  uiState: InterviewPrepUiState,
  viewModel: InterviewPrepViewModel
) {
  if (challenges.isEmpty()) return
  val activeChallenge = challenges.firstOrNull { it.id == uiState.activeCodingId } ?: challenges.first()
  val codeText = viewModel.currentCodingCode(activeChallenge)
  val executionResult = uiState.codingOutputs[activeChallenge.id]
  val isPassed = uiState.codingPassedIds.contains(activeChallenge.id)
  val showHint = uiState.revealedCodingHints.contains(activeChallenge.id)
  val showSolution = uiState.revealedCodingSolutions.contains(activeChallenge.id)
  val supportedLangs = remember { listOf(CompilerLanguage.PYTHON, CompilerLanguage.CPP, CompilerLanguage.JAVA) }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      challenges.forEach { item ->
        val selected = item.id == activeChallenge.id
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = if (selected) Color(0xFF2563EB) else Color.White,
          border = BorderStroke(1.dp, if (selected) Color(0xFF2563EB) else Color(0xFFE5E7EB)),
          modifier = Modifier
            .clickable { viewModel.selectCodingChallenge(item.id) }
            .testTag("coding_select_${item.id}")
        ) {
          Text(
            text = item.title,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) Color.White else Color(0xFF1E293B),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
          )
        }
      }
    }

    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
      modifier = Modifier.fillMaxWidth().testTag("coding_challenge_card")
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "${activeChallenge.topic} • ${activeChallenge.difficulty.label}",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF2563EB)
          )
          if (isPassed) {
            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFECFDF5)) {
              Text(
                text = "Passed",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF059669),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          }
        }

        Text(
          text = activeChallenge.title,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A)
        )
        Text(
          text = activeChallenge.problemStatement,
          style = MaterialTheme.typography.bodyMedium,
          color = Color(0xFF334155)
        )
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC),
          border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(10.dp)) {
            Text("Sample Input: ${activeChallenge.sampleInput}", fontSize = 12.sp, fontFamily = FontFamily.Monospace)
            Text("Expected Output: ${activeChallenge.sampleOutput}", fontSize = 12.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold)
            Text("Constraints: ${activeChallenge.constraints}", fontSize = 11.sp, color = Color(0xFF64748B))
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          supportedLangs.forEach { lang ->
            val selected = uiState.selectedCodingLang == lang
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (selected) Color(0xFFEEF2FF) else Color.White,
              border = BorderStroke(1.dp, if (selected) Color(0xFF4F46E5) else Color(0xFFE5E7EB)),
              modifier = Modifier.clickable { viewModel.selectCodingLanguage(lang) }
            ) {
              Text(
                text = lang.displayName,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color(0xFF4338CA) else Color(0xFF475569),
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
              )
            }
          }
        }

        OutlinedTextField(
          value = codeText,
          onValueChange = { viewModel.updateCodingDraft(activeChallenge.id, it) },
          textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 13.sp, lineHeight = 19.sp),
          visualTransformation = remember(uiState.selectedCodingLang) {
            CodeSyntaxVisualTransformation(uiState.selectedCodingLang, PrismHighlightTheme.PRISM_LIGHT)
          },
          minLines = 6,
          maxLines = 14,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("interview_coding_editor")
        )

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = { viewModel.runCodingChallenge(activeChallenge) },
            enabled = !uiState.isCodingRunning,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
            modifier = Modifier.testTag("interview_coding_run_btn")
          ) {
            if (uiState.isCodingRunning) {
              CircularProgressIndicator(modifier = Modifier.size(15.dp), color = Color.White, strokeWidth = 2.dp)
            } else {
              Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (uiState.isCodingRunning) "Running..." else "Run & Evaluate")
          }

          OutlinedButton(onClick = { viewModel.toggleCodingHint(activeChallenge.id) }) {
            Text(if (showHint) "Hide Hint" else "Hint")
          }
          OutlinedButton(onClick = { viewModel.toggleCodingSolution(activeChallenge.id) }) {
            Text(if (showSolution) "Hide Explanation" else "Explanation")
          }
        }

        if (!uiState.codingCacheNotice.isNullOrBlank()) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFFFFBEB),
            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
            modifier = Modifier.fillMaxWidth().testTag("interview_coding_cache_notice")
          ) {
            Text(
              text = uiState.codingCacheNotice,
              color = Color(0xFF92400E),
              fontSize = 11.5.sp,
              modifier = Modifier.padding(10.dp)
            )
          }
        }

        if (executionResult != null) {
          val matched = executionResult.success && executionResult.output.trim().contains(activeChallenge.sampleOutput.trim())
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = if (matched) Color(0xFFECFDF5) else Color(0xFFFEF2F2),
            border = BorderStroke(1.dp, if (matched) Color(0xFF10B981) else Color(0xFFEF4444)),
            modifier = Modifier.fillMaxWidth().testTag("interview_coding_output")
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(
                text = if (matched) "Test Case Passed!" else "Output Verification (${executionResult.statusDescription})",
                fontWeight = FontWeight.Bold,
                color = if (matched) Color(0xFF065F46) else Color(0xFF991B1B)
              )
              Text(
                text = executionResult.output.ifBlank { "(empty output)" },
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = Color(0xFF0F172A)
              )
            }
          }
        }

        AnimatedVisibility(visible = showHint) {
          Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFFEF3C7), modifier = Modifier.fillMaxWidth()) {
            Text("Hint: ${activeChallenge.hint}", modifier = Modifier.padding(10.dp), fontSize = 12.sp, color = Color(0xFF78350F))
          }
        }
        AnimatedVisibility(visible = showSolution) {
          Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFF8FAFC), border = BorderStroke(1.dp, Color(0xFFE2E8F0)), modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text(activeChallenge.complexityAnalysis, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF4F46E5))
              Text(activeChallenge.explanation, fontSize = 12.sp, color = Color(0xFF334155))
            }
          }
        }
      }
    }
  }
}

@Composable
fun AiMockAndVoiceSection(
  uiState: InterviewPrepUiState,
  viewModel: InterviewPrepViewModel
) {
  val context = LocalContext.current
  var micDenied by remember { mutableStateOf(false) }
  val micPermissionLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.RequestPermission()
  ) { granted ->
    if (granted) {
      micDenied = false
      viewModel.startVoiceRecording(targetQuestionId = null)
    } else {
      micDenied = true
    }
  }

  val rounds = remember { listOf("Technical & DSA", "HR Behavioral", "Aptitude Reasoning", "Coding Walkthrough") }
  val roles = remember { listOf("Software Engineer", "Backend Developer", "Data Analyst", "AI / ML Intern") }

  Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
      modifier = Modifier.fillMaxWidth().testTag("ai_mock_setup_card")
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "AI Mock Interviewer & Voice Coach",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
          )
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFEEF2FF)
          ) {
            Text(
              text = uiState.configuredMockModel,
              fontSize = 10.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF4338CA),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
        }
        Text(
          text = "Practice live campus placement rounds via text or voice. Gemini evaluates structure, correctness, and gives constructive feedback.",
          style = MaterialTheme.typography.bodySmall,
          color = Color(0xFF475569)
        )

        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          rounds.forEach { r ->
            val selected = uiState.mockRound == r
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (selected) Color(0xFF2563EB) else Color.White,
              border = BorderStroke(1.dp, if (selected) Color(0xFF2563EB) else Color(0xFFE5E7EB)),
              modifier = Modifier.clickable(enabled = !uiState.isMockLoading) { viewModel.setMockRound(r) }
            ) {
              Text(r, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (selected) Color.White else Color(0xFF334155), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
            }
          }
        }

        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          roles.forEach { role ->
            val selected = uiState.mockRole == role
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (selected) Color(0xFF7C3AED) else Color.White,
              border = BorderStroke(1.dp, if (selected) Color(0xFF7C3AED) else Color(0xFFE5E7EB)),
              modifier = Modifier.clickable(enabled = !uiState.isMockLoading) { viewModel.setMockRole(role) }
            ) {
              Text(role, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (selected) Color.White else Color(0xFF334155), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
            }
          }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          InterviewDifficulty.entries.forEach { diff ->
            val selected = uiState.mockDifficulty == diff
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (selected) Color(0xFF0F172A) else Color.White,
              border = BorderStroke(1.dp, if (selected) Color(0xFF0F172A) else Color(0xFFE5E7EB)),
              modifier = Modifier.clickable(enabled = !uiState.isMockLoading) { viewModel.setMockDifficulty(diff) }
            ) {
              Text(diff.label, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = if (selected) Color.White else Color(0xFF334155), modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp))
            }
          }
        }

        Button(
          onClick = { viewModel.startAiMockInterview() },
          enabled = !uiState.isMockLoading,
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4F46E5)),
          modifier = Modifier.fillMaxWidth().testTag("start_ai_mock_button")
        ) {
          if (uiState.isMockLoading) {
            CircularProgressIndicator(modifier = Modifier.size(16.dp), color = Color.White, strokeWidth = 2.dp)
          } else {
            Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(17.dp))
          }
          Spacer(modifier = Modifier.width(8.dp))
          Text(
            when {
              uiState.isMockLoading -> "Connecting to Gemini..."
              uiState.mockTurns.isEmpty() -> "Start AI Mock Interview"
              else -> "New Mock Question"
            }
          )
        }

        if (!uiState.mockCacheNotice.isNullOrBlank()) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFEFF6FF),
            border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
            modifier = Modifier.fillMaxWidth().testTag("ai_mock_cache_notice")
          ) {
            Text(
              text = uiState.mockCacheNotice,
              color = Color(0xFF1E40AF),
              fontSize = 12.sp,
              modifier = Modifier.padding(10.dp)
            )
          }
        }

        if (!uiState.mockErrorMessage.isNullOrBlank()) {
          val isRateLimit = uiState.mockErrorKind == GeminiErrorKind.RATE_LIMIT_429
          val isUnavailable = uiState.mockErrorKind == GeminiErrorKind.SERVICE_UNAVAILABLE_503
          val bgColor = when {
            isRateLimit -> Color(0xFFF5F3FF)
            isUnavailable -> Color(0xFFFFFBEB)
            else -> Color(0xFFFEF2F2)
          }
          val borderColor = when {
            isRateLimit -> Color(0xFFC4B5FD)
            isUnavailable -> Color(0xFFFCD34D)
            else -> Color(0xFFFECACA)
          }
          val titleColor = when {
            isRateLimit -> Color(0xFF5B21B6)
            isUnavailable -> Color(0xFF92400E)
            else -> Color(0xFF991B1B)
          }
          val heading = when (uiState.mockErrorKind) {
            GeminiErrorKind.SERVICE_UNAVAILABLE_503 -> "AI Service Temporarily Busy (503)"
            GeminiErrorKind.RATE_LIMIT_429 -> "Rate Limit Reached (429)"
            GeminiErrorKind.TIMEOUT -> "Connection Timed Out"
            GeminiErrorKind.NETWORK_OFFLINE -> "No Internet Connection"
            GeminiErrorKind.AUTH_OR_APP_CHECK -> "App Check Verification Needed"
            else -> "AI Mock Interview Unavailable"
          }

          Surface(
            shape = RoundedCornerShape(12.dp),
            color = bgColor,
            border = BorderStroke(1.dp, borderColor),
            modifier = Modifier.fillMaxWidth().testTag("ai_mock_error_card")
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(
                text = heading,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = titleColor
              )
              Text(
                text = uiState.mockErrorMessage,
                color = titleColor,
                fontSize = 12.sp,
                modifier = Modifier.testTag("mock_error_message")
              )
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                  onClick = { viewModel.retryMockAction() },
                  enabled = !uiState.isMockLoading,
                  colors = ButtonDefaults.buttonColors(containerColor = titleColor),
                  modifier = Modifier.testTag("mock_retry_button")
                ) {
                  Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                  Spacer(modifier = Modifier.width(6.dp))
                  Text("Retry", fontSize = 12.sp)
                }
                OutlinedButton(
                  onClick = { viewModel.useOfflineMockFallback() },
                  enabled = !uiState.isMockLoading,
                  modifier = Modifier.testTag("mock_offline_fallback_button")
                ) {
                  Text("Practice Offline", fontSize = 12.sp)
                }
              }
            }
          }
        }
      }
    }

    uiState.mockTurns.forEach { turn ->
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = if (turn.isInterviewer) Color.White else Color(0xFFEFF6FF)),
        border = BorderStroke(1.dp, if (turn.isInterviewer) Color(0xFFE5E7EB) else Color(0xFFBFDBFE)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Text(
            text = when {
              turn.isInterviewer && turn.evaluation != null -> "Interviewer Feedback & Ideal Answer"
              turn.isInterviewer -> "AI Interviewer"
              turn.viaVoice -> "Your Voice Answer"
              else -> "Your Answer"
            },
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (turn.isInterviewer) Color(0xFF4F46E5) else Color(0xFF1D4ED8)
          )
          Text(text = turn.text, style = MaterialTheme.typography.bodyMedium, color = Color(0xFF0F172A))
          turn.evaluation?.let { eval ->
            EvaluationFeedbackCard(evaluation = eval)
            Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFECFDF5), modifier = Modifier.fillMaxWidth()) {
              Text("Ideal Answer: ${eval.idealAnswer}", fontSize = 12.sp, color = Color(0xFF065F46), modifier = Modifier.padding(10.dp))
            }
            eval.followUpQuestion?.takeIf { it.isNotBlank() }?.let { followUp ->
              Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFEEF2FF), modifier = Modifier.fillMaxWidth()) {
                Text("Next Follow-Up: $followUp", fontWeight = FontWeight.SemiBold, fontSize = 12.sp, color = Color(0xFF3730A3), modifier = Modifier.padding(10.dp))
              }
            }
          }
        }
      }
    }

    if (uiState.currentMockQuestion != null) {
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
          OutlinedTextField(
            value = uiState.mockDraftAnswer,
            onValueChange = { viewModel.onMockDraftChanged(it) },
            label = { Text("Speak or type your response...") },
            minLines = 3,
            modifier = Modifier.fillMaxWidth().testTag("mock_answer_input")
          )
          if (micDenied) {
            Text(
              text = "Microphone permission is required for voice interviews. You can still type your response.",
              fontSize = 11.sp,
              color = Color(0xFFB91C1C)
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            OutlinedButton(
              onClick = {
                if (uiState.isVoiceRecording) {
                  viewModel.stopVoiceRecordingAndTranscribe()
                } else {
                  val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.RECORD_AUDIO
                  ) == PackageManager.PERMISSION_GRANTED
                  if (granted) viewModel.startVoiceRecording(null) else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                }
              },
              enabled = !uiState.isVoiceTranscribing,
              modifier = Modifier.testTag("mock_voice_record_button")
            ) {
              Icon(
                imageVector = if (uiState.isVoiceRecording) Icons.Default.Stop else Icons.Default.Mic,
                contentDescription = if (uiState.isVoiceRecording) "Stop Recording" else "Record Voice Answer",
                tint = if (uiState.isVoiceRecording) Color(0xFFDC2626) else Color(0xFF4F46E5),
                modifier = Modifier.size(17.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                when {
                  uiState.isVoiceRecording -> "Stop Mic"
                  uiState.isVoiceTranscribing -> "Transcribing..."
                  else -> "Voice Answer"
                }
              )
            }

            Button(
              onClick = { viewModel.submitMockAnswer(viaVoice = false) },
              enabled = uiState.mockDraftAnswer.isNotBlank() && !uiState.isMockLoading,
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
              modifier = Modifier.weight(1f).testTag("submit_mock_answer_button")
            ) {
              Icon(Icons.AutoMirrored.Filled.Send, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text(if (uiState.isMockLoading) "Evaluating..." else "Submit & Evaluate")
            }
          }
        }
      }
    }
  }
}
