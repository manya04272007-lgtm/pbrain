package com.example.ui.screens.cybersecurity

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Input
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import kotlinx.coroutines.delay
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CyberLabQa
import com.example.model.CyberLevel
import com.example.ui.components.GeneratedDataTablesCard
import com.example.ui.components.GeneratedPlotlyPreviewCard
import com.example.ui.components.GeneratedPlotsPreviewCard
import com.example.ui.viewmodel.CyberSecurityUiState
import com.example.ui.viewmodel.CyberSecurityViewModel

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CyberPythonLabsTab(
  viewModel: CyberSecurityViewModel,
  uiState: CyberSecurityUiState
) {
  val filteredLabs = if (uiState.selectedPythonLabLevelFilter == null) {
    viewModel.pythonLabs
  } else {
    viewModel.pythonLabs.filter { it.level == uiState.selectedPythonLabLevelFilter }
  }
  val activeLab = filteredLabs.firstOrNull { it.id == uiState.selectedPythonLabId }
    ?: viewModel.pythonLabs.firstOrNull { it.id == uiState.selectedPythonLabId }
    ?: viewModel.pythonLabs.first()
  val isDone = uiState.progress.completedPythonLabIds.contains(activeLab.id)

  var showTheory by rememberSaveable(activeLab.id) { mutableStateOf(true) }
  var showAlgorithm by rememberSaveable(activeLab.id) { mutableStateOf(true) }
  var showWalkthrough by rememberSaveable(activeLab.id) { mutableStateOf(true) }
  var showSamples by rememberSaveable(activeLab.id) { mutableStateOf(false) }
  var showApplications by rememberSaveable(activeLab.id) { mutableStateOf(false) }
  var showViva by rememberSaveable(activeLab.id) { mutableStateOf(false) }
  var showInterview by rememberSaveable(activeLab.id) { mutableStateOf(false) }

  CompositionLocalProvider(LocalContentColor provides CyberDarkTextWhite) {
    LazyColumn(
      modifier = Modifier
        .fillMaxSize()
        .background(CyberDarkEditorBg)
        .testTag("cyber_python_labs_list"),
      contentPadding = PaddingValues(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      // 1. Level filter & horizontal lab picker
      item {
        val chipColors = FilterChipDefaults.filterChipColors(
          containerColor = CyberDarkPanelInner,
          labelColor = CyberDarkSecondaryText,
          selectedContainerColor = Color(0xFF1F2937),
          selectedLabelColor = CyberDarkTextWhite,
          selectedLeadingIconColor = CyberDarkCommentLightGreen
        )
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            FilterChip(
              selected = uiState.selectedPythonLabLevelFilter == null,
              onClick = { viewModel.selectPythonLabLevelFilter(null) },
              label = { Text("All (${viewModel.pythonLabs.size})") },
              colors = chipColors,
              border = FilterChipDefaults.filterChipBorder(
                enabled = true,
                selected = uiState.selectedPythonLabLevelFilter == null,
                borderColor = CyberDarkPanelBorder,
                selectedBorderColor = CyberDarkFunctionHighlight
              ),
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("cyber_py_filter_all")
            )
            CyberLevel.entries.forEach { lvl ->
              val count = viewModel.pythonLabs.count { it.level == lvl }
              val selected = uiState.selectedPythonLabLevelFilter == lvl
              FilterChip(
                selected = selected,
                onClick = { viewModel.selectPythonLabLevelFilter(lvl) },
                label = { Text("${lvl.label} ($count)") },
                colors = chipColors,
                border = FilterChipDefaults.filterChipBorder(
                  enabled = true,
                  selected = selected,
                  borderColor = CyberDarkPanelBorder,
                  selectedBorderColor = CyberDarkFunctionHighlight
                ),
                modifier = Modifier
                  .defaultMinSize(minHeight = 48.dp)
                  .testTag("cyber_py_filter_${lvl.name.lowercase()}")
              )
            }
          }

          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            filteredLabs.forEach { lab ->
              val labCompleted = uiState.progress.completedPythonLabIds.contains(lab.id)
              val selected = lab.id == activeLab.id
              FilterChip(
                selected = selected,
                onClick = { viewModel.selectPythonLab(lab.id) },
                leadingIcon = if (labCompleted) {
                  {
                    Icon(
                      imageVector = Icons.Default.CheckCircle,
                      contentDescription = "Completed",
                      tint = CyberDarkCommentLightGreen,
                      modifier = Modifier.size(16.dp)
                    )
                  }
                } else null,
                label = {
                  Text(
                    text = "Lab ${lab.number}: ${lab.title}",
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                  )
                },
                colors = chipColors,
                border = FilterChipDefaults.filterChipBorder(
                  enabled = true,
                  selected = selected,
                  borderColor = CyberDarkPanelBorder,
                  selectedBorderColor = CyberDarkCommentLightGreen
                ),
                modifier = Modifier
                  .defaultMinSize(minHeight = 48.dp)
                  .testTag("cyber_py_lab_chip_${lab.id}")
              )
            }
          }
        }
      }

      // 2. Lab Header, Aim & Chart Badges
      item {
        CyberDarkTerminalCard(modifier = Modifier.testTag("cyber_py_header_card")) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Lab ${activeLab.number}. ${activeLab.title}",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = CyberDarkTextWhite,
              modifier = Modifier.weight(1f)
            )
            Spacer(modifier = Modifier.width(8.dp))
            CyberLevelBadge(activeLab.level)
          }

          if (activeLab.chartTypes.isNotEmpty()) {
            FlowRow(
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              activeLab.chartTypes.forEach { chartName ->
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = CyberDarkEditorBg,
                  contentColor = CyberDarkFunctionHighlight,
                  border = BorderStroke(1.dp, CyberDarkPanelBorder)
                ) {
                  Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                  ) {
                    Icon(
                      imageVector = Icons.Default.BarChart,
                      contentDescription = null,
                      tint = CyberDarkFunctionHighlight,
                      modifier = Modifier.size(13.dp)
                    )
                    Text(
                      text = chartName,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.SemiBold,
                      color = CyberDarkFunctionHighlight
                    )
                  }
                }
              }
            }
          }

          if (activeLab.aim.isNotBlank()) {
            Text(
              text = "Aim: ${activeLab.aim}",
              style = MaterialTheme.typography.bodySmall,
              fontWeight = FontWeight.Medium,
              color = CyberDarkTextWhite
            )
          }
          Text(
            text = "Defense Goal: ${activeLab.defenseGoal}",
            style = MaterialTheme.typography.bodySmall,
            color = CyberDarkSecondaryText
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = if (isDone) "Lab Status: Completed ✓" else "Lab Status: Ready to Execute",
              style = MaterialTheme.typography.labelMedium,
              color = if (isDone) CyberDarkCommentLightGreen else CyberDarkSecondaryText,
              fontWeight = FontWeight.Bold
            )
            TextButton(
              onClick = { viewModel.togglePythonLabCompleted(activeLab.id) },
              colors = ButtonDefaults.textButtonColors(contentColor = CyberDarkFunctionHighlight),
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("cyber_py_toggle_done_button")
            ) {
              Text(if (isDone) "Undo Complete" else "Mark Complete")
            }
          }
        }
      }

      // 3. Interactive Python Editor + Custom Input (stdin) + Run Controls
      item {
        val darkFieldColors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = CyberDarkEditorBg,
          unfocusedContainerColor = CyberDarkEditorBg,
          focusedTextColor = CyberDarkTextWhite,
          unfocusedTextColor = CyberDarkTextWhite,
          focusedBorderColor = CyberDarkFunctionHighlight,
          unfocusedBorderColor = CyberDarkPanelBorder,
          focusedLabelColor = CyberDarkFunctionHighlight,
          unfocusedLabelColor = CyberDarkSecondaryText,
          cursorColor = CyberDarkTextWhite
        )
        CyberDarkTerminalCard(modifier = Modifier.testTag("cyber_py_runner_card")) {
          OutlinedTextField(
            value = uiState.pythonLabCode,
            onValueChange = viewModel::updatePythonLabCode,
            label = { Text("Defensive Python Source Code (Editable)") },
            textStyle = MaterialTheme.typography.bodySmall.copy(
              fontFamily = FontFamily.Monospace,
              color = CyberDarkTextWhite
            ),
            colors = darkFieldColors,
            minLines = 9,
            maxLines = 20,
            modifier = Modifier
              .fillMaxWidth()
              .testTag("cyber_py_code_editor")
          )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.weight(1f)
          ) {
            Icon(
              imageVector = Icons.Default.Input,
              contentDescription = null,
              tint = CyberDarkCommentLightGreen,
              modifier = Modifier.size(16.dp)
            )
            Text(
              text = activeLab.sampleInputDescription.ifBlank { "Custom Input (stdin)" },
              style = MaterialTheme.typography.labelSmall,
              color = CyberDarkSecondaryText
            )
          }
          TextButton(
            onClick = viewModel::loadSamplePythonLabStdin,
            colors = ButtonDefaults.textButtonColors(contentColor = CyberDarkFunctionHighlight),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_py_load_stdin_button")
          ) {
            Text("Load Sample")
          }
        }

        OutlinedTextField(
          value = uiState.pythonLabStdin,
          onValueChange = viewModel::updatePythonLabStdin,
          label = { Text("Program Input (stdin)") },
          textStyle = MaterialTheme.typography.bodySmall.copy(
            fontFamily = FontFamily.Monospace,
            color = CyberDarkTextWhite
          ),
          colors = darkFieldColors,
          minLines = 3,
          maxLines = 8,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("cyber_py_stdin_editor")
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Button(
            onClick = viewModel::runActivePythonLab,
            enabled = !uiState.isPythonLabRunning,
            colors = ButtonDefaults.buttonColors(
              containerColor = CyberAccentPrimary,
              contentColor = CyberDarkTextWhite
            ),
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_py_run_button")
          ) {
            if (uiState.isPythonLabRunning) {
              CircularProgressIndicator(
                modifier = Modifier.size(16.dp),
                color = Color.White,
                strokeWidth = 2.dp
              )
              Spacer(modifier = Modifier.width(6.dp))
              Text("Running...")
            } else {
              Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Run Lab & Plot")
            }
          }
          OutlinedButton(
            onClick = viewModel::resetSelectedPythonLabCode,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = CyberDarkTextWhite),
            border = BorderStroke(1.dp, CyberDarkPanelBorder),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_py_reset_button")
          ) {
            Icon(Icons.Default.Refresh, contentDescription = "Reset lab code", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Reset")
          }
        }

        // Execution Output & Graphical Panel
        val hasExecutionOutput = uiState.pythonLabStatus.isNotBlank() ||
          uiState.pythonLabOutput.isNotBlank() ||
          uiState.pythonLabError.isNotBlank() ||
          uiState.pythonLabPlotError.isNotBlank() ||
          uiState.pythonLabPlots.isNotEmpty() ||
          uiState.pythonLabDataTables.isNotEmpty() ||
          uiState.pythonLabPlotlyCharts.isNotEmpty()

        if (hasExecutionOutput) {
          val hasAnyErr = uiState.pythonLabError.isNotBlank() || uiState.pythonLabPlotError.isNotBlank()
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = Color(0xFF0F172A),
            border = BorderStroke(
              1.dp,
              if (hasAnyErr) Color(0xFFEF4444) else Color(0xFF334155)
            ),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("cyber_py_output_card")
          ) {
            Column(
              modifier = Modifier.padding(12.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = "Output • ${uiState.pythonLabStatus}",
                  style = MaterialTheme.typography.labelMedium,
                  color = if (!hasAnyErr) Color(0xFF34D399) else Color(0xFFF87171),
                  fontWeight = FontWeight.Bold,
                  modifier = Modifier.weight(1f)
                )
                if (uiState.pythonLabCompilerVersion.isNotBlank()) {
                  Text(
                    text = uiState.pythonLabCompilerVersion,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color(0xFF93C5FD)
                  )
                }
              }

              if (uiState.pythonLabError.isNotBlank() || uiState.pythonLabPlotError.isNotBlank() || uiState.pythonLabFriendlyErrorHeadline.isNotBlank()) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = Color(0xFF450A0A),
                  border = BorderStroke(1.dp, Color(0xFFDC2626)),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cyber_py_error_banner")
                ) {
                  Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                  ) {
                    Row(
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                      Icon(
                        imageVector = Icons.Default.ErrorOutline,
                        contentDescription = "Execution or graph error",
                        tint = Color(0xFFFCA5A5),
                        modifier = Modifier.size(16.dp)
                      )
                      Text(
                        text = uiState.pythonLabFriendlyErrorHeadline.ifBlank { "Execution / Graph Error" },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFFECACA)
                      )
                    }
                    if (uiState.pythonLabError.isNotBlank()) {
                      Text(
                        text = uiState.pythonLabError,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        color = Color(0xFFFCA5A5)
                      )
                    }
                    if (uiState.pythonLabPlotError.isNotBlank()) {
                      Text(
                        text = "Graph Diagnostic: ${uiState.pythonLabPlotError}",
                        fontSize = 11.5.sp,
                        color = Color(0xFFFDE68A)
                      )
                    }
                  }
                }
              }

              if (uiState.pythonLabOutput.isNotBlank()) {
                Text(
                  text = uiState.pythonLabOutput,
                  fontFamily = FontFamily.Monospace,
                  fontSize = 11.5.sp,
                  lineHeight = 16.sp,
                  color = Color(0xFFE2E8F0),
                  modifier = Modifier.testTag("cyber_py_stdout_text")
                )
              }

              if (uiState.pythonLabPlots.isNotEmpty()) {
                GeneratedPlotsPreviewCard(
                  plots = uiState.pythonLabPlots,
                  engineLabel = "Matplotlib",
                  modifier = Modifier.testTag("cyber_py_plots_card")
                )
              }

              if (uiState.pythonLabDataTables.isNotEmpty()) {
                GeneratedDataTablesCard(tables = uiState.pythonLabDataTables)
              }

              if (uiState.pythonLabPlotlyCharts.isNotEmpty()) {
                GeneratedPlotlyPreviewCard(charts = uiState.pythonLabPlotlyCharts)
              }
            }
          }
        }
      }
    }

    // 4. Aim & Theory
    if (activeLab.theory.isNotBlank()) {
      item {
        CyberExpandableLearningCard(
          title = "Theory & Security Fundamentals",
          expanded = showTheory,
          onToggle = { showTheory = !showTheory },
          tag = "cyber_py_section_theory"
        ) {
          Text(
            text = activeLab.theory,
            style = MaterialTheme.typography.bodySmall,
            color = CyberDarkSecondaryText
          )
        }
      }
    }

    // 5. Algorithm (Dark Terminal Theme #161B22, pure white text & numbers)
    if (activeLab.algorithm.isNotEmpty()) {
      item {
        CyberDarkAlgorithmCard(
          algorithmSteps = activeLab.algorithm,
          expanded = showAlgorithm,
          onToggle = { showAlgorithm = !showAlgorithm }
        )
      }
    }

    // 6. Code Walkthrough (Dark Terminal Theme #161B22, white explanations + syntax-highlighted code)
    if (activeLab.explanationSteps.isNotEmpty() || activeLab.sourceCode.isNotBlank()) {
      item {
        CyberDarkCodeWalkthroughCard(
          walkthroughSteps = activeLab.explanationSteps,
          sourceCode = activeLab.sourceCode,
          expanded = showWalkthrough,
          onToggle = { showWalkthrough = !showWalkthrough }
        )
      }
    }

    // 7. Sample Input, Expected Output & Graphical Output Guide
    item {
      CyberExpandableLearningCard(
        title = "Sample Input, Expected Output & Graph Guide",
        expanded = showSamples,
        onToggle = { showSamples = !showSamples },
        tag = "cyber_py_section_samples"
      ) {
        if (activeLab.sampleStdin.isNotBlank()) {
          CyberCodeBox(code = activeLab.sampleStdin, label = "Sample Input (stdin)")
        }
        if (activeLab.expectedOutput.isNotBlank()) {
          CyberCodeBox(code = activeLab.expectedOutput, label = "Expected Calculated Output")
        }
        if (activeLab.graphicalOutputSummary.isNotBlank()) {
          Text(
            text = "Graphical Output: ${activeLab.graphicalOutputSummary}",
            style = MaterialTheme.typography.bodySmall,
            color = CyberDarkSecondaryText
          )
        }
      }
    }

    // 8. Advantages, Real-World Applications & Takeaways
    item {
      CyberExpandableLearningCard(
        title = "Advantages, Applications & Key Takeaways",
        expanded = showApplications,
        onToggle = { showApplications = !showApplications },
        tag = "cyber_py_section_apps"
      ) {
        if (activeLab.advantages.isNotEmpty()) {
          Text(
            text = "Advantages",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = CyberDarkCommentLightGreen
          )
          activeLab.advantages.forEach { adv ->
            Text(text = "✓ $adv", style = MaterialTheme.typography.bodySmall, color = CyberDarkSecondaryText)
          }
        }
        if (activeLab.realWorldApplications.isNotEmpty()) {
          Text(
            text = "Real-World Applications",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = CyberDarkFunctionHighlight
          )
          activeLab.realWorldApplications.forEach { app ->
            Text(text = "• $app", style = MaterialTheme.typography.bodySmall, color = CyberDarkSecondaryText)
          }
        }
        if (activeLab.securityTakeaways.isNotEmpty()) {
          Text(
            text = "Security Takeaways",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = CyberDarkOperatorHighlight
          )
          activeLab.securityTakeaways.forEach { t ->
            Text(text = "• $t", style = MaterialTheme.typography.bodySmall, color = CyberDarkSecondaryText)
          }
        }
      }
    }

    // 9. Viva Questions
    if (activeLab.vivaQuestions.isNotEmpty()) {
      item {
        CyberExpandableLearningCard(
          title = "Viva Questions (${activeLab.vivaQuestions.size})",
          expanded = showViva,
          onToggle = { showViva = !showViva },
          tag = "cyber_py_section_viva"
        ) {
          CyberLabQaList(activeLab.vivaQuestions, accent = CyberDarkCommentLightGreen)
        }
      }
    }

    // 10. Interview Questions
    if (activeLab.interviewQuestions.isNotEmpty()) {
      item {
        CyberExpandableLearningCard(
          title = "Interview Questions (${activeLab.interviewQuestions.size})",
          expanded = showInterview,
          onToggle = { showInterview = !showInterview },
          tag = "cyber_py_section_interview"
        ) {
          CyberLabQaList(activeLab.interviewQuestions, accent = CyberDarkFunctionHighlight)
        }
      }
    }
  }
  }
}

@Composable
private fun CyberDarkTerminalCard(
  modifier: Modifier = Modifier,
  content: @Composable () -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(
      containerColor = CyberDarkPanelInner,
      contentColor = CyberDarkTextWhite
    ),
    border = BorderStroke(1.dp, CyberDarkPanelBorder),
    modifier = modifier.fillMaxWidth()
  ) {
    CompositionLocalProvider(LocalContentColor provides CyberDarkTextWhite) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(CyberDarkPanelInner)
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        content()
      }
    }
  }
}

@Composable
private fun CyberExpandableLearningCard(
  title: String,
  expanded: Boolean,
  onToggle: () -> Unit,
  tag: String,
  content: @Composable () -> Unit
) {
  CyberDarkTerminalCard(modifier = Modifier.testTag(tag)) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .defaultMinSize(minHeight = 48.dp)
        .clickable(onClick = onToggle),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = title,
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
        color = CyberDarkTextWhite,
        modifier = Modifier.weight(1f)
      )
      Icon(
        imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
        contentDescription = if (expanded) "Collapse $title" else "Expand $title",
        tint = CyberDarkTextWhite
      )
    }
    if (expanded) {
      HorizontalDivider(color = CyberDarkPanelBorder)
      content()
    }
  }
}

@Composable
private fun CyberLabQaList(
  items: List<CyberLabQa>,
  accent: Color
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    items.forEachIndexed { idx, qa ->
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = CyberDarkEditorBg,
        contentColor = CyberDarkTextWhite,
        border = BorderStroke(1.dp, CyberDarkPanelBorder),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .background(CyberDarkEditorBg)
            .padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Text(
            text = "Q${idx + 1}. ${qa.question}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = accent
          )
          Text(
            text = qa.answer,
            style = MaterialTheme.typography.bodySmall,
            color = CyberDarkSecondaryText
          )
        }
      }
    }
  }
}

private val CyberDarkEditorBg = Color(0xFF0D1117)
private val CyberDarkPanelBorder = Color(0xFF30363D)
private val CyberDarkPanelInner = Color(0xFF161B22)
private val CyberDarkTextWhite = Color(0xFFFFFFFF)
private val CyberDarkSecondaryText = Color(0xFFC9D1D9)
private val CyberDarkLineNumberGray = Color(0xFF8B949E)
private val CyberDarkCommentLightGreen = Color(0xFF7EE787)
private val CyberDarkKeywordHighlight = Color(0xFFFF7B72)
private val CyberDarkFunctionHighlight = Color(0xFF79C0FF)
private val CyberDarkStringHighlight = Color(0xFFA5D6FF)
private val CyberDarkNumberHighlight = Color(0xFFFFA657)
private val CyberDarkOperatorHighlight = Color(0xFFD2A8FF)

@Composable
private fun CyberDarkAlgorithmCard(
  algorithmSteps: List<String>,
  expanded: Boolean,
  onToggle: () -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(
      containerColor = CyberDarkPanelInner,
      contentColor = CyberDarkTextWhite
    ),
    border = BorderStroke(1.dp, CyberDarkPanelBorder),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("cyber_py_section_algorithm")
  ) {
    CompositionLocalProvider(LocalContentColor provides CyberDarkTextWhite) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(CyberDarkPanelInner)
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clickable(onClick = onToggle)
            .testTag("cyber_py_algorithm_toggle"),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
          ) {
            Text(
              text = "Algorithm",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.ExtraBold,
              color = CyberDarkTextWhite,
              modifier = Modifier.testTag("cyber_py_algorithm_heading")
            )
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = CyberDarkEditorBg,
              contentColor = CyberDarkTextWhite,
              border = BorderStroke(1.dp, CyberDarkPanelBorder)
            ) {
              Text(
                text = "${algorithmSteps.size} Steps",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = CyberDarkSecondaryText,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          }
          Icon(
            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = if (expanded) "Collapse Algorithm" else "Expand Algorithm",
            tint = CyberDarkTextWhite
          )
        }

        if (expanded) {
          HorizontalDivider(color = CyberDarkPanelBorder)
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = CyberDarkPanelInner,
            contentColor = CyberDarkTextWhite,
            border = BorderStroke(1.dp, CyberDarkPanelBorder),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("cyber_py_algorithm_block")
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .background(CyberDarkPanelInner)
                .padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              algorithmSteps.forEachIndexed { idx, step ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  verticalAlignment = Alignment.Top
                ) {
                  Text(
                    text = "${idx + 1}.",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = CyberDarkTextWhite,
                    modifier = Modifier.widthIn(min = 26.dp)
                  )
                  Text(
                    text = step,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = CyberDarkTextWhite,
                    modifier = Modifier.weight(1f)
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
private fun CyberDarkCodeWalkthroughCard(
  walkthroughSteps: List<String>,
  sourceCode: String,
  expanded: Boolean,
  onToggle: () -> Unit
) {
  val context = LocalContext.current
  val copyableCode = remember(sourceCode) { sourceCode.trimEnd() }
  var copied by remember(copyableCode) { mutableStateOf(false) }

  LaunchedEffect(copied) {
    if (copied) {
      delay(2000L)
      copied = false
    }
  }

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(
      containerColor = CyberDarkPanelInner,
      contentColor = CyberDarkTextWhite
    ),
    border = BorderStroke(1.dp, CyberDarkPanelBorder),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("cyber_py_section_walkthrough")
  ) {
    CompositionLocalProvider(LocalContentColor provides CyberDarkTextWhite) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(CyberDarkPanelInner)
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 48.dp)
              .clickable(onClick = onToggle)
              .testTag("cyber_py_walkthrough_toggle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Text(
              text = "Code Walkthrough",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.ExtraBold,
              color = CyberDarkTextWhite,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier
                .weight(1f, fill = false)
                .testTag("cyber_py_walkthrough_heading")
            )
            Icon(
              imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
              contentDescription = if (expanded) "Collapse Code Walkthrough" else "Expand Code Walkthrough",
              tint = CyberDarkTextWhite
            )
          }

          if (copyableCode.isNotBlank()) {
            Spacer(modifier = Modifier.width(8.dp))
            Surface(
              onClick = {
                val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                cm?.setPrimaryClip(ClipData.newPlainText("CyberCodeWalkthrough", copyableCode))
                copied = true
              },
              shape = RoundedCornerShape(8.dp),
              color = if (copied) Color(0xFF0F2E1E) else CyberDarkEditorBg,
              contentColor = if (copied) CyberDarkCommentLightGreen else CyberDarkTextWhite,
              border = BorderStroke(
                1.dp,
                if (copied) CyberDarkCommentLightGreen else CyberDarkPanelBorder
              ),
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("cyber_py_walkthrough_copy_btn")
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
              ) {
                Icon(
                  imageVector = if (copied) Icons.Default.Check else Icons.Default.ContentCopy,
                  contentDescription = "Copy to Clipboard",
                  tint = if (copied) CyberDarkCommentLightGreen else CyberDarkTextWhite,
                  modifier = Modifier.size(16.dp)
                )
                Text(
                  text = if (copied) "Copied" else "Copy",
                  fontFamily = FontFamily.Monospace,
                  fontSize = 12.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (copied) CyberDarkCommentLightGreen else CyberDarkTextWhite
                )
              }
            }
          }
        }

        if (expanded) {
          HorizontalDivider(color = CyberDarkPanelBorder)
          Surface(
            shape = RoundedCornerShape(12.dp),
            color = CyberDarkPanelInner,
            contentColor = CyberDarkTextWhite,
            border = BorderStroke(1.dp, CyberDarkPanelBorder),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("cyber_py_walkthrough_block")
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .background(CyberDarkPanelInner)
                .padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              walkthroughSteps.forEachIndexed { idx, exp ->
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(10.dp),
                  verticalAlignment = Alignment.Top
                ) {
                  Text(
                    text = "Step ${idx + 1}:",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    lineHeight = 20.sp,
                    color = CyberDarkTextWhite
                  )
                  Text(
                    text = exp,
                    fontSize = 13.sp,
                    lineHeight = 20.sp,
                    color = CyberDarkSecondaryText,
                    modifier = Modifier.weight(1f)
                  )
                }
              }

              if (sourceCode.isNotBlank()) {
                CyberDarkSyntaxCodeViewer(
                  sourceCode = sourceCode,
                  modifier = Modifier.padding(top = 4.dp)
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun CyberDarkSyntaxCodeViewer(
  sourceCode: String,
  modifier: Modifier = Modifier
) {
  val trimmedCode = remember(sourceCode) { sourceCode.trimEnd() }
  val lines = remember(trimmedCode) { trimmedCode.split('\n') }
  val lineNumbers = remember(lines.size) { (1..lines.size).joinToString("\n") }
  val highlightedCode = remember(trimmedCode) { highlightCyberWalkthroughPython(trimmedCode) }

  Surface(
    shape = RoundedCornerShape(10.dp),
    color = CyberDarkEditorBg,
    contentColor = CyberDarkTextWhite,
    border = BorderStroke(1.dp, CyberDarkPanelBorder),
    modifier = modifier
      .fillMaxWidth()
      .testTag("cyber_py_walkthrough_code_block")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(CyberDarkEditorBg)
    ) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(CyberDarkPanelInner)
          .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = "annotated_walkthrough.py",
          fontFamily = FontFamily.Monospace,
          fontSize = 11.5.sp,
          fontWeight = FontWeight.SemiBold,
          color = CyberDarkTextWhite
        )
        Text(
          text = "${lines.size} lines",
          fontFamily = FontFamily.Monospace,
          fontSize = 11.sp,
          color = CyberDarkLineNumberGray
        )
      }
      HorizontalDivider(color = CyberDarkPanelBorder)

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(CyberDarkEditorBg)
          .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.Top
      ) {
        Text(
          text = lineNumbers,
          fontFamily = FontFamily.Monospace,
          fontSize = 12.sp,
          lineHeight = 19.sp,
          color = CyberDarkLineNumberGray,
          textAlign = TextAlign.End,
          modifier = Modifier
            .widthIn(min = 28.dp)
            .drawBehind {
              val x = size.width
              drawLine(
                color = CyberDarkPanelBorder,
                start = Offset(x, 0f),
                end = Offset(x, size.height),
                strokeWidth = 1.dp.toPx()
              )
            }
            .padding(end = 10.dp)
            .testTag("cyber_py_walkthrough_line_numbers")
        )
        Spacer(modifier = Modifier.width(10.dp))
        Box(
          modifier = Modifier
            .weight(1f)
            .horizontalScroll(rememberScrollState())
        ) {
          Text(
            text = highlightedCode,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            lineHeight = 19.sp,
            color = CyberDarkTextWhite,
            softWrap = false,
            modifier = Modifier.testTag("cyber_py_walkthrough_code_text")
          )
        }
      }
    }
  }
}

internal fun highlightCyberWalkthroughPython(code: String): AnnotatedString {
  if (code.isEmpty()) return AnnotatedString("")
  val keywords = setOf(
    "and", "as", "assert", "async", "await", "break", "class", "continue", "def",
    "del", "elif", "else", "except", "finally", "for", "from", "global", "if",
    "import", "in", "is", "lambda", "nonlocal", "not", "or", "pass", "raise",
    "return", "try", "while", "with", "yield", "True", "False", "None"
  )
  val builtins = setOf(
    "print", "len", "range", "int", "float", "str", "list", "dict", "set",
    "tuple", "sum", "max", "min", "sorted", "enumerate", "zip", "map", "filter",
    "any", "all", "abs", "round", "open", "isinstance", "math", "sys", "plt"
  )

  return buildAnnotatedString {
    append(code)
    addStyle(SpanStyle(color = CyberDarkTextWhite), 0, code.length)

    var i = 0
    val n = code.length
    while (i < n) {
      val ch = code[i]

      // 1. Triple-quoted strings first so '#' inside strings isn't treated as a comment
      if (code.startsWith("\"\"\"", i) || code.startsWith("'''", i)) {
        val delim = code.substring(i, i + 3)
        val closeIdx = code.indexOf(delim, i + 3)
        val end = if (closeIdx == -1) n else (closeIdx + 3).coerceAtMost(n)
        addStyle(SpanStyle(color = CyberDarkStringHighlight), i, end)
        i = end
        continue
      }

      // 2. Single / double quoted strings
      if (ch == '"' || ch == '\'') {
        val quote = ch
        var j = i + 1
        while (j < n) {
          if (code[j] == '\\' && j + 1 < n) {
            j += 2
            continue
          }
          if (code[j] == quote) {
            j++
            break
          }
          j++
        }
        addStyle(SpanStyle(color = CyberDarkStringHighlight), i, j.coerceAtMost(n))
        i = j
        continue
      }

      // 3. Comments in light green
      if (ch == '#') {
        val lineEnd = code.indexOf('\n', i).let { if (it == -1) n else it }
        addStyle(
          SpanStyle(color = CyberDarkCommentLightGreen, fontStyle = FontStyle.Italic),
          i,
          lineEnd
        )
        i = lineEnd
        continue
      }

      // 4. Numbers
      if (ch.isDigit()) {
        var j = i + 1
        while (j < n && (code[j].isLetterOrDigit() || code[j] == '.' || code[j] == '_')) {
          j++
        }
        addStyle(SpanStyle(color = CyberDarkNumberHighlight), i, j)
        i = j
        continue
      }

      // 5. Identifiers, keywords, builtins & function calls
      if (ch.isLetter() || ch == '_') {
        var j = i + 1
        while (j < n && (code[j].isLetterOrDigit() || code[j] == '_')) {
          j++
        }
        val token = code.substring(i, j)
        var k = j
        while (k < n && (code[k] == ' ' || code[k] == '\t')) k++
        val isCall = k < n && code[k] == '('

        when {
          token in keywords -> {
            addStyle(SpanStyle(color = CyberDarkKeywordHighlight, fontWeight = FontWeight.Bold), i, j)
          }
          token in builtins || isCall -> {
            addStyle(SpanStyle(color = CyberDarkFunctionHighlight, fontWeight = FontWeight.SemiBold), i, j)
          }
        }
        i = j
        continue
      }

      // 6. Operators
      if (ch in setOf('=', '+', '-', '*', '/', '%', '<', '>', '!', ':')) {
        addStyle(SpanStyle(color = CyberDarkOperatorHighlight), i, i + 1)
      }
      i++
    }
  }
}
