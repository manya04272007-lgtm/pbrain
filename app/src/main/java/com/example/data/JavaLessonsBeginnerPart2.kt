package com.example.data

import com.example.model.JavaLesson
import com.example.model.JavaLessonMcq
import com.example.model.JavaLevel
import com.example.model.JavaLineExplanation

object JavaLessonsBeginnerPart2 {
  val lessons: List<JavaLesson> = listOf(
    JavaLesson(
      id = "java_b_17",
      number = 17,
      level = JavaLevel.BEGINNER,
      sectionTag = "Basics",
      topicName = "Constants",
      introduction = "Some values—like Pi, tax slabs, or maximum login attempts—should never change accidentally while code runs.",
      definition = "In Java, constants are declared using the 'final' keyword (often combined with 'static final' at class level), preventing any reassignment once assigned.",
      detailedExplanation = "By Java convention, constants use UPPER_SNAKE_CASE. Trying to reassign a final variable produces an immediate compile error. Together with 'static', one shared constant copy exists for the whole class.",
      importantPoints = listOf(
        "Use 'final' for local constants and 'public static final' for class constants.",
        "Naming convention: UPPER_SNAKE_CASE (e.g., MAX_RETRIES).",
        "Compile-time protection eliminates accidental overwrites."
      ),
      syntax = "static final double PI = 3.14159;\nfinal int MAX_DAYS = 7;",
      exampleSummary = "Calculate circle area using a static final constant.",
      workingProgram = """public class Main {
    static final double PI = 3.14159;

    public static void main(String[] args) {
        final double radius = 5.0;
        double area = PI * radius * radius;
        System.out.println("Area of circle: " + area);
    }
}""",
      expectedOutput = "Area of circle: 78.53975",
      lineByLineExplanation = listOf(
        JavaLineExplanation("static final double PI = 3.14159;", "Defines a shared immutable constant PI."),
        JavaLineExplanation("final double radius = 5.0;", "Fixes radius inside main so it cannot change later.")
      ),
      realWorldApplications = listOf("HTTP status codes, physics constants, API version keys."),
      commonErrors = listOf("Attempting to modify a final variable with PI = 3.14; later."),
      practiceQuestions = listOf("Why combine static with final for constants?", "Write a constant representing speed of light."),
      mcq = JavaLessonMcq(
        question = "Which keyword locks a Java variable so its value cannot be reassigned?",
        options = listOf("const", "static", "final", "immutable"),
        correctIndex = 2,
        explanation = "Java uses 'final' (not 'const') to declare unchangeable variables."
      )
    ),
    JavaLesson(
      id = "java_b_18",
      number = 18,
      level = JavaLevel.BEGINNER,
      sectionTag = "Data Types",
      topicName = "Primitive Data Types",
      introduction = "Primitive types are the ultra-fast raw building blocks of data stored directly by value in Java.",
      definition = "Java has exactly 8 primitive types: byte, short, int, long (integers), float, double (floating-point), char (Unicode character), and boolean (true/false).",
      detailedExplanation = "Unlike objects, primitives store actual binary values directly on the stack (or inside objects) with fixed cross-platform bit widths—meaning an int is ALWAYS 32 bits on every computer globally.",
      importantPoints = listOf(
        "4 integer types: byte (1B), short (2B), int (4B), long (8B).",
        "2 decimal types: float (4B), double (8B).",
        "2 others: char (2B UTF-16), boolean (true or false)."
      ),
      syntax = "int age = 21; double gpa = 9.1; char grade = 'A'; boolean active = true;",
      exampleSummary = "Print all 8 primitive types in one clean program.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        byte b = 120;
        short s = 30000;
        int i = 2_000_000;
        long l = 9_000_000_000L;
        float f = 3.14f;
        double d = 99.995;
        char c = 'J';
        boolean ok = true;
        System.out.println(b + ", " + s + ", " + i + ", " + l);
        System.out.println(f + ", " + d + ", " + c + ", " + ok);
    }
}""",
      expectedOutput = "120, 30000, 2000000, 9000000000\n3.14, 99.995, J, true",
      lineByLineExplanation = listOf(
        JavaLineExplanation("long l = 9_000_000_000L;", "Underscores improve readability and L marks long literals."),
        JavaLineExplanation("float f = 3.14f;", "f suffix creates a 32-bit float instead of double.")
      ),
      realWorldApplications = listOf("High-speed numerical loops, graphics buffers, financial counters."),
      commonErrors = listOf("Omitting L on huge integers or f on float literals."),
      practiceQuestions = listOf("List all 8 primitive types with their byte sizes.", "Why aren't Strings listed among the 8 primitive types?"),
      mcq = JavaLessonMcq(
        question = "How many primitive data types exist in Java?",
        options = listOf("4", "6", "8", "10"),
        correctIndex = 2,
        explanation = "Java has 8 primitives: byte, short, int, long, float, double, char, boolean."
      )
    ),
    JavaLesson(
      id = "java_b_19",
      number = 19,
      level = JavaLevel.BEGINNER,
      sectionTag = "Data Types",
      topicName = "Non-Primitive Data Types",
      introduction = "Beyond raw numbers and booleans, Java models real-world entities using reference (non-primitive) types.",
      definition = "Non-primitive (reference) types include String, Arrays, Classes, Interfaces, Records, and Enums—which store memory references pointing to objects on the Heap and expose methods.",
      detailedExplanation = "Primitives always hold a value; reference variables can hold null (pointing to no object yet) and allow invoking methods like text.length(). Comparing two reference objects with == checks memory addresses, whereas .equals() compares contents.",
      importantPoints = listOf(
        "Non-primitive names generally start with an uppercase letter (String, Scanner, ArrayList).",
        "Default reference field value is null; objects live on the Heap.",
        "Includes String, Arrays, user-defined Classes, Interfaces, and Collections."
      ),
      syntax = "String city = \"Bengaluru\";\nint[] scores = {90, 85, 95};",
      exampleSummary = "Inspect a String and an integer array, showing built-in properties/methods.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        String name = "Pbrain";
        int[] marks = {88, 92, 95};
        System.out.println("Upper: " + name.toUpperCase() + ", Length: " + name.length());
        System.out.println("Array length: " + marks.length + ", First mark: " + marks[0]);
    }
}""",
      expectedOutput = "Upper: PBRAIN, Length: 6\nArray length: 3, First mark: 88",
      lineByLineExplanation = listOf(
        JavaLineExplanation("name.toUpperCase()", "Calls a method on the String object reference."),
        JavaLineExplanation("marks.length", "Reads the length property on an array object.")
      ),
      realWorldApplications = listOf("Modeling users, orders, JSON payloads, and collections."),
      commonErrors = listOf("Calling a method on a null reference triggers NullPointerException."),
      practiceQuestions = listOf("Compare primitive vs non-primitive types in 3 points.", "What happens when you call s.length() if String s = null?"),
      mcq = JavaLessonMcq(
        question = "Which of the following is a non-primitive (reference) type in Java?",
        options = listOf("int", "double", "String", "boolean"),
        correctIndex = 2,
        explanation = "String is a class in java.lang and therefore a non-primitive reference type."
      )
    ),
    JavaLesson(
      id = "java_b_20",
      number = 20,
      level = JavaLevel.BEGINNER,
      sectionTag = "Data Types",
      topicName = "Integer Data Types",
      introduction = "Choosing the right integer width saves memory in huge datasets while preventing arithmetic overflow.",
      definition = "Java provides four signed integer primitives: byte (8-bit: -128..127), short (16-bit), int (32-bit: ~±2.14B), and long (64-bit: ~±9.22 quintillion).",
      detailedExplanation = "int is the standard default for loops, counts, and array indices. Use long with an 'L' suffix for timestamps (System.currentTimeMillis()), large populations, or file sizes. Use byte for raw network/file byte streams.",
      importantPoints = listOf(
        "byte: -128 to 127.",
        "int: 32 bits, default choice for integer arithmetic.",
        "long: 64 bits, requires 'L' suffix for literals exceeding int range."
      ),
      syntax = "int population = 1_400_000_000;\nlong stars = 100_000_000_000L;",
      exampleSummary = "Display ranges and arithmetic using byte, short, int, and long.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        byte small = 100;
        short year = 2025;
        int views = 5_400_000;
        long bytes = 8_589_934_592L;
        System.out.println("byte=" + small + " short=" + year);
        System.out.println("int=" + views + " long=" + bytes);
    }
}""",
      expectedOutput = "byte=100 short=2025\nint=5400000 long=8589934592",
      lineByLineExplanation = listOf(
        JavaLineExplanation("long bytes = 8_589_934_592L;", "L suffix prevents compiler integer-too-large error.")
      ),
      realWorldApplications = listOf("Epoch timestamps, database IDs (long), array indexing (int)."),
      commonErrors = listOf("Multiplying two large ints silently overflows before assignment to long—cast one operand to long first!"),
      practiceQuestions = listOf("What is the max value of an int?", "Why do we write 10000000000L with an L?"),
      mcq = JavaLessonMcq(
        question = "Which primitive holds 64-bit signed whole numbers in Java?",
        options = listOf("byte", "short", "int", "long"),
        correctIndex = 3,
        explanation = "long is 64-bit signed, supporting numbers up to ~9.22 x 10^18."
      )
    ),
    JavaLesson(
      id = "java_b_21",
      number = 21,
      level = JavaLevel.BEGINNER,
      sectionTag = "Data Types",
      topicName = "Float and Double",
      introduction = "Calculations involving percentages, physics, GPS coordinates, and measurements require fractional decimal numbers.",
      definition = "float (32-bit, ~6-7 decimal digits) and double (64-bit, ~15 decimal digits) represent IEEE-754 floating-point numbers; double is Java's default.",
      detailedExplanation = "Decimal literals like 9.81 default to double in Java, so floats need an 'f' suffix (e.g., 9.81f). Note: floating point uses binary approximations, so for exact currency/banking math always use BigDecimal instead of float/double.",
      importantPoints = listOf(
        "double offers twice the precision (~15 digits) and is standard in Math APIs.",
        "float literals must end with 'f' or 'F'.",
        "Use BigDecimal for exact monetary currency precision."
      ),
      syntax = "float piApprox = 3.14f;\ndouble gravity = 9.80665;",
      exampleSummary = "Compare float and double outputs and scientific notation.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        float temp = 36.6f;
        double avogadro = 6.022e23;
        double gpa = 9.45;
        System.out.println("Temp: " + temp + " | GPA: " + gpa);
        System.out.println("Scientific: " + avogadro);
    }
}""",
      expectedOutput = "Temp: 36.6 | GPA: 9.45\nScientific: 6.022E23",
      lineByLineExplanation = listOf(
        JavaLineExplanation("float temp = 36.6f;", "Marks a 32-bit float literal."),
        JavaLineExplanation("double avogadro = 6.022e23;", "Scientific notation e23 means x 10^23.")
      ),
      realWorldApplications = listOf("Machine learning weights, 3D geometry, engineering formulas."),
      commonErrors = listOf("Comparing double results with == instead of checking Math.abs(a - b) < 1e-9."),
      practiceQuestions = listOf("Why does 'float f = 2.5;' fail to compile?", "When should BigDecimal replace double?"),
      mcq = JavaLessonMcq(
        question = "What is the default type of decimal literal 12.34 in Java?",
        options = listOf("float", "double", "decimal", "long"),
        correctIndex = 1,
        explanation = "Floating-point literals without a suffix default to 64-bit double in Java."
      )
    ),
    JavaLesson(
      id = "java_b_22",
      number = 22,
      level = JavaLevel.BEGINNER,
      sectionTag = "Data Types",
      topicName = "Character Data Type",
      introduction = "Java was built from day one for international software, using Unicode for characters rather than ASCII alone.",
      definition = "char is an unsigned 16-bit primitive storing a single UTF-16 character enclosed in single quotes (range 0 to 65,535).",
      detailedExplanation = "You can assign a literal character like 'A', a Unicode escape '\\u03A9', or an integer ASCII/Unicode code point like 65 (which maps to 'A'). Single quotes are strictly for one char—multiple characters require String double quotes.",
      importantPoints = listOf(
        "Size: 16 bits (2 bytes) unsigned.",
        "Supports international alphabets, math symbols, and ASCII digits.",
        "Can participate in numeric arithmetic because characters have numeric codes."
      ),
      syntax = "char letter = 'A';\nchar fromCode = 66; // 'B'",
      exampleSummary = "Print characters from literals, numeric codes, and Unicode.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        char grade = 'A';
        char next = (char) (grade + 1);
        char omega = '\u03A9';
        System.out.println("Grade: " + grade + ", Next: " + next + ", Symbol: " + omega);
    }
}""",
      expectedOutput = "Grade: A, Next: B, Symbol: \u03A9",
      lineByLineExplanation = listOf(
        JavaLineExplanation("char next = (char) (grade + 1);", "Adds 1 to 'A' (65 -> 66) and casts back to char 'B'.")
      ),
      realWorldApplications = listOf("Lexers, string tokenizers, character validation (Character.isDigit)."),
      commonErrors = listOf("Writing char c = \"A\"; with double quotes—Strings cannot be stored in char."),
      practiceQuestions = listOf("What is the bit width of char in Java vs C?", "How do you check if a char is uppercase?"),
      mcq = JavaLessonMcq(
        question = "How many bytes does a Java char occupy?",
        options = listOf("1 byte (ASCII only)", "2 bytes (UTF-16)", "4 bytes", "8 bytes"),
        correctIndex = 1,
        explanation = "Unlike C (1 byte), Java char is 2 bytes (16-bit unsigned UTF-16)."
      )
    ),
    JavaLesson(
      id = "java_b_23",
      number = 23,
      level = JavaLevel.BEGINNER,
      sectionTag = "Data Types",
      topicName = "Boolean Data Type",
      introduction = "Every if-condition, authentication check, and loop relies on true/false logic.",
      definition = "boolean is a primitive type that holds strictly one of two logical values: true or false.",
      detailedExplanation = "Unlike C/C++, Java does NOT treat 1 as true or 0 as false—'if (1)' fails at compile time! That prevents classic assignment bugs like accidentally typing 'if (x = 5)' instead of 'if (x == 5)'.",
      importantPoints = listOf(
        "Only valid literals are true and false (lowercase).",
        "Cannot be cast to or from int.",
        "Returned by relational (>, <, ==) and logical (&&, ||, !) expressions."
      ),
      syntax = "boolean isPassed = marks >= 40;",
      exampleSummary = "Evaluate logical conditions stored inside boolean flags.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int age = 20;
        boolean isAdult = age >= 18;
        boolean hasTicket = true;
        System.out.println("Adult: " + isAdult + ", Allowed: " + (isAdult && hasTicket));
    }
}""",
      expectedOutput = "Adult: true, Allowed: true",
      lineByLineExplanation = listOf(
        JavaLineExplanation("boolean isAdult = age >= 18;", "Stores the true/false comparison result cleanly.")
      ),
      realWorldApplications = listOf("Feature flags, form validation, login permission checks."),
      commonErrors = listOf("Writing 'while (1)' like C/Python instead of 'while (true)'."),
      practiceQuestions = listOf("Why won't Java allow assigning 1 to a boolean?", "Convert a score check into a descriptive boolean variable."),
      mcq = JavaLessonMcq(
        question = "What happens if you write: boolean flag = 1; in Java?",
        options = listOf("flag becomes true", "Compile-time type mismatch error", "flag becomes false", "Prints a warning only"),
        correctIndex = 1,
        explanation = "Java strictly separates integer 1 from boolean true."
      )
    ),
    JavaLesson(
      id = "java_b_24",
      number = 24,
      level = JavaLevel.BEGINNER,
      sectionTag = "Data Types",
      topicName = "Type Conversion",
      introduction = "Converting smaller types like int into wider types like double happens seamlessly when no data can be lost.",
      definition = "Implicit Type Conversion (Widening Casting) automatically converts a smaller primitive type into a larger compatible type: byte -> short -> int -> long -> float -> double.",
      detailedExplanation = "Because a 64-bit double easily holds every possible 32-bit int value without truncation, Java performs widening automatically. Similarly char can widen automatically to int to reveal its numeric Unicode code.",
      importantPoints = listOf(
        "Automatic and safe—done implicitly by javac.",
        "Direction: smaller range -> larger range.",
        "Remember: int / int still performs integer division BEFORE widening on assignment!"
      ),
      syntax = "int a = 25;\ndouble b = a; // Implicit widening to 25.0",
      exampleSummary = "Show widening from byte -> int -> double and char -> int.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int count = 42;
        double decimal = count;
        int letterCode = 'J';
        System.out.println("Widened double: " + decimal);
        System.out.println("Unicode of 'J': " + letterCode);
    }
}""",
      expectedOutput = "Widened double: 42.0\nUnicode of 'J': 74",
      lineByLineExplanation = listOf(
        JavaLineExplanation("double decimal = count;", "Automatically widens int 42 to double 42.0."),
        JavaLineExplanation("int letterCode = 'J';", "Widens char 'J' to its Unicode integer 74.")
      ),
      realWorldApplications = listOf("Passing integer metrics into floating-point math APIs."),
      commonErrors = listOf("Writing 'double r = 5 / 2;' expecting 2.5—5/2 divides as ints giving 2, then widens to 2.0!"),
      practiceQuestions = listOf("Trace widening order from byte up to double.", "Why is 5 / 2 = 2.0?"),
      mcq = JavaLessonMcq(
        question = "What is stored in 'x' by: double x = 7 / 2;",
        options = listOf("3.5", "3.0", "4.0", "Compile error"),
        correctIndex = 1,
        explanation = "Integer division 7 / 2 evaluates to 3 first, then widens to 3.0."
      )
    ),
    JavaLesson(
      id = "java_b_25",
      number = 25,
      level = JavaLevel.BEGINNER,
      sectionTag = "Data Types",
      topicName = "Type Casting",
      introduction = "When moving from a larger precision type down to a smaller one, Java asks you to explicitly confirm the conversion.",
      definition = "Explicit Type Casting (Narrowing) converts a larger primitive type to a smaller one using (targetType) syntax, potentially dropping fractional parts or high bits.",
      detailedExplanation = "Casting double 9.99 to (int) truncates (does NOT round) the decimal fraction, producing 9. Narrowing ints that exceed byte range wraps around modulo 256. Explicit casting makes lossy conversions intentional and visible.",
      importantPoints = listOf(
        "Syntax: (targetType) expression.",
        "Truncates fractional part toward zero when casting double -> int.",
        "Essential for fixing integer division: (double) a / b."
      ),
      syntax = "double price = 19.99;\nint wholeRupees = (int) price; // 19",
      exampleSummary = "Demonstrate narrowing double -> int and accurate percentage division.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        double raw = 98.76;
        int truncated = (int) raw;
        int correct = 7, total = 8;
        double percent = ((double) correct / total) * 100.0;
        System.out.println("Truncated: " + truncated + " | Percent: " + percent + "%");
    }
}""",
      expectedOutput = "Truncated: 98 | Percent: 87.5%",
      lineByLineExplanation = listOf(
        JavaLineExplanation("int truncated = (int) raw;", "Explicitly drops .76 leaving 98."),
        JavaLineExplanation("(double) correct / total", "Forces floating-point division yielding 0.875.")
      ),
      realWorldApplications = listOf("Percentage calculation, screen pixel rounding, audio quantization."),
      commonErrors = listOf("Expecting (int) 9.9 to round to 10—it truncates to 9! Use Math.round() for rounding."),
      practiceQuestions = listOf("Contrast widening vs narrowing casting.", "How do you properly compute 5 / 2 as 2.5?"),
      mcq = JavaLessonMcq(
        question = "What is the result of (int) 7.98 in Java?",
        options = listOf("8", "7", "7.98", "Runtime exception"),
        correctIndex = 1,
        explanation = "Explicit casting from double to int truncates the decimal fraction, yielding 7."
      )
    ),
    JavaLesson(
      id = "java_b_26",
      number = 26,
      level = JavaLevel.BEGINNER,
      sectionTag = "Operators",
      topicName = "Operators Overview",
      introduction = "Operators let you compute values, compare conditions, shift bits, and update program state concisely.",
      definition = "Java operators are special symbols divided into Arithmetic, Relational, Logical, Assignment, Unary, Bitwise, and Ternary groups.",
      detailedExplanation = "Operators act on 1 operand (unary: ++x, !flag), 2 operands (binary: a + b, x == y), or 3 operands (ternary: cond ? a : b). Knowing operator categories prepares you to write clean formulas and conditions.",
      importantPoints = listOf(
        "Unary (1 operand), Binary (2 operands), Ternary (3 operands).",
        "+ acts as arithmetic addition on numbers AND concatenation on Strings.",
        "instanceof tests object types safely."
      ),
      syntax = "int sum = a + b;\nboolean check = (sum > 10) && active;",
      exampleSummary = "Combine arithmetic, relational, and logical operators in one expression.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int a = 12, b = 5;
        boolean ready = true;
        System.out.println("Sum=" + (a + b) + ", Greater=" + (a > b) + ", Ready=" + (!false && ready));
    }
}""",
      expectedOutput = "Sum=17, Greater=true, Ready=true",
      lineByLineExplanation = listOf(
        JavaLineExplanation("(a + b)", "Parentheses ensure addition happens before String concatenation.")
      ),
      realWorldApplications = listOf("Pricing calculators, physics formulas, validation rules."),
      commonErrors = listOf("Writing \"Sum=\" + a + b without parentheses prints \"Sum=125\" instead of \"Sum=17\"!"),
      practiceQuestions = listOf("Why does \"Val: \" + 3 + 4 print \"Val: 34\"?", "Name the single ternary operator in Java."),
      mcq = JavaLessonMcq(
        question = "What does System.out.println(\"Total: \" + 4 + 5); output?",
        options = listOf("Total: 9", "Total: 45", "9Total:", "Compile error"),
        correctIndex = 1,
        explanation = "Evaluation is left-to-right: \"Total: \" + 4 becomes \"Total: 4\", then + 5 becomes \"Total: 45\"."
      )
    ),
    JavaLesson(
      id = "java_b_27",
      number = 27,
      level = JavaLevel.BEGINNER,
      sectionTag = "Operators",
      topicName = "Arithmetic Operators",
      introduction = "Add, subtract, multiply, divide, and find remainders effortlessly with Java's five binary arithmetic operators.",
      definition = "Java arithmetic operators are + (addition), - (subtraction), * (multiplication), / (division), and % (modulo/remainder).",
      detailedExplanation = "Modulo (%) returns the division remainder and works on both integers and floating-point numbers (though used primarily on ints for even/odd checks, wrap-around indices, and digit extraction). Dividing an int by 0 throws ArithmeticException at runtime.",
      importantPoints = listOf(
        "+, -, *, /, %.",
        "int / int drops fractional remainder.",
        "Division by integer 0 throws ArithmeticException: / by zero."
      ),
      syntax = "int rem = 17 % 5; // 2",
      exampleSummary = "Compute all 5 arithmetic operations on 17 and 5.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int a = 17, b = 5;
        System.out.println("a + b = " + (a + b));
        System.out.println("a - b = " + (a - b));
        System.out.println("a * b = " + (a * b));
        System.out.println("a / b = " + (a / b));
        System.out.println("a % b = " + (a % b));
    }
}""",
      expectedOutput = "a + b = 22\na - b = 12\na * b = 85\na / b = 3\na % b = 2",
      lineByLineExplanation = listOf(
        JavaLineExplanation("a / b", "Integer division: 17 / 5 = 3."),
        JavaLineExplanation("a % b", "Remainder after division: 17 = 5*3 + 2, so 2.")
      ),
      realWorldApplications = listOf("Even/odd tests (n % 2 == 0), circular queues, extracting digits (n % 10)."),
      commonErrors = listOf("Using ^ for exponentiation—in Java ^ is bitwise XOR! Use Math.pow(a, b) for exponents."),
      practiceQuestions = listOf("How do you extract the last digit of integer 482?", "What happens on 10 / 0 vs 10.0 / 0?"),
      mcq = JavaLessonMcq(
        question = "Which expression computes 2 raised to the power 5 in Java?",
        options = listOf("2 ^ 5", "2 ** 5", "Math.pow(2, 5)", "pow(2, 5)"),
        correctIndex = 2,
        explanation = "Java uses Math.pow(base, exponent); ^ performs bitwise XOR."
      )
    ),
    JavaLesson(
      id = "java_b_28",
      number = 28,
      level = JavaLevel.BEGINNER,
      sectionTag = "Operators",
      topicName = "Relational Operators",
      introduction = "Decisions require comparing values—greater, smaller, equal, or different.",
      definition = "Relational operators (==, !=, >, <, >=, <=) compare two operands and always produce a boolean result (true or false).",
      detailedExplanation = "Always distinguish = (assignment) from == (equality check). For primitives, == compares numeric/char/boolean values directly. For Strings and Objects, NEVER rely on == for text equality—always use .equals()!",
      importantPoints = listOf(
        "6 relational operators: ==, !=, >, <, >=, <=.",
        "Always return boolean.",
        "Use a.equals(b) instead of == when comparing String contents."
      ),
      syntax = "if (marks >= 40 && marks != 100) { ... }",
      exampleSummary = "Evaluate relational checks cleanly.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int x = 15, y = 20;
        System.out.println("x == y: " + (x == y));
        System.out.println("x != y: " + (x != y));
        System.out.println("x < y : " + (x < y));
        System.out.println("x >= 15: " + (x >= 15));
    }
}""",
      expectedOutput = "x == y: false\nx != y: true\nx < y : true\nx >= 15: true",
      lineByLineExplanation = listOf(
        JavaLineExplanation("x != y", "Checks inequality—returns true since 15 != 20.")
      ),
      realWorldApplications = listOf("Sorting comparators, eligibility checks, search filters."),
      commonErrors = listOf("Comparing two String objects using s1 == s2 instead of s1.equals(s2)."),
      practiceQuestions = listOf("Why should Strings be compared with .equals()?", "What type does (5 < 3) evaluate to?"),
      mcq = JavaLessonMcq(
        question = "Which operator checks whether two primitive integers are NOT equal?",
        options = listOf("<>", "!=", "~=", "not="),
        correctIndex = 1,
        explanation = "!= is Java's inequality comparison operator."
      )
    ),
    JavaLesson(
      id = "java_b_29",
      number = 29,
      level = JavaLevel.BEGINNER,
      sectionTag = "Operators",
      topicName = "Logical Operators",
      introduction = "Combine multiple conditions cleanly using AND, OR, and NOT logic.",
      definition = "Logical operators && (AND), || (OR), and ! (NOT) combine boolean expressions and support short-circuit evaluation.",
      detailedExplanation = "Short-circuiting means in (A && B), if A is false, B is NEVER evaluated! In (A || B), if A is true, B is skipped. This makes null checks super clean: 'if (name != null && name.length() > 3)' never crashes even when name is null.",
      importantPoints = listOf(
        "&& returns true only if BOTH sides are true.",
        "|| returns true if AT LEAST ONE side is true.",
        "! flips true to false and false to true."
      ),
      syntax = "if (name != null && !name.isEmpty()) { ... }",
      exampleSummary = "Demonstrate short-circuit safety and boolean logic.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int age = 22;
        boolean hasId = true;
        String nickname = null;
        System.out.println("Can vote: " + (age >= 18 && hasId));
        System.out.println("Discount: " + (age < 12 || age >= 60));
        System.out.println("Safe null check: " + (nickname != null && nickname.length() > 0));
    }
}""",
      expectedOutput = "Can vote: true\nDiscount: false\nSafe null check: false",
      lineByLineExplanation = listOf(
        JavaLineExplanation("nickname != null && nickname.length() > 0", "Short-circuits at false so length() is safely skipped.")
      ),
      realWorldApplications = listOf("Access control guards, null-safe input checks, form filters."),
      commonErrors = listOf("Writing single & or | for conditions—single & does NOT short-circuit."),
      practiceQuestions = listOf("Explain short-circuit evaluation with a null-safety example.", "Evaluate !(true && false)."),
      mcq = JavaLessonMcq(
        question = "Why is 'if (str != null && str.equals(\"Java\"))' safe when str is null?",
        options = listOf("Java auto-creates an empty String", "&& short-circuits and skips str.equals when str != null is false", "equals handles null on the left", "The compiler removes the check"),
        correctIndex = 1,
        explanation = "Because && is short-circuiting, when the left operand is false, the right side is never executed."
      )
    ),
    JavaLesson(
      id = "java_b_30",
      number = 30,
      level = JavaLevel.BEGINNER,
      sectionTag = "Operators",
      topicName = "Assignment Operators",
      introduction = "Compound assignment operators keep accumulators and counters short and readable.",
      definition = "Simple (=) and compound (+=, -=, *=, /=, %=) assignment operators store or update values inside variables.",
      detailedExplanation = "A neat hidden benefit of compound assignment like 'b += 5' when b is a byte or short: Java automatically inserts an implicit cast, whereas 'b = b + 5' triggers a narrowing compile error!",
      importantPoints = listOf(
        "score += 10 means score = score + 10.",
        "Works right-to-left: int x = y = 5 sets both to 5.",
        "Compound operators automatically cast back to the left operand's type."
      ),
      syntax = "int balance = 1000;\nbalance += 500; // 1500\nbalance -= 200; // 1300",
      exampleSummary = "Track wallet balance with compound assignments.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int wallet = 1000;
        wallet += 500;
        wallet -= 200;
        wallet *= 2;
        wallet %= 1000;
        System.out.println("Final wallet value: " + wallet);
    }
}""",
      expectedOutput = "Final wallet value: 600",
      lineByLineExplanation = listOf(
        JavaLineExplanation("wallet *= 2;", "Doubles 1300 to 2600."),
        JavaLineExplanation("wallet %= 1000;", "Computes 2600 % 1000 = 600.")
      ),
      realWorldApplications = listOf("Running totals, score multipliers, cart updates."),
      commonErrors = listOf("Typing =+ instead of += (which simply assigns unary positive +value!)."),
      practiceQuestions = listOf("Why does 'short s = 5; s += 3;' compile cleanly while 's = s + 3;' does not?", "Trace x *= 2 + 3 when x = 4."),
      mcq = JavaLessonMcq(
        question = "If x = 10, what is x after executing: x -= 3 * 2;",
        options = listOf("14", "4", "17", "-4"),
        correctIndex = 1,
        explanation = "Right-hand side evaluates first (3 * 2 = 6), so x = 10 - 6 = 4."
      )
    ),
    JavaLesson(
      id = "java_b_31",
      number = 31,
      level = JavaLevel.BEGINNER,
      sectionTag = "Operators",
      topicName = "Unary Operators",
      introduction = "Incrementing by 1 or toggling flags happens constantly in loops and counters.",
      definition = "Unary operators act on a single operand: unary +, -, ++ (increment), -- (decrement), ! (logical NOT), and ~ (bitwise complement).",
      detailedExplanation = "Prefix (++x) increments BEFORE using the value in an expression; Postfix (x++) uses the current value FIRST, then increments afterward. Keep expressions clear—avoid writing multiple increments on the same variable inside one line.",
      importantPoints = listOf(
        "++x increments first, returns new value.",
        "x++ returns old value, then increments.",
        "! flips boolean truth value."
      ),
      syntax = "int a = 5;\nint pre = ++a;  // a=6, pre=6\nint post = a++; // post=6, a=7",
      exampleSummary = "Compare pre-increment vs post-increment side by side.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int a = 5;
        System.out.println("Post a++ prints: " + (a++));
        System.out.println("After a++ -> a = " + a);
        System.out.println("Pre ++a prints: " + (++a));
        System.out.println("!false = " + (!false));
    }
}""",
      expectedOutput = "Post a++ prints: 5\nAfter a++ -> a = 6\nPre ++a prints: 7\n!false = true",
      lineByLineExplanation = listOf(
        JavaLineExplanation("(a++)", "Prints old value 5, then changes a to 6."),
        JavaLineExplanation("(++a)", "Increments 6 to 7 first, then prints 7.")
      ),
      realWorldApplications = listOf("For-loop step updates, array stack pointers."),
      commonErrors = listOf("Confusing x = x++ (which leaves x unchanged!)."),
      practiceQuestions = listOf("Trace int p = 3; int q = p++ + ++p;", "Explain unary ! vs bitwise ~."),
      mcq = JavaLessonMcq(
        question = "Given int a = 4; int b = a++; what are a and b?",
        options = listOf("a=5, b=5", "a=5, b=4", "a=4, b=4", "a=4, b=5"),
        correctIndex = 1,
        explanation = "Post-increment assigns the original value 4 to b, then increments a to 5."
      )
    ),
    JavaLesson(
      id = "java_b_32",
      number = 32,
      level = JavaLevel.BEGINNER,
      sectionTag = "Operators",
      topicName = "Bitwise Operators",
      introduction = "Bitwise operators inspect and manipulate individual 0 and 1 bits inside integers—widely tested in DSA interviews.",
      definition = "Java supports & (AND), | (OR), ^ (XOR), ~ (NOT), << (left shift), >> (signed right shift), and >>> (unsigned zero-fill right shift).",
      detailedExplanation = "Left shift (x << 1) multiplies by 2; signed right shift (x >> 1) divides by 2 keeping sign bit; unsigned right shift (>>>) inserts 0 on the left—unique to Java! XOR tricks (x ^ x = 0) solve single-unique-number coding challenges in O(1) space.",
      importantPoints = listOf(
        "n & 1 checks odd/even; x ^ x == 0.",
        "<< shifts left (multiply by 2^k).",
        ">>> unsigned right shift fills leading bits with 0."
      ),
      syntax = "int parity = n & 1;\nint doubled = n << 1;",
      exampleSummary = "Demonstrate AND, OR, XOR, left shift, and odd/even bit check.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int a = 6; // 0110
        int b = 3; // 0011
        System.out.println("6 & 3 = " + (a & b));
        System.out.println("6 | 3 = " + (a | b));
        System.out.println("6 ^ 3 = " + (a ^ b));
        System.out.println("6 << 1 = " + (a << 1));
    }
}""",
      expectedOutput = "6 & 3 = 2\n6 | 3 = 7\n6 ^ 3 = 5\n6 << 1 = 12",
      lineByLineExplanation = listOf(
        JavaLineExplanation("a & b", "0110 & 0011 = 0010 (2)."),
        JavaLineExplanation("a << 1", "Shifts bits left once: 6 * 2 = 12.")
      ),
      realWorldApplications = listOf("Permission bitmasks, hashing, compression, competitive DSA."),
      commonErrors = listOf("Confusing >> (arithmetic shift) with >>> (logical unsigned shift)."),
      practiceQuestions = listOf("How do you test if the k-th bit of n is set?", "Find the single non-duplicate element in {2,3,2,4,4} using XOR."),
      mcq = JavaLessonMcq(
        question = "Which operator is Java's unsigned (zero-fill) right shift?",
        options = listOf(">>", "<<", ">>>", "<<<"),
        correctIndex = 2,
        explanation = ">>> always shifts zeros into the leftmost bits regardless of sign."
      )
    )
  )
}
