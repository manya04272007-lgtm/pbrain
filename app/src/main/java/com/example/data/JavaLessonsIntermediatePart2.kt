package com.example.data

import com.example.model.JavaLesson
import com.example.model.JavaLessonMcq
import com.example.model.JavaLevel
import com.example.model.JavaLineExplanation

object JavaLessonsIntermediatePart2 {
  val lessons: List<JavaLesson> = listOf(
    JavaLesson(
      id = "java_i_21",
      number = 21,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Core Mechanics",
      topicName = "Variable Scope & Lifetime",
      introduction = "Knowing where a variable is visible—and when memory reclaims it—prevents name collisions and lifetime bugs.",
      definition = "Java variables exist in block scope (inside { }/loops), method/local scope, instance scope (per object), or class/static scope (for the lifetime of the loaded class).",
      detailedExplanation = "A loop variable 'i' vanishes the moment its for-loop finishes. Shadowing occurs if a local parameter shares an instance field's name—resolved cleanly with 'this.field'.",
      importantPoints = listOf(
        "Block/local variables live only on the current stack frame.",
        "Instance fields live on the Heap until the object is GC'd.",
        "Static variables live for the lifetime of the loaded class."
      ),
      syntax = "for (int i = 0; i < 3; i++) { /* i visible here */ }\n// i not visible here",
      exampleSummary = "Compare static, instance, and block scopes cleanly.",
      workingProgram = """public class Main {
    static int classCounter = 100;
    int instanceId = 1;

    public static void main(String[] args) {
        int localVal = 25;
        if (localVal > 10) {
            int innerVal = localVal + 5;
            System.out.println("Inner=" + innerVal + ", Static=" + classCounter);
        }
        System.out.println("Instance=" + new Main().instanceId);
    }
}""",
      expectedOutput = "Inner=30, Static=100\nInstance=1",
      lineByLineExplanation = listOf(
        JavaLineExplanation("int innerVal = localVal + 5;", "Exists strictly inside the enclosing if-block.")
      ),
      realWorldApplications = listOf("Preventing stale global state in multi-request servers."),
      commonErrors = listOf("Trying to print a loop counter 'i' outside the loop where it was declared."),
      practiceQuestions = listOf("Define local vs instance vs static lifetime.", "What is variable shadowing?"),
      mcq = JavaLessonMcq(
        question = "Where does a variable declared inside a 'for (int i = 0; i < 5; i++)' header remain accessible?",
        options = listOf("Anywhere in main()", "Only inside that for loop", "Across the whole class", "Until GC runs"),
        correctIndex = 1,
        explanation = "Loop header variables have block scope restricted strictly to that loop."
      )
    ),
    JavaLesson(
      id = "java_i_22",
      number = 22,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Modern Java",
      topicName = "Local Variable Type Inference (var)",
      introduction = "Modern Java keeps strict static typing while removing redundant type repetition on local variables.",
      definition = "Introduced in Java 10, 'var' lets javac infer a local variable's static type automatically from its right-hand initializer expression.",
      detailedExplanation = "CRITICAL rule: Java is STILL 100% statically typed—'var' is NOT JavaScript dynamic typing! Once inferred (e.g., 'var name = \"Java\"'), 'name' is permanently a String. 'var' works only for initialized local variables and for-loop headers (never fields, parameters, or uninitialized/null declarations).",
      importantPoints = listOf(
        "Compile-time inference—zero runtime overhead.",
        "Allowed only on initialized local variables & loop variables.",
        "Forbidden for class fields, method parameters, and 'var x = null;'."
      ),
      syntax = "var courses = java.util.List.of(\"Java 25\", \"Spring Boot\");",
      exampleSummary = "Use var with Strings, numbers, and lists cleanly.",
      workingProgram = """import java.util.List;

public class Main {
    public static void main(String[] args) {
        var title = "Java 25 LTS";
        var scores = List.of(90, 95, 98);
        for (var s : scores) {
            System.out.println(title + " score: " + s);
        }
    }
}""",
      expectedOutput = "Java 25 LTS score: 90\nJava 25 LTS score: 95\nJava 25 LTS score: 98",
      lineByLineExplanation = listOf(
        JavaLineExplanation("var title = \"Java 25 LTS\";", "Inferred statically as String at compile time."),
        JavaLineExplanation("var scores = List.of(...);", "Inferred statically as List<Integer>.")
      ),
      realWorldApplications = listOf("Cleaner generics declarations like Map<String, List<Student>>."),
      commonErrors = listOf("Trying to write 'var x;' without an initializer or using 'var' as a method return type."),
      practiceQuestions = listOf("Why does 'var x = null;' fail to compile?", "Does 'var' make Java dynamically typed?"),
      mcq = JavaLessonMcq(
        question = "Where is using 'var' VALID in Java?",
        options = listOf("Method parameter: void f(var x)", "Class field: var count = 0;", "Local initialized variable: var count = 0;", "Uninitialized local: var x;"),
        correctIndex = 2,
        explanation = "var is allowed strictly for local variables with an initializer (and loop variables)."
      )
    ),
    JavaLesson(
      id = "java_i_23",
      number = 23,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "OOP Modifiers",
      topicName = "Static Variables, Methods & Blocks",
      introduction = "Shared configuration counters, Math helpers, and one-time startup initializers belong to the class rather than any single object.",
      definition = "The 'static' keyword binds variables, methods, nested classes, and initializer blocks to the Class itself so only one copy is shared across all instances.",
      detailedExplanation = "Static members load once during Class Initialization and are accessed cleanly via ClassName.member. Remember: static methods have NO 'this' reference, so they cannot directly access non-static instance fields.",
      importantPoints = listOf(
        "Static variable: shared counter across every object created.",
        "Static block 'static { ... }': runs once when class first loads.",
        "Static method cannot reference 'this' or non-static members directly."
      ),
      syntax = "class Counter {\n    static int created = 0;\n    Counter() { created++; }\n}",
      exampleSummary = "Track total constructed instances using a static counter and static block.",
      workingProgram = """class Ticket {
    static int issuedCount;
    static { issuedCount = 1000; }
    final int id;
    Ticket() { id = ++issuedCount; }
}

public class Main {
    public static void main(String[] args) {
        Ticket t1 = new Ticket();
        Ticket t2 = new Ticket();
        System.out.println("T1=" + t1.id + ", T2=" + t2.id + ", Total=" + Ticket.issuedCount);
    }
}""",
      expectedOutput = "T1=1001, T2=1002, Total=1002",
      lineByLineExplanation = listOf(
        JavaLineExplanation("static { issuedCount = 1000; }", "Static initializer runs once before first Ticket is built."),
        JavaLineExplanation("id = ++issuedCount;", "Increments the single shared counter for each object.")
      ),
      realWorldApplications = listOf("Utility classes (Math, Arrays), ID generators, singleton caches."),
      commonErrors = listOf("Calling an instance variable inside main() directly without creating an object."),
      practiceQuestions = listOf("Why can't static methods be overridden cleanly (method hiding instead)?", "Trace execution order of static blocks vs constructors."),
      mcq = JavaLessonMcq(
        question = "When does a static initializer block execute in Java?",
        options = listOf("Every time new Object() runs", "Only once when the class is loaded/initialized by the JVM", "Only when explicitly called", "After main finishes"),
        correctIndex = 1,
        explanation = "Static blocks execute once during class initialization before objects are instantiated."
      )
    ),
    JavaLesson(
      id = "java_i_24",
      number = 24,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "OOP Modifiers",
      topicName = "Final Keyword (Variables, Methods, Classes)",
      introduction = "Locking variables, preventing unsafe subclass overrides, or sealing entire classes enforces rock-solid API invariants.",
      definition = "'final' prevents reassignment (on variables), prevents method overriding in subclasses (on methods), and prevents inheritance altogether (on classes).",
      detailedExplanation = "Classic JDK classes like String, Integer, and Math are all 'final' classes so no subclass can break their security contracts (e.g., String immutability). Note: a 'final List<String> list' cannot point to a NEW list, though elements can still be added unless wrapped in List.of().",
      importantPoints = listOf(
        "final variable -> constant reference/value.",
        "final method -> subclasses cannot @Override it.",
        "final class -> cannot be extended with 'extends'."
      ),
      syntax = "final class SecurityToken { final void verify() {} }",
      exampleSummary = "Demonstrate final field assignment inside constructor (blank final).",
      workingProgram = """final class AppConfig {
    final String env;
    AppConfig(String env) { this.env = env; }
    final String banner() { return "ENV=" + env; }
}

public class Main {
    public static void main(String[] args) {
        AppConfig cfg = new AppConfig("PROD");
        System.out.println(cfg.banner());
    }
}""",
      expectedOutput = "ENV=PROD",
      lineByLineExplanation = listOf(
        JavaLineExplanation("final String env;", "Blank final field initialized once inside constructor.")
      ),
      realWorldApplications = listOf("Immutable DTOs, String class security, safe template methods."),
      commonErrors = listOf("Confusing 'final' reference immutability with deep collection immutability."),
      practiceQuestions = listOf("Contrast final, finally, and finalize (removed in Java 18+).", "Why is java.lang.String declared final?"),
      mcq = JavaLessonMcq(
        question = "What does marking a method 'final' accomplish?",
        options = listOf("Allows calls only once", "Prevents any subclass from overriding it", "Makes it run statically", "Deletes it after execution"),
        correctIndex = 1,
        explanation = "A final method cannot be overridden by subclasses."
      )
    ),
    JavaLesson(
      id = "java_i_25",
      number = 25,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "OOP Core",
      topicName = "This Keyword",
      introduction = "Constructors and setters routinely receive parameter names matching instance field names.",
      definition = "'this' is an implicit reference inside every non-static method/constructor pointing to the current executing object.",
      detailedExplanation = "Three primary uses: 1) 'this.name = name' resolves field shadowing; 2) 'this(args)' chains one constructor to another in the same class (must be the VERY FIRST line in classic Java); 3) 'return this' enables fluent builder chaining.",
      importantPoints = listOf(
        "Refers to current object instance.",
        "Cannot be used inside static methods.",
        "this(...) delegates to another constructor in the same class."
      ),
      syntax = "this.name = name;\nreturn this; // fluent chaining",
      exampleSummary = "Use this for constructor chaining and disambiguation.",
      workingProgram = """class Course {
    String name;
    int hours;
    Course(String name) { this(name, 40); }
    Course(String name, int hours) {
        this.name = name;
        this.hours = hours;
    }
}

public class Main {
    public static void main(String[] args) {
        Course c = new Course("Java 25");
        System.out.println(c.name + " -> " + c.hours + " hrs");
    }
}""",
      expectedOutput = "Java 25 -> 40 hrs",
      lineByLineExplanation = listOf(
        JavaLineExplanation("Course(String name) { this(name, 40); }", "Delegates default hours cleanly to the 2-arg constructor.")
      ),
      realWorldApplications = listOf("Fluent Builders, POJO constructors, fluent configuration APIs."),
      commonErrors = listOf("Placing statements before super()/this() in JDK 17 (note: Java 25 JEP 513 now permits validation before super/this!)."),
      practiceQuestions = listOf("Write a fluent StringBuilder-like chain using return this.", "List 3 uses of 'this'."),
      mcq = JavaLessonMcq(
        question = "Which of the following resolves parameter shadowing inside a setter method?",
        options = listOf("super.field = field", "this.field = field", "self.field = field", "static.field = field"),
        correctIndex = 1,
        explanation = "this.field unambiguously targets the instance field rather than the local parameter."
      )
    ),
    JavaLesson(
      id = "java_i_26",
      number = 26,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "OOP Core",
      topicName = "Constructors & Overloading",
      introduction = "Objects shouldn't start life half-configured—constructors guarantee valid initial state on creation.",
      definition = "A constructor is a special class-named initializer invoked automatically by 'new', carrying NO return type (not even void).",
      detailedExplanation = "If you write zero constructors, javac generates a public/default no-arg constructor automatically. Once you define any parameterized constructor, that automatic default disappears unless you explicitly add a no-arg constructor too! Overloading constructors supports flexible creation options.",
      importantPoints = listOf(
        "Exact same name as the class; NO return type.",
        "Default no-arg constructor disappears once you declare any constructor.",
        "Constructor overloading provides default and full initialization."
      ),
      syntax = "class User {\n    String name;\n    User() { this(\"Guest\"); }\n    User(String n) { name = n; }\n}",
      exampleSummary = "Demonstrate overloaded constructors initializing a Student object.",
      workingProgram = """class Student {
    String name;
    int score;
    Student() { this("Anonymous", 0); }
    Student(String name, int score) {
        this.name = name;
        this.score = score;
    }
}

public class Main {
    public static void main(String[] args) {
        Student a = new Student();
        Student b = new Student("Riya", 96);
        System.out.println(a.name + "=" + a.score + ", " + b.name + "=" + b.score);
    }
}""",
      expectedOutput = "Anonymous=0, Riya=96",
      lineByLineExplanation = listOf(
        JavaLineExplanation("new Student()", "Calls 0-arg constructor which delegates default values.")
      ),
      realWorldApplications = listOf("Domain entities, HTTP client builders, immutable Value Objects."),
      commonErrors = listOf("Accidentally putting 'void' in front of a constructor turns it into a normal method!"),
      practiceQuestions = listOf("Why does adding a 1-arg constructor break 'new Student()'?", "Can constructors be private (Singleton)?"),
      mcq = JavaLessonMcq(
        question = "What happens if you add 'void' before a constructor name?",
        options = listOf("Compile error immediately", "Java treats it as a regular method instead of a constructor", "It still constructs objects", "Makes it static"),
        correctIndex = 1,
        explanation = "Constructors have no return type; writing 'void MyClass()' defines a regular method."
      )
    ),
    JavaLesson(
      id = "java_i_27",
      number = 27,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Architecture",
      topicName = "Packages & Import Statements",
      introduction = "Large applications contain thousands of classes—packages group related classes into clean folders and prevent name clashes.",
      definition = "A package is a hierarchical namespace (e.g., com.pbrain.model) organizing classes; 'import' brings classes from other packages into scope.",
      detailedExplanation = "java.lang is automatically imported in every file (String, System, Math). Static imports ('import static java.lang.Math.*;') let you call sqrt(16) directly without 'Math.'. Java 25 LTS (JEP 511) also adds 'import module java.base;' for concise module-wide imports.",
      importantPoints = listOf(
        "Reverse-domain naming convention: com.company.feature.",
        "java.lang is auto-imported everywhere.",
        "Single-class imports (import java.util.List;) are clearer than wildcard '*'."
      ),
      syntax = "import java.util.List;\nimport static java.lang.Math.sqrt;",
      exampleSummary = "Combine regular and static imports cleanly.",
      workingProgram = """import java.util.ArrayList;
import static java.lang.Math.sqrt;

public class Main {
    public static void main(String[] args) {
        ArrayList<Double> roots = new ArrayList<>();
        roots.add(sqrt(49));
        roots.add(sqrt(81));
        System.out.println("Roots: " + roots);
    }
}""",
      expectedOutput = "Roots: [7.0, 9.0]",
      lineByLineExplanation = listOf(
        JavaLineExplanation("import static java.lang.Math.sqrt;", "Lets main invoke sqrt(...) without Math. prefix.")
      ),
      realWorldApplications = listOf("Layered architectures: controller, service, repository, model."),
      commonErrors = listOf("Name collision importing java.util.Date and java.sql.Date with wildcards."),
      practiceQuestions = listOf("Which package never requires an explicit import statement?", "Explain reverse domain package naming."),
      mcq = JavaLessonMcq(
        question = "Which Java package is imported automatically into every source file?",
        options = listOf("java.util", "java.io", "java.lang", "java.net"),
        correctIndex = 2,
        explanation = "java.lang (containing String, Math, System, Integer) is always implicitly imported."
      )
    ),
    JavaLesson(
      id = "java_i_28",
      number = 28,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "OOP Core",
      topicName = "Access Modifiers",
      introduction = "Controlled visibility protects internal implementation details while exposing safe public APIs.",
      definition = "Java provides 4 access levels: private (same class only), default/package-private (same package), protected (same package + subclasses), and public (everywhere).",
      detailedExplanation = "Keep internal fields 'private' by default, expose documented behavior via 'public' methods, and use 'protected' sparingly for subclass extension hooks.",
      importantPoints = listOf(
        "Strictest -> Widest: private -> default (no keyword) -> protected -> public.",
        "Top-level classes can only be public or package-private.",
        "An overriding method cannot narrow visibility below its superclass method."
      ),
      syntax = "private double balance;\npublic double getBalance() { return balance; }",
      exampleSummary = "Protect internal Account fields with private access.",
      workingProgram = """class Vault {
    private String secretCode = "PBRAIN-25";
    public String getMaskedHint() {
        return secretCode.substring(0, 2) + "****";
    }
}

public class Main {
    public static void main(String[] args) {
        Vault v = new Vault();
        System.out.println("Hint: " + v.getMaskedHint());
    }
}""",
      expectedOutput = "Hint: PB****",
      lineByLineExplanation = listOf(
        JavaLineExplanation("private String secretCode", "Prevents outside code from reading raw secret directly.")
      ),
      realWorldApplications = listOf("Preventing external classes from corrupting bank balances or caches."),
      commonErrors = listOf("Trying to access a private field from another class causes compile error."),
      practiceQuestions = listOf("List all 4 access modifiers and their visibility scope.", "Can a top-level class be marked private?"),
      mcq = JavaLessonMcq(
        question = "Which modifier restricts access strictly to inside the declaring class only?",
        options = listOf("protected", "default (no keyword)", "private", "public"),
        correctIndex = 2,
        explanation = "private members are accessible solely within the class in which they are declared."
      )
    ),
    JavaLesson(
      id = "java_i_29",
      number = 29,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "OOP Core",
      topicName = "Encapsulation",
      introduction = "Why write private fields plus getter/setter methods instead of public fields? Encapsulation protects invariants!",
      definition = "Encapsulation bundles data (fields) and behavior (methods) inside a single class unit while hiding fields as private and validating modifications through methods.",
      detailedExplanation = "If balance were public, bad caller code could set 'acc.balance = -50000'. Encapsulation keeps 'balance' private so 'deposit(amount)' rejects negative amounts cleanly and preserves data integrity.",
      importantPoints = listOf(
        "Hide state with 'private' fields.",
        "Validate updates inside public setters/domain methods.",
        "Enables changing internal storage later without breaking external callers."
      ),
      syntax = "public void deposit(double amt) {\n    if (amt > 0) balance += amt;\n}",
      exampleSummary = "Protect a BankAccount balance from invalid negative deposits.",
      workingProgram = """class BankAccount {
    private double balance = 1000.0;
    public void deposit(double amount) {
        if (amount > 0) balance += amount;
    }
    public double getBalance() { return balance; }
}

public class Main {
    public static void main(String[] args) {
        BankAccount acc = new BankAccount();
        acc.deposit(-500); // safely ignored
        acc.deposit(250);
        System.out.println("Safe balance: " + acc.getBalance());
    }
}""",
      expectedOutput = "Safe balance: 1250.0",
      lineByLineExplanation = listOf(
        JavaLineExplanation("if (amount > 0) balance += amount;", "Invariant guard prevents negative deposit corruption.")
      ),
      realWorldApplications = listOf("Banking wallets, age/email validation in user entities."),
      commonErrors = listOf("Exposing raw mutable Lists directly in a getter—return List.copyOf(list) instead."),
      practiceQuestions = listOf("Write an encapsulated Thermostat class limiting temp between 10 and 35.", "How does encapsulation support maintainability?"),
      mcq = JavaLessonMcq(
        question = "How is proper Encapsulation achieved in Java?",
        options = listOf("Making all fields public static", "Marking fields private and controlling access via public validated methods", "Extending Object", "Writing everything inside main"),
        correctIndex = 1,
        explanation = "Encapsulation hides internal fields with 'private' and exposes safe controlled methods."
      )
    ),
    JavaLesson(
      id = "java_i_30",
      number = 30,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Algorithms",
      topicName = "Nested Loops & Pattern Logic",
      introduction = "Sorting algorithms, 2D matrices, and campus placement star/number patterns all rely on nested loop mastery.",
      definition = "A nested loop places an inner loop inside an outer loop's body; for each single turn of the outer loop, the inner loop runs to completion.",
      detailedExplanation = "Think in rows and columns: outer loop controls Row r (1..n), inner loop controls Columns c (1..r for triangles, or 1..n for grids). Total steps = outer * inner, e.g. O(N^2).",
      importantPoints = listOf(
        "Outer loop = rows; inner loop = columns per row.",
        "Print inner values with print(), then println() at end of each row.",
        "Always check time complexity O(R * C) for large inputs."
      ),
      syntax = "for (int r = 1; r <= n; r++) {\n    for (int c = 1; c <= r; c++) System.out.print(\"* \");\n    System.out.println();\n}",
      exampleSummary = "Print a right-angled number triangle.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        for (int r = 1; r <= 4; r++) {
            for (int c = 1; c <= r; c++) {
                System.out.print(c + " ");
            }
            System.out.println();
        }
    }
}""",
      expectedOutput = "1 \n1 2 \n1 2 3 \n1 2 3 4 ",
      lineByLineExplanation = listOf(
        JavaLineExplanation("System.out.print(c + \" \");", "Prints columns on the same line before System.out.println() advances row.")
      ),
      realWorldApplications = listOf("Bubble/Selection sort, matrix multiplication, seat-map rendering."),
      commonErrors = listOf("Using outer variable i inside inner loop header by mistake."),
      practiceQuestions = listOf("Print a 4-row inverted star pyramid.", "Find all pairs (i, j) summing to target K."),
      mcq = JavaLessonMcq(
        question = "How many times does the inner print run for: for(i=0;i<3;i++) for(j=0;j<4;j++)?",
        options = listOf("7", "12", "3", "4"),
        correctIndex = 1,
        explanation = "3 outer iterations x 4 inner iterations = 12 executions."
      )
    ),
    JavaLesson(
      id = "java_i_31",
      number = 31,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Utilities",
      topicName = "Arrays Utility Class",
      introduction = "Why hand-write sorting or equality checks when java.util.Arrays delivers Dual-Pivot Quicksort and binarySearch in one call?",
      definition = "java.util.Arrays provides optimized static helpers for arrays: sort(), parallelSort(), binarySearch(), fill(), copyOf(), equals(), and toString().",
      detailedExplanation = "Always sort an array BEFORE calling Arrays.binarySearch(arr, key)—binarySearch on unsorted data produces undefined results! Use Arrays.copyOf(arr, newLen) to clone or resize cleanly.",
      importantPoints = listOf(
        "Arrays.sort(arr): O(N log N) fast in-place sort.",
        "Arrays.binarySearch(arr, key): O(log N) search on ALREADY SORTED array.",
        "Arrays.equals(a, b) compares element contents (unlike a == b!)."
      ),
      syntax = "Arrays.sort(nums);\nint idx = Arrays.binarySearch(nums, 42);",
      exampleSummary = "Sort, binary-search, copy, and format an int array.",
      workingProgram = """import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        int[] data = {42, 7, 19, 3, 25};
        Arrays.sort(data);
        int pos = Arrays.binarySearch(data, 19);
        int[] copy = Arrays.copyOf(data, 3);
        System.out.println("Sorted: " + Arrays.toString(data));
        System.out.println("Index of 19: " + pos + ", Top 3: " + Arrays.toString(copy));
    }
}""",
      expectedOutput = "Sorted: [3, 7, 19, 25, 42]\nIndex of 19: 2, Top 3: [3, 7, 19]",
      lineByLineExplanation = listOf(
        JavaLineExplanation("Arrays.sort(data);", "Sorts ascending before binarySearch."),
        JavaLineExplanation("Arrays.copyOf(data, 3);", "Creates a 3-element slice cleanly.")
      ),
      realWorldApplications = listOf("Binary search lookups, leaderboards, defensive array copying."),
      commonErrors = listOf("Calling Arrays.binarySearch() before sorting the array."),
      practiceQuestions = listOf("Compare a == b vs Arrays.equals(a, b).", "Sort a String[] alphabetically."),
      mcq = JavaLessonMcq(
        question = "What precondition is required before calling Arrays.binarySearch(arr, target)?",
        options = listOf("Array must have even length", "Array must already be sorted in ascending order", "Array must contain only positive numbers", "Array must be 2D"),
        correctIndex = 1,
        explanation = "Binary search only works correctly on sorted arrays."
      )
    ),
    JavaLesson(
      id = "java_i_32",
      number = 32,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Utilities",
      topicName = "Math Utility Class",
      introduction = "Square roots, powers, absolute values, rounding, and random dice rolls are all one static call away in java.lang.Math.",
      definition = "java.lang.Math offers static mathematical constants (Math.PI, Math.E) and precision operations (max, min, abs, pow, sqrt, cbrt, round, ceil, floor, random).",
      detailedExplanation = "Note: Math.pow() and Math.sqrt() return double. Math.floor() rounds down toward negative infinity (-2.3 -> -3.0); Math.ceil() rounds up (-2.3 -> -2.0); Math.random() yields a double in [0.0, 1.0).",
      importantPoints = listOf(
        "No import required (lives in java.lang).",
        "All methods are static—Math constructor is private.",
        "Prefer java.util.Random or ThreadLocalRandom for clean bounded ints."
      ),
      syntax = "double hyp = Math.sqrt(Math.pow(3, 2) + Math.pow(4, 2));",
      exampleSummary = "Demonstrate Math hypotenuse, floor, ceil, round, and abs.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        System.out.println("Hypotenuse(3,4) = " + Math.hypot(3, 4));
        System.out.println("ceil(4.2)=" + Math.ceil(4.2) + ", floor(4.8)=" + Math.floor(4.8));
        System.out.println("round(4.5)=" + Math.round(4.5) + ", abs(-19)=" + Math.abs(-19));
    }
}""",
      expectedOutput = "Hypotenuse(3,4) = 5.0\nceil(4.2)=5.0, floor(4.8)=4.0\nround(4.5)=5, abs(-19)=19",
      lineByLineExplanation = listOf(
        JavaLineExplanation("Math.hypot(3, 4)", "Computes sqrt(3^2 + 4^2) without intermediate overflow.")
      ),
      realWorldApplications = listOf("Game physics, compound interest, geometry distance formulas."),
      commonErrors = listOf("Expecting (int) Math.random() * 10 to give 0..9—parentheses needed: (int)(Math.random() * 10)!"),
      practiceQuestions = listOf("Roll a simulated 6-sided die (1..6) using Math.random().", "Find distance between two (x,y) coordinates."),
      mcq = JavaLessonMcq(
        question = "What does Math.floor(7.99) evaluate to?",
        options = listOf("8.0", "7.0", "7", "8"),
        correctIndex = 1,
        explanation = "Math.floor returns the largest double value less than or equal to the argument (7.0)."
      )
    ),
    JavaLesson(
      id = "java_i_33",
      number = 33,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Modern Core",
      topicName = "Enum Basics",
      introduction = "Represent fixed sets of choices like days, order statuses, or traffic signals with compile-time safety instead of error-prone magic numbers.",
      definition = "An 'enum' defines a special type representing a fixed set of named constant instances, which can also carry fields, private constructors, and methods.",
      detailedExplanation = "Enums work seamlessly inside switch statements without redundant prefixes, compare safely using ==, and automatically give values(), name(), and valueOf().",
      importantPoints = listOf(
        "Type-safe fixed constant set (prevents invalid status codes).",
        "Enums can contain fields, private constructors, and helper methods.",
        "Values can be compared with == directly."
      ),
      syntax = "enum Status { PENDING, PAID, SHIPPED }",
      exampleSummary = "Create an OrderStatus enum with priority fields and switch dispatch.",
      workingProgram = """enum OrderStatus {
    PLACED(1), SHIPPED(2), DELIVERED(3);
    final int step;
    OrderStatus(int step) { this.step = step; }
}

public class Main {
    public static void main(String[] args) {
        OrderStatus st = OrderStatus.SHIPPED;
        System.out.println("Status: " + st + " (Step #" + st.step + ")");
    }
}""",
      expectedOutput = "Status: SHIPPED (Step #2)",
      lineByLineExplanation = listOf(
        JavaLineExplanation("PLACED(1), SHIPPED(2), DELIVERED(3);", "Each enum constant calls the private enum constructor.")
      ),
      realWorldApplications = listOf("HTTP methods, User roles, State machines, Currency codes."),
      commonErrors = listOf("Trying to mark an enum constructor public—enum constructors are always implicitly private."),
      practiceQuestions = listOf("Add a method getLabel() inside an enum.", "Iterate all constants using .values()."),
      mcq = JavaLessonMcq(
        question = "Which static method returns an array of all constants inside an enum?",
        options = listOf("list()", "all()", "values()", "entries()"),
        correctIndex = 2,
        explanation = "Every Java enum exposes a compiler-generated values() method returning all constants in declaration order."
      )
    )
  )
}
