package com.example.data

import com.example.model.CppLesson
import com.example.model.CppLessonMcq
import com.example.model.CppLevel
import com.example.model.CppLineExplanation

object CppLessonsIntermediateData {

  val lessons: List<CppLesson> = listOf(
    CppLesson(
      id = "cpp_i_01",
      number = 1,
      level = CppLevel.INTERMEDIATE,
      topicName = "Arrays",
      introduction = "Storing 100 student marks in 100 separate variables is impractical—arrays group them under one name.",
      definition = "An array is a fixed-size collection of elements of the same data type stored in contiguous memory locations.",
      detailedExplanation = "Array elements are accessed by zero-based index (`0` to `size - 1`). Because elements sit side-by-side in RAM, CPU caches read array items extremely fast in O(1) time per index.",
      importantPoints = listOf(
        "All elements share the same data type.",
        "Indexing starts at 0 and ends at N - 1.",
        "Accessing index N or negative index causes undefined behavior."
      ),
      syntax = """int marks[4] = {80, 90, 75, 88};
cout << marks[0]; // 80""",
      exampleSummary = "Store and sum elements of an integer array.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int nums[4] = {10, 20, 30, 40};
    int sum = 0;
    for (int i = 0; i < 4; i++) sum += nums[i];
    cout << "Array Sum: " << sum;
    return 0;
}""",
      expectedOutput = "Array Sum: 100",
      lineByLineExplanation = listOf(
        CppLineExplanation("int nums[4] = {10, 20, 30, 40};", "Creates a 4-element int array in contiguous memory."),
        CppLineExplanation("for (int i = 0; i < 4; i++)", "Loops valid indices 0, 1, 2, 3.")
      ),
      realWorldApplications = listOf(
        "Audio sample buffers and pixel arrays in graphics",
        "Lookup tables and sorting inputs"
      ),
      commonErrors = listOf(
        "Looping `i <= 4` instead of `i < 4` (out-of-bounds read!).",
        "Trying to change a raw array's size after declaration."
      ),
      practiceQuestions = listOf(
        "Find the maximum value in `{12, 45, 7, 89, 23}`.",
        "Print elements in reverse index order."
      ),
      mcq = CppLessonMcq(
        question = "What is the valid index range for `int arr[5];`?",
        options = listOf("1 to 5", "0 to 5", "0 to 4", "1 to 4"),
        correctIndex = 2,
        explanation = "Zero-based indexing gives valid indices 0, 1, 2, 3, and 4."
      )
    ),
    CppLesson(
      id = "cpp_i_02",
      number = 2,
      level = CppLevel.INTERMEDIATE,
      topicName = "One-Dimensional Arrays",
      introduction = "A 1D array models a single list or sequence of uniform items.",
      definition = "A one-dimensional (1D) array is a linear sequence indexed by a single subscript `arr[i]`.",
      detailedExplanation = "You can compute element count at compile time using `sizeof(arr) / sizeof(arr[0])` or iterate cleanly with C++11 range-based loops (`for (int x : arr)`).",
      importantPoints = listOf(
        "Linear layout: `arr[0]`, `arr[1]`, ..., `arr[n-1]`.",
        "Partial initialization `{1, 2}` sets remaining slots to 0.",
        "Range-based `for` avoids out-of-bounds mistakes."
      ),
      syntax = """int scores[] = {5, 10, 15};
int len = sizeof(scores) / sizeof(scores[0]);""",
      exampleSummary = "Find the largest score in a 1D array.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int arr[] = {14, 62, 38, 91, 25};
    int n = sizeof(arr) / sizeof(arr[0]);
    int best = arr[0];
    for (int i = 1; i < n; i++) {
        if (arr[i] > best) best = arr[i];
    }
    cout << "Largest: " << best;
    return 0;
}""",
      expectedOutput = "Largest: 91",
      lineByLineExplanation = listOf(
        CppLineExplanation("sizeof(arr) / sizeof(arr[0])", "Computes array length 5 automatically."),
        CppLineExplanation("if (arr[i] > best) best = arr[i];", "Tracks highest number seen so far.")
      ),
      realWorldApplications = listOf(
        "Leaderboard scores and daily temperature histories",
        "Prefix sum arrays in competitive programming"
      ),
      commonErrors = listOf(
        "Forgetting that passing an array to a function decays it to a pointer (losing sizeof length).",
        "Leaving array elements uninitialized."
      ),
      practiceQuestions = listOf(
        "Compute the average of 5 elements in a 1D array.",
        "Count how many numbers in `{3, 8, 12, 5, 10}` are even."
      ),
      mcq = CppLessonMcq(
        question = "If `int a[5] = {10, 20};`, what value is held in `a[3]`?",
        options = listOf("Garbage", "20", "0", "10"),
        correctIndex = 2,
        explanation = "When partially initialized, C++ automatically zero-initializes all remaining array elements."
      )
    ),
    CppLesson(
      id = "cpp_i_03",
      number = 3,
      level = CppLevel.INTERMEDIATE,
      topicName = "Two-Dimensional Arrays",
      introduction = "Tables, chessboards, spreadsheets, and images need rows and columns—2D arrays handle grids naturally.",
      definition = "A two-dimensional (2D) array is an array of arrays accessed with row and column indices `matrix[row][col]`.",
      detailedExplanation = "Stored in row-major order in memory, a 2D array with `R` rows and `C` columns holds `R * C` elements and is typically processed using nested `for` loops.",
      importantPoints = listOf(
        "Declared as `type name[rows][cols];`.",
        "First index selects the row; second index selects the column.",
        "Processed via outer row loop + inner column loop."
      ),
      syntax = """int grid[2][3] = {
    {1, 2, 3},
    {4, 5, 6}
};""",
      exampleSummary = "Compute the sum of all elements in a 2x3 matrix.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int m[2][3] = {{1, 2, 3}, {4, 5, 6}};
    int total = 0;
    for (int r = 0; r < 2; r++) {
        for (int c = 0; c < 3; c++) {
            total += m[r][c];
        }
    }
    cout << "Matrix Sum: " << total;
    return 0;
}""",
      expectedOutput = "Matrix Sum: 21",
      lineByLineExplanation = listOf(
        CppLineExplanation("int m[2][3]", "2 rows and 3 columns (6 elements total)."),
        CppLineExplanation("total += m[r][c];", "Adds each cell row by row.")
      ),
      realWorldApplications = listOf(
        "Image pixel grids, board games, and 2D physics maps",
        "Dynamic programming tables and matrix math in ML"
      ),
      commonErrors = listOf(
        "Swapping `[row][col]` indices accidentally on rectangular matrices.",
        "Omitting column count when passing a 2D array to a function."
      ),
      practiceQuestions = listOf(
        "Print the transpose of a 2x3 matrix.",
        "Sum only the main diagonal of a 3x3 matrix."
      ),
      mcq = CppLessonMcq(
        question = "How many total elements does `int mat[3][4];` hold?",
        options = listOf("7", "12", "16", "9"),
        correctIndex = 1,
        explanation = "3 rows x 4 columns = 12 integer elements."
      )
    ),
    CppLesson(
      id = "cpp_i_04",
      number = 4,
      level = CppLevel.INTERMEDIATE,
      topicName = "Strings",
      introduction = "Handling names, passwords, and messages cleanly is effortless with C++'s `std::string`.",
      definition = "In C++, `std::string` (in `<string>`) is a dynamic character sequence class supporting concatenation, resizing, slicing, and comparisons.",
      detailedExplanation = "Unlike fixed C-style `char[]` arrays, `std::string` manages its own memory automatically, tracks its exact `.length()`, supports `+` concatenation, and compares alphabetically with `==` and `<`.",
      importantPoints = listOf(
        "Always include `<string>`.",
        "Use `str.length()` or `str.size()` to get character count.",
        "Concatenate with `+` or `+=`, access chars with `str[i]`."
      ),
      syntax = """#include <string>
string s = "Pbrain";
s += " C++";""",
      exampleSummary = "Concatenate strings and access characters by index.",
      workingProgram = """#include <iostream>
#include <string>
using namespace std;

int main() {
    string first = "Pbrain";
    string second = "C++";
    string full = first + " " + second;
    cout << full << " (Len: " << full.length() << ")";
    return 0;
}""",
      expectedOutput = "Pbrain C++ (Len: 10)",
      lineByLineExplanation = listOf(
        CppLineExplanation("string full = first + \" \" + second;", "Combines strings dynamically."),
        CppLineExplanation("full.length()", "Returns 10 characters including the space.")
      ),
      realWorldApplications = listOf(
        "Form input parsing, JSON/log formatting, and search queries",
        "Natural language processing tokenization"
      ),
      commonErrors = listOf(
        "Using `cin >> s` when input contains spaces (use `getline(cin, s)` instead).",
        "Confusing `char` single quotes with `string` double quotes."
      ),
      practiceQuestions = listOf(
        "Reverse a string using a loop.",
        "Count how many times 'a' appears in \"banana\"."
      ),
      mcq = CppLessonMcq(
        question = "Which function reads an entire line of text including spaces into a `std::string`?",
        options = listOf("cin >> line", "getline(cin, line)", "cin.getChar()", "scanf(\"%s\")"),
        correctIndex = 1,
        explanation = "`getline(cin, line)` reads characters until a newline, preserving spaces."
      )
    ),
    CppLesson(
      id = "cpp_i_05",
      number = 5,
      level = CppLevel.INTERMEDIATE,
      topicName = "String Functions",
      introduction = "Built-in methods save you from reinventing substring, search, and modification logic.",
      definition = "`std::string` and `<algorithm>` provide rich functions: `length()`, `substr()`, `find()`, `append()`, `replace()`, `erase()`, `empty()`, and `reverse()`.",
      detailedExplanation = "`str.find(\"text\")` returns the starting index or `string::npos` if absent. `str.substr(pos, count)` extracts a slice cleanly without modifying the original string.",
      importantPoints = listOf(
        "`s.substr(start, len)` extracts substrings safely.",
        "`s.find(target)` returns `string::npos` when not found.",
        "`s.empty()` checks whether length is 0."
      ),
      syntax = """size_t pos = text.find("C++");
string part = text.substr(0, 6);""",
      exampleSummary = "Use find(), substr(), and replace() on a std::string.",
      workingProgram = """#include <iostream>
#include <string>
using namespace std;

int main() {
    string msg = "Learn C Today";
    size_t pos = msg.find("C");
    if (pos != string::npos) {
        msg.replace(pos, 1, "C++");
    }
    cout << msg << " | Sub: " << msg.substr(6, 3);
    return 0;
}""",
      expectedOutput = "Learn C++ Today | Sub: C++",
      lineByLineExplanation = listOf(
        CppLineExplanation("msg.find(\"C\")", "Finds index 6 where 'C' begins."),
        CppLineExplanation("msg.replace(pos, 1, \"C++\")", "Replaces 1 character at index 6 with 'C++'."),
        CppLineExplanation("msg.substr(6, 3)", "Extracts 3 characters starting at index 6.")
      ),
      realWorldApplications = listOf(
        "Find-and-replace in text editors and URL slug builders",
        "Email validation and command parsing"
      ),
      commonErrors = listOf(
        "Not comparing `.find()` result against `string::npos`.",
        "Thinking the second argument to `substr(start, len)` is an end index instead of length."
      ),
      practiceQuestions = listOf(
        "Extract the username before '@' in `alex@pbrain.dev` using `find` and `substr`.",
        "Convert a string to uppercase using `toupper`."
      ),
      mcq = CppLessonMcq(
        question = "What does `s.find(\"xyz\")` return if \"xyz\" is NOT inside `s`?",
        options = listOf("-1 as bool false", "0", "string::npos", "nullptr"),
        correctIndex = 2,
        explanation = "`std::string::find()` returns `string::npos` when the substring is not found."
      )
    ),
    CppLesson(
      id = "cpp_i_06",
      number = 6,
      level = CppLevel.INTERMEDIATE,
      topicName = "Functions",
      introduction = "Breaking a big problem into small named functions prevents duplicate code and bugs.",
      definition = "A function is a reusable, named block of code that performs a specific task when called and can accept inputs and return a result.",
      detailedExplanation = "Functions have a declaration (prototype: return type, name, parameters) and a definition (body `{ ... }`). Use `void` when a function prints or updates state without returning a value.",
      importantPoints = listOf(
        "Declare or define a function before calling it in main().",
        "`void` functions return no value.",
        "Promotes DRY (Don't Repeat Yourself) clean design."
      ),
      syntax = """returnType functionName(paramType param) {
    return value;
}""",
      exampleSummary = "Create a reusable function to compute the square of an integer.",
      workingProgram = """#include <iostream>
using namespace std;

int square(int n) {
    return n * n;
}

int main() {
    cout << "5^2 = " << square(5) << ", 9^2 = " << square(9);
    return 0;
}""",
      expectedOutput = "5^2 = 25, 9^2 = 81",
      lineByLineExplanation = listOf(
        CppLineExplanation("int square(int n)", "Declares a function taking int n and returning an int."),
        CppLineExplanation("square(5)", "Calls square with argument 5, receiving 25.")
      ),
      realWorldApplications = listOf(
        "Modular APIs, math utilities, and UI event handlers",
        "Unit-testable software components"
      ),
      commonErrors = listOf(
        "Defining a function below main() without a forward prototype above main().",
        "Forgetting `return` in a non-`void` function."
      ),
      practiceQuestions = listOf(
        "Write a `bool isEven(int n)` function.",
        "Write a `void greet(string name)` function."
      ),
      mcq = CppLessonMcq(
        question = "Which return type is used for a function that does not return any value?",
        options = listOf("null", "empty", "void", "none"),
        correctIndex = 2,
        explanation = "`void` specifies that the function returns no value."
      )
    ),
    CppLesson(
      id = "cpp_i_07",
      number = 7,
      level = CppLevel.INTERMEDIATE,
      topicName = "Function Arguments",
      introduction = "How you pass arguments determines whether a function receives a copy or edits your original variable.",
      definition = "Function arguments can be passed by value (making a copy), by reference (`&`, sharing the original variable), or by `const` reference (`const T&`, fast zero-copy read-only).",
      detailedExplanation = "Call by value protects the caller's variable because changes inside the function happen on a copy. Call by reference (`int &x`) modifies the caller's original variable directly—essential for `swap(a, b)`!",
      importantPoints = listOf(
        "Pass-by-value: `void f(int x)` copies x.",
        "Pass-by-reference: `void f(int &x)` modifies original x.",
        "Pass-by-const-ref: `void f(const string &s)` avoids copying large objects safely."
      ),
      syntax = """void swapNums(int &a, int &b) {
    int temp = a; a = b; b = temp;
}""",
      exampleSummary = "Compare pass-by-value vs pass-by-reference in C++.",
      workingProgram = """#include <iostream>
using namespace std;

void addTenByVal(int x) { x += 10; }
void addTenByRef(int &x) { x += 10; }

int main() {
    int num = 5;
    addTenByVal(num);
    cout << "After Val: " << num << "\n";
    addTenByRef(num);
    cout << "After Ref: " << num;
    return 0;
}""",
      expectedOutput = "After Val: 5\nAfter Ref: 15",
      lineByLineExplanation = listOf(
        CppLineExplanation("addTenByVal(num);", "Modifies only a local copy; num stays 5."),
        CppLineExplanation("addTenByRef(num);", "Modifies the real num directly via reference &x -> 15.")
      ),
      realWorldApplications = listOf(
        "Passing large vectors or strings via `const vector<int>&` for zero copy overhead",
        "In-place sorting and swapping utilities"
      ),
      commonErrors = listOf(
        "Forgetting `&` in `swap(int a, int b)` so caller variables never swap.",
        "Trying to pass a temporary literal `5` to a non-const `int&`."
      ),
      practiceQuestions = listOf(
        "Write `swapValues(int &a, int &b)` and test it.",
        "Write a function taking `const string&` to print length without copying."
      ),
      mcq = CppLessonMcq(
        question = "Why do experienced C++ developers pass big objects like `std::string` as `const string&`?",
        options = listOf("It deletes the string afterward", "It avoids copying while preventing accidental modification", "It converts it to an int", "It is required by cout"),
        correctIndex = 1,
        explanation = "Passing by const reference avoids expensive memory copies while guaranteeing read-only safety."
      )
    ),
    CppLesson(
      id = "cpp_i_08",
      number = 8,
      level = CppLevel.INTERMEDIATE,
      topicName = "Return Values",
      introduction = "Functions communicate results back to callers through `return` values.",
      definition = "A return value is the output sent back from a function to its call site using the `return` statement, immediately ending that function's execution.",
      detailedExplanation = "A C++ function can return primitives (`int`, `double`, `bool`), objects (`string`, `vector`), `pair`/`tuple` for multiple outputs, or references. In C++17+, structured bindings let you unpack multiple returned fields cleanly.",
      importantPoints = listOf(
        "`return` immediately exits the function.",
        "Returned expression must match the declared return type.",
        "Return `std::pair` or `struct` when multiple values are needed."
      ),
      syntax = """pair<int, int> minMax(int a, int b) {
    return (a < b) ? make_pair(a, b) : make_pair(b, a);
}""",
      exampleSummary = "Return two values using std::pair and structured bindings.",
      workingProgram = """#include <iostream>
#include <utility>
using namespace std;

pair<int, int> minMax(int a, int b) {
    return (a < b) ? make_pair(a, b) : make_pair(b, a);
}

int main() {
    auto [low, high] = minMax(42, 17);
    cout << "Min: " << low << ", Max: " << high;
    return 0;
}""",
      expectedOutput = "Min: 17, Max: 42",
      lineByLineExplanation = listOf(
        CppLineExplanation("pair<int, int> minMax(int a, int b)", "Returns two integers packaged in std::pair."),
        CppLineExplanation("auto [low, high] = minMax(42, 17);", "C++17 structured binding unpacks low=17 and high=42.")
      ),
      realWorldApplications = listOf(
        "Returning `{status, result}` pairs from parsers and lookups",
        "Early returns for clean validation checks"
      ),
      commonErrors = listOf(
        "Returning a reference/pointer to a local stack variable (dangling reference!).",
        "Missing a return statement along an `else` branch."
      ),
      practiceQuestions = listOf(
        "Write a function returning the area and perimeter of a rectangle as a pair.",
        "Write a `bool isPrime(int n)` function using early `return false;`."
      ),
      mcq = CppLessonMcq(
        question = "Why must you NEVER return a pointer or reference to a local non-static variable?",
        options = listOf("It slows compilation", "The local variable is destroyed when the function returns, leaving a dangling reference", "Local variables are read-only", "cout cannot print it"),
        correctIndex = 1,
        explanation = "Stack variables are destroyed on function return, so referencing them afterward causes undefined behavior."
      )
    ),
    CppLesson(
      id = "cpp_i_09",
      number = 9,
      level = CppLevel.INTERMEDIATE,
      topicName = "Recursion",
      introduction = "Trees, factorials, and divide-and-conquer algorithms solve big problems by solving smaller versions of themselves.",
      definition = "Recursion is a technique where a function calls itself on a smaller subproblem until reaching a stopping base case.",
      detailedExplanation = "Every valid recursive function requires two rules: 1) a Base Case that stops recursion immediately, and 2) a Recursive Step that moves toward that base case. Each active call sits on the call stack.",
      importantPoints = listOf(
        "Base case prevents infinite stack overflow.",
        "Clean for factorials, Fibonacci, binary search, and trees.",
        "Deep recursion consumes stack memory; iterative loops save stack space."
      ),
      syntax = """int fact(int n) {
    if (n <= 1) return 1;      // base case
    return n * fact(n - 1);    // recursive step
}""",
      exampleSummary = "Compute factorial of 5 recursively.",
      workingProgram = """#include <iostream>
using namespace std;

int factorial(int n) {
    if (n <= 1) return 1;
    return n * factorial(n - 1);
}

int main() {
    cout << "5! = " << factorial(5);
    return 0;
}""",
      expectedOutput = "5! = 120",
      lineByLineExplanation = listOf(
        CppLineExplanation("if (n <= 1) return 1;", "Stops recursion when n reaches 1."),
        CppLineExplanation("return n * factorial(n - 1);", "5 * 4 * 3 * 2 * 1 = 120.")
      ),
      realWorldApplications = listOf(
        "Filesystem directory traversal and JSON/AST parsing",
        "Merge Sort, Quick Sort, and Tree/Graph DFS traversals"
      ),
      commonErrors = listOf(
        "Omitting the base case -> Stack Overflow crash.",
        "Passing `n` unchanged (`factorial(n)`) instead of `n - 1`."
      ),
      practiceQuestions = listOf(
        "Write recursive `sumToN(int n)` returning 1 + 2 + ... + n.",
        "Compute the 7th Fibonacci number recursively."
      ),
      mcq = CppLessonMcq(
        question = "What happens if a recursive function has NO base case?",
        options = listOf("Returns 0", "Stack overflow / infinite recursion", "Compiler turns it into a for loop", "Returns -1"),
        correctIndex = 1,
        explanation = "Without a base case, recursive calls keep pushing frames onto the call stack until stack memory overflows."
      )
    ),
    CppLesson(
      id = "cpp_i_10",
      number = 10,
      level = CppLevel.INTERMEDIATE,
      topicName = "Function Overloading",
      introduction = "Why invent `addInts()`, `addDoubles()`, and `addThreeInts()` when one clear name `add()` can handle all three?",
      definition = "Function overloading allows multiple functions in the same scope to share the exact same name as long as their parameter lists differ (by count or type).",
      detailedExplanation = "This is C++ compile-time polymorphism: at compile time, the compiler inspects the arguments passed to `add(...)` and picks the exact matching overload automatically. Note that differing ONLY in return type is NOT allowed.",
      importantPoints = listOf(
        "Same function name, different parameter count or types.",
        "Resolved at compile time (zero runtime cost).",
        "Return type alone cannot distinguish overloaded functions."
      ),
      syntax = """int add(int a, int b);
double add(double a, double b);
int add(int a, int b, int c);""",
      exampleSummary = "Overload area() for circle, rectangle, and square.",
      workingProgram = """#include <iostream>
using namespace std;

int area(int side) { return side * side; }
int area(int w, int h) { return w * h; }
double area(double r) { return 3.14 * r * r; }

int main() {
    cout << "Square: " << area(4) << "\n";
    cout << "Rect: " << area(4, 6) << "\n";
    cout << "Circle: " << area(2.0);
    return 0;
}""",
      expectedOutput = "Square: 16\nRect: 24\nCircle: 12.56",
      lineByLineExplanation = listOf(
        CppLineExplanation("area(4)", "Matches `int area(int side)` -> 16."),
        CppLineExplanation("area(4, 6)", "Matches two-int overload -> 24."),
        CppLineExplanation("area(2.0)", "Matches double overload -> 12.56.")
      ),
      realWorldApplications = listOf(
        "Multiple constructors on classes (`Vector()`, `Vector(size)`)",
        "Generic math and logging APIs (`print(int)`, `print(string)`)"
      ),
      commonErrors = listOf(
        "Overloading functions that differ ONLY by return type (compiler error).",
        "Ambiguous overloads when passing literals like `0` or mixed `int`/`double`."
      ),
      practiceQuestions = listOf(
        "Overload `multiply()` for 2 ints, 3 ints, and 2 doubles.",
        "Explain why `int f(int)` and `double f(int)` cannot coexist."
      ),
      mcq = CppLessonMcq(
        question = "Which difference is NOT sufficient to overload two C++ functions?",
        options = listOf("Different number of parameters", "Different parameter types", "Different return type only", "Different parameter order of distinct types"),
        correctIndex = 2,
        explanation = "C++ overload resolution examines parameter lists only, never return type alone."
      )
    ),
    CppLesson(
      id = "cpp_i_11",
      number = 11,
      level = CppLevel.INTERMEDIATE,
      topicName = "Default Arguments",
      introduction = "Default arguments let callers omit optional parameters when common values work fine.",
      definition = "A default argument is a fallback parameter value supplied in a function declaration that is automatically used if the caller omits that argument.",
      detailedExplanation = "Rule: default parameters MUST always be placed from right to left (trailing parameters). You cannot give the first parameter a default value while leaving the second parameter without one.",
      importantPoints = listOf(
        "Trailing (rightmost) parameters can specify `= defaultValue`.",
        "Callers can either omit them or override them with a custom value.",
        "Reduces boilerplate helper overloads."
      ),
      syntax = """double power(double base, int exp = 2);""",
      exampleSummary = "Create a tax/discount price calculator with a default rate.",
      workingProgram = """#include <iostream>
using namespace std;

double finalPrice(double amount, double taxRate = 0.10) {
    return amount + (amount * taxRate);
}

int main() {
    cout << "Default 10%: " << finalPrice(100.0) << "\n";
    cout << "Custom 18%: " << finalPrice(100.0, 0.18);
    return 0;
}""",
      expectedOutput = "Default 10%: 110\nCustom 18%: 118",
      lineByLineExplanation = listOf(
        CppLineExplanation("double taxRate = 0.10", "Provides fallback taxRate 0.10 when omitted."),
        CppLineExplanation("finalPrice(100.0)", "Uses default 0.10 -> 110."),
        CppLineExplanation("finalPrice(100.0, 0.18)", "Overrides taxRate with 0.18 -> 118.")
      ),
      realWorldApplications = listOf(
        "Configurable HTTP timeouts, log verbosity levels, and retry counts",
        "Game spawning functions with optional initial velocity"
      ),
      commonErrors = listOf(
        "Putting a default argument BEFORE a non-default parameter (`void f(int a = 1, int b)`).",
        "Repeating the default value in both prototype and separate definition."
      ),
      practiceQuestions = listOf(
        "Write `greet(string name, string prefix = \"Hello\")`.",
        "Write `power(int base, int exp = 2)`."
      ),
      mcq = CppLessonMcq(
        question = "Which parameter declaration is INVALID in C++?",
        options = listOf("void f(int a, int b = 5)", "void f(int a = 1, int b = 2)", "void f(int a = 1, int b)", "void f(int a, int b, int c = 0)"),
        correctIndex = 2,
        explanation = "Once a parameter has a default value, every parameter to its right must also have a default value."
      )
    ),
    CppLesson(
      id = "cpp_i_12",
      number = 12,
      level = CppLevel.INTERMEDIATE,
      topicName = "Pointers",
      introduction = "Pointers give C++ its famous power to manipulate memory addresses directly.",
      definition = "A pointer is a variable that stores the memory address of another variable, declared with `*` and dereferenced with `*`.",
      detailedExplanation = "Use `&x` (address-of operator) to get the memory address of `x`, and store it in `int* p = &x;`. Reading or writing `*p` (dereferencing) accesses the value at that memory address. Always initialize unused pointers to `nullptr`.",
      importantPoints = listOf(
        "`&` gets address of variable; `*` declares pointer or reads target value.",
        "Always initialize null pointers using C++11 `nullptr`.",
        "Never dereference a `nullptr` or uninitialized pointer."
      ),
      syntax = """int val = 42;
int* ptr = &val;
*ptr = 99; // changes val to 99""",
      exampleSummary = "Inspect address and update variable value through a pointer.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int val = 25;
    int* ptr = &val;
    *ptr = 50;
    cout << "Updated val: " << val << ", *ptr: " << *ptr;
    return 0;
}""",
      expectedOutput = "Updated val: 50, *ptr: 50",
      lineByLineExplanation = listOf(
        CppLineExplanation("int* ptr = &val;", "Stores address of val inside pointer ptr."),
        CppLineExplanation("*ptr = 50;", "Modifies the integer at that address, changing val to 50.")
      ),
      realWorldApplications = listOf(
        "Device drivers, OS kernels, and linked lists/trees",
        "C library interop and zero-copy hardware buffers"
      ),
      commonErrors = listOf(
        "Dereferencing `nullptr` -> Segmentation Fault crash.",
        "Declaring `int* a, b;` thinking `b` is also a pointer (`b` is just an int!)."
      ),
      practiceQuestions = listOf(
        "Declare `double d = 3.5; double* p = &d;` and double `d` via `*p`.",
        "Check if `ptr != nullptr` before dereferencing."
      ),
      mcq = CppLessonMcq(
        question = "Which operator retrieves the memory address of a variable?",
        options = listOf("*", "&", "->", "::"),
        correctIndex = 1,
        explanation = "The address-of operator `&` returns the memory address of its operand."
      )
    ),
    CppLesson(
      id = "cpp_i_13",
      number = 13,
      level = CppLevel.INTERMEDIATE,
      topicName = "References",
      introduction = "References give you pointer performance without pointer syntax or null-pointer bugs.",
      definition = "A reference is an alias (second name) for an existing variable, declared with `&` and bound permanently at initialization.",
      detailedExplanation = "Once `int& ref = original;` is bound, `ref` and `original` refer to the exact same memory location. Unlike pointers, a reference cannot be null and cannot be rebound to another variable.",
      importantPoints = listOf(
        "Must be initialized when declared (`int& r = x;`).",
        "Cannot be `nullptr` and cannot be reassigned to point elsewhere.",
        "Cleaner syntax than pointers when passing mutable arguments."
      ),
      syntax = """int score = 10;
int& alias = score;
alias = 99; // score is now 99""",
      exampleSummary = "Modify a variable through its C++ reference alias.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int count = 10;
    int& ref = count;
    ref += 15;
    cout << "count = " << count << ", ref = " << ref;
    return 0;
}""",
      expectedOutput = "count = 25, ref = 25",
      lineByLineExplanation = listOf(
        CppLineExplanation("int& ref = count;", "Binds ref directly to count."),
        CppLineExplanation("ref += 15;", "Increments count itself from 10 to 25.")
      ),
      realWorldApplications = listOf(
        "Function parameters (`const T&` and `T&`)",
        "Range-based loops `for (auto& item : list)` to mutate items in-place"
      ),
      commonErrors = listOf(
        "Declaring `int& r;` without initializing it to an existing variable.",
        "Thinking `ref = otherVar;` rebinds the reference (it overwrites the value!)."
      ),
      practiceQuestions = listOf(
        "Use `for (int& x : vec)` to double every element in a vector.",
        "Compare 3 differences between pointers and references."
      ),
      mcq = CppLessonMcq(
        question = "Which statement about C++ references is TRUE?",
        options = listOf("A reference can be null", "A reference can be declared uninitialized", "A reference must be initialized when declared and cannot be rebound", "References require `*` to read"),
        correctIndex = 2,
        explanation = "References must always bind to a valid variable at declaration and remain bound to it."
      )
    ),
    CppLesson(
      id = "cpp_i_14",
      number = 14,
      level = CppLevel.INTERMEDIATE,
      topicName = "Dynamic Memory Allocation",
      introduction = "When array size or object lifetime depends on user input at runtime, heap memory lets your program grow dynamically.",
      definition = "Dynamic memory allocation reserves heap memory at runtime using `new` (or `new[]` for arrays) and releases it with `delete` (or `delete[]`).",
      detailedExplanation = "Stack variables disappear automatically when a function exits, whereas heap allocations via `new` live until you explicitly call `delete`. Always pair `new` with `delete` and `new[]` with `delete[]` (or prefer STL `vector` and smart pointers in production!).",
      importantPoints = listOf(
        "`int* p = new int(42);` allocates single heap int; release with `delete p;`.",
        "`int* arr = new int[n];` allocates dynamic array; release with `delete[] arr;`.",
        "Forgetting `delete` causes memory leaks."
      ),
      syntax = """int* arr = new int[3]{10, 20, 30};
// use arr
delete[] arr;
arr = nullptr;""",
      exampleSummary = "Allocate a dynamic array on the heap, sum it, and free it safely.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int n = 3;
    int* arr = new int[n]{10, 20, 30};
    int sum = 0;
    for (int i = 0; i < n; i++) sum += arr[i];
    cout << "Heap Sum: " << sum;
    delete[] arr;
    arr = nullptr;
    return 0;
}""",
      expectedOutput = "Heap Sum: 60",
      lineByLineExplanation = listOf(
        CppLineExplanation("int* arr = new int[n]{10, 20, 30};", "Allocates 3 ints on the heap."),
        CppLineExplanation("delete[] arr;", "Frees the entire heap array cleanly."),
        CppLineExplanation("arr = nullptr;", "Prevents accidental use of a dangling pointer.")
      ),
      realWorldApplications = listOf(
        "Implementing custom vectors, hash tables, and game asset loaders",
        "Understanding what std::vector and unique_ptr manage under the hood"
      ),
      commonErrors = listOf(
        "Using `delete arr` instead of `delete[] arr` for arrays.",
        "Memory leaks or double-free errors from deleting twice."
      ),
      practiceQuestions = listOf(
        "Allocate a single `double` on the heap with `new double(9.5)` and delete it.",
        "Read size `n` from `cin`, allocate `new int[n]`, compute average, and `delete[]`."
      ),
      mcq = CppLessonMcq(
        question = "Which operator properly frees an array allocated with `new int[10]`?",
        options = listOf("free(arr)", "delete arr", "delete[] arr", "remove(arr)"),
        correctIndex = 2,
        explanation = "Heap arrays allocated with `new[]` must always be released with `delete[]`."
      )
    ),
    CppLesson(
      id = "cpp_i_15",
      number = 15,
      level = CppLevel.INTERMEDIATE,
      topicName = "Structures",
      introduction = "When describing a Student or Book, bundling related fields together keeps data organized.",
      definition = "A `struct` (structure) is a user-defined composite data type that groups variables of different types under a single name, with members `public` by default.",
      detailedExplanation = "Access structure members using the dot operator (`s.name`) on objects or arrow operator (`ptr->name`) on pointers. In C++, structs can even hold constructors and helper functions!",
      importantPoints = listOf(
        "Members of a `struct` are `public` by default (unlike `class`, which defaults to `private`).",
        "Ends with a semicolon `};` after the closing brace.",
        "Great for lightweight Plain Old Data (POD) records like Point, Student, Book."
      ),
      syntax = """struct Student {
    string name;
    int roll;
    double gpa;
};""",
      exampleSummary = "Define a Student struct and print formatted record fields.",
      workingProgram = """#include <iostream>
#include <string>
using namespace std;

struct Student {
    string name;
    int roll;
    double gpa;
};

int main() {
    Student s = {"Ananya", 101, 9.3};
    cout << s.name << " (#" << s.roll << ") GPA: " << s.gpa;
    return 0;
}""",
      expectedOutput = "Ananya (#101) GPA: 9.3",
      lineByLineExplanation = listOf(
        CppLineExplanation("struct Student { ... };", "Defines custom record type with 3 fields."),
        CppLineExplanation("Student s = {\"Ananya\", 101, 9.3};", "Creates and initializes a Student variable.")
      ),
      realWorldApplications = listOf(
        "Database rows, network packet headers, and 2D/3D vector points (`struct Vec3`)",
        "Graph edges `{u, v, weight}` in algorithms"
      ),
      commonErrors = listOf(
        "Forgetting the semicolon `};` at the end of struct definition.",
        "Using `.` instead of `->` on a struct pointer."
      ),
      practiceQuestions = listOf(
        "Define a `Point { int x, y; }` struct and compute Manhattan distance between two points.",
        "Create an array of 3 `Book` structs and print titles."
      ),
      mcq = CppLessonMcq(
        question = "What is the default access specifier for members inside a C++ `struct`?",
        options = listOf("private", "protected", "public", "static"),
        correctIndex = 2,
        explanation = "In C++, `struct` members default to `public`, whereas `class` members default to `private`."
      )
    ),
    CppLesson(
      id = "cpp_i_16",
      number = 16,
      level = CppLevel.INTERMEDIATE,
      topicName = "Enumerations",
      introduction = "Using magic numbers like `status = 2` makes code cryptic—named states make intent obvious.",
      definition = "An enumeration (`enum` or C++11 `enum class`) defines a fixed set of named constant values representing discrete states.",
      detailedExplanation = "Modern C++ recommends `enum class` (scoped enumeration) over plain `enum`, because `enum class` avoids name collisions across enums and prevents accidental implicit conversion to integers.",
      importantPoints = listOf(
        "Plain `enum`: `enum Color { RED, GREEN, BLUE };`.",
        "Modern scoped `enum class Status { PENDING, DONE };` (preferred).",
        "Access scoped enum values using `Status::DONE`."
      ),
      syntax = """enum class OrderStatus { PLACED, SHIPPED, DELIVERED };
OrderStatus st = OrderStatus::SHIPPED;""",
      exampleSummary = "Represent traffic lights using enum class and switch.",
      workingProgram = """#include <iostream>
using namespace std;

enum class Light { RED, YELLOW, GREEN };

int main() {
    Light signal = Light::GREEN;
    switch (signal) {
        case Light::RED: cout << "Stop"; break;
        case Light::YELLOW: cout << "Wait"; break;
        case Light::GREEN: cout << "Go"; break;
    }
    return 0;
}""",
      expectedOutput = "Go",
      lineByLineExplanation = listOf(
        CppLineExplanation("enum class Light { RED, YELLOW, GREEN };", "Defines strongly-typed scoped enum constants."),
        CppLineExplanation("case Light::GREEN: cout << \"Go\";", "Clean, readable switch case.")
      ),
      realWorldApplications = listOf(
        "Game states (`MENU`, `PLAYING`, `PAUSED`, `GAME_OVER`)",
        "HTTP status categories and UI theme modes"
      ),
      commonErrors = listOf(
        "Writing `GREEN` instead of `Light::GREEN` with `enum class`.",
        "Assuming `enum class` prints directly to `cout` without casting or mapping."
      ),
      practiceQuestions = listOf(
        "Create an `enum class Level { BEGINNER, INTERMEDIATE, ADVANCED };`.",
        "Map each enum constant to a string label using a function."
      ),
      mcq = CppLessonMcq(
        question = "Why is `enum class` preferred over unscoped `enum` in Modern C++?",
        options = listOf("It prevents name clashes and accidental int conversions", "It stores strings", "It supports floating points", "It runs faster at runtime"),
        correctIndex = 0,
        explanation = "`enum class` keeps enumerator names scoped (`Light::RED`) and enforces strong type safety."
      )
    ),
    CppLesson(
      id = "cpp_i_17",
      number = 17,
      level = CppLevel.INTERMEDIATE,
      topicName = "Classes",
      introduction = "Classes are the blueprint at the heart of Object-Oriented C++ programming.",
      definition = "A `class` is a user-defined blueprint that bundles data members (attributes) and member functions (methods) together under access controls (`private`, `public`, `protected`).",
      detailedExplanation = "Inside a `class`, everything defaults to `private` so internal state stays protected, while `public:` exposes clean methods that validate and manipulate that state.",
      importantPoints = listOf(
        "Members of a `class` are `private` by default.",
        "A class definition itself allocates no memory—objects created from it do.",
        "Always end a class definition with `};`."
      ),
      syntax = """class Car {
public:
    string brand;
    void honk() { cout << "Beep!"; }
};""",
      exampleSummary = "Define a BankAccount class with deposit and balance methods.",
      workingProgram = """#include <iostream>
using namespace std;

class BankAccount {
private:
    double balance = 0.0;
public:
    void deposit(double amount) {
        if (amount > 0) balance += amount;
    }
    double getBalance() const { return balance; }
};

int main() {
    BankAccount acc;
    acc.deposit(500);
    cout << "Balance: " << acc.getBalance();
    return 0;
}""",
      expectedOutput = "Balance: 500",
      lineByLineExplanation = listOf(
        CppLineExplanation("private: double balance = 0.0;", "Protects balance from direct external tampering."),
        CppLineExplanation("void deposit(double amount)", "Validates positive deposits safely."),
        CppLineExplanation("double getBalance() const", "`const` promises this getter does not mutate the object.")
      ),
      realWorldApplications = listOf(
        "Modeling Users, Orders, Sockets, and Game Entities",
        "Building reusable GUI and networking libraries"
      ),
      commonErrors = listOf(
        "Forgetting `public:` so methods become inaccessible outside the class.",
        "Missing trailing `;` after class closing brace."
      ),
      practiceQuestions = listOf(
        "Add a `withdraw(double amt)` method checking sufficient funds.",
        "Create a `Rectangle` class with `area()` and `perimeter()`."
      ),
      mcq = CppLessonMcq(
        question = "By default, members declared inside a C++ `class` without any access label are:",
        options = listOf("public", "private", "protected", "global"),
        correctIndex = 1,
        explanation = "Unlike `struct`, all `class` members default to `private` until `public:` or `protected:` appears."
      )
    ),
    CppLesson(
      id = "cpp_i_18",
      number = 18,
      level = CppLevel.INTERMEDIATE,
      topicName = "Objects",
      introduction = "If a class is an architectural blueprint, objects are the actual houses built from it.",
      definition = "An object is a concrete instance of a class stored in memory, possessing its own copy of non-static data members and access to class methods.",
      detailedExplanation = "You can create multiple independent objects from one class (`Car c1, c2;`), store objects inside `vector<Car>`, or allocate objects dynamically on the heap.",
      importantPoints = listOf(
        "Instantiation syntax: `ClassName obj;`.",
        "Each object maintains its own independent state.",
        "Use `.` on object values and `->` on object pointers."
      ),
      syntax = """Book b1, b2;
b1.title = "Effective C++";""",
      exampleSummary = "Instantiate two independent Student objects from one class.",
      workingProgram = """#include <iostream>
#include <string>
using namespace std;

class Student {
public:
    string name;
    int score;
    void display() const { cout << name << ": " << score << "\n"; }
};

int main() {
    Student s1{"Riya", 92};
    Student s2{"Karan", 85};
    s1.display();
    s2.display();
    return 0;
}""",
      expectedOutput = "Riya: 92\nKaran: 85\n",
      lineByLineExplanation = listOf(
        CppLineExplanation("Student s1{\"Riya\", 92};", "Creates first Student instance s1."),
        CppLineExplanation("s1.display(); s2.display();", "Each object prints its own independent fields.")
      ),
      realWorldApplications = listOf(
        "Spawning multiple Enemy or Bullet instances in a game engine",
        "Creating separate DatabaseConnection instances"
      ),
      commonErrors = listOf(
        "Modifying the class name directly (`Student.score`) instead of an object instance (`s1.score`).",
        "Creating uninitialized objects when no constructor is provided."
      ),
      practiceQuestions = listOf(
        "Create three `Product` objects and print the total price.",
        "Pass an object by `const Student&` to a print function."
      ),
      mcq = CppLessonMcq(
        question = "Which operator accesses a public member through an object pointer `Student* p`?",
        options = listOf(".", "::", "->", "&"),
        correctIndex = 2,
        explanation = "Use `.` for an object/reference and `->` for a pointer to an object."
      )
    ),
    CppLesson(
      id = "cpp_i_19",
      number = 19,
      level = CppLevel.INTERMEDIATE,
      topicName = "Constructors",
      introduction = "Constructors ensure every new object starts life valid and initialized right away.",
      definition = "A constructor is a special member function with the exact same name as its class and no return type that automatically runs when an object is created.",
      detailedExplanation = "C++ supports Default Constructors (no params), Parameterized Constructors, Copy Constructors, and Member Initializer Lists (`Car(string b) : brand(b) {}`), which initialize fields directly and efficiently.",
      importantPoints = listOf(
        "Exact same name as the class; NO return type (not even `void`).",
        "Called automatically on object creation.",
        "Prefer member initializer lists (`: x(val)`) for performance and `const` fields."
      ),
      syntax = """class User {
    string name;
public:
    User(string n) : name(n) {}
};""",
      exampleSummary = "Use parameterized constructor with member initializer list.",
      workingProgram = """#include <iostream>
#include <string>
using namespace std;

class Course {
    string title;
    int credits;
public:
    Course(string t, int c = 4) : title(t), credits(c) {}
    void show() const { cout << title << " (" << credits << " credits)"; }
};

int main() {
    Course c("C++ Mastery");
    c.show();
    return 0;
}""",
      expectedOutput = "C++ Mastery (4 credits)",
      lineByLineExplanation = listOf(
        CppLineExplanation("Course(string t, int c = 4) : title(t), credits(c) {}", "Initializes title and credits immediately on creation."),
        CppLineExplanation("Course c(\"C++ Mastery\");", "Invokes constructor with default credits = 4.")
      ),
      realWorldApplications = listOf(
        "Opening a file or acquiring a mutex lock immediately in constructor (RAII)",
        "Validating invariants before an object can exist"
      ),
      commonErrors = listOf(
        "Writing `void Course()` — constructors must have NO return type.",
        "Losing the compiler-generated default constructor after adding a parameterized one without `= default`."
      ),
      practiceQuestions = listOf(
        "Add both a default constructor and a 2-arg constructor to a `Point` class.",
        "Write a copy constructor that logs when an object is copied."
      ),
      mcq = CppLessonMcq(
        question = "What return type does a C++ constructor have?",
        options = listOf("void", "int", "No return type at all", "Class*"),
        correctIndex = 2,
        explanation = "Constructors never declare a return type—not even `void`."
      )
    ),
    CppLesson(
      id = "cpp_i_20",
      number = 20,
      level = CppLevel.INTERMEDIATE,
      topicName = "Destructors",
      introduction = "Just as constructors acquire resources, destructors guarantee automatic cleanup when objects leave scope.",
      definition = "A destructor (`~ClassName()`) is a special member function invoked automatically when an object goes out of scope or is deleted, used to release heap memory, files, or sockets.",
      detailedExplanation = "This automatic cleanup pattern is called RAII (Resource Acquisition Is Initialization)—one of C++'s greatest strengths. A class can have only ONE destructor, taking zero parameters. In base classes with virtual methods, always declare the destructor `virtual`.",
      importantPoints = listOf(
        "Prefixed with tilde `~`: `~MyClass() { ... }`.",
        "Takes NO arguments and cannot be overloaded.",
        "Automatically runs in reverse order of construction when scope exits."
      ),
      syntax = """class Buffer {
    int* data;
public:
    Buffer(int n) { data = new int[n]; }
    ~Buffer() { delete[] data; }
};""",
      exampleSummary = "Demonstrate constructor and destructor lifecycle automatically running on scope exit.",
      workingProgram = """#include <iostream>
using namespace std;

class ScopeGuard {
public:
    ScopeGuard() { cout << "Acquired\n"; }
    ~ScopeGuard() { cout << "Released"; }
};

int main() {
    {
        ScopeGuard g;
        cout << "Working\n";
    }
    return 0;
}""",
      expectedOutput = "Acquired\nWorking\nReleased",
      lineByLineExplanation = listOf(
        CppLineExplanation("ScopeGuard g;", "Calls constructor -> prints Acquired."),
        CppLineExplanation("}", "Inner block ends -> ~ScopeGuard() runs automatically -> prints Released.")
      ),
      realWorldApplications = listOf(
        "Automatic file closing (`ifstream`), mutex unlocking (`lock_guard`), and `unique_ptr`",
        "Preventing memory/handle leaks even if exceptions occur"
      ),
      commonErrors = listOf(
        "Forgetting `virtual ~Base()` on polymorphic base classes.",
        "Trying to pass parameters to a destructor."
      ),
      practiceQuestions = listOf(
        "Create a `DynamicArray` wrapper whose destructor calls `delete[]`.",
        "Observe destructor order by creating two objects inside `main()`."
      ),
      mcq = CppLessonMcq(
        question = "How many destructors can a single C++ class have?",
        options = listOf("Unlimited", "Two", "Exactly one (with no parameters)", "Depends on constructors"),
        correctIndex = 2,
        explanation = "Destructors take no parameters and cannot be overloaded, so a class has at most one."
      )
    ),
    CppLesson(
      id = "cpp_i_21",
      number = 21,
      level = CppLevel.INTERMEDIATE,
      topicName = "Access Specifiers",
      introduction = "Protecting internal class invariants while exposing clean public APIs relies on access control.",
      definition = "Access specifiers (`public`, `private`, `protected`) control which code can read or call a class's members.",
      detailedExplanation = "`public` members are reachable from anywhere. `private` members are visible only inside the same class (and its `friend`s). `protected` members are hidden from outside code but accessible to derived subclasses.",
      importantPoints = listOf(
        "`public`: Accessible everywhere.",
        "`private`: Accessible only inside the class itself.",
        "`protected`: Accessible inside the class and its subclasses."
      ),
      syntax = """class Account {
private:
    int pin;
protected:
    double balance;
public:
    void showBalance();
};""",
      exampleSummary = "Use private data with protected inheritance helper and public API.",
      workingProgram = """#include <iostream>
using namespace std;

class Device {
private:
    int secretSerial = 999;
protected:
    string model = "PB-1";
public:
    void info() const { cout << "Model: " << model << ", Serial: " << secretSerial; }
};

int main() {
    Device d;
    d.info();
    return 0;
}""",
      expectedOutput = "Model: PB-1, Serial: 999",
      lineByLineExplanation = listOf(
        CppLineExplanation("private: int secretSerial = 999;", "Hidden from external code and subclasses."),
        CppLineExplanation("public: void info() const", "Public method safely reads both protected and private fields.")
      ),
      realWorldApplications = listOf(
        "Hiding encryption keys or internal caches inside library classes",
        "Exposing protected extension hooks for subclasses"
      ),
      commonErrors = listOf(
        "Trying to read `d.secretSerial` from `main()` (compile error).",
        "Making all fields `public` and losing encapsulation."
      ),
      practiceQuestions = listOf(
        "Create a `PasswordBox` with private password and public `verify(string)`.",
        "Inherit a `Smartphone` subclass that prints protected `model`."
      ),
      mcq = CppLessonMcq(
        question = "Which access specifier allows derived classes (subclasses) to access a member while blocking unrelated external code?",
        options = listOf("public", "private", "protected", "friend"),
        correctIndex = 2,
        explanation = "`protected` grants access to the class itself and subclasses while blocking outside callers."
      )
    ),
    CppLesson(
      id = "cpp_i_22",
      number = 22,
      level = CppLevel.INTERMEDIATE,
      topicName = "Static Members",
      introduction = "Some data—like total objects created or shared configuration—belongs to the entire class rather than one object.",
      definition = "`static` class members (variables or functions) are shared across all instances of a class and exist independently of any single object.",
      detailedExplanation = "Since C++17, `inline static int count = 0;` lets you initialize static members right inside the class! Static member functions have no `this` pointer and can be called directly as `ClassName::method()`.",
      importantPoints = listOf(
        "One shared copy across all objects of the class.",
        "Static functions can only access static members (no `this` pointer).",
        "Called using scope resolution: `Counter::getTotal()`."
      ),
      syntax = """class User {
public:
    inline static int count = 0;
    User() { count++; }
};""",
      exampleSummary = "Count total instantiated objects using inline static member.",
      workingProgram = """#include <iostream>
using namespace std;

class Student {
public:
    inline static int totalCount = 0;
    Student() { totalCount++; }
    static int getTotal() { return totalCount; }
};

int main() {
    Student a, b, c;
    cout << "Total Students: " << Student::getTotal();
    return 0;
}""",
      expectedOutput = "Total Students: 3",
      lineByLineExplanation = listOf(
        CppLineExplanation("inline static int totalCount = 0;", "Single counter shared by all Student objects."),
        CppLineExplanation("Student::getTotal()", "Invoked directly on class name without needing an object.")
      ),
      realWorldApplications = listOf(
        "Auto-incrementing IDs, Singleton instances, and connection pools",
        "Global utility factory methods"
      ),
      commonErrors = listOf(
        "Trying to read non-static instance members inside a `static` method.",
        "Forgetting `inline` or out-of-class definition for static data members."
      ),
      practiceQuestions = listOf(
        "Build an `Invoice` class whose static counter assigns each invoice a unique ID.",
        "Decrement the static counter inside the destructor."
      ),
      mcq = CppLessonMcq(
        question = "Why can't a `static` member function access normal non-static instance variables?",
        options = listOf("Static functions are private", "Static functions have no `this` pointer to a specific object", "Static functions run at compile time only", "C++ blocks all functions"),
        correctIndex = 1,
        explanation = "Static functions belong to the class itself rather than any object instance, so they lack a `this` pointer."
      )
    ),
    CppLesson(
      id = "cpp_i_23",
      number = 23,
      level = CppLevel.INTERMEDIATE,
      topicName = "Friend Functions",
      introduction = "Occasionally an external helper—like `operator<<` for printing or a tightly coupled bridge—needs direct access to private fields.",
      definition = "A `friend` function (or `friend class`) is an external entity explicitly granted access to a class's `private` and `protected` members.",
      detailedExplanation = "Declare `friend ReturnType func(...);` inside the class body. Friendship is granted (not taken), is not inherited by subclasses, and is one-way (`A` befriending `B` does not make `B` a friend of `A`).",
      importantPoints = listOf(
        "A `friend` function is NOT a member function of the class.",
        "Useful for operator overloading (`friend ostream& operator<<(...)`).",
        "Use sparingly so encapsulation remains clean."
      ),
      syntax = """class Box {
    int width;
    friend void printWidth(const Box& b);
};""",
      exampleSummary = "Use a friend function to inspect a private vault secret.",
      workingProgram = """#include <iostream>
using namespace std;

class Box {
private:
    int volume;
public:
    Box(int v) : volume(v) {}
    friend void auditBox(const Box& b);
};

void auditBox(const Box& b) {
    cout << "Box Volume: " << b.volume;
}

int main() {
    Box b(120);
    auditBox(b);
    return 0;
}""",
      expectedOutput = "Box Volume: 120",
      lineByLineExplanation = listOf(
        CppLineExplanation("friend void auditBox(const Box& b);", "Allows auditBox to read private `volume`."),
        CppLineExplanation("auditBox(b);", "Called as a regular standalone function, not `b.auditBox()`.")
      ),
      realWorldApplications = listOf(
        "Overloading `operator<<` so `cout << myObj;` works cleanly",
        "Unit test fixtures inspecting internal class invariants"
      ),
      commonErrors = listOf(
        "Calling a friend function with dot notation (`b.auditBox()`).",
        "Assuming friendship is mutual or inherited automatically."
      ),
      practiceQuestions = listOf(
        "Write a `friend` function `sumWidths(Box a, Box b)` adding private widths of two boxes.",
        "Overload `<<` as a `friend` function for a `Point` class."
      ),
      mcq = CppLessonMcq(
        question = "Which statement accurately describes a C++ `friend` function?",
        options = listOf("It becomes a member function called via dot `.`", "It is inherited by child classes", "It is a non-member function granted access to private/protected members", "It overrides virtual methods"),
        correctIndex = 2,
        explanation = "A `friend` function remains a non-member function but is permitted to access private and protected fields."
      )
    )
  )
}
