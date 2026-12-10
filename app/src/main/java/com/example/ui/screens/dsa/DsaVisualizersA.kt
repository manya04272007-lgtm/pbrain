package com.example.ui.screens.dsa

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DsaTopicId
import com.example.model.DsaVisSpeed
import com.example.model.DsaVisStep
import com.example.model.DsaVisualizerUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DsaInteractiveVisualizerPanel(
  visualizerState: DsaVisualizerUiState,
  onSelectMode: (String) -> Unit,
  onUpdateInputs: (String?, String?) -> Unit,
  onStart: () -> Unit,
  onPause: () -> Unit,
  onNext: () -> Unit,
  onPrevious: () -> Unit,
  onReset: () -> Unit,
  onSpeedChange: (DsaVisSpeed) -> Unit,
  modifier: Modifier = Modifier
) {
  val step = visualizerState.currentStep
  val accent = visualizerState.topicId.accentColor

  Card(
    modifier = modifier
      .fillMaxWidth()
      .testTag("dsa_visualizer_panel"),
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.5.dp)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      if (visualizerState.modeOptions.size > 1) {
        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          visualizerState.modeOptions.forEach { mode ->
            val selected = mode == visualizerState.selectedMode
            FilterChip(
              selected = selected,
              onClick = { onSelectMode(mode) },
              label = { Text(mode, fontSize = 12.sp, fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium) },
              colors = FilterChipDefaults.filterChipColors(
                selectedContainerColor = accent.copy(alpha = 0.14f),
                selectedLabelColor = accent
              ),
              modifier = Modifier
                .defaultMinSize(minHeight = 48.dp)
                .testTag("dsa_vis_mode_${mode.lowercase().replace(" ", "_").replace("(", "").replace(")", "")}")
            )
          }
        }
      }

      // Interactive Parameter Inputs for relevant topics
      VisualizerParameterInputs(
        visualizerState = visualizerState,
        onUpdateInputs = onUpdateInputs
      )

      // Actual Working Animated Canvas / Diagram Stage
      Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("dsa_visualizer_stage")
      ) {
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
        ) {
          when (visualizerState.topicId) {
            DsaTopicId.ARRAYS -> BoxesAndPointersCanvas(step, accent, showIndices = true)
            DsaTopicId.STRINGS -> StringVisualCanvas(step, accent)
            DsaTopicId.LINKED_LISTS -> LinkedListVisualCanvas(step, accent)
            DsaTopicId.STACK -> StackVisualCanvas(step, accent)
            DsaTopicId.QUEUE -> QueueVisualCanvas(step, accent)
            DsaTopicId.TREES, DsaTopicId.BINARY_SEARCH_TREES -> TreeOrGraphVisualCanvas(step, accent, isGraph = false)
            DsaTopicId.GRAPHS -> TreeOrGraphVisualCanvas(step, accent, isGraph = true)
            DsaTopicId.HASH_TABLES -> HashTableVisualCanvas(step, accent)
            DsaTopicId.SEARCHING_ALGORITHMS -> BoxesAndPointersCanvas(step, accent, showIndices = true)
            DsaTopicId.SORTING_ALGORITHMS -> SortingBarsVisualCanvas(step, accent)
            DsaTopicId.RECURSION -> RecursionVisualCanvas(step, accent)
            DsaTopicId.DYNAMIC_PROGRAMMING -> DynamicProgrammingVisualCanvas(step, accent)
            DsaTopicId.TIME_COMPLEXITY -> TimeComplexityVisualCanvas(step, accent)
            DsaTopicId.SPACE_COMPLEXITY -> SpaceComplexityVisualCanvas(step, accent)
          }
        }
      }

      // Clear Step Narration Box
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.25f)),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("dsa_step_explanation_box")
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
          ) {
            Text(
              text = step.stepTitle,
              fontSize = 13.5.sp,
              fontWeight = FontWeight.ExtraBold,
              color = accent,
              modifier = Modifier.weight(1f)
            )
            Surface(shape = RoundedCornerShape(8.dp), color = Color.White) {
              Text(
                text = "Step ${visualizerState.currentStepIndex + 1} / ${visualizerState.steps.size.coerceAtLeast(1)}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF334155),
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
          }
          Text(
            text = step.explanation,
            fontSize = 12.5.sp,
            lineHeight = 18.sp,
            color = Color(0xFF1E293B),
            modifier = Modifier.testTag("dsa_step_explanation_text")
          )
        }
      }

      // Required Visual Controls: Start, Pause, Next Step, Previous Step, Reset, Speed
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Button(
          onClick = if (visualizerState.isPlaying) onPause else onStart,
          colors = ButtonDefaults.buttonColors(containerColor = accent),
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag(if (visualizerState.isPlaying) "dsa_vis_pause_btn" else "dsa_vis_start_btn")
        ) {
          Icon(
            imageVector = if (visualizerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            contentDescription = if (visualizerState.isPlaying) "Pause" else "Start",
            modifier = Modifier.size(18.dp)
          )
          Spacer(modifier = Modifier.width(4.dp))
          Text(if (visualizerState.isPlaying) "Pause" else "Start", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
        }

        if (!visualizerState.isPlaying) {
          OutlinedButton(
            onClick = onPause,
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_vis_pause_btn")
          ) {
            Icon(Icons.Default.Pause, contentDescription = "Pause", modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text("Pause", fontSize = 12.sp)
          }
        }

        OutlinedButton(
          onClick = onPrevious,
          enabled = visualizerState.currentStepIndex > 0,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("dsa_vis_prev_btn")
        ) {
          Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Previous Step", modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Prev", fontSize = 12.sp)
        }

        OutlinedButton(
          onClick = onNext,
          enabled = visualizerState.currentStepIndex < visualizerState.steps.lastIndex,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("dsa_vis_next_btn")
        ) {
          Text("Next Step", fontSize = 12.sp)
          Spacer(modifier = Modifier.width(4.dp))
          Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Next Step", modifier = Modifier.size(16.dp))
        }

        OutlinedButton(
          onClick = onReset,
          shape = RoundedCornerShape(10.dp),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .testTag("dsa_vis_reset_btn")
        ) {
          Icon(Icons.Default.Refresh, contentDescription = "Reset", modifier = Modifier.size(16.dp))
          Spacer(modifier = Modifier.width(4.dp))
          Text("Reset", fontSize = 12.sp)
        }
      }

      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Text(
          text = "Speed:",
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = Color(0xFF475569),
          modifier = Modifier.align(Alignment.CenterVertically)
        )
        DsaVisSpeed.entries.forEach { speedOption ->
          val selected = visualizerState.speed == speedOption
          FilterChip(
            selected = selected,
            onClick = { onSpeedChange(speedOption) },
            label = { Text(speedOption.label, fontSize = 11.5.sp, fontWeight = FontWeight.Bold) },
            colors = FilterChipDefaults.filterChipColors(
              selectedContainerColor = accent.copy(alpha = 0.14f),
              selectedLabelColor = accent
            ),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_vis_speed_${speedOption.name.lowercase()}")
          )
        }
      }
    }
  }
}

@Composable
private fun VisualizerParameterInputs(
  visualizerState: DsaVisualizerUiState,
  onUpdateInputs: (String?, String?) -> Unit
) {
  when (visualizerState.topicId) {
    DsaTopicId.ARRAYS,
    DsaTopicId.LINKED_LISTS,
    DsaTopicId.STACK,
    DsaTopicId.QUEUE -> {
      val label = when (visualizerState.topicId) {
        DsaTopicId.STACK -> "Value to Push"
        DsaTopicId.QUEUE -> "Value to Enqueue"
        else -> "Value (Insert) / Target (Search)"
      }
      Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
          value = visualizerState.customValueInput,
          onValueChange = { onUpdateInputs(it, null) },
          label = { Text(label, fontSize = 11.sp) },
          singleLine = true,
          textStyle = TextStyle(fontSize = 13.sp, fontFamily = FontFamily.Monospace),
          modifier = Modifier
            .weight(1f)
            .testTag("dsa_vis_value_input")
        )
        if (visualizerState.topicId == DsaTopicId.ARRAYS && visualizerState.selectedMode == "Search") {
          OutlinedTextField(
            value = visualizerState.customTargetInput,
            onValueChange = { onUpdateInputs(null, it) },
            label = { Text("Target", fontSize = 11.sp) },
            singleLine = true,
            textStyle = TextStyle(fontSize = 13.sp, fontFamily = FontFamily.Monospace),
            modifier = Modifier
              .weight(1f)
              .testTag("dsa_vis_target_input")
          )
        }
      }
    }
    DsaTopicId.STRINGS -> {
      OutlinedTextField(
        value = visualizerState.customValueInput,
        onValueChange = { onUpdateInputs(it, null) },
        label = { Text("Sample Word (2-9 chars)", fontSize = 11.sp) },
        singleLine = true,
        textStyle = TextStyle(fontSize = 13.sp, fontFamily = FontFamily.Monospace),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("dsa_vis_value_input")
      )
    }
    DsaTopicId.BINARY_SEARCH_TREES,
    DsaTopicId.HASH_TABLES,
    DsaTopicId.SEARCHING_ALGORITHMS -> {
      OutlinedTextField(
        value = visualizerState.customTargetInput,
        onValueChange = { onUpdateInputs(null, it) },
        label = { Text("Search / Target Value", fontSize = 11.sp) },
        singleLine = true,
        textStyle = TextStyle(fontSize = 13.sp, fontFamily = FontFamily.Monospace),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("dsa_vis_target_input")
      )
    }
    DsaTopicId.TIME_COMPLEXITY,
    DsaTopicId.SPACE_COMPLEXITY -> {
      OutlinedTextField(
        value = visualizerState.customValueInput,
        onValueChange = { onUpdateInputs(it, null) },
        label = { Text("Input Size N (4..64)", fontSize = 11.sp) },
        singleLine = true,
        textStyle = TextStyle(fontSize = 13.sp, fontFamily = FontFamily.Monospace),
        modifier = Modifier
          .fillMaxWidth()
          .testTag("dsa_vis_value_input")
      )
    }
    else -> Unit
  }
}

@Composable
internal fun BoxesAndPointersCanvas(
  step: DsaVisStep,
  accent: Color,
  showIndices: Boolean
) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.CenterVertically
  ) {
    step.elements.forEachIndexed { idx, value ->
      val bg by animateColorAsState(
        targetValue = when {
          step.sortedOrFoundIndices.contains(idx) -> Color(0xFF059669)
          step.activeIndices.contains(idx) -> accent
          step.compareIndices.contains(idx) -> Color(0xFFD97706)
          else -> Color.White
        },
        label = "cell_bg_$idx"
      )
      val fg = if (bg == Color.White) Color(0xFF0F172A) else Color.White
      val pointer = step.pointerLabels[idx]

      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        Text(
          text = pointer ?: " ",
          fontSize = 10.sp,
          fontWeight = FontWeight.ExtraBold,
          color = accent
        )
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = bg,
          border = BorderStroke(1.5.dp, if (bg == Color.White) Color(0xFFCBD5E1) else bg),
          modifier = Modifier.size(width = 48.dp, height = 48.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = value,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.ExtraBold,
              fontSize = 14.sp,
              color = fg
            )
          }
        }
        if (showIndices) {
          Text(
            text = "[$idx]",
            fontSize = 10.5.sp,
            fontFamily = FontFamily.Monospace,
            color = Color(0xFF64748B)
          )
        }
      }
    }
  }
}

@Composable
private fun StringVisualCanvas(step: DsaVisStep, accent: Color) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    BoxesAndPointersCanvas(step, accent, showIndices = true)
    if (step.secondaryElements.isNotEmpty()) {
      Text(
        text = "Compare With:",
        fontSize = 11.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF475569)
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        step.secondaryElements.forEachIndexed { idx, ch ->
          val highlight = when {
            step.sortedOrFoundIndices.contains(idx) -> Color(0xFFD1FAE5)
            step.activeIndices.contains(idx) -> Color(0xFFFEE2E2)
            else -> Color.White
          }
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = highlight,
            border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
            modifier = Modifier.size(44.dp)
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(ch, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = Color(0xFF0F172A))
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LinkedListVisualCanvas(step: DsaVisStep, accent: Color) {
  Row(
    modifier = Modifier
      .fillMaxWidth()
      .horizontalScroll(rememberScrollState()),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(6.dp)
  ) {
    step.elements.forEachIndexed { idx, value ->
      val active = step.activeIndices.contains(idx) || step.sortedOrFoundIndices.contains(idx)
      val nodeBg by animateColorAsState(
        targetValue = if (active) accent else Color.White,
        label = "ll_$idx"
      )
      val textColor = if (active) Color.White else Color(0xFF0F172A)
      Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
          text = step.pointerLabels[idx] ?: " ",
          fontSize = 10.sp,
          fontWeight = FontWeight.ExtraBold,
          color = accent
        )
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = nodeBg,
          border = BorderStroke(1.5.dp, if (active) accent else Color(0xFF94A3B8))
        ) {
          Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
              text = value,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              fontSize = 13.5.sp,
              color = textColor,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
            )
            Box(
              modifier = Modifier
                .width(1.dp)
                .height(34.dp)
                .background(if (active) Color.White.copy(alpha = 0.5f) else Color(0xFFCBD5E1))
            )
            Text(
              text = if (idx == step.elements.lastIndex) "NULL" else "next",
              fontSize = 10.sp,
              fontFamily = FontFamily.Monospace,
              color = if (active) Color.White.copy(alpha = 0.9f) else Color(0xFF64748B),
              modifier = Modifier.padding(horizontal = 6.dp)
            )
          }
        }
      }
      if (idx < step.elements.lastIndex) {
        Text(
          text = "->",
          fontWeight = FontWeight.ExtraBold,
          color = accent,
          modifier = Modifier.padding(top = 14.dp)
        )
      }
    }
  }
}

@Composable
private fun StackVisualCanvas(step: DsaVisStep, accent: Color) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(6.dp)
  ) {
    Text(
      text = "LIFO Stack Container (Top -> Bottom)",
      fontSize = 11.sp,
      fontWeight = FontWeight.Bold,
      color = Color(0xFF475569)
    )
    step.elements.asReversed().forEachIndexed { revIdx, value ->
      val origIdx = step.elements.lastIndex - revIdx
      val isTop = origIdx == step.elements.lastIndex
      val bg by animateColorAsState(
        targetValue = when {
          step.sortedOrFoundIndices.contains(origIdx) -> Color(0xFF059669)
          isTop -> accent
          else -> Color.White
        },
        label = "stack_$origIdx"
      )
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        border = BorderStroke(1.5.dp, if (bg == Color.White) Color(0xFFCBD5E1) else bg),
        modifier = Modifier.fillMaxWidth(0.75f)
      ) {
        Row(
          modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Text(
            text = value,
            fontFamily = FontFamily.Monospace,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 14.sp,
            color = if (bg == Color.White) Color(0xFF0F172A) else Color.White
          )
          Text(
            text = step.pointerLabels[origIdx] ?: "slot[$origIdx]",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = if (bg == Color.White) Color(0xFF64748B) else Color.White.copy(alpha = 0.9f)
          )
        }
      }
    }
  }
}

@Composable
private fun QueueVisualCanvas(step: DsaVisStep, accent: Color) {
  Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
    Text(
      text = "FIFO Queue (Dequeue from FRONT  |  Enqueue at REAR)",
      fontSize = 11.sp,
      fontWeight = FontWeight.Bold,
      color = Color(0xFF475569)
    )
    BoxesAndPointersCanvas(step, accent, showIndices = false)
  }
}
