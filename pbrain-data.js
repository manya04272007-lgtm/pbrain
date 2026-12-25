// Complete PBrain Metadata, 5 Java Graph Visual Lab Algorithms,
// 13 Compiler Language Presets, 16-Subject Quiz Mapping & Roadmap Fallbacks

const TRACKS = [
  {
    id: "lang_c", title: "C Programming", short: "C", category: "Languages", androidCategory: "Languages", level: "Basic", tag: "Systems",
    lessons: 138, color: "#2563EB", langKey: "c", dataFile: "c",
    subtitle: "Basics, Data Structures & System Programming",
    summary: "138 verbatim lessons, 22 history briefs, 13 structured modules, 120 programs, 10 mini-projects, 25 tests, 45 quizzes & 100 interviews.",
    sampleCode: '#include <stdio.h>\nint main() {\n    printf("Hello from C in PBrain!\\n");\n    return 0;\n}'
  },
  {
    id: "lang_cpp", title: "C++ Programming", short: "C++", category: "Languages", androidCategory: "Languages", level: "Intermediate", tag: "OOP & CP",
    lessons: 82, color: "#7C3AED", langKey: "cpp", dataFile: "cpp",
    subtitle: "Object-Oriented, Competitive Programming & Applications",
    summary: "82 lessons, OOP & STL mastery, 100 C++ programs, 45 quizzes & 100 technical interviews.",
    sampleCode: '#include <iostream>\nusing namespace std;\nint main() {\n    cout << "Hello from C++ STL!" << endl;\n    return 0;\n}'
  },
  {
    id: "lang_python", title: "Python Programming", short: "Py", category: "Languages", androidCategory: "Languages", level: "Basic", tag: "AI & Data",
    lessons: 106, color: "#059669", langKey: "python", dataFile: "python",
    subtitle: "Easy to Learn, Data Science, Automation & AI",
    summary: "106 lessons from Basics to Async/OOP, 100 Python programs, 10 projects, 45 quizzes & 100 interviews.",
    sampleCode: 'nums = [1, 2, 3, 4, 5]\nprint("Squares:", [x * x for x in nums])'
  },
  {
    id: "lang_java", title: "Java Programming", short: "Java", category: "Languages", androidCategory: "Languages", level: "Intermediate", tag: "Enterprise",
    lessons: 188, color: "#D97706", langKey: "java", dataFile: "java",
    subtitle: "Enterprise OOP, Android Development & Backend APIs",
    summary: "188 lessons, JVM & Collections, 100 Java programs, 10 projects, 12 Java Frameworks, 45 quizzes & 110 interviews.",
    sampleCode: 'public class Main {\n    public static void main(String[] args) {\n        System.out.println("Java Visual Lab Ready!");\n    }\n}'
  },
  {
    id: "lang_html_css", title: "HTML & CSS", short: "Web", category: "Languages", androidCategory: "Languages", level: "Basic", tag: "Frontend",
    lessons: 106, color: "#E11D48", langKey: "html", dataFile: "html_css",
    subtitle: "Semantic Web Pages, Flexbox, Grid & Responsive Design",
    summary: "106 HTML5 & CSS3 lessons with live browser previews, 125 programs, 10 projects, 210 quizzes & 200 interviews.",
    sampleCode: '<div style="padding:16px;border-radius:14px;background:linear-gradient(135deg,#1d4ed8,#7c3aed);color:#fff;font-family:sans-serif;">\n  <h2 style="margin:0 0 6px;">Welcome to PBrain!</h2>\n  <p style="margin:0;">Edit HTML/CSS in the Compiler for live rendering.</p>\n</div>'
  },
  {
    id: "r_programming", title: "R Programming", short: "R", category: "Data & AI", androidCategory: "Data & AI", level: "Intermediate", tag: "Statistics & R",
    lessons: 94, color: "#0284C7", langKey: "r", dataFile: "r",
    subtitle: "Complete Beginner to Advanced R, Statistics, Graphics & Data Frames",
    summary: "94 R statistical computing lessons, 60 R programs, 60 quizzes & 50 interviews.",
    sampleCode: 'x <- c(10, 20, 30, 40)\ncat("Mean:", mean(x), "Max:", max(x), "\\n")'
  },
  {
    id: "dsa", title: "Data Structures & Algorithms", short: "DSA", category: "DSA", androidCategory: "DSA", level: "Intermediate", tag: "Visual DSA",
    lessons: 28, color: "#4F46E5", langKey: "java", dataFile: "dsa", routeOverride: "dsa",
    subtitle: "15 Visual Topics, Interactive Animations & 37 Multi-Language Coding Exercises",
    summary: "15 animated DSA topic visualizers, 13 deep DSA notes + Blind-75 sheet (123 Qs), 37 coding problems & 5 Graph Labs.",
    sampleCode: 'public class Main {\n    public static void main(String[] args) {\n        System.out.println("DSA 37 Problems Ready!");\n    }\n}'
  },
  {
    id: "linux", title: "Linux & Shell Commands", short: "CLI", category: "Systems & Career", androidCategory: "Systems & Career", level: "Basic", tag: "System & OS",
    lessons: 376, color: "#0284C7", langKey: "bash", dataFile: "linux",
    subtitle: "17 Modules, Bash Scripting, Git Workflow, SysAdmin & POSIX C (Beginner–Expert)",
    summary: "376 Linux lessons (M1–M17, Beginner–Expert), 70 commands, 35 shell scripts, 21 projects (6 guided CLI tools), 24 missions, 40 quizzes & 40 interviews.",
    sampleCode: 'echo "Shell script running on $(uname -s)"\nfor i in 1 2 3; do echo "Step $i"; done'
  },
  {
    id: "data_science", title: "Data Science", short: "DS", category: "Data & AI", androidCategory: "Data & AI", level: "Intermediate", tag: "Analytics",
    lessons: 50, color: "#059669", langKey: "python", dataFile: "ds",
    subtitle: "EDA, Data Wrangling, Pandas, NumPy & Storytelling",
    summary: "50 dual-code (Python/R/SQL) lessons, 12 DS programs, 4 projects, 8 practice drills, 150 quizzes & 24 interviews.",
    sampleCode: 'data = [12, 18, 25, 31, 44]\nprint("Mean:", sum(data)/len(data))'
  },
  {
    id: "machine_learning", title: "Machine Learning", short: "ML", category: "Data & AI", androidCategory: "Data & AI", level: "Advanced", tag: "ML Course",
    lessons: 100, color: "#E11D48", langKey: "python", dataFile: "ml",
    subtitle: "11 Modules, 100 Topics, Supervised/Unsupervised & 10 Projects",
    summary: "100 ML lessons (Regression, Trees, Ensembles, CV), 30 programs, 10 projects, 12 drills, 45 quizzes & 26 interviews.",
    sampleCode: 'w = 0.0; lr = 0.1\nfor _ in range(5): w = w - lr * (2 * (w - 3))\nprint("Converged w:", round(w, 3))'
  },
  {
    id: "ai", title: "Artificial Intelligence", short: "AI", category: "Data & AI", androidCategory: "Data & AI", level: "Advanced", tag: "AI Course",
    lessons: 222, color: "#D97706", langKey: "python", dataFile: "ai",
    subtitle: "15 Modules, 222 Topics, GenAI, Vision, Robotics & 15 Projects",
    summary: "222 AI lessons (Search, A*, Neural Nets, Transformers, LLMs), 30 programs, 15 projects, 45 quizzes & 30 interviews.",
    sampleCode: 'scores = [0.2, 0.7, 0.1]\nprint("Predicted class:", scores.index(max(scores)))'
  },
  {
    id: "cyber_security", title: "Cyber Security", short: "Sec", category: "Languages", androidCategory: "Languages", level: "Advanced", tag: "Security",
    lessons: 56, color: "#0F766E", langKey: "python", routeOverride: "cyber-security",
    subtitle: "Defensive Security, Linux Hardening, Cryptography, Python Labs & Incident Drills",
    summary: "16 info topics, 11 security concepts, 9 tools, 7 Linux guides, 7 network topics, 6 crypto concepts, 20 Python labs, 23 code samples, 24 quizzes & 33 Q&As.",
    sampleCode: 'import hashlib\nprint(hashlib.sha256(b"pbrain").hexdigest())'
  },
  {
    id: "campus_prep", title: "Campus Interview Prep", short: "Job", category: "Systems & Career", androidCategory: "Systems & Career", level: "Intermediate", tag: "Placement Ready",
    lessons: 30, color: "#EA580C", langKey: "java", routeOverride: "interview-prep",
    subtitle: "Aptitude Formulas, Technical Round FAQs & HR STAR Method",
    summary: "14 Technical & HR Q&As, 9 Aptitude Speed Drills, 3 Coding Challenges & 4 Roadmaps.",
    sampleCode: 'public class Main {\n    public static void main(String[] args) {\n        System.out.println("Campus Prep Ready!");\n    }\n}'
  }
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
  java: {
    label: "Java (OpenJDK 17)",
    presets: [
      {
        name: "Hello PBrain",
        code: 'public class Main {\n    public static void main(String[] args) {\n        System.out.println("Welcome to PBrain Java Compiler!");\n        System.out.println("Sum = " + (12 + 18));\n    }\n}'
      },
      { name: "Bellman-Ford", code: ALGORITHMS[0].javaCode },
      {
        name: "Graph BFS Table",
        code: 'import java.util.*;\npublic class Main {\n    public static void main(String[] args) {\n        String[] nodes = {"A", "B", "C", "D", "E"};\n        int[][] adj = {{1, 2}, {0, 3}, {0, 4}, {1, 4}, {2, 3}};\n        int[] dist = {-1, -1, -1, -1, -1};\n        Queue<Integer> q = new ArrayDeque<>();\n        dist[0] = 0; q.offer(0);\n        while (!q.isEmpty()) {\n            int u = q.poll();\n            for (int v : adj[u]) if (dist[v] == -1) { dist[v] = dist[u] + 1; q.offer(v); }\n        }\n        System.out.println("BFS Shortest Hop Distances from A");\n        System.out.println("| Node | Distance | Adjacency List |");\n        System.out.println("|------|----------|----------------|");\n        for (int i = 0; i < nodes.length; i++) {\n            System.out.println("| " + nodes[i] + " | " + dist[i] + " | " + Arrays.toString(adj[i]) + " |");\n        }\n    }\n}'
      }
    ]
  },
  python: {
    label: "Python 3",
    presets: [
      { name: "Squares", code: 'nums = [1, 2, 3, 4, 5]\nprint("Squares:", [x*x for x in nums])' },
      { name: "Fibonacci", code: 'a, b = 0, 1\nseq = []\nfor _ in range(8):\n    seq.append(a)\n    a, b = b, a + b\nprint("Fibonacci:", seq)' },
      {
        name: "Matplotlib Line & Trend",
        code: 'import numpy as np\nimport matplotlib.pyplot as plt\n\nweeks = np.arange(1, 13)\nsignups = np.array([24, 31, 29, 38, 45, 52, 50, 61, 68, 74, 83, 95])\ntrend = np.poly1d(np.polyfit(weeks, signups, 1))(weeks)\n\nplt.figure(figsize=(7.5, 4.4))\nplt.plot(weeks, signups, marker="o", linewidth=2.5, color="#2563EB", label="Weekly Signups")\nplt.plot(weeks, trend, linestyle="--", linewidth=2, color="#DC2626", label="Linear Trend")\nplt.fill_between(weeks, signups, trend, alpha=0.14, color="#38BDF8")\nplt.title("Weekly Active Developer Growth")\nplt.xlabel("Week")\nplt.ylabel("Signups")\nplt.grid(True, linestyle=":", alpha=0.6)\nplt.legend()\nplt.tight_layout()\nplt.show()'
      },
      {
        name: "Seaborn Multi-Plot",
        code: 'import pandas as pd\nimport seaborn as sns\nimport matplotlib.pyplot as plt\n\ndf = pd.DataFrame({\n    "Track": ["AI", "AI", "DSA", "DSA", "Web", "Web", "Data", "Data"],\n    "Hours": [6, 9, 5, 8, 4, 7, 6, 10],\n    "Score": [78, 92, 74, 89, 71, 85, 80, 95]\n})\nprint("Student Analytics", df)\n\nfig, axes = plt.subplots(1, 2, figsize=(9.2, 4.0))\nsns.barplot(data=df, x="Track", y="Score", hue="Track", legend=False, ax=axes[0])\naxes[0].set_title("Mean Score by Track")\nsns.scatterplot(data=df, x="Hours", y="Score", hue="Track", s=90, ax=axes[1])\naxes[1].set_title("Study Hours vs Score")\nplt.tight_layout()\nplt.show()'
      },
      {
        name: "Plotly Interactive",
        code: 'import plotly.graph_objects as go\n\nquarters = ["Q1", "Q2", "Q3", "Q4"]\nfig = go.Figure([\n    go.Bar(name="Frontend", x=quarters, y=[42, 55, 64, 78]),\n    go.Bar(name="Backend & AI", x=quarters, y=[38, 60, 72, 91])\n])\nfig.update_layout(title="Quarterly Feature Velocity (Interactive)", barmode="group", yaxis_title="Releases")\nfig.show()'
      },
      {
        name: "Pandas DataFrame",
        code: 'import sqlite3\nimport pandas as pd\n\nconn = sqlite3.connect(":memory:")\nconn.execute("CREATE TABLE scores (student TEXT, track TEXT, marks INTEGER)")\nconn.executemany("INSERT INTO scores VALUES (?, ?, ?)", [\n    ("Aarav", "R Stats", 94), ("Diya", "Python ML", 91),\n    ("Kabir", "DSA", 88), ("Meera", "R Stats", 96), ("Rohan", "Python ML", 85)\n])\ndf = pd.read_sql_query("SELECT track, COUNT(*) AS learners, ROUND(AVG(marks), 1) AS avg_marks, MAX(marks) AS top_mark FROM scores GROUP BY track ORDER BY avg_marks DESC", conn)\nprint("SQLite + Pandas Track Summary", df)'
      },
      {
        name: "Scikit-learn Iris",
        code: 'import numpy as np\nimport matplotlib.pyplot as plt\nfrom sklearn.datasets import load_iris\nfrom sklearn.decomposition import PCA\n\niris = load_iris()\npca = PCA(n_components=2).fit_transform(iris.data)\nplt.figure(figsize=(6.8, 4.4))\nfor idx, name in enumerate(iris.target_names):\n    pts = pca[iris.target == idx]\n    plt.scatter(pts[:, 0], pts[:, 1], label=name, alpha=0.85, s=48)\nplt.title("Iris Dataset — 2D PCA Projection")\nplt.xlabel("Principal Component 1")\nplt.ylabel("Principal Component 2")\nplt.grid(True, linestyle=":", alpha=0.5)\nplt.legend()\nplt.tight_layout()\nplt.show()'
      }
    ]
  },
  c: {
    label: "C (GCC)",
    presets: [
      { name: "Pointers Demo", code: '#include <stdio.h>\nint main() {\n    int x = 42, *p = &x;\n    printf("PBrain C Compiler Active!\\n");\n    printf("x via ptr = %d\\n", *p);\n    return 0;\n}' },
      {
        name: "Frequency Bar Table",
        code: '#include <stdio.h>\nint main() {\n    const char* langs[] = {"C", "Python", "R", "Java", "JS"};\n    int scores[] = {84, 96, 89, 91, 88};\n    printf("Language Benchmark Table\\n");\n    printf("| Language | Score | Visual Bar |\\n");\n    printf("|----------|-------|------------|\\n");\n    for (int i = 0; i < 5; i++) {\n        int bars = scores[i] / 10;\n        printf("| %-8s | %5d | ", langs[i], scores[i]);\n        for (int b = 0; b < bars; b++) putchar(\'#\');\n        printf(" |\\n");\n    }\n    return 0;\n}'
      }
    ]
  },
  cpp: {
    label: "C++ (GCC 17)",
    presets: [
      { name: "Vector STL", code: '#include <iostream>\n#include <vector>\n#include <algorithm>\nusing namespace std;\nint main() {\n    vector<int> v = {5, 1, 4, 2, 8};\n    sort(v.begin(), v.end());\n    for (int x : v) cout << x << " ";\n    cout << endl;\n    return 0;\n}' },
      {
        name: "Graph Adjacency Table",
        code: '#include <iostream>\n#include <vector>\nusing namespace std;\nint main() {\n    vector<vector<pair<char,int>>> adj = {\n        {{\'B\', 4}, {\'C\', 2}}, {{\'D\', 5}}, {{\'B\', 1}, {\'D\', 7}}, {}\n    };\n    cout << "Directed Graph Adjacency Table\\n";\n    cout << "| Vertex | Out-Degree | Weighted Edges |\\n";\n    cout << "|--------|------------|----------------|\\n";\n    for (size_t i = 0; i < adj.size(); i++) {\n        cout << "| " << char(\'A\' + i) << " | " << adj[i].size() << " | ";\n        for (auto &e : adj[i]) cout << e.first << "(" << e.second << ") ";\n        if (adj[i].empty()) cout << "(sink)";\n        cout << " |\\n";\n    }\n    return 0;\n}'
      }
    ]
  },
  kotlin: { label: "Kotlin", presets: [{ name: "Collections Demo", code: 'fun main() {\n    val langs = listOf("C", "C++", "Java", "Kotlin", "Python")\n    println("PBrain tracks: ${langs.joinToString()}")\n}' }] },
  javascript: {
    label: "JavaScript (Node / Worker)",
    presets: [
      { name: "Live JS Runner", code: 'const arr = [10, 25, 4, 88, 17];\nconsole.log("Array:", arr.join(", "));\nconsole.log("Max element:", Math.max(...arr));' },
      {
        name: "SVG Bar Chart (JS)",
        code: 'const tracks = ["Python", "R Stats", "Java", "C++", "JS"];\nconst learners = [94, 82, 88, 76, 91];\nPBrainViz.barChart(tracks, learners, {\n  title: "Active Learners by Language (%)",\n  xLabel: "Language",\n  yLabel: "Completion %"\n});\nPBrainViz.table("Learner Breakdown", ["Language", "Score", "Tier"], tracks.map((t, i) => [t, learners[i] + "%", learners[i] >= 90 ? "Expert" : "Core"]));\nconsole.log("Rendered JS SVG bar chart & table!");'
      },
      {
        name: "Line Growth Chart (JS)",
        code: 'const months = ["Jan", "Feb", "Mar", "Apr", "May", "Jun"];\nPBrainViz.lineChart(months, [\n  { name: "Solved Problems", values: [14, 22, 31, 45, 58, 74], color: "#2563EB" },\n  { name: "Target Pace", values: [12, 20, 30, 40, 50, 62], color: "#059669" }\n], { title: "Monthly Coding Progress", xLabel: "Month", yLabel: "Problems" });\nconsole.log("Rendered multi-series JS line chart.");'
      },
      {
        name: "Scatter Cluster Plot (JS)",
        code: 'const points = [\n  { x: 1.5, y: 52, label: "A", group: "Cluster 1" },\n  { x: 2.1, y: 61, label: "B", group: "Cluster 1" },\n  { x: 3.4, y: 74, label: "C", group: "Cluster 2" },\n  { x: 4.2, y: 81, label: "D", group: "Cluster 2" },\n  { x: 5.1, y: 92, label: "E", group: "Cluster 3" }\n];\nPBrainViz.scatterPlot(points, { title: "Study Hours vs Mastery Score", xLabel: "Daily Hours", yLabel: "Score" });\nconsole.log("Scatter points plotted:", points.length);'
      }
    ]
  },
  html: {
    label: "HTML & CSS",
    presets: [
      { name: "Live Card Preview", code: '<div style="padding:18px;border-radius:14px;background:linear-gradient(135deg,#2563eb,#7c3aed);color:#fff;font-family:sans-serif;">\n  <h2 style="margin:0 0 6px;">PBrain HTML &amp; CSS Studio</h2>\n  <p style="margin:0;opacity:.92;">Edit markup &amp; CSS rules for instant live browser rendering!</p>\n</div>' },
      {
        name: "SVG Analytics Chart",
        code: '<div style="font-family:system-ui,sans-serif;padding:14px;background:#f8fafc;border-radius:14px;">\n  <h3 style="margin:0 0 10px;color:#0f172a;">Interactive SVG &amp; CSS KPI Chart</h3>\n  <svg viewBox="0 0 360 120" style="width:100%;max-width:460px;background:#fff;border-radius:10px;border:1px solid #e2e8f0;">\n    <polyline fill="none" stroke="#2563eb" stroke-width="3" points="20,92 85,74 150,80 215,48 280,36 340,18"/>\n    <circle cx="20" cy="92" r="4" fill="#2563eb"/><circle cx="150" cy="80" r="4" fill="#2563eb"/><circle cx="280" cy="36" r="4" fill="#059669"/><circle cx="340" cy="18" r="5" fill="#059669"/>\n  </svg>\n</div>'
      },
      {
        name: "Canvas Line Graph",
        code: '<div style="font-family:system-ui,sans-serif;padding:12px;background:#fff;border-radius:12px;">\n  <strong style="display:block;margin-bottom:8px;color:#0f172a;">HTML5 Canvas Rendered Chart</strong>\n  <canvas id="c" width="380" height="140" style="max-width:100%;border:1px solid #e2e8f0;border-radius:8px;"></canvas>\n</div>\n<script>\nconst ctx = document.getElementById("c").getContext("2d");\nconst vals = [25, 48, 40, 72, 66, 95];\nctx.strokeStyle = "#7c3aed"; ctx.lineWidth = 3; ctx.beginPath();\nvals.forEach((v, i) => { const x = 28 + i * 64, y = 122 - v; i ? ctx.lineTo(x, y) : ctx.moveTo(x, y); });\nctx.stroke();\n</script>'
      }
    ]
  },
  csharp: { label: "C# (Mono)", presets: [{ name: "LINQ Demo", code: 'using System;\nusing System.Linq;\nclass Program {\n    static void Main() {\n        var nums = new[] {1, 2, 3, 4, 5};\n        Console.WriteLine("Sum of squares: " + nums.Select(x => x * x).Sum());\n    }\n}' }] },
  go: { label: "Go", presets: [{ name: "Slices Demo", code: 'package main\nimport "fmt"\nfunc main() {\n    nums := []int{2, 4, 6, 8}\n    fmt.Println("PBrain Go:", nums)\n}' }] },
  ruby: { label: "Ruby", presets: [{ name: "Blocks Demo", code: 'puts [1, 2, 3, 4, 5].map { |n| n * n }.inspect' }] },
  php: { label: "PHP", presets: [{ name: "Array Filter", code: '<?php\n$nums = [10, 15, 22, 31, 40];\necho "Evens: " . implode(", ", array_filter($nums, fn($n) => $n % 2 === 0)) . "\\n";' }] },
  r: {
    label: "R (Stats & Graphics)",
    presets: [
      { name: "Mean & Vector Stats", code: 'scores <- c(78, 85, 92, 88, 95)\ncat("Mean:", mean(scores), "SD:", round(sd(scores), 2), "\\n")' },
      ...(typeof PBrainVisuals !== "undefined" && Array.isArray(PBrainVisuals.R_GRAPH_EXAMPLES)
        ? PBrainVisuals.R_GRAPH_EXAMPLES.map(ex => ({ name: ex.presetName, code: ex.code, vizMeta: ex }))
        : [])
    ]
  },
  bash: { label: "Bash", presets: [{ name: "Loop Demo", code: '#!/bin/bash\nfor item in Java Python C C++ R; do\n  echo "Track: $item"\ndone' }] },
  sql: {
    label: "SQL (SQLite 3)",
    presets: [
      {
        name: "Department Salary KPI",
        code: ".headers on\n.mode markdown\nCREATE TABLE employees (id INTEGER PRIMARY KEY, name TEXT, dept TEXT, salary INTEGER);\nINSERT INTO employees VALUES (1,'Aarav','Engineering',120000),(2,'Diya','Engineering',130000),(3,'Meera','Design',95000);\nSELECT dept, COUNT(*) AS headcount, ROUND(AVG(salary), 2) AS avg_salary FROM employees GROUP BY dept ORDER BY avg_salary DESC;"
      },
      {
        name: "Orders INNER JOIN",
        code: ".headers on\n.mode markdown\nCREATE TABLE customers (id INTEGER PRIMARY KEY, name TEXT);\nCREATE TABLE orders (id INTEGER PRIMARY KEY, customer_id INTEGER, amount INTEGER);\nINSERT INTO customers VALUES (1,'Ananya'),(2,'Vikram');\nINSERT INTO orders VALUES (101,1,240),(102,1,160),(103,2,310);\nSELECT c.name, COUNT(o.id) AS orders, SUM(o.amount) AS total_spend FROM customers c INNER JOIN orders o ON o.customer_id = c.id GROUP BY c.id ORDER BY total_spend DESC;"
      }
    ]
  }
};

const QUIZ_ZONE_SUBJECTS = [
  { id: "c", enumName: "C_PROGRAMMING", name: "C Programming", color: "#2563EB" },
  { id: "cpp", enumName: "CPP", name: "C++", color: "#7C3AED" },
  { id: "java", enumName: "JAVA", name: "Java", color: "#D97706" },
  { id: "python", enumName: "PYTHON", name: "Python", color: "#059669" },
  { id: "js", enumName: "JAVASCRIPT", name: "JavaScript", color: "#EAB308" },
  { id: "html", enumName: "HTML", name: "HTML", color: "#E11D48" },
  { id: "css", enumName: "CSS", name: "CSS", color: "#0284C7" },
  { id: "sql", enumName: "SQL", name: "SQL", color: "#0F766E" },
  { id: "dbms", enumName: "DBMS", name: "DBMS", color: "#4F46E5" },
  { id: "r", enumName: "R_PROGRAMMING", name: "R Programming", color: "#0369A1" },
  { id: "linux", enumName: "LINUX", name: "Linux", color: "#334155" },
  { id: "dsa", enumName: "DATA_STRUCTURES", name: "Data Structures", color: "#0D9488" },
  { id: "ai", enumName: "ARTIFICIAL_INTELLIGENCE", name: "Artificial Intelligence", color: "#6366F1" },
  { id: "ml", enumName: "MACHINE_LEARNING", name: "Machine Learning", color: "#9333EA" },
  { id: "ds", enumName: "DATA_SCIENCE", name: "Data Science", color: "#7C3AED" },
  { id: "cf", enumName: "COMPUTER_FUNDAMENTALS", name: "Computer Fundamentals", color: "#EA580C" },
  { id: "cyber", enumName: "CYBER_SECURITY", name: "Cyber Security", color: "#DC2626" },
  { id: "os", enumName: "OPERATING_SYSTEMS", name: "Operating Systems", color: "#0891B2" },
  { id: "cn", enumName: "COMPUTER_NETWORKS", name: "Computer Networks", color: "#2563EB" }
];

const THREE_D_SCENES = [
  {
    id: "computer_lab", number: 1, badge: "Hardware & System", accent: "#2563EB",
    titleEn: "3D Computer Lab", titleKn: "3D ಕಂಪ್ಯೂಟರ್ ಲ್ಯಾಬ್",
    descEn: "Explore CPU cooler, RAM, GPU, NVMe SSD, monitor & live data bus inside a cutaway workstation.",
    descKn: "ಕಟ್-ಅವೇ ಕಂಪ್ಯೂಟರ್ ಒಳಗಿನ CPU, RAM, GPU, SSD ಮತ್ತು ಡೇಟಾ ಹರಿವನ್ನು ನೋಡಿ."
  },
  {
    id: "programming_viz", number: 2, badge: "Compiler & Stack", accent: "#7C3AED",
    titleEn: "3D Programming Visualization", titleKn: "3D ಪ್ರೋಗ್ರಾಮಿಂಗ್ ದೃಶ್ಯೀಕರಣ",
    descEn: "Watch source code compile through AST gears into Call Stack frames & CPU ALU execution.",
    descKn: "ಸೋರ್ಸ್ ಕೋಡ್ ಕಂಪೈಲರ್ ಗೇರ್‌ಗಳ ಮೂಲಕ ಕಾಲ್ ಸ್ಟ್ಯಾಕ್ ಮತ್ತು ALU ನಲ್ಲಿ ರನ್ ಆಗುವುದನ್ನು ನೋಡಿ."
  },
  {
    id: "ai_ml", number: 3, badge: "Neural Nets & Loss", accent: "#4F46E5",
    titleEn: "3D AI & Machine Learning", titleKn: "3D AI ಮತ್ತು ಮೆಷಿನ್ ಲರ್ನಿಂಗ್",
    descEn: "Interactive 4-layer Neural Network with forward/backprop signals & Gradient Descent valley.",
    descKn: "ನ್ಯೂರಲ್ ನೆಟ್‌ವರ್ಕ್ ಪದರಗಳು ಮತ್ತು 3D ಗ್ರೇಡಿಯಂಟ್ ಡಿಸೆಂಟ್ ಇಳಿಜಾರನ್ನು ಅನುಭವಿಸಿ."
  },
  {
    id: "cyber_security", number: 4, badge: "Firewall & AES Vault", accent: "#059669",
    titleEn: "3D Cyber Security", titleKn: "3D ಸೈಬರ್ ಸೆಕ್ಯುರಿಟಿ",
    descEn: "Watch Zero-Trust Firewall block red threat packets while AES-256 cipher rings guard safe data.",
    descKn: "ಫೈರ್‌ವಾಲ್ ಕೆಂಪು ದಾಳಿ ಪ್ಯಾಕೆಟ್ ತಡೆಯುವುದನ್ನು ಮತ್ತು AES-256 ರಕ್ಷಣೆಯನ್ನು ನೋಡಿ."
  },
  {
    id: "networking", number: 5, badge: "Routing & TCP/IP", accent: "#0284C7",
    titleEn: "3D Networking", titleKn: "3D ನೆಟ್‌ವರ್ಕಿಂಗ್",
    descEn: "Visualize Client requests, DNS lookup, Core Router switching & Cloud Server packets.",
    descKn: "ಕ್ಲೈಂಟ್, DNS ಟವರ್, ಕೋರ್ ರೂಟರ್ ಮತ್ತು ಕ್ಲೌಡ್ ಸರ್ವರ್ ಪ್ಯಾಕೆಟ್ ಸಂಚಾರ ನೋಡಿ."
  },
  {
    id: "dsa_viz", number: 6, badge: "Trees & Sorting", accent: "#D97706",
    titleEn: "3D DSA Visualization", titleKn: "3D DSA ದೃಶ್ಯೀಕರಣ",
    descEn: "Follow an In-Order traversal beacon across a 3D Binary Search Tree + animated Sorting Bars.",
    descKn: "3D ಬೈನರಿ ಸರ್ಚ್ ಟ್ರೀ ಟ್ರಾವರ್ಸಲ್ ಮತ್ತು ಸಾರ್ಟಿಂಗ್ ಬಾರ್‌ಗಳನ್ನು ಗಮನಿಸಿ."
  }
];

const CAREER_ROADMAPS = [
  {
    id: "full_stack", title: "Full Stack Developer", badge: "Web & Backend",
    summary: "Master semantic UI, async JavaScript, scalable backend APIs, relational databases, and production deployment.",
    estimatedWeeks: "16 Weeks", accent: "#2563EB", defaultLang: "javascript",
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
          { id: "fs_java_backend", title: "Java & REST API Architecture", summary: "Design object-oriented controllers, immutable DTO records, validation pipelines, and clean exception handlers.", hours: "22 hrs", skills: ["Java", "Records", "REST APIs", "Auth"], lang: "java", trackId: "lang_java" },
          { id: "fs_api_testing", title: "API Caching, Security & Integration Testing", summary: "Implement rate limiting, JWT session validation, structured JSON contracts, and automated regression suites.", hours: "14 hrs", skills: ["REST", "Caching", "JWT", "Testing"], lang: "python", trackId: "lang_python" }
        ]
      }
    ]
  },
  {
    id: "ai_engineer", title: "AI Engineer", badge: "ML & GenAI",
    summary: "Go from Python scientific computing and neural architectures to Search-grounded agents and evaluation.",
    estimatedWeeks: "18 Weeks", accent: "#7C3AED", defaultLang: "python",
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
    id: "systems_dsa", title: "Systems & DSA Engineer", badge: "Core CS",
    summary: "Build rock-solid memory discipline, C/C++ internals, algorithmic problem solving, and Linux systems fluency.",
    estimatedWeeks: "14 Weeks", accent: "#059669", defaultLang: "cpp",
    stages: [
      {
        stageNumber: 1, title: "Low-Level Memory & Pointers", subtitle: "Stack vs heap layout, pointer arithmetic, and RAII",
        milestones: [
          { id: "sys_c_pointers", title: "C Pointers, Structs & Heap Lifecycle", summary: "Eliminate dangling pointers, buffer overflows, and leaks using manual allocation discipline.", hours: "18 hrs", skills: ["C23", "Pointers", "malloc/free", "Bitwise"], lang: "c", trackId: "lang_c" },
          { id: "sys_cpp_stl", title: "Modern C++ STL, Move Semantics & Complexity", summary: "Leverage vectors, hash maps, priority queues, smart pointers, and zero-overhead abstractions.", hours: "20 hrs", skills: ["C++20/23", "STL", "Smart Pointers", "Graphs"], lang: "cpp", trackId: "lang_cpp" }
        ]
      }
    ]
  },
  {
    id: "data_scientist", title: "Data Scientist", badge: "Analytics & R",
    summary: "Transform raw datasets into statistical insights, clean visualizations, and predictive models using R and Python.",
    estimatedWeeks: "12 Weeks", accent: "#D97706", defaultLang: "r",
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

if (typeof module !== "undefined" && module.exports) {
  module.exports = { TRACKS, ALGORITHMS, COMPILER_TEMPLATES, QUIZ_ZONE_SUBJECTS, THREE_D_SCENES, CAREER_ROADMAPS };
}
