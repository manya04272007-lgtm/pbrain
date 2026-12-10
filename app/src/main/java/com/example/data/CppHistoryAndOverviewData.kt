package com.example.data

import com.example.model.CppHistoryInfo
import com.example.model.CppStandardVersion

object CppHistoryAndOverviewData {

  val info = CppHistoryInfo(
    whatIsCpp = "C++ is a fast, general-purpose, compiled programming language that supports both low-level memory control (like C) and high-level Object-Oriented, Generic, and Functional programming. Developers use C++ whenever performance, predictable memory usage, and close hardware interaction matter.",
    creatorOverview = "C++ was created by Danish computer scientist Bjarne Stroustrup at Bell Laboratories in Murray Hill, New Jersey (USA). He wanted the speed and system-level power of C combined with strong abstraction and classes inspired by Simula.",
    milestones = listOf(
      "1979 — C with Classes Begins" to "Bjarne Stroustrup started working on 'C with Classes' at Bell Labs to add classes, strong type checking, and inlining to the C language.",
      "1983 — Renamed to C++" to "The language gained virtual functions, operator overloading, references, and constants, and was officially named C++ (from C's increment operator ++).",
      "1985 — First Commercial Release" to "The first commercial C++ compiler (Cfront 1.0) and the book 'The C++ Programming Language' were published in October 1985.",
      "1989 — C++ 2.0" to "Added multiple inheritance, abstract classes, static member functions, and const member functions.",
      "1998 — ISO Standard C++98" to "C++ became an international ISO standard (ISO/IEC 14882:1998), introducing the Standard Template Library (STL) with vectors, maps, and algorithms.",
      "2011 — Modern C++ Revolution (C++11)" to "Introduced auto, lambda expressions, smart pointers (unique_ptr, shared_ptr), move semantics, range-based for loops, and standard multithreading.",
      "2020–2026 — Contemporary C++" to "C++20 added Concepts, Ranges, Coroutines, and Modules; C++23 added std::print and std::expected; C++26 advances contracts, reflection, and safety."
    ),
    cVsCppRelationship = listOf(
      "C++ evolved directly from C: almost every valid C feature (variables, pointers, structs, loops, headers) works inside C++ with stronger type safety.",
      "C is primarily a procedural language focused on functions and structs; C++ is multi-paradigm supporting procedural, Object-Oriented (OOP), generic (templates), and functional programming.",
      "C uses printf()/scanf() and malloc()/free(); C++ adds type-safe cout/cin streams, new/delete, constructors/destructors, RAII, namespaces, references, and exceptions.",
      "C++ provides the Standard Template Library (STL) with ready-to-use vector, map, set, stack, queue, sort, and smart pointers, whereas C relies on manual data structures."
    ),
    features = listOf(
      "Object-Oriented Programming (OOP)" to "Organizes complex programs cleanly using Classes, Objects, Encapsulation, Abstraction, Inheritance, and Polymorphism.",
      "High Performance & Compiled" to "Compiles directly to native machine code without a heavy runtime interpreter, making it ideal for real-time software.",
      "Mid-Level Language" to "Combines high-level abstractions (STL, templates) with low-level hardware control (pointers, bitwise operations).",
      "Rich Standard Library (STL)" to "Provides fast, battle-tested containers (vector, map, set), iterators, and generic algorithms.",
      "Memory Management Control" to "Supports manual dynamic allocation (new/delete) as well as automatic RAII and smart pointers.",
      "Portability & Cross-Platform" to "Standard C++ code compiles across Linux, Windows, macOS, Android NDK, embedded chips, and cloud servers."
    ),
    advantages = listOf(
      "Blazing execution speed and low latency for games, browsers, databases, and trading engines.",
      "Strong static type checking catches many bugs at compile time.",
      "Scales cleanly from tiny embedded microcontrollers to multi-million-line enterprise systems.",
      "Zero-overhead abstractions: you do not pay a runtime cost for features you do not use.",
      "Massive ecosystem of compilers (GCC, Clang, MSVC) and libraries."
    ),
    disadvantages = listOf(
      "Steeper learning curve than Python due to pointers, manual memory concepts, and templates.",
      "Manual memory errors (dangling pointers, leaks) can occur if smart pointers and RAII are ignored.",
      "Longer compilation times on very large template-heavy codebases.",
      "No built-in automatic garbage collector like Java or C#."
    ),
    applications = listOf(
      "Game Engines & Graphics" to "Unreal Engine, Unity core runtime, AAA 3D games, and OpenGL/Vulkan engines.",
      "Operating Systems & Browsers" to "Components of Windows, Linux subsystems, macOS drivers, Chrome (V8/Blink), and Firefox.",
      "Databases & Cloud Infrastructure" to "MySQL, PostgreSQL engines, MongoDB, RocksDB, and distributed cloud storage.",
      "AI & High-Performance Computing" to "TensorFlow and PyTorch C++ backends, CUDA kernels, robotics, and self-driving stacks.",
      "Embedded & IoT Systems" to "Automotive ECUs, medical devices, aerospace flight software, and firmware."
    ),
    installationSteps = listOf(
      "1. Pbrain Cloud Compiler (Zero Setup)" to "Tap the 'C++ Compiler' tab right here in Pbrain to write, edit, test custom cin inputs, and run real GCC 14.1.0 C++ programs immediately.",
      "2. Windows Setup (MinGW-w64 / MSYS2)" to "Install MSYS2 from msys2.org, run 'pacman -S mingw-w64-ucrt-x86_64-gcc', add C:\\msys64\\ucrt64\\bin to PATH, and verify with 'g++ --version'.",
      "3. Linux (Ubuntu/Debian)" to "Open Terminal and run 'sudo apt update && sudo apt install build-essential g++'. Compile any file with 'g++ -std=c++20 main.cpp -o app && ./app'.",
      "4. macOS Setup (Clang)" to "Run 'xcode-select --install' in Terminal to install Apple Clang and standard headers, then compile with 'clang++ -std=c++20 main.cpp -o app'.",
      "5. IDE / Editor Choice" to "Use VS Code (with C/C++ extension), CLion, or Code::Blocks alongside g++ or clang++ for local debugging and projects."
    ),
    standards = listOf(
      CppStandardVersion(
        year = "1998",
        standardName = "C++98",
        summary = "First international ISO standard for C++ that unified compilers and standardized the STL.",
        keyAdditions = listOf("Standard Template Library (vector, list, map, algorithms)", "Namespaces and bool type", "Templates and exception handling")
      ),
      CppStandardVersion(
        year = "2003",
        standardName = "C++03",
        summary = "Bug-fix maintenance release refining C++98 consistency without major new syntax.",
        keyAdditions = listOf("Value initialization clarifications", "Guaranteed contiguous memory for std::vector", "Defect resolutions across library headers")
      ),
      CppStandardVersion(
        year = "2011",
        standardName = "C++11",
        summary = "Landmark 'Modern C++' release that modernized memory safety, concurrency, and syntax.",
        keyAdditions = listOf("auto type inference and range-based for loops", "Lambda expressions and nullptr", "Smart pointers (unique_ptr, shared_ptr) and move semantics", "Standard thread library and unordered_map")
      ),
      CppStandardVersion(
        year = "2014",
        standardName = "C++14",
        summary = "Smooth refinement of C++11 making generic code and lambdas cleaner.",
        keyAdditions = listOf("Generic lambdas (auto parameters)", "Function return type deduction", "std::make_unique and binary literals (0b1010)")
      ),
      CppStandardVersion(
        year = "2017",
        standardName = "C++17",
        summary = "Added practical vocabulary types, filesystem APIs, and cleaner control flow.",
        keyAdditions = listOf("std::filesystem, std::optional, std::variant, std::string_view", "Structured bindings: auto [a, b] = pair", "if constexpr and inline variables")
      ),
      CppStandardVersion(
        year = "2020",
        standardName = "C++20",
        summary = "Major architectural leap introducing compile-time constraints, ranges, and modules.",
        keyAdditions = listOf("Concepts and Ranges library", "Coroutines (co_await, co_yield)", "Modules and three-way comparison (<=>)", "std::format and std::span")
      ),
      CppStandardVersion(
        year = "2023",
        standardName = "C++23",
        summary = "Improved developer ergonomics, modern printing, and functional error handling.",
        keyAdditions = listOf("std::print and std::println", "std::expected<T, E> for clean error returns", "Multidimensional subscript operator and std::flat_map")
      ),
      CppStandardVersion(
        year = "2026",
        standardName = "C++26",
        summary = "Upcoming ISO standard focusing on safety contracts, compile-time reflection, and concurrency.",
        keyAdditions = listOf("Static reflection and compile-time code inspection", "Contracts for preconditions and postconditions", "Standard sender/receiver async execution and bounds safety")
      )
    )
  )
}
