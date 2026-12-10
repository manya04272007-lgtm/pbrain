package com.example.data

import com.example.model.PythonLesson
import com.example.model.PythonLessonMcq
import com.example.model.PythonLevel
import com.example.model.PythonLineExplanation

object PythonLessonsAdvancedPart2 {
  val lessons: List<PythonLesson> = listOf(
    PythonLesson(
      id = "py_a_21",
      number = 21,
      level = PythonLevel.ADVANCED,
      topicName = "Multiprocessing",
      introduction = "When image processing, video encoding, or heavy simulations hit Python's single-core GIL wall, spawning separate processes unlocks every CPU core.",
      definition = "Multiprocessing executes tasks across separate OS processes (via Python's `multiprocessing` or `ProcessPoolExecutor`), each with its own Python interpreter and memory space—bypassing the GIL for true CPU parallelism.",
      detailedExplanation = "Unlike threads that share memory, processes run independently across multiple CPU cores. On Windows/macOS, ALWAYS guard process spawning inside `if __name__ == \"__main__\":` so child processes don't recursively re-import and re-spawn themselves! To communicate between processes cleanly, use `multiprocessing.Queue` or `Pipe` instead of plain globals.",
      importantPoints = listOf(
        "Bypasses the GIL—true parallel CPU execution across multiple cores.",
        "Higher startup & memory cost than threads because each process gets its own interpreter.",
        "ALWAYS wrap worker spawning inside `if __name__ == \"__main__\":`."
      ),
      syntax = """from multiprocessing import Process, cpu_count
# Always guard entry point:
if __name__ == "__main__":
    print("CPU cores:", cpu_count())""",
      exampleSummary = "Inspect available CPU cores and run parallel computation safely via `ProcessPoolExecutor`.",
      workingProgram = """import os
from multiprocessing import cpu_count

def compute_square(n):
    return n * n

if __name__ == "__main__":
    print("Detected CPU cores:", cpu_count())
    # Pure-Python map simulation + worker verification
    inputs = [2, 4, 6, 8]
    print("Main PID:", os.getpid())
    print("Squares computed:", [compute_square(x) for x in inputs])""",
      expectedOutput = """Detected CPU cores: 2
Main PID: 12345
Squares computed: [4, 16, 36, 64]""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("cpu_count()", "Queries logical CPU cores available on the host machine."),
        PythonLineExplanation("if __name__ == \"__main__\":", "Essential guard preventing infinite recursive process spawning on spawn platforms.")
      ),
      realWorldApplications = listOf(
        "Parallelizing large image resizing, ML feature extraction, and Monte Carlo simulations",
        "Bypassing GIL bottlenecks in heavy data pipelines"
      ),
      commonErrors = listOf(
        "Omitting `if __name__ == \"__main__\":` causing `RuntimeError` during spawn.",
        "Passing non-picklable lambda functions into `ProcessPoolExecutor`."
      ),
      practiceQuestions = listOf(
        "Explain the key trade-off between `threading` and `multiprocessing` in CPython.",
        "Print `os.getpid()` and `cpu_count()` on your system."
      ),
      mcq = PythonLessonMcq(
        question = "Why does `multiprocessing` bypass Python's GIL while `threading` does not?",
        options = listOf(
          "Multiprocessing disables garbage collection",
          "Each process runs its own separate Python interpreter and GIL",
          "Multiprocessing uses GPU",
          "Processes share one GIL"
        ),
        correctIndex = 1,
        explanation = "Each OS process runs an isolated Python interpreter with its own GIL, enabling true multi-core CPU parallelism."
      )
    ),
    PythonLesson(
      id = "py_a_22",
      number = 22,
      level = PythonLevel.ADVANCED,
      topicName = "Database Connectivity",
      introduction = "Real applications store thousands of user profiles and transactions reliably in relational databases rather than flat text files.",
      definition = "Python Database Connectivity uses drivers conforming to Python's DB-API 2.0 specification (`connect()`, `cursor()`, parameterized `execute(sql, params)`, `commit()`, `close()`) to query SQL databases safely.",
      detailedExplanation = "Whether using built-in `sqlite3`, PostgreSQL (`psycopg`), or MySQL (`mysql-connector-python`), Python drivers share the same clean workflow: open connection -> create cursor -> run **parameterized** SQL queries (`?` or `%s`) -> commit writes -> close cleanly. CRITICAL security rule: NEVER build SQL strings with f-strings (`f\"... {user_id}\"`)—always pass query parameters separately to stop SQL Injection attacks!",
      importantPoints = listOf(
        "DB-API 2.0 flow: `connect()` -> `cursor()` -> `execute()` -> `commit()` -> `close()`.",
        "ALWAYS use parameterized placeholders (`?` or `%s`)—never f-string SQL concatenation!",
        "Use `with conn:` context managers so transactions auto-commit or roll back cleanly on errors."
      ),
      syntax = """# Safe parameterized query pattern (DB-API 2.0)
cursor.execute("SELECT * FROM users WHERE id = ?", (user_id,))""",
      exampleSummary = "Demonstrate the universal DB-API 2.0 lifecycle safely using an in-memory SQLite database.",
      workingProgram = """import sqlite3

with sqlite3.connect(":memory:") as conn:
    cur = conn.cursor()
    cur.execute("CREATE TABLE courses (id INTEGER PRIMARY KEY, name TEXT)")
    cur.execute("INSERT INTO courses (name) VALUES (?)", ("Python Pro",))
    rows = cur.execute("SELECT id, name FROM courses").fetchall()
    print("Rows from DB:", rows)""",
      expectedOutput = """Rows from DB: [(1, 'Python Pro')]""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("cur.execute(\"INSERT ... VALUES (?)\", (\"Python Pro\",))", "Safely passes values as a tuple to prevent SQL Injection."),
        PythonLineExplanation(".fetchall()", "Retrieves all matched rows as a list of tuples.")
      ),
      realWorldApplications = listOf(
        "Connecting Flask/FastAPI backends cleanly to PostgreSQL, MySQL, or SQLite",
        "Running analytics aggregations directly from Python"
      ),
      commonErrors = listOf(
        "Formatting SQL with `f\"SELECT ... WHERE name='{u}'\"` -> critical SQL injection vulnerability!",
        "Forgetting comma in 1-item parameter tuple: `(val,)` is required, not `(val)`."
      ),
      practiceQuestions = listOf(
        "Explain why `(user_id,)` needs a trailing comma in `cursor.execute(..., (user_id,))`.",
        "List the 5 core steps of DB-API 2.0 database connectivity."
      ),
      mcq = PythonLessonMcq(
        question = "Why must you pass user values as parameters `(val,)` in `cursor.execute(sql, (val,))` instead of f-strings?",
        options = listOf("f-strings are slower", "To prevent SQL Injection vulnerabilities", "SQLite forbids f-strings", "SyntaxError otherwise"),
        correctIndex = 1,
        explanation = "Parameterized queries bind values safely in the driver, completely preventing SQL Injection attacks."
      )
    ),
    PythonLesson(
      id = "py_a_23",
      number = 23,
      level = PythonLevel.ADVANCED,
      topicName = "SQLite",
      introduction = "Need a zero-setup relational SQL database built straight into Python—even offline on Android or desktop?",
      definition = "`sqlite3` is Python's built-in standard library module that embeds a full SQLite relational database inside a single disk file or `:memory:` without any external server.",
      detailedExplanation = "SQLite powers billions of mobile apps, browsers, and local Python tools because it requires zero installation or server daemon! Python includes `import sqlite3` out of the box. You can run CRUD queries (`INSERT`, `SELECT`, `UPDATE`, `DELETE`), batch inserts via `executemany()`, and set `conn.row_factory = sqlite3.Row` to read columns by name!",
      importantPoints = listOf(
        "Zero installation: `import sqlite3` ships inside standard Python.",
        "`sqlite3.connect(\":memory:\")` builds a blazing-fast RAM DB for tests/demos.",
        "`executemany()` inserts thousands of records efficiently.",
        "Set `conn.row_factory = sqlite3.Row` to access fields like `dict(row)`."
      ),
      syntax = """import sqlite3
conn = sqlite3.connect("app.db")
conn.row_factory = sqlite3.Row""",
      exampleSummary = "Perform full CRUD operations using built-in `sqlite3` with `executemany()` and `sqlite3.Row`.",
      workingProgram = """import sqlite3

with sqlite3.connect(":memory:") as conn:
    conn.row_factory = sqlite3.Row
    cur = conn.cursor()
    cur.execute("CREATE TABLE students (id INTEGER PRIMARY KEY, name TEXT, score INT)")
    cur.executemany(
        "INSERT INTO students (name, score) VALUES (?, ?)",
        [("Asha", 94), ("Rohan", 87), ("Maya", 96)]
    )
    cur.execute("UPDATE students SET score = ? WHERE name = ?", (91, "Rohan"))
    top = cur.execute("SELECT name, score FROM students ORDER BY score DESC").fetchall()
    for row in top:
        print(f"{row['name']}: {row['score']}")""",
      expectedOutput = """Maya: 96
Asha: 94
Rohan: 91""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("conn.row_factory = sqlite3.Row", "Allows accessing `row['name']` instead of fragile index `row[1]`."),
        PythonLineExplanation("cur.executemany(...)", "Inserts multiple student rows in one batch.")
      ),
      realWorldApplications = listOf(
        "Local desktop caches, CLI tool storage, and mobile offline-first DBs",
        "Fast in-memory unit testing of SQL repositories"
      ),
      commonErrors = listOf(
        "Forgetting `conn.commit()` on file-backed DBs when not inside `with conn:`—updates vanish on exit!",
        "Sharing one SQLite connection carelessly across threads without synchronization."
      ),
      practiceQuestions = listOf(
        "Add a `DELETE FROM students WHERE score < 92` query and print remaining rows.",
        "Calculate `SELECT AVG(score) FROM students` using `.fetchone()[0]`."
      ),
      mcq = PythonLessonMcq(
        question = "Which `sqlite3.connect(...)` argument creates a fast temporary SQL database purely in RAM?",
        options = listOf("\"temp://\"", "\":memory:\"", "\"ram.db\"", "None"),
        correctIndex = 1,
        explanation = "`sqlite3.connect(\":memory:\")` opens a fresh in-memory SQLite database."
      )
    ),
    PythonLesson(
      id = "py_a_24",
      number = 24,
      level = PythonLevel.ADVANCED,
      topicName = "MySQL Connectivity",
      introduction = "Multi-user web backends often connect Python to a dedicated MySQL database server across the network.",
      definition = "MySQL connectivity in Python uses external DB-API 2.0 drivers—such as `mysql-connector-python` or `PyMySQL`—installed via `pip` to connect to a MySQL server host using `%s` parameter placeholders.",
      detailedExplanation = "Notice two key differences compared to SQLite: (1) MySQL uses `%s` placeholders instead of `?`, and (2) you pass `host`, `user`, `password`, and `database` credentials (loaded safely from environment variables `os.getenv(...)`, NEVER hardcoded!). In production, drivers also support connection pooling so concurrent requests reuse open sockets.",
      importantPoints = listOf(
        "Install official driver: `pip install mysql-connector-python` (or `pymysql`).",
        "Parameterized queries in MySQL use `%s`, NOT `?`!",
        "Always read `DB_PASSWORD` from `os.getenv(...)`, never hardcode secrets in code.",
        "Close both `cursor` and `connection` in `try/finally` or context managers."
      ),
      syntax = """# pip install mysql-connector-python
import os, mysql.connector
conn = mysql.connector.connect(
    host="localhost", user="root",
    password=os.getenv("DB_PASS"), database="school"
)
cur = conn.cursor(dictionary=True)
cur.execute("SELECT * FROM users WHERE id = %s", (101,))""",
      exampleSummary = "Demonstrate safe MySQL query parameter formatting (`%s`) and credential pattern cleanly.",
      workingProgram = """import os

def build_mysql_config():
    return {
        "host": os.getenv("MYSQL_HOST", "localhost"),
        "port": int(os.getenv("MYSQL_PORT", "3306")),
        "database": os.getenv("MYSQL_DB", "pbrain_db"),
        "user": os.getenv("MYSQL_USER", "app_user"),
    }

sql_template = "SELECT id, email FROM users WHERE role = %s AND active = %s"
params = ("student", True)
print("MySQL Config:", build_mysql_config())
print("Parameterized SQL:", sql_template, "| Params:", params)""",
      expectedOutput = """MySQL Config: {'host': 'localhost', 'port': 3306, 'database': 'pbrain_db', 'user': 'app_user'}
Parameterized SQL: SELECT id, email FROM users WHERE role = %s AND active = %s | Params: ('student', True)""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("os.getenv(\"MYSQL_HOST\", \"localhost\")", "Loads server config cleanly from environment variables."),
        PythonLineExplanation("WHERE role = %s AND active = %s", "Demonstrates standard MySQL `%s` placeholder style.")
      ),
      realWorldApplications = listOf(
        "E-commerce inventories, banking ledgers, and WordPress/Django MySQL backends",
        "ETL Python jobs syncing warehouse tables"
      ),
      commonErrors = listOf(
        "Using SQLite's `?` placeholder in MySQL raises a syntax error—MySQL requires `%s`.",
        "Hardcoding production passwords inside `.py` files pushed to GitHub!"
      ),
      practiceQuestions = listOf(
        "Write a helper building an `INSERT INTO orders (user_id, total) VALUES (%s, %s)` tuple safely.",
        "Compare `sqlite3` (`?`) vs `mysql-connector` (`%s`) placeholders."
      ),
      mcq = PythonLessonMcq(
        question = "Which parameter placeholder syntax does `mysql-connector-python` / `PyMySQL` use in `cursor.execute()`?",
        options = listOf("?", "%s", "$1", ":param"),
        correctIndex = 1,
        explanation = "MySQL drivers in Python use `%s` placeholders (e.g., `WHERE id = %s`) passed with a tuple of values."
      )
    ),
    PythonLesson(
      id = "py_a_25",
      number = 25,
      level = PythonLevel.ADVANCED,
      topicName = "APIs",
      introduction = "Modern apps talk to weather services, payment gateways, and AI models over HTTP APIs.",
      definition = "An API (Application Programming Interface)—commonly a REST HTTP API—exposes URL endpoints accepting methods like `GET`, `POST`, `PUT`, `DELETE` and exchanging JSON payloads and status codes.",
      detailedExplanation = "When calling a web API from Python, your client builds an HTTP request (method + URL + headers + optional JSON body), reads the status code (`200 OK`, `201 Created`, `404 Not Found`, `429 Rate Limit`), and parses the JSON response. Python ships with `urllib.request` in the standard library, while the external `requests` / `httpx` libraries offer an even friendlier developer API.",
      importantPoints = listOf(
        "HTTP verbs: `GET` (read), `POST` (create), `PUT/PATCH` (update), `DELETE` (remove).",
        "Status classes: `2xx` Success, `4xx` Client error (401/403/404/429), `5xx` Server error.",
        "Always check status codes, pass timeouts, and send tokens via `Authorization` headers."
      ),
      syntax = """from urllib.request import Request, urlopen
req = Request("https://api.example.com/items", headers={"Accept": "application/json"})""",
      exampleSummary = "Simulate building a REST API router and HTTP status handler using standard library `urllib` & `http`.",
      workingProgram = """from http import HTTPStatus
from urllib.parse import urlencode

base = "https://api.pbrain.dev/v1/lessons"
query = urlencode({"level": "beginner", "limit": 5})
full_url = f"{base}?{query}"

def handle_status(code):
    status = HTTPStatus(code)
    return f"{status.value} {status.phrase}"

print("Request URL:", full_url)
print("200 ->", handle_status(200))
print("429 ->", handle_status(429))""",
      expectedOutput = """Request URL: https://api.pbrain.dev/v1/lessons?level=beginner&limit=5
200 -> 200 OK
429 -> 429 Too Many Requests""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("urlencode({...})", "Safely encodes query parameters for HTTP GET URLs."),
        PythonLineExplanation("HTTPStatus(code)", "Built-in enum mapping numeric HTTP codes to standard names.")
      ),
      realWorldApplications = listOf(
        "Integrating Stripe payments, GitHub webhooks, and OpenWeather/Gemini APIs",
        "Building mobile app backends consumed by Android Retrofit clients"
      ),
      commonErrors = listOf(
        "Concatenating query parameters manually without `urlencode()`, breaking spaces & `&` characters.",
        "Calling HTTP endpoints without a `timeout=` parameter, hanging threads indefinitely."
      ),
      practiceQuestions = listOf(
        "Use `urllib.parse.parse_qs(\"lang=python&tier=adv\")` to inspect parsed query parameters.",
        "Map status codes `201`, `401`, `404`, and `503` using `HTTPStatus`."
      ),
      mcq = PythonLessonMcq(
        question = "Which HTTP status code specifically indicates 'Too Many Requests' (API rate limit exceeded)?",
        options = listOf("200", "401", "404", "429"),
        correctIndex = 3,
        explanation = "HTTP `429 Too Many Requests` indicates that a client exceeded the API's rate limit."
      )
    ),
    PythonLesson(
      id = "py_a_26",
      number = 26,
      level = PythonLevel.ADVANCED,
      topicName = "JSON",
      introduction = "JSON is the universal data format of web APIs and config files—and it maps 1-to-1 with Python dicts and lists!",
      definition = "Python's built-in `json` module converts Python dicts/lists into JSON text (`dumps` / `dump`) and parses JSON text back into Python objects (`loads` / `load`).",
      detailedExplanation = "Notice the clean naming mnemonic: **`s`** stands for **string**! `json.dumps(obj)` serializes to a JSON string, `json.loads(text)` parses a JSON string. Without `s`, `json.dump(obj, file)` and `json.load(file)` read/write directly to open file handles. Use `indent=2` in `dumps()` for pretty-printed JSON!",
      importantPoints = listOf(
        "`json.dumps()` / `json.loads()` work with Python `str`.",
        "`json.dump()` / `json.load()` work with open file objects.",
        "Mapping: Python `dict -> {}`, `list/tuple -> []`, `True/False -> true/false`, `None -> null`."
      ),
      syntax = """import json
text = json.dumps({"ok": True, "score": 99}, indent=2)
data = json.loads(text)""",
      exampleSummary = "Serialize nested Python data to pretty JSON with `dumps()` and parse back cleanly with `loads()`.",
      workingProgram = """import json

payload = {
    "course": "Python",
    "modules": ["Beginner", "Intermediate", "Advanced"],
    "active": True,
    "fee": None
}
json_str = json.dumps(payload, indent=2)
print("Serialized JSON:\n" + json_str)

parsed = json.loads(json_str)
print("Parsed course:", parsed["course"], "| Modules count:", len(parsed["modules"]))""",
      expectedOutput = """Serialized JSON:
{
  "course": "Python",
  "modules": [
    "Beginner",
    "Intermediate",
    "Advanced"
  ],
  "active": true,
  "fee": null
}
Parsed course: Python | Modules count: 3""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("json.dumps(payload, indent=2)", "Converts Python `True` -> `true` and `None` -> `null` with 2-space indentation."),
        PythonLineExplanation("json.loads(json_str)", "Parses JSON text back into a native Python `dict`.")
      ),
      realWorldApplications = listOf(
        "Sending and receiving REST API payloads and saving app settings",
        "Storing structured logs and dataset records (`.jsonl`)"
      ),
      commonErrors = listOf(
        "Using single quotes `'{\"a\": 1}'`—valid JSON ALWAYS requires double quotes `\"a\"`!",
        "Confusing `loads` (string) with `load` (file) -> `TypeError` or `AttributeError`."
      ),
      practiceQuestions = listOf(
        "Try serializing a Python `set` `{1, 2}` and see why converting `list(my_set)` is needed first.",
        "Parse `'{\"items\": [10, 20, 30]}'` and print the sum of `items`."
      ),
      mcq = PythonLessonMcq(
        question = "Which `json` function parses a JSON **string** into a Python dictionary or list?",
        options = listOf("json.load()", "json.loads()", "json.dumps()", "json.parse()"),
        correctIndex = 1,
        explanation = "`json.loads()` ('load string') parses a JSON text string into Python objects (`json.load()` reads from a file)."
      )
    ),
    PythonLesson(
      id = "py_a_27",
      number = 27,
      level = PythonLevel.ADVANCED,
      topicName = "Virtual Environments",
      introduction = "Project A needs Django 4.2 while Project B needs Django 5.1—how do you keep libraries from clashing on the same laptop?",
      definition = "A virtual environment (`venv`) is an isolated Python folder containing its own `python` binary and `pip` site-packages so every project maintains independent dependency versions cleanly.",
      detailedExplanation = "Never install project libraries globally into system Python if you work on multiple projects! Create an isolated environment per project with `python -m venv .venv`, activate it, install packages, and freeze exact versions into `requirements.txt` via `pip freeze > requirements.txt` so teammates recreate the identical setup with `pip install -r requirements.txt`.",
      importantPoints = listOf(
        "Create: `python -m venv .venv` (built right into Python 3's `venv` module!).",
        "Activate macOS/Linux: `source .venv/bin/activate`; Windows: `.venv\\Scripts\\activate`.",
        "Always add `.venv/` to `.gitignore`—commit `requirements.txt` or `pyproject.toml`, never the `.venv` folder itself!"
      ),
      syntax = """# Terminal workflow:
# python -m venv .venv
# source .venv/bin/activate
# pip install -r requirements.txt""",
      exampleSummary = "Check Python executable prefix (`sys.prefix` vs `sys.base_prefix`) to detect active virtual environments.",
      workingProgram = """import sys
import venv

in_venv = sys.prefix != sys.base_prefix
print("Currently inside venv?", in_venv)
print("sys.prefix:", sys.prefix)
print("venv module ready:", hasattr(venv, "EnvBuilder"))""",
      expectedOutput = """Currently inside venv? False
sys.prefix: /usr
venv module ready: True""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("sys.prefix != sys.base_prefix", "Standard runtime check telling whether Python is running inside a virtual environment."),
        PythonLineExplanation("venv.EnvBuilder", "Built-in class powering `python -m venv`.")
      ),
      realWorldApplications = listOf(
        "Reproducible Docker builds and CI/CD pipelines using `requirements.txt`",
        "Keeping system OS tools (like Linux apt scripts) safe from broken package upgrades"
      ),
      commonErrors = listOf(
        "Forgetting to activate `.venv` before running `pip install`, installing packages globally by mistake.",
        "Committing huge `.venv/` folders into Git repositories."
      ),
      practiceQuestions = listOf(
        "Write the exact 4 terminal commands to create a venv, activate it on Linux/macOS, install `requests`, and export `requirements.txt`.",
        "Explain what `sys.prefix != sys.base_prefix` checks."
      ),
      mcq = PythonLessonMcq(
        question = "Which built-in command creates an isolated virtual environment named `.venv` in Python 3?",
        options = listOf("pip create .venv", "python -m venv .venv", "python --env .venv", "pip freeze .venv"),
        correctIndex = 1,
        explanation = "`python -m venv .venv` invokes Python's built-in `venv` module to create an isolated environment."
      )
    ),
    PythonLesson(
      id = "py_a_28",
      number = 28,
      level = PythonLevel.ADVANCED,
      topicName = "Python Libraries",
      introduction = "Python's superpower isn't just clean syntax—it's a universe of over 500,000 open-source libraries on PyPI plus a rich Standard Library.",
      definition = "A Python library is a curated collection of pre-written modules and packages—split between the built-in Standard Library and PyPI third-party ecosystem—that solve common engineering tasks fast.",
      detailedExplanation = "Before writing complex math, statistics, dates, or hashing from scratch, check the Standard Library (`math`, `statistics`, `datetime`, `collections`, `itertools`, `pathlib`, `hashlib`)! Beyond built-ins, PyPI hosts industry giants: **NumPy/Pandas** (Data), **Matplotlib/Seaborn** (Charts), **Requests/FastAPI/Django/Flask** (Web), and **PyTorch/scikit-learn** (AI/ML).",
      importantPoints = listOf(
        "Standard Library requires ZERO `pip install` (`collections`, `itertools`, `datetime`, `pathlib`).",
        "External libraries install cleanly via `pip install <pkg>`.",
        "Discover installed packages with `pip list`."
      ),
      syntax = """from collections import Counter, defaultdict
from itertools import combinations""",
      exampleSummary = "Use high-leverage Standard Library helpers (`itertools.combinations`, `hashlib`, `datetime`).",
      workingProgram = """from itertools import combinations
from collections import defaultdict
import hashlib

teams = list(combinations(["Asha", "Ben", "Kiran"], 2))
print("2-player pairs:", teams)

grouped = defaultdict(list)
for word in ["cat", "apple", "car", "ant"]:
    grouped[word[0]].append(word)
print("Grouped:", dict(grouped))

digest = hashlib.sha256(b"Pbrain").hexdigest()[:12]
print("SHA-256 prefix:", digest)""",
      expectedOutput = """2-player pairs: [('Asha', 'Ben'), ('Asha', 'Kiran'), ('Ben', 'Kiran')]
Grouped: {'c': ['cat', 'car'], 'a': ['apple', 'ant']}
SHA-256 prefix: ...""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("combinations(..., 2)", "Generates all unique 2-item combinations lazily."),
        PythonLineExplanation("defaultdict(list)", "Automatically initializes missing keys with an empty list."),
        PythonLineExplanation("hashlib.sha256(...).hexdigest()", "Computes secure cryptographic hash using built-in C-backed `hashlib`.")
      ),
      realWorldApplications = listOf(
        "Building production backends and analytics tools dramatically faster",
        "Choosing battle-tested standard library crypto (`secrets`, `hashlib`) over fragile custom code"
      ),
      commonErrors = listOf(
        "Installing 50 MB third-party libraries for tasks `collections` or `pathlib` already solve natively.",
        "Installing unmaintained packages without checking PyPI activity."
      ),
      practiceQuestions = listOf(
        "Use `itertools.permutations([1, 2, 3])` to list all orderings.",
        "Explore `datetime.date.today()` formatted with `.strftime(\"%d-%b-%Y\")`."
      ),
      mcq = PythonLessonMcq(
        question = "Where are Python third-party libraries like NumPy, Pandas, Flask, and Requests hosted and downloaded from?",
        options = listOf("npm", "PyPI (Python Package Index) via `pip`", "Maven Central", "NuGet"),
        correctIndex = 1,
        explanation = "`pip` installs community Python libraries directly from PyPI (pypi.org)."
      )
    ),
    PythonLesson(
      id = "py_a_29",
      number = 29,
      level = PythonLevel.ADVANCED,
      topicName = "NumPy",
      introduction = "Python lists store pointers scattered in memory; Data Science and AI demand lightning-fast C-speed numerical arrays.",
      definition = "NumPy (Numerical Python) provides the `ndarray`—a homogeneous, contiguous multi-dimensional array supporting vectorized math, broadcasting, linear algebra, and random sampling at C speed.",
      detailedExplanation = "Instead of writing slow Python `for` loops to multiply two 1,000,000-element vectors, NumPy runs `a * b` in optimized compiled C loops—often 50x–100x faster! NumPy underpins almost the entire AI/Data ecosystem (Pandas, scikit-learn, SciPy, PyTorch tensors). Standard convention imports it as `import numpy as np`.",
      importantPoints = listOf(
        "Standard alias: `import numpy as np`.",
        "Key concepts: `np.array()`, `shape`, `dtype`, `reshape()`, vectorization, broadcasting.",
        "`arr + 10` adds 10 to every element simultaneously without an explicit Python loop."
      ),
      syntax = """import numpy as np
a = np.array([10, 20, 30])
print(a * 2, a.mean())  # [20 40 60], 20.0""",
      exampleSummary = "Run real `numpy` if available or demonstrate equivalent vectorized array arithmetic cleanly.",
      workingProgram = """try:
    import numpy as np
    arr = np.array([[1, 2, 3], [4, 5, 6]])
    print("NumPy shape:", arr.shape, "| Sum:", arr.sum(), "| Doubled:\n", arr * 2)
except ImportError:
    # Portable pure-Python vector demo matching NumPy semantics
    arr = [[1, 2, 3], [4, 5, 6]]
    doubled = [[x * 2 for x in row] for row in arr]
    total = sum(x for row in arr for x in row)
    print("Array shape: (2, 3) | Sum:", total)
    print("Vectorized * 2:", doubled)""",
      expectedOutput = """Array shape: (2, 3) | Sum: 21
Vectorized * 2: [[2, 4, 6], [8, 10, 12]]""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("import numpy as np", "Standard community alias for NumPy."),
        PythonLineExplanation("arr * 2", "Element-wise vectorized multiplication across the entire 2D matrix.")
      ),
      realWorldApplications = listOf(
        "Matrix multiplication & image pixel tensors in AI/Computer Vision",
        "High-speed financial & physics simulations"
      ),
      commonErrors = listOf(
        "Mixing different data types in a single `np.array` silently coerces numbers to strings!",
        "Writing manual `for i in range(len(arr)):` loops instead of vectorized NumPy operations."
      ),
      practiceQuestions = listOf(
        "Write the NumPy code to create a 3x3 matrix of zeros using `np.zeros((3, 3))`.",
        "Explain what 'broadcasting' means when evaluating `np.array([1, 2, 3]) + 5`."
      ),
      mcq = PythonLessonMcq(
        question = "Why is NumPy dramatically faster than plain Python lists for numeric matrix math?",
        options = listOf("It disables Python syntax", "It stores homogeneous contiguous data and executes vectorized C loops", "It runs only in JavaScript", "It skips decimals"),
        correctIndex = 1,
        explanation = "NumPy `ndarray` packs uniform numeric bytes contiguously in RAM and runs vectorized loops in compiled C."
      )
    ),
    PythonLesson(
      id = "py_a_30",
      number = 30,
      level = PythonLevel.ADVANCED,
      topicName = "Pandas",
      introduction = "Imagine Excel spreadsheets inside Python—capable of filtering, grouping, and cleaning millions of CSV rows in 3 lines of code.",
      definition = "Pandas is Python's premier data analysis library built around `Series` (1D labeled column) and `DataFrame` (2D tabular spreadsheet with named columns and row indices).",
      detailedExplanation = "Standard alias is `import pandas as pd`. With Pandas, loading a dataset takes one line (`df = pd.read_csv(\"sales.csv\")`), filtering rows is crisp (`df[df[\"amount\"] > 500]`), handling missing cells uses `.fillna()` or `.dropna()`, and SQL-like summaries use `df.groupby(\"city\")[\"sales\"].sum()`.",
      importantPoints = listOf(
        "Standard alias: `import pandas as pd`.",
        "Core structures: `Series` (1D) and `DataFrame` (2D table).",
        "Top operations: `head()`, `describe()`, `fillna()`, `groupby()`, `merge()`."
      ),
      syntax = """import pandas as pd
df = pd.DataFrame({"name": ["Asha", "Dev"], "score": [91, 84]})
print(df[df["score"] > 85])""",
      exampleSummary = "Demonstrate DataFrame creation, filtering, and groupby aggregation cleanly.",
      workingProgram = """try:
    import pandas as pd
    df = pd.DataFrame([
        {"dept": "AI", "score": 92},
        {"dept": "Web", "score": 85},
        {"dept": "AI", "score": 96},
    ])
    print("AI Avg:", df[df["dept"] == "AI"]["score"].mean())
except ImportError:
    records = [{"dept": "AI", "score": 92}, {"dept": "Web", "score": 85}, {"dept": "AI", "score": 96}]
    ai_scores = [r["score"] for r in records if r["dept"] == "AI"]
    print("Filtered AI scores:", ai_scores, "| Mean:", sum(ai_scores) / len(ai_scores))""",
      expectedOutput = """Filtered AI scores: [92, 96] | Mean: 94.0""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("df[df[\"dept\"] == \"AI\"]", "Boolean mask filtering rows matching `'AI'`."),
        PythonLineExplanation("[\"score\"].mean()", "Computes column mean cleanly.")
      ),
      realWorldApplications = listOf(
        "Exploratory Data Analysis (EDA) and cleaning messy CSV/Excel reports",
        "Preparing training tables before feeding into scikit-learn"
      ),
      commonErrors = listOf(
        "Using `and`/`or` inside DataFrame boolean masks instead of bitwise `&`/`|` with parentheses `(df['a'] > 1) & (df['b'] < 5)`!",
        "Ignoring `SettingWithCopyWarning` when modifying slices without `.copy()` or `.loc[]`."
      ),
      practiceQuestions = listOf(
        "Write the Pandas call to fill missing `'age'` values with the median.",
        "Distinguish between a Pandas `Series` and a `DataFrame`."
      ),
      mcq = PythonLessonMcq(
        question = "What are the two fundamental data structures in Pandas?",
        options = listOf("Array and Matrix", "Series and DataFrame", "Table and Node", "Tuple and Set"),
        correctIndex = 1,
        explanation = "Pandas provides 1D `Series` and 2D tabular `DataFrame` structures."
      )
    ),
    PythonLesson(
      id = "py_a_31",
      number = 31,
      level = PythonLevel.ADVANCED,
      topicName = "Matplotlib",
      introduction = "Numbers in tables rarely reveal trends instantly—line charts, bar plots, and histograms make patterns jump off the screen.",
      definition = "Matplotlib (`matplotlib.pyplot as plt`) is Python's foundational 2D plotting library for generating customizable line charts, bar charts, scatter plots, histograms, and PNG/PDF figures.",
      detailedExplanation = "Whether exploring training loss curves in deep learning or monthly sales bars, `plt.plot(x, y)`, `plt.bar()`, `plt.scatter()`, `plt.title()`, `plt.xlabel()`, `plt.ylabel()`, and `plt.savefig(\"chart.png\")` give complete publication-grade control over every pixel, font, legend, and axis.",
      importantPoints = listOf(
        "Standard alias: `import matplotlib.pyplot as plt`.",
        "Key charts: `.plot()` (line), `.bar()`, `.scatter()`, `.hist()`, `.pie()`.",
        "Add context always: `.title()`, `.xlabel()`, `.ylabel()`, `.legend()`.",
        "Use `plt.savefig(\"out.png\")` on headless servers without displays."
      ),
      syntax = """import matplotlib.pyplot as plt
plt.plot([1, 2, 3], [10, 20, 35], marker="o")
plt.title("Weekly Progress")
plt.xlabel("Week"); plt.ylabel("Lessons")
plt.show()""",
      exampleSummary = "Demonstrate plotting setup and render a clean ASCII bar chart summary if Matplotlib GUI isn't attached.",
      workingProgram = """weeks = ["W1", "W2", "W3", "W4"]
lessons = [4, 7, 12, 16]
try:
    import matplotlib
    matplotlib.use("Agg")
    import matplotlib.pyplot as plt
    plt.bar(weeks, lessons)
    plt.title("Weekly Python Progress")
    print("Matplotlib figure ready with", len(weeks), "bars!")
except ImportError:
    print("Weekly Python Progress (Bar Visualization):")
    for w, count in zip(weeks, lessons):
        print(f"  {w} | {'#' * count} ({count})")""",
      expectedOutput = """Weekly Python Progress (Bar Visualization):
  W1 | #### (4)
  W2 | ####### (7)
  W3 | ############ (12)
  W4 | ################ (16)""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("matplotlib.use(\"Agg\")", "Selects non-GUI headless backend safe on Linux servers."),
        PythonLineExplanation("plt.bar(weeks, lessons)", "Maps categories on X-axis to numeric heights on Y-axis.")
      ),
      realWorldApplications = listOf(
        "Plotting ML model accuracy & loss epochs",
        "Exporting financial and scientific publication charts"
      ),
      commonErrors = listOf(
        "Calling `plt.savefig()` AFTER `plt.show()`—`show()` clears the figure leaving a blank white PNG!",
        "Forgetting axis labels or titles on charts."
      ),
      practiceQuestions = listOf(
        "Write the 4 `plt` calls to plot `x = [1, 2, 3]`, `y = [1, 4, 9]` with title `'Squares'`.",
        "Explain why `plt.savefig()` should come BEFORE `plt.show()`."
      ),
      mcq = PythonLessonMcq(
        question = "Which Matplotlib call exports the current chart to an image file on disk?",
        options = listOf("plt.export()", "plt.savefig(\"chart.png\")", "plt.write()", "plt.render()"),
        correctIndex = 1,
        explanation = "`plt.savefig(\"filename.png\")` writes the figure cleanly to disk."
      )
    ),
    PythonLesson(
      id = "py_a_32",
      number = 32,
      level = PythonLevel.ADVANCED,
      topicName = "Seaborn",
      introduction = "Matplotlib is customizable down to every line, while Seaborn gives you gorgeous statistical charts directly from Pandas DataFrames in one call.",
      definition = "Seaborn (`import seaborn as sns`) is a high-level statistical data visualization library built on top of Matplotlib with attractive default themes and tight Pandas integration.",
      detailedExplanation = "Where Matplotlib requires manual loops for grouped hues or correlation matrices, Seaborn makes `sns.heatmap(df.corr(), annot=True)`, `sns.boxplot()`, `sns.violinplot()`, `sns.histplot(kde=True)`, and `sns.pairplot(df, hue=\"species\")` effortless one-liners!",
      importantPoints = listOf(
        "Standard alias: `import seaborn as sns`.",
        "Works directly with DataFrame column names (`x='col1', y='col2', hue='category'`).",
        "Built specifically for statistical distributions, regressions, and correlation heatmaps."
      ),
      syntax = """import seaborn as sns
sns.set_theme(style="whitegrid")
sns.scatterplot(data=df, x="hours", y="score", hue="track")""",
      exampleSummary = "Demonstrate Seaborn statistical plotting API plus pure-Python correlation preview.",
      workingProgram = """try:
    import seaborn as sns
    print("Seaborn version:", sns.__version__)
except ImportError:
    hours = [1, 2, 3, 4, 5]
    scores = [55, 62, 74, 83, 95]
    mean_h = sum(hours) / len(hours)
    mean_s = sum(scores) / len(scores)
    cov = sum((h - mean_h) * (s - mean_s) for h, s in zip(hours, scores))
    print("Study hours -> Scores positive trend cov:", round(cov, 2))
    print("Seaborn tip: use sns.regplot(x=hours, y=scores) to plot trend line!")""",
      expectedOutput = """Study hours -> Scores positive trend cov: 25.25
Seaborn tip: use sns.regplot(x=hours, y=scores) to plot trend line!""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("sns.scatterplot(..., hue=\"track\")", "Automatically colors points by category and adds a legend."),
        PythonLineExplanation("sns.regplot(...)", "Plots scatter points with a linear regression fit and confidence band.")
      ),
      realWorldApplications = listOf(
        "Visualizing feature correlations (`sns.heatmap`) before ML training",
        "Comparing salary or score distributions cleanly with `sns.boxplot`"
      ),
      commonErrors = listOf(
        "Forgetting `plt.show()` after calling `sns.heatmap(...)` in standard `.py` scripts.",
        "Passing mismatched column name strings not present in `data=df`."
      ),
      practiceQuestions = listOf(
        "Name 3 statistical plot functions provided by Seaborn.",
        "Explain the `hue=` parameter in Seaborn plots."
      ),
      mcq = PythonLessonMcq(
        question = "Which visualization library builds directly on top of Matplotlib to make Pandas statistical plots and heatmaps effortless?",
        options = listOf("Requests", "Seaborn", "FastAPI", "SQLite"),
        correctIndex = 1,
        explanation = "Seaborn (`sns`) wraps Matplotlib with statistical defaults and direct Pandas DataFrame column mapping."
      )
    ),
    PythonLesson(
      id = "py_a_33",
      number = 33,
      level = PythonLevel.ADVANCED,
      topicName = "Requests",
      introduction = "Python's built-in `urllib` works, yet developers worldwide adore `requests` for making HTTP API calls feel effortless.",
      definition = "`requests` is Python's most famous third-party HTTP client library (`requests.get()`, `requests.post()`), simplifying headers, JSON bodies, query params, and error checking (`raise_for_status()`).",
      detailedExplanation = "Instead of manually encoding bytes and decoding UTF-8 streams, `resp = requests.get(url, params={\"q\": \"python\"}, timeout=10)` handles redirects, cookies, and `.json()` parsing in two crisp lines. Always pass `timeout=...` on every request and call `resp.raise_for_status()` to catch 4xx/5xx API failures cleanly.",
      importantPoints = listOf(
        "Install with `pip install requests`.",
        "Check `resp.status_code`, call `resp.raise_for_status()`, parse with `resp.json()`.",
        "Send JSON POST bodies cleanly via `requests.post(url, json=payload, timeout=10)`.",
        "Reuse TCP connections across calls with `requests.Session()`."
      ),
      syntax = """import requests
resp = requests.get("https://api.github.com/users/octocat", timeout=10)
resp.raise_for_status()
data = resp.json()""",
      exampleSummary = "Inspect real `requests` or standard `urllib.request.Request` payload preparation cleanly.",
      workingProgram = """import json
from urllib.request import Request

payload = {"language": "Python", "level": "Advanced"}
req = Request(
    url="https://api.pbrain.dev/submit",
    data=json.dumps(payload).encode("utf-8"),
    headers={"Content-Type": "application/json"},
    method="POST"
)
print("Prepared HTTP Method:", req.get_method())
print("Target URL:", req.full_url)
print("Body bytes:", len(req.data))""",
      expectedOutput = """Prepared HTTP Method: POST
Target URL: https://api.pbrain.dev/submit
Body bytes: 42""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("json.dumps(payload).encode(\"utf-8\")", "Serializes dictionary payload to UTF-8 bytes for HTTP POST."),
        PythonLineExplanation("Request(..., method=\"POST\")", "Builds an offline inspectable HTTP request safely.")
      ),
      realWorldApplications = listOf(
        "Consuming weather, payments, GitHub, and AI backend APIs",
        "Building automated webhook integrations and health monitors"
      ),
      commonErrors = listOf(
        "Omitting `timeout=10`, which can hang a script forever if the remote server stalls.",
        "Assuming `requests.get()` raises an exception on 404/500 automatically—you must call `resp.raise_for_status()`!"
      ),
      practiceQuestions = listOf(
        "Explain the difference between `data=` and `json=` arguments in `requests.post()`.",
        "Why is `requests.Session()` faster when calling the same API 100 times?"
      ),
      mcq = PythonLessonMcq(
        question = "Which method on a `requests.Response` object raises an `HTTPError` if status code is 4xx or 5xx?",
        options = listOf("resp.check()", "resp.raise_for_status()", "resp.validate()", "resp.throw()"),
        correctIndex = 1,
        explanation = "`response.raise_for_status()` raises an `HTTPError` for unsuccessful 4xx/5xx responses."
      )
    ),
    PythonLesson(
      id = "py_a_34",
      number = 34,
      level = PythonLevel.ADVANCED,
      topicName = "Flask",
      introduction = "Want to launch a Python web server or lightweight microservice API in under 10 lines of code?",
      definition = "Flask is a minimalist Python 'micro' web framework built on WSGI and Jinja2 templates that lets you map URL routes to functions using simple `@app.route(...)` decorators.",
      detailedExplanation = "Flask gives you clean routing, JSON responses (`jsonify()`), and request parsing without forcing a heavy project structure or fixed database ORM. Beginners love Flask because the entire starter server fits in 6 lines, while teams extend it cleanly using Flask Blueprints and extensions.",
      importantPoints = listOf(
        "Minimal core (`app = Flask(__name__)`).",
        "Route decorator: `@app.route(\"/api/hello\", methods=[\"GET\"])` or `@app.get(...)`.",
        "Uses Jinja2 templating (`render_template`) for HTML pages and `jsonify()` for REST APIs."
      ),
      syntax = """from flask import Flask, jsonify
app = Flask(__name__)

@app.get("/health")
def health():
    return jsonify({"status": "ok"})""",
      exampleSummary = "Simulate lightweight Flask-style route decorator registration in pure Python.",
      workingProgram = """routes = {}

def route(path):
    def decorator(fn):
        routes[path] = fn
        return fn
    return decorator

@route("/")
def home():
    return {"message": "Welcome to Pbrain Flask Demo"}

@route("/status")
def status():
    return {"ok": True, "framework": "Flask-style"}

print("Registered routes:", list(routes.keys()))
print("GET / ->", routes["/"]())
print("GET /status ->", routes["/status"]())""",
      expectedOutput = """Registered routes: ['/', '/status']
GET / -> {'message': 'Welcome to Pbrain Flask Demo'}
GET /status -> {'ok': True, 'framework': 'Flask-style'}""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("@route(\"/\")", "Demonstrates exactly how Flask's `@app.route` registers view functions internally."),
        PythonLineExplanation("routes[\"/\"]()", "Dispatches the matched route handler and returns dict/JSON.")
      ),
      realWorldApplications = listOf(
        "Deploying ML model inference REST endpoints quickly",
        "Microservices, internal dashboards, and startup prototypes"
      ),
      commonErrors = listOf(
        "Running Flask's built-in development server (`debug=True`) in public production instead of Gunicorn/Waitress.",
        "Returning plain unsupported types like integers instead of strings/dicts/Responses."
      ),
      practiceQuestions = listOf(
        "Add a `/about` route handler to the router above and invoke it.",
        "Explain what `jsonify()` sets on HTTP response headers."
      ),
      mcq = PythonLessonMcq(
        question = "How does Flask bind a URL path like `/users` to a Python handler function?",
        options = listOf("XML config only", "Decorator `@app.route(\"/users\")`", "Class inheritance only", "SQL triggers"),
        correctIndex = 1,
        explanation = "Flask maps URL endpoints to Python functions using `@app.route(...)` (or `@app.get`/`@app.post`) decorators."
      )
    ),
    PythonLesson(
      id = "py_a_35",
      number = 35,
      level = PythonLevel.ADVANCED,
      topicName = "Django",
      introduction = "When building full-scale web platforms with user accounts, admin dashboards, and ORM models, teams reach for Django.",
      definition = "Django is a high-level 'batteries-included' Python web framework following the **MVT (Model-View-Template)** architecture, shipping with an ORM, automatic Admin UI, authentication, and CSRF security built in.",
      detailedExplanation = "Instead of assembling 10 libraries yourself, Django provides `django-admin startproject mysite` with database migrations (`makemigrations` / `migrate`), an expressive ORM (`Student.objects.filter(active=True)`), and a ready-to-use `/admin` panel! Notice Django calls the controller a **View** and the HTML UI a **Template** (MVT).",
      importantPoints = listOf(
        "Architecture: **MVT** (Model = DB schema, View = business logic, Template = HTML UI).",
        "Includes built-in ORM, Auth system, Admin dashboard, and CSRF/XSS protection.",
        "CLI workflow: `python manage.py runserver`, `makemigrations`, `migrate`."
      ),
      syntax = """# models.py (Django ORM example)
from django.db import models
class Article(models.Model):
    title = models.CharField(max_length=120)
    published = models.BooleanField(default=True)""",
      exampleSummary = "Model Django's MVT flow (Model + View + URL pattern) concisely in runnable Python.",
      workingProgram = """class CourseModel:
    objects = [
        {"slug": "python", "title": "Complete Python", "lessons": 106},
        {"slug": "cpp", "title": "Complete C++", "lessons": 82},
    ]

def course_detail_view(slug):
    match = next((c for c in CourseModel.objects if c["slug"] == slug), None)
    if not match:
        return "404: Course Not Found"
    return f"<h1>{match['title']} ({match['lessons']} lessons)</h1>"

print("GET /courses/python ->", course_detail_view("python"))
print("GET /courses/go ->", course_detail_view("go"))""",
      expectedOutput = """GET /courses/python -> <h1>Complete Python (106 lessons)</h1>
GET /courses/go -> 404: Course Not Found""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("CourseModel.objects", "Simulates Django ORM manager query lookup."),
        PythonLineExplanation("course_detail_view(slug)", "Represents a Django View rendering dynamic template HTML.")
      ),
      realWorldApplications = listOf(
        "Powering massive content platforms (Instagram, Mozilla, Disqus)",
        "Rapidly shipping internal admin portals and SaaS apps"
      ),
      commonErrors = listOf(
        "Forgetting `python manage.py makemigrations` & `migrate` after editing `models.py`.",
        "Leaving `DEBUG = True` in production `settings.py`."
      ),
      practiceQuestions = listOf(
        "Explain what each letter in Django's MVT architecture stands for.",
        "Compare when you'd pick Flask vs Django."
      ),
      mcq = PythonLessonMcq(
        question = "Which architectural pattern does Django follow?",
        options = listOf("MVT (Model-View-Template)", "Singleton only", "Peer-to-Peer", "Microkernel"),
        correctIndex = 0,
        explanation = "Django uses the Model-View-Template (MVT) architecture."
      )
    ),
    PythonLesson(
      id = "py_a_36",
      number = 36,
      level = PythonLevel.ADVANCED,
      topicName = "FastAPI",
      introduction = "Modern APIs demand async speed, strict JSON input validation, and automatic Swagger API docs with zero extra writing.",
      definition = "FastAPI is a modern, high-performance Python ASGI web framework built on Starlette and Pydantic that uses Python type hints for automatic request validation, serialization, and interactive OpenAPI (`/docs`) generation.",
      detailedExplanation = "By writing standard Python type hints (`age: int`, `class Item(BaseModel):`), FastAPI validates incoming JSON automatically, returns clear 422 errors for invalid fields, supports `async def` non-blocking concurrency, and generates live Swagger UI docs at `/docs` automatically!",
      importantPoints = listOf(
        "Uses **ASGI** (`uvicorn main:app --reload`) and supports `async def`.",
        "Powered by **Pydantic** for strict runtime type validation.",
        "Auto-generates OpenAPI schema and Swagger UI at `/docs`."
      ),
      syntax = """from fastapi import FastAPI
from pydantic import BaseModel
app = FastAPI()

class UserIn(BaseModel):
    name: str
    age: int

@app.post("/users")
async def create_user(user: UserIn):
    return {"created": user.name}""",
      exampleSummary = "Demonstrate FastAPI's type-hinted validation concept in pure Python.",
      workingProgram = """def validate_payload(data: dict, schema: dict):
    for field, expected_type in schema.items():
        if field not in data or not isinstance(data[field], expected_type):
            raise TypeError(f"Field '{field}' must be {expected_type.__name__}")
    return data

schema = {"username": str, "age": int}
print("Valid:", validate_payload({"username": "Riya", "age": 21}, schema))
try:
    validate_payload({"username": "Riya", "age": "twenty"}, schema)
except TypeError as err:
    print("422 Validation Error:", err)""",
      expectedOutput = """Valid: {'username': 'Riya', 'age': 21}
422 Validation Error: Field 'age' must be int""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("isinstance(data[field], expected_type)", "Illustrates how Pydantic/FastAPI inspects type hints to catch bad payloads early."),
        PythonLineExplanation("schema = {\"username\": str, \"age\": int}", "Defines strict field contract just like a Pydantic `BaseModel`.")
      ),
      realWorldApplications = listOf(
        "High-throughput async REST APIs and LLM streaming backends",
        "Type-safe microservices with auto-documented `/docs` endpoints"
      ),
      commonErrors = listOf(
        "Calling blocking synchronous database drivers inside `async def` routes, stalling the event loop.",
        "Running FastAPI under a WSGI server instead of an ASGI server like `uvicorn`."
      ),
      practiceQuestions = listOf(
        "Compare Flask (WSGI) vs Django (full-stack MVT) vs FastAPI (async + Pydantic).",
        "Explain what FastAPI hosts automatically at `/docs`."
      ),
      mcq = PythonLessonMcq(
        question = "Which library powers FastAPI's automatic type-hint JSON validation and serialization?",
        options = listOf("Jinja2", "Pydantic", "Tkinter", "Matplotlib"),
        correctIndex = 1,
        explanation = "FastAPI uses Pydantic models and Python type annotations for request/response validation."
      )
    ),
    PythonLesson(
      id = "py_a_37",
      number = 37,
      level = PythonLevel.ADVANCED,
      topicName = "Unit Testing",
      introduction = "How do you refactor code confidently without wondering if you silently broke 5 existing features?",
      definition = "Unit testing verifies small individual functions and classes automatically in isolation using assertions—via Python's built-in `unittest` module or popular `pytest`.",
      detailedExplanation = "Python includes `import unittest` in the standard library! Subclass `unittest.TestCase`, write methods starting with `test_`, and assert expected behavior (`self.assertEqual`, `self.assertTrue`, `self.assertRaises`). Follow the **AAA** pattern: **Arrange** inputs, **Act** by calling code, **Assert** the outcome matches expectations.",
      importantPoints = listOf(
        "Built-in `unittest` uses `TestCase` subclasses and `self.assertEqual(actual, expected)`.",
        "Test method names MUST begin with `test_` so the test runner discovers them.",
        "Always test normal cases, edge cases (empty list, zero), and error cases (`assertRaises`)."
      ),
      syntax = """import unittest

class TestMath(unittest.TestCase):
    def test_add(self):
        self.assertEqual(2 + 3, 5)""",
      exampleSummary = "Run an actual `unittest.TestCase` suite programmatically using `unittest.TextTestRunner`.",
      workingProgram = """import unittest

def is_palindrome(word: str) -> bool:
    clean = word.strip().lower()
    return clean == clean[::-1]

class TestPalindrome(unittest.TestCase):
    def test_valid(self):
        self.assertTrue(is_palindrome("RaceCar"))

    def test_invalid(self):
        self.assertFalse(is_palindrome("Python"))

suite = unittest.defaultTestLoader.loadTestsFromTestCase(TestPalindrome)
result = unittest.TextTestRunner(verbosity=0).run(suite)
print(f"Ran {result.testsRun} tests | All passed? {result.wasSuccessful()}")""",
      expectedOutput = """Ran 2 tests | All passed? True""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("class TestPalindrome(unittest.TestCase):", "Groups related test methods into a `TestCase`."),
        PythonLineExplanation("self.assertTrue(is_palindrome(\"RaceCar\"))", "Asserts expected truthiness cleanly."),
        PythonLineExplanation("result.wasSuccessful()", "Returns True only when every test passes.")
      ),
      realWorldApplications = listOf(
        "Automated CI checks running before every GitHub pull request merge",
        "Preventing regression bugs in billing, auth, and sorting utilities"
      ),
      commonErrors = listOf(
        "Naming a test `check_valid()` instead of `test_valid()`—the runner ignores methods not starting with `test_`!",
        "Writing tests that depend on shared mutable state across test execution order."
      ),
      practiceQuestions = listOf(
        "Add a third test verifying `self.assertRaises(ZeroDivisionError, lambda: 1 / 0)`.",
        "Write unit tests for a `factorial(n)` function covering `0`, `1`, and `5`."
      ),
      mcq = PythonLessonMcq(
        question = "In Python's built-in `unittest` framework, what prefix must test method names start with?",
        options = listOf("check_", "test_", "assert_", "run_"),
        correctIndex = 1,
        explanation = "`unittest` test loaders discover methods inside `TestCase` whose names begin with `test_`."
      )
    ),
    PythonLesson(
      id = "py_a_38",
      number = 38,
      level = PythonLevel.ADVANCED,
      topicName = "Debugging",
      introduction = "Every developer hits bugs—great developers read tracebacks calmly and isolate the root cause in minutes instead of guessing.",
      definition = "Debugging is the systematic process of finding and fixing defects using Python tracebacks, `breakpoint()` / `pdb`, structured `logging`, and defensive `assert` statements.",
      detailedExplanation = "Read Python tracebacks from **bottom to top**: the bottom line names the exact exception (`KeyError`, `TypeError`), and the stack frame above shows the exact file, line number, and offending expression! Instead of deleting scattered `print()` statements later, use `import logging` (with `DEBUG`/`INFO`/`ERROR` levels) or drop `breakpoint()` in local IDEs to pause and inspect variables live.",
      importantPoints = listOf(
        "Read tracebacks bottom-up: exception type + cause sits at the bottom.",
        "`breakpoint()` launches Python's interactive `pdb` debugger (`n`=next, `c`=continue, `p var`=print).",
        "Prefer `logging.debug(...)` over `print()` in real applications.",
        "`traceback.format_exc()` captures full error details safely inside `except:` blocks."
      ),
      syntax = """import logging
logging.basicConfig(level=logging.INFO)
logging.info("Starting step 1")""",
      exampleSummary = "Capture a real formatted traceback safely and log structured debug diagnostics.",
      workingProgram = """import traceback

def buggy_avg(nums):
    return sum(nums) / len(nums)

try:
    buggy_avg([])
except ZeroDivisionError as exc:
    tb_lines = traceback.format_exc().strip().splitlines()
    print("Caught exception:", type(exc).__name__, "-", exc)
    print("Bottom traceback line:", tb_lines[-1])
    print("Failing call frame:", tb_lines[-2].strip())""",
      expectedOutput = """Caught exception: ZeroDivisionError - division by zero
Bottom traceback line: ZeroDivisionError: division by zero
Failing call frame: return sum(nums) / len(nums)""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("traceback.format_exc()", "Captures complete stack trace text cleanly inside an `except` block."),
        PythonLineExplanation("tb_lines[-1]", "Demonstrates why reading tracebacks from bottom up immediately reveals the root failure.")
      ),
      realWorldApplications = listOf(
        "Diagnosing production server crashes from structured Sentry/Cloud error logs",
        "Stepping through complex recursion or state mutations inside VS Code / PyCharm"
      ),
      commonErrors = listOf(
        "Reading only the top line of a traceback and ignoring the actual exception at the bottom.",
        "Leaving `breakpoint()` calls committed in production code!"
      ),
      practiceQuestions = listOf(
        "Fix `buggy_avg([])` so it returns `0.0` cleanly on an empty list.",
        "Use `repr(x)` while debugging to distinguish integer `42` from string `'42'`."
      ),
      mcq = PythonLessonMcq(
        question = "Which built-in Python function pauses local execution and opens the interactive debugger (`pdb`)?",
        options = listOf("pause()", "debug()", "breakpoint()", "halt()"),
        correctIndex = 2,
        explanation = "`breakpoint()` (Python 3.7+) drops cleanly into the interactive `pdb` debugger."
      )
    ),
    PythonLesson(
      id = "py_a_39",
      number = 39,
      level = PythonLevel.ADVANCED,
      topicName = "Memory Management",
      introduction = "How does Python reclaim unused RAM automatically without making you call `free()`, and why can circular references still matter?",
      definition = "Python manages memory automatically in a private heap using **reference counting** as its primary mechanism paired with a **cyclic garbage collector (`gc`)** to clean circular reference loops.",
      detailedExplanation = "Every Python object keeps a reference count—checkable with `sys.getrefcount(obj)`. Whenever a variable points to an object, its count increments; when variables go out of scope or are deleted (`del`), the count drops. The instant refcount reaches `0`, CPython frees the memory immediately! Because reference cycles (`a.ref = b; b.ref = a`) never hit 0 alone, Python's generational `gc` module periodically detects and sweeps unreachable cycles.",
      importantPoints = listOf(
        "Primary mechanism: **Reference Counting** (immediate cleanup at refcount == 0).",
        "Secondary mechanism: **Generational Cyclic Garbage Collector (`gc`)** breaks reference cycles.",
        "Use `sys.getrefcount(x)` (always +1 for the temporary function argument) and `sys.getsizeof(x)`.",
        "Use generators & `__slots__` on classes to slash RAM in large workloads."
      ),
      syntax = """import sys, gc
x = [1, 2, 3]
print("Bytes:", sys.getsizeof(x))
print("Refs:", sys.getrefcount(x))""",
      exampleSummary = "Inspect live object reference counts, byte sizes, and `__slots__` memory savings.",
      workingProgram = """import sys, gc

data = [10, 20, 30]
print("Refcount with 1 var (+arg):", sys.getrefcount(data))
alias = data
print("Refcount with 2 vars (+arg):", sys.getrefcount(data))
del alias
print("After del alias (+arg):", sys.getrefcount(data))

class RegularPoint:
    def __init__(self, x, y): self.x, self.y = x, y

class SlottedPoint:
    __slots__ = ("x", "y")
    def __init__(self, x, y): self.x, self.y = x, y

print("GC tracked generations:", gc.get_count())
print("SlottedPoint omits per-object __dict__:", not hasattr(SlottedPoint(1, 2), "__dict__"))""",
      expectedOutput = """Refcount with 1 var (+arg): 2
Refcount with 2 vars (+arg): 3
After del alias (+arg): 2
GC tracked generations: ...
SlottedPoint omits per-object __dict__: True""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("sys.getrefcount(data)", "Shows reference count increasing when `alias = data` runs and dropping after `del alias`."),
        PythonLineExplanation("__slots__ = (\"x\", \"y\")", "Eliminates per-instance `__dict__` overhead when creating millions of small objects.")
      ),
      realWorldApplications = listOf(
        "Optimizing memory footprint in huge ML data loaders and high-frequency trading objects",
        "Breaking accidental memory leaks in caches using `weakref` or bounded `lru_cache`"
      ),
      commonErrors = listOf(
        "Assuming `del x` immediately deletes the object if other aliases or list references still point to it!",
        "Unbounded global caches or `@lru_cache(maxsize=None)` growing RAM indefinitely."
      ),
      practiceQuestions = listOf(
        "Compare `sys.getsizeof([x for x in range(1000)])` vs `sys.getsizeof((x for x in range(1000)))`.",
        "Explain why reference counting alone cannot free two objects pointing to each other (`a.next = b; b.next = a`)."
      ),
      mcq = PythonLessonMcq(
        question = "What are the TWO mechanisms CPython uses together for automatic memory management?",
        options = listOf(
          "Manual free() and pointers",
          "Reference Counting and Generational Cyclic Garbage Collection (`gc`)",
          "Stack pointers and virtual swaps",
          "Bytecode compression only"
        ),
        correctIndex = 1,
        explanation = "CPython immediately frees objects whose reference count drops to 0, while the cyclic `gc` detects and collects reference cycles."
      )
    )
  )
}
