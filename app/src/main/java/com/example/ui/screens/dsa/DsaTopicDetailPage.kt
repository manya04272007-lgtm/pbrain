package com.example.ui.screens.dsa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Code
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.dsa.DsaLessonEnrichmentRepository
import com.example.model.CompilerLanguage
import com.example.model.DsaTopicContent
import com.example.model.DsaTopicId
import com.example.ui.components.CodeSnippetView
import com.example.ui.viewmodel.DsaCourseViewModel
import com.example.ui.viewmodel.DsaUiState

@Composable
fun DsaTopicDetailPage(
  topic: DsaTopicContent,
  uiState: DsaUiState,
  viewModel: DsaCourseViewModel,
  onBackToHome: () -> Unit,
  modifier: Modifier = Modifier
) {
  val accent = topic.id.accentColor
  val enrichment = DsaLessonEnrichmentRepository.forTopic(topic.id)

  Column(
    modifier = modifier
      .fillMaxSize()
      .verticalScroll(rememberScrollState())
      .padding(16.dp)
      .testTag("dsa_topic_detail_scroll"),
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    // Quick Topic Switcher + Back to Visual Cards
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      OutlinedButton(
        onClick = onBackToHome,
        shape = RoundedCornerShape(10.dp),
        modifier = Modifier
          .defaultMinSize(minHeight = 48.dp)
          .testTag("dsa_detail_back_home_btn")
      ) {
        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(modifier = Modifier.width(4.dp))
        Text("All 15 Topics", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
      }

      DsaTopicId.entries.forEach { tid ->
        val selected = tid == topic.id
        FilterChip(
          selected = selected,
          onClick = { viewModel.openTopic(tid) },
          label = { Text(tid.title, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = tid.accentColor.copy(alpha = 0.14f),
            selectedLabelColor = tid.accentColor
          ),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("dsa_topic_pill_${tid.id}")
        )
      }
    }

    // Topic Header Card
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier.padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
      ) {
        DsaTopicIllustration(topicId = topic.id, modifier = Modifier.size(64.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = topic.id.title,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF0F172A)
          )
          Text(
            text = topic.id.shortDescription,
            fontSize = 12.5.sp,
            color = Color(0xFF475569)
          )
        }
      }
    }

    // Learning Objectives (Enriched)
    if (enrichment != null) {
      DsaObjectivesCard(
        objectives = enrichment.learningObjectives,
        accent = accent
      )
    }

    // 1. Introduction
    DsaDetailSectionCard(title = "1. Introduction", accent = accent, tag = "dsa_section_introduction") {
      Text(topic.introduction, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF1E293B))
    }

    // 2. Definition
    DsaDetailSectionCard(title = "2. Definition", accent = accent, tag = "dsa_section_definition") {
      Text(topic.definition, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF1E293B))
    }

    // Detailed Concept Explanation & Important Terminology (Enriched)
    if (enrichment != null) {
      DsaDetailedExplanationCard(
        explanation = enrichment.detailedExplanation,
        whyAndWhen = enrichment.whyAndWhenToUse,
        accent = accent
      )
      DsaTerminologyCard(
        terms = enrichment.terminology,
        accent = accent
      )
    }

    // 3. Features
    DsaDetailSectionCard(title = "3. Features", accent = accent, tag = "dsa_section_features") {
      DsaBulletList(topic.features)
    }

    // 4. Types
    DsaDetailSectionCard(title = "4. Types", accent = accent, tag = "dsa_section_types") {
      DsaBulletList(topic.types)
    }

    // 5. Advantages
    DsaDetailSectionCard(title = "5. Advantages", accent = Color(0xFF059669), tag = "dsa_section_advantages") {
      DsaBulletList(topic.advantages)
    }

    // 6. Disadvantages
    DsaDetailSectionCard(title = "6. Disadvantages", accent = Color(0xFFD97706), tag = "dsa_section_disadvantages") {
      DsaBulletList(topic.disadvantages)
    }

    // 7. Applications
    DsaDetailSectionCard(title = "7. Applications", accent = accent, tag = "dsa_section_applications") {
      DsaBulletList(topic.applications)
    }

    // 8. Working Principle
    DsaDetailSectionCard(title = "8. Working Principle", accent = accent, tag = "dsa_section_working_principle") {
      Text(topic.workingPrinciple, fontSize = 13.5.sp, lineHeight = 20.sp, color = Color(0xFF1E293B))
    }

    // Step-by-Step Working & Visual Diagram / Flowchart (Enriched)
    if (enrichment != null) {
      DsaStepByStepWorkingCard(
        steps = enrichment.stepByStepWorking,
        accent = accent
      )
      DsaVisualDiagramCard(
        asciiDiagram = enrichment.visualDiagramAscii,
        caption = enrichment.visualFlowCaption,
        accent = accent
      )
    }

    // 9. Visual Demonstration (Interactive Animated Visualizer)
    DsaDetailSectionCard(title = "9. Visual Demonstration", accent = accent, tag = "dsa_section_visual_demonstration") {
      Text(topic.visualDemoCaption, fontSize = 12.5.sp, color = Color(0xFF475569))
      Spacer(modifier = Modifier.height(6.dp))
      DsaInteractiveVisualizerPanel(
        visualizerState = uiState.visualizer,
        onSelectMode = viewModel::selectVisualizerMode,
        onUpdateInputs = viewModel::updateVisualizerInputs,
        onStart = viewModel::startVisualization,
        onPause = viewModel::pauseVisualization,
        onNext = viewModel::nextStep,
        onPrevious = viewModel::previousStep,
        onReset = viewModel::resetVisualization,
        onSpeedChange = viewModel::setVisualizationSpeed
      )
    }

    // 10. Algorithm
    DsaDetailSectionCard(title = "10. Algorithm", accent = accent, tag = "dsa_section_algorithm") {
      topic.algorithmSteps.forEachIndexed { idx, line ->
        Text(
          text = "${idx + 1}. $line",
          fontSize = 13.sp,
          lineHeight = 19.sp,
          color = Color(0xFF1E293B)
        )
      }
    }

    // 11. Pseudocode
    DsaDetailSectionCard(title = "11. Pseudocode", accent = accent, tag = "dsa_section_pseudocode") {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF0F172A),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = topic.pseudocode.trim(),
          fontFamily = FontFamily.Monospace,
          fontSize = 12.sp,
          lineHeight = 18.sp,
          color = Color(0xFFE2E8F0),
          modifier = Modifier.padding(12.dp)
        )
      }
    }

    // 12. Time Complexity
    DsaDetailSectionCard(title = "12. Time Complexity", accent = Color(0xFF0284C7), tag = "dsa_section_time_complexity") {
      Text(
        text = topic.timeComplexity,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.5.sp,
        color = Color(0xFF0F172A)
      )
    }

    // 13. Space Complexity
    DsaDetailSectionCard(title = "13. Space Complexity", accent = Color(0xFF0F766E), tag = "dsa_section_space_complexity") {
      Text(
        text = topic.spaceComplexity,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        fontSize = 12.5.sp,
        color = Color(0xFF0F172A)
      )
    }

    // Best, Average & Worst Case Analysis Table (Enriched)
    if (enrichment != null) {
      DsaComplexityTableCard(
        rows = enrichment.complexityRows,
        accent = accent
      )
    }

    // 14. Programming Examples (C, C++, Java, Python)
    DsaDetailSectionCard(title = "14. Programming Examples", accent = accent, tag = "dsa_section_programming_examples") {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        val supported = listOf(CompilerLanguage.C, CompilerLanguage.CPP, CompilerLanguage.JAVA, CompilerLanguage.PYTHON)
        supported.forEach { lang ->
          val selected = uiState.selectedExampleLanguage == lang
          FilterChip(
            selected = selected,
            onClick = { viewModel.selectExampleLanguage(lang) },
            label = { Text(lang.displayName, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = accent.copy(alpha = 0.14f),
              selectedLabelColor = accent
            ),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_example_lang_${lang.name.lowercase()}")
          )
        }
      }
      val activeExample = topic.programmingExamples.firstOrNull { it.language == uiState.selectedExampleLanguage }
        ?: topic.programmingExamples.first()
      Spacer(modifier = Modifier.height(6.dp))
      CodeSnippetView(code = activeExample.code, language = activeExample.language)
      if (enrichment != null) {
        val activeLines = enrichment.lineByLineExplanations[activeExample.language].orEmpty()
        if (activeLines.isNotEmpty()) {
          Spacer(modifier = Modifier.height(8.dp))
          DsaLineByLineCard(
            languageName = activeExample.language.displayName,
            lines = activeLines,
            accent = accent
          )
        }
      }
    }

    // Dry Run, Mistakes, Interview Q&A, Practice Exercises & Summary (Enriched)
    if (enrichment != null) {
      DsaDryRunTableCard(
        title = enrichment.dryRunTitle,
        rows = enrichment.dryRunRows,
        accent = accent
      )
      DsaCommonMistakesCard(mistakes = enrichment.commonMistakes)
      DsaInterviewQaCard(qas = enrichment.interviewQas, accent = accent)
      DsaPracticeExercisesCard(exercises = enrichment.practiceExercises, accent = accent)
      DsaKeyPointsAndSummaryCard(
        keyPoints = enrichment.keyPoints,
        summary = enrichment.lessonSummary,
        accent = accent
      )
    }

    Button(
      onClick = { viewModel.openPracticeForTopic(topic) },
      colors = ButtonDefaults.buttonColors(containerColor = accent),
      shape = RoundedCornerShape(12.dp),
      modifier = Modifier
        .fillMaxWidth()
        .defaultMinSize(minHeight = 48.dp)
        .testTag("dsa_detail_practice_cta")
    ) {
      Icon(Icons.Default.Code, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text("Solve ${topic.id.title} Practice Exercises", fontWeight = FontWeight.Bold)
    }

    Spacer(modifier = Modifier.height(16.dp))
  }
}

@Composable
private fun DsaDetailSectionCard(
  title: String,
  accent: Color,
  tag: String,
  content: @Composable () -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag(tag)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(16.dp),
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
private fun DsaBulletList(items: List<String>) {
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
