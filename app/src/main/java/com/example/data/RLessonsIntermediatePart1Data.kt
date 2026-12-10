package com.example.data

import com.example.model.RLesson
import com.example.model.RLevel

object RLessonsIntermediatePart1Data {
  val lessons: List<RLesson> = listOf(
    rLesson(
      num = 26,
      level = RLevel.INTERMEDIATE,
      topic = "Conditional Statements",
      intro = "Conditional statements let your R program choose different actions depending on whether conditions evaluate to TRUE or FALSE.",
      def = "Control-flow conditionals in R include `if`, `if-else`, `else if`, nested `if`, `switch()`, and the vectorized `ifelse(cond, yes, no)`.",
      detail = "Single-branch `if ()` checks one scalar condition, while `ifelse(vector_cond, true_val, false_val)` evaluates conditions across an entire vector at once—essential when labeling data frame columns.",
      points = listOf(
        "Use `if (...)` for single control flow decisions.",
        "Use `ifelse(cond, yes, no)` for element-wise vector choices."
      ),
      syntax = """if (cond) { ... }
ifelse(vec > 0, "Pos", "Non-pos")""",
      exSummary = "Classify exam scores dynamically using vectorized ifelse().",
      program = """scores <- c(45, 72, 88, 39)
status <- ifelse(scores >= 50, "Pass", "Fail")
cat("Status:", status, "\n")""",
      output = """Status: Fail Pass Pass Fail""",
      lines = listOf("ifelse(scores >= 50, \"Pass\", \"Fail\")" to "Applies Pass/Fail across every element cleanly."),
      apps = listOf("Feature binning, eligibility filtering, outlier tagging"),
      errors = listOf("Passing a vector inside standard `if (scores >= 50)` throws a condition-length error in modern R 4.x"),
      practice = listOf("Label numbers `c(-2, 0, 5, -8)` as Positive or Non-Positive."),
      mcqQ = "Which conditional function operates element-by-element across an entire vector?",
      mcqOpts = listOf("if-else", "ifelse()", "switch()", "when()"),
      mcqCorrect = 1,
      mcqExpl = "`ifelse(test, yes, no)` evaluates vectorized conditions element-by-element."
    ),
    rLesson(
      num = 27,
      level = RLevel.INTERMEDIATE,
      topic = "if Statement",
      intro = "The `if` statement runs a block of code only when its condition evaluates to TRUE.",
      def = "An `if (condition) { ... }` block executes statements inside curly braces when `condition` is a single logical `TRUE`.",
      detail = "If the condition is `FALSE`, R skips the block completely and moves to the statement right after `}`. Keep conditions returning length-1 booleans.",
      points = listOf(
        "Parentheses around the condition are mandatory.",
        "Curly braces `{}` group multiple statements safely."
      ),
      syntax = """if (condition) {
  # runs only when TRUE
}""",
      exSummary = "Trigger an alert only when server load crosses threshold.",
      program = """cpu_load <- 88
if (cpu_load > 80) {
  cat("Warning: High CPU usage (", cpu_load, "%)\n", sep = "")
}
cat("Health check complete.\n")""",
      output = """Warning: High CPU usage (88%)
Health check complete.""",
      lines = listOf(
        "if (cpu_load > 80)" to "Evaluates 88 > 80 (TRUE), entering the block.",
        "cat(\"Health check complete.\\n\")" to "Always executes after the if block."
      ),
      apps = listOf("Data validation guards, threshold warnings"),
      errors = listOf("Omitting parentheses `if cpu_load > 80` causes a syntax error"),
      practice = listOf("Print a discount message only when `bill >= 500`."),
      mcqQ = "Are parentheses around the `if` condition required in R?",
      mcqOpts = listOf("No, they are optional like Python", "Yes, `if (cond)` is required", "Only for numeric checks", "Only inside functions"),
      mcqCorrect = 1,
      mcqExpl = "R requires parentheses around the condition in `if (cond)`."
    ),
    rLesson(
      num = 28,
      level = RLevel.INTERMEDIATE,
      topic = "if-else Statement",
      intro = "The `if-else` statement provides a clear either-or fork so one of two blocks always runs.",
      def = "`if (cond) { ... } else { ... }` runs the first block when `cond` is `TRUE` and the `else` block when `cond` is `FALSE`.",
      detail = "In R, when writing top-level statements (outside `{}`), `else` MUST appear on the same line right after the closing `}` of `if`. Putting `else` on a new line outside a block causes R to interpret `if` as finished and raise an unexpected `'else'` syntax error!",
      points = listOf(
        "Keep `} else {` on the same line.",
        "In R, `if-else` itself is an expression that can return a value: `res <- if (x > 0) \"Pos\" else \"Neg\"`."
      ),
      syntax = """if (condition) {
  # TRUE branch
} else {
  # FALSE branch
}""",
      exSummary = "Check whether a number is even or odd using if-else.",
      program = """n <- 27
if (n %% 2 == 0) {
  cat(n, "is Even\n")
} else {
  cat(n, "is Odd\n")
}""",
      output = """27 is Odd""",
      lines = listOf(
        "if (n %% 2 == 0)" to "27 %% 2 is 1, so condition is FALSE.",
        "} else {" to "Runs the alternate branch immediately."
      ),
      apps = listOf("Binary classification rules, parity checks, pass/fail logic"),
      errors = listOf("Placing `else` on a new line after `}` in top-level script code"),
      practice = listOf("Assign `status <- if (temp > 30) \"Hot\" else \"Pleasant\"` and print it."),
      mcqQ = "Why should `else` appear on the same line as the closing `}` of `if` in R scripts?",
      mcqOpts = listOf(
        "To improve execution speed",
        "Because R treats a complete `if` line ending in `}` as finished at the newline",
        "Because `else` is a comment keyword",
        "It does not matter anywhere"
      ),
      mcqCorrect = 1,
      mcqExpl = "Top-level R evaluates complete expressions line-by-line, so a dangling `else` on the next line triggers a syntax error."
    ),
    rLesson(
      num = 29,
      level = RLevel.INTERMEDIATE,
      topic = "else-if Ladder",
      intro = "An `else if` ladder evaluates multiple conditions sequentially and executes the first matching branch.",
      def = "Chaining `else if (cond)` blocks lets you handle three or more mutually exclusive outcomes cleanly.",
      detail = "Conditions are tested from top to bottom. As soon as one condition is `TRUE`, its block runs and all remaining branches are skipped. Put the most specific or highest thresholds first.",
      points = listOf(
        "Note two words with space: `else if` (not `elif`).",
        "A trailing `else` acts as a safe fallback default."
      ),
      syntax = """if (c1) { ... } else if (c2) { ... } else { ... }""",
      exSummary = "Assign letter grades from numeric marks using an else-if ladder.",
      program = """marks <- 83
if (marks >= 90) {
  grade <- "A+"
} else if (marks >= 75) {
  grade <- "A"
} else if (marks >= 60) {
  grade <- "B"
} else {
  grade <- "C"
}
cat("Marks:", marks, "-> Grade:", grade, "\n")""",
      output = """Marks: 83 -> Grade: A""",
      lines = listOf(
        "else if (marks >= 75)" to "Matches 83 >= 75 and skips lower branches."
      ),
      apps = listOf("Tax bracket calculators, academic grading, risk tiers"),
      errors = listOf("Writing Python's `elif` instead of `else if` in R"),
      practice = listOf("Classify BMI values into Underweight, Normal, Overweight, and Obese."),
      mcqQ = "What is the exact keyword spelling for multi-branch conditions in R?",
      mcqOpts = listOf("elif", "elsif", "else if", "elseif"),
      mcqCorrect = 2,
      mcqExpl = "R uses `else if` (two separate words)."
    ),
    rLesson(
      num = 30,
      level = RLevel.INTERMEDIATE,
      topic = "Nested if",
      intro = "Nested `if` places one conditional inside another to test multi-step dependent requirements.",
      def = "A nested `if` evaluates an inner condition only after an outer prerequisite condition succeeds.",
      detail = "Nested conditionals keep code clear when inner checks depend on outer checks (for example, verifying an account is active before checking balance). Combine trivial nested checks with `&&` when no outer `else` is needed.",
      points = listOf(
        "Each nested level adds another `{ ... }` block.",
        "Useful when different failure messages apply at each step."
      ),
      syntax = """if (outer_cond) {
  if (inner_cond) { ... } else { ... }
} else { ... }""",
      exSummary = "Verify scholarship eligibility based on GPA and attendance.",
      program = """gpa <- 3.8
attendance <- 82
if (gpa >= 3.5) {
  if (attendance >= 80) {
    cat("Scholarship Approved\n")
  } else {
    cat("High GPA, but attendance too low\n")
  }
} else {
  cat("GPA below requirement\n")
}""",
      output = """Scholarship Approved""",
      lines = listOf(
        "if (gpa >= 3.5)" to "Outer prerequisite succeeds (3.8 >= 3.5).",
        "if (attendance >= 80)" to "Inner requirement succeeds (82 >= 80)."
      ),
      apps = listOf("Multi-factor permissions, loan approval rules"),
      errors = listOf("Misaligning closing curly braces `}` when nesting deeply"),
      practice = listOf("Check login validity: username match first, then password match."),
      mcqQ = "When is a nested `if` preferable to a single `&&` condition?",
      mcqOpts = listOf(
        "Never",
        "When you want separate messages or actions depending on which step failed",
        "Only inside for loops",
        "To make R run faster"
      ),
      mcqCorrect = 1,
      mcqExpl = "Nested `if` lets you tailor distinct actions/messages per validation stage."
    ),
    rLesson(
      num = 31,
      level = RLevel.INTERMEDIATE,
      topic = "switch Statement",
      intro = "The `switch()` function picks one value cleanly based on a matching index or name.",
      def = "`switch(EXPR, case1 = val1, case2 = val2, ...)` dispatches either by integer position or exact character string key.",
      detail = "When `EXPR` is an integer `k`, `switch()` returns the k-th argument after `EXPR`. When `EXPR` is a character string, `switch()` matches the named case and even supports an unnamed final argument as a default fallback!",
      points = listOf(
        "Numeric `switch(2, \"Mon\", \"Tue\", \"Wed\")` returns `\"Tue\"`.",
        "Character `switch(\"add\", add = a+b, sub = a-b, NA)` matches named cases cleanly.",
        "Unlike C/Java, R `switch()` does NOT fall through—no `break` is needed."
      ),
      syntax = """switch(op,
  add = a + b,
  sub = a - b,
  "Unknown"
)""",
      exSummary = "Build a compact calculator operation selector using switch().",
      program = """op <- "mul"
a <- 9; b <- 4
res <- switch(op,
  add = a + b,
  sub = a - b,
  mul = a * b,
  div = a / b,
  NA
)
cat("Operation", op, "=", res, "\n")""",
      output = """Operation mul = 36""",
      lines = listOf(
        "res <- switch(op, ...)" to "Matches named case `mul` and evaluates `a * b`."
      ),
      apps = listOf("Menu dispatchers, dynamic metric selection (mean/median/sd)"),
      errors = listOf("Writing `break` inside R's `switch()`—not needed and triggers loop errors"),
      practice = listOf("Write a `switch()` converting metric names `\"mean\"`, `\"sum\"`, `\"max\"` on `c(3, 6, 9)`."),
      mcqQ = "What does `switch(2, \"Red\", \"Green\", \"Blue\")` return?",
      mcqOpts = listOf("\"Red\"", "\"Green\"", "\"Blue\"", "NULL"),
      mcqCorrect = 1,
      mcqExpl = "Integer expression `2` selects the 2nd choice argument (`\"Green\"`)."
    ),
    rLesson(
      num = 32,
      level = RLevel.INTERMEDIATE,
      topic = "for Loop",
      intro = "A `for` loop repeats a block of code once for each item in a vector or list.",
      def = "`for (var in sequence) { ... }` iterates sequentially across every element of `sequence`.",
      detail = "For large math computations, vectorized R functions are faster than explicit loops; however, `for` loops remain essential for sequential simulations, iterating across files, or updating step-dependent states. Tip: pre-allocate result vectors (`numeric(n)`) before looping instead of growing vectors with `c()` inside the loop.",
      points = listOf(
        "Iterates cleanly over numeric sequences (`1:5`), character vectors, or lists.",
        "Use `seq_along(x)` instead of `1:length(x)` so empty vectors don't loop backwards (`1:0`)."
      ),
      syntax = """for (item in vector) {
  # body
}""",
      exSummary = "Compute squares of numbers 1 through 5 using a for loop.",
      program = """for (i in 1:5) {
  cat(i, "squared =", i^2, "\n")
}""",
      output = """1 squared = 1
2 squared = 4
3 squared = 9
4 squared = 16
5 squared = 25""",
      lines = listOf("for (i in 1:5)" to "Assigns i = 1, 2, 3, 4, 5 across five iterations."),
      apps = listOf("Running cross-validation folds, loading multiple CSV files"),
      errors = listOf("Writing `1:length(x)` when `x` might be empty (`length 0`) loops over `1` and `0`! Use `seq_along(x)`"),
      practice = listOf("Loop over `c(\"R\", \"Python\", \"SQL\")` and print each in uppercase."),
      mcqQ = "Why is `seq_along(v)` safer than `1:length(v)` inside an R `for` loop?",
      mcqOpts = listOf(
        "It sorts v automatically",
        "When v is empty (length 0), seq_along(v) produces an empty vector instead of c(1, 0)",
        "It uses 0-based indexing",
        "No difference exists"
      ),
      mcqCorrect = 1,
      mcqExpl = "`1:0` produces `c(1, 0)` in R, causing unwanted iterations on empty inputs; `seq_along(v)` produces `integer(0)`."
    ),
    rLesson(
      num = 33,
      level = RLevel.INTERMEDIATE,
      topic = "while Loop",
      intro = "A `while` loop repeats as long as a condition remains TRUE.",
      def = "`while (condition) { ... }` checks `condition` before every iteration and stops once `condition` becomes `FALSE`.",
      detail = "Use `while` loops when the exact number of iterations isn't fixed up front—such as converging an iterative approximation or halving a value until it drops below a tolerance. Always update the loop condition variable inside the body to avoid infinite loops.",
      points = listOf(
        "Tests condition BEFORE entering each iteration.",
        "Zero iterations run if the initial condition is already `FALSE`."
      ),
      syntax = """while (condition) {
  # update state
}""",
      exSummary = "Double a quantity until it exceeds 50 using a while loop.",
      program = """val <- 3
step <- 0
while (val <= 50) {
  cat("Step", step, "-> val =", val, "\n")
  val <- val * 2
  step <- step + 1
}""",
      output = """Step 0 -> val = 3
Step 1 -> val = 6
Step 2 -> val = 12
Step 3 -> val = 24
Step 4 -> val = 48""",
      lines = listOf(
        "while (val <= 50)" to "Continues while val is 50 or less.",
        "val <- val * 2" to "Progresses toward loop termination."
      ),
      apps = listOf("Convergence algorithms, retry loops, pagination"),
      errors = listOf("Forgetting to increment or update the condition variable creates an infinite loop"),
      practice = listOf("Sum integers 1, 2, 3... using a `while` loop until total exceeds 100."),
      mcqQ = "When does a `while` loop check its condition?",
      mcqOpts = listOf("After every iteration", "Before every iteration", "Only once", "Randomly"),
      mcqCorrect = 1,
      mcqExpl = "`while` is a pre-test loop: it evaluates its condition before running each pass."
    ),
    rLesson(
      num = 34,
      level = RLevel.INTERMEDIATE,
      topic = "repeat Loop",
      intro = "A `repeat` loop runs indefinitely until an explicit `break` statement terminates it.",
      def = "`repeat { ... }` is R's unconditional do-forever loop, paired with an internal `if (...) break` exit condition.",
      detail = "`repeat` behaves like a post-test (`do-while`) loop when you place the `break` check at the bottom of the block—guaranteeing the loop body runs at least once.",
      points = listOf(
        "No condition header is written on `repeat` itself.",
        "Always include a reachable `if (...) break` inside the body."
      ),
      syntax = """repeat {
  # work
  if (done) break
}""",
      exSummary = "Use repeat with break to count down cleanly.",
      program = """count <- 3
repeat {
  cat("Countdown:", count, "\n")
  count <- count - 1
  if (count == 0) {
    cat("Liftoff!\n")
    break
  }
}""",
      output = """Countdown: 3
Countdown: 2
Countdown: 1
Liftoff!""",
      lines = listOf(
        "repeat {" to "Enters loop unconditionally.",
        "if (count == 0) { ... break }" to "Exits the repeat loop cleanly when count reaches 0."
      ),
      apps = listOf("User prompt validation menus, numerical convergence checks running at least once"),
      errors = listOf("Omitting `break` makes `repeat` run forever"),
      practice = listOf("Use `repeat` to accumulate squares until sum > 30, then `break`."),
      mcqQ = "Which keyword is mandatory inside a terminating `repeat` loop?",
      mcqOpts = listOf("stop", "exit", "break", "next"),
      mcqCorrect = 2,
      mcqExpl = "`break` exits the enclosing `repeat`, `for`, or `while` loop."
    ),
    rLesson(
      num = 35,
      level = RLevel.INTERMEDIATE,
      topic = "break Statement",
      intro = "The `break` statement stops the innermost loop immediately when a target goal or error condition occurs.",
      def = "`break` exits a `for`, `while`, or `repeat` loop early and jumps to the first line after the loop.",
      detail = "When searching for the first matching item in a large vector or dataset, `break` saves wasted iterations once the match is found. In nested loops, `break` exits only the inner loop where it appears.",
      points = listOf(
        "Immediately leaves the innermost enclosing loop.",
        "Works identically in `for`, `while`, and `repeat` loops."
      ),
      syntax = """for (x in items) {
  if (found(x)) break
}""",
      exSummary = "Stop searching once the first negative value is located.",
      program = """readings <- c(12, 18, -3, 25, 30)
for (r in readings) {
  if (r < 0) {
    cat("Invalid reading found:", r, "- stopping scan.\n")
    break
  }
  cat("Valid:", r, "\n")
}""",
      output = """Valid: 12
Valid: 18
Invalid reading found: -3 - stopping scan.""",
      lines = listOf("if (r < 0) { ... break }" to "Halts the loop immediately at -3, skipping 25 and 30."),
      apps = listOf("Early stopping during search or training epochs"),
      errors = listOf("Confusing `break` (exits loop) with `stop()` (throws an error halting execution)"),
      practice = listOf("Search `c(5, 11, 14, 21, 30)` and break on the first multiple of 7."),
      mcqQ = "In nested loops, which loop does `break` terminate?",
      mcqOpts = listOf(
        "All loops in the script",
        "Only the innermost loop containing the break statement",
        "Only the outermost loop",
        "None"
      ),
      mcqCorrect = 1,
      mcqExpl = "`break` exits only the immediate innermost loop that wraps it."
    ),
    rLesson(
      num = 36,
      level = RLevel.INTERMEDIATE,
      topic = "next Statement",
      intro = "The `next` statement skips the remainder of the current loop iteration and jumps straight to the next cycle.",
      def = "`next` is R's equivalent of `continue` in C, Python, and Java.",
      detail = "Notice R uses `next`—NOT `continue`! Place `if (skip_cond) next` near the top of your loop body to filter out missing values, zeros, or unwanted entries cleanly without deep nesting.",
      points = listOf(
        "Equivalent to `continue` in other languages.",
        "Jumps directly to the next element/condition evaluation."
      ),
      syntax = """for (x in 1:10) {
  if (x %% 2 == 0) next
  cat(x, " ")
}""",
      exSummary = "Skip even numbers and print only odd numbers from 1 to 7.",
      program = """for (i in 1:7) {
  if (i %% 2 == 0) next
  cat(i, " ")
}
cat("\n")""",
      output = """1 3 5 7""",
      lines = listOf("if (i %% 2 == 0) next" to "Skips printing for 2, 4, 6 and advances to next i."),
      apps = listOf("Skipping corrupted rows or missing entries during batch processing"),
      errors = listOf("Writing `continue` instead of `next`—`continue` is not a control keyword in R"),
      practice = listOf("Print numbers 1 to 10 skipping multiples of 3 using `next`."),
      mcqQ = "What is R's equivalent of Python/C's `continue` keyword inside loops?",
      mcqOpts = listOf("skip", "pass", "next", "jump"),
      mcqCorrect = 2,
      mcqExpl = "R uses `next` to skip to the next loop iteration."
    ),
    rLesson(
      num = 37,
      level = RLevel.INTERMEDIATE,
      topic = "Functions",
      intro = "Functions bundle reusable logic into clean, named building blocks.",
      def = "In R, a function is a first-class object created with the `function(...) { ... }` keyword and bound to a name via `<-`.",
      detail = "Functions accept inputs (arguments), run statements in a private local environment, and return an output value—avoiding duplicated copy-pasted code across analyses. Because functions are objects, you can inspect their body, pass them into `lapply()`, or store them inside lists.",
      points = listOf(
        "Every function has formals (parameters), body (code), and an environment.",
        "Call-by-value (copy-on-modify) semantics prevent accidental mutation of caller vectors."
      ),
      syntax = """my_func <- function(arg1, arg2) {
  result <- arg1 + arg2
  return(result)
}""",
      exSummary = "Define and invoke a clean percentage calculator function.",
      program = """calc_percent <- function(scored, total) {
  (scored / total) * 100
}
cat("Score 1:", calc_percent(45, 50), "%\n")
cat("Score 2:", calc_percent(18, 20), "%\n")""",
      output = """Score 1: 90 %
Score 2: 90 %""",
      lines = listOf(
        "calc_percent <- function(scored, total)" to "Defines function taking two parameters.",
        "(scored / total) * 100" to "Last evaluated expression is automatically returned."
      ),
      apps = listOf("Modular analytics helpers, custom scoring metrics"),
      errors = listOf("Writing `def` (Python) instead of `function()`"),
      practice = listOf("Write a `celsius_to_fahrenheit(c)` function and test it on 0 and 100."),
      mcqQ = "Which keyword creates a new function in R?",
      mcqOpts = listOf("def", "func", "function", "lambda"),
      mcqCorrect = 2,
      mcqExpl = "R defines functions using the `function(...) { ... }` keyword."
    ),
    rLesson(
      num = 38,
      level = RLevel.INTERMEDIATE,
      topic = "Built-in Functions",
      intro = "R's base packages provide hundreds of tested built-in functions for math, statistics, text, and utilities.",
      def = "Built-in functions come pre-loaded with R so you can call them immediately without installing external packages.",
      detail = "Common built-ins span Statistics (`mean`, `median`, `sd`, `var`, `quantile`, `summary`), Math (`abs`, `sqrt`, `sum`, `round`), Sequence Generators (`seq`, `rep`), and Object Inspection (`length`, `class`, `str`, `head`, `tail`, `sort`, `rev`).",
      points = listOf(
        "`seq(from, to, by)` creates custom numeric sequences.",
        "`rep(x, times)` repeats elements or patterns easily."
      ),
      syntax = """seq(0, 10, by = 2)
rep("R", times = 3)""",
      exSummary = "Use built-in seq(), rep(), sort(), and rev() functions.",
      program = """evens <- seq(2, 10, by = 2)
repeated <- rep(7, times = 3)
cat("Evens:", evens, "\n")
cat("Reversed:", rev(evens), "\n")
cat("Repeated:", repeated, "Sum:", sum(repeated), "\n")""",
      output = """Evens: 2 4 6 8 10
Reversed: 10 8 6 4 2
Repeated: 7 7 7 Sum: 21""",
      lines = listOf(
        "seq(2, 10, by = 2)" to "Generates 2, 4, 6, 8, 10.",
        "rev(evens)" to "Reverses vector order cleanly."
      ),
      apps = listOf("Generating simulation grids, synthetic test vectors, summary statistics"),
      errors = listOf("Shadowing built-ins by naming your variable `c`, `mean`, or `sum`"),
      practice = listOf("Generate `seq(1, 20, by = 3)` and inspect `length()` and `median()`."),
      mcqQ = "What does `rep(c(1, 2), times = 2)` produce?",
      mcqOpts = listOf("1 1 2 2", "1 2 1 2", "2 4", "1 2"),
      mcqCorrect = 1,
      mcqExpl = "`times = 2` repeats the entire vector sequentially: `1 2 1 2` (use `each = 2` for `1 1 2 2`)."
    ),
    rLesson(
      num = 39,
      level = RLevel.INTERMEDIATE,
      topic = "User-Defined Functions",
      intro = "Writing user-defined functions lets you encode domain rules cleanly and reuse them across projects.",
      def = "A user-defined function is a custom routine written with `function(...) { ... }` tailored to your specific task.",
      detail = "Good R functions validate edge cases, stay focused on a single job, and return predictable structures (a vector, list, or logical value). Remember R uses copy-on-modify: modifying a parameter inside your function does NOT overwrite the original variable outside unless you explicitly assign the return value.",
      points = listOf(
        "Parameters remain local inside the function scope.",
        "Return multiple outputs cleanly inside a named `list()`."
      ),
      syntax = """summarize_nums <- function(v) {
  list(mean = mean(v), sd = sd(v))
}""",
      exSummary = "Create a function returning both min and max range statistics.",
      program = """describe_vec <- function(v) {
  out <- list(count = length(v), total = sum(v), avg = mean(v))
  out
}
stats <- describe_vec(c(10, 20, 30, 40))
cat("Count:", stats${'$'}count, "Total:", stats${'$'}total, "Avg:", stats${'$'}avg, "\n")""",
      output = """Count: 4 Total: 100 Avg: 25""",
      lines = listOf(
        "list(count = ..., total = ..., avg = ...)" to "Packages multiple calculated results into one structured return list."
      ),
      apps = listOf("Reusable KPI calculators, data validation helpers"),
      errors = listOf("Assuming modifying `v <- v + 1` inside a function mutates caller's variable `v` in place"),
      practice = listOf("Write a `is_prime(n)` user-defined function returning TRUE or FALSE."),
      mcqQ = "How do R functions handle arguments passed to them?",
      mcqOpts = listOf(
        "Mutates caller variable in place by default",
        "Copy-on-modify semantics (caller variable stays unchanged)",
        "Only passes globals",
        "Accepts only 1 argument"
      ),
      mcqCorrect = 1,
      mcqExpl = "R uses copy-on-modify semantics, so local modifications do not alter the caller's object."
    ),
    rLesson(
      num = 40,
      level = RLevel.INTERMEDIATE,
      topic = "Function Arguments",
      intro = "R matches function arguments flexibly by position, partial name, or exact keyword name.",
      def = "Arguments are inputs listed inside `function(a, b, ...)` and supplied when invoking the function.",
      detail = "You can pass arguments positionally (`power(2, 3)`) or by name in any order (`power(exp = 3, base = 2)`). R also supports the special `...` (ellipsis) argument to forward arbitrary extra parameters to inner functions like `mean(...)` or `plot(...)`.",
      points = listOf(
        "Named matching beats positional order and makes calls self-documenting.",
        "`...` accepts variable numbers of inputs cleanly."
      ),
      syntax = """power <- function(base, exp) base ^ exp
power(exp = 3, base = 2)""",
      exSummary = "Demonstrate positional, named, and ellipsis (...) arguments.",
      program = """power <- function(base, exp) {
  base ^ exp
}
sum_all <- function(...) {
  vals <- c(...)
  sum(vals)
}
cat("Named:", power(exp = 3, base = 2), "\n")
cat("Variadic sum:", sum_all(5, 10, 15, 20), "\n")""",
      output = """Named: 8
Variadic sum: 50""",
      lines = listOf(
        "power(exp = 3, base = 2)" to "Matches parameters by name regardless of argument order.",
        "sum_all <- function(...)" to "Captures any number of arguments into `c(...)`."
      ),
      apps = listOf("Configurable model fitting wrappers, custom logging helpers"),
      errors = listOf("Passing arguments after `...` without explicitly naming them"),
      practice = listOf("Write `greet(greeting, name)` and invoke it with arguments reversed by name."),
      mcqQ = "What does `...` (ellipsis) represent in an R function signature?",
      mcqOpts = listOf(
        "A syntax error",
        "Variable/additional arguments forwarded or collected cleanly",
        "An empty loop",
        "Private attributes"
      ),
      mcqCorrect = 1,
      mcqExpl = "`...` allows a function to accept arbitrary extra arguments."
    ),
    rLesson(
      num = 41,
      level = RLevel.INTERMEDIATE,
      topic = "Default Arguments",
      intro = "Default arguments give parameters sensible fallback values when the caller omits them.",
      def = "Specify a default directly in the function header using `param = default_value`.",
      detail = "Interestingly, R evaluates default arguments lazily inside the function body—meaning one default parameter can even depend on another parameter (like `function(x, center = mean(x))`). Put required arguments first and optional defaults afterward.",
      points = listOf(
        "Callers can override defaults positionally or by name.",
        "Defaults can depend dynamically on earlier arguments."
      ),
      syntax = """scale_score <- function(x, factor = 1.1, bonus = 0) {
  x * factor + bonus
}""",
      exSummary = "Call a function using default arguments and custom overrides.",
      program = """apply_discount <- function(price, rate = 0.10) {
  price * (1 - rate)
}
cat("Default 10% off 200:", apply_discount(200), "\n")
cat("Custom 25% off 200:", apply_discount(200, rate = 0.25), "\n")""",
      output = """Default 10% off 200: 180
Custom 25% off 200: 150""",
      lines = listOf(
        "rate = 0.10" to "Provides 10% discount unless caller specifies a different rate."
      ),
      apps = listOf("Built-in stats options like `na.rm = FALSE`, sensible API defaults"),
      errors = listOf("Using `<-` instead of `=` for parameter defaults inside `function()`"),
      practice = listOf("Write `log_base(x, base = 10)` and test with default and `base = 2`."),
      mcqQ = "Which symbol must be used to set a default parameter value inside `function(...)`?",
      mcqOpts = listOf("<-", "=", ":", "->"),
      mcqCorrect = 1,
      mcqExpl = "Default argument values in function signatures use `=` (e.g., `na.rm = FALSE`)."
    ),
    rLesson(
      num = 42,
      level = RLevel.INTERMEDIATE,
      topic = "Return Values",
      intro = "Functions communicate their computed results back to the caller through return values.",
      def = "R functions return either the value passed to `return(expr)` or, automatically, the last evaluated expression in the body.",
      detail = "While implicit return (writing the final expression on the last line without `return()`) is idiomatic at the end of short functions, explicit `return()` is super helpful for early exits when validating edge cases or guard clauses! Also note `invisible(val)` returns a value silently without auto-printing to console.",
      points = listOf(
        "Explicit `return(val)` exits the function immediately.",
        "Implicit return evaluates the last line when no early `return()` triggers.",
        "Always return `list(...)` when returning multiple distinct values."
      ),
      syntax = """safe_div <- function(a, b) {
  if (b == 0) return(NA)
  a / b
}""",
      exSummary = "Use early explicit return for zero division and implicit return otherwise.",
      program = """safe_divide <- function(a, b) {
  if (b == 0) return(NA_real_)
  a / b
}
cat("10 / 2 =", safe_divide(10, 2), "\n")
cat("10 / 0 =", safe_divide(10, 0), "\n")""",
      output = """10 / 2 = 5
10 / 0 = NA""",
      lines = listOf(
        "if (b == 0) return(NA_real_)" to "Exits immediately with numeric NA on divide-by-zero.",
        "a / b" to "Last expression returns automatically when b != 0."
      ),
      apps = listOf("Defensive guard clauses, multi-output model objects"),
      errors = listOf("Writing `return a + b` without parentheses—in R `return()` is a function and REQUIRES parentheses"),
      practice = listOf("Write a function returning a list with `quotient` and `remainder`."),
      mcqQ = "What happens if an R function reaches its closing `}` without calling `return()`?",
      mcqOpts = listOf(
        "It always returns NULL",
        "It automatically returns the value of its last evaluated expression",
        "It throws a compile error",
        "It prints the variable list"
      ),
      mcqCorrect = 1,
      mcqExpl = "R implicitly returns the value of the final evaluated expression in a function."
    ),
    rLesson(
      num = 43,
      level = RLevel.INTERMEDIATE,
      topic = "Recursion",
      intro = "Recursion happens when a function solves a problem by calling a smaller version of itself.",
      def = "A recursive function defines one or more base cases (stopping conditions) and a recursive step moving toward the base case.",
      detail = "Recursion is natural for factorials, Fibonacci sequences, tree traversal, and divide-and-conquer algorithms. Use `Recall(...)` inside recursive functions if you ever want the call to survive function renaming! Note R's default expression limit (`options(\"expressions\")`) prevents runaway infinite recursion stack overflows.",
      points = listOf(
        "Must have a clear base case to prevent stack overflow (`evaluation nested too deeply`).",
        "`Recall()` invokes the enclosing function cleanly regardless of variable name."
      ),
      syntax = """fact <- function(n) {
  if (n <= 1) return(1)
  n * Recall(n - 1)
}""",
      exSummary = "Compute factorial recursively using a base case and Recall().",
      program = """factorial_rec <- function(n) {
  if (n <= 1) return(1)
  n * Recall(n - 1)
}
cat("5! =", factorial_rec(5), "\n")
cat("0! =", factorial_rec(0), "\n")""",
      output = """5! = 120
0! = 1""",
      lines = listOf(
        "if (n <= 1) return(1)" to "Base case terminates recursion at 0 or 1.",
        "n * Recall(n - 1)" to "Multiplies n by recursive call on n - 1."
      ),
      apps = listOf("Decision tree traversal, nested list flattening, combinatorics"),
      errors = listOf("Missing the base case triggers `Error: evaluation nested too deeply: infinite recursion`"),
      practice = listOf("Write recursive `sum_digits(n)` that sums digits of a positive integer."),
      mcqQ = "What special helper lets an R function call itself recursively even if renamed?",
      mcqOpts = listOf("self()", "Recall()", "recurse()", "again()"),
      mcqCorrect = 1,
      mcqExpl = "`Recall()` re-invokes the currently executing function reliably."
    )
  )
}
