package com.example.data

import com.example.model.PythonInterviewQuestion

object PythonInterviewPart1Data {
  val questions: List<PythonInterviewQuestion> = listOf(
    // Basics (#1-6)
    PythonInterviewQuestion(
      id = "py_iq_01", number = 1, category = "Basics",
      question = "What is Python and why is it called an interpreted high-level language?",
      answer = "Python is an object-oriented, dynamically typed, high-level language created by Guido van Rossum (1991). Source code is compiled into bytecode (.pyc) and executed by the Python Virtual Machine (PVM) without manual compilation or low-level memory management.",
      codeExample = """import sys
print("Hello Python", sys.version.split()[0])"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_02", number = 2, category = "Basics",
      question = "What are Python's key advantages and limitations?",
      answer = "Advantages: readable indentation syntax, rapid development, vast standard library, AI/ML and web ecosystems. Limitations: slower raw CPU loops than C/C++, Global Interpreter Lock (GIL) in standard threads, higher RAM footprint than static compiled binaries.",
      codeExample = """print(sum(range(1, 11)))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_03", number = 3, category = "Basics",
      question = "What is PEP 8?",
      answer = "PEP 8 (Python Enhancement Proposal 8) is the official Python style guide recommending 4-space indentation, 79-char lines, snake_case functions/variables, PascalCase classes, and clean whitespace spacing.",
      codeExample = """def calculate_area(width, height):
    return width * height

print(calculate_area(5, 4))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_04", number = 4, category = "Basics",
      question = "What is the purpose of `if __name__ == \"__main__\":`?",
      answer = "When a module is executed directly, Python sets `__name__` to `\"__main__\"`. When imported into another script, `__name__` equals the module filename, preventing test/demo code from running automatically upon import.",
      codeExample = """def greet():
    return "Module ready"

if __name__ == "__main__":
    print(greet())"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_05", number = 5, category = "Basics",
      question = "How does `pass`, `continue`, and `break` differ?",
      answer = "`pass` does nothing (null placeholder). `continue` skips the rest of the current loop iteration and moves to the next iteration. `break` terminates the enclosing loop completely.",
      codeExample = """for i in range(1, 6):
    if i == 2:
        continue
    if i == 5:
        break
    print(i, end=" ")"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_06", number = 6, category = "Basics",
      question = "What is the difference between Python 2 and Python 3?",
      answer = "Python 3 uses `print()` as a function, stores strings as Unicode by default, performs true division on `/` (`5 / 2 == 2.5`), and returns lazy iterators from `range()` and `dict.keys()`. Python 2 reached end-of-life in 2020.",
      codeExample = """print(5 / 2, 5 // 2, type("text").__name__)"""
    ),

    // Variables (#7-10)
    PythonInterviewQuestion(
      id = "py_iq_07", number = 7, category = "Variables",
      question = "How does dynamic typing work in Python?",
      answer = "Variables in Python are references (names) bound to objects in memory, rather than fixed-type memory boxes. The same variable name can rebind from an `int` to a `str`, because type belongs to the object, not the name.",
      codeExample = """x = 42
print(type(x).__name__)
x = "Python"
print(type(x).__name__)"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_08", number = 8, category = "Variables",
      question = "Explain LEGB variable scope resolution.",
      answer = "Python searches variable names in four ordered scopes: Local (inside current function), Enclosing (outer nested functions), Global (module top-level), and Built-in (`len`, `print`, etc.).",
      codeExample = """x = "global"
def outer():
    x = "enclosing"
    def inner():
        print("Seen:", x)
    inner()
outer()"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_09", number = 9, category = "Variables",
      question = "What is the difference between `global` and `nonlocal`?",
      answer = "`global` rebinds a module-level variable inside a function. `nonlocal` rebinds a variable in the nearest enclosing outer function (closure) without touching the module global scope.",
      codeExample = """def counter():
    n = 0
    def inc():
        nonlocal n
        n += 1
        return n
    return inc

c = counter()
print(c(), c())"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_10", number = 10, category = "Variables",
      question = "How are constants conventionally represented in Python?",
      answer = "Python has no strict runtime `const` keyword; developers follow PEP 8 by naming constants in `UPPER_SNAKE_CASE` (or using `typing.Final` for static type checkers).",
      codeExample = """MAX_RETRIES = 3
print("Retries allowed:", MAX_RETRIES)"""
    ),

    // Data Types (#11-15)
    PythonInterviewQuestion(
      id = "py_iq_11", number = 11, category = "Data Types",
      question = "What are mutable vs immutable built-in data types in Python?",
      answer = "Immutable types cannot change after creation (`int`, `float`, `bool`, `str`, `tuple`, `frozenset`, `bytes`). Mutable types can be modified in-place (`list`, `dict`, `set`, `bytearray`).",
      codeExample = """a = [1, 2]
b = a
b.append(3)
print("Shared mutable list:", a)"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_12", number = 12, category = "Data Types",
      question = "What is the difference between `type(x) == int` and `isinstance(x, int)`?",
      answer = "`type(x)` checks exact class identity, while `isinstance(x, cls)` honors inheritance (returning True for subclasses as well).",
      codeExample = """class Animal: pass
class Dog(Animal): pass
d = Dog()
print(type(d) is Animal, isinstance(d, Animal))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_13", number = 13, category = "Data Types",
      question = "Why is `bool` a subclass of `int` in Python?",
      answer = "In Python `issubclass(bool, int)` is `True` with `True == 1` and `False == 0`, allowing boolean counts such as `sum(x > 0 for x in nums)` cleanly.",
      codeExample = """nums = [-2, 4, 7, -1, 9]
print("Positives:", sum(n > 0 for n in nums))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_14", number = 14, category = "Data Types",
      question = "What values are considered falsy in Python?",
      answer = "`False`, `None`, numeric zeros (`0`, `0.0`, `0j`), and empty collections/strings (`\"\"`, `[]`, `()`, `{}`, `set()`). Everything else is truthy.",
      codeExample = """for v in [0, "", [], [1], "0"]:
    print(repr(v), "->", bool(v))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_15", number = 15, category = "Data Types",
      question = "What is `None` in Python?",
      answer = "`None` is the sole instance of `NoneType`, representing absence of a value (like default return value of void functions). Always compare with `is None` rather than `== None`.",
      codeExample = """def do_work():
    pass
print(do_work() is None)"""
    ),

    // Operators (#16-19)
    PythonInterviewQuestion(
      id = "py_iq_16", number = 16, category = "Operators",
      question = "Explain `==` vs `is` in Python with an example.",
      answer = "`==` compares object values (`__eq__`), whereas `is` checks whether two references point to the exact same object in memory (`id(a) == id(b)`).",
      codeExample = """a = [1, 2, 3]
b = [1, 2, 3]
print("a == b:", a == b, "| a is b:", a is b)"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_17", number = 17, category = "Operators",
      question = "What is the walrus operator (`:=`) introduced in Python 3.8?",
      answer = "The assignment expression operator `:=` assigns a value to a variable inline inside an `if` or `while` condition, avoiding duplicate function calls.",
      codeExample = """data = "Pbrain"
if (n := len(data)) > 3:
    print(f"Length {n} > 3")"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_18", number = 18, category = "Operators",
      question = "How does short-circuit evaluation work for `and` / `or`?",
      answer = "`and` returns the first falsy operand or the last operand if all are truthy. `or` returns the first truthy operand or the last operand, skipping evaluation once decided.",
      codeExample = """name = "" or "Guest"
print(name)"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_19", number = 19, category = "Operators",
      question = "Explain Python chained comparisons.",
      answer = "Python lets you write mathematical ranges like `10 <= x <= 20`, which executes `(10 <= x) and (x <= 20)` while evaluating `x` only once.",
      codeExample = """x = 15
print(10 <= x <= 20)"""
    ),

    // Loops (#20-23)
    PythonInterviewQuestion(
      id = "py_iq_20", number = 20, category = "Loops",
      question = "When does a `for ... else` or `while ... else` block run?",
      answer = "A loop's `else` clause executes only when the loop finishes naturally without hitting a `break` statement — ideal for search loops.",
      codeExample = """nums = [2, 4, 6]
for n in nums:
    if n % 2 == 1:
        print("Found odd")
        break
else:
    print("No odd numbers found")"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_21", number = 21, category = "Loops",
      question = "Why is `enumerate()` preferred over `range(len(items))`?",
      answer = "`enumerate(items)` yields `(index, value)` pairs directly without manual indexing lookups, making loops cleaner and more Pythonic.",
      codeExample = """for i, lang in enumerate(["Python", "C++", "Java"], start=1):
    print(f"{i}. {lang}")"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_22", number = 22, category = "Loops",
      question = "What does `zip()` do in Python loops?",
      answer = "`zip()` aggregates elements from two or more iterables in parallel tuples, stopping at the shortest iterable by default (`strict=True` in 3.10+ checks equal lengths).",
      codeExample = """names = ["Asha", "Ravi"]
scores = [95, 88]
for n, s in zip(names, scores):
    print(f"{n}: {s}")"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_23", number = 23, category = "Loops",
      question = "Why is modifying a list while iterating directly over it dangerous?",
      answer = "Deleting items shifts subsequent indices left, causing elements to be skipped. Iterate over a copy (`items[:]`), build a new filtered list comprehension, or iterate in reverse.",
      codeExample = """nums = [1, 2, 3, 4, 5, 6]
odds = [x for x in nums if x % 2 == 1]
print(odds)"""
    ),

    // Functions (#24-28)
    PythonInterviewQuestion(
      id = "py_iq_24", number = 24, category = "Functions",
      question = "Explain `*args` and `**kwargs` in Python functions.",
      answer = "`*args` packs variable positional arguments into a tuple, and `**kwargs` packs variable keyword arguments into a dictionary.",
      codeExample = """def log(tag, *args, **kwargs):
    print(tag, args, kwargs)

log("INFO", 10, 20, user="admin", ok=True)"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_25", number = 25, category = "Functions",
      question = "Explain the mutable default argument pitfall and its fix.",
      answer = "Default argument values are created once at function definition (`def`), not on every call. Using `items=[]` leaks data between calls; instead default to `items=None` and create a fresh list inside the body.",
      codeExample = """def add_item(val, items=None):
    if items is None:
        items = []
    items.append(val)
    return items

print(add_item(1), add_item(2))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_26", number = 26, category = "Functions",
      question = "What is a closure in Python?",
      answer = "A closure occurs when a nested inner function remembers and accesses variables from its enclosing outer function scope even after the outer function has finished executing.",
      codeExample = """def make_multiplier(k):
    return lambda x: x * k

triple = make_multiplier(3)
print(triple(7))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_27", number = 27, category = "Functions",
      question = "What is a decorator and how does it work?",
      answer = "A decorator is a higher-order function that wraps another function to extend behavior (logging, timing, auth, caching) without modifying its source code, using `@decorator` syntax.",
      codeExample = """from functools import wraps

def shout(fn):
    @wraps(fn)
    def wrapper(*args, **kwargs):
        return fn(*args, **kwargs).upper()
    return wrapper

@shout
def hello(name):
    return f"hello {name}"

print(hello("python"))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_28", number = 28, category = "Functions",
      question = "Are Python arguments passed by value or reference?",
      answer = "Python uses call-by-object-reference (pass-by-assignment). Parameter variables bind to the caller's passed object: mutating a mutable object reflects outside, while rebinding the parameter name does not affect the caller.",
      codeExample = """def mutate(lst, num):
    lst.append(99)
    num += 10

nums = [1]
x = 5
mutate(nums, x)
print(nums, x)"""
    ),

    // Lists (#29-33)
    PythonInterviewQuestion(
      id = "py_iq_29", number = 29, category = "Lists",
      question = "Explain shallow copy vs deep copy in Python.",
      answer = "Shallow copy (`lst.copy()`, `copy.copy()`) creates a new outer container sharing references to nested inner objects. `copy.deepcopy()` recursively clones all nested objects independently.",
      codeExample = """import copy
orig = [[1, 2], [3, 4]]
shallow = orig.copy()
deep = copy.deepcopy(orig)
orig[0][0] = 99
print("Shallow:", shallow, "| Deep:", deep)"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_30", number = 30, category = "Lists",
      question = "How do `append()` and `extend()` differ?",
      answer = "`list.append(x)` adds `x` as a single element at the end (even if `x` is a list). `list.extend(iterable)` unpacks elements from `iterable` and appends each individually.",
      codeExample = """a = [1, 2]; a.append([3, 4])
b = [1, 2]; b.extend([3, 4])
print(a)
print(b)"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_31", number = 31, category = "Lists",
      question = "What is list slicing time and memory behavior?",
      answer = "Slicing `lst[a:b:step]` creates a new shallow copy list in O(k) time and space where k is slice length, and never raises `IndexError` on out-of-range bounds.",
      codeExample = """nums = [10, 20, 30, 40, 50]
print(nums[1:4], nums[::-2])"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_32", number = 32, category = "Lists",
      question = "What is the time complexity of `list` operations vs `collections.deque`?",
      answer = "`list` provides O(1) random index access and amortized O(1) `.append()` / `.pop()`, but O(n) `.insert(0, x)` / `.pop(0)`. `deque` gives O(1) appends and pops from both left and right ends.",
      codeExample = """from collections import deque
q = deque([2, 3])
q.appendleft(1)
q.append(4)
print(list(q))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_33", number = 33, category = "Lists",
      question = "What is the difference between list comprehension and generator expression?",
      answer = "`[x for x in ...]` evaluates eagerly and builds an entire list in memory. `(x for x in ...)` evaluates lazily one item at a time with O(1) memory footprint.",
      codeExample = """import sys
lst = [x for x in range(1000)]
gen = (x for x in range(1000))
print("List bytes:", sys.getsizeof(lst), "| Gen bytes:", sys.getsizeof(gen))"""
    ),

    // Tuples (#34-36)
    PythonInterviewQuestion(
      id = "py_iq_34", number = 34, category = "Tuples",
      question = "List vs Tuple: when should you prefer a tuple?",
      answer = "Use tuples for fixed heterogeneous records, read-only safety, lower memory overhead, faster iteration, and when values must serve as dictionary keys or set elements.",
      codeExample = """point = (10, 20)
locations = {point: "Origin Target"}
print(locations[(10, 20)])"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_35", number = 35, category = "Tuples",
      question = "Can a tuple ever be modified if it contains a mutable object like a list?",
      answer = "A tuple's slots (references) cannot be reassigned, so `t[0] = ...` fails, **but** if `t[0]` holds a mutable `list`, calling `t[0].append(...)` mutates that inner list.",
      codeExample = """t = (1, [2, 3])
t[1].append(4)
print(t)"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_36", number = 36, category = "Tuples",
      question = "Explain tuple unpacking and extended `*` unpacking.",
      answer = "Tuple unpacking assigns sequence elements into variables in one statement (`a, b = 1, 2`). Using `*rest` captures variable-length middle or trailing elements as a list.",
      codeExample = """first, *middle, last = (10, 20, 30, 40, 50)
print(first, middle, last)"""
    ),

    // Dictionaries (#37-41)
    PythonInterviewQuestion(
      id = "py_iq_37", number = 37, category = "Dictionaries",
      question = "How do Python dictionaries achieve O(1) average lookup?",
      answer = "Dictionaries use open-addressing hash tables. Keys must be hashable (`__hash__` and `__eq__`). Since Python 3.7+, dictionaries also preserve insertion order compactly.",
      codeExample = """scores = {"alice": 95, "bob": 88}
print(list(scores.keys()), scores.get("charlie", 0))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_38", number = 38, category = "Dictionaries",
      question = "Why can't a `list` or `dict` be used as a dictionary key?",
      answer = "Because lists and dicts are mutable, they are unhashable (`__hash__ = None`). If a key mutated after insertion, its hash bucket would no longer match.",
      codeExample = """d = {(1, 2): "tuple key works"}
print(d[(1, 2)])"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_39", number = 39, category = "Dictionaries",
      question = "Explain `dict.get()`, `dict.setdefault()`, and `collections.defaultdict`.",
      answer = "`get(k, d)` returns default without inserting. `setdefault(k, d)` inserts `d` if missing and returns the value. `defaultdict(factory)` auto-creates missing entries on `[]` access.",
      codeExample = """from collections import defaultdict
groups = defaultdict(list)
groups["fruits"].append("apple")
print(dict(groups))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_40", number = 40, category = "Dictionaries",
      question = "How do you merge two dictionaries cleanly in Python 3.9+?",
      answer = "Use the union operator `d1 | d2` (creates new dict) or `d1 |= d2` (updates in-place), or dict unpacking `{**d1, **d2}` in older Python 3.",
      codeExample = """a = {"x": 1, "y": 2}
b = {"y": 20, "z": 3}
print(a | b)"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_41", number = 41, category = "Dictionaries",
      question = "What are `collections.Counter` and `collections.OrderedDict`?",
      answer = "`Counter` is a dict subclass optimized for tallying hashable item frequencies (`.most_common(n)`). `OrderedDict` adds `.move_to_end()` and order-sensitive equality checks useful for LRU caches.",
      codeExample = """from collections import Counter
print(Counter("mississippi").most_common(2))"""
    ),

    // Sets (#42-44)
    PythonInterviewQuestion(
      id = "py_iq_42", number = 42, category = "Sets",
      question = "How do `set` and `frozenset` differ?",
      answer = "`set` is mutable (`.add`, `.remove`) and unhashable. `frozenset` is immutable and hashable, meaning it can be nested inside other sets or used as a dict key.",
      codeExample = """fs = frozenset([1, 2, 3])
print({fs: "valid key"})"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_43", number = 43, category = "Sets",
      question = "Explain mathematical set operations in Python.",
      answer = "Sets support O(n) union (`a | b`), intersection (`a & b`), difference (`a - b`), and symmetric difference (`a ^ b`).",
      codeExample = """a, b = {1, 2, 3}, {2, 3, 4}
print("Union:", a | b, "Intersect:", a & b, "Diff:", a - b)"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_44", number = 44, category = "Sets",
      question = "How does `set.remove()` differ from `set.discard()`?",
      answer = "`remove(x)` raises `KeyError` if `x` is absent, whereas `discard(x)` silently succeeds even when `x` is not present.",
      codeExample = """s = {1, 2}
s.discard(99)
print(s)"""
    ),

    // Strings (#45-50)
    PythonInterviewQuestion(
      id = "py_iq_45", number = 45, category = "Strings",
      question = "Are Python strings mutable or immutable? Why does `s += 'x'` work then?",
      answer = "Strings are strictly immutable. `s += 'x'` builds a brand new string object in memory and rebinds the variable `s` to it. For loops building big strings, prefer `\"\".join(parts)` for O(n) speed.",
      codeExample = """parts = ["P", "b", "r", "a", "i", "n"]
print("".join(parts))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_46", number = 46, category = "Strings",
      question = "Compare f-strings, `.format()`, and `%` formatting.",
      answer = "f-strings (`f\"{val:.2f}\"`, Python 3.6+) are fastest and most readable, evaluating expressions at runtime directly. `.format()` is useful when format templates are stored as variables.",
      codeExample = """lang, ver = "Python", 3.14
print(f"Running {lang} {ver:.2f}")"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_47", number = 47, category = "Strings",
      question = "How do `.split()` and `.join()` complement each other?",
      answer = "`.split(sep)` breaks a string into a list of substrings (default splits any whitespace runs), while `sep.join(list_of_strs)` combines strings efficiently with `sep` between items.",
      codeExample = """words = "  one   two\tthree  ".split()
print("-".join(words))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_48", number = 48, category = "Strings",
      question = "Explain `str` vs `bytes` in Python 3.",
      answer = "`str` represents Unicode text characters, whereas `bytes` represents raw 8-bit binary sequences (`b'abc'`). Convert between them with `.encode('utf-8')` and `.decode('utf-8')`.",
      codeExample = """raw = "Python".encode("utf-8")
print(raw, raw.decode("utf-8"))"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_49", number = 49, category = "Strings",
      question = "What is Python string interning?",
      answer = "CPython automatically caches and reuses small identifier-like strings (`sys.intern`) so equality checks (`is` / dict lookups) run faster without duplicate allocations.",
      codeExample = """a = "pbrain_lang"
b = "pbrain_lang"
print(a is b)"""
    ),
    PythonInterviewQuestion(
      id = "py_iq_50", number = 50, category = "Strings",
      question = "What do raw strings (`r\"...\"`) do?",
      answer = "Raw strings treat backslashes `\\` as literal characters rather than escape sequences — essential for regex patterns (`r\"\\d+\\s+\"`) and Windows paths.",
      codeExample = """import re
print(re.findall(r"\\d+", "Code 101 and 202"))"""
    )
  )
}
