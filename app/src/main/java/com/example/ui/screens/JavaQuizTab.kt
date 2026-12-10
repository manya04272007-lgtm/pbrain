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
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CompilerLanguage
import com.example.model.JavaLevel
import com.example.ui.components.CodeSnippetView
import com.example.ui.viewmodel.JavaCourseUiState
import com.example.ui.viewmodel.JavaCourseViewModel

@Composable
fun JavaQuizTab(
  viewModel: JavaCourseViewModel,
  uiState: JavaCourseUiState,
  modifier: Modifier = Modifier
) {
  val questions = remember(uiState.selectedQuizLevel, viewModel.allQuizQuestions) {
    viewModel.allQuizQuestions.filter { it.level == uiState.selectedQuizLevel }
  }

  val submittedInLevel = questions.count { uiState.quizSubmittedIds.contains(it.id) }
  val correctInLevel = questions.count { q ->
    uiState.quizSubmittedIds.contains(q.id) &&
      uiState.quizSelectedOptions[q.id] == q.correctIndex
  }
  val bestScore = when (uiState.selectedQuizLevel) {
    JavaLevel.BEGINNER -> uiState.progress.beginnerQuizBest
    JavaLevel.INTERMEDIATE -> uiState.progress.intermediateQuizBest
    JavaLevel.ADVANCED -> uiState.progress.advancedQuizBest
  }

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
      .testTag("java_quiz_scroll"),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      JavaLevel.entries.forEach { level ->
        val selected = uiState.selectedQuizLevel == level
        FilterChip(
          selected = selected,
          onClick = { viewModel.selectQuizLevel(level) },
          label = { Text("${level.label} Quiz", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFFFEF3C7),
            selectedLabelColor = Color(0xFF9A3412)
          ),
          modifier = Modifier.testTag("java_quiz_level_${level.name.lowercase()}")
        )
      }
    }

    Card(
      shape = RoundedCornerShape(14.dp),
      colors = CardDefaults.cardColors(containerColor = Color(0xFF78350F)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column {
          Text(
            text = "${uiState.selectedQuizLevel.label} Score: $correctInLevel / ${questions.size}",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 15.sp,
            color = Color.White,
            modifier = Modifier.testTag("java_quiz_score_text")
          )
          Text(
            text = "Answered: $submittedInLevel/${questions.size} • Saved Best: $bestScore/${questions.size}",
            fontSize = 12.sp,
            color = Color(0xFFFEF3C7)
          )
        }
        OutlinedButton(
          onClick = { viewModel.resetQuizLevel(uiState.selectedQuizLevel) },
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
          border = BorderStroke(1.dp, Color(0xFFFCD34D)),
          modifier = Modifier.testTag("java_quiz_reset_button")
        ) {
          Icon(Icons.Default.Refresh, contentDescription = "Reset quiz", tint = Color.White, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Reset", color = Color.White, fontSize = 12.sp)
        }
      }
    }

    questions.forEachIndexed { idx, q ->
      val selectedIdx = uiState.quizSelectedOptions[q.id]
      val submitted = uiState.quizSubmittedIds.contains(q.id)

      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("java_quiz_card_${q.id}")
      ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
              text = "Q${idx + 1}. ${q.topicTag}",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFD97706)
            )
            if (submitted) {
              val isRight = selectedIdx == q.correctIndex
              Text(
                text = if (isRight) "Correct ✓" else "Incorrect ✗",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (isRight) Color(0xFF059669) else Color(0xFFDC2626)
              )
            }
          }

          Text(text = q.question, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))

          q.codeSnippet?.let { code ->
            CodeSnippetView(code = code, language = CompilerLanguage.JAVA)
          }

          q.options.forEachIndexed { optIdx, optText ->
            val picked = selectedIdx == optIdx
            val isCorrectOpt = optIdx == q.correctIndex
            val bg = when {
              submitted && isCorrectOpt -> Color(0xFFECFDF5)
              submitted && picked && !isCorrectOpt -> Color(0xFFFEF2F2)
              picked -> Color(0xFFFEF3C7)
              else -> Color(0xFFF8FAFC)
            }
            val border = when {
              submitted && isCorrectOpt -> Color(0xFF10B981)
              submitted && picked && !isCorrectOpt -> Color(0xFFEF4444)
              picked -> Color(0xFFD97706)
              else -> Color(0xFFE2E8F0)
            }

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = bg,
              border = BorderStroke(1.dp, border),
              modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !submitted) {
                  viewModel.selectQuizOption(q.id, optIdx)
                }
                .testTag("java_quiz_${q.id}_opt_$optIdx")
            ) {
              Text(
                text = "${'A' + optIdx}. $optText",
                fontSize = 13.sp,
                color = Color(0xFF0F172A),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
              )
            }
          }

          if (!submitted) {
            Button(
              onClick = { viewModel.submitQuizAnswer(q) },
              enabled = selectedIdx != null,
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.testTag("java_quiz_${q.id}_submit")
            ) {
              Text("Submit Answer", fontWeight = FontWeight.Bold)
            }
          } else {
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = Color(0xFFFFFBEB),
              border = BorderStroke(1.dp, Color(0xFFFDE68A)),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("java_quiz_${q.id}_explanation")
            ) {
              Text(
                text = "Explanation: ${q.explanation}",
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = Color(0xFF78350F),
                modifier = Modifier.padding(10.dp)
              )
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}
