package com.example.ui.screens.dsa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CompilerLanguage
import com.example.model.DsaDifficulty
import com.example.model.DsaPracticeCategory
import com.example.ui.components.PbrainCodeEditorCard
import com.example.ui.viewmodel.DsaCourseViewModel
import com.example.ui.viewmodel.DsaUiState

/**
 * Pure Practical Coding Practice Zone — strictly ZERO MCQs, quizzes, or trivia.
 */
@Composable
fun DsaPracticeTab(
  viewModel: DsaCourseViewModel,
  uiState: DsaUiState,
  modifier: Modifier = Modifier
) {
  val supportedLanguages = remember {
    listOf(CompilerLanguage.C, CompilerLanguage.CPP, CompilerLanguage.JAVA, CompilerLanguage.PYTHON)
  }

  val filteredProblems = remember(
    uiState.selectedPracticeCategory,
    uiState.selectedPracticeDifficulty,
    viewModel.allProblems
  ) {
    viewModel.filteredProblems()
  }

  val activeProblem = filteredProblems.firstOrNull { it.id == uiState.activeProblemId }
    ?: filteredProblems.firstOrNull()
    ?: viewModel.allProblems.first()

  val isSolved = uiState.solvedProblemIds.contains(activeProblem.id)

  var editorValue by remember(activeProblem.id, uiState.selectedPracticeLanguage) {
    mutableStateOf(TextFieldValue(uiState.codeInput, TextRange(uiState.codeInput.length)))
  }

  LaunchedEffect(uiState.codeInput) {
    if (editorValue.text != uiState.codeInput) {
      val clamped = editorValue.selection.start.coerceIn(0, uiState.codeInput.length)
      editorValue = TextFieldValue(uiState.codeInput, TextRange(clamped))
    }
  }

  val editorFileName = when (uiState.selectedPracticeLanguage) {
    CompilerLanguage.C -> "main.c"
    CompilerLanguage.CPP -> "main.cpp"
    CompilerLanguage.JAVA -> "Main.java"
    else -> "solution.py"
  }

  BoxWithConstraints(
    modifier = modifier.fillMaxSize(),
    contentAlignment = Alignment.TopCenter
  ) {
    val isWideSplit = maxWidth >= 960.dp

    Column(
      modifier = Modifier
        .fillMaxSize()
        .widthIn(max = 1240.dp)
        .verticalScroll(rememberScrollState())
        .padding(16.dp)
        .testTag("dsa_practice_scroll"),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
    // 1. Programming Language Selector (C, C++, Java, Python)
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      supportedLanguages.forEach { lang ->
        val selected = uiState.selectedPracticeLanguage == lang
        FilterChip(
          selected = selected,
          onClick = { viewModel.selectPracticeLanguage(lang) },
          label = { Text(lang.displayName, fontSize = 12.sp, fontWeight = FontWeight.Bold) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFFDBEAFE),
            selectedLabelColor = Color(0xFF1E40AF)
          ),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("dsa_practice_lang_${lang.name.lowercase()}")
        )
      }
    }

    // 2. Category Filter Strip
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FilterChip(
        selected = uiState.selectedPracticeCategory == null,
        onClick = { viewModel.selectPracticeCategory(null) },
        label = { Text("All (${viewModel.allProblems.size})", fontSize = 12.sp) },
        modifier = Modifier
          .defaultMinSize(minHeight = 48.dp)
          .testTag("dsa_practice_cat_all")
      )
      DsaPracticeCategory.entries.forEach { cat ->
        val count = viewModel.allProblems.count { it.category == cat }
        FilterChip(
          selected = uiState.selectedPracticeCategory == cat,
          onClick = { viewModel.selectPracticeCategory(cat) },
          label = { Text("${cat.label} ($count)", fontSize = 12.sp) },
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("dsa_practice_cat_${cat.name.lowercase()}")
        )
      }
    }

    // 3. Difficulty Filter Strip
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FilterChip(
        selected = uiState.selectedPracticeDifficulty == null,
        onClick = { viewModel.selectPracticeDifficulty(null) },
        label = { Text("All Levels", fontSize = 12.sp) },
        modifier = Modifier
          .defaultMinSize(minHeight = 48.dp)
          .testTag("dsa_practice_diff_all")
      )
      DsaDifficulty.entries.forEach { diff ->
        FilterChip(
          selected = uiState.selectedPracticeDifficulty == diff,
          onClick = { viewModel.selectPracticeDifficulty(diff) },
          label = { Text(diff.label, fontSize = 12.sp) },
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("dsa_practice_diff_${diff.name.lowercase()}")
        )
      }
    }

    // 4. Problem Selector Strip
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      filteredProblems.forEach { problem ->
        val selected = problem.id == activeProblem.id
        val solved = uiState.solvedProblemIds.contains(problem.id)
        FilterChip(
          selected = selected,
          onClick = { viewModel.selectPracticeProblem(problem.id) },
          leadingIcon = if (solved) {
            {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = "Solved",
                tint = Color(0xFF059669),
                modifier = Modifier.size(16.dp)
              )
            }
          } else null,
          label = { Text("${problem.number}. ${problem.title}", fontSize = 12.sp) },
          colors = FilterChipDefaults.filterChipColors(
            selectedContainerColor = Color(0xFFEFF6FF),
            selectedLabelColor = Color(0xFF1D4ED8)
          ),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("dsa_problem_chip_${problem.id}")
        )
      }
    }

    // 5. Problem Specification Card
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("dsa_practice_problem_card")
    ) {
      Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = "#${activeProblem.number} ${activeProblem.title}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.ExtraBold,
            color = Color(0xFF0F172A),
            modifier = Modifier.weight(1f)
          )
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
            DsaDifficultyPill(activeProblem.difficulty)
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = if (isSolved) Color(0xFFDCFCE7) else Color(0xFFEFF6FF)
            ) {
              Text(
                text = if (isSolved) "Passed" else activeProblem.category.label,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSolved) Color(0xFF166534) else Color(0xFF1D4ED8),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          }
        }

        Text(
          text = activeProblem.description,
          fontSize = 13.5.sp,
          lineHeight = 19.sp,
          color = Color(0xFF334155)
        )

        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC),
          border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text("Sample Input:", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color(0xFF0F172A))
            Text(activeProblem.sampleInput, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF1E40AF))
            Spacer(modifier = Modifier.height(2.dp))
            Text("Expected Output:", fontWeight = FontWeight.Bold, fontSize = 11.5.sp, color = Color(0xFF0F172A))
            Text(activeProblem.expectedOutput, fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF065F46))
          }
        }
      }
    }

    val editorAndControls: @Composable () -> Unit = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        PbrainCodeEditorCard(
          value = editorValue,
          onValueChange = { adjusted ->
            editorValue = adjusted
            viewModel.updateCodeInput(adjusted.text)
          },
          language = uiState.selectedPracticeLanguage,
          headerTitle = "$editorFileName (${uiState.selectedPracticeLanguage.defaultCompilerVersion})",
          editorTestTag = "dsa_practice_code_editor",
          minHeight = if (isWideSplit) 280.dp else 200.dp,
          maxHeight = if (isWideSplit) 460.dp else 360.dp,
          headerActions = {
            Text(
              text = "Starter",
              fontSize = 11.5.sp,
              color = if (!uiState.isShowingSolution) Color(0xFF34D399) else Color(0xFF94A3B8),
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier
                .clickable { viewModel.loadStarterCode() }
                .padding(horizontal = 4.dp, vertical = 4.dp)
                .testTag("dsa_practice_starter_btn")
            )
            Text(
              text = "Solution",
              fontSize = 11.5.sp,
              color = if (uiState.isShowingSolution) Color(0xFF38BDF8) else Color(0xFF94A3B8),
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier
                .clickable { viewModel.loadSolutionCode() }
                .padding(horizontal = 4.dp, vertical = 4.dp)
                .testTag("dsa_practice_solution_btn")
            )
            Text(
              text = "Reset",
              fontSize = 11.5.sp,
              color = Color(0xFF38BDF8),
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier
                .clickable { viewModel.resetPracticeCode() }
                .padding(horizontal = 4.dp, vertical = 4.dp)
                .testTag("dsa_practice_reset_btn")
            )
          }
        )

        if (uiState.isCodeRunning) {
          LinearProgressIndicator(modifier = Modifier.fillMaxWidth().height(5.dp), color = DsaAccentPrimary)
        }

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          Button(
            onClick = viewModel::runPracticeCode,
            enabled = !uiState.isCodeRunning,
            colors = ButtonDefaults.buttonColors(containerColor = DsaAccentPrimary),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_practice_run_btn")
          ) {
            if (uiState.isCodeRunning) {
              CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Running...", fontWeight = FontWeight.Bold)
            } else {
              Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Run Code", fontWeight = FontWeight.Bold)
            }
          }

          Button(
            onClick = viewModel::runAllTestCases,
            enabled = !uiState.isCodeRunning,
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_practice_test_btn")
          ) {
            Icon(Icons.Default.TaskAlt, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Run Tests", fontWeight = FontWeight.Bold)
          }

          OutlinedButton(
            onClick = viewModel::resetPracticeCode,
            enabled = !uiState.isCodeRunning,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_practice_reset_action_btn")
          ) {
            Icon(Icons.Default.Refresh, contentDescription = "Reset", modifier = Modifier.size(16.dp))
          }
        }
      }
    }

    if (isWideSplit) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.Top
      ) {
        Box(modifier = Modifier.weight(1.05f)) {
          editorAndControls()
        }
        Box(modifier = Modifier.weight(0.95f)) {
          DsaPracticeOutputPanel(
            viewModel = viewModel,
            uiState = uiState,
            activeProblem = activeProblem,
            isWideLayout = true
          )
        }
      }
    } else {
      editorAndControls()
      DsaPracticeOutputPanel(
        viewModel = viewModel,
        uiState = uiState,
        activeProblem = activeProblem,
        isWideLayout = false
      )
    }

    // 8. Solution Explanation Card
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("dsa_practice_explanation_card")
    ) {
      Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
          text = "Algorithm & Complexity Explanation",
          style = MaterialTheme.typography.labelLarge,
          fontWeight = FontWeight.Bold,
          color = DsaAccentPrimary
        )
        Text(
          text = activeProblem.explanation,
          fontSize = 13.sp,
          lineHeight = 19.sp,
          color = Color(0xFF334155)
        )
      }
    }

    // 9. Interactive 5-Card Graph Algorithms Visual Lab (Bellman-Ford, Topological Sort, Kruskal, Prim, Dijkstra)
    DsaGraphAlgorithmsLabSection(
      isWideLayout = isWideSplit,
      onExecuteCode = { lang, code ->
        viewModel.executeStandaloneCode(lang, code)
      }
    )

    Spacer(modifier = Modifier.height(16.dp))
    }
  }
}

@Composable
private fun DsaDifficultyPill(difficulty: DsaDifficulty) {
  val (bg, fg) = when (difficulty) {
    DsaDifficulty.BEGINNER -> Color(0xFFD1FAE5) to Color(0xFF065F46)
    DsaDifficulty.INTERMEDIATE -> Color(0xFFDBEAFE) to Color(0xFF1E40AF)
    DsaDifficulty.ADVANCED -> Color(0xFFEDE9FE) to Color(0xFF5B21B6)
  }
  Surface(shape = RoundedCornerShape(8.dp), color = bg) {
    Text(
      text = difficulty.label,
      style = MaterialTheme.typography.labelSmall,
      fontWeight = FontWeight.Bold,
      color = fg,
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
    )
  }
}
