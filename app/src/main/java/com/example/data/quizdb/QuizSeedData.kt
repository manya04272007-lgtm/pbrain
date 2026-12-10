package com.example.data.quizdb

object QuizSeedData {

  data class SeedEntry(
    val question: QuizQuestionEntity,
    val options: List<QuizOptionEntity>
  )

  fun buildSeedEntries(): List<SeedEntry> {
    val baseTime = 1_700_000_000_000L
    return listOf(
      // ---- MULTIPLE CHOICE ----
      mcEntry(
        id = "rq_mc_1",
        topic = "C & Systems",
        mode = "MCQ",
        prompt = "Which operator is used in C to access the value stored at the address held by a pointer?",
        options = listOf("* (Dereference)", "& (Address-of)", "-> (Arrow)", "% (Modulo)"),
        correctIndex = 0,
        explanation = "The unary `*` operator dereferences a pointer to read or write the value at that memory address.",
        difficulty = "Easy",
        order = 1,
        baseTime = baseTime
      ),
      mcEntry(
        id = "rq_mc_3",
        topic = "Python & AI",
        mode = "QUICK",
        prompt = "What is the output type of `3 / 2` in Python 3?",
        options = listOf("int (1)", "float (1.5)", "double", "decimal"),
        correctIndex = 1,
        explanation = "Single slash `/` always performs true floating-point division in Python 3, returning `1.5`. Use `//` for floor integer division.",
        difficulty = "Easy",
        order = 3,
        baseTime = baseTime
      ),
      mcEntry(
        id = "rq_mc_4",
        topic = "Operating Systems & Linux",
        mode = "QUICK",
        prompt = "Which system call creates a duplicate child process in Unix/Linux?",
        options = listOf("fork()", "exec()", "wait()", "open()"),
        correctIndex = 0,
        explanation = "fork() creates an exact duplicate child process using copy-on-write memory.",
        difficulty = "Medium",
        order = 4,
        baseTime = baseTime
      ),
      mcEntry(
        id = "rq_mc_5",
        topic = "Algorithms",
        mode = "DAILY",
        prompt = "What is the worst-case time complexity of searching for a key in a balanced Binary Search Tree (AVL / Red-Black)?",
        options = listOf("O(1)", "O(log N)", "O(N)", "O(N log N)"),
        correctIndex = 1,
        explanation = "Self-balancing BSTs keep height bounded at O(log N), guaranteeing logarithmic search, insert, and delete.",
        difficulty = "Medium",
        order = 5,
        baseTime = baseTime
      ),
      mcEntry(
        id = "rq_mc_6",
        topic = "Data Structures",
        mode = "DAILY",
        prompt = "Which data structure is used internally by Breadth-First Search (BFS) on a graph?",
        options = listOf("Stack", "Queue", "Priority Queue", "Trie"),
        correctIndex = 1,
        explanation = "BFS explores vertices level-by-level in FIFO order using a Queue.",
        difficulty = "Easy",
        order = 6,
        baseTime = baseTime
      ),

      // ---- FILL IN THE BLANKS ----
      fillEntry(
        id = "rq_fb_1",
        topic = "C Programming",
        mode = "MCQ",
        prompt = "Complete the C function used to release dynamically allocated heap memory:\n\n______(ptr);",
        codeSnippet = """int *ptr = (int *)malloc(5 * sizeof(int));
// ... use ptr ...
______(ptr);""",
        correctAnswer = "free",
        aliases = "free()|free(ptr)",
        explanation = "Calling `free(ptr)` releases heap memory previously allocated with `malloc()`, `calloc()`, or `realloc()`.",
        difficulty = "Easy",
        order = 7,
        baseTime = baseTime
      ),
      fillEntry(
        id = "rq_fb_3",
        topic = "C Strings",
        mode = "DAILY",
        prompt = "Which function from `<string.h>` returns 0 when two C strings are identical?\n\nint res = ______(s1, s2);",
        codeSnippet = """#include <string.h>
if (______(s1, s2) == 0) {
    printf("Strings match!");
}""",
        correctAnswer = "strcmp",
        aliases = "strcmp()",
        explanation = "`strcmp(s1, s2)` compares two null-terminated strings lexicographically and returns 0 when both strings match.",
        difficulty = "Easy",
        order = 9,
        baseTime = baseTime
      ),
      fillEntry(
        id = "rq_fb_4",
        topic = "Linux CLI",
        mode = "MCQ",
        prompt = "Which Linux command changes file permissions (e.g., making `deploy.sh` executable)?\n\n______ +x deploy.sh",
        codeSnippet = null,
        correctAnswer = "chmod",
        aliases = "",
        explanation = "`chmod` (change mode) modifies read, write, and execute permissions on files and directories.",
        difficulty = "Easy",
        order = 10,
        baseTime = baseTime
      ),

      // ---- CODE DEBUGGING ----
      debugEntry(
        id = "rq_dbg_1",
        topic = "C Arrays",
        mode = "MCQ",
        prompt = "Find and fix the memory bug in this C loop:",
        codeSnippet = """int sum = 0;
int arr[5] = {10, 20, 30, 40, 50};
for (int i = 0; i <= 5; i++) {
    sum += arr[i];
}""",
        options = listOf(
          "Change `i <= 5` to `i < 5` to prevent out-of-bounds access",
          "Initialize `sum = 1` instead of `0`",
          "Start the loop at `i = 1`",
          "Remove `int` inside the `for` header"
        ),
        correctIndex = 0,
        explanation = "A 5-element array has valid indices 0..4. `i <= 5` reads past the end at `arr[5]`, causing undefined behavior.",
        difficulty = "Easy",
        order = 11,
        baseTime = baseTime
      ),
      debugEntry(
        id = "rq_dbg_2",
        topic = "C Pointers & Recursion",
        mode = "QUICK",
        prompt = "Why will this recursive factorial function crash with a stack overflow?",
        codeSnippet = """int fact(int n) {
    return n * fact(n - 1);
}""",
        options = listOf(
          "Missing base case such as `if (n <= 1) return 1;`",
          "`fact` cannot call itself in C",
          "Missing `&` before `n`",
          "Use `float` instead of `int`"
        ),
        correctIndex = 0,
        explanation = "Without a terminating base case (`if (n <= 1) return 1;`), the recursion never stops and exhausts stack memory.",
        difficulty = "Medium",
        order = 12,
        baseTime = baseTime
      ),
      debugEntry(
        id = "rq_dbg_3",
        topic = "Python Functions",
        mode = "DAILY",
        prompt = "Identify the bug causing items from previous calls to persist in `bucket`:",
        codeSnippet = """def add_item(item, bucket=[]):
    bucket.append(item)
    return bucket

print(add_item("a"))  # ['a']
print(add_item("b"))  # ['a', 'b']""",
        options = listOf(
          "Use `bucket=None` and initialize `bucket = []` inside the function",
          "Replace `bucket.append(item)` with `bucket += item`",
          "Wrap `return bucket` in `tuple(bucket)`",
          "Remove the `item` parameter"
        ),
        correctIndex = 0,
        explanation = "Default mutable arguments in Python are created once when `def` executes, sharing the same list across calls.",
        difficulty = "Medium",
        order = 13,
        baseTime = baseTime
      ),
      debugEntry(
        id = "rq_dbg_4",
        topic = "Java Strings",
        mode = "MCQ",
        prompt = "Why does this condition evaluate to false even though both strings hold \"Pbrain\"?",
        codeSnippet = """String a = new String("Pbrain");
String b = new String("Pbrain");
if (a == b) {
    System.out.println("Equal");
}""",
        options = listOf(
          "Replace `a == b` with `a.equals(b)` to compare string contents",
          "Replace `==` with `=`",
          "Change `String` to `StringBuilder`",
          "Add `;` after `if (a == b)`"
        ),
        correctIndex = 0,
        explanation = "In Java, `==` compares object references (addresses), while `.equals()` compares the character sequence.",
        difficulty = "Easy",
        order = 14,
        baseTime = baseTime
      ),
      debugEntry(
        id = "rq_dbg_5",
        topic = "C Conditionals",
        mode = "DAILY",
        prompt = "Spot the logical bug in this C check:",
        codeSnippet = """int x = 5;
if (x = 10) {
    printf("x is ten!");
}""",
        options = listOf(
          "Uses assignment `=` instead of equality comparison `==`",
          "Missing curly braces around `printf`",
          "`10` should be `'10'`",
          "Declare `x` as `double`"
        ),
        correctIndex = 0,
        explanation = "`x = 10` assigns 10 to `x` and evaluates to 10 (truthy). Use `x == 10` for equality testing.",
        difficulty = "Easy",
        order = 15,
        baseTime = baseTime
      )
    )
  }

  private fun mcEntry(
    id: String,
    topic: String,
    mode: String,
    prompt: String,
    options: List<String>,
    correctIndex: Int,
    explanation: String,
    difficulty: String,
    order: Int,
    baseTime: Long
  ): SeedEntry {
    val question = QuizQuestionEntity(
      id = id,
      topic = topic,
      mode = mode,
      format = QuizFormat.MULTIPLE_CHOICE,
      prompt = prompt,
      codeSnippet = null,
      correctAnswerText = options[correctIndex],
      explanation = explanation,
      difficulty = difficulty,
      createdAtMillis = baseTime + order
    )
    val optionEntities = options.mapIndexed { idx, text ->
      QuizOptionEntity(
        questionId = id,
        optionIndex = idx,
        optionText = text,
        isCorrect = idx == correctIndex
      )
    }
    return SeedEntry(question, optionEntities)
  }

  private fun fillEntry(
    id: String,
    topic: String,
    mode: String,
    prompt: String,
    codeSnippet: String?,
    correctAnswer: String,
    aliases: String,
    explanation: String,
    difficulty: String,
    order: Int,
    baseTime: Long
  ): SeedEntry {
    val question = QuizQuestionEntity(
      id = id,
      topic = topic,
      mode = mode,
      format = QuizFormat.FILL_IN_THE_BLANK,
      prompt = prompt,
      codeSnippet = codeSnippet,
      correctAnswerText = correctAnswer,
      acceptedAliases = aliases,
      explanation = explanation,
      difficulty = difficulty,
      createdAtMillis = baseTime + order
    )
    return SeedEntry(question, emptyList())
  }

  private fun debugEntry(
    id: String,
    topic: String,
    mode: String,
    prompt: String,
    codeSnippet: String,
    options: List<String>,
    correctIndex: Int,
    explanation: String,
    difficulty: String,
    order: Int,
    baseTime: Long
  ): SeedEntry {
    val question = QuizQuestionEntity(
      id = id,
      topic = topic,
      mode = mode,
      format = QuizFormat.CODE_DEBUGGING,
      prompt = prompt,
      codeSnippet = codeSnippet,
      correctAnswerText = options[correctIndex],
      explanation = explanation,
      difficulty = difficulty,
      createdAtMillis = baseTime + order
    )
    val optionEntities = options.mapIndexed { idx, text ->
      QuizOptionEntity(
        questionId = id,
        optionIndex = idx,
        optionText = text,
        isCorrect = idx == correctIndex
      )
    }
    return SeedEntry(question, optionEntities)
  }
}
