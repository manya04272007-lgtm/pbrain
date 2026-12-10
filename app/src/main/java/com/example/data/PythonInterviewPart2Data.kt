package com.example.data

import com.example.model.PythonInterviewQuestion

object PythonInterviewPart2Data {
  val questions: List<PythonInterviewQuestion> = listOf(
    // OOP (#51-57)
    PythonInterviewQuestion(
      id = "py_iq_51", number = 51, category = "OOP",
      question = "What is `self` in Python class methods?",
      answer = "`self` is a reference to the current object instance automatically passed as the first argument to instance methods when called on an object (`obj.method()`).",
      codeExample = """class Box:
    def __init__(self, size):
        self.size = size
    def show(self):
        print("Box size:", self.size)

Box(10).show()"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_52", number = 52, category = "OOP",
      question = "Differentiate `__new__` and `__init__` in Python.",
      answer = "`__new__` is a static method that allocates and returns the new instance object before initialization; `__init__` receives that allocated instance (`self`) and populates its attributes.",
      codeExample = """class Trace:
    def __new__(cls):
        print("Allocating instance")
        return super().__new__(cls)
    def __init__(self):
        print("Initializing instance")

Trace()"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_53", number = 53, category = "OOP",
      question = "How do instance, `@classmethod`, and `@staticmethod` methods differ?",
      answer = "Instance methods bind `self`. `@classmethod` binds `cls` and works great for alternate constructors. `@staticmethod` takes neither `self` nor `cls`, acting like a namespaced helper function.",
      codeExample = """class DateUtil:
    def __init__(self, y, m, d):
        self.y, self.m, self.d = y, m, d
    @classmethod
    def from_iso(cls, s):
        y, m, d = map(int, s.split("-"))
        return cls(y, m, d)
    @staticmethod
    def is_leap(year):
        return year % 4 == 0 and (year % 100 != 0 or year % 400 == 0)

du = DateUtil.from_iso("2024-02-29")
print(du.y, DateUtil.is_leap(du.y))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_54", number = 54, category = "OOP",
      question = "How does `@property` work in Python OOP?",
      answer = "`@property` exposes getter, `@x.setter`, and deleter methods under clean attribute access syntax (`obj.temp = 25`), allowing validation without breaking callers.",
      codeExample = """class Circle:
    def __init__(self, r):
        self._r = r
    @property
    def radius(self):
        return self._r
    @radius.setter
    def radius(self, v):
        if v <= 0:
            raise ValueError("Positive required")
        self._r = v

c = Circle(5)
c.radius = 8
print(c.radius)"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_55", number = 55, category = "OOP",
      question = "What is the difference between `__str__` and `__repr__`?",
      answer = "`__str__` produces a readable display string for end-users (`print(obj)`), while `__repr__` returns an unambiguous developer/debugging representation (`repr(obj)`).",
      codeExample = """class Point:
    def __init__(self, x, y):
        self.x, self.y = x, y
    def __repr__(self):
        return f"Point({self.x}, {self.y})"
    def __str__(self):
        return f"({self.x}, {self.y})"

p = Point(3, 4)
print(str(p), "|", repr(p))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_56", number = 56, category = "OOP",
      question = "Explain class variables vs instance variables.",
      answer = "Class variables are defined on the class body and shared across all instances; instance variables are assigned on `self` inside `__init__` and belong uniquely to each object.",
      codeExample = """class Dog:
    species = "Canis familiaris"
    def __init__(self, name):
        self.name = name

d1, d2 = Dog("Max"), Dog("Rex")
print(d1.name, d1.species, d2.name, d2.species)"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_57", number = 57, category = "OOP",
      question = "What is `__slots__` and when should you use it?",
      answer = "Defining `__slots__ = ('x', 'y')` replaces per-instance `__dict__` with fixed slots, reducing RAM consumption dramatically when creating millions of lightweight objects.",
      codeExample = """class FastPoint:
    __slots__ = ("x", "y")
    def __init__(self, x, y):
        self.x, self.y = x, y

fp = FastPoint(1, 2)
print(fp.x, fp.y)"""
    ),

    // Inheritance (#58-62)
    PythonInterviewQuestion(
      id = "py_iq_58", number = 58, category = "Inheritance",
      question = "What is `super()` and how does it resolve parent methods?",
      answer = "`super()` returns a proxy object delegating method calls to the next class in the class's Method Resolution Order (MRO), cleanly supporting single and cooperative multiple inheritance.",
      codeExample = """class Base:
    def hello(self):
        return "Base"

class Child(Base):
    def hello(self):
        return super().hello() + " -> Child"

print(Child().hello())"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_59", number = 59, category = "Inheritance",
      question = "How does Python resolve the Diamond Problem in multiple inheritance?",
      answer = "Python uses C3 Linearization (`ClassName.__mro__`) to ensure each ancestor class runs once in a consistent order from most specific to `object`.",
      codeExample = """class A: pass
class B(A): pass
class C(A): pass
class D(B, C): pass
print([c.__name__ for c in D.__mro__])"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_60", number = 60, category = "Inheritance",
      question = "What is a Mixin class in Python?",
      answer = "A Mixin is a small reusable base class providing extra capability (like `JsonMixin` or `LoggingMixin`) designed to be inherited alongside a primary class rather than instantiated standalone.",
      codeExample = """import json
class JsonMixin:
    def to_json(self):
        return json.dumps(self.__dict__)

class User(JsonMixin):
    def __init__(self, name):
        self.name = name

print(User("Neha").to_json())"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_61", number = 61, category = "Inheritance",
      question = "Explain Composition vs Inheritance ('has-a' vs 'is-a').",
      answer = "Inheritance models 'is-a' hierarchies (`Car` is a `Vehicle`), while Composition models 'has-a' relationships (`Car` contains an `Engine`). Composition is generally more flexible and loosely coupled.",
      codeExample = """class Engine:
    def start(self): return "Engine ON"
class Car:
    def __init__(self):
        self.engine = Engine()
    def drive(self): return self.engine.start() + " -> Moving"

print(Car().drive())"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_62", number = 62, category = "Inheritance",
      question = "How are Abstract Base Classes enforced in Python?",
      answer = "Inherit from `abc.ABC` and decorate required methods with `@abc.abstractmethod`. Python refuses to instantiate any subclass unless all abstract methods are overridden.",
      codeExample = """from abc import ABC, abstractmethod
class Shape(ABC):
    @abstractmethod
    def area(self): ...

class Square(Shape):
    def __init__(self, s): self.s = s
    def area(self): return self.s * self.s

print(Square(6).area())"""
    ),

    // Polymorphism (#63-66)
    PythonInterviewQuestion(
      id = "py_iq_63", number = 63, category = "Polymorphism",
      question = "Explain Duck Typing in Python.",
      answer = "'If it walks like a duck and quacks like a duck, it is a duck.' Python cares whether an object implements the expected method/protocol at runtime rather than sharing a rigid inheritance hierarchy.",
      codeExample = """class FileLogger:
    def write(self, msg): print("File:", msg)
class ConsoleLogger:
    def write(self, msg): print("Console:", msg)

for logger in (FileLogger(), ConsoleLogger()):
    logger.write("Ready")"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_64", number = 64, category = "Polymorphism",
      question = "Does Python support traditional function/method overloading?",
      answer = "Python does not support multiple method bodies differing solely by parameter count/types inside the same scope (the later definition overwrites the earlier). Instead, Python achieves overloading via default parameters, `*args`, or `@functools.singledispatch`.",
      codeExample = """from functools import singledispatch

@singledispatch
def show(val):
    print("General:", val)

@show.register(int)
def _(val):
    print("Integer:", val * 2)

show(21)
show("hello")"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_65", number = 65, category = "Polymorphism",
      question = "What is Operator Overloading via dunder (magic) methods?",
      answer = "Python maps operators like `+`, `==`, `<`, and `len()` to dunder methods (`__add__`, `__eq__`, `__lt__`, `__len__`) so custom classes work natively with Python syntax.",
      codeExample = """class Vector:
    def __init__(self, x, y): self.x, self.y = x, y
    def __add__(self, other): return Vector(self.x + other.x, self.y + other.y)
    def __repr__(self): return f"Vector({self.x}, {self.y})"

print(Vector(1, 2) + Vector(3, 4))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_66", number = 66, category = "Polymorphism",
      question = "What does `__call__` enable on a Python object?",
      answer = "Implementing `__call__` lets an instance be invoked like a function (`obj(arg)`), useful for stateful callbacks, counters, and decorators.",
      codeExample = """class Adder:
    def __init__(self, base): self.base = base
    def __call__(self, x): return self.base + x

add10 = Adder(10)
print(add10(5))"""
    ),

    // Exception Handling (#67-71)
    PythonInterviewQuestion(
      id = "py_iq_67", number = 67, category = "Exception Handling",
      question = "Explain the roles of `try`, `except`, `else`, and `finally`.",
      answer = "`try` holds risky code; `except` catches matching errors; `else` runs ONLY if `try` succeeded without exceptions; `finally` ALWAYS executes for cleanup.",
      codeExample = """try:
    res = 20 // 4
except ZeroDivisionError:
    print("Div zero")
else:
    print("Success:", res)
finally:
    print("Cleanup complete")"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_68", number = 68, category = "Exception Handling",
      question = "Why should you avoid bare `except:` clauses?",
      answer = "Bare `except:` catches `KeyboardInterrupt` and `SystemExit` as well as application bugs, masking problems. Always catch specific exceptions like `except ValueError:` or at minimum `except Exception:`.",
      codeExample = """try:
    int("abc")
except ValueError as e:
    print("Handled ValueError:", e)"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_69", number = 69, category = "Exception Handling",
      question = "How do you define and raise a custom exception class?",
      answer = "Create a class inheriting from `Exception` (not `BaseException`), optionally store extra attributes, and trigger it using `raise CustomError(...)`.",
      codeExample = """class NegativeAgeError(Exception):
    pass

def set_age(a):
    if a < 0:
        raise NegativeAgeError("Age cannot be negative")
try:
    set_age(-3)
except NegativeAgeError as err:
    print(err)"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_70", number = 70, category = "Exception Handling",
      question = "What is Exception Chaining (`raise NewErr from orig_err`)?",
      answer = "Exception chaining preserves the root cause exception (`__cause__`) when translating low-level errors into domain-specific exceptions.",
      codeExample = """class ConfigError(Exception): pass
try:
    try:
        int("bad")
    except ValueError as exc:
        raise ConfigError("Invalid port config") from exc
except ConfigError as e:
    print(e, "| Cause:", type(e.__cause__).__name__)"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_71", number = 71, category = "Exception Handling",
      question = "Compare `Exception` vs `BaseException`.",
      answer = "`BaseException` is the root of all exceptions, including `SystemExit`, `KeyboardInterrupt`, and `GeneratorExit`. User-defined exceptions must subclass `Exception`.",
      codeExample = """print(issubclass(ValueError, Exception), issubclass(KeyboardInterrupt, Exception))"""
    ),

    // File Handling (#72-75)
    PythonInterviewQuestion(
      id = "py_iq_72", number = 72, category = "File Handling",
      question = "What are the common Python file open modes?",
      answer = "`'r'` (read text), `'w'` (write/truncate), `'a'` (append), `'x'` (exclusive create), plus `'b'` for binary (`'rb'`, `'wb'`) and `'+'` for read+write.",
      codeExample = """with open("note.txt", "w", encoding="utf-8") as f:
    f.write("Hello Pbrain")
with open("note.txt", "r", encoding="utf-8") as f:
    print(f.read())"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_73", number = 73, category = "File Handling",
      question = "How do `read()`, `readline()`, and `readlines()` differ?",
      answer = "`read()` loads the entire file string; `readline()` reads one line at a time; `readlines()` loads all lines into a list. Streaming with `for line in f:` uses O(1) memory for huge files.",
      codeExample = """with open("lines.txt", "w") as f:
    f.write("L1\\nL2\\nL3\\n")
with open("lines.txt") as f:
    print([line.strip() for line in f])"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_74", number = 74, category = "File Handling",
      question = "Why is `pathlib.Path` preferred over `os.path` in modern Python?",
      answer = "`pathlib.Path` treats paths as clean cross-platform objects supporting `/` joining (`Path('dir') / 'file.txt'`), `.read_text()`, `.exists()`, and `.mkdir()` cleanly.",
      codeExample = """from pathlib import Path
p = Path("demo.txt")
p.write_text("Pathlib FTW", encoding="utf-8")
print(p.read_text(encoding="utf-8"))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_75", number = 75, category = "File Handling",
      question = "How do `__enter__` and `__exit__` implement a custom context manager?",
      answer = "Any class implementing `__enter__` (setup/acquire) and `__exit__` (teardown/close even on errors) works inside a `with` statement, or use `@contextlib.contextmanager`.",
      codeExample = """from contextlib import contextmanager

@contextmanager
def session(name):
    print("Start", name)
    try:
        yield name.upper()
    finally:
        print("Close", name)

with session("db") as s:
    print("Using", s)"""
    ),

    // Modules & Libraries (#76-82)
    PythonInterviewQuestion(
      id = "py_iq_76", number = 76, category = "Modules",
      question = "What is the difference between a Module and a Package in Python?",
      answer = "A module is a single `.py` file containing reusable definitions. A package is a directory of related modules (typically containing `__init__.py`) enabling hierarchical dotted imports.",
      codeExample = """import math
from math import gcd
print(math.pi, gcd(36, 48))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_77", number = 77, category = "Modules",
      question = "What does `__all__` do inside a Python module?",
      answer = "`__all__` defines a list of public symbol names exported when someone executes `from module import *` and documents the module's public API.",
      codeExample = """__all__ = ["public_fn"]
def public_fn(): return "Exported"
print(public_fn())"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_78", number = 78, category = "Modules",
      question = "How does Python's `sys.path` locate imported modules?",
      answer = "Python checks `sys.modules` cache first, then built-in modules, then iterates directories in `sys.path` (script directory, `PYTHONPATH`, standard library, and `site-packages`).",
      codeExample = """import sys
print("First sys.path entry:", sys.path[0])"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_79", number = 79, category = "Libraries",
      question = "What are Python virtual environments (`venv`) and `pip`?",
      answer = "`venv` isolates project dependencies inside a self-contained folder so conflicting package versions never break other projects; `pip install -r requirements.txt` manages PyPI packages cleanly.",
      codeExample = """# Standard CLI workflow:
# python -m venv .venv
# pip install requests numpy pandas
print("Isolated venv prevents dependency conflicts")"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_80", number = 80, category = "Libraries",
      question = "Name essential Python standard libraries every developer should know.",
      answer = "`collections` (Counter/deque/defaultdict), `itertools`, `functools`, `pathlib`, `json`, `re`, `datetime`, `sqlite3`, `unittest`, and `concurrent.futures`.",
      codeExample = """import itertools
print(list(itertools.combinations([1, 2, 3], 2)))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_81", number = 81, category = "Libraries",
      question = "What is the difference between `pickle` and `json`?",
      answer = "`json` is text-based, human-readable, language-agnostic, and safe for untrusted payloads. `pickle` serializes arbitrary Python objects into binary, but unpickling untrusted data allows arbitrary code execution.",
      codeExample = """import json
payload = json.dumps({"app": "Pbrain", "ok": True})
print(payload)"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_82", number = 82, category = "Libraries",
      question = "How do you generate cryptographically secure tokens vs simulation random values?",
      answer = "Use `secrets` (`secrets.token_hex`, `secrets.choice`) for passwords, OTPs, and session tokens. Use `random` for games, sampling, and reproducible seeds.",
      codeExample = """import secrets
print("Token len:", len(secrets.token_hex(8)))"""
    ),

    // NumPy (#83-86)
    PythonInterviewQuestion(
      id = "py_iq_83", number = 83, category = "NumPy",
      question = "What is a NumPy `ndarray` and why is it faster than a Python list?",
      answer = "NumPy `ndarray` stores homogeneous fixed-type numeric elements in contiguous memory blocks, enabling fast vectorized C/SIMD loops instead of pointer-chasing boxed Python `PyObject`s.",
      codeExample = """try:
    import numpy as np
    a = np.array([1, 2, 3, 4])
    print("Vectorized x10:", a * 10)
except ImportError:
    print("NumPy concept: vectorized [10, 20, 30, 40]")"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_84", number = 84, category = "NumPy",
      question = "Explain Broadcasting in NumPy.",
      answer = "Broadcasting automatically expands smaller-shaped arrays along dimensions of size 1 during arithmetic operations (e.g., adding a 1D vector `[10, 20]` to every row of a 2D matrix) without copying memory.",
      codeExample = """# Concept: matrix (2x3) + vector (3,) adds row-wise
rows = [[1, 2, 3], [4, 5, 6]]
vec = [10, 20, 30]
print([[a + b for a, b in zip(r, vec)] for r in rows])"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_85", number = 85, category = "NumPy",
      question = "What is boolean masking and view vs copy in NumPy?",
      answer = "Basic slicing in NumPy returns a zero-copy view sharing the underlying buffer, while boolean masking `arr[arr > 5]` or fancy indexing returns a new copy.",
      codeExample = """nums = [2, 8, 4, 10, 3]
print("Mask > 5:", [n for n in nums if n > 5])"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_86", number = 86, category = "NumPy",
      question = "How does `axis=0` vs `axis=1` work in NumPy reductions?",
      answer = "`axis=0` collapses down rows (computing column sums/means); `axis=1` collapses across columns (computing row sums/means).",
      codeExample = """mat = [[1, 2], [3, 4]]
print("Col sums (axis=0):", [sum(r[c] for r in mat) for c in range(2)])
print("Row sums (axis=1):", [sum(r) for r in mat])"""
    ),

    // Pandas (#87-90)
    PythonInterviewQuestion(
      id = "py_iq_87", number = 87, category = "Pandas",
      question = "Explain the difference between a Pandas `Series` and `DataFrame`.",
      answer = "A `Series` is a 1D labeled array (like a single column), whereas a `DataFrame` is a 2D labeled tabular structure consisting of aligned `Series` columns.",
      codeExample = """try:
    import pandas as pd
    df = pd.DataFrame({"name": ["Asha", "Dev"], "score": [91, 85]})
    print(df)
except ImportError:
    print("DataFrame rows:", [{"name": "Asha", "score": 91}, {"name": "Dev", "score": 85}])"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_88", number = 88, category = "Pandas",
      question = "How do `.loc[]` and `.iloc[]` differ in Pandas?",
      answer = "`.loc[]` selects rows and columns by explicit label names (inclusive end slice), while `.iloc[]` selects strictly by integer position (exclusive end slice, like standard Python slicing).",
      codeExample = """print("loc uses label names; iloc uses 0-based integer positions")"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_89", number = 89, category = "Pandas",
      question = "How do you handle missing (`NaN`) values in Pandas?",
      answer = "Detect missing data with `.isna()`, drop incomplete rows with `.dropna()`, or impute sensible defaults via `.fillna(value)` / interpolation before training ML models.",
      codeExample = """vals = [10, None, 30]
mean_val = sum(v for v in vals if v is not None) / 2
print("Imputed:", [v if v is not None else mean_val for v in vals])"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_90", number = 90, category = "Pandas",
      question = "How do `groupby()`, `merge()`, and `apply()` work in Pandas?",
      answer = "`groupby()` implements Split-Apply-Combine aggregations; `merge()` performs SQL-style joins across DataFrames; vectorized column ops are preferred over slow row-wise `.apply()` whenever possible.",
      codeExample = """sales = [("IT", 100), ("HR", 60), ("IT", 150)]
totals = {}
for dept, amt in sales:
    totals[dept] = totals.get(dept, 0) + amt
print(totals)"""
    ),

    // Django (#91-93)
    PythonInterviewQuestion(
      id = "py_iq_91", number = 91, category = "Django",
      question = "Explain Django's MVT (Model-View-Template) architecture.",
      answer = "Models define database tables and ORM queries; Views handle request business logic and load data; Templates render dynamic HTML responses; URLs dispatch requests to matching views.",
      codeExample = """print("Django Flow: Request -> urls.py -> View -> Model (ORM) -> Template -> Response")"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_92", number = 92, category = "Django",
      question = "What are Django Migrations and the ORM N+1 query problem?",
      answer = "`makemigrations` and `migrate` version-control SQL schema changes cleanly. Avoid N+1 queries on foreign keys using `select_related()` (SQL JOIN for single FK) and `prefetch_related()` (many-to-many).",
      codeExample = """print("Use select_related() / prefetch_related() to prevent N+1 queries")"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_93", number = 93, category = "Django",
      question = "What built-in security protections does Django provide out of the box?",
      answer = "Django automatically mitigates CSRF tokens, XSS escaping in templates, SQL Injection via parameterized ORM queries, and password hashing (PBKDF2/Argon2).",
      codeExample = """print("Django protects against CSRF, XSS, SQLi, and Clickjacking by default")"""
    ),

    // Flask (#94-95)
    PythonInterviewQuestion(
      id = "py_iq_94", number = 94, category = "Flask",
      question = "How does Flask differ from Django and FastAPI?",
      answer = "Flask is a lightweight WSGI microframework giving minimal routing and Jinja2 templating so teams choose extensions freely (e.g., SQLAlchemy). Django is all-inclusive; FastAPI focuses on async ASGI type-validated REST APIs.",
      codeExample = """# Flask minimal API pattern:
# @app.route('/api/health')
# def health(): return {'status': 'ok'}
print("Flask microframework: explicit extensions & Blueprints")"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_95", number = 95, category = "Flask",
      question = "What are Flask Blueprints and Application Contexts?",
      answer = "Blueprints modularize large Flask apps into reusable route groups (e.g., auth, orders), while app/request contexts make thread-local `request`, `g`, and `current_app` proxies accessible during a request.",
      codeExample = """print("Blueprints organize routes across large Flask codebases cleanly")"""
    ),

    // Advanced Python (#96-100)
    PythonInterviewQuestion(
      id = "py_iq_96", number = 96, category = "Advanced Python",
      question = "What is the Global Interpreter Lock (GIL) and how does it affect concurrency?",
      answer = "The GIL is a mutex in standard CPython allowing only one thread to execute Python bytecode at a time. For I/O-bound tasks use `threading`/`asyncio`; for CPU-bound parallelism use `multiprocessing`.",
      codeExample = """from concurrent.futures import ThreadPoolExecutor
with ThreadPoolExecutor(max_workers=2) as pool:
    print(list(pool.map(lambda x: x * x, [2, 3, 4])))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_97", number = 97, category = "Advanced Python",
      question = "Compare `threading`, `multiprocessing`, and `asyncio`.",
      answer = "`threading` swaps threads during blocking I/O within shared memory; `asyncio` runs cooperative single-threaded event loops scaling to thousands of async sockets; `multiprocessing` spawns isolated processes for true multi-core CPU speedups.",
      codeExample = """import asyncio
async def task():
    return "Async done"
print(asyncio.run(task()))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_98", number = 98, category = "Advanced Python",
      question = "How does Python's garbage collector handle memory & reference cycles?",
      answer = "CPython immediately deallocates objects when their reference count (`sys.getrefcount`) hits 0, while a cyclic generational GC (`gc` module) detects and frees unreachable reference cycles (e.g., A -> B -> A).",
      codeExample = """import gc
print("GC enabled:", gc.isenabled(), "| Counts:", gc.get_count())"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_99", number = 99, category = "Advanced Python",
      question = "What are Generators vs Iterators and how does `yield from` work?",
      answer = "Every generator is an iterator implementing `__iter__` and `__next__` automatically via `yield`. `yield from` cleanly delegates iteration straight to a sub-generator.",
      codeExample = """def combined():
    yield from [1, 2]
    yield from (3, 4)

print(list(combined()))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_100", number = 100, category = "Advanced Python",
      question = "What are Metaclasses and Python Descriptors?",
      answer = "A metaclass (`type` subclasses) controls class creation itself, customizing attributes/methods at class definition time. Descriptors implement `__get__`/`__set__`/`__delete__` (powering `@property`, methods, and ORM fields).",
      codeExample = """class Registered(type):
    registry = []
    def __new__(mcs, name, bases, ns):
        cls = super().__new__(mcs, name, bases, ns)
        if name != "Plugin":
            mcs.registry.append(name)
        return cls

class Plugin(metaclass=Registered): pass
class AuthPlugin(Plugin): pass
print("Registered plugins:", Registered.registry)"""
    )
  )
}
