package com.example.data.practice

import com.example.data.PbrainRepository
import com.example.model.CompilerLanguage

enum class OutputMasterDifficulty(val label: String) {
  BEGINNER("Beginner"),
  INTERMEDIATE("Intermediate"),
  ADVANCED("Advanced"),
  EXPERT("Expert")
}

enum class OutputMasterTopic(val label: String) {
  VARIABLES("Variables"),
  OPERATORS("Operators"),
  LOOPS("Loops"),
  CONDITIONS("Conditions"),
  ARRAYS("Arrays"),
  STRINGS("Strings"),
  FUNCTIONS("Functions"),
  RECURSION("Recursion")
}

data class OutputMasterChallenge(
  val id: String,
  val title: String,
  val languageLabel: String,
  val compilerLanguage: CompilerLanguage?,
  val difficulty: OutputMasterDifficulty,
  val topic: OutputMasterTopic,
  val code: String,
  val options: List<String>,
  val correctOptionIndex: Int,
  val expectedOutput: String,
  val explanation: String,
  val isLegacyPreserved: Boolean = false
)

/**
 * Unified Output Master repository preserving ALL 3 existing PbrainRepository.outputChallenges
 * (out1, out2, out3) verbatim and adding verified 4-level challenges spanning all 8 topics:
 * Variables, Operators, Loops, Conditions, Arrays, Strings, Functions, and Recursion.
 */
object OutputMasterData {

  private fun legacyWrappedChallenges(): List<OutputMasterChallenge> {
    return PbrainRepository.outputChallenges.map { item ->
      when (item.id) {
        "out1" -> OutputMasterChallenge(
          id = item.id,
          title = item.title,
          languageLabel = item.language,
          compilerLanguage = CompilerLanguage.PYTHON,
          difficulty = OutputMasterDifficulty.INTERMEDIATE,
          topic = OutputMasterTopic.STRINGS,
          code = item.code,
          options = item.options,
          correctOptionIndex = item.correctOptionIndex,
          expectedOutput = "NIB",
          explanation = item.explanation,
          isLegacyPreserved = true
        )
        "out2" -> OutputMasterChallenge(
          id = item.id,
          title = item.title,
          languageLabel = item.language,
          compilerLanguage = CompilerLanguage.CPP,
          difficulty = OutputMasterDifficulty.ADVANCED,
          topic = OutputMasterTopic.OPERATORS,
          code = "#include <iostream>\nusing namespace std;\nint main() {\n${item.code.prependIndent("    ")}\n    return 0;\n}",
          options = item.options,
          correctOptionIndex = item.correctOptionIndex,
          expectedOutput = "12",
          explanation = item.explanation,
          isLegacyPreserved = true
        )
        "out3" -> OutputMasterChallenge(
          id = item.id,
          title = item.title,
          languageLabel = item.language,
          compilerLanguage = CompilerLanguage.PYTHON,
          difficulty = OutputMasterDifficulty.INTERMEDIATE,
          topic = OutputMasterTopic.FUNCTIONS,
          code = item.code,
          options = item.options,
          correctOptionIndex = item.correctOptionIndex,
          expectedOutput = "25",
          explanation = item.explanation,
          isLegacyPreserved = true
        )
        else -> OutputMasterChallenge(
          id = item.id,
          title = item.title,
          languageLabel = item.language,
          compilerLanguage = CompilerLanguage.fromId(item.language) ?: CompilerLanguage.PYTHON,
          difficulty = OutputMasterDifficulty.BEGINNER,
          topic = OutputMasterTopic.VARIABLES,
          code = item.code,
          options = item.options,
          correctOptionIndex = item.correctOptionIndex,
          expectedOutput = item.options.getOrNull(item.correctOptionIndex).orEmpty(),
          explanation = item.explanation,
          isLegacyPreserved = true
        )
      }
    }
  }

  private val upgradedChallenges: List<OutputMasterChallenge> = listOf(
    OutputMasterChallenge(
      id = "om_c_swap_vars",
      title = "Arithmetic In-Place Swap",
      languageLabel = "C",
      compilerLanguage = CompilerLanguage.C,
      difficulty = OutputMasterDifficulty.BEGINNER,
      topic = OutputMasterTopic.VARIABLES,
      code = """#include <stdio.h>
int main(void) {
    int a = 3, b = 7;
    a = a + b;
    b = a - b;
    a = a - b;
    printf("%d %d\n", a, b);
    return 0;
}""",
      options = listOf("7 3", "3 7", "10 3", "7 10"),
      correctOptionIndex = 0,
      expectedOutput = "7 3",
      explanation = "`a` becomes `10`, `b` becomes `10 - 7 = 3`, then `a` becomes `10 - 3 = 7`, swapping the two variables without a temporary."
    ),
    OutputMasterChallenge(
      id = "om_py_operators",
      title = "Floor Division, Modulo & Power",
      languageLabel = "Python",
      compilerLanguage = CompilerLanguage.PYTHON,
      difficulty = OutputMasterDifficulty.BEGINNER,
      topic = OutputMasterTopic.OPERATORS,
      code = "print(17 // 5, 17 % 5, 2 ** 3)",
      options = listOf("3 2 8", "3.4 2 8", "3 2 6", "4 2 8"),
      correctOptionIndex = 0,
      expectedOutput = "3 2 8",
      explanation = "`17 // 5` floors to `3`, `17 % 5` gives remainder `2`, and `2 ** 3` computes `8`."
    ),
    OutputMasterChallenge(
      id = "om_cpp_bitwise_shift",
      title = "Bitwise Left & Right Shift",
      languageLabel = "C++",
      compilerLanguage = CompilerLanguage.CPP,
      difficulty = OutputMasterDifficulty.INTERMEDIATE,
      topic = OutputMasterTopic.OPERATORS,
      code = """#include <iostream>
using namespace std;
int main() {
    int x = 4;
    cout << (x << 2) << " " << (x >> 1) << "\n";
    return 0;
}""",
      options = listOf("16 2", "8 2", "16 1", "6 3"),
      correctOptionIndex = 0,
      expectedOutput = "16 2",
      explanation = "Left-shifting `4` by 2 multiplies by `2^2 = 4` (`16`). Right-shifting by 1 divides by `2` (`2`)."
    ),
    OutputMasterChallenge(
      id = "om_java_ternary",
      title = "Nested Ternary Condition",
      languageLabel = "Java",
      compilerLanguage = CompilerLanguage.JAVA,
      difficulty = OutputMasterDifficulty.BEGINNER,
      topic = OutputMasterTopic.CONDITIONS,
      code = """public class Main {
    public static void main(String[] args) {
        int n = 15;
        System.out.println(n % 3 == 0 ? (n % 5 == 0 ? "FizzBuzz" : "Fizz") : "Other");
    }
}""",
      options = listOf("FizzBuzz", "Fizz", "Buzz", "Other"),
      correctOptionIndex = 0,
      expectedOutput = "FizzBuzz",
      explanation = "15 is divisible by 3 (enters inner ternary) and also divisible by 5, so it prints `FizzBuzz`."
    ),
    OutputMasterChallenge(
      id = "om_py_loop_continue",
      title = "Range Step & Continue Skip",
      languageLabel = "Python",
      compilerLanguage = CompilerLanguage.PYTHON,
      difficulty = OutputMasterDifficulty.INTERMEDIATE,
      topic = OutputMasterTopic.LOOPS,
      code = """total = 0
for i in range(1, 10, 2):
    if i == 5:
        continue
    total += i
print(total)""",
      options = listOf("20", "25", "15", "16"),
      correctOptionIndex = 0,
      expectedOutput = "20",
      explanation = "`range(1, 10, 2)` yields `1, 3, 5, 7, 9`. Skipping `5` leaves `1 + 3 + 7 + 9 = 20`."
    ),
    OutputMasterChallenge(
      id = "om_r_loop_squares",
      title = "R For-Loop Sum of Squares",
      languageLabel = "R",
      compilerLanguage = CompilerLanguage.R,
      difficulty = OutputMasterDifficulty.BEGINNER,
      topic = OutputMasterTopic.LOOPS,
      code = """s <- 0
for (i in 1:4) {
    s <- s + i * i
}
cat(s, "\n", sep="")""",
      options = listOf("30", "10", "20", "16"),
      correctOptionIndex = 0,
      expectedOutput = "30",
      explanation = "`1^2 + 2^2 + 3^2 + 4^2 = 1 + 4 + 9 + 16 = 30`."
    ),
    OutputMasterChallenge(
      id = "om_js_filter_map",
      title = "Array Filter & Map Pipeline",
      languageLabel = "JavaScript",
      compilerLanguage = CompilerLanguage.JAVASCRIPT,
      difficulty = OutputMasterDifficulty.INTERMEDIATE,
      topic = OutputMasterTopic.ARRAYS,
      code = """const a = [1, 2, 3, 4];
const r = a.filter(x => x % 2 === 1).map(x => x * 10);
console.log(r.join("-"));""",
      options = listOf("10-30", "20-40", "10-20-30-40", "1-3"),
      correctOptionIndex = 0,
      expectedOutput = "10-30",
      explanation = "`filter` keeps odd elements `[1, 3]`, `map` scales them to `[10, 30]`, and `join('-')` prints `10-30`."
    ),
    OutputMasterChallenge(
      id = "om_c_pointer_array",
      title = "Pointer Arithmetic on Array",
      languageLabel = "C",
      compilerLanguage = CompilerLanguage.C,
      difficulty = OutputMasterDifficulty.ADVANCED,
      topic = OutputMasterTopic.ARRAYS,
      code = """#include <stdio.h>
int main(void) {
    int a[] = {10, 20, 30, 40};
    int *p = a + 1;
    printf("%d %d\n", *p, *(p + 2));
    return 0;
}""",
      options = listOf("20 40", "10 30", "20 30", "10 40"),
      correctOptionIndex = 0,
      expectedOutput = "20 40",
      explanation = "`p = a + 1` points to `a[1]` (`20`), and `p + 2` points to `a[3]` (`40`)."
    ),
    OutputMasterChallenge(
      id = "om_java_substring",
      title = "Substring Bounds & Uppercase",
      languageLabel = "Java",
      compilerLanguage = CompilerLanguage.JAVA,
      difficulty = OutputMasterDifficulty.INTERMEDIATE,
      topic = OutputMasterTopic.STRINGS,
      code = """public class Main {
    public static void main(String[] args) {
        String s = "PBrain";
        System.out.println(s.substring(1, 4).toUpperCase());
    }
}""",
      options = listOf("BRA", "BRAIN", "PBR", "RAI"),
      correctOptionIndex = 0,
      expectedOutput = "BRA",
      explanation = "`substring(1, 4)` uses inclusive start index 1 (`B`) and exclusive end index 4 (`i`), yielding `Bra`, uppercased to `BRA`."
    ),
    OutputMasterChallenge(
      id = "om_bash_str_len",
      title = "Bash String Length Expansion",
      languageLabel = "Bash",
      compilerLanguage = CompilerLanguage.BASH,
      difficulty = OutputMasterDifficulty.BEGINNER,
      topic = OutputMasterTopic.STRINGS,
      code = "word=\"coding\"\necho \"\${#word}\"",
      options = listOf("6", "5", "coding", "7"),
      correctOptionIndex = 0,
      expectedOutput = "6",
      explanation = "Parameter expansion `\${#word}` evaluates to the character count of `coding`, which is `6`."
    ),
    OutputMasterChallenge(
      id = "om_py_default_kwargs",
      title = "Default & Keyword Arguments",
      languageLabel = "Python",
      compilerLanguage = CompilerLanguage.PYTHON,
      difficulty = OutputMasterDifficulty.ADVANCED,
      topic = OutputMasterTopic.FUNCTIONS,
      code = """def scale(x, factor=2, offset=1):
    return x * factor + offset
print(scale(4, offset=3))""",
      options = listOf("11", "9", "14", "15"),
      correctOptionIndex = 0,
      expectedOutput = "11",
      explanation = "`x = 4`, `factor` keeps default `2`, and `offset` is overridden to `3`: `4 * 2 + 3 = 11`."
    ),
    OutputMasterChallenge(
      id = "om_js_closure_counter",
      title = "Lexical Closure State",
      languageLabel = "JavaScript",
      compilerLanguage = CompilerLanguage.JAVASCRIPT,
      difficulty = OutputMasterDifficulty.ADVANCED,
      topic = OutputMasterTopic.FUNCTIONS,
      code = """function makeCounter(start) {
  let n = start;
  return () => ++n;
}
const c = makeCounter(5);
console.log(c(), c());""",
      options = listOf("6 7", "5 6", "6 6", "5 7"),
      correctOptionIndex = 0,
      expectedOutput = "6 7",
      explanation = "Pre-increment `++n` increments the closed-over variable before returning, producing `6` then `7`."
    ),
    OutputMasterChallenge(
      id = "om_r_lexical_scope",
      title = "R Function Local Scope",
      languageLabel = "R",
      compilerLanguage = CompilerLanguage.R,
      difficulty = OutputMasterDifficulty.ADVANCED,
      topic = OutputMasterTopic.VARIABLES,
      code = """x <- 10
f <- function() {
    x <- 25
    return(x)
}
cat(f(), x, "\n", sep=" ")""",
      options = listOf("25 10", "25 25", "10 10", "10 25"),
      correctOptionIndex = 0,
      expectedOutput = "25 10",
      explanation = "`<-` inside `f()` creates a local binding; global `x` stays `10`, printing `25 10`."
    ),
    OutputMasterChallenge(
      id = "om_py_fib_recursion",
      title = "Recursive Fibonacci Tree",
      languageLabel = "Python",
      compilerLanguage = CompilerLanguage.PYTHON,
      difficulty = OutputMasterDifficulty.EXPERT,
      topic = OutputMasterTopic.RECURSION,
      code = """def fib(n):
    if n <= 1:
        return n
    return fib(n - 1) + fib(n - 2)
print(fib(6))""",
      options = listOf("8", "5", "13", "6"),
      correctOptionIndex = 0,
      expectedOutput = "8",
      explanation = "Sequence `0, 1, 1, 2, 3, 5, 8` gives `fib(6) = 8`."
    ),
    OutputMasterChallenge(
      id = "om_cpp_rec_digits",
      title = "Recursive Digit Sum",
      languageLabel = "C++",
      compilerLanguage = CompilerLanguage.CPP,
      difficulty = OutputMasterDifficulty.EXPERT,
      topic = OutputMasterTopic.RECURSION,
      code = """#include <iostream>
using namespace std;
int sumDigits(int n) {
    return n == 0 ? 0 : (n % 10) + sumDigits(n / 10);
}
int main() {
    cout << sumDigits(4092) << "\n";
    return 0;
}""",
      options = listOf("15", "13", "11", "4092"),
      correctOptionIndex = 0,
      expectedOutput = "15",
      explanation = "Recursively adds `2 + 9 + 0 + 4 = 15`."
    ),
    OutputMasterChallenge(
      id = "om_c_brian_kernighan",
      title = "Kernighan Set-Bit Counter",
      languageLabel = "C",
      compilerLanguage = CompilerLanguage.C,
      difficulty = OutputMasterDifficulty.EXPERT,
      topic = OutputMasterTopic.OPERATORS,
      code = """#include <stdio.h>
int main(void) {
    unsigned int x = 13;
    int cnt = 0;
    while (x) {
        x &= (x - 1);
        cnt++;
    }
    printf("%d\n", cnt);
    return 0;
}""",
      options = listOf("3", "4", "2", "5"),
      correctOptionIndex = 0,
      expectedOutput = "3",
      explanation = "Binary `13` is `1101`, which has three `1`-bits. Each `x &= (x - 1)` clears the lowest set bit."
    ),
    OutputMasterChallenge(
      id = "om_sql_case_cond",
      title = "SQL CASE Expression Branch",
      languageLabel = "SQL",
      compilerLanguage = null,
      difficulty = OutputMasterDifficulty.INTERMEDIATE,
      topic = OutputMasterTopic.CONDITIONS,
      code = "SELECT CASE WHEN 75 >= 80 THEN 'A' WHEN 75 >= 60 THEN 'B' ELSE 'C' END;",
      options = listOf("B", "A", "C", "NULL"),
      correctOptionIndex = 0,
      expectedOutput = "B",
      explanation = "The first condition (`75 >= 80`) is false; the second (`75 >= 60`) matches and returns `'B'`."
    ),
    OutputMasterChallenge(
      id = "om_html_css_spec",
      title = "CSS Specificity Cascade",
      languageLabel = "HTML & CSS",
      compilerLanguage = null,
      difficulty = OutputMasterDifficulty.INTERMEDIATE,
      topic = OutputMasterTopic.CONDITIONS,
      code = """/* <p id="msg" class="note">Hi</p> */
#msg { color: blue; }
.note { color: red; }
p.note { color: green; }""",
      options = listOf("blue", "red", "green", "black"),
      correctOptionIndex = 0,
      expectedOutput = "blue",
      explanation = "ID selector `#msg` has specificity `(1,0,0)`, beating both `.note` `(0,1,0)` and `p.note` `(0,1,1)`."
    )
  )

  val allChallenges: List<OutputMasterChallenge> by lazy {
    legacyWrappedChallenges() + upgradedChallenges
  }

  val languages: List<String> by lazy {
    listOf("All") + allChallenges.map { it.languageLabel }.distinct().sorted()
  }

  fun filter(
    languageLabel: String = "All",
    difficulty: OutputMasterDifficulty? = null,
    topic: OutputMasterTopic? = null,
    searchQuery: String = ""
  ): List<OutputMasterChallenge> {
    val q = searchQuery.trim().lowercase()
    return allChallenges.filter { c ->
      val langOk = languageLabel == "All" || c.languageLabel.equals(languageLabel, ignoreCase = true)
      val diffOk = difficulty == null || c.difficulty == difficulty
      val topicOk = topic == null || c.topic == topic
      val searchOk = q.isEmpty() ||
        c.title.lowercase().contains(q) ||
        c.languageLabel.lowercase().contains(q) ||
        c.topic.label.lowercase().contains(q) ||
        c.code.lowercase().contains(q)
      langOk && diffOk && topicOk && searchOk
    }
  }
}
