package com.example.data.dsanotes

import com.example.model.CompilerLanguage
import com.example.model.DsaNotesDiagramType
import com.example.model.DsaNotesProgramExample
import com.example.model.DsaNotesTopic

internal val dsaNotesTopicsPart2: List<DsaNotesTopic> = listOf(
  // 8. Heap / Priority Queue
  DsaNotesTopic(
    id = "heap_priority_queue",
    order = 8,
    title = "Heap / Priority Queue",
    subtitle = "Binary heaps, O(log n) priority extraction, Top-K streams, and two-heap medians",
    knowBeforeYouStart = listOf(
      "Min-heap vs max-heap",
      "push/pop O(log n), peek O(1)",
      "Heapify O(n)",
      "Top-K pattern"
    ),
    introduction = "A Heap (Priority Queue) gives O(1) access to the smallest or largest element in a dynamic collection and updates in O(log n) when items arrive or leave.",
    definition = "A Binary Heap is a complete binary tree stored compactly in an array (left = 2i+1, right = 2i+2, parent = (i-1)/2) satisfying the heap-order invariant: parent <= children (min-heap) or parent >= children (max-heap).",
    detailedExplanation = "For Top-K problems, counter-intuitively use a MIN-heap of size K to find the K LARGEST elements: whenever heap size exceeds K, pop the smallest item, leaving the K largest surviving in O(n log k) time and O(k) space! Conversely, maintain a MAX-heap of size K for K Closest / K Smallest. Two balanced heaps (max-heap for lower half, min-heap for upper half) maintain a streaming median in O(log n) per insert.",
    importantConcepts = listOf(
      "Top-K Largest -> Min-Heap of fixed size K (root is the Kth largest!).",
      "Top-K Smallest / Closest -> Max-Heap of fixed size K.",
      "Bottom-up Floyd heapify builds a heap from n items in O(n), not O(n log n).",
      "Two-Heap Median keeps sizes within 1 so median is top or average of two tops.",
      "K-way merge pushes 1 head per list into a min-heap of size K."
    ),
    howItWorks = "1) Push new item at array end and sift-up while it violates parent priority.\n2) To pop root, swap root with last element, shrink size, and sift-down toward higher-priority child.\n3) For Top-K, push item then pop immediately whenever size > K.",
    advantages = listOf(
      "O(1) extremum peek and O(log n) updates vs O(n log n) full re-sorting.",
      "Bounded O(k) memory when tracking Top-K items over massive streams."
    ),
    applications = listOf(
      "Dijkstra shortest path, Prim MST, Task/CPU schedulers, and event timers.",
      "K-way external merge sort and streaming quantiles / median tracking."
    ),
    syntaxSummary = "C++: priority_queue<int, vector<int>, greater<int>> minH;\nJava: PriorityQueue<Integer> minH = new PriorityQueue<>();\nPython: heapq.heappush(h, x); heapq.heappop(h)",
    diagramType = DsaNotesDiagramType.HEAP_PRIORITY_QUEUE,
    diagramCaption = "Complete binary min-heap tree and its underlying array index mapping.",
    timeComplexity = "Peek: O(1) | Push / Pop: O(log n) | Heapify: O(n) | Top-K: O(n log k)",
    spaceComplexity = "O(k) for bounded Top-K | O(n) for full heap",
    interviewPrepNotes = listOf(
      "Note Python heapq only provides a MIN-heap natively — negate numbers (-x) for a max-heap.",
      "Note C++ std::priority_queue defaults to MAX-heap — pass greater<T> for min-heap.",
      "Clarify whether Kth Largest allows duplicates (standard LeetCode counts duplicates)."
    ),
    runnableExamples = listOf(
      DsaNotesProgramExample(
        language = CompilerLanguage.C,
        title = "Min-Heap for Kth Largest Element in C",
        problemStatement = "Build a size-k min-heap manually in C to find the Kth largest element in O(n log k).",
        sourceCode = """
#include <stdio.h>

void swap(int* a, int* b) { int t = *a; *a = *b; *b = t; }

void siftUp(int h[], int i) {
    while (i > 0 && h[(i - 1) / 2] > h[i]) {
        swap(&h[(i - 1) / 2], &h[i]);
        i = (i - 1) / 2;
    }
}

void siftDown(int h[], int sz, int i) {
    while (2 * i + 1 < sz) {
        int s = 2 * i + 1;
        if (s + 1 < sz && h[s + 1] < h[s]) s++;
        if (h[i] <= h[s]) break;
        swap(&h[i], &h[s]);
        i = s;
    }
}

int main(void) {
    int n, k, x;
    if (scanf("%d %d", &n, &k) != 2) return 0;
    int h[100], sz = 0;
    for (int i = 0; i < n; i++) {
        scanf("%d", &x);
        if (sz < k) {
            h[sz++] = x;
            siftUp(h, sz - 1);
        } else if (x > h[0]) {
            h[0] = x;
            siftDown(h, sz, 0);
        }
    }
    printf("%d\n", h[0]);
    return 0;
}
""".trimIndent(),
        sampleInput = "6 2\n3 2 1 5 6 4",
        expectedOutput = "5",
        stepByStepExplanation = "Maintains a min-heap of size k=2 holding the 2 largest seen elements; root h[0]=5 is the 2nd largest.",
        timeComplexity = "O(n log k)",
        spaceComplexity = "O(k)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.CPP,
        title = "Min-Heap Priority Queue in C++",
        problemStatement = "Find the Kth largest element using C++ std::priority_queue min-heap.",
        sourceCode = """
#include <functional>
#include <iostream>
#include <queue>
#include <vector>
using namespace std;

int main() {
    int n, k, x;
    if (!(cin >> n >> k)) return 0;
    priority_queue<int, vector<int>, greater<int>> minH;
    for (int i = 0; i < n; ++i) {
        cin >> x;
        minH.push(x);
        if ((int)minH.size() > k) minH.pop();
    }
    cout << minH.top() << "\n";
    return 0;
}
""".trimIndent(),
        sampleInput = "6 2\n3 2 1 5 6 4",
        expectedOutput = "5",
        stepByStepExplanation = "Pushes each element into a min-heap and pops whenever size exceeds k.",
        timeComplexity = "O(n log k)",
        spaceComplexity = "O(k)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.JAVA,
        title = "PriorityQueue Top-K in Java",
        problemStatement = "Find the Kth largest value using Java PriorityQueue.",
        sourceCode = """
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int n = sc.nextInt(), k = sc.nextInt();
        PriorityQueue<Integer> pq = new PriorityQueue<>();
        for (int i = 0; i < n; i++) {
            pq.offer(sc.nextInt());
            if (pq.size() > k) pq.poll();
        }
        System.out.println(pq.peek());
    }
}
""".trimIndent(),
        sampleInput = "6 2\n3 2 1 5 6 4",
        expectedOutput = "5",
        stepByStepExplanation = "Java PriorityQueue is a min-heap by default, so polling on size > k preserves top k items.",
        timeComplexity = "O(n log k)",
        spaceComplexity = "O(k)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.PYTHON,
        title = "heapq Min-Heap in Python",
        problemStatement = "Compute Kth largest number using Python heapq.",
        sourceCode = """
import heapq, sys

data = list(map(int, sys.stdin.read().split()))
if data:
    n, k = data[0], data[1]
    h = []
    for x in data[2:2 + n]:
        heapq.heappush(h, x)
        if len(h) > k:
            heapq.heappop(h)
    print(h[0])
""".trimIndent(),
        sampleInput = "6 2\n3 2 1 5 6 4",
        expectedOutput = "5",
        stepByStepExplanation = "Keeps heap length <= k; root h[0] is the Kth largest.",
        timeComplexity = "O(n log k)",
        spaceComplexity = "O(k)"
      )
    ),
    expectedQuestionCount = 6
  ),

  // 9. Backtracking
  DsaNotesTopic(
    id = "backtracking",
    order = 9,
    title = "Backtracking",
    subtitle = "State-space recursion trees, choose-explore-unchoose templates, and constraint pruning",
    knowBeforeYouStart = listOf(
      "Recursion tree",
      "Choose -> explore -> un-choose",
      "Pruning",
      "Handling duplicates (sort + skip)"
    ),
    introduction = "Backtracking systematically explores all valid combinations, permutations, or constraint-satisfying configurations by building partial candidates incrementally and abandoning invalid branches early.",
    definition = "Backtracking is depth-first search over an implicit decision tree using the invariant Choose -> Explore -> Un-choose so a single mutable state buffer generates every valid solution without copying at every node (except when storing final answers).",
    detailedExplanation = "Drawing the recursion tree clarifies every backtracking problem immediately. Use a `start` index for combinations/subsets (avoiding permutations of the same set), or a `used[]` array for permutations. When the input contains duplicates, sort the array first and skip `if (i > start && nums[i] == nums[i - 1])` so identical sibling branches are never explored twice. Prune invalid partial states immediately (e.g., remaining sum < 0, column/diagonal conflict in N-Queens).",
    importantConcepts = listOf(
      "Subsets / Combinations pass start + 1 (or i if reuse allowed) to avoid order permutations.",
      "Duplicate elimination: sort input, then skip i > start && nums[i] == nums[i - 1].",
      "Copy path into results (`result.add(new ArrayList<>(path))`), never add reference directly!",
      "Pruning cuts exponential branches dramatically (e.g. Sudoku row/col/box bitmasks or sets).",
      "Grid backtracking (Word Search) temporarily marks cell '#' before recursing and restores on exit."
    ),
    howItWorks = "1) Base case: if current candidate is complete, copy it into solutions and return.\n2) Iterate over valid choices from current state.\n3) Prune duplicates or constraint violations.\n4) CHOOSE (append/mark) -> EXPLORE (recurse) -> UN-CHOOSE (pop/unmark).",
    advantages = listOf(
      "Reuses one path buffer so memory overhead is proportional to recursion depth O(n), not O(2^n).",
      "Pruning handles complex constraint satisfaction problems cleanly."
    ),
    applications = listOf(
      "Combinatorial search, N-Queens, Sudoku, regex/glob matching, and puzzle solvers.",
      "Compiler parsing, constraint programming, and route enumeration."
    ),
    syntaxSummary = "void dfs(int start) {\n  res.add(copy(path));\n  for (int i = start; i < n; i++) {\n    path.push(nums[i]);\n    dfs(i + 1);\n    path.pop();\n  }\n}",
    diagramType = DsaNotesDiagramType.BACKTRACKING,
    diagramCaption = "Decision tree showing Choose -> Explore -> Un-choose branches and pruning.",
    timeComplexity = "Subsets: O(n * 2^n) | Permutations: O(n * n!) | Pruned: depends on constraints",
    spaceComplexity = "O(n) recursion depth + path buffer (excluding output storage)",
    interviewPrepNotes = listOf(
      "Always copy `path` when adding to `ans`, otherwise later un-choose pops will mutate saved results to empty!",
      "Draw the first 2 levels of the recursion tree out loud before coding.",
      "Know exact branching factor and depth to state exponential Big-O accurately."
    ),
    runnableExamples = listOf(
      DsaNotesProgramExample(
        language = CompilerLanguage.C,
        title = "Backtracking Subsets Generator in C",
        problemStatement = "Read n distinct sorted integers and print all 2^n subsets using choose/explore/un-choose.",
        sourceCode = """
#include <stdio.h>

int n, a[12], path[12];

void dfs(int idx, int pLen) {
    printf("[");
    for (int i = 0; i < pLen; i++) {
        printf("%d%s", path[i], (i + 1 == pLen) ? "" : ",");
    }
    printf("]\n");
    for (int i = idx; i < n; i++) {
        path[pLen] = a[i];
        dfs(i + 1, pLen + 1);
    }
}

int main(void) {
    if (scanf("%d", &n) != 1) return 0;
    for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    dfs(0, 0);
    return 0;
}
""".trimIndent(),
        sampleInput = "3\n1 2 3",
        expectedOutput = "[]\n[1]\n[1,2]\n[1,2,3]\n[1,3]\n[2]\n[2,3]\n[3]",
        stepByStepExplanation = "Records current path on entry, then branches over remaining indices i >= idx.",
        timeComplexity = "O(n * 2^n)",
        spaceComplexity = "O(n)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.CPP,
        title = "Backtracking Subsets in C++",
        problemStatement = "Generate all subsets of n integers via choose-explore-unchoose recursion.",
        sourceCode = """
#include <iostream>
#include <vector>
using namespace std;

void dfs(int idx, const vector<int>& a, vector<int>& path) {
    cout << "[";
    for (size_t i = 0; i < path.size(); ++i) cout << path[i] << (i + 1 == path.size() ? "" : ",");
    cout << "]\n";
    for (size_t i = idx; i < a.size(); ++i) {
        path.push_back(a[i]);
        dfs(i + 1, a, path);
        path.pop_back();
    }
}

int main() {
    int n;
    if (!(cin >> n)) return 0;
    vector<int> a(n), path;
    for (int i = 0; i < n; ++i) cin >> a[i];
    dfs(0, a, path);
    return 0;
}
""".trimIndent(),
        sampleInput = "3\n1 2 3",
        expectedOutput = "[]\n[1]\n[1,2]\n[1,2,3]\n[1,3]\n[2]\n[2,3]\n[3]",
        stepByStepExplanation = "Maintains a single mutable path vector across recursive calls.",
        timeComplexity = "O(n * 2^n)",
        spaceComplexity = "O(n)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.JAVA,
        title = "Backtracking Subsets in Java",
        problemStatement = "Generate power set of an array using recursive backtracking.",
        sourceCode = """
import java.util.*;

public class Main {
    static void dfs(int idx, int[] a, List<Integer> path) {
        System.out.println(path.toString().replace(" ", ""));
        for (int i = idx; i < a.length; i++) {
            path.add(a[i]);
            dfs(i + 1, a, path);
            path.remove(path.size() - 1);
        }
    }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int n = sc.nextInt();
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        dfs(0, a, new ArrayList<>());
    }
}
""".trimIndent(),
        sampleInput = "3\n1 2 3",
        expectedOutput = "[]\n[1]\n[1,2]\n[1,2,3]\n[1,3]\n[2]\n[2,3]\n[3]",
        stepByStepExplanation = "Adds element, explores i + 1, then removes last element on backtrack.",
        timeComplexity = "O(n * 2^n)",
        spaceComplexity = "O(n)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.PYTHON,
        title = "Backtracking Subsets in Python",
        problemStatement = "Produce all subsets using choose-explore-unchoose backtracking.",
        sourceCode = """
import sys

data = list(map(int, sys.stdin.read().split()))
if data:
    n = data[0]
    a = data[1:1 + n]
    path = []
    def dfs(idx):
        print("[" + ",".join(map(str, path)) + "]")
        for i in range(idx, n):
            path.append(a[i])
            dfs(i + 1)
            path.pop()
    dfs(0)
""".trimIndent(),
        sampleInput = "3\n1 2 3",
        expectedOutput = "[]\n[1]\n[1,2]\n[1,2,3]\n[1,3]\n[2]\n[2,3]\n[3]",
        stepByStepExplanation = "Explores all inclusion paths while keeping recursion depth <= n.",
        timeComplexity = "O(n * 2^n)",
        spaceComplexity = "O(n)"
      )
    ),
    expectedQuestionCount = 8
  ),

  // 10. Graphs
  DsaNotesTopic(
    id = "graphs",
    order = 10,
    title = "Graphs",
    subtitle = "BFS/DFS traversal, grid flood-fill, Topological Sort, Union-Find DSU, and Dijkstra",
    knowBeforeYouStart = listOf(
      "Representation: adjacency list / matrix",
      "BFS & DFS",
      "Visited set",
      "Grid as graph (4 directions)",
      "Topological sort",
      "Union-Find (DSU)",
      "Dijkstra basics"
    ),
    introduction = "Graphs generalize trees to arbitrary networks of vertices and edges—directed or undirected, weighted or unweighted—modeling grids, dependencies, social networks, and routing.",
    definition = "A Graph G = (V, E) consists of vertices V connected by edges E, typically represented as an Adjacency List of size V + E. Traversals avoid cycles with a visited set.",
    detailedExplanation = "Pick the right graph tool by question shape: Unweighted shortest path or multi-source spreading (Rotting Oranges, Word Ladder) -> BFS; Connected components or cycle detection in undirected graphs -> DFS or Union-Find (Disjoint Set Union with path compression + union by rank); Prerequisite / dependency DAG ordering -> Kahn's Topological Sort using indegree == 0 queue; Non-negative weighted shortest paths -> Dijkstra with a Min-Heap.",
    importantConcepts = listOf(
      "4-directional grid neighbors: dr = {-1,1,0,0}, dc = {0,0,-1,1}; check bounds before indexing.",
      "BFS guarantees minimum steps in unweighted graphs; mark visited WHEN ENQUEUING (not popping!) to prevent duplicates.",
      "Kahn's Topological Sort: count indegree[v], enqueue 0-indegree nodes, peel edges; processed < V implies a cycle.",
      "Union-Find DSU: find(x) compresses parent pointers; union(u, v) returns false if already connected (cycle found).",
      "Dijkstra: skip stale heap entries when d > dist[u]; fails if negative edge weights exist (use Bellman-Ford)."
    ),
    howItWorks = "1) Build adjacency list (or treat 2D grid cells as implicit vertices).\n2) Choose BFS queue (shortest hops / level waves / multi-source), DFS (reachability / flood fill), Kahn (DAG order), DSU (connectivity), or Min-Heap Dijkstra (weighted cost).\n3) Track visited/distance carefully to guarantee O(V + E) or O(E log V).",
    advantages = listOf(
      "Models any relational or dependency structure cleanly.",
      "Adjacency lists consume only O(V + E) space for sparse real-world graphs."
    ),
    applications = listOf(
      "GPS navigation, build-system task scheduling, package dependency resolution.",
      "Social graph clustering, network latency routing, and image segmentation flood fill."
    ),
    syntaxSummary = "BFS: q.push(start); vis[start]=1; while(!q.empty()){ u=q.pop(); for(v: adj[u]) if(!vis[v]){ vis[v]=1; q.push(v); } }",
    diagramType = DsaNotesDiagramType.GRAPHS,
    diagramCaption = "Directed/undirected graph vertices with adjacency list, BFS wave layers, and DSU.",
    timeComplexity = "BFS/DFS/Topo: O(V + E) | DSU: O(alpha(V)) ~ O(1) | Dijkstra: O(E log V)",
    spaceComplexity = "Adjacency List + visited/dist: O(V + E)",
    interviewPrepNotes = listOf(
      "Always clarify directed vs undirected, connected vs disconnected (loop over all V!), and weighted vs unweighted.",
      "In BFS, mark nodes visited immediately before pushing into the queue to avoid exponential re-queuing.",
      "Know both cycle detection for directed (3-color DFS or Kahn's indegree) and undirected graphs (parent check or DSU)."
    ),
    runnableExamples = listOf(
      DsaNotesProgramExample(
        language = CompilerLanguage.C,
        title = "Graph BFS Shortest Distances in C",
        problemStatement = "Given V vertices, E undirected edges, and start vertex S, print BFS traversal order and hop distances.",
        sourceCode = """
#include <stdio.h>

int main(void) {
    int v, e, s;
    if (scanf("%d %d %d", &v, &e, &s) != 3) return 0;
    int adj[50][50] = {0}, deg[50] = {0};
    for (int i = 0; i < e; i++) {
        int a, b;
        scanf("%d %d", &a, &b);
        adj[a][deg[a]++] = b;
        adj[b][deg[b]++] = a;
    }
    int dist[50], q[50], front = 0, back = 0;
    for (int i = 0; i < v; i++) dist[i] = -1;
    dist[s] = 0;
    q[back++] = s;
    printf("Order:");
    while (front < back) {
        int u = q[front++];
        printf(" %d", u);
        for (int i = 0; i < deg[u]; i++) {
            int nxt = adj[u][i];
            if (dist[nxt] == -1) {
                dist[nxt] = dist[u] + 1;
                q[back++] = nxt;
            }
        }
    }
    printf(" | Dist:");
    for (int i = 0; i < v; i++) printf(" %d", dist[i]);
    printf("\n");
    return 0;
}
""".trimIndent(),
        sampleInput = "5 5 0\n0 1\n0 2\n1 3\n2 4\n3 4",
        expectedOutput = "Order: 0 1 2 3 4 | Dist: 0 1 1 2 2",
        stepByStepExplanation = "Marks dist[nxt] = dist[u] + 1 at enqueue time so each vertex enters the queue at most once.",
        timeComplexity = "O(V + E)",
        spaceComplexity = "O(V + E)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.CPP,
        title = "Adjacency List BFS in C++",
        problemStatement = "Traverse an undirected graph from source S and report shortest unweighted hop counts.",
        sourceCode = """
#include <iostream>
#include <queue>
#include <vector>
using namespace std;

int main() {
    int v, e, s;
    if (!(cin >> v >> e >> s)) return 0;
    vector<vector<int>> adj(v);
    for (int i = 0; i < e; ++i) {
        int a, b; cin >> a >> b;
        adj[a].push_back(b);
        adj[b].push_back(a);
    }
    vector<int> dist(v, -1), order;
    queue<int> q;
    dist[s] = 0;
    q.push(s);
    while (!q.empty()) {
        int u = q.front(); q.pop();
        order.push_back(u);
        for (int nxt : adj[u]) {
            if (dist[nxt] == -1) {
                dist[nxt] = dist[u] + 1;
                q.push(nxt);
            }
        }
    }
    cout << "Order:";
    for (int u : order) cout << " " << u;
    cout << " | Dist:";
    for (int d : dist) cout << " " << d;
    cout << "\n";
    return 0;
}
""".trimIndent(),
        sampleInput = "5 5 0\n0 1\n0 2\n1 3\n2 4\n3 4",
        expectedOutput = "Order: 0 1 2 3 4 | Dist: 0 1 1 2 2",
        stepByStepExplanation = "Explores level-by-level waves with O(V + E) adjacency list.",
        timeComplexity = "O(V + E)",
        spaceComplexity = "O(V + E)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.JAVA,
        title = "BFS Shortest Hops in Java",
        problemStatement = "Run BFS over an adjacency list to calculate minimum hop distances.",
        sourceCode = """
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int v = sc.nextInt(), e = sc.nextInt(), s = sc.nextInt();
        List<List<Integer>> adj = new ArrayList<>();
        for (int i = 0; i < v; i++) adj.add(new ArrayList<>());
        for (int i = 0; i < e; i++) {
            int a = sc.nextInt(), b = sc.nextInt();
            adj.get(a).add(b);
            adj.get(b).add(a);
        }
        int[] dist = new int[v];
        Arrays.fill(dist, -1);
        Queue<Integer> q = new ArrayDeque<>();
        dist[s] = 0;
        q.offer(s);
        StringBuilder ord = new StringBuilder("Order:");
        while (!q.isEmpty()) {
            int u = q.poll();
            ord.append(' ').append(u);
            for (int nxt : adj.get(u)) {
                if (dist[nxt] == -1) {
                    dist[nxt] = dist[u] + 1;
                    q.offer(nxt);
                }
            }
        }
        ord.append(" | Dist:");
        for (int d : dist) ord.append(' ').append(d);
        System.out.println(ord);
    }
}
""".trimIndent(),
        sampleInput = "5 5 0\n0 1\n0 2\n1 3\n2 4\n3 4",
        expectedOutput = "Order: 0 1 2 3 4 | Dist: 0 1 1 2 2",
        stepByStepExplanation = "Uses ArrayDeque BFS queue and tracks distances to prevent revisiting nodes.",
        timeComplexity = "O(V + E)",
        spaceComplexity = "O(V + E)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.PYTHON,
        title = "Graph BFS in Python",
        problemStatement = "Traverse graph with collections.deque and report BFS order and distances.",
        sourceCode = """
import sys
from collections import deque

data = list(map(int, sys.stdin.read().split()))
if data:
    v, e, s = data[0], data[1], data[2]
    adj = [[] for _ in range(v)]
    idx = 3
    for _ in range(e):
        a, b = data[idx], data[idx + 1]
        idx += 2
        adj[a].append(b)
        adj[b].append(a)
    dist = [-1] * v
    dist[s] = 0
    q = deque([s])
    order = []
    while q:
        u = q.popleft()
        order.append(str(u))
        for nxt in adj[u]:
            if dist[nxt] == -1:
                dist[nxt] = dist[u] + 1
                q.append(nxt)
    print(f"Order: {' '.join(order)} | Dist: {' '.join(map(str, dist))}")
""".trimIndent(),
        sampleInput = "5 5 0\n0 1\n0 2\n1 3\n2 4\n3 4",
        expectedOutput = "Order: 0 1 2 3 4 | Dist: 0 1 1 2 2",
        stepByStepExplanation = "Standard O(1) deque.popleft() wave expansion over graph vertices.",
        timeComplexity = "O(V + E)",
        spaceComplexity = "O(V + E)"
      )
    ),
    expectedQuestionCount = 12
  ),

  // 11. Dynamic Programming
  DsaNotesTopic(
    id = "dynamic_programming",
    order = 11,
    title = "Dynamic Programming",
    subtitle = "Optimal substructure, overlapping subproblems, memoization, 1D/2D tabulation & space compression",
    knowBeforeYouStart = listOf(
      "Recursion -> memoization -> tabulation",
      "Defining state & transition",
      "Base cases",
      "1D vs 2D DP",
      "Space optimization"
    ),
    introduction = "Dynamic Programming solves optimization and counting problems by caching solutions to overlapping subproblems, eliminating exponential duplicate recursion.",
    definition = "DP applies whenever a problem exhibits Optimal Substructure (optimal answer built from optimal sub-answers) and Overlapping Subproblems (the same sub-states recur repeatedly).",
    detailedExplanation = "Follow the 4-step DP recipe in every interview: (1) Define what `dp[i]` or `dp[i][j]` means in plain English (e.g., `dp[x]` = fewest coins to form amount `x`). (2) Write the recurrence transition connecting smaller sub-states. (3) Set base cases (`dp[0] = 0`, out-of-bounds guards). (4) Notice loop dependencies: if `dp[i]` only depends on `dp[i-1]` and `dp[i-2]`, compress O(n) space down to two variables O(1); in 0/1 knapsack iterate capacity BACKWARDS, whereas in unbounded knapsack iterate FORWARDS.",
    importantConcepts = listOf(
      "Top-down Memoization = recursion + cache; easy to write, visits only reachable states.",
      "Bottom-up Tabulation = iterative loop filling DP table; avoids stack overflow and unlocks space optimization.",
      "0/1 Knapsack (each item used <= once): iterate target sum BACKWARDS in 1D DP.",
      "Unbounded Knapsack / Coin Change (unlimited reuse): iterate amount FORWARDS in 1D DP.",
      "Two-string DP (`dp[i][j]` for LCS / Edit Distance) compares prefixes `s1[0..i)` and `s2[0..j)`."
    ),
    howItWorks = "1) Write plain-English state meaning dp[...].\n2) Formulate recurrence transition and base cases.\n3) Fill table either recursively with memo or iteratively bottom-up.\n4) Roll 1D/2D rows when only the previous row/two elements are read.",
    advantages = listOf(
      "Reduces exponential O(2^n) recursive trees down to polynomial O(n) or O(n * m).",
      "Produces exact global optimum where greedy choices fail (e.g. Coin Change with arbitrary coins)."
    ),
    applications = listOf(
      "Text diffing (Edit Distance / LCS), DNA sequence alignment, resource budgeting.",
      "Shortest-path Bellman-Ford, compiler optimization, and game/interval planning."
    ),
    syntaxSummary = "int prev2 = 1, prev1 = 1;\nfor (int i = 2; i <= n; i++) { int cur = prev1 + prev2; prev2 = prev1; prev1 = cur; }",
    diagramType = DsaNotesDiagramType.DYNAMIC_PROGRAMMING,
    diagramCaption = "Bottom-up DP table showing state transitions from base cases to optimal cell.",
    timeComplexity = "1D DP: O(n) to O(n^2) | 2D / Knapsack DP: O(n * m) | Interval DP: O(n^3)",
    spaceComplexity = "O(n) or O(n * m), often optimizable to O(1) or O(m) rolling arrays",
    interviewPrepNotes = listOf(
      "Always explain the brute-force recursive tree first, point out repeated subproblems, then introduce memo -> tabulation -> space optimization.",
      "State clearly what each DP index represents before writing loops!",
      "Beware integer overflow when adding `INF` sentinel (`amount + 1` is safer than `INT_MAX` in Coin Change)."
    ),
    runnableExamples = listOf(
      DsaNotesProgramExample(
        language = CompilerLanguage.C,
        title = "1D DP Coin Change in C",
        problemStatement = "Given k coin denominations and target amount, find minimum coins to make amount (-1 if impossible).",
        sourceCode = """
#include <stdio.h>

int main(void) {
    int k, amount;
    if (scanf("%d %d", &k, &amount) != 2) return 0;
    int coins[50], dp[10001];
    for (int i = 0; i < k; i++) scanf("%d", &coins[i]);
    for (int i = 0; i <= amount; i++) dp[i] = amount + 1;
    dp[0] = 0;
    for (int a = 1; a <= amount; a++) {
        for (int i = 0; i < k; i++) {
            if (coins[i] <= a && dp[a - coins[i]] + 1 < dp[a]) {
                dp[a] = dp[a - coins[i]] + 1;
            }
        }
    }
    printf("%d\n", dp[amount] > amount ? -1 : dp[amount]);
    return 0;
}
""".trimIndent(),
        sampleInput = "3 11\n1 2 5",
        expectedOutput = "3",
        stepByStepExplanation = "Bottom-up dp[a] computes minimum coins for every sub-amount 1..11 (11 = 5 + 5 + 1 -> 3).",
        timeComplexity = "O(amount * k)",
        spaceComplexity = "O(amount)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.CPP,
        title = "Bottom-Up Coin Change DP in C++",
        problemStatement = "Compute minimum coins needed to reach target amount using 1D tabulation.",
        sourceCode = """
#include <algorithm>
#include <iostream>
#include <vector>
using namespace std;

int main() {
    int k, amount;
    if (!(cin >> k >> amount)) return 0;
    vector<int> coins(k), dp(amount + 1, amount + 1);
    for (int i = 0; i < k; ++i) cin >> coins[i];
    dp[0] = 0;
    for (int a = 1; a <= amount; ++a) {
        for (int c : coins) {
            if (c <= a) dp[a] = min(dp[a], dp[a - c] + 1);
        }
    }
    cout << (dp[amount] > amount ? -1 : dp[amount]) << "\n";
    return 0;
}
""".trimIndent(),
        sampleInput = "3 11\n1 2 5",
        expectedOutput = "3",
        stepByStepExplanation = "Uses sentinel `amount + 1` to avoid overflow during `dp[a - c] + 1` transition.",
        timeComplexity = "O(amount * k)",
        spaceComplexity = "O(amount)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.JAVA,
        title = "Bottom-Up Coin Change DP in Java",
        problemStatement = "Compute minimum number of coins required for target amount.",
        sourceCode = """
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int k = sc.nextInt(), amount = sc.nextInt();
        int[] coins = new int[k];
        for (int i = 0; i < k; i++) coins[i] = sc.nextInt();
        int[] dp = new int[amount + 1];
        Arrays.fill(dp, amount + 1);
        dp[0] = 0;
        for (int a = 1; a <= amount; a++) {
            for (int c : coins) {
                if (c <= a) dp[a] = Math.min(dp[a], dp[a - c] + 1);
            }
        }
        System.out.println(dp[amount] > amount ? -1 : dp[amount]);
    }
}
""".trimIndent(),
        sampleInput = "3 11\n1 2 5",
        expectedOutput = "3",
        stepByStepExplanation = "Builds optimal solutions bottom-up from dp[0] = 0.",
        timeComplexity = "O(amount * k)",
        spaceComplexity = "O(amount)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.PYTHON,
        title = "Bottom-Up Coin Change DP in Python",
        problemStatement = "Find minimum coins forming target amount using 1D DP.",
        sourceCode = """
import sys

data = list(map(int, sys.stdin.read().split()))
if data:
    k, amount = data[0], data[1]
    coins = data[2:2 + k]
    dp = [amount + 1] * (amount + 1)
    dp[0] = 0
    for a in range(1, amount + 1):
        for c in coins:
            if c <= a:
                dp[a] = min(dp[a], dp[a - c] + 1)
    print(-1 if dp[amount] > amount else dp[amount])
""".trimIndent(),
        sampleInput = "3 11\n1 2 5",
        expectedOutput = "3",
        stepByStepExplanation = "Evaluates every sub-amount cleanly in O(amount * k).",
        timeComplexity = "O(amount * k)",
        spaceComplexity = "O(amount)"
      )
    ),
    expectedQuestionCount = 14
  ),

  // 12. Greedy & Intervals
  DsaNotesTopic(
    id = "greedy_intervals",
    order = 12,
    title = "Greedy & Intervals",
    subtitle = "Interval sorting, overlap merging, earliest-finish scheduling, and local greedy invariants",
    knowBeforeYouStart = listOf(
      "Sorting by start/end",
      "Local optimal -> global optimal reasoning",
      "Overlap condition: a.start < b.end"
    ),
    introduction = "Greedy algorithms commit to the locally best choice at each step without backtracking, while Interval algorithms unlock O(n log n) sweeps simply by sorting by start or end time.",
    definition = "A Greedy strategy makes an irreversible locally optimal choice at each step when an exchange argument guarantees global optimality. Interval problems manipulate [start, end] spans where two sorted intervals overlap iff next.start <= current.end (or < if touching endpoints are allowed).",
    detailedExplanation = "Sorting choice decides interval correctness: to MERGE or INSERT overlapping spans, sort by `start` and extend `current.end = max(current.end, next.end)`. To MAXIMIZE non-overlapping intervals (or minimize removals), sort by `end` so finishing earliest leaves maximal room for subsequent intervals! For Jump Game & Gas Station, maintain running `farthestReach` or `tank` balance in a single O(n) pass.",
    importantConcepts = listOf(
      "Merge / Insert Intervals -> sort by START time.",
      "Activity selection / Non-overlapping removal -> sort by END time!",
      "Meeting Rooms II -> sort by start and push end times into a Min-Heap (or sweep-line +1/-1 events).",
      "Gas Station: if totalGas >= totalCost, resetting start = i + 1 whenever tank < 0 guarantees the unique valid start.",
      "Overlap test (when sorted a.start <= b.start): non-inclusive touching check a.end > b.start vs inclusive a.end >= b.start."
    ),
    howItWorks = "1) Sort intervals by start (merging) or end (scheduling).\n2) Track active boundary or greedy running metric (farthest reach / min-heap end).\n3) Decide in O(1) whether current element extends, merges, or skips.",
    advantages = listOf(
      "Simple O(n) or O(n log n) single-sweep logic with low memory overhead.",
      "Avoids full DP tables whenever the greedy-choice property holds."
    ),
    applications = listOf(
      "Calendar conflict detection, room booking, CPU deadline scheduling, Huffman coding.",
      "Bandwidth allocation, route refueling, and memory block coalescing."
    ),
    syntaxSummary = "Sort by start: if (cur.start <= last.end) last.end = max(last.end, cur.end) else res.add(cur)",
    diagramType = DsaNotesDiagramType.GREEDY_INTERVALS,
    diagramCaption = "Sorted timeline showing overlapping intervals coalesced into merged spans.",
    timeComplexity = "Greedy linear scan: O(n) | Interval sort + sweep: O(n log n)",
    spaceComplexity = "O(1) to O(n) for sorting / output intervals / room heap",
    interviewPrepNotes = listOf(
      "Clarify whether touching boundaries like [1, 4] and [4, 5] count as overlapping (Merge: yes <=; Meetings: usually no <).",
      "Prove why sorting by END works for Non-overlapping Intervals (an earlier finish never hurts future intervals).",
      "Verify with a counterexample whether Greedy really works instead of DP (e.g., Jump Game works greedy; Coin Change does NOT)."
    ),
    runnableExamples = listOf(
      DsaNotesProgramExample(
        language = CompilerLanguage.C,
        title = "Merge Overlapping Intervals in C",
        problemStatement = "Read n intervals [start, end], sort by start time, merge overlaps, and print merged ranges.",
        sourceCode = """
#include <stdio.h>
#include <stdlib.h>

typedef struct { int s, e; } Interval;

int cmp(const void* a, const void* b) {
    const Interval *x = (const Interval*)a, *y = (const Interval*)b;
    if (x->s != y->s) return x->s - y->s;
    return x->e - y->e;
}

int main(void) {
    int n;
    if (scanf("%d", &n) != 1 || n <= 0) return 0;
    Interval a[100], m[100];
    for (int i = 0; i < n; i++) scanf("%d %d", &a[i].s, &a[i].e);
    qsort(a, n, sizeof(Interval), cmp);
    int cnt = 0;
    m[cnt++] = a[0];
    for (int i = 1; i < n; i++) {
        if (a[i].s <= m[cnt - 1].e) {
            if (a[i].e > m[cnt - 1].e) m[cnt - 1].e = a[i].e;
        } else {
            m[cnt++] = a[i];
        }
    }
    for (int i = 0; i < cnt; i++) {
        printf("[%d,%d]%s", m[i].s, m[i].e, (i + 1 == cnt) ? "\n" : " ");
    }
    return 0;
}
""".trimIndent(),
        sampleInput = "4\n1 3\n2 6\n8 10\n15 18",
        expectedOutput = "[1,6] [8,10] [15,18]",
        stepByStepExplanation = "Sorts by start time via qsort, then merges [2,6] into [1,3] because 2 <= 3.",
        timeComplexity = "O(n log n)",
        spaceComplexity = "O(n)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.CPP,
        title = "Merge Intervals in C++",
        problemStatement = "Sort intervals by start time and merge all overlapping intervals.",
        sourceCode = """
#include <algorithm>
#include <iostream>
#include <utility>
#include <vector>
using namespace std;

int main() {
    int n;
    if (!(cin >> n) || n <= 0) return 0;
    vector<pair<int, int>> iv(n), merged;
    for (int i = 0; i < n; ++i) cin >> iv[i].first >> iv[i].second;
    sort(iv.begin(), iv.end());
    for (auto& p : iv) {
        if (merged.empty() || merged.back().second < p.first) {
            merged.push_back(p);
        } else {
            merged.back().second = max(merged.back().second, p.second);
        }
    }
    for (size_t i = 0; i < merged.size(); ++i) {
        cout << "[" << merged[i].first << "," << merged[i].second << "]" << (i + 1 == merged.size() ? "\n" : " ");
    }
    return 0;
}
""".trimIndent(),
        sampleInput = "4\n1 3\n2 6\n8 10\n15 18",
        expectedOutput = "[1,6] [8,10] [15,18]",
        stepByStepExplanation = "Lexicographic pair sorting orders by start first, then single-pass merge.",
        timeComplexity = "O(n log n)",
        spaceComplexity = "O(n)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.JAVA,
        title = "Merge Intervals in Java",
        problemStatement = "Sort [start, end] pairs and coalesce overlapping intervals.",
        sourceCode = """
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int n = sc.nextInt();
        int[][] iv = new int[n][2];
        for (int i = 0; i < n; i++) {
            iv[i][0] = sc.nextInt();
            iv[i][1] = sc.nextInt();
        }
        Arrays.sort(iv, Comparator.comparingInt(a -> a[0]));
        List<int[]> res = new ArrayList<>();
        for (int[] cur : iv) {
            if (res.isEmpty() || res.get(res.size() - 1)[1] < cur[0]) {
                res.add(cur);
            } else {
                res.get(res.size() - 1)[1] = Math.max(res.get(res.size() - 1)[1], cur[1]);
            }
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < res.size(); i++) {
            if (i > 0) sb.append(' ');
            sb.append("[").append(res.get(i)[0]).append(",").append(res.get(i)[1]).append("]");
        }
        System.out.println(sb);
    }
}
""".trimIndent(),
        sampleInput = "4\n1 3\n2 6\n8 10\n15 18",
        expectedOutput = "[1,6] [8,10] [15,18]",
        stepByStepExplanation = "Sorts by start index and extends last merged end whenever current start <= last end.",
        timeComplexity = "O(n log n)",
        spaceComplexity = "O(n)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.PYTHON,
        title = "Merge Intervals in Python",
        problemStatement = "Sort and merge overlapping [start, end] intervals.",
        sourceCode = """
import sys

data = list(map(int, sys.stdin.read().split()))
if data:
    n = data[0]
    iv = sorted((data[1 + 2 * i], data[2 + 2 * i]) for i in range(n))
    merged = []
    for s, e in iv:
        if not merged or merged[-1][1] < s:
            merged.append([s, e])
        else:
            merged[-1][1] = max(merged[-1][1], e)
    print(" ".join(f"[{s},{e}]" for s, e in merged))
""".trimIndent(),
        sampleInput = "4\n1 3\n2 6\n8 10\n15 18",
        expectedOutput = "[1,6] [8,10] [15,18]",
        stepByStepExplanation = "Python tuple sorting + linear overlap sweep.",
        timeComplexity = "O(n log n)",
        spaceComplexity = "O(n)"
      )
    ),
    expectedQuestionCount = 7
  ),

  // 13. Tries, Bits & Math
  DsaNotesTopic(
    id = "tries_bits_math",
    order = 13,
    title = "Tries, Bits & Math",
    subtitle = "Prefix trees, XOR cancellation, Brian Kernighan bit tricks, and modular matrix indexing",
    knowBeforeYouStart = listOf(
      "Trie node (children + end flag)",
      "Bitwise AND, OR, XOR, shifts",
      "x & (x-1) clears lowest set bit",
      "Modulo arithmetic"
    ),
    introduction = "Tries turn string prefix lookups into O(L) tree walks independent of dictionary size, while Bitwise & Modular tricks pack O(1)-space math invariants into clean hardware-level operations.",
    definition = "A Trie (Prefix Tree) stores strings character-by-character from root to leaf using 26-way child pointers and an `isEnd` marker. Bit manipulation operates directly on binary representations using `&`, `|`, `^`, `<<`, `>>`.",
    detailedExplanation = "Tries excel at `startsWith`, wildcard search (`.` -> branch over all non-null children), and Word Search II pruning (abandon DFS immediately when prefix is missing from Trie). Bitwise XOR (`a ^ a = 0`, `a ^ 0 = a`) cancels duplicates in O(1) space. Brian Kernighan's identity `x & (x - 1)` strips the rightmost 1-bit in each loop step so popcount takes O(number of 1s). Fast modular exponentiation computes `x^n` in O(log n) multiplications by squaring.",
    importantConcepts = listOf(
      "Trie search vs startsWith: search checks `curr.isEnd == true`; startsWith only needs node != null.",
      "XOR identities: `x ^ x = 0`, `x ^ 0 = x`, commutative and associative.",
      "`x & (x - 1)` clears the lowest set bit -> powers of 2 satisfy `x > 0 && (x & (x - 1)) == 0`.",
      "Binary exponentiation halves exponent each step (`n /= 2`, `x *= x`); handle `INT_MIN` safely via long.",
      "Matrix tricks: Transpose (`swap(m[i][j], m[j][i])`) + Reverse rows rotates 90 degrees clockwise in-place."
    ),
    howItWorks = "1) Trie: walk/create child `node.children[ch - 'a']` for each letter of word; mark `isEnd = true` at end.\n2) Bits: combine values with XOR to cancel pairs or mask bits with `(x >> k) & 1`.\n3) Math: guard signed overflow BEFORE multiplying by 10 in integer reversal.",
    advantages = listOf(
      "Tries avoid hashing entire strings and prune impossible word prefixes instantaneously.",
      "Bitwise operations achieve O(1) auxiliary space and CPU-single-cycle execution."
    ),
    applications = listOf(
      "Search autocomplete, IP longest-prefix routing tables, spellcheckers.",
      "Cryptography, parity checks, bitmask DP subsets, and fast graphics matrix transforms."
    ),
    syntaxSummary = "Trie walk: for (c : word) cur = cur.next[c - 'a'];\nKernighan bit count: while (n != 0) { n &= (n - 1); count++; }",
    diagramType = DsaNotesDiagramType.TRIES_BITS_MATH,
    diagramCaption = "Trie prefix tree nodes alongside bitwise XOR and bit-clearing diagram.",
    timeComplexity = "Trie insert/search: O(L) | Bit tricks: O(bits) = O(1) for 32/64-bit | Fast Pow: O(log n)",
    spaceComplexity = "Trie: O(total characters) | Bitwise & Matrix in-place: O(1)",
    interviewPrepNotes = listOf(
      "In Reverse Integer, check `res > INT_MAX / 10` BEFORE multiplying by 10 so C/C++/Java don't trigger UB/overflow.",
      "In Word Search II, remove leaf words or decrement pass counts in the Trie after finding them to prevent TLE.",
      "In Set Matrix Zeroes, reuse row 0 and col 0 as marker arrays with one `col0` flag to achieve true O(1) space."
    ),
    runnableExamples = listOf(
      DsaNotesProgramExample(
        language = CompilerLanguage.C,
        title = "Trie Prefix Lookup & Kernighan Popcount in C",
        problemStatement = "Insert words into a Trie, check a full word and prefix, and count 1-bits of an integer via n & (n - 1).",
        sourceCode = """
#include <stdio.h>
#include <stdlib.h>
#include <stdbool.h>

typedef struct TrieNode {
    struct TrieNode* next[26];
    bool isEnd;
} TrieNode;

TrieNode* newNode(void) {
    return (TrieNode*)calloc(1, sizeof(TrieNode));
}

void insert(TrieNode* root, const char* w) {
    for (int i = 0; w[i]; i++) {
        int idx = w[i] - 'a';
        if (!root->next[idx]) root->next[idx] = newNode();
        root = root->next[idx];
    }
    root->isEnd = true;
}

bool startsWith(TrieNode* root, const char* p) {
    for (int i = 0; p[i]; i++) {
        int idx = p[i] - 'a';
        if (!root->next[idx]) return false;
        root = root->next[idx];
    }
    return true;
}

int main(void) {
    TrieNode* root = newNode();
    insert(root, "apple");
    insert(root, "app");
    int num;
    if (scanf("%d", &num) != 1) num = 11;
    int bits = 0, x = num;
    while (x) { x &= (x - 1); bits++; }
    printf("HasPrefix(ap)=%s OneBits(%d)=%d\n", startsWith(root, "ap") ? "true" : "false", num, bits);
    return 0;
}
""".trimIndent(),
        sampleInput = "11",
        expectedOutput = "HasPrefix(ap)=true OneBits(11)=3",
        stepByStepExplanation = "Builds a 26-branch Trie for 'apple' and 'app', verifies prefix 'ap', and counts bits in 11 (1011 -> 3).",
        timeComplexity = "O(L + popcount)",
        spaceComplexity = "O(total trie chars)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.CPP,
        title = "Trie & Bit-Count in C++",
        problemStatement = "Insert words into a Trie, test prefix lookup, and compute set bits with Brian Kernighan's trick.",
        sourceCode = """
#include <iostream>
#include <string>
using namespace std;

struct TrieNode {
    TrieNode* ch[26]{};
    bool isEnd = false;
};

void insertWord(TrieNode* r, const string& s) {
    for (char c : s) {
        if (!r->ch[c - 'a']) r->ch[c - 'a'] = new TrieNode();
        r = r->ch[c - 'a'];
    }
    r->isEnd = true;
}

bool hasPrefix(TrieNode* r, const string& p) {
    for (char c : p) {
        if (!r->ch[c - 'a']) return false;
        r = r->ch[c - 'a'];
    }
    return true;
}

int main() {
    TrieNode* root = new TrieNode();
    insertWord(root, "apple");
    insertWord(root, "app");
    int num = 11;
    cin >> num;
    int x = num, bits = 0;
    while (x) { x &= (x - 1); ++bits; }
    cout << "HasPrefix(ap)=" << (hasPrefix(root, "ap") ? "true" : "false")
         << " OneBits(" << num << ")=" << bits << "\n";
    return 0;
}
""".trimIndent(),
        sampleInput = "11",
        expectedOutput = "HasPrefix(ap)=true OneBits(11)=3",
        stepByStepExplanation = "Traverses Trie edges in O(length) and clears lowest set bit repeatedly.",
        timeComplexity = "O(L + bits)",
        spaceComplexity = "O(total trie chars)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.JAVA,
        title = "Trie & Bit-Count in Java",
        problemStatement = "Implement Trie insert/startsWith and count set bits via n & (n - 1).",
        sourceCode = """
import java.util.*;

public class Main {
    static class TrieNode {
        TrieNode[] next = new TrieNode[26];
        boolean isEnd;
    }
    static void insert(TrieNode r, String w) {
        for (char c : w.toCharArray()) {
            int idx = c - 'a';
            if (r.next[idx] == null) r.next[idx] = new TrieNode();
            r = r.next[idx];
        }
        r.isEnd = true;
    }
    static boolean startsWith(TrieNode r, String p) {
        for (char c : p.toCharArray()) {
            int idx = c - 'a';
            if (r.next[idx] == null) return false;
            r = r.next[idx];
        }
        return true;
    }
    public static void main(String[] args) {
        TrieNode root = new TrieNode();
        insert(root, "apple");
        insert(root, "app");
        Scanner sc = new Scanner(System.in);
        int num = sc.hasNextInt() ? sc.nextInt() : 11;
        int x = num, bits = 0;
        while (x != 0) { x &= (x - 1); bits++; }
        System.out.println("HasPrefix(ap)=" + startsWith(root, "ap") + " OneBits(" + num + ")=" + bits);
    }
}
""".trimIndent(),
        sampleInput = "11",
        expectedOutput = "HasPrefix(ap)=true OneBits(11)=3",
        stepByStepExplanation = "Clean array-backed Trie paired with bit manipulation.",
        timeComplexity = "O(L + bits)",
        spaceComplexity = "O(total trie chars)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.PYTHON,
        title = "Trie & Bit Count in Python",
        problemStatement = "Build a dictionary Trie, verify prefix search, and count set bits.",
        sourceCode = """
import sys

class Trie:
    def __init__(self):
        self.root = {}
    def insert(self, word):
        cur = self.root
        for ch in word:
            cur = cur.setdefault(ch, {})
        cur["#"] = True
    def starts_with(self, prefix):
        cur = self.root
        for ch in prefix:
            if ch not in cur:
                return False
            cur = cur[ch]
        return True

trie = Trie()
trie.insert("apple")
trie.insert("app")
raw = sys.stdin.read().split()
num = int(raw[0]) if raw else 11
x, bits = num, 0
while x:
    x &= (x - 1)
    bits += 1
has_p = "true" if trie.starts_with("ap") else "false"
print(f"HasPrefix(ap)={has_p} OneBits({num})={bits}")
""".trimIndent(),
        sampleInput = "11",
        expectedOutput = "HasPrefix(ap)=true OneBits(11)=3",
        stepByStepExplanation = "Nested dictionary Trie with '#' end marker plus Kernighan bit-clear loop.",
        timeComplexity = "O(L + bits)",
        spaceComplexity = "O(total trie chars)"
      )
    ),
    expectedQuestionCount = 8
  )
)
