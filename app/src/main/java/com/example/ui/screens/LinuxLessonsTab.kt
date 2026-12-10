package com.example.ui.screens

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LinuxLevel
import com.example.model.LinuxModule
import com.example.ui.viewmodel.LinuxCourseUiState
import com.example.ui.viewmodel.LinuxCourseViewModel

@Composable
fun LinuxLessonsTab(
  viewModel: LinuxCourseViewModel,
  uiState: LinuxCourseUiState,
  modifier: Modifier = Modifier
) {
  val filteredLessons = remember(
    viewModel.allLessons,
    uiState.lessonSearchQuery,
    uiState.selectedLessonModule,
    uiState.selectedLessonLevel,
    uiState.bookmarkedOnly,
    uiState.progress.bookmarkedLessonIds
  ) {
    val q = uiState.lessonSearchQuery.trim().lowercase()
    viewModel.allLessons.filter { lesson ->
      val matchesSearch = q.isEmpty() ||
        lesson.topicName.lowercase().contains(q) ||
        lesson.syntax.lowercase().contains(q) ||
        lesson.introduction.lowercase().contains(q) ||
        lesson.number.toString() == q
      val matchesBookmark = !uiState.bookmarkedOnly || uiState.progress.bookmarkedLessonIds.contains(lesson.id)
      val matchesFilter = if (q.isNotEmpty() || uiState.bookmarkedOnly) {
        true
      } else {
        (uiState.selectedLessonModule == null || lesson.module == uiState.selectedLessonModule) &&
          (uiState.selectedLessonLevel == null || lesson.level == uiState.selectedLessonLevel)
      }
      matchesSearch && matchesBookmark && matchesFilter
    }
  }

  val activeLesson = remember(filteredLessons, uiState.selectedLessonId) {
    filteredLessons.find { it.id == uiState.selectedLessonId }
      ?: filteredLessons.firstOrNull()
  }

  LazyColumn(
    modifier = modifier
      .fillMaxSize()
      .testTag("linux_lessons_list"),
    contentPadding = PaddingValues(16.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    item {
      OutlinedTextField(
        value = uiState.lessonSearchQuery,
        onValueChange = { viewModel.onLessonSearchChanged(it) },
        placeholder = { Text("Search 358 Linux topics, commands, or syscalls...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search topics") },
        trailingIcon = {
          if (uiState.lessonSearchQuery.isNotEmpty()) {
            IconButton(
              onClick = { viewModel.onLessonSearchChanged("") },
              modifier = Modifier.minimumInteractiveComponentSize()
            ) {
              Icon(Icons.Default.Clear, contentDescription = "Clear search")
            }
          }
        },
        singleLine = true,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("linux_lesson_search")
      )
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        item {
          FilterChip(
            selected = uiState.bookmarkedOnly,
            onClick = { viewModel.toggleBookmarkedOnlyFilter() },
            leadingIcon = { Icon(Icons.Default.Bookmark, contentDescription = null, modifier = Modifier.size(16.dp)) },
            label = { Text("Saved (${uiState.progress.bookmarkedLessonIds.size})") },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_bookmark_filter_chip")
          )
        }
        item {
          FilterChip(
            selected = !uiState.bookmarkedOnly && uiState.selectedLessonModule == null && uiState.selectedLessonLevel == null,
            onClick = { viewModel.selectLessonLevel(null); viewModel.selectLessonModule(null) },
            label = { Text("All 358") },
            modifier = Modifier.minimumInteractiveComponentSize()
          )
        }
        items(LinuxLevel.entries) { lvl ->
          FilterChip(
            selected = !uiState.bookmarkedOnly && uiState.selectedLessonLevel == lvl,
            onClick = { viewModel.selectLessonLevel(lvl) },
            label = { Text(lvl.label) },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_level_chip_${lvl.name.lowercase()}")
          )
        }
      }
    }

    item {
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(LinuxModule.entries) { mod ->
          val selected = !uiState.bookmarkedOnly && uiState.lessonSearchQuery.isBlank() && uiState.selectedLessonModule == mod
          FilterChip(
            selected = selected,
            onClick = { viewModel.selectLessonModule(mod) },
            label = { Text(mod.shortLabel) },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_module_chip_${mod.number}")
          )
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Showing ${filteredLessons.size} topics",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        if (activeLesson != null) {
          Text(
            text = "Active: #${activeLesson.number}",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
          )
        }
      }
      Spacer(modifier = Modifier.height(6.dp))
      LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(filteredLessons, key = { it.id }) { item ->
          val isSelected = activeLesson?.id == item.id
          val done = uiState.progress.completedLessonIds.contains(item.id)
          FilterChip(
            selected = isSelected,
            onClick = { viewModel.selectLesson(item.id) },
            label = {
              Text(
                text = "${if (done) "✓ " else ""}${item.number}. ${item.topicName}",
                fontSize = 12.sp,
                maxLines = 1
              )
            },
            modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_topic_chip_${item.number}")
          )
        }
      }
    }

    if (activeLesson == null) {
      item {
        LinuxSectionCard(title = "No matching topics") {
          Text(
            text = if (uiState.bookmarkedOnly) {
              "You have not bookmarked any Linux topics yet. Tap the bookmark icon inside any topic to save it here."
            } else {
              "Try a different keyword (e.g., grep, awk, fork, systemd, chmod) or reset your filters."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
          )
        }
      }
    } else {
      item(key = activeLesson.id) {
        LinuxLessonDetailBody(
          lesson = activeLesson,
          uiState = uiState,
          viewModel = viewModel
        )
      }
    }
  }
}
