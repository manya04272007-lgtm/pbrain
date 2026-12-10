package com.example.ui.screens.dsa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DsaNotesDiagramType

private val DiagBluePrimary = Color(0xFF2563EB)
private val DiagBlueDark = Color(0xFF1E3A8A)
private val DiagBlueSoft = Color(0xFFDBEAFE)
private val DiagBluePale = Color(0xFFEFF6FF)
private val DiagSlateInk = Color(0xFF0F172A)
private val DiagSlateMuted = Color(0xFF64748B)
private val DiagEmerald = Color(0xFF059669)
private val DiagEmeraldSoft = Color(0xFFD1FAE5)
private val DiagAmber = Color(0xFFD97706)
private val DiagAmberSoft = Color(0xFFFEF3C7)

@Composable
fun DsaNotesDiagramCard(
  diagramType: DsaNotesDiagramType,
  caption: String,
  modifier: Modifier = Modifier
) {
  val textMeasurer = rememberTextMeasurer()

  Card(
    shape = RoundedCornerShape(16.dp),
    colors = CardDefaults.cardColors(containerColor = Color.White),
    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
    elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
    modifier = modifier
      .fillMaxWidth()
      .testTag("dsa_notes_diagram_card")
  ) {
    Column(
      modifier = Modifier
        .fillMaxWidth()
        .padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Surface(
        shape = RoundedCornerShape(12.dp),
        color = DiagBluePale,
        border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Canvas(
          modifier = Modifier
            .fillMaxWidth()
            .height(175.dp)
            .padding(10.dp)
        ) {
          when (diagramType) {
            DsaNotesDiagramType.ARRAYS_HASHING -> drawArraysHashing(textMeasurer)
            DsaNotesDiagramType.TWO_POINTERS -> drawTwoPointers(textMeasurer)
            DsaNotesDiagramType.SLIDING_WINDOW -> drawSlidingWindow(textMeasurer)
            DsaNotesDiagramType.STACK_QUEUE -> drawStackQueue(textMeasurer)
            DsaNotesDiagramType.BINARY_SEARCH -> drawBinarySearch(textMeasurer)
            DsaNotesDiagramType.LINKED_LIST -> drawLinkedList(textMeasurer)
            DsaNotesDiagramType.TREES -> drawTrees(textMeasurer)
            DsaNotesDiagramType.HEAP_PRIORITY_QUEUE -> drawHeap(textMeasurer)
            DsaNotesDiagramType.BACKTRACKING -> drawBacktracking(textMeasurer)
            DsaNotesDiagramType.GRAPHS -> drawGraphs(textMeasurer)
            DsaNotesDiagramType.DYNAMIC_PROGRAMMING -> drawDpGrid(textMeasurer)
            DsaNotesDiagramType.GREEDY_INTERVALS -> drawGreedyIntervals(textMeasurer)
            DsaNotesDiagramType.TRIES_BITS_MATH -> drawTrieAndBits(textMeasurer)
          }
        }
      }

      Text(
        text = caption,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        color = Color(0xFF334155),
        fontWeight = FontWeight.Medium
      )
    }
  }
}

private fun DrawScope.drawLabel(
  tm: TextMeasurer,
  text: String,
  center: Offset,
  color: Color = DiagSlateInk,
  fontSizeSp: Float = 11f,
  bold: Boolean = true,
  mono: Boolean = true
) {
  val layout = tm.measure(
    text = text,
    style = TextStyle(
      color = color,
      fontSize = fontSizeSp.sp,
      fontWeight = if (bold) FontWeight.Bold else FontWeight.Medium,
      fontFamily = if (mono) FontFamily.Monospace else FontFamily.Default
    )
  )
  drawText(
    textLayoutResult = layout,
    topLeft = Offset(
      x = center.x - layout.size.width / 2f,
      y = center.y - layout.size.height / 2f
    )
  )
}

private fun DrawScope.drawBox(
  topLeft: Offset,
  size: Size,
  fill: Color,
  stroke: Color,
  radius: Float = 12f
) {
  drawRoundRect(color = fill, topLeft = topLeft, size = size, cornerRadius = CornerRadius(radius, radius))
  drawRoundRect(
    color = stroke,
    topLeft = topLeft,
    size = size,
    cornerRadius = CornerRadius(radius, radius),
    style = Stroke(width = 2.5f)
  )
}

private fun DrawScope.drawArrow(from: Offset, to: Offset, color: Color = DiagBluePrimary) {
  drawLine(color = color, start = from, end = to, strokeWidth = 3f, cap = StrokeCap.Round)
  val dx = to.x - from.x
  val dy = to.y - from.y
  val len = kotlin.math.hypot(dx.toDouble(), dy.toDouble()).toFloat().coerceAtLeast(1f)
  val ux = dx / len
  val uy = dy / len
  val head = 9f
  val p1 = Offset(to.x - ux * head - uy * head * 0.6f, to.y - uy * head + ux * head * 0.6f)
  val p2 = Offset(to.x - ux * head + uy * head * 0.6f, to.y - uy * head - ux * head * 0.6f)
  drawLine(color = color, start = to, end = p1, strokeWidth = 3f, cap = StrokeCap.Round)
  drawLine(color = color, start = to, end = p2, strokeWidth = 3f, cap = StrokeCap.Round)
}

private fun DrawScope.drawArraysHashing(tm: TextMeasurer) {
  val vals = listOf("2", "7", "11", "15")
  val boxW = size.width * 0.16f
  val boxH = size.height * 0.24f
  val startX = size.width * 0.14f
  val y = size.height * 0.14f
  vals.forEachIndexed { idx, v ->
    val x = startX + idx * (boxW + 10f)
    val hi = idx == 0 || idx == 1
    drawBox(Offset(x, y), Size(boxW, boxH), if (hi) DiagBlueSoft else Color.White, DiagBluePrimary)
    drawLabel(tm, v, Offset(x + boxW / 2, y + boxH / 2), DiagBlueDark, 12f)
    drawLabel(tm, "[$idx]", Offset(x + boxW / 2, y - 10f), DiagSlateMuted, 9.5f)
  }
  drawArrow(
    Offset(startX + boxW / 2, y + boxH + 4f),
    Offset(size.width * 0.50f, size.height * 0.56f),
    DiagBluePrimary
  )
  val mapRect = Offset(size.width * 0.16f, size.height * 0.58f)
  val mapSize = Size(size.width * 0.68f, size.height * 0.34f)
  drawBox(mapRect, mapSize, Color.White, DiagEmerald)
  drawLabel(tm, "HashMap O(1):  2 -> idx 0   |   need (9-7)=2  FOUND!", Offset(size.width * 0.5f, mapRect.y + mapSize.height / 2), DiagEmerald, 10.5f)
}

private fun DrawScope.drawTwoPointers(tm: TextMeasurer) {
  val vals = listOf("1", "3", "4", "6", "9", "12")
  val n = vals.size
  val gap = 8f
  val boxW = (size.width * 0.84f - gap * (n - 1)) / n
  val boxH = size.height * 0.28f
  val startX = size.width * 0.08f
  val y = size.height * 0.34f
  vals.forEachIndexed { i, v ->
    val x = startX + i * (boxW + gap)
    val isL = i == 1
    val isR = i == 4
    val fill = when {
      isL -> DiagBlueSoft
      isR -> DiagEmeraldSoft
      else -> Color.White
    }
    val stroke = when {
      isL -> DiagBluePrimary
      isR -> DiagEmerald
      else -> Color(0xFF94A3B8)
    }
    drawBox(Offset(x, y), Size(boxW, boxH), fill, stroke)
    drawLabel(tm, v, Offset(x + boxW / 2, y + boxH / 2), DiagSlateInk, 12f)
    if (isL) {
      drawLabel(tm, "L ->", Offset(x + boxW / 2, y - 16f), DiagBluePrimary, 11f)
    }
    if (isR) {
      drawLabel(tm, "<- R", Offset(x + boxW / 2, y - 16f), DiagEmerald, 11f)
    }
  }
  drawLabel(tm, "3 + 9 = 12  (Shrink L or R based on sum vs target)", Offset(size.width * 0.5f, size.height * 0.82f), DiagBlueDark, 10.5f)
}

private fun DrawScope.drawSlidingWindow(tm: TextMeasurer) {
  val chars = listOf("a", "b", "c", "a", "b", "c", "b")
  val n = chars.size
  val gap = 8f
  val boxW = (size.width * 0.86f - gap * (n - 1)) / n
  val boxH = size.height * 0.26f
  val startX = size.width * 0.07f
  val y = size.height * 0.32f
  val winStart = startX + 1 * (boxW + gap) - 6f
  val winW = 3 * boxW + 2 * gap + 12f
  drawRoundRect(
    color = DiagBluePrimary.copy(alpha = 0.14f),
    topLeft = Offset(winStart, y - 10f),
    size = Size(winW, boxH + 20f),
    cornerRadius = CornerRadius(14f, 14f)
  )
  drawRoundRect(
    color = DiagBluePrimary,
    topLeft = Offset(winStart, y - 10f),
    size = Size(winW, boxH + 20f),
    cornerRadius = CornerRadius(14f, 14f),
    style = Stroke(width = 3f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 6f), 0f))
  )
  chars.forEachIndexed { i, ch ->
    val x = startX + i * (boxW + gap)
    val inside = i in 1..3
    drawBox(Offset(x, y), Size(boxW, boxH), if (inside) Color.White else Color(0xFFF1F5F9), if (inside) DiagBluePrimary else Color(0xFFCBD5E1))
    drawLabel(tm, ch, Offset(x + boxW / 2, y + boxH / 2), DiagSlateInk, 12f)
  }
  drawLabel(tm, "L", Offset(winStart + boxW / 2, y + boxH + 24f), DiagBluePrimary, 11f)
  drawLabel(tm, "R ->", Offset(winStart + winW - boxW / 2, y + boxH + 24f), DiagEmerald, 11f)
  drawLabel(tm, "Window [L..R] expands R and shrinks L when invalid", Offset(size.width * 0.5f, size.height * 0.12f), DiagBlueDark, 10.5f)
}

private fun DrawScope.drawStackQueue(tm: TextMeasurer) {
  // Left: Stack (LIFO)
  val sx = size.width * 0.08f
  val sw = size.width * 0.34f
  drawLabel(tm, "STACK (LIFO)", Offset(sx + sw / 2, size.height * 0.10f), DiagBlueDark, 11f)
  listOf("30 (Top)", "20", "10").forEachIndexed { i, lbl ->
    val by = size.height * 0.24f + i * (size.height * 0.21f)
    drawBox(Offset(sx, by), Size(sw, size.height * 0.17f), if (i == 0) DiagBlueSoft else Color.White, DiagBluePrimary)
    drawLabel(tm, lbl, Offset(sx + sw / 2, by + size.height * 0.085f), DiagSlateInk, 10.5f)
  }

  // Right: Queue (FIFO)
  val qx = size.width * 0.54f
  val qw = size.width * 0.38f
  drawLabel(tm, "QUEUE (FIFO)", Offset(qx + qw / 2, size.height * 0.10f), DiagEmerald, 11f)
  val cellW = qw / 3f - 6f
  val qy = size.height * 0.38f
  listOf("10", "20", "30").forEachIndexed { i, lbl ->
    val cx = qx + i * (cellW + 8f)
    drawBox(Offset(cx, qy), Size(cellW, size.height * 0.24f), if (i == 0) DiagEmeraldSoft else Color.White, DiagEmerald)
    drawLabel(tm, lbl, Offset(cx + cellW / 2, qy + size.height * 0.12f), DiagSlateInk, 11f)
  }
  drawLabel(tm, "Front <- Dequeue", Offset(qx + cellW / 2 + 12f, qy + size.height * 0.34f), DiagEmerald, 9.5f)
  drawLabel(tm, "Enqueue -> Rear", Offset(qx + qw - cellW / 2 - 12f, qy - 16f), DiagBluePrimary, 9.5f)
}

private fun DrawScope.drawBinarySearch(tm: TextMeasurer) {
  val nums = listOf("2", "5", "8", "12", "16", "23", "38")
  val n = nums.size
  val gap = 6f
  val boxW = (size.width * 0.88f - gap * (n - 1)) / n
  val boxH = size.height * 0.26f
  val startX = size.width * 0.06f
  val y = size.height * 0.36f
  nums.forEachIndexed { i, v ->
    val x = startX + i * (boxW + gap)
    val isMid = i == 3
    val inActive = i >= 3
    drawBox(
      Offset(x, y),
      Size(boxW, boxH),
      when {
        isMid -> DiagAmberSoft
        inActive -> DiagBlueSoft
        else -> Color(0xFFF1F5F9)
      },
      when {
        isMid -> DiagAmber
        inActive -> DiagBluePrimary
        else -> Color(0xFFCBD5E1)
      }
    )
    drawLabel(tm, v, Offset(x + boxW / 2, y + boxH / 2), DiagSlateInk, 11f)
    if (i == 3) drawLabel(tm, "mid", Offset(x + boxW / 2, y - 15f), DiagAmber, 10.5f)
    if (i == 0) drawLabel(tm, "lo", Offset(x + boxW / 2, y + boxH + 16f), DiagSlateMuted, 10f)
    if (i == n - 1) drawLabel(tm, "hi", Offset(x + boxW / 2, y + boxH + 16f), DiagBluePrimary, 10f)
  }
  drawLabel(tm, "Search 23: 12 < 23 -> discard left half in O(log n)", Offset(size.width * 0.5f, size.height * 0.14f), DiagBlueDark, 10.5f)
}

private fun DrawScope.drawLinkedList(tm: TextMeasurer) {
  val nodes = listOf("D", "1", "2", "3", "NULL")
  val n = nodes.size
  val boxW = size.width * 0.13f
  val boxH = size.height * 0.26f
  val gap = (size.width * 0.88f - n * boxW) / (n - 1)
  val startX = size.width * 0.06f
  val y = size.height * 0.38f
  nodes.forEachIndexed { i, lbl ->
    val x = startX + i * (boxW + gap)
    val fill = when (i) {
      0 -> DiagAmberSoft
      n - 1 -> Color(0xFFF1F5F9)
      else -> Color.White
    }
    val stroke = if (i == 0) DiagAmber else if (i == n - 1) Color(0xFF94A3B8) else DiagBluePrimary
    drawBox(Offset(x, y), Size(boxW, boxH), fill, stroke)
    drawLabel(tm, lbl, Offset(x + boxW / 2, y + boxH / 2), DiagSlateInk, 11f)
    if (i < n - 1) {
      drawArrow(Offset(x + boxW + 2f, y + boxH / 2), Offset(x + boxW + gap - 4f, y + boxH / 2), DiagBluePrimary)
    }
    if (i == 0) drawLabel(tm, "Dummy", Offset(x + boxW / 2, y - 16f), DiagAmber, 10f)
    if (i == 1) drawLabel(tm, "slow", Offset(x + boxW / 2, y + boxH + 16f), DiagEmerald, 10f)
    if (i == 2) drawLabel(tm, "fast", Offset(x + boxW / 2, y + boxH + 16f), DiagBluePrimary, 10f)
  }
}

private fun DrawScope.drawTrees(tm: TextMeasurer) {
  val root = Offset(size.width * 0.50f, size.height * 0.22f)
  val l = Offset(size.width * 0.28f, size.height * 0.52f)
  val r = Offset(size.width * 0.72f, size.height * 0.52f)
  val ll = Offset(size.width * 0.18f, size.height * 0.82f)
  val lr = Offset(size.width * 0.38f, size.height * 0.82f)
  val rr = Offset(size.width * 0.82f, size.height * 0.82f)

  listOf(root to l, root to r, l to ll, l to lr, r to rr).forEach { (a, b) ->
    drawLine(color = DiagBluePrimary, start = a, end = b, strokeWidth = 3f)
  }
  val nodes = listOf(root to "10", l to "5", r to "15", ll to "2", lr to "7", rr to "20")
  nodes.forEachIndexed { idx, (pos, lbl) ->
    drawCircle(color = if (idx == 0) DiagBlueSoft else Color.White, radius = 20f, center = pos)
    drawCircle(color = DiagBluePrimary, radius = 20f, center = pos, style = Stroke(width = 3f))
    drawLabel(tm, lbl, pos, DiagBlueDark, 11f)
  }
}

private fun DrawScope.drawHeap(tm: TextMeasurer) {
  val n0 = Offset(size.width * 0.34f, size.height * 0.22f)
  val n1 = Offset(size.width * 0.18f, size.height * 0.54f)
  val n2 = Offset(size.width * 0.50f, size.height * 0.54f)
  val n3 = Offset(size.width * 0.10f, size.height * 0.84f)
  val n4 = Offset(size.width * 0.26f, size.height * 0.84f)
  listOf(n0 to n1, n0 to n2, n1 to n3, n1 to n4).forEach { (a, b) ->
    drawLine(color = DiagEmerald, start = a, end = b, strokeWidth = 3f)
  }
  listOf(n0 to "1", n1 to "4", n2 to "3", n3 to "9", n4 to "7").forEachIndexed { i, (p, v) ->
    drawCircle(color = if (i == 0) DiagEmeraldSoft else Color.White, radius = 19f, center = p)
    drawCircle(color = DiagEmerald, radius = 19f, center = p, style = Stroke(width = 3f))
    drawLabel(tm, v, p, DiagSlateInk, 11f)
  }
  val arrX = size.width * 0.62f
  drawLabel(tm, "Array Heap", Offset(size.width * 0.79f, size.height * 0.22f), DiagBlueDark, 10.5f)
  drawBox(Offset(arrX, size.height * 0.36f), Size(size.width * 0.34f, size.height * 0.24f), Color.White, DiagBluePrimary)
  drawLabel(tm, "[1, 4, 3, 9, 7]", Offset(arrX + size.width * 0.17f, size.height * 0.48f), DiagBlueDark, 10.5f)
  drawLabel(tm, "Min = peek() O(1)", Offset(arrX + size.width * 0.17f, size.height * 0.74f), DiagEmerald, 10f)
}

private fun DrawScope.drawBacktracking(tm: TextMeasurer) {
  val r = Offset(size.width * 0.50f, size.height * 0.18f)
  val c1 = Offset(size.width * 0.28f, size.height * 0.50f)
  val c2 = Offset(size.width * 0.72f, size.height * 0.50f)
  val g1 = Offset(size.width * 0.16f, size.height * 0.82f)
  val g2 = Offset(size.width * 0.40f, size.height * 0.82f)
  val g3 = Offset(size.width * 0.60f, size.height * 0.82f)
  val g4 = Offset(size.width * 0.84f, size.height * 0.82f)

  listOf(r to c1, r to c2, c1 to g1, c1 to g2, c2 to g3, c2 to g4).forEach { (a, b) ->
    drawLine(color = DiagBluePrimary, start = a, end = b, strokeWidth = 2.5f)
  }
  listOf(
    r to "[]", c1 to "[1]", c2 to "[]",
    g1 to "[1,2]", g2 to "[1]", g3 to "[2]", g4 to "[]"
  ).forEachIndexed { idx, (pos, txt) ->
    drawBox(Offset(pos.x - 28f, pos.y - 14f), Size(56f, 28f), if (idx >= 3) DiagBlueSoft else Color.White, DiagBluePrimary, 10f)
    drawLabel(tm, txt, pos, DiagBlueDark, 9.5f)
  }
}

private fun DrawScope.drawGraphs(tm: TextMeasurer) {
  val n0 = Offset(size.width * 0.20f, size.height * 0.30f)
  val n1 = Offset(size.width * 0.48f, size.height * 0.22f)
  val n2 = Offset(size.width * 0.48f, size.height * 0.74f)
  val n3 = Offset(size.width * 0.78f, size.height * 0.48f)
  listOf(n0 to n1, n0 to n2, n1 to n2, n1 to n3, n2 to n3).forEach { (a, b) ->
    drawLine(color = Color(0xFF94A3B8), start = a, end = b, strokeWidth = 3f)
  }
  drawArrow(n0, n1, DiagBluePrimary)
  drawArrow(n1, n3, DiagEmerald)
  listOf(n0 to "0", n1 to "1", n2 to "2", n3 to "3").forEachIndexed { i, (p, lbl) ->
    val fill = if (i in listOf(0, 1, 3)) DiagBlueSoft else Color.White
    val stroke = if (i == 3) DiagEmerald else DiagBluePrimary
    drawCircle(color = fill, radius = 20f, center = p)
    drawCircle(color = stroke, radius = 20f, center = p, style = Stroke(width = 3f))
    drawLabel(tm, lbl, p, DiagSlateInk, 11.5f)
  }
  drawLabel(tm, "BFS / DFS + Visited Set", Offset(size.width * 0.77f, size.height * 0.85f), DiagBlueDark, 10f)
}

private fun DrawScope.drawDpGrid(tm: TextMeasurer) {
  val cols = 4
  val rows = 3
  val cellW = size.width * 0.14f
  val cellH = size.height * 0.22f
  val startX = size.width * 0.22f
  val startY = size.height * 0.22f
  val grid = listOf(
    listOf("1", "1", "1", "1"),
    listOf("1", "2", "3", "4"),
    listOf("1", "3", "6", "10")
  )
  for (r in 0 until rows) {
    for (c in 0 until cols) {
      val x = startX + c * cellW
      val y = startY + r * cellH
      val isAns = r == rows - 1 && c == cols - 1
      drawBox(
        Offset(x, y),
        Size(cellW - 4f, cellH - 4f),
        if (isAns) DiagEmeraldSoft else Color.White,
        if (isAns) DiagEmerald else DiagBluePrimary,
        8f
      )
      drawLabel(tm, grid[r][c], Offset(x + (cellW - 4f) / 2, y + (cellH - 4f) / 2), DiagSlateInk, 11f)
    }
  }
  drawLabel(tm, "dp[r][c] = dp[r-1][c] + dp[r][c-1]", Offset(size.width * 0.5f, size.height * 0.11f), DiagBlueDark, 10.5f)
}

private fun DrawScope.drawGreedyIntervals(tm: TextMeasurer) {
  val axisY = size.height * 0.80f
  drawLine(color = Color(0xFF94A3B8), start = Offset(size.width * 0.08f, axisY), end = Offset(size.width * 0.92f, axisY), strokeWidth = 2.5f)
  drawBox(Offset(size.width * 0.12f, size.height * 0.20f), Size(size.width * 0.28f, size.height * 0.18f), DiagBlueSoft, DiagBluePrimary, 10f)
  drawLabel(tm, "[1, 3]", Offset(size.width * 0.26f, size.height * 0.29f), DiagBlueDark, 10.5f)
  drawBox(Offset(size.width * 0.28f, size.height * 0.42f), Size(size.width * 0.34f, size.height * 0.18f), DiagAmberSoft, DiagAmber, 10f)
  drawLabel(tm, "[2, 6]", Offset(size.width * 0.45f, size.height * 0.51f), DiagSlateInk, 10.5f)
  drawBox(Offset(size.width * 0.68f, size.height * 0.28f), Size(size.width * 0.22f, size.height * 0.18f), DiagEmeraldSoft, DiagEmerald, 10f)
  drawLabel(tm, "[8, 10]", Offset(size.width * 0.79f, size.height * 0.37f), DiagEmerald, 10.5f)
  drawLabel(tm, "Sort by start -> Merged [1, 6] + [8, 10]", Offset(size.width * 0.50f, size.height * 0.91f), DiagBlueDark, 10f)
}

private fun DrawScope.drawTrieAndBits(tm: TextMeasurer) {
  val root = Offset(size.width * 0.26f, size.height * 0.20f)
  val c1 = Offset(size.width * 0.16f, size.height * 0.52f)
  val c2 = Offset(size.width * 0.36f, size.height * 0.52f)
  val l1 = Offset(size.width * 0.16f, size.height * 0.84f)
  drawLine(color = DiagBluePrimary, start = root, end = c1, strokeWidth = 2.5f)
  drawLine(color = DiagBluePrimary, start = root, end = c2, strokeWidth = 2.5f)
  drawLine(color = DiagEmerald, start = c1, end = l1, strokeWidth = 2.5f)
  listOf(root to "root", c1 to "a", c2 to "b", l1 to "p*").forEachIndexed { idx, (p, txt) ->
    drawCircle(color = if (idx == 3) DiagEmeraldSoft else Color.White, radius = 18f, center = p)
    drawCircle(color = if (idx == 3) DiagEmerald else DiagBluePrimary, radius = 18f, center = p, style = Stroke(width = 2.5f))
    drawLabel(tm, txt, p, DiagSlateInk, 10f)
  }
  val bx = size.width * 0.54f
  drawBox(Offset(bx, size.height * 0.22f), Size(size.width * 0.40f, size.height * 0.56f), Color.White, DiagBluePrimary)
  drawLabel(tm, "Bit Trick: n & (n-1)", Offset(bx + size.width * 0.20f, size.height * 0.38f), DiagBlueDark, 10.5f)
  drawLabel(tm, "4 ^ 1 ^ 2 ^ 1 ^ 2 = 4", Offset(bx + size.width * 0.20f, size.height * 0.60f), DiagEmerald, 10.5f)
}
