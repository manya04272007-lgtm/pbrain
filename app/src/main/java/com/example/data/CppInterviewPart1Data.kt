package com.example.data

import com.example.model.CppInterviewQuestion

object CppInterviewPart1Data {

  val questions: List<CppInterviewQuestion> = listOf(
    // ---- 1. Fundamentals (1..7) ----
    CppInterviewQuestion(
      id = "cpp_iq_01", number = 1, category = "Fundamentals",
      question = "What is C++ and how does it differ from C?",
      answer = "C++ is a statically typed, compiled, multi-paradigm language created by Bjarne Stroustrup starting in 1979. While C focuses on procedural programming, C++ adds classes, OOP, templates, namespaces, exceptions, RAII, and the STL.",
      codeExample = "#include <iostream>\nusing namespace std;\nint main() {\n    cout << \"Multi-paradigm C++\" << endl;\n    return 0;\n}"
    ),
    CppInterviewQuestion(
      id = "cpp_iq_02", number = 2, category = "Fundamentals",
      question = "What are namespaces in C++ and why do we use them?",
      answer = "Namespaces prevent naming collisions in large projects by grouping identifiers under distinct scopes such as std:: or app::.",
      codeExample = "#include <iostream>\nnamespace Math { int add(int a, int b) { return a + b; } }\nint main() {\n    std::cout << Math::add(3, 4);\n    return 0;\n}"
    ),
    CppInterviewQuestion(
      id = "cpp_iq_03", number = 3, category = "Fundamentals",
      question = "What is the role of the C++ compiler vs linker?",
      answer = "The compiler translates each .cpp translation unit into object code (.o), while the linker combines object files and libraries into a final executable and resolves external symbols."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_04", number = 4, category = "Fundamentals",
      question = "What is the difference between #include <header> and #include \"header\"?",
      answer = "Angle brackets <> search standard system include directories first, while quotes \"\" search the current project directory first before falling back to system directories."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_05", number = 5, category = "Fundamentals",
      question = "What is std::endl vs '\\n'?",
      answer = "Both insert a newline, but std::endl also flushes the output buffer, which slows down tight I/O loops. Prefer '\\n' in competitive programming and high-throughput logging."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_06", number = 6, category = "Fundamentals",
      question = "What are header guards (#ifndef / #pragma once)?",
      answer = "Header guards ensure a header file's definitions are included at most once per translation unit, avoiding redefinition compilation errors."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_07", number = 7, category = "Fundamentals",
      question = "What is Undefined Behavior (UB) in C++?",
      answer = "Operations like reading uninitialized variables, signed integer overflow, out-of-bounds array indexing, or dereferencing nullptr have no standard-mandated result and may crash or silently misbehave."
    ),

    // ---- 2. Data Types (8..13) ----
    CppInterviewQuestion(
      id = "cpp_iq_08", number = 8, category = "Data Types",
      question = "Explain primitive, derived, and user-defined data types in C++.",
      answer = "Primitive types include int, char, bool, float, double, void. Derived types include arrays, pointers, references, functions. User-defined types include struct, class, union, enum, and using/typedef aliases."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_09", number = 9, category = "Data Types",
      question = "What is the difference between float and double?",
      answer = "float is single-precision IEEE-754 (4 bytes, ~7 decimal digits); double is double-precision (8 bytes, ~15 decimal digits) and is the default for decimal literals."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_10", number = 10, category = "Data Types",
      question = "How does static_cast differ from C-style casting?",
      answer = "static_cast<T>(expr) is checked at compile time and explicitly searchable in code, whereas C-style (T)expr silently falls back to unsafe reinterpret casts.",
      codeExample = "#include <iostream>\nint main() {\n    int a = 5, b = 2;\n    std::cout << static_cast<double>(a) / b;\n    return 0;\n}"
    ),
    CppInterviewQuestion(
      id = "cpp_iq_11", number = 11, category = "Data Types",
      question = "What is fixed-width integer types like int32_t and int64_t?",
      answer = "Defined in <cstdint>, fixed-width types guarantee exact bit widths across all CPU architectures, critical for binary protocols and cryptography."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_12", number = 12, category = "Data Types",
      question = "Why is enum class preferred over plain enum?",
      answer = "enum class is strongly scoped (Color::Red instead of Red) and does not implicitly convert to int, eliminating name clashes and type bugs."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_13", number = 13, category = "Data Types",
      question = "What does the sizeof operator return and when is it evaluated?",
      answer = "sizeof returns size in bytes (type size_t) and is evaluated completely at compile time for standard types."
    ),

    // ---- 3. Variables (14..19) ----
    CppInterviewQuestion(
      id = "cpp_iq_14", number = 14, category = "Variables",
      question = "Difference between variable declaration and definition?",
      answer = "Declaration introduces a name and type to the compiler (e.g. extern int x;). Definition allocates actual storage memory for the variable (int x = 10;)."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_15", number = 15, category = "Variables",
      question = "What is the difference between const and constexpr?",
      answer = "const means 'will not be modified through this name' (can be initialized at runtime). constexpr requires evaluation at compile time."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_16", number = 16, category = "Variables",
      question = "How does a local static variable behave inside a function?",
      answer = "A local static variable is initialized only once on first entry and preserves its value across subsequent calls until program exit.",
      codeExample = "#include <iostream>\nint nextId() { static int id = 0; return ++id; }\nint main() { std::cout << nextId() << \" \" << nextId(); return 0; }"
    ),
    CppInterviewQuestion(
      id = "cpp_iq_17", number = 17, category = "Variables",
      question = "What is the auto keyword in C++11 and later?",
      answer = "auto instructs the compiler to deduce the variable's static type automatically from its initializer expression—it does NOT make C++ dynamically typed."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_18", number = 18, category = "Variables",
      question = "What does the volatile qualifier mean?",
      answer = "volatile warns the compiler that a variable may change externally (e.g., hardware registers), preventing aggressive read caching optimizations."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_19", number = 19, category = "Variables",
      question = "What is variable shadowing and how do you avoid bugs?",
      answer = "Shadowing occurs when an inner scope redeclares a variable with the same name as an outer scope. Use clear naming or ::globalVar / this->field to disambiguate."
    ),

    // ---- 4. Functions (20..26) ----
    CppInterviewQuestion(
      id = "cpp_iq_20", number = 20, category = "Functions",
      question = "Compare Call by Value, Call by Pointer, and Call by Reference.",
      answer = "Call by value copies data (safe for small primitives). Call by pointer passes an address (nullable). Call by reference creates an alias with clean syntax and zero copy overhead.",
      codeExample = "#include <iostream>\nvoid bump(int &v) { v += 10; }\nint main() { int x = 5; bump(x); std::cout << x; return 0; }"
    ),
    CppInterviewQuestion(
      id = "cpp_iq_21", number = 21, category = "Functions",
      question = "What is pass by const reference (const T&) and why use it?",
      answer = "const T& avoids copying large objects like vectors or strings while guaranteeing the function cannot accidentally mutate the caller's object."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_22", number = 22, category = "Functions",
      question = "How does C++ implement Function Overloading under the hood?",
      answer = "C++ uses Name Mangling (decorating function names with parameter types in object code) so the linker treats print(int) and print(string) as unique symbols."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_23", number = 23, category = "Functions",
      question = "What is an inline function and its limitations?",
      answer = "inline hints the compiler to substitute the function body at the call site to avoid stack frame overhead; modern inline also allows identical definitions across translation units."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_24", number = 24, category = "Functions",
      question = "What are default arguments and what rule governs their order?",
      answer = "Default arguments supply fallback values when omitted by callers. All defaulted parameters must be contiguous on the trailing right side of the parameter list."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_25", number = 25, category = "Functions",
      question = "Explain recursion vs iteration trade-offs in C++.",
      answer = "Recursion expresses tree/divide-and-conquer logic cleanly at the cost of call stack frames. Iteration avoids stack overflow and usually runs faster with O(1) control state."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_26", number = 26, category = "Functions",
      question = "What is a lambda expression in C++?",
      answer = "An anonymous inline function object written `[capture](params) { body }`, heavily used with STL algorithms like sort and count_if.",
      codeExample = "#include <iostream>\nint main() { auto sq = [](int x) { return x * x; }; std::cout << sq(6); return 0; }"
    ),

    // ---- 5. Pointers (27..33) ----
    CppInterviewQuestion(
      id = "cpp_iq_27", number = 27, category = "Pointers",
      question = "What is a pointer and how do & and * work?",
      answer = "A pointer stores the memory address of another object. Unary & yields an object's address; unary * dereferences a pointer to access the target value.",
      codeExample = "#include <iostream>\nint main() { int x = 42; int *p = &x; std::cout << *p; return 0; }"
    ),
    CppInterviewQuestion(
      id = "cpp_iq_28", number = 28, category = "Pointers",
      question = "What is a dangling pointer vs a wild pointer?",
      answer = "A wild pointer is uninitialized and points to garbage. A dangling pointer still holds an address after the target memory was freed or went out of scope."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_29", number = 29, category = "Pointers",
      question = "Why prefer nullptr over NULL or 0?",
      answer = "NULL is often a macro for 0 (int), causing overload ambiguity with func(int) vs func(char*). nullptr has dedicated type std::nullptr_t that converts only to pointers."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_30", number = 30, category = "Pointers",
      question = "Difference between const int* p and int* const p?",
      answer = "const int* p points to constant data (pointer can move, value cannot change). int* const p is a fixed constant pointer (address cannot move, value can change)."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_31", number = 31, category = "Pointers",
      question = "What is pointer arithmetic?",
      answer = "Adding 1 to `T* ptr` advances the address by `sizeof(T)` bytes, allowing direct traversal of contiguous array elements."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_32", number = 32, category = "Pointers",
      question = "What is a void* pointer?",
      answer = "A generic untyped pointer that can hold any object address, but cannot be dereferenced directly without first casting back to a concrete pointer type."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_33", number = 33, category = "Pointers",
      question = "What is a function pointer and where is it used?",
      answer = "A function pointer stores the address of executable code (`int (*fp)(int, int)`), used for callbacks, jump tables, and C-style comparators."
    ),

    // ---- 6. Arrays (34..39) ----
    CppInterviewQuestion(
      id = "cpp_iq_34", number = 34, category = "Arrays",
      question = "Why is array indexing 0-based and O(1)?",
      answer = "Elements are stored contiguously; `arr[i]` simply computes baseAddress + i * sizeof(T) in constant O(1) time."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_35", number = 35, category = "Arrays",
      question = "What is array decay in C++?",
      answer = "When passed to a function as `int arr[]`, a C-style array decays into `int*` and loses its length information unless passed separately or wrapped in `std::array`/`std::span`."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_36", number = 36, category = "Arrays",
      question = "Compare C-style array, std::array, and std::vector.",
      answer = "Raw arrays decay and have no bounds metadata. std::array<T,N> is zero-overhead stack fixed-size with .size()/.at(). std::vector<T> dynamically resizes on the heap."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_37", number = 37, category = "Arrays",
      question = "What happens when accessing arr[n] out of bounds?",
      answer = "Raw `arr[n]` performs no bounds check (Undefined Behavior). `vector::at(n)` validates indices and throws `std::out_of_range`."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_38", number = 38, category = "Arrays",
      question = "How are 2D arrays stored in memory and why does traversal order matter?",
      answer = "C++ uses row-major layout. Iterating rows outer and columns inner achieves sequential cache-friendly memory hits and much higher speed."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_39", number = 39, category = "Arrays",
      question = "How does binary search work and what is its complexity?",
      answer = "Binary search halves a sorted array on each comparison, achieving O(log N) time and O(1) iterative space."
    ),

    // ---- 7. Strings (40..45) ----
    CppInterviewQuestion(
      id = "cpp_iq_40", number = 40, category = "Strings",
      question = "Difference between C-style char[] strings and std::string?",
      answer = "char[] requires a null terminator '\\0' and fixed capacity with manual strcpy/strlen. std::string manages heap capacity dynamically, tracks length in O(1), and supports safe concatenation."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_41", number = 41, category = "Strings",
      question = "Why does mixing `cin >>` and `getline(cin, s)` fail without cin.ignore()?",
      answer = "`cin >>` leaves the trailing newline '\\n' in the input buffer, causing an immediate `getline()` to read an empty line unless `cin.ignore()` discards it."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_42", number = 42, category = "Strings",
      question = "What is Small String Optimization (SSO)?",
      answer = "Modern `std::string` implementations store short strings (~15 chars) inline inside the object itself without allocating heap memory."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_43", number = 43, category = "Strings",
      question = "What is std::string_view (C++17)?",
      answer = "A non-owning, read-only reference `(pointer + length)` to an existing string buffer, avoiding unnecessary string copies in function parameters.",
      codeExample = "#include <iostream>\n#include <string_view>\nvoid greet(std::string_view sv) { std::cout << sv; }\nint main() { greet(\"Fast view!\"); return 0; }"
    ),
    CppInterviewQuestion(
      id = "cpp_iq_44", number = 44, category = "Strings",
      question = "How do you parse tokens from a string efficiently in C++?",
      answer = "Wrap the string in `std::stringstream ss(text)` and extract whitespace- or delimiter-separated tokens via `ss >> token` or `getline(ss, token, ',')`."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_45", number = 45, category = "Strings",
      question = "Are std::string objects mutable or immutable in C++?",
      answer = "Unlike Java or Python strings, C++ `std::string` is mutable—you can modify `s[i] = 'X'`, append, or reverse characters in-place."
    ),

    // ---- 8. OOP Concepts (46..50; 51..52 in Part 2) ----
    CppInterviewQuestion(
      id = "cpp_iq_46", number = 46, category = "OOP Concepts",
      question = "What are the four pillars of Object-Oriented Programming in C++?",
      answer = "Encapsulation (bundling data + methods with access control), Abstraction (hiding internal complexity), Inheritance (code reuse via hierarchies), and Polymorphism (unified interface, varied behavior)."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_47", number = 47, category = "OOP Concepts",
      question = "How is Encapsulation implemented in C++?",
      answer = "By marking internal fields `private` and exposing controlled `public` getters, setters, and invariant-enforcing methods."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_48", number = 48, category = "OOP Concepts",
      question = "Explain `this` pointer in C++ classes.",
      answer = "`this` is an implicit hidden pointer passed to every non-static member function holding the address of the calling object."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_49", number = 49, category = "OOP Concepts",
      question = "What is a const member function (`void show() const`)?",
      answer = "A const member function guarantees it will not modify any non-mutable member variables of the object and can be called on `const` references."
    ),
    CppInterviewQuestion(
      id = "cpp_iq_50", number = 50, category = "OOP Concepts",
      question = "Difference between Class and Struct in C++?",
      answer = "Technically identical except `class` defaults members and inheritance to `private`, while `struct` defaults both to `public`. Idiomatically use struct for passive data aggregates and class for invariant-guarded objects."
    )
  )
}
