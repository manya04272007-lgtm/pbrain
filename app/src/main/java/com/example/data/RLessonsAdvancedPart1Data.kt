package com.example.data

import com.example.model.RLesson
import com.example.model.RLevel

object RLessonsAdvancedPart1Data {
  val lessons: List<RLesson> = listOf(
    rLesson(
      num = 61,
      level = RLevel.ADVANCED,
      topic = "Data Types and Data Structures in Detail",
      intro = "Mastering how R organizes atomic vs recursive types and 1D/2D/nD structures unlocks bug-free modeling.",
      def = "R classifies all structures along two axes: homogeneity (Atomic Vector, Matrix, Array vs List, Data Frame) and dimensionality (1D, 2D, nD).",
      detail = "Every R object carries attributes (`attributes(x)`), most commonly `names`, `dim`, and `class`. Inspecting objects deeply with `str()`, `typeof()`, `mode()`, and `is.atomic()` vs `is.recursive()` tells you exactly how memory is laid out under the hood.",
      points = listOf(
        "Homogeneous: Vector (1D), Matrix (2D), Array (nD).",
        "Heterogeneous: List (1D), Data Frame (2D list of equal vectors)."
      ),
      syntax = """str(obj); attributes(obj)
is.atomic(v); is.recursive(lst)""",
      exSummary = "Inspect underlying storage modes and structures across R objects.",
      program = """v <- 1:3
m <- matrix(1:4, nrow = 2)
l <- list(a = 1, b = "R")
df <- data.frame(id = 1:2, tag = c("X", "Y"))
cat("Vector atomic:", is.atomic(v), "typeof:", typeof(v), "\n")
cat("Matrix dim:", dim(m), "\n")
cat("List recursive:", is.recursive(l), "| DF typeof:", typeof(df), "\n")""",
      output = """Vector atomic: TRUE typeof: integer
Matrix dim: 2 2
List recursive: TRUE | DF typeof: list""",
      lines = listOf(
        "typeof(df)" to "Confirms a data.frame is stored internally as a special list."
      ),
      apps = listOf("Writing generic data validation libraries, optimizing RAM footprint"),
      errors = listOf("Calling matrix operations on a mixed-type `data.frame` without converting via `as.matrix()`"),
      practice = listOf("Run `attributes()` on a named vector, a matrix, and a data.frame."),
      mcqQ = "What does `typeof(data.frame(x = 1:2))` return internally in R?",
      mcqOpts = listOf("data.frame", "matrix", "list", "vector"),
      mcqCorrect = 2,
      mcqExpl = "Internally (`typeof()`), a data.frame is implemented as a named `list` of equal-length columns."
    ),
    rLesson(
      num = 62,
      level = RLevel.ADVANCED,
      topic = "Apply Family: apply, lapply, sapply, vapply, tapply, mapply",
      intro = "The `*apply` family replaces verbose loops with expressive, functional transformations across collections.",
      def = "`apply` operates on matrix margins; `lapply` returns a list; `sapply` simplifies to vector/matrix; `vapply` enforces return type; `tapply` groups by factor; `mapply` zips multiple arguments.",
      detail = "Choosing the right member makes R code clean and predictable: `apply(mat, 1, sum)` sums rows (`MARGIN=1`) while `MARGIN=2` sums columns. In production scripts, prefer `vapply()` over `sapply()` because `vapply()` guarantees return length/type via `FUN.VALUE` instead of guessing!",
      points = listOf(
        "`lapply()` ALWAYS returns a `list`.",
        "`vapply(x, fn, numeric(1))` catches unexpected return types safely.",
        "`tapply(val, group, mean)` runs grouped aggregations in Base R."
      ),
      syntax = """apply(m, 2, mean)
lapply(lst, length)
tapply(scores, dept, mean)""",
      exSummary = "Compare apply, lapply, sapply, vapply, tapply, and mapply on real data.",
      program = """m <- matrix(1:6, nrow = 2, byrow = TRUE)
cat("Row sums (apply):", apply(m, 1, sum), "\n")
cat("sapply mean:", sapply(list(a = 1:3, b = 10:12), mean), "\n")
cat("vapply safe:", vapply(list(1:2, 5:8), length, integer(1)), "\n")
cat("tapply group mean:", tapply(c(80, 90, 70, 95), c("A", "B", "A", "B"), mean), "\n")
cat("mapply zip power:", mapply(function(x, y) x^y, 2:4, 1:3), "\n")""",
      output = """Row sums (apply): 6 15
sapply mean: 2 11
vapply safe: 2 4
tapply group mean: 75 92.5
mapply zip power: 2 9 64""",
      lines = listOf(
        "apply(m, 1, sum)" to "MARGIN=1 applies sum() across each row.",
        "vapply(..., integer(1))" to "Strictly enforces single-integer return per item."
      ),
      apps = listOf("Column summaries, grouped cohort KPIs, parallelizable list maps"),
      errors = listOf("Using `sapply()` in production packages where edge-case empty input returns a list instead of vector"),
      practice = listOf("Use `tapply()` to find maximum salary per department."),
      mcqQ = "Which apply-family function enforces an explicit expected return type template via FUN.VALUE?",
      mcqOpts = listOf("lapply()", "sapply()", "vapply()", "tapply()"),
      mcqCorrect = 2,
      mcqExpl = "`vapply()` requires a `FUN.VALUE` prototype, making it type-safe for scripts and packages."
    ),
    rLesson(
      num = 63,
      level = RLevel.ADVANCED,
      topic = "Anonymous Functions",
      intro = "Anonymous functions let you define quick one-off logic inline without naming a separate function.",
      def = "An anonymous function is created inline via `function(x) ...` (or shorthand `\\(x) ...` added in R 4.1.0) and passed directly to `apply`, `lapply`, or `Filter`.",
      detail = "When you only need a short formula once inside `sapply()` or `apply()`, giving it a permanent variable name clutters the Environment. Write `function(x) x^2 + 1` inline instead.",
      points = listOf(
        "Classic form: `sapply(1:4, function(x) x * x)`.",
        "Modern R 4.1+ shorthand: `\\(x) x * x`."
      ),
      syntax = """sapply(nums, function(x) x^2 + 1)""",
      exSummary = "Pass an inline anonymous function to sapply() and Filter().",
      program = """nums <- 1:5
transformed <- sapply(nums, function(x) x^2 + 10)
evens <- Filter(function(n) n %% 2 == 0, nums)
cat("Transformed:", transformed, "\n")
cat("Filtered evens:", unlist(evens), "\n")""",
      output = """Transformed: 11 14 19 26 35
Filtered evens: 2 4""",
      lines = listOf(
        "function(x) x^2 + 10" to "Evaluated immediately inside sapply() without binding a global name."
      ),
      apps = listOf("Inline column transforms, dynamic ggplot/dplyr predicates"),
      errors = listOf("Trying to use `\\(x)` on older R < 4.1 engines (stick to `function(x)` for max compatibility)"),
      practice = listOf("Use an anonymous function with `sapply()` to compute coefficient of variation `sd(x)/mean(x)`."),
      mcqQ = "What is the primary purpose of an anonymous function in R?",
      mcqOpts = listOf(
        "To run code outside RAM",
        "To define quick inline behavior once without polluting the global namespace",
        "To bypass type checking",
        "To replace CSV files"
      ),
      mcqCorrect = 1,
      mcqExpl = "Anonymous functions avoid cluttering the workspace when logic is short and used inline."
    ),
    rLesson(
      num = 64,
      level = RLevel.ADVANCED,
      topic = "Higher-Order Functions",
      intro = "Because functions are first-class objects in R, functions can accept other functions or return newly generated functions.",
      def = "A higher-order function takes one or more functions as arguments (like `Filter`, `Map`, `Reduce`) or returns a customized function.",
      detail = "Base R provides classic higher-order functional tools: `Filter(predicate, x)` selects matching elements, `Map(f, ...)` transforms lists element-wise, `Reduce(f, x)` folds a sequence into a single summary value, and function factories build specialized multipliers or power functions.",
      points = listOf(
        "`Reduce()` combines elements pairwise left-to-right (e.g., cumulative product or chained merges).",
        "Returning a function creates a closure capturing parent parameters."
      ),
      syntax = """Reduce(`+`, 1:5)
make_multiplier <- function(k) function(x) x * k""",
      exSummary = "Use Reduce(), Filter(), and a function factory closure.",
      program = """make_power <- function(p) {
  function(x) x ^ p
}
cube <- make_power(3)
cat("Cube of 4:", cube(4), "\n")
cat("Reduce product 1..5:", Reduce(`*`, 1:5), "\n")""",
      output = """Cube of 4: 64
Reduce product 1..5: 120""",
      lines = listOf(
        "make_power <- function(p)" to "Returns a new function remembering `p = 3`.",
        "Reduce(`*`, 1:5)" to "Folds 1*2*3*4*5 into 120."
      ),
      apps = listOf("Merging a list of data frames cleanly via `Reduce(merge, df_list)`"),
      errors = listOf("Forgetting backticks around infix operators like `` `+` `` or `` `*` `` when passing them as arguments"),
      practice = listOf("Use `Reduce(intersect, list(c(1,2,3), c(2,3,4), c(3,4,5)))`."),
      mcqQ = "What does `Reduce(`+`, c(2, 4, 6, 8))` compute?",
      mcqOpts = listOf("48", "20", "4", "Error"),
      mcqCorrect = 1,
      mcqExpl = "`Reduce` sequentially folds `+` across `(((2 + 4) + 6) + 8) = 20`."
    ),
    rLesson(
      num = 65,
      level = RLevel.ADVANCED,
      topic = "Environments and Scoping",
      intro = "Environments are the lookup dictionaries R uses to connect variable names to values in memory.",
      def = "An environment maps symbol names to objects and maintains a pointer to a parent enclosing environment.",
      detail = "Every time you call a function, R creates a fresh local execution environment whose parent is the environment where the function was defined. The top user workspace is `.GlobalEnv` (accessible via `globalenv()`), followed by attached packages along `search()`. You can inspect any environment with `ls(envir = ...)` or create isolated environments with `new.env()`.",
      points = listOf(
        "`environment()` gives the active scope; `globalenv()` is the user workspace.",
        "`search()` shows the package lookup path when resolving symbols."
      ),
      syntax = """e <- new.env()
e${'$'}rate <- 0.05
ls(e)""",
      exSummary = "Create a custom isolated environment and verify global scope isolation.",
      program = """cfg <- new.env()
cfg${'$'}app <- "Pbrain"
cfg${'$'}version <- 4.6
cat("Env keys:", ls(cfg), "\n")
cat("App from env:", cfg${'$'}app, "exists in global:", exists("app", inherits = FALSE), "\n")""",
      output = """Env keys: app version
App from env: Pbrain exists in global: FALSE""",
      lines = listOf(
        "cfg <- new.env()" to "Creates a standalone mutable hash-like environment.",
        "exists(\"app\", inherits = FALSE)" to "Confirms `app` does not leak into `.GlobalEnv`."
      ),
      apps = listOf("Package namespaces, Shiny session caches, reference-like mutable state"),
      errors = listOf("Expecting `new.env()` copy semantics—environments are modified by reference!"),
      practice = listOf("Inspect `search()` in your script to see loaded base package environments."),
      mcqQ = "Unlike vectors and lists, how are R `environment` objects passed when modified?",
      mcqOpts = listOf(
        "Copy-on-modify",
        "By reference (changes inside a function affect the same environment)",
        "Serialized to CSV",
        "Read-only"
      ),
      mcqCorrect = 1,
      mcqExpl = "Environments use reference semantics in R—they are NOT copied on modification."
    ),
    rLesson(
      num = 66,
      level = RLevel.ADVANCED,
      topic = "Lexical Scoping",
      intro = "Lexical scoping explains how R finds free variables that aren't passed directly as arguments.",
      def = "Under lexical scoping, R resolves free variables in the environment where the function was **defined**, NOT where it is called.",
      detail = "R follows four classic lexical scoping rules: (1) Name masking (local names override outer names), (2) Fresh start (each call gets a clean empty environment), (3) Dynamic lookup (free variables are looked up when the function runs, not when compiled), and (4) Functions vs variables distinction. Because of lexical scoping, closures remember variables captured at creation time!",
      points = listOf(
        "Definition-time environment determines outer variable lookup.",
        "Each invocation starts fresh—local variables do not persist across calls."
      ),
      syntax = """y <- 10
f <- function(x) x + y  # finds y where f was defined""",
      exSummary = "Demonstrate lexical scoping binding even when called inside another function.",
      program = """x <- 100
outer_fn <- function() {
  x <- 5
  inner_fn <- function(a) a + x
  inner_fn
}
fn <- outer_fn()
cat("Result uses lexical x=5:", fn(10), "| Global x stays:", x, "\n")""",
      output = """Result uses lexical x=5: 15 | Global x stays: 100""",
      lines = listOf(
        "inner_fn <- function(a) a + x" to "Captures x = 5 from outer_fn's scope, ignoring global x = 100."
      ),
      apps = listOf("Custom statistical likelihood functions, R package closures"),
      errors = listOf("Accidentally relying on stale global variables instead of explicit parameters"),
      practice = listOf("Test name masking by defining a local `n <- 2` inside a function when global `n <- 50`."),
      mcqQ = "Under R's lexical scoping, where does R look first for a free variable not found inside a function?",
      mcqOpts = listOf(
        "The calling function's frame",
        "The environment where the function was defined",
        "Alphabetical variable list",
        "CRAN cache"
      ),
      mcqCorrect = 1,
      mcqExpl = "Lexical scoping resolves free variables in the enclosing environment where the function was defined."
    ),
    rLesson(
      num = 67,
      level = RLevel.ADVANCED,
      topic = "Error Handling",
      intro = "Robust R pipelines detect invalid inputs and catch runtime failures gracefully instead of crashing mid-batch.",
      def = "R signals three severity levels of conditions: `message()` (informational), `warning()` (recoverable anomaly), and `stop()` (fatal error halting execution).",
      detail = "Write defensive checks early inside your functions using `if (!is.numeric(x)) stop(\"x must be numeric\", call. = FALSE)` or `stopifnot(length(x) > 0)` so bugs fail loudly with clear human messages.",
      points = listOf(
        "`stop()` raises an error; `warning()` alerts without halting; `message()` logs info.",
        "`stopifnot(cond1, cond2)` enforces assertions cleanly."
      ),
      syntax = """if (n < 0) stop("n cannot be negative")
stopifnot(is.numeric(x), length(x) > 0)""",
      exSummary = "Validate arguments cleanly with warning() and stopifnot().",
      program = """safe_sqrt <- function(x) {
  stopifnot(is.numeric(x))
  if (any(x < 0)) {
    warning("Negative inputs converted to NA")
    return(ifelse(x < 0, NA, sqrt(x)))
  }
  sqrt(x)
}
cat("Valid:", safe_sqrt(c(4, 16)), "\n")""",
      output = """Valid: 2 4""",
      lines = listOf(
        "stopifnot(is.numeric(x))" to "Guards immediately against invalid character/logical inputs."
      ),
      apps = listOf("ETL ingestion validation, production APIs, package assertions"),
      errors = listOf("Silently ignoring warnings that indicate missing/coerced data"),
      practice = listOf("Write a validator checking `age >= 0 && age <= 130` with clear `stop()` message."),
      mcqQ = "Which Base R function immediately halts execution and throws an error condition?",
      mcqOpts = listOf("warn()", "stop()", "abort_msg()", "fail()"),
      mcqCorrect = 1,
      mcqExpl = "`stop(\"message\")` raises a fatal error condition."
    ),
    rLesson(
      num = 68,
      level = RLevel.ADVANCED,
      topic = "try() and tryCatch()",
      intro = "`try()` and `tryCatch()` trap runtime errors so batch loops and pipelines recover cleanly.",
      def = "`try(expr, silent = TRUE)` ignores failures returning a `try-error` class; `tryCatch(...)` attaches structured `error`, `warning`, and `finally` handlers.",
      detail = "Always prefer `tryCatch()` in serious scripts: you can log the exact error via `conditionMessage(e)`, return a clean fallback value, and release files/connections reliably in `finally = { ... }`.",
      points = listOf(
        "`tryCatch({ ... }, error = function(e) fallback, finally = { cleanup })`.",
        "Inspect failure via `inherits(res, \"try-error\")` when using `try()`."
      ),
      syntax = """tryCatch(
  expr = { as.numeric(x) + 1 },
  error = function(e) NA
)""",
      exSummary = "Handle invalid logarithmic input gracefully via tryCatch().",
      program = """parse_and_log <- function(txt) {
  tryCatch({
    val <- as.numeric(txt)
    if (is.na(val) || val <= 0) stop("Input must be positive number")
    round(log10(val), 2)
  }, error = function(e) {
    cat("Caught error:", conditionMessage(e), "\n")
    NA_real_
  })
}
cat("Good(100):", parse_and_log("100"), "\n")
cat("Bad(-5):", parse_and_log("-5"), "\n")""",
      output = """Good(100): 2
Caught error: Input must be positive number
Bad(-5): NA""",
      lines = listOf(
        "error = function(e)" to "Captures the error object e and returns NA_real_ cleanly without crashing."
      ),
      apps = listOf("Web scraping loops, batch CSV parsing, automated API retries"),
      errors = listOf("Using bare `try()` to swallow unexpected errors without logging why it failed"),
      practice = listOf("Wrap file reading inside `tryCatch(..., finally = { cat(\"Done\\n\") })`."),
      mcqQ = "Which handler block in `tryCatch()` ALWAYS runs whether an error occurred or not?",
      mcqOpts = listOf("always", "cleanup", "finally", "complete"),
      mcqCorrect = 2,
      mcqExpl = "`finally` executes unconditionally after `expr` (and any error/warning handler)."
    ),
    rLesson(
      num = 69,
      level = RLevel.ADVANCED,
      topic = "Debugging",
      intro = "Debugging tools help you pinpoint where unexpected values or errors arise inside nested R calls.",
      def = "R provides `traceback()`, `debug()`/`undebug()`, `browser()`, and `trace()` to inspect call stacks and step through functions line-by-line.",
      detail = "When an error occurs, run `traceback()` immediately to print the call sequence bottom-to-top. Inserting `browser()` inside an interactive function pauses execution right at that line so you can type variable names in the Console, step with `n` (next), or exit with `Q`. In batch scripts, `sys.calls()` or logging intermediate `str()` shapes helps trace bugs cleanly.",
      points = listOf(
        "`traceback()` inspects the most recent uncaught error stack.",
        "`debug(fn)` triggers interactive stepping on the next call to `fn` (turn off via `undebug(fn)`)."
      ),
      syntax = """traceback()
debug(my_fn); my_fn(x); undebug(my_fn)
# Or put browser() at a suspicious line""",
      exSummary = "Demonstrate call-depth tracing and type diagnostics in a helper.",
      program = """step_b <- function(v) {
  cat("Inspecting v inside step_b -> class:", class(v), "len:", length(v), "\n")
  mean(v)
}
step_a <- function(vals) step_b(vals * 2)
cat("Result:", step_a(c(5, 10, 15)), "\n")""",
      output = """Inspecting v inside step_b -> class: numeric len: 3
Result: 20""",
      lines = listOf(
        "cat(\"Inspecting v ...\")" to "Lightweight invariant logging works reliably in both RStudio and non-interactive Rscript."
      ),
      apps = listOf("Diagnosing shape mismatches inside multi-function data pipelines"),
      errors = listOf("Leaving `browser()` or `debug()` active in committed production scripts"),
      practice = listOf("Inspect `str()` and `summary()` of intermediate data inside a 2-step function."),
      mcqQ = "Which R command displays the sequence of function calls that led to the most recent error?",
      mcqOpts = listOf("stack()", "traceback()", "debug_log()", "errors()"),
      mcqCorrect = 1,
      mcqExpl = "`traceback()` prints the call stack of the last uncaught error."
    ),
    rLesson(
      num = 70,
      level = RLevel.ADVANCED,
      topic = "Regular Expressions",
      intro = "Regular expressions (regex) search, validate, and rewrite complex text patterns concisely.",
      def = "Base R regex functions include `grep()` (indices), `grepl()` (logical TRUE/FALSE), `sub()` (replace first match), `gsub()` (replace all matches), and `regexpr()`.",
      detail = "Remember inside R string literals, backslashes must be doubled (`\"\\\\d+\"` to match digits) unless you use R 4.0+ raw strings `r\"(\\d+)\"`. Regex anchors (`^` start, `${'$'}` end), character classes (`[0-9]`, `[a-z]`), and quantifiers (`+`, `*`, `{n}`) work identically to POSIX/PCRE patterns.",
      points = listOf(
        "`grepl(pattern, x)` returns a logical vector ideal for filtering rows.",
        "`gsub(pattern, replacement, x)` cleans unwanted characters everywhere."
      ),
      syntax = """grepl("^[A-Za-z]+$", names)
gsub("[^0-9]", "", phone_str)""",
      exSummary = "Validate email patterns with grepl() and strip non-digits with gsub().",
      program = """emails <- c("alice@r.org", "bad_email", "bob@cran.org")
valid <- grepl("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$", emails)
cat("Valid emails:", emails[valid], "\n")
raw_phone <- "(555) 123-4567"
digits <- gsub("[^0-9]", "", raw_phone)
cat("Clean digits:", digits, "\n")""",
      output = """Valid emails: alice@r.org bob@cran.org
Clean digits: 5551234567""",
      lines = listOf(
        "grepl(...)" to "Checks each email string against regex pattern, returning TRUE/FALSE vector.",
        "gsub(\"[^0-9]\", \"\", raw_phone)" to "Strips everything except digits 0–9."
      ),
      apps = listOf("Log extraction, cleaning currency symbols (`$1,299`), email validation"),
      errors = listOf("Writing single `\\d` inside regular R quotes instead of `\\\\d`"),
      practice = listOf("Extract clean numeric prices from `c(\"$19.99\", \"$5.50\")` using `gsub()`."),
      mcqQ = "What is the difference between `sub()` and `gsub()` in R?",
      mcqOpts = listOf(
        "sub() deletes strings; gsub() prints them",
        "sub() replaces only the first match per string; gsub() replaces all matches",
        "sub() is for numbers only",
        "No difference"
      ),
      mcqCorrect = 1,
      mcqExpl = "`sub()` replaces the first pattern match, while `gsub()` performs global replacement."
    ),
    rLesson(
      num = 71,
      level = RLevel.ADVANCED,
      topic = "String Manipulation",
      intro = "Base R provides clean vectorized tools to split, trim, measure, pad, and reformat text datasets.",
      def = "Core string functions include `strsplit()`, `trimws()`, `nchar()`, `substr()`, `paste()`, `startsWith()`, `endsWith()`, and `sprintf()`.",
      detail = "`strsplit(text, split)` splits strings into a `list` of character vectors (because each input line might split into a different number of tokens!). Use `trimws()` to strip stray leading/trailing whitespace commonly found in CSV entries.",
      points = listOf(
        "`trimws(\"  hello  \")` removes leading and trailing spaces.",
        "`strsplit(s, \",\")[[1]]` extracts the split token vector from element 1."
      ),
      syntax = """trimws(s)
strsplit(csv_line, ",")
startsWith(files, "data_")""",
      exSummary = "Trim whitespace, split CSV line, and filter filenames.",
      program = """raw <- "  apple, banana , mango  "
parts <- trimws(strsplit(trimws(raw), ",")[[1]])
cat("Parts:", paste(parts, collapse = " | "), "\n")
files <- c("data_jan.csv", "notes.txt", "data_feb.csv")
cat("Data files:", files[startsWith(files, "data_")], "\n")""",
      output = """Parts: apple | banana | mango
Data files: data_jan.csv data_feb.csv""",
      lines = listOf(
        "strsplit(trimws(raw), \",\")[[1]]" to "Splits by comma and unwraps the first list element.",
        "trimws(...)" to "Trims spaces around each resulting fruit token."
      ),
      apps = listOf("Parsing semi-structured text logs, normalizing user form tags"),
      errors = listOf("Forgetting `[[1]]` after `strsplit()` when expecting a character vector instead of a 1-item list"),
      practice = listOf("Count words in `\"R makes statistical analysis fun\"` using `strsplit()`."),
      mcqQ = "What data structure does `strsplit(\"a-b-c\", \"-\")` return in R?",
      mcqOpts = listOf("A character vector", "A list containing a character vector", "A factor", "A matrix"),
      mcqCorrect = 1,
      mcqExpl = "`strsplit()` always returns a `list`, one entry per input string."
    ),
    rLesson(
      num = 72,
      level = RLevel.ADVANCED,
      topic = "Date and Time",
      intro = "Time-series, financial logs, and retention analysis rely on accurate Date and Timestamp arithmetic.",
      def = "R stores calendar dates with `Date` (`as.Date()`) and full date-times with `POSIXct` / `POSIXlt` (`as.POSIXct()`).",
      detail = "Dates in ISO format `\"YYYY-MM-DD\"` parse automatically via `as.Date(\"2026-11-18\")`. Non-ISO formats use format tokens (`%d`, `%m`, `%Y`, `%H`, `%M`, `%S`). Subtracting two dates returns a `difftime` object, and `seq(start, end, by = \"month\")` generates calendar ranges automatically!",
      points = listOf(
        "`as.Date(\"2026-11-18\")` stores days since 1970-01-01.",
        "`POSIXct` stores seconds since epoch cleanly inside data frames.",
        "`format(d, \"%B %d, %Y\")` prints readable labels."
      ),
      syntax = """d <- as.Date("2026-11-18")
difftime(d2, d1, units = "days")""",
      exSummary = "Parse dates, compute exact day difference, and format output.",
      program = """start <- as.Date("2026-01-01")
end <- as.Date("2026-10-29")
days <- as.numeric(difftime(end, start, units = "days"))
cat("Formatted end:", format(end, "%b %d, %Y"), "\n")
cat("Days elapsed:", days, "\n")
cat("Quarterly:", as.character(seq(start, by = "quarter", length.out = 3)), "\n")""",
      output = """Formatted end: Oct 29, 2026
Days elapsed: 301
Quarterly: 2026-01-01 2026-04-01 2026-07-01""",
      lines = listOf(
        "difftime(end, start, units = \"days\")" to "Calculates exact calendar gap between dates.",
        "seq(start, by = \"quarter\", length.out = 3)" to "Generates 3 quarterly dates automatically."
      ),
      apps = listOf("Cohort retention days, subscription renewals, stock forecasting"),
      errors = listOf("Parsing `\"18/11/2026\"` without specifying `format = \"%d/%m/%Y\"`"),
      practice = listOf("Calculate how many days remain until `" + "2026-12-31" + "` from `" + "2026-10-29" + "`."),
      mcqQ = "What format code represents a 4-digit year in R `as.Date()` / `format()`?",
      mcqOpts = listOf("%y", "%Y", "%YYYY", "%yr"),
      mcqCorrect = 1,
      mcqExpl = "Uppercase `%Y` matches 4-digit years (e.g., `2026`); lowercase `%y` is 2-digit (`26`)."
    ),
    rLesson(
      num = 73,
      level = RLevel.ADVANCED,
      topic = "File Handling",
      intro = "Before reading datasets or writing reports, scripts must inspect files, folders, and disk paths safely.",
      def = "Base R provides `file.exists()`, `dir.exists()`, `list.files()`, `file.path()`, `file.info()`, `file.copy()`, and `unlink()`.",
      detail = "Always build file paths using `file.path(\"data\", \"sales.csv\")` instead of hardcoding `/` or `\\`, so scripts run identically on Windows, macOS, and Linux. Use `tempfile()` for safe temporary scratch files during testing.",
      points = listOf(
        "`file.path()` builds OS-independent paths automatically.",
        "`file.exists(p)` guards against missing-file crashes.",
        "`list.files(pattern = \"\\\\.csv$\")` discovers matching datasets."
      ),
      syntax = """p <- file.path(tempdir(), "demo.txt")
file.exists(p)""",
      exSummary = "Safely create, verify, inspect, and clean up a temporary file.",
      program = """tmp <- tempfile(fileext = ".txt")
writeLines(c("Line 1", "Line 2"), tmp)
cat("Exists:", file.exists(tmp), "| Size bytes:", file.info(tmp)${'$'}size, "\n")
unlink(tmp)
cat("After unlink exists:", file.exists(tmp), "\n")""",
      output = """Exists: TRUE | Size bytes: 14
After unlink exists: FALSE""",
      lines = listOf(
        "tempfile(fileext = \".txt\")" to "Allocates a unique temporary file path.",
        "unlink(tmp)" to "Deletes the file cleanly after use."
      ),
      apps = listOf("Batch folder ingestion pipelines, clean temporary export scripts"),
      errors = listOf("Hardcoding `" + "C:\\Users\\..." + "` paths breaks scripts on Linux/macOS"),
      practice = listOf("Use `list.files(tempdir())` to inspect current temp files."),
      mcqQ = "Which function constructs OS-independent file paths cleanly across Windows, macOS, and Linux?",
      mcqOpts = listOf("paste_path()", "file.path()", "join_dir()", "mkpath()"),
      mcqCorrect = 1,
      mcqExpl = "`file.path()` joins folder and filename segments using the host OS separator automatically."
    ),
    rLesson(
      num = 74,
      level = RLevel.ADVANCED,
      topic = "Reading CSV Files",
      intro = "CSV (Comma-Separated Values) is the universal flat-file format for tabular datasets.",
      def = "`read.csv(file, header = TRUE, ...)` parses CSV files directly into a ready-to-analyze `data.frame`.",
      detail = "Important options include `na.strings = c(\"\", \"NA\", \"N/A\")` to standardize missing text tokens, `sep = \";\"` (or `read.csv2()`) for European semicolon files, and `colClasses` to enforce ID column leading zeros. For huge multi-hundred-MB files, packages like `readr::read_csv()` or `data.table::fread()` run dramatically faster.",
      points = listOf(
        "`read.csv()` assumes comma separator and header row on line 1.",
        "Use `textConnection()` or `text = \"...\"` in `read.csv()` to test small inline CSV strings."
      ),
      syntax = """df <- read.csv("students.csv", na.strings = c("", "NA"))""",
      exSummary = "Parse a CSV table cleanly and compute summary statistics.",
      program = """csv_text <- "name,dept,score\nAsha,Data,91\nBen,Eng,84\nCara,Data,95"
df <- read.csv(text = csv_text)
print(df)
cat("Data Dept Avg:", mean(df${'$'}score[df${'$'}dept == "Data"]), "\n")""",
      output = """  name dept score
1 Asha Data    91
2  Ben  Eng    84
3 Cara Data    95
Data Dept Avg: 93""",
      lines = listOf(
        "read.csv(text = csv_text)" to "Parses CSV text directly into a data.frame.",
        "mean(df${'$'}score[df${'$'}dept == \"Data\"])" to "Filters Data department rows and averages scores."
      ),
      apps = listOf("Importing Kaggle/enterprise CSV exports, log files, financial ledgers"),
      errors = listOf("Numeric zip codes (`02139`) losing leading zeros unless `colClasses = c(zip = \"character\")` is set"),
      practice = listOf("Load a 4-row CSV string with an empty cell using `na.strings = \"\"`."),
      mcqQ = "What object type does Base R's `read.csv()` return?",
      mcqOpts = listOf("matrix", "data.frame", "character vector", "array"),
      mcqCorrect = 1,
      mcqExpl = "`read.csv()` parses tabular files directly into a `data.frame`."
    ),
    rLesson(
      num = 75,
      level = RLevel.ADVANCED,
      topic = "Writing CSV Files",
      intro = "Exporting cleaned datasets and model predictions as CSV makes results shareable with Excel, Python, or SQL.",
      def = "`write.csv(df, file, row.names = FALSE)` writes a `data.frame` out to a comma-separated CSV file.",
      detail = "Always pass `row.names = FALSE` unless you specifically want row numbers (`1`, `2`, `3`, ...) written as an unnamed extra first column! That single parameter avoids one of the most common messy CSV mistakes when reopening exported files.",
      points = listOf(
        "`row.names = FALSE` prevents unwanted `" + "\"\",col1,col2" + "` row index headers.",
        "Verify exports afterward with `readLines()` or `read.csv()`."
      ),
      syntax = """write.csv(df, "clean_output.csv", row.names = FALSE)""",
      exSummary = "Write a processed data frame to a temporary CSV without row names.",
      program = """df <- data.frame(item = c("Pen", "Book"), price = c(2.5, 12.0))
out_file <- tempfile(fileext = ".csv")
write.csv(df, out_file, row.names = FALSE)
cat(paste(readLines(out_file), collapse = "\n"), "\n")
unlink(out_file)""",
      output = """"item","price"
"Pen",2.5
"Book",12""",
      lines = listOf(
        "row.names = FALSE" to "Omits numeric row index column from CSV output.",
        "readLines(out_file)" to "Reads raw CSV lines back to verify exact file format."
      ),
      apps = listOf("Exporting Kaggle predictions, generating finance/inventory reports"),
      errors = listOf("Forgetting `row.names = FALSE` adds an unlabeled `X` column when re-imported"),
      practice = listOf("Filter a data.frame and save only passing rows to a CSV file."),
      mcqQ = "Why should you normally pass `row.names = FALSE` to `write.csv()`?",
      mcqOpts = listOf(
        "Otherwise column headers are dropped",
        "Otherwise R writes an extra unnamed row-number column into the CSV",
        "It compresses the CSV",
        "Required on Linux only"
      ),
      mcqCorrect = 1,
      mcqExpl = "`row.names = TRUE` (the default) inserts row numbers as an unnamed first column."
    ),
    rLesson(
      num = 76,
      level = RLevel.ADVANCED,
      topic = "Reading and Writing Text Files",
      intro = "Plain text file I/O handles unstructured logs, configuration files, and custom line-by-line reports.",
      def = "Use `writeLines(vec, file)` or `cat(..., file = path, append = TRUE)` to write text files, and `readLines(file)` to read them line-by-line.",
      detail = "`readLines()` returns a character vector where element `[i]` holds line `i` of the file. Pair with `file(..., open = \"r\")` when streaming massive text files line-by-line without loading everything into RAM at once.",
      points = listOf(
        "`writeLines(lines, path)` writes one vector element per line.",
        "`cat(..., append = TRUE)` appends logs onto an existing file."
      ),
      syntax = """writeLines(c("Log A", "Log B"), "app.log")
lines <- readLines("app.log")""",
      exSummary = "Write lines to a text file, append another line, and read back.",
      program = """f <- tempfile(fileext = ".log")
writeLines(c("INFO: Start", "INFO: Step 1"), f)
cat("INFO: Complete\n", file = f, append = TRUE)
lines <- readLines(f)
cat("Line count:", length(lines), "\n")
cat(paste(lines, collapse = " | "), "\n")
unlink(f)""",
      output = """Line count: 3
INFO: Start | INFO: Step 1 | INFO: Complete""",
      lines = listOf(
        "writeLines(...)" to "Creates text file with first two lines.",
        "cat(..., append = TRUE)" to "Appends final status line cleanly."
      ),
      apps = listOf("Execution audit logs, generating Markdown/HTML summaries, config parsing"),
      errors = listOf("Omitting `append = TRUE` in `cat(..., file = f)` overwrites the whole file"),
      practice = listOf("Write 5 numbered lines to a temp file and print only lines matching `grep()`."),
      mcqQ = "Which Base R function reads a plain text file directly into a vector of lines?",
      mcqOpts = listOf("read.csv()", "readLines()", "loadLines()", "scanText()"),
      mcqCorrect = 1,
      mcqExpl = "`readLines()` returns a character vector with one entry per line of text."
    ),
    rLesson(
      num = 77,
      level = RLevel.ADVANCED,
      topic = "Reading Excel Files using Suitable Packages",
      intro = "Business datasets frequently arrive as multi-sheet `.xlsx` or `.xls` Excel workbooks.",
      def = "Base R does not read binary Excel files natively; the recommended Tidyverse package `readxl` (zero Java dependencies) reads Excel sheets via `read_excel()`.",
      detail = "Install once with `install.packages(\"readxl\")`, then call `library(readxl)`. Use `excel_sheets(\"report.xlsx\")` to inspect sheet names, and `read_excel(\"report.xlsx\", sheet = \"Q1\", skip = 1)` to extract a specific tab. To write `.xlsx` workbooks without Java, pair with `writexl::write_xlsx(df, \"out.xlsx\")` or `openxlsx` for rich styling.",
      points = listOf(
        "`readxl` needs NO Java or Excel installation (unlike older `xlsx`).",
        "Inspect tabs with `excel_sheets()` before calling `read_excel()`.",
        "For writing Excel workbooks cleanly, use `writexl::write_xlsx()` or `openxlsx`."
      ),
      syntax = """library(readxl)
sheets <- excel_sheets("sales.xlsx")
df <- read_excel("sales.xlsx", sheet = 1)""",
      exSummary = "Inspect Excel package availability safely and demonstrate readxl workflow.",
      program = """# Standard Excel import workflow with readxl:
# install.packages("readxl")
# library(readxl)
# df <- read_excel("sales.xlsx", sheet = "Q1")

has_readxl <- requireNamespace("readxl", quietly = TRUE)
cat("readxl installed in runtime:", has_readxl, "\n")
cat("Recommended reader: readxl::read_excel()\n")
cat("Recommended writer: writexl::write_xlsx()\n")""",
      output = """readxl installed in runtime: FALSE
Recommended reader: readxl::read_excel()
Recommended writer: writexl::write_xlsx()""",
      lines = listOf(
        "requireNamespace(\"readxl\", quietly = TRUE)" to "Safely checks whether an optional CRAN package is installed without throwing an error."
      ),
      apps = listOf("Finance spreadsheets, multi-tab HR workbooks, hospital audit tables"),
      errors = listOf("Trying to pass a `.xlsx` file directly to `read.csv()` produces corrupted binary text"),
      practice = listOf("Review `excel_sheets()` + `read_excel(path, sheet = ..., range = \"A1:D20\")` syntax."),
      mcqQ = "Which lightweight CRAN package reads `.xlsx` and `.xls` Excel files without requiring Java?",
      mcqOpts = listOf("read.csv", "readxl", "base_excel", "xlsParser"),
      mcqCorrect = 1,
      mcqExpl = "`readxl` (part of the Tidyverse) parses `.xls`/`.xlsx` cleanly with zero external Java runtime."
    )
  )
}
