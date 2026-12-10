package com.example.data

import com.example.model.PythonMiniProject

object PythonMiniProjectsData {
  val projects: List<PythonMiniProject> = listOf(
    PythonMiniProject(
      id = "py_proj_01",
      number = 1,
      title = "Smart Scientific Calculator",
      difficulty = "Beginner",
      projectDescription = "A command-driven Python calculator supporting arithmetic operations (+, -, *, /, //, %, **) with division-by-zero protection and clean operation history.",
      requirements = listOf(
        "Support basic operators (+, -, *, /) plus floor division (//), modulo (%), and power (**).",
        "Validate division or modulo by zero without crashing.",
        "Process multiple expressions from stdin and print an execution history summary."
      ),
      sourceCode = """import sys

def calculate(op, a, b):
    if op == "+":
        return a + b
    if op == "-":
        return a - b
    if op == "*":
        return a * b
    if op == "/":
        if b == 0:
            raise ZeroDivisionError("Cannot divide by zero")
        return a / b
    if op == "//":
        if b == 0:
            raise ZeroDivisionError("Cannot floor-divide by zero")
        return a // b
    if op == "%":
        if b == 0:
            raise ZeroDivisionError("Cannot modulo by zero")
        return a % b
    if op == "**":
        return a ** b
    raise ValueError(f"Unsupported operator: {op}")

history = []
for raw in sys.stdin:
    line = raw.strip()
    if not line or line.lower() == "quit":
        break
    parts = line.split()
    if len(parts) != 3:
        print("Invalid format. Use: <num1> <op> <num2>")
        continue
    a_str, op, b_str = parts
    try:
        a, b = float(a_str), float(b_str)
        res = calculate(op, a, b)
        entry = f"{a:g} {op} {b:g} = {res:g}"
        history.append(entry)
        print(entry)
    except Exception as exc:
        print(f"Error: {exc}")

print(f"Total calculations: {len(history)}")""",
      sampleStdin = "12 + 8\n25 * 4\n10 / 0\n2 ** 5\nquit",
      stepByStepExplanation = listOf(
        "Define `calculate(op, a, b)` using clean conditionals for each arithmetic operator.",
        "Raise explicit `ZeroDivisionError` and `ValueError` exceptions instead of silently failing.",
        "Read commands line-by-line from `sys.stdin` until `quit` or EOF.",
        "Format numbers compactly with `:g` and track every valid result in `history`."
      ),
      howToRun = "Enter one expression per line formatted as `<num1> <op> <num2>` and end with `quit` in Custom Input (stdin).",
      expectedOutput = """12 + 8 = 20
25 * 4 = 100
Error: Cannot divide by zero
2 ** 5 = 32
Total calculations: 3"""
    ),

    PythonMiniProject(
      id = "py_proj_02",
      number = 2,
      title = "Student Management System",
      difficulty = "Beginner – Intermediate",
      projectDescription = "An OOP-powered Student Management System supporting adding students, looking up records by roll number, updating scores, and ranking class toppers.",
      requirements = listOf(
        "Model each student cleanly with roll number, name, marks, and computed grade.",
        "Support commands: ADD <roll> <name> <marks>, LIST, TOPPER, AVG.",
        "Calculate class average and topper accurately."
      ),
      sourceCode = """import sys

class Student:
    def __init__(self, roll, name, marks):
        self.roll = int(roll)
        self.name = name
        self.marks = float(marks)

    def grade(self):
        if self.marks >= 90:
            return "A+"
        if self.marks >= 75:
            return "A"
        if self.marks >= 60:
            return "B"
        if self.marks >= 40:
            return "C"
        return "F"

    def __str__(self):
        return f"#{self.roll} {self.name} | Marks: {self.marks:g} | Grade: {self.grade()}"

class StudentRegistry:
    def __init__(self):
        self.students = {}

    def add(self, roll, name, marks):
        s = Student(roll, name, marks)
        self.students[s.roll] = s
        print(f"Added: {s}")

    def list_all(self):
        print("--- Student Roster ---")
        for roll in sorted(self.students):
            print(self.students[roll])

    def show_topper(self):
        if not self.students:
            print("No students found.")
            return
        top = max(self.students.values(), key=lambda s: s.marks)
        print(f"Class Topper: {top.name} ({top.marks:g})")

    def show_average(self):
        if not self.students:
            print("Average: 0")
            return
        avg = sum(s.marks for s in self.students.values()) / len(self.students)
        print(f"Class Average: {avg:.2f}")

registry = StudentRegistry()
for raw in sys.stdin:
    parts = raw.strip().split()
    if not parts:
        continue
    cmd = parts[0].upper()
    if cmd == "ADD" and len(parts) == 4:
        registry.add(parts[1], parts[2], parts[3])
    elif cmd == "LIST":
        registry.list_all()
    elif cmd == "TOPPER":
        registry.show_topper()
    elif cmd == "AVG":
        registry.show_average()""",
      sampleStdin = "ADD 101 Aarav 92\nADD 102 Diya 84\nADD 103 Kabir 76\nLIST\nTOPPER\nAVG",
      stepByStepExplanation = listOf(
        "Create a `Student` class encapsulating attributes and grade calculation logic.",
        "Use a dictionary in `StudentRegistry` keyed by roll number for O(1) lookup and duplicate prevention.",
        "Use `max(..., key=lambda s: s.marks)` to identify the highest-scoring student.",
        "Parse structured CLI commands from `sys.stdin` cleanly."
      ),
      howToRun = "Provide `ADD <roll> <name> <marks>`, `LIST`, `TOPPER`, and `AVG` commands via Custom Input (stdin).",
      expectedOutput = """Added: #101 Aarav | Marks: 92 | Grade: A+
Added: #102 Diya | Marks: 84 | Grade: A
Added: #103 Kabir | Marks: 76 | Grade: A
--- Student Roster ---
#101 Aarav | Marks: 92 | Grade: A+
#102 Diya | Marks: 84 | Grade: A
#103 Kabir | Marks: 76 | Grade: A
Class Topper: Aarav (92)
Class Average: 84.00"""
    ),

    PythonMiniProject(
      id = "py_proj_03",
      number = 3,
      title = "Library Management System",
      difficulty = "Intermediate",
      projectDescription = "Track library book inventory, issue books to members, return copies, and prevent borrowing when stock hits zero.",
      requirements = listOf(
        "Maintain catalog mapping ISBN/ID to book title, author, and available copies.",
        "Support ISSUE, RETURN, ADD_BOOK, and CATALOG commands.",
        "Prevent issuing books with 0 available stock."
      ),
      sourceCode = """import sys

class Book:
    def __init__(self, book_id, title, copies):
        self.book_id = book_id
        self.title = title
        self.copies = int(copies)

class Library:
    def __init__(self):
        self.catalog = {}

    def add_book(self, book_id, title, copies):
        if book_id in self.catalog:
            self.catalog[book_id].copies += int(copies)
        else:
            self.catalog[book_id] = Book(book_id, title, copies)
        print(f"Stocked {title} (copies={self.catalog[book_id].copies})")

    def issue_book(self, book_id, member):
        book = self.catalog.get(book_id)
        if not book:
            print(f"Book {book_id} not found.")
        elif book.copies <= 0:
            print(f"Unavailable: {book.title} has 0 copies left.")
        else:
            book.copies -= 1
            print(f"Issued '{book.title}' to {member} (remaining={book.copies})")

    def return_book(self, book_id):
        book = self.catalog.get(book_id)
        if book:
            book.copies += 1
            print(f"Returned '{book.title}' (copies={book.copies})")

    def show_catalog(self):
        print("=== Library Catalog ===")
        for b in self.catalog.values():
            print(f"[{b.book_id}] {b.title} -> {b.copies} available")

lib = Library()
for raw in sys.stdin:
    parts = raw.strip().split("|")
    if not parts or not parts[0]:
        continue
    cmd = parts[0].strip().upper()
    if cmd == "ADD" and len(parts) == 4:
        lib.add_book(parts[1].strip(), parts[2].strip(), parts[3].strip())
    elif cmd == "ISSUE" and len(parts) == 3:
        lib.issue_book(parts[1].strip(), parts[2].strip())
    elif cmd == "RETURN" and len(parts) == 2:
        lib.return_book(parts[1].strip())
    elif cmd == "CATALOG":
        lib.show_catalog()""",
      sampleStdin = "ADD|B1|Fluent Python|2\nADD|B2|Clean Code|1\nISSUE|B2|Riya\nISSUE|B2|Aman\nRETURN|B2\nCATALOG",
      stepByStepExplanation = listOf(
        "Use `|` pipe delimiters in stdin so multi-word book titles parse cleanly.",
        "Encapsulate inventory updates inside `Library` methods.",
        "Enforce zero-stock validation on `issue_book` and increment copies on `return_book`."
      ),
      howToRun = "Use pipe-delimited commands: `ADD|ID|Title|Copies`, `ISSUE|ID|Member`, `RETURN|ID`, `CATALOG`.",
      expectedOutput = """Stocked Fluent Python (copies=2)
Stocked Clean Code (copies=1)
Issued 'Clean Code' to Riya (remaining=0)
Unavailable: Clean Code has 0 copies left.
Returned 'Clean Code' (copies=1)
=== Library Catalog ===
[B1] Fluent Python -> 2 available
[B2] Clean Code -> 1 available"""
    ),

    PythonMiniProject(
      id = "py_proj_04",
      number = 4,
      title = "Banking System with Custom Exceptions",
      difficulty = "Intermediate",
      projectDescription = "Simulate secure bank accounts supporting deposits, withdrawals, transfers between accounts, custom insufficient-balance exceptions, and mini-statements.",
      requirements = listOf(
        "Create a custom `InsufficientFundsError` exception class.",
        "Support DEPOSIT, WITHDRAW, TRANSFER, and STATEMENT operations.",
        "Maintain an immutable transaction log per account."
      ),
      sourceCode = """import sys

class InsufficientFundsError(Exception):
    pass

class BankAccount:
    def __init__(self, acc_no, holder, balance=0.0):
        self.acc_no = acc_no
        self.holder = holder
        self.balance = float(balance)
        self.transactions = [f"OPEN: +{self.balance:g}"]

    def deposit(self, amount):
        if amount <= 0:
            raise ValueError("Deposit must be positive")
        self.balance += amount
        self.transactions.append(f"DEPOSIT: +{amount:g} (bal={self.balance:g})")

    def withdraw(self, amount):
        if amount <= 0:
            raise ValueError("Withdrawal must be positive")
        if amount > self.balance:
            raise InsufficientFundsError(f"{self.holder} balance {self.balance:g} < {amount:g}")
        self.balance -= amount
        self.transactions.append(f"WITHDRAW: -{amount:g} (bal={self.balance:g})")

    def transfer_to(self, other, amount):
        self.withdraw(amount)
        other.deposit(amount)

accounts = {}
for raw in sys.stdin:
    parts = raw.strip().split()
    if not parts:
        continue
    cmd = parts[0].upper()
    try:
        if cmd == "CREATE" and len(parts) == 4:
            accounts[parts[1]] = BankAccount(parts[1], parts[2], parts[3])
            print(f"Account {parts[1]} opened for {parts[2]} with {parts[3]}")
        elif cmd == "DEPOSIT" and len(parts) == 3:
            accounts[parts[1]].deposit(float(parts[2]))
            print(f"{parts[1]} balance: {accounts[parts[1]].balance:g}")
        elif cmd == "WITHDRAW" and len(parts) == 3:
            accounts[parts[1]].withdraw(float(parts[2]))
            print(f"{parts[1]} balance: {accounts[parts[1]].balance:g}")
        elif cmd == "TRANSFER" and len(parts) == 4:
            accounts[parts[1]].transfer_to(accounts[parts[2]], float(parts[3]))
            print(f"Transferred {parts[3]} from {parts[1]} to {parts[2]}")
        elif cmd == "STATEMENT" and len(parts) == 2:
            acc = accounts[parts[1]]
            print(f"Statement for {acc.holder} ({acc.acc_no}): " + "; ".join(acc.transactions))
    except Exception as exc:
        print(f"Transaction Failed: {exc}")""",
      sampleStdin = "CREATE A101 Maya 1000\nCREATE A102 Neil 500\nDEPOSIT A101 250\nTRANSFER A101 A102 400\nWITHDRAW A102 2000\nSTATEMENT A101",
      stepByStepExplanation = listOf(
        "Subclass `Exception` to define domain-specific `InsufficientFundsError`.",
        "Re-use `withdraw` and `deposit` inside `transfer_to` so atomic validation executes automatically.",
        "Wrap stdin command execution in `try/except` so failed transactions never crash the bank session."
      ),
      howToRun = "Provide `CREATE`, `DEPOSIT`, `WITHDRAW`, `TRANSFER`, and `STATEMENT` commands in stdin.",
      expectedOutput = """Account A101 opened for Maya with 1000
Account A102 opened for Neil with 500
A101 balance: 1250
Transferred 400 from A101 to A102
Transaction Failed: Neil balance 900 < 2000
Statement for Maya (A101): OPEN: +1000; DEPOSIT: +250 (bal=1250); WITHDRAW: -400 (bal=850)"""
    ),

    PythonMiniProject(
      id = "py_proj_05",
      number = 5,
      title = "Interactive Quiz Application",
      difficulty = "Beginner",
      projectDescription = "Run a multi-question quiz engine that reads answers from stdin, scores responses, displays immediate feedback, and assigns a performance badge.",
      requirements = listOf(
        "Store questions cleanly as structured dictionaries/tuples.",
        "Compare user choices case-insensitively against the answer key.",
        "Calculate percentage score and award a pass/distinction message."
      ),
      sourceCode = """import sys

quiz_bank = [
    ("What keyword defines a function in Python?", "A) func  B) def  C) function  D) lambda", "B"),
    ("Which collection type is ordered and immutable?", "A) list  B) set  C) tuple  D) dict", "C"),
    ("What does len({1, 1, 2, 3}) return?", "A) 4  B) 3  C) 2  D) Error", "B"),
    ("Which operator performs floor division?", "A) /  B) %  C) //  D) **", "C"),
]

answers = [line.strip().upper() for line in sys.stdin if line.strip()]
score = 0

for idx, (q, opts, correct) in enumerate(quiz_bank, start=1):
    given = answers[idx - 1] if idx - 1 < len(answers) else "-"
    is_right = given == correct
    if is_right:
        score += 1
    status = "Correct" if is_right else f"Wrong (Ans: {correct})"
    print(f"Q{idx}: {q} -> Your answer: {given} [{status}]")

pct = (score / len(quiz_bank)) * 100
badge = "Gold" if pct >= 75 else "Silver" if pct >= 50 else "Keep Practicing"
print(f"Final Score: {score}/{len(quiz_bank)} ({pct:.0f}%) - Badge: {badge}")""",
      sampleStdin = "B\nC\nA\nC",
      stepByStepExplanation = listOf(
        "Model questions cleanly as a list of `(prompt, options, answer)` tuples.",
        "Collect answers from `sys.stdin` and normalize whitespace and casing with `.strip().upper()`.",
        "Iterate using `enumerate(..., start=1)` to compare answers and accumulate the total score."
      ),
      howToRun = "Enter 4 answer letters (`A`, `B`, `C`, or `D`), one per line, in Custom Input (stdin).",
      expectedOutput = """Q1: What keyword defines a function in Python? -> Your answer: B [Correct]
Q2: Which collection type is ordered and immutable? -> Your answer: C [Correct]
Q3: What does len({1, 1, 2, 3}) return? -> Your answer: A [Wrong (Ans: B)]
Q4: Which operator performs floor division? -> Your answer: C [Correct]
Final Score: 3/4 (75%) - Badge: Gold"""
    ),

    PythonMiniProject(
      id = "py_proj_06",
      number = 6,
      title = "Contact Book Manager",
      difficulty = "Beginner – Intermediate",
      projectDescription = "Build a searchable Python Contact Book with duplicate check, prefix/substring search, update, and deletion operations.",
      requirements = listOf(
        "Store name -> {phone, email} entries in a dictionary.",
        "Support ADD, SEARCH, DELETE, and LIST commands.",
        "Support case-insensitive partial name search."
      ),
      sourceCode = """import sys

contacts = {}

for raw in sys.stdin:
    parts = [p.strip() for p in raw.strip().split("|")]
    if not parts or not parts[0]:
        continue
    cmd = parts[0].upper()
    if cmd == "ADD" and len(parts) == 4:
        name, phone, email = parts[1], parts[2], parts[3]
        contacts[name] = {"phone": phone, "email": email}
        print(f"Saved {name}")
    elif cmd == "SEARCH" and len(parts) == 2:
        q = parts[1].lower()
        matches = [(n, d) for n, d in contacts.items() if q in n.lower()]
        print(f"Search '{parts[1]}': {len(matches)} found")
        for n, d in matches:
            print(f"  {n}: {d['phone']} ({d['email']})")
    elif cmd == "DELETE" and len(parts) == 2:
        removed = contacts.pop(parts[1], None)
        print(f"Deleted {parts[1]}" if removed else f"{parts[1]} not found")
    elif cmd == "LIST":
        print(f"All Contacts ({len(contacts)}):")
        for n in sorted(contacts):
            d = contacts[n]
            print(f"  {n} -> {d['phone']}")""",
      sampleStdin = "ADD|Ananya Rao|9876500001|ananya@mail.com\nADD|Vikram Das|9876500002|vikram@mail.com\nSEARCH|ana\nDELETE|Vikram Das\nLIST",
      stepByStepExplanation = listOf(
        "Store structured contact details in nested dictionaries keyed by contact name.",
        "Use a list comprehension checking `q in n.lower()` for instant substring search.",
        "Use `.pop(name, None)` to remove entries safely even if a name does not exist."
      ),
      howToRun = "Enter pipe-delimited commands: `ADD|Name|Phone|Email`, `SEARCH|query`, `DELETE|Name`, `LIST`.",
      expectedOutput = """Saved Ananya Rao
Saved Vikram Das
Search 'ana': 1 found
  Ananya Rao: 9876500001 (ananya@mail.com)
Deleted Vikram Das
All Contacts (1):
  Ananya Rao -> 9876500001"""
    ),

    PythonMiniProject(
      id = "py_proj_07",
      number = 7,
      title = "To-Do Task Manager",
      difficulty = "Beginner",
      projectDescription = "Manage daily tasks with priority tags, task completion toggling, and status filtering.",
      requirements = listOf(
        "Create tasks with auto-incrementing IDs and priority tags.",
        "Support ADD, DONE, DELETE, and VIEW commands.",
        "Display completion summary (done vs pending counts)."
      ),
      sourceCode = """import sys

tasks = []
next_id = 1

for raw in sys.stdin:
    parts = [p.strip() for p in raw.strip().split("|")]
    if not parts or not parts[0]:
        continue
    cmd = parts[0].upper()
    if cmd == "ADD" and len(parts) >= 2:
        prio = parts[2] if len(parts) > 2 else "Medium"
        tasks.append({"id": next_id, "title": parts[1], "prio": prio, "done": False})
        print(f"Added #{next_id}: {parts[1]} [{prio}]")
        next_id += 1
    elif cmd == "DONE" and len(parts) == 2:
        tid = int(parts[1])
        for t in tasks:
            if t["id"] == tid:
                t["done"] = True
                print(f"Completed #{tid}: {t['title']}")
    elif cmd == "VIEW":
        done_count = sum(1 for t in tasks if t["done"])
        print(f"=== To-Do List ({done_count}/{len(tasks)} done) ===")
        for t in tasks:
            mark = "x" if t["done"] else " "
            print(f"[{mark}] #{t['id']} {t['title']} ({t['prio']})")""",
      sampleStdin = "ADD|Finish Python Loops|High\nADD|Solve 3 Practice Problems|Medium\nDONE|1\nVIEW",
      stepByStepExplanation = listOf(
        "Represent each task as a dictionary containing `id`, `title`, `prio`, and `done` boolean.",
        "Increment `next_id` monotonically so IDs remain stable.",
        "Compute done count via generator expression `sum(1 for t in tasks if t['done'])`."
      ),
      howToRun = "Provide `ADD|Title|Priority`, `DONE|ID`, and `VIEW` commands in stdin.",
      expectedOutput = """Added #1: Finish Python Loops [High]
Added #2: Solve 3 Practice Problems [Medium]
Completed #1: Finish Python Loops
=== To-Do List (1/2 done) ===
[x] #1 Finish Python Loops (High)
[ ] #2 Solve 3 Practice Problems (Medium)"""
    ),

    PythonMiniProject(
      id = "py_proj_08",
      number = 8,
      title = "Personal Expense Tracker",
      difficulty = "Intermediate",
      projectDescription = "Log daily expenses by category, calculate category-wise totals using `defaultdict`, identify the top spending category, and export a summary report.",
      requirements = listOf(
        "Record dated or categorized expenses cleanly.",
        "Aggregate totals per category using `collections.defaultdict`.",
        "Report total spend, top category, and category percentage breakdown."
      ),
      sourceCode = """import sys
from collections import defaultdict

expenses = []
by_category = defaultdict(float)

for raw in sys.stdin:
    parts = [p.strip() for p in raw.strip().split(",")]
    if len(parts) != 3:
        continue
    cat, desc, amt_str = parts
    amt = float(amt_str)
    expenses.append((cat, desc, amt))
    by_category[cat] += amt

total = sum(by_category.values())
print(f"Total Entries: {len(expenses)} | Total Spent: {total:.2f}")
for cat, val in sorted(by_category.items(), key=lambda item: -item[1]):
    pct = (val / total * 100) if total > 0 else 0
    print(f"  {cat}: {val:.2f} ({pct:.1f}%)")
if by_category:
    top_cat = max(by_category, key=by_category.get)
    print(f"Highest Category: {top_cat}")""",
      sampleStdin = "Food,Lunch,250\nTransport,Metro Pass,120\nFood,Coffee,130\nBooks,Python Guide,500",
      stepByStepExplanation = listOf(
        "Use `collections.defaultdict(float)` so new categories automatically start at `0.0`.",
        "Sort category summaries descending by spent amount.",
        "Guard percentage calculations against zero total spend."
      ),
      howToRun = "Enter CSV expense lines (`Category,Item,Amount`) via Custom Input (stdin).",
      expectedOutput = """Total Entries: 4 | Total Spent: 1000.00
  Books: 500.00 (50.0%)
  Food: 380.00 (38.0%)
  Transport: 120.00 (12.0%)
Highest Category: Books"""
    ),

    PythonMiniProject(
      id = "py_proj_09",
      number = 9,
      title = "Number Guessing Game",
      difficulty = "Beginner",
      projectDescription = "Play a deterministic-seedable guessing game with higher/lower hints, attempt counting, and win/loss evaluation.",
      requirements = listOf(
        "Generate or accept a secret target integer between 1 and 100.",
        "Read player guesses and return Too Low / Too High / Correct feedback.",
        "Cap maximum attempts cleanly."
      ),
      sourceCode = """import random
import sys

lines = [line.strip() for line in sys.stdin if line.strip()]
seed_val = int(lines[0]) if lines else 42
random.seed(seed_val)
secret = random.randint(1, 100)
guesses = [int(x) for x in lines[1:]]

print(f"Game Started (Target generated in 1..100)")
max_attempts = 5
won = False

for attempt, guess in enumerate(guesses[:max_attempts], start=1):
    if guess < secret:
        print(f"Attempt {attempt} ({guess}): Too Low")
    elif guess > secret:
        print(f"Attempt {attempt} ({guess}): Too High")
    else:
        print(f"Attempt {attempt} ({guess}): Correct! You won in {attempt} tries.")
        won = True
        break

if not won:
    print(f"Game Over! The secret number was {secret}.")""",
      sampleStdin = "10\n50\n75\n74",
      stepByStepExplanation = listOf(
        "Use Python's `random` module with a reproducible seed on line 1 for predictable testing.",
        "Limit guesses cleanly using slicing `guesses[:max_attempts]`.",
        "Provide instant directional hints (`Too Low` / `Too High`) on every guess."
      ),
      howToRun = "Line 1 is the RNG seed (e.g., `10`), followed by your guesses on subsequent lines.",
      expectedOutput = """Game Started (Target generated in 1..100)
Attempt 1 (50): Too Low
Attempt 2 (75): Too High
Attempt 3 (74): Correct! You won in 3 tries."""
    ),

    PythonMiniProject(
      id = "py_proj_10",
      number = 10,
      title = "Cryptographic Password Generator",
      difficulty = "Intermediate",
      projectDescription = "Generate strong passwords guaranteeing uppercase, lowercase, digits, and symbols using `secrets`, plus check password strength criteria.",
      requirements = listOf(
        "Use Python's `secrets` module (CSPRNG) when picking characters.",
        "Guarantee at least 1 lowercase, 1 uppercase, 1 digit, and 1 symbol for lengths >= 8.",
        "Include a password strength analyzer function."
      ),
      sourceCode = """import secrets
import string

def evaluate_strength(pwd):
    score = 0
    score += len(pwd) >= 8
    score += any(c.islower() for c in pwd)
    score += any(c.isupper() for c in pwd)
    score += any(c.isdigit() for c in pwd)
    score += any(c in "!@#$%^&*-_" for c in pwd)
    if score == 5:
        return "Strong"
    if score >= 3:
        return "Medium"
    return "Weak"

def generate_password(length=12):
    if length < 8:
        raise ValueError("Password length must be at least 8")
    symbols = "!@#$%^&*-_"
    pool = string.ascii_lowercase + string.ascii_uppercase + string.digits + symbols
    chars = [
        secrets.choice(string.ascii_lowercase),
        secrets.choice(string.ascii_uppercase),
        secrets.choice(string.digits),
        secrets.choice(symbols),
    ]
    chars.extend(secrets.choice(pool) for _ in range(length - 4))
    secrets.SystemRandom().shuffle(chars)
    return "".join(chars)

length = int(input().strip() or "12")
pwd = generate_password(length)
print("Length:", len(pwd))
print("Has Lower/Upper/Digit/Symbol:", all([
    any(c.islower() for c in pwd),
    any(c.isupper() for c in pwd),
    any(c.isdigit() for c in pwd),
    any(c in "!@#$%^&*-_" for c in pwd),
]))
print("Strength Rating:", evaluate_strength(pwd))""",
      sampleStdin = "12",
      stepByStepExplanation = listOf(
        "Prefer `secrets` over `random` for security-sensitive tokens and passwords.",
        "Seed the character list with one character from every required class before filling the rest.",
        "Shuffle via `secrets.SystemRandom().shuffle` so mandatory classes aren't stuck at indices 0..3."
      ),
      howToRun = "Enter desired password length (e.g. `12`) in Custom Input (stdin) and tap Run.",
      expectedOutput = """Length: 12
Has Lower/Upper/Digit/Symbol: True
Strength Rating: Strong"""
    )
  )
}
