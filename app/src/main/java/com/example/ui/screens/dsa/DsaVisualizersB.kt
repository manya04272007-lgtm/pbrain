package com.example.ui.screens.dsa

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DsaVisStep
import kotlin.math.ln
import kotlin.math.roundToInt

@Composable
internal fun TreeOrGraphVisualCanvas(
  step: DsaVisStep,
  accent: Color,
  isGraph: Boolean
) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    BoxWithConstraints(
      modifier = Modifier
        .fillMaxWidth()
        .height(210.dp)
    ) {
      val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
      val heightPx = with(LocalDensity.current) { maxHeight.toPx() }
      val nodeById = step.treeNodes.associateBy { it.id }

      Canvas(modifier = Modifier.fillMaxSize()) {
        if (isGraph) {
          step.graphEdges.forEach { edge ->
            val a = nodeById[edge.from]
            val b = nodeById[edge.to]
            if (a != null && b != null) {
              val activeEdge = step.visitedNodeIds.contains(edge.from) && step.visitedNodeIds.contains(edge.to)
              drawLine(
                color = if (activeEdge) accent else Color(0xFFCBD5E1),
                start = Offset(widthPx * a.xFraction, heightPx * a.yFraction),
                end = Offset(widthPx * b.xFraction, heightPx * b.yFraction),
                strokeWidth = if (activeEdge) 4.5f else 3f,
                cap = StrokeCap.Round
              )
            }
          }
        } else {
          step.treeNodes.forEach { node ->
            val parent = node.parentId?.let { nodeById[it] }
            if (parent != null) {
              val lit = (step.visitedNodeIds.contains(node.id) || step.activeNodeId == node.id) &&
                (step.visitedNodeIds.contains(parent.id) || step.activeNodeId == parent.id)
              drawLine(
                color = if (lit) accent else Color(0xFFCBD5E1),
                start = Offset(widthPx * parent.xFraction, heightPx * parent.yFraction),
                end = Offset(widthPx * node.xFraction, heightPx * node.yFraction),
                strokeWidth = if (lit) 4.5f else 3f,
                cap = StrokeCap.Round
              )
            }
          }
        }
      }

      val nodeRadiusPx = with(LocalDensity.current) { 20.dp.toPx() }
      step.treeNodes.forEach { node ->
        val isActive = step.activeNodeId == node.id
        val isVisited = step.visitedNodeIds.contains(node.id)
        val bg by animateColorAsState(
          targetValue = when {
            isActive -> accent
            isVisited -> Color(0xFF059669)
            else -> Color.White
          },
          label = "node_${node.id}"
        )
        Surface(
          shape = CircleShape,
          color = bg,
          border = BorderStroke(2.dp, if (bg == Color.White) accent else bg),
          modifier = Modifier
            .offset {
              IntOffset(
                x = (widthPx * node.xFraction - nodeRadiusPx).roundToInt(),
                y = (heightPx * node.yFraction - nodeRadiusPx).roundToInt()
              )
            }
            .size(40.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Text(
              text = node.label,
              fontSize = if (node.label.length > 3) 10.sp else 12.5.sp,
              fontWeight = FontWeight.ExtraBold,
              color = if (bg == Color.White) Color(0xFF0F172A) else Color.White,
              textAlign = TextAlign.Center
            )
          }
        }
      }
    }

    if (step.auxSequenceItems.isNotEmpty() || step.auxSequenceLabel.isNotBlank()) {
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = Color.White,
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
          Text(
            text = step.auxSequenceLabel.ifBlank { "Traversal" },
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = accent
          )
          Text(
            text = if (step.auxSequenceItems.isEmpty()) "(waiting to visit first node)" else step.auxSequenceItems.joinToString("  |  "),
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = Color(0xFF0F172A)
          )
        }
      }
    }
  }
}

@Composable
internal fun HashTableVisualCanvas(step: DsaVisStep, accent: Color) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    if (step.hashFormulaText.isNotBlank()) {
      Surface(shape = RoundedCornerShape(8.dp), color = accent.copy(alpha = 0.12f)) {
        Text(
          text = step.hashFormulaText,
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold,
          fontSize = 12.5.sp,
          color = accent,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
      }
    }
    step.hashBuckets.forEachIndexed { idx, chain ->
      val active = step.activeBucketIndex == idx
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (active) accent else Color.White,
          border = BorderStroke(1.dp, if (active) accent else Color(0xFFCBD5E1)),
          modifier = Modifier.width(74.dp)
        ) {
          Text(
            text = "Bucket $idx",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = if (active) Color.White else Color(0xFF334155),
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(vertical = 8.dp)
          )
        }
        Text("->", color = accent, fontWeight = FontWeight.Bold)
        if (chain.isEmpty()) {
          Text("empty", fontSize = 12.sp, fontFamily = FontFamily.Monospace, color = Color(0xFF94A3B8))
        } else {
          Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            chain.forEach { key ->
              Surface(
                shape = RoundedCornerShape(8.dp),
                color = if (active) Color(0xFF059669) else Color(0xFFEFF6FF),
                border = BorderStroke(1.dp, if (active) Color(0xFF059669) else Color(0xFFBFDBFE))
              ) {
                Text(
                  text = key,
                  fontFamily = FontFamily.Monospace,
                  fontWeight = FontWeight.Bold,
                  fontSize = 12.5.sp,
                  color = if (active) Color.White else Color(0xFF1E3A8A),
                  modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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
internal fun SortingBarsVisualCanvas(step: DsaVisStep, accent: Color) {
  val nums = step.elements.map { it.toIntOrNull() ?: 10 }
  val maxVal = (nums.maxOrNull() ?: 50).coerceAtLeast(1)

  Row(
    modifier = Modifier
      .fillMaxWidth()
      .height(170.dp),
    horizontalArrangement = Arrangement.spacedBy(8.dp),
    verticalAlignment = Alignment.Bottom
  ) {
    nums.forEachIndexed { idx, v ->
      val barFraction by animateFloatAsState(
        targetValue = (v.toFloat() / maxVal.toFloat()).coerceIn(0.18f, 1f),
        label = "bar_h_$idx"
      )
      val barColor by animateColorAsState(
        targetValue = when {
          step.sortedOrFoundIndices.contains(idx) -> Color(0xFF059669)
          step.compareIndices.contains(idx) -> Color(0xFFD97706)
          step.activeIndices.contains(idx) -> accent
          else -> Color(0xFF3B82F6)
        },
        label = "bar_c_$idx"
      )
      Column(
        modifier = Modifier.weight(1f),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Bottom
      ) {
        Text(
          text = step.pointerLabels[idx] ?: "",
          fontSize = 9.5.sp,
          fontWeight = FontWeight.ExtraBold,
          color = accent
        )
        Text(
          text = v.toString(),
          fontFamily = FontFamily.Monospace,
          fontWeight = FontWeight.Bold,
          fontSize = 12.sp,
          color = Color(0xFF0F172A)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Box(
          modifier = Modifier
            .fillMaxWidth()
            .height((112f * barFraction).dp)
            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
            .background(barColor)
        )
      }
    }
  }
}

@Composable
internal fun RecursionVisualCanvas(step: DsaVisStep, accent: Color) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    if (step.treeNodes.isNotEmpty()) {
      TreeOrGraphVisualCanvas(step, accent, isGraph = false)
    }
    if (step.callStackFrames.isNotEmpty()) {
      Text(
        text = "Call Stack Frames (Active)",
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF475569)
      )
      step.callStackFrames.forEachIndexed { idx, frame ->
        val isTopFrame = idx == step.callStackFrames.lastIndex
        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (isTopFrame) accent else Color.White,
          border = BorderStroke(1.dp, if (isTopFrame) accent else Color(0xFFCBD5E1)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = frame,
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = if (isTopFrame) Color.White else Color(0xFF0F172A),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
          )
        }
      }
    }
  }
}

@Composable
internal fun DynamicProgrammingVisualCanvas(step: DsaVisStep, accent: Color) {
  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    if (step.treeNodes.isNotEmpty()) {
      TreeOrGraphVisualCanvas(step, accent, isGraph = false)
    }
    if (step.dpTableValues.isNotEmpty()) {
      Text(
        text = "DP Table (Memoization / Tabulation)",
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF475569)
      )
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        step.dpTableValues.forEachIndexed { idx, valText ->
          val bg = when {
            step.activeIndices.contains(idx) -> accent
            step.dpSourceIndices.contains(idx) -> Color(0xFFD97706)
            step.sortedOrFoundIndices.contains(idx) -> Color(0xFF059669)
            else -> Color.White
          }
          val fg = if (bg == Color.White) Color(0xFF0F172A) else Color.White
          Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(3.dp)) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = bg,
              border = BorderStroke(1.5.dp, if (bg == Color.White) Color(0xFFCBD5E1) else bg),
              modifier = Modifier.size(48.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Text(valText, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.ExtraBold, fontSize = 14.sp, color = fg)
              }
            }
            Text("dp[$idx]", fontSize = 10.sp, fontFamily = FontFamily.Monospace, color = Color(0xFF64748B))
          }
        }
      }
    }
  }
}

@Composable
internal fun TimeComplexityVisualCanvas(step: DsaVisStep, accent: Color) {
  val n = step.complexityN.coerceAtLeast(4)
  val seriesColors = listOf(
    "O(1)" to Color(0xFF059669),
    "O(log N)" to Color(0xFF0284C7),
    "O(N)" to Color(0xFF4F46E5),
    "O(N log N)" to Color(0xFFD97706),
    "O(N^2)" to Color(0xFFE11D48)
  )

  Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    Canvas(
      modifier = Modifier
        .fillMaxWidth()
        .height(155.dp)
    ) {
      val pad = 16f
      val w = size.width - pad * 2
      val h = size.height - pad * 2
      drawLine(Color(0xFFCBD5E1), Offset(pad, size.height - pad), Offset(size.width - pad, size.height - pad), 2.5f)
      drawLine(Color(0xFFCBD5E1), Offset(pad, size.height - pad), Offset(pad, pad), 2.5f)

      val maxY = (n * n).toFloat().coerceAtLeast(16f)
      val fnList: List<Pair<Color, (Float) -> Float>> = listOf(
        Color(0xFF059669) to { _ -> 1f },
        Color(0xFF0284C7) to { x -> (ln(x.coerceAtLeast(2f).toDouble()) / ln(2.0)).toFloat() },
        Color(0xFF4F46E5) to { x -> x },
        Color(0xFFD97706) to { x -> x * (ln(x.coerceAtLeast(2f).toDouble()) / ln(2.0)).toFloat() },
        Color(0xFFE11D48) to { x -> x * x }
      )
      fnList.forEach { (color, fn) ->
        val path = Path()
        val samples = 24
        for (i in 0..samples) {
          val frac = i / samples.toFloat()
          val curN = 1f + frac * (n - 1f)
          val px = pad + frac * w
          val py = size.height - pad - (fn(curN) / maxY).coerceIn(0f, 1f) * h
          if (i == 0) path.moveTo(px, py) else path.lineTo(px, py)
        }
        drawPath(path, color = color, style = Stroke(width = 4f, cap = StrokeCap.Round))
      }
    }

    seriesColors.forEach { (label, color) ->
      val ops = step.complexitySeries[label] ?: 0
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(color))
          Text(label, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = Color(0xFF0F172A))
        }
        Text("$ops ops (N=$n)", fontFamily = FontFamily.Monospace, fontSize = 12.sp, color = Color(0xFF475569))
      }
    }
  }
}

@Composable
internal fun SpaceComplexityVisualCanvas(step: DsaVisStep, accent: Color) {
  Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
    if (step.memoryUnitsLabel.isNotBlank()) {
      Surface(shape = RoundedCornerShape(8.dp), color = accent.copy(alpha = 0.12f)) {
        Text(
          text = step.memoryUnitsLabel,
          fontSize = 12.sp,
          fontWeight = FontWeight.Bold,
          color = accent,
          modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
        )
      }
    }
    if (step.elements.isNotEmpty()) {
      Text("Input Array (Input Space)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF475569))
      BoxesAndPointersCanvas(step.copy(sortedOrFoundIndices = emptySet()), Color(0xFF64748B), showIndices = false)
    }
    if (step.secondaryElements.isNotEmpty()) {
      Text("Auxiliary Memory Allocated", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = accent)
      Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        step.secondaryElements.forEach { slot ->
          Surface(
            shape = RoundedCornerShape(8.dp),
            color = accent,
            modifier = Modifier.size(44.dp)
          ) {
            Box(contentAlignment = Alignment.Center) {
              Text(slot, fontSize = 11.5.sp, fontFamily = FontFamily.Monospace, fontWeight = FontWeight.Bold, color = Color.White)
            }
          }
        }
      }
    }
    if (step.callStackFrames.isNotEmpty()) {
      RecursionVisualCanvas(step, accent)
    }
  }
}
