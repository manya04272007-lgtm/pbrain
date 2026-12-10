package com.example.data

import com.example.model.PythonComparisonRow
import com.example.model.PythonHistoryInfo
import com.example.model.PythonVersionInfo

object PythonHistoryAndOverviewData {
  val info = PythonHistoryInfo(
    whatIsPython = "Python is a high-level, interpreted, general-purpose programming language designed to be easy to read and write. Instead of heavy punctuation like curly braces and semicolons, Python uses clean indentation and English-like keywords. You can use Python to build websites, automate daily tasks, analyze huge datasets, and create Artificial Intelligence and Machine Learning models.",
    creatorOverview = "Python was created by Guido van Rossum, a Dutch programmer. He started working on Python during his Christmas holiday in December 1989 at CWI (Centrum Wiskunde & Informatica) in the Netherlands, and released the very first public version (0.9.0) in February 1991. He named the language after the British comedy show 'Monty Python's Flying Circus', not after the snake!",
    whyCreated = "In the late 1980s, Guido van Rossum was working on a teaching language called ABC and also using C and Unix shell scripts. Shell scripts were clumsy for complex logic, and C required too much boilerplate code just to test small ideas. Guido wanted a scripting language that was as fun and readable as ABC, yet powerful enough to talk directly to the operating system and extend with C modules.",
    milestones = listOf(
      "December 1989 – Conception" to "Guido van Rossum began writing the Python interpreter at CWI in Amsterdam as a successor to the ABC language.",
      "February 1991 – First Release (Python 0.9.0)" to "Released to alt.sources with classes, inheritance, exception handling, functions, strings, and lists already built in.",
      "January 1994 – Python 1.0" to "Added functional programming tools like lambda, map(), filter(), and reduce().",
      "October 2000 – Python 2.0" to "Introduced list comprehensions, cycle-detecting garbage collection, and full Unicode support.",
      "December 2008 – Python 3.0" to "A major clean redesign that fixed long-standing design flaws (for example making print() a function and strings UTF-8 Unicode by default).",
      "January 2020 – Python 2 End of Life" to "Python 2.7 officially retired, uniting the entire ecosystem around modern Python 3.",
      "2022–Present – Performance & Modern Python 3.11–3.14" to "Huge speedups (Faster CPython project), structural pattern matching (match-case), improved error tracebacks, and experimental free-threaded execution."
    ),
    python2VsPython3 = listOf(
      PythonComparisonRow("print syntax", "print \"Hello\" (statement)", "print(\"Hello\") (function)"),
      PythonComparisonRow("Integer Division", "5 / 2 gives 2 (truncates)", "5 / 2 gives 2.5 (true division); use 5 // 2 for 2"),
      PythonComparisonRow("Strings & Unicode", "ASCII str by default; u\"text\" for Unicode", "UTF-8 Unicode str by default; b\"bytes\" for raw bytes"),
      PythonComparisonRow("Input Function", "raw_input() for text; input() evaluated code", "input() always reads a safe string"),
      PythonComparisonRow("xrange() vs range()", "range() built a full list; xrange() was lazy", "range() is lazy and memory-efficient; xrange removed"),
      PythonComparisonRow("Support Status", "Retired in January 2020 (no updates)", "Active, modern, and industry standard")
    ),
    latestVersions = listOf(
      PythonVersionInfo(
        year = "2021",
        versionName = "Python 3.10",
        summary = "Introduced readable structural pattern matching and clearer syntax errors.",
        highlights = listOf("match-case statements", "Union types with | (int | str)", "Much clearer SyntaxError messages")
      ),
      PythonVersionInfo(
        year = "2022",
        versionName = "Python 3.11",
        summary = "Focused heavily on speed and debugging clarity.",
        highlights = listOf("10–60% faster CPython execution", "Fine-grained error locations pointing directly at failing expressions", "Exception groups & tomllib built-in")
      ),
      PythonVersionInfo(
        year = "2023",
        versionName = "Python 3.12",
        summary = "Flexible f-strings, better typing ergonomics, and per-interpreter GIL work.",
        highlights = listOf("Reuse quotes and write multi-line expressions inside f-strings", "Clean type parameter syntax for generics", "Faster comprehensions (inlined)")
      ),
      PythonVersionInfo(
        year = "2024–2025",
        versionName = "Python 3.13 & 3.14",
        summary = "Modern interactive REPL, JIT/no-GIL progress, and cleaner diagnostics.",
        highlights = listOf("Colorized multi-line interactive REPL", "Experimental free-threaded mode (PEP 703) & template strings", "Ultra-helpful NameError and AttributeError suggestions")
      )
    ),
    features = listOf(
      "Simple & Readable Syntax" to "Reads almost like plain English, allowing beginners to focus on logic instead of punctuation.",
      "Interpreted Language" to "Code executes line-by-line via the Python interpreter—no slow manual compile step needed.",
      "Dynamically Typed" to "You do not have to declare variable types beforehand; Python determines types at runtime.",
      "Batteries Included Standard Library" to "Ships with built-in modules for math, JSON, files, SQLite, regex, dates, unit testing, and networking.",
      "Multi-Paradigm Support" to "Supports procedural scripting, object-oriented programming (OOP), and functional styles cleanly.",
      "Cross-Platform & Open Source" to "Write once and run on Windows, macOS, Linux, Raspberry Pi, and cloud servers for free."
    ),
    advantages = listOf(
      "Fastest language for turning an idea into working software (high developer productivity).",
      "Massive ecosystem of packages on PyPI (NumPy, Pandas, TensorFlow, PyTorch, Django, FastAPI).",
      "Clear tracebacks and gentle learning curve make it ideal as a first programming language.",
      "Seamless integration with C, C++, Java, and cloud APIs."
    ),
    disadvantages = listOf(
      "Slower raw execution speed than compiled C/C++ for heavy CPU loops (mitigated by C-backed libraries like NumPy).",
      "Global Interpreter Lock (GIL) in standard CPython limits pure-Python CPU multithreading (use multiprocessing instead).",
      "Higher memory usage compared to C/Rust for embedded microcontrollers.",
      "Dynamic typing can hide type mistakes until runtime unless type hints and linters are used."
    ),
    applications = listOf(
      "Artificial Intelligence & Machine Learning" to "PyTorch, TensorFlow, scikit-learn, LLM agents, computer vision, and NLP pipelines.",
      "Data Science & Analytics" to "NumPy, Pandas, Matplotlib, Seaborn, and Jupyter Notebooks for cleaning and visualizing data.",
      "Web Backend Development" to "Django, Flask, and FastAPI power scalable REST APIs, dashboards, and SaaS startups.",
      "Automation & Scripting" to "Automating file cleanup, Excel/PDF reports, web scraping, and DevOps deployments.",
      "Cybersecurity & Testing" to "Automated penetration testing scripts, packet inspection, and PyTest QA suites.",
      "Desktop, Education & IoT" to "Tkinter apps, university CS courses worldwide, and MicroPython on microcontrollers."
    ),
    whyStudentsLearn = listOf(
      "Minimal boilerplate: Print output or read input in 1 line instead of 6 lines.",
      "Covers both beginner fundamentals and high-demand college/industry fields (AI, ML, Data Science, Backend).",
      "Preferred language for technical interviews when solving array, string, hash map, and graph DSA problems cleanly.",
      "Builds confidence quickly so students understand loops, functions, and OOP before tackling harder languages."
    ),
    careerOpportunities = listOf(
      "Python Backend Developer" to "Builds APIs, microservices, and server databases using Django, Flask, or FastAPI.",
      "Data Analyst / Data Scientist" to "Extracts business insights and builds predictive dashboards with Pandas, SQL, and Matplotlib.",
      "Machine Learning & AI Engineer" to "Trains neural networks, RAG pipelines, and computer vision systems with PyTorch & Python.",
      "Automation / SDET / DevOps Engineer" to "Writes CI/CD tooling, cloud infrastructure scripts, and automated test frameworks."
    ),
    installationSteps = listOf(
      "1. Download Official Installer" to "Visit python.org/downloads and download the latest Python 3 installer for Windows, macOS, or Linux.",
      "2. Windows Crucial Step" to "Always check the box 'Add python.exe to PATH' on the first installer screen before clicking Install Now.",
      "3. Verify in Terminal" to "Run `python --version` (or `python3 --version` on macOS/Linux) and `pip --version` to confirm installation.",
      "4. Choose an IDE / Editor" to "Begin with built-in IDLE or VS Code (with Python extension), PyCharm Community Edition, or Jupyter Notebook for data tasks.",
      "5. Run Inside Pbrain" to "Practice right inside Pbrain's built-in Python Editor powered by real CPython 3 execution with custom stdin support!"
    )
  )
}
