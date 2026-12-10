package com.example.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AiLesson
import com.example.model.AiLevel
import com.example.model.AiModule
import com.example.ui.components.PbrainSearchBar
import com.example.ui.viewmodel.AiCourseUiState
import com.example.ui.viewmodel.AiCourseViewModel

@Composable
fun AiLessonsTab(
  viewModel: AiCourseViewModel,
  uiState: AiCourseUiState,
  modifier: Modifier = Modifier
) {
  val query = uiState.lessonSearchQuery.trim().lowercase()
  val filteredLessons = remember(
    query,
    uiState.selectedLessonModule,
    uiState.selectedLessonLevel,
    uiState.bookmarkedOnlyFilter,
    uiState.progress.bookmarkedLessonIds,
    viewModel.allLessons
  ) {
    when {
      query.isNotEmpty() -> {
        viewModel.allLessons.filter { lesson ->
          lesson.topicName.lowercase().contains(query) ||
            lesson.introduction.lowercase().contains(query) ||
            lesson.definition.lowercase().contains(query) ||
            lesson.detailedExplanation.lowercase().contains(query) ||
            lesson.module.title.lowercase().contains(query) ||
            lesson.number.toString() == query
        }
      }
      uiState.bookmarkedOnlyFilter -> {
        viewModel.allLessons.filter { uiState.progress.bookmarkedLessonIds.contains(it.id) }
      }
      uiState.selectedLessonModule != null -> {
        viewModel.allLessons.filter { it.module == uiState.selectedLessonModule }
      }
      uiState.selectedLessonLevel != null -> {
        viewModel.allLessons.filter { it.level == uiState.selectedLessonLevel }
      }
      else -> viewModel.allLessons
    }
  }

  val activeLesson: AiLesson? = filteredLessons.find { it.id == uiState.selectedLessonId }
    ?: filteredLessons.firstOrNull()

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 8.dp)
      .testTag("ai_lessons_scroll"),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    PbrainSearchBar(
      query = uiState.lessonSearchQuery,
      onQueryChange = { viewModel.onLessonSearchChanged(it) },
      placeholderText = "Search ${viewModel.allLessons.size} AI topics (e.g. Transformer, RAG, CNN, A*)...",
      modifier = Modifier.testTag("ai_lessons_search")
    )

    // Level + Bookmarks Filter Chips
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .testTag("ai_lesson_level_chips"),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FilterChip(
        selected = query.isEmpty() && !uiState.bookmarkedOnlyFilter && uiState.selectedLessonModule == null && uiState.selectedLessonLevel == null,
        onClick = { viewModel.selectLessonLevel(null); viewModel.selectLessonModule(null) },
        label = { Text("All (${viewModel.allLessons.size})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = Color(0xFFFEF3C7),
          selectedLabelColor = Color(0xFFB45309)
        ),
        modifier = Modifier.testTag("ai_level_all")
      )
      FilterChip(
        selected = query.isEmpty() && uiState.bookmarkedOnlyFilter,
        onClick = { viewModel.toggleBookmarkedOnlyFilter() },
        leadingIcon = {
          Icon(
            imageVector = Icons.Default.Bookmark,
            contentDescription = "Bookmarked filter",
            tint = if (uiState.bookmarkedOnlyFilter) Color(0xFFB45309) else Color(0xFF64748B),
            modifier = Modifier.size(16.dp)
          )
        },
        label = {
          Text(
            "Saved (${uiState.progress.bookmarkedLessonIds.size})",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold
          )
        },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = Color(0xFFFEF3C7),
          selectedLabelColor = Color(0xFFB45309)
        ),
        modifier = Modifier.testTag("ai_filter_bookmarked")
      )
      AiLevel.entries.forEach { level ->
        val selected = query.isEmpty() && !uiState.bookmarkedOnlyFilter && uiState.selectedLessonLevel == level && uiState.selectedLessonModule == null
        val done = viewModel.completedLessonsCountForLevel(level)
        val total = viewModel.totalLessonsForLevel(level)
        FilterChip(
          selected = selected,
          onClick = { viewModel.selectLessonLevel(level) },
          label = { Text("${level.label} ($done/$total)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFFFEF3C7),
            selectedLabelColor = Color(0xFFB45309)
          ),
          modifier = Modifier.testTag("ai_level_${level.name.lowercase()}")
        )
      }
    }

    // 15-Module Selector Chips
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .testTag("ai_lesson_module_chips"),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      AiModule.entries.forEach { mod ->
        val selected = query.isEmpty() && !uiState.bookmarkedOnlyFilter && uiState.selectedLessonModule == mod
        FilterChip(
          selected = selected,
          onClick = { viewModel.selectLessonModule(mod) },
          label = { Text(mod.shortLabel, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFF1E1B4B),
            selectedLabelColor = Color.White
          ),
          modifier = Modifier.testTag("ai_module_chip_${mod.number}")
        )
      }
    }

    if (filteredLessons.isEmpty() || activeLesson == null) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth().testTag("ai_lessons_empty_card")
      ) {
        val emptyMsg = if (uiState.bookmarkedOnlyFilter && query.isEmpty()) {
          "You have not bookmarked any AI topics yet. Tap the bookmark icon on any topic to save it here."
        } else {
          "No AI topics matched \"${uiState.lessonSearchQuery}\". Clear search to browse all ${viewModel.allLessons.size} topics."
        }
        Text(
          text = emptyMsg,
          fontSize = 13.5.sp,
          color = Color(0xFF64748B),
          modifier = Modifier.padding(16.dp)
        )
      }
    } else {
      // Topic Selector Chips
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .testTag("ai_lesson_topic_chips"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        filteredLessons.forEach { lesson ->
          val selected = lesson.id == activeLesson.id
          val done = uiState.progress.completedLessonIds.contains(lesson.id)
          val bookmarked = uiState.progress.bookmarkedLessonIds.contains(lesson.id)
          FilterChip(
            selected = selected,
            onClick = { viewModel.selectLesson(lesson.id) },
            leadingIcon = when {
              done -> {
                {
                  Icon(
                    Icons.Default.CheckCircle,
                    contentDescription = "Completed",
                    tint = if (selected) Color.White else Color(0xFF059669),
                    modifier = Modifier.size(16.dp)
                  )
                }
              }
              bookmarked -> {
                {
                  Icon(
                    Icons.Default.Bookmark,
                    contentDescription = "Bookmarked",
                    tint = if (selected) Color.White else Color(0xFFD97706),
                    modifier = Modifier.size(15.dp)
                  )
                }
              }
              else -> null
            },
            label = { Text("${lesson.number}. ${lesson.topicName}", fontSize = 12.sp) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = Color(0xFFD97706),
              selectedLabelColor = Color.White
            ),
            modifier = Modifier.testTag("ai_topic_${lesson.id}")
          )
        }
      }

      AiLessonDetailCard(
        lesson = activeLesson,
        viewModel = viewModel,
        uiState = uiState
      )

      // Previous / Next Lesson Navigation Buttons
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        OutlinedButton(
          onClick = { viewModel.openPreviousLesson() },
          enabled = viewModel.hasPreviousLesson(activeLesson.id),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f).testTag("ai_prev_lesson_button")
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Previous Topic", fontSize = 12.5.sp)
        }
        Button(
          onClick = { viewModel.openNextLesson() },
          enabled = viewModel.hasNextLesson(activeLesson.id),
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier.weight(1f).testTag("ai_next_lesson_button")
        ) {
          Text("Next Topic", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
          Spacer(modifier = Modifier.width(4.dp))
          Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}
