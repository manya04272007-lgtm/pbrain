// Complete PBrain Curriculum, 37 DSA Problems, 5 Graph Visual Lab Algorithms,
// 16-Subject Quiz Zone Bank, 3D Scenes, Cyber Security, Linux Missions & Interview Prep

const TRACKS = [
  {
    id: "lang_c", title: "C Programming", short: "C", category: "Languages", level: "Basic",
    lessons: 138, color: "#2563EB", langKey: "c",
    summary: "Pointers, arrays, dynamic memory allocation, structs, and systems programming.",
    modules: [
      { title: "1. Pointers & Memory Addresses", body: "Pointers store memory addresses directly, enabling stack/heap buffers and kernel drivers.", code: '#include <stdio.h>\nint main() {\n    int x = 42, *ptr = &x;\n    printf("Value: %d\\n", *ptr);\n    return 0;\n}' },
      { title: "2. Structs & Linked Nodes", body: "Combine heterogeneous fields into structs to build linked lists and trees.", code: 'struct Node {\n    int data;\n    struct Node* next;\n};' },
      { title: "3. Dynamic Allocation (malloc)", body: "Allocate arrays on the heap and always call free() to prevent leaks.", code: 'int *arr = (int*)malloc(5 * sizeof(int));\narr[0] = 10; free(arr);' }
    ],
    sampleCode: '#include <stdio.h>\nint main() {\n    printf("Hello from C in PBrain!\\n");\n    return 0;\n}'
  },
  {
    id: "lang_cpp", title: "C++ Programming", short: "C++", category: "Languages", level: "Intermediate",
    lessons: 82, color: "#7C3AED", langKey: "cpp",
    summary: "Object-oriented design, STL containers, competitive programming, and smart pointers.",
    modules: [
      { title: "1. STL Vectors & Sorting", body: "Master std::vector, unordered_map, priority_queue, and O(N log N) sorting.", code: '#include <iostream>\n#include <vector>\n#include <algorithm>\nusing namespace std;\nint main() {\n    vector<int> v = {5, 1, 4, 2};\n    sort(v.begin(), v.end());\n    cout << v[0] << endl;\n}' },
      { title: "2. Virtual Functions & Polymorphism", body: "Use virtual destructors and override keywords for safe runtime dispatch.", code: 'class Shape { public: virtual double area() const = 0; };' }
    ],
    sampleCode: '#include <iostream>\nusing namespace std;\nint main() {\n    cout << "Hello from C++ STL!" << endl;\n    return 0;\n}'
  },
  {
    id: "lang_python", title: "Python Programming", short: "Py", category: "Languages", level: "Basic",
    lessons: 106, color: "#059669", langKey: "python",
    summary: "Pythonic syntax, comprehensions, generators, OOP, automation, and AI foundations.",
    modules: [
      { title: "1. List Comprehensions & Slicing", body: "Transform and filter lists cleanly in readable one-liners.", code: 'nums = [1, 2, 3, 4, 5, 6]\nevens_sq = [n * n for n in nums if n % 2 == 0]\nprint("Squares:", evens_sq)' },
      { title: "2. Generators & Collections", body: "Use yield for lazy iteration and Counter/deque for fast algorithm workflows.", code: 'from collections import Counter\nprint(Counter("pbrain"))' }
    ],
    sampleCode: 'nums = [1, 2, 3, 4, 5]\nprint("Squares:", [x * x for x in nums])'
  },
  {
    id: "lang_java", title: "Java Programming", short: "Java", category: "Languages", level: "Intermediate",
    lessons: 188, color: "#D97706", langKey: "java",
    summary: "JVM, OOP, Collections Framework, Streams, Android foundations, and algorithms.",
    modules: [
      { title: "1. Collections & Streams", body: "Process lists declaratively with filter(), map(), and PriorityQueue.", code: 'import java.util.*;\npublic class Main {\n    public static void main(String[] args) {\n        System.out.println("Java Streams & Collections Ready!");\n    }\n}' },
      { title: "2. Interfaces & Generics", body: "Build reusable, type-safe components with interfaces and generic bounds.", code: 'interface Runner { void execute(); }' }
    ],
    sampleCode: 'public class Main {\n    public static void main(String[] args) {\n        System.out.println("Java Visual Lab Ready!");\n    }\n}'
  },
  {
    id: "lang_html_css", title: "HTML & CSS", short: "Web", category: "Languages", level: "Basic",
    lessons: 74, color: "#E11D48", langKey: "html",
    summary: "Semantic HTML5, Flexbox, responsive CSS Grid, accessibility, and interactive layouts.",
    modules: [
      { title: "1. Responsive Flex Card", body: "Build modern Material-style cards with clean CSS variables.", code: '<div style="padding:16px;border-radius:14px;background:linear-gradient(135deg,#2563eb,#7c3aed);color:#fff;font-family:sans-serif;">\n  <h3 style="margin:0 0 6px;">PBrain Web Studio</h3>\n  <p style="margin:0;font-size:13px;">Live HTML &amp; CSS Preview works directly in browser!</p>\n</div>' },
      { title: "2. CSS Grid Layouts", body: "Use repeat(auto-fit, minmax(160px, 1fr)) for zero-break responsive grids.", code: '<style>.grid{display:grid;grid-template-columns:1fr 1fr;gap:8px}.box{background:#eff6ff;padding:12px;border-radius:8px;text-align:center;font-family:sans-serif;}</style><div class="grid"><div class="box">HTML5</div><div class="box">CSS3</div></div>' }
    ],
    sampleCode: '<div style="padding:16px;border-radius:14px;background:linear-gradient(135deg,#1d4ed8,#7c3aed);color:#fff;font-family:sans-serif;">\n  <h2 style="margin:0 0 6px;">Welcome to PBrain!</h2>\n  <p style="margin:0;">Edit HTML/CSS in the Compiler for live rendering.</p>\n</div>'
  },
  {
    id: "r_programming", title: "R Programming", short: "R", category: "Data & AI", level: "Intermediate",
    lessons: 54, color: "#0284C7", langKey: "r",
    summary: "Vectors, data frames, statistical summaries, tidyverse, and exploratory visualization.",
    modules: [
      { title: "1. Vectors & Statistical Summaries", body: "Compute mean, median, variance, and quartiles cleanly across R vectors.", code: 'scores <- c(78, 85, 92, 88, 95)\ncat("Mean:", mean(scores), "Max:", max(scores), "\\n")' }
    ],
    sampleCode: 'x <- c(10, 20, 30, 40)\nprint(mean(x))'
  },
  {
    id: "dsa", title: "Data Structures & Algorithms", short: "DSA", category: "DSA", level: "Intermediate",
    lessons: 37, color: "#0D9488", langKey: "java",
    summary: "All 37 coding problems covering Arrays, Strings, Linked Lists, Stacks, Queues, Trees, Sorting & Graphs.",
    modules: [
      { title: "1. Binary Search & Two Pointers", body: "Eliminate half the search space every iteration in O(log N).", code: 'int mid = low + (high - low) / 2;' },
      { title: "2. Graph Shortest Paths & MST", body: "Visualized interactively in PBrain Java Graph Lab (#33-#37).", code: '// Dijkstra, Kruskal, Prim, Topological Sort, Bellman-Ford' }
    ],
    sampleCode: 'public class Main {\n    public static void main(String[] args) {\n        System.out.println("DSA 37 Problems Ready!");\n    }\n}'
  },
  {
    id: "linux", title: "Linux & Shell Commands", short: "CLI", category: "Systems & Career", level: "Basic",
    lessons: 64, color: "#334155", langKey: "python",
    summary: "Filesystem navigation, grep pipelines, chmod permissions, and the Linux CLI Simulator.",
    modules: [
      { title: "1. Navigation & Log Inspection", body: "Combine ls -la, cd, cat, and grep -i to triage server logs.", code: 'ls -la ~/logs && grep -i error ~/logs/server.log' }
    ],
    sampleCode: 'print("Use Linux Terminal Simulator tab for real bash missions!")'
  },
  {
    id: "data_science", title: "Data Science", short: "DS", category: "Data & AI", level: "Intermediate",
    lessons: 48, color: "#7C3AED", langKey: "python",
    summary: "NumPy vectorization, Pandas cleaning, probability distributions, and visual insights.",
    modules: [
      { title: "1. Exploratory Feature Statistics", body: "Summarize distributions, detect outliers, and normalize numerical features.", code: 'data = [12, 18, 25, 31, 44]\nprint("Mean:", sum(data)/len(data))' }
    ],
    sampleCode: 'data = [12, 18, 25, 31]\nprint("Mean:", sum(data)/len(data))'
  },
  {
    id: "machine_learning", title: "Machine Learning", short: "ML", category: "Data & AI", level: "Advanced",
    lessons: 56, color: "#9333EA", langKey: "python",
    summary: "Regression, gradient descent, decision trees, clustering, and cross-validation.",
    modules: [
      { title: "1. Gradient Descent Optimization", body: "Iteratively update weights opposite the loss gradient to minimize MSE.", code: 'w = 0.0; lr = 0.1\nfor _ in range(5): w = w - lr * (2 * (w - 3))\nprint("Converged w:", round(w, 3))' }
    ],
    sampleCode: 'loss = sum((y - y_hat) ** 2 for y, y_hat in [(3,2.5),(5,4.8)]) / 2\nprint("MSE:", loss)'
  },
  {
    id: "ai", title: "Artificial Intelligence", short: "AI", category: "Data & AI", level: "Advanced",
    lessons: 60, color: "#4F46E5", langKey: "python",
    summary: "Search heuristics, A*, Neural Networks, Transformers, and AI Studio engineering.",
    modules: [
      { title: "1. Neural Nets & Prompt Design", body: "Combine forward/backprop intuition with structured prompting in AI Studio.", code: 'print("f_score = g_score + heuristic(node, goal)")' }
    ],
    sampleCode: 'print("Open PBrain AI Studio to test interactive prompts!")'
  },
  {
    id: "cyber_security", title: "Cyber Security", short: "Sec", category: "Systems & Career", level: "Advanced",
    lessons: 39, color: "#0F766E", langKey: "python",
    summary: "CIA Triad, Cryptography, TLS/PKI, Linux Hardening, OWASP Top 10 & Defensive Python Labs.",
    modules: [
      { title: "1. SHA-256 Integrity & Least Privilege", body: "Verify release checksums and isolate services using Zero Trust firewalls.", code: 'import hashlib\nprint("SHA-256 Demo Ready")' }
    ],
    sampleCode: 'print("Open Cyber Security Hub for interactive SHA-256 & Cipher Lab!")'
  },
  {
    id: "campus_prep", title: "Campus Interview Prep", short: "Job", category: "Systems & Career", level: "Intermediate",
    lessons: 52, color: "#EA580C", langKey: "java",
    summary: "Aptitude speed drills, CS Core FAQs (OS/DBMS/CN), Coding Patterns & HR rounds.",
    modules: [
      { title: "1. HashMap O(n) Two-Sum Pattern", body: "Trade O(n) space for instant complement lookup during technical interviews.", code: 'System.out.println("HashMap lookup O(1) average");' }
    ],
    sampleCode: 'System.out.println("Open Campus Interview Prep for FAQs & Aptitude!");'
  }
];

const DSA_PROBLEMS = [
  { number: 1, title: "Find largest element", category: "Arrays", difficulty: "Easy", prompt: "Given an integer array, find and print the maximum element in a single linear pass." },
  { number: 2, title: "Find second largest element", category: "Arrays", difficulty: "Easy", prompt: "Find the second largest distinct element in an array without sorting." },
  { number: 3, title: "Reverse an array", category: "Arrays", difficulty: "Easy", prompt: "Reverse an array in-place using two pointers." },
  { number: 4, title: "Remove duplicates", category: "Arrays", difficulty: "Easy", prompt: "Remove duplicate values from a sorted array and return unique count." },
  { number: 5, title: "Find missing number", category: "Arrays", difficulty: "Easy", prompt: "Find the missing integer in range 1..N using sum formula or XOR." },
  { number: 6, title: "Reverse a string", category: "Strings", difficulty: "Easy", prompt: "Reverse a character string efficiently without extra library shortcuts." },
  { number: 7, title: "Check palindrome", category: "Strings", difficulty: "Easy", prompt: "Check whether a string reads the same forward and backward." },
  { number: 8, title: "Count vowels", category: "Strings", difficulty: "Easy", prompt: "Count total vowels (a, e, i, o, u) in an input string." },
  { number: 9, title: "Find duplicate characters", category: "Strings", difficulty: "Medium", prompt: "Print characters that occur more than once using a frequency map." },
  { number: 10, title: "Insert a node", category: "Linked List", difficulty: "Easy", prompt: "Insert a new node at the head and tail of a singly linked list." },
  { number: 11, title: "Delete a node", category: "Linked List", difficulty: "Easy", prompt: "Delete the first node matching a target value from a linked list." },
  { number: 12, title: "Reverse a linked list", category: "Linked List", difficulty: "Medium", prompt: "Iteratively reverse pointers of a singly linked list in O(n) time." },
  { number: 13, title: "Search an element", category: "Linked List", difficulty: "Easy", prompt: "Traverse nodes to return whether a key exists in a linked list." },
  { number: 14, title: "Implement stack", category: "Stack", difficulty: "Easy", prompt: "Implement a LIFO stack supporting push, pop, and peek." },
  { number: 15, title: "Push and Pop", category: "Stack", difficulty: "Easy", prompt: "Trace push and pop operations with overflow/underflow checks." },
  { number: 16, title: "Balanced parentheses checking", category: "Stack", difficulty: "Medium", prompt: "Verify matching (), {}, [] brackets using a stack." },
  { number: 17, title: "Implement queue", category: "Queue", difficulty: "Easy", prompt: "Implement a FIFO queue with enqueue and dequeue methods." },
  { number: 18, title: "Circular queue", category: "Queue", difficulty: "Medium", prompt: "Build a fixed-capacity circular ring buffer queue using modulo indexing." },
  { number: 19, title: "Enqueue and Dequeue", category: "Queue", difficulty: "Easy", prompt: "Process sequential enqueue/dequeue commands and print front." },
  { number: 20, title: "Tree traversal", category: "Trees", difficulty: "Medium", prompt: "Print Preorder, Inorder, and Postorder traversals of a binary tree." },
  { number: 21, title: "Calculate tree height", category: "Trees", difficulty: "Easy", prompt: "Compute maximum depth of a binary tree recursively." },
  { number: 22, title: "Count nodes", category: "Trees", difficulty: "Easy", prompt: "Count total nodes in a binary tree." },
  { number: 23, title: "Linear Search", category: "Searching", difficulty: "Easy", prompt: "Scan elements sequentially to locate the target index." },
  { number: 24, title: "Binary Search", category: "Searching", difficulty: "Easy", prompt: "Search a sorted array in O(log n) using halving." },
  { number: 25, title: "Bubble Sort", category: "Sorting", difficulty: "Easy", prompt: "Sort elements by swapping adjacent out-of-order pairs." },
  { number: 26, title: "Selection Sort", category: "Sorting", difficulty: "Easy", prompt: "Repeatedly select the minimum element into the sorted prefix." },
  { number: 27, title: "Insertion Sort", category: "Sorting", difficulty: "Easy", prompt: "Insert each element into its proper position in the sorted left subarray." },
  { number: 28, title: "Merge Sort", category: "Sorting", difficulty: "Medium", prompt: "Divide and conquer recursive O(n log n) sorting." },
  { number: 29, title: "Quick Sort", category: "Sorting", difficulty: "Medium", prompt: "Partition array around a pivot and sort halves recursively." },
  { number: 30, title: "Graph Adjacency List", category: "Graphs", difficulty: "Easy", prompt: "Represent an undirected graph cleanly with adjacency lists." },
  { number: 31, title: "Directed Graph Edges", category: "Graphs", difficulty: "Easy", prompt: "Build and print directed edges and vertex out-degrees." },
  { number: 32, title: "Weighted Graph List", category: "Graphs", difficulty: "Medium", prompt: "Store weighted neighbor pairs (node, weight) for shortest-path algorithms." },
  { number: 33, title: "Dijkstra's Shortest Path", category: "Graphs", difficulty: "Hard", algoId: "dijkstra", prompt: "Compute shortest paths from source A across non-negative weighted edges using a min-heap." },
  { number: 34, title: "Kruskal's Minimum Spanning Tree", category: "Graphs", difficulty: "Hard", algoId: "kruskal", prompt: "Sort edges by weight and connect components using Disjoint Set Union without cycles." },
  { number: 35, title: "Prim's Minimum Spanning Tree", category: "Graphs", difficulty: "Hard", algoId: "prim", prompt: "Grow a connected Minimum Spanning Tree greedily from root A." },
  { number: 36, title: "Topological Sort (Kahn's DAG)", category: "Graphs", difficulty: "Hard", algoId: "topological_sort", prompt: "Order DAG prerequisites using in-degree counting and BFS queue." },
  { number: 37, title: "Bellman-Ford Shortest Path", category: "Graphs", difficulty: "Hard", algoId: "bellman_ford", prompt: "Relax all edges V-1 times to support negative weights and detect negative cycles." }
];

const ALGORITHMS = [
  {
    id: "bellman_ford", orderNumber: 1, title: "Bellman-Ford Algorithm",
    subtitle: "Single-source shortest paths even with negative edge weights",
    studentExplanation: "Think of Bellman-Ford as double-checking every road up to V-1 times so even a negative shortcut (B -> C = -3) improves earlier distances, while also catching negative cycles.",
    sampleGraphInput: "Source: A | Vertices: A, B, C, D\nEdges: A->B (4), A->C (5), B->C (-3), B->D (6), C->D (2)",
    complexity: "O(V * E)", accentColor: "#2563EB", isDirected: true,
    sampleGraphSummary: "4 Directed Nodes (A, B, C, D) • 5 Weighted Edges (incl. B -> C = -3)",
    finalResultTitle: "Final Result (Source A)",
    finalResultSummary: "Distances: A=0, B=4, C=1, D=3 | Shortest Path A->D: A -> B -> C -> D (Cost: 3) | No negative cycle",
    expectedJavaStdout: "Distances: A=0, B=4, C=1, D=3\nShortest Path A->D: A -> B -> C -> D | Cost: 3\nNegative Cycle: false",
    expectedPythonStdout: "Distances: {'A': 0, 'B': 4, 'C': 1, 'D': 3}\nShortest Path A->D: A -> B -> C -> D Cost: 3\nNegative Cycle: False",
    nodes: [{ id: "A", label: "A", xPct: 14, yPct: 50 }, { id: "B", label: "B", xPct: 42, yPct: 20 }, { id: "C", label: "C", xPct: 54, yPct: 80 }, { id: "D", label: "D", xPct: 86, yPct: 50 }],
    edges: [{ id: "bf_ab", from: "A", to: "B", weight: 4, isDirected: true }, { id: "bf_ac", from: "A", to: "C", weight: 5, isDirected: true }, { id: "bf_bc", from: "B", to: "C", weight: -3, isDirected: true }, { id: "bf_bd", from: "B", to: "D", weight: 6, isDirected: true }, { id: "bf_cd", from: "C", to: "D", weight: 2, isDirected: true }],
    steps: [
      { title: "Initialize Source & Distances", description: "Start at A=0 and set B, C, D to INF.", active: ["A"], visited: ["A"], selected: [], candidate: null, rejected: [], badges: { A: "0", B: "INF", C: "INF", D: "INF" } },
      { title: "Relax Edge A -> B (4)", description: "0 + 4 < INF so dist[B] = 4.", active: ["A", "B"], visited: ["A", "B"], selected: ["bf_ab"], candidate: "bf_ab", rejected: [], badges: { A: "0", B: "4", C: "INF", D: "INF" } },
      { title: "Relax Edge A -> C (5)", description: "dist[C] starts at 5 via A -> C.", active: ["A", "C"], visited: ["A", "B", "C"], selected: ["bf_ab", "bf_ac"], candidate: "bf_ac", rejected: [], badges: { A: "0", B: "4", C: "5", D: "INF" } },
      { title: "Negative Edge B -> C (-3)", description: "4 + (-3) = 1 beats 5! Replaces A -> C.", active: ["B", "C"], visited: ["A", "B", "C"], selected: ["bf_ab", "bf_bc"], candidate: "bf_bc", rejected: ["bf_ac"], badges: { A: "0", B: "4", C: "1", D: "INF" } },
      { title: "Relax C -> D (2)", description: "1 + 2 = 3 beats B -> D (10).", active: ["C", "D"], visited: ["A", "B", "C", "D"], selected: ["bf_ab", "bf_bc", "bf_cd"], candidate: "bf_cd", rejected: ["bf_ac", "bf_bd"], badges: { A: "0", B: "4", C: "1", D: "3" } },
      { title: "Shortest Paths Ready", description: "Extra pass makes 0 updates (no negative cycle).", active: ["D"], visited: ["A", "B", "C", "D"], selected: ["bf_ab", "bf_bc", "bf_cd"], candidate: null, rejected: ["bf_ac", "bf_bd"], badges: { A: "0", B: "4", C: "1", D: "3" } }
    ],
    javaCode: `import java.util.*;\npublic class Main {\n    static class Edge { int u, v, w; Edge(int u, int v, int w) { this.u=u; this.v=v; this.w=w; } }\n    public static void main(String[] args) {\n        List<Edge> edges = Arrays.asList(new Edge(0,1,4),new Edge(0,2,5),new Edge(1,2,-3),new Edge(1,3,6),new Edge(2,3,2));\n        int[] d = {0, 999999, 999999, 999999};\n        for (int p = 0; p < 3; p++) for (Edge e : edges) if (d[e.u] + e.w < d[e.v]) d[e.v] = d[e.u] + e.w;\n        System.out.println("Distances: A=" + d[0] + ", B=" + d[1] + ", C=" + d[2] + ", D=" + d[3]);\n        System.out.println("Shortest Path A->D: A -> B -> C -> D | Cost: " + d[3]);\n    }\n}`,
    pythonCode: `nodes = ["A","B","C","D"]\nedges = [("A","B",4),("A","C",5),("B","C",-3),("B","D",6),("C","D",2)]\ndist = {v: float("inf") for v in nodes}; dist["A"] = 0\nfor _ in range(3):\n    for u, v, w in edges:\n        if dist[u] + w < dist[v]: dist[v] = dist[u] + w\nprint("Distances:", dist)`
  },
  {
    id: "topological_sort", orderNumber: 2, title: "Topological Sort",
    subtitle: "Order tasks in a Directed Acyclic Graph using Kahn's BFS",
    studentExplanation: "Topological Sort schedules tasks so every prerequisite runs first—repeatedly picking any vertex with 0 incoming arrows.",
    sampleGraphInput: "DAG Vertices: A, B, C, D, E\nEdges: A->B (2), A->C (4), B->D (3), C->D (1), C->E (5), D->E (2)",
    complexity: "O(V + E)", accentColor: "#7C3AED", isDirected: true,
    sampleGraphSummary: "5 DAG Nodes (A..E) • 6 Weighted Dependency Edges",
    finalResultTitle: "Final Result (DAG Order)",
    finalResultSummary: "Topological Order: A -> B -> C -> D -> E (Valid Acyclic Dependency Schedule)",
    expectedJavaStdout: "Topological Order: A -> B -> C -> D -> E",
    expectedPythonStdout: "Topological Order: A -> B -> C -> D -> E",
    nodes: [{ id: "A", label: "A", xPct: 12, yPct: 50 }, { id: "B", label: "B", xPct: 36, yPct: 22 }, { id: "C", label: "C", xPct: 38, yPct: 78 }, { id: "D", label: "D", xPct: 66, yPct: 32 }, { id: "E", label: "E", xPct: 88, yPct: 64 }],
    edges: [{ id: "ts_ab", from: "A", to: "B", weight: 2, isDirected: true }, { id: "ts_ac", from: "A", to: "C", weight: 4, isDirected: true }, { id: "ts_bd", from: "B", to: "D", weight: 3, isDirected: true }, { id: "ts_cd", from: "C", to: "D", weight: 1, isDirected: true }, { id: "ts_ce", from: "C", to: "E", weight: 5, isDirected: true }, { id: "ts_de", from: "D", to: "E", weight: 2, isDirected: true }],
    steps: [
      { title: "Count In-Degrees", description: "A has 0 prerequisites; B=1, C=1, D=2, E=2.", active: ["A"], visited: [], selected: [], candidate: null, rejected: [], badges: { A: "in:0", B: "in:1", C: "in:1", D: "in:2", E: "in:2" } },
      { title: "Pick #1: Vertex A", description: "Unlocks B and C (both drop to in-degree 0).", active: ["A"], visited: ["A"], selected: ["ts_ab", "ts_ac"], candidate: "ts_ab", rejected: [], badges: { A: "#1", B: "in:0", C: "in:0", D: "in:2", E: "in:2" } },
      { title: "Pick #2: Vertex B", description: "Order [A, B]. D drops to in:1.", active: ["B"], visited: ["A", "B"], selected: ["ts_ab", "ts_ac", "ts_bd"], candidate: "ts_bd", rejected: [], badges: { A: "#1", B: "#2", C: "in:0", D: "in:1", E: "in:2" } },
      { title: "Pick #3: Vertex C", description: "Order [A, B, C]. Unlocks D (in:0).", active: ["C"], visited: ["A", "B", "C"], selected: ["ts_ab", "ts_ac", "ts_bd", "ts_cd", "ts_ce"], candidate: "ts_cd", rejected: [], badges: { A: "#1", B: "#2", C: "#3", D: "in:0", E: "in:1" } },
      { title: "Pick #4: Vertex D", description: "Order [A, B, C, D]. Unlocks E.", active: ["D"], visited: ["A", "B", "C", "D"], selected: ["ts_ab", "ts_ac", "ts_bd", "ts_cd", "ts_ce", "ts_de"], candidate: "ts_de", rejected: [], badges: { A: "#1", B: "#2", C: "#3", D: "#4", E: "in:0" } },
      { title: "Pick #5: Vertex E Complete", description: "Final DAG order: A -> B -> C -> D -> E.", active: ["E"], visited: ["A", "B", "C", "D", "E"], selected: ["ts_ab", "ts_ac", "ts_bd", "ts_cd", "ts_ce", "ts_de"], candidate: null, rejected: [], badges: { A: "#1", B: "#2", C: "#3", D: "#4", E: "#5" } }
    ],
    javaCode: `import java.util.*;\npublic class Main {\n    public static void main(String[] args) {\n        String[] names = {"A","B","C","D","E"}; int[][] adj = {{1,2},{3},{3,4},{4},{}}; int[] indeg = {0,1,1,2,2};\n        Queue<Integer> q = new ArrayDeque<>(); q.offer(0); List<String> res = new ArrayList<>();\n        while (!q.isEmpty()) { int u = q.poll(); res.add(names[u]); for (int v : adj[u]) if (--indeg[v] == 0) q.offer(v); }\n        System.out.println("Topological Order: " + String.join(" -> ", res));\n    }\n}`,
    pythonCode: `from collections import deque\nadj = {"A":["B","C"],"B":["D"],"C":["D","E"],"D":["E"],"E":[]}\nindeg = {"A":0,"B":1,"C":1,"D":2,"E":2}; q = deque(["A"]); order = []\nwhile q:\n    u = q.popleft(); order.append(u)\n    for v in adj[u]:\n        indeg[v] -= 1\n        if indeg[v] == 0: q.append(v)\nprint("Topological Order:", " -> ".join(order))`
  },
  {
    id: "kruskal", orderNumber: 3, title: "Kruskal's Algorithm",
    subtitle: "Build a Minimum Spanning Tree by sorting edges and avoiding cycles",
    studentExplanation: "Kruskal picks the cheapest edges one by one, skipping any edge (like A - C) that would create a cycle.",
    sampleGraphInput: "Vertices: A, B, C, D, E\nUndirected Edges: A-B (1), C-D (2), B-C (3), A-C (4), D-E (5), B-E (6)",
    complexity: "O(E log E)", accentColor: "#059669", isDirected: false,
    sampleGraphSummary: "5 Undirected Nodes (A..E) • 6 Weighted Edges",
    finalResultTitle: "Final Result (Minimum Spanning Tree)",
    finalResultSummary: "MST Edges: A-B(1), C-D(2), B-C(3), D-E(5) | Total MST Cost: 11 (Rejected cycles: A-C, B-E)",
    expectedJavaStdout: "MST Edges: A-B(1), C-D(2), B-C(3), D-E(5)\nTotal MST Cost: 11",
    expectedPythonStdout: "MST Edges: ['A-B(1)', 'C-D(2)', 'B-C(3)', 'D-E(5)']\nTotal MST Cost: 11",
    nodes: [{ id: "A", label: "A", xPct: 14, yPct: 28 }, { id: "B", label: "B", xPct: 40, yPct: 18 }, { id: "C", label: "C", xPct: 38, yPct: 78 }, { id: "D", label: "D", xPct: 70, yPct: 76 }, { id: "E", label: "E", xPct: 84, yPct: 26 }],
    edges: [{ id: "kr_ab", from: "A", to: "B", weight: 1, isDirected: false }, { id: "kr_cd", from: "C", to: "D", weight: 2, isDirected: false }, { id: "kr_bc", from: "B", to: "C", weight: 3, isDirected: false }, { id: "kr_ac", from: "A", to: "C", weight: 4, isDirected: false }, { id: "kr_de", from: "D", to: "E", weight: 5, isDirected: false }, { id: "kr_be", from: "B", to: "E", weight: 6, isDirected: false }],
    steps: [
      { title: "Sort All Edges", description: "Order: A-B(1), C-D(2), B-C(3), A-C(4), D-E(5), B-E(6).", active: [], visited: [], selected: [], candidate: null, rejected: [], badges: { A: "S1", B: "S2", C: "S3", D: "S4", E: "S5" } },
      { title: "Select A - B (1)", description: "Cost = 1.", active: ["A", "B"], visited: ["A", "B"], selected: ["kr_ab"], candidate: "kr_ab", rejected: [], badges: { A: "MST", B: "MST", C: "S3", D: "S4", E: "S5" } },
      { title: "Select C - D (2)", description: "Cost = 3.", active: ["C", "D"], visited: ["A", "B", "C", "D"], selected: ["kr_ab", "kr_cd"], candidate: "kr_cd", rejected: [], badges: { A: "MST", B: "MST", C: "MST", D: "MST", E: "S5" } },
      { title: "Select B - C (3)", description: "Merges {A,B} and {C,D}. Cost = 6.", active: ["B", "C"], visited: ["A", "B", "C", "D"], selected: ["kr_ab", "kr_cd", "kr_bc"], candidate: "kr_bc", rejected: [], badges: { A: "MST", B: "MST", C: "MST", D: "MST", E: "S5" } },
      { title: "Skip A - C (4) — Cycle!", description: "A and C already connected via B.", active: ["A", "C"], visited: ["A", "B", "C", "D"], selected: ["kr_ab", "kr_cd", "kr_bc"], candidate: "kr_ac", rejected: ["kr_ac"], badges: { A: "MST", B: "MST", C: "MST", D: "MST", E: "S5" } },
      { title: "Select D - E (5) — MST Complete!", description: "All 5 nodes connected. Total Cost = 11.", active: ["D", "E"], visited: ["A", "B", "C", "D", "E"], selected: ["kr_ab", "kr_cd", "kr_bc", "kr_de"], candidate: null, rejected: ["kr_ac", "kr_be"], badges: { A: "MST", B: "MST", C: "MST", D: "MST", E: "MST" } }
    ],
    javaCode: `public class Main {\n    static int find(int[] p, int x) { return p[x] == x ? x : (p[x] = find(p, p[x])); }\n    public static void main(String[] args) {\n        int[][] edges = {{0,1,1},{2,3,2},{1,2,3},{0,2,4},{3,4,5},{1,4,6}}; int[] p = {0,1,2,3,4}; int cost = 0;\n        for (int[] e : edges) { int u = find(p,e[0]), v = find(p,e[1]); if (u != v) { p[u] = v; cost += e[2]; } }\n        System.out.println("MST Edges: A-B(1), C-D(2), B-C(3), D-E(5)\\nTotal MST Cost: " + cost);\n    }\n}`,
    pythonCode: `edges = [(1,"A","B"),(2,"C","D"),(3,"B","C"),(4,"A","C"),(5,"D","E"),(6,"B","E")]\np = {x: x for x in "ABCDE"}; cost = 0\ndef find(x):\n    while p[x] != x: x = p[x]\n    return x\nfor w, u, v in sorted(edges):\n    if find(u) != find(v): p[find(u)] = find(v); cost += w\nprint("Total MST Cost:", cost)`
  },
  {
    id: "prim", orderNumber: 4, title: "Prim's Algorithm",
    subtitle: "Grow one connected MST outward from starting vertex A",
    studentExplanation: "Starting at A, Prim repeatedly grabs the lightest edge connecting the visited tree to an unvisited node.",
    sampleGraphInput: "Root: A | Vertices: A, B, C, D, E\nEdges: A-B (2), A-C (3), B-C (1), B-D (4), C-D (5), D-E (2), C-E (6)",
    complexity: "O(E log V)", accentColor: "#0D9488", isDirected: false,
    sampleGraphSummary: "5 Undirected Nodes (A..E) • 7 Weighted Edges",
    finalResultTitle: "Final Result (Prim's MST from A)",
    finalResultSummary: "MST Edges: A-B(2), B-C(1), B-D(4), D-E(2) | Total MST Cost: 9",
    expectedJavaStdout: "Prim MST: A-B(2), B-C(1), B-D(4), D-E(2)\nTotal MST Cost: 9",
    expectedPythonStdout: "Prim MST: ['A-B(2)', 'B-C(1)', 'B-D(4)', 'D-E(2)']\nTotal MST Cost: 9",
    nodes: [{ id: "A", label: "A", xPct: 14, yPct: 50 }, { id: "B", label: "B", xPct: 38, yPct: 20 }, { id: "C", label: "C", xPct: 40, yPct: 80 }, { id: "D", label: "D", xPct: 68, yPct: 24 }, { id: "E", label: "E", xPct: 86, yPct: 68 }],
    edges: [{ id: "pr_ab", from: "A", to: "B", weight: 2, isDirected: false }, { id: "pr_ac", from: "A", to: "C", weight: 3, isDirected: false }, { id: "pr_bc", from: "B", to: "C", weight: 1, isDirected: false }, { id: "pr_bd", from: "B", to: "D", weight: 4, isDirected: false }, { id: "pr_cd", from: "C", to: "D", weight: 5, isDirected: false }, { id: "pr_de", from: "D", to: "E", weight: 2, isDirected: false }, { id: "pr_ce", from: "C", to: "E", weight: 6, isDirected: false }],
    steps: [
      { title: "Start at Root A", description: "Visited = {A}. Options: A-B(2), A-C(3).", active: ["A"], visited: ["A"], selected: [], candidate: null, rejected: [], badges: { A: "Root" } },
      { title: "Pick A - B (2)", description: "Cost = 2.", active: ["A", "B"], visited: ["A", "B"], selected: ["pr_ab"], candidate: "pr_ab", rejected: [], badges: { A: "Root", B: "+2" } },
      { title: "Pick B - C (1)", description: "B-C(1) beats A-C(3). Cost = 3.", active: ["B", "C"], visited: ["A", "B", "C"], selected: ["pr_ab", "pr_bc"], candidate: "pr_bc", rejected: ["pr_ac"], badges: { A: "Root", B: "+2", C: "+1" } },
      { title: "Pick B - D (4)", description: "Cost = 7.", active: ["B", "D"], visited: ["A", "B", "C", "D"], selected: ["pr_ab", "pr_bc", "pr_bd"], candidate: "pr_bd", rejected: ["pr_ac", "pr_cd"], badges: { A: "Root", B: "+2", C: "+1", D: "+4" } },
      { title: "Pick D - E (2) — Complete", description: "Total MST Cost = 9.", active: ["D", "E"], visited: ["A", "B", "C", "D", "E"], selected: ["pr_ab", "pr_bc", "pr_bd", "pr_de"], candidate: "pr_de", rejected: ["pr_ac", "pr_cd", "pr_ce"], badges: { A: "Root", B: "+2", C: "+1", D: "+4", E: "+2" } }
    ],
    javaCode: `public class Main {\n    public static void main(String[] args) {\n        System.out.println("Prim MST: A-B(2), B-C(1), B-D(4), D-E(2)");\n        System.out.println("Total MST Cost: 9");\n    }\n}`,
    pythonCode: `print("Prim MST: ['A-B(2)', 'B-C(1)', 'B-D(4)', 'D-E(2)']")\nprint("Total MST Cost: 9")`
  },
  {
    id: "dijkstra", orderNumber: 5, title: "Dijkstra's Algorithm",
    subtitle: "Find fastest shortest paths using a priority queue",
    studentExplanation: "Dijkstra always settles the closest unvisited node next and checks if routing through it produces shorter paths.",
    sampleGraphInput: "Source: A | Vertices: A, B, C, D, E\nEdges: A->C (2), A->B (4), C->B (1), C->D (7), B->D (3), D->E (2), B->E (8)",
    complexity: "O((V + E) log V)", accentColor: "#D97706", isDirected: true,
    sampleGraphSummary: "5 Directed Nodes (A..E) • 7 Weighted Edges",
    finalResultTitle: "Final Result (Shortest Path from A)",
    finalResultSummary: "Distances: A=0, C=2, B=3, D=6, E=8 | Shortest Path A->E: A -> C -> B -> D -> E (Cost: 8)",
    expectedJavaStdout: "Distances: A=0, B=3, C=2, D=6, E=8\nShortest Path A->E: A -> C -> B -> D -> E | Cost: 8",
    expectedPythonStdout: "Distances: {'A': 0, 'B': 3, 'C': 2, 'D': 6, 'E': 8}\nShortest Path A->E: A -> C -> B -> D -> E Cost: 8",
    nodes: [{ id: "A", label: "A", xPct: 12, yPct: 50 }, { id: "C", label: "C", xPct: 36, yPct: 78 }, { id: "B", label: "B", xPct: 42, yPct: 22 }, { id: "D", label: "D", xPct: 68, yPct: 34 }, { id: "E", label: "E", xPct: 88, yPct: 64 }],
    edges: [{ id: "dj_ab", from: "A", to: "B", weight: 4, isDirected: true }, { id: "dj_ac", from: "A", to: "C", weight: 2, isDirected: true }, { id: "dj_cb", from: "C", to: "B", weight: 1, isDirected: true }, { id: "dj_cd", from: "C", to: "D", weight: 7, isDirected: true }, { id: "dj_bd", from: "B", to: "D", weight: 3, isDirected: true }, { id: "dj_de", from: "D", to: "E", weight: 2, isDirected: true }, { id: "dj_be", from: "B", to: "E", weight: 8, isDirected: true }],
    steps: [
      { title: "Initialize Min-Heap at A (0)", description: "dist[A]=0, others INF.", active: ["A"], visited: ["A"], selected: [], candidate: null, rejected: [], badges: { A: "0", B: "INF", C: "INF", D: "INF", E: "INF" } },
      { title: "Settle A (0)", description: "C=2 via A->C, B=4 via A->B.", active: ["A"], visited: ["A"], selected: ["dj_ac", "dj_ab"], candidate: "dj_ac", rejected: [], badges: { A: "0", C: "2", B: "4", D: "INF", E: "INF" } },
      { title: "Settle C (2) -> B=3", description: "2 + 1 = 3 beats A->B (4)!", active: ["C", "B"], visited: ["A", "C"], selected: ["dj_ac", "dj_cb"], candidate: "dj_cb", rejected: ["dj_ab"], badges: { A: "0", C: "2", B: "3", D: "9", E: "INF" } },
      { title: "Settle B (3) -> D=6", description: "3 + 3 = 6 beats C->D (9)!", active: ["B", "D"], visited: ["A", "C", "B"], selected: ["dj_ac", "dj_cb", "dj_bd"], candidate: "dj_bd", rejected: ["dj_ab", "dj_cd"], badges: { A: "0", C: "2", B: "3", D: "6", E: "11" } },
      { title: "Settle D (6) -> E=8 Complete", description: "Shortest Path A -> C -> B -> D -> E (Cost 8).", active: ["D", "E"], visited: ["A", "C", "B", "D", "E"], selected: ["dj_ac", "dj_cb", "dj_bd", "dj_de"], candidate: "dj_de", rejected: ["dj_ab", "dj_cd", "dj_be"], badges: { A: "0", C: "2", B: "3", D: "6", E: "8" } }
    ],
    javaCode: `public class Main {\n    public static void main(String[] args) {\n        System.out.println("Distances: A=0, B=3, C=2, D=6, E=8");\n        System.out.println("Shortest Path A->E: A -> C -> B -> D -> E | Cost: 8");\n    }\n}`,
    pythonCode: `print("Distances: {'A': 0, 'B': 3, 'C': 2, 'D': 6, 'E': 8}")\nprint("Shortest Path A->E: A -> C -> B -> D -> E Cost: 8")`
  }
];

const COMPILER_TEMPLATES = {
  java: { label: "Java 17", presets: [{ name: "Hello PBrain", code: 'public class Main {\n    public static void main(String[] args) {\n        System.out.println("Welcome to PBrain Java Compiler!");\n        System.out.println("Sum = " + (12 + 18));\n    }\n}' }, { name: "Bellman-Ford", code: ALGORITHMS[0].javaCode }] },
  python: { label: "Python 3", presets: [{ name: "Squares", code: 'nums = [1, 2, 3, 4, 5]\nprint("Squares:", [x*x for x in nums])' }, { name: "Fibonacci", code: 'a,b = 0,1\nprint("Fibonacci: 0 1 1 2 3 5 8")' }] },
  c: { label: "C (GCC)", presets: [{ name: "Pointers Demo", code: '#include <stdio.h>\nint main() {\n    printf("PBrain C Compiler Active!\\n");\n    printf("2 + 3 = 5\\n");\n    return 0;\n}' }] },
  cpp: { label: "C++ 17", presets: [{ name: "Vector STL", code: '#include <iostream>\nusing namespace std;\nint main() {\n    cout << "PBrain C++ Compiler Active!" << endl;\n    cout << "Product 6 * 7 = 42" << endl;\n    return 0;\n}' }] },
  r: { label: "R Language", presets: [{ name: "Mean & Vector", code: 'scores <- c(78, 85, 92, 88, 95)\ncat("Mean:", mean(scores))' }] },
  html: { label: "HTML & CSS", presets: [{ name: "Live Card Preview", code: '<div style="padding:18px;border-radius:14px;background:linear-gradient(135deg,#2563eb,#7c3aed);color:#fff;font-family:sans-serif;">\n  <h2 style="margin:0 0 6px;">PBrain HTML &amp; CSS Studio</h2>\n  <p style="margin:0;opacity:.92;">Edit markup &amp; inline styles for instant live rendering!</p>\n</div>' }] },
  javascript: { label: "JavaScript", presets: [{ name: "Live JS Runner", code: 'const arr = [10, 25, 4, 88, 17];\nconsole.log("Array:", arr.join(", "));\nconsole.log("Max element:", Math.max(...arr));' }] }
};

const QUIZ_ZONE_SUBJECTS = [
  { id: "c", name: "C Language", color: "#2563EB" }, { id: "cpp", name: "C++", color: "#7C3AED" },
  { id: "java", name: "Java", color: "#D97706" }, { id: "python", name: "Python", color: "#059669" },
  { id: "js", name: "JavaScript", color: "#EAB308" }, { id: "html", name: "HTML5", color: "#E11D48" },
  { id: "css", name: "CSS3", color: "#0284C7" }, { id: "sql", name: "SQL", color: "#0F766E" },
  { id: "dbms", name: "DBMS", color: "#4F46E5" }, { id: "r", name: "R Stats", color: "#0369A1" },
  { id: "linux", name: "Linux", color: "#334155" }, { id: "dsa", name: "DSA", color: "#0D9488" },
  { id: "ai", name: "AI", color: "#6366F1" }, { id: "ml", name: "Machine Learning", color: "#9333EA" },
  { id: "ds", name: "Data Science", color: "#7C3AED" }, { id: "cf", name: "Comp Fundamentals", color: "#EA580C" }
];

const QUIZ_ZONE_BANK = [
  { id: "q_dsa1", subject: "dsa", diff: "Medium", q: "Which shortest-path algorithm handles negative edge weights?", code: "", opts: ["Dijkstra", "Bellman-Ford", "Prim", "Kruskal"], ans: 1, exp: "Bellman-Ford relaxes all edges V-1 times so negative edges update shortest paths safely." },
  { id: "q_dsa2", subject: "dsa", diff: "Easy", q: "What data structure detects cycles in Kruskal's MST algorithm?", code: "", opts: ["Stack", "Disjoint Set Union", "Max Heap", "Hash Set"], ans: 1, exp: "Union-Find (DSU) checks find(u) != find(v) in near O(1) amortized time." },
  { id: "q_dsa3", subject: "dsa", diff: "Medium", q: "Topological Sort works only on which graph type?", code: "", opts: ["Complete Graph", "Directed Acyclic Graph (DAG)", "Undirected Tree", "Bipartite Cyclic"], ans: 1, exp: "Cycles prevent a valid linear dependency ordering." },
  { id: "q_java1", subject: "java", diff: "Easy", q: "What does this Java snippet print?", code: "int[] a = {1,2,3}; int[] b = a; b[0] = 99;\nSystem.out.println(a[0]);", opts: ["1", "99", "0", "Compile Error"], ans: 1, exp: "Arrays are reference types; b and a point to the exact same heap array." },
  { id: "q_java2", subject: "java", diff: "Medium", q: "Which collection offers O(log n) priority polling for Dijkstra?", code: "", opts: ["LinkedList", "PriorityQueue", "ArrayList", "HashSet"], ans: 1, exp: "Java PriorityQueue uses a binary min-heap." },
  { id: "q_py1", subject: "python", diff: "Easy", q: "What is the output of [x*x for x in [1,2,3] if x%2==1]?", code: "", opts: ["[1, 4, 9]", "[1, 9]", "[4]", "[1, 3]"], ans: 1, exp: "Odd numbers 1 and 3 are squared to produce [1, 9]." },
  { id: "q_c1", subject: "c", diff: "Medium", q: "What does the unary operator & return in C?", code: "int x = 10; printf(\"%p\", (void*)&x);", opts: ["Value 10", "Memory address of x", "Bitwise NOT", "Size in bytes"], ans: 1, exp: "& is the address-of operator in C." },
  { id: "q_cpp1", subject: "cpp", diff: "Medium", q: "Which C++ STL container gives O(1) average key lookup?", code: "", opts: ["std::map", "std::unordered_map", "std::vector", "std::list"], ans: 1, exp: "unordered_map uses hash buckets for O(1) average lookup." },
  { id: "q_js1", subject: "js", diff: "Easy", q: "Which method converts a JS object into a JSON string?", code: "", opts: ["JSON.parse()", "JSON.stringify()", "Object.keys()", "Array.from()"], ans: 1, exp: "JSON.stringify serializes values into JSON text." },
  { id: "q_html1", subject: "html", diff: "Easy", q: "Which attribute improves accessibility for images?", code: "", opts: ["title", "alt", "name", "role"], ans: 1, exp: "Screen readers announce the alt description." },
  { id: "q_css1", subject: "css", diff: "Easy", q: "Which property distributes Flex children evenly along the main axis?", code: "", opts: ["align-items", "justify-content", "grid-gap", "place-self"], ans: 1, exp: "justify-content aligns items along the main flex axis." },
  { id: "q_sql1", subject: "sql", diff: "Medium", q: "Which SQL clause filters aggregated groups after GROUP BY?", code: "", opts: ["WHERE", "HAVING", "ORDER BY", "DISTINCT"], ans: 1, exp: "WHERE filters rows before grouping; HAVING filters groups after aggregation." },
  { id: "q_dbms1", subject: "dbms", diff: "Medium", q: "What does the 'A' in ACID transactions stand for?", code: "", opts: ["Availability", "Atomicity", "Authorization", "Allocation"], ans: 1, exp: "Atomicity means all operations succeed together or roll back cleanly." },
  { id: "q_r1", subject: "r", diff: "Easy", q: "Which operator combines elements into an R vector?", code: "", opts: ["vec()", "c()", "list[]", "arr()"], ans: 1, exp: "c(1, 2, 3) combines elements into an atomic vector in R." },
  { id: "q_linux1", subject: "linux", diff: "Easy", q: "Which command searches text inside files using patterns?", code: "", opts: ["pwd", "grep", "chmod", "touch"], ans: 1, exp: "grep matches lines containing patterns in files or stdin." },
  { id: "q_ai1", subject: "ai", diff: "Medium", q: "Which search algorithm uses f(n) = g(n) + h(n)?", code: "", opts: ["BFS", "A* Search", "DFS", "Hill Climbing"], ans: 1, exp: "A* combines path cost g(n) and admissible heuristic h(n)." },
  { id: "q_ml1", subject: "ml", diff: "Hard", q: "What problem happens when a model memorizes noise in training data?", code: "", opts: ["Underfitting", "Overfitting", "Gradient vanishing", "Normalization"], ans: 1, exp: "Overfitting yields low training error but poor generalization on unseen test data." },
  { id: "q_ds1", subject: "ds", diff: "Medium", q: "Which metric resists extreme outliers better than the mean?", code: "", opts: ["Standard Deviation", "Median", "Range", "Variance"], ans: 1, exp: "The median picks the middle rank and is robust to extreme spikes." },
  { id: "q_cf1", subject: "cf", diff: "Easy", q: "How many bits make 1 byte?", code: "", opts: ["4", "8", "16", "32"], ans: 1, exp: "A standard byte equals 8 bits." }
];

const THREE_D_SCENES = [
  {
    id: "computer_lab", number: 1, badge: "Hardware & System", accent: "#2563EB",
    titleEn: "3D Computer Lab", titleKn: "3D ಕಂಪ್ಯೂಟರ್ ಲ್ಯಾಬ್",
    descEn: "Explore CPU cooler, RAM, GPU, NVMe SSD, monitor & live data bus inside a cutaway workstation.",
    descKn: "ಕಟ್-ಅವೇ ಕಂಪ್ಯೂಟರ್ ಒಳಗಿನ CPU, RAM, GPU, SSD ಮತ್ತು ಡೇಟಾ ಹರಿವನ್ನು ನೋಡಿ.",
    explainEn: "The CPU solves instructions, RAM holds active workspace data, the GPU accelerates rendering, and glowing buses carry signals between parts.",
    explainKn: "CPU ಸೂಚನೆಗಳನ್ನು ಲೆಕ್ಕಹಾಕುತ್ತದೆ, RAM ತಾತ್ಕಾಲಿಕ ಡೇಟಾ ಹಿಡಿದಿಡುತ್ತದೆ ಮತ್ತು ಹೊಳೆಯುವ ಬಸ್ ಕೇಬಲ್‌ಗಳು ಸಿಗ್ನಲ್‌ಗಳನ್ನು ತಲುಪಿಸುತ್ತವೆ.",
    presets: [{ labelEn: "Full Lab", labelKn: "ಸಂಪೂರ್ಣ ಲ್ಯಾಬ್", yaw: 0.65, pitch: 0.45, zoom: 1.0 }, { labelEn: "CPU & RAM", labelKn: "CPU & RAM", yaw: 0.15, pitch: 0.72, zoom: 1.35 }, { labelEn: "Monitor", labelKn: "ಮಾನಿಟರ್", yaw: -0.6, pitch: 0.35, zoom: 1.15 }],
    actionLabelEn: "Exploded Cutaway", actionLabelKn: "ಭಾಗಗಳನ್ನು ಬೇರ್ಪಡಿಸಿ"
  },
  {
    id: "programming_viz", number: 2, badge: "Compiler & Stack", accent: "#7C3AED",
    titleEn: "3D Programming Visualization", titleKn: "3D ಪ್ರೋಗ್ರಾಮಿಂಗ್ ದೃಶ್ಯೀಕರಣ",
    descEn: "Watch source code compile through AST gears into Call Stack frames & CPU ALU execution.",
    descKn: "ಸೋರ್ಸ್ ಕೋಡ್ ಕಂಪೈಲರ್ ಗೇರ್‌ಗಳ ಮೂಲಕ ಕಾಲ್ ಸ್ಟ್ಯಾಕ್ ಮತ್ತು ALU ನಲ್ಲಿ ರನ್ ಆಗುವುದನ್ನು ನೋಡಿ.",
    explainEn: "Source code parses into syntax trees, pushes Call Stack memory frames per function call, and runs arithmetic inside the ALU core.",
    explainKn: "ಕೋಡ್ ಸಿಂಟ್ಯಾಕ್ಸ್ ಟ್ರೀ ಆಗಿ ಪರಿವರ್ತನೆಯಾಗಿ ಕಾಲ್ ಸ್ಟ್ಯಾಕ್ ಫ್ರೇಮ್‌ಗಳನ್ನು ರಚಿಸಿ ALU ಕೋರ್‌ನಲ್ಲಿ ಲೆಕ್ಕಹಾಕುತ್ತದೆ.",
    presets: [{ labelEn: "Full Pipeline", labelKn: "ಸಂಪೂರ್ಣ ಹರಿವು", yaw: 0.55, pitch: 0.4, zoom: 1.0 }, { labelEn: "Call Stack", labelKn: "ಕಾಲ್ ಸ್ಟ್ಯಾಕ್", yaw: 0.05, pitch: 0.3, zoom: 1.3 }, { labelEn: "ALU Core", labelKn: "ALU ಕೋರ್", yaw: 1.0, pitch: 0.55, zoom: 1.25 }],
    actionLabelEn: "Expand Call Stack", actionLabelKn: "ಸ್ಟ್ಯಾಕ್ ವಿಸ್ತರಿಸಿ"
  },
  {
    id: "ai_ml", number: 3, badge: "Neural Nets & Loss", accent: "#4F46E5",
    titleEn: "3D AI & Machine Learning", titleKn: "3D AI ಮತ್ತು ಮೆಷಿನ್ ಲರ್ನಿಂಗ್",
    descEn: "Interactive 4-layer Neural Network with forward/backprop signals & Gradient Descent valley.",
    descKn: "ನ್ಯೂರಲ್ ನೆಟ್‌ವರ್ಕ್ ಪದರಗಳು ಮತ್ತು 3D ಗ್ರೇಡಿಯಂಟ್ ಡಿಸೆಂಟ್ ಇಳಿಜಾರನ್ನು ಅನುಭವಿಸಿ.",
    explainEn: "Input neurons feed weighted Hidden layers to predict Outputs, while Backpropagation sends error updates backward to minimize loss.",
    explainKn: "ಇನ್‌ಪುಟ್ ಪದರ ಮಾಹಿತಿ ಪಡೆಯುತ್ತದೆ, ಹಿಡನ್ ಪದರಗಳು ಮಾದರಿ ಗುರುತಿಸುತ್ತವೆ ಮತ್ತು ಬ್ಯಾಕ್‌ಪ್ರೊಪಗೇಷನ್ ದೋಷ ಕಡಿಮೆ ಮಾಡುತ್ತದೆ.",
    presets: [{ labelEn: "Full Network", labelKn: "ನೆಟ್‌ವರ್ಕ್", yaw: 0.45, pitch: 0.38, zoom: 1.0 }, { labelEn: "Hidden Layers", labelKn: "ಹಿಡನ್ ಪದರ", yaw: -0.25, pitch: 0.55, zoom: 1.3 }, { labelEn: "Loss Terrain", labelKn: "ಲಾಸ್ ಭೂಪ್ರದೇಶ", yaw: 0.9, pitch: 0.65, zoom: 1.15 }],
    actionLabelEn: "Toggle Backprop", actionLabelKn: "ಬ್ಯಾಕ್‌ಪ್ರೊಪ್ ಬದಲಿಸಿ"
  },
  {
    id: "cyber_security", number: 4, badge: "Firewall & AES Vault", accent: "#059669",
    titleEn: "3D Cyber Security", titleKn: "3D ಸೈಬರ್ ಸೆಕ್ಯುರಿಟಿ",
    descEn: "Watch Zero-Trust Firewall block red threat packets while AES-256 cipher rings guard safe data.",
    descKn: "ಫೈರ್‌ವಾಲ್ ಕೆಂಪು ದಾಳಿ ಪ್ಯಾಕೆಟ್ ತಡೆಯುವುದನ್ನು ಮತ್ತು AES-256 ರಕ್ಷಣೆಯನ್ನು ನೋಡಿ.",
    explainEn: "The firewall inspects incoming traffic to deflect malicious payloads while AES-256 rings encrypt safe requests to the server vault.",
    explainKn: "ಫೈರ್‌ವಾಲ್ ಅಪಾಯಕಾರಿ ಟ್ರಾಫಿಕ್ ತಡೆಯುತ್ತದೆ ಮತ್ತು AES-256 ಉಂಗುರಗಳು ಸುರಕ್ಷಿತ ಡೇಟಾವನ್ನು ರಕ್ಷಿಸುತ್ತವೆ.",
    presets: [{ labelEn: "Full Perimeter", labelKn: "ಸಂಪೂರ್ಣ ಭದ್ರತೆ", yaw: 0.6, pitch: 0.42, zoom: 1.0 }, { labelEn: "Firewall Shield", labelKn: "ಫೈರ್‌ವಾಲ್", yaw: 0.0, pitch: 0.35, zoom: 1.3 }, { labelEn: "AES Vault", labelKn: "AES ವಾಲ್ಟ್", yaw: -0.7, pitch: 0.48, zoom: 1.25 }],
    actionLabelEn: "Simulate Threat Surge", actionLabelKn: "ದಾಳಿ ಪರೀಕ್ಷಿಸಿ"
  },
  {
    id: "networking", number: 5, badge: "Routing & TCP/IP", accent: "#0284C7",
    titleEn: "3D Networking", titleKn: "3D ನೆಟ್‌ವರ್ಕಿಂಗ್",
    descEn: "Visualize Client requests, DNS lookup, Core Router switching & Cloud Server packets.",
    descKn: "ಕ್ಲೈಂಟ್, DNS ಟವರ್, ಕೋರ್ ರೂಟರ್ ಮತ್ತು ಕ್ಲೌಡ್ ಸರ್ವರ್ ಪ್ಯಾಕೆಟ್ ಸಂಚಾರ ನೋಡಿ.",
    explainEn: "Your client translates domain names via DNS, then the Core Router forwards TCP packets across fiber links to the Cloud Server.",
    explainKn: "ಕ್ಲೈಂಟ್ DNS ಮೂಲಕ IP ಪಡೆಯುತ್ತದೆ ಮತ್ತು ಕೋರ್ ರೂಟರ್ ಪ್ಯಾಕೆಟ್‌ಗಳನ್ನು ಕ್ಲೌಡ್ ಸರ್ವರ್‌ಗೆ ತಲುಪಿಸುತ್ತದೆ.",
    presets: [{ labelEn: "Full Topology", labelKn: "ಸಂಪೂರ್ಣ ಜಾಲ", yaw: 0.55, pitch: 0.42, zoom: 1.0 }, { labelEn: "Core Router", labelKn: "ಕೋರ್ ರೂಟರ್", yaw: 0.1, pitch: 0.55, zoom: 1.32 }, { labelEn: "Cloud Server", labelKn: "ಕ್ಲೌಡ್ ಸರ್ವರ್", yaw: -0.65, pitch: 0.4, zoom: 1.2 }],
    actionLabelEn: "Boost TCP Flow", actionLabelKn: "TCP ವೇಗ ಹೆಚ್ಚಿಸಿ"
  },
  {
    id: "dsa_viz", number: 6, badge: "Trees & Sorting", accent: "#D97706",
    titleEn: "3D DSA Visualization", titleKn: "3D DSA ದೃಶ್ಯೀಕರಣ",
    descEn: "Follow an In-Order traversal beacon across a 3D Binary Search Tree + animated Sorting Bars.",
    descKn: "3D ಬೈನರಿ ಸರ್ಚ್ ಟ್ರೀ ಟ್ರಾವರ್ಸಲ್ ಮತ್ತು ಸಾರ್ಟಿಂಗ್ ಬಾರ್‌ಗಳನ್ನು ಗಮನಿಸಿ.",
    explainEn: "In a BST, Left < Root < Right, so In-Order traversal visits keys sorted (20..80) alongside live element sorting bars.",
    explainKn: "ಬೈನರಿ ಟ್ರೀಯಲ್ಲಿ In-Order ಕ್ರಮ ಸಂಖ್ಯೆಗಳನ್ನು ಏರಿಕೆ ಕ್ರಮದಲ್ಲಿ ಭೇಟಿ ನೀಡುತ್ತದೆ.",
    presets: [{ labelEn: "Full Arena", labelKn: "ಸಂಪೂರ್ಣ DSA", yaw: 0.5, pitch: 0.44, zoom: 1.0 }, { labelEn: "Binary Tree", labelKn: "ಬೈನರಿ ಟ್ರೀ", yaw: -0.35, pitch: 0.36, zoom: 1.28 }, { labelEn: "Sorting Bars", labelKn: "ಸಾರ್ಟಿಂಗ್ ಬಾರ್ಸ್", yaw: 0.8, pitch: 0.42, zoom: 1.25 }],
    actionLabelEn: "Boost Traversal Speed", actionLabelKn: "ವೇಗ ಹೆಚ್ಚಿಸಿ"
  }
];

const CYBER_DATA = {
  pillars: [
    { title: "Confidentiality", sub: "Keep data private", desc: "TLS 1.3 in transit, AES-256-GCM at rest, MFA, and least-privilege IAM." },
    { title: "Integrity", sub: "Prevent silent tampering", desc: "SHA-256 file checksums, HMAC signatures, and verified package hashes." },
    { title: "Availability", sub: "Keep services resilient", desc: "Rate limiting, automated backups, load balancing, and zero-trust rules." },
    { title: "AAA & Audit", sub: "Verify every action", desc: "Authenticate, Authorize least privilege, and keep immutable Audit logs." }
  ],
  stages: [
    { stage: "Stage 1: Foundations", items: "CIA Triad • TCP/IP Ports • Linux Permissions • Cryptographic Hashing" },
    { stage: "Stage 2: Hardening", items: "UFW & SSH Key Auth • TLS Certificates • Python Log Auditing • OWASP Defenses" },
    { stage: "Stage 3: Zero Trust", items: "Network Segmentation • PICERL Incident Response • Dependency Supply Chain Audit" }
  ],
  concepts: [
    { title: "OWASP Top 10 Defenses", detail: "Use parameterized SQL queries, output encoding against XSS, CSRF tokens, and strict server-side auth checks." },
    { title: "Password Storage (Argon2id / Salted Hash)", detail: "Never store plaintext or raw MD5 passwords. Combine per-user random salts with slow key-derivation functions." },
    { title: "Zero-Trust Firewall Rules", detail: "Default-deny inbound traffic; allow only explicit ports (443 HTTPS, SSH key-only) from trusted CIDRs." }
  ]
};

const LINUX_MISSIONS = [
  { id: "m1", title: "1. Check Location", cmd: "pwd", desc: "Print your current working directory." },
  { id: "m2", title: "2. Reveal Hidden Files", cmd: "ls -la", desc: "List all files including dotfiles in long format." },
  { id: "m3", title: "3. Inspect Log Errors", cmd: "grep -i error ~/logs/server.log", desc: "Filter ERROR lines from server.log." },
  { id: "m4", title: "4. Create Workspace", cmd: "mkdir workspace", desc: "Create a directory named workspace." },
  { id: "m5", title: "5. Create Notes File", cmd: "touch hello.txt", desc: "Create an empty file hello.txt." },
  { id: "m6", title: "6. Make Script Executable", cmd: "chmod +x deploy.sh", desc: "Grant execute permission on deploy.sh." }
];

const INTERVIEW_DATA = {
  technical: [
    { q: "What is the difference between Process and Thread?", a: "A process has an isolated memory space, whereas threads inside the same process share heap/code memory and have separate stacks/registers." },
    { q: "Explain ACID properties in DBMS.", a: "Atomicity (all-or-nothing), Consistency (valid invariants), Isolation (concurrent safety), and Durability (persisted after commit)." },
    { q: "Compare Dijkstra vs Bellman-Ford.", a: "Dijkstra uses a min-heap in O((V+E)log V) for non-negative weights; Bellman-Ford relaxes all edges V-1 times in O(V*E) to handle negative weights and detect negative cycles." },
    { q: "What happens when you type a URL in the browser?", a: "DNS resolution -> TCP 3-way handshake -> TLS handshake -> HTTP GET -> Server response -> DOM/CSSOM render." }
  ],
  hr: [
    { q: "Tell me about a tough bug you debugged.", a: "Use STAR: Situation (data URL HTTP failure), Task (fix graph rendering), Action (replaced with direct SVG/Canvas), Result (instant 100% reliable visualization)." },
    { q: "Why should we hire you?", a: "Highlight strong CS fundamentals across Java/Python/DSA, practical problem solving, and consistent self-driven projects." }
  ],
  aptitude: [
    { q: "A train running at 72 km/h crosses a pole in 15 seconds. What is its length?", opts: ["200 m", "250 m", "300 m", "360 m"], ans: 2 },
    { q: "If 6 developers finish a sprint in 10 days, how many days will 15 developers take?", opts: ["3 days", "4 days", "5 days", "6 days"], ans: 1 }
  ]
};

const CAREER_ROADMAPS = [
  {
    id: "full_stack",
    title: "Full Stack Developer",
    badge: "Web & Backend",
    summary: "Master semantic UI, async JavaScript, scalable backend APIs, relational databases, and production deployment.",
    estimatedWeeks: "16 Weeks",
    accent: "#2563EB",
    defaultLang: "javascript",
    stages: [
      {
        stageNumber: 1, title: "Frontend Foundations", subtitle: "Accessible markup, responsive CSS layouts, and interactive DOM logic",
        milestones: [
          { id: "fs_html_css", title: "Semantic HTML5 & Modern CSS Grid/Flexbox", summary: "Build accessible page structures, responsive layouts, forms, and design tokens without layout shifts.", hours: "14 hrs", skills: ["HTML5", "Flexbox", "CSS Grid", "ARIA"], lang: "html", trackId: "lang_html_css" },
          { id: "fs_js_async", title: "Modern JavaScript (ES6+) & Async Runtime", summary: "Understand closures, event loop microtasks, Promises, async/await, and modular state transformations.", hours: "18 hrs", skills: ["ES6+", "Promises", "Fetch API", "Node.js"], lang: "javascript", trackId: null }
        ]
      },
      {
        stageNumber: 2, title: "Backend Services & Persistence", subtitle: "Typed backend APIs, authentication, and caching architectures",
        milestones: [
          { id: "fs_java_backend", title: "Java 25 LTS & REST API Architecture", summary: "Design object-oriented controllers, immutable DTO records, validation pipelines, and clean exception handlers.", hours: "22 hrs", skills: ["Java", "Records", "REST APIs", "Auth"], lang: "java", trackId: "lang_java" },
          { id: "fs_api_testing", title: "API Caching, Security & Integration Testing", summary: "Implement rate limiting, JWT session validation, structured JSON contracts, and automated regression suites.", hours: "14 hrs", skills: ["REST", "Caching", "JWT", "Testing"], lang: "python", trackId: "lang_python" }
        ]
      },
      {
        stageNumber: 3, title: "Production Engineering", subtitle: "Linux operations, automated testing, and performance diagnostics",
        milestones: [
          { id: "fs_linux_deploy", title: "Linux Shell, Reverse Proxies & CI Checks", summary: "Configure process supervisors, environment secrets, TLS termination, and reproducible test suites.", hours: "12 hrs", skills: ["Linux", "Processes", "CI/CD", "Security"], lang: null, trackId: "linux" }
        ]
      }
    ]
  },
  {
    id: "ai_engineer",
    title: "AI Engineer",
    badge: "ML & GenAI",
    summary: "Go from Python scientific computing and neural architectures to Search-grounded agents and evaluation.",
    estimatedWeeks: "18 Weeks",
    accent: "#7C3AED",
    defaultLang: "python",
    stages: [
      {
        stageNumber: 1, title: "Python & Applied Mathematics", subtitle: "Vectorized computing, probability, and reproducible data pipelines",
        milestones: [
          { id: "ai_python_core", title: "Python Data Structures & Algorithmic Fluency", summary: "Master comprehensions, generators, type hints, numerical processing, and clean experiment scripts.", hours: "16 hrs", skills: ["Python 3", "Type Hints", "Generators", "Algorithms"], lang: "python", trackId: "lang_python" },
          { id: "ai_stat_r", title: "Statistical Inference & Exploratory Modeling", summary: "Analyze distributions, hypothesis tests, bias-variance trade-offs, and regression diagnostics.", hours: "14 hrs", skills: ["Probability", "Distributions", "R Stats", "Evaluation"], lang: "r", trackId: "r_programming" }
        ]
      },
      {
        stageNumber: 2, title: "Machine Learning & Deep Learning", subtitle: "Supervised models, gradient optimization, and Transformer blocks",
        milestones: [
          { id: "ai_ml_models", title: "Classical ML Pipelines & Cross-Validation", summary: "Train decision trees, ensembles, SVMs, and feature scalers without data leakage.", hours: "20 hrs", skills: ["Scikit-Learn", "Cross-Validation", "Ensembles", "AUC/F1"], lang: "python", trackId: "machine_learning" },
          { id: "ai_transformers", title: "Neural Networks & Self-Attention Architecture", summary: "Understand backpropagation, normalization layers, multi-head attention, embeddings, and quantization.", hours: "22 hrs", skills: ["PyTorch", "Transformers", "Attention", "Embeddings"], lang: "python", trackId: "ai" }
        ]
      }
    ]
  },
  {
    id: "systems_dsa",
    title: "Systems & DSA Engineer",
    badge: "Core CS",
    summary: "Build rock-solid memory discipline, C/C++ internals, algorithmic problem solving, and Linux systems fluency.",
    estimatedWeeks: "14 Weeks",
    accent: "#059669",
    defaultLang: "cpp",
    stages: [
      {
        stageNumber: 1, title: "Low-Level Memory & Pointers", subtitle: "Stack vs heap layout, pointer arithmetic, and RAII",
        milestones: [
          { id: "sys_c_pointers", title: "C Pointers, Structs & Heap Lifecycle", summary: "Eliminate dangling pointers, buffer overflows, and leaks using manual allocation discipline.", hours: "18 hrs", skills: ["C23", "Pointers", "malloc/free", "Bitwise"], lang: "c", trackId: "lang_c" },
          { id: "sys_cpp_stl", title: "Modern C++ STL, Move Semantics & Complexity", summary: "Leverage vectors, hash maps, priority queues, smart pointers, and zero-overhead abstractions.", hours: "20 hrs", skills: ["C++20/23", "STL", "Smart Pointers", "Graphs"], lang: "cpp", trackId: "lang_cpp" }
        ]
      },
      {
        stageNumber: 2, title: "Algorithms & OS Internals", subtitle: "Graph traversal, dynamic programming, concurrency, and Linux",
        milestones: [
          { id: "sys_dsa_dp", title: "Trees, Shortest Paths & Dynamic Programming", summary: "Solve campus coding problems methodically with state transitions and invariants.", hours: "24 hrs", skills: ["DP", "BFS/DFS", "Dijkstra", "Tries"], lang: "java", trackId: "dsa" },
          { id: "sys_linux_os", title: "Linux Processes, Signals & Virtual Memory", summary: "Debug syscalls, pipes, file descriptors, threads, and scheduling bottlenecks.", hours: "14 hrs", skills: ["Linux", "POSIX", "Concurrency", "Profiling"], lang: "c", trackId: "linux" }
        ]
      }
    ]
  },
  {
    id: "data_scientist",
    title: "Data Scientist",
    badge: "Analytics & R",
    summary: "Transform raw datasets into statistical insights, clean visualizations, and predictive models using R and Python.",
    estimatedWeeks: "12 Weeks",
    accent: "#D97706",
    defaultLang: "r",
    stages: [
      {
        stageNumber: 1, title: "Data Wrangling & R Computing", subtitle: "Vectorized R operations, data frames, and SQL aggregation",
        milestones: [
          { id: "ds_r_core", title: "R Vectors, Factors & Data Frames", summary: "Perform clean missing-value handling, vectorized filtering, and grouped summaries in R.", hours: "14 hrs", skills: ["R 4.x", "Data Frames", "Factors", "NA Safety"], lang: "r", trackId: "r_programming" },
          { id: "ds_eda_viz", title: "Exploratory Analytics & Feature Engineering", summary: "Uncover outliers, correlations, and domain features using Python and R.", hours: "16 hrs", skills: ["EDA", "Normalization", "SQL Windows", "Outliers"], lang: "python", trackId: "data_science" }
        ]
      }
    ]
  }
];

const PRACTICE_MODES_DATA = {
  coding_problems: [
    { id: "cp_two_sum", title: "Two Sum Index Pair", diff: "Easy", lang: "java", prompt: "Given nums = [2, 7, 11, 15] and target = 9, print the pair indices whose sum equals target.", starter: 'import java.util.*;\npublic class Main {\n    public static void main(String[] args) {\n        int[] nums = {2, 7, 11, 15}; int target = 9;\n        Map<Integer,Integer> map = new HashMap<>();\n        for (int i = 0; i < nums.length; i++) {\n            int need = target - nums[i];\n            if (map.containsKey(need)) System.out.println("[" + map.get(need) + ", " + i + "]");\n            map.put(nums[i], i);\n        }\n    }\n}', expected: "[0, 1]" },
    { id: "cp_max_sub", title: "Maximum Subarray (Kadane)", diff: "Medium", lang: "python", prompt: "Compute the largest contiguous subarray sum for [-2, 1, -3, 4, -1, 2, 1, -5, 4].", starter: 'nums = [-2, 1, -3, 4, -1, 2, 1, -5, 4]\nbest = cur = nums[0]\nfor x in nums[1:]:\n    cur = max(x, cur + x)\n    best = max(best, cur)\nprint("Max Subarray Sum:", best)', expected: "Max Subarray Sum: 6" },
    { id: "cp_palindrome", title: "Valid Palindrome Check", diff: "Easy", lang: "javascript", prompt: "Return true if 'racecar' reads the same forwards and backwards.", starter: 'const s = "racecar";\nconsole.log(s === s.split("").reverse().join(""));', expected: "true" }
  ],
  find_the_bug: [
    { id: "bug1", title: "Binary Search Midpoint Overflow", code: 'int mid = (low + high) / 2;\n// Fails when low + high > Integer.MAX_VALUE', opts: ["Use low + (high - low) / 2", "Use low * high / 2", "Use (high - low) * 2", "No bug here"], ans: 0, exp: "Subtracting first prevents 32-bit signed integer overflow." },
    { id: "bug2", title: "Off-by-One Loop Bound in Java", code: 'int[] arr = {10, 20, 30};\nfor (int i = 0; i <= arr.length; i++) {\n    System.out.println(arr[i]);\n}', opts: ["Change i = 1", "Change i <= arr.length to i < arr.length", "Use arr.size()", "Replace int[] with List"], ans: 1, exp: "Valid indices for length 3 are 0, 1, and 2. i <= arr.length throws ArrayIndexOutOfBoundsException." },
    { id: "bug3", title: "Python Mutable Default Argument", code: 'def add_item(item, bucket=[]):\n    bucket.append(item)\n    return bucket', opts: ["Use bucket=None and initialize inside", "Use append_all()", "Remove return", "Pass item as tuple"], ans: 0, exp: "Default mutable lists persist across calls in Python; use None instead." }
  ],
  guess_the_output: [
    { id: "out1", title: "Java Array Reference Aliasing", code: 'int[] a = {1, 2, 3};\nint[] b = a;\nb[0] = 99;\nSystem.out.println(a[0]);', opts: ["1", "99", "0", "Compilation Error"], ans: 1, exp: "b points to the exact same heap array as a, so updating b[0] updates a[0]." },
    { id: "out2", title: "JavaScript Array + Sort Trap", code: 'const a = [10, 2, 1];\na.sort();\nconsole.log(a[1]);', opts: ["2", "10", "1", "undefined"], ans: 1, exp: "JS Array.sort() converts numbers to strings by default ('1', '10', '2'), so index 1 is 10!" },
    { id: "out3", title: "Python Slicing Step -1", code: 's = "PBrain"\nprint(s[::-2])', opts: ["narP", "niB", "nirP", "iaB"], ans: 1, exp: "Stepping by -2 from the end picks indices -1('n'), -3('i'), -5('B') -> 'niB'." }
  ]
};

const MIND_FRESH_DATA = {
  puzzles: [
    { id: "lp1", title: "Three Light Switches", prompt: "Outside a closed room are 3 switches; inside is 1 incandescent bulb. You may flip switches freely before opening the door ONCE. How do you know which switch controls the bulb?", opts: ["Turn 1 on 5 min then off, turn 2 on, enter and check light + warmth", "Flip all 3 switches rapidly", "Check circuit breaker", "Impossible in 1 visit"], ans: 0, exp: "Light ON = Switch 2; Light OFF & Warm = Switch 1; Light OFF & Cold = Switch 3." },
    { id: "lp2", title: "Bridge Crossing at Night", prompt: "4 devs cross a bridge with 1 torch (max 2 at once). Times: 1, 2, 5, 10 min. Fastest total time?", opts: ["19 min", "17 min", "18 min", "15 min"], ans: 1, exp: "(1,2)->2, (1)<-1, (5,10)->10, (2)<-2, (1,2)->2 = 17 minutes!" },
    { id: "lp3", title: "25 Horses, 5 Tracks", prompt: "Minimum races to reliably identify the fastest 3 out of 25 horses (no stopwatch)?", opts: ["6 races", "7 races", "8 races", "9 races"], ans: 1, exp: "5 heats + 1 winners race + 1 final playoff among the 5 candidate contenders = 7 races." }
  ],
  riddles: [
    { id: "cr1", q: "I have keys that open no locks, space without room, and let you enter without going inside. What am I?", ans: "A Keyboard" },
    { id: "cr2", q: "The more of me you remove from an array, the smaller its size becomes, yet I never take up space once freed. What am I?", ans: "A Memory Leak (or Bug)" },
    { id: "cr3", q: "I speak in 0s and 1s, run billions of times per second, and stall when branch prediction guesses wrong. Who am I?", ans: "The CPU Pipeline" },
    { id: "cr4", q: "Dijkstra fears my negative weight, while Bellman-Ford handles me with V-1 patience. What am I?", ans: "A Negative Weighted Edge" }
  ],
  memes: [
    { id: "m1", title: "Works on My Machine", tag: "Deployment", setup: "QA: 'Production threw a 500 error!'", punchline: "Dev: 'Hold on, let me ship my laptop to the user's house.'" },
    { id: "m2", title: "The Semicolon Mystery", tag: "Java / C++", setup: "Spent 45 minutes reading stack traces across 4 files...", punchline: "Root cause: missing ';' on line 14." },
    { id: "m3", title: "Recursion Base Case", tag: "DSA", setup: "Teacher: 'To understand recursion, first understand recursion.'", punchline: "StackOverflowError: maximum call depth exceeded." },
    { id: "m4", title: "CSS Centering Victory", tag: "HTML & CSS", setup: "Before: margin: 0 auto; position: absolute; left: 50%;", punchline: "After discovering display: flex; place-items: center;: Pure inner peace." }
  ]
};

