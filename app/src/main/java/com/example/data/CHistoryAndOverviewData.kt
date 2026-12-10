package com.example.data

import com.example.model.CComparisonRow
import com.example.model.CHistoryInfo
import com.example.model.CHistoryTopic
import com.example.model.CStandardVersion

object CHistoryAndOverviewData {

  val info = CHistoryInfo(
    introTopics = listOf(
      CHistoryTopic(
        id = "c_intro_01",
        number = 1,
        title = "What is C Programming?",
        summary = "C is a powerful, general-purpose, procedural programming language created to write system software like operating systems and compilers. It gives programmers direct control over computer memory and hardware while remaining easy to move across different computers.",
        keyPoints = listOf(
          "Procedural language organized around functions starting from main().",
          "Compiled directly into native machine code for maximum speed.",
          "Combines low-level memory control (pointers) with high-level readable syntax."
        )
      ),
      CHistoryTopic(
        id = "c_intro_02",
        number = 2,
        title = "History of C Language",
        summary = "Before C, programmers wrote operating systems in slow and machine-specific assembly language. In the late 1960s and early 1970s, researchers needed a portable language that was almost as fast as assembly but much easier to write and maintain.",
        keyPoints = listOf(
          "Evolved from ALGOL 60 -> CPL -> BCPL -> B -> C.",
          "Used to rewrite the UNIX operating system in 1973 so UNIX could run on many computers.",
          "Became the foundation for modern languages like C++, Java, Python (CPython), and Go."
        )
      ),
      CHistoryTopic(
        id = "c_intro_03",
        number = 3,
        title = "Who developed C?",
        summary = "C was designed and developed by Dennis M. Ritchie, with important early collaboration from Ken Thompson and Brian Kernighan. Together, their work at AT&T Bell Labs transformed how operating systems and software tools were built.",
        keyPoints = listOf(
          "Dennis Ritchie invented C and led its design.",
          "Ken Thompson earlier created the B language and co-created UNIX.",
          "Brian Kernighan co-authored 'The C Programming Language' (1978), known as K&R C."
        )
      ),
      CHistoryTopic(
        id = "c_intro_04",
        number = 4,
        title = "Dennis Ritchie",
        summary = "Dennis MacAlistair Ritchie (1941–2011) was an American computer scientist often called the 'Father of C Programming'. Alongside Ken Thompson, he received the 1983 Turing Award and the 1998 US National Medal of Technology for creating C and UNIX.",
        keyPoints = listOf(
          "Studied physics and applied mathematics at Harvard University.",
          "Joined Bell Labs in 1967 and designed C between 1972 and 1973.",
          "His simple, clean design philosophy shaped almost every modern programming language."
        )
      ),
      CHistoryTopic(
        id = "c_intro_05",
        number = 5,
        title = "Development of C at Bell Laboratories",
        summary = "C was born inside AT&T Bell Laboratories in Murray Hill, New Jersey, USA. Bell Labs was a famous research hub where engineers built telecommunications systems, compilers, and the UNIX operating system on PDP-7 and PDP-11 minicomputers.",
        keyPoints = listOf(
          "Engineers at Bell Labs needed a reliable systems language for the DEC PDP-11.",
          "Bell Labs allowed Ritchie and Thompson to experiment freely with UNIX tools.",
          "UNIX + C spread quickly to universities and research labs around the world."
        )
      ),
      CHistoryTopic(
        id = "c_intro_06",
        number = 6,
        title = "Development of C during 1972",
        summary = "During 1972, Dennis Ritchie added data types (like char, int, and arrays), structures, and stronger type checking to Ken Thompson's B language, creating 'New B' which soon became C.",
        keyPoints = listOf(
          "By 1972, the first C compiler worked on the PDP-11 computer.",
          "In 1973, most of the UNIX kernel was rewritten from assembly into C.",
          "1972 is officially celebrated as the birth year of the C language."
        )
      ),
      CHistoryTopic(
        id = "c_intro_07",
        number = 7,
        title = "Relationship between BCPL, B and C",
        summary = "C did not appear from nothing—it was the third step in a clear evolution: Martin Richards created BCPL in 1967, Ken Thompson simplified BCPL into B in 1969, and Dennis Ritchie upgraded typeless B into typed C in 1972.",
        keyPoints = listOf(
          "BCPL (1967) was typeless and treated everything as a single machine word.",
          "B (1969) trimmed BCPL to fit tiny PDP-7 memory, still without data types.",
          "C (1972) introduced byte-addressable char, int, structs, and typed pointers."
        )
      ),
      CHistoryTopic(
        id = "c_intro_08",
        number = 8,
        title = "First C standard",
        summary = "Before an official committee standard existed, the 1978 book 'The C Programming Language' by Brian Kernighan and Dennis Ritchie acted as the informal 'de facto' standard, called K&R C. The first formal legal standard was published later in 1989.",
        keyPoints = listOf(
          "1978: K&R C served as the informal reference for compiler writers.",
          "Different vendors added conflicting extensions in the early 1980s.",
          "ANSI formed committee X3J11 in 1983 to create the first official C standard."
        )
      ),
      CHistoryTopic(
        id = "c_intro_09",
        number = 9,
        title = "ANSI C",
        summary = "In 1989, the American National Standards Institute (ANSI) approved the first official standard for C, known as ANSI C (standard document X3.159-1989). It guaranteed that standard C code would compile reliably on any compliant compiler.",
        keyPoints = listOf(
          "Introduced modern function prototypes like int add(int a, int b);.",
          "Standardized the 15 core library headers (<stdio.h>, <stdlib.h>, <string.h>).",
          "Added const, volatile, void pointers, and signed/unsigned clarity."
        )
      ),
      CHistoryTopic(
        id = "c_intro_10",
        number = 10,
        title = "ISO C",
        summary = "One year after ANSI C, the International Organization for Standardization (ISO) adopted the exact same technical specification in 1990 as ISO/IEC 9899:1990 so C became a unified worldwide standard.",
        keyPoints = listOf(
          "ANSI C (1989) and ISO C (1990) describe the exact same language rules.",
          "ISO working group WG14 continues maintaining and updating the C standard today.",
          "Official ISO standard IDs are ISO/IEC 9899 followed by the publication year."
        )
      ),
      CHistoryTopic(
        id = "c_intro_11",
        number = 11,
        title = "Evolution of C",
        summary = "Over 50+ years, C has grown carefully from K&R C (1978) to C89/C90, C99, C11, C17/C18, and C23. Every revision adds modern safety and convenience while keeping older code running.",
        keyPoints = listOf(
          "Backward compatibility ensures 1990s C programs still compile today.",
          "Newer editions added threads, Unicode, booleans, and safer bounds checks.",
          "Remains consistently ranked among the top programming languages worldwide."
        )
      ),
      CHistoryTopic(
        id = "c_intro_12",
        number = 12,
        title = "C89 and C90",
        summary = "C89 refers to the 1989 ANSI standard and C90 refers to its 1990 ISO adoption. Only the document section numbering differs—the language features and standard libraries are identical.",
        keyPoints = listOf(
          "Both are often written together as C89/C90 or ANSI/ISO C.",
          "Established portable I/O streams, standard types, and strict preprocessor rules.",
          "Still supported via -std=c90 or -ansi in GCC and Clang."
        )
      ),
      CHistoryTopic(
        id = "c_intro_13",
        number = 13,
        title = "C99",
        summary = "Published in 1999 (ISO/IEC 9899:1999), C99 was a major modernization update that made everyday C programming much friendlier and cleaner for scientific and systems developers.",
        keyPoints = listOf(
          "Added // single-line comments and mixed variable declarations inside blocks.",
          "Introduced long long int, bool via <stdbool.h>, and fixed-width <stdint.h>.",
          "Added inline functions, restrict pointers, and variable-length arrays (VLAs)."
        )
      ),
      CHistoryTopic(
        id = "c_intro_14",
        number = 14,
        title = "C11",
        summary = "Released in 2011 (ISO/IEC 9899:2011), C11 brought native multi-core concurrency, atomic operations, and compile-time safety checks directly into the standard library.",
        keyPoints = listOf(
          "Added multithreading (<threads.h>) and lock-free atomics (<stdatomic.h>).",
          "Introduced _Static_assert for compile-time checks and _Generic type dispatch.",
          "Removed dangerous gets() function to prevent buffer-overflow security bugs."
        )
      ),
      CHistoryTopic(
        id = "c_intro_15",
        number = 15,
        title = "C17/C18",
        summary = "Completed in 2017 and published in June 2018 (ISO/IEC 9899:2018), C17 (also called C18) was a bug-fix and clarification release for C11 with no brand-new syntax features.",
        keyPoints = listOf(
          "Resolved ambiguity and defect reports discovered in C11 compilers.",
          "Sets __STDC_VERSION__ macro to 201710L.",
          "Widely used as the stable default standard in modern GCC and Clang releases."
        )
      ),
      CHistoryTopic(
        id = "c_intro_16",
        number = 16,
        title = "C23",
        summary = "Published in 2024 as ISO/IEC 9899:2024 (commonly called C23), it is the newest modern C standard that simplifies syntax and removes legacy quirks.",
        keyPoints = listOf(
          "Makes bool, true, false, nullptr, and constexpr native keywords.",
          "Adds binary literals like 0b101010 and digit separators like 1'000'000.",
          "Introduces typeof(), #embed for binary resources, and <stdbit.h>."
        )
      ),
      CHistoryTopic(
        id = "c_intro_17",
        number = 17,
        title = "Features of C",
        summary = "C combines simplicity, speed, portability, structured programming, rich built-in operators, and direct pointer access in a compact language with only 32 core keywords (C89/C90).",
        keyPoints = listOf(
          "Fast execution because programs compile directly to native CPU instructions.",
          "Modularity through reusable functions and separate header/source files.",
          "Middle-level power: high-level loops/functions + low-level bit/memory operations."
        )
      ),
      CHistoryTopic(
        id = "c_intro_18",
        number = 18,
        title = "Advantages of C",
        summary = "C excels whenever performance, predictable memory usage, hardware control, and cross-platform portability matter most.",
        keyPoints = listOf(
          "Near-hardware execution speed with minimal runtime overhead.",
          "Small standard language makes it fast to learn and easy to port to new CPUs.",
          "Massive ecosystem of battle-tested libraries and industrial toolchains."
        )
      ),
      CHistoryTopic(
        id = "c_intro_19",
        number = 19,
        title = "Disadvantages of C",
        summary = "Because C trusts the programmer completely for maximum speed, it leaves out automatic safety nets common in newer languages.",
        keyPoints = listOf(
          "No built-in Object-Oriented Programming (classes/inheritance) or exceptions.",
          "Manual memory management (malloc/free) can cause leaks or dangling pointers.",
          "No automatic array bounds checking, so out-of-range writes can corrupt memory."
        )
      ),
      CHistoryTopic(
        id = "c_intro_20",
        number = 20,
        title = "Applications of C",
        summary = "Almost every computing layer runs on C underneath—from microcontrollers inside washing machines to kernels powering smartphones and cloud data centers.",
        keyPoints = listOf(
          "Operating Systems: Linux kernel, Windows core components, macOS Darwin.",
          "Databases & Compilers: PostgreSQL, SQLite, MySQL, GCC, Git, CPython.",
          "Embedded Systems & IoT: automotive ECUs, medical sensors, robotics firmware."
        )
      ),
      CHistoryTopic(
        id = "c_intro_21",
        number = 21,
        title = "Importance of C for students",
        summary = "Learning C builds a crystal-clear mental model of how a computer actually works—how variables live in RAM, how arrays sit contiguously, and how functions use the call stack.",
        keyPoints = listOf(
          "Core university subject for Computer Science, IT, ECE, and Engineering exams.",
          "Makes learning C++, Java, Python, Go, and Rust dramatically easier afterwards.",
          "Frequently tested in campus placement coding rounds and technical interviews."
        )
      ),
      CHistoryTopic(
        id = "c_intro_22",
        number = 22,
        title = "Why learn C Programming?",
        summary = "Even when you later build apps in Python or Kotlin, knowing C teaches you efficiency, problem decomposition, debugging discipline, and true computer fundamentals.",
        keyPoints = listOf(
          "Understand pointers, stacks, heaps, and binary representation first-hand.",
          "Read and contribute to open-source kernels, databases, and embedded firmware.",
          "Develop strong algorithmic thinking without hiding behind heavy magic frameworks."
        )
      )
    ),
    languageLineage = listOf(
      CComparisonRow("Creator & Year", "Martin Richards (1967)", "Ken Thompson (1969)", "Dennis Ritchie (1972)"),
      CComparisonRow("Data Typing", "Typeless (machine words)", "Typeless (machine words)", "Strongly typed (char, int, float, struct)"),
      CComparisonRow("Memory Model", "Word-addressed", "Word-addressed", "Byte-addressed pointers & structs"),
      CComparisonRow("Main Usage", "Compiler writing (CPL descendant)", "Early UNIX on PDP-7", "UNIX rewrite, OS, compilers & embedded")
    ),
    standardsTimeline = listOf(
      CStandardVersion("1978", "K&R C", "The C Programming Language (1st Ed.)", "Informal community specification written by Brian Kernighan and Dennis Ritchie.", listOf("Defined classic function declarations", "Established standard idiom and concise C style")),
      CStandardVersion("1989", "ANSI C (C89)", "ANSI X3.159-1989", "First official C standard approved by ANSI, introducing strict prototypes and standard headers.", listOf("Function prototypes & void *", "Standardized <stdio.h>, <stdlib.h>, <string.h>")),
      CStandardVersion("1990", "ISO C (C90)", "ISO/IEC 9899:1990", "International ISO adoption of C89, identical in language semantics for global compiler portability.", listOf("Worldwide ISO baseline standard", "Supported via -std=c90 / -ansi in GCC")),
      CStandardVersion("1999", "C99", "ISO/IEC 9899:1999", "Modernized C with booleans, inline functions, and flexible declarations.", listOf("// comments & mixed declarations", "long long, <stdbool.h>, <stdint.h>, VLAs")),
      CStandardVersion("2011", "C11", "ISO/IEC 9899:2011", "Added multi-core concurrency and stronger compile-time checks.", listOf("<threads.h> and <stdatomic.h>", "_Static_assert, _Generic, removed gets()")),
      CStandardVersion("2018", "C17 / C18", "ISO/IEC 9899:2018", "Maintenance and defect-fix release refining C11 behavior.", listOf("No breaking syntax changes", "Stable default standard in GCC/Clang")),
      CStandardVersion("2024", "C23", "ISO/IEC 9899:2024", "Contemporary upgrade bringing nullptr, constexpr, and binary literals.", listOf("Native bool/true/false and nullptr", "0b binary literals & 1'000 separators"))
    ),
    features = listOf(
      "Simple & Compact" to "Clean procedural syntax with a small core set of keywords that is easy to master.",
      "High Speed" to "Compiles straight to machine code with zero virtual machine or garbage-collector pauses.",
      "Portable" to "Standard C programs compile cleanly across x86, ARM, RISC-V, Windows, Linux, and macOS.",
      "Direct Memory Access" to "Pointers and bitwise operators allow low-level hardware register and buffer manipulation.",
      "Rich Standard Library" to "Includes <stdio.h>, <stdlib.h>, <string.h>, <math.h>, <time.h>, and more.",
      "Extensible" to "Break large projects into modular functions, custom headers, and reusable static/shared libraries."
    ),
    advantages = listOf(
      "Blazing fast runtime performance ideal for kernels, game engines, and embedded firmware.",
      "Predictable memory footprint with full control over stack and heap allocations.",
      "Universal foundation language that accelerates mastering C++, Java, Python internals, and OS concepts.",
      "Runs on almost every CPU architecture from tiny 8-bit microcontrollers to supercomputers."
    ),
    disadvantages = listOf(
      "No built-in Object-Oriented Programming features (classes, inheritance, or templates).",
      "No automatic garbage collection—forgetting free() causes memory leaks.",
      "No built-in runtime bounds checking on arrays or null-pointer exceptions.",
      "Requires careful discipline with pointers and string buffers to stay secure."
    ),
    applications = listOf(
      "Operating Systems & Kernels" to "Linux, Windows kernel modules, FreeBSD, Android native NDK layers",
      "Compilers & Language Runtimes" to "GCC, Clang, CPython interpreter, Lua, Git version control",
      "Embedded & IoT Firmware" to "Microcontrollers, medical devices, automotive ECUs, drones, routers",
      "Databases & High-Speed Servers" to "SQLite, PostgreSQL, Redis, Nginx, network packet engines"
    ),
    studentImportance = listOf(
      "Builds crystal-clear understanding of RAM addresses, stack frames, heap allocation, and CPU execution.",
      "Essential core syllabus for B.Tech / B.E. / BCA / MCA / B.Sc CS semesters and university labs.",
      "Prepares you for Data Structures (Linked Lists, Stacks, Queues, Trees) from scratch without black-box magic.",
      "Major advantage in campus interviews and embedded/system engineering roles."
    ),
    whyLearnC = listOf(
      "Understand what high-level languages actually do behind the scenes.",
      "Write fast, resource-efficient algorithms using arrays, structs, and pointers.",
      "Transition smoothly to C++, Java, C#, Python, and Linux systems programming.",
      "Build real console tools, file processors, and custom data structures cleanly."
    ),
    gccAndIdeSetup = listOf(
      "1. Compiler Toolchains (GCC & Clang)" to "On Linux install 'build-essential' (gcc); on Windows install MSYS2/MinGW-w64; on macOS run 'xcode-select --install'.",
      "2. Verify in Terminal" to "Run 'gcc --version' to confirm GCC is installed, then compile with: gcc main.c -Wall -Wextra -o app && ./app",
      "3. Popular C IDEs & Editors" to "VS Code (with C/C++ extension), CLion, Code::Blocks, Dev-C++, and Pbrain's built-in GCC C Compiler tab!"
    )
  )
}
