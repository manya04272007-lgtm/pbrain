package com.example.data

import com.example.model.CppPracticalProgram
import com.example.model.CppProgramCategory

object CppProgramsPart2Data {

  val programs: List<CppPracticalProgram> = listOf(
    // ---- STRING (51..60) ----
    CppPracticalProgram(
      id = "cpp_p_51",
      number = 51,
      title = "String Length",
      category = CppProgramCategory.STRING,
      difficulty = "Beginner",
      problemDescription = "Find the length of a string manually without calling length() or strlen().",
      sourceCode = """#include <iostream>
#include <string>
using namespace std;

int main() {
    string s;
    getline(cin, s);
    int len = 0;
    for (char ch : s) {
        (void)ch;
        ++len;
    }
    cout << "Length = " << len << endl;
    return 0;
}""",
      requiredInput = "One line of text",
      sampleStdin = "Pbrain C++",
      expectedOutput = "Length = 10",
      explanation = "Counts characters using a range-based for loop."
    ),
    CppPracticalProgram(
      id = "cpp_p_52",
      number = 52,
      title = "Reverse String",
      category = CppProgramCategory.STRING,
      difficulty = "Beginner",
      problemDescription = "Reverse a string in-place using two indices.",
      sourceCode = """#include <iostream>
#include <string>
#include <utility>
using namespace std;

int main() {
    string s;
    getline(cin, s);
    int l = 0, r = static_cast<int>(s.size()) - 1;
    while (l < r) swap(s[l++], s[r--]);
    cout << s << endl;
    return 0;
}""",
      requiredInput = "One line of text",
      sampleStdin = "Pbrain",
      expectedOutput = "niarbP",
      explanation = "Swaps matching ends symmetrically from outer characters inward."
    ),
    CppPracticalProgram(
      id = "cpp_p_53",
      number = 53,
      title = "Palindrome String",
      category = CppProgramCategory.STRING,
      difficulty = "Beginner",
      problemDescription = "Check whether a string reads identical forwards and backwards.",
      sourceCode = """#include <iostream>
#include <string>
using namespace std;

int main() {
    string s;
    cin >> s;
    bool ok = true;
    int l = 0, r = static_cast<int>(s.size()) - 1;
    while (l < r) {
        if (s[l++] != s[r--]) { ok = false; break; }
    }
    cout << s << (ok ? " is Palindrome" : " is Not Palindrome") << endl;
    return 0;
}""",
      requiredInput = "One word string",
      sampleStdin = "level",
      expectedOutput = "level is Palindrome",
      explanation = "Compares mirrored pairs s[l] and s[r] moving inward."
    ),
    CppPracticalProgram(
      id = "cpp_p_54",
      number = 54,
      title = "Count Vowels and Consonants",
      category = CppProgramCategory.STRING,
      difficulty = "Beginner",
      problemDescription = "Count vowels, consonants, digits, and spaces inside a line of text.",
      sourceCode = """#include <iostream>
#include <string>
#include <cctype>
using namespace std;

int main() {
    string s;
    getline(cin, s);
    int vowels = 0, consonants = 0;
    for (unsigned char ch : s) {
        char lo = static_cast<char>(tolower(ch));
        if (isalpha(ch)) {
            if (lo=='a'||lo=='e'||lo=='i'||lo=='o'||lo=='u') ++vowels;
            else ++consonants;
        }
    }
    cout << "Vowels=" << vowels << ", Consonants=" << consonants << endl;
    return 0;
}""",
      requiredInput = "A line of text",
      sampleStdin = "Hello C++ World",
      expectedOutput = "Vowels=3, Consonants=8",
      explanation = "Filters alphabetic characters and distinguishes vowels from consonants."
    ),
    CppPracticalProgram(
      id = "cpp_p_55",
      number = 55,
      title = "Copy String",
      category = CppProgramCategory.STRING,
      difficulty = "Beginner",
      problemDescription = "Copy characters from source C-string to destination buffer.",
      sourceCode = """#include <iostream>
#include <cstring>
using namespace std;

int main() {
    char src[100], dest[100];
    cin.getline(src, 100);
    strcpy(dest, src);
    cout << "Copied: " << dest << endl;
    return 0;
}""",
      requiredInput = "A string line",
      sampleStdin = "Modern C++20",
      expectedOutput = "Copied: Modern C++20",
      explanation = "Uses <cstring> strcpy to duplicate null-terminated characters safely into dest."
    ),
    CppPracticalProgram(
      id = "cpp_p_56",
      number = 56,
      title = "Concatenate Strings",
      category = CppProgramCategory.STRING,
      difficulty = "Beginner",
      problemDescription = "Join two strings together cleanly with a space separator.",
      sourceCode = """#include <iostream>
#include <string>
using namespace std;

int main() {
    string a, b;
    getline(cin, a);
    getline(cin, b);
    string combined = a + " " + b;
    cout << combined << endl;
    return 0;
}""",
      requiredInput = "Two lines of text",
      sampleStdin = "Programming\nBrain",
      expectedOutput = "Programming Brain",
      explanation = "std::string overloads + for clean concatenation without buffer overflows."
    ),
    CppPracticalProgram(
      id = "cpp_p_57",
      number = 57,
      title = "Compare Strings",
      category = CppProgramCategory.STRING,
      difficulty = "Beginner",
      problemDescription = "Compare two strings lexicographically.",
      sourceCode = """#include <iostream>
#include <string>
using namespace std;

int main() {
    string a, b;
    cin >> a >> b;
    if (a == b) cout << "Equal\n";
    else if (a < b) cout << a << " comes before " << b << "\n";
    else cout << a << " comes after " << b << "\n";
    return 0;
}""",
      requiredInput = "Two strings",
      sampleStdin = "Alpha Beta",
      expectedOutput = "Alpha comes before Beta",
      explanation = "std::string supports ==, <, > directly by character codes."
    ),
    CppPracticalProgram(
      id = "cpp_p_58",
      number = 58,
      title = "Uppercase to Lowercase",
      category = CppProgramCategory.STRING,
      difficulty = "Beginner",
      problemDescription = "Convert all uppercase letters in a sentence to lowercase.",
      sourceCode = """#include <iostream>
#include <string>
#include <cctype>
using namespace std;

int main() {
    string s;
    getline(cin, s);
    for (char &ch : s) {
        ch = static_cast<char>(tolower(static_cast<unsigned char>(ch)));
    }
    cout << s << endl;
    return 0;
}""",
      requiredInput = "Line of text",
      sampleStdin = "PBRAIN C++ COURSE",
      expectedOutput = "pbrain c++ course",
      explanation = "Mutates each character by reference using tolower()."
    ),
    CppPracticalProgram(
      id = "cpp_p_59",
      number = 59,
      title = "Count Words",
      category = CppProgramCategory.STRING,
      difficulty = "Intermediate",
      problemDescription = "Count total words in a sentence handling multiple spaces cleanly.",
      sourceCode = """#include <iostream>
#include <sstream>
#include <string>
using namespace std;

int main() {
    string line, word;
    getline(cin, line);
    stringstream ss(line);
    int words = 0;
    while (ss >> word) ++words;
    cout << "Word count = " << words << endl;
    return 0;
}""",
      requiredInput = "Sentence line",
      sampleStdin = "Learn   C++  step   by step",
      expectedOutput = "Word count = 5",
      explanation = "stringstream >> automatically skips repeated whitespace."
    ),
    CppPracticalProgram(
      id = "cpp_p_60",
      number = 60,
      title = "Frequency of Characters",
      category = CppProgramCategory.STRING,
      difficulty = "Intermediate",
      problemDescription = "Count and print frequency of every distinct character in sorted order.",
      sourceCode = """#include <iostream>
#include <map>
#include <string>
using namespace std;

int main() {
    string s;
    cin >> s;
    map<char, int> freq;
    for (char c : s) freq[c]++;
    for (const auto &entry : freq) {
        cout << entry.first << ":" << entry.second << " ";
    }
    cout << endl;
    return 0;
}""",
      requiredInput = "One word",
      sampleStdin = "banana",
      expectedOutput = "a:3 b:1 n:2 ",
      explanation = "Uses std::map<char,int> to count occurrences in sorted character order."
    ),

    // ---- FUNCTION (61..68) ----
    CppPracticalProgram(
      id = "cpp_p_61",
      number = 61,
      title = "Prime Using Function",
      category = CppProgramCategory.FUNCTION,
      difficulty = "Beginner",
      problemDescription = "Use a dedicated boolean function isPrime(int) to check primality.",
      sourceCode = """#include <iostream>
using namespace std;

bool isPrime(int n) {
    if (n <= 1) return false;
    for (int i = 2; i * i <= n; ++i)
        if (n % i == 0) return false;
    return true;
}

int main() {
    int n;
    cin >> n;
    cout << n << (isPrime(n) ? " -> Prime" : " -> Composite") << endl;
    return 0;
}""",
      requiredInput = "Integer N",
      sampleStdin = "37",
      expectedOutput = "37 -> Prime",
      explanation = "Encapsulates prime testing logic in a reusable bool function."
    ),
    CppPracticalProgram(
      id = "cpp_p_62",
      number = 62,
      title = "Factorial Using Recursion",
      category = CppProgramCategory.FUNCTION,
      difficulty = "Beginner",
      problemDescription = "Compute N! recursively with base case n <= 1.",
      sourceCode = """#include <iostream>
using namespace std;

unsigned long long fact(int n) {
    if (n <= 1) return 1;
    return n * fact(n - 1);
}

int main() {
    int n;
    cin >> n;
    cout << n << "! = " << fact(n) << endl;
    return 0;
}""",
      requiredInput = "Integer N (0-20)",
      sampleStdin = "6",
      expectedOutput = "6! = 720",
      explanation = "Unwinds n * fact(n-1) down to the base case fact(1) = 1."
    ),
    CppPracticalProgram(
      id = "cpp_p_63",
      number = 63,
      title = "Fibonacci Using Recursion",
      category = CppProgramCategory.FUNCTION,
      difficulty = "Beginner",
      problemDescription = "Print the first N Fibonacci terms using a recursive fib(k) function.",
      sourceCode = """#include <iostream>
using namespace std;

int fib(int k) {
    if (k <= 1) return k;
    return fib(k - 1) + fib(k - 2);
}

int main() {
    int n;
    cin >> n;
    for (int i = 0; i < n; ++i) cout << fib(i) << " ";
    cout << endl;
    return 0;
}""",
      requiredInput = "Count N (e.g. 7)",
      sampleStdin = "7",
      expectedOutput = "0 1 1 2 3 5 8 ",
      explanation = "Demonstrates direct recursive definition F(k) = F(k-1) + F(k-2)."
    ),
    CppPracticalProgram(
      id = "cpp_p_64",
      number = 64,
      title = "Swap Using Call by Reference",
      category = CppProgramCategory.FUNCTION,
      difficulty = "Beginner",
      problemDescription = "Swap two variables inside a function using C++ reference parameters (&).",
      sourceCode = """#include <iostream>
using namespace std;

void swapRef(int &x, int &y) {
    int temp = x;
    x = y;
    y = temp;
}

int main() {
    int a, b;
    cin >> a >> b;
    swapRef(a, b);
    cout << "Swapped: " << a << " " << b << endl;
    return 0;
}""",
      requiredInput = "Two integers",
      sampleStdin = "15 99",
      expectedOutput = "Swapped: 99 15",
      explanation = "References x and y alias the caller's variables directly."
    ),
    CppPracticalProgram(
      id = "cpp_p_65",
      number = 65,
      title = "Function Overloading",
      category = CppProgramCategory.FUNCTION,
      difficulty = "Intermediate",
      problemDescription = "Overload area() to compute square, rectangle, and circle areas.",
      sourceCode = """#include <iostream>
using namespace std;

int area(int side) { return side * side; }
int area(int w, int h) { return w * h; }
double area(double radius) { return 3.14159 * radius * radius; }

int main() {
    cout << "Square(5) = " << area(5) << "\n";
    cout << "Rect(4,6) = " << area(4, 6) << "\n";
    cout << "Circle(3.0) = " << area(3.0) << "\n";
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Square(5) = 25\nRect(4,6) = 24\nCircle(3.0) = 28.2743",
      explanation = "Compiler selects the best overload at compile time based on argument types/counts."
    ),
    CppPracticalProgram(
      id = "cpp_p_66",
      number = 66,
      title = "Inline Function",
      category = CppProgramCategory.FUNCTION,
      difficulty = "Beginner",
      problemDescription = "Define an inline function cube(int x) for fast small math calculations.",
      sourceCode = """#include <iostream>
using namespace std;

inline long long cube(long long x) {
    return x * x * x;
}

int main() {
    long long n;
    cin >> n;
    cout << "Cube = " << cube(n) << endl;
    return 0;
}""",
      requiredInput = "Integer N",
      sampleStdin = "4",
      expectedOutput = "Cube = 64",
      explanation = "Suggests compiler expand cube(n) inline to remove call overhead."
    ),
    CppPracticalProgram(
      id = "cpp_p_67",
      number = 67,
      title = "Sum of Digits Recursion",
      category = CppProgramCategory.FUNCTION,
      difficulty = "Beginner",
      problemDescription = "Recursively sum all digits of a non-negative integer.",
      sourceCode = """#include <iostream>
using namespace std;

int sumDigits(int n) {
    if (n == 0) return 0;
    return (n % 10) + sumDigits(n / 10);
}

int main() {
    int n;
    cin >> n;
    cout << "Digit Sum = " << sumDigits(n) << endl;
    return 0;
}""",
      requiredInput = "Non-negative integer",
      sampleStdin = "947",
      expectedOutput = "Digit Sum = 20",
      explanation = "Adds rightmost digit n % 10 to recursive sum of n / 10."
    ),
    CppPracticalProgram(
      id = "cpp_p_68",
      number = 68,
      title = "Power Using Recursion",
      category = CppProgramCategory.FUNCTION,
      difficulty = "Intermediate",
      problemDescription = "Compute base^exp using fast recursive exponentiation by squaring.",
      sourceCode = """#include <iostream>
using namespace std;

long long fastPow(long long base, int exp) {
    if (exp == 0) return 1;
    long long half = fastPow(base, exp / 2);
    if (exp % 2 == 0) return half * half;
    return base * half * half;
}

int main() {
    long long b;
    int e;
    cin >> b >> e;
    cout << fastPow(b, e) << endl;
    return 0;
}""",
      requiredInput = "base and exponent",
      sampleStdin = "3 5",
      expectedOutput = "243",
      explanation = "Computes power in O(log exp) multiplications by squaring halves."
    ),

    // ---- OOP (69..82) ----
    CppPracticalProgram(
      id = "cpp_p_69",
      number = 69,
      title = "Class and Object",
      category = CppProgramCategory.OOP,
      difficulty = "Beginner",
      problemDescription = "Create a Book class with title, author, and printDetails() method.",
      sourceCode = """#include <iostream>
#include <string>
using namespace std;

class Book {
public:
    string title;
    string author;
    void printDetails() const {
        cout << title << " by " << author << endl;
    }
};

int main() {
    Book b;
    b.title = "Effective C++";
    b.author = "Scott Meyers";
    b.printDetails();
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Effective C++ by Scott Meyers",
      explanation = "Defines a class blueprint and instantiates object b."
    ),
    CppPracticalProgram(
      id = "cpp_p_70",
      number = 70,
      title = "Constructor and Destructor",
      category = CppProgramCategory.OOP,
      difficulty = "Intermediate",
      problemDescription = "Observe automatic constructor and destructor lifecycle calls in scope.",
      sourceCode = """#include <iostream>
#include <string>
using namespace std;

class Session {
    string name;
public:
    Session(string n) : name(n) { cout << "Opened " << name << "\n"; }
    ~Session() { cout << "Closed " << name << "\n"; }
};

int main() {
    {
        Session s("DB-Conn");
        cout << "Running query...\n";
    }
    cout << "Done\n";
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Opened DB-Conn\nRunning query...\nClosed DB-Conn\nDone",
      explanation = "Constructor initializes on creation; destructor cleans up automatically at block end."
    ),
    CppPracticalProgram(
      id = "cpp_p_71",
      number = 71,
      title = "Parameterized Constructor",
      category = CppProgramCategory.OOP,
      difficulty = "Intermediate",
      problemDescription = "Initialize Rectangle width and height via parameterized constructor initializer list.",
      sourceCode = """#include <iostream>
using namespace std;

class Rectangle {
    int width, height;
public:
    Rectangle(int w, int h) : width(w), height(h) {}
    int area() const { return width * height; }
};

int main() {
    int w, h;
    cin >> w >> h;
    Rectangle rect(w, h);
    cout << "Area = " << rect.area() << endl;
    return 0;
}""",
      requiredInput = "width height",
      sampleStdin = "7 5",
      expectedOutput = "Area = 35",
      explanation = "Member initializer list initializes width and height cleanly."
    ),
    CppPracticalProgram(
      id = "cpp_p_72",
      number = 72,
      title = "Copy Constructor",
      category = CppProgramCategory.OOP,
      difficulty = "Intermediate",
      problemDescription = "Implement a custom copy constructor performing deep copy on heap memory.",
      sourceCode = """#include <iostream>
using namespace std;

class Box {
    int *val;
public:
    Box(int v) { val = new int(v); }
    Box(const Box &other) { val = new int(*other.val); }
    ~Box() { delete val; }
    void set(int v) { *val = v; }
    int get() const { return *val; }
};

int main() {
    Box a(10);
    Box b = a;
    b.set(99);
    cout << "a=" << a.get() << ", b=" << b.get() << endl;
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "a=10, b=99",
      explanation = "Allocates independent memory for b so modifying b leaves a untouched."
    ),
    CppPracticalProgram(
      id = "cpp_p_73",
      number = 73,
      title = "Single Inheritance",
      category = CppProgramCategory.OOP,
      difficulty = "Intermediate",
      problemDescription = "Demonstrate a Dog class inheriting from Animal.",
      sourceCode = """#include <iostream>
using namespace std;

class Animal {
public:
    void eat() const { cout << "Eating\n"; }
};

class Dog : public Animal {
public:
    void bark() const { cout << "Barking\n"; }
};

int main() {
    Dog d;
    d.eat();
    d.bark();
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Eating\nBarking",
      explanation = "Derived class Dog reuses public eat() from base class Animal."
    ),
    CppPracticalProgram(
      id = "cpp_p_74",
      number = 74,
      title = "Multilevel Inheritance",
      category = CppProgramCategory.OOP,
      difficulty = "Intermediate",
      problemDescription = "Chain inheritance across Vehicle -> Car -> ElectricCar.",
      sourceCode = """#include <iostream>
using namespace std;

class Vehicle {
public:
    void move() const { cout << "Moving\n"; }
};

class Car : public Vehicle {
public:
    void wheels() const { cout << "4 Wheels\n"; }
};

class ElectricCar : public Car {
public:
    void charge() const { cout << "Charging Battery\n"; }
};

int main() {
    ElectricCar ev;
    ev.move();
    ev.wheels();
    ev.charge();
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Moving\n4 Wheels\nCharging Battery",
      explanation = "ElectricCar inherits methods from both Car and Vehicle."
    ),
    CppPracticalProgram(
      id = "cpp_p_75",
      number = 75,
      title = "Multiple Inheritance",
      category = CppProgramCategory.OOP,
      difficulty = "Intermediate",
      problemDescription = "Combine Printable and Scannable interfaces inside AllInOnePrinter.",
      sourceCode = """#include <iostream>
using namespace std;

class Printable {
public:
    void printDoc() const { cout << "Printing document\n"; }
};

class Scannable {
public:
    void scanDoc() const { cout << "Scanning document\n"; }
};

class AllInOnePrinter : public Printable, public Scannable {};

int main() {
    AllInOnePrinter device;
    device.printDoc();
    device.scanDoc();
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Printing document\nScanning document",
      explanation = "C++ allows inheriting functionality from multiple base classes."
    ),
    CppPracticalProgram(
      id = "cpp_p_76",
      number = 76,
      title = "Hierarchical Inheritance",
      category = CppProgramCategory.OOP,
      difficulty = "Intermediate",
      problemDescription = "Derive Circle and Square from a shared Shape base class.",
      sourceCode = """#include <iostream>
using namespace std;

class Shape {
public:
    void label(const string &name) const { cout << "Shape: " << name << "\n"; }
};

class Circle : public Shape {
public:
    double area(double r) const { return 3.14159 * r * r; }
};

class Square : public Shape {
public:
    int area(int s) const { return s * s; }
};

int main() {
    Circle c; Square s;
    c.label("Circle"); cout << c.area(2.0) << "\n";
    s.label("Square"); cout << s.area(5) << "\n";
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Shape: Circle\n12.5664\nShape: Square\n25",
      explanation = "Multiple derived classes reuse a common parent class."
    ),
    CppPracticalProgram(
      id = "cpp_p_77",
      number = 77,
      title = "Method Overriding",
      category = CppProgramCategory.OOP,
      difficulty = "Intermediate",
      problemDescription = "Override a base class greet() method inside derived class Developer.",
      sourceCode = """#include <iostream>
using namespace std;

class Person {
public:
    void greet() const { cout << "Hello from Person\n"; }
};

class Developer : public Person {
public:
    void greet() const { cout << "Hello from C++ Developer\n"; }
};

int main() {
    Developer dev;
    dev.greet();
    dev.Person::greet();
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Hello from C++ Developer\nHello from Person",
      explanation = "Developer overrides greet(), while Person::greet() accesses parent version explicitly."
    ),
    CppPracticalProgram(
      id = "cpp_p_78",
      number = 78,
      title = "Virtual Function",
      category = CppProgramCategory.OOP,
      difficulty = "Advanced",
      problemDescription = "Achieve runtime polymorphism using base pointer and virtual function.",
      sourceCode = """#include <iostream>
using namespace std;

class Payment {
public:
    virtual void pay(double amount) const {
        cout << "Generic payment $" << amount << "\n";
    }
    virtual ~Payment() = default;
};

class UpiPayment : public Payment {
public:
    void pay(double amount) const override {
        cout << "Paid $" << amount << " via UPI\n";
    }
};

int main() {
    UpiPayment upi;
    Payment *ptr = &upi;
    ptr->pay(250);
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Paid $250 via UPI",
      explanation = "Virtual dispatch ensures the derived class UpiPayment::pay runs through Payment*."
    ),
    CppPracticalProgram(
      id = "cpp_p_79",
      number = 79,
      title = "Abstract Class",
      category = CppProgramCategory.OOP,
      difficulty = "Advanced",
      problemDescription = "Create an abstract interface Shape with pure virtual area() = 0.",
      sourceCode = """#include <iostream>
using namespace std;

class Shape {
public:
    virtual double area() const = 0;
    virtual ~Shape() = default;
};

class Triangle : public Shape {
    double b, h;
public:
    Triangle(double base, double height) : b(base), h(height) {}
    double area() const override { return 0.5 * b * h; }
};

int main() {
    Triangle t(10, 6);
    Shape *s = &t;
    cout << "Triangle Area = " << s->area() << endl;
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Triangle Area = 30",
      explanation = "Pure virtual function = 0 forces derived classes to implement area()."
    ),
    CppPracticalProgram(
      id = "cpp_p_80",
      number = 80,
      title = "Operator Overloading",
      category = CppProgramCategory.OOP,
      difficulty = "Advanced",
      problemDescription = "Overload operator+ on Complex numbers (a + bi).",
      sourceCode = """#include <iostream>
using namespace std;

struct Complex {
    int re, im;
    Complex(int r = 0, int i = 0) : re(r), im(i) {}
    Complex operator+(const Complex &o) const {
        return Complex(re + o.re, im + o.im);
    }
};

int main() {
    Complex c1(2, 3), c2(4, 5);
    Complex c3 = c1 + c2;
    cout << c3.re << " + " << c3.im << "i" << endl;
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "6 + 8i",
      explanation = "operator+ defines natural addition syntax for user-defined Complex objects."
    ),
    CppPracticalProgram(
      id = "cpp_p_81",
      number = 81,
      title = "Friend Function",
      category = CppProgramCategory.OOP,
      difficulty = "Intermediate",
      problemDescription = "Grant an external friend function access to private class balance.",
      sourceCode = """#include <iostream>
using namespace std;

class Wallet {
    double balance;
public:
    explicit Wallet(double b) : balance(b) {}
    friend void audit(const Wallet &w);
};

void audit(const Wallet &w) {
    cout << "Audited private balance: $" << w.balance << endl;
}

int main() {
    Wallet w(750.5);
    audit(w);
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Audited private balance: $750.5",
      explanation = "friend declaration allows audit() to read Wallet's private balance."
    ),
    CppPracticalProgram(
      id = "cpp_p_82",
      number = 82,
      title = "Static Member",
      category = CppProgramCategory.OOP,
      difficulty = "Intermediate",
      problemDescription = "Count total instantiated User objects using a static class counter.",
      sourceCode = """#include <iostream>
using namespace std;

class User {
    static int count;
public:
    User() { ++count; }
    static int totalUsers() { return count; }
};

int User::count = 0;

int main() {
    User u1, u2, u3;
    cout << "Total users created = " << User::totalUsers() << endl;
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Total users created = 3",
      explanation = "Static variable count is shared across all instances of User."
    ),

    // ---- ADVANCED (83..95) ----
    CppPracticalProgram(
      id = "cpp_p_83",
      number = 83,
      title = "Dynamic Memory Allocation",
      category = CppProgramCategory.ADVANCED,
      difficulty = "Intermediate",
      problemDescription = "Allocate an array dynamically with new[], process values, and free with delete[].",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int n;
    cin >> n;
    int *arr = new int[n];
    int sum = 0;
    for (int i = 0; i < n; ++i) {
        cin >> arr[i];
        sum += arr[i];
    }
    cout << "Dynamic Array Sum = " << sum << endl;
    delete[] arr;
    return 0;
}""",
      requiredInput = "N followed by N integers",
      sampleStdin = "4\n5 10 15 20",
      expectedOutput = "Dynamic Array Sum = 50",
      explanation = "Allocates runtime-sized heap array with new[] and releases with delete[]."
    ),
    CppPracticalProgram(
      id = "cpp_p_84",
      number = 84,
      title = "Pointer Arithmetic",
      category = CppProgramCategory.ADVANCED,
      difficulty = "Intermediate",
      problemDescription = "Traverse an array using pointer increments (ptr++).",
      sourceCode = """#include <iostream>
using namespace std;

int main() {
    int nums[5] = {10, 20, 30, 40, 50};
    int *ptr = nums;
    for (int i = 0; i < 5; ++i) {
        cout << *ptr << " ";
        ptr++;
    }
    cout << endl;
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "10 20 30 40 50 ",
      explanation = "Incrementing int* advances by sizeof(int) bytes to the next array slot."
    ),
    CppPracticalProgram(
      id = "cpp_p_85",
      number = 85,
      title = "Function Template",
      category = CppProgramCategory.ADVANCED,
      difficulty = "Advanced",
      problemDescription = "Write a generic maximum template function working with int, double, and string.",
      sourceCode = """#include <iostream>
#include <string>
using namespace std;

template <typename T>
T maxVal(T a, T b) {
    return (a > b) ? a : b;
}

int main() {
    cout << maxVal(12, 25) << "\n";
    cout << maxVal(4.5, 2.3) << "\n";
    cout << maxVal(string("Cat"), string("Dog")) << "\n";
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "25\n4.5\nDog",
      explanation = "Generates type-safe specializations for any comparable type T."
    ),
    CppPracticalProgram(
      id = "cpp_p_86",
      number = 86,
      title = "Class Template",
      category = CppProgramCategory.ADVANCED,
      difficulty = "Advanced",
      problemDescription = "Build a generic Pair<K, V> class template.",
      sourceCode = """#include <iostream>
#include <string>
using namespace std;

template <typename K, typename V>
class KeyValue {
    K key;
    V value;
public:
    KeyValue(K k, V v) : key(k), value(v) {}
    void display() const { cout << key << " => " << value << "\n"; }
};

int main() {
    KeyValue<string, int> score("Alice", 98);
    KeyValue<int, string> code(200, "OK");
    score.display();
    code.display();
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Alice => 98\n200 => OK",
      explanation = "Parameterizes class fields over arbitrary K and V types."
    ),
    CppPracticalProgram(
      id = "cpp_p_87",
      number = 87,
      title = "Exception Handling",
      category = CppProgramCategory.ADVANCED,
      difficulty = "Advanced",
      problemDescription = "Safely handle invalid division using try, throw, and catch(const exception&).",
      sourceCode = """#include <iostream>
#include <stdexcept>
using namespace std;

double divideSafe(double a, double b) {
    if (b == 0.0) throw runtime_error("Division by zero is not allowed!");
    return a / b;
}

int main() {
    double a, b;
    cin >> a >> b;
    try {
        cout << "Result = " << divideSafe(a, b) << endl;
    } catch (const exception &e) {
        cout << "Caught Error: " << e.what() << endl;
    }
    return 0;
}""",
      requiredInput = "Two doubles (denominator 0 triggers catch)",
      sampleStdin = "10 0",
      expectedOutput = "Caught Error: Division by zero is not allowed!",
      explanation = "Throws std::runtime_error and recovers cleanly in catch block."
    ),
    CppPracticalProgram(
      id = "cpp_p_88",
      number = 88,
      title = "File Write Program",
      category = CppProgramCategory.ADVANCED,
      difficulty = "Intermediate",
      problemDescription = "Write formatted records to a file using ofstream and verify written bytes.",
      sourceCode = """#include <iostream>
#include <fstream>
#include <string>
using namespace std;

int main() {
    ofstream out("notes.txt");
    if (!out) { cout << "Unable to create file\n"; return 1; }
    out << "Pbrain C++ Notes\nScore: 100\n";
    out.close();

    ifstream verify("notes.txt");
    string line;
    cout << "Saved File Content:\n";
    while (getline(verify, line)) cout << line << "\n";
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Saved File Content:\nPbrain C++ Notes\nScore: 100",
      explanation = "Opens notes.txt with ofstream, writes lines, closes stream, and verifies output."
    ),
    CppPracticalProgram(
      id = "cpp_p_89",
      number = 89,
      title = "File Read Program",
      category = CppProgramCategory.ADVANCED,
      difficulty = "Intermediate",
      problemDescription = "Create and read back structured lines from a file with ifstream.",
      sourceCode = """#include <iostream>
#include <fstream>
#include <string>
using namespace std;

int main() {
    {
        ofstream init("students.txt");
        init << "101 Maya 94\n102 Liam 89\n";
    }
    ifstream in("students.txt");
    int id, marks;
    string name;
    while (in >> id >> name >> marks) {
        cout << "ID:" << id << " Name:" << name << " Marks:" << marks << "\n";
    }
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "ID:101 Name:Maya Marks:94\nID:102 Name:Liam Marks:89",
      explanation = "Reads formatted fields using ifstream extraction operator until EOF."
    ),
    CppPracticalProgram(
      id = "cpp_p_90",
      number = 90,
      title = "File Copy Program",
      category = CppProgramCategory.ADVANCED,
      difficulty = "Intermediate",
      problemDescription = "Copy text from source.txt line by line to backup.txt and print copied text.",
      sourceCode = """#include <iostream>
#include <fstream>
#include <string>
using namespace std;

int main() {
    {
        ofstream s("source.txt");
        s << "Line 1: C++ Streams\nLine 2: RAII File Safety\n";
    }
    ifstream src("source.txt");
    ofstream dst("backup.txt");
    string line;
    int linesCopied = 0;
    while (getline(src, line)) {
        dst << line << "\n";
        ++linesCopied;
    }
    src.close();
    dst.close();
    cout << "Copied " << linesCopied << " lines to backup.txt" << endl;
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Copied 2 lines to backup.txt",
      explanation = "Streams lines from source file into destination file safely."
    ),
    CppPracticalProgram(
      id = "cpp_p_91",
      number = 91,
      title = "Vector Operations",
      category = CppProgramCategory.ADVANCED,
      difficulty = "Intermediate",
      problemDescription = "Demonstrate std::vector push_back, sort, erase, and iteration.",
      sourceCode = """#include <iostream>
#include <vector>
#include <algorithm>
using namespace std;

int main() {
    vector<int> v = {40, 10, 30, 20};
    v.push_back(50);
    sort(v.begin(), v.end());
    v.erase(v.begin()); // remove smallest (10)
    for (int x : v) cout << x << " ";
    cout << "\nSize = " << v.size() << endl;
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "20 30 40 50 \nSize = 4",
      explanation = "Resizes dynamically, sorts via <algorithm>, and erases first element."
    ),
    CppPracticalProgram(
      id = "cpp_p_92",
      number = 92,
      title = "Stack Operations",
      category = CppProgramCategory.ADVANCED,
      difficulty = "Intermediate",
      problemDescription = "Use std::stack (LIFO) push, top, and pop operations.",
      sourceCode = """#include <iostream>
#include <stack>
using namespace std;

int main() {
    stack<int> st;
    st.push(10);
    st.push(20);
    st.push(30);
    cout << "Popped order: ";
    while (!st.empty()) {
        cout << st.top() << " ";
        st.pop();
    }
    cout << endl;
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Popped order: 30 20 10 ",
      explanation = "Last pushed element (30) is popped first (Last-In First-Out)."
    ),
    CppPracticalProgram(
      id = "cpp_p_93",
      number = 93,
      title = "Queue Operations",
      category = CppProgramCategory.ADVANCED,
      difficulty = "Intermediate",
      problemDescription = "Use std::queue (FIFO) push, front, and pop operations.",
      sourceCode = """#include <iostream>
#include <queue>
#include <string>
using namespace std;

int main() {
    queue<string> q;
    q.push("Job1");
    q.push("Job2");
    q.push("Job3");
    cout << "Processing order: ";
    while (!q.empty()) {
        cout << q.front() << " ";
        q.pop();
    }
    cout << endl;
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Processing order: Job1 Job2 Job3 ",
      explanation = "First inserted task exits first (First-In First-Out)."
    ),
    CppPracticalProgram(
      id = "cpp_p_94",
      number = 94,
      title = "Map Operations",
      category = CppProgramCategory.ADVANCED,
      difficulty = "Intermediate",
      problemDescription = "Store key-value pairs in std::map, lookup a key, and print all sorted entries.",
      sourceCode = """#include <iostream>
#include <map>
#include <string>
using namespace std;

int main() {
    map<string, int> scores;
    scores["Zara"] = 92;
    scores["Aman"] = 97;
    scores["Neha"] = 88;
    if (scores.count("Aman")) cout << "Aman Score: " << scores["Aman"] << "\n";
    for (const auto &[name, val] : scores) {
        cout << name << ": " << val << "\n";
    }
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "Aman Score: 97\nAman: 97\nNeha: 88\nZara: 92",
      explanation = "std::map stores sorted unique keys using a Red-Black tree in O(log N)."
    ),
    CppPracticalProgram(
      id = "cpp_p_95",
      number = 95,
      title = "Set Operations",
      category = CppProgramCategory.ADVANCED,
      difficulty = "Intermediate",
      problemDescription = "Insert duplicate integers into std::set to keep unique sorted values.",
      sourceCode = """#include <iostream>
#include <set>
using namespace std;

int main() {
    set<int> uniqueNums = {5, 2, 8, 2, 5, 9, 1};
    uniqueNums.insert(4);
    for (int x : uniqueNums) cout << x << " ";
    cout << "\nContains 8? " << (uniqueNums.count(8) ? "Yes" : "No") << endl;
    return 0;
}""",
      requiredInput = "None",
      sampleStdin = "",
      expectedOutput = "1 2 4 5 8 9 \nContains 8? Yes",
      explanation = "std::set automatically deduplicates and maintains ascending order."
    ),

    // ---- MINI PROJECTS (96..100) ----
    CppPracticalProgram(
      id = "cpp_p_96",
      number = 96,
      title = "Student Management System",
      category = CppProgramCategory.MINI_PROJECT,
      difficulty = "Advanced",
      problemDescription = "Mini Project: OOP Student registry calculating GPA/grade, searching by roll number, and listing topper.",
      sourceCode = """#include <iostream>
#include <vector>
#include <string>
#include <iomanip>
using namespace std;

struct Student {
    int roll;
    string name;
    double marks;
    char grade() const {
        if (marks >= 90) return 'A';
        if (marks >= 75) return 'B';
        if (marks >= 60) return 'C';
        return 'D';
    }
};

int main() {
    int n;
    cin >> n;
    vector<Student> list(n);
    for (int i = 0; i < n; ++i) cin >> list[i].roll >> list[i].name >> list[i].marks;

    int queryRoll;
    cin >> queryRoll;

    cout << "=== STUDENT REGISTRY ===\n";
    Student topper = list[0];
    for (const auto &s : list) {
        cout << "#" << s.roll << " " << s.name << " | Marks: " << s.marks << " | Grade: " << s.grade() << "\n";
        if (s.marks > topper.marks) topper = s;
    }
    cout << "Topper: " << topper.name << " (" << topper.marks << ")\n";
    for (const auto &s : list) {
        if (s.roll == queryRoll) {
            cout << "Search Found -> " << s.name << " Grade " << s.grade() << "\n";
        }
    }
    return 0;
}""",
      requiredInput = "Count N, N lines of (roll name marks), search roll",
      sampleStdin = "3\n101 Riya 94\n102 Kabir 82\n103 Meera 97\n102",
      expectedOutput = "=== STUDENT REGISTRY ===\n#101 Riya | Marks: 94 | Grade: A\n#102 Kabir | Marks: 82 | Grade: B\n#103 Meera | Marks: 97 | Grade: A\nTopper: Meera (97)\nSearch Found -> Kabir Grade B",
      explanation = "Combines struct encapsulation, std::vector storage, grade logic, search, and topper tracking."
    ),
    CppPracticalProgram(
      id = "cpp_p_97",
      number = 97,
      title = "Library Management System",
      category = CppProgramCategory.MINI_PROJECT,
      difficulty = "Advanced",
      problemDescription = "Mini Project: Manage catalog of books supporting ISSUE and RETURN commands.",
      sourceCode = """#include <iostream>
#include <vector>
#include <string>
using namespace std;

class BookItem {
public:
    int id;
    string title;
    bool issued;
    BookItem(int i, string t) : id(i), title(t), issued(false) {}
};

int main() {
    vector<BookItem> books = {
        {1, "Clean_Code"},
        {2, "C++_Primer"},
        {3, "Algorithms"}
    };
    int ops;
    cin >> ops;
    while (ops--) {
        string cmd;
        int bid;
        cin >> cmd >> bid;
        for (auto &b : books) {
            if (b.id == bid) {
                if (cmd == "ISSUE" && !b.issued) {
                    b.issued = true;
                    cout << "Issued: " << b.title << "\n";
                } else if (cmd == "RETURN" && b.issued) {
                    b.issued = false;
                    cout << "Returned: " << b.title << "\n";
                }
            }
        }
    }
    cout << "Catalog Status:\n";
    for (const auto &b : books) {
        cout << b.id << ". " << b.title << " -> " << (b.issued ? "Issued" : "Available") << "\n";
    }
    return 0;
}""",
      requiredInput = "Operation count, then lines of (ISSUE/RETURN bookId)",
      sampleStdin = "3\nISSUE 2\nISSUE 1\nRETURN 1",
      expectedOutput = "Issued: C++_Primer\nIssued: Clean_Code\nReturned: Clean_Code\nCatalog Status:\n1. Clean_Code -> Available\n2. C++_Primer -> Issued\n3. Algorithms -> Available",
      explanation = "Simulates library inventory transactions using OOP BookItem records."
    ),
    CppPracticalProgram(
      id = "cpp_p_98",
      number = 98,
      title = "Banking System",
      category = CppProgramCategory.MINI_PROJECT,
      difficulty = "Advanced",
      problemDescription = "Mini Project: BankAccount class supporting Deposit, Withdraw with overdraft protection, and Statement.",
      sourceCode = """#include <iostream>
#include <string>
#include <iomanip>
using namespace std;

class BankAccount {
    string owner;
    double balance;
public:
    BankAccount(string name, double initBal) : owner(name), balance(initBal) {}
    void deposit(double amt) {
        if (amt > 0) { balance += amt; cout << "Deposited $" << amt << "\n"; }
    }
    void withdraw(double amt) {
        if (amt > balance) cout << "Insufficient funds for $" << amt << "\n";
        else { balance -= amt; cout << "Withdrew $" << amt << "\n"; }
    }
    void summary() const {
        cout << fixed << setprecision(2) << "Account: " << owner << " | Final Balance: $" << balance << "\n";
    }
};

int main() {
    string name;
    double startBal;
    int txCount;
    cin >> name >> startBal >> txCount;
    BankAccount acc(name, startBal);
    while (txCount--) {
        string type;
        double amt;
        cin >> type >> amt;
        if (type == "DEP") acc.deposit(amt);
        else if (type == "WDR") acc.withdraw(amt);
    }
    acc.summary();
    return 0;
}""",
      requiredInput = "Owner InitialBalance TxCount followed by DEP/WDR Amount",
      sampleStdin = "Sonia 1000 3\nDEP 500\nWDR 300\nWDR 2000",
      expectedOutput = "Deposited $500\nWithdrew $300\nInsufficient funds for $2000\nAccount: Sonia | Final Balance: $1200.00",
      explanation = "Encapsulates account balance as private state modified only via validated methods."
    ),
    CppPracticalProgram(
      id = "cpp_p_99",
      number = 99,
      title = "Simple Calculator Project",
      category = CppProgramCategory.MINI_PROJECT,
      difficulty = "Intermediate",
      problemDescription = "Mini Project: Multi-operation expression evaluator supporting +, -, *, /, %, and power ^.",
      sourceCode = """#include <iostream>
#include <cmath>
using namespace std;

int main() {
    int queries;
    cin >> queries;
    while (queries--) {
        double a, b;
        char op;
        cin >> a >> op >> b;
        cout << a << " " << op << " " << b << " = ";
        switch (op) {
            case '+': cout << (a + b) << "\n"; break;
            case '-': cout << (a - b) << "\n"; break;
            case '*': cout << (a * b) << "\n"; break;
            case '/':
                if (b != 0) cout << (a / b) << "\n";
                else cout << "Error(div/0)\n";
                break;
            case '^': cout << pow(a, b) << "\n"; break;
            default: cout << "Unsupported\n";
        }
    }
    return 0;
}""",
      requiredInput = "Count N, then N expressions (a op b)",
      sampleStdin = "4\n12 + 8\n20 / 4\n2 ^ 6\n5 * 9",
      expectedOutput = "12 + 8 = 20\n20 / 4 = 5\n2 ^ 6 = 64\n5 * 9 = 45",
      explanation = "Processes batch arithmetic expressions cleanly via switch and cmath."
    ),
    CppPracticalProgram(
      id = "cpp_p_100",
      number = 100,
      title = "Employee Management System",
      category = CppProgramCategory.MINI_PROJECT,
      difficulty = "Advanced",
      problemDescription = "Mini Project: OOP Payroll engine computing net salaries, bonus, and department payroll totals.",
      sourceCode = """#include <iostream>
#include <vector>
#include <string>
#include <iomanip>
using namespace std;

class Employee {
public:
    int id;
    string name;
    string role;
    double baseSalary;
    double bonusPercent;
    double netSalary() const {
        return baseSalary + (baseSalary * bonusPercent / 100.0);
    }
};

int main() {
    int n;
    cin >> n;
    vector<Employee> staff(n);
    double totalPayroll = 0.0;
    for (int i = 0; i < n; ++i) {
        cin >> staff[i].id >> staff[i].name >> staff[i].role >> staff[i].baseSalary >> staff[i].bonusPercent;
        totalPayroll += staff[i].netSalary();
    }
    cout << fixed << setprecision(2) << "=== PAYROLL REPORT ===\n";
    for (const auto &e : staff) {
        cout << e.id << " | " << e.name << " (" << e.role << ") -> Net: $" << e.netSalary() << "\n";
    }
    cout << "Total Monthly Payroll: $" << totalPayroll << endl;
    return 0;
}""",
      requiredInput = "Count N, then lines of (id name role salary bonus%)",
      sampleStdin = "3\n101 Priya Engineer 6000 10\n102 Dev Analyst 4500 8\n103 Tara Lead 8000 15",
      expectedOutput = "=== PAYROLL REPORT ===\n101 | Priya (Engineer) -> Net: $6600.00\n102 | Dev (Analyst) -> Net: $4860.00\n103 | Tara (Lead) -> Net: $9200.00\nTotal Monthly Payroll: $20660.00",
      explanation = "Uses Employee objects and std::vector to aggregate real-world payroll totals."
    )
  )
}
