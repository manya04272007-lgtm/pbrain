package com.example.data.dsanotes

import com.example.model.CompilerLanguage
import com.example.model.DsaNotesDiagramType
import com.example.model.DsaNotesProgramExample
import com.example.model.DsaNotesTopic

internal val dsaNotesTopicsPart1: List<DsaNotesTopic> = listOf(
  // 1. Arrays & Hashing
  DsaNotesTopic(
    id = "arrays_hashing",
    order = 1,
    title = "Arrays & Hashing",
    subtitle = "O(1) lookup tables, frequency maps, prefix sums, and in-place array mechanics",
    knowBeforeYouStart = listOf(
      "Time/space complexity (Big-O)",
      "Array indexing, traversal, in-place updates",
      "HashMap / HashSet: O(1) lookup, counting frequencies",
      "Prefix sums",
      "Sorting basics (O(n log n))"
    ),
    introduction = "Arrays store homogeneous elements in contiguous memory, giving instant index access, while HashMaps and HashSets trade extra memory for expected O(1) membership checks and frequency tracking. Mastering how to combine array scans with hashing unlocks almost every warm-up and medium screening question.",
    definition = "An Array is a fixed- or dynamically-sized contiguous sequence indexed by integer offsets (address = base + i * elementSize). A Hash Table maps keys through a hash function h(key) % capacity into buckets for amortized O(1) insert, delete, and lookup.",
    detailedExplanation = "In interviews, brute-force nested loops check every pair in O(n^2). Hashing eliminates the inner loop by storing previously seen values, counts, or prefix states so the complement can be queried in O(1). When keys are bounded (such as 26 lowercase letters), a fixed array of size 26 outperforms a general HashMap in constant factors. Prefix sums store cumulative totals prefix[i] = sum(a[0..i-1]), turning any range sum query [l..r] into prefix[r+1] - prefix[l] in O(1).",
    importantConcepts = listOf(
      "Contiguous memory layout -> cache locality and O(1) random read/write.",
      "Complement lookup pattern: store seen[x] so target - x is queried immediately.",
      "Frequency counting via HashMap<T, Int> or int[26] / int[256] for ASCII strings.",
      "Prefix sum + HashMap trick: count subarrays summing to K via seenPrefix[currSum - K].",
      "Boyer-Moore majority voting tracks a single candidate + balance counter in O(1) space."
    ),
    howItWorks = "1) Pass through the array left-to-right maintaining an auxiliary HashMap/HashSet or running prefix metric.\n2) At element x, query whether the needed complement or prior state exists.\n3) Update the map/set only in the right order (check before insert when avoiding self-pairing).\n4) When order does not matter or duplicates must cluster, sort in O(n log n) first.",
    advantages = listOf(
      "Turns O(n^2) search/pair problems into single-pass O(n) solutions.",
      "O(1) random access by index makes swapping, partitioning, and prefix lookups effortless.",
      "Compact ASCII frequency arrays use zero heap allocations and predictable memory."
    ),
    applications = listOf(
      "Two-sum, duplicate detection, anagram grouping, and deduplication.",
      "Fast range sum queries, rolling checksums, and histogram / top-K frequency analytics.",
      "In-place array rotation, matrix transforms, and state indexing."
    ),
    syntaxSummary = "Hash lookup: if (target - x in seen) return [seen[target - x], i]; seen[x] = i\nPrefix sum: prefix[i + 1] = prefix[i] + nums[i]; range(l, r) = prefix[r + 1] - prefix[l]",
    diagramType = DsaNotesDiagramType.ARRAYS_HASHING,
    diagramCaption = "Contiguous array indices mapped to HashMap buckets for O(1) complement lookup.",
    timeComplexity = "Array access: O(1) | Linear scan: O(n) | HashMap insert/lookup: O(1) avg, O(n) worst | Sort: O(n log n)",
    spaceComplexity = "In-place array ops: O(1) | Frequency array [26]: O(1) | HashMap / HashSet: O(n)",
    interviewPrepNotes = listOf(
      "Always clarify whether inputs can contain negative numbers, duplicates, or empty arrays.",
      "For Subarray Sum Equals K, do NOT use sliding window when negatives exist — use Prefix Sum + HashMap.",
      "State the O(n^2) brute-force first, then trade O(n) space with a HashMap for O(n) time."
    ),
    runnableExamples = listOf(
      DsaNotesProgramExample(
        language = CompilerLanguage.C,
        title = "Prefix Sum & Frequency Counter in C",
        problemStatement = "Read n, an array of n integers, and query range [l, r]. Print the range sum using prefix sums and the most frequent element.",
        sourceCode = """
#include <stdio.h>

int main(void) {
    int n;
    if (scanf("%d", &n) != 1) return 0;
    int a[100], pref[101];
    pref[0] = 0;
    for (int i = 0; i < n; i++) {
        scanf("%d", &a[i]);
        pref[i + 1] = pref[i] + a[i];
    }
    int l, r;
    scanf("%d %d", &l, &r);
    int rangeSum = pref[r + 1] - pref[l];

    int freq[1001] = {0}, bestVal = a[0], bestCnt = 0;
    for (int i = 0; i < n; i++) {
        int idx = a[i] + 500;
        if (idx >= 0 && idx <= 1000) {
            freq[idx]++;
            if (freq[idx] > bestCnt) {
                bestCnt = freq[idx];
                bestVal = a[i];
            }
        }
    }
    printf("RangeSum=%d MostFrequent=%d\n", rangeSum, bestVal);
    return 0;
}
""".trimIndent(),
        sampleInput = "6\n2 7 2 11 2 15\n1 4",
        expectedOutput = "RangeSum=22 MostFrequent=2",
        stepByStepExplanation = "Builds prefix array of size n+1 so sum[1..4] = pref[5] - pref[1] = 24 - 2 = 22. Counts occurrences in an offset frequency table to find 2 appearing 3 times.",
        timeComplexity = "O(n)",
        spaceComplexity = "O(n)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.CPP,
        title = "Prefix Sum & Frequency Map in C++",
        problemStatement = "Given n integers and range [l, r], compute the range sum in O(1) after preprocessing and find the mode via unordered_map.",
        sourceCode = """
#include <iostream>
#include <unordered_map>
#include <vector>
using namespace std;

int main() {
    int n;
    if (!(cin >> n)) return 0;
    vector<int> a(n), pref(n + 1, 0);
    unordered_map<int, int> freq;
    int bestVal = 0, bestCnt = 0;
    for (int i = 0; i < n; ++i) {
        cin >> a[i];
        pref[i + 1] = pref[i] + a[i];
        int c = ++freq[a[i]];
        if (c > bestCnt) {
            bestCnt = c;
            bestVal = a[i];
        }
    }
    int l, r;
    cin >> l >> r;
    cout << "RangeSum=" << (pref[r + 1] - pref[l]) << " MostFrequent=" << bestVal << "\n";
    return 0;
}
""".trimIndent(),
        sampleInput = "6\n2 7 2 11 2 15\n1 4",
        expectedOutput = "RangeSum=22 MostFrequent=2",
        stepByStepExplanation = "Computes prefix sums while simultaneously populating an unordered_map frequency counter in one O(n) pass.",
        timeComplexity = "O(n)",
        spaceComplexity = "O(n)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.JAVA,
        title = "Prefix Sum & HashMap Frequency in Java",
        problemStatement = "Compute subarray range sum [l, r] via prefix sums and identify the highest-frequency value using HashMap.",
        sourceCode = """
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int n = sc.nextInt();
        int[] pref = new int[n + 1];
        Map<Integer, Integer> freq = new HashMap<>();
        int bestVal = 0, bestCnt = 0;
        for (int i = 0; i < n; i++) {
            int val = sc.nextInt();
            pref[i + 1] = pref[i] + val;
            int cnt = freq.getOrDefault(val, 0) + 1;
            freq.put(val, cnt);
            if (cnt > bestCnt) {
                bestCnt = cnt;
                bestVal = val;
            }
        }
        int l = sc.nextInt(), r = sc.nextInt();
        System.out.println("RangeSum=" + (pref[r + 1] - pref[l]) + " MostFrequent=" + bestVal);
    }
}
""".trimIndent(),
        sampleInput = "6\n2 7 2 11 2 15\n1 4",
        expectedOutput = "RangeSum=22 MostFrequent=2",
        stepByStepExplanation = "Uses HashMap.getOrDefault for clean frequency updates and pref[r + 1] - pref[l] for exact O(1) range sum.",
        timeComplexity = "O(n)",
        spaceComplexity = "O(n)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.PYTHON,
        title = "Prefix Sum & Counter in Python",
        problemStatement = "Build prefix sums and a frequency dictionary to report range sum [l, r] and the most frequent number.",
        sourceCode = """
import sys
from collections import Counter

data = list(map(int, sys.stdin.read().split()))
if data:
    n = data[0]
    nums = data[1:1 + n]
    l, r = data[1 + n], data[2 + n]
    pref = [0]
    for x in nums:
        pref.append(pref[-1] + x)
    best_val = max(Counter(nums).items(), key=lambda kv: kv[1])[0]
    print(f"RangeSum={pref[r + 1] - pref[l]} MostFrequent={best_val}")
""".trimIndent(),
        sampleInput = "6\n2 7 2 11 2 15\n1 4",
        expectedOutput = "RangeSum=22 MostFrequent=2",
        stepByStepExplanation = "Builds prefix list incrementally and extracts the key with maximum count from collections.Counter.",
        timeComplexity = "O(n)",
        spaceComplexity = "O(n)"
      )
    ),
    expectedQuestionCount = 11
  ),

  // 2. Two Pointers
  DsaNotesTopic(
    id = "two_pointers",
    order = 2,
    title = "Two Pointers",
    subtitle = "Converging endpoints, fast/slow pointers, and in-place O(1)-space partitioning",
    knowBeforeYouStart = listOf(
      "Sorted array properties",
      "Left/right pointer movement",
      "Fast & slow pointers",
      "In-place swapping"
    ),
    introduction = "Two Pointers replaces nested loops over pairs or arrays with two coordinated indices that move monotonically, cutting O(n^2) scans down to O(n) time and O(1) extra space.",
    definition = "Two Pointers is an algorithmic technique where two index variables (either opposite ends l/r moving inward, or same-direction slow/fast pointers) traverse a linear collection based on deterministic comparison rules.",
    detailedExplanation = "Opposite-direction pointers start at l = 0 and r = n - 1 on sorted data or palindromic strings. Comparing nums[l] + nums[r] against target tells us unambiguously whether to advance l (increase sum) or decrement r (decrease sum). Same-direction slow/fast pointers use fast to scan ahead while slow marks the write boundary for in-place filtering or partitioning (e.g., Move Zeroes, Remove Duplicates, Dutch National Flag).",
    importantConcepts = listOf(
      "Monotonic invariant: once l moves right or r moves left, discarded combinations can never be valid.",
      "Opposite-end pointers: pair sum in sorted array, container with most water, palindrome checks.",
      "Read/write (slow/fast) pointers: compress or reorder arrays in-place without extra memory.",
      "Three-way partitioning (low, mid, high): sort 0s, 1s, 2s in a single linear pass.",
      "Duplicate skipping: after finding a 3Sum triplet, skip equal neighbors on both pointers."
    ),
    howItWorks = "1) Decide pointer layout: opposite ends (l=0, r=n-1) or same direction (slow=0, fast=0).\n2) Loop while pointers satisfy termination condition (l < r or fast < n).\n3) Evaluate invariant; advance whichever pointer safely eliminates impossible candidates.\n4) Perform swap or write at slow pointer when keeping elements in-place.",
    advantages = listOf(
      "Strict O(1) auxiliary space (no HashSet/HashMap needed when array is sorted).",
      "Eliminates nested O(n^2) pair iterations down to linear O(n) scans.",
      "Cache-friendly sequential memory access."
    ),
    applications = listOf(
      "Sorted pair/triplet sum, rainwater trapping, and palindrome validation.",
      "In-place deduplication, moving zeroes, and quick-sort / 3-way partitioning.",
      "Merging sorted arrays and comparing version/string backspaces."
    ),
    syntaxSummary = "Opposite: l = 0, r = n - 1; while (l < r) { if (ok) ... else if (tooSmall) l++ else r-- }\nWrite-pointer: slow = 0; for (fast in 0 until n) if (keep(a[fast])) swap(a[slow++], a[fast])",
    diagramType = DsaNotesDiagramType.TWO_POINTERS,
    diagramCaption = "Left (L) and Right (R) pointers converging inward across sorted elements.",
    timeComplexity = "Sorted input: O(n) | Unsorted input requiring sort first: O(n log n)",
    spaceComplexity = "O(1) auxiliary space (or O(log n) to O(n) if sorting is required)",
    interviewPrepNotes = listOf(
      "Always check if sorting destroys required original indices (Two Sum unsorted vs Two Sum II sorted).",
      "In 3Sum, skip duplicates on i, l, AND r to avoid duplicate triplets cleanly.",
      "In Container With Most Water, always move the shorter wall because moving the taller wall can never increase min height while width shrinks."
    ),
    runnableExamples = listOf(
      DsaNotesProgramExample(
        language = CompilerLanguage.C,
        title = "Sorted Pair Sum via Opposite Pointers in C",
        problemStatement = "Given n sorted integers and a target sum, find 1-based indices of the pair summing to target.",
        sourceCode = """
#include <stdio.h>

int main(void) {
    int n, target;
    if (scanf("%d", &n) != 1) return 0;
    int a[100];
    for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    scanf("%d", &target);
    int l = 0, r = n - 1;
    while (l < r) {
        int s = a[l] + a[r];
        if (s == target) {
            printf("%d %d\n", l + 1, r + 1);
            return 0;
        } else if (s < target) {
            l++;
        } else {
            r--;
        }
    }
    printf("-1 -1\n");
    return 0;
}
""".trimIndent(),
        sampleInput = "4\n2 7 11 15\n9",
        expectedOutput = "1 2",
        stepByStepExplanation = "Starts at l=0 (2) and r=3 (15). 17 > 9 -> r=2 (11). 13 > 9 -> r=1 (7). 2+7 == 9 -> prints 1 2.",
        timeComplexity = "O(n)",
        spaceComplexity = "O(1)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.CPP,
        title = "Sorted Pair Sum via Two Pointers in C++",
        problemStatement = "Find 1-based indices in a sorted vector summing to target in O(1) space.",
        sourceCode = """
#include <iostream>
#include <vector>
using namespace std;

int main() {
    int n, target;
    if (!(cin >> n)) return 0;
    vector<int> a(n);
    for (int i = 0; i < n; ++i) cin >> a[i];
    cin >> target;
    int l = 0, r = n - 1;
    while (l < r) {
        int sum = a[l] + a[r];
        if (sum == target) {
            cout << (l + 1) << " " << (r + 1) << "\n";
            return 0;
        }
        if (sum < target) ++l; else --r;
    }
    cout << "-1 -1\n";
    return 0;
}
""".trimIndent(),
        sampleInput = "4\n2 7 11 15\n9",
        expectedOutput = "1 2",
        stepByStepExplanation = "Moves l rightward when sum is too small and r leftward when sum exceeds target.",
        timeComplexity = "O(n)",
        spaceComplexity = "O(1)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.JAVA,
        title = "Sorted Pair Sum in Java",
        problemStatement = "Locate 1-based pair indices using left and right converging pointers.",
        sourceCode = """
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int n = sc.nextInt();
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        int target = sc.nextInt();
        int l = 0, r = n - 1;
        while (l < r) {
            int s = a[l] + a[r];
            if (s == target) {
                System.out.println((l + 1) + " " + (r + 1));
                return;
            }
            if (s < target) l++; else r--;
        }
        System.out.println("-1 -1");
    }
}
""".trimIndent(),
        sampleInput = "4\n2 7 11 15\n9",
        expectedOutput = "1 2",
        stepByStepExplanation = "Classic sorted two-pointer convergence terminating on exact target match.",
        timeComplexity = "O(n)",
        spaceComplexity = "O(1)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.PYTHON,
        title = "Sorted Pair Sum in Python",
        problemStatement = "Find 1-based indices of two numbers in a sorted list summing to target.",
        sourceCode = """
import sys

data = list(map(int, sys.stdin.read().split()))
if data:
    n = data[0]
    a = data[1:1 + n]
    target = data[1 + n]
    l, r = 0, n - 1
    ans = (-1, -1)
    while l < r:
        s = a[l] + a[r]
        if s == target:
            ans = (l + 1, r + 1)
            break
        if s < target:
            l += 1
        else:
            r -= 1
    print(ans[0], ans[1])
""".trimIndent(),
        sampleInput = "4\n2 7 11 15\n9",
        expectedOutput = "1 2",
        stepByStepExplanation = "Checks endpoints sum and narrows [l, r] monotonically until match.",
        timeComplexity = "O(n)",
        spaceComplexity = "O(1)"
      )
    ),
    expectedQuestionCount = 8
  ),

  // 3. Sliding Window
  DsaNotesTopic(
    id = "sliding_window",
    order = 3,
    title = "Sliding Window",
    subtitle = "Dynamic and fixed contiguous subarray/substring ranges maintained in linear time",
    knowBeforeYouStart = listOf(
      "Two pointers",
      "HashMap for window counts",
      "Fixed vs variable size windows",
      "When to shrink the window"
    ),
    introduction = "Sliding Window maintains state over a contiguous range [left..right] so that advancing right adds one element and advancing left removes one element incrementally instead of recomputing from scratch.",
    definition = "A Sliding Window is a pair of indices [left, right] representing a contiguous subarray or substring whose invariant (size k, no duplicates, <= k replacements, or contains all target chars) is updated incrementally in O(1) amortized work per step.",
    detailedExplanation = "Two distinct flavors appear in interviews. Fixed-size windows (size k) expand until right - left + 1 == k, record the answer, and slide both left and right forward together. Variable-size windows expand right to satisfy or grow a candidate window; whenever the window violates the constraint (e.g., duplicate character, or windowLen - maxFreq > k), a while loop shrinks left until the window is valid again (or for Minimum Window Substring, shrinks while valid to minimize length).",
    importantConcepts = listOf(
      "Each index enters the window once (right++) and leaves at most once (left++) -> O(n) total.",
      "Fixed window: Permutation in String, Max Sum of Subarray Size K, Sliding Window Max (Deque).",
      "Variable longest window: shrink WHILE invalid, update best AFTER window becomes valid.",
      "Variable shortest window: expand until valid, update best WHILE valid as you shrink left.",
      "Have/Need pattern avoids scanning 26 alphabet counts at every step."
    ),
    howItWorks = "1) Initialize left = 0, window state (sum / map / set / deque), and best answer.\n2) Loop right from 0 to n-1 and include element arr[right] into window state.\n3) Shrink left while window constraint is broken (for longest) or satisfied (for shortest).\n4) Update optimal answer using valid window [left..right].",
    advantages = listOf(
      "Converts O(n*k) or O(n^2) contiguous subarray problems to linear O(n).",
      "Works seamlessly with HashMaps, frequency arrays, sets, or monotonic deques."
    ),
    applications = listOf(
      "Longest unique substring, minimum covering substring, anagram/permutation matching.",
      "Network throughput monitoring, moving averages, and streaming max/min metrics."
    ),
    syntaxSummary = "left = 0\nfor (right in 0 until n) {\n  add(s[right])\n  while (invalid()) { remove(s[left]); left++ }\n  best = max(best, right - left + 1)\n}",
    diagramType = DsaNotesDiagramType.SLIDING_WINDOW,
    diagramCaption = "Contiguous active window [L..R] expanding right and shrinking left cleanly.",
    timeComplexity = "O(n) amortized across both left and right pointers",
    spaceComplexity = "O(1) for fixed alphabet (26/128) or O(k) for general HashMap / Deque",
    interviewPrepNotes = listOf(
      "Know clearly whether you shrink while INVALID (find longest) or shrink while VALID (find shortest).",
      "Sliding Window assumes monotonic add/remove behavior — if negative numbers break monotonicity, consider Prefix Sum + HashMap.",
      "In Longest Repeating Character Replacement, maxFreq only needs to increase (no need to decrement on shrink for O(n))."
    ),
    runnableExamples = listOf(
      DsaNotesProgramExample(
        language = CompilerLanguage.C,
        title = "Longest Substring Without Repeating Characters in C",
        problemStatement = "Read a string without spaces and compute the length of the longest substring with all unique characters.",
        sourceCode = """
#include <stdio.h>
#include <string.h>

int main(void) {
    char s[1005];
    if (scanf("%1000s", s) != 1) return 0;
    int lastIdx[256];
    for (int i = 0; i < 256; i++) lastIdx[i] = -1;
    int left = 0, best = 0;
    for (int right = 0; s[right] != '\0'; right++) {
        unsigned char c = (unsigned char)s[right];
        if (lastIdx[c] >= left) {
            left = lastIdx[c] + 1;
        }
        lastIdx[c] = right;
        int len = right - left + 1;
        if (len > best) best = len;
    }
    printf("%d\n", best);
    return 0;
}
""".trimIndent(),
        sampleInput = "abcabcbb",
        expectedOutput = "3",
        stepByStepExplanation = "Jumps left directly past the previous occurrence of any repeated character inside [left..right].",
        timeComplexity = "O(n)",
        spaceComplexity = "O(1)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.CPP,
        title = "Longest Unique Substring in C++",
        problemStatement = "Use an ASCII last-seen table to track the longest window without duplicate characters.",
        sourceCode = """
#include <algorithm>
#include <iostream>
#include <string>
#include <vector>
using namespace std;

int main() {
    string s;
    if (!(cin >> s)) return 0;
    vector<int> lastIdx(256, -1);
    int left = 0, best = 0;
    for (int right = 0; right < (int)s.size(); ++right) {
        unsigned char c = s[right];
        if (lastIdx[c] >= left) left = lastIdx[c] + 1;
        lastIdx[c] = right;
        best = max(best, right - left + 1);
    }
    cout << best << "\n";
    return 0;
}
""".trimIndent(),
        sampleInput = "abcabcbb",
        expectedOutput = "3",
        stepByStepExplanation = "Maintains unique window [left..right] and updates max length at every character.",
        timeComplexity = "O(n)",
        spaceComplexity = "O(1)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.JAVA,
        title = "Longest Unique Substring in Java",
        problemStatement = "Compute maximum length of a substring with no repeating characters.",
        sourceCode = """
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNext()) return;
        String s = sc.next();
        int[] lastIdx = new int[256];
        Arrays.fill(lastIdx, -1);
        int left = 0, best = 0;
        for (int right = 0; right < s.length(); right++) {
            char c = s.charAt(right);
            if (lastIdx[c] >= left) left = lastIdx[c] + 1;
            lastIdx[c] = right;
            best = Math.max(best, right - left + 1);
        }
        System.out.println(best);
    }
}
""".trimIndent(),
        sampleInput = "abcabcbb",
        expectedOutput = "3",
        stepByStepExplanation = "Tracks last seen position per character and adjusts left boundary in O(1).",
        timeComplexity = "O(n)",
        spaceComplexity = "O(1)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.PYTHON,
        title = "Longest Unique Substring in Python",
        problemStatement = "Find the length of the longest substring without duplicate characters.",
        sourceCode = """
import sys

s = sys.stdin.read().strip()
if s:
    last_idx = {}
    left = 0
    best = 0
    for right, ch in enumerate(s):
        if ch in last_idx and last_idx[ch] >= left:
            left = last_idx[ch] + 1
        last_idx[ch] = right
        best = max(best, right - left + 1)
    print(best)
""".trimIndent(),
        sampleInput = "abcabcbb",
        expectedOutput = "3",
        stepByStepExplanation = "Stores most recent index of each character and advances left only forward.",
        timeComplexity = "O(n)",
        spaceComplexity = "O(min(n, charset))"
      )
    ),
    expectedQuestionCount = 7
  ),

  // 4. Stack & Queue
  DsaNotesTopic(
    id = "stack_queue",
    order = 4,
    title = "Stack & Queue",
    subtitle = "LIFO/FIFO discipline, monotonic stacks, and double-ended deques",
    knowBeforeYouStart = listOf(
      "LIFO / FIFO",
      "Push/pop/peek O(1)",
      "Monotonic stack concept",
      "Deque"
    ),
    introduction = "Stacks enforce Last-In-First-Out order for nested structures and backtracking state, while Queues enforce First-In-First-Out order for streaming and breadth-first traversal. Monotonic stacks and deques solve next-greater and sliding-window extremum queries in strict O(n).",
    definition = "A Stack supports O(1) push, pop, and peek at one end (top). A Queue supports O(1) enqueue at rear and dequeue at front. A Monotonic Stack preserves sorted increasing or decreasing order among active elements by popping invalidated entries.",
    detailedExplanation = "Whenever a problem compares an element against the most recent unresolved item — matching brackets, evaluating postfix RPN, finding the next warmer day, or computing histogram rectangle spans — a Stack gives instant access to the latest unresolved boundary. Storing indices (rather than raw values) on a monotonic stack gives both the value and distance/width (e.g., i - st.peek() - 1).",
    importantConcepts = listOf(
      "Matching / nesting: push opening tokens, verify top matches closing token.",
      "Monotonic decreasing stack finds the Next Greater Element in O(n) total.",
      "Monotonic increasing stack finds previous & next smaller boundaries (Largest Rectangle in Histogram).",
      "Two-stack Queue amortizes O(1) per operation using an input stack and lazy-transfer output stack.",
      "Deque (double-ended queue) powers O(n) Sliding Window Maximum."
    ),
    howItWorks = "1) Maintain stack of unresolved values or indices.\n2) As element i arrives, pop top elements while monotonic invariant (e.g., temps[top] < temps[i]) holds, recording answers for popped items.\n3) Push current index i onto stack.\n4) Any items remaining at end have no greater element.",
    advantages = listOf(
      "Guarantees O(1) push/pop/peek and O(n) total pops across a whole array.",
      "Cleanly models expression evaluation, call frames, and state undo."
    ),
    applications = listOf(
      "Compiler bracket/tag matching, calculator/RPN evaluation, undo/redo history.",
      "Daily temperatures, stock span, histogram areas, and BFS level queues."
    ),
    syntaxSummary = "Monotonic next greater: while (!st.empty() && a[st.peek()] < a[i]) ans[st.pop()] = i - st_top; st.push(i)",
    diagramType = DsaNotesDiagramType.STACK_QUEUE,
    diagramCaption = "LIFO Stack push/pop at top alongside FIFO Queue front-out / rear-in.",
    timeComplexity = "Push / Pop / Peek: O(1) | Monotonic pass over n items: O(n)",
    spaceComplexity = "O(n) worst-case when all elements remain stacked or queued",
    interviewPrepNotes = listOf(
      "Push INDICES instead of values onto monotonic stacks whenever distance or width is needed.",
      "Always check !stack.isEmpty() before peek() or pop().",
      "For Min Stack, storing (value, minSoFar) pairs or a secondary min-stack guarantees O(1) getMin()."
    ),
    runnableExamples = listOf(
      DsaNotesProgramExample(
        language = CompilerLanguage.C,
        title = "Monotonic Stack: Next Greater Element in C",
        problemStatement = "For each element in an array of n integers, print the next greater element to its right (-1 if none).",
        sourceCode = """
#include <stdio.h>

int main(void) {
    int n;
    if (scanf("%d", &n) != 1) return 0;
    int a[100], ans[100], st[100], top = -1;
    for (int i = 0; i < n; i++) {
        scanf("%d", &a[i]);
        ans[i] = -1;
    }
    for (int i = 0; i < n; i++) {
        while (top >= 0 && a[st[top]] < a[i]) {
            ans[st[top--]] = a[i];
        }
        st[++top] = i;
    }
    for (int i = 0; i < n; i++) {
        printf("%d%s", ans[i], (i + 1 == n) ? "\n" : " ");
    }
    return 0;
}
""".trimIndent(),
        sampleInput = "4\n2 1 2 4",
        expectedOutput = "4 2 4 -1",
        stepByStepExplanation = "Pushes indices onto array-backed stack. When 4 arrives, it resolves both 2 and 2 in O(1) amortized per element.",
        timeComplexity = "O(n)",
        spaceComplexity = "O(n)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.CPP,
        title = "Next Greater Element via std::stack in C++",
        problemStatement = "Compute the next greater element to the right for each item using a monotonic decreasing stack.",
        sourceCode = """
#include <iostream>
#include <stack>
#include <vector>
using namespace std;

int main() {
    int n;
    if (!(cin >> n)) return 0;
    vector<int> a(n), ans(n, -1);
    for (int i = 0; i < n; ++i) cin >> a[i];
    stack<int> st;
    for (int i = 0; i < n; ++i) {
        while (!st.empty() && a[st.top()] < a[i]) {
            ans[st.top()] = a[i];
            st.pop();
        }
        st.push(i);
    }
    for (int i = 0; i < n; ++i) cout << ans[i] << (i + 1 == n ? "\n" : " ");
    return 0;
}
""".trimIndent(),
        sampleInput = "4\n2 1 2 4",
        expectedOutput = "4 2 4 -1",
        stepByStepExplanation = "Each index is pushed once and popped at most once when a strictly larger element appears.",
        timeComplexity = "O(n)",
        spaceComplexity = "O(n)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.JAVA,
        title = "Monotonic Stack with ArrayDeque in Java",
        problemStatement = "Resolve next greater elements in O(n) using Java ArrayDeque as a stack.",
        sourceCode = """
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int n = sc.nextInt();
        int[] a = new int[n], ans = new int[n];
        Arrays.fill(ans, -1);
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        Deque<Integer> st = new ArrayDeque<>();
        for (int i = 0; i < n; i++) {
            while (!st.isEmpty() && a[st.peek()] < a[i]) {
                ans[st.pop()] = a[i];
            }
            st.push(i);
        }
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < n; i++) {
            if (i > 0) sb.append(' ');
            sb.append(ans[i]);
        }
        System.out.println(sb);
    }
}
""".trimIndent(),
        sampleInput = "4\n2 1 2 4",
        expectedOutput = "4 2 4 -1",
        stepByStepExplanation = "Prefer ArrayDeque over legacy Stack in Java for faster non-synchronized LIFO operations.",
        timeComplexity = "O(n)",
        spaceComplexity = "O(n)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.PYTHON,
        title = "Monotonic Decreasing Stack in Python",
        problemStatement = "Find the next greater element for every index in O(n).",
        sourceCode = """
import sys

data = list(map(int, sys.stdin.read().split()))
if data:
    n = data[0]
    a = data[1:1 + n]
    ans = [-1] * n
    st = []
    for i, val in enumerate(a):
        while st and a[st[-1]] < val:
            ans[st.pop()] = val
        st.append(i)
    print(*ans)
""".trimIndent(),
        sampleInput = "4\n2 1 2 4",
        expectedOutput = "4 2 4 -1",
        stepByStepExplanation = "Python list append/pop() gives O(1) stack semantics; resolves all waiting smaller elements cleanly.",
        timeComplexity = "O(n)",
        spaceComplexity = "O(n)"
      )
    ),
    expectedQuestionCount = 8
  ),

  // 5. Binary Search
  DsaNotesTopic(
    id = "binary_search",
    order = 5,
    title = "Binary Search",
    subtitle = "Logarithmic search space halving on sorted arrays and monotonic answer predicates",
    knowBeforeYouStart = listOf(
      "Sorted data / monotonic condition",
      "lo, hi, mid without overflow",
      "Lower bound / upper bound",
      "Binary search on answer"
    ),
    introduction = "Binary Search cuts the remaining search space in half every iteration, turning linear O(n) scans over sorted arrays or monotonic feasibility spaces into O(log n).",
    definition = "Binary Search locates a target or transition boundary inside a monotonic range [lo, hi] by testing midpoint mid = lo + (hi - lo) / 2 and discarding the half guaranteed not to contain the answer.",
    detailedExplanation = "Beyond finding an exact number in a sorted array, interview mastery centers on Lower/Upper Bounds (first index >= target), Rotated Sorted Arrays (at least one half [lo..mid] or [mid..hi] is always strictly sorted), and Binary Search on Answer. Whenever you see 'minimize the maximum' or 'minimum speed/capacity k such that feasible(k) is true', search directly over the numeric answer range [minAns..maxAns] in O(log(range) * checkCost).",
    importantConcepts = listOf(
      "Overflow-safe mid: always write mid = lo + (hi - lo) / 2 instead of (lo + hi) / 2.",
      "Exact match loop: while (lo <= hi) with lo = mid + 1 / hi = mid - 1.",
      "Lower bound template: while (lo < hi) { if (ok(mid)) hi = mid else lo = mid + 1 } -> returns lo.",
      "Binary search on answer: define monotonic predicate canFinish(mid) and find smallest feasible mid.",
      "2D sorted matrix of size m x n maps cleanly to 1D index: row = mid / n, col = mid % n."
    ),
    howItWorks = "1) Establish search bounds [lo, hi] guaranteed to contain the answer.\n2) Compute overflow-safe midpoint mid = lo + (hi - lo) / 2.\n3) Evaluate predicate/comparison at mid.\n4) Shrink either lo or hi past mid cleanly so the loop always terminates without infinite loops.",
    advantages = listOf(
      "Reduces 1,000,000,000 candidates to ~30 comparisons.",
      "O(1) space and trivial to verify monotonically."
    ),
    applications = listOf(
      "Database index lookups, version regression bisecting, rotated array search.",
      "Scheduling & capacity optimization (Koko Eating Bananas, Ship Packages, Allocate Books)."
    ),
    syntaxSummary = "int lo = 0, hi = n - 1;\nwhile (lo <= hi) {\n  int mid = lo + (hi - lo) / 2;\n  if (a[mid] == target) return mid;\n  else if (a[mid] < target) lo = mid + 1; else hi = mid - 1;\n}",
    diagramType = DsaNotesDiagramType.BINARY_SEARCH,
    diagramCaption = "Bounds [lo, mid, hi] halving sorted search interval at each step.",
    timeComplexity = "O(log n) for classic search | O(n log(maxVal)) for binary search on answer",
    spaceComplexity = "O(1) iterative | O(log n) if implemented recursively",
    interviewPrepNotes = listOf(
      "Guard against infinite loops when using while (lo < hi): if hi = mid, mid must round DOWN (lo + (hi - lo) / 2); if lo = mid, mid must round UP.",
      "Always verify empty-array / not-found cases before returning an index.",
      "For duplicates in rotated sorted arrays, handle a[lo] == a[mid] == a[hi] by shrinking lo++ and hi--."
    ),
    runnableExamples = listOf(
      DsaNotesProgramExample(
        language = CompilerLanguage.C,
        title = "Lower Bound & Classic Binary Search in C",
        problemStatement = "Given a sorted array and target, print the exact index or -1 and the lower bound index.",
        sourceCode = """
#include <stdio.h>

int main(void) {
    int n, target;
    if (scanf("%d", &n) != 1) return 0;
    int a[100];
    for (int i = 0; i < n; i++) scanf("%d", &a[i]);
    scanf("%d", &target);
    int lo = 0, hi = n;
    while (lo < hi) {
        int mid = lo + (hi - lo) / 2;
        if (a[mid] >= target) hi = mid;
        else lo = mid + 1;
    }
    int exact = (lo < n && a[lo] == target) ? lo : -1;
    printf("Index=%d LowerBound=%d\n", exact, lo);
    return 0;
}
""".trimIndent(),
        sampleInput = "6\n-1 0 3 5 9 12\n9",
        expectedOutput = "Index=4 LowerBound=4",
        stepByStepExplanation = "Finds first index >= target using [lo, hi) half-open bounds, avoiding off-by-one bugs.",
        timeComplexity = "O(log n)",
        spaceComplexity = "O(1)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.CPP,
        title = "Lower Bound Binary Search in C++",
        problemStatement = "Find exact index and lower bound using overflow-safe midpoint halving.",
        sourceCode = """
#include <iostream>
#include <vector>
using namespace std;

int main() {
    int n, target;
    if (!(cin >> n)) return 0;
    vector<int> a(n);
    for (int i = 0; i < n; ++i) cin >> a[i];
    cin >> target;
    int lo = 0, hi = n;
    while (lo < hi) {
        int mid = lo + (hi - lo) / 2;
        if (a[mid] >= target) hi = mid; else lo = mid + 1;
    }
    int exact = (lo < n && a[lo] == target) ? lo : -1;
    cout << "Index=" << exact << " LowerBound=" << lo << "\n";
    return 0;
}
""".trimIndent(),
        sampleInput = "6\n-1 0 3 5 9 12\n9",
        expectedOutput = "Index=4 LowerBound=4",
        stepByStepExplanation = "Half-open binary search finds first element >= target cleanly in O(log n).",
        timeComplexity = "O(log n)",
        spaceComplexity = "O(1)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.JAVA,
        title = "Overflow-Safe Binary Search in Java",
        problemStatement = "Return exact match index and lower-bound insertion index for sorted array.",
        sourceCode = """
import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int n = sc.nextInt();
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        int target = sc.nextInt();
        int lo = 0, hi = n;
        while (lo < hi) {
            int mid = lo + (hi - lo) / 2;
            if (a[mid] >= target) hi = mid; else lo = mid + 1;
        }
        int exact = (lo < n && a[lo] == target) ? lo : -1;
        System.out.println("Index=" + exact + " LowerBound=" + lo);
    }
}
""".trimIndent(),
        sampleInput = "6\n-1 0 3 5 9 12\n9",
        expectedOutput = "Index=4 LowerBound=4",
        stepByStepExplanation = "Uses lo + (hi - lo) / 2 to avoid integer overflow even on large ranges.",
        timeComplexity = "O(log n)",
        spaceComplexity = "O(1)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.PYTHON,
        title = "Binary Search & Lower Bound in Python",
        problemStatement = "Compute exact index and lower bound position using binary halving.",
        sourceCode = """
import sys

data = list(map(int, sys.stdin.read().split()))
if data:
    n = data[0]
    a = data[1:1 + n]
    target = data[1 + n]
    lo, hi = 0, n
    while lo < hi:
        mid = lo + (hi - lo) // 2
        if a[mid] >= target:
            hi = mid
        else:
            lo = mid + 1
    exact = lo if lo < n and a[lo] == target else -1
    print(f"Index={exact} LowerBound={lo}")
""".trimIndent(),
        sampleInput = "6\n-1 0 3 5 9 12\n9",
        expectedOutput = "Index=4 LowerBound=4",
        stepByStepExplanation = "Converges lo == hi to the first index with value >= target.",
        timeComplexity = "O(log n)",
        spaceComplexity = "O(1)"
      )
    ),
    expectedQuestionCount = 8
  ),

  // 6. Linked List
  DsaNotesTopic(
    id = "linked_list",
    order = 6,
    title = "Linked List",
    subtitle = "Node pointer rewiring, dummy head sentinels, Floyd's cycle detection, and LRU structures",
    knowBeforeYouStart = listOf(
      "Node & pointer basics",
      "Dummy head node",
      "Fast/slow pointers",
      "Iterative pointer reversal"
    ),
    introduction = "A Linked List chains dynamically allocated nodes via next (and optionally prev) pointers, enabling O(1) splice/removal without shifting contiguous memory.",
    definition = "A Linked List is a linear collection of nodes where each node holds data and a reference to the next node (singly linked) or both previous and next nodes (doubly linked), terminated by null.",
    detailedExplanation = "Linked list interview questions reward clean pointer hygiene: save next before reassigning curr.next, attach a dummy sentinel node before head whenever head itself might change or be deleted, and deploy fast/slow pointers (Floyd's tortoise & hare) to find midpoints or detect/locate cycles in O(1) extra space. Combining a HashMap with a Doubly Linked List gives O(1) get/put in an LRU Cache.",
    importantConcepts = listOf(
      "Dummy sentinel node eliminates special-case null checks on head insertion/deletion.",
      "In-place reversal uses 3 pointers: prev = null, curr = head, nextTemp = curr.next.",
      "Fast/slow (2x / 1x) finds the middle node or confirms a cycle; resetting one to head at 1x speed finds cycle entry.",
      "Gap-of-n pointers locates the Nth node from the end in a single pass.",
      "Doubly Linked List + HashMap<Key, Node> enables O(1) LRU Cache eviction and promotion."
    ),
    howItWorks = "1) Create a dummy node pointing to head when building or mutating the head.\n2) Save curr.next BEFORE changing curr.next = prev so the remaining list is not lost.\n3) Use fast = fast.next.next and slow = slow.next while fast != null && fast.next != null.",
    advantages = listOf(
      "O(1) insertion and deletion once you hold the predecessor node.",
      "Dynamic size with zero contiguous reallocation or copying."
    ),
    applications = listOf(
      "LRU/LFU caches, browser history, undo chains, and OS scheduler queues.",
      "Hash table collision buckets and polynomial / big-integer arithmetic."
    ),
    syntaxSummary = "Node dummy(0, head), prev = null, curr = head;\nwhile (curr != null) { next = curr.next; curr.next = prev; prev = curr; curr = next; }",
    diagramType = DsaNotesDiagramType.LINKED_LIST,
    diagramCaption = "Dummy node sentinel and prev / curr / next pointer reversal chain.",
    timeComplexity = "Search / index access: O(n) | Insert / delete at known node: O(1) | Reverse / cycle: O(n)",
    spaceComplexity = "Iterative pointer manipulation: O(1) | Recursive reversal: O(n) call stack",
    interviewPrepNotes = listOf(
      "Draw 3 nodes and trace pointers on paper — especially empty list, 1-node list, and 2-node list.",
      "When splitting a list in Reorder List or Merge Sort, remember to cut mid.next = null to prevent cycles!",
      "Always use a dummy node for Merge Two Sorted Lists, Add Two Numbers, and Remove Nth From End."
    ),
    runnableExamples = listOf(
      DsaNotesProgramExample(
        language = CompilerLanguage.C,
        title = "Iterative Linked List Reversal in C",
        problemStatement = "Build a singly linked list from n integers, reverse it iteratively using prev/curr/next, and print it.",
        sourceCode = """
#include <stdio.h>
#include <stdlib.h>

typedef struct Node {
    int val;
    struct Node* next;
} Node;

int main(void) {
    int n, x;
    if (scanf("%d", &n) != 1) return 0;
    Node dummy = {0, NULL};
    Node* tail = &dummy;
    for (int i = 0; i < n; i++) {
        scanf("%d", &x);
        Node* node = (Node*)malloc(sizeof(Node));
        node->val = x;
        node->next = NULL;
        tail->next = node;
        tail = node;
    }
    Node *prev = NULL, *curr = dummy.next;
    while (curr != NULL) {
        Node* nxt = curr->next;
        curr->next = prev;
        prev = curr;
        curr = nxt;
    }
    for (Node* p = prev; p != NULL; p = p->next) {
        printf("%d%s", p->val, p->next ? " -> " : "\n");
    }
    return 0;
}
""".trimIndent(),
        sampleInput = "5\n1 2 3 4 5",
        expectedOutput = "5 -> 4 -> 3 -> 2 -> 1",
        stepByStepExplanation = "Uses stack-allocated dummy head to construct the list, then reverses every link in-place in O(1) extra space.",
        timeComplexity = "O(n)",
        spaceComplexity = "O(1) extra for reversal"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.CPP,
        title = "Linked List Reversal in C++",
        problemStatement = "Construct a linked list and reverse pointers iteratively in O(1) space.",
        sourceCode = """
#include <iostream>
using namespace std;

struct Node {
    int val;
    Node* next;
    Node(int v) : val(v), next(nullptr) {}
};

int main() {
    int n, x;
    if (!(cin >> n)) return 0;
    Node dummy(0);
    Node* tail = &dummy;
    for (int i = 0; i < n; ++i) {
        cin >> x;
        tail->next = new Node(x);
        tail = tail->next;
    }
    Node* prev = nullptr;
    Node* curr = dummy.next;
    while (curr) {
        Node* nxt = curr->next;
        curr->next = prev;
        prev = curr;
        curr = nxt;
    }
    for (Node* p = prev; p; p = p->next) {
        cout << p->val << (p->next ? " -> " : "\n");
    }
    return 0;
}
""".trimIndent(),
        sampleInput = "5\n1 2 3 4 5",
        expectedOutput = "5 -> 4 -> 3 -> 2 -> 1",
        stepByStepExplanation = "Iteratively redirects curr->next to prev while preserving nxt before overwriting.",
        timeComplexity = "O(n)",
        spaceComplexity = "O(1) extra"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.JAVA,
        title = "Singly Linked List Reversal in Java",
        problemStatement = "Build and reverse a linked list using dummy head and prev/curr/next pointers.",
        sourceCode = """
import java.util.*;

public class Main {
    static class Node {
        int val;
        Node next;
        Node(int v) { val = v; }
    }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int n = sc.nextInt();
        Node dummy = new Node(0), tail = dummy;
        for (int i = 0; i < n; i++) {
            tail.next = new Node(sc.nextInt());
            tail = tail.next;
        }
        Node prev = null, curr = dummy.next;
        while (curr != null) {
            Node nxt = curr.next;
            curr.next = prev;
            prev = curr;
            curr = nxt;
        }
        StringBuilder sb = new StringBuilder();
        for (Node p = prev; p != null; p = p.next) {
            sb.append(p.val).append(p.next != null ? " -> " : "");
        }
        System.out.println(sb);
    }
}
""".trimIndent(),
        sampleInput = "5\n1 2 3 4 5",
        expectedOutput = "5 -> 4 -> 3 -> 2 -> 1",
        stepByStepExplanation = "Standard 3-pointer iterative reversal returning prev as the new head.",
        timeComplexity = "O(n)",
        spaceComplexity = "O(1) extra"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.PYTHON,
        title = "Linked List Reversal in Python",
        problemStatement = "Build a Node list and reverse it iteratively in place.",
        sourceCode = """
import sys

class Node:
    def __init__(self, val=0, nxt=None):
        self.val = val
        self.next = nxt

data = list(map(int, sys.stdin.read().split()))
if data:
    n = data[0]
    dummy = Node()
    tail = dummy
    for x in data[1:1 + n]:
        tail.next = Node(x)
        tail = tail.next
    prev, curr = None, dummy.next
    while curr:
        nxt = curr.next
        curr.next = prev
        prev = curr
        curr = nxt
    out = []
    while prev:
        out.append(str(prev.val))
        prev = prev.next
    print(" -> ".join(out))
""".trimIndent(),
        sampleInput = "5\n1 2 3 4 5",
        expectedOutput = "5 -> 4 -> 3 -> 2 -> 1",
        stepByStepExplanation = "Creates linked nodes via dummy tail and reverses links iteratively.",
        timeComplexity = "O(n)",
        spaceComplexity = "O(1) extra"
      )
    ),
    expectedQuestionCount = 12
  ),

  // 7. Trees
  DsaNotesTopic(
    id = "trees",
    order = 7,
    title = "Trees",
    subtitle = "Recursive DFS traversals, level-order BFS, BST ordering invariants, and path gains",
    knowBeforeYouStart = listOf(
      "Recursion (base case + recursive case)",
      "DFS: pre/in/post order",
      "BFS with a queue (level order)",
      "BST property",
      "Height vs depth"
    ),
    introduction = "Trees model hierarchical data without cycles, making divide-and-conquer recursion on left and right subtrees natural and expressive.",
    definition = "A Binary Tree is a connected acyclic hierarchy where each node has at most two children (left, right). A Binary Search Tree (BST) enforces left subtree values < node.val < right subtree values at every node.",
    detailedExplanation = "Tree interviews revolve around choosing between DFS (recursion / stack) and BFS (queue). Post-order DFS computes bottom-up subtree values like height, balance, diameter, and maximum path sum before combining them at the parent. Pre-order DFS passes top-down constraints like (minBound, maxBound) for BST validation. Level-order BFS freezes queue.size() per loop iteration to process each depth level cleanly.",
    importantConcepts = listOf(
      "Depth vs Height: root has depth 0; height is longest edge/node path down to a leaf.",
      "DFS Orders: Pre (Root-L-R), In (L-Root-R -> sorted in BST!), Post (L-R-Root -> bottom-up).",
      "BFS Level Order: capture levelSize = q.size() before polling children of that level.",
      "BST Validation bug trap: checking only immediate children is WRONG — pass (min, max) bounds down!",
      "Global max vs returned gain: in Diameter & Max Path Sum, update global best with left+right, return single-branch best."
    ),
    howItWorks = "1) Handle base case: if (node == null) return identity value (0, true, null).\n2) Recurse left and right (DFS) or enqueue children level by level (BFS).\n3) Combine child results cleanly at current node.",
    advantages = listOf(
      "O(log n) search, insert, and range queries in balanced BSTs.",
      "Clean recursive decomposition mirrors problem structure directly."
    ),
    applications = listOf(
      "File systems, DOM/AST parsers, B-Trees in databases, and decision trees.",
      "Expression evaluation, autocomplete tries, and hierarchical routing."
    ),
    syntaxSummary = "int dfs(Node* root) {\n  if (!root) return 0;\n  return 1 + max(dfs(root->left), dfs(root->right));\n}",
    diagramType = DsaNotesDiagramType.TREES,
    diagramCaption = "Binary Search Tree hierarchy showing DFS paths and BFS level tiers.",
    timeComplexity = "DFS / BFS traversal: O(n) | Balanced BST lookup: O(log n) avg, O(n) skewed worst",
    spaceComplexity = "O(h) recursion stack (O(log n) balanced, O(n) skewed) | BFS: O(w) max width",
    interviewPrepNotes = listOf(
      "Always clarify whether height/depth counts nodes or edges.",
      "Remember Inorder traversal of a BST yields strictly sorted values — ideal for Kth Smallest.",
      "When solving Diameter or Max Path Sum, distinguish clearly between what updates the global answer (path through root) vs what you return to parent (one branch only)."
    ),
    runnableExamples = listOf(
      DsaNotesProgramExample(
        language = CompilerLanguage.C,
        title = "BST Insert, Inorder & Max Depth in C",
        problemStatement = "Insert n integers into a Binary Search Tree, then print its sorted inorder traversal and height (node count).",
        sourceCode = """
#include <stdio.h>
#include <stdlib.h>

typedef struct Node {
    int val;
    struct Node *left, *right;
} Node;

Node* insert(Node* root, int v) {
    if (!root) {
        Node* n = (Node*)malloc(sizeof(Node));
        n->val = v; n->left = n->right = NULL;
        return n;
    }
    if (v < root->val) root->left = insert(root->left, v);
    else root->right = insert(root->right, v);
    return root;
}

int height(Node* r) {
    if (!r) return 0;
    int lh = height(r->left), rh = height(r->right);
    return 1 + (lh > rh ? lh : rh);
}

void inorder(Node* r) {
    if (!r) return;
    inorder(r->left);
    printf("%d ", r->val);
    inorder(r->right);
}

int main(void) {
    int n, x;
    if (scanf("%d", &n) != 1) return 0;
    Node* root = NULL;
    for (int i = 0; i < n; i++) {
        scanf("%d", &x);
        root = insert(root, x);
    }
    printf("Inorder: ");
    inorder(root);
    printf("| Depth=%d\n", height(root));
    return 0;
}
""".trimIndent(),
        sampleInput = "5\n4 2 7 1 3",
        expectedOutput = "Inorder: 1 2 3 4 7 | Depth=3",
        stepByStepExplanation = "Inserts each value recursively using BST order, prints sorted inorder sequence, and computes max depth bottom-up.",
        timeComplexity = "O(n log n) avg build, O(n) traversal",
        spaceComplexity = "O(h)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.CPP,
        title = "BST Inorder & Max Depth in C++",
        problemStatement = "Build a BST from input values and print sorted inorder output plus tree depth.",
        sourceCode = """
#include <algorithm>
#include <iostream>
using namespace std;

struct Node {
    int val;
    Node *left = nullptr, *right = nullptr;
    Node(int v) : val(v) {}
};

Node* insert(Node* r, int v) {
    if (!r) return new Node(v);
    if (v < r->val) r->left = insert(r->left, v);
    else r->right = insert(r->right, v);
    return r;
}

int depth(Node* r) { return r ? 1 + max(depth(r->left), depth(r->right)) : 0; }

void inorder(Node* r) {
    if (!r) return;
    inorder(r->left);
    cout << r->val << " ";
    inorder(r->right);
}

int main() {
    int n, x;
    if (!(cin >> n)) return 0;
    Node* root = nullptr;
    while (n--) { cin >> x; root = insert(root, x); }
    cout << "Inorder: ";
    inorder(root);
    cout << "| Depth=" << depth(root) << "\n";
    return 0;
}
""".trimIndent(),
        sampleInput = "5\n4 2 7 1 3",
        expectedOutput = "Inorder: 1 2 3 4 7 | Depth=3",
        stepByStepExplanation = "Demonstrates BST insertion, recursive post-order depth, and sorted inorder traversal.",
        timeComplexity = "O(n log n) avg",
        spaceComplexity = "O(h)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.JAVA,
        title = "BST Inorder & Max Depth in Java",
        problemStatement = "Construct a BST, traverse inorder, and compute maximum depth.",
        sourceCode = """
import java.util.*;

public class Main {
    static class Node {
        int val;
        Node left, right;
        Node(int v) { val = v; }
    }
    static Node insert(Node r, int v) {
        if (r == null) return new Node(v);
        if (v < r.val) r.left = insert(r.left, v);
        else r.right = insert(r.right, v);
        return r;
    }
    static int depth(Node r) {
        return r == null ? 0 : 1 + Math.max(depth(r.left), depth(r.right));
    }
    static void inorder(Node r, StringBuilder sb) {
        if (r == null) return;
        inorder(r.left, sb);
        sb.append(r.val).append(' ');
        inorder(r.right, sb);
    }
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        if (!sc.hasNextInt()) return;
        int n = sc.nextInt();
        Node root = null;
        for (int i = 0; i < n; i++) root = insert(root, sc.nextInt());
        StringBuilder sb = new StringBuilder("Inorder: ");
        inorder(root, sb);
        sb.append("| Depth=").append(depth(root));
        System.out.println(sb);
    }
}
""".trimIndent(),
        sampleInput = "5\n4 2 7 1 3",
        expectedOutput = "Inorder: 1 2 3 4 7 | Depth=3",
        stepByStepExplanation = "Recursive BST insert and DFS traversals.",
        timeComplexity = "O(n log n) avg",
        spaceComplexity = "O(h)"
      ),
      DsaNotesProgramExample(
        language = CompilerLanguage.PYTHON,
        title = "BST Inorder & Max Depth in Python",
        problemStatement = "Insert elements into a BST and print inorder sequence and depth.",
        sourceCode = """
import sys

class Node:
    def __init__(self, val):
        self.val = val
        self.left = None
        self.right = None

def insert(root, val):
    if not root:
        return Node(val)
    if val < root.val:
        root.left = insert(root.left, val)
    else:
        root.right = insert(root.right, val)
    return root

def depth(root):
    return 0 if not root else 1 + max(depth(root.left), depth(root.right))

def inorder(root, out):
    if not root:
        return
    inorder(root.left, out)
    out.append(str(root.val))
    inorder(root.right, out)

data = list(map(int, sys.stdin.read().split()))
if data:
    n = data[0]
    root = None
    for x in data[1:1 + n]:
        root = insert(root, x)
    vals = []
    inorder(root, vals)
    print(f"Inorder: {' '.join(vals)} | Depth={depth(root)}")
""".trimIndent(),
        sampleInput = "5\n4 2 7 1 3",
        expectedOutput = "Inorder: 1 2 3 4 7 | Depth=3",
        stepByStepExplanation = "Recursively inserts nodes into BST and evaluates both inorder traversal and depth.",
        timeComplexity = "O(n log n) avg",
        spaceComplexity = "O(h)"
      )
    ),
    expectedQuestionCount = 14
  )
)
