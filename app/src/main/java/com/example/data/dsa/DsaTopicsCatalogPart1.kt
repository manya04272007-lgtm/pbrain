package com.example.data.dsa

import com.example.model.CompilerLanguage
import com.example.model.DsaLanguageExample
import com.example.model.DsaPracticeCategory
import com.example.model.DsaTopicContent
import com.example.model.DsaTopicId

object DsaTopicsCatalogPart1 {
  val topics: List<DsaTopicContent> = listOf(
    DsaTopicContent(
      id = DsaTopicId.ARRAYS,
      introduction = "An array is the foundational building block of computer science. It groups values of the same data type side-by-side in memory so any element can be jumped to instantly using its zero-based index.",
      definition = "A fixed-size (or dynamically resized) linear collection storing homogeneous elements in contiguous memory locations accessible via numeric index `0..n-1`.",
      features = listOf(
        "Contiguous RAM storage improves CPU cache locality.",
        "Zero-based indexing: `address(i) = base_address + i * element_size`.",
        "Constant O(1) read and write by index."
      ),
      types = listOf(
        "1D Static Array (fixed capacity at allocation)",
        "2D / Multi-Dimensional Matrix Array (rows and columns)",
        "Dynamic Array (`vector` in C++, `ArrayList` in Java, `list` in Python)"
      ),
      advantages = listOf(
        "Fastest random access in O(1) time.",
        "Zero per-element pointer memory overhead.",
        "Ideal for Binary Search and prefix sums."
      ),
      disadvantages = listOf(
        "Inserting or deleting in the middle requires O(N) element shifting.",
        "Static arrays cannot grow without allocating a larger block and copying."
      ),
      applications = listOf(
        "Lookup tables, RGB pixel grids, audio sample buffers.",
        "Backing store for Stacks, Queues, Heaps, and Hash Table buckets."
      ),
      workingPrinciple = "Because all elements occupy equal-sized adjacent slots in memory, computing `base + index * bytes` finds any item in one arithmetic step without walking earlier elements.",
      visualDemoCaption = "Try Insert, Delete, and Search below to watch elements shift and highlight by index.",
      algorithmSteps = listOf(
        "Initialize index i = 0 and tracking variable `best = arr[0]`.",
        "Loop while i < n comparing or transforming arr[i].",
        "To insert at pos, shift arr[n-1..pos] one step right before assigning arr[pos]."
      ),
      pseudocode = """INSERT_AT(arr, n, pos, val):
  for i from n down to pos + 1:
    arr[i] = arr[i - 1]
  arr[pos] = val
  return n + 1""",
      timeComplexity = "Access: O(1) | Search (unsorted): O(N) | Insert/Delete (end): O(1) | Insert/Delete (middle): O(N)",
      spaceComplexity = "O(N) contiguous storage for N elements; O(1) auxiliary space for in-place scans.",
      programmingExamples = listOf(
        DsaLanguageExample(CompilerLanguage.C, """#include <stdio.h>
int main() {
    int arr[] = {10, 23, 35, 17, 48};
    int n = 5, maxVal = arr[0];
    for (int i = 1; i < n; i++) {
        if (arr[i] > maxVal) maxVal = arr[i];
    }
    printf("Largest: %d\n", maxVal);
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.CPP, """#include <iostream>
#include <vector>
using namespace std;
int main() {
    vector<int> arr = {10, 23, 35, 17, 48};
    int maxVal = arr[0];
    for (int x : arr) if (x > maxVal) maxVal = x;
    cout << "Largest: " << maxVal << endl;
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.JAVA, """public class Main {
    public static void main(String[] args) {
        int[] arr = {10, 23, 35, 17, 48};
        int maxVal = arr[0];
        for (int x : arr) if (x > maxVal) maxVal = x;
        System.out.println("Largest: " + maxVal);
    }
}"""),
        DsaLanguageExample(CompilerLanguage.PYTHON, """arr = [10, 23, 35, 17, 48]
max_val = arr[0]
for x in arr:
    if x > max_val:
        max_val = x
print("Largest:", max_val)""")
      ),
      relatedPracticeCategory = DsaPracticeCategory.ARRAYS
    ),

    DsaTopicContent(
      id = DsaTopicId.STRINGS,
      introduction = "Strings represent human-readable text inside programs. Internally they behave like character arrays combined with encoding rules such as ASCII or UTF-8.",
      definition = "A contiguous sequence of characters terminated by a null sentinel (`\\0` in C) or paired with an explicit length property.",
      features = listOf(
        "Direct character indexing `s[i]` in O(1) time.",
        "Immutable in Java and Python (concatenation builds a new copy); mutable in C/C++.",
        "Supports slicing, reversal, palindromes, and pattern matching."
      ),
      types = listOf(
        "Mutable Character Arrays (`char[]`, `std::string`, `StringBuilder`)",
        "Immutable Strings (`java.lang.String`, Python `str`)",
        "Null-terminated C Strings vs Length-prefixed Strings"
      ),
      advantages = listOf(
        "Fast character inspection and two-pointer algorithms.",
        "Rich built-in libraries for searching, splitting, and formatting."
      ),
      disadvantages = listOf(
        "Repeated concatenation inside loops on immutable strings costs O(N^2) unless a builder/buffer is used."
      ),
      applications = listOf(
        "Search engines, autocomplete, URL routing, compilers, and DNA sequence analysis."
      ),
      workingPrinciple = "Two pointers (`left = 0`, `right = length - 1`) let us reverse strings or test palindromes cleanly from both ends in a single linear pass.",
      visualDemoCaption = "Watch Traverse, Two-Pointer Reversal, and Character-by-Character Comparison.",
      algorithmSteps = listOf(
        "Set left = 0 and right = length(s) - 1.",
        "While left < right: compare or swap s[left] with s[right].",
        "Advance left++ and decrement right-- until they meet."
      ),
      pseudocode = """IS_PALINDROME(s):
  l = 0, r = len(s) - 1
  while l < r:
    if s[l] != s[r]: return false
    l = l + 1; r = r - 1
  return true""",
      timeComplexity = "Access: O(1) | Traversal / Reverse / Palindrome: O(N) | Substring Search: O(N*M) naive, O(N+M) KMP",
      spaceComplexity = "O(1) auxiliary space for in-place two pointers; O(N) when creating a new string.",
      programmingExamples = listOf(
        DsaLanguageExample(CompilerLanguage.C, """#include <stdio.h>
#include <string.h>
int main() {
    char s[] = "PBrain";
    int l = 0, r = strlen(s) - 1;
    while (l < r) {
        char tmp = s[l]; s[l++] = s[r]; s[r--] = tmp;
    }
    printf("%s\n", s);
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.CPP, """#include <iostream>
#include <algorithm>
using namespace std;
int main() {
    string s = "PBrain";
    reverse(s.begin(), s.end());
    cout << s << endl;
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.JAVA, """public class Main {
    public static void main(String[] args) {
        String s = "PBrain";
        System.out.println(new StringBuilder(s).reverse());
    }
}"""),
        DsaLanguageExample(CompilerLanguage.PYTHON, """s = "PBrain"
print(s[::-1])""")
      ),
      relatedPracticeCategory = DsaPracticeCategory.STRINGS
    ),

    DsaTopicContent(
      id = DsaTopicId.LINKED_LISTS,
      introduction = "Unlike arrays, Linked Lists do not require one giant contiguous block of RAM. Nodes live anywhere in memory and link together like train cars using pointers.",
      definition = "A dynamic linear data structure of nodes where each node stores `data` plus a `next` reference pointing to the following node (or `NULL` at the tail).",
      features = listOf(
        "Dynamic size: grows and shrinks node-by-node without reallocation.",
        "O(1) insertion/deletion once you hold a pointer to the predecessor node.",
        "Sequential access only: no O(1) index jump `list[5]`."
      ),
      types = listOf(
        "Singly Linked List (each node holds `next`)",
        "Doubly Linked List (each node holds both `prev` and `next`)",
        "Circular Linked List (tail points back to `head`)"
      ),
      advantages = listOf(
        "Zero memory waste from pre-allocated unused array capacity.",
        "Instant O(1) insert/delete at head or given predecessor."
      ),
      disadvantages = listOf(
        "O(N) lookup time because you must walk from HEAD.",
        "Extra memory per node for pointer references and poorer CPU cache locality."
      ),
      applications = listOf(
        "Browser Back/Forward history, LRU Cache (Doubly Linked List + HashMap), music playlists, OS process ready lists."
      ),
      workingPrinciple = "To insert a new node after `prev`, point `newNode.next = prev.next`, then update `prev.next = newNode`. No subsequent elements ever move in memory.",
      visualDemoCaption = "Animate pointer traversal from HEAD, O(1) middle insertion, and node bypassing on deletion.",
      algorithmSteps = listOf(
        "Start `curr = head`.",
        "While `curr != NULL`, inspect `curr.data` and follow `curr = curr.next`.",
        "For deletion, keep `prev` one step behind `curr` and set `prev.next = curr.next`."
      ),
      pseudocode = """REVERSE_LIST(head):
  prev = NULL, curr = head
  while curr != NULL:
    nxt = curr.next
    curr.next = prev
    prev = curr
    curr = nxt
  return prev""",
      timeComplexity = "Insert at Head: O(1) | Search / Access k-th: O(N) | Delete given prev: O(1)",
      spaceComplexity = "O(N) for N nodes + pointer overhead; traversal & iterative reversal take O(1) auxiliary space.",
      programmingExamples = listOf(
        DsaLanguageExample(CompilerLanguage.C, """#include <stdio.h>
#include <stdlib.h>
struct Node { int data; struct Node* next; };
int main() {
    struct Node* a = malloc(sizeof(struct Node));
    struct Node* b = malloc(sizeof(struct Node));
    a->data = 10; a->next = b;
    b->data = 20; b->next = NULL;
    for (struct Node* c = a; c; c = c->next) printf("%d ", c->data);
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.CPP, """#include <iostream>
using namespace std;
struct Node { int data; Node* next; Node(int d): data(d), next(nullptr) {} };
int main() {
    Node* head = new Node(10);
    head->next = new Node(20);
    for (Node* c = head; c; c = c->next) cout << c->data << " ";
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.JAVA, """public class Main {
    static class Node { int data; Node next; Node(int d) { data = d; } }
    public static void main(String[] args) {
        Node head = new Node(10);
        head.next = new Node(20);
        for (Node c = head; c != null; c = c.next) System.out.print(c.data + " ");
    }
}"""),
        DsaLanguageExample(CompilerLanguage.PYTHON, """class Node:
    def __init__(self, data, nxt=None):
        self.data, self.next = data, nxt

head = Node(10, Node(20))
curr = head
while curr:
    print(curr.data, end=" ")
    curr = curr.next""")
      ),
      relatedPracticeCategory = DsaPracticeCategory.LINKED_LISTS
    ),

    DsaTopicContent(
      id = DsaTopicId.STACK,
      introduction = "Think of a stack of dinner plates: you place a new plate on top and always pick up the top plate first. That strict rule makes Stack one of the most useful abstractions in programming.",
      definition = "A linear LIFO (Last In, First Out) data structure where both insertion (`push`) and removal (`pop`) happen strictly at one end called `top`.",
      features = listOf(
        "Strict LIFO ordering.",
        "Core operations: `push(x)`, `pop()`, `peek()/top()`, and `isEmpty()`.",
        "Detects overflow (full fixed array) and underflow (pop on empty)."
      ),
      types = listOf(
        "Array-backed Stack",
        "Linked List-backed Dynamic Stack",
        "Monotonic Stack (keeps elements sorted for Next Greater Element)"
      ),
      advantages = listOf(
        "O(1) push, pop, and peek.",
        "Naturally models nested scopes, undo stacks, and function call frames."
      ),
      disadvantages = listOf(
        "No random access to buried elements without popping everything above them."
      ),
      applications = listOf(
        "Balanced parentheses validation, Undo/Redo history, browser call stack, DFS traversal, expression evaluation."
      ),
      workingPrinciple = "A `top` index (starts at -1) increments before writing on `push` and decrements on `pop`, ensuring the newest item is always served first.",
      visualDemoCaption = "Push a custom value onto the vertical stack and watch Pop follow LIFO order.",
      algorithmSteps = listOf(
        "Push(x): if top == capacity - 1 throw Overflow; else arr[++top] = x.",
        "Pop(): if top == -1 throw Underflow; else return arr[top--].",
        "Peek(): return arr[top] without modifying top."
      ),
      pseudocode = """IS_BALANCED(expr):
  stack = empty
  for ch in expr:
    if ch is opening: push(stack, ch)
    else:
      if isEmpty(stack) or not matches(pop(stack), ch): return false
  return isEmpty(stack)""",
      timeComplexity = "Push: O(1) | Pop: O(1) | Peek: O(1)",
      spaceComplexity = "O(N) for N stacked elements.",
      programmingExamples = listOf(
        DsaLanguageExample(CompilerLanguage.C, """#include <stdio.h>
int main() {
    int st[5], top = -1;
    st[++top] = 10; st[++top] = 20;
    printf("Popped: %d\n", st[top--]);
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.CPP, """#include <iostream>
#include <stack>
using namespace std;
int main() {
    stack<int> st;
    st.push(10); st.push(20);
    cout << "Popped: " << st.top() << endl;
    st.pop();
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.JAVA, """import java.util.ArrayDeque;
public class Main {
    public static void main(String[] args) {
        ArrayDeque<Integer> st = new ArrayDeque<>();
        st.push(10); st.push(20);
        System.out.println("Popped: " + st.pop());
    }
}"""),
        DsaLanguageExample(CompilerLanguage.PYTHON, """st = []
st.append(10)
st.append(20)
print("Popped:", st.pop())""")
      ),
      relatedPracticeCategory = DsaPracticeCategory.STACK
    ),

    DsaTopicContent(
      id = DsaTopicId.QUEUE,
      introduction = "Queues work just like a ticket line: the first person who arrives is the first person served. Queues coordinate tasks fairly across operating systems and networks.",
      definition = "A linear FIFO (First In, First Out) data structure where elements enter at `rear` (`enqueue`) and leave from `front` (`dequeue`).",
      features = listOf(
        "Maintains strict arrival order (FIFO).",
        "Tracks `front` for removal and `rear` for insertion.",
        "Circular buffer indexing `(idx + 1) % capacity` avoids wasted slots."
      ),
      types = listOf(
        "Simple Linear Queue",
        "Circular Queue (wrap-around ring buffer)",
        "Double-Ended Queue (`Deque`) and Priority Queue"
      ),
      advantages = listOf(
        "O(1) enqueue and dequeue using linked nodes or circular array.",
        "Fair ordering for asynchronous task scheduling and Breadth-First Search."
      ),
      disadvantages = listOf(
        "Naive linear array queue wastes front slots unless implemented as a Circular Queue."
      ),
      applications = listOf(
        "CPU round-robin scheduling, print spoolers, network packet buffers, BFS level-order graph traversal."
      ),
      workingPrinciple = "New items append at `rear = (rear + 1) % cap` and oldest items leave from `front = (front + 1) % cap`, keeping both ends O(1).",
      visualDemoCaption = "Enqueue custom values at REAR and watch Dequeue always remove the oldest item at FRONT.",
      algorithmSteps = listOf(
        "Enqueue(x): add x at rear pointer and advance rear.",
        "Dequeue(): read item at front pointer and advance front.",
        "Track `count` to cleanly distinguish empty vs full in a circular buffer."
      ),
      pseudocode = """CIRCULAR_ENQUEUE(q, x):
  if size == cap: return FULL
  rear = (rear + 1) % cap
  q[rear] = x
  size = size + 1""",
      timeComplexity = "Enqueue: O(1) | Dequeue: O(1) | Front/Peek: O(1)",
      spaceComplexity = "O(N) capacity.",
      programmingExamples = listOf(
        DsaLanguageExample(CompilerLanguage.C, """#include <stdio.h>
int main() {
    int q[5], front = 0, rear = 0;
    q[rear++] = 10; q[rear++] = 20;
    printf("Dequeued: %d\n", q[front++]);
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.CPP, """#include <iostream>
#include <queue>
using namespace std;
int main() {
    queue<int> q;
    q.push(10); q.push(20);
    cout << "Dequeued: " << q.front() << endl;
    q.pop();
    return 0;
}"""),
        DsaLanguageExample(CompilerLanguage.JAVA, """import java.util.ArrayDeque;
import java.util.Queue;
public class Main {
    public static void main(String[] args) {
        Queue<Integer> q = new ArrayDeque<>();
        q.offer(10); q.offer(20);
        System.out.println("Dequeued: " + q.poll());
    }
}"""),
        DsaLanguageExample(CompilerLanguage.PYTHON, """from collections import deque
q = deque([10, 20])
print("Dequeued:", q.popleft())""")
      ),
      relatedPracticeCategory = DsaPracticeCategory.QUEUE
    )
  )
}
