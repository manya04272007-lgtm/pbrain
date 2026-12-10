package com.example.data

import com.example.model.RLesson
import com.example.model.RLessonMcq
import com.example.model.RLevel
import com.example.model.RLineExplanation

internal fun rLesson(
  num: Int,
  level: RLevel,
  topic: String,
  intro: String,
  def: String,
  detail: String,
  points: List<String>,
  syntax: String,
  exSummary: String,
  program: String,
  output: String,
  stdin: String = "",
  lines: List<Pair<String, String>>,
  apps: List<String>,
  errors: List<String>,
  practice: List<String>,
  mcqQ: String,
  mcqOpts: List<String>,
  mcqCorrect: Int,
  mcqExpl: String
): RLesson {
  val padded = num.toString().padStart(2, '0')
  return RLesson(
    id = "r_l_$padded",
    number = num,
    level = level,
    topicName = topic,
    introduction = intro,
    definition = def,
    detailedExplanation = detail,
    importantPoints = points,
    syntax = syntax,
    exampleSummary = exSummary,
    workingProgram = program,
    expectedOutput = output,
    sampleStdin = stdin,
    lineByLineExplanation = lines.map { RLineExplanation(it.first, it.second) },
    realWorldApplications = apps,
    commonErrors = errors,
    practiceQuestions = practice,
    mcq = RLessonMcq(mcqQ, mcqOpts, mcqCorrect, mcqExpl)
  )
}

object RLessonsBeginnerData {
  val lessons: List<RLesson> = listOf(
    rLesson(
      num = 1,
      level = RLevel.BEGINNER,
      topic = "Introduction to R",
      intro = "R is an interpreted programming language designed specifically for statistical computing, data science, and graphical plotting.",
      def = "R is an open-source implementation of the S language, created by Ross Ihaka and Robert Gentleman at the University of Auckland.",
      detail = "Unlike general-purpose languages that require third-party math libraries just to compute standard deviations or regression models, R ships with statistics, probability distributions, vectors, matrices, and charts built right into the core language. Commands can be typed interactively in the Console or saved inside .R script files.",
      points = listOf(
        "R is free, open-source (GNU GPL), and maintained by the R Foundation on CRAN.",
        "Every scalar value in R is actually treated as a vector of length 1.",
        "Indexing in R starts at 1 (not 0 like C, Java, or Python)."
      ),
      syntax = """# Basic R expression
result <- mean(c(10, 20, 30))
cat("Average:", result, "\n")""",
      exSummary = "Inspect R runtime information and compute an average in one line.",
      program = """scores <- c(75, 85, 95)
avg <- mean(scores)
cat("Welcome to R Programming!\n")
cat("Average Score:", avg, "\n")""",
      output = """Welcome to R Programming!
Average Score: 85""",
      lines = listOf(
        "scores <- c(75, 85, 95)" to "Combines three numbers into a numeric vector named scores.",
        "avg <- mean(scores)" to "Uses R's built-in mean() statistical function.",
        "cat(...)" to "Prints clean text and values separated by spaces."
      ),
      apps = listOf("Clinical trial analysis", "Exploratory Data Analysis (EDA)", "Quantitative finance"),
      errors = listOf("Using 0-based indexing like scores[0] instead of scores[1]", "Forgetting that R is strictly case-sensitive"),
      practice = listOf("Create a vector of 5 numbers and print their sum() and mean()."),
      mcqQ = "Who created the R programming language?",
      mcqOpts = listOf(
        "Guido van Rossum",
        "Ross Ihaka and Robert Gentleman",
        "Dennis Ritchie and Ken Thompson",
        "James Gosling"
      ),
      mcqCorrect = 1,
      mcqExpl = "R was created by Ross Ihaka and Robert Gentleman at the University of Auckland."
    ),
    rLesson(
      num = 2,
      level = RLevel.BEGINNER,
      topic = "First R Program",
      intro = "Writing your first R program teaches how expressions are evaluated and output is displayed to the console.",
      def = "An R program is a sequence of R expressions saved in a `.R` file or typed directly into the R Console.",
      detail = "R has no mandatory `main()` boilerplate like C or Java. Execution starts directly from line 1 and proceeds top-to-bottom. You can use `print()` to inspect R objects (with `[1]` index markers) or `cat()` for clean formatted console lines.",
      points = listOf(
        "No semicolons or `main()` wrapper are required.",
        "File extension for R scripts is `.R` (e.g., `hello.R`).",
        "`cat()` interprets escape sequences like `\\n`; `print()` displays raw R object notation."
      ),
      syntax = """cat("Hello, World!\n")
print("Hello from R")""",
      exSummary = "Display a greeting and perform a simple arithmetic check.",
      program = """cat("Hello, Pbrain R Learner!\n")
cat("Sum of 15 and 27 is:", 15 + 27, "\n")""",
      output = """Hello, Pbrain R Learner!
Sum of 15 and 27 is: 42""",
      lines = listOf(
        "cat(\"Hello, Pbrain R Learner!\\n\")" to "Writes greeting string followed by a newline.",
        "cat(\"Sum of 15 and 27 is:\", 15 + 27, \"\\n\")" to "Evaluates 15 + 27 and concatenates output."
      ),
      apps = listOf("Quick automated reporting scripts", "Testing calculations interactively"),
      errors = listOf("Forgetting closing quotes on string literals", "Omitting \\n in cat(), causing subsequent output to appear on the same line"),
      practice = listOf("Write an R program that prints your name and favorite number."),
      mcqQ = "Which file extension is standard for saved R script files?",
      mcqOpts = listOf(".rscript", ".R", ".rdata", ".rp"),
      mcqCorrect = 1,
      mcqExpl = "R scripts use the `.R` (or `.r`) extension."
    ),
    rLesson(
      num = 3,
      level = RLevel.BEGINNER,
      topic = "Comments in R",
      intro = "Comments explain why code works and are completely ignored by the R interpreter.",
      def = "A comment in R starts with the hash symbol `#` and continues until the end of that line.",
      detail = "R does not have a dedicated multi-line block comment syntax like C's `/* ... */`. To write multi-line explanations, start each comment line with `#` (in RStudio, select lines and press Ctrl+Shift+C / Cmd+Shift+C to toggle comments cleanly).",
      points = listOf(
        "Single-line comments begin with `#`.",
        "Inline comments can appear after a valid statement on the same line.",
        "R ignores everything after `#` outside string quotes."
      ),
      syntax = """# Full-line comment
x <- 10 # Inline comment""",
      exSummary = "Demonstrate full-line and inline comments without affecting execution.",
      program = """# Calculate rectangle area
length <- 8   # width in meters
width <- 5    # height in meters
area <- length * width
cat("Area:", area, "\n")""",
      output = """Area: 40""",
      lines = listOf(
        "# Calculate rectangle area" to "Ignored by R; helps human readers.",
        "length <- 8 # width in meters" to "Assigns 8 to length while documenting units."
      ),
      apps = listOf("Documenting statistical formulas", "Disabling experimental lines during debugging"),
      errors = listOf("Trying to write /* comment */ in R causes a syntax error"),
      practice = listOf("Add descriptive comments to a 3-line temperature calculation script."),
      mcqQ = "How do you write a comment in R?",
      mcqOpts = listOf("// comment", "/* comment */", "# comment", "-- comment"),
      mcqCorrect = 2,
      mcqExpl = "R uses the `#` character for comments."
    ),
    rLesson(
      num = 4,
      level = RLevel.BEGINNER,
      topic = "Variables",
      intro = "Variables are named storage containers that hold values, vectors, tables, or functions in R's Environment.",
      def = "An R variable is created dynamically the moment you assign a value to a valid name—no explicit type declaration is needed.",
      detail = "R variable names can contain letters, digits, dots (`.`), and underscores (`_`). They must begin with a letter or a dot (not followed by a digit, e.g., `.2x` is invalid). Names starting with a dot like `.hidden` are hidden from `ls()`. Variable names are case-sensitive (`age` and `Age` are different).",
      points = listOf(
        "Valid names: `student_score`, `avg.temp`, `total2`.",
        "Invalid names: `2nd_item`, `_score`, `my-var`, `TRUE`.",
        "Use `ls()` to list active variables and `rm(var)` to remove one."
      ),
      syntax = """student_name <- "Asha"
marks <- 92.5""",
      exSummary = "Store, update, and inspect variables in R.",
      program = """course <- "R Programming"
lessons_done <- 4
lessons_done <- lessons_done + 1
cat("Course:", course, "| Next lesson:", lessons_done, "\n")""",
      output = """Course: R Programming | Next lesson: 5""",
      lines = listOf(
        "course <- \"R Programming\"" to "Creates a character variable course.",
        "lessons_done <- lessons_done + 1" to "Reassigns the variable with an incremented numeric value."
      ),
      apps = listOf("Storing dataset metrics, hyperparameters, and model outputs"),
      errors = listOf("Starting a variable name with an underscore `_name` (syntax error in R)", "Using hyphens `my-name` which R parses as subtraction"),
      practice = listOf("Create variables `price` and `tax_rate` and calculate final total."),
      mcqQ = "Which of the following is an INVALID variable name in R?",
      mcqOpts = listOf("my.score", "score_1", "_total", ".temp_val"),
      mcqCorrect = 2,
      mcqExpl = "R variable names cannot start with an underscore `_`."
    ),
    rLesson(
      num = 5,
      level = RLevel.BEGINNER,
      topic = "Assignment Operators",
      intro = "R offers multiple assignment operators, with the leftward arrow `<-` as the idiomatic standard.",
      def = "Assignment operators bind a value or object to a variable name inside an environment.",
      detail = "You can assign values using `<-` (leftward, preferred in R style guides), `=` (also valid at top level, though mostly used for named function arguments), `->` (rightward assignment), and `<<-` / `->>` (super-assignment to parent/global environments). Keeping `<-` for variable assignment and `=` for function arguments prevents confusion.",
      points = listOf(
        "`x <- 10` is standard idiomatic R.",
        "`10 -> y` assigns 10 to `y` rightward.",
        "`=` works for top-level assignment (`z = 20`) and inside function calls like `mean(x, na.rm = TRUE)`."
      ),
      syntax = """a <- 10
b = 20
30 -> c""",
      exSummary = "Compare leftward, equals, and rightward assignment in R.",
      program = """a <- 10
b = 20
30 -> c
cat("a =", a, "b =", b, "c =", c, "\n")""",
      output = """a = 10 b = 20 c = 30""",
      lines = listOf(
        "a <- 10" to "Standard leftward assignment.",
        "b = 20" to "Equals assignment.",
        "30 -> c" to "Rightward assignment into c."
      ),
      apps = listOf("Consistent, readable statistical pipelines"),
      errors = listOf("Putting a space inside `<-` (`< -`) turns it into less-than negative!"),
      practice = listOf("Assign 100 using `<-`, 200 using `->`, and print their sum."),
      mcqQ = "What happens if you accidentally write `x < - 5` with a space between `<` and `-`?",
      mcqOpts = listOf(
        "It assigns 5 to x",
        "It compares whether x is less than -5",
        "It raises a comment error",
        "It creates a global variable"
      ),
      mcqCorrect = 1,
      mcqExpl = "`x < - 5` evaluates the relational comparison `x < (-5)` instead of assigning!"
    ),
    rLesson(
      num = 6,
      level = RLevel.BEGINNER,
      topic = "Data Types",
      intro = "Every value in R belongs to an atomic data type that determines what operations are valid on it.",
      def = "R's 5 core atomic data types covered in beginner R are numeric (double), integer, character, logical, and complex (plus raw for bytes).",
      detail = "You can inspect an object's high-level class with `class(x)` and its exact internal storage type with `typeof(x)`. Because R is dynamically typed, the same variable name can hold a number first and later be reassigned a character string.",
      points = listOf(
        "Primary types: `numeric` (`double`), `integer`, `character`, `logical`, `complex`.",
        "Use `class(x)` for S3 class and `typeof(x)` for low-level internal storage mode.",
        "Use `is.numeric()`, `is.character()`, etc. to test types programmatically."
      ),
      syntax = """class(x)
typeof(x)""",
      exSummary = "Inspect both class() and typeof() across R's five basic types.",
      program = """n <- 12.5
i <- 12L
ch <- "Pbrain"
flag <- TRUE
cmp <- 3 + 4i
cat(class(n), typeof(n), "\n")
cat(class(i), typeof(i), "\n")
cat(class(ch), class(flag), class(cmp), "\n")""",
      output = """numeric double
integer integer
character logical complex""",
      lines = listOf(
        "n <- 12.5" to "Default decimal/number literal has class numeric and typeof double.",
        "i <- 12L" to "Suffix L forces 32-bit integer storage."
      ),
      apps = listOf("Validating dataset column schemas before training ML models"),
      errors = listOf("Assuming `5` is stored as integer—plain `5` is `numeric` (`double`) unless written `5L`"),
      practice = listOf("Check `class()` and `typeof()` for `42`, `42L`, `FALSE`, and `\"R\"`."),
      mcqQ = "What does `typeof(10)` return in R?",
      mcqOpts = listOf("integer", "double", "float", "number"),
      mcqCorrect = 1,
      mcqExpl = "Plain numbers like `10` are stored internally as double-precision floating point (`\"double\"`)."
    ),
    rLesson(
      num = 7,
      level = RLevel.BEGINNER,
      topic = "Numeric Data",
      intro = "Numeric is R's default type for real numbers, both with and without decimal fractions.",
      def = "Numeric data (`double`) stores 64-bit IEEE-754 floating-point values capable of representing integers, decimals, scientific notation, `Inf`, `-Inf`, and `NaN`.",
      detail = "Any number typed directly (`7`, `3.14159`, `2.5e3`) defaults to numeric (`class(x) == \"numeric\"`, `typeof(x) == \"double\"`). R handles high-precision calculations seamlessly across whole vectors.",
      points = listOf(
        "Supports integers (`10`), decimals (`-4.75`), and scientific notation (`1.5e-4`).",
        "Special numeric values include `Inf`, `-Inf` (e.g., `1/0`), and `NaN` (`0/0`).",
        "Test with `is.numeric(x)`."
      ),
      syntax = """pi_approx <- 3.14159
sci <- 2.5e2""",
      exSummary = "Demonstrate decimals, scientific notation, and numeric checks.",
      program = """radius <- 4.5
area <- 3.14159 * radius^2
cat("Radius:", radius, "Class:", class(radius), "\n")
cat("Circle Area:", round(area, 2), "is.numeric:", is.numeric(area), "\n")""",
      output = """Radius: 4.5 Class: numeric
Circle Area: 63.62 is.numeric: TRUE""",
      lines = listOf(
        "radius <- 4.5" to "Stores floating-point value in numeric variable.",
        "round(area, 2)" to "Rounds result to 2 decimal places."
      ),
      apps = listOf("Financial metrics, physics simulations, regression weights"),
      errors = listOf("Direct `==` comparison on floating-point numbers instead of `all.equal()` or tolerance checks"),
      practice = listOf("Compute compound interest using numeric variables and `round()`."),
      mcqQ = "What is `class(100)` in R?",
      mcqOpts = listOf("integer", "numeric", "decimal", "character"),
      mcqCorrect = 1,
      mcqExpl = "Unadorned numbers like `100` default to `numeric`."
    ),
    rLesson(
      num = 8,
      level = RLevel.BEGINNER,
      topic = "Integer Data",
      intro = "Integers represent exact whole numbers without fractional parts using half the memory of doubles.",
      def = "An integer in R is a 32-bit signed whole number created by appending an uppercase `L` suffix (like `42L`) or converting via `as.integer()`.",
      detail = "Integers are heavily used for counts, array dimensions, loop indices, and sequences created with `1:10` (which automatically produces integers!). Note that dividing two integers with `/` yields a numeric double (`5L / 2L == 2.5`), whereas `%/%` gives integer quotient.",
      points = listOf(
        "Append `L`: `count <- 5L`.",
        "Sequence operator `1:5` creates an integer vector.",
        "Test with `is.integer(x)`."
      ),
      syntax = """count <- 25L
seq_vals <- 1:5""",
      exSummary = "Create integers with L suffix and verify with is.integer().",
      program = """a <- 25L
b <- 1:5
cat("a:", a, "class:", class(a), "is.integer:", is.integer(a), "\n")
cat("b class:", class(b), "sum:", sum(b), "\n")""",
      output = """a: 25 class: integer is.integer: TRUE
b class: integer sum: 15""",
      lines = listOf(
        "a <- 25L" to "Creates an explicit 32-bit integer.",
        "b <- 1:5" to "Range operator `:` automatically builds an integer vector."
      ),
      apps = listOf("Memory-efficient ID columns, row counts, histogram bin counts"),
      errors = listOf("Adding `25L + 1.5` silently promotes the result back to `numeric` (`double`)"),
      practice = listOf("Create two integer variables and print their integer division `%/%` and remainder `%%`."),
      mcqQ = "Which syntax explicitly creates an integer literal in R?",
      mcqOpts = listOf("int(10)", "10L", "10i", "10.0"),
      mcqCorrect = 1,
      mcqExpl = "Appending `L` (e.g., `10L`) makes the literal an integer."
    ),
    rLesson(
      num = 9,
      level = RLevel.BEGINNER,
      topic = "Character Data",
      intro = "Character values store text data such as names, labels, categories, and file paths.",
      def = "A character datum in R is any text enclosed inside matching double quotes `\"...\"` or single quotes `'...'`.",
      detail = "Double quotes are preferred by most R style guides. Escape characters like `\\n` (newline), `\\t` (tab), and `\\\"` work inside strings. Starting in R 4.0.0, raw strings `r\"(...)\"` also let you write Windows paths or regexes without double backslashes.",
      points = listOf(
        "Combine strings using `paste()` (space separator) or `paste0()` (no separator).",
        "Count characters in a string with `nchar()` (not `length()`, which counts vector elements).",
        "Test with `is.character(x)`."
      ),
      syntax = """greeting <- "Hello R"
full <- paste("Data", "Science")""",
      exSummary = "Store, join, and measure character strings.",
      program = """first <- "R"
second <- "Studio"
combined <- paste(first, second, sep = " + ")
cat(combined, "| Length:", nchar(combined), "| Class:", class(combined), "\n")""",
      output = """R + Studio | Length: 10 | Class: character""",
      lines = listOf(
        "paste(first, second, sep = \" + \")" to "Joins two character values with \" + \" between them.",
        "nchar(combined)" to "Counts the number of characters inside the string."
      ),
      apps = listOf("Text cleaning, column labels, file path construction"),
      errors = listOf("Using `length(\"hello\")` expecting 5—in R `length(\"hello\")` is `1` because it's a 1-element vector; use `nchar(\"hello\")`!"),
      practice = listOf("Join first and last name with `paste()` and print character count."),
      mcqQ = "What does `length(\"Pbrain\")` return in R?",
      mcqOpts = listOf("6", "1", "7", "Error"),
      mcqCorrect = 1,
      mcqExpl = "`length()` returns vector length (1 element); `nchar(\"Pbrain\")` returns 6."
    ),
    rLesson(
      num = 10,
      level = RLevel.BEGINNER,
      topic = "Logical Data",
      intro = "Logical (boolean) values drive every decision, filter, and comparison in R.",
      def = "Logical data has only two standard truth values—`TRUE` and `FALSE`—plus `NA` for unknown/missing truth values.",
      detail = "Always write `TRUE` and `FALSE` in full uppercase. Although R defines shorthand `T` and `F`, they are ordinary variables that can accidentally be overwritten (e.g., `T <- 10`), whereas `TRUE` and `FALSE` are reserved keywords that cannot be changed. In arithmetic, `TRUE` acts as `1` and `FALSE` acts as `0`, making `sum(x > 50)` a super-handy way to count matches!",
      points = listOf(
        "`TRUE` and `FALSE` are reserved keywords; avoid relying on `T`/`F`.",
        "Produced by relational comparisons (`>`, `<`, `==`, `!=`).",
        "`sum(c(TRUE, FALSE, TRUE))` equals `2`."
      ),
      syntax = """is_ready <- TRUE
passed <- score >= 60""",
      exSummary = "Use logical comparisons and sum() to count matching values.",
      program = """scores <- c(45, 78, 92, 55, 84)
passed <- scores >= 60
cat("Passed flags:", passed, "\n")
cat("Total passed:", sum(passed), "| Class:", class(passed), "\n")""",
      output = """Passed flags: FALSE TRUE TRUE FALSE TRUE
Total passed: 3 | Class: logical""",
      lines = listOf(
        "passed <- scores >= 60" to "Produces a logical vector checking each element.",
        "sum(passed)" to "Sums TRUE as 1 and FALSE as 0 to count passing scores."
      ),
      apps = listOf("Filtering rows in data frames, checking missingness with is.na()"),
      errors = listOf("Writing lowercase `true` or `True` (R only recognizes uppercase `TRUE`/`FALSE`)"),
      practice = listOf("Check how many numbers in `c(12, 35, 8, 41, 19)` are greater than 20."),
      mcqQ = "What does `sum(c(TRUE, TRUE, FALSE, TRUE))` return in R?",
      mcqOpts = listOf("TRUE", "3", "4", "Error"),
      mcqCorrect = 1,
      mcqExpl = "In arithmetic contexts, `TRUE` coerces to 1 and `FALSE` to 0, so the sum is 3."
    ),
    rLesson(
      num = 11,
      level = RLevel.BEGINNER,
      topic = "Complex Data",
      intro = "R natively supports complex numbers with real and imaginary parts.",
      def = "Complex data stores numbers in the form `a + bi`, where `a` is the real part and `b` is the imaginary coefficient multiplied by `i` (`sqrt(-1)`).",
      detail = "Create a complex literal directly using `3 + 2i` or via `complex(real = 3, imaginary = 2)`. Built-in helpers `Re(z)`, `Im(z)`, `Mod(z)` (magnitude), and `Conj(z)` (conjugate) work right out of the box.",
      points = listOf(
        "Always include the numeric multiplier before `i` (write `1i`, not `i`).",
        "`sqrt(-9 + 0i)` succeeds and returns `0+3i`, whereas `sqrt(-9)` gives `NaN` with a warning."
      ),
      syntax = """z <- 3 + 4i
Re(z); Im(z); Mod(z)""",
      exSummary = "Inspect real part, imaginary part, and modulus of a complex number.",
      program = """z <- 3 + 4i
cat("z =", as.character(z), "Class:", class(z), "\n")
cat("Real:", Re(z), "Imaginary:", Im(z), "Magnitude:", Mod(z), "\n")""",
      output = """z = 3+4i Class: complex
Real: 3 Imaginary: 4 Magnitude: 5""",
      lines = listOf(
        "z <- 3 + 4i" to "Creates a complex value with real part 3 and imaginary part 4.",
        "Mod(z)" to "Computes sqrt(3^2 + 4^2) = 5."
      ),
      apps = listOf("Signal processing, Fast Fourier Transforms (`fft()`), electrical engineering"),
      errors = listOf("Writing `3 + i` without a digit (`1i` is required)"),
      practice = listOf("Add `2 + 3i` and `4 - 1i` and print the result."),
      mcqQ = "Which function extracts the imaginary component of `z <- 5 + 7i`?",
      mcqOpts = listOf("Imag(z)", "Im(z)", "i(z)", "Img(z)"),
      mcqCorrect = 1,
      mcqExpl = "`Im(z)` returns the imaginary part (`7`), and `Re(z)` returns the real part."
    ),
    rLesson(
      num = 12,
      level = RLevel.BEGINNER,
      topic = "Type Conversion",
      intro = "Type conversion changes a value from one atomic type to another, either automatically or explicitly.",
      def = "R performs implicit coercion (for example, inside `c()` vectors) and explicit conversion using `as.*()` functions.",
      detail = "When mixed types are combined in a vector via `c()`, R coerces everything to the most flexible common type following the strict hierarchy: `logical -> integer -> numeric (double) -> complex -> character`. To convert explicitly, use `as.numeric()`, `as.integer()`, `as.character()`, or `as.logical()`.",
      points = listOf(
        "Hierarchy: `logical < integer < numeric < complex < character`.",
        "Explicitly converting invalid text like `as.numeric(\"abc\")` produces `NA` with a warning."
      ),
      syntax = """c(1, TRUE, "text")  # All coerced to character
as.numeric("42.5")""",
      exSummary = "Observe implicit coercion in vectors and explicit conversions.",
      program = """mixed <- c(10, TRUE, "20")
cat("Coerced class:", class(mixed), "| Values:", mixed, "\n")
num_val <- as.numeric("42.5")
cat("Converted + 7.5 =", num_val + 7.5, "\n")""",
      output = """Coerced class: character | Values: 10 TRUE 20
Converted + 7.5 = 50""",
      lines = listOf(
        "mixed <- c(10, TRUE, \"20\")" to "Because \"20\" is character, R converts 10 and TRUE to character too.",
        "as.numeric(\"42.5\")" to "Explicitly parses text into numeric 42.5."
      ),
      apps = listOf("Cleaning CSV columns imported as text into numeric metrics"),
      errors = listOf("Ignoring `NAs introduced by coercion` warnings when messy strings exist in numeric columns"),
      practice = listOf("Check `class(c(5L, TRUE, 3.2))` and explain why."),
      mcqQ = "What is the resulting class of `c(TRUE, 5L, 2.5)`?",
      mcqOpts = listOf("logical", "integer", "numeric", "character"),
      mcqCorrect = 2,
      mcqExpl = "In `logical -> integer -> numeric`, `numeric` (double) is the richest type, so all elements become `numeric`."
    ),
    rLesson(
      num = 13,
      level = RLevel.BEGINNER,
      topic = "Operators",
      intro = "Operators are symbols that tell R to perform mathematical, comparative, logical, assignment, or sequence operations.",
      def = "R groups its built-in operators into Arithmetic, Relational, Logical, Assignment, and Special (Miscellaneous) categories, all working element-by-element on vectors.",
      detail = "Unlike C or Java where `+` works only on single numbers, almost every standard operator in R is vectorized. Applying `a + b` or `a > b` evaluates across every corresponding pair of elements automatically.",
      points = listOf(
        "Operators work on single values and full vectors identically.",
        "Standard infix operators with `%...%` (like `%%`, `%/%`, `%in%`) perform special tasks."
      ),
      syntax = """# Arithmetic, Relational, Logical
(a + b) > 10 && is_valid""",
      exSummary = "Combine arithmetic, relational, and logical operators on vectors.",
      program = """x <- c(4, 9, 12)
y <- c(2, 3, 5)
cat("Add:", x + y, "\n")
cat("Compare x > 5:", x > 5, "\n")""",
      output = """Add: 6 12 17
Compare x > 5: FALSE TRUE TRUE""",
      lines = listOf(
        "x + y" to "Adds elements pairwise: 4+2, 9+3, 12+5.",
        "x > 5" to "Checks each element against 5, returning a logical vector."
      ),
      apps = listOf("Vectorized feature engineering and row-level data filtering"),
      errors = listOf("Confusing single `=` (assignment/argument) with double `==` (equality check)"),
      practice = listOf("Compute `(a * 2) > 10` for vector `a <- c(3, 6, 9)`."),
      mcqQ = "Which category of operators checks whether one value equals another?",
      mcqOpts = listOf("Arithmetic", "Relational", "Assignment", "Sequence"),
      mcqCorrect = 1,
      mcqExpl = "Relational operators (`==`, `!=`, `<`, `>`, `<=`, `>=`) compare values and return `TRUE`/`FALSE`."
    ),
    rLesson(
      num = 14,
      level = RLevel.BEGINNER,
      topic = "Arithmetic Operators",
      intro = "Arithmetic operators perform math across scalars, vectors, and matrices.",
      def = "R supports `+` (add), `-` (subtract), `*` (multiply), `/` (divide), `^` or `**` (exponent), `%%` (modulo/remainder), and `%/%` (integer division).",
      detail = "Notice two key differences from Python/C: `%%` is used for modulo (not `%`), `%/%` gives integer floor division (not `//`), and `^` is exponentiation (`2^3 == 8`, unlike C/Python where `^` is bitwise XOR).",
      points = listOf(
        "`17 %% 5` equals `2` (remainder).",
        "`17 %/% 5` equals `3` (integer quotient).",
        "`2 ^ 4` equals `16` (exponent)."
      ),
      syntax = """a + b; a - b; a * b; a / b
a ^ b; a %% b; a %/% b""",
      exSummary = "Evaluate all 7 arithmetic operators cleanly.",
      program = """a <- 17; b <- 5
cat("Add:", a + b, "Sub:", a - b, "Mul:", a * b, "\n")
cat("Div:", a / b, "IntDiv:", a %/% b, "Mod:", a %% b, "\n")
cat("Power 2^5:", 2 ^ 5, "\n")""",
      output = """Add: 22 Sub: 12 Mul: 85
Div: 3.4 IntDiv: 3 Mod: 2
Power 2^5: 32""",
      lines = listOf(
        "a %/% b" to "Computes whole integer division quotient: 17 / 5 -> 3.",
        "a %% b" to "Computes remainder: 17 mod 5 -> 2."
      ),
      apps = listOf("Even/odd tests (`n %% 2 == 0`), financial compounding, unit conversion"),
      errors = listOf("Using `%` instead of `%%` for remainder (invalid in R)"),
      practice = listOf("Split 137 minutes into hours (`%/% 60`) and remaining minutes (`%% 60`)."),
      mcqQ = "What is the result of `19 %/% 4` in R?",
      mcqOpts = listOf("4.75", "3", "4", "Error"),
      mcqCorrect = 2,
      mcqExpl = "`%/%` performs integer division, so `19 %/% 4` equals `4`."
    ),
    rLesson(
      num = 15,
      level = RLevel.BEGINNER,
      topic = "Relational Operators",
      intro = "Relational operators compare numbers or strings and return `TRUE` or `FALSE`.",
      def = "The relational operators in R are `<`, `>`, `<=`, `>=`, `==` (equal to), and `!=` (not equal to).",
      detail = "When applied to vectors, comparisons run element-by-element and produce a logical vector. Strings are compared alphabetically (lexicographically). Always use `is.na(x)`—never `x == NA`—when checking for missing values, because comparing anything with `NA` via `==` returns `NA`!",
      points = listOf(
        "`==` checks equality; `!=` checks inequality.",
        "Vectorized comparisons generate logical masks used for filtering data.",
        "Always check missing values with `is.na(x)`, not `x == NA`."
      ),
      syntax = """x == y; x != y
x < y; x <= y; x > y; x >= y""",
      exSummary = "Compare scalars and vectors with relational operators.",
      program = """temps <- c(18, 25, 31, 22)
cat("Equal 25:", temps == 25, "\n")
cat("Hot (>= 25):", temps >= 25, "\n")
cat("String check:", "apple" < "banana", "\n")""",
      output = """Equal 25: FALSE TRUE FALSE FALSE
Hot (>= 25): FALSE TRUE TRUE FALSE
String check: TRUE""",
      lines = listOf(
        "temps >= 25" to "Evaluates each temperature >= 25 element-by-element.",
        "\"apple\" < \"banana\"" to "Alphabetical comparison returns TRUE."
      ),
      apps = listOf("Data frame row filtering, threshold alerts"),
      errors = listOf("Writing `x = 10` inside `if()` instead of `x == 10`", "Writing `x == NA` instead of `is.na(x)`"),
      practice = listOf("Check which elements in `c(5, 10, 15, 20)` are not equal to `10`."),
      mcqQ = "What does `NA == NA` evaluate to in R?",
      mcqOpts = listOf("TRUE", "FALSE", "NA", "0"),
      mcqCorrect = 2,
      mcqExpl = "Comparing an unknown value `NA` with `==` produces `NA`; use `is.na()` to test for missing values."
    ),
    rLesson(
      num = 16,
      level = RLevel.BEGINNER,
      topic = "Logical Operators",
      intro = "Logical operators combine or negate boolean conditions.",
      def = "R separates element-wise vector logical operators (`&`, `|`, `!`) from single-value short-circuit operators (`&&`, `||`).",
      detail = "Use `&` (element-wise AND) and `|` (element-wise OR) when filtering vectors or data frame columns. Use `&&` and `||` inside `if()` statements, because they expect single scalar booleans and short-circuit immediately when the left side decides the outcome.",
      points = listOf(
        "`!` flips `TRUE` to `FALSE` and `FALSE` to `TRUE`.",
        "`&` and `|` operate across entire vectors element-by-element.",
        "`&&` and `||` require length-1 booleans (strictly enforced in modern R 4.3+)."
      ),
      syntax = """(a > 0) & (a < 10)   # Element-wise vector
if (age >= 18 && has_id)  # Scalar short-circuit""",
      exSummary = "Use vector logical operators and scalar && cleanly.",
      program = """nums <- c(3, 8, 15, 22)
in_range <- (nums >= 5) & (nums <= 20)
cat("Between 5 and 20:", in_range, "\n")
cat("Negated first:", !TRUE, "\n")
cat("Scalar AND:", (10 > 5) && (3 < 9), "\n")""",
      output = """Between 5 and 20: FALSE TRUE TRUE FALSE
Negated first: FALSE
Scalar AND: TRUE""",
      lines = listOf(
        "(nums >= 5) & (nums <= 20)" to "Combines two logical vectors element-by-element.",
        "(10 > 5) && (3 < 9)" to "Evaluates scalar boolean condition with short-circuiting."
      ),
      apps = listOf("Multi-condition data filtering, form validation"),
      errors = listOf("Passing vectors of length > 1 to `&&` or `||` throws an error in modern R"),
      practice = listOf("Filter `c(1, 4, 7, 10, 13)` for numbers `< 5` OR `> 10` using `|`."),
      mcqQ = "Which logical operator should you use to combine two logical vectors element-by-element?",
      mcqOpts = listOf("&&", "&", "||", "and"),
      mcqCorrect = 1,
      mcqExpl = "Single `&` (and `|`) works element-wise across entire vectors; `&&` is strictly for scalar checks."
    ),
    rLesson(
      num = 17,
      level = RLevel.BEGINNER,
      topic = "Assignment Operators in Detail",
      intro = "Understanding local versus parent-scope assignment keeps complex R functions bug-free.",
      def = "Local assignment (`<-`, `=`, `->`) modifies variables in the current environment, while super-assignment (`<<-`, `->>`) searches enclosing parent environments.",
      detail = "When you run `x <- 5` inside a function, it creates a local variable `x` that disappears once the function returns. If you use `x <<- 5` inside a closure or function, R walks upward through parent environments (and eventually the Global Environment) to update `x`—useful for stateful closures/counters, though best used carefully.",
      points = listOf(
        "`<-` / `->` bind in the current scope.",
        "`<<-` / `->>` bind in an enclosing environment.",
        "Prefer returning values cleanly from functions over modifying globals with `<<-`."
      ),
      syntax = """local_var <- 10
parent_var <<- 99""",
      exSummary = "Compare local <- inside a function against parent-scope <<-.",
      program = """counter <- 0
increment <- function() {
  local_copy <- 5
  counter <<- counter + 1
  local_copy
}
val <- increment()
cat("Global counter:", counter, "| Returned local:", val, "\n")""",
      output = """Global counter: 1 | Returned local: 5""",
      lines = listOf(
        "counter <<- counter + 1" to "Updates counter in the enclosing global scope.",
        "local_copy <- 5" to "Stays strictly inside increment()."
      ),
      apps = listOf("Memoization caches and stateful function factories"),
      errors = listOf("Overusing `<<-` makes functions unpredictable and hard to debug"),
      practice = listOf("Write a function with a local variable and verify global scope is unchanged."),
      mcqQ = "What does `<<-` do inside an R function?",
      mcqOpts = listOf(
        "Performs bitwise left shift",
        "Modifies or creates a binding in an enclosing/parent environment",
        "Checks inequality",
        "Deletes the variable"
      ),
      mcqCorrect = 1,
      mcqExpl = "`<<-` is R's super-assignment operator targeting enclosing parent environments."
    ),
    rLesson(
      num = 18,
      level = RLevel.BEGINNER,
      topic = "Special Operators",
      intro = "R includes signature special operators that make sequences, membership tests, matrices, and pipelines concise.",
      def = "Special operators in R include `:` (sequence), `%in%` (set membership), `%*%` (matrix multiplication), and `|>` (native forward pipe, R 4.1+).",
      detail = "`1:5` creates `c(1, 2, 3, 4, 5)`. `x %in% set` returns `TRUE` for elements found inside `set`. `%*%` computes mathematical dot/matrix products instead of element-wise `*`. Since R 4.1.0, `x |> f()` passes `x` cleanly as the first argument to `f()` without external packages.",
      points = listOf(
        "`:` builds integer sequences ascending or descending (`5:1`).",
        "`%in%` tests membership safely even if vectors contain `NA`.",
        "`|>` chains transformations left-to-right natively (R 4.1+)."
      ),
      syntax = """1:5
"R" %in% c("C", "R", "Python")
c(1, 2) %*% c(3, 4)""",
      exSummary = "Use sequence, membership, dot-product, and pipe operators.",
      program = """nums <- 1:4
cat("Sequence:", nums, "\n")
cat("3 in nums:", 3 %in% nums, "\n")
dot <- c(1, 2, 3) %*% c(4, 5, 6)
cat("Dot product:", dot[1, 1], "\n")
cat("Mean via pipe:", nums |> mean(), "\n")""",
      output = """Sequence: 1 2 3 4
3 in nums: TRUE
Dot product: 32
Mean via pipe: 2.5""",
      lines = listOf(
        "nums <- 1:4" to "Generates integers 1, 2, 3, 4.",
        "3 %in% nums" to "Tests whether 3 exists in nums.",
        "c(1, 2, 3) %*% c(4, 5, 6)" to "Computes 1*4 + 2*5 + 3*6 = 32."
      ),
      apps = listOf("Linear algebra (`%*%`), clean Tidyverse/base pipelines (`|>`), category matching (`%in%`)"),
      errors = listOf("Forgetting `%` signs around `in` or `*` (using `*` does element-wise multiply, not matrix multiply)"),
      practice = listOf("Use `|>` to take `c(4, 9, 16)`, compute `sqrt()`, and then `sum()`."),
      mcqQ = "Which operator checks whether items in vector A exist inside vector B?",
      mcqOpts = listOf("==", "%in%", ":", "%/%"),
      mcqCorrect = 1,
      mcqExpl = "`%in%` checks set membership element-by-element."
    ),
    rLesson(
      num = 19,
      level = RLevel.BEGINNER,
      topic = "Operator Precedence",
      intro = "Operator precedence sets the order in which R evaluates mixed expressions.",
      def = "Higher-precedence operators execute before lower-precedence ones; parentheses `()` always take highest priority.",
      detail = "In R, sequence `:` actually binds tighter than `+` and `-`! For instance, `1:3 + 1` means `(1:3) + 1` -> `2 3 4`, NOT `1:4`! Exponentiation `^` is evaluated right-to-left (`2^3^2 == 2^9 == 512`), while most arithmetic operators evaluate left-to-right.",
      points = listOf(
        "Order (high to low): `()`, `^`, `:`, `%%` / `%/%`, `*` / `/`, `+` / `-`, relational (`<`, `==`), `!`, `&` / `&&`, `|` / `||`, `<-`.",
        "Always add parentheses `()` when mixing `:` with arithmetic."
      ),
      syntax = """1:(n - 1)   # Safe
1:n - 1     # Means (1:n) - 1!""",
      exSummary = "Verify precedence pitfalls between :, ^, *, and +.",
      program = """cat("2 + 3 * 4 =", 2 + 3 * 4, "\n")
cat("(2 + 3) * 4 =", (2 + 3) * 4, "\n")
cat("1:3 + 10 =", 1:3 + 10, "\n")
cat("1:(3 + 1) =", 1:(3 + 1), "\n")""",
      output = """2 + 3 * 4 = 14
(2 + 3) * 4 = 20
1:3 + 10 = 11 12 13
1:(3 + 1) = 1 2 3 4""",
      lines = listOf(
        "1:3 + 10" to "`:` binds before `+`, producing 11, 12, 13.",
        "1:(3 + 1)" to "Parentheses force `3 + 1` first, producing 1..4."
      ),
      apps = listOf("Writing bug-free indexing expressions inside loops like `1:(n - 1)`"),
      errors = listOf("Writing `1:length(x) - 1` when you meant `1:(length(x) - 1)`"),
      practice = listOf("Predict `10 - 2^3 * 1` before running it."),
      mcqQ = "What does `1:3 * 2` evaluate to in R?",
      mcqOpts = listOf("1 2 3 4 5 6", "2 4 6", "1 2 6", "Error"),
      mcqCorrect = 1,
      mcqExpl = "`:` has higher precedence than `*`, so `(1:3) * 2` yields `2 4 6`."
    ),
    rLesson(
      num = 20,
      level = RLevel.BEGINNER,
      topic = "Printing Output",
      intro = "R offers flexible functions to print raw objects, clean text messages, or precision-formatted strings.",
      def = "`print()`, `cat()`, `paste()`, and `sprintf()` are the main output functions in R.",
      detail = "`print(x)` displays R structure with `[1]` index markers and supports options like `digits = 3`. `cat(...)` outputs clean plain text without quotes or `[1]`, ideal inside loops or summaries. `sprintf()` gives C-style format control like `%.2f`.",
      points = listOf(
        "`print(x)` returns its argument invisibly and shows `[1]` markers.",
        "`cat(...)` prints clean text directly to console or a file, without quotes.",
        "`sprintf(\"Pi = %.2f\", pi)` formats decimals cleanly."
      ),
      syntax = """print(val)
cat("Value:", val, "\n")
cat(sprintf("Score: %.1f%%\n", 95.67))""",
      exSummary = "Compare print(), cat(), and sprintf() outputs side-by-side.",
      program = """val <- 3.14159
print(val, digits = 3)
cat("Formatted cat:", val, "\n")
cat(sprintf("Precision %.2f\n", val))""",
      output = """[1] 3.14
Formatted cat: 3.14159
Precision 3.14""",
      lines = listOf(
        "print(val, digits = 3)" to "Prints 3 significant digits with `[1]` prefix.",
        "sprintf(\"Precision %.2f\\n\", val)" to "Formats exactly 2 decimal digits."
      ),
      apps = listOf("Logging training metrics, generating formatted receipts and tables"),
      errors = listOf("Trying to pass a `list` or `data.frame` directly to `cat()` fails—use `print()` or `str()` for lists"),
      practice = listOf("Format `accuracy = 0.9467` as `\"Accuracy: 94.7%\"` using `sprintf()`."),
      mcqQ = "Which output function prints text cleanly WITHOUT quotes or `[1]` brackets?",
      mcqOpts = listOf("print()", "cat()", "str()", "show()"),
      mcqCorrect = 1,
      mcqExpl = "`cat()` writes raw unquoted output without `[1]` vector index prefixes."
    ),
    rLesson(
      num = 21,
      level = RLevel.BEGINNER,
      topic = "Taking User Input using readline()",
      intro = "Interactive programs pause to ask users for input before continuing calculations.",
      def = "`readline(prompt = \"...\")` reads a single line of text typed by the user in an interactive R Console and returns it as a character string.",
      detail = "Important practical distinction: in interactive RStudio or R Console sessions, `readline(prompt = \"Enter name: \")` waits for keyboard input. In non-interactive batch scripts (`Rscript`, servers, or Pbrain's Judge0 R compiler), `readline()` returns `\"\"` immediately! For batch/stdin execution, read piped input with `readLines(file(\"stdin\"), n = 1)` (or combine both in a helper!). Notice every input arrives as a `character` string, so wrap numeric input with `as.numeric()`.",
      points = listOf(
        "Interactive console: `name <- readline(prompt = \"Enter name: \")`.",
        "Batch/Rscript stdin: `line <- readLines(file(\"stdin\"), n = 1)`.",
        "All console input starts as `character` and must be converted for arithmetic."
      ),
      syntax = """# Interactive RStudio Console:
age <- as.integer(readline(prompt = "Enter age: "))

# Non-interactive Rscript / Judge0 stdin:
lines <- readLines(file("stdin"), warn = FALSE)""",
      exSummary = "Read user name and age from stdin cleanly and greet the user.",
      program = """con <- file("stdin")
lines <- readLines(con, n = 2, warn = FALSE)
close(con)
user_name <- if (length(lines) >= 1 && nzchar(lines[1])) lines[1] else readline(prompt = "Name: ")
user_age <- if (length(lines) >= 2) as.integer(lines[2]) else 20L
cat("Hello,", user_name, "! Next year you will be", user_age + 1L, "\n")""",
      output = """Hello, Aarav ! Next year you will be 21""",
      stdin = "Aarav\n20",
      lines = listOf(
        "readLines(con, n = 2, warn = FALSE)" to "Reads two lines cleanly from piped stdin when running via Rscript/Judge0.",
        "as.integer(lines[2])" to "Converts text \"20\" into integer 20 so `+ 1L` works."
      ),
      apps = listOf("Interactive CLI wizards, console quizzes, parameterized batch scripts"),
      errors = listOf("Doing `readline() + 5` fails because `readline()` returns text—wrap with `as.numeric()`"),
      practice = listOf("Read two numbers from stdin and print their product."),
      mcqQ = "What data type does `readline()` ALWAYS return in R?",
      mcqOpts = listOf("numeric", "integer", "character", "logical"),
      mcqCorrect = 2,
      mcqExpl = "`readline()` always returns a `character` string, even if the user types digits."
    ),
    rLesson(
      num = 22,
      level = RLevel.BEGINNER,
      topic = "Type Conversion: as.numeric(), as.integer(), as.character()",
      intro = "Explicit conversion functions safely transform text inputs and numbers between formats.",
      def = "R provides `as.numeric()`, `as.integer()`, and `as.character()` to convert vectors from one data type to another.",
      detail = "`as.numeric(\"99.5\")` converts text to floating-point numeric. `as.integer(9.8)` truncates (drops, does not round!) the decimal toward zero, giving `9L`. `as.character(123)` turns numbers into text for labels or IDs. Note that converting logical `TRUE`/`FALSE` with `as.numeric()` produces `1`/`0`.",
      points = listOf(
        "`as.integer(3.9)` yields `3L` (truncation, not rounding).",
        "`as.numeric(TRUE)` is `1`; `as.numeric(FALSE)` is `0`.",
        "Non-numeric text like `as.numeric(\"abc\")` produces `NA`."
      ),
      syntax = """as.numeric(x)
as.integer(x)
as.character(x)""",
      exSummary = "Convert between string, double, and integer types and inspect results.",
      program = """price_txt <- "199.75"
price_num <- as.numeric(price_txt)
price_whole <- as.integer(price_num)
label <- paste0("$", as.character(price_whole))
cat("Numeric:", price_num, "| Whole:", price_whole, "| Label:", label, "\n")""",
      output = """Numeric: 199.75 | Whole: 199 | Label: $199""",
      lines = listOf(
        "as.numeric(price_txt)" to "Parses \"199.75\" into numeric 199.75.",
        "as.integer(price_num)" to "Truncates 199.75 to integer 199L."
      ),
      apps = listOf("Parsing user inputs, converting numeric zip codes to text labels"),
      errors = listOf("Expecting `as.integer(3.9)` to round to 4—use `round(3.9)` first if rounding is desired"),
      practice = listOf("Convert `c(\"10\", \"20\", \"30\")` into numeric and calculate its sum."),
      mcqQ = "What does `as.integer(7.9)` return in R?",
      mcqOpts = listOf("8", "7", "7.9", "NA"),
      mcqCorrect = 1,
      mcqExpl = "`as.integer()` truncates decimals toward zero, returning `7` (`7L`)."
    ),
    rLesson(
      num = 23,
      level = RLevel.BEGINNER,
      topic = "Basic Calculations",
      intro = "R doubles as a supercharged scientific calculator over single values and data vectors.",
      def = "Basic calculations combine arithmetic operators, precedence rules, and built-in vector aggregators like `sum()`, `mean()`, `min()`, and `max()`.",
      detail = "Instead of writing loops to total expenses or find top scores, pass the entire numeric vector straight into `sum()`, `prod()`, `min()`, `max()`, `range()`, or `mean()`.",
      points = listOf(
        "`sum()`, `mean()`, `min()`, `max()` aggregate numeric vectors in one call.",
        "`cumsum()` calculates running cumulative totals."
      ),
      syntax = """total <- sum(prices)
avg <- mean(prices)""",
      exSummary = "Calculate bill total, average item price, discount, and net payable.",
      program = """items <- c(120, 250, 80, 150)
subtotal <- sum(items)
discount <- subtotal * 0.10
final_bill <- subtotal - discount
cat("Subtotal:", subtotal, "Discount:", discount, "Payable:", final_bill, "\n")
cat("Min:", min(items), "Max:", max(items), "Avg:", mean(items), "\n")""",
      output = """Subtotal: 600 Discount: 60 Payable: 540
Min: 80 Max: 250 Avg: 150""",
      lines = listOf(
        "subtotal <- sum(items)" to "Adds all four vector prices into 600.",
        "discount <- subtotal * 0.10" to "Computes 10% discount."
      ),
      apps = listOf("Billing summaries, GPA calculators, descriptive KPIs"),
      errors = listOf("Any `NA` element in a vector makes `sum(v)` return `NA` unless `na.rm = TRUE` is passed"),
      practice = listOf("Compute the average and running total (`cumsum`) of daily step counts."),
      mcqQ = "Which function calculates the running cumulative sum of a numeric vector?",
      mcqOpts = listOf("runsum()", "cumsum()", "totalsum()", "sum()"),
      mcqCorrect = 1,
      mcqExpl = "`cumsum()` returns a vector of cumulative sums at each position."
    ),
    rLesson(
      num = 24,
      level = RLevel.BEGINNER,
      topic = "Working with Strings",
      intro = "R includes handy base tools for joining, slicing, searching, and changing text case.",
      def = "Base string helpers include `paste()`, `paste0()`, `nchar()`, `toupper()`, `tolower()`, `substr()`, and `strsplit()`.",
      detail = "Every string function in R is vectorized: passing a vector of 100 names to `toupper(names)` converts all 100 names simultaneously without writing a loop! Notice `substr(text, start, stop)` uses 1-based inclusive indices.",
      points = listOf(
        "`paste(..., sep = \" \")` adds a separator; `paste0(...)` joins tightly with none.",
        "`substr(x, 1, 3)` extracts characters 1 through 3 (inclusive).",
        "`toupper()` and `tolower()` normalize casing."
      ),
      syntax = """toupper(s); tolower(s)
substr(s, start = 1, stop = 4)""",
      exSummary = "Transform case, extract substrings, and build formatted tags.",
      program = """title <- "Pbrain R Studio"
cat("Upper:", toupper(title), "\n")
cat("Lower:", tolower(title), "\n")
cat("Slice(1..6):", substr(title, 1, 6), "\n")
cat("Tag:", paste0("#", gsub(" ", "_", tolower(title))), "\n")""",
      output = """Upper: PBRAIN R STUDIO
Lower: pbrain r studio
Slice(1..6): Pbrain
Tag: #pbrain_r_studio""",
      lines = listOf(
        "substr(title, 1, 6)" to "Extracts characters 1 through 6 inclusive.",
        "gsub(\" \", \"_\", ...)" to "Replaces all spaces with underscores."
      ),
      apps = listOf("Cleaning messy customer names, building slugs, parsing log IDs"),
      errors = listOf("Using `substr(s, 0, 5)` thinking indexing starts at 0—R uses 1-based positions"),
      practice = listOf("Extract the domain name or initials from a full name string."),
      mcqQ = "What does `paste0(\"R\", \"4\", \".\", \"6\")` produce?",
      mcqOpts = listOf("R 4 . 6", "R4.6", "R.4.6", "Error"),
      mcqCorrect = 1,
      mcqExpl = "`paste0()` concatenates its arguments with an empty separator `\"\"`."
    ),
    rLesson(
      num = 25,
      level = RLevel.BEGINNER,
      topic = "Basic Mathematical Functions",
      intro = "R ships with dozens of vectorized mathematical functions for rounding, roots, powers, logs, and trigonometry.",
      def = "Built-in math functions operate element-wise over both single numbers and entire vectors.",
      detail = "Key functions include `abs()` (absolute value), `sqrt()` (square root), `ceiling()` (round up), `floor()` (round down), `round(x, digits)` (nearest n decimals), `log()` (natural log ln), `log10()`, `log2()`, `exp()` (e^x), and `sin()`/`cos()`/`tan()` (in radians). Special constant `pi` is built in.",
      points = listOf(
        "`round(3.1459, 2)` rounds to 2 decimals (`3.15`).",
        "`ceiling(4.1)` is `5`; `floor(4.9)` is `4`.",
        "`log(x)` is natural logarithm (base e); use `log10(x)` for base 10."
      ),
      syntax = """abs(x); sqrt(x); ceiling(x); floor(x)
round(x, 2); log(x); log10(x); exp(x)""",
      exSummary = "Apply R's core mathematical functions to numbers and vectors.",
      program = """nums <- c(-4.2, 9.0, 16.0)
cat("Abs:", abs(nums), "\n")
cat("Ceiling/Floor of 4.6:", ceiling(4.6), floor(4.6), "\n")
cat("Sqrt 16:", sqrt(16), "| log10(1000):", log10(1000), "\n")
cat("Round pi(3):", round(pi, 3), "| sin(pi/2):", sin(pi / 2), "\n")""",
      output = """Abs: 4.2 9 16
Ceiling/Floor of 4.6: 5 4
Sqrt 16: 4 | log10(1000): 3
Round pi(3): 3.142 | sin(pi/2): 1""",
      lines = listOf(
        "ceiling(4.6)" to "Rounds upward to next whole number 5.",
        "log10(1000)" to "Base-10 logarithm of 1000 equals 3.",
        "sin(pi / 2)" to "Computes sine of pi/2 radians = 1."
      ),
      apps = listOf("Log transformations in regression, geometry, normalized scaling"),
      errors = listOf("Passing degrees to `sin(90)`—R trigonometric functions take radians (`90 * pi / 180`)"),
      practice = listOf("Compute `sqrt()`, `ceiling()`, and `floor()` on `c(2.3, 7.8, 15.1)`."),
      mcqQ = "What does `log(x)` compute by default in R when no base argument is given?",
      mcqOpts = listOf("Base 10 logarithm", "Base 2 logarithm", "Natural logarithm (base e)", "Antilogarithm"),
      mcqCorrect = 2,
      mcqExpl = "In R, `log(x)` defaults to the natural logarithm (`base = exp(1)`)."
    )
  )
}
