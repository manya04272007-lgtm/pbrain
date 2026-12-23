package com.example.data.practice

import com.example.data.PbrainRepository
import com.example.model.CompilerLanguage

enum class BugHunterDifficulty(val label: String) {
  BEGINNER("Beginner"),
  INTERMEDIATE("Intermediate"),
  ADVANCED("Advanced"),
  EXPERT("Expert")
}

enum class BugHunterMode(val label: String) {
  IDENTIFY_BUG("Find the Bug"),
  FIX_THE_CODE("Fix the Code")
}

data class BugHunterTestCase(
  val label: String,
  val stdin: String = "",
  val expectedOutput: String
)

data class BugHunterChallenge(
  val id: String,
  val title: String,
  val languageLabel: String,
  val compilerLanguage: CompilerLanguage?,
  val difficulty: BugHunterDifficulty,
  val topic: String,
  val bugSummary: String,
  val buggyCode: String,
  val fixedCode: String,
  val options: List<String>,
  val correctOptionIndex: Int,
  val hints: List<String>,
  val explanation: String,
  val testCases: List<BugHunterTestCase> = emptyList(),
  val isLegacyPreserved: Boolean = false
)

/**
 * Unified Bug Hunter repository that preserves ALL 3 existing PbrainRepository.bugChallenges
 * (bug1, bug2, bug3) verbatim and adds verified 4-level debugging & Fix-the-Code challenges
 * across C, C++, Java, Python, R, JavaScript, HTML/CSS, SQL, Bash, and DSA.
 */
object BugHunterData {

  private fun legacyWrappedChallenges(): List<BugHunterChallenge> {
    val legacy = PbrainRepository.bugChallenges
    return legacy.map { item ->
      when (item.id) {
        "bug1" -> BugHunterChallenge(
          id = item.id,
          title = item.title,
          languageLabel = item.language,
          compilerLanguage = CompilerLanguage.C,
          difficulty = BugHunterDifficulty.BEGINNER,
          topic = "Arrays & Loops",
          bugSummary = "Loop reads one slot past the end of a 5-element array.",
          buggyCode = """#include <stdio.h>
int main(void) {
    int sum = 0;
    int arr[5] = {10, 20, 30, 40, 50};
    for (int i = 0; i <= 5; i++) {
        sum += arr[i];
    }
    printf("%d\n", sum);
    return 0;
}""",
          fixedCode = """#include <stdio.h>
int main(void) {
    int sum = 0;
    int arr[5] = {10, 20, 30, 40, 50};
    for (int i = 0; i < 5; i++) {
        sum += arr[i];
    }
    printf("%d\n", sum);
    return 0;
}""",
          options = item.options,
          correctOptionIndex = item.correctOptionIndex,
          hints = listOf(
            "Valid indices for a 5-element C array are 0, 1, 2, 3, and 4.",
            "Replace `i <= 5` with `i < 5`."
          ),
          explanation = item.explanation,
          testCases = listOf(BugHunterTestCase("Sum of {10,20,30,40,50}", "", "150")),
          isLegacyPreserved = true
        )
        "bug2" -> BugHunterChallenge(
          id = item.id,
          title = item.title,
          languageLabel = item.language,
          compilerLanguage = CompilerLanguage.PYTHON,
          difficulty = BugHunterDifficulty.INTERMEDIATE,
          topic = "Functions & Default Args",
          bugSummary = "Mutable default list leaks values between consecutive calls.",
          buggyCode = """def add_item(item, bucket=[]):
    bucket.append(item)
    return bucket

print(add_item("a"))
print(add_item("b"))""",
          fixedCode = """def add_item(item, bucket=None):
    if bucket is None:
        bucket = []
    bucket.append(item)
    return bucket

print(add_item("a"))
print(add_item("b"))""",
          options = item.options,
          correctOptionIndex = item.correctOptionIndex,
          hints = listOf(
            "Python evaluates default parameter expressions once when `def` runs.",
            "Use `bucket=None` and initialize `bucket = []` inside the function body."
          ),
          explanation = item.explanation,
          testCases = listOf(BugHunterTestCase("Two independent calls", "", "['a']\n['b']")),
          isLegacyPreserved = true
        )
        "bug3" -> BugHunterChallenge(
          id = item.id,
          title = item.title,
          languageLabel = item.language,
          compilerLanguage = CompilerLanguage.JAVA,
          difficulty = BugHunterDifficulty.BEGINNER,
          topic = "Strings & Equality",
          bugSummary = "Compares object references instead of string characters.",
          buggyCode = """public class Main {
    public static void main(String[] args) {
        String a = new String("PBrain");
        String b = new String("PBrain");
        if (a == b) {
            System.out.println("Equal");
        } else {
            System.out.println("Not Equal");
        }
    }
}""",
          fixedCode = """public class Main {
    public static void main(String[] args) {
        String a = new String("PBrain");
        String b = new String("PBrain");
        if (a.equals(b)) {
            System.out.println("Equal");
        } else {
            System.out.println("Not Equal");
        }
    }
}""",
          options = item.options,
          correctOptionIndex = item.correctOptionIndex,
          hints = listOf(
            "Using `new String(...)` creates two separate heap objects.",
            "Use `a.equals(b)` to compare string contents."
          ),
          explanation = item.explanation,
          testCases = listOf(BugHunterTestCase("Compare equal text", "", "Equal")),
          isLegacyPreserved = true
        )
        else -> BugHunterChallenge(
          id = item.id,
          title = item.title,
          languageLabel = item.language,
          compilerLanguage = CompilerLanguage.fromId(item.language) ?: CompilerLanguage.PYTHON,
          difficulty = BugHunterDifficulty.BEGINNER,
          topic = "Debugging",
          bugSummary = "Inspect the snippet and select the verified fix.",
          buggyCode = item.buggyCode,
          fixedCode = item.buggyCode,
          options = item.options,
          correctOptionIndex = item.correctOptionIndex,
          hints = listOf("Read each line carefully for boundary or type issues."),
          explanation = item.explanation,
          isLegacyPreserved = true
        )
      }
    }
  }

  private val upgradedChallenges: List<BugHunterChallenge> = listOf(
    BugHunterChallenge(
      id = "bug_c_macro",
      title = "Macro Precedence Trap",
      languageLabel = "C",
      compilerLanguage = CompilerLanguage.C,
      difficulty = BugHunterDifficulty.INTERMEDIATE,
      topic = "Preprocessor Macros",
      bugSummary = "Missing parentheses cause SQR(1 + 2) to evaluate to 5 instead of 9.",
      buggyCode = """#include <stdio.h>
#define SQR(x) (x * x)
int main(void) {
    printf("%d\n", SQR(1 + 2));
    return 0;
}""",
      fixedCode = """#include <stdio.h>
#define SQR(x) ((x) * (x))
int main(void) {
    printf("%d\n", SQR(1 + 2));
    return 0;
}""",
      options = listOf(
        "Wrap every parameter occurrence in parentheses: `((x) * (x))`",
        "Remove the outer parentheses",
        "Use `%f` in printf",
        "Declare `x` as `int` inside `#define`"
      ),
      correctOptionIndex = 0,
      hints = listOf(
        "Text substitution turns `SQR(1 + 2)` into `(1 + 2 * 1 + 2)`.",
        "Change `#define SQR(x) (x * x)` to `#define SQR(x) ((x) * (x))`."
      ),
      explanation = "C macros perform blind textual substitution. Wrapping each parameter in parentheses preserves operator precedence so `(1 + 2) * (1 + 2) = 9`.",
      testCases = listOf(BugHunterTestCase("SQR(1 + 2)", "", "9"))
    ),
    BugHunterChallenge(
      id = "bug_c_int_div",
      title = "Integer Division Loss",
      languageLabel = "C",
      compilerLanguage = CompilerLanguage.C,
      difficulty = BugHunterDifficulty.ADVANCED,
      topic = "Types & Casting",
      bugSummary = "Average of two ints loses the decimal fraction before assignment.",
      buggyCode = """#include <stdio.h>
int main(void) {
    int a = 5, b = 2;
    double avg = (a + b) / 2;
    printf("%.1f\n", avg);
    return 0;
}""",
      fixedCode = """#include <stdio.h>
int main(void) {
    int a = 5, b = 2;
    double avg = (a + b) / 2.0;
    printf("%.1f\n", avg);
    return 0;
}""",
      options = listOf(
        "Divide by `2.0` (or cast `(double)(a + b)`) for floating-point division",
        "Change `avg` to `int`",
        "Use `%d` instead of `%.1f`",
        "Multiply by `2` first"
      ),
      correctOptionIndex = 0,
      hints = listOf(
        "`(a + b)` is `int` and `2` is `int`, so `7 / 2` truncates to `3`.",
        "Use `2.0` as the divisor."
      ),
      explanation = "In C, integer / integer always truncates toward zero before converting to `double`. Dividing by `2.0` promotes the operation to floating point, yielding `3.5`.",
      testCases = listOf(BugHunterTestCase("Average of 5 and 2", "", "3.5"))
    ),
    BugHunterChallenge(
      id = "bug_cpp_swap",
      title = "Pass-by-Value Swap Failure",
      languageLabel = "C++",
      compilerLanguage = CompilerLanguage.CPP,
      difficulty = BugHunterDifficulty.BEGINNER,
      topic = "References",
      bugSummary = "swapNums modifies local copies instead of caller variables.",
      buggyCode = """#include <iostream>
using namespace std;

void swapNums(int a, int b) {
    int t = a; a = b; b = t;
}

int main() {
    int x = 3, y = 7;
    swapNums(x, y);
    cout << x << " " << y << "\n";
    return 0;
}""",
      fixedCode = """#include <iostream>
using namespace std;

void swapNums(int &a, int &b) {
    int t = a; a = b; b = t;
}

int main() {
    int x = 3, y = 7;
    swapNums(x, y);
    cout << x << " " << y << "\n";
    return 0;
}""",
      options = listOf(
        "Pass parameters by reference: `void swapNums(int &a, int &b)`",
        "Return `a` from `swapNums`",
        "Declare `t` as `static`",
        "Change `int` to `double`"
      ),
      correctOptionIndex = 0,
      hints = listOf(
        "Without `&`, `a` and `b` are independent copies of `x` and `y`.",
        "Add `&` to both parameters in `swapNums`."
      ),
      explanation = "Pass-by-reference (`int &a, int &b`) aliases the caller's variables directly so swapping updates `x` to 7 and `y` to 3.",
      testCases = listOf(BugHunterTestCase("Swap 3 and 7", "", "7 3"))
    ),
    BugHunterChallenge(
      id = "bug_cpp_bsearch",
      title = "Binary Search Loop Exit Bug",
      languageLabel = "C++",
      compilerLanguage = CompilerLanguage.CPP,
      difficulty = BugHunterDifficulty.EXPERT,
      topic = "Algorithms & DSA",
      bugSummary = "Strict `lo < hi` skips checking the final remaining element.",
      buggyCode = """#include <iostream>
#include <vector>
using namespace std;

int bsearch(const vector<int>& a, int target) {
    int lo = 0, hi = (int)a.size() - 1;
    while (lo < hi) {
        int mid = lo + (hi - lo) / 2;
        if (a[mid] == target) return mid;
        if (a[mid] < target) lo = mid + 1;
        else hi = mid - 1;
    }
    return -1;
}

int main() {
    vector<int> nums = {2, 5, 8, 12, 16};
    cout << bsearch(nums, 16) << "\n";
    return 0;
}""",
      fixedCode = """#include <iostream>
#include <vector>
using namespace std;

int bsearch(const vector<int>& a, int target) {
    int lo = 0, hi = (int)a.size() - 1;
    while (lo <= hi) {
        int mid = lo + (hi - lo) / 2;
        if (a[mid] == target) return mid;
        if (a[mid] < target) lo = mid + 1;
        else hi = mid - 1;
    }
    return -1;
}

int main() {
    vector<int> nums = {2, 5, 8, 12, 16};
    cout << bsearch(nums, 16) << "\n";
    return 0;
}""",
      options = listOf(
        "Change `while (lo < hi)` to `while (lo <= hi)`",
        "Initialize `hi = a.size()`",
        "Change `lo = mid + 1` to `lo = mid`",
        "Return `lo` instead of `-1`"
      ),
      correctOptionIndex = 0,
      hints = listOf(
        "When `target` is at index 4, `lo` and `hi` both converge to 4.",
        "With `lo < hi`, the loop exits before inspecting `a[4]`."
      ),
      explanation = "Closed-interval binary search `[lo, hi]` must loop while `lo <= hi`; otherwise a target sitting at the final single-element interval returns `-1`.",
      testCases = listOf(BugHunterTestCase("Target at last index", "", "4"))
    ),
    BugHunterChallenge(
      id = "bug_py_iter_remove",
      title = "Mutating List While Iterating",
      languageLabel = "Python",
      compilerLanguage = CompilerLanguage.PYTHON,
      difficulty = BugHunterDifficulty.ADVANCED,
      topic = "Lists & Iteration",
      bugSummary = "Removing even numbers in-place skips adjacent elements.",
      buggyCode = """nums = [2, 4, 6, 7, 9]
for x in nums:
    if x % 2 == 0:
        nums.remove(x)
print(nums)""",
      fixedCode = """nums = [2, 4, 6, 7, 9]
nums = [x for x in nums if x % 2 != 0]
print(nums)""",
      options = listOf(
        "Build a filtered list with `[x for x in nums if x % 2 != 0]`",
        "Replace `x % 2 == 0` with `x // 2 == 0`",
        "Use `nums.pop(x)` instead of `nums.remove(x)`",
        "Sort `nums` first"
      ),
      correctOptionIndex = 0,
      hints = listOf(
        "Removing index 0 shifts `4` into index 0 while the iterator advances to index 1 (`6`).",
        "Create a new list using a list comprehension keeping only odd numbers."
      ),
      explanation = "Mutating a Python list during forward iteration skips elements after each deletion. A list comprehension safely filters to `[7, 9]`.",
      testCases = listOf(BugHunterTestCase("Keep only odd numbers", "", "[7, 9]"))
    ),
    BugHunterChallenge(
      id = "bug_py_late_binding",
      title = "Closure Late-Binding Trap",
      languageLabel = "Python",
      compilerLanguage = CompilerLanguage.PYTHON,
      difficulty = BugHunterDifficulty.EXPERT,
      topic = "Closures & Lambdas",
      bugSummary = "All generated lambdas capture the final loop value of `i`.",
      buggyCode = """funcs = [lambda x: x + i for i in range(3)]
print([f(10) for f in funcs])""",
      fixedCode = """funcs = [lambda x, i=i: x + i for i in range(3)]
print([f(10) for f in funcs])""",
      options = listOf(
        "Capture the current value using a default argument: `lambda x, i=i: x + i`",
        "Use `range(1, 3)`",
        "Replace list comprehension with a tuple",
        "Add `global i`"
      ),
      correctOptionIndex = 0,
      hints = listOf(
        "All 3 lambdas look up `i` when called, after the loop finished at `i = 2`.",
        "Bind `i` eagerly with `i=i` in the lambda parameter list."
      ),
      explanation = "Python closures are late-binding: variables are looked up at call time. Binding `i=i` as a default argument snapshots each iteration's value so output is `[10, 11, 12]`.",
      testCases = listOf(BugHunterTestCase("Apply closures to 10", "", "[10, 11, 12]"))
    ),
    BugHunterChallenge(
      id = "bug_java_int_div",
      title = "Integer Division Truncation",
      languageLabel = "Java",
      compilerLanguage = CompilerLanguage.JAVA,
      difficulty = BugHunterDifficulty.INTERMEDIATE,
      topic = "Numeric Types",
      bugSummary = "`3 / 4` evaluates to `0` before multiplying by `100.0`.",
      buggyCode = """public class Main {
    public static void main(String[] args) {
        double pct = 3 / 4 * 100.0;
        System.out.println(pct);
    }
}""",
      fixedCode = """public class Main {
    public static void main(String[] args) {
        double pct = 3.0 / 4 * 100.0;
        System.out.println(pct);
    }
}""",
      options = listOf(
        "Use floating-point literal `3.0 / 4 * 100.0`",
        "Change `double` to `float`",
        "Wrap `100.0` in parentheses",
        "Use `Math.floor(3 / 4)`"
      ),
      correctOptionIndex = 0,
      hints = listOf(
        "`/` and `*` associate left-to-right, so `3 / 4` runs first as integer division.",
        "Make at least one operand of `3 / 4` a `double` (`3.0`)."
      ),
      explanation = "In Java, `3 / 4` yields integer `0`, making `0 * 100.0 == 0.0`. Using `3.0 / 4` yields `0.75 * 100.0 == 75.0`.",
      testCases = listOf(BugHunterTestCase("Percentage 3/4", "", "75.0"))
    ),
    BugHunterChallenge(
      id = "bug_js_sort",
      title = "JavaScript Numeric Sort Bug",
      languageLabel = "JavaScript",
      compilerLanguage = CompilerLanguage.JAVASCRIPT,
      difficulty = BugHunterDifficulty.INTERMEDIATE,
      topic = "Arrays & Sorting",
      bugSummary = "Default `sort()` orders numbers lexicographically (`10` before `2`).",
      buggyCode = """const nums = [10, 2, 30, 5];
nums.sort();
console.log(nums.join(","));""",
      fixedCode = """const nums = [10, 2, 30, 5];
nums.sort((a, b) => a - b);
console.log(nums.join(","));""",
      options = listOf(
        "Pass numeric comparator: `nums.sort((a, b) => a - b)`",
        "Call `nums.reverse()` after `sort()`",
        "Convert numbers to strings first",
        "Use `nums.sort(true)`"
      ),
      correctOptionIndex = 0,
      hints = listOf(
        "Without a comparator, `Array.prototype.sort` converts items to strings.",
        "Provide `(a, b) => a - b` to sort ascending numerically."
      ),
      explanation = "Default JavaScript `sort()` compares UTF-16 code units, giving `10,2,30,5`. A comparator `(a, b) => a - b` produces `2,5,10,30`.",
      testCases = listOf(BugHunterTestCase("Numeric ascending order", "", "2,5,10,30"))
    ),
    BugHunterChallenge(
      id = "bug_r_modulo",
      title = "R Modulo Operator Bug",
      languageLabel = "R",
      compilerLanguage = CompilerLanguage.R,
      difficulty = BugHunterDifficulty.BEGINNER,
      topic = "Operators",
      bugSummary = "Uses `%` instead of R's `%%` remainder operator.",
      buggyCode = """x <- 17
cat(x % 5, "\n", sep="")""",
      fixedCode = """x <- 17
cat(x %% 5, "\n", sep="")""",
      options = listOf(
        "Use `%%` for modulo in R (`x %% 5`)",
        "Use `mod(x, 5)`",
        "Change `<-` to `==`",
        "Replace `cat` with `paste`"
      ),
      correctOptionIndex = 0,
      hints = listOf(
        "In R, `%` alone is invalid syntax for modulo.",
        "R's remainder operator is `%%`."
      ),
      explanation = "R reserves `%...%` for special infix operators; remainder is `%%`, so `17 %% 5` evaluates to `2`.",
      testCases = listOf(BugHunterTestCase("17 mod 5", "", "2"))
    ),
    BugHunterChallenge(
      id = "bug_sql_null",
      title = "SQL NULL Equality Bug",
      languageLabel = "SQL",
      compilerLanguage = null,
      difficulty = BugHunterDifficulty.INTERMEDIATE,
      topic = "NULL Semantics",
      bugSummary = "`= NULL` evaluates to UNKNOWN and returns zero rows.",
      buggyCode = """CREATE TABLE users (id INT, name TEXT, email TEXT);
INSERT INTO users VALUES (1, 'Asha', NULL), (2, 'Rohan', 'r@pbrain.dev');
SELECT name FROM users WHERE email = NULL;""",
      fixedCode = """CREATE TABLE users (id INT, name TEXT, email TEXT);
INSERT INTO users VALUES (1, 'Asha', NULL), (2, 'Rohan', 'r@pbrain.dev');
SELECT name FROM users WHERE email IS NULL;""",
      options = listOf(
        "Replace `email = NULL` with `email IS NULL`",
        "Use `email == NULL`",
        "Quote `'NULL'` as text",
        "Add `GROUP BY name`"
      ),
      correctOptionIndex = 0,
      hints = listOf(
        "In SQL three-valued logic, comparing anything to NULL with `=` yields UNKNOWN.",
        "Use `IS NULL` to match missing values."
      ),
      explanation = "SQL requires `IS NULL` / `IS NOT NULL` because `NULL = NULL` is never TRUE. With `IS NULL`, the query returns `Asha`.",
      testCases = emptyList()
    ),
    BugHunterChallenge(
      id = "bug_bash_spacing",
      title = "Bash Variable Assignment Space",
      languageLabel = "Bash",
      compilerLanguage = CompilerLanguage.BASH,
      difficulty = BugHunterDifficulty.BEGINNER,
      topic = "Shell Syntax",
      bugSummary = "Spaces around `=` cause Bash to treat the variable name as a command.",
      buggyCode = "name = \"PBrain\"\necho \"Hello \$name\"",
      fixedCode = "name=\"PBrain\"\necho \"Hello \$name\"",
      options = listOf(
        "Remove spaces around `=`: `name=\"PBrain\"`",
        "Add `\$` on the left side: `\$name = \"PBrain\"`",
        "Use `let name = \"PBrain\"`",
        "Wrap the entire line in brackets"
      ),
      correctOptionIndex = 0,
      hints = listOf(
        "In POSIX shell and Bash, `name = val` tries to execute a program named `name`.",
        "Remove the spaces on both sides of `=`."
      ),
      explanation = "Bash assignments must have no whitespace around `=`. Removing the spaces sets `name` to `PBrain` and prints `Hello PBrain`.",
      testCases = listOf(BugHunterTestCase("Print greeting", "", "Hello PBrain"))
    ),
    BugHunterChallenge(
      id = "bug_html_label",
      title = "HTML Missing Attribute & Closing Tag",
      languageLabel = "HTML & CSS",
      compilerLanguage = null,
      difficulty = BugHunterDifficulty.ADVANCED,
      topic = "Semantic Markup",
      bugSummary = "Broken button tag prevents accessible labeling and proper closing.",
      buggyCode = """<div class="card">
  <h2>PBrain</h2>
  <button onclick="run()>Start<button>
</div>""",
      fixedCode = """<div class="card">
  <h2>PBrain</h2>
  <button onclick="run()">Start</button>
</div>""",
      options = listOf(
        "Close the `onclick` attribute quote and use `</button>`",
        "Change `<div>` to `<span>`",
        "Remove `<h2>` tag",
        "Rename `class` to `href`"
      ),
      correctOptionIndex = 0,
      hints = listOf(
        "Look closely at the quotes inside `onclick=`.",
        "The closing tag is missing its forward slash `/`."
      ),
      explanation = "Unclosed quotes swallow the rest of the tag, and `<button>` without `</button>` nests a second button inside the first.",
      testCases = emptyList()
    )
  )

  val allChallenges: List<BugHunterChallenge> by lazy {
    legacyWrappedChallenges() + upgradedChallenges
  }

  val languages: List<String> by lazy {
    listOf("All") + allChallenges.map { it.languageLabel }.distinct().sorted()
  }

  fun filter(
    languageLabel: String = "All",
    difficulty: BugHunterDifficulty? = null,
    searchQuery: String = ""
  ): List<BugHunterChallenge> {
    val q = searchQuery.trim().lowercase()
    return allChallenges.filter { c ->
      val langOk = languageLabel == "All" || c.languageLabel.equals(languageLabel, ignoreCase = true)
      val diffOk = difficulty == null || c.difficulty == difficulty
      val searchOk = q.isEmpty() ||
        c.title.lowercase().contains(q) ||
        c.topic.lowercase().contains(q) ||
        c.languageLabel.lowercase().contains(q) ||
        c.bugSummary.lowercase().contains(q)
      langOk && diffOk && searchOk
    }
  }
}
