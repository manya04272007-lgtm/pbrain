package com.example.data

import com.example.model.JavaLesson
import com.example.model.JavaLessonMcq
import com.example.model.JavaLevel
import com.example.model.JavaLineExplanation

object JavaLessonsBeginnerPart1 {
  val lessons: List<JavaLesson> = listOf(
    JavaLesson(
      id = "java_b_01",
      number = 1,
      level = JavaLevel.BEGINNER,
      sectionTag = "Fundamentals",
      topicName = "Introduction to Java",
      introduction = "Java is one of the world's most reliable programming languages, trusted by banks, cloud platforms, Android apps, and university computer science courses.",
      definition = "Java is a high-level, statically typed, class-based, object-oriented language compiled into platform-independent bytecode for the Java Virtual Machine (JVM).",
      detailedExplanation = "Unlike languages that compile directly to machine instructions for a single CPU, Java compiles source files (.java) into bytecode (.class). Any computer with a JVM can run that bytecode unchanged. Java removes manual pointer arithmetic and frees unused heap memory automatically through Garbage Collection.",
      importantPoints = listOf(
        "Strongly & statically typed: variables must have declared (or inferred var) types at compile time.",
        "Automatic Garbage Collection prevents common memory leaks.",
        "Current Long-Term Support default release: Java 25 LTS (Sept 2025)."
      ),
      syntax = "public class Main {\n    public static void main(String[] args) {\n        System.out.println(\"Hello Java\");\n    }\n}",
      exampleSummary = "Print a greeting and active Java architecture message.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        System.out.println("Welcome to Pbrain Java Mastery!");
        System.out.println("Target Standard: Java 25 LTS");
    }
}""",
      expectedOutput = "Welcome to Pbrain Java Mastery!\nTarget Standard: Java 25 LTS",
      lineByLineExplanation = listOf(
        JavaLineExplanation("public class Main", "Defines a public class whose name matches Main.java."),
        JavaLineExplanation("public static void main(String[] args)", "Standard JVM entry method where execution begins."),
        JavaLineExplanation("System.out.println(...);", "Prints text followed by a newline character.")
      ),
      realWorldApplications = listOf("Enterprise REST backends with Spring Boot", "Android mobile apps", "Apache Kafka & Big Data clusters"),
      commonErrors = listOf("Naming public class differently from filename", "Forgetting the semicolon ; at end of a statement"),
      practiceQuestions = listOf("Write a Java program displaying your name and favorite goal.", "Explain why Java bytecode makes Java portable."),
      mcq = JavaLessonMcq(
        question = "What intermediate format does javac compile a .java file into?",
        options = listOf("Platform-independent .class bytecode", "Windows .exe assembly", "HTML markup", "SQL tables"),
        correctIndex = 0,
        explanation = "javac converts .java source files into .class bytecode executed by the JVM."
      )
    ),
    JavaLesson(
      id = "java_b_02",
      number = 2,
      level = JavaLevel.BEGINNER,
      sectionTag = "Fundamentals",
      topicName = "History of Java",
      introduction = "Java did not start as a web or backend language—it began in 1991 as a solution for smart consumer appliances and interactive televisions.",
      definition = "Java was created in 1991 by James Gosling and the Green Team at Sun Microsystems, first named Oak, renamed Java in 1995, and publicly launched at SunWorld in May 1995.",
      detailedExplanation = "Existing C++ code broke when moved between different embedded CPUs. Gosling built a virtual machine and small portable language named Oak (after a tree outside his office). After trademark conflicts and the rise of the Web, it was renamed Java (after coffee) in 1995. Oracle acquired Sun Microsystems in 2010 and today collaborates with OpenJDK on predictable 6-month releases.",
      importantPoints = listOf(
        "1991: Green Project launched at Sun Microsystems.",
        "Oak -> Java rename happened before the 1995 SunWorld launch.",
        "Oracle & OpenJDK maintain Java 8, 11, 17, 21, and Java 25 LTS plus Java 27 (Sept 2026)."
      ),
      syntax = "// Evolution example: classic Java + modern String text\nSystem.out.println(\"1991 Oak -> 1995 Java -> 2025 Java 25 LTS\");",
      exampleSummary = "Print key historical milestones in Java's timeline.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        System.out.println("1991: Green Project started at Sun Microsystems");
        System.out.println("1995: Renamed from Oak to Java & released publicly");
        System.out.println("2025: Java 25 LTS (Current LTS Baseline)");
        System.out.println("2026: Java 27 Latest Feature Release");
    }
}""",
      expectedOutput = "1991: Green Project started at Sun Microsystems\n1995: Renamed from Oak to Java & released publicly\n2025: Java 25 LTS (Current LTS Baseline)\n2026: Java 27 Latest Feature Release",
      lineByLineExplanation = listOf(
        JavaLineExplanation("System.out.println(...);", "Outputs each milestone on its own line.")
      ),
      realWorldApplications = listOf("Long-lived financial codebases written in 2005 still run cleanly on modern JVMs."),
      commonErrors = listOf("Confusing Java's 1995 web origin with JavaScript (a completely separate Netscape language)."),
      practiceQuestions = listOf("State the original name of Java and why it changed.", "Contrast Java 25 LTS with Java 27 feature release."),
      mcq = JavaLessonMcq(
        question = "Who led the Green Team that created Java in 1991?",
        options = listOf("Dennis Ritchie", "James Gosling", "Bjarne Stroustrup", "Guido van Rossum"),
        correctIndex = 1,
        explanation = "James Gosling led the Green Project at Sun Microsystems and is known as the Father of Java."
      )
    ),
    JavaLesson(
      id = "java_b_03",
      number = 3,
      level = JavaLevel.BEGINNER,
      sectionTag = "Fundamentals",
      topicName = "Features of Java",
      introduction = "Understanding Java's signature design pillars explains why companies trust it for mission-critical infrastructure.",
      definition = "Java is Simple, Object-Oriented, Portable, Platform-Independent, Robust, Secure, Architecture-Neutral, Multithreaded, and High-Performance.",
      detailedExplanation = "Java eliminates pointer tampering, checks array bounds at runtime, enforces exception handling for risky I/O, provides built-in thread primitives (plus Java 21/25 Virtual Threads), and uses a Just-In-Time (JIT) compiler inside HotSpot to compile hot bytecode loops into optimized native CPU instructions.",
      importantPoints = listOf(
        "WORA: Write Once, Run Anywhere via .class bytecode.",
        "Robustness: Strong compile-time types + runtime Garbage Collection.",
        "Concurrency: Native multi-core Thread support built right into java.lang."
      ),
      syntax = "// Built-in Unicode + Overflow-safe math & OOP classes",
      exampleSummary = "Demonstrate built-in UTF-16 char support and type checking.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        String philosophy = "Write Once, Run Anywhere";
        char rupee = '\u20B9';
        int cores = Runtime.getRuntime().availableProcessors();
        System.out.println("WORA: " + philosophy);
        System.out.println("Unicode ready symbol: " + rupee);
        System.out.println("Runtime CPU threads visible: " + (cores >= 1));
    }
}""",
      expectedOutput = "WORA: Write Once, Run Anywhere\nUnicode ready symbol: \u20B9\nRuntime CPU threads visible: true",
      lineByLineExplanation = listOf(
        JavaLineExplanation("char rupee = '\\u20B9';", "Java natively stores 16-bit Unicode characters."),
        JavaLineExplanation("Runtime.getRuntime().availableProcessors()", "Queries the JVM host environment portably.")
      ),
      realWorldApplications = listOf("High-throughput cloud APIs", "Cross-platform desktop tools like IntelliJ IDEA"),
      commonErrors = listOf("Assuming Java is slow like early 1996 interpreters—modern JIT matches C++ in many server workloads."),
      practiceQuestions = listOf("List five features of Java.", "How does JIT contribute to Java's performance?"),
      mcq = JavaLessonMcq(
        question = "Which Java acronym summarizes platform independence across OSes?",
        options = listOf("DRY", "WORA", "SOLID", "CRUD"),
        correctIndex = 1,
        explanation = "WORA stands for 'Write Once, Run Anywhere'."
      )
    ),
    JavaLesson(
      id = "java_b_04",
      number = 4,
      level = JavaLevel.BEGINNER,
      sectionTag = "Fundamentals",
      topicName = "Applications of Java",
      introduction = "From Android phones in your pocket to payment gateways and cloud clusters, Java powers huge portions of modern software.",
      definition = "Java is used across enterprise backend services (Spring Boot), Android mobile development, distributed big-data engines, financial systems, desktop IDEs, and IoT gateways.",
      detailedExplanation = "Banks rely on Java for low-defect transaction processing; Netflix and Amazon run thousands of JVM microservices; Apache Kafka, Elasticsearch, and Hadoop run on Java/JVM; and Android's classic SDK is built on Java APIs.",
      importantPoints = listOf(
        "Enterprise Web & Cloud: Spring Boot, Jakarta EE.",
        "Mobile: Android SDK ecosystem.",
        "Big Data & Search: Apache Kafka, Spark, Hadoop, Elasticsearch."
      ),
      syntax = "// Real domains modeled directly with classes and enums",
      exampleSummary = "Print a summary of Java's primary industry domains.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        String[] domains = {"Enterprise Backends", "Android Apps", "Big Data (Kafka)", "FinTech Core"};
        for (int i = 0; i < domains.length; i++) {
            System.out.println((i + 1) + ". " + domains[i]);
        }
    }
}""",
      expectedOutput = "1. Enterprise Backends\n2. Android Apps\n3. Big Data (Kafka)\n4. FinTech Core",
      lineByLineExplanation = listOf(
        JavaLineExplanation("String[] domains = {...};", "Declares an initialized array of domain names."),
        JavaLineExplanation("for (int i = 0; ...)", "Loops through indices 0..3 printing numbered items.")
      ),
      realWorldApplications = listOf("Payment clearing systems", "Cloud REST microservices", "Android apps"),
      commonErrors = listOf("Using out-of-bounds array index >= domains.length."),
      practiceQuestions = listOf("Name 4 major companies or open-source systems powered by Java.", "Explain why FinTech prefers Java LTS releases."),
      mcq = JavaLessonMcq(
        question = "Which major distributed streaming system runs on the JVM?",
        options = listOf("Apache Kafka", "Linux kernel", "SQLite C engine", "GCC"),
        correctIndex = 0,
        explanation = "Apache Kafka is written primarily in Java/Scala and executes on the JVM."
      )
    ),
    JavaLesson(
      id = "java_b_05",
      number = 5,
      level = JavaLevel.BEGINNER,
      sectionTag = "Environment",
      topicName = "Installing Java JDK",
      introduction = "Before compiling Java locally on your computer, you install a Java Development Kit (JDK) such as Eclipse Temurin Java 25 LTS.",
      definition = "A JDK distribution packages the Java compiler (javac), runtime (java), standard library modules, and developer tools cleanly for Windows, macOS, or Linux.",
      detailedExplanation = "We recommend Java 25 LTS as the default learning target because LTS builds receive long-term updates and introduce streamlined syntax alongside classic compatibility. After installing a JDK from Adoptium (Temurin) or Oracle, verify JAVA_HOME and PATH so 'javac -version' works in any terminal.",
      importantPoints = listOf(
        "Install Java 25 LTS (Eclipse Temurin / Oracle JDK 25) for local machines.",
        "JAVA_HOME points to the JDK root directory; PATH includes JAVA_HOME/bin.",
        "Always check both 'java -version' and 'javac -version'."
      ),
      syntax = "javac Main.java\njava Main",
      exampleSummary = "Inspect active runtime version properties from inside Java code.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        System.out.println("Educational Baseline: Java 25 LTS");
        System.out.println("VM Spec Version: " + System.getProperty("java.specification.version"));
        System.out.println("Vendor: " + System.getProperty("java.vendor"));
    }
}""",
      expectedOutput = "Educational Baseline: Java 25 LTS\nVM Spec Version: 17 (in Judge0 sandbox) / 25 (local LTS)\nVendor: Adoptium / Oracle",
      lineByLineExplanation = listOf(
        JavaLineExplanation("System.getProperty(\"java.specification.version\")", "Reads the active JVM version executing your program.")
      ),
      realWorldApplications = listOf("Configuring CI/CD build pipelines and Docker containers with specific JDK LTS versions."),
      commonErrors = listOf("Installing only a JRE instead of a JDK—javac will be missing."),
      practiceQuestions = listOf("Why do developers configure JAVA_HOME?", "What happens if 'javac' is not found in terminal?"),
      mcq = JavaLessonMcq(
        question = "Which environment variable should point to your installed JDK folder?",
        options = listOf("JDK_PATH", "JAVA_HOME", "JVM_ROOT", "BYTECODE_DIR"),
        correctIndex = 1,
        explanation = "Build tools like Maven and Gradle inspect JAVA_HOME to locate your JDK."
      )
    ),
    JavaLesson(
      id = "java_b_06",
      number = 6,
      level = JavaLevel.BEGINNER,
      sectionTag = "Environment",
      topicName = "Java Development Environment",
      introduction = "A productive Java workflow pairs a solid JDK with single-file execution, jshell experimentation, and an editor or IDE.",
      definition = "The Java Development Environment combines JDK CLI tools (javac, java, jshell, javadoc, jar) with dependency managers (Maven/Gradle) and code editors.",
      detailedExplanation = "Since Java 11, you can run single-file programs with 'java Main.java' without manual javac commands, and Java 25 LTS enhances compact single-file scripts (JEP 512). JShell lets you test snippets interactively like a REPL.",
      importantPoints = listOf(
        "javac compiles .java -> .class; java runs bytecode on the JVM.",
        "jshell starts an interactive Java snippet evaluator.",
        "Pbrain includes a built-in syntax-highlighted Java editor powered by real javac + java."
      ),
      syntax = "javac Main.java && java Main\n// Or direct single-file launch:\njava Main.java",
      exampleSummary = "Simulate reading command-line environment steps cleanly.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        String tool1 = "javac (Compiler)";
        String tool2 = "java (JVM Launcher)";
        String tool3 = "jshell (Interactive REPL)";
        System.out.println("Core JDK Tools: " + tool1 + ", " + tool2 + ", " + tool3);
    }
}""",
      expectedOutput = "Core JDK Tools: javac (Compiler), java (JVM Launcher), jshell (Interactive REPL)",
      lineByLineExplanation = listOf(
        JavaLineExplanation("String tool1 = ...", "Stores readable tool names in String variables."),
        JavaLineExplanation("System.out.println(...);", "Concatenates and displays all tools.")
      ),
      realWorldApplications = listOf("Rapid prototyping with jshell and single-file Java scripts."),
      commonErrors = listOf("Passing '.class' extension when running 'java Main' (run 'java Main', not 'java Main.class')."),
      practiceQuestions = listOf("What is jshell used for?", "State the right command to launch compiled Main.class."),
      mcq = JavaLessonMcq(
        question = "Which interactive command-line tool bundled in the JDK lets you test Java expressions live?",
        options = listOf("javap", "jshell", "javadoc", "jdb"),
        correctIndex = 1,
        explanation = "jshell is the official interactive Read-Eval-Print Loop (REPL) introduced in Java 9."
      )
    ),
    JavaLesson(
      id = "java_b_07",
      number = 7,
      level = JavaLevel.BEGINNER,
      sectionTag = "Environment",
      topicName = "JDK, JRE and JVM",
      introduction = "Knowing the difference between JDK, JRE, and JVM is one of the most frequent viva and placement interview questions.",
      definition = "JVM executes bytecode; JRE = JVM + standard libraries needed to run apps; JDK = JRE + compiler and developer tools needed to build apps.",
      detailedExplanation = "Think of three concentric circles: JVM sits in the center performing bytecode verification, JIT compilation, and Garbage Collection. JRE wraps the JVM with runtime classes (java.lang, java.util). JDK wraps the JRE with javac, jdb, jar, and jshell. Modern Java 11+ ships the JDK as one unified package (and uses jlink for custom tiny runtimes).",
      importantPoints = listOf(
        "JVM: Platform-dependent implementation executing platform-independent bytecode.",
        "JRE: Enough to run compiled programs, cannot compile .java files.",
        "JDK: Full developer kit containing javac + JRE + JVM."
      ),
      syntax = "// JDK contains JRE + Development Tools\n// JRE contains JVM + Runtime Class Libraries",
      exampleSummary = "Print the layered relationship clearly.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        System.out.println("JVM = Executes .class bytecode + GC + JIT");
        System.out.println("JRE = JVM + Standard Runtime Libraries");
        System.out.println("JDK = JRE + javac compiler + javadoc + jshell");
    }
}""",
      expectedOutput = "JVM = Executes .class bytecode + GC + JIT\nJRE = JVM + Standard Runtime Libraries\nJDK = JRE + javac compiler + javadoc + jshell",
      lineByLineExplanation = listOf(
        JavaLineExplanation("System.out.println(...)", "Displays each architectural layer in clear order.")
      ),
      realWorldApplications = listOf("Production Docker images strip developer tools via jlink to shrink container size cleanly."),
      commonErrors = listOf("Saying the JVM is platform-independent—the bytecode is platform-independent, whereas each OS has its own JVM binary."),
      practiceQuestions = listOf("Draw the nested relationship between JDK, JRE, and JVM.", "Can you compile Java code with only JRE?"),
      mcq = JavaLessonMcq(
        question = "Which component contains the javac compiler?",
        options = listOf("Only JVM", "Only JRE", "JDK", "Garbage Collector"),
        correctIndex = 2,
        explanation = "JDK (Java Development Kit) bundles javac and developer tools on top of the JRE/JVM."
      )
    ),
    JavaLesson(
      id = "java_b_08",
      number = 8,
      level = JavaLevel.BEGINNER,
      sectionTag = "Environment",
      topicName = "Java IDEs",
      introduction = "Integrated Development Environments (IDEs) accelerate Java coding with autocomplete, refactoring, Maven/Gradle integration, and visual debuggers.",
      definition = "A Java IDE is a dedicated development workbench integrating code editing, real-time error highlighting, build automation, testing, and step-by-step debugging.",
      detailedExplanation = "IntelliJ IDEA Community Edition is the industry favorite for Java & Spring Boot; Visual Studio Code with the Microsoft Java Extension Pack is lightweight and beginner-friendly; Eclipse IDE powers many classic enterprise shops; Apache NetBeans suits Swing/Maven learners; and Android Studio (based on IntelliJ) leads Android development.",
      importantPoints = listOf(
        "IntelliJ IDEA: Smartest code completion, refactoring, and Spring/Gradle tools.",
        "VS Code: Fast editor with Extension Pack for Java.",
        "Pbrain Java Compiler: Instant sandbox compiler built right into your mobile phone."
      ),
      syntax = "// Tip: Use IDE shortcuts (e.g., typing 'psvm' + Tab expands main())",
      exampleSummary = "Print top Java IDEs and their strengths.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        System.out.println("1. IntelliJ IDEA -> Best refactoring & Spring Boot UX");
        System.out.println("2. VS Code       -> Lightweight multi-language IDE");
        System.out.println("3. Eclipse       -> Classic enterprise workspace");
        System.out.println("4. Pbrain IDE    -> Mobile syntax-highlighted compiler");
    }
}""",
      expectedOutput = "1. IntelliJ IDEA -> Best refactoring & Spring Boot UX\n2. VS Code       -> Lightweight multi-language IDE\n3. Eclipse       -> Classic enterprise workspace\n4. Pbrain IDE    -> Mobile syntax-highlighted compiler",
      lineByLineExplanation = listOf(
        JavaLineExplanation("public static void main(String[] args)", "Standard main template expanded automatically by IDEs.")
      ),
      realWorldApplications = listOf("Enterprise teams use IntelliJ IDEA + Gradle + JUnit 5 daily."),
      commonErrors = listOf("Letting IDE autocomplete import the wrong class (e.g., java.awt.List instead of java.util.List)."),
      practiceQuestions = listOf("Compare IntelliJ IDEA and VS Code for Java.", "Why is using a debugger inside an IDE better than random print debugging?"),
      mcq = JavaLessonMcq(
        question = "Which JetBrains IDE is Android Studio built on?",
        options = listOf("Eclipse", "NetBeans", "IntelliJ Platform", "BlueJ"),
        correctIndex = 2,
        explanation = "Android Studio is built on JetBrains' IntelliJ IDEA platform."
      )
    ),
    JavaLesson(
      id = "java_b_09",
      number = 9,
      level = JavaLevel.BEGINNER,
      sectionTag = "Syntax",
      topicName = "Java Program Structure",
      introduction = "Every standard Java file follows a clean, organized blueprint: optional package declaration, imports, and a class containing methods and fields.",
      definition = "A classic Java compilation unit contains package statement (optional), import statements (optional), and at least one class declaration matching the public class file name.",
      detailedExplanation = "Classic Java requires all executable statements inside methods, and methods inside classes. In Java 25 LTS (JEP 512), beginners can also write compact single-file scripts with 'void main()', while production Java apps organize code cleanly with packages, public classes, and main().",
      importantPoints = listOf(
        "Order: package -> imports -> class declaration.",
        "Every opening curly brace { must match a closing }.",
        "Statements terminate with a semicolon ;"
      ),
      syntax = "package myapp;\nimport java.time.LocalDate;\npublic class Main {\n    public static void main(String[] args) { ... }\n}",
      exampleSummary = "Import LocalDate and display structured class components.",
      workingProgram = """import java.time.Year;

public class Main {
    public static void main(String[] args) {
        int currentYear = Year.now().getValue();
        System.out.println("Structured Java class running! Year check >= 2024: " + (currentYear >= 2024));
    }
}""",
      expectedOutput = "Structured Java class running! Year check >= 2024: true",
      lineByLineExplanation = listOf(
        JavaLineExplanation("import java.time.Year;", "Imports the Year class from the standard java.time package."),
        JavaLineExplanation("public class Main", "Encloses the program logic cleanly."),
        JavaLineExplanation("int currentYear = Year.now().getValue();", "Calls a standard library static method and extracts integer year.")
      ),
      realWorldApplications = listOf("Clean modular codebases using domain packages like com.bank.payments."),
      commonErrors = listOf("Placing import lines before the package declaration.", "Putting executable statements outside any method/initializer."),
      practiceQuestions = listOf("List the 4 main structural parts of a standard Java file.", "Where must import statements appear relative to package?"),
      mcq = JavaLessonMcq(
        question = "In what order must package, import, and class appear in a .java file?",
        options = listOf("import -> package -> class", "class -> import -> package", "package -> import -> class", "Any order works"),
        correctIndex = 2,
        explanation = "If present, package must be first, followed by imports, then class/interface declarations."
      )
    ),
    JavaLesson(
      id = "java_b_10",
      number = 10,
      level = JavaLevel.BEGINNER,
      sectionTag = "Syntax",
      topicName = "First Java Program",
      introduction = "Let's write, examine, and run the timeless Hello World program—comparing classic Java structure with Java 25 LTS compact form.",
      definition = "Your first Java program defines class Main with public static void main(String[] args) and calls System.out.println to print text to standard output.",
      detailedExplanation = "When executed via javac + java (including Pbrain's live compiler), the JVM loads Main.class, locates the main method signature, executes System.out.println, and exits with status 0. In Java 25 LTS (JEP 512), single-file learner scripts can also omit 'public class' and 'String[] args' using 'void main() { IO.println(\"Hello\"); }', though Pbrain defaults to standard 'public class Main' so your code runs universally everywhere.",
      importantPoints = listOf(
        "File name Main.java must match 'public class Main'.",
        "Java is case-sensitive: 'System' starts with uppercase S; 'main' is lowercase.",
        "Java 25 LTS supports compact 'void main()' scripts as well as full OOP classes."
      ),
      syntax = "public class Main {\n    public static void main(String[] args) {\n        System.out.println(\"Hello, World!\");\n    }\n}",
      exampleSummary = "Execute a clean greeting program.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        System.out.println("Hello, Java World!");
        System.out.println("Ready for Java 25 LTS & Modern OOP.");
    }
}""",
      expectedOutput = "Hello, Java World!\nReady for Java 25 LTS & Modern OOP.",
      lineByLineExplanation = listOf(
        JavaLineExplanation("public class Main {", "Starts the Main class block."),
        JavaLineExplanation("public static void main(String[] args) {", "Entry point called automatically by the JVM."),
        JavaLineExplanation("System.out.println(...);", "Sends formatted strings to stdout and adds a newline.")
      ),
      realWorldApplications = listOf("Sanity-checking compiler toolchains and CI build images."),
      commonErrors = listOf("Writing 'system.out.println' with lowercase 's'.", "Using single quotes 'Hello' instead of double quotes \"Hello\" for Strings."),
      practiceQuestions = listOf("Write a First Program printing 3 lines about yourself.", "What does Java 25 JEP 512 simplify for beginners?"),
      mcq = JavaLessonMcq(
        question = "Which quotes must surround a String literal in Java?",
        options = listOf("Single quotes 'text'", "Double quotes \"text\"", "Backticks `text`", "Triple single quotes '''text'''"),
        correctIndex = 1,
        explanation = "Double quotes denote Strings in Java; single quotes denote single char literals."
      )
    ),
    JavaLesson(
      id = "java_b_11",
      number = 11,
      level = JavaLevel.BEGINNER,
      sectionTag = "Syntax",
      topicName = "Java Syntax",
      introduction = "Clean syntax rules make Java predictable across millions of lines of enterprise code.",
      definition = "Java syntax defines case-sensitive identifiers, semicolon-terminated statements, curly-brace code blocks {}, and PascalCase/camelCase conventions.",
      detailedExplanation = "Whitespace (spaces, tabs, blank lines) is mostly ignored outside strings, allowing clean indentation. Naming conventions improve readability: classes use PascalCase (StudentRecord), variables/methods use camelCase (totalMarks), and constants use UPPER_SNAKE_CASE (MAX_SCORE).",
      importantPoints = listOf(
        "Case-sensitive: 'age' and 'Age' are completely different symbols.",
        "Every executable statement ends with ';'.",
        "Code blocks use '{' and '}'."
      ),
      syntax = "int score = 95;\nif (score >= 90) {\n    System.out.println(\"Grade A\");\n}",
      exampleSummary = "Demonstrate clean formatting, blocks, and case sensitivity.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int score = 95;
        int Score = 80;
        if (score > Score) {
            System.out.println("Java is case-sensitive: " + score + " != " + Score);
        }
    }
}""",
      expectedOutput = "Java is case-sensitive: 95 != 80",
      lineByLineExplanation = listOf(
        JavaLineExplanation("int score = 95; int Score = 80;", "Declares two separate variables differing only in capitalization."),
        JavaLineExplanation("if (score > Score) { ... }", "Compares them inside a curly-brace block.")
      ),
      realWorldApplications = listOf("Readable team repositories enforced via Checkstyle/Spotless."),
      commonErrors = listOf("Missing closing brace '}' causing 'reached end of file while parsing'."),
      practiceQuestions = listOf("What naming convention is standard for Java classes vs variables?", "Why are semicolons mandatory?"),
      mcq = JavaLessonMcq(
        question = "Which identifier follows standard Java class naming convention?",
        options = listOf("bankAccount", "bank_account", "BankAccount", "BANKACCOUNT"),
        correctIndex = 2,
        explanation = "Classes and interfaces use PascalCase (UpperCamelCase), e.g., BankAccount."
      )
    ),
    JavaLesson(
      id = "java_b_12",
      number = 12,
      level = JavaLevel.BEGINNER,
      sectionTag = "Syntax",
      topicName = "Main Method",
      introduction = "Every standalone Java application needs an entry point where the JVM starts execution.",
      definition = "public static void main(String[] args) is the standard JVM entry method—public so JVM can access it, static so no object is needed first, void because it returns nothing.",
      detailedExplanation = "Let's unpack every word: 'public' lets the JVM launcher invoke main from outside the class; 'static' lets the JVM call it without calling new Main() first; 'void' returns control directly to the OS process; 'String[] args' receives command-line arguments. In Java 25 LTS (JEP 512), simpler 'void main()' is also valid in compact programs!",
      importantPoints = listOf(
        "Classic signature: public static void main(String[] args).",
        "Args variation String... args (varargs) is equally valid.",
        "Java 25 LTS also allows simplified instance 'void main()' for scripts."
      ),
      syntax = "public static void main(String[] args) {\n    // Execution starts here\n}",
      exampleSummary = "Demonstrate main method running and inspecting args array.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        System.out.println("JVM entered Main.main successfully!");
        System.out.println("Command-line args passed: " + args.length);
    }
}""",
      expectedOutput = "JVM entered Main.main successfully!\nCommand-line args passed: 0",
      lineByLineExplanation = listOf(
        JavaLineExplanation("args.length", "Reads the number of CLI strings passed into main.")
      ),
      realWorldApplications = listOf("CLI utilities parsing '--port=8080' from args."),
      commonErrors = listOf("Forgetting 'static' on classic main—the JVM fails saying main method is not static."),
      practiceQuestions = listOf("Explain each keyword in 'public static void main(String[] args)'.", "Can a Java class contain overloaded methods also named main?"),
      mcq = JavaLessonMcq(
        question = "Why is the classic main method declared 'static'?",
        options = listOf("So it runs faster", "So the JVM can invoke it without instantiating the class first", "So it becomes a constant", "So it hides from subclasses"),
        correctIndex = 1,
        explanation = "Static methods belong to the class itself, allowing the JVM to call Main.main directly on startup."
      )
    ),
    JavaLesson(
      id = "java_b_13",
      number = 13,
      level = JavaLevel.BEGINNER,
      sectionTag = "Syntax",
      topicName = "Comments",
      introduction = "Good code tells the compiler WHAT to do; great comments explain WHY.",
      definition = "Java supports three comment styles ignored by the compiler: single-line //, multi-line /* ... */, and Javadoc documentation comments /** ... */.",
      detailedExplanation = "Use // for short notes, /* ... */ to explain subtle invariants or disable blocks while debugging, and /** ... */ above public classes and methods so the javadoc CLI tool generates clean HTML API documentation.",
      importantPoints = listOf(
        "// comment: ends at the end of the line.",
        "/* block comment */: spans one or many lines (cannot be nested).",
        "/** Javadoc */: supports tags like @param and @return."
      ),
      syntax = "// Single line\n/* Multi-line */\n/** Javadoc comment */",
      exampleSummary = "Show all three Java comment styles working safely without affecting output.",
      workingProgram = """/**
 * Demonstrates all three Java comment forms.
 */
public class Main {
    public static void main(String[] args) {
        // Compute square of 7
        int n = 7;
        /* Formula: n * n
           Comments never run at runtime */
        System.out.println("Square of 7 = " + (n * n));
    }
}""",
      expectedOutput = "Square of 7 = 49",
      lineByLineExplanation = listOf(
        JavaLineExplanation("/** ... */", "Javadoc documentation block."),
        JavaLineExplanation("// Compute square of 7", "Single-line developer note ignored by javac.")
      ),
      realWorldApplications = listOf("Generating official JDK and library API docs automatically via javadoc."),
      commonErrors = listOf("Nesting /* ... /* ... */ ... */ which terminates prematurely at the first */."),
      practiceQuestions = listOf("What is the difference between /* ... */ and /** ... */?", "How do you temporarily comment out 5 lines quickly?"),
      mcq = JavaLessonMcq(
        question = "Which comment style is used by the javadoc tool to produce API documentation?",
        options = listOf("// ...", "/* ... */", "/** ... */", "# ..."),
        correctIndex = 2,
        explanation = "Documentation comments begin with /** and support @param, @return, and @throws tags."
      )
    ),
    JavaLesson(
      id = "java_b_14",
      number = 14,
      level = JavaLevel.BEGINNER,
      sectionTag = "Basics",
      topicName = "Keywords",
      introduction = "Keywords are reserved words whose meaning is fixed by the Java language specification.",
      definition = "Java defines 50+ reserved keywords (such as class, public, int, if, while, return, new, try) plus true/false/null literals and contextual keywords like var, record, sealed, and yield.",
      detailedExplanation = "You cannot name a variable, method, or class using a reserved keyword like 'class' or 'int'. Contextual keywords (such as 'var' added in Java 10 and 'record' in Java 16) act as keywords only in specific grammar positions for backward compatibility.",
      importantPoints = listOf(
        "All keywords are strictly lowercase (e.g., 'boolean', never 'Boolean' as keyword).",
        "const and goto are reserved in Java even though unused.",
        "true, false, null are reserved literals (also disallowed as variable names)."
      ),
      syntax = "final int MAX_USERS = 100; // final, int are keywords",
      exampleSummary = "Use several essential keywords (final, if, else, return) cleanly.",
      workingProgram = """public class Main {
    static int doubleValue(final int x) {
        return x * 2;
    }

    public static void main(String[] args) {
        boolean ready = true;
        if (ready) {
            System.out.println("Result: " + doubleValue(21));
        }
    }
}""",
      expectedOutput = "Result: 42",
      lineByLineExplanation = listOf(
        JavaLineExplanation("static int doubleValue(final int x)", "Uses keywords static, int, and final."),
        JavaLineExplanation("boolean ready = true;", "Uses keyword boolean and literal true.")
      ),
      realWorldApplications = listOf("Parser safety and predictable syntax highlighting across IDEs."),
      commonErrors = listOf("Trying to write 'int class = 5;' which causes a compile error."),
      practiceQuestions = listOf("Name two keywords reserved in Java that are not actively used.", "Why is 'true' not valid as a variable name?"),
      mcq = JavaLessonMcq(
        question = "Which word is a valid Java identifier (NOT a reserved keyword or literal)?",
        options = listOf("goto", "static", "studentCount", "null"),
        correctIndex = 2,
        explanation = "goto, static, and null are reserved; studentCount is a clean camelCase identifier."
      )
    ),
    JavaLesson(
      id = "java_b_15",
      number = 15,
      level = JavaLevel.BEGINNER,
      sectionTag = "Basics",
      topicName = "Identifiers",
      introduction = "Every class, method, variable, and package gets a custom name called an identifier.",
      definition = "A Java identifier is a sequence of Unicode letters, digits, underscore (_), or currency symbol ($) that does not begin with a digit and is not a keyword.",
      detailedExplanation = "Notice Java 9+ forbids single underscore '_' alone as a variable name (reserved for unnamed patterns in Java 22/25!). Prefer meaningful descriptive names like monthlySalary instead of cryptic x1.",
      importantPoints = listOf(
        "Can contain letters, digits (0–9), _, and $.",
        "Must NOT start with a digit (e.g., 2ndRank is invalid).",
        "Never use spaces or hyphens (-) inside names."
      ),
      syntax = "int studentAge = 20;\ndouble _taxRate = 0.05; // valid, avoid leading _ in normal code",
      exampleSummary = "Display valid descriptive identifiers in action.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        String fullName = "Aarav Verma";
        int semester2Credits = 24;
        double bonus$ = 500.50;
        System.out.println(fullName + " | Credits: " + semester2Credits + " | Bonus: " + bonus$);
    }
}""",
      expectedOutput = "Aarav Verma | Credits: 24 | Bonus: 500.5",
      lineByLineExplanation = listOf(
        JavaLineExplanation("int semester2Credits = 24;", "Digits are valid anywhere after the first character."),
        JavaLineExplanation("double bonus$ = 500.50;", "$ is legal in Java identifiers though usually reserved for generated code.")
      ),
      realWorldApplications = listOf("Clean self-documenting software engineering."),
      commonErrors = listOf("Writing 'int 1stPlace = 1;' or 'int my-score = 10;'."),
      practiceQuestions = listOf("Which of these are invalid: _count, 9lives, \$price, for?", "Why did modern Java ban '_' as an identifier name?"),
      mcq = JavaLessonMcq(
        question = "Which of the following is an INVALID Java identifier?",
        options = listOf("totalMarks2", "_temp", "2total", "max\$Value"),
        correctIndex = 2,
        explanation = "Identifiers cannot start with a digit such as '2total'."
      )
    ),
    JavaLesson(
      id = "java_b_16",
      number = 16,
      level = JavaLevel.BEGINNER,
      sectionTag = "Basics",
      topicName = "Variables",
      introduction = "Variables act like labeled containers holding data in memory while your Java program executes.",
      definition = "A variable is a named memory location bound to a specific data type whose stored value can change during execution.",
      detailedExplanation = "Java distinguishes three variable kinds: local variables (declared inside methods—must be initialized before reading!), instance variables (fields inside a class per object), and static/class variables (shared across all objects). Remember: uninitialized local variables cause an immediate compile error—protecting you from C-style garbage values!",
      importantPoints = listOf(
        "Syntax: DataType variableName = value;",
        "Local variables have no default value—always initialize them.",
        "Values can be reassigned to compatible types."
      ),
      syntax = "int count = 10;\ncount = count + 5;",
      exampleSummary = "Declare, initialize, update, and print Java variables.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        String course = "Java 25 LTS";
        int lessonsCompleted = 15;
        lessonsCompleted = lessonsCompleted + 1;
        System.out.println(course + " -> Completed: " + lessonsCompleted);
    }
}""",
      expectedOutput = "Java 25 LTS -> Completed: 16",
      lineByLineExplanation = listOf(
        JavaLineExplanation("int lessonsCompleted = 15;", "Creates an integer variable initialized to 15."),
        JavaLineExplanation("lessonsCompleted = lessonsCompleted + 1;", "Updates it to 16.")
      ),
      realWorldApplications = listOf("Tracking shopping cart totals, user balances, and loop counters."),
      commonErrors = listOf("Reading a local variable before assigning any value to it."),
      practiceQuestions = listOf("Differentiate local, instance, and static variables.", "Swap two integer variables without losing values."),
      mcq = JavaLessonMcq(
        question = "What happens if you try to print an uninitialized local variable inside main()?",
        options = listOf("Prints 0", "Prints null", "Compile-time error", "Runtime crash"),
        correctIndex = 2,
        explanation = "Java requires every local variable to be definitely assigned before it is read."
      )
    )
  )
}
