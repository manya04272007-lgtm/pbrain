package com.example.data

import com.example.model.CLessonTopic
import com.example.model.CModule

object CCourseModulesPart1 {

  val modules: List<CModule> = listOf(
    // Module 1: Introduction to C Programming
    CModule(
      id = "m1",
      number = 1,
      title = "Introduction to C Programming",
      kannadaTitle = "ಸಿ (C) ಪ್ರೋಗ್ರಾಮಿಂಗ್ ಪರಿಚಯ",
      summary = "What C is, its history, core features, real-world uses, program structure, and compilation lifecycle.",
      topics = listOf(
        CLessonTopic(
          id = "m1_t1",
          title = "What is C Programming?",
          englishExplanation = "C is a general-purpose, procedural, middle-level programming language. It gives you direct control over hardware and memory while remaining human-readable.",
          kannadaMeaning = "ಸಿ (C) ಒಂದು ಪ್ರಮುಖ ಮತ್ತು ಶಕ್ತಿಶಾಲಿ ಪ್ರೋಗ್ರಾಮಿಂಗ್ ಭಾಷೆಯಾಗಿದೆ. ಇದು ಕಂಪ್ಯೂಟರ್ ಹಾರ್ಡ್‌ವೇರ್ ಮತ್ತು ಮೆಮೊರಿಯನ್ನು ನೇರವಾಗಿ ನಿಯಂತ್ರಿಸಲು ಸಹಾಯ ಮಾಡುತ್ತದೆ."
        ),
        CLessonTopic(
          id = "m1_t2",
          title = "History of C Language",
          englishExplanation = "Developed by Dennis Ritchie in 1972 at Bell Laboratories (AT&T) to build the UNIX operating system. It evolved from ALGOL, BCPL, and B.",
          kannadaMeaning = "1972 ರಲ್ಲಿ ಬೆಲ್ ಲ್ಯಾಬ್ಸ್‌ನಲ್ಲಿ ಡೆನ್ನಿಸ್ ರಿಚಿ ಅವರು UNIX ಆಪರೇಟಿಂಗ್ ಸಿಸ್ಟಮ್ ನಿರ್ಮಿಸಲು ಸಿ ಭಾಷೆಯನ್ನು ಅಭಿವೃದ್ಧಿಪಡಿಸಿದರು."
        ),
        CLessonTopic(
          id = "m1_t3",
          title = "Features of C",
          englishExplanation = "Key features include simplicity, fast execution speed, portability across machines, modularity using functions, rich built-in operators, and direct pointer access.",
          kannadaMeaning = "ಸಿ ಭಾಷೆಯು ಸರಳತೆ, ವೇಗ, ಪೋರ್ಟೆಬಿಲಿಟಿ (ಯಾವುದೇ ಕಂಪ್ಯೂಟರ್‌ನಲ್ಲಿ ರನ್ ಆಗುವ ಗುಣ), ಮತ್ತು ಪಾಯಿಂಟರ್ ಸೌಲಭ್ಯಗಳನ್ನು ಹೊಂದಿದೆ."
        ),
        CLessonTopic(
          id = "m1_t4",
          title = "Applications of C",
          englishExplanation = "Used to build operating systems (Linux, Windows kernels), database engines (MySQL, SQLite), embedded firmware, IoT microcontrollers, compilers, and game engines.",
          kannadaMeaning = "ಆಪರೇಟಿಂಗ್ ಸಿಸ್ಟಮ್ಸ್, ಡೇಟಾಬೇಸ್‌ಗಳು, ಎಂಬೆಡೆಡ್ ಸಿಸ್ಟಮ್ಸ್ (IoT), ಮತ್ತು ಕಂಪೈಲರ್‌ಗಳನ್ನು ತಯಾರಿಸಲು ಸಿ ಭಾಷೆಯನ್ನು ಬಳಸುತ್ತಾರೆ."
        ),
        CLessonTopic(
          id = "m1_t5",
          title = "Advantages and Disadvantages",
          englishExplanation = "Advantages: Very fast, memory-efficient, portable, and foundational for C++/Java/Python. Disadvantages: No built-in OOP (classes), no automatic garbage collection, and strict manual memory care needed.",
          kannadaMeaning = "ಅನುಕೂಲಗಳು: ವೇಗ ಮತ್ತು ಕಡಿಮೆ ಮೆಮೊರಿ ಬಳಕೆ. ಅನಾನುಕೂಲಗಳು: ಆಬ್ಜೆಕ್ಟ್-ಓರಿಯೆಂಟೆಡ್ (OOP) ಬೆಂಬಲ ಇಲ್ಲ ಮತ್ತು ಮೆಮೊರಿಯನ್ನು ನಾವೇ ನಿರ್ವಹಿಸಬೇಕು."
        ),
        CLessonTopic(
          id = "m1_t6",
          title = "Structure of a C Program",
          englishExplanation = "Every C program follows a clear layout: Preprocessor Directives (#include), Global Declarations, main() function (entry point), statements inside { }, and return 0.",
          kannadaMeaning = "ಪ್ರತಿ ಸಿ ಪ್ರೋಗ್ರಾಂ #include ನಿಂದ ಪ್ರಾರಂಭವಾಗುತ್ತದೆ, ನಂತರ main() ಫಂಕ್ಷನ್‌ನಲ್ಲಿ ಕೋಡ್ ಬರೆಯಲಾಗುತ್ತದೆ ಮತ್ತು return 0 ನಿಂದ ಕೊನೆಗೊಳ್ಳುತ್ತದೆ.",
          codeExample = """#include <stdio.h>   // Preprocessor Directive

int main() {         // Entry Point
    printf("Welcome to C!\n");
    return 0;        // Exit status
}""",
          expectedOutput = "Welcome to C!"
        ),
        CLessonTopic(
          id = "m1_t7",
          title = "How C Programming Works",
          englishExplanation = "C is compiled in 4 stages: 1) Preprocessing (expands #include/#define), 2) Compilation (to assembly), 3) Assembly (to object .o machine code), 4) Linking (combines libraries into an executable).",
          kannadaMeaning = "ಸಿ ಕೋಡ್ ನೇರವಾಗಿ ರನ್ ಆಗುವುದಿಲ್ಲ; ಅದು ಪ್ರಿಪ್ರೊಸೆಸಿಂಗ್, ಕಂಪೈಲೇಷನ್, ಅಸೆಂಬ್ಲಿ ಮತ್ತು ಲಿಂಕಿಂಗ್ ಹಂತಗಳ ಮೂಲಕ ಮೆಷಿನ್ ಕೋಡ್ ಆಗಿ ಬದಲಾಗುತ್ತದೆ."
        )
      )
    ),

    // Module 2: Basic Concepts
    CModule(
      id = "m2",
      number = 2,
      title = "Basic Concepts",
      kannadaTitle = "ಮೂಲಭೂತ ಪರಿಕಲ್ಪನೆಗಳು",
      summary = "Character set, tokens, keywords, identifiers, variables, constants, data types, and printf/scanf I/O.",
      topics = listOf(
        CLessonTopic(
          id = "m2_t1",
          title = "Character Set",
          englishExplanation = "The valid characters C recognizes: uppercase/lowercase letters (A-Z, a-z), digits (0-9), special symbols (+, -, *, /, {, }, ;), and whitespace.",
          kannadaMeaning = "ಸಿ ಭಾಷೆ ಗುರುತಿಸುವ ಅಕ್ಷರಗಳು (A-Z, a-z), ಅಂಕೆಗಳು (0-9) ಮತ್ತು ವಿಶೇಷ ಚಿಹ್ನೆಗಳ ಸಮೂಹವೇ ಕ್ಯಾರೆಕ್ಟರ್ ಸೆಟ್."
        ),
        CLessonTopic(
          id = "m2_t2",
          title = "Tokens",
          englishExplanation = "Tokens are the smallest meaningful building blocks in C source code: Keywords, Identifiers, Constants, Strings, Special Symbols, and Operators.",
          kannadaMeaning = "ಸಿ ಪ್ರೋಗ್ರಾಂನ ಅತ್ಯಂತ ಚಿಕ್ಕ ಅರ್ಥಪೂರ್ಣ ಘಟಕಗಳನ್ನು ಟೋಕನ್ಸ್ ಎನ್ನುತ್ತಾರೆ (ಉದಾ: ಕೀವರ್ಡ್‌ಗಳು, ಆಪರೇಟರ್‌ಗಳು)."
        ),
        CLessonTopic(
          id = "m2_t3",
          title = "Keywords & Identifiers",
          englishExplanation = "Keywords are 32 reserved words (int, if, return, while) with fixed meaning. Identifiers are custom names you give to variables and functions (letters, digits, underscore; cannot start with a digit).",
          kannadaMeaning = "ಕೀವರ್ಡ್‌ಗಳು ಸಿ ಭಾಷೆಯೇ ಮೀಸಲಿಟ್ಟ ಪದಗಳು (int, if). ಐಡೆಂಟಿಫೈಯರ್‌ಗಳು ನಾವು ವೇರಿಯೇಬಲ್‌ಗಳಿಗೆ ಇಡುವ ಹೆಸರುಗಳು."
        ),
        CLessonTopic(
          id = "m2_t4",
          title = "Variables & Constants",
          englishExplanation = "A variable is a named memory container whose value can change during execution. A constant (`const` or `#define`) holds a fixed value that cannot be modified.",
          kannadaMeaning = "ವೇರಿಯೇಬಲ್ ಎಂದರೆ ಬದಲಾಗುವ ಮೌಲ್ಯವನ್ನು ಸಂಗ್ರಹಿಸುವ ಮೆಮೊರಿ ಸ್ಥಳ. ಕಾನ್‌ಸ್ಟಂಟ್ ಎಂದರೆ ಬದಲಾಗದ ಸ್ಥಿರ ಮೌಲ್ಯ."
        ),
        CLessonTopic(
          id = "m2_t5",
          title = "Data Types, Declaration & Initialization",
          englishExplanation = "Primary types: `int` (4 bytes, whole numbers), `float` (4 bytes, decimals), `double` (8 bytes, high precision), `char` (1 byte, single character). Declaration creates the variable; initialization assigns its first value.",
          kannadaMeaning = "ಡೇಟಾ ಟೈಪ್‌ಗಳು ವೇರಿಯೇಬಲ್ ಯಾವ ರೀತಿಯ ಮಾಹಿತಿ (int, float, char) ಹಿಡಿದಿಡುತ್ತದೆ ಎಂಬುದನ್ನು ತಿಳಿಸುತ್ತವೆ.",
          codeExample = """#include <stdio.h>
int main() {
    int age = 20;          // int initialization
    float gpa = 8.95f;     // float
    char grade = 'A';      // char
    printf("Age: %d, GPA: %.2f, Grade: %c\n", age, gpa, grade);
    return 0;
}""",
          expectedOutput = "Age: 20, GPA: 8.95, Grade: A"
        ),
        CLessonTopic(
          id = "m2_t6",
          title = "Input & Output: printf() and scanf()",
          englishExplanation = "`printf()` displays formatted output on screen. `scanf()` reads user input from stdin using format specifiers (%d, %f, %c, %s) and `&` address-of operator.",
          kannadaMeaning = "`printf()` ಪರದೆಯ ಮೇಲೆ ಮಾಹಿತಿಯನ್ನು ತೋರಿಸುತ್ತದೆ. `scanf()` ಬಳಕೆದಾರರಿಂದ ಇನ್‌ಪುಟ್ ಪಡೆಯುತ್ತದೆ.",
          codeExample = """#include <stdio.h>
int main() {
    int num;
    scanf("%d", &num);
    printf("You entered: %d\n", num);
    return 0;
}""",
          sampleStdin = "45",
          expectedOutput = "You entered: 45"
        )
      )
    ),

    // Module 3: Operators
    CModule(
      id = "m3",
      number = 3,
      title = "Operators",
      kannadaTitle = "ಆಪರೇಟರ್‌ಗಳು (ಗಣಿತ ಮತ್ತು ತರ್ಕ ಚಿಹ್ನೆಗಳು)",
      summary = "Arithmetic, relational, logical, assignment, increment/decrement, ternary, bitwise, and precedence.",
      topics = listOf(
        CLessonTopic(
          id = "m3_t1",
          title = "Arithmetic & Assignment Operators",
          englishExplanation = "Arithmetic: `+`, `-`, `*`, `/`, `%` (modulus gives remainder). Assignment: `=`, `+=`, `-=`, `*=`, `/=`, `%=`.",
          kannadaMeaning = "ಅಂಕಗಣಿತ ಆಪರೇಟರ್‌ಗಳು (+, -, *, /, %) ಕೂಡಿಸಲು, ಕಳೆಯಲು ಮತ್ತು ಶೇಷ (%) ಪಡೆಯಲು ಬಳಸುತ್ತಾರೆ.",
          codeExample = """#include <stdio.h>
int main() {
    int a = 17, b = 5;
    printf("Sum=%d, Rem=%d\n", a + b, a % b);
    a += 3; // a becomes 20
    printf("Updated a=%d\n", a);
    return 0;
}""",
          expectedOutput = "Sum=22, Rem=2\nUpdated a=20"
        ),
        CLessonTopic(
          id = "m3_t2",
          title = "Relational & Logical Operators",
          englishExplanation = "Relational (`==`, `!=`, `>`, `<`, `>=`, `<=`) return 1 (true) or 0 (false). Logical (`&&` AND, `||` OR, `!` NOT) combine boolean conditions.",
          kannadaMeaning = "ರಿಲೇಶನಲ್ ಆಪರೇಟರ್‌ಗಳು ಎರಡು ಮೌಲ್ಯಗಳನ್ನು ಹೋಲಿಸುತ್ತವೆ; ಲಾಜಿಕಲ್ (&&, ||, !) ಶರತ್ತುಗಳನ್ನು ಜೋಡಿಸುತ್ತವೆ."
        ),
        CLessonTopic(
          id = "m3_t3",
          title = "Increment, Decrement & Conditional (?:)",
          englishExplanation = "`++x` (pre-increment) adds 1 before using value; `x++` (post-increment) uses value first then adds 1. Ternary `cond ? val1 : val2` is a compact one-line if-else.",
          kannadaMeaning = "`++` ಮೌಲ್ಯವನ್ನು 1 ಹೆಚ್ಚಿಸುತ್ತದೆ, `--` 1 ಕಡಿಮೆ ಮಾಡುತ್ತದೆ. `?:` ಒಂದು ಸಾಲಿನ ಶರತ್ತು ಆಪರೇಟರ್ ಆಗಿದೆ.",
          codeExample = """#include <stdio.h>
int main() {
    int a = 10, b = 25;
    int max = (a > b) ? a : b;
    printf("Max = %d\n", max);
    return 0;
}""",
          expectedOutput = "Max = 25"
        ),
        CLessonTopic(
          id = "m3_t4",
          title = "Bitwise Operators & Precedence",
          englishExplanation = "Bitwise (`&`, `|`, `^`, `~`, `<<`, `>>`) operate on individual bits. Operator Precedence decides evaluation order (e.g., `*` and `/` run before `+` and `-`; parentheses `()` run first).",
          kannadaMeaning = "ಬಿಟ್‌ವೈಸ್ ಆಪರೇಟರ್‌ಗಳು ಬೈನರಿ ಬಿಟ್‌ಗಳ (0, 1) ಮೇಲೆ ಕೆಲಸ ಮಾಡುತ್ತವೆ. ಪ್ರೆಸಿಡೆನ್ಸ್ ಯಾವ ಕ್ರಮದಲ್ಲಿ ಲೆಕ್ಕ ಮಾಡಬೇಕು ಎಂದು ನಿರ್ಧರಿಸುತ್ತದೆ."
        )
      )
    ),

    // Module 4: Decision Making Statements
    CModule(
      id = "m4",
      number = 4,
      title = "Decision Making Statements",
      kannadaTitle = "ನಿರ್ಧಾರ ತೆಗೆದುಕೊಳ್ಳುವ ಹೇಳಿಕೆಗಳು",
      summary = "if, if-else, nested if, else-if ladder, switch-case, and conditional branching.",
      topics = listOf(
        CLessonTopic(
          id = "m4_t1",
          title = "if, if-else, Nested if & else-if Ladder",
          englishExplanation = "`if` runs a block when condition is true (non-zero). `if-else` chooses between two paths. `else-if` ladder tests multiple mutually exclusive conditions in sequence; nested `if` checks an inner condition inside another `if`.",
          kannadaMeaning = "ಶರತ್ತು ಸತ್ಯವಾದರೆ `if` ಬ್ಲಾಕ್ ರನ್ ಆಗುತ್ತದೆ, ಸುಳ್ಳಾದರೆ `else` ಬ್ಲಾಕ್ ರನ್ ಆಗುತ್ತದೆ.",
          codeExample = """#include <stdio.h>
int main() {
    int marks = 84;
    if (marks >= 90) printf("Grade A+\n");
    else if (marks >= 75) printf("Grade A\n");
    else if (marks >= 50) printf("Grade B\n");
    else printf("Needs Improvement\n");
    return 0;
}""",
          expectedOutput = "Grade A"
        ),
        CLessonTopic(
          id = "m4_t2",
          title = "switch Statement & Conditional Programs",
          englishExplanation = "`switch(expr)` jumps cleanly to matching integer/char `case` labels. Always include `break;` to prevent fall-through and `default:` for unmatched inputs.",
          kannadaMeaning = "ಹಲವು ಆಯ್ಕೆಗಳಲ್ಲಿ ಒಂದನ್ನು ಆರಿಸಲು `switch` ಬಳಸುತ್ತಾರೆ; ಪ್ರತಿ ಕೇಸ್ ನಂತರ `break` ಹಾಕುವುದು ಮುಖ್ಯ.",
          codeExample = """#include <stdio.h>
int main() {
    int day = 3;
    switch (day) {
        case 1: printf("Monday\n"); break;
        case 2: printf("Tuesday\n"); break;
        case 3: printf("Wednesday\n"); break;
        default: printf("Other day\n");
    }
    return 0;
}""",
          expectedOutput = "Wednesday"
        )
      )
    ),

    // Module 5: Looping Statements
    CModule(
      id = "m5",
      number = 5,
      title = "Looping Statements",
      kannadaTitle = "ಲೂಪಿಂಗ್ ಹೇಳಿಕೆಗಳು (ಪುನರಾವರ್ತನೆ)",
      summary = "for, while, do-while, nested loops, break, and continue statements.",
      topics = listOf(
        CLessonTopic(
          id = "m5_t1",
          title = "for, while & do-while Loops",
          englishExplanation = "`for` is ideal when iteration count is known. `while` checks condition before each run (entry-controlled). `do-while` runs at least once before checking condition (exit-controlled).",
          kannadaMeaning = "ಒಂದೇ ಕೆಲಸವನ್ನು ಹಲವು ಬಾರಿ ಮಾಡಲು ಲೂಪ್ ಬಳಸುತ್ತಾರೆ. `do-while` ಕನಿಷ್ಠ ಒಮ್ಮೆಯಾದರೂ ರನ್ ಆಗುತ್ತದೆ.",
          codeExample = """#include <stdio.h>
int main() {
    for (int i = 1; i <= 5; i++) {
        printf("%d ", i);
    }
    printf("\n");
    return 0;
}""",
          expectedOutput = "1 2 3 4 5"
        ),
        CLessonTopic(
          id = "m5_t2",
          title = "Nested Loops, break & continue",
          englishExplanation = "Nested loops put one loop inside another (used for matrices & patterns). `break` exits the loop immediately; `continue` skips the current iteration and moves to the next.",
          kannadaMeaning = "`break` ಲೂಪ್ ಅನ್ನು ಸಂಪೂರ್ಣವಾಗಿ ನಿಲ್ಲಿಸುತ್ತದೆ. `continue` ಆ ಸುತ್ತನ್ನು ಬಿಟ್ಟು ಮುಂದಿನ ಸುತ್ತಿಗೆ ಹೋಗುತ್ತದೆ.",
          codeExample = """#include <stdio.h>
int main() {
    for (int i = 1; i <= 6; i++) {
        if (i == 3) continue; // skip 3
        if (i == 6) break;    // stop at 6
        printf("%d ", i);
    }
    return 0;
}""",
          expectedOutput = "1 2 4 5"
        )
      )
    ),

    // Module 6: Arrays
    CModule(
      id = "m6",
      number = 6,
      title = "Arrays",
      kannadaTitle = "ಅರೇಗಳು (Arrays)",
      summary = "1D & 2D arrays, initialization, traversal, linear/binary search, and sorting.",
      topics = listOf(
        CLessonTopic(
          id = "m6_t1",
          title = "Introduction, 1D Arrays & Initialization",
          englishExplanation = "An array stores fixed-size sequential elements of the SAME data type in contiguous memory, indexed from `0` to `n - 1`.",
          kannadaMeaning = "ಅರೇ ಎಂದರೆ ಒಂದೇ ರೀತಿಯ ಹಲವು ಡೇಟಾಗಳನ್ನು (ಉದಾ: 5 ಅಂಕಗಳು) ಒಟ್ಟಿಗೆ ಸಂಗ್ರಹಿಸುವ ಪಟ್ಟಿ. ಇದರ ಇಂಡೆಕ್ಸ್ 0 ದಿಂದ ಶುರುವಾಗುತ್ತದೆ.",
          codeExample = """#include <stdio.h>
int main() {
    int marks[4] = {85, 90, 78, 92};
    for (int i = 0; i < 4; i++) {
        printf("%d ", marks[i]);
    }
    return 0;
}""",
          expectedOutput = "85 90 78 92"
        ),
        CLessonTopic(
          id = "m6_t2",
          title = "Two-Dimensional Arrays (Matrices)",
          englishExplanation = "A 2D array is an array of arrays organized in rows and columns (`int mat[2][3]`), accessed with nested loops.",
          kannadaMeaning = "2D ಅರೇ ಎಂದರೆ ಸಾಲುಗಳು (rows) ಮತ್ತು ಕಂಬಸಾಲುಗಳ (columns) ರೂಪದಲ್ಲಿ ಡೇಟಾ ಇರುವ ಟೇಬಲ್ ಅಥವಾ ಮ್ಯಾಟ್ರಿಕ್ಸ್."
        ),
        CLessonTopic(
          id = "m6_t3",
          title = "Array Operations: Searching & Sorting",
          englishExplanation = "Linear Search checks each element one by one O(N). Bubble Sort repeatedly swaps adjacent out-of-order elements to sort an array.",
          kannadaMeaning = "ಸರ್ಚಿಂಗ್ ಎಂದರೆ ಅರೇಯಲ್ಲಿ ಒಂದು ಸಂಖ್ಯೆಯನ್ನು ಹುಡುಕುವುದು; ಸಾರ್ಟಿಂಗ್ ಎಂದರೆ ಏರಿಕೆ ಅಥವಾ ಇಳಿಕೆ ಕ್ರಮದಲ್ಲಿ ಜೋಡಿಸುವುದು.",
          codeExample = """#include <stdio.h>
int main() {
    int arr[] = {12, 45, 7, 29};
    int key = 7, found = -1;
    for (int i = 0; i < 4; i++) {
        if (arr[i] == key) { found = i; break; }
    }
    printf("Found at index: %d\n", found);
    return 0;
}""",
          expectedOutput = "Found at index: 2"
        )
      )
    ),

    // Module 7: Strings
    CModule(
      id = "m7",
      number = 7,
      title = "Strings",
      kannadaTitle = "ಸ್ಟ್ರಿಂಗ್‌ಗಳು (ಅಕ್ಷರ ಮಾಲೆ)",
      summary = "Null-terminated character arrays and <string.h> functions: strlen, strcpy, strcat, strcmp.",
      topics = listOf(
        CLessonTopic(
          id = "m7_t1",
          title = "Introduction & String Declaration",
          englishExplanation = "In C, a string is a 1D `char` array ending with the null character `'\\0'`. You can declare it as `char name[] = \"Pbrain\";`.",
          kannadaMeaning = "ಸಿ ಭಾಷೆಯಲ್ಲಿ ಸ್ಟ್ರಿಂಗ್ ಎಂದರೆ `'\\0'` (ನಲ್ ಕ್ಯಾರೆಕ್ಟರ್) ನೊಂದಿಗೆ ಕೊನೆಗೊಳ್ಳುವ ಅಕ್ಷರಗಳ ಅರೇ."
        ),
        CLessonTopic(
          id = "m7_t2",
          title = "String Functions: strlen(), strcpy(), strcat(), strcmp()",
          englishExplanation = "`<string.h>` provides: `strlen(s)` (length), `strcpy(dest, src)` (copy), `strcat(dest, src)` (concatenate/join), and `strcmp(s1, s2)` (returns 0 if identical).",
          kannadaMeaning = "strlen ಉದ್ದವನ್ನು, strcpy ಕಾಪಿಯನ್ನು, strcat ಜೋಡಣೆಯನ್ನು ಮತ್ತು strcmp ಎರಡು ಸ್ಟ್ರಿಂಗ್‌ಗಳನ್ನು ಹೋಲಿಸುತ್ತದೆ.",
          codeExample = """#include <stdio.h>
#include <string.h>

int main() {
    char a[30] = "Pbrain";
    char b[] = " Course";
    strcat(a, b);
    printf("Text: %s (Len: %lu)\n", a, strlen(a));
    printf("Compare: %d\n", strcmp("abc", "abc"));
    return 0;
}""",
          expectedOutput = "Text: Pbrain Course (Len: 13)\nCompare: 0"
        )
      )
    )
  )
}
