package com.example.data

import com.example.model.CLesson
import com.example.model.CLessonMcq
import com.example.model.CLevel
import com.example.model.CLineExplanation

object CLessonsBeginnerPart2 {

  val lessons: List<CLesson> = listOf(
    CLesson(
      id = "c_b_27", number = 27, level = CLevel.BEGINNER, sectionTag = "Data Types",
      topicName = "Type Conversion",
      introduction = "Expressions often mix different numeric types, such as adding an int and a double.",
      definition = "Implicit type conversion (type promotion) happens automatically when C converts a smaller type to a wider type during evaluation.",
      detailedExplanation = "Following C's usual arithmetic conversions: bool/char/short promote to int, and when int mixes with float or double, the int widens to float/double so precision is preserved. Assigning a double to an int automatically narrows by dropping decimals.",
      importantPoints = listOf(
        "Widening: char -> int -> long -> float -> double (automatic, safe).",
        "Narrowing: double -> int drops fractional part silently.",
        "Integer-only operations (5 / 2) stay integer even if assigned to double later!"
      ),
      syntax = "int a = 4; double b = 2.5;\ndouble c = a + b; // a promotes to 4.0",
      exampleSummary = "Show widening promotion vs narrowing truncation.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int a = 5;\n    double b = 2.5;\n    double res = a + b;\n    int truncated = 9.87;\n    printf(\"Widened=%.1f Narrowed=%d\\n\", res, truncated);\n    return 0;\n}",
      expectedOutput = "Widened=7.5 Narrowed=9",
      lineByLineExplanation = listOf(
        CLineExplanation("a + b", "a widens to 5.0 so result is 7.5."),
        CLineExplanation("int truncated = 9.87;", "Fraction .87 is truncated, storing 9.")
      ),
      realWorldApplications = listOf("Mixed sensor ADC integer scaling with calibration doubles"),
      commonErrors = listOf("Writing double half = 1 / 2; which yields 0.0 because 1 / 2 runs as int division first"),
      practiceQuestions = listOf("Verify what double x = 5 / 2; prints versus 5.0 / 2;."),
      mcq = CLessonMcq("What value does double r = 7 / 2; store in C?", listOf("3.5", "3.0", "4.0", "Compile error"), 1, "7 / 2 is evaluated first as integer division (3), then converted to 3.0.")
    ),
    CLesson(
      id = "c_b_28", number = 28, level = CLevel.BEGINNER, sectionTag = "Data Types",
      topicName = "Type Casting",
      introduction = "When you need exact floating-point division from two integer variables, explicit casting solves it.",
      definition = "Type casting explicitly converts an expression to another target type using the unary cast operator (target_type).",
      detailedExplanation = "Placing (double) before an integer numerator forces floating-point division instead of integer truncation. Explicit casts also clearly document intentional narrowing and pointer conversions (e.g., (int *)malloc(...)).",
      importantPoints = listOf(
        "Syntax: (target_type) expression.",
        "(double)total / count preserves decimal averages.",
        "Avoid casting away const or incompatible pointer types recklessly."
      ),
      syntax = "double avg = (double)sum / count;",
      exampleSummary = "Divide two integer variables cleanly with explicit (double) cast.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int total = 25, count = 4;\n    printf(\"Int div: %d\\n\", total / count);\n    printf(\"Cast div: %.2f\\n\", (double)total / count);\n    return 0;\n}",
      expectedOutput = "Int div: 6\nCast div: 6.25",
      lineByLineExplanation = listOf(
        CLineExplanation("(double)total / count", "Casts total to 25.0 before dividing by 4, yielding 6.25.")
      ),
      realWorldApplications = listOf("Computing class averages, percentages, graphics aspect ratios"),
      commonErrors = listOf("Writing (double)(total / count) which casts AFTER integer division already lost decimals"),
      practiceQuestions = listOf("Compute percentage of 435 out of 500 using explicit casting."),
      mcq = CLessonMcq("Which expression accurately calculates 5 divided by 2 as 2.5 when int a=5, b=2?", listOf("(double)(a / b)", "(double)a / b", "double(a) / b", "a / b.0"), 1, "Casting at least one operand before '/' triggers floating-point division.")
    ),
    CLesson(
      id = "c_b_29", number = 29, level = CLevel.BEGINNER, sectionTag = "I/O Basics",
      topicName = "Format Specifiers",
      introduction = "Format specifiers are the bridge between typed C variables and formatted text in printf() / scanf().",
      definition = "A format specifier starts with '%' and instructs printf/scanf how to format or parse a corresponding argument's data type.",
      detailedExplanation = "Common specifiers: %d / %i (int), %u (unsigned int), %lld (long long), %f (float/double in printf), %lf (double in scanf), %c (char), %s (string), %x (hexadecimal), %p (pointer address), %zu (size_t).",
      importantPoints = listOf(
        "Width & alignment: %5d (right-align width 5), %-5d (left-align).",
        "Zero-padding: %02d prints 5 as 05.",
        "Use %% to print a literal '%' symbol."
      ),
      syntax = "printf(\"Hex:%X Oct:%o Pct:100%%\\n\", 255, 64);",
      exampleSummary = "Print decimal, padded integer, float precision, and hexadecimal formats.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int n = 42;\n    double rate = 98.456;\n    printf(\"Dec:%d Pad:%04d Hex:%X Rate:%.1f%%\\n\", n, n, n, rate);\n    return 0;\n}",
      expectedOutput = "Dec:42 Pad:0042 Hex:2A Rate:98.5%",
      lineByLineExplanation = listOf(
        CLineExplanation("%04d", "Pads 42 with leading zeros to width 4."),
        CLineExplanation("%X", "Formats 42 in uppercase hexadecimal (2A)."),
        CLineExplanation("%%", "Prints a literal percentage character.")
      ),
      realWorldApplications = listOf("Formatting memory dumps, tabular reports, dates like 05-08-2025"),
      commonErrors = listOf("Writing single '%' inside printf(\"90%\") instead of '90%%'"),
      practiceQuestions = listOf("Print 255 in decimal, octal (%o), and lowercase hex (%x)."),
      mcq = CLessonMcq("Which specifier prints a pointer memory address in C?", listOf("%d", "%p", "%s", "%c"), 1, "%p formats pointer addresses.")
    ),
    CLesson(
      id = "c_b_30", number = 30, level = CLevel.BEGINNER, sectionTag = "I/O Basics",
      topicName = "Escape Sequences",
      introduction = "How do you print a new line, tab, backslash, or double quote inside a string?",
      definition = "An escape sequence starts with a backslash '\\' followed by a special character representing non-printable or syntax-special symbols.",
      detailedExplanation = "Common escape sequences: \\n (newline), \\t (horizontal tab), \\\\ (literal backslash), \\\" (double quote), \\' (single quote), \\0 (null character terminating strings).",
      importantPoints = listOf(
        "\\n moves cursor to the start of the next line.",
        "\\t inserts a tab stop for column alignment.",
        "\\\\ prints one physical backslash inside paths like C:\\\\Pbrain."
      ),
      syntax = "printf(\"Col1\\tCol2\\n\\\"Quote\\\"\\n\");",
      exampleSummary = "Format quoted paths and tabbed columns cleanly.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    printf(\"Name\\tScore\\nAsha\\t95\\n\");\n    printf(\"Quote: \\\"C is fast!\\\"\\n\");\n    return 0;\n}",
      expectedOutput = "Name\tScore\nAsha\t95\nQuote: \"C is fast!\"",
      lineByLineExplanation = listOf(
        CLineExplanation("\\t / \\n", "Adds tab alignment and line break."),
        CLineExplanation("\\\"", "Escapes inner double quotes without ending the string literal.")
      ),
      realWorldApplications = listOf("TSV output, Windows file paths, JSON/CSV string escaping"),
      commonErrors = listOf("Writing single '\\' inside a file path string literal"),
      practiceQuestions = listOf("Print C:\\Users\\Student\\main.c using escaped backslashes."),
      mcq = CLessonMcq("Which escape sequence represents the null terminator at the end of C strings?", listOf("\\n", "\\t", "\\0", "\\a"), 2, "\\0 (ASCII 0) marks the end of every C string.")
    ),
    CLesson(
      id = "c_b_31", number = 31, level = CLevel.BEGINNER, sectionTag = "Operators",
      topicName = "Operators",
      introduction = "Operators are symbols that transform values and combine conditions in expressions.",
      definition = "An operator is a symbol instructing the compiler to perform mathematical, logical, relational, bitwise, or memory operations on one or more operands.",
      detailedExplanation = "C operators classify by operand count (unary !x, binary a + b, ternary c ? x : y) and role: Arithmetic, Relational, Logical, Assignment, Increment/Decrement, Conditional, Bitwise, and Special (sizeof, &, *).",
      importantPoints = listOf(
        "Unary operators act on 1 operand (++x, !flag, sizeof).",
        "Binary operators act on 2 operands (a + b, x && y).",
        "Ternary operator ?: acts on 3 operands."
      ),
      syntax = "int c = a + b * 2;",
      exampleSummary = "Combine arithmetic, assignment, and sizeof operators.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int a = 8, b = 3;\n    int sum = a + b;\n    int cmp = (a > b);\n    printf(\"Sum=%d Greater=%d\\n\", sum, cmp);\n    return 0;\n}",
      expectedOutput = "Sum=11 Greater=1",
      lineByLineExplanation = listOf(
        CLineExplanation("a > b", "Evaluates to 1 (true) or 0 (false).")
      ),
      realWorldApplications = listOf("Every formula, condition, pointer step, and hardware bitflag"),
      commonErrors = listOf("Using '=' (assignment) instead of '==' (comparison) inside if()"),
      practiceQuestions = listOf("Evaluate a + b > 10 and print the 1/0 boolean result."),
      mcq = CLessonMcq("How many operands does C's conditional operator '? :' require?", listOf("1", "2", "3", "4"), 2, "?: is C's only ternary (3-operand) operator.")
    ),
    CLesson(
      id = "c_b_32", number = 32, level = CLevel.BEGINNER, sectionTag = "Operators",
      topicName = "Arithmetic Operators",
      introduction = "Basic mathematics—addition, subtraction, multiplication, division, and remainder—forms the core of computing.",
      definition = "Arithmetic operators (+, -, *, /, %) perform mathematical calculations on integer and floating-point operands.",
      detailedExplanation = "Notice two special rules in C: '/' performs truncating integer division when both operands are integers, and '%' (modulo remainder) works ONLY on integers—not float or double.",
      importantPoints = listOf(
        "+, -, *, /, and % (modulo remainder).",
        "17 / 5 == 3; 17 % 5 == 2.",
        "% cannot be applied to float or double (use fmod() from <math.h>)."
      ),
      syntax = "int sum = a + b, rem = a % b;",
      exampleSummary = "Print all 5 arithmetic operations on 20 and 6.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int a = 20, b = 6;\n    printf(\"+:%d -:%d *:%d /:%d %%:%d\\n\", a+b, a-b, a*b, a/b, a%b);\n    return 0;\n}",
      expectedOutput = "+:26 -:14 *:120 /:3 %:2",
      lineByLineExplanation = listOf(
        CLineExplanation("a/b, a%b", "Outputs integer quotient 3 and remainder 2.")
      ),
      realWorldApplications = listOf("Extracting last digits (n % 10), even/odd checks, wrap-around indices"),
      commonErrors = listOf("Dividing or taking % by zero (crashes program)", "Applying % to float values"),
      practiceQuestions = listOf("Extract the tens digit of 472 using (472 / 10) % 10."),
      mcq = CLessonMcq("Which arithmetic operator works ONLY with integer types and not float/double?", listOf("+", "*", "/", "%"), 3, "The modulo operator (%) accepts only integer operands.")
    ),
    CLesson(
      id = "c_b_33", number = 33, level = CLevel.BEGINNER, sectionTag = "Operators",
      topicName = "Relational Operators",
      introduction = "Decision-making requires comparing numbers for equality, ordering, or thresholds.",
      definition = "Relational operators (==, !=, <, >, <=, >=) compare two values and return int 1 if true or int 0 if false.",
      detailedExplanation = "Unlike some languages, classic C represents truth directly as integers: 0 means false, and any non-zero value means true (relational operators always return strictly 1 or 0).",
      importantPoints = listOf(
        "== checks equality; = assigns a value.",
        "!= checks inequality.",
        "Never chain comparisons like (1 < x < 5)—use (1 < x && x < 5)!"
      ),
      syntax = "if (age >= 18 && age <= 65)",
      exampleSummary = "Print comparison results (1 or 0) for two numbers.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int x = 10, y = 20;\n    printf(\"x==y:%d x!=y:%d x<y:%d x>=10:%d\\n\", x==y, x!=y, x<y, x>=10);\n    return 0;\n}",
      expectedOutput = "x==y:0 x!=y:1 x<y:1 x>=10:1",
      lineByLineExplanation = listOf(
        CLineExplanation("x == y", "Evaluates to 0 (false); x != y evaluates to 1 (true).")
      ),
      realWorldApplications = listOf("Loop termination bounds, grading thresholds, search matches"),
      commonErrors = listOf("Writing if (a < b < c): C evaluates (a < b) to 0 or 1, then compares that 0/1 to c!"),
      practiceQuestions = listOf("Write a condition checking whether score is between 50 and 100 inclusive."),
      mcq = CLessonMcq("Why does 'if (1 < 5 < 3)' evaluate to TRUE (1) in C?", listOf("5 is less than 3", "1 < 5 evaluates to 1, and then 1 < 3 is 1 (true)", "C supports chained math", "Syntax error"), 1, "Relational operators evaluate left-to-right producing 0 or 1."),
    ),
    CLesson(
      id = "c_b_34", number = 34, level = CLevel.BEGINNER, sectionTag = "Operators",
      topicName = "Logical Operators",
      introduction = "Complex decisions combine multiple conditions with AND, OR, and NOT.",
      definition = "Logical operators && (AND), || (OR), and ! (NOT) combine or invert truth conditions and yield 1 (true) or 0 (false).",
      detailedExplanation = "C guarantees short-circuit evaluation for && and ||: in (A && B), if A is 0, B is never evaluated; in (A || B), if A is non-zero, B is skipped. This makes null guards like (ptr != NULL && *ptr > 0) completely safe.",
      importantPoints = listOf(
        "&& returns 1 only if BOTH sides are non-zero.",
        "|| returns 1 if AT LEAST ONE side is non-zero.",
        "! flips 0 to 1 and non-zero to 0."
      ),
      syntax = "if (hasTicket && (age >= 12 || withParent))",
      exampleSummary = "Evaluate eligibility checks using &&, ||, and !.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int marks = 82, attendance = 90;\n    int eligible = (marks >= 40 && attendance >= 75);\n    printf(\"Eligible=%d NotEligible=%d\\n\", eligible, !eligible);\n    return 0;\n}",
      expectedOutput = "Eligible=1 NotEligible=0",
      lineByLineExplanation = listOf(
        CLineExplanation("&&", "True only because both marks >= 40 and attendance >= 75 are true."),
        CLineExplanation("!eligible", "Logical negation turns 1 into 0.")
      ),
      realWorldApplications = listOf("Form validation, authentication guards, null-pointer safety"),
      commonErrors = listOf("Writing single '&' or '|' instead of '&&' or '||' for logic conditions"),
      practiceQuestions = listOf("Test short-circuiting with a right-hand check guarded by x != 0 && 10 / x > 1."),
      mcq = CLessonMcq("In (ptr != NULL && *ptr == 5), what happens when ptr is NULL?", listOf("Program crashes dereferencing NULL", "Short-circuit evaluation stops at left side and safely returns 0", "ptr becomes non-null", "*ptr becomes 0"), 1, "Because left side is false (0), && short-circuits and skips evaluating *ptr.")
    ),
    CLesson(
      id = "c_b_35", number = 35, level = CLevel.BEGINNER, sectionTag = "Operators",
      topicName = "Assignment Operators",
      introduction = "Compound assignment operators keep update statements concise and readable.",
      definition = "Assignment (=) stores a value into a variable; compound assignments (+=, -=, *=, /=, %=, &=, |=, <<=, >>=) update a variable in place.",
      detailedExplanation = "For example, total += price means total = total + price, except the left side is evaluated once. Assignment itself evaluates to the assigned value, allowing chained writes like a = b = 0;.",
      importantPoints = listOf(
        "Simple: x = 10.",
        "Compound arithmetic: x += 5; x *= 2; x %= 3;.",
        "Compound bitwise: flags |= mask; flags &= ~mask;."
      ),
      syntax = "score += 10;\ncount *= 2;",
      exampleSummary = "Update a score sequentially using compound assignments.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int x = 10;\n    x += 5;   // 15\n    x *= 2;   // 30\n    x -= 4;   // 26\n    x %= 7;   // 5\n    printf(\"Final x = %d\\n\", x);\n    return 0;\n}",
      expectedOutput = "Final x = 5",
      lineByLineExplanation = listOf(
        CLineExplanation("x += 5; x *= 2; x -= 4; x %= 7;", "Mutates x step-by-step: 10 -> 15 -> 30 -> 26 -> 5.")
      ),
      realWorldApplications = listOf("Accumulating sums, counters, bitmask register updates"),
      commonErrors = listOf("Writing =+ instead of += (x =+ 5 sets x to +5!)"),
      practiceQuestions = listOf("Compute power of 2 using x <<= 3 on x = 1."),
      mcq = CLessonMcq("If x = 12, what is x after executing 'x %= 5;'?", listOf("2", "7", "60", "2.4"), 0, "x = 12 % 5 = 2.")
    ),
    CLesson(
      id = "c_b_36", number = 36, level = CLevel.BEGINNER, sectionTag = "Operators",
      topicName = "Increment and Decrement",
      introduction = "Adding or subtracting 1 happens so often in loops that C provides dedicated ++ and -- operators.",
      definition = "++ increments a variable by 1 and -- decrements it by 1, either in prefix (++x) or postfix (x++) form.",
      detailedExplanation = "Prefix (++x) increments first, then returns the new value. Postfix (x++) returns the old value, then increments x. Never modify the same variable twice inside one expression like i++ + ++i (Undefined Behavior).",
      importantPoints = listOf(
        "++i updates BEFORE reading value; i++ updates AFTER reading old value.",
        "In standalone statements like i++; both produce identical results.",
        "Never write ambiguous expressions like a = i++ + i++."
      ),
      syntax = "int a = ++x; // pre-increment\nint b = y++; // post-increment",
      exampleSummary = "Compare prefix and postfix behavior side by side.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int a = 5, b = 5;\n    printf(\"++a = %d\\n\", ++a);\n    printf(\"b++ = %d (now b=%d)\\n\", b++, b);\n    return 0;\n}",
      expectedOutput = "++a = 6\nb++ = 5 (now b=6)",
      lineByLineExplanation = listOf(
        CLineExplanation("++a", "Increments 5 to 6 first, printing 6."),
        CLineExplanation("b++", "Passes original 5 to printf, then increments b to 6.")
      ),
      realWorldApplications = listOf("Loop counters, array pointer advancement (*p++)"),
      commonErrors = listOf("Modifying and reading the same variable twice without a sequence point"),
      practiceQuestions = listOf("Trace --n versus n-- starting from n = 10."),
      mcq = CLessonMcq("Given int x = 7; int y = x++; What are x and y?", listOf("x=8, y=8", "x=8, y=7", "x=7, y=8", "x=7, y=7"), 1, "Postfix x++ assigns old value 7 to y, then increments x to 8.")
    ),
    CLesson(
      id = "c_b_37", number = 37, level = CLevel.BEGINNER, sectionTag = "Operators",
      topicName = "Conditional Operator",
      introduction = "Simple if-else assignments often shrink cleanly into a single readable expression.",
      definition = "The ternary conditional operator (condition ? expr_if_true : expr_if_false) evaluates condition and returns one of two expressions.",
      detailedExplanation = "If condition is non-zero, only expr_if_true runs and becomes the expression's value; otherwise only expr_if_false runs. Great for inline max/min or singular/plural messages inside printf().",
      importantPoints = listOf(
        "Only ternary operator in C (3 operands).",
        "Both result branches should have compatible types.",
        "Keep expressions simple; use full if-else for multi-step blocks."
      ),
      syntax = "int max = (a > b) ? a : b;",
      exampleSummary = "Find max of two integers and pass/fail status concisely.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int a = 14, b = 29;\n    int larger = (a > b) ? a : b;\n    printf(\"Larger=%d | Status=%s\\n\", larger, larger >= 20 ? \"High\" : \"Low\");\n    return 0;\n}",
      expectedOutput = "Larger=29 | Status=High",
      lineByLineExplanation = listOf(
        CLineExplanation("(a > b) ? a : b", "Since 14 > 29 is false, returns b (29).")
      ),
      realWorldApplications = listOf("Concise min/max expressions and inline plural formatting"),
      commonErrors = listOf("Forgetting the ':' separator between true and false expressions"),
      practiceQuestions = listOf("Rewrite a % 2 == 0 ? \"Even\" : \"Odd\" for n = 17."),
      mcq = CLessonMcq("What does (10 > 20) ? 100 : 200 evaluate to?", listOf("10", "20", "100", "200"), 3, "10 > 20 is false (0), so the second branch 200 is returned.")
    ),
    CLesson(
      id = "c_b_38", number = 38, level = CLevel.BEGINNER, sectionTag = "Operators",
      topicName = "Bitwise Operators",
      introduction = "Systems programmers control individual bits directly inside hardware registers and compact flags.",
      definition = "Bitwise operators (&, |, ^, ~, <<, >>) operate directly on the binary bit representation of integer values.",
      detailedExplanation = "AND (&) masks bits; OR (|) sets bits; XOR (^) toggles bits; NOT (~) flips all bits; Left shift (<< k) multiplies unsigned integers by 2^k; Right shift (>> k) divides unsigned integers by 2^k.",
      importantPoints = listOf(
        "Check bit k: (x & (1 << k)) != 0.",
        "Set bit k: x |= (1 << k). Clear bit k: x &= ~(1 << k).",
        "Always prefer unsigned types for bit shifting."
      ),
      syntax = "unsigned int a = 6, b = 3;\n// a & b = 2, a | b = 7, a ^ b = 5",
      exampleSummary = "Demonstrate AND, OR, XOR, left shift, and right shift.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    unsigned int a = 6, b = 3; // 0110 and 0011\n    printf(\"&:%u |:%u ^:%u <<1:%u >>1:%u\\n\", a&b, a|b, a^b, a<<1, a>>1);\n    return 0;\n}",
      expectedOutput = "&:2 |:7 ^:5 <<1:12 >>1:3",
      lineByLineExplanation = listOf(
        CLineExplanation("a << 1", "Shifts 6 (0110) left to 12 (1100)."),
        CLineExplanation("a >> 1", "Shifts 6 (0110) right to 3 (0011).")
      ),
      realWorldApplications = listOf("Embedded GPIO pin control, IP subnet masking, compression"),
      commonErrors = listOf("Shifting by negative count or >= bit width of type (Undefined Behavior)"),
      practiceQuestions = listOf("Test if a number n is odd using (n & 1)."),
      mcq = CLessonMcq("Which bitwise operator toggles a specific bit between 0 and 1?", listOf("&", "|", "^", ">>"), 2, "Bitwise XOR (^) flips bits wherever the mask has a 1.")
    ),
    CLesson(
      id = "c_b_39", number = 39, level = CLevel.BEGINNER, sectionTag = "Operators",
      topicName = "Operator Precedence",
      introduction = "Why does 2 + 3 * 4 equal 14 instead of 20? Operator precedence resolves tie-breaks cleanly.",
      definition = "Operator precedence defines the priority order of operators in mixed expressions; associativity breaks ties at equal priority.",
      detailedExplanation = "Parentheses () rank highest, followed by unary (++ ! ~ (cast) sizeof), multiplicative (* / %), additive (+ -), shifts (<< >>), relational (< <= > >=), equality (== !=), bitwise (& ^ |), logical (&& ||), ternary (?:), assignment (= +=), and comma (,).",
      importantPoints = listOf(
        "Multiplicative (* / %) binds tighter than additive (+ -).",
        "Relational (< > ==) binds tighter than logical (&& ||).",
        "When unsure—especially mixing bitwise & with ==—add explicit () parentheses!"
      ),
      syntax = "int res = (2 + 3) * 4; // 20 instead of 14",
      exampleSummary = "Show precedence differences with and without parentheses.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int a = 2 + 3 * 4;\n    int b = (2 + 3) * 4;\n    printf(\"Without parens=%d With parens=%d\\n\", a, b);\n    return 0;\n}",
      expectedOutput = "Without parens=14 With parens=20",
      lineByLineExplanation = listOf(
        CLineExplanation("2 + 3 * 4", "* executes before +, giving 2 + 12 = 14."),
        CLineExplanation("(2 + 3) * 4", "Parentheses force addition first: 5 * 4 = 20.")
      ),
      realWorldApplications = listOf("Preventing subtle bitmask bugs like (flags & MASK == 0)"),
      commonErrors = listOf("Forgetting == has higher precedence than &: always write ((flags & MASK) == 0)!"),
      practiceQuestions = listOf("Check the result of 10 - 4 - 2 (left-to-right associativity)."),
      mcq = CLessonMcq("Which operator binds TIGHTEST among these four?", listOf("&&", "+", "*", "="), 2, "Multiplication '*' has higher precedence than '+', '&&', and '='.")
    ),
    CLesson(
      id = "c_b_40", number = 40, level = CLevel.BEGINNER, sectionTag = "Operators",
      topicName = "Input and Output",
      introduction = "Beyond printf/scanf, C offers single-character and line-based standard I/O helpers.",
      definition = "Standard I/O in <stdio.h> supports formatted I/O (printf, scanf), character I/O (getchar, putchar), and safe line I/O (fgets, puts).",
      detailedExplanation = "getchar() returns an int (so it can signal EOF), putchar(c) prints one char, puts(str) prints a string plus automatic newline, and fgets(buf, sizeof(buf), stdin) safely reads full lines containing spaces.",
      importantPoints = listOf(
        "Always store getchar() in an int, NOT char, so EOF (-1) is detected reliably.",
        "Prefer fgets() over obsolete gets() which was removed in C11.",
        "puts(\"Hi\") automatically appends a trailing newline."
      ),
      syntax = "char line[80];\nfgets(line, sizeof(line), stdin);\nputs(line);",
      exampleSummary = "Read a full greeting line via fgets() and display it.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    char name[50];\n    if (fgets(name, sizeof(name), stdin) != NULL) {\n        printf(\"Hello, %s\", name);\n    }\n    return 0;\n}",
      expectedOutput = "Hello, Pbrain Learner",
      sampleStdin = "Pbrain Learner\n",
      lineByLineExplanation = listOf(
        CLineExplanation("fgets(name, sizeof(name), stdin)", "Reads spaces cleanly up to 49 chars or newline."),
        CLineExplanation("printf(\"Hello, %s\", name)", "Prints name (which already retains trailing newline if entered).")
      ),
      realWorldApplications = listOf("Interactive CLI prompts, pipe/filter text tools"),
      commonErrors = listOf("Mixing scanf(\"%d\", &n) before fgets() without consuming leftover '\\n'"),
      practiceQuestions = listOf("Strip trailing '\\n' from fgets using strcspn(line, \"\\n\")."),
      mcq = CLessonMcq("Why must getchar()'s return value be stored in an int variable?", listOf("Characters take 4 bytes", "To distinguish valid byte 0..255 from negative EOF (-1)", "putchar requires int", "char cannot hold digits"), 1, "EOF is negative (-1), outside unsigned byte range 0..255.")
    ),

    // ---- CONTROL STATEMENTS (41 - 52) ----
    CLesson(
      id = "c_b_41", number = 41, level = CLevel.BEGINNER, sectionTag = "Control Statements",
      topicName = "If Statement",
      introduction = "Programs become intelligent when they decide which code runs based on conditions.",
      definition = "The if statement executes a block of code only when its boolean test condition evaluates to non-zero (true).",
      detailedExplanation = "Any expression inside if (cond) runs the following statement or { ... } block when cond != 0, and skips it when cond == 0.",
      importantPoints = listOf(
        "Always wrap multi-line bodies in curly braces { }.",
        "Zero is false; any non-zero integer is true.",
        "Do NOT put a semicolon immediately after if (cond)."
      ),
      syntax = "if (condition) {\n    // executes when condition != 0\n}",
      exampleSummary = "Print bonus message when score reaches 90 or above.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int score = 94;\n    if (score >= 90) {\n        printf(\"Distinction unlocked! (%d)\\n\", score);\n    }\n    printf(\"Evaluation finished.\\n\");\n    return 0;\n}",
      expectedOutput = "Distinction unlocked! (94)\nEvaluation finished.",
      lineByLineExplanation = listOf(
        CLineExplanation("if (score >= 90)", "94 >= 90 is true (1), so block executes.")
      ),
      realWorldApplications = listOf("Threshold alerts, battery-low warnings, permission checks"),
      commonErrors = listOf("Writing if (x = 5) instead of if (x == 5)"),
      practiceQuestions = listOf("Print a discount message only when bill > 1000."),
      mcq = CLessonMcq("In C, which value inside if (val) is treated as FALSE?", listOf("-1", "0", "1", "Any even number"), 1, "Only 0 is false in C; every non-zero value including -1 is true.")
    ),
    CLesson(
      id = "c_b_42", number = 42, level = CLevel.BEGINNER, sectionTag = "Control Statements",
      topicName = "If-Else Statement",
      introduction = "Most decisions choose between two mutually exclusive paths: A if true, otherwise B.",
      definition = "The if-else statement executes the 'if' block when the condition is non-zero, or the 'else' block when the condition is zero.",
      detailedExplanation = "Guaranteed binary branch: exactly one of the two blocks runs every time, never both and never neither.",
      importantPoints = listOf(
        "'else' has no condition parentheses of its own.",
        "Useful for pass/fail, even/odd, valid/invalid flows.",
        "Prefer {} braces around both blocks for safety."
      ),
      syntax = "if (cond) {\n    // true path\n} else {\n    // false path\n}",
      exampleSummary = "Check voting eligibility from age.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int age;\n    if (scanf(\"%d\", &age) == 1) {\n        if (age >= 18) printf(\"Eligible to Vote\\n\");\n        else printf(\"Not Eligible Yet\\n\");\n    }\n    return 0;\n}",
      expectedOutput = "Eligible to Vote",
      sampleStdin = "21",
      lineByLineExplanation = listOf(
        CLineExplanation("if (age >= 18) ... else ...", "Prints Eligible for 21 >= 18; otherwise prints Not Eligible Yet.")
      ),
      realWorldApplications = listOf("Authentication checks, stock availability branches"),
      commonErrors = listOf("Inserting code statements between if's closing '}' and 'else'"),
      practiceQuestions = listOf("Test with age 16 in stdin."),
      mcq = CLessonMcq("How many branches of an if-else statement execute during one run?", listOf("Zero", "Exactly one", "Both", "Depends on compiler"), 1, "Either the if branch or the else branch runs—never both.")
    ),
    CLesson(
      id = "c_b_43", number = 43, level = CLevel.BEGINNER, sectionTag = "Control Statements",
      topicName = "Nested If",
      introduction = "Some decisions require checking a second condition only after the first passes.",
      definition = "A nested if places one if or if-else statement inside the body of an outer if or else block.",
      detailedExplanation = "Nesting models hierarchical rules—for instance, first verify user login, then check admin role. Always use curly braces { } on outer and inner blocks to avoid the dangling-else ambiguity.",
      importantPoints = listOf(
        "Unbraced 'else' always pairs with the nearest preceding unmatched 'if'.",
        "Keep nesting depth shallow (<= 3) by using && or early returns when clearer."
      ),
      syntax = "if (cond1) {\n    if (cond2) {\n        // both true\n    }\n}",
      exampleSummary = "Find largest of 3 integers using nested if-else.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int a = 12, b = 35, c = 28;\n    if (a >= b) {\n        if (a >= c) printf(\"Max = %d\\n\", a);\n        else printf(\"Max = %d\\n\", c);\n    } else {\n        if (b >= c) printf(\"Max = %d\\n\", b);\n        else printf(\"Max = %d\\n\", c);\n    }\n    return 0;\n}",
      expectedOutput = "Max = 35",
      lineByLineExplanation = listOf(
        CLineExplanation("if (a >= b) ... else ...", "Finds larger between a & b first, then compares winner with c.")
      ),
      realWorldApplications = listOf("Multi-factor authorization, loan eligibility rules"),
      commonErrors = listOf("Dangling else binding to wrong inner if when braces are omitted"),
      practiceQuestions = listOf("Verify nested positive & even check on an input number."),
      mcq = CLessonMcq("In nested if statements without braces, which 'if' does an 'else' bind to?", listOf("The outermost if", "The nearest preceding unmatched if", "Both ifs", "Causes syntax error"), 1, "C matches else with the nearest preceding unmatched if.")
    ),
    CLesson(
      id = "c_b_44", number = 44, level = CLevel.BEGINNER, sectionTag = "Control Statements",
      topicName = "Else-If Ladder",
      introduction = "When choosing among 4, 5, or 10 ranges—like letter grades or tax slabs—use an else-if ladder.",
      definition = "An else-if ladder chains conditions sequentially; the first true condition runs and skips all remaining branches.",
      detailedExplanation = "Conditions are evaluated top-to-bottom. Once a condition matches, none of the later else-if or trailing else branches execute. Trailing else acts as a catch-all fallback.",
      importantPoints = listOf(
        "Ideal for range checks (marks >= 90, marks >= 75...).",
        "Order conditions strictly from narrowest/highest to broadest.",
        "Always include a final 'else' fallback for unexpected inputs."
      ),
      syntax = "if (c1) {} else if (c2) {} else if (c3) {} else {}",
      exampleSummary = "Classify marks into Distinction, First Class, Pass, or Fail.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int marks = 76;\n    if (marks >= 85) printf(\"Distinction\\n\");\n    else if (marks >= 60) printf(\"First Class\\n\");\n    else if (marks >= 40) printf(\"Pass\\n\");\n    else printf(\"Fail\\n\");\n    return 0;\n}",
      expectedOutput = "First Class",
      lineByLineExplanation = listOf(
        CLineExplanation("else if (marks >= 60)", "76 fails >=85, matches >=60, prints First Class and exits ladder.")
      ),
      realWorldApplications = listOf("Grading slabs, tax brackets, shipping weight tiers"),
      commonErrors = listOf("Checking >= 40 before >= 85 (85 would wrongly match >= 40 first!)"),
      practiceQuestions = listOf("Build a traffic light responder for 'R', 'Y', 'G'."),
      mcq = CLessonMcq("What order must threshold checks follow in a '>=' else-if grading ladder?", listOf("Lowest threshold to highest", "Highest threshold to lowest", "Alphabetical", "Random"), 1, "Testing highest threshold first prevents broader lower ranges from capturing high scores.")
    ),
    CLesson(
      id = "c_b_45", number = 45, level = CLevel.BEGINNER, sectionTag = "Control Statements",
      topicName = "Switch Statement",
      introduction = "For exact equality matching on menus, commands, or status codes, switch is cleaner than long else-if chains.",
      definition = "switch evaluates an integer or character expression once and jumps directly to the matching constant case label.",
      detailedExplanation = "Each case label must be an integer constant expression (int or char, NEVER float or string!). Every case body typically ends with break; to avoid fall-through into the next case. default handles unmatched values.",
      importantPoints = listOf(
        "Works ONLY with integral types (int, char, enum)—not float/double/strings.",
        "Don't forget 'break;' unless intentional fall-through is desired.",
        "Multiple case labels can share one body (case 'a': case 'e': ...)."
      ),
      syntax = "switch (choice) {\n    case 1: ...; break;\n    default: ...;\n}",
      exampleSummary = "Menu-driven day type classifier demonstrating fall-through grouping.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int day = 6;\n    switch (day) {\n        case 1: case 2: case 3: case 4: case 5:\n            printf(\"Weekday\\n\");\n            break;\n        case 6: case 7:\n            printf(\"Weekend\\n\");\n            break;\n        default:\n            printf(\"Invalid day\\n\");\n    }\n    return 0;\n}",
      expectedOutput = "Weekend",
      lineByLineExplanation = listOf(
        CLineExplanation("case 6: case 7:", "Day 6 matches case 6 and shares the Weekend body, then hits break;.")
      ),
      realWorldApplications = listOf("Command parsers, finite state machines, ATM menus"),
      commonErrors = listOf("Omitting break; causing unintended fall-through", "Trying switch(doubleVar) or case \"abc\":"),
      practiceQuestions = listOf("Implement a 4-operation switch calculator."),
      mcq = CLessonMcq("Which data type CANNOT be switched on in C?", listOf("int", "char", "enum", "double"), 3, "switch only accepts integer/character/enum constant expressions.")
    ),
    CLesson(
      id = "c_b_46", number = 46, level = CLevel.BEGINNER, sectionTag = "Control Statements",
      topicName = "For Loop",
      introduction = "When you know ahead of time how many repetitions you need, for loop puts control neatly on one line.",
      definition = "A for loop bundles initialization, continuation condition, and update step in a single header: for (init; condition; update).",
      detailedExplanation = "Execution order: (1) init runs once; (2) condition is checked; (3) if non-zero, loop body runs; (4) update runs; repeat from step 2 until condition becomes 0.",
      importantPoints = listOf(
        "Loop variable declared inside for (int i = 0; ...) stays scoped to the loop (C99+).",
        "Works cleanly for counting up, counting down, or custom step sizes (i += 2)."
      ),
      syntax = "for (int i = 0; i < n; i++) {\n    // body\n}",
      exampleSummary = "Print even numbers from 2 to 10 using step i += 2.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    for (int i = 2; i <= 10; i += 2) {\n        printf(\"%s%d\", i == 2 ? \"\" : \" \", i);\n    }\n    printf(\"\\n\");\n    return 0;\n}",
      expectedOutput = "2 4 6 8 10",
      lineByLineExplanation = listOf(
        CLineExplanation("int i = 2; i <= 10; i += 2", "Starts at 2, increments by 2 each cycle until passing 10.")
      ),
      realWorldApplications = listOf("Iterating arrays, generating tables, fixed-count simulations"),
      commonErrors = listOf("Off-by-one bug using <= N instead of < N on 0-indexed arrays"),
      practiceQuestions = listOf("Print a countdown from 5 down to 1."),
      mcq = CLessonMcq("How many times does 'for (int i = 0; i < 5; i++)' execute its body?", listOf("4", "5", "6", "0"), 1, "i takes values 0, 1, 2, 3, 4 — exactly 5 iterations.")
    ),
    CLesson(
      id = "c_b_47", number = 47, level = CLevel.BEGINNER, sectionTag = "Control Statements",
      topicName = "While Loop",
      introduction = "When repetition depends on a changing condition rather than a fixed count, use a while loop.",
      definition = "The while loop is an entry-controlled loop that evaluates its condition before every iteration and repeats as long as the condition stays non-zero.",
      detailedExplanation = "If the condition is initially false (0), the while body executes zero times. Always ensure something inside the loop moves the condition toward termination to avoid infinite loops.",
      importantPoints = listOf(
        "Entry-controlled: condition tested BEFORE entering body.",
        "Perfect for reading input until EOF or extracting digits (while (n > 0))."
      ),
      syntax = "while (condition) {\n    // body + progress toward exit\n}",
      exampleSummary = "Sum all digits of 459 using a while loop.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int n = 459, sum = 0;\n    while (n > 0) {\n        sum += n % 10;\n        n /= 10;\n    }\n    printf(\"Digit sum = %d\\n\", sum);\n    return 0;\n}",
      expectedOutput = "Digit sum = 18",
      lineByLineExplanation = listOf(
        CLineExplanation("while (n > 0)", "Continues dividing by 10 until all digits are consumed.")
      ),
      realWorldApplications = listOf("Network socket reads, file line loops, binary search"),
      commonErrors = listOf("Forgetting loop update variable -> infinite loop"),
      practiceQuestions = listOf("Reverse digits of 2025 with a while loop."),
      mcq = CLessonMcq("How many times does a while loop body run if its initial condition is false (0)?", listOf("Once", "Zero times", "Forever", "Twice"), 1, "while checks the condition at the top before running the body.")
    ),
    CLesson(
      id = "c_b_48", number = 48, level = CLevel.BEGINNER, sectionTag = "Control Statements",
      topicName = "Do-While Loop",
      introduction = "Menu systems and digit-counting often need to run at least once before checking whether to continue.",
      definition = "The do-while loop is an exit-controlled loop that executes its body once first, then repeats while the trailing condition remains non-zero.",
      detailedExplanation = "Notice the mandatory semicolon after while (condition);. Even if condition starts false, the body always runs a minimum of one time.",
      importantPoints = listOf(
        "Exit-controlled: executes AT LEAST ONCE.",
        "Notice trailing semicolon: do { ... } while (cond);"
      ),
      syntax = "do {\n    // runs >= 1 time\n} while (condition);",
      exampleSummary = "Demonstrate minimum-once execution even when condition starts false.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int x = 10;\n    do {\n        printf(\"Ran with x=%d\\n\", x);\n        x++;\n    } while (x < 5);\n    return 0;\n}",
      expectedOutput = "Ran with x=10",
      lineByLineExplanation = listOf(
        CLineExplanation("do { ... } while (x < 5);", "Prints 10 once, checks 11 < 5 (false), and stops.")
      ),
      realWorldApplications = listOf("Console input retry prompts, do { ... } while(0) C macros"),
      commonErrors = listOf("Forgetting semicolon after while (cond);"),
      practiceQuestions = listOf("Count digits of 0 using do-while (prints 1 digit)."),
      mcq = CLessonMcq("Which loop guarantees its body executes at least once?", listOf("for", "while", "do-while", "if"), 2, "do-while checks its condition at the bottom after the first iteration.")
    ),
    CLesson(
      id = "c_b_49", number = 49, level = CLevel.BEGINNER, sectionTag = "Control Statements",
      topicName = "Nested Loops",
      introduction = "Printing 2D tables, star patterns, and matrix operations all rely on putting one loop inside another.",
      definition = "A nested loop places an inner loop inside the body of an outer loop; for each outer iteration, the inner loop runs to full completion.",
      detailedExplanation = "If outer runs M times and inner runs N times, the innermost statements execute M * N times total.",
      importantPoints = listOf(
        "Use distinct counter variables (i for outer, j for inner).",
        "break/continue inside inner loop affects ONLY the inner loop."
      ),
      syntax = "for (int i = 0; i < rows; i++) {\n    for (int j = 0; j < cols; j++) { ... }\n}",
      exampleSummary = "Print a 3x3 coordinate grid using nested for loops.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    for (int r = 1; r <= 3; r++) {\n        for (int c = 1; c <= 3; c++) {\n            printf(\"(%d,%d)%s\", r, c, c < 3 ? \" \" : \"\");\n        }\n        printf(\"\\n\");\n    }\n    return 0;\n}",
      expectedOutput = "(1,1) (1,2) (1,3)\n(2,1) (2,2) (2,3)\n(3,1) (3,2) (3,3)",
      lineByLineExplanation = listOf(
        CLineExplanation("for r ... for c", "Outer prints rows, inner prints each column cell.")
      ),
      realWorldApplications = listOf("Image pixel processing, matrix math, Bubble/Selection sort"),
      commonErrors = listOf("Reusing the same loop variable 'i' in both outer and inner loops"),
      practiceQuestions = listOf("Print a 4-row inverted triangle pattern of '*'.") ,
      mcq = CLessonMcq("If an outer loop runs 4 times and an inner loop runs 5 times each step, how many times does the inner body run?", listOf("9", "20", "4", "5"), 1, "4 * 5 = 20 total executions.")
    ),
    CLesson(
      id = "c_b_50", number = 50, level = CLevel.BEGINNER, sectionTag = "Control Statements",
      topicName = "Break Statement",
      introduction = "Sometimes you find what you searched for halfway through a loop and want to stop immediately.",
      definition = "The break statement immediately terminates the innermost enclosing loop (for, while, do-while) or switch statement.",
      detailedExplanation = "When break executes, control jumps directly to the first statement following the enclosing loop or switch, avoiding wasted extra iterations.",
      importantPoints = listOf(
        "Exits ONLY the innermost loop or switch containing it.",
        "Essential in switch cases and early-exit search loops."
      ),
      syntax = "if (arr[i] == target) break;",
      exampleSummary = "Stop searching as soon as target value 30 is found.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int a[] = {10, 20, 30, 40, 50};\n    for (int i = 0; i < 5; i++) {\n        printf(\"Checking %d\\n\", a[i]);\n        if (a[i] == 30) { printf(\"Found!\\n\"); break; }\n    }\n    return 0;\n}",
      expectedOutput = "Checking 10\nChecking 20\nChecking 30\nFound!",
      lineByLineExplanation = listOf(
        CLineExplanation("break;", "Stops loop after 30 so 40 and 50 are never checked.")
      ),
      realWorldApplications = listOf("Early exit in linear search, primality check, menu exit"),
      commonErrors = listOf("Expecting break inside an inner loop to exit two nested loops at once"),
      practiceQuestions = listOf("Check why break doesn't run without an enclosing loop or switch."),
      mcq = CLessonMcq("What does 'break;' do inside a nested inner for-loop?", listOf("Terminates the entire program", "Exits both inner and outer loops", "Exits only the inner loop", "Skips to next iteration"), 2, "break exits strictly the innermost enclosing loop or switch.")
    ),
    CLesson(
      id = "c_b_51", number = 51, level = CLevel.BEGINNER, sectionTag = "Control Statements",
      topicName = "Continue Statement",
      introduction = "What if you want to skip just the current iteration—say negative entries—without exiting the entire loop?",
      definition = "The continue statement skips the remaining statements in the current loop iteration and jumps directly to the next cycle.",
      detailedExplanation = "In a for loop, continue jumps to the update expression (i++) then rechecks the condition. In while/do-while, continue jumps directly to the condition check—so be sure the counter updated beforehand!",
      importantPoints = listOf(
        "Works only inside loops (not standalone switch!).",
        "Watch out in while loops: increment counter BEFORE continue to avoid infinite loops."
      ),
      syntax = "if (val < 0) continue;",
      exampleSummary = "Sum only positive integers from a mixed array.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    int vals[] = {5, -3, 10, -1, 7}, sum = 0;\n    for (int i = 0; i < 5; i++) {\n        if (vals[i] < 0) continue;\n        sum += vals[i];\n    }\n    printf(\"Positive Sum = %d\\n\", sum);\n    return 0;\n}",
      expectedOutput = "Positive Sum = 22",
      lineByLineExplanation = listOf(
        CLineExplanation("if (vals[i] < 0) continue;", "Skips -3 and -1 without adding them to sum.")
      ),
      realWorldApplications = listOf("Filtering invalid records in data-processing loops"),
      commonErrors = listOf("Placing i++ after continue inside a while loop causing infinite loop"),
      practiceQuestions = listOf("Print 1..10 skipping odd numbers using continue."),
      mcq = CLessonMcq("Inside a for-loop, where does execution jump immediately after 'continue;'?", listOf("Outside the loop", "To loop update step (i++)", "To main() start", "To init step"), 1, "In a for-loop, continue runs the update expression before checking condition.")
    ),
    CLesson(
      id = "c_b_52", number = 52, level = CLevel.BEGINNER, sectionTag = "Control Statements",
      topicName = "Goto Statement",
      introduction = "Before structured loops existed, jumps used labels. In modern C, goto still serves one specialized niche.",
      definition = "The goto statement performs an unconditional jump to a named label within the same function.",
      detailedExplanation = "Overusing goto creates tangled 'spaghetti code', so always prefer for/while/functions for normal logic. However, systems programmers (like the Linux kernel) cleanly use forward 'goto cleanup;' to exit deeply nested loops or release resources consistently on error.",
      importantPoints = listOf(
        "Label ends with a colon: cleanup:.",
        "Can only jump within the SAME function.",
        "Use sparingly—mostly for breaking deep nested loops or unified error cleanup."
      ),
      syntax = "if (err) goto cleanup;\n...\ncleanup:\n    printf(\"Cleaned up\\n\");",
      exampleSummary = "Exit a 2D search cleanly using a forward goto label.",
      workingProgram = "#include <stdio.h>\n\nint main(void) {\n    for (int i = 1; i <= 3; i++) {\n        for (int j = 1; j <= 3; j++) {\n            if (i * j == 4) {\n                printf(\"Hit at (%d,%d)\\n\", i, j);\n                goto done;\n            }\n        }\n    }\ndone:\n    printf(\"Exited cleanly.\\n\");\n    return 0;\n}",
      expectedOutput = "Hit at (2,2)\nExited cleanly.",
      lineByLineExplanation = listOf(
        CLineExplanation("goto done;", "Jumps directly past both nested loops to label 'done:'."),
        CLineExplanation("done:", "Target label inside main().")
      ),
      realWorldApplications = listOf("Linux kernel driver error-cleanup ladders (out_free:, out_unlock:)"),
      commonErrors = listOf("Jumping backwards creating confusing spaghetti loops", "Jumping past variable initializations"),
      practiceQuestions = listOf("Notice why forward goto exits nested loops without extra boolean flags."),
      mcq = CLessonMcq("Which restriction applies to the 'goto label;' statement in C?", listOf("Cannot jump forward", "Can only jump inside the same function", "Requires <stdlib.h>", "Works only inside switch"), 1, "C's goto cannot jump into a different function.")
    )
  )
}
