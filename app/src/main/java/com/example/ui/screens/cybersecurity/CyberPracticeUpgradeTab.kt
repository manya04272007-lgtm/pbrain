package com.example.ui.screens.cybersecurity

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
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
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
import com.example.model.CyberPracticeDifficulty
import com.example.ui.components.GeneratedDataTablesCard
import com.example.ui.components.GeneratedPlotlyPreviewCard
import com.example.ui.components.GeneratedPlotsPreviewCard
import com.example.ui.components.PbrainCodeEditorCard
import com.example.ui.viewmodel.CyberSecurityUiState
import com.example.ui.viewmodel.CyberSecurityViewModel

@Composable
fun CyberPracticeUpgradeTab(
  viewModel: CyberSecurityViewModel,
  uiState: CyberSecurityUiState,
  modifier: Modifier = Modifier
) {
  val supportedLanguages = remember {
    listOf(
      CompilerLanguage.PYTHON,
      CompilerLanguage.C,
      CompilerLanguage.JAVA,
      CompilerLanguage.BASH
    )
  }

  val availableTopics = remember(uiState.selectedCodeLanguageFilter, viewModel.codeSamples) {
    val langSamples = if (uiState.selectedCodeLanguageFilter == null) {
      viewModel.codeSamples
    } else {
      viewModel.codeSamples.filter { it.language == uiState.selectedCodeLanguageFilter }
    }
    listOf("All") + langSamples.map { it.domainCategory }.distinct()
  }

  val filteredSamples = remember(
    uiState.selectedCodeLanguageFilter,
    uiState.selectedCodeTopicFilter,
    uiState.selectedCodeDifficultyFilter,
    viewModel.codeSamples
  ) {
    viewModel.filteredCodeSamples()
  }

  val activeSample = filteredSamples.firstOrNull { it.id == uiState.selectedCodeSampleId }
    ?: filteredSamples.firstOrNull()
    ?: viewModel.codeSamples.firstOrNull { it.id == uiState.selectedCodeSampleId }
    ?: viewModel.codeSamples.first()

  val isCompleted = uiState.completedCodeSampleIds.contains(activeSample.id)
  var editorValue by remember(activeSample.id) {
    mutableStateOf(TextFieldValue(uiState.codeSampleSource, TextRange(uiState.codeSampleSource.length)))
  }

  LaunchedEffect(uiState.codeSampleSource) {
    if (editorValue.text != uiState.codeSampleSource) {
      val clamped = editorValue.selection.start.coerceIn(0, uiState.codeSampleSource.length)
      editorValue = TextFieldValue(uiState.codeSampleSource, TextRange(clamped))
    }
  }

  val editorFileName = when (activeSample.language) {
    CompilerLanguage.PYTHON -> "solution.py"
    CompilerLanguage.C -> "main.c"
    CompilerLanguage.JAVA -> "Main.java"
    CompilerLanguage.BASH -> "security.sh"
    else -> "program.txt"
  }

  val darkTerminalBg = Color(0xFF0D1117)
  val darkTerminalSurface = Color(0xFF161B22)
  val darkTerminalBorder = Color(0xFF30363D)
  val darkPrimaryText = Color(0xFFFFFFFF)
  val darkSecondaryText = Color(0xFFC9D1D9)
  val darkAccentBlue = Color(0xFF79C0FF)
  val darkCommentGreen = Color(0xFF7EE787)

  val darkChipColors = FilterChipDefaults.filterChipColors(
    containerColor = darkTerminalSurface,
    labelColor = darkSecondaryText,
    selectedContainerColor = Color(0xFF1F2937),
    selectedLabelColor = darkPrimaryText,
    selectedLeadingIconColor = darkCommentGreen
  )

  CompositionLocalProvider(LocalContentColor provides darkPrimaryText) {
    BoxWithConstraints(
      modifier = modifier
        .fillMaxSize()
        .background(darkTerminalBg),
      contentAlignment = Alignment.TopCenter
    ) {
      val isWideSplit = maxWidth >= 960.dp

      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 1240.dp)
          .verticalScroll(rememberScrollState())
          .padding(16.dp)
          .testTag("cyber_practice_scroll"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
      // Language Selector Strip
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        val allLangSelected = uiState.selectedCodeLanguageFilter == null
        FilterChip(
          selected = allLangSelected,
          onClick = { viewModel.selectCodeSampleLanguageFilter(null) },
          label = { Text("All (${viewModel.codeSamples.size})", fontSize = 12.sp) },
          colors = darkChipColors,
          border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = allLangSelected,
            borderColor = darkTerminalBorder,
            selectedBorderColor = darkAccentBlue
          ),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("cyber_codelab_lang_all")
        )
        supportedLanguages.forEach { lang ->
          val count = viewModel.codeSamples.count { it.language == lang }
          val selected = uiState.selectedCodeLanguageFilter == lang
          FilterChip(
            selected = selected,
            onClick = { viewModel.selectCodeSampleLanguageFilter(lang) },
            label = { Text("${lang.displayName} ($count)", fontSize = 12.sp) },
            colors = darkChipColors,
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = selected,
              borderColor = darkTerminalBorder,
              selectedBorderColor = darkAccentBlue
            ),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_codelab_lang_${lang.name.lowercase()}")
          )
        }
      }

      // Difficulty Filter Strip
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        val allDiffSelected = uiState.selectedCodeDifficultyFilter == null
        FilterChip(
          selected = allDiffSelected,
          onClick = { viewModel.selectCodeSampleDifficultyFilter(null) },
          label = { Text("All Levels", fontSize = 12.sp) },
          colors = darkChipColors,
          border = FilterChipDefaults.filterChipBorder(
            enabled = true,
            selected = allDiffSelected,
            borderColor = darkTerminalBorder,
            selectedBorderColor = darkAccentBlue
          ),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("cyber_codelab_diff_all")
        )
        CyberPracticeDifficulty.entries.forEach { diff ->
          val selected = uiState.selectedCodeDifficultyFilter == diff
          FilterChip(
            selected = selected,
            onClick = { viewModel.selectCodeSampleDifficultyFilter(diff) },
            label = { Text(diff.label, fontSize = 12.sp) },
            colors = darkChipColors,
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = selected,
              borderColor = darkTerminalBorder,
              selectedBorderColor = darkAccentBlue
            ),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_codelab_diff_${diff.name.lowercase()}")
          )
        }
      }

      // Topic Filter Strip
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        availableTopics.forEach { topic ->
          val slug = topic.lowercase().replace(" ", "_")
          val selected = uiState.selectedCodeTopicFilter == topic
          FilterChip(
            selected = selected,
            onClick = { viewModel.selectCodeSampleTopicFilter(topic) },
            label = { Text(if (topic == "All") "All Topics" else topic, fontSize = 12.sp) },
            colors = darkChipColors,
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = selected,
              borderColor = darkTerminalBorder,
              selectedBorderColor = darkAccentBlue
            ),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_codelab_topic_$slug")
          )
        }
      }

      // Exercise Selector Strip
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        filteredSamples.forEach { sample ->
          val selected = sample.id == activeSample.id
          val solved = uiState.completedCodeSampleIds.contains(sample.id)
          FilterChip(
            selected = selected,
            onClick = { viewModel.selectCodeSample(sample.id) },
            leadingIcon = if (solved) {
              {
                Icon(
                  imageVector = Icons.Default.CheckCircle,
                  contentDescription = "Executed",
                  tint = darkCommentGreen,
                  modifier = Modifier.size(16.dp)
                )
              }
            } else null,
            label = { Text("${sample.language.displayName}: ${sample.title}", fontSize = 12.sp) },
            colors = darkChipColors,
            border = FilterChipDefaults.filterChipBorder(
              enabled = true,
              selected = selected,
              borderColor = darkTerminalBorder,
              selectedBorderColor = darkCommentGreen
            ),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_codelab_sample_${sample.id}")
          )
        }
      }

      // Problem Description Card (Dark Terminal Theme)
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
          containerColor = darkTerminalSurface,
          contentColor = darkPrimaryText
        ),
        border = BorderStroke(1.dp, darkTerminalBorder),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("cyber_codelab_problem_card")
      ) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .background(darkTerminalSurface)
            .padding(16.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = activeSample.title,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = darkPrimaryText,
              modifier = Modifier.weight(1f)
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
              DifficultyBadge(activeSample.difficulty)
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = darkTerminalBg,
                contentColor = if (isCompleted) darkCommentGreen else darkAccentBlue,
                border = BorderStroke(1.dp, darkTerminalBorder)
              ) {
                Text(
                  text = if (isCompleted) "Ran ✓" else activeSample.domainCategory,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = if (isCompleted) darkCommentGreen else darkAccentBlue,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
              }
            }
          }

          if (activeSample.learningObjective.isNotBlank()) {
            Text(
              text = "Objective: ${activeSample.learningObjective}",
              fontSize = 12.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = darkCommentGreen
            )
          }

          Text(
            text = activeSample.problemDescription,
            fontSize = 13.5.sp,
            lineHeight = 19.sp,
            color = darkSecondaryText
          )

          Surface(
            shape = RoundedCornerShape(10.dp),
            color = darkTerminalBg,
            contentColor = darkPrimaryText,
            border = BorderStroke(1.dp, darkTerminalBorder),
            modifier = Modifier.fillMaxWidth()
          ) {
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .background(darkTerminalBg)
                .padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              Text(
                text = "Sample Input:",
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                color = darkPrimaryText
              )
              Text(
                text = activeSample.sampleInput.ifBlank { "(No stdin required)" },
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = darkAccentBlue
              )
              Spacer(modifier = Modifier.height(2.dp))
              Text(
                text = "Expected Output:",
                fontWeight = FontWeight.Bold,
                fontSize = 11.5.sp,
                color = darkPrimaryText
              )
              Text(
                text = activeSample.expectedOutput,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = darkCommentGreen
              )
            }
          }
        }
      }

    val editorColumn: @Composable () -> Unit = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        PbrainCodeEditorCard(
          value = editorValue,
          onValueChange = { adjusted ->
            editorValue = adjusted
            viewModel.updateCodeSampleSource(adjusted.text)
          },
          language = activeSample.language,
          headerTitle = "$editorFileName (${activeSample.language.defaultCompilerVersion})",
          editorTestTag = "cyber_codelab_code_editor",
          minHeight = if (isWideSplit) 260.dp else 190.dp,
          maxHeight = if (isWideSplit) 440.dp else 360.dp,
          headerActions = {
            Text(
              text = "Starter",
              fontSize = 11.5.sp,
              color = if (uiState.isShowingStarterSkeleton) Color(0xFF34D399) else Color(0xFF94A3B8),
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier
                .clickable { viewModel.loadStarterSkeleton() }
                .padding(horizontal = 4.dp, vertical = 4.dp)
                .testTag("cyber_codelab_starter_btn")
            )
            Text(
              text = "Sample",
              fontSize = 11.5.sp,
              color = if (!uiState.isShowingStarterSkeleton) Color(0xFF38BDF8) else Color(0xFF94A3B8),
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier
                .clickable { viewModel.loadSampleProgram() }
                .padding(horizontal = 4.dp, vertical = 4.dp)
                .testTag("cyber_codelab_load_sample_btn")
            )
            Text(
              text = "Reset",
              fontSize = 11.5.sp,
              color = Color(0xFF38BDF8),
              fontWeight = FontWeight.SemiBold,
              modifier = Modifier
                .clickable { viewModel.resetCodeSample() }
                .padding(horizontal = 4.dp, vertical = 4.dp)
                .testTag("cyber_codelab_reset_btn")
            )
          }
        )

        OutlinedTextField(
          value = uiState.codeSampleStdin,
          onValueChange = viewModel::updateCodeSampleStdin,
          label = { Text("Custom Program Input (stdin)") },
          textStyle = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontSize = 12.5.sp,
            color = darkPrimaryText
          ),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = darkTerminalSurface,
            unfocusedContainerColor = darkTerminalSurface,
            focusedTextColor = darkPrimaryText,
            unfocusedTextColor = darkPrimaryText,
            focusedBorderColor = darkAccentBlue,
            unfocusedBorderColor = darkTerminalBorder,
            focusedLabelColor = darkAccentBlue,
            unfocusedLabelColor = darkSecondaryText,
            cursorColor = darkPrimaryText
          ),
          minLines = 2,
          maxLines = 4,
          modifier = Modifier
            .fillMaxWidth()
            .testTag("cyber_codelab_stdin_editor")
        )

        if (uiState.isCodeSampleRunning) {
          LinearProgressIndicator(
            modifier = Modifier
              .fillMaxWidth()
              .height(5.dp),
            color = CyberAccentPrimary
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
          Button(
            onClick = viewModel::runActiveCodeSample,
            enabled = !uiState.isCodeSampleRunning,
            colors = ButtonDefaults.buttonColors(
              containerColor = CyberAccentPrimary,
              contentColor = darkPrimaryText
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_codelab_run_btn")
          ) {
            if (uiState.isCodeSampleRunning) {
              CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(6.dp))
              Text("Running...", fontWeight = FontWeight.Bold)
            } else {
              Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(modifier = Modifier.width(4.dp))
              Text("Run Code", fontWeight = FontWeight.Bold)
            }
          }

          OutlinedButton(
            onClick = viewModel::resetCodeSample,
            enabled = !uiState.isCodeSampleRunning,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = darkPrimaryText),
            border = BorderStroke(1.dp, darkTerminalBorder),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("cyber_codelab_reset_action_btn")
          ) {
            Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Reset", fontWeight = FontWeight.SemiBold)
          }
        }
      }
    }

    val outputAndExplanationColumn: @Composable () -> Unit = {
      Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        val hasResult = uiState.codeSampleStatus.isNotBlank() ||
          uiState.codeSampleOutput.isNotBlank() ||
          uiState.codeSampleError.isNotBlank() ||
          uiState.codeSampleCompilerError.isNotBlank() ||
          uiState.codeSampleRuntimeError.isNotBlank() ||
          uiState.codeSamplePlotError.isNotBlank() ||
          uiState.codeSamplePlots.isNotEmpty() ||
          uiState.codeSamplePlotlyCharts.isNotEmpty() ||
          uiState.codeSampleDataTables.isNotEmpty()

        if (hasResult) {
          val hasCodeError = uiState.codeSampleError.isNotBlank() ||
            uiState.codeSampleCompilerError.isNotBlank() ||
            uiState.codeSampleRuntimeError.isNotBlank()
          val hasAnyError = hasCodeError || uiState.codeSamplePlotError.isNotBlank()

          Card(
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
            modifier = Modifier
              .fillMaxWidth()
              .testTag("cyber_codelab_output_card")
          ) {
            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = uiState.codeSampleStatus.ifBlank { "Execution Output" },
                  fontWeight = FontWeight.Bold,
                  fontSize = 13.sp,
                  color = if (hasAnyError) Color(0xFFFCA5A5) else Color(0xFF34D399),
                  modifier = Modifier.weight(1f)
                )
                Text(
                  text = "Clear",
                  fontSize = 11.5.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = Color(0xFF38BDF8),
                  modifier = Modifier
                    .clickable { viewModel.clearCodeSampleOutput() }
                    .padding(horizontal = 4.dp, vertical = 2.dp)
                    .testTag("cyber_codelab_clear_btn")
                )
              }

              if (hasCodeError) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = Color(0xFF7F1D1D),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cyber_codelab_error_panel")
                ) {
                  Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                      Icon(
                        imageVector = Icons.Default.Cancel,
                        contentDescription = "Execution Error",
                        tint = Color(0xFFFCA5A5),
                        modifier = Modifier.size(16.dp)
                      )
                      Spacer(modifier = Modifier.width(6.dp))
                      Text(
                        text = uiState.codeSampleFriendlyErrorHeadline.ifBlank {
                          if (uiState.codeSampleCompilerError.isNotBlank()) {
                            "Compilation Error"
                          } else {
                            "Runtime Error"
                          }
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = Color.White
                      )
                    }
                    if (uiState.codeSampleCompilerError.isNotBlank()) {
                      Text(
                        text = uiState.codeSampleCompilerError,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        color = Color(0xFFFECACA)
                      )
                    }
                    if (uiState.codeSampleRuntimeError.isNotBlank()) {
                      Text(
                        text = uiState.codeSampleRuntimeError,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        color = Color(0xFFFECACA)
                      )
                    }
                    if (uiState.codeSampleCompilerError.isBlank() &&
                      uiState.codeSampleRuntimeError.isBlank() &&
                      uiState.codeSampleError.isNotBlank()
                    ) {
                      Text(
                        text = uiState.codeSampleError,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.5.sp,
                        color = Color(0xFFFECACA)
                      )
                    }
                  }
                }
              }

              if (uiState.codeSamplePlotError.isNotBlank() && uiState.codeSamplePlots.isEmpty()) {
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = Color(0xFF451A03),
                  border = BorderStroke(1.dp, Color(0xFFF59E0B)),
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cyber_codelab_plot_error_banner")
                ) {
                  Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                  ) {
                    Icon(
                      imageVector = Icons.Default.ErrorOutline,
                      contentDescription = "Graph diagnostic",
                      tint = Color(0xFFFDE68A),
                      modifier = Modifier.size(16.dp)
                    )
                    Text(
                      text = "Graph Diagnostic: ${uiState.codeSamplePlotError}",
                      fontSize = 11.5.sp,
                      color = Color(0xFFFEF3C7)
                    )
                  }
                }
              }

              if (uiState.codeSampleOutput.isNotBlank()) {
                Text(
                  text = "Actual Output:",
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color(0xFF94A3B8)
                )
                Text(
                  text = uiState.codeSampleOutput,
                  fontFamily = FontFamily.Monospace,
                  fontSize = 12.5.sp,
                  color = Color(0xFF34D399)
                )

                val normActual = uiState.codeSampleOutput.trim().replace("\r\n", "\n")
                val normExpected = activeSample.expectedOutput.trim().replace("\r\n", "\n")
                val matchesExpected = normActual == normExpected
                Surface(
                  shape = RoundedCornerShape(8.dp),
                  color = if (matchesExpected) Color(0xFF064E3B) else Color(0xFF1E293B),
                  modifier = Modifier.fillMaxWidth()
                ) {
                  Row(
                    modifier = Modifier.padding(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                  ) {
                    Icon(
                      imageVector = Icons.Default.CheckCircle,
                      contentDescription = null,
                      tint = if (matchesExpected) Color(0xFF6EE7B7) else Color(0xFF93C5FD),
                      modifier = Modifier.size(15.dp)
                    )
                    Text(
                      text = if (matchesExpected) {
                        "Output matches expected result"
                      } else {
                        "Program executed — compare Actual Output above with Expected Output"
                      },
                      fontSize = 11.5.sp,
                      fontWeight = FontWeight.SemiBold,
                      color = Color.White
                    )
                  }
                }
              }

              if (uiState.codeSamplePlots.isNotEmpty()) {
                Box(
                  modifier = Modifier
                    .fillMaxWidth()
                    .testTag("cyber_codelab_plots_card")
                ) {
                  GeneratedPlotsPreviewCard(
                    plots = uiState.codeSamplePlots,
                    engineLabel = if (activeSample.language == CompilerLanguage.R) "R" else "Matplotlib"
                  )
                }
              }

              if (uiState.codeSamplePlotlyCharts.isNotEmpty()) {
                GeneratedPlotlyPreviewCard(charts = uiState.codeSamplePlotlyCharts)
              }

              if (uiState.codeSampleDataTables.isNotEmpty()) {
                GeneratedDataTablesCard(tables = uiState.codeSampleDataTables)
              }
            }
          }
        }

        Card(
          shape = RoundedCornerShape(16.dp),
          colors = CardDefaults.cardColors(
            containerColor = darkTerminalSurface,
            contentColor = darkPrimaryText
          ),
          border = BorderStroke(1.dp, darkTerminalBorder),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("cyber_codelab_explanation_card")
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .background(darkTerminalSurface)
              .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Text(
              text = "Solution & Security Explanation",
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.Bold,
              color = darkPrimaryText
            )
            Text(
              text = activeSample.explanation,
              fontSize = 13.sp,
              lineHeight = 19.sp,
              color = darkSecondaryText
            )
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
        Box(modifier = Modifier.weight(1.05f)) { editorColumn() }
        Box(modifier = Modifier.weight(0.95f)) { outputAndExplanationColumn() }
      }
    } else {
      editorColumn()
      outputAndExplanationColumn()
    }

    Spacer(modifier = Modifier.height(16.dp))
    }
    }
  }
}

@Composable
private fun DifficultyBadge(difficulty: CyberPracticeDifficulty) {
  val (bg, fg) = when (difficulty) {
    CyberPracticeDifficulty.EASY -> Color(0xFFD1FAE5) to Color(0xFF065F46)
    CyberPracticeDifficulty.MEDIUM -> Color(0xFFDBEAFE) to Color(0xFF1E40AF)
    CyberPracticeDifficulty.HARD -> Color(0xFFFEE2E2) to Color(0xFF991B1B)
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
