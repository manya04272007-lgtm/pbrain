package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.mcqdb.McqDifficulty
import com.example.data.mcqdb.McqOptionEntity
import com.example.data.mcqdb.McqQuestionWithOptions
import com.example.data.mcqdb.TechnicalMcqSeedData
import com.example.data.mcqdb.TechnicalSubjectEntity
import com.example.ui.components.CodeSnippetView
import com.example.ui.theme.PbrainEmeraldTertiary
import com.example.ui.viewmodel.TechnicalMcqUiState
import com.example.ui.viewmodel.TechnicalMcqViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TechnicalMcqBankScreen(
  initialSubjectId: String? = null,
  onNavigateBack: () -> Unit,
  onRecordSessionScore: (subjectId: String?, subjectTitle: String, correctAnswers: Int, totalQuestions: Int) -> Unit = { _, _, _, _ -> },
  modifier: Modifier = Modifier,
  mcqViewModel: TechnicalMcqViewModel = viewModel(
    factory = TechnicalMcqViewModel.factory(LocalContext.current)
  )
) {
  BackHandler { onNavigateBack() }

  val uiState by mcqViewModel.uiState.collectAsStateWithLifecycle()

  LaunchedEffect(initialSubjectId) {
    mcqViewModel.setInitialSubject(initialSubjectId)
  }

  if (uiState.showEditorDialog) {
    TechnicalMcqEditorDialog(
      subjects = uiState.subjects,
      defaultSubjectId = uiState.selectedSubjectId
        ?: uiState.subjects.firstOrNull()?.id
        ?: TechnicalMcqSeedData.SUBJECT_AI,
      editingQuestion = uiState.editingQuestion,
      errorMessage = uiState.errorMessage,
      onDismiss = { mcqViewModel.dismissEditorDialog() },
      onSave = { subjectId, prompt, codeSnippet, options, correctIdx, explanation, difficulty ->
        mcqViewModel.saveQuestion(
          subjectId = subjectId,
          prompt = prompt,
          codeSnippet = codeSnippet,
          options = options,
          correctIndex = correctIdx,
          explanation = explanation,
          difficulty = difficulty
        )
      }
    )
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = Color(0xFFF5F7FC),
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = uiState.selectedSubject?.name ?: "Technical MCQ Bank",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = "${uiState.questions.size} Questions • Score ${uiState.sessionCorrectCount}/${uiState.sessionAttemptedCount}",
              style = MaterialTheme.typography.labelSmall,
              color = Color(0xFF64748B)
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.testTag("tech_mcq_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Back"
            )
          }
        },
        actions = {
          IconButton(
            onClick = { mcqViewModel.openCreateDialog() },
            modifier = Modifier.testTag("tech_mcq_add_button")
          ) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = "Add MCQ"
            )
          }
          IconButton(
            onClick = { mcqViewModel.resetSession() },
            modifier = Modifier.testTag("tech_mcq_reset_button")
          ) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Reset Session"
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White)
      )
    },
    bottomBar = {
      val currentItem = uiState.currentQuestion
      if (!uiState.isLoading && !uiState.isSessionCompleted && currentItem != null) {
        Surface(color = Color.White, shadowElevation = 6.dp) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .windowInsetsPadding(WindowInsets.navigationBars)
              .padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            if (uiState.currentIndex > 0) {
              OutlinedButton(
                onClick = { mcqViewModel.previousQuestion() },
                modifier = Modifier
                  .height(48.dp)
                  .testTag("tech_mcq_prev_button")
              ) {
                Text("Prev")
              }
            }
            if (!uiState.isAnswerSubmitted) {
              Button(
                onClick = { mcqViewModel.submitAnswer() },
                enabled = uiState.canSubmit,
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("tech_mcq_submit_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
              ) {
                Text("Submit Answer")
              }
            } else {
              Button(
                onClick = {
                  val isLast = uiState.currentIndex + 1 >= uiState.questions.size
                  if (isLast && uiState.sessionAttemptedCount > 0) {
                    onRecordSessionScore(
                      uiState.selectedSubjectId,
                      uiState.selectedSubject?.name ?: "Technical MCQ Bank",
                      uiState.sessionCorrectCount,
                      uiState.sessionAttemptedCount
                    )
                  }
                  mcqViewModel.nextQuestion()
                },
                modifier = Modifier
                  .weight(1f)
                  .height(48.dp)
                  .testTag("tech_mcq_next_button"),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB))
              ) {
                val isLast = uiState.currentIndex + 1 >= uiState.questions.size
                Text(if (isLast) "Finish Session" else "Next Question")
              }
            }
          }
        }
      }
    }
  ) { paddingValues ->
    when {
      uiState.isLoading -> {
        Box(
          modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues),
          contentAlignment = Alignment.Center
        ) {
          CircularProgressIndicator(color = Color(0xFF2563EB))
        }
      }

      uiState.isSessionCompleted && uiState.questions.isNotEmpty() -> {
        TechnicalMcqSummaryView(
          uiState = uiState,
          onRestart = { mcqViewModel.resetSession() },
          onBack = onNavigateBack,
          modifier = Modifier.padding(paddingValues)
        )
      }

      else -> {
        val currentItem = uiState.currentQuestion
        LazyColumn(
          modifier = Modifier
            .fillMaxSize()
            .padding(paddingValues)
            .testTag("tech_mcq_list"),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          // Search Bar
          item {
            OutlinedTextField(
              value = uiState.searchQuery,
              onValueChange = { mcqViewModel.onSearchQueryChanged(it) },
              placeholder = { Text("Search AI, Linux, C++, Python, Java questions...") },
              leadingIcon = {
                Icon(imageVector = Icons.Default.Search, contentDescription = null)
              },
              trailingIcon = {
                if (uiState.searchQuery.isNotEmpty()) {
                  IconButton(onClick = { mcqViewModel.onSearchQueryChanged("") }) {
                    Icon(imageVector = Icons.Default.Close, contentDescription = "Clear search")
                  }
                }
              },
              singleLine = true,
              shape = RoundedCornerShape(14.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("tech_mcq_search_input")
            )
          }

          // Subject Filter Chips
          item {
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
            ) {
              FilterChip(
                selected = uiState.selectedSubjectId == null,
                onClick = { mcqViewModel.selectSubject(null) },
                label = { Text("All Subjects") },
                shape = RoundedCornerShape(18.dp),
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = Color(0xFFEBF3FE),
                  selectedLabelColor = Color(0xFF1D4ED8)
                ),
                modifier = Modifier.testTag("subject_filter_all")
              )
              uiState.subjects.forEach { subject ->
                val count = uiState.subjectStatsById[subject.id]?.totalQuestions ?: 0
                FilterChip(
                  selected = uiState.selectedSubjectId == subject.id,
                  onClick = { mcqViewModel.selectSubject(subject.id) },
                  label = { Text("${subject.categoryTag} ($count)") },
                  shape = RoundedCornerShape(18.dp),
                  colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = Color(0xFFEBF3FE),
                    selectedLabelColor = Color(0xFF1D4ED8)
                  ),
                  modifier = Modifier.testTag("subject_filter_${subject.id}")
                )
              }
            }
          }

          // Difficulty & Bookmark Filter Chips
          item {
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
            ) {
              FilterChip(
                selected = uiState.selectedDifficulty == null,
                onClick = { mcqViewModel.selectDifficulty(null) },
                label = { Text("All Levels") },
                modifier = Modifier.testTag("difficulty_filter_all")
              )
              McqDifficulty.entries.forEach { diff ->
                FilterChip(
                  selected = uiState.selectedDifficulty == diff,
                  onClick = { mcqViewModel.selectDifficulty(diff) },
                  label = { Text(diff.label) },
                  modifier = Modifier.testTag("difficulty_filter_${diff.name}")
                )
              }
              FilterChip(
                selected = uiState.bookmarkedOnly,
                onClick = { mcqViewModel.toggleBookmarkedOnly() },
                label = { Text("Bookmarked") },
                leadingIcon = {
                  Icon(
                    imageVector = if (uiState.bookmarkedOnly) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                  )
                },
                modifier = Modifier.testTag("bookmark_filter_chip")
              )
            }
          }

          if (currentItem == null) {
            item {
              Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(
                  modifier = Modifier.padding(24.dp),
                  horizontalAlignment = Alignment.CenterHorizontally,
                  verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                  Text(
                    text = "No matching MCQs found",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                  )
                  Text(
                    text = "Adjust your filters or add a new technical MCQ to this repository.",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF64748B)
                  )
                  Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { mcqViewModel.clearAllFilters() }) {
                      Text("Reset Filters")
                    }
                    Button(onClick = { mcqViewModel.openCreateDialog() }) {
                      Text("Add MCQ")
                    }
                  }
                }
              }
            }
          } else {
            val total = uiState.questions.size
            val progress = (uiState.currentIndex + 1).toFloat() / total.toFloat()

            item {
              Column {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween
                ) {
                  Text(
                    text = "Question ${uiState.currentIndex + 1} of $total",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF2563EB)
                  )
                  Text(
                    text = "Accuracy: ${uiState.sessionAccuracyPercent}%",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold,
                    color = PbrainEmeraldTertiary
                  )
                }
                Spacer(modifier = Modifier.height(6.dp))
                LinearProgressIndicator(
                  progress = { progress },
                  modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp)),
                  color = Color(0xFF2563EB),
                  trackColor = Color(0xFFE2E8F0)
                )
              }
            }

            item {
              TechnicalMcqQuestionCard(
                item = currentItem,
                onToggleBookmark = {
                  mcqViewModel.toggleBookmark(
                    questionId = currentItem.question.id,
                    currentlyBookmarked = currentItem.question.isBookmarked
                  )
                },
                onEdit = { mcqViewModel.openEditDialog(currentItem) },
                onDelete = { mcqViewModel.deleteQuestion(currentItem.question.id) }
              )
            }

            val code = currentItem.question.codeSnippet
            if (!code.isNullOrBlank()) {
              item {
                CodeSnippetView(code = code)
              }
            }

            val result = uiState.lastAnswerResult
            if (uiState.isAnswerSubmitted && result != null) {
              item {
                Card(
                  shape = RoundedCornerShape(14.dp),
                  colors = CardDefaults.cardColors(
                    containerColor = if (result.isCorrect) Color(0xFFECFDF5) else Color(0xFFFEF2F2)
                  ),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tech_mcq_explanation_card")
                ) {
                  Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(
                        imageVector = if (result.isCorrect) Icons.Default.CheckCircle else Icons.Default.Info,
                        contentDescription = null,
                        tint = if (result.isCorrect) Color(0xFF059669) else Color(0xFFDC2626),
                        modifier = Modifier.size(18.dp)
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = if (result.isCorrect) "Correct Answer" else "Review Explanation",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F172A)
                      )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                      text = result.explanation,
                      style = MaterialTheme.typography.bodyMedium,
                      color = Color(0xFF334155)
                    )
                  }
                }
              }
            }

            itemsIndexed(currentItem.sortedOptions) { index, option ->
              TechnicalMcqOptionCard(
                index = index,
                option = option,
                isSelected = uiState.selectedOptionIndex == index,
                isSubmitted = uiState.isAnswerSubmitted,
                onSelect = { mcqViewModel.selectOption(index) }
              )
            }

            item { Spacer(modifier = Modifier.height(20.dp)) }
          }
        }
      }
    }
  }
}

@Composable
private fun TechnicalMcqQuestionCard(
  item: McqQuestionWithOptions,
  onToggleBookmark: () -> Unit,
  onEdit: () -> Unit,
  onDelete: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("tech_mcq_question_card")
  ) {
    Column(modifier = Modifier.padding(16.dp)) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFE0ECFF)
          ) {
            Text(
              text = item.subject?.categoryTag ?: item.question.subjectId,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF1D4ED8),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFF1F5F9)
          ) {
            Text(
              text = item.question.difficulty.label,
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF475569),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
            )
          }
        }

        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = onToggleBookmark,
            modifier = Modifier.testTag("tech_mcq_bookmark_button")
          ) {
            Icon(
              imageVector = if (item.question.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
              contentDescription = if (item.question.isBookmarked) "Remove bookmark" else "Bookmark question",
              tint = if (item.question.isBookmarked) Color(0xFFD97706) else Color(0xFF64748B)
            )
          }
          IconButton(
            onClick = onEdit,
            modifier = Modifier.testTag("tech_mcq_edit_button")
          ) {
            Icon(
              imageVector = Icons.Default.Edit,
              contentDescription = "Edit question",
              tint = Color(0xFF475569)
            )
          }
          if (item.question.isUserCreated) {
            IconButton(
              onClick = onDelete,
              modifier = Modifier.testTag("tech_mcq_delete_button")
            ) {
              Icon(
                imageVector = Icons.Default.DeleteOutline,
                contentDescription = "Delete question",
                tint = Color(0xFFDC2626)
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(8.dp))
      Text(
        text = item.question.prompt,
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A)
      )

      if (item.question.timesAttempted > 0) {
        Spacer(modifier = Modifier.height(8.dp))
        Text(
          text = "Attempted ${item.question.timesAttempted}x • ${item.accuracyPercent}% accuracy",
          style = MaterialTheme.typography.labelSmall,
          color = Color(0xFF64748B)
        )
      }
    }
  }
}

@Composable
private fun TechnicalMcqOptionCard(
  index: Int,
  option: McqOptionEntity,
  isSelected: Boolean,
  isSubmitted: Boolean,
  onSelect: () -> Unit
) {
  val bgColor = when {
    isSubmitted && option.isCorrect -> Color(0xFFECFDF5)
    isSubmitted && isSelected && !option.isCorrect -> Color(0xFFFEF2F2)
    isSelected -> Color(0xFFEFF6FF)
    else -> Color.White
  }
  val borderColor = when {
    isSubmitted && option.isCorrect -> Color(0xFF059669)
    isSubmitted && isSelected && !option.isCorrect -> Color(0xFFDC2626)
    isSelected -> Color(0xFF2563EB)
    else -> Color(0xFFE2E8F0)
  }

  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = bgColor),
    border = BorderStroke(if (isSelected || (isSubmitted && option.isCorrect)) 1.5.dp else 1.dp, borderColor),
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(14.dp))
      .clickable(enabled = !isSubmitted) { onSelect() }
      .testTag("tech_mcq_option_$index")
  ) {
    Row(
      modifier = Modifier.padding(14.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      RadioButton(
        selected = isSelected,
        onClick = if (!isSubmitted) onSelect else null
      )
      Spacer(modifier = Modifier.width(8.dp))
      Text(
        text = option.optionText,
        style = MaterialTheme.typography.bodyMedium,
        color = Color(0xFF0F172A),
        fontWeight = if (isSelected || (isSubmitted && option.isCorrect)) FontWeight.SemiBold else FontWeight.Normal,
        modifier = Modifier.weight(1f)
      )
    }
  }
}

@Composable
private fun TechnicalMcqSummaryView(
  uiState: TechnicalMcqUiState,
  onRestart: () -> Unit,
  onBack: () -> Unit,
  modifier: Modifier = Modifier
) {
  Column(
    modifier = modifier
      .fillMaxSize()
      .padding(24.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Card(
      shape = RoundedCornerShape(20.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Text(
          text = "Session Complete",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold
        )
        Text(
          text = "Score: ${uiState.sessionCorrectCount} / ${uiState.sessionAttemptedCount} (${uiState.sessionAccuracyPercent}%)",
          style = MaterialTheme.typography.titleMedium,
          color = Color(0xFF2563EB),
          fontWeight = FontWeight.SemiBold
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          OutlinedButton(
            onClick = onBack,
            modifier = Modifier.weight(1f)
          ) {
            Text("Back")
          }
          Button(
            onClick = onRestart,
            modifier = Modifier.weight(1f)
          ) {
            Text("Practice Again")
          }
        }
      }
    }
  }
}

@Composable
private fun TechnicalMcqEditorDialog(
  subjects: List<TechnicalSubjectEntity>,
  defaultSubjectId: String,
  editingQuestion: McqQuestionWithOptions?,
  errorMessage: String?,
  onDismiss: () -> Unit,
  onSave: (
    subjectId: String,
    prompt: String,
    codeSnippet: String?,
    options: List<String>,
    correctIndex: Int,
    explanation: String,
    difficulty: McqDifficulty
  ) -> Unit
) {
  var selectedSubjectId by remember(editingQuestion) {
    mutableStateOf(editingQuestion?.question?.subjectId ?: defaultSubjectId)
  }
  var selectedDifficulty by remember(editingQuestion) {
    mutableStateOf(editingQuestion?.question?.difficulty ?: McqDifficulty.MEDIUM)
  }
  var prompt by remember(editingQuestion) {
    mutableStateOf(editingQuestion?.question?.prompt ?: "")
  }
  var codeSnippet by remember(editingQuestion) {
    mutableStateOf(editingQuestion?.question?.codeSnippet ?: "")
  }
  var opt0 by remember(editingQuestion) {
    mutableStateOf(editingQuestion?.sortedOptions?.getOrNull(0)?.optionText ?: "")
  }
  var opt1 by remember(editingQuestion) {
    mutableStateOf(editingQuestion?.sortedOptions?.getOrNull(1)?.optionText ?: "")
  }
  var opt2 by remember(editingQuestion) {
    mutableStateOf(editingQuestion?.sortedOptions?.getOrNull(2)?.optionText ?: "")
  }
  var opt3 by remember(editingQuestion) {
    mutableStateOf(editingQuestion?.sortedOptions?.getOrNull(3)?.optionText ?: "")
  }
  var correctIndex by remember(editingQuestion) {
    mutableIntStateOf((editingQuestion?.correctOptionIndex ?: 0).coerceAtLeast(0))
  }
  var explanation by remember(editingQuestion) {
    mutableStateOf(editingQuestion?.question?.explanation ?: "")
  }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = {
      Text(
        text = if (editingQuestion == null) "Add Technical MCQ" else "Edit Technical MCQ",
        fontWeight = FontWeight.Bold
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        if (!errorMessage.isNullOrBlank()) {
          Text(
            text = errorMessage,
            color = Color(0xFFDC2626),
            style = MaterialTheme.typography.bodySmall
          )
        }

        Text("Subject", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Row(
          modifier = Modifier.horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          subjects.forEach { subject ->
            FilterChip(
              selected = selectedSubjectId == subject.id,
              onClick = { selectedSubjectId = subject.id },
              label = { Text(subject.categoryTag) }
            )
          }
        }

        Text("Difficulty", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          McqDifficulty.entries.forEach { diff ->
            FilterChip(
              selected = selectedDifficulty == diff,
              onClick = { selectedDifficulty = diff },
              label = { Text(diff.label) }
            )
          }
        }

        OutlinedTextField(
          value = prompt,
          onValueChange = { prompt = it },
          label = { Text("Question Prompt") },
          modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
          value = codeSnippet,
          onValueChange = { codeSnippet = it },
          label = { Text("Code / Command Snippet (optional)") },
          modifier = Modifier.fillMaxWidth()
        )

        listOf(
          0 to (opt0 to { v: String -> opt0 = v }),
          1 to (opt1 to { v: String -> opt1 = v }),
          2 to (opt2 to { v: String -> opt2 = v }),
          3 to (opt3 to { v: String -> opt3 = v })
        ).forEach { (idx, pair) ->
          Row(verticalAlignment = Alignment.CenterVertically) {
            RadioButton(
              selected = correctIndex == idx,
              onClick = { correctIndex = idx }
            )
            OutlinedTextField(
              value = pair.first,
              onValueChange = pair.second,
              label = { Text("Option ${idx + 1}") },
              singleLine = true,
              modifier = Modifier.weight(1f)
            )
          }
        }

        OutlinedTextField(
          value = explanation,
          onValueChange = { explanation = it },
          label = { Text("Explanation") },
          modifier = Modifier.fillMaxWidth()
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            selectedSubjectId,
            prompt,
            codeSnippet,
            listOf(opt0, opt1, opt2, opt3),
            correctIndex,
            explanation,
            selectedDifficulty
          )
        }
      ) {
        Text("Save")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) {
        Text("Cancel")
      }
    }
  )
}
