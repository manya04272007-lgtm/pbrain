package com.example.data

import com.example.model.CppLevel
import com.example.model.CppPracticeDifficulty
import com.example.model.CppPracticeProblem
import com.example.model.CppQuizQuestion
import com.example.model.CppTestCase

object CppPracticeAndQuizData {

  val practiceProblems: List<CppPracticeProblem> = listOf(
    // ---- EASY (4) ----
    CppPracticeProblem(
      id = "cpp_prac_01",
      title = "Sum of Two Integers",
      difficulty = CppPracticeDifficulty.EASY,
      topicTag = "Basic I/O",
      problemDescription = "Read two space-separated integers A and B from standard input and print their sum A + B.",
      inputFormat = "Single line containing two integers A and B.",
      outputFormat = "Single integer representing A + B.",
      sampleInput = "12 30",
      sampleOutput = "42",
      starterCode = """#include <iostream>
using namespace std;

int main() {
    long long a, b;
    if (cin >> a >> b) {
        cout << (a + b);
    }
    return 0;
}""",
      testCases = listOf(
        CppTestCase("Case 1 (Positive)", "12 30", "42"),
        CppTestCase("Case 2 (Negative & Zero)", "-5 5", "0"),
        CppTestCase("Case 3 (Large Values)", "1000000 2500000", "3500000")
      )
    ),
    CppPracticeProblem(
      id = "cpp_prac_02",
      title = "Even or Odd Classifier",
      difficulty = CppPracticeDifficulty.EASY,
      topicTag = "Conditionals",
      problemDescription = "Given an integer N, print \"Even\" if N is divisible by 2, otherwise print \"Odd\".",
      inputFormat = "A single integer N.",
      outputFormat = "Either Even or Odd.",
      sampleInput = "19",
      sampleOutput = "Odd",
      starterCode = """#include <iostream>
using namespace std;

int main() {
    int n;
    cin >> n;
    // TODO: print "Even" or "Odd"
    cout << ((n % 2 == 0) ? "Even" : "Odd");
    return 0;
}""",
      testCases = listOf(
        CppTestCase("Case 1 (Odd)", "19", "Odd"),
        CppTestCase("Case 2 (Even)", "48", "Even"),
        CppTestCase("Case 3 (Zero)", "0", "Even")
      )
    ),
    CppPracticeProblem(
      id = "cpp_prac_03",
      title = "Factorial Calculator",
      difficulty = CppPracticeDifficulty.EASY,
      topicTag = "Loops",
      problemDescription = "Compute N! (factorial of non-negative integer N, where 0 <= N <= 20).",
      inputFormat = "A single integer N.",
      outputFormat = "Single integer N!.",
      sampleInput = "5",
      sampleOutput = "120",
      starterCode = """#include <iostream>
using namespace std;

int main() {
    int n;
    cin >> n;
    unsigned long long ans = 1;
    for (int i = 2; i <= n; ++i) ans *= i;
    cout << ans;
    return 0;
}""",
      testCases = listOf(
        CppTestCase("Case 1 (5!)", "5", "120"),
        CppTestCase("Case 2 (0!)", "0", "1"),
        CppTestCase("Case 3 (10!)", "10", "3628800")
      )
    ),
    CppPracticeProblem(
      id = "cpp_prac_04",
      title = "Reverse a String",
      difficulty = CppPracticeDifficulty.EASY,
      topicTag = "Strings",
      problemDescription = "Given a single-word string S without spaces, print its exact reverse.",
      inputFormat = "A single word S.",
      outputFormat = "Reversed string S.",
      sampleInput = "pbrain",
      sampleOutput = "niarbp",
      starterCode = """#include <iostream>
#include <string>
#include <algorithm>
using namespace std;

int main() {
    string s;
    cin >> s;
    reverse(s.begin(), s.end());
    cout << s;
    return 0;
}""",
      testCases = listOf(
        CppTestCase("Case 1", "pbrain", "niarbp"),
        CppTestCase("Case 2", "cpp", "ppc"),
        CppTestCase("Case 3 (Palindrome)", "radar", "radar")
      )
    ),

    // ---- MEDIUM (4) ----
    CppPracticeProblem(
      id = "cpp_prac_05",
      title = "Array Maximum & Minimum Difference",
      difficulty = CppPracticeDifficulty.MEDIUM,
      topicTag = "Arrays",
      problemDescription = "Given N integers, compute max(arr) - min(arr).",
      inputFormat = "First line: N. Second line: N space-separated integers.",
      outputFormat = "Single integer equal to (max - min).",
      sampleInput = "5\n4 10 2 8 6",
      sampleOutput = "8",
      starterCode = """#include <iostream>
#include <vector>
#include <algorithm>
using namespace std;

int main() {
    int n;
    cin >> n;
    vector<int> a(n);
    for (int &x : a) cin >> x;
    auto [mn, mx] = minmax_element(a.begin(), a.end());
    cout << (*mx - *mn);
    return 0;
}""",
      testCases = listOf(
        CppTestCase("Case 1", "5\n4 10 2 8 6", "8"),
        CppTestCase("Case 2 (Negative)", "4\n-10 -3 0 5", "15"),
        CppTestCase("Case 3 (Single)", "1\n42", "0")
      )
    ),
    CppPracticeProblem(
      id = "cpp_prac_06",
      title = "Check Palindrome Ignore Case",
      difficulty = CppPracticeDifficulty.MEDIUM,
      topicTag = "Strings & Logic",
      problemDescription = "Determine whether a word S is a palindrome ignoring uppercase vs lowercase differences. Print YES or NO.",
      inputFormat = "Single word string S.",
      outputFormat = "YES or NO.",
      sampleInput = "Madam",
      sampleOutput = "YES",
      starterCode = """#include <iostream>
#include <string>
#include <cctype>
using namespace std;

int main() {
    string s;
    cin >> s;
    int l = 0, r = static_cast<int>(s.size()) - 1;
    bool ok = true;
    while (l < r) {
        if (tolower(static_cast<unsigned char>(s[l++])) !=
            tolower(static_cast<unsigned char>(s[r--]))) {
            ok = false;
            break;
        }
    }
    cout << (ok ? "YES" : "NO");
    return 0;
}""",
      testCases = listOf(
        CppTestCase("Case 1", "Madam", "YES"),
        CppTestCase("Case 2", "Hello", "NO"),
        CppTestCase("Case 3", "RaceCar", "YES")
      )
    ),
    CppPracticeProblem(
      id = "cpp_prac_07",
      title = "Count Prime Numbers up to N",
      difficulty = CppPracticeDifficulty.MEDIUM,
      topicTag = "Number Theory",
      problemDescription = "Given integer N (1 <= N <= 10000), output the count of prime numbers <= N.",
      inputFormat = "Single integer N.",
      outputFormat = "Count of primes in range [2, N].",
      sampleInput = "10",
      sampleOutput = "4",
      starterCode = """#include <iostream>
#include <vector>
using namespace std;

int main() {
    int n;
    cin >> n;
    if (n < 2) { cout << 0; return 0; }
    vector<bool> isPrime(n + 1, true);
    isPrime[0] = isPrime[1] = false;
    for (int p = 2; p * p <= n; ++p) {
        if (isPrime[p]) {
            for (int m = p * p; m <= n; m += p) isPrime[m] = false;
        }
    }
    int cnt = 0;
    for (bool b : isPrime) if (b) ++cnt;
    cout << cnt;
    return 0;
}""",
      testCases = listOf(
        CppTestCase("Case 1 (N=10)", "10", "4"),
        CppTestCase("Case 2 (N=1)", "1", "0"),
        CppTestCase("Case 3 (N=100)", "100", "25")
      )
    ),
    CppPracticeProblem(
      id = "cpp_prac_08",
      title = "Two Sum Indices (STL Unordered Map)",
      difficulty = CppPracticeDifficulty.MEDIUM,
      topicTag = "STL unordered_map",
      problemDescription = "Given N integers and a target T, find two distinct indices i < j such that a[i] + a[j] == T. Print `i j`.",
      inputFormat = "N and T on line 1, followed by N integers on line 2.",
      outputFormat = "Two 0-based space-separated indices `i j`.",
      sampleInput = "4 9\n2 7 11 15",
      sampleOutput = "0 1",
      starterCode = """#include <iostream>
#include <vector>
#include <unordered_map>
using namespace std;

int main() {
    int n, target;
    cin >> n >> target;
    vector<int> a(n);
    for (int &x : a) cin >> x;
    unordered_map<int, int> seen;
    for (int i = 0; i < n; ++i) {
        int need = target - a[i];
        if (seen.count(need)) {
            cout << seen[need] << " " << i;
            return 0;
        }
        seen[a[i]] = i;
    }
    return 0;
}""",
      testCases = listOf(
        CppTestCase("Case 1", "4 9\n2 7 11 15", "0 1"),
        CppTestCase("Case 2", "3 6\n3 2 4", "1 2"),
        CppTestCase("Case 3", "4 10\n1 5 3 5", "1 3")
      )
    ),

    // ---- HARD (4) ----
    CppPracticeProblem(
      id = "cpp_prac_09",
      title = "Balanced Parentheses Checker",
      difficulty = CppPracticeDifficulty.HARD,
      topicTag = "STL Stack",
      problemDescription = "Given a string containing '(', ')', '{', '}', '[', ']', print VALID if brackets close properly in LIFO order, otherwise INVALID.",
      inputFormat = "Single bracket string S.",
      outputFormat = "VALID or INVALID.",
      sampleInput = "({[]})",
      sampleOutput = "VALID",
      starterCode = """#include <iostream>
#include <stack>
#include <string>
using namespace std;

int main() {
    string s;
    cin >> s;
    stack<char> st;
    for (char c : s) {
        if (c == '(' || c == '{' || c == '[') {
            st.push(c);
        } else {
            if (st.empty()) { cout << "INVALID"; return 0; }
            char top = st.top(); st.pop();
            if ((c == ')' && top != '(') ||
                (c == '}' && top != '{') ||
                (c == ']' && top != '[')) {
                cout << "INVALID";
                return 0;
            }
        }
    }
    cout << (st.empty() ? "VALID" : "INVALID");
    return 0;
}""",
      testCases = listOf(
        CppTestCase("Case 1 (Nested)", "({[]})", "VALID"),
        CppTestCase("Case 2 (Mismatched)", "([)]", "INVALID"),
        CppTestCase("Case 3 (Unclosed)", "(()", "INVALID")
      )
    ),
    CppPracticeProblem(
      id = "cpp_prac_10",
      title = "Kadane's Maximum Subarray Sum",
      difficulty = CppPracticeDifficulty.HARD,
      topicTag = "Dynamic Programming",
      problemDescription = "Find the largest sum among all non-empty contiguous subarrays in O(N) time.",
      inputFormat = "Line 1: N. Line 2: N integers (can include negatives).",
      outputFormat = "Single integer maximum subarray sum.",
      sampleInput = "9\n-2 1 -3 4 -1 2 1 -5 4",
      sampleOutput = "6",
      starterCode = """#include <iostream>
#include <vector>
#include <algorithm>
using namespace std;

int main() {
    int n;
    cin >> n;
    vector<long long> a(n);
    for (long long &x : a) cin >> x;
    long long best = a[0], cur = a[0];
    for (int i = 1; i < n; ++i) {
        cur = max(a[i], cur + a[i]);
        best = max(best, cur);
    }
    cout << best;
    return 0;
}""",
      testCases = listOf(
        CppTestCase("Case 1 (Mixed)", "9\n-2 1 -3 4 -1 2 1 -5 4", "6"),
        CppTestCase("Case 2 (All Negative)", "4\n-5 -2 -9 -3", "-2"),
        CppTestCase("Case 3 (All Positive)", "3\n3 4 5", "12")
      )
    ),
    CppPracticeProblem(
      id = "cpp_prac_11",
      title = "Merge K-Sorted Order & Deduplicate",
      difficulty = CppPracticeDifficulty.HARD,
      topicTag = "STL Set / Sorting",
      problemDescription = "Read N integers (which may repeat) and print unique elements in ascending sorted order separated by a single space.",
      inputFormat = "N on line 1, N integers on line 2.",
      outputFormat = "Sorted unique integers separated by spaces.",
      sampleInput = "7\n5 1 3 5 2 1 9",
      sampleOutput = "1 2 3 5 9",
      starterCode = """#include <iostream>
#include <set>
using namespace std;

int main() {
    int n, x;
    cin >> n;
    set<int> s;
    for (int i = 0; i < n; ++i) {
        cin >> x;
        s.insert(x);
    }
    bool first = true;
    for (int v : s) {
        if (!first) cout << " ";
        cout << v;
        first = false;
    }
    return 0;
}""",
      testCases = listOf(
        CppTestCase("Case 1", "7\n5 1 3 5 2 1 9", "1 2 3 5 9"),
        CppTestCase("Case 2 (All Equal)", "4\n7 7 7 7", "7"),
        CppTestCase("Case 3 (Negatives)", "5\n-1 -5 0 -1 3", "-5 -1 0 3")
      )
    ),
    CppPracticeProblem(
      id = "cpp_prac_12",
      title = "Binary Search on Rotated / Sorted Data",
      difficulty = CppPracticeDifficulty.HARD,
      topicTag = "Algorithms & Binary Search",
      problemDescription = "Given N sorted integers and Q target queries, print the 0-based index of each query using binary search, or -1 if absent.",
      inputFormat = "N Q on line 1, N sorted integers on line 2, Q queries on line 3.",
      outputFormat = "Q space-separated indices or -1.",
      sampleInput = "5 3\n2 4 6 8 10\n6 7 10",
      sampleOutput = "2 -1 4",
      starterCode = """#include <iostream>
#include <vector>
#include <algorithm>
using namespace std;

int main() {
    int n, q;
    cin >> n >> q;
    vector<int> a(n);
    for (int &x : a) cin >> x;
    for (int i = 0; i < q; ++i) {
        int key;
        cin >> key;
        auto it = lower_bound(a.begin(), a.end(), key);
        int ans = (it != a.end() && *it == key) ? static_cast<int>(it - a.begin()) : -1;
        if (i > 0) cout << " ";
        cout << ans;
    }
    return 0;
}""",
      testCases = listOf(
        CppTestCase("Case 1", "5 3\n2 4 6 8 10\n6 7 10", "2 -1 4"),
        CppTestCase("Case 2", "4 2\n1 3 5 7\n1 9", "0 -1"),
        CppTestCase("Case 3", "3 2\n10 20 30\n5 30", "-1 2")
      )
    )
  )

  // ---- QUIZZES (45 Total: 15 Beginner, 15 Intermediate, 15 Advanced) ----
  val quizQuestions: List<CppQuizQuestion> = listOf(
    // Beginner (15)
    CppQuizQuestion(
      id = "cpp_q_b01",
      level = CppLevel.BEGINNER,
      topicTag = "History",
      question = "Who created C++ and in what year did development begin at Bell Labs?",
      options = listOf("Dennis Ritchie, 1972", "Bjarne Stroustrup, 1979", "James Gosling, 1995", "Ken Thompson, 1983"),
      correctIndex = 1,
      explanation = "Bjarne Stroustrup began developing 'C with Classes' in 1979; it was renamed C++ in 1983."
    ),
    CppQuizQuestion(
      id = "cpp_q_b02",
      level = CppLevel.BEGINNER,
      topicTag = "Basics",
      question = "What was the original name of C++ when created in 1979?",
      options = listOf("Oak", "B++", "C with Classes", "Super C"),
      correctIndex = 2,
      explanation = "Stroustrup originally called it 'C with Classes' before renaming it C++ in 1983."
    ),
    CppQuizQuestion(
      id = "cpp_q_b03",
      level = CppLevel.BEGINNER,
      topicTag = "I/O",
      question = "Which header must be included to use std::cout and std::cin?",
      options = listOf("<stdio.h>", "<iostream>", "<conio.h>", "<stream>"),
      correctIndex = 1,
      explanation = "<iostream> declares standard stream objects cin, cout, and cerr."
    ),
    CppQuizQuestion(
      id = "cpp_q_b04",
      level = CppLevel.BEGINNER,
      topicTag = "Operators",
      question = "Which operator is used with cout to send output to the screen?",
      options = listOf(">> (Extraction)", "<< (Insertion)", ":: (Scope)", "-> (Arrow)"),
      correctIndex = 1,
      explanation = "The stream insertion operator << writes data into output streams like cout."
    ),
    CppQuizQuestion(
      id = "cpp_q_b05",
      level = CppLevel.BEGINNER,
      topicTag = "Data Types",
      question = "What is the typical size of a bool variable in C++?",
      options = listOf("1 byte", "4 bytes", "8 bytes", "2 bytes"),
      correctIndex = 0,
      explanation = "C++ stores bool in at least 1 addressable byte (sizeof(bool) == 1)."
    ),
    CppQuizQuestion(
      id = "cpp_q_b06",
      level = CppLevel.BEGINNER,
      topicTag = "Constants",
      question = "Which C++ keyword guarantees an expression can be evaluated at compile time?",
      options = listOf("mutable", "constexpr", "volatile", "extern"),
      correctIndex = 1,
      explanation = "constexpr guarantees compile-time constant evaluation when initialized with constant expressions."
    ),
    CppQuizQuestion(
      id = "cpp_q_b07",
      level = CppLevel.BEGINNER,
      topicTag = "Identifiers",
      question = "Which of the following is a VALID C++ identifier?",
      options = listOf("2total", "my-score", "_maxScore", "double"),
      correctIndex = 2,
      explanation = "Identifiers can start with a letter or underscore, not digits, and cannot contain '-' or match keywords."
    ),
    CppQuizQuestion(
      id = "cpp_q_b08",
      level = CppLevel.BEGINNER,
      topicTag = "Operators",
      question = "What is the output of cout << (7 / 2); in C++?",
      options = listOf("3.5", "3", "4", "Compile Error"),
      correctIndex = 1,
      explanation = "Dividing two integers (int / int) performs integer division and truncates .5 to 3."
    ),
    CppQuizQuestion(
      id = "cpp_q_b09",
      level = CppLevel.BEGINNER,
      topicTag = "Loops",
      question = "Which loop is guaranteed to execute its body at least once even if the condition is false?",
      options = listOf("for loop", "while loop", "do-while loop", "range-based for"),
      correctIndex = 2,
      explanation = "A do-while loop checks its condition at the bottom after running the body once."
    ),
    CppQuizQuestion(
      id = "cpp_q_b10",
      level = CppLevel.BEGINNER,
      topicTag = "Control Flow",
      question = "What does the 'continue' statement do inside a loop?",
      options = listOf("Terminates the entire program", "Exits the loop immediately", "Skips the remaining statements of the current iteration and jumps to the next check", "Restarts from main()"),
      correctIndex = 2,
      explanation = "continue skips the rest of the current iteration and proceeds with the next loop cycle."
    ),
    CppQuizQuestion(
      id = "cpp_q_b11",
      level = CppLevel.BEGINNER,
      topicTag = "Switch",
      question = "If 'break' is omitted at the end of a matched switch case, what happens?",
      options = listOf("Compilation fails", "Execution falls through into the next case automatically", "Program exits", "Switch repeats from top"),
      correctIndex = 1,
      explanation = "Without break (or return), control falls through sequentially into subsequent case labels."
    ),
    CppQuizQuestion(
      id = "cpp_q_b12",
      level = CppLevel.BEGINNER,
      topicTag = "Operators",
      question = "What is the difference between = and == in C++?",
      options = listOf("No difference", "= compares values; == assigns values", "= assigns values; == checks equality", "== is only for strings"),
      correctIndex = 2,
      explanation = "Single = is assignment; double == is the relational equality comparison operator."
    ),
    CppQuizQuestion(
      id = "cpp_q_b13",
      level = CppLevel.BEGINNER,
      topicTag = "Code Trace",
      question = "What does the following snippet print?",
      codeSnippet = "int a = 5;\ncout << ++a;",
      options = listOf("5", "6", "4", "Undefined"),
      correctIndex = 1,
      explanation = "Prefix ++a increments a first (to 6) and then returns the updated value 6."
    ),
    CppQuizQuestion(
      id = "cpp_q_b14",
      level = CppLevel.BEGINNER,
      topicTag = "Logical",
      question = "In `if (a != 0 && b / a > 2)`, why doesn't `a = 0` crash with divide-by-zero?",
      options = listOf("Compiler deletes b / a", "&& uses short-circuit evaluation", "Integer division by 0 returns 0", "b becomes 0"),
      correctIndex = 1,
      explanation = "Logical && short-circuits: when left side (a != 0) is false, right side is never evaluated."
    ),
    CppQuizQuestion(
      id = "cpp_q_b15",
      level = CppLevel.BEGINNER,
      topicTag = "Standards",
      question = "In which year was the first commercial release of C++ launched?",
      options = listOf("1979", "1983", "1985", "1998"),
      correctIndex = 2,
      explanation = "Cfront 1.0 and 'The C++ Programming Language' were released commercially in 1985."
    ),

    // Intermediate (15)
    CppQuizQuestion(
      id = "cpp_q_i01",
      level = CppLevel.INTERMEDIATE,
      topicTag = "Arrays",
      question = "In C++, what is the valid index range for `int arr[10];`?",
      options = listOf("1 to 10", "0 to 10", "0 to 9", "-1 to 9"),
      correctIndex = 2,
      explanation = "Zero-based indexing gives valid indices 0 through size - 1 (0..9)."
    ),
    CppQuizQuestion(
      id = "cpp_q_i02",
      level = CppLevel.INTERMEDIATE,
      topicTag = "Strings",
      question = "How do you safely read an entire line including spaces into a std::string s?",
      options = listOf("cin >> s;", "getline(cin, s);", "scanf(\"%s\", &s);", "readLine(s);"),
      correctIndex = 1,
      explanation = "cin >> stops at whitespace, whereas getline(cin, s) reads up to newline."
    ),
    CppQuizQuestion(
      id = "cpp_q_i03",
      level = CppLevel.INTERMEDIATE,
      topicTag = "Pointers",
      question = "Which modern C++ literal represents a type-safe null pointer?",
      options = listOf("void*", "0", "nullptr", "NONE"),
      correctIndex = 2,
      explanation = "Introduced in C++11, nullptr has pointer-specific type std::nullptr_t and avoids integer overload ambiguity."
    ),
    CppQuizQuestion(
      id = "cpp_q_i04",
      level = CppLevel.INTERMEDIATE,
      topicTag = "References",
      question = "Which statement about a C++ reference (`int &ref = x;`) is TRUE?",
      options = listOf("It can be left uninitialized", "It can be reassigned to alias a different variable later", "It must be initialized upon declaration and stays bound to x", "It occupies a heap allocation"),
      correctIndex = 2,
      explanation = "References cannot be null, must be bound on creation, and cannot be rebound later."
    ),
    CppQuizQuestion(
      id = "cpp_q_i05",
      level = CppLevel.INTERMEDIATE,
      topicTag = "Memory",
      question = "If memory is allocated using `int *p = new int[50];`, how MUST it be released?",
      options = listOf("delete p;", "delete[] p;", "free(p);", "clear p;"),
      correctIndex = 1,
      explanation = "Array allocations with new[] must always be paired with delete[] to avoid undefined behavior."
    ),
    CppQuizQuestion(
      id = "cpp_q_i06",
      level = CppLevel.INTERMEDIATE,
      topicTag = "Functions",
      question = "Can two overloaded functions differ ONLY by their return type?",
      options = listOf("Yes always", "Only inside namespaces", "No, parameter types or counts must differ", "Yes if marked inline"),
      correctIndex = 2,
      explanation = "Function overloading resolves by parameter list signature, not by return type alone."
    ),
    CppQuizQuestion(
      id = "cpp_q_i07",
      level = CppLevel.INTERMEDIATE,
      topicTag = "Default Arguments",
      question = "Where must default parameter values be placed in a C++ function signature?",
      options = listOf("At the leftmost parameters", "Anywhere randomly", "From right to left (trailing parameters)", "Only on return type"),
      correctIndex = 2,
      explanation = "Once a parameter has a default argument, every parameter to its right must also have defaults."
    ),
    CppQuizQuestion(
      id = "cpp_q_i08",
      level = CppLevel.INTERMEDIATE,
      topicTag = "Access Specifiers",
      question = "What is the default member access specifier inside a C++ `class` vs `struct`?",
      options = listOf("Both public", "Class is private; Struct is public", "Class is public; Struct is private", "Both protected"),
      correctIndex = 1,
      explanation = "class members default to private, whereas struct members default to public."
    ),
    CppQuizQuestion(
      id = "cpp_q_i09",
      level = CppLevel.INTERMEDIATE,
      topicTag = "Constructors",
      question = "When is a destructor (`~ClassName()`) invoked for a stack-allocated local object?",
      options = listOf("Manually only", "When its enclosing scope exits", "Before constructor runs", "Only when new is called"),
      correctIndex = 1,
      explanation = "C++ automatically executes destructors deterministically when automatic objects leave scope."
    ),
    CppQuizQuestion(
      id = "cpp_q_i10",
      level = CppLevel.INTERMEDIATE,
      topicTag = "Static",
      question = "Can a `static` member function directly access non-static instance fields without an object?",
      options = listOf("Yes", "No, because static functions have no `this` pointer", "Only in public mode", "Only for ints"),
      correctIndex = 1,
      explanation = "Static member functions belong to the class itself and receive no `this` instance pointer."
    ),
    CppQuizQuestion(
      id = "cpp_q_i11",
      level = CppLevel.INTERMEDIATE,
      topicTag = "Friend",
      question = "Which statement is true about a `friend` function?",
      options = listOf("It is inherited by child classes", "It is invoked using dot notation obj.friendFunc()", "It is a non-member granted access to private/protected members", "It breaks const-correctness automatically"),
      correctIndex = 2,
      explanation = "Friendship is granted explicitly by the class, is not symmetric or transitive, and is not inherited."
    ),
    CppQuizQuestion(
      id = "cpp_q_i12",
      level = CppLevel.INTERMEDIATE,
      topicTag = "Enums",
      question = "Why is `enum class Color { Red, Green };` preferred over unscoped `enum` in Modern C++?",
      options = listOf("It prevents name collisions and accidental implicit int conversion", "It runs faster at runtime", "It supports floating point values", "It allocates on heap"),
      correctIndex = 0,
      explanation = "Scoped enum class wraps enumerators inside Color::Red and prevents implicit int mixing."
    ),
    CppQuizQuestion(
      id = "cpp_q_i13",
      level = CppLevel.INTERMEDIATE,
      topicTag = "Recursion",
      question = "What error occurs if a recursive function lacks a reachable base case?",
      options = listOf("Syntax error", "Stack overflow crash", "Heap fragmentation only", "Zero output cleanly"),
      correctIndex = 1,
      explanation = "Each nested call allocates a stack frame until the call stack exceeds OS memory limits."
    ),
    CppQuizQuestion(
      id = "cpp_q_i14",
      level = CppLevel.INTERMEDIATE,
      topicTag = "Pointers",
      question = "What does `*ptr` evaluate to if `int x = 15; int *ptr = &x;`?",
      options = listOf("Address of x", "Address of ptr", "15", "0"),
      correctIndex = 2,
      explanation = "Dereferencing *ptr accesses the stored integer value 15 at address &x."
    ),
    CppQuizQuestion(
      id = "cpp_q_i15",
      level = CppLevel.INTERMEDIATE,
      topicTag = "2D Arrays",
      question = "How are elements of `int m[3][4];` laid out in C++ memory?",
      options = listOf("Column-major order", "Row-major contiguous order", "Scattered linked nodes", "Reverse order"),
      correctIndex = 1,
      explanation = "C++ lays out multidimensional arrays contiguously in row-major order (row 0, then row 1...)."
    ),

    // Advanced (15)
    CppQuizQuestion(
      id = "cpp_q_a01",
      level = CppLevel.ADVANCED,
      topicTag = "Polymorphism",
      question = "Why should a base class with virtual functions declare a `virtual ~Base()` destructor?",
      options = listOf("To make sizeof(Base) smaller", "So deleting a derived object through Base* invokes the derived destructor properly", "To disable inheritance", "To enable operator overloading"),
      correctIndex = 1,
      explanation = "Without a virtual base destructor, `delete basePtr` triggers undefined behavior and skips derived cleanup."
    ),
    CppQuizQuestion(
      id = "cpp_q_a02",
      level = CppLevel.ADVANCED,
      topicTag = "Abstraction",
      question = "What makes a C++ class an Abstract Class?",
      options = listOf("Marking it with keyword `abstract`", "Containing at least one pure virtual function (`= 0`)", "Having zero constructors", "Only containing static members"),
      correctIndex = 1,
      explanation = "C++ uses `virtual ret func() = 0;` (pure virtual functions) rather than an abstract class keyword."
    ),
    CppQuizQuestion(
      id = "cpp_q_a03",
      level = CppLevel.ADVANCED,
      topicTag = "Inheritance",
      question = "Which technique solves the Diamond Problem ambiguity in multiple inheritance?",
      options = listOf("Inline inheritance", "Virtual inheritance (`class B : virtual public A`)", "Static constructors", "Operator overloading"),
      correctIndex = 1,
      explanation = "Virtual base classes ensure only one shared subobject instance of the common grandparent exists."
    ),
    CppQuizQuestion(
      id = "cpp_q_a04",
      level = CppLevel.ADVANCED,
      topicTag = "Templates",
      question = "When does C++ instantiate a function template `template <typename T>`?",
      options = listOf("At runtime via reflection", "At compile time for each concrete type used", "Inside the OS kernel", "Only when using virtual functions"),
      correctIndex = 1,
      explanation = "Templates perform compile-time code generation (static polymorphism) per type instantiation."
    ),
    CppQuizQuestion(
      id = "cpp_q_a05",
      level = CppLevel.ADVANCED,
      topicTag = "STL",
      question = "What is the time complexity of `std::unordered_map` average lookup vs `std::map` lookup?",
      options = listOf("O(N) vs O(1)", "O(1) average vs O(log N)", "Both O(N log N)", "Both O(1)"),
      correctIndex = 1,
      explanation = "unordered_map uses hash buckets for O(1) average lookup; map uses a balanced tree for O(log N) sorted lookup."
    ),
    CppQuizQuestion(
      id = "cpp_q_a06",
      level = CppLevel.ADVANCED,
      topicTag = "Smart Pointers",
      question = "How should ownership of a `std::unique_ptr<int>` be transferred to another variable?",
      options = listOf("p2 = p1;", "p2 = std::move(p1);", "p2 = p1.clone();", "swapPointers(p1);"),
      correctIndex = 1,
      explanation = "unique_ptr forbids copying to guarantee single ownership; std::move transfers ownership cleanly."
    ),
    CppQuizQuestion(
      id = "cpp_q_a07",
      level = CppLevel.ADVANCED,
      topicTag = "Move Semantics",
      question = "What type of reference binds specifically to temporary objects (rvalues)?",
      options = listOf("T&", "T*", "T&&", "const T& only"),
      correctIndex = 2,
      explanation = "Double ampersand `T&&` declares an rvalue reference used by move constructors and move assignment."
    ),
    CppQuizQuestion(
      id = "cpp_q_a08",
      level = CppLevel.ADVANCED,
      topicTag = "Lambdas",
      question = "In a C++ lambda `[&sum](int x) { sum += x; }`, what does `[&sum]` specify?",
      options = listOf("Pass sum as return type", "Capture external variable sum by reference", "Copy sum as constant", "Ignore sum"),
      correctIndex = 1,
      explanation = "Leading `&` inside capture brackets binds external variable sum by mutable reference."
    ),
    CppQuizQuestion(
      id = "cpp_q_a09",
      level = CppLevel.ADVANCED,
      topicTag = "Exceptions",
      question = "Why is `catch (const std::exception &e)` preferred over `catch (std::exception e)`?",
      options = listOf("Avoids object slicing and extra copies", "Allows mutating e", "Faster syntax only", "Required by C++98"),
      correctIndex = 0,
      explanation = "Catching by value slices derived exception subclasses; const reference preserves dynamic type cleanly."
    ),
    CppQuizQuestion(
      id = "cpp_q_a10",
      level = CppLevel.ADVANCED,
      topicTag = "Operator Overloading",
      question = "Which operator CANNOT be overloaded in C++?",
      options = listOf("+", "[]", "->", ":: (Scope Resolution)"),
      correctIndex = 2 + 1,
      explanation = "C++ forbids overloading `::`, `.`, `.*`, and `?:` ternary operator."
    ),
    CppQuizQuestion(
      id = "cpp_q_a11",
      level = CppLevel.ADVANCED,
      topicTag = "Concurrency",
      question = "Why use `std::lock_guard<std::mutex>` instead of calling `mtx.lock()` and `mtx.unlock()` manually?",
      options = listOf("It disables exceptions", "RAII guarantees unlock even if an exception or early return happens", "It doubles thread count", "It removes the need for a mutex"),
      correctIndex = 1,
      explanation = "lock_guard acquires on construction and automatically unlocks when leaving scope, preventing deadlocks."
    ),
    CppQuizQuestion(
      id = "cpp_q_a12",
      level = CppLevel.ADVANCED,
      topicTag = "C++11/14/17/20",
      question = "Which C++ standard introduced Concepts, Ranges, Coroutines, and std::format?",
      options = listOf("C++11", "C++17", "C++20", "C++03"),
      correctIndex = 2,
      explanation = "C++20 standardized Concepts, Ranges, Modules, Coroutines, <=>, and std::format."
    ),
    CppQuizQuestion(
      id = "cpp_q_a13",
      level = CppLevel.ADVANCED,
      topicTag = "STL Algorithms",
      question = "What prerequisite must a range satisfy before calling `std::binary_search(v.begin(), v.end(), key)`?",
      options = listOf("No duplicates", "Elements must already be sorted in ascending order", "Even number of items", "Allocated on stack"),
      correctIndex = 1,
      explanation = "Binary search relies on sorted ordering to discard halves accurately."
    ),
    CppQuizQuestion(
      id = "cpp_q_a14",
      level = CppLevel.ADVANCED,
      topicTag = "File Handling",
      question = "What happens if `std::ofstream out(\"log.txt\", std::ios::app);` writes to an existing file?",
      options = listOf("Deletes previous data", "Appends new output to the end without overwriting existing data", "Fails to open", "Converts text to binary"),
      correctIndex = 1,
      explanation = "std::ios::app seeks to end before every write, preserving prior content."
    ),
    CppQuizQuestion(
      id = "cpp_q_a15",
      level = CppLevel.ADVANCED,
      topicTag = "RAII",
      question = "What does the C++ acronym RAII stand for?",
      options = listOf("Runtime Array Index Initialization", "Resource Acquisition Is Initialization", "Random Access Iterator Interface", "Recursive Abstraction Inside Inheritance"),
      correctIndex = 1,
      explanation = "RAII binds resource lifetime (heap memory, files, locks) to object lifetime via constructors and destructors."
    )
  )
}
