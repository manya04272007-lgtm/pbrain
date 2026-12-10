package com.example.ui.screens.cybersecurity

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.CyberLevel
import com.example.model.CyberQaItem
import com.example.ui.viewmodel.CyberSecurityUiState
import com.example.ui.viewmodel.CyberSecurityViewModel

@Composable
fun CyberQuizTab(
  viewModel: CyberSecurityViewModel,
  uiState: CyberSecurityUiState
) {
  val questions = remember(uiState.selectedQuizLevel, uiState.selectedQuizTopicTag) {
    viewModel.filteredQuizQuestions(uiState.selectedQuizLevel, uiState.selectedQuizTopicTag)
  }
  val safeIndex = uiState.currentQuizIndex.coerceIn(0, (questions.size - 1).coerceAtLeast(0))
  val currentQuestion = questions.getOrNull(safeIndex)
  val totalAnswered = uiState.quizSubmittedIds.size
  val totalCorrect = viewModel.quizQuestions.count { q ->
    uiState.quizSubmittedIds.contains(q.id) && uiState.quizSelections[q.id] == q.correctIndex
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("cyber_quiz_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      CyberSectionCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column {
            Text(
              text = "Cyber Security Quiz Zone",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold
            )
            Text(
              text = "Score: $totalCorrect / $totalAnswered answered • Best: ${uiState.progress.bestQuizPercent}%",
              style = MaterialTheme.typography.bodySmall,
              color = CyberAccentBlue
            )
          }
          OutlinedButton(
            onClick = viewModel::retakeQuiz,
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_quiz_retake_button")
          ) { Text("Retake") }
        }
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          FilterChip(
            selected = uiState.selectedQuizLevel == null,
            onClick = { viewModel.selectQuizLevel(null) },
            label = { Text("All (${viewModel.quizQuestions.size})") }
          )
          CyberLevel.entries.forEach { level ->
            FilterChip(
              selected = uiState.selectedQuizLevel == level,
              onClick = { viewModel.selectQuizLevel(level) },
              label = { Text(level.label) }
            )
          }
        }
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          FilterChip(
            selected = uiState.selectedQuizTopicTag == null,
            onClick = { viewModel.selectQuizTopicTag(null) },
            label = { Text("All Topics") },
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_quiz_topic_all")
          )
          viewModel.quizTopics.forEach { topic ->
            FilterChip(
              selected = uiState.selectedQuizTopicTag == topic,
              onClick = { viewModel.selectQuizTopicTag(topic) },
              label = { Text(topic) },
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("cyber_quiz_topic_${topic.lowercase().replace(" ", "_")}")
            )
          }
        }
      }
    }

    if (currentQuestion != null) {
      val selectedOption = uiState.quizSelections[currentQuestion.id]
      val isSubmitted = uiState.quizSubmittedIds.contains(currentQuestion.id)
      val isCorrect = selectedOption == currentQuestion.correctIndex

      item(key = currentQuestion.id) {
        CyberSectionCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Question ${safeIndex + 1} of ${questions.size} • ${currentQuestion.topicTag}",
              style = MaterialTheme.typography.labelMedium,
              color = CyberAccentPrimary,
              fontWeight = FontWeight.Bold
            )
            CyberLevelBadge(currentQuestion.level)
          }
          Text(
            text = currentQuestion.question,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold
          )

          currentQuestion.options.forEachIndexed { idx, optText ->
            val letter = listOf("A", "B", "C", "D").getOrElse(idx) { "${idx + 1}" }
            val chosen = selectedOption == idx
            val borderColor = when {
              isSubmitted && idx == currentQuestion.correctIndex -> CyberSuccessGreen
              isSubmitted && chosen && idx != currentQuestion.correctIndex -> CyberErrorRed
              chosen -> CyberAccentBlue
              else -> MaterialTheme.colorScheme.outlineVariant
            }
            Surface(
              shape = RoundedCornerShape(10.dp),
              border = BorderStroke(1.dp, borderColor),
              color = MaterialTheme.colorScheme.surface,
              modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 48.dp)
                .selectable(
                  selected = chosen,
                  enabled = !isSubmitted,
                  role = Role.RadioButton,
                  onClick = { viewModel.selectQuizOption(currentQuestion.id, idx) }
                )
                .testTag("cyber_quiz_option_$idx")
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                RadioButton(selected = chosen, onClick = null)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "$letter. $optText", style = MaterialTheme.typography.bodySmall)
              }
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedButton(
              onClick = { viewModel.setQuizQuestionIndex(safeIndex - 1) },
              enabled = safeIndex > 0,
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("cyber_quiz_prev_btn")
            ) { Text("Prev") }

            Button(
              onClick = { viewModel.submitQuizAnswer(currentQuestion.id) },
              enabled = !isSubmitted && selectedOption != null,
              colors = ButtonDefaults.buttonColors(containerColor = CyberAccentPrimary),
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .testTag("cyber_quiz_submit_btn")
            ) { Text(if (isSubmitted) "Submitted" else "Check Answer") }

            OutlinedButton(
              onClick = { viewModel.setQuizQuestionIndex(safeIndex + 1) },
              enabled = safeIndex < questions.lastIndex,
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("cyber_quiz_next_btn")
            ) { Text("Next") }
          }

          if (isSubmitted) {
            val correctLetter = listOf("A", "B", "C", "D").getOrElse(currentQuestion.correctIndex) { "" }
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = if (isCorrect) Color(0xFFECFDF5) else Color(0xFFFEF2F2),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("cyber_quiz_explanation_card")
            ) {
              Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                  text = if (isCorrect) "Correct! ($correctLetter)" else "Incorrect — Correct Answer: $correctLetter",
                  style = MaterialTheme.typography.labelMedium,
                  fontWeight = FontWeight.Bold,
                  color = if (isCorrect) CyberSuccessGreen else CyberErrorRed
                )
                Text(text = currentQuestion.explanation, style = MaterialTheme.typography.bodySmall)
              }
            }
          }
        }
      }
    }
  }
}

@Composable
fun CyberNotesTab(
  viewModel: CyberSecurityViewModel,
  uiState: CyberSecurityUiState
) {
  val filteredNotes = remember(uiState.progress.notes, uiState.notesSearchQuery) {
    val q = uiState.notesSearchQuery.trim().lowercase()
    uiState.progress.notes.filter {
      q.isEmpty() || it.title.lowercase().contains(q) || it.content.lowercase().contains(q) || it.tag.lowercase().contains(q)
    }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("cyber_notes_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        OutlinedTextField(
          value = uiState.notesSearchQuery,
          onValueChange = viewModel::updateNotesSearch,
          label = { Text("Search saved notes") },
          leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
          singleLine = true,
          modifier = Modifier.weight(1f)
        )
        Button(
          onClick = viewModel::openNewNoteDialog,
          colors = ButtonDefaults.buttonColors(containerColor = CyberAccentPrimary),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("cyber_new_note_btn")
        ) {
          Icon(Icons.Default.Add, contentDescription = "Add Note")
          Text("Add")
        }
      }
    }

    if (filteredNotes.isEmpty()) {
      item {
        CyberSectionCard {
          Text(
            text = "No Cyber Security Notes Yet",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold
          )
          Text(
            text = "Save hardening commands, port reminders, TLS checklists, and study summaries right here.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    } else {
      items(filteredNotes, key = { it.id }) { note ->
        CyberSectionCard {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Text(text = note.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
              Text(
                text = if (note.isPinned) "${note.tag} • Pinned" else note.tag,
                style = MaterialTheme.typography.labelSmall,
                color = CyberAccentBlue
              )
            }
            Row {
              IconButton(
                onClick = { viewModel.togglePinNote(note.id) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
              ) {
                Icon(
                  Icons.Default.PushPin,
                  contentDescription = "Pin Note",
                  tint = if (note.isPinned) CyberWarnAmber else MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              IconButton(
                onClick = { viewModel.openEditNoteDialog(note.id) },
                modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
              ) {
                Icon(Icons.Default.Edit, contentDescription = "Edit Note")
              }
              IconButton(
                onClick = { viewModel.deleteNote(note.id) },
                modifier = Modifier
                  .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                  .testTag("cyber_delete_note_${note.id}")
              ) {
                Icon(Icons.Default.Delete, contentDescription = "Delete Note", tint = CyberErrorRed)
              }
            }
          }
          Text(text = note.content, style = MaterialTheme.typography.bodySmall)
        }
      }
    }
  }

  if (uiState.showNoteEditorDialog) {
    AlertDialog(
      onDismissRequest = viewModel::dismissNoteDialog,
      title = { Text(if (uiState.editingNoteId == null) "New Security Note" else "Edit Note") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = uiState.noteTitleDraft,
            onValueChange = { viewModel.updateNoteDraft(title = it) },
            label = { Text("Title") },
            singleLine = true,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("cyber_note_title_input")
          )
          OutlinedTextField(
            value = uiState.noteTagDraft,
            onValueChange = { viewModel.updateNoteDraft(tag = it) },
            label = { Text("Topic Tag (e.g., Linux, TLS, AppSec)") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
          )
          OutlinedTextField(
            value = uiState.noteContentDraft,
            onValueChange = { viewModel.updateNoteDraft(content = it) },
            label = { Text("Notes Content") },
            minLines = 3,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("cyber_note_content_input")
          )
        }
      },
      confirmButton = {
        Button(
          onClick = viewModel::saveNoteDraft,
          modifier = Modifier.testTag("cyber_note_save_btn")
        ) { Text("Save") }
      },
      dismissButton = {
        TextButton(onClick = viewModel::dismissNoteDialog) { Text("Cancel") }
      }
    )
  }
}

@Composable
fun CyberQaZoneTab(
  isViva: Boolean,
  items: List<CyberQaItem>,
  reviewedIds: Set<String>,
  expandedIds: Set<String>,
  searchQuery: String,
  onSearchChange: (String) -> Unit,
  onToggleExpand: (String) -> Unit,
  onToggleReviewed: (String) -> Unit,
  selectedCategory: String = "All",
  onSelectCategory: (String) -> Unit = {}
) {
  val categories = remember(items) { listOf("All") + items.map { it.category }.distinct() }
  val activeCategory = if (selectedCategory in categories) selectedCategory else "All"
  val filtered = remember(items, searchQuery, activeCategory) {
    val q = searchQuery.trim().lowercase()
    items.filter {
      val catOk = activeCategory == "All" || it.category == activeCategory
      val queryOk = q.isEmpty() || it.question.lowercase().contains(q) || it.answer.lowercase().contains(q) || it.category.lowercase().contains(q)
      catOk && queryOk
    }
  }

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag(if (isViva) "cyber_viva_list" else "cyber_interview_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      OutlinedTextField(
        value = searchQuery,
        onValueChange = onSearchChange,
        label = { Text(if (isViva) "Search Viva Questions" else "Search Interview Questions") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
      )
      Spacer(modifier = Modifier.height(8.dp))
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        categories.forEach { cat ->
          FilterChip(
            selected = activeCategory == cat,
            onClick = { onSelectCategory(cat) },
            label = { Text(cat) },
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_qa_cat_${cat.lowercase().replace(" ", "_")}")
          )
        }
      }
    }
    items(filtered, key = { it.id }) { qa ->
      val expanded = expandedIds.contains(qa.id)
      val reviewed = reviewedIds.contains(qa.id)
      CyberSectionCard {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { onToggleExpand(qa.id) },
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
              CyberLevelBadge(qa.level)
              Text(qa.category, style = MaterialTheme.typography.labelSmall, color = CyberAccentBlue, fontWeight = FontWeight.SemiBold)
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
              text = "Q${qa.number}. ${qa.question}",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold
            )
          }
          Icon(
            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = if (expanded) "Collapse answer" else "Expand answer"
          )
        }
        if (expanded) {
          Text(text = qa.answer, style = MaterialTheme.typography.bodySmall)
          Text(
            text = "Key Takeaway: ${qa.keyTakeaway}",
            style = MaterialTheme.typography.labelSmall,
            color = CyberAccentPrimary,
            fontWeight = FontWeight.SemiBold
          )
          OutlinedButton(
            onClick = { onToggleReviewed(qa.id) },
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_qa_reviewed_${qa.id}")
          ) {
            Text(if (reviewed) "Reviewed ✓" else "Mark Reviewed")
          }
        }
      }
    }
  }
}

@Composable
fun CyberProgressTrackerTab(
  viewModel: CyberSecurityViewModel,
  uiState: CyberSecurityUiState
) {
  var showResetDialog by remember { mutableStateOf(false) }
  val progress = uiState.progress
  val overall = viewModel.overallCompletionPercent(progress)
  val metrics = listOf(
    Triple("Concepts & Fundamentals", progress.completedConceptIds.size, viewModel.concepts.size),
    Triple("Cyber Security Tools", progress.completedToolIds.size, viewModel.tools.size),
    Triple("Linux Security Guides", progress.completedLinuxIds.size, viewModel.linuxGuides.size),
    Triple("Networking Basics", progress.completedNetworkIds.size, viewModel.networkTopics.size),
    Triple("Cryptography Modules", progress.completedCryptoIds.size, viewModel.cryptoConcepts.size),
    Triple("Python Security Labs", progress.completedPythonLabIds.size, viewModel.pythonLabs.size),
    Triple("Practice Drills", progress.solvedPracticeIds.size, viewModel.practiceChallenges.size),
    Triple("Quiz Questions Answered", progress.quizSubmittedIds.size, viewModel.quizQuestions.size),
    Triple("Viva Questions Reviewed", progress.reviewedVivaIds.size, viewModel.vivaQuestions.size),
    Triple("Campus Interview Q&As", progress.reviewedInterviewIds.size, viewModel.interviewQuestions.size)
  )

  LazyColumn(
    modifier = Modifier
      .fillMaxSize()
      .testTag("cyber_progress_tracker_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      CyberSectionCard {
        Text(
          text = "Overall Cyber Security Mastery: $overall%",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
          color = CyberAccentPrimary
        )
        LinearProgressIndicator(
          progress = { (overall / 100f).coerceIn(0f, 1f) },
          modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(6.dp)),
          color = CyberAccentPrimary
        )
        Text(
          text = "Best Quiz Score: ${progress.bestQuizPercent}% • Saved Study Notes: ${progress.notes.size} • Bookmarks: ${progress.bookmarkedIds.size}",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
      }
    }

    items(metrics) { (label, done, total) ->
      val ratio = if (total > 0) (done.toFloat() / total.toFloat()).coerceIn(0f, 1f) else 0f
      CyberSectionCard {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Text(text = label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
          Text(text = "$done / $total", style = MaterialTheme.typography.labelLarge, color = CyberAccentBlue, fontWeight = FontWeight.Bold)
        }
        LinearProgressIndicator(
          progress = { ratio },
          modifier = Modifier
            .fillMaxWidth()
            .height(7.dp)
            .clip(RoundedCornerShape(4.dp)),
          color = CyberAccentBlue
        )
      }
    }

    item {
      OutlinedButton(
        onClick = { showResetDialog = true },
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 48.dp)
          .testTag("cyber_reset_progress_btn")
      ) {
        Text("Reset Cyber Security Progress", color = CyberErrorRed, fontWeight = FontWeight.Bold)
      }
    }
  }

  if (showResetDialog) {
    AlertDialog(
      onDismissRequest = { showResetDialog = false },
      title = { Text("Reset Cyber Security Progress?") },
      text = { Text("This will clear your Cyber Security checklist items, solved drills, quiz history, and study notes.") },
      confirmButton = {
        Button(
          onClick = {
            viewModel.resetAllProgress()
            showResetDialog = false
          },
          colors = ButtonDefaults.buttonColors(containerColor = CyberErrorRed),
          modifier = Modifier.testTag("cyber_confirm_reset_btn")
        ) { Text("Reset All") }
      },
      dismissButton = {
        TextButton(onClick = { showResetDialog = false }) { Text("Cancel") }
      }
    )
  }
}
