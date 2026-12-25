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
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CLesson
import com.example.model.CLevel
import com.example.ui.components.CodeSnippetView
import com.example.ui.components.PbrainSearchBar
import com.example.ui.viewmodel.CCourseUiState
import com.example.ui.viewmodel.CCourseViewModel

private data class IndexedCLesson(
  val globalNumber: Int,
  val lesson: CLesson
)

/**
 * Two-level C Programming Lessons experience:
 *  - Page 1 (`!isDetailOpen`): Clean, searchable list of all 138 existing C lesson topics only.
 *  - Page 2 (`isDetailOpen`): Full-screen individual lesson detail page loaded strictly by lesson ID.
 */
@Composable
fun CLessonsTab(
  viewModel: CCourseViewModel,
  uiState: CCourseUiState,
  isDetailOpen: Boolean = false,
  activeDetailLessonId: String? = null,
  selectedLevelFilter: CLevel? = null,
  topicListState: LazyListState = rememberLazyListState(),
  onLevelFilterChange: (CLevel?) -> Unit = {},
  onOpenLessonDetail: (String) -> Unit = { viewModel.openLesson(it) },
  onBackToTopicList: () -> Unit = {},
  modifier: Modifier = Modifier
) {
  if (isDetailOpen) {
    val targetId = activeDetailLessonId ?: uiState.selectedLessonId
    CLessonDetailPage(
      viewModel = viewModel,
      uiState = uiState,
      lessonId = targetId,
      onBackToTopicList = onBackToTopicList,
      onOpenLesson = onOpenLessonDetail,
      modifier = modifier
    )
  } else {
    CLessonTopicListPage(
      viewModel = viewModel,
      uiState = uiState,
      selectedLevelFilter = selectedLevelFilter,
      listState = topicListState,
      onLevelFilterChange = onLevelFilterChange,
      onSelectLesson = onOpenLessonDetail,
      modifier = modifier
    )
  }
}

@Composable
private fun CLessonTopicListPage(
  viewModel: CCourseViewModel,
  uiState: CCourseUiState,
  selectedLevelFilter: CLevel?,
  listState: LazyListState,
  onLevelFilterChange: (CLevel?) -> Unit,
  onSelectLesson: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val indexedAll = remember(viewModel.allLessons) {
    viewModel.allLessons.mapIndexed { idx, lesson ->
      IndexedCLesson(globalNumber = idx + 1, lesson = lesson)
    }
  }
  val query = uiState.lessonSearchQuery.trim().lowercase()
  val filteredLessons = remember(query, selectedLevelFilter, indexedAll) {
    indexedAll.filter { entry ->
      val levelOk = selectedLevelFilter == null || entry.lesson.level == selectedLevelFilter
      val queryOk = query.isEmpty() ||
        entry.lesson.topicName.lowercase().contains(query) ||
        entry.lesson.sectionTag.lowercase().contains(query) ||
        entry.lesson.level.label.lowercase().contains(query) ||
        entry.globalNumber.toString() == query ||
        entry.lesson.id.lowercase().contains(query)
      levelOk && queryOk
    }
  }

  LazyColumn(
    state = listState,
    modifier = modifier
      .fillMaxSize()
      .testTag("c_lessons_topic_list"),
    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(8.dp)
  ) {
    item(key = "c_lessons_search_header") {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PbrainSearchBar(
          query = uiState.lessonSearchQuery,
          onQueryChange = { viewModel.onLessonSearchChanged(it) },
          placeholderText = "Search ${viewModel.allLessons.size} C lesson topics...",
          modifier = Modifier.testTag("c_lessons_search")
        )

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .testTag("c_lesson_level_chips"),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          val allSelected = selectedLevelFilter == null
          FilterChip(
            selected = allSelected,
            onClick = { onLevelFilterChange(null) },
            label = {
              Text(
                text = "All (${viewModel.allLessons.size})",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = Color(0xFF2563EB),
              selectedLabelColor = Color.White
            ),
            modifier = Modifier.testTag("c_level_all")
          )
          CLevel.entries.forEach { level ->
            val selected = selectedLevelFilter == level
            val done = viewModel.completedLessonsCountForLevel(level)
            val total = viewModel.totalLessonsForLevel(level)
            FilterChip(
              selected = selected,
              onClick = { onLevelFilterChange(level) },
              label = {
                Text(
                  text = "${level.label} ($done/$total)",
                  fontSize = 12.sp,
                  fontWeight = FontWeight.SemiBold
                )
              },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = Color(0xFFDBEAFE),
                selectedLabelColor = Color(0xFF1E40AF)
              ),
              modifier = Modifier.testTag("c_level_${level.name.lowercase()}")
            )
          }
        }

        Text(
          text = "Showing ${filteredLessons.size} of ${viewModel.allLessons.size} C Lessons",
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color(0xFF64748B),
          modifier = Modifier.padding(horizontal = 2.dp)
        )
      }
    }

    if (filteredLessons.isEmpty()) {
      item(key = "c_lessons_empty") {
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = Color.White),
          border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Text(
              text = "No C lessons matched \"${uiState.lessonSearchQuery}\".",
              fontSize = 13.5.sp,
              color = Color(0xFF475569)
            )
            OutlinedButton(
              onClick = {
                viewModel.onLessonSearchChanged("")
                onLevelFilterChange(null)
              },
              modifier = Modifier.testTag("c_lessons_reset_filters")
            ) {
              Text("Show All ${viewModel.allLessons.size} Topics")
            }
          }
        }
      }
    } else {
      items(
        items = filteredLessons,
        key = { it.lesson.id }
      ) { entry ->
        val isDone = uiState.extendedProgress.completedLessonIds.contains(entry.lesson.id)
        CLessonTopicRow(
          globalNumber = entry.globalNumber,
          lesson = entry.lesson,
          isCompleted = isDone,
          onClick = { onSelectLesson(entry.lesson.id) }
        )
      }
    }

    item(key = "c_lessons_bottom_spacer") {
      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun CLessonTopicRow(
  globalNumber: Int,
  lesson: CLesson,
  isCompleted: Boolean,
  onClick: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(
      containerColor = if (isCompleted) Color(0xFFF0FDF4) else Color.White
    ),
    border = BorderStroke(
      1.dp,
      if (isCompleted) Color(0xFFBBF7D0) else Color(0xFFE2E8F0)
    ),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onClick)
      .testTag("c_topic_${lesson.id}")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 14.dp, vertical = 14.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (isCompleted) Color(0xFF059669) else Color(0xFF2563EB)
      ) {
        Text(
          text = "#$globalNumber",
          fontSize = 12.sp,
          fontWeight = FontWeight.ExtraBold,
          color = Color.White,
          modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
        )
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = lesson.topicName,
          fontSize = 14.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A)
        )
        Text(
          text = lesson.level.label,
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Medium,
          color = Color(0xFF64748B)
        )
      }

      if (isCompleted) {
        Icon(
          imageVector = Icons.Default.CheckCircle,
          contentDescription = "Lesson Completed",
          tint = Color(0xFF059669),
          modifier = Modifier.size(20.dp)
        )
      }

      Icon(
        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
        contentDescription = "Open ${lesson.topicName}",
        tint = Color(0xFF94A3B8),
        modifier = Modifier.size(22.dp)
      )
    }
  }
}

@Composable
private fun CLessonDetailPage(
  viewModel: CCourseViewModel,
  uiState: CCourseUiState,
  lessonId: String,
  onBackToTopicList: () -> Unit,
  onOpenLesson: (String) -> Unit,
  modifier: Modifier = Modifier
) {
  val allLessons = viewModel.allLessons
  val lessonIndex = allLessons.indexOfFirst { it.id == lessonId }
  val scrollState = rememberScrollState()

  LaunchedEffect(lessonId) {
    scrollState.scrollTo(0)
  }

  if (lessonIndex < 0) {
    Column(
      modifier = modifier
        .fillMaxSize()
        .padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text(
            text = "Lesson Not Found",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
          )
          Text(
            text = "The requested lesson could not be found. Return to the C lessons topic list to select a topic.",
            fontSize = 13.sp,
            color = Color(0xFF64748B)
          )
          OutlinedButton(
            onClick = onBackToTopicList,
            modifier = Modifier.testTag("c_lesson_back_to_list")
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Back to Topics")
          }
        }
      }
    }
    return
  }

  val activeLesson = allLessons[lessonIndex]
  val globalNumber = lessonIndex + 1
  val prevLesson = if (lessonIndex > 0) allLessons[lessonIndex - 1] else null
  val nextLesson = if (lessonIndex + 1 < allLessons.size) allLessons[lessonIndex + 1] else null
  val isCompleted = uiState.extendedProgress.completedLessonIds.contains(activeLesson.id)

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(scrollState)
      .padding(horizontal = 16.dp, vertical = 12.dp)
      .testTag("c_lesson_detail_page"),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    // Dedicated detail navigation header
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      OutlinedButton(
        onClick = onBackToTopicList,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = Modifier.testTag("c_lesson_back_to_list")
      ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text("All Topics", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
      }

      OutlinedButton(
        onClick = { viewModel.toggleStructuredLessonCompleted(activeLesson.id) },
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
        modifier = Modifier.testTag("c_lesson_complete_btn")
      ) {
        Icon(
          imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
          contentDescription = "Mark Lesson Complete",
          tint = if (isCompleted) Color(0xFF059669) else Color(0xFF64748B),
          modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(if (isCompleted) "Completed" else "Mark Done", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
      }
    }

    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
        // Header Badge + Title
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFDBEAFE)) {
            Text(
              text = "Lesson $globalNumber of ${allLessons.size} • ${activeLesson.level.label} • ${activeLesson.sectionTag}",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF1E40AF),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
          Text(
            text = activeLesson.topicName,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF0F172A),
            modifier = Modifier.testTag("c_active_lesson_title")
          )
        }

        HorizontalDivider(color = Color(0xFFF1F5F9))

        if (activeLesson.introduction.isNotBlank()) {
          CLessonTextBlock(title = "Introduction", body = activeLesson.introduction)
        }

        if (activeLesson.definition.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFEFF6FF),
            border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text("Core Definition", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF1E40AF))
              Spacer(modifier = Modifier.height(4.dp))
              Text(activeLesson.definition, fontSize = 13.5.sp, lineHeight = 19.sp, color = Color(0xFF0F172A))
            }
          }
        }

        if (activeLesson.detailedExplanation.isNotBlank()) {
          CLessonTextBlock(title = "Detailed Explanation", body = activeLesson.detailedExplanation)
        }

        if (activeLesson.importantPoints.isNotEmpty()) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Important Concepts", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            activeLesson.importantPoints.forEach { pt ->
              Text("• $pt", fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF334155))
            }
          }
        }

        if (activeLesson.syntax.isNotBlank()) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Syntax", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFF0F172A), modifier = Modifier.fillMaxWidth()) {
              Text(
                text = activeLesson.syntax,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = Color(0xFFE2E8F0),
                modifier = Modifier.padding(12.dp)
              )
            }
          }
        }

        if (activeLesson.exampleSummary.isNotBlank() || activeLesson.workingProgram.isNotBlank()) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Example & C Program", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            if (activeLesson.exampleSummary.isNotBlank()) {
              Text(activeLesson.exampleSummary, fontSize = 13.sp, color = Color(0xFF475569))
            }
            if (activeLesson.workingProgram.isNotBlank()) {
              CodeSnippetView(code = activeLesson.workingProgram)
            }
          }
        }

        if (activeLesson.expectedOutput.isNotBlank()) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFECFDF5),
            border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text("Expected Output", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF065F46))
              if (activeLesson.sampleStdin.isNotBlank()) {
                Text(
                  text = "Sample Stdin: ${activeLesson.sampleStdin.replace("\n", " | ")}",
                  fontFamily = FontFamily.Monospace,
                  fontSize = 11.5.sp,
                  color = Color(0xFF047857)
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(activeLesson.expectedOutput, fontFamily = FontFamily.Monospace, fontSize = 12.5.sp, color = Color(0xFF064E3B))
            }
          }
        }

        if (activeLesson.lineByLineExplanation.isNotEmpty()) {
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("Step-by-Step Explanation", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            activeLesson.lineByLineExplanation.forEach { item ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(modifier = Modifier.padding(10.dp)) {
                  Text(item.line, fontFamily = FontFamily.Monospace, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1E40AF))
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(item.explanation, fontSize = 12.5.sp, color = Color(0xFF334155))
                }
              }
            }
          }
        }

        if (activeLesson.realWorldApplications.isNotEmpty()) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Real-World Applications", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            activeLesson.realWorldApplications.forEach { app ->
              Text("• $app", fontSize = 13.sp, color = Color(0xFF334155))
            }
          }
        }

        if (activeLesson.commonErrors.isNotEmpty()) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFFEF2F2),
            border = BorderStroke(1.dp, Color(0xFFFECACA)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text("Common Mistakes", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF991B1B))
              }
              activeLesson.commonErrors.forEach { err ->
                Text("• $err", fontSize = 12.5.sp, color = Color(0xFF7F1D1D))
              }
            }
          }
        }

        if (activeLesson.practiceQuestions.isNotEmpty()) {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Practice Questions", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            activeLesson.practiceQuestions.forEachIndexed { idx, pq ->
              Text("${idx + 1}. $pq", fontSize = 13.sp, color = Color(0xFF334155))
            }
          }
        }
      }
    }

    // Adjacent Lesson Navigation
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      OutlinedButton(
        onClick = { prevLesson?.let { onOpenLesson(it.id) } },
        enabled = prevLesson != null,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.weight(1f).testTag("c_prev_lesson_button")
      ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Previous Lesson", fontSize = 12.5.sp)
      }
      Button(
        onClick = { nextLesson?.let { onOpenLesson(it.id) } },
        enabled = nextLesson != null,
        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier.weight(1f).testTag("c_next_lesson_button")
      ) {
        Text("Next Lesson", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.width(4.dp))
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
      }
    }

    OutlinedButton(
      onClick = onBackToTopicList,
      shape = RoundedCornerShape(10.dp),
      modifier = Modifier.fillMaxWidth().testTag("c_lesson_footer_back_btn")
    ) {
      Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text("Back to Lesson Topics", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
private fun CLessonTextBlock(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
    Text(body, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF334155))
  }
}
