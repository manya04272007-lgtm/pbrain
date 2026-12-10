package com.example.data

import com.example.model.CProgramCategory
import com.example.model.CStructuredProgram

object CProgramsPart1Data {

  val programs: List<CStructuredProgram> = listOf(
    // ---- BASIC (1 - 10) ----
    CStructuredProgram(
      id = "c_p_001", number = 1, title = "Hello World Program",
      category = CProgramCategory.BASIC, difficulty = "Easy",
      problemDescription = "Print a classic greeting message to standard output using printf().",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    printf(\"Hello, World! Welcome to C.\\n\");\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Hello, World! Welcome to C.",
      explanation = "#include <stdio.h> provides printf(), and return 0 exits main() cleanly."
    ),
    CStructuredProgram(
      id = "c_p_002", number = 2, title = "Add Two Integers",
      category = CProgramCategory.BASIC, difficulty = "Easy",
      problemDescription = "Read two integers from user input and display their sum.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int a, b;\n    if (scanf(\"%d %d\", &a, &b) == 2) {\n        printf(\"Sum = %d\\n\", a + b);\n    }\n    return 0;\n}",
      requiredInput = "Two integers", sampleStdin = "18 24",
      expectedOutput = "Sum = 42",
      explanation = "scanf reads two %d values into addresses &a and &b, then printf outputs a + b."
    ),
    CStructuredProgram(
      id = "c_p_003", number = 3, title = "Swap Two Numbers Using Temp Variable",
      category = CProgramCategory.BASIC, difficulty = "Easy",
      problemDescription = "Exchange the values of two integer variables using a temporary variable.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int a, b, temp;\n    if (scanf(\"%d %d\", &a, &b) == 2) {\n        temp = a;\n        a = b;\n        b = temp;\n        printf(\"After Swap: a=%d b=%d\\n\", a, b);\n    }\n    return 0;\n}",
      requiredInput = "Two integers", sampleStdin = "10 25",
      expectedOutput = "After Swap: a=25 b=10",
      explanation = "Saving 'a' in 'temp' prevents losing it before assigning 'b' to 'a'."
    ),
    CStructuredProgram(
      id = "c_p_004", number = 4, title = "Swap Without Temporary Variable",
      category = CProgramCategory.BASIC, difficulty = "Easy",
      problemDescription = "Swap two integers using arithmetic addition and subtraction.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int a, b;\n    if (scanf(\"%d %d\", &a, &b) == 2) {\n        a = a + b;\n        b = a - b;\n        a = a - b;\n        printf(\"Swapped: a=%d b=%d\\n\", a, b);\n    }\n    return 0;\n}",
      requiredInput = "Two integers", sampleStdin = "7 13",
      expectedOutput = "Swapped: a=13 b=7",
      explanation = "Stores combined sum in 'a', subtracts old 'b' to recover 'a' into 'b', then subtracts to get 'b'."
    ),
    CStructuredProgram(
      id = "c_p_005", number = 5, title = "ASCII Value of a Character",
      category = CProgramCategory.BASIC, difficulty = "Easy",
      problemDescription = "Read a character and print its numeric ASCII code.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    char ch;\n    if (scanf(\" %c\", &ch) == 1) {\n        printf(\"ASCII of '%c' = %d\\n\", ch, (int)ch);\n    }\n    return 0;\n}",
      requiredInput = "A single character", sampleStdin = "A",
      expectedOutput = "ASCII of 'A' = 65",
      explanation = "Characters in C are 1-byte integers; printing with %d displays the ASCII value."
    ),
    CStructuredProgram(
      id = "c_p_006", number = 6, title = "Size of Basic Data Types",
      category = CProgramCategory.BASIC, difficulty = "Easy",
      problemDescription = "Print memory sizes in bytes of char, int, float, and double on the target machine.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    printf(\"char: %zu byte\\n\", sizeof(char));\n    printf(\"int: %zu bytes\\n\", sizeof(int));\n    printf(\"float: %zu bytes\\n\", sizeof(float));\n    printf(\"double: %zu bytes\\n\", sizeof(double));\n    return 0;\n}",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "char: 1 byte\nint: 4 bytes\nfloat: 4 bytes\ndouble: 8 bytes",
      explanation = "sizeof returns size_t, printed cleanly with %zu."
    ),
    CStructuredProgram(
      id = "c_p_007", number = 7, title = "Area and Circumference of Circle",
      category = CProgramCategory.BASIC, difficulty = "Easy",
      problemDescription = "Given radius r, compute circle area and circumference using PI = 3.14159.",
      sourceCode = "#include <stdio.h>\n#define PI 3.14159\n\nint main(void) {\n    double r;\n    if (scanf(\"%lf\", &r) == 1) {\n        printf(\"Area = %.2f\\n\", PI * r * r);\n        printf(\"Circumference = %.2f\\n\", 2 * PI * r);\n    }\n    return 0;\n}",
      requiredInput = "Circle radius", sampleStdin = "5",
      expectedOutput = "Area = 78.54\nCircumference = 31.42",
      explanation = "Preprocessor constant PI replaces symbols at compile time; %.2f rounds to 2 decimals."
    ),
    CStructuredProgram(
      id = "c_p_008", number = 8, title = "Celsius to Fahrenheit Converter",
      category = CProgramCategory.BASIC, difficulty = "Easy",
      problemDescription = "Convert a temperature from Celsius to Fahrenheit.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    double c;\n    if (scanf(\"%lf\", &c) == 1) {\n        double f = (c * 9.0 / 5.0) + 32.0;\n        printf(\"%.1f C = %.1f F\\n\", c, f);\n    }\n    return 0;\n}",
      requiredInput = "Temperature in Celsius", sampleStdin = "37",
      expectedOutput = "37.0 C = 98.6 F",
      explanation = "Using 9.0 / 5.0 ensures floating-point division instead of integer division (1)."
    ),
    CStructuredProgram(
      id = "c_p_009", number = 9, title = "Simple Interest Calculator",
      category = CProgramCategory.BASIC, difficulty = "Easy",
      problemDescription = "Compute simple interest (P * R * T) / 100 and total payable amount.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    double p, r, t;\n    if (scanf(\"%lf %lf %lf\", &p, &r, &t) == 3) {\n        double si = (p * r * t) / 100.0;\n        printf(\"Simple Interest = %.2f\\nTotal = %.2f\\n\", si, p + si);\n    }\n    return 0;\n}",
      requiredInput = "Principal, Rate %, Years", sampleStdin = "5000 8 2",
      expectedOutput = "Simple Interest = 800.00\nTotal = 5800.00",
      explanation = "Reads three doubles with %lf and displays formatted interest and total."
    ),
    CStructuredProgram(
      id = "c_p_010", number = 10, title = "Quotient and Remainder",
      category = CProgramCategory.BASIC, difficulty = "Easy",
      problemDescription = "Find integer division quotient and modulo remainder.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int a, b;\n    if (scanf(\"%d %d\", &a, &b) == 2 && b != 0) {\n        printf(\"Quotient = %d\\nRemainder = %d\\n\", a / b, a % b);\n    }\n    return 0;\n}",
      requiredInput = "Dividend and non-zero divisor", sampleStdin = "29 5",
      expectedOutput = "Quotient = 5\nRemainder = 4",
      explanation = "/ performs integer quotient truncation and % gives integer remainder."
    ),

    // ---- CONDITIONAL (11 - 20) ----
    CStructuredProgram(
      id = "c_p_011", number = 11, title = "Even or Odd Checker",
      category = CProgramCategory.CONDITIONAL, difficulty = "Easy",
      problemDescription = "Determine whether an input integer is even or odd.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n;\n    if (scanf(\"%d\", &n) == 1) {\n        if (n % 2 == 0) printf(\"%d is Even\\n\", n);\n        else printf(\"%d is Odd\\n\", n);\n    }\n    return 0;\n}",
      requiredInput = "One integer", sampleStdin = "46",
      expectedOutput = "46 is Even",
      explanation = "Any integer with n % 2 == 0 is evenly divisible by 2."
    ),
    CStructuredProgram(
      id = "c_p_012", number = 12, title = "Largest of Three Numbers",
      category = CProgramCategory.CONDITIONAL, difficulty = "Easy",
      problemDescription = "Compare three integers and print the largest value.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int a, b, c;\n    if (scanf(\"%d %d %d\", &a, &b, &c) == 3) {\n        int max = a;\n        if (b > max) max = b;\n        if (c > max) max = c;\n        printf(\"Largest = %d\\n\", max);\n    }\n    return 0;\n}",
      requiredInput = "Three integers", sampleStdin = "14 91 53",
      expectedOutput = "Largest = 91",
      explanation = "Tracks max progressively across two simple conditional comparisons."
    ),
    CStructuredProgram(
      id = "c_p_013", number = 13, title = "Leap Year Checker",
      category = CProgramCategory.CONDITIONAL, difficulty = "Easy",
      problemDescription = "Check whether a calendar year is a leap year using standard Gregorian rules.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int y;\n    if (scanf(\"%d\", &y) == 1) {\n        int leap = (y % 400 == 0) || (y % 4 == 0 && y % 100 != 0);\n        printf(\"%d is %s\\n\", y, leap ? \"a Leap Year\" : \"not a Leap Year\");\n    }\n    return 0;\n}",
      requiredInput = "Year integer", sampleStdin = "2024",
      expectedOutput = "2024 is a Leap Year",
      explanation = "Years divisible by 400 or (by 4 but not 100) are leap years."
    ),
    CStructuredProgram(
      id = "c_p_014", number = 14, title = "Positive Negative or Zero",
      category = CProgramCategory.CONDITIONAL, difficulty = "Easy",
      problemDescription = "Classify a signed integer using an else-if ladder.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n;\n    if (scanf(\"%d\", &n) == 1) {\n        if (n > 0) printf(\"Positive\\n\");\n        else if (n < 0) printf(\"Negative\\n\");\n        else printf(\"Zero\\n\");\n    }\n    return 0;\n}",
      requiredInput = "One integer", sampleStdin = "-12",
      expectedOutput = "Negative",
      explanation = "Else-if ladder tests mutually exclusive branches in top-down order."
    ),
    CStructuredProgram(
      id = "c_p_015", number = 15, title = "Vowel or Consonant Classifier",
      category = CProgramCategory.CONDITIONAL, difficulty = "Easy",
      problemDescription = "Check if an alphabetic character is a vowel (a, e, i, o, u) or consonant.",
      sourceCode = "#include <stdio.h>\n#include <ctype.h>\n\nint main(void) {\n    char ch;\n    if (scanf(\" %c\", &ch) == 1) {\n        char l = (char)tolower((unsigned char)ch);\n        if (l=='a'||l=='e'||l=='i'||l=='o'||l=='u') printf(\"%c is Vowel\\n\", ch);\n        else if (isalpha((unsigned char)l)) printf(\"%c is Consonant\\n\", ch);\n        else printf(\"Not a letter\\n\");\n    }\n    return 0;\n}",
      requiredInput = "A letter", sampleStdin = "E",
      expectedOutput = "E is Vowel",
      explanation = "Converts letter to lowercase with tolower() before checking vowels."
    ),
    CStructuredProgram(
      id = "c_p_016", number = 16, title = "Student Grade Calculator",
      category = CProgramCategory.CONDITIONAL, difficulty = "Easy",
      problemDescription = "Assign grade A, B, C, D, or F based on percentage marks.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int m;\n    if (scanf(\"%d\", &m) == 1) {\n        char grade;\n        if (m >= 90) grade = 'A';\n        else if (m >= 80) grade = 'B';\n        else if (m >= 70) grade = 'C';\n        else if (m >= 60) grade = 'D';\n        else grade = 'F';\n        printf(\"Marks: %d -> Grade %c\\n\", m, grade);\n    }\n    return 0;\n}",
      requiredInput = "Marks (0-100)", sampleStdin = "84",
      expectedOutput = "Marks: 84 -> Grade B",
      explanation = "Checks highest threshold down to lowest so only the matching grade band runs."
    ),
    CStructuredProgram(
      id = "c_p_017", number = 17, title = "Switch Case Day of Week",
      category = CProgramCategory.CONDITIONAL, difficulty = "Easy",
      problemDescription = "Map day numbers 1..7 to weekday names using switch-case.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int d;\n    if (scanf(\"%d\", &d) == 1) {\n        switch (d) {\n            case 1: printf(\"Monday\\n\"); break;\n            case 2: printf(\"Tuesday\\n\"); break;\n            case 3: printf(\"Wednesday\\n\"); break;\n            case 4: printf(\"Thursday\\n\"); break;\n            case 5: printf(\"Friday\\n\"); break;\n            case 6: printf(\"Saturday\\n\"); break;\n            case 7: printf(\"Sunday\\n\"); break;\n            default: printf(\"Invalid Day\\n\");\n        }\n    }\n    return 0;\n}",
      requiredInput = "Day number 1-7", sampleStdin = "5",
      expectedOutput = "Friday",
      explanation = "Each case ends with break; to avoid falling through into later cases."
    ),
    CStructuredProgram(
      id = "c_p_018", number = 18, title = "Switch Case Mini Calculator",
      category = CProgramCategory.CONDITIONAL, difficulty = "Easy",
      problemDescription = "Evaluate basic arithmetic expression using switch statement.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int a, b;\n    char op;\n    if (scanf(\"%d %c %d\", &a, &op, &b) == 3) {\n        switch (op) {\n            case '+': printf(\"%d\\n\", a + b); break;\n            case '-': printf(\"%d\\n\", a - b); break;\n            case '*': printf(\"%d\\n\", a * b); break;\n            case '/': printf(\"%d\\n\", b != 0 ? a / b : 0); break;\n            default: printf(\"Invalid\\n\");\n        }\n    }\n    return 0;\n}",
      requiredInput = "Expression like 15 * 4", sampleStdin = "15 * 4",
      expectedOutput = "60",
      explanation = "Dispatches on character operator constant inside switch."
    ),
    CStructuredProgram(
      id = "c_p_019", number = 19, title = "Quadratic Equation Roots Nature",
      category = CProgramCategory.CONDITIONAL, difficulty = "Medium",
      problemDescription = "Compute roots or discriminant status for ax^2 + bx + c = 0.",
      sourceCode = "#include <stdio.h>\n#include <math.h>\n\nint main(void) {\n    double a, b, c;\n    if (scanf(\"%lf %lf %lf\", &a, &b, &c) == 3) {\n        double d = b * b - 4 * a * c;\n        if (d > 0) printf(\"Two distinct roots: %.2f, %.2f\\n\", (-b + sqrt(d)) / (2 * a), (-b - sqrt(d)) / (2 * a));\n        else if (d == 0) printf(\"One repeated root: %.2f\\n\", -b / (2 * a));\n        else printf(\"Complex roots (D = %.2f)\\n\", d);\n    }\n    return 0;\n}",
      requiredInput = "Coefficients a b c", sampleStdin = "1 -5 6",
      expectedOutput = "Two distinct roots: 3.00, 2.00",
      explanation = "Uses discriminant D = b^2 - 4ac to branch across root types."
    ),
    CStructuredProgram(
      id = "c_p_020", number = 20, title = "Triangle Validity Check",
      category = CProgramCategory.CONDITIONAL, difficulty = "Easy",
      problemDescription = "Check whether three side lengths can form a valid triangle.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int a, b, c;\n    if (scanf(\"%d %d %d\", &a, &b, &c) == 3) {\n        if (a + b > c && a + c > b && b + c > a) printf(\"Valid Triangle\\n\");\n        else printf(\"Invalid Triangle\\n\");\n    }\n    return 0;\n}",
      requiredInput = "Three side lengths", sampleStdin = "3 4 5",
      expectedOutput = "Valid Triangle",
      explanation = "Sum of any two sides must strictly exceed the third side."
    ),

    // ---- LOOP (21 - 30) ----
    CStructuredProgram(
      id = "c_p_021", number = 21, title = "Sum of First N Natural Numbers",
      category = CProgramCategory.LOOP, difficulty = "Easy",
      problemDescription = "Sum all integers from 1 to N using a for loop.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n, sum = 0;\n    if (scanf(\"%d\", &n) == 1) {\n        for (int i = 1; i <= n; i++) sum += i;\n        printf(\"Sum(1..%d) = %d\\n\", n, sum);\n    }\n    return 0;\n}",
      requiredInput = "Positive integer N", sampleStdin = "10",
      expectedOutput = "Sum(1..10) = 55",
      explanation = "Accumulates i from 1 through N inside a single loop."
    ),
    CStructuredProgram(
      id = "c_p_022", number = 22, title = "Multiplication Table Generator",
      category = CProgramCategory.LOOP, difficulty = "Easy",
      problemDescription = "Print the multiplication table for N up to 5 rows.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n;\n    if (scanf(\"%d\", &n) == 1) {\n        for (int i = 1; i <= 5; i++) {\n            printf(\"%d x %d = %d\\n\", n, i, n * i);\n        }\n    }\n    return 0;\n}",
      requiredInput = "Integer N", sampleStdin = "7",
      expectedOutput = "7 x 1 = 7\n7 x 2 = 14\n7 x 3 = 21\n7 x 4 = 28\n7 x 5 = 35",
      explanation = "Formats each multiplication row cleanly inside a for loop."
    ),
    CStructuredProgram(
      id = "c_p_023", number = 23, title = "Factorial Using Loop",
      category = CProgramCategory.LOOP, difficulty = "Easy",
      problemDescription = "Calculate factorial N! iteratively with long long precision.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n;\n    long long fact = 1;\n    if (scanf(\"%d\", &n) == 1) {\n        for (int i = 2; i <= n; i++) fact *= i;\n        printf(\"%d! = %lld\\n\", n, fact);\n    }\n    return 0;\n}",
      requiredInput = "Non-negative integer N", sampleStdin = "6",
      expectedOutput = "6! = 720",
      explanation = "Starts at 1 so 0! and 1! naturally return 1, then multiplies up to n."
    ),
    CStructuredProgram(
      id = "c_p_024", number = 24, title = "Fibonacci Sequence up to N Terms",
      category = CProgramCategory.LOOP, difficulty = "Easy",
      problemDescription = "Generate the first N Fibonacci numbers iteratively.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n;\n    if (scanf(\"%d\", &n) == 1) {\n        int a = 0, b = 1;\n        for (int i = 0; i < n; i++) {\n            printf(\"%s%d\", i ? \" \" : \"\", a);\n            int next = a + b;\n            a = b;\n            b = next;\n        }\n        printf(\"\\n\");\n    }\n    return 0;\n}",
      requiredInput = "Number of terms N", sampleStdin = "7",
      expectedOutput = "0 1 1 2 3 5 8",
      explanation = "Shifts pair (a, b) forward without needing an array."
    ),
    CStructuredProgram(
      id = "c_p_025", number = 25, title = "Count Digits Using While Loop",
      category = CProgramCategory.LOOP, difficulty = "Easy",
      problemDescription = "Count total digits in an integer using a do-while loop.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    long long n;\n    if (scanf(\"%lld\", &n) == 1) {\n        if (n < 0) n = -n;\n        int digits = 0;\n        do { digits++; n /= 10; } while (n > 0);\n        printf(\"Digits = %d\\n\", digits);\n    }\n    return 0;\n}",
      requiredInput = "An integer", sampleStdin = "98765",
      expectedOutput = "Digits = 5",
      explanation = "do-while ensures even input 0 counts correctly as 1 digit."
    ),
    CStructuredProgram(
      id = "c_p_026", number = 26, title = "Reverse an Integer",
      category = CProgramCategory.LOOP, difficulty = "Easy",
      problemDescription = "Reverse the digits of a given positive integer.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n, rev = 0;\n    if (scanf(\"%d\", &n) == 1) {\n        while (n > 0) {\n            rev = rev * 10 + (n % 10);\n            n /= 10;\n        }\n        printf(\"Reversed = %d\\n\", rev);\n    }\n    return 0;\n}",
      requiredInput = "Positive integer", sampleStdin = "12345",
      expectedOutput = "Reversed = 54321",
      explanation = "Extracts last digit with % 10 and shifts rev left by multiplying by 10."
    ),
    CStructuredProgram(
      id = "c_p_027", number = 27, title = "Right Triangle Star Pattern",
      category = CProgramCategory.LOOP, difficulty = "Easy",
      problemDescription = "Print a right-angled triangle of stars with N rows using nested loops.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n;\n    if (scanf(\"%d\", &n) == 1) {\n        for (int i = 1; i <= n; i++) {\n            for (int j = 1; j <= i; j++) printf(\"*\");\n            printf(\"\\n\");\n        }\n    }\n    return 0;\n}",
      requiredInput = "Row count N", sampleStdin = "4",
      expectedOutput = "*\n**\n***\n****",
      explanation = "Outer loop picks row number i; inner loop prints i asterisks."
    ),
    CStructuredProgram(
      id = "c_p_028", number = 28, title = "Centered Number Pyramid Pattern",
      category = CProgramCategory.LOOP, difficulty = "Medium",
      problemDescription = "Print a symmetric numeric pyramid pattern for N rows.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n;\n    if (scanf(\"%d\", &n) == 1) {\n        for (int i = 1; i <= n; i++) {\n            for (int s = 0; s < n - i; s++) printf(\" \");\n            for (int j = 1; j <= i; j++) printf(\"%d\", j);\n            for (int j = i - 1; j >= 1; j--) printf(\"%d\", j);\n            printf(\"\\n\");\n        }\n    }\n    return 0;\n}",
      requiredInput = "Height N", sampleStdin = "4",
      expectedOutput = "   1\n  121\n 12321\n1234321",
      explanation = "Prints leading spaces, ascending digits up to i, then descending digits back to 1."
    ),
    CStructuredProgram(
      id = "c_p_029", number = 29, title = "Power Without pow() Function",
      category = CProgramCategory.LOOP, difficulty = "Easy",
      problemDescription = "Compute base^exp using a loop.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int base, exp;\n    long long ans = 1;\n    if (scanf(\"%d %d\", &base, &exp) == 2) {\n        for (int i = 0; i < exp; i++) ans *= base;\n        printf(\"%lld\\n\", ans);\n    }\n    return 0;\n}",
      requiredInput = "Base and non-negative exponent", sampleStdin = "2 10",
      expectedOutput = "1024",
      explanation = "Multiplies ans by base exp times."
    ),
    CStructuredProgram(
      id = "c_p_030", number = 30, title = "Skip Multiples Using continue",
      category = CProgramCategory.LOOP, difficulty = "Easy",
      problemDescription = "Print numbers from 1 to N skipping multiples of 3.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n, first = 1;\n    if (scanf(\"%d\", &n) == 1) {\n        for (int i = 1; i <= n; i++) {\n            if (i % 3 == 0) continue;\n            printf(\"%s%d\", first ? \"\" : \" \", i);\n            first = 0;\n        }\n        printf(\"\\n\");\n    }\n    return 0;\n}",
      requiredInput = "Upper bound N", sampleStdin = "8",
      expectedOutput = "1 2 4 5 7 8",
      explanation = "continue jumps directly to the next loop step whenever i % 3 == 0."
    ),

    // ---- NUMBER (31 - 40) ----
    CStructuredProgram(
      id = "c_p_031", number = 31, title = "Prime Number Check",
      category = CProgramCategory.NUMBER, difficulty = "Easy",
      problemDescription = "Check whether a number is prime in O(sqrt(n)) time.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n;\n    if (scanf(\"%d\", &n) == 1) {\n        int prime = n > 1;\n        for (int i = 2; i * i <= n && prime; i++) {\n            if (n % i == 0) prime = 0;\n        }\n        printf(\"%d is %s\\n\", n, prime ? \"Prime\" : \"Not Prime\");\n    }\n    return 0;\n}",
      requiredInput = "Integer n", sampleStdin = "29",
      expectedOutput = "29 is Prime",
      explanation = "Only factors up to sqrt(n) need checking."
    ),
    CStructuredProgram(
      id = "c_p_032", number = 32, title = "Palindrome Number Check",
      category = CProgramCategory.NUMBER, difficulty = "Easy",
      problemDescription = "Verify if an integer reads the same backwards.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n;\n    if (scanf(\"%d\", &n) == 1) {\n        int orig = n, rev = 0;\n        while (n > 0) { rev = rev * 10 + n % 10; n /= 10; }\n        printf(\"%s\\n\", (orig == rev) ? \"Palindrome\" : \"Not Palindrome\");\n    }\n    return 0;\n}",
      requiredInput = "Positive integer", sampleStdin = "1221",
      expectedOutput = "Palindrome",
      explanation = "Saves original copy before reversing digits so both can be compared."
    ),
    CStructuredProgram(
      id = "c_p_033", number = 33, title = "Armstrong Number (3-Digit)",
      category = CProgramCategory.NUMBER, difficulty = "Medium",
      problemDescription = "Check whether sum of cubes of digits equals the number itself (e.g., 153).",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n;\n    if (scanf(\"%d\", &n) == 1) {\n        int orig = n, sum = 0;\n        while (n > 0) {\n            int d = n % 10;\n            sum += d * d * d;\n            n /= 10;\n        }\n        printf(\"%s\\n\", sum == orig ? \"Armstrong\" : \"Not Armstrong\");\n    }\n    return 0;\n}",
      requiredInput = "3-digit integer", sampleStdin = "153",
      expectedOutput = "Armstrong",
      explanation = "1^3 + 5^3 + 3^3 = 1 + 125 + 27 = 153."
    ),
    CStructuredProgram(
      id = "c_p_034", number = 34, title = "Sum of Digits of Number",
      category = CProgramCategory.NUMBER, difficulty = "Easy",
      problemDescription = "Compute the sum of all decimal digits in N.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n, sum = 0;\n    if (scanf(\"%d\", &n) == 1) {\n        while (n > 0) { sum += n % 10; n /= 10; }\n        printf(\"Digit Sum = %d\\n\", sum);\n    }\n    return 0;\n}",
      requiredInput = "Positive integer", sampleStdin = "4829",
      expectedOutput = "Digit Sum = 23",
      explanation = "4 + 8 + 2 + 9 = 23."
    ),
    CStructuredProgram(
      id = "c_p_035", number = 35, title = "GCD and LCM of Two Numbers",
      category = CProgramCategory.NUMBER, difficulty = "Medium",
      problemDescription = "Find Greatest Common Divisor and Least Common Multiple.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int a, b;\n    if (scanf(\"%d %d\", &a, &b) == 2) {\n        int x = a, y = b;\n        while (y != 0) { int t = x % y; x = y; y = t; }\n        int lcm = (a / x) * b;\n        printf(\"GCD=%d LCM=%d\\n\", x, lcm);\n    }\n    return 0;\n}",
      requiredInput = "Two positive integers", sampleStdin = "12 18",
      expectedOutput = "GCD=6 LCM=36",
      explanation = "Uses Euclidean algorithm for GCD and (a / gcd) * b for LCM."
    ),
    CStructuredProgram(
      id = "c_p_036", number = 36, title = "Perfect Number Check",
      category = CProgramCategory.NUMBER, difficulty = "Medium",
      problemDescription = "Check whether sum of proper divisors equals the number (e.g., 28 = 1+2+4+7+14).",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n, sum = 0;\n    if (scanf(\"%d\", &n) == 1) {\n        for (int i = 1; i <= n / 2; i++) {\n            if (n % i == 0) sum += i;\n        }\n        printf(\"%s\\n\", sum == n ? \"Perfect Number\" : \"Not Perfect\");\n    }\n    return 0;\n}",
      requiredInput = "Positive integer", sampleStdin = "28",
      expectedOutput = "Perfect Number",
      explanation = "Sums proper divisors 1..n/2 and checks equality with n."
    ),
    CStructuredProgram(
      id = "c_p_037", number = 37, title = "Strong Number Check",
      category = CProgramCategory.NUMBER, difficulty = "Medium",
      problemDescription = "Check if sum of factorials of digits equals original number (e.g., 145 = 1!+4!+5!).",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n;\n    if (scanf(\"%d\", &n) == 1) {\n        int orig = n, sum = 0;\n        while (n > 0) {\n            int d = n % 10, f = 1;\n            for (int i = 2; i <= d; i++) f *= i;\n            sum += f;\n            n /= 10;\n        }\n        printf(\"%s\\n\", sum == orig ? \"Strong Number\" : \"Not Strong\");\n    }\n    return 0;\n}",
      requiredInput = "Positive integer", sampleStdin = "145",
      expectedOutput = "Strong Number",
      explanation = "1! + 4! + 5! = 1 + 24 + 120 = 145."
    ),
    CStructuredProgram(
      id = "c_p_038", number = 38, title = "Decimal to Binary Conversion",
      category = CProgramCategory.NUMBER, difficulty = "Medium",
      problemDescription = "Print binary representation of a decimal integer.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n, bits[32], idx = 0;\n    if (scanf(\"%d\", &n) == 1) {\n        if (n == 0) { printf(\"0\\n\"); return 0; }\n        while (n > 0) { bits[idx++] = n % 2; n /= 2; }\n        for (int i = idx - 1; i >= 0; i--) printf(\"%d\", bits[i]);\n        printf(\"\\n\");\n    }\n    return 0;\n}",
      requiredInput = "Non-negative decimal integer", sampleStdin = "25",
      expectedOutput = "11001",
      explanation = "Collects remainders modulo 2 and prints them in reverse order."
    ),
    CStructuredProgram(
      id = "c_p_039", number = 39, title = "Binary to Decimal Conversion",
      category = CProgramCategory.NUMBER, difficulty = "Medium",
      problemDescription = "Convert a binary number string into base-10 integer.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    char bin[65];\n    if (scanf(\"%64s\", bin) == 1) {\n        int dec = 0;\n        for (int i = 0; bin[i] != '\\0'; i++) {\n            dec = dec * 2 + (bin[i] - '0');\n        }\n        printf(\"Decimal = %d\\n\", dec);\n    }\n    return 0;\n}",
      requiredInput = "Binary string", sampleStdin = "1101",
      expectedOutput = "Decimal = 13",
      explanation = "Shifts accumulator left (* 2) and adds each bit left-to-right."
    ),
    CStructuredProgram(
      id = "c_p_040", number = 40, title = "Primes in Range Using Sieve Logic",
      category = CProgramCategory.NUMBER, difficulty = "Medium",
      problemDescription = "Print all prime numbers from 2 up to N.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n, first = 1;\n    if (scanf(\"%d\", &n) == 1) {\n        for (int k = 2; k <= n; k++) {\n            int ok = 1;\n            for (int d = 2; d * d <= k; d++) if (k % d == 0) { ok = 0; break; }\n            if (ok) { printf(\"%s%d\", first ? \"\" : \" \", k); first = 0; }\n        }\n        printf(\"\\n\");\n    }\n    return 0;\n}",
      requiredInput = "Upper bound N", sampleStdin = "20",
      expectedOutput = "2 3 5 7 11 13 17 19",
      explanation = "Tests primality for each candidate up to N cleanly."
    ),

    // ---- ARRAY (41 - 50) ----
    CStructuredProgram(
      id = "c_p_041", number = 41, title = "Array Sum and Average",
      category = CProgramCategory.ARRAY, difficulty = "Easy",
      problemDescription = "Read N array elements and print their sum and average.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n, arr[100], sum = 0;\n    if (scanf(\"%d\", &n) == 1) {\n        for (int i = 0; i < n; i++) { scanf(\"%d\", &arr[i]); sum += arr[i]; }\n        printf(\"Sum=%d Avg=%.2f\\n\", sum, (double)sum / n);\n    }\n    return 0;\n}",
      requiredInput = "N then N integers", sampleStdin = "4\n10 20 30 40",
      expectedOutput = "Sum=100 Avg=25.00",
      explanation = "Iterates indices 0..n-1 accumulating sum, then casts to double before dividing."
    ),
    CStructuredProgram(
      id = "c_p_042", number = 42, title = "Maximum and Minimum in Array",
      category = CProgramCategory.ARRAY, difficulty = "Easy",
      problemDescription = "Find both smallest and largest elements in a 1D array.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n, arr[100];\n    if (scanf(\"%d\", &n) != 1 || n <= 0) return 0;\n    for (int i = 0; i < n; i++) scanf(\"%d\", &arr[i]);\n    int mn = arr[0], mx = arr[0];\n    for (int i = 1; i < n; i++) {\n        if (arr[i] < mn) mn = arr[i];\n        if (arr[i] > mx) mx = arr[i];\n    }\n    printf(\"Min=%d Max=%d\\n\", mn, mx);\n    return 0;\n}",
      requiredInput = "N then N integers", sampleStdin = "5\n14 3 88 21 9",
      expectedOutput = "Min=3 Max=88",
      explanation = "Initializes both mn and mx from arr[0] and updates across remaining elements."
    ),
    CStructuredProgram(
      id = "c_p_043", number = 43, title = "Second Largest Element in Array",
      category = CProgramCategory.ARRAY, difficulty = "Medium",
      problemDescription = "Find the second largest distinct element in a single scan.",
      sourceCode = "#include <stdio.h>\n#include <limits.h>\n\nint main(void) {\n    int n, arr[100];\n    if (scanf(\"%d\", &n) != 1) return 0;\n    for (int i = 0; i < n; i++) scanf(\"%d\", &arr[i]);\n    int first = INT_MIN, second = INT_MIN;\n    for (int i = 0; i < n; i++) {\n        if (arr[i] > first) { second = first; first = arr[i]; }\n        else if (arr[i] > second && arr[i] < first) second = arr[i];\n    }\n    printf(\"Second Largest = %d\\n\", second);\n    return 0;\n}",
      requiredInput = "N then N integers", sampleStdin = "5\n12 45 23 67 50",
      expectedOutput = "Second Largest = 50",
      explanation = "Tracks top two values in one O(n) pass."
    ),
    CStructuredProgram(
      id = "c_p_044", number = 44, title = "Reverse Array In-Place",
      category = CProgramCategory.ARRAY, difficulty = "Easy",
      problemDescription = "Reverse array elements by swapping symmetric endpoints.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n, a[100];\n    if (scanf(\"%d\", &n) != 1) return 0;\n    for (int i = 0; i < n; i++) scanf(\"%d\", &a[i]);\n    for (int i = 0; i < n / 2; i++) {\n        int t = a[i]; a[i] = a[n - 1 - i]; a[n - 1 - i] = t;\n    }\n    for (int i = 0; i < n; i++) printf(\"%s%d\", i ? \" \" : \"\", a[i]);\n    printf(\"\\n\");\n    return 0;\n}",
      requiredInput = "N then N integers", sampleStdin = "5\n10 20 30 40 50",
      expectedOutput = "50 40 30 20 10",
      explanation = "Swaps index i with (n - 1 - i) up to midpoint."
    ),
    CStructuredProgram(
      id = "c_p_045", number = 45, title = "Linear Search in Array",
      category = CProgramCategory.ARRAY, difficulty = "Easy",
      problemDescription = "Search for target key sequentially and print its index or -1.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n, key, a[100], idx = -1;\n    if (scanf(\"%d\", &n) != 1) return 0;\n    for (int i = 0; i < n; i++) scanf(\"%d\", &a[i]);\n    scanf(\"%d\", &key);\n    for (int i = 0; i < n; i++) if (a[i] == key) { idx = i; break; }\n    printf(\"Index = %d\\n\", idx);\n    return 0;\n}",
      requiredInput = "N, N elements, then key", sampleStdin = "4\n11 22 33 44\n33",
      expectedOutput = "Index = 2",
      explanation = "Stops immediately on first matching element using break."
    ),
    CStructuredProgram(
      id = "c_p_046", number = 46, title = "Bubble Sort Ascending",
      category = CProgramCategory.ARRAY, difficulty = "Easy",
      problemDescription = "Sort an array in ascending order using Bubble Sort.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n, a[100];\n    if (scanf(\"%d\", &n) != 1) return 0;\n    for (int i = 0; i < n; i++) scanf(\"%d\", &a[i]);\n    for (int i = 0; i < n - 1; i++) {\n        for (int j = 0; j < n - 1 - i; j++) {\n            if (a[j] > a[j + 1]) { int t = a[j]; a[j] = a[j + 1]; a[j + 1] = t; }\n        }\n    }\n    for (int i = 0; i < n; i++) printf(\"%s%d\", i ? \" \" : \"\", a[i]);\n    printf(\"\\n\");\n    return 0;\n}",
      requiredInput = "N then N integers", sampleStdin = "5\n42 15 8 29 4",
      expectedOutput = "4 8 15 29 42",
      explanation = "Repeatedly swaps out-of-order adjacent pairs."
    ),
    CStructuredProgram(
      id = "c_p_047", number = 47, title = "Remove Duplicates from Sorted Array",
      category = CProgramCategory.ARRAY, difficulty = "Medium",
      problemDescription = "Compact a sorted array in-place to keep only unique values.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int n, a[100];\n    if (scanf(\"%d\", &n) != 1 || n <= 0) return 0;\n    for (int i = 0; i < n; i++) scanf(\"%d\", &a[i]);\n    int k = 1;\n    for (int i = 1; i < n; i++) if (a[i] != a[k - 1]) a[k++] = a[i];\n    for (int i = 0; i < k; i++) printf(\"%s%d\", i ? \" \" : \"\", a[i]);\n    printf(\"\\n\");\n    return 0;\n}",
      requiredInput = "N then N sorted integers", sampleStdin = "7\n1 1 2 3 3 3 5",
      expectedOutput = "1 2 3 5",
      explanation = "Write pointer k advances only when a new distinct element appears."
    ),
    CStructuredProgram(
      id = "c_p_048", number = 48, title = "Matrix Addition (2x2)",
      category = CProgramCategory.ARRAY, difficulty = "Easy",
      problemDescription = "Add two 2x2 matrices and print the resulting 2x2 matrix.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int a[2][2], b[2][2];\n    for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) scanf(\"%d\", &a[i][j]);\n    for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) scanf(\"%d\", &b[i][j]);\n    for (int i = 0; i < 2; i++) {\n        printf(\"%d %d\\n\", a[i][0] + b[i][0], a[i][1] + b[i][1]);\n    }\n    return 0;\n}",
      requiredInput = "4 ints for A, 4 ints for B", sampleStdin = "1 2 3 4\n5 6 7 8",
      expectedOutput = "6 8\n10 12",
      explanation = "Adds corresponding row-column positions a[i][j] + b[i][j]."
    ),
    CStructuredProgram(
      id = "c_p_049", number = 49, title = "Matrix Transpose",
      category = CProgramCategory.ARRAY, difficulty = "Medium",
      problemDescription = "Compute transpose of a 2x3 matrix into a 3x2 matrix.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int m[2][3];\n    for (int i = 0; i < 2; i++) for (int j = 0; j < 3; j++) scanf(\"%d\", &m[i][j]);\n    for (int j = 0; j < 3; j++) {\n        printf(\"%d %d\\n\", m[0][j], m[1][j]);\n    }\n    return 0;\n}",
      requiredInput = "6 integers (2x3)", sampleStdin = "1 2 3\n4 5 6",
      expectedOutput = "1 4\n2 5\n3 6",
      explanation = "Swaps row and column indices when printing."
    ),
    CStructuredProgram(
      id = "c_p_050", number = 50, title = "Matrix Multiplication (2x2)",
      category = CProgramCategory.ARRAY, difficulty = "Medium",
      problemDescription = "Multiply two 2x2 matrices using dot products.",
      sourceCode = "#include <stdio.h>\n\nint main(void) {\n    int a[2][2], b[2][2], c[2][2] = {0};\n    for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) scanf(\"%d\", &a[i][j]);\n    for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) scanf(\"%d\", &b[i][j]);\n    for (int i = 0; i < 2; i++) for (int j = 0; j < 2; j++) for (int k = 0; k < 2; k++) c[i][j] += a[i][k] * b[k][j];\n    for (int i = 0; i < 2; i++) printf(\"%d %d\\n\", c[i][0], c[i][1]);\n    return 0;\n}",
      requiredInput = "4 ints for A, 4 ints for B", sampleStdin = "1 2 3 4\n2 0 1 2",
      expectedOutput = "4 4\n10 8",
      explanation = "Classic triple nested loop c[i][j] = sum(a[i][k] * b[k][j])."
    )
  )
}
