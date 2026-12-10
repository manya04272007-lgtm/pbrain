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
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Terminal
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DsLesson
import com.example.model.DsLevel
import com.example.model.DsModule
import com.example.ui.viewmodel.DataScienceCourseUiState
import com.example.ui.viewmodel.DataScienceCourseViewModel

@Composable
fun DataScienceLessonsTab(
  viewModel: DataScienceCourseViewModel,
  uiState: DataScienceCourseUiState,
  modifier: Modifier = Modifier
) {
  val filteredLessons = remember(
    uiState.selectedModule,
    uiState.selectedLessonLevel,
    uiState.bookmarkedOnly,
    uiState.lessonSearchQuery,
    uiState.progress.bookmarkedLessonIds,
    viewModel.allLessons
  ) {
    viewModel.filteredLessons()
  }

  val activeLesson: DsLesson = filteredLessons.find { it.id == uiState.selectedLessonId }
    ?: filteredLessons.firstOrNull()
    ?: viewModel.allLessons.first()

  val activeIndex = viewModel.allLessons.indexOfFirst { it.id == activeLesson.id }
  val isCompleted = uiState.progress.completedLessonIds.contains(activeLesson.id)
  val isBookmarked = uiState.progress.bookmarkedLessonIds.contains(activeLesson.id)

  val mcqSelections = remember { mutableStateMapOf<String, Int>() }
  val mcqSubmittedMap = remember { mutableStateMapOf<String, Boolean>() }
  val selectedOption = mcqSelections[activeLesson.id]
  val isMcqSubmitted = mcqSubmittedMap[activeLesson.id] == true

  val accentColor = Color(0xFF059669)
  val softBgColor = Color(0xFFD1FAE5)
  val deepColor = Color(0xFF065F46)

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(horizontal = 16.dp, vertical = 10.dp)
      .testTag("ds_lessons_scroll"),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    // Search Bar
    OutlinedTextField(
      value = uiState.lessonSearchQuery,
      onValueChange = { viewModel.onLessonSearchQueryChange(it) },
      placeholder = {
        Text(
          text = "Search all 50 Data Science lessons (e.g. EDA, Pandas, SQL, NLP, ARIMA)...",
          fontSize = 13.sp,
          maxLines = 1
        )
      },
      leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search lessons", tint = Color(0xFF64748B)) },
      trailingIcon = {
        if (uiState.lessonSearchQuery.isNotEmpty()) {
          IconButton(onClick = { viewModel.onLessonSearchQueryChange("") }) {
            Icon(Icons.Default.Close, contentDescription = "Clear search", tint = Color(0xFF64748B))
          }
        }
      },
      singleLine = true,
      shape = RoundedCornerShape(14.dp),
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color.White,
        unfocusedContainerColor = Color.White,
        focusedBorderColor = accentColor,
        unfocusedBorderColor = Color(0xFFE2E8F0)
      ),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("ds_lessons_search_input")
    )

    // Summary Strip
    Surface(
      shape = RoundedCornerShape(12.dp),
      color = Color.White,
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 12.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "Done: ${uiState.progress.completedLessonIds.size}/${viewModel.allLessons.size}",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = accentColor
        )
        Text(
          text = "Remaining: ${viewModel.remainingLessonsCount()}",
          fontSize = 12.sp,
          fontWeight = FontWeight.SemiBold,
          color = Color(0xFF475569)
        )
        Text(
          text = "Saved: ${uiState.progress.bookmarkedLessonIds.size}",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = deepColor
        )
      }
    }

    // Module Filter Row
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FilterChip(
        selected = uiState.selectedModule == null,
        onClick = { viewModel.selectModule(null) },
        label = { Text("All 50", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = softBgColor, selectedLabelColor = deepColor),
        modifier = Modifier.testTag("ds_lessons_module_all")
      )
      DsModule.entries.forEach { mod ->
        val selected = uiState.selectedModule == mod
        FilterChip(
          selected = selected,
          onClick = { viewModel.selectModule(mod) },
          label = { Text(mod.shortLabel, fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = softBgColor, selectedLabelColor = deepColor),
          modifier = Modifier.testTag("ds_lessons_module_${mod.name.lowercase()}")
        )
      }
      FilterChip(
        selected = uiState.bookmarkedOnly,
        onClick = { viewModel.toggleBookmarkedFilter() },
        leadingIcon = {
          Icon(
            imageVector = if (uiState.bookmarkedOnly) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
            contentDescription = "Bookmarks only",
            modifier = Modifier.size(16.dp)
          )
        },
        label = { Text("Bookmarked", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = Color(0xFFFDE68A), selectedLabelColor = Color(0xFF92400E)),
        modifier = Modifier.testTag("ds_lessons_bookmark_filter")
      )
    }

    // Level Filter Row
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FilterChip(
        selected = uiState.selectedLessonLevel == null,
        onClick = { viewModel.selectLessonLevel(null) },
        label = { Text("All Levels", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = softBgColor, selectedLabelColor = deepColor),
        modifier = Modifier.testTag("ds_lessons_level_all")
      )
      DsLevel.entries.forEach { lvl ->
        FilterChip(
          selected = uiState.selectedLessonLevel == lvl,
          onClick = { viewModel.selectLessonLevel(lvl) },
          label = { Text("${lvl.label} (${viewModel.totalLessonsForLevel(lvl)})", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
          colors = FilterChipDefaults.filterChipColors(selectedContainerColor = softBgColor, selectedLabelColor = deepColor),
          modifier = Modifier.testTag("ds_lessons_level_${lvl.name.lowercase()}")
        )
      }
    }

    if (filteredLessons.isEmpty()) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            text = "No Data Science topics match your active filters.",
            fontSize = 13.5.sp,
            color = Color(0xFF475569)
          )
          OutlinedButton(
            onClick = {
              viewModel.onLessonSearchQueryChange("")
              viewModel.selectModule(null)
              viewModel.selectLessonLevel(null)
              if (uiState.bookmarkedOnly) viewModel.toggleBookmarkedFilter()
            }
          ) {
            Text("Reset Filters")
          }
        }
      }
    } else {
      // Topic Selector Pills
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .testTag("ds_lesson_topic_chips"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        filteredLessons.forEach { lesson ->
          val selected = lesson.id == activeLesson.id
          val done = uiState.progress.completedLessonIds.contains(lesson.id)
          FilterChip(
            selected = selected,
            onClick = { viewModel.openLesson(lesson.id) },
            leadingIcon = if (done) {
              {
                Icon(
                  Icons.Default.CheckCircle,
                  contentDescription = "Completed",
                  tint = if (selected) Color.White else accentColor,
                  modifier = Modifier.size(16.dp)
                )
              }
            } else null,
            label = { Text("${lesson.number}. ${lesson.topicName}", fontSize = 12.sp) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = accentColor,
              selectedLabelColor = Color.White
            ),
            modifier = Modifier.testTag("ds_lesson_chip_${lesson.id}")
          )
        }
      }

      // Main Topic Detail Card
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
              Surface(shape = RoundedCornerShape(6.dp), color = softBgColor) {
                Text(
                  text = "${activeLesson.module.shortLabel} • ${activeLesson.level.label} • Topic #${activeLesson.number}",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = deepColor,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = activeLesson.topicName,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A),
                modifier = Modifier.testTag("ds_active_lesson_title")
              )
            }

            IconButton(
              onClick = { viewModel.toggleLessonBookmarked(activeLesson.id) },
              modifier = Modifier
                .size(48.dp)
                .testTag("ds_lesson_bookmark_button")
            ) {
              Icon(
                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark topic",
                tint = if (isBookmarked) Color(0xFFD97706) else Color(0xFF64748B)
              )
            }
          }

          OutlinedButton(
            onClick = { viewModel.toggleLessonCompleted(activeLesson.id) },
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("ds_lesson_complete_button")
          ) {
            Icon(
              imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
              contentDescription = "Mark lesson complete",
              tint = if (isCompleted) accentColor else Color(0xFF64748B),
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (isCompleted) "Completed (Tap to Unmark)" else "Mark Topic Completed",
              fontSize = 12.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = if (isCompleted) deepColor else Color(0xFF334155)
            )
          }

          HorizontalDivider(color = Color(0xFFF1F5F9))

          DsLessonTextSection(title = "1. Introduction", body = activeLesson.introduction)

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFECFDF5),
            border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text("2. Definition & Core Concept", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = deepColor)
              Spacer(modifier = Modifier.height(4.dp))
              Text(activeLesson.definition, fontSize = 13.5.sp, lineHeight = 19.sp, color = Color(0xFF0F172A))
            }
          }

          DsLessonTextSection(title = "3. Detailed Explanation", body = activeLesson.detailedExplanation)

          if (activeLesson.classifications.isNotEmpty()) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
              Text("4. Types & Classifications", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
              activeLesson.classifications.forEach { item ->
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = Color(0xFFF8FAFC),
                  border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(item.name, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = deepColor)
                    Text(item.description, fontSize = 12.5.sp, color = Color(0xFF334155))
                    Text("Example: ${item.example}", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF475569))
                  }
                }
              }
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("5. Syntax & Formulas", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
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

          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("6. Runnable Programming Example", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            DsDarkCodeCard(
              label = activeLesson.primaryLanguage.fileName,
              code = activeLesson.primaryCode,
              language = activeLesson.primaryLanguage
            )
            if (!activeLesson.secondaryCode.isNullOrBlank() && activeLesson.secondaryLanguage != null) {
              DsDarkCodeCard(
                label = "${activeLesson.secondaryLanguage.label} Alternative (${activeLesson.secondaryLanguage.fileName})",
                code = activeLesson.secondaryCode,
                language = activeLesson.secondaryLanguage
              )
            }
            Button(
              onClick = {
                viewModel.openInLiveRunner(
                  title = activeLesson.topicName,
                  language = activeLesson.primaryLanguage,
                  code = activeLesson.primaryCode
                )
              },
              colors = ButtonDefaults.buttonColors(containerColor = accentColor),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier
                .fillMaxWidth()
                .testTag("ds_lesson_run_code_btn")
            ) {
              Icon(Icons.Default.Terminal, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Run ${activeLesson.primaryLanguage.label} Example in Live Runner", fontWeight = FontWeight.Bold)
            }
          }

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFF0FDF4),
            border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
              Text("7. Expected Input & Output", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = deepColor)
              Text("Input: ${activeLesson.expectedInput}", fontSize = 12.5.sp, color = Color(0xFF334155))
              Text(activeLesson.expectedOutput, fontFamily = FontFamily.Monospace, fontSize = 12.sp, lineHeight = 17.sp, color = Color(0xFF064E3B))
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text("8. Step-by-Step Code Explanation", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            activeLesson.stepByStepExplanation.forEach { item ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(modifier = Modifier.padding(10.dp)) {
                  Text(item.line, fontFamily = FontFamily.Monospace, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = deepColor)
                  Spacer(modifier = Modifier.height(2.dp))
                  Text(item.explanation, fontSize = 12.5.sp, color = Color(0xFF334155))
                }
              }
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("9. Real-World Applications", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            activeLesson.realWorldApplications.forEach { app ->
              Text("• $app", fontSize = 13.sp, color = Color(0xFF334155))
            }
          }

          if (activeLesson.advantages.isNotEmpty() || activeLesson.disadvantages.isNotEmpty()) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFFF8FAFC),
              border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("10. Advantages & Disadvantages", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFF0F172A))
                activeLesson.advantages.forEach { adv ->
                  Text("✓ Pro: $adv", fontSize = 12.5.sp, color = Color(0xFF065F46))
                }
                activeLesson.disadvantages.forEach { dis ->
                  Text("• Con: $dis", fontSize = 12.5.sp, color = Color(0xFF991B1B))
                }
              }
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("11. Important Points to Remember", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            activeLesson.importantPoints.forEach { pt ->
              Text("• $pt", fontSize = 13.sp, color = Color(0xFF334155))
            }
          }

          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("12. Practice Questions", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
            activeLesson.practiceQuestions.forEachIndexed { idx, pq ->
              Text("${idx + 1}. $pq", fontSize = 13.sp, color = Color(0xFF334155))
            }
          }

          // Inline Lesson MCQ Check
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Text("13. Topic Quick Check (MCQ)", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = deepColor)
              Text(activeLesson.mcq.question, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, color = Color(0xFF0F172A))

              activeLesson.mcq.options.forEachIndexed { idx, opt ->
                val picked = selectedOption == idx
                val isCorrectOpt = idx == activeLesson.mcq.correctIndex
                val bgColor = when {
                  isMcqSubmitted && isCorrectOpt -> Color(0xFFECFDF5)
                  isMcqSubmitted && picked && !isCorrectOpt -> Color(0xFFFEF2F2)
                  picked -> softBgColor
                  else -> Color.White
                }
                val borderColor = when {
                  isMcqSubmitted && isCorrectOpt -> Color(0xFF10B981)
                  isMcqSubmitted && picked && !isCorrectOpt -> Color(0xFFEF4444)
                  picked -> accentColor
                  else -> Color(0xFFE2E8F0)
                }

                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = bgColor,
                  border = BorderStroke(1.dp, borderColor),
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isMcqSubmitted) { mcqSelections[activeLesson.id] = idx }
                    .testTag("ds_lesson_mcq_opt_$idx")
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
                  onClick = { if (selectedOption != null) mcqSubmittedMap[activeLesson.id] = true },
                  enabled = selectedOption != null,
                  colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                  modifier = Modifier.testTag("ds_lesson_mcq_submit")
                ) {
                  Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Check Answer", fontWeight = FontWeight.Bold)
                }
              } else {
                val correct = selectedOption == activeLesson.mcq.correctIndex
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = if (correct) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                  modifier = Modifier.fillMaxWidth().testTag("ds_lesson_mcq_feedback")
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

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            OutlinedButton(
              onClick = { viewModel.openAdjacentLesson(-1) },
              enabled = activeIndex > 0,
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f).testTag("ds_prev_lesson_button")
            ) {
              Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Previous", fontSize = 12.5.sp)
            }
            Button(
              onClick = { viewModel.openAdjacentLesson(1) },
              enabled = activeIndex in 0 until viewModel.allLessons.lastIndex,
              colors = ButtonDefaults.buttonColors(containerColor = accentColor),
              shape = RoundedCornerShape(10.dp),
              modifier = Modifier.weight(1f).testTag("ds_next_lesson_button")
            ) {
              Text("Next Topic", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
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
private fun DsLessonTextSection(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
    Text(body, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF334155))
  }
}
