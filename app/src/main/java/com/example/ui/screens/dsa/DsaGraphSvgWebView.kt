package com.example.ui.screens.dsa

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.dsa.DsaLabAlgoStep
import com.example.data.dsa.DsaLabGraphAlgorithmCard
import com.example.data.dsa.DsaLabGraphEdge
import com.example.data.dsa.DsaLabGraphNode
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private val LabCanvasBg = Color(0xFFFFFFFF)
private val LabDotColor = Color(0xFFE2E8F0)
private val LabNodeText = Color(0xFF0F172A)
private val LabDefaultEdgeColor = Color(0xFF94A3B8)
private val LabSelectedColor = Color(0xFF059669)
private val LabSelectedTint = Color(0xFFECFDF5)
private val LabSelectedText = Color(0xFF065F46)
private val LabCandidateColor = Color(0xFFD97706)
private val LabCandidateTint = Color(0xFFFFFBEB)
private val LabCandidateText = Color(0xFFB45309)
private val LabRejectedColor = Color(0xFFE11D48)
private val LabRejectedTint = Color(0xFFFFF1F2)
private val LabRejectedText = Color(0xFFBE123C)
private val LabActiveNodeBorder = Color(0xFF2563EB)
private val LabActiveNodeTint = Color(0xFFDBEAFE)
private val LabDefaultNodeBorder = Color(0xFF475569)
private val LabDefaultPillBorder = Color(0xFFCBD5E1)
private val LabLegendText = Color(0xFF475569)

/**
 * Pure native Jetpack Compose vector graph renderer.
 * Draws nodes, weighted edges, arrowheads, and step highlights directly in Compose
 * on frame 1 — zero WebView, zero iframes, and responsive on mobile & desktop.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DsaGraphSvgWebView(
  card: DsaLabGraphAlgorithmCard,
  stepIndex: Int,
  modifier: Modifier = Modifier
) {
  val clampedStep = stepIndex.coerceIn(0, (card.steps.size - 1).coerceAtLeast(0))
  val step = card.steps.getOrElse(clampedStep) { card.steps.first() }
  val textMeasurer = rememberTextMeasurer()

  val infiniteTransition = rememberInfiniteTransition(label = "node_pulse_${card.id}")
  val pulseFraction by infiniteTransition.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(
      animation = tween(durationMillis = 1200),
      repeatMode = RepeatMode.Reverse
    ),
    label = "pulse_fraction_${card.id}"
  )

  val nodeCountDesc = "${card.nodes.size} nodes and ${card.edges.size} weighted edges"
  Column(
    modifier = modifier
      .background(LabCanvasBg)
      .testTag("graph_algo_visual_${card.id}")
      .semantics {
        contentDescription = "${card.title} interactive graph diagram with $nodeCountDesc"
      }
  ) {
    Box(
      modifier = Modifier
        .fillMaxWidth()
        .weight(1f)
        .clipToBounds()
    ) {
      Canvas(
        modifier = Modifier
          .fillMaxSize()
          .testTag("graph_algo_canvas_${card.id}")
      ) {
        val w = size.width
        val h = size.height
        if (w <= 0f || h <= 0f) return@Canvas

        drawDotGrid()

        val padX = (w * 0.04f).coerceIn(10.dp.toPx(), 24.dp.toPx())
        val padTop = (h * 0.08f).coerceIn(14.dp.toPx(), 24.dp.toPx())
        val padBottom = (h * 0.08f).coerceIn(14.dp.toPx(), 24.dp.toPx())
        val usableW = (w - 2f * padX).coerceAtLeast(1f)
        val usableH = (h - padTop - padBottom).coerceAtLeast(1f)

        val nodeRadius = (min(w, h) * 0.095f).coerceIn(15.dp.toPx(), 23.dp.toPx())
        val nodeCenters = HashMap<String, Offset>(card.nodes.size)
        for (node in card.nodes) {
          val cx = padX + (node.xPct / 100f) * usableW
          val cy = padTop + (node.yPct / 100f) * usableH
          nodeCenters[node.id] = Offset(cx, cy)
        }

        // 1. Draw weighted edges (candidate / selected / rejected / default)
        for (edge in card.edges) {
          val fromCenter = nodeCenters[edge.from] ?: continue
          val toCenter = nodeCenters[edge.to] ?: continue
          drawLabEdge(
            edge = edge,
            fromCenter = fromCenter,
            toCenter = toCenter,
            nodeRadius = nodeRadius,
            step = step,
            canvasWidth = w,
            canvasHeight = h,
            textMeasurer = textMeasurer
          )
        }

        // 2. Draw circular vertex nodes + active halos + distance/order badges
        for (node in card.nodes) {
          val center = nodeCenters[node.id] ?: continue
          drawLabNode(
            node = node,
            center = center,
            nodeRadius = nodeRadius,
            step = step,
            pulseFraction = pulseFraction,
            canvasWidth = w,
            canvasHeight = h,
            textMeasurer = textMeasurer
          )
        }
      }
    }

    HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

    FlowRow(
      modifier = Modifier
        .fillMaxWidth()
        .background(Color(0xFFFAFAFA))
        .padding(horizontal = 10.dp, vertical = 6.dp)
        .testTag("graph_algo_legend_${card.id}"),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      LegendDotItem(color = LabActiveNodeBorder, label = "Active")
      LegendLineItem(color = LabSelectedColor, label = "Selected / Path")
      LegendLineItem(color = LabCandidateColor, label = "Current Step")
      LegendDashedItem(color = LabRejectedColor, label = "Skipped")
    }
  }
}

@Composable
private fun LegendDotItem(color: Color, label: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    Box(
      modifier = Modifier
        .size(9.dp)
        .clip(CircleShape)
        .background(color)
    )
    Text(
      text = label,
      fontSize = 10.5.sp,
      fontWeight = FontWeight.SemiBold,
      color = LabLegendText
    )
  }
}

@Composable
private fun LegendLineItem(color: Color, label: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    Box(
      modifier = Modifier
        .width(14.dp)
        .height(3.5.dp)
        .background(color)
    )
    Text(
      text = label,
      fontSize = 10.5.sp,
      fontWeight = FontWeight.SemiBold,
      color = LabLegendText
    )
  }
}

@Composable
private fun LegendDashedItem(color: Color, label: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(4.dp)
  ) {
    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
      Box(
        modifier = Modifier
          .width(6.dp)
          .height(2.5.dp)
          .background(color)
      )
      Box(
        modifier = Modifier
          .width(6.dp)
          .height(2.5.dp)
          .background(color)
      )
    }
    Text(
      text = label,
      fontSize = 10.5.sp,
      fontWeight = FontWeight.SemiBold,
      color = LabLegendText
    )
  }
}

private fun DrawScope.drawDotGrid() {
  val step = 18.dp.toPx()
  val dotRadius = 1.dp.toPx()
  var x = step
  while (x < size.width) {
    var y = step
    while (y < size.height) {
      drawCircle(color = LabDotColor, radius = dotRadius, center = Offset(x, y))
      y += step
    }
    x += step
  }
}

private fun DrawScope.drawLabEdge(
  edge: DsaLabGraphEdge,
  fromCenter: Offset,
  toCenter: Offset,
  nodeRadius: Float,
  step: DsaLabAlgoStep,
  canvasWidth: Float,
  canvasHeight: Float,
  textMeasurer: TextMeasurer
) {
  val dx = toCenter.x - fromCenter.x
  val dy = toCenter.y - fromCenter.y
  val dist = hypot(dx, dy)
  if (dist < nodeRadius * 1.3f) return

  val nx = dx / dist
  val ny = dy / dist
  val startPad = nodeRadius + 2.dp.toPx()
  val endPad = nodeRadius + if (edge.isDirected) 4.dp.toPx() else 2.dp.toPx()

  val start = Offset(fromCenter.x + nx * startPad, fromCenter.y + ny * startPad)
  val end = Offset(toCenter.x - nx * endPad, toCenter.y - ny * endPad)

  val isCandidate = step.candidateEdgeId == edge.id
  val isSelected = step.selectedEdgeIds.contains(edge.id)
  val isRejected = step.rejectedEdgeIds.contains(edge.id)

  val edgeColor: Color
  val strokeWidth: Float
  val pillFill: Color
  val pillBorder: Color
  val pillText: Color
  val dashEffect: PathEffect?

  when {
    isCandidate -> {
      edgeColor = LabCandidateColor
      strokeWidth = 4.2.dp.toPx()
      pillFill = LabCandidateTint
      pillBorder = LabCandidateColor
      pillText = LabCandidateText
      dashEffect = null
    }
    isSelected -> {
      edgeColor = LabSelectedColor
      strokeWidth = 3.8.dp.toPx()
      pillFill = LabSelectedTint
      pillBorder = LabSelectedColor
      pillText = LabSelectedText
      dashEffect = null
    }
    isRejected -> {
      edgeColor = LabRejectedColor
      strokeWidth = 2.2.dp.toPx()
      pillFill = LabRejectedTint
      pillBorder = Color(0xFFFB7185)
      pillText = LabRejectedText
      dashEffect = PathEffect.dashPathEffect(floatArrayOf(11f, 8f), 0f)
    }
    else -> {
      edgeColor = LabDefaultEdgeColor
      strokeWidth = 2.2.dp.toPx()
      pillFill = Color.White
      pillBorder = LabDefaultPillBorder
      pillText = LabNodeText
      dashEffect = null
    }
  }

  // Soft glow halo behind active candidate / selected edges
  if (isCandidate || isSelected) {
    drawLine(
      color = edgeColor.copy(alpha = 0.22f),
      start = start,
      end = end,
      strokeWidth = strokeWidth + 4.dp.toPx(),
      cap = StrokeCap.Round
    )
  }

  drawLine(
    color = edgeColor,
    start = start,
    end = end,
    strokeWidth = strokeWidth,
    cap = StrokeCap.Round,
    pathEffect = dashEffect
  )

  if (edge.isDirected) {
    val angle = atan2(end.y - start.y, end.x - start.x)
    val arrowLen = 9.5.dp.toPx()
    val arrowAngle = 0.44f
    val left = Offset(
      x = end.x - arrowLen * cos(angle - arrowAngle),
      y = end.y - arrowLen * sin(angle - arrowAngle)
    )
    val right = Offset(
      x = end.x - arrowLen * cos(angle + arrowAngle),
      y = end.y - arrowLen * sin(angle + arrowAngle)
    )
    val arrowPath = Path().apply {
      moveTo(end.x, end.y)
      lineTo(left.x, left.y)
      lineTo(right.x, right.y)
      close()
    }
    drawPath(path = arrowPath, color = edgeColor)
  }

  // Edge weight pill centered along segment with crisp perpendicular offset
  val perpOffset = 9.dp.toPx()
  val rawLabelX = (fromCenter.x + toCenter.x) / 2f + (-ny * perpOffset)
  val rawLabelY = (fromCenter.y + toCenter.y) / 2f + (nx * perpOffset)

  val measuredWeight = textMeasurer.measure(
    text = edge.weight.toString(),
    style = TextStyle(
      fontFamily = FontFamily.SansSerif,
      fontSize = 10.5.sp,
      fontWeight = FontWeight.Bold,
      color = pillText
    ),
    softWrap = false
  )
  val padH = 5.5.dp.toPx()
  val padV = 2.dp.toPx()
  val boxW = (measuredWeight.size.width + padH * 2f).coerceAtLeast(22.dp.toPx())
  val boxH = measuredWeight.size.height + padV * 2f

  val clampedCenterX = rawLabelX.coerceIn(boxW / 2f + 2.dp.toPx(), canvasWidth - boxW / 2f - 2.dp.toPx())
  val clampedCenterY = rawLabelY.coerceIn(boxH / 2f + 2.dp.toPx(), canvasHeight - boxH / 2f - 2.dp.toPx())
  val topLeft = Offset(clampedCenterX - boxW / 2f, clampedCenterY - boxH / 2f)

  drawRoundRect(
    color = pillFill,
    topLeft = topLeft,
    size = Size(boxW, boxH),
    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
  )
  drawRoundRect(
    color = pillBorder,
    topLeft = topLeft,
    size = Size(boxW, boxH),
    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
    style = Stroke(width = 1.2.dp.toPx())
  )
  drawText(
    textLayoutResult = measuredWeight,
    topLeft = Offset(
      x = clampedCenterX - measuredWeight.size.width / 2f,
      y = clampedCenterY - measuredWeight.size.height / 2f
    )
  )
}

private fun DrawScope.drawLabNode(
  node: DsaLabGraphNode,
  center: Offset,
  nodeRadius: Float,
  step: DsaLabAlgoStep,
  pulseFraction: Float,
  canvasWidth: Float,
  canvasHeight: Float,
  textMeasurer: TextMeasurer
) {
  val isActive = step.activeNodes.contains(node.id)
  val isVisited = step.visitedNodes.contains(node.id)

  // Drop shadow for circular node
  drawCircle(
    color = Color(0xFF0F172A).copy(alpha = 0.08f),
    radius = nodeRadius + 1.5.dp.toPx(),
    center = Offset(center.x, center.y + 1.5.dp.toPx())
  )

  // Animated active cobalt halo
  if (isActive) {
    val haloRadius = nodeRadius + (4.dp.toPx() + 4.dp.toPx() * pulseFraction)
    val haloAlpha = 0.28f - 0.14f * pulseFraction
    drawCircle(
      color = LabActiveNodeBorder.copy(alpha = haloAlpha),
      radius = haloRadius,
      center = center
    )
  }

  val fillColor: Color
  val borderColor: Color
  val borderWidth: Float

  when {
    isActive -> {
      fillColor = LabActiveNodeTint
      borderColor = LabActiveNodeBorder
      borderWidth = 3.dp.toPx()
    }
    isVisited -> {
      fillColor = LabSelectedTint
      borderColor = LabSelectedColor
      borderWidth = 2.6.dp.toPx()
    }
    else -> {
      fillColor = Color.White
      borderColor = LabDefaultNodeBorder
      borderWidth = 2.2.dp.toPx()
    }
  }

  drawCircle(color = fillColor, radius = nodeRadius, center = center)
  drawCircle(
    color = borderColor,
    radius = nodeRadius,
    center = center,
    style = Stroke(width = borderWidth)
  )

  val labelFontSp = if (node.label.length <= 2) 13.5.sp else 11.5.sp
  val measuredLabel = textMeasurer.measure(
    text = node.label,
    style = TextStyle(
      fontFamily = FontFamily.SansSerif,
      fontSize = labelFontSp,
      fontWeight = FontWeight.ExtraBold,
      color = LabNodeText
    ),
    softWrap = false
  )
  drawText(
    textLayoutResult = measuredLabel,
    topLeft = Offset(
      x = center.x - measuredLabel.size.width / 2f,
      y = center.y - measuredLabel.size.height / 2f
    )
  )

  val badgeText = step.nodeBadges[node.id]
  if (!badgeText.isNullOrBlank()) {
    val measuredBadge = textMeasurer.measure(
      text = badgeText,
      style = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 9.5.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White
      ),
      softWrap = false
    )
    val padH = 5.dp.toPx()
    val padV = 1.5.dp.toPx()
    val boxW = (measuredBadge.size.width + padH * 2f).coerceAtLeast(24.dp.toPx())
    val boxH = measuredBadge.size.height + padV * 2f

    val placeBelow = node.yPct < 30f
    val rawBadgeCenterY = if (placeBelow) {
      center.y + nodeRadius + boxH / 2f + 4.dp.toPx()
    } else {
      center.y - nodeRadius - boxH / 2f - 4.dp.toPx()
    }
    val clampedBadgeX = center.x.coerceIn(boxW / 2f + 2.dp.toPx(), canvasWidth - boxW / 2f - 2.dp.toPx())
    val clampedBadgeY = rawBadgeCenterY.coerceIn(boxH / 2f + 2.dp.toPx(), canvasHeight - boxH / 2f - 2.dp.toPx())
    val badgeTopLeft = Offset(clampedBadgeX - boxW / 2f, clampedBadgeY - boxH / 2f)

    drawRoundRect(
      color = LabNodeText,
      topLeft = badgeTopLeft,
      size = Size(boxW, boxH),
      cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx())
    )
    drawRoundRect(
      color = Color.White,
      topLeft = badgeTopLeft,
      size = Size(boxW, boxH),
      cornerRadius = CornerRadius(5.dp.toPx(), 5.dp.toPx()),
      style = Stroke(width = 1.dp.toPx())
    )
    drawText(
      textLayoutResult = measuredBadge,
      topLeft = Offset(
        x = clampedBadgeX - measuredBadge.size.width / 2f,
        y = clampedBadgeY - measuredBadge.size.height / 2f
      )
    )
  }
}

/**
 * Generates clean standalone offline SVG markup for a graph card step (used for SVG inspection/tests).
 */
internal fun buildGraphAlgorithmSvgHtml(
  card: DsaLabGraphAlgorithmCard,
  initialStepIndex: Int = 0
): String {
  val width = 640.0
  val height = 340.0
  val nodeRadius = 24.0
  val step = card.steps.getOrElse(initialStepIndex) { card.steps.first() }
  val nodeById = card.nodes.associateBy { it.id }

  val edgesSvg = buildString {
    card.edges.forEach { edge ->
      val u = nodeById[edge.from] ?: return@forEach
      val v = nodeById[edge.to] ?: return@forEach
      val coords = computeEdgeGeometry(u, v, width, height, nodeRadius, edge.isDirected)
      val edgeClass = resolveEdgeCssClass(edge.id, step)
      val markerAttr = if (edge.isDirected) {
        val markerId = when (edgeClass) {
          "edge-candidate" -> "arrow-candidate"
          "edge-selected" -> "arrow-selected"
          "edge-rejected" -> "arrow-rejected"
          else -> "arrow-default"
        }
        " marker-end=\"url(#$markerId)\""
      } else {
        ""
      }

      append(
        """
        <g class="edge-group $edgeClass" id="edge-group-${escapeHtmlAttr(edge.id)}" data-directed="${edge.isDirected}">
          <line id="edge-line-${escapeHtmlAttr(edge.id)}" x1="${coords.x1}" y1="${coords.y1}" x2="${coords.x2}" y2="${coords.y2}"$markerAttr />
          <rect class="weight-pill" x="${coords.labelX - 15}" y="${coords.labelY - 11}" width="30" height="22" rx="7" />
          <text class="weight-text" x="${coords.labelX}" y="${coords.labelY + 4}">${edge.weight}</text>
        </g>
        """.trimIndent()
      )
      append('\n')
    }
  }

  val nodesSvg = buildString {
    card.nodes.forEach { node ->
      val cx = ((node.xPct / 100.0) * width).roundToInt()
      val cy = ((node.yPct / 100.0) * height).roundToInt()
      val nodeClass = resolveNodeCssClass(node.id, step)
      val badgeText = step.nodeBadges[node.id].orEmpty()
      val badgeVisible = if (badgeText.isNotEmpty()) "1" else "0"
      val badgeY = if (node.yPct < 30f) cy + 40 else cy - 34

      append(
        """
        <g class="node-group $nodeClass" id="node-group-${escapeHtmlAttr(node.id)}">
          <circle class="node-halo" cx="$cx" cy="$cy" r="30" />
          <circle class="node-circle" cx="$cx" cy="$cy" r="${nodeRadius.roundToInt()}" />
          <text class="node-label" x="$cx" y="${cy + 5}">${escapeHtmlText(node.label)}</text>
          <g id="node-badge-${escapeHtmlAttr(node.id)}" opacity="$badgeVisible">
            <rect class="badge-pill" x="${cx - 22}" y="${badgeY - 11}" width="44" height="19" rx="6" />
            <text class="badge-text" id="node-badge-text-${escapeHtmlAttr(node.id)}" x="$cx" y="${badgeY + 2}">${escapeHtmlText(badgeText)}</text>
          </g>
        </g>
        """.trimIndent()
      )
      append('\n')
    }
  }

  val stepsJson = buildStepsJson(card.steps)
  val edgeIdsJson = card.edges.joinToString(prefix = "[", postfix = "]") {
    """{"id":"${escapeJs(it.id)}","directed":${it.isDirected}}"""
  }
  val nodeIdsJson = card.nodes.joinToString(prefix = "[", postfix = "]") {
    """"${escapeJs(it.id)}""""
  }

  return """
<!DOCTYPE html>
<html lang="en">
<head>
  <meta charset="UTF-8" />
  <meta name="viewport" content="width=device-width, initial-scale=1.0, maximum-scale=1.0, user-scalable=no" />
  <style>
    * { box-sizing: border-box; margin: 0; padding: 0; }
    html, body { width: 100%; height: 100%; background: #FFFFFF; overflow: hidden; }
    svg { width: 100%; height: 100%; display: block; }
    @keyframes haloPulse {
      0% { opacity: 0.9; transform: scale(0.96); }
      50% { opacity: 0.45; transform: scale(1.06); }
      100% { opacity: 0.9; transform: scale(0.96); }
    }
  </style>
</head>
<body>
  <div class="canvas-wrap">
    <svg viewBox="0 0 640 340" preserveAspectRatio="xMidYMid meet" role="img" aria-label="${escapeHtmlAttr(card.title)} Graph">
      <defs>
        <pattern id="dotGrid" width="24" height="24" patternUnits="userSpaceOnUse">
          <circle cx="2" cy="2" r="1.1" fill="#E2E8F0" />
        </pattern>
        <marker id="arrow-default" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="6.5" markerHeight="6.5" orient="auto-start-reverse">
          <path d="M 0 1.5 L 10 5 L 0 8.5 z" fill="#94A3B8" />
        </marker>
        <marker id="arrow-selected" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="6.5" markerHeight="6.5" orient="auto-start-reverse">
          <path d="M 0 1.5 L 10 5 L 0 8.5 z" fill="#059669" />
        </marker>
        <marker id="arrow-candidate" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="6.5" markerHeight="6.5" orient="auto-start-reverse">
          <path d="M 0 1.5 L 10 5 L 0 8.5 z" fill="#D97706" />
        </marker>
        <marker id="arrow-rejected" viewBox="0 0 10 10" refX="9" refY="5" markerWidth="6.5" markerHeight="6.5" orient="auto-start-reverse">
          <path d="M 0 1.5 L 10 5 L 0 8.5 z" fill="#E11D48" />
        </marker>
      </defs>
      <rect x="0" y="0" width="640" height="340" fill="#FFFFFF" />
      <rect x="0" y="0" width="640" height="340" fill="url(#dotGrid)" />
      $edgesSvg
      $nodesSvg
    </svg>
  </div>
  <script>
    (function() {
      var STEPS = $stepsJson;
      var EDGES = $edgeIdsJson;
      var NODES = $nodeIdsJson;
      window.applyGraphStep = function(index) {
        if (!STEPS || STEPS.length === 0) return;
        var idx = Math.max(0, Math.min(index, STEPS.length - 1));
        var st = STEPS[idx];
        EDGES.forEach(function(edge) {
          var grp = document.getElementById("edge-group-" + edge.id);
          if (!grp) return;
          var cls = "edge-default";
          if (st.candidate === edge.id) cls = "edge-candidate";
          else if (st.selected.indexOf(edge.id) !== -1) cls = "edge-selected";
          else if (st.rejected.indexOf(edge.id) !== -1) cls = "edge-rejected";
          grp.setAttribute("class", "edge-group " + cls);
        });
        NODES.forEach(function(nid) {
          var grp = document.getElementById("node-group-" + nid);
          if (grp) {
            var cls = st.active.indexOf(nid) !== -1 ? "node-active"
              : (st.visited.indexOf(nid) !== -1 ? "node-visited" : "node-default");
            grp.setAttribute("class", "node-group " + cls);
          }
        });
      };
      window.applyGraphStep($initialStepIndex);
    })();
  </script>
</body>
</html>
""".trimIndent()
}

private data class EdgeSvgGeometry(
  val x1: Int,
  val y1: Int,
  val x2: Int,
  val y2: Int,
  val labelX: Int,
  val labelY: Int
)

private fun computeEdgeGeometry(
  u: DsaLabGraphNode,
  v: DsaLabGraphNode,
  width: Double,
  height: Double,
  radius: Double,
  isDirected: Boolean
): EdgeSvgGeometry {
  val ux = (u.xPct / 100.0) * width
  val uy = (u.yPct / 100.0) * height
  val vx = (v.xPct / 100.0) * width
  val vy = (v.yPct / 100.0) * height
  val dx = vx - ux
  val dy = vy - uy
  val len = hypot(dx, dy).coerceAtLeast(1.0)
  val nx = dx / len
  val ny = dy / len

  val startPad = radius + 2.0
  val endPad = if (isDirected) radius + 6.0 else radius + 2.0

  val x1 = (ux + nx * startPad).roundToInt()
  val y1 = (uy + ny * startPad).roundToInt()
  val x2 = (vx - nx * endPad).roundToInt()
  val y2 = (vy - ny * endPad).roundToInt()

  val midX = (ux + vx) / 2.0
  val midY = (uy + vy) / 2.0
  val perpX = -ny * 10.0
  val perpY = nx * 10.0

  return EdgeSvgGeometry(
    x1 = x1,
    y1 = y1,
    x2 = x2,
    y2 = y2,
    labelX = (midX + perpX).roundToInt(),
    labelY = (midY + perpY).roundToInt()
  )
}

private fun resolveEdgeCssClass(edgeId: String, step: DsaLabAlgoStep): String = when {
  step.candidateEdgeId == edgeId -> "edge-candidate"
  step.selectedEdgeIds.contains(edgeId) -> "edge-selected"
  step.rejectedEdgeIds.contains(edgeId) -> "edge-rejected"
  else -> "edge-default"
}

private fun resolveNodeCssClass(nodeId: String, step: DsaLabAlgoStep): String = when {
  step.activeNodes.contains(nodeId) -> "node-active"
  step.visitedNodes.contains(nodeId) -> "node-visited"
  else -> "node-default"
}

private fun buildStepsJson(steps: List<DsaLabAlgoStep>): String {
  return steps.joinToString(prefix = "[", postfix = "]") { step ->
    val active = step.activeNodes.joinToString(prefix = "[", postfix = "]") { """"${escapeJs(it)}"""" }
    val visited = step.visitedNodes.joinToString(prefix = "[", postfix = "]") { """"${escapeJs(it)}"""" }
    val selected = step.selectedEdgeIds.joinToString(prefix = "[", postfix = "]") { """"${escapeJs(it)}"""" }
    val rejected = step.rejectedEdgeIds.joinToString(prefix = "[", postfix = "]") { """"${escapeJs(it)}"""" }
    val candidate = step.candidateEdgeId?.let { """"${escapeJs(it)}"""" } ?: "null"
    val badges = step.nodeBadges.entries.joinToString(prefix = "{", postfix = "}") { (k, v) ->
      """"${escapeJs(k)}":"${escapeJs(v)}""""
    }
    """{"active":$active,"visited":$visited,"selected":$selected,"rejected":$rejected,"candidate":$candidate,"badges":$badges}"""
  }
}

private fun escapeJs(value: String): String =
  value.replace("\\", "\\\\").replace("\"", "\\\"").replace("\n", " ")

private fun escapeHtmlText(value: String): String =
  value.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")

private fun escapeHtmlAttr(value: String): String =
  escapeHtmlText(value).replace("\"", "&quot;")
