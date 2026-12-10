package com.example.data

import com.example.model.CLesson
import com.example.model.CLessonMcq
import com.example.model.CLevel
import com.example.model.CLineExplanation

object CLessonsIntermediatePart2 {

  val lessons: List<CLesson> = listOf(
    CLesson(
      id = "c_i_18", number = 18, level = CLevel.INTERMEDIATE, sectionTag = "Functions",
      topicName = "Functions",
      introduction = "Writing an entire app inside main() quickly becomes unreadable and hard to debug.",
      definition = "A function in C is a named, reusable self-contained block of statements that performs a specific task.",
      detailedExplanation = "Functions break large problems into modular pieces (divide and conquer), eliminate duplicate code, make testing easy, and hide implementation details behind clean interfaces.",
      importantPoints = listOf(
        "Two kinds: standard library functions (printf, sqrt) and user-defined functions.",
        "Use void return type when no result needs to be sent back.",
        "Keep each function focused on one clear job."
      ),
      syntax = "return_type function_name(parameter_list) {\n    // body\n}",
      exampleSummary = "Create and invoke a reusable helper function printBanner().",
      workingProgram = "#include <stdio.h>\n\nvoid printBanner(const char *topic) {\n    printf(\"=== %s ===\\n\", topic);\n}\n\nint main(void) {\n    printBanner(\"C Functions\");\n    printBanner(\"Modular Code\");\n    return 0;\n}",
      expectedOutput = "=== C Functions ===\n=== Modular Code ===",
      lineByLineExplanation = listOf(
        CLineExplanation("void printBanner(...)", "Helper function returning nothing (void)."),
        CLineExplanation("printBanner(\"C Functions\");", "Calls the helper cleanly twice without repeating printf formatting.")
      ),
      realWorldApplications = listOf("API endpoints", "Game update/render routines", "Reusable validation helpers"),
      commonErrors = listOf("Attempting to define one C function nested inside another function (non-standard)"),
      practiceQuestions = listOf("Write a greetUser(const char *name) function and call it twice."),
      mcq = CLessonMcq("Which keyword indicates a C function does not return any value?", listOf("null", "empty", "void", "none"), 2, "void indicates no return value.")
    ),
    CLesson(
      id = "c_i_19", number = 19, level = CLevel.INTERMEDIATE, sectionTag = "Functions",
      topicName = "Function Declaration",
      introduction = "C compiles files top-to-bottom. If main() calls a function written below it, the compiler needs a forward heads-up.",
      definition = "A function declaration (prototype) informs the compiler of a function's name, return type, and parameter types before its definition appears.",
      detailedExplanation = "Prototypes let main() stay cleanly at the top of your file and allow functions in multi-file projects to call each other via .h header files with full type checking.",
      importantPoints = listOf(
        "Ends with a semicolon (;) and has no function body {}.",
        "Parameter names in prototype are optional, though helpful for clarity.",
        "Always include parameter types; int f(void) explicitly takes zero arguments."
      ),
      syntax = "int multiply(int a, int b); // Prototype",
      exampleSummary = "Declare multiply() prototype before main() and define it after main().",
      workingProgram = "#include <stdio.h>\n\nint multiply(int a, int b);\n\nint main(void) {\n    printf(\"Product = %d\\n\", multiply(6, 7));\n    return 0;\n}\n\nint multiply(int a, int b) {\n    return a * b;\n}",
      expectedOutput = "Product = 42",
      lineByLineExplanation = listOf(
        CLineExplanation("int multiply(int a, int b);", "Prototype informs compiler before main calls it."),
        CLineExplanation("int multiply(int a, int b) { ... }", "Actual implementation placed after main().")
      ),
      realWorldApplications = listOf("Public API declarations in header (.h) files"),
      commonErrors = listOf("Mismatched return or parameter types between prototype and definition"),
      practiceQuestions = listOf("Declare a prototype for double areaCircle(double r) above main() and define it below."),
      mcq = CLessonMcq("What terminates a C function declaration (prototype)?", listOf("Curly braces {}", "Colon :", "Semicolon ;", "Comma ,"), 2, "A prototype ends with a semicolon ';' because it has no body.")
    ),
    CLesson(
      id = "c_i_20", number = 20, level = CLevel.INTERMEDIATE, sectionTag = "Functions",
      topicName = "Function Definition",
      introduction = "Once declared, a function needs its actual executable statements inside a definition.",
      definition = "A function definition supplies both the function header (return type, name, parameters) and the body block containing executable statements.",
      detailedExplanation = "Variables declared inside a function definition body belong strictly to that function's call stack frame and disappear once the function returns.",
      importantPoints = listOf(
        "Every called function must be defined exactly once across linked object files.",
        "Header signature must match any earlier prototype identically.",
        "No semicolon after closing ')' in the definition header."
      ),
      syntax = "int maxOf(int a, int b) {\n    return (a > b) ? a : b;\n}",
      exampleSummary = "Define maxOf() and call it on multiple integer pairs.",
      workingProgram = "#include <stdio.h>\n\nint maxOf(int a, int b) {\n    return (a > b) ? a : b;\n}\n\nint main(void) {\n    printf(\"Max=%d\\n\", maxOf(14, 29));\n    return 0;\n}",
      expectedOutput = "Max=29",
      lineByLineExplanation = listOf(
        CLineExplanation("int maxOf(int a, int b) {", "Starts the definition header + opening brace."),
        CLineExplanation("return (a > b) ? a : b;", "Returns the larger integer to the caller.")
      ),
      realWorldApplications = listOf("Implementing modular library routines in .c files"),
      commonErrors = listOf("Accidental semicolon in definition header: int maxOf(int a, int b); { ... }"),
      practiceQuestions = listOf("Define an isEven(int n) function returning 1 for even and 0 for odd."),
      mcq = CLessonMcq("What happens if you place a semicolon directly after a function definition header int f(void); { }?", listOf("Valid C23 shorthand", "Syntax/compilation error", "Runs faster", "Turns it into inline"), 1, "A semicolon turns the header into a declaration, leaving the { } block orphaned and invalid.")
    ),
    CLesson(
      id = "c_i_21", number = 21, level = CLevel.INTERMEDIATE, sectionTag = "Functions",
      topicName = "Function Calling",
      introduction = "Defining a function does nothing until another function transfers control to it.",
      definition = "Function calling transfers program execution to the target function with specified arguments and resumes at the call site when it returns.",
      detailedExplanation = "During a call, the CPU pushes return address and arguments onto the call stack, executes the callee, places any return value in a register/slot, and pops the stack frame upon return.",
      importantPoints = listOf(
        "Arguments passed must match count and compatible types.",
        "A function can call other functions or even call itself (recursion).",
        "Return value can be stored, printed directly, or discarded."
      ),
      syntax = "int result = add(3, 5);",
      exampleSummary = "Chain function calls where computeNet() invokes calcTax().",
      workingProgram = "#include <stdio.h>\n\ndouble calcTax(double amt) { return amt * 0.10; }\ndouble computeTotal(double price) { return price + calcTax(price); }\n\nint main(void) {\n    printf(\"Total = %.2f\\n\", computeTotal(250.0));\n    return 0;\n}",
      expectedOutput = "Total = 275.00",
      lineByLineExplanation = listOf(
        CLineExplanation("computeTotal(250.0)", "Transfers control from main() to computeTotal()."),
        CLineExplanation("calcTax(price)", "Calls helper inside computeTotal() and adds its return value.")
      ),
      realWorldApplications = listOf("Layered business calculations", "Pipeline data transformations"),
      commonErrors = listOf("Forgetting parentheses when calling zero-arg function: greet; instead of greet();"),
      practiceQuestions = listOf("Call computeTotal() for three prices and sum the results."),
      mcq = CLessonMcq("Writing myFunc; without parentheses inside main() does what?", listOf("Calls myFunc with zero args", "Evaluates function address without calling it", "Clears stack", "Forces inline"), 1, "Without (), the function name evaluates to its pointer address and never runs.")
    ),
    CLesson(
      id = "c_i_22", number = 22, level = CLevel.INTERMEDIATE, sectionTag = "Functions",
      topicName = "Function Arguments",
      introduction = "Parameters let one function work flexibly across unlimited inputs instead of hardcoded numbers.",
      definition = "Actual arguments are the concrete values passed at the call site; formal parameters are the receiving variables in the function header.",
      detailedExplanation = "Formal parameters behave as initialized local variables inside the callee. Arguments are matched strictly by left-to-right positional order.",
      importantPoints = listOf(
        "Formal parameter names live only inside the callee scope.",
        "Number and order of actual arguments must match the declaration.",
        "Expressions like f(x + 1, 10) evaluate completely before f begins."
      ),
      syntax = "void printPower(int base, int exp); // formal parameters",
      exampleSummary = "Demonstrate formal parameters receiving arithmetic argument expressions.",
      workingProgram = "#include <stdio.h>\n\nint rectPerimeter(int len, int wid) {\n    return 2 * (len + wid);\n}\n\nint main(void) {\n    int x = 6, y = 4;\n    printf(\"Perimeter = %d\\n\", rectPerimeter(x + 2, y));\n    return 0;\n}",
      expectedOutput = "Perimeter = 24",
      lineByLineExplanation = listOf(
        CLineExplanation("x + 2, y", "Actual arguments evaluate to 8 and 4 before passing."),
        CLineExplanation("int len, int wid", "Formal parameters receive copies 8 and 4.")
      ),
      realWorldApplications = listOf("Configurable mathematical and formatting helpers"),
      commonErrors = listOf("Swapping argument positions when both have same type (e.g. width vs height)"),
      practiceQuestions = listOf("Write a function taking 3 float marks and printing their average."),
      mcq = CLessonMcq("Which term describes the variables listed in the function header definition?", listOf("Actual arguments", "Formal parameters", "Global variables", "Macros"), 1, "Variables declared in the function signature are formal parameters.")
    ),
    CLesson(
      id = "c_i_23", number = 23, level = CLevel.INTERMEDIATE, sectionTag = "Functions",
      topicName = "Return Values",
      introduction = "Helper functions compute answers and hand them cleanly back to callers via return.",
      definition = "The return statement terminates the current function immediately and optionally passes a value matching its return type to the caller.",
      detailedExplanation = "A non-void function should guarantee a return statement on every execution path. Guard clauses (early returns on edge cases) make C code cleaner by reducing deep nesting.",
      importantPoints = listOf(
        "Early return exits the function immediately.",
        "Only one direct value can be returned (use pointers or structs for multiple outputs).",
        "Implicitly converts returned expression to declared return type."
      ),
      syntax = "if (b == 0) return -1;\nreturn a / b;",
      exampleSummary = "Use a guard clause and return integer status/result cleanly.",
      workingProgram = "#include <stdio.h>\n\nint safeDivide(int a, int b) {\n    if (b == 0) return -1;\n    return a / b;\n}\n\nint main(void) {\n    printf(\"20/4=%d | 20/0=%d\\n\", safeDivide(20, 4), safeDivide(20, 0));\n    return 0;\n}",
      expectedOutput = "20/4=5 | 20/0=-1",
      lineByLineExplanation = listOf(
        CLineExplanation("if (b == 0) return -1;", "Early return safely avoids divide-by-zero."),
        CLineExplanation("return a / b;", "Returns integer quotient when b != 0.")
      ),
      realWorldApplications = listOf("Error codes", "Boolean predicate checks", "Search index results"),
      commonErrors = listOf("Reaching end of a non-void function without returning a value"),
      practiceQuestions = listOf("Write signOf(int x) returning 1, 0, or -1 using early returns."),
      mcq = CLessonMcq("What happens immediately when a return statement executes inside a function?", listOf("Skips only current loop", "Exits the function and sends value back to caller", "Terminates entire OS process", "Repeats function"), 1, "return immediately ends the enclosing function (only main's return exits the program).")
    ),
    CLesson(
      id = "c_i_24", number = 24, level = CLevel.INTERMEDIATE, sectionTag = "Functions",
      topicName = "Call by Value",
      introduction = "Why didn't x inside main() change when my helper function wrote a = a + 10?",
      definition = "Call by value copies each argument's value into the function's parameter variables, isolating the caller's original variables from modification.",
      detailedExplanation = "By default, every scalar argument (int, double, char, struct) in C is passed by value. To let a function modify a caller's variable, pass its address (&x) into a pointer parameter (call by address).",
      importantPoints = listOf(
        "Modifications to parameters inside callee do NOT affect caller variables.",
        "Protects caller data against accidental side effects.",
        "Arrays decay to pointers when passed, allowing element modification."
      ),
      syntax = "void triple(int v) { v *= 3; } // Only local copy changes",
      exampleSummary = "Verify that changing a value parameter does not modify the caller's variable.",
      workingProgram = "#include <stdio.h>\n\nvoid modifyCopy(int n) {\n    n = n + 50;\n    printf(\"Inside function: %d\\n\", n);\n}\n\nint main(void) {\n    int score = 10;\n    modifyCopy(score);\n    printf(\"In main: %d\\n\", score);\n    return 0;\n}",
      expectedOutput = "Inside function: 60\nIn main: 10",
      lineByLineExplanation = listOf(
        CLineExplanation("modifyCopy(score);", "Sends a copy (10) to parameter n."),
        CLineExplanation("In main: 10", "Proves score itself stayed untouched.")
      ),
      realWorldApplications = listOf("Pure mathematical functions that must not corrupt caller inputs"),
      commonErrors = listOf("Writing void swap(int a, int b) by value and wondering why caller ints never swapped"),
      practiceQuestions = listOf("Modify the example to accept int *n so main's score changes to 60."),
      mcq = CLessonMcq("In C's default call by value mechanism, what does a function receive for an int argument?", listOf("Direct reference to caller memory", "An independent copy of the int value", "Global pointer", "Static alias"), 1, "Call by value always copies the value into a separate local parameter.")
    ),
    CLesson(
      id = "c_i_25", number = 25, level = CLevel.INTERMEDIATE, sectionTag = "Functions",
      topicName = "Recursion",
      introduction = "Many natural structures—trees, factorials, folder paths, divide-and-conquer—shrink cleanly into smaller copies of themselves.",
      definition = "Recursion is a technique where a function calls itself directly or indirectly until reaching a terminating base case.",
      detailedExplanation = "Every valid recursive function requires two parts: (1) a base case that returns directly without further self-calls, and (2) a recursive step that moves closer to the base case. Each call adds a stack frame.",
      importantPoints = listOf(
        "Missing or unreachable base cases cause stack overflow crashes.",
        "Great for trees, backtracking, quicksort, mergesort, and DFS.",
        "Simple counting tasks can also be written iteratively with less stack memory."
      ),
      syntax = "int fact(int n) {\n    if (n <= 1) return 1; // Base case\n    return n * fact(n - 1); // Recursive step\n}",
      exampleSummary = "Compute factorial of 6 recursively and trace the base case.",
      workingProgram = "#include <stdio.h>\n\nlong long fact(int n) {\n    if (n <= 1) return 1;\n    return n * fact(n - 1);\n}\n\nint main(void) {\n    printf(\"6! = %lld\\n\", fact(6));\n    return 0;\n}",
      expectedOutput = "6! = 720",
      lineByLineExplanation = listOf(
        CLineExplanation("if (n <= 1) return 1;", "Terminates recursion safely at 1."),
        CLineExplanation("n * fact(n - 1)", "Reduces problem size by 1 each call.")
      ),
      realWorldApplications = listOf("Binary tree & directory traversal", "JSON/XML parsers", "Merge Sort & Quick Sort"),
      commonErrors = listOf("Forgetting base case or recursing with unchanged n (infinite recursion)"),
      practiceQuestions = listOf("Write a recursive sumTo(int n) function returning 1 + 2 + ... + n."),
      mcq = CLessonMcq("Which component prevents infinite self-calls in a recursive function?", listOf("Static variable", "Base case", "Continue statement", "Preprocessor"), 1, "The base case stops further recursive calls.")
    ),
    CLesson(
      id = "c_i_26", number = 26, level = CLevel.INTERMEDIATE, sectionTag = "Storage Classes",
      topicName = "Storage Classes",
      introduction = "Variables differ not just in type, but in where they live in memory, who can see them, and how long they survive.",
      definition = "A storage class specifier in C determines a variable's storage duration (lifetime), scope (visibility), and linkage across source files.",
      detailedExplanation = "C defines four storage classes: auto (default stack locals), static (persists across calls / internal file linkage), extern (shares globals across files), and register (CPU register optimization hint).",
      importantPoints = listOf(
        "Four keywords: auto, static, extern, register.",
        "Affects default initial value: auto/register start as garbage; static/extern default to 0.",
        "Determines whether variable sits in stack, data/BSS segment, or register."
      ),
      syntax = "static int counter = 0;\nextern int globalConfig;",
      exampleSummary = "Contrast default stack auto behavior with zero-initialized static duration.",
      workingProgram = "#include <stdio.h>\n\nint gVal; // external/static duration -> defaults to 0\n\nint main(void) {\n    static int sVal; // defaults to 0\n    int localVal = 25;\n    printf(\"gVal=%d sVal=%d localVal=%d\\n\", gVal, sVal, localVal);\n    return 0;\n}",
      expectedOutput = "gVal=0 sVal=0 localVal=25",
      lineByLineExplanation = listOf(
        CLineExplanation("int gVal;", "File-scope variable auto-initialized to 0."),
        CLineExplanation("static int sVal;", "Static local auto-initialized to 0.")
      ),
      realWorldApplications = listOf("Encapsulating module-private state", "Persistent counters across calls"),
      commonErrors = listOf("Assuming normal local variables default to 0 like static ones do"),
      practiceQuestions = listOf("List the 4 C storage class keywords and their default initial values."),
      mcq = CLessonMcq("Which of the following is NOT one of C's four storage class keywords?", listOf("auto", "static", "extern", "volatile"), 3, "volatile is a type qualifier, not a storage class (the four are auto, static, extern, register).")
    ),
    CLesson(
      id = "c_i_27", number = 27, level = CLevel.INTERMEDIATE, sectionTag = "Storage Classes",
      topicName = "Automatic Variables",
      introduction = "Every standard local variable you declare inside a function or loop is automatic by default.",
      definition = "Automatic variables (auto) are created on the stack when their enclosing block begins and automatically destroyed when the block exits.",
      detailedExplanation = "Writing 'auto int x = 5;' means the exact same thing as 'int x = 5;' inside a function. Because stack memory gets reused constantly, uninitialized auto variables contain leftover garbage values.",
      importantPoints = listOf(
        "Default storage class for all local variables inside blocks/functions.",
        "Destroyed automatically on block exit.",
        "Always initialize local variables explicitly before reading."
      ),
      syntax = "void f(void) {\n    int temp = 0; // implicitly auto\n}",
      exampleSummary = "Demonstrate fresh automatic variable creation per function call.",
      workingProgram = "#include <stdio.h>\n\nvoid resetEachCall(void) {\n    int x = 1; // automatic variable\n    x++;\n    printf(\"x = %d\\n\", x);\n}\n\nint main(void) {\n    resetEachCall();\n    resetEachCall();\n    return 0;\n}",
      expectedOutput = "x = 2\nx = 2",
      lineByLineExplanation = listOf(
        CLineExplanation("int x = 1;", "Recreated fresh every time resetEachCall starts."),
        CLineExplanation("Output x = 2 twice", "Previous stack value disappears when call returns.")
      ),
      realWorldApplications = listOf("Loop indices, temporary intermediate results, recursion stack frames"),
      commonErrors = listOf("Returning the address (&x) of an automatic local variable from a function"),
      practiceQuestions = listOf("Test declaring an inner block { int k = 9; } inside main()."),
      mcq = CLessonMcq("What is the default initial value of an uninitialized automatic local variable?", listOf("0", "-1", "Indeterminate garbage value", "NULL"), 2, "Uninitialized auto variables contain whatever garbage data already sat on the stack.")
    ),
    CLesson(
      id = "c_i_28", number = 28, level = CLevel.INTERMEDIATE, sectionTag = "Storage Classes",
      topicName = "Static Variables",
      introduction = "Sometimes a function needs to remember how many times it has run without using a public global variable.",
      definition = "A static variable allocates storage once for the entire program lifetime and initializes at most once.",
      detailedExplanation = "Inside a function, static preserves its value across multiple calls while remaining hidden to other functions. At file level, static restricts global/function visibility strictly to that .c file (private linkage).",
      importantPoints = listOf(
        "Static local retains value between function invocations.",
        "Static global/function is hidden from other source files.",
        "Automatically initialized to 0 if no initializer is provided."
      ),
      syntax = "void track(void) {\n    static int calls = 0;\n    calls++;\n}",
      exampleSummary = "Generate sequential unique IDs across calls using a static local counter.",
      workingProgram = "#include <stdio.h>\n\nint nextId(void) {\n    static int id = 100;\n    return ++id;\n}\n\nint main(void) {\n    printf(\"IDs: %d %d %d\\n\", nextId(), nextId(), nextId());\n    return 0;\n}",
      expectedOutput = "IDs: 101 102 103",
      lineByLineExplanation = listOf(
        CLineExplanation("static int id = 100;", "Initialized once at startup, not reset per call."),
        CLineExplanation("return ++id;", "Increments and returns persisted value each invocation.")
      ),
      realWorldApplications = listOf("ID generators", "Call-count/rate trackers", "Private module helper functions"),
      commonErrors = listOf("Assuming static local resets on next call or is thread-safe without synchronization"),
      practiceQuestions = listOf("Track a running sum inside accumulate(int x) using a static variable."),
      mcq = CLessonMcq("How many times is static int count = 5; inside a function initialized when called 10 times?", listOf("10 times", "0 times", "1 time", "2 times"), 2, "Static locals are initialized once prior to first use and keep state across calls.")
    ),
    CLesson(
      id = "c_i_29", number = 29, level = CLevel.INTERMEDIATE, sectionTag = "Storage Classes",
      topicName = "External Variables",
      introduction = "Large C programs span multiple .c source files that occasionally need shared global state.",
      definition = "External variables (extern) have global lifetime and external linkage, letting another file reference a global variable without re-defining storage.",
      detailedExplanation = "Declaring 'extern int total;' tells the compiler that 'total' is defined elsewhere (in this file below or in another linked .c file), preventing duplicate-symbol linker errors.",
      importantPoints = listOf(
        "extern declares visibility without allocating new memory.",
        "Actual variable definition (e.g., int total = 0;) must exist in exactly one place.",
        "Useful for cross-file configuration flags; minimize mutable globals for clean code."
      ),
      syntax = "extern int sharedLimit; // Declaration\nint sharedLimit = 100;  // Definition",
      exampleSummary = "Declare a variable above main() via extern before its global definition below.",
      workingProgram = "#include <stdio.h>\n\nextern int maxUsers;\n\nint main(void) {\n    printf(\"Max users allowed: %d\\n\", maxUsers);\n    return 0;\n}\n\nint maxUsers = 250;",
      expectedOutput = "Max users allowed: 250",
      lineByLineExplanation = listOf(
        CLineExplanation("extern int maxUsers;", "Informs main() of global variable defined later."),
        CLineExplanation("int maxUsers = 250;", "Allocates storage and initializes value.")
      ),
      realWorldApplications = listOf("errno and global runtime tables across multi-file libraries"),
      commonErrors = listOf("Writing 'extern int x = 5;' inside two files causing multiple-definition errors"),
      practiceQuestions = listOf("Test moving int maxUsers = 250; after main() with and without extern."),
      mcq = CLessonMcq("What does extern int score; do?", listOf("Allocates stack memory", "Declares an existing global variable defined elsewhere", "Creates a private file variable", "Locks value as constant"), 1, "extern gives visibility to a global defined in another place or file without reallocating it.")
    ),
    CLesson(
      id = "c_i_30", number = 30, level = CLevel.INTERMEDIATE, sectionTag = "Storage Classes",
      topicName = "Register Variables",
      introduction = "Tight inner loops execute faster when loop counters live directly inside CPU registers rather than RAM.",
      definition = "The register keyword advises the compiler to store a frequently accessed local variable in a fast CPU register.",
      detailedExplanation = "Modern GCC/Clang compilers automatically perform register allocation far better than manual hints, so register is rarely needed today—with one strict rule: you CANNOT apply address-of (&x) to a register variable.",
      importantPoints = listOf(
        "Applies only to local variables or parameters (never globals).",
        "Taking the address (&r) of a register variable is a compile-time error.",
        "Acts as a hint—compiler may ignore it if CPU registers are full."
      ),
      syntax = "register int i;",
      exampleSummary = "Use a register loop variable to sum numbers quickly without taking its address.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    register int i;\n    int sum = 0;\n    for (i = 1; i <= 10; i++) sum += i;\n    printf(\"Sum = %d\\n\", sum);\n    return 0;\n}",
      expectedOutput = "Sum = 55",
      lineByLineExplanation = listOf(
        CLineExplanation("register int i;", "Requests fast register placement for loop counter i."),
        CLineExplanation("sum += i;", "Accesses value cleanly without taking &i.")
      ),
      realWorldApplications = listOf("Legacy embedded microcontroller hot loops"),
      commonErrors = listOf("Trying to write scanf(\"%d\", &r) or printf(\"%p\", &r) on a register variable"),
      practiceQuestions = listOf("Remember why &var fails on register variables in C."),
      mcq = CLessonMcq("Which operation is strictly forbidden on a register variable in C?", listOf("Incrementing with ++", "Comparing with ==", "Taking its memory address with &", "Using it in a for loop"), 2, "Because register variables may not reside in addressable RAM, '&' is illegal on them.")
    ),
    CLesson(
      id = "c_i_31", number = 31, level = CLevel.INTERMEDIATE, sectionTag = "Scope & Lifetime",
      topicName = "Scope of Variables",
      introduction = "Having a local variable named 'i' inside ten functions doesn't cause naming conflicts thanks to scope.",
      definition = "Scope is the region of source code within which an identifier (variable or function name) is visible and can be accessed.",
      detailedExplanation = "C supports block scope (inside { ... }), function scope (goto labels), function prototype scope, and file/global scope (outside all functions). Inner blocks can shadow outer names.",
      importantPoints = listOf(
        "Block scope runs from declaration until closing '}'.",
        "File scope globals are visible from declaration down to end of file.",
        "Variable shadowing hides an outer variable temporarily inside an inner block."
      ),
      syntax = "int g = 10; // File scope\nvoid f() { int x = 5; /* Block scope */ }",
      exampleSummary = "Show block scope visibility vs file-scope visibility.",
      workingProgram = "#include <stdio.h>\n\nint globalX = 100;\n\nint main(void) {\n    int outer = 20;\n    {\n        int outer = 50; // shadows outer\n        printf(\"Inner outer=%d global=%d\\n\", outer, globalX);\n    }\n    printf(\"Main outer=%d global=%d\\n\", outer, globalX);\n    return 0;\n}",
      expectedOutput = "Inner outer=50 global=100\nMain outer=20 global=100",
      lineByLineExplanation = listOf(
        CLineExplanation("int outer = 50;", "Shadows main's outer inside the inner { } block only."),
        CLineExplanation("Main outer=20", "Once inner block closes, original outer is visible again.")
      ),
      realWorldApplications = listOf("Preventing name collisions across modules and loops"),
      commonErrors = listOf("Trying to read an if-block variable outside its closing '}'"),
      practiceQuestions = listOf("Compile and trace shadowing with -Wshadow awareness."),
      mcq = CLessonMcq("What is the scope of a variable declared inside an if { ... } block?", listOf("Entire file", "From declaration until the closing '}' of that if block", "Entire program forever", "Only current function return"), 1, "Any variable declared inside { ... } has block scope ending at its closing brace.")
    ),
    CLesson(
      id = "c_i_32", number = 32, level = CLevel.INTERMEDIATE, sectionTag = "Scope & Lifetime",
      topicName = "Lifetime of Variables",
      introduction = "A static local variable can only be seen inside one function—yet its memory stays alive all program long!",
      definition = "Lifetime (storage duration) is how long a variable's allocated memory remains valid and holds data during execution.",
      detailedExplanation = "Automatic variables have automatic lifetime (live only while block executes). Static and global variables have static lifetime (startup to termination). malloc() memory has dynamic lifetime (until free()).",
      importantPoints = listOf(
        "Scope (WHERE visible) != Lifetime (HOW LONG it lives).",
        "Automatic: exists during block run.",
        "Static: exists entire execution; Dynamic: malloc() to free()."
      ),
      syntax = "int* heapInt = malloc(sizeof(int)); // Dynamic lifetime until free()",
      exampleSummary = "Compare automatic block lifetime vs static lifetime across calls.",
      workingProgram = "#include <stdio.h>\n\nvoid demo(void) {\n    int temp = 0;\n    static int persisted = 0;\n    temp++; persisted++;\n    printf(\"temp=%d persisted=%d\\n\", temp, persisted);\n}\n\nint main(void) {\n    demo(); demo();\n    return 0;\n}",
      expectedOutput = "temp=1 persisted=1\ntemp=1 persisted=2",
      lineByLineExplanation = listOf(
        CLineExplanation("int temp = 0;", "Destroyed after call 1; recreated fresh at call 2."),
        CLineExplanation("static int persisted = 0;", "Block-scoped, yet lives across all calls.")
      ),
      realWorldApplications = listOf("Managing heap vs stack resource lifetimes cleanly"),
      commonErrors = listOf("Dangling pointers referencing automatic variables after function returns"),
      practiceQuestions = listOf("Explain the difference between scope and lifetime for a static local variable."),
      mcq = CLessonMcq("What defines the lifetime of dynamically allocated memory created with malloc()?", listOf("Until end of current loop", "Until function returns", "From malloc() until free() or program exit", "Only 1 millisecond"), 2, "Heap allocations persist dynamically until explicitly released via free().")
    )
  )
}
