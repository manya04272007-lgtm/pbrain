package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CompilerLanguage
import com.example.model.RLesson
import com.example.model.RLevel
import com.example.ui.components.CodeSnippetView
import com.example.ui.components.PbrainSearchBar
import com.example.ui.viewmodel.RCourseUiState
import com.example.ui.viewmodel.RCourseViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RLessonsTab(
  viewModel: RCourseViewModel,
  uiState: RCourseUiState,
  modifier: Modifier = Modifier
) {
  val query = uiState.lessonSearchQuery.trim().lowercase()
  val filteredLessons = remember(
    query,
    uiState.selectedLessonLevel,
    uiState.showBookmarkedOnly,
    uiState.progress.bookmarkedLessonIds,
    viewModel.allLessons
  ) {
    when {
      query.isNotEmpty() -> viewModel.allLessons.filter { lesson ->
        lesson.topicName.lowercase().contains(query) ||
          lesson.introduction.lowercase().contains(query) ||
          lesson.definition.lowercase().contains(query) ||
          lesson.detailedExplanation.lowercase().contains(query)
      }
      uiState.showBookmarkedOnly -> viewModel.allLessons.filter {
        uiState.progress.bookmarkedLessonIds.contains(it.id)
      }
      else -> viewModel.allLessons.filter { it.level == uiState.selectedLessonLevel }
    }
  }

  val activeLesson: RLesson = filteredLessons.find { it.id == uiState.selectedLessonId }
    ?: filteredLessons.firstOrNull()
    ?: viewModel.allLessons.first()

  val isCompleted = uiState.progress.completedLessonIds.contains(activeLesson.id)
  val isBookmarked = uiState.progress.bookmarkedLessonIds.contains(activeLesson.id)
  val selectedOption = uiState.lessonMcqSelections[activeLesson.id]
  val isMcqSubmitted = uiState.lessonMcqSubmittedIds.contains(activeLesson.id)

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
      .testTag("r_lessons_scroll"),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    PbrainSearchBar(
      query = uiState.lessonSearchQuery,
      onQueryChange = { viewModel.onLessonSearchChanged(it) },
      placeholderText = "Search ${viewModel.allLessons.size} R lessons (e.g. vector, ggplot2, lm, apply)..."
    )

    // Level & Bookmark Filters
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .testTag("r_lesson_level_chips"),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      RLevel.entries.forEach { level ->
        val selected = !uiState.showBookmarkedOnly && uiState.selectedLessonLevel == level && query.isEmpty()
        val done = viewModel.completedLessonsCountForLevel(level)
        val total = viewModel.totalLessonsForLevel(level)
        FilterChip(
          selected = selected,
          onClick = {
            viewModel.onLessonSearchChanged("")
            viewModel.selectLessonLevel(level)
          },
          label = { Text("${level.label} ($done/$total)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFFEDE9FE),
            selectedLabelColor = Color(0xFF5B21B6)
          ),
          modifier = Modifier.testTag("r_level_${level.name.lowercase()}")
        )
      }

      FilterChip(
        selected = uiState.showBookmarkedOnly,
        onClick = { viewModel.toggleBookmarkedFilter() },
        leadingIcon = {
          Icon(
            imageVector = if (uiState.showBookmarkedOnly) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
            contentDescription = null,
            modifier = Modifier.size(16.dp)
          )
        },
        label = { Text("Bookmarked (${uiState.progress.bookmarkedLessonIds.size})", fontSize = 12.sp) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = Color(0xFFFEF3C7),
          selectedLabelColor = Color(0xFF92400E)
        ),
        modifier = Modifier.testTag("r_lessons_bookmarked_filter")
      )
    }

    if (filteredLessons.isEmpty()) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = if (uiState.showBookmarkedOnly) {
            "No lessons bookmarked yet. Tap the bookmark icon on any lesson to save it here."
          } else {
            "No R lessons match \"${uiState.lessonSearchQuery}\". Clear search to browse all ${viewModel.allLessons.size} lessons."
          },
          fontSize = 13.5.sp,
          color = Color(0xFF64748B),
          modifier = Modifier.padding(16.dp)
        )
      }
    } else {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .testTag("r_lesson_topic_chips"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        filteredLessons.forEach { lesson ->
          val selected = lesson.id == activeLesson.id
          val done = uiState.progress.completedLessonIds.contains(lesson.id)
          FilterChip(
            selected = selected,
            onClick = { viewModel.selectLesson(lesson.id) },
            leadingIcon = if (done) {
              {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = "Completed",
                  tint = Color(0xFF059669),
                  modifier = Modifier.size(16.dp)
                )
              }
            } else null,
            label = { Text("${lesson.number}. ${lesson.topicName}", fontSize = 12.sp) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = Color(0xFFDBEAFE),
              selectedLabelColor = Color(0xFF1E40AF)
            ),
            modifier = Modifier.testTag("r_lesson_chip_${lesson.id}")
          )
        }
      }

      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFEDE9FE)) {
                Text(
                  text = "${activeLesson.level.label} • Lesson ${activeLesson.number}",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF5B21B6),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = activeLesson.topicName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A),
                modifier = Modifier.testTag("r_active_lesson_title")
              )
            }
            IconButton(
              onClick = { viewModel.toggleLessonBookmarked(activeLesson.id) },
              modifier = Modifier.testTag("r_lesson_bookmark_btn")
            ) {
              Icon(
                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = if (isBookmarked) "Remove Bookmark" else "Bookmark Lesson",
                tint = if (isBookmarked) Color(0xFFD97706) else Color(0xFF64748B)
              )
            }
          }

          FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            OutlinedButton(
              onClick = { viewModel.toggleLessonCompleted(activeLesson.id) },
              contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
              modifier = Modifier.testTag("r_lesson_complete_btn")
            ) {
              Icon(
                imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = "Mark Lesson Complete",
                tint = if (isCompleted) Color(0xFF059669) else Color(0xFF64748B),
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text(
                text = if (isCompleted) "Completed" else "Mark Completed",
                fontSize = 12.sp,
                color = if (isCompleted) Color(0xFF059669) else Color(0xFF334155)
              )
            }
          }

          HorizontalDivider(color = Color(0xFFF1F5F9))

          RLessonTextBlock(title = "1. Introduction", body = activeLesson.introduction)

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFF5F3FF),
            border = BorderStroke(1.dp, Color(0xFFDDD6FE)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(text = "2. Definition", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF5B21B6))
              Spacer(modifier = Modifier.height(4.dp))
              Text(text = activeLesson.definition, fontSize = 13.5.sp, lineHeight = 19.sp, color = Color(0xFF0F172A))
            }
          }

          RLessonTextBlock(title = "3. Detailed Explanation", body = activeLesson.detailedExplanation)

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = "4. Important Points", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            activeLesson.importantPoints.forEach { pt ->
              Text(text = "• $pt", fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF334155))
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = "5. Syntax", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFF0F172A),
              modifier = Modifier.fillMaxWidth()
            ) {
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

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = "6. Example & Complete Working R Program", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            Text(text = activeLesson.exampleSummary, fontSize = 13.sp, color = Color(0xFF475569))
            CodeSnippetView(code = activeLesson.workingProgram, language = CompilerLanguage.R)
            Button(
              onClick = {
                viewModel.openCodeInCompiler(
                  title = activeLesson.topicName,
                  code = activeLesson.workingProgram,
                  stdin = activeLesson.sampleStdin
                )
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.testTag("r_lesson_try_compiler_btn")
            ) {
              Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Try in R Compiler", fontWeight = FontWeight.Bold)
            }
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFECFDF5),
            border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(text = "7. Expected Output", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF065F46))
              if (activeLesson.sampleStdin.isNotBlank()) {
                Text(
                  text = "Sample Stdin: ${activeLesson.sampleStdin.replace("\n", " | ")}",
                  fontFamily = FontFamily.Monospace,
                  fontSize = 11.5.sp,
                  color = Color(0xFF047857)
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text(
                text = activeLesson.expectedOutput,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.5.sp,
                color = Color(0xFF064E3B)
              )
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(text = "8. Line-by-Line Code Explanation", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            activeLesson.lineByLineExplanation.forEach { item ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(modifier = Modifier.padding(10.dp)) {
                  Text(
                    text = item.line,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF5B21B6)
                  )
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(text = item.explanation, fontSize = 12.5.sp, color = Color(0xFF334155))
                }
              }
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = "9. Real-World Applications", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            activeLesson.realWorldApplications.forEach { app ->
              Text(text = "• $app", fontSize = 13.sp, color = Color(0xFF334155))
            }
          }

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
                Text(text = "10. Common Errors to Avoid", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF991B1B))
              }
              activeLesson.commonErrors.forEach { err ->
                Text(text = "• $err", fontSize = 12.5.sp, color = Color(0xFF7F1D1D))
              }
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(text = "11. Practice Questions", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            activeLesson.practiceQuestions.forEachIndexed { idx, pq ->
              Text(text = "${idx + 1}. $pq", fontSize = 13.sp, color = Color(0xFF334155))
            }
          }

          // Quick Check MCQ (Explanation Strictly Hidden Until Submit)
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text(text = "12. Quick Lesson Check (MCQ)", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF5B21B6))
              Text(text = activeLesson.mcq.question, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))

              activeLesson.mcq.options.forEachIndexed { idx, opt ->
                val picked = selectedOption == idx
                val isCorrectOpt = idx == activeLesson.mcq.correctIndex
                val bgColor = when {
                  isMcqSubmitted && isCorrectOpt -> Color(0xFFECFDF5)
                  isMcqSubmitted && picked && !isCorrectOpt -> Color(0xFFFEF2F2)
                  picked -> Color(0xFFEDE9FE)
                  else -> Color.White
                }
                val borderColor = when {
                  isMcqSubmitted && isCorrectOpt -> Color(0xFF10B981)
                  isMcqSubmitted && picked && !isCorrectOpt -> Color(0xFFEF4444)
                  picked -> Color(0xFF7C3AED)
                  else -> Color(0xFFE2E8F0)
                }

                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = bgColor,
                  border = BorderStroke(1.dp, borderColor),
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isMcqSubmitted) {
                      viewModel.selectLessonMcqOption(activeLesson.id, idx)
                    }
                    .testTag("r_lesson_mcq_opt_$idx")
                ) {
                  Text(
                    text = "${'A' + idx}. $opt",
                    fontSize = 13.sp,
                    color = Color(0xFF0F172A),
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                  )
                }
              }

              if (!isMcqSubmitted) {
                Button(
                  onClick = { viewModel.submitLessonMcq(activeLesson) },
                  enabled = selectedOption != null,
                  colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                  modifier = Modifier.testTag("r_lesson_mcq_submit")
                ) {
                  Text("Check Answer", fontWeight = FontWeight.Bold)
                }
              } else {
                val correct = selectedOption == activeLesson.mcq.correctIndex
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = if (correct) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                  modifier = Modifier.fillMaxWidth().testTag("r_lesson_mcq_feedback")
                ) {
                  Text(
                    text = (if (correct) "Correct! " else "Incorrect. ") + activeLesson.mcq.explanation,
                    fontSize = 12.5.sp,
                    color = if (correct) Color(0xFF166534) else Color(0xFF991B1B),
                    modifier = Modifier.padding(10.dp)
                  )
                }
              }
            }
          }

          // Previous / Next Lesson Navigation Buttons
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            OutlinedButton(
              onClick = { viewModel.openPreviousLesson() },
              enabled = viewModel.hasPreviousLesson(activeLesson.id),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f).testTag("r_prev_lesson_button")
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Previous Lesson", fontSize = 12.5.sp)
            }
            Button(
              onClick = { viewModel.openNextLesson() },
              enabled = viewModel.hasNextLesson(activeLesson.id),
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f).testTag("r_next_lesson_button")
            ) {
              Text("Next Lesson", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
              Spacer(modifier = Modifier.width(4.dp))
              Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
            }
          }
        }
      }
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
private fun RLessonTextBlock(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(text = title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
    Text(text = body, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF334155))
  }
}
