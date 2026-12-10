package com.example.ui.screens.dsa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import com.example.model.CompilerLanguage
import com.example.model.DsaNotesRunnerState
import com.example.ui.components.PbrainCodeEditorCard

private val RunnerBlue = Color(0xFF2563EB)
private val RunnerBlueDark = Color(0xFF1D4ED8)

@Composable
fun DsaNotesRunnerPanel(
  runner: DsaNotesRunnerState,
  onSelectLanguage: (CompilerLanguage) -> Unit,
  onCodeChange: (String) -> Unit,
  onStdinChange: (String) -> Unit,
  onRunCode: () -> Unit,
  onResetSample: () -> Unit,
  onClearOutput: () -> Unit,
  modifier: Modifier = Modifier
) {
  val supportedLanguages = listOf(
    CompilerLanguage.C,
    CompilerLanguage.CPP,
    CompilerLanguage.JAVA,
    CompilerLanguage.PYTHON
  )

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
    elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("dsa_notes_runner_panel")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = "Interactive Compiler & Live Execution",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.ExtraBold,
            color = RunnerBlueDark
          )
          if (runner.sourceTitle.isNotBlank()) {
            Text(
              text = runner.sourceTitle,
              fontSize = 12.sp,
              color = Color(0xFF475569),
              fontWeight = FontWeight.Medium
            )
          }
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color(0xFFEFF6FF),
          border = BorderStroke(1.dp, Color(0xFFBFDBFE))
        ) {
          Text(
            text = runner.selectedLanguage.displayName,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = RunnerBlueDark,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      // 4-Language Selector (C, C++, Java, Python)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        supportedLanguages.forEach { lang ->
          val selected = runner.selectedLanguage == lang
          FilterChip(
            selected = selected,
            onClick = { onSelectLanguage(lang) },
            label = {
              Text(
                text = lang.displayName,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
              )
            },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = RunnerBlue,
              selectedLabelColor = Color.White
            ),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_notes_run_lang_${lang.name.lowercase()}")
          )
        }
      }

      // Syntax-Highlighted Editable Code Editor
      PbrainCodeEditorCard(
        code = runner.codeInput,
        onCodeChange = onCodeChange,
        language = runner.selectedLanguage,
        headerTitle = "${runner.selectedLanguage.displayName} • ${runner.selectedLanguage.fileName}",
        editorTestTag = "dsa_notes_code_editor",
        minHeight = 190.dp,
        maxHeight = 360.dp,
        accentColor = Color(0xFF60A5FA)
      )

      // Custom Input (stdin) + Expected Output preview
      OutlinedTextField(
        value = runner.stdinInput,
        onValueChange = onStdinChange,
        label = { Text("Standard Input (stdin)", fontSize = 12.sp) },
        placeholder = { Text("Enter program input...", fontSize = 12.sp) },
        textStyle = MaterialTheme.typography.bodySmall.copy(
          fontFamily = FontFamily.Monospace,
          fontSize = 12.5.sp
        ),
        minLines = 2,
        maxLines = 5,
        modifier = Modifier
          .fillMaxWidth()
          .testTag("dsa_notes_stdin_input")
      )

      if (runner.expectedOutput.isNotBlank()) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = Color(0xFFF8FAFC),
          border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Text(
              text = "Expected Sample Output",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF475569)
            )
            Text(
              text = runner.expectedOutput,
              fontFamily = FontFamily.Monospace,
              fontSize = 12.sp,
              color = Color(0xFF0F172A)
            )
          }
        }
      }

      // Action Buttons: Run Code, Reset, Clear
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Button(
          onClick = onRunCode,
          enabled = !runner.isRunning,
          colors = ButtonDefaults.buttonColors(containerColor = RunnerBlue),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .testTag("dsa_notes_run_btn")
        ) {
          if (runner.isRunning) {
            CircularProgressIndicator(
              color = Color.White,
              strokeWidth = 2.dp,
              modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text("Running...", fontWeight = FontWeight.Bold, fontSize = 13.sp)
          } else {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Run Program", fontWeight = FontWeight.Bold, fontSize = 13.sp)
          }
        }

        OutlinedButton(
          onClick = onResetSample,
          enabled = !runner.isRunning,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("dsa_notes_reset_btn")
        ) {
          Icon(Icons.Default.Refresh, contentDescription = "Reset code", modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Reset", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }

        if (runner.hasRun) {
          OutlinedButton(
            onClick = onClearOutput,
            enabled = !runner.isRunning,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_notes_clear_output_btn")
          ) {
            Icon(Icons.Default.Clear, contentDescription = "Clear output", modifier = Modifier.size(16.dp))
          }
        }
      }

      // Live Terminal Output Card (Actual Compiler stdout / stderr)
      if (runner.hasRun) {
        val hasErr = runner.stderr.isNotBlank()
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFF0F172A),
          border = BorderStroke(
            width = 1.dp,
            color = if (hasErr) Color(0xFFEF4444) else Color(0xFF334155)
          ),
          modifier = Modifier.fillMaxWidth()
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically
            ) {
              Surface(
                shape = RoundedCornerShape(6.dp),
                color = if (hasErr) Color(0xFF7F1D1D) else Color(0xFF065F46),
                modifier = Modifier.testTag("dsa_notes_status_badge")
              ) {
                Text(
                  text = runner.statusDescription.ifBlank { "Executed" },
                  fontSize = 11.sp,
                  fontWeight = FontWeight.Bold,
                  color = Color.White,
                  modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
              }

              val meta = buildList {
                runner.executionTimeSeconds?.let { add("${it}s") }
                runner.memoryKb?.let { add("${it} KB") }
                runner.exitCode?.let { add("exit $it") }
              }.joinToString(" • ")
              if (meta.isNotBlank()) {
                Text(
                  text = meta,
                  fontSize = 10.5.sp,
                  fontFamily = FontFamily.Monospace,
                  color = Color(0xFF94A3B8)
                )
              }
            }

            if (runner.stdout.isNotEmpty()) {
              Text(
                text = "stdout:",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF34D399)
              )
              Text(
                text = runner.stdout,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.5.sp,
                lineHeight = 18.sp,
                color = Color(0xFFF8FAFC),
                modifier = Modifier.testTag("dsa_notes_stdout_text")
              )
            } else if (!runner.isRunning && runner.stderr.isBlank()) {
              Text(
                text = "(Program finished with empty stdout)",
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                color = Color(0xFF94A3B8),
                modifier = Modifier.testTag("dsa_notes_stdout_text")
              )
            }

            if (runner.stderr.isNotBlank()) {
              Text(
                text = "stderr / compiler error:",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFFCA5A5)
              )
              Text(
                text = runner.stderr,
                fontFamily = FontFamily.Monospace,
                fontSize = 12.sp,
                lineHeight = 17.sp,
                color = Color(0xFFFECACA),
                modifier = Modifier.testTag("dsa_notes_stderr_text")
              )
            }
          }
        }
      }
    }
  }
}
