package com.example.data

import com.example.model.CLesson
import com.example.model.CLessonMcq
import com.example.model.CLessonTopic
import com.example.model.CLevel
import com.example.model.CLineExplanation

object CLessonsBeginnerPart1 {

  val lessons: List<CLesson> = listOf(
    CLesson(
      id = "c_b_01", number = 1, level = CLevel.BEGINNER, sectionTag = "Foundations",
      topicName = "Introduction to C",
      introduction = "C is one of the most influential programming languages ever created. Almost every modern operating system, embedded controller, and high-performance runtime traces its roots back to C.",
      definition = "C is a general-purpose, procedural, compiled programming language developed by Dennis Ritchie in 1972 at AT&T Bell Laboratories.",
      detailedExplanation = "C lets you write clean human-readable logic with functions, loops, and conditions while still giving direct low-level access to memory addresses and hardware registers. Because there is no heavy virtual machine, C programs execute directly on the CPU at maximum speed.",
      importantPoints = listOf(
        "C is case-sensitive: main and Main are different identifiers.",
        "Every C program starts execution from the main() function.",
        "Every statement ends with a semicolon (;)."
      ),
      syntax = "#include <stdio.h>\nint main(void) {\n    /* statements */\n    return 0;\n}",
      exampleSummary = "Print an introductory C welcome message to the console.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    printf(\"Welcome to C Programming!\\n\");\n    return 0;\n}",
      expectedOutput = "Welcome to C Programming!",
      lineByLineExplanation = listOf(
        CLineExplanation("#include <stdio.h>", "Imports the Standard I/O header so printf() is declared."),
        CLineExplanation("int main(void) {", "Defines the program entry point returning an integer status."),
        CLineExplanation("printf(...);", "Prints formatted text to standard output."),
        CLineExplanation("return 0;", "Signals successful execution to the operating system.")
      ),
      realWorldApplications = listOf("Operating system kernels (Linux, Windows)", "Embedded firmware and robotics", "Database engines like SQLite"),
      commonErrors = listOf("Missing semicolon ';' at statement end", "Writing Main() instead of lowercase main()"),
      practiceQuestions = listOf("Modify the program to print your name and college.", "Print three separate greeting lines using \\n."),
      mcq = CLessonMcq("Which function is the mandatory entry point of a standard C program?", listOf("start()", "main()", "init()", "run()"), 1, "Execution always begins at main().")
    ),
    CLesson(
      id = "c_b_02", number = 2, level = CLevel.BEGINNER, sectionTag = "Foundations",
      topicName = "History of C",
      introduction = "Understanding how C evolved explains why it is both simple and extraordinarily fast.",
      definition = "C evolved in 1972 at Bell Labs from earlier systems languages BCPL (1967) and B (1969) so UNIX could be rewritten portably.",
      detailedExplanation = "Martin Richards created typeless BCPL in 1967. Ken Thompson trimmed it into B in 1969 for early UNIX on the PDP-7. Dennis Ritchie then added typed variables (int, char), structs, and pointers in 1972 to create C, enabling UNIX to run across diverse hardware.",
      importantPoints = listOf(
        "Lineage: ALGOL 60 -> CPL -> BCPL -> B -> C.",
        "ANSI standardized C in 1989 (C89); ISO adopted it in 1990 (C90).",
        "Later updates include C99, C11, C17/C18, and C23."
      ),
      syntax = "// Standardized macro reporting active C revision:\n// __STDC_VERSION__",
      exampleSummary = "Display key C milestone years using printf().",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    printf(\"BCPL (1967) -> B (1969) -> C (1972)\\n\");\n    printf(\"Standards: C89/C90 -> C99 -> C11 -> C17 -> C23\\n\");\n    return 0;\n}",
      expectedOutput = "BCPL (1967) -> B (1969) -> C (1972)\nStandards: C89/C90 -> C99 -> C11 -> C17 -> C23",
      lineByLineExplanation = listOf(
        CLineExplanation("printf(\"BCPL...\");", "Outputs the historical progression of C."),
        CLineExplanation("printf(\"Standards...\");", "Prints ISO C standardization timeline.")
      ),
      realWorldApplications = listOf("Portable OS development", "Compiler bootstrapping (GCC)", "Legacy enterprise system maintenance"),
      commonErrors = listOf("Confusing C (1972) with C++ (1985)"),
      practiceQuestions = listOf("Print Dennis Ritchie's name alongside Bell Labs (1972)."),
      mcq = CLessonMcq("In what year was C created by Dennis Ritchie at Bell Labs?", listOf("1960", "1972", "1985", "1995"), 1, "C was created in 1972 at AT&T Bell Laboratories.")
    ),
    CLesson(
      id = "c_b_03", number = 3, level = CLevel.BEGINNER, sectionTag = "Foundations",
      topicName = "Features of C",
      introduction = "Why has C remained in top demand for over five decades? Its core feature set balances speed and clarity.",
      definition = "C is a fast, portable, structured, extensible, middle-level language with a compact keyword set and rich operators.",
      detailedExplanation = "C features direct memory manipulation via pointers, modular functions, recursion, static typing, and a small core library. Because it compiles directly to native machine instructions, C avoids interpreter overhead.",
      importantPoints = listOf(
        "Fast compiled machine code with tiny runtime footprint.",
        "Structured: break code cleanly into functions and blocks.",
        "Portable: compile standard C across Linux, Windows, macOS, and microcontrollers."
      ),
      syntax = "// Portability & speed with <stdio.h>\nprintf(\"Size of int: %zu bytes\\n\", sizeof(int));",
      exampleSummary = "Inspect native type byte sizes demonstrating low-level awareness.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    printf(\"Features: Fast, Portable, Modular\\n\");\n    printf(\"sizeof(char)=%zu sizeof(int)=%zu\\n\", sizeof(char), sizeof(int));\n    return 0;\n}",
      expectedOutput = "Features: Fast, Portable, Modular\nsizeof(char)=1 sizeof(int)=4",
      lineByLineExplanation = listOf(
        CLineExplanation("sizeof(char)", "Returns 1 byte guaranteed by C standard."),
        CLineExplanation("sizeof(int)", "Shows machine word size for int (4 bytes on 64-bit Linux).")
      ),
      realWorldApplications = listOf("High-frequency trading engines", "Real-time audio DSP", "Microcontroller drivers"),
      commonErrors = listOf("Assuming sizeof(int) is always identical across 16-bit and 64-bit CPUs"),
      practiceQuestions = listOf("Print sizeof(float) and sizeof(double) as well."),
      mcq = CLessonMcq("Why is C often described as a middle-level language?", listOf("It runs only on medium-sized servers", "It blends high-level structured syntax with low-level memory control", "It is neither compiled nor interpreted", "It only supports integer math"), 1, "C supports high-level control flow plus low-level pointers and bit operations.")
    ),
    CLesson(
      id = "c_b_04", number = 4, level = CLevel.BEGINNER, sectionTag = "Foundations",
      topicName = "Applications of C",
      introduction = "Look inside your phone, router, car, or compiler—C is running underneath almost every one of them.",
      definition = "Applications of C span operating systems, embedded firmware, databases, compilers, networking stacks, and graphics engines.",
      detailedExplanation = "Whenever predictable latency and direct hardware access are vital, engineers choose C. CPython (the reference Python interpreter), Git, SQLite, PostgreSQL, Linux kernel, and countless IoT chips are written primarily in C.",
      importantPoints = listOf(
        "OS Kernels: Linux, BSD, Windows kernel components.",
        "Databases: SQLite, PostgreSQL, MySQL.",
        "Toolchains & VMs: GCC, Git, CPython, Redis."
      ),
      syntax = "printf(\"OS Kernel + Embedded + Databases\\n\");",
      exampleSummary = "Print major real-world engineering domains powered by C.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    printf(\"1. Operating Systems (Linux)\\n\");\n    printf(\"2. Databases (SQLite, PostgreSQL)\\n\");\n    printf(\"3. Embedded & IoT Firmware\\n\");\n    return 0;\n}",
      expectedOutput = "1. Operating Systems (Linux)\n2. Databases (SQLite, PostgreSQL)\n3. Embedded & IoT Firmware",
      lineByLineExplanation = listOf(
        CLineExplanation("printf(...)", "Lists key real-world systems software domains built in C.")
      ),
      realWorldApplications = listOf("Spacecraft flight control software", "Android NDK native libraries", "Web server engines like Nginx"),
      commonErrors = listOf("Thinking C is only an academic language"),
      practiceQuestions = listOf("Add a 4th line listing CPython and Git."),
      mcq = CLessonMcq("Which famous distributed database/version-control trio is primarily written in C?", listOf("SQLite, PostgreSQL, Git", "Angular, React, Vue", "Django, Flask, Rails", "Kotlin, Swift, Dart"), 0, "SQLite, PostgreSQL, and Git are classic C codebases.")
    ),
    CLesson(
      id = "c_b_05", number = 5, level = CLevel.BEGINNER, sectionTag = "Environment",
      topicName = "C Programming Environment",
      introduction = "A C program travels through an editor, preprocessor, compiler, assembler, and linker before executing.",
      definition = "The C programming environment consists of a source editor, a C compiler toolchain (like GCC or Clang), standard library headers, and a linker/debugger.",
      detailedExplanation = "You write source code in a .c file. The preprocessor expands #include and #define lines, the compiler translates C into assembly, the assembler produces machine object code (.o), and the linker joins standard library functions like printf() into a runnable binary.",
      importantPoints = listOf(
        "Source files use the .c extension; headers use .h.",
        "Four build stages: Preprocess -> Compile -> Assemble -> Link.",
        "Standard headers like <stdio.h> are linked from libc automatically."
      ),
      syntax = "// Step 1: edit hello.c\n// Step 2: gcc hello.c -o hello\n// Step 3: ./hello",
      exampleSummary = "Simulate displaying the 4 compilation pipeline stages.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    printf(\"1. Preprocessing\\n2. Compilation\\n3. Assembly\\n4. Linking\\n\");\n    return 0;\n}",
      expectedOutput = "1. Preprocessing\n2. Compilation\n3. Assembly\n4. Linking",
      lineByLineExplanation = listOf(
        CLineExplanation("#include <stdio.h>", "Processed during Stage 1 (Preprocessing)."),
        CLineExplanation("printf(...)", "Linked against standard C library during Stage 4 (Linking).")
      ),
      realWorldApplications = listOf("Makefiles and CMake build pipelines", "Cross-compiling firmware for ARM chips"),
      commonErrors = listOf("Saving C code with .txt instead of .c", "Forgetting to recompile after saving edits"),
      practiceQuestions = listOf("Explain what a linker resolves that the compiler cannot resolve alone."),
      mcq = CLessonMcq("What file extension is standard for C source code files?", listOf(".cpp", ".py", ".c", ".java"), 2, "C source files use .c and header files use .h.")
    ),
    CLesson(
      id = "c_b_06", number = 6, level = CLevel.BEGINNER, sectionTag = "Environment",
      topicName = "Installing C Compiler",
      introduction = "Before running C locally on a computer, you install a native compiler such as GCC or Clang.",
      definition = "Installing a C compiler sets up the compiler driver, standard C headers, libc runtime, and linker tools on your operating system.",
      detailedExplanation = "On Ubuntu/Debian Linux, run 'sudo apt install build-essential'. On macOS, run 'xcode-select --install'. On Windows, install MinGW-w64 via MSYS2 so 'gcc' works cleanly inside PowerShell or Command Prompt. Inside Pbrain, GCC is already preconfigured on the cloud runner.",
      importantPoints = listOf(
        "Linux: build-essential package provides gcc, make, and headers.",
        "Windows: MSYS2 / MinGW-w64 provides modern GCC.",
        "macOS: Xcode Command Line Tools provides clang (aliased as gcc)."
      ),
      syntax = "// Verify installation:\n// gcc --version",
      exampleSummary = "Print standard compiler verification check via C macros.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    printf(\"C Compiler Ready!\\n\");\n#ifdef __STDC__\n    printf(\"ISO Standard C supported.\\n\");\n#endif\n    return 0;\n}",
      expectedOutput = "C Compiler Ready!\nISO Standard C supported.",
      lineByLineExplanation = listOf(
        CLineExplanation("#ifdef __STDC__", "Checks whether the active compiler defines the standard C conformance macro.")
      ),
      realWorldApplications = listOf("Setting up developer workstations", "Configuring CI/CD build servers"),
      commonErrors = listOf("Forgetting to add MinGW bin folder to Windows PATH"),
      practiceQuestions = listOf("Check which standard macros your compiler defines."),
      mcq = CLessonMcq("Which Windows toolchain provides a modern GCC compiler for C?", listOf("MSYS2 / MinGW-w64", "JDK 21", "PIP", "Node.js"), 0, "MSYS2 / MinGW-w64 provides GCC on Windows.")
    ),
    CLesson(
      id = "c_b_07", number = 7, level = CLevel.BEGINNER, sectionTag = "Environment",
      topicName = "GCC Compiler",
      introduction = "GCC (GNU Compiler Collection) is the world's most widely used open-source C compiler, also powering Pbrain's C Compiler tab.",
      definition = "GCC compiles C source code (.c) into optimized executable machine programs and flags syntax or type warnings.",
      detailedExplanation = "Running 'gcc -Wall -Wextra program.c -o program' enables helpful warnings (-Wall -Wextra) and names the output executable 'program'. Adding '-g' embeds debug symbols for GDB, while '-O2' enables production optimization.",
      importantPoints = listOf(
        "-Wall -Wextra catches common mistakes before runtime.",
        "-o <name> specifies the compiled output binary name.",
        "-std=c17 or -std=c23 selects a specific ISO C edition."
      ),
      syntax = "gcc -Wall -Wextra -std=c17 main.c -o app && ./app",
      exampleSummary = "Program printing its own compiled GCC version using __GNUC__ macros.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    printf(\"Compiled cleanly!\\n\");\n#ifdef __GNUC__\n    printf(\"GCC detected (major >= 1).\\n\");\n#endif\n    return 0;\n}",
      expectedOutput = "Compiled cleanly!\nGCC detected (major >= 1).",
      lineByLineExplanation = listOf(
        CLineExplanation("__GNUC__", "Predefined macro automatically defined when compiling with GCC.")
      ),
      realWorldApplications = listOf("Linux kernel builds", "Embedded ARM-GCC firmware", "Competitive programming judges"),
      commonErrors = listOf("Running ./a.out instead of the -o output filename", "Ignoring compiler warnings"),
      practiceQuestions = listOf("Try compiling with syntax error in Pbrain Compiler tab to read GCC's diagnostic line numbers."),
      mcq = CLessonMcq("Which GCC flag enables all major compiler warnings?", listOf("-o", "-Wall", "-c", "-E"), 1, "-Wall enables warning diagnostics that catch subtle bugs.")
    ),
    CLesson(
      id = "c_b_08", number = 8, level = CLevel.BEGINNER, sectionTag = "Environment",
      topicName = "C IDEs",
      introduction = "While you can write C in any plain text editor, an IDE streamlines editing, compiling, and debugging.",
      definition = "A C IDE (Integrated Development Environment) combines a syntax-highlighted code editor, compiler integration, terminal output, and debugger.",
      detailedExplanation = "Popular choices include VS Code (with the C/C++ extension), JetBrains CLion, Code::Blocks, Eclipse CDT, and lightweight editors like Geany or Pbrain's built-in mobile C Compiler.",
      importantPoints = listOf(
        "VS Code: lightweight, cross-platform, extensible.",
        "CLion: smart refactoring and CMake debugger integration.",
        "Pbrain C Editor: instant zero-setup compilation from Android."
      ),
      syntax = "// Every IDE automates:\n// Save -> Build (gcc) -> Run -> Inspect stdout",
      exampleSummary = "Print a structured checklist of C IDE features.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    printf(\"IDE Essentials: Syntax Highlight + Build + Debug\\n\");\n    return 0;\n}",
      expectedOutput = "IDE Essentials: Syntax Highlight + Build + Debug",
      lineByLineExplanation = listOf(
        CLineExplanation("printf(...)", "Outputs essential IDE tools for productive C coding.")
      ),
      realWorldApplications = listOf("Interactive breakpoint debugging", "Large multi-file C project navigation"),
      commonErrors = listOf("Installing an IDE without an underlying C compiler like GCC/Clang"),
      practiceQuestions = listOf("Test auto-indentation and line numbers inside Pbrain's C Compiler tab."),
      mcq = CLessonMcq("What does an IDE NOT replace on its own unless bundled?", listOf("Line numbers", "The actual C compiler toolchain (GCC/Clang)", "Syntax coloring", "Folder tree"), 1, "An editor/IDE still needs a compiler like GCC or Clang to build machine code.")
    ),
    CLesson(
      id = "c_b_09", number = 9, level = CLevel.BEGINNER, sectionTag = "Program Structure",
      topicName = "Structure of C Program",
      introduction = "Every clean C program follows a predictable top-to-bottom blueprint.",
      definition = "A standard C program is organized into documentation comments, preprocessor directives (#include/#define), global declarations, main() function, and user-defined helper functions.",
      detailedExplanation = "At the top, #include imports declarations. Optional #define macros or global prototypes follow. Inside main(), local variables are declared, logic executes, and return 0 ends the program. Helper functions can appear above main() or be prototyped above and defined below.",
      importantPoints = listOf(
        "1. Documentation comments describing file purpose.",
        "2. Preprocessor directives (#include, #define).",
        "3. Function prototypes / global declarations.",
        "4. main() function and helper definitions."
      ),
      syntax = "/* Doc */\n#include <stdio.h>\nint helper(void);\nint main(void) { return helper(); }\nint helper(void) { return 0; }",
      exampleSummary = "Demonstrate a complete multi-section C program with a helper function.",
      workingProgram = "#include <stdio.h>\n#define COURSE \"Pbrain C\"\n\nvoid greet(void);\n\nint main(void) {\n    greet();\n    return 0;\n}\n\nvoid greet(void) {\n    printf(\"Structured %s Program!\\n\", COURSE);\n}",
      expectedOutput = "Structured Pbrain C Program!",
      lineByLineExplanation = listOf(
        CLineExplanation("#define COURSE \"Pbrain C\"", "Macro constant substituted before compilation."),
        CLineExplanation("void greet(void);", "Function prototype informing compiler of greet's signature."),
        CLineExplanation("greet();", "Calls helper function from main().")
      ),
      realWorldApplications = listOf("Splitting large apps into clean modules and headers"),
      commonErrors = listOf("Calling a helper defined below main() without a prototype above main()"),
      practiceQuestions = listOf("Add a second helper function goodbye() and call it before return 0;."),
      mcq = CLessonMcq("Which section of a C file expands #include and #define before compilation?", listOf("Linker", "Preprocessor", "CPU", "Debugger"), 1, "Preprocessor directives begin with # and are processed first.")
    ),
    CLesson(
      id = "c_b_10", number = 10, level = CLevel.BEGINNER, sectionTag = "Program Structure",
      topicName = "First C Program",
      introduction = "Writing and running your first C program confirms your compiler works and teaches the essential boilerplate.",
      definition = "Your first C program uses #include <stdio.h>, int main(void), printf(), and return 0; to print text to the screen.",
      detailedExplanation = "Even a 5-line Hello World program exercises all 4 build stages: preprocessing brings in <stdio.h>, compiling translates printf(), assembling builds object code, and linking binds stdio output logic.",
      importantPoints = listOf(
        "Keep main() return type as int (never void main()).",
        "Always end output with \\n so terminal lines flush cleanly.",
        "Return 0 indicates zero errors."
      ),
      syntax = "#include <stdio.h>\nint main(void) {\n    printf(\"Hello, World!\\n\");\n    return 0;\n}",
      exampleSummary = "Classic first C program printing two lines.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    printf(\"Hello, World!\\n\");\n    printf(\"My first C program works!\\n\");\n    return 0;\n}",
      expectedOutput = "Hello, World!\nMy first C program works!",
      lineByLineExplanation = listOf(
        CLineExplanation("#include <stdio.h>", "Makes printf() available."),
        CLineExplanation("printf(\"Hello, World!\\n\");", "Prints text plus newline."),
        CLineExplanation("return 0;", "Exits cleanly.")
      ),
      realWorldApplications = listOf("Smoke-testing embedded boards and compiler toolchains"),
      commonErrors = listOf("Forgetting closing quote \" or semicolon ;", "Typo 'prinf' instead of 'printf'"),
      practiceQuestions = listOf("Run this program in Pbrain C Compiler and change the greeting text."),
      mcq = CLessonMcq("What does return 0; in main() signify to the OS?", listOf("Program crashed", "Program exited successfully", "Repeat main()", "Print 0"), 1, "Exit code 0 conventionally means success.")
    ),
    CLesson(
      id = "c_b_11", number = 11, level = CLevel.BEGINNER, sectionTag = "Program Structure",
      topicName = "C Syntax",
      introduction = "Syntax is the grammar of a programming language. Following C syntax rules prevents compiler errors.",
      definition = "C syntax defines how tokens—keywords, identifiers, semicolons, braces { }, and expressions—combine into valid statements.",
      detailedExplanation = "C is free-form regarding whitespace/newlines, meaning statements are delimited by semicolons (;) and grouped by curly braces { }. Double quotes wrap strings (\"hi\") while single quotes wrap single characters ('A').",
      importantPoints = listOf(
        "Semicolon (;) terminates every simple statement.",
        "Curly braces { } group multiple statements into a compound block.",
        "C is strictly case-sensitive."
      ),
      syntax = "if (x > 0) {\n    printf(\"Valid syntax\\n\");\n}",
      exampleSummary = "Demonstrate compound blocks, semicolons, and case-sensitivity.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int score = 10;\n    int Score = 20;\n    printf(\"score=%d, Score=%d\\n\", score, Score);\n    return 0;\n}",
      expectedOutput = "score=10, Score=20",
      lineByLineExplanation = listOf(
        CLineExplanation("int score = 10;", "Lowercase identifier holding 10."),
        CLineExplanation("int Score = 20;", "Distinct identifier because C is case-sensitive.")
      ),
      realWorldApplications = listOf("Writing maintainable clean C team codebases"),
      commonErrors = listOf("Placing a semicolon right after if(cond); or loop headers unintentionally", "Mismatched { and } braces"),
      practiceQuestions = listOf("Check what compiler message appears if you delete a semicolon."),
      mcq = CLessonMcq("Which character terminates individual statements in C?", listOf(":", ".", ";", ","), 2, "Every simple C statement must end with a semicolon (;).")
    ),
    CLesson(
      id = "c_b_12", number = 12, level = CLevel.BEGINNER, sectionTag = "Program Structure",
      topicName = "Header Files",
      introduction = "Instead of rewriting I/O, math, and string utilities yourself, C puts declarations in reusable header files.",
      definition = "A header file (.h) holds function declarations, macros, constants, and type definitions shared across C source files.",
      detailedExplanation = "Standard library headers use angle brackets like #include <stdio.h>, <stdlib.h>, <string.h>, and <math.h>. Custom project headers use quotes like #include \"myutils.h\".",
      importantPoints = listOf(
        "<stdio.h>: printf, scanf, fopen, fgets.",
        "<stdlib.h>: malloc, calloc, free, abs, qsort.",
        "<string.h>: strlen, strcpy, strcat, strcmp.",
        "<math.h>: sqrt, pow, fabs, ceil, floor."
      ),
      syntax = "#include <stdio.h>\n#include <math.h>",
      exampleSummary = "Use both <stdio.h> and <math.h> to compute a square root.",
      workingProgram = "#include <stdio.h>\n#include <math.h>\n\nint main(void) {\n    double root = sqrt(81.0);\n    printf(\"sqrt(81) = %.1f\\n\", root);\n    return 0;\n}",
      expectedOutput = "sqrt(81) = 9.0",
      lineByLineExplanation = listOf(
        CLineExplanation("#include <math.h>", "Provides declaration for sqrt()."),
        CLineExplanation("sqrt(81.0)", "Computes square root returning double 9.0.")
      ),
      realWorldApplications = listOf("Modular APIs across multi-file C applications"),
      commonErrors = listOf("Using functions like sqrt() or strlen() without including their headers"),
      practiceQuestions = listOf("Use pow(2.0, 5.0) from <math.h> and print the result."),
      mcq = CLessonMcq("Which header declares strlen() and strcmp()?", listOf("<stdio.h>", "<string.h>", "<ctype.h>", "<time.h>"), 1, "<string.h> contains standard C string utilities.")
    ),
    CLesson(
      id = "c_b_13", number = 13, level = CLevel.BEGINNER, sectionTag = "Program Structure",
      topicName = "main() Function",
      introduction = "A C program can contain hundreds of helper functions, yet execution always starts at one special function.",
      definition = "main() is the designated entry-point function invoked by the operating system when starting a C executable.",
      detailedExplanation = "Standard signatures are 'int main(void)' (no CLI args) or 'int main(int argc, char *argv[])' (with command-line arguments). Returning 0 signals success; non-zero signals an error code to shell scripts.",
      importantPoints = listOf(
        "Standard return type is always int.",
        "A hosted program must have exactly one main() function.",
        "Void parameter list (void) explicitly marks zero parameters in C."
      ),
      syntax = "int main(void) {\n    return 0;\n}",
      exampleSummary = "Call a helper from main() and return 0 status.",
      workingProgram = "#include <stdio.h>\n\nvoid banner(void) { printf(\"Inside helper called by main()\\n\"); }\n\nint main(void) {\n    printf(\"Start of main()\\n\");\n    banner();\n    return 0;\n}",
      expectedOutput = "Start of main()\nInside helper called by main()",
      lineByLineExplanation = listOf(
        CLineExplanation("int main(void)", "OS starts program control flow right here."),
        CLineExplanation("banner();", "Transfers control temporarily to banner(), then resumes.")
      ),
      realWorldApplications = listOf("Unix CLI exit codes checked by scripts (&& / ||)"),
      commonErrors = listOf("Defining two main() functions in the same program", "Using non-standard void main()"),
      practiceQuestions = listOf("Try renaming a helper and seeing the linker error if main() is missing."),
      mcq = CLessonMcq("What is the standard return type of main() in ISO C?", listOf("void", "int", "float", "char"), 1, "ISO C requires main() to return int.")
    ),
    CLesson(
      id = "c_b_14", number = 14, level = CLevel.BEGINNER, sectionTag = "I/O Basics",
      topicName = "printf()",
      introduction = "printf() is the primary way to show text, variables, and formatted tables on screen.",
      definition = "printf() (print formatted) is a <stdio.h> function that writes formatted strings and variable values to standard output.",
      detailedExplanation = "You pass a format string containing literal text plus format placeholders (%d, %f, %c, %s) followed by matching arguments. Width and precision flags like %5d or %.2f format aligned columns cleanly.",
      importantPoints = listOf(
        "Placeholders must match argument types in exact order.",
        "Use %.2f to display 2 decimal digits.",
        "Returns total count of characters printed."
      ),
      syntax = "printf(\"Age=%d Score=%.1f\\n\", age, score);",
      exampleSummary = "Display integers, floats, and strings formatted neatly with printf().",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int units = 4;\n    double price = 19.5;\n    printf(\"Item: %s | Qty: %d | Total: %.2f\\n\", \"Book\", units, units * price);\n    return 0;\n}",
      expectedOutput = "Item: Book | Qty: 4 | Total: 78.00",
      lineByLineExplanation = listOf(
        CLineExplanation("%s, %d, %.2f", "Format placeholders substituted sequentially by \"Book\", units, and units * price.")
      ),
      realWorldApplications = listOf("Invoices, logs, tables, and diagnostic console output"),
      commonErrors = listOf("Passing wrong argument count or mismatched specifier (e.g., %d for double)"),
      practiceQuestions = listOf("Print a 2-row student marks table aligned with %-10s and %3d."),
      mcq = CLessonMcq("Which printf specifier formats a double to 2 decimal places?", listOf("%2d", "%.2f", "%2f", "%c"), 1, "%.2f rounds floating-point output to 2 decimals.")
    ),
    CLesson(
      id = "c_b_15", number = 15, level = CLevel.BEGINNER, sectionTag = "I/O Basics",
      topicName = "scanf()",
      introduction = "Interactive C programs read numbers, characters, and words from standard input using scanf().",
      definition = "scanf() reads formatted data from stdin and stores values into variable memory addresses passed with the & operator.",
      detailedExplanation = "Always pass the address (&var) for scalar types (int, float, double, char), because C passes arguments by value. For char arrays (strings), the array name already decays to an address, so pass s (no &), ideally with width limit like %49s.",
      importantPoints = listOf(
        "Use &var for numbers/chars: scanf(\"%d\", &x).",
        "Use %lf (not %f) when reading a double.",
        "Check scanf() return count to verify valid input."
      ),
      syntax = "int age;\nscanf(\"%d\", &age);",
      exampleSummary = "Read two integers from stdin and print their product.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int a, b;\n    if (scanf(\"%d %d\", &a, &b) == 2) {\n        printf(\"%d * %d = %d\\n\", a, b, a * b);\n    }\n    return 0;\n}",
      expectedOutput = "6 * 7 = 42",
      sampleStdin = "6 7",
      lineByLineExplanation = listOf(
        CLineExplanation("scanf(\"%d %d\", &a, &b)", "Reads two integers into memory addresses &a and &b."),
        CLineExplanation("== 2", "Confirms both integers parsed cleanly.")
      ),
      realWorldApplications = listOf("Reading user numbers in competitive programming and CLI utilities"),
      commonErrors = listOf("Forgetting '&' in scanf(\"%d\", x) which causes crashes", "Using %f instead of %lf for double"),
      practiceQuestions = listOf("Read a double radius and compute diameter = 2 * r."),
      mcq = CLessonMcq("What must precede a scalar integer variable inside scanf(\"%d\", ...)?", listOf("*", "&", "#", "$"), 1, "The address-of operator '&' gives scanf the variable's memory address.")
    ),
    CLesson(
      id = "c_b_16", number = 16, level = CLevel.BEGINNER, sectionTag = "Tokens & Variables",
      topicName = "Comments",
      introduction = "Good code explains *why* something happens using human-readable notes ignored by the compiler.",
      definition = "Comments are non-executable annotations stripped during preprocessing so programmers can document code or disable lines temporarily.",
      detailedExplanation = "C supports two comment styles: multi-line block comments /* ... */ (available since K&R/C89) and single-line comments // ... (standardized in C99). Block comments cannot be nested inside each other.",
      importantPoints = listOf(
        "Single-line comment: // explanation until end of line.",
        "Multi-line comment: /* spans one or more lines */.",
        "Zero runtime performance cost—completely removed before compilation."
      ),
      syntax = "// Single-line comment\n/* Multi-line\n   comment */",
      exampleSummary = "Combine single-line and multi-line comments in a working program.",
      workingProgram = "#include <stdio.h>\n\n/* Compute rectangular perimeter */\nint main(void) {\n    int w = 5, h = 3; // width and height\n    printf(\"Perimeter = %d\\n\", 2 * (w + h));\n    return 0;\n}",
      expectedOutput = "Perimeter = 16",
      lineByLineExplanation = listOf(
        CLineExplanation("/* ... */", "Multi-line comment documenting main()."),
        CLineExplanation("// width and height", "Inline single-line note ignored by GCC.")
      ),
      realWorldApplications = listOf("API documentation (Doxygen)", "Clarifying complex bit-shift formulas"),
      commonErrors = listOf("Forgetting closing '*/' on a block comment", "Nesting /* inside /* ... */ */"),
      practiceQuestions = listOf("Comment out one printf statement and observe output."),
      mcq = CLessonMcq("Which comment style spans multiple lines in C?", listOf("# ... #", "/* ... */", "// ... //", "-- ... --"), 1, "/* ... */ starts and ends a multi-line comment block.")
    ),
    CLesson(
      id = "c_b_17", number = 17, level = CLevel.BEGINNER, sectionTag = "Tokens & Variables",
      topicName = "Keywords",
      introduction = "Keywords are C's built-in vocabulary with fixed special meanings.",
      definition = "Keywords are reserved words (such as int, if, else, for, while, return, struct, const, sizeof) that cannot be reused as variable or function names.",
      detailedExplanation = "Classic ANSI C (C89) has exactly 32 reserved keywords. C99 added inline, restrict, _Bool, _Complex, _Imaginary; C11 added _Atomic, _Generic, etc.; C23 promoted bool, true, false, nullptr, and constexpr to native keywords.",
      importantPoints = listOf(
        "All classic C keywords are lowercase (int, char, break, return).",
        "32 core ANSI C keywords form the backbone of all C syntax.",
        "Never name a variable using a keyword like 'return' or 'float'."
      ),
      syntax = "// Examples: int, double, if, else, switch, for, while, struct, const, return",
      exampleSummary = "Use keywords const, int, if, else, and return cleanly.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    const int passMark = 40;\n    int score = 75;\n    if (score >= passMark) printf(\"Passed\\n\");\n    else printf(\"Retry\\n\");\n    return 0;\n}",
      expectedOutput = "Passed",
      lineByLineExplanation = listOf(
        CLineExplanation("const int", "Two keywords marking a read-only integer."),
        CLineExplanation("if / else / return", "Control-flow keywords.")
      ),
      realWorldApplications = listOf("Lexical analysis in C compilers and syntax highlighters"),
      commonErrors = listOf("Declaring int class or int for = 5;"),
      practiceQuestions = listOf("List 10 C keywords grouped by data type, control flow, and storage."),
      mcq = CLessonMcq("How many reserved keywords exist in standard ANSI C (C89)?", listOf("16", "32", "64", "128"), 1, "ANSI C (C89/C90) defines 32 reserved keywords.")
    ),
    CLesson(
      id = "c_b_18", number = 18, level = CLevel.BEGINNER, sectionTag = "Tokens & Variables",
      topicName = "Identifiers",
      introduction = "Every variable, function, struct, and array needs a valid, descriptive name.",
      definition = "An identifier is a user-defined name assigned to variables, functions, arrays, structs, or labels following C's naming rules.",
      detailedExplanation = "Valid identifiers contain letters (A-Z, a-z), digits (0-9), and underscores (_), and MUST begin with a letter or underscore (never a digit). Spaces and hyphens (-) are illegal.",
      importantPoints = listOf(
        "Allowed characters: A-Z, a-z, 0-9, underscore '_'.",
        "Must NOT start with a digit (e.g., 1score is illegal).",
        "Must NOT match any C keyword or contain spaces/hyphens."
      ),
      syntax = "int student_age = 20; // Valid\nint maxScore2 = 95;   // Valid",
      exampleSummary = "Demonstrate descriptive snake_case and camelCase identifiers.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int item_count = 3;\n    int unitPrice = 50;\n    printf(\"Total = %d\\n\", item_count * unitPrice);\n    return 0;\n}",
      expectedOutput = "Total = 150",
      lineByLineExplanation = listOf(
        CLineExplanation("item_count, unitPrice", "Valid, descriptive identifiers improving code readability.")
      ),
      realWorldApplications = listOf("Readable team naming conventions (Linux kernel snake_case)"),
      commonErrors = listOf("Using hyphens like student-age or starting with digits like 2ndValue"),
      practiceQuestions = listOf("Check which of (_temp, 9x, total$, total_sum) are valid identifiers."),
      mcq = CLessonMcq("Which of the following is a VALID C identifier?", listOf("2total", "total-sum", "_total_sum", "return"), 2, "_total_sum starts with '_' and uses valid characters without being a keyword.")
    ),
    CLesson(
      id = "c_b_19", number = 19, level = CLevel.BEGINNER, sectionTag = "Tokens & Variables",
      topicName = "Variables",
      introduction = "Programs process dynamic data by storing values inside named RAM containers called variables.",
      definition = "A variable is a named memory location with a specific data type whose stored value can be read and updated during execution.",
      detailedExplanation = "Before using a variable in C, you must declare its type (e.g., int count;). Initializing at declaration (int count = 0;) avoids unpredictable garbage values from previous RAM contents.",
      importantPoints = listOf(
        "Syntax: data_type variable_name = initial_value;",
        "Always initialize local variables before reading them.",
        "Variables can be reassigned new values of compatible type."
      ),
      syntax = "int points = 10;\npoints = 25;",
      exampleSummary = "Declare, initialize, update, and print integer variables.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int coins = 10;\n    printf(\"Start: %d\\n\", coins);\n    coins = coins + 15;\n    printf(\"Updated: %d\\n\", coins);\n    return 0;\n}",
      expectedOutput = "Start: 10\nUpdated: 25",
      lineByLineExplanation = listOf(
        CLineExplanation("int coins = 10;", "Allocates 4-byte integer and stores 10."),
        CLineExplanation("coins = coins + 15;", "Reads 10, adds 15, and overwrites coins with 25.")
      ),
      realWorldApplications = listOf("Game health counters, bank balances, loop indices"),
      commonErrors = listOf("Reading an uninitialized local variable (contains garbage)", "Using a variable before declaring its type"),
      practiceQuestions = listOf("Declare 3 variables for length, width, and area and print their values."),
      mcq = CLessonMcq("What happens if you read an uninitialized local int variable inside main()?", listOf("It is always 0", "It holds indeterminate garbage data (Undefined Behavior)", "It prints -1", "C assigns NULL"), 1, "Local auto variables are not zero-initialized automatically; always initialize them.")
    ),
    CLesson(
      id = "c_b_20", number = 20, level = CLevel.BEGINNER, sectionTag = "Tokens & Variables",
      topicName = "Constants",
      introduction = "Values that should never accidentally change—like Pi, tax rates, or buffer sizes—belong in constants.",
      definition = "A constant is a fixed value that cannot be modified by the program during execution.",
      detailedExplanation = "You can define constants using #define macros (preprocessor text replacement, no memory type) or the 'const' keyword (typed read-only variable enforced by the compiler). Numeric literals (42, 3.14), char literals ('A'), and string literals (\"Hi\") are literal constants.",
      importantPoints = listOf(
        "Prefer 'const' for type safety and debugger visibility.",
        "Prefer '#define' for array sizes in pre-C99 or conditional flags.",
        "Reassigning a const variable triggers a compile error."
      ),
      syntax = "#define MAX_USERS 100\nconst double TAX_RATE = 0.18;",
      exampleSummary = "Compute taxed total using both #define and const constants.",
      workingProgram = "#include <stdio.h>\n#define CURRENCY \"INR\"\n\nint main(void) {\n    const double TAX = 0.10;\n    double price = 200.0;\n    printf(\"Total %s: %.2f\\n\", CURRENCY, price + price * TAX);\n    return 0;\n}",
      expectedOutput = "Total INR: 220.00",
      lineByLineExplanation = listOf(
        CLineExplanation("#define CURRENCY \"INR\"", "Replaces CURRENCY token with \"INR\" prior to compile."),
        CLineExplanation("const double TAX = 0.10;", "Read-only typed floating-point constant.")
      ),
      realWorldApplications = listOf("Mathematical constants, hardware register addresses, safety thresholds"),
      commonErrors = listOf("Putting '=' or ';' inside #define (e.g., #define PI = 3.14;)"),
      practiceQuestions = listOf("Try modifying a const variable to verify the compiler protects it."),
      mcq = CLessonMcq("Which statement defines a typed read-only constant checked by the compiler?", listOf("#define TAX 0.1", "const double TAX = 0.1;", "static TAX = 0.1;", "var TAX = 0.1;"), 1, "'const' creates a typed read-only variable verified by the compiler.")
    ),
    CLesson(
      id = "c_b_21", number = 21, level = CLevel.BEGINNER, sectionTag = "Data Types",
      topicName = "Data Types",
      introduction = "Data types tell the compiler how many bytes to reserve and how to interpret raw 0s and 1s.",
      definition = "A data type specifies the kind of data (whole number, decimal, single character, custom group) a variable can store, its memory size, and legal operations.",
      detailedExplanation = "C organizes data types into four groups: Basic/Primitive (int, char, float, double), Derived (arrays, pointers, functions), User-Defined (struct, union, enum, typedef), and Void (no value).",
      importantPoints = listOf(
        "Basic types store scalar numbers and characters.",
        "Derived types build collections and memory references.",
        "User-defined types model real-world entities cleanly."
      ),
      syntax = "// Basic: int, char, float, double\n// Derived: int a[5], int *p\n// User-defined: struct, union, enum",
      exampleSummary = "Inspect variables across basic and derived data categories.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int count = 5;\n    double avg = 92.5;\n    char grade = 'A';\n    printf(\"Count=%d Avg=%.1f Grade=%c\\n\", count, avg, grade);\n    return 0;\n}",
      expectedOutput = "Count=5 Avg=92.5 Grade=A",
      lineByLineExplanation = listOf(
        CLineExplanation("int, double, char", "Demonstrates numeric, decimal, and character basic types.")
      ),
      realWorldApplications = listOf("Designing memory-efficient network packets and structs"),
      commonErrors = listOf("Storing floating-point decimals inside an int variable (loses fractional part)"),
      practiceQuestions = listOf("Use sizeof() to print byte sizes of int, long, float, and double."),
      mcq = CLessonMcq("Which category do struct, union, and enum belong to in C?", listOf("Basic types", "Void types", "User-defined types", "Preprocessor macros"), 2, "struct, union, and enum are User-defined data types.")
    ),
    CLesson(
      id = "c_b_22", number = 22, level = CLevel.BEGINNER, sectionTag = "Data Types",
      topicName = "Basic Data Types",
      introduction = "C's four foundational primitive types handle nearly every everyday numerical or text task.",
      definition = "The four basic data types in C are int (integers), float (single-precision decimals), double (double-precision decimals), and char (single ASCII character).",
      detailedExplanation = "Modifiers like short, long, long long, signed, and unsigned fine-tune capacity and range. For example, unsigned int holds only non-negative numbers, doubling the positive maximum range.",
      importantPoints = listOf(
        "char: 1 byte (-128..127 or 0..255).",
        "int: typically 4 bytes (~ -2.14B to +2.14B).",
        "float: 4 bytes (~6-7 decimal digits precision).",
        "double: 8 bytes (~15 decimal digits precision)."
      ),
      syntax = "char c = 'Z';\nint n = 2025;\nfloat f = 1.5f;\ndouble d = 3.14159265;",
      exampleSummary = "Print all four basic types alongside their byte sizes.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    char c = 'C';\n    int yr = 1972;\n    float f = 2.5f;\n    double d = 3.14159;\n    printf(\"%c (%zuB) | %d (%zuB) | %.1f (%zuB) | %.5f (%zuB)\\n\",\n           c, sizeof(c), yr, sizeof(yr), f, sizeof(f), d, sizeof(d));\n    return 0;\n}",
      expectedOutput = "C (1B) | 1972 (4B) | 2.5 (4B) | 3.14159 (8B)",
      lineByLineExplanation = listOf(
        CLineExplanation("float f = 2.5f;", "Suffix 'f' creates a single-precision float literal instead of double.")
      ),
      realWorldApplications = listOf("Sensor telemetry, financial math, character buffers"),
      commonErrors = listOf("Using unsigned int when values can go negative (wraps around to huge numbers)"),
      practiceQuestions = listOf("Print the size of long long using sizeof(long long)."),
      mcq = CLessonMcq("Which suffix marks a numeric literal as float instead of double?", listOf("d", "l", "f", "u"), 2, "Appending f (e.g., 3.14f) marks a float literal.")
    ),
    CLesson(
      id = "c_b_23", number = 23, level = CLevel.BEGINNER, sectionTag = "Data Types",
      topicName = "Integer Data Type",
      introduction = "Whole numbers—counters, IDs, indices, and years—are stored with integer types.",
      definition = "int represents signed whole numbers without decimal fractions; modifiers short, long, long long, and unsigned adjust storage size and sign range.",
      detailedExplanation = "Use <limits.h> (INT_MIN, INT_MAX) to inspect exact boundaries on your machine. When values can exceed 2 billion (like factorials or timestamps), use long long (%lld).",
      importantPoints = listOf(
        "Format specifiers: %d (int), %u (unsigned), %ld (long), %lld (long long).",
        "Integer division 7 / 2 truncates toward zero yielding 3.",
        "Always pick long long when multiplying large integers."
      ),
      syntax = "int count = 42;\nlong long big = 9000000000LL;",
      exampleSummary = "Print INT_MAX and a 64-bit long long calculation cleanly.",
      workingProgram = "#include <stdio.h>\n#include <limits.h>\n\nint main(void) {\n    int maxInt = INT_MAX;\n    long long population = 8000000000LL;\n    printf(\"INT_MAX=%d\\nPopulation=%lld\\n\", maxInt, population);\n    return 0;\n}",
      expectedOutput = "INT_MAX=2147483647\nPopulation=8000000000",
      lineByLineExplanation = listOf(
        CLineExplanation("#include <limits.h>", "Defines INT_MAX and INT_MIN constants."),
        CLineExplanation("%lld", "Format specifier required for long long.")
      ),
      realWorldApplications = listOf("Loop indices, bitmasks, timestamps, array lengths"),
      commonErrors = listOf("Printing long long with %d instead of %lld", "Overflowing 32-bit int with products > 2.14e9"),
      practiceQuestions = listOf("Multiply 100000 * 100000 as long long and print it."),
      mcq = CLessonMcq("Which format specifier prints a signed long long integer?", listOf("%d", "%ld", "%lld", "%u"), 2, "%lld is used for signed long long integers.")
    ),
    CLesson(
      id = "c_b_24", number = 24, level = CLevel.BEGINNER, sectionTag = "Data Types",
      topicName = "Float Data Type",
      introduction = "Measurements like weight, temperature, and percentages require fractional decimal values.",
      definition = "float is a 32-bit IEEE-754 single-precision floating-point data type accurate to roughly 6–7 significant decimal digits.",
      detailedExplanation = "Declare float literals with trailing 'f' (float rate = 7.5f;). Without 'f', decimal literals default to double. Use %.2f or %e in printf to control decimal places or scientific notation.",
      importantPoints = listOf(
        "Occupies 4 bytes (32 bits) on modern systems.",
        "Use %f in printf/scanf for float.",
        "Good for graphics vertices and memory-constrained arrays; use double for high precision."
      ),
      syntax = "float gpa = 8.75f;\nprintf(\"GPA = %.2f\\n\", gpa);",
      exampleSummary = "Compute rectangle area with float dimensions.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    float w = 4.5f, h = 3.2f;\n    float area = w * h;\n    printf(\"Area = %.2f\\n\", area);\n    return 0;\n}",
      expectedOutput = "Area = 14.40",
      lineByLineExplanation = listOf(
        CLineExplanation("float w = 4.5f, h = 3.2f;", "Stores 32-bit floating-point width and height."),
        CLineExplanation("%.2f", "Displays product formatted to 2 decimals.")
      ),
      realWorldApplications = listOf("OpenGL 3D coordinates, embedded sensor scaling"),
      commonErrors = listOf("Assuming float equality like 0.1f + 0.2f == 0.3f is exact in binary"),
      practiceQuestions = listOf("Print float area using %.4f and %e to compare formats."),
      mcq = CLessonMcq("Approximately how many significant decimal digits does a 32-bit float preserve accurately?", listOf("2-3", "6-7", "15-17", "32"), 1, "Single-precision IEEE-754 float provides about 6-7 decimal digits of precision.")
    ),
    CLesson(
      id = "c_b_25", number = 25, level = CLevel.BEGINNER, sectionTag = "Data Types",
      topicName = "Character Data Type",
      introduction = "Single letters, symbols, and raw bytes are stored using the char data type.",
      definition = "char is a 1-byte (8-bit) integer type used to store a single character's ASCII numeric code (e.g., 'A' = 65, '0' = 48).",
      detailedExplanation = "Because char stores small integers under the hood, you can print it either as a glyph (%c) or its numeric code (%d), and convert 'a'..'z' to 'A'..'Z' or digit chars '5' - '0' == 5.",
      importantPoints = listOf(
        "Always enclose character literals in single quotes ('A'), never double quotes (\"A\").",
        "Guaranteed size: sizeof(char) == 1 byte.",
        "Notice leading space in scanf(\" %c\", &ch) skips leftover whitespace/newlines."
      ),
      syntax = "char letter = 'K';\nprintf(\"%c -> ASCII %d\\n\", letter, letter);",
      exampleSummary = "Print a character, its ASCII code, and convert lowercase to uppercase.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    char ch = 'c';\n    char upper = ch - ('a' - 'A');\n    printf(\"Lower=%c (%d), Upper=%c (%d)\\n\", ch, ch, upper, upper);\n    return 0;\n}",
      expectedOutput = "Lower=c (99), Upper=C (67)",
      lineByLineExplanation = listOf(
        CLineExplanation("ch - ('a' - 'A')", "Shifts ASCII code 99 down by 32 to uppercase 'C' (67).")
      ),
      realWorldApplications = listOf("Text parsers, binary byte buffers, serial UART communication"),
      commonErrors = listOf("Writing char c = \"A\"; (double quotes make a string pointer, not a char)"),
      practiceQuestions = listOf("Convert digit character '7' to integer 7 using '7' - '0'."),
      mcq = CLessonMcq("Which quotes delimit a character constant in C?", listOf("Double quotes \" \"", "Single quotes ' '", "Backticks ` `", "Parentheses ( )"), 1, "Single quotes represent a single character constant.")
    ),
    CLesson(
      id = "c_b_26", number = 26, level = CLevel.BEGINNER, sectionTag = "Data Types",
      topicName = "Double Data Type",
      introduction = "When scientific, financial, or engineering math requires high accuracy, C provides double.",
      definition = "double is a 64-bit IEEE-754 double-precision floating-point type accurate to ~15–16 decimal digits.",
      detailedExplanation = "By default, decimal constants like 3.14159 are double in C. Notice that while printf prints double with %f or %lf, scanf REQUIRES %lf to read a double safely.",
      importantPoints = listOf(
        "8 bytes (64 bits), ~15 significant decimal digits.",
        "Default floating-point literal type in C.",
        "Must use %lf in scanf(\"%lf\", &val) when reading doubles."
      ),
      syntax = "double pi = 3.14159265358979;\nprintf(\"%.6f\\n\", pi);",
      exampleSummary = "Compare float precision loss against crisp double precision.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    double pi = 3.141592653589;\n    printf(\"High precision: %.10f\\n\", pi);\n    return 0;\n}",
      expectedOutput = "High precision: 3.1415926536",
      lineByLineExplanation = listOf(
        CLineExplanation("double pi = ...", "Preserves full 10+ decimal digits accurately."),
        CLineExplanation("%.10f", "Displays 10 rounded digits after decimal point.")
      ),
      realWorldApplications = listOf("GPS navigation coordinates, physics simulations, banking averages"),
      commonErrors = listOf("Using %f instead of %lf inside scanf() for a double variable"),
      practiceQuestions = listOf("Compute compound balance principal * pow(1 + r, years) with double."),
      mcq = CLessonMcq("Which scanf format specifier is required to read a double variable?", listOf("%f", "%d", "%lf", "%ld"), 2, "scanf requires %lf for double (even though printf accepts %f or %lf).")
    )
  )
}
