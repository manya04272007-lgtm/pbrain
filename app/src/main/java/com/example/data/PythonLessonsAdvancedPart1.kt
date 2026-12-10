package com.example.data

import com.example.model.PythonLesson
import com.example.model.PythonLessonMcq
import com.example.model.PythonLevel
import com.example.model.PythonLineExplanation

object PythonLessonsAdvancedPart1 {
  val lessons: List<PythonLesson> = listOf(
    PythonLesson(
      id = "py_a_01",
      number = 1,
      level = PythonLevel.ADVANCED,
      topicName = "Object-Oriented Programming",
      introduction = "As programs grow into thousands of lines, Object-Oriented Programming (OOP) models real-world entities cleanly instead of juggling loose lists and dictionaries.",
      definition = "Object-Oriented Programming (OOP) is a programming paradigm that bundles data (attributes) and behavior (methods) into reusable blueprints called classes and objects, built on Encapsulation, Abstraction, Inheritance, and Polymorphism.",
      detailedExplanation = "In procedural scripts, data and functions float separately. OOP groups them together: a `BankAccount` object holds its own `balance` and validates `.deposit()` and `.withdraw()` rules internally. Python blends OOP naturally with simple syntax—in fact, almost everything in Python (`int`, `str`, `list`, functions) is already an object!",
      importantPoints = listOf(
        "4 Pillars of OOP: Encapsulation, Abstraction, Inheritance, Polymorphism.",
        "Classes are blueprints; objects are concrete instances created in memory.",
        "Every value in Python is an object (`isinstance(42, object)` is True)."
      ),
      syntax = """class Student:
    def __init__(self, name):
        self.name = name
    def introduce(self):
        return f"I am {self.name}" """,
      exampleSummary = "Create a real-world `Course` OOP blueprint grouping state and behavior.",
      workingProgram = """class Course:
    def __init__(self, title, lessons):
        self.title = title
        self.lessons = lessons

    def summary(self):
        return f"{self.title} ({self.lessons} lessons)"

py_course = Course("Python Mastery", 106)
print(py_course.summary())
print("Is object?", isinstance(py_course, object))""",
      expectedOutput = """Python Mastery (106 lessons)
Is object? True""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("class Course:", "Defines the Course blueprint."),
        PythonLineExplanation("self.title = title", "Attaches state directly to each instance."),
        PythonLineExplanation("py_course.summary()", "Calls the method bound to `py_course`.")
      ),
      realWorldApplications = listOf(
        "Modeling Users, Orders, Invoices, and UI Widgets in backend & app systems",
        "Structuring PyTorch `nn.Module` neural network layers"
      ),
      commonErrors = listOf(
        "Forgetting `self` as the first parameter of instance methods.",
        "Over-engineering tiny 10-line scripts into complex class hierarchies unnecessarily."
      ),
      practiceQuestions = listOf(
        "Model a `Book(title, author)` class with a `.details()` method.",
        "List the four pillars of OOP with a one-sentence example for each."
      ),
      mcq = PythonLessonMcq(
        question = "Which four core principles form the foundation of Object-Oriented Programming?",
        options = listOf(
          "Loops, Variables, Strings, Lists",
          "Encapsulation, Abstraction, Inheritance, Polymorphism",
          "Compiling, Linking, Debugging, Testing",
          "Import, Export, Yield, Return"
        ),
        correctIndex = 1,
        explanation = "The four pillars of OOP are Encapsulation, Abstraction, Inheritance, and Polymorphism."
      )
    ),
    PythonLesson(
      id = "py_a_02",
      number = 2,
      level = PythonLevel.ADVANCED,
      topicName = "Classes",
      introduction = "Before you can construct houses, an architect draws a blueprint. In Python, a `class` is that reusable blueprint.",
      definition = "A `class` is a user-defined template defined with the `class ClassName:` keyword that specifies the attributes and methods every created object will possess.",
      detailedExplanation = "Class names follow `PascalCase` by PEP 8 convention (e.g., `BankAccount`, `StudentProfile`). A class defines shared attributes, an optional `__init__` initializer, and methods operating on `self`. Writing a class definition itself allocates no individual student data—memory for specific instances is created when you instantiate objects from the class.",
      importantPoints = listOf(
        "Use `PascalCase` for class names.",
        "Docstrings immediately inside `class Foo:` document the class.",
        "Python supports clean `@dataclass` decorators for data-heavy classes too!"
      ),
      syntax = """class Rectangle:
    def area(self, w, h):
        return w * h""",
      exampleSummary = "Define a clean `Rectangle` class and a Python `@dataclass` Product blueprint.",
      workingProgram = """from dataclasses import dataclass

@dataclass
class Book:
    title: str
    pages: int

b = Book("Clean Python", 320)
print(b)
print("Pages:", b.pages)""",
      expectedOutput = """Book(title='Clean Python', pages=320)
Pages: 320""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("@dataclass", "Auto-generates `__init__` and nice `__repr__` printing cleanly."),
        PythonLineExplanation("b = Book(\"Clean Python\", 320)", "Creates an instance from the `Book` class.")
      ),
      realWorldApplications = listOf(
        "Defining database ORM models in Django and SQLAlchemy",
        "Representing structured API request/response schemas with `@dataclass`"
      ),
      commonErrors = listOf(
        "Writing `class my_book:` in snake_case instead of `PascalCase`.",
        "Leaving a class body empty without `pass`."
      ),
      practiceQuestions = listOf(
        "Define a `Circle` class with a constant `PI = 3.14159` and `area(radius)` method.",
        "Create a `@dataclass` for `User(id: int, username: str)`."
      ),
      mcq = PythonLessonMcq(
        question = "According to PEP 8, what naming style should Python class names use?",
        options = listOf("snake_case", "UPPER_CASE", "PascalCase (CapWords)", "kebab-case"),
        correctIndex = 2,
        explanation = "PEP 8 specifies `PascalCase` (CapWords), such as `StudentRecord`, for Python classes."
      )
    ),
    PythonLesson(
      id = "py_a_03",
      number = 3,
      level = PythonLevel.ADVANCED,
      topicName = "Objects",
      introduction = "Once a class blueprint is ready, creating concrete independent instances lets each object carry its own state.",
      definition = "An object is a concrete runtime instance created by calling a class (`obj = ClassName(...)`), holding its own attribute dictionary (`obj.__dict__`) and memory identity.",
      detailedExplanation = "You can stamp out hundreds of objects from one class (`car1 = Car(...)`, `car2 = Car(...)`). Each object has a unique `id()` and independent instance attributes—updating `car1.speed` does not alter `car2.speed`. Use `isinstance(obj, ClassName)` to verify an object's class cleanly.",
      importantPoints = listOf(
        "Instantiation syntax: `p = Person(\"Aria\")` (no `new` keyword in Python!).",
        "Each object keeps separate instance data unless explicitly sharing class attributes.",
        "`obj.__dict__` exposes an object's instance attributes as a Python dict."
      ),
      syntax = """user1 = User("Ali")
user2 = User("Neha")""",
      exampleSummary = "Instantiate multiple independent `Laptop` objects and inspect `isinstance` and `__dict__`.",
      workingProgram = """class Laptop:
    def __init__(self, brand, ram_gb):
        self.brand = brand
        self.ram_gb = ram_gb

l1 = Laptop("ThinkPad", 16)
l2 = Laptop("MacBook", 32)
l1.ram_gb = 24

print("l1 dict:", l1.__dict__)
print("l2 dict:", l2.__dict__)
print("Same object?", l1 is l2, "| Is Laptop?", isinstance(l1, Laptop))""",
      expectedOutput = """l1 dict: {'brand': 'ThinkPad', 'ram_gb': 24}
l2 dict: {'brand': 'MacBook', 'ram_gb': 32}
Same object? False | Is Laptop? True""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("l1 = Laptop(\"ThinkPad\", 16)", "Calls `Laptop.__init__` automatically without using `new`."),
        PythonLineExplanation("l1.ram_gb = 24", "Modifies only `l1`; `l2.ram_gb` remains 32.")
      ),
      realWorldApplications = listOf(
        "Spawning multiple game enemies, players, or active shopping carts in memory",
        "Managing distinct database or HTTP client connections"
      ),
      commonErrors = listOf(
        "Writing `new Laptop(...)` from Java/C++ triggers `SyntaxError`.",
        "Assigning `l2 = Laptop` (without `()`) creates a class alias instead of an object!"
      ),
      practiceQuestions = listOf(
        "Create two `Counter` objects and increment only the first twice; print both values.",
        "Inspect `isinstance(obj, Laptop)` vs `type(obj) == Laptop`."
      ),
      mcq = PythonLessonMcq(
        question = "How do you create an object from class `Car` in Python?",
        options = listOf("new Car()", "create Car()", "Car()", "Car.new()"),
        correctIndex = 2,
        explanation = "Python instantiates objects directly by calling the class like a function: `Car()`."
      )
    ),
    PythonLesson(
      id = "py_a_04",
      number = 4,
      level = PythonLevel.ADVANCED,
      topicName = "Constructors",
      introduction = "A newborn object shouldn't start empty and half-configured—constructors initialize essential values the moment an object is born.",
      definition = "In Python, `__init__(self, ...)` is the initializer (commonly called the constructor) invoked automatically right after a new object is allocated by `__new__`.",
      detailedExplanation = "When you call `Student(\"Kiran\", 95)`, Python allocates the empty object first (`__new__`) and immediately calls `__init__(self, \"Kiran\", 95)` to set initial attributes (`self.name = name`). Note `__init__` must NEVER return a value (only `None`). Constructors can also define default parameter values!",
      importantPoints = listOf(
        "`__init__` runs automatically during instantiation.",
        "Always takes `self` as its first parameter.",
        "Supports default arguments (`def __init__(self, balance=0):`).",
        "Python supports only ONE active `__init__` per class (use default args or `@classmethod` factories for alternatives)."
      ),
      syntax = """class BankAccount:
    def __init__(self, owner, balance=0):
        self.owner = owner
        self.balance = balance""",
      exampleSummary = "Initialize bank accounts with required owner and optional default balance.",
      workingProgram = """class BankAccount:
    def __init__(self, owner, balance=0):
        self.owner = owner
        self.balance = balance

a1 = BankAccount("Priya", 1500)
a2 = BankAccount("Dev")
print(a1.owner, "->", a1.balance)
print(a2.owner, "->", a2.balance)""",
      expectedOutput = """Priya -> 1500
Dev -> 0""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("def __init__(self, owner, balance=0):", "Constructor accepting required `owner` and optional `balance` defaulting to 0."),
        PythonLineExplanation("BankAccount(\"Dev\")", "Automatically sets `a2.balance = 0`.")
      ),
      realWorldApplications = listOf(
        "Validating required fields (`if balance < 0: raise ValueError(...)`) on creation",
        "Opening initial state cleanly in widgets and API clients"
      ),
      commonErrors = listOf(
        "Writing `def _init_(self)` with single underscores instead of double `__init__`!",
        "Trying to write two separate `def __init__` methods—the second silently overwrites the first!"
      ),
      practiceQuestions = listOf(
        "Add validation inside `__init__` so negative initial balance raises `ValueError`.",
        "Write an `Employee` constructor accepting `name` and optional `role='Intern'`."
      ),
      mcq = PythonLessonMcq(
        question = "Which special method automatically initializes an object's attributes upon creation?",
        options = listOf("__start__", "__construct__", "__init__", "__main__"),
        correctIndex = 2,
        explanation = "`__init__(self, ...)` (with double underscores) initializes newly created objects."
      )
    ),
    PythonLesson(
      id = "py_a_05",
      number = 5,
      level = PythonLevel.ADVANCED,
      topicName = "Instance Variables",
      introduction = "Each student has a different name and roll number—instance variables keep each object's personal data isolated.",
      definition = "Instance variables are attributes prefixed with `self.` inside `__init__` or instance methods, meaning every object stores its own independent copy.",
      detailedExplanation = "Changing `s1.score = 99` leaves `s2.score` completely untouched because instance variables live inside each individual object's `__dict__`. Always initialize all expected instance variables inside `__init__` rather than adding surprise attributes randomly inside later methods.",
      importantPoints = listOf(
        "Declared via `self.attribute_name = value`.",
        "Owned per object—modifying one instance never affects others.",
        "Accessed via `object.attribute_name` externally or `self.attribute_name` internally."
      ),
      syntax = """class Player:
    def __init__(self, tag):
        self.tag = tag
        self.hp = 100""",
      exampleSummary = "Show two `Player` instances tracking independent HP values after taking damage.",
      workingProgram = """class Player:
    def __init__(self, name, hp=100):
        self.name = name
        self.hp = hp

    def hit(self, dmg):
        self.hp = max(0, self.hp - dmg)

p1 = Player("Hero")
p2 = Player("Mage")
p1.hit(30)
print(p1.name, "HP:", p1.hp)
print(p2.name, "HP:", p2.hp)""",
      expectedOutput = """Hero HP: 70
Mage HP: 100""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("self.hp = hp", "Allocates separate `hp` attribute for each Player instance."),
        PythonLineExplanation("p1.hit(30)", "Reduces `p1.hp` to 70 while `p2.hp` stays 100.")
      ),
      realWorldApplications = listOf(
        "Storing per-user carts, scores, or form field states",
        "Tracking per-connection sockets and retry counters"
      ),
      commonErrors = listOf(
        "Forgetting `self.` (`hp = hp`), which creates a temporary local variable that vanishes when `__init__` returns!",
        "Accidentally declaring a mutable `items = []` directly in class body instead of `self.items = []` inside `__init__`."
      ),
      practiceQuestions = listOf(
        "Add an `xp` instance variable starting at 0 to `Player` and write `gain_xp(pts)`.",
        "Verify why `items = []` inside `class Bag:` breaks two bags sharing the same list."
      ),
      mcq = PythonLessonMcq(
        question = "Where should object-specific variables like `self.name` and `self.balance` be initialized?",
        options = listOf("Outside the class", "Inside `__init__` using `self.`", "Inside `@staticmethod`", "At the class body top level as `items = []`"),
        correctIndex = 1,
        explanation = "Assigning `self.attr = ...` inside `__init__` ensures every instance owns its own independent value."
      )
    ),
    PythonLesson(
      id = "py_a_06",
      number = 6,
      level = PythonLevel.ADVANCED,
      topicName = "Class Variables",
      introduction = "What if every object of a class shares the same constant—like a bank's interest rate or a counter of total objects created?",
      definition = "Class variables are attributes defined directly inside a class body (outside methods) that are shared across ALL instances of that class.",
      detailedExplanation = "Instead of duplicating a shared value inside 10,000 objects, define it once on the class (`school = \"Pbrain Academy\"`). Always modify a class variable through `ClassName.count += 1`—if you accidentally write `self.count += 1`, Python creates a NEW shadowing instance variable on that one object instead of updating the shared class counter!",
      importantPoints = listOf(
        "Shared across all instances (`ClassName.var`).",
        "Ideal for class-wide constants and instance counters.",
        "Update via `ClassName.attr`, NEVER `self.attr = ...` (which shadows on the instance)."
      ),
      syntax = """class Student:
    school = "Pbrain"
    total_count = 0""",
      exampleSummary = "Track total created `Ticket` instances using a shared class counter and sequential IDs.",
      workingProgram = """class Ticket:
    next_id = 101  # class variable shared by all instances

    def __init__(self, title):
        self.id = Ticket.next_id
        Ticket.next_id += 1
        self.title = title

t1 = Ticket("Login issue")
t2 = Ticket("UI alignment")
print(f"#{t1.id}: {t1.title}")
print(f"#{t2.id}: {t2.title} | Next ID will be {Ticket.next_id}")""",
      expectedOutput = """#101: Login issue
#102: UI alignment | Next ID will be 103""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("next_id = 101", "Class attribute owned by `Ticket` itself."),
        PythonLineExplanation("Ticket.next_id += 1", "Updates the shared class counter safely on each instantiation.")
      ),
      realWorldApplications = listOf(
        "Auto-incrementing IDs, tracking active connections, and shared configuration defaults",
        "Defining tax/interest rates common across accounts"
      ),
      commonErrors = listOf(
        "Defining mutable `tags = []` as a class variable and mutating `self.tags.append(...)`—every object ends up sharing the same list!",
        "Writing `self.next_id += 1` which creates a per-instance copy instead of changing `Ticket.next_id`."
      ),
      practiceQuestions = listOf(
        "Check `t1.__dict__` vs `Ticket.__dict__` to confirm where `next_id` lives.",
        "Add a `category = \"Support\"` class variable and read it from both `Ticket` and `t1`."
      ),
      mcq = PythonLessonMcq(
        question = "To update a shared class variable `count` inside `__init__`, how should you write it?",
        options = listOf("count += 1", "self.count += 1", "ClassName.count += 1", "global count"),
        correctIndex = 2,
        explanation = "Writing `ClassName.count += 1` updates the shared class attribute; `self.count += 1` would create an instance shadow variable."
      )
    ),
    PythonLesson(
      id = "py_a_07",
      number = 7,
      level = PythonLevel.ADVANCED,
      topicName = "Instance Methods",
      introduction = "Instance methods bring objects to life—they read and update an object's attributes using `self`.",
      definition = "An instance method is a regular method inside a class that automatically receives the calling object (`self`) as its first argument.",
      detailedExplanation = "When you call `cart.add(\"Book\")`, Python silently translates it into `Cart.add(cart, \"Book\")`, binding `self` to `cart`. That is why every instance method needs `self` as its first parameter! Instance methods can inspect `self.attrs`, mutate them, and invoke other methods via `self.other_method()`.",
      importantPoints = listOf(
        "First parameter is always named `self` by convention.",
        "Can read/modify both `self` instance state and class state.",
        "Called on an object instance: `obj.method(...)`."
      ),
      syntax = """class Cart:
    def add_item(self, item):
        self.items.append(item)""",
      exampleSummary = "Build a `ShoppingCart` class with instance methods to add items and compute totals.",
      workingProgram = """class Cart:
    def __init__(self):
        self.items = []

    def add(self, name, price):
        self.items.append((name, price))

    def total(self):
        return sum(price for _, price in self.items)

c = Cart()
c.add("Python Book", 450)
c.add("Notebook", 120)
print("Items:", len(c.items), "| Total: Rs.", c.total())""",
      expectedOutput = """Items: 2 | Total: Rs. 570""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("def add(self, name, price):", "`self` receives `c` automatically when calling `c.add(...)`."),
        PythonLineExplanation("def total(self):", "Sums prices stored in `self.items` for that specific cart.")
      ),
      realWorldApplications = listOf(
        "`str.upper()`, `list.append()`, `dict.get()` are all instance methods!",
        "Business actions like `order.cancel()` and `account.deposit(amt)`"
      ),
      commonErrors = listOf(
        "Omitting `self` in `def show():` triggers `TypeError: show() takes 0 positional arguments but 1 was given`.",
        "Calling `Cart.total()` on the class without an instance."
      ),
      practiceQuestions = listOf(
        "Add a `clear()` instance method to `Cart` that empties `self.items`.",
        "Add a `discount(percent)` method returning discounted `total()`."
      ),
      mcq = PythonLessonMcq(
        question = "What does Python automatically pass as the first argument to an instance method when calling `obj.run()`?",
        options = listOf("The class itself (`cls`)", "Nothing", "The instance (`obj` -> `self`)", "A module reference"),
        correctIndex = 2,
        explanation = "Calling `obj.run()` automatically passes `obj` as the first parameter (`self`)."
      )
    ),
    PythonLesson(
      id = "py_a_08",
      number = 8,
      level = PythonLevel.ADVANCED,
      topicName = "Class Methods",
      introduction = "Need an alternative constructor—like creating a `Date` from `\"2025-05-01\"` or updating class-wide configuration?",
      definition = "A class method is decorated with `@classmethod` and receives the class itself (`cls`) rather than an instance (`self`) as its first parameter.",
      detailedExplanation = "Because `cls` refers to the class (including subclasses when inherited!), `@classmethod` is Python's clean way to create **alternative factory constructors**—just like `dict.fromkeys()` or `datetime.date.fromisoformat()` in the standard library! It can also safely read or modify class-level variables.",
      importantPoints = listOf(
        "Decorated with `@classmethod` and takes `cls` as first parameter.",
        "Can be called directly on the class: `Student.from_string(\"Ali,90\")`.",
        "Inheritance-friendly: returning `cls(...)` creates an instance of whichever subclass called it!"
      ),
      syntax = """class User:
    @classmethod
    def from_csv(cls, row):
        name, role = row.split(",")
        return cls(name, role)""",
      exampleSummary = "Create an alternative `@classmethod` factory constructor parsing comma-separated strings.",
      workingProgram = """class Student:
    passing_marks = 40

    def __init__(self, name, score):
        self.name = name
        self.score = score

    @classmethod
    def from_csv(cls, line):
        name, score = line.split(",")
        return cls(name.strip(), int(score))

    @classmethod
    def set_passing_marks(cls, val):
        cls.passing_marks = val

s = Student.from_csv("Tanvi, 91")
Student.set_passing_marks(50)
print(f"{s.name} scored {s.score} (Pass >= {Student.passing_marks})")""",
      expectedOutput = """Tanvi scored 91 (Pass >= 50)""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("@classmethod", "Marks `from_csv` to receive `cls` (`Student`) automatically."),
        PythonLineExplanation("return cls(name.strip(), int(score))", "Calls `Student(...)` cleanly to construct a new instance.")
      ),
      realWorldApplications = listOf(
        "Alternative constructors like `Model.from_json()`, `Date.from_timestamp()`",
        "Mutating shared class-level settings cleanly"
      ),
      commonErrors = listOf(
        "Forgetting `@classmethod` decorator and expecting `cls` to bind automatically.",
        "Hardcoding `Student(...)` instead of `cls(...)`, breaking subclasses."
      ),
      practiceQuestions = listOf(
        "Add `@classmethod def guest(cls): return cls(\"Guest\", 0)` to `Student`.",
        "Explain why `cls(...)` beats hardcoding `Student(...)` inside a classmethod."
      ),
      mcq = PythonLessonMcq(
        question = "What first argument does a `@classmethod` receive automatically?",
        options = listOf("`self` (the instance)", "`cls` (the class)", "None", "`super`"),
        correctIndex = 1,
        explanation = "A `@classmethod` receives the class `cls` as its first parameter."
      )
    ),
    PythonLesson(
      id = "py_a_09",
      number = 9,
      level = PythonLevel.ADVANCED,
      topicName = "Static Methods",
      introduction = "Sometimes a helper function belongs logically to a class—like checking if an email string is valid—yet doesn't need `self` OR `cls`.",
      definition = "A static method is decorated with `@staticmethod`, lives inside a class namespace for organization, and takes NO automatic `self` or `cls` parameter.",
      detailedExplanation = "Think of `@staticmethod` as a regular utility function grouped neatly inside a class because it relates conceptually to that domain (e.g., `MathUtils.is_prime(n)` or `User.is_valid_email(s)`). You can call it on the class OR on an instance with identical behavior, and it never touches instance or class state.",
      importantPoints = listOf(
        "Decorated with `@staticmethod`; takes NO `self` or `cls`.",
        "Callable via `ClassName.helper(...)` or `obj.helper(...)`.",
        "Compare 3 method types: Instance (`self`), Class (`cls`), Static (neither)."
      ),
      syntax = """class Validator:
    @staticmethod
    def is_even(n):
        return n % 2 == 0""",
      exampleSummary = "Compare `@staticmethod` validation helpers against instance methods inside `PasswordTool`.",
      workingProgram = """class PasswordTool:
    def __init__(self, label):
        self.label = label

    @staticmethod
    def is_strong(pwd):
        has_len = len(pwd) >= 8
        has_digit = any(ch.isdigit() for ch in pwd)
        return has_len and has_digit

print("abc123 strong?", PasswordTool.is_strong("abc123"))
print("Pbrain2026 strong?", PasswordTool.is_strong("Pbrain2026"))""",
      expectedOutput = """abc123 strong? False
Pbrain2026 strong? True""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("@staticmethod", "Prevents Python from binding `self` or `cls` automatically."),
        PythonLineExplanation("PasswordTool.is_strong(...)", "Acts as a clean namespaced validator utility.")
      ),
      realWorldApplications = listOf(
        "Stateless input validators, unit converters, and math helpers grouped on domain classes",
        "Preventing global namespace clutter"
      ),
      commonErrors = listOf(
        "Forgetting `@staticmethod` on a method without `self`, which crashes when called on an instance (`TypeError`).",
        "Using `@staticmethod` when the method needs to construct `cls(...)`—use `@classmethod` instead."
      ),
      practiceQuestions = listOf(
        "Add `@staticmethod def celsius_to_kelvin(c):` to a `Temperature` class.",
        "Compare when to choose instance method vs `@classmethod` vs `@staticmethod`."
      ),
      mcq = PythonLessonMcq(
        question = "Which decorator defines a method inside a class that receives NEITHER `self` nor `cls`?",
        options = listOf("@classmethod", "@property", "@staticmethod", "@abstractmethod"),
        correctIndex = 2,
        explanation = "`@staticmethod` behaves like a plain function stored in a class's namespace with no `self` or `cls` argument."
      )
    ),
    PythonLesson(
      id = "py_a_10",
      number = 10,
      level = PythonLevel.ADVANCED,
      topicName = "Inheritance",
      introduction = "Why rewrite `name`, `email`, and `login()` for Student, Instructor, and Admin separately when they all share common `User` behavior?",
      definition = "Inheritance allows a child (derived) class `class Child(Parent):` to inherit attributes and methods from a parent (base) class, extending or specializing them while reusing code.",
      detailedExplanation = "Inheritance models an 'is-a' relationship (`Dog` is an `Animal`, `SavingsAccount` is a `BankAccount`). The child inherits all parent methods automatically and can call `super().__init__(...)` to let the parent set up shared attributes first before adding child-specific fields. Use `issubclass(Child, Parent)` or `isinstance(obj, Parent)` to check hierarchy.",
      importantPoints = listOf(
        "Syntax: `class Dog(Animal):` (parent inside parentheses).",
        "Call `super().__init__(...)` inside child `__init__` to initialize parent state properly.",
        "`isinstance(dog, Animal)` is `True` for parent classes too."
      ),
      syntax = """class Child(Parent):
    def __init__(self, x, y):
        super().__init__(x)
        self.y = y""",
      exampleSummary = "Extend a base `Vehicle` class into an `ElectricCar` child using `super().__init__`.",
      workingProgram = """class Vehicle:
    def __init__(self, brand):
        self.brand = brand

    def start(self):
        return f"{self.brand} engine started"

class ElectricCar(Vehicle):
    def __init__(self, brand, battery_kwh):
        super().__init__(brand)
        self.battery_kwh = battery_kwh

    def charge(self):
        return f"Charging {self.battery_kwh} kWh battery"

ev = ElectricCar("BYD", 75)
print(ev.start())
print(ev.charge())
print("Is Vehicle?", isinstance(ev, Vehicle))""",
      expectedOutput = """BYD engine started
Charging 75 kWh battery
Is Vehicle? True""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("class ElectricCar(Vehicle):", "ElectricCar inherits attributes and `.start()` from Vehicle."),
        PythonLineExplanation("super().__init__(brand)", "Delegates setting `self.brand` to parent `Vehicle.__init__`.")
      ),
      realWorldApplications = listOf(
        "Custom exceptions (`class NotFoundError(Exception)`)",
        "Framework base classes like Django `models.Model` and unittest `TestCase`"
      ),
      commonErrors = listOf(
        "Defining `__init__` in a child class and forgetting `super().__init__(...)`, leaving parent attributes missing!",
        "Using inheritance where composition ('has-a') fits better."
      ),
      practiceQuestions = listOf(
        "Create `Person(name)` -> `Developer(Person, language)` using `super().__init__`.",
        "Check `issubclass(ElectricCar, Vehicle)` in code."
      ),
      mcq = PythonLessonMcq(
        question = "Inside a child class, which built-in function delegates to methods or `__init__` of the parent class?",
        options = listOf("parent()", "base()", "super()", "this()"),
        correctIndex = 2,
        explanation = "`super()` resolves the parent class (following MRO) cleanly—e.g. `super().__init__(...)`."
      )
    ),
    PythonLesson(
      id = "py_a_11",
      number = 11,
      level = PythonLevel.ADVANCED,
      topicName = "Multiple Inheritance",
      introduction = "Unlike Java classes, Python lets a class combine small reusable capabilities ('mixins') from more than one parent class.",
      definition = "Multiple inheritance lets a subclass inherit from two or more parent classes (`class Child(ParentA, ParentB):`), resolved deterministically using C3 Linearization Method Resolution Order (MRO).",
      detailedExplanation = "When `Child(A, B)` inherits from multiple parents, which parent wins if both define `.info()`? Python uses the **MRO (Method Resolution Order)**—inspectable via `Child.__mro__` or `Child.mro()`—searching left-to-right depth-first cleanly (Diamond Problem solved via C3 linearization). In real apps, multiple inheritance shines for small focused Mixin classes like `LoggableMixin` and `SerializableMixin`.",
      importantPoints = listOf(
        "Syntax: `class SmartDevice(Phone, Camera):`.",
        "Inspect lookup order anytime via `ClassName.mro()`.",
        "Cooperative `super()` chains cleanly across parents along the MRO."
      ),
      syntax = """class Flyable:
    def fly(self): return "Flying"
class Swimmable:
    def swim(self): return "Swimming"
class Duck(Flyable, Swimmable):
    pass""",
      exampleSummary = "Combine two capability classes into `SmartWatch` and print its Python MRO.",
      workingProgram = """class Clock:
    def time_info(self):
        return "10:30 AM"

class StepTracker:
    def steps(self):
        return 6420

class SmartWatch(Clock, StepTracker):
    pass

sw = SmartWatch()
print("Time:", sw.time_info(), "| Steps:", sw.steps())
print("MRO:", [c.__name__ for c in SmartWatch.mro()])""",
      expectedOutput = """Time: 10:30 AM | Steps: 6420
MRO: ['SmartWatch', 'Clock', 'StepTracker', 'object']""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("class SmartWatch(Clock, StepTracker):", "Inherits methods from both `Clock` and `StepTracker`."),
        PythonLineExplanation("SmartWatch.mro()", "Prints exact lookup chain Python follows to resolve attributes.")
      ),
      realWorldApplications = listOf(
        "Django REST Framework class-based view mixins (`ListModelMixin`, `CreateModelMixin`)",
        "Adding logging or JSON serialization mixins cleanly"
      ),
      commonErrors = listOf(
        "Creating ambiguous diamond hierarchies without `super()` so a parent `__init__` runs twice.",
        "Inheriting too many unrelated heavy parents instead of using composition."
      ),
      practiceQuestions = listOf(
        "Build a diamond hierarchy `A -> B(A), C(A) -> D(B, C)` and inspect `D.mro()`.",
        "Create a `JsonMixin` adding `to_json()` to any class."
      ),
      mcq = PythonLessonMcq(
        question = "Which attribute or method shows the exact lookup path Python uses for multiple inheritance?",
        options = listOf("__dict__", "mro() / __mro__", "__path__", "__parents__"),
        correctIndex = 1,
        explanation = "`ClassName.mro()` (or `ClassName.__mro__`) returns Python's C3 Method Resolution Order list."
      )
    ),
    PythonLesson(
      id = "py_a_12",
      number = 12,
      level = PythonLevel.ADVANCED,
      topicName = "Multilevel Inheritance",
      introduction = "Specialization often happens in stages: Animal -> Mammal -> Dog, or LivingThing -> Employee -> Manager.",
      definition = "Multilevel inheritance forms a chain across generations (`Grandparent -> Parent -> Child`), where each child inherits features from all ancestors above it.",
      detailedExplanation = "In multilevel inheritance, `GrandChild` accesses methods and attributes of both `Child` and `Base`. Each tier calls `super().__init__(...)` so initialization flows cleanly down the chain without skipping any ancestor.",
      importantPoints = listOf(
        "Chain structure: `class B(A):`, `class C(B):`.",
        "`C` inherits methods of both `B` and `A`.",
        "Cooperative `super()` initializes `A`, then `B`, then `C`."
      ),
      syntax = """class A: ...
class B(A): ...
class C(B): ...""",
      exampleSummary = "Model a 3-tier `Person -> Employee -> TechLead` multilevel hierarchy.",
      workingProgram = """class Person:
    def __init__(self, name):
        self.name = name

class Employee(Person):
    def __init__(self, name, emp_id):
        super().__init__(name)
        self.emp_id = emp_id

class TechLead(Employee):
    def __init__(self, name, emp_id, team_size):
        super().__init__(name, emp_id)
        self.team_size = team_size

    def card(self):
        return f"{self.name} (#{self.emp_id}) leads {self.team_size} devs"

lead = TechLead("Ritu", 408, 6)
print(lead.card())
print("Is Person?", isinstance(lead, Person), "| Is Employee?", isinstance(lead, Employee))""",
      expectedOutput = """Ritu (#408) leads 6 devs
Is Person? True | Is Employee? True""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("class TechLead(Employee):", "Derives from `Employee`, which already derives from `Person`."),
        PythonLineExplanation("isinstance(lead, Person)", "True across every ancestor level in the chain.")
      ),
      realWorldApplications = listOf(
        "Hierarchical UI widget classes (`View -> TextView -> Button`)",
        "Error hierarchies (`Exception -> OSError -> FileNotFoundError`)"
      ),
      commonErrors = listOf(
        "Skipping `super().__init__()` at the middle level, leaving grandparent fields unset.",
        "Making inheritance chains overly deep (keep within 2–4 clear tiers)."
      ),
      practiceQuestions = listOf(
        "Build `Device -> Computer -> Laptop` with each tier adding one method.",
        "Inspect `TechLead.mro()` to observe the linear chain."
      ),
      mcq = PythonLessonMcq(
        question = "If `C` inherits from `B`, and `B` inherits from `A`, what is `isinstance(C(), A)`?",
        options = listOf("False", "True", "Only if B calls super", "Raises TypeError"),
        correctIndex = 1,
        explanation = "Inheritance is transitive: an instance of `C` is also an instance of `B` and `A`."
      )
    ),
    PythonLesson(
      id = "py_a_13",
      number = 13,
      level = PythonLevel.ADVANCED,
      topicName = "Polymorphism",
      introduction = "One interface, many shapes: calling `shape.area()` or `len(x)` works whether `x` is a Circle, Square, string, or dictionary!",
      definition = "Polymorphism means different classes share a common method or operator interface so the same call behaves appropriately for whichever concrete object is passed.",
      detailedExplanation = "Python celebrates **Duck Typing**: 'If it walks like a duck and quacks like a duck, it's a duck.' Functions don't need strict inheritance just to loop over `[Circle(3), Square(4)]` and call `.area()` on each! Built-in polymorphism also powers operators: `+` adds ints AND concatenates strings/lists (`__add__`), while `len()` queries `__len__` across diverse collections.",
      importantPoints = listOf(
        "Same method call (`obj.speak()`) executes the object's specific implementation.",
        "Duck typing focuses on what methods an object supports rather than its strict class.",
        "Operator polymorphism lets `+`, `*`, `==`, `len()` work uniformly."
      ),
      syntax = """for notifier in [EmailNotifier(), SmsNotifier()]:
    notifier.send("Welcome!")""",
      exampleSummary = "Demonstrate duck-typed polymorphism across `Circle` and `Rectangle` shapes.",
      workingProgram = """class Circle:
    def __init__(self, r):
        self.r = r
    def area(self):
        return round(3.14159 * self.r * self.r, 2)

class Rectangle:
    def __init__(self, w, h):
        self.w, self.h = w, h
    def area(self):
        return self.w * self.h

shapes = [Circle(3), Rectangle(4, 5)]
for s in shapes:
    print(f"{type(s).__name__} area = {s.area()}")""",
      expectedOutput = """Circle area = 28.27
Rectangle area = 20""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("shapes = [Circle(3), Rectangle(4, 5)]", "Even without sharing a parent class, both expose `.area()`."),
        PythonLineExplanation("s.area()", "Dispatches to `Circle.area` or `Rectangle.area` dynamically at runtime.")
      ),
      realWorldApplications = listOf(
        "Pluggable payment gateways (`Stripe`, `UPI`, `Card`) sharing `.pay(amount)`",
        "Duck-typed file-like objects (`open()` files, `io.StringIO`, HTTP streams)"
      ),
      commonErrors = listOf(
        "Overusing rigid `if type(x) == ...:` chains instead of letting polymorphism dispatch `.area()` automatically.",
        "Forgetting to implement a required interface method in one of the sibling classes."
      ),
      practiceQuestions = listOf(
        "Add a `Triangle(base, height)` class with `.area()` and append it to `shapes`.",
        "Demonstrate polymorphism with built-in `len()` on a `str`, `list`, and `dict`."
      ),
      mcq = PythonLessonMcq(
        question = "What is 'Duck Typing' in Python polymorphism?",
        options = listOf(
          "Requiring every class to inherit from `Duck`",
          "Allowing any object with the expected methods/attributes to be used regardless of class",
          "Casting integers to floats",
          "Blocking dynamic types"
        ),
        correctIndex = 1,
        explanation = "Duck typing checks capability (does the object have `.area()`?) rather than rigid inheritance."
      )
    ),
    PythonLesson(
      id = "py_a_14",
      number = 14,
      level = PythonLevel.ADVANCED,
      topicName = "Encapsulation",
      introduction = "You shouldn't be able to set a bank balance directly to `-999999` from outside—encapsulation protects internal invariants.",
      definition = "Encapsulation bundles data and methods inside a class while restricting direct external modification via naming conventions (`_protected`, `__private`) and `@property` getters/setters.",
      detailedExplanation = "Python uses clear conventions plus name mangling: a single leading underscore (`self._balance`) signals 'internal—handle via methods'. A double leading underscore (`self.__pin`) triggers **name mangling** into `_ClassName__pin` so subclasses or callers cannot overwrite it accidentally. With `@property` and `@prop.setter`, you can enforce validation seamlessly while keeping clean `acc.balance` syntax!",
      importantPoints = listOf(
        "`public`: accessible everywhere (`self.name`).",
        "`_protected`: single underscore convention—internal use.",
        "`__private`: double underscore triggers name mangling (`_Class__attr`).",
        "`@property` lets you run validation logic cleanly on reads and writes."
      ),
      syntax = """class Account:
    def __init__(self, bal):
        self.__balance = bal
    @property
    def balance(self):
        return self.__balance""",
      exampleSummary = "Protect wallet balance with `__balance` and validated `@property` setter.",
      workingProgram = """class Wallet:
    def __init__(self, initial):
        self.__balance = initial

    @property
    def balance(self):
        return self.__balance

    @balance.setter
    def balance(self, value):
        if value < 0:
            raise ValueError("Balance cannot be negative!")
        self.__balance = value

w = Wallet(500)
w.balance = 800
print("Updated balance:", w.balance)
try:
    w.balance = -50
except ValueError as err:
    print("Rejected:", err)""",
      expectedOutput = """Updated balance: 800
Rejected: Balance cannot be negative!""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("self.__balance = initial", "Private attribute protected via name mangling."),
        PythonLineExplanation("@balance.setter", "Automatically validates `w.balance = ...` assignments.")
      ),
      realWorldApplications = listOf(
        "Guarding invariants on financial balances, passwords, and health metrics",
        "Computing derived read-only fields like `user.full_name` dynamically via `@property`"
      ),
      commonErrors = listOf(
        "Thinking `__private` is cryptographically unbreakable—Python trusts consenting adults and still stores `_ClassName__attr`.",
        "Calling a `@property` with parentheses `w.balance()`—properties are accessed like attributes without `()`!"
      ),
      practiceQuestions = listOf(
        "Create a `Celsius` class with `@property` `.temperature` rejecting values below `-273.15`.",
        "Add a read-only `@property def fahrenheit(self)` returning `(self.temperature * 9/5) + 32`."
      ),
      mcq = PythonLessonMcq(
        question = "What happens internally in Python when you name an attribute `self.__secret` inside `class Vault:`?",
        options = listOf(
          "It is encrypted with AES",
          "It is name-mangled to `_Vault__secret`",
          "It causes SyntaxError",
          "It becomes a global variable"
        ),
        correctIndex = 1,
        explanation = "Double leading underscores (not ending in `__`) trigger name mangling to `_ClassName__attr`."
      )
    ),
    PythonLesson(
      id = "py_a_15",
      number = 15,
      level = PythonLevel.ADVANCED,
      topicName = "Abstraction",
      introduction = "When designing plugins or payment drivers, you want to guarantee every subclass implements `.pay()`, hiding messy details behind a clean contract.",
      definition = "Abstraction hides complex implementation details behind a simple interface, enforced in Python via Abstract Base Classes (`abc.ABC`) and `@abstractmethod`.",
      detailedExplanation = "You CANNOT instantiate an abstract class (`class Shape(ABC):`) that still has unimplemented `@abstractmethod` methods—Python raises `TypeError` immediately! Every concrete subclass MUST implement all abstract methods, giving teams compile/import-time safety guarantees on contracts.",
      importantPoints = listOf(
        "Import `from abc import ABC, abstractmethod`.",
        "Cannot instantiate an abstract class with unimplemented abstract methods.",
        "Subclasses missing an `@abstractmethod` raise `TypeError` when instantiated."
      ),
      syntax = """from abc import ABC, abstractmethod

class Payment(ABC):
    @abstractmethod
    def pay(self, amount):
        pass""",
      exampleSummary = "Enforce a `Notifier` abstract base class contract with `EmailNotifier` implementation.",
      workingProgram = """from abc import ABC, abstractmethod

class Notifier(ABC):
    @abstractmethod
    def send(self, msg: str) -> str:
        pass

class EmailNotifier(Notifier):
    def send(self, msg: str) -> str:
        return f"[Email Sent] {msg}"

notifier = EmailNotifier()
print(notifier.send("Your Python certificate is ready!"))
try:
    raw = Notifier()
except TypeError as e:
    print("Cannot instantiate ABC:", str(e)[:45])""",
      expectedOutput = """[Email Sent] Your Python certificate is ready!
Cannot instantiate ABC: Can't instantiate abstract class Notifier wi""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("class Notifier(ABC):", "Declares an Abstract Base Class."),
        PythonLineExplanation("@abstractmethod", "Forces concrete subclasses like `EmailNotifier` to implement `send()`.")
      ),
      realWorldApplications = listOf(
        "Plugin architectures for storage backends (`S3Storage`, `LocalStorage`)",
        "Standard library `collections.abc` interfaces (`Iterable`, `Mapping`, `Sequence`)"
      ),
      commonErrors = listOf(
        "Forgetting to inherit from `ABC`—without `ABC`, `@abstractmethod` does NOT block instantiation!",
        "Leaving an abstract method unimplemented in a subclass."
      ),
      practiceQuestions = listOf(
        "Create an abstract `Shape(ABC)` with `@abstractmethod def area(self)` and subclass `Square`.",
        "Verify trying to instantiate a subclass that forgot `area()` raises `TypeError`."
      ),
      mcq = PythonLessonMcq(
        question = "Which standard library module provides `ABC` and `@abstractmethod` for abstraction in Python?",
        options = listOf("abstract", "abc", "typing", "interface"),
        correctIndex = 1,
        explanation = "Python's built-in `abc` (Abstract Base Classes) module defines `ABC` and `@abstractmethod`."
      )
    ),
    PythonLesson(
      id = "py_a_16",
      number = 16,
      level = PythonLevel.ADVANCED,
      topicName = "Method Overriding",
      introduction = "A child class often inherits a general method—like `calculate_bonus()`—and replaces it with specialized rules.",
      definition = "Method overriding occurs when a subclass defines a method with the exact same name as a method in its parent class, replacing or extending the parent's behavior via `super()`.",
      detailedExplanation = "At runtime, Python always looks on the object's own class first before walking up the MRO. So calling `manager.bonus()` runs `Manager.bonus()`, not `Employee.bonus()`. If you only want to ADD onto the parent behavior instead of discarding it, call `super().bonus()` inside the overridden method!",
      importantPoints = listOf(
        "Child method name matches parent method name.",
        "Replaces parent method behavior dynamically at runtime.",
        "Use `super().method_name(...)` to extend rather than totally replace parent logic."
      ),
      syntax = """class Manager(Employee):
    def bonus(self):
        return super().bonus() + 5000""",
      exampleSummary = "Override `.bonus()` in `Manager` while extending `Employee.bonus()` via `super()`.",
      workingProgram = """class Employee:
    def __init__(self, name, base_pay):
        self.name = name
        self.base_pay = base_pay

    def total_pay(self):
        return self.base_pay

class Manager(Employee):
    def total_pay(self):
        return super().total_pay() + 15000

e = Employee("Riya", 50000)
m = Manager("Vikram", 50000)
print(e.name, "Pay:", e.total_pay())
print(m.name, "Pay:", m.total_pay())""",
      expectedOutput = """Riya Pay: 50000
Vikram Pay: 65000""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("def total_pay(self):", "Overrides `Employee.total_pay` in `Manager`."),
        PythonLineExplanation("super().total_pay() + 15000", "Reuses base pay calculation from parent before adding bonus.")
      ),
      realWorldApplications = listOf(
        "Overriding `__str__` and `__repr__` inherited from `object`",
        "Customizing `.save()` or `.validate()` hooks in Django/Pydantic models"
      ),
      commonErrors = listOf(
        "Calling `self.total_pay()` instead of `super().total_pay()` inside the override—causes infinite `RecursionError`!",
        "Misspelling the parent method name accidentally."
      ),
      practiceQuestions = listOf(
        "Override `__str__(self)` on `Employee` to return `\"Employee(name, base_pay)\"`.",
        "Show calling `super().method()` inside an overridden child method."
      ),
      mcq = PythonLessonMcq(
        question = "Inside an overridden method, what happens if you accidentally call `self.method()` instead of `super().method()`?",
        options = listOf("It calls the parent method safely", "It causes infinite recursion (`RecursionError`)", "It returns None", "SyntaxError"),
        correctIndex = 1,
        explanation = "`self.method()` calls the child's own overridden version repeatedly until `RecursionError` occurs; use `super().method()` to call the parent."
      )
    ),
    PythonLesson(
      id = "py_a_17",
      number = 17,
      level = PythonLevel.ADVANCED,
      topicName = "Method Overloading Concepts",
      introduction = "Developers coming from Java or C++ expect multiple methods with the same name and different parameter counts—how does Python handle overloading?",
      definition = "Python does NOT support traditional compile-time method overloading (a second `def f(a, b)` overwrites `def f(a)`); instead, Python achieves overloading behavior cleanly using default arguments, `*args`, `**kwargs`, and `@functools.singledispatch`.",
      detailedExplanation = "Because Python binds names dynamically in a class dictionary, defining `def add(self, a, b)` followed by `def add(self, a, b, c)` simply replaces the first `add`! In Python, one flexible function using default args (`def add(a, b, c=0)`), variable `*args`, or `@singledispatch` (which dispatches by first argument type cleanly) handles all variations with zero duplication.",
      importantPoints = listOf(
        "Redefining a method name in a Python class overwrites the previous definition.",
        "Use default args (`c=0`), `=None` optional params, or `*args` for variable argument counts.",
        "Use `@functools.singledispatch` (or `@singledispatchmethod`) to specialize behavior by input type."
      ),
      syntax = """from functools import singledispatch

@singledispatch
def describe(val):
    return f"Value: {val}"

@describe.register
def _(val: int):
    return f"Integer: {val}" """,
      exampleSummary = "Demonstrate flexible overloading using `*args` plus type-based `@singledispatch`.",
      workingProgram = """from functools import singledispatch

class Calculator:
    def add(self, *nums):
        return sum(nums)

@singledispatch
def inspect_val(val):
    return f"Generic -> {val}"

@inspect_val.register
def _(val: list):
    return f"List with {len(val)} items"

calc = Calculator()
print("add(2, 3):", calc.add(2, 3))
print("add(2, 3, 5, 10):", calc.add(2, 3, 5, 10))
print(inspect_val("Pbrain"))
print(inspect_val([1, 2, 3]))""",
      expectedOutput = """add(2, 3): 5
add(2, 3, 5, 10): 20
Generic -> Pbrain
List with 3 items""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("def add(self, *nums):", "Accepts 2, 3, or any number of arguments cleanly in one method."),
        PythonLineExplanation("@singledispatch", "Routes `inspect_val(...)` dynamically depending on argument type (`list` vs generic).")
      ),
      realWorldApplications = listOf(
        "Writing clean formatting helpers like `serialize(obj)` supporting `int`, `list`, `dict`, `datetime`",
        "Optional configuration parameters (`timeout=10, retries=3`)"
      ),
      commonErrors = listOf(
        "Writing two `def process(...)` methods in the same class and wondering why calling the 1-arg version fails.",
        "Forgetting to handle 0-argument calls gracefully in `*args`."
      ),
      practiceQuestions = listOf(
        "Implement `area(a, b=None)` that computes square area `a*a` if `b is None`, else rectangle `a*b`.",
        "Register an `int` handler on `inspect_val` using `@inspect_val.register`."
      ),
      mcq = PythonLessonMcq(
        question = "If you define `def foo(self, x):` and right below it `def foo(self, x, y):` in the same Python class, what happens?",
        options = listOf(
          "Both overloads stay active",
          "The second `foo` overwrites the first `foo`",
          "Compile error",
          "Calls merge automatically"
        ),
        correctIndex = 1,
        explanation = "In Python, the later `def` statement overwrites the earlier binding in the class dictionary. Use defaults, `*args`, or `@singledispatch` instead."
      )
    ),
    PythonLesson(
      id = "py_a_18",
      number = 18,
      level = PythonLevel.ADVANCED,
      topicName = "Magic Methods",
      introduction = "Ever wondered how `+` adds your custom `Vector` objects or how `print(my_obj)` knows what readable text to display?",
      definition = "Magic (dunder) methods are special double-underscore methods like `__str__`, `__repr__`, `__len__`, `__add__`, `__eq__`, and `__call__` that customize how Python operators and built-ins interact with your class.",
      detailedExplanation = "When you run `len(playlist)`, Python invokes `playlist.__len__()`. When you run `v1 + v2`, Python calls `v1.__add__(v2)`. Implementing `__str__` gives friendly user display (`print()`), while `__repr__` gives unambiguous developer debug output. Together, dunder methods make custom classes feel just like native Python types!",
      importantPoints = listOf(
        "`__str__`: human-readable string for `print(obj)` / `str(obj)`.",
        "`__repr__`: developer string for debugger/lists (`repr(obj)`).",
        "Operators: `__add__` (`+`), `__eq__` (`==`), `__lt__` (`<`).",
        "Container protocols: `__len__` (`len()`), `__getitem__` (`obj[i]`)."
      ),
      syntax = """class Vector:
    def __init__(self, x, y): self.x, self.y = x, y
    def __add__(self, other): return Vector(self.x + other.x, self.y + other.y)
    def __str__(self): return f"({self.x}, {self.y})" """,
      exampleSummary = "Create a `Vector2D` class supporting `+`, `==`, `len()`, and readable `print()` via dunder methods.",
      workingProgram = """class Vector2D:
    def __init__(self, x, y):
        self.x, self.y = x, y

    def __add__(self, other):
        return Vector2D(self.x + other.x, self.y + other.y)

    def __eq__(self, other):
        return (self.x, self.y) == (other.x, other.y)

    def __repr__(self):
        return f"Vector2D({self.x}, {self.y})"

v1 = Vector2D(2, 3)
v2 = Vector2D(4, 1)
v3 = v1 + v2
print("v1 + v2 =", v3)
print("Equals Vector2D(6, 4)?", v3 == Vector2D(6, 4))""",
      expectedOutput = """v1 + v2 = Vector2D(6, 4)
Equals Vector2D(6, 4)? True""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("__add__(self, other)", "Enables natural `v1 + v2` syntax."),
        PythonLineExplanation("__eq__(self, other)", "Compares coordinates rather than memory addresses for `==`."),
        PythonLineExplanation("__repr__(self)", "Used by both `repr()` and `print()` when `__str__` isn't overridden.")
      ),
      realWorldApplications = listOf(
        "`pathlib.Path('/home') / 'user'` uses `__truediv__` (`/` operator)!",
        "NumPy arrays and PyTorch tensors overload `+`, `*`, `@`, `[]` via dunder methods"
      ),
      commonErrors = listOf(
        "Calling `obj.__len__()` directly instead of Pythonic `len(obj)`.",
        "Modifying `self` in-place inside `__add__` instead of returning a brand-new object!"
      ),
      practiceQuestions = listOf(
        "Implement `__len__(self)` on a `Playlist` class wrapping a list of song titles.",
        "Add `__mul__(self, scalar)` to `Vector2D`."
      ),
      mcq = PythonLessonMcq(
        question = "Which dunder method lets custom objects work directly with the `+` operator?",
        options = listOf("__plus__", "__sum__", "__add__", "__concat__"),
        correctIndex = 2,
        explanation = "`a + b` invokes `a.__add__(b)`."
      )
    ),
    PythonLesson(
      id = "py_a_19",
      number = 19,
      level = PythonLevel.ADVANCED,
      topicName = "Regular Expressions",
      introduction = "Validating email formats, extracting phone numbers, or scraping dates from messy logs would take ugly nested loops without regex.",
      definition = "Regular expressions (via Python's built-in `re` module) match, search, validate, split, and replace complex text patterns using concise pattern strings like `r\"\\d+\"`.",
      detailedExplanation = "Always prefix regex strings with `r\"...\"` (raw string) so backslashes like `\\d` (digit), `\\w` (word char), and `\\s` (whitespace) pass cleanly without escaping twice! Key `re` functions: `re.search()` (finds first match anywhere), `re.match()` (checks start of string only), `re.findall()` (lists all matches), and `re.sub()` (search-and-replace).",
      importantPoints = listOf(
        "Use raw strings `r\"\\d{4}\"` for regex patterns.",
        "`re.findall(pattern, text)` extracts all non-overlapping matches.",
        "`re.search()` scans anywhere; `re.fullmatch()` checks entire string.",
        "Compile hot patterns once with `re.compile(...)` when reused in loops."
      ),
      syntax = """import re
nums = re.findall(r"\\d+", "Order 42 costs 199")""",
      exampleSummary = "Extract numbers, hashtags, and validate a phone pattern using `re.findall`, `re.fullmatch`, and `re.sub`.",
      workingProgram = """import re

text = "Contact Pbrain: code101, year 2026! #Python #AI"
digits = re.findall(r"\\d+", text)
tags = re.findall(r"#\\w+", text)
masked = re.sub(r"\\d+", "***", text)
valid_pin = bool(re.fullmatch(r"\\d{4}", "4829"))

print("Numbers:", digits)
print("Tags:", tags)
print("Masked:", masked)
print("4-digit PIN valid?", valid_pin)""",
      expectedOutput = """Numbers: ['101', '2026']
Tags: ['#Python', '#AI']
Masked: Contact Pbrain: code***, year ***! #Python #AI
4-digit PIN valid? True""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("re.findall(r\"\\d+\", text)", "Matches one or more consecutive digits."),
        PythonLineExplanation("re.findall(r\"#\\w+\", text)", "Extracts hashtags beginning with `#` followed by word characters."),
        PythonLineExplanation("re.fullmatch(r\"\\d{4}\", \"4829\")", "Confirms the entire string consists of exactly 4 digits.")
      ),
      realWorldApplications = listOf(
        "Input validation (emails, postal codes, strong passwords)",
        "Parsing timestamps, IP addresses, and error codes out of server logs"
      ),
      commonErrors = listOf(
        "Forgetting `r\"...\"` raw strings so `\\b` or `\\d` gets misinterpreted as escape codes.",
        "Using `re.match()` expecting it to search mid-string—use `re.search()` instead!"
      ),
      practiceQuestions = listOf(
        "Extract all capitalized words from a sentence using `r\"\\b[A-Z][a-z]+\\b\"`.",
        "Replace multiple spaces `'a   b    c'` with single spaces using `re.sub(r\"\\s+\", \" \", s)`."
      ),
      mcq = PythonLessonMcq(
        question = "Which `re` function finds ALL matching substrings in a string and returns them as a list?",
        options = listOf("re.match()", "re.search()", "re.findall()", "re.split()"),
        correctIndex = 2,
        explanation = "`re.findall(pattern, text)` scans the whole string and returns a list of every match."
      )
    ),
    PythonLesson(
      id = "py_a_20",
      number = 20,
      level = PythonLevel.ADVANCED,
      topicName = "Multithreading",
      introduction = "When a program downloads 10 files or waits on 5 slow network sockets one-by-one, it wastes most of its time sitting idle.",
      definition = "Multithreading runs multiple lightweight execution threads concurrently inside a single process via Python's `threading` (or `concurrent.futures.ThreadPoolExecutor`), ideal for I/O-bound tasks.",
      detailedExplanation = "Threads inside a process share the same memory space. Always use `t.join()` to wait for worker threads to finish, and protect shared mutable counters using `threading.Lock()`. Crucial Python insight: standard CPython has the **GIL (Global Interpreter Lock)**—only one thread runs Python bytecode at a time, so threads excel at **I/O-bound** work (network/APIs/files), while **CPU-bound** heavy math uses `multiprocessing`!",
      importantPoints = listOf(
        "`threading.Thread(target=fn, args=(...,))` + `.start()` + `.join()`.",
        "`ThreadPoolExecutor(max_workers=4)` simplifies worker pools cleanly.",
        "Use `with lock:` to prevent race conditions when mutating shared state.",
        "Best for I/O-bound concurrency (API calls, file downloads), not heavy CPU crunching (due to GIL)."
      ),
      syntax = """import threading
t = threading.Thread(target=worker, args=("job1",))
t.start()
t.join()""",
      exampleSummary = "Run concurrent I/O workers safely with `ThreadPoolExecutor` and a `threading.Lock`.",
      workingProgram = """import threading
import time
from concurrent.futures import ThreadPoolExecutor

lock = threading.Lock()
completed = []

def fetch_task(task_id):
    time.sleep(0.05)  # Simulate brief I/O wait
    with lock:
        completed.append(f"Task-{task_id}")
    return task_id * 10

with ThreadPoolExecutor(max_workers=3) as pool:
    results = list(pool.map(fetch_task, [1, 2, 3]))

print("Ordered results:", results)
print("Completed count:", len(completed))""",
      expectedOutput = """Ordered results: [10, 20, 30]
Completed count: 3""",
      lineByLineExplanation = listOf(
        PythonLineExplanation("ThreadPoolExecutor(max_workers=3)", "Manages a pool of 3 reusable worker threads and joins them cleanly on exit."),
        PythonLineExplanation("with lock:", "Synchronizes writes to shared `completed` list.")
      ),
      realWorldApplications = listOf(
        "Fetching multiple REST API endpoints or web pages concurrently",
        "Keeping background heartbeats running without blocking main thread"
      ),
      commonErrors = listOf(
        "Forgetting `.join()` so the main script finishes before background threads complete.",
        "Passing `target=worker()` (calls immediately!) instead of `target=worker` (passes function reference)."
      ),
      practiceQuestions = listOf(
        "Spawn 2 `threading.Thread` objects printing messages, call `.start()` on both, then `.join()` both.",
        "Explain why `ThreadPoolExecutor` speeds up 20 network requests yet barely speeds up pure prime factoring."
      ),
      mcq = PythonLessonMcq(
        question = "In standard CPython, for which type of workload is `threading` most effective due to the GIL?",
        options = listOf("Heavy matrix multiplication", "I/O-bound tasks like network requests and disk waits", "GPU shader rendering", "Pure integer loop crunching"),
        correctIndex = 1,
        explanation = "Threads release the GIL during I/O waits, making `threading` ideal for network/API/disk I/O concurrency."
      )
    )
  )
}
