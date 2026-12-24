package com.example.data.dsa

import com.example.model.CompilerLanguage
import com.example.model.DsaComplexityRow
import com.example.model.DsaDryRunRow
import com.example.model.DsaExerciseItem
import com.example.model.DsaLessonEnrichment
import com.example.model.DsaQaItem
import com.example.model.DsaTerm
import com.example.model.DsaTopicId

object DsaLessonEnrichmentsPart1 {
  val enrichments: Map<DsaTopicId, DsaLessonEnrichment> = listOf(
    DsaLessonEnrichment(
      topicId = DsaTopicId.ARRAYS,
      learningObjectives = listOf(
        "Explain how contiguous memory enables O(1) index-based access.",
        "Trace insertion, deletion, and linear scan shifting operations step by step.",
        "Distinguish static fixed arrays from dynamic arrays (`vector`, `ArrayList`, `list`).",
        "Write and analyze array traversal algorithms in C, C++, Java, and Python."
      ),
      detailedExplanation = "Think of an array as a row of numbered lockers placed right next to each other. Because every locker has the same width (for example, 4 bytes for a 32-bit integer) and sits directly beside the next, the computer never needs to count through earlier lockers to find locker #4. It simply calculates `start_address + 4 * 4` and jumps there instantly in a single CPU step.\n\nDynamic arrays (like C++ `std::vector`, Java `ArrayList`, and Python `list`) wrap a contiguous array and automatically allocate a larger block (commonly 1.5x–2x capacity) whenever they run out of room, copying existing elements across. That makes appending O(1) amortized while preserving instant random access.",
      whyAndWhenToUse = "Choose an array whenever you need fast index lookups, compact memory usage, or cache-friendly sequential scans (sliding windows, prefix sums, sorting, binary search). Avoid plain arrays if your workload constantly inserts or deletes items at the front or middle of a large collection.",
      terminology = listOf(
        DsaTerm("Index", "Zero-based integer offset (0 to N-1) identifying a slot inside the array."),
        DsaTerm("Contiguous Memory", "Adjacent RAM addresses allocated back-to-back with no gaps between elements."),
        DsaTerm("Cache Locality", "CPU speed boost from reading neighboring bytes into fast L1/L2 cache together."),
        DsaTerm("Amortized O(1)", "Average cost per append when occasional O(N) resizes are spread over many appends."),
        DsaTerm("In-Place Algorithm", "Modifies the existing array using only O(1) extra temporary variables.")
      ),
      stepByStepWorking = listOf(
        "Allocate N equal-sized slots side-by-side starting at a base memory address.",
        "To read or update `arr[i]`, compute `base + i * sizeof(element)` in O(1) time.",
        "To find the maximum value, assume `maxVal = arr[0]` before starting the scan.",
        "Move index `i` from `1` through `n - 1`, comparing each element against `maxVal`.",
        "Whenever `arr[i] > maxVal`, replace `maxVal` with `arr[i]`.",
        "When inserting at position `pos`, shift items from `n - 1` down to `pos` right by one slot to avoid overwriting data."
      ),
      visualDiagramAscii = """
        Memory Layout (int = 4 bytes, base = 1000):
        +-------+-------+-------+-------+-------+
        |  10   |  23   |  35   |  17   |  48   |
        +-------+-------+-------+-------+-------+
         idx 0   idx 1   idx 2   idx 3   idx 4
         @1000   @1004   @1008   @1012   @1016

        Insert 99 at idx 2 (Shift Right Flow):
        [10, 23, 35, 17, 48, _] -> shift 48, 17, 35 right -> [10, 23, 99, 35, 17, 48]
      """,
      visualFlowCaption = "Elements sit at fixed byte offsets from address 1000. Inserting in the middle pushes trailing items right.",
      lineByLineExplanations = mapOf(
        CompilerLanguage.C to listOf(
          "`#include <stdio.h>` imports `printf` for console output.",
          "`int arr[] = {10, 23, 35, 17, 48};` allocates 5 contiguous integers.",
          "`int n = 5, maxVal = arr[0];` records length and initializes the running maximum to the first element.",
          "`for (int i = 1; i < n; i++)` visits indices 1 through 4 once each.",
          "`if (arr[i] > maxVal) maxVal = arr[i];` updates the maximum whenever a larger value is seen.",
          "`printf(\"Largest: %d\\n\", maxVal);` outputs `Largest: 48` and `return 0;` signals success."
        ),
        CompilerLanguage.CPP to listOf(
          "`#include <iostream>` and `<vector>` provide I/O streams and dynamic arrays.",
          "`vector<int> arr = {10, 23, 35, 17, 48};` creates a heap-backed contiguous dynamic array.",
          "`int maxVal = arr[0];` assumes the first element is the largest so far.",
          "`for (int x : arr)` iterates over every value cleanly without manual index math.",
          "`if (x > maxVal) maxVal = x;` keeps the largest element encountered.",
          "`cout << \"Largest: \" << maxVal << endl;` prints the final result."
        ),
        CompilerLanguage.JAVA to listOf(
          "`int[] arr = {10, 23, 35, 17, 48};` creates a fixed-length Java array object.",
          "`int maxVal = arr[0];` seeds the running maximum with the first element.",
          "`for (int x : arr)` runs an enhanced for-loop over all values safely.",
          "`if (x > maxVal) maxVal = x;` replaces `maxVal` whenever a larger value appears.",
          "`System.out.println(...)` prints `Largest: 48`."
        ),
        CompilerLanguage.PYTHON to listOf(
          "`arr = [10, 23, 35, 17, 48]` creates a Python dynamic list.",
          "`max_val = arr[0]` initializes the maximum using index 0 (safe for negative numbers too).",
          "`for x in arr:` iterates through each element from left to right.",
          "`if x > max_val: max_val = x` updates `max_val` when a greater item is found.",
          "`print(\"Largest:\", max_val)` outputs `Largest: 48`."
        )
      ),
      dryRunTitle = "Find Maximum in [10, 23, 35, 17, 48]",
      dryRunRows = listOf(
        DsaDryRunRow("Init", "[10, 23, 35, 17, 48]", "maxVal=10", "Seed maxVal with arr[0]"),
        DsaDryRunRow("i = 1", "[10, *23, 35, 17, 48]", "arr[1]=23, maxVal=23", "23 > 10 -> update maxVal"),
        DsaDryRunRow("i = 2", "[10, 23, *35, 17, 48]", "arr[2]=35, maxVal=35", "35 > 23 -> update maxVal"),
        DsaDryRunRow("i = 3", "[10, 23, 35, *17, 48]", "arr[3]=17, maxVal=35", "17 <= 35 -> keep maxVal"),
        DsaDryRunRow("i = 4", "[10, 23, 35, 17, *48]", "arr[4]=48, maxVal=48", "48 > 35 -> update maxVal"),
        DsaDryRunRow("Done", "Result = 48", "loop ends", "Print Largest: 48")
      ),
      complexityRows = listOf(
        DsaComplexityRow("Access by Index", "O(1)", "O(1)", "O(1)", "O(1)"),
        DsaComplexityRow("Search (Unsorted)", "O(1)", "O(N)", "O(N)", "O(1)"),
        DsaComplexityRow("Append at End", "O(1)", "O(1)*", "O(N)", "O(1)*"),
        DsaComplexityRow("Insert / Delete Middle", "O(1)", "O(N)", "O(N)", "O(1)"),
        DsaComplexityRow("Find Min / Max", "O(N)", "O(N)", "O(N)", "O(1)")
      ),
      commonMistakes = listOf(
        "Off-by-one loop bounds (`i <= n` instead of `i < n`), causing `ArrayIndexOutOfBoundsException` or garbage memory reads in C/C++.",
        "Initializing `maxVal = 0` instead of `arr[0]` — this breaks completely when all numbers in the array are negative!",
        "Shifting left-to-right during insertion, which accidentally overwrites elements instead of shifting right-to-left.",
        "Calling `erase()` or `remove(0)` inside a loop, turning an expected O(N) task into hidden O(N^2) work."
      ),
      interviewQas = listOf(
        DsaQaItem("Why is array indexing O(1) while linked list indexing is O(N)?", "Arrays store elements contiguously, so `base + index * size` computes the exact memory address directly. Linked list nodes scatter across RAM, forcing you to follow `next` pointers one by one."),
        DsaQaItem("How does a dynamic array achieve O(1) amortized append?", "When full, it doubles its capacity and copies all N items once (cost N). Because the next N appends take O(1) each, the total cost for 2N appends is ~3N, averaging O(1) per append."),
        DsaQaItem("What is the difference between `arr.length` and capacity?", "Length (size) is how many elements currently hold valid data; capacity is the total allocated slot count before a resize is required."),
        DsaQaItem("How do you handle rotating an array by k steps in O(1) extra space?", "Use the 3-reversal trick: reverse the whole array, reverse the first `k % n` elements, then reverse the remaining elements.")
      ),
      practiceExercises = listOf(
        DsaExerciseItem("Second Largest Element", "Find the second distinct largest integer in an array without sorting.", "Track both `first` and `second` maximums in one pass.", "Beginner"),
        DsaExerciseItem("Move Zeros to End", "Shift all zeros to the end while keeping non-zero elements in their relative order, in-place.", "Keep a `write` pointer for the next non-zero position.", "Beginner"),
        DsaExerciseItem("Prefix Sum Range Queries", "Precompute cumulative sums so any subarray sum `[L..R]` returns in O(1).", "`prefix[R + 1] - prefix[L]`.", "Intermediate")
      ),
      keyPoints = listOf(
        "Arrays provide unbeatable O(1) random access and CPU cache efficiency.",
        "Zero-based indexing runs from `0` to `n - 1`.",
        "Inserting or deleting in the middle requires O(N) shifting.",
        "Dynamic arrays grow geometrically for O(1) amortized append."
      ),
      lessonSummary = "Arrays are the bedrock of DSA. Master contiguous indexing, single-pass scanning, right-to-left shifting, and two-pointer techniques before moving to pointer-based structures."
    ),

    DsaLessonEnrichment(
      topicId = DsaTopicId.STRINGS,
      learningObjectives = listOf(
        "Explain how characters are stored using ASCII/UTF-8 inside contiguous memory.",
        "Understand mutability vs immutability across C, C++, Java, and Python.",
        "Apply the two-pointer technique for reversal and palindrome validation in O(1) extra space.",
        "Avoid hidden O(N^2) string concatenation inside loops."
      ),
      detailedExplanation = "Strings store sequences of characters such as names, code, JSON, or DNA sequences. Under the hood, each character maps to a numeric code (for example `'A' = 65`, `'a' = 97`). In C, a string is simply a `char[]` ending with the special null terminator `'\\0'`, so functions like `strlen()` scan until they hit `'\\0'`.\n\nA crucial design difference across languages is **immutability**. In Java and Python, strings cannot be edited in place: doing `s = s + 'x'` inside a loop creates a brand-new copy every time (1 + 2 + ... + N = O(N^2) work). Using `StringBuilder` (Java) or `''.join(parts)` (Python) keeps building strings strictly O(N).",
      whyAndWhenToUse = "Use two-pointer scans for reversing, trimming, and palindrome checks. Use frequency arrays (size 26 or 128) or hash maps for anagrams and sliding-window substring problems. Use mutable buffers whenever assembling large text dynamically.",
      terminology = listOf(
        DsaTerm("Immutable String", "A string object whose characters cannot change after creation (Java `String`, Python `str`)."),
        DsaTerm("Null Terminator (`\\0`)", "Zero-byte marker placed at the end of C strings so loops know where text ends."),
        DsaTerm("Two Pointers", "Pattern using `left` and `right` indices moving toward each other or in the same direction."),
        DsaTerm("Anagram", "Two strings containing the exact same character counts in any order (e.g., `listen` / `silent`)."),
        DsaTerm("Sliding Window", "Dynamic `[l..r]` range that expands and shrinks to track valid substrings in O(N).")
      ),
      stepByStepWorking = listOf(
        "Place `l = 0` on the first character and `r = length - 1` on the last character.",
        "Verify `l < r`; if not, the reversal or check is complete.",
        "Swap `s[l]` and `s[r]` using a temporary character `tmp`.",
        "Advance `l` rightward (`l++`) and `r` leftward (`r--`).",
        "Repeat until both pointers meet in the middle (about `N / 2` swaps total).",
        "Leave the middle character of odd-length strings untouched."
      ),
      visualDiagramAscii = """
        Two-Pointer In-Place Reversal of "PBrain":

        Start:  [ P | B | r | a | i | n ]   Swap s[0] <-> s[5]
                  ^                   ^
                 l=0                 r=5

        Step 2: [ n | B | r | a | i | P ]   Swap s[1] <-> s[4]
                      ^           ^
                     l=1         r=4

        Step 3: [ n | i | r | a | B | P ]   Swap s[2] <-> s[3]
                          ^   ^
                         l=2 r=3

        Done:   [ n | i | a | r | B | P ]   Output: "niarBP"
      """,
      visualFlowCaption = "Two pointers swap opposite characters inward, finishing in N/2 swaps and O(1) extra memory.",
      lineByLineExplanations = mapOf(
        CompilerLanguage.C to listOf(
          "`#include <string.h>` provides `strlen()` to measure the null-terminated string length.",
          "`char s[] = \"PBrain\";` stores 6 characters plus `'\\0'` in mutable stack memory.",
          "`int l = 0, r = strlen(s) - 1;` points `l` to `'P'` and `r` to `'n'`.",
          "`while (l < r)` stops once both indices meet or cross.",
          "`char tmp = s[l]; s[l++] = s[r]; s[r--] = tmp;` swaps characters and moves both pointers inward.",
          "`printf(\"%s\\n\", s);` outputs `niarBP`."
        ),
        CompilerLanguage.CPP to listOf(
          "`#include <algorithm>` imports `std::reverse`.",
          "`string s = \"PBrain\";` creates a mutable `std::string`.",
          "`reverse(s.begin(), s.end());` reverses the characters in-place in O(N) time and O(1) space.",
          "`cout << s << endl;` prints `niarBP`."
        ),
        CompilerLanguage.JAVA to listOf(
          "`String s = \"PBrain\";` creates an immutable Java `String`.",
          "`new StringBuilder(s).reverse()` copies text into a mutable buffer and reverses it in O(N) time.",
          "`System.out.println(...)` prints `niarBP`."
        ),
        CompilerLanguage.PYTHON to listOf(
          "`s = \"PBrain\"` creates an immutable Python `str`.",
          "`s[::-1]` slices the string with step `-1`, building a reversed copy in O(N) time and O(N) space."
        )
      ),
      dryRunTitle = "Reverse \"PBrain\" with Two Pointers",
      dryRunRows = listOf(
        DsaDryRunRow("Init", "\"PBrain\"", "l=0, r=5", "Pointers at both ends"),
        DsaDryRunRow("Swap 1", "\"nBraiP\"", "l=1, r=4, tmp='P'", "Swapped 'P' and 'n'"),
        DsaDryRunRow("Swap 2", "\"niraBP\"", "l=2, r=3, tmp='B'", "Swapped 'B' and 'i'"),
        DsaDryRunRow("Swap 3", "\"niarBP\"", "l=3, r=2, tmp='r'", "Swapped 'r' and 'a'"),
        DsaDryRunRow("Stop", "\"niarBP\"", "l >= r (3 >= 2)", "Loop terminates, print result")
      ),
      complexityRows = listOf(
        DsaComplexityRow("Access s[i]", "O(1)", "O(1)", "O(1)", "O(1)"),
        DsaComplexityRow("Reverse / Palindrome", "O(1)*", "O(N)", "O(N)", "O(1) mutable / O(N) copy"),
        DsaComplexityRow("Loop Concat (+=)", "O(N)", "O(N^2)", "O(N^2)", "O(N)"),
        DsaComplexityRow("Builder / Join", "O(N)", "O(N)", "O(N)", "O(N)"),
        DsaComplexityRow("Substring Search", "O(M)", "O(N+M) KMP", "O(N*M) naive", "O(M) KMP")
      ),
      commonMistakes = listOf(
        "Comparing strings with `==` in Java (checks memory reference) instead of `.equals()` (checks characters).",
        "Using `s += ch` repeatedly inside a loop in Java or Python instead of `StringBuilder` / `list + join`.",
        "Forgetting space for the `'\\0'` null byte when allocating `char[]` buffers in C.",
        "Calling `strlen(s)` inside a `for` loop condition in C (`for (int i=0; i<strlen(s); i++)`), which turns O(N) into O(N^2)."
      ),
      interviewQas = listOf(
        DsaQaItem("Why are Strings immutable in Java and Python?", "Immutability makes strings thread-safe, enables safe hash-code caching for HashMaps/dicts, allows string interning to save RAM, and prevents accidental mutation bugs."),
        DsaQaItem("How do you check if two strings are anagrams in O(N) time?", "Count character frequencies using a 26-slot array (for lowercase English) or a HashMap: increment for `s1`, decrement for `s2`, and confirm every count ends at zero."),
        DsaQaItem("When should you use `StringBuilder` over `String` in Java?", "Whenever concatenating or modifying text inside loops or building dynamic output from many pieces."),
        DsaQaItem("What problem does the KMP algorithm solve?", "KMP avoids re-checking matched characters after a mismatch by precomputing a Longest Prefix Suffix (LPS) table, guaranteeing O(N + M) substring search.")
      ),
      practiceExercises = listOf(
        DsaExerciseItem("Valid Palindrome (Ignore Punctuation)", "Check if a sentence reads the same forward and backward ignoring spaces, casing, and punctuation.", "Use two pointers skipping non-alphanumeric chars.", "Beginner"),
        DsaExerciseItem("First Non-Repeating Character", "Return the index of the first character appearing only once, or `-1`.", "Count frequencies in pass 1, scan left-to-right in pass 2.", "Beginner"),
        DsaExerciseItem("Longest Substring Without Repeating Characters", "Find the max length of a substring containing all unique characters.", "Sliding window + HashMap storing last seen index.", "Intermediate")
      ),
      keyPoints = listOf(
        "Know whether your language's strings are mutable or immutable.",
        "Two pointers make reversal and palindrome checks clean and O(N).",
        "Frequency arrays solve most anagram and character-count problems fast.",
        "Always cache `strlen(s)` in C and use builders in Java/Python loops."
      ),
      lessonSummary = "Strings combine array indexing with text rules. Mastering mutability, two pointers, frequency counting, and sliding windows covers the vast majority of string interview questions."
    ),

    DsaLessonEnrichment(
      topicId = DsaTopicId.LINKED_LISTS,
      learningObjectives = listOf(
        "Contrast contiguous arrays against pointer-linked dynamic nodes.",
        "Trace head/middle insertion and deletion safely without losing list references.",
        "Use iterative `prev/curr/next` pointers to reverse a singly linked list in O(1) space.",
        "Recognize when Doubly Linked Lists and Fast/Slow pointers shine."
      ),
      detailedExplanation = "A Linked List works like a treasure hunt: each clue (node) holds a value plus the address of the next clue. Because nodes never need to sit side-by-side in RAM, adding a new node anywhere only requires rewiring one or two arrows—zero shifting!\n\nThe trade-off is lookup speed: there is no formula to jump straight to node #500. You must start at `HEAD` and follow `next` pointers one node at a time. That makes arrays win for random reads, while linked lists win for frequent insertions/deletions at known positions (such as an LRU Cache combining a HashMap with a Doubly Linked List).",
      whyAndWhenToUse = "Use Linked Lists when building stacks, queues, adjacency lists, or LRU caches that constantly splice nodes at head/tail or via a stored node reference. Prefer arrays/vectors when you need fast indexing, sorting, or tight CPU cache performance.",
      terminology = listOf(
        DsaTerm("Node", "Container storing a payload (`data`) and one or more link pointers (`next`, optional `prev`)."),
        DsaTerm("Head", "Pointer to the very first node; if `head == null`, the list is empty."),
        DsaTerm("Tail", "Final node whose `next` pointer is `null` (or loops back to `head` in a circular list)."),
        DsaTerm("Dummy Node", "Temporary sentinel head node that eliminates special-case code when editing index 0."),
        DsaTerm("Fast & Slow Pointers", "Two runners moving at 2x and 1x speed to find the midpoint or detect cycles in O(1) space.")
      ),
      stepByStepWorking = listOf(
        "Allocate each node independently on the heap with its `data` value.",
        "Link node A's `next` pointer to node B, and set the final node's `next` to `NULL`.",
        "To traverse, assign `curr = head` and loop while `curr != NULL`.",
        "Print or inspect `curr->data`, then advance `curr = curr->next`.",
        "To insert `newNode` after `prev`, ALWAYS assign `newNode.next = prev.next` before `prev.next = newNode`.",
        "To delete `target` after `prev`, rewire `prev.next = target.next` to bypass `target` cleanly."
      ),
      visualDiagramAscii = """
        Singly Linked List:
        HEAD
         |
         v
        [ 10 | * ] --> [ 20 | * ] --> [ 30 | NULL ]

        Reverse Pointer Rewiring Step:
        prev   curr   nxt
        NULL   [10]-> [20]-> [30]-> NULL
               curr.next = prev  (flips arrow left!)
        [10]-> NULL   prev=[10], curr=[20], nxt=[30]
      """,
      visualFlowCaption = "Each node carries data and a pointer to the next node. Reversing flips each arrow while saving `nxt`.",
      lineByLineExplanations = mapOf(
        CompilerLanguage.C to listOf(
          "`struct Node { int data; struct Node* next; };` defines a self-referential node struct.",
          "`malloc(sizeof(struct Node))` allocates nodes `a` and `b` dynamically on the heap.",
          "`a->data = 10; a->next = b;` links node `a` directly to node `b`.",
          "`b->data = 20; b->next = NULL;` marks node `b` as the tail.",
          "`for (struct Node* c = a; c; c = c->next)` walks every node until `c` becomes `NULL`."
        ),
        CompilerLanguage.CPP to listOf(
          "`struct Node` defines a constructor `Node(int d): data(d), next(nullptr) {}` for safe initialization.",
          "`Node* head = new Node(10);` creates the head node on the heap.",
          "`head->next = new Node(20);` links a second node to the head.",
          "`for (Node* c = head; c; c = c->next) cout << c->data << \" \";` prints `10 20`."
        ),
        CompilerLanguage.JAVA to listOf(
          "`static class Node` encapsulates `data` and a `Node next` object reference (defaults to `null`).",
          "`Node head = new Node(10); head.next = new Node(20);` links two nodes cleanly.",
          "`for (Node c = head; c != null; c = c.next)` iterates safely until reaching `null`."
        ),
        CompilerLanguage.PYTHON to listOf(
          "`class Node:` stores `self.data` and optional `self.next` (default `None`).",
          "`head = Node(10, Node(20))` constructs and links both nodes in one readable line.",
          "`while curr:` advances `curr = curr.next` until `None`, printing `10 20`."
        )
      ),
      dryRunTitle = "Reverse List 10 -> 20 -> 30 -> NULL",
      dryRunRows = listOf(
        DsaDryRunRow("Init", "10 -> 20 -> 30", "prev=NULL, curr=10", "Prepare reversal pointers"),
        DsaDryRunRow("Iter 1", "NULL <- 10   20 -> 30", "nxt=20, prev=10, curr=20", "Save nxt, flip 10.next to NULL"),
        DsaDryRunRow("Iter 2", "NULL <- 10 <- 20   30", "nxt=30, prev=20, curr=30", "Save nxt, flip 20.next to 10"),
        DsaDryRunRow("Iter 3", "NULL <- 10 <- 20 <- 30", "nxt=NULL, prev=30, curr=NULL", "Save nxt, flip 30.next to 20"),
        DsaDryRunRow("Return", "30 -> 20 -> 10 -> NULL", "return prev (30)", "New head is 30")
      ),
      complexityRows = listOf(
        DsaComplexityRow("Insert / Delete at Head", "O(1)", "O(1)", "O(1)", "O(1)"),
        DsaComplexityRow("Insert / Delete (given prev)", "O(1)", "O(1)", "O(1)", "O(1)"),
        DsaComplexityRow("Search / Access k-th", "O(1)", "O(N)", "O(N)", "O(1)"),
        DsaComplexityRow("Reverse (Iterative)", "O(N)", "O(N)", "O(N)", "O(1)"),
        DsaComplexityRow("Detect Cycle (Floyd's)", "O(N)", "O(N)", "O(N)", "O(1)")
      ),
      commonMistakes = listOf(
        "Overwriting `prev.next = newNode` BEFORE saving `newNode.next = prev.next`, which drops the rest of the list permanently!",
        "Dereferencing `curr.next` without checking `curr != null`, triggering a `NullPointerException` or segfault.",
        "Forgetting to update `head` when inserting before or deleting the very first node.",
        "Forgetting to call `free()` / `delete` on removed nodes in C/C++ (memory leak)."
      ),
      interviewQas = listOf(
        DsaQaItem("How does Floyd's Cycle Detection algorithm work?", "Move `slow` by 1 step and `fast` by 2 steps. If there is no cycle, `fast` reaches `null`. If there is a cycle, `fast` laps `slow` and they are guaranteed to meet inside the loop in O(N) time and O(1) space."),
        DsaQaItem("How do you find the middle node of a linked list in one pass?", "Advance `slow` by 1 and `fast` by 2 while `fast != null && fast.next != null`. When `fast` finishes, `slow` sits right at the middle."),
        DsaQaItem("Why is a Doubly Linked List required for an LRU Cache?", "To evict or promote any node in O(1) time without searching for its predecessor, each node must know both `prev` and `next`."),
        DsaQaItem("Why do interviews love dummy sentinel nodes?", "A dummy node placed before `head` guarantees even the original head has a valid `prev`, simplifying insertions and deletions to one uniform code path.")
      ),
      practiceExercises = listOf(
        DsaExerciseItem("Middle of Linked List", "Return the middle node of a singly linked list in one traversal.", "Use slow (+1) and fast (+2) pointers.", "Beginner"),
        DsaExerciseItem("Merge Two Sorted Lists", "Combine two sorted linked lists into one sorted list in-place.", "Attach a dummy head and splice the smaller node each step.", "Beginner"),
        DsaExerciseItem("Remove N-th Node From End", "Delete the N-th node from the tail in a single pass.", "Maintain a gap of N steps between `fast` and `slow`.", "Intermediate")
      ),
      keyPoints = listOf(
        "Nodes trade O(1) index access for O(1) pointer rewiring.",
        "Always save `curr.next` before flipping or bypassing pointers.",
        "Dummy nodes remove tricky head edge cases.",
        "Fast/slow pointers solve midpoint and cycle detection in O(1) space."
      ),
      lessonSummary = "Linked Lists teach you how pointers control memory directly. Once you can draw and trace `prev`, `curr`, and `nxt` on paper, reversing, merging, and cycle detection become second nature."
    ),

    DsaLessonEnrichment(
      topicId = DsaTopicId.STACK,
      learningObjectives = listOf(
        "Explain the LIFO (Last In, First Out) rule with real-life examples.",
        "Trace `push`, `pop`, and `peek` operations safely checking overflow and underflow.",
        "Apply a stack to validate balanced parentheses and understand the function call stack.",
        "Recognize when a Monotonic Stack turns O(N^2) problems into O(N)."
      ),
      detailedExplanation = "A Stack enforces one simple discipline: whatever enters last must leave first (**LIFO**). Imagine opening menus inside an app or typing edits in a document—pressing **Undo** always reverses your most recent action first, never the oldest one.\n\nInternally, computers rely on a hardware **call stack** to run every program: calling a function pushes its local variables and return address onto the stack, and returning pops that frame right back off. If recursion never stops, the call stack runs out of space and throws a `StackOverflowError`.",
      whyAndWhenToUse = "Reach for a Stack whenever a problem depends on matching the **most recent unresolved item**: balanced brackets, Undo/Redo, postfix expression evaluation, DFS backtracking, or Next Greater Element (monotonic stack).",
      terminology = listOf(
        DsaTerm("LIFO", "Last In, First Out ordering where the newest item is always removed first."),
        DsaTerm("Top", "Index or pointer tracking the single active end of the stack (`-1` when empty)."),
        DsaTerm("Overflow", "Attempting to `push` onto a full fixed-capacity stack."),
        DsaTerm("Underflow", "Attempting to `pop` or `peek` from an empty stack."),
        DsaTerm("Monotonic Stack", "A stack maintained in strictly increasing or decreasing order to find nearest greater/smaller items in O(N).")
      ),
      stepByStepWorking = listOf(
        "Initialize an empty container with `top = -1`.",
        "On `push(x)`: check capacity; increment `top` and store `arr[top] = x`.",
        "On `peek()`: check `top >= 0`; read `arr[top]` without modifying `top`.",
        "On `pop()`: check `top >= 0`; return `arr[top]` and decrement `top`.",
        "In balanced parentheses checking, push every opening bracket and pop on each closing bracket.",
        "Confirm the popped opening bracket matches AND the stack is completely empty at the end."
      ),
      visualDiagramAscii = """
        LIFO Stack Operations (Push 10, Push 20, Pop):

        Push 10         Push 20         Pop -> returns 20
        |     |         |  20 | <--TOP  |     |
        |  10 | <--TOP  |  10 |         |  10 | <--TOP
        +-----+         +-----+         +-----+
      """,
      visualFlowCaption = "All pushes and pops happen strictly at the top end—20 enters last, so 20 exits first.",
      lineByLineExplanations = mapOf(
        CompilerLanguage.C to listOf(
          "`int st[5], top = -1;` allocates a 5-slot array stack initialized to empty (`top = -1`).",
          "`st[++top] = 10;` increments `top` to 0 then writes `10`.",
          "`st[++top] = 20;` increments `top` to 1 then writes `20`.",
          "`printf(\"Popped: %d\\n\", st[top--]);` reads `st[1]` (20) and decrements `top` back to 0."
        ),
        CompilerLanguage.CPP to listOf(
          "`#include <stack>` brings in the STL `std::stack` container adapter.",
          "`st.push(10); st.push(20);` pushes both items so `20` is on top.",
          "`st.top()` inspects `20` without removing it (`std::stack::pop()` returns `void`).",
          "`st.pop();` removes `20` cleanly."
        ),
        CompilerLanguage.JAVA to listOf(
          "`ArrayDeque<Integer> st = new ArrayDeque<>();` is preferred over legacy `Stack` (unsynchronized and faster).",
          "`st.push(10); st.push(20);` inserts at the top/head of the deque.",
          "`st.pop()` removes and returns `20` in O(1) time."
        ),
        CompilerLanguage.PYTHON to listOf(
          "`st = []` creates a Python list used as a stack.",
          "`st.append(10)` and `st.append(20)` push onto the right end in O(1) amortized time.",
          "`st.pop()` removes and returns `20` in O(1) time."
        )
      ),
      dryRunTitle = "Validate Balanced Brackets \"({[]})\"",
      dryRunRows = listOf(
        DsaDryRunRow("Init", "stack=[]", "expr=\"({[]})\"", "Start empty"),
        DsaDryRunRow("ch='('", "stack=['(']", "opening", "Push '('"),
        DsaDryRunRow("ch='{'", "stack=['(', '{']", "opening", "Push '{'"),
        DsaDryRunRow("ch='['", "stack=['(', '{', '[']", "opening", "Push '['"),
        DsaDryRunRow("ch=']'", "stack=['(', '{']", "pop '[' matches ']'", "OK, continue"),
        DsaDryRunRow("ch='}'", "stack=['(']", "pop '{' matches '}'", "OK, continue"),
        DsaDryRunRow("ch=')'", "stack=[]", "pop '(' matches ')'", "Stack empty -> VALID")
      ),
      complexityRows = listOf(
        DsaComplexityRow("Push(x)", "O(1)", "O(1)*", "O(1)*", "O(1)"),
        DsaComplexityRow("Pop()", "O(1)", "O(1)", "O(1)", "O(1)"),
        DsaComplexityRow("Peek / Top", "O(1)", "O(1)", "O(1)", "O(1)"),
        DsaComplexityRow("Search Element", "O(1)", "O(N)", "O(N)", "O(1)"),
        DsaComplexityRow("Balanced Brackets", "O(1)", "O(N)", "O(N)", "O(N)")
      ),
      commonMistakes = listOf(
        "Popping or calling `top()`/`peek()` on an empty stack without checking `isEmpty()` first.",
        "Forgetting to check `stack.isEmpty()` after scanning brackets — inputs like `\"(((\"` would falsely pass!",
        "Assuming `std::stack::pop()` returns the popped value in C++ (you must read `st.top()` before calling `st.pop()`).",
        "Using `java.util.Stack` in new Java code instead of `ArrayDeque`."
      ),
      interviewQas = listOf(
        DsaQaItem("How do you implement a Queue using two Stacks?", "Push incoming items onto `inStack`. On dequeue, if `outStack` is empty, pop everything from `inStack` into `outStack` to reverse order, then pop from `outStack`. Each element moves at most once -> O(1) amortized."),
        DsaQaItem("How does `MinStack` return the minimum element in O(1)?", "Store a second stack tracking the running minimum at every depth (or push `(value, minSoFar)` pairs)."),
        DsaQaItem("Why is `ArrayDeque` preferred over `Stack` in Java?", "`java.util.Stack` extends `Vector` and synchronizes every method unnecessarily, making it slower in single-threaded code."),
        DsaQaItem("What is a Monotonic Stack used for?", "Problems like Next Greater Element, Daily Temperatures, and Largest Rectangle in Histogram — every element is pushed once and popped at most once, guaranteeing O(N) time.")
      ),
      practiceExercises = listOf(
        DsaExerciseItem("Valid Parentheses", "Determine if a string of `()[]{}` is validly nested and closed.", "Push openings, pop and match on closings.", "Beginner"),
        DsaExerciseItem("Evaluate Postfix (RPN)", "Compute the result of tokens like `[\"2\",\"1\",\"+\",\"3\",\"*\"]`.", "Push numbers; on operator pop `b` then `a` and push `a op b`.", "Intermediate"),
        DsaExerciseItem("Daily Temperatures", "For each day, find how many days until a warmer temperature occurs.", "Maintain a decreasing monotonic stack of indices.", "Intermediate")
      ),
      keyPoints = listOf(
        "Stack = LIFO: last pushed item is always popped first.",
        "`push`, `pop`, and `peek` all run in O(1) time.",
        "Always check empty before popping and full before pushing fixed arrays.",
        "Powering recursion, Undo/Redo, bracket matching, and monotonic stacks."
      ),
      lessonSummary = "Stacks are deceptively simple yet unlock recursion analysis, parsing, DFS, and linear-time monotonic stack patterns."
    ),

    DsaLessonEnrichment(
      topicId = DsaTopicId.QUEUE,
      learningObjectives = listOf(
        "Explain FIFO (First In, First Out) ordering and contrast it with LIFO stacks.",
        "Implement and trace `enqueue`, `dequeue`, and `front` in O(1) time.",
        "Understand why Circular Queues prevent wasted front array slots.",
        "Recognize Deques and Priority Queues in scheduling and BFS."
      ),
      detailedExplanation = "A Queue mirrors a real-world waiting line: whoever arrives first gets served first (**FIFO**). When jobs wait for a printer, network packets queue inside a router, or BFS explores a graph level by level, fairness and breadth depend on a Queue.\n\nA classic beginner trap occurs when implementing a queue with a plain fixed array: each `dequeue` moves `front` forward, leaving dead empty slots behind it until `rear` hits the end even though the array is mostly empty! Wrapping both indices using modulo arithmetic — `idx = (idx + 1) % capacity` — creates a **Circular Queue** that reuses every slot cleanly in O(1).",
      whyAndWhenToUse = "Use a Queue whenever arrival order matters or you need **level-by-level** exploration (BFS shortest path in unweighted graphs, tree level-order traversal, rate limiters, task pipelines). Use a **Deque** when you also need O(1) pops from the back (sliding window maximum).",
      terminology = listOf(
        DsaTerm("FIFO", "First In, First Out: the earliest item added leaves first."),
        DsaTerm("Enqueue", "Insert a new element at the `rear` (back) of the queue."),
        DsaTerm("Dequeue", "Remove and return the oldest element from the `front` of the queue."),
        DsaTerm("Circular Buffer", "Fixed array where `front` and `rear` wrap around via `% capacity`."),
        DsaTerm("Deque", "Double-Ended Queue supporting O(1) insert/remove at both ends.")
      ),
      stepByStepWorking = listOf(
        "Initialize `front = 0`, `rear = -1` (or `0` when pointing to next free slot), and `size = 0`.",
        "On `enqueue(x)`: ensure `size < capacity`, advance `rear = (rear + 1) % capacity`, write `q[rear] = x`, increment `size`.",
        "On `peek()`: ensure `size > 0`, return `q[front]` without changing pointers.",
        "On `dequeue()`: ensure `size > 0`, save `val = q[front]`, advance `front = (front + 1) % capacity`, decrement `size`.",
        "In BFS, enqueue the start node, then repeatedly dequeue `u` and enqueue all unvisited neighbors of `u`."
      ),
      visualDiagramAscii = """
        FIFO Queue (Enqueue 10, Enqueue 20, Dequeue):

        OUT <--- FRONT                       REAR <--- IN
                 +------+------+------+------+
                 |  10  |  20  |      |      |
                 +------+------+------+------+
                    ^      ^
                 front=0 rear=2

        Dequeue returns 10 -> front moves right to index 1 (20 is next)
        Circular wrap: nextIndex = (index + 1) % capacity
      """,
      visualFlowCaption = "Items enter strictly at REAR and exit strictly from FRONT. Circular wrapping reuses vacated slots.",
      lineByLineExplanations = mapOf(
        CompilerLanguage.C to listOf(
          "`int q[5], front = 0, rear = 0;` sets up a linear array queue with empty indices.",
          "`q[rear++] = 10; q[rear++] = 20;` enqueues `10` at index 0 and `20` at index 1.",
          "`printf(\"Dequeued: %d\\n\", q[front++]);` dequeues index 0 (`10`) and advances `front` to 1."
        ),
        CompilerLanguage.CPP to listOf(
          "`#include <queue>` imports `std::queue`.",
          "`q.push(10); q.push(20);` enqueues both values at the rear.",
          "`q.front()` reads `10` (the oldest element) before `q.pop()` removes it."
        ),
        CompilerLanguage.JAVA to listOf(
          "`Queue<Integer> q = new ArrayDeque<>();` creates a fast ring-buffer-backed FIFO queue.",
          "`q.offer(10); q.offer(20);` appends to the rear safely without throwing exceptions.",
          "`q.poll()` removes and returns `10` (or `null` if empty)."
        ),
        CompilerLanguage.PYTHON to listOf(
          "`from collections import deque` imports Python's O(1) double-ended queue.",
          "`q = deque([10, 20])` initializes the queue.",
          "`q.popleft()` removes and returns `10` in O(1) — much faster than `list.pop(0)` which is O(N)!"
        )
      ),
      dryRunTitle = "Circular Queue (cap = 4)",
      dryRunRows = listOf(
        DsaDryRunRow("Init", "[_, _, _, _]", "front=0, rear=0, sz=0", "Queue is empty"),
        DsaDryRunRow("Enq(10)", "[10, _, _, _]", "front=0, rear=1, sz=1", "Insert 10 at rear=0"),
        DsaDryRunRow("Enq(20)", "[10, 20, _, _]", "front=0, rear=2, sz=2", "Insert 20 at rear=1"),
        DsaDryRunRow("Deq()", "[_, 20, _, _]", "front=1, rear=2, sz=1", "Return 10, advance front"),
        DsaDryRunRow("Enq(30,40)", "[_, 20, 30, 40]", "front=1, rear=0, sz=3", "rear wraps (3+1)%4 = 0!"),
        DsaDryRunRow("Enq(50)", "[50, 20, 30, 40]", "front=1, rear=1, sz=4", "Reused slot 0 — queue FULL")
      ),
      complexityRows = listOf(
        DsaComplexityRow("Enqueue", "O(1)", "O(1)", "O(1)", "O(1)"),
        DsaComplexityRow("Dequeue (Deque / Ring)", "O(1)", "O(1)", "O(1)", "O(1)"),
        DsaComplexityRow("Dequeue (Python list.pop(0))", "O(N)", "O(N)", "O(N)", "O(1)"),
        DsaComplexityRow("Front / Peek", "O(1)", "O(1)", "O(1)", "O(1)"),
        DsaComplexityRow("Search", "O(1)", "O(N)", "O(N)", "O(1)")
      ),
      commonMistakes = listOf(
        "Using Python's `list.pop(0)` as a queue dequeue — it shifts all N remaining items and makes BFS slow O(N^2)!",
        "Forgetting to maintain a `size` counter in a circular queue, making `front == rear` ambiguous between empty and full.",
        "Confusing `q.front()` (Queue) with `st.top()` (Stack) in C++.",
        "Not handling underflow when `dequeue()` is called on an empty queue."
      ),
      interviewQas = listOf(
        DsaQaItem("Why is `collections.deque` used instead of `list` for queues in Python?", "`deque` uses linked blocks so `popleft()` is O(1). A Python `list` shifts every remaining element left on `pop(0)`, costing O(N)."),
        DsaQaItem("How does a Circular Queue distinguish empty from full?", "Either keep an explicit `size` counter (`size == 0` vs `size == cap`), or sacrifice one sentinel slot so full is `(rear + 1) % cap == front`."),
        DsaQaItem("What is a Priority Queue and how differs from a FIFO Queue?", "A Priority Queue (usually a Binary Heap) always serves the highest/lowest priority item regardless of arrival time, whereas FIFO strictly serves the earliest arrival."),
        DsaQaItem("How do you implement a Stack using one Queue?", "After pushing `x`, rotate the previous `size - 1` items by popping from front and re-pushing to rear so `x` sits right at the front.")
      ),
      practiceExercises = listOf(
        DsaExerciseItem("Design Circular Queue", "Implement `enQueue`, `deQueue`, `Front`, `Rear`, `isEmpty`, and `isFull` using a fixed array.", "Use modulo `% capacity` and track `count`.", "Beginner"),
        DsaExerciseItem("Recent Calls Counter", "Count how many ping timestamps fall inside `[t - 3000, t]`.", "Enqueue `t`, then pop front while `q.front() < t - 3000`.", "Beginner"),
        DsaExerciseItem("Sliding Window Maximum", "Output the maximum of every contiguous subarray of size `k` in O(N).", "Use a decreasing monotonic `Deque` of indices.", "Advanced")
      ),
      keyPoints = listOf(
        "Queue = FIFO: oldest item in is always first out.",
        "Circular indexing `(idx + 1) % capacity` reuses freed array slots.",
        "Use `ArrayDeque` (Java) and `collections.deque` (Python) for true O(1) dequeue.",
        "Essential engine behind BFS, level-order tree traversal, and scheduling."
      ),
      lessonSummary = "Queues coordinate orderly processing across algorithms and operating systems. Always prefer circular/deque implementations so both ends stay genuinely O(1)."
    )
  ).associateBy { it.topicId }
}
