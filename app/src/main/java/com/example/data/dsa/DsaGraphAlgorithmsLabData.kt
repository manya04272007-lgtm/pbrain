package com.example.data.dsa

/**
 * Self-contained sample graph datasets, step-by-step execution traces,
 * student-friendly explanations, and complete Java (plus Python) implementations
 * for the 5 Graph Algorithm cards inside the PBrain DSA Practice Zone.
 */
data class DsaLabGraphNode(
  val id: String,
  val label: String,
  val xPct: Float,
  val yPct: Float
)

data class DsaLabGraphEdge(
  val id: String,
  val from: String,
  val to: String,
  val weight: Int,
  val isDirected: Boolean
)

data class DsaLabAlgoStep(
  val stepIndex: Int,
  val title: String,
  val description: String,
  val activeNodes: Set<String> = emptySet(),
  val visitedNodes: Set<String> = emptySet(),
  val selectedEdgeIds: Set<String> = emptySet(),
  val candidateEdgeId: String? = null,
  val rejectedEdgeIds: Set<String> = emptySet(),
  val nodeBadges: Map<String, String> = emptyMap()
)

data class DsaLabGraphAlgorithmCard(
  val id: String,
  val orderNumber: Int,
  val title: String,
  val subtitle: String,
  val studentExplanation: String,
  val sampleGraphInput: String,
  val complexity: String,
  val accentColorHex: Long,
  val isDirected: Boolean,
  val sampleGraphSummary: String,
  val javaCode: String,
  val pythonCode: String,
  val nodes: List<DsaLabGraphNode>,
  val edges: List<DsaLabGraphEdge>,
  val steps: List<DsaLabAlgoStep>,
  val finalResultTitle: String,
  val finalResultSummary: String,
  val expectedStdout: String,
  val expectedJavaStdout: String
)

object DsaGraphAlgorithmsLabRepository {

  val algorithms: List<DsaLabGraphAlgorithmCard> by lazy {
    listOf(
      bellmanFordCard(),
      topologicalSortCard(),
      kruskalCard(),
      primCard(),
      dijkstraCard()
    )
  }

  fun algorithmById(id: String): DsaLabGraphAlgorithmCard? =
    algorithms.firstOrNull { it.id == id }

  private fun bellmanFordCard(): DsaLabGraphAlgorithmCard {
    val nodes = listOf(
      DsaLabGraphNode("A", "A", 14f, 50f),
      DsaLabGraphNode("B", "B", 42f, 20f),
      DsaLabGraphNode("C", "C", 54f, 80f),
      DsaLabGraphNode("D", "D", 86f, 50f)
    )
    val edges = listOf(
      DsaLabGraphEdge("bf_ab", "A", "B", 4, true),
      DsaLabGraphEdge("bf_ac", "A", "C", 5, true),
      DsaLabGraphEdge("bf_bc", "B", "C", -3, true),
      DsaLabGraphEdge("bf_bd", "B", "D", 6, true),
      DsaLabGraphEdge("bf_cd", "C", "D", 2, true)
    )
    val steps = listOf(
      DsaLabAlgoStep(
        stepIndex = 0,
        title = "Initialize Source & Distances",
        description = "Start at vertex A with distance 0 and set B, C, D to INF. Bellman-Ford checks every edge up to V - 1 = 3 times.",
        activeNodes = setOf("A"),
        visitedNodes = setOf("A"),
        nodeBadges = mapOf("A" to "0", "B" to "INF", "C" to "INF", "D" to "INF")
      ),
      DsaLabAlgoStep(
        stepIndex = 1,
        title = "Relax Edge A -> B (weight 4)",
        description = "0 + 4 is smaller than INF, so dist[B] updates to 4 along edge A -> B.",
        activeNodes = setOf("A", "B"),
        visitedNodes = setOf("A", "B"),
        selectedEdgeIds = setOf("bf_ab"),
        candidateEdgeId = "bf_ab",
        nodeBadges = mapOf("A" to "0", "B" to "4", "C" to "INF", "D" to "INF")
      ),
      DsaLabAlgoStep(
        stepIndex = 2,
        title = "Relax Edge A -> C (weight 5)",
        description = "0 + 5 is smaller than INF, so dist[C] starts at 5 via A -> C.",
        activeNodes = setOf("A", "C"),
        visitedNodes = setOf("A", "B", "C"),
        selectedEdgeIds = setOf("bf_ab", "bf_ac"),
        candidateEdgeId = "bf_ac",
        nodeBadges = mapOf("A" to "0", "B" to "4", "C" to "5", "D" to "INF")
      ),
      DsaLabAlgoStep(
        stepIndex = 3,
        title = "Negative Edge B -> C (weight -3)",
        description = "4 + (-3) = 1 beats 5! Taking A -> B -> C lowers dist[C] to 1 and replaces the slower direct edge A -> C.",
        activeNodes = setOf("B", "C"),
        visitedNodes = setOf("A", "B", "C"),
        selectedEdgeIds = setOf("bf_ab", "bf_bc"),
        candidateEdgeId = "bf_bc",
        rejectedEdgeIds = setOf("bf_ac"),
        nodeBadges = mapOf("A" to "0", "B" to "4", "C" to "1", "D" to "INF")
      ),
      DsaLabAlgoStep(
        stepIndex = 4,
        title = "Relax Edges to D: B -> D (6) then C -> D (2)",
        description = "First B -> D sets dist[D] = 10, then C -> D improves dist[D] to 1 + 2 = 3.",
        activeNodes = setOf("C", "D"),
        visitedNodes = setOf("A", "B", "C", "D"),
        selectedEdgeIds = setOf("bf_ab", "bf_bc", "bf_cd"),
        candidateEdgeId = "bf_cd",
        rejectedEdgeIds = setOf("bf_ac", "bf_bd"),
        nodeBadges = mapOf("A" to "0", "B" to "4", "C" to "1", "D" to "3")
      ),
      DsaLabAlgoStep(
        stepIndex = 5,
        title = "Negative Cycle Check & Shortest Paths Ready",
        description = "Extra pass makes 0 changes, confirming no negative cycle exists. Shortest path A -> D is A -> B -> C -> D (cost 3).",
        activeNodes = setOf("D"),
        visitedNodes = setOf("A", "B", "C", "D"),
        selectedEdgeIds = setOf("bf_ab", "bf_bc", "bf_cd"),
        rejectedEdgeIds = setOf("bf_ac", "bf_bd"),
        nodeBadges = mapOf("A" to "0", "B" to "4", "C" to "1", "D" to "3")
      )
    )

    val javaCode = """
import java.util.*;

public class Main {
    static class Edge {
        int u, v, w;
        Edge(int u, int v, int w) { this.u = u; this.v = v; this.w = w; }
    }

    public static void main(String[] args) {
        String[] names = {"A", "B", "C", "D"};
        List<Edge> edges = Arrays.asList(
            new Edge(0, 1, 4),  // A -> B (4)
            new Edge(0, 2, 5),  // A -> C (5)
            new Edge(1, 2, -3), // B -> C (-3)
            new Edge(1, 3, 6),  // B -> D (6)
            new Edge(2, 3, 2)   // C -> D (2)
        );
        int n = names.length;
        int[] dist = new int[n];
        int[] parent = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);
        dist[0] = 0;

        for (int pass = 0; pass < n - 1; pass++) {
            boolean updated = false;
            for (Edge e : edges) {
                if (dist[e.u] != Integer.MAX_VALUE && dist[e.u] + e.w < dist[e.v]) {
                    dist[e.v] = dist[e.u] + e.w;
                    parent[e.v] = e.u;
                    updated = true;
                }
            }
            if (!updated) break;
        }

        boolean hasNegCycle = false;
        for (Edge e : edges) {
            if (dist[e.u] != Integer.MAX_VALUE && dist[e.u] + e.w < dist[e.v]) {
                hasNegCycle = true;
            }
        }

        List<String> path = new ArrayList<>();
        for (int cur = 3; cur != -1; cur = parent[cur]) path.add(names[cur]);
        Collections.reverse(path);

        System.out.println("Distances: A=" + dist[0] + ", B=" + dist[1] + ", C=" + dist[2] + ", D=" + dist[3]);
        System.out.println("Shortest Path A->D: " + String.join(" -> ", path) + " | Cost: " + dist[3]);
        System.out.println("Negative Cycle: " + hasNegCycle);
    }
}
""".trimIndent()

    val pythonCode = """
nodes = ["A", "B", "C", "D"]
edges = [("A", "B", 4), ("A", "C", 5), ("B", "C", -3), ("B", "D", 6), ("C", "D", 2)]
dist = {v: float("inf") for v in nodes}
parent = {}
dist["A"] = 0

for p in range(len(nodes) - 1):
    updated = False
    for u, v, w in edges:
        if dist[u] != float("inf") and dist[u] + w < dist[v]:
            dist[v] = dist[u] + w
            parent[v] = u
            updated = True
    if not updated:
        break

has_neg_cycle = any(dist[u] != float("inf") and dist[u] + w < dist[v] for u, v, w in edges)
path = []
cur = "D"
while cur in parent or cur == "A":
    path.append(cur)
    if cur == "A":
        break
    cur = parent[cur]

print("Distances:", {k: dist[k] for k in nodes})
print("Shortest Path A->D:", " -> ".join(reversed(path)), "Cost:", dist["D"])
print("Negative Cycle:", has_neg_cycle)
""".trimIndent()

    return DsaLabGraphAlgorithmCard(
      id = "bellman_ford",
      orderNumber = 1,
      title = "Bellman-Ford Algorithm",
      subtitle = "Single-source shortest paths even with negative edge weights",
      studentExplanation = "Think of Bellman-Ford as double-checking every road up to V-1 times so even a negative shortcut (like B -> C = -3) improves earlier distances, while also catching negative cycles.",
      sampleGraphInput = "Source: A | Vertices: A, B, C, D\nEdges: A->B (4), A->C (5), B->C (-3), B->D (6), C->D (2)",
      complexity = "O(V * E)",
      accentColorHex = 0xFF2563EB,
      isDirected = true,
      sampleGraphSummary = "4 Directed Nodes (A, B, C, D) • 5 Weighted Edges (incl. B -> C = -3)",
      javaCode = javaCode,
      pythonCode = pythonCode,
      nodes = nodes,
      edges = edges,
      steps = steps,
      finalResultTitle = "Final Result (Source A)",
      finalResultSummary = "Distances: A=0, B=4, C=1, D=3 | Shortest Path A->D: A -> B -> C -> D (Cost: 3) | No negative cycle",
      expectedStdout = "Distances: {'A': 0, 'B': 4, 'C': 1, 'D': 3}\nShortest Path A->D: A -> B -> C -> D Cost: 3\nNegative Cycle: False",
      expectedJavaStdout = "Distances: A=0, B=4, C=1, D=3\nShortest Path A->D: A -> B -> C -> D | Cost: 3\nNegative Cycle: false"
    )
  }

  private fun topologicalSortCard(): DsaLabGraphAlgorithmCard {
    val nodes = listOf(
      DsaLabGraphNode("A", "A", 12f, 50f),
      DsaLabGraphNode("B", "B", 36f, 22f),
      DsaLabGraphNode("C", "C", 38f, 78f),
      DsaLabGraphNode("D", "D", 66f, 32f),
      DsaLabGraphNode("E", "E", 88f, 64f)
    )
    val edges = listOf(
      DsaLabGraphEdge("ts_ab", "A", "B", 2, true),
      DsaLabGraphEdge("ts_ac", "A", "C", 4, true),
      DsaLabGraphEdge("ts_bd", "B", "D", 3, true),
      DsaLabGraphEdge("ts_cd", "C", "D", 1, true),
      DsaLabGraphEdge("ts_ce", "C", "E", 5, true),
      DsaLabGraphEdge("ts_de", "D", "E", 2, true)
    )
    val steps = listOf(
      DsaLabAlgoStep(
        stepIndex = 0,
        title = "Count Incoming Prerequisites (In-Degree)",
        description = "Count incoming arrows: A has 0 prerequisites (ready first), B=1, C=1, D=2, E=2.",
        activeNodes = setOf("A"),
        nodeBadges = mapOf("A" to "in:0", "B" to "in:1", "C" to "in:1", "D" to "in:2", "E" to "in:2")
      ),
      DsaLabAlgoStep(
        stepIndex = 1,
        title = "Pick #1: Vertex A",
        description = "A has 0 incoming edges, so place A first. Removing A's arrows frees both B and C (in-degree drops to 0).",
        activeNodes = setOf("A"),
        visitedNodes = setOf("A"),
        selectedEdgeIds = setOf("ts_ab", "ts_ac"),
        candidateEdgeId = "ts_ab",
        nodeBadges = mapOf("A" to "#1", "B" to "in:0", "C" to "in:0", "D" to "in:2", "E" to "in:2")
      ),
      DsaLabAlgoStep(
        stepIndex = 2,
        title = "Pick #2: Vertex B",
        description = "Take B next: order is [A, B]. Completing B lowers D's remaining prerequisites from 2 to 1.",
        activeNodes = setOf("B"),
        visitedNodes = setOf("A", "B"),
        selectedEdgeIds = setOf("ts_ab", "ts_ac", "ts_bd"),
        candidateEdgeId = "ts_bd",
        nodeBadges = mapOf("A" to "#1", "B" to "#2", "C" to "in:0", "D" to "in:1", "E" to "in:2")
      ),
      DsaLabAlgoStep(
        stepIndex = 3,
        title = "Pick #3: Vertex C",
        description = "Take C next: order is [A, B, C]. Completing C unlocks D (in-degree 0) and lowers E to 1.",
        activeNodes = setOf("C"),
        visitedNodes = setOf("A", "B", "C"),
        selectedEdgeIds = setOf("ts_ab", "ts_ac", "ts_bd", "ts_cd", "ts_ce"),
        candidateEdgeId = "ts_cd",
        nodeBadges = mapOf("A" to "#1", "B" to "#2", "C" to "#3", "D" to "in:0", "E" to "in:1")
      ),
      DsaLabAlgoStep(
        stepIndex = 4,
        title = "Pick #4: Vertex D",
        description = "Take D next: order is [A, B, C, D]. Completing D->E unlocks the final vertex E.",
        activeNodes = setOf("D"),
        visitedNodes = setOf("A", "B", "C", "D"),
        selectedEdgeIds = setOf("ts_ab", "ts_ac", "ts_bd", "ts_cd", "ts_ce", "ts_de"),
        candidateEdgeId = "ts_de",
        nodeBadges = mapOf("A" to "#1", "B" to "#2", "C" to "#3", "D" to "#4", "E" to "in:0")
      ),
      DsaLabAlgoStep(
        stepIndex = 5,
        title = "Pick #5: Vertex E Complete",
        description = "All 5 vertices are ordered cleanly with every prerequisite respected: A -> B -> C -> D -> E.",
        activeNodes = setOf("E"),
        visitedNodes = setOf("A", "B", "C", "D", "E"),
        selectedEdgeIds = setOf("ts_ab", "ts_ac", "ts_bd", "ts_cd", "ts_ce", "ts_de"),
        nodeBadges = mapOf("A" to "#1", "B" to "#2", "C" to "#3", "D" to "#4", "E" to "#5")
      )
    )

    val javaCode = """
import java.util.*;

public class Main {
    public static void main(String[] args) {
        String[] names = {"A", "B", "C", "D", "E"};
        int n = names.length;
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());

        // Directed weighted DAG edges (to, weight)
        adj.get(0).add(new int[]{1, 2}); // A -> B (2)
        adj.get(0).add(new int[]{2, 4}); // A -> C (4)
        adj.get(1).add(new int[]{3, 3}); // B -> D (3)
        adj.get(2).add(new int[]{3, 1}); // C -> D (1)
        adj.get(2).add(new int[]{4, 5}); // C -> E (5)
        adj.get(3).add(new int[]{4, 2}); // D -> E (2)

        int[] indeg = new int[n];
        for (int u = 0; u < n; u++) {
            for (int[] edge : adj.get(u)) indeg[edge[0]]++;
        }

        Queue<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            if (indeg[i] == 0) q.offer(i);
        }

        List<String> order = new ArrayList<>();
        while (!q.isEmpty()) {
            int u = q.poll();
            order.add(names[u]);
            for (int[] edge : adj.get(u)) {
                int v = edge[0];
                if (--indeg[v] == 0) q.offer(v);
            }
        }

        System.out.println("Topological Order: " + String.join(" -> ", order));
    }
}
""".trimIndent()

    val pythonCode = """
from collections import deque

nodes = ["A", "B", "C", "D", "E"]
adj = {
    "A": [("B", 2), ("C", 4)],
    "B": [("D", 3)],
    "C": [("D", 1), ("E", 5)],
    "D": [("E", 2)],
    "E": []
}
indeg = {u: 0 for u in nodes}
for u in nodes:
    for v, _ in adj[u]:
        indeg[v] += 1

q = deque([u for u in nodes if indeg[u] == 0])
order = []
while q:
    u = q.popleft()
    order.append(u)
    for v, _ in adj[u]:
        indeg[v] -= 1
        if indeg[v] == 0:
            q.append(v)

print("Topological Order:", " -> ".join(order))
""".trimIndent()

    return DsaLabGraphAlgorithmCard(
      id = "topological_sort",
      orderNumber = 2,
      title = "Topological Sort",
      subtitle = "Line up tasks in a Directed Acyclic Graph using Kahn's BFS",
      studentExplanation = "Topological Sort orders tasks so every prerequisite runs before the tasks that depend on it—always picking whichever node currently has 0 incoming arrows.",
      sampleGraphInput = "DAG Vertices: A, B, C, D, E\nEdges: A->B (2), A->C (4), B->D (3), C->D (1), C->E (5), D->E (2)",
      complexity = "O(V + E)",
      accentColorHex = 0xFF7C3AED,
      isDirected = true,
      sampleGraphSummary = "5 DAG Nodes (A..E) • 6 Weighted Dependency Edges",
      javaCode = javaCode,
      pythonCode = pythonCode,
      nodes = nodes,
      edges = edges,
      steps = steps,
      finalResultTitle = "Final Result (DAG Order)",
      finalResultSummary = "Topological Order: A -> B -> C -> D -> E (Valid Acyclic Dependency Schedule)",
      expectedStdout = "Topological Order: A -> B -> C -> D -> E",
      expectedJavaStdout = "Topological Order: A -> B -> C -> D -> E"
    )
  }

  private fun kruskalCard(): DsaLabGraphAlgorithmCard {
    val nodes = listOf(
      DsaLabGraphNode("A", "A", 14f, 28f),
      DsaLabGraphNode("B", "B", 40f, 18f),
      DsaLabGraphNode("C", "C", 38f, 78f),
      DsaLabGraphNode("D", "D", 70f, 76f),
      DsaLabGraphNode("E", "E", 84f, 26f)
    )
    val edges = listOf(
      DsaLabGraphEdge("kr_ab", "A", "B", 1, false),
      DsaLabGraphEdge("kr_cd", "C", "D", 2, false),
      DsaLabGraphEdge("kr_bc", "B", "C", 3, false),
      DsaLabGraphEdge("kr_ac", "A", "C", 4, false),
      DsaLabGraphEdge("kr_de", "D", "E", 5, false),
      DsaLabGraphEdge("kr_be", "B", "E", 6, false)
    )
    val steps = listOf(
      DsaLabAlgoStep(
        stepIndex = 0,
        title = "Sort All Edges Lightest-to-Heaviest",
        description = "Sorted edges: A-B(1), C-D(2), B-C(3), A-C(4), D-E(5), B-E(6). Each vertex starts in its own group.",
        nodeBadges = mapOf("A" to "S1", "B" to "S2", "C" to "S3", "D" to "S4", "E" to "S5")
      ),
      DsaLabAlgoStep(
        stepIndex = 1,
        title = "Select A - B (weight 1)",
        description = "A and B are disconnected, so add edge A - B to the MST. Running Cost = 1.",
        activeNodes = setOf("A", "B"),
        visitedNodes = setOf("A", "B"),
        selectedEdgeIds = setOf("kr_ab"),
        candidateEdgeId = "kr_ab",
        nodeBadges = mapOf("A" to "MST", "B" to "MST", "C" to "S3", "D" to "S4", "E" to "S5")
      ),
      DsaLabAlgoStep(
        stepIndex = 2,
        title = "Select C - D (weight 2)",
        description = "C and D are disconnected, so add C - D to the MST. Running Cost = 1 + 2 = 3.",
        activeNodes = setOf("C", "D"),
        visitedNodes = setOf("A", "B", "C", "D"),
        selectedEdgeIds = setOf("kr_ab", "kr_cd"),
        candidateEdgeId = "kr_cd",
        nodeBadges = mapOf("A" to "MST", "B" to "MST", "C" to "MST", "D" to "MST", "E" to "S5")
      ),
      DsaLabAlgoStep(
        stepIndex = 3,
        title = "Select B - C (weight 3)",
        description = "Joins group {A, B} and group {C, D} with zero cycles! Running Cost = 3 + 3 = 6.",
        activeNodes = setOf("B", "C"),
        visitedNodes = setOf("A", "B", "C", "D"),
        selectedEdgeIds = setOf("kr_ab", "kr_cd", "kr_bc"),
        candidateEdgeId = "kr_bc",
        nodeBadges = mapOf("A" to "MST", "B" to "MST", "C" to "MST", "D" to "MST", "E" to "S5")
      ),
      DsaLabAlgoStep(
        stepIndex = 4,
        title = "Skip A - C (weight 4) — Creates a Cycle!",
        description = "A and C are already connected through B! Adding A - C would form loop A-B-C, so Kruskal skips it.",
        activeNodes = setOf("A", "C"),
        visitedNodes = setOf("A", "B", "C", "D"),
        selectedEdgeIds = setOf("kr_ab", "kr_cd", "kr_bc"),
        candidateEdgeId = "kr_ac",
        rejectedEdgeIds = setOf("kr_ac"),
        nodeBadges = mapOf("A" to "MST", "B" to "MST", "C" to "MST", "D" to "MST", "E" to "S5")
      ),
      DsaLabAlgoStep(
        stepIndex = 5,
        title = "Select D - E (weight 5) — MST Complete!",
        description = "Connects E with 4 edges covering all 5 nodes! Total MST Cost = 11.",
        activeNodes = setOf("D", "E"),
        visitedNodes = setOf("A", "B", "C", "D", "E"),
        selectedEdgeIds = setOf("kr_ab", "kr_cd", "kr_bc", "kr_de"),
        rejectedEdgeIds = setOf("kr_ac", "kr_be"),
        nodeBadges = mapOf("A" to "MST", "B" to "MST", "C" to "MST", "D" to "MST", "E" to "MST")
      )
    )

    val javaCode = """
import java.util.*;

public class Main {
    static class Edge implements Comparable<Edge> {
        int u, v, w;
        Edge(int u, int v, int w) { this.u = u; this.v = v; this.w = w; }
        public int compareTo(Edge o) { return Integer.compare(this.w, o.w); }
    }

    static int find(int[] parent, int x) {
        while (parent[x] != x) {
            parent[x] = parent[parent[x]];
            x = parent[x];
        }
        return x;
    }

    public static void main(String[] args) {
        String[] names = {"A", "B", "C", "D", "E"};
        List<Edge> edges = Arrays.asList(
            new Edge(0, 1, 1), // A-B(1)
            new Edge(2, 3, 2), // C-D(2)
            new Edge(1, 2, 3), // B-C(3)
            new Edge(0, 2, 4), // A-C(4)
            new Edge(3, 4, 5), // D-E(5)
            new Edge(1, 4, 6)  // B-E(6)
        );
        Collections.sort(edges);

        int[] parent = new int[names.length];
        for (int i = 0; i < parent.length; i++) parent[i] = i;

        List<String> mst = new ArrayList<>();
        int totalCost = 0;
        for (Edge e : edges) {
            int ru = find(parent, e.u), rv = find(parent, e.v);
            if (ru != rv) {
                parent[ru] = rv;
                mst.add(names[e.u] + "-" + names[e.v] + "(" + e.w + ")");
                totalCost += e.w;
            }
        }

        System.out.println("MST Edges: " + String.join(", ", mst));
        System.out.println("Total MST Cost: " + totalCost);
    }
}
""".trimIndent()

    val pythonCode = """
nodes = ["A", "B", "C", "D", "E"]
edges = [(1, "A", "B"), (2, "C", "D"), (3, "B", "C"), (4, "A", "C"), (5, "D", "E"), (6, "B", "E")]
parent = {v: v for v in nodes}

def find(x):
    while parent[x] != x:
        parent[x] = parent[parent[x]]
        x = parent[x]
    return x

mst = []
total_cost = 0
for w, u, v in sorted(edges):
    ru, rv = find(u), find(v)
    if ru != rv:
        parent[ru] = rv
        mst.append((u, v, w))
        total_cost += w

print("MST Edges:", [f"{u}-{v}({w})" for u, v, w in mst])
print("Total MST Cost:", total_cost)
""".trimIndent()

    return DsaLabGraphAlgorithmCard(
      id = "kruskal",
      orderNumber = 3,
      title = "Kruskal's Algorithm",
      subtitle = "Build a Minimum Spanning Tree by sorting edges and avoiding cycles",
      studentExplanation = "Kruskal picks the cheapest edges in the whole graph one by one, skipping any edge (like A - C) that would close a loop, until every node is connected.",
      sampleGraphInput = "Vertices: A, B, C, D, E\nUndirected Edges: A-B (1), C-D (2), B-C (3), A-C (4), D-E (5), B-E (6)",
      complexity = "O(E log E)",
      accentColorHex = 0xFF059669,
      isDirected = false,
      sampleGraphSummary = "5 Undirected Nodes (A..E) • 6 Weighted Edges",
      javaCode = javaCode,
      pythonCode = pythonCode,
      nodes = nodes,
      edges = edges,
      steps = steps,
      finalResultTitle = "Final Result (Minimum Spanning Tree)",
      finalResultSummary = "MST Edges: A-B(1), C-D(2), B-C(3), D-E(5) | Total MST Cost: 11 (Rejected cycles: A-C, B-E)",
      expectedStdout = "MST Edges: ['A-B(1)', 'C-D(2)', 'B-C(3)', 'D-E(5)']\nTotal MST Cost: 11",
      expectedJavaStdout = "MST Edges: A-B(1), C-D(2), B-C(3), D-E(5)\nTotal MST Cost: 11"
    )
  }

  private fun primCard(): DsaLabGraphAlgorithmCard {
    val nodes = listOf(
      DsaLabGraphNode("A", "A", 14f, 50f),
      DsaLabGraphNode("B", "B", 38f, 20f),
      DsaLabGraphNode("C", "C", 40f, 80f),
      DsaLabGraphNode("D", "D", 68f, 24f),
      DsaLabGraphNode("E", "E", 86f, 68f)
    )
    val edges = listOf(
      DsaLabGraphEdge("pr_ab", "A", "B", 2, false),
      DsaLabGraphEdge("pr_ac", "A", "C", 3, false),
      DsaLabGraphEdge("pr_bc", "B", "C", 1, false),
      DsaLabGraphEdge("pr_bd", "B", "D", 4, false),
      DsaLabGraphEdge("pr_cd", "C", "D", 5, false),
      DsaLabGraphEdge("pr_de", "D", "E", 2, false),
      DsaLabGraphEdge("pr_ce", "C", "E", 6, false)
    )
    val steps = listOf(
      DsaLabAlgoStep(
        stepIndex = 0,
        title = "Start Growing Tree from Root A",
        description = "Begin with Visited = {A}. Outgoing options from A are A - B (2) and A - C (3).",
        activeNodes = setOf("A"),
        visitedNodes = setOf("A"),
        nodeBadges = mapOf("A" to "Root")
      ),
      DsaLabAlgoStep(
        stepIndex = 1,
        title = "Pick Cheapest Cut Edge A - B (weight 2)",
        description = "From {A}, A - B (2) is cheaper than A - C (3). Add B to our growing tree (Cost = 2).",
        activeNodes = setOf("A", "B"),
        visitedNodes = setOf("A", "B"),
        selectedEdgeIds = setOf("pr_ab"),
        candidateEdgeId = "pr_ab",
        nodeBadges = mapOf("A" to "Root", "B" to "+2")
      ),
      DsaLabAlgoStep(
        stepIndex = 2,
        title = "Pick Cheapest Cut Edge B - C (weight 1)",
        description = "From {A, B}, B - C (1) beats A - C (3) and B - D (4)! Add C to the tree (Cost = 3).",
        activeNodes = setOf("B", "C"),
        visitedNodes = setOf("A", "B", "C"),
        selectedEdgeIds = setOf("pr_ab", "pr_bc"),
        candidateEdgeId = "pr_bc",
        rejectedEdgeIds = setOf("pr_ac"),
        nodeBadges = mapOf("A" to "Root", "B" to "+2", "C" to "+1")
      ),
      DsaLabAlgoStep(
        stepIndex = 3,
        title = "Pick Cheapest Cut Edge B - D (weight 4)",
        description = "Among edges leaving {A, B, C} (B-D=4, C-D=5, C-E=6), B - D (4) is smallest. Add D (Cost = 7).",
        activeNodes = setOf("B", "D"),
        visitedNodes = setOf("A", "B", "C", "D"),
        selectedEdgeIds = setOf("pr_ab", "pr_bc", "pr_bd"),
        candidateEdgeId = "pr_bd",
        rejectedEdgeIds = setOf("pr_ac", "pr_cd"),
        nodeBadges = mapOf("A" to "Root", "B" to "+2", "C" to "+1", "D" to "+4")
      ),
      DsaLabAlgoStep(
        stepIndex = 4,
        title = "Pick Cheapest Cut Edge D - E (weight 2)",
        description = "D - E (2) beats C - E (6). All 5 nodes are now connected in Prim's MST! Total Cost = 9.",
        activeNodes = setOf("D", "E"),
        visitedNodes = setOf("A", "B", "C", "D", "E"),
        selectedEdgeIds = setOf("pr_ab", "pr_bc", "pr_bd", "pr_de"),
        candidateEdgeId = "pr_de",
        rejectedEdgeIds = setOf("pr_ac", "pr_cd", "pr_ce"),
        nodeBadges = mapOf("A" to "Root", "B" to "+2", "C" to "+1", "D" to "+4", "E" to "+2")
      )
    )

    val javaCode = """
import java.util.*;

public class Main {
    public static void main(String[] args) {
        String[] names = {"A", "B", "C", "D", "E"};
        int n = names.length;
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());

        int[][] raw = {
            {0,1,2}, {0,2,3}, {1,2,1}, {1,3,4}, {2,3,5}, {3,4,2}, {2,4,6}
        };
        for (int[] e : raw) {
            adj.get(e[0]).add(new int[]{e[1], e[2]});
            adj.get(e[1]).add(new int[]{e[0], e[2]});
        }

        boolean[] visited = new boolean[n];
        // int[]{weight, from, to}
        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        visited[0] = true;
        for (int[] edge : adj.get(0)) pq.offer(new int[]{edge[1], 0, edge[0]});

        List<String> mst = new ArrayList<>();
        int totalCost = 0;
        while (!pq.isEmpty() && mst.size() < n - 1) {
            int[] cur = pq.poll();
            int w = cur[0], u = cur[1], v = cur[2];
            if (visited[v]) continue;
            visited[v] = true;
            mst.add(names[u] + "-" + names[v] + "(" + w + ")");
            totalCost += w;
            for (int[] nxt : adj.get(v)) {
                if (!visited[nxt[0]]) pq.offer(new int[]{nxt[1], v, nxt[0]});
            }
        }

        System.out.println("Prim MST: " + String.join(", ", mst));
        System.out.println("Total MST Cost: " + totalCost);
    }
}
""".trimIndent()

    val pythonCode = """
import heapq

adj = {
    "A": [("B", 2), ("C", 3)],
    "B": [("A", 2), ("C", 1), ("D", 4)],
    "C": [("A", 3), ("B", 1), ("D", 5), ("E", 6)],
    "D": [("B", 4), ("C", 5), ("E", 2)],
    "E": [("C", 6), ("D", 2)]
}
visited = {"A"}
heap = [(w, "A", v) for v, w in adj["A"]]
heapq.heapify(heap)
mst = []
total_cost = 0

while heap and len(visited) < len(adj):
    w, u, v = heapq.heappop(heap)
    if v in visited:
        continue
    visited.add(v)
    mst.append((u, v, w))
    total_cost += w
    for nxt, nw in adj[v]:
        if nxt not in visited:
            heapq.heappush(heap, (nw, v, nxt))

print("Prim MST:", [f"{u}-{v}({w})" for u, v, w in mst])
print("Total MST Cost:", total_cost)
""".trimIndent()

    return DsaLabGraphAlgorithmCard(
      id = "prim",
      orderNumber = 4,
      title = "Prim's Algorithm",
      subtitle = "Grow one connected MST outward from starting vertex A",
      studentExplanation = "Prim's Algorithm grows a single tree starting at A: at every step it simply grabs the lightest edge connecting a visited node to an unvisited node.",
      sampleGraphInput = "Root: A | Vertices: A, B, C, D, E\nEdges: A-B (2), A-C (3), B-C (1), B-D (4), C-D (5), D-E (2), C-E (6)",
      complexity = "O(E log V)",
      accentColorHex = 0xFF0D9488,
      isDirected = false,
      sampleGraphSummary = "5 Undirected Nodes (A..E) • 7 Weighted Edges",
      javaCode = javaCode,
      pythonCode = pythonCode,
      nodes = nodes,
      edges = edges,
      steps = steps,
      finalResultTitle = "Final Result (Prim's MST from A)",
      finalResultSummary = "MST Edges: A-B(2), B-C(1), B-D(4), D-E(2) | Total MST Cost: 9",
      expectedStdout = "Prim MST: ['A-B(2)', 'B-C(1)', 'B-D(4)', 'D-E(2)']\nTotal MST Cost: 9",
      expectedJavaStdout = "Prim MST: A-B(2), B-C(1), B-D(4), D-E(2)\nTotal MST Cost: 9"
    )
  }

  private fun dijkstraCard(): DsaLabGraphAlgorithmCard {
    val nodes = listOf(
      DsaLabGraphNode("A", "A", 12f, 50f),
      DsaLabGraphNode("C", "C", 36f, 78f),
      DsaLabGraphNode("B", "B", 42f, 22f),
      DsaLabGraphNode("D", "D", 68f, 34f),
      DsaLabGraphNode("E", "E", 88f, 64f)
    )
    val edges = listOf(
      DsaLabGraphEdge("dj_ab", "A", "B", 4, true),
      DsaLabGraphEdge("dj_ac", "A", "C", 2, true),
      DsaLabGraphEdge("dj_cb", "C", "B", 1, true),
      DsaLabGraphEdge("dj_cd", "C", "D", 7, true),
      DsaLabGraphEdge("dj_bd", "B", "D", 3, true),
      DsaLabGraphEdge("dj_de", "D", "E", 2, true),
      DsaLabGraphEdge("dj_be", "B", "E", 8, true)
    )
    val steps = listOf(
      DsaLabAlgoStep(
        stepIndex = 0,
        title = "Initialize Min-Heap at Source A (0)",
        description = "Set dist[A] = 0 and all other distances to INF. Push (0, A) into the priority queue.",
        activeNodes = setOf("A"),
        visitedNodes = setOf("A"),
        nodeBadges = mapOf("A" to "0", "B" to "INF", "C" to "INF", "D" to "INF", "E" to "INF")
      ),
      DsaLabAlgoStep(
        stepIndex = 1,
        title = "Settle A (0) & Relax Outgoing Edges",
        description = "From A(0): C gets distance 2 (via A->C) and B gets distance 4 (via A->B).",
        activeNodes = setOf("A"),
        visitedNodes = setOf("A"),
        selectedEdgeIds = setOf("dj_ac", "dj_ab"),
        candidateEdgeId = "dj_ac",
        nodeBadges = mapOf("A" to "0", "C" to "2", "B" to "4", "D" to "INF", "E" to "INF")
      ),
      DsaLabAlgoStep(
        stepIndex = 2,
        title = "Pick Closest C (2) -> Improve B to 3",
        description = "C -> B (weight 1) gives 2 + 1 = 3, beating direct A -> B (4)! Also sets tentative D = 9.",
        activeNodes = setOf("C", "B"),
        visitedNodes = setOf("A", "C"),
        selectedEdgeIds = setOf("dj_ac", "dj_cb"),
        candidateEdgeId = "dj_cb",
        rejectedEdgeIds = setOf("dj_ab"),
        nodeBadges = mapOf("A" to "0", "C" to "2", "B" to "3", "D" to "9", "E" to "INF")
      ),
      DsaLabAlgoStep(
        stepIndex = 3,
        title = "Pick Closest B (3) -> Improve D to 6",
        description = "B -> D (weight 3) gives 3 + 3 = 6, beating C -> D (9)! Also sets tentative E = 3 + 8 = 11.",
        activeNodes = setOf("B", "D"),
        visitedNodes = setOf("A", "C", "B"),
        selectedEdgeIds = setOf("dj_ac", "dj_cb", "dj_bd"),
        candidateEdgeId = "dj_bd",
        rejectedEdgeIds = setOf("dj_ab", "dj_cd"),
        nodeBadges = mapOf("A" to "0", "C" to "2", "B" to "3", "D" to "6", "E" to "11")
      ),
      DsaLabAlgoStep(
        stepIndex = 4,
        title = "Pick D (6) -> Shortest Path A -> E = 8",
        description = "D -> E (weight 2) gives 6 + 2 = 8, beating B -> E (11). Shortest path: A -> C -> B -> D -> E (Cost: 8).",
        activeNodes = setOf("D", "E"),
        visitedNodes = setOf("A", "C", "B", "D", "E"),
        selectedEdgeIds = setOf("dj_ac", "dj_cb", "dj_bd", "dj_de"),
        candidateEdgeId = "dj_de",
        rejectedEdgeIds = setOf("dj_ab", "dj_cd", "dj_be"),
        nodeBadges = mapOf("A" to "0", "C" to "2", "B" to "3", "D" to "6", "E" to "8")
      )
    )

    val javaCode = """
import java.util.*;

public class Main {
    public static void main(String[] args) {
        String[] names = {"A", "B", "C", "D", "E"};
        int n = names.length;
        List<List<int[]>> adj = new ArrayList<>();
        for (int i = 0; i < n; i++) adj.add(new ArrayList<>());

        adj.get(0).add(new int[]{1, 4}); // A -> B (4)
        adj.get(0).add(new int[]{2, 2}); // A -> C (2)
        adj.get(2).add(new int[]{1, 1}); // C -> B (1)
        adj.get(2).add(new int[]{3, 7}); // C -> D (7)
        adj.get(1).add(new int[]{3, 3}); // B -> D (3)
        adj.get(3).add(new int[]{4, 2}); // D -> E (2)
        adj.get(1).add(new int[]{4, 8}); // B -> E (8)

        int[] dist = new int[n];
        int[] parent = new int[n];
        Arrays.fill(dist, Integer.MAX_VALUE);
        Arrays.fill(parent, -1);
        dist[0] = 0;

        PriorityQueue<int[]> pq = new PriorityQueue<>(Comparator.comparingInt(a -> a[0]));
        pq.offer(new int[]{0, 0});

        while (!pq.isEmpty()) {
            int[] top = pq.poll();
            int d = top[0], u = top[1];
            if (d > dist[u]) continue;
            for (int[] edge : adj.get(u)) {
                int v = edge[0], w = edge[1];
                if (d + w < dist[v]) {
                    dist[v] = d + w;
                    parent[v] = u;
                    pq.offer(new int[]{dist[v], v});
                }
            }
        }

        List<String> path = new ArrayList<>();
        for (int cur = 4; cur != -1; cur = parent[cur]) path.add(names[cur]);
        Collections.reverse(path);

        System.out.println("Distances: A=" + dist[0] + ", B=" + dist[1] + ", C=" + dist[2] + ", D=" + dist[3] + ", E=" + dist[4]);
        System.out.println("Shortest Path A->E: " + String.join(" -> ", path) + " | Cost: " + dist[4]);
    }
}
""".trimIndent()

    val pythonCode = """
import heapq

adj = {
    "A": [("B", 4), ("C", 2)],
    "B": [("D", 3), ("E", 8)],
    "C": [("B", 1), ("D", 7)],
    "D": [("E", 2)],
    "E": []
}
dist = {u: float("inf") for u in adj}
parent = {}
dist["A"] = 0
pq = [(0, "A")]

while pq:
    d, u = heapq.heappop(pq)
    if d > dist[u]:
        continue
    for v, w in adj[u]:
        if d + w < dist[v]:
            dist[v] = d + w
            parent[v] = u
            heapq.heappush(pq, (dist[v], v))

path = []
cur = "E"
while cur in parent or cur == "A":
    path.append(cur)
    if cur == "A":
        break
    cur = parent[cur]

print("Distances:", dist)
print("Shortest Path A->E:", " -> ".join(reversed(path)), "Cost:", dist["E"])
""".trimIndent()

    return DsaLabGraphAlgorithmCard(
      id = "dijkstra",
      orderNumber = 5,
      title = "Dijkstra's Algorithm",
      subtitle = "Find fastest shortest paths using a priority queue (non-negative weights)",
      studentExplanation = "Dijkstra always locks in the closest unvisited node next and checks if traveling through it gives shorter routes to neighbors—like reaching B in cost 3 via C instead of 4 directly.",
      sampleGraphInput = "Source: A | Vertices: A, B, C, D, E\nEdges: A->C (2), A->B (4), C->B (1), C->D (7), B->D (3), D->E (2), B->E (8)",
      complexity = "O((V + E) log V)",
      accentColorHex = 0xFFD97706,
      isDirected = true,
      sampleGraphSummary = "5 Directed Nodes (A..E) • 7 Weighted Edges",
      javaCode = javaCode,
      pythonCode = pythonCode,
      nodes = nodes,
      edges = edges,
      steps = steps,
      finalResultTitle = "Final Result (Shortest Path from A)",
      finalResultSummary = "Distances: A=0, C=2, B=3, D=6, E=8 | Shortest Path A->E: A -> C -> B -> D -> E (Cost: 8)",
      expectedStdout = "Distances: {'A': 0, 'B': 3, 'C': 2, 'D': 6, 'E': 8}\nShortest Path A->E: A -> C -> B -> D -> E Cost: 8",
      expectedJavaStdout = "Distances: A=0, B=3, C=2, D=6, E=8\nShortest Path A->E: A -> C -> B -> D -> E | Cost: 8"
    )
  }
}
