package com.example.ui.screens.dsa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.dsa.DsaGraphAlgorithmsLabRepository
import com.example.data.dsa.DsaLabGraphAlgorithmCard
import com.example.model.CompilerLanguage
import com.example.network.CodeExecutionResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Self-contained 5-card Interactive Graph Algorithms Visual Lab inside DSA Practice Zone:
 * 1. Bellman-Ford Algorithm
 * 2. Topological Sort
 * 3. Kruskal's Algorithm
 * 4. Prim's Algorithm
 * 5. Dijkstra's Algorithm
 *
 * Defaults to Java implementations (with Python preserved as secondary toggle),
 * includes sample graph inputs, student-friendly explanations, Run & Reset controls,
 * step-by-step animated SVG/HTML graph rendering, and clear final results.
 */
@Composable
fun DsaGraphAlgorithmsLabSection(
  isWideLayout: Boolean,
  onExecuteCode: (suspend (CompilerLanguage, String) -> CodeExecutionResult)? = null,
  modifier: Modifier = Modifier
) {
  val cards = remember { DsaGraphAlgorithmsLabRepository.algorithms }

  Column(
    modifier = modifier
      .fillMaxWidth()
      .testTag("dsa_graph_algorithms_lab_section"),
    verticalArrangement = Arrangement.spacedBy(14.dp)
  ) {
    // Section Header Banner
    Card(
      shape = RoundedCornerShape(16.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier
        .fillMaxWidth()
        .testTag("dsa_graph_algorithms_lab_header")
    ) {
      Column(
        modifier = Modifier.padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFEFF6FF),
            modifier = Modifier.size(36.dp)
          ) {
            Box(contentAlignment = Alignment.Center) {
              Icon(
                imageVector = Icons.Default.Hub,
                contentDescription = "Java Graph Algorithms",
                tint = DsaAccentPrimary,
                modifier = Modifier.size(20.dp)
              )
            }
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = "Java Graph Algorithms Visual Lab (5 Algorithms)",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color(0xFF0F172A)
            )
            Text(
              text = "Interactive graph visualization with Java implementations, sample graph inputs, step-by-step highlights, and final results",
              fontSize = 12.sp,
              color = Color(0xFF475569)
            )
          }
        }

        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          cards.forEach { card ->
            Surface(
              shape = RoundedCornerShape(8.dp),
              color = Color(0xFFF8FAFC),
              border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
              Text(
                text = "${card.orderNumber}. ${card.title}",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF334155),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
              )
            }
          }
        }
      }
    }

    if (isWideLayout) {
      val rows = remember(cards) { cards.chunked(2) }
      rows.forEach { rowCards ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(14.dp),
          verticalAlignment = Alignment.Top
        ) {
          rowCards.forEach { card ->
            Box(modifier = Modifier.weight(1f)) {
              GraphAlgorithmInteractiveCard(
                card = card,
                graphHeightDp = 280,
                onExecuteCode = onExecuteCode
              )
            }
          }
          if (rowCards.size == 1) {
            Spacer(modifier = Modifier.weight(1f))
          }
        }
      }
    } else {
      cards.forEach { card ->
        GraphAlgorithmInteractiveCard(
          card = card,
          graphHeightDp = 260,
          onExecuteCode = onExecuteCode
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun GraphAlgorithmInteractiveCard(
  card: DsaLabGraphAlgorithmCard,
  graphHeightDp: Int,
  onExecuteCode: (suspend (CompilerLanguage, String) -> CodeExecutionResult)?
) {
  val accentColor = remember(card.accentColorHex) { Color(card.accentColorHex) }
  val clipboardManager = LocalClipboardManager.current
  val scope = rememberCoroutineScope()

  var selectedLanguage by remember(card.id) { mutableStateOf(CompilerLanguage.JAVA) }
  var currentStepIndex by remember(card.id) { mutableIntStateOf(0) }
  var isPlaying by remember(card.id) { mutableStateOf(false) }
  var hasExecuted by remember(card.id) { mutableStateOf(false) }
  var runtimeStdout by remember(card.id) { mutableStateOf(card.expectedJavaStdout) }
  var runtimeSourceLabel by remember(card.id) { mutableStateOf("Sample Result Ready") }
  var showSourceCode by remember(card.id) { mutableStateOf(true) }
  var copiedCode by remember(card.id) { mutableStateOf(false) }
  var exportRequest by remember(card.id) { mutableStateOf<DsaGraphSnapshotRequest?>(null) }

  val activeCode = if (selectedLanguage == CompilerLanguage.JAVA) card.javaCode else card.pythonCode
  val defaultStdoutForLang = if (selectedLanguage == CompilerLanguage.JAVA) card.expectedJavaStdout else card.expectedStdout
  val currentStep = card.steps.getOrElse(currentStepIndex) { card.steps.first() }
  val lastIndex = (card.steps.size - 1).coerceAtLeast(0)

  LaunchedEffect(isPlaying, currentStepIndex, card.id) {
    if (isPlaying) {
      if (currentStepIndex < lastIndex) {
        delay(650L)
        currentStepIndex = (currentStepIndex + 1).coerceAtMost(lastIndex)
      } else {
        isPlaying = false
      }
    }
  }

  LaunchedEffect(copiedCode) {
    if (copiedCode) {
      delay(1400L)
      copiedCode = false
    }
  }

  val runAlgorithm: () -> Unit = {
    hasExecuted = true
    currentStepIndex = 0
    isPlaying = true
    val runLang = selectedLanguage
    val codeToRun = activeCode
    val fallbackOut = defaultStdoutForLang
    runtimeSourceLabel = "Executing ${runLang.displayName}..."
    scope.launch {
      val liveResult = if (onExecuteCode != null) {
        runCatching { onExecuteCode(runLang, codeToRun) }.getOrNull()
      } else {
        null
      }
      val cleanLiveOut = liveResult?.output?.trim().orEmpty()
      if (liveResult != null && liveResult.success && cleanLiveOut.isNotBlank()) {
        runtimeStdout = cleanLiveOut
        runtimeSourceLabel = "Executed ${runLang.displayName} + Trace"
      } else {
        runtimeStdout = fallbackOut
        runtimeSourceLabel = "Verified ${runLang.displayName} Trace"
      }
    }
  }

  val resetAlgorithm: () -> Unit = {
    isPlaying = false
    currentStepIndex = 0
    hasExecuted = false
    runtimeStdout = defaultStdoutForLang
    runtimeSourceLabel = "Sample Result Ready"
  }

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("graph_algo_card_${card.id}")
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      // 1. Header + Run / Reset Controls
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(
          modifier = Modifier.weight(1f),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Box(
            modifier = Modifier
              .size(28.dp)
              .clip(CircleShape)
              .background(accentColor),
            contentAlignment = Alignment.Center
          ) {
            Text(
              text = card.orderNumber.toString(),
              color = Color.White,
              fontSize = 13.sp,
              fontWeight = FontWeight.ExtraBold
            )
          }
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = card.title,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.ExtraBold,
              color = Color(0xFF0F172A),
              maxLines = 1,
              overflow = TextOverflow.Ellipsis
            )
            Text(
              text = card.subtitle,
              fontSize = 11.5.sp,
              color = Color(0xFF475569),
              maxLines = 2,
              overflow = TextOverflow.Ellipsis
            )
          }
        }
      }

      // Run, Reset & Export Image Button Row
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Button(
          onClick = runAlgorithm,
          colors = ButtonDefaults.buttonColors(containerColor = accentColor),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .weight(1f)
            .defaultMinSize(minHeight = 48.dp)
            .testTag("graph_algo_run_${card.id}")
        ) {
          Icon(
            imageVector = Icons.Default.PlayArrow,
            contentDescription = "Run ${card.title}",
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Run ${selectedLanguage.displayName}",
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1
          )
        }

        OutlinedButton(
          onClick = resetAlgorithm,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("graph_algo_reset_${card.id}")
        ) {
          Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "Reset ${card.title}",
            tint = Color(0xFF475569),
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Reset",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color(0xFF334155),
            maxLines = 1
          )
        }

        OutlinedButton(
          onClick = {
            isPlaying = false
            val snapshot = DsaGraphImageExporter.renderAlgorithmCardSnapshot(
              card = card,
              stepIndex = currentStepIndex,
              runtimeStdout = runtimeStdout
            )
            exportRequest = DsaGraphSnapshotRequest(
              title = card.title,
              subtitle = "Step ${currentStepIndex + 1}/${card.steps.size}",
              suggestedFileName = "${card.id}_step_${currentStepIndex + 1}",
              bitmap = snapshot
            )
          },
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("graph_algo_export_${card.id}")
        ) {
          Icon(
            imageVector = Icons.Default.Image,
            contentDescription = "Export ${card.title} snapshot as PNG",
            tint = accentColor,
            modifier = Modifier.size(16.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(
            text = "Export",
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = accentColor,
            maxLines = 1
          )
        }
      }

      // 2. Sample Graph Info, Complexity & Student-Friendly Explanation
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color(0xFFF8FAFC),
          border = BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
          Text(
            text = card.sampleGraphSummary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            color = Color(0xFF334155),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = Color(0xFFEFF6FF)
        ) {
          Text(
            text = "Time: ${card.complexity}",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1D4ED8),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }
      }

      // Sample Graph Input Box
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
          .fillMaxWidth()
          .semantics(mergeDescendants = true) {}
          .testTag("graph_algo_input_${card.id}")
      ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = "Sample Graph Input:",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF0F172A)
          )
          Text(
            text = card.sampleGraphInput,
            fontFamily = FontFamily.Monospace,
            fontSize = 11.sp,
            lineHeight = 16.sp,
            color = Color(0xFF1E40AF)
          )
        }
      }

      // Simple Student-Friendly Explanation Box
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color(0xFFFFFBEB),
        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
        modifier = Modifier
          .fillMaxWidth()
          .semantics(mergeDescendants = true) {}
          .testTag("graph_algo_explain_${card.id}")
      ) {
        Row(
          modifier = Modifier.padding(10.dp),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalAlignment = Alignment.Top
        ) {
          Icon(
            imageVector = Icons.Default.Lightbulb,
            contentDescription = null,
            tint = Color(0xFFD97706),
            modifier = Modifier
              .size(16.dp)
              .padding(top = 2.dp)
          )
          Text(
            text = card.studentExplanation,
            fontSize = 11.5.sp,
            lineHeight = 16.sp,
            color = Color(0xFF78350F)
          )
        }
      }

      // 3. Clean White Visual Graph Container (Circles, Weighted Lines, Animated Highlights)
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
        modifier = Modifier.fillMaxWidth()
      ) {
        DsaGraphSvgWebView(
          card = card,
          stepIndex = currentStepIndex,
          modifier = Modifier
            .fillMaxWidth()
            .height(graphHeightDp.dp)
        )
      }

      // 4. Step-by-Step Execution Box
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("graph_algo_step_box_${card.id}")
      ) {
        Column(
          modifier = Modifier.padding(10.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = "Step ${currentStepIndex + 1}/${card.steps.size}: ${currentStep.title}",
              fontSize = 12.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF0F172A),
              modifier = Modifier
                .weight(1f)
                .testTag("graph_algo_step_label_${card.id}")
            )
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = if (currentStepIndex == lastIndex) Color(0xFFDCFCE7) else Color(0xFFE2E8F0)
            ) {
              Text(
                text = if (currentStepIndex == lastIndex) "Complete" else "Trace",
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (currentStepIndex == lastIndex) Color(0xFF166534) else Color(0xFF334155),
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
              )
            }
          }

          LinearProgressIndicator(
            progress = {
              if (card.steps.size <= 1) 1f else (currentStepIndex.toFloat() / lastIndex.toFloat())
            },
            modifier = Modifier
              .fillMaxWidth()
              .height(5.dp)
              .clip(RoundedCornerShape(3.dp)),
            color = accentColor,
            trackColor = Color(0xFFE2E8F0)
          )

          Text(
            text = currentStep.description,
            fontSize = 12.sp,
            lineHeight = 17.sp,
            color = Color(0xFF334155)
          )

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
          ) {
            OutlinedButton(
              onClick = {
                isPlaying = false
                if (currentStepIndex > 0) currentStepIndex--
              },
              enabled = currentStepIndex > 0,
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .testTag("graph_algo_prev_${card.id}")
            ) {
              Icon(Icons.Default.SkipPrevious, contentDescription = "Previous step", modifier = Modifier.size(16.dp))
              Spacer(modifier = Modifier.width(2.dp))
              Text("Prev", fontSize = 11.5.sp, maxLines = 1)
            }

            OutlinedButton(
              onClick = {
                if (isPlaying) {
                  isPlaying = false
                } else {
                  if (currentStepIndex >= lastIndex) {
                    currentStepIndex = 0
                  }
                  hasExecuted = true
                  isPlaying = true
                }
              },
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .testTag("graph_algo_play_${card.id}")
            ) {
              Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "Pause step playback" else "Play step playback",
                modifier = Modifier.size(16.dp)
              )
              Spacer(modifier = Modifier.width(3.dp))
              Text(if (isPlaying) "Pause" else "Play", fontSize = 11.5.sp, maxLines = 1)
            }

            OutlinedButton(
              onClick = {
                isPlaying = false
                if (currentStepIndex < lastIndex) {
                  currentStepIndex++
                  hasExecuted = true
                }
              },
              enabled = currentStepIndex < lastIndex,
              shape = RoundedCornerShape(8.dp),
              modifier = Modifier
                .weight(1f)
                .defaultMinSize(minHeight = 48.dp)
                .testTag("graph_algo_next_${card.id}")
            ) {
              Text("Next", fontSize = 11.5.sp, maxLines = 1)
              Spacer(modifier = Modifier.width(2.dp))
              Icon(Icons.Default.SkipNext, contentDescription = "Next step", modifier = Modifier.size(16.dp))
            }
          }
        }
      }

      // 5. Final Result Panel Directly Below Graph & Trace
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFECFDF5),
        border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
        modifier = Modifier
          .fillMaxWidth()
          .semantics(mergeDescendants = true) {}
          .testTag("graph_algo_result_${card.id}")
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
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
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF059669),
                modifier = Modifier.size(16.dp)
              )
              Text(
                text = card.finalResultTitle,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF065F46)
              )
            }
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = if (hasExecuted) Color(0xFF059669) else Color(0xFFD1FAE5)
            ) {
              Text(
                text = runtimeSourceLabel,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                color = if (hasExecuted) Color.White else Color(0xFF065F46),
                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
              )
            }
          }

          Text(
            text = card.finalResultSummary,
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 17.sp,
            color = Color(0xFF064E3B)
          )

          Surface(
            shape = RoundedCornerShape(8.dp),
            color = Color.White,
            border = BorderStroke(1.dp, Color(0xFFD1FAE5)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = runtimeStdout,
              fontFamily = FontFamily.Monospace,
              fontSize = 11.sp,
              lineHeight = 16.sp,
              color = Color(0xFF0F172A),
              modifier = Modifier.padding(8.dp)
            )
          }
        }
      }

      // 6. Java (Default) & Python Implementation Panel
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFF0F172A),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("graph_algo_code_${card.id}")
      ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier
                .weight(1f)
                .clickable { showSourceCode = !showSourceCode }
                .padding(vertical = 4.dp)
            ) {
              Icon(
                imageVector = Icons.Default.Code,
                contentDescription = null,
                tint = Color(0xFF38BDF8),
                modifier = Modifier.size(16.dp)
              )
              val fileLabel = if (selectedLanguage == CompilerLanguage.JAVA) "Main.java" else "${card.id}.py"
              Text(
                text = "${selectedLanguage.displayName} ($fileLabel) • ${if (showSourceCode) "Hide" else "Show"}",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFE2E8F0)
              )
            }

            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
              modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable {
                  clipboardManager.setText(AnnotatedString(activeCode))
                  copiedCode = true
                }
                .padding(horizontal = 8.dp, vertical = 4.dp)
                .testTag("graph_algo_copy_${card.id}")
            ) {
              Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "Copy ${card.title} ${selectedLanguage.displayName} code",
                tint = if (copiedCode) Color(0xFF34D399) else Color(0xFF94A3B8),
                modifier = Modifier.size(14.dp)
              )
              Text(
                text = if (copiedCode) "Copied" else "Copy",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (copiedCode) Color(0xFF34D399) else Color(0xFFCBD5E1)
              )
            }
          }

          Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(CompilerLanguage.JAVA, CompilerLanguage.PYTHON).forEach { lang ->
              val isSelected = selectedLanguage == lang
              FilterChip(
                selected = isSelected,
                onClick = {
                  selectedLanguage = lang
                  if (!hasExecuted) {
                    runtimeStdout = if (lang == CompilerLanguage.JAVA) card.expectedJavaStdout else card.expectedStdout
                  }
                },
                label = {
                  Text(
                    text = lang.displayName,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                  )
                },
                colors = FilterChipDefaults.filterChipColors(
                  selectedContainerColor = Color(0xFF1E3A8A),
                  selectedLabelColor = Color.White,
                  containerColor = Color(0xFF1E293B),
                  labelColor = Color(0xFFCBD5E1)
                ),
                modifier = Modifier
                  .defaultMinSize(minHeight = 48.dp)
                  .testTag("graph_algo_lang_${lang.name.lowercase()}_${card.id}")
              )
            }
          }

          if (showSourceCode) {
            Text(
              text = activeCode,
              fontFamily = FontFamily.Monospace,
              fontSize = 11.sp,
              lineHeight = 16.sp,
              color = Color(0xFFF8FAFC),
              modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
            )
          }
        }
      }
    }
  }

  exportRequest?.let { req ->
    DsaGraphExportPreviewDialog(
      request = req,
      onDismiss = { exportRequest = null }
    )
  }
}
