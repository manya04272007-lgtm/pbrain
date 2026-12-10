package com.example.data

import com.example.model.PythonLesson
import com.example.model.PythonLessonMcq
import com.example.model.PythonLevel
import com.example.model.PythonLineExplanation

object PythonLessonsBeginnerPart1 {
  val lessons: List<PythonLesson> = listOf(
    PythonLesson(
      id = "py_b_01",
      number = 1,
      level = PythonLevel.BEGINNER,
      topicName = "Introduction to Python",
      introduction = "Python is one of the world's most popular programming languages because it feels friendly, clear, and practical from day one.",
      definition = "Python is a high-level, interpreted, general-purpose programming language that emphasizes code readability through clean indentation and expressive English-like syntax.",
      detailedExplanation = "Unlike lower-level languages where you manually manage memory bytes and write long boilerplate wrappers just to print a greeting, Python handles memory automatically and lets you solve problems in fewer lines. You can run a single line in an interactive prompt or organize large applications into modules and classes. Python works everywhere: web backends, automation scripts, data analytics, and modern AI systems.",
      importantPoints = listOf(
        "Python is dynamically typed—variables figure out their type automatically.",
        "Code blocks use indentation (usually 4 spaces) rather than `{ }` braces.",
        "No semicolons are needed at the end of statements.",
        "Python ships with a huge 'Batteries Included' standard library."
      ),
      syntax = """# Display text on the screen
print("Message")

# Store a value in a variable
name = "Pbrain"
print("Welcome to", name)""",
      exampleSummary = "Print a friendly welcome message and store your learning track in variables.",
      workingProgram = """language = "Python"
year = 1991
print("Learning", language, "in Pbrain!")
print("First released in:", year)""",
      expectedOutput = """Learning Python in Pbrain!
First released in: 1991""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("language = \"Python\"", "Creates a string variable named language holding \"Python\"."),
        PythonLineExplanation("year = 1991", "Creates an integer variable named year holding 1991."),
        PythonLineExplanation("print(\"Learning\", language, \"in Pbrain!\")", "Prints comma-separated values separated by spaces automatically."),
        PythonLineExplanation("print(\"First released in:\", year)", "Prints text followed by the integer variable.")
      ),
      realWorldApplications = listOf(
        "Training AI and machine learning models",
        "Automating repetitive office spreadsheets and file cleanup",
        "Powering web servers and REST APIs"
      ),
      commonErrors = listOf(
        "Writing Print() with a capital P—Python keywords and built-ins are case-sensitive.",
        "Forgetting matching quotes around text strings."
      ),
      practiceQuestions = listOf(
        "Print your full name and favorite subject on two separate lines.",
        "Store two numbers in variables and print their sum."
      ),
      mcq = PythonLessonMcq(
        question = "How does Python group statements inside an if block or function?",
        options = listOf("Curly braces { }", "Consistent indentation (spaces)", "begin and end keywords", "Semicolons ;"),
        correctIndex = 1,
        explanation = "Python uses indentation (standard 4 spaces) to define code blocks instead of curly braces."
      )
    ),
    PythonLesson(
      id = "py_b_02",
      number = 2,
      level = PythonLevel.BEGINNER,
      topicName = "History of Python",
      introduction = "Knowing Python's story helps you understand why the language prioritizes human readability and community simplicity.",
      definition = "Python was conceived in December 1989 by Guido van Rossum at CWI in the Netherlands and first publicly released in February 1991.",
      detailedExplanation = "In the late 1980s, Guido van Rossum worked on the distributed Amoeba OS and felt frustrated switching between C (too verbose for quick scripts) and Unix shell scripts (too limited for larger logic). Drawing inspiration from the ABC teaching language, he built Python in 1989 and shared version 0.9.0 in 1991. Python 1.0 arrived in 1994, Python 2.0 added list comprehensions and garbage collection in 2000, and Python 3.0 launched in 2008 to modernize strings into Unicode and make `print()` a clean function.",
      importantPoints = listOf(
        "Creator: Guido van Rossum (nicknamed Python's BDFL for decades).",
        "Started in December 1989; first public release in 1991.",
        "Named after the comedy series 'Monty Python's Flying Circus'.",
        "Python 2 reached End of Life in 2020; Python 3 is the modern standard."
      ),
      syntax = """import sys
print("Running Python version:", sys.version.split()[0])""",
      exampleSummary = "Inspect the live Python interpreter version and key historical milestones.",
      workingProgram = """milestones = [
    (1989, "Guido started development"),
    (1991, "Python 0.9.0 released"),
    (2000, "Python 2.0 released"),
    (2008, "Python 3.0 released")
]
for yr, event in milestones:
    print(f"{yr}: {event}")""",
      expectedOutput = """1989: Guido started development
1991: Python 0.9.0 released
2000: Python 2.0 released
2008: Python 3.0 released""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("milestones = [...]", "Stores (year, description) tuples inside a list."),
        PythonLineExplanation("for yr, event in milestones:", "Unpacks each pair of values one by one."),
        PythonLineExplanation("print(f\"{yr}: {event}\")", "Uses an f-string to format each year and milestone neatly.")
      ),
      realWorldApplications = listOf(
        "Maintaining legacy enterprise migrations from Python 2 to Python 3",
        "Checking runtime Python versions in deployment scripts via sys.version_info"
      ),
      commonErrors = listOf(
        "Using old Python 2 syntax like `print \"hi\"` without parentheses in Python 3.",
        "Using deprecated `raw_input()` instead of Python 3 `input()`."
      ),
      practiceQuestions = listOf(
        "Write a script that prints your current Python major and minor version using `sys.version_info`.",
        "List two differences between Python 2 and Python 3."
      ),
      mcq = PythonLessonMcq(
        question = "Who created Python and in which year did development begin?",
        options = listOf("Dennis Ritchie in 1972", "Guido van Rossum in 1989", "Bjarne Stroustrup in 1979", "James Gosling in 1995"),
        correctIndex = 1,
        explanation = "Guido van Rossum started developing Python in December 1989 and released it in 1991."
      )
    ),
    PythonLesson(
      id = "py_b_03",
      number = 3,
      level = PythonLevel.BEGINNER,
      topicName = "Features of Python",
      introduction = "Python's feature set makes it effortless for beginners while still powerful enough for top tech companies.",
      definition = "Key Python features include readability, dynamic typing, interpreted execution, automatic garbage collection, cross-platform portability, and rich standard & third-party libraries.",
      detailedExplanation = "When you write Python, you get high-level built-in types like arbitrary-precision integers (integers never overflow!), dynamic lists, fast hash-based dictionaries, and slicing. Because Python is interpreted and garbage-collected, you never deal with manual `malloc`/`free` crashes. It also supports procedural, object-oriented, and functional programming styles inside the same project.",
      importantPoints = listOf(
        "Arbitrary-precision ints: `2 ** 100` works natively without overflow.",
        "Expressive: Fewer lines mean fewer bugs and faster reading.",
        "Extensible: Speed-critical C/C++ libraries plug straight into Python.",
        "Free, open source, and supported on Linux, macOS, Windows, and Android."
      ),
      syntax = """# Arbitrary-precision integer + concise list comprehension
big_num = 2 ** 64
squares = [x * x for x in range(1, 6)]
print(big_num)
print(squares)""",
      exampleSummary = "Demonstrate Python's overflow-free integers, dynamic typing, and concise syntax.",
      workingProgram = """x = 100
print("Type initially:", type(x).__name__)
x = "Now a string"
print("Type dynamically changed:", type(x).__name__)
print("2^50 =", 2 ** 50)
print("Clean squares:", [n * n for n in range(1, 6)])""",
      expectedOutput = """Type initially: int
Type dynamically changed: str
2^50 = 1125899906842624
Clean squares: [1, 4, 9, 16, 25]""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("x = 100", "Assigns an integer object to x."),
        PythonLineExplanation("type(x).__name__", "Inspects the runtime class name of the value referenced by x."),
        PythonLineExplanation("x = \"Now a string\"", "Rebinds x dynamically to a str object without declaring a new type."),
        PythonLineExplanation("2 ** 50", "Computes 2 raised to power 50 accurately without integer overflow.")
      ),
      realWorldApplications = listOf(
        "Rapid startup prototyping and MVP development",
        "Scientific computation requiring huge integers and clean matrix math"
      ),
      commonErrors = listOf(
        "Assuming dynamic typing means Python has no types—every object is strongly typed at runtime.",
        "Mixing incompatible types like `\"Age: \" + 20` without `str(20)`."
      ),
      practiceQuestions = listOf(
        "Compute `3 ** 40` and check the types of `10`, `10.5`, and `'10'` using `type()`.",
        "Try concatenating a string and number safely using an f-string."
      ),
      mcq = PythonLessonMcq(
        question = "Which statement best describes Python's type system?",
        options = listOf("Statically typed and compiled", "Dynamically and strongly typed", "Untyped assembly", "Requires explicit int/str declarations"),
        correctIndex = 1,
        explanation = "Python resolves types at runtime (dynamic) and enforces strict type rules on operations (strong)."
      )
    ),
    PythonLesson(
      id = "py_b_04",
      number = 4,
      level = PythonLevel.BEGINNER,
      topicName = "Python Installation",
      introduction = "Before writing scripts locally on your computer, you install the official Python distribution and configure PATH.",
      definition = "Installing Python sets up the CPython interpreter, standard library modules, IDLE editor, and the `pip` package manager on your operating system.",
      detailedExplanation = "On Windows, download the installer from python.org and check 'Add python.exe to PATH' so you can run `python` from Command Prompt or PowerShell anywhere. On macOS, use the official pkg installer or Homebrew (`brew install python3`). On Ubuntu/Debian Linux, Python 3 is usually pre-installed or installed via `sudo apt install python3 python3-pip`. You can verify your environment anytime via `sys` and `platform` modules.",
      importantPoints = listOf(
        "Check 'Add python.exe to PATH' on Windows installation.",
        "Use `python3` on macOS/Linux if `python` points elsewhere.",
        "`pip` is Python's built-in tool to install third-party libraries.",
        "Always check `python --version` in your terminal to confirm setup."
      ),
      syntax = """# Terminal commands (run in cmd / bash / zsh)
# python --version
# python3 --version
# pip --version""",
      exampleSummary = "Inspect OS platform and Python executable environment directly from code.",
      workingProgram = """import platform
import sys

print("OS Platform:", platform.system())
print("Python Implementation:", platform.python_implementation())
print("Version:", sys.version_info.major, sys.version_info.minor, sep=".")""",
      expectedOutput = """OS Platform: Linux
Python Implementation: CPython
Version: 3.14""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("import platform", "Loads standard module containing OS and runtime metadata."),
        PythonLineExplanation("platform.python_implementation()", "Returns the interpreter engine name (usually CPython)."),
        PythonLineExplanation("sys.version_info.major", "Reads major version number 3.")
      ),
      realWorldApplications = listOf(
        "Verifying production Docker container runtime versions before deploying an app",
        "Writing OS-aware setup automation scripts"
      ),
      commonErrors = listOf(
        "Forgetting to check 'Add Python to PATH' on Windows, causing `'python' is not recognized`.",
        "Running scripts with an outdated Python 2 binary instead of `python3`."
      ),
      practiceQuestions = listOf(
        "Print the current `platform.machine()` architecture and `sys.maxsize`.",
        "Explain why checking 'Add Python to PATH' matters on Windows."
      ),
      mcq = PythonLessonMcq(
        question = "Which package manager is bundled with Python to install external libraries?",
        options = listOf("npm", "pip", "maven", "cargo"),
        correctIndex = 1,
        explanation = "`pip` (Pip Installs Packages) is Python's standard package installer."
      )
    ),
    PythonLesson(
      id = "py_b_05",
      number = 5,
      level = PythonLevel.BEGINNER,
      topicName = "Python IDEs",
      introduction = "Choosing the right code editor boosts your productivity with autocomplete, linting, and instant debugging.",
      definition = "An IDE (Integrated Development Environment) is software that combines a code editor, syntax highlighting, debugger, and terminal into one workspace for writing Python.",
      detailedExplanation = "Beginners often start with IDLE (bundled free with Python) because it opens an interactive shell and simple `.py` editor immediately. As projects grow, VS Code with Microsoft's Python extension gives lightweight speed, linting, and Git support. PyCharm offers deep refactoring for large Django/FastAPI apps, while Jupyter Notebook lets data scientists mix live code cells, tables, and charts interactively.",
      importantPoints = listOf(
        "IDLE: Ships with Python—great for beginners testing small snippets.",
        "VS Code: Fast, free, popular for web, automation, and AI.",
        "PyCharm: Full-featured Python IDE with smart code inspection.",
        "Jupyter Notebook: Cell-by-cell execution built for Data Science & ML."
      ),
      syntax = """# Good IDE habit: write clean docstrings & clear prints
def greet_user(name: str) -> str:
    \"\"\"Return a personalized welcome message.\"\"\"
    return f"Hello from your IDE, {name}!\"""",
      exampleSummary = "Use type annotations and docstrings that modern IDEs inspect to give smart tooltips.",
      workingProgram = """def greet_user(name: str) -> str:
    \"\"\"Return a formatted Pbrain welcome string.\"\"\"
    return f"Welcome to Pbrain, {name}!"

print(greet_user("Aarav"))
print("Docstring:", greet_user.__doc__)""",
      expectedOutput = """Welcome to Pbrain, Aarav!
Docstring: Return a formatted Pbrain welcome string.""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("def greet_user(name: str) -> str:", "Defines a function with parameter and return type hints for IDE autocomplete."),
        PythonLineExplanation("\"\"\"Return a formatted...\"\"\"", "Docstring stored in `__doc__` and displayed on hover in IDEs."),
        PythonLineExplanation("print(greet_user.__doc__)", "Reads the function's documentation string at runtime.")
      ),
      realWorldApplications = listOf(
        "Catching typo bugs early using VS Code Pylance type checking",
        "Exploring CSV data visually in Jupyter Notebooks"
      ),
      commonErrors = listOf(
        "Running a file in an IDE without saving `.py` changes first.",
        "Selecting the wrong Python interpreter path inside VS Code or PyCharm."
      ),
      practiceQuestions = listOf(
        "Write a function `square(n: int) -> int` with a helpful docstring and print `square.__doc__`.",
        "Compare when you would choose Jupyter Notebook vs PyCharm."
      ),
      mcq = PythonLessonMcq(
        question = "Which Python environment executes code in interactive cells alongside charts and markdown notes?",
        options = listOf("Jupyter Notebook", "Notepad", "GCC", "cmd.exe"),
        correctIndex = 0,
        explanation = "Jupyter Notebook lets you run interactive code cells and inspect tables/plots inline."
      )
    ),
    PythonLesson(
      id = "py_b_06",
      number = 6,
      level = PythonLevel.BEGINNER,
      topicName = "Python Interpreter",
      introduction = "Have you ever wondered how Python turns plain text lines into actions inside the CPU?",
      definition = "The Python interpreter is the program (commonly CPython) that parses source code into bytecode (`.pyc`) and executes it inside the Python Virtual Machine (PVM).",
      detailedExplanation = "When you run `python app.py`, CPython reads your `.py` text, checks syntax, compiles it silently into compact bytecode instructions, and runs those instructions step-by-step on the PVM. You can inspect real bytecode using Python's built-in `dis` (disassembler) module! Because bytecode runs one statement at a time, syntax or runtime errors report exact line numbers immediately.",
      importantPoints = listOf(
        "Source code `.py` -> Bytecode `.pyc` (cached in `__pycache__`) -> PVM execution.",
        "Interactive mode (REPL: Read-Eval-Print Loop) runs one expression at a time.",
        "Script mode runs an entire `.py` file top-to-bottom.",
        "`dis.dis(func)` reveals the exact bytecode steps the interpreter runs."
      ),
      syntax = """import dis
def add(a, b):
    return a + b
# dis.dis(add) prints bytecode instructions""",
      exampleSummary = "Compile an expression string with `compile()` and inspect how the interpreter runs `add(3, 4)`.",
      workingProgram = """def multiply(a, b):
    return a * b

code_obj = compile("x = 10 + 5", "<string>", "exec")
ns = {}
exec(code_obj, ns)
print("Evaluated x:", ns["x"])
print("Bytecode instruction count:", len(multiply.__code__.co_code))""",
      expectedOutput = """Evaluated x: 15
Bytecode instruction count: 14""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("compile(\"x = 10 + 5\", \"<string>\", \"exec\")", "Compiles source text into an internal Python code object."),
        PythonLineExplanation("exec(code_obj, ns)", "Executes the compiled bytecode inside namespace dictionary `ns`."),
        PythonLineExplanation("multiply.__code__.co_code", "Accesses raw bytecode bytes generated by CPython for `multiply`.")
      ),
      realWorldApplications = listOf(
        "Profiling hot Python loops by understanding bytecode overhead",
        "Interactive debugging in REPL shells on production servers"
      ),
      commonErrors = listOf(
        "Leaving broken syntax anywhere in a `.py` file—the compiler checks syntax before line 1 executes.",
        "Misusing `eval()`/`exec()` on untrusted user strings (security risk)."
      ),
      practiceQuestions = listOf(
        "Use `compile('ans = 7 * 8', '<demo>', 'exec')` and `exec` to print `ans`.",
        "Explain the difference between a `.py` source file and `__pycache__/*.pyc`."
      ),
      mcq = PythonLessonMcq(
        question = "What intermediate representation does CPython convert your `.py` code into before executing on the PVM?",
        options = listOf("HTML", "Bytecode", "SQL", "ARM assembly only"),
        correctIndex = 1,
        explanation = "CPython compiles `.py` files into platform-independent bytecode executed by the Python Virtual Machine."
      )
    ),
    PythonLesson(
      id = "py_b_07",
      number = 7,
      level = PythonLevel.BEGINNER,
      topicName = "First Python Program",
      introduction = "Writing your first program proves your environment works and teaches Python's simplest input-output flow.",
      definition = "A minimal Python program requires just a single call to `print(...)` with no `main()` boilerplate or header imports required.",
      detailedExplanation = "In C or Java, printing one line requires headers/classes and a `main` function. In Python, a single line like `print(\"Hello, World!\")` is a complete runnable program. You can pass multiple items separated by commas to `print()`, customize the separator with `sep=`, or change the line ending with `end=`.",
      importantPoints = listOf(
        "`print()` displays output to standard output (stdout) and adds a newline by default.",
        "`sep=\"-\"` changes the separator between comma-separated arguments.",
        "`end=\" \"` keeps the next `print()` on the same line.",
        "Python files always end with the `.py` extension."
      ),
      syntax = """print("Hello, World!")
print("Pbrain", "Python", sep=" - ")""",
      exampleSummary = "Print a classic greeting and customize separators and line endings.",
      workingProgram = """print("Hello, World!")
print("Welcome", "to", "Pbrain", sep=" -> ")
print("Loading...", end=" ")
print("Ready!")""",
      expectedOutput = """Hello, World!
Welcome -> to -> Pbrain
Loading... Ready!""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("print(\"Hello, World!\")", "Outputs Hello, World! followed by a newline."),
        PythonLineExplanation("sep=\" -> \"", "Places ` -> ` between every item instead of a single space."),
        PythonLineExplanation("end=\" \"", "Replaces the trailing newline with a space so `Ready!` appears on the same line.")
      ),
      realWorldApplications = listOf(
        "Printing quick diagnostic status messages in CLI scripts",
        "Formatting structured CSV-like rows quickly using `sep=\",\"`"
      ),
      commonErrors = listOf(
        "Forgetting closing parenthesis or closing quotation mark.",
        "Leading accidental space before `print(...)` causing an `IndentationError`."
      ),
      practiceQuestions = listOf(
        "Print `2025-08-15` using three numbers (`2025`, `8`, `15` formatted or `2025`, `'08'`, `15`) and `sep=\"-\"`.",
        "Print three words on one line using three separate `print()` statements."
      ),
      mcq = PythonLessonMcq(
        question = "Which `print()` keyword argument prevents moving to a new line after printing?",
        options = listOf("stop=\"\"", "end=\"\"", "break=True", "newline=False"),
        correctIndex = 1,
        explanation = "Passing `end=\"\"` or `end=\" \"` replaces the default `\\n` newline ending."
      )
    ),
    PythonLesson(
      id = "py_b_08",
      number = 8,
      level = PythonLevel.BEGINNER,
      topicName = "Python Syntax",
      introduction = "Python syntax reads cleanly because indentation, colons, and line structure follow a few consistent rules.",
      definition = "Python syntax defines how statements, indentation blocks, colons (`:`), and multi-line expressions must be structured so the interpreter understands your code.",
      detailedExplanation = "Three golden syntax rules govern almost all Python code: (1) One statement per line (no semicolons needed); (2) Compound headers like `if`, `for`, `while`, `def`, and `class` end with a colon `:`; (3) Every line inside a block must be indented by the exact same amount (PEP 8 recommends 4 spaces). Breaking alignment causes `IndentationError`.",
      importantPoints = listOf(
        "Use 4 spaces per indentation level—avoid mixing tabs and spaces.",
        "A colon `:` signals that an indented block follows on the next line.",
        "Expressions inside `()`, `[]`, or `{}` can span multiple lines without `\\`.",
        "Python identifiers and keywords are strictly case-sensitive."
      ),
      syntax = """if condition:
    statement_inside_block()
statement_outside_block()""",
      exampleSummary = "Compare indented block statements vs top-level statements and multi-line expressions.",
      workingProgram = """score = 88
if score >= 80:
    print("Block line 1: Great job!")
    print("Block line 2: Distinction")
print("Always runs outside the if block.")

total = (
    10 + 20 +
    30 + 40
)
print("Multi-line total:", total)""",
      expectedOutput = """Block line 1: Great job!
Block line 2: Distinction
Always runs outside the if block.
Multi-line total: 100""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("if score >= 80:", "Colon starts a conditional suite."),
        PythonLineExplanation("    print(\"Block line 1...\")", "Indented 4 spaces—runs only when condition is True."),
        PythonLineExplanation("print(\"Always runs...\")", "Zero indentation returns execution to outer level."),
        PythonLineExplanation("total = (...)", "Parentheses allow clean multi-line addition.")
      ),
      realWorldApplications = listOf(
        "Following PEP 8 clean code standards in collaborative GitHub repositories",
        "Writing readable multi-line queries or configurations inside `()`"
      ),
      commonErrors = listOf(
        "IndentationError: using 2 spaces on one line and 4 spaces on the next inside the same block.",
        "SyntaxError: forgetting the trailing `:` on `if`, `for`, or `def`."
      ),
      practiceQuestions = listOf(
        "Fix an `if` block where two lines inside have mismatched indentation.",
        "Compute the sum of 5 numbers spread across 3 lines inside parentheses."
      ),
      mcq = PythonLessonMcq(
        question = "What error does Python raise if two lines inside the same `if` block have uneven leading spaces?",
        options = listOf("ValueError", "IndentationError", "TypeError", "NameError"),
        correctIndex = 1,
        explanation = "Mismatched block indentation always produces an `IndentationError` before the program runs."
      )
    ),
    PythonLesson(
      id = "py_b_09",
      number = 9,
      level = PythonLevel.BEGINNER,
      topicName = "Comments",
      introduction = "Good code explains what it does; helpful comments explain WHY a decision was made.",
      definition = "Comments are human-readable notes inside Python code that start with `#` and are completely ignored by the Python interpreter.",
      detailedExplanation = "Single-line and inline comments begin with the hash symbol `#`. Everything after `#` until the end of that line is skipped at runtime. For documentation on modules, functions, or classes, Python uses triple-quoted strings (`\"\"\"...\"\"\"`) called docstrings as the first statement of the definition.",
      importantPoints = listOf(
        "`#` starts a single-line comment anywhere on a line.",
        "A `#` inside quotes like `\"#1\"` is normal string text, NOT a comment.",
        "Use `\"\"\"...\"\"\"` docstrings to document functions and classes.",
        "Keep comments up to date when editing logic."
      ),
      syntax = """# Full-line comment explaining the goal
price = 250  # Inline comment: base price in INR""",
      exampleSummary = "Show single-line comments, inline comments, and hash characters preserved inside strings.",
      workingProgram = """# Calculate final price after 10% student discount
base_price = 500
discount_rate = 0.10  # 10% off
final_price = base_price * (1 - discount_rate)

tag = "#PythonLearner"  # '#' inside quotes is NOT a comment
print("Tag:", tag)
print("Final Price:", final_price)""",
      expectedOutput = """Tag: #PythonLearner
Final Price: 450.0""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("# Calculate final price...", "Ignored completely by Python; helps humans read the file."),
        PythonLineExplanation("discount_rate = 0.10  # 10% off", "Inline comment placed after two spaces (PEP 8 style)."),
        PythonLineExplanation("tag = \"#PythonLearner\"", "Since `#` is inside quotes, it stays part of the string value.")
      ),
      realWorldApplications = listOf(
        "Commenting non-obvious business rules or bug workaround reasons",
        "Auto-generating API documentation from triple-quoted docstrings"
      ),
      commonErrors = listOf(
        "Using `//` or `/* */` from C/Java—those cause `SyntaxError` in Python.",
        "Writing useless comments like `x = x + 1  # increment x` instead of explaining why."
      ),
      practiceQuestions = listOf(
        "Write a 4-line script computing rectangle area with a header comment and an inline unit comment.",
        "Test what happens when you put `#` inside a `print(\"...\")` call."
      ),
      mcq = PythonLessonMcq(
        question = "Which character begins a single-line comment in Python?",
        options = listOf("//", "#", "--", "/*"),
        correctIndex = 1,
        explanation = "In Python, single-line comments begin with `#`."
      )
    ),
    PythonLesson(
      id = "py_b_10",
      number = 10,
      level = PythonLevel.BEGINNER,
      topicName = "Keywords",
      introduction = "Every programming language reserves a small vocabulary of special words for its own grammar.",
      definition = "Keywords are reserved words in Python (like `if`, `else`, `for`, `def`, `True`, `None`) that carry fixed syntax meaning and cannot be used as variable or function names.",
      detailedExplanation = "Python 3 has around 35–36 keywords (exact list is available via the built-in `keyword` module). Almost all keywords are lowercase except three capitalized constants: `True`, `False`, and `None`. Newer Python also introduced soft keywords like `match` and `case` that only act as keywords inside pattern matching contexts.",
      importantPoints = listOf(
        "Cannot name a variable `class`, `for`, `return`, `import`, or `True`.",
        "Only `True`, `False`, and `None` start with uppercase letters.",
        "Use `keyword.kwlist` and `keyword.iskeyword(word)` to inspect them in code.",
        "`match`, `case`, `type`, and `_` are contextual soft keywords."
      ),
      syntax = """import keyword
print(keyword.iskeyword("while"))  # True
print(keyword.iskeyword("score"))  # False""",
      exampleSummary = "Print the count of Python keywords and verify which identifiers are reserved.",
      workingProgram = """import keyword

print("Total keywords:", len(keyword.kwlist))
print("First 10 keywords:", keyword.kwlist[:10])
for word in ["for", "lambda", "student", "None"]:
    print(f"Is '{word}' a keyword? {keyword.iskeyword(word)}")""",
      expectedOutput = """Total keywords: 35
First 10 keywords: ['False', 'None', 'True', 'and', 'as', 'assert', 'async', 'await', 'break', 'class']
Is 'for' a keyword? True
Is 'lambda' a keyword? True
Is 'student' a keyword? False
Is 'None' a keyword? True""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("import keyword", "Imports Python's built-in keyword inspection module."),
        PythonLineExplanation("len(keyword.kwlist)", "Counts all hard keywords in the active Python interpreter."),
        PythonLineExplanation("keyword.iskeyword(word)", "Returns True if `word` is reserved and invalid as a variable name.")
      ),
      realWorldApplications = listOf(
        "Building syntax highlighters and static code linters",
        "Validating dynamic field names in code generators"
      ),
      commonErrors = listOf(
        "Naming variables `class = \"CS\"` or `return = 5`, triggering a `SyntaxError`.",
        "Using `true` instead of `True` (capital T required)."
      ),
      practiceQuestions = listOf(
        "Check with `keyword.iskeyword` whether `async`, `print`, and `pass` are keywords.",
        "Notice why `print` is a built-in function, not a keyword!"
      ),
      mcq = PythonLessonMcq(
        question = "Which three Python keywords begin with an uppercase letter?",
        options = listOf("Print, Input, Len", "True, False, None", "If, Else, Elif", "Class, Def, Return"),
        correctIndex = 1,
        explanation = "`True`, `False`, and `None` are the only hard keywords starting with capital letters."
      )
    ),
    PythonLesson(
      id = "py_b_11",
      number = 11,
      level = PythonLevel.BEGINNER,
      topicName = "Identifiers",
      introduction = "Giving clear, valid names to variables, functions, and classes makes code easy for teammates to read.",
      definition = "An identifier is a user-defined name given to a variable, function, class, or module following Python's naming rules.",
      detailedExplanation = "A valid Python identifier must start with a letter (`A-Z`, `a-z`) or underscore (`_`), followed by letters, digits (`0-9`), or underscores. Spaces, hyphens (`-`), and symbols like `@` or `\$` are illegal. Identifiers are case-sensitive (`total` and `Total` are distinct). By convention (PEP 8), variables and functions use `snake_case`, classes use `PascalCase`, and constants use `UPPER_SNAKE_CASE`.",
      importantPoints = listOf(
        "Cannot start with a digit (`1st_score` is invalid; `score_1` is valid).",
        "Case-sensitive: `age`, `Age`, and `AGE` are three separate names.",
        "Can test strings dynamically using `\"name\".isidentifier()`.",
        "Avoid overriding built-in names like `list`, `str`, or `sum`."
      ),
      syntax = """student_name = "Neha"   # snake_case variable
MAX_MARKS = 100         # UPPER_CASE constant
class StudentCard:      # PascalCase class
    pass""",
      exampleSummary = "Test valid vs invalid identifier strings programmatically with `.isidentifier()`.",
      workingProgram = """candidates = ["user_age", "_private", "2fast", "total-sum", "Student1"]
for name in candidates:
    print(f"{name:10} -> valid identifier? {name.isidentifier()}")

value = 10
Value = 20
print("Case sensitive:", value, Value)""",
      expectedOutput = """user_age   -> valid identifier? True
_private   -> valid identifier? True
2fast      -> valid identifier? False
total-sum  -> valid identifier? False
Student1   -> valid identifier? True
Case sensitive: 10 20""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("name.isidentifier()", "Built-in string method checking Python identifier character rules."),
        PythonLineExplanation("\"2fast\"", "False because identifiers cannot begin with a digit."),
        PythonLineExplanation("value = 10; Value = 20", "Proves lowercase and capitalized names refer to different variables.")
      ),
      realWorldApplications = listOf(
        "Following team PEP 8 code style guidelines in pull requests",
        "Checking database column names before turning them into Python attributes"
      ),
      commonErrors = listOf(
        "Using hyphens like `my-var = 5` (Python reads `-` as subtraction!).",
        "Creating a variable called `list = [1, 2]` and breaking the built-in `list()` function."
      ),
      practiceQuestions = listOf(
        "Test 5 custom names with `.isidentifier()` and verify why each passes or fails.",
        "Rewrite `UserAge` and `maxspeed` using PEP 8 naming conventions."
      ),
      mcq = PythonLessonMcq(
        question = "Which of the following is a VALID Python identifier?",
        options = listOf("99_bottles", "student-name", "_total_marks_2", "for"),
        correctIndex = 2,
        explanation = "`_total_marks_2` starts with an underscore and uses letters, digits, and underscores without spaces or keywords."
      )
    ),
    PythonLesson(
      id = "py_b_12",
      number = 12,
      level = PythonLevel.BEGINNER,
      topicName = "Variables",
      introduction = "Variables act like labeled sticky notes attached to objects stored in memory.",
      definition = "A Python variable is a named reference created when you assign a value to it using `=`, without needing any advance type declaration.",
      detailedExplanation = "In Python, `x = 10` creates an integer object `10` in memory and attaches the label `x` to it. You can reassign `x` to another type later, assign multiple variables in one line (`a, b = 1, 2`), or swap two variables directly without a temporary variable using tuple unpacking (`a, b = b, a`).",
      importantPoints = listOf(
        "Created immediately on first assignment: `count = 0`.",
        "Multiple assignment: `x = y = z = 0` or `a, b = 5, 10`.",
        "Swap cleanly in one line: `a, b = b, a`.",
        "`del var_name` unbinds a variable name from memory."
      ),
      syntax = """name = "Riya"
age = 19
a, b = 5, 10
a, b = b, a""",
      exampleSummary = "Demonstrate variable creation, multiple assignment, and Python's one-line variable swap.",
      workingProgram = """student = "Kiran"
marks = 92.5
x, y = 10, 25
print("Before swap:", x, y)
x, y = y, x
print("After swap:", x, y)
print(f"{student} scored {marks}")""",
      expectedOutput = """Before swap: 10 25
After swap: 25 10
Kiran scored 92.5""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("x, y = 10, 25", "Assigns 10 to x and 25 to y simultaneously."),
        PythonLineExplanation("x, y = y, x", "Evaluates right-hand side `(25, 10)` first, then unpacks back into `x` and `y`."),
        PythonLineExplanation("f\"{student} scored {marks}\"", "Interpolates both variables cleanly inside an f-string.")
      ),
      realWorldApplications = listOf(
        "Tracking game scores, cart totals, and user session values",
        "Swapping elements inside sorting algorithms cleanly with `arr[i], arr[j] = arr[j], arr[i]`"
      ),
      commonErrors = listOf(
        "Reading a variable before assigning to it causes `NameError`.",
        "Writing `10 = x` instead of `x = 10` (target name must be on the left of `=`)."
      ),
      practiceQuestions = listOf(
        "Swap three variables `a, b, c = 1, 2, 3` cyclically in a single line.",
        "Assign the value `0` to `p`, `q`, and `r` in one statement."
      ),
      mcq = PythonLessonMcq(
        question = "What is the shortest idiomatic way to swap `a` and `b` in Python?",
        options = listOf("swap(a, b)", "a, b = b, a", "a = b; b = a", "temp = a; a = b"),
        correctIndex = 1,
        explanation = "Tuple packing and unpacking `a, b = b, a` swaps two variables without a temporary variable."
      )
    ),
    PythonLesson(
      id = "py_b_13",
      number = 13,
      level = PythonLevel.BEGINNER,
      topicName = "Constants",
      introduction = "Fixed values like `PI` or `MAX_RETRIES` should signal to every reader: do not overwrite this value!",
      definition = "Python does not have a strict `const` keyword at runtime; instead, constants are declared by naming variables in `ALL_UPPERCASE` with underscores (PEP 8 convention) or typing hints like `Final`.",
      detailedExplanation = "Even though Python technically allows reassigning an uppercase variable, developers treat `UPPER_SNAKE_CASE` names (such as `PI = 3.14159` or `TAX_RATE = 0.18`) as read-only constants. Modern Python (`typing.Final`) also lets static type checkers like mypy and VS Code Pylance warn you if code tries to reassign a constant. Usually, project-wide constants live in a dedicated `constants.py` file.",
      importantPoints = listOf(
        "Convention: write constants in `ALL_CAPS_WITH_UNDERSCORES`.",
        "`from typing import Final` documents constants for static type checkers.",
        "Store reusable math or config constants at module level.",
        "`math.pi` and `math.e` are standard library mathematical constants."
      ),
      syntax = """from typing import Final

PI: Final = 3.14159
MAX_USERS: Final = 100""",
      exampleSummary = "Use constants with `typing.Final` and `math.pi` to compute circle metrics.",
      workingProgram = """from typing import Final
import math

GST_RATE: Final[float] = 0.18
PI: Final[float] = math.pi

radius = 7
area = round(PI * radius * radius, 2)
bill = 1000 * (1 + GST_RATE)
print("Circle Area:", area)
print("Total Bill with GST:", bill)""",
      expectedOutput = """Circle Area: 153.94
Total Bill with GST: 1180.0""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("GST_RATE: Final[float] = 0.18", "Marks tax rate as a constant both in naming and static type hint."),
        PythonLineExplanation("PI: Final[float] = math.pi", "Uses high-precision `math.pi` constant."),
        PythonLineExplanation("round(PI * radius * radius, 2)", "Rounds area nicely to 2 decimal places.")
      ),
      realWorldApplications = listOf(
        "Configuring API timeout seconds, tax rates, and physics constants",
        "Avoiding 'magic numbers' scattered through calculations"
      ),
      commonErrors = listOf(
        "Expecting `Final` to raise an error at runtime—`Final` is checked by linters/IDEs, not enforced at runtime.",
        "Hardcoding repeated numbers like `0.18` in 10 files instead of one constant."
      ),
      practiceQuestions = listOf(
        "Define constants `SECONDS_IN_MINUTE = 60` and `MINUTES_IN_HOUR = 60`, and compute seconds in a day.",
        "Use `math.pi` to calculate the circumference of a circle of radius 5."
      ),
      mcq = PythonLessonMcq(
        question = "How does PEP 8 recommend naming constants in Python?",
        options = listOf("camelCase", "snake_case", "UPPER_SNAKE_CASE", "PascalCase"),
        correctIndex = 2,
        explanation = "Constants in Python follow `UPPER_SNAKE_CASE` naming such as `MAX_SIZE = 50`."
      )
    ),
    PythonLesson(
      id = "py_b_14",
      number = 14,
      level = PythonLevel.BEGINNER,
      topicName = "Data Types",
      introduction = "Data types tell Python what operations make sense on a value—you can multiply numbers, slice text, or check True/False flags.",
      definition = "Python's built-in core data types classify values into Numeric (`int`, `float`, `complex`), Sequence (`str`, `list`, `tuple`, `range`), Mapping (`dict`), Set (`set`), Boolean (`bool`), and `NoneType`.",
      detailedExplanation = "Understanding built-in types unlocks everything else in Python. Numbers cover whole integers (`int`), decimals (`float`), and complex numbers (`3 + 4j`). Booleans hold `True` or `False`. Sequences store ordered elements (`str`, `list`, `tuple`), while `set` stores unique items and `dict` maps keys to values. Use `type(x)` to inspect any object's type and `isinstance(x, int)` to check type safely.",
      importantPoints = listOf(
        "`int` (42), `float` (3.14), `complex` (2+3j) represent numbers.",
        "`str` (\"text\"), `bool` (True/False), `NoneType` (`None`).",
        "Mutable collections: `list`, `dict`, `set` (can change after creation).",
        "Immutable collections: `str`, `tuple` (cannot be edited in place)."
      ),
      syntax = """age = 20               # int
gpa = 8.9              # float
name = "Pbrain"        # str
is_active = True       # bool
nothing = None         # NoneType""",
      exampleSummary = "Create examples of Python's core data types and print each value along with its type.",
      workingProgram = """samples = [
    42,
    3.14,
    2 + 3j,
    "Python",
    True,
    [1, 2, 3],
    (4, 5),
    {1, 2, 2},
    {"lang": "Python"},
    None
]
for item in samples:
    print(f"{str(item):18} -> {type(item).__name__}")""",
      expectedOutput = """42                 -> int
3.14               -> float
(2+3j)             -> complex
Python             -> str
True               -> bool
[1, 2, 3]          -> list
(4, 5)             -> tuple
{1, 2}             -> set
{'lang': 'Python'} -> dict
None               -> NoneType""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("{1, 2, 2}", "Sets automatically remove duplicate values, storing `{1, 2}`."),
        PythonLineExplanation("{\"lang\": \"Python\"}", "Dictionaries map unique keys to values."),
        PythonLineExplanation("type(item).__name__", "Prints each object's clean type name.")
      ),
      realWorldApplications = listOf(
        "Choosing `set` for O(1) duplicate removal vs `list` for ordered history",
        "Representing JSON payloads naturally with `dict`, `list`, `str`, `int`, `bool`, and `None`"
      ),
      commonErrors = listOf(
        "Writing `{}` expecting an empty set—`{}` creates an empty `dict`! Use `set()` for an empty set.",
        "Forgetting comma in a 1-element tuple: `(5)` is `int`, whereas `(5,)` is a `tuple`."
      ),
      practiceQuestions = listOf(
        "Verify with `type((5))` vs `type((5,))` why the trailing comma matters.",
        "Create one variable of each of `int`, `float`, `str`, `bool`, and `NoneType`."
      ),
      mcq = PythonLessonMcq(
        question = "What data type does `x = {}` create in Python?",
        options = listOf("Empty set", "Empty dict", "Empty tuple", "Empty list"),
        correctIndex = 1,
        explanation = "`{}` creates an empty dictionary (`dict`). Use `set()` to create an empty set."
      )
    ),
    PythonLesson(
      id = "py_b_15",
      number = 15,
      level = PythonLevel.BEGINNER,
      topicName = "Type Conversion",
      introduction = "User input always arrives as text (`str`), so converting between text, integers, floats, and lists is an everyday Python skill.",
      definition = "Type conversion changes a value from one data type to another—either implicitly by Python (`int + float -> float`) or explicitly by calling constructor functions like `int()`, `float()`, `str()`, `bool()`, and `list()`.",
      detailedExplanation = "Implicit conversion happens automatically when safe, such as `3 + 2.5` becoming `5.5` (`float`). Explicit conversion (casting) is done deliberately: `int(\"42\")` turns text into `42`, `float(7)` becomes `7.0`, and `int(9.8)` truncates the decimal part toward zero (`9`). Converting non-numeric text like `int(\"abc\")` raises a `ValueError`.",
      importantPoints = listOf(
        "Implicit: `5 + 2.0 == 7.0` (Python widens int to float safely).",
        "Explicit: `int()`, `float()`, `str()`, `bool()`, `list()`, `tuple()`, `set()`.",
        "`int(\"3.5\")` fails directly—use `int(float(\"3.5\"))`.",
        "Truthiness in `bool()`: `0`, `0.0`, `\"\"`, `[]`, `None` convert to `False`; most other values are `True`."
      ),
      syntax = """num_str = "25"
num = int(num_str)      # 25
dec = float("3.14")     # 3.14
text = str(100)         # "100" """,
      exampleSummary = "Demonstrate implicit widening and explicit conversions across numbers, strings, booleans, and lists.",
      workingProgram = """implicit_sum = 10 + 4.5
print("Implicit int + float:", implicit_sum, type(implicit_sum).__name__)

age = int("21")
price = float("99.5")
print("Age next year:", age + 1)
print("Price tag: Rs." + str(price))
print("Truncated int(8.99):", int(8.99))
print("bool('') vs bool('hi'):", bool(""), bool("hi"))""",
      expectedOutput = """Implicit int + float: 14.5 float
Age next year: 22
Price tag: Rs.99.5
Truncated int(8.99): 8
bool('') vs bool('hi'): False True""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("10 + 4.5", "Python automatically promotes `10` to float so addition gives `14.5`."),
        PythonLineExplanation("int(\"21\")", "Parses numeric string \"21\" into integer 21 so math works."),
        PythonLineExplanation("str(price)", "Converts float to string before `+` concatenation."),
        PythonLineExplanation("int(8.99)", "Drops `.99` without rounding, producing `8`.")
      ),
      realWorldApplications = listOf(
        "Parsing `input()` text numbers from console forms or CSV columns",
        "Validating empty strings or empty lists using `bool()` truthiness"
      ),
      commonErrors = listOf(
        "Trying `int(\"abc\")` without catching `ValueError`.",
        "Thinking `int(7.9)` rounds to `8`—it truncates to `7` (use `round(7.9)` to round)."
      ),
      practiceQuestions = listOf(
        "Convert string `\"45.8\"` into an integer cleanly using two steps.",
        "Test `bool(0)`, `bool(-1)`, `bool([])`, and `bool([0])`."
      ),
      mcq = PythonLessonMcq(
        question = "What is the result of `int(9.9)` in Python?",
        options = listOf("10", "9", "9.9", "ValueError"),
        correctIndex = 1,
        explanation = "`int()` truncates the fractional part toward zero, so `int(9.9)` evaluates to `9`."
      )
    ),
    PythonLesson(
      id = "py_b_16",
      number = 16,
      level = PythonLevel.BEGINNER,
      topicName = "Input and Output",
      introduction = "Interactive programs read user data via `input()` and display formatted results via `print()`.",
      definition = "`input(prompt)` pauses execution to read a line of text from standard input (`stdin`) as a `str`, while `print(...)` writes formatted output to standard output (`stdout`).",
      detailedExplanation = "Important rule: `input()` ALWAYS returns a string (`str`), even if the user types `42`! Whenever you need numbers, wrap it in `int(input())` or `float(input())`. To format output professionally, use f-strings (`f\"{var:.2f}\"`) introduced in Python 3.6. Try running this lesson in Pbrain's Python Editor with custom stdin!",
      importantPoints = listOf(
        "`input()` always returns a `str`—cast to `int()` or `float()` for arithmetic.",
        "Read multiple values on one line with `a, b = map(int, input().split())`.",
        "Format decimals cleanly with f-strings: `f\"{val:.2f}\"`.",
        "`print(..., sep=..., end=...)` controls spacing and line breaks."
      ),
      syntax = """name = input("Enter name: ")
age = int(input("Enter age: "))
print(f"Hello {name}, age {age}")""",
      exampleSummary = "Read name and age from stdin and print a clean f-string greeting.",
      workingProgram = """name = input("Enter your name: ")
age = int(input("Enter your age: "))
print()
print(f"Welcome {name}! In 5 years you will be {age + 5}.")""",
      expectedOutput = """Enter your name: Enter your age: 
Welcome Manya! In 5 years you will be 25.""",
      sampleStdin = "Manya\n20",
      lineByLineExplanation = listOf(
        PythonLineExplanation("name = input(\"Enter your name: \")", "Prints the prompt and reads \"Manya\" from stdin."),
        PythonLineExplanation("age = int(input(\"Enter your age: \"))", "Reads \"20\" from the next stdin line and converts it to integer 20."),
        PythonLineExplanation("print(f\"Welcome {name}! ... {age + 5}.\")", "Uses an f-string to compute `age + 5` directly inside `{}`.")
      ),
      realWorldApplications = listOf(
        "Interactive CLI tools and campus coding platform test input reading",
        "Formatting currency receipts and aligned scoreboards"
      ),
      commonErrors = listOf(
        "Writing `x = input(); print(x + 1)` which fails with `TypeError` because `x` is a `str`.",
        "Reading past EOF when fewer stdin lines are provided than `input()` calls."
      ),
      practiceQuestions = listOf(
        "Read two integers on one line using `map(int, input().split())` and print their product.",
        "Print a floating-point number `3.14159` formatted to 2 decimal places using an f-string."
      ),
      mcq = PythonLessonMcq(
        question = "If the user enters `25` to `x = input()`, what is `type(x)` in Python 3?",
        options = listOf("int", "float", "str", "bool"),
        correctIndex = 2,
        explanation = "In Python 3, `input()` always returns a `str` regardless of whether digits were typed."
      )
    ),
    PythonLesson(
      id = "py_b_17",
      number = 17,
      level = PythonLevel.BEGINNER,
      topicName = "Operators",
      introduction = "Operators are special symbols like `+`, `==`, `and`, `in`, and `**` that combine values to compute results.",
      definition = "An operator is a symbol or keyword that performs an operation on one or more values (operands), governed by operator precedence rules.",
      detailedExplanation = "Python provides 7 main families of operators: Arithmetic (`+`, `-`, `*`, `/`, `//`, `%`, `**`), Comparison (`==`, `!=`, `<`, `>`), Logical (`and`, `or`, `not`), Assignment (`=`, `+=`), Membership (`in`, `not in`), Identity (`is`, `is not`), and Bitwise (`&`, `|`, `^`, `~`, `<<`, `>>`). When multiple operators appear in one expression, PEMDAS precedence decides evaluation order (`()` -> `**` -> `* / // %` -> `+ -` -> comparisons -> `not` -> `and` -> `or`).",
      importantPoints = listOf(
        "Parentheses `()` always have the highest precedence.",
        "Use `()` explicitly when formulas combine arithmetic and logic so code stays clear.",
        "Unary operators like `-x` and `not flag` operate on one operand.",
        "Python supports chained comparisons like `10 <= x <= 20`!"
      ),
      syntax = """# Precedence example
result = 2 + 3 * 4 ** 2   # 4**2=16 -> 3*16=48 -> 2+48=50""",
      exampleSummary = "Demonstrate operator precedence across arithmetic, comparison, and logical expressions.",
      workingProgram = """a, b = 10, 5
print("2 + 3 * 4 =", 2 + 3 * 4)
print("(2 + 3) * 4 =", (2 + 3) * 4)
print("2 + 3 * 2 ** 3 =", 2 + 3 * 2 ** 3)
print("Chained 1 < b < a:", 1 < b < a)""",
      expectedOutput = """2 + 3 * 4 = 14
(2 + 3) * 4 = 20
2 + 3 * 2 ** 3 = 26
Chained 1 < b < a: True""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("2 + 3 * 4", "`*` runs before `+`, giving 14."),
        PythonLineExplanation("(2 + 3) * 4", "Parentheses force addition first, giving 20."),
        PythonLineExplanation("2 ** 3", "Exponentiation runs before multiplication and addition."),
        PythonLineExplanation("1 < b < a", "Checks `1 < b and b < a` cleanly in Python.")
      ),
      realWorldApplications = listOf(
        "Evaluating financial interest formulas accurately with parentheses",
        "Writing clean range validation checks in forms (`18 <= age <= 65`)"
      ),
      commonErrors = listOf(
        "Confusing `=` (assignment) with `==` (equality test).",
        "Expecting `^` to mean power—in Python `^` is bitwise XOR; exponentiation is `**`."
      ),
      practiceQuestions = listOf(
        "Predict and verify `10 - 3 * 2 + 4 ** 2 // 2`.",
        "Rewrite `x >= 0 and x <= 100` as a single chained Python comparison."
      ),
      mcq = PythonLessonMcq(
        question = "Which operator computes exponentiation (power) in Python?",
        options = listOf("^", "**", "pow=", "^^"),
        correctIndex = 1,
        explanation = "In Python, `**` raises a number to a power (e.g., `2 ** 3 == 8`), while `^` is bitwise XOR."
      )
    ),
    PythonLesson(
      id = "py_b_18",
      number = 18,
      level = PythonLevel.BEGINNER,
      topicName = "Arithmetic Operators",
      introduction = "Whether calculating grades, prices, or averages, Python's arithmetic operators make math intuitive.",
      definition = "Arithmetic operators perform mathematical calculations: `+` (add), `-` (subtract), `*` (multiply), `/` (true division), `//` (floor division), `%` (modulo remainder), and `**` (exponent).",
      detailedExplanation = "Pay special attention to Python 3's two division operators! Single slash `/` ALWAYS produces a `float` (`8 / 2` gives `4.0`). Double slash `//` performs floor division, rounding down toward negative infinity (`7 // 2` is `3`, and `-7 // 2` is `-4`). Modulo `%` gives the remainder (`7 % 2 == 1`), which is ideal for checking even/odd numbers or extracting digits (`n % 10`).",
      importantPoints = listOf(
        "`/` returns a float even when evenly divisible (`10 / 2 -> 5.0`).",
        "`//` discards fractional remainder toward `-infinity`.",
        "`%` returns remainder; `n % 2 == 0` checks even numbers.",
        "`divmod(a, b)` returns both `(a // b, a % b)` in one call."
      ),
      syntax = """q = 17 // 5   # 3
r = 17 % 5    # 2
p = 2 ** 5    # 32""",
      exampleSummary = "Use all 7 arithmetic operators on positive numbers and inspect `/` vs `//`.",
      workingProgram = """a, b = 17, 5
print("a + b =", a + b)
print("a - b =", a - b)
print("a * b =", a * b)
print("a / b =", a / b)
print("a // b =", a // b)
print("a % b =", a % b)
print("2 ** 5 =", 2 ** 5)
print("divmod(17, 5) =", divmod(a, b))""",
      expectedOutput = """a + b = 22
a - b = 12
a * b = 85
a / b = 3.4
a // b = 3
a % b = 2
2 ** 5 = 32
divmod(17, 5) = (3, 2)""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("a / b", "True division returns float `3.4`."),
        PythonLineExplanation("a // b", "Floor division returns integer quotient `3`."),
        PythonLineExplanation("a % b", "Modulo returns remainder `2`."),
        PythonLineExplanation("divmod(a, b)", "Built-in shortcut returning `(quotient, remainder)`.")
      ),
      realWorldApplications = listOf(
        "Converting total seconds into hours, minutes, and seconds using `//` and `%`",
        "Digit reversal and prime divisibility checks"
      ),
      commonErrors = listOf(
        "Dividing by zero (`5 / 0` or `5 % 0`) raises `ZeroDivisionError`.",
        "Using `/` instead of `//` when an integer index is needed."
      ),
      practiceQuestions = listOf(
        "Convert `135` minutes into hours and remaining minutes using `//` and `%`.",
        "Find the last digit of `4893` using `% 10`."
      ),
      mcq = PythonLessonMcq(
        question = "What is the output of `15 // 4` and `15 % 4`?",
        options = listOf("3.75 and 3", "3 and 3", "4 and 1", "3 and 0"),
        correctIndex = 1,
        explanation = "`15 // 4` is integer floor quotient `3`, and `15 % 4` is remainder `3`."
      )
    )
  )
}
