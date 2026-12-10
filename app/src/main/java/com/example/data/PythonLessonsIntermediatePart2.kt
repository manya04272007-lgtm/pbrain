package com.example.data

import com.example.model.PythonLesson
import com.example.model.PythonLessonMcq
import com.example.model.PythonLevel
import com.example.model.PythonLineExplanation

object PythonLessonsIntermediatePart2 {
  val lessons: List<PythonLesson> = listOf(
    PythonLesson(
      id = "py_i_17",
      number = 17,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Packages",
      introduction = "When an application grows beyond a few `.py` files, packages group related modules cleanly inside folders.",
      definition = "A Python package is a directory of related `.py` modules (traditionally containing an `__init__.py` file) that enables structured hierarchical imports like `from app.utils import helpers`.",
      detailedExplanation = "Just like folders organize documents on your computer, packages organize code by responsibility—for instance `ecommerce/models/order.py` and `ecommerce/services/payment.py`. Adding `__init__.py` explicitly marks a directory as a classic package and lets you expose clean shortcuts at the package level. You install external packages from PyPI using `pip install package_name`.",
      importantPoints = listOf(
        "Module = single `.py` file; Package = folder containing modules + `__init__.py`.",
        "Nested folders form subpackages imported with dot notation (`urllib.parse`).",
        "Third-party packages are hosted on PyPI and installed via `pip`.",
        "`__init__.py` runs once when the package is first imported."
      ),
      syntax = """# Folder structure:
# analytics/
#   __init__.py
#   metrics.py
from urllib.parse import urlparse""",
      exampleSummary = "Use Python's built-in `urllib.parse` and `collections.abc` package hierarchy.",
      workingProgram = """import urllib.parse as urlparse_pkg
from json import encoder

parsed = urlparse_pkg.urlparse("https://pbrain.dev/learn?lang=python")
print("Scheme:", parsed.scheme)
print("Host:", parsed.netloc)
print("Path:", parsed.path)
print("Query:", parsed.query)
print("Package of urlparse_pkg:", urlparse_pkg.__package__)""",
      expectedOutput = """Scheme: https
Host: pbrain.dev
Path: /learn
Query: lang=python
Package of urlparse_pkg: urllib""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("import urllib.parse as urlparse_pkg", "Imports submodule `parse` located inside the `urllib` package."),
        PythonLineExplanation("urlparse_pkg.__package__", "Shows parent package name `'urllib'`.")
      ),
      realWorldApplications = listOf(
        "Structuring large Django, FastAPI, or ML projects cleanly",
        "Publishing reusable libraries to PyPI with `pyproject.toml`"
      ),
      commonErrors = listOf(
        "Forgetting `pip install` inside your active virtual environment -> `ModuleNotFoundError`.",
        "Confusing relative imports (`from . import helper`) when running a file inside a package directly."
      ),
      practiceQuestions = listOf(
        "Import `pathlib.Path` and print `Path('/tmp/demo.py').suffix`.",
        "Sketch a 3-module package folder structure for a Library Management app."
      ),
      mcq = PythonLessonMcq(
        question = "Which special filename inside a directory marks it as an explicit Python package?",
        options = listOf("package.json", "__init__.py", "main.py", "manifest.xml"),
        correctIndex = 1,
        explanation = "`__init__.py` initializes a directory as a Python package and controls package-level imports."
      )
    ),
    PythonLesson(
      id = "py_i_18",
      number = 18,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Built-in Functions",
      introduction = "Before importing anything, Python gives you 60+ built-in power tools always ready at your fingertips.",
      definition = "Built-in functions (`len`, `sum`, `min`, `max`, `sorted`, `enumerate`, `zip`, `any`, `all`, `abs`, `round`, `isinstance`) are always available without needing any `import`.",
      detailedExplanation = "Mastering Python's built-ins eliminates half the manual boilerplate you'd write in C. Need to check if every exam score passed? `all(s >= 40 for s in scores)`. Need to check if ANY item has a discount? `any(...)`. Need paired iteration over two lists? `zip(names, scores)`. Use `dir(__builtins__)` anytime to explore them.",
      importantPoints = listOf(
        "Aggregators: `sum()`, `min()`, `max()`, `len()`.",
        "Predicates: `all(iterable)` (True if all truthy), `any(iterable)` (True if at least one truthy).",
        "Iteration helpers: `enumerate()`, `zip()`, `reversed()`, `sorted()`.",
        "Inspection: `type()`, `isinstance()`, `id()`, `abs()`, `round()`."
      ),
      syntax = """names = ["Ali", "Bea"]
scores = [90, 95]
for n, s in zip(names, scores):
    print(n, s)""",
      exampleSummary = "Combine `zip()`, `enumerate()`, `any()`, `all()`, `sorted()`, and `sum()` in one clean report.",
      workingProgram = """names = ["Anil", "Diya", "Kabir"]
marks = [78, 92, 65]

print("All passed (>=50):", all(m >= 50 for m in marks))
print("Anyone scored >90:", any(m > 90 for m in marks))
print("Class total:", sum(marks), "| Top mark:", max(marks))

for rank, (n, m) in enumerate(zip(names, marks), start=1):
    print(f"Student #{rank}: {n} = {m}")""",
      expectedOutput = """All passed (>=50): True
Anyone scored >90: True
Class total: 235 | Top mark: 92
Student #1: Anil = 78
Student #2: Diya = 92
Student #3: Kabir = 65""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("all(m >= 50 for m in marks)", "Short-circuit checks whether every mark meets passing score 50."),
        PythonLineExplanation("any(m > 90 for m in marks)", "Returns True as soon as 92 satisfies `> 90`."),
        PythonLineExplanation("zip(names, marks)", "Pairs each student name with their corresponding score.")
      ),
      realWorldApplications = listOf(
        "Validating form fields (`all(field.strip() for field in required)`)",
        "Merging columns from CSV headers and row values using `dict(zip(headers, row))`"
      ),
      commonErrors = listOf(
        "Naming your own variable `sum = 0` or `min = 5`, which shadows the built-in function!",
        "Exhausting a `zip()` iterator once and expecting to loop over it a second time without casting to `list()`."
      ),
      practiceQuestions = listOf(
        "Create a dictionary from `keys = ['a', 'b']` and `vals = [1, 2]` using `dict(zip(keys, vals))`.",
        "Check if a list contains any negative number using `any()`."
      ),
      mcq = PythonLessonMcq(
        question = "Which built-in returns `True` if AT LEAST ONE element of an iterable is truthy?",
        options = listOf("all()", "any()", "zip()", "some()"),
        correctIndex = 1,
        explanation = "`any(iterable)` returns `True` if at least one element evaluates to truthy, and short-circuits immediately."
      )
    ),
    PythonLesson(
      id = "py_i_19",
      number = 19,
      level = PythonLevel.INTERMEDIATE,
      topicName = "File Handling",
      introduction = "Variables vanish when a program exits, while files save logs, reports, and settings permanently on disk.",
      definition = "File handling opens, reads, writes, or appends disk files using Python's `open(filename, mode, encoding='utf-8')` function, best wrapped inside a `with` context manager.",
      detailedExplanation = "Always open files using `with open(...) as f:`—Python guarantees the file closes automatically when the indented block finishes, even if an error occurs inside! Common modes: `'r'` (read, default), `'w'` (write—creates or OVERWRITES existing content), `'a'` (append to end), `'x'` (create exclusively—fails if file exists), and `'b'` (binary files like images/PDFs).",
      importantPoints = listOf(
        "Always use `with open(...) as f:` to prevent leaked file handles.",
        "Pass `encoding='utf-8'` for portable text handling.",
        "Modes: `'r'` (read), `'w'` (overwrite/create), `'a'` (append), `'rb'`/`'wb'` (binary).",
        "`'w'` erases old contents completely if the file already existed!"
      ),
      syntax = """with open("notes.txt", "w", encoding="utf-8") as f:
    f.write("Hello File!\\n")""",
      exampleSummary = "Create a temporary file safely using `with open(...)` and check file metadata.",
      workingProgram = """import tempfile
import os

path = os.path.join(tempfile.gettempdir(), "pbrain_demo.txt")
with open(path, "w", encoding="utf-8") as f:
    f.write("Line 1: Python File Handling\\n")
    f.write("Line 2: Context manager auto-closes files!\\n")

print("File closed after 'with' block?", f.closed)
with open(path, "r", encoding="utf-8") as f:
    print(f.read().strip())""",
      expectedOutput = """File closed after 'with' block? True
Line 1: Python File Handling
Line 2: Context manager auto-closes files!""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("with open(path, \"w\", encoding=\"utf-8\") as f:", "Opens file for writing and guarantees automatic cleanup."),
        PythonLineExplanation("f.closed", "Proves Python closed the handle automatically right after the `with` block.")
      ),
      realWorldApplications = listOf(
        "Writing CSV reports, server error logs, and JSON configuration files",
        "Reading dataset inputs in batch processing jobs"
      ),
      commonErrors = listOf(
        "Opening a file in `'w'` mode by mistake when intending to append (`'a'`), wiping old data.",
        "Forgetting `f.close()` when not using `with`."
      ),
      practiceQuestions = listOf(
        "Write your name and goal to a temp file and verify `f.closed` is `True` afterward.",
        "Use `os.path.exists(path)` to check file existence before opening in `'r'` mode."
      ),
      mcq = PythonLessonMcq(
        question = "Why is `with open(\"data.txt\", \"r\") as f:` strongly preferred over `f = open(...)`?",
        options = listOf("It encrypts the file", "It automatically closes the file even if an exception occurs", "It doubles disk speed", "It creates backups"),
        correctIndex = 1,
        explanation = "The `with` context manager guarantees `f.close()` runs when leaving the block, even on errors."
      )
    ),
    PythonLesson(
      id = "py_i_20",
      number = 20,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Read Files",
      introduction = "Whether processing a small config file or a 2 GB log file, Python gives you memory-smart ways to read text.",
      definition = "Reading files retrieves content from a file opened in `'r'` mode using `.read()`, `.readline()`, `.readlines()`, or memory-efficient line-by-line iteration `for line in f:`.",
      detailedExplanation = "`f.read()` loads the entire file into one string—great for small files. For large files (gigabytes!), iterating `for line in f:` reads ONE line at a time without blowing up RAM! Remember lines read from files still end with `\\n`, so use `line.strip()` cleanly.",
      importantPoints = listOf(
        "`.read()`: entire file as one `str`.",
        "`.readline()`: reads a single line (returns `\"\"` at EOF).",
        "`.readlines()`: returns a `list` of all lines.",
        "`for line in f:` streams huge files lazily using minimal memory."
      ),
      syntax = """with open("data.txt", "r", encoding="utf-8") as f:
    for line_no, line in enumerate(f, 1):
        print(line_no, line.strip())""",
      exampleSummary = "Compare `.readlines()` vs streaming line-by-line over a sample file.",
      workingProgram = """import tempfile, os

path = os.path.join(tempfile.gettempdir(), "pbrain_read.txt")
with open(path, "w", encoding="utf-8") as f:
    f.write("Python\\nJava\\nC++\\n")

with open(path, "r", encoding="utf-8") as f:
    for idx, line in enumerate(f, start=1):
        print(f"Row {idx}: {line.strip()}")""",
      expectedOutput = """Row 1: Python
Row 2: Java
Row 3: C++""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("for idx, line in enumerate(f, start=1):", "Iterates lazily line by line directly from file handle `f`."),
        PythonLineExplanation("line.strip()", "Removes trailing newline `'\\n'` from each read line.")
      ),
      realWorldApplications = listOf(
        "Counting ERROR occurrences in giant server logs with constant RAM",
        "Loading stop-words or config settings line by line"
      ),
      commonErrors = listOf(
        "Reading a non-existent file raises `FileNotFoundError`.",
        "Calling `f.read()` twice in a row—the second call returns `\"\"` because the file cursor reached the end!"
      ),
      practiceQuestions = listOf(
        "Count total words in a written temp file using `f.read().split()`.",
        "Reset file cursor back to byte 0 using `f.seek(0)`."
      ),
      mcq = PythonLessonMcq(
        question = "Which approach reads a 5 GB log file using the least RAM in Python?",
        options = listOf("f.read()", "f.readlines()", "for line in f:", "list(f)"),
        correctIndex = 2,
        explanation = "Iterating `for line in f:` reads lazily one line at a time instead of loading the entire 5 GB file into memory."
      )
    ),
    PythonLesson(
      id = "py_i_21",
      number = 21,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Write Files",
      introduction = "Saving generated reports, cleaned CSV tables, or high scores requires writing strings cleanly to disk.",
      definition = "Opening a file with mode `'w'` creates the file if missing (or truncates any existing file to zero length) and writes strings via `.write(text)` or `.writelines(list_of_lines)`.",
      detailedExplanation = "Notice that `.write()` does NOT add a newline `\\n` automatically like `print()` does—you include `\\n` explicitly when writing multiple lines (or use `print(..., file=f)`!). `.write()` returns the exact count of characters written.",
      importantPoints = listOf(
        "Mode `'w'` overwrites existing contents completely!",
        "Mode `'x'` creates a NEW file and fails with `FileExistsError` if it already exists.",
        "Add `\\n` explicitly when calling `f.write()` / `f.writelines()`.",
        "`print(\"text\", file=f)` automatically adds `\\n`."
      ),
      syntax = """with open("out.txt", "w", encoding="utf-8") as f:
    f.writelines(["One\\n", "Two\\n"])""",
      exampleSummary = "Write structured lines to a file using `.writelines()` and `print(..., file=f)`, then read back.",
      workingProgram = """import tempfile, os

path = os.path.join(tempfile.gettempdir(), "pbrain_write.txt")
lines = ["Name,Score\\n", "Aarav,95\\n", "Neha,98\\n"]
with open(path, "w", encoding="utf-8") as f:
    f.writelines(lines)
    print("Rohan,91", file=f)

with open(path, "r", encoding="utf-8") as f:
    print(f.read().strip())""",
      expectedOutput = """Name,Score
Aarav,95
Neha,98
Rohan,91""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("f.writelines(lines)", "Writes a sequence of strings directly."),
        PythonLineExplanation("print(\"Rohan,91\", file=f)", "Redirects `print()` output into the open file with automatic newline.")
      ),
      realWorldApplications = listOf(
        "Exporting analytical tables as CSV files",
        "Saving application state or generated HTML pages"
      ),
      commonErrors = listOf(
        "Trying `f.write(123)` fails with `TypeError`—`.write()` only accepts `str` (convert with `str(123)`).",
        "Expecting `.writelines(['a', 'b'])` to insert newlines automatically—it produces `'ab'`!"
      ),
      practiceQuestions = listOf(
        "Write numbers 1 to 5 (one per line) into a temp file and print the content.",
        "Use mode `'x'` safely inside `try/except FileExistsError:`."
      ),
      mcq = PythonLessonMcq(
        question = "What does opening an existing non-empty file in mode `'w'` immediately do?",
        options = listOf("Appends to the end", "Truncates (erases) existing contents", "Raises FileExistsError", "Opens read-only"),
        correctIndex = 1,
        explanation = "Mode `'w'` overwrites the file from scratch, erasing prior contents."
      )
    ),
    PythonLesson(
      id = "py_i_22",
      number = 22,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Append Files",
      introduction = "Log files and activity histories must preserve previous records and add new entries strictly at the bottom.",
      definition = "Opening a file with mode `'a'` (append) keeps all existing file contents intact and positions the write cursor at the end of the file to add new data.",
      detailedExplanation = "If the file does not exist yet, `'a'` creates it just like `'w'`. If it already exists, new `.write()` calls attach cleanly after existing text without losing history. Use `'a+'` if you want to both append and read back (remember `f.seek(0)` before reading!).",
      importantPoints = listOf(
        "Mode `'a'` preserves old data and writes strictly at the end.",
        "Creates the file automatically if it doesn't exist.",
        "Always check whether a trailing `\\n` is needed so lines don't glue together."
      ),
      syntax = """with open("app.log", "a", encoding="utf-8") as f:
    f.write("NEW EVENT\\n")""",
      exampleSummary = "Write initial log lines, then append two extra entries in a separate `open(..., 'a')` block.",
      workingProgram = """import tempfile, os

log_path = os.path.join(tempfile.gettempdir(), "pbrain_log.txt")
with open(log_path, "w", encoding="utf-8") as f:
    f.write("[INIT] App started\\n")

with open(log_path, "a", encoding="utf-8") as f:
    f.write("[INFO] User opened Python module\\n")
    f.write("[INFO] Lesson completed\\n")

with open(log_path, "r", encoding="utf-8") as f:
    print(f.read().strip())""",
      expectedOutput = """[INIT] App started
[INFO] User opened Python module
[INFO] Lesson completed""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("open(log_path, \"a\", ...)", "Opens existing file in append mode without wiping `[INIT]`."),
        PythonLineExplanation("f.write(\"[INFO] ...\\n\")", "Adds new log lines directly at the end.")
      ),
      realWorldApplications = listOf(
        "Appending audit logs and timestamped error reports",
        "Saving incremental sensor readings throughout the day"
      ),
      commonErrors = listOf(
        "Calling `f.read()` on a file opened with `'a'` fails with `UnsupportedOperation: not readable` (use `'a+'` + `seek(0)`).",
        "Forgetting `\\n` so the new line attaches right onto the previous line's end."
      ),
      practiceQuestions = listOf(
        "Append 3 tasks to a to-do file and print all numbered tasks afterward.",
        "Verify `'a'` creates a new file when the filename does not exist yet."
      ),
      mcq = PythonLessonMcq(
        question = "Which file mode adds new text to the end of an existing file without erasing its current contents?",
        options = listOf("'w'", "'r'", "'a'", "'x'"),
        correctIndex = 2,
        explanation = "`'a'` stands for append mode, preserving existing contents and writing at the end."
      )
    ),
    PythonLesson(
      id = "py_i_23",
      number = 23,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Exception Handling",
      introduction = "Users mistype numbers, files go missing, and networks drop—graceful exception handling keeps apps from crashing abruptly.",
      definition = "An exception is a runtime error object raised when Python encounters an abnormal situation (`ZeroDivisionError`, `ValueError`, `KeyError`, `FileNotFoundError`), which can be intercepted and handled cleanly.",
      detailedExplanation = "Instead of crashing with a red traceback when bad input arrives, exception handling lets you catch specific errors, display friendly feedback, retry, or use a fallback. Python encourages EAFP ('Easier to Ask Forgiveness than Permission'): wrap risky code cleanly and handle specific exception classes rather than blindly catching everything.",
      importantPoints = listOf(
        "SyntaxError happens before runtime; Exceptions happen during execution.",
        "Common exceptions: `ValueError`, `TypeError`, `ZeroDivisionError`, `IndexError`, `KeyError`, `FileNotFoundError`.",
        "Always catch SPECIFIC exception types—avoid bare `except:`."
      ),
      syntax = """# Exception hierarchy basics:
# BaseException -> Exception -> ValueError / TypeError / LookupError""",
      exampleSummary = "Inspect real exceptions safely inside a loop and inspect their class name and message.",
      workingProgram = """tests = [lambda: 10 / 0, lambda: int("abc"), lambda: [1, 2][5]]
for fn in tests:
    try:
        fn()
    except (ZeroDivisionError, ValueError, IndexError) as e:
        print(f"Caught {type(e).__name__}: {e}")""",
      expectedOutput = """Caught ZeroDivisionError: division by zero
Caught ValueError: invalid literal for int() with base 10: 'abc'
Caught IndexError: list index out of range""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("except (ZeroDivisionError, ValueError, IndexError) as e:", "Catches any of the three listed exceptions and binds the object to `e`."),
        PythonLineExplanation("type(e).__name__", "Prints the exact Python exception class name.")
      ),
      realWorldApplications = listOf(
        "Showing user-friendly form validation messages instead of app crashes",
        "Retrying failed HTTP API calls cleanly"
      ),
      commonErrors = listOf(
        "Writing a silent empty `except: pass` that hides real bugs!",
        "Putting `except Exception:` above more specific handlers (which makes specific ones unreachable)."
      ),
      practiceQuestions = listOf(
        "Catch `KeyError` when accessing a missing key in a dictionary.",
        "Check `issubclass(KeyError, LookupError)` and `issubclass(ValueError, Exception)`."
      ),
      mcq = PythonLessonMcq(
        question = "Which exception is raised when executing `int(\"hello\")`?",
        options = listOf("TypeError", "NameError", "ValueError", "KeyError"),
        correctIndex = 2,
        explanation = "Passing a valid `str` type whose *value* cannot parse as an integer raises `ValueError`."
      )
    ),
    PythonLesson(
      id = "py_i_24",
      number = 24,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Try and Except",
      introduction = "`try` and `except` form the safety net around risky operations like user conversion or division.",
      definition = "A `try-except` block runs code in `try:` and transfers control to a matching `except ErrorType:` block if an exception occurs, optionally followed by `else:` when zero errors happened.",
      detailedExplanation = "Notice the full structure: `try:` runs risky code -> `except SomeError as e:` handles failure -> `else:` runs ONLY if `try:` succeeded cleanly with NO exception! Using `else:` keeps non-risky follow-up code out of `try:` so you don't accidentally catch unintended errors.",
      importantPoints = listOf(
        "Multiple `except` clauses handle different error types differently.",
        "`else:` executes strictly when `try:` raises NO exception.",
        "Bind the exception instance via `except ValueError as err:` to log details."
      ),
      syntax = """try:
    num = int(text)
except ValueError:
    print("Invalid number")
else:
    print("Parsed:", num)""",
      exampleSummary = "Parse stdin numbers with full `try / except ValueError / except ZeroDivisionError / else` handling.",
      workingProgram = """def safe_divide(a_str, b_str):
    try:
        a = int(a_str)
        b = int(b_str)
        res = a / b
    except ValueError:
        return "Error: Please enter valid integers."
    except ZeroDivisionError:
        return "Error: Cannot divide by zero."
    else:
        return f"Result = {res}"

print(safe_divide("20", "4"))
print(safe_divide("20", "0"))
print(safe_divide("ten", "2"))""",
      expectedOutput = """Result = 5.0
Error: Cannot divide by zero.
Error: Please enter valid integers.""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("except ValueError:", "Runs when `'ten'` fails integer parsing."),
        PythonLineExplanation("except ZeroDivisionError:", "Runs when dividing by `'0'`."),
        PythonLineExplanation("else:", "Runs only when both conversion and division succeed.")
      ),
      realWorldApplications = listOf(
        "Validating user console inputs in CLI apps without crashing",
        "Graceful JSON parsing (`try: json.loads(...) except json.JSONDecodeError: ...`)"
      ),
      commonErrors = listOf(
        "Wrapping 50 lines in one giant `try` block instead of only the risky line.",
        "Expecting `else:` to run when an exception WAS caught (`else` only runs on zero exceptions!)."
      ),
      practiceQuestions = listOf(
        "Write a safe `get_item(lst, idx)` using `try/except IndexError` returning `None` on bad index.",
        "Test what happens when `try` succeeds with an `else:` block attached."
      ),
      mcq = PythonLessonMcq(
        question = "When does the optional `else:` block attached to a `try-except` execute?",
        options = listOf("Only when an exception occurred", "Only when NO exception occurred in the `try` block", "Always", "Never"),
        correctIndex = 1,
        explanation = "In `try-except-else`, `else:` runs exclusively if the `try:` block completed without raising any exception."
      )
    ),
    PythonLesson(
      id = "py_i_25",
      number = 25,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Finally",
      introduction = "Whether an operation succeeds or crashes halfway through, cleanup tasks—like closing connections or unlocking resources—MUST always run.",
      definition = "The `finally:` block guarantees execution after `try` and `except`, regardless of whether an exception was raised, caught, or even if a `return` occurred!",
      detailedExplanation = "Even if an unhandled exception crashes out of a function or `try` executes `return 10`, Python ALWAYS executes `finally:` before leaving the block. It is the standard mechanism behind cleanup logic (database cursors, locks, temporary timers) alongside `with` context managers.",
      importantPoints = listOf(
        "`finally:` ALWAYS runs—success, caught error, uncaught error, or early `return`.",
        "Full block order: `try` -> `except` -> `else` -> `finally`.",
        "Avoid putting a `return` inside `finally:` because it overrides earlier `return` values or swallows exceptions!"
      ),
      syntax = """try:
    connect()
except ConnectionError:
    print("Failed")
finally:
    disconnect()""",
      exampleSummary = "Demonstrate that `finally` runs both on successful execution and after an error.",
      workingProgram = """def run_task(fail=False):
    print("-> Acquire resource")
    try:
        if fail:
            raise RuntimeError("Task aborted")
        print("   Task completed cleanly")
        return "OK"
    except RuntimeError as e:
        print("   Handled:", e)
        return "RECOVERED"
    finally:
        print("-> Cleanup in finally (ALWAYS runs!)")

print("Call 1 status:", run_task(False))
print("Call 2 status:", run_task(True))""",
      expectedOutput = """-> Acquire resource
   Task completed cleanly
-> Cleanup in finally (ALWAYS runs!)
Call 1 status: OK
-> Acquire resource
   Handled: Task aborted
-> Cleanup in finally (ALWAYS runs!)
Call 2 status: RECOVERED""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("return \"OK\"", "Schedules return value `'OK'`, yet executes `finally:` first before returning!"),
        PythonLineExplanation("finally:", "Guaranteed to execute on both success and exception paths.")
      ),
      realWorldApplications = listOf(
        "Closing database connections, sockets, and file locks cleanly",
        "Logging request duration regardless of endpoint success or failure"
      ),
      commonErrors = listOf(
        "Putting `return` inside `finally:`, silently erasing exceptions!",
        "Cleaning up variables in `finally` that failed to initialize inside `try` before the error."
      ),
      practiceQuestions = listOf(
        "Write a function with `try / return / finally` and observe the print order.",
        "Combine `try / except / else / finally` in one small script."
      ),
      mcq = PythonLessonMcq(
        question = "If `try` contains `return 5` and `finally` prints `'Done'`, what happens?",
        options = listOf("finally is skipped because of return", "'Done' prints BEFORE returning 5", "SyntaxError", "Returns None"),
        correctIndex = 1,
        explanation = "Python ALWAYS executes the `finally:` suite right before actually returning from `try` or `except`."
      )
    ),
    PythonLesson(
      id = "py_i_26",
      number = 26,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Raise Exception",
      introduction = "Sometimes your own function receives impossible values (like a negative bank deposit) and must signal the caller immediately.",
      definition = "The `raise` statement explicitly triggers a built-in or custom exception (`raise ValueError(\"...\")`) to enforce business rules or re-raise errors upward.",
      detailedExplanation = "Fail fast and loudly when invalid state enters a function—silent bad values corrupt databases later. You can raise standard exceptions (`ValueError`, `TypeError`) with descriptive messages, define custom exception classes by inheriting from `Exception`, or write bare `raise` inside an `except` block after logging to let callers know too.",
      importantPoints = listOf(
        "Syntax: `raise ExceptionType(\"clear message\")`.",
        "Custom exceptions simply subclass `Exception`: `class InsufficientFundsError(Exception): pass`.",
        "Bare `raise` inside `except:` re-raises the exact original exception and traceback."
      ),
      syntax = """class AgeError(Exception):
    pass

def set_age(age):
    if age < 0:
        raise AgeError("Age cannot be negative")""",
      exampleSummary = "Create a custom `InsufficientFundsError` exception and trigger it with `raise` on invalid withdrawal.",
      workingProgram = """class InsufficientFundsError(Exception):
    pass

def withdraw(balance, amount):
    if amount <= 0:
        raise ValueError("Withdrawal amount must be positive")
    if amount > balance:
        raise InsufficientFundsError(f"Requested {amount}, available {balance}")
    return balance - amount

for amt in [500, -10, 2000]:
    try:
        left = withdraw(1000, amt)
        print("Withdrew", amt, "| Left:", left)
    except (ValueError, InsufficientFundsError) as err:
        print(f"Blocked ({type(err).__name__}): {err}")""",
      expectedOutput = """Withdrew 500 | Left: 500
Blocked (ValueError): Withdrawal amount must be positive
Blocked (InsufficientFundsError): Requested 2000, available 1000""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("class InsufficientFundsError(Exception): pass", "Defines a meaningful domain exception."),
        PythonLineExplanation("raise ValueError(...)", "Stops function execution and throws a ValueError when amount <= 0.")
      ),
      realWorldApplications = listOf(
        "Enforcing domain invariants in banking, bookings, and API validation layers",
        "Creating clean library-specific exception hierarchies"
      ),
      commonErrors = listOf(
        "Raising strings or integers (`raise \"bad\"`)—Python only allows classes/instances deriving from `BaseException`.",
        "Inheriting from `BaseException` instead of `Exception` for custom errors."
      ),
      practiceQuestions = listOf(
        "Write `validate_pin(pin)` raising `ValueError` if length != 4 or not all digits.",
        "Test catching your custom exception and printing its message."
      ),
      mcq = PythonLessonMcq(
        question = "Which built-in class should custom user-defined exceptions inherit from in Python?",
        options = listOf("Object", "Error", "Exception", "Throwable"),
        correctIndex = 2,
        explanation = "Custom application exceptions should always subclass `Exception`."
      )
    ),
    PythonLesson(
      id = "py_i_27",
      number = 27,
      level = PythonLevel.INTERMEDIATE,
      topicName = "List Comprehension",
      introduction = "One of Python's most beloved features turns 4-line append loops into crystal-clear single expressions.",
      definition = "A list comprehension builds a new list concisely using `[expression for item in iterable if condition]`.",
      detailedExplanation = "Compare `res = []; for x in nums: if x > 0: res.append(x * 2)` against `[x * 2 for x in nums if x > 0]`. It's shorter, easier to scan, and actually runs slightly faster in CPython because it avoids repeated `.append()` method lookups! Keep comprehensions readable—avoid nesting more than two `for` clauses.",
      importantPoints = listOf(
        "Filter only: `[x for x in items if cond]` (if goes at end).",
        "Transform both cases (if/else): `[a if cond else b for x in items]` (before `for`).",
        "Nested comprehension can flatten 2D lists: `[v for row in grid for v in row]`."
      ),
      syntax = """squares = [n * n for n in range(1, 6)]
evens = [n for n in range(10) if n % 2 == 0]""",
      exampleSummary = "Build filtered, conditional-mapped, and flattened lists using comprehensions.",
      workingProgram = """nums = [1, 2, 3, 4, 5, 6]
even_squares = [n * n for n in nums if n % 2 == 0]
labels = ["Even" if n % 2 == 0 else "Odd" for n in range(1, 5)]
matrix = [[1, 2], [3, 4]]
flat = [val for row in matrix for val in row]

print("Even squares:", even_squares)
print("Labels:", labels)
print("Flattened:", flat)""",
      expectedOutput = """Even squares: [4, 16, 36]
Labels: ['Odd', 'Even', 'Odd', 'Even']
Flattened: [1, 2, 3, 4]""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("[n * n for n in nums if n % 2 == 0]", "Filters even values first, then squares them."),
        PythonLineExplanation("[\"Even\" if n % 2 == 0 else \"Odd\" for n in range(1, 5)]", "Maps every element using a ternary expression before `for`."),
        PythonLineExplanation("[val for row in matrix for val in row]", "Flattens 2D list left-to-right outer loop then inner loop.")
      ),
      realWorldApplications = listOf(
        "Cleaning lists of API usernames (`[u.strip().lower() for u in users]`)",
        "Extracting matching records cleanly in one line"
      ),
      commonErrors = listOf(
        "Putting `if ... else` at the END after `for` -> SyntaxError (`if` only at end; `if-else` before `for`).",
        "Writing overly dense 3-level nested comprehensions that nobody can read."
      ),
      practiceQuestions = listOf(
        "Extract lengths of each word in `\"Learn Python in Pbrain\".split()`.",
        "Build a list of all multiples of 3 or 5 below 20 using a list comprehension."
      ),
      mcq = PythonLessonMcq(
        question = "What does `[x * 2 for x in [1, 2, 3, 4] if x > 2]` evaluate to?",
        options = listOf("[2, 4]", "[6, 8]", "[3, 4]", "[2, 4, 6, 8]"),
        correctIndex = 1,
        explanation = "Filtering `x > 2` selects `[3, 4]`, and multiplying by 2 produces `[6, 8]`."
      )
    ),
    PythonLesson(
      id = "py_i_28",
      number = 28,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Dictionary Comprehension",
      introduction = "Just like list comprehensions construct lists cleanly, dictionary comprehensions construct dicts in a single expressive line.",
      definition = "A dictionary comprehension builds a new `dict` dynamically using `{key_expr: value_expr for item in iterable if condition}`.",
      detailedExplanation = "Dictionary comprehensions excel at inverting keys and values (`{v: k for k, v in d.items()}`), filtering high scorers from a score map, or building lookup tables from keys (`{w: len(w) for w in words}`). You can also build `set` comprehensions with `{expr for x in items}` (no colon `:`!).",
      importantPoints = listOf(
        "Requires `key: val` pair before `for`.",
        "Supports filtering `if` at the end just like list comprehensions.",
        "Great for inverting bijective maps and filtering API configs."
      ),
      syntax = """word_len = {w: len(w) for w in ["cat", "python"]}""",
      exampleSummary = "Build a square map, filter passing students, and invert a language-code dictionary.",
      workingProgram = """scores = {"Asha": 92, "Ravi": 45, "Neha": 84, "Om": 38}
passed = {name: s for name, s in scores.items() if s >= 50}
print("Passed:", passed)

codes = {"py": "Python", "cpp": "C++"}
inverted = {v: k for k, v in codes.items()}
print("Inverted:", inverted)""",
      expectedOutput = """Passed: {'Asha': 92, 'Neha': 84}
Inverted: {'Python': 'py', 'C++': 'cpp'}""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("{name: s for name, s in scores.items() if s >= 50}", "Keeps only entries with score >= 50."),
        PythonLineExplanation("{v: k for k, v in codes.items()}", "Swaps every key and value into a fresh dict.")
      ),
      realWorldApplications = listOf(
        "Indexing database rows by ID: `{user.id: user for user in users}`",
        "Filtering out `None` keys before sending JSON requests"
      ),
      commonErrors = listOf(
        "Forgetting `.items()` when looping over a dictionary (`for k, v in d:` fails with ValueError!).",
        "Forgetting `: val` accidentally creates a `set` comprehension instead of a `dict`!"
      ),
      practiceQuestions = listOf(
        "Create `{n: n**3 for n in range(1, 6)}`.",
        "Convert all keys of `{\"Name\": \"Ali\", \"City\": \"Pune\"}` to lowercase using a dict comprehension."
      ),
      mcq = PythonLessonMcq(
        question = "What does `{x: x * x for x in [2, 3, 4]}` produce?",
        options = listOf("[4, 9, 16]", "{4, 9, 16}", "{2: 4, 3: 9, 4: 16}", "SyntaxError"),
        correctIndex = 2,
        explanation = "The `key: value` form inside `{...}` creates a dictionary mapping `2->4, 3->9, 4->16`."
      )
    ),
    PythonLesson(
      id = "py_i_29",
      number = 29,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Iterators",
      introduction = "Have you noticed that `for x in ...` works smoothly on lists, strings, dicts, sets, AND open files? Iterators are the unifying protocol behind them all.",
      definition = "An iterator is an object implementing the iterator protocol (`__iter__()` returning itself and `__next__()` returning the next element or raising `StopIteration` when exhausted).",
      detailedExplanation = "Distinguish Iterable vs Iterator: a `list` is an *iterable* (you can call `iter(lst)` to get a fresh iterator and loop over it multiple times). An *iterator* maintains state as it yields items one at a time via `next(it)` until it raises `StopIteration`. Every Python `for` loop silently calls `iter()` once and calls `next()` repeatedly until `StopIteration`!",
      importantPoints = listOf(
        "`iter(obj)` obtains an iterator from any iterable.",
        "`next(it)` fetches the next item; `next(it, default)` avoids `StopIteration`.",
        "Custom iterators define `__iter__(self)` and `__next__(self)`.",
        "Once exhausted, an iterator yields no more elements unless recreated."
      ),
      syntax = """it = iter([10, 20, 30])
print(next(it))  # 10
print(next(it))  # 20""",
      exampleSummary = "Step through a list manually with `iter()`/`next()` and write a custom Countdown iterator class.",
      workingProgram = """class Countdown:
    def __init__(self, start):
        self.curr = start
    def __iter__(self):
        return self
    def __next__(self):
        if self.curr <= 0:
            raise StopIteration
        val = self.curr
        self.curr -= 1
        return val

print("Manual:", list(Countdown(4)))
it = iter(["A", "B"])
print("next 1:", next(it), "| next 2:", next(it), "| fallback:", next(it, "END"))""",
      expectedOutput = """Manual: [4, 3, 2, 1]
next 1: A | next 2: B | fallback: END""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("__iter__(self): return self", "Returns self so `for` or `list()` can iterate over `Countdown`."),
        PythonLineExplanation("raise StopIteration", "Signals Python cleanly that no more items remain."),
        PythonLineExplanation("next(it, \"END\")", "Returns fallback `\"END\"` safely instead of raising `StopIteration`.")
      ),
      realWorldApplications = listOf(
        "Streaming paginated API responses lazily page by page",
        "Reading multi-gigabyte datasets without loading everything into memory"
      ),
      commonErrors = listOf(
        "Calling `next(my_list)` directly without `iter(my_list)` raises `TypeError: 'list' object is not an iterator`.",
        "Forgetting to raise `StopIteration` inside `__next__` causes infinite looping."
      ),
      practiceQuestions = listOf(
        "Build a custom `EvenRange(limit)` iterator class yielding 2, 4, ..., limit.",
        "Call `iter()` and `next()` manually on string `\"Hi\"`."
      ),
      mcq = PythonLessonMcq(
        question = "Which exception does an iterator raise when all elements have been yielded?",
        options = listOf("IndexError", "EndOfLoopError", "StopIteration", "EOFError"),
        correctIndex = 2,
        explanation = "Python's iterator protocol uses `StopIteration` from `__next__()` to signal completion."
      )
    ),
    PythonLesson(
      id = "py_i_30",
      number = 30,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Generators",
      introduction = "Writing full `__iter__` and `__next__` classes is verbose—generators let you create lazy iterators in 3 clean lines using `yield`.",
      definition = "A generator is a special function using `yield` instead of `return` (or a generator expression `(...)`) that pauses execution after each yielded value and resumes cleanly on the next request.",
      detailedExplanation = "When you call a generator function, it doesn't run immediately—it returns a generator iterator! Each call to `next()` runs until the next `yield`, saves local variables automatically, emits the value, and pauses. This makes generators compute infinite sequences or massive streams using O(1) memory! Generator expressions `(x*x for x in range(1000000))` use `()` instead of `[]`.",
      importantPoints = listOf(
        "`yield` pauses the function and saves state; `return` finishes permanently.",
        "Lazy evaluation: values are produced strictly on demand—O(1) memory!",
        "Generator expression syntax: `(expr for x in iterable)`."
      ),
      syntax = """def count_up(n):
    i = 1
    while i <= n:
        yield i
        i += 1""",
      exampleSummary = "Create a lazy Fibonacci generator function and compare generator expressions with `sum()`.",
      workingProgram = """def fib_gen(limit):
    a, b = 0, 1
    for _ in range(limit):
        yield a
        a, b = b, a + b

print("First 7 Fibs:", list(fib_gen(7)))
total_sq = sum(x * x for x in range(1, 6))
print("Sum of squares via generator expr:", total_sq)""",
      expectedOutput = """First 7 Fibs: [0, 1, 1, 2, 3, 5, 8]
Sum of squares via generator expr: 55""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("yield a", "Emits current Fibonacci number and pauses `a, b` state until next request."),
        PythonLineExplanation("sum(x * x for x in range(1, 6))", "Computes sum lazily without creating an intermediate list.")
      ),
      realWorldApplications = listOf(
        "Streaming database query chunks and log processing pipelines",
        "Building Keras/PyTorch lazy data batch loaders"
      ),
      commonErrors = listOf(
        "Expecting `len(my_gen)` to work—generators don't know their length upfront.",
        "Reusing an already-consumed generator without calling the generator function again."
      ),
      practiceQuestions = listOf(
        "Write a generator `squares_upto(n)` yielding `1, 4, 9, ...` up to `n*n`.",
        "Use a generator expression inside `max(...)` to find the longest word in a sentence."
      ),
      mcq = PythonLessonMcq(
        question = "Which keyword turns a Python function into a lazy generator?",
        options = listOf("async", "return", "yield", "emit"),
        correctIndex = 2,
        explanation = "Using `yield` inside a function returns a lazy generator iterator whose state pauses between yields."
      )
    ),
    PythonLesson(
      id = "py_i_31",
      number = 31,
      level = PythonLevel.INTERMEDIATE,
      topicName = "Decorators",
      introduction = "Want to add timing logs, caching, or login checks to 20 functions without editing inside each function?",
      definition = "A decorator is a higher-order function that takes another function, wraps extra behavior before/after calling it, and returns the wrapped function—applied concisely with `@decorator_name`.",
      detailedExplanation = "Because functions are objects in Python, one function can accept and return another! Writing `@my_decorator` right above `def hello():` is exact syntactic sugar for `hello = my_decorator(hello)`. Always accept `*args, **kwargs` inside `wrapper` so the decorator works on any function signature, and apply `@functools.wraps(func)` to preserve the original function's `__name__` and docstring.",
      importantPoints = listOf(
        "`@dec` above `def f()` means `f = dec(f)`.",
        "Always use `*args, **kwargs` inside the inner `wrapper`.",
        "`@functools.wraps(func)` preserves metadata (`__name__`, `__doc__`).",
        "Built-in examples: `@staticmethod`, `@classmethod`, `@property`, `@lru_cache`."
      ),
      syntax = """from functools import wraps

def log_call(fn):
    @wraps(fn)
    def wrapper(*args, **kwargs):
        print("Calling", fn.__name__)
        return fn(*args, **kwargs)
    return wrapper""",
      exampleSummary = "Build an execution logger decorator using `@wraps` and apply it with `@log_call`.",
      workingProgram = """from functools import wraps

def uppercase_result(fn):
    @wraps(fn)
    def wrapper(*args, **kwargs):
        result = fn(*args, **kwargs)
        return result.upper()
    return wrapper

@uppercase_result
def greet(name):
    \"\"\"Build greeting.\"\"\"
    return f"hello, {name}!"

print(greet("pbrain"))
print("Preserved name:", greet.__name__)""",
      expectedOutput = """HELLO, PBRAIN!
Preserved name: greet""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("@uppercase_result", "Wraps `greet` automatically at definition time."),
        PythonLineExplanation("@wraps(fn)", "Copies `__name__` and `__doc__` from `greet` onto `wrapper`."),
        PythonLineExplanation("return result.upper()", "Transforms original output `'hello, pbrain!'` to uppercase.")
      ),
      realWorldApplications = listOf(
        "Flask/FastAPI route registration (`@app.get('/users')`), `@login_required` auth guards",
        "Performance timing, retry wrappers, and `@lru_cache` memoization"
      ),
      commonErrors = listOf(
        "Forgetting to `return fn(*args, **kwargs)` inside `wrapper`, making decorated functions silently return `None`!",
        "Writing `@decorator()` with parentheses vs `@decorator` without parentheses."
      ),
      practiceQuestions = listOf(
        "Write a `@double_return` decorator that doubles any integer returned by a function.",
        "Verify what `greet.__name__` prints if you remove `@wraps(fn)`."
      ),
      mcq = PythonLessonMcq(
        question = "In Python, writing `@timer` directly above `def compute():` is equivalent to:",
        options = listOf("compute = timer()", "compute = timer(compute)", "timer = compute(timer)", "Calling timer() after compute runs"),
        correctIndex = 1,
        explanation = "`@decorator` passes the function `compute` to `decorator` and rebinds `compute` to the returned wrapper."
      )
    )
  )
}
