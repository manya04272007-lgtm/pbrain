package com.example.data

import com.example.model.CLesson
import com.example.model.CLessonMcq
import com.example.model.CLevel
import com.example.model.CLineExplanation

object CLessonsAdvancedPart1 {

  val lessons: List<CLesson> = listOf(
    CLesson(
      id = "c_a_01", number = 1, level = CLevel.ADVANCED, sectionTag = "Pointers",
      topicName = "Pointers",
      introduction = "Pointers are the superpower that makes C ideal for operating systems, dynamic data structures, and direct hardware access.",
      definition = "A pointer is a variable that stores the memory address of another variable or function rather than a direct data value.",
      detailedExplanation = "Two unary operators power pointers: '&' (address-of) obtains a variable's RAM location, and '*' (dereference) reads or modifies the value stored at that address. Pointers allow functions to mutate caller variables and manage heap memory.",
      importantPoints = listOf(
        "&x returns the memory address of variable x.",
        "*ptr accesses the value stored at address ptr.",
        "Format specifier %p prints pointer addresses (cast pointer to (void *))."
      ),
      syntax = "int x = 42;\nint *p = &x;\n*p = 99; // changes x to 99",
      exampleSummary = "Store an integer's address in a pointer and modify the integer indirectly.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int score = 70;\n    int *ptr = &score;\n    printf(\"Before: %d | *ptr=%d\\n\", score, *ptr);\n    *ptr = 95;\n    printf(\"After: %d\\n\", score);\n    return 0;\n}",
      expectedOutput = "Before: 70 | *ptr=70\nAfter: 95",
      lineByLineExplanation = listOf(
        CLineExplanation("int *ptr = &score;", "Stores memory address of score inside ptr."),
        CLineExplanation("*ptr = 95;", "Dereferences ptr to write 95 straight into score's memory slot.")
      ),
      realWorldApplications = listOf("Linked lists & binary trees", "Swap / out-parameter functions", "Hardware MMIO registers"),
      commonErrors = listOf("Dereferencing an uninitialized pointer (wild pointer crash)"),
      practiceQuestions = listOf("Declare a double d = 2.5, point double *pd = &d, and double d via *pd."),
      mcq = CLessonMcq("Which operator retrieves the memory address of a variable?", listOf("*", "&", "->", "::"), 1, "The unary address-of operator '&' returns the variable's RAM address.")
    ),
    CLesson(
      id = "c_a_02", number = 2, level = CLevel.ADVANCED, sectionTag = "Pointers",
      topicName = "Pointer Declaration",
      introduction = "Every pointer variable has a target type so the compiler knows how many bytes to read on dereference.",
      definition = "Pointer declaration specifies the pointed-to data type followed by an asterisk (*) and identifier name.",
      detailedExplanation = "On a 64-bit system, int*, char*, and double* all occupy the same 8 bytes to store an address, yet their base type matters: dereferencing int* reads 4 bytes while char* reads 1 byte.",
      importantPoints = listOf(
        "int *p, q; declares p as int* and q as plain int! Put * on each pointer variable.",
        "All typed pointers share identical pointer size on a given CPU architecture (typically 4 or 8 bytes).",
        "Initialize pointers immediately upon declaration (either &var or NULL)."
      ),
      syntax = "int *ip = NULL;\nchar *cp = NULL;\ndouble *dp = NULL;",
      exampleSummary = "Declare pointers of different types and compare their sizes.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int *ip = NULL;\n    char *cp = NULL;\n    printf(\"Equal pointer width? %s\\n\", sizeof(ip) == sizeof(cp) ? \"YES\" : \"NO\");\n    return 0;\n}",
      expectedOutput = "Equal pointer width? YES",
      lineByLineExplanation = listOf(
        CLineExplanation("int *ip = NULL; char *cp = NULL;", "Safe declarations initialized to NULL."),
        CLineExplanation("sizeof(ip) == sizeof(cp)", "All data pointers store addresses of identical bit width.")
      ),
      realWorldApplications = listOf("Typed buffer manipulation in network & file parsers"),
      commonErrors = listOf("Writing int* a, b; expecting b to also be a pointer (b is just an int)"),
      practiceQuestions = listOf("Declare two float pointers safely in one or two statements."),
      mcq = CLessonMcq("In the statement int *a, b; what is the data type of b?", listOf("int *", "int", "void *", "Compile error"), 1, "The '*' binds to 'a' only; b is a regular int.")
    ),
    CLesson(
      id = "c_a_03", number = 3, level = CLevel.ADVANCED, sectionTag = "Pointers",
      topicName = "Pointer Initialization",
      introduction = "An uninitialized pointer points to random garbage memory and causes instant segmentation faults if dereferenced.",
      definition = "Pointer initialization assigns a valid address (&variable, array base, malloc() result) or NULL at the moment of declaration.",
      detailedExplanation = "Never leave a pointer dangling or uninitialized. Assigning NULL clearly marks an empty/unassigned pointer so an 'if (p != NULL)' check prevents crashes before dereferencing.",
      importantPoints = listOf(
        "Valid initializers: &existingVar, arrayName, heap pointer from malloc/calloc, or NULL.",
        "Types on both sides must match (don't point an int* at a float).",
        "Reset freed pointers back to NULL immediately."
      ),
      syntax = "int val = 10;\nint *p = &val;",
      exampleSummary = "Safely guard against dereferencing an initially NULL pointer before assigning &val.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int n = 55;\n    int *p = NULL;\n    if (!p) printf(\"Pointer is NULL\\n\");\n    p = &n;\n    if (p) printf(\"Now points to %d\\n\", *p);\n    return 0;\n}",
      expectedOutput = "Pointer is NULL\nNow points to 55",
      lineByLineExplanation = listOf(
        CLineExplanation("int *p = NULL;", "Avoids wild garbage address."),
        CLineExplanation("p = &n;", "Binds pointer to valid variable n before dereferencing.")
      ),
      realWorldApplications = listOf("Optional struct fields and defensive kernel C APIs"),
      commonErrors = listOf("Dereferencing *p right after int *p; without initializing p"),
      practiceQuestions = listOf("Write a safe helper that checks if (p != NULL) before printing *p."),
      mcq = CLessonMcq("What is the safest initial value for a pointer that does not yet point to any object?", listOf("0xFFFF", "1", "NULL", "Leave uninitialized"), 2, "Initializing unused pointers to NULL prevents wild pointer bugs.")
    ),
    CLesson(
      id = "c_a_04", number = 4, level = CLevel.ADVANCED, sectionTag = "Pointers",
      topicName = "Pointer Arithmetic",
      introduction = "Incrementing a pointer p++ does NOT add 1 byte—it steps smoothly to the NEXT element!",
      definition = "Pointer arithmetic scales integer additions/subtractions by sizeof(*ptr), and allows subtracting two pointers into the same array to get element distance.",
      detailedExplanation = "If ptr is an int* (4-byte int) at address 1000, ptr + 1 equals 1004, not 1001. Supported operations: p + k, p - k, p++, p--, and p2 - p1 within the same array. Adding or multiplying two pointers (p1 + p2) is illegal.",
      importantPoints = listOf(
        "ptr + 1 advances by sizeof(*ptr) bytes.",
        "p2 - p1 returns ptrdiff_t element count between elements (%td format specifier).",
        "Comparisons (<, >, ==) are valid for pointers inside the same array."
      ),
      syntax = "int *p = arr;\np++; // points to arr[1]",
      exampleSummary = "Step across an int array via pointer increments and measure pointer distance.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int arr[] = {10, 20, 30, 40};\n    int *start = arr, *end = &arr[3];\n    printf(\"Count between=%td | *(&arr[0]+2)=%d\\n\", end - start, *(start + 2));\n    return 0;\n}",
      expectedOutput = "Count between=3 | *(&arr[0]+2)=30",
      lineByLineExplanation = listOf(
        CLineExplanation("end - start", "Returns 3 elements apart cleanly regardless of sizeof(int)."),
        CLineExplanation("*(start + 2)", "Steps forward 2 ints to read arr[2] = 30.")
      ),
      realWorldApplications = listOf("String scanning", "Custom allocators and buffer iterators"),
      commonErrors = listOf("Advancing pointer beyond one-past-the-end and dereferencing"),
      practiceQuestions = listOf("Use while (p < arr + 4) to print all elements using *p++."),
      mcq = CLessonMcq("If short *p points to address 2000 and sizeof(short) is 2, what address is p + 3?", listOf("2003", "2006", "2012", "2001"), 1, "Pointer arithmetic advances by 3 * sizeof(short) = 6 bytes -> 2006.")
    ),
    CLesson(
      id = "c_a_05", number = 5, level = CLevel.ADVANCED, sectionTag = "Pointers",
      topicName = "Pointer to Pointer",
      introduction = "What if a function needs to change WHICH heap buffer or linked-list head a caller's pointer points to?",
      definition = "A pointer to a pointer (double pointer, T **) stores the memory address of another pointer variable.",
      detailedExplanation = "Single dereference *pp accesses the inner pointer; double dereference **pp reaches the underlying data value. Double pointers are essential for modifying head pointers in linked lists or representing dynamic 2D arrays.",
      importantPoints = listOf(
        "Declaration uses two asterisks: int **pp = &p;",
        "*pp gives pointer p; **pp gives the target int value.",
        "Used whenever a callee reassigns caller's pointer."
      ),
      syntax = "int x = 10, *p = &x, **pp = &p;",
      exampleSummary = "Update a variable through a double pointer **pp.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int val = 10;\n    int *p = &val;\n    int **pp = &p;\n    **pp = 88;\n    printf(\"val=%d *p=%d **pp=%d\\n\", val, *p, **pp);\n    return 0;\n}",
      expectedOutput = "val=88 *p=88 **pp=88",
      lineByLineExplanation = listOf(
        CLineExplanation("int **pp = &p;", "pp stores the address of pointer variable p."),
        CLineExplanation("**pp = 88;", "Follows pp -> p -> val and writes 88.")
      ),
      realWorldApplications = listOf("Linked list head insertion via push(&head, val)", "Command-line char **argv arrays"),
      commonErrors = listOf("Writing *pp = 88 when forgetting the second '*'"),
      practiceQuestions = listOf("Write void allocInt(int **pp, int v) that allocates an int on the heap for caller."),
      mcq = CLessonMcq("Given int x = 5, *p = &x, **q = &p; which expression equals 5?", listOf("q", "*q", "**q", "&q"), 2, "Double dereference **q follows q -> p -> x to retrieve 5.")
    ),
    CLesson(
      id = "c_a_06", number = 6, level = CLevel.ADVANCED, sectionTag = "Pointers",
      topicName = "Pointers and Arrays",
      introduction = "In C, arrays and pointers share an extraordinarily close relationship.",
      definition = "In almost all expressions, an array name automatically decays into a constant pointer to its first element (&arr[0]).",
      detailedExplanation = "Because arr acts like &arr[0], arr[i] is defined identically by the C standard as *(arr + i). However, an array is NOT identical to a pointer variable: sizeof(arr) returns total bytes while sizeof(ptr) returns pointer size, and you cannot reassign arr = otherPtr.",
      importantPoints = listOf(
        "arr == &arr[0] in value expressions.",
        "arr[i] is syntactic sugar for *(arr + i).",
        "Array names cannot be incremented (arr++ fails to compile)."
      ),
      syntax = "int *p = arr; // identical to &arr[0]\nprintf(\"%d\", *(p + 2));",
      exampleSummary = "Access array elements interchangeably with array syntax and pointer syntax.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int a[3] = {10, 20, 30};\n    int *p = a;\n    printf(\"a[1]=%d *(a+1)=%d p[1]=%d *(p+1)=%d\\n\", a[1], *(a + 1), p[1], *(p + 1));\n    return 0;\n}",
      expectedOutput = "a[1]=20 *(a+1)=20 p[1]=20 *(p+1)=20",
      lineByLineExplanation = listOf(
        CLineExplanation("int *p = a;", "Array a decays to pointer to a[0]."),
        CLineExplanation("*(a + 1), p[1]", "Both index 1 element past base address cleanly.")
      ),
      realWorldApplications = listOf("Zero-copy sub-array slicing &a[offset]", "Fast buffer processing"),
      commonErrors = listOf("Confusing sizeof(arr) with sizeof(ptr) inside a function where arr decayed to pointer"),
      practiceQuestions = listOf("Print reverse of a 5-element array using only a pointer moving from &a[4] down to a."),
      mcq = CLessonMcq("Which expression is always equivalent to arr[i] in C?", listOf("&arr + i", "*(arr + i)", "*arr + i", "arr + *i"), 1, "By C standard definition, arr[i] evaluates identically to *(arr + i).")
    ),
    CLesson(
      id = "c_a_07", number = 7, level = CLevel.ADVANCED, sectionTag = "Pointers",
      topicName = "Pointers and Functions",
      introduction = "Passing addresses into functions overcomes call-by-value limits cleanly.",
      definition = "Passing pointers to functions enables Call by Address (modifying caller variables, returning multiple results) and passing large structs without copying.",
      detailedExplanation = "By passing &x and &y to swap(int *a, int *b), the function updates caller memory directly. Use const pointers (const Struct *s) when passing large structs read-only.",
      importantPoints = listOf(
        "Call by address lets a function update multiple caller outputs.",
        "Use const T *p for read-only pointer parameters.",
        "Always guard pointer parameters against NULL when appropriate."
      ),
      syntax = "void minMax(const int a[], int n, int *outMin, int *outMax);",
      exampleSummary = "Return both minimum and maximum values from one function using pointer outputs.",
      workingProgram = "#include <stdio.h>\n\nvoid minMax(const int a[], int n, int *mn, int *mx) {\n    *mn = *mx = a[0];\n    for (int i = 1; i < n; i++) {\n        if (a[i] < *mn) *mn = a[i];\n        if (a[i] > *mx) *mx = a[i];\n    }\n}\n\nint main(void) {\n    int v[] = {18, 4, 29, 9}, low, high;\n    minMax(v, 4, &low, &high);\n    printf(\"Min=%d Max=%d\\n\", low, high);\n    return 0;\n}",
      expectedOutput = "Min=4 Max=29",
      lineByLineExplanation = listOf(
        CLineExplanation("minMax(v, 4, &low, &high);", "Passes addresses of low and high for direct update."),
        CLineExplanation("*mn = *mx = a[0];", "Writes both outputs back to caller variables.")
      ),
      realWorldApplications = listOf("C standard library scanf/strtol out-parameters", "Multi-return parsers"),
      commonErrors = listOf("Forgetting '&' when calling a pointer-parameter function with a scalar variable"),
      practiceQuestions = listOf("Write void divideRem(int a, int b, int *q, int *r) returning quotient and remainder."),
      mcq = CLessonMcq("Why is passing const BigStruct *p faster than passing BigStruct s by value?", listOf("Compiles to assembly", "Copies only an 8-byte pointer address instead of the entire struct", "Uses CPU cache disable", "Skips type checking"), 1, "Pointer parameters avoid expensive full-struct memory copies.")
    ),
    CLesson(
      id = "c_a_08", number = 8, level = CLevel.ADVANCED, sectionTag = "Pointers",
      topicName = "Function Pointers",
      introduction = "Just like data lives at an address in RAM, executable functions live at code addresses too!",
      definition = "A function pointer stores the address of a function with a matching signature and invokes it dynamically at runtime.",
      detailedExplanation = "Function pointers enable callbacks, event handlers, jump tables, and generic algorithms like <stdlib.h> qsort(), where you pass a comparator function pointer.",
      importantPoints = listOf(
        "Parentheses around (*fp) are mandatory: int (*fp)(int, int).",
        "Assign using function name: fp = add; and invoke via fp(a, b).",
        "typedef makes function pointer syntax clean and readable."
      ),
      syntax = "int (*calc)(int, int) = add;\nint res = calc(3, 4);",
      exampleSummary = "Switch between add and sub callbacks dynamically through one function pointer.",
      workingProgram = "#include <stdio.h>\n\nint add(int a, int b) { return a + b; }\nint sub(int a, int b) { return a - b; }\n\nint apply(int a, int b, int (*op)(int, int)) { return op(a, b); }\n\nint main(void) {\n    printf(\"Add=%d Sub=%d\\n\", apply(10, 3, add), apply(10, 3, sub));\n    return 0;\n}",
      expectedOutput = "Add=13 Sub=7",
      lineByLineExplanation = listOf(
        CLineExplanation("int (*op)(int, int)", "Parameter accepting pointer to any int(int, int) function."),
        CLineExplanation("apply(10, 3, sub)", "Passes sub's address as a callback.")
      ),
      realWorldApplications = listOf("qsort() comparators", "Signal/interrupt handlers", "Plugin state machines"),
      commonErrors = listOf("Writing int *fp(int, int) without parentheses, which declares a function returning int*"),
      practiceQuestions = listOf("Create an array of two function pointers for add and sub and call both in a loop."),
      mcq = CLessonMcq("Which declaration defines fp as a pointer to a function taking (int) and returning void?", listOf("void *fp(int);", "void (*fp)(int);", "void &(fp)(int);", "*void fp(int);"), 1, "Parentheses in void (*fp)(int) bind '*' to fp rather than the void return type.")
    ),
    CLesson(
      id = "c_a_09", number = 9, level = CLevel.ADVANCED, sectionTag = "Pointers",
      topicName = "NULL Pointers",
      introduction = "How do functions like malloc(), fopen(), and strstr() tell you something failed or was not found?",
      definition = "NULL is a standard sentinel pointer constant (defined in <stdio.h>/<stddef.h>) representing an intentionally invalid address pointing to nothing.",
      detailedExplanation = "Dereferencing NULL is guaranteed undefined behavior (usually an immediate segmentation fault crash). Checking if (p == NULL) before dereferencing is the foundation of safe C programming.",
      importantPoints = listOf(
        "NULL tests false in boolean conditions: if (!p) means p == NULL.",
        "Always initialize idle pointers to NULL and set freed pointers back to NULL.",
        "malloc(), calloc(), fopen(), strchr(), strstr() return NULL on failure/miss."
      ),
      syntax = "if (ptr == NULL) { /* handle error safely */ }",
      exampleSummary = "Safely detect a NULL pointer before attempting dereference.",
      workingProgram = "#include <stdio.h>\n\nvoid printIfValid(const int *p) {\n    if (p == NULL) printf(\"No value (NULL)\\n\");\n    else printf(\"Value = %d\\n\", *p);\n}\n\nint main(void) {\n    int x = 12;\n    printIfValid(NULL);\n    printIfValid(&x);\n    return 0;\n}",
      expectedOutput = "No value (NULL)\nValue = 12",
      lineByLineExplanation = listOf(
        CLineExplanation("if (p == NULL)", "Prevents crashing when caller passes NULL."),
        CLineExplanation("else printf(\"%d\", *p);", "Dereferences strictly when pointer is non-NULL.")
      ),
      realWorldApplications = listOf("End-of-linked-list next = NULL sentinels", "Error reporting on allocation failures"),
      commonErrors = listOf("Forgetting NULL checks after malloc() or fopen()"),
      practiceQuestions = listOf("Demonstrate setting a pointer to NULL immediately after free()."),
      mcq = CLessonMcq("What happens if a C program dereferences a NULL pointer?", listOf("Returns 0 automatically", "Undefined behavior / runtime crash (Segmentation Fault)", "Allocates new int", "Prints \"NULL\""), 1, "Dereferencing NULL triggers undefined behavior and crashes on modern OSes.")
    ),
    CLesson(
      id = "c_a_10", number = 10, level = CLevel.ADVANCED, sectionTag = "Pointers",
      topicName = "Void Pointers",
      introduction = "Functions like malloc(), memcpy(), and qsort() work on any type—ints, structs, or strings—using generic pointers.",
      definition = "A void pointer (void *) is a generic typeless pointer that can hold the address of any data object.",
      detailedExplanation = "Because void* has no element size or underlying type, you CANNOT directly dereference a void* (*vp is invalid) or do arithmetic on it in standard C. Cast void* back to its matching concrete pointer type before dereferencing.",
      importantPoints = listOf(
        "Any data pointer converts implicitly to and from void* in C.",
        "Must cast ((int *)vp) before dereferencing *(int *)vp.",
        "Standard C forbids pointer arithmetic directly on void*."
      ),
      syntax = "void *vp = &num;\nint value = *(int *)vp;",
      exampleSummary = "Print an int and a float through a generic printValue(void *p, char type) helper.",
      workingProgram = "#include <stdio.h>\n\nvoid show(const void *p, char kind) {\n    if (kind == 'i') printf(\"int=%d\\n\", *(const int *)p);\n    else if (kind == 'd') printf(\"double=%.2f\\n\", *(const double *)p);\n}\n\nint main(void) {\n    int a = 42; double b = 7.25;\n    show(&a, 'i'); show(&b, 'd');\n    return 0;\n}",
      expectedOutput = "int=42\ndouble=7.25",
      lineByLineExplanation = listOf(
        CLineExplanation("const void *p", "Accepts address of any object type."),
        CLineExplanation("*(const int *)p", "Casts back to int* before reading value.")
      ),
      realWorldApplications = listOf("Generic memcpy/memset/qsort implementations", "Thread entry args (pthread)"),
      commonErrors = listOf("Writing *vp directly without casting first"),
      practiceQuestions = listOf("Add a 'c' branch in show() to print a char via *(const char *)p."),
      mcq = CLessonMcq("What must you do before dereferencing a void *vp pointer in C?", listOf("Pass it to printf", "Cast it to the actual target pointer type like *(int *)vp", "Divide by sizeof(void)", "Nothing needed"), 1, "The compiler needs a typed pointer cast to know how many bytes and what format to read.")
    ),
    CLesson(
      id = "c_a_11", number = 11, level = CLevel.ADVANCED, sectionTag = "Memory",
      topicName = "Dynamic Memory Allocation",
      introduction = "What if your program doesn't know until runtime whether the user needs 10 items or 100,000 items?",
      definition = "Dynamic memory allocation reserves variable-sized memory blocks from the heap at runtime using <stdlib.h> functions.",
      detailedExplanation = "Four standard functions govern the heap: malloc() (uninitialized block), calloc() (zero-filled array), realloc() (resize existing block), and free() (release block). Always match every allocation with free().",
      importantPoints = listOf(
        "Heap memory persists across function calls until free().",
        "Check returned pointer for NULL before using allocated RAM.",
        "Failure to call free() creates memory leaks."
      ),
      syntax = "#include <stdlib.h>\nint *p = malloc(n * sizeof(int));",
      exampleSummary = "Allocate an array whose size n comes from runtime input, populate it, and free it.",
      workingProgram = "#include <stdio.h>\n#include <stdlib.h>\n\nint main(void) {\n    int n = 4;\n    int *arr = (int *)malloc((size_t)n * sizeof(int));\n    if (!arr) return 1;\n    for (int i = 0; i < n; i++) arr[i] = (i + 1) * 10;\n    printf(\"Last = %d\\n\", arr[n - 1]);\n    free(arr);\n    return 0;\n}",
      expectedOutput = "Last = 40",
      lineByLineExplanation = listOf(
        CLineExplanation("malloc((size_t)n * sizeof(int))", "Requests heap space for n ints at runtime."),
        CLineExplanation("free(arr);", "Returns allocated heap block cleanly to allocator.")
      ),
      realWorldApplications = listOf("Resizable vectors, linked lists, trees, image buffers"),
      commonErrors = listOf("Forgetting * sizeof(type) inside malloc(n) when allocating ints or structs"),
      practiceQuestions = listOf("List the 4 heap management functions declared in <stdlib.h>."),
      mcq = CLessonMcq("Which region of memory do malloc(), calloc(), and realloc() allocate from?", listOf("Call stack", "Code text segment", "Heap", "CPU registers"), 2, "Dynamic memory allocation reserves flexible runtime blocks on the heap.")
    ),
    CLesson(
      id = "c_a_12", number = 12, level = CLevel.ADVANCED, sectionTag = "Memory",
      topicName = "malloc()",
      introduction = "malloc() is C's primary workhorse for reserving raw heap memory blocks.",
      definition = "void *malloc(size_t size) allocates size uninitialized bytes on the heap and returns a pointer to the block (or NULL on failure).",
      detailedExplanation = "Because malloc() does not zero memory, bytes initially hold garbage—write to them before reading. Always multiply count by sizeof(*ptr) so size bugs never happen.",
      importantPoints = listOf(
        "Takes a single argument: total bytes requested.",
        "Memory contents are uninitialized (indeterminate).",
        "Always verify ptr != NULL before writing."
      ),
      syntax = "int *arr = malloc((size_t)n * sizeof(*arr));",
      exampleSummary = "Allocate a single struct cleanly using malloc(sizeof(*s)).",
      workingProgram = "#include <stdio.h>\n#include <stdlib.h>\n\ntypedef struct { int id; double score; } Item;\n\nint main(void) {\n    Item *it = (Item *)malloc(sizeof(*it));\n    if (!it) return 1;\n    it->id = 7; it->score = 99.5;\n    printf(\"Item #%d Score=%.1f\\n\", it->id, it->score);\n    free(it);\n    return 0;\n}",
      expectedOutput = "Item #7 Score=99.5",
      lineByLineExplanation = listOf(
        CLineExplanation("malloc(sizeof(*it))", "Automatically computes exact byte size of Item struct."),
        CLineExplanation("free(it);", "Frees heap struct after printing.")
      ),
      realWorldApplications = listOf("Creating linked-list nodes", "Dynamically allocating strings of exact runtime length"),
      commonErrors = listOf("Reading newly malloc'd memory expecting zeroes"),
      practiceQuestions = listOf("Allocate a 20-byte string with malloc, copy \"Hello\" into it, print, and free."),
      mcq = CLessonMcq("What do the bytes inside a newly returned malloc() block contain?", listOf("All zeros", "All ones", "Uninitialized indeterminate data", "Ascii spaces"), 2, "malloc() skips zero-initialization for speed, leaving uninitialized bytes.")
    ),
    CLesson(
      id = "c_a_13", number = 13, level = CLevel.ADVANCED, sectionTag = "Memory",
      topicName = "calloc()",
      introduction = "When allocating counters, hash buckets, or struct arrays, zeroing every byte prevents garbage bugs.",
      definition = "void *calloc(size_t num, size_t size) allocates memory for an array of num elements of size bytes each and initializes all bits to zero.",
      detailedExplanation = "calloc takes two arguments (element count, single element size), guards against integer multiplication overflow better than raw malloc(num * size), and zeros the entire allocation.",
      importantPoints = listOf(
        "Two arguments: count and sizeof(element).",
        "All allocated bytes are set to 0.",
        "Slightly slower than malloc() only when zeroing huge gigabyte buffers."
      ),
      syntax = "int *counts = calloc(10, sizeof(int));",
      exampleSummary = "Verify that a calloc() integer array begins with all zeros.",
      workingProgram = "#include <stdio.h>\n#include <stdlib.h>\n\nint main(void) {\n    int *buf = (int *)calloc(4, sizeof(int));\n    if (!buf) return 1;\n    buf[1] = 25;\n    printf(\"%d %d %d %d\\n\", buf[0], buf[1], buf[2], buf[3]);\n    free(buf);\n    return 0;\n}",
      expectedOutput = "0 25 0 0",
      lineByLineExplanation = listOf(
        CLineExplanation("calloc(4, sizeof(int))", "Allocates 4 zero-initialized ints on heap."),
        CLineExplanation("buf[1] = 25;", "Modifies index 1 while indices 0, 2, 3 remain 0.")
      ),
      realWorldApplications = listOf("Frequency/histogram tables", "Dynamic boolean visited arrays", "Hash table buckets"),
      commonErrors = listOf("Swapping calloc arguments or forgetting free()"),
      practiceQuestions = listOf("Compare calloc(5, sizeof(int)) vs malloc(5 * sizeof(int))."),
      mcq = CLessonMcq("What is the key difference between calloc() and malloc()?", listOf("calloc() uses stack instead of heap", "calloc() takes 2 arguments and zero-initializes memory", "calloc() doesn't need free()", "malloc() takes 2 arguments"), 1, "calloc(count, size) zero-initializes all allocated bytes automatically.")
    ),
    CLesson(
      id = "c_a_14", number = 14, level = CLevel.ADVANCED, sectionTag = "Memory",
      topicName = "realloc()",
      introduction = "Suppose you allocated space for 2 items, and the user keeps typing more—how do you grow the array without losing data?",
      definition = "void *realloc(void *ptr, size_t new_size) resizes a previously allocated heap block while preserving existing content up to the smaller size.",
      detailedExplanation = "If space immediately follows the block, realloc expands in place; otherwise it allocates a new block, copies data over, and frees the old block. Always store the return value in a temporary pointer first so the original pointer isn't leaked if realloc returns NULL!",
      importantPoints = listOf(
        "Assign into temp pointer first: tmp = realloc(p, newSize); if (tmp) p = tmp;",
        "Never use the old pointer after realloc succeeds—it may have moved in RAM.",
        "realloc(NULL, sz) behaves just like malloc(sz)."
      ),
      syntax = "int *tmp = realloc(arr, newCap * sizeof(int));\nif (tmp) arr = tmp;",
      exampleSummary = "Grow a heap array from 2 ints to 4 ints safely via realloc().",
      workingProgram = "#include <stdio.h>\n#include <stdlib.h>\n\nint main(void) {\n    int *p = (int *)malloc(2 * sizeof(int));\n    if (!p) return 1;\n    p[0] = 5; p[1] = 10;\n    int *tmp = (int *)realloc(p, 4 * sizeof(int));\n    if (!tmp) { free(p); return 1; }\n    p = tmp; p[2] = 15; p[3] = 20;\n    printf(\"%d %d %d %d\\n\", p[0], p[1], p[2], p[3]);\n    free(p);\n    return 0;\n}",
      expectedOutput = "5 10 15 20",
      lineByLineExplanation = listOf(
        CLineExplanation("int *tmp = realloc(p, ...);", "Preserves original p in case allocation fails."),
        CLineExplanation("p = tmp;", "Updates pointer safely to resized block.")
      ),
      realWorldApplications = listOf("Dynamic growable arrays / C vectors", "Streaming text line readers"),
      commonErrors = listOf("Writing p = realloc(p, sz); directly—if realloc returns NULL, old p leaks forever!"),
      practiceQuestions = listOf("Shrink a 10-element heap array down to 3 elements with realloc()."),
      mcq = CLessonMcq("Why should you assign realloc() result to a temporary pointer tmp first?", listOf("Makes copy faster", "If realloc fails and returns NULL, overwriting original pointer leaks the old memory", "Compiler forbids p = realloc(p, ...)", "Zeroes new bytes"), 1, "Saving to tmp ensures you still hold the old pointer so you can clean it up on NULL failure.")
    ),
    CLesson(
      id = "c_a_15", number = 15, level = CLevel.ADVANCED, sectionTag = "Memory",
      topicName = "free()",
      introduction = "Unlike Java or Python, C has no automatic garbage collector—what you allocate, you must release.",
      definition = "void free(void *ptr) releases a heap block returned by malloc/calloc/realloc back to the memory allocator.",
      detailedExplanation = "Always follow two golden rules: (1) Never double-free the same block, and (2) Never access a pointer after freeing it (use-after-free / dangling pointer). Setting p = NULL right after free(p) neutralizes both hazards, because free(NULL) is a safe no-op.",
      importantPoints = listOf(
        "free(NULL) is guaranteed safe and does nothing.",
        "Always set p = NULL after calling free(p).",
        "Never call free() on stack variables (&x) or string literals."
      ),
      syntax = "free(ptr);\nptr = NULL;",
      exampleSummary = "Demonstrate allocate -> use -> free -> reset to NULL discipline.",
      workingProgram = "#include <stdio.h>\n#include <stdlib.h>\n\nint main(void) {\n    int *p = (int *)malloc(sizeof(int));\n    if (!p) return 1;\n    *p = 300;\n    printf(\"Before free: %d\\n\", *p);\n    free(p);\n    p = NULL;\n    free(p); // safe no-op because p is NULL\n    printf(\"Safely freed.\\n\");\n    return 0;\n}",
      expectedOutput = "Before free: 300\nSafely freed.",
      lineByLineExplanation = listOf(
        CLineExplanation("free(p); p = NULL;", "Releases heap allocation and removes dangling pointer."),
        CLineExplanation("free(p);", "Proves calling free(NULL) causes zero error.")
      ),
      realWorldApplications = listOf("Long-running servers, embedded controllers, mobile native engines"),
      commonErrors = listOf("Double-freeing non-NULL pointer or dereferencing after free()"),
      practiceQuestions = listOf("Explain why setting ptr = NULL after free(ptr) prevents double-free bugs."),
      mcq = CLessonMcq("What does calling free(NULL) do in standard C?", listOf("Segmentation fault", "Safe no-operation (does nothing)", "Frees entire heap", "Compiler error"), 1, "C guarantees free(NULL) safely performs no action.")
    ),
    CLesson(
      id = "c_a_16", number = 16, level = CLevel.ADVANCED, sectionTag = "Structures",
      topicName = "Structures",
      introduction = "Real-world objects—students, bank accounts, coordinates—bundle different types like int, char[], and float together.",
      definition = "A struct (structure) is a user-defined composite data type grouping multiple fields (members) of potentially different types under one unit.",
      detailedExplanation = "Unlike arrays (same type for all elements), a struct stores heterogeneous members in sequential memory (possibly padded for CPU alignment). Copying structs with '=' copies all member values cleanly.",
      importantPoints = listOf(
        "Access members on struct variables with the dot '.' operator.",
        "sizeof(struct) may be slightly larger than sum of fields due to alignment padding.",
        "Structs are passed by value unless passed via pointer."
      ),
      syntax = "struct Student { int id; float gpa; };",
      exampleSummary = "Group student ID, name, and score cleanly in a struct.",
      workingProgram = "#include <stdio.h>\n\nstruct Book {\n    int id;\n    char title[24];\n    double price;\n};\n\nint main(void) {\n    struct Book b = {101, \"C Primer\", 399.50};\n    printf(\"#%d %s -> %.2f\\n\", b.id, b.title, b.price);\n    return 0;\n}",
      expectedOutput = "#101 C Primer -> 399.50",
      lineByLineExplanation = listOf(
        CLineExplanation("struct Book { ... };", "Defines custom blueprint containing int, char[], and double."),
        CLineExplanation("b.id, b.title, b.price", "Reads individual fields using dot notation.")
      ),
      realWorldApplications = listOf("Database records", "Network packet headers", "Game entity components"),
      commonErrors = listOf("Forgetting the trailing semicolon ';' after the closing '}' of struct definition"),
      practiceQuestions = listOf("Define a struct Point with x and y ints and print their sum."),
      mcq = CLessonMcq("How does a struct differ from an array in C?", listOf("Struct cannot store ints", "Struct groups members of different data types while an array stores same-type elements", "Struct requires heap allocation", "Array uses dot operator"), 1, "Structs combine heterogeneous field types; arrays hold homogeneous elements.")
    ),
    CLesson(
      id = "c_a_17", number = 17, level = CLevel.ADVANCED, sectionTag = "Structures",
      topicName = "Structure Declaration",
      introduction = "Defining a struct blueprint declares a layout—no RAM is consumed until variables of that struct are declared.",
      definition = "Structure declaration defines the struct tag and its member fields inside { ... }; ending with a semicolon.",
      detailedExplanation = "You can place a struct definition globally above functions so every function can use it. C99+ also supports designated field initializers like {.id = 5, .score = 9.0}.",
      importantPoints = listOf(
        "Closing brace MUST end with a semicolon: };",
        "Zero memory is allocated by the type definition alone.",
        "Designated initializers (.member = val) avoid field-order mistakes."
      ),
      syntax = "struct Circle {\n    double radius;\n};",
      exampleSummary = "Declare a struct blueprint and initialize it with C99 designated initializers.",
      workingProgram = "#include <stdio.h>\n\nstruct Config {\n    int port;\n    int retries;\n};\n\nint main(void) {\n    struct Config cfg = {.retries = 3, .port = 8080};\n    printf(\"Port=%d Retries=%d\\n\", cfg.port, cfg.retries);\n    return 0;\n}",
      expectedOutput = "Port=8080 Retries=3",
      lineByLineExplanation = listOf(
        CLineExplanation("struct Config { ... };", "Blueprint definition terminated by semicolon."),
        CLineExplanation("{.retries = 3, .port = 8080}", "Designated initializers set fields clearly by name.")
      ),
      realWorldApplications = listOf("Configuration structs passed to SDK APIs"),
      commonErrors = listOf("Trying to initialize member defaults inside the struct { int x = 5; } blueprint (illegal in C!)"),
      practiceQuestions = listOf("Declare a struct Car with year and mileage fields."),
      mcq = CLessonMcq("Which statement about struct declaration in C is TRUE?", listOf("You can write int x = 0; defaults inside struct body", "A struct blueprint ends with a semicolon ';' and reserves no memory until instantiated", "No semicolon is allowed after }", "Structs only exist inside main"), 1, "In C, struct blueprints forbid field default values and end with '};'.")
    ),
    CLesson(
      id = "c_a_18", number = 18, level = CLevel.ADVANCED, sectionTag = "Structures",
      topicName = "Structure Variables",
      introduction = "Once a struct layout is declared, you create struct variables just like int or double variables.",
      definition = "Structure variables are concrete instances of a struct type whose members are read and updated with the dot (.) operator.",
      detailedExplanation = "In plain C (without typedef), write 'struct Tag var;'. Two variables of the exact same struct type can be assigned directly (s2 = s1;), copying every member including inner fixed char arrays!",
      importantPoints = listOf(
        "Access fields via var.memberName.",
        "Direct assignment s2 = s1; performs a member-wise copy.",
        "Cannot compare structs with s1 == s2 directly (compare field by field)."
      ),
      syntax = "struct Point p1 = {2, 5}, p2;\np2 = p1;",
      exampleSummary = "Create structure variables, assign one to another, and update a field.",
      workingProgram = "#include <stdio.h>\n\nstruct Rect { int w, h; };\n\nint main(void) {\n    struct Rect r1 = {10, 4};\n    struct Rect r2 = r1;\n    r2.w = 20;\n    printf(\"r1=%dx%d r2=%dx%d\\n\", r1.w, r1.h, r2.w, r2.h);\n    return 0;\n}",
      expectedOutput = "r1=10x4 r2=20x4",
      lineByLineExplanation = listOf(
        CLineExplanation("struct Rect r2 = r1;", "Copies both w and h into independent variable r2."),
        CLineExplanation("r2.w = 20;", "Modifies only r2 without altering r1.")
      ),
      realWorldApplications = listOf("Cloning state snapshots", "Passing geometric values"),
      commonErrors = listOf("Trying to test if (r1 == r2) which fails to compile in C"),
      practiceQuestions = listOf("Write a helper function int rectEqual(struct Rect a, struct Rect b)."),
      mcq = CLessonMcq("Which operation is VALID directly on two struct variables a and b of the same struct type?", listOf("a == b", "a + b", "a = b", "a < b"), 2, "C supports direct struct assignment (a = b) but not relational/equality operators on structs.")
    ),
    CLesson(
      id = "c_a_19", number = 19, level = CLevel.ADVANCED, sectionTag = "Structures",
      topicName = "Nested Structures",
      introduction = "Complex entities naturally contain smaller sub-objects: an Employee has a JoinDate; a Rectangle has TopLeft and BottomRight Points.",
      definition = "A nested structure embeds one struct type as a member field inside another outer struct.",
      detailedExplanation = "Chained dot operators access inner fields cleanly: emp.joined.year. Define the inner struct before the outer struct so its size is already known.",
      importantPoints = listOf(
        "Inner struct must be defined prior to enclosing outer struct.",
        "Use chained dot notation outer.inner.field.",
        "Can also initialize with nested braces {{...}, ...}."
      ),
      syntax = "struct Date { int d, m, y; };\nstruct Event { char title[20]; struct Date when; };",
      exampleSummary = "Represent an Event containing a nested Date struct.",
      workingProgram = "#include <stdio.h>\n\nstruct Date { int day, month, year; };\nstruct Exam { char code[10]; struct Date date; };\n\nint main(void) {\n    struct Exam e = {\"CS101\", {12, 5, 2025}};\n    printf(\"%s on %02d/%02d/%d\\n\", e.code, e.date.day, e.date.month, e.date.year);\n    return 0;\n}",
      expectedOutput = "CS101 on 12/05/2025",
      lineByLineExplanation = listOf(
        CLineExplanation("struct Date date;", "Embeds Date struct inside Exam."),
        CLineExplanation("e.date.day", "Reaches inner day field through chained dot operators.")
      ),
      realWorldApplications = listOf("Billing + shipping addresses in Order structs", "2D bounding boxes"),
      commonErrors = listOf("Trying to write e.day directly instead of e.date.day"),
      practiceQuestions = listOf("Nest a struct Address inside struct Student and print city + pincode."),
      mcq = CLessonMcq("How do you access year if struct User u contains struct Date dob with member int year?", listOf("u->year", "u.dob.year", "dob.u.year", "u[dob].year"), 1, "Chain dot operators from outer variable to inner struct member: u.dob.year.")
    ),
    CLesson(
      id = "c_a_20", number = 20, level = CLevel.ADVANCED, sectionTag = "Structures",
      topicName = "Array of Structures",
      introduction = "Managing 50 students or 100 inventory items cleanly requires a list of structs rather than separate parallel arrays.",
      definition = "An array of structures stores multiple records of the same struct type contiguously, indexed via records[i].member.",
      detailedExplanation = "Keeping related fields together in struct Student roster[50] means sorting or searching moves entire student records consistently without losing synchronization between names and marks.",
      importantPoints = listOf(
        "Combine array subscript and dot: students[i].marks.",
        "Iterate with standard loops from 0 to count - 1.",
        "Swapping two structs takes one simple temp assignment."
      ),
      syntax = "struct Item cart[10];\ncart[0].qty = 2;",
      exampleSummary = "Find the highest-scoring student inside an array of 3 Student structs.",
      workingProgram = "#include <stdio.h>\n\nstruct Student { char name[16]; int score; };\n\nint main(void) {\n    struct Student cls[3] = {{\"Meera\", 88}, {\"Rohan\", 95}, {\"Anil\", 81}};\n    int best = 0;\n    for (int i = 1; i < 3; i++) if (cls[i].score > cls[best].score) best = i;\n    printf(\"Topper: %s (%d)\\n\", cls[best].name, cls[best].score);\n    return 0;\n}",
      expectedOutput = "Topper: Rohan (95)",
      lineByLineExplanation = listOf(
        CLineExplanation("struct Student cls[3]", "Contiguous array holding 3 Student structs."),
        CLineExplanation("cls[i].score", "Indexes i-th student then reads its score field.")
      ),
      realWorldApplications = listOf("Student/employee rosters", "Shopping carts", "Lookup symbol tables"),
      commonErrors = listOf("Using cls.score[i] instead of cls[i].score"),
      practiceQuestions = listOf("Compute average score across all students in cls[]."),
      mcq = CLessonMcq("Which syntax accesses field price of the 3rd element in struct Item list[5]?", listOf("list.price[2]", "list[2].price", "list[3].price", "list->price[2]"), 1, "0-based index 2 selects the 3rd struct, and .price reads its field.")
    ),
    CLesson(
      id = "c_a_21", number = 21, level = CLevel.ADVANCED, sectionTag = "Structures",
      topicName = "Pointers to Structures",
      introduction = "Passing structs to modifying functions or linking heap nodes relies on struct pointers and the arrow operator.",
      definition = "A pointer to a structure holds a struct's memory address and accesses its members cleanly with the arrow operator (ptr->member).",
      detailedExplanation = "Because '.' has higher precedence than '*', writing *ptr.x fails to compile; you'd have to write (*ptr).x. C provides '->' so ptr->x reads cleanly and idiomatically.",
      importantPoints = listOf(
        "ptr->field is equivalent to (*ptr).field.",
        "Essential for mutating struct state inside helper functions.",
        "Essential for linked lists and trees (node->next)."
      ),
      syntax = "struct Box *pb = &box;\npb->width = 50;",
      exampleSummary = "Update a Player struct's HP inside a function via pointer arrow operator.",
      workingProgram = "#include <stdio.h>\n\nstruct Player { char name[16]; int hp; };\n\nvoid heal(struct Player *p, int pts) {\n    p->hp += pts;\n}\n\nint main(void) {\n    struct Player hero = {\"Aria\", 60};\n    heal(&hero, 25);\n    printf(\"%s HP=%d\\n\", hero.name, hero.hp);\n    return 0;\n}",
      expectedOutput = "Aria HP=85",
      lineByLineExplanation = listOf(
        CLineExplanation("void heal(struct Player *p, int pts)", "Receives hero's address to modify it directly."),
        CLineExplanation("p->hp += pts;", "Arrow operator accesses hp through pointer p.")
      ),
      realWorldApplications = listOf("Linked nodes (cur->next)", "Object-oriented-style C APIs"),
      commonErrors = listOf("Writing p.hp when p is a pointer, or *p.hp without parentheses"),
      practiceQuestions = listOf("Use (*p).hp = 100; to verify it behaves identically to p->hp."),
      mcq = CLessonMcq("Given struct Node *n; which expression equals (*n).data?", listOf("n.data", "n->data", "&n.data", "*n->data"), 1, "n->data is exact shorthand for (*n).data.")
    ),
    CLesson(
      id = "c_a_22", number = 22, level = CLevel.ADVANCED, sectionTag = "User Types",
      topicName = "Unions",
      introduction = "Embedded sensors and protocol packets often store ONE value out of several possible formats without wasting RAM.",
      definition = "A union is a special composite type in which all members share the exact same starting memory location.",
      detailedExplanation = "Whereas a struct reserves space for EVERY member simultaneously, a union's total size equals only the largest member (plus alignment). Assigning one member overwrites the shared bytes used by other members.",
      importantPoints = listOf(
        "All members share offset 0 in RAM.",
        "Only one member holds a meaningful value at any given instant.",
        "Pair union with an enum tag inside a struct ('tagged union') for type safety."
      ),
      syntax = "union Packet { int i; float f; char bytes[4]; };",
      exampleSummary = "Show shared memory overwrite and compact sizeof(union).",
      workingProgram = "#include <stdio.h>\n\nunion Value { int i; double d; };\n\nint main(void) {\n    union Value v;\n    v.i = 100;\n    printf(\"As int: %d | sizeof=%zu\\n\", v.i, sizeof(v));\n    v.d = 3.5;\n    printf(\"As double: %.1f\\n\", v.d);\n    return 0;\n}",
      expectedOutput = "As int: 100 | sizeof=8\nAs double: 3.5",
      lineByLineExplanation = listOf(
        CLineExplanation("union Value { int i; double d; };", "Size is 8 bytes (largest member double), not 12."),
        CLineExplanation("v.d = 3.5;", "Overwrites shared 8-byte block cleanly with double value.")
      ),
      realWorldApplications = listOf("Interpreters & VM value types", "Network/USB packet decoding", "Low-RAM firmware"),
      commonErrors = listOf("Reading v.i after writing v.d expecting old int value to remain intact"),
      practiceQuestions = listOf("Inspect sizeof a union containing char c, int i, double d vs a struct of the same 3."),
      mcq = CLessonMcq("If a union contains a 1-byte char, a 4-byte int, and an 8-byte double, what is sizeof(union)?", listOf("13 bytes", "1 byte", "8 bytes", "24 bytes"), 2, "A union's size matches its largest member (8 bytes for double).")
    ),
    CLesson(
      id = "c_a_23", number = 23, level = CLevel.ADVANCED, sectionTag = "User Types",
      topicName = "Enumerations",
      introduction = "Using raw magic numbers like status = 2; makes code cryptic—named states make logic self-documenting.",
      definition = "An enumeration (enum) defines a named set of integer constants improving readability and maintainability.",
      detailedExplanation = "By default, enumerators start at 0 and increase by 1 (MON=0, TUE=1...). You can assign explicit integer values (OK=200, NOT_FOUND=404); subsequent unspecified constants increment from the previous value.",
      importantPoints = listOf(
        "Improves clarity over raw magic numbers.",
        "Default first constant is 0 unless specified.",
        "Pairs cleanly with switch statements."
      ),
      syntax = "enum Traffic { RED, YELLOW, GREEN };",
      exampleSummary = "Model HTTP-style status codes cleanly using an enum.",
      workingProgram = "#include <stdio.h>\n\nenum Role { GUEST = 1, MEMBER, ADMIN };\n\nint main(void) {\n    enum Role r = ADMIN;\n    printf(\"Role code = %d\\n\", r);\n    return 0;\n}",
      expectedOutput = "Role code = 3",
      lineByLineExplanation = listOf(
        CLineExplanation("GUEST = 1, MEMBER, ADMIN", "Assigns GUEST=1, MEMBER=2, ADMIN=3 automatically."),
        CLineExplanation("enum Role r = ADMIN;", "Stores integer value 3 clearly by symbolic name.")
      ),
      realWorldApplications = listOf("Error codes", "Game states (MENU, PLAYING, PAUSED)", "Menu actions"),
      commonErrors = listOf("Assigning string literals inside enum declarations (enum values must be integers)"),
      practiceQuestions = listOf("Define enum Month starting at JAN = 1 and print MAY."),
      mcq = CLessonMcq("In enum Code { A = 10, B, C = 20, D }; what are the values of B and D?", listOf("11 and 21", "0 and 1", "10 and 20", "12 and 22"), 0, "Each unnumbered constant increments by 1 from its predecessor: B=11, D=21.")
    ),
    CLesson(
      id = "c_a_24", number = 24, level = CLevel.ADVANCED, sectionTag = "User Types",
      topicName = "typedef",
      introduction = "Writing 'struct Student' or 'unsigned long long' repeatedly adds clutter.",
      definition = "typedef creates a clean type alias name for an existing primitive, struct, union, enum, or function-pointer type.",
      detailedExplanation = "typedef does NOT create a new incompatible type—just an alternate name. Wrapping struct definitions inside typedef struct { ... } Name; lets you declare variables as simply 'Name s;' without repeating 'struct'.",
      importantPoints = listOf(
        "Syntax: typedef existing_type NewAlias;",
        "Standard aliases like size_t and uint32_t are built with typedef.",
        "Especially clean for struct types and function pointers."
      ),
      syntax = "typedef struct { int x, y; } Point;",
      exampleSummary = "Create a Point struct alias using typedef and pass it cleanly.",
      workingProgram = "#include <stdio.h>\n\ntypedef unsigned long long u64;\ntypedef struct { int x, y; } Point;\n\nint main(void) {\n    Point p = {4, 9};\n    u64 area = (u64)p.x * p.y;\n    printf(\"Point(%d,%d) Prod=%llu\\n\", p.x, p.y, area);\n    return 0;\n}",
      expectedOutput = "Point(4,9) Prod=36",
      lineByLineExplanation = listOf(
        CLineExplanation("typedef unsigned long long u64;", "Creates concise alias u64."),
        CLineExplanation("typedef struct { int x, y; } Point;", "Allows declaring 'Point p' without the word struct.")
      ),
      realWorldApplications = listOf("<stdint.h> fixed-width types, linked-list Node aliases, callback types"),
      commonErrors = listOf("Forgetting the new alias comes LAST before the semicolon"),
      practiceQuestions = listOf("Define a typedef for a function pointer int (*MathOp)(int, int)."),
      mcq = CLessonMcq("Which statement accurately describes typedef in C?", listOf("Defines a preprocessor macro text replacement", "Assigns an alias name to an existing type at compiler level", "Allocates global variable", "Creates dynamic arrays"), 1, "typedef creates compiler-checked type aliases rather than blind text macros.")
    ),
    CLesson(
      id = "c_a_25", number = 25, level = CLevel.ADVANCED, sectionTag = "User Types",
      topicName = "Bit Fields",
      introduction = "Hardware status registers and network headers often pack 8 or 16 boolean/small-range flags into a single byte or word.",
      definition = "A bit field inside a struct specifies the exact width in bits allocated to an integer member using ': width'.",
      detailedExplanation = "By writing unsigned int isReady : 1;, a 1-bit flag occupies 1 bit instead of 32 bits inside a packed unsigned int word. Note: you CANNOT take the address (&s.flag) of a bit-field member because bytes are the smallest addressable unit.",
      importantPoints = listOf(
        "Syntax: unsigned int memberName : bit_width;",
        "Use unsigned types for bit fields to avoid signed bit overflow surprises.",
        "Address-of (&) cannot be applied to bit-field members."
      ),
      syntax = "struct Flags {\n    unsigned int active : 1;\n    unsigned int mode   : 3; // 0..7\n};",
      exampleSummary = "Pack multiple compact hardware status bits inside one 4-byte struct.",
      workingProgram = "#include <stdio.h>\n\nstruct Status {\n    unsigned int power : 1;\n    unsigned int level : 3;\n};\n\nint main(void) {\n    struct Status st = {1, 5};\n    printf(\"Power=%u Level=%u sizeof=%zu\\n\", st.power, st.level, sizeof(st));\n    return 0;\n}",
      expectedOutput = "Power=1 Level=5 sizeof=4",
      lineByLineExplanation = listOf(
        CLineExplanation("power : 1; level : 3;", "Packs 1-bit boolean and 3-bit value (0..7) into 4 bits."),
        CLineExplanation("sizeof(st)", "4 bytes total instead of 8 bytes for two full ints.")
      ),
      realWorldApplications = listOf("TCP/IP header flags", "Embedded microcontroller GPIO control registers"),
      commonErrors = listOf("Assigning value 5 into a 2-bit field (max 3), truncating upper bits"),
      practiceQuestions = listOf("Calculate the maximum unsigned value a 4-bit field can store (2^4 - 1 = 15)."),
      mcq = CLessonMcq("What is the maximum unsigned value a 3-bit struct bit field can store?", listOf("3", "7", "8", "15"), 1, "3 bits represent 0 through 2^3 - 1 = 7.")
    ),
    CLesson(
      id = "c_a_26", number = 26, level = CLevel.ADVANCED, sectionTag = "Preprocessor",
      topicName = "Preprocessor Directives",
      introduction = "Before compilation even begins, a text-processing tool prepares your C file—handling headers, constants, and build switches.",
      definition = "Preprocessor directives are lines beginning with '#' processed by the C preprocessor (cpp) before actual compilation.",
      detailedExplanation = "Directives do NOT end with a semicolon (;). Common directives include #include (file inclusion), #define / #undef (macros), #ifdef/#ifndef/#if/#endif (conditional compilation), and #pragma.",
      importantPoints = listOf(
        "Starts with '#' as first non-whitespace character on a line.",
        "No trailing semicolon ';'.",
        "Expands text before the C compiler parses types and syntax."
      ),
      syntax = "#include <stdio.h>\n#define VERSION 2",
      exampleSummary = "Print standard predefined preprocessor macros __LINE__ and __STDC__.",
      workingProgram = "#include <stdio.h>\n#define APP_TAG \"Pbrain\"\n\nint main(void) {\n    printf(\"%s STDC=%d Line=%d\\n\", APP_TAG, __STDC__, __LINE__);\n    return 0;\n}",
      expectedOutput = "Pbrain STDC=1 Line=5",
      lineByLineExplanation = listOf(
        CLineExplanation("#define APP_TAG \"Pbrain\"", "Replaces APP_TAG with literal string before compile."),
        CLineExplanation("__STDC__, __LINE__", "Built-in predefined preprocessor macros.")
      ),
      realWorldApplications = listOf("Cross-platform OS switches, debug logging macros, include guards"),
      commonErrors = listOf("Adding a semicolon: #define MAX 10; which injects stray ';' into expressions!"),
      practiceQuestions = listOf("Try putting a semicolon on #define MAX 10; and trace the bug inside int arr[MAX];."),
      mcq = CLessonMcq("Which symbol starts every C preprocessor directive?", listOf("@", "$", "#", "%"), 2, "Preprocessor directives always start with '#'.")
    ),
    CLesson(
      id = "c_a_27", number = 27, level = CLevel.ADVANCED, sectionTag = "Preprocessor",
      topicName = "#include",
      introduction = "How does C share printf(), sqrt(), malloc(), or your own helper headers across files cleanly?",
      definition = "#include copies the complete contents of a specified header file into the source file at that exact line prior to compilation.",
      detailedExplanation = "Angle brackets (#include <stdio.h>) search system/compiler include folders; double quotes (#include \"myheader.h\") search your project directory first before falling back to system folders.",
      importantPoints = listOf(
        "<file.h> is for standard/system headers.",
        "\"file.h\" is for your own local project headers.",
        "Protect every custom .h file with #ifndef header guards."
      ),
      syntax = "#include <math.h>\n#include \"student.h\"",
      exampleSummary = "Use #include <stdlib.h> and #include <string.h> together cleanly.",
      workingProgram = "#include <stdio.h>\n#include <stdlib.h>\n#include <string.h>\n\nint main(void) {\n    int num = atoi(\"125\");\n    printf(\"num=%d len=%zu\\n\", num, strlen(\"Pbrain\"));\n    return 0;\n}",
      expectedOutput = "num=125 len=6",
      lineByLineExplanation = listOf(
        CLineExplanation("#include <stdlib.h>", "Imports atoi() declaration."),
        CLineExplanation("#include <string.h>", "Imports strlen() declaration.")
      ),
      realWorldApplications = listOf("Modular multi-file C architectures separating interfaces (.h) from implementations (.c)"),
      commonErrors = listOf("Including a .c source file instead of a .h header file, causing duplicate-definition linker errors"),
      practiceQuestions = listOf("Explain the difference between #include <stdio.h> and #include \"config.h\"."),
      mcq = CLessonMcq("What is the difference between #include <hdr.h> and #include \"hdr.h\"?", listOf("Only angle brackets compile on Linux", "\"hdr.h\" checks local project directory first; <hdr.h> searches system include directories", "\"hdr.h\" loads faster at runtime", "No difference"), 1, "Double quotes search local project folders before system include paths.")
    )
  )
}
