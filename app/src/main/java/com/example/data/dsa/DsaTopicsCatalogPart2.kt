package com.example.data.dsa

import com.example.model.CompilerLanguage
import com.example.model.DsaLanguageExample
import com.example.model.DsaPracticeCategory
import com.example.model.DsaTopicContent
import com.example.model.DsaTopicId

object DsaTopicsCatalogPart2 {
  val topics: List<DsaTopicContent> = listOf(
    DsaTopicContent(
      id = DsaTopicId.TREES,
      introduction = "Trees model hierarchies—folders on your computer, HTML DOM elements, and organizational charts—where one root branches cleanly down into children with no cycles.",
      definition = "A connected, acyclic non-linear data structure made of nodes linked by parent-child edges starting at a single `root` node.",
      features = listOf(
        "N nodes always have exactly N - 1 edges.",
        "Recursive structure: every child is itself the root of a smaller subtree.",
        "Leaf nodes have zero children; height is longest root-to-leaf path."
      ),
      types = listOf(
        "General Tree & Binary Tree (max 2 children per node)",
        "Full, Complete, and Balanced Binary Trees",
        "Trie (Prefix Tree) & Heap (Priority Tree)"
      ),
      advantages = listOf(
        "Represents hierarchical relationships naturally.",
        "Supports fast divide-and-conquer queries like height, LCA, and traversals."
      ),
      disadvantages = listOf(
        "Skewed trees degrade into linked lists of height O(N) unless kept balanced."
      ),
      applications = listOf(
        "File systems, compiler Abstract Syntax Trees (ASTs), HTML DOM, routing tries, JSON parsing."
      ),
      workingPrinciple = "Tree algorithms solve each subtree recursively and combine results upward: `height(node) = 1 + max(height(left), height(right))`.",
      visualDemoCaption = "Switch between Preorder, Inorder, and Postorder to watch exact visit sequences.",
      algorithmSteps = listOf(
        "Preorder: Process Root -> Recurse Left -> Recurse Right.",
        "Inorder: Recurse Left -> Process Root -> Recurse Right.",
        "Postorder: Recurse Left -> Recurse Right -> Process Root."
      ),
      pseudocode = """INORDER(node):
  if node == NULL: return
  INORDER(node.left)
  VISIT(node.data)
  INORDER(node.right)""",
      timeComplexity = "Preorder / Inorder / Postorder / Height / Count: O(N)",
      spaceComplexity = "O(H) call stack where H is tree height (O(log N) balanced, O(N) skewed).",
      programmingExamples = listOf(
        DsaLanguageExample(CompilerLanguage.C, """#include <stdio.h>
struct Node { int d; struct Node *l, *r; };
void inorder(struct Node* n) {
    if (!n) return;
    inorder(n->l); printf("%d ", n->d); inorder(n->r);
}
int main() {
    struct Node n2 = {2, NULL, NULL}, n3 = {3, NULL, NULL}, root = {1, &n2, &n3};
    inorder(&root);
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.CPP, """#include <iostream>
using namespace std;
struct Node { int d; Node *l, *r; Node(int x): d(x), l(nullptr), r(nullptr) {} };
void inorder(Node* n) { if (!n) return; inorder(n->l); cout << n->d << " "; inorder(n->r); }
int main() {
    Node* r = new Node(1); r->l = new Node(2); r->r = new Node(3);
    inorder(r);
}"""),
        DsaLanguageExample(CompilerLanguage.JAVA, """public class Main {
    static class Node { int d; Node l, r; Node(int x) { d = x; } }
    static void inorder(Node n) {
        if (n == null) return;
        inorder(n.l); System.out.print(n.d + " "); inorder(n.r);
    }
    public static void main(String[] args) {
        Node r = new Node(1); r.l = new Node(2); r.r = new Node(3);
        inorder(r);
    }
}"""),
        DsaLanguageExample(CompilerLanguage.PYTHON, """class Node:
    def __init__(self, d, l=None, r=None):
        self.d, self.l, self.r = d, l, r
def inorder(n):
    if n:
        inorder(n.l); print(n.d, end=" "); inorder(n.r)
inorder(Node(1, Node(2), Node(3)))""")
      ),
      relatedPracticeCategory = DsaPracticeCategory.TREES
    ),

    DsaTopicContent(
      id = DsaTopicId.BINARY_SEARCH_TREES,
      introduction = "A Binary Search Tree adds strict ordering to a binary tree so searching works like flipping open a dictionary—half the tree is skipped on every single step.",
      definition = "A binary tree where every node's left subtree holds strictly smaller keys and its right subtree holds larger keys.",
      features = listOf(
        "Inorder traversal of any valid BST always produces sorted ascending output.",
        "Every comparison eliminates an entire subtree.",
        "Supports dynamic sorted insertions, deletions, predecessor, and range queries."
      ),
      types = listOf(
        "Standard Unbalanced BST",
        "AVL Tree (strictly height-balanced)",
        "Red-Black Tree (`std::map`, `java.util.TreeMap`)"
      ),
      advantages = listOf(
        "O(log N) average search, insert, and delete while remaining dynamically resizable."
      ),
      disadvantages = listOf(
        "Inserting already-sorted keys creates a skewed chain of height N -> O(N) worst case unless self-balanced."
      ),
      applications = listOf(
        "In-memory database range indexes, sorted symbol tables, autocomplete bounds, event schedulers."
      ),
      workingPrinciple = "Compare target with current node: if smaller branch left; if larger branch right. Deletion with two children swaps in the smallest key of the right subtree (inorder successor).",
      visualDemoCaption = "Test BST Search, Node Insertion, and Two-Child Deletion with live path highlighting.",
      algorithmSteps = listOf(
        "Start at root.",
        "If key == node.val -> found; if key < node.val -> go left; else go right.",
        "Insert attaches a new leaf when reaching NULL."
      ),
      pseudocode = """BST_INSERT(node, key):
  if node == NULL: return new Node(key)
  if key < node.val: node.left = BST_INSERT(node.left, key)
  else if key > node.val: node.right = BST_INSERT(node.right, key)
  return node""",
      timeComplexity = "Search / Insert / Delete: O(log N) average, O(N) worst case (skewed)",
      spaceComplexity = "O(N) nodes + O(H) recursion stack (O(1) iterative).",
      programmingExamples = listOf(
        DsaLanguageExample(CompilerLanguage.C, """#include <stdio.h>
struct Node { int v; struct Node *l, *r; };
int search(struct Node* n, int k) {
    while (n) {
        if (n->v == k) return 1;
        n = (k < n->v) ? n->l : n->r;
    }
    return 0;
}
int main() {
    struct Node a = {20, NULL, NULL}, b = {70, NULL, NULL}, root = {50, &a, &b};
    printf("Found 70? %d\n", search(&root, 70));
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.CPP, """#include <iostream>
using namespace std;
struct Node { int v; Node *l=nullptr, *r=nullptr; Node(int x): v(x) {} };
bool search(Node* n, int k) {
    while (n) { if (n->v == k) return true; n = (k < n->v) ? n->l : n->r; }
    return false;
}
int main() {
    Node* r = new Node(50); r->l = new Node(30); r->r = new Node(70);
    cout << (search(r, 70) ? "Found" : "Missing") << endl;
}"""),
        DsaLanguageExample(CompilerLanguage.JAVA, """public class Main {
    static class Node { int v; Node l, r; Node(int x) { v = x; } }
    static boolean search(Node n, int k) {
        while (n != null) { if (n.v == k) return true; n = (k < n.v) ? n.l : n.r; }
        return false;
    }
    public static void main(String[] args) {
        Node r = new Node(50); r.l = new Node(30); r.r = new Node(70);
        System.out.println(search(r, 70));
    }
}"""),
        DsaLanguageExample(CompilerLanguage.PYTHON, """class Node:
    def __init__(self, v, l=None, r=None): self.v, self.l, self.r = v, l, r
def search(n, k):
    while n:
        if n.v == k: return True
        n = n.l if k < n.v else n.r
    return False
print(search(Node(50, Node(30), Node(70)), 70))""")
      ),
      relatedPracticeCategory = DsaPracticeCategory.TREES
    ),

    DsaTopicContent(
      id = DsaTopicId.GRAPHS,
      introduction = "Road maps, social networks, and the internet itself are graphs: connected networks where paths can branch, merge, and loop back into cycles.",
      definition = "A non-linear structure G = (V, E) consisting of vertices (nodes) V joined by edges (connections) E.",
      features = listOf(
        "Supports cycles and multiple paths between nodes (unlike trees).",
        "Represented cleanly as Adjacency Lists O(V+E) or Adjacency Matrices O(V^2).",
        "Uses a `visited` set during BFS/DFS to avoid infinite loops on cycles."
      ),
      types = listOf(
        "Undirected vs Directed (Digraph)",
        "Weighted vs Unweighted",
        "Cyclic vs Directed Acyclic Graph (DAG)"
      ),
      advantages = listOf(
        "Models arbitrary real-world relationships and shortest-path problems."
      ),
      disadvantages = listOf(
        "Algorithms must guard against cycles; dense graphs consume substantial memory in matrix form."
      ),
      applications = listOf(
        "GPS navigation (Dijkstra/BFS), social friend suggestions, dependency resolution, web crawlers."
      ),
      workingPrinciple = "BFS uses a Queue to explore vertices ring-by-ring (guaranteed shortest path in unweighted graphs), while DFS uses a Stack/recursion to dive deep down each branch before backtracking.",
      visualDemoCaption = "Compare BFS (Queue level-order) and DFS (Stack depth-first) with live traversal sequences.",
      algorithmSteps = listOf(
        "BFS: Mark start visited, push to Queue; pop u, enqueue all unvisited neighbors v.",
        "DFS: Mark u visited, push/recurse on each unvisited neighbor v."
      ),
      pseudocode = """BFS(start):
  queue = [start], visited = {start}
  while queue not empty:
    u = dequeue(queue)
    for v in adj[u]:
      if v not in visited:
        visited.add(v); enqueue(queue, v)""",
      timeComplexity = "BFS / DFS with Adjacency List: O(V + E) | Adjacency Matrix: O(V^2)",
      spaceComplexity = "O(V + E) graph storage + O(V) for visited set and Queue/Stack.",
      programmingExamples = listOf(
        DsaLanguageExample(CompilerLanguage.C, """#include <stdio.h>
int main() {
    int adj[4][4] = {{0,1,1,0},{1,0,0,1},{1,0,0,0},{0,1,0,0}};
    int vis[4] = {0}, q[4], f = 0, r = 0;
    q[r++] = 0; vis[0] = 1;
    while (f < r) {
        int u = q[f++]; printf("%d ", u);
        for (int v = 0; v < 4; v++) if (adj[u][v] && !vis[v]) { vis[v]=1; q[r++]=v; }
    }
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.CPP, """#include <iostream>
#include <vector>
#include <queue>
using namespace std;
int main() {
    vector<vector<int>> adj = {{1,2},{0,3},{0},{1}};
    vector<bool> vis(4, false); queue<int> q;
    q.push(0); vis[0] = true;
    while (!q.empty()) {
        int u = q.front(); q.pop(); cout << u << " ";
        for (int v : adj[u]) if (!vis[v]) { vis[v]=true; q.push(v); }
    }
}"""),
        DsaLanguageExample(CompilerLanguage.JAVA, """import java.util.*;
public class Main {
    public static void main(String[] args) {
        int[][] adj = {{1,2},{0,3},{0},{1}};
        boolean[] vis = new boolean[4]; Queue<Integer> q = new ArrayDeque<>();
        q.offer(0); vis[0] = true;
        while (!q.isEmpty()) {
            int u = q.poll(); System.out.print(u + " ");
            for (int v : adj[u]) if (!vis[v]) { vis[v] = true; q.offer(v); }
        }
    }
}"""),
        DsaLanguageExample(CompilerLanguage.PYTHON, """from collections import deque
adj = [[1, 2], [0, 3], [0], [1]]
vis = {0}; q = deque([0])
while q:
    u = q.popleft()
    print(u, end=" ")
    for v in adj[u]:
        if v not in vis:
            vis.add(v); q.append(v)""")
      ),
      relatedPracticeCategory = DsaPracticeCategory.GRAPHS
    ),

    DsaTopicContent(
      id = DsaTopicId.HASH_TABLES,
      introduction = "Hash Tables power Python dicts, Java HashMaps, and caches because they answer 'does key K exist?' in practically constant O(1) time regardless of dataset size.",
      definition = "An associative key-value structure that maps keys via a hash function `h(key) % bucketCount` directly to an array bucket index.",
      features = listOf(
        "Deterministic hash function spreads keys uniformly across buckets.",
        "Collision resolution handles two distinct keys hashing to the same bucket.",
        "Rehashes (resizes) automatically when load factor exceeds ~0.75."
      ),
      types = listOf(
        "Separate Chaining (each bucket holds a linked list/tree of colliding keys)",
        "Open Addressing (Linear Probing, Quadratic Probing, Double Hashing)"
      ),
      advantages = listOf(
        "Average O(1) insert, lookup, and delete."
      ),
      disadvantages = listOf(
        "Unordered keys, worst-case O(N) on pathological hash collisions, extra bucket memory."
      ),
      applications = listOf(
        "Two-Sum lookups, frequency counters, database indexes, caches, deduplication."
      ),
      workingPrinciple = "Computing `index = hash(key) % size` jumps straight to the target slot. If another key already sits there, chaining links them together cleanly.",
      visualDemoCaption = "Watch keys map via `key % 5` into buckets and resolve collisions via chaining.",
      algorithmSteps = listOf(
        "Compute `idx = abs(hash(key)) % capacity`.",
        "Inspect Bucket[idx] for matching key.",
        "If absent on insert, append entry to Bucket[idx]."
      ),
      pseudocode = """HASH_PUT(table, key, value):
  idx = hash(key) % len(table)
  for pair in table[idx]:
    if pair.key == key: pair.value = value; return
  table[idx].append((key, value))""",
      timeComplexity = "Insert / Lookup / Delete: O(1) average | O(N) worst case",
      spaceComplexity = "O(N + B) for N entries across B buckets.",
      programmingExamples = listOf(
        DsaLanguageExample(CompilerLanguage.C, """#include <stdio.h>
int main() {
    int buckets[5] = {-1,-1,-1,-1,-1};
    int keys[] = {12, 17, 25};
    for (int i = 0; i < 3; i++) {
        int idx = keys[i] % 5;
        while (buckets[idx] != -1) idx = (idx + 1) % 5;
        buckets[idx] = keys[i];
    }
    for (int i = 0; i < 5; i++) printf("[%d]=%d ", i, buckets[i]);
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.CPP, """#include <iostream>
#include <unordered_map>
using namespace std;
int main() {
    unordered_map<string, int> freq;
    freq["algo"] = 1; freq["dsa"] = 2;
    cout << "dsa=" << freq["dsa"] << endl;
}"""),
        DsaLanguageExample(CompilerLanguage.JAVA, """import java.util.HashMap;
public class Main {
    public static void main(String[] args) {
        HashMap<String, Integer> map = new HashMap<>();
        map.put("algo", 1); map.put("dsa", 2);
        System.out.println(map.get("dsa"));
    }
}"""),
        DsaLanguageExample(CompilerLanguage.PYTHON, """freq = {}
for word in ["dsa", "tree", "dsa"]:
    freq[word] = freq.get(word, 0) + 1
print(freq)""")
      ),
      relatedPracticeCategory = DsaPracticeCategory.ARRAYS
    ),

    DsaTopicContent(
      id = DsaTopicId.SEARCHING_ALGORITHMS,
      introduction = "Searching is how software finds what matters inside millions of records. Choosing between a Linear Scan and Binary Search can mean the difference between milliseconds and hours.",
      definition = "Algorithms designed to locate a target value's position (or verify its absence) inside a collection.",
      features = listOf(
        "Linear Search requires zero assumptions and checks one item at a time.",
        "Binary Search requires sorted input and eliminates half the remaining space per step."
      ),
      types = listOf(
        "Linear / Sequential Search",
        "Binary Search (Iterative & Recursive)",
        "Jump Search, Interpolation Search & Ternary Search"
      ),
      advantages = listOf(
        "Linear Search works on unsorted arrays and linked lists; Binary Search searches 1 billion items in just 30 comparisons!"
      ),
      disadvantages = listOf(
        "Binary Search fails on unsorted arrays and linked lists (needs random indexing)."
      ),
      applications = listOf(
        "Dictionary lookup, database B-tree search, git bisect bug hunting, lower/upper bound queries."
      ),
      workingPrinciple = "Binary Search maintains `[low, high]`, checks `mid = low + (high - low) / 2`, and discards the impossible half every iteration.",
      visualDemoCaption = "Compare Binary Search (`L`, `M`, `H` interval halving) against Linear Search scan.",
      algorithmSteps = listOf(
        "Set low = 0, high = n - 1.",
        "While low <= high: compute mid = low + (high - low) / 2.",
        "If arr[mid] == target return mid; else move low or high past mid."
      ),
      pseudocode = """BINARY_SEARCH(arr, target):
  low = 0, high = len(arr) - 1
  while low <= high:
    mid = low + (high - low) / 2
    if arr[mid] == target: return mid
    if arr[mid] < target: low = mid + 1
    else: high = mid - 1
  return -1""",
      timeComplexity = "Linear Search: O(N) | Binary Search: O(1) best, O(log N) average/worst",
      spaceComplexity = "Iterative Linear & Binary Search: O(1) | Recursive Binary Search: O(log N) stack.",
      programmingExamples = listOf(
        DsaLanguageExample(CompilerLanguage.C, """#include <stdio.h>
int binarySearch(int a[], int n, int t) {
    int l = 0, r = n - 1;
    while (l <= r) {
        int m = l + (r - l) / 2;
        if (a[m] == t) return m;
        if (a[m] < t) l = m + 1; else r = m - 1;
    }
    return -1;
}
int main() {
    int a[] = {4, 9, 15, 23, 31};
    printf("Index: %d\n", binarySearch(a, 5, 23));
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.CPP, """#include <iostream>
using namespace std;
int binarySearch(int a[], int n, int t) {
    int l = 0, r = n - 1;
    while (l <= r) {
        int m = l + (r - l) / 2;
        if (a[m] == t) return m;
        if (a[m] < t) l = m + 1; else r = m - 1;
    }
    return -1;
}
int main() {
    int a[] = {4, 9, 15, 23, 31};
    cout << binarySearch(a, 5, 23) << endl;
}"""),
        DsaLanguageExample(CompilerLanguage.JAVA, """public class Main {
    static int binarySearch(int[] a, int t) {
        int l = 0, r = a.length - 1;
        while (l <= r) {
            int m = l + (r - l) / 2;
            if (a[m] == t) return m;
            if (a[m] < t) l = m + 1; else r = m - 1;
        }
        return -1;
    }
    public static void main(String[] args) {
        System.out.println(binarySearch(new int[]{4, 9, 15, 23, 31}, 23));
    }
}"""),
        DsaLanguageExample(CompilerLanguage.PYTHON, """def binary_search(a, t):
    l, r = 0, len(a) - 1
    while l <= r:
        m = (l + r) // 2
        if a[m] == t: return m
        if a[m] < t: l = m + 1
        else: r = m - 1
    return -1
print(binary_search([4, 9, 15, 23, 31], 23))""")
      ),
      relatedPracticeCategory = DsaPracticeCategory.SEARCHING_SORTING
    )
  )
}
