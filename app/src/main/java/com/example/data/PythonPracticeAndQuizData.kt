package com.example.data

import com.example.model.PythonLevel
import com.example.model.PythonPracticeDifficulty
import com.example.model.PythonPracticeProblem
import com.example.model.PythonQuizQuestion
import com.example.model.PythonTestCase

object PythonPracticeAndQuizData {

  val practiceProblems: List<PythonPracticeProblem> = listOf(
    // ---- EASY (4) ----
    PythonPracticeProblem(
      id = "py_prac_01",
      title = "Sum of Two Integers",
      difficulty = PythonPracticeDifficulty.EASY,
      topicTag = "Input & Arithmetic",
      problemDescription = "Read two space-separated integers `a` and `b` and print their sum `a + b`.",
      inputFormat = "Single line containing two integers a and b.",
      outputFormat = "Single integer representing a + b.",
      sampleInput = "12 30",
      sampleOutput = "42",
      starterCode = """a, b = map(int, input().split())
print(a + b)""",
      testCases = listOf(
        PythonTestCase("Sample Case 1", "12 30", "42"),
        PythonTestCase("Negative Values", "-8 15", "7"),
        PythonTestCase("Large Numbers", "100000 250000", "350000")
      )
    ),
    PythonPracticeProblem(
      id = "py_prac_02",
      title = "Even or Odd Classifier",
      difficulty = PythonPracticeDifficulty.EASY,
      topicTag = "Conditionals",
      problemDescription = "Read an integer `n` and print `Even` if divisible by 2, otherwise `Odd`.",
      inputFormat = "A single integer n.",
      outputFormat = "Print Even or Odd.",
      sampleInput = "18",
      sampleOutput = "Even",
      starterCode = """n = int(input().strip())
print("Even" if n % 2 == 0 else "Odd")""",
      testCases = listOf(
        PythonTestCase("Positive Even", "18", "Even"),
        PythonTestCase("Positive Odd", "37", "Odd"),
        PythonTestCase("Zero", "0", "Even")
      )
    ),
    PythonPracticeProblem(
      id = "py_prac_03",
      title = "Count Vowels in String",
      difficulty = PythonPracticeDifficulty.EASY,
      topicTag = "Strings",
      problemDescription = "Given a string on stdin, count the total number of vowels (a, e, i, o, u, case-insensitive).",
      inputFormat = "Single line string s.",
      outputFormat = "Integer count of vowels.",
      sampleInput = "Pbrain Python",
      sampleOutput = "3",
      starterCode = """s = input().lower()
print(sum(1 for ch in s if ch in "aeiou"))""",
      testCases = listOf(
        PythonTestCase("Mixed Case", "Pbrain Python", "3"),
        PythonTestCase("All Vowels", "AEIOU", "5"),
        PythonTestCase("No Vowels", "rhythm", "0")
      )
    ),
    PythonPracticeProblem(
      id = "py_prac_04",
      title = "Factorial Using Loop",
      difficulty = PythonPracticeDifficulty.EASY,
      topicTag = "Loops",
      problemDescription = "Compute `n!` for an integer `0 <= n <= 20`.",
      inputFormat = "Single non-negative integer n.",
      outputFormat = "Value of n!.",
      sampleInput = "5",
      sampleOutput = "120",
      starterCode = """n = int(input().strip())
fact = 1
for i in range(2, n + 1):
    fact *= i
print(fact)""",
      testCases = listOf(
        PythonTestCase("5 Factorial", "5", "120"),
        PythonTestCase("0 Factorial", "0", "1"),
        PythonTestCase("7 Factorial", "7", "5040")
      )
    ),

    // ---- MEDIUM (4) ----
    PythonPracticeProblem(
      id = "py_prac_05",
      title = "Second Largest Distinct Element",
      difficulty = PythonPracticeDifficulty.MEDIUM,
      topicTag = "Lists & Sorting",
      problemDescription = "Given `n` on the first line and `n` integers on the second line, print the second largest distinct integer (or `-1` if fewer than 2 distinct values exist).",
      inputFormat = "Line 1: n. Line 2: n space-separated integers.",
      outputFormat = "Second largest distinct integer or -1.",
      sampleInput = "6\n10 40 20 40 30 15",
      sampleOutput = "30",
      starterCode = """n = int(input().strip())
nums = list(map(int, input().split()))
unique = sorted(set(nums))
print(unique[-2] if len(unique) >= 2 else -1)""",
      testCases = listOf(
        PythonTestCase("With Duplicates", "6\n10 40 20 40 30 15", "30"),
        PythonTestCase("All Equal", "3\n7 7 7", "-1"),
        PythonTestCase("Negative Numbers", "4\n-5 -2 -9 -1", "-2")
      )
    ),
    PythonPracticeProblem(
      id = "py_prac_06",
      title = "Palindrome Sentence Check",
      difficulty = PythonPracticeDifficulty.MEDIUM,
      topicTag = "Strings & Slicing",
      problemDescription = "Determine whether a sentence is a palindrome ignoring case and non-alphanumeric characters. Print `YES` or `NO`.",
      inputFormat = "Single line string s.",
      outputFormat = "YES or NO.",
      sampleInput = "A man, a plan, a canal: Panama",
      sampleOutput = "YES",
      starterCode = """s = input()
clean = "".join(ch.lower() for ch in s if ch.isalnum())
print("YES" if clean == clean[::-1] else "NO")""",
      testCases = listOf(
        PythonTestCase("Classic Sentence", "A man, a plan, a canal: Panama", "YES"),
        PythonTestCase("Non Palindrome", "Hello Python", "NO"),
        PythonTestCase("Digits & Letters", "12abba21", "YES")
      )
    ),
    PythonPracticeProblem(
      id = "py_prac_07",
      title = "Two Sum Pair Indices",
      difficulty = PythonPracticeDifficulty.MEDIUM,
      topicTag = "Dictionaries",
      problemDescription = "Given `target` on line 1 and space-separated integers on line 2, find 0-based indices `i j` (`i < j`) whose values sum to `target`.",
      inputFormat = "Line 1: integer target. Line 2: list of integers.",
      outputFormat = "Two space-separated indices i j.",
      sampleInput = "9\n2 7 11 15",
      sampleOutput = "0 1",
      starterCode = """target = int(input().strip())
nums = list(map(int, input().split()))
seen = {}
for idx, val in enumerate(nums):
    need = target - val
    if need in seen:
        print(seen[need], idx)
        break
    seen[val] = idx""",
      testCases = listOf(
        PythonTestCase("Target 9", "9\n2 7 11 15", "0 1"),
        PythonTestCase("Middle Pair", "6\n3 2 4", "1 2"),
        PythonTestCase("Repeated Values", "6\n3 3", "0 1")
      )
    ),
    PythonPracticeProblem(
      id = "py_prac_08",
      title = "Prime Numbers Up To N",
      difficulty = PythonPracticeDifficulty.MEDIUM,
      topicTag = "Number Theory",
      problemDescription = "Print all prime numbers from `2` up to `N` inclusive, separated by spaces (or `NONE` if N < 2).",
      inputFormat = "Single integer N.",
      outputFormat = "Space-separated primes up to N.",
      sampleInput = "15",
      sampleOutput = "2 3 5 7 11 13",
      starterCode = """n = int(input().strip())
if n < 2:
    print("NONE")
else:
    is_prime = [True] * (n + 1)
    is_prime[0] = is_prime[1] = False
    p = 2
    while p * p <= n:
        if is_prime[p]:
            for m in range(p * p, n + 1, p):
                is_prime[m] = False
        p += 1
    print(" ".join(str(i) for i in range(2, n + 1) if is_prime[i]))""",
      testCases = listOf(
        PythonTestCase("Up to 15", "15", "2 3 5 7 11 13"),
        PythonTestCase("Prime Upper Bound", "2", "2"),
        PythonTestCase("Below 2", "1", "NONE")
      )
    ),

    // ---- HARD (4) ----
    PythonPracticeProblem(
      id = "py_prac_09",
      title = "Valid Parentheses Matcher",
      difficulty = PythonPracticeDifficulty.HARD,
      topicTag = "Stacks",
      problemDescription = "Check whether brackets `()`, `{}`, and `[]` in an input string are balanced and properly nested. Print `Valid` or `Invalid`.",
      inputFormat = "String containing bracket characters.",
      outputFormat = "Valid or Invalid.",
      sampleInput = "{[()]}",
      sampleOutput = "Valid",
      starterCode = """s = input().strip()
pairs = {")": "(", "]": "[", "}": "{"}
stack = []
ok = True
for ch in s:
    if ch in "([{":
        stack.append(ch)
    elif ch in pairs:
        if not stack or stack.pop() != pairs[ch]:
            ok = False
            break
print("Valid" if ok and not stack else "Invalid")""",
      testCases = listOf(
        PythonTestCase("Nested", "{[()]}", "Valid"),
        PythonTestCase("Mismatched", "([)]", "Invalid"),
        PythonTestCase("Unclosed", "{((", "Invalid")
      )
    ),
    PythonPracticeProblem(
      id = "py_prac_10",
      title = "Group Anagrams Sorted",
      difficulty = PythonPracticeDifficulty.HARD,
      topicTag = "Dictionaries & Sorting",
      problemDescription = "Given space-separated words, group anagrams together. Sort words inside each group alphabetically, and sort groups by their first word.",
      inputFormat = "Single line of space-separated lowercase words.",
      outputFormat = "One group per line, space-separated.",
      sampleInput = "eat tea tan ate nat bat",
      sampleOutput = "ate eat tea\nbat\nnat tan",
      starterCode = """from collections import defaultdict

words = input().split()
groups = defaultdict(list)
for w in words:
    groups["".join(sorted(w))].append(w)
result = sorted(sorted(g) for g in groups.values())
for g in result:
    print(" ".join(g))""",
      testCases = listOf(
        PythonTestCase("Six Words", "eat tea tan ate nat bat", "ate eat tea\nbat\nnat tan"),
        PythonTestCase("Two Groups", "stop post opts cat act", "act cat\nopts post stop"),
        PythonTestCase("Single Word", "python", "python")
      )
    ),
    PythonPracticeProblem(
      id = "py_prac_11",
      title = "Longest Increasing Subsequence Length",
      difficulty = PythonPracticeDifficulty.HARD,
      topicTag = "Dynamic Programming",
      problemDescription = "Given space-separated integers, compute the length of the strictly longest increasing subsequence (O(N log N) via `bisect`).",
      inputFormat = "Space-separated integers.",
      outputFormat = "Length of longest strictly increasing subsequence.",
      sampleInput = "10 9 2 5 3 7 101 18",
      sampleOutput = "4",
      starterCode = """from bisect import bisect_left

nums = list(map(int, input().split()))
tails = []
for x in nums:
    pos = bisect_left(tails, x)
    if pos == len(tails):
        tails.append(x)
    else:
        tails[pos] = x
print(len(tails))""",
      testCases = listOf(
        PythonTestCase("Classic LIS", "10 9 2 5 3 7 101 18", "4"),
        PythonTestCase("Strictly Increasing", "1 2 3 4 5", "5"),
        PythonTestCase("All Equal", "7 7 7 7", "1")
      )
    ),
    PythonPracticeProblem(
      id = "py_prac_12",
      title = "LRU Cache Simulator",
      difficulty = PythonPracticeDifficulty.HARD,
      topicTag = "OrderedDict / Design",
      problemDescription = "Simulate an LRU cache of capacity `C` (line 1). Commands on remaining lines: `PUT k v` or `GET k` (prints value or `-1`).",
      inputFormat = "Line 1: capacity C. Remaining lines: PUT k v or GET k.",
      outputFormat = "Output for each GET command on a new line.",
      sampleInput = "2\nPUT 1 10\nPUT 2 20\nGET 1\nPUT 3 30\nGET 2\nGET 3",
      sampleOutput = "10\n-1\n30",
      starterCode = """import sys
from collections import OrderedDict

lines = [line.strip() for line in sys.stdin if line.strip()]
cap = int(lines[0])
cache = OrderedDict()

for cmd_line in lines[1:]:
    parts = cmd_line.split()
    if parts[0] == "PUT":
        k, v = int(parts[1]), int(parts[2])
        if k in cache:
            cache.move_to_end(k)
        cache[k] = v
        if len(cache) > cap:
            cache.popitem(last=False)
    elif parts[0] == "GET":
        k = int(parts[1])
        if k not in cache:
            print(-1)
        else:
            cache.move_to_end(k)
            print(cache[k])""",
      testCases = listOf(
        PythonTestCase("Capacity 2 Eviction", "2\nPUT 1 10\nPUT 2 20\nGET 1\nPUT 3 30\nGET 2\nGET 3", "10\n-1\n30"),
        PythonTestCase("Update Existing Key", "2\nPUT 1 5\nPUT 1 99\nGET 1", "99"),
        PythonTestCase("Capacity 1", "1\nPUT 5 50\nPUT 6 60\nGET 5\nGET 6", "-1\n60")
      )
    )
  )

  val quizQuestions: List<PythonQuizQuestion> = listOf(
    // ---- BEGINNER QUIZZES (15) ----
    PythonQuizQuestion(
      id = "py_q_b01", level = PythonLevel.BEGINNER, topicTag = "History",
      question = "Who created Python and when was it first publicly released?",
      options = listOf("Bjarne Stroustrup in 1985", "Guido van Rossum in 1991", "James Gosling in 1995", "Dennis Ritchie in 1972"),
      correctIndex = 1,
      explanation = "Guido van Rossum began designing Python in 1989 and released Python 0.9.0 publicly in 1991."
    ),
    PythonQuizQuestion(
      id = "py_q_b02", level = PythonLevel.BEGINNER, topicTag = "Variables",
      question = "Which variable name is invalid in Python?",
      options = listOf("_user_age", "total2", "2total", "camelCaseName"),
      correctIndex = 2,
      explanation = "Identifiers cannot start with a digit in Python (`2total` raises a `SyntaxError`)."
    ),
    PythonQuizQuestion(
      id = "py_q_b03", level = PythonLevel.BEGINNER, topicTag = "Input",
      question = "What data type does Python's `input()` function always return?",
      options = listOf("int", "str", "float", "bool"),
      correctIndex = 1,
      explanation = "`input()` always returns a `str`. You must cast with `int()` or `float()` for arithmetic."
    ),
    PythonQuizQuestion(
      id = "py_q_b04", level = PythonLevel.BEGINNER, topicTag = "Operators",
      question = "What is the output of `print(7 // 2, 7 % 2, 2 ** 3)`?",
      options = listOf("3.5 1 6", "3 1 8", "3 0 8", "4 1 6"),
      correctIndex = 1,
      explanation = "`//` performs integer floor division (`3`), `%` computes remainder (`1`), and `**` raises `2` to power `3` (`8`)."
    ),
    PythonQuizQuestion(
      id = "py_q_b05", level = PythonLevel.BEGINNER, topicTag = "Syntax",
      question = "How does Python define code blocks inside `if`, `for`, or `def`?",
      options = listOf("Curly braces { }", "BEGIN and END keywords", "Consistent indentation", "Semicolons"),
      correctIndex = 2,
      explanation = "Python uses indentation (conventionally 4 spaces per block) instead of curly braces."
    ),
    PythonQuizQuestion(
      id = "py_q_b06", level = PythonLevel.BEGINNER, topicTag = "Data Types",
      question = "What is the output of `print(type(5 / 2).__name__)` in Python 3?",
      options = listOf("int", "float", "double", "str"),
      correctIndex = 1,
      explanation = "Single slash `/` always performs true floating-point division in Python 3 (`2.5`), returning `float`."
    ),
    PythonQuizQuestion(
      id = "py_q_b07", level = PythonLevel.BEGINNER, topicTag = "Boolean Logic",
      question = "What does `bool(\"\")` and `bool(\"0\")` evaluate to?",
      options = listOf("False, False", "True, True", "False, True", "True, False"),
      correctIndex = 2,
      explanation = "An empty string is falsy (`False`), while any non-empty string including `\"0\"` is truthy (`True`)."
    ),
    PythonQuizQuestion(
      id = "py_q_b08", level = PythonLevel.BEGINNER, topicTag = "Identity Operators",
      question = "What is the difference between `==` and `is` in Python?",
      options = listOf("They are identical", "`==` checks value equality; `is` checks object identity", "`is` converts types; `==` does not", "`==` only compares numbers"),
      correctIndex = 1,
      explanation = "`==` compares values (`__eq__`), whereas `is` tests whether both variables point to the same object in memory (`id(a) == id(b)`)."
    ),
    PythonQuizQuestion(
      id = "py_q_b09", level = PythonLevel.BEGINNER, topicTag = "Membership",
      question = "What does `'py' in 'python'` evaluate to?",
      options = listOf("0", "True", "False", "None"),
      correctIndex = 1,
      explanation = "The `in` membership operator checks whether the substring `'py'` exists inside `'python'`."
    ),
    PythonQuizQuestion(
      id = "py_q_b10", level = PythonLevel.BEGINNER, topicTag = "Control Flow",
      question = "Which Python 3.10+ construct allows structural pattern matching similar to switch statements?",
      options = listOf("switch-case", "select-when", "match-case", "choose-of"),
      correctIndex = 2,
      explanation = "Python 3.10 introduced `match ... case` with pattern destructuring and `_` wildcard matching."
    ),
    PythonQuizQuestion(
      id = "py_q_b11", level = PythonLevel.BEGINNER, topicTag = "Loops",
      question = "What sequence does `list(range(2, 10, 3))` produce?",
      options = listOf("[2, 5, 8]", "[2, 5, 8, 10]", "[2, 3, 4]", "[3, 6, 9]"),
      correctIndex = 0,
      explanation = "`range(start=2, stop=10, step=3)` yields `2`, `5`, `8` (stopping before `10`)."
    ),
    PythonQuizQuestion(
      id = "py_q_b12", level = PythonLevel.BEGINNER, topicTag = "Loops",
      question = "What does the `pass` statement do in Python?",
      options = listOf("Skips the rest of the current loop iteration", "Exits the loop immediately", "Acts as a no-op placeholder", "Returns None from a script"),
      correctIndex = 2,
      explanation = "`pass` is a null placeholder statement used when syntax requires a body (such as empty classes/functions)."
    ),
    PythonQuizQuestion(
      id = "py_q_b13", level = PythonLevel.BEGINNER, topicTag = "Type Conversion",
      question = "What is the result of `int(3.99)`?",
      options = listOf("4", "3", "3.99", "ValueError"),
      correctIndex = 1,
      explanation = "`int()` truncates decimal digits toward zero rather than rounding, producing `3`."
    ),
    PythonQuizQuestion(
      id = "py_q_b14", level = PythonLevel.BEGINNER, topicTag = "Keywords",
      question = "Which of these is NOT a Python reserved keyword?",
      options = listOf("nonlocal", "elif", "define", "yield"),
      correctIndex = 2,
      explanation = "Functions use `def`, not `define`. `nonlocal`, `elif`, and `yield` are reserved keywords."
    ),
    PythonQuizQuestion(
      id = "py_q_b15", level = PythonLevel.BEGINNER, topicTag = "Python 2 vs 3",
      question = "Which statement was changed into a function in Python 3?",
      options = listOf("return", "print", "import", "while"),
      correctIndex = 1,
      explanation = "In Python 2 `print \"hi\"` was a statement; in Python 3 `print(\"hi\")` is a standard function."
    ),

    // ---- INTERMEDIATE QUIZZES (15) ----
    PythonQuizQuestion(
      id = "py_q_i01", level = PythonLevel.INTERMEDIATE, topicTag = "Strings",
      question = "What does `\"Python\"[::-1]` return?",
      options = listOf("\"Python\"", "\"nohtyP\"", "\"Pto\"", "IndexError"),
      correctIndex = 1,
      explanation = "A slice step of `-1` iterates from the end to the start of the string, reversing it."
    ),
    PythonQuizQuestion(
      id = "py_q_i02", level = PythonLevel.INTERMEDIATE, topicTag = "Lists",
      question = "What is the difference between `list.sort()` and `sorted(list)`?",
      options = listOf(
        "`sort()` mutates in-place & returns None; `sorted()` returns a new list",
        "`sort()` works on tuples; `sorted()` only works on lists",
        "Both return a new sorted list",
        "There is no difference"
      ),
      correctIndex = 0,
      explanation = "`list.sort()` modifies the list in-place returning `None`, while `sorted()` works on any iterable and returns a new list."
    ),
    PythonQuizQuestion(
      id = "py_q_i03", level = PythonLevel.INTERMEDIATE, topicTag = "Tuples",
      question = "How do you create a tuple containing a single integer `5`?",
      options = listOf("(5)", "(5,)", "[5]", "tuple(5)"),
      correctIndex = 1,
      explanation = "A trailing comma `(5,)` is required to distinguish a 1-element tuple from grouped parentheses `(5)`."
    ),
    PythonQuizQuestion(
      id = "py_q_i04", level = PythonLevel.INTERMEDIATE, topicTag = "Sets",
      question = "How do you create an empty set in Python?",
      options = listOf("{}", "set()", "[]", "empty_set()"),
      correctIndex = 1,
      explanation = "`{}` creates an empty dictionary (`dict`), so an empty set must be constructed using `set()`."
    ),
    PythonQuizQuestion(
      id = "py_q_i05", level = PythonLevel.INTERMEDIATE, topicTag = "Dictionaries",
      question = "What happens when you access a missing key using `d.get('score', 0)`?",
      options = listOf("Raises KeyError", "Returns None", "Returns 0", "Inserts 'score': 0 into d"),
      correctIndex = 2,
      explanation = "`dict.get(key, default)` safely returns `default` (`0`) without mutating the dictionary or throwing `KeyError`."
    ),
    PythonQuizQuestion(
      id = "py_q_i06", level = PythonLevel.INTERMEDIATE, topicTag = "Functions",
      question = "Why is `def add(item, target=[]):` a classic Python pitfall?",
      options = listOf(
        "Lists cannot be parameters",
        "The default mutable list is created once at `def` time and shared across calls",
        "It raises TypeError on the second call",
        "Parameters cannot have defaults"
      ),
      correctIndex = 1,
      explanation = "Default arguments are evaluated once when `def` executes; use `target=None` and initialize inside the function."
    ),
    PythonQuizQuestion(
      id = "py_q_i07", level = PythonLevel.INTERMEDIATE, topicTag = "Arguments",
      question = "What type do `*args` and `**kwargs` receive inside a function body?",
      options = listOf("list and set", "tuple and dict", "dict and list", "set and tuple"),
      correctIndex = 1,
      explanation = "`*args` collects extra positional arguments into a `tuple`; `**kwargs` collects extra keyword arguments into a `dict`."
    ),
    PythonQuizQuestion(
      id = "py_q_i08", level = PythonLevel.INTERMEDIATE, topicTag = "Lambda",
      question = "What does `(lambda x, y: x * y)(4, 5)` evaluate to?",
      options = listOf("9", "20", "<function>", "SyntaxError"),
      correctIndex = 1,
      explanation = "Immediately invoking the two-argument lambda with `(4, 5)` returns `20`."
    ),
    PythonQuizQuestion(
      id = "py_q_i09", level = PythonLevel.INTERMEDIATE, topicTag = "File Handling",
      question = "Why should file operations use `with open(...) as f:`?",
      options = listOf(
        "It encrypts the file automatically",
        "It guarantees the file is closed automatically even if an exception occurs",
        "It prevents reading binary data",
        "It doubles disk write speed"
      ),
      correctIndex = 1,
      explanation = "Context managers (`with`) guarantee `__exit__()` closes the file handle safely upon block exit or error."
    ),
    PythonQuizQuestion(
      id = "py_q_i10", level = PythonLevel.INTERMEDIATE, topicTag = "Exception Handling",
      question = "When does the `else` block of a `try / except / else / finally` statement run?",
      options = listOf(
        "Whenever an exception occurs",
        "Only if NO exception occurred in the try block",
        "Always before try",
        "Only inside loops"
      ),
      correctIndex = 1,
      explanation = "`else` executes only when the `try` block completes with zero exceptions, whereas `finally` always runs."
    ),
    PythonQuizQuestion(
      id = "py_q_i11", level = PythonLevel.INTERMEDIATE, topicTag = "Comprehensions",
      question = "What does `[x**2 for x in range(5) if x % 2 == 1]` evaluate to?",
      options = listOf("[0, 4, 16]", "[1, 9]", "[1, 4, 9, 16]", "[1, 3]"),
      correctIndex = 1,
      explanation = "Odd values in `0..4` are `1` and `3`, whose squares are `[1, 9]`."
    ),
    PythonQuizQuestion(
      id = "py_q_i12", level = PythonLevel.INTERMEDIATE, topicTag = "Iterators",
      question = "Which pair of methods defines Python's iterator protocol?",
      options = listOf("__start__ and __stop__", "__iter__ and __next__", "__enter__ and __exit__", "__init__ and __del__"),
      correctIndex = 1,
      explanation = "Iterators implement `__iter__()` returning self and `__next__()` returning the next element or raising `StopIteration`."
    ),
    PythonQuizQuestion(
      id = "py_q_i13", level = PythonLevel.INTERMEDIATE, topicTag = "Generators",
      question = "What distinguishes a generator function from a regular function?",
      options = listOf("It uses `return` twice", "It uses `yield` instead of `return` to pause/resume lazily", "It requires `@generator` decorator", "It runs on GPU"),
      correctIndex = 1,
      explanation = "Any function containing `yield` returns a lazy generator iterator preserving execution state between `next()` calls."
    ),
    PythonQuizQuestion(
      id = "py_q_i14", level = PythonLevel.INTERMEDIATE, topicTag = "Decorators",
      question = "What helper from `functools` preserves the original wrapped function's `__name__` and `__doc__` inside a decorator?",
      options = listOf("@functools.cache", "@functools.wraps(func)", "@functools.partial", "@functools.reduce"),
      correctIndex = 1,
      explanation = "`@functools.wraps(func)` copies metadata like `__name__` and docstring onto the wrapper function."
    ),
    PythonQuizQuestion(
      id = "py_q_i15", level = PythonLevel.INTERMEDIATE, topicTag = "Modules",
      question = "What is the purpose of `if __name__ == \"__main__\":`?",
      options = listOf(
        "Creates a private variable",
        "Runs the block only when the file is executed directly, not when imported",
        "Forces multithreading",
        "Defines the entry class"
      ),
      correctIndex = 1,
      explanation = "`__name__` equals `\"__main__\"` only when launched directly, letting modules remain cleanly importable."
    ),

    // ---- ADVANCED QUIZZES (15) ----
    PythonQuizQuestion(
      id = "py_q_a01", level = PythonLevel.ADVANCED, topicTag = "OOP Encapsulation",
      question = "How does Python name-mangle an attribute named `__balance` inside class `Account`?",
      options = listOf("_balance", "_Account__balance", "__Account_balance", "It throws an error"),
      correctIndex = 1,
      explanation = "Double-underscore attributes are mangled to `_ClassName__attr` (`_Account__balance`) to avoid accidental subclass collisions."
    ),
    PythonQuizQuestion(
      id = "py_q_a02", level = PythonLevel.ADVANCED, topicTag = "Methods",
      question = "What is the first parameter automatically passed to a `@classmethod`?",
      options = listOf("self (the instance)", "cls (the class itself)", "None", "super"),
      correctIndex = 1,
      explanation = "`@classmethod` receives the class `cls` as its first argument; `@staticmethod` receives neither `self` nor `cls`."
    ),
    PythonQuizQuestion(
      id = "py_q_a03", level = PythonLevel.ADVANCED, topicTag = "Inheritance & MRO",
      question = "Which algorithm does Python use to resolve Method Resolution Order (MRO) in multiple inheritance?",
      options = listOf("Depth-first pre-order", "C3 Linearization", "Breadth-first traversal", "Alphabetical lookup"),
      correctIndex = 1,
      explanation = "Python uses C3 Linearization (`ClassName.__mro__`) to ensure monotonic, diamond-safe inheritance order."
    ),
    PythonQuizQuestion(
      id = "py_q_a04", level = PythonLevel.ADVANCED, topicTag = "Abstraction",
      question = "Which standard module provides abstract base classes (`ABC`) and `@abstractmethod`?",
      options = listOf("typing", "abc", "collections", "dataclasses"),
      correctIndex = 1,
      explanation = "The `abc` module prevents instantiation of subclasses that fail to implement required `@abstractmethod` hooks."
    ),
    PythonQuizQuestion(
      id = "py_q_a05", level = PythonLevel.ADVANCED, topicTag = "Magic Methods",
      question = "Which magic method powers Python's `+` binary addition operator for custom objects?",
      options = listOf("__plus__", "__add__", "__sum__", "__concat__"),
      correctIndex = 1,
      explanation = "`a + b` invokes `a.__add__(b)` (falling back to `b.__radd__(a)` if `NotImplemented` is returned)."
    ),
    PythonQuizQuestion(
      id = "py_q_a06", level = PythonLevel.ADVANCED, topicTag = "Standard Library",
      question = "What module converts between Python objects and JSON text strings?",
      options = listOf("pickle", "json", "csv", "marshal"),
      correctIndex = 1,
      explanation = "`json.dumps()`/`json.loads()` convert dicts/lists cleanly to/from JSON strings."
    ),
    PythonQuizQuestion(
      id = "py_q_a07", level = PythonLevel.ADVANCED, topicTag = "Regex",
      question = "What does `re.findall(r\"\\d+\", \"Room 404, Floor 2\")` return?",
      options = listOf("['4', '0', '4', '2']", "['404', '2']", "'404'", "('404', '2')"),
      correctIndex = 1,
      explanation = "`\\d+` matches consecutive digit sequences, returning `['404', '2']`."
    ),
    PythonQuizQuestion(
      id = "py_q_a08", level = PythonLevel.ADVANCED, topicTag = "Databases",
      question = "Why should SQLite queries use `?` placeholders instead of Python f-strings?",
      options = listOf(
        "f-strings don't work inside `execute()`",
        "Parameterized `?` placeholders prevent SQL injection attacks",
        "It uses less RAM",
        "`sqlite3` requires 3 parameters"
      ),
      correctIndex = 1,
      explanation = "Parameterized queries bind parameters safely inside the SQLite driver, eliminating SQL injection."
    ),
    PythonQuizQuestion(
      id = "py_q_a09", level = PythonLevel.ADVANCED, topicTag = "NumPy & Pandas",
      question = "Why is NumPy vectorization (`arr * 2`) much faster than a pure Python `for` loop?",
      options = listOf(
        "NumPy ignores floating point precision",
        "NumPy operates on contiguous typed arrays in compiled C loops without Python per-element boxing",
        "NumPy uses SQL internally",
        "Python loops always sleep 1ms"
      ),
      correctIndex = 1,
      explanation = "NumPy `ndarray` executes contiguous SIMD/C loops over unboxed homogeneous numeric buffers."
    ),
    PythonQuizQuestion(
      id = "py_q_a10", level = PythonLevel.ADVANCED, topicTag = "Concurrency & GIL",
      question = "Which Python concurrency model is best for CPU-bound heavy math across multiple cores (bypassing the GIL)?",
      options = listOf("threading", "asyncio", "multiprocessing / ProcessPoolExecutor", "generators"),
      correctIndex = 2,
      explanation = "`multiprocessing` spawns separate Python interpreter processes, giving each its own GIL and CPU core."
    ),
    PythonQuizQuestion(
      id = "py_q_a11", level = PythonLevel.ADVANCED, topicTag = "Asyncio",
      question = "Where can the `await` keyword be used in Python?",
      options = listOf("Anywhere at module top-level", "Inside functions defined with `async def`", "Only inside `threading.Thread`", "Inside any `lambda`"),
      correctIndex = 1,
      explanation = "`await` suspends coroutine execution inside `async def` functions while the event loop handles other tasks."
    ),
    PythonQuizQuestion(
      id = "py_q_a12", level = PythonLevel.ADVANCED, topicTag = "Memory Management",
      question = "What two mechanisms handle memory cleanup in standard CPython?",
      options = listOf(
        "Manual `free()` and destructors",
        "Reference counting plus generational cyclic garbage collection",
        "Mark-compact only",
        "Stack allocation only"
      ),
      correctIndex = 1,
      explanation = "CPython immediately frees objects when reference count reaches 0, and `gc` periodically collects reference cycles."
    ),
    PythonQuizQuestion(
      id = "py_q_a13", level = PythonLevel.ADVANCED, topicTag = "Design Patterns",
      question = "In Django vs Flask, how do the two Python web frameworks primarily differ?",
      options = listOf(
        "Django is synchronous-only; Flask is compiled",
        "Django is full-stack batteries-included (ORM, Admin, Auth); Flask is a minimalist microframework",
        "Flask includes a built-in ORM and Admin by default",
        "Django cannot serve JSON APIs"
      ),
      correctIndex = 1,
      explanation = "Django provides ORM, Admin, Auth, and migrations out-of-the-box; Flask gives minimal routing so you compose libraries freely."
    ),
    PythonQuizQuestion(
      id = "py_q_a14", level = PythonLevel.ADVANCED, topicTag = "Testing",
      question = "Which standard-library class must test cases inherit from when using `unittest`?",
      options = listOf("unittest.Suite", "unittest.TestCase", "unittest.Runner", "pytest.Case"),
      correctIndex = 1,
      explanation = "Test classes subclass `unittest.TestCase` and define methods prefixed with `test_`."
    ),
    PythonQuizQuestion(
      id = "py_q_a15", level = PythonLevel.ADVANCED, topicTag = "Modern Python",
      question = "What decorator eliminates boilerplate `__init__`, `__repr__`, and `__eq__` methods in data classes (Python 3.7+)?",
      options = listOf("@property", "@dataclass", "@staticmethod", "@abstractmethod"),
      correctIndex = 1,
      explanation = "`@dataclasses.dataclass` auto-generates `__init__`, `__repr__`, and `__eq__` directly from type-annotated fields."
    )
  )
}
