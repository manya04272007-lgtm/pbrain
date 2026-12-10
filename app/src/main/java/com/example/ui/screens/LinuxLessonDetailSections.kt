package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.LinuxLesson
import com.example.ui.viewmodel.LinuxCourseUiState
import com.example.ui.viewmodel.LinuxCourseViewModel

@Composable
fun LinuxLessonDetailBody(
  lesson: LinuxLesson,
  uiState: LinuxCourseUiState,
  viewModel: LinuxCourseViewModel,
  modifier: Modifier = Modifier
) {
  val isCompleted = uiState.progress.completedLessonIds.contains(lesson.id)
  val isBookmarked = uiState.progress.bookmarkedLessonIds.contains(lesson.id)
  val (lvlBg, lvlFg) = linuxLevelColors(lesson.level)

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    // Header Card
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
      modifier = Modifier.fillMaxWidth()
    ) {
      Column(modifier = Modifier.padding(16.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            LinuxPillBadge(
              text = "Topic #${lesson.number}/358",
              containerColor = MaterialTheme.colorScheme.secondaryContainer,
              contentColor = MaterialTheme.colorScheme.onSecondaryContainer
            )
            LinuxPillBadge(text = lesson.level.label, containerColor = lvlBg, contentColor = lvlFg)
          }
          Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(
              onClick = { viewModel.toggleLessonBookmarked(lesson.id) },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("linux_lesson_bookmark_btn")
            ) {
              Icon(
                imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark topic",
                tint = if (isBookmarked) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            IconButton(
              onClick = { viewModel.toggleLessonCompleted(lesson.id) },
              modifier = Modifier
                .minimumInteractiveComponentSize()
                .testTag("linux_lesson_complete_btn")
            ) {
              Icon(
                imageVector = if (isCompleted) Icons.Filled.CheckCircle else Icons.Outlined.CheckCircle,
                contentDescription = if (isCompleted) "Mark incomplete" else "Mark topic completed",
                tint = if (isCompleted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
          }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
          text = lesson.topicName,
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.ExtraBold,
          color = MaterialTheme.colorScheme.onSurface
        )
        Text(
          text = "Module ${lesson.module.number}: ${lesson.module.title}",
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.secondary,
          fontWeight = FontWeight.SemiBold
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(lesson.introduction, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
      }
    }

    LinuxSectionCard(title = "Definition & Core Concept") {
      Text(lesson.definition, fontWeight = FontWeight.SemiBold, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurface)
      Text(lesson.detailedExplanation, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      Text(lesson.completeConceptInfo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
    }

    if (lesson.importantTerminology.isNotEmpty()) {
      LinuxSectionCard(title = "Important Terminology") {
        lesson.importantTerminology.forEach { term ->
          Text("• ${term.term}: ${term.meaning}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
        }
      }
    }

    if (lesson.typesAndClassifications.isNotEmpty()) {
      LinuxSectionCard(title = "Types & Classifications") {
        lesson.typesAndClassifications.forEach { item ->
          Text("• ${item.name} — ${item.description}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }

    LinuxSectionCard(title = "Working Principles & Architecture") {
      Text("Flow: ${lesson.workingPrinciples}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
      Text("Architecture: ${lesson.architectureSummary}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }

    LinuxSectionCard(title = "Syntax & Command Reference") {
      Text(lesson.syntax, fontFamily = FontFamily.Monospace, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
      Text(lesson.commandDescription, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
      lesson.commandOptions.forEach { opt ->
        Text("• ${opt.flag} -> ${opt.description}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
      }
    }

    // Runnable Program + Stdin + Output
    LinuxCodeBlockCard(
      code = lesson.workingProgram,
      language = lesson.codeLanguage,
      headerLabel = "Runnable ${lesson.codeLanguage.defaultCompilerVersion}",
      onRunInTerminal = { viewModel.openLessonInCompiler(lesson) },
      runButtonTag = "linux_lesson_run_button"
    )

    LinuxSectionCard(title = "Sample Input & Expected Output") {
      if (lesson.sampleStdin.isNotBlank()) {
        Text("Stdin:\n${lesson.sampleStdin.trimEnd()}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
      } else if (lesson.sampleInput.isNotBlank()) {
        Text("Input: ${lesson.sampleInput}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.secondary)
      }
      Text("Expected Output:\n${lesson.expectedOutput}", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
      if (lesson.lineByLineExplanation.isNotEmpty()) {
        Spacer(modifier = Modifier.height(4.dp))
        Text("Line-by-Line Breakdown:", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.primary)
        lesson.lineByLineExplanation.forEach { le ->
          Text("• `${le.line}` -> ${le.explanation}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
      }
    }

    LinuxSectionCard(title = "Practical Applications, Pros & Pitfalls") {
      lesson.realWorldApplications.forEach { Text("Use Case: $it", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface) }
      lesson.advantages.forEach { Text("+ Advantage: $it", fontSize = 12.sp, color = MaterialTheme.colorScheme.tertiary) }
      lesson.disadvantages.forEach { Text("- Tradeoff: $it", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant) }
      lesson.commonErrors.forEach { Text("! Common Error: $it", fontSize = 12.sp, color = MaterialTheme.colorScheme.error) }
      lesson.troubleshooting.forEach { Text("? Fix: $it", fontSize = 12.sp, color = MaterialTheme.colorScheme.primary) }
      lesson.importantNotes.forEach { Text("Note: $it", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = MaterialTheme.colorScheme.onSurface) }
    }

    if (lesson.interviewQuestions.isNotEmpty() || lesson.practiceQuestions.isNotEmpty()) {
      LinuxSectionCard(title = "Interview Prep & Practice Tasks") {
        lesson.interviewQuestions.forEach { qa ->
          Text("Q: ${qa.question}", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurface)
          Text("A: ${qa.answer}", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        lesson.practiceQuestions.forEach { task ->
          Text("Challenge: $task", fontSize = 12.sp, color = MaterialTheme.colorScheme.secondary)
        }
      }
    }

    lesson.mcqs.forEachIndexed { idx, mcq ->
      val key = viewModel.lessonMcqKey(lesson.id, idx)
      val chosen = uiState.lessonMcqSelections[key]
      val submitted = uiState.lessonMcqSubmittedKeys.contains(key)
      LinuxSectionCard(title = "Quick Check MCQ") {
        Text(mcq.question, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurface)
        mcq.options.forEachIndexed { optIdx, optText ->
          Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
              .fillMaxWidth()
              .minimumInteractiveComponentSize()
              .clickable(enabled = !submitted) {
                viewModel.selectLessonMcqOption(lesson.id, idx, optIdx)
              }
              .testTag("linux_lesson_mcq_opt_${idx}_$optIdx")
          ) {
            RadioButton(
              selected = chosen == optIdx,
              onClick = { viewModel.selectLessonMcqOption(lesson.id, idx, optIdx) },
              enabled = !submitted
            )
            Text(optText, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurface)
          }
        }
        Button(
          onClick = { viewModel.submitLessonMcq(lesson.id, idx) },
          enabled = !submitted && chosen != null,
          modifier = Modifier.minimumInteractiveComponentSize().testTag("linux_lesson_mcq_submit_$idx")
        ) {
          Text(if (submitted) "Checked" else "Check Answer")
        }
        if (submitted) {
          val ok = chosen == mcq.correctIndex
          Text(
            text = if (ok) "Correct! ${mcq.explanation}" else "Answer: ${mcq.options.getOrNull(mcq.correctIndex).orEmpty()} — ${mcq.explanation}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = if (ok) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
          )
        }
      }
    }

    // Previous / Next Lesson Controls
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      OutlinedButton(
        onClick = { viewModel.openPreviousLesson() },
        enabled = viewModel.hasPreviousLesson(lesson.id),
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .testTag("linux_lesson_prev_btn")
      ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("Previous")
      }
      Button(
        onClick = { viewModel.openNextLesson() },
        enabled = viewModel.hasNextLesson(lesson.id),
        modifier = Modifier
          .weight(1f)
          .minimumInteractiveComponentSize()
          .testTag("linux_lesson_next_btn")
      ) {
        Text("Next Topic")
        Spacer(modifier = Modifier.width(4.dp))
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, modifier = Modifier.size(16.dp))
      }
    }
  }
}
