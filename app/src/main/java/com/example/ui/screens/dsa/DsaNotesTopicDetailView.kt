package com.example.ui.screens.dsa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.outlined.Circle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.dsanotes.DsaNotesRepository
import com.example.model.CompilerLanguage
import com.example.model.DsaInterviewQuestion
import com.example.model.DsaNotesDifficulty
import com.example.model.DsaNotesDifficultyFilter
import com.example.model.DsaNotesTopic
import com.example.ui.components.CodeSnippetView
import com.example.ui.viewmodel.DsaCourseViewModel
import com.example.ui.viewmodel.DsaUiState

@Composable
fun DsaNotesTopicDetailView(
  topic: DsaNotesTopic,
  uiState: DsaUiState,
  viewModel: DsaCourseViewModel,
  modifier: Modifier = Modifier
) {
  val isTopicDone = uiState.completedNotesTopicIds.contains(topic.id)
  val prevTopic = DsaNotesRepository.previousTopic(topic.id)
  val nextTopic = DsaNotesRepository.nextTopic(topic.id)
  val allTopicQuestions = remember(topic.id) { DsaNotesRepository.questionsForTopic(topic.id) }
  val filteredQuestions = remember(
    topic.id,
    uiState.notesSearchQuery,
    uiState.notesDifficultyFilter,
    uiState.notesBookmarkedOnly,
    uiState.bookmarkedNotesQuestionIds
  ) {
    DsaNotesRepository.filterQuestions(
      topicId = topic.id,
      query = uiState.notesSearchQuery,
      difficultyFilter = uiState.notesDifficultyFilter,
      bookmarkedOnly = uiState.notesBookmarkedOnly,
      bookmarkedIds = uiState.bookmarkedNotesQuestionIds
    )
  }
  val solvedInTopic = allTopicQuestions.count { uiState.completedNotesQuestionIds.contains(it.id) }

  var selectedExampleLang by remember(topic.id) {
    mutableStateOf(uiState.notesRunner.selectedLanguage)
  }
  val activeExample = topic.runnableExamples.firstOrNull { it.language == selectedExampleLang }
    ?: topic.runnableExamples.first()

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 1100.dp)
        .verticalScroll(rememberScrollState())
        .padding(16.dp)
        .testTag("dsa_notes_topic_detail"),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      // Top Navigation & Prev/Next Topic Controls
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        OutlinedButton(
          onClick = { viewModel.openNotesCatalog() },
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("dsa_notes_topic_back_btn")
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("All 13 Topics", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedButton(
            onClick = { viewModel.openPreviousNotesTopic() },
            enabled = prevTopic != null,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_notes_prev_topic_btn")
          ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Topic", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Prev", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
          }

          Button(
            onClick = { viewModel.openNextNotesTopic() },
            enabled = nextTopic != null,
            colors = ButtonDefaults.buttonColors(containerColor = DsaAccentPrimary),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_notes_next_topic_btn")
          ) {
            Text("Next", fontSize = 12.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.width(4.dp))
            Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Topic", modifier = Modifier.size(16.dp))
          }
        }
      }

      // Topic Hero Header Card
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFEFF6FF)) {
              Text(
                text = "Topic ${topic.order} of 13 • ${allTopicQuestions.size} Questions",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = DsaAccentPrimary,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
              )
            }
            Text(
              text = "Solved: $solvedInTopic/${allTopicQuestions.size}",
              fontSize = 12.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF059669)
            )
          }

          Text(
            text = "${topic.order}. ${topic.title}",
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF0F172A)
          )
          Text(
            text = topic.subtitle,
            fontSize = 13.sp,
            color = Color(0xFF475569)
          )

          OutlinedButton(
            onClick = { viewModel.toggleNotesTopicCompleted(topic.id) },
            shape = RoundedCornerShape(10.dp),
            border = BorderStroke(
              1.dp,
              if (isTopicDone) Color(0xFF059669) else Color(0xFFCBD5E1)
            ),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_notes_topic_complete_btn")
          ) {
            Icon(
              imageVector = if (isTopicDone) Icons.Default.CheckCircle else Icons.Outlined.Circle,
              contentDescription = null,
              tint = if (isTopicDone) Color(0xFF059669) else Color(0xFF64748B),
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (isTopicDone) "Topic Completed" else "Mark Topic Completed",
              fontWeight = FontWeight.Bold,
              fontSize = 12.5.sp,
              color = if (isTopicDone) Color(0xFF059669) else Color(0xFF0F172A)
            )
          }
        }
      }

      // Know Before You Start (Exact PDF checklist)
      DsaNotesSectionCard(title = "Know Before You Start (PDF Checklist)", accent = Color(0xFF1D4ED8)) {
        topic.knowBeforeYouStart.forEach { item ->
          Text(
            text = "• $item",
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = Color(0xFF1E293B),
            fontWeight = FontWeight.Medium
          )
        }
      }

      // Visual Diagram
      DsaNotesSectionCard(title = "Visual Concept Diagram", accent = DsaAccentPrimary) {
        DsaNotesDiagramCard(
          diagramType = topic.diagramType,
          caption = topic.diagramCaption
        )
      }

      // Core Notes Sections
      DsaNotesSectionCard(title = "1. Introduction", accent = DsaAccentPrimary) {
        Text(topic.introduction, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF1E293B))
      }

      DsaNotesSectionCard(title = "2. Definition", accent = DsaAccentPrimary) {
        Text(topic.definition, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF1E293B))
      }

      DsaNotesSectionCard(title = "3. Detailed Explanation", accent = DsaAccentPrimary) {
        Text(topic.detailedExplanation, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF1E293B))
      }

      DsaNotesSectionCard(title = "4. Important Concepts", accent = DsaAccentPrimary) {
        DsaNotesBullets(topic.importantConcepts)
      }

      DsaNotesSectionCard(title = "5. How It Works", accent = DsaAccentPrimary) {
        Text(topic.howItWorks, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF1E293B))
      }

      DsaNotesSectionCard(title = "6. Advantages & Real-World Applications", accent = Color(0xFF059669)) {
        Text("Advantages", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = Color(0xFF065F46))
        DsaNotesBullets(topic.advantages)
        Spacer(modifier = Modifier.height(6.dp))
        Text("Applications", fontWeight = FontWeight.Bold, fontSize = 12.5.sp, color = DsaAccentPrimary)
        DsaNotesBullets(topic.applications)
      }

      DsaNotesSectionCard(title = "7. Syntax & Template", accent = Color(0xFF1E293B)) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFF0F172A),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = topic.syntaxSummary.trim(),
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = Color(0xFFE2E8F0),
            modifier = Modifier.padding(12.dp)
          )
        }
      }

      // Time & Space Complexity Side-by-Side
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        DsaNotesSectionCard(
          title = "Time Complexity",
          accent = Color(0xFF0284C7),
          modifier = Modifier.weight(1f)
        ) {
          Text(
            text = topic.timeComplexity,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF0F172A)
          )
        }
        DsaNotesSectionCard(
          title = "Space Complexity",
          accent = Color(0xFF0F766E),
          modifier = Modifier.weight(1f)
        ) {
          Text(
            text = topic.spaceComplexity,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF0F172A)
          )
        }
      }

      // Interview Preparation Notes
      DsaNotesSectionCard(title = "8. Interview Preparation Notes", accent = Color(0xFFB45309)) {
        DsaNotesBullets(topic.interviewPrepNotes)
      }

      // Runnable Topic Examples (C, C++, Java, Python)
      DsaNotesSectionCard(title = "9. Runnable Programming Examples (C, C++, Java, Python)", accent = DsaAccentPrimary) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          listOf(CompilerLanguage.C, CompilerLanguage.CPP, CompilerLanguage.JAVA, CompilerLanguage.PYTHON).forEach { lang ->
            val selected = activeExample.language == lang
            FilterChip(
              selected = selected,
              onClick = {
                selectedExampleLang = lang
                viewModel.loadTopicExampleIntoRunner(topic.id, lang)
              },
              label = { Text(lang.displayName, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = DsaAccentPrimary,
                selectedLabelColor = Color.White
              ),
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("dsa_notes_topic_example_lang_${lang.name.lowercase()}")
            )
          }
        }

        Text(
          text = activeExample.title,
          fontWeight = FontWeight.Bold,
          fontSize = 13.5.sp,
          color = Color(0xFF0F172A)
        )
        Text(
          text = "Problem: ${activeExample.problemStatement}",
          fontSize = 12.5.sp,
          lineHeight = 18.sp,
          color = Color(0xFF334155)
        )

        CodeSnippetView(code = activeExample.sourceCode, language = activeExample.language)

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC),
          border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "Sample Input: ${activeExample.sampleInput.replace("\n", " | ")}",
              fontFamily = FontFamily.Monospace,
              fontSize = 11.5.sp,
              color = Color(0xFF334155)
            )
            Text(
              text = "Expected Output: ${activeExample.expectedOutput}",
              fontFamily = FontFamily.Monospace,
              fontSize = 11.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF059669)
            )
            Text(
              text = "Explanation: ${activeExample.stepByStepExplanation}",
              fontSize = 12.sp,
              lineHeight = 17.sp,
              color = Color(0xFF475569)
            )
            Text(
              text = "Time: ${activeExample.timeComplexity}  •  Space: ${activeExample.spaceComplexity}",
              fontFamily = FontFamily.Monospace,
              fontSize = 11.sp,
              color = DsaAccentPrimary,
              fontWeight = FontWeight.SemiBold
            )
          }
        }

        Button(
          onClick = {
            viewModel.loadTopicExampleIntoRunner(topic.id, activeExample.language)
            viewModel.runNotesCode()
          },
          colors = ButtonDefaults.buttonColors(containerColor = DsaAccentPrimary),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .testTag("dsa_notes_topic_load_run_btn")
        ) {
          Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(modifier = Modifier.width(6.dp))
          Text("Run ${activeExample.language.displayName} Example in Compiler", fontWeight = FontWeight.Bold)
        }
      }

      // Embedded Interactive Compiler Panel
      DsaNotesRunnerPanel(
        runner = uiState.notesRunner,
        onSelectLanguage = viewModel::selectNotesRunnerLanguage,
        onCodeChange = viewModel::updateNotesRunnerCode,
        onStdinChange = viewModel::updateNotesRunnerStdin,
        onRunCode = viewModel::runNotesCode,
        onResetSample = viewModel::resetNotesRunnerSample,
        onClearOutput = viewModel::clearNotesRunnerOutput
      )

      // Topic Interview Questions Section
      DsaNotesSectionCard(
        title = "Topic ${topic.order} Interview Questions (${filteredQuestions.size}/${allTopicQuestions.size})",
        accent = Color(0xFF0F172A)
      ) {
        if (filteredQuestions.isEmpty()) {
          Text(
            text = "No questions match the active search or filter.",
            fontSize = 13.sp,
            color = Color(0xFF64748B)
          )
        } else {
          Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            filteredQuestions.forEach { question ->
              DsaNotesQuestionRowCard(
                question = question,
                isCompleted = uiState.completedNotesQuestionIds.contains(question.id),
                isBookmarked = uiState.bookmarkedNotesQuestionIds.contains(question.id),
                onOpen = { viewModel.openNotesQuestion(question.id) },
                onToggleComplete = { viewModel.toggleNotesQuestionCompleted(question.id) },
                onToggleBookmark = { viewModel.toggleNotesQuestionBookmarked(question.id) },
                cardTestTag = "dsa_notes_topic_question_row_${question.id}"
              )
            }
          }
        }
      }

      Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
internal fun DsaNotesQuestionRowCard(
  question: DsaInterviewQuestion,
  isCompleted: Boolean,
  isBookmarked: Boolean,
  onOpen: () -> Unit,
  onToggleComplete: () -> Unit,
  onToggleBookmark: () -> Unit,
  cardTestTag: String
) {
  Surface(
    shape = RoundedCornerShape(14.dp),
    color = if (isCompleted) Color(0xFFF0FDF4) else Color(0xFFF8FAFC),
    border = BorderStroke(1.dp, if (isCompleted) Color(0xFF86EFAC) else Color(0xFFE2E8F0)),
    modifier = Modifier
      .fillMaxWidth()
      .clickable(onClick = onOpen)
      .testTag(cardTestTag)
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(horizontal = 12.dp, vertical = 10.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      IconButton(
        onClick = onToggleComplete,
        modifier = Modifier
          .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
          .testTag("dsa_notes_q_toggle_complete_btn_${question.id}")
      ) {
        Icon(
          imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Outlined.Circle,
          contentDescription = if (isCompleted) "Mark incomplete" else "Mark completed",
          tint = if (isCompleted) Color(0xFF059669) else Color(0xFF94A3B8)
        )
      }

      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Text(
          text = "#${question.numberInTopic} ${question.title}",
          fontSize = 13.5.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF0F172A),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis
        )
        Row(
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalAlignment = Alignment.CenterVertically
        ) {
          DsaNotesDifficultyBadge(difficulty = question.difficulty)
          Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFEFF6FF)) {
            Text(
              text = question.keyIdeaPattern,
              fontSize = 10.5.sp,
              fontWeight = FontWeight.Medium,
              color = DsaAccentPrimary,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
            )
          }
        }
      }

      IconButton(
        onClick = onToggleBookmark,
        modifier = Modifier
          .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
          .testTag("dsa_notes_q_bookmark_btn_${question.id}")
      ) {
        Icon(
          imageVector = if (isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
          contentDescription = if (isBookmarked) "Remove bookmark" else "Bookmark question",
          tint = if (isBookmarked) Color(0xFF2563EB) else Color(0xFF64748B)
        )
      }
    }
  }
}

@Composable
internal fun DsaNotesDifficultyBadge(difficulty: DsaNotesDifficulty) {
  val (bg, fg) = when (difficulty) {
    DsaNotesDifficulty.EASY -> Color(0xFFDCFCE7) to Color(0xFF15803D)
    DsaNotesDifficulty.MEDIUM -> Color(0xFFFEF3C7) to Color(0xFFB45309)
    DsaNotesDifficulty.EASY_MEDIUM -> Color(0xFFE0F2FE) to Color(0xFF0369A1)
    DsaNotesDifficulty.HARD -> Color(0xFFFEE2E2) to Color(0xFFB91C1C)
  }
  Surface(shape = RoundedCornerShape(6.dp), color = bg) {
    Text(
      text = difficulty.label,
      fontSize = 10.5.sp,
      fontWeight = FontWeight.Bold,
      color = fg,
      modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
    )
  }
}

@Composable
internal fun DsaNotesSectionCard(
  title: String,
  accent: Color,
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    modifier = modifier.fillMaxWidth()
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.ExtraBold,
        color = accent
      )
      content()
    }
  }
}

@Composable
internal fun DsaNotesBullets(items: List<String>) {
  Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
    items.forEach { item ->
      Text(
        text = "• $item",
        fontSize = 13.sp,
        lineHeight = 19.sp,
        color = Color(0xFF334155)
      )
    }
  }
}
