package com.example.data.dsa

import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

enum class DsaGraphLayoutMode(val label: String) {
  CIRCULAR("Circular"),
  FORCE("Clustered"),
  LAYERED("Layered")
}

data class DsaPracticeGraphNode(
  val id: String,
  val label: String,
  val outNeighbors: List<String>,
  val inDegree: Int,
  val outDegree: Int,
  val componentIndex: Int
)

data class DsaPracticeGraphEdge(
  val from: String,
  val to: String,
  val weight: String? = null,
  val isDirected: Boolean = true,
  val isSelfLoop: Boolean = false
)

data class DsaParsedPracticeGraph(
  val nodes: List<DsaPracticeGraphNode>,
  val edges: List<DsaPracticeGraphEdge>,
  val isDirected: Boolean,
  val isWeighted: Boolean,
  val hasCycles: Boolean,
  val componentCount: Int,
  val structureSummary: String,
  val normalizedLinesCount: Int,
  val algorithmTrace: DsaGraphAlgorithmTrace? = null
)

sealed class DsaPracticeGraphResult {
  data object Empty : DsaPracticeGraphResult()
  data class Success(val graph: DsaParsedPracticeGraph) : DsaPracticeGraphResult()
  data class Error(val message: String, val hint: String) : DsaPracticeGraphResult()
}

data class DsaGraphPoint(
  val xFraction: Float,
  val yFraction: Float
)

object DsaAdjacencyGraphParser {

  private const val MAX_RENDER_NODES = 36
  private const val MAX_RENDER_EDGES = 120
  private val ARROW_REGEX = Regex("""->|=>|→""")
  private val EMPTY_MARKERS = setOf(
    "NONE", "NULL", "NIL", "EMPTY", "NAN", "-", "—", "–", "Ø", "X", "()"
  )
  private val WEIGHTED_PAREN_SPACE = Regex("""([A-Za-z0-9_.\-]+)\s+\(\s*(-?\d+(?:\.\d+)?)\s*\)""")
  private val WEIGHTED_PAREN_TOKEN = Regex("""^([A-Za-z0-9_.\-]+)\(\s*(-?\d+(?:\.\d+)?)\s*\)$""")
  private val WEIGHTED_COLON_TOKEN = Regex("""^([A-Za-z0-9_.\-]+)[:=](-?\d+(?:\.\d+)?)$""")
  private val PAREN_PAIR_TOKEN = Regex("""\(\s*([A-Za-z0-9_.\-]+)\s*,\s*(-?\d+(?:\.\d+)?)\s*\)""")

  private data class RawDirectedEdge(
    val from: String,
    val to: String,
    val weight: String?
  )

  fun parse(
    rawStdout: String,
    preferredAlgorithm: DsaGraphAlgorithmKind = DsaGraphAlgorithmKind.NONE
  ): DsaPracticeGraphResult {
    if (rawStdout.isBlank()) return DsaPracticeGraphResult.Empty

    val lines = rawStdout.replace("\r\n", "\n").lines()
    val arrowLines = lines.map { it.trim() }.filter { line ->
      line.isNotEmpty() && ARROW_REGEX.containsMatchIn(line)
    }
    if (arrowLines.isEmpty()) return DsaPracticeGraphResult.Empty

    val orderedNodeIds = LinkedHashSet<String>()
    val rawEdges = LinkedHashMap<Pair<String, String>, RawDirectedEdge>()
    var parsedRowCount = 0

    for (line in arrowLines) {
      val firstArrow = ARROW_REGEX.find(line) ?: continue
      val lhsRaw = line.substring(0, firstArrow.range.first)
      val rhsRaw = line.substring(firstArrow.range.last + 1)

      val sourceId = cleanVertexToken(lhsRaw) ?: continue
      parsedRowCount++
      orderedNodeIds.add(sourceId)

      val neighbors = parseNeighborsFromRhs(rhsRaw)
      for ((neighborId, weight) in neighbors) {
        orderedNodeIds.add(neighborId)
        val edgeKey = sourceId to neighborId
        val existing = rawEdges[edgeKey]
        if (existing == null || (existing.weight == null && weight != null)) {
          rawEdges[edgeKey] = RawDirectedEdge(sourceId, neighborId, weight)
        }
      }
    }

    if (parsedRowCount == 0 || orderedNodeIds.isEmpty()) {
      return DsaPracticeGraphResult.Error(
        message = "Detected arrow lines, but could not identify valid node labels.",
        hint = "Print each vertex row using arrow syntax such as: A -> B C"
      )
    }

    if (orderedNodeIds.size > MAX_RENDER_NODES || rawEdges.size > MAX_RENDER_EDGES) {
      return DsaPracticeGraphResult.Error(
        message = "Graph output (${orderedNodeIds.size} nodes, ${rawEdges.size} edges) exceeds the $MAX_RENDER_NODES-node visual limit.",
        hint = "Use a smaller sample input (for example 4–12 nodes) to inspect the diagram cleanly."
      )
    }

    val directedEdgeSet = rawEdges.values.toList()
    val edgeLookup = directedEdgeSet.associateBy { it.from to it.to }
    val hasSelfLoop = directedEdgeSet.any { it.from == it.to }

    val allNonSelfUndirectedSymmetric = directedEdgeSet
      .filter { it.from != it.to }
      .all { edge ->
        val rev = edgeLookup[edge.to to edge.from]
        rev != null && (edge.weight == null || rev.weight == null || edge.weight == rev.weight)
      }

    val isDirectedGraph = hasSelfLoop || !allNonSelfUndirectedSymmetric
    val visualEdges = buildVisualEdges(directedEdgeSet, edgeLookup, isDirectedGraph)

    val adjacencyOut = linkedMapOf<String, MutableList<String>>()
    val inDegreeMap = linkedMapOf<String, Int>()
    val undirectedNeighbors = linkedMapOf<String, LinkedHashSet<String>>()
    orderedNodeIds.forEach { id ->
      adjacencyOut[id] = mutableListOf()
      inDegreeMap[id] = 0
      undirectedNeighbors[id] = linkedSetOf()
    }

    directedEdgeSet.forEach { e ->
      adjacencyOut[e.from]?.add(e.to)
      inDegreeMap[e.to] = (inDegreeMap[e.to] ?: 0) + 1
      if (e.from != e.to) {
        undirectedNeighbors[e.from]?.add(e.to)
        undirectedNeighbors[e.to]?.add(e.from)
      }
    }

    val componentMap = computeComponents(orderedNodeIds.toList(), undirectedNeighbors)
    val componentCount = (componentMap.values.maxOrNull() ?: -1) + 1
    val hasCycles = if (isDirectedGraph) {
      detectDirectedCycle(orderedNodeIds.toList(), adjacencyOut)
    } else {
      hasSelfLoop || detectUndirectedCycle(orderedNodeIds.toList(), undirectedNeighbors)
    }
    val isWeighted = directedEdgeSet.any { !it.weight.isNullOrBlank() }

    val nodes = orderedNodeIds.map { id ->
      val outList = adjacencyOut[id].orEmpty().distinct()
      val comp = componentMap[id] ?: 0
      DsaPracticeGraphNode(
        id = id,
        label = id,
        outNeighbors = outList,
        inDegree = inDegreeMap[id] ?: 0,
        outDegree = outList.size,
        componentIndex = comp
      )
    }

    val summaryParts = buildList {
      add(if (isDirectedGraph) "Directed" else "Undirected")
      if (isWeighted) add("Weighted")
      if (hasCycles) add("Cyclic") else if (isDirectedGraph && visualEdges.isNotEmpty()) add("DAG")
      if (componentCount > 1) add("Disconnected ($componentCount parts)")
    }

    val parsedGraph = DsaParsedPracticeGraph(
      nodes = nodes,
      edges = visualEdges,
      isDirected = isDirectedGraph,
      isWeighted = isWeighted,
      hasCycles = hasCycles,
      componentCount = componentCount.coerceAtLeast(1),
      structureSummary = summaryParts.joinToString(" • "),
      normalizedLinesCount = parsedRowCount
    )
    val trace = DsaGraphAlgorithmEngine.buildTrace(
      graph = parsedGraph,
      rawStdout = rawStdout,
      preferredAlgorithm = preferredAlgorithm
    )

    return DsaPracticeGraphResult.Success(
      parsedGraph.copy(algorithmTrace = trace)
    )
  }

  fun computeLayout(
    graph: DsaParsedPracticeGraph,
    mode: DsaGraphLayoutMode
  ): Map<String, DsaGraphPoint> {
    val nodes = graph.nodes
    if (nodes.isEmpty()) return emptyMap()
    if (nodes.size == 1) return mapOf(nodes.first().id to DsaGraphPoint(0.5f, 0.5f))

    return when (mode) {
      DsaGraphLayoutMode.CIRCULAR -> computeCircularLayout(nodes)
      DsaGraphLayoutMode.FORCE -> computeForceLayout(graph)
      DsaGraphLayoutMode.LAYERED -> computeLayeredLayout(graph)
    }
  }

  private fun computeCircularLayout(nodes: List<DsaPracticeGraphNode>): Map<String, DsaGraphPoint> {
    val result = LinkedHashMap<String, DsaGraphPoint>(nodes.size)
    val n = nodes.size
    val radius = when {
      n <= 4 -> 0.30f
      n <= 8 -> 0.34f
      else -> 0.37f
    }
    // Start top-left for 4 nodes (A top-left, B top-right, C bottom-right, D bottom-left) or top for others
    val startAngle = if (n == 4) (-3.0 * PI / 4.0) else (-PI / 2.0)
    nodes.forEachIndexed { idx, node ->
      val angle = startAngle + (2.0 * PI * idx / n)
      val x = (0.5 + radius * cos(angle)).toFloat().coerceIn(0.13f, 0.87f)
      val y = (0.5 + radius * sin(angle)).toFloat().coerceIn(0.14f, 0.86f)
      result[node.id] = DsaGraphPoint(x, y)
    }
    return result
  }

  private fun computeForceLayout(graph: DsaParsedPracticeGraph): Map<String, DsaGraphPoint> {
    val nodes = graph.nodes
    val n = nodes.size
    val xs = FloatArray(n)
    val ys = FloatArray(n)
    val idxById = nodes.mapIndexed { index, node -> node.id to index }.toMap()

    // Seed positions deterministically per connected component on small sub-circles
    val compCount = graph.componentCount.coerceAtLeast(1)
    nodes.forEachIndexed { i, node ->
      val compAngle = (2.0 * PI * node.componentIndex / compCount)
      val compRadius = if (compCount > 1) 0.24 else 0.0
      val localAngle = (-PI / 2.0) + (2.0 * PI * i / n)
      val localR = if (compCount > 1) 0.16 else 0.32
      xs[i] = (0.5 + compRadius * cos(compAngle) + localR * cos(localAngle)).toFloat()
      ys[i] = (0.5 + compRadius * sin(compAngle) + localR * sin(localAngle)).toFloat()
    }

    val k = sqrtSafe(0.45f / n)
    val dispX = FloatArray(n)
    val dispY = FloatArray(n)
    val edgesPairs = graph.edges
      .filter { !it.isSelfLoop }
      .mapNotNull { e ->
        val u = idxById[e.from]
        val v = idxById[e.to]
        if (u != null && v != null && u != v) u to v else null
      }

    for (iter in 0 until 75) {
      dispX.fill(0f)
      dispY.fill(0f)

      // Repulsion between all pairs
      for (i in 0 until n) {
        for (j in i + 1 until n) {
          val dx = xs[i] - xs[j]
          val dy = ys[i] - ys[j]
          val dist = max(0.02f, hypot(dx, dy))
          val force = (k * k) / dist
          val rx = (dx / dist) * force
          val ry = (dy / dist) * force
          dispX[i] += rx
          dispY[i] += ry
          dispX[j] -= rx
          dispY[j] -= ry
        }
      }

      // Attraction along edges
      for ((u, v) in edgesPairs) {
        val dx = xs[v] - xs[u]
        val dy = ys[v] - ys[u]
        val dist = max(0.02f, hypot(dx, dy))
        val force = (dist * dist) / (k * 1.15f)
        val ax = (dx / dist) * force
        val ay = (dy / dist) * force
        dispX[u] += ax
        dispY[u] += ay
        dispX[v] -= ax
        dispY[v] -= ay
      }

      // Mild gravity toward center so disconnected graphs stay inside viewport
      for (i in 0 until n) {
        dispX[i] += (0.5f - xs[i]) * 0.04f
        dispY[i] += (0.5f - ys[i]) * 0.04f
      }

      val temp = 0.08f * (1f - iter / 75f) + 0.008f
      for (i in 0 until n) {
        val dLen = max(0.0001f, hypot(dispX[i], dispY[i]))
        val step = min(dLen, temp)
        xs[i] = xs[i] + (dispX[i] / dLen) * step
        ys[i] = ys[i] + (dispY[i] / dLen) * step
      }
    }

    // Normalize bounding box cleanly into [0.14f, 0.86f]
    val minX = xs.minOrNull() ?: 0f
    val maxX = xs.maxOrNull() ?: 1f
    val minY = ys.minOrNull() ?: 0f
    val maxY = ys.maxOrNull() ?: 1f
    val spanX = max(0.08f, maxX - minX)
    val spanY = max(0.08f, maxY - minY)

    return nodes.mapIndexed { idx, node ->
      val nx = 0.14f + ((xs[idx] - minX) / spanX) * 0.72f
      val ny = 0.16f + ((ys[idx] - minY) / spanY) * 0.68f
      node.id to DsaGraphPoint(nx.coerceIn(0.13f, 0.87f), ny.coerceIn(0.15f, 0.85f))
    }.toMap()
  }

  private fun computeLayeredLayout(graph: DsaParsedPracticeGraph): Map<String, DsaGraphPoint> {
    val nodes = graph.nodes
    val adj = linkedMapOf<String, List<String>>()
    nodes.forEach { adj[it.id] = it.outNeighbors }

    val layerMap = linkedMapOf<String, Int>()
    val queue = ArrayDeque<String>()

    // Prefer roots (zero in-degree) first; fall back component by component
    val sortedRoots = nodes.filter { it.inDegree == 0 }.ifEmpty { listOf(nodes.first()) }
    sortedRoots.forEach { root ->
      if (root.id !in layerMap) {
        layerMap[root.id] = 0
        queue.add(root.id)
      }
    }

    while (layerMap.size < nodes.size) {
      while (queue.isNotEmpty()) {
        val cur = queue.removeFirst()
        val curLayer = layerMap[cur] ?: 0
        for (nbr in adj[cur].orEmpty()) {
          if (nbr !in layerMap) {
            layerMap[nbr] = curLayer + 1
            queue.add(nbr)
          }
        }
      }
      val nextUnvisited = nodes.firstOrNull { it.id !in layerMap }
      if (nextUnvisited != null) {
        layerMap[nextUnvisited.id] = 0
        queue.add(nextUnvisited.id)
      }
    }

    val byLayer = nodes.groupBy { layerMap[it.id] ?: 0 }
    val maxLayer = (byLayer.keys.maxOrNull() ?: 0).coerceAtLeast(1)
    val result = LinkedHashMap<String, DsaGraphPoint>(nodes.size)

    byLayer.entries.sortedBy { it.key }.forEach { (layerIdx, layerNodes) ->
      val y = if (byLayer.size == 1) 0.5f else 0.16f + (layerIdx.toFloat() / maxLayer) * 0.68f
      val count = layerNodes.size
      layerNodes.forEachIndexed { colIdx, node ->
        val x = if (count == 1) 0.5f else 0.16f + (colIdx.toFloat() / (count - 1)) * 0.68f
        result[node.id] = DsaGraphPoint(x.coerceIn(0.13f, 0.87f), y.coerceIn(0.15f, 0.85f))
      }
    }
    return result
  }

  private fun parseNeighborsFromRhs(rhsRaw: String): List<Pair<String, String?>> {
    var rhs = rhsRaw.trim()
    if (rhs.isEmpty()) return emptyList()

    // Support chained linked-list style arrow prints: A -> B -> C -> NULL
    if (ARROW_REGEX.containsMatchIn(rhs)) {
      val segments = ARROW_REGEX.split(rhs)
        .map { it.trim() }
        .filter { it.isNotEmpty() }
      return segments.mapNotNull { seg ->
        parseSingleNeighborToken(seg)
      }
    }

    // Normalize (B, 5) weight pairs before comma splitting
    val extractedPairs = mutableListOf<Pair<String, String?>>()
    rhs = PAREN_PAIR_TOKEN.replace(rhs) { match ->
      val nodeToken = cleanVertexToken(match.groupValues[1])
      if (nodeToken != null) {
        extractedPairs += nodeToken to match.groupValues[2]
      }
      " "
    }

    // Normalize "B (5)" -> "B(5)"
    rhs = WEIGHTED_PAREN_SPACE.replace(rhs) { match ->
      "${match.groupValues[1]}(${match.groupValues[2]})"
    }

    // Strip surrounding brackets [ ... ] or { ... }
    rhs = rhs.trim()
    if ((rhs.startsWith("[") && rhs.endsWith("]")) || (rhs.startsWith("{") && rhs.endsWith("}"))) {
      rhs = rhs.substring(1, rhs.length - 1).trim()
    }

    val rawTokens = rhs.split(Regex("""[\s,;]+"""))
      .map { it.trim() }
      .filter { it.isNotEmpty() }

    val results = mutableListOf<Pair<String, String?>>()
    results.addAll(extractedPairs)
    for (token in rawTokens) {
      parseSingleNeighborToken(token)?.let { results += it }
    }
    return results
  }

  private fun parseSingleNeighborToken(rawToken: String): Pair<String, String?>? {
    var tok = rawToken.trim().trimEnd(',', ';')
    if (tok.isEmpty()) return null
    val upper = tok.uppercase()
    if (upper in EMPTY_MARKERS) return null

    if (tok.startsWith("[") && tok.endsWith("]")) {
      tok = tok.substring(1, tok.length - 1).trim()
    }

    WEIGHTED_PAREN_TOKEN.matchEntire(tok)?.let { m ->
      val id = cleanVertexToken(m.groupValues[1]) ?: return null
      return id to m.groupValues[2]
    }

    WEIGHTED_COLON_TOKEN.matchEntire(tok)?.let { m ->
      val id = cleanVertexToken(m.groupValues[1]) ?: return null
      return id to m.groupValues[2]
    }

    val id = cleanVertexToken(tok) ?: return null
    return id to null
  }

  private fun cleanVertexToken(raw: String): String? {
    var t = raw.trim()
    if (t.isEmpty()) return null

    // Handle optional prefixes like "adj[A]:", "Vertex A:", "Node 0:"
    t = t.removeSuffix(":").trim()
    val adjMatch = Regex("""^(?:adj|list|node|vertex)\s*[\[(]\s*([^\]\)]+)\s*[\])]$""", RegexOption.IGNORE_CASE).matchEntire(t)
    if (adjMatch != null) {
      t = adjMatch.groupValues[1].trim()
    } else {
      val labelPrefixMatch = Regex("""^(?:node|vertex|v)\s+([A-Za-z0-9_.\-]+)$""", RegexOption.IGNORE_CASE).matchEntire(t)
      if (labelPrefixMatch != null) {
        t = labelPrefixMatch.groupValues[1].trim()
      }
    }

    t = t.trim('[', ']', '(', ')', '"', '\'', ':', ';')
    if (t.isEmpty() || t.uppercase() in EMPTY_MARKERS) return null
    if (!t.any { it.isLetterOrDigit() }) return null
    return if (t.length > 14) t.take(14) else t
  }

  private fun buildVisualEdges(
    directedEdges: List<RawDirectedEdge>,
    edgeLookup: Map<Pair<String, String>, RawDirectedEdge>,
    isDirectedGraph: Boolean
  ): List<DsaPracticeGraphEdge> {
    if (!isDirectedGraph) {
      val seenUndirected = HashSet<Pair<String, String>>()
      val result = mutableListOf<DsaPracticeGraphEdge>()
      for (edge in directedEdges) {
        val canonical = if (edge.from <= edge.to) edge.from to edge.to else edge.to to edge.from
        if (seenUndirected.add(canonical)) {
          val rev = edgeLookup[edge.to to edge.from]
          result += DsaPracticeGraphEdge(
            from = canonical.first,
            to = canonical.second,
            weight = edge.weight ?: rev?.weight,
            isDirected = false,
            isSelfLoop = false
          )
        }
      }
      return result
    }

    return directedEdges.map { edge ->
      DsaPracticeGraphEdge(
        from = edge.from,
        to = edge.to,
        weight = edge.weight,
        isDirected = true,
        isSelfLoop = edge.from == edge.to
      )
    }
  }

  private fun computeComponents(
    nodes: List<String>,
    undirectedNeighbors: Map<String, Set<String>>
  ): Map<String, Int> {
    val compMap = LinkedHashMap<String, Int>(nodes.size)
    var compIndex = 0
    for (start in nodes) {
      if (start in compMap) continue
      val q = ArrayDeque<String>()
      q.add(start)
      compMap[start] = compIndex
      while (q.isNotEmpty()) {
        val cur = q.removeFirst()
        for (nbr in undirectedNeighbors[cur].orEmpty()) {
          if (nbr !in compMap) {
            compMap[nbr] = compIndex
            q.add(nbr)
          }
        }
      }
      compIndex++
    }
    return compMap
  }

  private fun detectUndirectedCycle(
    nodes: List<String>,
    undirectedNeighbors: Map<String, Set<String>>
  ): Boolean {
    val visited = HashSet<String>()
    fun dfs(u: String, parent: String?): Boolean {
      visited.add(u)
      for (v in undirectedNeighbors[u].orEmpty()) {
        if (v == parent) continue
        if (v in visited) return true
        if (dfs(v, u)) return true
      }
      return false
    }
    for (n in nodes) {
      if (n !in visited && dfs(n, null)) return true
    }
    return false
  }

  private fun detectDirectedCycle(
    nodes: List<String>,
    adjacencyOut: Map<String, List<String>>
  ): Boolean {
    val state = HashMap<String, Int>() // 0 = unvisited, 1 = visiting, 2 = done
    fun dfs(u: String): Boolean {
      state[u] = 1
      for (v in adjacencyOut[u].orEmpty()) {
        val s = state[v] ?: 0
        if (s == 1) return true
        if (s == 0 && dfs(v)) return true
      }
      state[u] = 2
      return false
    }
    for (n in nodes) {
      if ((state[n] ?: 0) == 0 && dfs(n)) return true
    }
    return false
  }

  private fun sqrtSafe(v: Float): Float = kotlin.math.sqrt(max(0.0001f, v))
}
