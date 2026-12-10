package com.example.data.dsa

import kotlin.math.roundToLong

enum class DsaGraphAlgorithmKind(val label: String) {
  NONE("Graph View"),
  DIJKSTRA("Dijkstra"),
  KRUSKAL("Kruskal MST"),
  PRIM("Prim MST"),
  TOPOLOGICAL_SORT("Topological Sort"),
  BELLMAN_FORD("Bellman-Ford")
}

data class DsaGraphTraceStep(
  val stepIndex: Int,
  val title: String,
  val explanation: String,
  val activeNodeIds: Set<String> = emptySet(),
  val visitedNodeIds: Set<String> = emptySet(),
  val highlightedEdgeKeys: Set<Pair<String, String>> = emptySet(),
  val candidateEdgeKey: Pair<String, String>? = null,
  val rejectedEdgeKeys: Set<Pair<String, String>> = emptySet(),
  val nodeBadges: Map<String, String> = emptyMap()
)

data class DsaGraphAlgorithmTrace(
  val algorithmKind: DsaGraphAlgorithmKind,
  val summaryBanner: String,
  val finalEdgeKeys: Set<Pair<String, String>>,
  val finalNodeBadges: Map<String, String>,
  val steps: List<DsaGraphTraceStep>,
  val detectedFromStdout: Boolean = false
)

object DsaGraphAlgorithmEngine {

  fun algorithmForProblemId(problemId: String): DsaGraphAlgorithmKind = when (problemId) {
    "dsa_p33" -> DsaGraphAlgorithmKind.DIJKSTRA
    "dsa_p34" -> DsaGraphAlgorithmKind.KRUSKAL
    "dsa_p35" -> DsaGraphAlgorithmKind.PRIM
    "dsa_p36" -> DsaGraphAlgorithmKind.TOPOLOGICAL_SORT
    "dsa_p37" -> DsaGraphAlgorithmKind.BELLMAN_FORD
    else -> DsaGraphAlgorithmKind.NONE
  }

  fun matchesEdgeKey(
    from: String,
    to: String,
    isDirected: Boolean,
    keys: Set<Pair<String, String>>
  ): Boolean {
    if ((from to to) in keys) return true
    return !isDirected && (to to from) in keys
  }

  fun matchesSingleEdgeKey(
    from: String,
    to: String,
    isDirected: Boolean,
    key: Pair<String, String>?
  ): Boolean {
    if (key == null) return false
    if (key.first == from && key.second == to) return true
    return !isDirected && key.first == to && key.second == from
  }

  fun buildTrace(
    graph: DsaParsedPracticeGraph,
    rawStdout: String,
    preferredAlgorithm: DsaGraphAlgorithmKind = DsaGraphAlgorithmKind.NONE
  ): DsaGraphAlgorithmTrace? {
    if (graph.nodes.isEmpty()) return null

    val stdoutMeta = parseStdoutMetadata(rawStdout)
    val resolvedKind = when {
      stdoutMeta.algorithmKind != DsaGraphAlgorithmKind.NONE -> stdoutMeta.algorithmKind
      preferredAlgorithm != DsaGraphAlgorithmKind.NONE -> preferredAlgorithm
      else -> return null
    }

    val startNodeId = stdoutMeta.sourceNode?.takeIf { src ->
      graph.nodes.any { it.id == src }
    } ?: graph.nodes.first().id

    val computed = when (resolvedKind) {
      DsaGraphAlgorithmKind.DIJKSTRA -> computeDijkstraTrace(graph, startNodeId, stdoutMeta)
      DsaGraphAlgorithmKind.KRUSKAL -> computeKruskalTrace(graph, stdoutMeta)
      DsaGraphAlgorithmKind.PRIM -> computePrimTrace(graph, startNodeId, stdoutMeta)
      DsaGraphAlgorithmKind.TOPOLOGICAL_SORT -> computeTopologicalSortTrace(graph, stdoutMeta)
      DsaGraphAlgorithmKind.BELLMAN_FORD -> computeBellmanFordTrace(graph, startNodeId, stdoutMeta)
      DsaGraphAlgorithmKind.NONE -> null
    }
    return computed
  }

  private data class StdoutAlgorithmMeta(
    val algorithmKind: DsaGraphAlgorithmKind = DsaGraphAlgorithmKind.NONE,
    val sourceNode: String? = null,
    val explicitEdgePairs: Set<Pair<String, String>> = emptySet(),
    val explicitDistances: Map<String, String> = emptyMap(),
    val explicitOrder: List<String> = emptyList(),
    val explicitCostLabel: String? = null
  )

  private fun parseStdoutMetadata(rawStdout: String): StdoutAlgorithmMeta {
    if (rawStdout.isBlank()) return StdoutAlgorithmMeta()
    var kind = DsaGraphAlgorithmKind.NONE
    var sourceNode: String? = null
    val edges = linkedSetOf<Pair<String, String>>()
    val distances = linkedMapOf<String, String>()
    var order = emptyList<String>()
    var costLabel: String? = null

    val lines = rawStdout.replace("\r\n", "\n").lines()
    for (rawLine in lines) {
      val line = rawLine.trim()
      if (line.isEmpty()) continue
      val upper = line.uppercase()
      when {
        upper.startsWith("ALGORITHM:") -> {
          val v = line.substringAfter(":").trim().uppercase()
          kind = when {
            v.contains("DIJKSTRA") -> DsaGraphAlgorithmKind.DIJKSTRA
            v.contains("KRUSKAL") -> DsaGraphAlgorithmKind.KRUSKAL
            v.contains("PRIM") -> DsaGraphAlgorithmKind.PRIM
            v.contains("TOPO") || v.contains("KAHN") -> DsaGraphAlgorithmKind.TOPOLOGICAL_SORT
            v.contains("BELLMAN") -> DsaGraphAlgorithmKind.BELLMAN_FORD
            else -> kind
          }
        }
        upper.startsWith("SOURCE:") -> {
          sourceNode = line.substringAfter(":").trim().split(Regex("\\s+")).firstOrNull()
        }
        upper.startsWith("MST_EDGES:") || upper.startsWith("PATH_EDGES:") -> {
          val rhs = line.substringAfter(":").trim()
          val pairRegex = Regex("""([A-Za-z0-9_.\-]+)-([A-Za-z0-9_.\-]+)""")
          pairRegex.findAll(rhs).forEach { m ->
            edges += m.groupValues[1] to m.groupValues[2]
          }
          if (upper.startsWith("MST_EDGES:") && kind == DsaGraphAlgorithmKind.NONE) {
            kind = DsaGraphAlgorithmKind.KRUSKAL
          } else if (upper.startsWith("PATH_EDGES:") && kind == DsaGraphAlgorithmKind.NONE) {
            kind = DsaGraphAlgorithmKind.DIJKSTRA
          }
        }
        upper.startsWith("DISTANCES:") || upper.startsWith("DIST:") -> {
          val rhs = line.substringAfter(":").trim()
          val distRegex = Regex("""([A-Za-z0-9_.\-]+)\s*=\s*([A-Za-z0-9_.\-+∞]+)""")
          distRegex.findAll(rhs).forEach { m ->
            distances[m.groupValues[1]] = "d=${m.groupValues[2]}"
          }
          if (kind == DsaGraphAlgorithmKind.NONE && distances.isNotEmpty()) {
            kind = DsaGraphAlgorithmKind.DIJKSTRA
          }
        }
        upper.startsWith("ORDER:") || upper.startsWith("TOPOLOGY:") -> {
          val rhs = line.substringAfter(":").trim()
          order = rhs.split(Regex("""[\s,;]+""")).map { it.trim() }.filter { it.isNotEmpty() }
          if (kind == DsaGraphAlgorithmKind.NONE && order.isNotEmpty()) {
            kind = DsaGraphAlgorithmKind.TOPOLOGICAL_SORT
          }
        }
        upper.startsWith("MST_COST:") || upper.startsWith("TOTAL_WEIGHT:") -> {
          costLabel = line.substringAfter(":").trim()
        }
      }
    }

    return StdoutAlgorithmMeta(
      algorithmKind = kind,
      sourceNode = sourceNode,
      explicitEdgePairs = edges,
      explicitDistances = distances,
      explicitOrder = order,
      explicitCostLabel = costLabel
    )
  }

  private fun parseWeight(raw: String?): Double = raw?.toDoubleOrNull() ?: 1.0

  private fun formatNum(v: Double): String {
    val rounded = v.roundToLong().toDouble()
    return if (kotlin.math.abs(v - rounded) < 1e-6) rounded.toLong().toString() else "%.1f".format(v)
  }

  private fun buildDirectedAdj(graph: DsaParsedPracticeGraph): Map<String, List<Pair<String, Double>>> {
    val adj = linkedMapOf<String, MutableList<Pair<String, Double>>>()
    graph.nodes.forEach { adj[it.id] = mutableListOf() }
    for (edge in graph.edges) {
      if (edge.isSelfLoop) continue
      val w = parseWeight(edge.weight)
      adj[edge.from]?.add(edge.to to w)
      if (!graph.isDirected && !edge.isDirected) {
        adj[edge.to]?.add(edge.from to w)
      }
    }
    return adj
  }

  private fun computeDijkstraTrace(
    graph: DsaParsedPracticeGraph,
    sourceId: String,
    meta: StdoutAlgorithmMeta
  ): DsaGraphAlgorithmTrace {
    val adj = buildDirectedAdj(graph)
    val hasNegative = graph.edges.any { parseWeight(it.weight) < 0.0 }
    if (hasNegative) {
      return computeBellmanFordTrace(graph, sourceId, meta).copy(
        algorithmKind = DsaGraphAlgorithmKind.DIJKSTRA,
        summaryBanner = "Negative weight detected — Bellman-Ford relaxation used"
      )
    }

    val dist = LinkedHashMap<String, Double>(graph.nodes.size)
    val parentEdge = HashMap<String, Pair<String, String>>()
    val settled = linkedSetOf<String>()
    graph.nodes.forEach { dist[it.id] = Double.POSITIVE_INFINITY }
    dist[sourceId] = 0.0

    fun badgesSnapshot(): Map<String, String> = graph.nodes.associate { n ->
      val d = dist[n.id] ?: Double.POSITIVE_INFINITY
      n.id to if (d.isInfinite()) "d=∞" else "d=${formatNum(d)}"
    }

    val steps = mutableListOf<DsaGraphTraceStep>()
    val treeEdges = linkedSetOf<Pair<String, String>>()
    steps += DsaGraphTraceStep(
      stepIndex = 0,
      title = "Initialize Source $sourceId",
      explanation = "Set distance[$sourceId] = 0 and all other vertices to ∞.",
      activeNodeIds = setOf(sourceId),
      visitedNodeIds = emptySet(),
      highlightedEdgeKeys = emptySet(),
      nodeBadges = badgesSnapshot()
    )

    while (settled.size < graph.nodes.size) {
      val next = graph.nodes
        .filter { it.id !in settled && !(dist[it.id]?.isInfinite() ?: true) }
        .minByOrNull { dist[it.id] ?: Double.POSITIVE_INFINITY }
        ?: break

      val u = next.id
      val du = dist[u] ?: 0.0
      settled.add(u)
      parentEdge[u]?.let { treeEdges += it }

      steps += DsaGraphTraceStep(
        stepIndex = steps.size,
        title = "Settle $u (d=${formatNum(du)})",
        explanation = "Pick minimum-distance unvisited node $u with distance ${formatNum(du)}.",
        activeNodeIds = setOf(u),
        visitedNodeIds = settled.toSet(),
        highlightedEdgeKeys = treeEdges.toSet(),
        candidateEdgeKey = parentEdge[u],
        nodeBadges = badgesSnapshot()
      )

      for ((v, w) in adj[u].orEmpty()) {
        if (v in settled) continue
        val cand = du + w
        val oldD = dist[v] ?: Double.POSITIVE_INFINITY
        if (cand < oldD) {
          dist[v] = cand
          parentEdge[v] = u to v
          steps += DsaGraphTraceStep(
            stepIndex = steps.size,
            title = "Relax $u -> $v (w=${formatNum(w)})",
            explanation = "Shorter path to $v found via $u: ${formatNum(du)} + ${formatNum(w)} = ${formatNum(cand)}.",
            activeNodeIds = setOf(u, v),
            visitedNodeIds = settled.toSet(),
            highlightedEdgeKeys = treeEdges.toSet(),
            candidateEdgeKey = u to v,
            nodeBadges = badgesSnapshot()
          )
        }
      }
    }

    val finalEdges = if (meta.explicitEdgePairs.isNotEmpty()) meta.explicitEdgePairs else treeEdges.toSet()
    val finalBadges = if (meta.explicitDistances.isNotEmpty()) meta.explicitDistances else badgesSnapshot()
    val summaryItems = graph.nodes.joinToString(" ") { n ->
      val badge = finalBadges[n.id] ?: "d=∞"
      "${n.id}(${badge.removePrefix("d=")})"
    }

    return DsaGraphAlgorithmTrace(
      algorithmKind = DsaGraphAlgorithmKind.DIJKSTRA,
      summaryBanner = "Dijkstra from $sourceId: $summaryItems",
      finalEdgeKeys = finalEdges,
      finalNodeBadges = finalBadges,
      steps = steps,
      detectedFromStdout = meta.algorithmKind == DsaGraphAlgorithmKind.DIJKSTRA
    )
  }

  private fun computeKruskalTrace(
    graph: DsaParsedPracticeGraph,
    meta: StdoutAlgorithmMeta
  ): DsaGraphAlgorithmTrace {
    data class UndirEdge(val u: String, val v: String, val w: Double)

    val seen = HashSet<Pair<String, String>>()
    val sortedEdges = graph.edges
      .filter { !it.isSelfLoop }
      .mapNotNull { edge ->
        val key = if (edge.from <= edge.to) edge.from to edge.to else edge.to to edge.from
        if (seen.add(key)) UndirEdge(edge.from, edge.to, parseWeight(edge.weight)) else null
      }
      .sortedWith(compareBy<UndirEdge> { it.w }.thenBy { it.u }.thenBy { it.v })

    val parent = HashMap<String, String>(graph.nodes.size)
    graph.nodes.forEach { parent[it.id] = it.id }

    fun find(x: String): String {
      var cur = x
      while (parent[cur] != cur) {
        val p = parent[cur] ?: cur
        parent[cur] = parent[p] ?: p
        cur = p
      }
      return cur
    }

    val accepted = linkedSetOf<Pair<String, String>>()
    val rejected = linkedSetOf<Pair<String, String>>()
    val inMstNodes = linkedSetOf<String>()
    var totalCost = 0.0

    val steps = mutableListOf<DsaGraphTraceStep>()
    steps += DsaGraphTraceStep(
      stepIndex = 0,
      title = "Sort ${sortedEdges.size} Edges by Weight",
      explanation = "Kruskal evaluates edges from lightest to heaviest while Union-Find prevents cycles.",
      activeNodeIds = emptySet(),
      visitedNodeIds = emptySet(),
      highlightedEdgeKeys = emptySet()
    )

    for (edge in sortedEdges) {
      val ru = find(edge.u)
      val rv = find(edge.v)
      val wStr = formatNum(edge.w)
      if (ru != rv) {
        parent[ru] = rv
        accepted += edge.u to edge.v
        inMstNodes += edge.u
        inMstNodes += edge.v
        totalCost += edge.w
        steps += DsaGraphTraceStep(
          stepIndex = steps.size,
          title = "Accept ${edge.u}-${edge.v} (w=$wStr)",
          explanation = "Nodes ${edge.u} and ${edge.v} are in separate components — add to MST (Cost = ${formatNum(totalCost)}).",
          activeNodeIds = setOf(edge.u, edge.v),
          visitedNodeIds = inMstNodes.toSet(),
          highlightedEdgeKeys = accepted.toSet(),
          candidateEdgeKey = edge.u to edge.v,
          rejectedEdgeKeys = rejected.toSet()
        )
      } else {
        rejected += edge.u to edge.v
        steps += DsaGraphTraceStep(
          stepIndex = steps.size,
          title = "Skip ${edge.u}-${edge.v} (w=$wStr)",
          explanation = "Nodes ${edge.u} and ${edge.v} already share a root — adding would create a cycle.",
          activeNodeIds = setOf(edge.u, edge.v),
          visitedNodeIds = inMstNodes.toSet(),
          highlightedEdgeKeys = accepted.toSet(),
          candidateEdgeKey = edge.u to edge.v,
          rejectedEdgeKeys = rejected.toSet()
        )
      }
    }

    val finalEdges = if (meta.explicitEdgePairs.isNotEmpty()) meta.explicitEdgePairs else accepted.toSet()
    val costDisplay = meta.explicitCostLabel ?: formatNum(totalCost)
    return DsaGraphAlgorithmTrace(
      algorithmKind = DsaGraphAlgorithmKind.KRUSKAL,
      summaryBanner = "Kruskal MST • ${finalEdges.size} Edges • Cost: $costDisplay",
      finalEdgeKeys = finalEdges,
      finalNodeBadges = emptyMap(),
      steps = steps,
      detectedFromStdout = meta.algorithmKind == DsaGraphAlgorithmKind.KRUSKAL
    )
  }

  private fun computePrimTrace(
    graph: DsaParsedPracticeGraph,
    startNodeId: String,
    meta: StdoutAlgorithmMeta
  ): DsaGraphAlgorithmTrace {
    data class CutEdge(val u: String, val v: String, val w: Double)

    val adj = linkedMapOf<String, MutableList<Pair<String, Double>>>()
    graph.nodes.forEach { adj[it.id] = mutableListOf() }
    for (edge in graph.edges) {
      if (edge.isSelfLoop) continue
      val w = parseWeight(edge.weight)
      adj[edge.from]?.add(edge.to to w)
      adj[edge.to]?.add(edge.from to w)
    }

    val inMst = linkedSetOf<String>()
    val mstEdges = linkedSetOf<Pair<String, String>>()
    var totalCost = 0.0
    val steps = mutableListOf<DsaGraphTraceStep>()

    inMst += startNodeId
    steps += DsaGraphTraceStep(
      stepIndex = 0,
      title = "Seed MST at $startNodeId",
      explanation = "Start Prim's algorithm from vertex $startNodeId and inspect its cut edges.",
      activeNodeIds = setOf(startNodeId),
      visitedNodeIds = inMst.toSet(),
      highlightedEdgeKeys = emptySet(),
      nodeBadges = mapOf(startNodeId to "Root")
    )

    while (inMst.size < graph.nodes.size) {
      var best: CutEdge? = null
      for (u in inMst) {
        for ((v, w) in adj[u].orEmpty()) {
          if (v !in inMst) {
            if (best == null || w < best.w || (w == best.w && v < best.v)) {
              best = CutEdge(u, v, w)
            }
          }
        }
      }
      if (best == null) {
        val nextComp = graph.nodes.firstOrNull { it.id !in inMst } ?: break
        inMst += nextComp.id
        steps += DsaGraphTraceStep(
          stepIndex = steps.size,
          title = "Jump to ${nextComp.id}",
          explanation = "Component finished — start next tree component at ${nextComp.id}.",
          activeNodeIds = setOf(nextComp.id),
          visitedNodeIds = inMst.toSet(),
          highlightedEdgeKeys = mstEdges.toSet()
        )
      } else {
        inMst += best.v
        mstEdges += best.u to best.v
        totalCost += best.w
        val wStr = formatNum(best.w)
        steps += DsaGraphTraceStep(
          stepIndex = steps.size,
          title = "Add ${best.u}-${best.v} (w=$wStr)",
          explanation = "Lightest crossing edge is ${best.u}-${best.v} (w=$wStr). Grow MST to ${best.v}.",
          activeNodeIds = setOf(best.u, best.v),
          visitedNodeIds = inMst.toSet(),
          highlightedEdgeKeys = mstEdges.toSet(),
          candidateEdgeKey = best.u to best.v
        )
      }
    }

    val finalEdges = if (meta.explicitEdgePairs.isNotEmpty()) meta.explicitEdgePairs else mstEdges.toSet()
    val costDisplay = meta.explicitCostLabel ?: formatNum(totalCost)
    return DsaGraphAlgorithmTrace(
      algorithmKind = DsaGraphAlgorithmKind.PRIM,
      summaryBanner = "Prim MST • ${finalEdges.size} Edges • Cost: $costDisplay",
      finalEdgeKeys = finalEdges,
      finalNodeBadges = mapOf(startNodeId to "Start"),
      steps = steps,
      detectedFromStdout = meta.algorithmKind == DsaGraphAlgorithmKind.PRIM
    )
  }

  private fun computeTopologicalSortTrace(
    graph: DsaParsedPracticeGraph,
    meta: StdoutAlgorithmMeta
  ): DsaGraphAlgorithmTrace {
    val inDeg = LinkedHashMap<String, Int>(graph.nodes.size)
    val adj = linkedMapOf<String, MutableList<String>>()
    graph.nodes.forEach {
      inDeg[it.id] = 0
      adj[it.id] = mutableListOf()
    }
    graph.edges.filter { !it.isSelfLoop && it.isDirected }.forEach { e ->
      adj[e.from]?.add(e.to)
      inDeg[e.to] = (inDeg[e.to] ?: 0) + 1
    }

    fun badgesSnapshot(order: List<String>): Map<String, String> = graph.nodes.associate { n ->
      val idx = order.indexOf(n.id)
      n.id to if (idx >= 0) "#${idx + 1}" else "in=${inDeg[n.id] ?: 0}"
    }

    val queue = ArrayDeque<String>()
    graph.nodes.filter { (inDeg[it.id] ?: 0) == 0 }.forEach { queue.add(it.id) }

    val order = mutableListOf<String>()
    val exploredEdges = linkedSetOf<Pair<String, String>>()
    val steps = mutableListOf<DsaGraphTraceStep>()

    steps += DsaGraphTraceStep(
      stepIndex = 0,
      title = "Compute In-Degrees",
      explanation = if (queue.isEmpty()) {
        "No zero-in-degree vertex found — graph contains a cycle or undirected edges."
      } else {
        "Enqueue vertices with 0 prerequisites: ${queue.joinToString(", ")}."
      },
      activeNodeIds = queue.toSet(),
      visitedNodeIds = emptySet(),
      highlightedEdgeKeys = emptySet(),
      nodeBadges = badgesSnapshot(order)
    )

    while (queue.isNotEmpty()) {
      val u = queue.removeFirst()
      order += u
      val outgoing = adj[u].orEmpty()
      for (v in outgoing) {
        exploredEdges += u to v
        val nextDeg = ((inDeg[v] ?: 0) - 1).coerceAtLeast(0)
        inDeg[v] = nextDeg
        if (nextDeg == 0) {
          queue.add(v)
        }
      }
      steps += DsaGraphTraceStep(
        stepIndex = steps.size,
        title = "Emit #$ {order.size}: $u".replace("# ", "#"),
        explanation = if (outgoing.isEmpty()) {
          "Pop $u (no outgoing edges left)."
        } else {
          "Pop $u and reduce in-degree of ${outgoing.joinToString(", ")}."
        },
        activeNodeIds = setOf(u),
        visitedNodeIds = order.toSet(),
        highlightedEdgeKeys = exploredEdges.toSet(),
        nodeBadges = badgesSnapshot(order)
      )
    }

    val hasCycle = order.size < graph.nodes.size
    val resolvedOrder = if (meta.explicitOrder.isNotEmpty()) meta.explicitOrder else order
    val finalBadges = resolvedOrder.mapIndexed { idx, id -> id to "#${idx + 1}" }.toMap()
    val banner = if (hasCycle && meta.explicitOrder.isEmpty()) {
      "Cycle detected • Partial order: ${resolvedOrder.joinToString(" -> ")}"
    } else {
      "Order: ${resolvedOrder.joinToString(" -> ")}"
    }

    return DsaGraphAlgorithmTrace(
      algorithmKind = DsaGraphAlgorithmKind.TOPOLOGICAL_SORT,
      summaryBanner = banner,
      finalEdgeKeys = exploredEdges.toSet(),
      finalNodeBadges = finalBadges,
      steps = steps,
      detectedFromStdout = meta.algorithmKind == DsaGraphAlgorithmKind.TOPOLOGICAL_SORT
    )
  }

  private fun computeBellmanFordTrace(
    graph: DsaParsedPracticeGraph,
    sourceId: String,
    meta: StdoutAlgorithmMeta
  ): DsaGraphAlgorithmTrace {
    data class DirEdge(val u: String, val v: String, val w: Double)

    val allEdges = mutableListOf<DirEdge>()
    for (edge in graph.edges) {
      if (edge.isSelfLoop) continue
      val w = parseWeight(edge.weight)
      allEdges += DirEdge(edge.from, edge.to, w)
      if (!graph.isDirected && !edge.isDirected) {
        allEdges += DirEdge(edge.to, edge.from, w)
      }
    }

    val dist = LinkedHashMap<String, Double>(graph.nodes.size)
    val parentEdge = HashMap<String, Pair<String, String>>()
    graph.nodes.forEach { dist[it.id] = Double.POSITIVE_INFINITY }
    dist[sourceId] = 0.0

    fun badgesSnapshot(): Map<String, String> = graph.nodes.associate { n ->
      val d = dist[n.id] ?: Double.POSITIVE_INFINITY
      n.id to if (d.isInfinite()) "d=∞" else "d=${formatNum(d)}"
    }

    val steps = mutableListOf<DsaGraphTraceStep>()
    steps += DsaGraphTraceStep(
      stepIndex = 0,
      title = "Initialize $sourceId (d=0)",
      explanation = "Run V-1 = ${(graph.nodes.size - 1).coerceAtLeast(1)} edge-relaxation passes from $sourceId.",
      activeNodeIds = setOf(sourceId),
      visitedNodeIds = setOf(sourceId),
      highlightedEdgeKeys = emptySet(),
      nodeBadges = badgesSnapshot()
    )

    val passes = (graph.nodes.size - 1).coerceAtLeast(1)
    for (pass in 1..passes) {
      var changed = false
      for (e in allEdges) {
        val du = dist[e.u] ?: Double.POSITIVE_INFINITY
        if (du.isInfinite()) continue
        val cand = du + e.w
        if (cand < (dist[e.v] ?: Double.POSITIVE_INFINITY)) {
          dist[e.v] = cand
          parentEdge[e.v] = e.u to e.v
          changed = true
          steps += DsaGraphTraceStep(
            stepIndex = steps.size,
            title = "Pass $pass: ${e.u} -> ${e.v} (w=${formatNum(e.w)})",
            explanation = "Update dist[${e.v}] = ${formatNum(cand)} via ${e.u} (${formatNum(du)} + ${formatNum(e.w)}).",
            activeNodeIds = setOf(e.u, e.v),
            visitedNodeIds = dist.filterValues { !it.isInfinite() }.keys.toSet(),
            highlightedEdgeKeys = parentEdge.values.toSet(),
            candidateEdgeKey = e.u to e.v,
            nodeBadges = badgesSnapshot()
          )
        }
      }
      if (!changed) break
    }

    var negativeCycleEdge: Pair<String, String>? = null
    for (e in allEdges) {
      val du = dist[e.u] ?: Double.POSITIVE_INFINITY
      if (!du.isInfinite() && du + e.w < (dist[e.v] ?: Double.POSITIVE_INFINITY)) {
        negativeCycleEdge = e.u to e.v
        steps += DsaGraphTraceStep(
          stepIndex = steps.size,
          title = "Negative Cycle Detected",
          explanation = "Pass V still improves ${e.u} -> ${e.v}; reachable negative cycle exists.",
          activeNodeIds = setOf(e.u, e.v),
          visitedNodeIds = dist.filterValues { !it.isInfinite() }.keys.toSet(),
          highlightedEdgeKeys = parentEdge.values.toSet(),
          rejectedEdgeKeys = setOf(e.u to e.v),
          nodeBadges = badgesSnapshot()
        )
        break
      }
    }

    val finalEdges = if (meta.explicitEdgePairs.isNotEmpty()) meta.explicitEdgePairs else parentEdge.values.toSet()
    val finalBadges = if (meta.explicitDistances.isNotEmpty()) meta.explicitDistances else badgesSnapshot()
    val summary = if (negativeCycleEdge != null) {
      "Negative-weight cycle reachable from $sourceId"
    } else {
      val items = graph.nodes.joinToString(" ") { n ->
        val badge = finalBadges[n.id] ?: "d=∞"
        "${n.id}(${badge.removePrefix("d=")})"
      }
      "Bellman-Ford from $sourceId: $items"
    }

    return DsaGraphAlgorithmTrace(
      algorithmKind = DsaGraphAlgorithmKind.BELLMAN_FORD,
      summaryBanner = summary,
      finalEdgeKeys = finalEdges,
      finalNodeBadges = finalBadges,
      steps = steps,
      detectedFromStdout = meta.algorithmKind == DsaGraphAlgorithmKind.BELLMAN_FORD
    )
  }
}
