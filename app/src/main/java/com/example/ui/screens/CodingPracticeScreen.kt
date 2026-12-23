package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.model.CompilerLanguage
import com.example.model.DsaCourseTab
import com.example.model.PracticeMode
import com.example.model.Screen
import com.example.ui.components.CodeSnippetView
import com.example.ui.components.GeneratedDataTablesCard
import com.example.ui.components.GeneratedPlotlyPreviewCard
import com.example.ui.components.GeneratedPlotsPreviewCard
import com.example.ui.components.InteractiveTerminalPanel
import com.example.ui.components.PbrainAdaptiveWorkspace
import com.example.ui.components.PbrainCodeEditorCard
import com.example.ui.components.PbrainLogoMark
import com.example.ui.components.pbrainHeaderLogoSize
import com.example.ui.theme.pbrainAdaptiveAccent
import com.example.ui.theme.pbrainSuccessAccent
import com.example.ui.viewmodel.PbrainUiState
import com.example.ui.viewmodel.PbrainViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CodingPracticeScreen(
  viewModel: PbrainViewModel,
  uiState: PbrainUiState,
  modifier: Modifier = Modifier
) {
  val activeMode = uiState.activePracticeMode
  val currentProblem = viewModel.practiceProblems.find { it.id == uiState.activePracticeProblemId }
    ?: viewModel.practiceProblems.first()

  var selectedCodeTab by remember { mutableIntStateOf(0) }
  val bugSelections = remember { mutableStateMapOf<String, Int>() }
  val outputSelections = remember { mutableStateMapOf<String, Int>() }

  PbrainAdaptiveWorkspace(
    currentScreen = uiState.currentScreen,
    onNavigate = { viewModel.navigateFromBottomBar(it) },
    modifier = modifier.fillMaxSize()
  ) { widthClass, _, bottomBar ->
    Scaffold(
      modifier = Modifier.fillMaxSize(),
      containerColor = MaterialTheme.colorScheme.background,
      topBar = {
        TopAppBar(
          title = {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
              PbrainLogoMark(
                size = pbrainHeaderLogoSize(widthClass),
                modifier = Modifier.testTag("practice_header_logo")
              )
              Text(
                text = "Practice Zone",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
              )
            }
          },
          navigationIcon = {
            IconButton(
              onClick = { viewModel.navigateBack() },
              modifier = Modifier.testTag("practice_back_button")
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back"
              )
            }
          },
          colors = TopAppBarDefaults.topAppBarColors(
            containerColor = MaterialTheme.colorScheme.surface,
            titleContentColor = MaterialTheme.colorScheme.onSurface,
            navigationIconContentColor = MaterialTheme.colorScheme.onSurface
          )
        )
      },
      bottomBar = bottomBar
    ) { paddingValues ->
      val listState = rememberLazyListState()
      Box(
        modifier = Modifier
          .fillMaxSize()
          .padding(paddingValues),
        contentAlignment = Alignment.TopCenter
      ) {
        LazyColumn(
          state = listState,
          modifier = Modifier
            .fillMaxSize()
            .widthIn(max = 1180.dp)
            .testTag("practice_lazy_list"),
          contentPadding = PaddingValues(16.dp),
          verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
      // Practice Mode Switcher
      item {
        Row(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
        ) {
          PracticeMode.entries.forEach { mode ->
            val isSelected = activeMode == mode
            FilterChip(
              selected = isSelected,
              onClick = { viewModel.selectPracticeMode(mode) },
              label = {
                Text(
                  text = mode.label,
                  fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
              },
              shape = RoundedCornerShape(20.dp),
              colors = FilterChipDefaults.filterChipColors(
                containerColor = MaterialTheme.colorScheme.surface,
                labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
              )
            )
          }
          FilterChip(
            selected = false,
            onClick = {
              viewModel.navigateTo(Screen.DsaCourse(initialTab = DsaCourseTab.PRACTICE))
            },
            label = {
              Text(
                text = "DSA Practice (29)",
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.testTag("practice_open_dsa_chip")
          )
          FilterChip(
            selected = false,
            onClick = {
              viewModel.navigateTo(
                Screen.CodePlayground(uiState.practiceLanguage ?: CompilerLanguage.KOTLIN)
              )
            },
            label = {
              Text(
                text = "Code Playground (11 Langs)",
                fontWeight = FontWeight.SemiBold,
                color = pbrainSuccessAccent()
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              containerColor = MaterialTheme.colorScheme.surface
            ),
            shape = RoundedCornerShape(20.dp),
            modifier = Modifier.testTag("practice_open_playground_chip")
          )
        }
      }

      item {
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
          modifier = Modifier
            .fillMaxWidth()
            .clickable {
              viewModel.navigateTo(Screen.DsaCourse(initialTab = DsaCourseTab.PRACTICE))
            }
            .testTag("practice_dsa_banner")
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Icon(
              imageVector = Icons.Default.AccountTree,
              contentDescription = "DSA Coding Practice Zone",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "DSA Coding Practice Zone (29 Problems)",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "Solve Arrays, Strings, Trees & Sorting with C, C++, Java & Python tests",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = "Open DSA Practice",
              tint = MaterialTheme.colorScheme.primary,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      item {
        val bugTint = pbrainAdaptiveAccent(Color(0xFFD97706))
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, bugTint.copy(alpha = 0.45f)),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { viewModel.navigateTo(Screen.BugHunter) }
            .testTag("practice_bug_hunter_card")
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = bugTint.copy(alpha = 0.14f)
            ) {
              Text(
                text = "🐞",
                fontSize = 18.sp,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Bug Hunter – Find & Fix the Bug",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "4 levels • Hints, Fix-the-Code editor & live test grading (+20 XP)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = "Open Bug Hunter",
              tint = bugTint,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      item {
        val outTint = pbrainAdaptiveAccent(Color(0xFF7C3AED))
        Card(
          shape = RoundedCornerShape(14.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          border = BorderStroke(1.dp, outTint.copy(alpha = 0.45f)),
          modifier = Modifier
            .fillMaxWidth()
            .clickable { viewModel.navigateTo(Screen.OutputMaster) }
            .testTag("practice_output_master_card")
        ) {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
          ) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = outTint.copy(alpha = 0.14f)
            ) {
              Text(
                text = "⚡",
                fontSize = 18.sp,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
              )
            }
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "Output Master – Guess the Output",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "4 levels • 8 topics • Predict first, then run live code (+15 XP)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
              )
            }
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowForward,
              contentDescription = "Open Output Master",
              tint = outTint,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      when (activeMode) {
        PracticeMode.CODING_PROBLEMS -> {
          // Problem Selector Row
          item {
            Row(
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .testTag("problems_chip_row")
            ) {
              viewModel.practiceProblems.forEach { problem ->
                val isSelected = problem.id == currentProblem.id
                FilterChip(
                  selected = isSelected,
                  onClick = { viewModel.selectPracticeProblem(problem.id) },
                  label = {
                    Text(
                      text = "${problem.title} (${problem.difficulty})",
                      style = MaterialTheme.typography.labelMedium,
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                    )
                  },
                  shape = RoundedCornerShape(20.dp),
                  modifier = Modifier.testTag("chip_${problem.id}")
                )
              }
            }
          }

          // Problem Header Card
          item {
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
              modifier = Modifier.fillMaxWidth().testTag("problem_header_card")
            ) {
              Column(modifier = Modifier.padding(16.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = currentProblem.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  val diffColor = pbrainSuccessAccent()
                  Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = diffColor.copy(alpha = 0.16f)
                  ) {
                    Text(
                      text = currentProblem.difficulty,
                      style = MaterialTheme.typography.labelSmall,
                      fontWeight = FontWeight.Bold,
                      color = diffColor,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                  }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                  text = "Topic: ${currentProblem.topic}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                  text = currentProblem.description,
                  style = MaterialTheme.typography.bodyMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))
                Surface(
                  shape = RoundedCornerShape(10.dp),
                  color = MaterialTheme.colorScheme.surfaceVariant
                ) {
                  Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                    Text(
                      text = "Sample Input: ${currentProblem.sampleInput}",
                      fontFamily = FontFamily.Monospace,
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                      text = "Sample Output: ${currentProblem.sampleOutput}",
                      fontFamily = FontFamily.Monospace,
                      style = MaterialTheme.typography.bodySmall,
                      fontWeight = FontWeight.SemiBold,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                  }
                }
              }
            }
          }

          // Tabs: Code Editor vs Solution & Complexity
          item {
            TabRow(
              selectedTabIndex = selectedCodeTab,
              containerColor = MaterialTheme.colorScheme.surface,
              contentColor = MaterialTheme.colorScheme.primary
            ) {
              Tab(
                selected = selectedCodeTab == 0,
                onClick = { selectedCodeTab = 0 },
                text = { Text("Code Editor") },
                modifier = Modifier.testTag("tab_editor")
              )
              Tab(
                selected = selectedCodeTab == 1,
                onClick = { selectedCodeTab = 1 },
                text = { Text("Optimal Solution & Notes") },
                modifier = Modifier.testTag("tab_solution")
              )
            }
          }

          if (selectedCodeTab == 0) {
            item {
              Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                  .fillMaxWidth()
                  .horizontalScroll(rememberScrollState())
                  .testTag("practice_languages_row")
              ) {
                CompilerLanguage.entries.forEach { lang ->
                  val isSelected = uiState.practiceLanguage == lang ||
                    (uiState.practiceLanguage == null && lang == CompilerLanguage.KOTLIN)
                  FilterChip(
                    selected = isSelected,
                    onClick = { viewModel.selectPracticeLanguage(lang) },
                    label = { Text(lang.displayName, style = MaterialTheme.typography.labelMedium) },
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.testTag("practice_lang_${lang.id}")
                  )
                }
              }
            }

            item {
              val activeLang = uiState.practiceLanguage ?: CompilerLanguage.KOTLIN
              PbrainCodeEditorCard(
                code = uiState.practiceCodeInput,
                onCodeChange = { viewModel.onCodeInputChange(it) },
                language = activeLang,
                headerTitle = "${activeLang.displayName} • ${currentProblem.title}",
                editorTestTag = "code_editor_input",
                minHeight = 220.dp,
                maxHeight = 380.dp
              )
            }

            item {
              OutlinedTextField(
                value = uiState.practiceStdinInput,
                onValueChange = { viewModel.onPracticeStdinChange(it) },
                placeholder = { Text("Optional stdin input...", fontSize = 12.sp) },
                modifier = Modifier.fillMaxWidth(),
                minLines = 1,
                maxLines = 3,
                textStyle = MaterialTheme.typography.bodySmall.copy(
                  fontFamily = FontFamily.Monospace
                ),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                  focusedContainerColor = MaterialTheme.colorScheme.surface,
                  unfocusedContainerColor = MaterialTheme.colorScheme.surface
                )
              )
            }

            item {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
              ) {
                Button(
                  onClick = { viewModel.runPracticeCode() },
                  enabled = !uiState.isPracticeCodeRunning,
                  shape = RoundedCornerShape(12.dp),
                  modifier = Modifier
                    .weight(1f)
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("run_code_button"),
                  colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                  )
                ) {
                  if (uiState.isPracticeCodeRunning) {
                    CircularProgressIndicator(
                      color = MaterialTheme.colorScheme.onPrimary,
                      strokeWidth = 2.dp,
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Running on Judge0...")
                  } else {
                    Icon(
                      imageVector = Icons.Default.PlayArrow,
                      contentDescription = null,
                      modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Run Code & Test Cases", fontWeight = FontWeight.Bold)
                  }
                }

                OutlinedButton(
                  onClick = { viewModel.resetPracticeCode() },
                  enabled = !uiState.isPracticeCodeRunning,
                  shape = RoundedCornerShape(12.dp),
                  border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                  modifier = Modifier
                    .defaultMinSize(minHeight = 48.dp)
                    .testTag("reset_code_button")
                ) {
                  Icon(
                    imageVector = Icons.Default.RestartAlt,
                    contentDescription = "Reset code",
                    modifier = Modifier.size(18.dp)
                  )
                  Spacer(modifier = Modifier.width(4.dp))
                  Text("Reset", fontWeight = FontWeight.SemiBold)
                }
              }
            }

            item {
              val activeLang = uiState.practiceLanguage ?: CompilerLanguage.KOTLIN
              InteractiveTerminalPanel(
                session = uiState.practiceInteractiveSession,
                languageName = activeLang.displayName,
                isRunning = uiState.isPracticeCodeRunning,
                batchStdin = uiState.practiceStdinInput,
                onBatchStdinChange = { viewModel.onPracticeStdinChange(it) },
                onSubmitInteractiveInput = { viewModel.submitPracticeInteractiveInput(it) },
                onSendEof = { viewModel.sendPracticeInteractiveEof() },
                onClearConsole = { viewModel.clearRunOutput() },
                batchStdinTestTag = "practice_stdin_input",
                showBatchStdinEditor = false
              )
            }

            uiState.runOutputMessage?.let { output ->
              item {
                val isErr = uiState.runOutputIsError
                val activeLang = uiState.practiceLanguage ?: CompilerLanguage.KOTLIN
                val clipboardManager = LocalClipboardManager.current
                val statusAccent = if (isErr) Color(0xFFF87171) else Color(0xFF34D399)
                Card(
                  shape = RoundedCornerShape(14.dp),
                  colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
                  border = BorderStroke(1.dp, statusAccent.copy(alpha = 0.45f)),
                  modifier = Modifier.fillMaxWidth().testTag("console_output_card")
                ) {
                  Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                      modifier = Modifier.fillMaxWidth(),
                      verticalAlignment = Alignment.CenterVertically,
                      horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                      Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = statusAccent.copy(alpha = 0.16f)
                      ) {
                        Row(
                          modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                          verticalAlignment = Alignment.CenterVertically,
                          horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                          Icon(
                            imageVector = if (isErr) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = statusAccent,
                            modifier = Modifier.size(14.dp)
                          )
                          Text(
                            text = if (isErr) "Execution Error" else "Execution Output",
                            style = MaterialTheme.typography.labelMedium,
                            color = statusAccent,
                            fontWeight = FontWeight.Bold
                          )
                        }
                      }
                      Text(
                        text = activeLang.displayName,
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFF94A3B8),
                        modifier = Modifier.weight(1f)
                      )
                      Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                          .clickable { clipboardManager.setText(AnnotatedString(output)) }
                          .padding(horizontal = 6.dp, vertical = 4.dp)
                          .testTag("practice_copy_output_button")
                      ) {
                        Icon(
                          imageVector = Icons.Default.ContentCopy,
                          contentDescription = "Copy Output",
                          tint = Color(0xFF38BDF8),
                          modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                          text = "Copy",
                          style = MaterialTheme.typography.labelSmall,
                          fontWeight = FontWeight.SemiBold,
                          color = Color(0xFF38BDF8)
                        )
                      }
                      Text(
                        text = "Clear",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color(0xFF38BDF8),
                        modifier = Modifier
                          .clickable { viewModel.clearRunOutput() }
                          .padding(horizontal = 6.dp, vertical = 4.dp)
                          .testTag("practice_clear_output_button")
                      )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    SelectionContainer {
                      Text(
                        text = output,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = if (isErr) Color(0xFFFCA5A5) else Color(0xFFE2E8F0)
                      )
                    }
                    if (uiState.practiceGeneratedPlots.isNotEmpty()) {
                      Spacer(modifier = Modifier.height(10.dp))
                      GeneratedPlotsPreviewCard(
                        plots = uiState.practiceGeneratedPlots,
                        engineLabel = if (uiState.practiceLanguage == CompilerLanguage.R) "R" else "Matplotlib"
                      )
                    }
                    if (uiState.practicePlotlyCharts.isNotEmpty()) {
                      Spacer(modifier = Modifier.height(10.dp))
                      GeneratedPlotlyPreviewCard(charts = uiState.practicePlotlyCharts)
                    }
                    if (uiState.practiceDataTables.isNotEmpty()) {
                      Spacer(modifier = Modifier.height(10.dp))
                      GeneratedDataTablesCard(tables = uiState.practiceDataTables)
                    }
                  }
                }
              }
            }
          } else {
            item {
              Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp),
                modifier = Modifier.fillMaxWidth()
              ) {
                Column(modifier = Modifier.padding(16.dp)) {
                  Text(
                    text = "Optimal Approach & Complexity Analysis",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                  )
                  Spacer(modifier = Modifier.height(8.dp))
                  Text(
                    text = currentProblem.explanation,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                  )
                  Spacer(modifier = Modifier.height(12.dp))
                  CodeSnippetView(code = currentProblem.solutionCode)
                }
              }
            }
          }
        }

        PracticeMode.FIND_THE_BUG -> {
          items(viewModel.bugChallenges, key = { it.id }) { challenge ->
            val picked = bugSelections[challenge.id]
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = challenge.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  val bugLangTint = pbrainAdaptiveAccent(Color(0xFF7C3AED))
                  Surface(shape = RoundedCornerShape(8.dp), color = bugLangTint.copy(alpha = 0.16f)) {
                    Text(
                      text = challenge.language,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      color = bugLangTint,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                  }
                }

                CodeSnippetView(code = challenge.buggyCode)

                Text(
                  text = "Spot the bug & pick the right fix:",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  fontWeight = FontWeight.SemiBold
                )

                val correctTint = pbrainSuccessAccent()
                val wrongTint = MaterialTheme.colorScheme.error
                challenge.options.forEachIndexed { idx, opt ->
                  val isSelected = picked == idx
                  val isCorrect = idx == challenge.correctOptionIndex
                  val bg = when {
                    picked == null -> MaterialTheme.colorScheme.surfaceVariant
                    isCorrect -> correctTint.copy(alpha = 0.16f)
                    isSelected -> wrongTint.copy(alpha = 0.16f)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                  }
                  val border = when {
                    picked != null && isCorrect -> correctTint
                    picked != null && isSelected -> wrongTint
                    else -> MaterialTheme.colorScheme.outlineVariant
                  }
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = bg,
                    border = BorderStroke(1.dp, border),
                    modifier = Modifier
                      .fillMaxWidth()
                      .clickable {
                        bugSelections[challenge.id] = idx
                        if (idx == challenge.correctOptionIndex) {
                          com.example.data.PbrainActivityTracker.recordBugHunterSolved(
                            challengeId = challenge.id,
                            title = challenge.title,
                            language = CompilerLanguage.fromId(challenge.language) ?: CompilerLanguage.PYTHON,
                            modeLabel = "Find the Bug"
                          )
                        }
                      }
                  ) {
                    Text(
                      text = opt,
                      modifier = Modifier.padding(12.dp),
                      style = MaterialTheme.typography.bodySmall,
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                  }
                }

                if (picked != null) {
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    Text(
                      text = challenge.explanation,
                      modifier = Modifier.padding(12.dp),
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                  }
                }
              }
            }
          }
        }

        PracticeMode.GUESS_THE_OUTPUT -> {
          items(viewModel.outputChallenges, key = { it.id }) { challenge ->
            val picked = outputSelections[challenge.id]
            Card(
              shape = RoundedCornerShape(16.dp),
              colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
              modifier = Modifier.fillMaxWidth()
            ) {
              Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  Text(
                    text = challenge.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                  )
                  val outputLangTint = pbrainSuccessAccent()
                  Surface(shape = RoundedCornerShape(8.dp), color = outputLangTint.copy(alpha = 0.16f)) {
                    Text(
                      text = challenge.language,
                      fontSize = 11.sp,
                      fontWeight = FontWeight.Bold,
                      color = outputLangTint,
                      modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                  }
                }

                CodeSnippetView(code = challenge.code)

                Text(
                  text = "What will be printed?",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                  fontWeight = FontWeight.SemiBold
                )

                val correctTint = pbrainSuccessAccent()
                val wrongTint = MaterialTheme.colorScheme.error
                challenge.options.forEachIndexed { idx, opt ->
                  val isSelected = picked == idx
                  val isCorrect = idx == challenge.correctOptionIndex
                  val bg = when {
                    picked == null -> MaterialTheme.colorScheme.surfaceVariant
                    isCorrect -> correctTint.copy(alpha = 0.16f)
                    isSelected -> wrongTint.copy(alpha = 0.16f)
                    else -> MaterialTheme.colorScheme.surfaceVariant
                  }
                  val border = when {
                    picked != null && isCorrect -> correctTint
                    picked != null && isSelected -> wrongTint
                    else -> MaterialTheme.colorScheme.outlineVariant
                  }
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = bg,
                    border = BorderStroke(1.dp, border),
                    modifier = Modifier
                      .fillMaxWidth()
                      .clickable {
                        outputSelections[challenge.id] = idx
                        if (idx == challenge.correctOptionIndex) {
                          com.example.data.PbrainActivityTracker.recordOutputMasterSolved(
                            challengeId = challenge.id,
                            title = challenge.title,
                            language = CompilerLanguage.fromId(challenge.language) ?: CompilerLanguage.PYTHON
                          )
                        }
                      }
                  ) {
                    Text(
                      text = opt,
                      modifier = Modifier.padding(12.dp),
                      fontFamily = FontFamily.Monospace,
                      style = MaterialTheme.typography.bodySmall,
                      fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                  }
                }

                if (picked != null) {
                  Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = correctTint.copy(alpha = 0.14f),
                    modifier = Modifier.fillMaxWidth()
                  ) {
                    Text(
                      text = challenge.explanation,
                      modifier = Modifier.padding(12.dp),
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurface
                    )
                  }
                }
              }
            }
          }
        }
      }

      item {
        Spacer(modifier = Modifier.height(20.dp))
      }
        }
      }
    }
  }
}
