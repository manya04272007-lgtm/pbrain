package com.example.data

import com.example.model.CppPracticalProgram
import com.example.model.CppProgramCategory

object CppProgramsPart1Data {

  val programs: List<CppPracticalProgram> = listOf(
    // ---- BASIC (1..10) ----
    CppPracticalProgram(
      id = "cpp_p_01",
      number = 1,
      title = "Hello World",
      category = CppProgramCategory.BASIC,
      difficulty = "Beginner",
      problemDescription = "Write a C++ program to print \"Welcome to Pbrain C++\" to standard output.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    cout << "Welcome to Pbrain C++";
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Welcome to Pbrain C++",
      explanation = "Includes <iostream> for console output and uses cout with the insertion operator <<."
    ),
    CppPracticalProgram(
      id = "cpp_p_02",
      number = 2,
      title = "Print User Input",
      category = CppProgramCategory.BASIC,
      difficulty = "Beginner",
      problemDescription = "Read a user's name and age from stdin and display a greeting.",
      sourceCode = """#include <iostream>
#include <string>
using namespace std;

int main() {
    string name;
    int age;
    getline(cin, name);
    cin >> age;
    cout << "Hello " << name << ", age " << age << "!" << endl;
    return 0;
}""",
      requiredInput = "Line 1: Name, Line 2: Age",
      sampleStdin = "Aarav\n20",
      expectedOutput = "Hello Aarav, age 20!",
      explanation = "Uses getline() for full names with spaces and cin >> for numeric age."
    ),
    CppPracticalProgram(
      id = "cpp_p_03",
      number = 3,
      title = "Add Two Numbers",
      category = CppProgramCategory.BASIC,
      difficulty = "Beginner",
      problemDescription = "Read two integers and print their sum.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int a, b;
    cin >> a >> b;
    cout << "Sum = " << (a + b) << endl;
    return 0;
}""",
      requiredInput = "Two integers",
      sampleStdin = "18 24",
      expectedOutput = "Sum = 42",
      explanation = "Reads two space-separated integers into a and b, then outputs a + b."
    ),
    CppPracticalProgram(
      id = "cpp_p_04",
      number = 4,
      title = "Swap Two Numbers",
      category = CppProgramCategory.BASIC,
      difficulty = "Beginner",
      problemDescription = "Swap the values of two integers using a temporary variable.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int a, b;
    cin >> a >> b;
    int temp = a;
    a = b;
    b = temp;
    cout << "After swap: a=" << a << " b=" << b << endl;
    return 0;
}""",
      requiredInput = "Two integers",
      sampleStdin = "10 25",
      expectedOutput = "After swap: a=25 b=10",
      explanation = "Stores a in temp before overwriting a with b, then assigns temp to b."
    ),
    CppPracticalProgram(
      id = "cpp_p_05",
      number = 5,
      title = "Find ASCII Value",
      category = CppProgramCategory.BASIC,
      difficulty = "Beginner",
      problemDescription = "Read a character and display its ASCII integer code.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    char ch;
    cin >> ch;
    cout << "ASCII of " << ch << " = " << static_cast<int>(ch) << endl;
    return 0;
}""",
      requiredInput = "Single character",
      sampleStdin = "A",
      expectedOutput = "ASCII of A = 65",
      explanation = "static_cast<int>(ch) safely converts a char into its numeric ASCII code."
    ),
    CppPracticalProgram(
      id = "cpp_p_06",
      number = 6,
      title = "Size of Data Types",
      category = CppProgramCategory.BASIC,
      difficulty = "Beginner",
      problemDescription = "Display memory size in bytes for char, int, float, double, and bool using sizeof.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    cout << "bool: " << sizeof(bool) << " byte\n";
    cout << "char: " << sizeof(char) << " byte\n";
    cout << "int: " << sizeof(int) << " bytes\n";
    cout << "float: " << sizeof(float) << " bytes\n";
    cout << "double: " << sizeof(double) << " bytes\n";
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "bool: 1 byte\nchar: 1 byte\nint: 4 bytes\nfloat: 4 bytes\ndouble: 8 bytes",
      explanation = "sizeof returns the compile-time size in bytes of each primitive C++ type."
    ),
    CppPracticalProgram(
      id = "cpp_p_07",
      number = 7,
      title = "Simple Interest",
      category = CppProgramCategory.BASIC,
      difficulty = "Beginner",
      problemDescription = "Calculate Simple Interest given Principal (P), Rate (R), and Time (T).",
      sourceCode = """#include <iostream>
#include <iomanip>
using namespace std;

int main() {
    double p, r, t;
    cin >> p >> r >> t;
    double si = (p * r * t) / 100.0;
    cout << fixed << setprecision(2) << "Simple Interest = " << si << endl;
    return 0;
}""",
      requiredInput = "Principal, Rate %, Years",
      sampleStdin = "5000 8 2",
      expectedOutput = "Simple Interest = 800.00",
      explanation = "Applies SI = (P * R * T) / 100 and formats to 2 decimal places."
    ),
    CppPracticalProgram(
      id = "cpp_p_08",
      number = 8,
      title = "Compound Interest",
      category = CppProgramCategory.BASIC,
      difficulty = "Beginner",
      problemDescription = "Compute Compound Interest compounded annually using pow().",
      sourceCode = """#include <iostream>
#include <cmath>
#include <iomanip>
using namespace std;

int main() {
    double p, r, t;
    cin >> p >> r >> t;
    double amount = p * pow(1.0 + r / 100.0, t);
    double ci = amount - p;
    cout << fixed << setprecision(2) << "Amount = " << amount << ", CI = " << ci << endl;
    return 0;
}""",
      requiredInput = "Principal, Rate %, Years",
      sampleStdin = "1000 10 2",
      expectedOutput = "Amount = 1210.00, CI = 210.00",
      explanation = "Uses <cmath> pow() for A = P(1 + R/100)^T and subtracts P to find CI."
    ),
    CppPracticalProgram(
      id = "cpp_p_09",
      number = 9,
      title = "Fahrenheit to Celsius",
      category = CppProgramCategory.BASIC,
      difficulty = "Beginner",
      problemDescription = "Convert a temperature from Fahrenheit to Celsius.",
      sourceCode = """#include <iostream>
#include <iomanip>
using namespace std;

int main() {
    double f;
    cin >> f;
    double c = (f - 32.0) * 5.0 / 9.0;
    cout << fixed << setprecision(2) << c << " C" << endl;
    return 0;
}""",
      requiredInput = "Temperature in Fahrenheit",
      sampleStdin = "98.6",
      expectedOutput = "37.00 C",
      explanation = "Uses floating-point division 5.0 / 9.0 so decimal precision is preserved."
    ),
    CppPracticalProgram(
      id = "cpp_p_10",
      number = 10,
      title = "Area of Circle",
      category = CppProgramCategory.BASIC,
      difficulty = "Beginner",
      problemDescription = "Compute the area and circumference of a circle given radius r.",
      sourceCode = """#include <iostream>
#include <iomanip>
using namespace std;

int main() {
    const double PI = 3.14159265;
    double r;
    cin >> r;
    cout << fixed << setprecision(2)
         << "Area = " << (PI * r * r)
         << ", Circumference = " << (2 * PI * r) << endl;
    return 0;
}""",
      requiredInput = "Radius (double)",
      sampleStdin = "5",
      expectedOutput = "Area = 78.54, Circumference = 31.42",
      explanation = "Defines const double PI and applies pi*r^2 and 2*pi*r."
    ),

    // ---- CONDITIONAL (11..20) ----
    CppPracticalProgram(
      id = "cpp_p_11",
      number = 11,
      title = "Even or Odd",
      category = CppProgramCategory.CONDITIONAL,
      difficulty = "Beginner",
      problemDescription = "Check whether an integer is Even or Odd using the modulus operator.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int n;
    cin >> n;
    cout << n << " is " << ((n % 2 == 0) ? "Even" : "Odd") << endl;
    return 0;
}""",
      requiredInput = "One integer",
      sampleStdin = "17",
      expectedOutput = "17 is Odd",
      explanation = "Uses ternary conditional operator with modulo 2."
    ),
    CppPracticalProgram(
      id = "cpp_p_12",
      number = 12,
      title = "Positive Negative or Zero",
      category = CppProgramCategory.CONDITIONAL,
      difficulty = "Beginner",
      problemDescription = "Determine if an integer is Positive, Negative, or Zero.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int n;
    cin >> n;
    if (n > 0) cout << "Positive\n";
    else if (n < 0) cout << "Negative\n";
    else cout << "Zero\n";
    return 0;
}""",
      requiredInput = "One integer",
      sampleStdin = "-12",
      expectedOutput = "Negative",
      explanation = "Branches using an if - else if - else ladder."
    ),
    CppPracticalProgram(
      id = "cpp_p_13",
      number = 13,
      title = "Largest of Three Numbers",
      category = CppProgramCategory.CONDITIONAL,
      difficulty = "Beginner",
      problemDescription = "Find the maximum among three integers.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int a, b, c;
    cin >> a >> b >> c;
    int largest = a;
    if (b >= a && b >= c) largest = b;
    else if (c >= a && c >= b) largest = c;
    cout << "Largest = " << largest << endl;
    return 0;
}""",
      requiredInput = "Three integers",
      sampleStdin = "14 42 29",
      expectedOutput = "Largest = 42",
      explanation = "Uses logical && to compare each candidate against the remaining two numbers."
    ),
    CppPracticalProgram(
      id = "cpp_p_14",
      number = 14,
      title = "Leap Year",
      category = CppProgramCategory.CONDITIONAL,
      difficulty = "Beginner",
      problemDescription = "Check whether a given calendar year is a Leap Year.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int year;
    cin >> year;
    bool leap = (year % 400 == 0) || (year % 4 == 0 && year % 100 != 0);
    cout << year << (leap ? " is a Leap Year" : " is Not a Leap Year") << endl;
    return 0;
}""",
      requiredInput = "Year (integer)",
      sampleStdin = "2024",
      expectedOutput = "2024 is a Leap Year",
      explanation = "A year is leap if divisible by 400, OR divisible by 4 and not by 100."
    ),
    CppPracticalProgram(
      id = "cpp_p_15",
      number = 15,
      title = "Vowel or Consonant",
      category = CppProgramCategory.CONDITIONAL,
      difficulty = "Beginner",
      problemDescription = "Identify whether an English alphabet character is a Vowel or Consonant.",
      sourceCode = """#include <iostream>
#include <cctype>
using namespace std;

int main() {
    char ch;
    cin >> ch;
    char lower = static_cast<char>(tolower(static_cast<unsigned char>(ch)));
    if (!isalpha(static_cast<unsigned char>(lower))) {
        cout << "Not an alphabet\n";
    } else if (lower=='a' || lower=='e' || lower=='i' || lower=='o' || lower=='u') {
        cout << ch << " is a Vowel\n";
    } else {
        cout << ch << " is a Consonant\n";
    }
    return 0;
}""",
      requiredInput = "One character",
      sampleStdin = "E",
      expectedOutput = "E is a Vowel",
      explanation = "Normalizes input to lowercase with tolower() before checking vowels."
    ),
    CppPracticalProgram(
      id = "cpp_p_16",
      number = 16,
      title = "Grade Calculator",
      category = CppProgramCategory.CONDITIONAL,
      difficulty = "Beginner",
      problemDescription = "Compute letter grade from marks (0 to 100).",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int marks;
    cin >> marks;
    if (marks < 0 || marks > 100) cout << "Invalid Marks\n";
    else if (marks >= 90) cout << "Grade: A+\n";
    else if (marks >= 80) cout << "Grade: A\n";
    else if (marks >= 70) cout << "Grade: B\n";
    else if (marks >= 60) cout << "Grade: C\n";
    else if (marks >= 40) cout << "Grade: D\n";
    else cout << "Grade: F\n";
    return 0;
}""",
      requiredInput = "Marks (0-100)",
      sampleStdin = "86",
      expectedOutput = "Grade: A",
      explanation = "Validates range first, then maps thresholds top-down via else-if."
    ),
    CppPracticalProgram(
      id = "cpp_p_17",
      number = 17,
      title = "Simple Calculator using Switch",
      category = CppProgramCategory.CONDITIONAL,
      difficulty = "Beginner",
      problemDescription = "Evaluate +, -, *, / on two numbers using a switch statement.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    double a, b;
    char op;
    cin >> a >> op >> b;
    switch (op) {
        case '+': cout << (a + b) << endl; break;
        case '-': cout << (a - b) << endl; break;
        case '*': cout << (a * b) << endl; break;
        case '/':
            if (b != 0) cout << (a / b) << endl;
            else cout << "Division by zero error\n";
            break;
        default: cout << "Invalid operator\n";
    }
    return 0;
}""",
      requiredInput = "num1 operator num2",
      sampleStdin = "15 * 4",
      expectedOutput = "60",
      explanation = "Switches on char op with break statements and guards against zero divisor."
    ),
    CppPracticalProgram(
      id = "cpp_p_18",
      number = 18,
      title = "Divisible by 5 and 11",
      category = CppProgramCategory.CONDITIONAL,
      difficulty = "Beginner",
      problemDescription = "Check whether an integer is divisible by both 5 and 11.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int n;
    cin >> n;
    if (n % 5 == 0 && n % 11 == 0)
        cout << n << " is divisible by both 5 and 11\n";
    else
        cout << n << " is NOT divisible by both 5 and 11\n";
    return 0;
}""",
      requiredInput = "One integer",
      sampleStdin = "55",
      expectedOutput = "55 is divisible by both 5 and 11",
      explanation = "Combines remainder checks n % 5 == 0 and n % 11 == 0 with logical AND."
    ),
    CppPracticalProgram(
      id = "cpp_p_19",
      number = 19,
      title = "Triangle Validity",
      category = CppProgramCategory.CONDITIONAL,
      difficulty = "Beginner",
      problemDescription = "Check if three side lengths can form a valid triangle using the triangle inequality.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int a, b, c;
    cin >> a >> b >> c;
    if (a > 0 && b > 0 && c > 0 && a + b > c && a + c > b && b + c > a)
        cout << "Valid Triangle\n";
    else
        cout << "Invalid Triangle\n";
    return 0;
}""",
      requiredInput = "Three positive side lengths",
      sampleStdin = "3 4 5",
      expectedOutput = "Valid Triangle",
      explanation = "Sum of any two sides must exceed the third side."
    ),
    CppPracticalProgram(
      id = "cpp_p_20",
      number = 20,
      title = "Alphabet Digit or Special Character",
      category = CppProgramCategory.CONDITIONAL,
      difficulty = "Beginner",
      problemDescription = "Classify any input character as Alphabet, Digit, or Special Character.",
      sourceCode = """#include <iostream>
#include <cctype>
using namespace std;

int main() {
    char ch;
    cin >> ch;
    unsigned char u = static_cast<unsigned char>(ch);
    if (isalpha(u)) cout << "Alphabet\n";
    else if (isdigit(u)) cout << "Digit\n";
    else cout << "Special Character\n";
    return 0;
}""",
      requiredInput = "Single character",
      sampleStdin = "#",
      expectedOutput = "Special Character",
      explanation = "Uses <cctype> functions isalpha() and isdigit() safely."
    ),

    // ---- LOOP (21..30) ----
    CppPracticalProgram(
      id = "cpp_p_21",
      number = 21,
      title = "Print 1 to N",
      category = CppProgramCategory.LOOP,
      difficulty = "Beginner",
      problemDescription = "Print integers from 1 up to N separated by spaces.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int n;
    cin >> n;
    for (int i = 1; i <= n; ++i) {
        cout << i << (i < n ? " " : "");
    }
    cout << endl;
    return 0;
}""",
      requiredInput = "Positive integer N",
      sampleStdin = "7",
      expectedOutput = "1 2 3 4 5 6 7",
      explanation = "Iterates i from 1 through N with a standard for loop."
    ),
    CppPracticalProgram(
      id = "cpp_p_22",
      number = 22,
      title = "Sum of Natural Numbers",
      category = CppProgramCategory.LOOP,
      difficulty = "Beginner",
      problemDescription = "Compute 1 + 2 + ... + N using a loop.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int n;
    long long sum = 0;
    cin >> n;
    for (int i = 1; i <= n; ++i) sum += i;
    cout << "Sum = " << sum << endl;
    return 0;
}""",
      requiredInput = "Positive integer N",
      sampleStdin = "10",
      expectedOutput = "Sum = 55",
      explanation = "Accumulates running sum inside a for loop into a 64-bit integer."
    ),
    CppPracticalProgram(
      id = "cpp_p_23",
      number = 23,
      title = "Multiplication Table",
      category = CppProgramCategory.LOOP,
      difficulty = "Beginner",
      problemDescription = "Print the multiplication table (1 to 10) for integer N.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int n;
    cin >> n;
    for (int i = 1; i <= 10; ++i) {
        cout << n << " x " << i << " = " << (n * i) << "\n";
    }
    return 0;
}""",
      requiredInput = "Integer N",
      sampleStdin = "5",
      expectedOutput = "5 x 1 = 5\n5 x 2 = 10\n...\n5 x 10 = 50",
      explanation = "Loops i from 1 to 10 and prints formatted products."
    ),
    CppPracticalProgram(
      id = "cpp_p_24",
      number = 24,
      title = "Factorial",
      category = CppProgramCategory.LOOP,
      difficulty = "Beginner",
      problemDescription = "Compute N! iteratively using a for loop.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int n;
    cin >> n;
    unsigned long long fact = 1;
    for (int i = 2; i <= n; ++i) fact *= i;
    cout << n << "! = " << fact << endl;
    return 0;
}""",
      requiredInput = "Non-negative integer N (0-20)",
      sampleStdin = "5",
      expectedOutput = "5! = 120",
      explanation = "Multiplies 1 * 2 * ... * N using unsigned long long to avoid early overflow."
    ),
    CppPracticalProgram(
      id = "cpp_p_25",
      number = 25,
      title = "Fibonacci Series",
      category = CppProgramCategory.LOOP,
      difficulty = "Beginner",
      problemDescription = "Print the first N terms of the Fibonacci sequence.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int n;
    cin >> n;
    long long a = 0, b = 1;
    for (int i = 1; i <= n; ++i) {
        cout << a << (i < n ? " " : "");
        long long next = a + b;
        a = b;
        b = next;
    }
    cout << endl;
    return 0;
}""",
      requiredInput = "Count of terms N",
      sampleStdin = "8",
      expectedOutput = "0 1 1 2 3 5 8 13",
      explanation = "Tracks previous two terms and advances them in O(1) extra memory."
    ),
    CppPracticalProgram(
      id = "cpp_p_26",
      number = 26,
      title = "Reverse Number",
      category = CppProgramCategory.LOOP,
      difficulty = "Beginner",
      problemDescription = "Reverse the digits of an integer using a while loop.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int n, rev = 0;
    cin >> n;
    while (n != 0) {
        rev = rev * 10 + (n % 10);
        n /= 10;
    }
    cout << "Reversed = " << rev << endl;
    return 0;
}""",
      requiredInput = "An integer",
      sampleStdin = "12345",
      expectedOutput = "Reversed = 54321",
      explanation = "Extracts the last digit with % 10 and shrinks n with /= 10."
    ),
    CppPracticalProgram(
      id = "cpp_p_27",
      number = 27,
      title = "Palindrome Number",
      category = CppProgramCategory.LOOP,
      difficulty = "Beginner",
      problemDescription = "Check whether a number reads the same forwards and backwards.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int n, rev = 0;
    cin >> n;
    int orig = n;
    while (n > 0) {
        rev = rev * 10 + (n % 10);
        n /= 10;
    }
    cout << orig << (orig == rev ? " is a Palindrome" : " is Not a Palindrome") << endl;
    return 0;
}""",
      requiredInput = "Non-negative integer",
      sampleStdin = "1221",
      expectedOutput = "1221 is a Palindrome",
      explanation = "Compares the saved original value with the reversed digit integer."
    ),
    CppPracticalProgram(
      id = "cpp_p_28",
      number = 28,
      title = "Count Digits",
      category = CppProgramCategory.LOOP,
      difficulty = "Beginner",
      problemDescription = "Count how many digits are present in an integer.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    long long n;
    cin >> n;
    int count = 0;
    long long temp = (n < 0) ? -n : n;
    do {
        ++count;
        temp /= 10;
    } while (temp > 0);
    cout << "Digits = " << count << endl;
    return 0;
}""",
      requiredInput = "An integer",
      sampleStdin = "987654",
      expectedOutput = "Digits = 6",
      explanation = "Uses do-while so even 0 is accurately counted as 1 digit."
    ),
    CppPracticalProgram(
      id = "cpp_p_29",
      number = 29,
      title = "Sum of Digits",
      category = CppProgramCategory.LOOP,
      difficulty = "Beginner",
      problemDescription = "Find the sum of all decimal digits in a non-negative integer.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int n, sum = 0;
    cin >> n;
    while (n > 0) {
        sum += n % 10;
        n /= 10;
    }
    cout << "Sum of digits = " << sum << endl;
    return 0;
}""",
      requiredInput = "Non-negative integer",
      sampleStdin = "4825",
      expectedOutput = "Sum of digits = 19",
      explanation = "Adds each rightmost digit obtained from n % 10."
    ),
    CppPracticalProgram(
      id = "cpp_p_30",
      number = 30,
      title = "Armstrong Number",
      category = CppProgramCategory.LOOP,
      difficulty = "Intermediate",
      problemDescription = "Check whether a number equals the sum of its digits each raised to the digit count power.",
      sourceCode = """#include <iostream>
#include <cmath>
using namespace std;

int main() {
    int n;
    cin >> n;
    int temp = n, digits = 0;
    for (int t = n; t > 0; t /= 10) ++digits;
    if (n == 0) digits = 1;
    int sum = 0;
    while (temp > 0) {
        int d = temp % 10;
        sum += static_cast<int>(round(pow(d, digits)));
        temp /= 10;
    }
    cout << n << (sum == n ? " is an Armstrong Number" : " is Not an Armstrong Number") << endl;
    return 0;
}""",
      requiredInput = "Non-negative integer",
      sampleStdin = "153",
      expectedOutput = "153 is an Armstrong Number",
      explanation = "1^3 + 5^3 + 3^3 = 1 + 125 + 27 = 153."
    ),

    // ---- NUMBER (31..40) ----
    CppPracticalProgram(
      id = "cpp_p_31",
      number = 31,
      title = "Prime Number Check",
      category = CppProgramCategory.NUMBER,
      difficulty = "Beginner",
      problemDescription = "Check if integer N is a Prime Number in O(sqrt(N)) time.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int n;
    cin >> n;
    bool prime = n > 1;
    for (int i = 2; i * i <= n; ++i) {
        if (n % i == 0) { prime = false; break; }
    }
    cout << n << (prime ? " is Prime" : " is Not Prime") << endl;
    return 0;
}""",
      requiredInput = "An integer",
      sampleStdin = "29",
      expectedOutput = "29 is Prime",
      explanation = "Tests divisors only up to sqrt(N) for optimal speed."
    ),
    CppPracticalProgram(
      id = "cpp_p_32",
      number = 32,
      title = "Prime Numbers in Range",
      category = CppProgramCategory.NUMBER,
      difficulty = "Intermediate",
      problemDescription = "Print all prime numbers between L and R inclusive.",
      sourceCode = """#include <iostream>
using namespace std;

bool isPrime(int x) {
    if (x < 2) return false;
    for (int d = 2; d * d <= x; ++d)
        if (x % d == 0) return false;
    return true;
}

int main() {
    int l, r;
    cin >> l >> r;
    for (int x = l; x <= r; ++x) {
        if (isPrime(x)) cout << x << " ";
    }
    cout << endl;
    return 0;
}""",
      requiredInput = "Lower bound L, Upper bound R",
      sampleStdin = "10 30",
      expectedOutput = "11 13 17 19 23 29 ",
      explanation = "Calls helper isPrime(x) across every integer in [L, R]."
    ),
    CppPracticalProgram(
      id = "cpp_p_33",
      number = 33,
      title = "GCD and LCM",
      category = CppProgramCategory.NUMBER,
      difficulty = "Intermediate",
      problemDescription = "Calculate Greatest Common Divisor and Least Common Multiple using Euclidean algorithm.",
      sourceCode = """#include <iostream>
using namespace std;

int gcd(int a, int b) {
    while (b != 0) {
        int r = a % b;
        a = b;
        b = r;
    }
    return a;
}

int main() {
    int a, b;
    cin >> a >> b;
    int g = gcd(a, b);
    long long lcm = (1LL * a * b) / g;
    cout << "GCD = " << g << ", LCM = " << lcm << endl;
    return 0;
}""",
      requiredInput = "Two positive integers",
      sampleStdin = "12 18",
      expectedOutput = "GCD = 6, LCM = 36",
      explanation = "Applies Euclid's remainder loop and computes LCM = (a*b)/GCD."
    ),
    CppPracticalProgram(
      id = "cpp_p_34",
      number = 34,
      title = "Power of Number",
      category = CppProgramCategory.NUMBER,
      difficulty = "Beginner",
      problemDescription = "Compute base^exponent without using std::pow.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    long long base, ans = 1;
    int exp;
    cin >> base >> exp;
    for (int i = 0; i < exp; ++i) ans *= base;
    cout << base << "^" << exp << " = " << ans << endl;
    return 0;
}""",
      requiredInput = "base and non-negative integer exponent",
      sampleStdin = "2 10",
      expectedOutput = "2^10 = 1024",
      explanation = "Multiplies ans by base exponent times iteratively."
    ),
    CppPracticalProgram(
      id = "cpp_p_35",
      number = 35,
      title = "Binary to Decimal",
      category = CppProgramCategory.NUMBER,
      difficulty = "Intermediate",
      problemDescription = "Convert a binary number (string of 0s and 1s) into base-10 decimal.",
      sourceCode = """#include <iostream>
#include <string>
using namespace std;

int main() {
    string bin;
    cin >> bin;
    long long dec = 0;
    for (char c : bin) {
        dec = dec * 2 + (c - '0');
    }
    cout << "Decimal = " << dec << endl;
    return 0;
}""",
      requiredInput = "Binary string (0/1)",
      sampleStdin = "1101",
      expectedOutput = "Decimal = 13",
      explanation = "Doubles running value and adds each bit left-to-right."
    ),
    CppPracticalProgram(
      id = "cpp_p_36",
      number = 36,
      title = "Decimal to Binary",
      category = CppProgramCategory.NUMBER,
      difficulty = "Intermediate",
      problemDescription = "Convert a non-negative decimal integer into binary representation.",
      sourceCode = """#include <iostream>
#include <string>
#include <algorithm>
using namespace std;

int main() {
    int n;
    cin >> n;
    if (n == 0) { cout << "Binary = 0\n"; return 0; }
    string bits;
    while (n > 0) {
        bits.push_back('0' + (n % 2));
        n /= 2;
    }
    reverse(bits.begin(), bits.end());
    cout << "Binary = " << bits << endl;
    return 0;
}""",
      requiredInput = "Non-negative integer",
      sampleStdin = "13",
      expectedOutput = "Binary = 1101",
      explanation = "Collects remainders modulo 2 and reverses the bit string."
    ),
    CppPracticalProgram(
      id = "cpp_p_37",
      number = 37,
      title = "Perfect Number",
      category = CppProgramCategory.NUMBER,
      difficulty = "Intermediate",
      problemDescription = "Check whether a positive integer equals the sum of its proper positive divisors.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int n, sum = 0;
    cin >> n;
    for (int i = 1; i <= n / 2; ++i) {
        if (n % i == 0) sum += i;
    }
    cout << n << (sum == n && n > 0 ? " is a Perfect Number" : " is Not a Perfect Number") << endl;
    return 0;
}""",
      requiredInput = "Positive integer",
      sampleStdin = "28",
      expectedOutput = "28 is a Perfect Number",
      explanation = "Proper divisors of 28 are 1 + 2 + 4 + 7 + 14 = 28."
    ),
    CppPracticalProgram(
      id = "cpp_p_38",
      number = 38,
      title = "Strong Number",
      category = CppProgramCategory.NUMBER,
      difficulty = "Intermediate",
      problemDescription = "Check if a number equals the sum of factorials of its digits (e.g. 1! + 4! + 5! = 145).",
      sourceCode = """#include <iostream>
using namespace std;

int factorial(int d) {
    int f = 1;
    for (int i = 2; i <= d; ++i) f *= i;
    return f;
}

int main() {
    int n, sum = 0;
    cin >> n;
    for (int t = n; t > 0; t /= 10) sum += factorial(t % 10);
    cout << n << (sum == n ? " is a Strong Number" : " is Not a Strong Number") << endl;
    return 0;
}""",
      requiredInput = "Positive integer",
      sampleStdin = "145",
      expectedOutput = "145 is a Strong Number",
      explanation = "1! + 4! + 5! = 1 + 24 + 120 = 145."
    ),
    CppPracticalProgram(
      id = "cpp_p_39",
      number = 39,
      title = "Factors of Number",
      category = CppProgramCategory.NUMBER,
      difficulty = "Beginner",
      problemDescription = "Print all positive divisors of a positive integer N.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int n;
    cin >> n;
    cout << "Factors of " << n << ": ";
    for (int i = 1; i <= n; ++i) {
        if (n % i == 0) cout << i << " ";
    }
    cout << endl;
    return 0;
}""",
      requiredInput = "Positive integer",
      sampleStdin = "24",
      expectedOutput = "Factors of 24: 1 2 3 4 6 8 12 24 ",
      explanation = "Tests divisibility n % i == 0 for every integer from 1 to n."
    ),
    CppPracticalProgram(
      id = "cpp_p_40",
      number = 40,
      title = "Pattern Printing Programs",
      category = CppProgramCategory.NUMBER,
      difficulty = "Beginner",
      problemDescription = "Print a centered star pyramid and a right-angled number triangle.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int rows;
    cin >> rows;
    for (int i = 1; i <= rows; ++i) {
        for (int s = 0; s < rows - i; ++s) cout << " ";
        for (int k = 0; k < 2 * i - 1; ++k) cout << "*";
        cout << "\n";
    }
    for (int i = 1; i <= rows; ++i) {
        for (int j = 1; j <= i; ++j) cout << j << " ";
        cout << "\n";
    }
    return 0;
}""",
      requiredInput = "Number of rows",
      sampleStdin = "4",
      expectedOutput = "   *\n  ***\n *****\n*******\n1 \n1 2 \n1 2 3 \n1 2 3 4 ",
      explanation = "Demonstrates nested loops controlling leading spaces, stars, and row indices."
    ),

    // ---- ARRAY (41..50) ----
    CppPracticalProgram(
      id = "cpp_p_41",
      number = 41,
      title = "Array Input and Output",
      category = CppProgramCategory.ARRAY,
      difficulty = "Beginner",
      problemDescription = "Read N integers into an array and print them.",
      sourceCode = """#include <iostream>
#include <vector>
using namespace std;

int main() {
    int n;
    cin >> n;
    vector<int> arr(n);
    for (int i = 0; i < n; ++i) cin >> arr[i];
    cout << "Elements: ";
    for (int x : arr) cout << x << " ";
    cout << endl;
    return 0;
}""",
      requiredInput = "N followed by N integers",
      sampleStdin = "5\n10 20 30 40 50",
      expectedOutput = "Elements: 10 20 30 40 50 ",
      explanation = "Reads elements using indexed for loop and displays them with range-for."
    ),
    CppPracticalProgram(
      id = "cpp_p_42",
      number = 42,
      title = "Sum and Average",
      category = CppProgramCategory.ARRAY,
      difficulty = "Beginner",
      problemDescription = "Calculate total sum and arithmetic average of array elements.",
      sourceCode = """#include <iostream>
#include <vector>
#include <iomanip>
using namespace std;

int main() {
    int n;
    cin >> n;
    vector<int> arr(n);
    long long sum = 0;
    for (int i = 0; i < n; ++i) {
        cin >> arr[i];
        sum += arr[i];
    }
    double avg = static_cast<double>(sum) / n;
    cout << fixed << setprecision(2) << "Sum = " << sum << ", Avg = " << avg << endl;
    return 0;
}""",
      requiredInput = "N followed by N integers",
      sampleStdin = "4\n10 20 30 40",
      expectedOutput = "Sum = 100, Avg = 25.00",
      explanation = "Casts sum to double before dividing by n to prevent integer truncation."
    ),
    CppPracticalProgram(
      id = "cpp_p_43",
      number = 43,
      title = "Largest Element",
      category = CppProgramCategory.ARRAY,
      difficulty = "Beginner",
      problemDescription = "Find the maximum value inside an integer array.",
      sourceCode = """#include <iostream>
#include <vector>
using namespace std;

int main() {
    int n;
    cin >> n;
    vector<int> a(n);
    for (int i = 0; i < n; ++i) cin >> a[i];
    int mx = a[0];
    for (int i = 1; i < n; ++i)
        if (a[i] > mx) mx = a[i];
    cout << "Largest = " << mx << endl;
    return 0;
}""",
      requiredInput = "N followed by N integers",
      sampleStdin = "5\n12 88 34 7 61",
      expectedOutput = "Largest = 88",
      explanation = "Initializes mx to a[0] and updates it whenever a larger element appears."
    ),
    CppPracticalProgram(
      id = "cpp_p_44",
      number = 44,
      title = "Smallest Element",
      category = CppProgramCategory.ARRAY,
      difficulty = "Beginner",
      problemDescription = "Find the minimum value inside an integer array.",
      sourceCode = """#include <iostream>
#include <vector>
using namespace std;

int main() {
    int n;
    cin >> n;
    vector<int> a(n);
    for (int i = 0; i < n; ++i) cin >> a[i];
    int mn = a[0];
    for (int i = 1; i < n; ++i)
        if (a[i] < mn) mn = a[i];
    cout << "Smallest = " << mn << endl;
    return 0;
}""",
      requiredInput = "N followed by N integers",
      sampleStdin = "5\n42 15 9 33 18",
      expectedOutput = "Smallest = 9",
      explanation = "Scans once in O(N) time tracking the smallest element encountered."
    ),
    CppPracticalProgram(
      id = "cpp_p_45",
      number = 45,
      title = "Second Largest Element",
      category = CppProgramCategory.ARRAY,
      difficulty = "Intermediate",
      problemDescription = "Find the second largest distinct integer in an array in a single pass.",
      sourceCode = """#include <iostream>
#include <vector>
#include <climits>
using namespace std;

int main() {
    int n;
    cin >> n;
    vector<int> a(n);
    for (int &x : a) cin >> x;
    int first = INT_MIN, second = INT_MIN;
    for (int x : a) {
        if (x > first) {
            second = first;
            first = x;
        } else if (x > second && x < first) {
            second = x;
        }
    }
    cout << "Second Largest = " << second << endl;
    return 0;
}""",
      requiredInput = "N followed by N integers",
      sampleStdin = "5\n10 50 30 50 40",
      expectedOutput = "Second Largest = 40",
      explanation = "Maintains both largest and second-largest distinct values in O(N)."
    ),
    CppPracticalProgram(
      id = "cpp_p_46",
      number = 46,
      title = "Reverse Array",
      category = CppProgramCategory.ARRAY,
      difficulty = "Beginner",
      problemDescription = "Reverse elements of an array in-place using two pointers.",
      sourceCode = """#include <iostream>
#include <vector>
#include <utility>
using namespace std;

int main() {
    int n;
    cin >> n;
    vector<int> a(n);
    for (int &x : a) cin >> x;
    int l = 0, r = n - 1;
    while (l < r) swap(a[l++], a[r--]);
    for (int x : a) cout << x << " ";
    cout << endl;
    return 0;
}""",
      requiredInput = "N followed by N integers",
      sampleStdin = "5\n1 2 3 4 5",
      expectedOutput = "5 4 3 2 1 ",
      explanation = "Swaps outer pairs inward until left meets right in O(1) extra space."
    ),
    CppPracticalProgram(
      id = "cpp_p_47",
      number = 47,
      title = "Linear Search",
      category = CppProgramCategory.ARRAY,
      difficulty = "Beginner",
      problemDescription = "Search for a target key sequentially inside an array.",
      sourceCode = """#include <iostream>
#include <vector>
using namespace std;

int main() {
    int n, key, found = -1;
    cin >> n;
    vector<int> a(n);
    for (int &x : a) cin >> x;
    cin >> key;
    for (int i = 0; i < n; ++i) {
        if (a[i] == key) { found = i; break; }
    }
    if (found != -1) cout << "Found at index " << found << endl;
    else cout << "Not found\n";
    return 0;
}""",
      requiredInput = "N, N elements, then key",
      sampleStdin = "5\n14 28 35 42 56\n35",
      expectedOutput = "Found at index 2",
      explanation = "Inspects elements sequentially in O(N) time and breaks once matched."
    ),
    CppPracticalProgram(
      id = "cpp_p_48",
      number = 48,
      title = "Binary Search",
      category = CppProgramCategory.ARRAY,
      difficulty = "Intermediate",
      problemDescription = "Search a sorted array for a target key in O(log N) time.",
      sourceCode = """#include <iostream>
#include <vector>
using namespace std;

int main() {
    int n, key, ans = -1;
    cin >> n;
    vector<int> a(n);
    for (int &x : a) cin >> x;
    cin >> key;
    int low = 0, high = n - 1;
    while (low <= high) {
        int mid = low + (high - low) / 2;
        if (a[mid] == key) { ans = mid; break; }
        if (a[mid] < key) low = mid + 1;
        else high = mid - 1;
    }
    cout << (ans != -1 ? "Found at index " + to_string(ans) : "Not found") << endl;
    return 0;
}""",
      requiredInput = "N, N sorted elements, then key",
      sampleStdin = "6\n5 12 23 34 45 56\n45",
      expectedOutput = "Found at index 4",
      explanation = "Halves search interval each step using overflow-safe mid calculation."
    ),
    CppPracticalProgram(
      id = "cpp_p_49",
      number = 49,
      title = "Bubble Sort",
      category = CppProgramCategory.ARRAY,
      difficulty = "Intermediate",
      problemDescription = "Sort an array in ascending order using Bubble Sort.",
      sourceCode = """#include <iostream>
#include <vector>
#include <utility>
using namespace std;

int main() {
    int n;
    cin >> n;
    vector<int> a(n);
    for (int &x : a) cin >> x;
    for (int i = 0; i < n - 1; ++i) {
        bool swapped = false;
        for (int j = 0; j < n - 1 - i; ++j) {
            if (a[j] > a[j + 1]) {
                swap(a[j], a[j + 1]);
                swapped = true;
            }
        }
        if (!swapped) break;
    }
    for (int x : a) cout << x << " ";
    cout << endl;
    return 0;
}""",
      requiredInput = "N followed by N integers",
      sampleStdin = "5\n64 25 12 22 11",
      expectedOutput = "11 12 22 25 64 ",
      explanation = "Repeatedly swaps adjacent inversions with early exit when already sorted."
    ),
    CppPracticalProgram(
      id = "cpp_p_50",
      number = 50,
      title = "Matrix Addition and Multiplication",
      category = CppProgramCategory.ARRAY,
      difficulty = "Intermediate",
      problemDescription = "Read two 2x2 matrices and output their Sum matrix and Product matrix.",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int a[2][2], b[2][2], sum[2][2] = {}, prod[2][2] = {};
    for (int i = 0; i < 2; ++i)
        for (int j = 0; j < 2; ++j) cin >> a[i][j];
    for (int i = 0; i < 2; ++i)
        for (int j = 0; j < 2; ++j) cin >> b[i][j];

    for (int i = 0; i < 2; ++i) {
        for (int j = 0; j < 2; ++j) {
            sum[i][j] = a[i][j] + b[i][j];
            for (int k = 0; k < 2; ++k) prod[i][j] += a[i][k] * b[k][j];
        }
    }
    cout << "Sum:\n";
    for (int i = 0; i < 2; ++i) cout << sum[i][0] << " " << sum[i][1] << "\n";
    cout << "Product:\n";
    for (int i = 0; i < 2; ++i) cout << prod[i][0] << " " << prod[i][1] << "\n";
    return 0;
}""",
      requiredInput = "4 ints for Matrix A, 4 ints for Matrix B",
      sampleStdin = "1 2 3 4\n5 6 7 8",
      expectedOutput = "Sum:\n6 8\n10 12\nProduct:\n19 22\n43 50",
      explanation = "Demonstrates 2D array indexing for element-wise sum and dot-product matrix multiplication."
    )
  )
}
