package com.example.data

import com.example.model.CppLesson
import com.example.model.CppLessonMcq
import com.example.model.CppLevel
import com.example.model.CppLineExplanation

object CppLessonsAdvancedPart1 {

  val lessons: List<CppLesson> = listOf(
    CppLesson(
      id = "cpp_a_01",
      number = 1,
      level = CppLevel.ADVANCED,
      topicName = "Object-Oriented Programming",
      introduction = "As applications grow to thousands of lines, organizing software around interacting objects keeps systems modular and maintainable.",
      definition = "Object-Oriented Programming (OOP) models software using Objects (data + behavior) built upon four core pillars: Encapsulation, Abstraction, Inheritance, and Polymorphism.",
      detailedExplanation = "Instead of loose global variables and giant functions, OOP wraps state and operations inside well-defined classes that communicate via clean public interfaces.",
      importantPoints = listOf(
        "Four pillars: Encapsulation, Abstraction, Inheritance, Polymorphism.",
        "Improves modularity, code reuse, and testability.",
        "C++ blends OOP with zero-cost performance."
      ),
      syntax = """class Base { public: virtual void work() = 0; virtual ~Base() = default; };""",
      exampleSummary = "Combine encapsulation, inheritance, and virtual dispatch in an OOP shape example.",
      workingProgram = """#include <iostream>
using namespace std;

class Shape {
public:
    virtual double area() const = 0;
    virtual ~Shape() = default;
};

class Square : public Shape {
    double side;
public:
    Square(double s) : side(s) {}
    double area() const override { return side * side; }
};

int main() {
    Square sq(5);
    cout << "OOP Area: " << sq.area();
    return 0;
}""",
      expectedOutput = "OOP Area: 25",
      lineByLineExplanation = listOf(
        CppLineExplanation("virtual double area() const = 0;", "Abstract interface contract."),
        CppLineExplanation("class Square : public Shape", "Inherits contract and computes area safely.")
      ),
      realWorldApplications = listOf("GUI toolkits (Qt), Unreal Engine Actors, and CAD software"),
      commonErrors = listOf("Overusing inheritance where composition (`has-a`) is cleaner."),
      practiceQuestions = listOf("Add a `Circle` subclass implementing `area()`."),
      mcq = CppLessonMcq(
        question = "Which of the following is NOT one of the 4 pillars of OOP?",
        options = listOf("Encapsulation", "Polymorphism", "Compilation", "Inheritance"),
        correctIndex = 2,
        explanation = "The four OOP pillars are Encapsulation, Abstraction, Inheritance, and Polymorphism."
      )
    ),
    CppLesson(
      id = "cpp_a_02",
      number = 2,
      level = CppLevel.ADVANCED,
      topicName = "Encapsulation",
      introduction = "Never let external code corrupt an object's internal state—wrap data safely behind validated methods.",
      definition = "Encapsulation binds data and methods into a single class while restricting direct access to internal fields via `private` and exposing controlled `public` getters/setters.",
      detailedExplanation = "For example, keeping `balance` private prevents someone from writing `account.balance = -99999;`. Every update flows through `deposit()` or `withdraw()`, which validate rules first.",
      importantPoints = listOf(
        "Mark state fields `private`.",
        "Expose validated `public` methods.",
        "Enforces class invariants and eases refactoring."
      ),
      syntax = """class Wallet {
    int coins = 0;
public:
    void add(int c) { if (c > 0) coins += c; }
    int balance() const { return coins; }
};""",
      exampleSummary = "Protect a temperature sensor value inside valid bounds via encapsulation.",
      workingProgram = """#include <iostream>
using namespace std;

class Thermostat {
private:
    int celsius = 22;
public:
    void setTemp(int c) {
        if (c >= 10 && c <= 35) celsius = c;
    }
    int getTemp() const { return celsius; }
};

int main() {
    Thermostat t;
    t.setTemp(100); // ignored
    t.setTemp(25);
    cout << "Safe Temp: " << t.getTemp() << "C";
    return 0;
}""",
      expectedOutput = "Safe Temp: 25C",
      lineByLineExplanation = listOf(
        CppLineExplanation("if (c >= 10 && c <= 35)", "Rejects unsafe out-of-range value 100."),
        CppLineExplanation("t.setTemp(25);", "Updates internal private field cleanly.")
      ),
      realWorldApplications = listOf("Banking balances, game health bars, and device driver registers"),
      commonErrors = listOf("Leaving member variables `public` so any code can corrupt invariants."),
      practiceQuestions = listOf("Write an encapsulated `AgeRecord` rejecting negative ages."),
      mcq = CppLessonMcq(
        question = "How is Encapsulation achieved in C++ classes?",
        options = listOf("Making all fields global", "Using `private` data members with `public` accessor/mutator methods", "Using goto", "Removing constructors"),
        correctIndex = 1,
        explanation = "Hiding fields as `private` and exposing controlled `public` methods enforces encapsulation."
      )
    ),
    CppLesson(
      id = "cpp_a_03",
      number = 3,
      level = CppLevel.ADVANCED,
      topicName = "Abstraction",
      introduction = "Drivers use a steering wheel without needing to wire the engine cylinders—software uses abstraction the same way.",
      definition = "Abstraction hides complex internal implementation details and exposes only essential high-level operations, typically through abstract classes (pure virtual functions).",
      detailedExplanation = "A class with at least one pure virtual function (`= 0`) is an abstract class. You cannot instantiate it directly; instead, concrete derived classes provide the real implementation behind the shared interface.",
      importantPoints = listOf(
        "Pure virtual syntax: `virtual void run() = 0;`.",
        "Abstract classes cannot be instantiated directly.",
        "Decouples callers from concrete implementation details."
      ),
      syntax = """class PaymentGateway {
public:
    virtual void pay(int amount) = 0;
    virtual ~PaymentGateway() = default;
};""",
      exampleSummary = "Define an abstract Notifier interface implemented by EmailNotifier.",
      workingProgram = """#include <iostream>
using namespace std;

class Notifier {
public:
    virtual void send(const string& msg) = 0;
    virtual ~Notifier() = default;
};

class EmailNotifier : public Notifier {
public:
    void send(const string& msg) override {
        cout << "Email: " << msg;
    }
};

int main() {
    Notifier* n = new EmailNotifier();
    n->send("Course Ready");
    delete n;
    return 0;
}""",
      expectedOutput = "Email: Course Ready",
      lineByLineExplanation = listOf(
        CppLineExplanation("virtual void send(const string& msg) = 0;", "Pure virtual function making Notifier abstract."),
        CppLineExplanation("void send(const string& msg) override", "Concrete subclass provides actual behavior.")
      ),
      realWorldApplications = listOf("Database drivers, payment SDKs, and hardware abstraction layers (HAL)"),
      commonErrors = listOf("Trying to create `Notifier n;` of an abstract class directly."),
      practiceQuestions = listOf("Create an abstract `Storage` class with `SmsNotifier` / `DiskStorage` subclasses."),
      mcq = CppLessonMcq(
        question = "What makes a C++ class an Abstract Class?",
        options = listOf("Having private fields", "Containing at least one pure virtual function (`= 0`)", "Having static methods", "Using `struct`"),
        correctIndex = 1,
        explanation = "Any class containing at least one pure virtual function (`= 0`) is abstract."
      )
    ),
    CppLesson(
      id = "cpp_a_04",
      number = 4,
      level = CppLevel.ADVANCED,
      topicName = "Inheritance",
      introduction = "Inheritance lets specialized classes reuse and extend battle-tested code from a base class.",
      definition = "Inheritance is an OOP mechanism where a derived (child) class acquires properties and behaviors from a base (parent) class using `class Child : public Parent`.",
      detailedExplanation = "`public` inheritance expresses an 'is-a' relationship (`Dog` is an `Animal`). Public and protected members of the base class become accessible in the derived class, while base private members stay protected.",
      importantPoints = listOf(
        "Syntax: `class Derived : public Base { ... };`.",
        "Base constructor runs BEFORE derived constructor.",
        "Derived destructor runs BEFORE base destructor."
      ),
      syntax = """class Animal { public: void eat() { cout << "Eating"; } };
class Dog : public Animal { public: void bark() { cout << "Woof"; } };""",
      exampleSummary = "Inherit Vehicle properties inside Car.",
      workingProgram = """#include <iostream>
using namespace std;

class Vehicle {
public:
    int wheels = 4;
    void start() { cout << "Engine Started\n"; }
};

class Car : public Vehicle {
public:
    void drive() { cout << "Driving on " << wheels << " wheels"; }
};

int main() {
    Car c;
    c.start();
    c.drive();
    return 0;
}""",
      expectedOutput = "Engine Started\nDriving on 4 wheels",
      lineByLineExplanation = listOf(
        CppLineExplanation("class Car : public Vehicle", "Car inherits `wheels` and `start()` from Vehicle."),
        CppLineExplanation("c.start(); c.drive();", "Uses both inherited and specialized methods.")
      ),
      realWorldApplications = listOf("UI widget hierarchies, game character classes, and exception hierarchies"),
      commonErrors = listOf("Forgetting `public` in `class Car : Vehicle` (defaults to private inheritance!)."),
      practiceQuestions = listOf("Create `Person -> Employee` adding `salary`."),
      mcq = CppLessonMcq(
        question = "If you write `class Dog : Animal {};` without specifying `public`, what inheritance mode does C++ use?",
        options = listOf("public", "private", "protected", "virtual"),
        correctIndex = 1,
        explanation = "For `class` declarations, omitted inheritance access defaults to `private` inheritance."
      )
    ),
    CppLesson(
      id = "cpp_a_05",
      number = 5,
      level = CppLevel.ADVANCED,
      topicName = "Single Inheritance",
      introduction = "Single inheritance is the cleanest, most direct parent-to-child hierarchy.",
      definition = "Single inheritance occurs when one derived class inherits directly from exactly one base class.",
      detailedExplanation = "The base class provides shared core fields and constructors, and the derived class invokes the base constructor via its member initializer list `: Base(args)`.",
      importantPoints = listOf(
        "One Base class -> One Derived class.",
        "Pass constructor arguments up via `: Base(arg)`.",
        "Zero ambiguity or diamond inheritance problems."
      ),
      syntax = """class Derived : public Base {
public:
    Derived(int x) : Base(x) {}
};""",
      exampleSummary = "Build a Manager subclass from Employee using base constructor forwarding.",
      workingProgram = """#include <iostream>
using namespace std;

class Employee {
protected:
    string name;
public:
    Employee(string n) : name(n) {}
};

class Developer : public Employee {
    string lang;
public:
    Developer(string n, string l) : Employee(n), lang(l) {}
    void show() { cout << name << " codes in " << lang; }
};

int main() {
    Developer d("Arjun", "C++");
    d.show();
    return 0;
}""",
      expectedOutput = "Arjun codes in C++",
      lineByLineExplanation = listOf(
        CppLineExplanation("Developer(string n, string l) : Employee(n), lang(l)", "Forwards n to Employee constructor.")
      ),
      realWorldApplications = listOf("Exception subclasses (`runtime_error`), domain entities"),
      commonErrors = listOf("Forgetting to call parameterized Base constructor when Base lacks a default constructor."),
      practiceQuestions = listOf("Create `Account -> SavingsAccount` adding `interestRate`."),
      mcq = CppLessonMcq(
        question = "In Single Inheritance, how is a parameterized Base constructor called from Derived?",
        options = listOf("Using super()", "Using Derived(...) : Base(...) initializer list", "Calling Base() inside body", "Automatically with no arguments"),
        correctIndex = 1,
        explanation = "C++ uses the member initializer list `: Base(args)` to invoke base constructors."
      )
    ),
    CppLesson(
      id = "cpp_a_06",
      number = 6,
      level = CppLevel.ADVANCED,
      topicName = "Multiple Inheritance",
      introduction = "Unlike Java or C#, C++ allows a single class to combine capabilities from multiple independent parent classes.",
      definition = "Multiple inheritance lets one derived class inherit from two or more base classes (`class C : public A, public B`).",
      detailedExplanation = "Multiple inheritance shines when combining orthogonal interfaces (such as `Printable` and `Serializable`). If two bases define a function with the same name, disambiguate explicitly using `A::func()` or `B::func()`.",
      importantPoints = listOf(
        "Comma-separated base list: `class SmartPhone : public Camera, public Phone`.",
        "Resolve name collisions with scope resolution `Camera::capture()`.",
        "Use `virtual` base classes if two parents share a common grandparent (Diamond Problem)."
      ),
      syntax = """class SmartWatch : public Clock, public FitnessTracker {};""",
      exampleSummary = "Combine AudioPlayer and VideoPlayer into MediaDevice.",
      workingProgram = """#include <iostream>
using namespace std;

class Audio { public: void playAudio() { cout << "Audio "; } };
class Video { public: void playVideo() { cout << "Video"; } };

class MediaPlayer : public Audio, public Video {};

int main() {
    MediaPlayer mp;
    mp.playAudio();
    mp.playVideo();
    return 0;
}""",
      expectedOutput = "Audio Video",
      lineByLineExplanation = listOf(
        CppLineExplanation("class MediaPlayer : public Audio, public Video", "Inherits capabilities from both Audio and Video.")
      ),
      realWorldApplications = listOf("COM/plugin mixins and combining pure interface classes"),
      commonErrors = listOf("Ambiguity error when both parent classes have identically named methods."),
      practiceQuestions = listOf("Create `Scanner` and `Printer` bases inherited by `AllInOne`."),
      mcq = CppLessonMcq(
        question = "How do you resolve an ambiguous method `show()` inherited from both `BaseA` and `BaseB`?",
        options = listOf("`obj.show()`", "`obj.BaseA::show()`", "`BaseA.show(obj)`", "`super::show()`"),
        correctIndex = 1,
        explanation = "Prefixing with the base class name (`obj.BaseA::show()`) resolves multiple-inheritance ambiguity."
      )
    ),
    CppLesson(
      id = "cpp_a_07",
      number = 7,
      level = CppLevel.ADVANCED,
      topicName = "Multilevel Inheritance",
      introduction = "Features can build progressively across generations: Grandparent -> Parent -> Child.",
      definition = "Multilevel inheritance creates a chain where a derived class becomes the base class for another derived class (`A -> B -> C`).",
      detailedExplanation = "Constructors execute top-down from root ancestor `A`, then `B`, then `C`, while destructors clean up in reverse order (`C`, `B`, `A`).",
      importantPoints = listOf(
        "Chain structure: `Grandparent -> Parent -> Child`.",
        "Child receives cumulative public/protected features of all ancestors.",
        "Keep chains reasonably shallow (2–4 levels)."
      ),
      syntax = """class LivingBeing {};
class Mammal : public LivingBeing {};
class Human : public Mammal {};""",
      exampleSummary = "Demonstrate Device -> Computer -> Laptop multilevel chain.",
      workingProgram = """#include <iostream>
using namespace std;

class Device { public: void power() { cout << "On -> "; } };
class Computer : public Device { public: void compute() { cout << "CPU -> "; } };
class Laptop : public Computer { public: void battery() { cout << "100%"; } };

int main() {
    Laptop lap;
    lap.power();
    lap.compute();
    lap.battery();
    return 0;
}""",
      expectedOutput = "On -> CPU -> 100%",
      lineByLineExplanation = listOf(
        CppLineExplanation("class Laptop : public Computer", "Laptop accesses both Computer and Device methods.")
      ),
      realWorldApplications = listOf("GUI Component -> View -> TextView -> Button hierarchies"),
      commonErrors = listOf("Making an intermediate class inherit `private`ly, cutting off ancestors."),
      practiceQuestions = listOf("Build `Shape -> Polygon -> Triangle` multilevel hierarchy."),
      mcq = CppLessonMcq(
        question = "In a multilevel chain `A -> B -> C`, in what order do constructors execute when creating `C`?",
        options = listOf("C, B, A", "A, B, C", "B, A, C", "Only C"),
        correctIndex = 1,
        explanation = "Base ancestors always construct before derived subclasses: A -> B -> C."
      )
    ),
    CppLesson(
      id = "cpp_a_08",
      number = 8,
      level = CppLevel.ADVANCED,
      topicName = "Hierarchical Inheritance",
      introduction = "One common base category frequently branches into multiple sibling specializations.",
      definition = "Hierarchical inheritance occurs when multiple derived classes inherit from a single common base class.",
      detailedExplanation = "For example, `Employee` acts as a shared root for `Developer`, `Designer`, and `Tester`. Each sibling shares core attributes (`name`, `id`) while adding its own specialized methods.",
      importantPoints = listOf(
        "Tree structure: One Parent -> Multiple Sibling Children.",
        "Eliminates duplicating shared fields across related types.",
        "Works powerfully with base pointers (`vector<Shape*>`)."
      ),
      syntax = """class Shape {};
class Circle : public Shape {};
class Rectangle : public Shape {};""",
      exampleSummary = "Model Shape branching into Circle and Triangle.",
      workingProgram = """#include <iostream>
using namespace std;

class Notification {
public:
    void timestamp() { cout << "[Now] "; }
};
class Email : public Notification { public: void send() { timestamp(); cout << "Email\n"; } };
class SMS : public Notification { public: void send() { timestamp(); cout << "SMS"; } };

int main() {
    Email e; SMS s;
    e.send(); s.send();
    return 0;
}""",
      expectedOutput = "[Now] Email\n[Now] SMS",
      lineByLineExplanation = listOf(
        CppLineExplanation("class Email : public Notification", "Both Email and SMS reuse `timestamp()`.")
      ),
      realWorldApplications = listOf("Plugin architectures, UI controls, and document exporters (PDF, CSV)"),
      commonErrors = listOf("Trying to treat siblings `Email` and `SMS` as directly convertible to each other."),
      practiceQuestions = listOf("Create `BankAccount` shared by `Savings` and `Checking`."),
      mcq = CppLessonMcq(
        question = "Which inheritance pattern has one base class inherited by two or more distinct derived classes?",
        options = listOf("Single", "Multiple", "Hierarchical", "Multilevel"),
        correctIndex = 2,
        explanation = "Hierarchical inheritance branches one shared base class into multiple derived classes."
      )
    ),
    CppLesson(
      id = "cpp_a_09",
      number = 9,
      level = CppLevel.ADVANCED,
      topicName = "Hybrid Inheritance",
      introduction = "Complex designs occasionally combine hierarchical and multiple inheritance—introducing the famous Diamond Problem.",
      definition = "Hybrid inheritance combines two or more inheritance patterns (such as hierarchical + multiple), often solved cleanly using `virtual` inheritance to avoid duplicate base subobjects.",
      detailedExplanation = "If `B` and `C` both inherit from `A`, and `D` inherits from both `B` and `C`, `D` would normally hold TWO copies of `A` (Diamond Problem!). Writing `: virtual public A` on `B` and `C` guarantees `D` contains only ONE shared copy of `A`.",
      importantPoints = listOf(
        "Combines multiple + hierarchical/multilevel inheritance.",
        "Diamond Problem causes ambiguous duplicate base fields.",
        "Use `virtual public Base` to share a single base instance."
      ),
      syntax = """class A { public: int id = 1; };
class B : virtual public A {};
class C : virtual public A {};
class D : public B, public C {};""",
      exampleSummary = "Solve the Diamond Problem using virtual base inheritance.",
      workingProgram = """#include <iostream>
using namespace std;

class Base { public: int value = 42; };
class Left : virtual public Base {};
class Right : virtual public Base {};
class Hybrid : public Left, public Right {};

int main() {
    Hybrid h;
    cout << "Unambiguous Value: " << h.value;
    return 0;
}""",
      expectedOutput = "Unambiguous Value: 42",
      lineByLineExplanation = listOf(
        CppLineExplanation("virtual public Base", "Ensures Hybrid shares one single Base subobject, making `h.value` unambiguous.")
      ),
      realWorldApplications = listOf("C++ `iostream` (`istream` + `ostream` -> `iostream` via virtual `ios`)"),
      commonErrors = listOf("Omitting `virtual` in diamond hierarchies, causing ambiguous member compiler errors."),
      practiceQuestions = listOf("Remove `virtual` temporarily and observe the compiler diagnostic."),
      mcq = CppLessonMcq(
        question = "Which keyword prevents duplicate copies of the grandparent class in Diamond Hybrid Inheritance?",
        options = listOf("static", "virtual", "override", "inline"),
        correctIndex = 1,
        explanation = "`virtual` inheritance ensures only one shared instance of the common base class exists."
      )
    ),
    CppLesson(
      id = "cpp_a_10",
      number = 10,
      level = CppLevel.ADVANCED,
      topicName = "Polymorphism",
      introduction = "One interface, many forms: the same command like `draw()` behaves uniquely for Circle, Square, or Text.",
      definition = "Polymorphism ('many forms') allows the same function call or operator to behave differently depending on argument types (compile-time) or actual object type (runtime).",
      detailedExplanation = "C++ splits polymorphism into two sharp categories: Compile-time (Static) polymorphism via function/operator overloading and templates, and Runtime (Dynamic) polymorphism via virtual functions and base pointers/references.",
      importantPoints = listOf(
        "Compile-time: Function overloading, Operator overloading, Templates.",
        "Runtime: `virtual` functions overridden in subclasses.",
        "Enables writing generic engines that work with future subclasses seamlessly."
      ),
      syntax = """void render(const Shape& s) { s.draw(); }""",
      exampleSummary = "Show polymorphic dispatch across different Animal subclasses.",
      workingProgram = """#include <iostream>
using namespace std;

class Animal {
public:
    virtual void speak() const { cout << "...\n"; }
    virtual ~Animal() = default;
};
class Cat : public Animal {
public:
    void speak() const override { cout << "Meow\n"; }
};
class Dog : public Animal {
public:
    void speak() const override { cout << "Woof"; }
};

int main() {
    Animal* pets[] = { new Cat(), new Dog() };
    for (Animal* p : pets) { p->speak(); delete p; }
    return 0;
}""",
      expectedOutput = "Meow\nWoof",
      lineByLineExplanation = listOf(
        CppLineExplanation("Animal* pets[] = { new Cat(), new Dog() };", "Stores heterogeneous subclasses via base pointer."),
        CppLineExplanation("p->speak();", "Dispatches dynamically to Cat::speak() then Dog::speak().")
      ),
      realWorldApplications = listOf("Game scene renderers, compiler AST visitors, and plugin hooks"),
      commonErrors = listOf("Passing polymorphic objects by value (`Animal a`), causing object slicing!"),
      practiceQuestions = listOf("Add a `Bird` class overriding `speak()` to print Chirp."),
      mcq = CppLessonMcq(
        question = "What happens if you pass a `Derived` object BY VALUE to a function expecting `Base`?",
        options = listOf("Dynamic dispatch runs Derived", "Object slicing strips Derived data and behavior", "Compile error always", "Memory leak"),
        correctIndex = 1,
        explanation = "Passing by value slices off derived members; always pass polymorphic types by pointer or reference."
      )
    ),
    CppLesson(
      id = "cpp_a_11",
      number = 11,
      level = CppLevel.ADVANCED,
      topicName = "Compile-Time Polymorphism",
      introduction = "When the compiler knows exact types ahead of time, it picks the exact function with zero runtime overhead.",
      definition = "Compile-time (static) polymorphism binds function or operator calls during compilation using Function Overloading, Operator Overloading, or Templates.",
      detailedExplanation = "Because overload and template resolution happen during compilation rather than via a vtable pointer lookup at runtime, compile-time polymorphism delivers maximum C++ speed.",
      importantPoints = listOf(
        "Early binding: resolved completely by the compiler.",
        "Zero runtime overhead (can be fully inlined).",
        "Includes function overloading, operator overloading, and templates."
      ),
      syntax = """void log(int x);
void log(const string& s);""",
      exampleSummary = "Demonstrate compile-time dispatch with overloaded print functions.",
      workingProgram = """#include <iostream>
using namespace std;

void show(int n) { cout << "Int: " << n << "\n"; }
void show(double d) { cout << "Double: " << d << "\n"; }
void show(const string& s) { cout << "String: " << s; }

int main() {
    show(10);
    show(3.14);
    show("C++");
    return 0;
}""",
      expectedOutput = "Int: 10\nDouble: 3.14\nString: C++",
      lineByLineExplanation = listOf(
        CppLineExplanation("show(10); show(3.14); show(\"C++\");", "Compiler binds each call directly to its exact matching overload.")
      ),
      realWorldApplications = listOf("STL algorithms and high-frequency math libraries"),
      commonErrors = listOf("Creating ambiguous implicit conversions between `float` and `double`/`int`."),
      practiceQuestions = listOf("Write overloaded `format()` functions for int, bool, and string."),
      mcq = CppLessonMcq(
        question = "Which pair represents Compile-Time Polymorphism in C++?",
        options = listOf("Virtual functions & overriding", "Function overloading & Templates", "Pointers & References", "New & Delete"),
        correctIndex = 1,
        explanation = "Function overloading, operator overloading, and templates resolve at compile time."
      )
    ),
    CppLesson(
      id = "cpp_a_12",
      number = 12,
      level = CppLevel.ADVANCED,
      topicName = "Runtime Polymorphism",
      introduction = "When object types are only known while the app runs (such as user clicks or loaded plugins), runtime polymorphism chooses behavior dynamically.",
      definition = "Runtime (dynamic) polymorphism selects the overridden derived method at execution time through a base class pointer or reference using `virtual` functions and the vtable.",
      detailedExplanation = "Objects of classes with `virtual` functions carry a hidden `vptr` pointing to a `vtable` (table of function pointers). Calling `basePtr->method()` looks up the real derived implementation dynamically.",
      importantPoints = listOf(
        "Late binding: decided at runtime based on actual object type.",
        "Requires `virtual` on base method and base pointer/reference.",
        "Use `override` keyword in derived classes for compiler-checked safety."
      ),
      syntax = """Base* ptr = new Derived();
ptr->action(); // calls Derived::action""",
      exampleSummary = "Dispatch payment methods at runtime using a base pointer.",
      workingProgram = """#include <iostream>
using namespace std;

class Payment {
public:
    virtual void process(int amt) { cout << "Generic: " << amt; }
    virtual ~Payment() = default;
};
class CardPayment : public Payment {
public:
    void process(int amt) override { cout << "Card Charged: $" << amt; }
};

int main() {
    Payment* p = new CardPayment();
    p->process(50);
    delete p;
    return 0;
}""",
      expectedOutput = "Card Charged: $50",
      lineByLineExplanation = listOf(
        CppLineExplanation("Payment* p = new CardPayment();", "Base pointer holds derived CardPayment instance."),
        CppLineExplanation("p->process(50);", "Runtime vtable routes call to CardPayment::process.")
      ),
      realWorldApplications = listOf("Extensible plugin systems, strategy pattern, and serializer pipelines"),
      commonErrors = listOf("Forgetting `virtual` on the base method, causing static binding to Base instead."),
      practiceQuestions = listOf("Add `UpiPayment` and store both in a vector<Payment*>."),
      mcq = CppLessonMcq(
        question = "What internal mechanism does C++ typically use to implement Runtime Polymorphism?",
        options = listOf("Preprocessor macros", "vtable & vptr (Virtual Method Table)", "Inline expansion", "Static linking"),
        correctIndex = 1,
        explanation = "Compilers generate a virtual method table (vtable) and per-object vptr for dynamic dispatch."
      )
    ),
    CppLesson(
      id = "cpp_a_13",
      number = 13,
      level = CppLevel.ADVANCED,
      topicName = "Virtual Functions",
      introduction = "Marking a base method `virtual` tells C++: 'Check the real derived object before choosing which version to call.'",
      definition = "A `virtual` function is a member function in a base class designed to be overridden in derived classes so calls through base pointers/references invoke the derived implementation.",
      detailedExplanation = "Always annotate overridden child functions with C++11 `override` so typos in parameter types or `const` trigger immediate compiler errors. Also always make base destructors `virtual`!",
      importantPoints = listOf(
        "Declare `virtual` in base class.",
        "Annotate child method with `override` (and optionally `final`).",
        "Always declare `virtual ~Base()` whenever a class has virtual methods."
      ),
      syntax = """class Base {
public:
    virtual void run() const;
    virtual ~Base() = default;
};""",
      exampleSummary = "Use virtual, override, and virtual destructor properly.",
      workingProgram = """#include <iostream>
using namespace std;

class Logger {
public:
    virtual void log(const string& msg) const { cout << "[LOG] " << msg; }
    virtual ~Logger() = default;
};

class ErrorLogger : public Logger {
public:
    void log(const string& msg) const override { cout << "[ERR] " << msg; }
};

void emit(const Logger& l) { l.log("Disk Low"); }

int main() {
    ErrorLogger err;
    emit(err);
    return 0;
}""",
      expectedOutput = "[ERR] Disk Low",
      lineByLineExplanation = listOf(
        CppLineExplanation("void emit(const Logger& l)", "Takes base reference to preserve polymorphism without slicing."),
        CppLineExplanation("void log(...) const override", "Compiler checks signature matches Logger::log.")
      ),
      realWorldApplications = listOf("Mockable test doubles and cross-platform hardware drivers"),
      commonErrors = listOf("Signature mismatch (`const` omitted in child) without `override`, silently hiding instead of overriding."),
      practiceQuestions = listOf("Write a `final` subclass method and verify child classes cannot override it further."),
      mcq = CppLessonMcq(
        question = "Why should every polymorphic base class define a `virtual` destructor?",
        options = listOf("To speed up loops", "So `delete basePtr` properly runs the derived class destructor too", "To allow templates", "It is required for structs"),
        correctIndex = 1,
        explanation = "Without a virtual destructor, deleting a derived object through a base pointer skips the derived destructor and leaks resources."
      )
    ),
    CppLesson(
      id = "cpp_a_14",
      number = 14,
      level = CppLevel.ADVANCED,
      topicName = "Operator Overloading",
      introduction = "Writing `c1 + c2` for two Complex numbers or Vectors feels natural—operator overloading makes custom types behave like built-ins.",
      definition = "Operator overloading gives special user-defined meanings to C++ operators (`+`, `-`, `==`, `<<`, `[]`) when applied to class or struct types.",
      detailedExplanation = "You define `ReturnType operator+(const Type& other) const`. Almost all operators can be overloaded except `::`, `.`, `.*`, and `?:`. Never abuse operator overloading (e.g., making `+` subtract!).",
      importantPoints = listOf(
        "Keyword `operator` followed by symbol (`operator+`, `operator==`).",
        "Preserves operator precedence and operand count.",
        "`<<` for cout printing is typically overloaded as a `friend` function."
      ),
      syntax = """Vec2 operator+(const Vec2& o) const {
    return {x + o.x, y + o.y};
}""",
      exampleSummary = "Overload `+` and `==` for a 2D Point/Vector class.",
      workingProgram = """#include <iostream>
using namespace std;

struct Vec2 {
    int x, y;
    Vec2 operator+(const Vec2& other) const {
        return {x + other.x, y + other.y};
    }
};

int main() {
    Vec2 a{2, 3}, b{4, 5};
    Vec2 sum = a + b;
    cout << "(" << sum.x << ", " << sum.y << ")";
    return 0;
}""",
      expectedOutput = "(6, 8)",
      lineByLineExplanation = listOf(
        CppLineExplanation("Vec2 operator+(const Vec2& other) const", "Adds x and y components of both Vec2 objects."),
        CppLineExplanation("Vec2 sum = a + b;", "Invokes `a.operator+(b)` cleanly.")
      ),
      realWorldApplications = listOf("Linear algebra (`Matrix + Matrix`), `std::string` (`+`), and `std::complex`"),
      commonErrors = listOf("Trying to overload `.` or `::` (forbidden by C++)."),
      practiceQuestions = listOf("Overload `operator==` on `Vec2` to compare coordinates."),
      mcq = CppLessonMcq(
        question = "Which operator CANNOT be overloaded in C++?",
        options = listOf("+", "[]", ":: (Scope Resolution)", "=="),
        correctIndex = 2,
        explanation = "C++ forbids overloading `::`, `.`, `.*`, and `?:`."
      )
    ),
    CppLesson(
      id = "cpp_a_15",
      number = 15,
      level = CppLevel.ADVANCED,
      topicName = "Templates",
      introduction = "Write logic once for `typename T` and let the compiler generate lightning-fast specialized versions for `int`, `double`, or `string`.",
      definition = "Templates enable Generic Programming in C++ by letting functions and classes operate with placeholder types (`template <typename T>`) resolved at compile time.",
      detailedExplanation = "The entire C++ Standard Template Library (`vector<T>`, `map<K,V>`, `sort()`) is powered by templates. Because instantiation occurs during compilation, templated code carries zero runtime boxing overhead.",
      importantPoints = listOf(
        "Syntax: `template <typename T>` (or `template <class T>`).",
        "Instantiated at compile time for each concrete type used.",
        "Avoids duplicating identical code across data types."
      ),
      syntax = """template <typename T>
T maxVal(T a, T b) { return (a > b) ? a : b; }""",
      exampleSummary = "Create a generic swap/max template working across int, double, and string.",
      workingProgram = """#include <iostream>
using namespace std;

template <typename T>
T pickMax(T a, T b) {
    return (a > b) ? a : b;
}

int main() {
    cout << pickMax(10, 25) << " | " << pickMax(3.5, 2.1);
    return 0;
}""",
      expectedOutput = "25 | 3.5",
      lineByLineExplanation = listOf(
        CppLineExplanation("template <typename T>", "Declares type placeholder T."),
        CppLineExplanation("pickMax(10, 25)", "Compiler instantiates `pickMax<int>(int, int)` automatically.")
      ),
      realWorldApplications = listOf("STL containers, Eigen math library, and smart pointers"),
      commonErrors = listOf("Passing two incompatible types like `pickMax(10, 3.5)` without specifying `<double>`."),
      practiceQuestions = listOf("Write a template `swapItems(T& a, T& b)`."),
      mcq = CppLessonMcq(
        question = "When does C++ instantiate concrete machine code from a template?",
        options = listOf("At runtime using reflection", "At compile time for each used type", "Inside the OS kernel", "Never"),
        correctIndex = 1,
        explanation = "C++ templates undergo compile-time code generation for every concrete type instantiated."
      )
    ),
    CppLesson(
      id = "cpp_a_16",
      number = 16,
      level = CppLevel.ADVANCED,
      topicName = "Function Templates",
      introduction = "A single generic function template can replace a dozen overloaded utility functions.",
      definition = "A function template defines a family of functions parameterized by one or more type (or non-type) template parameters.",
      detailedExplanation = "The compiler automatically deduces `T` from the arguments you pass (`printArray(nums, 4)`). Multiple type parameters (`template <typename T, typename U>`) let you mix heterogeneous parameters cleanly.",
      importantPoints = listOf(
        "Type deduction works automatically when argument types match.",
        "Can specify explicit type: `add<double>(5, 2.5)`.",
        "Can pair with `auto` or C++20 `requires` constraints."
      ),
      syntax = """template <typename T>
void printPair(T first, T second) {
    cout << first << ", " << second;
}""",
      exampleSummary = "Write a generic function template to sum any numeric array.",
      workingProgram = """#include <iostream>
using namespace std;

template <typename T>
T arraySum(const T arr[], int n) {
    T total = 0;
    for (int i = 0; i < n; i++) total += arr[i];
    return total;
}

int main() {
    int a[] = {1, 2, 3, 4};
    double d[] = {1.5, 2.5};
    cout << arraySum(a, 4) << " | " << arraySum(d, 2);
    return 0;
}""",
      expectedOutput = "10 | 4",
      lineByLineExplanation = listOf(
        CppLineExplanation("arraySum(a, 4)", "Deduces `T = int`, returning 10."),
        CppLineExplanation("arraySum(d, 2)", "Deduces `T = double`, returning 4.")
      ),
      realWorldApplications = listOf("Generic sorting, searching, and serialization helpers"),
      commonErrors = listOf("Putting template definitions in `.cpp` instead of header `.hpp` files."),
      practiceQuestions = listOf("Write a template function finding the minimum element in an array."),
      mcq = CppLessonMcq(
        question = "How do you explicitly specify `double` when calling `template<typename T> T add(T a, T b)` with `5` and `2.5`?",
        options = listOf("add(double)(5, 2.5)", "add<double>(5, 2.5)", "double::add(5, 2.5)", "add[double](5, 2.5)"),
        correctIndex = 1,
        explanation = "Angle brackets `add<double>(5, 2.5)` explicitly supply the template type argument."
      )
    ),
    CppLesson(
      id = "cpp_a_17",
      number = 17,
      level = CppLevel.ADVANCED,
      topicName = "Class Templates",
      introduction = "How does `vector<int>` store ints while `vector<string>` stores strings using the same design? Class templates!",
      definition = "A class template allows creating generic blueprint classes whose member variables, methods, and return types adapt to template type parameters.",
      detailedExplanation = "Unlike function templates before C++17, older code always explicitly specifies types when instantiating a class template (`Box<int> b;`). Since C++17 (CTAD), constructors can often deduce `<T>` automatically.",
      importantPoints = listOf(
        "Syntax: `template <typename T> class Box { T val; };`.",
        "Instantiation: `Box<string> b(\"Hello\");`.",
        "Foundation of STL containers like `vector<T>`, `stack<T>`, `pair<A, B>`."
      ),
      syntax = """template <typename K, typename V>
struct KeyValue { K key; V value; };""",
      exampleSummary = "Build a generic KeyValue Pair container class template.",
      workingProgram = """#include <iostream>
#include <string>
using namespace std;

template <typename K, typename V>
class PairBox {
    K first;
    V second;
public:
    PairBox(K k, V v) : first(k), second(v) {}
    void show() const { cout << first << " -> " << second << "\n"; }
};

int main() {
    PairBox<int, string> student(101, "Maya");
    PairBox<string, double> grade("C++", 9.8);
    student.show();
    grade.show();
    return 0;
}""",
      expectedOutput = "101 -> Maya\nC++ -> 9.8\n",
      lineByLineExplanation = listOf(
        CppLineExplanation("template <typename K, typename V>", "Two independent type parameters K and V."),
        CppLineExplanation("PairBox<int, string> student(...)", "Instantiates PairBox specialized for int and string.")
      ),
      realWorldApplications = listOf("Generic caches, RingBuffers, Stack<T>, and Result<T, E> wrappers"),
      commonErrors = listOf("Omitting template `<T>` arguments when defining class template methods outside the class."),
      practiceQuestions = listOf("Implement a simple fixed-capacity `Stack<T>` class template."),
      mcq = CppLessonMcq(
        question = "Which syntax correctly instantiates a `Box` class template for `double`?",
        options = listOf("Box(double) b;", "Box<double> b;", "template Box b;", "new Box.double();"),
        correctIndex = 1,
        explanation = "Angle brackets `Box<double>` pass the concrete type argument to the class template."
      )
    )
  )
}
