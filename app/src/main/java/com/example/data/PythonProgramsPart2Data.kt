package com.example.data

import com.example.model.PythonPracticalProgram
import com.example.model.PythonProgramCategory

object PythonProgramsPart2Data {
  val programs: List<PythonPracticalProgram> = listOf(
    // ---- String Programs (51-60) ----
    PythonPracticalProgram(
      id = "py_p_51", number = 51, title = "String Palindrome Check",
      category = PythonProgramCategory.STRING, difficulty = "Beginner",
      problemDescription = "Check whether a word or phrase is a palindrome ignoring case and spaces.",
      sourceCode = """text = input().strip()
clean = "".join(ch.lower() for ch in text if ch.isalnum())
print("Palindrome" if clean == clean[::-1] else "Not Palindrome")""",
      requiredInput = "A word or phrase", sampleStdin = "Never odd or even",
      expectedOutput = "Palindrome",
      explanation = "Normalizes alphanumeric lowercase letters and compares with its reversal."
    ),
    PythonPracticalProgram(
      id = "py_p_52", number = 52, title = "Count Vowels & Consonants",
      category = PythonProgramCategory.STRING, difficulty = "Beginner",
      problemDescription = "Count vowels and consonants in an input string.",
      sourceCode = """s = input().lower()
vowels = sum(1 for ch in s if ch in "aeiou")
consonants = sum(1 for ch in s if ch.isalpha() and ch not in "aeiou")
print(f"Vowels: {vowels}, Consonants: {consonants}")""",
      requiredInput = "Text line", sampleStdin = "Hello Python",
      expectedOutput = "Vowels: 3, Consonants: 8",
      explanation = "Filters alphabetic characters cleanly using generator expressions."
    ),
    PythonPracticalProgram(
      id = "py_p_53", number = 53, title = "Anagram Checker",
      category = PythonProgramCategory.STRING, difficulty = "Beginner",
      problemDescription = "Check if two words are anagrams using character counts.",
      sourceCode = """from collections import Counter
w1 = input().strip().lower().replace(" ", "")
w2 = input().strip().lower().replace(" ", "")
print("Anagram" if Counter(w1) == Counter(w2) else "Not Anagram")""",
      requiredInput = "Two strings on separate lines", sampleStdin = "listen\nsilent",
      expectedOutput = "Anagram",
      explanation = "Compares character frequency dictionaries via `collections.Counter` in O(N)."
    ),
    PythonPracticalProgram(
      id = "py_p_54", number = 54, title = "Reverse Words in Sentence",
      category = PythonProgramCategory.STRING, difficulty = "Beginner",
      problemDescription = "Reverse the word order of a sentence cleanly.",
      sourceCode = """sentence = input().strip()
words = sentence.split()
print(" ".join(reversed(words)))""",
      requiredInput = "A sentence", sampleStdin = "Learn Python in Pbrain",
      expectedOutput = "Pbrain in Python Learn",
      explanation = "`.split()` extracts words and `\" \".join(reversed(...))` reverses word order."
    ),
    PythonPracticalProgram(
      id = "py_p_55", number = 55, title = "Word Frequency Counter",
      category = PythonProgramCategory.STRING, difficulty = "Beginner",
      problemDescription = "Count how many times each word appears in a sentence.",
      sourceCode = """from collections import Counter
words = input().lower().split()
counts = Counter(words)
for word, freq in counts.items():
    print(f"{word}: {freq}")""",
      requiredInput = "Sentence of words", sampleStdin = "python is fun and python is fast",
      expectedOutput = """python: 2
is: 2
fun: 1
and: 1
fast: 1""",
      explanation = "Tokenizes lowercase words and tallies frequencies with `Counter`."
    ),
    PythonPracticalProgram(
      id = "py_p_56", number = 56, title = "First Non-Repeating Character",
      category = PythonProgramCategory.STRING, difficulty = "Intermediate",
      problemDescription = "Find the first character in a string that appears only once.",
      sourceCode = """from collections import Counter
s = input().strip()
freq = Counter(s)
ans = next((ch for ch in s if freq[ch] == 1), "None")
print("First unique char:", ans)""",
      requiredInput = "A string", sampleStdin = "swiss",
      expectedOutput = "First unique char: w",
      explanation = "Preserves character order and checks O(1) frequency count."
    ),
    PythonPracticalProgram(
      id = "py_p_57", number = 57, title = "Run-Length String Compression",
      category = PythonProgramCategory.STRING, difficulty = "Intermediate",
      problemDescription = "Compress consecutive duplicate letters (e.g., aaabb -> a3b2).",
      sourceCode = """s = input().strip()
res = []
i = 0
while i < len(s):
    j = i
    while j < len(s) and s[j] == s[i]:
        j += 1
    res.append(f"{s[i]}{j - i}")
    i = j
print("".join(res))""",
      requiredInput = "String", sampleStdin = "aaabbbcc",
      expectedOutput = "a3b3c2",
      explanation = "Counts consecutive matching characters with two pointers."
    ),
    PythonPracticalProgram(
      id = "py_p_58", number = 58, title = "Title Case Formatter",
      category = PythonProgramCategory.STRING, difficulty = "Beginner",
      problemDescription = "Normalize messy extra spaces and capitalize each word cleanly.",
      sourceCode = """raw = input()
formatted = " ".join(w.capitalize() for w in raw.split())
print(formatted)""",
      requiredInput = "Messy text line", sampleStdin = "  welcome   to   pbrain  python ",
      expectedOutput = "Welcome To Pbrain Python",
      explanation = "`.split()` collapses extra whitespace before `.capitalize()` formats each word."
    ),
    PythonPracticalProgram(
      id = "py_p_59", number = 59, title = "Caesar Cipher Encoder",
      category = PythonProgramCategory.STRING, difficulty = "Intermediate",
      problemDescription = "Shift lowercase/uppercase letters by K positions wrapping modulo 26.",
      sourceCode = """text = input()
shift = int(input()) % 26
out = []
for ch in text:
    if "a" <= ch <= "z":
        out.append(chr((ord(ch) - 97 + shift) % 26 + 97))
    elif "A" <= ch <= "Z":
        out.append(chr((ord(ch) - 65 + shift) % 26 + 65))
    else:
        out.append(ch)
print("Encoded:", "".join(out))""",
      requiredInput = "Text on line 1, shift K on line 2", sampleStdin = "Hello!\n3",
      expectedOutput = "Encoded: Khoor!",
      explanation = "Uses `ord()` and `chr()` modulo 26 arithmetic preserving punctuation."
    ),
    PythonPracticalProgram(
      id = "py_p_60", number = 60, title = "Balanced Parentheses Validator",
      category = PythonProgramCategory.STRING, difficulty = "Intermediate",
      problemDescription = "Validate balanced `()`, `{}`, `[]` brackets using a stack list.",
      sourceCode = """def is_balanced(expr):
    stack = []
    pairs = {")": "(", "}": "{", "]": "["}
    for ch in expr:
        if ch in "({[":
            stack.append(ch)
        elif ch in pairs:
            if not stack or stack.pop() != pairs[ch]:
                return False
    return not stack

s = input().strip()
print("Balanced" if is_balanced(s) else "Unbalanced")""",
      requiredInput = "Bracket string", sampleStdin = "{[()()]}",
      expectedOutput = "Balanced",
      explanation = "Pushes opening brackets and pops matching closing brackets LIFO."
    ),

    // ---- Function Programs (61-68) ----
    PythonPracticalProgram(
      id = "py_p_61", number = 61, title = "Recursive Factorial & Power",
      category = PythonProgramCategory.FUNCTION, difficulty = "Beginner",
      problemDescription = "Compute n! and a^b recursively.",
      sourceCode = """def fact(n):
    return 1 if n <= 1 else n * fact(n - 1)

def power(a, b):
    return 1 if b == 0 else a * power(a, b - 1)

print("5! =", fact(5))
print("2^6 =", power(2, 6))""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """5! = 120
2^6 = 64""",
      explanation = "Demonstrates clean recursive base case and step."
    ),
    PythonPracticalProgram(
      id = "py_p_62", number = 62, title = "Variadic Sum & Stats (*args)",
      category = PythonProgramCategory.FUNCTION, difficulty = "Beginner",
      problemDescription = "Accept any number of scores using `*args` and return count, sum, average.",
      sourceCode = """def stats(*scores):
    if not scores:
        return 0, 0, 0.0
    return len(scores), sum(scores), sum(scores) / len(scores)

cnt, tot, avg = stats(80, 90, 85, 95)
print(f"Count={cnt}, Total={tot}, Avg={avg:.1f}")""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Count=4, Total=350, Avg=87.5",
      explanation = "Unpacks multiple returned statistics cleanly."
    ),
    PythonPracticalProgram(
      id = "py_p_63", number = 63, title = "Memoized Fibonacci (Recursion)",
      category = PythonProgramCategory.FUNCTION, difficulty = "Intermediate",
      problemDescription = "Compute large Fibonacci terms rapidly with `@lru_cache`.",
      sourceCode = """from functools import lru_cache

@lru_cache(maxsize=None)
def fib(n):
    return n if n <= 1 else fib(n - 1) + fib(n - 2)

print("Fib(30) =", fib(30))""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Fib(30) = 832040",
      explanation = "Caches overlapping recursive calls reducing O(2^N) to O(N)."
    ),
    PythonPracticalProgram(
      id = "py_p_64", number = 64, title = "Higher-Order Function Pipeline",
      category = PythonProgramCategory.FUNCTION, difficulty = "Intermediate",
      problemDescription = "Use `map()`, `filter()`, and `lambda` to process scores.",
      sourceCode = """scores = [45, 78, 92, 33, 88, 61]
passing = list(filter(lambda x: x >= 60, scores))
curved = list(map(lambda x: min(100, x + 5), passing))
print("Passing curved scores:", curved)""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Passing curved scores: [83, 97, 93, 66]",
      explanation = "Chains `filter` and `map` functional transformations."
    ),
    PythonPracticalProgram(
      id = "py_p_65", number = 65, title = "Tower of Hanoi (3 Pegs)",
      category = PythonProgramCategory.FUNCTION, difficulty = "Intermediate",
      problemDescription = "Print step-by-step disk moves for N disks in Tower of Hanoi.",
      sourceCode = """def hanoi(n, src, aux, dst):
    if n == 0:
        return
    hanoi(n - 1, src, dst, aux)
    print(f"Move disk {n}: {src} -> {dst}")
    hanoi(n - 1, aux, src, dst)

hanoi(3, "A", "B", "C")""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """Move disk 1: A -> C
Move disk 2: A -> B
Move disk 1: C -> B
Move disk 3: A -> C
Move disk 1: B -> A
Move disk 2: B -> C
Move disk 1: A -> C""",
      explanation = "Classic divide-and-conquer recursion breaking N disks into N-1 subproblems."
    ),
    PythonPracticalProgram(
      id = "py_p_66", number = 66, title = "Closure Multiplier Factory",
      category = PythonProgramCategory.FUNCTION, difficulty = "Intermediate",
      problemDescription = "Create custom multiplier functions dynamically using closures.",
      sourceCode = """def make_multiplier(factor):
    def multiply(value):
        return value * factor
    return multiply

double = make_multiplier(2)
triple = make_multiplier(3)
print("double(9) =", double(9))
print("triple(9) =", triple(9))""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """double(9) = 18
triple(9) = 27""",
      explanation = "Inner function remembers enclosing `factor` even after `make_multiplier` returns."
    ),
    PythonPracticalProgram(
      id = "py_p_67", number = 67, title = "Execution Timing Decorator",
      category = PythonProgramCategory.FUNCTION, difficulty = "Intermediate",
      problemDescription = "Write a decorator that logs function call and result.",
      sourceCode = """from functools import wraps

def trace(fn):
    @wraps(fn)
    def wrapper(*args, **kwargs):
        res = fn(*args, **kwargs)
        print(f"[TRACE] {fn.__name__}{args} -> {res}")
        return res
    return wrapper

@trace
def multiply(a, b):
    return a * b

multiply(6, 7)""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "[TRACE] multiply(6, 7) -> 42",
      explanation = "Decorates `multiply` cleanly while preserving function name via `@wraps`."
    ),
    PythonPracticalProgram(
      id = "py_p_68", number = 68, title = "Lazy Even Generator",
      category = PythonProgramCategory.FUNCTION, difficulty = "Intermediate",
      problemDescription = "Yield even numbers up to limit lazily using `yield`.",
      sourceCode = """def even_gen(limit):
    for n in range(2, limit + 1, 2):
        yield n

print("Evens:", list(even_gen(12)))""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Evens: [2, 4, 6, 8, 10, 12]",
      explanation = "Yields values lazily one at a time."
    ),

    // ---- Dictionary & Set Programs (69-75) ----
    PythonPracticalProgram(
      id = "py_p_69", number = 69, title = "Merge & Sum Dictionaries",
      category = PythonProgramCategory.DICT_SET, difficulty = "Beginner",
      problemDescription = "Merge two inventory dictionaries adding counts for shared items.",
      sourceCode = """store_a = {"apples": 10, "bananas": 5}
store_b = {"bananas": 7, "mangoes": 8}
combined = dict(store_a)
for k, v in store_b.items():
    combined[k] = combined.get(k, 0) + v
print("Combined Inventory:", combined)""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Combined Inventory: {'apples': 10, 'bananas': 12, 'mangoes': 8}",
      explanation = "Uses `.get(k, 0)` to safely accumulate overlapping inventory quantities."
    ),
    PythonPracticalProgram(
      id = "py_p_70", number = 70, title = "Group Anagrams Together",
      category = PythonProgramCategory.DICT_SET, difficulty = "Intermediate",
      problemDescription = "Group words that are anagrams using `defaultdict(list)`.",
      sourceCode = """from collections import defaultdict
words = ["eat", "tea", "tan", "ate", "nat", "bat"]
groups = defaultdict(list)
for w in words:
    key = "".join(sorted(w))
    groups[key].append(w)
print(list(groups.values()))""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "[['eat', 'tea', 'ate'], ['tan', 'nat'], ['bat']]",
      explanation = "Canonical sorted letter tuple groups all anagram variants in O(N * K log K)."
    ),
    PythonPracticalProgram(
      id = "py_p_71", number = 71, title = "Sort Dictionary by Value",
      category = PythonProgramCategory.DICT_SET, difficulty = "Beginner",
      problemDescription = "Rank leaderboard dictionary entries from highest score to lowest.",
      sourceCode = """scores = {"Karan": 76, "Zoya": 95, "Anil": 88}
ranked = dict(sorted(scores.items(), key=lambda kv: kv[1], reverse=True))
print("Leaderboard:", ranked)""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Leaderboard: {'Zoya': 95, 'Anil': 88, 'Karan': 76}",
      explanation = "Sorts `(key, value)` pairs by value descending."
    ),
    PythonPracticalProgram(
      id = "py_p_72", number = 72, title = "Set Common & Unique Skills",
      category = PythonProgramCategory.DICT_SET, difficulty = "Beginner",
      problemDescription = "Compare two candidates' skills with set intersection and symmetric difference.",
      sourceCode = """cand_a = {"Python", "SQL", "Docker"}
cand_b = {"Python", "React", "SQL"}
print("Shared:", sorted(cand_a & cand_b))
print("Exclusive:", sorted(cand_a ^ cand_b))""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """Shared: ['Python', 'SQL']
Exclusive: ['Docker', 'React']""",
      explanation = "`&` computes intersection and `^` finds symmetric difference."
    ),
    PythonPracticalProgram(
      id = "py_p_73", number = 73, title = "Invert Lookup Dictionary",
      category = PythonProgramCategory.DICT_SET, difficulty = "Beginner",
      problemDescription = "Invert country codes dictionary via dict comprehension.",
      sourceCode = """codes = {"IN": "India", "US": "United States", "JP": "Japan"}
by_name = {name: code for code, name in codes.items()}
print(by_name)""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "{'India': 'IN', 'United States': 'US', 'Japan': 'JP'}",
      explanation = "Swaps keys and values concisely in one dict comprehension."
    ),
    PythonPracticalProgram(
      id = "py_p_74", number = 74, title = "Top K Frequent Elements",
      category = PythonProgramCategory.DICT_SET, difficulty = "Intermediate",
      problemDescription = "Find the 2 most common items in a stream using `Counter.most_common`.",
      sourceCode = """from collections import Counter
logs = ["ERR", "INFO", "ERR", "WARN", "INFO", "ERR"]
print("Top 2:", Counter(logs).most_common(2))""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Top 2: [('ERR', 3), ('INFO', 2)]",
      explanation = "`Counter.most_common(k)` returns highest-count entries immediately."
    ),
    PythonPracticalProgram(
      id = "py_p_75", number = 75, title = "Pangram Check Using Set",
      category = PythonProgramCategory.DICT_SET, difficulty = "Beginner",
      problemDescription = "Verify if a sentence contains every letter from `a` to `z`.",
      sourceCode = """import string
sentence = "The quick brown fox jumps over the lazy dog".lower()
has_all = set(string.ascii_lowercase).issubset(set(sentence))
print("Is Pangram?", has_all)""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Is Pangram? True",
      explanation = "Checks subset containment of all 26 lowercase English letters."
    ),

    // ---- OOP Programs (76-85) ----
    PythonPracticalProgram(
      id = "py_p_76", number = 76, title = "Student Class & Grade",
      category = PythonProgramCategory.OOP, difficulty = "Beginner",
      problemDescription = "Model a Student class calculating average marks and grade.",
      sourceCode = """class Student:
    def __init__(self, name, marks):
        self.name = name
        self.marks = marks

    def average(self):
        return sum(self.marks) / len(self.marks)

    def __str__(self):
        return f"{self.name}: Avg = {self.average():.1f}"

print(Student("Aarav", [88, 92, 96]))""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Aarav: Avg = 92.0",
      explanation = "Combines `__init__`, instance method, and `__str__` formatting."
    ),
    PythonPracticalProgram(
      id = "py_p_77", number = 77, title = "BankAccount Encapsulation",
      category = PythonProgramCategory.OOP, difficulty = "Intermediate",
      problemDescription = "Implement deposit/withdraw rules protecting private `__balance`.",
      sourceCode = """class BankAccount:
    def __init__(self, owner, balance=0):
        self.owner = owner
        self.__balance = balance

    def deposit(self, amt):
        if amt > 0:
            self.__balance += amt

    def withdraw(self, amt):
        if 0 < amt <= self.__balance:
            self.__balance -= amt
            return True
        return False

    def balance(self):
        return self.__balance

acc = BankAccount("Neha", 1000)
acc.deposit(500)
print("Withdraw 300 ok?", acc.withdraw(300), "| Bal:", acc.balance())""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Withdraw 300 ok? True | Bal: 1200",
      explanation = "Guards balance against invalid negative or overdraft edits."
    ),
    PythonPracticalProgram(
      id = "py_p_78", number = 78, title = "Inheritance with super()",
      category = PythonProgramCategory.OOP, difficulty = "Intermediate",
      problemDescription = "Derive `SavingsAccount` from `Account` adding annual interest.",
      sourceCode = """class Account:
    def __init__(self, owner, bal):
        self.owner = owner
        self.bal = bal

class SavingsAccount(Account):
    def __init__(self, owner, bal, rate=0.05):
        super().__init__(owner, bal)
        self.rate = rate

    def add_interest(self):
        self.bal += self.bal * self.rate

sa = SavingsAccount("Dev", 2000, 0.06)
sa.add_interest()
print(f"{sa.owner} Balance after interest: {sa.bal:.2f}")""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Dev Balance after interest: 2120.00",
      explanation = "Calls `super().__init__` to initialize parent fields cleanly."
    ),
    PythonPracticalProgram(
      id = "py_p_79", number = 79, title = "Operator Overloading (Complex)",
      category = PythonProgramCategory.OOP, difficulty = "Intermediate",
      problemDescription = "Add custom objects using `__add__` and pretty-print with `__repr__`.",
      sourceCode = """class Point:
    def __init__(self, x, y):
        self.x, self.y = x, y
    def __add__(self, other):
        return Point(self.x + other.x, self.y + other.y)
    def __repr__(self):
        return f"Point({self.x}, {self.y})"

print(Point(3, 4) + Point(2, -1))""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Point(5, 3)",
      explanation = "`+` invokes `Point.__add__` returning a new `Point`."
    ),
    PythonPracticalProgram(
      id = "py_p_80", number = 80, title = "Abstract Base Class (Shape)",
      category = PythonProgramCategory.OOP, difficulty = "Intermediate",
      problemDescription = "Enforce `.area()` contract across shapes using `abc.ABC`.",
      sourceCode = """from abc import ABC, abstractmethod

class Shape(ABC):
    @abstractmethod
    def area(self):
        pass

class Square(Shape):
    def __init__(self, side):
        self.side = side
    def area(self):
        return self.side * self.side

print("Square(5) area:", Square(5).area())""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Square(5) area: 25",
      explanation = "`Square` fulfills `@abstractmethod def area()` inherited from `Shape`."
    ),
    PythonPracticalProgram(
      id = "py_p_81", number = 81, title = "Classmethod Factory Pattern",
      category = PythonProgramCategory.OOP, difficulty = "Intermediate",
      problemDescription = "Construct `Product` objects from strings via `@classmethod`.",
      sourceCode = """class Product:
    def __init__(self, name, price):
        self.name = name
        self.price = price

    @classmethod
    def from_string(cls, raw):
        name, price = raw.split(":")
        return cls(name.strip(), float(price))

p = Product.from_string("Mechanical Keyboard: 3499")
print(p.name, "-> Rs.", p.price)""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Mechanical Keyboard -> Rs. 3499.0",
      explanation = "Alternative constructor parses raw text cleanly into `Product`."
    ),
    PythonPracticalProgram(
      id = "py_p_82", number = 82, title = "Validated @property Temperature",
      category = PythonProgramCategory.OOP, difficulty = "Intermediate",
      problemDescription = "Enforce physical minimum `-273.15 C` using `@property` setter.",
      sourceCode = """class Thermometer:
    def __init__(self, celsius=0.0):
        self.celsius = celsius

    @property
    def celsius(self):
        return self._celsius

    @celsius.setter
    def celsius(self, value):
        if value < -273.15:
            raise ValueError("Below absolute zero!")
        self._celsius = value

t = Thermometer(25.0)
print("Temp:", t.celsius, "C")""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Temp: 25.0 C",
      explanation = "Validates assignments seamlessly inside `__init__` and later writes."
    ),
    PythonPracticalProgram(
      id = "py_p_83", number = 83, title = "Polymorphic Animal Choir",
      category = PythonProgramCategory.OOP, difficulty = "Beginner",
      problemDescription = "Iterate polymorphic objects calling `.speak()` on each.",
      sourceCode = """class Dog:
    def speak(self): return "Woof!"
class Cat:
    def speak(self): return "Meow!"
class Duck:
    def speak(self): return "Quack!"

for animal in [Dog(), Cat(), Duck()]:
    print(f"{type(animal).__name__}: {animal.speak()}")""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """Dog: Woof!
Cat: Meow!
Duck: Quack!""",
      explanation = "Duck typing invokes each class's `.speak()` uniformly."
    ),
    PythonPracticalProgram(
      id = "py_p_84", number = 84, title = "Dataclass Inventory Sorting",
      category = PythonProgramCategory.OOP, difficulty = "Intermediate",
      problemDescription = "Use `@dataclass` with custom sorting by price.",
      sourceCode = """from dataclasses import dataclass

@dataclass
class Item:
    name: str
    price: int

items = [Item("Mouse", 600), Item("Monitor", 12000), Item("Cable", 250)]
for it in sorted(items, key=lambda x: x.price):
    print(f"{it.name}: Rs.{it.price}")""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """Cable: Rs.250
Mouse: Rs.600
Monitor: Rs.12000""",
      explanation = "`@dataclass` removes `__init__`/`__repr__` boilerplate."
    ),
    PythonPracticalProgram(
      id = "py_p_85", number = 85, title = "Custom Context Manager (__enter__/__exit__)",
      category = PythonProgramCategory.OOP, difficulty = "Advanced",
      problemDescription = "Implement a timer context manager supporting `with` blocks.",
      sourceCode = """import time

class StepTimer:
    def __init__(self, label):
        self.label = label
    def __enter__(self):
        self.start = time.perf_counter()
        return self
    def __exit__(self, exc_type, exc_val, exc_tb):
        print(f"{self.label} finished cleanly!")

with StepTimer("Data Batch"):
    total = sum(range(1000))
    print("Computed sum:", total)""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """Computed sum: 499500
Data Batch finished cleanly!""",
      explanation = "`with` runs `__enter__` on entry and guarantees `__exit__` cleanup."
    ),

    // ---- Advanced Programs (86-95) ----
    PythonPracticalProgram(
      id = "py_p_86", number = 86, title = "Write & Read File Safely",
      category = PythonProgramCategory.ADVANCED, difficulty = "Intermediate",
      problemDescription = "Write records to a temp file and read them back with `with open`.",
      sourceCode = """import tempfile, os
path = os.path.join(tempfile.gettempdir(), "prog86.txt")
with open(path, "w", encoding="utf-8") as f:
    f.write("Python\\nFile I/O\\nSuccess")
with open(path, "r", encoding="utf-8") as f:
    print(f.read())""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """Python
File I/O
Success""",
      explanation = "Reads and writes cleanly using UTF-8 and automatic context closing."
    ),
    PythonPracticalProgram(
      id = "py_p_87", number = 87, title = "JSON Serialize & Parse",
      category = PythonProgramCategory.ADVANCED, difficulty = "Intermediate",
      problemDescription = "Convert a Python dict to JSON string and parse back into an object.",
      sourceCode = """import json
user = {"id": 7, "name": "Maya", "skills": ["Python", "SQL"]}
text = json.dumps(user)
restored = json.loads(text)
print("JSON:", text)
print("First skill:", restored["skills"][0])""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """JSON: {"id": 7, "name": "Maya", "skills": ["Python", "SQL"]}
First skill: Python""",
      explanation = "Demonstrates round-trip serialization via `json.dumps` and `json.loads`."
    ),
    PythonPracticalProgram(
      id = "py_p_88", number = 88, title = "Regex Email & Digit Extractor",
      category = PythonProgramCategory.ADVANCED, difficulty = "Intermediate",
      problemDescription = "Extract email addresses from text using Python `re`.",
      sourceCode = """import re
msg = "Send feedback to help@pbrain.dev or team@campus.edu today!"
emails = re.findall(r"[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}", msg)
print("Extracted emails:", emails)""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Extracted emails: ['help@pbrain.dev', 'team@campus.edu']",
      explanation = "Applies raw regex character classes to match email patterns."
    ),
    PythonPracticalProgram(
      id = "py_p_89", number = 89, title = "SQLite In-Memory CRUD",
      category = PythonProgramCategory.ADVANCED, difficulty = "Intermediate",
      problemDescription = "Create table, insert rows, update score, and query with built-in `sqlite3`.",
      sourceCode = """import sqlite3
with sqlite3.connect(":memory:") as conn:
    cur = conn.cursor()
    cur.execute("CREATE TABLE scores (player TEXT, pts INT)")
    cur.executemany("INSERT INTO scores VALUES (?, ?)", [("Asha", 80), ("Leo", 95)])
    cur.execute("UPDATE scores SET pts = ? WHERE player = ?", (90, "Asha"))
    print(cur.execute("SELECT player, pts FROM scores ORDER BY pts DESC").fetchall())""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "[('Leo', 95), ('Asha', 90)]",
      explanation = "Uses parameterized SQL queries inside in-memory SQLite."
    ),
    PythonPracticalProgram(
      id = "py_p_90", number = 90, title = "Safe Exception Calculator",
      category = PythonProgramCategory.ADVANCED, difficulty = "Intermediate",
      problemDescription = "Handle `ValueError` and `ZeroDivisionError` gracefully with `try-except-else`.",
      sourceCode = """def divide_inputs(a_s, b_s):
    try:
        res = float(a_s) / float(b_s)
    except ValueError:
        return "Invalid numeric input"
    except ZeroDivisionError:
        return "Zero division blocked"
    else:
        return f"{res:.2f}"

print(divide_inputs("15", "3"))
print(divide_inputs("15", "0"))
print(divide_inputs("abc", "2"))""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """5.00
Zero division blocked
Invalid numeric input""",
      explanation = "Demonstrates clean exception branching."
    ),
    PythonPracticalProgram(
      id = "py_p_91", number = 91, title = "Threaded Task Pool",
      category = PythonProgramCategory.ADVANCED, difficulty = "Advanced",
      problemDescription = "Run parallel tasks concurrently using `ThreadPoolExecutor`.",
      sourceCode = """from concurrent.futures import ThreadPoolExecutor

def square(n):
    return n * n

with ThreadPoolExecutor(max_workers=3) as pool:
    out = list(pool.map(square, [2, 3, 4, 5]))
print("Thread pool output:", out)""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Thread pool output: [4, 9, 16, 25]",
      explanation = "Maps worker tasks across a managed thread pool cleanly."
    ),
    PythonPracticalProgram(
      id = "py_p_92", number = 92, title = "UnitTest Verification Suite",
      category = PythonProgramCategory.ADVANCED, difficulty = "Advanced",
      problemDescription = "Verify a helper function with Python's `unittest.TestCase`.",
      sourceCode = """import unittest

def clamp(x, lo, hi):
    return max(lo, min(hi, x))

class TestClamp(unittest.TestCase):
    def test_bounds(self):
        self.assertEqual(clamp(-5, 0, 10), 0)
        self.assertEqual(clamp(7, 0, 10), 7)
        self.assertEqual(clamp(20, 0, 10), 10)

res = unittest.TextTestRunner(verbosity=0).run(
    unittest.defaultTestLoader.loadTestsFromTestCase(TestClamp)
)
print("Tests passed:", res.wasSuccessful())""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Tests passed: True",
      explanation = "Runs automated assertions via standard `unittest`."
    ),
    PythonPracticalProgram(
      id = "py_p_93", number = 93, title = "CSV Parser Without Pandas",
      category = PythonProgramCategory.ADVANCED, difficulty = "Intermediate",
      problemDescription = "Parse CSV rows cleanly using Python's built-in `csv.DictReader`.",
      sourceCode = """import csv, io
raw_csv = "name,score\\nAsha,92\\nRohan,88\\nMaya,96"
reader = csv.DictReader(io.StringIO(raw_csv))
rows = list(reader)
top = max(rows, key=lambda r: int(r["score"]))
print("Top scorer:", top["name"], top["score"])""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Top scorer: Maya 96",
      explanation = "`csv.DictReader` maps CSV headers directly into dictionary keys."
    ),
    PythonPracticalProgram(
      id = "py_p_94", number = 94, title = "Vector Dot Product & Norm (NumPy Style)",
      category = PythonProgramCategory.ADVANCED, difficulty = "Advanced",
      problemDescription = "Compute dot product and mean on numeric arrays (uses `numpy` if present or pure Python fallback).",
      sourceCode = """a = [1, 2, 3, 4]
b = [5, 6, 7, 8]
try:
    import numpy as np
    dot = int(np.dot(a, b))
    mean_a = float(np.mean(a))
except ImportError:
    dot = sum(x * y for x, y in zip(a, b))
    mean_a = sum(a) / len(a)
print(f"Dot product = {dot}, Mean(a) = {mean_a}")""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Dot product = 70, Mean(a) = 2.5",
      explanation = "Computes `1*5 + 2*6 + 3*7 + 4*8 = 70` seamlessly on any CPython setup."
    ),
    PythonPracticalProgram(
      id = "py_p_95", number = 95, title = "Tabular GroupBy Aggregation",
      category = PythonProgramCategory.ADVANCED, difficulty = "Advanced",
      problemDescription = "Group sales records by category and sum totals (DataFrame style).",
      sourceCode = """from collections import defaultdict
sales = [
    {"cat": "Books", "amt": 400},
    {"cat": "Tech", "amt": 1200},
    {"cat": "Books", "amt": 350},
]
totals = defaultdict(int)
for row in sales:
    totals[row["cat"]] += row["amt"]
print("Category Totals:", dict(totals))""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Category Totals: {'Books': 750, 'Tech': 1200}",
      explanation = "Demonstrates clean group-by aggregation using `defaultdict(int)`."
    ),

    // ---- Mini Projects (#96-100) ----
    PythonPracticalProgram(
      id = "py_p_96", number = 96, title = "Mini CLI Calculator",
      category = PythonProgramCategory.MINI_PROJECT, difficulty = "Beginner",
      problemDescription = "Evaluate an arithmetic expression (+, -, *, /, //, %) from user stdin.",
      sourceCode = """a, op, b = input().split()
x, y = float(a), float(b)
match op:
    case "+": print(x + y)
    case "-": print(x - y)
    case "*": print(x * y)
    case "/": print("Error: Zero division" if y == 0 else x / y)
    case _: print("Unsupported operator")""",
      requiredInput = "Number1 Operator Number2", sampleStdin = "18 * 4",
      expectedOutput = "72.0",
      explanation = "Parses two operands and operator cleanly via `match-case`."
    ),
    PythonPracticalProgram(
      id = "py_p_97", number = 97, title = "Mini Password Strength Checker",
      category = PythonProgramCategory.MINI_PROJECT, difficulty = "Intermediate",
      problemDescription = "Score password length, uppercase, lowercase, digit, and special character rules.",
      sourceCode = """pwd = input().strip()
checks = [
    len(pwd) >= 8,
    any(c.isupper() for c in pwd),
    any(c.islower() for c in pwd),
    any(c.isdigit() for c in pwd),
    any(not c.isalnum() for c in pwd),
]
score = sum(checks)
label = "Strong" if score == 5 else ("Medium" if score >= 3 else "Weak")
print(f"Strength: {label} ({score}/5)")""",
      requiredInput = "Password string", sampleStdin = "Pbrain@2026",
      expectedOutput = "Strength: Strong (5/5)",
      explanation = "Evaluates 5 boolean rules cleanly using `any()` + `sum()`."
    ),
    PythonPracticalProgram(
      id = "py_p_98", number = 98, title = "Mini Student Gradebook",
      category = PythonProgramCategory.MINI_PROJECT, difficulty = "Intermediate",
      problemDescription = "Store students in a list of dicts, compute average, and find topper.",
      sourceCode = """students = [
    {"name": "Asha", "marks": 91},
    {"name": "Dev", "marks": 84},
    {"name": "Meera", "marks": 97},
]
topper = max(students, key=lambda s: s["marks"])
avg = sum(s["marks"] for s in students) / len(students)
print(f"Class Average: {avg:.2f}")
print(f"Topper: {topper['name']} ({topper['marks']})")""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """Class Average: 90.67
Topper: Meera (97)""",
      explanation = "Uses `max(..., key=lambda ...)` and generator `sum()` for instant analytics."
    ),
    PythonPracticalProgram(
      id = "py_p_99", number = 99, title = "Mini Contact Directory",
      category = PythonProgramCategory.MINI_PROJECT, difficulty = "Intermediate",
      problemDescription = "Add, search, and list contacts stored in a dictionary.",
      sourceCode = """contacts = {"Asha": "9876543210", "Ravi": "9123456780"}
contacts["Neha"] = "9988776655"
query = input().strip()
print(f"{query} -> {contacts.get(query, 'Not Found')}")
print("Total contacts:", len(contacts))""",
      requiredInput = "Contact name to lookup", sampleStdin = "Neha",
      expectedOutput = """Neha -> 9988776655
Total contacts: 3""",
      explanation = "Uses dictionary O(1) lookup with safe `.get()` fallback."
    ),
    PythonPracticalProgram(
      id = "py_p_100", number = 100, title = "Mini Banking Transaction Ledger",
      category = PythonProgramCategory.MINI_PROJECT, difficulty = "Intermediate",
      problemDescription = "Process deposits & withdrawals via OOP BankAccount and print audit trail.",
      sourceCode = """class LedgerAccount:
    def __init__(self, holder, initial=0):
        self.holder = holder
        self.balance = initial
        self.history = [f"Opened with {initial}"]

    def deposit(self, amt):
        self.balance += amt
        self.history.append(f"+{amt} -> {self.balance}")

    def withdraw(self, amt):
        if amt <= self.balance:
            self.balance -= amt
            self.history.append(f"-{amt} -> {self.balance}")

acc = LedgerAccount("Pbrain User", 1000)
acc.deposit(500)
acc.withdraw(250)
print("Holder:", acc.holder, "| Final Balance:", acc.balance)
print("Ledger:", " | ".join(acc.history))""",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """Holder: Pbrain User | Final Balance: 1250
Ledger: Opened with 1000 | +500 -> 1500 | -250 -> 1250""",
      explanation = "Encapsulates balance updates alongside an immutable string audit log."
    )
  )
}
