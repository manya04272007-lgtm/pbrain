package com.example.data

import com.example.model.CPracticalProgram

object CCourseProgramsData {

  val programs: List<CPracticalProgram> = listOf(
    CPracticalProgram(
      id = "cp_1",
      number = 1,
      title = "Hello World",
      kannadaTitle = "ಹಲೋ ವರ್ಲ್ಡ್ ಪ್ರೋಗ್ರಾಂ",
      sourceCode = """#include <stdio.h>

int main() {
    printf("Hello, World!\n");
    return 0;
}""",
      explanation = "Includes <stdio.h> for printf() and prints 'Hello, World!' to standard output before returning 0.",
      kannadaMeaning = "ಪರದೆಯ ಮೇಲೆ 'Hello, World!' ಎಂದು ಮುದ್ರಿಸುವ ಮೊದಲ ಸರಳ ಸಿ ಪ್ರೋಗ್ರಾಂ.",
      expectedOutput = "Hello, World!"
    ),
    CPracticalProgram(
      id = "cp_2",
      number = 2,
      title = "Add Two Numbers",
      kannadaTitle = "ಎರಡು ಸಂಖ್ಯೆಗಳನ್ನು ಕೂಡಿಸುವುದು",
      sourceCode = """#include <stdio.h>

int main() {
    int a, b, sum;
    scanf("%d %d", &a, &b);
    sum = a + b;
    printf("Sum = %d\n", sum);
    return 0;
}""",
      explanation = "Reads two integers from stdin using scanf() and prints their sum.",
      kannadaMeaning = "ಎರಡು ಪೂರ್ಣಾಂಕಗಳನ್ನು ಇನ್‌ಪುಟ್ ಪಡೆದು ಅವುಗಳ ಮೊತ್ತವನ್ನು ತೋರಿಸುತ್ತದೆ.",
      sampleStdin = "12 28",
      expectedOutput = "Sum = 40"
    ),
    CPracticalProgram(
      id = "cp_3",
      number = 3,
      title = "Find Area of Circle",
      kannadaTitle = "ವೃತ್ತದ ವಿಸ್ತೀರ್ಣ ಕಂಡುಹಿಡಿಯುವುದು",
      sourceCode = """#include <stdio.h>
#define PI 3.14159

int main() {
    float r, area;
    scanf("%f", &r);
    area = PI * r * r;
    printf("Area = %.2f\n", area);
    return 0;
}""",
      explanation = "Uses #define PI and formula Area = PI * r * r to compute circle area formatted to 2 decimal places.",
      kannadaMeaning = "ತ್ರಿಜ್ಯ (radius) ಬಳಸಿ ವೃತ್ತದ ವಿಸ್ತೀರ್ಣವನ್ನು PI * r * r ಸೂತ್ರದಿಂದ ಲೆಕ್ಕ ಹಾಕುತ್ತದೆ.",
      sampleStdin = "5",
      expectedOutput = "Area = 78.54"
    ),
    CPracticalProgram(
      id = "cp_4",
      number = 4,
      title = "Swap Two Numbers",
      kannadaTitle = "ಎರಡು ಸಂಖ್ಯೆಗಳ ಸ್ಥಾನ ಬದಲಾವಣೆ",
      sourceCode = """#include <stdio.h>

int main() {
    int a, b, temp;
    scanf("%d %d", &a, &b);
    temp = a;
    a = b;
    b = temp;
    printf("After Swap: a = %d, b = %d\n", a, b);
    return 0;
}""",
      explanation = "Uses a temporary variable 'temp' to exchange values of a and b.",
      kannadaMeaning = "ಹೆಚ್ಚುವರಿ 'temp' ವೇರಿಯೇಬಲ್ ಬಳಸಿ ಎರಡು ಸಂಖ್ಯೆಗಳ ಮೌಲ್ಯಗಳನ್ನು ಪರಸ್ಪರ ಬದಲಾಯಿಸುತ್ತದೆ.",
      sampleStdin = "10 25",
      expectedOutput = "After Swap: a = 25, b = 10"
    ),
    CPracticalProgram(
      id = "cp_5",
      number = 5,
      title = "Check Even or Odd",
      kannadaTitle = "ಸಮ ಅಥವಾ ಬೆಸ ಸಂಖ್ಯೆ ಪರೀಕ್ಷೆ",
      sourceCode = """#include <stdio.h>

int main() {
    int n;
    scanf("%d", &n);
    if (n % 2 == 0)
        printf("%d is Even\n", n);
    else
        printf("%d is Odd\n", n);
    return 0;
}""",
      explanation = "Checks remainder when divided by 2 using modulus operator %.",
      kannadaMeaning = "ಸಂಖ್ಯೆಯನ್ನು 2 ರಿಂದ ಭಾಗಿಸಿದಾಗ ಶೇಷ 0 ಬಂದರೆ ಸಮ ಸಂಖ್ಯೆ, ಇಲ್ಲದಿದ್ದರೆ ಬೆಸ ಸಂಖ್ಯೆ.",
      sampleStdin = "17",
      expectedOutput = "17 is Odd"
    ),
    CPracticalProgram(
      id = "cp_6",
      number = 6,
      title = "Find Largest of Three Numbers",
      kannadaTitle = "ಮೂರು ಸಂಖ್ಯೆಗಳಲ್ಲಿ ದೊಡ್ಡದು",
      sourceCode = """#include <stdio.h>

int main() {
    int a, b, c;
    scanf("%d %d %d", &a, &b, &c);
    if (a >= b && a >= c)
        printf("Largest = %d\n", a);
    else if (b >= a && b >= c)
        printf("Largest = %d\n", b);
    else
        printf("Largest = %d\n", c);
    return 0;
}""",
      explanation = "Uses else-if ladder with logical AND (&&) to compare three integers.",
      kannadaMeaning = "ಮೂರು ಸಂಖ್ಯೆಗಳನ್ನು ಹೋಲಿಸಿ ಅತಿ ದೊಡ್ಡ ಸಂಖ್ಯೆಯನ್ನು ಮುದ್ರಿಸುತ್ತದೆ.",
      sampleStdin = "14 42 29",
      expectedOutput = "Largest = 42"
    ),
    CPracticalProgram(
      id = "cp_7",
      number = 7,
      title = "Check Positive or Negative",
      kannadaTitle = "ಧನ ಅಥವಾ ಋಣ ಸಂಖ್ಯೆ ಪರೀಕ್ಷೆ",
      sourceCode = """#include <stdio.h>

int main() {
    int n;
    scanf("%d", &n);
    if (n > 0) printf("Positive\n");
    else if (n < 0) printf("Negative\n");
    else printf("Zero\n");
    return 0;
}""",
      explanation = "Checks whether input is greater than 0, less than 0, or equal to 0.",
      kannadaMeaning = "ಸಂಖ್ಯೆ ಧನಾತ್ಮಕ, ಋಣಾತ್ಮಕ ಅಥವಾ ಶೂನ್ಯವೇ ಎಂದು ಪರಿಶೀಲಿಸುತ್ತದೆ.",
      sampleStdin = "-9",
      expectedOutput = "Negative"
    ),
    CPracticalProgram(
      id = "cp_8",
      number = 8,
      title = "Find Factorial",
      kannadaTitle = "ಫ್ಯಾಕ್ಟೋರಿಯಲ್ ಕಂಡುಹಿಡಿಯುವುದು",
      sourceCode = """#include <stdio.h>

int main() {
    int n;
    long long fact = 1;
    scanf("%d", &n);
    for (int i = 1; i <= n; i++) {
        fact *= i;
    }
    printf("Factorial of %d = %lld\n", n, fact);
    return 0;
}""",
      explanation = "Multiplies integers from 1 up to n inside a for loop using long long to hold large products.",
      kannadaMeaning = "1 ರಿಂದ n ವರೆಗಿನ ಎಲ್ಲಾ ಸಂಖ್ಯೆಗಳನ್ನು ಗುಣಿಸಿ ಫ್ಯಾಕ್ಟೋರಿಯಲ್ ಪಡೆಯುತ್ತದೆ.",
      sampleStdin = "6",
      expectedOutput = "Factorial of 6 = 720"
    ),
    CPracticalProgram(
      id = "cp_9",
      number = 9,
      title = "Multiplication Table",
      kannadaTitle = "ಗುಣಾಕಾರ ಕೋಷ್ಟಕ (ಮಗ್ಗಿ)",
      sourceCode = """#include <stdio.h>

int main() {
    int n;
    scanf("%d", &n);
    for (int i = 1; i <= 10; i++) {
        printf("%d x %d = %d\n", n, i, n * i);
    }
    return 0;
}""",
      explanation = "Loops from 1 to 10 and prints each product line for input n.",
      kannadaMeaning = "ಕೊಟ್ಟ ಸಂಖ್ಯೆಯ 1 ರಿಂದ 10 ರವರೆಗಿನ ಮಗ್ಗಿಯನ್ನು ಮುದ್ರಿಸುತ್ತದೆ.",
      sampleStdin = "5",
      expectedOutput = "5 x 1 = 5\n5 x 2 = 10\n...\n5 x 10 = 50"
    ),
    CPracticalProgram(
      id = "cp_10",
      number = 10,
      title = "Fibonacci Series",
      kannadaTitle = "ಫಿಬೊನಾಚಿ ಸರಣಿ",
      sourceCode = """#include <stdio.h>

int main() {
    int n, t1 = 0, t2 = 1, next;
    scanf("%d", &n);
    for (int i = 1; i <= n; i++) {
        printf("%d ", t1);
        next = t1 + t2;
        t1 = t2;
        t2 = next;
    }
    printf("\n");
    return 0;
}""",
      explanation = "Generates first n Fibonacci terms where each term equals the sum of the previous two.",
      kannadaMeaning = "ಹಿಂದಿನ ಎರಡು ಸಂಖ್ಯೆಗಳ ಮೊತ್ತವೇ ಮುಂದಿನ ಸಂಖ್ಯೆಯಾಗಿರುವ ಫಿಬೊನಾಚಿ ಸರಣಿಯನ್ನು ಮುದ್ರಿಸುತ್ತದೆ.",
      sampleStdin = "7",
      expectedOutput = "0 1 1 2 3 5 8"
    ),
    CPracticalProgram(
      id = "cp_11",
      number = 11,
      title = "Check Prime Number",
      kannadaTitle = "ಅವಿಭಾಜ್ಯ ಸಂಖ್ಯೆ (Prime) ಪರೀಕ್ಷೆ",
      sourceCode = """#include <stdio.h>

int main() {
    int n, isPrime = 1;
    scanf("%d", &n);
    if (n <= 1) isPrime = 0;
    for (int i = 2; i * i <= n; i++) {
        if (n % i == 0) { isPrime = 0; break; }
    }
    printf(isPrime ? "%d is Prime\n" : "%d is Not Prime\n", n);
    return 0;
}""",
      explanation = "Tests divisibility from 2 up to sqrt(n); breaks early if a factor is found.",
      kannadaMeaning = "ಸಂಖ್ಯೆಯು 1 ಮತ್ತು ತನ್ನಿಂದ ಮಾತ್ರ ಭಾಗವಾಗುತ್ತದೆಯೇ (ಅವಿಭಾಜ್ಯ) ಎಂದು ಪರೀಕ್ಷಿಸುತ್ತದೆ.",
      sampleStdin = "29",
      expectedOutput = "29 is Prime"
    ),
    CPracticalProgram(
      id = "cp_12",
      number = 12,
      title = "Reverse a Number",
      kannadaTitle = "ಸಂಖ್ಯೆಯನ್ನು ಉಲ್ಟಾ ಮಾಡುವುದು",
      sourceCode = """#include <stdio.h>

int main() {
    int n, rev = 0;
    scanf("%d", &n);
    while (n != 0) {
        rev = rev * 10 + (n % 10);
        n /= 10;
    }
    printf("Reversed = %d\n", rev);
    return 0;
}""",
      explanation = "Extracts the last digit with % 10, builds the reversed integer, and shrinks n by / 10.",
      kannadaMeaning = "ಒಂದು ಸಂಖ್ಯೆಯ ಅಂಕೆಗಳನ್ನು ಹಿಮ್ಮುಖವಾಗಿ ಜೋಡಿಸಿ ಹೊಸ ಸಂಖ್ಯೆಯನ್ನು ತೋರಿಸುತ್ತದೆ.",
      sampleStdin = "1234",
      expectedOutput = "Reversed = 4321"
    ),
    CPracticalProgram(
      id = "cp_13",
      number = 13,
      title = "Palindrome Number",
      kannadaTitle = "ಪ್ಯಾಲಿಂಡ್ರೋಮ್ ಸಂಖ್ಯೆ ಪರೀಕ್ಷೆ",
      sourceCode = """#include <stdio.h>

int main() {
    int n, orig, rev = 0;
    scanf("%d", &n);
    orig = n;
    while (n > 0) {
        rev = rev * 10 + (n % 10);
        n /= 10;
    }
    if (orig == rev) printf("%d is Palindrome\n", orig);
    else printf("%d is Not Palindrome\n", orig);
    return 0;
}""",
      explanation = "Reverses the number and checks if the reversed value equals the original.",
      kannadaMeaning = "ಮುಂದಿನಿಂದ ಮತ್ತು ಹಿಂದಿನಿಂದ ಓದಿದಾಗ ಒಂದೇ ಆಗಿರುವ ಸಂಖ್ಯೆಯನ್ನು ಪ್ಯಾಲಿಂಡ್ರೋಮ್ ಎನ್ನುತ್ತಾರೆ.",
      sampleStdin = "1221",
      expectedOutput = "1221 is Palindrome"
    ),
    CPracticalProgram(
      id = "cp_14",
      number = 14,
      title = "Armstrong Number",
      kannadaTitle = "ಆರ್ಮ್‌ಸ್ಟ್ರಾಂಗ್ ಸಂಖ್ಯೆ ಪರೀಕ್ಷೆ",
      sourceCode = """#include <stdio.h>

int main() {
    int n, orig, sum = 0, d;
    scanf("%d", &n);
    orig = n;
    while (n > 0) {
        d = n % 10;
        sum += d * d * d;
        n /= 10;
    }
    if (sum == orig) printf("%d is Armstrong\n", orig);
    else printf("%d is Not Armstrong\n", orig);
    return 0;
}""",
      explanation = "Sums the cubes of every digit for a 3-digit number and compares to the original.",
      kannadaMeaning = "ಮೂರು ಅಂಕಿಯ ಸಂಖ್ಯೆಯ ಪ್ರತಿ ಅಂಕೆಯ ಘನಗಳ (cube) ಮೊತ್ತವು ಮೂಲ ಸಂಖ್ಯೆಗೆ ಸಮನಾದರೆ ಅದು ಆರ್ಮ್‌ಸ್ಟ್ರಾಂಗ್ ಸಂಖ್ಯೆ.",
      sampleStdin = "153",
      expectedOutput = "153 is Armstrong"
    ),
    CPracticalProgram(
      id = "cp_15",
      number = 15,
      title = "Sum of Array Elements",
      kannadaTitle = "ಅರೇ ಅಂಶಗಳ ಮೊತ್ತ",
      sourceCode = """#include <stdio.h>

int main() {
    int arr[5] = {10, 20, 30, 40, 50};
    int sum = 0;
    for (int i = 0; i < 5; i++) {
        sum += arr[i];
    }
    printf("Array Sum = %d\n", sum);
    return 0;
}""",
      explanation = "Iterates through every index of the 1D array and accumulates the total in sum.",
      kannadaMeaning = "ಅರೇಯಲ್ಲಿರುವ ಎಲ್ಲಾ ಸಂಖ್ಯೆಗಳನ್ನು ಲೂಪ್ ಮೂಲಕ ಕೂಡಿಸಿ ಒಟ್ಟು ಮೊತ್ತ ತೋರಿಸುತ್ತದೆ.",
      expectedOutput = "Array Sum = 150"
    ),
    CPracticalProgram(
      id = "cp_16",
      number = 16,
      title = "Find Largest Element in Array",
      kannadaTitle = "ಅರೇಯಲ್ಲಿ ಅತಿ ದೊಡ್ಡ ಸಂಖ್ಯೆ",
      sourceCode = """#include <stdio.h>

int main() {
    int arr[] = {23, 89, 14, 67, 52};
    int max = arr[0];
    for (int i = 1; i < 5; i++) {
        if (arr[i] > max) max = arr[i];
    }
    printf("Largest Element = %d\n", max);
    return 0;
}""",
      explanation = "Assumes arr[0] is largest and updates max whenever a larger element is found.",
      kannadaMeaning = "ಅರೇಯಲ್ಲಿರುವ ಎಲ್ಲಾ ಅಂಶಗಳನ್ನು ಹೋಲಿಸಿ ಅತಿ ದೊಡ್ಡ ಮೌಲ್ಯವನ್ನು ಕಂಡುಹಿಡಿಯುತ್ತದೆ.",
      expectedOutput = "Largest Element = 89"
    ),
    CPracticalProgram(
      id = "cp_17",
      number = 17,
      title = "Sort Array Elements",
      kannadaTitle = "ಅರೇ ಅಂಶಗಳನ್ನು ಸಾರ್ಟ್ ಮಾಡುವುದು",
      sourceCode = """#include <stdio.h>

int main() {
    int a[] = {34, 12, 45, 9, 21};
    int n = 5;
    for (int i = 0; i < n - 1; i++) {
        for (int j = 0; j < n - i - 1; j++) {
            if (a[j] > a[j + 1]) {
                int t = a[j]; a[j] = a[j + 1]; a[j + 1] = t;
            }
        }
    }
    printf("Sorted: ");
    for (int i = 0; i < n; i++) printf("%d ", a[i]);
    printf("\n");
    return 0;
}""",
      explanation = "Implements Bubble Sort in ascending order by swapping adjacent elements.",
      kannadaMeaning = "ಅರೇಯಲ್ಲಿರುವ ಸಂಖ್ಯೆಗಳನ್ನು ಏರಿಕೆ ಕ್ರಮದಲ್ಲಿ (Bubble Sort) ಜೋಡಿಸುತ್ತದೆ.",
      expectedOutput = "Sorted: 9 12 21 34 45"
    ),
    CPracticalProgram(
      id = "cp_18",
      number = 18,
      title = "Reverse a String",
      kannadaTitle = "ಸ್ಟ್ರಿಂಗ್ ಅನ್ನು ಉಲ್ಟಾ ಮಾಡುವುದು",
      sourceCode = """#include <stdio.h>
#include <string.h>

int main() {
    char s[100];
    scanf("%s", s);
    int len = strlen(s);
    for (int i = 0; i < len / 2; i++) {
        char ch = s[i];
        s[i] = s[len - 1 - i];
        s[len - 1 - i] = ch;
    }
    printf("Reversed: %s\n", s);
    return 0;
}""",
      explanation = "Swaps characters from both ends moving inward toward the middle.",
      kannadaMeaning = "ಸ್ಟ್ರಿಂಗ್‌ನ ಮೊದಲ ಮತ್ತು ಕೊನೆಯ ಅಕ್ಷರಗಳನ್ನು ಪರಸ್ಪರ ಬದಲಾಯಿಸಿ ಉಲ್ಟಾ ಮಾಡುತ್ತದೆ.",
      sampleStdin = "Pbrain",
      expectedOutput = "Reversed: niarbP"
    ),
    CPracticalProgram(
      id = "cp_19",
      number = 19,
      title = "Matrix Addition",
      kannadaTitle = "ಮ್ಯಾಟ್ರಿಕ್ಸ್ ಸಂಕಲನ (2D ಅರೇ)",
      sourceCode = """#include <stdio.h>

int main() {
    int a[2][2] = {{1, 2}, {3, 4}};
    int b[2][2] = {{5, 6}, {7, 8}};
    int c[2][2];
    for (int i = 0; i < 2; i++) {
        for (int j = 0; j < 2; j++) {
            c[i][j] = a[i][j] + b[i][j];
            printf("%d ", c[i][j]);
        }
        printf("\n");
    }
    return 0;
}""",
      explanation = "Uses nested loops to add corresponding elements of two 2x2 matrices.",
      kannadaMeaning = "ಎರಡು 2x2 ಮ್ಯಾಟ್ರಿಕ್ಸ್‌ಗಳ ಅನುಗುಣವಾದ ಅಂಶಗಳನ್ನು ಕೂಡಿಸಿ ಫಲಿತಾಂಶ ತೋರಿಸುತ್ತದೆ.",
      expectedOutput = "6 8\n10 12"
    ),
    CPracticalProgram(
      id = "cp_20",
      number = 20,
      title = "Simple Calculator",
      kannadaTitle = "ಸರಳ ಕ್ಯಾಲ್ಕುಲೇಟರ್",
      sourceCode = """#include <stdio.h>

int main() {
    char op;
    double a, b;
    scanf(" %c %lf %lf", &op, &a, &b);
    switch (op) {
        case '+': printf("%.2lf\n", a + b); break;
        case '-': printf("%.2lf\n", a - b); break;
        case '*': printf("%.2lf\n", a * b); break;
        case '/':
            if (b != 0) printf("%.2lf\n", a / b);
            else printf("Cannot divide by zero\n");
            break;
        default: printf("Invalid operator\n");
    }
    return 0;
}""",
      explanation = "Reads an operator (+, -, *, /) and two numbers, then performs the operation using switch-case.",
      kannadaMeaning = "switch-case ಬಳಸಿ +, -, *, / ಲೆಕ್ಕಾಚಾರ ಮಾಡುವ ಸರಳ ಕ್ಯಾಲ್ಕುಲೇಟರ್ ಪ್ರೋಗ್ರಾಂ.",
      sampleStdin = "* 12 4",
      expectedOutput = "48.00"
    )
  )
}
