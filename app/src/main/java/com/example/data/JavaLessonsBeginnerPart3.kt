package com.example.data

import com.example.model.JavaLesson
import com.example.model.JavaLessonMcq
import com.example.model.JavaLevel
import com.example.model.JavaLineExplanation

object JavaLessonsBeginnerPart3 {
  val lessons: List<JavaLesson> = listOf(
    JavaLesson(
      id = "java_b_33",
      number = 33,
      level = JavaLevel.BEGINNER,
      sectionTag = "Operators",
      topicName = "Ternary Operator",
      introduction = "When picking between two simple values based on one condition, a single-line ternary expression keeps code crisp.",
      definition = "The ternary conditional operator 'condition ? exprIfTrue : exprIfFalse' evaluates a boolean condition and returns one of two compatible expressions.",
      detailedExplanation = "Note that the ternary operator is an expression returning a value—unlike an if-else statement. Avoid deeply nesting ternary operators inside one another, as that hurts readability.",
      importantPoints = listOf(
        "Only 3-operand (ternary) operator in Java.",
        "Both result branches must be convertible to a common result type.",
        "Great for initializing variables cleanly based on a condition."
      ),
      syntax = "String status = (marks >= 40) ? \"PASS\" : \"FAIL\";",
      exampleSummary = "Find max of two scores and assign Pass/Fail status cleanly.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int a = 78, b = 91;
        int max = (a > b) ? a : b;
        String grade = (max >= 90) ? "A+" : "B";
        System.out.println("Max = " + max + ", Grade = " + grade);
    }
}""",
      expectedOutput = "Max = 91, Grade = A+",
      lineByLineExplanation = listOf(
        JavaLineExplanation("int max = (a > b) ? a : b;", "Since 78 > 91 is false, selects b (91).")
      ),
      realWorldApplications = listOf("Formatting plural labels, status badges, default fallback values."),
      commonErrors = listOf("Using statements like return inside ternary branches instead of expressions."),
      practiceQuestions = listOf("Rewrite a 4-line if-else min assignment using the ternary operator.", "Check even/odd using ternary."),
      mcq = JavaLessonMcq(
        question = "What does (10 > 20) ? 100 : 200 evaluate to?",
        options = listOf("100", "200", "true", "false"),
        correctIndex = 1,
        explanation = "Because 10 > 20 is false, the branch after ':' (200) is returned."
      )
    ),
    JavaLesson(
      id = "java_b_34",
      number = 34,
      level = JavaLevel.BEGINNER,
      sectionTag = "Operators",
      topicName = "Operator Precedence",
      introduction = "Just like BODMAS/PEMDAS in math, Java follows strict rules when multiple operators appear in one line.",
      definition = "Operator precedence determines which operators bind tightly first, and associativity breaks ties among equal-precedence operators.",
      detailedExplanation = "Highest precedence: postfix (x++), unary (++x, !, casts), multiplicative (*, /, %), additive (+, -), relational (<, ==), logical (&&, ||), ternary (?:), and assignment (=, +=) last. Most binary operators are left-to-right associative, whereas assignments are right-to-left. Always use parentheses () when clarity matters!",
      importantPoints = listOf(
        "* / % run before + -.",
        "&& has higher precedence than ||.",
        "Parentheses () always win—use them freely for readability."
      ),
      syntax = "int result = 2 + 3 * 4;     // 14\nint grouped = (2 + 3) * 4;  // 20",
      exampleSummary = "Compare precedence with and without parentheses.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        System.out.println("2 + 3 * 4 = " + (2 + 3 * 4));
        System.out.println("(2 + 3) * 4 = " + ((2 + 3) * 4));
        System.out.println("true || false && false = " + (true || false && false));
    }
}""",
      expectedOutput = "2 + 3 * 4 = 14\n(2 + 3) * 4 = 20\ntrue || false && false = true",
      lineByLineExplanation = listOf(
        JavaLineExplanation("true || false && false", "Evaluates (false && false) first -> false, then true || false -> true.")
      ),
      realWorldApplications = listOf("Compound tax calculations, boolean search filters."),
      commonErrors = listOf("Assuming || evaluates before && without adding clarifying parentheses."),
      practiceQuestions = listOf("Evaluate 10 + 20 / 5 * 2.", "Which operators are right-to-left associative?"),
      mcq = JavaLessonMcq(
        question = "Which operator executes FIRST in: int r = 10 + 5 * 2 - 4;",
        options = listOf("10 + 5", "5 * 2", "2 - 4", "Assignment ="),
        correctIndex = 1,
        explanation = "Multiplication (*) has higher precedence than addition (+) or subtraction (-)."
      )
    ),
    JavaLesson(
      id = "java_b_35",
      number = 35,
      level = JavaLevel.BEGINNER,
      sectionTag = "I/O",
      topicName = "User Input Using Scanner",
      introduction = "Interactive programs read names, numbers, and choices dynamically from standard input instead of hardcoding everything.",
      definition = "java.util.Scanner parses primitive values and Strings from System.in (keyboard or stdin) using methods like nextInt(), nextDouble(), next(), and nextLine().",
      detailedExplanation = "Watch out for the famous Scanner pitfall: calling nextInt() leaves the trailing newline '\\n' in the buffer! If you immediately call nextLine() afterward, it reads an empty string—consume the newline with an extra sc.nextLine() first. Always close Scanner when finished.",
      importantPoints = listOf(
        "Import java.util.Scanner;",
        "next() reads one word; nextLine() reads the entire line up to Enter.",
        "Always consume leftover newline after nextInt()/nextDouble() before calling nextLine()."
      ),
      syntax = "Scanner sc = new Scanner(System.in);\nString name = sc.nextLine();",
      exampleSummary = "Prompt the user's name and print a personalized Pbrain welcome message.",
      workingProgram = """import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        System.out.print("Enter your name: ");
        String name = sc.nextLine();
        System.out.println("Welcome to Pbrain " + name);
        sc.close();
    }
}""",
      expectedOutput = "Enter your name: Welcome to Pbrain Manya",
      sampleStdin = "Manya",
      lineByLineExplanation = listOf(
        JavaLineExplanation("import java.util.Scanner;", "Brings Scanner class into scope."),
        JavaLineExplanation("Scanner sc = new Scanner(System.in);", "Wraps standard input stream System.in."),
        JavaLineExplanation("String name = sc.nextLine();", "Reads one full line of input from stdin."),
        JavaLineExplanation("sc.close();", "Releases scanner wrapper cleanly.")
      ),
      realWorldApplications = listOf("CLI interactive apps, competitive coding input parsing, file line scanning."),
      commonErrors = listOf("Calling nextLine() right after nextInt() without consuming '\\n'."),
      practiceQuestions = listOf("Read an integer age and full name safely from Scanner.", "What is the difference between next() and nextLine()?"),
      mcq = JavaLessonMcq(
        question = "Which Scanner method reads an entire line including spaces?",
        options = listOf("next()", "nextString()", "nextLine()", "readChar()"),
        correctIndex = 2,
        explanation = "sc.nextLine() reads everything up to the line break, preserving spaces between words."
      )
    ),
    JavaLesson(
      id = "java_b_36",
      number = 36,
      level = JavaLevel.BEGINNER,
      sectionTag = "I/O",
      topicName = "Output Using System.out.println()",
      introduction = "Clean console formatting transforms raw program values into readable reports and receipts.",
      definition = "System.out exposes print() (stays on same line), println() (prints + newline), and printf() (format specifiers like %d, %.2f, %s).",
      detailedExplanation = "System is a final class in java.lang; out is its static PrintStream field; println() is an overloaded method accepting Strings, primitives, and objects cleanly. In Java 25 LTS (JEP 512), beginners can also use concise IO.println(\"Hello\").",
      importantPoints = listOf(
        "println() moves cursor to next line; print() keeps it on the same line.",
        "printf(\"%.2f\", val) rounds displayed decimals neatly.",
        "Escape characters: \\n newline, \\t tab, \\\" quote."
      ),
      syntax = "System.out.printf(\"Name: %s | Score: %.1f%n\", \"Asha\", 94.56);",
      exampleSummary = "Format a mini student card using print, println, and printf.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        System.out.print("Pbrain ");
        System.out.println("Report Card");
        System.out.printf("Score: %.2f%% | Grade: %c%n", 95.678, 'A');
    }
}""",
      expectedOutput = "Pbrain Report Card\nScore: 95.68% | Grade: A",
      lineByLineExplanation = listOf(
        JavaLineExplanation("System.out.print(\"Pbrain \");", "Prints without adding newline."),
        JavaLineExplanation("System.out.printf(\"Score: %.2f%%...\", ...)", "Formats floating-point number to 2 decimals; %% prints a literal %.")
      ),
      realWorldApplications = listOf("Invoices, terminal tables, structured server startup logs."),
      commonErrors = listOf("Passing wrong specifier type to printf (e.g., %d for a double) throws IllegalFormatConversionException."),
      practiceQuestions = listOf("Format price 49.5 as 49.50 using printf.", "Differentiate print() and println()."),
      mcq = JavaLessonMcq(
        question = "Which System.out method supports C-style format placeholders like %.2f?",
        options = listOf("println()", "print()", "printf()", "write()"),
        correctIndex = 2,
        explanation = "System.out.printf() supports format strings such as %d, %s, and %.2f."
      )
    ),
    JavaLesson(
      id = "java_b_37",
      number = 37,
      level = JavaLevel.BEGINNER,
      sectionTag = "Control Flow",
      topicName = "Conditional Statements Overview",
      introduction = "Real software adapts dynamically based on user roles, inputs, balances, and thresholds.",
      definition = "Conditional statements (if, if-else, nested if, else-if ladder, switch) control which code block runs depending on boolean or discrete values.",
      detailedExplanation = "Java requires every condition inside if(...) to evaluate strictly to boolean true or false. Choosing the right branching structure—binary if-else vs multi-branch else-if vs discrete switch—keeps logic bug-free and maintainable.",
      importantPoints = listOf(
        "if condition must be boolean.",
        "Use switch when matching one variable against many constant cases or patterns.",
        "Always handle default/fallback branches to avoid silent gaps."
      ),
      syntax = "if (condition) { /* true branch */ } else { /* fallback */ }",
      exampleSummary = "Demonstrate threshold checking cleanly.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int battery = 18;
        if (battery <= 20) {
            System.out.println("Battery low (" + battery + "%): enable Saver Mode");
        }
        System.out.println("Monitor check finished.");
    }
}""",
      expectedOutput = "Battery low (18%): enable Saver Mode\nMonitor check finished.",
      lineByLineExplanation = listOf(
        JavaLineExplanation("if (battery <= 20)", "Checks boolean threshold before running alert block.")
      ),
      realWorldApplications = listOf("Traffic lights, pricing tiers, authentication gates."),
      commonErrors = listOf("Putting a semicolon right after if(cond); which creates an empty statement!"),
      practiceQuestions = listOf("When is switch preferable to else-if?", "Why does if(1) not compile in Java?"),
      mcq = JavaLessonMcq(
        question = "What type must the expression inside if(...) evaluate to in Java?",
        options = listOf("Any non-zero int", "boolean only", "String or boolean", "Object"),
        correctIndex = 1,
        explanation = "Java strictly requires boolean expressions in if and while conditions."
      )
    ),
    JavaLesson(
      id = "java_b_38",
      number = 38,
      level = JavaLevel.BEGINNER,
      sectionTag = "Control Flow",
      topicName = "If Statement",
      introduction = "The simplest decision executes an optional extra action only when a condition holds true.",
      definition = "A standalone 'if' statement runs its block only if the tested boolean expression is true; otherwise execution skips past it.",
      detailedExplanation = "Even for a single-line body, wrapping the body inside curly braces { } is a Java best practice—it prevents subtle bugs if you add a second line later (like Apple's infamous 'goto fail' style bug).",
      importantPoints = listOf(
        "Runs zero or one time.",
        "Always use curly braces { } for clarity and safety.",
        "Supports independent sequential ifs when multiple alerts can trigger."
      ),
      syntax = "if (temp > 38.0) {\n    System.out.println(\"Fever alert\");\n}",
      exampleSummary = "Check free shipping threshold using independent if blocks.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        double cartTotal = 650.0;
        if (cartTotal >= 500.0) {
            System.out.println("Unlocked FREE Delivery!");
        }
        System.out.println("Checkout total: " + cartTotal);
    }
}""",
      expectedOutput = "Unlocked FREE Delivery!\nCheckout total: 650.0",
      lineByLineExplanation = listOf(
        JavaLineExplanation("if (cartTotal >= 500.0)", "Evaluates to true, so bonus line prints.")
      ),
      realWorldApplications = listOf("Coupon eligibility, speed warnings, threshold notifications."),
      commonErrors = listOf("Omitting braces around multi-line bodies under an if statement."),
      practiceQuestions = listOf("Write an if statement checking if a number is positive.", "What prints if cartTotal = 300?"),
      mcq = JavaLessonMcq(
        question = "What prints when x = 5: if (x > 10) System.out.print(\"A\"); System.out.print(\"B\");",
        options = listOf("AB", "A", "B", "Nothing"),
        correctIndex = 2,
        explanation = "Without braces only 'A' belongs to the if; 'B' always runs afterward."
      )
    ),
    JavaLesson(
      id = "java_b_39",
      number = 39,
      level = JavaLevel.BEGINNER,
      sectionTag = "Control Flow",
      topicName = "If-Else Statement",
      introduction = "When a condition has two mutually exclusive outcomes, if-else guarantees exactly one path runs.",
      definition = "An 'if-else' statement executes the first block when the condition is true, or the 'else' block when false.",
      detailedExplanation = "Use if-else for classic binary choices: even vs odd, pass vs fail, authenticated vs guest, leap year vs normal year.",
      importantPoints = listOf(
        "Exactly one of the two branches always executes.",
        "The else clause never takes a condition of its own.",
        "Keeps state handling deterministic."
      ),
      syntax = "if (n % 2 == 0) {\n    System.out.println(\"Even\");\n} else {\n    System.out.println(\"Odd\");\n}",
      exampleSummary = "Read an integer from stdin and report Even or Odd.",
      workingProgram = """import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int num = sc.nextInt();
        if (num % 2 == 0) {
            System.out.println(num + " is Even");
        } else {
            System.out.println(num + " is Odd");
        }
        sc.close();
    }
}""",
      expectedOutput = "24 is Even",
      sampleStdin = "24",
      lineByLineExplanation = listOf(
        JavaLineExplanation("if (num % 2 == 0)", "Tests whether division by 2 leaves zero remainder."),
        JavaLineExplanation("else", "Runs whenever the remainder is non-zero.")
      ),
      realWorldApplications = listOf("Login validation, eligibility screening, parity checks."),
      commonErrors = listOf("Adding a condition directly after else like 'else (x < 0)' without 'if'."),
      practiceQuestions = listOf("Check voting eligibility (age >= 18) with if-else.", "Determine leap year vs regular year."),
      mcq = JavaLessonMcq(
        question = "In an if-else statement, how many branches execute for any single evaluation?",
        options = listOf("Zero", "Exactly one", "Both branches", "Depends on semicolon"),
        correctIndex = 1,
        explanation = "Exactly one branch runs: either 'if' (true) or 'else' (false)."
      )
    ),
    JavaLesson(
      id = "java_b_40",
      number = 40,
      level = JavaLevel.BEGINNER,
      sectionTag = "Control Flow",
      topicName = "Nested If Statement",
      introduction = "Some decisions require verifying prerequisite conditions before testing deeper rules.",
      definition = "A nested 'if' places an inner if/if-else block inside an outer if or else block to refine hierarchical checks.",
      detailedExplanation = "For example, check 'if (age >= 18)' first, then nested 'if (hasVoterId)' inside. Keep nesting shallow (<= 3 levels) by combining conditions with && or using early returns in methods.",
      importantPoints = listOf(
        "Inner check runs only if outer condition succeeded.",
        "Each else binds to its nearest unmatched if—use { } braces explicitly!",
        "Avoid deep arrow-head nesting when && works cleanly."
      ),
      syntax = "if (loggedIn) {\n    if (isAdmin) { ... }\n}",
      exampleSummary = "Verify account login and balance before approving withdrawal.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        boolean pinOk = true;
        int balance = 5000, withdraw = 2000;
        if (pinOk) {
            if (withdraw <= balance) {
                balance -= withdraw;
                System.out.println("Dispensed! Remaining: " + balance);
            } else {
                System.out.println("Insufficient funds");
            }
        } else {
            System.out.println("Invalid PIN");
        }
    }
}""",
      expectedOutput = "Dispensed! Remaining: 3000",
      lineByLineExplanation = listOf(
        JavaLineExplanation("if (pinOk) { if (withdraw <= balance) ... }", "Checks balance only after PIN succeeds.")
      ),
      realWorldApplications = listOf("ATM transaction gates, multi-factor authorization, triangle classification."),
      commonErrors = listOf("Dangling else binding to the wrong if because curly braces were omitted."),
      practiceQuestions = listOf("Find the largest of 3 integers using nested if.", "Explain the dangling-else problem."),
      mcq = JavaLessonMcq(
        question = "Without braces, which 'if' does an 'else' pair with?",
        options = listOf("The outermost if", "The nearest preceding unmatched if", "Both ifs", "Compile error"),
        correctIndex = 1,
        explanation = "Java pairs an unmatched else with the closest preceding unmatched if."
      )
    ),
    JavaLesson(
      id = "java_b_41",
      number = 41,
      level = JavaLevel.BEGINNER,
      sectionTag = "Control Flow",
      topicName = "Else-If Ladder",
      introduction = "Grading scales, income tax slabs, and HTTP response ranges classify a single input across ordered ranges.",
      definition = "An 'else-if' ladder chains mutually exclusive conditions top-to-bottom, stopping at the very first condition that evaluates true.",
      detailedExplanation = "Order matters! When testing marks from highest to lowest (>= 90, >= 75, >= 60, >= 40), the first matching rung wins and skips the remaining rungs.",
      importantPoints = listOf(
        "Evaluated strictly top-down.",
        "First true condition wins; remaining branches are skipped.",
        "Final else catches anything outside earlier bands."
      ),
      syntax = "if (m >= 90) ... else if (m >= 75) ... else ...",
      exampleSummary = "Assign letter grade from percentage score.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int marks = 84;
        String grade;
        if (marks >= 90) {
            grade = "A+";
        } else if (marks >= 80) {
            grade = "A";
        } else if (marks >= 60) {
            grade = "B";
        } else if (marks >= 40) {
            grade = "C";
        } else {
            grade = "F";
        }
        System.out.println("Marks " + marks + " -> Grade " + grade);
    }
}""",
      expectedOutput = "Marks 84 -> Grade A",
      lineByLineExplanation = listOf(
        JavaLineExplanation("else if (marks >= 80)", "Matches 84 and skips >= 60, >= 40, and else.")
      ),
      realWorldApplications = listOf("Electricity billing slabs, BMI categories, credit-score tiers."),
      commonErrors = listOf("Ordering >= 40 before >= 90 causes 95 to match >= 40 first!"),
      practiceQuestions = listOf("Write an else-if ladder for age group (Child/Teen/Adult/Senior).", "Why is top-down ordering critical?"),
      mcq = JavaLessonMcq(
        question = "In an else-if ladder, what happens after the second else-if matches true?",
        options = listOf("Remaining conditions are still checked", "Remaining branches are skipped", "Final else still runs", "Runtime error"),
        correctIndex = 1,
        explanation = "Once any rung in an else-if ladder executes, control exits the entire ladder."
      )
    ),
    JavaLesson(
      id = "java_b_42",
      number = 42,
      level = JavaLevel.BEGINNER,
      sectionTag = "Control Flow",
      topicName = "Switch Statement",
      introduction = "Cleanly dispatch menus, weekdays, HTTP verbs, or calculator operators without endless else-if repetition.",
      definition = "Java supports both classic 'switch (expr) { case ...: break; }' statements and modern arrow-style switch expressions ('case 1 -> ...') finalized in Java 14+ and enhanced with pattern matching in Java 21/25.",
      detailedExplanation = "Classic switch works on byte, short, char, int, String, and enum—forgetting 'break' causes fall-through! Modern arrow switch ('case 1, 7 -> \"Weekend\";') eliminates accidental fall-through and can even return a value directly (using 'yield' in multi-line blocks).",
      importantPoints = listOf(
        "Classic switch needs 'break' to stop fall-through.",
        "Modern switch arrow '->' never falls through and supports comma-separated labels.",
        "Always include 'default' branch for unexpected values."
      ),
      syntax = "String type = switch (day) {\n    case 6, 7 -> \"Weekend\";\n    default -> \"Weekday\";\n};",
      exampleSummary = "Demonstrate a modern Java switch expression returning day category.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int day = 6;
        String kind = switch (day) {
            case 1, 2, 3, 4, 5 -> "Weekday";
            case 6, 7 -> "Weekend";
            default -> "Invalid day";
        };
        System.out.println("Day " + day + " is a " + kind);
    }
}""",
      expectedOutput = "Day 6 is a Weekend",
      lineByLineExplanation = listOf(
        JavaLineExplanation("case 6, 7 -> \"Weekend\";", "Matches 6 or 7 with zero risk of fall-through and returns String.")
      ),
      realWorldApplications = listOf("Menu routers, state machines, command dispatchers."),
      commonErrors = listOf("Forgetting 'break;' in classic colon-style switch cases."),
      practiceQuestions = listOf("Build a +, -, *, / calculator using switch.", "Compare classic colon switch vs modern -> switch expression."),
      mcq = JavaLessonMcq(
        question = "Which modern Java switch syntax prevents accidental fall-through without writing 'break'?",
        options = listOf("case 1:", "case 1 ->", "case 1 =>", "match 1:"),
        correctIndex = 1,
        explanation = "Arrow labels (case X ->) execute only the right-hand arm with no fall-through."
      )
    ),
    JavaLesson(
      id = "java_b_43",
      number = 43,
      level = JavaLevel.BEGINNER,
      sectionTag = "Loops",
      topicName = "For Loop",
      introduction = "When you know in advance how many iterations you need, the for loop puts initialization, test, and update in one neat header.",
      definition = "A 'for (init; condition; update)' loop repeats a block as long as the condition stays true, executing update after every iteration.",
      detailedExplanation = "Flow: 1) run init once, 2) evaluate condition, 3) run loop body if true, 4) run update, 5) jump back to step 2. Loop counters declared in 'for (int i = 0; ...)' remain cleanly scoped to the loop.",
      importantPoints = listOf(
        "Ideal for fixed count iterations (1..N, array indices).",
        "Scope of loop counter i exists only inside the loop.",
        "Can increment, decrement (i--), or step by 2 (i += 2)."
      ),
      syntax = "for (int i = 1; i <= 5; i++) {\n    System.out.println(i);\n}",
      exampleSummary = "Print multiplication table of 5 from 1 to 5.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int n = 5;
        for (int i = 1; i <= 5; i++) {
            System.out.println(n + " x " + i + " = " + (n * i));
        }
    }
}""",
      expectedOutput = "5 x 1 = 5\n5 x 2 = 10\n5 x 3 = 15\n5 x 4 = 20\n5 x 5 = 25",
      lineByLineExplanation = listOf(
        JavaLineExplanation("for (int i = 1; i <= 5; i++)", "Initializes i=1 and stops once i becomes 6.")
      ),
      realWorldApplications = listOf("Generating multiplication tables, summing arrays, computing factorials."),
      commonErrors = listOf("Off-by-one bug using i <= arr.length instead of i < arr.length."),
      practiceQuestions = listOf("Compute sum of first 100 natural numbers using a for loop.", "Print numbers 10 down to 1."),
      mcq = JavaLessonMcq(
        question = "How many times does: for (int i = 0; i < 5; i++) execute?",
        options = listOf("4 times", "5 times", "6 times", "Infinite"),
        correctIndex = 1,
        explanation = "It executes for i = 0, 1, 2, 3, and 4—a total of 5 iterations."
      )
    ),
    JavaLesson(
      id = "java_b_44",
      number = 44,
      level = JavaLevel.BEGINNER,
      sectionTag = "Loops",
      topicName = "While Loop",
      introduction = "Use a while loop when repetition depends on a runtime condition rather than a fixed count.",
      definition = "A 'while (condition)' loop checks the boolean expression BEFORE every iteration and repeats until the condition turns false.",
      detailedExplanation = "Because the condition is tested upfront, if it is initially false, the loop body runs ZERO times (entry-controlled loop). Essential for digit manipulation (while (n > 0)), waiting for sentinel values, and binary search.",
      importantPoints = listOf(
        "Entry-controlled: checks condition before entering body.",
        "Always ensure something inside updates variables toward termination—or it loops forever!",
        "Great for reading unknown-length streams or extracting digits."
      ),
      syntax = "while (n > 0) {\n    sum += n % 10;\n    n /= 10;\n}",
      exampleSummary = "Compute the sum of digits of 4729 using a while loop.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int n = 4729, sum = 0;
        while (n > 0) {
            sum += n % 10;
            n /= 10;
        }
        System.out.println("Sum of digits = " + sum);
    }
}""",
      expectedOutput = "Sum of digits = 22",
      lineByLineExplanation = listOf(
        JavaLineExplanation("sum += n % 10;", "Adds the rightmost digit."),
        JavaLineExplanation("n /= 10;", "Removes the processed rightmost digit.")
      ),
      realWorldApplications = listOf("Binary search, GCD via Euclid's algorithm, token parsing."),
      commonErrors = listOf("Forgetting the update step inside while, causing Time Limit Exceeded infinite loops."),
      practiceQuestions = listOf("Reverse an integer using a while loop.", "When would while loop run 0 times?"),
      mcq = JavaLessonMcq(
        question = "How many times will the body execute if condition is false initially in a while loop?",
        options = listOf("1 time", "0 times", "2 times", "Depends on compiler"),
        correctIndex = 1,
        explanation = "while is entry-controlled: if the condition starts false, the body never runs."
      )
    ),
    JavaLesson(
      id = "java_b_45",
      number = 45,
      level = JavaLevel.BEGINNER,
      sectionTag = "Loops",
      topicName = "Do-While Loop",
      introduction = "Console menus and input retry prompts need to run at least once before checking whether to repeat.",
      definition = "A 'do { ... } while (condition);' loop runs its body FIRST and tests the condition at the END (exit-controlled loop).",
      detailedExplanation = "Even if the condition evaluates false on the very first check, the body executes once. Don't forget the mandatory semicolon ';' right after while(condition);",
      importantPoints = listOf(
        "Exit-controlled: guaranteed minimum 1 execution.",
        "Ends with semicolon ';' after while(condition);",
        "Natural fit for interactive ATM/menu loops."
      ),
      syntax = "do {\n    // runs at least once\n} while (choice != 0);",
      exampleSummary = "Show do-while running once even when condition starts false.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int attempt = 1;
        do {
            System.out.println("Executing Menu Pass #" + attempt);
            attempt++;
        } while (attempt <= 0);
        System.out.println("Finished with attempt=" + attempt);
    }
}""",
      expectedOutput = "Executing Menu Pass #1\nFinished with attempt=2",
      lineByLineExplanation = listOf(
        JavaLineExplanation("while (attempt <= 0);", "False on check, yet body already ran once cleanly.")
      ),
      realWorldApplications = listOf("CLI retry prompts, ATM transaction menus."),
      commonErrors = listOf("Omitting the trailing semicolon after while(...) in do-while."),
      practiceQuestions = listOf("Contrast while vs do-while.", "Write a menu simulation running until choice is 0."),
      mcq = JavaLessonMcq(
        question = "What is the minimum number of times a do-while loop body executes?",
        options = listOf("0", "1", "2", "Infinite"),
        correctIndex = 1,
        explanation = "Because condition is checked at the bottom, do-while always runs at least once."
      )
    ),
    JavaLesson(
      id = "java_b_46",
      number = 46,
      level = JavaLevel.BEGINNER,
      sectionTag = "Loops",
      topicName = "Enhanced For-Each Loop",
      introduction = "Iterating arrays and collections is cleaner and safer when you don't manually manage index counters.",
      definition = "The enhanced for-each loop 'for (Type item : collectionOrArray)' traverses every element sequentially without index variables.",
      detailedExplanation = "Use for-each whenever you just want to read every element cleanly—eliminating off-by-one IndexOutOfBounds errors. Use a classic indexed for loop instead when you need the element index or want to replace elements in an array directly.",
      importantPoints = listOf(
        "Zero risk of off-by-one index mistakes.",
        "Works on all arrays and any Iterable (ArrayList, HashSet, Queue).",
        "Cannot directly modify array elements in place via the loop variable."
      ),
      syntax = "for (String lang : languages) {\n    System.out.println(lang);\n}",
      exampleSummary = "Sum all integer scores cleanly with an enhanced for-each loop.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int[] scores = {85, 90, 78, 92};
        int sum = 0;
        for (int s : scores) {
            sum += s;
        }
        System.out.println("Total score = " + sum);
    }
}""",
      expectedOutput = "Total score = 345",
      lineByLineExplanation = listOf(
        JavaLineExplanation("for (int s : scores)", "Binds s to each array value from index 0 to last.")
      ),
      realWorldApplications = listOf("Printing receipts, summing cart items, scanning collections."),
      commonErrors = listOf("Expecting 's = 0' inside 'for (int s : scores)' to overwrite elements inside scores[]."),
      practiceQuestions = listOf("When should you prefer classic indexed for over for-each?", "Traverse a String[] array with for-each."),
      mcq = JavaLessonMcq(
        question = "Why might you choose a standard indexed for loop over an enhanced for-each loop?",
        options = listOf("For-each works only on int", "When you need the index or want to assign back into the array", "For-each cannot read Lists", "For-each is slower on arrays"),
        correctIndex = 1,
        explanation = "Enhanced for-each hides the element index and gives a read copy for primitives."
      )
    ),
    JavaLesson(
      id = "java_b_47",
      number = 47,
      level = JavaLevel.BEGINNER,
      sectionTag = "Loops",
      topicName = "Break Statement",
      introduction = "Once linear search finds the target item, continuing to scan a million more items wastes time.",
      definition = "The 'break' keyword immediately terminates the innermost enclosing loop (for, while, do-while) or classic switch block.",
      detailedExplanation = "In nested loops, 'break' exits only the inner loop unless you attach a label (e.g., 'outer: for (...) { ... break outer; }'), which cleanly exits multi-dimensional searches without boolean flags.",
      importantPoints = listOf(
        "Stops loop execution immediately on trigger.",
        "Saves CPU cycles once search result is found.",
        "Supports labeled 'break outer;' for multi-loop exits."
      ),
      syntax = "if (arr[i] == target) {\n    found = true;\n    break;\n}",
      exampleSummary = "Stop searching once target 40 is located.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int[] nums = {10, 25, 40, 55, 70};
        for (int i = 0; i < nums.length; i++) {
            if (nums[i] == 40) {
                System.out.println("Found 40 at index " + i);
                break;
            }
        }
    }
}""",
      expectedOutput = "Found 40 at index 2",
      lineByLineExplanation = listOf(
        JavaLineExplanation("break;", "Exits the for loop immediately after index 2 without checking 55 or 70.")
      ),
      realWorldApplications = listOf("Early-exit search, primality testing, sentinel loop stops."),
      commonErrors = listOf("Assuming plain 'break' exits two nested loops at once."),
      practiceQuestions = listOf("Write a prime checker exiting early via break.", "What does labeled break do?"),
      mcq = JavaLessonMcq(
        question = "In a nested loop without labels, what does 'break;' exit?",
        options = listOf("Both loops and the method", "Only the innermost enclosing loop", "Only the outer loop", "Skips to next iteration"),
        correctIndex = 1,
        explanation = "Unlabeled break terminates only the nearest enclosing loop or switch."
      )
    ),
    JavaLesson(
      id = "java_b_48",
      number = 48,
      level = JavaLevel.BEGINNER,
      sectionTag = "Loops",
      topicName = "Continue Statement",
      introduction = "Sometimes you don't want to exit a loop completely—you just want to skip the current item and move on.",
      definition = "The 'continue' statement skips the remaining statements in the current loop iteration and jumps straight to the next iteration check.",
      detailedExplanation = "In a for loop, 'continue' jumps straight to the update expression (i++) then re-checks condition. Watch out in a while loop: if your counter update sits BELOW 'continue', you'll create an infinite loop! Always update counters before continue in while loops.",
      importantPoints = listOf(
        "Skips only the current turn, NOT the entire loop.",
        "Great for filtering invalid inputs or skipping multiples.",
        "In while loops, update loop variables BEFORE executing continue."
      ),
      syntax = "if (i % 2 == 0) continue; // print only odds",
      exampleSummary = "Print odd numbers from 1 to 9 using continue to skip evens.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        for (int i = 1; i <= 9; i++) {
            if (i % 2 == 0) {
                continue;
            }
            System.out.print(i + " ");
        }
        System.out.println();
    }
}""",
      expectedOutput = "1 3 5 7 9",
      lineByLineExplanation = listOf(
        JavaLineExplanation("if (i % 2 == 0) continue;", "Skips System.out.print for 2, 4, 6, 8.")
      ),
      realWorldApplications = listOf("Skipping blank lines in CSV files, ignoring negative entries in totals."),
      commonErrors = listOf("Writing 'i++' after 'continue' inside a while loop causes infinite freeze on that iteration."),
      practiceQuestions = listOf("Print 1..20 skipping multiples of 3 using continue.", "Contrast break vs continue."),
      mcq = JavaLessonMcq(
        question = "Inside a for loop, where does control jump immediately after 'continue;' executes?",
        options = listOf("Out of the loop", "To loop initialization", "To the loop update step (e.g. i++)", "To main() return"),
        correctIndex = 2,
        explanation = "In a for loop, continue executes the update clause next and then tests the loop condition."
      )
    )
  )
}
