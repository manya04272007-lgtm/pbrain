package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AiLesson
import com.example.ui.components.CodeSnippetView
import com.example.ui.viewmodel.AiCourseUiState
import com.example.ui.viewmodel.AiCourseViewModel

@Composable
fun AiLessonDetailCard(
  lesson: AiLesson,
  viewModel: AiCourseViewModel,
  uiState: AiCourseUiState
) {
  val isCompleted = uiState.progress.completedLessonIds.contains(lesson.id)
  val isBookmarked = uiState.progress.bookmarkedLessonIds.contains(lesson.id)
  val clipboardManager = LocalClipboardManager.current
  var copiedFeedback by remember(lesson.id) { mutableStateOf(false) }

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
          Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFEF3C7)) {
            Text(
              text = "Module ${lesson.module.number} • Topic #${lesson.number} • ${lesson.level.label}",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFFB45309),
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
            )
          }
          Spacer(modifier = Modifier.height(6.dp))
          Text(
            text = lesson.topicName,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF0F172A),
            modifier = Modifier.testTag("ai_active_lesson_title")
          )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
          IconButton(
            onClick = { viewModel.toggleLessonBookmarked(lesson.id) },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("ai_lesson_bookmark_btn")
          ) {
            Icon(
              imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
              contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark topic",
              tint = if (isBookmarked) Color(0xFFD97706) else Color(0xFF64748B)
            )
          }
          OutlinedButton(
            onClick = { viewModel.toggleLessonCompleted(lesson.id) },
            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("ai_lesson_complete_btn")
          ) {
            Icon(
              imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
              contentDescription = "Mark Topic Complete",
              tint = if (isCompleted) Color(0xFF059669) else Color(0xFF64748B),
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(if (isCompleted) "Done" else "Mark Done", fontSize = 11.5.sp)
          }
        }
      }

      HorizontalDivider(color = Color(0xFFF1F5F9))

      // 1. Topic Introduction
      AiLessonTextBlock(title = "1. Topic Introduction", body = lesson.introduction)

      // 2. Definition
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFFFFBEB),
        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Text("2. Definition", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Color(0xFFB45309))
          Spacer(modifier = Modifier.height(4.dp))
          Text(lesson.definition, fontSize = 13.5.sp, lineHeight = 19.sp, color = Color(0xFF0F172A))
        }
      }

      // 3. Detailed Explanation
      AiLessonTextBlock(title = "3. Detailed Explanation", body = lesson.detailedExplanation)

      // 4. Complete Concept Info
      AiLessonTextBlock(title = "4. Complete Concept Overview", body = lesson.completeConceptInfo)

      // 5. Important Terminology
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("5. Important Terminology", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        lesson.importantTerminology.forEach { term ->
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Text(term.term, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF4F46E5))
              Spacer(modifier = Modifier.height(2.dp))
              Text(term.meaning, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF334155))
            }
          }
        }
      }

      // 6. Types and Classifications
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("6. Types and Classifications", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        lesson.typesAndClassifications.forEach { item ->
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Text(item.name, fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFFB45309))
              Spacer(modifier = Modifier.height(2.dp))
              Text(item.description, fontSize = 12.5.sp, lineHeight = 18.sp, color = Color(0xFF334155))
            }
          }
        }
      }

      // 7. Working Principles & 8. Architecture Components
      AiLessonTextBlock(title = "7. Working Principles", body = lesson.workingPrinciples)
      AiLessonTextBlock(title = "8. Architecture Components", body = lesson.architectureComponents)

      // 9. Syntax / Mathematical Formula
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("9. Syntax & Core Formulation", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFF0F172A), modifier = Modifier.fillMaxWidth()) {
          Text(
            text = lesson.syntax,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = Color(0xFFE2E8F0),
            modifier = Modifier.padding(12.dp)
          )
        }
      }

      // 10. Working Python Program + Copy + Run in Compiler
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("10. Working Python Program", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        Text(lesson.exampleSummary, fontSize = 13.sp, color = Color(0xFF475569))
        CodeSnippetView(code = lesson.workingProgram)
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = {
              clipboardManager.setText(AnnotatedString(lesson.workingProgram))
              copiedFeedback = true
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.testTag("ai_lesson_copy_code_btn")
          ) {
            Icon(Icons.Default.ContentCopy, contentDescription = "Copy Python code", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(if (copiedFeedback) "Copied" else "Copy Code", fontWeight = FontWeight.SemiBold)
          }
          Button(
            onClick = {
              viewModel.openCodeInCompiler(
                title = lesson.topicName,
                code = lesson.workingProgram,
                stdin = lesson.sampleStdin
              )
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier.weight(1f).testTag("ai_lesson_try_compiler_btn")
          ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Run in Python Compiler", fontWeight = FontWeight.Bold)
          }
        }
      }

      // 11 & 12. Required Libraries & Execution Instructions
      AiLessonBulletSection(title = "11. Required Libraries", items = lesson.requiredLibraries)
      AiLessonTextBlock(title = "12. Execution Instructions", body = lesson.executionInstructions)

      // 13 & 14. Sample Input & Expected Output
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFECFDF5),
        border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text("13. Sample Input", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF065F46))
          Text(lesson.sampleInput, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF047857))
          if (lesson.sampleStdin.isNotBlank()) {
            Text(
              text = "Stdin: ${lesson.sampleStdin.replace("\n", " | ")}",
              fontFamily = FontFamily.Monospace,
              fontSize = 11.5.sp,
              color = Color(0xFF047857)
            )
          }
          Spacer(modifier = Modifier.height(4.dp))
          Text("14. Expected Output", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF065F46))
          Text(lesson.expectedOutput, fontFamily = FontFamily.Monospace, fontSize = 12.5.sp, color = Color(0xFF064E3B))
        }
      }

      // 15. Line-by-Line Code Explanation
      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("15. Line-by-Line Code Explanation", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        lesson.lineByLineExplanation.forEach { item ->
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(modifier = Modifier.padding(10.dp)) {
              Text(item.line, fontFamily = FontFamily.Monospace, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFFB45309))
              Spacer(modifier = Modifier.height(2.dp))
              Text(item.explanation, fontSize = 12.5.sp, color = Color(0xFF334155))
            }
          }
        }
      }

      // 16. Real-World Applications
      AiLessonBulletSection(title = "16. Real-World Applications", items = lesson.realWorldApplications)

      // 17. Advantages & Disadvantages
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFECFDF5),
          border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
          modifier = Modifier.weight(1f)
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("17a. Advantages", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF065F46))
            lesson.advantages.forEach { adv ->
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
            Text("17b. Limitations", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF991B1B))
            lesson.disadvantages.forEach { dis ->
              Text("• $dis", fontSize = 12.sp, lineHeight = 17.sp, color = Color(0xFF7F1D1D))
            }
          }
        }
      }

      // 18 & 19. Practical Use Cases & Important Notes
      AiLessonBulletSection(title = "18. Practical Use Cases", items = lesson.practicalUseCases)
      AiLessonBulletSection(title = "19. Important Notes & Pitfalls", items = lesson.importantNotes)

      // 20a. Practice Questions & 20b. Interview Questions
      Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text("20a. Practice Exercises", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        lesson.practiceQuestions.forEachIndexed { idx, pq ->
          Text("${idx + 1}. $pq", fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF334155))
        }
      }

      Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text("20b. Interview Questions", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
        lesson.interviewQuestions.forEach { qa ->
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

      // 21. Interactive Topic Check (MCQs)
      Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("21. Interactive Topic Check (MCQs)", fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFFB45309))
        lesson.mcqs.forEachIndexed { mcqIdx, mcq ->
          val key = viewModel.lessonMcqKey(lesson.id, mcqIdx)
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
                text = if (lesson.mcqs.size > 1) "Q${mcqIdx + 1}. ${mcq.question}" else mcq.question,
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
                  picked -> Color(0xFFFEF3C7)
                  else -> Color.White
                }
                val borderColor = when {
                  isMcqSubmitted && isCorrectOpt -> Color(0xFF10B981)
                  isMcqSubmitted && picked && !isCorrectOpt -> Color(0xFFEF4444)
                  picked -> Color(0xFFD97706)
                  else -> Color(0xFFE2E8F0)
                }
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = bgColor,
                  border = BorderStroke(1.dp, borderColor),
                  modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = !isMcqSubmitted) {
                      viewModel.selectLessonMcqOption(lesson.id, mcqIdx, idx)
                    }
                    .testTag("ai_lesson_mcq_${mcqIdx}_opt_$idx")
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
                  onClick = { viewModel.submitLessonMcq(lesson.id, mcqIdx) },
                  enabled = selectedOption != null,
                  colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                  modifier = Modifier.testTag("ai_lesson_mcq_${mcqIdx}_submit")
                ) {
                  Text("Check Answer", fontWeight = FontWeight.Bold)
                }
              } else {
                val correct = selectedOption == mcq.correctIndex
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = if (correct) Color(0xFFDCFCE7) else Color(0xFFFEE2E2),
                  modifier = Modifier.fillMaxWidth().testTag("ai_lesson_mcq_${mcqIdx}_feedback")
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
    }
  }
}

@Composable
private fun AiLessonTextBlock(title: String, body: String) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
    Text(body, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF334155))
  }
}

@Composable
private fun AiLessonBulletSection(title: String, items: List<String>) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    Text(title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = Color(0xFF0F172A))
    items.forEach { item ->
      Text("• $item", fontSize = 13.sp, lineHeight = 19.sp, color = Color(0xFF334155))
    }
  }
}
