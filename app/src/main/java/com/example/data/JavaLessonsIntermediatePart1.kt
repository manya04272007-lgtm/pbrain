package com.example.data

import com.example.model.JavaLesson
import com.example.model.JavaLessonMcq
import com.example.model.JavaLevel
import com.example.model.JavaLineExplanation

object JavaLessonsIntermediatePart1 {
  val lessons: List<JavaLesson> = listOf(
    JavaLesson(
      id = "java_i_01",
      number = 1,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Arrays",
      topicName = "Arrays Overview",
      introduction = "Store hundreds of scores, names, or prices under one structured variable instead of declaring score1, score2, score3.",
      definition = "An array in Java is a fixed-size, indexed container object stored on the Heap that holds elements of a single uniform data type.",
      detailedExplanation = "Java arrays know their own length ('arr.length') and enforce runtime bounds checks—trying to access index -1 or >= arr.length immediately throws ArrayIndexOutOfBoundsException rather than silently corrupting memory like C.",
      importantPoints = listOf(
        "Zero-based indexing: valid indices run 0 to arr.length - 1.",
        "Size is immutable once allocated with 'new int[size]'.",
        "Default values: 0 for numbers, false for boolean, null for objects."
      ),
      syntax = "int[] scores = new int[5];\nString[] tags = {\"Java\", \"LTS\"};",
      exampleSummary = "Check array default values and literal initialization.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int[] zeros = new int[3];
        String[] langs = {"Java", "Kotlin", "Python"};
        System.out.println("Default element: " + zeros[0] + ", Length: " + langs.length);
        System.out.println("First: " + langs[0] + ", Last: " + langs[langs.length - 1]);
    }
}""",
      expectedOutput = "Default element: 0, Length: 3\nFirst: Java, Last: Python",
      lineByLineExplanation = listOf(
        JavaLineExplanation("int[] zeros = new int[3];", "Allocates a 3-element array automatically filled with 0."),
        JavaLineExplanation("langs[langs.length - 1]", "Safely accesses the final index.")
      ),
      realWorldApplications = listOf("Lookup tables, pixel grids, high-speed primitive buffers."),
      commonErrors = listOf("Writing arr.length() with parentheses—length is a field on arrays, whereas String uses length()."),
      practiceQuestions = listOf("Contrast fixed Java arrays vs ArrayList.", "What exception is thrown on accessing arr[arr.length]?"),
      mcq = JavaLessonMcq(
        question = "How do you get the element count of a Java array 'nums'?",
        options = listOf("nums.length()", "nums.size()", "nums.length", "len(nums)"),
        correctIndex = 2,
        explanation = "Arrays expose a final 'length' field (no parentheses)."
      )
    ),
    JavaLesson(
      id = "java_i_02",
      number = 2,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Arrays",
      topicName = "Single-Dimensional Arrays",
      introduction = "A 1D array arranges items sequentially in one linear row, ideal for marks, temperatures, and scores.",
      definition = "A single-dimensional array stores a linear sequence accessed by a single index i: arr[i].",
      detailedExplanation = "You can declare arrays with 'int[] a' (preferred Java style placing [] cleanly with the type) and initialize either via 'new int[]{1, 2, 3}' or directly '{1, 2, 3}'.",
      importantPoints = listOf(
        "Prefer 'int[] nums' over 'int nums[]'.",
        "O(1) constant-time read/write at any index.",
        "Use Arrays.toString(arr) to print cleanly without hash codes."
      ),
      syntax = "int[] marks = {88, 92, 79, 95};\nSystem.out.println(java.util.Arrays.toString(marks));",
      exampleSummary = "Compute class average from a 1D integer array.",
      workingProgram = """import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        int[] marks = {80, 90, 85, 95};
        int sum = 0;
        for (int m : marks) sum += m;
        System.out.println("Marks: " + Arrays.toString(marks));
        System.out.println("Average: " + ((double) sum / marks.length));
    }
}""",
      expectedOutput = "Marks: [80, 90, 85, 95]\nAverage: 87.5",
      lineByLineExplanation = listOf(
        JavaLineExplanation("Arrays.toString(marks)", "Formats array contents cleanly as [80, 90, 85, 95].")
      ),
      realWorldApplications = listOf("Daily temperature logs, leaderboard scores."),
      commonErrors = listOf("Printing 'System.out.println(marks)' directly prints '[I@...' memory reference tag instead of values!"),
      practiceQuestions = listOf("Reverse a 1D array in-place.", "Find the second largest element."),
      mcq = JavaLessonMcq(
        question = "Which helper prints all elements of an int[] cleanly as [1, 2, 3]?",
        options = listOf("arr.toString()", "Arrays.toString(arr)", "System.out.printArray(arr)", "String.valueOf(arr)"),
        correctIndex = 1,
        explanation = "java.util.Arrays.toString(arr) formats single-dimensional array elements nicely."
      )
    ),
    JavaLesson(
      id = "java_i_03",
      number = 3,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Arrays",
      topicName = "Multi-Dimensional Arrays",
      introduction = "Matrices, chess boards, spreadsheets, and seating charts naturally map to rows and columns.",
      definition = "A 2D array in Java is an array of arrays ('int[][] matrix'), where each row can even have different lengths (jagged arrays).",
      detailedExplanation = "Access row r and column c using matrix[r][c]. matrix.length equals the number of rows, and matrix[r].length equals columns in row r. Use Arrays.deepToString(matrix) to print 2D arrays cleanly.",
      importantPoints = listOf(
        "matrix.length = rows; matrix[0].length = columns in row 0.",
        "Supports jagged arrays where rows differ in size.",
        "Print 2D arrays via Arrays.deepToString(matrix)."
      ),
      syntax = "int[][] grid = {{1, 2}, {3, 4}};",
      exampleSummary = "Iterate a 2x3 matrix and compute total sum.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int[][] matrix = {
            {1, 2, 3},
            {4, 5, 6}
        };
        int sum = 0;
        for (int r = 0; r < matrix.length; r++) {
            for (int c = 0; c < matrix[r].length; c++) {
                sum += matrix[r][c];
            }
        }
        System.out.println("Matrix total sum = " + sum);
    }
}""",
      expectedOutput = "Matrix total sum = 21",
      lineByLineExplanation = listOf(
        JavaLineExplanation("for (int r = 0; r < matrix.length; r++)", "Iterates each row."),
        JavaLineExplanation("for (int c = 0; c < matrix[r].length; c++)", "Iterates each column in row r.")
      ),
      realWorldApplications = listOf("Image pixel matrices, dynamic programming grids, graph adjacency matrices."),
      commonErrors = listOf("Assuming row count equals column count on non-square matrices."),
      practiceQuestions = listOf("Print transpose of a 2D matrix.", "Compute main diagonal sum of a square matrix."),
      mcq = JavaLessonMcq(
        question = "In 'int[][] m = new int[3][5];', what is m[0].length?",
        options = listOf("3", "5", "8", "15"),
        correctIndex = 1,
        explanation = "m has 3 rows, and each row m[r] is an array of 5 ints."
      )
    ),
    JavaLesson(
      id = "java_i_04",
      number = 4,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Arrays",
      topicName = "Array Traversal",
      introduction = "Visiting every element forward, backward, or conditionally is the core pattern behind array algorithms.",
      definition = "Array traversal visits elements systematically via indexed for loops, reverse loops (arr.length - 1 down to 0), or enhanced for-each loops.",
      detailedExplanation = "Forward indexed loops give both element and index; reverse loops help print reversed logs or shift elements right safely without overwriting unread values.",
      importantPoints = listOf(
        "Forward index: i = 0 until arr.length.",
        "Reverse index: i = arr.length - 1 down to 0.",
        "Two-pointer traversal starts left = 0 and right = arr.length - 1."
      ),
      syntax = "for (int i = arr.length - 1; i >= 0; i--) { ... }",
      exampleSummary = "Print array elements forward and backward.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int[] nums = {10, 20, 30, 40};
        System.out.print("Reverse: ");
        for (int i = nums.length - 1; i >= 0; i--) {
            System.out.print(nums[i] + " ");
        }
        System.out.println();
    }
}""",
      expectedOutput = "Reverse: 40 30 20 10",
      lineByLineExplanation = listOf(
        JavaLineExplanation("int i = nums.length - 1; i >= 0; i--", "Walks backward from index 3 to 0.")
      ),
      realWorldApplications = listOf("Array reversal, palindrome array checks, sliding windows."),
      commonErrors = listOf("Starting reverse loop at nums.length instead of nums.length - 1."),
      practiceQuestions = listOf("Traverse an array with two pointers to check if it is palindromic.", "Sum elements at even indices only."),
      mcq = JavaLessonMcq(
        question = "What is the starting index for traversing an array 'a' in reverse order?",
        options = listOf("a.length", "a.length - 1", "1", "a.length + 1"),
        correctIndex = 1,
        explanation = "Because arrays are zero-indexed, the last valid index is a.length - 1."
      )
    ),
    JavaLesson(
      id = "java_i_05",
      number = 5,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Arrays",
      topicName = "Array Operations (Search, Min/Max)",
      introduction = "Everyday coding interviews begin with linear search, binary search, finding extrema, and rotating arrays.",
      definition = "Fundamental array operations include finding min/max values in O(n), linear searching unsorted data in O(n), and in-place reversal in O(n)/O(1).",
      detailedExplanation = "Always initialize 'max = arr[0]' and 'min = arr[0]' (never assume max = 0 because all numbers in the array could be negative!).",
      importantPoints = listOf(
        "Initialize min/max from arr[0], not 0.",
        "In-place swap uses two pointers left++ and right--.",
        "Check empty array (arr.length == 0) before indexing arr[0]."
      ),
      syntax = "int max = arr[0]; for (int x : arr) if (x > max) max = x;",
      exampleSummary = "Find min, max, and reverse an array in-place.",
      workingProgram = """import java.util.Arrays;

public class Main {
    public static void main(String[] args) {
        int[] arr = {-12, -5, -90, -3};
        int max = arr[0], min = arr[0];
        for (int v : arr) {
            if (v > max) max = v;
            if (v < min) min = v;
        }
        System.out.println("Array: " + Arrays.toString(arr));
        System.out.println("Min = " + min + ", Max = " + max);
    }
}""",
      expectedOutput = "Array: [-12, -5, -90, -3]\nMin = -90, Max = -3",
      lineByLineExplanation = listOf(
        JavaLineExplanation("int max = arr[0], min = arr[0];", "Works reliably even when every value is negative.")
      ),
      realWorldApplications = listOf("Stock high/low trackers, sensor anomaly thresholds."),
      commonErrors = listOf("Initializing max = 0 on an all-negative array returns wrong answer 0."),
      practiceQuestions = listOf("Rotate an array right by 1 position.", "Count occurrences of target x."),
      mcq = JavaLessonMcq(
        question = "Why shouldn't you initialize 'int max = 0;' before finding the max element of an array?",
        options = listOf("0 is slow to compare", "If all elements are negative, 0 wrongly remains max", "Java forbids assigning 0 to max", "It throws NullPointerException"),
        correctIndex = 1,
        explanation = "If the array is {-10, -2, -5}, starting at 0 produces 0 instead of -2; start with arr[0]."
      )
    ),
    JavaLesson(
      id = "java_i_06",
      number = 6,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Strings",
      topicName = "Strings (java.lang.String)",
      introduction = "Strings represent every username, email, JSON payload, URL, and text message your Java app touches.",
      definition = "java.lang.String is a final immutable class representing a sequence of UTF-16 characters without any null-terminator quirk like C.",
      detailedExplanation = "Because Strings are immutable objects, operations like toUpperCase() or replace() return a brand-new String while keeping the original intact. Java 13/15+ also supports multi-line Text Blocks (\"\"\"...\"\"\").",
      importantPoints = listOf(
        "Part of java.lang—no import needed.",
        "Immutable: original String never mutates.",
        "Use length(), charAt(i), substring(), trim()."
      ),
      syntax = "String s = \"Pbrain Java\";\nSystem.out.println(s.length());",
      exampleSummary = "Inspect String characters and substrings cleanly.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        String title = "Pbrain Java 25";
        System.out.println("Length: " + title.length());
        System.out.println("First char: " + title.charAt(0));
        System.out.println("Slice: " + title.substring(7, 11));
    }
}""",
      expectedOutput = "Length: 14\nFirst char: P\nSlice: Java",
      lineByLineExplanation = listOf(
        JavaLineExplanation("title.substring(7, 11)", "Includes index 7 ('J') up to 10 ('a'), excluding 11.")
      ),
      realWorldApplications = listOf("Input sanitization, URL routing, CSV parsing."),
      commonErrors = listOf("Accessing s.charAt(s.length()) throws StringIndexOutOfBoundsException."),
      practiceQuestions = listOf("Count vowels inside a String.", "Extract domain from 'alex@pbrain.dev'."),
      mcq = JavaLessonMcq(
        question = "What does \"Programming\".substring(0, 4) return?",
        options = listOf("Progr", "Prog", "rog", "Compile error"),
        correctIndex = 1,
        explanation = "substring(start, end) returns characters from index start inclusive to end exclusive (indices 0,1,2,3)."
      )
    ),
    JavaLesson(
      id = "java_i_07",
      number = 7,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Strings",
      topicName = "String Creation & Constant Pool",
      introduction = "Understanding the String Pool explains why == surprises beginners on Strings and how the JVM saves megabytes of RAM.",
      definition = "String literals created with double quotes (\"Java\") are interned in a special Heap cache called the String Constant Pool; 'new String(\"Java\")' forces a separate Heap object.",
      detailedExplanation = "When two variables hold literal \"Java\", the JVM shares the same pooled String object to conserve memory. Calling 'new String(\"Java\")' bypasses reuse on the main heap unless .intern() is called.",
      importantPoints = listOf(
        "Prefer String literals: String a = \"Java\";.",
        "Avoid redundant 'new String(\"Java\")'.",
        "String Pool lives in the main JVM Heap (since Java 7+)."
      ),
      syntax = "String a = \"Java\";\nString b = \"Java\"; // Same pooled reference",
      exampleSummary = "Demonstrate reference sharing in String Pool vs heap 'new String'.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        String s1 = "Java";
        String s2 = "Java";
        String s3 = new String("Java");
        System.out.println("s1 == s2 (pool): " + (s1 == s2));
        System.out.println("s1 == s3 (new) : " + (s1 == s3));
        System.out.println("s1.equals(s3)  : " + s1.equals(s3));
    }
}""",
      expectedOutput = "s1 == s2 (pool): true\ns1 == s3 (new) : false\ns1.equals(s3)  : true",
      lineByLineExplanation = listOf(
        JavaLineExplanation("s1 == s2", "Both point to the same literal in the String Constant Pool."),
        JavaLineExplanation("s1.equals(s3)", "Always compares characters safely regardless of memory location.")
      ),
      realWorldApplications = listOf("Memory deduplication of repeated JSON field keys and config names."),
      commonErrors = listOf("Comparing user input Strings from Scanner using == instead of .equals()."),
      practiceQuestions = listOf("How many String objects exist after: String a = \"Hi\"; String b = new String(\"Hi\");?", "What does s.intern() do?"),
      mcq = JavaLessonMcq(
        question = "Why should you always compare Strings with .equals() rather than ==?",
        options = listOf("== doesn't compile on Strings", ".equals() compares character content; == checks memory reference", "== converts case automatically", ".equals() is faster only for numbers"),
        correctIndex = 1,
        explanation = "== compares object references, which fail when Strings come from user input or heap construction."
      )
    ),
    JavaLesson(
      id = "java_i_08",
      number = 8,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Strings",
      topicName = "String Methods",
      introduction = "Java's String class gives you dozens of battle-tested text processing methods right out of the box.",
      definition = "Core String methods include trim()/strip(), toLowerCase(), toUpperCase(), contains(), startsWith(), endsWith(), replace(), split(), indexOf(), and String.join().",
      detailedExplanation = "Java 11+ added strip() (Unicode-aware trim), isBlank() (handles whitespace-only strings), lines(), and repeat(). Combining split() and join() handles CSV and sentence tokenization effortlessly.",
      importantPoints = listOf(
        "isEmpty() checks length == 0; isBlank() checks empty OR only spaces.",
        "split(\"regex\") breaks text into String[].",
        "All methods return a NEW String without altering the original."
      ),
      syntax = "String[] words = line.trim().split(\"\\\\s+\");",
      exampleSummary = "Clean, split, and transform user text cleanly.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        String raw = "  Java,Spring,Android  ";
        String clean = raw.trim();
        String[] parts = clean.split(",");
        System.out.println("Trimmed: " + clean);
        System.out.println("Contains Spring: " + clean.contains("Spring"));
        System.out.println("Joined: " + String.join(" | ", parts));
    }
}""",
      expectedOutput = "Trimmed: Java,Spring,Android\nContains Spring: true\nJoined: Java | Spring | Android",
      lineByLineExplanation = listOf(
        JavaLineExplanation("clean.split(\",\")", "Splits CSV text into a 3-element String array."),
        JavaLineExplanation("String.join(\" | \", parts)", "Rejoins tokens using custom separator.")
      ),
      realWorldApplications = listOf("Form cleanup, CSV parsing, search bar normalization."),
      commonErrors = listOf("Forgetting split(\".\") treats '.' as regex wildcard—must escape split(\"\\\\.\")!"),
      practiceQuestions = listOf("Split a sentence into words and count them.", "Contrast isEmpty() vs isBlank()."),
      mcq = JavaLessonMcq(
        question = "Which String method returns true for \"   \" (only whitespace)?",
        options = listOf("isEmpty()", "isBlank()", "isNull()", "length() == 0"),
        correctIndex = 1,
        explanation = "isBlank() (Java 11+) returns true when the string is empty or contains only whitespace."
      )
    ),
    JavaLesson(
      id = "java_i_09",
      number = 9,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Strings",
      topicName = "String Immutability",
      introduction = "Why didn't Java designers allow modifying characters inside a String in place? It's intentional—and brilliant.",
      definition = "String immutability means once a String object is created, its internal character contents can NEVER change; any modification produces a new String object.",
      detailedExplanation = "Immutability guarantees 4 huge wins: 1) Safe String Pool sharing across variables, 2) Thread-safety across concurrent threads, 3) Security (class names, file paths, DB URLs can't mutate mid-check), and 4) Cached hashCode() making HashMap keys ultra fast!",
      importantPoints = listOf(
        "s.concat(\"!\") without assigning back leaves s unchanged!",
        "Enables String Constant Pool & cached HashMap hashCode.",
        "Avoid '+' inside tight loops—use StringBuilder instead."
      ),
      syntax = "String s = \"Hi\";\ns.toUpperCase(); // Still \"Hi\"!\ns = s.toUpperCase(); // Now \"HI\"",
      exampleSummary = "Prove that non-reassigned String methods keep original value unchanged.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        String s = "java";
        s.toUpperCase(); // result discarded
        System.out.println("Original intact: " + s);
        s = s.toUpperCase();
        System.out.println("Reassigned var : " + s);
    }
}""",
      expectedOutput = "Original intact: java\nReassigned var : JAVA",
      lineByLineExplanation = listOf(
        JavaLineExplanation("s.toUpperCase();", "Creates \"JAVA\" temporarily, but s still points to \"java\" until reassigned.")
      ),
      realWorldApplications = listOf("Immutable HashMap keys, thread-safe config strings."),
      commonErrors = listOf("Doing 's = s + ch;' 100,000 times inside a loop creates O(N^2) garbage objects."),
      practiceQuestions = listOf("Give 3 reasons why String is immutable in Java.", "Why are Strings great HashMap keys?"),
      mcq = JavaLessonMcq(
        question = "What prints? String a = \"abc\"; a.replace('a', 'z'); System.out.println(a);",
        options = listOf("zbc", "abc", "z", "Compile error"),
        correctIndex = 1,
        explanation = "Because Strings are immutable and the return value wasn't assigned back to a, 'a' stays \"abc\"."
      )
    ),
    JavaLesson(
      id = "java_i_10",
      number = 10,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Strings",
      topicName = "StringBuilder",
      introduction = "When building large strings dynamically inside loops, mutable StringBuilder eliminates wasted temporary objects.",
      definition = "java.lang.StringBuilder is a fast, mutable character sequence supporting in-place append(), insert(), delete(), and reverse() in O(1) amortized time.",
      detailedExplanation = "Concatenating Strings with += inside a loop copies the entire string each turn (O(N^2)). StringBuilder grows an internal resizable buffer cleanly in O(N) total time. Call .toString() when finished.",
      importantPoints = listOf(
        "Mutable & fast (non-synchronized, single-thread default).",
        "Includes handy reverse() method—great for palindrome problems!",
        "Call sb.toString() to convert back to String."
      ),
      syntax = "StringBuilder sb = new StringBuilder();\nsb.append(\"Pbrain\").append(\" Java\");",
      exampleSummary = "Build comma-separated values and reverse a String cleanly with StringBuilder.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        StringBuilder sb = new StringBuilder();
        for (int i = 1; i <= 4; i++) {
            sb.append(i);
            if (i < 4) sb.append("-");
        }
        System.out.println("Built: " + sb.toString());
        System.out.println("Reversed: " + new StringBuilder("Java").reverse());
    }
}""",
      expectedOutput = "Built: 1-2-3-4\nReversed: avaJ",
      lineByLineExplanation = listOf(
        JavaLineExplanation("sb.append(i);", "Appends directly inside mutable buffer without creating new Strings."),
        JavaLineExplanation("new StringBuilder(\"Java\").reverse()", "Reverses characters in place cleanly.")
      ),
      realWorldApplications = listOf("SQL/JSON query builders, log formatters, string algorithm challenges."),
      commonErrors = listOf("Using StringBuilder across multiple racing threads without external locking."),
      practiceQuestions = listOf("Check if a word is a palindrome using StringBuilder.", "Compare time complexity of String += vs StringBuilder in a loop."),
      mcq = JavaLessonMcq(
        question = "Which class should you use to concatenate 10,000 strings inside a single-threaded loop?",
        options = listOf("String", "StringBuilder", "Character[]", "Scanner"),
        correctIndex = 1,
        explanation = "StringBuilder mutates an internal buffer in O(N) total time instead of O(N^2) immutable copies."
      )
    ),
    JavaLesson(
      id = "java_i_11",
      number = 11,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Strings",
      topicName = "StringBuffer",
      introduction = "When multiple background threads share and edit the exact same text buffer simultaneously, thread safety becomes critical.",
      definition = "java.lang.StringBuffer is a thread-safe (synchronized), mutable character sequence with the same core API as StringBuilder.",
      detailedExplanation = "Every mutating method in StringBuffer is marked synchronized, preventing data races across threads at the cost of a small lock overhead. Today, StringBuilder handles 99% of local string building while StringBuffer remains useful when sharing one buffer across threads.",
      importantPoints = listOf(
        "Thread-safe via synchronized methods.",
        "Slightly slower than StringBuilder in single-threaded code.",
        "Same append(), insert(), replace(), delete(), reverse() methods."
      ),
      syntax = "StringBuffer buf = new StringBuffer(\"Log:\");\nbuf.append(\" OK\");",
      exampleSummary = "Demonstrate StringBuffer append and insert operations.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        StringBuffer buf = new StringBuffer("Pbrain");
        buf.append(" Compiler");
        buf.insert(6, " Safe");
        System.out.println(buf.toString());
    }
}""",
      expectedOutput = "Pbrain Safe Compiler",
      lineByLineExplanation = listOf(
        JavaLineExplanation("buf.insert(6, \" Safe\");", "Inserts \" Safe\" at index 6 thread-safely.")
      ),
      realWorldApplications = listOf("Shared multi-threaded audit log aggregators."),
      commonErrors = listOf("Using StringBuffer blindly for local single-method variables where StringBuilder is faster."),
      practiceQuestions = listOf("Compare String, StringBuilder, and StringBuffer in a table.", "Why is StringBuffer slower than StringBuilder?"),
      mcq = JavaLessonMcq(
        question = "What is the key difference between StringBuilder and StringBuffer?",
        options = listOf("StringBuffer is immutable", "StringBuffer is synchronized (thread-safe); StringBuilder is not", "StringBuilder has no reverse()", "StringBuffer cannot append numbers"),
        correctIndex = 1,
        explanation = "StringBuffer synchronizes its methods for thread safety; StringBuilder omits locking for speed."
      )
    ),
    JavaLesson(
      id = "java_i_12",
      number = 12,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Strings",
      topicName = "String Comparison",
      introduction = "Sorting alphabetically, validating passwords case-sensitively, or checking commands each call a different String comparison method.",
      definition = "Use equals() for exact match, equalsIgnoreCase() for case-insensitive equality, and compareTo() for lexicographical ordering.",
      detailedExplanation = "compareTo() returns 0 if equal, < 0 if left comes before right alphabetically, and > 0 if left comes after. Calling \"admin\".equals(input) avoids NullPointerException even if input happens to be null!",
      importantPoints = listOf(
        "equals(): exact character match.",
        "equalsIgnoreCase(): ignores A vs a.",
        "compareTo(): returns negative / 0 / positive for alphabetical sorting."
      ),
      syntax = "boolean match = \"JAVA\".equalsIgnoreCase(lang);\nint cmp = \"Apple\".compareTo(\"Banana\");",
      exampleSummary = "Compare Strings cleanly using all three methods.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        String input = "java";
        System.out.println("equals \"Java\": " + "Java".equals(input));
        System.out.println("ignoreCase   : " + "Java".equalsIgnoreCase(input));
        System.out.println("apple vs cat : " + ("apple".compareTo("cat") < 0));
    }
}""",
      expectedOutput = "equals \"Java\": false\nignoreCase   : true\napple vs cat : true",
      lineByLineExplanation = listOf(
        JavaLineExplanation("\"Java\".equals(input)", "Null-safe check placing constant literal on the left."),
        JavaLineExplanation("\"apple\".compareTo(\"cat\") < 0", "Negative integer confirms \"apple\" precedes \"cat\".")
      ),
      realWorldApplications = listOf("Case-insensitive email/username checks, alphabetical sorting."),
      commonErrors = listOf("Writing input.equals(\"yes\") when input could be null."),
      practiceQuestions = listOf("Why is \"yes\".equals(input) safer than input.equals(\"yes\")?", "What does compareTo() return when two strings match?"),
      mcq = JavaLessonMcq(
        question = "What does \"Banana\".compareTo(\"Banana\") return?",
        options = listOf("true", "1", "0", "-1"),
        correctIndex = 2,
        explanation = "compareTo returns 0 when both Strings have identical content."
      )
    ),
    JavaLesson(
      id = "java_i_13",
      number = 13,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Core Types",
      topicName = "Wrapper Classes & Autoboxing",
      introduction = "Java Collections like ArrayList cannot hold raw primitives like int directly—they store objects instead.",
      definition = "Wrapper classes (Integer, Double, Boolean, Character, etc.) box primitive values as objects; Autoboxing/Unboxing automatically converts between primitives and wrappers.",
      detailedExplanation = "Wrappers also supply essential static helpers like Integer.parseInt(\"42\"), Integer.MAX_VALUE, Double.parseDouble(\"9.5\"), and Character.isLetterOrDigit(). Caution: watch for NullPointerException when unboxing a null Integer!",
      importantPoints = listOf(
        "int -> Integer, double -> Double, char -> Character, boolean -> Boolean.",
        "Integer.parseInt(\"123\") converts numeric Strings into ints.",
        "Use .equals() on Integers outside -128..127 (Integer cache range!)."
      ),
      syntax = "int n = Integer.parseInt(\"250\");\nInteger boxed = n; // Autoboxing",
      exampleSummary = "Parse Strings and demonstrate autoboxing + Integer.MAX_VALUE.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        int parsed = Integer.parseInt("2025");
        Integer boxed = parsed; // autoboxing
        int unboxed = boxed + 5; // auto-unboxing
        System.out.println("Parsed + 5 = " + unboxed);
        System.out.println("Max 32-bit int = " + Integer.MAX_VALUE);
    }
}""",
      expectedOutput = "Parsed + 5 = 2030\nMax 32-bit int = 2147483647",
      lineByLineExplanation = listOf(
        JavaLineExplanation("Integer.parseInt(\"2025\")", "Parses text digits into a primitive int."),
        JavaLineExplanation("Integer boxed = parsed;", "Compiler automatically inserts Integer.valueOf(parsed).")
      ),
      realWorldApplications = listOf("Parsing user forms, storing numeric keys in HashMap<Integer, String>."),
      commonErrors = listOf("Comparing two Integers like Integer a = 200; Integer b = 200; with == gives false!"),
      practiceQuestions = listOf("Why does Integer a=100, b=100 have a==b true, while 200 has a==b false?", "Parse \"3.14\" into a double."),
      mcq = JavaLessonMcq(
        question = "Which method converts the String \"786\" into a primitive int?",
        options = listOf("Integer.toString(\"786\")", "Integer.parseInt(\"786\")", "(int) \"786\"", "String.toInt(\"786\")"),
        correctIndex = 1,
        explanation = "Integer.parseInt(str) parses a decimal integer string into a primitive int."
      )
    ),
    JavaLesson(
      id = "java_i_14",
      number = 14,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Core Types",
      topicName = "Command Line Arguments",
      introduction = "Servers and CLI utilities receive flags like port numbers and file names directly from the terminal launch command.",
      definition = "Command line arguments are space-separated strings passed after the class name when running 'java Main arg1 arg2', delivered into main(String[] args).",
      detailedExplanation = "Inside main, args[0] is the first argument (unlike C argv[0], Java does NOT put program name at args[0]!). Always check args.length before indexing to prevent ArrayIndexOutOfBoundsException.",
      importantPoints = listOf(
        "args[0] holds the first user argument directly.",
        "Always guard with if (args.length > 0).",
        "Numeric arguments arrive as Strings—parse with Integer.parseInt(args[0])."
      ),
      syntax = "public static void main(String[] args) {\n    System.out.println(args.length);\n}",
      exampleSummary = "Safely handle optional command-line arguments in main.",
      workingProgram = """public class Main {
    public static void main(String[] args) {
        if (args.length == 0) {
            System.out.println("No CLI arguments provided (defaults active).");
        } else {
            System.out.println("First arg: " + args[0]);
        }
    }
}""",
      expectedOutput = "No CLI arguments provided (defaults active).",
      lineByLineExplanation = listOf(
        JavaLineExplanation("if (args.length == 0)", "Prevents crashing when launched without extra arguments.")
      ),
      realWorldApplications = listOf("Spring Boot '--server.port=9090', batch scripts, compilers."),
      commonErrors = listOf("Assuming args[0] is the program filename like C's argv[0]."),
      practiceQuestions = listOf("Sum all integer CLI arguments safely.", "How is Java args[0] different from C argv[0]?"),
      mcq = JavaLessonMcq(
        question = "When launching 'java Main alpha beta', what is args[0]?",
        options = listOf("Main", "java", "alpha", "beta"),
        correctIndex = 2,
        explanation = "Java passes only user arguments into args[], so args[0] is \"alpha\"."
      )
    ),
    JavaLesson(
      id = "java_i_15",
      number = 15,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Methods",
      topicName = "Methods in Java",
      introduction = "Breaking complex programs into focused reusable methods eliminates copy-paste bugs and improves testability.",
      definition = "A method is a named block inside a class defining parameters, return type, modifiers, and behavior that executes whenever called.",
      detailedExplanation = "A method signature consists of its name and parameter type list. Clean methods obey Single Responsibility: do one clear job well (calculateTax, isPrime, formatReceipt).",
      importantPoints = listOf(
        "Syntax: modifiers returnType methodName(paramList) { body }",
        "Signature = name + parameter types (return type is NOT part of signature).",
        "Improves modularity, reuse, and unit testing."
      ),
      syntax = "static int square(int n) {\n    return n * n;\n}",
      exampleSummary = "Extract isPrime helper method for clean readability.",
      workingProgram = """public class Main {
    static boolean isPrime(int n) {
        if (n < 2) return false;
        for (int i = 2; i * i <= n; i++) {
            if (n % i == 0) return false;
        }
        return true;
    }

    public static void main(String[] args) {
        System.out.println("17 prime? " + isPrime(17) + ", 18 prime? " + isPrime(18));
    }
}""",
      expectedOutput = "17 prime? true, 18 prime? false",
      lineByLineExplanation = listOf(
        JavaLineExplanation("static boolean isPrime(int n)", "Returns true or false cleanly to caller main().")
      ),
      realWorldApplications = listOf("API service helpers, validation functions, math libraries."),
      commonErrors = listOf("Calling a non-static method directly from static main() without creating an object."),
      practiceQuestions = listOf("List components of a method header.", "Write a method computing factorial(n)."),
      mcq = JavaLessonMcq(
        question = "Which parts make up a method's signature in Java?",
        options = listOf("Modifiers + Return type + Name", "Method name + Parameter type list", "Return type + Body", "Class name + Method name"),
        correctIndex = 1,
        explanation = "Java defines method signature strictly as method name and parameter list types."
      )
    ),
    JavaLesson(
      id = "java_i_16",
      number = 16,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Methods",
      topicName = "Method Declaration & Invocation",
      introduction = "Declaring a method teaches the class a new skill; invoking it executes that skill on specific inputs.",
      definition = "Static methods invoke via ClassName.method() (or directly inside the same class); instance methods invoke on an object via obj.method().",
      detailedExplanation = "When a method is called, Java pushes a new Stack Frame onto the thread's call stack holding its parameters and local variables, returning to the caller when finished or encountering 'return'.",
      importantPoints = listOf(
        "Each call allocates an isolated Stack Frame.",
        "void methods finish at closing brace '}' or early 'return;'.",
        "Static calls belong to class; instance calls belong to objects."
      ),
      syntax = "int result = add(10, 20);",
      exampleSummary = "Demonstrate static and instance method invocation together.",
      workingProgram = """public class Main {
    static void printBanner(String title) {
        System.out.println("=== " + title + " ===");
    }

    int multiply(int x, int y) {
        return x * y;
    }

    public static void main(String[] args) {
        printBanner("Pbrain Calculator");
        Main app = new Main();
        System.out.println("6 * 7 = " + app.multiply(6, 7));
    }
}""",
      expectedOutput = "=== Pbrain Calculator ===\n6 * 7 = 42",
      lineByLineExplanation = listOf(
        JavaLineExplanation("printBanner(\"Pbrain Calculator\");", "Calls static method directly from main."),
        JavaLineExplanation("Main app = new Main(); app.multiply(6, 7)", "Creates object to call non-static instance method.")
      ),
      realWorldApplications = listOf("Service layer orchestration and utility classes."),
      commonErrors = listOf("Forgetting parentheses () when calling a zero-arg method."),
      practiceQuestions = listOf("Why must non-static methods be called through an instance from main?", "What happens on the JVM stack during a method call?"),
      mcq = JavaLessonMcq(
        question = "Which JVM runtime memory area stores local variables and parameters for each method call?",
        options = listOf("Heap", "JVM Call Stack", "String Pool", "Garbage Collector"),
        correctIndex = 1,
        explanation = "Every method call pushes a stack frame onto the thread's JVM Call Stack."
      )
    ),
    JavaLesson(
      id = "java_i_17",
      number = 17,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Methods",
      topicName = "Method Parameters & Pass-by-Value",
      introduction = "One of the most famous Java interview myths: 'Are objects passed by reference?' The real answer matters!",
      definition = "Java is STRICTLY pass-by-value: primitive values copy the number, and object parameters copy the reference value (pointer) itself.",
      detailedExplanation = "If you reassign parameter 'x = 99' or 'list = new ArrayList<>()' inside a method, the caller's variable does NOT change! However, because an object parameter copies the reference pointing to the SAME Heap array/object, mutating array[0] = 99 inside the method IS visible to the caller.",
      importantPoints = listOf(
        "Java is ALWAYS pass-by-value (never C++-style pass-by-reference).",
        "Reassigning an object parameter never changes caller's variable.",
        "Mutating fields/elements through the copied reference mutates the shared Heap object."
      ),
      syntax = "void updateArray(int[] arr) { arr[0] = 99; } // mutates shared Heap array",
      exampleSummary = "Prove pass-by-value on primitives vs shared array mutation.",
      workingProgram = """public class Main {
    static void changeNum(int x) { x = 999; }
    static void changeFirst(int[] arr) { arr[0] = 999; }

    public static void main(String[] args) {
        int n = 10;
        int[] nums = {10, 20};
        changeNum(n);
        changeFirst(nums);
        System.out.println("Primitive n unchanged: " + n);
        System.out.println("Array nums[0] changed: " + nums[0]);
    }
}""",
      expectedOutput = "Primitive n unchanged: 10\nArray nums[0] changed: 999",
      lineByLineExplanation = listOf(
        JavaLineExplanation("changeNum(n);", "Copies value 10—modifying x inside has zero effect on n."),
        JavaLineExplanation("changeFirst(nums);", "Copies reference pointing to nums on Heap, updating index 0.")
      ),
      realWorldApplications = listOf("In-place sorting helpers, avoiding accidental caller mutations."),
      commonErrors = listOf("Trying to write a swap(int a, int b) method in Java expecting caller variables to swap."),
      practiceQuestions = listOf("Why cannot swap(a, b) swap two caller ints in Java?", "Explain pass-by-value for object references."),
      mcq = JavaLessonMcq(
        question = "Which statement accurately describes parameter passing in Java?",
        options = listOf("Primitives are pass-by-value; objects are pass-by-reference", "Everything in Java is pass-by-value (for objects, the reference value is copied)", "Everything is pass-by-reference", "Depends on static keyword"),
        correctIndex = 1,
        explanation = "Java passes every argument by value: primitive values for primitives, and object reference copies for reference types."
      )
    ),
    JavaLesson(
      id = "java_i_18",
      number = 18,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Methods",
      topicName = "Return Types",
      introduction = "Methods communicate computed answers back to callers using return types—from primitives to custom objects.",
      definition = "A method specifies either 'void' (returns nothing) or a concrete return type, and every execution path of a non-void method must execute a 'return value;' statement.",
      detailedExplanation = "You can return primitives, Strings, arrays, Records, or Optional<T>. Using early returns simplifies error handling cleanly without nested elses.",
      importantPoints = listOf(
        "Every branch in a non-void method MUST return a value.",
        "Return type must match or widen cleanly to declared method type.",
        "Varargs '...' is for parameters, not return types."
      ),
      syntax = "static double calculateDiscount(double price, double pct) {\n    return price * (1.0 - pct / 100.0);\n}",
      exampleSummary = "Return formatted billing result from a helper method.",
      workingProgram = """public class Main {
    static double finalPrice(double mrp, double discountPct) {
        if (mrp <= 0) return 0.0;
        return mrp * (1.0 - discountPct / 100.0);
    }

    public static void main(String[] args) {
        System.out.println("Net payable: " + finalPrice(1200.0, 15.0));
    }
}""",
      expectedOutput = "Net payable: 1020.0",
      lineByLineExplanation = listOf(
        JavaLineExplanation("if (mrp <= 0) return 0.0;", "Early return guards invalid non-positive MRP cleanly.")
      ),
      realWorldApplications = listOf("Discount engines, parsers, validation helpers."),
      commonErrors = listOf("Forgetting a return statement on an else path causes 'missing return statement'."),
      practiceQuestions = listOf("How do you return two values cleanly from a Java method?", "Use early return to simplify a grade check."),
      mcq = JavaLessonMcq(
        question = "What error occurs if an if-branch returns an int inside an 'int compute()' method, with no return afterward?",
        options = listOf("Returns 0 automatically", "Compile error: missing return statement", "NullPointerException", "Returns null"),
        correctIndex = 1,
        explanation = "javac verifies that every possible execution path returns a matching value."
      )
    ),
    JavaLesson(
      id = "java_i_19",
      number = 19,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Methods",
      topicName = "Method Overloading",
      introduction = "Remember System.out.println? You can pass it an int, a double, a char, or a String—thanks to overloading!",
      definition = "Method Overloading (Compile-time Polymorphism) defines multiple methods with the SAME name inside one class having different parameter counts, types, or order.",
      detailedExplanation = "At compile time, javac picks the exact overloaded version matching the arguments passed. Changing ONLY the return type does NOT overload a method—it produces a duplicate signature compile error!",
      importantPoints = listOf(
        "Same name + DIFFERENT parameter list (number, types, or order).",
        "Changing return type alone is invalid.",
        "Resolved strictly at compile time (Static Polymorphism)."
      ),
      syntax = "static int add(int a, int b) { ... }\nstatic double add(double a, double b) { ... }",
      exampleSummary = "Overload area() for square, rectangle, and circle.",
      workingProgram = """public class Main {
    static int area(int side) { return side * side; }
    static int area(int w, int h) { return w * h; }
    static double area(double r) { return 3.14 * r * r; }

    public static void main(String[] args) {
        System.out.println("Square   : " + area(5));
        System.out.println("Rectangle: " + area(4, 6));
        System.out.println("Circle   : " + area(3.0));
    }
}""",
      expectedOutput = "Square   : 25\nRectangle: 24\nCircle   : 28.26",
      lineByLineExplanation = listOf(
        JavaLineExplanation("area(5), area(4, 6), area(3.0)", "Compiler dispatches each call to its matching parameter signature.")
      ),
      realWorldApplications = listOf("Math.max, Arrays.sort, PrintStream.println, constructors."),
      commonErrors = listOf("Expecting two methods 'int calc(int x)' and 'double calc(int x)' to overload—they collide!"),
      practiceQuestions = listOf("Contrast Method Overloading vs Overriding.", "Can main() be overloaded?"),
      mcq = JavaLessonMcq(
        question = "Which change creates a valid method overload for: int sum(int a, int b)?",
        options = listOf("double sum(int a, int b)", "int sum(int a, int b, int c)", "private int sum(int x, int y)", "static long sum(int a, int b)"),
        correctIndex = 1,
        explanation = "Overloading requires changing the parameter list (count, types, or order)—not return type or access modifier."
      )
    ),
    JavaLesson(
      id = "java_i_20",
      number = 20,
      level = JavaLevel.INTERMEDIATE,
      sectionTag = "Methods",
      topicName = "Recursion",
      introduction = "Trees, directories, factorials, and divide-and-conquer algorithms naturally solve themselves via self-calling methods.",
      definition = "Recursion occurs when a method solves a problem by breaking it into smaller subproblems and calling itself until reaching a terminating Base Case.",
      detailedExplanation = "Every recursive method needs two mandatory parts: 1) Base Case (stops recursion immediately) and 2) Recursive Step moving closer to the base case. Missing or unreachable base cases exhaust the JVM Call Stack and throw StackOverflowError.",
      importantPoints = listOf(
        "Must have a Base Case + shrinking recursive step.",
        "Unbounded recursion throws StackOverflowError.",
        "Powers Merge Sort, Quick Sort, DFS, and Tree Traversals."
      ),
      syntax = "static long factorial(int n) {\n    if (n <= 1) return 1;\n    return n * factorial(n - 1);\n}",
      exampleSummary = "Compute factorial(5) and Fibonacci(6) recursively.",
      workingProgram = """public class Main {
    static long factorial(int n) {
        if (n <= 1) return 1;
        return n * factorial(n - 1);
    }

    static int fib(int n) {
        if (n <= 1) return n;
        return fib(n - 1) + fib(n - 2);
    }

    public static void main(String[] args) {
        System.out.println("5! = " + factorial(5));
        System.out.println("fib(6) = " + fib(6));
    }
}""",
      expectedOutput = "5! = 120\nfib(6) = 8",
      lineByLineExplanation = listOf(
        JavaLineExplanation("if (n <= 1) return 1;", "Base case stops unwinding when n hits 1.")
      ),
      realWorldApplications = listOf("File tree traversal, JSON/XML parsing, BST search."),
      commonErrors = listOf("Forgetting the base case triggers StackOverflowError."),
      practiceQuestions = listOf("Compute power(base, exp) recursively.", "What runtime error signals infinite recursion?"),
      mcq = JavaLessonMcq(
        question = "Which Error is thrown when recursion has no reachable base case?",
        options = listOf("OutOfMemoryError", "StackOverflowError", "NullPointerException", "ArithmeticException"),
        correctIndex = 1,
        explanation = "Too many nested stack frames exhaust the JVM thread stack, throwing StackOverflowError."
      )
    )
  )
}
