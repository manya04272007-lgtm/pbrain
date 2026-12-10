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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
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
import com.example.model.MLLesson
import com.example.model.MLLevel
import com.example.model.MLModule
import com.example.ui.components.CodeSnippetView
import com.example.ui.components.PbrainSearchBar
import com.example.ui.viewmodel.MLCourseUiState
import com.example.ui.viewmodel.MLCourseViewModel

@Composable
fun MLLessonsTab(
  viewModel: MLCourseViewModel,
  uiState: MLCourseUiState,
  modifier: Modifier = Modifier
) {
  val query = uiState.lessonSearchQuery.trim().lowercase()
  val filteredLessons = remember(
    query,
    uiState.selectedLessonModule,
    uiState.selectedLessonLevel,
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
      uiState.selectedLessonModule != null -> {
        viewModel.allLessons.filter { it.module == uiState.selectedLessonModule }
      }
      uiState.selectedLessonLevel != null -> {
        viewModel.allLessons.filter { it.level == uiState.selectedLessonLevel }
      }
      else -> viewModel.allLessons
    }
  }

  val activeLesson: MLLesson = filteredLessons.find { it.id == uiState.selectedLessonId }
    ?: filteredLessons.firstOrNull()
    ?: viewModel.allLessons.first()

  val isCompleted = uiState.progress.completedLessonIds.contains(activeLesson.id)

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 8.dp)
      .testTag("ml_lessons_scroll"),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    PbrainSearchBar(
      query = uiState.lessonSearchQuery,
      onQueryChange = { viewModel.onLessonSearchChanged(it) },
      placeholderText = "Search ${viewModel.allLessons.size} ML topics (e.g. Gradient Descent, XGBoost, SVM)...",
      modifier = Modifier.testTag("ml_lessons_search")
    )

    // Level Filter Chips
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .testTag("ml_lesson_level_chips"),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FilterChip(
        selected = query.isEmpty() && uiState.selectedLessonModule == null && uiState.selectedLessonLevel == null,
        onClick = { viewModel.selectLessonLevel(null); viewModel.selectLessonModule(null) },
        label = { Text("All (${viewModel.allLessons.size})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = Color(0xFFFFE4E6),
          selectedLabelColor = Color(0xFF9F1239)
        ),
        modifier = Modifier.testTag("ml_level_all")
      )
      MLLevel.entries.forEach { level ->
        val selected = query.isEmpty() && uiState.selectedLessonLevel == level && uiState.selectedLessonModule == null
        val done = viewModel.completedLessonsCountForLevel(level)
        val total = viewModel.totalLessonsForLevel(level)
        FilterChip(
          selected = selected,
          onClick = { viewModel.selectLessonLevel(level) },
          label = { Text("${level.label} ($done/$total)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFFFFE4E6),
            selectedLabelColor = Color(0xFF9F1239)
          ),
          modifier = Modifier.testTag("ml_level_${level.name.lowercase()}")
        )
      }
    }

    // 11-Module Selector Chips
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState())
        .testTag("ml_lesson_module_chips"),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      MLModule.entries.forEach { mod ->
        val selected = query.isEmpty() && uiState.selectedLessonModule == mod
        FilterChip(
          selected = selected,
          onClick = { viewModel.selectLessonModule(mod) },
          label = { Text(mod.shortLabel, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFF881337),
            selectedLabelColor = Color.White
          ),
          modifier = Modifier.testTag("ml_module_chip_${mod.number}")
        )
      }
    }

    if (filteredLessons.isEmpty()) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "No ML topics matched \"${uiState.lessonSearchQuery}\". Clear search to browse all 100 topics.",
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
          .testTag("ml_lesson_topic_chips"),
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
                  Icons.Default.CheckCircle,
                  contentDescription = "Completed",
                  tint = if (selected) Color.White else Color(0xFF059669),
                  modifier = Modifier.size(16.dp)
                )
              }
            } else null,
            label = { Text("${lesson.number}. ${lesson.topicName}", fontSize = 12.sp) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = Color(0xFFE11D48),
              selectedLabelColor = Color.White
            ),
            modifier = Modifier.testTag("ml_topic_${lesson.id}")
          )
        }
      }

      // Full 16-Section ML Lesson Card
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Top
          ) {
            Column(modifier = Modifier.weight(1f)) {
              Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFFE4E6)) {
                Text(
                  text = "Module ${activeLesson.module.number} • Topic #${activeLesson.number} • ${activeLesson.level.label}",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF9F1239),
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = activeLesson.topicName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A),
                modifier = Modifier.testTag("ml_active_lesson_title")
              )
            }
            OutlinedButton(
              onClick = { viewModel.toggleLessonCompleted(activeLesson.id) },
              contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
              modifier = Modifier.testTag("ml_lesson_complete_btn")
            ) {
              Icon(
                imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                contentDescription = "Mark Lesson Complete",
                tint = if (isCompleted) Color(0xFF059669) else Color(0xFF64748B),
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(4.dp))
              Text(if (isCompleted) "Done" else "Mark Done", fontSize = 11.5.sp)
            }
          }

          HorizontalDivider(color = Color(0xFFF1F5F9))

          // 1. Topic Introduction
          MLLessonTextBlock(title = "1. Topic Introduction", body = activeLesson.introduction)

          // 2. Definition
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFFFF1F2),
            border = BorderStroke(1.dp, Color(0xFFFECDD3)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text("2. Definition", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF9F1239))
              Spacer(modifier = Modifier.height(4.dp))
              Text(activeLesson.definition, fontSize = 13.5.sp, lineHeight = 19.sp, color = Color(0xFF0F172A))
            }
          }

          // 3. Detailed Explanation
          MLLessonTextBlock(title = "3. Detailed Explanation", body = activeLesson.detailedExplanation)

          // 4. Important Concepts
          MLLessonBulletSection(title = "4. Important Concepts", items = activeLesson.importantConcepts)

          // 5. Types and Classifications
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("5. Types and Classifications", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            activeLesson.typesAndClassifications.forEach { item ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(modifier = Modifier.padding(10.dp)) {
                  Text(item.name, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF9F1239))
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(item.description, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF334155))
                }
              }
            }
          }

          // 6. Syntax
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("6. Syntax", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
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

          // 7. Correct Python Programming Example
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("7. Correct Python Programming Example", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            Text(activeLesson.exampleSummary, fontSize = 13.sp, color = Color(0xFF475569))
            CodeSnippetView(code = activeLesson.workingProgram)
            Button(
              onClick = {
                viewModel.openCodeInCompiler(
                  title = activeLesson.topicName,
                  code = activeLesson.workingProgram,
                  stdin = activeLesson.sampleStdin
                )
              },
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.testTag("ml_lesson_try_compiler_btn")
            ) {
              Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Try in Python Compiler", fontWeight = FontWeight.Bold)
            }
          }

          // 8 & 9. Sample Input + Expected Output
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFECFDF5),
            border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("8. Sample Input", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF065F46))
              Text(activeLesson.sampleInput, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF047857))
              if (activeLesson.sampleStdin.isNotBlank()) {
                Text(
                  text = "Stdin: ${activeLesson.sampleStdin.replace("\n", " | ")}",
                  fontFamily = FontFamily.Monospace,
                  fontSize = 11.5.sp,
                  color = Color(0xFF047857)
                )
              }
              Spacer(modifier = Modifier.height(4.dp))
              Text("9. Expected Output", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF065F46))
              Text(activeLesson.expectedOutput, fontFamily = FontFamily.Monospace, fontSize = 12.5.sp, color = Color(0xFF064E3B))
            }
          }

          // 10. Step-by-Step Code Explanation
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("10. Step-by-Step Code Explanation", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            activeLesson.lineByLineExplanation.forEach { item ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(modifier = Modifier.padding(10.dp)) {
                  Text(item.line, fontFamily = FontFamily.Monospace, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF9F1239))
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(item.explanation, fontSize = 12.5.sp, color = Color(0xFF334155))
                }
              }
            }
          }

          // 11. Real-World Applications
          MLLessonBulletSection(title = "11. Real-World Applications", items = activeLesson.realWorldApplications)

          // 12. Advantages and Disadvantages
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFFECFDF5),
              border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
              modifier = Modifier.weight(1f)
            ) {
              Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("12a. Advantages", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF065F46))
                activeLesson.advantages.forEach { adv ->
                  Text("• $adv", fontSize = 12.sp, lineHeight = 17.sp, color = Color(0xFF064E3B))
                }
              }
            }
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFFFEF2F2),
              border = BorderStroke(1.dp, Color(0xFFFECACA)),
              modifier = Modifier.weight(1f)
            ) {
              Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("12b. Disadvantages", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF991B1B))
                activeLesson.disadvantages.forEach { dis ->
                  Text("• $dis", fontSize = 12.sp, lineHeight = 17.sp, color = Color(0xFF7F1D1D))
                }
              }
            }
          }

          // 13. Important Points to Remember
          MLLessonBulletSection(title = "13. Important Points to Remember", items = activeLesson.importantPoints)

          // 14. Practice Programs
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("14. Practice Programs", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            activeLesson.practicePrograms.forEachIndexed { idx, pq ->
              Text("${idx + 1}. $pq", fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF334155))
            }
          }

          // 15. Interview Questions
          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("15. Interview Questions", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            activeLesson.interviewQuestions.forEach { qa ->
              Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Text("Q: ${qa.question}", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF0F172A))
                  Text("A: ${qa.answer}", fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF334155))
                }
              }
            }
          }

          // 16. MCQs with Correct Answers
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("16. MCQs with Answers", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF9F1239))
            activeLesson.mcqs.forEachIndexed { mcqIdx, mcq ->
              val key = viewModel.lessonMcqKey(activeLesson.id, mcqIdx)
              val selectedOption = uiState.lessonMcqSelections[key]
              val isMcqSubmitted = uiState.lessonMcqSubmittedKeys.contains(key)

              Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                  Text(
                    text = if (activeLesson.mcqs.size > 1) "Q${mcqIdx + 1}. ${mcq.question}" else mcq.question,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = Color(0xFF0F172A)
                  )

                  mcq.options.forEachIndexed { idx, opt ->
                    val picked = selectedOption == idx
                    val isCorrectOpt = idx == mcq.correctIndex
                    val bgColor = when {
                      isMcqSubmitted && isCorrectOpt -> Color(0xFFECFDF5)
                      isMcqSubmitted && picked && !isCorrectOpt -> Color(0xFFFEF2F2)
                      picked -> Color(0xFFFFE4E6)
                      else -> Color.White
                    }
                    val borderColor = when {
                      isMcqSubmitted && isCorrectOpt -> Color(0xFF10B981)
                      isMcqSubmitted && picked && !isCorrectOpt -> Color(0xFFEF4444)
                      picked -> Color(0xFFE11D48)
                      else -> Color(0xFFE2E8F0)
                    }

                    Surface(
                      shape = RoundedCornerShape(10.dp),
                      color = bgColor,
                      border = BorderStroke(1.dp, borderColor),
                      modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = !isMcqSubmitted) {
                          viewModel.selectLessonMcqOption(activeLesson.id, mcqIdx, idx)
                        }
                        .testTag("ml_lesson_mcq_${mcqIdx}_opt_$idx")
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
                      onClick = { viewModel.submitLessonMcq(activeLesson.id, mcqIdx) },
                      enabled = selectedOption != null,
                      colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
                      modifier = Modifier.testTag("ml_lesson_mcq_${mcqIdx}_submit")
                    ) {
                      Text("Check Answer", fontWeight = FontWeight.Bold)
                    }
                  } else {
                    val correct = selectedOption == mcq.correctIndex
                    Surface(
                      shape = RoundedCornerShape(8.dp),
                      color = if (correct) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                      modifier = Modifier.fillMaxWidth().testTag("ml_lesson_mcq_${mcqIdx}_feedback")
                    ) {
                      Text(
                        text = (if (correct) "Correct! " else "Incorrect. ") + mcq.explanation,
                        fontSize = 12.5.sp,
                        color = if (correct) Color(0xFF166534) else Color(0xFF991B1B),
                        modifier = Modifier.padding(10.dp)
                      )
                    }
                  }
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
              modifier = Modifier.weight(1f).testTag("ml_prev_lesson_button")
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Previous Lesson", fontSize = 12.5.sp)
            }
            Button(
              onClick = { viewModel.openNextLesson() },
              enabled = viewModel.hasNextLesson(activeLesson.id),
              colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE11D48)),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f).testTag("ml_next_lesson_button")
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
private fun MLLessonTextBlock(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
    Text(body, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF334155))
  }
}

@Composable
private fun MLLessonBulletSection(title: String, items: List<String>) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
    items.forEach { item ->
      Text("• $item", fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF334155))
    }
  }
}
