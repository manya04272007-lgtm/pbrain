package com.example.data.dsa

import com.example.model.CompilerLanguage
import com.example.model.DsaComplexityRow
import com.example.model.DsaDryRunRow
import com.example.model.DsaExerciseItem
import com.example.model.DsaLessonEnrichment
import com.example.model.DsaQaItem
import com.example.model.DsaTerm
import com.example.model.DsaTopicId

object DsaLessonEnrichmentsPart3 {
  val items: Map<DsaTopicId, DsaLessonEnrichment> = mapOf(
    DsaTopicId.SORTING_ALGORITHMS to DsaLessonEnrichment(
      topicId = DsaTopicId.SORTING_ALGORITHMS,
      learningObjectives = listOf(
        "Compare O(N^2) simple sorts (Bubble, Selection, Insertion) with O(N log N) sorts (Merge, Quick).",
        "Explain stability and in-place sorting, and choose the best algorithm for a given dataset.",
        "Trace Insertion Sort step by step on a small unsorted array.",
        "Understand why comparison-based sorting cannot beat O(N log N) in the worst case."
      ),
      detailedExplanation = "Sorting reorders elements into ascending or descending order so downstream operations—Binary Search, duplicate removal, grouping, and interval merging—become fast and simple. Simple quadratic sorts (Bubble, Selection, Insertion) are easy to write and run in O(1) extra space; Insertion Sort is especially fast on small or nearly-sorted arrays (O(N) best case!). For large datasets, divide-and-conquer algorithms take over: Merge Sort guarantees O(N log N) and preserves equal-key order (stable) using O(N) extra memory, while Quick Sort partitions in-place for blazing cache speed at O(N log N) average time (O(N^2) worst case if pivots are consistently terrible).",
      whyAndWhenToUse = "Use built-in library sorts (`std::sort`, `Arrays.sort`, Python `Timsort`) in production. Study individual algorithms to understand stability (use Merge Sort/Timsort when preserving prior sort order), memory limits (use Heap Sort/Quick Sort when O(N) extra buffer is unacceptable), and nearly-sorted streams (Insertion Sort).",
      terminology = listOf(
        DsaTerm("Stable Sort", "Equal keys keep their original relative order after sorting (e.g., Merge Sort, Insertion Sort)."),
        DsaTerm("In-Place Sort", "Rearranges items inside the original array using O(1) or O(log N) extra space."),
        DsaTerm("Adaptive Sort", "Runs faster when input is already partially sorted (e.g., Insertion Sort)."),
        DsaTerm("Pivot & Partition", "Quick Sort step moving elements <= pivot left and > pivot right."),
        DsaTerm("Divide & Conquer", "Split problem into halves, solve recursively, then combine (Merge Sort, Quick Sort).")
      ),
      stepByStepWorking = listOf(
        "Insertion Sort: treat index 0 as a sorted prefix of length 1.",
        "For each index `i` from 1 to n-1, store `key = a[i]` and start `j = i - 1`.",
        "Shift every element `a[j]` greater than `key` one step right (`a[j + 1] = a[j]`).",
        "Drop `key` into the opened gap at `a[j + 1]`.",
        "Repeat until the entire array is sorted."
      ),
      visualDiagramAscii = """
Insertion Sort on [38, 14, 52, 9, 27]:
  Start : [38 | 14, 52,  9, 27]
  i=1   : [14, 38 | 52,  9, 27]  (14 shifted before 38)
  i=2   : [14, 38, 52 |  9, 27]  (52 stays in place!)
  i=3   : [ 9, 14, 38, 52 | 27]  (9 shifted to front)
  i=4   : [ 9, 14, 27, 38, 52]   (27 inserted between 14 & 38)

Merge Sort Split Tree (O(N log N) always):
  [38, 14, 52, 9] -> [38, 14] | [52, 9] -> [14, 38] | [9, 52] -> [9, 14, 38, 52]
      """,
      visualFlowCaption = "Insertion Sort grows a sorted left prefix one key at a time; Merge Sort splits recursively and merges sorted halves.",
      lineByLineExplanations = mapOf(
        CompilerLanguage.C to listOf(
          "#include <stdio.h>: Enables printf for displaying the sorted array.",
          "void insertionSort(int a[], int n): Sorts array a in-place using O(1) extra space.",
          "for (int i = 1; i < n; i++): Expands the sorted prefix from index 1 to n-1.",
          "int key = a[i], j = i - 1;: Saves the element to insert and starts scanning left.",
          "while (j >= 0 && a[j] > key) { a[j + 1] = a[j]; j--; }: Shifts larger elements right to make room.",
          "a[j + 1] = key;: Drops key into its exact sorted slot.",
          "main(): Runs insertionSort on {38, 14, 52, 9, 27} and prints '9 14 27 38 52 '."
        ),
        CompilerLanguage.CPP to listOf(
          "#include <iostream>, <vector>, <algorithm>: Imports std::vector and std::sort (Introsort).",
          "vector<int> a = {38, 14, 52, 9, 27};: Initializes dynamic array.",
          "sort(a.begin(), a.end());: Guaranteed O(N log N) hybrid Quick+Heap+Insertion sort.",
          "for (int x : a) cout << x << \" \";: Prints sorted values '9 14 27 38 52 '."
        ),
        CompilerLanguage.JAVA to listOf(
          "import java.util.Arrays;: Imports Java's standard Arrays utility.",
          "int[] a = {38, 14, 52, 9, 27};: Sample unsorted primitive array.",
          "Arrays.sort(a);: Uses Dual-Pivot Quicksort for primitives (Timsort for Objects).",
          "System.out.println(Arrays.toString(a));: Prints '[9, 14, 27, 38, 52]'."
        ),
        CompilerLanguage.PYTHON to listOf(
          "a = [38, 14, 52, 9, 27]: Unsorted Python list.",
          "for i in range(1, len(a)):: Iterates through every unsorted item from index 1 onward.",
          "key = a[i]; j = i - 1: Captures element to insert and index just before it.",
          "while j >= 0 and a[j] > key:: Shifts strictly larger elements one position right.",
          "a[j + 1] = key: Inserts key into the opened gap.",
          "print(a): Outputs [9, 14, 27, 38, 52]."
        )
      ),
      dryRunTitle = "Insertion Sort on [38, 14, 52, 9, 27]",
      dryRunRows = listOf(
        DsaDryRunRow("Init", "[38, 14, 52, 9, 27]", "i=1", "Index 0 ([38]) is trivially sorted."),
        DsaDryRunRow("i=1", "[14, 38, 52, 9, 27]", "key=14, j=-1", "38 shifted right; 14 placed at [0]."),
        DsaDryRunRow("i=2", "[14, 38, 52, 9, 27]", "key=52, j=1", "38 <= 52; zero shifts! 52 stays at [2]."),
        DsaDryRunRow("i=3", "[9, 14, 38, 52, 27]", "key=9, j=-1", "52, 38, 14 shifted right; 9 placed at [0]."),
        DsaDryRunRow("i=4", "[9, 14, 27, 38, 52]", "key=27, j=1", "52, 38 shifted right; 27 placed at [2].")
      ),
      complexityRows = listOf(
        DsaComplexityRow("Bubble Sort*", "O(N)", "O(N^2)", "O(N^2)", "O(1)"),
        DsaComplexityRow("Selection Sort", "O(N^2)", "O(N^2)", "O(N^2)", "O(1)"),
        DsaComplexityRow("Insertion Sort", "O(N)", "O(N^2)", "O(N^2)", "O(1)"),
        DsaComplexityRow("Merge Sort", "O(N log N)", "O(N log N)", "O(N log N)", "O(N)"),
        DsaComplexityRow("Quick Sort", "O(N log N)", "O(N log N)", "O(N^2)", "O(log N)")
      ),
      commonMistakes = listOf(
        "Choosing Quick Sort with a naive last-element pivot on already-sorted input (triggers O(N^2) worst case!).",
        "Assuming Quick Sort is stable—standard partitioning swaps equal elements across each other.",
        "Forgetting Bubble Sort only hits O(N) best case if you add an early-exit `swapped` flag.",
        "Writing `a[j] >= key` instead of `a[j] > key` in Insertion Sort, breaking stability!"
      ),
      interviewQas = listOf(
        DsaQaItem(
          "Which sorting algorithm would you pick for a Linked List?",
          "Merge Sort! It needs zero random indexing (finding the middle uses fast/slow pointers) and merges in O(1) extra space on linked nodes while guaranteeing O(N log N) time and stability."
        ),
        DsaQaItem(
          "Why is Quick Sort often faster than Merge Sort in practice despite having an O(N^2) worst case?",
          "Quick Sort operates in-place with superior CPU cache locality and smaller constant factors, avoiding Merge Sort's repeated O(N) auxiliary buffer allocations."
        ),
        DsaQaItem(
          "What does it mean for a sorting algorithm to be stable, and why does it matter?",
          "Stability keeps equal keys in their original relative order—essential when sorting rows by name first and then by department so names stay alphabetical within each department."
        )
      ),
      practiceExercises = listOf(
        DsaExerciseItem("Sort Colors (Dutch Flag)", "Sort an array of 0s, 1s, and 2s in a single pass with O(1) space.", "Maintain three pointers: low, mid, and high.", "Medium"),
        DsaExerciseItem("Merge Intervals", "Combine overlapping `[start, end]` intervals.", "Sort intervals by start time first, then merge sequentially.", "Medium"),
        DsaExerciseItem("Kth Largest Element", "Find the kth largest item faster than sorting the whole array.", "Use Quickselect (average O(N)) or a min-heap of size K (O(N log K)).", "Medium")
      ),
      keyPoints = listOf(
        "Insertion Sort is adaptive and best for tiny or nearly-sorted arrays (O(N) best case).",
        "Merge Sort guarantees O(N log N) time and stability, using O(N) extra memory.",
        "Quick Sort is in-place and fast on average; randomize pivots to avoid O(N^2).",
        "Real libraries combine algorithms (Timsort, Introsort) for speed and safety."
      ),
      lessonSummary = "No single sorting algorithm wins every scenario. Know when stability, worst-case guarantees, memory budgets, or nearly-sorted inputs favor Insertion, Merge, Quick, or Counting Sort."
    ),

    DsaTopicId.RECURSION to DsaLessonEnrichment(
      topicId = DsaTopicId.RECURSION,
      learningObjectives = listOf(
        "Identify the Base Case and Recursive Case in every recursive function.",
        "Trace the call stack downward (push) and upward (unwind/return) accurately.",
        "Calculate recursion time complexity and stack-frame space complexity O(depth).",
        "Recognize when overlapping recursive calls should be upgraded to DP or iteration."
      ),
      detailedExplanation = "Recursion solves a problem by breaking it into a smaller version of the exact same problem until hitting a trivial answer called the Base Case. Every time a function calls itself, the runtime pauses the current call and pushes a brand-new stack frame onto the Call Stack holding that call's local variables and return address. Once the Base Case returns a concrete number, those paused frames unwind in Last-In First-Out (LIFO) order, combining answers back up to the original caller.",
      whyAndWhenToUse = "Use recursion when data or problem structure is naturally self-similar—trees, graphs (DFS), divide-and-conquer sorting, JSON/AST parsing, and backtracking (permutations, Sudoku, N-Queens). Prefer loops for simple linear counting to avoid stack overhead.",
      terminology = listOf(
        DsaTerm("Base Case", "Stopping condition returning a direct answer without making another recursive call."),
        DsaTerm("Recursive Case", "Call to the same function with a strictly smaller input moving toward the Base Case."),
        DsaTerm("Call Stack", "LIFO memory region storing active paused function frames."),
        DsaTerm("Stack Overflow", "Crash caused when recursion goes too deep (or lacks a reachable base case)."),
        DsaTerm("Tail Recursion", "Recursion where the recursive call is the very last operation before returning.")
      ),
      stepByStepWorking = listOf(
        "Always check the Base Case first (`if n <= 1 return 1`).",
        "If not at base case, call `fact(n - 1)`, pausing the current frame on the Call Stack.",
        "Repeat until reaching `fact(1)` which returns `1` immediately.",
        "Unwind frames LIFO: `fact(2)` gets `1` and returns `2 * 1 = 2`.",
        "Continue unwinding until `fact(5)` returns `5 * 24 = 120`."
      ),
      visualDiagramAscii = """
Call Stack Push (Going Down)     Unwind (Returning Up)
  fact(5) -> 5 * fact(4)           5 * 24 = 120  <-- Final!
    fact(4) -> 4 * fact(3)         4 *  6 =  24
      fact(3) -> 3 * fact(2)       3 *  2 =   6
        fact(2) -> 2 * fact(1)     2 *  1 =   2
          fact(1) -> BASE = 1  --> returns 1
      """,
      visualFlowCaption = "Factorial call stack pushes frames downward until base case fact(1)=1, then unwinds multiplying results upward.",
      lineByLineExplanations = mapOf(
        CompilerLanguage.C to listOf(
          "#include <stdio.h>: Enables printf output.",
          "long fact(int n): Returns long to hold larger factorial products.",
          "(n <= 1) ? 1 : n * fact(n - 1);: Base case returns 1; recursive case multiplies n by fact(n - 1).",
          "int main(): Calls fact(5) and prints '5! = 120'."
        ),
        CompilerLanguage.CPP to listOf(
          "#include <iostream> & using namespace std;: Imports cout.",
          "long fact(int n): Identical base-case and recursive ternary step.",
          "int main(): Evaluates fact(5) and prints '5! = 120'."
        ),
        CompilerLanguage.JAVA to listOf(
          "public class Main: Required Java wrapper class.",
          "static long fact(int n): Base case (n <= 1) stops stack growth; otherwise multiplies n by fact(n - 1).",
          "main(): Prints '5! = 120'."
        ),
        CompilerLanguage.PYTHON to listOf(
          "def fact(n): Defines recursive factorial function.",
          "return 1 if n <= 1 else n * fact(n - 1): Handles base case 0/1 and shrinks n by 1 each call.",
          "print(\"5! =\", fact(5)): Outputs '5! = 120'."
        )
      ),
      dryRunTitle = "Call Stack Trace of fact(5)",
      dryRunRows = listOf(
        DsaDryRunRow("1", "Push fact(5)", "n=5, wait fact(4)", "Paused waiting for 5 * fact(4)."),
        DsaDryRunRow("2", "Push fact(4)", "n=4, wait fact(3)", "Paused waiting for 4 * fact(3)."),
        DsaDryRunRow("3", "Push fact(3)", "n=3, wait fact(2)", "Paused waiting for 3 * fact(2)."),
        DsaDryRunRow("4", "Push fact(2)", "n=2, wait fact(1)", "Paused waiting for 2 * fact(1)."),
        DsaDryRunRow("5", "fact(1) returns 1", "BASE CASE", "Returns 1 to fact(2)."),
        DsaDryRunRow("6", "Unwind 2->3->4->5", "2 -> 6 -> 24 -> 120", "Final answer 120 returned to main!")
      ),
      complexityRows = listOf(
        DsaComplexityRow("Factorial (fact(N))", "O(N)", "O(N)", "O(N)", "O(N) stack"),
        DsaComplexityRow("Binary Search (Rec)", "O(1)", "O(log N)", "O(log N)", "O(log N)"),
        DsaComplexityRow("Naive Fibonacci", "O(2^N)", "O(2^N)", "O(2^N)", "O(N) stack"),
        DsaComplexityRow("Subsets / Power Set", "O(2^N)", "O(2^N)", "O(2^N)", "O(N) stack")
      ),
      commonMistakes = listOf(
        "Missing the base case or forgetting to shrink input toward it—guarantees StackOverflowError!",
        "Ignoring recursion stack memory and claiming recursive functions use O(1) space.",
        "Using naive branching recursion on overlapping subproblems like `fib(n) = fib(n-1) + fib(n-2)` (exponential O(2^N)!).",
        "Testing `n == 1` only and passing `n = 0` or negative input (use `n <= 1`)."
      ),
      interviewQas = listOf(
        DsaQaItem(
          "What is the difference between iteration and recursion?",
          "Iteration repeats using explicit loop counters and usually O(1) space. Recursion repeats by pushing stack frames onto the Call Stack (O(depth) space), making nested/branching logic much cleaner."
        ),
        DsaQaItem(
          "What is a Stack Overflow error and how do you avoid it?",
          "It happens when active call-stack frames exceed OS thread stack memory (typically a few thousand calls in Python/Java). Avoid it with valid base cases, converting linear recursion to loops, or optimizing depth."
        ),
        DsaQaItem(
          "Why is naive recursive Fibonacci O(2^N)?",
          "Each call branches into 2 smaller calls (`n-1` and `n-2`), recalculating the exact same smaller values exponentially many times. Caching results (DP/Memoization) drops it to O(N)."
        )
      ),
      practiceExercises = listOf(
        DsaExerciseItem("Reverse String Recursively", "Reverse a character array without using a loop.", "Swap outer indices (l, r) and recurse on (l + 1, r - 1) until l >= r.", "Easy"),
        DsaExerciseItem("Fast Power pow(x, n)", "Compute x^n in O(log N) calls.", "Square half = pow(x, n / 2); multiply by x once more if n is odd.", "Medium"),
        DsaExerciseItem("Generate All Subsets", "Return the power set of distinct integers.", "At each index, make two recursive branches: exclude current item or include current item.", "Medium")
      ),
      keyPoints = listOf(
        "Every valid recursion needs a reachable Base Case and a shrinking Recursive Case.",
        "Each active call consumes stack-frame memory -> O(depth) space.",
        "Unwinding happens in LIFO order from deepest call back to caller.",
        "Watch for repeated work—switch to Dynamic Programming when subproblems overlap!"
      ),
      lessonSummary = "Recursion is the backbone of Trees, DFS, Divide-and-Conquer, and Backtracking. Draw the call stack or recursion tree whenever you want total clarity on execution order and complexity."
    ),

    DsaTopicId.DYNAMIC_PROGRAMMING to DsaLessonEnrichment(
      topicId = DsaTopicId.DYNAMIC_PROGRAMMING,
      learningObjectives = listOf(
        "Spot the two DP signs: Overlapping Subproblems and Optimal Substructure.",
        "Convert exponential recursive solutions into O(N) Memoization or Tabulation.",
        "Define DP state, base cases, and transition formula cleanly.",
        "Optimize 1D DP space from O(N) down to O(1) when only prior few states are needed."
      ),
      detailedExplanation = "Dynamic Programming (DP) is simply smart recursion/iteration that refuses to solve the same subproblem twice. In naive Fibonacci, computing `fib(7)` recalculates `fib(3)` five separate times! By saving each solved subproblem answer inside a table (`dp[]` or a HashMap), every state is computed exactly ONCE and reused in O(1). Top-Down Memoization starts from the final target recursively and caches results on the fly; Bottom-Up Tabulation fills the table iteratively from base cases upward, avoiding recursion stack overhead.",
      whyAndWhenToUse = "Use DP whenever a problem asks for min/max/count/ways AND exhibits both Optimal Substructure (best big answer builds from best small answers) and Overlapping Subproblems (branches repeat the same parameters).",
      terminology = listOf(
        DsaTerm("Overlapping Subproblems", "Different recursion branches keep asking for the exact same smaller input."),
        DsaTerm("Optimal Substructure", "Optimal solution to the whole problem is composed of optimal solutions to subproblems."),
        DsaTerm("State (`dp[i]`)", "Exact meaning stored inside each table cell (e.g., `i`th Fibonacci number)."),
        DsaTerm("Transition", "Formula computing a new state from smaller already-solved states."),
        DsaTerm("Memoization vs Tabulation", "Top-down recursive caching vs bottom-up iterative table filling.")
      ),
      stepByStepWorking = listOf(
        "Define state `dp[i]` in plain English before coding.",
        "Write base cases directly into the table (`dp[0] = 0`, `dp[1] = 1`).",
        "Derive the recurrence transition (`dp[i] = dp[i - 1] + dp[i - 2]`).",
        "Loop from smallest unsolved state (`i = 2`) up to target (`n`).",
        "Return `dp[n]` (or track only `prev1, prev2` for O(1) space!)."
      ),
      visualDiagramAscii = """
Naive Recursion Tree for fib(5) repeats fib(3) & fib(2)!
           fib(5)
         /        \
     fib(4)      [fib(3)]  <-- Recomputed!
    /      \
 [fib(3)] [fib(2)]

Bottom-Up DP Table (Each cell computed ONCE in O(N)):
  i:    0   1   2   3   4   5   6    7
  dp: [ 0 | 1 | 1 | 2 | 3 | 5 | 8 | 13 ]  => dp[7] = 13!
      """,
      visualFlowCaption = "Replacing the redundant recursion tree with a 1D DP table drops Fibonacci from O(2^N) to O(N).",
      lineByLineExplanations = mapOf(
        CompilerLanguage.C to listOf(
          "#include <stdio.h>: Enables printf output.",
          "int dp[10] = {0, 1};: Initializes base cases dp[0]=0, dp[1]=1 (rest default to 0).",
          "for (int i = 2; i <= 7; i++): Iterates bottom-up solving each state once.",
          "dp[i] = dp[i-1] + dp[i-2];: Transition sums the two already-solved previous cells.",
          "printf(\"fib(7) = %d\\n\", dp[7]);: Prints 'fib(7) = 13'."
        ),
        CompilerLanguage.CPP to listOf(
          "#include <iostream> & <vector>: Imports dynamic array vector.",
          "vector<int> dp(8, 0); dp[1] = 1;: Allocates indices 0..7 with dp[0]=0, dp[1]=1.",
          "for (int i = 2; i <= 7; i++) dp[i] = dp[i-1] + dp[i-2];: Fills DP table left to right.",
          "cout << \"fib(7) = \" << dp[7] << endl;: Outputs 'fib(7) = 13'."
        ),
        CompilerLanguage.JAVA to listOf(
          "int[] dp = new int[8]; dp[1] = 1;: Java zeros the array automatically; sets base dp[1]=1.",
          "for (int i = 2; i <= 7; i++) dp[i] = dp[i-1] + dp[i-2];: Bottom-up recurrence fill.",
          "System.out.println(\"fib(7) = \" + dp[7]);: Prints 'fib(7) = 13'."
        ),
        CompilerLanguage.PYTHON to listOf(
          "dp = [0, 1] + [0] * 6: Creates 8-cell table starting with base cases 0 and 1.",
          "for i in range(2, 8):: Computes states 2 through 7 in order.",
          "dp[i] = dp[i - 1] + dp[i - 2]: Adds previous two cached values.",
          "print(\"fib(7) =\", dp[7]): Outputs 'fib(7) = 13'."
        )
      ),
      dryRunTitle = "Bottom-Up Fibonacci Tabulation up to fib(7)",
      dryRunRows = listOf(
        DsaDryRunRow("Base", "dp=[0, 1, 0, 0, 0, 0, 0, 0]", "dp[0]=0, dp[1]=1", "Set base cases."),
        DsaDryRunRow("i=2", "dp[2] = 1 + 0 = 1", "i=2", "dp[0..2] = [0, 1, 1]."),
        DsaDryRunRow("i=3", "dp[3] = 1 + 1 = 2", "i=3", "dp[0..3] = [0, 1, 1, 2]."),
        DsaDryRunRow("i=4", "dp[4] = 2 + 1 = 3", "i=4", "dp[0..4] = [0, 1, 1, 2, 3]."),
        DsaDryRunRow("i=5", "dp[5] = 3 + 2 = 5", "i=5", "dp[0..5] = [0, 1, 1, 2, 3, 5]."),
        DsaDryRunRow("i=6..7", "dp[6]=8, dp[7]=13", "result=13", "Return dp[7] = 13 in O(N) time!")
      ),
      complexityRows = listOf(
        DsaComplexityRow("Naive Fib (Rec)", "O(2^N)", "O(2^N)", "O(2^N)", "O(N) stack"),
        DsaComplexityRow("Fib Memoization", "O(N)", "O(N)", "O(N)", "O(N)"),
        DsaComplexityRow("Fib Tabulation", "O(N)", "O(N)", "O(N)", "O(N)"),
        DsaComplexityRow("Fib Space-Opt", "O(N)", "O(N)", "O(N)", "O(1)")
      ),
      commonMistakes = listOf(
        "Jumping straight into loops without first defining what `dp[i]` represents clearly.",
        "Off-by-one table size errors (allocating `new int[n]` when you index `dp[n]` — need `n + 1`!).",
        "Filling bottom-up states in the wrong order so dependencies haven't been computed yet.",
        "Confusing Greedy (one local choice forever) with DP (evaluates overlapping choices globally)."
      ),
      interviewQas = listOf(
        DsaQaItem(
          "Top-Down Memoization vs Bottom-Up Tabulation: when is each better?",
          "Memoization is often easier to write from a recursive relation and skips unreachable states. Tabulation avoids recursion stack overflow and is faster in practice because it loops sequentially over contiguous memory."
        ),
        DsaQaItem(
          "How can you optimize Fibonacci DP from O(N) space to O(1)?",
          "Because `dp[i]` only reads `dp[i-1]` and `dp[i-2]`, replace the whole array with two rolling variables `prev2` and `prev1` updated inside the loop."
        ),
        DsaQaItem(
          "How does DP differ from Divide and Conquer?",
          "Divide and Conquer (like Merge Sort) splits into INDEPENDENT non-overlapping subproblems. DP solves OVERLAPPING subproblems and caches their results to prevent redundant work."
        )
      ),
      practiceExercises = listOf(
        DsaExerciseItem("Climbing Stairs", "Count distinct ways to climb N stairs taking 1 or 2 steps at a time.", "It follows the exact Fibonacci recurrence: ways[i] = ways[i-1] + ways[i-2].", "Easy"),
        DsaExerciseItem("House Robber", "Maximize sum of non-adjacent array elements.", "At each house: dp[i] = max(dp[i-1], nums[i] + dp[i-2]).", "Medium"),
        DsaExerciseItem("Coin Change", "Find minimum coins summing to amount (or -1 if impossible).", "dp[a] = min(dp[a], 1 + dp[a - coin]) for every coin <= a.", "Medium")
      ),
      keyPoints = listOf(
        "DP applies to Overlapping Subproblems + Optimal Substructure.",
        "Always write: (1) state meaning, (2) base cases, (3) transition formula.",
        "Tabulation removes recursion stack overhead and improves cache locality.",
        "Rolling variables often cut 1D DP space from O(N) down to O(1)."
      ),
      lessonSummary = "Dynamic Programming transforms exponential brute force into fast polynomial solutions by remembering past subproblem results. Start with the recursive relation, add memoization, then convert to tabulation."
    ),

    DsaTopicId.TIME_COMPLEXITY to DsaLessonEnrichment(
      topicId = DsaTopicId.TIME_COMPLEXITY,
      learningObjectives = listOf(
        "Distinguish Big-O (upper bound), Omega (Ω lower bound), and Theta (Θ tight bound).",
        "Drop constant factors and lower-order terms accurately (`3N^2 + 10N + 5 -> O(N^2)`).",
        "Rank common growth classes from O(1) up to O(2^N) and O(N!).",
        "Compute the complexity of loops, nested loops, halving loops, and sequential steps."
      ),
      detailedExplanation = "Measuring speed with a stopwatch changes depending on your laptop, CPU load, and programming language. Time Complexity solves this by counting how the number of elementary operations scales as input size N grows huge. Big-O notation focuses on the dominant fastest-growing term and drops constant multipliers because for N = 1,000,000, `N^2` (1 trillion ops) dwarfs `100N` (100 million ops). Learning to spot O(1), O(log N), O(N), O(N log N), and O(N^2) on sight lets you predict whether your code finishes in milliseconds or times out before you even run it.",
      whyAndWhenToUse = "Analyze time complexity before writing code for large inputs (e.g., if N <= 100,000, an O(N^2) solution does ~10^10 operations and WILL time out, so you need O(N log N) or O(N)).",
      terminology = listOf(
        DsaTerm("Big-O (O)", "Asymptotic upper bound (typically used for worst-case growth)."),
        DsaTerm("Omega (Ω)", "Asymptotic lower bound (best-case minimum work)."),
        DsaTerm("Theta (Θ)", "Tight bound when upper and lower growth match."),
        DsaTerm("Dominant Term", "Fastest-growing term retained after dropping constants and smaller terms."),
        DsaTerm("Amortized Time", "Average cost per operation across a sequence (e.g., dynamic array append is O(1) amortized).")
      ),
      stepByStepWorking = listOf(
        "Identify the input size variable (usually `N`, or `V` and `E` for graphs).",
        "For sequential code blocks, ADD their complexities and keep the largest.",
        "For nested loops, MULTIPLY inner iterations by outer iterations.",
        "For loops dividing/multiplying the variable by 2 each step (`x /= 2` or `i *= 2`), count O(log N).",
        "Simplify by removing constants (e.g., `2N -> O(N)`) and lower terms (`N^2 + N -> O(N^2)`)."
      ),
      visualDiagramAscii = """
Operations as N Grows (Approx):
  Complexity |  N = 16  |   N = 1,000   |  N = 1,000,000
  -----------+----------+---------------+----------------
  O(1)       |       1  |            1  |              1
  O(log N)   |       4  |           10  |             20
  O(N)       |      16  |        1,000  |      1,000,000
  O(N log N) |      64  |       10,000  |     20,000,000
  O(N^2)     |     256  |    1,000,000  |  10^12 (Slow!)
  O(2^N)     |  65,536  |    Timeout!   |  Heat Death!
      """,
      visualFlowCaption = "Growth table illustrating why O(N log N) beats O(N^2) dramatically as N reaches 1 million.",
      lineByLineExplanations = mapOf(
        CompilerLanguage.C to listOf(
          "#include <stdio.h>: Enables printf output.",
          "int n = 16, steps = 0;: Starts with input n = 16 and zero step counter.",
          "for (int x = n; x > 1; x /= 2) steps++;: Halves x each iteration—runs log2(16) = 4 times!",
          "printf(...): Prints 'Halving steps for N=16: 4 (O(log N))'."
        ),
        CompilerLanguage.CPP to listOf(
          "#include <iostream> & using namespace std;: Imports cout.",
          "int n = 16, steps = 0;: Initializes input size and counter.",
          "for (int x = n; x > 1; x /= 2) steps++;: Cuts x in half each pass -> O(log N).",
          "cout << \"O(log N) steps: \" << steps << endl;: Prints 4."
        ),
        CompilerLanguage.JAVA to listOf(
          "int n = 16, steps = 0;: Declares input size and counter.",
          "for (int x = n; x > 1; x /= 2) steps++;: Integer division halves x each iteration -> 4 steps.",
          "System.out.println(\"O(log N) steps: \" + steps);: Outputs 'O(log N) steps: 4'."
        ),
        CompilerLanguage.PYTHON to listOf(
          "n, steps = 16, 0: Tuple assignment for starting size and counter.",
          "while n > 1:: Runs until n shrinks down to 1.",
          "n //= 2; steps += 1: Floor-divides n by 2 each step -> 4 steps total.",
          "print(\"O(log N) steps:\", steps): Prints 'O(log N) steps: 4'."
        )
      ),
      dryRunTitle = "Halving Loop (`x /= 2`) for N = 16",
      dryRunRows = listOf(
        DsaDryRunRow("Init", "x = 16", "steps = 0", "Condition 16 > 1 is true."),
        DsaDryRunRow("1", "x = 8", "steps = 1", "Halved 16 -> 8."),
        DsaDryRunRow("2", "x = 4", "steps = 2", "Halved 8 -> 4."),
        DsaDryRunRow("3", "x = 2", "steps = 3", "Halved 4 -> 2."),
        DsaDryRunRow("4", "x = 1", "steps = 4", "Condition 1 > 1 is false; exit with 4 steps = log2(16)!")
      ),
      complexityRows = listOf(
        DsaComplexityRow("Array Index Access", "O(1)", "O(1)", "O(1)", "O(1)"),
        DsaComplexityRow("Binary Search", "O(1)", "O(log N)", "O(log N)", "O(1)"),
        DsaComplexityRow("Single Pass Loop", "O(N)", "O(N)", "O(N)", "O(1)"),
        DsaComplexityRow("Merge Sort", "O(N log N)", "O(N log N)", "O(N log N)", "O(N)"),
        DsaComplexityRow("Nested N × N Loops", "O(N^2)", "O(N^2)", "O(N^2)", "O(1)")
      ),
      commonMistakes = listOf(
        "Calling a loop inside a loop automatically O(N^2) when the inner loop only runs a fixed constant (like 26 letters -> O(N)!).",
        "Calling two different input loops `for i in A: for j in B:` O(N^2) instead of O(A * B).",
        "Forgetting hidden costs inside loops—like calling `str.contains()` or `list.remove(0)` inside a `for` loop!",
        "Keeping constants like `O(2N + 5)` instead of simplifying cleanly to `O(N)`."
      ),
      interviewQas = listOf(
        DsaQaItem(
          "What is the complexity of `for (i = 0; i < n; i++) for (j = i; j < n; j++)`?",
          "Total iterations equal n + (n-1) + ... + 1 = n(n+1)/2 = (n^2 + n)/2. Dropping constants and lower terms gives O(N^2)."
        ),
        DsaQaItem(
          "Why does Big-O ignore constant factors?",
          "Big-O describes long-term growth rate as N approaches infinity, independent of CPU clock speed or language runtime overhead."
        ),
        DsaQaItem(
          "What does Amortized O(1) mean?",
          "Even though an occasional operation (like ArrayList resizing) costs O(N), spreading that rare cost across all preceding O(1) pushes makes the average cost per push strictly O(1)."
        )
      ),
      practiceExercises = listOf(
        DsaExerciseItem("Spot the Hidden O(N^2)", "Check why concatenating a string in a loop in Java/Python can be O(N^2).", "Immutable strings copy all prior characters each time; use StringBuilder or list.join().", "Easy"),
        DsaExerciseItem("Nested Doubling Loop", "Find Big-O of outer `i` 1..N and inner `j` doubling `1, 2, 4... <= N`.", "Outer runs N times; inner runs log2(N) times -> O(N log N).", "Easy"),
        DsaExerciseItem("Choose Algorithm by N", "If N = 50,000 and time limit is 1 second (~10^8 ops), which complexities pass?", "O(N) and O(N log N) pass comfortably; O(N^2) (~2.5×10^9) will time out.", "Medium")
      ),
      keyPoints = listOf(
        "Growth order: O(1) < O(log N) < O(N) < O(N log N) < O(N^2) < O(2^N) < O(N!).",
        "Halving/doubling loops run in O(log N); sequential loops add; nested loops multiply.",
        "Always drop constants and lower-order terms in Big-O.",
        "Use distinct variables (e.g., O(M + N) or O(V + E)) for multiple independent inputs."
      ),
      lessonSummary = "Time Complexity is the engineering compass for scalability. Learn to spot loop patterns, hidden library costs, and dominant growth terms so your code stays fast as datasets grow by 1000×."
    ),

    DsaTopicId.SPACE_COMPLEXITY to DsaLessonEnrichment(
      topicId = DsaTopicId.SPACE_COMPLEXITY,
      learningObjectives = listOf(
        "Distinguish Input Space from Auxiliary (extra temporary) Space.",
        "Count memory from newly allocated arrays, maps, AND recursive call-stack frames.",
        "Apply two-pointer in-place patterns to drop auxiliary space from O(N) to O(1).",
        "Reason intelligently about Time-Space Tradeoffs (e.g., HashMap / DP caching)."
      ),
      detailedExplanation = "An algorithm's efficiency has two sides: Time (how fast it finishes) and Space (how much RAM it needs). Total Space equals Input Space (the data given to your function) plus Auxiliary Space (the extra temporary memory your algorithm creates while running). When engineers say 'Space Complexity', they almost always mean Auxiliary Space. Crucially, even if your code never calls `new` or `malloc`, recursive functions still consume O(depth) auxiliary stack memory for paused frames!",
      whyAndWhenToUse = "Optimize space heavily on memory-constrained environments (mobile apps, embedded firmware, huge streaming datasets) using in-place two-pointer edits. Conversely, spend extra space deliberately when caching (HashMaps, Memoization) delivers dramatic speedups.",
      terminology = listOf(
        DsaTerm("Input Space", "Memory occupied by the parameters passed into the algorithm."),
        DsaTerm("Auxiliary Space", "Extra temporary memory allocated by the algorithm (variables, buffers, maps, call stack)."),
        DsaTerm("In-Place Algorithm", "Transforms input directly using O(1) (or O(log N) stack) extra space."),
        DsaTerm("Time-Space Tradeoff", "Spending extra memory (like a HashMap) to reduce runtime—or spending more time to save RAM.")
      ),
      stepByStepWorking = listOf(
        "Exclude the input container when calculating Auxiliary Space.",
        "Count fixed scalar variables (`l`, `r`, `temp`, `sum`) as O(1).",
        "Add memory of any newly created arrays, lists, HashMaps, or DP tables.",
        "Add the maximum simultaneous recursion call-stack depth.",
        "Keep the dominant Big-O growth term."
      ),
      visualDiagramAscii = """
Two Ways to Reverse [1, 2, 3, 4]:

Copy Array Approach -> O(N) Aux Space:
  orig: [1, 2, 3, 4]   copy: [4, 3, 2, 1]  (Extra N cells!)

Two-Pointer In-Place -> O(1) Aux Space:
  Step 1: [1, 2, 3, 4]  swap(a[0], a[3]) -> [4, 2, 3, 1]  (t=1)
           L        R
  Step 2: [4, 2, 3, 1]  swap(a[1], a[2]) -> [4, 3, 2, 1]  (t=2)
              L  R
      """,
      visualFlowCaption = "Two-pointer reversal uses only 3 fixed scalars (l, r, t) for O(1) auxiliary space instead of copying N items.",
      lineByLineExplanations = mapOf(
        CompilerLanguage.C to listOf(
          "#include <stdio.h>: Enables printf output.",
          "int a[] = {1, 2, 3, 4}, l = 0, r = 3;: Input array plus two constant-space pointers.",
          "while (l < r): Stops when pointers meet or cross in the middle.",
          "int t = a[l]; a[l++] = a[r]; a[r--] = t;: Swaps outer elements in-place using one temp variable -> O(1) aux space!",
          "for (int i = 0; i < 4; i++) printf(...): Prints '4 3 2 1 '."
        ),
        CompilerLanguage.CPP to listOf(
          "#include <iostream> & <utility>: Imports cout and std::swap.",
          "int a[] = {1, 2, 3, 4}, l = 0, r = 3;: Input array and two index counters.",
          "while (l < r) swap(a[l++], a[r--]);: In-place swap without allocating any extra array -> O(1) space.",
          "for (int x : a) cout << x << \" \";: Prints '4 3 2 1 '."
        ),
        CompilerLanguage.JAVA to listOf(
          "import java.util.Arrays;: Imports Arrays.toString helper.",
          "int[] a = {1, 2, 3, 4};: Input array modified directly in-place.",
          "for (int l = 0, r = a.length - 1; l < r; l++, r--): Moves both pointers inward simultaneously.",
          "int t = a[l]; a[l] = a[r]; a[r] = t;: Constant-space swap using single temp int.",
          "System.out.println(Arrays.toString(a));: Prints '[4, 3, 2, 1]'."
        ),
        CompilerLanguage.PYTHON to listOf(
          "a = [1, 2, 3, 4]: Input list.",
          "l, r = 0, len(a) - 1: Two constant-space index variables.",
          "while l < r:: Continues while left pointer is strictly before right.",
          "a[l], a[r] = a[r], a[l]: Pythonic tuple swap modifying list in-place (O(1) aux space).",
          "l += 1; r -= 1: Moves pointers inward; prints [4, 3, 2, 1]."
        )
      ),
      dryRunTitle = "In-Place Two-Pointer Reversal of [1, 2, 3, 4]",
      dryRunRows = listOf(
        DsaDryRunRow("Init", "[1, 2, 3, 4]", "l=0, r=3, aux=O(1)", "Pointers at ends; 3 scalars total."),
        DsaDryRunRow("1", "[4, 2, 3, 1]", "t=1, l=1, r=2", "Swapped indices 0 and 3; moved inward."),
        DsaDryRunRow("2", "[4, 3, 2, 1]", "t=2, l=2, r=1", "Swapped indices 1 and 2; moved inward."),
        DsaDryRunRow("Done", "[4, 3, 2, 1]", "l=2 > r=1", "Loop ends; zero extra arrays allocated!")
      ),
      complexityRows = listOf(
        DsaComplexityRow("Two-Pointer Reverse", "O(N)", "O(N)", "O(N)", "O(1)"),
        DsaComplexityRow("Array Copy Reverse", "O(N)", "O(N)", "O(N)", "O(N)"),
        DsaComplexityRow("Quick Sort (Stack)", "O(N log N)", "O(N log N)", "O(N^2)", "O(log N)"),
        DsaComplexityRow("Merge Sort (Buffer)", "O(N log N)", "O(N log N)", "O(N log N)", "O(N)"),
        DsaComplexityRow("2D DP / Adj Matrix", "O(N^2)", "O(N^2)", "O(N^2)", "O(N^2)")
      ),
      commonMistakes = listOf(
        "Ignoring recursion stack depth and claiming DFS or factorial uses O(1) space!",
        "Confusing Output Space with Auxiliary Space (clarify in interviews whether the returned list counts).",
        "Using `s += ch` or array slicing `arr[1:]` inside loops/recursion, silently allocating O(N) copies on every step!",
        "Forgetting that storing a HashMap/visited set over N items costs O(N) space."
      ),
      interviewQas = listOf(
        DsaQaItem(
          "What is the difference between Total Space Complexity and Auxiliary Space?",
          "Total Space includes both the input memory AND temporary memory created by the algorithm. Auxiliary Space counts ONLY the extra temporary memory (variables, new arrays, maps, and recursion stack)."
        ),
        DsaQaItem(
          "Give a classic example of a Time-Space Tradeoff.",
          "Two-Sum: brute force uses O(1) space but O(N^2) time. Adding a HashMap trades O(N) extra space to achieve O(N) time—or Fibonacci DP trades O(N) table space to cut O(2^N) down to O(N)."
        ),
        DsaQaItem(
          "Why does Merge Sort use O(N) space while Quick Sort averages O(log N)?",
          "Merge Sort allocates a temporary buffer of size N to merge sorted halves cleanly. Quick Sort partitions inside the original array, needing memory only for its balanced recursion stack (~log N frames)."
        )
      ),
      practiceExercises = listOf(
        DsaExerciseItem("Remove Duplicates In-Place", "Deduplicate a sorted array returning new length with O(1) space.", "Use a slow write pointer and fast read pointer.", "Easy"),
        DsaExerciseItem("Move Zeroes", "Push all 0s to the end while keeping non-zero order in O(1) space.", "Maintain writeIdx for next non-zero slot and swap forward.", "Easy"),
        DsaExerciseItem("Space-Optimize Climbing Stairs", "Rewrite Climbing Stairs DP from O(N) array down to O(1) space.", "Keep only the previous two step counts.", "Easy")
      ),
      keyPoints = listOf(
        "Auxiliary Space = extra buffers + maps + max simultaneous recursion stack depth.",
        "Scalar variables (`i`, `j`, `temp`) use O(1) constant memory regardless of N.",
        "In-place two-pointer edits reduce O(N) copy buffers down to O(1).",
        "Always weigh Time and Space together—neither metric tells the whole engineering story alone."
      ),
      lessonSummary = "Great engineers balance speed and memory intentionally. Always count hidden call-stack frames and copies alongside explicit allocations, and reach for in-place two-pointer techniques when RAM is tight."
    )
  )
}
