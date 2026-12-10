package com.example.data

import com.example.model.CProgramCategory
import com.example.model.CStructuredProgram

object CProgramsPart2Data {

  val programs: List<CStructuredProgram> = listOf(
    // ---- STRING (51 - 60) ----
    CStructuredProgram(
      id = "c_p_051", number = 51, title = "String Length Without strlen()",
      category = CProgramCategory.STRING, difficulty = "Easy",
      problemDescription = "Count characters in a C string by scanning up to '\\0'.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    char s[100];\n    if (scanf(\"%99s\", s) == 1) {\n        int len = 0;\n        while (s[len] != '\\0') len++;\n        printf(\"Length = %d\\n\", len);\n    }\n    return 0;\n}",
      requiredInput = "Single word", sampleStdin = "Programming",
      expectedOutput = "Length = 11",
      explanation = "Stops when null terminator '\\0' is reached."
    ),
    CStructuredProgram(
      id = "c_p_052", number = 52, title = "Reverse String In-Place",
      category = CProgramCategory.STRING, difficulty = "Easy",
      problemDescription = "Reverse characters of a string in place.",
      sourceCode = "#include <stdio.h>\n#include <string.h>\n\nint main(void) {\n    char s[100];\n    if (scanf(\"%99s\", s) == 1) {\n        int l = 0, r = (int)strlen(s) - 1;\n        while (l < r) { char t = s[l]; s[l++] = s[r]; s[r--] = t; }\n        printf(\"%s\\n\", s);\n    }\n    return 0;\n}",
      requiredInput = "Single word", sampleStdin = "Pbrain",
      expectedOutput = "niarbP",
      explanation = "Two-pointer swap from both ends toward the middle."
    ),
    CStructuredProgram(
      id = "c_p_053", number = 53, title = "Palindrome String Check",
      category = CProgramCategory.STRING, difficulty = "Easy",
      problemDescription = "Check whether a word reads the same forwards and backwards.",
      sourceCode = "#include <stdio.h>\n#include <string.h>\n\nint main(void) {\n    char s[100];\n    if (scanf(\"%99s\", s) == 1) {\n        int l = 0, r = (int)strlen(s) - 1, ok = 1;\n        while (l < r) if (s[l++] != s[r--]) { ok = 0; break; }\n        printf(\"%s\\n\", ok ? \"Palindrome\" : \"Not Palindrome\");\n    }\n    return 0;\n}",
      requiredInput = "Single word", sampleStdin = "radar",
      expectedOutput = "Palindrome",
      explanation = "Compares symmetric characters until mismatch or pointers cross."
    ),
    CStructuredProgram(
      id = "c_p_054", number = 54, title = "Count Vowels and Consonants",
      category = CProgramCategory.STRING, difficulty = "Easy",
      problemDescription = "Count vowels and consonants in an input word.",
      sourceCode = "#include <stdio.h>\n#include <ctype.h>\n\nint main(void) {\n    char s[100];\n    if (scanf(\"%99s\", s) == 1) {\n        int v = 0, c = 0;\n        for (int i = 0; s[i]; i++) {\n            char ch = (char)tolower((unsigned char)s[i]);\n            if (isalpha((unsigned char)ch)) {\n                if (ch=='a'||ch=='e'||ch=='i'||ch=='o'||ch=='u') v++; else c++;\n            }\n        }\n        printf(\"Vowels=%d Consonants=%d\\n\", v, c);\n    }\n    return 0;\n}",
      requiredInput = "Single word", sampleStdin = "Computer",
      expectedOutput = "Vowels=3 Consonants=5",
      explanation = "Classifies alphabetic characters case-insensitively."
    ),
    CStructuredProgram(
      id = "c_p_055", number = 55, title = "Copy & Concatenate Strings",
      category = CProgramCategory.STRING, difficulty = "Easy",
      problemDescription = "Demonstrate strcpy() and strcat() from <string.h>.",
      sourceCode = "#include <stdio.h>\n#include <string.h>\n\nint main(void) {\n    char a[100], b[50], out[100];\n    if (scanf(\"%49s %49s\", a, b) == 2) {\n        strcpy(out, a);\n        strcat(out, \"_\");\n        strcat(out, b);\n        printf(\"%s\\n\", out);\n    }\n    return 0;\n}",
      requiredInput = "Two words", sampleStdin = "Hello C",
      expectedOutput = "Hello_C",
      explanation = "strcpy initializes destination buffer; strcat appends onto its end."
    ),
    CStructuredProgram(
      id = "c_p_056", number = 56, title = "Compare Two Strings with strcmp()",
      category = CProgramCategory.STRING, difficulty = "Easy",
      problemDescription = "Compare two strings lexicographically using strcmp().",
      sourceCode = "#include <stdio.h>\n#include <string.h>\n\nint main(void) {\n    char a[50], b[50];\n    if (scanf(\"%49s %49s\", a, b) == 2) {\n        int cmp = strcmp(a, b);\n        if (cmp == 0) printf(\"Equal\\n\");\n        else if (cmp < 0) printf(\"%s comes before %s\\n\", a, b);\n        else printf(\"%s comes after %s\\n\", a, b);\n    }\n    return 0;\n}",
      requiredInput = "Two words", sampleStdin = "apple banana",
      expectedOutput = "apple comes before banana",
      explanation = "strcmp returns 0 if equal, <0 if first is smaller, >0 if larger."
    ),
    CStructuredProgram(
      id = "c_p_057", number = 57, title = "Convert String to Uppercase",
      category = CProgramCategory.STRING, difficulty = "Easy",
      problemDescription = "Transform all lowercase letters in a string to uppercase.",
      sourceCode = "#include <stdio.h>\n#include <ctype.h>\n\nint main(void) {\n    char s[100];\n    if (scanf(\"%99s\", s) == 1) {\n        for (int i = 0; s[i]; i++) s[i] = (char)toupper((unsigned char)s[i]);\n        printf(\"%s\\n\", s);\n    }\n    return 0;\n}",
      requiredInput = "Word", sampleStdin = "pbrainC",
      expectedOutput = "PBRAINC",
      explanation = "toupper() converts 'a'..'z' safely to 'A'..'Z'."
    ),
    CStructuredProgram(
      id = "c_p_058", number = 58, title = "Character Frequency Counter",
      category = CProgramCategory.STRING, difficulty = "Medium",
      problemDescription = "Count frequency of each lowercase English letter inside a word.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    char s[100];\n    int freq[26] = {0};\n    if (scanf(\"%99s\", s) == 1) {\n        for (int i = 0; s[i]; i++) if (s[i] >= 'a' && s[i] <= 'z') freq[s[i] - 'a']++;\n        for (int i = 0; i < 26; i++) if (freq[i] > 0) printf(\"%c:%d \", 'a' + i, freq[i]);\n        printf(\"\\n\");\n    }\n    return 0;\n}",
      requiredInput = "Lowercase word", sampleStdin = "banana",
      expectedOutput = "a:3 b:1 n:2 ",
      explanation = "Maps 'a'..'z' into indices 0..25 to count occurrences in O(n)."
    ),
    CStructuredProgram(
      id = "c_p_059", number = 59, title = "Anagram Checker",
      category = CProgramCategory.STRING, difficulty = "Medium",
      problemDescription = "Verify if two words contain the exact same character multiset.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    char a[100], b[100];\n    int cnt[256] = {0};\n    if (scanf(\"%99s %99s\", a, b) == 2) {\n        for (int i = 0; a[i]; i++) cnt[(unsigned char)a[i]]++;\n        for (int i = 0; b[i]; i++) cnt[(unsigned char)b[i]]--;\n        int ok = 1;\n        for (int i = 0; i < 256; i++) if (cnt[i] != 0) ok = 0;\n        printf(\"%s\\n\", ok ? \"Anagrams\" : \"Not Anagrams\");\n    }\n    return 0;\n}",
      requiredInput = "Two words", sampleStdin = "listen silent",
      expectedOutput = "Anagrams",
      explanation = "Increments counts from first string and decrements from second."
    ),
    CStructuredProgram(
      id = "c_p_060", number = 60, title = "Remove Spaces from Line Using fgets()",
      category = CProgramCategory.STRING, difficulty = "Easy",
      problemDescription = "Read a full line safely with fgets() and strip spaces.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    char line[120];\n    if (fgets(line, sizeof(line), stdin) != NULL) {\n        for (int i = 0; line[i] && line[i] != '\\n'; i++) {\n            if (line[i] != ' ') putchar(line[i]);\n        }\n        putchar('\\n');\n    }\n    return 0;\n}",
      requiredInput = "Text line with spaces", sampleStdin = "C is fast",
      expectedOutput = "Cisfast",
      explanation = "fgets preserves spaces unlike %s scanf, and putchar prints non-space chars."
    ),

    // ---- FUNCTION (61 - 70) ----
    CStructuredProgram(
      id = "c_p_061", number = 61, title = "Function Prototype and Call",
      category = CProgramCategory.FUNCTION, difficulty = "Easy",
      problemDescription = "Declare a function prototype before main() and define it after main().",
      sourceCode = "#include <stdio.h>\n\nint square(int x);\n\nint main(void) {\n    int n;\n    if (scanf(\"%d\", &n) == 1) printf(\"Square = %d\\n\", square(n));\n    return 0;\n}\n\nint square(int x) { return x * x; }",
      requiredInput = "One integer", sampleStdin = "9",
      expectedOutput = "Square = 81",
      explanation = "Prototype tells compiler square(int) returns int before main calls it."
    ),
    CStructuredProgram(
      id = "c_p_062", number = 62, title = "Call by Value Demonstration",
      category = CProgramCategory.FUNCTION, difficulty = "Easy",
      problemDescription = "Show that modifying a by-value parameter leaves caller's variable unchanged.",
      sourceCode = "#include <stdio.h>\n\nvoid addTen(int x) { x += 10; printf(\"Inside: %d\\n\", x); }\n\nint main(void) {\n    int val = 5;\n    addTen(val);\n    printf(\"Caller: %d\\n\", val);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Inside: 15\nCaller: 5",
      explanation = "Parameter x receives a copy of val."
    ),
    CStructuredProgram(
      id = "c_p_063", number = 63, title = "Recursive Factorial",
      category = CProgramCategory.FUNCTION, difficulty = "Easy",
      problemDescription = "Compute N! using a recursive function with base case n <= 1.",
      sourceCode = "#include <stdio.h>\n\nlong long fact(int n) {\n    if (n <= 1) return 1;\n    return n * fact(n - 1);\n}\n\nint main(void) {\n    int n;\n    if (scanf(\"%d\", &n) == 1) printf(\"%lld\\n\", fact(n));\n    return 0;\n}",
      requiredInput = "Non-negative integer N", sampleStdin = "5",
      expectedOutput = "120",
      explanation = "Unwinds n * (n-1) * ... * 1 from base case."
    ),
    CStructuredProgram(
      id = "c_p_064", number = 64, title = "Recursive Fibonacci Term",
      category = CProgramCategory.FUNCTION, difficulty = "Easy",
      problemDescription = "Return the N-th Fibonacci number recursively.",
      sourceCode = "#include <stdio.h>\n\nint fib(int n) {\n    if (n <= 1) return n;\n    return fib(n - 1) + fib(n - 2);\n}\n\nint main(void) {\n    int n;\n    if (scanf(\"%d\", &n) == 1) printf(\"Fib(%d) = %d\\n\", n, fib(n));\n    return 0;\n}",
      requiredInput = "Index N", sampleStdin = "7",
      expectedOutput = "Fib(7) = 13",
      explanation = "Classic branching recursion with base cases n=0 and n=1."
    ),
    CStructuredProgram(
      id = "c_p_065", number = 65, title = "Recursive Sum of Digits",
      category = CProgramCategory.FUNCTION, difficulty = "Easy",
      problemDescription = "Sum all digits of an integer recursively.",
      sourceCode = "#include <stdio.h>\n\nint sumDigits(int n) {\n    if (n == 0) return 0;\n    return (n % 10) + sumDigits(n / 10);\n}\n\nint main(void) {\n    int n;\n    if (scanf(\"%d\", &n) == 1) printf(\"%d\\n\", sumDigits(n));\n    return 0;\n}",
      requiredInput = "Positive integer", sampleStdin = "4321",
      expectedOutput = "10",
      explanation = "Adds last digit n%10 to recursive sum of remaining prefix n/10."
    ),
    CStructuredProgram(
      id = "c_p_066", number = 66, title = "Recursive Power Function",
      category = CProgramCategory.FUNCTION, difficulty = "Medium",
      problemDescription = "Compute x^n using fast divide-and-conquer recursion.",
      sourceCode = "#include <stdio.h>\n\nlong long fastPow(long long x, int n) {\n    if (n == 0) return 1;\n    long long half = fastPow(x, n / 2);\n    return (n % 2 == 0) ? half * half : x * half * half;\n}\n\nint main(void) {\n    long long x; int n;\n    if (scanf(\"%lld %d\", &x, &n) == 2) printf(\"%lld\\n\", fastPow(x, n));\n    return 0;\n}",
      requiredInput = "Base x and exponent n", sampleStdin = "3 5",
      expectedOutput = "243",
      explanation = "Halves exponent each call, running in O(log n) multiplications."
    ),
    CStructuredProgram(
      id = "c_p_067", number = 67, title = "Static Variable Call Counter",
      category = CProgramCategory.FUNCTION, difficulty = "Easy",
      problemDescription = "Persist function call count across invocations using a static local variable.",
      sourceCode = "#include <stdio.h>\n\nvoid ping(void) {\n    static int count = 0;\n    count++;\n    printf(\"Ping #%d\\n\", count);\n}\n\nint main(void) {\n    ping(); ping(); ping();\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Ping #1\nPing #2\nPing #3",
      explanation = "static local initializes once and keeps its state between calls."
    ),
    CStructuredProgram(
      id = "c_p_068", number = 68, title = "Passing Array to Function",
      category = CProgramCategory.FUNCTION, difficulty = "Easy",
      problemDescription = "Compute array maximum inside a helper taking array pointer and length.",
      sourceCode = "#include <stdio.h>\n\nint findMax(const int a[], int n) {\n    int m = a[0];\n    for (int i = 1; i < n; i++) if (a[i] > m) m = a[i];\n    return m;\n}\n\nint main(void) {\n    int nums[] = {15, 72, 34, 91, 48};\n    printf(\"Max = %d\\n\", findMax(nums, 5));\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Max = 91",
      explanation = "Because arrays decay to pointers, always pass element count 'n' alongside."
    ),
    CStructuredProgram(
      id = "c_p_069", number = 69, title = "Euclidean GCD Function",
      category = CProgramCategory.FUNCTION, difficulty = "Easy",
      problemDescription = "Return GCD of two integers via recursive function.",
      sourceCode = "#include <stdio.h>\n\nint gcd(int a, int b) { return b == 0 ? a : gcd(b, a % b); }\n\nint main(void) {\n    int a, b;\n    if (scanf(\"%d %d\", &a, &b) == 2) printf(\"GCD = %d\\n\", gcd(a, b));\n    return 0;\n}",
      requiredInput = "Two positive integers", sampleStdin = "56 98",
      expectedOutput = "GCD = 14",
      explanation = "Clean one-line recursive Euclidean reduction."
    ),
    CStructuredProgram(
      id = "c_p_070", number = 70, title = "Tower of Hanoi (3 Disks)",
      category = CProgramCategory.FUNCTION, difficulty = "Medium",
      problemDescription = "Print step-by-step disk moves for Tower of Hanoi puzzle.",
      sourceCode = "#include <stdio.h>\n\nvoid hanoi(int n, char from, char to, char aux) {\n    if (n == 0) return;\n    hanoi(n - 1, from, aux, to);\n    printf(\"Move %d: %c -> %c\\n\", n, from, to);\n    hanoi(n - 1, aux, to, from);\n}\n\nint main(void) {\n    hanoi(2, 'A', 'C', 'B');\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Move 1: A -> B\nMove 2: A -> C\nMove 1: B -> C",
      explanation = "Moves top n-1 disks to auxiliary peg, bottom disk to destination, then n-1 back."
    ),

    // ---- POINTER (71 - 80) ----
    CStructuredProgram(
      id = "c_p_071", number = 71, title = "Pointer Declaration & Dereference",
      category = CProgramCategory.POINTER, difficulty = "Easy",
      problemDescription = "Read and modify a variable indirectly through a pointer.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int x = 25;\n    int *ptr = &x;\n    printf(\"Initial: %d\\n\", *ptr);\n    *ptr = 90;\n    printf(\"Updated: %d\\n\", x);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Initial: 25\nUpdated: 90",
      explanation = "& takes address of x; *ptr reads and writes the value at that address."
    ),
    CStructuredProgram(
      id = "c_p_072", number = 72, title = "Swap Using Pointers (Call by Address)",
      category = CProgramCategory.POINTER, difficulty = "Easy",
      problemDescription = "Write a swap() function accepting int* pointers to mutate caller variables.",
      sourceCode = "#include <stdio.h>\n\nvoid swap(int *a, int *b) {\n    int t = *a; *a = *b; *b = t;\n}\n\nint main(void) {\n    int x = 11, y = 99;\n    swap(&x, &y);\n    printf(\"x=%d y=%d\\n\", x, y);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "x=99 y=11",
      explanation = "Dereferencing *a and *b modifies caller memory directly."
    ),
    CStructuredProgram(
      id = "c_p_073", number = 73, title = "Array Traversal via Pointer Arithmetic",
      category = CProgramCategory.POINTER, difficulty = "Easy",
      problemDescription = "Sum an array by advancing an int* pointer instead of indexing.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int arr[] = {4, 8, 12, 16, 20};\n    int *p = arr, sum = 0;\n    for (int i = 0; i < 5; i++) {\n        sum += *(p + i);\n    }\n    printf(\"Sum = %d\\n\", sum);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Sum = 60",
      explanation = "*(p + i) advances by i * sizeof(int) bytes cleanly."
    ),
    CStructuredProgram(
      id = "c_p_074", number = 74, title = "Pointer to Pointer (Double Pointer)",
      category = CProgramCategory.POINTER, difficulty = "Medium",
      problemDescription = "Access an integer through both single and double pointers.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int val = 77;\n    int *p = &val;\n    int **pp = &p;\n    printf(\"val=%d *p=%d **pp=%d\\n\", val, *p, **pp);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "val=77 *p=77 **pp=77",
      explanation = "**pp dereferences pp -> p -> val."
    ),
    CStructuredProgram(
      id = "c_p_075", number = 75, title = "Void Pointer & Generic Casting",
      category = CProgramCategory.POINTER, difficulty = "Medium",
      problemDescription = "Store addresses of both int and double inside a generic void* pointer.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int a = 15;\n    double b = 3.14;\n    void *vp = &a;\n    printf(\"int: %d\\n\", *(int *)vp);\n    vp = &b;\n    printf(\"double: %.2f\\n\", *(double *)vp);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "int: 15\ndouble: 3.14",
      explanation = "Cast void* to the matching typed pointer before dereferencing."
    ),
    CStructuredProgram(
      id = "c_p_076", number = 76, title = "Function Pointer Dispatch",
      category = CProgramCategory.POINTER, difficulty = "Medium",
      problemDescription = "Store and invoke arithmetic functions through a function pointer.",
      sourceCode = "#include <stdio.h>\n\nint add(int a, int b) { return a + b; }\nint mul(int a, int b) { return a * b; }\n\nint main(void) {\n    int (*op)(int, int) = add;\n    printf(\"Add: %d\\n\", op(6, 4));\n    op = mul;\n    printf(\"Mul: %d\\n\", op(6, 4));\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Add: 10\nMul: 24",
      explanation = "op points dynamically to any matching int(int, int) function."
    ),
    CStructuredProgram(
      id = "c_p_077", number = 77, title = "Dynamic Array with malloc() and free()",
      category = CProgramCategory.POINTER, difficulty = "Medium",
      problemDescription = "Allocate an array on the heap, populate squares, print, and free.",
      sourceCode = "#include <stdio.h>\n#include <stdlib.h>\n\nint main(void) {\n    int n = 4;\n    int *arr = (int *)malloc((size_t)n * sizeof(int));\n    if (!arr) return 1;\n    for (int i = 0; i < n; i++) arr[i] = (i + 1) * (i + 1);\n    for (int i = 0; i < n; i++) printf(\"%s%d\", i ? \" \" : \"\", arr[i]);\n    printf(\"\\n\");\n    free(arr);\n    arr = NULL;\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "1 4 9 16",
      explanation = "Checks NULL return, uses heap array, frees it, and resets pointer to NULL."
    ),
    CStructuredProgram(
      id = "c_p_078", number = 78, title = "Zero-Initialized Memory via calloc()",
      category = CProgramCategory.POINTER, difficulty = "Medium",
      problemDescription = "Allocate zeroed array using calloc() and verify default zeros.",
      sourceCode = "#include <stdio.h>\n#include <stdlib.h>\n\nint main(void) {\n    int *arr = (int *)calloc(4, sizeof(int));\n    if (!arr) return 1;\n    arr[2] = 50;\n    printf(\"%d %d %d %d\\n\", arr[0], arr[1], arr[2], arr[3]);\n    free(arr);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "0 0 50 0",
      explanation = "calloc guarantees all bits are initialized to 0."
    ),
    CStructuredProgram(
      id = "c_p_079", number = 79, title = "Resize Heap Buffer with realloc()",
      category = CProgramCategory.POINTER, difficulty = "Medium",
      problemDescription = "Grow an existing heap array safely using realloc().",
      sourceCode = "#include <stdio.h>\n#include <stdlib.h>\n\nint main(void) {\n    int *a = (int *)malloc(2 * sizeof(int));\n    if (!a) return 1;\n    a[0] = 10; a[1] = 20;\n    int *tmp = (int *)realloc(a, 4 * sizeof(int));\n    if (!tmp) { free(a); return 1; }\n    a = tmp;\n    a[2] = 30; a[3] = 40;\n    printf(\"%d %d %d %d\\n\", a[0], a[1], a[2], a[3]);\n    free(a);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "10 20 30 40",
      explanation = "Assigns realloc() into temp pointer first so original pointer isn't lost on failure."
    ),
    CStructuredProgram(
      id = "c_p_080", number = 80, title = "String Copy Using Char Pointers",
      category = CProgramCategory.POINTER, difficulty = "Easy",
      problemDescription = "Copy a C string using pointer increment loop.",
      sourceCode = "#include <stdio.h>\n\nvoid copyStr(char *dst, const char *src) {\n    while ((*dst++ = *src++) != '\\0');\n}\n\nint main(void) {\n    char out[40];\n    copyStr(out, \"PointersRock\");\n    printf(\"%s\\n\", out);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "PointersRock",
      explanation = "Copies character-by-character including terminating '\\0'."
    ),

    // ---- STRUCT & UNION (81 - 90) ----
    CStructuredProgram(
      id = "c_p_081", number = 81, title = "Basic Struct Record",
      category = CProgramCategory.STRUCT_UNION, difficulty = "Easy",
      problemDescription = "Create and display a Student struct using dot operator.",
      sourceCode = "#include <stdio.h>\n\nstruct Student { int id; char name[20]; float gpa; };\n\nint main(void) {\n    struct Student s = {101, \"Kiran\", 9.1f};\n    printf(\"ID:%d Name:%s GPA:%.1f\\n\", s.id, s.name, s.gpa);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "ID:101 Name:Kiran GPA:9.1",
      explanation = "Groups related heterogeneous fields into a single Student record."
    ),
    CStructuredProgram(
      id = "c_p_082", number = 82, title = "Nested Structure (Employee + Date)",
      category = CProgramCategory.STRUCT_UNION, difficulty = "Easy",
      problemDescription = "Embed a Date struct inside an Employee struct.",
      sourceCode = "#include <stdio.h>\n\nstruct Date { int day, month, year; };\nstruct Emp { char name[20]; struct Date joined; };\n\nint main(void) {\n    struct Emp e = {\"Asha\", {15, 8, 2024}};\n    printf(\"%s joined on %02d-%02d-%d\\n\", e.name, e.joined.day, e.joined.month, e.joined.year);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Asha joined on 15-08-2024",
      explanation = "Nested member fields are accessed via chained dots (e.joined.day)."
    ),
    CStructuredProgram(
      id = "c_p_083", number = 83, title = "Array of Structures Sorting",
      category = CProgramCategory.STRUCT_UNION, difficulty = "Medium",
      problemDescription = "Sort an array of Product structs by price ascending.",
      sourceCode = "#include <stdio.h>\n\ntypedef struct { char name[20]; int price; } Product;\n\nint main(void) {\n    Product p[3] = {{\"Pen\", 20}, {\"Laptop\", 50000}, {\"Notebook\", 60}};\n    for (int i = 0; i < 2; i++) for (int j = 0; j < 2 - i; j++) {\n        if (p[j].price > p[j + 1].price) { Product t = p[j]; p[j] = p[j + 1]; p[j + 1] = t; }\n    }\n    for (int i = 0; i < 3; i++) printf(\"%s:%d \", p[i].name, p[i].price);\n    printf(\"\\n\");\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Pen:20 Notebook:60 Laptop:50000 ",
      explanation = "Assigning struct variables copies the entire struct cleanly."
    ),
    CStructuredProgram(
      id = "c_p_084", number = 84, title = "Pointer to Struct Using Arrow Operator",
      category = CProgramCategory.STRUCT_UNION, difficulty = "Easy",
      problemDescription = "Modify struct fields inside a function using -> operator.",
      sourceCode = "#include <stdio.h>\n\ntypedef struct { int x, y; } Point;\n\nvoid move(Point *pt, int dx, int dy) { pt->x += dx; pt->y += dy; }\n\nint main(void) {\n    Point p = {3, 4};\n    move(&p, 5, -1);\n    printf(\"(%d, %d)\\n\", p.x, p.y);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "(8, 3)",
      explanation = "pt->x is clean shorthand for (*pt).x."
    ),
    CStructuredProgram(
      id = "c_p_085", number = 85, title = "Union Memory Sharing Demo",
      category = CProgramCategory.STRUCT_UNION, difficulty = "Medium",
      problemDescription = "Show how union members share the exact same memory space.",
      sourceCode = "#include <stdio.h>\n\nunion Data {\n    int i;\n    float f;\n};\n\nint main(void) {\n    union Data d;\n    d.i = 42;\n    printf(\"int: %d\\n\", d.i);\n    d.f = 9.5f;\n    printf(\"float: %.1f (Union size=%zu)\\n\", d.f, sizeof(d));\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "int: 42\nfloat: 9.5 (Union size=4)",
      explanation = "Writing d.f overwrites the bytes shared with d.i."
    ),
    CStructuredProgram(
      id = "c_p_086", number = 86, title = "Enumeration Status Machine",
      category = CProgramCategory.STRUCT_UNION, difficulty = "Easy",
      problemDescription = "Represent order states cleanly with enum.",
      sourceCode = "#include <stdio.h>\n\nenum OrderState { PLACED = 1, SHIPPED, DELIVERED };\n\nint main(void) {\n    enum OrderState st = DELIVERED;\n    printf(\"State code: %d\\n\", st);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "State code: 3",
      explanation = "Enum constants auto-increment from 1 -> 2 -> 3."
    ),
    CStructuredProgram(
      id = "c_p_087", number = 87, title = "Bit Fields Flags Struct",
      category = CProgramCategory.STRUCT_UNION, difficulty = "Medium",
      problemDescription = "Pack boolean permissions tightly inside bit-field struct.",
      sourceCode = "#include <stdio.h>\n\nstruct Perms {\n    unsigned int read : 1;\n    unsigned int write : 1;\n    unsigned int exec : 1;\n};\n\nint main(void) {\n    struct Perms p = {1, 1, 0};\n    printf(\"r=%u w=%u x=%u\\n\", p.read, p.write, p.exec);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "r=1 w=1 x=0",
      explanation = "Each 1-bit field holds values 0 or 1."
    ),
    CStructuredProgram(
      id = "c_p_088", number = 88, title = "Complex Number Addition with Struct",
      category = CProgramCategory.STRUCT_UNION, difficulty = "Easy",
      problemDescription = "Add two complex numbers (real + imag*i) returning a struct.",
      sourceCode = "#include <stdio.h>\n\ntypedef struct { double r, i; } Complex;\n\nComplex add(Complex a, Complex b) { Complex res = {a.r + b.r, a.i + b.i}; return res; }\n\nint main(void) {\n    Complex c1 = {2.5, 3.0}, c2 = {1.5, 4.5};\n    Complex c3 = add(c1, c2);\n    printf(\"%.1f + %.1fi\\n\", c3.r, c3.i);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "4.0 + 7.5i",
      explanation = "Functions in C can accept and return structs directly by value."
    ),
    CStructuredProgram(
      id = "c_p_089", number = 89, title = "Tagged Union Variant Type",
      category = CProgramCategory.STRUCT_UNION, difficulty = "Medium",
      problemDescription = "Combine enum tag + union to safely store multiple types.",
      sourceCode = "#include <stdio.h>\n\ntypedef enum { INT_VAL, DOUBLE_VAL } Tag;\ntypedef struct {\n    Tag type;\n    union { int i; double d; } val;\n} Variant;\n\nint main(void) {\n    Variant v = { DOUBLE_VAL, { .d = 12.75 } };\n    if (v.type == INT_VAL) printf(\"%d\\n\", v.val.i);\n    else printf(\"%.2f\\n\", v.val.d);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "12.75",
      explanation = "Tag tracks which union field is currently active."
    ),
    CStructuredProgram(
      id = "c_p_090", number = 90, title = "Typedef Function Pointer Comparator",
      category = CProgramCategory.STRUCT_UNION, difficulty = "Medium",
      problemDescription = "Use typedef to define readable callback type and sort integers with qsort.",
      sourceCode = "#include <stdio.h>\n#include <stdlib.h>\n\nint cmpAsc(const void *a, const void *b) {\n    return (*(const int *)a - *(const int *)b);\n}\n\nint main(void) {\n    int a[] = {30, 10, 50, 20};\n    qsort(a, 4, sizeof(int), cmpAsc);\n    printf(\"%d %d %d %d\\n\", a[0], a[1], a[2], a[3]);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "10 20 30 50",
      explanation = "<stdlib.h> qsort sorts any element array using a generic void* comparator."
    ),

    // ---- ADVANCED (91 - 96) ----
    CStructuredProgram(
      id = "c_p_091", number = 91, title = "Preprocessor Macro & Conditional Compilation",
      category = CProgramCategory.ADVANCED, difficulty = "Easy",
      problemDescription = "Use #define macro and #ifdef block cleanly.",
      sourceCode = "#include <stdio.h>\n#define MAX_OF(a, b) (((a) > (b)) ? (a) : (b))\n#define ENABLE_INFO\n\nint main(void) {\n#ifdef ENABLE_INFO\n    printf(\"Max(18, 42) = %d\\n\", MAX_OF(18, 42));\n#endif\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Max(18, 42) = 42",
      explanation = "Parentheses around macro parameters guard against operator-precedence bugs."
    ),
    CStructuredProgram(
      id = "c_p_092", number = 92, title = "Write & Read Text File (fopen/fprintf/fgets)",
      category = CProgramCategory.ADVANCED, difficulty = "Medium",
      problemDescription = "Write formatted lines to demo.txt, close, then read back.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    FILE *fp = fopen(\"demo.txt\", \"w\");\n    if (!fp) return 1;\n    fprintf(fp, \"Pbrain C File IO\\nScore: 100\\n\");\n    fclose(fp);\n\n    fp = fopen(\"demo.txt\", \"r\");\n    if (!fp) return 1;\n    char line[64];\n    while (fgets(line, sizeof(line), fp) != NULL) {\n        printf(\"%s\", line);\n    }\n    fclose(fp);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Pbrain C File IO\nScore: 100",
      explanation = "Always check fopen() for NULL and fclose() when finished reading or writing."
    ),
    CStructuredProgram(
      id = "c_p_093", number = 93, title = "Singly Linked List Insert & Print",
      category = CProgramCategory.ADVANCED, difficulty = "Hard",
      problemDescription = "Build a dynamic singly linked list with 3 nodes and free it cleanly.",
      sourceCode = "#include <stdio.h>\n#include <stdlib.h>\n\nstruct Node { int data; struct Node *next; };\n\nstruct Node* pushFront(struct Node *head, int val) {\n    struct Node *n = (struct Node *)malloc(sizeof(struct Node));\n    n->data = val; n->next = head;\n    return n;\n}\n\nint main(void) {\n    struct Node *head = NULL;\n    head = pushFront(head, 30);\n    head = pushFront(head, 20);\n    head = pushFront(head, 10);\n    for (struct Node *cur = head; cur != NULL; cur = cur->next) {\n        printf(\"%d%s\", cur->data, cur->next ? \" -> \" : \" -> NULL\\n\");\n    }\n    while (head) { struct Node *tmp = head; head = head->next; free(tmp); }\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "10 -> 20 -> 30 -> NULL",
      explanation = "Allocates each node dynamically and traverses via next pointer."
    ),
    CStructuredProgram(
      id = "c_p_094", number = 94, title = "Stack Operations Using Array",
      category = CProgramCategory.ADVANCED, difficulty = "Medium",
      problemDescription = "Implement LIFO push and pop stack operations.",
      sourceCode = "#include <stdio.h>\n#define CAP 10\n\nint main(void) {\n    int st[CAP], top = -1;\n    st[++top] = 10; st[++top] = 20; st[++top] = 30;\n    printf(\"Pop: %d\\n\", st[top--]);\n    printf(\"Top now: %d\\n\", st[top]);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Pop: 30\nTop now: 20",
      explanation = "top tracks highest occupied stack index (-1 when empty)."
    ),
    CStructuredProgram(
      id = "c_p_095", number = 95, title = "Queue Operations Using Circular Buffer",
      category = CProgramCategory.ADVANCED, difficulty = "Medium",
      problemDescription = "Implement FIFO enqueue and dequeue on a fixed circular array.",
      sourceCode = "#include <stdio.h>\n#define CAP 5\n\nint main(void) {\n    int q[CAP], front = 0, rear = 0, cnt = 0;\n    q[rear] = 100; rear = (rear + 1) % CAP; cnt++;\n    q[rear] = 200; rear = (rear + 1) % CAP; cnt++;\n    printf(\"Dequeued: %d\\n\", q[front]); front = (front + 1) % CAP; cnt--;\n    printf(\"Front now: %d (Count=%d)\\n\", q[front], cnt);\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Dequeued: 100\nFront now: 200 (Count=1)",
      explanation = "Modulo arithmetic wraps rear and front pointers smoothly."
    ),
    CStructuredProgram(
      id = "c_p_096", number = 96, title = "Binary Search Algorithm",
      category = CProgramCategory.ADVANCED, difficulty = "Medium",
      problemDescription = "Locate a target inside a sorted array in O(log n) steps.",
      sourceCode = "#include <stdio.h>\n\nint bsearchInt(const int a[], int n, int target) {\n    int lo = 0, hi = n - 1;\n    while (lo <= hi) {\n        int mid = lo + (hi - lo) / 2;\n        if (a[mid] == target) return mid;\n        if (a[mid] < target) lo = mid + 1;\n        else hi = mid - 1;\n    }\n    return -1;\n}\n\nint main(void) {\n    int a[] = {5, 12, 19, 27, 35, 48};\n    printf(\"Found 27 at index: %d\\n\", bsearchInt(a, 6, 27));\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Found 27 at index: 3",
      explanation = "Halves search interval after comparing middle element."
    ),

    // ---- MINI PROJECT PREVIEWS (97 - 100) ----
    CStructuredProgram(
      id = "c_p_097", number = 97, title = "Student Grade Sheet Generator",
      category = CProgramCategory.MINI_PROJECT, difficulty = "Intermediate",
      problemDescription = "Print a compact multi-student result report with pass/fail remarks.",
      sourceCode = "#include <stdio.h>\n\nstruct Record { char name[20]; int score; };\n\nint main(void) {\n    struct Record cls[3] = {{\"Arjun\", 92}, {\"Neha\", 34}, {\"Kiran\", 76}};\n    for (int i = 0; i < 3; i++) {\n        printf(\"%-6s | %3d | %s\\n\", cls[i].name, cls[i].score, cls[i].score >= 40 ? \"PASS\" : \"FAIL\");\n    }\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Arjun  |  92 | PASS\nNeha   |  34 | FAIL\nKiran  |  76 | PASS",
      explanation = "Combines struct arrays with formatted %-6s / %3d columns."
    ),
    CStructuredProgram(
      id = "c_p_098", number = 98, title = "ATM Pin Verification & Balance Check",
      category = CProgramCategory.MINI_PROJECT, difficulty = "Easy",
      problemDescription = "Validate a 4-digit PIN and print account balance.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    const int VALID_PIN = 4321;\n    int pin;\n    double bal = 12500.50;\n    if (scanf(\"%d\", &pin) == 1) {\n        if (pin == VALID_PIN) printf(\"PIN Verified! Balance: %.2f\\n\", bal);\n        else printf(\"Incorrect PIN! Access Denied.\\n\");\n    }\n    return 0;\n}",
      requiredInput = "4-digit PIN", sampleStdin = "4321",
      expectedOutput = "PIN Verified! Balance: 12500.50",
      explanation = "Uses constant validation check before exposing balance."
    ),
    CStructuredProgram(
      id = "c_p_099", number = 99, title = "Electricity Bill Slab Calculator",
      category = CProgramCategory.MINI_PROJECT, difficulty = "Medium",
      problemDescription = "Calculate tiered electricity tariff based on units consumed.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int units;\n    if (scanf(\"%d\", &units) == 1) {\n        double bill = 0;\n        if (units <= 100) bill = units * 3.0;\n        else if (units <= 200) bill = 100 * 3.0 + (units - 100) * 5.0;\n        else bill = 100 * 3.0 + 100 * 5.0 + (units - 200) * 8.0;\n        printf(\"Units: %d | Bill: %.2f\\n\", units, bill);\n    }\n    return 0;\n}",
      requiredInput = "Units consumed", sampleStdin = "250",
      expectedOutput = "Units: 250 | Bill: 1200.00",
      explanation = "Applies progressive pricing slabs cleanly with else-if."
    ),
    CStructuredProgram(
      id = "c_p_100", number = 100, title = "Word & Line Counter Utility",
      category = CProgramCategory.MINI_PROJECT, difficulty = "Medium",
      problemDescription = "Count characters and words from standard input stream (like mini wc).",
      sourceCode = "#include <stdio.h>\n#include <ctype.h>\n\nint main(void) {\n    int ch, chars = 0, words = 0, inWord = 0;\n    while ((ch = getchar()) != EOF) {\n        chars++;\n        if (isspace(ch)) inWord = 0;\n        else if (!inWord) { inWord = 1; words++; }\n    }\n    printf(\"Chars=%d Words=%d\\n\", chars, words);\n    return 0;\n}",
      requiredInput = "Multi-word text", sampleStdin = "Learn C with Pbrain",
      expectedOutput = "Chars=19 Words=4",
      explanation = "Tracks transitions from whitespace to non-whitespace to count words cleanly."
    )
  )
}
