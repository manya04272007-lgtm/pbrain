package com.example.data

import com.example.model.PythonLesson
import com.example.model.PythonLessonMcq
import com.example.model.PythonLevel
import com.example.model.PythonLineExplanation

object PythonLessonsBeginnerPart2 {
  val lessons: List<PythonLesson> = listOf(
    PythonLesson(
      id = "py_b_19",
      number = 19,
      level = PythonLevel.BEGINNER,
      topicName = "Comparison Operators",
      introduction = "Programs make smart choices by comparing two values and checking whether the comparison is True or False.",
      definition = "Comparison (relational) operators compare two values and return a boolean (`True` or `False`): `==`, `!=`, `>`, `<`, `>=`, and `<=`.",
      detailedExplanation = "You can compare numbers (`10 > 3`), strings alphabetically by character code (`\"apple\" < \"banana\"`), and even chain comparisons cleanly in Python (`10 <= age <= 60`). Remember: `==` tests equality while `=` assigns a variable. Comparing completely unrelated types like `5 < \"hello\"` raises a `TypeError` in Python 3.",
      importantPoints = listOf(
        "`==` checks equal values; `!=` checks not equal.",
        "`>`, `<`, `>=`, `<=` compare magnitude or alphabetical order.",
        "Strings compare lexicographically (uppercase letters come before lowercase in ASCII).",
        "Chaining (`a < b < c`) avoids repeating variables."
      ),
      syntax = """score >= 50
name != "Admin"
10 <= x <= 20""",
      exampleSummary = "Evaluate comparison operators on numbers and strings, including chained bounds.",
      workingProgram = """x, y = 15, 20
print("x == y:", x == y)
print("x != y:", x != y)
print("x < y:", x < y)
print("10 <= x <= 20:", 10 <= x <= 20)
print("'cat' < 'dog':", "cat" < "dog")""",
      expectedOutput = """x == y: False
x != y: True
x < y: True
10 <= x <= 20: True
'cat' < 'dog': True""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("x == y", "Compares 15 and 20 -> False."),
        PythonLineExplanation("10 <= x <= 20", "Checks if 15 lies between 10 and 20 inclusive."),
        PythonLineExplanation("\"cat\" < \"dog\"", "Compares first characters `'c' < 'd'` -> True.")
      ),
      realWorldApplications = listOf(
        "Validating user passwords, exam pass thresholds, and date ranges",
        "Sorting lists of names alphabetically"
      ),
      commonErrors = listOf(
        "Comparing floats with `==` after arithmetic like `0.1 + 0.2 == 0.3` (use `math.isclose()`).",
        "Confusing `=` assignment with `==` comparison."
      ),
      practiceQuestions = listOf(
        "Check if an integer `n` is between 1 and 100 using a single chained comparison.",
        "Verify why `\"Apple\" < \"apple\"` returns True."
      ),
      mcq = PythonLessonMcq(
        question = "What does the expression `10 < 15 < 20` evaluate to in Python?",
        options = listOf("SyntaxError", "True", "False", "15"),
        correctIndex = 1,
        explanation = "Python supports chained comparisons, meaning `10 < 15 and 15 < 20`, which is `True`."
      )
    ),
    PythonLesson(
      id = "py_b_20",
      number = 20,
      level = PythonLevel.BEGINNER,
      topicName = "Logical Operators",
      introduction = "Real-world rules often combine multiple checks, such as 'logged in AND verified' or 'weekend OR holiday'.",
      definition = "Logical operators (`and`, `or`, `not`) combine or invert boolean conditions to build compound decision rules.",
      detailedExplanation = "`and` returns True only when BOTH sides are True. `or` returns True when AT LEAST ONE side is True. `not` flips True to False and False to True. Python uses short-circuit evaluation: in `False and func()`, Python skips calling `func()` because the overall answer is already False!",
      importantPoints = listOf(
        "Precedence order: `not` runs first, then `and`, then `or`.",
        "Short-circuiting prevents crashes in patterns like `x != 0 and 10 / x > 1`.",
        "`and` and `or` return the actual deciding operand (e.g., `name or \"Guest\"`)."
      ),
      syntax = """if age >= 18 and has_id:
    print("Allowed")""",
      exampleSummary = "Combine eligibility conditions using `and`, `or`, `not`, and default fallback with `or`.",
      workingProgram = """age = 22
has_ticket = True
is_banned = False

can_enter = age >= 18 and has_ticket and not is_banned
print("Can enter:", can_enter)

username = ""
display_name = username or "GuestUser"
print("Display name:", display_name)""",
      expectedOutput = """Can enter: True
Display name: GuestUser""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("age >= 18 and has_ticket and not is_banned", "All three criteria must pass for True."),
        PythonLineExplanation("username or \"GuestUser\"", "Because empty string is falsy, `or` evaluates and returns \"GuestUser\".")
      ),
      realWorldApplications = listOf(
        "Authentication checks (valid token AND active role)",
        "Preventing division by zero using `denom != 0 and num / denom > 2`"
      ),
      commonErrors = listOf(
        "Writing `&&`, `||`, or `!` from C/Java—Python uses English words `and`, `or`, `not`.",
        "Writing `if x == 1 or 2:`—that checks `if (x == 1) or bool(2)` which is ALWAYS True! Write `if x == 1 or x == 2:` or `x in (1, 2)`."
      ),
      practiceQuestions = listOf(
        "Write an `and`/`or` condition checking whether a year is a leap year.",
        "Use `or` to provide a fallback value when a string variable is empty."
      ),
      mcq = PythonLessonMcq(
        question = "Which operator evaluates first when no parentheses are used?",
        options = listOf("or", "and", "not", "Left-to-right equally"),
        correctIndex = 2,
        explanation = "`not` has higher precedence than `and`, which has higher precedence than `or`."
      )
    ),
    PythonLesson(
      id = "py_b_21",
      number = 21,
      level = PythonLevel.BEGINNER,
      topicName = "Assignment Operators",
      introduction = "Updating counters and running totals happens constantly in loops, so Python offers concise shorthand operators.",
      definition = "Assignment operators store or update values in variables, including simple `=` and augmented compound operators like `+=`, `-=`, `*=`, `/=`, `//=`, `%=`, and `**=`.",
      detailedExplanation = "Instead of writing `score = score + 10`, you can write `score += 10`. Compound operators keep loops concise and clean. Note that Python does NOT have `++` or `--` operators—always use `count += 1` or `count -= 1` instead.",
      importantPoints = listOf(
        "No `++` or `--` in Python; use `+= 1` and `-= 1`.",
        "Works on strings and lists too: `msg += \"!\"`, `items *= 2`.",
        "Python 3.8+ also introduced the walrus operator `:=` to assign inside an expression."
      ),
      syntax = """count = 10
count += 5   # 15
count *= 2   # 30""",
      exampleSummary = "Apply multiple compound assignment operators step-by-step on a wallet balance.",
      workingProgram = """balance = 100
print("Start:", balance)
balance += 50
print("After +50:", balance)
balance -= 30
print("After -30:", balance)
balance *= 2
print("Doubled:", balance)
balance //= 7
print("Floor div by 7:", balance)""",
      expectedOutput = """Start: 100
After +50: 150
After -30: 120
Doubled: 240
Floor div by 7: 34""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("balance += 50", "Shorthand for `balance = balance + 50`."),
        PythonLineExplanation("balance //= 7", "Divides 240 by 7 using floor division and stores 34.")
      ),
      realWorldApplications = listOf(
        "Accumulating sums, counters, and bank balances in loops",
        "Building output text incrementally with `+=`"
      ),
      commonErrors = listOf(
        "Writing `i++` inside a while loop—causes `SyntaxError` in Python.",
        "Writing `+=` on a variable before initializing it causes `NameError`."
      ),
      practiceQuestions = listOf(
        "Start `x = 2` and raise it to power 3 using `**=`.",
        "Use `+=` to append \" World\" onto `greeting = \"Hello\"`."
      ),
      mcq = PythonLessonMcq(
        question = "How do you increment a variable `i` by 1 in Python?",
        options = listOf("i++", "++i", "i += 1", "inc(i)"),
        correctIndex = 2,
        explanation = "Python does not support `++`; use `i += 1` or `i = i + 1`."
      )
    ),
    PythonLesson(
      id = "py_b_22",
      number = 22,
      level = PythonLevel.BEGINNER,
      topicName = "Membership Operators",
      introduction = "Checking whether an item exists inside a string, list, or dictionary takes just two letters in Python.",
      definition = "Membership operators (`in` and `not in`) test whether a value or substring is found inside a sequence or collection, returning `True` or `False`.",
      detailedExplanation = "`in` makes Python feel like natural English: `\"@\" in email` checks substrings inside strings, `\"admin\" in roles` searches lists/tuples/sets, and `\"name\" in user_dict` checks whether a key exists in a dictionary. When checking large collections repeatedly, using a `set` makes `in` super fast (O(1) average time).",
      importantPoints = listOf(
        "`in` on `str` checks substrings (`\"py\" in \"python\"` -> True).",
        "`in` on `dict` checks KEYS by default, not values.",
        "`not in` is cleaner and more Pythonic than `not (x in y)`."
      ),
      syntax = """if "@" in email:
    print("Looks like an email")""",
      exampleSummary = "Check membership across a string, list, set, and dictionary.",
      workingProgram = """languages = ["C", "C++", "Python", "Java"]
email = "student@pbrain.dev"
profile = {"name": "Diya", "track": "AI"}

print("'Python' in languages:", "Python" in languages)
print("'Ruby' not in languages:", "Ruby" not in languages)
print("'@' in email:", "@" in email)
print("'track' in profile:", "track" in profile)""",
      expectedOutput = """'Python' in languages: True
'Ruby' not in languages: True
'@' in email: True
'track' in profile: True""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("\"Python\" in languages", "Searches list elements for \"Python\" -> True."),
        PythonLineExplanation("\"@\" in email", "Checks substring containment inside `email`."),
        PythonLineExplanation("\"track\" in profile", "Checks if \"track\" is a key in `profile` dictionary.")
      ),
      realWorldApplications = listOf(
        "Validating vowels, allowed file extensions, and forbidden words",
        "Checking user permissions in role sets"
      ),
      commonErrors = listOf(
        "Assuming `val in my_dict` searches dictionary values—use `val in my_dict.values()` for values.",
        "Forgetting case sensitivity (`\"python\" in \"Python\"` is False)."
      ),
      practiceQuestions = listOf(
        "Check if a single letter variable `ch = 'e'` is a vowel using `in \"aeiouAEIOU\"`.",
        "Test `\"AI\" in profile.values()` on the example dictionary."
      ),
      mcq = PythonLessonMcq(
        question = "When using `x in my_dict`, what does Python search by default?",
        options = listOf("Dictionary values", "Dictionary keys", "Both keys and values", "Raises TypeError"),
        correctIndex = 1,
        explanation = "`in` on a dictionary searches its keys in O(1) time."
      )
    ),
    PythonLesson(
      id = "py_b_23",
      number = 23,
      level = PythonLevel.BEGINNER,
      topicName = "Identity Operators",
      introduction = "Two different copies of the same list look equal, yet they are NOT the exact same object in memory.",
      definition = "Identity operators (`is` and `is not`) check whether two variables point to the exact same object in memory (same `id()`), rather than just having equal contents (`==`).",
      detailedExplanation = "Use `==` whenever comparing numbers, strings, or lists for equal values. Reserve `is` / `is not` mainly for checking singleton objects like `None` (`if result is None:`). Two separate lists `[1, 2]` and `[1, 2]` are `==` (equal value) but `is` returns `False` because they occupy two separate memory locations.",
      importantPoints = listOf(
        "`a is b` is equivalent to `id(a) == id(b)`.",
        "ALWAYS check `None` using `is None` or `is not None` (PEP 8).",
        "NEVER use `is` to compare user strings or arbitrary numbers—use `==`!"
      ),
      syntax = """data = None
if data is None:
    print("No data yet")""",
      exampleSummary = "Contrast `==` (value equality) vs `is` (same object in memory) using lists and `None`.",
      workingProgram = """list1 = [1, 2, 3]
list2 = [1, 2, 3]
alias = list1

print("list1 == list2:", list1 == list2)
print("list1 is list2:", list1 is list2)
print("list1 is alias:", list1 is alias)

token = None
print("token is None:", token is None)""",
      expectedOutput = """list1 == list2: True
list1 is list2: False
list1 is alias: True
token is None: True""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("list1 == list2", "True because both lists contain `[1, 2, 3]`."),
        PythonLineExplanation("list1 is list2", "False because they are two separate list objects in RAM."),
        PythonLineExplanation("alias = list1", "Makes `alias` point to the exact same object as `list1`.")
      ),
      realWorldApplications = listOf(
        "Safely handling missing optional arguments (`if param is None:`)",
        "Detecting shared mutable references while debugging"
      ),
      commonErrors = listOf(
        "Writing `x is 1000` instead of `x == 1000`—CPython only caches small ints (-5..256).",
        "Writing `x == None` instead of PEP 8 preferred `x is None`."
      ),
      practiceQuestions = listOf(
        "Compare `id(list1)` and `id(list2)` vs `id(alias)` in code.",
        "Write an `if value is not None:` guard check."
      ),
      mcq = PythonLessonMcq(
        question = "Which is the recommended PEP 8 way to test whether `res` is `None`?",
        options = listOf("res == None", "res is None", "not res", "res equals None"),
        correctIndex = 1,
        explanation = "`is None` (and `is not None`) directly checks identity against the singleton `None` object."
      )
    ),
    PythonLesson(
      id = "py_b_24",
      number = 24,
      level = PythonLevel.BEGINNER,
      topicName = "Bitwise Operators",
      introduction = "Under the hood, every integer is stored in binary bits (`0` and `1`), which Python lets you manipulate directly.",
      definition = "Bitwise operators act on binary bits of integers: `&` (AND), `|` (OR), `^` (XOR), `~` (NOT), `<<` (left shift), and `>>` (right shift).",
      detailedExplanation = "Bitwise logic powers permissions flags, low-level protocols, fast even/odd checks (`n & 1`), and clever coding interview tricks (like finding the single non-duplicate element using XOR `^`). Left shift `x << k` multiplies `x` by `2**k`, and right shift `x >> k` divides by `2**k`. You can inspect binary bits with `bin(n)`.",
      importantPoints = listOf(
        "`&` sets bit to 1 if both bits are 1; `|` if either bit is 1.",
        "`^` (XOR) sets bit to 1 if bits differ (`x ^ x == 0`, `x ^ 0 == x`).",
        "`<< 1` doubles a positive integer; `>> 1` halves it.",
        "`~x` equals `-(x + 1)` in two's complement representation."
      ),
      syntax = """a, b = 6, 3      # 110 & 011
print(a & b)     # 2 (010)
print(a | b)     # 7 (111)""",
      exampleSummary = "Run all six bitwise operators on binary integers and print their `bin()` form.",
      workingProgram = """a, b = 6, 3  # 0b110 and 0b011
print(f"a={bin(a)}, b={bin(b)}")
print("a & b  =", a & b, bin(a & b))
print("a | b  =", a | b, bin(a | b))
print("a ^ b  =", a ^ b, bin(a ^ b))
print("a << 1 =", a << 1, bin(a << 1))
print("a >> 1 =", a >> 1, bin(a >> 1))
print("~a     =", ~a)""",
      expectedOutput = """a=0b110, b=0b11
a & b  = 2 0b10
a | b  = 7 0b111
a ^ b  = 5 0b101
a << 1 = 12 0b1100
a >> 1 = 3 0b11
~a     = -7""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("a & b", "Binary 110 & 011 = 010 (decimal 2)."),
        PythonLineExplanation("a ^ b", "Binary 110 ^ 011 = 101 (decimal 5)."),
        PythonLineExplanation("a << 1", "Shifts bits left by 1 position, multiplying 6 by 2 -> 12.")
      ),
      realWorldApplications = listOf(
        "File permissions and bitmask feature flags",
        "XOR bit-manipulation DSA interview problems and checksums"
      ),
      commonErrors = listOf(
        "Confusing bitwise `&` / `|` with boolean `and` / `or`.",
        "Thinking `^` raises a number to a power—use `**` for exponentiation."
      ),
      practiceQuestions = listOf(
        "Check whether `n = 19` is odd using `(n & 1) == 1`.",
        "Use XOR across `[4, 1, 2, 1, 2]` to isolate the single unique number."
      ),
      mcq = PythonLessonMcq(
        question = "What does `5 ^ 3` evaluate to in Python?",
        options = listOf("125", "6", "1", "7"),
        correctIndex = 1,
        explanation = "In binary: `5` is `101` and `3` is `011`. `101 ^ 011 = 110`, which is decimal `6`."
      )
    ),
    PythonLesson(
      id = "py_b_25",
      number = 25,
      level = PythonLevel.BEGINNER,
      topicName = "Conditional Statements",
      introduction = "Programs become smart when they choose different paths depending on input or state.",
      definition = "Conditional statements (`if`, `elif`, `else`, `match-case`) control program flow by running specific indented blocks only when specified boolean conditions hold.",
      detailedExplanation = "Instead of running every line blindly from top to bottom, conditional branching lets code skip sections or pick one option out of several. Python checks conditions in order and executes ONLY the first branch whose condition evaluates to `True`. You can also write compact single-line conditional expressions (`status = \"Pass\" if score >= 40 else \"Fail\"`).",
      importantPoints = listOf(
        "All conditional headers (`if`, `elif`, `else`, `match`) end with `:`.",
        "Python evaluates any truthy/falsy value inside `if`, not just explicit booleans.",
        "Ternary expression syntax: `a if condition else b`."
      ),
      syntax = """# Single-line conditional expression
label = "Adult" if age >= 18 else "Minor" """,
      exampleSummary = "Show conditional branching plus Python's concise ternary expression.",
      workingProgram = """battery = 15
status = "Low Battery" if battery <= 20 else "Healthy"
print("Status:", status)

if battery <= 20:
    print("Action: Connect charger soon.")""",
      expectedOutput = """Status: Low Battery
Action: Connect charger soon.""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("\"Low Battery\" if battery <= 20 else \"Healthy\"", "Inline conditional expression picking one value cleanly."),
        PythonLineExplanation("if battery <= 20:", "Executes the indented warning only when battery is 20% or lower.")
      ),
      realWorldApplications = listOf(
        "App access checks, discount calculators, and alert notifications",
        "Choosing plural vs singular labels cleanly with ternary expressions"
      ),
      commonErrors = listOf(
        "Omitting the `else` part in a ternary expression—ternary ALWAYS requires both `if` and `else`.",
        "Forgetting indentation under `if:`."
      ),
      practiceQuestions = listOf(
        "Write a one-line conditional expression that sets `parity = \"Even\"` or `\"Odd\"` for `n = 11`.",
        "Test truthiness of an empty list in `if items:`."
      ),
      mcq = PythonLessonMcq(
        question = "Which is the valid Python ternary conditional expression syntax?",
        options = listOf("cond ? a : b", "a if cond else b", "if cond then a else b", "a ? cond : b"),
        correctIndex = 1,
        explanation = "Python writes conditional expressions as `value_if_true if condition else value_if_false`."
      )
    ),
    PythonLesson(
      id = "py_b_26",
      number = 26,
      level = PythonLevel.BEGINNER,
      topicName = "If Statement",
      introduction = "The simple `if` statement acts like a gatekeeper: run these steps ONLY when a rule is true.",
      definition = "The `if` statement evaluates a condition once and runs its indented body only if that condition evaluates to `True`.",
      detailedExplanation = "When Python reaches `if condition:`, it evaluates `condition`. If True, every indented line below it runs; then execution continues after the block. If False, the entire indented block is skipped immediately.",
      importantPoints = listOf(
        "Must end with a colon `:`.",
        "The indented block must contain at least one statement (or `pass`).",
        "Unindented lines afterward ALWAYS execute whether `if` ran or not."
      ),
      syntax = """if temperature > 35:
    print("Heat alert!")""",
      exampleSummary = "Check a threshold temperature and trigger an optional warning alert.",
      workingProgram = """temperature = 38
if temperature > 35:
    print("Warning: High temperature detected!")
    print("Stay hydrated.")
print("Weather check complete.")""",
      expectedOutput = """Warning: High temperature detected!
Stay hydrated.
Weather check complete.""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("if temperature > 35:", "38 > 35 is True, so Python enters the block."),
        PythonLineExplanation("print(\"Weather check complete.\")", "Not indented, so it always runs afterward.")
      ),
      realWorldApplications = listOf(
        "Early guard checks (`if not user_logged_in: return`)",
        "Threshold sensors and input sanity validation"
      ),
      commonErrors = listOf(
        "Writing `if x = 5:` instead of `if x == 5:` -> SyntaxError.",
        "Indenting the line *after* the `if` by mistake so it gets skipped too."
      ),
      practiceQuestions = listOf(
        "Write an `if` check that prints \"Bonus unlocked!\" when `points >= 1000`.",
        "Check if a string `word` starts with `'P'` using `if`."
      ),
      mcq = PythonLessonMcq(
        question = "What happens when the condition in a standalone `if` statement is `False`?",
        options = listOf("The program crashes", "The indented block is skipped", "Python retries the condition", "None is printed"),
        correctIndex = 1,
        explanation = "When `if` evaluates to False, Python skips the indented suite and resumes at the next outer line."
      )
    ),
    PythonLesson(
      id = "py_b_27",
      number = 27,
      level = PythonLevel.BEGINNER,
      topicName = "If-Else Statement",
      introduction = "Often you need an 'either A or B' branch—one action if a rule passes, and an alternate action if it fails.",
      definition = "An `if-else` statement ensures exactly one of two blocks runs: the `if` block when the condition is True, or the `else` block when it is False.",
      detailedExplanation = "Notice `else:` takes NO condition and must align vertically with its matching `if`. Because `else` acts as the fallback when `if` is False, either the `if` suite or the `else` suite is guaranteed to run—never both, and never neither.",
      importantPoints = listOf(
        "`else:` never takes a boolean condition (`else x < 5:` is invalid!).",
        "`else:` must align at the exact same indentation column as its matching `if`.",
        "Guarantees mutually exclusive execution of two paths."
      ),
      syntax = """if number % 2 == 0:
    print("Even")
else:
    print("Odd")""",
      exampleSummary = "Read an integer from stdin and classify it as Even or Odd.",
      workingProgram = """n = int(input("Enter a number: "))
if n % 2 == 0:
    print(f"{n} is Even")
else:
    print(f"{n} is Odd")""",
      expectedOutput = """Enter a number: 27 is Odd""",
      sampleStdin = "27",
      lineByLineExplanation = listOf(
        PythonLineExplanation("n = int(input(...))", "Reads 27 from stdin and casts to `int`."),
        PythonLineExplanation("if n % 2 == 0:", "27 % 2 is 1 (not 0), so Python jumps to `else:`."),
        PythonLineExplanation("else:", "Prints \"27 is Odd\".")
      ),
      realWorldApplications = listOf(
        "Pass/Fail grading, Login success/denied responses",
        "Choosing shipping fee vs free delivery above minimum order value"
      ),
      commonErrors = listOf(
        "Putting a condition after `else` instead of using `elif`.",
        "Misaligning `else:` by 1 space."
      ),
      practiceQuestions = listOf(
        "Check if an entered age is eligible to vote (`>= 18`) using `if-else`.",
        "Compare two numbers and print whichever is larger."
      ),
      mcq = PythonLessonMcq(
        question = "Can an `else:` header include a condition like `else x < 0:`?",
        options = listOf("Yes, optionally", "No, use `elif` for a second condition", "Only inside functions", "Only with parentheses"),
        correctIndex = 1,
        explanation = "`else:` is the catch-all branch and takes no condition. Additional conditions must use `elif`."
      )
    ),
    PythonLesson(
      id = "py_b_28",
      number = 28,
      level = PythonLevel.BEGINNER,
      topicName = "Elif Statement",
      introduction = "When picking among three or more mutually exclusive options—like A/B/C/F letter grades—`elif` keeps code flat and readable.",
      definition = "`elif` (short for 'else if') chains multiple conditions sequentially after an initial `if`, running only the first branch whose condition is True.",
      detailedExplanation = "Python checks `if` first; if False, it tests the first `elif`, then the next `elif`, until one matches or an optional `else:` runs. Once one branch matches, Python skips ALL remaining `elif` and `else` blocks automatically—even if later conditions might also be True! Therefore, order ranges carefully (e.g., check `>= 90` before `>= 75`).",
      importantPoints = listOf(
        "You can chain as many `elif` clauses as needed.",
        "Order matters: put the strictest/highest threshold first.",
        "Trailing `else:` is optional but recommended as a default fallback."
      ),
      syntax = """if score >= 90:
    grade = "A"
elif score >= 75:
    grade = "B"
else:
    grade = "C" """,
      exampleSummary = "Compute letter grade from exam marks using an `if-elif-else` ladder.",
      workingProgram = """marks = 82
if marks >= 90:
    grade = "A+"
elif marks >= 80:
    grade = "A"
elif marks >= 70:
    grade = "B"
elif marks >= 60:
    grade = "C"
else:
    grade = "Needs Improvement"
print(f"Marks: {marks} -> Grade: {grade}")""",
      expectedOutput = """Marks: 82 -> Grade: A""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("if marks >= 90:", "82 >= 90 is False -> moves to first `elif`."),
        PythonLineExplanation("elif marks >= 80:", "82 >= 80 is True -> sets grade = \"A\" and exits the entire ladder.")
      ),
      realWorldApplications = listOf(
        "Tax slabs, university grading scales, and pricing tiers",
        "Routing menu commands (1=Add, 2=View, 3=Exit)"
      ),
      commonErrors = listOf(
        "Writing `else if` (two words) instead of `elif` -> SyntaxError.",
        "Checking `>= 60` before `>= 90`, which causes score 95 to wrongly match `>= 60`."
      ),
      practiceQuestions = listOf(
        "Write an `if-elif-else` ladder classifying a number as Positive, Negative, or Zero.",
        "Classify traffic signal colors Red, Yellow, Green."
      ),
      mcq = PythonLessonMcq(
        question = "In an `if-elif-else` chain, how many branches can execute during a single run?",
        options = listOf("Zero or more", "At most one", "Always all of them", "Two"),
        correctIndex = 1,
        explanation = "At most one branch runs—the first matching `if`/`elif`, or `else` if present."
      )
    ),
    PythonLesson(
      id = "py_b_29",
      number = 29,
      level = PythonLevel.BEGINNER,
      topicName = "Nested If",
      introduction = "Sometimes checking a second condition only makes sense after an outer condition has already passed.",
      definition = "A nested `if` is an `if` (or `if-else`) statement placed inside the indented block of an outer `if` or `else` statement.",
      detailedExplanation = "Each nested level adds another 4-space indent. For instance, first check if a user entered a valid PIN; ONLY if the PIN matches should you check whether the withdrawal amount fits their balance. Keep nesting shallow (2–3 levels max) for readability; deep nesting can often be simplified with `and` or early `return` statements.",
      importantPoints = listOf(
        "Inner `if` runs only when the outer condition is True.",
        "Each nesting level adds another 4 spaces of indentation.",
        "Consider combining simple independent checks with `and` when flat is clearer."
      ),
      syntax = """if outer_cond:
    if inner_cond:
        print("Both True")""",
      exampleSummary = "Verify ATM PIN first, then check withdrawal balance using nested `if-else`.",
      workingProgram = """pin_ok = True
balance = 5000
withdraw = 2000

if pin_ok:
    if withdraw <= balance:
        balance -= withdraw
        print("Dispensed Rs.", withdraw, "| Remaining:", balance)
    else:
        print("Insufficient balance")
else:
    print("Invalid PIN")""",
      expectedOutput = """Dispensed Rs. 2000 | Remaining: 3000""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("if pin_ok:", "Outer security check passes."),
        PythonLineExplanation("    if withdraw <= balance:", "Inner balance check runs only after PIN succeeds."),
        PythonLineExplanation("        balance -= withdraw", "Deducts 2000 leaving 3000.")
      ),
      realWorldApplications = listOf(
        "Multi-step authentication (account active -> password match -> 2FA code)",
        "Nested leap-year logic (divisible by 4 -> 100 -> 400)"
      ),
      commonErrors = listOf(
        "Attaching an `else` at the wrong indentation level, accidentally pairing it with outer `if` instead of inner `if`.",
        "Creating deeply indented 'arrow code' (4+ levels deep)."
      ),
      practiceQuestions = listOf(
        "Write nested `if` to find the largest among 3 numbers `a`, `b`, `c`.",
        "Implement leap-year check using nested `if` (`% 4`, `% 100`, `% 400`)."
      ),
      mcq = PythonLessonMcq(
        question = "How does Python know which `if` an `else` belongs to in nested conditionals?",
        options = listOf("Closest curly brace", "Exact matching indentation column", "Variable name", "Comments"),
        correctIndex = 1,
        explanation = "Python matches `else` strictly to the `if` that shares the exact same indentation level."
      )
    ),
    PythonLesson(
      id = "py_b_30",
      number = 30,
      level = PythonLevel.BEGINNER,
      topicName = "Match-Case",
      introduction = "Modern Python 3.10+ brought clean switch-like structural pattern matching to handle commands and data shapes effortlessly.",
      definition = "The `match-case` statement compares a subject value against a sequence of patterns (`case`) and executes the first matching block (with `case _:` as the wildcard default).",
      detailedExplanation = "Unlike basic `switch` in C/Java, Python's `match-case` NEVER falls through between cases (no `break` needed!), supports `|` OR-patterns (`case 401 | 403:`), and can unpack tuples/lists or attach `if` guards! Use `case _:` at the bottom to handle any unmatched value.",
      importantPoints = listOf(
        "Requires Python 3.10+ (supported natively in Pbrain's Python 3.14 compiler).",
        "No fall-through: only the first matching `case` runs.",
        "`case _:` matches anything (acts like `default`).",
        "Combine values with `|`: `case \"Sat\" | \"Sun\":`."
      ),
      syntax = """match command:
    case "start":
        print("Starting")
    case _:
        print("Unknown")""",
      exampleSummary = "Handle HTTP status codes cleanly using `match-case`, OR-patterns (`|`), and default `case _`.",
      workingProgram = """for code in [200, 404, 500, 418]:
    match code:
        case 200 | 201:
            msg = "Success"
        case 404:
            msg = "Not Found"
        case 500 | 502:
            msg = "Server Error"
        case _:
            msg = f"Other Status ({code})"
    print(code, "->", msg)""",
      expectedOutput = """200 -> Success
404 -> Not Found
500 -> Server Error
418 -> Other Status (418)""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("match code:", "Evaluates `code` once against each `case` pattern top-to-bottom."),
        PythonLineExplanation("case 200 | 201:", "Matches either 200 or 201 without fall-through bugs."),
        PythonLineExplanation("case _:", "Wildcard fallback matching 418.")
      ),
      realWorldApplications = listOf(
        "Routing chatbot intents, CLI commands, and API status handlers",
        "Unpacking nested JSON event payloads concisely"
      ),
      commonErrors = listOf(
        "Putting `case _:` first instead of last—since `_` matches everything, later cases become unreachable!",
        "Writing `break` needlessly inside every `case`."
      ),
      practiceQuestions = listOf(
        "Write a `match-case` calculator handling `'+'`, `'-'`, `'*'`, `'/'`, and invalid operator `_`.",
        "Use `case \"Sat\" | \"Sun\":` to classify weekend vs weekday."
      ),
      mcq = PythonLessonMcq(
        question = "In Python's `match-case`, which pattern acts as the default catch-all branch?",
        options = listOf("default:", "else:", "case _:", "case * :"),
        correctIndex = 2,
        explanation = "`case _:` is the wildcard pattern that matches any value not matched by earlier cases."
      )
    ),
    PythonLesson(
      id = "py_b_31",
      number = 31,
      level = PythonLevel.BEGINNER,
      topicName = "Loops",
      introduction = "Computers shine at repeating tasks thousands of times without getting tired or making arithmetic slips.",
      definition = "Loops repeatedly execute a block of code either for every item in a collection (`for` loop) or as long as a condition remains True (`while` loop).",
      detailedExplanation = "Instead of writing 100 `print()` lines, a 2-line loop handles 100 or 1,000,000 items effortlessly. Python has two core loop constructs: definite iteration with `for` (best when looping over lists, ranges, strings, or files) and indefinite iteration with `while` (best when looping until a user quits or a condition changes). Both loops even support an optional `else:` block that runs when the loop finishes normally without `break`!",
      importantPoints = listOf(
        "Use `for` when iterating over a sequence or known count (`range(n)`).",
        "Use `while` when repeating until a condition turns False.",
        "Control statements: `break` exits early; `continue` skips to next turn.",
        "Never forget to update the condition inside a `while` loop to avoid infinite loops."
      ),
      syntax = """for i in range(5):
    print(i)""",
      exampleSummary = "Compare `for` and `while` loops computing the sum of numbers 1 through 5.",
      workingProgram = """for_sum = 0
for n in range(1, 6):
    for_sum += n

while_sum = 0
k = 1
while k <= 5:
    while_sum += k
    k += 1

print("Sum with for:", for_sum)
print("Sum with while:", while_sum)""",
      expectedOutput = """Sum with for: 15
Sum with while: 15""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("for n in range(1, 6):", "Iterates n through 1, 2, 3, 4, 5 (6 is excluded)."),
        PythonLineExplanation("while k <= 5:", "Keeps running while `k` is at most 5, incrementing `k += 1` each round.")
      ),
      realWorldApplications = listOf(
        "Processing every row in a dataset or line in a log file",
        "Retrying failed network requests or prompting users until valid input arrives"
      ),
      commonErrors = listOf(
        "Off-by-one confusion with `range(1, 5)` stopping at 4 instead of 5.",
        "Creating an accidental infinite `while` loop."
      ),
      practiceQuestions = listOf(
        "Print squares of numbers from 1 to 10 using a `for` loop.",
        "Count down from 5 to 1 using a `while` loop."
      ),
      mcq = PythonLessonMcq(
        question = "Which loop is preferred in Python when iterating through every element of a list?",
        options = listOf("do-while loop", "for loop", "switch loop", "goto"),
        correctIndex = 1,
        explanation = "Python's `for` loop iterates directly over items of lists, strings, tuples, dicts, and `range()` cleanly."
      )
    ),
    PythonLesson(
      id = "py_b_32",
      number = 32,
      level = PythonLevel.BEGINNER,
      topicName = "For Loop",
      introduction = "Python's `for` loop iterates directly over items—no messy `i = 0; i < len; i++` indexing needed.",
      definition = "A `for` loop iterates sequentially over every element in an iterable (`range`, `list`, `str`, `tuple`, `dict`, `set`) and runs its indented body once per item.",
      detailedExplanation = "`range(start, stop, step)` generates integer sequences on the fly (`range(5)` gives `0..4`, `range(2, 11, 2)` gives even numbers `2, 4, 6, 8, 10`). Need both index and item? Use `enumerate(items)`. Need two lists in lockstep? Use `zip(list_a, list_b)`!",
      importantPoints = listOf(
        "`range(n)` generates `0, 1, ..., n-1`.",
        "`range(start, stop, step)` supports negative steps like `range(5, 0, -1)`.",
        "`enumerate(seq, start=1)` yields `(index, value)` pairs cleanly.",
        "`for ch in \"Python\":` iterates character by character."
      ),
      syntax = """for idx, item in enumerate(fruits, start=1):
    print(idx, item)""",
      exampleSummary = "Use `range()`, `enumerate()`, and string iteration in `for` loops.",
      workingProgram = """for i in range(1, 6):
    print(f"5 x {i} = {5 * i}")

langs = ["C", "C++", "Python"]
for idx, lang in enumerate(langs, start=1):
    print(f"{idx}. {lang}")""",
      expectedOutput = """5 x 1 = 5
5 x 2 = 10
5 x 3 = 15
5 x 4 = 20
5 x 5 = 25
1. C
2. C++
3. Python""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("range(1, 6)", "Generates integers 1, 2, 3, 4, 5."),
        PythonLineExplanation("enumerate(langs, start=1)", "Pairs each language with 1-based numbering `(1, 'C')`, etc.")
      ),
      realWorldApplications = listOf(
        "Generating multiplication tables, invoices, and numbered UI lists",
        "Iterating over API response JSON arrays"
      ),
      commonErrors = listOf(
        "Modifying a list (adding/removing items) while looping directly over the same list—iterate over a copy `items[:]` instead.",
        "Expecting `range(1, 10)` to include `10`—stop value is always exclusive."
      ),
      practiceQuestions = listOf(
        "Print all even numbers from 2 to 20 using `range(2, 21, 2)`.",
        "Iterate over two parallel lists `names` and `scores` using `zip()`."
      ),
      mcq = PythonLessonMcq(
        question = "What numbers does `list(range(2, 10, 3))` produce?",
        options = listOf("[2, 5, 8]", "[2, 5, 8, 10]", "[3, 6, 9]", "[2, 4, 6, 8]"),
        correctIndex = 0,
        explanation = "Starting at 2 and stepping by 3 stays below 10: `2, 5, 8` (next would be 11 >= 10)."
      )
    ),
    PythonLesson(
      id = "py_b_33",
      number = 33,
      level = PythonLevel.BEGINNER,
      topicName = "While Loop",
      introduction = "When you don't know upfront how many repetitions are needed—like dividing a number until it hits 0—`while` is your tool.",
      definition = "A `while` loop repeatedly executes its indented body as long as its test condition evaluates to `True`.",
      detailedExplanation = "Before every single iteration, Python checks the `while condition:`. If True, the body runs and Python loops back to re-check the condition. As soon as the condition becomes False (or `break` executes), the loop exits. A classic use case is digit extraction: `while n > 0: ... n //= 10`.",
      importantPoints = listOf(
        "Always ensure variables inside the condition progress toward terminating.",
        "Can pair with `else:` (runs only if loop finished without hitting `break`).",
        "Python does NOT have a `do-while` keyword—use `while True:` + `if done: break` instead."
      ),
      syntax = """while n > 0:
    digit = n % 10
    n //= 10""",
      exampleSummary = "Reverse the digits of an integer cleanly using a `while` loop.",
      workingProgram = """n = 1234
rev = 0
temp = n
while temp > 0:
    digit = temp % 10
    rev = rev * 10 + digit
    temp //= 10
print(f"Original: {n}, Reversed: {rev}")""",
      expectedOutput = """Original: 1234, Reversed: 4321""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("while temp > 0:", "Runs as long as digits remain in `temp`."),
        PythonLineExplanation("digit = temp % 10", "Grabs the rightmost digit (4, then 3, 2, 1)."),
        PythonLineExplanation("temp //= 10", "Removes the processed last digit so the loop eventually stops.")
      ),
      realWorldApplications = listOf(
        "Interactive game loops and menu prompts until the user picks Quit",
        "Two-pointer algorithms (`while left < right:`) and binary search"
      ),
      commonErrors = listOf(
        "Forgetting `temp //= 10` or `i += 1`, freezing the program in an infinite loop.",
        "Checking equality `while x != 10:` when `x` increments by 2 and skips 10."
      ),
      practiceQuestions = listOf(
        "Count how many digits are in integer `987654` using a `while` loop.",
        "Write a binary search loop using `while low <= high:`."
      ),
      mcq = PythonLessonMcq(
        question = "When does a `while` loop stop executing on its own?",
        options = listOf("After 10 iterations", "When its condition evaluates to False", "Only at `return`", "After 1 second"),
        correctIndex = 1,
        explanation = "A `while` loop keeps repeating until its condition evaluates to `False` (or `break`/`return` exits it)."
      )
    ),
    PythonLesson(
      id = "py_b_34",
      number = 34,
      level = PythonLevel.BEGINNER,
      topicName = "Break",
      introduction = "If you find the key you were searching for on item #3 out of 10,000, why keep searching?",
      definition = "The `break` statement immediately terminates the innermost `for` or `while` loop and transfers control to the first statement after the loop.",
      detailedExplanation = "Using `break` saves time in linear search, exits `while True:` input menus when the user chooses quit, and stops early as soon as a rule fails (for example checking whether a number has a divisor when testing primality). When combined with `for...else:`, `else:` is skipped whenever `break` runs!",
      importantPoints = listOf(
        "`break` exits ONLY the innermost enclosing loop if loops are nested.",
        "Stops unnecessary extra iterations once a target is found.",
        "Skips the loop's `else:` clause if `break` triggers."
      ),
      syntax = """for item in items:
    if item == target:
        break""",
      exampleSummary = "Search for a target number in a list and demonstrate `for ... break ... else`.",
      workingProgram = """nums = [12, 25, 37, 44, 59]
target = 37

for idx, val in enumerate(nums):
    if val == target:
        print(f"Found {target} at index {idx} — stopping early!")
        break
else:
    print("Target not found")""",
      expectedOutput = """Found 37 at index 2 — stopping early!""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("if val == target:", "Triggers on index 2 (`37`)."),
        PythonLineExplanation("break", "Exits loop immediately without inspecting 44 or 59."),
        PythonLineExplanation("else:", "Skipped because `break` terminated the search early.")
      ),
      realWorldApplications = listOf(
        "Short-circuiting search and prime validation loops",
        "Exiting menu-driven CLI programs cleanly on 'exit' command"
      ),
      commonErrors = listOf(
        "Putting `break` outside a loop triggers `SyntaxError: 'break' outside loop`.",
        "Expecting `break` inside an inner loop to exit an outer loop too."
      ),
      practiceQuestions = listOf(
        "Test primality of `n = 29` using `for d in range(2, n):` with `break` and `else:`.",
        "Loop over `[3, 7, -2, 9]` and stop immediately before printing negative numbers."
      ),
      mcq = PythonLessonMcq(
        question = "What happens to a loop's `else:` block when `break` executes inside the loop?",
        options = listOf("It runs once before exiting", "It is skipped", "It repeats the loop", "SyntaxError"),
        correctIndex = 1,
        explanation = "A loop's `else:` block runs ONLY when the loop finishes naturally without executing `break`."
      )
    ),
    PythonLesson(
      id = "py_b_35",
      number = 35,
      level = PythonLevel.BEGINNER,
      topicName = "Continue",
      introduction = "Sometimes you don't want to exit a loop—you just want to skip the current item and move straight to the next one.",
      definition = "The `continue` statement skips the remaining statements in the current loop iteration and jumps back to the loop header for the next iteration.",
      detailedExplanation = "Think of `continue` as 'skip this turn'. In a `for` loop, Python advances immediately to the next element. In a `while` loop, be sure any counter update happens BEFORE `continue`, otherwise the condition never changes and creates an infinite loop!",
      importantPoints = listOf(
        "Skips only the rest of the current iteration, keeping the loop alive.",
        "Great for filtering out invalid, empty, or negative records at the top of a loop body.",
        "In `while` loops, increment your loop counter BEFORE calling `continue`."
      ),
      syntax = """for n in nums:
    if n < 0:
        continue
    process(n)""",
      exampleSummary = "Skip comments and blank lines while processing log entries using `continue`.",
      workingProgram = """for n in range(1, 11):
    if n % 3 == 0:
        continue
    print(n, end=" ")
print()""",
      expectedOutput = """1 2 4 5 7 8 10 """,
      lineByLineExplanation = listOf(
        PythonLineExplanation("for n in range(1, 11):", "Loops from 1 to 10."),
        PythonLineExplanation("if n % 3 == 0: continue", "Skips printing 3, 6, and 9."),
        PythonLineExplanation("print(n, end=\" \")", "Runs only for numbers not divisible by 3.")
      ),
      realWorldApplications = listOf(
        "Ignoring `#` comment lines or empty rows when parsing CSV files",
        "Skipping inactive users while sending batch reminders"
      ),
      commonErrors = listOf(
        "Putting `i += 1` AFTER `continue` in a `while` loop, causing an infinite freeze.",
        "Confusing `continue` (skip one step) with `break` (stop entire loop)."
      ),
      practiceQuestions = listOf(
        "Print only consonants in `\"programming\"` using `continue` when encountering vowels.",
        "Sum positive numbers in `[4, -1, 7, -5, 2]` using `continue`."
      ),
      mcq = PythonLessonMcq(
        question = "Which statement skips ONLY the current iteration and continues with the next loop cycle?",
        options = listOf("break", "continue", "pass", "return"),
        correctIndex = 1,
        explanation = "`continue` jumps straight to the next iteration of the enclosing loop."
      )
    ),
    PythonLesson(
      id = "py_b_36",
      number = 36,
      level = PythonLevel.BEGINNER,
      topicName = "Pass Statement",
      introduction = "Python requires every `if`, `for`, `def`, or `class` header to have an indented body—what if you haven't written it yet?",
      definition = "The `pass` statement is a null no-operation placeholder that satisfies Python's indentation syntax without executing anything.",
      detailedExplanation = "When outlining code structure (stubbing out future functions, empty custom exception classes, or intentionally ignoring one branch of an `if-elif` tree), leaving the body blank triggers `IndentationError`. Writing `pass` keeps your program syntactically valid and runnable while doing literally zero work. Unlike a comment `# todo`, `pass` counts as a real statement!",
      importantPoints = listOf(
        "`pass` does nothing at runtime—zero side effects.",
        "Unlike `continue`, `pass` inside a loop does NOT skip remaining lines in the block.",
        "Commonly used in empty `class MyError(Exception): pass` definitions and stub functions."
      ),
      syntax = """def future_feature():
    pass""",
      exampleSummary = "Use `pass` inside a stub function, an empty custom class, and an `if` branch.",
      workingProgram = """class ComingSoonError(Exception):
    pass

def pending_analytics():
    pass  # To be implemented next sprint

for ch in "AB":
    if ch == "A":
        pass
    print("Processed:", ch)""",
      expectedOutput = """Processed: A
Processed: B""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("class ComingSoonError(Exception): pass", "Valid minimal custom exception class."),
        PythonLineExplanation("if ch == \"A\": pass", "Does nothing and falls through to `print(\"Processed:\", ch)`—so BOTH A and B print!")
      ),
      realWorldApplications = listOf(
        "Defining custom domain exception classes cleanly in 2 lines",
        "Sketching API method signatures before implementing logic"
      ),
      commonErrors = listOf(
        "Expecting `pass` to act like `continue`—lines after `pass` inside the loop STILL execute!",
        "Leaving only a `# TODO` comment under `def f():` without `pass` causes IndentationError."
      ),
      practiceQuestions = listOf(
        "Write an empty function `todo()` using `pass` and verify calling it returns `None`.",
        "Compare output when replacing `pass` with `continue` inside a loop."
      ),
      mcq = PythonLessonMcq(
        question = "Which Python statement acts as an empty syntactic placeholder that performs no action?",
        options = listOf("skip", "pass", "null", "void"),
        correctIndex = 1,
        explanation = "`pass` is Python's do-nothing placeholder statement used where syntax requires a block."
      )
    )
  )
}
