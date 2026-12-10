package com.example.data

import com.example.model.JavaLesson
import com.example.model.JavaLessonMcq
import com.example.model.JavaLevel
import com.example.model.JavaLineExplanation

object JavaLessonsIntermediatePart3 {
  val lessons: List<JavaLesson> = listOf(
    JavaLesson(
      id = "java_i_34",
      number = 34,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "JVM Memory",
      topicName = "Garbage Collection & Heap/Stack Basics",
      introduction = "How does Java reclaim unused memory automatically so developers rarely chase malloc/free leaks?",
      definition = "Stack stores thread-local primitive variables and method frames; Heap stores all 'new' objects & arrays; Garbage Collection (GC) automatically reclaims unreachable Heap objects.",
      detailedExplanation = "When an object on the Heap has no active reference paths leading from GC Roots (active stack frames, static fields, active threads), modern collectors like G1 GC (default in Java 25/27) or ZGC reclaim its memory automatically during young/mixed GC cycles.",
      importantPoints = listOf(
        "Stack = fast LIFO method calls + references; Heap = shared dynamic objects.",
        "An object becomes eligible for GC once unreachable from all GC Roots.",
        "System.gc() is only a hint—never rely on it for program logic."
      ),
      syntax = "String s = new String(\"Temp\");\ns = null; // Previous object eligible for GC if unreferenced",
      exampleSummary = "Inspect JVM heap statistics via Runtime API.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        Runtime rt = Runtime.getRuntime();
        long freeMb = rt.freeMemory() / (1024 * 1024);
        long totalMb = rt.totalMemory() / (1024 * 1024);
        System.out.println("Heap Total (MB): " + totalMb + ", Free (MB): " + freeMb);
    }
}""",
      expectedOutput = "Heap Total (MB): >0, Free (MB): >0 (JVM dependent)",
      lineByLineExplanation = listOf(
        JavaLineExplanation("Runtime.getRuntime()", "Provides live JVM memory usage metrics.")
      ),
      realWorldApplications = listOf("Tuning server heaps (-Xms/-Xmx) and avoiding memory leaks in static caches."),
      commonErrors = listOf("Thinking automatic GC prevents leaks completely—forgetting to remove entries from a static List still leaks memory!"),
      practiceQuestions = listOf("Contrast Stack vs Heap memory.", "What makes an object eligible for Garbage Collection?"),
      mcq = JavaLessonMcq(
        question = "Where are all Java objects created with 'new' allocated?",
        options = listOf("Method Stack", "JVM Heap", "PC Register", "String Pool only"),
        correctIndex = 1,
        explanation = "Objects and arrays live on the shared JVM Heap where Garbage Collection manages them."
      )
    ),
    JavaLesson(
      id = "java_i_35",
      number = 35,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Modern Java",
      topicName = "Immutable Objects & Record Basics",
      introduction = "Writing 60 lines of constructors, getters, equals, hashCode, and toString for a simple Point or User DTO used to feel exhausting.",
      definition = "Finalized in Java 16+ (and standard in Java 17/21/25 LTS), a 'record' creates a concise, immutable data carrier automatically generating private final fields, constructor, accessors, equals(), hashCode(), and toString().",
      detailedExplanation = "Records are implicitly final classes with shallowly immutable fields. You can still add validation inside a compact constructor 'record Point(int x, int y) { Point { if (x < 0) throw ...; } }'!",
      importantPoints = listOf(
        "Replaces verbose POJO boilerplate with 1 clean declaration line.",
        "Accessor matches field name (e.g., p.name(), not p.getName()).",
        "Java 25 LTS JEP 513 pairs seamlessly with record patterns & flexible validation."
      ),
      syntax = "record StudentDto(String name, int score) {}",
      exampleSummary = "Declare and use a compact Java record.",
      workingProgram = """record StudentDto(String name, int score) {}

public class Main {
    public static void main(String[] args) {
        StudentDto s1 = new StudentDto("Ananya", 95);
        StudentDto s2 = new StudentDto("Ananya", 95);
        System.out.println(s1);
        System.out.println("Value equality s1.equals(s2): " + s1.equals(s2));
    }
}""",
      expectedOutput = "StudentDto[name=Ananya, score=95]\nValue equality s1.equals(s2): true",
      lineByLineExplanation = listOf(
        JavaLineExplanation("record StudentDto(String name, int score) {}", "Auto-generates canonical constructor, getters, equals, hashCode, toString.")
      ),
      realWorldApplications = listOf("Spring Boot REST DTOs, API responses, composite Map keys."),
      commonErrors = listOf("Trying to extend another class from a record or declare non-static mutable fields."),
      practiceQuestions = listOf("Create a record Book(String title, double price) with price >= 0 validation.", "Why are records implicitly final?"),
      mcq = JavaLessonMcq(
        question = "Given 'record User(String name) {}', how do you read the name of u?",
        options = listOf("u.getName()", "u.name()", "u.get(name)", "User.name(u)"),
        correctIndex = 1,
        explanation = "Records generate accessor methods matching the exact component name, e.g., u.name()."
      )
    ),
    JavaLesson(
      id = "java_i_36",
      number = 36,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Modern Java",
      topicName = "instanceof & Pattern Matching",
      introduction = "Checking an object's runtime type and immediately casting it cleanly eliminates redundant boilerplate casts.",
      definition = "Java's 'instanceof' checks runtime type compatibility; Java 16+ Pattern Matching ('if (obj instanceof String s)') binds a typed variable automatically in one step.",
      detailedExplanation = "Pattern matching for instanceof (Java 16+) and pattern matching for switch (Java 21/25) combine type testing, null safety, and scoped extraction cleanly without ClassCastException risks.",
      importantPoints = listOf(
        "null instanceof AnyType safely evaluates to false.",
        "Pattern variable 's' is scoped wherever the pattern strictly matched.",
        "Eliminates ugly manual casts right after instanceof."
      ),
      syntax = "if (obj instanceof String s && s.length() > 3) {\n    System.out.println(s.toUpperCase());\n}",
      exampleSummary = "Use pattern matching instanceof safely across different Object inputs.",
      workingProgram = """public class Main {
    static void inspect(Object item) {
        if (item instanceof String s) {
            System.out.println("String (" + s.length() + "): " + s.toUpperCase());
        } else if (item instanceof Integer n) {
            System.out.println("Doubled int: " + (n * 2));
        } else {
            System.out.println("Other/Null item");
        }
    }

    public static void main(String[] args) {
        inspect("Pbrain");
        inspect(21);
        inspect(null);
    }
}""",
      expectedOutput = "String (6): PBRAIN\nDoubled int: 42\nOther/Null item",
      lineByLineExplanation = listOf(
        JavaLineExplanation("if (item instanceof String s)", "Tests String compatibility and binds variable s simultaneously.")
      ),
      realWorldApplications = listOf("Polymorphic message handlers, AST evaluators, sealed class switches."),
      commonErrors = listOf("Trying to perform an unchecked cast without instanceof causes ClassCastException."),
      practiceQuestions = listOf("What does null instanceof String return?", "Rewrite a classic cast block using Pattern Matching."),
      mcq = JavaLessonMcq(
        question = "What does the expression (null instanceof String) evaluate to?",
        options = listOf("true", "false", "Throws NullPointerException", "Compile error"),
        correctIndex = 1,
        explanation = "The instanceof operator always evaluates to false when the left-hand expression is null."
      )
    ),
    JavaLesson(
      id = "java_i_37",
      number = 37,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Text Processing",
      topicName = "Regular Expressions Intro",
      introduction = "Validating email formats, extracting digits, and checking phone numbers rely on pattern expressions.",
      definition = "java.util.regex.Pattern and Matcher match text against Regular Expressions cleanly (plus String.matches() for quick full-string checks).",
      detailedExplanation = "Use double backslashes inside normal Java strings—e.g. \"\\\\d+\" means one or more digits. Pre-compiling Pattern.compile(...) avoids recompiling regexes repeatedly inside loops.",
      importantPoints = listOf(
        "\\d = digit, \\w = word char, \\s = whitespace, + = 1 or more.",
        "String.matches() checks the ENTIRE string; Matcher.find() searches substrings.",
        "Compile Pattern once for repeated checks."
      ),
      syntax = "Pattern p = Pattern.compile(\"\\\\d+\");\nMatcher m = p.matcher(\"Order #452 total 99\");",
      exampleSummary = "Extract all numbers from a text string using Pattern and Matcher.",
      workingProgram = """import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class Main {
    public static void main(String[] args) {
        String text = "Order 105 costs 450 INR";
        Matcher m = Pattern.compile("\\d+").matcher(text);
        System.out.print("Found numbers: ");
        while (m.find()) {
            System.out.print(m.group() + " ");
        }
        System.out.println();
    }
}""",
      expectedOutput = "Found numbers: 105 450 ",
      lineByLineExplanation = listOf(
        JavaLineExplanation("Pattern.compile(\"\\\\d+\")", "Compiles regex matching 1+ consecutive digits."),
        JavaLineExplanation("while (m.find()) m.group()", "Iterates every matched number substring.")
      ),
      realWorldApplications = listOf("Form email/PIN validation, log scraping, syntax tokenizers."),
      commonErrors = listOf("Forgetting String.matches() anchors the whole string (unlike JS/Python search)."),
      practiceQuestions = listOf("Validate an Indian 6-digit PIN code with regex.", "Contrast matches() vs find()."),
      mcq = JavaLessonMcq(
        question = "Which regex class holds the compiled pattern reusable across many strings?",
        options = listOf("Matcher", "Pattern", "Scanner", "RegexString"),
        correctIndex = 1,
        explanation = "Pattern.compile(...) compiles the regex once; Matcher evaluates it against specific input strings."
      )
    ),
    JavaLesson(
      id = "java_i_38",
      number = 38,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Utilities",
      topicName = "Date & Time Intro (java.time)",
      introduction = "Dates, birthdays, deadlines, and timestamps are cleaner and immutable since Java 8 introduced java.time.",
      definition = "java.time provides immutable value classes LocalDate (date only), LocalTime (time only), LocalDateTime, and DateTimeFormatter.",
      detailedExplanation = "Avoid legacy mutable java.util.Date / Calendar in modern code! Every operation like date.plusDays(7) returns a new LocalDate without mutating the original.",
      importantPoints = listOf(
        "Immutable and thread-safe out of the box.",
        "Months run naturally 1 (January) to 12 (December)—not zero-based!",
        "Format cleanly via DateTimeFormatter.ofPattern(\"dd-MMM-yyyy\")."
      ),
      syntax = "LocalDate d = LocalDate.of(2025, 9, 16).plusDays(10);",
      exampleSummary = "Create, add days to, and format Java 25 LTS release date.",
      workingProgram = """import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Main {
    public static void main(String[] args) {
        LocalDate release = LocalDate.of(2025, 9, 16);
        LocalDate review = release.plusWeeks(2);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy");
        System.out.println("Java 25 LTS : " + release.format(fmt));
        System.out.println("Two weeks + : " + review.format(fmt));
    }
}""",
      expectedOutput = "Java 25 LTS : 16 Sep 2025\nTwo weeks + : 30 Sep 2025",
      lineByLineExplanation = listOf(
        JavaLineExplanation("release.plusWeeks(2)", "Returns a new LocalDate 14 days later immutably.")
      ),
      realWorldApplications = listOf("Invoice due dates, subscription renewals, audit timestamps."),
      commonErrors = listOf("Using lowercase 'mm' instead of uppercase 'MM' for Month in patterns ('mm' is minutes!)."),
      practiceQuestions = listOf("Calculate days between two LocalDates using ChronoUnit.DAYS.between.", "Why avoid legacy java.util.Date?"),
      mcq = JavaLessonMcq(
        question = "In DateTimeFormatter patterns, what does uppercase 'MM' represent vs lowercase 'mm'?",
        options = listOf("Both mean month", "MM = Month of year, mm = Minute of hour", "MM = Milliseconds", "mm = Month"),
        correctIndex = 1,
        explanation = "M stands for Month while m stands for Minute in DateTimeFormatter patterns."
      )
    ),
    JavaLesson(
      id = "java_i_39",
      number = 39,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "OOP Architecture",
      topicName = "Inner Classes (Member & Static Nested)",
      introduction = "Helper classes like LinkedList.Node or Map.Entry belong tightly inside a parent class without polluting package clutter.",
      definition = "Java allows declaring classes inside classes: Static Nested Classes (do not hold an outer instance reference) and Non-Static Member Inner Classes (tied to an outer object).",
      detailedExplanation = "Prefer 'static class Node' unless you genuinely need access to the outer instance's fields—static nested classes prevent accidental outer-object memory leaks!",
      importantPoints = listOf(
        "Static nested class: new Outer.Nested().",
        "Member inner class: outerObj.new Inner(), has access to outer private fields.",
        "Prefer static nested classes for Node/Builder helpers."
      ),
      syntax = "class Tree { static class Node { int val; } }",
      exampleSummary = "Instantiate both a static nested class and a member inner class.",
      workingProgram = """class Campus {
    private String name = "Pbrain Tech";
    static class Department {
        String code = "CSE";
    }
    class InfoPrinter {
        void show() { System.out.println("Campus: " + name); }
    }
}

public class Main {
    public static void main(String[] args) {
        Campus.Department dept = new Campus.Department();
        Campus.InfoPrinter printer = new Campus().new InfoPrinter();
        System.out.println("Dept: " + dept.code);
        printer.show();
    }
}""",
      expectedOutput = "Dept: CSE\nCampus: Pbrain Tech",
      lineByLineExplanation = listOf(
        JavaLineExplanation("new Campus.Department()", "Creates static nested class without any outer Campus instance."),
        JavaLineExplanation("new Campus().new InfoPrinter()", "Requires outer instance so show() can access 'name'.")
      ),
      realWorldApplications = listOf("HashMap.Node, Builder classes (HttpRequest.Builder)."),
      commonErrors = listOf("Holding non-static inner classes inside long-lived threads leaks the outer Activity/Service object."),
      practiceQuestions = listOf("Why should data structure Node classes almost always be static nested?", "Syntax to instantiate an inner class."),
      mcq = JavaLessonMcq(
        question = "Which nested class type does NOT retain an implicit reference to an outer class instance?",
        options = listOf("Member inner class", "Static nested class", "Anonymous class", "Local inner class"),
        correctIndex = 1,
        explanation = "A static nested class has no hidden reference to any enclosing outer instance."
      )
    ),
    JavaLesson(
      id = "java_i_40",
      number = 40,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "OOP Architecture",
      topicName = "Anonymous Inner Classes",
      introduction = "Before lambdas arrived in Java 8, one-off event listeners and comparators relied heavily on anonymous classes—and you still need them for multi-method interfaces!",
      definition = "An anonymous inner class declares and instantiates a single-use subclass or interface implementation inline without giving the class a name.",
      detailedExplanation = "Whenever you need an inline implementation with 2+ abstract methods (or extending an abstract class), use an anonymous class: 'new MyInterface() { ... }'. For single-method functional interfaces, modern Java prefers concise lambdas '()-> ...' instead.",
      importantPoints = listOf(
        "Combines declaration and 'new' instantiation in one expression.",
        "Can implement an interface or extend a class/abstract class.",
        "Local variables referenced inside must be final or effectively final."
      ),
      syntax = "Greeting g = new Greeting() {\n    @Override public void sayHi() { System.out.println(\"Hi!\"); }\n};",
      exampleSummary = "Create an anonymous class overriding an interface with multiple methods.",
      workingProgram = """interface Notification {
    void send(String msg);
    String channel();
}

public class Main {
    public static void main(String[] args) {
        Notification email = new Notification() {
            @Override public void send(String msg) {
                System.out.println("[" + channel() + "] " + msg);
            }
            @Override public String channel() { return "EMAIL"; }
        };
        email.send("Java Intermediate Complete!");
    }
}""",
      expectedOutput = "[EMAIL] Java Intermediate Complete!",
      lineByLineExplanation = listOf(
        JavaLineExplanation("new Notification() { ... }", "Creates an unnamed concrete implementation on the spot.")
      ),
      realWorldApplications = listOf("Multi-method callbacks, abstract adapters, legacy Swing/Android listeners."),
      commonErrors = listOf("Forgetting semicolon ';' at the closing brace of an anonymous class expression."),
      practiceQuestions = listOf("When must you use an anonymous class instead of a lambda?", "What does 'effectively final' mean?"),
      mcq = JavaLessonMcq(
        question = "When is an anonymous inner class required instead of a lambda expression?",
        options = listOf("When implementing Runnable", "When implementing an interface with two or more abstract methods", "When using Comparator", "Always in Java 25"),
        correctIndex = 1,
        explanation = "Lambdas work only with Functional Interfaces (1 abstract method); multi-method interfaces require classes or anonymous classes."
      )
    )
  )
}
