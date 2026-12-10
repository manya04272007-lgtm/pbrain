package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.LinuxTerminalEngine
import com.example.model.LinuxExecutionResult
import com.example.model.MockTerminalState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

private val PhosphorBlackBg = Color(0xFF040805)
private val PhosphorSurfaceBg = Color(0xFF08110B)
private val PhosphorHeaderBg = Color(0xFF0D1B12)
private val PhosphorBorder = Color(0xFF1F6F3D)
private val PhosphorGreen = Color(0xFF4ADE80)
private val PhosphorBrightGreen = Color(0xFF22C55E)
private val PhosphorMintText = Color(0xFF86EFAC)
private val PhosphorMutedGreen = Color(0xFF4B8A61)
private val PhosphorErrorText = Color(0xFFFCA5A5)

sealed interface LinuxTerminalPhase {
  data object Idle : LinuxTerminalPhase
  data class Executing(val command: String) : LinuxTerminalPhase
  data class OutputReady(val lastCommand: String, val exitCode: Int) : LinuxTerminalPhase
  data class Error(val lastCommand: String, val exitCode: Int, val message: String) : LinuxTerminalPhase
  data object Cleared : LinuxTerminalPhase

  fun statusLabel(): String = when (this) {
    Idle -> "READY"
    is Executing -> "RUNNING"
    is OutputReady -> "EXIT $exitCode"
    is Error -> "ERR $exitCode"
    Cleared -> "CLEARED"
  }
}

data class LinuxTerminalOutputEntry(
  val id: Long,
  val prompt: String,
  val command: String,
  val output: String,
  val isError: Boolean = false,
  val exitCode: Int = 0,
  val isBanner: Boolean = false
)

sealed interface LinuxTerminalAction {
  data class UpdateInput(val text: String) : LinuxTerminalAction
  data class RunCommand(val rawCommand: String? = null) : LinuxTerminalAction
  data object ClearTerminal : LinuxTerminalAction
  data object ResetTerminal : LinuxTerminalAction
}

data class LinuxTerminalViewState(
  val phase: LinuxTerminalPhase = LinuxTerminalPhase.Idle,
  val commandInput: String = "",
  val prompt: String = "student@pbrain:~$",
  val workingDirectory: String = "~",
  val outputEntries: List<LinuxTerminalOutputEntry> = defaultWelcomeEntries(),
  val commandHistory: List<String> = emptyList(),
  val vfsState: MockTerminalState = LinuxTerminalEngine.createInitialTerminalState(),
  val nextEntryId: Long = 2L
) {
  companion object {
    fun defaultWelcomeEntries(): List<LinuxTerminalOutputEntry> = listOf(
      LinuxTerminalOutputEntry(
        id = 1L,
        prompt = "",
        command = "",
        output = "PBrain Linux Shell Sandbox v2.0 — type a command (e.g. pwd, ls -la, whoami, uname -a, help) and press Run.",
        isBanner = true
      )
    )
  }
}

class LinuxTerminalStateMachine(
  initialState: LinuxTerminalViewState = LinuxTerminalViewState(),
  private val evaluator: (MockTerminalState, String) -> LinuxExecutionResult = LinuxTerminalEngine::executeCommand
) {
  private val _state = MutableStateFlow(initialState)
  val state: StateFlow<LinuxTerminalViewState> = _state.asStateFlow()

  fun dispatch(action: LinuxTerminalAction) {
    when (action) {
      is LinuxTerminalAction.UpdateInput -> {
        _state.update { current ->
          val nextPhase = if (current.phase == LinuxTerminalPhase.Cleared && action.text.isNotBlank()) {
            LinuxTerminalPhase.Idle
          } else {
            current.phase
          }
          current.copy(commandInput = action.text, phase = nextPhase)
        }
      }

      is LinuxTerminalAction.RunCommand -> {
        val current = _state.value
        val commandToRun = (action.rawCommand ?: current.commandInput).trim()
        if (commandToRun.isEmpty()) {
          _state.update { it.copy(phase = LinuxTerminalPhase.Idle) }
          return
        }

        _state.update { it.copy(phase = LinuxTerminalPhase.Executing(commandToRun)) }

        if (commandToRun == "clear") {
          val result = evaluator(current.vfsState, commandToRun)
          _state.update {
            it.copy(
              phase = LinuxTerminalPhase.Cleared,
              commandInput = "",
              outputEntries = emptyList(),
              commandHistory = it.commandHistory + commandToRun,
              vfsState = result.nextState,
              prompt = "${result.nextState.user}@${result.nextState.host}:${result.nextState.displayWorkingDir()}$",
              workingDirectory = result.nextState.displayWorkingDir()
            )
          }
          return
        }

        val promptBefore = current.prompt
        val result = evaluator(current.vfsState, commandToRun)
        val newEntry = LinuxTerminalOutputEntry(
          id = current.nextEntryId,
          prompt = promptBefore,
          command = commandToRun,
          output = result.outputText,
          isError = result.isError,
          exitCode = result.exitCode
        )
        val nextPhase = if (result.isError || result.exitCode != 0) {
          LinuxTerminalPhase.Error(
            lastCommand = commandToRun,
            exitCode = result.exitCode,
            message = result.outputText
          )
        } else {
          LinuxTerminalPhase.OutputReady(
            lastCommand = commandToRun,
            exitCode = result.exitCode
          )
        }
        val nextStateVfs = result.nextState
        _state.update {
          it.copy(
            phase = nextPhase,
            commandInput = "",
            prompt = "${nextStateVfs.user}@${nextStateVfs.host}:${nextStateVfs.displayWorkingDir()}$",
            workingDirectory = nextStateVfs.displayWorkingDir(),
            outputEntries = it.outputEntries + newEntry,
            commandHistory = it.commandHistory + commandToRun,
            vfsState = nextStateVfs,
            nextEntryId = it.nextEntryId + 1L
          )
        }
      }

      LinuxTerminalAction.ClearTerminal -> {
        _state.update { current ->
          current.copy(
            phase = LinuxTerminalPhase.Cleared,
            outputEntries = emptyList()
          )
        }
      }

      LinuxTerminalAction.ResetTerminal -> {
        _state.value = LinuxTerminalViewState()
      }
    }
  }
}

@Composable
fun rememberLinuxTerminalStateMachine(
  initialState: LinuxTerminalViewState = LinuxTerminalViewState()
): LinuxTerminalStateMachine = remember {
  LinuxTerminalStateMachine(initialState = initialState)
}

@Composable
fun LinuxTerminalView(
  modifier: Modifier = Modifier,
  stateMachine: LinuxTerminalStateMachine = rememberLinuxTerminalStateMachine(),
  headerTitle: String = "Linux Terminal",
  quickCommands: List<String> = listOf("pwd", "ls -la", "uname -a", "whoami", "df -h", "help"),
  outputMinHeight: Dp = 180.dp,
  outputMaxHeight: Dp = 280.dp
) {
  val state by stateMachine.state.collectAsStateWithLifecycle()
  val outputScrollState = rememberScrollState()

  LaunchedEffect(state.outputEntries.size) {
    if (outputScrollState.maxValue > 0) {
      outputScrollState.animateScrollTo(outputScrollState.maxValue)
    }
  }

  Surface(
    shape = RoundedCornerShape(16.dp),
    color = PhosphorBlackBg,
    border = BorderStroke(1.dp, PhosphorBorder),
    shadowElevation = 6.dp,
    modifier = modifier
      .fillMaxWidth()
      .testTag("linux_terminal_view")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .background(
          Brush.verticalGradient(
            colors = listOf(PhosphorSurfaceBg, PhosphorBlackBg)
          )
        )
    ) {
      // Terminal Chrome Header
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .background(PhosphorHeaderBg)
          .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          modifier = Modifier.weight(1f)
        ) {
          Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(0xFF14532D)))
            Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(0xFF16A34A)))
            Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(PhosphorGreen))
          }
          Icon(
            imageVector = Icons.Default.Terminal,
            contentDescription = null,
            tint = PhosphorGreen,
            modifier = Modifier.size(16.dp)
          )
          Text(
            text = "$headerTitle • ${state.prompt}",
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            color = PhosphorMintText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        }

        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(999.dp),
            color = if (state.phase is LinuxTerminalPhase.Error) {
              Color(0xFF3F1215)
            } else {
              Color(0xFF0E2A17)
            },
            border = BorderStroke(
              1.dp,
              if (state.phase is LinuxTerminalPhase.Error) PhosphorErrorText.copy(alpha = 0.6f) else PhosphorBorder
            )
          ) {
            Text(
              text = state.phase.statusLabel(),
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              fontSize = 10.sp,
              color = if (state.phase is LinuxTerminalPhase.Error) PhosphorErrorText else PhosphorGreen,
              modifier = Modifier
                .padding(horizontal = 8.dp, vertical = 3.dp)
                .testTag("linux_terminal_view_phase_badge")
            )
          }
          IconButton(
            onClick = { stateMachine.dispatch(LinuxTerminalAction.ResetTerminal) },
            modifier = Modifier
              .minimumInteractiveComponentSize()
              .testTag("linux_terminal_view_reset_button")
          ) {
            Icon(
              imageVector = Icons.Default.RestartAlt,
              contentDescription = "Reset terminal session",
              tint = PhosphorMintText,
              modifier = Modifier.size(18.dp)
            )
          }
        }
      }

      // Scrollable Terminal Output Area (Green-on-Black)
      SelectionContainer {
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = outputMinHeight, max = outputMaxHeight)
            .verticalScroll(outputScrollState)
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("linux_terminal_view_output"),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          if (state.outputEntries.isEmpty()) {
            Text(
              text = "${state.prompt} _  (Terminal cleared — enter a command below)",
              fontFamily = FontFamily.Monospace,
              fontSize = 12.sp,
              color = PhosphorMutedGreen,
              modifier = Modifier.testTag("linux_terminal_view_empty_hint")
            )
          } else {
            state.outputEntries.forEach { entry ->
              if (entry.isBanner) {
                Text(
                  text = entry.output,
                  fontFamily = FontFamily.Monospace,
                  fontSize = 11.5.sp,
                  lineHeight = 16.sp,
                  color = PhosphorMutedGreen
                )
              } else {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                  Text(
                    text = "${entry.prompt} ${entry.command}",
                    fontFamily = FontFamily.Monospace,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.5.sp,
                    color = PhosphorBrightGreen
                  )
                  val renderedOutput = entry.output.ifBlank {
                    "(completed with exit code ${entry.exitCode})"
                  }
                  Text(
                    text = renderedOutput,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 12.sp,
                    lineHeight = 17.sp,
                    color = if (entry.isError) PhosphorErrorText else PhosphorMintText
                  )
                }
              }
            }
          }
        }
      }

      // Quick Sample Chips
      if (quickCommands.isNotEmpty()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 12.dp, vertical = 4.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          quickCommands.forEach { sampleCmd ->
            Surface(
              onClick = { stateMachine.dispatch(LinuxTerminalAction.RunCommand(sampleCmd)) },
              shape = RoundedCornerShape(8.dp),
              color = PhosphorHeaderBg,
              border = BorderStroke(1.dp, PhosphorBorder.copy(alpha = 0.7f)),
              modifier = Modifier.minimumInteractiveComponentSize()
            ) {
              Text(
                text = sampleCmd,
                fontFamily = FontFamily.Monospace,
                fontSize = 11.sp,
                color = PhosphorGreen,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
              )
            }
          }
        }
      }

      // Input Field + Run & Clear Buttons
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .background(PhosphorSurfaceBg)
          .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        OutlinedTextField(
          value = state.commandInput,
          onValueChange = { stateMachine.dispatch(LinuxTerminalAction.UpdateInput(it)) },
          placeholder = {
            Text(
              text = "Type Linux command (e.g. ls -la, pwd, mkdir test)...",
              fontFamily = FontFamily.Monospace,
              fontSize = 12.sp,
              color = PhosphorMutedGreen,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
          },
          prefix = {
            Text(
              text = "$ ",
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp,
              color = PhosphorBrightGreen
            )
          },
          textStyle = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontSize = 13.sp,
            color = PhosphorGreen
          ),
          singleLine = true,
          keyboardOptions = KeyboardOptions(
            keyboardType = KeyboardType.Ascii,
            imeAction = ImeAction.Done
          ),
          keyboardActions = KeyboardActions(
            onDone = { stateMachine.dispatch(LinuxTerminalAction.RunCommand()) }
          ),
          colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = PhosphorBlackBg,
            unfocusedContainerColor = PhosphorBlackBg,
            focusedBorderColor = PhosphorBrightGreen,
            unfocusedBorderColor = PhosphorBorder,
            cursorColor = PhosphorGreen,
            focusedTextColor = PhosphorGreen,
            unfocusedTextColor = PhosphorGreen
          ),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .fillMaxWidth()
            .testTag("linux_terminal_view_input")
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Button(
            onClick = { stateMachine.dispatch(LinuxTerminalAction.RunCommand()) },
            colors = ButtonDefaults.buttonColors(
              containerColor = PhosphorBrightGreen,
              contentColor = Color(0xFF031408)
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1.3f)
              .minimumInteractiveComponentSize()
              .testTag("linux_terminal_view_run_button")
          ) {
            Icon(
              imageVector = Icons.Default.PlayArrow,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Run",
              fontWeight = FontWeight.Bold,
              fontSize = 13.sp
            )
          }

          OutlinedButton(
            onClick = { stateMachine.dispatch(LinuxTerminalAction.ClearTerminal) },
            border = BorderStroke(1.dp, PhosphorBorder),
            colors = ButtonDefaults.outlinedButtonColors(
              contentColor = PhosphorMintText
            ),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .weight(1f)
              .minimumInteractiveComponentSize()
              .testTag("linux_terminal_view_clear_button")
          ) {
            Icon(
              imageVector = Icons.Default.DeleteSweep,
              contentDescription = null,
              modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
              text = "Clear",
              fontWeight = FontWeight.SemiBold,
              fontSize = 13.sp
            )
          }
        }
      }
    }
  }
}
