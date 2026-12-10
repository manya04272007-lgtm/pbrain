package com.example.data.dsa

import com.example.model.CompilerLanguage
import com.example.model.DsaLanguageExample
import com.example.model.DsaPracticeCategory
import com.example.model.DsaTopicContent
import com.example.model.DsaTopicId

object DsaTopicsCatalogPart3 {
  val topics: List<DsaTopicContent> = listOf(
    DsaTopicContent(
      id = DsaTopicId.SORTING_ALGORITHMS,
      introduction = "Sorting arranges chaotic data into ascending or descending order. Sorted arrays unlock Binary Search, duplicate removal, and fast interval merging.",
      definition = "Algorithms that permute elements of a sequence into non-decreasing (or non-increasing) order using comparisons or key digits.",
      features = listOf(
        "Simple O(N^2) sorts (Bubble, Selection, Insertion) work great on tiny/nearly-sorted arrays.",
        "Divide-and-Conquer O(N log N) sorts (Merge Sort, Quick Sort) scale to millions of rows.",
        "Stability preserves relative order of equal keys."
      ),
      types = listOf(
        "Bubble Sort & Selection Sort (basic comparison)",
        "Insertion Sort (adaptive, best on nearly-sorted data)",
        "Merge Sort (guaranteed O(N log N), stable)",
        "Quick Sort (in-place O(N log N) average via pivot partitioning)"
      ),
      advantages = listOf(
        "Speeds up searching, grouping, median finding, and range analytics."
      ),
      disadvantages = listOf(
        "Comparison sorting cannot beat O(N log N) lower bound; Merge Sort requires O(N) auxiliary buffer."
      ),
      applications = listOf(
        "E-commerce price sorting, database ORDER BY, leaderboard ranking, interval scheduling."
      ),
      workingPrinciple = "Quadratic sorts compare adjacent or local pairs directly, while Merge Sort splits arrays recursively and merges sorted halves, and Quick Sort partitions around a pivot.",
      visualDemoCaption = "Switch between Bubble, Selection, Insertion, Merge, and Quick Sort to watch live bar swaps and pivots.",
      algorithmSteps = listOf(
        "QuickSort(l, r): Pick pivot, partition elements <= pivot to left and > pivot to right.",
        "MergeSort(l, r): Split at mid, sort halves recursively, merge two sorted lists.",
        "Bubble/Selection/Insertion: Repeatedly bubble max, pick min, or shift key left."
      ),
      pseudocode = """MERGE_SORT(a, l, r):
  if l >= r: return
  mid = (l + r) / 2
  MERGE_SORT(a, l, mid)
  MERGE_SORT(a, mid + 1, r)
  MERGE(a, l, mid, r)""",
      timeComplexity = "Bubble/Selection/Insertion: O(N^2) avg (Insertion O(N) best) | Merge: O(N log N) | Quick: O(N log N) avg, O(N^2) worst",
      spaceComplexity = "Bubble/Selection/Insertion: O(1) | Quick Sort: O(log N) stack | Merge Sort: O(N) aux array.",
      programmingExamples = listOf(
        DsaLanguageExample(CompilerLanguage.C, """#include <stdio.h>
void insertionSort(int a[], int n) {
    for (int i = 1; i < n; i++) {
        int key = a[i], j = i - 1;
        while (j >= 0 && a[j] > key) { a[j + 1] = a[j]; j--; }
        a[j + 1] = key;
    }
}
int main() {
    int a[] = {38, 14, 52, 9, 27};
    insertionSort(a, 5);
    for (int i = 0; i < 5; i++) printf("%d ", a[i]);
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.CPP, """#include <iostream>
#include <vector>
#include <algorithm>
using namespace std;
int main() {
    vector<int> a = {38, 14, 52, 9, 27};
    sort(a.begin(), a.end());
    for (int x : a) cout << x << " ";
}"""),
        DsaLanguageExample(CompilerLanguage.JAVA, """import java.util.Arrays;
public class Main {
    public static void main(String[] args) {
        int[] a = {38, 14, 52, 9, 27};
        Arrays.sort(a);
        System.out.println(Arrays.toString(a));
    }
}"""),
        DsaLanguageExample(CompilerLanguage.PYTHON, """a = [38, 14, 52, 9, 27]
for i in range(1, len(a)):
    key = a[i]
    j = i - 1
    while j >= 0 and a[j] > key:
        a[j + 1] = a[j]; j -= 1
    a[j + 1] = key
print(a)""")
      ),
      relatedPracticeCategory = DsaPracticeCategory.SEARCHING_SORTING
    ),

    DsaTopicContent(
      id = DsaTopicId.RECURSION,
      introduction = "Recursion solves a big problem by expressing it in terms of a smaller copy of itself until reaching a trivial stopping point called the base case.",
      definition = "A programming technique where a function directly or indirectly calls itself on smaller subproblems until a terminating Base Condition is satisfied.",
      features = listOf(
        "Requires two parts: Base Case (stops recursion) and Recursive Case (shrinks input).",
        "Each call pushes a dedicated stack frame with its own parameters and return address.",
        "Cleanly traverses nested trees, graphs, and permutations."
      ),
      types = listOf(
        "Direct & Indirect Recursion",
        "Tail Recursion (recursive call is the final operation)",
        "Tree / Branching Recursion (e.g., Fibonacci, Merge Sort)"
      ),
      advantages = listOf(
        "Turns complex tree traversals and backtracking problems into concise, readable code."
      ),
      disadvantages = listOf(
        "Deep recursion can cause StackOverflowError and carries call-frame overhead."
      ),
      applications = listOf(
        "Tree traversals, DFS, Merge/Quick Sort, Backtracking (N-Queens, Sudoku), JSON parsing."
      ),
      workingPrinciple = "Calls pause mid-function and stack up until the Base Case returns a concrete number; then frames unwind in LIFO order combining results back to the original caller.",
      visualDemoCaption = "Inspect Factorial Call Stack unwinding and Fibonacci Recursion Tree branching.",
      algorithmSteps = listOf(
        "Check Base Condition first (`if (n <= 1) return 1`).",
        "Make recursive call on reduced input (`fact(n - 1)`).",
        "Combine returned child result with current frame (`n * result`)."
      ),
      pseudocode = """FACTORIAL(n):
  if n <= 1: return 1        // Base condition
  return n * FACTORIAL(n - 1)""",
      timeComplexity = "Factorial: O(N) calls | Naive Fibonacci: O(2^N) calls | Binary tree recursion: O(N)",
      spaceComplexity = "O(D) where D is maximum call-stack depth.",
      programmingExamples = listOf(
        DsaLanguageExample(CompilerLanguage.C, """#include <stdio.h>
long fact(int n) { return (n <= 1) ? 1 : n * fact(n - 1); }
int main() { printf("5! = %ld\n", fact(5)); return 0; }"""),
        DsaLanguageExample(CompilerLanguage.CPP, """#include <iostream>
using namespace std;
long fact(int n) { return (n <= 1) ? 1 : n * fact(n - 1); }
int main() { cout << "5! = " << fact(5) << endl; }"""),
        DsaLanguageExample(CompilerLanguage.JAVA, """public class Main {
    static long fact(int n) { return (n <= 1) ? 1 : n * fact(n - 1); }
    public static void main(String[] args) { System.out.println("5! = " + fact(5)); }
}"""),
        DsaLanguageExample(CompilerLanguage.PYTHON, """def fact(n):
    return 1 if n <= 1 else n * fact(n - 1)
print("5! =", fact(5))""")
      ),
      relatedPracticeCategory = DsaPracticeCategory.TREES
    ),

    DsaTopicContent(
      id = DsaTopicId.DYNAMIC_PROGRAMMING,
      introduction = "Dynamic Programming (DP) upgrades slow brute-force recursion into lightning-fast solutions by remembering answers to subproblems instead of recalculating them over and over.",
      definition = "An optimization method for problems exhibiting Overlapping Subproblems and Optimal Substructure, storing intermediate subproblem results for O(1) reuse.",
      features = listOf(
        "Two equivalent styles: Top-Down Memoization (recursion + cache) and Bottom-Up Tabulation (loop + DP table).",
        "Turns exponential O(2^N) trees into polynomial O(N) or O(N*M) passes."
      ),
      types = listOf(
        "1D Linear DP (Fibonacci, Climbing Stairs, House Robber)",
        "2D Grid / Knapsack DP (LCS, Edit Distance, 0/1 Knapsack)",
        "State-Compression Bitmask / Interval DP"
      ),
      advantages = listOf(
        "Guarantees globally optimal solutions while slashing redundant computation."
      ),
      disadvantages = listOf(
        "State transitions and base tables require careful design and extra memory."
      ),
      applications = listOf(
        "Shortest paths (Bellman-Ford, Floyd-Warshall), diff/patch tools, DNA sequence alignment, stock optimization."
      ),
      workingPrinciple = "Identify the state `dp[i]` and transition formula (e.g., `dp[i] = dp[i-1] + dp[i-2]`). Fill base cases first, then compute larger states from already-solved smaller entries.",
      visualDemoCaption = "Switch between Overlapping Subproblems, Top-Down Memoization Cache, and Bottom-Up Tabulation Table.",
      algorithmSteps = listOf(
        "Define what `dp[i]` represents clearly.",
        "Initialize base entries `dp[0] = 0`, `dp[1] = 1`.",
        "Iterate i from 2..n computing `dp[i]` from earlier cached cells."
      ),
      pseudocode = """FIB_TABULATION(n):
  dp[0] = 0, dp[1] = 1
  for i from 2 to n:
    dp[i] = dp[i - 1] + dp[i - 2]
  return dp[n]""",
      timeComplexity = "Fibonacci / Climbing Stairs DP: O(N) (down from naive O(2^N))",
      spaceComplexity = "O(N) DP table (can often be space-optimized to O(1) keeping just previous two values).",
      programmingExamples = listOf(
        DsaLanguageExample(CompilerLanguage.C, """#include <stdio.h>
int main() {
    int dp[10] = {0, 1};
    for (int i = 2; i <= 7; i++) dp[i] = dp[i-1] + dp[i-2];
    printf("fib(7) = %d\n", dp[7]);
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.CPP, """#include <iostream>
#include <vector>
using namespace std;
int main() {
    vector<int> dp(8, 0); dp[1] = 1;
    for (int i = 2; i <= 7; i++) dp[i] = dp[i-1] + dp[i-2];
    cout << "fib(7) = " << dp[7] << endl;
}"""),
        DsaLanguageExample(CompilerLanguage.JAVA, """public class Main {
    public static void main(String[] args) {
        int[] dp = new int[8]; dp[1] = 1;
        for (int i = 2; i <= 7; i++) dp[i] = dp[i-1] + dp[i-2];
        System.out.println("fib(7) = " + dp[7]);
    }
}"""),
        DsaLanguageExample(CompilerLanguage.PYTHON, """dp = [0, 1] + [0] * 6
for i in range(2, 8):
    dp[i] = dp[i - 1] + dp[i - 2]
print("fib(7) =", dp[7])""")
      ),
      relatedPracticeCategory = null
    ),

    DsaTopicContent(
      id = DsaTopicId.TIME_COMPLEXITY,
      introduction = "Two programs can both return the right answer, yet one finishes in 1 millisecond while the other freezes for an hour on 100,000 items. Time Complexity measures how work scales with input size N.",
      definition = "Asymptotic analysis (typically Big-O notation) describing how the number of elementary operations grows as input size N grows toward infinity.",
      features = listOf(
        "Hardware-independent: drops constant multipliers (3N + 5 -> O(N)) and keeps the dominant term.",
        "Distinguishes Best (Omega), Average (Theta), and Worst-Case (Big-O) growth."
      ),
      types = listOf(
        "O(1) Constant — array lookup",
        "O(log N) Logarithmic — binary search",
        "O(N) Linear & O(N log N) Linearithmic — scans & merge sort",
        "O(N^2) Quadratic & O(2^N) Exponential — nested loops & naive subsets"
      ),
      advantages = listOf(
        "Predicts scalability bottlenecks before deploying code to real production datasets."
      ),
      disadvantages = listOf(
        "Ignores constant factors and CPU cache effects that still matter for small inputs."
      ),
      applications = listOf(
        "Comparing algorithms, technical interviews, query plan selection, real-time SLA budgeting."
      ),
      workingPrinciple = "Count how nested loops or recursive splits multiply operations relative to N: single pass = N, nested passes = N * N, halving each step = log2(N).",
      visualDemoCaption = "Adjust input size N and step through operation growth across Big-O curves.",
      algorithmSteps = listOf(
        "Count loop iterations as a function of N.",
        "Drop lower-order terms and constant multipliers.",
        "Classify into O(1), O(log N), O(N), O(N log N), or O(N^2)."
      ),
      pseudocode = """// O(1) vs O(N) vs O(N^2)
first = arr[0]                   // O(1)
for i in 0..n-1: sum += arr[i]   // O(N)
for i in 0..n-1:
  for j in 0..n-1: pairs += 1    // O(N^2)""",
      timeComplexity = "Ranks algorithms by growth: O(1) < O(log N) < O(N) < O(N log N) < O(N^2) < O(2^N)",
      spaceComplexity = "Analysis itself costs zero runtime memory; evaluate space complexity alongside time complexity.",
      programmingExamples = listOf(
        DsaLanguageExample(CompilerLanguage.C, """#include <stdio.h>
int main() {
    int n = 16, steps = 0;
    for (int x = n; x > 1; x /= 2) steps++;
    printf("Halving steps for N=%d: %d (O(log N))\n", n, steps);
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.CPP, """#include <iostream>
using namespace std;
int main() {
    int n = 16, steps = 0;
    for (int x = n; x > 1; x /= 2) steps++;
    cout << "O(log N) steps: " << steps << endl;
}"""),
        DsaLanguageExample(CompilerLanguage.JAVA, """public class Main {
    public static void main(String[] args) {
        int n = 16, steps = 0;
        for (int x = n; x > 1; x /= 2) steps++;
        System.out.println("O(log N) steps: " + steps);
    }
}"""),
        DsaLanguageExample(CompilerLanguage.PYTHON, """n, steps = 16, 0
while n > 1:
    n //= 2; steps += 1
print("O(log N) steps:", steps)""")
      ),
      relatedPracticeCategory = DsaPracticeCategory.SEARCHING_SORTING
    ),

    DsaTopicContent(
      id = DsaTopicId.SPACE_COMPLEXITY,
      introduction = "Speed is only half the engineering equation—algorithms also consume RAM for extra arrays, hash maps, and recursive call stacks.",
      definition = "The total memory required by an algorithm relative to input size N, split into Input Space plus Auxiliary Space (extra temporary variables, structures, and stack frames).",
      features = listOf(
        "Auxiliary Space excludes the original input container and counts extra allocated structures.",
        "Call-stack frames from recursion also consume O(depth) memory even without `new` arrays."
      ),
      types = listOf(
        "O(1) In-Place Space (fixed counters & temp swap variables)",
        "O(log N) Recursive Stack Space (Quick Sort, balanced BST)",
        "O(N) Linear Auxiliary Space (Merge Sort temp array, HashMap cache)"
      ),
      advantages = listOf(
        "Helps build memory-safe Android apps, embedded firmware, and large-scale backend services."
      ),
      disadvantages = listOf(
        "Minimizing space aggressively (in-place algorithms) can sometimes complicate logic or sacrifice stability."
      ),
      applications = listOf(
        "Mobile & IoT development, streaming data pipelines, tail-recursion optimization."
      ),
      workingPrinciple = "Sum the size of newly allocated collections plus maximum simultaneous call-stack frames active at any instant.",
      visualDemoCaption = "Compare O(1) in-place auxiliary storage against O(N) array copies and O(N) recursion stack frames.",
      algorithmSteps = listOf(
        "Identify every variable, array, map, or buffer created by the function.",
        "Check maximum recursion depth D simultaneously live on the stack.",
        "Keep the highest growth term in Big-O."
      ),
      pseudocode = """SWAP_IN_PLACE(arr, i, j): // O(1) Aux Space
  temp = arr[i]
  arr[i] = arr[j]
  arr[j] = temp""",
      timeComplexity = "Evaluate time alongside space (Time-Space Tradeoff: Memoization trades O(N) space for O(N) speed).",
      spaceComplexity = "In-place swap/two-pointer: O(1) | Array copy / DP table / Recursion stack: O(N)",
      programmingExamples = listOf(
        DsaLanguageExample(CompilerLanguage.C, """#include <stdio.h>
int main() {
    int a[] = {1, 2, 3, 4}, l = 0, r = 3;
    while (l < r) { int t = a[l]; a[l++] = a[r]; a[r--] = t; } // O(1) space
    for (int i = 0; i < 4; i++) printf("%d ", a[i]);
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.CPP, """#include <iostream>
#include <utility>
using namespace std;
int main() {
    int a[] = {1, 2, 3, 4}, l = 0, r = 3;
    while (l < r) swap(a[l++], a[r--]); // O(1) aux space
    for (int x : a) cout << x << " ";
}"""),
        DsaLanguageExample(CompilerLanguage.JAVA, """import java.util.Arrays;
public class Main {
    public static void main(String[] args) {
        int[] a = {1, 2, 3, 4};
        for (int l = 0, r = a.length - 1; l < r; l++, r--) {
            int t = a[l]; a[l] = a[r]; a[r] = t;
        }
        System.out.println(Arrays.toString(a));
    }
}"""),
        DsaLanguageExample(CompilerLanguage.PYTHON, """a = [1, 2, 3, 4]
l, r = 0, len(a) - 1
while l < r:
    a[l], a[r] = a[r], a[l]
    l += 1; r -= 1
print(a)""")
      ),
      relatedPracticeCategory = DsaPracticeCategory.ARRAYS
    )
  )
}
