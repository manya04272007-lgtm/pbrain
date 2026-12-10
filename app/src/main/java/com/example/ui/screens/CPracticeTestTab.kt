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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CExerciseLevel
import com.example.model.CExerciseQuestion
import com.example.model.CQuestionType
import com.example.ui.components.CodeSnippetView
import com.example.ui.viewmodel.CCourseUiState

@Composable
fun CPracticeTestTab(
  allQuestions: List<CExerciseQuestion>,
  uiState: CCourseUiState,
  onSelectLevel: (CExerciseLevel) -> Unit,
  onSelectTypeFilter: (CQuestionType?) -> Unit,
  onSelectOption: (questionId: String, optionIndex: Int) -> Unit,
  onFillBlankChange: (questionId: String, text: String) -> Unit,
  onSubmitAnswer: (CExerciseQuestion) -> Unit,
  onResetLevel: (CExerciseLevel) -> Unit,
  onOpenChallengeInCompiler: (title: String, code: String) -> Unit,
  modifier: Modifier = Modifier
) {
  val levelQuestions = allQuestions.filter { it.level == uiState.selectedExerciseLevel }
  val filteredQuestions = if (uiState.selectedQuestionType == null) {
    levelQuestions
  } else {
    levelQuestions.filter { it.type == uiState.selectedQuestionType }
  }

  val solvedInLevel = levelQuestions.count { uiState.progress.correctQuestionIds.contains(it.id) }

  val listState = rememberLazyListState()
  LazyColumn(
    state = listState,
    modifier = modifier
      .fillMaxSize()
      .testTag("c_practice_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    // Level Filter Strip
    item {
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
          text = "Select Level or Final Test",
          fontSize = 13.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF334155)
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
        ) {
          CExerciseLevel.entries.forEach { level ->
            val selected = level == uiState.selectedExerciseLevel
            FilterChip(
              selected = selected,
              onClick = { onSelectLevel(level) },
              label = {
                Text(
                  text = level.label,
                  fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = if (level == CExerciseLevel.FINAL_TEST) Color(0xFFFEF3C7) else Color(0xFFDBEAFE),
                selectedLabelColor = if (level == CExerciseLevel.FINAL_TEST) Color(0xFF92400E) else Color(0xFF1E40AF)
              ),
              modifier = Modifier.testTag("level_chip_${level.name.lowercase()}")
            )
          }
        }
      }
    }

    // Question Type Filter Strip
    item {
      Row(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
      ) {
        FilterChip(
          selected = uiState.selectedQuestionType == null,
          onClick = { onSelectTypeFilter(null) },
          label = { Text("All Types") }
        )
        CQuestionType.entries.forEach { type ->
          FilterChip(
            selected = uiState.selectedQuestionType == type,
            onClick = { onSelectTypeFilter(type) },
            label = { Text(type.label) }
          )
        }
      }
    }

    // Score & Status Banner
    item {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
          containerColor = if (uiState.selectedExerciseLevel == CExerciseLevel.FINAL_TEST) {
            Color(0xFF1E3A8A)
          } else {
            Color.White
          }
        ),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
      ) {
        val isFinal = uiState.selectedExerciseLevel == CExerciseLevel.FINAL_TEST
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .padding(14.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = Icons.Default.EmojiEvents,
              contentDescription = null,
              tint = Color(0xFFF59E0B),
              modifier = Modifier.size(26.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column {
              Text(
                text = if (isFinal) "Final C Programming Test" else "${uiState.selectedExerciseLevel.label} Exercises",
                fontWeight = FontWeight.Bold,
                fontSize = 14.5.sp,
                color = if (isFinal) Color.White else Color(0xFF0F172A)
              )
              Text(
                text = if (isFinal) {
                  "Score: $solvedInLevel / ${levelQuestions.size} • Best: ${uiState.progress.finalTestBestScore}/${uiState.progress.finalTestTotal}"
                } else {
                  "Mastered: $solvedInLevel / ${levelQuestions.size} questions"
                },
                fontSize = 12.sp,
                color = if (isFinal) Color.White.copy(alpha = 0.85f) else Color(0xFF64748B)
              )
            }
          }
          IconButton(onClick = { onResetLevel(uiState.selectedExerciseLevel) }) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Retry level questions",
              tint = if (isFinal) Color.White else Color(0xFF2563EB)
            )
          }
        }
      }
    }

    if (filteredQuestions.isEmpty()) {
      item {
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = Color.White),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = "No ${uiState.selectedQuestionType?.label ?: ""} questions in ${uiState.selectedExerciseLevel.label}. Tap 'All Types' above.",
            modifier = Modifier.padding(16.dp),
            color = Color(0xFF64748B)
          )
        }
      }
    } else {
      items(filteredQuestions, key = { it.id }) { question ->
        ExerciseQuestionCard(
          question = question,
          selectedOption = uiState.selectedOptions[question.id],
          fillBlankText = uiState.fillBlankInputs[question.id].orEmpty(),
          isSubmitted = uiState.submittedQuestionIds.contains(question.id),
          isMastered = uiState.progress.correctQuestionIds.contains(question.id),
          showKannada = uiState.showKannadaMeanings,
          onSelectOption = { idx -> onSelectOption(question.id, idx) },
          onFillBlankChange = { txt -> onFillBlankChange(question.id, txt) },
          onSubmit = { onSubmitAnswer(question) },
          onOpenInCompiler = {
            onOpenChallengeInCompiler(
              question.moduleTag,
              question.starterCode.orEmpty()
            )
          }
        )
      }
    }
  }
}

@Composable
private fun ExerciseQuestionCard(
  question: CExerciseQuestion,
  selectedOption: Int?,
  fillBlankText: String,
  isSubmitted: Boolean,
  isMastered: Boolean,
  showKannada: Boolean,
  onSelectOption: (Int) -> Unit,
  onFillBlankChange: (String) -> Unit,
  onSubmit: () -> Unit,
  onOpenInCompiler: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(
      1.dp,
      if (isMastered) Color(0xFF86EFAC) else Color(0xFFE2E8F0)
    ),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("exercise_card_${question.id}")
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFEEF2FF)
          ) {
            Text(
              text = question.type.label,
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF3730A3),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFF1F5F9)
          ) {
            Text(
              text = question.moduleTag,
              fontSize = 11.sp,
              color = Color(0xFF475569),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
        }
        if (isMastered) {
          Icon(
            imageVector = Icons.Default.CheckCircle,
            contentDescription = "Solved",
            tint = Color(0xFF059669),
            modifier = Modifier.size(18.dp)
          )
        }
      }

      Text(
        text = question.prompt,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = Color(0xFF0F172A)
      )

      if (showKannada) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color(0xFFFFFBEB),
          modifier = Modifier.fillMaxWidth()
        ) {
          Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(
              imageVector = Icons.Default.Translate,
              contentDescription = null,
              tint = Color(0xFFB45309),
              modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = question.kannadaHint,
              fontSize = 12.sp,
              color = Color(0xFF78350F)
            )
          }
        }
      }

      if (!question.codeSnippet.isNullOrBlank()) {
        CodeSnippetView(code = question.codeSnippet)
      }

      when (question.type) {
        CQuestionType.MCQ, CQuestionType.FIND_OUTPUT, CQuestionType.DEBUGGING -> {
          question.options.forEachIndexed { index, option ->
            val isSelected = selectedOption == index
            val isCorrectOption = index == question.correctOptionIndex
            val bgColor = when {
              isSubmitted && isCorrectOption -> Color(0xFFD9F7E8)
              isSubmitted && isSelected && !isCorrectOption -> Color(0xFFFEE2E2)
              isSelected -> Color(0xFFEFF6FF)
              else -> Color(0xFFF8FAFC)
            }
            val borderColor = when {
              isSubmitted && isCorrectOption -> Color(0xFF10B981)
              isSubmitted && isSelected && !isCorrectOption -> Color(0xFFEF4444)
              isSelected -> Color(0xFF2563EB)
              else -> Color(0xFFE2E8F0)
            }

            Surface(
              shape = RoundedCornerShape(10.dp),
              color = bgColor,
              border = BorderStroke(1.dp, borderColor),
              modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = !isSubmitted) { onSelectOption(index) }
            ) {
              Text(
                text = "${'A' + index}. $option",
                fontSize = 13.sp,
                fontWeight = if (isSelected || (isSubmitted && isCorrectOption)) FontWeight.Bold else FontWeight.Normal,
                color = Color(0xFF0F172A),
                modifier = Modifier.padding(12.dp)
              )
            }
          }

          if (!isSubmitted) {
            Button(
              onClick = onSubmit,
              enabled = selectedOption != null,
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
              shape = RoundedCornerShape(10.dp)
            ) {
              Text("Check Answer")
            }
          }
        }

        CQuestionType.FILL_BLANK -> {
          OutlinedTextField(
            value = fillBlankText,
            onValueChange = onFillBlankChange,
            enabled = !isSubmitted,
            singleLine = true,
            label = { Text("Type missing keyword / symbol") },
            modifier = Modifier
              .fillMaxWidth()
              .testTag("fill_blank_input_${question.id}")
          )
          if (!isSubmitted) {
            Button(
              onClick = onSubmit,
              enabled = fillBlankText.isNotBlank(),
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
              shape = RoundedCornerShape(10.dp)
            ) {
              Text("Check Answer")
            }
          } else {
            val correct = fillBlankText.trim().equals(question.fillBlankAnswer?.trim(), ignoreCase = true)
            Text(
              text = if (correct) {
                "✓ Correct! Answer: ${question.fillBlankAnswer}"
              } else {
                "✗ Expected answer: ${question.fillBlankAnswer}"
              },
              fontWeight = FontWeight.Bold,
              color = if (correct) Color(0xFF059669) else Color(0xFFDC2626),
              fontSize = 13.sp
            )
          }
        }

        CQuestionType.CODING_CHALLENGE -> {
          if (!question.starterCode.isNullOrBlank()) {
            CodeSnippetView(code = question.starterCode)
          }
          if (!question.expectedSampleOutput.isNullOrBlank()) {
            Text(
              text = "Expected Output: ${question.expectedSampleOutput}",
              fontSize = 12.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF065F46)
            )
          }
          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
              onClick = onOpenInCompiler,
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
              shape = RoundedCornerShape(10.dp)
            ) {
              Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(17.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Solve in Compiler")
            }
            OutlinedButton(
              onClick = onSubmit,
              shape = RoundedCornerShape(10.dp)
            ) {
              Text(if (isMastered) "Solved ✓" else "Mark Solved")
            }
          }
        }
      }

      if (isSubmitted) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF1F5F9),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = "Explanation: ${question.explanation}",
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            color = Color(0xFF334155),
            modifier = Modifier.padding(10.dp)
          )
        }
      }
    }
  }
}
