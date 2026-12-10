package com.example.data

import com.example.model.JavaPracticeDifficulty
import com.example.model.JavaPracticeProblem
import com.example.model.JavaTestCase

object JavaPracticeProblemsData {
  val practiceProblems: List<JavaPracticeProblem> = listOf(
    JavaPracticeProblem(
      id = "java_prac_01",
      title = "Sum of Two Integers",
      difficulty = JavaPracticeDifficulty.EASY,
      topicTag = "Scanner & Math",
      problemDescription = "Read two space-separated integers A and B from standard input and print their exact sum.",
      inputFormat = "Two integers A and B.",
      outputFormat = "Single integer representing A + B.",
      sampleInput = "15 27",
      sampleOutput = "42",
      starterCode = """import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        long a = sc.nextLong();
        long b = sc.nextLong();
        System.out.println(a + b);
        sc.close();
    }
}""",
      testCases = listOf(
        JavaTestCase("Sample", "15 27", "42"),
        JavaTestCase("Negatives", "-10 25", "15"),
        JavaTestCase("Zeroes", "0 0", "0")
      )
    ),
    JavaPracticeProblem(
      id = "java_prac_02",
      title = "Even or Odd Classifier",
      difficulty = JavaPracticeDifficulty.EASY,
      topicTag = "Conditionals",
      problemDescription = "Given an integer N, print Even if divisible by 2, otherwise print Odd.",
      inputFormat = "Single integer N.",
      outputFormat = "Even or Odd",
      sampleInput = "18",
      sampleOutput = "Even",
      starterCode = """import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        System.out.println(n % 2 == 0 ? "Even" : "Odd");
        sc.close();
    }
}""",
      testCases = listOf(
        JavaTestCase("Even", "18", "Even"),
        JavaTestCase("Odd", "37", "Odd"),
        JavaTestCase("Zero", "0", "Even")
      )
    ),
    JavaPracticeProblem(
      id = "java_prac_03",
      title = "Factorial Calculator",
      difficulty = JavaPracticeDifficulty.EASY,
      topicTag = "Loops",
      problemDescription = "Compute N! for integer N (0 <= N <= 20) as a 64-bit long.",
      inputFormat = "Single integer N.",
      outputFormat = "Single integer N!",
      sampleInput = "5",
      sampleOutput = "120",
      starterCode = """import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        long f = 1;
        for (int i = 2; i <= n; i++) f *= i;
        System.out.println(f);
        sc.close();
    }
}""",
      testCases = listOf(
        JavaTestCase("5!", "5", "120"),
        JavaTestCase("0!", "0", "1"),
        JavaTestCase("10!", "10", "3628800")
      )
    ),
    JavaPracticeProblem(
      id = "java_prac_04",
      title = "Prime Number Check",
      difficulty = JavaPracticeDifficulty.EASY,
      topicTag = "Loops & Math",
      problemDescription = "Read integer N and print PRIME if prime, else NOT PRIME.",
      inputFormat = "Single integer N.",
      outputFormat = "PRIME or NOT PRIME",
      sampleInput = "29",
      sampleOutput = "PRIME",
      starterCode = """import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        boolean prime = n > 1;
        for (int i = 2; i * i <= n; i++) {
            if (n % i == 0) { prime = false; break; }
        }
        System.out.println(prime ? "PRIME" : "NOT PRIME");
        sc.close();
    }
}""",
      testCases = listOf(
        JavaTestCase("Prime 29", "29", "PRIME"),
        JavaTestCase("Composite 15", "15", "NOT PRIME"),
        JavaTestCase("Edge 1", "1", "NOT PRIME")
      )
    ),
    JavaPracticeProblem(
      id = "java_prac_05",
      title = "Palindrome String Verification",
      difficulty = JavaPracticeDifficulty.EASY,
      topicTag = "Strings",
      problemDescription = "Read a word (no spaces) and print YES if palindrome (case-insensitive), otherwise NO.",
      inputFormat = "Single word string S.",
      outputFormat = "YES or NO",
      sampleInput = "Madam",
      sampleOutput = "YES",
      starterCode = """import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String s = sc.next();
        String rev = new StringBuilder(s).reverse().toString();
        System.out.println(s.equalsIgnoreCase(rev) ? "YES" : "NO");
        sc.close();
    }
}""",
      testCases = listOf(
        JavaTestCase("Mixed case", "Madam", "YES"),
        JavaTestCase("Non-palindrome", "Java", "NO"),
        JavaTestCase("Radar", "radar", "YES")
      )
    ),
    JavaPracticeProblem(
      id = "java_prac_06",
      title = "Maximum Element in Array",
      difficulty = JavaPracticeDifficulty.MEDIUM,
      topicTag = "Arrays",
      problemDescription = "Read N followed by N integers and output the maximum value (handles negative numbers properly).",
      inputFormat = "N followed by N space-separated integers.",
      outputFormat = "Maximum integer",
      sampleInput = "5\n-12 -4 -89 -2 -30",
      sampleOutput = "-2",
      starterCode = """import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        int max = sc.nextInt();
        for (int i = 1; i < n; i++) {
            int val = sc.nextInt();
            if (val > max) max = val;
        }
        System.out.println(max);
        sc.close();
    }
}""",
      testCases = listOf(
        JavaTestCase("All negative", "5\n-12 -4 -89 -2 -30", "-2"),
        JavaTestCase("Mixed", "4\n10 55 23 41", "55"),
        JavaTestCase("Single", "1\n99", "99")
      )
    ),
    JavaPracticeProblem(
      id = "java_prac_07",
      title = "Count Vowels in String",
      difficulty = JavaPracticeDifficulty.MEDIUM,
      topicTag = "Strings",
      problemDescription = "Read a full line of text and print the count of English vowels (a, e, i, o, u case-insensitive).",
      inputFormat = "Single line of text.",
      outputFormat = "Integer vowel count",
      sampleInput = "Programming Brain",
      sampleOutput = "5",
      starterCode = """import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String s = sc.nextLine().toLowerCase();
        int count = 0;
        for (char c : s.toCharArray()) {
            if ("aeiou".indexOf(c) >= 0) count++;
        }
        System.out.println(count);
        sc.close();
    }
}""",
      testCases = listOf(
        JavaTestCase("Pbrain", "Programming Brain", "5"),
        JavaTestCase("Uppercase", "JAVA LTS", "2"),
        JavaTestCase("No vowels", "Rhythm", "0")
      )
    ),
    JavaPracticeProblem(
      id = "java_prac_08",
      title = "Second Largest Distinct Integer",
      difficulty = JavaPracticeDifficulty.MEDIUM,
      topicTag = "Arrays",
      problemDescription = "Given N integers (at least 2 distinct values), print the second largest distinct integer.",
      inputFormat = "N followed by N integers.",
      outputFormat = "Second largest distinct integer",
      sampleInput = "5\n10 30 30 20 5",
      sampleOutput = "20",
      starterCode = """import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        int first = Integer.MIN_VALUE, second = Integer.MIN_VALUE;
        for (int i = 0; i < n; i++) {
            int x = sc.nextInt();
            if (x > first) { second = first; first = x; }
            else if (x > second && x != first) second = x;
        }
        System.out.println(second);
        sc.close();
    }
}""",
      testCases = listOf(
        JavaTestCase("With tie max", "5\n10 30 30 20 5", "20"),
        JavaTestCase("Distinct", "4\n100 50 75 25", "75"),
        JavaTestCase("Negatives", "3\n-5 -1 -9", "-5")
      )
    ),
    JavaPracticeProblem(
      id = "java_prac_09",
      title = "Anagram Check",
      difficulty = JavaPracticeDifficulty.MEDIUM,
      topicTag = "Strings & Arrays",
      problemDescription = "Read two lowercase words and print YES if they are anagrams of each other, else NO.",
      inputFormat = "Two whitespace-separated words.",
      outputFormat = "YES or NO",
      sampleInput = "listen silent",
      sampleOutput = "YES",
      starterCode = """import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        char[] a = sc.next().toCharArray();
        char[] b = sc.next().toCharArray();
        Arrays.sort(a);
        Arrays.sort(b);
        System.out.println(Arrays.equals(a, b) ? "YES" : "NO");
        sc.close();
    }
}""",
      testCases = listOf(
        JavaTestCase("Listen/Silent", "listen silent", "YES"),
        JavaTestCase("Different", "java code", "NO"),
        JavaTestCase("Triangle/Integral", "triangle integral", "YES")
      )
    ),
    JavaPracticeProblem(
      id = "java_prac_10",
      title = "Two Sum Sorted Indices (HashMap)",
      difficulty = JavaPracticeDifficulty.HARD,
      topicTag = "Collections & HashMap",
      problemDescription = "Given N, array of N integers, and Target, output 0-based indices i j (i < j) such that nums[i] + nums[j] == Target.",
      inputFormat = "N, N integers, Target.",
      outputFormat = "Two indices separated by a space",
      sampleInput = "4\n2 7 11 15\n9",
      sampleOutput = "0 1",
      starterCode = """import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        int[] a = new int[n];
        for (int i = 0; i < n; i++) a[i] = sc.nextInt();
        int target = sc.nextInt();
        Map<Integer, Integer> seen = new HashMap<>();
        for (int i = 0; i < n; i++) {
            int need = target - a[i];
            if (seen.containsKey(need)) {
                System.out.println(seen.get(need) + " " + i);
                break;
            }
            seen.put(a[i], i);
        }
        sc.close();
    }
}""",
      testCases = listOf(
        JavaTestCase("Front pair", "4\n2 7 11 15\n9", "0 1"),
        JavaTestCase("Middle pair", "4\n3 2 4 8\n6", "1 2"),
        JavaTestCase("Duplicate val", "3\n3 5 3\n6", "0 2")
      )
    ),
    JavaPracticeProblem(
      id = "java_prac_11",
      title = "Balanced Brackets Validator",
      difficulty = JavaPracticeDifficulty.HARD,
      topicTag = "Stack (ArrayDeque)",
      problemDescription = "Given a bracket string containing (), [], {}, print VALID if properly nested and balanced, else INVALID.",
      inputFormat = "Single bracket string.",
      outputFormat = "VALID or INVALID",
      sampleInput = "{[()]}",
      sampleOutput = "VALID",
      starterCode = """import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        String s = sc.next();
        Deque<Character> stack = new ArrayDeque<>();
        boolean ok = true;
        for (char c : s.toCharArray()) {
            if (c == '(') stack.push(')');
            else if (c == '[') stack.push(']');
            else if (c == '{') stack.push('}');
            else if (stack.isEmpty() || stack.pop() != c) { ok = false; break; }
        }
        System.out.println(ok && stack.isEmpty() ? "VALID" : "INVALID");
        sc.close();
    }
}""",
      testCases = listOf(
        JavaTestCase("Nested", "{[()]}", "VALID"),
        JavaTestCase("Mismatched", "{[(])}", "INVALID"),
        JavaTestCase("Unclosed", "((()", "INVALID")
      )
    ),
    JavaPracticeProblem(
      id = "java_prac_12",
      title = "Word Frequency Top Word (Streams/Map)",
      difficulty = JavaPracticeDifficulty.HARD,
      topicTag = "Collections & Streams",
      problemDescription = "Read N lowercase words and output the most frequent word (tie-break alphabetically smallest).",
      inputFormat = "N followed by N words.",
      outputFormat = "Winning word and count formatted as 'word count'",
      sampleInput = "5\njava code java spring java",
      sampleOutput = "java 3",
      starterCode = """import java.util.*;

public class Main {
    public static void main(String[] args) {
        Scanner sc = new Scanner(System.in);
        int n = sc.nextInt();
        Map<String, Integer> freq = new TreeMap<>();
        for (int i = 0; i < n; i++) freq.merge(sc.next(), 1, Integer::sum);
        var best = Collections.max(freq.entrySet(), Map.Entry.comparingByValue());
        System.out.println(best.getKey() + " " + best.getValue());
        sc.close();
    }
}""",
      testCases = listOf(
        JavaTestCase("Clear winner", "5\njava code java spring java", "java 3"),
        JavaTestCase("Tie alphabetical", "4\nboot api api boot", "api 2"),
        JavaTestCase("Single", "1\npbrain", "pbrain 1")
      )
    )
  )
}
