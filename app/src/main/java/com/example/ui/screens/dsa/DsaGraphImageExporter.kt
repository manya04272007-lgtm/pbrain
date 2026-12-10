package com.example.ui.screens.dsa

import android.content.ContentResolver
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.FileProvider
import com.example.data.dsa.DsaGraphPoint
import com.example.data.dsa.DsaLabGraphAlgorithmCard
import com.example.data.dsa.DsaParsedPracticeGraph
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sin

data class DsaGraphSnapshotRequest(
  val title: String,
  val subtitle: String,
  val suggestedFileName: String,
  val bitmap: Bitmap
)

data class DsaExportedImageResult(
  val fileName: String,
  val contentUri: Uri,
  val locationLabel: String,
  val savedToGallery: Boolean
)

/**
 * Deterministic high-resolution PNG snapshot renderer and zero-permission Android exporter
 * for DSA Graph Algorithm visualizations and final path results.
 */
object DsaGraphImageExporter {

  private const val SNAPSHOT_WIDTH = 1280
  private const val SNAPSHOT_HEIGHT = 980

  private data class SnapshotRenderNode(
    val id: String,
    val label: String,
    val xFraction: Float,
    val yFraction: Float
  )

  private data class SnapshotRenderEdge(
    val key: String,
    val from: String,
    val to: String,
    val weightLabel: String?,
    val isDirected: Boolean
  )

  fun renderAlgorithmCardSnapshot(
    card: DsaLabGraphAlgorithmCard,
    stepIndex: Int,
    runtimeStdout: String
  ): Bitmap {
    val clampedStep = stepIndex.coerceIn(0, (card.steps.size - 1).coerceAtLeast(0))
    val step = card.steps.getOrElse(clampedStep) { card.steps.first() }

    val nodes = card.nodes.map {
      SnapshotRenderNode(
        id = it.id,
        label = it.label,
        xFraction = (it.xPct / 100f).coerceIn(0.06f, 0.94f),
        yFraction = (it.yPct / 100f).coerceIn(0.10f, 0.90f)
      )
    }
    val edges = card.edges.map {
      SnapshotRenderEdge(
        key = it.id,
        from = it.from,
        to = it.to,
        weightLabel = it.weight.toString(),
        isDirected = it.isDirected
      )
    }

    return renderCompositeSnapshotBitmap(
      title = "${card.orderNumber}. ${card.title}",
      badgeText = "Time: ${card.complexity}",
      stepHeader = "Step ${clampedStep + 1}/${card.steps.size}: ${step.title}",
      stepDescription = step.description,
      resultTitle = card.finalResultTitle,
      resultSummary = card.finalResultSummary,
      stdoutText = runtimeStdout.ifBlank { card.expectedJavaStdout },
      nodes = nodes,
      edges = edges,
      activeNodeIds = step.activeNodes,
      visitedNodeIds = step.visitedNodes,
      selectedEdgeKeys = step.selectedEdgeIds,
      candidateEdgeKey = step.candidateEdgeId,
      rejectedEdgeKeys = step.rejectedEdgeIds,
      nodeBadges = step.nodeBadges,
      accentColorInt = card.accentColorHex.toInt()
    )
  }

  fun renderPracticeGraphSnapshot(
    title: String,
    graph: DsaParsedPracticeGraph,
    points: Map<String, DsaGraphPoint>,
    activeNodeIds: Set<String>,
    visitedNodeIds: Set<String>,
    selectedEdgeKeys: Set<String>,
    candidateEdgeKey: String?,
    rejectedEdgeKeys: Set<String>,
    nodeBadges: Map<String, String>,
    stepHeader: String,
    stepDescription: String,
    resultTitle: String,
    resultSummary: String
  ): Bitmap {
    val nodes = graph.nodes.map { node ->
      val pt = points[node.id] ?: DsaGraphPoint(0.5f, 0.5f)
      SnapshotRenderNode(
        id = node.id,
        label = node.label,
        xFraction = pt.xFraction.coerceIn(0.06f, 0.94f),
        yFraction = pt.yFraction.coerceIn(0.10f, 0.90f)
      )
    }
    val edges = graph.edges.map { edge ->
      SnapshotRenderEdge(
        key = "${edge.from}->${edge.to}",
        from = edge.from,
        to = edge.to,
        weightLabel = edge.weight,
        isDirected = edge.isDirected
      )
    }

    return renderCompositeSnapshotBitmap(
      title = title.ifBlank { "DSA Graph Diagram" },
      badgeText = "${graph.nodes.size} Nodes • ${graph.edges.size} Edges",
      stepHeader = stepHeader,
      stepDescription = stepDescription,
      resultTitle = resultTitle,
      resultSummary = resultSummary,
      stdoutText = "",
      nodes = nodes,
      edges = edges,
      activeNodeIds = activeNodeIds,
      visitedNodeIds = visitedNodeIds,
      selectedEdgeKeys = selectedEdgeKeys,
      candidateEdgeKey = candidateEdgeKey,
      rejectedEdgeKeys = rejectedEdgeKeys,
      nodeBadges = nodeBadges,
      accentColorInt = AndroidColor.parseColor("#2563EB")
    )
  }

  private fun renderCompositeSnapshotBitmap(
    title: String,
    badgeText: String,
    stepHeader: String,
    stepDescription: String,
    resultTitle: String,
    resultSummary: String,
    stdoutText: String,
    nodes: List<SnapshotRenderNode>,
    edges: List<SnapshotRenderEdge>,
    activeNodeIds: Set<String>,
    visitedNodeIds: Set<String>,
    selectedEdgeKeys: Set<String>,
    candidateEdgeKey: String?,
    rejectedEdgeKeys: Set<String>,
    nodeBadges: Map<String, String>,
    accentColorInt: Int
  ): Bitmap {
    val bitmap = Bitmap.createBitmap(SNAPSHOT_WIDTH, SNAPSHOT_HEIGHT, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(AndroidColor.parseColor("#F8FAFC"))

    val padX = 40f
    val contentW = SNAPSHOT_WIDTH - padX * 2

    // Outer white card surface
    val cardRect = RectF(24f, 24f, SNAPSHOT_WIDTH - 24f, SNAPSHOT_HEIGHT - 24f)
    val cardFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.WHITE }
    val cardStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = AndroidColor.parseColor("#CBD5E1")
      style = Paint.Style.STROKE
      strokeWidth = 2f
    }
    canvas.drawRoundRect(cardRect, 24f, 24f, cardFill)
    canvas.drawRoundRect(cardRect, 24f, 24f, cardStroke)

    // 1. Header Banner
    val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = AndroidColor.parseColor("#0F172A")
      textSize = 34f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText(title, padX + 8f, 80f, titlePaint)

    val subtitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = AndroidColor.parseColor("#475569")
      textSize = 20f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText(stepHeader, padX + 8f, 114f, subtitlePaint)

    // Complexity / Metadata Pill on top-right
    val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#EFF6FF") }
    val pillTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = accentColorInt
      textSize = 20f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }
    val pillW = (pillTextPaint.measureText(badgeText) + 34f).coerceAtLeast(140f)
    val pillRect = RectF(SNAPSHOT_WIDTH - padX - pillW, 50f, SNAPSHOT_WIDTH - padX, 92f)
    canvas.drawRoundRect(pillRect, 14f, 14f, pillPaint)
    canvas.drawText(badgeText, pillRect.centerX(), pillRect.centerY() + 7f, pillTextPaint)

    // 2. Graph Canvas Box
    val graphBox = RectF(padX, 134f, SNAPSHOT_WIDTH - padX, 650f)
    val graphFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.WHITE }
    val graphBorder = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = AndroidColor.parseColor("#CBD5E1")
      style = Paint.Style.STROKE
      strokeWidth = 2f
    }
    canvas.drawRoundRect(graphBox, 18f, 18f, graphFill)
    canvas.drawRoundRect(graphBox, 18f, 18f, graphBorder)

    // Subtle dot grid inside graph canvas
    val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#E2E8F0") }
    var gx = graphBox.left + 26f
    while (gx < graphBox.right - 20f) {
      var gy = graphBox.top + 26f
      while (gy < graphBox.bottom - 50f) {
        canvas.drawCircle(gx, gy, 2f, dotPaint)
        gy += 36f
      }
      gx += 36f
    }

    val graphPlotTop = graphBox.top + 48f
    val graphPlotHeight = graphBox.height() - 108f
    val graphPlotLeft = graphBox.left + 44f
    val graphPlotWidth = graphBox.width() - 88f
    val nodeRadius = 32f

    val nodeCoords = nodes.associate { n ->
      n.id to Pair(
        graphPlotLeft + n.xFraction * graphPlotWidth,
        graphPlotTop + n.yFraction * graphPlotHeight
      )
    }

    // Draw edges
    val defaultEdgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = AndroidColor.parseColor("#94A3B8")
      strokeWidth = 4.5f
      strokeCap = Paint.Cap.ROUND
    }
    val selectedEdgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = AndroidColor.parseColor("#059669")
      strokeWidth = 8f
      strokeCap = Paint.Cap.ROUND
    }
    val candidateEdgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = AndroidColor.parseColor("#D97706")
      strokeWidth = 8.5f
      strokeCap = Paint.Cap.ROUND
    }
    val rejectedEdgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = AndroidColor.parseColor("#E11D48")
      strokeWidth = 4.5f
      pathEffect = DashPathEffect(floatArrayOf(12f, 9f), 0f)
    }

    val weightBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    val weightBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      style = Paint.Style.STROKE
      strokeWidth = 2f
    }
    val weightTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      textSize = 20f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }

    edges.forEach { edge ->
      val uPos = nodeCoords[edge.from] ?: return@forEach
      val vPos = nodeCoords[edge.to] ?: return@forEach
      val dx = vPos.first - uPos.first
      val dy = vPos.second - uPos.second
      val len = hypot(dx, dy).coerceAtLeast(1f)
      val nx = dx / len
      val ny = dy / len

      val startX = uPos.first + nx * (nodeRadius + 3f)
      val startY = uPos.second + ny * (nodeRadius + 3f)
      val endPad = if (edge.isDirected) nodeRadius + 10f else nodeRadius + 3f
      val endX = vPos.first - nx * endPad
      val endY = vPos.second - ny * endPad

      val isCandidate = candidateEdgeKey == edge.key
      val isSelected = selectedEdgeKeys.contains(edge.key)
      val isRejected = rejectedEdgeKeys.contains(edge.key)

      val edgePaint = when {
        isCandidate -> candidateEdgePaint
        isSelected -> selectedEdgePaint
        isRejected -> rejectedEdgePaint
        else -> defaultEdgePaint
      }

      canvas.drawLine(startX, startY, endX, endY, edgePaint)

      if (edge.isDirected) {
        drawArrowHead(canvas, startX, startY, endX, endY, edgePaint.color)
      }

      val weightLabel = edge.weightLabel?.takeIf { it.isNotBlank() }
      if (weightLabel != null) {
        val midX = (uPos.first + vPos.first) / 2f - ny * 16f
        val midY = (uPos.second + vPos.second) / 2f + nx * 16f
        val boxW = (weightTextPaint.measureText(weightLabel) + 22f).coerceAtLeast(42f)
        val wRect = RectF(midX - boxW / 2f, midY - 16f, midX + boxW / 2f, midY + 16f)

        weightBgPaint.color = when {
          isCandidate -> AndroidColor.parseColor("#FFFBEB")
          isSelected -> AndroidColor.parseColor("#ECFDF5")
          isRejected -> AndroidColor.parseColor("#FFF1F2")
          else -> AndroidColor.WHITE
        }
        weightBorderPaint.color = edgePaint.color
        weightTextPaint.color = when {
          isCandidate -> AndroidColor.parseColor("#B45309")
          isSelected -> AndroidColor.parseColor("#065F46")
          isRejected -> AndroidColor.parseColor("#BE123C")
          else -> AndroidColor.parseColor("#0F172A")
        }

        canvas.drawRoundRect(wRect, 10f, 10f, weightBgPaint)
        canvas.drawRoundRect(wRect, 10f, 10f, weightBorderPaint)
        canvas.drawText(weightLabel, midX, midY + 7f, weightTextPaint)
      }
    }

    // Draw nodes
    val haloPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = AndroidColor.argb(52, 37, 99, 235)
    }
    val nodeFillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    val nodeStrokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE }
    val nodeLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = AndroidColor.parseColor("#0F172A")
      textSize = 26f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }
    val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#0F172A") }
    val badgeFgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = AndroidColor.WHITE
      textSize = 16f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      textAlign = Paint.Align.CENTER
    }

    nodes.forEach { node ->
      val (cx, cy) = nodeCoords[node.id] ?: return@forEach
      val isActive = activeNodeIds.contains(node.id)
      val isVisited = visitedNodeIds.contains(node.id)

      if (isActive) {
        canvas.drawCircle(cx, cy, nodeRadius + 10f, haloPaint)
      }

      nodeFillPaint.color = when {
        isActive -> AndroidColor.parseColor("#DBEAFE")
        isVisited -> AndroidColor.parseColor("#ECFDF5")
        else -> AndroidColor.WHITE
      }
      nodeStrokePaint.color = when {
        isActive -> AndroidColor.parseColor("#2563EB")
        isVisited -> AndroidColor.parseColor("#059669")
        else -> AndroidColor.parseColor("#475569")
      }
      nodeStrokePaint.strokeWidth = if (isActive || isVisited) 5f else 3.8f

      canvas.drawCircle(cx, cy, nodeRadius, nodeFillPaint)
      canvas.drawCircle(cx, cy, nodeRadius, nodeStrokePaint)
      canvas.drawText(node.label, cx, cy + 9f, nodeLabelPaint)

      val badge = nodeBadges[node.id]
      if (!badge.isNullOrBlank()) {
        val placeBelow = node.yFraction < 0.28f
        val by = if (placeBelow) cy + nodeRadius + 22f else cy - nodeRadius - 18f
        val bw = (badgeFgPaint.measureText(badge) + 20f).coerceAtLeast(56f)
        val bRect = RectF(cx - bw / 2f, by - 14f, cx + bw / 2f, by + 14f)
        canvas.drawRoundRect(bRect, 9f, 9f, badgeBgPaint)
        canvas.drawText(badge, cx, by + 5f, badgeFgPaint)
      }
    }

    // Legend bar inside bottom of graph box
    drawGraphLegend(canvas, graphBox.left + 26f, graphBox.bottom - 20f)

    // 3. Step Description Strip
    val stepTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = AndroidColor.parseColor("#334155")
      textSize = 20f
    }
    drawWrappedText(
      canvas = canvas,
      text = stepDescription,
      paint = stepTextPaint,
      x = padX + 4f,
      y = 668f,
      maxWidth = (contentW - 8f).roundToInt(),
      maxLines = 2
    )

    // 4. Final Result & Path Panel at Bottom
    val resultBox = RectF(padX, 738f, SNAPSHOT_WIDTH - padX, SNAPSHOT_HEIGHT - 44f)
    val resultFill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#ECFDF5") }
    val resultStroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = AndroidColor.parseColor("#6EE7B7")
      style = Paint.Style.STROKE
      strokeWidth = 2.5f
    }
    canvas.drawRoundRect(resultBox, 18f, 18f, resultFill)
    canvas.drawRoundRect(resultBox, 18f, 18f, resultStroke)

    val resTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = AndroidColor.parseColor("#065F46")
      textSize = 23f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    canvas.drawText(resultTitle, resultBox.left + 22f, resultBox.top + 38f, resTitlePaint)

    val resSummaryPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
      color = AndroidColor.parseColor("#064E3B")
      textSize = 21f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    drawWrappedText(
      canvas = canvas,
      text = resultSummary,
      paint = resSummaryPaint,
      x = resultBox.left + 22f,
      y = resultBox.top + 52f,
      maxWidth = (resultBox.width() - 44f).roundToInt(),
      maxLines = 2
    )

    if (stdoutText.isNotBlank()) {
      val outPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = AndroidColor.parseColor("#0F172A")
        textSize = 18f
        typeface = Typeface.MONOSPACE
      }
      drawWrappedText(
        canvas = canvas,
        text = stdoutText.trim(),
        paint = outPaint,
        x = resultBox.left + 22f,
        y = resultBox.top + 112f,
        maxWidth = (resultBox.width() - 44f).roundToInt(),
        maxLines = 3
      )
    }

    return bitmap
  }

  private fun drawArrowHead(
    canvas: Canvas,
    startX: Float,
    startY: Float,
    endX: Float,
    endY: Float,
    colorInt: Int
  ) {
    val angle = atan2((endY - startY).toDouble(), (endX - startX).toDouble())
    val arrowLen = 17.0
    val arrowAngle = Math.toRadians(28.0)

    val x1 = (endX - arrowLen * cos(angle - arrowAngle)).toFloat()
    val y1 = (endY - arrowLen * sin(angle - arrowAngle)).toFloat()
    val x2 = (endX - arrowLen * cos(angle + arrowAngle)).toFloat()
    val y2 = (endY - arrowLen * sin(angle + arrowAngle)).toFloat()

    val path = Path().apply {
      moveTo(endX, endY)
      lineTo(x1, y1)
      lineTo(x2, y2)
      close()
    }
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = colorInt
      style = Paint.Style.FILL
    }
    canvas.drawPath(path, paint)
  }

  private fun drawGraphLegend(canvas: Canvas, startX: Float, y: Float) {
    val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = AndroidColor.parseColor("#475569")
      textSize = 18f
      typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
    }
    val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      strokeWidth = 6f
      strokeCap = Paint.Cap.ROUND
    }

    var cursor = startX
    val activeDot = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.parseColor("#2563EB") }
    canvas.drawCircle(cursor + 8f, y - 6f, 8f, activeDot)
    cursor += 24f
    canvas.drawText("Active", cursor, y, labelPaint)
    cursor += 96f

    linePaint.color = AndroidColor.parseColor("#059669")
    canvas.drawLine(cursor, y - 6f, cursor + 28f, y - 6f, linePaint)
    cursor += 36f
    canvas.drawText("Selected / Path", cursor, y, labelPaint)
    cursor += 176f

    linePaint.color = AndroidColor.parseColor("#D97706")
    canvas.drawLine(cursor, y - 6f, cursor + 28f, y - 6f, linePaint)
    cursor += 36f
    canvas.drawText("Current Step", cursor, y, labelPaint)
    cursor += 150f

    val skipPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
      color = AndroidColor.parseColor("#E11D48")
      strokeWidth = 4f
      pathEffect = DashPathEffect(floatArrayOf(8f, 6f), 0f)
    }
    canvas.drawLine(cursor, y - 6f, cursor + 28f, y - 6f, skipPaint)
    cursor += 36f
    canvas.drawText("Skipped", cursor, y, labelPaint)
  }

  private fun drawWrappedText(
    canvas: Canvas,
    text: String,
    paint: TextPaint,
    x: Float,
    y: Float,
    maxWidth: Int,
    maxLines: Int
  ) {
    val width = maxWidth.coerceAtLeast(100)
    val layout = StaticLayout.Builder.obtain(text, 0, text.length, paint, width)
      .setAlignment(Layout.Alignment.ALIGN_NORMAL)
      .setLineSpacing(2f, 1.05f)
      .setMaxLines(maxLines)
      .build()
    canvas.save()
    canvas.translate(x, y)
    layout.draw(canvas)
    canvas.restore()
  }

  fun buildDefaultFileName(prefix: String): String {
    val cleanPrefix = prefix
      .lowercase(Locale.US)
      .replace(Regex("[^a-z0-9]+"), "_")
      .trim('_')
      .ifBlank { "graph_snapshot" }
    val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
    return "${cleanPrefix}_$stamp.png"
  }

  fun saveSnapshotPngToUri(
    bitmap: Bitmap,
    uri: Uri,
    contentResolver: ContentResolver
  ): Result<Unit> = runCatching {
    contentResolver.openOutputStream(uri)?.use { stream ->
      check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
        "Unable to encode PNG image"
      }
      stream.flush()
    } ?: error("Unable to open destination file stream")
  }

  fun createShareableImageUri(
    context: Context,
    bitmap: Bitmap,
    fileNameBase: String
  ): Result<Uri> = runCatching {
    val exportDir = File(context.cacheDir, "graph_exports").apply { mkdirs() }
    val fileName = buildDefaultFileName(fileNameBase)
    val outFile = File(exportDir, fileName)
    FileOutputStream(outFile).use { stream ->
      check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream)) {
        "Unable to encode PNG image"
      }
      stream.flush()
    }
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
  }

  fun saveSnapshotImage(
    context: Context,
    bitmap: Bitmap,
    fileNameBase: String
  ): Result<DsaExportedImageResult> = runCatching {
    val fileName = buildDefaultFileName(fileNameBase)

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
      val values = ContentValues().apply {
        put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
        put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/PBrain")
        put(MediaStore.Images.Media.IS_PENDING, 1)
      }
      val resolver = context.contentResolver
      val mediaUri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
      if (mediaUri != null) {
        val wrote = runCatching {
          resolver.openOutputStream(mediaUri)?.use { out: OutputStream ->
            check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, out))
            out.flush()
          } ?: error("Failed to open MediaStore stream")
          values.clear()
          values.put(MediaStore.Images.Media.IS_PENDING, 0)
          resolver.update(mediaUri, values, null, null)
        }.isSuccess

        if (wrote) {
          return@runCatching DsaExportedImageResult(
            fileName = fileName,
            contentUri = mediaUri,
            locationLabel = "Saved to Pictures/PBrain/$fileName",
            savedToGallery = true
          )
        } else {
          runCatching { resolver.delete(mediaUri, null, null) }
        }
      }
    }

    val appExportDir = File(context.filesDir, "graph_exports").apply { mkdirs() }
    val appFile = File(appExportDir, fileName)
    FileOutputStream(appFile).use { stream ->
      check(bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream))
      stream.flush()
    }
    val resolvedUri = createShareableImageUri(context, bitmap, fileNameBase).getOrNull()
      ?: Uri.fromFile(appFile)
    DsaExportedImageResult(
      fileName = fileName,
      contentUri = resolvedUri,
      locationLabel = "Saved to app exports: $fileName",
      savedToGallery = false
    )
  }

  fun launchShareImageIntent(context: Context, contentUri: Uri, title: String) {
    val shareIntent = Intent(Intent.ACTION_SEND).apply {
      type = "image/png"
      putExtra(Intent.EXTRA_STREAM, contentUri)
      putExtra(Intent.EXTRA_SUBJECT, "$title — Graph Visualization")
      addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val chooser = Intent.createChooser(shareIntent, "Share Graph Snapshot").apply {
      addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
    }
    runCatching { context.startActivity(chooser) }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DsaGraphExportPreviewDialog(
  request: DsaGraphSnapshotRequest,
  onDismiss: () -> Unit
) {
  val context = LocalContext.current
  var exportStatus by remember(request) { mutableStateOf<String?>(null) }
  var exportError by remember(request) { mutableStateOf<String?>(null) }

  val saveAsLauncher = rememberLauncherForActivityResult(
    contract = ActivityResultContracts.CreateDocument("image/png")
  ) { targetUri ->
    if (targetUri != null) {
      DsaGraphImageExporter.saveSnapshotPngToUri(
        bitmap = request.bitmap,
        uri = targetUri,
        contentResolver = context.contentResolver
      ).onSuccess {
        exportError = null
        exportStatus = "Exported PNG to selected folder."
      }.onFailure { err ->
        exportError = err.message ?: "Unable to export image."
      }
    }
  }

  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false)
  ) {
    Card(
      shape = RoundedCornerShape(18.dp),
      colors = CardDefaults.cardColors(containerColor = Color.White),
      border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
      modifier = Modifier
        .fillMaxWidth(0.94f)
        .padding(vertical = 16.dp)
        .testTag("dsa_graph_export_dialog")
    ) {
      Column(
        modifier = Modifier
          .fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
          ) {
            Surface(
              shape = RoundedCornerShape(10.dp),
              color = Color(0xFFEFF6FF),
              modifier = Modifier.size(36.dp)
            ) {
              Box(contentAlignment = Alignment.Center) {
                Icon(
                  imageVector = Icons.Default.Image,
                  contentDescription = null,
                  tint = Color(0xFF2563EB),
                  modifier = Modifier.size(20.dp)
                )
              }
            }
            Column {
              Text(
                text = "Export Graph Snapshot (PNG)",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFF0F172A)
              )
              Text(
                text = "${request.title} • ${request.subtitle}",
                fontSize = 11.5.sp,
                color = Color(0xFF475569)
              )
            }
          }

          IconButton(
            onClick = onDismiss,
            modifier = Modifier
              .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
              .testTag("dsa_graph_export_close_btn")
          ) {
            Icon(
              imageVector = Icons.Default.Close,
              contentDescription = "Close export dialog",
              tint = Color(0xFF475569)
            )
          }
        }

        // Captured Snapshot Preview
        Surface(
          shape = RoundedCornerShape(12.dp),
          color = Color(0xFFF8FAFC),
          border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
          modifier = Modifier.fillMaxWidth()
        ) {
          Image(
            bitmap = request.bitmap.asImageBitmap(),
            contentDescription = "Captured graph visualization and final result snapshot",
            contentScale = ContentScale.Fit,
            modifier = Modifier
              .fillMaxWidth()
              .aspectRatio(request.bitmap.width.toFloat() / request.bitmap.height.toFloat())
              .testTag("dsa_graph_export_preview_image")
          )
        }

        if (exportStatus != null) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFECFDF5),
            border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
            modifier = Modifier
              .fillMaxWidth()
              .semantics(mergeDescendants = true) {}
              .testTag("dsa_graph_export_status")
          ) {
            Row(
              modifier = Modifier.padding(10.dp),
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
              Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF059669),
                modifier = Modifier.size(18.dp)
              )
              Text(
                text = exportStatus.orEmpty(),
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF065F46)
              )
            }
          }
        }

        if (exportError != null) {
          Surface(
            shape = RoundedCornerShape(10.dp),
            color = Color(0xFFFFF1F2),
            border = BorderStroke(1.dp, Color(0xFFFECDD3)),
            modifier = Modifier.fillMaxWidth()
          ) {
            Text(
              text = exportError.orEmpty(),
              fontSize = 12.sp,
              color = Color(0xFF9F1239),
              modifier = Modifier.padding(10.dp)
            )
          }
        }

        FlowRow(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
          Button(
            onClick = {
              DsaGraphImageExporter.saveSnapshotImage(
                context = context,
                bitmap = request.bitmap,
                fileNameBase = request.suggestedFileName
              ).onSuccess { saved ->
                exportError = null
                exportStatus = saved.locationLabel
              }.onFailure { err ->
                exportError = err.message ?: "Unable to save image."
              }
            },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_graph_export_save_btn")
          ) {
            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Save Image", fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
          }

          OutlinedButton(
            onClick = {
              saveAsLauncher.launch(DsaGraphImageExporter.buildDefaultFileName(request.suggestedFileName))
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_graph_export_save_as_btn")
          ) {
            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Save As...", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
          }

          OutlinedButton(
            onClick = {
              DsaGraphImageExporter.createShareableImageUri(
                context = context,
                bitmap = request.bitmap,
                fileNameBase = request.suggestedFileName
              ).onSuccess { uri ->
                exportError = null
                exportStatus = "Ready to share PNG snapshot."
                DsaGraphImageExporter.launchShareImageIntent(context, uri, request.title)
              }.onFailure { err ->
                exportError = err.message ?: "Unable to share image."
              }
            },
            shape = RoundedCornerShape(10.dp),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .testTag("dsa_graph_export_share_btn")
          ) {
            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text("Share", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
          }
        }
      }
    }
  }
}
