package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Input
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.LinuxCommandDoc
import com.example.model.LinuxPracticeMission
import com.example.model.LinuxTerminalExecutionMode
import com.example.model.TerminalLine
import com.example.ui.theme.PbrainAmberAccent
import com.example.ui.theme.PbrainEmeraldTertiary
import com.example.ui.theme.PbrainIndigoPrimary
import com.example.ui.viewmodel.LinuxTerminalUiState
import com.example.ui.viewmodel.LinuxTerminalViewModel

private val TerminalCanvasBg = Color(0xFF060A10)
private val TerminalHeaderBg = Color(0xFF0F1726)
private val TerminalBorderColor = Color(0xFF24324B)
private val TerminalPromptGreen = Color(0xFF34D399)
private val TerminalPathCyan = Color(0xFF38BDF8)
private val TerminalOutputText = Color(0xFFE2E8F0)
private val TerminalErrorBg = Color(0xFF2A0F14)
private val TerminalErrorBorder = Color(0xFF7F1D1D)
private val TerminalErrorText = Color(0xFFFCA5A5)
private val TerminalBannerText = Color(0xFFFDE68A)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LinuxTerminalSimulatorScreen(
  onNavigateBack: () -> Unit,
  modifier: Modifier = Modifier,
  terminalViewModel: LinuxTerminalViewModel = viewModel()
) {
  val uiState by terminalViewModel.uiState.collectAsStateWithLifecycle()

  BackHandler {
    onNavigateBack()
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    containerColor = MaterialTheme.colorScheme.background,
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(
              text = "Linux CLI Simulator",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              maxLines = 1
            )
            Text(
              text = "${uiState.terminalState.user}@${uiState.terminalState.host}: ${uiState.terminalState.displayWorkingDir()}",
              style = MaterialTheme.typography.labelSmall,
              fontFamily = FontFamily.Monospace,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          }
        },
        navigationIcon = {
          IconButton(
            onClick = onNavigateBack,
            modifier = Modifier.testTag("linux_sim_back_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.ArrowBack,
              contentDescription = "Navigate back"
            )
          }
        },
        actions = {
          IconButton(
            onClick = { terminalViewModel.toggleCheatSheetDialog(true) },
            modifier = Modifier.testTag("linux_sim_cheat_sheet_button")
          ) {
            Icon(
              imageVector = Icons.AutoMirrored.Filled.HelpOutline,
              contentDescription = "Command Reference"
            )
          }
          IconButton(
            onClick = { terminalViewModel.clearTerminal() },
            modifier = Modifier.testTag("linux_sim_clear_button")
          ) {
            Icon(
              imageVector = Icons.Default.DeleteSweep,
              contentDescription = "Clear terminal"
            )
          }
          IconButton(
            onClick = { terminalViewModel.resetSandbox() },
            modifier = Modifier.testTag("linux_sim_reset_button")
          ) {
            Icon(
              imageVector = Icons.Default.RestartAlt,
              contentDescription = "Reset sandbox filesystem"
            )
          }
        },
        colors = TopAppBarDefaults.topAppBarColors(
          containerColor = MaterialTheme.colorScheme.surface
        )
      )
    }
  ) { paddingValues ->
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxSize()
        .padding(paddingValues)
        .navigationBarsPadding()
        .imePadding(),
      contentAlignment = Alignment.TopCenter
    ) {
      val useSideBySide = maxWidth >= 900.dp &&
        uiState.executionMode == LinuxTerminalExecutionMode.SIMULATED_SANDBOX
      val isCompactHeight = maxHeight < 540.dp

      Column(
        modifier = Modifier
          .fillMaxSize()
          .widthIn(max = 1280.dp)
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        // 0. Environment Mode Switcher (Simulation Sandbox vs Real Bash 5.0 Container)
        EnvironmentModeToggleBar(
          activeMode = uiState.executionMode,
          onSelectMode = { terminalViewModel.setExecutionMode(it) }
        )

        if (useSideBySide) {
          Row(
            modifier = Modifier
              .weight(1f)
              .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
          ) {
            Box(
              modifier = Modifier
                .weight(0.38f)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
            ) {
              PracticeMissionPanel(
                uiState = uiState,
                onSelectMission = { terminalViewModel.selectMission(it) },
                onToggleHint = { terminalViewModel.toggleMissionHint(it) },
                onInsertCommand = { terminalViewModel.insertCommandSnippet(it) }
              )
            }

            Column(
              modifier = Modifier
                .weight(0.62f)
                .fillMaxHeight(),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              TerminalOutputViewport(
                uiState = uiState,
                modifier = Modifier
                  .weight(1f)
                  .heightIn(min = 160.dp)
                  .fillMaxWidth()
              )

              AnimatedVisibility(visible = !uiState.lastValidationSummary.isNullOrBlank()) {
                ValidationStatusBanner(
                  summary = uiState.lastValidationSummary.orEmpty(),
                  isError = uiState.lastValidationIsError
                )
              }

              AnimatedVisibility(
                visible = uiState.executionMode == LinuxTerminalExecutionMode.REAL_BASH_CONTAINER &&
                  uiState.interactiveSession.isWaitingForInput
              ) {
                RealBashInteractiveStdinDock(
                  uiState = uiState,
                  onSubmitStdin = { terminalViewModel.submitInteractiveStdin(it) },
                  onSendEof = { terminalViewModel.sendInteractiveEof() }
                )
              }

              TerminalInputDock(
                commandInput = uiState.commandInput,
                isExecutingRemote = uiState.isExecutingRemote,
                canNavigateHistory = uiState.terminalState.commandHistory.isNotEmpty(),
                onCommandInputChange = { terminalViewModel.onCommandInputChanged(it) },
                onRunCommand = {
                  if (uiState.isExecutingRemote) terminalViewModel.cancelRemoteCommand()
                  else terminalViewModel.executeCurrentCommand()
                },
                onHistoryUp = { terminalViewModel.navigateHistoryUp() },
                onHistoryDown = { terminalViewModel.navigateHistoryDown() },
                onQuickInsert = { terminalViewModel.insertCommandSnippet(it) },
                onQuickClear = { terminalViewModel.clearTerminal() }
              )
            }
          }
        } else {
          // 1. Practice Missions Strip & Active Task Card (shown in Sandbox mode)
          if (uiState.executionMode == LinuxTerminalExecutionMode.SIMULATED_SANDBOX) {
            PracticeMissionPanel(
              uiState = uiState,
              initiallyExpanded = !isCompactHeight,
              onSelectMission = { terminalViewModel.selectMission(it) },
              onToggleHint = { terminalViewModel.toggleMissionHint(it) },
              onInsertCommand = { terminalViewModel.insertCommandSnippet(it) }
            )
          }

          // 2. Terminal Output Viewport
          TerminalOutputViewport(
            uiState = uiState,
            modifier = Modifier
              .weight(1f)
              .heightIn(min = 100.dp)
              .fillMaxWidth()
          )

          // 3. Command Validation Banner
          AnimatedVisibility(visible = !uiState.lastValidationSummary.isNullOrBlank()) {
            ValidationStatusBanner(
              summary = uiState.lastValidationSummary.orEmpty(),
              isError = uiState.lastValidationIsError
            )
          }

          AnimatedVisibility(
            visible = uiState.executionMode == LinuxTerminalExecutionMode.REAL_BASH_CONTAINER &&
              uiState.interactiveSession.isWaitingForInput
          ) {
            RealBashInteractiveStdinDock(
              uiState = uiState,
              onSubmitStdin = { terminalViewModel.submitInteractiveStdin(it) },
              onSendEof = { terminalViewModel.sendInteractiveEof() }
            )
          }

          // 4. Quick Command & History Chips + Interactive TextField Input
          TerminalInputDock(
            commandInput = uiState.commandInput,
            isExecutingRemote = uiState.isExecutingRemote,
            canNavigateHistory = uiState.terminalState.commandHistory.isNotEmpty(),
            onCommandInputChange = { terminalViewModel.onCommandInputChanged(it) },
            onRunCommand = {
              if (uiState.isExecutingRemote) terminalViewModel.cancelRemoteCommand()
              else terminalViewModel.executeCurrentCommand()
            },
            onHistoryUp = { terminalViewModel.navigateHistoryUp() },
            onHistoryDown = { terminalViewModel.navigateHistoryDown() },
            onQuickInsert = { terminalViewModel.insertCommandSnippet(it) },
            onQuickClear = { terminalViewModel.clearTerminal() }
          )
        }
      }
    }
  }

  if (uiState.showCheatSheetDialog) {
    CommandReferenceDialog(
      docs = uiState.commandDocs,
      onInsertExample = { example ->
        terminalViewModel.insertCommandSnippet(example)
        terminalViewModel.toggleCheatSheetDialog(false)
      },
      onDismiss = { terminalViewModel.toggleCheatSheetDialog(false) }
    )
  }
}

@Composable
private fun EnvironmentModeToggleBar(
  activeMode: LinuxTerminalExecutionMode,
  onSelectMode: (LinuxTerminalExecutionMode) -> Unit
) {
  Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(8.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      FilterChip(
        selected = activeMode == LinuxTerminalExecutionMode.SIMULATED_SANDBOX,
        onClick = { onSelectMode(LinuxTerminalExecutionMode.SIMULATED_SANDBOX) },
        label = { Text("Simulation Sandbox", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
        modifier = Modifier.testTag("linux_mode_simulated_chip")
      )
      FilterChip(
        selected = activeMode == LinuxTerminalExecutionMode.REAL_BASH_CONTAINER,
        onClick = { onSelectMode(LinuxTerminalExecutionMode.REAL_BASH_CONTAINER) },
        label = { Text("Real Bash 5.0 Shell", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
        colors = FilterChipDefaults.filterChipColors(
          selectedContainerColor = PbrainEmeraldTertiary.copy(alpha = 0.2f)
        ),
        modifier = Modifier.testTag("linux_mode_real_chip")
      )
    }
    Text(
      text = activeMode.badgeText,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      maxLines = 1,
      overflow = TextOverflow.Ellipsis,
      modifier = Modifier.testTag("linux_mode_badge_text")
    )
  }
}

@Composable
private fun PracticeMissionPanel(
  uiState: LinuxTerminalUiState,
  initiallyExpanded: Boolean = true,
  onSelectMission: (String) -> Unit,
  onToggleHint: (String) -> Unit,
  onInsertCommand: (String) -> Unit
) {
  val selectedMission = uiState.selectedMission
  val completedIds = uiState.terminalState.completedMissionIds
  val isSelectedCompleted = selectedMission.id in completedIds
  val hintVisible = uiState.revealedHintMissionId == selectedMission.id
  val progressFraction = if (uiState.missions.isEmpty()) 0f else {
    uiState.completedCount.toFloat() / uiState.missions.size.toFloat()
  }
  var expanded by remember(initiallyExpanded) { mutableStateOf(initiallyExpanded) }

  Card(
    shape = RoundedCornerShape(14.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("linux_mission_card")
  ) {
    Column(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          modifier = Modifier.weight(1f)
        ) {
          Icon(
            imageVector = Icons.Default.Terminal,
            contentDescription = null,
            tint = PbrainIndigoPrimary,
            modifier = Modifier.size(16.dp)
          )
          Text(
            text = "Practice Labs • ${uiState.completedCount}/${uiState.missions.size}",
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface
          )
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = MaterialTheme.colorScheme.primaryContainer,
          modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .clickable { expanded = !expanded }
            .testTag("linux_mission_collapse_button")
        ) {
          Text(
            text = if (expanded) "Hide" else "Show",
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      LinearProgressIndicator(
        progress = { progressFraction },
        modifier = Modifier
          .fillMaxWidth()
          .height(4.dp)
          .clip(RoundedCornerShape(4.dp)),
        color = PbrainEmeraldTertiary,
        trackColor = MaterialTheme.colorScheme.surfaceVariant
      )

      AnimatedVisibility(visible = expanded) {
        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
          // Mission step selector row
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            uiState.missions.forEach { mission ->
              val done = mission.id in completedIds
              val selected = mission.id == selectedMission.id
              Surface(
                modifier = Modifier
                  .clip(RoundedCornerShape(8.dp))
                  .clickable { onSelectMission(mission.id) }
                  .testTag("linux_mission_chip_${mission.id}"),
                shape = RoundedCornerShape(8.dp),
                color = when {
                  selected -> PbrainIndigoPrimary
                  done -> PbrainEmeraldTertiary.copy(alpha = 0.14f)
                  else -> MaterialTheme.colorScheme.surfaceVariant
                },
                border = if (done && !selected) {
                  BorderStroke(1.dp, PbrainEmeraldTertiary.copy(alpha = 0.5f))
                } else null
              ) {
                Row(
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                  if (done) {
                    Icon(
                      imageVector = Icons.Default.CheckCircle,
                      contentDescription = "Completed",
                      tint = if (selected) Color.White else PbrainEmeraldTertiary,
                      modifier = Modifier.size(13.dp)
                    )
                  }
                  Text(
                    text = "${mission.number}. ${mission.title}",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = if (selected || done) FontWeight.Bold else FontWeight.Medium,
                    color = when {
                      selected -> Color.White
                      done -> PbrainEmeraldTertiary
                      else -> MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1
                  )
                }
              }
            }
          }

          // Active Mission Instructions & Quick Hint
          Text(
            text = "${selectedMission.number}. ${selectedMission.instruction}" +
              if (isSelectedCompleted) " (Completed ✓)" else "",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            Surface(
              modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable { onToggleHint(selectedMission.id) }
                .testTag("linux_mission_hint_button"),
              shape = RoundedCornerShape(8.dp),
              color = PbrainAmberAccent.copy(alpha = 0.14f)
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
              ) {
                Icon(
                  imageVector = Icons.Default.Lightbulb,
                  contentDescription = "Toggle hint",
                  tint = PbrainAmberAccent,
                  modifier = Modifier.size(14.dp)
                )
                Text(
                  text = if (hintVisible) "Hide Hint" else "Hint",
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onSurface
                )
              }
            }

            Surface(
              modifier = Modifier
                .weight(1f, fill = false)
                .clip(RoundedCornerShape(8.dp))
                .clickable { onInsertCommand(selectedMission.commandTemplate) }
                .testTag("linux_mission_fill_button"),
              shape = RoundedCornerShape(8.dp),
              color = MaterialTheme.colorScheme.primaryContainer
            ) {
              Text(
                text = "Insert: ${selectedMission.commandTemplate}",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
              )
            }
          }

          AnimatedVisibility(visible = hintVisible) {
            Text(
              text = "Hint: ${selectedMission.exampleHint}",
              style = MaterialTheme.typography.labelSmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TerminalOutputViewport(
  uiState: LinuxTerminalUiState,
  modifier: Modifier = Modifier
) {
  val lines = uiState.terminalState.outputLines
  val listState = rememberLazyListState()

  LaunchedEffect(lines.size) {
    if (lines.isNotEmpty()) {
      listState.animateScrollToItem(lines.lastIndex)
    }
  }

  Surface(
    modifier = modifier.testTag("linux_terminal_viewport"),
    shape = RoundedCornerShape(16.dp),
    color = TerminalCanvasBg,
    border = BorderStroke(1.dp, TerminalBorderColor)
  ) {
    Column(modifier = Modifier.fillMaxSize()) {
      // Terminal Window Chrome Bar
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(TerminalHeaderBg)
          .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFEF4444)))
          Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFFF59E0B)))
          Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(Color(0xFF10B981)))
          Spacer(modifier = Modifier.width(6.dp))
          Text(
            text = if (uiState.executionMode == LinuxTerminalExecutionMode.REAL_BASH_CONTAINER) {
              "bash 5.0 • isolated container"
            } else {
              "sandbox • ${uiState.terminalState.displayWorkingDir()}"
            },
            style = MaterialTheme.typography.labelMedium,
            fontFamily = FontFamily.Monospace,
            color = TerminalPathCyan,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        val lastExit = uiState.terminalState.lastExitCode
        Surface(
          shape = RoundedCornerShape(6.dp),
          color = if (lastExit == 0) {
            TerminalPromptGreen.copy(alpha = 0.16f)
          } else {
            TerminalErrorText.copy(alpha = 0.18f)
          }
        ) {
          Text(
            text = "Exit $lastExit",
            style = MaterialTheme.typography.labelSmall,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = if (lastExit == 0) TerminalPromptGreen else TerminalErrorText,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
          )
        }
      }

      if (uiState.isExecutingRemote) {
        LinearProgressIndicator(
          modifier = Modifier
            .fillMaxWidth()
            .height(3.dp)
            .testTag("linux_terminal_loading_indicator"),
          color = TerminalPromptGreen,
          trackColor = TerminalHeaderBg
        )
      }

      // Scrollable Terminal Log
      SelectionContainer(modifier = Modifier.weight(1f).fillMaxWidth()) {
        LazyColumn(
          state = listState,
          modifier = Modifier
            .fillMaxSize()
            .testTag("linux_terminal_output"),
          contentPadding = PaddingValues(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          items(lines, key = { it.id }) { line ->
            TerminalHistoryLine(line = line)
          }
        }
      }
    }
  }
}

@Composable
private fun TerminalHistoryLine(line: TerminalLine) {
  Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
    if (line.prompt != null && line.commandText != null) {
      val annotatedPrompt = buildAnnotatedString {
        val parts = line.prompt.split(":", limit = 2)
        if (parts.size == 2) {
          withStyle(SpanStyle(color = TerminalPromptGreen, fontWeight = FontWeight.Bold)) {
            append(parts[0])
          }
          withStyle(SpanStyle(color = Color(0xFF94A3B8))) {
            append(":")
          }
          withStyle(SpanStyle(color = TerminalPathCyan, fontWeight = FontWeight.Bold)) {
            append(parts[1])
          }
        } else {
          withStyle(SpanStyle(color = TerminalPromptGreen, fontWeight = FontWeight.Bold)) {
            append(line.prompt)
          }
        }
        withStyle(SpanStyle(color = Color.White, fontWeight = FontWeight.SemiBold)) {
          append(line.commandText)
        }
      }
      Text(
        text = annotatedPrompt,
        fontFamily = FontFamily.Monospace,
        fontSize = 13.sp,
        lineHeight = 18.sp
      )
    }

    val separateErrorText = when {
      line.errorText.isNotBlank() -> line.errorText
      line.isError && line.outputText.isNotBlank() -> line.outputText
      else -> ""
    }
    val stdoutText = if (line.isError && line.errorText.isBlank()) "" else line.outputText

    if (stdoutText.isNotEmpty()) {
      Text(
        text = stdoutText,
        fontFamily = FontFamily.Monospace,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        color = if (line.isSystemBanner) TerminalBannerText else TerminalOutputText
      )
    }

    if (separateErrorText.isNotEmpty()) {
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = TerminalErrorBg,
        border = BorderStroke(1.dp, TerminalErrorBorder),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)) {
          Text(
            text = "ERROR (Exit ${line.exitCode})${line.modeBadge?.let { " • $it" }.orEmpty()}",
            fontFamily = FontFamily.Monospace,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.Bold,
            color = TerminalErrorText
          )
          Text(
            text = separateErrorText,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = TerminalErrorText
          )
        }
      }
    }
  }
}

@Composable
private fun ValidationStatusBanner(
  summary: String,
  isError: Boolean
) {
  val tint = if (isError) MaterialTheme.colorScheme.error else PbrainEmeraldTertiary
  Surface(
    shape = RoundedCornerShape(10.dp),
    color = tint.copy(alpha = 0.12f),
    border = BorderStroke(1.dp, tint.copy(alpha = 0.35f)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("linux_validation_banner")
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Icon(
        imageVector = if (isError) Icons.Default.ErrorOutline else Icons.Default.CheckCircle,
        contentDescription = null,
        tint = tint,
        modifier = Modifier.size(16.dp)
      )
      Text(
        text = summary,
        style = MaterialTheme.typography.labelMedium,
        fontWeight = FontWeight.SemiBold,
        color = MaterialTheme.colorScheme.onSurface,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
      )
    }
  }
}

@Composable
private fun RealBashInteractiveStdinDock(
  uiState: LinuxTerminalUiState,
  onSubmitStdin: (String) -> Unit,
  onSendEof: () -> Unit
) {
  val session = uiState.interactiveSession
  var draftInput by remember(session.pendingInputIndex, uiState.pendingRemoteCommand) {
    mutableStateOf("")
  }

  Surface(
    shape = RoundedCornerShape(14.dp),
    color = Color(0xFF0F1B2E),
    border = BorderStroke(1.5.dp, Color(0xFFFBBF24)),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("linux_sim_interactive_stdin_dock")
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Input,
          contentDescription = null,
          tint = Color(0xFFFBBF24),
          modifier = Modifier.size(16.dp)
        )
        Text(
          text = session.activePromptText.ifBlank {
            "Waiting for interactive Bash stdin #${session.pendingInputIndex}"
          },
          fontFamily = FontFamily.Monospace,
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFFFDE68A),
          maxLines = 2,
          overflow = TextOverflow.Ellipsis,
          modifier = Modifier.weight(1f)
        )
      }

      if (session.enteredInputs.isNotEmpty()) {
        Text(
          text = "Sent stdin: ${session.enteredInputs.joinToString(" | ")}",
          fontFamily = FontFamily.Monospace,
          fontSize = 11.sp,
          color = Color(0xFF93C5FD),
          maxLines = 1,
          overflow = TextOverflow.Ellipsis
        )
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        OutlinedTextField(
          value = draftInput,
          onValueChange = { draftInput = it },
          enabled = !uiState.isExecutingRemote,
          singleLine = true,
          placeholder = {
            Text(
              text = "Type Bash stdin #${session.pendingInputIndex}...",
              fontFamily = FontFamily.Monospace,
              fontSize = 12.sp,
              color = Color(0xFF64748B)
            )
          },
          prefix = {
            Text(
              text = "stdin> ",
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              color = Color(0xFF38BDF8)
            )
          },
          textStyle = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            color = Color(0xFFF8FAFC)
          ),
          keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Send,
            keyboardType = KeyboardType.Ascii
          ),
          keyboardActions = KeyboardActions(
            onSend = {
              if (!uiState.isExecutingRemote) {
                val valueToSend = draftInput
                draftInput = ""
                onSubmitStdin(valueToSend)
              }
            }
          ),
          shape = RoundedCornerShape(10.dp),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = Color(0xFF060A10),
            unfocusedContainerColor = Color(0xFF060A10),
            focusedBorderColor = Color(0xFFFBBF24),
            unfocusedBorderColor = Color(0xFF38BDF8),
            focusedTextColor = Color(0xFFF8FAFC),
            unfocusedTextColor = Color(0xFFF8FAFC)
          ),
          modifier = Modifier
            .weight(1f)
            .testTag("linux_sim_interactive_stdin_input")
        )

        Button(
          onClick = {
            val valueToSend = draftInput
            draftInput = ""
            onSubmitStdin(valueToSend)
          },
          enabled = !uiState.isExecutingRemote,
          shape = RoundedCornerShape(10.dp),
          contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
          colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
          modifier = Modifier
            .defaultMinSize(minWidth = 64.dp, minHeight = 48.dp)
            .testTag("linux_sim_interactive_send_button")
        ) {
          Text("Send", fontWeight = FontWeight.Bold, fontSize = 12.sp)
        }

        OutlinedButton(
          onClick = onSendEof,
          enabled = !uiState.isExecutingRemote,
          shape = RoundedCornerShape(10.dp),
          border = BorderStroke(1.dp, Color(0xFF475569)),
          contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("linux_sim_interactive_eof_button")
        ) {
          Text("EOF", fontSize = 11.5.sp, color = Color(0xFFE2E8F0))
        }
      }
    }
  }
}

@Composable
private fun TerminalInputDock(
  commandInput: String,
  isExecutingRemote: Boolean,
  canNavigateHistory: Boolean,
  onCommandInputChange: (String) -> Unit,
  onRunCommand: () -> Unit,
  onHistoryUp: () -> Unit,
  onHistoryDown: () -> Unit,
  onQuickInsert: (String) -> Unit,
  onQuickClear: () -> Unit
) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    // Quick-command & History navigation chips
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .horizontalScroll(rememberScrollState()),
      horizontalArrangement = Arrangement.spacedBy(6.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      QuickTerminalChip(
        label = "Prev",
        icon = Icons.Default.KeyboardArrowUp,
        enabled = canNavigateHistory,
        onClick = onHistoryUp,
        tag = "linux_history_up_button"
      )
      QuickTerminalChip(
        label = "Next",
        icon = Icons.Default.KeyboardArrowDown,
        enabled = canNavigateHistory,
        onClick = onHistoryDown,
        tag = "linux_history_down_button"
      )
      listOf("pwd", "ls -la", "cd ..", "cd ~", "tree", "grep ", "ps aux", "df -h", "free -h", "help").forEach { snippet ->
        QuickTerminalChip(
          label = snippet.trim(),
          onClick = { onQuickInsert(snippet) },
          tag = "linux_quick_${snippet.trim().replace(" ", "_").replace("-", "")}"
        )
      }
      QuickTerminalChip(
        label = "clear",
        onClick = onQuickClear,
        tag = "linux_quick_clear"
      )
    }

    // TextField Input + Run + Clear Buttons
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      OutlinedTextField(
        value = commandInput,
        onValueChange = onCommandInputChange,
        modifier = Modifier
          .weight(1f)
          .testTag("linux_command_input"),
        singleLine = true,
        textStyle = TextStyle(
          fontFamily = FontFamily.Monospace,
          fontSize = 14.sp
        ),
        placeholder = {
          Text(
            text = "Type a command (e.g. ls -la)",
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        },
        prefix = {
          Text(
            text = "$ ",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            color = PbrainEmeraldTertiary
          )
        },
        trailingIcon = {
          if (commandInput.isNotEmpty()) {
            IconButton(
              onClick = { onCommandInputChange("") },
              modifier = Modifier.testTag("linux_clear_input_button")
            ) {
              Icon(
                imageVector = Icons.Default.Clear,
                contentDescription = "Clear command text"
              )
            }
          }
        },
        keyboardOptions = KeyboardOptions(
          imeAction = ImeAction.Send,
          autoCorrectEnabled = false,
          keyboardType = KeyboardType.Ascii
        ),
        keyboardActions = KeyboardActions(
          onSend = { onRunCommand() }
        ),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = MaterialTheme.colorScheme.surface,
          unfocusedContainerColor = MaterialTheme.colorScheme.surface
        )
      )

      Button(
        onClick = onRunCommand,
        modifier = Modifier
          .defaultMinSize(minWidth = 68.dp, minHeight = 52.dp)
          .testTag("linux_run_command_button"),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
        colors = ButtonDefaults.buttonColors(
          containerColor = if (isExecutingRemote) MaterialTheme.colorScheme.error else PbrainIndigoPrimary
        )
      ) {
        if (isExecutingRemote) {
          CircularProgressIndicator(
            modifier = Modifier.size(16.dp),
            strokeWidth = 2.dp,
            color = Color.White
          )
          Spacer(modifier = Modifier.width(6.dp))
          Text("Stop", fontWeight = FontWeight.Bold)
        } else {
          Icon(
            imageVector = Icons.AutoMirrored.Filled.Send,
            contentDescription = "Run command",
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Run",
            fontWeight = FontWeight.Bold
          )
        }
      }

      OutlinedButton(
        onClick = onQuickClear,
        modifier = Modifier
          .defaultMinSize(minWidth = 56.dp, minHeight = 52.dp)
          .testTag("linux_dock_clear_button"),
        shape = RoundedCornerShape(14.dp),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
      ) {
        Text("Clear", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
      }
    }
  }
}

@Composable
private fun QuickTerminalChip(
  label: String,
  onClick: () -> Unit,
  tag: String,
  icon: androidx.compose.ui.graphics.vector.ImageVector? = null,
  enabled: Boolean = true
) {
  Surface(
    modifier = Modifier
      .defaultMinSize(minHeight = 40.dp)
      .clip(RoundedCornerShape(10.dp))
      .clickable(enabled = enabled) { onClick() }
      .testTag(tag),
    shape = RoundedCornerShape(10.dp),
    color = if (enabled) {
      MaterialTheme.colorScheme.surfaceVariant
    } else {
      MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
    },
    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(3.dp)
    ) {
      if (icon != null) {
        Icon(
          imageVector = icon,
          contentDescription = label,
          tint = if (enabled) {
            MaterialTheme.colorScheme.onSurface
          } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
          },
          modifier = Modifier.size(16.dp)
        )
      }
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.SemiBold,
        color = if (enabled) {
          MaterialTheme.colorScheme.onSurface
        } else {
          MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
        }
      )
    }
  }
}

@Composable
private fun CommandReferenceDialog(
  docs: List<LinuxCommandDoc>,
  onInsertExample: (String) -> Unit,
  onDismiss: () -> Unit
) {
  AlertDialog(
    onDismissRequest = onDismiss,
    modifier = Modifier.testTag("linux_cheat_sheet_dialog"),
    title = {
      Text(
        text = "Linux Command Reference",
        fontWeight = FontWeight.Bold
      )
    },
    text = {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .heightIn(max = 380.dp)
          .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Text(
          text = "Tap any command card to insert its example into your terminal input.",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        docs.forEach { doc ->
          Surface(
            modifier = Modifier
              .fillMaxWidth()
              .clip(RoundedCornerShape(10.dp))
              .clickable { onInsertExample(doc.example) },
            shape = RoundedCornerShape(10.dp),
            color = MaterialTheme.colorScheme.surfaceVariant
          ) {
            Column(
              modifier = Modifier.padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
              ) {
                Text(
                  text = doc.command,
                  style = MaterialTheme.typography.labelLarge,
                  fontFamily = FontFamily.Monospace,
                  fontWeight = FontWeight.Bold,
                  color = PbrainIndigoPrimary
                )
                Text(
                  text = doc.category,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant
                )
              }
              Text(
                text = doc.summary,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface
              )
              Text(
                text = "$ ${doc.example}",
                style = MaterialTheme.typography.labelSmall,
                fontFamily = FontFamily.Monospace,
                color = PbrainEmeraldTertiary
              )
            }
          }
        }
      }
    },
    confirmButton = {
      TextButton(onClick = onDismiss) {
        Text("Close")
      }
    }
  )
}
