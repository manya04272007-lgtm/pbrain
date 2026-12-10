package com.example.ui.screens.dsa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.dsanotes.DsaNotesRepository
import com.example.model.DsaInterviewQuestion
import com.example.ui.viewmodel.DsaCourseViewModel
import com.example.ui.viewmodel.DsaUiState

@Composable
fun DsaNotesQuestionDetailView(
  question: DsaInterviewQuestion,
  uiState: DsaUiState,
  viewModel: DsaCourseViewModel,
  modifier: Modifier = Modifier
) {
  val topic = DsaNotesRepository.topicById(question.topicId)
  val isCompleted = uiState.completedNotesQuestionIds.contains(question.id)
  val isBookmarked = uiState.bookmarkedNotesQuestionIds.contains(question.id)
  val prevQ = DsaNotesRepository.previousQuestionInTopic(question.id)
  val nextQ = DsaNotesRepository.nextQuestionInTopic(question.id)

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 1100.dp)
        .verticalScroll(rememberScrollState())
        .padding(16.dp)
        .testTag("dsa_notes_question_detail"),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      // Top Navigation Bar
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        OutlinedButton(
          onClick = { viewModel.openNotesTopic(topic.id) },
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("dsa_notes_q_back_btn")
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text(topic.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = { viewModel.openPreviousNotesQuestion() },
            enabled = prevQ != null,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_notes_q_prev_btn")
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Question", modifier = Modifier.size(16.dp))
          }

          Button(
            onClick = { viewModel.openNextNotesQuestion() },
            enabled = nextQ != null,
            colors = ButtonDefaults.buttonColors(containerColor = DsaAccentPrimary),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_notes_q_next_btn")
          ) {
            Text("Next Q", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Question", modifier = Modifier.size(16.dp))
          }
        }
      }

      // Question Header Card
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "${topic.order}. ${topic.title} • Q${question.numberInTopic} (#${question.globalNumber}/123)",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.Bold,
              color = DsaAccentPrimary
            )
            DsaNotesDifficultyBadge(difficulty = question.difficulty)
          }

          Text(
            text = question.title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF0F172A)
          )

          Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEFF6FF)) {
            Text(
              text = "Key Idea / Pattern: ${question.keyIdeaPattern}",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF1D4ED8),
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
            )
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedButton(
              onClick = { viewModel.toggleNotesQuestionCompleted(question.id) },
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, if (isCompleted) Color(0xFF059669) else Color(0xFFCBD5E1)),
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .testTag("dsa_notes_q_complete_btn")
            ) {
              Icon(
                imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Outlined.Circle,
                contentDescription = null,
                tint = if (isCompleted) Color(0xFF059669) else Color(0xFF64748B),
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (isCompleted) "Completed" else "Mark Complete",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isCompleted) Color(0xFF059669) else Color(0xFF0F172A)
              )
            }

            OutlinedButton(
              onClick = { viewModel.toggleNotesQuestionBookmarked(question.id) },
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, if (isBookmarked) DsaAccentPrimary else Color(0xFFCBD5E1)),
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .testTag("dsa_notes_q_bookmark_btn")
            ) {
              Icon(
                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = null,
                tint = if (isBookmarked) DsaAccentPrimary else Color(0xFF64748B),
                modifier = Modifier.size(18.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (isBookmarked) "Bookmarked" else "Bookmark",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isBookmarked) DsaAccentPrimary else Color(0xFF0F172A)
              )
            }
          }
        }
      }

      DsaNotesSectionCard(title = "Problem Description", accent = DsaAccentPrimary) {
        Text(question.problemDescription, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF1E293B))
      }

      DsaNotesSectionCard(title = "Approach & Intuition", accent = DsaAccentPrimary) {
        Text(question.approach, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF1E293B))
      }

      DsaNotesSectionCard(title = "Algorithm Steps", accent = Color(0xFF0F172A)) {
        question.algorithmSteps.forEachIndexed { idx, step ->
          Text(
            text = "${idx + 1}. $step",
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = Color(0xFF1E293B)
          )
        }
      }

      // Complexity
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        DsaNotesSectionCard(
          title = "Time Complexity",
          accent = Color(0xFF0284C7),
          modifier = Modifier.weight(1f)
        ) {
          Text(
            text = question.timeComplexity,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
          )
        }
        DsaNotesSectionCard(
          title = "Space Complexity",
          accent = Color(0xFF0F766E),
          modifier = Modifier.weight(1f)
        ) {
          Text(
            text = question.spaceComplexity,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
          )
        }
      }

      DsaNotesSectionCard(title = "Sample Input, Expected Output & Explanation", accent = Color(0xFF059669)) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC),
          border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "Input:\n${question.sampleInput}",
              fontFamily = FontFamily.Monospace,
              fontSize = 12.sp,
              color = Color(0xFF334155)
            )
            Text(
              text = "Expected Output:\n${question.expectedOutput}",
              fontFamily = FontFamily.Monospace,
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF059669)
            )
          }
        }
        Text(
          text = question.explanation,
          fontSize = 13.sp,
          lineHeight = 19.sp,
          color = Color(0xFF334155)
        )
      }

      // Interactive C / C++ / Java / Python Runner for this exact question
      DsaNotesRunnerPanel(
        runner = uiState.notesRunner,
        onSelectLanguage = viewModel::selectNotesRunnerLanguage,
        onCodeChange = viewModel::updateNotesRunnerCode,
        onStdinChange = viewModel::updateNotesRunnerStdin,
        onRunCode = viewModel::runNotesCode,
        onResetSample = viewModel::resetNotesRunnerSample,
        onClearOutput = viewModel::clearNotesRunnerOutput
      )

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}
