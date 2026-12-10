package com.example.data

import com.example.model.CppLesson
import com.example.model.CppLessonMcq
import com.example.model.CppLevel
import com.example.model.CppLineExplanation

object CppLessonsBeginnerData {

  val lessons: List<CppLesson> = listOf(
    CppLesson(
      id = "cpp_b_01",
      number = 1,
      level = CppLevel.BEGINNER,
      topicName = "Introduction to C++",
      introduction = "C++ is one of the world's fastest and most versatile programming languages, powering game engines, operating systems, browsers, and trading systems.",
      definition = "C++ is a general-purpose, compiled, statically typed, multi-paradigm programming language developed as an extension of C with Object-Oriented and generic features.",
      detailedExplanation = "When computers run code, languages closer to hardware execute much faster. C++ lets you write clean, structured, object-oriented code while still compiling directly down to native machine instructions. Unlike interpreted languages, a C++ compiler checks types before your program ever runs.",
      importantPoints = listOf(
        "C++ supports Procedural, Object-Oriented (OOP), and Generic programming.",
        "Code is compiled directly into native machine code for high speed.",
        "Every C++ program starts execution inside the main() function.",
        "Statements in C++ end with a semicolon (;)."
      ),
      syntax = """#include <iostream>
using namespace std;

int main() {
    // Program statements
    return 0;
}""",
      exampleSummary = "Print a greeting to the console using cout.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    cout << "Welcome to Pbrain C++";
    return 0;
}""",
      expectedOutput = "Welcome to Pbrain C++",
      lineByLineExplanation = listOf(
        CppLineExplanation("#include <iostream>", "Includes the standard input-output stream header so cout works."),
        CppLineExplanation("using namespace std;", "Allows writing cout directly instead of std::cout."),
        CppLineExplanation("int main() {", "Defines the entry point function where program execution begins."),
        CppLineExplanation("cout << \"Welcome to Pbrain C++\";", "Sends the text string to standard console output."),
        CppLineExplanation("return 0;", "Signals to the operating system that the program finished successfully.")
      ),
      realWorldApplications = listOf(
        "Unreal Engine and AAA 3D game development",
        "Chrome and Firefox browser rendering engines",
        "High-frequency financial trading platforms"
      ),
      commonErrors = listOf(
        "Forgetting the semicolon (;) at the end of cout statements.",
        "Misspelling main() as Main() or omitting return type int.",
        "Missing #include <iostream> when using cout or cin."
      ),
      practiceQuestions = listOf(
        "Modify the program to print your name and learning goal on two lines.",
        "Print a 3-line welcome banner using cout."
      ),
      mcq = CppLessonMcq(
        question = "Where does execution always start in a standard C++ program?",
        options = listOf("start()", "main()", "init()", "program()"),
        correctIndex = 1,
        explanation = "Every hosted C++ program begins execution at the int main() function."
      )
    ),
    CppLesson(
      id = "cpp_b_02",
      number = 2,
      level = CppLevel.BEGINNER,
      topicName = "History of C++",
      introduction = "Understanding the history of C++ shows why it combines C's raw hardware speed with modern high-level design.",
      definition = "C++ was created by Bjarne Stroustrup at Bell Labs starting in 1979 as 'C with Classes' and renamed C++ in 1983 before its first commercial release in 1985.",
      detailedExplanation = "Bjarne Stroustrup admired how Simula organized large software using classes, yet found Simula too slow for systems work. He added classes, type checking, and inline functions to C. In 1983 the name changed to C++ (using C's ++ increment operator to mean 'one step beyond C'). Major ISO standards (C++98, C++11, C++17, C++20, C++23, C++26) keep C++ modern.",
      importantPoints = listOf(
        "1979: Bjarne Stroustrup starts 'C with Classes' at Bell Labs.",
        "1983: Renamed to C++ with virtual functions and operator overloading.",
        "1985: First commercial compiler (Cfront) and book published.",
        "C++11 launched Modern C++ with lambdas, auto, and smart pointers."
      ),
      syntax = """// C-style plus C++ STL (C++98 to C++23)
#include <iostream>
#include <vector>
using namespace std;""",
      exampleSummary = "Print key historical C++ milestones using modern C++11 range loops.",
      workingProgram = """#include <iostream>
#include <vector>
using namespace std;

int main() {
    vector<int> years = {1979, 1983, 1985, 1998, 2011, 2020, 2023};
    cout << "Key C++ Milestones: ";
    for (int y : years) {
        cout << y << " ";
    }
    return 0;
}""",
      expectedOutput = "Key C++ Milestones: 1979 1983 1985 1998 2011 2020 2023 ",
      lineByLineExplanation = listOf(
        CppLineExplanation("#include <vector>", "Imports the STL dynamic array container introduced in C++98."),
        CppLineExplanation("vector<int> years = {...};", "Uses C++11 uniform initializer list syntax."),
        CppLineExplanation("for (int y : years)", "Uses C++11 range-based for loop to iterate cleanly.")
      ),
      realWorldApplications = listOf(
        "Maintaining legacy C/C++ OS kernels alongside modern C++20 microservices",
        "Cross-version library portability across GCC, Clang, and MSVC"
      ),
      commonErrors = listOf(
        "Confusing C++ creation year (1979) with its rename (1983) or first release (1985).",
        "Compiling C++11/C++20 features with outdated compiler flags."
      ),
      practiceQuestions = listOf(
        "Add 2026 to the milestones vector and print the total count of milestones.",
        "Print a message naming Bjarne Stroustrup and Bell Labs."
      ),
      mcq = CppLessonMcq(
        question = "Who created C++ at Bell Laboratories?",
        options = listOf("Dennis Ritchie", "Bjarne Stroustrup", "James Gosling", "Guido van Rossum"),
        correctIndex = 1,
        explanation = "Bjarne Stroustrup created C++ starting in 1979 as 'C with Classes' at Bell Labs."
      )
    ),
    CppLesson(
      id = "cpp_b_03",
      number = 3,
      level = CppLevel.BEGINNER,
      topicName = "Features of C++",
      introduction = "C++ stands out because it bridges low-level hardware performance and high-level software engineering.",
      definition = "Key features of C++ include Object-Oriented Programming, high speed, machine independence, rich standard libraries (STL), strong type safety, and direct memory control.",
      detailedExplanation = "Unlike languages that force a single style or run inside heavy virtual machines, C++ compiles straight to machine code, gives deterministic resource cleanup (RAII), and offers templates so generic containers run as fast as hand-written code.",
      importantPoints = listOf(
        "Compiled & Fast: Zero interpreter overhead.",
        "Object-Oriented: Supports classes, inheritance, encapsulation, and polymorphism.",
        "Case-Sensitive: 'score' and 'Score' are treated as completely different names.",
        "Extensible STL: Rich algorithms, vectors, maps, and smart pointers built in."
      ),
      syntax = """#include <iostream>
#include <algorithm>
#include <vector>
using namespace std;""",
      exampleSummary = "Demonstrate C++ STL sorting and object encapsulation together.",
      workingProgram = """#include <iostream>
#include <vector>
#include <algorithm>
using namespace std;

int main() {
    vector<int> scores = {40, 10, 95, 70};
    sort(scores.begin(), scores.end());
    cout << "Highest Score: " << scores.back();
    return 0;
}""",
      expectedOutput = "Highest Score: 95",
      lineByLineExplanation = listOf(
        CppLineExplanation("#include <algorithm>", "Includes built-in high-speed algorithms like sort()."),
        CppLineExplanation("sort(scores.begin(), scores.end());", "Sorts the vector in O(N log N) time."),
        CppLineExplanation("scores.back()", "Safely reads the last (largest) element in the sorted vector.")
      ),
      realWorldApplications = listOf(
        "High-speed sorting and indexing inside SQL database engines",
        "Real-time physics calculations in robotics and games"
      ),
      commonErrors = listOf(
        "Forgetting #include <algorithm> before calling sort().",
        "Writing uppercase Cout instead of lowercase cout (C++ is case-sensitive)."
      ),
      practiceQuestions = listOf(
        "Print the lowest score using scores.front().",
        "Sort 5 numbers and print all of them in ascending order."
      ),
      mcq = CppLessonMcq(
        question = "Which feature describes why C++ allows writing both low-level pointers and high-level classes?",
        options = listOf("Interpreted typing", "Mid-level multi-paradigm design", "Garbage collection", "Dynamic scripting"),
        correctIndex = 1,
        explanation = "C++ is a mid-level, multi-paradigm language supporting both hardware-level pointers and OOP/generic abstractions."
      )
    ),
    CppLesson(
      id = "cpp_b_04",
      number = 4,
      level = CppLevel.BEGINNER,
      topicName = "Structure of C++ Program",
      introduction = "Every readable C++ file follows a clean, predictable top-to-bottom structure.",
      definition = "The structure of a C++ program consists of Documentation (comments), Preprocessor Directives (#include), Namespace declaration, Global declarations/functions, and the main() function.",
      detailedExplanation = "When the compiler reads your .cpp file, the preprocessor first expands #include headers, then declarations become visible to main(), and finally statements inside main() execute sequentially inside curly braces { }.",
      importantPoints = listOf(
        "Preprocessor directives start with # (no semicolon at the end).",
        "Single-line comments use // and multi-line comments use /* ... */.",
        "Braces { } define code blocks and scope.",
        "return 0; exits main() with success status 0."
      ),
      syntax = """// 1. Documentation
#include <iostream>     // 2. Preprocessor header
using namespace std;    // 3. Namespace

int helper() { return 10; } // 4. Helper function

int main() {            // 5. Entry point
    cout << helper();
    return 0;
}""",
      exampleSummary = "Show all structural sections of a clean C++ file.",
      workingProgram = """// Structure of a C++ Program
#include <iostream>
using namespace std;

int getVersion() {
    return 14;
}

int main() {
    /* Print compiler standard info */
    cout << "GCC C++ Ready! Version Code: " << getVersion();
    return 0;
}""",
      expectedOutput = "GCC C++ Ready! Version Code: 14",
      lineByLineExplanation = listOf(
        CppLineExplanation("// Structure of a C++ Program", "Ignored by the compiler; documents the file for humans."),
        CppLineExplanation("#include <iostream>", "Preprocessor directive loading console I/O streams."),
        CppLineExplanation("int getVersion() { return 14; }", "User-defined function declared before main()."),
        CppLineExplanation("int main() { ... }", "Required entry point calling getVersion() and printing its result.")
      ),
      realWorldApplications = listOf(
        "Organizing multi-file firmware and enterprise C++ services",
        "Separating reusable functions from the application entry point"
      ),
      commonErrors = listOf(
        "Putting a semicolon after #include <iostream>; which causes syntax errors.",
        "Closing main() with missing or mismatched curly braces }."
      ),
      practiceQuestions = listOf(
        "Add a second helper function printHeader() and call it from main().",
        "Write both a // comment and a /* ... */ comment in your program."
      ),
      mcq = CppLessonMcq(
        question = "Which symbol begins a preprocessor directive in C++?",
        options = listOf("$", "#", "@", "&"),
        correctIndex = 1,
        explanation = "Preprocessor directives such as #include and #define always start with the # symbol."
      )
    ),
    CppLesson(
      id = "cpp_b_05",
      number = 5,
      level = CppLevel.BEGINNER,
      topicName = "First C++ Program",
      introduction = "Writing your first Hello World program verifies that your C++ compiler and standard library work end-to-end.",
      definition = "A First C++ Program uses #include <iostream>, int main(), and the insertion operator << with cout (or \\n / endl) to display output on screen.",
      detailedExplanation = "cout stands for 'character output' stream. You chain values into cout using <<. Using '\\n' moves to a new line cleanly and is faster than endl because endl also flushes the output buffer.",
      importantPoints = listOf(
        "Use << (insertion operator) to send text or numbers to cout.",
        "String literals must be enclosed in double quotes \"...\".",
        "Use \\n inside strings to insert a newline."
      ),
      syntax = """cout << "First Line\n" << "Second Line";""",
      exampleSummary = "Print a formatted two-line welcome message.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    cout << "Hello, World!\n";
    cout << "I am learning C++ with Pbrain.";
    return 0;
}""",
      expectedOutput = "Hello, World!\nI am learning C++ with Pbrain.",
      lineByLineExplanation = listOf(
        CppLineExplanation("cout << \"Hello, World!\\n\";", "Prints Hello, World! followed by a newline."),
        CppLineExplanation("cout << \"I am learning C++ with Pbrain.\";", "Prints the second sentence on the next line."),
        CppLineExplanation("return 0;", "Returns exit code 0 indicating zero errors.")
      ),
      realWorldApplications = listOf(
        "Command-line tools, build scripts, and diagnostic logging",
        "Verifying embedded and cross-compiler toolchains"
      ),
      commonErrors = listOf(
        "Using single quotes 'Hello' instead of double quotes \"Hello\" for strings.",
        "Reversing << to >> with cout."
      ),
      practiceQuestions = listOf(
        "Chain three items in a single cout statement using <<.",
        "Print a small box made of * characters using cout."
      ),
      mcq = CppLessonMcq(
        question = "Which operator is used with cout to print output in C++?",
        options = listOf(">>", "<<", "==", "::"),
        correctIndex = 1,
        explanation = "The stream insertion operator << sends output data to cout."
      )
    ),
    CppLesson(
      id = "cpp_b_06",
      number = 6,
      level = CppLevel.BEGINNER,
      topicName = "Variables",
      introduction = "Programs need named containers in memory to store and update values as they run.",
      definition = "A variable is a named location in computer memory whose stored value can change during program execution.",
      detailedExplanation = "Because C++ is statically typed, you must declare a variable's data type (such as int, double, char, or string) before using it. Giving variables initial values when declaring them prevents garbage values.",
      importantPoints = listOf(
        "Declaration format: type variableName = initialValue;",
        "Variable values can be reassigned later using =.",
        "Use meaningful camelCase names like studentAge or totalScore."
      ),
      syntax = """int age = 20;
double price = 99.5;
age = 21; // updated value""",
      exampleSummary = "Declare, initialize, and update integer and double variables.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int level = 1;
    double xp = 150.5;
    level = level + 1;
    cout << "Level: " << level << ", XP: " << xp;
    return 0;
}""",
      expectedOutput = "Level: 2, XP: 150.5",
      lineByLineExplanation = listOf(
        CppLineExplanation("int level = 1;", "Allocates an integer variable named level initialized to 1."),
        CppLineExplanation("double xp = 150.5;", "Stores a decimal floating-point value in xp."),
        CppLineExplanation("level = level + 1;", "Reads level (1), adds 1, and stores 2 back into level."),
        CppLineExplanation("cout << ...", "Prints the updated level and xp.")
      ),
      realWorldApplications = listOf(
        "Tracking player health, scores, and timers in video games",
        "Storing sensor readings and counters in IoT devices"
      ),
      commonErrors = listOf(
        "Using an uninitialized local int variable, which contains unpredictable garbage.",
        "Trying to store text inside an int variable."
      ),
      practiceQuestions = listOf(
        "Create three variables: age, height, and grade, and print them cleanly.",
        "Swap the values of two integer variables using a temporary variable."
      ),
      mcq = CppLessonMcq(
        question = "What happens if you read an uninitialized local variable inside main() in C++?",
        options = listOf("It is always 0", "It holds an indeterminate garbage value", "It causes a syntax error always", "It equals -1"),
        correctIndex = 1,
        explanation = "Local primitive variables without initialization hold whatever old bits remain in that stack memory."
      )
    ),
    CppLesson(
      id = "cpp_b_07",
      number = 7,
      level = CppLevel.BEGINNER,
      topicName = "Constants",
      introduction = "Some values—like pi, tax rates, or maximum limits—should never be altered accidentally once set.",
      definition = "A constant in C++ is a fixed value whose data cannot be modified after initialization, defined using const, constexpr, or #define.",
      detailedExplanation = "Using const protects invariants at compile time: if any line attempts to overwrite a const variable, the compiler stops immediately with an error. Prefer const or constexpr over #define macros in modern C++ because they obey scope and type rules.",
      importantPoints = listOf(
        "const variables must be initialized at declaration.",
        "constexpr guarantees evaluation at compile time for extra speed.",
        "Attempting to reassign a const variable causes a compilation error."
      ),
      syntax = """const double PI = 3.14159;
constexpr int MAX_USERS = 100;""",
      exampleSummary = "Calculate circle circumference using a const PI value.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    const double PI = 3.14159;
    double radius = 5.0;
    double circumference = 2 * PI * radius;
    cout << "Circumference: " << circumference;
    return 0;
}""",
      expectedOutput = "Circumference: 31.4159",
      lineByLineExplanation = listOf(
        CppLineExplanation("const double PI = 3.14159;", "Locks PI so no code can overwrite it."),
        CppLineExplanation("double radius = 5.0;", "Mutable variable storing radius."),
        CppLineExplanation("double circumference = 2 * PI * radius;", "Computes 2 * 3.14159 * 5.0 = 31.4159.")
      ),
      realWorldApplications = listOf(
        "Physics constants (gravity, speed of light) in simulations",
        "Fixed configuration buffer sizes in networking code"
      ),
      commonErrors = listOf(
        "Declaring `const int x;` without assigning an initial value.",
        "Trying to modify a const variable later (`PI = 3.14;`)."
      ),
      practiceQuestions = listOf(
        "Define a const tax rate of 0.18 and calculate final price for an item costing 500.",
        "Verify what compiler error appears if you try reassigning a const variable."
      ),
      mcq = CppLessonMcq(
        question = "Which keyword makes a variable immutable and checks it at compile time?",
        options = listOf("static", "const", "mutable", "extern"),
        correctIndex = 1,
        explanation = "const prevents any modification to the variable after initialization."
      )
    ),
    CppLesson(
      id = "cpp_b_08",
      number = 8,
      level = CppLevel.BEGINNER,
      topicName = "Data Types",
      introduction = "Data types tell the C++ compiler how much memory to reserve and what operations are allowed on a value.",
      definition = "Data types classify values into fundamental types such as int (whole numbers), float/double (decimals), char (single characters), bool (true/false), and string (text).",
      detailedExplanation = "Choosing the right type saves memory and preserves accuracy. Use int for whole counts (typically 4 bytes), double for precise decimals (8 bytes, ~15 digits), char for single symbols ('A'), and bool for conditions (1 or 0). Use sizeof() to check exact byte size on your platform.",
      importantPoints = listOf(
        "int: 4 bytes (whole numbers like -42, 100).",
        "double: 8 bytes (high-precision decimals; preferred over float).",
        "char: 1 byte (single character enclosed in single quotes 'A').",
        "bool: 1 byte (true = 1, false = 0)."
      ),
      syntax = """int count = 42;
double gpa = 9.4;
char grade = 'A';
bool passed = true;
string name = "Pbrain";""",
      exampleSummary = "Display multiple primitive types and their memory sizes using sizeof().",
      workingProgram = """#include <iostream>
#include <string>
using namespace std;

int main() {
    int age = 19;
    double score = 94.75;
    char grade = 'A';
    bool active = true;
    string course = "C++";
    cout << course << " | Grade: " << grade << " | Score: " << score << " | int bytes: " << sizeof(age);
    return 0;
}""",
      expectedOutput = "C++ | Grade: A | Score: 94.75 | int bytes: 4",
      lineByLineExplanation = listOf(
        CppLineExplanation("#include <string>", "Provides the std::string text class."),
        CppLineExplanation("char grade = 'A';", "Stores single ASCII character 'A' using single quotes."),
        CppLineExplanation("sizeof(age)", "Returns the memory footprint of int in bytes (4 on 64-bit GCC).")
      ),
      realWorldApplications = listOf(
        "Optimizing memory usage in mobile games and embedded microcontrollers",
        "Representing financial balances safely with appropriate numeric ranges"
      ),
      commonErrors = listOf(
        "Using double quotes for a char (`char c = \"A\";` instead of `'A'`).",
        "Expecting integer division `5 / 2` to produce `2.5` instead of `2`."
      ),
      practiceQuestions = listOf(
        "Print sizeof(double), sizeof(char), and sizeof(bool).",
        "Divide 5.0 by 2.0 using double and compare with 5 / 2."
      ),
      mcq = CppLessonMcq(
        question = "Which data type has higher decimal precision in C++?",
        options = listOf("float", "double", "char", "bool"),
        correctIndex = 1,
        explanation = "double uses 8 bytes (64-bit IEEE 754) providing ~15 decimal digits of precision vs ~7 for float."
      )
    ),
    CppLesson(
      id = "cpp_b_09",
      number = 9,
      level = CppLevel.BEGINNER,
      topicName = "Keywords",
      introduction = "Every programming language reserves a core vocabulary of words that have special meaning to the compiler.",
      definition = "Keywords are reserved words predefined by the C++ language specification (such as int, return, if, class, while, const) that cannot be used as variable or function names.",
      detailedExplanation = "Modern C++ defines over 90 keywords including control flow keywords (if, else, switch, for, while, break, continue), type keywords (int, double, void, auto, bool), and OOP keywords (class, public, private, virtual, override).",
      importantPoints = listOf(
        "Keywords are always written in lowercase.",
        "You cannot name a variable `return`, `class`, `int`, or `while`.",
        "C++11 added keywords like auto, constexpr, nullptr, and override."
      ),
      syntax = """auto rate = 4.5;     // auto, return, const are keywords
const int MAX = 10;""",
      exampleSummary = "Use auto, const, bool, and if keywords in a short check.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    const int passMark = 40;
    auto studentScore = 82;
    bool passed = (studentScore >= passMark);
    if (passed) {
        cout << "Passed with " << studentScore;
    }
    return 0;
}""",
      expectedOutput = "Passed with 82",
      lineByLineExplanation = listOf(
        CppLineExplanation("const int passMark = 40;", "const and int are reserved keywords."),
        CppLineExplanation("auto studentScore = 82;", "auto deduces the int type automatically."),
        CppLineExplanation("if (passed)", "if is a conditional control-flow keyword.")
      ),
      realWorldApplications = listOf(
        "Compiler lexers and syntax highlighters recognize keywords immediately",
        "Readable, standardized code structure across teams"
      ),
      commonErrors = listOf(
        "Naming variables after keywords like `int class = 5;` or `int new = 1;`.",
        "Capitalizing keywords like `Return 0;` or `Int x = 1;`."
      ),
      practiceQuestions = listOf(
        "List 10 keywords you have already used in C++.",
        "Try replacing `int` with `auto` for three different literal values."
      ),
      mcq = CppLessonMcq(
        question = "Which of the following is NOT a valid variable name because it is a C++ keyword?",
        options = listOf("totalScore", "student_1", "virtual", "_count"),
        correctIndex = 2,
        explanation = "`virtual` is a reserved C++ keyword used for runtime polymorphism."
      )
    ),
    CppLesson(
      id = "cpp_b_10",
      number = 10,
      level = CppLevel.BEGINNER,
      topicName = "Identifiers",
      introduction = "Clean naming turns confusing code into self-documenting engineering.",
      definition = "An identifier is the user-defined name given to variables, functions, classes, arrays, or namespaces in C++.",
      detailedExplanation = "C++ enforces strict rules for valid identifiers: they can only contain letters (A-Z, a-z), digits (0-9), and underscores (_), must start with a letter or underscore (never a digit), cannot contain spaces, and cannot match any reserved keyword.",
      importantPoints = listOf(
        "Must begin with a letter (a-z, A-Z) or underscore (_).",
        "Cannot start with a digit (e.g., `1score` is invalid; `score1` is valid).",
        "No spaces or special symbols like @, -, or $ allowed.",
        "Case-sensitive: `total` and `TOTAL` are distinct identifiers."
      ),
      syntax = """int userAge = 21;      // Valid camelCase
int _buffer_size = 64; // Valid underscore prefix
// int 2fast = 10;     // INVALID: starts with digit""",
      exampleSummary = "Use clean, descriptive identifiers to compute rectangular area.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int boxWidth = 12;
    int boxHeight = 8;
    int totalArea = boxWidth * boxHeight;
    cout << "Box Area: " << totalArea;
    return 0;
}""",
      expectedOutput = "Box Area: 96",
      lineByLineExplanation = listOf(
        CppLineExplanation("int boxWidth = 12;", "camelCase identifier clearly describes width."),
        CppLineExplanation("int boxHeight = 8;", "Matches naming convention consistently."),
        CppLineExplanation("int totalArea = boxWidth * boxHeight;", "Self-explanatory formula without extra comments.")
      ),
      realWorldApplications = listOf(
        "Production style guides (Google C++ Style Guide) enforce consistent identifier naming",
        "Large team codebases rely on descriptive identifiers for maintainability"
      ),
      commonErrors = listOf(
        "Putting hyphens or spaces inside names like `my-var` or `my var`.",
        "Starting a name with a number such as `1stNumber`."
      ),
      practiceQuestions = listOf(
        "Identify which are valid: `_temp`, `99bottles`, `max_limit`, `user@name`.",
        "Write a program calculating simple interest using clear identifiers."
      ),
      mcq = CppLessonMcq(
        question = "Which identifier below is VALID in C++?",
        options = listOf("2nd_value", "student name", "total_marks_1", "double"),
        correctIndex = 2,
        explanation = "`total_marks_1` starts with a letter and uses only letters, underscores, and digits."
      )
    ),
    CppLesson(
      id = "cpp_b_11",
      number = 11,
      level = CppLevel.BEGINNER,
      topicName = "Input and Output",
      introduction = "Interactive programs read input from users or files and display meaningful responses back.",
      definition = "C++ performs console output using cout (with <<) and console input using cin (with >>), both defined in <iostream>.",
      detailedExplanation = "The extraction operator >> reads whitespace-separated tokens into variables (`cin >> a >> b;`). When reading a full line of text that includes spaces, use `getline(cin, str)` instead of `cin >> str`, because `>>` stops at the first space.",
      importantPoints = listOf(
        "cout << value prints data to standard output.",
        "cin >> variable reads whitespace-separated input into a variable.",
        "Chain multiple inputs cleanly: `cin >> x >> y;`.",
        "Use `getline(cin, fullName)` to read text containing spaces."
      ),
      syntax = """int x, y;
cin >> x >> y;
cout << "Sum = " << (x + y);""",
      exampleSummary = "Read two integers from stdin using cin and display their sum.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int a, b;
    cin >> a >> b;
    cout << "Sum: " << (a + b);
    return 0;
}""",
      expectedOutput = "Sum: 25",
      sampleStdin = "10 15",
      lineByLineExplanation = listOf(
        CppLineExplanation("int a, b;", "Declares two integer variables to store user input."),
        CppLineExplanation("cin >> a >> b;", "Reads first token into a (10) and second into b (15)."),
        CppLineExplanation("cout << \"Sum: \" << (a + b);", "Prints Sum: 25.")
      ),
      realWorldApplications = listOf(
        "Competitive programming stdin/stdout judges (Codeforces, LeetCode, Judge0)",
        "Interactive CLI wizards and terminal utilities"
      ),
      commonErrors = listOf(
        "Using << with cin instead of >>.",
        "Using cin >> before getline without clearing leftover newline via cin.ignore()."
      ),
      practiceQuestions = listOf(
        "Read a student's roll number and score from cin and print both.",
        "Read a full sentence with getline(cin, text) and display it."
      ),
      mcq = CppLessonMcq(
        question = "Which operator is paired with cin to extract input from the keyboard?",
        options = listOf("<<", ">>", "->", "::"),
        correctIndex = 1,
        explanation = "cin uses the stream extraction operator >> to read input into variables."
      )
    ),
    CppLesson(
      id = "cpp_b_12",
      number = 12,
      level = CppLevel.BEGINNER,
      topicName = "Operators",
      introduction = "Operators are symbols that tell C++ to perform mathematical, logical, comparison, or bitwise actions on values.",
      definition = "An operator is a symbol that operates on one (unary), two (binary), or three (ternary) operands to produce a result.",
      detailedExplanation = "C++ operators fall into major families: Arithmetic (+, -, *, /, %), Relational (==, !=, <, >), Logical (&&, ||, !), Assignment (=, +=), Increment/Decrement (++, --), and Ternary (?:). Knowing operator precedence (e.g., * before +) avoids bugs.",
      importantPoints = listOf(
        "Unary operators act on 1 operand (e.g., ++x, -a, !flag).",
        "Binary operators act on 2 operands (e.g., a + b, x == y).",
        "Ternary operator `? :` acts on 3 operands as a compact if-else.",
        "Use parentheses () whenever precedence might look ambiguous."
      ),
      syntax = """int a = 5;
int b = ++a; // Pre-increment: a becomes 6, b gets 6
int maxVal = (a > 10) ? a : 10;""",
      exampleSummary = "Demonstrate pre-increment and ternary conditional operators.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int a = 5;
    cout << "++a: " << (++a) << "\n";
    int maxVal = (a > 4) ? a : 4;
    cout << "Max: " << maxVal;
    return 0;
}""",
      expectedOutput = "++a: 6\nMax: 6",
      lineByLineExplanation = listOf(
        CppLineExplanation("++a", "Increments a from 5 to 6 before returning 6."),
        CppLineExplanation("(a > 4) ? a : 4", "Ternary operator returns a since 6 > 4 is true.")
      ),
      realWorldApplications = listOf(
        "Evaluating physics formulas and financial expressions",
        "Writing concise guard expressions and flags"
      ),
      commonErrors = listOf(
        "Confusing assignment `=` with equality comparison `==`.",
        "Confusing pre-increment `++a` with post-increment `a++` inside expressions."
      ),
      practiceQuestions = listOf(
        "Print both a++ and ++a starting from a = 10 to see the difference.",
        "Use the ternary operator to print \"Even\" or \"Odd\"."
      ),
      mcq = CppLessonMcq(
        question = "If `int a = 5;`, what does `cout << ++a;` output?",
        options = listOf("5", "6", "4", "0"),
        correctIndex = 1,
        explanation = "Pre-increment ++a increments a first (5 -> 6) and then evaluates to 6."
      )
    ),
    CppLesson(
      id = "cpp_b_13",
      number = 13,
      level = CppLevel.BEGINNER,
      topicName = "Arithmetic Operators",
      introduction = "Arithmetic operators let C++ perform everyday math computations.",
      definition = "C++ provides five core binary arithmetic operators: + (addition), - (subtraction), * (multiplication), / (division), and % (modulus/remainder).",
      detailedExplanation = "Watch closely how `/` behaves: dividing two integers (`7 / 2`) performs integer division and drops the decimal remainder (`3`). To get `3.5`, at least one operand must be a floating-point number (`7.0 / 2`). Modulus `%` only works on integer types.",
      importantPoints = listOf(
        "+ adds, - subtracts, * multiplies.",
        "Integer / Integer truncates toward zero (e.g., 9 / 4 == 2).",
        "% gives the remainder (e.g., 9 % 4 == 1)."
      ),
      syntax = """int sum = a + b;
int rem = a % b;
double exactDiv = static_cast<double>(a) / b;""",
      exampleSummary = "Perform all five arithmetic operations on 17 and 5.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int a = 17, b = 5;
    cout << "Add: " << (a + b) << "\n";
    cout << "Sub: " << (a - b) << "\n";
    cout << "Mul: " << (a * b) << "\n";
    cout << "Int Div: " << (a / b) << "\n";
    cout << "Mod: " << (a % b);
    return 0;
}""",
      expectedOutput = "Add: 22\nSub: 12\nMul: 85\nInt Div: 3\nMod: 2",
      lineByLineExplanation = listOf(
        CppLineExplanation("a / b", "17 / 5 yields integer quotient 3."),
        CppLineExplanation("a % b", "17 % 5 yields remainder 2."),
        CppLineExplanation("a * b", "Multiplies 17 and 5 to get 85.")
      ),
      realWorldApplications = listOf(
        "Extracting digits (`n % 10`) and checking divisibility (`n % 2 == 0`)",
        "Converting total seconds into minutes and seconds"
      ),
      commonErrors = listOf(
        "Dividing by zero (`a / 0`), which causes undefined behavior/crash.",
        "Using `%` on float/double values (compilation error)."
      ),
      practiceQuestions = listOf(
        "Convert 135 seconds into minutes and remaining seconds using `/` and `%`.",
        "Compute the exact floating-point average of 3 integers."
      ),
      mcq = CppLessonMcq(
        question = "What is the result of `17 % 5` in C++?",
        options = listOf("3", "3.4", "2", "5"),
        correctIndex = 2,
        explanation = "17 divided by 5 is 3 with a remainder of 2, so 17 % 5 equals 2."
      )
    ),
    CppLesson(
      id = "cpp_b_14",
      number = 14,
      level = CppLevel.BEGINNER,
      topicName = "Relational Operators",
      introduction = "Programs make decisions by comparing two values to see which is larger or whether they match.",
      definition = "Relational operators compare two values and return a boolean result (true/1 or false/0): ==, !=, >, <, >=, <=.",
      detailedExplanation = "Relational expressions power every if statement and loop condition. Always remember that `==` checks equality whereas `=` assigns a value. Using `boolalpha` with cout prints `true` / `false` instead of `1` / `0`.",
      importantPoints = listOf(
        "== checks equal to; != checks not equal to.",
        "> (greater), < (less), >= (greater or equal), <= (less or equal).",
        "Returns bool: 1 (true) or 0 (false)."
      ),
      syntax = """bool isAdult = (age >= 18);
bool same = (x == y);""",
      exampleSummary = "Compare two integers using relational operators.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int x = 10, y = 20;
    cout << boolalpha;
    cout << "x == y: " << (x == y) << "\n";
    cout << "x != y: " << (x != y) << "\n";
    cout << "x < y: " << (x < y);
    return 0;
}""",
      expectedOutput = "x == y: false\nx != y: true\nx < y: true",
      lineByLineExplanation = listOf(
        CppLineExplanation("cout << boolalpha;", "Formats boolean values as words 'true' and 'false'."),
        CppLineExplanation("(x == y)", "10 equals 20 is false."),
        CppLineExplanation("(x < y)", "10 is less than 20 is true.")
      ),
      realWorldApplications = listOf(
        "Validating password length, age limits, and cart budgets",
        "Sorting and binary search comparisons"
      ),
      commonErrors = listOf(
        "Writing `if (x = 5)` instead of `if (x == 5)`.",
        "Chaining comparisons like `10 < x < 20` instead of `(10 < x && x < 20)`."
      ),
      practiceQuestions = listOf(
        "Compare two user-entered numbers with >= and <=.",
        "Explain why `5 < x < 10` does not mean 'x between 5 and 10' in C++."
      ),
      mcq = CppLessonMcq(
        question = "Which operator checks whether two values are NOT equal in C++?",
        options = listOf("<>", "!=", "=/=", "!=="),
        correctIndex = 1,
        explanation = "In C++, `!=` returns true when the two operands differ."
      )
    ),
    CppLesson(
      id = "cpp_b_15",
      number = 15,
      level = CppLevel.BEGINNER,
      topicName = "Logical Operators",
      introduction = "Real-world rules often combine multiple conditions—like checking both age AND ticket validity.",
      definition = "Logical operators combine or invert boolean expressions: && (Logical AND), || (Logical OR), and ! (Logical NOT).",
      detailedExplanation = "Logical AND (`&&`) returns true only when BOTH sides are true. Logical OR (`||`) returns true if AT LEAST ONE side is true. Logical NOT (`!`) flips true to false and false to true. C++ also uses short-circuit evaluation: if the left side decides the answer, the right side is skipped.",
      importantPoints = listOf(
        "`A && B` is true only if A and B are both true.",
        "`A || B` is true if either A or B (or both) is true.",
        "`!A` negates boolean A.",
        "Short-circuiting safely guards checks like `(ptr != nullptr && *ptr > 0)`."
      ),
      syntax = """if (age >= 18 && hasId) { /* allow entry */ }
if (isAdmin || isModerator) { /* grant access */ }""",
      exampleSummary = "Check scholarship eligibility using &&, ||, and !.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int marks = 88;
    bool attendanceOk = true;
    bool hasPenalty = false;
    if (marks >= 85 && attendanceOk && !hasPenalty) {
        cout << "Eligible for Scholarship!";
    } else {
        cout << "Not Eligible";
    }
    return 0;
}""",
      expectedOutput = "Eligible for Scholarship!",
      lineByLineExplanation = listOf(
        CppLineExplanation("marks >= 85 && attendanceOk", "Both conditions are true."),
        CppLineExplanation("&& !hasPenalty", "!false becomes true, so the whole condition passes.")
      ),
      realWorldApplications = listOf(
        "Authentication checks (valid token AND active subscription)",
        "Game collision and AI state triggers"
      ),
      commonErrors = listOf(
        "Using bitwise `&` or `|` instead of logical `&&` or `||`.",
        "Writing `18 <= age <= 60` instead of `age >= 18 && age <= 60`."
      ),
      practiceQuestions = listOf(
        "Check if a character is a vowel using `||`.",
        "Check if a number is between 10 and 50 inclusive using `&&`."
      ),
      mcq = CppLessonMcq(
        question = "What does `(true || false) && !false` evaluate to?",
        options = listOf("true", "false", "0", "Compilation error"),
        correctIndex = 0,
        explanation = "`(true || false)` is true, and `!false` is true; `true && true` is true."
      )
    ),
    CppLesson(
      id = "cpp_b_16",
      number = 16,
      level = CppLevel.BEGINNER,
      topicName = "Assignment Operators",
      introduction = "Updating a running total or score happens constantly in code—compound assignment keeps it short and clear.",
      definition = "Assignment operators store or update values in variables: basic `=` plus compound shorthands `+=`, `-=`, `*=`, `/=`, and `%=`.",
      detailedExplanation = "Instead of writing `total = total + 25;`, C++ lets you write `total += 25;`. Compound operators evaluate the left-hand variable only once and work across arithmetic and bitwise updates.",
      importantPoints = listOf(
        "`=` assigns right-hand value into left-hand variable.",
        "`x += 5` is shorthand for `x = x + 5`.",
        "Right-hand side must match or convert to the left-hand variable's type."
      ),
      syntax = """int score = 100;
score += 50; // 150
score -= 20; // 130
score *= 2;  // 260""",
      exampleSummary = "Update a game score through compound assignment operators.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int score = 100;
    score += 50;
    score -= 20;
    score *= 2;
    score /= 10;
    cout << "Final Score: " << score;
    return 0;
}""",
      expectedOutput = "Final Score: 26",
      lineByLineExplanation = listOf(
        CppLineExplanation("score += 50;", "100 + 50 -> 150."),
        CppLineExplanation("score -= 20;", "150 - 20 -> 130."),
        CppLineExplanation("score *= 2;", "130 * 2 -> 260."),
        CppLineExplanation("score /= 10;", "260 / 10 -> 26.")
      ),
      realWorldApplications = listOf(
        "Accumulating cart totals, bank balances, and loop sums",
        "Scaling coordinates and velocities in animations"
      ),
      commonErrors = listOf(
        "Writing `=+` instead of `+=` (which assigns positive value instead of adding!).",
        "Using a constant on the left side (`10 = x;`)."
      ),
      practiceQuestions = listOf(
        "Start with `int n = 25;` and apply `+= 15`, `%= 7`, and `*= 4`.",
        "Compute the sum of 5 numbers into `total` using `+=`."
      ),
      mcq = CppLessonMcq(
        question = "If `int x = 10; x *= 3;`, what is `x` now?",
        options = listOf("13", "30", "3", "10"),
        correctIndex = 1,
        explanation = "`x *= 3` multiplies x by 3 and stores the result (30) back in x."
      )
    ),
    CppLesson(
      id = "cpp_b_17",
      number = 17,
      level = CppLevel.BEGINNER,
      topicName = "Conditional Statements",
      introduction = "Decision making lets programs choose different actions depending on runtime data.",
      definition = "Conditional statements evaluate a boolean condition and execute a specific branch of code when that condition is true or matches a case.",
      detailedExplanation = "C++ provides `if`, `if-else`, `else-if` ladders, nested `if`, `switch`, and the ternary operator `?:`. In C++, any non-zero number is treated as truthy and 0 as false inside conditions.",
      importantPoints = listOf(
        "Condition inside `if (...)` must be wrapped in parentheses.",
        "Use curly braces `{ }` for multi-line blocks (and good safety even for 1 line).",
        "An `else-if` ladder checks conditions top-to-bottom and runs the first match."
      ),
      syntax = """if (cond1) {
    // branch 1
} else if (cond2) {
    // branch 2
} else {
    // fallback branch
}""",
      exampleSummary = "Classify a temperature reading using an else-if ladder.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int temp = 28;
    if (temp >= 35) {
        cout << "Hot";
    } else if (temp >= 20) {
        cout << "Pleasant";
    } else {
        cout << "Cold";
    }
    return 0;
}""",
      expectedOutput = "Pleasant",
      lineByLineExplanation = listOf(
        CppLineExplanation("if (temp >= 35)", "28 >= 35 is false, skips to next branch."),
        CppLineExplanation("else if (temp >= 20)", "28 >= 20 is true, prints Pleasant and exits the ladder.")
      ),
      realWorldApplications = listOf(
        "Discount pricing tiers in e-commerce checkouts",
        "Traffic light controllers and grading portals"
      ),
      commonErrors = listOf(
        "Putting a stray semicolon right after `if (cond);` so the block always runs.",
        "Forgetting braces `{ }` around two statements inside an `if`."
      ),
      practiceQuestions = listOf(
        "Write an else-if ladder to classify marks into A, B, C, or Fail.",
        "Check if a number is positive, negative, or zero."
      ),
      mcq = CppLessonMcq(
        question = "In an `if - else if - else` ladder, how many branches execute at most?",
        options = listOf("Zero", "One", "Two", "All matching branches"),
        correctIndex = 1,
        explanation = "Once the first matching condition runs, the remaining else-if/else branches are skipped."
      )
    ),
    CppLesson(
      id = "cpp_b_18",
      number = 18,
      level = CppLevel.BEGINNER,
      topicName = "If Statement",
      introduction = "The simplest decision in programming is: if a condition holds true, perform an action.",
      definition = "An `if` statement executes its code block only when the tested boolean expression evaluates to true.",
      detailedExplanation = "When the condition is false, C++ skips the `if` block completely and continues straight to the code after the closing brace `}`.",
      importantPoints = listOf(
        "Runs only on true conditions.",
        "Always enclose the condition in parentheses `if (condition)`.",
        "Avoid `if (x = 5)` — always use `==` for equality checks."
      ),
      syntax = """if (condition) {
    // runs only when condition is true
}""",
      exampleSummary = "Award a bonus when a player's streak reaches 5 or higher.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int streak = 7;
    int bonus = 0;
    if (streak >= 5) {
        bonus = 50;
    }
    cout << "Bonus Awarded: " << bonus;
    return 0;
}""",
      expectedOutput = "Bonus Awarded: 50",
      lineByLineExplanation = listOf(
        CppLineExplanation("int bonus = 0;", "Default bonus starts at 0."),
        CppLineExplanation("if (streak >= 5)", "7 >= 5 is true, so bonus updates to 50.")
      ),
      realWorldApplications = listOf(
        "Applying free shipping when order amount crosses a threshold",
        "Triggering low-battery alerts in hardware"
      ),
      commonErrors = listOf(
        "Writing `if (streak >= 5);` with a semicolon terminating the if prematurely.",
        "Omitting parentheses around the condition."
      ),
      practiceQuestions = listOf(
        "Apply a 10% discount only if `bill > 1000`.",
        "Print \"Adult\" if `age >= 18`."
      ),
      mcq = CppLessonMcq(
        question = "What happens if an `if` condition is false and there is no `else` block?",
        options = listOf("Program crashes", "Program skips the if block and continues", "Compiler rejects it", "It loops forever"),
        correctIndex = 1,
        explanation = "When false without an else, execution simply skips the `if` body and proceeds."
      )
    ),
    CppLesson(
      id = "cpp_b_19",
      number = 19,
      level = CppLevel.BEGINNER,
      topicName = "If-Else Statement",
      introduction = "Often you want one path when a condition is true and an alternative path when it is false.",
      definition = "An `if-else` statement guarantees that either the `if` block runs (if true) or the `else` block runs (if false), never both.",
      detailedExplanation = "`if-else` models two-way forks cleanly: Even vs Odd, Pass vs Fail, Eligible vs Ineligible.",
      importantPoints = listOf(
        "Exactly one of the two blocks is guaranteed to execute.",
        "`else` has no condition of its own.",
        "Great for binary checks like divisibility or login validation."
      ),
      syntax = """if (condition) {
    // when true
} else {
    // when false
}""",
      exampleSummary = "Check whether a number is even or odd using if-else.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int n = 14;
    if (n % 2 == 0) {
        cout << n << " is Even";
    } else {
        cout << n << " is Odd";
    }
    return 0;
}""",
      expectedOutput = "14 is Even",
      lineByLineExplanation = listOf(
        CppLineExplanation("if (n % 2 == 0)", "Checks whether dividing 14 by 2 leaves remainder 0."),
        CppLineExplanation("else", "Executes only when remainder is non-zero.")
      ),
      realWorldApplications = listOf(
        "Access granted vs Access denied login flows",
        "In-stock vs Out-of-stock storefront badges"
      ),
      commonErrors = listOf(
        "Writing a condition after `else` (`else (n % 2 != 0)` is invalid without `if`).",
        "Putting a semicolon right before `else`."
      ),
      practiceQuestions = listOf(
        "Read an age from `cin` and print Eligible or Not Eligible to vote.",
        "Find the maximum of two integers using `if-else`."
      ),
      mcq = CppLessonMcq(
        question = "Can `else` carry its own condition without writing `else if`?",
        options = listOf("Yes", "No, else never takes a condition", "Only for integers", "Only inside switch"),
        correctIndex = 1,
        explanation = "`else` catches all cases where the `if` was false; to test another condition you write `else if`."
      )
    ),
    CppLesson(
      id = "cpp_b_20",
      number = 20,
      level = CppLevel.BEGINNER,
      topicName = "Nested If",
      introduction = "Sometimes a second check only matters after the first condition has already passed.",
      definition = "A nested `if` is an `if` (or `if-else`) statement placed directly inside the body of another `if` or `else` block.",
      detailedExplanation = "Nested ifs let you inspect layered criteria step by step—for example, checking if a user is logged in first, and then checking their admin role. Keep nesting shallow (2-3 levels max) for clean readability.",
      importantPoints = listOf(
        "Inner `if` runs only if the outer `if` passes.",
        "Proper indentation makes nested branches easy to follow.",
        "Always use `{ }` so an `else` binds to the exact `if` you intend."
      ),
      syntax = """if (outerCond) {
    if (innerCond) {
        // both true
    } else {
        // outer true, inner false
    }
}""",
      exampleSummary = "Find the largest of three numbers using nested if-else.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int a = 12, b = 27, c = 19;
    if (a >= b) {
        if (a >= c) cout << "Largest: " << a;
        else cout << "Largest: " << c;
    } else {
        if (b >= c) cout << "Largest: " << b;
        else cout << "Largest: " << c;
    }
    return 0;
}""",
      expectedOutput = "Largest: 27",
      lineByLineExplanation = listOf(
        CppLineExplanation("if (a >= b)", "12 >= 27 is false, enters outer else."),
        CppLineExplanation("if (b >= c)", "27 >= 19 is true, prints Largest: 27.")
      ),
      realWorldApplications = listOf(
        "Multi-step loan approval or leap-year rules (divisible by 4, 100, 400)",
        "Hierarchical menu authorization checks"
      ),
      commonErrors = listOf(
        "Dangling else ambiguity when braces `{ }` are omitted.",
        "Over-nesting 5+ levels deep instead of combining conditions or returning early."
      ),
      practiceQuestions = listOf(
        "Write a nested if to check leap year rules (4, 100, 400).",
        "Check if a number is positive AND even using nested if."
      ),
      mcq = CppLessonMcq(
        question = "What helps prevent the 'dangling else' bug in nested if statements?",
        options = listOf("Using curly braces { }", "Using cin", "Removing return 0", "Using float"),
        correctIndex = 0,
        explanation = "Curly braces explicitly define which `if` an `else` belongs to."
      )
    ),
    CppLesson(
      id = "cpp_b_21",
      number = 21,
      level = CppLevel.BEGINNER,
      topicName = "Switch Statement",
      introduction = "Comparing one variable against many exact options is cleaner with `switch` than a long chain of `else if`.",
      definition = "A `switch` statement evaluates an integral or char/enum expression once and jumps directly to the matching `case` label.",
      detailedExplanation = "Each `case` ends with `break;` to prevent 'fall-through' into the next case. The optional `default:` case runs if none of the cases match. Note that `switch` in C++ works on int, char, and enum—not std::string or double.",
      importantPoints = listOf(
        "Works with int, char, and enum types (not strings or floats).",
        "Use `break;` at the end of each case unless fall-through is intentional.",
        "`default:` handles any unmatched value."
      ),
      syntax = """switch (choice) {
    case 1: /* ... */ break;
    case 2: /* ... */ break;
    default: /* ... */
}""",
      exampleSummary = "Build a 4-operation mini calculator using switch.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    char op = '*';
    int a = 8, b = 4;
    switch (op) {
        case '+': cout << a + b; break;
        case '-': cout << a - b; break;
        case '*': cout << a * b; break;
        case '/': cout << a / b; break;
        default: cout << "Invalid operator";
    }
    return 0;
}""",
      expectedOutput = "32",
      lineByLineExplanation = listOf(
        CppLineExplanation("switch (op)", "Inspects character op ('*')."),
        CppLineExplanation("case '*': cout << a * b; break;", "Matches '*', prints 32, and exits switch via break.")
      ),
      realWorldApplications = listOf(
        "CLI menus, state machines, and keyboard shortcut dispatchers",
        "Packet type routing in network protocols"
      ),
      commonErrors = listOf(
        "Forgetting `break;`, causing subsequent cases to execute unexpectedly.",
        "Trying to switch on a `std::string`."
      ),
      practiceQuestions = listOf(
        "Write a switch program that prints the day name for numbers 1..7.",
        "Modify the calculator to read `op`, `a`, and `b` from `cin`."
      ),
      mcq = CppLessonMcq(
        question = "What happens if you omit `break;` at the end of a matching `case` in C++?",
        options = listOf("Compile error", "Execution falls through into the next case", "Switch resets", "Program exits"),
        correctIndex = 1,
        explanation = "Without `break;`, C++ continues executing statements in subsequent cases until a `break` or `}`."
      )
    ),
    CppLesson(
      id = "cpp_b_22",
      number = 22,
      level = CppLevel.BEGINNER,
      topicName = "Loops",
      introduction = "Computers shine at repeating tasks millions of times accurately without getting tired.",
      definition = "A loop is a control structure that repeatedly executes a block of code as long as a given condition remains true.",
      detailedExplanation = "Every loop needs three key parts: initialization (starting state), condition check (when to keep going), and update (moving toward termination so it does not run forever). C++ offers `for`, `while`, `do-while`, and C++11 range-based `for` loops.",
      importantPoints = listOf(
        "`for` is ideal when the iteration count is known beforehand.",
        "`while` is ideal when looping until an external condition changes.",
        "`do-while` always executes at least once.",
        "Ensure loop variables move toward the exit condition to avoid infinite loops."
      ),
      syntax = """for (int i = 1; i <= 5; i++) {
    cout << i << " ";
}""",
      exampleSummary = "Print squares of numbers 1 through 4 using a loop.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    for (int i = 1; i <= 4; i++) {
        cout << i * i << " ";
    }
    return 0;
}""",
      expectedOutput = "1 4 9 16 ",
      lineByLineExplanation = listOf(
        CppLineExplanation("int i = 1", "Initializes loop counter i to 1 once at start."),
        CppLineExplanation("i <= 4", "Loop continues while i is 1, 2, 3, or 4."),
        CppLineExplanation("i++", "Increments i after each iteration.")
      ),
      realWorldApplications = listOf(
        "Rendering frames in a 60 FPS game loop",
        "Processing every record in a database table or sensor stream"
      ),
      commonErrors = listOf(
        "Writing an infinite loop where the counter never changes.",
        "Off-by-one errors (`< 5` vs `<= 5`)."
      ),
      practiceQuestions = listOf(
        "Print all even numbers from 2 to 20.",
        "Sum numbers from 1 to 10 using a loop."
      ),
      mcq = CppLessonMcq(
        question = "Which loop guarantees executing its body at least ONE time even if the condition is initially false?",
        options = listOf("for", "while", "do-while", "range-for"),
        correctIndex = 2,
        explanation = "`do-while` checks its condition at the bottom after executing the body once."
      )
    ),
    CppLesson(
      id = "cpp_b_23",
      number = 23,
      level = CppLevel.BEGINNER,
      topicName = "For Loop",
      introduction = "The `for` loop packs initialization, condition, and counter update cleanly into one header line.",
      definition = "A `for` loop repeats a block a specific number of times using `for (init; condition; update)`.",
      detailedExplanation = "Execution flows in a crisp order: 1) `init` runs once, 2) `condition` is checked, 3) body executes if true, 4) `update` runs, 5) repeat from step 2. You can count up (`i++`), count down (`i--`), or step by any amount (`i += 2`).",
      importantPoints = listOf(
        "Variables declared inside `for (int i = 0; ...)` stay local to that loop.",
        "Can increment, decrement, or step by any value (`i += 2`).",
        "Nested `for` loops iterate grids, matrices, and patterns."
      ),
      syntax = """for (int i = 1; i <= n; i++) {
    // loop body
}""",
      exampleSummary = "Print the 5-times multiplication table using a for loop.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int n = 5;
    for (int i = 1; i <= 5; i++) {
        cout << n << " x " << i << " = " << (n * i) << "\n";
    }
    return 0;
}""",
      expectedOutput = "5 x 1 = 5\n5 x 2 = 10\n5 x 3 = 15\n5 x 4 = 20\n5 x 5 = 25\n",
      lineByLineExplanation = listOf(
        CppLineExplanation("for (int i = 1; i <= 5; i++)", "Loops i from 1 up to 5."),
        CppLineExplanation("cout << n << \" x \" << i << \" = \" << (n * i) << \"\\n\";", "Prints one table row per iteration.")
      ),
      realWorldApplications = listOf(
        "Iterating array elements by index",
        "Printing tables, patterns, and matrix traversals"
      ),
      commonErrors = listOf(
        "Adding a semicolon right after `for (...) ;` creating an empty loop body.",
        "Using commas instead of semicolons between header clauses."
      ),
      practiceQuestions = listOf(
        "Print a countdown from 10 down to 1.",
        "Calculate the factorial of 6 using a `for` loop."
      ),
      mcq = CppLessonMcq(
        question = "How many times does `for (int i = 0; i < 5; i++)` execute?",
        options = listOf("4", "5", "6", "Infinite"),
        correctIndex = 1,
        explanation = "i takes values 0, 1, 2, 3, 4 — exactly 5 iterations."
      )
    ),
    CppLesson(
      id = "cpp_b_24",
      number = 24,
      level = CppLevel.BEGINNER,
      topicName = "While Loop",
      introduction = "When you don't know upfront how many steps a task will take, a `while` loop keeps running until done.",
      definition = "A `while` loop is an entry-controlled loop that evaluates a condition before each iteration and runs as long as it stays true.",
      detailedExplanation = "`while` excels at digit extraction (`while (n > 0)`), reading unknown input streams (`while (cin >> x)`), and searching until a target is reached.",
      importantPoints = listOf(
        "Entry-controlled: if condition starts false, body runs 0 times.",
        "Remember to update the loop variable inside the body.",
        "Ideal for digit processing (`n /= 10`) and stream reading."
      ),
      syntax = """while (condition) {
    // body + update
}""",
      exampleSummary = "Sum the digits of 482 using a while loop.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int n = 482, sum = 0;
    while (n > 0) {
        sum += n % 10;
        n /= 10;
    }
    cout << "Digit Sum: " << sum;
    return 0;
}""",
      expectedOutput = "Digit Sum: 14",
      lineByLineExplanation = listOf(
        CppLineExplanation("while (n > 0)", "Continues as long as digits remain in n."),
        CppLineExplanation("sum += n % 10;", "Extracts the rightmost digit and adds it to sum."),
        CppLineExplanation("n /= 10;", "Removes the rightmost digit (482 -> 48 -> 4 -> 0).")
      ),
      realWorldApplications = listOf(
        "Reading network packets or file lines until EOF",
        "Number reversal, palindrome, and GCD algorithms"
      ),
      commonErrors = listOf(
        "Forgetting `n /= 10;`, resulting in an infinite loop.",
        "Putting `;` right after `while (n > 0);`."
      ),
      practiceQuestions = listOf(
        "Count how many digits are inside `90421` using `while`.",
        "Reverse the integer `1234` to `4321` using `while`."
      ),
      mcq = CppLessonMcq(
        question = "If `int x = 10; while (x < 5) { cout << x; }`, what prints?",
        options = listOf("10", "5", "Nothing (0 iterations)", "Infinite 10"),
        correctIndex = 2,
        explanation = "Since `10 < 5` is immediately false, the entry-controlled `while` loop runs zero times."
      )
    ),
    CppLesson(
      id = "cpp_b_25",
      number = 25,
      level = CppLevel.BEGINNER,
      topicName = "Do-While Loop",
      introduction = "Interactive menus and input prompts need to run at least once before deciding whether to repeat.",
      definition = "A `do-while` loop is an exit-controlled loop that executes its body first and evaluates the condition at the end.",
      detailedExplanation = "Notice the mandatory semicolon after `while (condition);`! Even if the condition is false on the very first check, the body has already executed once.",
      importantPoints = listOf(
        "Exit-controlled: guaranteed minimum of 1 execution.",
        "Must end with a semicolon `;` after `while (condition);`.",
        "Ideal for retry prompts and menu-driven programs."
      ),
      syntax = """do {
    // runs at least once
} while (condition);""",
      exampleSummary = "Show do-while running once even when condition starts false.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    int count = 1;
    do {
        cout << "Step " << count << "\n";
        count++;
    } while (count <= 3);
    return 0;
}""",
      expectedOutput = "Step 1\nStep 2\nStep 3\n",
      lineByLineExplanation = listOf(
        CppLineExplanation("do { ... }", "Executes Step 1 before checking condition."),
        CppLineExplanation("} while (count <= 3);", "Repeats for Step 2 and Step 3, then stops when count becomes 4.")
      ),
      realWorldApplications = listOf(
        "ATM / CLI menu loops where menu displays before checking user exit choice",
        "Password retry loops"
      ),
      commonErrors = listOf(
        "Forgetting the trailing semicolon after `while (condition);`.",
        "Using `do-while` when 0 iterations should be allowed."
      ),
      practiceQuestions = listOf(
        "Test `count = 10` with `while (count <= 3)` to prove it prints once.",
        "Use `do-while` to print powers of 2 up to 32."
      ),
      mcq = CppLessonMcq(
        question = "Which punctuation is required at the very end of a `do-while` statement?",
        options = listOf("Colon :", "Semicolon ;", "Period .", "Nothing"),
        correctIndex = 1,
        explanation = "In C++, `do { ... } while (cond);` requires a trailing semicolon after the condition."
      )
    ),
    CppLesson(
      id = "cpp_b_26",
      number = 26,
      level = CppLevel.BEGINNER,
      topicName = "Break and Continue",
      introduction = "Sometimes you need to exit a loop early upon finding an answer, or skip just one unwanted step.",
      definition = "`break` terminates the innermost loop or switch immediately, while `continue` skips the rest of the current iteration and jumps to the next iteration.",
      detailedExplanation = "Use `break` in search loops as soon as you find the target (saving wasted iterations) or inside prime checks once a divisor is found. Use `continue` to filter out invalid or unwanted items cleanly.",
      importantPoints = listOf(
        "`break` exits the enclosing loop completely.",
        "`continue` skips remaining statements in the current cycle only.",
        "In nested loops, `break` exits only the innermost loop."
      ),
      syntax = """for (int i = 1; i <= 10; i++) {
    if (i == 3) continue; // skip 3
    if (i == 6) break;    // stop at 6
}""",
      exampleSummary = "Skip 3 with continue and stop loop early at 6 with break.",
      workingProgram = """#include <iostream>
using namespace std;

int main() {
    for (int i = 1; i <= 10; i++) {
        if (i == 3) continue;
        if (i == 6) break;
        cout << i << " ";
    }
    return 0;
}""",
      expectedOutput = "1 2 4 5 ",
      lineByLineExplanation = listOf(
        CppLineExplanation("if (i == 3) continue;", "Skips printing 3 and jumps to i = 4."),
        CppLineExplanation("if (i == 6) break;", "Exits the for loop completely before printing 6.")
      ),
      realWorldApplications = listOf(
        "Linear search stopping as soon as target item is matched",
        "Skipping blank/comment lines while parsing configuration files"
      ),
      commonErrors = listOf(
        "Expecting `break` to exit both outer and inner nested loops at once.",
        "Using `continue` inside a `while` loop BEFORE the counter increment (infinite loop!)."
      ),
      practiceQuestions = listOf(
        "Print numbers 1..15 skipping multiples of 4 using `continue`.",
        "Search `{4, 9, 15, 22}` for 15 and exit early with `break`."
      ),
      mcq = CppLessonMcq(
        question = "What does `continue;` do inside a `for` loop?",
        options = listOf("Exits the whole program", "Exits the loop permanently", "Skips the rest of the current iteration and jumps to the update step", "Restarts from i = 0"),
        correctIndex = 2,
        explanation = "`continue;` abandons the remaining statements of the current iteration and proceeds to the next cycle."
      )
    )
  )
}
