package com.example.data

import com.example.model.CLessonTopic
import com.example.model.CModule

object CCourseModulesPart2 {

  val modules: List<CModule> = listOf(
    // Module 8: Functions
    CModule(
      id = "m8",
      number = 8,
      title = "Functions",
      kannadaTitle = "ಫಂಕ್ಷನ್‌ಗಳು (ಕಾರ್ಯಗಳು)",
      summary = "Declaration, definition, calling, types, call by value, and recursion.",
      topics = listOf(
        CLessonTopic(
          id = "m8_t1",
          title = "Declaration, Definition, Calling & Types",
          englishExplanation = "Functions break large programs into reusable blocks. A declaration (prototype) tells the compiler the return type and parameters; the definition holds the body; calling executes it. Types: Library (`printf`) vs User-defined (with/without args and return).",
          kannadaMeaning = "ದೊಡ್ಡ ಪ್ರೋಗ್ರಾಂ ಅನ್ನು ಚಿಕ್ಕ ಮರುಬಳಕೆ ಮಾಡಬಹುದಾದ ಭಾಗಗಳಾಗಿ ವಿಂಗಡಿಸಲು ಫಂಕ್ಷನ್‌ಗಳನ್ನು ಬಳಸುತ್ತಾರೆ."
        ),
        CLessonTopic(
          id = "m8_t2",
          title = "Call by Value",
          englishExplanation = "In Call by Value, a copy of each argument is passed to the function. Modifying the parameter inside the function does NOT change the original variable.",
          kannadaMeaning = "ಕಾಲ್ ಬೈ ವ್ಯಾಲ್ಯೂ ನಲ್ಲಿ ವೇರಿಯೇಬಲ್‌ನ ಪ್ರತಿಯನ್ನು (copy) ಮಾತ್ರ ಕಳುಹಿಸಲಾಗುತ್ತದೆ, ಆದ್ದರಿಂದ ಮೂಲ ಮೌಲ್ಯ ಬದಲಾಗುವುದಿಲ್ಲ.",
          codeExample = """#include <stdio.h>
int add(int x, int y) { return x + y; }
int main() {
    printf("Sum: %d\n", add(15, 25));
    return 0;
}""",
          expectedOutput = "Sum: 40"
        ),
        CLessonTopic(
          id = "m8_t3",
          title = "Recursion & Recursive Programs",
          englishExplanation = "Recursion occurs when a function calls itself until reaching a base condition (e.g., factorial `n * fact(n-1)` or Fibonacci).",
          kannadaMeaning = "ಒಂದು ಫಂಕ್ಷನ್ ತನ್ನನ್ನು ತಾನೇ ಮತ್ತೆ ಕರೆದುಕೊಳ್ಳುವ ಪ್ರಕ್ರಿಯೆಗೆ ರಿಕರ್ಷನ್ (Recursion) ಎನ್ನುತ್ತಾರೆ.",
          codeExample = """#include <stdio.h>
int fact(int n) {
    if (n <= 1) return 1;
    return n * fact(n - 1);
}
int main() {
    printf("5! = %d\n", fact(5));
    return 0;
}""",
          expectedOutput = "5! = 120"
        )
      )
    ),

    // Module 9: Pointers
    CModule(
      id = "m9",
      number = 9,
      title = "Pointers",
      kannadaTitle = "ಪಾಯಿಂಟರ್‌ಗಳು (ಮೆಮೊರಿ ವಿಳಾಸ)",
      summary = "Pointer declaration, initialization, arithmetic, arrays, functions (call by reference), and double pointers.",
      topics = listOf(
        CLessonTopic(
          id = "m9_t1",
          title = "Declaration, Initialization & Arithmetic",
          englishExplanation = "A pointer stores the memory address of another variable (`int *p = &x;`). `*p` accesses the stored value (dereferencing). Incrementing `p++` advances by `sizeof(type)` bytes.",
          kannadaMeaning = "ಪಾಯಿಂಟರ್ ಎಂದರೆ ಇನ್ನೊಂದು ವೇರಿಯೇಬಲ್‌ನ ಮೆಮೊರಿ ವಿಳಾಸವನ್ನು (address) ಸಂಗ್ರಹಿಸುವ ವಿಶೇಷ ವೇರಿಯೇಬಲ್."
        ),
        CLessonTopic(
          id = "m9_t2",
          title = "Pointers with Arrays, Functions & Pointer-to-Pointer",
          englishExplanation = "An array name acts like a pointer to its first element (`*(arr + i)`). Passing pointers to functions achieves Call by Reference so functions can swap or mutate caller variables. `int **pp = &p` points to another pointer.",
          kannadaMeaning = "ಪಾಯಿಂಟರ್ ಮೂಲಕ ಫಂಕ್ಷನ್ ಒಳಗಿನಿಂದ ಮೂಲ ವೇರಿಯೇಬಲ್ ಮೌಲ್ಯವನ್ನು ಬದಲಾಯಿಸಬಹುದು (Call by Reference).",
          codeExample = """#include <stdio.h>
void swap(int *a, int *b) {
    int temp = *a; *a = *b; *b = temp;
}
int main() {
    int x = 10, y = 20;
    int *p = &x, **pp = &p;
    swap(&x, &y);
    printf("After swap x=%d, y=%d, **pp=%d\n", x, y, **pp);
    return 0;
}""",
          expectedOutput = "After swap x=20, y=10, **pp=20"
        )
      )
    ),

    // Module 10: Structures and Unions
    CModule(
      id = "m10",
      number = 10,
      title = "Structures and Unions",
      kannadaTitle = "ಸ್ಟ್ರಕ್ಚರ್ ಮತ್ತು ಯೂನಿಯನ್",
      summary = "struct declaration, initialization, arrays of structs, nested structs, unions, and key differences.",
      topics = listOf(
        CLessonTopic(
          id = "m10_t1",
          title = "Structures, Arrays & Nested Structures",
          englishExplanation = "`struct` groups different data types under one name (e.g., Student roll, name, marks). You can create arrays of structs (`struct Student s[50]`) or nest one struct inside another.",
          kannadaMeaning = "ಬೇರೆ ಬೇರೆ ಡೇಟಾ ಟೈಪ್‌ಗಳನ್ನು (ಹೆಸರು, ರೋಲ್ ನಂಬರ್, ಅಂಕ) ಒಂದೇ ಗುಂಪಿನಲ್ಲಿ ಇಡಲು ಸ್ಟ್ರಕ್ಚರ್ ಬಳಸುತ್ತಾರೆ.",
          codeExample = """#include <stdio.h>
struct Student {
    int id;
    float marks;
};
int main() {
    struct Student s1 = {101, 91.5f};
    printf("ID: %d, Marks: %.1f\n", s1.id, s1.marks);
    return 0;
}""",
          expectedOutput = "ID: 101, Marks: 91.5"
        ),
        CLessonTopic(
          id = "m10_t2",
          title = "Unions & Structure vs Union",
          englishExplanation = "In a `struct`, every member gets its own memory (size = sum of members). In a `union`, all members SHARE the same memory space (size = largest member), so only one member holds a valid value at a time.",
          kannadaMeaning = "ಸ್ಟ್ರಕ್ಚರ್‌ನಲ್ಲಿ ಪ್ರತಿ ಸದಸ್ಯರಿಗೂ ಪ್ರತ್ಯೇಕ ಮೆಮೊರಿ ಸಿಗುತ್ತದೆ; ಆದರೆ ಯೂನಿಯನ್‌ನಲ್ಲಿ ಎಲ್ಲ ಸದಸ್ಯರು ಒಂದೇ ಮೆಮೊರಿಯನ್ನು ಹಂಚಿಕೊಳ್ಳುತ್ತಾರೆ."
        )
      )
    ),

    // Module 11: File Handling
    CModule(
      id = "m11",
      number = 11,
      title = "File Handling",
      kannadaTitle = "ಫೈಲ್ ಹ್ಯಾಂಡ್ಲಿಂಗ್ (ಕಡತ ನಿರ್ವಹಣೆ)",
      summary = "Working with files using FILE*, fopen(), fclose(), fprintf(), and fscanf().",
      topics = listOf(
        CLessonTopic(
          id = "m11_t1",
          title = "fopen(), fclose(), fprintf() & fscanf()",
          englishExplanation = "File handling persists data on disk. Use `FILE *fp = fopen(\"data.txt\", \"w\")` (`\"r\"` read, `\"w\"` write, `\"a\"` append). Write with `fprintf()`, read with `fscanf()`, and always close using `fclose(fp)`.",
          kannadaMeaning = "ಡೇಟಾವನ್ನು ಶಾಶ್ವತವಾಗಿ ಫೈಲ್‌ನಲ್ಲಿ ಉಳಿಸಲು ಮತ್ತು ಓದಲು fopen(), fprintf(), fscanf() ಮತ್ತು fclose() ಬಳಸುತ್ತಾರೆ.",
          codeExample = """#include <stdio.h>
int main() {
    FILE *fp = fopen("note.txt", "w");
    if (fp != NULL) {
        fprintf(fp, "Pbrain C Course\n");
        fclose(fp);
    }
    char word[30];
    fp = fopen("note.txt", "r");
    if (fp != NULL && fscanf(fp, "%s", word) == 1) {
        printf("Read from file: %s\n", word);
        fclose(fp);
    }
    return 0;
}""",
          expectedOutput = "Read from file: Pbrain"
        )
      )
    ),

    // Module 12: Dynamic Memory Allocation
    CModule(
      id = "m12",
      number = 12,
      title = "Dynamic Memory Allocation",
      kannadaTitle = "ಡೈನಾಮಿಕ್ ಮೆಮೊರಿ ಹಂಚಿಕೆ",
      summary = "Heap allocation at runtime with malloc(), calloc(), realloc(), and free().",
      topics = listOf(
        CLessonTopic(
          id = "m12_t1",
          title = "malloc(), calloc(), realloc() & free()",
          englishExplanation = "Declared in `<stdlib.h>`: `malloc(bytes)` allocates uninitialized heap memory; `calloc(n, size)` allocates & zero-initializes; `realloc(ptr, newSize)` resizes an existing block; `free(ptr)` releases heap memory to prevent leaks.",
          kannadaMeaning = "ಪ್ರೋಗ್ರಾಂ ರನ್ ಆಗುವಾಗ ಬೇಕಾದಷ್ಟು ಮೆಮೊರಿ ಪಡೆಯಲು malloc, calloc ಬಳಸುತ್ತಾರೆ ಮತ್ತು ಕೆಲಸ ಮುಗಿದ ನಂತರ free() ಮೂಲಕ ಬಿಡುಗಡೆ ಮಾಡುತ್ತಾರೆ.",
          codeExample = """#include <stdio.h>
#include <stdlib.h>

int main() {
    int *arr = (int*) calloc(3, sizeof(int));
    arr[0] = 10; arr[1] = 20; arr[2] = 30;
    arr = (int*) realloc(arr, 4 * sizeof(int));
    arr[3] = 40;
    printf("Sum = %d\n", arr[0] + arr[1] + arr[2] + arr[3]);
    free(arr);
    return 0;
}""",
          expectedOutput = "Sum = 100"
        )
      )
    ),

    // Module 13: Preprocessor Directives
    CModule(
      id = "m13",
      number = 13,
      title = "Preprocessor Directives",
      kannadaTitle = "ಪ್ರಿಪ್ರೊಸೆಸರ್ ಡೈರೆಕ್ಟಿವ್‌ಗಳು",
      summary = "#include, #define, macros, header files, and conditional compilation (#ifdef / #endif).",
      topics = listOf(
        CLessonTopic(
          id = "m13_t1",
          title = "#include, Header Files, #define, Macros & Conditional Compilation",
          englishExplanation = "Lines starting with `#` run BEFORE compilation. `#include <stdio.h>` imports header declarations. `#define PI 3.14` defines constants and `#define SQ(x) ((x)*(x))` defines inline macros. `#ifdef` / `#endif` compile blocks conditionally.",
          kannadaMeaning = "`#` ನಿಂದ ಶುರುವಾಗುವ ಸಾಲುಗಳು ಕಂಪೈಲೇಷನ್‌ಗಿಂತ ಮೊದಲೇ ರನ್ ಆಗುತ್ತವೆ. `#include` ಹೆಡರ್ ಫೈಲ್ ಸೇರಿಸುತ್ತದೆ ಮತ್ತು `#define` ಸ್ಥಿರ ಮೌಲ್ಯ ಅಥವಾ ಮ್ಯಾಕ್ರೋ ರಚಿಸುತ್ತದೆ.",
          codeExample = """#include <stdio.h>
#define PI 3.14159
#define SQUARE(x) ((x) * (x))
#define DEBUG 1

int main() {
    #ifdef DEBUG
    printf("Area = %.2f\n", PI * SQUARE(5));
    #endif
    return 0;
}""",
          expectedOutput = "Area = 78.54"
        )
      )
    )
  )
}
