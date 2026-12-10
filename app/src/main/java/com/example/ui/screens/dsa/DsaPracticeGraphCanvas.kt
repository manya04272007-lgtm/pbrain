package com.example.ui.screens.dsa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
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
import androidx.compose.material.icons.filled.AccountTree
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.FastForward
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.dsa.DsaAdjacencyGraphParser
import com.example.data.dsa.DsaGraphAlgorithmEngine
import com.example.data.dsa.DsaGraphAlgorithmTrace
import com.example.data.dsa.DsaGraphLayoutMode
import com.example.data.dsa.DsaGraphTraceStep
import com.example.data.dsa.DsaParsedPracticeGraph
import com.example.data.dsa.DsaPracticeGraphEdge
import com.example.data.dsa.DsaPracticeGraphNode
import com.example.data.dsa.DsaPracticeGraphResult
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin

private val GraphCardBg = Color(0xFFFFFFFF)
private val GraphSurfaceMuted = Color(0xFFF8FAFC)
private val GraphBorder = Color(0xFFE2E8F0)
private val GraphTextPrimary = Color(0xFF0F172A)
private val GraphTextSecondary = Color(0xFF475569)
private val GraphPrimaryBlue = Color(0xFF2563EB)
private val GraphPrimaryBlueTint = Color(0xFFEFF6FF)
private val GraphNeighborGreen = Color(0xFF059669)
private val GraphNeighborGreenTint = Color(0xFFECFDF5)
private val GraphEdgeNeutral = Color(0xFF64748B)
private val GraphEdgeDimmed = Color(0xFFCBD5E1)
private val GraphAlgoHighlightedGreen = Color(0xFF059669)
private val GraphAlgoHighlightedTint = Color(0xFFECFDF5)
private val GraphAlgoCandidateAmber = Color(0xFFD97706)
private val GraphAlgoCandidateTint = Color(0xFFFFFBEB)
private val GraphAlgoRejectedRose = Color(0xFFE11D48)

private val ComponentPalette = listOf(
  Color(0xFF2563EB), // Cobalt
  Color(0xFF059669), // Emerald
  Color(0xFF7C3AED), // Violet
  Color(0xFFD97706), // Amber
  Color(0xFF0891B2)  // Cyan
)

@Composable
fun DsaPracticeGraphCanvas(
  graphResult: DsaPracticeGraphResult,
  isCodeRunning: Boolean,
  hasRunCode: Boolean,
  isWideLayout: Boolean = false,
  modifier: Modifier = Modifier
) {
  when {
    isCodeRunning -> GraphLoadingCard(modifier = modifier)
    graphResult is DsaPracticeGraphResult.Error -> GraphErrorCard(
      message = graphResult.message,
      hint = graphResult.hint,
      modifier = modifier
    )
    graphResult is DsaPracticeGraphResult.Empty -> GraphEmptyCard(
      hasRunCode = hasRunCode,
      modifier = modifier
    )
    graphResult is DsaPracticeGraphResult.Success -> InteractiveGraphDiagramCard(
      graph = graphResult.graph,
      isWideLayout = isWideLayout,
      modifier = modifier
    )
  }
}

@Composable
private fun GraphLoadingCard(modifier: Modifier = Modifier) {
  Card(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = GraphCardBg),
    border = BorderStroke(1.dp, GraphBorder),
    modifier = modifier
      .fillMaxWidth()
      .testTag("dsa_graph_loading_card")
  ) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(18.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      CircularProgressIndicator(
        color = GraphPrimaryBlue,
        strokeWidth = 2.5.dp,
        modifier = Modifier.size(22.dp)
      )
      Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
          text = "Rendering Graph Diagram...",
          fontSize = 13.5.sp,
          fontWeight = FontWeight.Bold,
          color = GraphTextPrimary
        )
        Text(
          text = "Parsing Adjacency List nodes and edges from stdout.",
          fontSize = 12.sp,
          color = GraphTextSecondary
        )
      }
    }
  }
}

@Composable
private fun GraphEmptyCard(
  hasRunCode: Boolean,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = GraphCardBg),
    border = BorderStroke(1.dp, GraphBorder),
    modifier = modifier
      .fillMaxWidth()
      .testTag("dsa_graph_empty_card")
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Surface(
          shape = CircleShape,
          color = GraphPrimaryBlueTint,
          modifier = Modifier.size(34.dp)
        ) {
          Box(contentAlignment = Alignment.Center) {
            Icon(
              imageVector = Icons.Default.Hub,
              contentDescription = "Graph Diagram",
              tint = GraphPrimaryBlue,
              modifier = Modifier.size(18.dp)
            )
          }
        }
        Column {
          Text(
            text = if (hasRunCode) "No Adjacency List Graph Detected" else "Interactive Graph Diagram",
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = GraphTextPrimary
          )
          Text(
            text = if (hasRunCode) {
              "Output did not match arrow-format lines (such as A -> B C)."
            } else {
              "Execute any Graph program printing an Adjacency List to plot nodes & edges."
            },
            fontSize = 12.sp,
            color = GraphTextSecondary
          )
        }
      }

      Surface(
        shape = RoundedCornerShape(10.dp),
        color = GraphSurfaceMuted,
        border = BorderStroke(1.dp, GraphBorder),
        modifier = Modifier.fillMaxWidth()
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
          Text(
            text = "Supported Arrow Formats:",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = GraphTextPrimary
          )
          Text(
            text = "A -> B C\nB -> A D\nC -> None\nD -> B(4) C(2)",
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            lineHeight = 18.sp,
            color = GraphPrimaryBlue
          )
        }
      }
    }
  }
}

@Composable
private fun GraphErrorCard(
  message: String,
  hint: String,
  modifier: Modifier = Modifier
) {
  Card(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = GraphCardBg),
    border = BorderStroke(1.dp, Color(0xFFF59E0B)),
    modifier = modifier
      .fillMaxWidth()
      .testTag("dsa_graph_error_card")
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
      ) {
        Icon(
          imageVector = Icons.Default.Warning,
          contentDescription = "Graph Render Warning",
          tint = Color(0xFFD97706),
          modifier = Modifier.size(20.dp)
        )
        Text(
          text = "Unable to Render Graph Diagram",
          fontSize = 14.sp,
          fontWeight = FontWeight.Bold,
          color = GraphTextPrimary
        )
      }
      Text(
        text = message,
        fontSize = 12.5.sp,
        lineHeight = 18.sp,
        color = Color(0xFF92400E)
      )
      Surface(
        shape = RoundedCornerShape(8.dp),
        color = Color(0xFFFFFBEB),
        border = BorderStroke(1.dp, Color(0xFFFDE68A)),
        modifier = Modifier.fillMaxWidth()
      ) {
        Text(
          text = hint,
          fontSize = 12.sp,
          lineHeight = 17.sp,
          color = GraphTextSecondary,
          modifier = Modifier.padding(10.dp)
        )
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun InteractiveGraphDiagramCard(
  graph: DsaParsedPracticeGraph,
  isWideLayout: Boolean,
  modifier: Modifier = Modifier
) {
  var layoutMode by remember(graph) { mutableStateOf(DsaGraphLayoutMode.CIRCULAR) }
  var selectedNodeId by remember(graph) { mutableStateOf<String?>(null) }
  var zoomScale by remember(graph) { mutableFloatStateOf(1f) }
  var panOffset by remember(graph) { mutableStateOf(Offset.Zero) }
  var canvasSizePx by remember { mutableStateOf(IntSize.Zero) }

  val trace = graph.algorithmTrace
  var traceStepIndex by remember(graph) { mutableIntStateOf(0) }
  var isTracePlaying by remember(graph) { mutableStateOf(false) }
  var showFinalResult by remember(graph) { mutableStateOf(false) }
  var exportRequest by remember(graph) { mutableStateOf<DsaGraphSnapshotRequest?>(null) }

  LaunchedEffect(graph) {
    selectedNodeId = null
    zoomScale = 1f
    panOffset = Offset.Zero
    traceStepIndex = 0
    isTracePlaying = false
    showFinalResult = false
  }

  LaunchedEffect(isTracePlaying, trace) {
    if (!isTracePlaying || trace == null || trace.steps.isEmpty()) return@LaunchedEffect
    showFinalResult = false
    if (traceStepIndex >= trace.steps.lastIndex) {
      traceStepIndex = 0
    }
    while (isTracePlaying && traceStepIndex < trace.steps.lastIndex) {
      delay(950L)
      if (!isTracePlaying) break
      traceStepIndex = (traceStepIndex + 1).coerceAtMost(trace.steps.lastIndex)
    }
    isTracePlaying = false
  }

  val currentStep: DsaGraphTraceStep? = remember(trace, traceStepIndex) {
    if (trace == null || trace.steps.isEmpty()) null
    else trace.steps[traceStepIndex.coerceIn(0, trace.steps.lastIndex)]
  }

  val activeHighlightedEdges = remember(trace, showFinalResult, currentStep) {
    when {
      trace == null -> emptySet()
      showFinalResult -> trace.finalEdgeKeys
      else -> currentStep?.highlightedEdgeKeys.orEmpty()
    }
  }
  val activeCandidateEdge = remember(trace, showFinalResult, currentStep) {
    if (trace != null && !showFinalResult) currentStep?.candidateEdgeKey else null
  }
  val activeRejectedEdges = remember(trace, showFinalResult, currentStep) {
    if (trace != null && !showFinalResult) currentStep?.rejectedEdgeKeys.orEmpty() else emptySet()
  }
  val activeStepNodeIds = remember(trace, showFinalResult, currentStep) {
    if (trace != null && !showFinalResult) currentStep?.activeNodeIds.orEmpty() else emptySet()
  }
  val activeVisitedNodeIds = remember(trace, showFinalResult, currentStep) {
    when {
      trace == null -> emptySet()
      showFinalResult -> trace.finalNodeBadges.keys
      else -> currentStep?.visitedNodeIds.orEmpty()
    }
  }
  val activeNodeBadges = remember(trace, showFinalResult, currentStep) {
    when {
      trace == null -> emptyMap()
      showFinalResult -> trace.finalNodeBadges
      else -> currentStep?.nodeBadges.orEmpty()
    }
  }

  val layoutPoints = remember(graph, layoutMode) {
    DsaAdjacencyGraphParser.computeLayout(graph, layoutMode)
  }

  val nodeById = remember(graph) { graph.nodes.associateBy { it.id } }
  val selectedNode = selectedNodeId?.let { nodeById[it] }
  val highlightedNeighbors = remember(graph, selectedNodeId) {
    if (selectedNodeId == null) {
      emptySet()
    } else {
      graph.edges
        .filter { it.from == selectedNodeId || it.to == selectedNodeId }
        .flatMap { listOf(it.from, it.to) }
        .toSet()
    }
  }

  val edgePairDirections = remember(graph) {
    graph.edges.map { it.from to it.to }.toSet()
  }

  val textMeasurer = rememberTextMeasurer()

  Card(
    shape = RoundedCornerShape(12.dp),
    colors = CardDefaults.cardColors(containerColor = GraphCardBg),
    border = BorderStroke(1.dp, GraphBorder),
    modifier = modifier
      .fillMaxWidth()
      .testTag("dsa_practice_graph_card")
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
      // 1. Clean White Header + Structural Metadata Pills
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Row(
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
          Icon(
            imageVector = Icons.Default.AccountTree,
            contentDescription = "Graph Diagram",
            tint = GraphPrimaryBlue,
            modifier = Modifier.size(18.dp)
          )
          Text(
            text = "Graph Diagram",
            fontSize = 14.sp,
            fontWeight = FontWeight.ExtraBold,
            color = GraphTextPrimary
          )
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = GraphSurfaceMuted,
          border = BorderStroke(1.dp, GraphBorder)
        ) {
          Text(
            text = "${graph.nodes.size} Nodes • ${graph.edges.size} Edges",
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = GraphTextPrimary,
            modifier = Modifier
              .padding(horizontal = 8.dp, vertical = 4.dp)
              .testTag("dsa_graph_counts_badge")
          )
        }

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = GraphPrimaryBlueTint,
          border = BorderStroke(1.dp, Color(0xFFBFDBFE))
        ) {
          Text(
            text = graph.structureSummary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1D4ED8),
            modifier = Modifier
              .padding(horizontal = 8.dp, vertical = 4.dp)
              .testTag("dsa_graph_structure_badge")
          )
        }
      }

      // 2. Interactive Controls Strip (Layout Toggle + Zoom + Reset)
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        DsaGraphLayoutMode.entries.forEach { mode ->
          val active = layoutMode == mode
          val tagSuffix = mode.name.lowercase()
          Surface(
            shape = RoundedCornerShape(9.dp),
            color = if (active) GraphPrimaryBlueTint else GraphSurfaceMuted,
            border = BorderStroke(1.dp, if (active) GraphPrimaryBlue else GraphBorder),
            modifier = Modifier
              .defaultMinSize(minHeight = 48.dp)
              .clip(RoundedCornerShape(9.dp))
              .clickable { layoutMode = mode }
              .testTag("dsa_graph_layout_$tagSuffix")
          ) {
            Box(
              contentAlignment = Alignment.Center,
              modifier = Modifier.padding(horizontal = 11.dp, vertical = 8.dp)
            ) {
              Text(
                text = mode.label,
                fontSize = 11.5.sp,
                fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                color = if (active) GraphPrimaryBlue else GraphTextSecondary
              )
            }
          }
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Zoom Out
        Surface(
          shape = RoundedCornerShape(9.dp),
          color = GraphSurfaceMuted,
          border = BorderStroke(1.dp, GraphBorder),
          modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(9.dp))
            .clickable { zoomScale = (zoomScale - 0.25f).coerceIn(0.6f, 2.5f) }
            .testTag("dsa_graph_zoom_out")
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Icon(
              imageVector = Icons.Default.Remove,
              contentDescription = "Zoom out graph",
              tint = GraphTextPrimary,
              modifier = Modifier.size(16.dp)
            )
          }
        }

        Text(
          text = "${(zoomScale * 100).roundToInt()}%",
          fontFamily = FontFamily.Monospace,
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Bold,
          color = GraphTextPrimary,
          modifier = Modifier
            .padding(horizontal = 4.dp)
            .testTag("dsa_graph_zoom_label")
        )

        // Zoom In
        Surface(
          shape = RoundedCornerShape(9.dp),
          color = GraphSurfaceMuted,
          border = BorderStroke(1.dp, GraphBorder),
          modifier = Modifier
            .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
            .clip(RoundedCornerShape(9.dp))
            .clickable { zoomScale = (zoomScale + 0.25f).coerceIn(0.6f, 2.5f) }
            .testTag("dsa_graph_zoom_in")
        ) {
          Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
            Icon(
              imageVector = Icons.Default.Add,
              contentDescription = "Zoom in graph",
              tint = GraphTextPrimary,
              modifier = Modifier.size(16.dp)
            )
          }
        }

        // Reset View
        Surface(
          shape = RoundedCornerShape(9.dp),
          color = GraphSurfaceMuted,
          border = BorderStroke(1.dp, GraphBorder),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(9.dp))
            .clickable {
              layoutMode = DsaGraphLayoutMode.CIRCULAR
              zoomScale = 1f
              panOffset = Offset.Zero
              selectedNodeId = null
              traceStepIndex = 0
              isTracePlaying = false
              showFinalResult = false
            }
            .testTag("dsa_graph_reset_btn")
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Refresh,
              contentDescription = "Reset graph view",
              tint = GraphPrimaryBlue,
              modifier = Modifier.size(15.dp)
            )
            Text(
              text = "Reset",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = GraphPrimaryBlue
            )
          }
        }

        // Export PNG Snapshot
        Surface(
          shape = RoundedCornerShape(9.dp),
          color = GraphAlgoHighlightedTint,
          border = BorderStroke(1.dp, GraphAlgoHighlightedGreen),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(9.dp))
            .clickable {
              isTracePlaying = false
              val stepTitle = when {
                trace == null -> "Adjacency Graph Structure"
                showFinalResult -> "Final Result View"
                currentStep != null -> "Step ${traceStepIndex + 1}/${trace.steps.size}: ${currentStep.title}"
                else -> "Graph Trace"
              }
              val stepDesc = when {
                trace == null -> graph.structureSummary
                showFinalResult -> trace.summaryBanner
                currentStep != null -> currentStep.explanation
                else -> graph.structureSummary
              }
              val selectedEdgeStrKeys = graph.edges
                .filter { DsaGraphAlgorithmEngine.matchesEdgeKey(it.from, it.to, it.isDirected, activeHighlightedEdges) }
                .map { "${it.from}->${it.to}" }
                .toSet()
              val candidateEdgeStrKey = graph.edges
                .firstOrNull { DsaGraphAlgorithmEngine.matchesSingleEdgeKey(it.from, it.to, it.isDirected, activeCandidateEdge) }
                ?.let { "${it.from}->${it.to}" }
              val rejectedEdgeStrKeys = graph.edges
                .filter { DsaGraphAlgorithmEngine.matchesEdgeKey(it.from, it.to, it.isDirected, activeRejectedEdges) }
                .map { "${it.from}->${it.to}" }
                .toSet()

              val snapshot = DsaGraphImageExporter.renderPracticeGraphSnapshot(
                title = trace?.algorithmKind?.label ?: "DSA Graph Diagram",
                graph = graph,
                points = layoutPoints,
                activeNodeIds = activeStepNodeIds,
                visitedNodeIds = activeVisitedNodeIds,
                selectedEdgeKeys = selectedEdgeStrKeys,
                candidateEdgeKey = candidateEdgeStrKey,
                rejectedEdgeKeys = rejectedEdgeStrKeys,
                nodeBadges = activeNodeBadges,
                stepHeader = stepTitle,
                stepDescription = stepDesc,
                resultTitle = trace?.let { "${it.algorithmKind.label} Final Result" } ?: "Graph Structure Summary",
                resultSummary = trace?.summaryBanner ?: graph.structureSummary
              )
              exportRequest = DsaGraphSnapshotRequest(
                title = trace?.algorithmKind?.label ?: "Graph Diagram",
                subtitle = stepTitle,
                suggestedFileName = "dsa_graph_snapshot",
                bitmap = snapshot
              )
            }
            .testTag("dsa_practice_graph_export_btn")
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
          ) {
            Icon(
              imageVector = Icons.Default.Image,
              contentDescription = "Export graph diagram as PNG",
              tint = GraphAlgoHighlightedGreen,
              modifier = Modifier.size(15.dp)
            )
            Text(
              text = "Export PNG",
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = GraphAlgoHighlightedGreen
            )
          }
        }
      }

      // 3. Clean Pure-White Interactive Canvas
      Box(
        modifier = Modifier
          .fillMaxWidth()
          .height(if (isWideLayout) 340.dp else 285.dp)
          .clip(RoundedCornerShape(12.dp))
          .background(GraphCardBg)
          .border(1.dp, GraphBorder, RoundedCornerShape(12.dp))
          .clipToBounds()
          .onSizeChanged { canvasSizePx = it }
          .pointerInput(graph) {
            detectTransformGestures { _, pan, zoom, _ ->
              val nextZoom = (zoomScale * zoom).coerceIn(0.6f, 2.5f)
              val maxPanX = (size.width * 0.65f)
              val maxPanY = (size.height * 0.65f)
              zoomScale = nextZoom
              panOffset = Offset(
                x = (panOffset.x + pan.x).coerceIn(-maxPanX, maxPanX),
                y = (panOffset.y + pan.y).coerceIn(-maxPanY, maxPanY)
              )
            }
          }
      ) {
        Canvas(
          modifier = Modifier
            .fillMaxSize()
            .semantics {
              contentDescription = "Graph diagram with ${graph.nodes.size} circular nodes and ${graph.edges.size} edges"
            }
            .testTag("dsa_graph_canvas")
            .pointerInput(graph, layoutPoints) {
              detectTapGestures { tapOffset ->
                val w = size.width.toFloat()
                val h = size.height.toFloat()
                if (w <= 0f || h <= 0f) return@detectTapGestures

                val nodeRadius = computeNodeRadiusPx(
                  widthPx = w,
                  heightPx = h,
                  nodeCount = graph.nodes.size,
                  zoomScale = zoomScale,
                  densityScale = density
                )
                val hitThreshold = (nodeRadius * 1.75f).coerceAtLeast(32f * density)

                var closestId: String? = null
                var closestDist = Float.MAX_VALUE
                for (node in graph.nodes) {
                  val pt = layoutPoints[node.id] ?: continue
                  val center = toScreenOffset(
                    xFraction = pt.xFraction,
                    yFraction = pt.yFraction,
                    widthPx = w,
                    heightPx = h,
                    zoomScale = zoomScale,
                    panOffset = panOffset
                  )
                  val dist = hypot(tapOffset.x - center.x, tapOffset.y - center.y)
                  if (dist <= hitThreshold && dist < closestDist) {
                    closestDist = dist
                    closestId = node.id
                  }
                }
                selectedNodeId = if (closestId != null && closestId == selectedNodeId) {
                  null
                } else {
                  closestId
                }
              }
            }
        ) {
          drawWhiteDotGrid()

          val w = size.width
          val h = size.height
          val nodeRadius = computeNodeRadiusPx(
            widthPx = w,
            heightPx = h,
            nodeCount = graph.nodes.size,
            zoomScale = zoomScale,
            densityScale = density
          )

          val screenCenters = HashMap<String, Offset>(graph.nodes.size)
          for (node in graph.nodes) {
            val pt = layoutPoints[node.id] ?: continue
            screenCenters[node.id] = toScreenOffset(
              xFraction = pt.xFraction,
              yFraction = pt.yFraction,
              widthPx = w,
              heightPx = h,
              zoomScale = zoomScale,
              panOffset = panOffset
            )
          }

          // Draw edges first (behind circular nodes)
          for (edge in graph.edges) {
            val fromCenter = screenCenters[edge.from] ?: continue
            val toCenter = screenCenters[edge.to] ?: continue
            val isIncident = selectedNodeId != null &&
              (edge.from == selectedNodeId || edge.to == selectedNodeId)
            val isCandidate = !edge.isSelfLoop && DsaGraphAlgorithmEngine.matchesSingleEdgeKey(
              from = edge.from,
              to = edge.to,
              isDirected = graph.isDirected,
              key = activeCandidateEdge
            )
            val isRejected = !edge.isSelfLoop && DsaGraphAlgorithmEngine.matchesEdgeKey(
              from = edge.from,
              to = edge.to,
              isDirected = graph.isDirected,
              keys = activeRejectedEdges
            )
            val isAlgoHighlighted = !edge.isSelfLoop && DsaGraphAlgorithmEngine.matchesEdgeKey(
              from = edge.from,
              to = edge.to,
              isDirected = graph.isDirected,
              keys = activeHighlightedEdges
            )

            val edgeColor = when {
              isIncident -> GraphPrimaryBlue
              isCandidate -> GraphAlgoCandidateAmber
              isRejected -> GraphAlgoRejectedRose
              isAlgoHighlighted -> GraphAlgoHighlightedGreen
              selectedNodeId != null -> GraphEdgeDimmed
              trace != null -> GraphEdgeNeutral.copy(alpha = 0.55f)
              else -> GraphEdgeNeutral
            }
            val strokeWidthPx = when {
              isIncident -> 3.2.dp.toPx()
              isCandidate -> 3.6.dp.toPx()
              isAlgoHighlighted -> 3.5.dp.toPx()
              isRejected -> 2.2.dp.toPx()
              selectedNodeId != null -> 1.4.dp.toPx()
              trace != null -> 1.8.dp.toPx()
              else -> 2.1.dp.toPx()
            }

            if (edge.isSelfLoop) {
              drawSelfLoopEdge(
                center = fromCenter,
                nodeRadius = nodeRadius,
                edgeColor = edgeColor,
                strokeWidthPx = strokeWidthPx,
                weight = edge.weight,
                textMeasurer = textMeasurer
              )
            } else {
              val hasOppositeDirected = edge.isDirected &&
                (edge.to to edge.from) in edgePairDirections
              drawGraphEdge(
                fromCenter = fromCenter,
                toCenter = toCenter,
                nodeRadius = nodeRadius,
                edge = edge,
                curveOffsetMultiplier = if (hasOppositeDirected) 1f else 0f,
                edgeColor = edgeColor,
                strokeWidthPx = strokeWidthPx,
                isDashed = isRejected && !isAlgoHighlighted && !isCandidate,
                textMeasurer = textMeasurer
              )
            }
          }

          // Draw circular nodes on top
          for (node in graph.nodes) {
            val center = screenCenters[node.id] ?: continue
            val isSelected = node.id == selectedNodeId
            val isNeighbor = node.id != selectedNodeId && node.id in highlightedNeighbors
            val isStepActive = node.id in activeStepNodeIds
            val isStepVisited = node.id in activeVisitedNodeIds
            val isDimmed = selectedNodeId != null && !isSelected && !isNeighbor
            val compAccent = ComponentPalette[node.componentIndex % ComponentPalette.size]

            drawCircularVertex(
              node = node,
              center = center,
              radius = nodeRadius,
              isSelected = isSelected,
              isNeighbor = isNeighbor,
              isStepActive = isStepActive,
              isStepVisited = isStepVisited,
              isDimmed = isDimmed,
              accentColor = compAccent,
              badgeText = activeNodeBadges[node.id],
              textMeasurer = textMeasurer
            )
          }
        }
      }

      // 3.5 Algorithm Step Trace Playback & Highlight Controls (when Dijkstra/Kruskal/Prim/Topo/Bellman-Ford detected)
      if (trace != null) {
        AlgorithmTraceControlCard(
          trace = trace,
          currentStep = currentStep,
          stepIndex = traceStepIndex,
          isPlaying = isTracePlaying,
          showFinalResult = showFinalResult,
          onToggleFinalResult = {
            isTracePlaying = false
            showFinalResult = !showFinalResult
          },
          onPrev = {
            isTracePlaying = false
            showFinalResult = false
            traceStepIndex = (traceStepIndex - 1).coerceAtLeast(0)
          },
          onPlayPause = {
            showFinalResult = false
            isTracePlaying = !isTracePlaying
          },
          onNext = {
            isTracePlaying = false
            showFinalResult = false
            traceStepIndex = (traceStepIndex + 1).coerceAtMost((trace.steps.size - 1).coerceAtLeast(0))
          },
          onResetTrace = {
            isTracePlaying = false
            showFinalResult = false
            traceStepIndex = 0
          }
        )
      }

      // 4. Node Inspection Strip (white/light surface showing vertex degree & connections)
      Surface(
        shape = RoundedCornerShape(10.dp),
        color = GraphSurfaceMuted,
        border = BorderStroke(1.dp, if (selectedNode != null) GraphPrimaryBlue.copy(alpha = 0.45f) else GraphBorder),
        modifier = Modifier
          .fillMaxWidth()
          .semantics(mergeDescendants = true) {}
          .testTag("dsa_graph_node_inspector")
      ) {
        if (selectedNode != null) {
          FlowRow(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 9.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
          ) {
            Surface(
              shape = RoundedCornerShape(6.dp),
              color = GraphPrimaryBlue
            ) {
              Text(
                text = "Node ${selectedNode.label}",
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
              )
            }
            Text(
              text = if (selectedNode.outNeighbors.isEmpty()) {
                "Outgoing: None (Sink)"
              } else {
                "Adjacency: ${selectedNode.label} -> ${selectedNode.outNeighbors.joinToString(", ")}"
              },
              fontFamily = FontFamily.Monospace,
              fontSize = 11.5.sp,
              fontWeight = FontWeight.SemiBold,
              color = GraphTextPrimary,
              modifier = Modifier.align(Alignment.CenterVertically)
            )
            Text(
              text = "In: ${selectedNode.inDegree} • Out: ${selectedNode.outDegree}",
              fontSize = 11.sp,
              fontWeight = FontWeight.Medium,
              color = GraphTextSecondary,
              modifier = Modifier.align(Alignment.CenterVertically)
            )
          }
        } else {
          Row(
            modifier = Modifier
              .fillMaxWidth()
              .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
          ) {
            Box(
              modifier = Modifier
                .size(10.dp)
                .background(Color.White, CircleShape)
                .border(2.dp, GraphPrimaryBlue, CircleShape)
            )
            Text(
              text = "Tap any circular node to inspect edges • Drag to pan or pinch to zoom",
              fontSize = 11.5.sp,
              color = GraphTextSecondary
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

private fun toScreenOffset(
  xFraction: Float,
  yFraction: Float,
  widthPx: Float,
  heightPx: Float,
  zoomScale: Float,
  panOffset: Offset
): Offset {
  val cx = widthPx / 2f
  val cy = heightPx / 2f
  val baseX = xFraction * widthPx
  val baseY = yFraction * heightPx
  return Offset(
    x = cx + (baseX - cx) * zoomScale + panOffset.x,
    y = cy + (baseY - cy) * zoomScale + panOffset.y
  )
}

private fun computeNodeRadiusPx(
  widthPx: Float,
  heightPx: Float,
  nodeCount: Int,
  zoomScale: Float,
  densityScale: Float
): Float {
  val minDim = min(widthPx, heightPx)
  val baseFraction = when {
    nodeCount <= 6 -> 0.088f
    nodeCount <= 12 -> 0.072f
    nodeCount <= 22 -> 0.056f
    else -> 0.044f
  }
  val scaled = minDim * baseFraction * zoomScale.coerceIn(0.8f, 1.35f)
  return scaled.coerceIn(14f * densityScale, 30f * densityScale)
}

private fun DrawScope.drawWhiteDotGrid() {
  val step = 22.dp.toPx()
  val dotRadius = 1.1.dp.toPx()
  val dotColor = Color(0xFFE2E8F0)
  var x = step
  while (x < size.width) {
    var y = step
    while (y < size.height) {
      drawCircle(color = dotColor, radius = dotRadius, center = Offset(x, y))
      y += step
    }
    x += step
  }
}

private fun DrawScope.drawGraphEdge(
  fromCenter: Offset,
  toCenter: Offset,
  nodeRadius: Float,
  edge: DsaPracticeGraphEdge,
  curveOffsetMultiplier: Float,
  edgeColor: Color,
  strokeWidthPx: Float,
  isDashed: Boolean = false,
  textMeasurer: TextMeasurer
) {
  val dx = toCenter.x - fromCenter.x
  val dy = toCenter.y - fromCenter.y
  val dist = hypot(dx, dy)
  if (dist < nodeRadius * 1.4f) return

  val ux = dx / dist
  val uy = dy / dist
  val startGap = nodeRadius + 2.dp.toPx()
  val endGap = nodeRadius + if (edge.isDirected) 4.dp.toPx() else 2.dp.toPx()

  val start = Offset(fromCenter.x + ux * startGap, fromCenter.y + uy * startGap)
  val end = Offset(toCenter.x - ux * endGap, toCenter.y - uy * endGap)

  val nx = -uy
  val ny = ux
  val curveAmount = curveOffsetMultiplier * (min(dist * 0.18f, 26.dp.toPx()))
  val mid = Offset((start.x + end.x) / 2f + nx * curveAmount, (start.y + end.y) / 2f + ny * curveAmount)
  val dashEffect = if (isDashed) PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f) else null

  if (curveOffsetMultiplier != 0f) {
    val path = Path().apply {
      moveTo(start.x, start.y)
      quadraticTo(mid.x, mid.y, end.x, end.y)
    }
    drawPath(
      path = path,
      color = edgeColor,
      style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round, pathEffect = dashEffect)
    )
  } else {
    drawLine(
      color = edgeColor,
      start = start,
      end = end,
      strokeWidth = strokeWidthPx,
      cap = StrokeCap.Round,
      pathEffect = dashEffect
    )
  }

  if (edge.isDirected) {
    val tangentAngle = if (curveOffsetMultiplier != 0f) {
      atan2(end.y - mid.y, end.x - mid.x)
    } else {
      atan2(end.y - start.y, end.x - start.x)
    }
    drawArrowHead(tip = end, angleRad = tangentAngle, color = edgeColor)
  }

  if (!edge.weight.isNullOrBlank()) {
    val labelPos = if (curveOffsetMultiplier != 0f) {
      Offset(
        x = 0.25f * start.x + 0.5f * mid.x + 0.25f * end.x,
        y = 0.25f * start.y + 0.5f * mid.y + 0.25f * end.y
      )
    } else {
      Offset((start.x + end.x) / 2f, (start.y + end.y) / 2f)
    }
    drawWeightBadge(
      weightText = edge.weight,
      center = labelPos,
      borderColor = edgeColor,
      textMeasurer = textMeasurer
    )
  }
}

private fun DrawScope.drawSelfLoopEdge(
  center: Offset,
  nodeRadius: Float,
  edgeColor: Color,
  strokeWidthPx: Float,
  weight: String?,
  textMeasurer: TextMeasurer
) {
  val loopRadius = nodeRadius * 0.72f
  val loopCenter = Offset(center.x + nodeRadius * 0.78f, center.y - nodeRadius * 0.78f)
  drawCircle(
    color = edgeColor,
    radius = loopRadius,
    center = loopCenter,
    style = Stroke(width = strokeWidthPx)
  )
  // Arrowhead pointing into top-right edge of node
  val tip = Offset(center.x + nodeRadius * 0.96f, center.y - nodeRadius * 0.28f)
  drawArrowHead(tip = tip, angleRad = (3.0 * PI / 4.0).toFloat(), color = edgeColor)

  if (!weight.isNullOrBlank()) {
    drawWeightBadge(
      weightText = weight,
      center = Offset(loopCenter.x + loopRadius * 0.65f, loopCenter.y - loopRadius * 0.65f),
      borderColor = edgeColor,
      textMeasurer = textMeasurer
    )
  }
}

private fun DrawScope.drawArrowHead(
  tip: Offset,
  angleRad: Float,
  color: Color
) {
  val arrowLen = 9.5.dp.toPx()
  val arrowAngle = 0.44f // ~25 degrees
  val left = Offset(
    x = tip.x - arrowLen * cos(angleRad - arrowAngle),
    y = tip.y - arrowLen * sin(angleRad - arrowAngle)
  )
  val right = Offset(
    x = tip.x - arrowLen * cos(angleRad + arrowAngle),
    y = tip.y - arrowLen * sin(angleRad + arrowAngle)
  )
  val path = Path().apply {
    moveTo(tip.x, tip.y)
    lineTo(left.x, left.y)
    lineTo(right.x, right.y)
    close()
  }
  drawPath(path = path, color = color)
}

private fun DrawScope.drawWeightBadge(
  weightText: String,
  center: Offset,
  borderColor: Color,
  textMeasurer: TextMeasurer
) {
  val measured = textMeasurer.measure(
    text = weightText,
    style = TextStyle(
      fontFamily = FontFamily.Monospace,
      fontSize = 10.sp,
      fontWeight = FontWeight.Bold,
      color = GraphTextPrimary
    ),
    softWrap = false
  )
  val padH = 5.dp.toPx()
  val padV = 2.dp.toPx()
  val boxW = measured.size.width + padH * 2f
  val boxH = measured.size.height + padV * 2f
  val topLeft = Offset(center.x - boxW / 2f, center.y - boxH / 2f)

  drawRoundRect(
    color = Color.White,
    topLeft = topLeft,
    size = Size(boxW, boxH),
    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
  )
  drawRoundRect(
    color = borderColor.copy(alpha = 0.65f),
    topLeft = topLeft,
    size = Size(boxW, boxH),
    cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
    style = Stroke(width = 1.dp.toPx())
  )
  drawText(
    textLayoutResult = measured,
    topLeft = Offset(topLeft.x + padH, topLeft.y + padV)
  )
}

private fun DrawScope.drawCircularVertex(
  node: DsaPracticeGraphNode,
  center: Offset,
  radius: Float,
  isSelected: Boolean,
  isNeighbor: Boolean,
  isStepActive: Boolean,
  isStepVisited: Boolean,
  isDimmed: Boolean,
  accentColor: Color,
  badgeText: String?,
  textMeasurer: TextMeasurer
) {
  when {
    isSelected -> {
      drawCircle(
        color = GraphPrimaryBlue.copy(alpha = 0.22f),
        radius = radius + 5.dp.toPx(),
        center = center
      )
    }
    isStepActive -> {
      drawCircle(
        color = GraphAlgoCandidateAmber.copy(alpha = 0.24f),
        radius = radius + 5.dp.toPx(),
        center = center
      )
    }
    else -> {
      drawCircle(
        color = Color(0xFF0F172A).copy(alpha = if (isDimmed) 0.03f else 0.07f),
        radius = radius + 1.5.dp.toPx(),
        center = Offset(center.x, center.y + 1.5.dp.toPx())
      )
    }
  }

  val fillColor = when {
    isSelected -> GraphPrimaryBlue
    isStepActive -> GraphAlgoCandidateTint
    isStepVisited -> GraphAlgoHighlightedTint
    isNeighbor -> GraphNeighborGreenTint
    else -> Color.White
  }
  val borderColor = when {
    isSelected -> Color(0xFF1D4ED8)
    isStepActive -> GraphAlgoCandidateAmber
    isStepVisited -> GraphAlgoHighlightedGreen
    isNeighbor -> GraphNeighborGreen
    isDimmed -> Color(0xFFCBD5E1)
    else -> accentColor
  }
  val textColor = when {
    isSelected -> Color.White
    isStepActive -> Color(0xFF92400E)
    isStepVisited -> Color(0xFF065F46)
    isNeighbor -> Color(0xFF065F46)
    isDimmed -> Color(0xFF94A3B8)
    else -> GraphTextPrimary
  }

  drawCircle(color = fillColor, radius = radius, center = center)
  drawCircle(
    color = borderColor,
    radius = radius,
    center = center,
    style = Stroke(width = if (isSelected || isNeighbor || isStepActive || isStepVisited) 2.8.dp.toPx() else 2.2.dp.toPx())
  )

  val fontSp = when {
    node.label.length <= 2 -> 13.sp
    node.label.length <= 4 -> 11.sp
    else -> 9.5.sp
  }
  val displayLabel = if (node.label.length > 6) node.label.take(5) + "…" else node.label
  val measured = textMeasurer.measure(
    text = displayLabel,
    style = TextStyle(
      fontSize = fontSp,
      fontWeight = FontWeight.ExtraBold,
      color = textColor
    ),
    softWrap = false
  )
  drawText(
    textLayoutResult = measured,
    topLeft = Offset(
      x = center.x - measured.size.width / 2f,
      y = center.y - measured.size.height / 2f
    )
  )

  if (!badgeText.isNullOrBlank()) {
    val badgeMeasured = textMeasurer.measure(
      text = badgeText,
      style = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontSize = 9.5.sp,
        fontWeight = FontWeight.Bold,
        color = Color(0xFF0F172A)
      ),
      softWrap = false
    )
    val padH = 5.dp.toPx()
    val padV = 1.5.dp.toPx()
    val boxW = badgeMeasured.size.width + padH * 2f
    val boxH = badgeMeasured.size.height + padV * 2f
    val badgeCenterY = (center.y - radius - boxH * 0.65f).coerceAtLeast(boxH * 0.6f)
    val topLeft = Offset(center.x - boxW / 2f, badgeCenterY - boxH / 2f)
    val badgeBg = if (isStepActive) GraphAlgoCandidateTint else Color.White
    val badgeBorder = if (isStepActive) GraphAlgoCandidateAmber else GraphAlgoHighlightedGreen
    drawRoundRect(
      color = badgeBg,
      topLeft = topLeft,
      size = Size(boxW, boxH),
      cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx())
    )
    drawRoundRect(
      color = badgeBorder,
      topLeft = topLeft,
      size = Size(boxW, boxH),
      cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
      style = Stroke(width = 1.dp.toPx())
    )
    drawText(
      textLayoutResult = badgeMeasured,
      topLeft = Offset(topLeft.x + padH, topLeft.y + padV)
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AlgorithmTraceControlCard(
  trace: DsaGraphAlgorithmTrace,
  currentStep: DsaGraphTraceStep?,
  stepIndex: Int,
  isPlaying: Boolean,
  showFinalResult: Boolean,
  onToggleFinalResult: () -> Unit,
  onPrev: () -> Unit,
  onPlayPause: () -> Unit,
  onNext: () -> Unit,
  onResetTrace: () -> Unit
) {
  Surface(
    shape = RoundedCornerShape(12.dp),
    color = GraphSurfaceMuted,
    border = BorderStroke(1.dp, GraphBorder),
    modifier = Modifier
      .fillMaxWidth()
      .testTag("dsa_graph_trace_bar")
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
      FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        Surface(
          shape = RoundedCornerShape(7.dp),
          color = GraphAlgoHighlightedTint,
          border = BorderStroke(1.dp, Color(0xFFA7F3D0))
        ) {
          Text(
            text = trace.algorithmKind.label,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF065F46),
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
          )
        }

        Text(
          text = trace.summaryBanner,
          fontSize = 11.5.sp,
          fontWeight = FontWeight.Bold,
          color = GraphTextPrimary,
          modifier = Modifier.align(Alignment.CenterVertically)
        )
      }

      Row(
        modifier = Modifier
          .fillMaxWidth()
          .horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        TraceControlButton(
          icon = Icons.Default.SkipPrevious,
          contentDescription = "Previous algorithm step",
          enabled = trace.steps.isNotEmpty() && (stepIndex > 0 || showFinalResult),
          onClick = onPrev,
          modifier = Modifier.testTag("dsa_graph_trace_prev")
        )
        TraceControlButton(
          icon = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
          contentDescription = if (isPlaying) "Pause trace" else "Play trace",
          enabled = trace.steps.size > 1,
          highlighted = isPlaying,
          onClick = onPlayPause,
          modifier = Modifier.testTag("dsa_graph_trace_play")
        )
        TraceControlButton(
          icon = Icons.Default.SkipNext,
          contentDescription = "Next algorithm step",
          enabled = trace.steps.isNotEmpty() && (stepIndex < trace.steps.lastIndex || showFinalResult),
          onClick = onNext,
          modifier = Modifier.testTag("dsa_graph_trace_next")
        )
        TraceControlButton(
          icon = Icons.Default.Refresh,
          contentDescription = "Restart algorithm trace",
          enabled = trace.steps.isNotEmpty(),
          onClick = onResetTrace,
          modifier = Modifier.testTag("dsa_graph_trace_reset")
        )

        Spacer(modifier = Modifier.width(4.dp))

        Text(
          text = if (showFinalResult) {
            "Final Result"
          } else {
            "Step ${stepIndex + 1}/${trace.steps.size.coerceAtLeast(1)}"
          },
          fontFamily = FontFamily.Monospace,
          fontSize = 11.sp,
          fontWeight = FontWeight.Bold,
          color = GraphTextPrimary,
          modifier = Modifier
            .padding(horizontal = 4.dp)
            .testTag("dsa_graph_trace_step_label")
        )

        Surface(
          shape = RoundedCornerShape(8.dp),
          color = if (showFinalResult) GraphAlgoHighlightedTint else Color.White,
          border = BorderStroke(
            1.dp,
            if (showFinalResult) GraphAlgoHighlightedGreen else GraphBorder
          ),
          modifier = Modifier
            .defaultMinSize(minHeight = 48.dp)
            .clip(RoundedCornerShape(8.dp))
            .clickable { onToggleFinalResult() }
            .testTag("dsa_graph_trace_mode_toggle")
        ) {
          Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
          ) {
            Text(
              text = if (showFinalResult) "Step Trace" else "Final Result",
              fontSize = 11.sp,
              fontWeight = FontWeight.Bold,
              color = if (showFinalResult) Color(0xFF065F46) else GraphPrimaryBlue
            )
          }
        }
      }

      if (showFinalResult) {
        Text(
          text = "Highlighted in green: final ${trace.algorithmKind.label} edges (${trace.finalEdgeKeys.size} selected).",
          fontSize = 12.sp,
          lineHeight = 17.sp,
          color = GraphTextSecondary,
          modifier = Modifier.testTag("dsa_graph_trace_explanation")
        )
      } else if (currentStep != null) {
        Text(
          text = "${currentStep.title} — ${currentStep.explanation}",
          fontSize = 12.sp,
          lineHeight = 17.sp,
          color = GraphTextPrimary,
          modifier = Modifier.testTag("dsa_graph_trace_explanation")
        )
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
      ) {
        TraceLegendDot(color = GraphAlgoHighlightedGreen, label = "Selected / Path / MST")
        TraceLegendDot(color = GraphAlgoCandidateAmber, label = "Current Step Edge")
        TraceLegendDot(color = GraphAlgoRejectedRose, label = "Skipped / Cycle")
      }
    }
  }
}

@Composable
private fun TraceControlButton(
  icon: androidx.compose.ui.graphics.vector.ImageVector,
  contentDescription: String,
  enabled: Boolean,
  highlighted: Boolean = false,
  onClick: () -> Unit,
  modifier: Modifier = Modifier
) {
  Surface(
    shape = RoundedCornerShape(9.dp),
    color = if (highlighted) GraphPrimaryBlueTint else Color.White,
    border = BorderStroke(
      1.dp,
      when {
        !enabled -> GraphBorder.copy(alpha = 0.55f)
        highlighted -> GraphPrimaryBlue
        else -> GraphBorder
      }
    ),
    modifier = modifier
      .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
      .clip(RoundedCornerShape(9.dp))
      .clickable(enabled = enabled) { onClick() }
  ) {
    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 8.dp)) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = if (enabled) {
          if (highlighted) GraphPrimaryBlue else GraphTextPrimary
        } else {
          GraphEdgeDimmed
        },
        modifier = Modifier.size(18.dp)
      )
    }
  }
}

@Composable
private fun TraceLegendDot(
  color: Color,
  label: String
) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp)
  ) {
    Box(
      modifier = Modifier
        .size(9.dp)
        .background(color, CircleShape)
    )
    Text(
      text = label,
      fontSize = 10.5.sp,
      fontWeight = FontWeight.Medium,
      color = GraphTextSecondary
    )
  }
}
