package com.example.data

import com.example.model.CLevel
import com.example.model.CPracticeDifficulty
import com.example.model.CPracticeProblem
import com.example.model.CQuizQuestion
import com.example.model.CTestCase

object CPracticeAndQuizData {

  val practiceProblems: List<CPracticeProblem> = listOf(
    CPracticeProblem(
      id = "c_prac_01",
      title = "Sum of Two Integers",
      difficulty = CPracticeDifficulty.EASY,
      topicTag = "I/O & Arithmetic",
      problemDescription = "Read two integers a and b from standard input and print their sum.",
      inputFormat = "Two space-separated integers a and b.",
      outputFormat = "A single integer representing a + b.",
      sampleInput = "12 30",
      sampleOutput = "42",
      starterCode = """#include <stdio.h>

int main(void) {
    int a, b;
    if (scanf("%d %d", &a, &b) == 2) {
        printf("%d\n", a + b);
    }
    return 0;
}""",
      testCases = listOf(
        CTestCase("Test 1 (Positive)", "12 30", "42"),
        CTestCase("Test 2 (Negative + Positive)", "-5 20", "15"),
        CTestCase("Test 3 (Zeros)", "0 0", "0")
      )
    ),
    CPracticeProblem(
      id = "c_prac_02",
      title = "Even or Odd Number",
      difficulty = CPracticeDifficulty.EASY,
      topicTag = "Conditionals",
      problemDescription = "Read an integer n and print 'Even' if divisible by 2, otherwise print 'Odd'.",
      inputFormat = "A single integer n.",
      outputFormat = "'Even' or 'Odd'.",
      sampleInput = "14",
      sampleOutput = "Even",
      starterCode = """#include <stdio.h>

int main(void) {
    int n;
    if (scanf("%d", &n) == 1) {
        printf("%s\n", (n % 2 == 0) ? "Even" : "Odd");
    }
    return 0;
}""",
      testCases = listOf(
        CTestCase("Test 1 (Even)", "14", "Even"),
        CTestCase("Test 2 (Odd)", "27", "Odd"),
        CTestCase("Test 3 (Zero)", "0", "Even")
      )
    ),
    CPracticeProblem(
      id = "c_prac_03",
      title = "Factorial of N",
      difficulty = CPracticeDifficulty.EASY,
      topicTag = "Loops",
      problemDescription = "Given a non-negative integer n (0 <= n <= 12), compute and print n! (factorial of n).",
      inputFormat = "A single integer n.",
      outputFormat = "An integer n!.",
      sampleInput = "5",
      sampleOutput = "120",
      starterCode = """#include <stdio.h>

int main(void) {
    int n;
    long long fact = 1;
    if (scanf("%d", &n) == 1) {
        for (int i = 2; i <= n; i++) fact *= i;
        printf("%lld\n", fact);
    }
    return 0;
}""",
      testCases = listOf(
        CTestCase("Test 1 (n=5)", "5", "120"),
        CTestCase("Test 2 (n=0)", "0", "1"),
        CTestCase("Test 3 (n=7)", "7", "5040")
      )
    ),
    CPracticeProblem(
      id = "c_prac_04",
      title = "Maximum of Three Numbers",
      difficulty = CPracticeDifficulty.EASY,
      topicTag = "Relational Operators",
      problemDescription = "Read three integers and print the largest one.",
      inputFormat = "Three space-separated integers.",
      outputFormat = "Single largest integer.",
      sampleInput = "18 42 29",
      sampleOutput = "42",
      starterCode = """#include <stdio.h>

int main(void) {
    int a, b, c;
    if (scanf("%d %d %d", &a, &b, &c) == 3) {
        int m = (a > b) ? a : b;
        if (c > m) m = c;
        printf("%d\n", m);
    }
    return 0;
}""",
      testCases = listOf(
        CTestCase("Test 1", "18 42 29", "42"),
        CTestCase("Test 2 (Negatives)", "-10 -3 -25", "-3"),
        CTestCase("Test 3 (Equal)", "9 9 4", "9")
      )
    ),
    CPracticeProblem(
      id = "c_prac_05",
      title = "Prime Number Check",
      difficulty = CPracticeDifficulty.MEDIUM,
      topicTag = "Loops & Math",
      problemDescription = "Read an integer n and print 'Prime' if it is a prime number, otherwise print 'Not Prime'.",
      inputFormat = "A single integer n.",
      outputFormat = "'Prime' or 'Not Prime'.",
      sampleInput = "19",
      sampleOutput = "Prime",
      starterCode = """#include <stdio.h>

int main(void) {
    int n;
    if (scanf("%d", &n) != 1) return 0;
    int isPrime = n > 1;
    for (int i = 2; i * i <= n && isPrime; i++) {
        if (n % i == 0) isPrime = 0;
    }
    printf("%s\n", isPrime ? "Prime" : "Not Prime");
    return 0;
}""",
      testCases = listOf(
        CTestCase("Test 1 (19)", "19", "Prime"),
        CTestCase("Test 2 (21)", "21", "Not Prime"),
        CTestCase("Test 3 (1)", "1", "Not Prime")
      )
    ),
    CPracticeProblem(
      id = "c_prac_06",
      title = "Reverse an Array Using Pointers",
      difficulty = CPracticeDifficulty.MEDIUM,
      topicTag = "Arrays & Pointers",
      problemDescription = "Read size N followed by N integers, reverse them in-place using two pointers, and print space-separated values.",
      inputFormat = "First line N, second line N integers.",
      outputFormat = "Reversed array elements separated by spaces.",
      sampleInput = "5\n1 2 3 4 5",
      sampleOutput = "5 4 3 2 1",
      starterCode = """#include <stdio.h>

int main(void) {
    int n, arr[100];
    if (scanf("%d", &n) != 1) return 0;
    for (int i = 0; i < n; i++) scanf("%d", &arr[i]);
    int *left = arr, *right = arr + n - 1;
    while (left < right) {
        int tmp = *left;
        *left = *right;
        *right = tmp;
        left++;
        right--;
    }
    for (int i = 0; i < n; i++) {
        printf("%s%d", i ? " " : "", arr[i]);
    }
    printf("\n");
    return 0;
}""",
      testCases = listOf(
        CTestCase("Test 1 (5 items)", "5\n1 2 3 4 5", "5 4 3 2 1"),
        CTestCase("Test 2 (3 items)", "3\n10 20 30", "30 20 10"),
        CTestCase("Test 3 (1 item)", "1\n99", "99")
      )
    ),
    CPracticeProblem(
      id = "c_prac_07",
      title = "Palindrome String Check",
      difficulty = CPracticeDifficulty.MEDIUM,
      topicTag = "Strings",
      problemDescription = "Read a single word (no spaces) and print 'Palindrome' if it reads the same forwards and backwards, else 'Not Palindrome'.",
      inputFormat = "A single non-empty word.",
      outputFormat = "'Palindrome' or 'Not Palindrome'.",
      sampleInput = "madam",
      sampleOutput = "Palindrome",
      starterCode = """#include <stdio.h>
#include <string.h>

int main(void) {
    char s[100];
    if (scanf("%99s", s) != 1) return 0;
    int i = 0, j = (int)strlen(s) - 1, ok = 1;
    while (i < j) {
        if (s[i++] != s[j--]) { ok = 0; break; }
    }
    printf("%s\n", ok ? "Palindrome" : "Not Palindrome");
    return 0;
}""",
      testCases = listOf(
        CTestCase("Test 1 (madam)", "madam", "Palindrome"),
        CTestCase("Test 2 (hello)", "hello", "Not Palindrome"),
        CTestCase("Test 3 (level)", "level", "Palindrome")
      )
    ),
    CPracticeProblem(
      id = "c_prac_08",
      title = "GCD via Euclidean Recursion",
      difficulty = CPracticeDifficulty.MEDIUM,
      topicTag = "Recursion",
      problemDescription = "Read two positive integers a and b and compute their Greatest Common Divisor (GCD).",
      inputFormat = "Two positive integers a and b.",
      outputFormat = "Single integer GCD(a, b).",
      sampleInput = "48 18",
      sampleOutput = "6",
      starterCode = """#include <stdio.h>

int gcd(int a, int b) {
    return (b == 0) ? a : gcd(b, a % b);
}

int main(void) {
    int a, b;
    if (scanf("%d %d", &a, &b) == 2) {
        printf("%d\n", gcd(a, b));
    }
    return 0;
}""",
      testCases = listOf(
        CTestCase("Test 1 (48, 18)", "48 18", "6"),
        CTestCase("Test 2 (100, 25)", "100 25", "25"),
        CTestCase("Test 3 (17, 13)", "17 13", "1")
      )
    ),
    CPracticeProblem(
      id = "c_prac_09",
      title = "Binary Search on Sorted Array",
      difficulty = CPracticeDifficulty.HARD,
      topicTag = "Searching Algorithms",
      problemDescription = "Read N sorted integers and a target value X. Print the 0-based index of X or -1 if absent.",
      inputFormat = "N, then N sorted integers, then target X.",
      outputFormat = "0-based index or -1.",
      sampleInput = "5\n10 20 30 40 50\n40",
      sampleOutput = "3",
      starterCode = """#include <stdio.h>

int binarySearch(const int arr[], int n, int target) {
    int low = 0, high = n - 1;
    while (low <= high) {
        int mid = low + (high - low) / 2;
        if (arr[mid] == target) return mid;
        if (arr[mid] < target) low = mid + 1;
        else high = mid - 1;
    }
    return -1;
}

int main(void) {
    int n, target, arr[100];
    if (scanf("%d", &n) != 1) return 0;
    for (int i = 0; i < n; i++) scanf("%d", &arr[i]);
    scanf("%d", &target);
    printf("%d\n", binarySearch(arr, n, target));
    return 0;
}""",
      testCases = listOf(
        CTestCase("Test 1 (Found)", "5\n10 20 30 40 50\n40", "3"),
        CTestCase("Test 2 (First)", "4\n2 4 6 8\n2", "0"),
        CTestCase("Test 3 (Missing)", "4\n2 4 6 8\n5", "-1")
      )
    ),
    CPracticeProblem(
      id = "c_prac_10",
      title = "Count Set Bits (Bitwise)",
      difficulty = CPracticeDifficulty.HARD,
      topicTag = "Bitwise & Algorithms",
      problemDescription = "Given a non-negative integer n, count how many 1-bits appear in its binary representation.",
      inputFormat = "A single non-negative integer n.",
      outputFormat = "Integer count of 1-bits.",
      sampleInput = "13",
      sampleOutput = "3",
      starterCode = """#include <stdio.h>

int main(void) {
    unsigned int n;
    if (scanf("%u", &n) != 1) return 0;
    int count = 0;
    while (n > 0) {
        n &= (n - 1);
        count++;
    }
    printf("%d\n", count);
    return 0;
}""",
      testCases = listOf(
        CTestCase("Test 1 (13 -> 1101)", "13", "3"),
        CTestCase("Test 2 (0)", "0", "0"),
        CTestCase("Test 3 (255)", "255", "8")
      )
    ),
    CPracticeProblem(
      id = "c_prac_11",
      title = "Dynamic Array Sum via malloc()",
      difficulty = CPracticeDifficulty.HARD,
      topicTag = "Dynamic Memory",
      problemDescription = "Allocate an integer array dynamically of size N using malloc(), read N numbers, print their sum, and free() memory.",
      inputFormat = "Integer N followed by N integers.",
      outputFormat = "Sum of all N elements.",
      sampleInput = "4\n10 20 30 40",
      sampleOutput = "100",
      starterCode = """#include <stdio.h>
#include <stdlib.h>

int main(void) {
    int n;
    if (scanf("%d", &n) != 1 || n <= 0) return 0;
    int *arr = (int *)malloc((size_t)n * sizeof(int));
    if (!arr) return 1;
    long long sum = 0;
    for (int i = 0; i < n; i++) {
        scanf("%d", &arr[i]);
        sum += arr[i];
    }
    printf("%lld\n", sum);
    free(arr);
    return 0;
}""",
      testCases = listOf(
        CTestCase("Test 1", "4\n10 20 30 40", "100"),
        CTestCase("Test 2", "3\n-5 15 10", "20"),
        CTestCase("Test 3", "1\n77", "77")
      )
    ),
    CPracticeProblem(
      id = "c_prac_12",
      title = "Balanced Parentheses Using Stack",
      difficulty = CPracticeDifficulty.HARD,
      topicTag = "Data Structures (Stack)",
      problemDescription = "Given a string containing '(', ')', '{', '}', '[', ']', check if all brackets are balanced.",
      inputFormat = "A bracket string without spaces.",
      outputFormat = "'Balanced' or 'Not Balanced'.",
      sampleInput = "{[()]}",
      sampleOutput = "Balanced",
      starterCode = """#include <stdio.h>
#include <string.h>

int main(void) {
    char s[200], st[200];
    int top = -1;
    if (scanf("%199s", s) != 1) return 0;
    int ok = 1;
    for (int i = 0; s[i] != '\0'; i++) {
        char c = s[i];
        if (c == '(' || c == '{' || c == '[') {
            st[++top] = c;
        } else {
            if (top < 0) { ok = 0; break; }
            char open = st[top--];
            if ((c == ')' && open != '(') ||
                (c == '}' && open != '{') ||
                (c == ']' && open != '[')) {
                ok = 0; break;
            }
        }
    }
    if (top != -1) ok = 0;
    printf("%s\n", ok ? "Balanced" : "Not Balanced");
    return 0;
}""",
      testCases = listOf(
        CTestCase("Test 1 (Valid)", "{[()]}", "Balanced"),
        CTestCase("Test 2 (Mismatch)", "{[(])}", "Not Balanced"),
        CTestCase("Test 3 (Unclosed)", "((()", "Not Balanced")
      )
    )
  )

  val quizQuestions: List<CQuizQuestion> = listOf(
    // Beginner (15)
    CQuizQuestion("c_q_b01", CLevel.BEGINNER, "History", "In which year was the C programming language developed at Bell Labs?", null, listOf("1965", "1972", "1983", "1991"), 1, "Dennis Ritchie developed C at AT&T Bell Laboratories in 1972."),
    CQuizQuestion("c_q_b02", CLevel.BEGINNER, "Founders", "Who is known as the creator of the C language?", null, listOf("Bjarne Stroustrup", "Guido van Rossum", "Dennis Ritchie", "James Gosling"), 2, "Dennis Ritchie created C; Ken Thompson created B before it."),
    CQuizQuestion("c_q_b03", CLevel.BEGINNER, "Lineage", "Which pair of languages directly preceded C?", null, listOf("Python and Pascal", "BCPL and B", "Java and Lisp", "COBOL and Perl"), 1, "C evolved directly from Ken Thompson's B language, which came from BCPL."),
    CQuizQuestion("c_q_b04", CLevel.BEGINNER, "Standards", "Which official standard was approved in 1989 and adopted by ISO in 1990?", null, listOf("C99", "ANSI C (C89/C90)", "C11", "C23"), 1, "ANSI X3.159-1989 (ANSI C) and ISO 9899:1990 (C90) formed the first official C standard."),
    CQuizQuestion("c_q_b05", CLevel.BEGINNER, "Syntax", "Which function is the mandatory entry point of a standard hosted C program?", null, listOf("start()", "run()", "main()", "init()"), 2, "Execution of a hosted C program always begins in main()."),
    CQuizQuestion("c_q_b06", CLevel.BEGINNER, "Headers", "Which header file declares printf() and scanf()?", null, listOf("<stdlib.h>", "<string.h>", "<stdio.h>", "<math.h>"), 2, "<stdio.h> stands for Standard Input/Output header."),
    CQuizQuestion("c_q_b07", CLevel.BEGINNER, "Format Specifiers", "Which format specifier prints a float or double with 2 decimal digits?", null, listOf("%2d", "%.2f", "%2c", "%s"), 1, "%.2f rounds and displays a floating-point number to 2 decimal places."),
    CQuizQuestion("c_q_b08", CLevel.BEGINNER, "Variables", "Which identifier name is VALID in C?", null, listOf("2total", "my-var", "total_marks", "int"), 2, "Identifiers cannot start with digits, contain hyphens, or be C keywords; underscores are allowed."),
    CQuizQuestion("c_q_b09", CLevel.BEGINNER, "Operators", "What does the expression 17 % 5 evaluate to in C?", null, listOf("3", "2", "3.4", "0"), 1, "The modulo operator (%) yields the integer remainder: 17 = 3*5 + 2."),
    CQuizQuestion("c_q_b10", CLevel.BEGINNER, "Type Casting", "What is the output of this C snippet?", "int a = 5, b = 2;\nprintf(\"%.1f\", (double)a / b);", listOf("2.0", "2.5", "2", "Compiler error"), 1, "Casting a to double forces floating-point division, producing 2.5."),
    CQuizQuestion("c_q_b11", CLevel.BEGINNER, "Control Flow", "Which loop is guaranteed to execute its body AT LEAST ONCE even if the condition starts false?", null, listOf("for loop", "while loop", "do-while loop", "if statement"), 2, "do-while tests the condition at the bottom after running the loop body once."),
    CQuizQuestion("c_q_b12", CLevel.BEGINNER, "Switch", "What happens in a switch case if you omit 'break;'?", null, listOf("Compile error", "Program exits", "Execution falls through to the next case", "Case repeats forever"), 2, "Without break;, C continues executing statements in subsequent cases (fall-through)."),
    CQuizQuestion("c_q_b13", CLevel.BEGINNER, "Loops", "What does 'continue;' do inside a for loop?", null, listOf("Exits the loop completely", "Restarts main()", "Skips remaining body of current iteration and jumps to update step", "Pauses 1 second"), 2, "continue skips the rest of the current iteration and evaluates the next iteration."),
    CQuizQuestion("c_q_b14", CLevel.BEGINNER, "Bitwise", "What is the value of (5 & 3) in C?", null, listOf("7", "1", "6", "15"), 1, "5 is 0101 and 3 is 0011 in binary; bitwise AND gives 0001 = 1."),
    CQuizQuestion("c_q_b15", CLevel.BEGINNER, "Input", "Why do we pass &x to scanf(\"%d\", &x)?", null, listOf("To negate x", "To pass x's memory address so scanf can write to it", "To multiply x by 2", "To allocate memory"), 1, "scanf needs the memory address (&x) to store the scanned input value into x."),

    // Intermediate (15)
    CQuizQuestion("c_q_i01", CLevel.INTERMEDIATE, "Arrays", "What is the valid index range for int arr[10]; in C?", null, listOf("1 to 10", "0 to 10", "0 to 9", "-1 to 9"), 2, "C arrays are 0-indexed, so 10 elements occupy indices 0 through 9."),
    CQuizQuestion("c_q_i02", CLevel.INTERMEDIATE, "Strings", "Every valid C string in a char array must end with which character?", null, listOf("'\\n'", "'\\0'", "' '", "EOF"), 1, "The null terminator '\\0' (ASCII 0) marks the end of a C string."),
    CQuizQuestion("c_q_i03", CLevel.INTERMEDIATE, "String Length", "What does strlen(\"Pbrain\") return?", null, listOf("5", "6", "7", "8"), 1, "strlen() counts characters before '\\0'; \"Pbrain\" has 6 characters."),
    CQuizQuestion("c_q_i04", CLevel.INTERMEDIATE, "String Compare", "What does strcmp(a, b) return when two strings a and b are identical?", null, listOf("1", "-1", "0", "true"), 2, "strcmp() returns 0 when both strings match character-for-character."),
    CQuizQuestion("c_q_i05", CLevel.INTERMEDIATE, "Functions", "In Call by Value, changing a parameter inside the function:", null, listOf("Changes the caller's variable", "Modifies only the local copy", "Causes segmentation fault", "Frees the variable"), 1, "Call by Value copies the argument value into a separate parameter variable."),
    CQuizQuestion("c_q_i06", CLevel.INTERMEDIATE, "Recursion", "What must every recursive function have to prevent infinite recursion (stack overflow)?", null, listOf("A global variable", "A base case", "A goto label", "Two return types"), 1, "A base case stops recursive calls when the smallest subproblem is reached."),
    CQuizQuestion("c_q_i07", CLevel.INTERMEDIATE, "Storage Classes", "What happens to a local 'static int count = 0;' variable between function calls?", null, listOf("It resets to 0 every call", "It retains its value across calls", "It is stored in ROM only", "It cannot be modified"), 1, "A static local variable has static lifetime and preserves its value across invocations."),
    CQuizQuestion("c_q_i08", CLevel.INTERMEDIATE, "Storage Classes", "Which keyword declares that a global variable is defined in another source file?", null, listOf("auto", "register", "extern", "static"), 2, "extern tells the compiler the variable exists elsewhere without allocating new storage."),
    CQuizQuestion("c_q_i09", CLevel.INTERMEDIATE, "2D Arrays", "In memory, how are 2D arrays like int m[2][3] stored in C?", null, listOf("Column-major order", "Row-major order", "Random heap blocks", "Linked list"), 1, "C stores multi-dimensional arrays in contiguous row-major order."),
    CQuizQuestion("c_q_i10", CLevel.INTERMEDIATE, "Functions", "Why should you put a function prototype before main()?", null, listOf("To make the code run faster", "So the compiler knows return type and parameter types before any call", "To disable compiler warnings", "Because C forbids functions after main"), 1, "Prototypes let the compiler type-check calls to functions defined later."),
    CQuizQuestion("c_q_i11", CLevel.INTERMEDIATE, "Strings", "Why is fgets() safer than the removed gets() function?", null, listOf("fgets trims spaces automatically", "fgets takes buffer size to prevent buffer overflow", "fgets parses integers", "fgets ignores '\\0'"), 1, "fgets(buf, sizeof(buf), stdin) bounds input size so it never overflows the array."),
    CQuizQuestion("c_q_i12", CLevel.INTERMEDIATE, "Sorting", "What is the average and worst-case time complexity of Bubble Sort?", null, listOf("O(n)", "O(n log n)", "O(n^2)", "O(log n)"), 2, "Bubble sort compares adjacent pairs in nested loops, taking O(n^2) time."),
    CQuizQuestion("c_q_i13", CLevel.INTERMEDIATE, "Searching", "Binary search requires the input array to be:", null, listOf("Filled with distinct negative numbers", "Sorted", "Dynamically allocated", "Even length"), 1, "Binary search halves the search interval only if elements are already sorted."),
    CQuizQuestion("c_q_i14", CLevel.INTERMEDIATE, "Scope", "If a local variable and a global variable have the same name inside a function, which is accessed?", null, listOf("Global variable", "Local variable (shadows global)", "Both cause compile error", "Neither"), 1, "Inner block/local scope shadows outer global identifiers with the same name."),
    CQuizQuestion("c_q_i15", CLevel.INTERMEDIATE, "String Concat", "Which function appends source string onto the end of destination string?", null, listOf("strcpy()", "strcat()", "strcmp()", "strchr()"), 1, "strcat(dest, src) concatenates src at the null terminator of dest."),

    // Advanced (15)
    CQuizQuestion("c_q_a01", CLevel.ADVANCED, "Pointers", "What does the expression *(arr + 2) equal for an array int arr[] = {10, 20, 30, 40};?", null, listOf("10", "20", "30", "Address of arr[2]"), 2, "Pointer arithmetic scales by sizeof(int), so *(arr + 2) == arr[2] == 30."),
    CQuizQuestion("c_q_a02", CLevel.ADVANCED, "Void Pointers", "Before dereferencing a void *ptr holding an integer, what must you do?", null, listOf("Use *ptr directly", "Cast it to (int *) first", "Call realloc()", "Use -> operator"), 1, "A void * has no associated type size, so it must be cast like *(int *)ptr."),
    CQuizQuestion("c_q_a03", CLevel.ADVANCED, "Dynamic Memory", "How does calloc(n, size) differ from malloc(n * size)?", null, listOf("calloc allocates on the stack", "calloc zero-initializes all allocated bytes", "calloc cannot be freed", "malloc takes two arguments"), 1, "calloc zeroes all allocated memory bits, whereas malloc leaves uninitialized garbage."),
    CQuizQuestion("c_q_a04", CLevel.ADVANCED, "Memory Safety", "What is a dangling pointer?", null, listOf("A pointer initialized to NULL", "A pointer referencing memory that has already been freed or gone out of scope", "A pointer to a function", "A const pointer"), 1, "Setting ptr = NULL after free(ptr) avoids accidental dereference of a dangling pointer."),
    CQuizQuestion("c_q_a05", CLevel.ADVANCED, "Structs & Unions", "How is a union's memory size determined compared to a struct?", null, listOf("Union size equals sum of all members", "Union members share the same memory, sized for the largest member (+ alignment)", "Union always takes 4 bytes", "Union stores pointers only"), 1, "All union fields overlay the exact same starting memory address."),
    CQuizQuestion("c_q_a06", CLevel.ADVANCED, "Pointers to Struct", "Given struct Node *p;, which operator accesses field 'data' cleanly?", null, listOf("p.data", "p->data", "p::data", "data(p)"), 1, "p->data is shorthand for (*p).data."),
    CQuizQuestion("c_q_a07", CLevel.ADVANCED, "Preprocessor", "Which directive prevents a header file from being included twice in the same translation unit?", null, listOf("#undef", "#include guard (#ifndef / #define / #endif)", "#line", "#error"), 1, "Include guards skip duplicate header bodies if the guard macro is already defined."),
    CQuizQuestion("c_q_a08", CLevel.ADVANCED, "File Handling", "Which fopen() mode opens a text file for appending at the end without erasing existing contents?", null, listOf("\"w\"", "\"r\"", "\"a\"", "\"w+\""), 2, "\"a\" creates the file if missing and appends writes to the end; \"w\" truncates existing data."),
    CQuizQuestion("c_q_a09", CLevel.ADVANCED, "File Handling", "What should a C program always check immediately after calling fopen()?", null, listOf("If the file size is 0", "If the returned FILE* is NULL", "If fseek returns 1", "If stdout is closed"), 1, "fopen() returns NULL when a file cannot be opened (missing path or permission error)."),
    CQuizQuestion("c_q_a10", CLevel.ADVANCED, "Command Line Args", "In int main(int argc, char *argv[]), what does argv[0] typically hold?", null, listOf("The first numeric input", "The program invocation name/path", "NULL", "Exit status"), 1, "argv[0] holds the program name; user arguments start at argv[1]."),
    CQuizQuestion("c_q_a11", CLevel.ADVANCED, "Binary Files", "Which standard functions read and write raw structs or byte blocks to binary files?", null, listOf("fprintf and fscanf", "fgetc and fputc", "fread and fwrite", "puts and gets"), 2, "fread() and fwrite() transfer raw blocks of bytes directly without text formatting."),
    CQuizQuestion("c_q_a12", CLevel.ADVANCED, "Function Pointers", "What is the valid declaration of a pointer named fn to a function taking (int, int) and returning int?", null, listOf("int *fn(int, int);", "int (*fn)(int, int);", "int fn*(int, int);", "void (*fn)(int);"), 1, "Parentheses around (*fn) make fn a pointer to function rather than a function returning int*."),
    CQuizQuestion("c_q_a13", CLevel.ADVANCED, "Error Handling", "Which global header variable stores the system error code set by failing file/OS calls?", null, listOf("stderr", "errno", "exit_code", "perror"), 1, "<errno.h> provides errno, which pairs with strerror(errno) or perror()."),
    CQuizQuestion("c_q_a14", CLevel.ADVANCED, "Data Structures", "Which principle does a Stack follow?", null, listOf("FIFO (First-In, First-Out)", "LIFO (Last-In, First-Out)", "Random access", "Priority heap"), 1, "A Stack pushes and pops items at the top (Last-In, First-Out)."),
    CQuizQuestion("c_q_a15", CLevel.ADVANCED, "Time Complexity", "What is the time complexity of accessing an array element arr[i] by index?", null, listOf("O(n)", "O(log n)", "O(1)", "O(n^2)"), 2, "Array indexing computes base_address + i * sizeof(element) directly in O(1) constant time.")
  )
}
