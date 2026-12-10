package com.example.data

import com.example.model.CppLesson
import com.example.model.CppLessonMcq
import com.example.model.CppLevel
import com.example.model.CppLineExplanation

object CppLessonsAdvancedPart2 {

  val lessons: List<CppLesson> = listOf(
    CppLesson(
      id = "cpp_a_18",
      number = 18,
      level = CppLevel.ADVANCED,
      topicName = "Exception Handling",
      introduction = "Networks drop, files vanish, and users divide by zero—programs must recover gracefully instead of crashing.",
      definition = "Exception handling separates error-detection code from error-recovery code using structured `try`, `throw`, and `catch` blocks.",
      detailedExplanation = "When an unexpected runtime error happens deep inside helper functions, `throw` unwinds the call stack cleanly—running all local RAII destructors along the way—until a matching `catch` block handles the failure.",
      importantPoints = listOf(
        "Standard exceptions live in `<stdexcept>` (e.g., `runtime_error`, `out_of_range`).",
        "Stack unwinding automatically destroys stack objects (RAII safety).",
        "Catch exceptions by `const reference` (`const exception& e`)."
      ),
      syntax = """#include <stdexcept>
throw runtime_error("Invalid state");""",
      exampleSummary = "Handle invalid division safely using std::runtime_error.",
      workingProgram = """#include <iostream>
#include <stdexcept>
using namespace std;

double divide(double a, double b) {
    if (b == 0) throw runtime_error("Division by zero!");
    return a / b;
}

int main() {
    try {
        cout << divide(10, 0);
    } catch (const exception& e) {
        cout << "Caught: " << e.what();
    }
    return 0;
}""",
      expectedOutput = "Caught: Division by zero!",
      lineByLineExplanation = listOf(
        CppLineExplanation("throw runtime_error(\"Division by zero!\");", "Throws a standard exception with message."),
        CppLineExplanation("catch (const exception& e)", "Catches by const reference and prints `e.what()`.")
      ),
      realWorldApplications = listOf("Parsing untrusted files/JSON and validating banking transactions"),
      commonErrors = listOf("Catching exceptions by value (`catch (exception e)`), which slices subclass error types."),
      practiceQuestions = listOf("Throw `invalid_argument` if a bank withdrawal exceeds balance."),
      mcq = CppLessonMcq(
        question = "How should standard C++ exceptions be caught to avoid object slicing?",
        options = listOf("By value", "By const reference (`const std::exception& e`)", "By raw pointer", "By macro"),
        correctIndex = 1,
        explanation = "Catching by `const reference` preserves the exact polymorphic exception type without copying."
      )
    ),
    CppLesson(
      id = "cpp_a_19",
      number = 19,
      level = CppLevel.ADVANCED,
      topicName = "Try, Catch and Throw",
      introduction = "`try`, `throw`, and `catch` form the three-keyword engine powering C++ exception handling.",
      definition = "`try` wraps risky code, `throw` signals an error value or object, and `catch` intercepts matching types (with `catch (...)` catching any remaining exception).",
      detailedExplanation = "You can stack multiple `catch` blocks from most specific subclass down to general `const exception&`, ending optionally with `catch (...)` as a safety net.",
      importantPoints = listOf(
        "`try` must be followed by at least one `catch` block.",
        "Specific `catch` handlers must come BEFORE general ones.",
        "`catch (...)` acts as a catch-all fallback handler."
      ),
      syntax = """try {
    // risky code
} catch (const out_of_range& e) {
    // specific
} catch (...) {
    // fallback
}""",
      exampleSummary = "Use multiple catch blocks including out_of_range via vector::at().",
      workingProgram = """#include <iostream>
#include <vector>
#include <stdexcept>
using namespace std;

int main() {
    vector<int> v = {10, 20};
    try {
        cout << v.at(5);
    } catch (const out_of_range& e) {
        cout << "Index error handled safely";
    } catch (...) {
        cout << "Unknown error";
    }
    return 0;
}""",
      expectedOutput = "Index error handled safely",
      lineByLineExplanation = listOf(
        CppLineExplanation("v.at(5)", "Bounds-checked vector access throws `std::out_of_range`."),
        CppLineExplanation("catch (const out_of_range& e)", "Handles the bounds failure cleanly.")
      ),
      realWorldApplications = listOf("Bounds-checked parsers, API retry handlers, and crash shields"),
      commonErrors = listOf("Putting `catch (...)` first—which blocks all specific handlers below it!"),
      practiceQuestions = listOf("Write a `try-catch` throwing an integer error code and catching `int`."),
      mcq = CppLessonMcq(
        question = "Where must `catch (...)` be placed when multiple catch handlers exist?",
        options = listOf("First", "Last after all specific catch blocks", "Inside `try`", "Above `main()`"),
        correctIndex = 1,
        explanation = "`catch (...)` matches everything, so placing it last ensures specific catch handlers execute first."
      )
    ),
    CppLesson(
      id = "cpp_a_20",
      number = 20,
      level = CppLevel.ADVANCED,
      topicName = "File Handling",
      introduction = "Data in RAM disappears when your app closes—files save state permanently to disk.",
      definition = "C++ file handling uses `<fstream>` stream classes (`ofstream` for writing, `ifstream` for reading, `fstream` for both) following RAII resource management.",
      detailedExplanation = "Opening a file creates a stream object (`ofstream out(\"notes.txt\");`). Always check `if (!out)` or `is_open()` before reading or writing. Destructors close the file automatically when leaving scope!",
      importantPoints = listOf(
        "`#include <fstream>` provides `ofstream`, `ifstream`, `fstream`.",
        "Check `if (!file.is_open())` before operations.",
        "File streams close automatically when leaving scope (RAII)."
      ),
      syntax = """#include <fstream>
ofstream out("log.txt");
out << "Line 1\n";""",
      exampleSummary = "Create, write to, and read back from a local text file.",
      workingProgram = """#include <iostream>
#include <fstream>
#include <string>
using namespace std;

int main() {
    {
        ofstream out("pbrain_note.txt");
        out << "C++ File Saved";
    }
    ifstream in("pbrain_note.txt");
    string line;
    getline(in, line);
    cout << "Read: " << line;
    return 0;
}""",
      expectedOutput = "Read: C++ File Saved",
      lineByLineExplanation = listOf(
        CppLineExplanation("ofstream out(\"pbrain_note.txt\");", "Opens/creates file and writes text."),
        CppLineExplanation("}", "Scope ends, automatically flushing and closing `out`."),
        CppLineExplanation("ifstream in(\"pbrain_note.txt\");", "Opens the file for reading and retrieves the line.")
      ),
      realWorldApplications = listOf("Config files, CSV exports, log rotation, and savegames"),
      commonErrors = listOf("Reading from an `ifstream` while `ofstream` is still open and un-flushed."),
      practiceQuestions = listOf("Write 3 lines to a file and count lines while reading back."),
      mcq = CppLessonMcq(
        question = "Which `<fstream>` class is specifically designed for reading input from files?",
        options = listOf("ofstream", "ifstream", "iostream", "sstream"),
        correctIndex = 1,
        explanation = "`ifstream` stands for input file stream (reading), while `ofstream` is output file stream (writing)."
      )
    ),
    CppLesson(
      id = "cpp_a_21",
      number = 21,
      level = CppLevel.ADVANCED,
      topicName = "File Input and Output",
      introduction = "Appending logs, reading multi-line datasets, and binary modes give complete I/O control.",
      definition = "File I/O modes (`ios::app`, `ios::in`, `ios::out`, `ios::binary`) customize how files open, append, or parse line-by-line via `getline`.",
      detailedExplanation = "By default, `ofstream` overwrites existing file contents (`ios::trunc`). Pass `ios::app` to append new lines at the end instead. Use `while (getline(in, line))` to read every line safely until End-Of-File.",
      importantPoints = listOf(
        "`ios::app` appends to the end instead of erasing.",
        "Always loop `while (getline(in, line))` instead of `while (!in.eof())`.",
        "`ios::binary` prevents newline translation for raw byte structs."
      ),
      syntax = """ofstream log("app.log", ios::app);
while (getline(inFile, line)) { /* process */ }""",
      exampleSummary = "Write, append, and read all lines from a log file cleanly.",
      workingProgram = """#include <iostream>
#include <fstream>
#include <string>
using namespace std;

int main() {
    {
        ofstream f("steps.txt");
        f << "Step 1\n";
    }
    {
        ofstream f("steps.txt", ios::app);
        f << "Step 2\n";
    }
    ifstream in("steps.txt");
    string line;
    while (getline(in, line)) {
        cout << line << " | ";
    }
    return 0;
}""",
      expectedOutput = "Step 1 | Step 2 | ",
      lineByLineExplanation = listOf(
        CppLineExplanation("ofstream f(\"steps.txt\", ios::app);", "Opens existing file in append mode so Step 1 stays intact."),
        CppLineExplanation("while (getline(in, line))", "Safely reads each line until EOF.")
      ),
      realWorldApplications = listOf("Rotating server logs and CSV/JSON dataset loaders"),
      commonErrors = listOf("Looping with `while (!in.eof())`, which processes the last line twice!"),
      practiceQuestions = listOf("Append numbers 1..5 to a file and sum them back with `ifstream >> num`."),
      mcq = CppLessonMcq(
        question = "Which open mode preserves existing file content and writes at the end?",
        options = listOf("ios::trunc", "ios::app", "ios::in", "ios::ate_clear"),
        correctIndex = 1,
        explanation = "`ios::app` opens the file in append mode so all writes go to the end without erasing."
      )
    ),
    CppLesson(
      id = "cpp_a_22",
      number = 22,
      level = CppLevel.ADVANCED,
      topicName = "Standard Template Library (STL)",
      introduction = "Never reinvent linked lists, hash tables, or sorting algorithms—the C++ STL ships optimized versions built in.",
      definition = "The Standard Template Library (STL) is a suite of generic Containers, Iterators, Algorithms, and Function Objects (functors) included in standard C++.",
      detailedExplanation = "STL consists of four pillars: Containers (`vector`, `list`, `map`, `set`, `unordered_map`), Algorithms (`sort`, `find`, `binary_search`, `accumulate`), Iterators connecting containers to algorithms, and Functors/Lambdas for custom rules.",
      importantPoints = listOf(
        "Built on templates -> type-safe and zero overhead.",
        "Algorithms in `<algorithm>` work seamlessly across STL containers.",
        "Huge productivity boost in interviews and competitive programming."
      ),
      syntax = """#include <vector>
#include <algorithm>
sort(v.begin(), v.end());""",
      exampleSummary = "Sort, reverse, and search a vector using STL algorithms.",
      workingProgram = """#include <iostream>
#include <vector>
#include <algorithm>
using namespace std;

int main() {
    vector<int> v = {30, 10, 50, 20};
    sort(v.begin(), v.end());
    bool found = binary_search(v.begin(), v.end(), 20);
    cout << "Min: " << v.front() << ", Has 20: " << boolalpha << found;
    return 0;
}""",
      expectedOutput = "Min: 10, Has 20: true",
      lineByLineExplanation = listOf(
        CppLineExplanation("sort(v.begin(), v.end());", "Sorts elements in O(N log N)."),
        CppLineExplanation("binary_search(v.begin(), v.end(), 20);", "Checks membership in O(log N) on sorted range.")
      ),
      realWorldApplications = listOf("Almost all production C++ apps and coding interview solutions"),
      commonErrors = listOf("Calling `binary_search` on an unsorted container."),
      practiceQuestions = listOf("Use `max_element` and `accumulate` (`<numeric>`) on a vector."),
      mcq = CppLessonMcq(
        question = "Which are the core building blocks of the C++ STL?",
        options = listOf("Macros, Pointers, Unions", "Containers, Iterators, Algorithms, Functors", "HTML, CSS, SQL", "Classes and Structs only"),
        correctIndex = 1,
        explanation = "STL integrates Containers, Iterators, Algorithms, and Function Objects/Lambdas."
      )
    ),
    CppLesson(
      id = "cpp_a_23",
      number = 23,
      level = CppLevel.ADVANCED,
      topicName = "Vectors",
      introduction = "`std::vector` is the #1 default container you should reach for instead of raw C arrays.",
      definition = "`std::vector<T>` (in `<vector>`) is a dynamic contiguous array that automatically resizes itself as elements are added or removed.",
      detailedExplanation = "It offers O(1) random access (`v[i]`), amortized O(1) `push_back()`, automatic memory cleanup, and `.size()` tracking. Use `v.reserve(n)` when you know expected size to avoid reallocations.",
      importantPoints = listOf(
        "Contiguous memory like an array, resizable like a list.",
        "`push_back()`, `pop_back()`, `size()`, `empty()`, `clear()`.",
        "`v.at(i)` performs bounds checking; `v[i]` skips bounds checks for max speed."
      ),
      syntax = """vector<int> v = {1, 2, 3};
v.push_back(4);""",
      exampleSummary = "Create, grow, and iterate a std::vector cleanly.",
      workingProgram = """#include <iostream>
#include <vector>
using namespace std;

int main() {
    vector<int> nums = {5, 10};
    nums.push_back(15);
    nums.push_back(20);
    cout << "Size: " << nums.size() << " | Items: ";
    for (int x : nums) cout << x << " ";
    return 0;
}""",
      expectedOutput = "Size: 4 | Items: 5 10 15 20 ",
      lineByLineExplanation = listOf(
        CppLineExplanation("nums.push_back(15);", "Appends 15 and grows capacity automatically if needed."),
        CppLineExplanation("for (int x : nums)", "Clean range-based traversal.")
      ),
      realWorldApplications = listOf("Vertex buffers, dynamic lists, and adjacency lists in graphs"),
      commonErrors = listOf("Calling `pop_back()` on an empty vector (undefined behavior)."),
      practiceQuestions = listOf("Read `n` numbers into a `vector<int>` and remove the last element."),
      mcq = CppLessonMcq(
        question = "What is the time complexity of `push_back()` on `std::vector`?",
        options = listOf("O(N) always", "O(N log N)", "Amortized O(1)", "O(N^2)"),
        correctIndex = 2,
        explanation = "Vectors grow geometrically (typically 2x), making `push_back` amortized O(1)."
      )
    ),
    CppLesson(
      id = "cpp_a_24",
      number = 24,
      level = CppLevel.ADVANCED,
      topicName = "Lists",
      introduction = "When inserting or removing items rapidly from both ends or the middle, linked lists shine.",
      definition = "`std::list<T>` (in `<list>`) is a doubly-linked list container supporting O(1) insertion and deletion anywhere once an iterator points there.",
      detailedExplanation = "Unlike `vector`, `list` does NOT support `l[i]` random index access because nodes live scattered in heap memory. Instead, it offers `push_front()`, `push_back()`, `pop_front()`, and iterator stability across insertions.",
      importantPoints = listOf(
        "Doubly-linked list (`<list>`).",
        "O(1) `push_front`, `push_back`, `insert`, `erase` given an iterator.",
        "No `[]` index operator—traverse with iterators or range-for."
      ),
      syntax = """list<string> tasks = {"Code", "Test"};
tasks.push_front("Plan");""",
      exampleSummary = "Push front/back items in a std::list and print in order.",
      workingProgram = """#include <iostream>
#include <list>
using namespace std;

int main() {
    list<string> dq = {"Middle"};
    dq.push_front("First");
    dq.push_back("Last");
    for (const auto& s : dq) cout << s << " ";
    return 0;
}""",
      expectedOutput = "First Middle Last ",
      lineByLineExplanation = listOf(
        CppLineExplanation("dq.push_front(\"First\");", "Inserts at head in O(1) time without shifting elements.")
      ),
      realWorldApplications = listOf("LRU Cache implementations (pairing `list` with `unordered_map`)"),
      commonErrors = listOf("Trying to write `dq[0]` or `sort(dq.begin(), dq.end())` (use `dq.sort()` instead!)."),
      practiceQuestions = listOf("Create a `list<int>`, insert elements at front & back, and call `dq.sort()`."),
      mcq = CppLessonMcq(
        question = "Why does `std::list` lack the `[index]` subscript operator?",
        options = listOf("It is read-only", "Nodes are non-contiguous doubly-linked pointers, so indexing takes O(N)", "C++ forgot it", "It only stores 1 item"),
        correctIndex = 1,
        explanation = "Random access requires contiguous memory like `vector`; linked lists only traverse sequentially."
      )
    ),
    CppLesson(
      id = "cpp_a_25",
      number = 25,
      level = CppLevel.ADVANCED,
      topicName = "Maps",
      introduction = "Looking up a student's score by name or counting word frequencies is effortless with key-value maps.",
      definition = "`std::map<K, V>` stores sorted unique key-value pairs in a balanced Red-Black Tree (O(log N) lookup), while `unordered_map<K, V>` uses hashing for average O(1) lookup.",
      detailedExplanation = "Insert or update with `scores[\"Alice\"] = 95;`. Careful: reading `scores[\"Bob\"]` when \"Bob\" isn't present inserts a default `0` entry! Use `.count(key)` or `.find(key)` (or C++20 `.contains(key)`) to check safely without inserting.",
      importantPoints = listOf(
        "`map`: keys stay sorted in ascending order, O(log N).",
        "`unordered_map`: unsorted hash table, average O(1).",
        "Each key appears at most once."
      ),
      syntax = """map<string, int> ages;
ages["Mia"] = 21;
if (ages.count("Mia")) cout << ages["Mia"];""",
      exampleSummary = "Count word frequencies and print sorted key-value pairs using std::map.",
      workingProgram = """#include <iostream>
#include <map>
using namespace std;

int main() {
    map<string, int> marks;
    marks["C++"] = 98;
    marks["Linux"] = 92;
    marks["AI"] = 95;
    for (const auto& [k, v] : marks) {
        cout << k << ":" << v << " ";
    }
    return 0;
}""",
      expectedOutput = "AI:95 C++:98 Linux:92 ",
      lineByLineExplanation = listOf(
        CppLineExplanation("for (const auto& [k, v] : marks)", "Iterates in sorted key order: AI, C++, Linux.")
      ),
      realWorldApplications = listOf("Frequency counters, caches, routing tables, and dictionaries"),
      commonErrors = listOf("Accidentally inserting default zeros via `m[missingKey]` during read-only lookups."),
      practiceQuestions = listOf("Count character frequencies in `\"programming\"` using `map<char, int>`."),
      mcq = CppLessonMcq(
        question = "In what order do elements appear when iterating a `std::map<string, int>`?",
        options = listOf("Insertion order", "Random hash order", "Ascending sorted key order", "Reverse insertion order"),
        correctIndex = 2,
        explanation = "`std::map` maintains keys in ascending sorted order inside a balanced binary search tree."
      )
    ),
    CppLesson(
      id = "cpp_a_26",
      number = 26,
      level = CppLevel.ADVANCED,
      topicName = "Sets",
      introduction = "Deduplicating tags, IDs, or visited graph nodes happens automatically with sets.",
      definition = "`std::set<T>` stores unique sorted elements (O(log N)), while `unordered_set<T>` provides average O(1) deduplicated lookup.",
      detailedExplanation = "Inserting an element that already exists in a `set` is cleanly ignored—making sets perfect for collecting unique items or tracking visited nodes.",
      importantPoints = listOf(
        "Automatically removes duplicates.",
        "`insert(x)`, `erase(x)`, `count(x)`, `find(x)`.",
        "`std::set` keeps elements sorted ascending."
      ),
      syntax = """set<int> s = {3, 1, 3, 2}; // holds {1, 2, 3}""",
      exampleSummary = "Deduplicate and sort integers automatically with std::set.",
      workingProgram = """#include <iostream>
#include <set>
using namespace std;

int main() {
    set<int> uniqueIds = {40, 10, 40, 25, 10};
    uniqueIds.insert(30);
    for (int id : uniqueIds) cout << id << " ";
    return 0;
}""",
      expectedOutput = "10 25 30 40 ",
      lineByLineExplanation = listOf(
        CppLineExplanation("set<int> uniqueIds = {40, 10, 40, 25, 10};", "Drops duplicates and stores 10, 25, 40 sorted.")
      ),
      realWorldApplications = listOf("Graph BFS/DFS visited sets, unique tag filtering, and username uniqueness"),
      commonErrors = listOf("Trying to modify a set element in-place (elements are `const` to preserve tree order)."),
      practiceQuestions = listOf("Read 6 integers with duplicates and print unique count using `set`."),
      mcq = CppLessonMcq(
        question = "What happens when you call `s.insert(10)` on a `std::set<int>` that already contains `10`?",
        options = listOf("Adds a duplicate 10", "Throws an exception", "Ignored; 10 remains once", "Replaces 10 with 0"),
        correctIndex = 2,
        explanation = "`std::set` enforces uniqueness and ignores duplicate insertions."
      )
    ),
    CppLesson(
      id = "cpp_a_27",
      number = 27,
      level = CppLevel.ADVANCED,
      topicName = "Stacks",
      introduction = "Undo buttons, browser Back history, and balanced-parentheses checkers all work Last-In, First-Out.",
      definition = "`std::stack<T>` (in `<stack>`) is a Last-In, First-Out (LIFO) container adapter supporting `push()`, `pop()`, `top()`, `empty()`, and `size()`.",
      detailedExplanation = "Notice `pop()` in C++ returns `void`—always read `st.top()` first before calling `st.pop()`! Also always verify `!st.empty()` beforehand.",
      importantPoints = listOf(
        "LIFO: Last pushed element is first popped.",
        "Always check `!st.empty()` before calling `top()` or `pop()`.",
        "`pop()` removes the top element without returning it."
      ),
      syntax = """stack<int> st;
st.push(10);
int x = st.top(); st.pop();""",
      exampleSummary = "Reverse a word using std::stack LIFO ordering.",
      workingProgram = """#include <iostream>
#include <stack>
using namespace std;

int main() {
    stack<char> st;
    for (char c : string("CPP")) st.push(c);
    while (!st.empty()) {
        cout << st.top();
        st.pop();
    }
    return 0;
}""",
      expectedOutput = "PPC",
      lineByLineExplanation = listOf(
        CppLineExplanation("for (char c : string(\"CPP\")) st.push(c);", "Pushes 'C', 'P', 'P'."),
        CppLineExplanation("cout << st.top(); st.pop();", "Pops in reverse order -> PPC.")
      ),
      realWorldApplications = listOf("Undo/Redo stacks, function call stack, and expression evaluation"),
      commonErrors = listOf("Writing `int x = st.pop();` (`pop()` returns `void` in STL!)."),
      practiceQuestions = listOf("Check balanced parentheses `(()())` using `stack<char>`."),
      mcq = CppLessonMcq(
        question = "Why does `int val = st.pop();` fail to compile in C++ STL?",
        options = listOf("Stack has no pop", "`std::stack::pop()` returns `void`; read `top()` first", "Stack is FIFO", "Missing `<vector>`"),
        correctIndex = 1,
        explanation = "STL separates `top()` (peek) and `pop()` (remove) for exception safety, so `pop()` returns `void`."
      )
    ),
    CppLesson(
      id = "cpp_a_28",
      number = 28,
      level = CppLevel.ADVANCED,
      topicName = "Queues",
      introduction = "Print jobs, customer ticket lines, and Breadth-First Search process items in strict arrival order.",
      definition = "`std::queue<T>` (in `<queue>`) is a First-In, First-Out (FIFO) container adapter supporting `push()`, `pop()`, `front()`, `back()`, and `empty()`.",
      detailedExplanation = "New elements enter at `back` via `push()`, and the oldest element leaves from `front()` via `pop()`. `<queue>` also provides `std::priority_queue<T>` (a max-heap by default).",
      importantPoints = listOf(
        "FIFO: First pushed element is processed first.",
        "Read `q.front()` before calling `q.pop()`.",
        "`priority_queue<T>` always keeps the largest item on `top()`."
      ),
      syntax = """queue<string> q;
q.push("Task1");
cout << q.front(); q.pop();""",
      exampleSummary = "Process a task queue in FIFO arrival order.",
      workingProgram = """#include <iostream>
#include <queue>
using namespace std;

int main() {
    queue<int> q;
    q.push(10); q.push(20); q.push(30);
    while (!q.empty()) {
        cout << q.front() << " ";
        q.pop();
    }
    return 0;
}""",
      expectedOutput = "10 20 30 ",
      lineByLineExplanation = listOf(
        CppLineExplanation("q.front()", "Reads the earliest inserted item (10 first, then 20, then 30).")
      ),
      realWorldApplications = listOf("Task schedulers, Breadth-First Search (BFS), and message brokers"),
      commonErrors = listOf("Calling `q.top()` on `std::queue` instead of `q.front()`."),
      practiceQuestions = listOf("Print elements from a `priority_queue<int>` containing `{5, 1, 9, 3}`."),
      mcq = CppLessonMcq(
        question = "Which method reads the next element to be removed from a `std::queue`?",
        options = listOf("top()", "front()", "peek()", "head()"),
        correctIndex = 1,
        explanation = "`std::queue` uses `front()` (not `top()`, which belongs to `stack` and `priority_queue`)."
      )
    ),
    CppLesson(
      id = "cpp_a_29",
      number = 29,
      level = CppLevel.ADVANCED,
      topicName = "Iterators",
      introduction = "Iterators act like smart generalized pointers bridging every STL container to every STL algorithm.",
      definition = "An iterator is an object that points to an element inside a container and allows traversing elements (`++it`), reading (`*it`), and bounding ranges (`begin()`, `end()`).",
      detailedExplanation = "Notice `end()` points ONE PAST the last element (half-open range `[begin, end)`). Range-based `for` loops actually desugar to iterators under the hood, and `cbegin()`/`cend()` enforce read-only access.",
      importantPoints = listOf(
        "`c.begin()` points to first element; `c.end()` points past the last element.",
        "Dereference with `*it`, advance with `++it`.",
        "Caution: modifying a `vector` (like `push_back`) can invalidate active iterators."
      ),
      syntax = """for (auto it = v.begin(); it != v.end(); ++it) {
    cout << *it << " ";
}""",
      exampleSummary = "Traverse and reverse-iterate a vector using iterators.",
      workingProgram = """#include <iostream>
#include <vector>
using namespace std;

int main() {
    vector<int> v = {10, 20, 30};
    for (auto it = v.rbegin(); it != v.rend(); ++it) {
        cout << *it << " ";
    }
    return 0;
}""",
      expectedOutput = "30 20 10 ",
      lineByLineExplanation = listOf(
        CppLineExplanation("v.rbegin() .. v.rend()", "Reverse iterators step backward from last element to first."),
        CppLineExplanation("*it", "Dereferences current iterator position.")
      ),
      realWorldApplications = listOf("Decoupling generic algorithms like `std::sort` from container internals"),
      commonErrors = listOf("Dereferencing `v.end()` (past-the-end sentinel, never holds an element!)."),
      practiceQuestions = listOf("Use `find(v.begin(), v.end(), 20)` and erase that element with `v.erase(it)`."),
      mcq = CppLessonMcq(
        question = "What does `container.end()` point to in C++ STL?",
        options = listOf("The last valid element", "One position past the last element", "The first element", "Always nullptr"),
        correctIndex = 1,
        explanation = "STL ranges are half-open `[begin, end)`, so `end()` points just past the final element."
      )
    ),
    CppLesson(
      id = "cpp_a_30",
      number = 30,
      level = CppLevel.ADVANCED,
      topicName = "Lambda Expressions",
      introduction = "Passing custom rules to `sort()` or callbacks used to require tiny throwaway helper functions—lambdas write them inline cleanly.",
      definition = "A lambda expression (C++11+) is an anonymous inline function object written directly at the point of use with syntax `[capture](params) { body }`.",
      detailedExplanation = "The capture clause `[...]` lets the lambda access surrounding local variables by value `[x]`, by reference `[&x]`, or capture all `[=]` / `[&]`. Lambdas optimize into zero-overhead functor structs.",
      importantPoints = listOf(
        "Syntax: `[capture](parameters) -> returnType { body }`.",
        "`[&]` captures locals by reference; `[=]` captures by copy.",
        "Ideal for `std::sort`, `count_if`, `find_if`, and async callbacks."
      ),
      syntax = """sort(v.begin(), v.end(), [](int a, int b) { return a > b; });""",
      exampleSummary = "Sort descending and count elements matching a threshold using lambdas.",
      workingProgram = """#include <iostream>
#include <vector>
#include <algorithm>
using namespace std;

int main() {
    vector<int> nums = {3, 8, 1, 9, 4};
    int limit = 4;
    sort(nums.begin(), nums.end(), [](int a, int b) { return a > b; });
    int high = count_if(nums.begin(), nums.end(), [limit](int x) { return x > limit; });
    cout << "Top: " << nums.front() << ", >4 Count: " << high;
    return 0;
}""",
      expectedOutput = "Top: 9, >4 Count: 2",
      lineByLineExplanation = listOf(
        CppLineExplanation("[](int a, int b) { return a > b; }", "Custom descending comparator lambda."),
        CppLineExplanation("[limit](int x) { return x > limit; }", "Captures `limit` by value to count numbers > 4 (8 and 9).")
      ),
      realWorldApplications = listOf("Custom sorting, STL predicates, and event listeners"),
      commonErrors = listOf("Dangling reference if a `[&]` lambda outlives a local variable it captured."),
      practiceQuestions = listOf("Write a lambda that doubles a captured integer `total` by reference."),
      mcq = CppLessonMcq(
        question = "In a C++ lambda `[&count](int x) { count += x; }`, what does `[&count]` mean?",
        options = listOf("Ignore count", "Capture `count` by reference so mutations affect the original", "Copy `count` as const", "Pass `count` as template"),
        correctIndex = 1,
        explanation = "`&` inside the capture brackets captures the outer variable by reference."
      )
    ),
    CppLesson(
      id = "cpp_a_31",
      number = 31,
      level = CppLevel.ADVANCED,
      topicName = "Smart Pointers",
      introduction = "Modern C++ eliminates manual `delete` memory leaks almost completely using RAII Smart Pointers.",
      definition = "Smart pointers (`unique_ptr`, `shared_ptr`, `weak_ptr` in `<memory>`) are wrapper objects that own heap memory and automatically call `delete` when no longer needed.",
      detailedExplanation = "Always prefer `make_unique<T>(...)` for single exclusive ownership (`unique_ptr` cannot be copied, only `std::move`d). Use `make_shared<T>(...)` when multiple owners share an object via reference counting, and `weak_ptr` to break reference cycles.",
      importantPoints = listOf(
        "`unique_ptr`: Exclusive single owner, zero overhead, move-only.",
        "`shared_ptr`: Reference-counted shared ownership.",
        "Use `make_unique` / `make_shared` instead of raw `new`."
      ),
      syntax = """#include <memory>
auto ptr = make_unique<int>(42);""",
      exampleSummary = "Use unique_ptr and shared_ptr safely without manual delete.",
      workingProgram = """#include <iostream>
#include <memory>
using namespace std;

int main() {
    auto u = make_unique<int>(99);
    auto s1 = make_shared<string>("Pbrain");
    auto s2 = s1;
    cout << *u << " | " << *s1 << " (Refs: " << s1.use_count() << ")";
    return 0;
}""",
      expectedOutput = "99 | Pbrain (Refs: 2)",
      lineByLineExplanation = listOf(
        CppLineExplanation("make_unique<int>(99);", "Owns heap int exclusively; freed automatically on scope exit."),
        CppLineExplanation("s1.use_count()", "Reference count is 2 because both s1 and s2 share ownership.")
      ),
      realWorldApplications = listOf("Leak-free Modern C++ engines, resource caches, and tree nodes"),
      commonErrors = listOf("Creating cyclic `shared_ptr` references without `weak_ptr` (causing leaks)."),
      practiceQuestions = listOf("Transfer ownership between two `unique_ptr<int>` using `std::move`."),
      mcq = CppLessonMcq(
        question = "Which smart pointer enforces exclusive (single) ownership with zero runtime overhead over raw pointers?",
        options = listOf("shared_ptr", "unique_ptr", "weak_ptr", "auto_ptr"),
        correctIndex = 1,
        explanation = "`std::unique_ptr` gives exclusive ownership and cannot be copied, automatically freeing on destruction."
      )
    ),
    CppLesson(
      id = "cpp_a_32",
      number = 32,
      level = CppLevel.ADVANCED,
      topicName = "Namespaces",
      introduction = "When two libraries both define a `Parser` or `connect()` function, namespaces stop naming collisions cold.",
      definition = "A `namespace` wraps identifiers (functions, classes, variables) under a named logical scope accessed via the scope resolution operator `::`.",
      detailedExplanation = "All C++ standard library symbols live inside `namespace std`. In large headers, avoid `using namespace std;` globally so names don't clash—prefer `std::cout` or scoped `using` inside `.cpp` files. C++17 supports compact nested syntax `namespace Pbrain::Math {}`.",
      importantPoints = listOf(
        "Avoids name collisions in multi-library projects.",
        "Access members via `NamespaceName::symbol`.",
        "Never put `using namespace std;` inside public header `.h` files."
      ),
      syntax = """namespace Pbrain {
    int version() { return 2; }
}""",
      exampleSummary = "Separate two identically named `compute()` functions with namespaces.",
      workingProgram = """#include <iostream>
using namespace std;

namespace Physics { int calc(int m) { return m * 10; } }
namespace Finance { int calc(int m) { return m * 2; } }

int main() {
    cout << Physics::calc(5) << " | " << Finance::calc(5);
    return 0;
}""",
      expectedOutput = "50 | 10",
      lineByLineExplanation = listOf(
        CppLineExplanation("Physics::calc(5)", "Calls Physics namespace version -> 50."),
        CppLineExplanation("Finance::calc(5)", "Calls Finance namespace version -> 10 with zero collision.")
      ),
      realWorldApplications = listOf("Separating SDK modules (`std::`, `cv::`, `Eigen::`, `Pbrain::`)"),
      commonErrors = listOf("Polluting header files with `using namespace std;`."),
      practiceQuestions = listOf("Create nested `namespace App::Utils` containing a helper function."),
      mcq = CppLessonMcq(
        question = "Which operator accesses a function inside a namespace (`std::cout`)?",
        options = listOf(".", "->", "::", ":"),
        correctIndex = 2,
        explanation = "`::` is the Scope Resolution Operator used to qualify namespaces and static class members."
      )
    ),
    CppLesson(
      id = "cpp_a_33",
      number = 33,
      level = CppLevel.ADVANCED,
      topicName = "Modern C++ Features",
      introduction = "Modern C++ (C++11 through C++23/26) feels dramatically cleaner, safer, and more expressive than old C++98.",
      definition = "Modern C++ encompasses features like `auto`, range-based `for`, `constexpr`, structured bindings, `std::optional`, `std::string_view`, `ranges`, and smart pointers.",
      detailedExplanation = "`auto` reduces verbose iterator types; `std::optional<T>` cleanly models 'value or missing' without sentinel `-1` or null pointers; structured bindings unpack pairs/structs cleanly; and `if constexpr` performs compile-time branching.",
      importantPoints = listOf(
        "`auto` & Range-based `for (const auto& x : items)`.",
        "`std::optional<T>` (C++17) for safe nullable returns.",
        "Structured bindings `auto [a, b] = pair;` and `std::string_view`."
      ),
      syntax = """std::optional<int> findIndex(int target);
auto [ok, code] = make_pair(true, 200);""",
      exampleSummary = "Showcase auto, structured bindings, std::optional, and range-for together.",
      workingProgram = """#include <iostream>
#include <optional>
#include <vector>
using namespace std;

optional<int> findFirstEven(const vector<int>& v) {
    for (int x : v) if (x % 2 == 0) return x;
    return nullopt;
}

int main() {
    auto res = findFirstEven({3, 7, 12, 9});
    cout << "Found Even: " << res.value_or(-1);
    return 0;
}""",
      expectedOutput = "Found Even: 12",
      lineByLineExplanation = listOf(
        CppLineExplanation("optional<int>", "Cleanly represents either an int result or `nullopt`."),
        CppLineExplanation("res.value_or(-1)", "Safely extracts 12 or falls back to -1 if empty.")
      ),
      realWorldApplications = listOf("High-reliability C++17/20 backends, Chromium, and LLVM"),
      commonErrors = listOf("Dereferencing an empty `optional` with `*opt` instead of checking `.has_value()` or `.value_or()`."),
      practiceQuestions = listOf("Test `findFirstEven({1, 3, 5})` and see `value_or(-1)` return `-1`."),
      mcq = CppLessonMcq(
        question = "Which Modern C++17 type cleanly models a return value that may or may not exist without using raw pointers?",
        options = listOf("std::vector", "std::optional<T>", "std::stack", "void*"),
        correctIndex = 1,
        explanation = "`std::optional<T>` safely encapsulates an optional value alongside `.has_value()` and `.value_or()`."
      )
    )
  )
}
