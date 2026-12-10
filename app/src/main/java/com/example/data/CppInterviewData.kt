package com.example.data

import com.example.model.CppInterviewQuestion

object CppInterviewData {

  val categories: List<String> = listOf(
    "All",
    "Fundamentals",
    "Data Types",
    "Variables",
    "Functions",
    "Pointers",
    "Arrays",
    "Strings",
    "OOP Concepts",
    "Inheritance",
    "Polymorphism",
    "Constructors",
    "Destructors",
    "STL",
    "Exception Handling",
    "Memory Management"
  )

  private val part2Questions: List<CppInterviewQuestion> = listOf(
    // ---- OOP Concepts (51..52) ----
    CppInterviewQuestion(
      id = "cpp_iq_51", number = 51, category = "OOP Concepts",
      question = "What is friend class / friend function and does it violate encapsulation?",
      answer = "A friend grants controlled access to private members to trusted external functions/classes (like operator<<) when tight collaboration is needed without polluting public APIs."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_52", number = 52, category = "OOP Concepts",
      question = "What is composition vs inheritance?",
      answer = "Composition models 'has-a' relationships by embedding member objects; inheritance models 'is-a'. Prefer composition over inheritance when behavior only needs delegation."
    ),

    // ---- 9. Inheritance (53..59) ----
    CppInterviewQuestion(
      id = "cpp_iq_53", number = 53, category = "Inheritance",
      question = "Name the 5 types of Inheritance supported in C++.",
      answer = "Single, Multilevel, Multiple, Hierarchical, and Hybrid inheritance."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_54", number = 54, category = "Inheritance",
      question = "How do public, protected, and private inheritance modes work?",
      answer = "public keeps public->public and protected->protected; protected turns public->protected; private makes all inherited members private to external callers."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_55", number = 55, category = "Inheritance",
      question = "What is the Diamond Problem and how does C++ resolve it?",
      answer = "When two parent classes both inherit from the same grandparent, the derived child gets duplicate grandparent copies unless virtual inheritance (`virtual public Base`) is used.",
      codeExample = "class A { public: int x = 1; };\nclass B : virtual public A {};\nclass C : virtual public A {};\nclass D : public B, public C {};"
    ),
    CppInterviewQuestion(
      id = "cpp_iq_56", number = 56, category = "Inheritance",
      question = "What is Object Slicing in C++?",
      answer = "Assigning a Derived object by value to a Base variable strips off the derived class's extra fields and vtable override. Pass polymorphic objects by pointer or reference instead."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_57", number = 57, category = "Inheritance",
      question = "In what order are constructors and destructors called in inheritance?",
      answer = "Constructors execute top-down (Base before Derived); destructors execute in reverse bottom-up order (Derived before Base)."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_58", number = 58, category = "Inheritance",
      question = "What does the `final` specifier do in C++11?",
      answer = "Applied to a class (`class Sealed final`), it prevents further inheritance; applied to a virtual method, it prevents derived classes from overriding it."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_59", number = 59, category = "Inheritance",
      question = "Can constructors, destructors, or private members be inherited?",
      answer = "Private members exist in memory inside derived objects but aren't directly accessible. Destructors aren't inherited; C++11 allows inheriting constructors via `using Base::Base;`."
    ),

    // ---- 10. Polymorphism (60..66) ----
    CppInterviewQuestion(
      id = "cpp_iq_60", number = 60, category = "Polymorphism",
      question = "Difference between Compile-Time and Runtime Polymorphism?",
      answer = "Compile-time (static) uses function/operator overloading and templates resolved at compilation. Runtime (dynamic) uses inheritance + virtual functions resolved via vptr/vtable."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_61", number = 61, category = "Polymorphism",
      question = "How do vtable and vptr enable virtual dispatch internally?",
      answer = "Each polymorphic class has a hidden table of virtual function pointers (vtable), and each object stores a hidden pointer (vptr) pointing to its actual runtime class's vtable."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_62", number = 62, category = "Polymorphism",
      question = "What is a pure virtual function and an Abstract Class?",
      answer = "A virtual function assigned `= 0` (`virtual double area() const = 0;`) has no required base definition and makes the class abstract (cannot be instantiated directly)."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_63", number = 63, category = "Polymorphism",
      question = "Why use the `override` keyword?",
      answer = "`override` instructs the compiler to verify a method actually overrides a matching base virtual function, catching subtle const/parameter typos at compile time."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_64", number = 64, category = "Polymorphism",
      question = "What is Operator Overloading and which operators cannot be overloaded?",
      answer = "Operator overloading defines custom meaning for operators like +, ==, << on classes. You cannot overload `::`, `.`, `.*`, `?:`, or `sizeof`."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_65", number = 65, category = "Polymorphism",
      question = "What is dynamic_cast vs static_cast in class hierarchies?",
      answer = "dynamic_cast performs a safe runtime RTTI check when downcasting polymorphic types (returning nullptr on failure), whereas static_cast performs an unchecked compile-time cast."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_66", number = 66, category = "Polymorphism",
      question = "What happens if you call a virtual function inside a constructor?",
      answer = "Virtual dispatch resolves to the currently constructing class level—NOT derived overrides—because derived members are not initialized yet."
    ),

    // ---- 11. Constructors (67..73) ----
    CppInterviewQuestion(
      id = "cpp_iq_67", number = 67, category = "Constructors",
      question = "What are the types of constructors in C++?",
      answer = "Default constructor, Parameterized constructor, Copy constructor (`const T&`), and Move constructor (`T&&`)."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_68", number = 68, category = "Constructors",
      question = "Why use Member Initializer Lists (`: x(a), y(b)`)?",
      answer = "Initializer lists construct members directly with their target values rather than default-constructing then assigning inside `{}`—essential for `const`, reference, and non-default base members."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_69", number = 69, category = "Constructors",
      question = "Difference between Shallow Copy and Deep Copy?",
      answer = "Shallow copy copies raw pointer addresses, sharing one heap buffer (causing double-free crashes). Deep copy allocates fresh memory and copies underlying data.",
      codeExample = "class Buf { int *p; public: Buf(const Buf &o) { p = new int(*o.p); } };"
    ),
    CppInterviewQuestion(
      id = "cpp_iq_70", number = 70, category = "Constructors",
      question = "Why does Copy Constructor take a `const T&` parameter instead of `T` by value?",
      answer = "Passing by value would itself invoke the copy constructor to copy the argument, creating infinite recursion."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_71", number = 71, category = "Constructors",
      question = "What does the `explicit` keyword on a constructor prevent?",
      answer = "`explicit` forbids unintended implicit single-argument conversions (like passing `5` where a `Buffer` object is expected)."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_72", number = 72, category = "Constructors",
      question = "What is a delegating constructor in C++11?",
      answer = "A constructor that calls another constructor of the same class in its initializer list (`MyClass() : MyClass(0, \"\") {}`) to eliminate duplicated setup code."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_73", number = 73, category = "Constructors",
      question = "How does `= default` and `= delete` work on constructors?",
      answer = "`= default` requests compiler-generated default behavior; `= delete` forbids copying/moving cleanly at compile time (e.g. `unique_ptr`)."
    ),

    // ---- 12. Destructors (74..79) ----
    CppInterviewQuestion(
      id = "cpp_iq_74", number = 74, category = "Destructors",
      question = "What is a destructor and can it be overloaded or take parameters?",
      answer = "Prefixed with `~ClassName()`, a destructor takes no parameters, returns nothing, and cannot be overloaded—each class has exactly one destructor."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_75", number = 75, category = "Destructors",
      question = "Why MUST polymorphic base classes have virtual destructors?",
      answer = "Deleting a Derived object via Base* only executes ~Derived() if ~Base() is virtual; otherwise only ~Base() runs, leaking derived resources."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_76", number = 76, category = "Destructors",
      question = "Why should destructors NEVER throw uncaught exceptions?",
      answer = "If a destructor throws while stack unwinding from another active exception is already in progress, C++ calls std::terminate() and aborts immediately."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_77", number = 77, category = "Destructors",
      question = "Explain the Rule of Three and Rule of Five.",
      answer = "If a class defines a custom destructor, copy constructor, or copy assignment operator, define all three (Rule of Three), plus move constructor and move assignment (Rule of Five)."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_78", number = 78, category = "Destructors",
      question = "What is the Rule of Zero?",
      answer = "Manage resources using RAII wrappers (`std::string`, `std::vector`, `std::unique_ptr`) so your business classes need no manual destructor or copy/move boilerplate."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_79", number = 79, category = "Destructors",
      question = "Can a destructor be pure virtual?",
      answer = "Yes (`virtual ~Base() = 0;`) to make a class abstract, though you must still provide a body (`Base::~Base() {}`) because derived destructors invoke it."
    ),

    // ---- 13. STL (80..87) ----
    CppInterviewQuestion(
      id = "cpp_iq_80", number = 80, category = "STL",
      question = "What are the core components of the C++ Standard Template Library (STL)?",
      answer = "Containers (vector, map, set, deque, queue), Algorithms (sort, binary_search, accumulate), Iterators (begin/end bridges), and Functors/Lambdas."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_81", number = 81, category = "STL",
      question = "Compare std::vector vs std::list vs std::deque.",
      answer = "vector uses contiguous memory (fast O(1) random access and cache locality). deque adds O(1) push/pop at both ends. list is a doubly linked list with O(1) middle splice/erase once positioned."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_82", number = 82, category = "STL",
      question = "Compare std::map vs std::unordered_map.",
      answer = "std::map uses a balanced Red-Black BST preserving sorted key order with O(log N) lookup. unordered_map uses hashing for O(1) average lookup with arbitrary order."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_83", number = 83, category = "STL",
      question = "What is vector::reserve() vs vector::resize()?",
      answer = "reserve(n) preallocates heap capacity without changing size() or constructing elements. resize(n) changes actual size() and constructs/destroys items."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_84", number = 84, category = "STL",
      question = "What is push_back() vs emplace_back()?",
      answer = "emplace_back() constructs the element directly in-place inside the container buffer from constructor arguments, avoiding temporary object creation/moves."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_85", number = 85, category = "STL",
      question = "What causes iterator invalidation in std::vector?",
      answer = "Appending when size() reaches capacity() reallocates the internal buffer to a new memory address, invalidating all existing pointers and iterators to elements."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_86", number = 86, category = "STL",
      question = "What is std::priority_queue in C++?",
      answer = "An STL container adapter over vector implementing a max-heap by default (largest on top in O(1), push/pop in O(log N)). Use greater<int> for a min-heap."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_87", number = 87, category = "STL",
      question = "What is the Erase-Remove Idiom?",
      answer = "`std::remove` shifts kept elements forward and returns a new logical end iterator; pairing it with `v.erase(...)` physically shrinks the vector."
    ),

    // ---- 14. Exception Handling (88..93) ----
    CppInterviewQuestion(
      id = "cpp_iq_88", number = 88, category = "Exception Handling",
      question = "How do try, throw, and catch work in C++?",
      answer = "`try` wraps risky code, `throw` raises an exception object, and matching `catch` handlers unwind the call stack automatically destroying local RAII objects.",
      codeExample = "#include <iostream>\n#include <stdexcept>\nint main() {\n    try { throw std::runtime_error(\"Boom\"); }\n    catch (const std::exception &e) { std::cout << e.what(); }\n    return 0;\n}"
    ),
    CppInterviewQuestion(
      id = "cpp_iq_89", number = 89, category = "Exception Handling",
      question = "What is stack unwinding during an exception?",
      answer = "When an exception is thrown, C++ exits intermediate scopes in reverse call order until a matching catch block is found, executing destructors of every local object along the way."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_90", number = 90, category = "Exception Handling",
      question = "What does the `noexcept` specifier indicate?",
      answer = "Declaring `void func() noexcept` promises the function will never emit exceptions, enabling faster move optimizations (especially during vector reallocation)."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_91", number = 91, category = "Exception Handling",
      question = "Why should catch blocks be ordered from derived exceptions to base `std::exception`?",
      answer = "Catch clauses are matched top-to-bottom; putting `catch(...)` or `std::exception` first would shadow specific subclasses like `std::out_of_range`."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_92", number = 92, category = "Exception Handling",
      question = "Explain Basic vs Strong Exception Safety guarantees.",
      answer = "Basic guarantee ensures invariants hold and no resources leak on throw. Strong guarantee (commit-or-rollback) restores state completely unchanged if an error occurs."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_93", number = 93, category = "Exception Handling",
      question = "How do `throw;` vs `throw e;` differ when rethrowing inside catch?",
      answer = "`throw;` preserves and rethrows the original polymorphic exception object; `throw e;` copies and potentially slices it."
    ),

    // ---- 15. Memory Management (94..100) ----
    CppInterviewQuestion(
      id = "cpp_iq_94", number = 94, category = "Memory Management",
      question = "Describe Stack vs Heap vs Static/Global memory segments.",
      answer = "Stack stores local variables and call frames fast and automatically (LIFO). Heap supports dynamic runtime-sized lifetimes via new/smart pointers. Static holds globals and static vars."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_95", number = 95, category = "Memory Management",
      question = "Compare `new`/`delete` vs C's `malloc`/`free`.",
      answer = "`new`/`delete` are type-safe operators that invoke constructors and destructors automatically; `malloc`/`free` only allocate raw uninitialized bytes."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_96", number = 96, category = "Memory Management",
      question = "What is RAII (Resource Acquisition Is Initialization)?",
      answer = "C++'s signature safety pattern: acquire resources (memory, files, mutexes) inside a constructor and release them deterministically in the destructor.",
      codeExample = "#include <memory>\n#include <iostream>\nint main() {\n    auto p = std::make_unique<int>(99);\n    std::cout << *p;\n    return 0; // freed automatically\n}"
    ),
    CppInterviewQuestion(
      id = "cpp_iq_97", number = 97, category = "Memory Management",
      question = "Compare `unique_ptr`, `shared_ptr`, and `weak_ptr`.",
      answer = "unique_ptr enforces single exclusive owner with zero overhead. shared_ptr uses reference counting for shared ownership. weak_ptr observes a shared_ptr without bumping ref-count, breaking cyclic leaks."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_98", number = 98, category = "Memory Management",
      question = "Why prefer `std::make_unique` and `std::make_shared` over raw `new`?",
      answer = "They prevent exception-induced leaks in compound expressions, hide raw `new`, and `make_shared` allocates object + control block in a single heap call."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_99", number = 99, category = "Memory Management",
      question = "What is a memory leak vs double free corruption?",
      answer = "A memory leak loses all pointers to heap memory before freeing it. Double free releases the same heap address twice, corrupting allocator metadata."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_100", number = 100, category = "Memory Management",
      question = "What are Move Semantics and `std::move`?",
      answer = "Move semantics transfer ownership of internal heap buffers from temporary rvalues to destination objects in O(1) pointer swaps instead of expensive deep copies."
    )
  )

  val questions: List<CppInterviewQuestion> = CppInterviewPart1Data.questions + part2Questions
}
