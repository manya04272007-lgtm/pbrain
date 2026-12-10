package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardReturn
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Input
import androidx.compose.material.icons.filled.Terminal
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.network.ConsoleEntryType
import com.example.network.InteractiveConsoleEntry
import com.example.network.InteractiveExecutionPhase
import com.example.network.InteractiveSessionState

private val TerminalBg = Color(0xFF0A101D)
private val TerminalHeaderBg = Color(0xFF111A2E)
private val TerminalPromptBg = Color(0xFF0F2537)
private val TerminalPromptAccent = Color(0xFF38BDF8)
private val TerminalInputBadgeBg = Color(0xFF1E3A8A)
private val TerminalInputSurfaceBg = Color(0xFF15223B)
private val TerminalInputText = Color(0xFF93C5FD)
private val TerminalErrorBg = Color(0xFF2B1016)
private val TerminalErrorAccent = Color(0xFFF87171)
private val TerminalSuccessAccent = Color(0xFF34D399)
private val TerminalWaitingAccent = Color(0xFFFBBF24)

@Composable
fun InteractiveTerminalPanel(
  session: InteractiveSessionState,
  languageName: String,
  isRunning: Boolean,
  batchStdin: String,
  onBatchStdinChange: (String) -> Unit,
  onSubmitInteractiveInput: (String) -> Unit,
  onSendEof: () -> Unit,
  onClearConsole: () -> Unit,
  batchStdinTestTag: String,
  modifier: Modifier = Modifier,
  showBatchStdinEditor: Boolean = true,
  panelTestTag: String = "interactive_terminal_panel",
  interactiveInputTestTag: String = "interactive_stdin_textfield",
  interactiveSendTestTag: String = "interactive_stdin_send_button",
  interactiveEofTestTag: String = "interactive_stdin_eof_button",
  statusBadgeTestTag: String = "interactive_terminal_status_badge"
) {
  var interactiveDraft by remember { mutableStateOf("") }
  val clipboardManager = LocalClipboardManager.current
  val transcriptScroll = rememberScrollState()

  LaunchedEffect(session.entries.size, session.phase) {
    if (session.entries.isNotEmpty()) {
      transcriptScroll.animateScrollTo(transcriptScroll.maxValue)
    }
  }

  Column(
    modifier = modifier.fillMaxWidth(),
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    if (showBatchStdinEditor) {
      OutlinedTextField(
        value = batchStdin,
        onValueChange = onBatchStdinChange,
        modifier = Modifier
          .fillMaxWidth()
          .testTag(batchStdinTestTag),
        label = {
          Text(
            text = "Standard Input (stdin) — optional pre-fill (or leave blank for interactive prompts)",
            fontSize = 11.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
          )
        },
        placeholder = {
          Text(
            text = "Pre-fill lines (optional), or tap Run to enter inputs interactively",
            fontSize = 11.5.sp
          )
        },
        minLines = 1,
        maxLines = 3,
        textStyle = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 12.sp),
        shape = RoundedCornerShape(12.dp),
        colors = OutlinedTextFieldDefaults.colors(
          focusedContainerColor = MaterialTheme.colorScheme.surface,
          unfocusedContainerColor = MaterialTheme.colorScheme.surface
        )
      )
    }

    val effectivePhase = when {
      isRunning -> InteractiveExecutionPhase.RUNNING
      else -> session.phase
    }
    val borderTint = when (effectivePhase) {
      InteractiveExecutionPhase.WAITING_FOR_INPUT -> TerminalWaitingAccent
      InteractiveExecutionPhase.ERROR -> TerminalErrorAccent
      InteractiveExecutionPhase.COMPLETED -> TerminalSuccessAccent
      InteractiveExecutionPhase.RUNNING -> TerminalPromptAccent
      InteractiveExecutionPhase.IDLE -> Color(0xFF283548)
    }

    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = TerminalBg),
      border = BorderStroke(
        width = if (effectivePhase == InteractiveExecutionPhase.WAITING_FOR_INPUT) 1.5.dp else 1.dp,
        color = borderTint.copy(alpha = if (effectivePhase == InteractiveExecutionPhase.IDLE) 0.7f else 0.75f)
      ),
      modifier = Modifier
        .fillMaxWidth()
        .testTag(panelTestTag)
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        // Terminal Chrome Header
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .background(TerminalHeaderBg)
            .padding(horizontal = 12.dp, vertical = 9.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
          ) {
            Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFEF4444)))
            Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(0xFFF59E0B)))
            Box(modifier = Modifier.size(9.dp).clip(CircleShape).background(Color(0xFF10B981)))
          }

          Icon(
            imageVector = Icons.Default.Terminal,
            contentDescription = null,
            tint = TerminalPromptAccent,
            modifier = Modifier.size(15.dp)
          )

          Text(
            text = "Interactive Console • $languageName",
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = Color(0xFFE2E8F0),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
          )

          val (badgeBg, badgeFg, badgeLabel) = when (effectivePhase) {
            InteractiveExecutionPhase.RUNNING -> Triple(
              TerminalPromptAccent.copy(alpha = 0.16f),
              TerminalPromptAccent,
              "Running..."
            )
            InteractiveExecutionPhase.WAITING_FOR_INPUT -> Triple(
              TerminalWaitingAccent.copy(alpha = 0.2f),
              TerminalWaitingAccent,
              "Input #${session.pendingInputIndex}"
            )
            InteractiveExecutionPhase.COMPLETED -> Triple(
              TerminalSuccessAccent.copy(alpha = 0.16f),
              TerminalSuccessAccent,
              "Completed"
            )
            InteractiveExecutionPhase.ERROR -> Triple(
              TerminalErrorAccent.copy(alpha = 0.18f),
              TerminalErrorAccent,
              "Error"
            )
            InteractiveExecutionPhase.IDLE -> Triple(
              Color(0xFF1E293B),
              Color(0xFF94A3B8),
              "Ready"
            )
          }

          Surface(
            shape = RoundedCornerShape(8.dp),
            color = badgeBg,
            modifier = Modifier.testTag(statusBadgeTestTag)
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
              if (effectivePhase == InteractiveExecutionPhase.RUNNING) {
                CircularProgressIndicator(
                  modifier = Modifier.size(11.dp),
                  strokeWidth = 1.8.dp,
                  color = badgeFg
                )
              } else {
                Icon(
                  imageVector = when (effectivePhase) {
                    InteractiveExecutionPhase.WAITING_FOR_INPUT -> Icons.Default.Input
                    InteractiveExecutionPhase.ERROR -> Icons.Default.ErrorOutline
                    else -> Icons.Default.CheckCircle
                  },
                  contentDescription = null,
                  tint = badgeFg,
                  modifier = Modifier.size(12.dp)
                )
              }
              Text(
                text = badgeLabel,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = badgeFg
              )
            }
          }

          if (session.entries.isNotEmpty()) {
            Icon(
              imageVector = Icons.Default.ContentCopy,
              contentDescription = "Copy console transcript",
              tint = Color(0xFF94A3B8),
              modifier = Modifier
                .size(18.dp)
                .clickable {
                  val fullTranscript = session.entries.joinToString("\n") { entry ->
                    when (entry.type) {
                      ConsoleEntryType.USER_INPUT -> "stdin> ${entry.text}"
                      ConsoleEntryType.PROMPT -> entry.text
                      ConsoleEntryType.ERROR -> "ERROR: ${entry.text}"
                      ConsoleEntryType.SYSTEM -> "[${entry.text}]"
                      ConsoleEntryType.OUTPUT -> entry.text
                    }
                  }
                  clipboardManager.setText(AnnotatedString(fullTranscript))
                }
                .padding(2.dp)
            )
            Text(
              text = "Clear",
              fontSize = 11.sp,
              fontWeight = FontWeight.SemiBold,
              color = TerminalPromptAccent,
              modifier = Modifier
                .clickable { onClearConsole() }
                .padding(horizontal = 4.dp, vertical = 2.dp)
            )
          }
        }

        if (isRunning) {
          LinearProgressIndicator(
            modifier = Modifier
              .fillMaxWidth()
              .height(2.5.dp),
            color = TerminalPromptAccent,
            trackColor = TerminalHeaderBg
          )
        }

        // Scrollable Transcript View
        SelectionContainer {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .heightIn(min = 96.dp, max = 270.dp)
              .verticalScroll(transcriptScroll)
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            if (session.entries.isEmpty()) {
              Text(
                text = if (isRunning) {
                  "Executing $languageName program..."
                } else {
                  "Console ready. Programs using scanf(), cin, Scanner, input(), readline(), or read will pause here so you can type inputs interactively."
                },
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 18.sp,
                color = Color(0xFF94A3B8)
              )
            } else {
              session.entries.forEach { entry ->
                TerminalTranscriptRow(entry = entry)
              }
            }
          }
        }

        // Interactive Stdin Input Section (always accessible when waiting for input, and cleanly informative otherwise)
        AnimatedVisibility(visible = session.isWaitingForInput || session.enteredInputs.isNotEmpty()) {
          Column(modifier = Modifier.fillMaxWidth()) {
            HorizontalDivider(color = Color(0xFF1E293B))
            Column(
              modifier = Modifier
                .fillMaxWidth()
                .background(if (session.isWaitingForInput) Color(0xFF101C33) else Color(0xFF0D1526))
                .padding(horizontal = 12.dp, vertical = 10.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
              ) {
                Text(
                  text = if (session.isWaitingForInput) {
                    val promptPreview = session.activePromptText.trim().take(48)
                    if (promptPreview.isNotEmpty()) {
                      "Input #${session.pendingInputIndex} required for: \"$promptPreview\""
                    } else {
                      "Enter Input #${session.pendingInputIndex} and tap Send"
                    }
                  } else {
                    "Entered inputs (${session.enteredInputs.size}): ${session.enteredInputs.joinToString(" | ")}"
                  },
                  style = MaterialTheme.typography.labelSmall,
                  fontWeight = FontWeight.SemiBold,
                  color = if (session.isWaitingForInput) TerminalWaitingAccent else Color(0xFF94A3B8),
                  maxLines = 2,
                  overflow = TextOverflow.Ellipsis,
                  modifier = Modifier.weight(1f)
                )
              }

              if (session.isWaitingForInput) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.spacedBy(8.dp),
                  verticalAlignment = Alignment.CenterVertically
                ) {
                  OutlinedTextField(
                    value = interactiveDraft,
                    onValueChange = { interactiveDraft = it },
                    enabled = !isRunning,
                    singleLine = true,
                    placeholder = {
                      Text(
                        text = "Type input value #${session.pendingInputIndex}...",
                        fontFamily = FontFamily.Monospace,
                        fontSize = 12.5.sp,
                        color = Color(0xFF64748B)
                      )
                    },
                    prefix = {
                      Text(
                        text = "stdin> ",
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = TerminalPromptAccent
                      )
                    },
                    textStyle = TextStyle(
                      fontFamily = FontFamily.Monospace,
                      fontSize = 13.sp,
                      color = Color(0xFFF8FAFC)
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                      onSend = {
                        if (!isRunning) {
                          val valueToSend = interactiveDraft
                          interactiveDraft = ""
                          onSubmitInteractiveInput(valueToSend)
                        }
                      }
                    ),
                    shape = RoundedCornerShape(10.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                      focusedContainerColor = Color(0xFF09101E),
                      unfocusedContainerColor = Color(0xFF09101E),
                      focusedBorderColor = TerminalWaitingAccent,
                      unfocusedBorderColor = TerminalPromptAccent.copy(alpha = 0.55f),
                      focusedTextColor = Color(0xFFF8FAFC),
                      unfocusedTextColor = Color(0xFFF8FAFC)
                    ),
                    modifier = Modifier
                      .weight(1f)
                      .testTag(interactiveInputTestTag)
                  )

                  Button(
                    onClick = {
                      val valueToSend = interactiveDraft
                      interactiveDraft = ""
                      onSubmitInteractiveInput(valueToSend)
                    },
                    enabled = !isRunning,
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                    colors = ButtonDefaults.buttonColors(
                      containerColor = Color(0xFF2563EB),
                      contentColor = Color.White
                    ),
                    modifier = Modifier
                      .defaultMinSize(minWidth = 64.dp, minHeight = 48.dp)
                      .testTag(interactiveSendTestTag)
                  ) {
                    Icon(
                      imageVector = Icons.AutoMirrored.Filled.Send,
                      contentDescription = "Send input to stdin",
                      modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Send", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                  }

                  OutlinedButton(
                    onClick = onSendEof,
                    enabled = !isRunning,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFF475569)),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
                    modifier = Modifier
                      .defaultMinSize(minHeight = 48.dp)
                      .testTag(interactiveEofTestTag)
                  ) {
                    Text(
                      text = "EOF",
                      fontWeight = FontWeight.SemiBold,
                      fontSize = 11.5.sp,
                      color = Color(0xFFCBD5E1)
                    )
                  }
                }
              }
            }
          }
        }

        // Execution Telemetry Footer when finished
        if (session.statusSummary.isNotBlank() && session.phase != InteractiveExecutionPhase.WAITING_FOR_INPUT) {
          HorizontalDivider(color = Color(0xFF1E293B))
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .background(Color(0xFF0D1526))
              .padding(horizontal = 12.dp, vertical = 7.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = session.statusSummary,
              fontFamily = FontFamily.Monospace,
              fontSize = 11.sp,
              color = if (session.phase == InteractiveExecutionPhase.ERROR) TerminalErrorAccent else TerminalSuccessAccent,
              maxLines = 1,
              overflow = TextOverflow.Ellipsis,
              modifier = Modifier.weight(1f)
            )
            if (session.enteredInputs.isNotEmpty()) {
              Text(
                text = "${session.enteredInputs.size} stdin input(s)",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.5.sp,
                color = TerminalInputText
              )
            }
          }
        }
      }
    }
  }
}

@Composable
private fun TerminalTranscriptRow(entry: InteractiveConsoleEntry) {
  when (entry.type) {
    ConsoleEntryType.OUTPUT -> {
      Text(
        text = entry.text,
        fontFamily = FontFamily.Monospace,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        color = Color(0xFFE2E8F0)
      )
    }
    ConsoleEntryType.PROMPT -> {
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = TerminalPromptBg,
        border = BorderStroke(1.dp, TerminalPromptAccent.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Text(
            text = "PROMPT",
            fontFamily = FontFamily.Monospace,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = TerminalWaitingAccent
          )
          Text(
            text = entry.text,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFFF0F9FF)
          )
        }
      }
    }
    ConsoleEntryType.USER_INPUT -> {
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = TerminalInputSurfaceBg,
        border = BorderStroke(1.dp, Color(0xFF3B82F6).copy(alpha = 0.55f)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(5.dp),
            color = TerminalInputBadgeBg
          ) {
            Row(
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
              Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardReturn,
                contentDescription = null,
                tint = TerminalInputText,
                modifier = Modifier.size(11.dp)
              )
              Text(
                text = "stdin",
                fontFamily = FontFamily.Monospace,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = TerminalInputText
              )
            }
          }
          Text(
            text = entry.text.ifEmpty { "(empty line)" },
            fontFamily = FontFamily.Monospace,
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (entry.text.isEmpty()) Color(0xFF94A3B8) else Color(0xFFDBEAFE)
          )
        }
      }
    }
    ConsoleEntryType.ERROR -> {
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = TerminalErrorBg,
        border = BorderStroke(1.dp, TerminalErrorAccent.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = entry.text,
          fontFamily = FontFamily.Monospace,
          fontSize = 12.sp,
          lineHeight = 18.sp,
          color = Color(0xFFFCA5A5),
          modifier = Modifier.padding(10.dp)
        )
      }
    }
    ConsoleEntryType.SYSTEM -> {
      Text(
        text = "• ${entry.text}",
        fontFamily = FontFamily.Monospace,
        fontSize = 11.sp,
        color = Color(0xFF94A3B8)
      )
    }
  }
}
