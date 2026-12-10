package com.example.data

import com.example.model.PythonLesson
import com.example.model.PythonLessonMcq
import com.example.model.PythonLevel
import com.example.model.PythonLineExplanation

object PythonLessonsIntermediatePart1 {
  val lessons: List<PythonLesson> = listOf(
    PythonLesson(
      id = "py_i_01",
      number = 1,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Strings",
      introduction = "Strings represent text and are one of Python's richest immutable sequence types.",
      definition = "A Python `str` is an immutable sequence of Unicode characters enclosed in single, double, or triple quotes, supporting indexing, negative indexing, and slicing.",
      detailedExplanation = "Because strings are zero-indexed sequences, `s[0]` grabs the first character and `s[-1]` grabs the last! Slicing `s[start:stop:step]` extracts substrings cleanly (`s[::-1]` reverses a string in one expression). Since strings are immutable, attempting `s[0] = 'X'` raises a `TypeError`; instead you create a new string.",
      importantPoints = listOf(
        "Immutable: methods return new strings without modifying the original.",
        "Negative indices count backwards from `-1` (last character).",
        "Slicing syntax: `text[start:stop:step]` (`stop` is exclusive).",
        "Supports `+` concatenation and `*` repetition (`\"Ha\" * 3 -> \"HaHaHa\"`)."
      ),
      syntax = """text = "Pbrain"
first = text[0]     # 'P'
last = text[-1]     # 'n'
rev = text[::-1]    # 'niarbP'""",
      exampleSummary = "Demonstrate string indexing, slicing, reversing, and repetition.",
      workingProgram = """word = "Programming"
print("First char:", word[0])
print("Last char:", word[-1])
print("Slice [0:7]:", word[0:7])
print("Reversed:", word[::-1])
print("Length:", len(word))""",
      expectedOutput = """First char: P
Last char: g
Slice [0:7]: Program
Reversed: gnimmargorP
Length: 11""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("word[0]", "Fetches character at index 0 ('P')."),
        PythonLineExplanation("word[-1]", "Fetches last character ('g')."),
        PythonLineExplanation("word[0:7]", "Extracts characters from index 0 up to 6."),
        PythonLineExplanation("word[::-1]", "Steps backward by -1 to produce reversed string.")
      ),
      realWorldApplications = listOf(
        "Checking palindromes, extracting file extensions, and parsing log lines",
        "Formatting multi-line SQL queries or email templates using triple quotes"
      ),
      commonErrors = listOf(
        "Trying to mutate a character (`word[0] = 'p'`) raises `TypeError`.",
        "Accessing `word[len(word)]` raises `IndexError`."
      ),
      practiceQuestions = listOf(
        "Check if `s = \"racecar\"` is a palindrome using slicing `s == s[::-1]`.",
        "Extract every second character from `\"Python\"` using `text[::2]`."
      ),
      mcq = PythonLessonMcq(
        question = "What does `\"Pbrain\"[-2]` return?",
        options = listOf("n", "i", "r", "IndexError"),
        correctIndex = 1,
        explanation = "Index `-1` is `'n'` and index `-2` is the second-to-last character `'i'`."
      )
    ),
    PythonLesson(
      id = "py_i_02",
      number = 2,
      level = PythonLevel.INTERMEDIATE,
      topicName = "String Methods",
      introduction = "Cleaning messy user input, splitting CSV rows, and searching words is effortless with built-in string methods.",
      definition = "String methods are built-in operations attached to `str` objects—like `.strip()`, `.lower()`, `.upper()`, `.replace()`, `.split()`, and `.join()`—that return transformed strings or lists.",
      detailedExplanation = "Always remember string methods never mutate the original string in place—they return a new value. Use `.strip()` to remove stray leading/trailing whitespace, `.split(\",\")` to break text into a list of parts, and `\", \".join(words)` to stitch a list of strings back together quickly.",
      importantPoints = listOf(
        "`.strip()` / `.lstrip()` / `.rstrip()` clean extra spaces or newlines.",
        "`.lower()` / `.upper()` / `.title()` standardize casing for comparisons.",
        "`.split(sep)` splits into a `list`; `sep.join(list)` joins back into a `str`.",
        "`.find()` returns `-1` if missing; `.startswith()` / `.endswith()` check prefixes/suffixes."
      ),
      syntax = """clean = raw.strip().lower()
parts = "a,b,c".split(",")
joined = "-".join(parts)""",
      exampleSummary = "Normalize messy input text, split into words, and rebuild formatted text.",
      workingProgram = """raw = "   Hello Python Learners!   "
clean = raw.strip()
print("Stripped:", clean)
print("Upper:", clean.upper())
print("Replaced:", clean.replace("Learners", "Devs"))
words = clean.split()
print("Words list:", words)
print("Joined with '-':", "-".join(words))""",
      expectedOutput = """Stripped: Hello Python Learners!
Upper: HELLO PYTHON LEARNERS!
Replaced: Hello Python Devs!
Words list: ['Hello', 'Python', 'Learners!']
Joined with '-': Hello-Python-Learners!""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("raw.strip()", "Removes leading and trailing spaces."),
        PythonLineExplanation("clean.replace(\"Learners\", \"Devs\")", "Creates a new string substituting \"Devs\"."),
        PythonLineExplanation("clean.split()", "Splits on whitespace into a list of words.")
      ),
      realWorldApplications = listOf(
        "Normalizing email addresses (`.strip().lower()`) before login lookup",
        "Parsing TSV/CSV lines and generating slug URLs"
      ),
      commonErrors = listOf(
        "Calling `s.upper()` without saving its return value (`s = s.upper()`).",
        "Passing non-string integers inside `\", \".join([1, 2])` without converting to `str` first."
      ),
      practiceQuestions = listOf(
        "Count occurrences of word `'python'` case-insensitively in a paragraph.",
        "Reverse word order in `\"Learn Python in Pbrain\"` using `.split()` and `.join()`."
      ),
      mcq = PythonLessonMcq(
        question = "Which expression converts `['P', 'y', 't', 'h', 'o', 'n']` into `\"Python\"`?",
        options = listOf("split()", "\"\".join(letters)", "letters.concat()", "merge(letters)"),
        correctIndex = 1,
        explanation = "`\"\".join(letters)` concatenates all string items using an empty separator."
      )
    ),
    PythonLesson(
      id = "py_i_03",
      number = 3,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Lists",
      introduction = "Lists are Python's workhorse ordered collection for storing groceries, student scores, or API rows.",
      definition = "A Python `list` is an ordered, mutable, heterogeneous collection enclosed in square brackets `[...]` that allows duplicate items and dynamic resizing.",
      detailedExplanation = "Unlike fixed-size arrays in C, Python lists grow and shrink automatically. You can read items by index (`nums[0]`), update them in place (`nums[1] = 99`), slice sublists (`nums[1:4]`), and nest lists inside lists to form 2D grids/matrices. Watch out for shallow aliasing: `b = a` shares the SAME list, whereas `b = a.copy()` makes an independent copy.",
      importantPoints = listOf(
        "Ordered and zero-indexed: `items[0]` first, `items[-1]` last.",
        "Mutable: elements can be reassigned, inserted, or deleted after creation.",
        "Copy safely with `items.copy()` or `items[:]` rather than `b = items`.",
        "Supports `len(lst)`, `min(lst)`, `max(lst)`, `sum(lst)`."
      ),
      syntax = """scores = [85, 92, 78, 95]
scores[2] = 88
print(scores[1:3])""",
      exampleSummary = "Create, modify, slice, copy, and aggregate elements inside a list.",
      workingProgram = """scores = [80, 90, 75, 95]
scores[2] = 85
copy_scores = scores.copy()
copy_scores[0] = 99

print("Original:", scores)
print("Modified Copy:", copy_scores)
print("Sum:", sum(scores), "| Max:", max(scores))""",
      expectedOutput = """Original: [80, 90, 85, 95]
Modified Copy: [99, 90, 85, 95]
Sum: 350 | Max: 95""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("scores[2] = 85", "Mutates index 2 directly in memory."),
        PythonLineExplanation("copy_scores = scores.copy()", "Creates an independent shallow copy so `scores` stays untouched.")
      ),
      realWorldApplications = listOf(
        "Storing shopping cart items, leaderboards, and chat messages",
        "Implementing stacks (`append` / `pop`) and 2D game grids"
      ),
      commonErrors = listOf(
        "Writing `b = a` expecting a separate copy—changing `b` also mutates `a`!",
        "Indexing past `len(a) - 1` raises `IndexError`."
      ),
      practiceQuestions = listOf(
        "Create a list of 5 numbers and print the average `sum(nums) / len(nums)`.",
        "Slice out the middle 3 items of a 5-element list."
      ),
      mcq = PythonLessonMcq(
        question = "If `a = [1, 2]; b = a; b.append(3)`, what is `a` afterward?",
        options = listOf("[1, 2]", "[1, 2, 3]", "[3]", "Error"),
        correctIndex = 1,
        explanation = "`b = a` creates another reference to the same list object, so mutating `b` mutates `a` too."
      )
    ),
    PythonLesson(
      id = "py_i_04",
      number = 4,
      level = PythonLevel.INTERMEDIATE,
      topicName = "List Methods",
      introduction = "Python lists include built-in methods to append, insert, remove, reverse, and sort items cleanly.",
      definition = "List methods mutate lists in place (`.append()`, `.extend()`, `.insert()`, `.remove()`, `.pop()`, `.sort()`, `.reverse()`) or inspect them (`.count()`, `.index()`).",
      detailedExplanation = "Notice a crucial Python pattern: mutating list methods like `.append(x)` and `.sort()` modify the list IN PLACE and return `None`! If you want a sorted *new* list while keeping the original intact, call the built-in `sorted(lst)`. Use `.append(x)` to add one item to the end (fast O(1)), and `.extend(other_list)` to merge multiple items.",
      importantPoints = listOf(
        "`.append(x)` adds 1 element at end; `.extend(iterable)` appends all elements.",
        "`.insert(idx, x)` inserts at any index; `.pop(idx)` removes and returns item.",
        "`.remove(val)` deletes first occurrence of `val` (raises ValueError if missing).",
        "`.sort()` sorts in place and returns `None`; `sorted()` returns a new sorted list."
      ),
      syntax = """nums = [3, 1, 4]
nums.append(2)
nums.sort()""",
      exampleSummary = "Apply append, insert, pop, remove, and sort on a task list.",
      workingProgram = """nums = [40, 10, 30]
nums.append(20)
nums.insert(1, 50)
print("After append & insert:", nums)

removed = nums.pop()
print("Popped last:", removed, "| Now:", nums)

nums.sort()
print("Sorted:", nums)
print("Count of 10:", nums.count(10))""",
      expectedOutput = """After append & insert: [40, 50, 10, 30, 20]
Popped last: 20 | Now: [40, 50, 10, 30]
Sorted: [10, 30, 40, 50]
Count of 10: 1""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("nums.insert(1, 50)", "Shifts elements right and places 50 at index 1."),
        PythonLineExplanation("nums.pop()", "Removes and returns the last element (20)."),
        PythonLineExplanation("nums.sort()", "Sorts `nums` in ascending order in place.")
      ),
      realWorldApplications = listOf(
        "Using `.append()` and `.pop()` as a LIFO undo stack",
        "Ranking scores using `.sort(reverse=True)`"
      ),
      commonErrors = listOf(
        "Writing `x = nums.sort()`—`x` becomes `None`! Just call `nums.sort()` or `x = sorted(nums)`.",
        "Confusing `nums.append([5, 6])` (adds a nested list) with `nums.extend([5, 6])`."
      ),
      practiceQuestions = listOf(
        "Sort `[\"banana\", \"apple\", \"cherry\"]` in reverse order without altering the original list.",
        "Remove duplicates manually or sort numbers with `sort(reverse=True)`."
      ),
      mcq = PythonLessonMcq(
        question = "What does `res = [3, 1, 2].sort()` store in `res`?",
        options = listOf("[1, 2, 3]", "[3, 1, 2]", "None", "3"),
        correctIndex = 2,
        explanation = "`.sort()` mutates the list in place and returns `None`. Use `sorted([3, 1, 2])` to get a returned sorted list."
      )
    ),
    PythonLesson(
      id = "py_i_05",
      number = 5,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Tuples",
      introduction = "When a group of values—like RGB colors or GPS `(lat, lon)` coordinates—should never change accidentally, use a tuple.",
      definition = "A `tuple` is an ordered, immutable sequence enclosed in parentheses `(...)` (or created by commas) that supports indexing, slicing, and unpacking.",
      detailedExplanation = "Because tuples cannot be modified after creation, they consume slightly less memory than lists, guard against accidental edits, and can serve as keys inside dictionaries or elements inside sets! Always remember a 1-item tuple MUST have a trailing comma: `(42,)` (without the comma, `(42)` is just the integer `42`). Tuple unpacking (`lat, lon = point`) makes multi-value returns clean.",
      importantPoints = listOf(
        "Immutable: no `.append()`, `.pop()`, or item assignment.",
        "Single-element tuple syntax: `single = (10,)`.",
        "Packing & unpacking: `x, y, z = (10, 20, 30)`.",
        "Functions returning `return a, b` actually return a tuple `(a, b)`."
      ),
      syntax = """coords = (28.61, 77.20)
lat, lon = coords""",
      exampleSummary = "Create tuples, verify single-item comma rule, and unpack multiple return values.",
      workingProgram = """point = (10, 20)
x, y = point
print("Unpacked:", x, y)

single_ok = (42,)
not_tuple = (42)
print("type((42,)):", type(single_ok).__name__, "| type((42)):", type(not_tuple).__name__)

def min_max(nums):
    return min(nums), max(nums)

lo, hi = min_max([5, 1, 9, 3])
print(f"Min={lo}, Max={hi}")""",
      expectedOutput = """Unpacked: 10 20
type((42,)): tuple | type((42)): int
Min=1, Max=9""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("x, y = point", "Unpacks both tuple elements into separate variables."),
        PythonLineExplanation("single_ok = (42,)", "Trailing comma tells Python to build a 1-tuple."),
        PythonLineExplanation("return min(nums), max(nums)", "Packs and returns two values as a tuple.")
      ),
      realWorldApplications = listOf(
        "Returning multiple results from functions (`status, data`)",
        "Using `(row, col)` grid coordinates as keys in a dictionary"
      ),
      commonErrors = listOf(
        "Omitting the trailing comma in single-item tuples `(5,)`.",
        "Trying to modify a tuple (`t[0] = 9`) raises `TypeError`."
      ),
      practiceQuestions = listOf(
        "Store `(row, col)` positions inside a `dict` mapping grid cells to tile names.",
        "Unpack `(1, 2, 3, 4, 5)` using starred unpacking `first, *middle, last = ...`."
      ),
      mcq = PythonLessonMcq(
        question = "How do you create a tuple containing a single integer `99`?",
        options = listOf("(99)", "[99]", "(99,)", "{99}"),
        correctIndex = 2,
        explanation = "Without a trailing comma, `(99)` evaluates to the integer `99`. Adding `,` creates `(99,)`."
      )
    ),
    PythonLesson(
      id = "py_i_06",
      number = 6,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Sets",
      introduction = "Need to strip duplicates instantly or find common tags between two users? Sets solve that mathematically in O(1) lookup time.",
      definition = "A `set` is an unordered, mutable collection of unique, hashable items enclosed in `{...}` (or created with `set()`), supporting union, intersection, and difference.",
      detailedExplanation = "Sets store only one copy of each item—inserting duplicates has no effect. Powered by hash tables under the hood, checking `item in my_set` takes constant O(1) time regardless of whether the set has 10 or 1,000,000 items. Beware: `{}` creates an empty `dict`, so always write `set()` for an empty set!",
      importantPoints = listOf(
        "Automatically removes duplicate values (`set([1, 1, 2]) -> {1, 2}`).",
        "Unordered: indexing like `s[0]` is NOT supported.",
        "Union (`a | b`), Intersection (`a & b`), Difference (`a - b`), Symmetric Diff (`a ^ b`).",
        "Elements must be hashable/immutable (ints, strs, tuples—NOT lists)."
      ),
      syntax = """a = {1, 2, 3}
b = {2, 3, 4}
print(a | b, a & b, a - b)""",
      exampleSummary = "Deduplicate a list and perform union, intersection, and difference between skill sets.",
      workingProgram = """raw_tags = ["python", "ai", "python", "ml", "ai"]
unique_tags = set(raw_tags)
print("Unique tags count:", len(unique_tags))

alice = {"Python", "SQL", "Git"}
bob = {"Python", "Docker", "SQL"}
print("Common skills (a & b):", sorted(alice & bob))
print("All skills (a | b):", sorted(alice | bob))
print("Only Alice (a - b):", sorted(alice - bob))""",
      expectedOutput = """Unique tags count: 3
Common skills (a & b): ['Python', 'SQL']
All skills (a | b): ['Docker', 'Git', 'Python', 'SQL']
Only Alice (a - b): ['Git']""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("set(raw_tags)", "Drops duplicate strings automatically."),
        PythonLineExplanation("alice & bob", "Finds skills present in BOTH sets."),
        PythonLineExplanation("alice - bob", "Finds skills in Alice's set that Bob lacks.")
      ),
      realWorldApplications = listOf(
        "Removing duplicate emails or IP addresses from logs",
        "Finding mutual friends or common course prerequisites"
      ),
      commonErrors = listOf(
        "Trying to create an empty set with `{}` (that makes a `dict`!).",
        "Trying to index a set (`unique_tags[0]`) raises `TypeError`."
      ),
      practiceQuestions = listOf(
        "Find elements appearing in two lists using `set(a) & set(b)`.",
        "Check if all letters in `'quick'` are unique using `len(word) == len(set(word))`."
      ),
      mcq = PythonLessonMcq(
        question = "Which operator computes the intersection (common elements) of two sets `A` and `B`?",
        options = listOf("A + B", "A | B", "A & B", "A - B"),
        correctIndex = 2,
        explanation = "`A & B` returns elements present in both `A` and `B` (`|` is union, `-` is difference)."
      )
    ),
    PythonLesson(
      id = "py_i_07",
      number = 7,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Dictionaries",
      introduction = "When you want to look up a phone number by name or a student's marks by roll number instantly, dictionaries are indispensable.",
      definition = "A `dict` is a mutable key-value mapping enclosed in `{key: value}`, where every unique hashable key maps directly to its associated value in O(1) average lookup time.",
      detailedExplanation = "As of Python 3.7+, dictionaries preserve insertion order while still giving blazing-fast hash lookup. Keys must be unique and immutable (`str`, `int`, `tuple`), whereas values can be anything (numbers, strings, lists, even nested dicts!). Reading a missing key via `d[key]` raises `KeyError`, while `d.get(key, default)` safely returns `default` instead.",
      importantPoints = listOf(
        "Create with `{\"name\": \"Asha\", \"age\": 20}` or `dict(name=\"Asha\", age=20)`.",
        "Assigning a new key adds it; assigning an existing key overwrites its value.",
        "Use `.get(k, default)` to avoid `KeyError` crashes.",
        "Loop keys & values together cleanly via `for k, v in d.items():`."
      ),
      syntax = """student = {"name": "Zoya", "score": 94}
student["grade"] = "A"
print(student.get("city", "Unknown"))""",
      exampleSummary = "Create, read safely with `.get()`, update, and iterate a student profile dictionary.",
      workingProgram = """student = {"name": "Zoya", "branch": "CSE", "cgpa": 9.1}
student["cgpa"] = 9.3
student["city"] = "Pune"

print("Name:", student["name"])
print("Hostel (safe get):", student.get("hostel", "Day Scholar"))
for k, v in student.items():
    print(f"  {k}: {v}")""",
      expectedOutput = """Name: Zoya
Hostel (safe get): Day Scholar
  name: Zoya
  branch: CSE
  cgpa: 9.3
  city: Pune""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("student[\"cgpa\"] = 9.3", "Updates an existing key's value."),
        PythonLineExplanation("student.get(\"hostel\", \"Day Scholar\")", "Safely returns fallback without raising `KeyError`."),
        PythonLineExplanation("for k, v in student.items():", "Iterates over every `(key, value)` pair in insertion order.")
      ),
      realWorldApplications = listOf(
        "Counting word or character frequencies (`freq[ch] = freq.get(ch, 0) + 1`)",
        "Parsing JSON objects from REST APIs directly into Python dicts"
      ),
      commonErrors = listOf(
        "Using `d[\"missing\"]` without checking existence first -> `KeyError`.",
        "Using a mutable `list` as a dictionary key raises `TypeError: unhashable type: 'list'`."
      ),
      practiceQuestions = listOf(
        "Count frequency of each character in `\"banana\"` using a dict and `.get()`.",
        "Build a phonebook dictionary with 3 contacts and delete one using `pop()`."
      ),
      mcq = PythonLessonMcq(
        question = "Which method safely looks up a dictionary key and returns a fallback value if the key is missing?",
        options = listOf("d.find(k, default)", "d.get(k, default)", "d.fetch(k, default)", "d[k]"),
        correctIndex = 1,
        explanation = "`d.get(key, default)` avoids `KeyError` and returns `default` (or `None`) when absent."
      )
    ),
    PythonLesson(
      id = "py_i_08",
      number = 8,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Dictionary Methods",
      introduction = "Dictionary methods let you inspect keys, safely initialize missing counters, merge configs, and pop entries cleanly.",
      definition = "Essential `dict` methods include `.keys()`, `.values()`, `.items()`, `.get()`, `.update()`, `.setdefault()`, `.pop()`, and Python 3.9+'s `|` merge operator.",
      detailedExplanation = "Views returned by `.keys()`, `.values()`, and `.items()` dynamically reflect dictionary changes. Use `.update(other_dict)` (or `d1 | d2`) to merge two dictionaries where later keys overwrite earlier ones. `.setdefault(key, [])` initializes a key once if absent and returns its value—super handy for grouping items!",
      importantPoints = listOf(
        "`.pop(key, default)` removes a key and returns its value.",
        "`.setdefault(key, default)` sets `d[key] = default` only if `key` is missing.",
        "`.update(other)` merges key-values into `d` in place; `d1 | d2` creates a new merged dict.",
        "`.clear()` empties the dictionary."
      ),
      syntax = """merged = defaults | overrides
val = counts.setdefault("apples", 0)""",
      exampleSummary = "Demonstrate `.keys()`, `.values()`, `.pop()`, `.setdefault()`, and `|` dict merging.",
      workingProgram = """defaults = {"theme": "light", "font": 14}
user_prefs = {"theme": "dark", "autosave": True}
config = defaults | user_prefs
print("Merged config:", config)

groups = {}
for name in ["Asha", "Amit", "Bina"]:
    groups.setdefault(name[0], []).append(name)
print("Grouped by first letter:", groups)
print("Removed font:", config.pop("font"))""",
      expectedOutput = """Merged config: {'theme': 'dark', 'font': 14, 'autosave': True}
Grouped by first letter: {'A': ['Asha', 'Amit'], 'B': ['Bina']}
Removed font: 14""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("defaults | user_prefs", "Merges both dicts; `user_prefs` wins on duplicate key `'theme'`."),
        PythonLineExplanation("groups.setdefault(name[0], []).append(name)", "Creates empty list on first encounter of a letter, then appends."),
        PythonLineExplanation("config.pop(\"font\")", "Removes key `'font'` and returns `14`.")
      ),
      realWorldApplications = listOf(
        "Merging default app settings with user-customized settings",
        "Grouping database records by category or first letter"
      ),
      commonErrors = listOf(
        "Calling `d.pop(\"missing\")` without a second fallback argument raises `KeyError`.",
        "Editing dictionary keys while iterating `for k in d:` raises `RuntimeError`."
      ),
      practiceQuestions = listOf(
        "Group `[1, 2, 3, 4, 5]` into `{\"even\": [...], \"odd\": [...]}` using `.setdefault()`.",
        "Merge two price dictionaries using `|` and print `.values()` sum."
      ),
      mcq = PythonLessonMcq(
        question = "What does `d.setdefault('x', 10)` do if `'x'` is ALREADY present in `d` with value `25`?",
        options = listOf("Overwrites 'x' with 10", "Raises KeyError", "Leaves 'x' as 25 and returns 25", "Deletes 'x'"),
        correctIndex = 2,
        explanation = "`.setdefault()` inserts the default ONLY when the key is missing; if present, it leaves it unchanged and returns the existing value."
      )
    ),
    PythonLesson(
      id = "py_i_09",
      number = 9,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Functions",
      introduction = "Copy-pasting the same 10 lines five times invites bugs. Functions let you name a reusable block once and call it anywhere.",
      definition = "A Python function is a reusable block of organized code defined using the `def` keyword, optionally accepting parameters and returning a result.",
      detailedExplanation = "Functions break big programs into small, testable, readable pieces following the DRY principle ('Don't Repeat Yourself'). Define a function first with `def name(params):`, write a helpful docstring explaining what it does, and invoke it later with `name(args)`. Variables created inside a function stay local to that function.",
      importantPoints = listOf(
        "Defined using `def function_name(parameters):`.",
        "Local variables inside a function do not leak into global scope.",
        "Functions without an explicit `return` return `None` automatically.",
        "First-class objects: functions can be assigned to variables or passed to `map`/`sorted`."
      ),
      syntax = """def greet(user):
    \"\"\"Print a greeting.\"\"\"
    print(f"Hi, {user}!")

greet("Rohan")""",
      exampleSummary = "Define and call reusable helper functions to calculate BMI cleanly.",
      workingProgram = """def calc_bmi(weight_kg, height_m):
    \"\"\"Return rounded Body Mass Index.\"\"\"
    bmi = weight_kg / (height_m ** 2)
    return round(bmi, 2)

print("BMI 1:", calc_bmi(68, 1.75))
print("BMI 2:", calc_bmi(55, 1.62))""",
      expectedOutput = """BMI 1: 22.2
BMI 2: 20.96""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("def calc_bmi(weight_kg, height_m):", "Declares function header accepting two parameters."),
        PythonLineExplanation("return round(bmi, 2)", "Sends calculated rounded value back to the caller."),
        PythonLineExplanation("calc_bmi(68, 1.75)", "Executes the function body with 68 and 1.75.")
      ),
      realWorldApplications = listOf(
        "Modularizing validation, tax math, and formatting across large codebases",
        "Writing clean unit-testable building blocks"
      ),
      commonErrors = listOf(
        "Forgetting parentheses `calc_bmi` instead of `calc_bmi(68, 1.75)` when trying to call it.",
        "Calling a function before its `def` line executes raises `NameError`."
      ),
      practiceQuestions = listOf(
        "Write a function `celsius_to_fahrenheit(c)` returning `(c * 9 / 5) + 32`.",
        "Call your function on `0`, `25`, and `100`."
      ),
      mcq = PythonLessonMcq(
        question = "Which keyword begins a function definition in Python?",
        options = listOf("func", "function", "def", "define"),
        correctIndex = 2,
        explanation = "In Python, functions are defined with the `def` keyword."
      )
    ),
    PythonLesson(
      id = "py_i_10",
      number = 10,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Function Arguments",
      introduction = "Python functions flexibly accept fixed arguments, variable-length positional lists (`*args`), and variable-length dictionaries (`**kwargs`).",
      definition = "Arguments are actual values passed when calling a function into its parameters—covering positional args, keyword args, `*args` (tuple of extra positional args), and `**kwargs` (dict of extra keyword args).",
      detailedExplanation = "When designing flexible utilities (like logging wrappers or `sum_all(1, 2, 3, 4)`), `*args` collects any number of positional arguments into a `tuple`, while `**kwargs` collects any number of `key=value` arguments into a `dict`. When defining both together, order MUST follow: normal positional -> `*args` -> keyword-only -> `**kwargs`.",
      importantPoints = listOf(
        "Parameters are names in `def f(x)`; arguments are values passed in `f(5)`.",
        "`*args` collects extra positional args into a `tuple`.",
        "`**kwargs` collects extra keyword args into a `dict`.",
        "Standard parameter order: `(a, b, *args, kw=1, **kwargs)`."
      ),
      syntax = """def log_event(event, *tags, **meta):
    print(event, tags, meta)""",
      exampleSummary = "Accept arbitrary score counts with `*args` and optional metadata with `**kwargs`.",
      workingProgram = """def student_summary(name, *marks, **details):
    avg = sum(marks) / len(marks) if marks else 0
    print(f"{name} -> Average: {avg:.1f}")
    if details:
        print("Details:", details)

student_summary("Meera", 88, 92, 95, branch="AI", year=2)""",
      expectedOutput = """Meera -> Average: 91.7
Details: {'branch': 'AI', 'year': 2}""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("*marks", "Packs `88, 92, 95` into a tuple `(88, 92, 95)`."),
        PythonLineExplanation("**details", "Packs `branch='AI', year=2` into a dictionary.")
      ),
      realWorldApplications = listOf(
        "Decorators forwarding arbitrary parameters cleanly (`wrapper(*args, **kwargs)`)",
        "API client functions accepting optional headers or filters via `**kwargs`"
      ),
      commonErrors = listOf(
        "Putting positional arguments AFTER keyword arguments (`f(a=1, 2)` -> SyntaxError).",
        "Confusing the names `args`/`kwargs` (only the `*` and `**` stars matter syntactically)."
      ),
      practiceQuestions = listOf(
        "Write `multiply_all(*nums)` returning the product of all passed numbers.",
        "Call a function unpacking a list with `*my_list`."
      ),
      mcq = PythonLessonMcq(
        question = "Inside `def demo(*args, **kwargs):`, what data types are `args` and `kwargs`?",
        options = listOf("list and set", "tuple and dict", "dict and tuple", "str and list"),
        correctIndex = 1,
        explanation = "`*args` collects positional arguments into a `tuple`, and `**kwargs` collects keyword arguments into a `dict`."
      )
    ),
    PythonLesson(
      id = "py_i_11",
      number = 11,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Return Statement",
      introduction = "Functions don't just print text—their superpower is computing results and handing them back cleanly via `return`.",
      definition = "The `return` statement immediately exits a function and sends a value (or tuple of values, or `None`) back to the caller.",
      detailedExplanation = "Beginners often `print()` inside functions instead of `return`-ing. Printing puts text on the screen, which other parts of your code cannot use in further math! Returning sends the actual object back so callers can store, test, or chain it. Multiple values separated by commas (`return total, count`) return cleanly as a tuple.",
      importantPoints = listOf(
        "`return` ends function execution immediately (code after `return` in that branch won't run).",
        "Early `return` keeps validation checks flat without nested `else` pyramids.",
        "Returning nothing (`return` or omitting it) sends back `None`."
      ),
      syntax = """def divide(a, b):
    if b == 0:
        return None
    return a / b""",
      exampleSummary = "Show early return validation and returning multiple computed stats at once.",
      workingProgram = """def analyze(nums):
    if not nums:
        return 0, 0.0
    total = sum(nums)
    return total, total / len(nums)

s, avg = analyze([10, 20, 30, 40])
print(f"Sum={s}, Avg={avg}")
print("Empty input:", analyze([]))""",
      expectedOutput = """Sum=100, Avg=25.0
Empty input: (0, 0.0)""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("if not nums: return 0, 0.0", "Guard clause returns early to avoid ZeroDivisionError."),
        PythonLineExplanation("s, avg = analyze(...)", "Unpacks both returned values cleanly.")
      ),
      realWorldApplications = listOf(
        "Returning `(success, payload)` pairs from service helpers",
        "Guard clauses at top of API endpoints"
      ),
      commonErrors = listOf(
        "Forgetting `return` in a calculation function—getting `None` instead of the answer!",
        "Putting unreachable statements right after an unconditional `return`."
      ),
      practiceQuestions = listOf(
        "Write `first_even(nums)` returning the first even integer immediately, or `None` if absent.",
        "Fix a function that prints `a + b` instead of returning it."
      ),
      mcq = PythonLessonMcq(
        question = "What value does a Python function return if it finishes running with NO `return` statement?",
        options = listOf("0", "False", "None", "Raises ValueError"),
        correctIndex = 2,
        explanation = "Any Python function that reaches its end without executing `return` implicitly returns `None`."
      )
    ),
    PythonLesson(
      id = "py_i_12",
      number = 12,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Default Arguments",
      introduction = "Giving function parameters sensible defaults lets callers skip common options while still overriding them whenever needed.",
      definition = "A default argument specifies a fallback value (`param=default`) in a function definition, used automatically whenever the caller omits that argument.",
      detailedExplanation = "Parameters with default values MUST come AFTER parameters without defaults (`def power(base, exp=2):`). Critical Python warning: NEVER use a mutable object like `items=[]` as a default argument, because Python creates default objects ONCE when `def` runs—meaning every call would share the same list! Always write `items=None` and initialize `if items is None: items = []` inside.",
      importantPoints = listOf(
        "Non-default parameters must precede default parameters.",
        "Caller can override defaults positionally or by name.",
        "NEVER use mutable defaults (`=[]` or `={}`)—always use `=None` instead!"
      ),
      syntax = """def greet(name, greeting="Hello"):
    return f"{greeting}, {name}!\"""",
      exampleSummary = "Use safe defaults for power calculation and list initialization (`=None` pattern).",
      workingProgram = """def power(base, exp=2):
    return base ** exp

def add_tag(tag, tags=None):
    if tags is None:
        tags = []
    tags.append(tag)
    return tags

print("Default square:", power(6))
print("Custom cube:", power(6, 3))
print("Tags call 1:", add_tag("python"))
print("Tags call 2:", add_tag("ai"))""",
      expectedOutput = """Default square: 36
Custom cube: 216
Tags call 1: ['python']
Tags call 2: ['ai']""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("def power(base, exp=2):", "Uses `exp=2` unless caller passes another exponent."),
        PythonLineExplanation("if tags is None: tags = []", "Safely creates a fresh list on every call.")
      ),
      realWorldApplications = listOf(
        "`sorted(items, reverse=False)` and `open(path, mode='r', encoding='utf-8')`",
        "Providing optional retry counts or page sizes in API functions"
      ),
      commonErrors = listOf(
        "Putting a non-default parameter after a default one (`def f(a=1, b):`) -> SyntaxError.",
        "Mutable default list bug leaking items from previous calls."
      ),
      practiceQuestions = listOf(
        "Write `format_price(amount, currency=\"INR\")` and test with and without second arg.",
        "Observe what goes wrong with `def bad(x, arr=[]):` across two calls, then fix it with `None`."
      ),
      mcq = PythonLessonMcq(
        question = "Why should you avoid writing `def append_item(x, bucket=[]):` in Python?",
        options = listOf("It causes a SyntaxError", "The default list is created once and shared across all calls", "Lists cannot be defaults", "It slows down loops"),
        correctIndex = 1,
        explanation = "Default arguments are evaluated once at function definition time, so mutating `bucket` persists across calls. Use `bucket=None` instead."
      )
    ),
    PythonLesson(
      id = "py_i_13",
      number = 13,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Keyword Arguments",
      introduction = "When a function has 4 or 5 options, passing `create_user(name='Sara', active=True)` is vastly clearer than mysterious positional booleans.",
      definition = "Keyword arguments pass values explicitly by parameter name (`key=value`) during a function call, allowing arguments in any order and boosting readability.",
      detailedExplanation = "With keyword arguments, you don't have to memorize exact parameter order or pass intermediate defaults you didn't want to touch. You can mix positional and keyword arguments as long as all positional arguments appear BEFORE keyword ones. You can even enforce keyword-only options in `def f(a, *, debug=False):` using a bare `*`!",
      importantPoints = listOf(
        "Improves call-site clarity (`rect(width=10, height=5)`).",
        "Allows passing arguments in any order.",
        "Positional arguments must come before keyword arguments in a call.",
        "`*` in signature forces following params to be passed as keywords only."
      ),
      syntax = """def book_seat(flight, seat, window=True):
    print(flight, seat, window)

book_seat(seat="12A", flight="AI-202")""",
      exampleSummary = "Call a configuration builder with out-of-order keyword args and `*` keyword-only params.",
      workingProgram = """def create_badge(name, role, *, active=True, level=1):
    state = "Active" if active else "Paused"
    return f"[{state}] {name} - {role} (L{level})"

print(create_badge(role="Mentor", name="Karan", level=3))
print(create_badge("Ananya", "Learner", active=False))""",
      expectedOutput = """[Active] Karan - Mentor (L3)
[Paused] Ananya - Learner (L1)""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("*, active=True, level=1", "Parameters after `*` MUST be passed using keyword names."),
        PythonLineExplanation("create_badge(role=\"Mentor\", name=\"Karan\", level=3)", "Order swapped cleanly while skipping `active`.")
      ),
      realWorldApplications = listOf(
        "Readable `print(..., sep=\", \", end=\"\")` and `sorted(..., key=..., reverse=True)` calls",
        "Preventing accidental argument swaps in constructors with multiple bools"
      ),
      commonErrors = listOf(
        "Passing two values for the same parameter (`f(1, a=2)` -> TypeError).",
        "Putting positional arg after keyword arg (`f(a=1, 2)` -> SyntaxError)."
      ),
      practiceQuestions = listOf(
        "Call `create_badge` passing `name` positionally and `level` as keyword.",
        "Define `connect(host, *, timeout=5)` and test it."
      ),
      mcq = PythonLessonMcq(
        question = "In `def send(msg, *, urgent=False):`, what does the `*` parameter accomplish?",
        options = listOf("Multiplies msg", "Requires `urgent` to be passed as a keyword argument", "Accepts variable args", "Makes urgent required"),
        correctIndex = 1,
        explanation = "A bare `*` marks all parameters after it as keyword-only."
      )
    ),
    PythonLesson(
      id = "py_i_14",
      number = 14,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Lambda Functions",
      introduction = "Sometimes you need a tiny one-line helper function just once—for sorting students by score or filtering evens—without naming a full `def` block.",
      definition = "A `lambda` function is a small, anonymous single-expression function defined with `lambda args: expression` that implicitly returns the evaluated result.",
      detailedExplanation = "Lambdas cannot contain loops or multi-line statements—only one expression! Their true home is as inline callbacks passed into `sorted(items, key=...)`, `map()`, `filter()`, `min()`, and `max()`. For anything complex or reused, always prefer a normal named `def` function.",
      importantPoints = listOf(
        "Syntax: `lambda param1, param2: expression`.",
        "No `return` keyword—the single expression value is returned automatically.",
        "Ideal for `sorted(users, key=lambda u: u['score'])`, `map()`, and `filter()`.",
        "Supports zero or multiple arguments."
      ),
      syntax = """square = lambda x: x * x
pairs.sort(key=lambda item: item[1])""",
      exampleSummary = "Use `lambda` expressions with `sorted()`, `map()`, and `filter()`.",
      workingProgram = """students = [("Riya", 88), ("Arjun", 95), ("Nikhil", 79)]
by_score = sorted(students, key=lambda s: s[1], reverse=True)
print("Ranked:", by_score)

nums = [1, 2, 3, 4, 5, 6]
evens = list(filter(lambda n: n % 2 == 0, nums))
doubled = list(map(lambda n: n * 2, evens))
print("Evens doubled:", doubled)""",
      expectedOutput = """Ranked: [('Arjun', 95), ('Riya', 88), ('Nikhil', 79)]
Evens doubled: [4, 8, 12]""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("key=lambda s: s[1]", "Extracts index 1 (score) as the sorting key for each tuple."),
        PythonLineExplanation("filter(lambda n: n % 2 == 0, nums)", "Keeps only numbers divisible by 2."),
        PythonLineExplanation("map(lambda n: n * 2, evens)", "Doubles each filtered even integer.")
      ),
      realWorldApplications = listOf(
        "Custom multi-field sorting of dictionaries or objects",
        "Quick UI button click callbacks and Pandas `.apply()` transforms"
      ),
      commonErrors = listOf(
        "Trying to write `return` or `if/else:` statements inside a lambda body (use inline `a if cond else b` expressions only).",
        "Assigning complex multi-step lambdas instead of writing a clean `def`."
      ),
      practiceQuestions = listOf(
        "Sort `[\"apple\", \"kiwi\", \"banana\"]` by string length using `key=lambda w: len(w)`.",
        "Write a lambda returning `'Even'` if `x % 2 == 0` else `'Odd'`."
      ),
      mcq = PythonLessonMcq(
        question = "How many expressions can the body of a Python `lambda` contain?",
        options = listOf("Unlimited statements", "Exactly one expression", "Two statements separated by comma", "Only arithmetic"),
        correctIndex = 1,
        explanation = "A `lambda` is restricted to a single expression whose value is automatically returned."
      )
    ),
    PythonLesson(
      id = "py_i_15",
      number = 15,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Recursion",
      introduction = "Trees, nested folders, factorial math, and divide-and-conquer algorithms become crystal clear when a function breaks a big problem into smaller copies of itself.",
      definition = "Recursion is a problem-solving technique where a function calls itself on a smaller subproblem until it hits a base case that stops the calls.",
      detailedExplanation = "Every valid recursive function needs TWO parts: (1) a Base Case that returns directly without recursing, and (2) a Recursive Step that moves strictly closer to the base case. Without a proper base case, the call stack fills up (around ~1000 frames in Python) and raises `RecursionError`. Adding `@functools.lru_cache` prevents redundant work in overlapping subproblems like Fibonacci!",
      importantPoints = listOf(
        "Base case prevents infinite recursion (`RecursionError`).",
        "Python has no tail-call optimization; max recursion depth defaults to ~1000 (`sys.getrecursionlimit()`).",
        "`@lru_cache` memoizes recursive calls cleanly in O(N)."
      ),
      syntax = """def fact(n):
    if n <= 1:
        return 1
    return n * fact(n - 1)""",
      exampleSummary = "Implement recursive factorial and memoized Fibonacci using `@lru_cache`.",
      workingProgram = """from functools import lru_cache

def factorial(n):
    if n <= 1:
        return 1
    return n * factorial(n - 1)

@lru_cache(maxsize=None)
def fib(n):
    if n <= 1:
        return n
    return fib(n - 1) + fib(n - 2)

print("5! =", factorial(5))
print("Fib(0..7):", [fib(i) for i in range(8)])""",
      expectedOutput = """5! = 120
Fib(0..7): [0, 1, 1, 2, 3, 5, 8, 13]""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("if n <= 1: return 1", "Base case stopping recursion at 1 or 0."),
        PythonLineExplanation("@lru_cache(maxsize=None)", "Caches previously computed `fib(n)` values so `fib(30)` runs instantly.")
      ),
      realWorldApplications = listOf(
        "Tree/Graph DFS traversal, JSON nested search, Merge Sort & Quick Sort",
        "Walking nested directory trees"
      ),
      commonErrors = listOf(
        "Missing or unreachable base case causing `RecursionError: maximum recursion depth exceeded`.",
        "Recomputing exponential `fib(n-1) + fib(n-2)` for large `n` without memoization."
      ),
      practiceQuestions = listOf(
        "Write recursive `sum_digits(n)` returning the sum of digits of integer `n`.",
        "Trace the call stack of `factorial(4)` on paper."
      ),
      mcq = PythonLessonMcq(
        question = "What error occurs if a recursive function never reaches its base case?",
        options = listOf("ZeroDivisionError", "MemoryLeakError", "RecursionError", "StopIteration"),
        correctIndex = 2,
        explanation = "Exceeding Python's call stack depth limit raises `RecursionError`."
      )
    ),
    PythonLesson(
      id = "py_i_16",
      number = 16,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Modules",
      introduction = "Real programs don't squeeze 10,000 lines into a single file—they organize related functions into clean modules.",
      definition = "A module is any single `.py` file containing Python functions, classes, or variables that can be imported and reused across files via `import`.",
      detailedExplanation = "Python includes rich built-in modules (`math`, `random`, `datetime`, `collections`, `statistics`) plus any `.py` file you create yourself. You can import the whole module (`import math`), rename it (`import math as m`), or import specific symbols (`from math import sqrt, ceil`). Also remember the idiom `if __name__ == \"__main__\":` so demo code runs only when executing a file directly, not when another file imports it!",
      importantPoints = listOf(
        "`import math` keeps functions namespaced (`math.sqrt(16)`).",
        "`from math import sqrt` brings `sqrt` directly into current scope.",
        "Avoid wildcard `from mod import *` because it pollutes namespaces silently.",
        "`__name__ == \"__main__\"` separates reusable code from entry-point script execution."
      ),
      syntax = """import math
from datetime import date
print(math.sqrt(49), date.today())""",
      exampleSummary = "Import and combine `math`, `statistics`, and `collections` standard modules plus check `__name__`.",
      workingProgram = """import math as m
from statistics import mean, median
from collections import Counter

nums = [10, 20, 20, 30, 40]
print("sqrt(81):", m.sqrt(81))
print("Mean:", mean(nums), "| Median:", median(nums))
print("Frequencies:", dict(Counter("pbrain")))
print("Module __name__:", __name__)""",
      expectedOutput = """sqrt(81): 9.0
Mean: 24 | Median: 20
Frequencies: {'p': 1, 'b': 1, 'r': 1, 'a': 1, 'i': 1, 'n': 1}
Module __name__: __main__""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("import math as m", "Imports `math` under shorter alias `m`."),
        PythonLineExplanation("from collections import Counter", "Imports `Counter` class for instant frequency counting."),
        PythonLineExplanation("__name__", "Evaluates to `'__main__'` when run as the primary program.")
      ),
      realWorldApplications = listOf(
        "Sharing `utils.py` helpers across web routes and background jobs",
        "Leveraging standard library modules instead of reinventing wheels"
      ),
      commonErrors = listOf(
        "Naming your own file `random.py` or `math.py`—that shadows Python's real standard module!",
        "Circular imports where `a.py` imports `b.py` and `b.py` imports `a.py` at top level."
      ),
      practiceQuestions = listOf(
        "Use `random.choice` (with `random.seed(1)`) to pick a random item from a list.",
        "Explain why naming your script `email.py` breaks imports."
      ),
      mcq = PythonLessonMcq(
        question = "When is `if __name__ == \"__main__\":` True inside `helper.py`?",
        options = listOf("Whenever helper.py is imported", "Only when helper.py is executed directly as the main script", "Always True", "Only in Python 2"),
        correctIndex = 1,
        explanation = "`__name__` equals `'__main__'` only for the file run directly; when imported, `__name__` equals the module's name."
      )
    )
  )
}
