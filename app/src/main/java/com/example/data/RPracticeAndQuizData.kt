package com.example.data

import com.example.model.RLevel
import com.example.model.RPracticeDifficulty
import com.example.model.RPracticeProblem
import com.example.model.RQuizQuestion
import com.example.model.RTestCase

object RPracticeAndQuizData {

  val practiceProblems: List<RPracticeProblem> = listOf(
    RPracticeProblem(
      id = "r_prac_01",
      title = "Vector Sum and Rounded Mean",
      difficulty = RPracticeDifficulty.EASY,
      topicTag = "Vectors",
      problemDescription = "Read space-separated numbers from line 1 of stdin and print their sum and mean (rounded to 2 decimal places) separated by a space.",
      inputFormat = "One line containing space-separated numbers.",
      outputFormat = "Two numbers: sum and rounded mean separated by a single space.",
      sampleInput = "10 20 30 40",
      sampleOutput = "100 25",
      starterCode = """lines <- readLines(file("stdin"), warn = FALSE)
nums <- as.numeric(strsplit(trimws(lines[1]), "\\s+")[[1]])
cat(sum(nums), round(mean(nums), 2), "\n")""",
      hint = "Use strsplit(trimws(lines[1]), \"\\\\s+\")[[1]] and as.numeric(), then sum() and round(mean(), 2).",
      testCases = listOf(
        RTestCase("Case 1", "10 20 30 40", "100 25"),
        RTestCase("Case 2", "5 15 25", "45 15"),
        RTestCase("Case 3", "10 11 12", "33 11")
      )
    ),
    RPracticeProblem(
      id = "r_prac_02",
      title = "Celsius to Fahrenheit Scalar",
      difficulty = RPracticeDifficulty.EASY,
      topicTag = "Arithmetic",
      problemDescription = "Read a single Celsius temperature from stdin and convert it to Fahrenheit rounded to 1 decimal place.",
      inputFormat = "Single numeric value C.",
      outputFormat = "Single numeric value F.",
      sampleInput = "37",
      sampleOutput = "98.6",
      starterCode = """lines <- readLines(file("stdin"), warn = FALSE)
c_val <- as.numeric(trimws(lines[1]))
f_val <- (c_val * 9 / 5) + 32
cat(round(f_val, 1), "\n")""",
      hint = "Formula: F = (C * 9 / 5) + 32.",
      testCases = listOf(
        RTestCase("Body Temp", "37", "98.6"),
        RTestCase("Freezing", "0", "32"),
        RTestCase("Boiling", "100", "212")
      )
    ),
    RPracticeProblem(
      id = "r_prac_03",
      title = "Even or Odd Number Checker",
      difficulty = RPracticeDifficulty.EASY,
      topicTag = "Conditionals",
      problemDescription = "Read an integer N from stdin and print Even if divisible by 2, otherwise Odd.",
      inputFormat = "Single integer N.",
      outputFormat = "Even or Odd",
      sampleInput = "42",
      sampleOutput = "Even",
      starterCode = """lines <- readLines(file("stdin"), warn = FALSE)
n <- as.integer(trimws(lines[1]))
if (n %% 2 == 0) {
  cat("Even\n")
} else {
  cat("Odd\n")
}""",
      hint = "Remember modulo in R is %% (not %).",
      testCases = listOf(
        RTestCase("Even", "42", "Even"),
        RTestCase("Odd", "19", "Odd"),
        RTestCase("Zero", "0", "Even")
      )
    ),
    RPracticeProblem(
      id = "r_prac_04",
      title = "Factorial Calculator",
      difficulty = RPracticeDifficulty.EASY,
      topicTag = "Loops & Functions",
      problemDescription = "Read a non-negative integer N and compute N! using a loop or recursion.",
      inputFormat = "Integer N >= 0.",
      outputFormat = "Single integer N!.",
      sampleInput = "5",
      sampleOutput = "120",
      starterCode = """lines <- readLines(file("stdin"), warn = FALSE)
n <- as.integer(trimws(lines[1]))
fact <- if (n <= 1) 1 else prod(1:n)
cat(fact, "\n")""",
      hint = "Base case 0! = 1 and 1! = 1; for n > 1, prod(1:n) or a loop works cleanly.",
      testCases = listOf(
        RTestCase("5!", "5", "120"),
        RTestCase("0!", "0", "1"),
        RTestCase("6!", "6", "720")
      )
    ),
    RPracticeProblem(
      id = "r_prac_05",
      title = "Count Elements Above Average",
      difficulty = RPracticeDifficulty.MEDIUM,
      topicTag = "Logical Indexing",
      problemDescription = "Read space-separated numbers from stdin and print how many values are strictly greater than the vector's mean.",
      inputFormat = "One line of space-separated numbers.",
      outputFormat = "Integer count.",
      sampleInput = "10 20 30 40 50",
      sampleOutput = "2",
      starterCode = """lines <- readLines(file("stdin"), warn = FALSE)
v <- as.numeric(strsplit(trimws(lines[1]), "\\s+")[[1]])
cat(sum(v > mean(v)), "\n")""",
      hint = "Logical vector (v > mean(v)) turns TRUE/FALSE into 1/0 inside sum().",
      testCases = listOf(
        RTestCase("Case 1", "10 20 30 40 50", "2"),
        RTestCase("All Equal", "5 5 5", "0"),
        RTestCase("Skewed", "1 2 3 100", "1")
      )
    ),
    RPracticeProblem(
      id = "r_prac_06",
      title = "Matrix Row Sums",
      difficulty = RPracticeDifficulty.MEDIUM,
      topicTag = "Matrices",
      problemDescription = "Read 4 numbers from line 1, build a 2x2 matrix row-by-row, and print its two row sums separated by a space.",
      inputFormat = "4 space-separated numbers on one line.",
      outputFormat = "Two row sums separated by a space.",
      sampleInput = "1 2 3 4",
      sampleOutput = "3 7",
      starterCode = """lines <- readLines(file("stdin"), warn = FALSE)
vals <- as.numeric(strsplit(trimws(lines[1]), "\\s+")[[1]])
m <- matrix(vals, nrow = 2, ncol = 2, byrow = TRUE)
cat(rowSums(m), "\n")""",
      hint = "Pass byrow = TRUE to matrix() and aggregate via rowSums(m).",
      testCases = listOf(
        RTestCase("1..4", "1 2 3 4", "3 7"),
        RTestCase("Tens", "10 20 30 40", "30 70"),
        RTestCase("Zeros", "0 5 0 9", "5 9")
      )
    ),
    RPracticeProblem(
      id = "r_prac_07",
      title = "String Vowel Counter",
      difficulty = RPracticeDifficulty.MEDIUM,
      topicTag = "Strings & Regex",
      problemDescription = "Read a line of text and count total vowels (a, e, i, o, u, case-insensitive).",
      inputFormat = "Single string line.",
      outputFormat = "Integer count of vowels.",
      sampleInput = "Pbrain R Studio",
      sampleOutput = "5",
      starterCode = """lines <- readLines(file("stdin"), warn = FALSE)
chars <- strsplit(tolower(lines[1]), "")[[1]]
cat(sum(chars %in% c("a", "e", "i", "o", "u")), "\n")""",
      hint = "Split tolower(lines[1]) by \"\" and count %in% vowel vector.",
      testCases = listOf(
        RTestCase("Phrase", "Pbrain R Studio", "5"),
        RTestCase("All Vowels", "AEIOU", "5"),
        RTestCase("Consonants", "rhythm", "0")
      )
    ),
    RPracticeProblem(
      id = "r_prac_08",
      title = "Safe Mean Ignoring NA",
      difficulty = RPracticeDifficulty.MEDIUM,
      topicTag = "Missing Values",
      problemDescription = "Read space-separated tokens that may contain 'NA' and print the mean of valid numeric values rounded to 2 decimals.",
      inputFormat = "Tokens separated by spaces (e.g., 10 NA 20 30).",
      outputFormat = "Mean excluding NA values.",
      sampleInput = "10 NA 20 30",
      sampleOutput = "20",
      starterCode = """lines <- readLines(file("stdin"), warn = FALSE)
tokens <- strsplit(trimws(lines[1]), "\\s+")[[1]]
nums <- suppressWarnings(as.numeric(tokens))
cat(round(mean(nums, na.rm = TRUE), 2), "\n")""",
      hint = "as.numeric(\"NA\") yields numeric NA; pass na.rm = TRUE to mean().",
      testCases = listOf(
        RTestCase("With NA", "10 NA 20 30", "20"),
        RTestCase("Multiple NA", "NA 5 NA 15", "10"),
        RTestCase("No NA", "4 8 12", "8")
      )
    ),
    RPracticeProblem(
      id = "r_prac_09",
      title = "Linear Regression Prediction",
      difficulty = RPracticeDifficulty.HARD,
      topicTag = "Regression",
      problemDescription = "Line 1 has 3 x-values, Line 2 has 3 y-values, Line 3 has a target x. Fit lm(y ~ x) and print predicted y rounded to 1 decimal.",
      inputFormat = "3 lines: x vector, y vector, target x.",
      outputFormat = "Predicted numeric y rounded to 1 decimal.",
      sampleInput = "1 2 3\n2 4 6\n5",
      sampleOutput = "10",
      starterCode = """lines <- readLines(file("stdin"), warn = FALSE)
x <- as.numeric(strsplit(trimws(lines[1]), "\\s+")[[1]])
y <- as.numeric(strsplit(trimws(lines[2]), "\\s+")[[1]])
target <- as.numeric(trimws(lines[3]))
fit <- lm(y ~ x)
pred <- predict(fit, newdata = data.frame(x = target))
cat(round(pred, 1), "\n")""",
      hint = "Build lm(y ~ x) and pass data.frame(x = target) to predict().",
      testCases = listOf(
        RTestCase("Doubles", "1 2 3\n2 4 6\n5", "10"),
        RTestCase("Line Intercept", "1 2 3\n3 5 7\n4", "9"),
        RTestCase("Negative Slope", "1 2 3\n10 8 6\n4", "4")
      )
    ),
    RPracticeProblem(
      id = "r_prac_10",
      title = "Euclidean Distance Helper",
      difficulty = RPracticeDifficulty.HARD,
      topicTag = "Functions & Math",
      problemDescription = "Read two 2D points (x1 y1 x2 y2) from line 1 and print Euclidean distance rounded to 2 decimals.",
      inputFormat = "4 space-separated numbers: x1 y1 x2 y2.",
      outputFormat = "Distance rounded to 2 decimal places.",
      sampleInput = "0 0 3 4",
      sampleOutput = "5",
      starterCode = """lines <- readLines(file("stdin"), warn = FALSE)
p <- as.numeric(strsplit(trimws(lines[1]), "\\s+")[[1]])
dist <- sqrt((p[3] - p[1])^2 + (p[4] - p[2])^2)
cat(round(dist, 2), "\n")""",
      hint = "sqrt((x2 - x1)^2 + (y2 - y1)^2).",
      testCases = listOf(
        RTestCase("3-4-5 Triangle", "0 0 3 4", "5"),
        RTestCase("Zero Dist", "2 5 2 5", "0"),
        RTestCase("Unit Diagonal", "0 0 1 1", "1.41")
      )
    )
  )

  val quizQuestions: List<RQuizQuestion> = listOf(
    // ---- BEGINNER (20) ----
    RQuizQuestion("r_q_b01", RLevel.BEGINNER, "History",
      "At which university did Ross Ihaka and Robert Gentleman develop R?",
      null, listOf("Stanford University", "University of Auckland", "Oxford University", "MIT"), 1,
      "R began in the Department of Statistics at the University of Auckland, New Zealand."),
    RQuizQuestion("r_q_b02", RLevel.BEGINNER, "History",
      "R is an open-source dialect and successor inspired by which earlier Bell Labs language?",
      null, listOf("C", "S", "MATLAB", "Fortran"), 1,
      "R was modeled after John Chambers' S statistical programming language."),
    RQuizQuestion("r_q_b03", RLevel.BEGINNER, "Ecosystem",
      "What does CRAN stand for?",
      null, listOf("Comprehensive R Archive Network", "Central R Analytics Node", "Core R API Network", "Common R Algorithm Name"), 0,
      "CRAN is the Comprehensive R Archive Network hosting R distributions and 20,000+ packages."),
    RQuizQuestion("r_q_b04", RLevel.BEGINNER, "Ecosystem",
      "In 2022, RStudio PBC rebranded to which company name?",
      null, listOf("CRAN Inc.", "Posit", "DataVerse", "TidyCorp"), 1,
      "RStudio PBC renamed itself to Posit PBC to support both R and Python."),
    RQuizQuestion("r_q_b05", RLevel.BEGINNER, "Ecosystem",
      "Which verified version was released on October 29, 2026 ('Diversified Portfolio') as the current stable R release?",
      null, listOf("R 3.6.3", "R 4.0.0", "R 4.6.2", "R 5.1.0"), 2,
      "R 4.6.2 ('Diversified Portfolio') was released on October 29, 2026 on CRAN."),
    RQuizQuestion("r_q_b06", RLevel.BEGINNER, "RStudio IDE",
      "Which shortcut executes the currently selected line(s) in an RStudio script on Windows/Linux?",
      null, listOf("Alt + R", "Ctrl + Enter", "F5", "Shift + Space"), 1,
      "Ctrl+Enter (Cmd+Return on macOS) sends the current or selected lines directly to the R Console."),
    RQuizQuestion("r_q_b07", RLevel.BEGINNER, "Comments",
      "Which symbol begins a comment in R?",
      null, listOf("//", "#", "/*", "--"), 1,
      "R uses `#` to start comments until the end of the line."),
    RQuizQuestion("r_q_b08", RLevel.BEGINNER, "Assignment",
      "Which assignment operator is idiomatic standard style in R?",
      null, listOf(":=", "<-", "=>", "=="), 1,
      "Leftward arrow `<-` is the canonical assignment operator in R."),
    RQuizQuestion("r_q_b09", RLevel.BEGINNER, "Data Types",
      "What is `class(42L)` in R?",
      null, listOf("numeric", "integer", "double", "long"), 1,
      "The `L` suffix tells R to store `42L` as a 32-bit `integer`."),
    RQuizQuestion("r_q_b10", RLevel.BEGINNER, "Data Types",
      "What does `typeof(42)` return in R?",
      null, listOf("integer", "double", "float", "numeric"), 1,
      "Without `L`, numbers default internally to `\"double\"` (`class == \"numeric\"`)."),
    RQuizQuestion("r_q_b11", RLevel.BEGINNER, "Operators",
      "What is the result of `10 %% 3` in R?",
      null, listOf("3.33", "3", "1", "Error"), 2,
      "`%%` is R's modulo operator, returning remainder 1."),
    RQuizQuestion("r_q_b12", RLevel.BEGINNER, "Operators",
      "What does `2 ^ 4` evaluate to in R?",
      null, listOf("6 (XOR)", "16 (Exponent)", "8", "Error"), 1,
      "In R, `^` performs exponentiation (`2^4 = 16`)."),
    RQuizQuestion("r_q_b13", RLevel.BEGINNER, "Logical",
      "Which boolean literals are valid reserved keywords in R?",
      null, listOf("true / false", "True / False", "TRUE / FALSE", "1L / 0L only"), 2,
      "R requires full uppercase `TRUE` and `FALSE`."),
    RQuizQuestion("r_q_b14", RLevel.BEGINNER, "Output",
      "How does `cat(\"Hi\", 5)` differ from `print(\"Hi\")`?",
      null, listOf(
        "cat() prints raw text without quotes or [1] index",
        "print() skips newlines",
        "cat() returns a matrix",
        "They are identical"
      ), 0,
      "`cat()` formats clean unquoted output without `[1]` markers."),
    RQuizQuestion("r_q_b15", RLevel.BEGINNER, "Input",
      "What return type does `readline()` produce?",
      null, listOf("numeric", "integer", "character", "logical"), 2,
      "`readline()` always returns a `character` string."),
    RQuizQuestion("r_q_b16", RLevel.BEGINNER, "Coercion",
      "What does `as.integer(9.9)` return?",
      null, listOf("10", "9", "9.9", "NA"), 1,
      "`as.integer()` truncates decimals toward zero, producing `9`."),
    RQuizQuestion("r_q_b17", RLevel.BEGINNER, "Strings",
      "Which function counts characters inside a single string `\"Pbrain\"`?",
      null, listOf("length()", "size()", "nchar()", "count()"), 2,
      "`nchar(\"Pbrain\")` returns `6`, whereas `length(\"Pbrain\")` returns `1`."),
    RQuizQuestion("r_q_b18", RLevel.BEGINNER, "Precedence",
      "What does `1:3 + 5` evaluate to in R?",
      "1:3 + 5", listOf("1 2 8", "6 7 8", "1 2 3 4 5 6 7 8", "Error"), 1,
      "`:` binds tighter than `+`, so `(1:3) + 5 = 6 7 8`."),
    RQuizQuestion("r_q_b19", RLevel.BEGINNER, "Special Operators",
      "What does `\"R\" %in% c(\"C\", \"R\", \"Go\")` return?",
      null, listOf("2", "TRUE", "\"R\"", "FALSE"), 1,
      "`%in%` returns logical `TRUE` when the left value matches an element on the right."),
    RQuizQuestion("r_q_b20", RLevel.BEGINNER, "Math Functions",
      "What is `ceiling(3.1)` in R?",
      null, listOf("3", "4", "3.1", "0"), 1,
      "`ceiling()` rounds up to the nearest whole number (`4`)."),

    // ---- INTERMEDIATE (20) ----
    RQuizQuestion("r_q_i01", RLevel.INTERMEDIATE, "Conditionals",
      "Which vectorized function evaluates element-wise conditions over an entire vector?",
      null, listOf("if-else", "ifelse()", "switch()", "for-if"), 1,
      "`ifelse(cond, yes, no)` evaluates each element independently."),
    RQuizQuestion("r_q_i02", RLevel.INTERMEDIATE, "Switch",
      "What does `switch(\"b\", a = 10, b = 20, 99)` return?",
      null, listOf("10", "20", "99", "NULL"), 1,
      "Character `switch()` matches exact named key `b = 20`."),
    RQuizQuestion("r_q_i03", RLevel.INTERMEDIATE, "Loops",
      "Which keyword skips the rest of the current loop iteration in R?",
      null, listOf("continue", "skip", "next", "pass"), 2,
      "R uses `next` (not `continue`) to advance to the next iteration."),
    RQuizQuestion("r_q_i04", RLevel.INTERMEDIATE, "Loops",
      "Which loop executes indefinitely until an explicit `break` is reached?",
      null, listOf("do-while", "repeat", "loop", "until"), 1,
      "`repeat { ... if (...) break }` loops until broken explicitly."),
    RQuizQuestion("r_q_i05", RLevel.INTERMEDIATE, "Functions",
      "What does a function return if it has no explicit `return()` call?",
      null, listOf("Always NULL", "Last evaluated expression", "First argument", "Throws error"), 1,
      "R implicitly returns the final evaluated expression of the function body."),
    RQuizQuestion("r_q_i06", RLevel.INTERMEDIATE, "Recursion",
      "Which helper invokes the active function recursively regardless of variable renaming?",
      null, listOf("Self()", "Recall()", "This()", "Again()"), 1,
      "`Recall(...)` calls the currently executing function reliably."),
    RQuizQuestion("r_q_i07", RLevel.INTERMEDIATE, "Vectors",
      "What is the first element index of vector `v` in R?",
      null, listOf("v[0]", "v[1]", "v[-1]", "v.first()"), 1,
      "R uses 1-based indexing (`v[1]` is the first element)."),
    RQuizQuestion("r_q_i08", RLevel.INTERMEDIATE, "Vectors",
      "What does `c(10, 20, 30, 40)[-2]` return?",
      null, listOf("30", "10 30 40", "20 30 40", "10 20"), 1,
      "Negative index `-2` excludes the 2nd element (`20`), leaving `10 30 40`."),
    RQuizQuestion("r_q_i09", RLevel.INTERMEDIATE, "Vector Recycling",
      "What is `c(1, 2, 3, 4) + c(10, 20)` in R?",
      null, listOf("11 22", "11 22 13 24", "Error", "11 22 3 4"), 1,
      "R recycles `c(10, 20)` twice giving `11 22 13 24`."),
    RQuizQuestion("r_q_i10", RLevel.INTERMEDIATE, "Matrices",
      "How does `matrix(1:4, nrow = 2)` fill values by default?",
      null, listOf(
        "Row 1: 1, 2; Row 2: 3, 4",
        "Col 1: 1, 2; Col 2: 3, 4",
        "Diagonally",
        "Randomly"
      ), 1,
      "Matrices fill column-by-column unless `byrow = TRUE` is passed."),
    RQuizQuestion("r_q_i11", RLevel.INTERMEDIATE, "Matrices",
      "How do you select all rows of column 3 from matrix `m`?",
      null, listOf("m[3, ]", "m[, 3]", "m[3]", "m$3"), 1,
      "`m[, 3]` leaves the row slot empty to fetch column 3 across all rows."),
    RQuizQuestion("r_q_i12", RLevel.INTERMEDIATE, "Matrices",
      "What does `A %*% B` perform on matrices?",
      null, listOf("Element-wise multiplication", "True matrix dot multiplication", "Modulo", "Transpose"), 1,
      "`%*%` computes mathematical matrix multiplication."),
    RQuizQuestion("r_q_i13", RLevel.INTERMEDIATE, "Arrays",
      "How many dimensions does `array(1:24, dim = c(2, 3, 4))` have?",
      null, listOf("2", "3", "4", "24"), 1,
      "`dim` vector has length 3 (2 rows × 3 columns × 4 layers)."),
    RQuizQuestion("r_q_i14", RLevel.INTERMEDIATE, "Lists",
      "Given `x <- list(a = 1:3, b = \"hi\")`, which returns the numeric vector `1:3` (not wrapped in a list)?",
      null, listOf("x[1]", "x[[1]]", "x[[\"1\"]]", "x(1)"), 1,
      "`[[]]` (or `${'$'}a`) unwraps and returns the inner element itself."),
    RQuizQuestion("r_q_i15", RLevel.INTERMEDIATE, "Factors",
      "How do you safely retrieve true numbers from `f <- factor(c(\"100\", \"200\"))`?",
      null, listOf("as.numeric(f)", "as.numeric(as.character(f))", "levels(f)", "unfactor(f)"), 1,
      "Direct `as.numeric(f)` returns level IDs `1, 2`; convert `as.character(f)` first."),
    RQuizQuestion("r_q_i16", RLevel.INTERMEDIATE, "Data Frames",
      "Which function inspects column names, types, and sample values of a data.frame concisely?",
      null, listOf("str()", "len()", "shape()", "cols()"), 0,
      "`str(df)` prints structure, row/column dimensions, and column classes concisely."),
    RQuizQuestion("r_q_i17", RLevel.INTERMEDIATE, "Data Frames",
      "How do you remove column `temp` from data frame `df`?",
      null, listOf("df${'$'}temp <- NULL", "df${'$'}temp <- NA", "del(df${'$'}temp)", "rm(df${'$'}temp)"), 0,
      "Assigning `NULL` removes the column completely from `df`."),
    RQuizQuestion("r_q_i18", RLevel.INTERMEDIATE, "Data Frames",
      "Which expression sorts `df` ascending by column `age`?",
      null, listOf("sort(df${'$'}age)", "df[order(df${'$'}age), ]", "df[, order(df${'$'}age)]", "arrange(df${'$'}age)"), 1,
      "`order()` produces sorted row indices to reorder rows in `df[idx, ]`."),
    RQuizQuestion("r_q_i19", RLevel.INTERMEDIATE, "Vectors",
      "Which function finds index positions where `x > 50` is TRUE?",
      null, listOf("where()", "which()", "index()", "match_true()"), 1,
      "`which(x > 50)` returns the exact integer indices where condition holds."),
    RQuizQuestion("r_q_i20", RLevel.INTERMEDIATE, "Functions",
      "Why is `seq_along(x)` safer than `1:length(x)` in a `for` loop?",
      null, listOf(
        "seq_along skips odd indices",
        "When x has length 0, seq_along(x) yields empty integer(0) instead of c(1, 0)",
        "It uses 0-based counting",
        "No difference"
      ), 1,
      "`1:0` loops twice over 1 and 0, whereas `seq_along(numeric(0))` runs zero times safely."),

    // ---- ADVANCED (20) ----
    RQuizQuestion("r_q_a01", RLevel.ADVANCED, "Apply Family",
      "What type does `lapply()` ALWAYS return?",
      null, listOf("vector", "list", "matrix", "data.frame"), 1,
      "`lapply()` always returns a `list` of the same length as input."),
    RQuizQuestion("r_q_a02", RLevel.ADVANCED, "Apply Family",
      "What does `MARGIN = 2` indicate in `apply(mat, MARGIN = 2, mean)`?",
      null, listOf("Apply across rows", "Apply down each column", "Apply diagonally", "Ignore matrix dimensions"), 1,
      "`1` indicates rows and `2` indicates columns."),
    RQuizQuestion("r_q_a03", RLevel.ADVANCED, "Apply Family",
      "Why is `vapply()` preferred over `sapply()` inside production R code?",
      null, listOf(
        "vapply() forces strict output type/length via FUN.VALUE",
        "vapply() works on matrices only",
        "sapply() is deprecated",
        "vapply() ignores NAs automatically"
      ), 0,
      "`vapply()` prevents silent list/vector shape surprises."),
    RQuizQuestion("r_q_a04", RLevel.ADVANCED, "Functional R",
      "What shorthand for anonymous functions was introduced in R 4.1.0?",
      null, listOf("fn(x) -> x+1", "\\(x) x + 1", "x => x + 1", "@(x) x + 1"), 1,
      "`\\(x) ...` is R 4.1+'s concise syntax for `function(x) ...`."),
    RQuizQuestion("r_q_a05", RLevel.ADVANCED, "Scoping",
      "In R's lexical scoping, where are free variables inside a function resolved?",
      null, listOf(
        "Where the function is called (call stack)",
        "Where the function was defined (enclosing environment)",
        "Only in Base R",
        "In alphabetical order"
      ), 1,
      "Lexical scoping looks up unbound symbols in the enclosing definition environment."),
    RQuizQuestion("r_q_a06", RLevel.ADVANCED, "Environments",
      "Which semantics govern `new.env()` objects when passed to helper functions?",
      null, listOf("Copy-on-modify", "Reference semantics (mutated in place)", "Immutable", "String coercion"), 1,
      "Environments are one of the few Base R objects modified by reference without copying."),
    RQuizQuestion("r_q_a07", RLevel.ADVANCED, "Error Handling",
      "How do you safely handle errors and guarantee cleanup in R?",
      null, listOf(
        "tryCatch(expr, error = ..., finally = ...)",
        "try-except-pass",
        "rescue()",
        "onError()"
      ), 0,
      "`tryCatch()` attaches structured `error`, `warning`, and unconditional `finally` handlers."),
    RQuizQuestion("r_q_a08", RLevel.ADVANCED, "Debugging",
      "Which function prints the call stack right after an uncaught error?",
      null, listOf("debug()", "traceback()", "browser()", "str()"), 1,
      "`traceback()` prints the chain of function calls leading to the last error."),
    RQuizQuestion("r_q_a09", RLevel.ADVANCED, "Regex",
      "Which function replaces ALL regex matches across a character vector?",
      null, listOf("sub()", "gsub()", "grepl()", "grep()"), 1,
      "`gsub()` stands for global substitution, replacing every match in each element."),
    RQuizQuestion("r_q_a10", RLevel.ADVANCED, "Dates",
      "Which R class stores calendar dates without time-of-day components?",
      null, listOf("POSIXct", "Date", "difftime", "TimeSpan"), 1,
      "`Date` (`as.Date()`) represents whole calendar days."),
    RQuizQuestion("r_q_a11", RLevel.ADVANCED, "CSV I/O",
      "Which parameter stops `write.csv()` from adding an extra numeric row-index column?",
      null, listOf("index = FALSE", "row.names = FALSE", "header = FALSE", "quote = FALSE"), 1,
      "`row.names = FALSE` omits numeric row IDs cleanly."),
    RQuizQuestion("r_q_a12", RLevel.ADVANCED, "Excel",
      "Which lightweight CRAN package reads `.xlsx` files via `read_excel()` without requiring Java?",
      null, listOf("readxl", "rjava", "base_xls", "csvxl"), 0,
      "`readxl::read_excel()` parses Excel spreadsheets cleanly with zero Java setup."),
    RQuizQuestion("r_q_a13", RLevel.ADVANCED, "OOP S3",
      "How does an S3 method match a generic `summary()` to class `customer`?",
      null, listOf("customer::summary", "summary.customer", "customer_summary", "setMethod(summary)"), 1,
      "S3 uses `generic.class` naming (`summary.customer`)."),
    RQuizQuestion("r_q_a14", RLevel.ADVANCED, "OOP S4",
      "Which operator extracts typed fields (slots) from an S4 object?",
      null, listOf("$", "@", "::", "[[]]"), 1,
      "S4 slots are accessed with `@` (e.g., `obj@slot_name`)."),
    RQuizQuestion("r_q_a15", RLevel.ADVANCED, "OOP R6",
      "What advantage does `R6::R6Class` provide over S3 lists?",
      null, listOf(
        "Mutable in-place reference objects + public/private encapsulation",
        "Faster CSV writing",
        "No need for vectors",
        "Automatic GPU acceleration"
      ), 0,
      "R6 supports true encapsulated `public`/`private` members and in-place reference updates."),
    RQuizQuestion("r_q_a16", RLevel.ADVANCED, "ggplot2",
      "Inside `ggplot(df, aes(x = wt, y = mpg)) + geom_point()`, what does `+` do?",
      null, listOf(
        "Adds columns x and y mathematically",
        "Combines visual layers (geometries, scales, labels, themes)",
        "Concatenates two CSV files",
        "Creates a regression error"
      ), 1,
      "`+` layers components incrementally onto a ggplot chart object."),
    RQuizQuestion("r_q_a17", RLevel.ADVANCED, "Distributions",
      "Which normal distribution function gives random samples from N(mean, sd)?",
      null, listOf("dnorm()", "pnorm()", "qnorm()", "rnorm()"), 3,
      "`r*` prefix generates random variates (`rnorm`, `rbinom`, `runif`)."),
    RQuizQuestion("r_q_a18", RLevel.ADVANCED, "Linear Regression",
      "What does `lm(salary ~ exp + edu, data = df)` mean?",
      null, listOf(
        "Model exp using salary",
        "Predict salary as a linear function of exp and edu",
        "Filter rows where salary equals exp + edu",
        "Multiply exp and edu"
      ), 1,
      "In R formulas `response ~ predictors`, left-hand `salary` is modeled by `exp + edu`."),
    RQuizQuestion("r_q_a19", RLevel.ADVANCED, "Missing Values",
      "How does `c(1, NULL, 3)` differ from `c(1, NA, 3)`?",
      null, listOf(
        "NULL vanishes (length 2); NA stays as missing placeholder (length 3)",
        "Both have length 3",
        "NA causes a crash",
        "NULL becomes 0"
      ), 0,
      "`NULL` represents absence of an object (length 0), while `NA` marks a missing value inside a vector slot."),
    RQuizQuestion("r_q_a20", RLevel.ADVANCED, "Packages",
      "What does `dplyr::select` syntax accomplish in R?",
      null, listOf(
        "Installs dplyr",
        "Explicitly calls `select` from `dplyr` namespace without attaching or risking conflicts",
        "Deletes `select`",
        "Exports a file"
      ), 1,
      "Namespace operator `pkg::fn` eliminates ambiguity when multiple packages share a function name.")
  )
}
