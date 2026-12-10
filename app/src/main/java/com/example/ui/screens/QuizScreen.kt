package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BugReport
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.quizdb.QuizFormat
import com.example.model.QuizMode
import com.example.ui.components.CodeSnippetView
import com.example.ui.theme.PbrainEmeraldTertiary
import com.example.ui.viewmodel.PbrainUiState
import com.example.ui.viewmodel.PbrainViewModel
import com.example.ui.viewmodel.QuizEngineViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun QuizScreen(
  viewModel: PbrainViewModel,
  uiState: PbrainUiState,
  modifier: Modifier = Modifier,
  onRecordQuizAttempt: (mode: QuizMode, correctAnswers: Int, totalQuestions: Int) -> Unit = { _, _, _ -> },
  quizEngineViewModel: QuizEngineViewModel = viewModel(
    factory = QuizEngineViewModel.factory(LocalContext.current)
  )
) {
  val engineState by quizEngineViewModel.uiState.collectAsStateWithLifecycle()

  LaunchedEffect(uiState.quizState.mode) {
    quizEngineViewModel.setInitialMode(uiState.quizState.mode)
  }

  if (engineState.showAddQuestionDialog) {
    AddQuizQuestionDialog(
      defaultMode = engineState.selectedMode,
      onDismiss = { quizEngineViewModel.toggleAddQuestionDialog(false) },
      onSave = { topic, mode, format, prompt, code, opts, correctIdx, blankAns, explanation, diff ->
        quizEngineViewModel.addCustomQuestion(
          topic = topic,
          mode = mode,
          format = format,
          prompt = prompt,
          codeSnippet = code,
          options = opts,
          correctIndex = correctIdx,
          fillBlankAnswer = blankAns,
          explanation = explanation,
          difficulty = diff
        )
      }
    )
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = engineState.selectedMode.label,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "Room Quiz Engine • ${engineState.questions.size} Questions",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = { viewModel.navigateBack() },
            modifier = Modifier.testTag("quiz_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back"
            )
          }
        },
        actions = {
          IconButton(
            onClick = { quizEngineViewModel.toggleAddQuestionDialog(true) },
            modifier = Modifier.testTag("add_question_button")
          ) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = "Add Question"
            )
          }
          IconButton(
            onClick = { quizEngineViewModel.resetQuiz() },
            modifier = Modifier.testTag("quiz_reset_button")
          ) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Reset Quiz"
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface)
      )
    },
    bottomBar = {
      val currentItem = engineState.currentQuestion
      if (!engineState.isLoading && !engineState.isCompleted && currentItem != null) {
        val total = engineState.questions.size
        Surface(
          color = MaterialTheme.colorScheme.surface,
          shadowElevation = 6.dp
        ) {
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .windowInsetsPadding(WindowInsets.navigationBars)
              .padding(horizontal = 16.dp, vertical = 12.dp)
          ) {
            if (!engineState.isAnswerSubmitted) {
              Button(
                onClick = { quizEngineViewModel.submitAnswer() },
                enabled = engineState.canSubmit,
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("submit_answer_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
              ) {
                Text("Submit Answer")
              }
            } else {
              Button(
                onClick = {
                  val scoreSnapshot = engineState.score
                  val modeSnapshot = engineState.selectedMode
                  quizEngineViewModel.nextQuestion { percentage ->
                    viewModel.recordQuizScore(percentage)
                    onRecordQuizAttempt(modeSnapshot, scoreSnapshot, total)
                  }
                },
                modifier = Modifier
                  .fillMaxWidth()
                  .height(48.dp)
                  .testTag("next_question_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
              ) {
                Text(if (engineState.currentIndex + 1 < total) "Next Question →" else "View Results")
              }
            }
          }
        }
      }
    }
  ) { paddingValues ->
    when {
      engineState.isLoading -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
          contentAlignment = Alignment.Center
        ) {
          CircularProgressIndicator(color = Color(0xFF2563EB))
        }
      }

      engineState.isCompleted && engineState.questions.isNotEmpty() -> {
        QuizResultView(
          score = engineState.score,
          total = engineState.questions.size,
          onRetake = { quizEngineViewModel.resetQuiz() },
          onGoBack = { viewModel.navigateBack() },
          modifier = Modifier.padding(paddingValues)
        )
      }

      else -> {
        val currentItem = engineState.currentQuestion
        val listState = rememberLazyListState()
        LazyColumn(
          state = listState,
          modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .testTag("quiz_question_list"),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
          item {
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
            ) {
              QuizMode.entries.forEach { mode ->
                val selected = engineState.selectedMode == mode
                FilterChip(
                  selected = selected,
                  onClick = { quizEngineViewModel.selectMode(mode) },
                  label = {
                    Text(
                      text = mode.label,
                      fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                    )
                  },
                  shape = RoundedCornerShape(20.dp),
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                  )
                )
              }
            }
          }

          item {
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
            ) {
              val allSelected = engineState.selectedFormatFilter == null
              FilterChip(
                selected = allSelected,
                onClick = { quizEngineViewModel.selectFormatFilter(null) },
                label = { Text("All Formats") },
                shape = RoundedCornerShape(18.dp),
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                  selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                ),
                modifier = Modifier.testTag("format_filter_all")
              )
              QuizFormat.entries.forEach { format ->
                val selected = engineState.selectedFormatFilter == format
                FilterChip(
                  selected = selected,
                  onClick = { quizEngineViewModel.selectFormatFilter(format) },
                  label = { Text(format.label) },
                  leadingIcon = {
                    Icon(
                      imageVector = formatIcon(format),
                      contentDescription = null,
                      modifier = Modifier.size(16.dp)
                    )
                  },
                  shape = RoundedCornerShape(18.dp),
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                  ),
                  modifier = Modifier.testTag("format_filter_${format.name}")
                )
              }
            }
          }

          if (currentItem == null) {
            item {
              EmptyQuizFilterCard(
                onShowAllFormats = { quizEngineViewModel.selectFormatFilter(null) },
                onAddQuestion = { quizEngineViewModel.toggleAddQuestionDialog(true) }
              )
            }
          } else {
            val total = engineState.questions.size
            val progress = (engineState.currentIndex + 1).toFloat() / total.toFloat()

            item {
              Column {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(
                    text = "Question ${engineState.currentIndex + 1} of $total",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                  )
                  Text(
                    text = "Score: ${engineState.score}",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = PbrainEmeraldTertiary
                  )
                }
                Spacer(modifier = Modifier.height(8.dp))
                LinearProgressIndicator(
                  progress = { progress },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                  color = MaterialTheme.colorScheme.primary,
                  trackColor = MaterialTheme.colorScheme.surfaceVariant
                )
              }
            }

            item {
              QuizQuestionHeaderCard(
                item = currentItem,
                onDeleteCustom = { quizEngineViewModel.deleteQuestion(currentItem.question.id) }
              )
            }

            val codeSnippet = currentItem.question.codeSnippet
            if (!codeSnippet.isNullOrBlank()) {
              item {
                CodeSnippetView(
                  code = codeSnippet,
                  modifier = Modifier.testTag("debugging_code_snippet")
                )
              }
            }

            val evaluation = engineState.lastEvaluation
            if (engineState.isAnswerSubmitted && evaluation != null) {
              item {
                Card(
                  shape = RoundedCornerShape(14.dp),
                  colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("explanation_card")
                ) {
                  Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = "Concept Explanation",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                      )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                      text = evaluation.explanation,
                      style = MaterialTheme.typography.bodyMedium,
                      color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                  }
                }
              }
            }

            if (currentItem.question.format == QuizFormat.FILL_IN_THE_BLANK) {
              item {
                FillInBlankInputSection(
                  value = engineState.fillBlankInput,
                  isSubmitted = engineState.isAnswerSubmitted,
                  evaluation = engineState.lastEvaluation,
                  onValueChange = { quizEngineViewModel.onFillBlankInputChange(it) }
                )
              }
            } else {
              item {
                Text(
                  text = if (currentItem.question.format == QuizFormat.CODE_DEBUGGING) {
                    "Select the correct debugging fix:"
                  } else {
                    "Select one answer:"
                  },
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }

              itemsIndexed(currentItem.sortedOptions) { index, option ->
                QuizOptionCard(
                  index = index,
                  option = option,
                  isSelected = engineState.selectedOptionIndex == index,
                  isSubmitted = engineState.isAnswerSubmitted,
                  onSelect = { quizEngineViewModel.selectOption(index) }
                )
              }
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
          }
        }
      }
    }
  }
}

private fun formatIcon(format: QuizFormat) = when (format) {
  QuizFormat.MULTIPLE_CHOICE -> Icons.Default.Quiz
  QuizFormat.FILL_IN_THE_BLANK -> Icons.Default.EditNote
  QuizFormat.CODE_DEBUGGING -> Icons.Default.BugReport
}
