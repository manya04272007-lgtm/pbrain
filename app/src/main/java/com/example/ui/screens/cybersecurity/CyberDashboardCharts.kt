package com.example.ui.screens.cybersecurity

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.CyberAttackStat
import com.example.model.CyberFirewallPoint
import com.example.model.CyberLoginPoint
import com.example.model.CyberMalwareSlice
import com.example.model.CyberNetworkPoint
import com.example.model.CyberRiskSlice
import com.example.model.CyberThreatMetric
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.min

internal val PBrainPageBg = Color(0xFFF6F8FC)
internal val PBrainCardBg = Color.White
internal val PBrainPlotBg = Color(0xFFF8FAFC)
internal val PBrainTooltipBg = Color(0xFFF1F5F9)
internal val PBrainBorder = Color(0xFFE2E8F0)
internal val PBrainGridLine = Color(0xFFCBD5E1)
internal val PBrainTextPrimary = Color(0xFF0F172A)
internal val PBrainTextSecondary = Color(0xFF475569)
internal val PBrainTextMuted = Color(0xFF64748B)
internal val BlueAccent = Color(0xFF2563EB)
internal val TealAccent = Color(0xFF0F766E)
internal val CyanAccent = Color(0xFF0284C7)
internal val EmeraldAccent = Color(0xFF059669)
internal val AmberAccent = Color(0xFFD97706)
internal val RedRiskAccent = Color(0xFFDC2626)
internal val VioletAccent = Color(0xFF7C3AED)

@Composable
internal fun CyberChartCardShell(
  title: String,
  chartTypeBadge: String,
  yAxisLabel: String,
  xAxisLabel: String,
  cardTag: String,
  tooltipText: String?,
  legendItems: List<Triple<String, Color, Boolean>> = emptyList(),
  onToggleLegend: (Int) -> Unit = {},
  content: @Composable () -> Unit
) {
  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = PBrainCardBg),
    border = BorderStroke(1.dp, PBrainBorder),
    modifier = Modifier
      .fillMaxWidth()
      .testTag(cardTag)
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
      ) {
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.Bold,
          color = PBrainTextPrimary,
          modifier = Modifier.weight(1f)
        )
        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
          Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFDBEAFE)) {
            Text(
              text = chartTypeBadge,
              fontSize = 10.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF1E40AF),
              modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
            )
          }
          Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFFEF3C7)) {
            Text(
              text = "DEMO DATA",
              fontSize = 9.5.sp,
              fontWeight = FontWeight.Bold,
              color = Color(0xFF92400E),
              modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
            )
          }
        }
      }

      Text(
        text = "Y: $yAxisLabel",
        fontSize = 10.5.sp,
        color = PBrainTextMuted,
        fontFamily = FontFamily.Monospace
      )

      content()

      Text(
        text = "X: $xAxisLabel",
        fontSize = 10.5.sp,
        color = PBrainTextMuted,
        fontFamily = FontFamily.Monospace,
        modifier = Modifier.align(Alignment.CenterHorizontally)
      )

      if (legendItems.isNotEmpty()) {
        Row(
          modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState()),
          horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          legendItems.forEachIndexed { idx, (label, color, visible) ->
            Surface(
              shape = RoundedCornerShape(999.dp),
              color = if (visible) color.copy(alpha = 0.12f) else PBrainPlotBg,
              border = BorderStroke(1.dp, if (visible) color.copy(alpha = 0.65f) else PBrainBorder),
              modifier = Modifier
                .defaultMinSize(minHeight = 36.dp)
                .clickable { onToggleLegend(idx) }
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
              ) {
                Box(
                  modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (visible) color else PBrainTextMuted.copy(alpha = 0.4f))
                )
                Text(
                  text = label,
                  fontSize = 11.sp,
                  fontWeight = FontWeight.SemiBold,
                  color = if (visible) PBrainTextPrimary else PBrainTextMuted
                )
              }
            }
          }
        }
      }

      if (!tooltipText.isNullOrBlank()) {
        Surface(
          shape = RoundedCornerShape(10.dp),
          color = PBrainTooltipBg,
          border = BorderStroke(1.dp, PBrainBorder),
          modifier = Modifier.fillMaxWidth()
        ) {
          Text(
            text = tooltipText,
            fontSize = 11.5.sp,
            fontFamily = FontFamily.Monospace,
            color = PBrainTextPrimary,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
          )
        }
      }
    }
  }
}

@Composable
fun NetworkTrafficAreaLineChart(points: List<CyberNetworkPoint>) {
  var showIncoming by remember { mutableStateOf(true) }
  var showOutgoing by remember { mutableStateOf(true) }
  var selectedIdx by remember(points) { mutableIntStateOf((points.lastIndex).coerceAtLeast(0)) }

  val animProgress by animateFloatAsState(targetValue = 1f, animationSpec = tween(420), label = "netAnim")
  val activePoint = points.getOrNull(selectedIdx)
  val totalIn = points.sumOf { it.incomingMb.toInt() }
  val totalOut = points.sumOf { it.outgoingMb.toInt() }

  CyberChartCardShell(
    title = "A. Network Traffic Graph (In: ${totalIn} MB • Out: ${totalOut} MB)",
    chartTypeBadge = "Line + Area",
    yAxisLabel = "Volume (MB)",
    xAxisLabel = "Time Window",
    cardTag = "cyber_chart_network_traffic",
    tooltipText = activePoint?.let {
      "Selected ${it.label}: Incoming ${it.incomingMb.toInt()} MB | Outgoing ${it.outgoingMb.toInt()} MB"
    },
    legendItems = listOf(
      Triple("Incoming Traffic", CyanAccent, showIncoming),
      Triple("Outgoing Traffic", VioletAccent, showOutgoing)
    ),
    onToggleLegend = { idx ->
      if (idx == 0) showIncoming = !showIncoming else showOutgoing = !showOutgoing
    }
  ) {
    val maxVal = points.flatMap { listOf(it.incomingMb, it.outgoingMb) }.maxOrNull()?.coerceAtLeast(10f) ?: 10f
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(190.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(
        modifier = Modifier
          .fillMaxHeight()
          .widthIn(min = 34.dp)
          .padding(end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.End
      ) {
        Text("${maxVal.toInt()}", fontSize = 9.5.sp, color = PBrainTextMuted, fontFamily = FontFamily.Monospace)
        Text("${(maxVal / 2f).toInt()}", fontSize = 9.5.sp, color = PBrainTextMuted, fontFamily = FontFamily.Monospace)
        Text("0", fontSize = 9.5.sp, color = PBrainTextMuted, fontFamily = FontFamily.Monospace)
      }
      Canvas(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .background(PBrainPlotBg, RoundedCornerShape(10.dp))
          .border(1.dp, PBrainBorder, RoundedCornerShape(10.dp))
          .padding(12.dp)
        .pointerInput(points) {
          detectTapGestures { offset ->
            if (points.size > 1) {
              val stepX = size.width.toFloat() / (points.size - 1).coerceAtLeast(1)
              selectedIdx = ((offset.x / stepX).toInt()).coerceIn(0, points.lastIndex)
            }
          }
        }
    ) {
      for (g in 1..3) {
        val y = size.height * (g / 4f)
        drawLine(PBrainGridLine.copy(alpha = 0.65f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
      }
      if (points.isEmpty()) return@Canvas
      val stepX = if (points.size > 1) size.width / (points.size - 1) else size.width

      fun drawSeries(values: List<Float>, strokeColor: Color, fillArea: Boolean) {
        val path = Path()
        val areaPath = Path()
        values.forEachIndexed { idx, v ->
          val x = idx * stepX
          val y = size.height - ((v / maxVal) * animProgress * (size.height - 12f)) - 6f
          if (idx == 0) {
            path.moveTo(x, y)
            areaPath.moveTo(x, size.height)
            areaPath.lineTo(x, y)
          } else {
            path.lineTo(x, y)
            areaPath.lineTo(x, y)
          }
        }
        if (fillArea) {
          areaPath.lineTo((values.size - 1) * stepX, size.height)
          areaPath.close()
          drawPath(areaPath, Brush.verticalGradient(listOf(strokeColor.copy(alpha = 0.28f), Color.Transparent)))
        }
        drawPath(path, color = strokeColor, style = Stroke(width = 4.5f, cap = StrokeCap.Round))
        values.forEachIndexed { idx, v ->
          val x = idx * stepX
          val y = size.height - ((v / maxVal) * animProgress * (size.height - 12f)) - 6f
          if (idx == selectedIdx) {
            drawCircle(color = PBrainTextPrimary, radius = 8f, center = Offset(x, y))
            drawCircle(color = strokeColor, radius = 5.5f, center = Offset(x, y))
          } else {
            drawCircle(color = strokeColor, radius = 4.5f, center = Offset(x, y))
          }
        }
      }

      if (showIncoming) drawSeries(points.map { it.incomingMb }, CyanAccent, fillArea = true)
      if (showOutgoing) drawSeries(points.map { it.outgoingMb }, VioletAccent, fillArea = false)
      val guideX = selectedIdx.coerceIn(0, points.lastIndex) * stepX
      drawLine(PBrainTextMuted.copy(alpha = 0.45f), Offset(guideX, 0f), Offset(guideX, size.height), strokeWidth = 1.5f)
      }
    }
    Row(modifier = Modifier.fillMaxWidth().padding(start = 40.dp), horizontalArrangement = Arrangement.SpaceBetween) {
      points.forEach { pt ->
        Text(pt.label, fontSize = 10.sp, color = PBrainTextMuted, fontFamily = FontFamily.Monospace)
      }
    }
  }
}

@Composable
fun ThreatDetectionBarChart(metrics: List<CyberThreatMetric>) {
  var showTotal by remember { mutableStateOf(true) }
  var showHigh by remember { mutableStateOf(true) }
  var selectedIdx by remember(metrics) { mutableIntStateOf(0) }
  val anim by animateFloatAsState(1f, tween(420), label = "threatAnim")
  val active = metrics.getOrNull(selectedIdx)

  CyberChartCardShell(
    title = "B. Threat Detection Graph (${metrics.sumOf { it.detectedCount }} Alerts)",
    chartTypeBadge = "Comparison Bar",
    yAxisLabel = "Threat Count",
    xAxisLabel = "Threat Category",
    cardTag = "cyber_chart_threat_detection",
    tooltipText = active?.let {
      "${it.category}: ${it.detectedCount} total alerts (${it.highSeverityCount} high/critical • weight ${it.severityWeight})"
    },
    legendItems = listOf(
      Triple("All Detected", BlueAccent, showTotal),
      Triple("High Severity", RedRiskAccent, showHigh)
    ),
    onToggleLegend = { idx -> if (idx == 0) showTotal = !showTotal else showHigh = !showHigh }
  ) {
    val maxVal = metrics.maxOfOrNull { it.detectedCount }?.coerceAtLeast(5) ?: 5
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(190.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(
        modifier = Modifier
          .fillMaxHeight()
          .widthIn(min = 28.dp)
          .padding(end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.End
      ) {
        Text("$maxVal", fontSize = 9.5.sp, color = PBrainTextMuted, fontFamily = FontFamily.Monospace)
        Text("${maxVal / 2}", fontSize = 9.5.sp, color = PBrainTextMuted, fontFamily = FontFamily.Monospace)
        Text("0", fontSize = 9.5.sp, color = PBrainTextMuted, fontFamily = FontFamily.Monospace)
      }
      Canvas(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .background(PBrainPlotBg, RoundedCornerShape(10.dp))
          .border(1.dp, PBrainBorder, RoundedCornerShape(10.dp))
          .padding(12.dp)
          .pointerInput(metrics) {
            detectTapGestures { offset ->
              if (metrics.isNotEmpty()) {
                val groupW = size.width / metrics.size
                selectedIdx = (offset.x / groupW).toInt().coerceIn(0, metrics.lastIndex)
              }
            }
          }
      ) {
        for (g in 1..3) {
          val y = size.height * (g / 4f)
          drawLine(PBrainGridLine.copy(alpha = 0.65f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        }
        if (metrics.isEmpty()) return@Canvas
        val groupW = size.width / metrics.size
        val barW = min(groupW * 0.3f, 28f)
        metrics.forEachIndexed { idx, m ->
          val cx = idx * groupW + groupW / 2f
          if (showTotal) {
            val h = (m.detectedCount.toFloat() / maxVal) * anim * (size.height - 10f)
            drawRoundRect(
              color = if (idx == selectedIdx) CyanAccent else BlueAccent,
              topLeft = Offset(cx - barW - 2f, size.height - h),
              size = Size(barW, h),
              cornerRadius = CornerRadius(6f, 6f)
            )
          }
          if (showHigh) {
            val h2 = (m.highSeverityCount.toFloat() / maxVal) * anim * (size.height - 10f)
            drawRoundRect(
              color = RedRiskAccent,
              topLeft = Offset(cx + 2f, size.height - h2),
              size = Size(barW, h2),
              cornerRadius = CornerRadius(6f, 6f)
            )
          }
        }
      }
    }
    Row(modifier = Modifier.fillMaxWidth().padding(start = 34.dp), horizontalArrangement = Arrangement.SpaceAround) {
      metrics.forEach { m ->
        Text(m.category.take(8), fontSize = 9.5.sp, color = PBrainTextMuted)
      }
    }
  }
}

@Composable
fun AttackStatsBarChart(stats: List<CyberAttackStat>) {
  var selectedIdx by remember(stats) { mutableIntStateOf(0) }
  val anim by animateFloatAsState(1f, tween(420), label = "attackAnim")
  val active = stats.getOrNull(selectedIdx)

  CyberChartCardShell(
    title = "C. Attack Statistics Graph (Simulated Telemetry)",
    chartTypeBadge = "Bar + Trend",
    yAxisLabel = "Simulated Event Category",
    xAxisLabel = "Event Frequency",
    cardTag = "cyber_chart_attack_stats",
    tooltipText = active?.let {
      "${it.eventType}: ${it.frequency} simulated probes (${if (it.trendDeltaPercent >= 0) "+" else ""}${it.trendDeltaPercent}% trend)"
    }
  ) {
    val maxFreq = stats.maxOfOrNull { it.frequency }?.coerceAtLeast(1) ?: 1
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
      stats.forEachIndexed { idx, item ->
        val frac = ((item.frequency.toFloat() / maxFreq) * anim).coerceIn(0f, 1f)
        Column(
          modifier = Modifier
            .fillMaxWidth()
            .clickable { selectedIdx = idx }
        ) {
          Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(item.eventType, fontSize = 11.5.sp, color = PBrainTextPrimary, fontWeight = FontWeight.Medium)
            Text(
              text = "${item.frequency} (${if (item.trendDeltaPercent >= 0) "+" else ""}${item.trendDeltaPercent}%)",
              fontSize = 11.sp,
              fontFamily = FontFamily.Monospace,
              color = if (item.trendDeltaPercent > 0) AmberAccent else EmeraldAccent,
              fontWeight = FontWeight.SemiBold
            )
          }
          Spacer(modifier = Modifier.height(3.dp))
          Box(
            modifier = Modifier
              .fillMaxWidth()
              .height(12.dp)
              .clip(RoundedCornerShape(6.dp))
              .background(PBrainTooltipBg)
              .border(1.dp, PBrainBorder, RoundedCornerShape(6.dp))
          ) {
            Box(
              modifier = Modifier
                .fillMaxWidth(frac)
                .height(12.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (idx == selectedIdx) TealAccent else BlueAccent)
            )
          }
        }
      }
    }
  }
}

@Composable
fun FirewallActivityStackedBarChart(points: List<CyberFirewallPoint>) {
  var showAllowed by remember { mutableStateOf(true) }
  var showBlocked by remember { mutableStateOf(true) }
  var selectedIdx by remember(points) { mutableIntStateOf(points.lastIndex.coerceAtLeast(0)) }
  val anim by animateFloatAsState(1f, tween(420), label = "fwAnim")
  val active = points.getOrNull(selectedIdx)

  CyberChartCardShell(
    title = "D. Firewall Activity Graph (Allowed vs Blocked)",
    chartTypeBadge = "Bar Chart",
    yAxisLabel = "Connections",
    xAxisLabel = "Time Interval",
    cardTag = "cyber_chart_firewall_activity",
    tooltipText = active?.let {
      "${it.label}: Allowed ${it.allowedCount} | Blocked ${it.blockedCount}"
    },
    legendItems = listOf(
      Triple("Allowed Connections", EmeraldAccent, showAllowed),
      Triple("Blocked Connections", RedRiskAccent, showBlocked)
    ),
    onToggleLegend = { idx -> if (idx == 0) showAllowed = !showAllowed else showBlocked = !showBlocked }
  ) {
    val maxConn = points.maxOfOrNull { it.allowedCount + it.blockedCount }?.coerceAtLeast(10) ?: 10
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(185.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(
        modifier = Modifier
          .fillMaxHeight()
          .widthIn(min = 32.dp)
          .padding(end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.End
      ) {
        Text("$maxConn", fontSize = 9.5.sp, color = PBrainTextMuted, fontFamily = FontFamily.Monospace)
        Text("${maxConn / 2}", fontSize = 9.5.sp, color = PBrainTextMuted, fontFamily = FontFamily.Monospace)
        Text("0", fontSize = 9.5.sp, color = PBrainTextMuted, fontFamily = FontFamily.Monospace)
      }
      Canvas(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .background(PBrainPlotBg, RoundedCornerShape(10.dp))
          .border(1.dp, PBrainBorder, RoundedCornerShape(10.dp))
          .padding(12.dp)
          .pointerInput(points) {
            detectTapGestures { offset ->
              if (points.isNotEmpty()) {
                selectedIdx = (offset.x / (size.width / points.size)).toInt().coerceIn(0, points.lastIndex)
              }
            }
          }
      ) {
        for (g in 1..3) {
          val y = size.height * (g / 4f)
          drawLine(PBrainGridLine.copy(alpha = 0.65f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        }
        if (points.isEmpty()) return@Canvas
        val slotW = size.width / points.size
        val barW = min(slotW * 0.45f, 34f)
        points.forEachIndexed { idx, p ->
          val x = idx * slotW + (slotW - barW) / 2f
          val allowedH = if (showAllowed) (p.allowedCount.toFloat() / maxConn) * anim * (size.height - 8f) else 0f
          val blockedH = if (showBlocked) (p.blockedCount.toFloat() / maxConn) * anim * (size.height - 8f) else 0f
          if (allowedH > 0f) {
            drawRoundRect(
              color = EmeraldAccent.copy(alpha = if (idx == selectedIdx) 1f else 0.82f),
              topLeft = Offset(x, size.height - allowedH),
              size = Size(barW, allowedH),
              cornerRadius = CornerRadius(5f, 5f)
            )
          }
          if (blockedH > 0f) {
            drawRoundRect(
              color = RedRiskAccent,
              topLeft = Offset(x, (size.height - allowedH - blockedH).coerceAtLeast(0f)),
              size = Size(barW, blockedH),
              cornerRadius = CornerRadius(5f, 5f)
            )
          }
        }
      }
    }
    Row(modifier = Modifier.fillMaxWidth().padding(start = 38.dp), horizontalArrangement = Arrangement.SpaceBetween) {
      points.forEach { pt ->
        Text(pt.label, fontSize = 10.sp, color = PBrainTextMuted, fontFamily = FontFamily.Monospace)
      }
    }
  }
}

@Composable
fun MalwareDetectionPieChart(slices: List<CyberMalwareSlice>) {
  var selectedIdx by remember(slices) { mutableIntStateOf(0) }
  val anim by animateFloatAsState(1f, tween(450), label = "malAnim")
  val colors = listOf(EmeraldAccent, AmberAccent, RedRiskAccent, VioletAccent)
  val total = slices.sumOf { it.count }.coerceAtLeast(1)
  val active = slices.getOrNull(selectedIdx)

  CyberChartCardShell(
    title = "E. Malware Detection Graph (${slices.sumOf { it.count }} Samples)",
    chartTypeBadge = "Pie Chart",
    yAxisLabel = "Distribution %",
    xAxisLabel = "Classification Verdict",
    cardTag = "cyber_chart_malware_detection",
    tooltipText = active?.let {
      val pct = (it.count * 100f / total).toInt()
      "${it.label}: ${it.count} samples ($pct%)"
    },
    legendItems = slices.mapIndexed { idx, s -> Triple(s.label, colors[idx % colors.size], true) },
    onToggleLegend = { idx -> selectedIdx = idx }
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      Canvas(
        modifier = Modifier
          .size(140.dp)
          .pointerInput(slices) {
            detectTapGestures { offset ->
              val cx = size.width / 2f
              val cy = size.height / 2f
              val dx = offset.x - cx
              val dy = offset.y - cy
              if (hypot(dx, dy) <= size.width / 2f) {
                var deg = Math.toDegrees(atan2(dy.toDouble(), dx.toDouble())).toFloat()
                if (deg < -90f) deg += 360f
                val norm = (deg + 90f + 360f) % 360f
                var acc = 0f
                slices.forEachIndexed { idx, s ->
                  val sweep = (s.count.toFloat() / total) * 360f
                  if (norm in acc..(acc + sweep)) selectedIdx = idx
                  acc += sweep
                }
              }
            }
          }
      ) {
        if (slices.sumOf { it.count } == 0) {
          drawCircle(PBrainBorder, radius = size.minDimension / 2f)
          return@Canvas
        }
        var startAngle = -90f
        slices.forEachIndexed { idx, s ->
          val sweep = (s.count.toFloat() / total) * 360f * anim
          drawArc(
            color = colors[idx % colors.size],
            startAngle = startAngle,
            sweepAngle = sweep,
            useCenter = true,
            topLeft = Offset.Zero,
            size = size
          )
          startAngle += sweep
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(5.dp)) {
        slices.forEachIndexed { idx, s ->
          val pct = if (slices.sumOf { it.count } == 0) 0 else (s.count * 100f / total).toInt()
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { selectedIdx = idx },
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(s.label, fontSize = 11.5.sp, color = PBrainTextPrimary)
            Text(
              "${s.count} ($pct%)",
              fontSize = 11.5.sp,
              fontFamily = FontFamily.Monospace,
              color = colors[idx % colors.size],
              fontWeight = FontWeight.Bold
            )
          }
        }
      }
    }
  }
}

@Composable
fun LoginActivityMultiLineChart(points: List<CyberLoginPoint>) {
  var showSuccess by remember { mutableStateOf(true) }
  var showFailed by remember { mutableStateOf(true) }
  var showSuspicious by remember { mutableStateOf(true) }
  var selectedIdx by remember(points) { mutableIntStateOf(points.lastIndex.coerceAtLeast(0)) }
  val anim by animateFloatAsState(1f, tween(420), label = "loginAnim")
  val active = points.getOrNull(selectedIdx)

  CyberChartCardShell(
    title = "F. Login Activity Graph (Success vs Failed vs Suspicious)",
    chartTypeBadge = "Line Chart",
    yAxisLabel = "Auth Events",
    xAxisLabel = "Time Window",
    cardTag = "cyber_chart_login_activity",
    tooltipText = active?.let {
      "${it.label}: Success ${it.successCount} | Failed ${it.failedCount} | Suspicious ${it.suspiciousCount}"
    },
    legendItems = listOf(
      Triple("Successful", EmeraldAccent, showSuccess),
      Triple("Failed", AmberAccent, showFailed),
      Triple("Suspicious", RedRiskAccent, showSuspicious)
    ),
    onToggleLegend = { idx ->
      when (idx) {
        0 -> showSuccess = !showSuccess
        1 -> showFailed = !showFailed
        else -> showSuspicious = !showSuspicious
      }
    }
  ) {
    val maxVal = points.maxOfOrNull { maxOf(it.successCount, it.failedCount, it.suspiciousCount) }?.coerceAtLeast(5) ?: 5
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .height(190.dp),
      verticalAlignment = Alignment.CenterVertically
    ) {
      Column(
        modifier = Modifier
          .fillMaxHeight()
          .widthIn(min = 32.dp)
          .padding(end = 6.dp, top = 6.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.SpaceBetween,
        horizontalAlignment = Alignment.End
      ) {
        Text("$maxVal", fontSize = 9.5.sp, color = PBrainTextMuted, fontFamily = FontFamily.Monospace)
        Text("${maxVal / 2}", fontSize = 9.5.sp, color = PBrainTextMuted, fontFamily = FontFamily.Monospace)
        Text("0", fontSize = 9.5.sp, color = PBrainTextMuted, fontFamily = FontFamily.Monospace)
      }
      Canvas(
        modifier = Modifier
          .weight(1f)
          .fillMaxHeight()
          .background(PBrainPlotBg, RoundedCornerShape(10.dp))
          .border(1.dp, PBrainBorder, RoundedCornerShape(10.dp))
          .padding(12.dp)
          .pointerInput(points) {
            detectTapGestures { offset ->
              if (points.size > 1) {
                val step = size.width / (points.size - 1)
                selectedIdx = (offset.x / step).toInt().coerceIn(0, points.lastIndex)
              }
            }
          }
      ) {
        for (g in 1..3) {
          val y = size.height * (g / 4f)
          drawLine(PBrainGridLine.copy(alpha = 0.65f), Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        }
        if (points.isEmpty()) return@Canvas
        val stepX = if (points.size > 1) size.width / (points.size - 1) else size.width

        fun drawLineSeries(vals: List<Int>, c: Color) {
          val path = Path()
          vals.forEachIndexed { idx, v ->
            val x = idx * stepX
            val y = size.height - ((v.toFloat() / maxVal) * anim * (size.height - 12f)) - 6f
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
          }
          drawPath(path, color = c, style = Stroke(width = 4f, cap = StrokeCap.Round))
          vals.forEachIndexed { idx, v ->
            val x = idx * stepX
            val y = size.height - ((v.toFloat() / maxVal) * anim * (size.height - 12f)) - 6f
            if (idx == selectedIdx) {
              drawCircle(color = PBrainTextPrimary, radius = 7f, center = Offset(x, y))
              drawCircle(color = c, radius = 4.5f, center = Offset(x, y))
            } else {
              drawCircle(color = c, radius = 4.5f, center = Offset(x, y))
            }
          }
        }
        if (showSuccess) drawLineSeries(points.map { it.successCount }, EmeraldAccent)
        if (showFailed) drawLineSeries(points.map { it.failedCount }, AmberAccent)
        if (showSuspicious) drawLineSeries(points.map { it.suspiciousCount }, RedRiskAccent)
        val guideX = selectedIdx.coerceIn(0, points.lastIndex) * stepX
        drawLine(PBrainTextMuted.copy(alpha = 0.45f), Offset(guideX, 0f), Offset(guideX, size.height), strokeWidth = 1.5f)
      }
    }
    Row(modifier = Modifier.fillMaxWidth().padding(start = 38.dp), horizontalArrangement = Arrangement.SpaceBetween) {
      points.forEach { pt ->
        Text(pt.label, fontSize = 10.sp, color = PBrainTextMuted, fontFamily = FontFamily.Monospace)
      }
    }
  }
}

@Composable
fun SecurityRiskDoughnutChart(
  slices: List<CyberRiskSlice>,
  overallRiskLabel: String,
  overallRiskScore: Int
) {
  var selectedIdx by remember(slices) { mutableIntStateOf(0) }
  val anim by animateFloatAsState(1f, tween(450), label = "riskAnim")
  val riskColors = listOf(EmeraldAccent, AmberAccent, Color(0xFFEA580C), RedRiskAccent)
  val total = slices.sumOf { it.count }.coerceAtLeast(1)
  val active = slices.getOrNull(selectedIdx)

  CyberChartCardShell(
    title = "G. Security Risk Graph ($overallRiskLabel • $overallRiskScore/100)",
    chartTypeBadge = "Doughnut",
    yAxisLabel = "Severity Ratio",
    xAxisLabel = "Risk Tier Distribution",
    cardTag = "cyber_chart_security_risk",
    tooltipText = active?.let {
      val pct = if (slices.sumOf { s -> s.count } == 0) 0 else (it.count * 100f / total).toInt()
      "${it.level} Risk: ${it.count} events ($pct%)"
    },
    legendItems = slices.mapIndexed { idx, s -> Triple(s.level, riskColors[idx % riskColors.size], true) },
    onToggleLegend = { idx -> selectedIdx = idx }
  ) {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
      Box(contentAlignment = Alignment.Center, modifier = Modifier.size(142.dp)) {
        Canvas(modifier = Modifier.size(134.dp)) {
          val strokeW = 24.dp.toPx()
          if (slices.sumOf { it.count } == 0) {
            drawArc(PBrainBorder, 0f, 360f, useCenter = false, style = Stroke(width = strokeW))
            return@Canvas
          }
          var startAngle = -90f
          slices.forEachIndexed { idx, s ->
            val sweep = (s.count.toFloat() / total) * 360f * anim
            drawArc(
              color = riskColors[idx % riskColors.size],
              startAngle = startAngle,
              sweepAngle = sweep,
              useCenter = false,
              style = Stroke(width = strokeW)
            )
            startAngle += sweep
          }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = "$overallRiskScore",
            fontWeight = FontWeight.ExtraBold,
            fontSize = 20.sp,
            color = PBrainTextPrimary
          )
          Text(
            text = overallRiskLabel,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = TealAccent
          )
        }
      }
      Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        slices.forEachIndexed { idx, s ->
          val c = riskColors[idx % riskColors.size]
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .clickable { selectedIdx = idx },
            horizontalArrangement = Arrangement.SpaceBetween
          ) {
            Text(s.level, fontSize = 12.sp, color = PBrainTextPrimary)
            Text(
              text = "${s.count}",
              fontSize = 12.sp,
              fontFamily = FontFamily.Monospace,
              fontWeight = FontWeight.Bold,
              color = c
            )
          }
        }
      }
    }
  }
}
