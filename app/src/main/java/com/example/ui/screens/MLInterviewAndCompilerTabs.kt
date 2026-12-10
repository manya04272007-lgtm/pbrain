package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CPracticalProgram
import com.example.ui.components.CodeSnippetView
import com.example.ui.components.PbrainSearchBar
import com.example.ui.viewmodel.MLCourseUiState
import com.example.ui.viewmodel.MLCourseViewModel

@Composable
fun MLInterviewTab(
  viewModel: MLCourseViewModel,
  uiState: MLCourseUiState,
  modifier: Modifier = Modifier
) {
  val query = uiState.interviewSearchQuery.trim().lowercase()
  val filtered = remember(uiState.selectedInterviewCategory, query, viewModel.allInterviewQuestions) {
    viewModel.allInterviewQuestions.filter { iq ->
      val catOk = uiState.selectedInterviewCategory == "All" ||
        iq.category.equals(uiState.selectedInterviewCategory, ignoreCase = true)
      val qOk = query.isEmpty() ||
        iq.question.lowercase().contains(query) ||
        iq.answer.lowercase().contains(query) ||
        iq.category.lowercase().contains(query)
      catOk && qOk
    }
  }

  Column(modifier = modifier.fillMaxSize()) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(Color.White)
        .padding(horizontal = 16.dp, vertical = 10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      PbrainSearchBar(
        query = uiState.interviewSearchQuery,
        onQueryChange = { viewModel.onInterviewSearchChanged(it) },
        placeholderText = "Search ${viewModel.allInterviewQuestions.size} ML interview questions...",
        modifier = Modifier.testTag("ml_interview_search")
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState())
          .testTag("ml_interview_categories_row"),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        viewModel.interviewCategories.forEach { cat ->
          val selected = uiState.selectedInterviewCategory == cat
          FilterChip(
            selected = selected,
            onClick = { viewModel.selectInterviewCategory(cat) },
            label = { Text(cat, fontSize = 12.sp) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = Color(0xFFFFE4E6),
              selectedLabelColor = Color(0xFF9F1239)
            ),
            modifier = Modifier.testTag("ml_iq_cat_${cat.lowercase().replace(" ", "_")}")
          )
        }
      }
    }

    if (filtered.isEmpty()) {
      Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        modifier = Modifier.fillMaxWidth().padding(16.dp)
      ) {
        Text(
          text = "No interview questions match \"${uiState.interviewSearchQuery}\".",
          color = Color(0xFF64748B),
          modifier = Modifier.padding(16.dp)
        )
      }
    } else {
      LazyColumn(
        modifier = Modifier
          .fillMaxSize()
          .testTag("ml_interview_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        items(filtered, key = { it.id }) { item ->
          val expanded = uiState.expandedInterviewIds.contains(item.id)
          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
            modifier = Modifier
              .fillMaxWidth()
              .clickable { viewModel.toggleInterviewExpanded(item.id) }
              .testTag("ml_iq_card_${item.id}")
          ) {
            Column(modifier = Modifier.padding(14.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFFFE4E6)) {
                  Text(
                    text = "#${item.number} • ${item.category}",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF9F1239),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                  )
                }
                Icon(
                  imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                  contentDescription = if (expanded) "Collapse answer" else "Expand answer",
                  tint = Color(0xFF64748B)
                )
              }
              Spacer(modifier = Modifier.height(6.dp))
              Text(
                text = item.question,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = Color(0xFF0F172A)
              )
              if (expanded) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = item.answer,
                  fontSize = 13.sp,
                  lineHeight = 19.sp,
                  color = Color(0xFF334155)
                )
                item.codeExample?.let { snippet ->
                  Spacer(modifier = Modifier.height(8.dp))
                  CodeSnippetView(code = snippet)
                  Spacer(modifier = Modifier.height(6.dp))
                  OutlinedButton(
                    onClick = {
                      viewModel.openCodeInCompiler(
                        title = "Interview #${item.number}: ${item.category}",
                        code = snippet
                      )
                    },
                    modifier = Modifier.testTag("ml_iq_run_${item.id}")
                  ) {
                    Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Run Example in Python Compiler", fontSize = 12.sp)
                  }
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
fun MLCompilerTab(
  viewModel: MLCourseViewModel,
  uiState: MLCourseUiState,
  modifier: Modifier = Modifier
) {
  val samplePrograms = remember(viewModel.allPrograms) {
    viewModel.allPrograms.take(10).map { prog ->
      CPracticalProgram(
        id = prog.id,
        number = prog.number,
        title = prog.title,
        kannadaTitle = prog.category.label,
        sourceCode = prog.sourceCode,
        explanation = prog.explanation,
        kannadaMeaning = prog.problemDescription,
        sampleStdin = prog.sampleStdin,
        expectedOutput = prog.expectedOutput
      )
    }
  }

  CCompilerTab(
    compilerState = uiState.compilerState,
    samplePrograms = samplePrograms,
    savedPrograms = uiState.progress.savedPrograms,
    onSelectLanguage = { viewModel.selectCompilerLanguage(it) },
    onCodeChange = { viewModel.updateCompilerCode(it) },
    onClearCodeClick = { viewModel.clearCompilerCode() },
    onStdinChange = { viewModel.updateCompilerStdin(it) },
    onRunClick = { viewModel.runCompilerCode() },
    onResetClick = { viewModel.resetCompilerCode() },
    onClearOutputClick = { viewModel.clearCompilerOutput() },
    onSelectSample = { title, code, stdin -> viewModel.openCodeInCompiler(title, code, stdin) },
    onSaveProgram = { viewModel.saveCurrentProgram(it) },
    onLoadSavedProgram = { viewModel.loadSavedProgram(it) },
    onDeleteSavedProgram = { viewModel.deleteSavedProgram(it) },
    onSubmitInteractiveInput = { viewModel.submitInteractiveInput(it) },
    onSendEof = { viewModel.sendInteractiveEof() },
    modifier = modifier
  )
}
