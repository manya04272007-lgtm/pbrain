package com.example.ui.screens.dsa

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.dsa.DsaPracticeGraphResult
import com.example.model.DsaPracticeProblem
import com.example.ui.viewmodel.DsaCourseViewModel
import com.example.ui.viewmodel.DsaExecutionVerdict
import com.example.ui.viewmodel.DsaOutputTab
import com.example.ui.viewmodel.DsaTestCaseResult
import com.example.ui.viewmodel.DsaUiState
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DsaPracticeOutputPanel(
  viewModel: DsaCourseViewModel,
  uiState: DsaUiState,
  activeProblem: DsaPracticeProblem,
  isWideLayout: Boolean = false,
  modifier: Modifier = Modifier
) {
  val clipboardManager = LocalClipboardManager.current
  var copiedFeedback by remember { mutableStateOf(false) }

  LaunchedEffect(copiedFeedback) {
    if (copiedFeedback) {
      delay(1800)
      copiedFeedback = false
    }
  }

  val hasAnyError = uiState.compilerError.isNotBlank() || uiState.runtimeError.isNotBlank()

  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)),
    border = BorderStroke(1.dp, Color(0xFF1E293B)),
    modifier = modifier
      .fillMaxWidth()
      .testTag("dsa_practice_output_card")
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      // Header Bar: Terminal title + Copy / Clear actions
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f)
        ) {
          Icon(
            imageVector = Icons.Default.Terminal,
            contentDescription = "Execution Console",
            tint = Color(0xFF38BDF8),
            modifier = Modifier.size(18.dp)
          )
          Text(
            text = "Execution Console",
            color = Color(0xFFF8FAFC),
            fontWeight = FontWeight.Bold,
            fontSize = 13.5.sp
          )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.CenterVertically) {
          TextButton(
            onClick = {
              val copyPayload = uiState.programOutput.ifEmpty {
                listOf(uiState.compilerError, uiState.runtimeError)
                  .filter { it.isNotBlank() }
                  .joinToString("\n")
              }
              if (copyPayload.isNotEmpty()) {
                clipboardManager.setText(AnnotatedString(copyPayload))
                copiedFeedback = true
              }
            },
            enabled = uiState.programOutput.isNotEmpty() || hasAnyError,
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_practice_copy_btn")
          ) {
            Icon(
              imageVector = Icons.Default.ContentCopy,
              contentDescription = "Copy Output",
              tint = if (uiState.programOutput.isNotEmpty() || hasAnyError) Color(0xFF38BDF8) else Color(0xFF475569),
              modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = if (copiedFeedback) "Copied" else "Copy",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = if (copiedFeedback) Color(0xFF34D399) else if (uiState.programOutput.isNotEmpty() || hasAnyError) Color(0xFF38BDF8) else Color(0xFF475569)
            )
          }

          TextButton(
            onClick = viewModel::clearPracticeOutput,
            enabled = uiState.hasRunCode || uiState.programOutput.isNotEmpty() || hasAnyError || uiState.testCaseResults.isNotEmpty(),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_practice_clear_btn")
          ) {
            Icon(
              imageVector = Icons.Default.DeleteSweep,
              contentDescription = "Clear Output",
              tint = Color(0xFF94A3B8),
              modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
              text = "Clear",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFF94A3B8)
            )
          }
        }
      }

      // Live Execution Status & Metadata Strip (Verdict, Language, Tests Passed/Total, Time when available, Exit Code when available)
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        if (uiState.verdict != DsaExecutionVerdict.IDLE) {
          DsaVerdictBadge(verdict = uiState.verdict)
        }
        ConsoleMetaChip(
          label = "Lang",
          value = uiState.selectedPracticeLanguage.displayName,
          accentColor = Color(0xFF38BDF8)
        )
        ConsoleMetaChip(
          label = "Tests",
          value = "${uiState.passedTestCasesCount}/${uiState.totalTestCasesCount.coerceAtLeast(activeProblem.testCases.size)}",
          accentColor = when {
            !uiState.hasRunCode -> Color(0xFF94A3B8)
            uiState.passedTestCasesCount == uiState.totalTestCasesCount.coerceAtLeast(1) -> Color(0xFF34D399)
            else -> Color(0xFFFBBF24)
          }
        )
        uiState.executionTimeSeconds?.takeIf { it.isNotBlank() }?.let { execTime ->
          ConsoleMetaChip(
            label = "Time",
            value = "${execTime}s",
            accentColor = Color(0xFFA78BFA)
          )
        }
        uiState.exitCode?.takeIf { it.isNotBlank() }?.let { code ->
          ConsoleMetaChip(
            label = "Exit",
            value = code,
            accentColor = if (code == "0") Color(0xFF34D399) else Color(0xFFFCA5A5)
          )
        }
      }

      // Tab Navigation Bar: Output, Graph Diagram, Custom Input, Test Cases, Errors, Execution Details
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(Color(0xFF090D16), RoundedCornerShape(10.dp))
          .padding(4.dp)
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        DsaOutputTab.entries.forEach { tab ->
          val selected = uiState.activeOutputTab == tab
          val tagSuffix = when (tab) {
            DsaOutputTab.OUTPUT -> "output"
            DsaOutputTab.GRAPH_DIAGRAM -> "graph_diagram"
            DsaOutputTab.CUSTOM_INPUT -> "custom_input"
            DsaOutputTab.TEST_CASES -> "test_cases"
            DsaOutputTab.ERRORS -> "errors"
            DsaOutputTab.DETAILS -> "details"
          }
          val badgeCount = when (tab) {
            DsaOutputTab.TEST_CASES -> uiState.testCaseResults.size.takeIf { it > 0 }
            else -> null
          }
          val indicatorDotColor = when {
            tab == DsaOutputTab.ERRORS && hasAnyError -> Color(0xFFEF4444)
            tab == DsaOutputTab.GRAPH_DIAGRAM && uiState.parsedGraphResult is DsaPracticeGraphResult.Success -> Color(0xFF10B981)
            tab == DsaOutputTab.GRAPH_DIAGRAM && uiState.parsedGraphResult is DsaPracticeGraphResult.Error -> Color(0xFFF59E0B)
            else -> null
          }
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = if (selected) Color(0xFF1E293B) else Color.Transparent,
            border = if (selected) BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.5f)) else null,
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .clip(RoundedCornerShape(8.dp))
              .clickable { viewModel.selectOutputTab(tab) }
              .testTag("dsa_output_tab_$tagSuffix")
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
              Text(
                text = if (badgeCount != null) "${tab.label} ($badgeCount)" else tab.label,
                fontSize = 12.sp,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) Color(0xFFF8FAFC) else Color(0xFF94A3B8)
              )
              if (indicatorDotColor != null) {
                Box(
                  modifier = Modifier
                    .size(7.dp)
                    .background(indicatorDotColor, CircleShape)
                )
              }
            }
          }
        }
      }

      // Active Tab Content
      when (uiState.activeOutputTab) {
        DsaOutputTab.OUTPUT -> OutputTabContent(
          uiState = uiState,
          hasAnyError = hasAnyError,
          onOpenErrorsTab = { viewModel.selectOutputTab(DsaOutputTab.ERRORS) }
        )
        DsaOutputTab.GRAPH_DIAGRAM -> DsaPracticeGraphCanvas(
          graphResult = uiState.parsedGraphResult,
          isCodeRunning = uiState.isCodeRunning,
          hasRunCode = uiState.hasRunCode,
          isWideLayout = isWideLayout,
          modifier = Modifier.fillMaxWidth()
        )
        DsaOutputTab.CUSTOM_INPUT -> CustomInputTabContent(
          uiState = uiState,
          onStdinChange = viewModel::updateStdinInput,
          onLoadSample = viewModel::loadSampleInput,
          onClearInput = { viewModel.updateStdinInput("") },
          onRunCode = viewModel::runPracticeCode
        )
        DsaOutputTab.TEST_CASES -> TestCasesTabContent(
          uiState = uiState,
          activeProblem = activeProblem,
          onRunAllTests = viewModel::runAllTestCases
        )
        DsaOutputTab.ERRORS -> ErrorsTabContent(
          uiState = uiState,
          hasAnyError = hasAnyError
        )
        DsaOutputTab.DETAILS -> ExecutionDetailsTabContent(
          uiState = uiState,
          activeProblem = activeProblem
        )
      }
    }
  }
}

@Composable
private fun OutputTabContent(
  uiState: DsaUiState,
  hasAnyError: Boolean,
  onOpenErrorsTab: () -> Unit
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Text(
      text = "Standard Output (stdout)",
      fontSize = 11.sp,
      fontWeight = FontWeight.SemiBold,
      color = Color(0xFF94A3B8)
    )
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .heightIn(min = 100.dp, max = 250.dp)
        .background(Color(0xFF090D16), RoundedCornerShape(10.dp))
        .border(1.dp, Color(0xFF1E293B), RoundedCornerShape(10.dp))
        .padding(12.dp)
        .verticalScroll(rememberScrollState())
        .horizontalScroll(rememberScrollState())
    ) {
      when {
        uiState.isCodeRunning -> {
          Text(
            text = "Compiling and running ${uiState.selectedPracticeLanguage.displayName} code...",
            fontFamily = FontFamily.Monospace,
            fontSize = 12.5.sp,
            color = Color(0xFF93C5FD)
          )
        }
        !uiState.hasRunCode -> {
          Text(
            text = "Ready. Tap Run Code to run with stdin, or switch to Custom Input before executing.",
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = Color(0xFF64748B),
            fontStyle = FontStyle.Italic
          )
        }
        uiState.programOutput.isNotEmpty() -> {
          Text(
            text = uiState.programOutput,
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            color = Color(0xFFE2E8F0),
            modifier = Modifier.testTag("dsa_practice_stdout_text")
          )
        }
        else -> {
          Text(
            text = "(No standard output produced — print to stdout to display output here)",
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = Color(0xFF94A3B8),
            fontStyle = FontStyle.Italic,
            modifier = Modifier.testTag("dsa_practice_empty_stdout_note")
          )
        }
      }
    }

    if (hasAnyError && !uiState.isCodeRunning) {
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFF450A0A),
        border = BorderStroke(1.dp, Color(0xFF991B1B)),
        modifier = Modifier
          .fillMaxWidth()
          .clickable { onOpenErrorsTab() }
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween
        ) {
          Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
            Icon(
              imageVector = Icons.Default.Warning,
              contentDescription = "Error",
              tint = Color(0xFFFCA5A5),
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = if (uiState.compilerError.isNotBlank()) "Compilation error captured" else "Runtime error / stderr captured",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = Color(0xFFFECACA)
            )
          }
          Text(
            text = "View Errors",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFFCA5A5)
          )
        }
      }
    }
  }
}

@Composable
private fun CustomInputTabContent(
  uiState: DsaUiState,
  onStdinChange: (String) -> Unit,
  onLoadSample: () -> Unit,
  onClearInput: () -> Unit,
  onRunCode: () -> Unit
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = "Custom Program Input (stdin)",
        fontSize = 11.5.sp,
        fontWeight = FontWeight.SemiBold,
        color = Color(0xFFCBD5E1)
      )
      Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        TextButton(
          onClick = onLoadSample,
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("dsa_practice_load_sample_btn")
        ) {
          Text("Sample Input", fontSize = 11.5.sp, color = Color(0xFF38BDF8), fontWeight = FontWeight.SemiBold)
        }
        TextButton(
          onClick = onClearInput,
          modifier = Modifier.defaultMinSize(minHeight = 48.dp)
        ) {
          Text("Clear", fontSize = 11.5.sp, color = Color(0xFF94A3B8))
        }
      }
    }

    OutlinedTextField(
      value = uiState.stdinInput,
      onValueChange = onStdinChange,
      placeholder = {
        Text(
          "Enter custom stdin here (multi-line supported)...",
          fontFamily = FontFamily.Monospace,
          fontSize = 12.sp,
          color = Color(0xFF64748B)
        )
      },
      textStyle = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        color = Color(0xFFF8FAFC)
      ),
      colors = OutlinedTextFieldDefaults.colors(
        focusedContainerColor = Color(0xFF090D16),
        unfocusedContainerColor = Color(0xFF090D16),
        focusedBorderColor = Color(0xFF38BDF8),
        unfocusedBorderColor = Color(0xFF334155),
        cursorColor = Color(0xFF38BDF8)
      ),
      minLines = 3,
      maxLines = 6,
      modifier = Modifier
        .fillMaxWidth()
        .testTag("dsa_practice_stdin_editor")
    )

    Button(
      onClick = onRunCode,
      enabled = !uiState.isCodeRunning,
      colors = ButtonDefaults.buttonColors(containerColor = DsaAccentPrimary),
      shape = RoundedCornerShape(10.dp),
      modifier = Modifier
        .fillMaxWidth()
        .defaultMinSize(minHeight = 48.dp)
        .testTag("dsa_practice_run_custom_btn")
    ) {
      Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
      Spacer(modifier = Modifier.width(6.dp))
      Text("Run Code with Custom Input", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
    }

    if (uiState.hasRunCode && uiState.lastExecutedStdin.isNotEmpty()) {
      Text(
        text = "Last executed stdin: ${uiState.lastExecutedStdin.replace("\n", " ↵ ")}",
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        color = Color(0xFF94A3B8)
      )
    }
  }
}

@Composable
private fun TestCasesTabContent(
  uiState: DsaUiState,
  activeProblem: DsaPracticeProblem,
  onRunAllTests: () -> Unit
) {
  val expandedMap = remember(activeProblem.id, uiState.testCaseResults) {
    mutableStateMapOf<Int, Boolean>()
  }

  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      horizontalArrangement = Arrangement.SpaceBetween,
      verticalAlignment = Alignment.CenterVertically
    ) {
      Text(
        text = if (uiState.testCaseResults.isNotEmpty()) {
          "Passed ${uiState.passedTestCasesCount} of ${uiState.testCaseResults.size} Test Cases"
        } else {
          "${activeProblem.testCases.size} Test Cases Available"
        },
        fontSize = 12.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFFE2E8F0)
      )
      OutlinedButton(
        onClick = onRunAllTests,
        enabled = !uiState.isCodeRunning,
        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.6f)),
        modifier = Modifier.defaultMinSize(minHeight = 48.dp)
      ) {
        Text("Run All Tests", fontSize = 11.5.sp, color = Color(0xFF34D399), fontWeight = FontWeight.Bold)
      }
    }

    if (uiState.testCaseResults.isEmpty()) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFF090D16),
        border = BorderStroke(1.dp, Color(0xFF1E293B)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = "Tap Run Tests to execute your solution against all ${activeProblem.testCases.size} test cases and inspect Input, Expected Output, and Actual Output.",
          fontSize = 12.sp,
          lineHeight = 18.sp,
          color = Color(0xFF94A3B8),
          modifier = Modifier.padding(12.dp)
        )
      }
    } else {
      uiState.testCaseResults.forEach { tc ->
        val expanded = expandedMap[tc.number] == true
        ExpandableTestCaseCard(
          testCase = tc,
          expanded = expanded,
          onToggle = { expandedMap[tc.number] = !expanded }
        )
      }
    }
  }
}

@Composable
private fun ExpandableTestCaseCard(
  testCase: DsaTestCaseResult,
  expanded: Boolean,
  onToggle: () -> Unit
) {
  val containerColor = if (testCase.passed) Color(0xFF064E3B).copy(alpha = 0.55f) else Color(0xFF450A0A).copy(alpha = 0.8f)
  val borderColor = if (testCase.passed) Color(0xFF10B981).copy(alpha = 0.5f) else Color(0xFFEF4444).copy(alpha = 0.55f)
  val statusTint = if (testCase.passed) Color(0xFF34D399) else Color(0xFFFCA5A5)

  Surface(
    shape = RoundedCornerShape(10.dp),
    color = containerColor,
    border = BorderStroke(1.dp, borderColor),
    modifier = Modifier.fillMaxWidth()
  ) {
    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .defaultMinSize(minHeight = 48.dp)
          .clip(RoundedCornerShape(8.dp))
          .clickable { onToggle() }
          .testTag("dsa_test_case_card_${testCase.number}"),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f)
        ) {
          Icon(
            imageVector = if (testCase.passed) Icons.Default.CheckCircle else Icons.Default.Cancel,
            contentDescription = if (testCase.passed) "Passed" else "Failed",
            tint = statusTint,
            modifier = Modifier.size(16.dp)
          )
          Text(
            text = "Test Case #${testCase.number}: ${testCase.name}",
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFF8FAFC)
          )
        }

        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Surface(
            shape = RoundedCornerShape(6.dp),
            color = if (testCase.passed) Color(0xFF065F46) else Color(0xFF7F1D1D)
          ) {
            Text(
              text = if (testCase.passed) "PASS" else "FAIL • ${testCase.statusLabel}",
              fontSize = 10.5.sp,
              fontWeight = FontWeight.ExtraBold,
              color = statusTint,
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            )
          }
          Icon(
            imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
            contentDescription = if (expanded) "Collapse test case" else "Expand test case",
            tint = Color(0xFFCBD5E1),
            modifier = Modifier.size(18.dp)
          )
        }
      }

      AnimatedVisibility(visible = expanded) {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .testTag("dsa_test_case_details_${testCase.number}"),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          TestCaseIoBlock(label = "Input (stdin)", content = testCase.stdin.ifEmpty { "(empty)" }, textColor = Color(0xFF93C5FD))
          TestCaseIoBlock(label = "Expected Output", content = testCase.expectedOutput.ifEmpty { "(empty)" }, textColor = Color(0xFF34D399))
          TestCaseIoBlock(
            label = "Actual Output",
            content = testCase.actualOutput.ifEmpty { "(empty stdout)" },
            textColor = if (testCase.passed) Color(0xFFE2E8F0) else Color(0xFFFDBA74)
          )
          if (testCase.errorMessage.isNotBlank()) {
            TestCaseIoBlock(label = "Error", content = testCase.errorMessage, textColor = Color(0xFFFCA5A5))
          }
          val metaParts = buildList {
            testCase.executionTimeSeconds?.let { add("Time: ${it}s") }
            testCase.exitCode?.let { add("Exit Code: $it") }
          }
          if (metaParts.isNotEmpty()) {
            Text(
              text = metaParts.joinToString("  •  "),
              fontFamily = FontFamily.Monospace,
              fontSize = 10.5.sp,
              color = Color(0xFF94A3B8)
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TestCaseIoBlock(label: String, content: String, textColor: Color) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Text(
      text = label,
      fontSize = 10.5.sp,
      fontWeight = FontWeight.Bold,
      color = Color(0xFF94A3B8)
    )
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .background(Color(0xFF090D16), RoundedCornerShape(6.dp))
        .padding(8.dp)
        .horizontalScroll(rememberScrollState())
    ) {
      Text(
        text = content,
        fontFamily = FontFamily.Monospace,
        fontSize = 11.5.sp,
        lineHeight = 16.sp,
        color = textColor
      )
    }
  }
}

@Composable
private fun ErrorsTabContent(
  uiState: DsaUiState,
  hasAnyError: Boolean
) {
  if (!hasAnyError) {
    Surface(
      shape = RoundedCornerShape(10.dp),
      color = Color(0xFF090D16),
      border = BorderStroke(1.dp, Color(0xFF1E293B)),
      modifier = Modifier.fillMaxWidth()
    ) {
      Row(
        modifier = Modifier.padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Icon(
          imageVector = Icons.Default.CheckCircle,
          contentDescription = null,
          tint = Color(0xFF34D399),
          modifier = Modifier.size(16.dp)
        )
        Text(
          text = if (uiState.hasRunCode) {
            "No compilation or runtime errors reported."
          } else {
            "Compilation errors and runtime stderr diagnostics will appear here."
          },
          fontSize = 12.sp,
          color = Color(0xFF94A3B8)
        )
      }
    }
    return
  }

  Surface(
    shape = RoundedCornerShape(10.dp),
    color = Color(0xFF450A0A),
    border = BorderStroke(1.dp, Color(0xFF991B1B)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("dsa_practice_error_panel")
  ) {
    Column(
      modifier = Modifier
        .padding(12.dp)
        .heightIn(max = 240.dp)
        .verticalScroll(rememberScrollState()),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      if (uiState.compilerError.isNotBlank()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(Icons.Default.Cancel, contentDescription = "Compilation Error", tint = Color(0xFFFCA5A5), modifier = Modifier.size(16.dp))
          Text("Compilation Error", fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color.White)
        }
        Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
          Text(
            text = uiState.compilerError,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = Color(0xFFFECACA)
          )
        }
      }

      if (uiState.runtimeError.isNotBlank()) {
        if (uiState.compilerError.isNotBlank()) {
          HorizontalDivider(color = Color(0xFF991B1B))
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Icon(
            Icons.Default.Warning,
            contentDescription = "Runtime Error",
            tint = Color(0xFFFCD34D),
            modifier = Modifier.size(16.dp)
          )
          Text(
            text = if (uiState.verdict == DsaExecutionVerdict.TIME_LIMIT_EXCEEDED) "Time Limit Exceeded" else "Runtime Error / stderr",
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = Color.White
          )
        }
        Box(modifier = Modifier.horizontalScroll(rememberScrollState())) {
          Text(
            text = uiState.runtimeError,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = Color(0xFFFECACA)
          )
        }
      }
    }
  }
}

@Composable
private fun ExecutionDetailsTabContent(
  uiState: DsaUiState,
  activeProblem: DsaPracticeProblem
) {
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = Color(0xFF090D16),
    border = BorderStroke(1.dp, Color(0xFF1E293B)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("dsa_execution_details_panel")
  ) {
    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
      DetailMetaRow("Programming Language", uiState.selectedPracticeLanguage.displayName)
      DetailMetaRow(
        "Compiler / Runtime",
        uiState.compilerVersion.ifBlank { uiState.selectedPracticeLanguage.defaultCompilerVersion }
      )
      DetailMetaRow(
        "Execution Status",
        uiState.verdict.label.ifBlank { "Not executed yet" }
      )
      DetailMetaRow(
        "Test Cases Passed",
        "${uiState.passedTestCasesCount} / ${uiState.totalTestCasesCount.coerceAtLeast(activeProblem.testCases.size)}"
      )
      uiState.executionTimeSeconds?.takeIf { it.isNotBlank() }?.let { timeSec ->
        DetailMetaRow("Execution Time", "${timeSec} s")
      }
      uiState.exitCode?.takeIf { it.isNotBlank() }?.let { code ->
        DetailMetaRow("Exit Code", code)
      }
      uiState.memoryKb?.let { kb ->
        DetailMetaRow("Memory Used", "$kb KB")
      }
      if (uiState.executedProvider.isNotBlank()) {
        DetailMetaRow("Execution Engine", uiState.executedProvider)
      }
    }
  }
}

@Composable
private fun DetailMetaRow(label: String, value: String) {
  val key = label.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
  Row(
    modifier = Modifier.fillMaxWidth(),
    horizontalArrangement = Arrangement.SpaceBetween,
    verticalAlignment = Alignment.CenterVertically
  ) {
    Text(text = label, fontSize = 12.sp, color = Color(0xFF94A3B8))
    Text(
      text = value,
      fontFamily = FontFamily.Monospace,
      fontSize = 12.sp,
      fontWeight = FontWeight.SemiBold,
      color = Color(0xFFF8FAFC),
      modifier = Modifier.testTag("dsa_detail_value_$key")
    )
  }
}

@Composable
private fun DsaVerdictBadge(verdict: DsaExecutionVerdict) {
  val (bg, fg) = when (verdict) {
    DsaExecutionVerdict.ACCEPTED -> Color(0xFF065F46) to Color(0xFF34D399)
    DsaExecutionVerdict.WRONG_ANSWER -> Color(0xFF7C2D12) to Color(0xFFFDBA74)
    DsaExecutionVerdict.COMPILATION_ERROR,
    DsaExecutionVerdict.RUNTIME_ERROR -> Color(0xFF7F1D1D) to Color(0xFFFCA5A5)
    DsaExecutionVerdict.TIME_LIMIT_EXCEEDED -> Color(0xFF78350F) to Color(0xFFFCD34D)
    DsaExecutionVerdict.EXECUTED -> Color(0xFF1E3A8A) to Color(0xFF93C5FD)
    DsaExecutionVerdict.RUNNING -> Color(0xFF312E81) to Color(0xFFC7D2FE)
    DsaExecutionVerdict.IDLE -> Color(0xFF1E293B) to Color(0xFF94A3B8)
  }
  Surface(
    shape = RoundedCornerShape(8.dp),
    color = bg
  ) {
    Text(
      text = verdict.label,
      fontSize = 11.sp,
      fontWeight = FontWeight.ExtraBold,
      color = fg,
      modifier = Modifier
        .padding(horizontal = 9.dp, vertical = 4.dp)
        .testTag("dsa_output_verdict_badge")
    )
  }
}

@Composable
private fun ConsoleMetaChip(label: String, value: String, accentColor: Color) {
  Surface(
    shape = RoundedCornerShape(7.dp),
    color = Color(0xFF1E293B),
    border = BorderStroke(1.dp, Color(0xFF334155))
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Text(text = "$label:", fontSize = 10.5.sp, color = Color(0xFF94A3B8))
      Text(
        text = value,
        fontFamily = FontFamily.Monospace,
        fontSize = 10.5.sp,
        fontWeight = FontWeight.Bold,
        color = accentColor
      )
    }
  }
}
