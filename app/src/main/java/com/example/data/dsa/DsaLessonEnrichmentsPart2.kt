package com.example.data.dsa

import com.example.model.CompilerLanguage
import com.example.model.DsaComplexityRow
import com.example.model.DsaDryRunRow
import com.example.model.DsaExerciseItem
import com.example.model.DsaLessonEnrichment
import com.example.model.DsaQaItem
import com.example.model.DsaTerm
import com.example.model.DsaTopicId

object DsaLessonEnrichmentsPart2 {
  val items: Map<DsaTopicId, DsaLessonEnrichment> = mapOf(
    DsaTopicId.TREES to DsaLessonEnrichment(
      topicId = DsaTopicId.TREES,
      learningObjectives = listOf(
        "Distinguish roots, parents, children, siblings, leaves, depth, and height in a tree.",
        "Trace Preorder, Inorder, Postorder (DFS), and Level-Order (BFS) traversals accurately.",
        "Write recursive tree functions using clean base cases and subtree combination.",
        "Analyze why skewed trees hurt performance compared to balanced trees."
      ),
      detailedExplanation = "Unlike arrays or linked lists that store items in a straight line, a Tree stores data in a branching hierarchy. One node at the top is the root, and edges connect each parent node downward to zero or more children with no cycles allowed. Because every child node is itself the root of a smaller subtree, recursion feels completely natural on trees: solve the left subtree, solve the right subtree, and combine both answers at the current node. In a binary tree, every node has at most two children (left and right), which unlocks clean traversals and fast divide-and-conquer queries.",
      whyAndWhenToUse = "Choose a tree whenever your data has natural parent-child nesting—like file directories, HTML/XML DOM trees, compiler syntax trees, or category menus—or when you need faster hierarchical lookups than a linear scan without sacrificing dynamic insertion.",
      terminology = listOf(
        DsaTerm("Root", "The topmost node in a tree; it has no parent."),
        DsaTerm("Leaf Node", "A node with zero children (terminal node)."),
        DsaTerm("Height", "Number of edges on the longest path from a node down to a leaf."),
        DsaTerm("Depth", "Number of edges from the root down to a given node."),
        DsaTerm("Subtree", "A node together with all of its descendants."),
        DsaTerm("Balanced Tree", "A tree whose left and right subtree heights stay close, keeping height O(log N).")
      ),
      stepByStepWorking = listOf(
        "Create nodes holding data and pointers/references to left and right children (initially null).",
        "Link child subtrees under the root node to form a connected hierarchy with no cycles.",
        "To traverse recursively, immediately return when the current node is null (base case).",
        "Choose visit order: Root-Left-Right (Preorder), Left-Root-Right (Inorder), or Left-Right-Root (Postorder).",
        "As recursive calls return, the call stack unwinds in LIFO order back to the root."
      ),
      visualDiagramAscii = """
             [1]  <-- Root (Depth 0, Height 2)
            /   \
          [2]   [3]  <-- Depth 1 (Leaves here)
         /   \
       [4]   [5]     <-- Depth 2 (Leaves)

Traversal Orders for {1 -> (2->(4,5), 3)}:
  Preorder  (Root, L, R): 1 -> 2 -> 4 -> 5 -> 3
  Inorder   (L, Root, R): 4 -> 2 -> 5 -> 1 -> 3
  Postorder (L, R, Root): 4 -> 5 -> 2 -> 3 -> 1
  LevelOrder (BFS Queue): 1 -> 2 -> 3 -> 4 -> 5
      """,
      visualFlowCaption = "Tree hierarchy showing depth, leaves, and how DFS traversals differ by when the current node is visited.",
      lineByLineExplanations = mapOf(
        CompilerLanguage.C to listOf(
          "#include <stdio.h>: Enables printf for printing visited node values.",
          "struct Node { int d; struct Node *l, *r; };: Defines a binary tree node with integer data and left/right pointers.",
          "void inorder(struct Node* n): Declares the recursive inorder traversal accepting a node pointer.",
          "if (!n) return;: Base case stops recursion immediately when reaching a NULL child.",
          "inorder(n->l); printf(\"%d \", n->d); inorder(n->r);: Visits left subtree, prints current node, then visits right subtree.",
          "int main(): Entry point building a small 3-node tree on the stack.",
          "struct Node n2 = ..., n3 = ..., root = {1, &n2, &n3};: Wires leaf nodes 2 and 3 as left and right children of root 1.",
          "inorder(&root); return 0;: Runs traversal (outputs '2 1 3 ') and exits cleanly."
        ),
        CompilerLanguage.CPP to listOf(
          "#include <iostream> & using namespace std;: Imports standard output (cout).",
          "struct Node { ... Node(int x): d(x), l(nullptr), r(nullptr) {} };: Constructor cleanly initializes child pointers to nullptr.",
          "void inorder(Node* n): Stops on nullptr, recurses left, prints n->d, recurses right.",
          "int main(): Allocates nodes 1, 2, 3 on the heap with 'new' and links r->l and r->r.",
          "inorder(r);: Prints the inorder sequence '2 1 3 '."
        ),
        CompilerLanguage.JAVA to listOf(
          "public class Main: Wrapper class required for standalone Java execution.",
          "static class Node { int d; Node l, r; Node(int x) { d = x; } }: Inner binary tree node class; l and r default to null.",
          "static void inorder(Node n): Recursive Left -> Root -> Right traversal method.",
          "if (n == null) return;: Base case preventing NullPointerException at leaf edges.",
          "inorder(n.l); System.out.print(n.d + \" \"); inorder(n.r);: Visits left child, prints value, visits right child.",
          "main(): Constructs root (1) with left (2) and right (3), then calls inorder(r)."
        ),
        CompilerLanguage.PYTHON to listOf(
          "class Node: Defines a lightweight binary tree node class.",
          "def __init__(self, d, l=None, r=None): Sets data and optional left/right children defaulting to None.",
          "def inorder(n): Declares the recursive traversal function.",
          "if n:: Guards against None so leaf children simply return without doing work.",
          "inorder(n.l); print(n.d, end=\" \"); inorder(n.r): Traverses left subtree, prints node data, traverses right subtree.",
          "inorder(Node(1, Node(2), Node(3))): Builds the 3-node tree inline and prints '2 1 3 '."
        )
      ),
      dryRunTitle = "Inorder Traversal on Root(1) with Left(2) and Right(3)",
      dryRunRows = listOf(
        DsaDryRunRow("1", "Call inorder(1)", "n=1, stack=[1]", "Not null; recurse left to inorder(2)."),
        DsaDryRunRow("2", "Call inorder(2)", "n=2, stack=[1,2]", "Not null; recurse left to inorder(NULL)."),
        DsaDryRunRow("3", "Call inorder(NULL)", "n=NULL", "Base case hit; return to node 2."),
        DsaDryRunRow("4", "Print 2", "output=[2]", "Visit node 2, then recurse right (NULL)."),
        DsaDryRunRow("5", "Return to 1, Print 1", "output=[2, 1]", "Left subtree of 1 done; visit node 1."),
        DsaDryRunRow("6", "Call inorder(3)", "output=[2, 1, 3]", "Left NULL, print 3, right NULL. Done!")
      ),
      complexityRows = listOf(
        DsaComplexityRow("Pre / In / Postorder", "O(N)", "O(N)", "O(N)", "O(H)"),
        DsaComplexityRow("Level-Order (BFS)", "O(N)", "O(N)", "O(N)", "O(W)"),
        DsaComplexityRow("Height / Node Count", "O(N)", "O(N)", "O(N)", "O(H)"),
        DsaComplexityRow("Unordered Search", "O(1)", "O(N)", "O(N)", "O(H)")
      ),
      commonMistakes = listOf(
        "Forgetting the null base case (`if (!n) return;`), causing crashes or NullPointerException.",
        "Confusing node height (edges down to deepest leaf) with node depth (edges down from root).",
        "Assuming every binary tree is sorted like a BST—general binary trees require scanning all N nodes to search.",
        "Assuming space complexity is always O(log N): a skewed chain tree uses O(N) recursion stack!"
      ),
      interviewQas = listOf(
        DsaQaItem(
          "What is the difference between a Complete and a Full binary tree?",
          "In a Full binary tree every node has either 0 or 2 children. In a Complete binary tree every level is completely filled except possibly the last, which is filled strictly from left to right (used in Heaps)."
        ),
        DsaQaItem(
          "When would you choose Level-Order (BFS) over DFS traversal?",
          "Use BFS when you need nodes level by level, minimum depth to a leaf, or right-side/top-side views. Use DFS (preorder/inorder/postorder) for subtree calculations, paths, and deleting/serializing trees."
        ),
        DsaQaItem(
          "Why does a tree with N nodes always have exactly N - 1 edges?",
          "Every node except the root has exactly one incoming edge from its parent, giving N - 1 edges total. Adding even one extra edge creates a cycle."
        )
      ),
      practiceExercises = listOf(
        DsaExerciseItem("Count Leaf Nodes", "Write a recursive function that counts how many leaf nodes exist in a binary tree.", "Return 0 for null, 1 if both left and right are null, else sum left + right.", "Easy"),
        DsaExerciseItem("Maximum Depth", "Compute the maximum depth (number of nodes on the longest root-to-leaf path).", "Use 1 + max(maxDepth(root.left), maxDepth(root.right)).", "Easy"),
        DsaExerciseItem("Level Order Traversal", "Return values grouped level by level using a Queue.", "At each while loop step, snapshot queue.size() to process exactly one full level.", "Medium")
      ),
      keyPoints = listOf(
        "N nodes always have N - 1 edges and zero cycles.",
        "DFS traversals take O(N) time and O(H) stack space; H ranges from log N (balanced) to N (skewed).",
        "Preorder visits root first, Inorder visits root middle, Postorder visits root last.",
        "Level-Order BFS uses a Queue and takes O(W) space where W is maximum tree width."
      ),
      lessonSummary = "Trees model hierarchical data recursively. Mastering null base cases and the three DFS visit orders (plus Queue-based BFS) prepares you directly for BSTs, Heaps, Tries, and Graph algorithms."
    ),

    DsaTopicId.BINARY_SEARCH_TREES to DsaLessonEnrichment(
      topicId = DsaTopicId.BINARY_SEARCH_TREES,
      learningObjectives = listOf(
        "Explain the BST invariant (left < node < right) and verify whether a tree is a valid BST.",
        "Trace BST Search, Insertion, and Deletion (0, 1, and 2 children).",
        "Understand why inorder traversal of a valid BST is always sorted ascending.",
        "Explain why self-balancing BSTs (AVL, Red-Black) prevent O(N) degradation."
      ),
      detailedExplanation = "A Binary Search Tree (BST) gives a regular binary tree a strict ordering rule: every key in a node's left subtree must be smaller than the node's key, and every key in its right subtree must be larger. That single rule acts like a dictionary thumb index—at every step you compare once and eliminate an entire subtree from consideration. Even better, walking the tree in Inorder (Left, Root, Right) automatically outputs every key in sorted ascending order. To prevent worst-case chains when sorted keys are inserted, production libraries use self-balancing BSTs such as AVL Trees or Red-Black Trees.",
      whyAndWhenToUse = "Use a BST when you need dynamic data that supports fast search, insert, delete, AND ordered queries (min, max, kth smallest, predecessor, successor, range scan `[L, R]`)—tasks that Hash Tables cannot do efficiently.",
      terminology = listOf(
        DsaTerm("BST Invariant", "For every node, all keys in left subtree < node.key < all keys in right subtree."),
        DsaTerm("Inorder Successor", "The smallest key in a node's right subtree (next larger value in sorted order)."),
        DsaTerm("Skewed BST", "A degenerate chain-like BST caused by inserting keys in sorted order (height = N - 1)."),
        DsaTerm("Self-Balancing BST", "Trees like AVL or Red-Black that perform rotations to keep height O(log N).")
      ),
      stepByStepWorking = listOf(
        "Start a pointer at the root node.",
        "Compare the target key `k` with `node.val`.",
        "If `k == node.val`, target is found! Return immediately.",
        "If `k < node.val`, discard the entire right subtree and move to `node.left`.",
        "If `k > node.val`, discard the entire left subtree and move to `node.right`.",
        "For Insert, attach a new leaf when reaching NULL; for 2-child Delete, copy the inorder successor's key and delete that successor."
      ),
      visualDiagramAscii = """
           [50]              Search(70):
          /    \             Step 1: 70 > 50 -> go Right
       [30]    [70]          Step 2: 70 == 70 -> FOUND!
       /  \    /  \
     [20][40][60][80]        Inorder: 20, 30, 40, 50, 60, 70, 80 (Sorted!)

Warning (Sorted Input 10, 20, 30, 40):
  10 -> 20 -> 30 -> 40  (Skewed! Height = N, degrades to O(N))
      """,
      visualFlowCaption = "Balanced BST halves the search space per comparison, whereas sorted insertions skew it into a linked list.",
      lineByLineExplanations = mapOf(
        CompilerLanguage.C to listOf(
          "#include <stdio.h>: Enables printf for reporting search result.",
          "struct Node { int v; struct Node *l, *r; };: Defines BST node holding key v and child pointers.",
          "int search(struct Node* n, int k): Iterative search returning 1 (found) or 0 (missing) with O(1) space.",
          "while (n): Continues stepping downward until either found or hitting NULL.",
          "if (n->v == k) return 1;: Exact key match stops immediately.",
          "n = (k < n->v) ? n->l : n->r;: Moves left if target is smaller, else moves right.",
          "return 0;: Reached NULL without matching; key is not in the BST.",
          "main(): Creates root 50 with children 20 and 70 and calls search(&root, 70)."
        ),
        CompilerLanguage.CPP to listOf(
          "#include <iostream> & using namespace std;: Imports standard output stream.",
          "struct Node { int v; Node *l=nullptr, *r=nullptr; Node(int x): v(x) {} };: Initializes child pointers safely.",
          "bool search(Node* n, int k): Iterative BST search returning true/false in O(1) extra space.",
          "while (n) { if (n->v == k) return true; n = (k < n->v) ? n->l : n->r; }: Branches strictly left or right.",
          "main(): Builds 50 -> (30, 70) and prints 'Found' for key 70."
        ),
        CompilerLanguage.JAVA to listOf(
          "public class Main & static class Node: Defines the Java node structure.",
          "static boolean search(Node n, int k): Iterative lookup using O(1) stack memory.",
          "while (n != null): Loops while current reference is non-null.",
          "if (n.v == k) return true; n = (k < n.v) ? n.l : n.r;: Discards half the remaining tree on each step.",
          "main(): Constructs 50 -> (30, 70) and prints true."
        ),
        CompilerLanguage.PYTHON to listOf(
          "class Node: Stores key v and optional children l, r.",
          "def search(n, k): Iterative BST lookup function.",
          "while n:: Runs until n becomes None.",
          "if n.v == k: return True: Returns immediately when matched.",
          "n = n.l if k < n.v else n.r: Follows the left or right branch based on comparison.",
          "return False: Target absent; print(...) calls search with root 50 and target 70."
        )
      ),
      dryRunTitle = "Iterative BST Search for Key = 70 in {50 -> (30, 70)}",
      dryRunRows = listOf(
        DsaDryRunRow("1", "n = 50", "k=70, n.v=50", "70 > 50, move n = n.right (70)."),
        DsaDryRunRow("2", "n = 70", "k=70, n.v=70", "70 == 70, match found! Return true."),
        DsaDryRunRow("Alt", "If k = 25 -> n = 30", "k=25, n.v=30", "25 < 30, move n = n.left (NULL)."),
        DsaDryRunRow("End", "n = NULL", "k=25", "Loop terminates; return false.")
      ),
      complexityRows = listOf(
        DsaComplexityRow("Search", "O(1)", "O(log N)", "O(N)*", "O(1) iter"),
        DsaComplexityRow("Insert", "O(1)", "O(log N)", "O(N)*", "O(1) iter"),
        DsaComplexityRow("Delete", "O(1)", "O(log N)", "O(N)*", "O(H)"),
        DsaComplexityRow("Sorted Inorder", "O(N)", "O(N)", "O(N)", "O(H)"),
        DsaComplexityRow("AVL / Red-Black", "O(1)", "O(log N)", "O(log N)", "O(N) tree")
      ),
      commonMistakes = listOf(
        "Validating a BST by checking only immediate children (`left < node < right`) instead of passing `(min, max)` bounds down the entire subtree!",
        "Forgetting to update the parent pointer or return the subtree root when inserting or deleting recursively.",
        "Handling 2-child deletion carelessly and breaking the BST ordering rule.",
        "Assuming standard BST is always O(log N)—sorted insertions turn it into an O(N) linked list."
      ),
      interviewQas = listOf(
        DsaQaItem(
          "How do you verify whether a given binary tree is a valid BST?",
          "Either pass strict `(minVal, maxVal)` bounds down recursively checking `minVal < node.val < maxVal`, or run an Inorder traversal and verify every value is strictly greater than the previous value."
        ),
        DsaQaItem(
          "Why choose a BST over a Hash Table?",
          "Hash Tables give O(1) exact lookups but cannot efficiently answer ordered queries like 'all keys between 10 and 50', min/max, or predecessor/successor. Balanced BSTs handle all of those in O(log N)."
        ),
        DsaQaItem(
          "How do you delete a BST node that has two children?",
          "Replace its value with its inorder successor (minimum node in its right subtree) or inorder predecessor (maximum in left subtree), then delete that successor/predecessor node (which has at most one child)."
        )
      ),
      practiceExercises = listOf(
        DsaExerciseItem("Validate BST", "Return true if a binary tree strictly satisfies the BST property.", "Pass (low, high) range limits into recursion using Long bounds to avoid integer overflow.", "Medium"),
        DsaExerciseItem("Lowest Common Ancestor in BST", "Find LCA of two nodes p and q in O(H) time.", "If both < root go left; if both > root go right; otherwise current root is the LCA!", "Easy"),
        DsaExerciseItem("Kth Smallest Element", "Find the kth smallest key in a BST.", "Perform an Inorder traversal and stop as soon as your counter reaches k.", "Medium")
      ),
      keyPoints = listOf(
        "BST rule applies to ALL descendants in left and right subtrees, not just immediate children.",
        "Inorder traversal always produces keys in sorted ascending order.",
        "Iterative search uses O(1) auxiliary space versus O(H) for recursion.",
        "AVL and Red-Black Trees guarantee O(log N) worst-case height through rotations."
      ),
      lessonSummary = "BSTs combine tree flexibility with binary-search speed. Remember to guard against skewed trees with self-balancing variants and validate the full subtree invariant using range bounds."
    ),

    DsaTopicId.GRAPHS to DsaLessonEnrichment(
      topicId = DsaTopicId.GRAPHS,
      learningObjectives = listOf(
        "Represent graphs using Adjacency Lists vs Adjacency Matrices and compare their memory tradeoffs.",
        "Trace Breadth-First Search (BFS) with a Queue and Depth-First Search (DFS) with a Stack/recursion.",
        "Prevent infinite loops on cyclic graphs using a visited array or set.",
        "Know when BFS guarantees the shortest path (unweighted graphs)."
      ),
      detailedExplanation = "Graphs are the most general data structure in computer science: a set of vertices (nodes) V joined by edges E. Unlike trees, graphs have no single root, can contain cycles, and can even be disconnected into separate islands. A graph can be undirected (mutual friendship), directed (one-way follow), or weighted (road distance in km). Because paths can loop back on themselves, every traversal MUST track which vertices have already been visited. BFS explores outward layer by layer using a Queue, finding the shortest path in unweighted graphs. DFS dives deep along one path using a Stack or recursion before backtracking.",
      whyAndWhenToUse = "Use graphs whenever relationships are many-to-many rather than strictly parent-child—maps and GPS routing, social networks, course prerequisites, network topology, and dependency resolution.",
      terminology = listOf(
        DsaTerm("Vertex (V) / Edge (E)", "Nodes and the connections linking them."),
        DsaTerm("Adjacency List", "Array/map storing each vertex's list of neighbors; ideal for sparse graphs O(V + E)."),
        DsaTerm("Adjacency Matrix", "V × V grid where matrix[u][v] indicates an edge; O(1) edge check, O(V^2) space."),
        DsaTerm("Degree", "Number of edges connected to a vertex (split into in-degree and out-degree for directed graphs)."),
        DsaTerm("DAG", "Directed Acyclic Graph—directed edges with zero cycles (supports Topological Sort).")
      ),
      stepByStepWorking = listOf(
        "Build the graph using an Adjacency List (preferred for sparse graphs) or Adjacency Matrix.",
        "Initialize a `visited` array/set to false so each vertex is processed at most once.",
        "BFS: mark start visited, enqueue start; repeatedly pop `u`, process it, and enqueue every unvisited neighbor `v` (marking `v` visited WHEN enqueuing).",
        "DFS: mark `u` visited, process `u`, then recursively visit each unvisited neighbor `v`.",
        "For disconnected graphs, loop over all vertices `0..V-1` and start a traversal from any unvisited vertex."
      ),
      visualDiagramAscii = """
  (0) --- (1)         BFS (Queue, layer-by-layer from 0):
   |       |            Layer 0: 0
  (2)     (3)           Layer 1: 1, 2
                        Layer 2: 3   => Order: 0, 1, 2, 3

  Adjacency List:
    0 -> [1, 2]       DFS (Stack/Recursion from 0):
    1 -> [0, 3]         Dive deep first => Order: 0, 1, 3, 2
    2 -> [0]
    3 -> [1]
      """,
      visualFlowCaption = "4-node graph comparing BFS level-by-level expansion against DFS deep-branch exploration.",
      lineByLineExplanations = mapOf(
        CompilerLanguage.C to listOf(
          "#include <stdio.h>: Enables printf for displaying visited vertices.",
          "int adj[4][4] = ...: Adjacency matrix representing undirected edges (0-1, 0-2, 1-3).",
          "int vis[4] = {0}, q[4], f = 0, r = 0;: Visited flags and array-based FIFO queue with front/rear pointers.",
          "q[r++] = 0; vis[0] = 1;: Seeds BFS at vertex 0 and marks it visited immediately.",
          "while (f < r): Continues while queue is non-empty.",
          "int u = q[f++]; printf(\"%d \", u);: Dequeues front vertex u and prints it.",
          "for (int v = 0; v < 4; v++) if (adj[u][v] && !vis[v]) ...: Enqueues every unvisited neighbor of u and marks it visited."
        ),
        CompilerLanguage.CPP to listOf(
          "#include <iostream>, <vector>, <queue>: Imports I/O, dynamic adjacency list, and FIFO queue.",
          "vector<vector<int>> adj = {{1,2},{0,3},{0},{1}};: Compact O(V + E) adjacency list.",
          "vector<bool> vis(4, false); queue<int> q;: Tracks visited nodes and BFS frontier.",
          "q.push(0); vis[0] = true;: Starts traversal at vertex 0.",
          "while (!q.empty()): Dequeues u, prints it, and pushes each unvisited neighbor v while marking vis[v] = true."
        ),
        CompilerLanguage.JAVA to listOf(
          "import java.util.*;: Imports Queue and ArrayDeque.",
          "int[][] adj = {{1,2},{0,3},{0},{1}};: Adjacency list mapping each node ID to neighbors.",
          "boolean[] vis = new boolean[4]; Queue<Integer> q = new ArrayDeque<>();: Visited flags and efficient FIFO queue.",
          "q.offer(0); vis[0] = true;: Enqueues and marks start vertex 0.",
          "while (!q.isEmpty()): Polls u, prints it, and offers every unvisited neighbor v immediately marking vis[v] = true."
        ),
        CompilerLanguage.PYTHON to listOf(
          "from collections import deque: Imports O(1) double-ended queue.",
          "adj = [[1, 2], [0, 3], [0], [1]]: Adjacency list representation.",
          "vis = {0}; q = deque([0]): Tracks visited set and starts BFS queue at node 0.",
          "while q:: Loops until all reachable nodes are explored.",
          "u = q.popleft(); print(u, end=\" \"): Dequeues from left (FIFO) and prints vertex.",
          "for v in adj[u]: if v not in vis: vis.add(v); q.append(v): Marks and enqueues each unvisited neighbor."
        )
      ),
      dryRunTitle = "BFS Starting at Node 0 on adj={{1,2},{0,3},{0},{1}}",
      dryRunRows = listOf(
        DsaDryRunRow("Init", "Q=[0]", "vis={0}, out=[]", "Push start node 0 and mark visited."),
        DsaDryRunRow("1", "Pop 0, Q=[1,2]", "vis={0,1,2}, out=[0]", "Enqueue unvisited neighbors 1 and 2."),
        DsaDryRunRow("2", "Pop 1, Q=[2,3]", "vis={0,1,2,3}, out=[0,1]", "Neighbor 0 visited; enqueue unvisited 3."),
        DsaDryRunRow("3", "Pop 2, Q=[3]", "vis={0,1,2,3}, out=[0,1,2]", "Neighbor 0 already visited; skip."),
        DsaDryRunRow("4", "Pop 3, Q=[]", "vis={0,1,2,3}, out=[0,1,2,3]", "Neighbor 1 already visited. Queue empty; done!")
      ),
      complexityRows = listOf(
        DsaComplexityRow("BFS (Adj List)", "O(V + E)", "O(V + E)", "O(V + E)", "O(V)"),
        DsaComplexityRow("DFS (Adj List)", "O(V + E)", "O(V + E)", "O(V + E)", "O(V)"),
        DsaComplexityRow("BFS/DFS (Matrix)", "O(V^2)", "O(V^2)", "O(V^2)", "O(V)"),
        DsaComplexityRow("Check Edge (u,v) Mat", "O(1)", "O(1)", "O(1)", "O(V^2)"),
        DsaComplexityRow("Check Edge (u,v) List", "O(1)", "O(deg(u))", "O(V)", "O(V + E)")
      ),
      commonMistakes = listOf(
        "Marking a node visited when DEQUEUING instead of when ENQUEUING in BFS—causes duplicate queue pushes and TLE!",
        "Forgetting to check all disconnected components by running a loop from 0 to V - 1.",
        "Using BFS expecting shortest path on a WEIGHTED graph (use Dijkstra for non-negative weights instead).",
        "Allocating an Adjacency Matrix for V = 100,000 nodes (10 billion cells will blow memory!)."
      ),
      interviewQas = listOf(
        DsaQaItem(
          "Adjacency List vs Adjacency Matrix: which should you pick?",
          "Use Adjacency List for sparse real-world graphs (most graphs) because space and traversal are O(V + E). Use Adjacency Matrix only for small dense graphs where O(1) edge-existence queries matter most."
        ),
        DsaQaItem(
          "Why does BFS find the shortest path in an unweighted graph?",
          "Because a Queue processes vertices strictly in non-decreasing order of edge distance from the start. The very first time a node is reached must be via the fewest edges."
        ),
        DsaQaItem(
          "How do you detect a cycle in a directed graph vs an undirected graph?",
          "In an undirected graph, hitting any visited neighbor other than your immediate parent signals a cycle. In a directed graph, you need a 3-state coloring (unvisited, visiting on current recursion stack, done)—a cycle exists if you hit a node currently on the stack."
        )
      ),
      practiceExercises = listOf(
        DsaExerciseItem("Number of Islands", "Count connected regions of '1's in a 2D grid.", "Run BFS/DFS from every unvisited '1' cell and mark all reachable land cells visited.", "Medium"),
        DsaExerciseItem("Shortest Path in Binary Matrix", "Find fewest steps from top-left to bottom-right.", "Run BFS carrying (row, col, distance) with 8-direction offsets.", "Medium"),
        DsaExerciseItem("Course Schedule (Cycle Check)", "Determine if all courses can be finished given prerequisites.", "Use Kahn's Topological Sort (BFS in-degrees) or 3-color DFS cycle detection.", "Medium")
      ),
      keyPoints = listOf(
        "Graphs can have cycles and disconnected components—always maintain a visited set.",
        "BFS uses a Queue (shortest path in unweighted graphs); DFS uses a Stack/recursion.",
        "Adjacency List complexity is O(V + E); Adjacency Matrix is O(V^2).",
        "Explore the 5 interactive Java Graph Visual Labs in the Labs tab for Dijkstra, Bellman-Ford, Prim, Kruskal, and Topological Sort!"
      ),
      lessonSummary = "Graphs generalize trees to represent complex networks. Master Adjacency Lists, visited tracking, and Queue-based BFS vs Stack-based DFS before moving to shortest-path and MST algorithms."
    ),

    DsaTopicId.HASH_TABLES to DsaLessonEnrichment(
      topicId = DsaTopicId.HASH_TABLES,
      learningObjectives = listOf(
        "Explain how a hash function maps arbitrary keys to array bucket indices in O(1) average time.",
        "Compare Separate Chaining vs Open Addressing (Linear Probing) for handling collisions.",
        "Define Load Factor and explain why resizing/rehashing preserves O(1) performance.",
        "Apply Hash Maps and Hash Sets to eliminate nested O(N^2) lookup loops."
      ),
      detailedExplanation = "A Hash Table stores key-value pairs inside a backing array. Instead of scanning every element to find a key, it passes the key through a deterministic hash function to compute an array index (`hash(key) % capacity`) and jumps straight to that bucket in O(1) average time. Because two different keys can occasionally land on the same index (a collision), hash tables use either Separate Chaining (each bucket holds a linked list/tree of colliding entries) or Open Addressing (probing forward to the next empty slot). When the ratio of items to buckets (load factor) grows past ~0.75, the table doubles in size and rehashes all keys.",
      whyAndWhenToUse = "Hash Tables are your go-to optimization tool whenever code needs fast membership checks, counting frequencies, grouping items by key, caching results, or turning an O(N^2) double loop into O(N) (like Two-Sum).",
      terminology = listOf(
        DsaTerm("Hash Function", "Deterministic math formula converting a key into a fixed-size integer bucket index."),
        DsaTerm("Collision", "When two distinct keys hash to the exact same bucket index."),
        DsaTerm("Separate Chaining", "Storing colliding keys in a list or small tree hanging off the bucket slot."),
        DsaTerm("Open Addressing", "Storing all keys inside the array itself by probing to the next free slot (e.g., Linear Probing)."),
        DsaTerm("Load Factor (α)", "Ratio `numberOfKeys / bucketCount`. Higher α increases collisions and triggers rehashing.")
      ),
      stepByStepWorking = listOf(
        "Receive a `(key, value)` pair to store (or `key` to look up).",
        "Compute `idx = abs(hash(key)) % capacity`.",
        "If Separate Chaining: scan the short list at `bucket[idx]` for matching key.",
        "If Linear Probing: check `bucket[idx]`, then `(idx + 1) % capacity`, until finding the key or an empty slot.",
        "If load factor exceeds threshold (e.g., 0.75), allocate a larger array and re-insert every existing key."
      ),
      visualDiagramAscii = """
Key -> hash(key) % 5 -> Bucket Array (Separate Chaining)
  12 -> 12 % 5 = 2   => [0] -> empty
  17 -> 17 % 5 = 2!  => [1] -> empty
  25 -> 25 % 5 = 0   => [2] -> [12] -> [17]  (collision resolved!)
                        [3] -> empty
                        [4] -> empty
      """,
      visualFlowCaption = "Keys 12 and 17 collide at bucket 2 (`% 5 == 2`), resolved cleanly by chaining or linear probing.",
      lineByLineExplanations = mapOf(
        CompilerLanguage.C to listOf(
          "#include <stdio.h>: Enables printf to display final buckets.",
          "int buckets[5] = {-1,-1,-1,-1,-1};: Initializes 5 empty slots using -1 as sentinel.",
          "int keys[] = {12, 17, 25};: Sample keys where 12 and 17 collide at index 2.",
          "int idx = keys[i] % 5;: Simple modulo hash function mapping key to [0..4].",
          "while (buckets[idx] != -1) idx = (idx + 1) % 5;: Linear probing steps forward wrapping around until an empty slot is found.",
          "buckets[idx] = keys[i];: Places the key into the resolved slot.",
          "for (int i = 0; i < 5; i++) printf(...): Prints [0]=25 [1]=-1 [2]=12 [3]=17 [4]=-1."
        ),
        CompilerLanguage.CPP to listOf(
          "#include <iostream> & <unordered_map>: Imports C++ standard hash map.",
          "unordered_map<string, int> freq;: Creates a hash table mapping strings to counts.",
          "freq[\"algo\"] = 1; freq[\"dsa\"] = 2;: Inserts two key-value entries in O(1) average time.",
          "cout << \"dsa=\" << freq[\"dsa\"] << endl;: Looks up \"dsa\" in O(1) average time and prints 2."
        ),
        CompilerLanguage.JAVA to listOf(
          "import java.util.HashMap;: Imports Java's hash table implementation (chaining with tree bins).",
          "HashMap<String, Integer> map = new HashMap<>();: Creates a generic string-to-int map.",
          "map.put(\"algo\", 1); map.put(\"dsa\", 2);: Hashes keys and stores key-value pairs.",
          "System.out.println(map.get(\"dsa\"));: Fetches value for key \"dsa\" in O(1) average time."
        ),
        CompilerLanguage.PYTHON to listOf(
          "freq = {}: Creates an empty Python dict (built on open-addressing hash table).",
          "for word in [\"dsa\", \"tree\", \"dsa\"]: Loops over each word once (O(N)).",
          "freq[word] = freq.get(word, 0) + 1: Safely gets current count (default 0) and increments it.",
          "print(freq): Prints {'dsa': 2, 'tree': 1}."
        )
      ),
      dryRunTitle = "Linear Probing Insert of {12, 17, 25} into 5 Buckets",
      dryRunRows = listOf(
        DsaDryRunRow("Init", "[-1, -1, -1, -1, -1]", "cap=5", "All buckets empty."),
        DsaDryRunRow("1", "[-1, -1, 12, -1, -1]", "k=12, idx=12%5=2", "Bucket 2 empty; insert 12."),
        DsaDryRunRow("2", "[-1, -1, 12, 17, -1]", "k=17, idx=17%5=2->3", "Collision at 2! Probe to 3 (empty); insert 17."),
        DsaDryRunRow("3", "[25, -1, 12, 17, -1]", "k=25, idx=25%5=0", "Bucket 0 empty; insert 25.")
      ),
      complexityRows = listOf(
        DsaComplexityRow("Insert", "O(1)", "O(1)", "O(N)*", "O(N)"),
        DsaComplexityRow("Lookup (get)", "O(1)", "O(1)", "O(N)*", "O(1)"),
        DsaComplexityRow("Delete", "O(1)", "O(1)", "O(N)*", "O(1)"),
        DsaComplexityRow("Rehash (Resize)", "O(N)", "O(N)", "O(N)", "O(N)")
      ),
      commonMistakes = listOf(
        "Mutating a key object AFTER inserting it into a HashMap/dict—changes its hash code and makes it unfindable!",
        "Overriding `equals()` in Java without overriding `hashCode()` (violates the HashMap contract).",
        "Using a hash table when sorted key order or range queries are required (use a TreeMap/BST instead).",
        "Forgetting negative modulo values in C/C++/Java (`key % cap` can be negative; normalize first)."
      ),
      interviewQas = listOf(
        DsaQaItem(
          "Why is Hash Table lookup O(1) on average but O(N) in the worst case?",
          "With a good hash function and controlled load factor, keys spread evenly so each bucket holds ~1 item (O(1)). In the pathological worst case where every key hashes to the same bucket, lookup degrades to scanning all N items (O(N))."
        ),
        DsaQaItem(
          "Separate Chaining vs Linear Probing: what is the main tradeoff?",
          "Chaining handles high load factors gracefully and simplifies deletion, at the cost of pointer overhead. Linear Probing uses a single contiguous array with great CPU cache locality, but suffers from primary clustering when the table gets full."
        ),
        DsaQaItem(
          "Why does Java 8's HashMap convert a bucket list into a Red-Black Tree?",
          "When more than 8 keys collide into the same bucket (and capacity >= 64), switching that bucket to a balanced tree guarantees O(log N) worst-case lookup instead of O(N)."
        )
      ),
      practiceExercises = listOf(
        DsaExerciseItem("Two Sum", "Return indices of two numbers that add up to target.", "Store each visited value's index in a HashMap and check if (target - num) is already present.", "Easy"),
        DsaExerciseItem("Valid Anagram", "Check whether two strings use the exact same character counts.", "Count frequencies using a HashMap (or int[26] for lowercase ASCII).", "Easy"),
        DsaExerciseItem("Group Anagrams", "Group words that are anagrams of each other.", "Use the sorted word (or 26-count tuple) as the HashMap key mapping to a list of words.", "Medium")
      ),
      keyPoints = listOf(
        "Average O(1) insert, lookup, and delete via `hash(key) % capacity`.",
        "Collisions are resolved by Separate Chaining or Open Addressing.",
        "Keep load factor below ~0.75 by resizing and rehashing automatically.",
        "Keys must stay immutable so their hash index never changes."
      ),
      lessonSummary = "Hash Tables trade extra bucket memory and key ordering for near-instant O(1) lookups—making them one of the single most impactful structures in interviews and real-world software."
    ),

    DsaTopicId.SEARCHING_ALGORITHMS to DsaLessonEnrichment(
      topicId = DsaTopicId.SEARCHING_ALGORITHMS,
      learningObjectives = listOf(
        "Compare Linear Search and Binary Search preconditions, steps, and Big-O growth.",
        "Write bug-free Binary Search using overflow-safe midpoint `low + (high - low) / 2`.",
        "Correctly set loop condition (`low <= high`) and pointer updates (`mid + 1`, `mid - 1`).",
        "Recognize when Binary Search applies to 'answer spaces' beyond simple sorted arrays."
      ),
      detailedExplanation = "Searching locates a target item inside a collection—or confirms that it isn't there. Linear Search checks elements one by one from start to finish; it works on ANY data (sorted or unsorted, arrays or linked lists) but takes up to N checks. Binary Search requires random access (arrays) AND sorted data, yet it achieves astonishing speed: comparing against the middle element eliminates HALF of the remaining candidates every single step. On 1 billion sorted records, Linear Search could take 1 billion checks, while Binary Search needs at most 30!",
      whyAndWhenToUse = "Use Linear Search for small datasets, unsorted data, linked lists, or single one-off queries where sorting would cost O(N log N). Use Binary Search whenever data is already sorted, queried repeatedly, or exhibits a monotonic yes/no pattern.",
      terminology = listOf(
        DsaTerm("Search Space", "The active index interval `[low, high]` that could still contain the target."),
        DsaTerm("Midpoint", "Center index `low + (high - low) / 2` (prevents 32-bit integer overflow compared to `(low + high) / 2`)."),
        DsaTerm("Precondition", "A rule that must hold before running an algorithm—sorted order for Binary Search."),
        DsaTerm("Monotonic Condition", "A predicate flipping strictly from false→true (or true→false), enabling Binary Search on answers.")
      ),
      stepByStepWorking = listOf(
        "Verify the array is sorted in ascending order (for Binary Search).",
        "Initialize `low = 0` and `high = n - 1`.",
        "Repeat while `low <= high` (inclusive range is non-empty).",
        "Compute `mid = low + (high - low) / 2` and inspect `arr[mid]`.",
        "If `arr[mid] == target`, return `mid`.",
        "If `arr[mid] < target`, shift `low = mid + 1`; otherwise shift `high = mid - 1`.",
        "If the loop exits without a match, return `-1`."
      ),
      visualDiagramAscii = """
Sorted Array: [4, 9, 15, 23, 31],  Target = 23

Pass 1: L=0  M=2  H=4   -> a[2]=15 < 23  => discard left half! (L = 3)
        [4,  9, 15, | 23, 31]

Pass 2: L=3  M=3  H=4   -> a[3]=23 == 23 => FOUND at index 3!
        [            23, 31]
      """,
      visualFlowCaption = "Binary Search cuts the active interval in half on every comparison, finding 23 in just 2 steps.",
      lineByLineExplanations = mapOf(
        CompilerLanguage.C to listOf(
          "#include <stdio.h>: Enables printf output.",
          "int binarySearch(int a[], int n, int t): Searches sorted array a of length n for target t.",
          "int l = 0, r = n - 1;: Sets inclusive search bounds.",
          "while (l <= r): Keeps searching even when a single element remains (l == r).",
          "int m = l + (r - l) / 2;: Overflow-safe midpoint calculation.",
          "if (a[m] == t) return m;: Found target; return its index.",
          "if (a[m] < t) l = m + 1; else r = m - 1;: Discards the impossible half including m.",
          "return -1;: Target not present; main() tests {4,9,15,23,31} for 23 and prints Index: 3."
        ),
        CompilerLanguage.CPP to listOf(
          "#include <iostream> & using namespace std;: Imports cout.",
          "int binarySearch(int a[], int n, int t): Standard iterative binary search.",
          "while (l <= r) { int m = l + (r - l) / 2; ... }: Halves interval each iteration with O(1) space.",
          "if (a[m] < t) l = m + 1; else r = m - 1;: Shrinks bounds strictly to prevent infinite loops.",
          "main(): Prints 3 for target 23."
        ),
        CompilerLanguage.JAVA to listOf(
          "static int binarySearch(int[] a, int t): Uses a.length to initialize right bound r.",
          "int l = 0, r = a.length - 1;: Inclusive bounds spanning valid indices.",
          "while (l <= r): Standard inclusive termination condition.",
          "int m = l + (r - l) / 2;: Prevents int overflow on huge arrays.",
          "if (a[m] == t) return m; ... return -1;: Returns index 3 for target 23, else -1."
        ),
        CompilerLanguage.PYTHON to listOf(
          "def binary_search(a, t): Defines iterative binary search.",
          "l, r = 0, len(a) - 1: Sets inclusive left and right indices.",
          "while l <= r:: Continues until search interval is empty.",
          "m = (l + r) // 2: Integer floor division (Python ints don't overflow).",
          "if a[m] == t: return m: Returns matching index.",
          "if a[m] < t: l = m + 1 else: r = m - 1: Moves past mid into the valid half.",
          "return -1: Returns -1 if absent; prints 3."
        )
      ),
      dryRunTitle = "Binary Search for 23 in [4, 9, 15, 23, 31]",
      dryRunRows = listOf(
        DsaDryRunRow("Init", "[4, 9, 15, 23, 31]", "l=0, r=4, t=23", "Full array active."),
        DsaDryRunRow("1", "check a[2]=15", "l=0, r=4, m=2", "15 < 23; discard left half, set l = 3."),
        DsaDryRunRow("2", "check a[3]=23", "l=3, r=4, m=3", "23 == 23; return index 3!"),
        DsaDryRunRow("Worst", "If t=10", "l=2, r=1", "l > r terminates loop; return -1.")
      ),
      complexityRows = listOf(
        DsaComplexityRow("Linear Search", "O(1)", "O(N)", "O(N)", "O(1)"),
        DsaComplexityRow("Binary Search (Iter)", "O(1)", "O(log N)", "O(log N)", "O(1)"),
        DsaComplexityRow("Binary Search (Rec)", "O(1)", "O(log N)", "O(log N)", "O(log N)"),
        DsaComplexityRow("Jump Search", "O(1)", "O(√N)", "O(√N)", "O(1)")
      ),
      commonMistakes = listOf(
        "Running Binary Search on an UNSORTED array—silently returns wrong `-1` answers!",
        "Writing `low = mid` or `high = mid` with `while (low <= high)`, causing an infinite loop when `low == mid`.",
        "Using `(low + high) / 2` in C++/Java where large indices overflow 32-bit signed integers.",
        "Using `while (low < high)` and forgetting to check the final remaining element."
      ),
      interviewQas = listOf(
        DsaQaItem(
          "Why is `mid = low + (high - low) / 2` better than `(low + high) / 2`?",
          "When `low` and `high` are both close to `Integer.MAX_VALUE` (~2.1 billion), `low + high` overflows to a negative number in C/C++/Java. Subtracting first guarantees the intermediate value stays within range."
        ),
        DsaQaItem(
          "Can you run Binary Search efficiently on a sorted Linked List?",
          "No. A Linked List lacks O(1) random indexing, so finding the midpoint takes O(N) traversal each step, making total time O(N) instead of O(log N)."
        ),
        DsaQaItem(
          "How do you find the FIRST occurrence of a duplicate value with Binary Search?",
          "When `arr[mid] == target`, save `ans = mid` and keep searching LEFT (`high = mid - 1`) instead of returning immediately."
        )
      ),
      practiceExercises = listOf(
        DsaExerciseItem("Search Insert Position", "Return index of target, or index where it should be inserted to keep order.", "Standard Binary Search; when the loop ends, return `low`.", "Easy"),
        DsaExerciseItem("First & Last Position", "Find starting and ending indices of a duplicate target in O(log N).", "Run two modified binary searches—one biasing left and one biasing right.", "Medium"),
        DsaExerciseItem("Search in Rotated Sorted Array", "Locate target in a sorted array rotated at an unknown pivot.", "At least one half `[low..mid]` or `[mid..high]` is always strictly sorted; check if target lies inside it.", "Medium")
      ),
      keyPoints = listOf(
        "Linear Search: O(N), works anywhere. Binary Search: O(log N), requires sorted random-access data.",
        "Use overflow-safe `low + (high - low) / 2` in fixed-width integer languages.",
        "Iterative Binary Search uses O(1) space vs O(log N) stack for recursive.",
        "30 comparisons suffice to search over 1 billion sorted records!"
      ),
      lessonSummary = "Binary Search turns linear O(N) scanning into blazing-fast O(log N) halving. Master exact bounds, midpoint safety, and left/right biasing to solve a huge family of interview problems."
    )
  )
}
