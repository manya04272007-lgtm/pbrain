package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.BugChallenge
import com.example.model.CodingRiddle
import com.example.model.HomeTopicItem
import com.example.model.InterviewCard
import com.example.model.KeyConcept
import com.example.model.LogicPuzzle
import com.example.model.OutputChallenge
import com.example.model.PracticeProblem
import com.example.model.ProgrammingMeme
import com.example.model.QuizQuestion
import com.example.model.TopicCategory
import com.example.ui.theme.PbrainAmberAccent
import com.example.ui.theme.PbrainCyanSecondary
import com.example.ui.theme.PbrainEmeraldTertiary
import com.example.ui.theme.PbrainIndigoPrimary
import com.example.ui.theme.PbrainRoseAccent
import com.example.ui.theme.PbrainVioletAccent

object PbrainRepository {

  val programmingLanguages: List<HomeTopicItem> = listOf(
    HomeTopicItem(
      id = "lang_c",
      title = "C",
      subtitle = "Basics, Data Structures & System Programming",
      shortDescription = "Basics, DS,\nSystem prog.",
      category = TopicCategory.PROGRAMMING_LANGUAGES,
      tag = "Systems",
      totalLessons = 138,
      difficulty = "Beginner to Advanced",
      accentColor = Color(0xFF2563EB),
      pillBackgroundColor = Color(0xFFDCEAFE),
      pillTextColor = Color(0xFF1E40AF),
      keyConcepts = listOf(
        KeyConcept(
          title = "Pointers & Memory Addresses",
          description = "Pointers store memory addresses directly, enabling efficient dynamic memory management, arrays, and OS/kernel development.",
          codeSnippet = """#include <stdio.h>
int main() {
    int x = 42;
    int *ptr = &x;
    printf("Value: %d, Address: %p\n", *ptr, (void*)ptr);
    return 0;
}"""
        ),
        KeyConcept(
          title = "Structs & Linked Data Structures",
          description = "Combine heterogeneous data into custom structs to build linked lists, trees, and low-level buffers.",
          codeSnippet = """struct Node {
    int data;
    struct Node* next;
};"""
        )
      ),
      practicalTips = listOf(
        "Always free dynamically allocated memory (`malloc`/`calloc`) to avoid leaks.",
        "Understand pointer arithmetic and stack vs heap allocation."
      )
    ),
    HomeTopicItem(
      id = "lang_cpp",
      title = "C++",
      subtitle = "Object-Oriented, Competitive Programming & Applications",
      shortDescription = "OOP, CP,\nApplications",
      category = TopicCategory.PROGRAMMING_LANGUAGES,
      tag = "OOP & CP",
      totalLessons = 82,
      difficulty = "Beginner to Advanced",
      accentColor = Color(0xFF7C3AED),
      pillBackgroundColor = Color(0xFFEBE5FF),
      pillTextColor = Color(0xFF5B21B6),
      keyConcepts = listOf(
        KeyConcept(
          title = "STL Containers & Algorithms",
          description = "Standard Template Library gives battle-tested vectors, unordered_maps, priority_queues, and O(N log N) sorting.",
          codeSnippet = """#include <iostream>
#include <vector>
#include <algorithm>
using namespace std;

int main() {
    vector<int> nums = {5, 1, 4, 2, 8};
    sort(nums.begin(), nums.end());
    return 0;
}"""
        ),
        KeyConcept(
          title = "Classes, Virtual Functions & Polymorphism",
          description = "Runtime polymorphism via virtual tables allows clean extensible architectures.",
          codeSnippet = """class Shape {
public:
    virtual double area() const = 0;
};"""
        )
      ),
      practicalTips = listOf(
        "Use `unordered_map` for O(1) average lookup in competitive programming.",
        "Prefer smart pointers (`unique_ptr`, `shared_ptr`) in modern C++."
      )
    ),
    HomeTopicItem(
      id = "lang_python",
      title = "Python",
      subtitle = "Easy to Learn, Data Science, Automation & AI",
      shortDescription = "Easy to learn,\nData Science, AI",
      category = TopicCategory.PROGRAMMING_LANGUAGES,
      tag = "AI & Data",
      totalLessons = 106,
      difficulty = "Beginner to Advanced",
      accentColor = Color(0xFF059669),
      pillBackgroundColor = Color(0xFFD9F7E8),
      pillTextColor = Color(0xFF065F46),
      keyConcepts = listOf(
        KeyConcept(
          title = "Pythonic Comprehensions & Slicing",
          description = "Expressive one-liners for transforming lists, sets, and dictionaries cleanly.",
          codeSnippet = """nums = [1, 2, 3, 4, 5, 6]
evens_sq = [n * n for n in nums if n % 2 == 0]
print(evens_sq)  # [4, 16, 36]"""
        ),
        KeyConcept(
          title = "Generators & Decorators",
          description = "Use `yield` for memory-efficient lazy evaluation and `@decorators` to wrap function behavior.",
          codeSnippet = """def countdown(n):
    while n > 0:
        yield n
        n -= 1"""
        )
      ),
      practicalTips = listOf(
        "Understand mutable vs immutable types (list/dict vs tuple/str).",
        "Master Python's `collections` module (`Counter`, `deque`, `defaultdict`)."
      )
    ),
    HomeTopicItem(
      id = "lang_java",
      title = "Java",
      subtitle = "Enterprise OOP, Android Development & Backend APIs",
      shortDescription = "OOP, Android,\nBackend",
      category = TopicCategory.PROGRAMMING_LANGUAGES,
      tag = "Enterprise",
      totalLessons = 188,
      difficulty = "Beginner to Advanced",
      accentColor = Color(0xFFD97706),
      pillBackgroundColor = Color(0xFFFDEBD3),
      pillTextColor = Color(0xFF9A3412),
      keyConcepts = listOf(
        KeyConcept(
          title = "JVM, Collections & Streams",
          description = "Write once, run anywhere on the JVM with strong static typing and functional Stream pipelines.",
          codeSnippet = """List<String> names = List.of("Alice", "Bob", "Alex");
names.stream()
     .filter(n -> n.startsWith("A"))
     .forEach(System.out::println);"""
        ),
        KeyConcept(
          title = "Interfaces & Polymorphism",
          description = "Define clean contracts between components with interfaces and abstract classes.",
          codeSnippet = """interface Payable {
    double calculatePay();
}"""
        )
      ),
      practicalTips = listOf(
        "Know `HashMap` internal working (hashing, collisions, balanced trees in Java 8+).",
        "Understand `equals()` and `hashCode()` contract."
      )
    ),
    HomeTopicItem(
      id = "lang_html_css",
      title = "HTML & CSS",
      subtitle = "Semantic Web Pages, Flexbox, Grid & Responsive Design",
      shortDescription = "Web pages,\nDesign",
      category = TopicCategory.PROGRAMMING_LANGUAGES,
      tag = "Frontend",
      totalLessons = 106,
      difficulty = "Beginner to Advanced",
      accentColor = Color(0xFFE11D48),
      pillBackgroundColor = Color(0xFFFCE2E8),
      pillTextColor = Color(0xFF9F1239),
      keyConcepts = listOf(
        KeyConcept(
          title = "Flexbox & CSS Grid Layouts",
          description = "Build responsive multi-column cards and centered navigation bars effortlessly.",
          codeSnippet = """.card-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));
  gap: 16px;
}"""
        ),
        KeyConcept(
          title = "Semantic HTML5 Elements",
          description = "Use `<header>`, `<nav>`, `<main>`, `<article>`, and `<footer>` for accessibility and SEO.",
          codeSnippet = """<main>
  <article>
    <h1>Welcome to PBrain</h1>
  </article>
</main>"""
        )
      ),
      practicalTips = listOf(
        "Understand the CSS Box Model (margin, border, padding, content).",
        "Use `rem` and `em` units for accessible responsive typography."
      )
    ),
    HomeTopicItem(
      id = "cyber_security",
      title = "Cyber Security",
      subtitle = "Defensive Security, Linux Hardening, Cryptography, Python Labs & Incident Drills",
      shortDescription = "Defense, Crypto,\nLinux & Labs",
      category = TopicCategory.PROGRAMMING_LANGUAGES,
      tag = "Security",
      totalLessons = 66,
      difficulty = "Beginner to Advanced",
      accentColor = Color(0xFF0F766E),
      pillBackgroundColor = Color(0xFFCCFBF1),
      pillTextColor = Color(0xFF115E59),
      keyConcepts = listOf(
        KeyConcept(
          title = "CIA Triad & Defense-in-Depth",
          description = "Combine Confidentiality, Integrity, and Availability across network, Linux host, identity, and code layers.",
          codeSnippet = """import hashlib, hmac
digest = hmac.new(b"secret-key", b"payload", hashlib.sha256).hexdigest()"""
        ),
        KeyConcept(
          title = "Parameterized Queries & Input Validation",
          description = "Prevent SQL injection and SSRF by separating code structure from data and enforcing strict allowlists.",
          codeSnippet = """cur.execute("SELECT role FROM users WHERE username = ?", (user_input,))"""
        )
      ),
      practicalTips = listOf(
        "Use salted Argon2id/bcrypt for passwords—never plain SHA-256 or MD5.",
        "Restrict SSH keys with `chmod 600` and enable a default-deny firewall."
      )
    )
  )

  val specializationTracks: List<HomeTopicItem> = listOf(
    HomeTopicItem(
      id = "linux",
      title = "Linux",
      subtitle = "Complete Linux, Bash Scripting, SysAdmin, Git & POSIX C Programming (16 Core Modules + Git)",
      category = TopicCategory.LINUX,
      tag = "System & OS",
      totalLessons = 376,
      difficulty = "Beginner to Expert",
      accentColor = PbrainCyanSecondary,
      keyConcepts = listOf(
        KeyConcept(
          title = "Core Commands & Text Wrangling",
          description = "Combine small modular utilities via pipes `|` to inspect logs, find files, and process streams.",
          codeSnippet = """grep -i "error" /var/log/syslog | awk '{print $5}' | sort | uniq -c"""
        ),
        KeyConcept(
          title = "File Permissions & Ownership",
          description = "Octal permissions (r=4, w=2, x=1) for User, Group, and Others.",
          codeSnippet = """chmod 755 deploy.sh"""
        )
      ),
      practicalTips = listOf(
        "Practice shell scripting basics (loops, conditionals, exit codes).",
        "Be ready to explain how `fork()` and `exec()` work during OS interviews."
      )
    ),
    HomeTopicItem(
      id = "r_programming",
      title = "R Programming",
      subtitle = "Complete Beginner to Advanced R, Statistics, Graphics & Data Frames",
      category = TopicCategory.R_PROGRAMMING,
      tag = "Statistics & R",
      totalLessons = 94,
      difficulty = "Beginner to Advanced",
      accentColor = PbrainVioletAccent,
      keyConcepts = listOf(
        KeyConcept(
          title = "Vectorized Operations & Data Frames",
          description = "Arithmetic applies element-wise on vectors without explicit looping.",
          codeSnippet = """weights <- c(65, 78, 90)
heights <- c(1.75, 1.80, 1.85)
bmi <- weights / (heights ^ 2)"""
        )
      ),
      practicalTips = listOf(
        "Emphasize vectorized operations over `for` loops for huge speedups."
      )
    ),
    HomeTopicItem(
      id = "data_science",
      title = "Data Science",
      subtitle = "EDA, Data Wrangling, Pandas, NumPy & Storytelling",
      category = TopicCategory.DATA_SCIENCE,
      tag = "Analytics",
      totalLessons = 50,
      difficulty = "Beginner to Advanced",
      accentColor = PbrainEmeraldTertiary,
      keyConcepts = listOf(
        KeyConcept(
          title = "Exploratory Data Analysis (EDA)",
          description = "Handling missing values, detecting outliers via IQR/Z-score, and inspecting feature correlations.",
          codeSnippet = """df['age'] = df['age'].fillna(df['age'].median())"""
        )
      ),
      practicalTips = listOf(
        "Always check class imbalance before selecting evaluation metrics."
      )
    ),
    HomeTopicItem(
      id = "machine_learning",
      title = "Machine Learning",
      subtitle = "11 Modules, 100 Topics, Supervised/Unsupervised & 10 Projects",
      category = TopicCategory.MACHINE_LEARNING,
      tag = "ML Course",
      totalLessons = 100,
      difficulty = "Beginner to Advanced",
      accentColor = PbrainRoseAccent,
      keyConcepts = listOf(
        KeyConcept(
          title = "Bias vs Variance Tradeoff",
          description = "Balance underfitting and overfitting using cross-validation and L1/L2 regularization.",
          codeSnippet = """from sklearn.linear_model import RidgeClassifier
model = RidgeClassifier(alpha=1.0)"""
        )
      ),
      practicalTips = listOf(
        "Prefer Precision, Recall, and ROC-AUC over raw accuracy on imbalanced data."
      )
    ),
    HomeTopicItem(
      id = "ai",
      title = "Artificial Intelligence",
      subtitle = "15 Modules, 222 Topics, GenAI, Vision, Robotics & 15 Projects",
      category = TopicCategory.ARTIFICIAL_INTELLIGENCE,
      tag = "AI Course",
      totalLessons = 222,
      difficulty = "Beginner to Advanced",
      accentColor = PbrainAmberAccent,
      keyConcepts = listOf(
        KeyConcept(
          title = "Transformer & Self-Attention",
          description = "Query, Key, Value attention enables parallel context modeling across sequences.",
          codeSnippet = """# Attention(Q, K, V) = softmax((Q * K^T) / sqrt(d_k)) * V"""
        )
      ),
      practicalTips = listOf(
        "Understand Tokenization, Context Windows, and RAG pipelines."
      )
    ),
    HomeTopicItem(
      id = "campus_prep",
      title = "Campus Interview Preparation",
      subtitle = "Aptitude Formulas, Technical Round FAQs & HR STAR Method",
      category = TopicCategory.CAMPUS_INTERVIEW_PREP,
      tag = "Placement Ready",
      totalLessons = 40,
      difficulty = "Career Essential",
      accentColor = PbrainRoseAccent,
      keyConcepts = listOf(
        KeyConcept(
          title = "STAR Behavioral Framework",
          description = "Structure responses around Situation, Task, Action, and measurable Result."
        )
      ),
      practicalTips = listOf(
        "Prepare 3 project stories highlighting your individual technical impact."
      )
    ),
    HomeTopicItem(
      id = "dsa",
      title = "Data Structures & Algorithms",
      subtitle = "15 Visual Topics, Interactive Animations & 29 Multi-Language Coding Exercises",
      category = TopicCategory.DSA,
      tag = "Visual DSA",
      totalLessons = 44,
      difficulty = "Beginner to Advanced",
      accentColor = PbrainIndigoPrimary,
      keyConcepts = listOf(
        KeyConcept(
          title = "Arrays, Stacks, Queues & Trees",
          description = "Interactive animations showing pointers, traversals, sorting swaps, and DP tables.",
          codeSnippet = """// Binary Search: O(log N) time, O(1) space"""
        )
      ),
      practicalTips = listOf(
        "Trace algorithms step-by-step on small inputs before writing code.",
        "Always check time and auxiliary space complexity."
      )
    )
  )

  val topics: List<HomeTopicItem> = programmingLanguages + specializationTracks

  val practiceProblems: List<PracticeProblem> = listOf(
    PracticeProblem(
      id = "p1",
      title = "Two Sum",
      topic = "Arrays & Hash Table",
      difficulty = "Easy",
      description = "Given an array of integers nums and an integer target, return indices of the two numbers such that they add up to target.",
      sampleInput = "nums = [2, 7, 11, 15], target = 9",
      sampleOutput = "[0, 1]",
      starterCode = """fun twoSum(nums: IntArray, target: Int): IntArray {
    val map = HashMap<Int, Int>()
    for (i in nums.indices) {
        val complement = target - nums[i]
        if (map.containsKey(complement)) {
            return intArrayOf(map[complement]!!, i)
        }
        map[nums[i]] = i
    }
    return intArrayOf()
}

fun main() {
    val ans = twoSum(intArrayOf(2, 7, 11, 15), 9)
    println(ans.contentToString())
}""",
      solutionCode = """Time Complexity: O(N) using Single-pass Hash Map.
Space Complexity: O(N) to store visited values.""",
      explanation = "Using a Hash Map allows looking up the required complement in O(1) average time, reducing brute force O(N^2) to linear O(N)."
    ),
    PracticeProblem(
      id = "p2",
      title = "Valid Parentheses",
      topic = "Stack",
      difficulty = "Easy",
      description = "Given a string s containing just '(', ')', '{', '}', '[' and ']', determine if the input string is valid.",
      sampleInput = "s = \"()[]{}\"",
      sampleOutput = "true",
      starterCode = """fun isValid(s: String): Boolean {
    val stack = ArrayDeque<Char>()
    for (ch in s) {
        when (ch) {
            '(', '{', '[' -> stack.addFirst(ch)
            ')' -> if (stack.isEmpty() || stack.removeFirst() != '(') return false
            '}' -> if (stack.isEmpty() || stack.removeFirst() != '{') return false
            ']' -> if (stack.isEmpty() || stack.removeFirst() != '[') return false
        }
    }
    return stack.isEmpty()
}

fun main() {
    println(isValid("()[]{}"))
}""",
      solutionCode = """Time Complexity: O(N) | Space Complexity: O(N)""",
      explanation = "Push opening brackets onto a stack and verify matching closing brackets in LIFO order."
    ),
    PracticeProblem(
      id = "p3",
      title = "Maximum Subarray (Kadane's)",
      topic = "Dynamic Programming",
      difficulty = "Medium",
      description = "Find the contiguous subarray with the largest sum and return its sum.",
      sampleInput = "nums = [-2, 1, -3, 4, -1, 2, 1, -5, 4]",
      sampleOutput = "6",
      starterCode = """fun maxSubArray(nums: IntArray): Int {
    var maxSoFar = nums[0]
    var currentMax = nums[0]
    for (i in 1 until nums.size) {
        currentMax = maxOf(nums[i], currentMax + nums[i])
        maxSoFar = maxOf(maxSoFar, currentMax)
    }
    return maxSoFar
}

fun main() {
    println(maxSubArray(intArrayOf(-2, 1, -3, 4, -1, 2, 1, -5, 4)))
}""",
      solutionCode = """Time: O(N) | Space: O(1)""",
      explanation = "At each index, decide whether to start fresh at nums[i] or extend the running subarray sum."
    )
  )

  val bugChallenges: List<BugChallenge> = listOf(
    BugChallenge(
      id = "bug1",
      title = "Off-By-One Array Loop",
      language = "C",
      buggyCode = """int sum = 0;
int arr[5] = {10, 20, 30, 40, 50};
for (int i = 0; i <= 5; i++) {
    sum += arr[i];
}""",
      options = listOf(
        "Change `i <= 5` to `i < 5` to avoid out-of-bounds read",
        "Initialize `sum = 1` instead of `0`",
        "Change `i = 0` to `i = 1`",
        "Declare `arr[6]` without initializing"
      ),
      correctOptionIndex = 0,
      explanation = "In C, a 5-element array has valid indices 0..4. Using `i <= 5` reads garbage memory at `arr[5]`, causing undefined behavior."
    ),
    BugChallenge(
      id = "bug2",
      title = "Mutable Default Argument Trap",
      language = "Python",
      buggyCode = """def add_item(item, bucket=[]):
    bucket.append(item)
    return bucket

print(add_item("a"))
print(add_item("b"))""",
      options = listOf(
        "Use `bucket=None` and create `bucket = []` inside the function",
        "Change `bucket.append(item)` to `bucket += item`",
        "Remove the `return` statement",
        "Pass `item` as a keyword argument"
      ),
      correctOptionIndex = 0,
      explanation = "Default mutable arguments in Python are evaluated once at function definition time, causing state to leak across calls!"
    ),
    BugChallenge(
      id = "bug3",
      title = "String Comparison Pitfall",
      language = "Java",
      buggyCode = """String a = new String("PBrain");
String b = new String("PBrain");
if (a == b) {
    System.out.println("Equal");
}""",
      options = listOf(
        "Use `a.equals(b)` to compare string contents instead of references",
        "Use `a = b` inside the `if` condition",
        "Change `String` to `char`",
        "Replace `==` with `===`"
      ),
      correctOptionIndex = 0,
      explanation = "`==` compares object memory references in Java, whereas `.equals()` compares the actual character contents."
    )
  )

  val outputChallenges: List<OutputChallenge> = listOf(
    OutputChallenge(
      id = "out1",
      title = "Python Slice & Step Trick",
      language = "Python",
      code = """text = "PBRAIN"
print(text[::-2])""",
      options = listOf("NIB", "NAR", "PRN", "NIABP"),
      correctOptionIndex = 0,
      explanation = "Step `-2` iterates backwards from the last index: index 5 ('N'), index 3 ('I'), index 1 ('B') -> \"NIB\"."
    ),
    OutputChallenge(
      id = "out2",
      title = "Post-Increment Evaluation",
      language = "C++",
      code = """int x = 5;
int y = x++ + ++x;
cout << y;""",
      options = listOf("12", "11", "10", "13"),
      correctOptionIndex = 0,
      explanation = "`x++` evaluates to 5 (then x becomes 6), then `++x` increments x to 7 and evaluates to 7 -> 5 + 7 = 12 (note: in real C++ avoid unsequenced modifications)."
    ),
    OutputChallenge(
      id = "out3",
      title = "JavaScript / Python Closure Scope",
      language = "Python",
      code = """x = 10
def outer():
    x = 20
    def inner():
        return x + 5
    return inner()
print(outer())""",
      options = listOf("25", "15", "10", "Error"),
      correctOptionIndex = 0,
      explanation = "`inner()` resolves `x` from its enclosing scope (`outer`), where `x = 20`, returning 25."
    )
  )

  val quizQuestions: List<QuizQuestion> = listOf(
    QuizQuestion(
      id = "q1",
      topic = "C & Systems",
      mode = "MCQ",
      question = "Which operator is used in C to access the value stored at the address held by a pointer?",
      options = listOf("* (Dereference)", "& (Address-of)", "-> (Arrow)", "% (Modulo)"),
      correctIndex = 0,
      explanation = "The unary `*` operator dereferences a pointer to read or write the value at that memory address."
    ),
    QuizQuestion(
      id = "q3",
      topic = "Python & AI",
      mode = "QUICK",
      question = "What is the output type of `3 / 2` in Python 3?",
      options = listOf("int (1)", "float (1.5)", "double", "decimal"),
      correctIndex = 1,
      explanation = "Single slash `/` always performs true floating-point division in Python 3, returning `1.5`. Use `//` for floor integer division."
    ),
    QuizQuestion(
      id = "q4",
      topic = "Operating Systems & Linux",
      mode = "QUICK",
      question = "Which system call creates a duplicate child process in Unix/Linux?",
      options = listOf("fork()", "exec()", "wait()", "open()"),
      correctIndex = 0,
      explanation = "fork() creates an exact duplicate child process using copy-on-write memory."
    ),
    QuizQuestion(
      id = "q5",
      topic = "Algorithms",
      mode = "DAILY",
      question = "What is the worst-case time complexity of searching for a key in a balanced Binary Search Tree (AVL / Red-Black)?",
      options = listOf("O(1)", "O(log N)", "O(N)", "O(N log N)"),
      correctIndex = 1,
      explanation = "Self-balancing BSTs keep height bounded at O(log N), guaranteeing logarithmic search, insert, and delete."
    ),
    QuizQuestion(
      id = "q6",
      topic = "Data Structures",
      mode = "DAILY",
      question = "Which data structure is used internally by Breadth-First Search (BFS) on a graph?",
      options = listOf("Stack", "Queue", "Priority Queue", "Trie"),
      correctIndex = 1,
      explanation = "BFS explores vertices level-by-level in FIFO order using a Queue."
    )
  )

  val interviewPrepCards: List<InterviewCard> = listOf(
    InterviewCard(
      id = "int1",
      category = "Technical",
      question = "How does a Hash Table achieve O(1) average lookup and how are hash collisions handled?",
      answer = "A hash function maps keys to bucket indices in an array. Collisions occur when distinct keys land in the same bucket and are resolved via separate chaining (linked list or balanced tree) or open addressing (linear/quadratic probing).",
      keyTakeaway = "Explain load factor resizing (typically ~0.75) to keep lookups amortized O(1)."
    ),
    InterviewCard(
      id = "int2",
      category = "Aptitude",
      question = "A pipe fills a tank in 6 hours and another empties it in 8 hours. Both open together — how long to fill?",
      answer = "Net rate = (1/6) - (1/8) = 1/24 of tank per hour. So it takes 24 hours.",
      keyTakeaway = "Convert rate problems into net work done per unit time."
    ),
    InterviewCard(
      id = "int3",
      category = "Technical",
      question = "Explain the difference between a Process and a Thread.",
      answer = "A process has its own isolated address space and resources. Threads live inside a process, sharing heap memory while keeping independent stacks and registers.",
      keyTakeaway = "Threads communicate faster via shared memory but require synchronization."
    ),
    InterviewCard(
      id = "int4",
      category = "HR",
      question = "Tell me about a difficult bug you resolved (STAR Method).",
      answer = "Situation: Cache invalidation bug caused stale dashboard metrics.\nTask: Isolate the root cause under tight release timelines.\nAction: Added deterministic key versioning and automated regression tests.\nResult: Latency dropped 40% with zero stale reads.",
      keyTakeaway = "Always end with a concrete, measurable outcome."
    )
  )

  val logicPuzzles: List<LogicPuzzle> = listOf(
    LogicPuzzle(
      id = "lp1",
      title = "The 3 Light Switches",
      prompt = "Outside a closed room are 3 switches; inside is 1 incandescent bulb. You can enter the room only once. How do you know which switch controls the bulb?",
      hint = "Light bulbs emit more than just light!",
      answer = "Turn Switch 1 ON for 5 minutes, then turn it OFF. Turn Switch 2 ON and enter the room. If the bulb is lit -> Switch 2. If off & warm -> Switch 1. If off & cold -> Switch 3!"
    ),
    LogicPuzzle(
      id = "lp2",
      title = "Measure 4 Liters",
      prompt = "You have an unlimited water supply, a 5-liter jug, and a 3-liter jug. How do you measure exactly 4 liters?",
      hint = "Fill the larger jug first and pour into the smaller one.",
      answer = "Fill 5L -> pour into 3L (leaving 2L in 5L jug). Empty 3L. Pour the 2L into 3L jug. Fill 5L again, and pour 1L to top off the 3L jug. Exactly 4L remain in the 5L jug!"
    ),
    LogicPuzzle(
      id = "lp3",
      title = "Missing Number Sequence",
      prompt = "What comes next in the binary-inspired sequence: 1, 1, 2, 3, 5, 8, 13, ... and what is its O(1) space recurrence?",
      hint = "Each number sums its two predecessors.",
      answer = "21! It's the Fibonacci sequence: F(n) = F(n-1) + F(n-2), computed in O(N) time and O(1) space with two rolling variables."
    )
  )

  val codingRiddles: List<CodingRiddle> = listOf(
    CodingRiddle(
      id = "r1",
      question = "I have keys but no locks, space but no room, and you can enter yet never go inside. What am I?",
      answer = "A Keyboard!"
    ),
    CodingRiddle(
      id = "r2",
      question = "Why did the programmer quit his job?",
      answer = "Because he didn't get arrays! (a raise)"
    ),
    CodingRiddle(
      id = "r3",
      question = "What is a developer's favorite hangout spot right after finishing a sprint?",
      answer = "The Foo Bar!"
    ),
    CodingRiddle(
      id = "r4",
      question = "I start at 0 in almost every language, and stepping past my end brings segmentation chaos. What am I?",
      answer = "An Array Index!"
    )
  )

  val programmingMemes: List<ProgrammingMeme> = listOf(
    ProgrammingMeme(
      id = "m1",
      title = "Works on My Machine™",
      setup = "QA: \"The app crashes immediately on launch!\"",
      punchline = "Dev: \"Weird, it runs cleanly on localhost with 14 environment variables I forgot to document.\"",
      tag = "Deployment"
    ),
    ProgrammingMeme(
      id = "m2",
      title = "Semicolon Hide & Seek",
      setup = "Spent 3 hours debugging a compiler error in C++.",
      punchline = "Turns out line 42 was missing a single `;` that broke line 118.",
      tag = "C / C++"
    ),
    ProgrammingMeme(
      id = "m3",
      title = "Documentation Paradox",
      setup = "Me 6 months ago: \"This code is so clean it doesn't even need comments!\"",
      punchline = "Me today: \"Who wrote this ancient dark magic and how does it work?!\"",
      tag = "Clean Code"
    ),
    ProgrammingMeme(
      id = "m4",
      title = "CSS Centering",
      setup = "Backend Logic: 20 minutes.\nDatabase Indexing: 15 minutes.",
      punchline = "Centering a `<div>` vertically and horizontally: 2 hours and 11 StackOverflow tabs.",
      tag = "HTML & CSS"
    )
  )
}
