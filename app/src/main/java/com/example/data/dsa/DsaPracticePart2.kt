package com.example.data.dsa

import com.example.model.CompilerLanguage
import com.example.model.DsaDifficulty
import com.example.model.DsaPracticeCategory
import com.example.model.DsaPracticeProblem
import com.example.model.DsaTestCase

object DsaPracticePart2 {

  private fun starterTemplate(title: String, hint: String): Map<CompilerLanguage, String> = mapOf(
    CompilerLanguage.C to """#include <stdio.h>
// $title
int main() {
    // $hint
    return 0;
}""",
    CompilerLanguage.CPP to """#include <iostream>
using namespace std;
// $title
int main() {
    // $hint
    return 0;
}""",
    CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    // $title
    public static void main(String[] args) {
        // $hint
    }
}""",
    CompilerLanguage.PYTHON to """# $title
import sys
# $hint
"""
  )

  val problems: List<DsaPracticeProblem> = listOf(
    // ================= QUEUE (3) =================
    DsaPracticeProblem(
      id = "dsa_p17",
      number = 17,
      title = "Implement queue",
      category = DsaPracticeCategory.QUEUE,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Read M operations (`ENQ X`, `DEQ`, `FRONT`) and print dequeued/front elements (`EMPTY` when empty).",
      sampleInput = "5\nENQ 10\nENQ 20\nFRONT\nDEQ\nDEQ",
      expectedOutput = "10\n10\n20",
      testCases = listOf(
        DsaTestCase("FIFO order", "5\nENQ 10\nENQ 20\nFRONT\nDEQ\nDEQ", "10\n10\n20"),
        DsaTestCase("Empty check", "3\nDEQ\nENQ 55\nFRONT", "EMPTY\n55")
      ),
      starterCodeByLanguage = starterTemplate("Implement queue", "Track front and rear indices on an array"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <string.h>
int main() {
    int m, q[1000], front = 0, rear = 0, x; char op[16];
    scanf("%d", &m);
    while (m--) {
        scanf("%s", op);
        if (strcmp(op, "ENQ") == 0) { scanf("%d", &x); q[rear++] = x; }
        else if (strcmp(op, "DEQ") == 0) { printf(front == rear ? "EMPTY\n" : "%d\n", q[front]); if (front < rear) front++; }
        else if (strcmp(op, "FRONT") == 0) { if (front == rear) printf("EMPTY\n"); else printf("%d\n", q[front]); }
    }
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <queue>
using namespace std;
int main() {
    int m, x; string op; queue<int> q;
    cin >> m;
    while (m--) {
        cin >> op;
        if (op == "ENQ") { cin >> x; q.push(x); }
        else if (op == "DEQ") { if (q.empty()) cout << "EMPTY\n"; else { cout << q.front() << "\n"; q.pop(); } }
        else if (op == "FRONT") { if (q.empty()) cout << "EMPTY\n"; else cout << q.front() << "\n"; }
    }
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int m = sc.nextInt();
        ArrayDeque<Integer> q = new ArrayDeque<>();
        while (m-- > 0) {
            String op = sc.next();
            if (op.equals("ENQ")) q.offer(sc.nextInt());
            else if (op.equals("DEQ")) System.out.println(q.isEmpty() ? "EMPTY" : q.poll());
            else if (op.equals("FRONT")) System.out.println(q.isEmpty() ? "EMPTY" : q.peek());
        }
    }
}""",
        CompilerLanguage.PYTHON to """from collections import deque
m = int(input())
q = deque()
for _ in range(m):
    parts = input().split()
    if parts[0] == "ENQ":
        q.append(int(parts[1]))
    elif parts[0] == "DEQ":
        print(q.popleft() if q else "EMPTY")
    elif parts[0] == "FRONT":
        print(q[0] if q else "EMPTY")"""
      ),
      explanation = "FIFO guarantees items leave strictly in arrival order; front peek and dequeue both operate in O(1)."
    ),

    DsaPracticeProblem(
      id = "dsa_p18",
      number = 18,
      title = "Circular queue",
      category = DsaPracticeCategory.QUEUE,
      difficulty = DsaDifficulty.INTERMEDIATE,
      description = "Implement a fixed-capacity K circular queue. Read K and M commands (`ENQ X`, `DEQ`). Print `FULL` when full, `EMPTY` when empty, or the dequeued value, then print remaining items.",
      sampleInput = "3 5\nENQ 10\nENQ 20\nENQ 30\nENQ 40\nDEQ",
      expectedOutput = "FULL\n10\nQueue: 20 30",
      testCases = listOf(
        DsaTestCase("Wrap & Full", "3 5\nENQ 10\nENQ 20\nENQ 30\nENQ 40\nDEQ", "FULL\n10\nQueue: 20 30"),
        DsaTestCase("Wrap around", "2 4\nENQ 5\nDEQ\nENQ 6\nENQ 7", "5\nQueue: 6 7")
      ),
      starterCodeByLanguage = starterTemplate("Circular queue", "Wrap rear = (rear + 1) % cap and front = (front + 1) % cap"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <string.h>
int main() {
    int cap, m, x; scanf("%d %d", &cap, &m);
    int q[1000], front = 0, rear = 0, size = 0; char op[16];
    while (m--) {
        scanf("%s", op);
        if (strcmp(op, "ENQ") == 0) {
            scanf("%d", &x);
            if (size == cap) printf("FULL\n");
            else { q[rear] = x; rear = (rear + 1) % cap; size++; }
        } else {
            if (size == 0) printf("EMPTY\n");
            else { printf("%d\n", q[front]); front = (front + 1) % cap; size--; }
        }
    }
    printf("Queue:");
    for (int i = 0; i < size; i++) printf(" %d", q[(front + i) % cap]);
    printf("\n");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <vector>
using namespace std;
int main() {
    int cap, m, x; cin >> cap >> m;
    vector<int> q(cap); int front = 0, rear = 0, size = 0; string op;
    while (m--) {
        cin >> op;
        if (op == "ENQ") {
            cin >> x;
            if (size == cap) cout << "FULL\n";
            else { q[rear] = x; rear = (rear + 1) % cap; size++; }
        } else {
            if (size == 0) cout << "EMPTY\n";
            else { cout << q[front] << "\n"; front = (front + 1) % cap; size--; }
        }
    }
    cout << "Queue:";
    for (int i = 0; i < size; i++) cout << " " << q[(front + i) % cap];
    cout << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int cap = sc.nextInt(), m = sc.nextInt();
        int[] q = new int[cap];
        int front = 0, rear = 0, size = 0;
        while (m-- > 0) {
            String op = sc.next();
            if (op.equals("ENQ")) {
                int x = sc.nextInt();
                if (size == cap) System.out.println("FULL");
                else { q[rear] = x; rear = (rear + 1) % cap; size++; }
            } else {
                if (size == 0) System.out.println("EMPTY");
                else { System.out.println(q[front]); front = (front + 1) % cap; size--; }
            }
        }
        StringBuilder sb = new StringBuilder("Queue:");
        for (int i = 0; i < size; i++) sb.append(" ").append(q[(front + i) % cap]);
        System.out.println(sb);
    }
}""",
        CompilerLanguage.PYTHON to """cap, m = map(int, input().split())
q = [0] * cap
front = rear = size = 0
for _ in range(m):
    parts = input().split()
    if parts[0] == "ENQ":
        if size == cap: print("FULL")
        else: q[rear] = int(parts[1]); rear = (rear + 1) % cap; size += 1
    else:
        if size == 0: print("EMPTY")
        else: print(q[front]); front = (front + 1) % cap; size -= 1
items = [str(q[(front + i) % cap]) for i in range(size)]
print("Queue: " + " ".join(items))"""
      ),
      explanation = "Modulo wrap-around `(index + 1) % cap` reuses empty front slots immediately without shifting elements."
    ),

    DsaPracticeProblem(
      id = "dsa_p19",
      number = 19,
      title = "Enqueue and Dequeue",
      category = DsaPracticeCategory.QUEUE,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Enqueue N values, dequeue K items from the front, and display both dequeued and remaining items.",
      sampleInput = "4\n100 200 300 400\n2",
      expectedOutput = "Dequeued: 100 200\nRemaining: 300 400",
      testCases = listOf(
        DsaTestCase("Dequeue 2 of 4", "4\n100 200 300 400\n2", "Dequeued: 100 200\nRemaining: 300 400"),
        DsaTestCase("Dequeue 1", "3\n7 8 9\n1", "Dequeued: 7\nRemaining: 8 9")
      ),
      starterCodeByLanguage = starterTemplate("Enqueue and Dequeue", "Observe FIFO order from front to rear"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
int main() {
    int n, k, q[1000]; scanf("%d", &n);
    for (int i = 0; i < n; i++) scanf("%d", &q[i]);
    scanf("%d", &k);
    int front = 0;
    printf("Dequeued:");
    for (int i = 0; i < k && front < n; i++) printf(" %d", q[front++]);
    printf("\nRemaining:");
    while (front < n) printf(" %d", q[front++]);
    printf("\n");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <queue>
using namespace std;
int main() {
    int n, k, x; cin >> n;
    queue<int> q;
    for (int i = 0; i < n; i++) { cin >> x; q.push(x); }
    cin >> k;
    cout << "Dequeued:";
    for (int i = 0; i < k && !q.empty(); i++) { cout << " " << q.front(); q.pop(); }
    cout << "\nRemaining:";
    while (!q.empty()) { cout << " " << q.front(); q.pop(); }
    cout << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        ArrayDeque<Integer> q = new ArrayDeque<>();
        for (int i = 0; i < n; i++) q.offer(sc.nextInt());
        int k = sc.nextInt();
        StringBuilder d = new StringBuilder("Dequeued:");
        for (int i = 0; i < k && !q.isEmpty(); i++) d.append(" ").append(q.poll());
        StringBuilder r = new StringBuilder("Remaining:");
        while (!q.isEmpty()) r.append(" ").append(q.poll());
        System.out.println(d);
        System.out.println(r);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
from collections import deque
nums = list(map(int, sys.stdin.read().split()))
n, vals, k = nums[0], nums[1:1 + nums[0]], nums[1 + nums[0]]
q = deque(vals)
deq = [str(q.popleft()) for _ in range(min(k, len(q)))]
rem = [str(q.popleft()) for _ in range(len(q))]
print("Dequeued: " + " ".join(deq))
print("Remaining: " + " ".join(rem))"""
      ),
      explanation = "Unlike a stack, the earliest enqueued items (`100`, `200`) leave first (FIFO)."
    ),

    // ================= TREES (3) =================
    DsaPracticeProblem(
      id = "dsa_p20",
      number = 20,
      title = "Tree traversal",
      category = DsaPracticeCategory.TREES,
      difficulty = DsaDifficulty.INTERMEDIATE,
      description = "Given N level-order values (`-1` means NULL) of a binary tree, print Preorder, Inorder, and Postorder traversals.",
      sampleInput = "7\n1 2 3 4 5 6 7",
      expectedOutput = "Preorder: 1 2 4 5 3 6 7\nInorder: 4 2 5 1 6 3 7\nPostorder: 4 5 2 6 7 3 1",
      testCases = listOf(
        DsaTestCase("Complete tree", "7\n1 2 3 4 5 6 7", "Preorder: 1 2 4 5 3 6 7\nInorder: 4 2 5 1 6 3 7\nPostorder: 4 5 2 6 7 3 1"),
        DsaTestCase("With null child", "5\n10 5 20 -1 8", "Preorder: 10 5 8 20\nInorder: 5 8 10 20\nPostorder: 8 5 20 10")
      ),
      starterCodeByLanguage = starterTemplate("Binary Tree Traversals", "Use 2*i+1 and 2*i+2 indices or Node pointers"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
int a[1000], n;
void pre(int i) { if (i>=n||a[i]==-1) return; printf(" %d", a[i]); pre(2*i+1); pre(2*i+2); }
void ino(int i) { if (i>=n||a[i]==-1) return; ino(2*i+1); printf(" %d", a[i]); ino(2*i+2); }
void post(int i) { if (i>=n||a[i]==-1) return; post(2*i+1); post(2*i+2); printf(" %d", a[i]); }
int main() {
    scanf("%d", &n);
    for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    printf("Preorder:"); pre(0); printf("\nInorder:"); ino(0); printf("\nPostorder:"); post(0); printf("\n");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <vector>
using namespace std;
void pre(const vector<int>& a, int i) { if (i>=(int)a.size()||a[i]==-1) return; cout<<" "<<a[i]; pre(a,2*i+1); pre(a,2*i+2); }
void ino(const vector<int>& a, int i) { if (i>=(int)a.size()||a[i]==-1) return; ino(a,2*i+1); cout<<" "<<a[i]; ino(a,2*i+2); }
void post(const vector<int>& a, int i) { if (i>=(int)a.size()||a[i]==-1) return; post(a,2*i+1); post(a,2*i+2); cout<<" "<<a[i]; }
int main() {
    int n; cin >> n; vector<int> a(n);
    for (int i = 0; i < n; i++) cin >> a[i];
    cout << "Preorder:"; pre(a,0); cout << "\nInorder:"; ino(a,0); cout << "\nPostorder:"; post(a,0); cout << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    static void pre(int[] a, int i, StringBuilder sb) { if (i>=a.length||a[i]==-1) return; sb.append(" ").append(a[i]); pre(a,2*i+1,sb); pre(a,2*i+2,sb); }
    static void ino(int[] a, int i, StringBuilder sb) { if (i>=a.length||a[i]==-1) return; ino(a,2*i+1,sb); sb.append(" ").append(a[i]); ino(a,2*i+2,sb); }
    static void post(int[] a, int i, StringBuilder sb) { if (i>=a.length||a[i]==-1) return; post(a,2*i+1,sb); post(a,2*i+2,sb); sb.append(" ").append(a[i]); }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        StringBuilder s1=new StringBuilder("Preorder:"), s2=new StringBuilder("Inorder:"), s3=new StringBuilder("Postorder:");
        pre(a,0,s1); ino(a,0,s2); post(a,0,s3);
        System.out.println(s1); System.out.println(s2); System.out.println(s3);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
nums = list(map(int, sys.stdin.read().split()))
n, a = nums[0], nums[1:1 + nums[0]]
def walk(i, p, ino, post):
    if i >= n or a[i] == -1: return
    p.append(str(a[i])); walk(2*i+1, p, ino, post); ino.append(str(a[i])); walk(2*i+2, p, ino, post); post.append(str(a[i]))
p, ino, post = [], [], []
walk(0, p, ino, post)
print("Preorder: " + " ".join(p))
print("Inorder: " + " ".join(ino))
print("Postorder: " + " ".join(post))"""
      ),
      explanation = "Children of index `i` sit at `2*i + 1` (left) and `2*i + 2` (right), letting recursive DFS generate Preorder (Root-L-R), Inorder (L-Root-R), and Postorder (L-R-Root) in O(N)."
    ),

    DsaPracticeProblem(
      id = "dsa_p21",
      number = 21,
      title = "Calculate tree height",
      category = DsaPracticeCategory.TREES,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Given N level-order node values (`-1` for NULL), compute the maximum height (number of nodes along longest root-to-leaf path).",
      sampleInput = "7\n1 2 3 4 -1 -1 -1",
      expectedOutput = "3",
      testCases = listOf(
        DsaTestCase("Height 3", "7\n1 2 3 4 -1 -1 -1", "3"),
        DsaTestCase("Single node", "1\n10", "1")
      ),
      starterCodeByLanguage = starterTemplate("Calculate tree height", "height(i) = 1 + max(height(left), height(right))"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
int a[1000], n;
int height(int i) {
    if (i >= n || a[i] == -1) return 0;
    int l = height(2*i + 1), r = height(2*i + 2);
    return 1 + (l > r ? l : r);
}
int main() {
    scanf("%d", &n);
    for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    printf("%d\n", height(0));
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <vector>
#include <algorithm>
using namespace std;
int height(const vector<int>& a, int i) {
    if (i >= (int)a.size() || a[i] == -1) return 0;
    return 1 + max(height(a, 2*i + 1), height(a, 2*i + 2));
}
int main() {
    int n; cin >> n; vector<int> a(n);
    for (int i = 0; i < n; i++) cin >> a[i];
    cout << height(a, 0) << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    static int height(int[] a, int i) {
        if (i >= a.length || a[i] == -1) return 0;
        return 1 + Math.max(height(a, 2*i + 1), height(a, 2*i + 2));
    }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        System.out.println(height(a, 0));
    }
}""",
        CompilerLanguage.PYTHON to """import sys
nums = list(map(int, sys.stdin.read().split()))
n, a = nums[0], nums[1:1 + nums[0]]
def height(i):
    if i >= n or a[i] == -1: return 0
    return 1 + max(height(2*i + 1), height(2*i + 2))
print(height(0))"""
      ),
      explanation = "Postorder recursion calculates left and right subtree heights first and adds 1 for the current root in O(N) time."
    ),

    DsaPracticeProblem(
      id = "dsa_p22",
      number = 22,
      title = "Count nodes",
      category = DsaPracticeCategory.TREES,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Given N level-order entries (`-1` indicates absent NULL slots), recursively count all valid nodes in the binary tree.",
      sampleInput = "7\n10 20 30 40 -1 50 -1",
      expectedOutput = "5",
      testCases = listOf(
        DsaTestCase("Sparse tree", "7\n10 20 30 40 -1 50 -1", "5"),
        DsaTestCase("Full 7 nodes", "7\n1 2 3 4 5 6 7", "7")
      ),
      starterCodeByLanguage = starterTemplate("Count nodes in binary tree", "count(i) = 1 + count(left) + count(right)"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
int a[1000], n;
int countNodes(int i) {
    if (i >= n || a[i] == -1) return 0;
    return 1 + countNodes(2*i + 1) + countNodes(2*i + 2);
}
int main() {
    scanf("%d", &n);
    for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    printf("%d\n", countNodes(0));
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <vector>
using namespace std;
int countNodes(const vector<int>& a, int i) {
    if (i >= (int)a.size() || a[i] == -1) return 0;
    return 1 + countNodes(a, 2*i + 1) + countNodes(a, 2*i + 2);
}
int main() {
    int n; cin >> n; vector<int> a(n);
    for (int i = 0; i < n; i++) cin >> a[i];
    cout << countNodes(a, 0) << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    static int countNodes(int[] a, int i) {
        if (i >= a.length || a[i] == -1) return 0;
        return 1 + countNodes(a, 2*i + 1) + countNodes(a, 2*i + 2);
    }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        System.out.println(countNodes(a, 0));
    }
}""",
        CompilerLanguage.PYTHON to """import sys
nums = list(map(int, sys.stdin.read().split()))
n, a = nums[0], nums[1:1 + nums[0]]
def count_nodes(i):
    if i >= n or a[i] == -1: return 0
    return 1 + count_nodes(2*i + 1) + count_nodes(2*i + 2)
print(count_nodes(0))"""
      ),
      explanation = "Every valid node adds `1` plus the node counts of its left and right subtrees."
    ),

    // ================= SEARCHING & SORTING (7) =================
    DsaPracticeProblem(
      id = "dsa_p23",
      number = 23,
      title = "Linear Search",
      category = DsaPracticeCategory.SEARCHING_SORTING,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Read N integers and target T. Print the 0-based index of T using Linear Search, or `-1` if absent.",
      sampleInput = "5\n14 8 29 42 17\n29",
      expectedOutput = "2",
      testCases = listOf(
        DsaTestCase("Found index 2", "5\n14 8 29 42 17\n29", "2"),
        DsaTestCase("Not found", "4\n3 6 9 12\n5", "-1")
      ),
      starterCodeByLanguage = starterTemplate("Linear Search", "Iterate 0..n-1 and return first index where arr[i] == target"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
int main() {
    int n, t, a[1000], ans = -1;
    scanf("%d", &n);
    for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    scanf("%d", &t);
    for (int i = 0; i < n; i++) if (a[i] == t) { ans = i; break; }
    printf("%d\n", ans);
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n, t, ans = -1; cin >> n;
    vector<int> a(n);
    for (int i = 0; i < n; i++) cin >> a[i];
    cin >> t;
    for (int i = 0; i < n; i++) if (a[i] == t) { ans = i; break; }
    cout << ans << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        int t = sc.nextInt(), ans = -1;
        for (int i = 0; i < n; i++) if (a[i] == t) { ans = i; break; }
        System.out.println(ans);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
nums = list(map(int, sys.stdin.read().split()))
n, arr, t = nums[0], nums[1:1 + nums[0]], nums[1 + nums[0]]
ans = -1
for i, v in enumerate(arr):
    if v == t:
        ans = i; break
print(ans)"""
      ),
      explanation = "Linear Search works on any array (even unsorted) by inspecting elements one by one in O(N) time."
    ),

    DsaPracticeProblem(
      id = "dsa_p24",
      number = 24,
      title = "Binary Search",
      category = DsaPracticeCategory.SEARCHING_SORTING,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Given N sorted integers and target T, locate T in O(log N) time using Binary Search and print its index (or `-1`).",
      sampleInput = "6\n4 9 15 23 42 58\n23",
      expectedOutput = "3",
      testCases = listOf(
        DsaTestCase("Found middle", "6\n4 9 15 23 42 58\n23", "3"),
        DsaTestCase("Absent key", "5\n1 3 5 7 9\n6", "-1")
      ),
      starterCodeByLanguage = starterTemplate("Binary Search", "Halve [low, high] using mid = low + (high - low)/2"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
int main() {
    int n, t, a[1000]; scanf("%d", &n);
    for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    scanf("%d", &t);
    int l = 0, r = n - 1, ans = -1;
    while (l <= r) {
        int m = l + (r - l) / 2;
        if (a[m] == t) { ans = m; break; }
        if (a[m] < t) l = m + 1; else r = m - 1;
    }
    printf("%d\n", ans);
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n, t; cin >> n; vector<int> a(n);
    for (int i = 0; i < n; i++) cin >> a[i];
    cin >> t;
    int l = 0, r = n - 1, ans = -1;
    while (l <= r) {
        int m = l + (r - l) / 2;
        if (a[m] == t) { ans = m; break; }
        if (a[m] < t) l = m + 1; else r = m - 1;
    }
    cout << ans << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        int t = sc.nextInt(), l = 0, r = n - 1, ans = -1;
        while (l <= r) {
            int m = l + (r - l) / 2;
            if (a[m] == t) { ans = m; break; }
            if (a[m] < t) l = m + 1; else r = m - 1;
        }
        System.out.println(ans);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
nums = list(map(int, sys.stdin.read().split()))
n, a, t = nums[0], nums[1:1 + nums[0]], nums[1 + nums[0]]
l, r, ans = 0, n - 1, -1
while l <= r:
    m = (l + r) // 2
    if a[m] == t: ans = m; break
    if a[m] < t: l = m + 1
    else: r = m - 1
print(ans)"""
      ),
      explanation = "Comparing at `mid` eliminates half of the remaining sorted range per iteration -> O(log N) time, O(1) space."
    ),

    DsaPracticeProblem(
      id = "dsa_p25",
      number = 25,
      title = "Bubble Sort",
      category = DsaPracticeCategory.SEARCHING_SORTING,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Sort N integers in ascending order using optimized Bubble Sort (with early-exit swap flag) and print the sorted array.",
      sampleInput = "5\n64 34 25 12 22",
      expectedOutput = "12 22 25 34 64",
      testCases = listOf(
        DsaTestCase("Sample sort", "5\n64 34 25 12 22", "12 22 25 34 64"),
        DsaTestCase("Reverse sorted", "4\n9 7 5 1", "1 5 7 9")
      ),
      starterCodeByLanguage = starterTemplate("Bubble Sort", "Compare adjacent pairs and swap if out of order"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
int main() {
    int n, a[1000]; scanf("%d", &n);
    for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    for (int i = 0; i < n - 1; i++) {
        int swapped = 0;
        for (int j = 0; j < n - 1 - i; j++) {
            if (a[j] > a[j + 1]) { int t = a[j]; a[j] = a[j + 1]; a[j + 1] = t; swapped = 1; }
        }
        if (!swapped) break;
    }
    for (int i = 0; i < n; i++) printf("%d%s", a[i], i + 1 < n ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <vector>
#include <utility>
using namespace std;
int main() {
    int n; cin >> n; vector<int> a(n);
    for (int i = 0; i < n; i++) cin >> a[i];
    for (int i = 0; i < n - 1; i++) {
        bool swapped = false;
        for (int j = 0; j < n - 1 - i; j++) if (a[j] > a[j + 1]) { swap(a[j], a[j + 1]); swapped = true; }
        if (!swapped) break;
    }
    for (int i = 0; i < n; i++) cout << a[i] << (i + 1 < n ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        for (int i = 0; i < n - 1; i++) {
            boolean swapped = false;
            for (int j = 0; j < n - 1 - i; j++) if (a[j] > a[j + 1]) { int t = a[j]; a[j] = a[j + 1]; a[j + 1] = t; swapped = true; }
            if (!swapped) break;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) { if (i > 0) sb.append(" "); sb.append(a[i]); }
        System.out.println(sb);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
nums = list(map(int, sys.stdin.read().split()))
n, a = nums[0], nums[1:1 + nums[0]]
for i in range(n - 1):
    swapped = False
    for j in range(n - 1 - i):
        if a[j] > a[j + 1]:
            a[j], a[j + 1] = a[j + 1], a[j]; swapped = True
    if not swapped: break
print(*a)"""
      ),
      explanation = "Each pass bubbles the largest unsorted item to the end. Early-exit flag improves already-sorted best case to O(N)."
    ),

    DsaPracticeProblem(
      id = "dsa_p26",
      number = 26,
      title = "Selection Sort",
      category = DsaPracticeCategory.SEARCHING_SORTING,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Sort N integers by repeatedly finding the minimum element in the unsorted suffix and swapping it into place.",
      sampleInput = "5\n29 10 14 37 13",
      expectedOutput = "10 13 14 29 37",
      testCases = listOf(
        DsaTestCase("Sample sort", "5\n29 10 14 37 13", "10 13 14 29 37"),
        DsaTestCase("Duplicates", "5\n4 2 4 1 3", "1 2 3 4 4")
      ),
      starterCodeByLanguage = starterTemplate("Selection Sort", "Find minIdx in [i..n-1] and swap with i"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
int main() {
    int n, a[1000]; scanf("%d", &n);
    for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    for (int i = 0; i < n - 1; i++) {
        int m = i;
        for (int j = i + 1; j < n; j++) if (a[j] < a[m]) m = j;
        int t = a[i]; a[i] = a[m]; a[m] = t;
    }
    for (int i = 0; i < n; i++) printf("%d%s", a[i], i + 1 < n ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <vector>
#include <utility>
using namespace std;
int main() {
    int n; cin >> n; vector<int> a(n);
    for (int i = 0; i < n; i++) cin >> a[i];
    for (int i = 0; i < n - 1; i++) {
        int m = i;
        for (int j = i + 1; j < n; j++) if (a[j] < a[m]) m = j;
        swap(a[i], a[m]);
    }
    for (int i = 0; i < n; i++) cout << a[i] << (i + 1 < n ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        for (int i = 0; i < n - 1; i++) {
            int m = i;
            for (int j = i + 1; j < n; j++) if (a[j] < a[m]) m = j;
            int t = a[i]; a[i] = a[m]; a[m] = t;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) { if (i > 0) sb.append(" "); sb.append(a[i]); }
        System.out.println(sb);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
nums = list(map(int, sys.stdin.read().split()))
n, a = nums[0], nums[1:1 + nums[0]]
for i in range(n - 1):
    m = i
    for j in range(i + 1, n):
        if a[j] < a[m]: m = j
    a[i], a[m] = a[m], a[i]
print(*a)"""
      ),
      explanation = "Selection Sort minimizes total writes (at most N-1 swaps) while running in O(N^2) time and O(1) extra space."
    ),

    DsaPracticeProblem(
      id = "dsa_p27",
      number = 27,
      title = "Insertion Sort",
      category = DsaPracticeCategory.SEARCHING_SORTING,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Sort N integers using Insertion Sort by inserting each key into its sorted left prefix.",
      sampleInput = "5\n12 11 13 5 6",
      expectedOutput = "5 6 11 12 13",
      testCases = listOf(
        DsaTestCase("Sample sort", "5\n12 11 13 5 6", "5 6 11 12 13"),
        DsaTestCase("Nearly sorted", "5\n1 2 4 3 5", "1 2 3 4 5")
      ),
      starterCodeByLanguage = starterTemplate("Insertion Sort", "Shift elements > key one step right"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
int main() {
    int n, a[1000]; scanf("%d", &n);
    for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    for (int i = 1; i < n; i++) {
        int key = a[i], j = i - 1;
        while (j >= 0 && a[j] > key) { a[j + 1] = a[j]; j--; }
        a[j + 1] = key;
    }
    for (int i = 0; i < n; i++) printf("%d%s", a[i], i + 1 < n ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <vector>
using namespace std;
int main() {
    int n; cin >> n; vector<int> a(n);
    for (int i = 0; i < n; i++) cin >> a[i];
    for (int i = 1; i < n; i++) {
        int key = a[i], j = i - 1;
        while (j >= 0 && a[j] > key) { a[j + 1] = a[j]; j--; }
        a[j + 1] = key;
    }
    for (int i = 0; i < n; i++) cout << a[i] << (i + 1 < n ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        for (int i = 1; i < n; i++) {
            int key = a[i], j = i - 1;
            while (j >= 0 && a[j] > key) { a[j + 1] = a[j]; j--; }
            a[j + 1] = key;
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) { if (i > 0) sb.append(" "); sb.append(a[i]); }
        System.out.println(sb);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
nums = list(map(int, sys.stdin.read().split()))
n, a = nums[0], nums[1:1 + nums[0]]
for i in range(1, n):
    key = a[i]; j = i - 1
    while j >= 0 and a[j] > key:
        a[j + 1] = a[j]; j -= 1
    a[j + 1] = key
print(*a)"""
      ),
      explanation = "Insertion Sort is adaptive (O(N) on nearly-sorted arrays) and stable, which is why Timsort/Introsort switch to it for small subarrays."
    ),

    DsaPracticeProblem(
      id = "dsa_p28",
      number = 28,
      title = "Merge Sort",
      category = DsaPracticeCategory.SEARCHING_SORTING,
      difficulty = DsaDifficulty.ADVANCED,
      description = "Sort N integers using divide-and-conquer Merge Sort in guaranteed O(N log N) time.",
      sampleInput = "6\n38 27 43 3 9 82",
      expectedOutput = "3 9 27 38 43 82",
      testCases = listOf(
        DsaTestCase("Six integers", "6\n38 27 43 3 9 82", "3 9 27 38 43 82"),
        DsaTestCase("Negatives included", "5\n-5 12 0 -2 7", "-5 -2 0 7 12")
      ),
      starterCodeByLanguage = starterTemplate("Merge Sort", "Divide array at mid, sort halves recursively, then merge"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
void merge(int a[], int l, int m, int r) {
    int tmp[1000], i = l, j = m + 1, k = 0;
    while (i <= m && j <= r) tmp[k++] = (a[i] <= a[j]) ? a[i++] : a[j++];
    while (i <= m) tmp[k++] = a[i++];
    while (j <= r) tmp[k++] = a[j++];
    for (int t = 0; t < k; t++) a[l + t] = tmp[t];
}
void ms(int a[], int l, int r) {
    if (l >= r) return;
    int m = (l + r) / 2;
    ms(a, l, m); ms(a, m + 1, r); merge(a, l, m, r);
}
int main() {
    int n, a[1000]; scanf("%d", &n);
    for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    ms(a, 0, n - 1);
    for (int i = 0; i < n; i++) printf("%d%s", a[i], i + 1 < n ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <vector>
using namespace std;
void ms(vector<int>& a, int l, int r) {
    if (l >= r) return;
    int m = (l + r) / 2;
    ms(a, l, m); ms(a, m + 1, r);
    vector<int> tmp; int i = l, j = m + 1;
    while (i <= m && j <= r) tmp.push_back(a[i] <= a[j] ? a[i++] : a[j++]);
    while (i <= m) tmp.push_back(a[i++]);
    while (j <= r) tmp.push_back(a[j++]);
    for (int k = 0; k < (int)tmp.size(); k++) a[l + k] = tmp[k];
}
int main() {
    int n; cin >> n; vector<int> a(n);
    for (int i = 0; i < n; i++) cin >> a[i];
    ms(a, 0, n - 1);
    for (int i = 0; i < n; i++) cout << a[i] << (i + 1 < n ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    static void ms(int[] a, int l, int r) {
        if (l >= r) return;
        int m = (l + r) / 2;
        ms(a, l, m); ms(a, m + 1, r);
        int[] tmp = new int[r - l + 1]; int i = l, j = m + 1, k = 0;
        while (i <= m && j <= r) tmp[k++] = (a[i] <= a[j]) ? a[i++] : a[j++];
        while (i <= m) tmp[k++] = a[i++];
        while (j <= r) tmp[k++] = a[j++];
        System.arraycopy(tmp, 0, a, l, tmp.length);
    }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        ms(a, 0, n - 1);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) { if (i > 0) sb.append(" "); sb.append(a[i]); }
        System.out.println(sb);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
nums = list(map(int, sys.stdin.read().split()))
a = nums[1:1 + nums[0]]
def ms(arr):
    if len(arr) <= 1: return arr
    m = len(arr) // 2
    L, R = ms(arr[:m]), ms(arr[m:])
    res, i, j = [], 0, 0
    while i < len(L) and j < len(R):
        if L[i] <= R[j]: res.append(L[i]); i += 1
        else: res.append(R[j]); j += 1
    return res + L[i:] + R[j:]
print(*ms(a))"""
      ),
      explanation = "Merge Sort guarantees O(N log N) time in best, average, and worst cases at the cost of O(N) auxiliary merge space."
    ),

    DsaPracticeProblem(
      id = "dsa_p29",
      number = 29,
      title = "Quick Sort",
      category = DsaPracticeCategory.SEARCHING_SORTING,
      difficulty = DsaDifficulty.ADVANCED,
      description = "Sort N integers in-place using Quick Sort (Lomuto partition around pivot) and print the sorted array.",
      sampleInput = "6\n10 7 8 9 1 5",
      expectedOutput = "1 5 7 8 9 10",
      testCases = listOf(
        DsaTestCase("Sample sort", "6\n10 7 8 9 1 5", "1 5 7 8 9 10"),
        DsaTestCase("Mixed duplicates", "5\n8 3 8 1 2", "1 2 3 8 8")
      ),
      starterCodeByLanguage = starterTemplate("Quick Sort", "Partition around pivot and recursively sort left/right subarrays"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
void swap(int* a, int* b) { int t = *a; *a = *b; *b = t; }
int part(int a[], int l, int r) {
    int p = a[r], i = l - 1;
    for (int j = l; j < r; j++) if (a[j] <= p) swap(&a[++i], &a[j]);
    swap(&a[i + 1], &a[r]);
    return i + 1;
}
void qs(int a[], int l, int r) { if (l < r) { int p = part(a, l, r); qs(a, l, p - 1); qs(a, p + 1, r); } }
int main() {
    int n, a[1000]; scanf("%d", &n);
    for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    qs(a, 0, n - 1);
    for (int i = 0; i < n; i++) printf("%d%s", a[i], i + 1 < n ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <vector>
#include <utility>
using namespace std;
int part(vector<int>& a, int l, int r) {
    int p = a[r], i = l - 1;
    for (int j = l; j < r; j++) if (a[j] <= p) swap(a[++i], a[j]);
    swap(a[i + 1], a[r]);
    return i + 1;
}
void qs(vector<int>& a, int l, int r) { if (l < r) { int p = part(a, l, r); qs(a, l, p - 1); qs(a, p + 1, r); } }
int main() {
    int n; cin >> n; vector<int> a(n);
    for (int i = 0; i < n; i++) cin >> a[i];
    qs(a, 0, n - 1);
    for (int i = 0; i < n; i++) cout << a[i] << (i + 1 < n ? " " : "\n");
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    static int part(int[] a, int l, int r) {
        int p = a[r], i = l - 1;
        for (int j = l; j < r; j++) if (a[j] <= p) { i++; int t = a[i]; a[i] = a[j]; a[j] = t; }
        int t = a[i + 1]; a[i + 1] = a[r]; a[r] = t;
        return i + 1;
    }
    static void qs(int[] a, int l, int r) { if (l < r) { int p = part(a, l, r); qs(a, l, p - 1); qs(a, p + 1, r); } }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt(); int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        qs(a, 0, n - 1);
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) { if (i > 0) sb.append(" "); sb.append(a[i]); }
        System.out.println(sb);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
nums = list(map(int, sys.stdin.read().split()))
a = nums[1:1 + nums[0]]
def qs(arr, l, r):
    if l >= r: return
    p, i = arr[r], l - 1
    for j in range(l, r):
        if arr[j] <= p:
            i += 1; arr[i], arr[j] = arr[j], arr[i]
    arr[i + 1], arr[r] = arr[r], arr[i + 1]
    qs(arr, l, i); qs(arr, i + 2, r)
qs(a, 0, len(a) - 1)
print(*a)"""
      ),
      explanation = "Quick Sort places the pivot into its permanent sorted index in O(N) and recurses in-place, giving O(N log N) average time and O(log N) stack space."
    ),

    // ================= GRAPHS (3) =================
    DsaPracticeProblem(
      id = "dsa_p30",
      number = 30,
      title = "Graph Adjacency List",
      category = DsaPracticeCategory.GRAPHS,
      difficulty = DsaDifficulty.BEGINNER,
      description = "Read V vertex count and E undirected edges (e.g., A B), build an Adjacency List, and print each node as `A -> B C` to generate its Graph diagram.",
      sampleInput = "4 4\nA B\nA C\nB D\nC D",
      expectedOutput = "A -> B C\nB -> A D\nC -> A D\nD -> B C",
      testCases = listOf(
        DsaTestCase("Cycle A-B-D-C", "4 4\nA B\nA C\nB D\nC D", "A -> B C\nB -> A D\nC -> A D\nD -> B C"),
        DsaTestCase("Disconnected pairs", "4 2\nA B\nC D", "A -> B\nB -> A\nC -> D\nD -> C")
      ),
      starterCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
// Graph Adjacency List (print lines as: A -> B C)
int main() {
    int v, e;
    if (scanf("%d %d", &v, &e) != 2) return 0;
    // Build adjacency list and print A -> neighbors
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <vector>
#include <string>
using namespace std;
// Graph Adjacency List (print lines as: A -> B C)
int main() {
    int v, e;
    cin >> v >> e;
    // Build adjacency list and print each vertex row
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int v = sc.nextInt(), e = sc.nextInt();
        // Build LinkedHashMap adjacency list and print A -> B C
    }
}""",
        CompilerLanguage.PYTHON to """# Graph Adjacency List (print lines as: A -> B C)
import sys
tokens = sys.stdin.read().split()
# Parse v, e and edges, then print each vertex as: A -> B C
"""
      ),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <string.h>
int main() {
    int v, e;
    if (scanf("%d %d", &v, &e) != 2) return 0;
    char nodes[40][16];
    int adj[40][40], deg[40] = {0}, nCount = 0;
    for (int i = 0; i < e; i++) {
        char a[16], b[16];
        scanf("%15s %15s", a, b);
        int ia = -1, ib = -1;
        for (int k = 0; k < nCount; k++) {
            if (strcmp(nodes[k], a) == 0) ia = k;
            if (strcmp(nodes[k], b) == 0) ib = k;
        }
        if (ia == -1) { strcpy(nodes[nCount], a); ia = nCount++; }
        if (ib == -1) { strcpy(nodes[nCount], b); ib = nCount++; }
        adj[ia][deg[ia]++] = ib;
        adj[ib][deg[ib]++] = ia;
    }
    for (int i = 0; i < nCount; i++) {
        printf("%s ->", nodes[i]);
        if (deg[i] == 0) printf(" None");
        else for (int j = 0; j < deg[i]; j++) printf(" %s", nodes[adj[i][j]]);
        printf("\n");
    }
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <map>
#include <vector>
#include <string>
using namespace std;
int main() {
    int v, e;
    if (!(cin >> v >> e)) return 0;
    map<string, vector<string>> adj;
    for (int i = 0; i < e; i++) {
        string a, b; cin >> a >> b;
        adj[a].push_back(b);
        adj[b].push_back(a);
    }
    for (auto& kv : adj) {
        cout << kv.first << " ->";
        for (const string& nbr : kv.second) cout << " " << nbr;
        cout << "\n";
    }
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int v = sc.nextInt(), e = sc.nextInt();
        Map<String, List<String>> adj = new TreeMap<>();
        for (int i = 0; i < e; i++) {
            String a = sc.next(), b = sc.next();
            adj.computeIfAbsent(a, k -> new ArrayList<>()).add(b);
            adj.computeIfAbsent(b, k -> new ArrayList<>()).add(a);
        }
        for (Map.Entry<String, List<String>> entry : adj.entrySet()) {
            System.out.println(entry.getKey() + " -> " + String.join(" ", entry.getValue()));
        }
    }
}""",
        CompilerLanguage.PYTHON to """import sys
from collections import defaultdict
tokens = sys.stdin.read().split()
if len(tokens) >= 2:
    v, e = int(tokens[0]), int(tokens[1])
    adj = defaultdict(list)
    idx = 2
    for _ in range(e):
        a, b = tokens[idx], tokens[idx + 1]
        idx += 2
        adj[a].append(b)
        adj[b].append(a)
    for node in sorted(adj.keys()):
        print(f"{node} -> {' '.join(adj[node])}")"""
      ),
      explanation = "Each undirected edge (u, v) adds v to adj[u] and u to adj[v] using O(V + E) space. Printing `A -> B C` lets PBrain plot all circular nodes and undirected edges automatically."
    ),

    DsaPracticeProblem(
      id = "dsa_p31",
      number = 31,
      title = "Directed Graph Edges",
      category = DsaPracticeCategory.GRAPHS,
      difficulty = DsaDifficulty.INTERMEDIATE,
      description = "Read V and E directed edges (u -> v) and print every vertex's outgoing adjacency list (`None` if out-degree is zero).",
      sampleInput = "4 4\nA B\nA C\nB D\nD A",
      expectedOutput = "A -> B C\nB -> D\nC -> None\nD -> A",
      testCases = listOf(
        DsaTestCase("Directed cycle + sink", "4 4\nA B\nA C\nB D\nD A", "A -> B C\nB -> D\nC -> None\nD -> A"),
        DsaTestCase("Linear chain DAG", "3 2\nX Y\nY Z", "X -> Y\nY -> Z\nZ -> None")
      ),
      starterCodeByLanguage = starterTemplate("Directed Graph Edges", "Record u -> v only and print None when adj[u] is empty"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <string.h>
int main() {
    int v, e;
    if (scanf("%d %d", &v, &e) != 2) return 0;
    char nodes[40][16];
    int adj[40][40], deg[40] = {0}, nCount = 0;
    for (int i = 0; i < e; i++) {
        char a[16], b[16];
        scanf("%15s %15s", a, b);
        int ia = -1, ib = -1;
        for (int k = 0; k < nCount; k++) {
            if (strcmp(nodes[k], a) == 0) ia = k;
            if (strcmp(nodes[k], b) == 0) ib = k;
        }
        if (ia == -1) { strcpy(nodes[nCount], a); ia = nCount++; }
        if (ib == -1) { strcpy(nodes[nCount], b); ib = nCount++; }
        adj[ia][deg[ia]++] = ib;
    }
    for (int i = 0; i < nCount; i++) {
        printf("%s ->", nodes[i]);
        if (deg[i] == 0) printf(" None");
        else for (int j = 0; j < deg[i]; j++) printf(" %s", nodes[adj[i][j]]);
        printf("\n");
    }
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <map>
#include <vector>
#include <string>
using namespace std;
int main() {
    int v, e;
    if (!(cin >> v >> e)) return 0;
    map<string, vector<string>> adj;
    for (int i = 0; i < e; i++) {
        string a, b; cin >> a >> b;
        adj[a].push_back(b);
        if (!adj.count(b)) adj[b] = {};
    }
    for (auto& kv : adj) {
        cout << kv.first << " ->";
        if (kv.second.empty()) cout << " None";
        else for (const string& nbr : kv.second) cout << " " << nbr;
        cout << "\n";
    }
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int v = sc.nextInt(), e = sc.nextInt();
        Map<String, List<String>> adj = new TreeMap<>();
        for (int i = 0; i < e; i++) {
            String a = sc.next(), b = sc.next();
            adj.computeIfAbsent(a, k -> new ArrayList<>()).add(b);
            adj.putIfAbsent(b, new ArrayList<>());
        }
        for (Map.Entry<String, List<String>> entry : adj.entrySet()) {
            List<String> list = entry.getValue();
            String rhs = list.isEmpty() ? "None" : String.join(" ", list);
            System.out.println(entry.getKey() + " -> " + rhs);
        }
    }
}""",
        CompilerLanguage.PYTHON to """import sys
tokens = sys.stdin.read().split()
if len(tokens) >= 2:
    v, e = int(tokens[0]), int(tokens[1])
    adj = {}
    idx = 2
    for _ in range(e):
        a, b = tokens[idx], tokens[idx + 1]
        idx += 2
        adj.setdefault(a, []).append(b)
        adj.setdefault(b, [])
    for node in sorted(adj.keys()):
        rhs = " ".join(adj[node]) if adj[node] else "None"
        print(f"{node} -> {rhs}")"""
      ),
      explanation = "Directed graphs insert only u -> v so one-way dependencies, sink nodes (`None`), and directed cycles show clear arrowheads."
    ),

    DsaPracticeProblem(
      id = "dsa_p32",
      number = 32,
      title = "Weighted Graph List",
      category = DsaPracticeCategory.GRAPHS,
      difficulty = DsaDifficulty.INTERMEDIATE,
      description = "Read V and E directed weighted edges (`u v w`), and print each vertex as `A -> B(4) C(2)` (`None` for no outgoing edges).",
      sampleInput = "4 4\nA B 4\nA C 2\nB D 5\nC D 1",
      expectedOutput = "A -> B(4) C(2)\nB -> D(5)\nC -> D(1)\nD -> None",
      testCases = listOf(
        DsaTestCase("Weighted diamond", "4 4\nA B 4\nA C 2\nB D 5\nC D 1", "A -> B(4) C(2)\nB -> D(5)\nC -> D(1)\nD -> None"),
        DsaTestCase("Weighted path", "3 2\nP Q 7\nQ R 3", "P -> Q(7)\nQ -> R(3)\nR -> None")
      ),
      starterCodeByLanguage = starterTemplate("Weighted Graph List", "Store (neighbor, weight) pairs and print as A -> B(4)"),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <string.h>
int main() {
    int v, e;
    if (scanf("%d %d", &v, &e) != 2) return 0;
    char nodes[40][16], adjName[40][40][16];
    int adjW[40][40], deg[40] = {0}, nCount = 0;
    for (int i = 0; i < e; i++) {
        char a[16], b[16]; int w;
        scanf("%15s %15s %d", a, b, &w);
        int ia = -1, ib = -1;
        for (int k = 0; k < nCount; k++) {
            if (strcmp(nodes[k], a) == 0) ia = k;
            if (strcmp(nodes[k], b) == 0) ib = k;
        }
        if (ia == -1) { strcpy(nodes[nCount], a); ia = nCount++; }
        if (ib == -1) { strcpy(nodes[nCount], b); ib = nCount++; }
        strcpy(adjName[ia][deg[ia]], b);
        adjW[ia][deg[ia]] = w;
        deg[ia]++;
    }
    for (int i = 0; i < nCount; i++) {
        printf("%s ->", nodes[i]);
        if (deg[i] == 0) printf(" None");
        else for (int j = 0; j < deg[i]; j++) printf(" %s(%d)", adjName[i][j], adjW[i][j]);
        printf("\n");
    }
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <map>
#include <vector>
#include <string>
using namespace std;
int main() {
    int v, e;
    if (!(cin >> v >> e)) return 0;
    map<string, vector<pair<string, int>>> adj;
    for (int i = 0; i < e; i++) {
        string a, b; int w; cin >> a >> b >> w;
        adj[a].push_back({b, w});
        if (!adj.count(b)) adj[b] = {};
    }
    for (auto& kv : adj) {
        cout << kv.first << " ->";
        if (kv.second.empty()) cout << " None";
        else for (auto& p : kv.second) cout << " " << p.first << "(" << p.second << ")";
        cout << "\n";
    }
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int v = sc.nextInt(), e = sc.nextInt();
        Map<String, List<String>> adj = new TreeMap<>();
        for (int i = 0; i < e; i++) {
            String a = sc.next(), b = sc.next();
            int w = sc.nextInt();
            adj.computeIfAbsent(a, k -> new ArrayList<>()).add(b + "(" + w + ")");
            adj.putIfAbsent(b, new ArrayList<>());
        }
        for (Map.Entry<String, List<String>> entry : adj.entrySet()) {
            List<String> list = entry.getValue();
            String rhs = list.isEmpty() ? "None" : String.join(" ", list);
            System.out.println(entry.getKey() + " -> " + rhs);
        }
    }
}""",
        CompilerLanguage.PYTHON to """import sys
tokens = sys.stdin.read().split()
if len(tokens) >= 2:
    v, e = int(tokens[0]), int(tokens[1])
    adj = {}
    idx = 2
    for _ in range(e):
        a, b, w = tokens[idx], tokens[idx + 1], tokens[idx + 2]
        idx += 3
        adj.setdefault(a, []).append(f"{b}({w})")
        adj.setdefault(b, [])
    for node in sorted(adj.keys()):
        rhs = " ".join(adj[node]) if adj[node] else "None"
        print(f"{node} -> {rhs}")"""
      ),
      explanation = "Storing `(neighbor, weight)` pairs inside each vertex's adjacency list powers Dijkstra's, Bellman-Ford, and Prim's algorithms."
    ),

    // ================= ADVANCED GRAPH ALGORITHMS (33–37) =================
    DsaPracticeProblem(
      id = "dsa_p33",
      number = 33,
      title = "Dijkstra's Shortest Path",
      category = DsaPracticeCategory.GRAPHS,
      difficulty = DsaDifficulty.ADVANCED,
      description = "Read V and E directed weighted edges (`u v w`). Print the weighted adjacency list and compute shortest-path distances from the lexicographically smallest vertex using Dijkstra's algorithm.",
      sampleInput = "4 5\nA B 4\nA C 2\nC B 1\nB D 5\nC D 8",
      expectedOutput = "A -> B(4) C(2)\nB -> D(5)\nC -> B(1) D(8)\nD -> None\nALGORITHM: DIJKSTRA\nSOURCE: A\nDISTANCES: A=0 B=3 C=2 D=8",
      testCases = listOf(
        DsaTestCase(
          "Shortcut via C to B and D",
          "4 5\nA B 4\nA C 2\nC B 1\nB D 5\nC D 8",
          "A -> B(4) C(2)\nB -> D(5)\nC -> B(1) D(8)\nD -> None\nALGORITHM: DIJKSTRA\nSOURCE: A\nDISTANCES: A=0 B=3 C=2 D=8"
        ),
        DsaTestCase(
          "Three-node relaxation",
          "3 3\nA B 5\nA C 10\nB C 2",
          "A -> B(5) C(10)\nB -> C(2)\nC -> None\nALGORITHM: DIJKSTRA\nSOURCE: A\nDISTANCES: A=0 B=5 C=7"
        )
      ),
      starterCodeByLanguage = starterTemplate(
        "Dijkstra's Shortest Path",
        "Print weighted adjacency list, ALGORITHM: DIJKSTRA, SOURCE, and DISTANCES"
      ),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <string.h>
#define INF 1000000000
int main() {
    int v, e;
    if (scanf("%d %d", &v, &e) != 2) return 0;
    char nodes[40][16], edgeTo[40][40][16], edgeU[120][16], edgeV[120][16];
    int edgeW[40][40], deg[40] = {0}, wList[120], nCount = 0;
    int adjMat[40][40];
    for (int i = 0; i < 40; i++) for (int j = 0; j < 40; j++) adjMat[i][j] = INF;
    for (int i = 0; i < e; i++) {
        scanf("%15s %15s %d", edgeU[i], edgeV[i], &wList[i]);
        int iu = -1, iv = -1;
        for (int k = 0; k < nCount; k++) {
            if (strcmp(nodes[k], edgeU[i]) == 0) iu = k;
            if (strcmp(nodes[k], edgeV[i]) == 0) iv = k;
        }
        if (iu == -1) { strcpy(nodes[nCount], edgeU[i]); iu = nCount++; }
        if (iv == -1) { strcpy(nodes[nCount], edgeV[i]); iv = nCount++; }
    }
    for (int i = 0; i < nCount - 1; i++) {
        for (int j = i + 1; j < nCount; j++) {
            if (strcmp(nodes[i], nodes[j]) > 0) {
                char tmp[16]; strcpy(tmp, nodes[i]); strcpy(nodes[i], nodes[j]); strcpy(nodes[j], tmp);
            }
        }
    }
    for (int i = 0; i < e; i++) {
        int iu = -1, iv = -1;
        for (int k = 0; k < nCount; k++) {
            if (strcmp(nodes[k], edgeU[i]) == 0) iu = k;
            if (strcmp(nodes[k], edgeV[i]) == 0) iv = k;
        }
        strcpy(edgeTo[iu][deg[iu]], edgeV[i]);
        edgeW[iu][deg[iu]] = wList[i];
        deg[iu]++;
        if (wList[i] < adjMat[iu][iv]) adjMat[iu][iv] = wList[i];
    }
    for (int i = 0; i < nCount; i++) {
        printf("%s ->", nodes[i]);
        if (deg[i] == 0) printf(" None");
        else for (int j = 0; j < deg[i]; j++) printf(" %s(%d)", edgeTo[i][j], edgeW[i][j]);
        printf("\n");
    }
    int dist[40], vis[40] = {0};
    for (int i = 0; i < nCount; i++) dist[i] = INF;
    dist[0] = 0;
    for (int step = 0; step < nCount; step++) {
        int u = -1;
        for (int i = 0; i < nCount; i++) if (!vis[i] && (u == -1 || dist[i] < dist[u])) u = i;
        if (u == -1 || dist[u] == INF) break;
        vis[u] = 1;
        for (int j = 0; j < nCount; j++) {
            if (adjMat[u][j] < INF && dist[u] + adjMat[u][j] < dist[j]) {
                dist[j] = dist[u] + adjMat[u][j];
            }
        }
    }
    printf("ALGORITHM: DIJKSTRA\nSOURCE: %s\nDISTANCES:", nodes[0]);
    for (int i = 0; i < nCount; i++) printf(" %s=%d", nodes[i], dist[i]);
    printf("\n");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <map>
#include <vector>
#include <queue>
#include <string>
using namespace std;
int main() {
    int v, e;
    if (!(cin >> v >> e)) return 0;
    map<string, vector<pair<string, int>>> adj;
    for (int i = 0; i < e; i++) {
        string a, b; int w; cin >> a >> b >> w;
        adj[a].push_back({b, w});
        if (!adj.count(b)) adj[b] = {};
    }
    for (auto& kv : adj) {
        cout << kv.first << " ->";
        if (kv.second.empty()) cout << " None";
        else for (auto& p : kv.second) cout << " " << p.first << "(" << p.second << ")";
        cout << "\n";
    }
    string src = adj.begin()->first;
    const int INF = 1e9;
    map<string, int> dist;
    for (auto& kv : adj) dist[kv.first] = INF;
    dist[src] = 0;
    using P = pair<int, string>;
    priority_queue<P, vector<P>, greater<P>> pq;
    pq.push({0, src});
    while (!pq.empty()) {
        auto [d, u] = pq.top(); pq.pop();
        if (d > dist[u]) continue;
        for (auto& [nxt, w] : adj[u]) {
            if (d + w < dist[nxt]) {
                dist[nxt] = d + w;
                pq.push({dist[nxt], nxt});
            }
        }
    }
    cout << "ALGORITHM: DIJKSTRA\nSOURCE: " << src << "\nDISTANCES:";
    for (auto& kv : dist) cout << " " << kv.first << "=" << kv.second;
    cout << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int v = sc.nextInt(), e = sc.nextInt();
        TreeMap<String, List<String>> displayAdj = new TreeMap<>();
        TreeMap<String, List<Map.Entry<String, Integer>>> adj = new TreeMap<>();
        for (int i = 0; i < e; i++) {
            String a = sc.next(), b = sc.next();
            int w = sc.nextInt();
            displayAdj.computeIfAbsent(a, k -> new ArrayList<>()).add(b + "(" + w + ")");
            displayAdj.putIfAbsent(b, new ArrayList<>());
            adj.computeIfAbsent(a, k -> new ArrayList<>()).add(new AbstractMap.SimpleEntry<>(b, w));
            adj.putIfAbsent(b, new ArrayList<>());
        }
        for (Map.Entry<String, List<String>> entry : displayAdj.entrySet()) {
            List<String> list = entry.getValue();
            System.out.println(entry.getKey() + " -> " + (list.isEmpty() ? "None" : String.join(" ", list)));
        }
        String src = adj.firstKey();
        TreeMap<String, Integer> dist = new TreeMap<>();
        for (String node : adj.keySet()) dist.put(node, Integer.MAX_VALUE);
        dist.put(src, 0);
        PriorityQueue<String> pq = new PriorityQueue<>(Comparator.<String>comparingInt(dist::get).thenComparing(s -> s));
        pq.add(src);
        while (!pq.isEmpty()) {
            String u = pq.poll();
            int du = dist.get(u);
            for (Map.Entry<String, Integer> edge : adj.get(u)) {
                String nxt = edge.getKey();
                int cand = du + edge.getValue();
                if (cand < dist.get(nxt)) {
                    dist.put(nxt, cand);
                    pq.add(nxt);
                }
            }
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : dist.entrySet()) {
            sb.append(" ").append(entry.getKey()).append("=").append(entry.getValue());
        }
        System.out.println("ALGORITHM: DIJKSTRA");
        System.out.println("SOURCE: " + src);
        System.out.println("DISTANCES:" + sb);
    }
}""",
        CompilerLanguage.PYTHON to """import sys, heapq
tokens = sys.stdin.read().split()
if len(tokens) >= 2:
    v, e = int(tokens[0]), int(tokens[1])
    adj = {}
    idx = 2
    for _ in range(e):
        a, b, w = tokens[idx], tokens[idx + 1], int(tokens[idx + 2])
        idx += 3
        adj.setdefault(a, []).append((b, w))
        adj.setdefault(b, [])
    nodes = sorted(adj.keys())
    for node in nodes:
        rhs = " ".join(f"{b}({w})" for b, w in adj[node]) if adj[node] else "None"
        print(f"{node} -> {rhs}")
    src = nodes[0]
    dist = {n: 10**9 for n in nodes}
    dist[src] = 0
    pq = [(0, src)]
    while pq:
        d, u = heapq.heappop(pq)
        if d > dist[u]:
            continue
        for nxt, w in adj[u]:
            if d + w < dist[nxt]:
                dist[nxt] = d + w
                heapq.heappush(pq, (dist[nxt], nxt))
    print("ALGORITHM: DIJKSTRA")
    print(f"SOURCE: {src}")
    print("DISTANCES: " + " ".join(f"{n}={dist[n]}" for n in nodes))"""
      ),
      explanation = "Dijkstra greedily settles the closest unvisited node using a min-priority queue and relaxes outgoing edges in O((V + E) log V) time for non-negative weights."
    ),

    DsaPracticeProblem(
      id = "dsa_p34",
      number = 34,
      title = "Kruskal's Minimum Spanning Tree",
      category = DsaPracticeCategory.GRAPHS,
      difficulty = DsaDifficulty.ADVANCED,
      description = "Read V and E undirected weighted edges (`u v w`). Print each vertex's weighted adjacency list, sort edges by ascending weight using Union-Find to skip cycles, and print the accepted `MST_EDGES` and `MST_COST`.",
      sampleInput = "4 5\nA B 4\nA C 2\nB C 1\nB D 5\nC D 3",
      expectedOutput = "A -> B(4) C(2)\nB -> A(4) C(1) D(5)\nC -> A(2) B(1) D(3)\nD -> B(5) C(3)\nALGORITHM: KRUSKAL\nMST_EDGES: B-C A-C C-D\nMST_COST: 6",
      testCases = listOf(
        DsaTestCase(
          "Four-node diamond MST",
          "4 5\nA B 4\nA C 2\nB C 1\nB D 5\nC D 3",
          "A -> B(4) C(2)\nB -> A(4) C(1) D(5)\nC -> A(2) B(1) D(3)\nD -> B(5) C(3)\nALGORITHM: KRUSKAL\nMST_EDGES: B-C A-C C-D\nMST_COST: 6"
        ),
        DsaTestCase(
          "Triangle MST",
          "3 3\nX Y 7\nY Z 2\nX Z 4",
          "X -> Y(7) Z(4)\nY -> X(7) Z(2)\nZ -> Y(2) X(4)\nALGORITHM: KRUSKAL\nMST_EDGES: Y-Z X-Z\nMST_COST: 6"
        )
      ),
      starterCodeByLanguage = starterTemplate(
        "Kruskal's Minimum Spanning Tree",
        "Sort edges by weight, unite disjoint components with Union-Find, and print MST_EDGES + MST_COST"
      ),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <string.h>
typedef struct { char u[16], v[16]; int w, idx; } Edge;
int findP(int p[], int x) { return p[x] == x ? x : (p[x] = findP(p, p[x])); }
int main() {
    int v, e;
    if (scanf("%d %d", &v, &e) != 2) return 0;
    char nodes[40][16], edgeTo[40][40][16];
    int edgeW[40][40], deg[40] = {0}, nCount = 0;
    Edge edges[120];
    for (int i = 0; i < e; i++) {
        scanf("%15s %15s %d", edges[i].u, edges[i].v, &edges[i].w);
        edges[i].idx = i;
        int iu = -1, iv = -1;
        for (int k = 0; k < nCount; k++) {
            if (strcmp(nodes[k], edges[i].u) == 0) iu = k;
            if (strcmp(nodes[k], edges[i].v) == 0) iv = k;
        }
        if (iu == -1) strcpy(nodes[nCount++], edges[i].u);
        if (iv == -1) strcpy(nodes[nCount++], edges[i].v);
    }
    for (int i = 0; i < nCount - 1; i++) {
        for (int j = i + 1; j < nCount; j++) {
            if (strcmp(nodes[i], nodes[j]) > 0) {
                char tmp[16]; strcpy(tmp, nodes[i]); strcpy(nodes[i], nodes[j]); strcpy(nodes[j], tmp);
            }
        }
    }
    for (int i = 0; i < e; i++) {
        int iu = -1, iv = -1;
        for (int k = 0; k < nCount; k++) {
            if (strcmp(nodes[k], edges[i].u) == 0) iu = k;
            if (strcmp(nodes[k], edges[i].v) == 0) iv = k;
        }
        strcpy(edgeTo[iu][deg[iu]], edges[i].v); edgeW[iu][deg[iu]] = edges[i].w; deg[iu]++;
        strcpy(edgeTo[iv][deg[iv]], edges[i].u); edgeW[iv][deg[iv]] = edges[i].w; deg[iv]++;
    }
    for (int i = 0; i < nCount; i++) {
        printf("%s ->", nodes[i]);
        for (int j = 0; j < deg[i]; j++) printf(" %s(%d)", edgeTo[i][j], edgeW[i][j]);
        printf("\n");
    }
    for (int i = 0; i < e - 1; i++) {
        for (int j = i + 1; j < e; j++) {
            int cmp = edges[i].w - edges[j].w;
            if (cmp == 0) cmp = strcmp(edges[i].u, edges[j].u);
            if (cmp == 0) cmp = strcmp(edges[i].v, edges[j].v);
            if (cmp > 0) { Edge t = edges[i]; edges[i] = edges[j]; edges[j] = t; }
        }
    }
    int parent[40];
    for (int i = 0; i < nCount; i++) parent[i] = i;
    int cost = 0;
    printf("ALGORITHM: KRUSKAL\nMST_EDGES:");
    for (int i = 0; i < e; i++) {
        int iu = -1, iv = -1;
        for (int k = 0; k < nCount; k++) {
            if (strcmp(nodes[k], edges[i].u) == 0) iu = k;
            if (strcmp(nodes[k], edges[i].v) == 0) iv = k;
        }
        int ru = findP(parent, iu), rv = findP(parent, iv);
        if (ru != rv) {
            parent[ru] = rv;
            cost += edges[i].w;
            printf(" %s-%s", edges[i].u, edges[i].v);
        }
    }
    printf("\nMST_COST: %d\n", cost);
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <map>
#include <vector>
#include <algorithm>
#include <string>
using namespace std;
struct Edge { string u, v; int w; };
string findP(map<string, string>& p, const string& x) {
    return p[x] == x ? x : (p[x] = findP(p, p[x]));
}
int main() {
    int v, e;
    if (!(cin >> v >> e)) return 0;
    map<string, vector<pair<string, int>>> adj;
    vector<Edge> edges;
    for (int i = 0; i < e; i++) {
        string a, b; int w; cin >> a >> b >> w;
        adj[a].push_back({b, w});
        adj[b].push_back({a, w});
        edges.push_back({a, b, w});
    }
    for (auto& kv : adj) {
        cout << kv.first << " ->";
        for (auto& p : kv.second) cout << " " << p.first << "(" << p.second << ")";
        cout << "\n";
    }
    sort(edges.begin(), edges.end(), [](const Edge& x, const Edge& y) {
        if (x.w != y.w) return x.w < y.w;
        if (x.u != y.u) return x.u < y.u;
        return x.v < y.v;
    });
    map<string, string> parent;
    for (auto& kv : adj) parent[kv.first] = kv.first;
    int cost = 0;
    cout << "ALGORITHM: KRUSKAL\nMST_EDGES:";
    for (const auto& ed : edges) {
        string ru = findP(parent, ed.u), rv = findP(parent, ed.v);
        if (ru != rv) {
            parent[ru] = rv;
            cost += ed.w;
            cout << " " << ed.u << "-" << ed.v;
        }
    }
    cout << "\nMST_COST: " << cost << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    static String findP(Map<String, String> p, String x) {
        if (!p.get(x).equals(x)) p.put(x, findP(p, p.get(x)));
        return p.get(x);
    }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int v = sc.nextInt(), e = sc.nextInt();
        TreeMap<String, List<String>> adj = new TreeMap<>();
        List<String[]> edges = new ArrayList<>();
        for (int i = 0; i < e; i++) {
            String a = sc.next(), b = sc.next();
            int w = sc.nextInt();
            adj.computeIfAbsent(a, k -> new ArrayList<>()).add(b + "(" + w + ")");
            adj.computeIfAbsent(b, k -> new ArrayList<>()).add(a + "(" + w + ")");
            edges.add(new String[]{a, b, String.valueOf(w)});
        }
        for (Map.Entry<String, List<String>> entry : adj.entrySet()) {
            System.out.println(entry.getKey() + " -> " + String.join(" ", entry.getValue()));
        }
        edges.sort(Comparator.<String[]>comparingInt(arr -> Integer.parseInt(arr[2]))
            .thenComparing(arr -> arr[0])
            .thenComparing(arr -> arr[1]));
        Map<String, String> parent = new HashMap<>();
        for (String node : adj.keySet()) parent.put(node, node);
        int cost = 0;
        StringBuilder mst = new StringBuilder();
        for (String[] ed : edges) {
            String ru = findP(parent, ed[0]), rv = findP(parent, ed[1]);
            if (!ru.equals(rv)) {
                parent.put(ru, rv);
                cost += Integer.parseInt(ed[2]);
                mst.append(" ").append(ed[0]).append("-").append(ed[1]);
            }
        }
        System.out.println("ALGORITHM: KRUSKAL");
        System.out.println("MST_EDGES:" + mst);
        System.out.println("MST_COST: " + cost);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
tokens = sys.stdin.read().split()
if len(tokens) >= 2:
    v, e = int(tokens[0]), int(tokens[1])
    adj = {}
    edges = []
    idx = 2
    for _ in range(e):
        a, b, w = tokens[idx], tokens[idx + 1], int(tokens[idx + 2])
        idx += 3
        adj.setdefault(a, []).append(f"{b}({w})")
        adj.setdefault(b, []).append(f"{a}({w})")
        edges.append((w, a, b))
    for node in sorted(adj.keys()):
        print(f"{node} -> {' '.join(adj[node])}")
    parent = {n: n for n in adj}
    def find(x):
        while parent[x] != x:
            parent[x] = parent[parent[x]]
            x = parent[x]
        return x
    edges.sort()
    mst, cost = [], 0
    for w, a, b in edges:
        ra, rb = find(a), find(b)
        if ra != rb:
            parent[ra] = rb
            cost += w
            mst.append(f"{a}-{b}")
    print("ALGORITHM: KRUSKAL")
    print("MST_EDGES: " + " ".join(mst))
    print(f"MST_COST: {cost}")"""
      ),
      explanation = "Kruskal sorts all edges by weight in O(E log E) and uses Disjoint-Set Union (Union-Find) to greedily pick the lightest non-cycle edges."
    ),

    DsaPracticeProblem(
      id = "dsa_p35",
      number = 35,
      title = "Prim's Minimum Spanning Tree",
      category = DsaPracticeCategory.GRAPHS,
      difficulty = DsaDifficulty.ADVANCED,
      description = "Read V and E undirected weighted edges (`u v w`). Starting from the smallest vertex, grow a Minimum Spanning Tree greedily using Prim's algorithm and print the adjacency list, `MST_EDGES`, and `MST_COST`.",
      sampleInput = "4 5\nA B 4\nA C 2\nB C 1\nB D 5\nC D 3",
      expectedOutput = "A -> B(4) C(2)\nB -> A(4) C(1) D(5)\nC -> A(2) B(1) D(3)\nD -> B(5) C(3)\nALGORITHM: PRIM\nMST_EDGES: A-C C-B C-D\nMST_COST: 6",
      testCases = listOf(
        DsaTestCase(
          "Grow MST from A",
          "4 5\nA B 4\nA C 2\nB C 1\nB D 5\nC D 3",
          "A -> B(4) C(2)\nB -> A(4) C(1) D(5)\nC -> A(2) B(1) D(3)\nD -> B(5) C(3)\nALGORITHM: PRIM\nMST_EDGES: A-C C-B C-D\nMST_COST: 6"
        ),
        DsaTestCase(
          "Four-node sparse graph",
          "4 4\nA B 3\nA C 1\nB D 2\nC D 4",
          "A -> B(3) C(1)\nB -> A(3) D(2)\nC -> A(1) D(4)\nD -> B(2) C(4)\nALGORITHM: PRIM\nMST_EDGES: A-C A-B B-D\nMST_COST: 6"
        )
      ),
      starterCodeByLanguage = starterTemplate(
        "Prim's Minimum Spanning Tree",
        "Maintain visited set starting at A and pick minimum crossing edge each step"
      ),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <string.h>
#define INF 1000000000
int main() {
    int v, e;
    if (scanf("%d %d", &v, &e) != 2) return 0;
    char nodes[40][16], edgeTo[40][40][16], eu[120][16], ev[120][16];
    int ew[120], edgeW[40][40], deg[40] = {0}, nCount = 0, mat[40][40];
    for (int i = 0; i < 40; i++) for (int j = 0; j < 40; j++) mat[i][j] = INF;
    for (int i = 0; i < e; i++) {
        scanf("%15s %15s %d", eu[i], ev[i], &ew[i]);
        int iu = -1, iv = -1;
        for (int k = 0; k < nCount; k++) {
            if (strcmp(nodes[k], eu[i]) == 0) iu = k;
            if (strcmp(nodes[k], ev[i]) == 0) iv = k;
        }
        if (iu == -1) strcpy(nodes[nCount++], eu[i]);
        if (iv == -1) strcpy(nodes[nCount++], ev[i]);
    }
    for (int i = 0; i < nCount - 1; i++) {
        for (int j = i + 1; j < nCount; j++) {
            if (strcmp(nodes[i], nodes[j]) > 0) {
                char tmp[16]; strcpy(tmp, nodes[i]); strcpy(nodes[i], nodes[j]); strcpy(nodes[j], tmp);
            }
        }
    }
    for (int i = 0; i < e; i++) {
        int iu = -1, iv = -1;
        for (int k = 0; k < nCount; k++) {
            if (strcmp(nodes[k], eu[i]) == 0) iu = k;
            if (strcmp(nodes[k], ev[i]) == 0) iv = k;
        }
        strcpy(edgeTo[iu][deg[iu]], ev[i]); edgeW[iu][deg[iu]] = ew[i]; deg[iu]++;
        strcpy(edgeTo[iv][deg[iv]], eu[i]); edgeW[iv][deg[iv]] = ew[i]; deg[iv]++;
        if (ew[i] < mat[iu][iv]) { mat[iu][iv] = ew[i]; mat[iv][iu] = ew[i]; }
    }
    for (int i = 0; i < nCount; i++) {
        printf("%s ->", nodes[i]);
        for (int j = 0; j < deg[i]; j++) printf(" %s(%d)", edgeTo[i][j], edgeW[i][j]);
        printf("\n");
    }
    int inMst[40] = {0}, cost = 0;
    inMst[0] = 1;
    printf("ALGORITHM: PRIM\nMST_EDGES:");
    for (int step = 1; step < nCount; step++) {
        int bu = -1, bv = -1, bw = INF;
        for (int u = 0; u < nCount; u++) {
            if (!inMst[u]) continue;
            for (int wIdx = 0; wIdx < nCount; wIdx++) {
                if (!inMst[wIdx] && mat[u][wIdx] < INF) {
                    if (mat[u][wIdx] < bw || (mat[u][wIdx] == bw && (bv == -1 || wIdx < bv))) {
                        bw = mat[u][wIdx]; bu = u; bv = wIdx;
                    }
                }
            }
        }
        if (bu == -1) break;
        inMst[bv] = 1;
        cost += bw;
        printf(" %s-%s", nodes[bu], nodes[bv]);
    }
    printf("\nMST_COST: %d\n", cost);
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <map>
#include <set>
#include <vector>
#include <string>
using namespace std;
int main() {
    int v, e;
    if (!(cin >> v >> e)) return 0;
    map<string, vector<pair<string, int>>> adj;
    for (int i = 0; i < e; i++) {
        string a, b; int w; cin >> a >> b >> w;
        adj[a].push_back({b, w});
        adj[b].push_back({a, w});
    }
    for (auto& kv : adj) {
        cout << kv.first << " ->";
        for (auto& p : kv.second) cout << " " << p.first << "(" << p.second << ")";
        cout << "\n";
    }
    set<string> inMst;
    inMst.insert(adj.begin()->first);
    int cost = 0;
    cout << "ALGORITHM: PRIM\nMST_EDGES:";
    while (inMst.size() < adj.size()) {
        int bestW = 1e9; string bu, bv;
        for (const string& u : inMst) {
            for (auto& [nxt, w] : adj[u]) {
                if (!inMst.count(nxt)) {
                    if (w < bestW || (w == bestW && nxt < bv)) {
                        bestW = w; bu = u; bv = nxt;
                    }
                }
            }
        }
        if (bv.empty()) break;
        inMst.insert(bv);
        cost += bestW;
        cout << " " << bu << "-" << bv;
    }
    cout << "\nMST_COST: " << cost << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int v = sc.nextInt(), e = sc.nextInt();
        TreeMap<String, List<String>> displayAdj = new TreeMap<>();
        TreeMap<String, List<Map.Entry<String, Integer>>> adj = new TreeMap<>();
        for (int i = 0; i < e; i++) {
            String a = sc.next(), b = sc.next();
            int w = sc.nextInt();
            displayAdj.computeIfAbsent(a, k -> new ArrayList<>()).add(b + "(" + w + ")");
            displayAdj.computeIfAbsent(b, k -> new ArrayList<>()).add(a + "(" + w + ")");
            adj.computeIfAbsent(a, k -> new ArrayList<>()).add(new AbstractMap.SimpleEntry<>(b, w));
            adj.computeIfAbsent(b, k -> new ArrayList<>()).add(new AbstractMap.SimpleEntry<>(a, w));
        }
        for (Map.Entry<String, List<String>> entry : displayAdj.entrySet()) {
            System.out.println(entry.getKey() + " -> " + String.join(" ", entry.getValue()));
        }
        LinkedHashSet<String> inMst = new LinkedHashSet<>();
        inMst.add(adj.firstKey());
        int cost = 0;
        StringBuilder mst = new StringBuilder();
        while (inMst.size() < adj.size()) {
            int bestW = Integer.MAX_VALUE;
            String bu = "", bv = "";
            for (String u : inMst) {
                for (Map.Entry<String, Integer> ed : adj.get(u)) {
                    String nxt = ed.getKey();
                    int w = ed.getValue();
                    if (!inMst.contains(nxt) && (w < bestW || (w == bestW && nxt.compareTo(bv) < 0))) {
                        bestW = w; bu = u; bv = nxt;
                    }
                }
            }
            if (bv.isEmpty()) break;
            inMst.add(bv);
            cost += bestW;
            mst.append(" ").append(bu).append("-").append(bv);
        }
        System.out.println("ALGORITHM: PRIM");
        System.out.println("MST_EDGES:" + mst);
        System.out.println("MST_COST: " + cost);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
tokens = sys.stdin.read().split()
if len(tokens) >= 2:
    v, e = int(tokens[0]), int(tokens[1])
    adj = {}
    idx = 2
    for _ in range(e):
        a, b, w = tokens[idx], tokens[idx + 1], int(tokens[idx + 2])
        idx += 3
        adj.setdefault(a, []).append((b, w))
        adj.setdefault(b, []).append((a, w))
    nodes = sorted(adj.keys())
    for node in nodes:
        print(f"{node} -> {' '.join(f'{b}({w})' for b, w in adj[node])}")
    in_mst = [nodes[0]]
    in_set = {nodes[0]}
    mst, cost = [], 0
    while len(in_set) < len(nodes):
        best = None
        for u in in_mst:
            for nxt, w in adj[u]:
                if nxt not in in_set:
                    cand = (w, nxt, u)
                    if best is None or cand < best:
                        best = cand
        if best is None:
            break
        w, bv, bu = best
        in_set.add(bv)
        in_mst.append(bv)
        cost += w
        mst.append(f"{bu}-{bv}")
    print("ALGORITHM: PRIM")
    print("MST_EDGES: " + " ".join(mst))
    print(f"MST_COST: {cost}")"""
      ),
      explanation = "Prim grows a single spanning tree outward from the root vertex, always selecting the minimum-weight edge crossing the MST cut."
    ),

    DsaPracticeProblem(
      id = "dsa_p36",
      number = 36,
      title = "Topological Sort (Kahn's DAG)",
      category = DsaPracticeCategory.GRAPHS,
      difficulty = DsaDifficulty.INTERMEDIATE,
      description = "Read V and E directed DAG edges (`u v`). Print the directed adjacency list (`None` for sinks) followed by Kahn's lexicographical Topological Sort (`ALGORITHM: TOPOLOGICAL_SORT` and `ORDER: ...`).",
      sampleInput = "4 4\nA B\nA C\nB D\nC D",
      expectedOutput = "A -> B C\nB -> D\nC -> D\nD -> None\nALGORITHM: TOPOLOGICAL_SORT\nORDER: A B C D",
      testCases = listOf(
        DsaTestCase(
          "Diamond DAG ordering",
          "4 4\nA B\nA C\nB D\nC D",
          "A -> B C\nB -> D\nC -> D\nD -> None\nALGORITHM: TOPOLOGICAL_SORT\nORDER: A B C D"
        ),
        DsaTestCase(
          "Reversed input edge order",
          "4 3\nC D\nB C\nA B",
          "A -> B\nB -> C\nC -> D\nD -> None\nALGORITHM: TOPOLOGICAL_SORT\nORDER: A B C D"
        )
      ),
      starterCodeByLanguage = starterTemplate(
        "Topological Sort (Kahn's DAG)",
        "Compute in-degrees, pop zero-indegree nodes in lexicographical order, and print ORDER"
      ),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <string.h>
int main() {
    int v, e;
    if (scanf("%d %d", &v, &e) != 2) return 0;
    char nodes[40][16], edgeTo[40][40][16], eu[120][16], ev[120][16];
    int deg[40] = {0}, inDeg[40] = {0}, adj[40][40], adjCnt[40] = {0}, nCount = 0;
    for (int i = 0; i < e; i++) {
        scanf("%15s %15s", eu[i], ev[i]);
        int iu = -1, iv = -1;
        for (int k = 0; k < nCount; k++) {
            if (strcmp(nodes[k], eu[i]) == 0) iu = k;
            if (strcmp(nodes[k], ev[i]) == 0) iv = k;
        }
        if (iu == -1) strcpy(nodes[nCount++], eu[i]);
        if (iv == -1) strcpy(nodes[nCount++], ev[i]);
    }
    for (int i = 0; i < nCount - 1; i++) {
        for (int j = i + 1; j < nCount; j++) {
            if (strcmp(nodes[i], nodes[j]) > 0) {
                char tmp[16]; strcpy(tmp, nodes[i]); strcpy(nodes[i], nodes[j]); strcpy(nodes[j], tmp);
            }
        }
    }
    for (int i = 0; i < e; i++) {
        int iu = -1, iv = -1;
        for (int k = 0; k < nCount; k++) {
            if (strcmp(nodes[k], eu[i]) == 0) iu = k;
            if (strcmp(nodes[k], ev[i]) == 0) iv = k;
        }
        strcpy(edgeTo[iu][deg[iu]++], ev[i]);
        adj[iu][adjCnt[iu]++] = iv;
        inDeg[iv]++;
    }
    for (int i = 0; i < nCount; i++) {
        printf("%s ->", nodes[i]);
        if (deg[i] == 0) printf(" None");
        else for (int j = 0; j < deg[i]; j++) printf(" %s", edgeTo[i][j]);
        printf("\n");
    }
    int used[40] = {0};
    printf("ALGORITHM: TOPOLOGICAL_SORT\nORDER:");
    for (int step = 0; step < nCount; step++) {
        int pick = -1;
        for (int i = 0; i < nCount; i++) {
            if (!used[i] && inDeg[i] == 0) { pick = i; break; }
        }
        if (pick == -1) break;
        used[pick] = 1;
        printf(" %s", nodes[pick]);
        for (int j = 0; j < adjCnt[pick]; j++) inDeg[adj[pick][j]]--;
    }
    printf("\n");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <map>
#include <vector>
#include <set>
#include <string>
using namespace std;
int main() {
    int v, e;
    if (!(cin >> v >> e)) return 0;
    map<string, vector<string>> adj;
    map<string, int> inDeg;
    for (int i = 0; i < e; i++) {
        string a, b; cin >> a >> b;
        adj[a].push_back(b);
        if (!adj.count(b)) adj[b] = {};
        if (!inDeg.count(a)) inDeg[a] = 0;
        inDeg[b]++;
    }
    for (auto& kv : adj) {
        cout << kv.first << " ->";
        if (kv.second.empty()) cout << " None";
        else for (const string& s : kv.second) cout << " " << s;
        cout << "\n";
    }
    set<string> ready;
    for (auto& kv : adj) if (inDeg[kv.first] == 0) ready.insert(kv.first);
    cout << "ALGORITHM: TOPOLOGICAL_SORT\nORDER:";
    while (!ready.empty()) {
        string u = *ready.begin();
        ready.erase(ready.begin());
        cout << " " << u;
        for (const string& nxt : adj[u]) {
            if (--inDeg[nxt] == 0) ready.insert(nxt);
        }
    }
    cout << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int v = sc.nextInt(), e = sc.nextInt();
        TreeMap<String, List<String>> adj = new TreeMap<>();
        TreeMap<String, Integer> inDeg = new TreeMap<>();
        for (int i = 0; i < e; i++) {
            String a = sc.next(), b = sc.next();
            adj.computeIfAbsent(a, k -> new ArrayList<>()).add(b);
            adj.putIfAbsent(b, new ArrayList<>());
            inDeg.putIfAbsent(a, 0);
            inDeg.put(b, inDeg.getOrDefault(b, 0) + 1);
        }
        for (Map.Entry<String, List<String>> entry : adj.entrySet()) {
            List<String> list = entry.getValue();
            System.out.println(entry.getKey() + " -> " + (list.isEmpty() ? "None" : String.join(" ", list)));
        }
        TreeSet<String> ready = new TreeSet<>();
        for (String n : adj.keySet()) if (inDeg.get(n) == 0) ready.add(n);
        StringBuilder order = new StringBuilder();
        while (!ready.isEmpty()) {
            String u = ready.pollFirst();
            order.append(" ").append(u);
            for (String nxt : adj.get(u)) {
                int nd = inDeg.get(nxt) - 1;
                inDeg.put(nxt, nd);
                if (nd == 0) ready.add(nxt);
            }
        }
        System.out.println("ALGORITHM: TOPOLOGICAL_SORT");
        System.out.println("ORDER:" + order);
    }
}""",
        CompilerLanguage.PYTHON to """import sys, heapq
tokens = sys.stdin.read().split()
if len(tokens) >= 2:
    v, e = int(tokens[0]), int(tokens[1])
    adj, indeg = {}, {}
    idx = 2
    for _ in range(e):
        a, b = tokens[idx], tokens[idx + 1]
        idx += 2
        adj.setdefault(a, []).append(b)
        adj.setdefault(b, [])
        indeg.setdefault(a, 0)
        indeg[b] = indeg.get(b, 0) + 1
    nodes = sorted(adj.keys())
    for node in nodes:
        rhs = " ".join(adj[node]) if adj[node] else "None"
        print(f"{node} -> {rhs}")
    heap = [n for n in nodes if indeg[n] == 0]
    heapq.heapify(heap)
    order = []
    while heap:
        u = heapq.heappop(heap)
        order.append(u)
        for nxt in adj[u]:
            indeg[nxt] -= 1
            if indeg[nxt] == 0:
                heapq.heappush(heap, nxt)
    print("ALGORITHM: TOPOLOGICAL_SORT")
    print("ORDER: " + " ".join(order))"""
      ),
      explanation = "Kahn's BFS-based topological sort repeatedly removes nodes with in-degree 0 and decrements their neighbors' in-degrees in O(V + E) time."
    ),

    DsaPracticeProblem(
      id = "dsa_p37",
      number = 37,
      title = "Bellman-Ford Shortest Path",
      category = DsaPracticeCategory.GRAPHS,
      difficulty = DsaDifficulty.ADVANCED,
      description = "Read V and E directed weighted edges (`u v w`, negative weights allowed). Print the weighted adjacency list and relax all edges V-1 times from the first vertex to output `DISTANCES`.",
      sampleInput = "4 4\nA B 4\nA C 5\nB C -3\nC D 2",
      expectedOutput = "A -> B(4) C(5)\nB -> C(-3)\nC -> D(2)\nD -> None\nALGORITHM: BELLMAN_FORD\nSOURCE: A\nDISTANCES: A=0 B=4 C=1 D=3",
      testCases = listOf(
        DsaTestCase(
          "Negative edge relaxation B->C(-3)",
          "4 4\nA B 4\nA C 5\nB C -3\nC D 2",
          "A -> B(4) C(5)\nB -> C(-3)\nC -> D(2)\nD -> None\nALGORITHM: BELLMAN_FORD\nSOURCE: A\nDISTANCES: A=0 B=4 C=1 D=3"
        ),
        DsaTestCase(
          "Negative shortcut to C",
          "3 3\nA B 6\nA C 2\nB C -5",
          "A -> B(6) C(2)\nB -> C(-5)\nC -> None\nALGORITHM: BELLMAN_FORD\nSOURCE: A\nDISTANCES: A=0 B=6 C=1"
        )
      ),
      starterCodeByLanguage = starterTemplate(
        "Bellman-Ford Shortest Path",
        "Relax all E directed edges V-1 times to handle negative weights accurately"
      ),
      solutionCodeByLanguage = mapOf(
        CompilerLanguage.C to """#include <stdio.h>
#include <string.h>
#define INF 1000000000
int main() {
    int v, e;
    if (scanf("%d %d", &v, &e) != 2) return 0;
    char nodes[40][16], edgeTo[40][40][16], eu[120][16], ev[120][16];
    int ew[120], edgeW[40][40], deg[40] = {0}, nCount = 0;
    for (int i = 0; i < e; i++) {
        scanf("%15s %15s %d", eu[i], ev[i], &ew[i]);
        int iu = -1, iv = -1;
        for (int k = 0; k < nCount; k++) {
            if (strcmp(nodes[k], eu[i]) == 0) iu = k;
            if (strcmp(nodes[k], ev[i]) == 0) iv = k;
        }
        if (iu == -1) strcpy(nodes[nCount++], eu[i]);
        if (iv == -1) strcpy(nodes[nCount++], ev[i]);
    }
    for (int i = 0; i < nCount - 1; i++) {
        for (int j = i + 1; j < nCount; j++) {
            if (strcmp(nodes[i], nodes[j]) > 0) {
                char tmp[16]; strcpy(tmp, nodes[i]); strcpy(nodes[i], nodes[j]); strcpy(nodes[j], tmp);
            }
        }
    }
    int edgeUIdx[120], edgeVIdx[120];
    for (int i = 0; i < e; i++) {
        int iu = -1, iv = -1;
        for (int k = 0; k < nCount; k++) {
            if (strcmp(nodes[k], eu[i]) == 0) iu = k;
            if (strcmp(nodes[k], ev[i]) == 0) iv = k;
        }
        edgeUIdx[i] = iu; edgeVIdx[i] = iv;
        strcpy(edgeTo[iu][deg[iu]], ev[i]); edgeW[iu][deg[iu]] = ew[i]; deg[iu]++;
    }
    for (int i = 0; i < nCount; i++) {
        printf("%s ->", nodes[i]);
        if (deg[i] == 0) printf(" None");
        else for (int j = 0; j < deg[i]; j++) printf(" %s(%d)", edgeTo[i][j], edgeW[i][j]);
        printf("\n");
    }
    int dist[40];
    for (int i = 0; i < nCount; i++) dist[i] = INF;
    dist[0] = 0;
    for (int pass = 1; pass < nCount; pass++) {
        for (int i = 0; i < e; i++) {
            int u = edgeUIdx[i], wNode = edgeVIdx[i];
            if (dist[u] < INF && dist[u] + ew[i] < dist[wNode]) {
                dist[wNode] = dist[u] + ew[i];
            }
        }
    }
    printf("ALGORITHM: BELLMAN_FORD\nSOURCE: %s\nDISTANCES:", nodes[0]);
    for (int i = 0; i < nCount; i++) printf(" %s=%d", nodes[i], dist[i]);
    printf("\n");
    return 0;
}""",
        CompilerLanguage.CPP to """#include <iostream>
#include <map>
#include <vector>
#include <tuple>
#include <string>
using namespace std;
int main() {
    int v, e;
    if (!(cin >> v >> e)) return 0;
    map<string, vector<pair<string, int>>> adj;
    vector<tuple<string, string, int>> edges;
    for (int i = 0; i < e; i++) {
        string a, b; int w; cin >> a >> b >> w;
        adj[a].push_back({b, w});
        if (!adj.count(b)) adj[b] = {};
        edges.push_back({a, b, w});
    }
    for (auto& kv : adj) {
        cout << kv.first << " ->";
        if (kv.second.empty()) cout << " None";
        else for (auto& p : kv.second) cout << " " << p.first << "(" << p.second << ")";
        cout << "\n";
    }
    string src = adj.begin()->first;
    const int INF = 1e9;
    map<string, int> dist;
    for (auto& kv : adj) dist[kv.first] = INF;
    dist[src] = 0;
    for (size_t pass = 1; pass < adj.size(); pass++) {
        for (auto& [u, nxt, w] : edges) {
            if (dist[u] < INF && dist[u] + w < dist[nxt]) dist[nxt] = dist[u] + w;
        }
    }
    cout << "ALGORITHM: BELLMAN_FORD\nSOURCE: " << src << "\nDISTANCES:";
    for (auto& kv : dist) cout << " " << kv.first << "=" << kv.second;
    cout << "\n";
    return 0;
}""",
        CompilerLanguage.JAVA to """import java.util.*;
public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int v = sc.nextInt(), e = sc.nextInt();
        TreeMap<String, List<String>> displayAdj = new TreeMap<>();
        List<String[]> edges = new ArrayList<>();
        for (int i = 0; i < e; i++) {
            String a = sc.next(), b = sc.next();
            int w = sc.nextInt();
            displayAdj.computeIfAbsent(a, k -> new ArrayList<>()).add(b + "(" + w + ")");
            displayAdj.putIfAbsent(b, new ArrayList<>());
            edges.add(new String[]{a, b, String.valueOf(w)});
        }
        for (Map.Entry<String, List<String>> entry : displayAdj.entrySet()) {
            List<String> list = entry.getValue();
            System.out.println(entry.getKey() + " -> " + (list.isEmpty() ? "None" : String.join(" ", list)));
        }
        String src = displayAdj.firstKey();
        TreeMap<String, Integer> dist = new TreeMap<>();
        for (String node : displayAdj.keySet()) dist.put(node, 1_000_000_000);
        dist.put(src, 0);
        for (int pass = 1; pass < displayAdj.size(); pass++) {
            for (String[] ed : edges) {
                int w = Integer.parseInt(ed[2]);
                int du = dist.get(ed[0]);
                if (du < 1_000_000_000 && du + w < dist.get(ed[1])) {
                    dist.put(ed[1], du + w);
                }
            }
        }
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<String, Integer> entry : dist.entrySet()) {
            sb.append(" ").append(entry.getKey()).append("=").append(entry.getValue());
        }
        System.out.println("ALGORITHM: BELLMAN_FORD");
        System.out.println("SOURCE: " + src);
        System.out.println("DISTANCES:" + sb);
    }
}""",
        CompilerLanguage.PYTHON to """import sys
tokens = sys.stdin.read().split()
if len(tokens) >= 2:
    v, e = int(tokens[0]), int(tokens[1])
    adj, edges = {}, []
    idx = 2
    for _ in range(e):
        a, b, w = tokens[idx], tokens[idx + 1], int(tokens[idx + 2])
        idx += 3
        adj.setdefault(a, []).append(f"{b}({w})")
        adj.setdefault(b, [])
        edges.append((a, b, w))
    nodes = sorted(adj.keys())
    for node in nodes:
        rhs = " ".join(adj[node]) if adj[node] else "None"
        print(f"{node} -> {rhs}")
    src = nodes[0]
    dist = {n: 10**9 for n in nodes}
    dist[src] = 0
    for _ in range(len(nodes) - 1):
        for u, nxt, w in edges:
            if dist[u] < 10**9 and dist[u] + w < dist[nxt]:
                dist[nxt] = dist[u] + w
    print("ALGORITHM: BELLMAN_FORD")
    print(f"SOURCE: {src}")
    print("DISTANCES: " + " ".join(f"{n}={dist[n]}" for n in nodes))"""
      ),
      explanation = "Bellman-Ford relaxes every edge V-1 times in O(V * E) time, accurately computing shortest paths even when negative edge weights exist."
    )
  )
}
