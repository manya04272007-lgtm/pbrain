package com.example.data

import com.example.model.CLesson
import com.example.model.CLessonMcq
import com.example.model.CLevel
import com.example.model.CLineExplanation

object CLessonsIntermediatePart1 {

  val lessons: List<CLesson> = listOf(
    CLesson(
      id = "c_i_01", number = 1, level = CLevel.INTERMEDIATE, sectionTag = "Arrays",
      topicName = "Arrays",
      introduction = "When handling marks of 50 students or daily sensor readings, declaring 50 individual variables is impractical.",
      definition = "An array in C is a fixed-size, contiguous block of memory storing multiple elements of the exact same data type under a single name.",
      detailedExplanation = "Array elements are stored side-by-side in RAM, allowing O(1) instant random access via zero-based indexing: arr[0] is the first element and arr[n-1] is the last.",
      importantPoints = listOf(
        "All elements in an array must share the same data type.",
        "Indexing always begins at 0 and ends at size - 1.",
        "Total size in bytes is sizeof(arr) = n * sizeof(element)."
      ),
      syntax = "data_type array_name[array_size];\nint scores[5];",
      exampleSummary = "Declare a 4-element integer array, store values, and print total byte size.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int marks[4] = {80, 85, 90, 95};\n    printf(\"First=%d Last=%d Bytes=%zu\\n\", marks[0], marks[3], sizeof(marks));\n    return 0;\n}",
      expectedOutput = "First=80 Last=95 Bytes=16",
      lineByLineExplanation = listOf(
        CLineExplanation("int marks[4] = {...};", "Reserves 4 contiguous ints (16 bytes on 64-bit systems)."),
        CLineExplanation("marks[0], marks[3]", "Reads first and last elements via zero-based indices.")
      ),
      realWorldApplications = listOf("Pixel buffers in graphics", "Sensor telemetry buffers", "Lookup tables"),
      commonErrors = listOf("Accessing marks[4] on a size-4 array causes undefined out-of-bounds behavior"),
      practiceQuestions = listOf("Store 5 temperatures and print the first, middle, and last values."),
      mcq = CLessonMcq("In a C array declared as int a[10]; what is the valid index range?", listOf("1 to 10", "0 to 10", "0 to 9", "-1 to 9"), 2, "C arrays are zero-indexed, so indices run from 0 to n - 1.")
    ),
    CLesson(
      id = "c_i_02", number = 2, level = CLevel.INTERMEDIATE, sectionTag = "Arrays",
      topicName = "One-Dimensional Arrays",
      introduction = "A one-dimensional (1D) array is the simplest linear sequence structure in C.",
      definition = "A one-dimensional array stores a single list of homogeneous elements accessed by one index subscript.",
      detailedExplanation = "1D arrays map directly to sequential memory addresses: &a[i] equals base_address + i * sizeof(element). They are ideal for sums, averages, histograms, and stacks.",
      importantPoints = listOf(
        "Length can be computed locally with sizeof(a) / sizeof(a[0]).",
        "Partial initialization sets remaining elements automatically to 0.",
        "Arrays cannot grow or shrink after declaration (use malloc/realloc for dynamic size)."
      ),
      syntax = "int nums[5] = {10, 20, 30, 40, 50};",
      exampleSummary = "Compute sum and average of values stored in a 1D array.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int nums[5] = {10, 20, 30, 40, 50};\n    int sum = 0;\n    for (int i = 0; i < 5; i++) sum += nums[i];\n    printf(\"Sum=%d Avg=%.1f\\n\", sum, sum / 5.0);\n    return 0;\n}",
      expectedOutput = "Sum=150 Avg=30.0",
      lineByLineExplanation = listOf(
        CLineExplanation("for (int i = 0; i < 5; i++)", "Iterates index i from 0 through 4."),
        CLineExplanation("sum += nums[i];", "Accumulates each element into sum.")
      ),
      realWorldApplications = listOf("Daily sales logs", "Audio PCM sample frames", "Polynomial coefficients"),
      commonErrors = listOf("Using <= 5 instead of < 5 in the loop condition"),
      practiceQuestions = listOf("Read 6 integers into a 1D array and print them in reverse order."),
      mcq = CLessonMcq("Which expression computes the element count of a static 1D array arr?", listOf("sizeof(arr)", "sizeof(arr) / sizeof(arr[0])", "length(arr)", "arr.size"), 1, "Dividing total array bytes by one element's byte size gives element count.")
    ),
    CLesson(
      id = "c_i_03", number = 3, level = CLevel.INTERMEDIATE, sectionTag = "Arrays",
      topicName = "Two-Dimensional Arrays",
      introduction = "Tables, matrices, spreadsheets, and game boards require rows and columns.",
      definition = "A two-dimensional (2D) array is an array of 1D arrays arranged logically in rows and columns.",
      detailedExplanation = "In C, 2D arrays use row-major order: row 0 sits contiguously in memory followed immediately by row 1. Access elements with matrix[row][col].",
      importantPoints = listOf(
        "Row-major storage means inner column loops are cache-friendly.",
        "Two nested loops iterate rows (outer) and columns (inner).",
        "When passing a 2D array to a function, column dimension must be specified."
      ),
      syntax = "int grid[rows][cols];",
      exampleSummary = "Create a 2x3 matrix and compute its row sums.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int mat[2][3] = {{1, 2, 3}, {4, 5, 6}};\n    for (int r = 0; r < 2; r++) {\n        int rsum = 0;\n        for (int c = 0; c < 3; c++) rsum += mat[r][c];\n        printf(\"Row %d sum = %d\\n\", r, rsum);\n    }\n    return 0;\n}",
      expectedOutput = "Row 0 sum = 6\nRow 1 sum = 15",
      lineByLineExplanation = listOf(
        CLineExplanation("int mat[2][3] = {...};", "Initializes 2 rows by 3 columns."),
        CLineExplanation("mat[r][c]", "Accesses element at row r, column c.")
      ),
      realWorldApplications = listOf("Image grayscale pixels", "Chess/Tic-Tac-Toe boards", "Adjacency matrices for graphs"),
      commonErrors = listOf("Swapping [row][col] subscripts as [col][row]"),
      practiceQuestions = listOf("Compute and print the transpose of a 2x3 matrix."),
      mcq = CLessonMcq("How does C store elements of int m[2][3] in memory?", listOf("Column-major order", "Row-major order", "Random heap blocks", "Linked pointers"), 1, "C stores 2D arrays row by row (row-major order).")
    ),
    CLesson(
      id = "c_i_04", number = 4, level = CLevel.INTERMEDIATE, sectionTag = "Arrays",
      topicName = "Multidimensional Arrays",
      introduction = "3D simulations, RGB color images, and voxel grids need three or more dimensions.",
      definition = "A multidimensional array has two or more index dimensions, such as 3D cube[depth][row][col].",
      detailedExplanation = "Any N-dimensional array is laid out linearly in memory where the rightmost index changes fastest. Keep dimensions compact on the stack to avoid stack overflow.",
      importantPoints = listOf(
        "Each extra subscript nests another array layer.",
        "Total elements equal product of all dimensions.",
        "Three nested loops traverse every element of a 3D array."
      ),
      syntax = "int cube[2][2][2];",
      exampleSummary = "Initialize and sum all elements inside a 2x2x2 3D array.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int cube[2][2][2] = {{{1, 2}, {3, 4}}, {{5, 6}, {7, 8}}};\n    int total = 0;\n    for (int z = 0; z < 2; z++)\n        for (int y = 0; y < 2; y++)\n            for (int x = 0; x < 2; x++) total += cube[z][y][x];\n    printf(\"3D Sum = %d\\n\", total);\n    return 0;\n}",
      expectedOutput = "3D Sum = 36",
      lineByLineExplanation = listOf(
        CLineExplanation("cube[2][2][2]", "Declares 2 layers of 2x2 matrices (8 ints total)."),
        CLineExplanation("cube[z][y][x]", "Accesses element at layer z, row y, column x.")
      ),
      realWorldApplications = listOf("RGB image frames [height][width][3]", "3D weather grids", "Tensor data"),
      commonErrors = listOf("Declaring huge 3D stack arrays (e.g. [500][500][500]) overflowing stack"),
      practiceQuestions = listOf("Print only diagonal corner elements cube[0][0][0] and cube[1][1][1]."),
      mcq = CLessonMcq("How many integers does int a[3][4][2]; contain?", listOf("9", "14", "24", "48"), 2, "Total elements = 3 * 4 * 2 = 24.")
    ),
    CLesson(
      id = "c_i_05", number = 5, level = CLevel.INTERMEDIATE, sectionTag = "Arrays",
      topicName = "Array Initialization",
      introduction = "Uninitialized local arrays hold unpredictable garbage bytes from earlier stack frames.",
      definition = "Array initialization assigns starting values at declaration time using brace-enclosed lists or designated initializers.",
      detailedExplanation = "You can omit the outer size when providing values (int a[] = {1,2,3}), zero-fill an entire array via {0}, or target sparse indices in C99+ with {[2]=99}.",
      importantPoints = listOf(
        "int a[5] = {0}; zeroes all 5 elements cleanly.",
        "Partial list fills remaining slots with 0.",
        "Designated initializers: int b[5] = {[1] = 10, [4] = 40};"
      ),
      syntax = "int a[5] = {0};\nint b[] = {2, 4, 6};",
      exampleSummary = "Compare partial zero-fill initialization and C99 designated initializers.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int a[4] = {10, 20};\n    int d[4] = {[1] = 7, [3] = 9};\n    printf(\"a: %d %d %d %d\\n\", a[0], a[1], a[2], a[3]);\n    printf(\"d: %d %d %d %d\\n\", d[0], d[1], d[2], d[3]);\n    return 0;\n}",
      expectedOutput = "a: 10 20 0 0\nd: 0 7 0 9",
      lineByLineExplanation = listOf(
        CLineExplanation("int a[4] = {10, 20};", "Sets a[0]=10, a[1]=20 and auto-zeroes a[2], a[3]."),
        CLineExplanation("[1] = 7, [3] = 9", "Sets targeted indices while leaving others as 0.")
      ),
      realWorldApplications = listOf("ASCII lookup tables", "Zeroing histogram buckets before counting"),
      commonErrors = listOf("Leaving local int counts[26]; uninitialized before incrementing counts[i]++"),
      practiceQuestions = listOf("Initialize an integer array of size 6 with only index 0 and 5 set to 100."),
      mcq = CLessonMcq("If you write int x[5] = {3}; what is x[4]?", listOf("3", "Garbage value", "0", "Compile error"), 2, "Partially initialized arrays zero-fill all unspecified elements.")
    ),
    CLesson(
      id = "c_i_06", number = 6, level = CLevel.INTERMEDIATE, sectionTag = "Arrays",
      topicName = "Array Traversal",
      introduction = "Visiting every element sequentially lets us inspect, filter, transform, or aggregate array data.",
      definition = "Array traversal is the systematic visiting of array elements one by one using index loops or pointer iteration.",
      detailedExplanation = "Most array algorithms—finding min/max, reversing, counting evens, or shifting elements—follow a single linear traversal pass in O(n) time.",
      importantPoints = listOf(
        "Compute array length cleanly with n = sizeof(arr) / sizeof(arr[0]).",
        "Forward traversal: i = 0 to n - 1; backward traversal: i = n - 1 down to 0.",
        "Never mutate loop bounds carelessly while shifting items."
      ),
      syntax = "for (int i = 0; i < n; i++) {\n    /* use arr[i] */\n}",
      exampleSummary = "Traverse an array to count even numbers and find the maximum element.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int a[] = {12, 7, 25, 18, 4};\n    int n = (int)(sizeof(a) / sizeof(a[0]));\n    int evens = 0, max = a[0];\n    for (int i = 0; i < n; i++) {\n        if (a[i] % 2 == 0) evens++;\n        if (a[i] > max) max = a[i];\n    }\n    printf(\"Evens=%d Max=%d\\n\", evens, max);\n    return 0;\n}",
      expectedOutput = "Evens=3 Max=25",
      lineByLineExplanation = listOf(
        CLineExplanation("sizeof(a) / sizeof(a[0])", "Computes n = 5 automatically."),
        CLineExplanation("if (a[i] > max) max = a[i];", "Updates running maximum during traversal.")
      ),
      realWorldApplications = listOf("Audio normalization", "Finding top scores", "Filtering telemetry spikes"),
      commonErrors = listOf("Initializing max = 0 when all array numbers might be negative"),
      practiceQuestions = listOf("Traverse an array backwards and print elements separated by spaces."),
      mcq = CLessonMcq("Why should max be initialized to a[0] instead of 0 before array traversal?", listOf("Faster CPU caching", "Handles arrays containing negative numbers accurately", "Prevents compile errors", "C requires it"), 1, "If all values are negative (e.g., -5, -2), initializing max = 0 gives a false result.")
    ),
    CLesson(
      id = "c_i_07", number = 7, level = CLevel.INTERMEDIATE, sectionTag = "Arrays",
      topicName = "Searching in Arrays",
      introduction = "Locating a student roll number or product ID quickly is one of programming's core tasks.",
      definition = "Array searching locates whether a target key exists inside an array and returns its index (or -1 if absent).",
      detailedExplanation = "Linear Search checks every item one by one in O(n) time and works on unsorted arrays. Binary Search halves a sorted array each step in O(log n) time.",
      importantPoints = listOf(
        "Linear search works on any array (sorted or unsorted).",
        "Binary search requires ascending or descending sorted order.",
        "Always return -1 when target is not found."
      ),
      syntax = "for (int i = 0; i < n; i++) if (a[i] == key) return i;",
      exampleSummary = "Implement linear search over an integer array and report the matching index.",
      workingProgram = "#include <stdio.h>\n\nint linearSearch(const int a[], int n, int key) {\n    for (int i = 0; i < n; i++) {\n        if (a[i] == key) return i;\n    }\n    return -1;\n}\n\nint main(void) {\n    int data[] = {14, 28, 35, 42, 50};\n    printf(\"Index of 35: %d\\n\", linearSearch(data, 5, 35));\n    printf(\"Index of 99: %d\\n\", linearSearch(data, 5, 99));\n    return 0;\n}",
      expectedOutput = "Index of 35: 2\nIndex of 99: -1",
      lineByLineExplanation = listOf(
        CLineExplanation("if (a[i] == key) return i;", "Stops immediately upon finding target."),
        CLineExplanation("return -1;", "Sentinel index returned if loop finishes without a match.")
      ),
      realWorldApplications = listOf("Phonebook lookup", "Dictionary autocomplete", "Inventory SKU matching"),
      commonErrors = listOf("Breaking without tracking whether element was actually found"),
      practiceQuestions = listOf("Implement binary search on sorted array {3, 8, 12, 19, 25} for key 19."),
      mcq = CLessonMcq("Which precondition is mandatory for Binary Search on an array?", listOf("Array length must be even", "Array must be sorted", "Elements must be positive", "Array must be dynamic"), 1, "Binary search relies on sorted ordering to discard half the array each step.")
    ),
    CLesson(
      id = "c_i_08", number = 8, level = CLevel.INTERMEDIATE, sectionTag = "Arrays",
      topicName = "Sorting Arrays",
      introduction = "Ordered data makes searching faster, displays leaderboards cleanly, and groups duplicates together.",
      definition = "Sorting rearranges array elements into ascending or descending order using comparison-and-swap algorithms.",
      detailedExplanation = "Bubble Sort, Selection Sort, and Insertion Sort take O(n^2) time and are easy to write from scratch. For production code, <stdlib.h> provides qsort() running in O(n log n).",
      importantPoints = listOf(
        "Bubble sort repeatedly swaps adjacent out-of-order pairs.",
        "Outer loop runs n - 1 passes; inner loop shrinks by i.",
        "Early-exit swapped flag skips redundant passes on sorted arrays."
      ),
      syntax = "if (a[j] > a[j + 1]) { int t = a[j]; a[j] = a[j + 1]; a[j + 1] = t; }",
      exampleSummary = "Sort an array in ascending order using Bubble Sort.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int a[] = {42, 15, 8, 23, 4};\n    int n = 5;\n    for (int i = 0; i < n - 1; i++) {\n        for (int j = 0; j < n - 1 - i; j++) {\n            if (a[j] > a[j + 1]) { int t = a[j]; a[j] = a[j + 1]; a[j + 1] = t; }\n        }\n    }\n    for (int i = 0; i < n; i++) printf(\"%s%d\", i ? \" \" : \"\", a[i]);\n    printf(\"\\n\");\n    return 0;\n}",
      expectedOutput = "4 8 15 23 42",
      lineByLineExplanation = listOf(
        CLineExplanation("j < n - 1 - i", "Skips the already-settled largest i items at the tail."),
        CLineExplanation("int t = a[j]; ...", "Three-step swap puts smaller value first.")
      ),
      realWorldApplications = listOf("Ranking exam scores", "Sorting filenames or timestamps", "Preparing arrays for binary search"),
      commonErrors = listOf("Comparing a[j] with a[j + 1] when j reaches n - 1 (out of bounds)"),
      practiceQuestions = listOf("Change > to < to sort the array in descending order."),
      mcq = CLessonMcq("Why does Bubble Sort inner loop use j < n - 1 - i?", listOf("To skip first element", "Because a[j+1] accesses next item and last i items are already sorted", "To double speed via recursion", "Only works for even arrays"), 1, "It prevents out-of-bounds access at a[j+1] and avoids rechecking sorted tail elements.")
    ),
    CLesson(
      id = "c_i_09", number = 9, level = CLevel.INTERMEDIATE, sectionTag = "Strings",
      topicName = "Strings",
      introduction = "Names, URLs, passwords, and messages are stored in C without a built-in String object type.",
      definition = "In C, a string is a one-dimensional char array terminated by the special null character '\\0' (ASCII value 0).",
      detailedExplanation = "Because strings end at the first '\\0', functions like printf(\"%s\", s) and strlen(s) know where text stops regardless of total buffer capacity. Always reserve 1 extra byte for '\\0'.",
      importantPoints = listOf(
        "String of length L requires at least L + 1 char bytes.",
        "'\\0' marks end-of-string (distinct from digit character '0' whose ASCII is 48).",
        "Include <string.h> for standard string library utilities."
      ),
      syntax = "char word[] = \"Pbrain\"; // 7 bytes including '\\0'",
      exampleSummary = "Inspect a C string's text, capacity in bytes, and null-terminator position.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    char lang[] = \"C Lang\";\n    printf(\"Text: %s | sizeof=%zu | lastByte=%d\\n\", lang, sizeof(lang), lang[6]);\n    return 0;\n}",
      expectedOutput = "Text: C Lang | sizeof=7 | lastByte=0",
      lineByLineExplanation = listOf(
        CLineExplanation("char lang[] = \"C Lang\";", "Allocates 6 letters + '\\0' = 7 bytes."),
        CLineExplanation("lang[6]", "Prints 0, verifying the automatic null terminator.")
      ),
      realWorldApplications = listOf("CLI argument parsing", "HTTP header construction", "Configuration parsing"),
      commonErrors = listOf("Allocating char name[5] = \"Alice\"; with no room for '\\0'"),
      practiceQuestions = listOf("Print each character and its ASCII code in \"Hi!\" until '\\0' is hit."),
      mcq = CLessonMcq("How many bytes does char s[] = \"Code\"; occupy in memory?", listOf("4 bytes", "5 bytes", "3 bytes", "8 bytes"), 1, "Four characters ('C','o','d','e') plus 1 null byte ('\\0') = 5 bytes.")
    ),
    CLesson(
      id = "c_i_10", number = 10, level = CLevel.INTERMEDIATE, sectionTag = "Strings",
      topicName = "String Declaration",
      introduction = "C offers two main ways to declare strings: mutable character arrays and read-only string literal pointers.",
      definition = "String declaration either reserves a writable char array buffer (char buf[30]) or points a const char * to a string literal.",
      detailedExplanation = "Modifying characters inside char s[] = \"Hi\" is safe because the bytes live in your stack buffer. Modifying via char *p = \"Hi\" (p[0]='B') causes a segmentation fault because literals reside in read-only memory.",
      importantPoints = listOf(
        "Use char buf[N] when text will be modified or read via input.",
        "Use const char *msg when pointing to immutable string constants.",
        "Always check array size includes space for '\\0'."
      ),
      syntax = "char editable[20] = \"Hello\";\nconst char *fixed = \"World\";",
      exampleSummary = "Show mutating a char array string safely alongside a const char* pointer.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    char greeting[] = \"Hello\";\n    const char *app = \"Pbrain\";\n    greeting[0] = 'M';\n    printf(\"%s %s\\n\", greeting, app);\n    return 0;\n}",
      expectedOutput = "Mello Pbrain",
      lineByLineExplanation = listOf(
        CLineExplanation("greeting[0] = 'M';", "Safely updates character in writable stack array."),
        CLineExplanation("const char *app", "Compiler protects literal from accidental writes.")
      ),
      realWorldApplications = listOf("Immutable error/log templates", "Editable user input buffers"),
      commonErrors = listOf("Trying to write p[0] = 'X' on char *p = \"text\""),
      practiceQuestions = listOf("Declare a mutable buffer and change its last character before '\\0'."),
      mcq = CLessonMcq("Why should string literal pointers be declared as const char *p = \"abc\";?", listOf("Makes printing slower", "Prevents accidental modification of read-only literal memory", "Shortens output", "Required by scanf"), 1, "String literals sit in read-only memory; modifying them causes undefined behavior/crash.")
    ),
    CLesson(
      id = "c_i_11", number = 11, level = CLevel.INTERMEDIATE, sectionTag = "Strings",
      topicName = "String Initialization",
      introduction = "Strings can be initialized either using double-quoted literals or explicit character lists.",
      definition = "String initialization assigns initial text to a char array using literal notation \"...\" or brace character lists terminating with '\\0'.",
      detailedExplanation = "Double quotes automatically append '\\0'. Character-list syntax {'H','i','\\0'} requires writing '\\0' explicitly; omitting '\\0' produces a plain char array rather than a valid C string.",
      importantPoints = listOf(
        "char a[] = \"C99\"; automatically appends '\\0'.",
        "char b[] = {'C', '9', '9', '\\0'}; is identical in memory.",
        "char empty[20] = \"\"; creates a clean zero-filled empty string."
      ),
      syntax = "char a[] = \"Text\";\nchar b[10] = {'T', 'e', 'x', 't', '\\0'};",
      exampleSummary = "Initialize two strings with both forms and confirm identical output.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    char s1[] = \"GCC\";\n    char s2[] = {'G', 'C', 'C', '\\0'};\n    printf(\"s1=%s s2=%s\\n\", s1, s2);\n    return 0;\n}",
      expectedOutput = "s1=GCC s2=GCC",
      lineByLineExplanation = listOf(
        CLineExplanation("char s1[] = \"GCC\";", "Stores 'G', 'C', 'C', '\\0'."),
        CLineExplanation("char s2[] = {... '\\0'};", "Explicitly appends null terminator.")
      ),
      realWorldApplications = listOf("Initializing fixed protocol headers", "Building empty accumulator strings"),
      commonErrors = listOf("Writing char s[] = {'G','C','C'} without '\\0', causing garbage output in printf"),
      practiceQuestions = listOf("Initialize an empty 50-char buffer with \"\" and print its initial character code."),
      mcq = CLessonMcq("What goes wrong with char name[] = {'A', 'B', 'C'}; when printed with %s?", listOf("Won't compile", "Missing '\\0' causes printf to read past array bounds", "Prints backwards", "Prints ASCII codes"), 1, "Without '\\0', printf(\"%s\") continues reading adjacent stack memory until a 0 byte.")
    ),
    CLesson(
      id = "c_i_12", number = 12, level = CLevel.INTERMEDIATE, sectionTag = "Strings",
      topicName = "String Input and Output",
      introduction = "Reading words vs reading full sentences with spaces behaves very differently in C.",
      definition = "String I/O uses bounded scanf(\"%Ns\", buf) for single words, fgets(buf, sizeof(buf), stdin) for multi-word lines, and printf/puts for output.",
      detailedExplanation = "Never use deprecated gets() (removed in C11 due to buffer overflow). Always prefer fgets() for line input with spaces and strip any trailing '\\n' via strcspn().",
      importantPoints = listOf(
        "scanf(\"%49s\", str) reads until whitespace; do not pass &str for a char array.",
        "fgets(line, sizeof(line), stdin) preserves spaces and prevents buffer overflow.",
        "line[strcspn(line, \"\\n\")] = '\\0'; cleanly removes trailing newline from fgets()."
      ),
      syntax = "fgets(line, sizeof(line), stdin);\nline[strcspn(line, \"\\n\")] = '\\0';",
      exampleSummary = "Read a full sentence safely with fgets(), strip newline, and print it.",
      workingProgram = "#include <stdio.h>\n#include <string.h>\n\nint main(void) {\n    char line[80];\n    if (fgets(line, sizeof(line), stdin) != NULL) {\n        line[strcspn(line, \"\\n\")] = '\\0';\n        printf(\"Entered: [%s]\\n\", line);\n    }\n    return 0;\n}",
      expectedOutput = "Entered: [Learn C Fast]",
      sampleStdin = "Learn C Fast",
      lineByLineExplanation = listOf(
        CLineExplanation("fgets(line, sizeof(line), stdin)", "Reads at most 79 chars + '\\0' including spaces."),
        CLineExplanation("strcspn(line, \"\\n\")", "Finds newline index and replaces it with '\\0'.")
      ),
      realWorldApplications = listOf("Interactive CLI prompts", "Reading CSV lines from stdin/files"),
      commonErrors = listOf("Calling gets(buf) or unbounded scanf(\"%s\", buf)"),
      practiceQuestions = listOf("Read first and last name separately using %49s and print both."),
      mcq = CLessonMcq("Which function is recommended in modern C to read a line with spaces safely?", listOf("gets()", "fgets()", "scanf(\"%c\")", "putchar()"), 1, "fgets() enforces buffer size limits and handles spaces safely.")
    ),
    CLesson(
      id = "c_i_13", number = 13, level = CLevel.INTERMEDIATE, sectionTag = "Strings",
      topicName = "strlen()",
      introduction = "How do you know how many visible characters are inside a char[100] buffer?",
      definition = "strlen(s) in <string.h> counts and returns the number of characters before the terminating '\\0' as a size_t value.",
      detailedExplanation = "Unlike sizeof(buf) which returns total allocated array capacity (e.g., 100), strlen(buf) scans dynamically from index 0 up to '\\0'. Print size_t using %zu.",
      importantPoints = listOf(
        "strlen(\"Hi\") returns 2 (does NOT include '\\0').",
        "sizeof(\"Hi\") returns 3 (includes '\\0').",
        "Runs in O(n) time; avoid calling strlen(s) inside loop conditions repeatedly."
      ),
      syntax = "#include <string.h>\nsize_t len = strlen(str);",
      exampleSummary = "Compare strlen() character count against sizeof() array byte size.",
      workingProgram = "#include <stdio.h>\n#include <string.h>\n\nint main(void) {\n    char buf[50] = \"C Language\";\n    printf(\"strlen=%zu sizeof=%zu\\n\", strlen(buf), sizeof(buf));\n    return 0;\n}",
      expectedOutput = "strlen=10 sizeof=50",
      lineByLineExplanation = listOf(
        CLineExplanation("strlen(buf)", "Counts the 10 characters in \"C Language\"."),
        CLineExplanation("sizeof(buf)", "Reports total allocated array size (50 bytes).")
      ),
      realWorldApplications = listOf("Password minimum-length validation", "Allocating exact heap string copies (strlen(s) + 1)"),
      commonErrors = listOf("Writing for(int i = 0; i < strlen(s); i++) causing quadratic O(n^2) scanning if string changes"),
      practiceQuestions = listOf("Read a word and print its length plus its middle character."),
      mcq = CLessonMcq("What does strlen(\"Pbrain\") return?", listOf("7", "6", "5", "0"), 1, "strlen counts characters before '\\0', so \"Pbrain\" has length 6.")
    ),
    CLesson(
      id = "c_i_14", number = 14, level = CLevel.INTERMEDIATE, sectionTag = "Strings",
      topicName = "strcpy()",
      introduction = "In C, writing str2 = str1; does NOT copy array contents—it fails to compile on arrays.",
      definition = "strcpy(dest, src) in <string.h> copies characters from src into dest including the terminating '\\0'.",
      detailedExplanation = "You must ensure dest has enough space for strlen(src) + 1 bytes. For size-bounded copying, snprintf(dest, sizeof(dest), \"%s\", src) guarantees null termination safely.",
      importantPoints = listOf(
        "Argument order: destination first, source second (strcpy(dst, src)).",
        "Always check destination buffer capacity before copying.",
        "snprintf(dst, sizeof(dst), \"%s\", src) prevents truncation bugs without strncpy pitfalls."
      ),
      syntax = "strcpy(dest, src);\n// Safer alternative:\nsnprintf(dest, sizeof(dest), \"%s\", src);",
      exampleSummary = "Copy a source string into another array using strcpy().",
      workingProgram = "#include <stdio.h>\n#include <string.h>\n\nint main(void) {\n    char src[] = \"Bell Labs 1972\";\n    char dest[40];\n    strcpy(dest, src);\n    printf(\"Copied: %s\\n\", dest);\n    return 0;\n}",
      expectedOutput = "Copied: Bell Labs 1972",
      lineByLineExplanation = listOf(
        CLineExplanation("strcpy(dest, src);", "Copies all bytes up to and including '\\0' into dest.")
      ),
      realWorldApplications = listOf("Cloning configuration strings", "Building struct text fields"),
      commonErrors = listOf("Destination buffer too small, causing buffer overflow"),
      practiceQuestions = listOf("Use snprintf(buf, sizeof(buf), \"%s\", src) to copy safely into a 10-byte buffer."),
      mcq = CLessonMcq("Why can't you copy strings with dest = src; when both are char arrays?", listOf("C arrays are not assignable as a whole value", "Quotes are wrong", "Strings are integers", "Missing & operator"), 0, "Array names decay to non-modifiable pointers; use strcpy() or snprintf().")
    ),
    CLesson(
      id = "c_i_15", number = 15, level = CLevel.INTERMEDIATE, sectionTag = "Strings",
      topicName = "strcat()",
      introduction = "Joining first name and last name or building file paths requires appending strings together.",
      definition = "strcat(dest, src) appends a copy of src onto the end of dest, overwriting dest's original '\\0' and adding a new '\\0'.",
      detailedExplanation = "dest must already contain a valid null-terminated string and have sufficient free capacity for both strings combined plus the final '\\0'.",
      importantPoints = listOf(
        "Initializes dest cleanly (e.g., strcpy(dest, \"Hello\")) before strcat().",
        "Total capacity needed: strlen(dest) + strlen(src) + 1.",
        "strncat(dest, src, maxAppend) caps appended chars."
      ),
      syntax = "strcat(dest, src);",
      exampleSummary = "Build a full greeting by joining strings with strcat().",
      workingProgram = "#include <stdio.h>\n#include <string.h>\n\nint main(void) {\n    char full[50] = \"Hello, \";\n    strcat(full, \"C Coder!\");\n    printf(\"%s\\n\", full);\n    return 0;\n}",
      expectedOutput = "Hello, C Coder!",
      lineByLineExplanation = listOf(
        CLineExplanation("char full[50] = \"Hello, \";", "Has plenty of spare capacity beyond initial text."),
        CLineExplanation("strcat(full, \"C Coder!\");", "Appends right at index 7 where '\\0' was.")
      ),
      realWorldApplications = listOf("Constructing log messages", "Joining folder paths and filenames"),
      commonErrors = listOf("Calling strcat() on an uninitialized dest buffer that lacks an initial '\\0'"),
      practiceQuestions = listOf("Join firstName, a space \" \", and lastName into one buffer."),
      mcq = CLessonMcq("What must be true about dest before calling strcat(dest, src)?", listOf("dest can contain random uninitialized bytes", "dest must hold a valid '\\0'-terminated string and enough spare capacity", "dest must be const", "src must be empty"), 1, "strcat scans dest for its '\\0' first and needs room for the appended chars.")
    ),
    CLesson(
      id = "c_i_16", number = 16, level = CLevel.INTERMEDIATE, sectionTag = "Strings",
      topicName = "strcmp()",
      introduction = "Using s1 == s2 in C compares memory addresses—NOT whether two strings have the same letters!",
      definition = "strcmp(s1, s2) compares two strings lexicographically character-by-character and returns 0 if identical.",
      detailedExplanation = "strcmp returns 0 when s1 and s2 match completely, a negative integer if s1 comes before s2 in ASCII order, and a positive integer if s1 comes after s2.",
      importantPoints = listOf(
        "s1 == s2 compares pointers, NOT text content.",
        "strcmp(a, b) == 0 means exact equality.",
        "Case-sensitive: \"Admin\" != \"admin\" ('A' is ASCII 65, 'a' is 97)."
      ),
      syntax = "if (strcmp(a, b) == 0) { /* equal */ }",
      exampleSummary = "Verify username match and lexicographical ordering using strcmp().",
      workingProgram = "#include <stdio.h>\n#include <string.h>\n\nint main(void) {\n    char u[] = \"pbrain\", v[] = \"pbrain\";\n    printf(\"Same=%d\\n\", strcmp(u, v) == 0);\n    printf(\"Order(cat vs dog)=%s\\n\", strcmp(\"cat\", \"dog\") < 0 ? \"cat < dog\" : \"other\");\n    return 0;\n}",
      expectedOutput = "Same=1\nOrder(cat vs dog)=cat < dog",
      lineByLineExplanation = listOf(
        CLineExplanation("strcmp(u, v) == 0", "Checks character equality properly, returning 1 (true)."),
        CLineExplanation("strcmp(\"cat\", \"dog\") < 0", "'c' comes before 'd' so return value is negative.")
      ),
      realWorldApplications = listOf("Password and command matching", "Alphabetical sorting of names"),
      commonErrors = listOf("Writing if (strcmp(a, b)) thinking 0 means false (0 actually means EQUAL!)"),
      practiceQuestions = listOf("Check if user input equals \"exit\" to quit a command prompt."),
      mcq = CLessonMcq("What does strcmp(\"code\", \"code\") return?", listOf("1", "-1", "0", "4"), 2, "strcmp returns 0 when both strings are identical.")
    ),
    CLesson(
      id = "c_i_17", number = 17, level = CLevel.INTERMEDIATE, sectionTag = "Strings",
      topicName = "String Functions",
      introduction = "Beyond basic length/copy/compare, <string.h> and <ctype.h> provide search and tokenization tools.",
      definition = "Standard C string functions include strchr() (find character), strstr() (find substring), strncpy/snprintf, and character classifiers from <ctype.h>.",
      detailedExplanation = "strchr(s, ch) returns a pointer to the first occurrence of ch or NULL. strstr(haystack, needle) locates substrings. Combine with tolower/toupper from <ctype.h> for clean text processing.",
      importantPoints = listOf(
        "strchr(s, '@') checks whether '@' exists in an email string.",
        "strstr(text, \"sub\") returns NULL if substring is absent.",
        "Cast char to (unsigned char) when calling tolower(), toupper(), isdigit()."
      ),
      syntax = "char *pos = strstr(text, \"C\");\nchar *at = strchr(email, '@');",
      exampleSummary = "Search for a character and substring inside a sentence using strchr() and strstr().",
      workingProgram = "#include <stdio.h>\n#include <string.h>\n\nint main(void) {\n    const char *msg = \"Welcome to C Programming\";\n    char *found = strstr(msg, \"Programming\");\n    char *letter = strchr(msg, 'C');\n    printf(\"Substring=%s | IndexOfC=%ld\\n\", found ? \"Found\" : \"No\", (long)(letter - msg));\n    return 0;\n}",
      expectedOutput = "Substring=Found | IndexOfC=11",
      lineByLineExplanation = listOf(
        CLineExplanation("strstr(msg, \"Programming\")", "Returns non-NULL pointer if substring exists."),
        CLineExplanation("letter - msg", "Pointer subtraction gives exact 0-based index (11) of 'C'.")
      ),
      realWorldApplications = listOf("Log filtering and keyword search", "URL & email validation"),
      commonErrors = listOf("Dereferencing strstr()/strchr() result without checking for NULL first"),
      practiceQuestions = listOf("Check if an email string contains both '@' and '.' using strchr()."),
      mcq = CLessonMcq("What does strstr(s, \"xyz\") return when \"xyz\" is not found in s?", listOf("-1", "0 (zero index)", "NULL", "End of string"), 2, "strchr() and strstr() return NULL when no match is found.")
    )
  )
}
