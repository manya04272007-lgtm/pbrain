package com.example.ui.screens.dsa

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.dsanotes.DsaNotesRepository
import com.example.model.DsaNotesDifficultyFilter
import com.example.model.DsaNotesSubView
import com.example.model.DsaNotesTopic
import com.example.ui.viewmodel.DsaCourseViewModel
import com.example.ui.viewmodel.DsaUiState

@Composable
fun DsaNotesHubView(
  viewModel: DsaCourseViewModel,
  uiState: DsaUiState,
  modifier: Modifier = Modifier
) {
  when (uiState.notesSubView) {
    DsaNotesSubView.CATALOG -> DsaNotesCatalogView(
      viewModel = viewModel,
      uiState = uiState,
      modifier = modifier
    )
    DsaNotesSubView.TOPIC_NOTES -> DsaNotesTopicDetailView(
      topic = DsaNotesRepository.topicById(uiState.selectedNotesTopicId),
      uiState = uiState,
      viewModel = viewModel,
      modifier = modifier
    )
    DsaNotesSubView.QUESTION_DETAIL -> DsaNotesQuestionDetailView(
      question = DsaNotesRepository.questionById(uiState.selectedNotesQuestionId),
      uiState = uiState,
      viewModel = viewModel,
      modifier = modifier
    )
  }
}

@Composable
private fun DsaNotesCatalogView(
  viewModel: DsaCourseViewModel,
  uiState: DsaUiState,
  modifier: Modifier = Modifier
) {
  val topics = viewModel.allNotesTopics
  val totalQuestions = viewModel.allNotesQuestions.size
  val completedQCount = uiState.completedNotesQuestionIds.size
  val completedTopicCount = uiState.completedNotesTopicIds.size
  val bookmarkedCount = uiState.bookmarkedNotesQuestionIds.size
  val progressFraction = if (totalQuestions > 0) completedQCount.toFloat() / totalQuestions.toFloat() else 0f

  val hasActiveFilter = uiState.notesSearchQuery.isNotBlank() ||
    uiState.notesDifficultyFilter != DsaNotesDifficultyFilter.ALL ||
    uiState.notesBookmarkedOnly

  val matchingQuestions = remember(
    uiState.notesSearchQuery,
    uiState.notesDifficultyFilter,
    uiState.notesBookmarkedOnly,
    uiState.bookmarkedNotesQuestionIds
  ) {
    DsaNotesRepository.filterQuestions(
      topicId = null,
      query = uiState.notesSearchQuery,
      difficultyFilter = uiState.notesDifficultyFilter,
      bookmarkedOnly = uiState.notesBookmarkedOnly,
      bookmarkedIds = uiState.bookmarkedNotesQuestionIds
    )
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 1200.dp)
        .verticalScroll(rememberScrollState())
        .padding(16.dp)
        .testTag("dsa_notes_screen"),
      verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
      // Section Header Banner ("DSA NOTES & INTERVIEW PREPARATION")
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("dsa_notes_header_banner")
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEFF6FF)) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
              ) {
                Icon(
                  imageVector = Icons.AutoMirrored.Filled.MenuBook,
                  contentDescription = null,
                  tint = DsaAccentPrimary,
                  modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                  text = "DSA NOTES & INTERVIEW PREPARATION",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.ExtraBold,
                  color = DsaAccentPrimary
                )
              }
            }
          }

          Text(
            text = "Most Repeated DSA Interview Questions",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF0F172A)
          )
          Text(
            text = DsaNotesRepository.HOW_TO_USE_GUIDE,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            color = Color(0xFF475569)
          )
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = DsaNotesRepository.SUGGESTED_ORDER_GUIDE,
              fontSize = 11.5.sp,
              lineHeight = 16.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF1D4ED8),
              modifier = Modifier.padding(10.dp)
            )
          }
        }
      }

      // Learning Progress Tracker Card
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("dsa_notes_progress_card")
      ) {
        Column(
          modifier = Modifier.padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Interview Prep Progress: $completedQCount / $totalQuestions Questions",
              fontSize = 13.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF0F172A)
            )
            Text(
              text = "$completedTopicCount/${topics.size} Topics • $bookmarkedCount Saved",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = DsaAccentPrimary
            )
          }
          LinearProgressIndicator(
            progress = { progressFraction.coerceIn(0f, 1f) },
            modifier = Modifier
              .fillMaxWidth()
              .height(8.dp)
              .clip(RoundedCornerShape(4.dp)),
            color = DsaAccentPrimary,
            trackColor = Color(0xFFE2E8F0)
          )
        }
      }

      // Search Bar & Difficulty / Bookmark Filter Chips
      OutlinedTextField(
        value = uiState.notesSearchQuery,
        onValueChange = viewModel::updateNotesSearchQuery,
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search questions") },
        trailingIcon = {
          if (uiState.notesSearchQuery.isNotEmpty()) {
            IconButton(
              onClick = { viewModel.updateNotesSearchQuery("") },
              modifier = Modifier.defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            ) {
              Icon(Icons.Default.Clear, contentDescription = "Clear search")
            }
          }
        },
        placeholder = { Text("Search 123 questions, patterns, or topics...", fontSize = 13.sp) },
        singleLine = true,
        shape = RoundedCornerShape(14.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("dsa_notes_search_input")
      )

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        DsaNotesDifficultyFilter.entries.forEach { filter ->
          val selected = uiState.notesDifficultyFilter == filter
          FilterChip(
            selected = selected,
            onClick = { viewModel.setNotesDifficultyFilter(filter) },
            label = { Text(filter.label, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = DsaAccentPrimary,
              selectedLabelColor = Color.White
            ),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_notes_filter_${filter.name.lowercase()}")
          )
        }

        FilterChip(
          selected = uiState.notesBookmarkedOnly,
          onClick = { viewModel.toggleNotesBookmarkedOnly() },
          leadingIcon = {
            Icon(
              imageVector = Icons.Default.Bookmark,
              contentDescription = null,
              modifier = Modifier.size(16.dp)
            )
          },
          label = { Text("Bookmarked ($bookmarkedCount)", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFF1D4ED8),
            selectedLabelColor = Color.White,
            selectedLeadingIconColor = Color.White
          ),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("dsa_notes_filter_bookmarked")
        )
      }

      // Matching Questions List when searching or filtering
      if (hasActiveFilter) {
        DsaNotesSectionCard(
          title = "Matching Questions (${matchingQuestions.size})",
          accent = DsaAccentPrimary
        ) {
          if (matchingQuestions.isEmpty()) {
            Text(
              text = "No matching interview questions found. Try clearing your search or difficulty filter.",
              fontSize = 13.sp,
              color = Color(0xFF64748B)
            )
          } else {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
              matchingQuestions.forEach { question ->
                DsaNotesQuestionRowCard(
                  question = question,
                  isCompleted = uiState.completedNotesQuestionIds.contains(question.id),
                  isBookmarked = uiState.bookmarkedNotesQuestionIds.contains(question.id),
                  onOpen = { viewModel.openNotesQuestion(question.id) },
                  onToggleComplete = { viewModel.toggleNotesQuestionCompleted(question.id) },
                  onToggleBookmark = { viewModel.toggleNotesQuestionBookmarked(question.id) },
                  cardTestTag = "dsa_notes_question_row_${question.id}"
                )
              }
            }
          }
        }
      }

      // All 13 Topic Cards in Responsive Grid
      Text(
        text = "13 Structured Topics (Tap any topic for full notes, diagrams & questions)",
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.ExtraBold,
        color = Color(0xFF0F172A)
      )

      BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val columns = when {
          maxWidth >= 980.dp -> 3
          maxWidth >= 580.dp -> 2
          else -> 1
        }
        val rows = topics.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
          rows.forEach { rowTopics ->
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
              rowTopics.forEach { topic ->
                val topicQuestions = DsaNotesRepository.questionsForTopic(topic.id)
                val solvedCount = topicQuestions.count { uiState.completedNotesQuestionIds.contains(it.id) }
                DsaNotesTopicCatalogCard(
                  topic = topic,
                  questionCount = topicQuestions.size,
                  solvedCount = solvedCount,
                  isTopicCompleted = uiState.completedNotesTopicIds.contains(topic.id),
                  onClick = { viewModel.openNotesTopic(topic.id) },
                  modifier = Modifier.weight(1f)
                )
              }
              repeat(columns - rowTopics.size) {
                Spacer(modifier = Modifier.weight(1f))
              }
            }
          }
        }
      }

      // Final Checklist Before Interviews (from PDF Page 7)
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("dsa_notes_final_checklist_card")
      ) {
        Column(modifier = Modifier.padding(14.dp)) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .defaultMinSize(minHeight = 48.dp)
              .clickable { viewModel.toggleNotesChecklistExpanded() },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Final Checklist Before Interviews",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.ExtraBold,
              color = DsaAccentPrimary
            )
            Icon(
              imageVector = if (uiState.notesChecklistExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
              contentDescription = "Toggle checklist",
              tint = DsaAccentPrimary
            )
          }

          AnimatedVisibility(visible = uiState.notesChecklistExpanded) {
            Column(
              modifier = Modifier.padding(top = 6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              DsaNotesRepository.finalInterviewChecklist.forEach { item ->
                Text(
                  text = "• $item",
                  fontSize = 13.sp,
                  lineHeight = 19.sp,
                  color = Color(0xFF1E293B)
                )
              }
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun DsaNotesTopicCatalogCard(
  topic: DsaNotesTopic,
  questionCount: Int,
  solvedCount: Int,
  isTopicCompleted: Boolean,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(
      width = 1.dp,
      color = if (isTopicCompleted) Color(0xFF86EFAC) else Color(0xFFE2E8F0)
    ),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("dsa_notes_topic_card_${topic.id}")
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEFF6FF)) {
          Text(
            text = "Topic ${topic.order}",
            fontSize = 11.sp,
            fontWeight = FontWeight.ExtraBold,
            color = DsaAccentPrimary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
          )
        }
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          if (isTopicCompleted) {
            Icon(
              imageVector = Icons.Default.CheckCircle,
              contentDescription = "Topic completed",
              tint = Color(0xFF059669),
              modifier = Modifier.size(16.dp)
            )
          }
          Text(
            text = "$solvedCount/$questionCount Qs",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (solvedCount == questionCount && questionCount > 0) Color(0xFF059669) else Color(0xFF64748B)
          )
        }
      }

      Text(
        text = topic.title,
        fontSize = 15.sp,
        fontWeight = FontWeight.ExtraBold,
        color = Color(0xFF0F172A),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
      )
      Text(
        text = topic.subtitle,
        fontSize = 12.sp,
        lineHeight = 17.sp,
        color = Color(0xFF475569),
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "C • C++ • Java • Python",
          fontSize = 11.sp,
          fontWeight = FontWeight.SemiBold,
          color = DsaAccentPrimary
        )
        Icon(
          imageVector = Icons.AutoMirrored.Filled.ArrowForward,
          contentDescription = "Open ${topic.title} notes",
          tint = DsaAccentPrimary,
          modifier = Modifier.size(16.dp)
        )
      }
    }
  }
}
