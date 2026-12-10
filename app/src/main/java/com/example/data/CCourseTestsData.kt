package com.example.data

import com.example.model.CExerciseLevel
import com.example.model.CExerciseQuestion
import com.example.model.CQuestionType

object CCourseTestsData {

  val questions: List<CExerciseQuestion> = listOf(
    // ======================== BEGINNER ========================
    CExerciseQuestion(
      id = "cq_beg_1",
      moduleTag = "Module 1 • Intro",
      level = CExerciseLevel.BEGINNER,
      type = CQuestionType.MCQ,
      prompt = "Who developed the C programming language in 1972 at Bell Labs?",
      kannadaHint = "1972 ರಲ್ಲಿ ಬೆಲ್ ಲ್ಯಾಬ್ಸ್‌ನಲ್ಲಿ ಸಿ ಭಾಷೆಯನ್ನು ಕಂಡುಹಿಡಿದವರು ಯಾರು?",
      options = listOf("James Gosling", "Dennis Ritchie", "Bjarne Stroustrup", "Guido van Rossum"),
      correctOptionIndex = 1,
      explanation = "Dennis Ritchie developed C at AT&T Bell Laboratories in 1972 to build the UNIX operating system."
    ),
    CExerciseQuestion(
      id = "cq_beg_2",
      moduleTag = "Module 2 • Basics",
      level = CExerciseLevel.BEGINNER,
      type = CQuestionType.FILL_BLANK,
      prompt = "Which standard header file must be included to use printf() and scanf()?\n#include <______>",
      kannadaHint = "printf() ಮತ್ತು scanf() ಬಳಸಲು ಯಾವ ಹೆಡರ್ ಫೈಲ್ ಬೇಕು?",
      fillBlankAnswer = "stdio.h",
      explanation = "stdio.h stands for Standard Input Output header and declares printf(), scanf(), fopen(), etc."
    ),
    CExerciseQuestion(
      id = "cq_beg_3",
      moduleTag = "Module 3 • Operators",
      level = CExerciseLevel.BEGINNER,
      type = CQuestionType.FIND_OUTPUT,
      prompt = "What is the output of this C snippet?",
      kannadaHint = "ಇಲ್ಲಿ ಪೂರ್ಣಾಂಕ ಭಾಗಾಕಾರ (integer division) ಮತ್ತು % (remainder) ಗಮನಿಸಿ.",
      codeSnippet = """int a = 17, b = 5;
printf("%d %d", a / b, a % b);""",
      options = listOf("3.4 2", "3 2", "3 5", "2 3"),
      correctOptionIndex = 1,
      explanation = "Integer division 17 / 5 discards the decimal part giving 3, and modulus 17 % 5 returns the remainder 2."
    ),
    CExerciseQuestion(
      id = "cq_beg_4",
      moduleTag = "Module 4 • Decisions",
      level = CExerciseLevel.BEGINNER,
      type = CQuestionType.DEBUGGING,
      prompt = "Find the bug in this if-statement intended to check if x equals 10:",
      kannadaHint = "ಸಮಾನತೆಯನ್ನು ಪರೀಕ್ಷಿಸಲು = ಬದಲು ಯಾವ ಚಿಹ್ನೆ ಬಳಸಬೇಕು?",
      codeSnippet = """int x = 5;
if (x = 10) {
    printf("Ten");
}""",
      options = listOf(
        "Missing semicolon after if",
        "Uses assignment '=' instead of equality '=='",
        "printf needs %d",
        "int cannot hold 10"
      ),
      correctOptionIndex = 1,
      explanation = "`x = 10` assigns 10 to x (which is non-zero / true) instead of comparing `x == 10`."
    ),
    CExerciseQuestion(
      id = "cq_beg_5",
      moduleTag = "Module 2 • Basics",
      level = CExerciseLevel.BEGINNER,
      type = CQuestionType.CODING_CHALLENGE,
      prompt = "Write a C program that reads two integers and prints their product (a * b).",
      kannadaHint = "scanf ಮೂಲಕ ಎರಡು ಸಂಖ್ಯೆಗಳನ್ನು ಓದಿ ಅವುಗಳ ಗುಣಲಬ್ಧ (a * b) ಮುದ್ರಿಸಿ.",
      starterCode = """#include <stdio.h>

int main() {
    int a = 6, b = 7;
    // Print Product = 42
    printf("Product = %d\n", a * b);
    return 0;
}""",
      expectedSampleOutput = "Product = 42",
      explanation = "Multiplying a and b with `*` and printing with `%d` outputs Product = 42."
    ),

    // ======================== INTERMEDIATE ========================
    CExerciseQuestion(
      id = "cq_int_1",
      moduleTag = "Module 5 • Loops",
      level = CExerciseLevel.INTERMEDIATE,
      type = CQuestionType.FIND_OUTPUT,
      prompt = "How many times does the printf inside this do-while loop execute?",
      kannadaHint = "do-while ಲೂಪ್ ಮೊದಲು ಕೋಡ್ ರನ್ ಮಾಡಿ ನಂತರ ಕಂಡಿಷನ್ ಚೆಕ್ ಮಾಡುತ್ತದೆ.",
      codeSnippet = """int i = 10;
do {
    printf("%d ", i);
    i++;
} while (i < 5);""",
      options = listOf("0 times", "1 time (prints 10)", "5 times", "Infinite loop"),
      correctOptionIndex = 1,
      explanation = "do-while checks the condition after the first iteration, so it executes at least once and prints 10."
    ),
    CExerciseQuestion(
      id = "cq_int_2",
      moduleTag = "Module 6 • Arrays",
      level = CExerciseLevel.INTERMEDIATE,
      type = CQuestionType.MCQ,
      prompt = "What is the valid index range of an array declared as `int arr[8];` in C?",
      kannadaHint = "ಸಿ ಭಾಷೆಯಲ್ಲಿ ಅರೇ ಇಂಡೆಕ್ಸ್ ಯಾವ ಸಂಖ್ಯೆಯಿಂದ ಶುರುವಾಗುತ್ತದೆ?",
      options = listOf("1 to 8", "0 to 8", "0 to 7", "-1 to 7"),
      correctOptionIndex = 2,
      explanation = "C arrays are 0-indexed, so an array of size N has valid indices from 0 to N - 1 (0 to 7)."
    ),
    CExerciseQuestion(
      id = "cq_int_3",
      moduleTag = "Module 7 • Strings",
      level = CExerciseLevel.INTERMEDIATE,
      type = CQuestionType.FILL_BLANK,
      prompt = "Which character automatically marks the end of every C string?\nAnswer with escape sequence (e.g. \\n):",
      kannadaHint = "ಸ್ಟ್ರಿಂಗ್ ಅಂತ್ಯವನ್ನು ಸೂಚಿಸುವ ನಲ್ ಕ್ಯಾರೆಕ್ಟರ್ ಯಾವುದು?",
      fillBlankAnswer = "\\0",
      explanation = "Every C string is a char array terminated by the null character `'\\0'`."
    ),
    CExerciseQuestion(
      id = "cq_int_4",
      moduleTag = "Module 8 • Functions",
      level = CExerciseLevel.INTERMEDIATE,
      type = CQuestionType.DEBUGGING,
      prompt = "Why will this recursive factorial function crash (stack overflow) for fact(4)?",
      kannadaHint = "ರಿಕರ್ಷನ್ ನಿಲ್ಲಲು base condition ಸರಿಯಾಗಿದೆಯೇ ನೋಡಿ.",
      codeSnippet = """int fact(int n) {
    return n * fact(n - 1);
}""",
      options = listOf(
        "Missing return type",
        "Missing base case such as if (n <= 1) return 1;",
        "Cannot multiply int",
        "n - 1 should be n + 1"
      ),
      correctOptionIndex = 1,
      explanation = "Without a base case (`if (n <= 1) return 1;`), recursion continues forever until stack memory overflows."
    ),
    CExerciseQuestion(
      id = "cq_int_5",
      moduleTag = "Module 6 • Arrays",
      level = CExerciseLevel.INTERMEDIATE,
      type = CQuestionType.CODING_CHALLENGE,
      prompt = "Write a C program to find and print the sum of even numbers from 1 to 10.",
      kannadaHint = "1 ರಿಂದ 10 ರವರೆಗಿನ ಸಮ ಸಂಖ್ಯೆಗಳ (even numbers) ಮೊತ್ತವನ್ನು ಕಂಡುಹಿಡಿಯಿರಿ.",
      starterCode = """#include <stdio.h>

int main() {
    int sum = 0;
    for (int i = 1; i <= 10; i++) {
        if (i % 2 == 0) {
            sum += i;
        }
    }
    printf("Even Sum = %d\n", sum);
    return 0;
}""",
      expectedSampleOutput = "Even Sum = 30",
      explanation = "Even numbers 2 + 4 + 6 + 8 + 10 equal 30."
    ),

    // ======================== ADVANCED ========================
    CExerciseQuestion(
      id = "cq_adv_1",
      moduleTag = "Module 9 • Pointers",
      level = CExerciseLevel.ADVANCED,
      type = CQuestionType.FIND_OUTPUT,
      prompt = "What does this pointer code print?",
      kannadaHint = "*p ಎಂದರೆ p ತೋರಿಸುವ ವಿಳಾಸದಲ್ಲಿರುವ ಮೌಲ್ಯ (value).",
      codeSnippet = """int x = 10;
int *p = &x;
*p = *p + 15;
printf("%d", x);""",
      options = listOf("10", "15", "25", "Memory address"),
      correctOptionIndex = 2,
      explanation = "`p` points to `x`. Modifying `*p` directly modifies `x`, so `x` becomes 10 + 15 = 25."
    ),
    CExerciseQuestion(
      id = "cq_adv_2",
      moduleTag = "Module 10 • Structures",
      level = CExerciseLevel.ADVANCED,
      type = CQuestionType.MCQ,
      prompt = "How does a Union differ from a Structure in C memory allocation?",
      kannadaHint = "Structure ಮತ್ತು Union ಮೆಮೊರಿ ಹಂಚಿಕೆಯಲ್ಲಿನ ಮುಖ್ಯ ವ್ಯತ್ಯಾಸವೇನು?",
      options = listOf(
        "Union allocates separate memory for all members",
        "Union shares one memory block of size equal to its largest member",
        "Structure cannot store int values",
        "Union is always larger than Structure"
      ),
      correctOptionIndex = 1,
      explanation = "In a struct, every member gets its own memory. In a union, all members share the same memory location."
    ),
    CExerciseQuestion(
      id = "cq_adv_3",
      moduleTag = "Module 12 • Dynamic Memory",
      level = CExerciseLevel.ADVANCED,
      type = CQuestionType.FILL_BLANK,
      prompt = "Which function releases dynamically allocated heap memory to prevent memory leaks?\n______(ptr);",
      kannadaHint = "malloc/calloc ನಿಂದ ಪಡೆದ ಮೆಮೊರಿಯನ್ನು ಬಿಡುಗಡೆ ಮಾಡುವ ಫಂಕ್ಷನ್ ಯಾವುದು?",
      fillBlankAnswer = "free",
      explanation = "`free(ptr);` deallocates heap memory previously reserved by malloc(), calloc(), or realloc()."
    ),
    CExerciseQuestion(
      id = "cq_adv_4",
      moduleTag = "Module 11 • File Handling",
      level = CExerciseLevel.ADVANCED,
      type = CQuestionType.DEBUGGING,
      prompt = "What critical check is missing before using `fprintf` on the opened file pointer?",
      kannadaHint = "ಫೈಲ್ ಓಪನ್ ಆಗದಿದ್ದರೆ fopen() ಏನನ್ನು ಹಿಂದಿರುಗಿಸುತ್ತದೆ?",
      codeSnippet = """FILE *fp = fopen("data.txt", "r");
fprintf(fp, "Hello");
fclose(fp);""",
      options = listOf(
        "Checking if (fp == NULL) AND opening with write mode \"w\"",
        "Using printf instead of fprintf",
        "Passing int instead of FILE*",
        "Calling free(fp) first"
      ),
      correctOptionIndex = 0,
      explanation = "Always check `if (fp == NULL)` after `fopen()`, and use mode `\"w\"` or `\"a\"` to write to a file."
    ),
    CExerciseQuestion(
      id = "cq_adv_5",
      moduleTag = "Module 12 • Dynamic Memory",
      level = CExerciseLevel.ADVANCED,
      type = CQuestionType.CODING_CHALLENGE,
      prompt = "Allocate an array of 4 integers dynamically with calloc(), store 10, 20, 30, 40, print their sum, and free memory.",
      kannadaHint = "<stdlib.h> ಬಳಸಿ calloc() ಮೂಲಕ ಮೆಮೊರಿ ಪಡೆದು ಮೊತ್ತ ಪ್ರಿಂಟ್ ಮಾಡಿ ಮತ್ತು free() ಮಾಡಿ.",
      starterCode = """#include <stdio.h>
#include <stdlib.h>

int main() {
    int *arr = (int *)calloc(4, sizeof(int));
    if (arr == NULL) return 1;
    int sum = 0;
    for (int i = 0; i < 4; i++) {
        arr[i] = (i + 1) * 10;
        sum += arr[i];
    }
    printf("Dynamic Sum = %d\n", sum);
    free(arr);
    return 0;
}""",
      expectedSampleOutput = "Dynamic Sum = 100",
      explanation = "calloc reserves zero-initialized heap memory for 4 ints; 10+20+30+40 = 100, followed by free(arr)."
    ),

    // ======================== FINAL C PROGRAMMING TEST (10 Qs) ========================
    CExerciseQuestion(
      id = "cq_fin_1",
      moduleTag = "Final Test • Q1",
      level = CExerciseLevel.FINAL_TEST,
      type = CQuestionType.MCQ,
      prompt = "Which format specifier is used in printf() to display a double value?",
      kannadaHint = "double ಮೌಲ್ಯವನ್ನು ಪ್ರಿಂಟ್ ಮಾಡಲು ಯಾವ ಸ್ಪೆಸಿಫೈಯರ್ ಬಳಸುತ್ತಾರೆ?",
      options = listOf("%d", "%c", "%lf", "%s"),
      correctOptionIndex = 2,
      explanation = "`%lf` reads/prints `double` precision floating-point numbers (`%f` also works in printf)."
    ),
    CExerciseQuestion(
      id = "cq_fin_2",
      moduleTag = "Final Test • Q2",
      level = CExerciseLevel.FINAL_TEST,
      type = CQuestionType.FIND_OUTPUT,
      prompt = "Predict the output of this post-increment expression:",
      kannadaHint = "a++ ಮೊದಲು ಹಳೆಯ ಮೌಲ್ಯವನ್ನು ಬಳಸುತ್ತದೆ, ನಂತರ 1 ಹೆಚ್ಚಿಸುತ್ತದೆ.",
      codeSnippet = """int a = 5;
printf("%d ", a++);
printf("%d", a);""",
      options = listOf("6 6", "5 6", "5 5", "6 5"),
      correctOptionIndex = 1,
      explanation = "Post-increment `a++` prints 5 first, then increments `a` to 6 for the second `printf`."
    ),
    CExerciseQuestion(
      id = "cq_fin_3",
      moduleTag = "Final Test • Q3",
      level = CExerciseLevel.FINAL_TEST,
      type = CQuestionType.MCQ,
      prompt = "Which statement immediately skips the rest of the current loop iteration and jumps to the next iteration?",
      kannadaHint = "ಲೂಪ್‌ನ ಪ್ರಸ್ತುತ ಸುತ್ತನ್ನು ಮಾತ್ರ ಸ್ಕಿಪ್ ಮಾಡುವ ಕೀವರ್ಡ್ ಯಾವುದು?",
      options = listOf("break", "continue", "return", "goto"),
      correctOptionIndex = 1,
      explanation = "`continue` skips remaining statements in the current iteration, whereas `break` exits the loop completely."
    ),
    CExerciseQuestion(
      id = "cq_fin_4",
      moduleTag = "Final Test • Q4",
      level = CExerciseLevel.FINAL_TEST,
      type = CQuestionType.FILL_BLANK,
      prompt = "Which string function from <string.h> returns 0 when two strings are identical?\n______(s1, s2)",
      kannadaHint = "ಎರಡು ಸ್ಟ್ರಿಂಗ್‌ಗಳನ್ನು ಹೋಲಿಸುವ (compare) ಫಂಕ್ಷನ್ ಯಾವುದು?",
      fillBlankAnswer = "strcmp",
      explanation = "`strcmp(s1, s2)` compares two strings lexicographically and returns 0 when equal."
    ),
    CExerciseQuestion(
      id = "cq_fin_5",
      moduleTag = "Final Test • Q5",
      level = CExerciseLevel.FINAL_TEST,
      type = CQuestionType.FIND_OUTPUT,
      prompt = "What is the output when `x = 2` enters this switch without breaks?",
      kannadaHint = "break ಇಲ್ಲದಿದ್ದರೆ switch ಕೆಳಗಿನ ಕೇಸ್‌ಗಳಿಗೂ ಮುಂದುವರಿಯುತ್ತದೆ (fall-through).",
      codeSnippet = """int x = 2;
switch (x) {
    case 1: printf("A");
    case 2: printf("B");
    case 3: printf("C"); break;
    default: printf("D");
}""",
      options = listOf("B", "BC", "BCD", "ABCD"),
      correctOptionIndex = 1,
      explanation = "Case 2 matches and prints B; because there is no break, execution falls through to Case 3, prints C, then hits break."
    ),
    CExerciseQuestion(
      id = "cq_fin_6",
      moduleTag = "Final Test • Q6",
      level = CExerciseLevel.FINAL_TEST,
      type = CQuestionType.MCQ,
      prompt = "What does the `&` operator yield when placed before a variable name (e.g., `&num`)?",
      kannadaHint = "ವೇರಿಯೇಬಲ್ ಮುಂದೆ & ಹಾಕಿದರೆ ಅದು ಏನನ್ನು ನೀಡುತ್ತದೆ?",
      options = listOf("Value of num", "Memory address of num", "Bitwise NOT of num", "Square of num"),
      correctOptionIndex = 1,
      explanation = "The address-of operator `&` returns the memory address where the variable is stored."
    ),
    CExerciseQuestion(
      id = "cq_fin_7",
      moduleTag = "Final Test • Q7",
      level = CExerciseLevel.FINAL_TEST,
      type = CQuestionType.DEBUGGING,
      prompt = "Identify the error in this macro definition intended to square `(a + 1)`:",
      kannadaHint = "ಮ್ಯಾಕ್ರೋದಲ್ಲಿ ಆರ್ಗ್ಯುಮೆಂಟ್ ಸುತ್ತ ಆವರಣ () ಇಲ್ಲದಿದ್ದರೆ ಏನಾಗುತ್ತದೆ?",
      codeSnippet = """#define SQ(x) x * x
int res = SQ(3 + 1); // Expected 16, gives 7!""",
      options = listOf(
        "Macros cannot accept numbers",
        "Missing parentheses: should be #define SQ(x) ((x) * (x))",
        "Needs semicolon at end of #define",
        "Should use int instead of #define"
      ),
      correctOptionIndex = 1,
      explanation = "Without parentheses, `SQ(3 + 1)` expands to `3 + 1 * 3 + 1 = 7`. Wrapping in `((x) * (x))` yields `16`."
    ),
    CExerciseQuestion(
      id = "cq_fin_8",
      moduleTag = "Final Test • Q8",
      level = CExerciseLevel.FINAL_TEST,
      type = CQuestionType.MCQ,
      prompt = "Which operator accesses members of a structure through a structure pointer?",
      kannadaHint = "ಸ್ಟ್ರಕ್ಚರ್ ಪಾಯಿಂಟರ್ ಮೂಲಕ ಸದಸ್ಯರನ್ನು ಪಡೆಯಲು ಯಾವ ಚಿಹ್ನೆ ಬಳಸುತ್ತಾರೆ?",
      options = listOf(". (dot)", "-> (arrow)", ":: (scope)", "& (ampersand)"),
      correctOptionIndex = 1,
      explanation = "Use `.` with a normal struct variable and `->` with a pointer to a struct (`ptr->member`)."
    ),
    CExerciseQuestion(
      id = "cq_fin_9",
      moduleTag = "Final Test • Q9",
      level = CExerciseLevel.FINAL_TEST,
      type = CQuestionType.FILL_BLANK,
      prompt = "Which preprocessor directive defines a symbolic constant or macro?\n#______ MAX 100",
      kannadaHint = "ಕಾನ್ಸ್ಟಂಟ್ ವ್ಯಾಖ್ಯಾನಿಸಲು ಬಳಸುವ ಪ್ರಿಪ್ರೊಸೆಸರ್ ಡೈರೆಕ್ಟಿವ್ ಯಾವುದು?",
      fillBlankAnswer = "define",
      explanation = "`#define MAX 100` tells the preprocessor to substitute MAX with 100 before compilation."
    ),
    CExerciseQuestion(
      id = "cq_fin_10",
      moduleTag = "Final Test • Q10",
      level = CExerciseLevel.FINAL_TEST,
      type = CQuestionType.MCQ,
      prompt = "In `malloc(5 * sizeof(int))`, what value does malloc return if the system is out of memory?",
      kannadaHint = "ಮೆಮೊರಿ ಲಭ್ಯವಿಲ್ಲದಿದ್ದರೆ malloc() ಏನನ್ನು ಹಿಂದಿರುಗಿಸುತ್ತದೆ?",
      options = listOf("0", "-1", "NULL", "Garbage pointer"),
      correctOptionIndex = 2,
      explanation = "When heap allocation fails, `malloc()` returns `NULL` so your code can safely handle out-of-memory conditions."
    )
  )
}
