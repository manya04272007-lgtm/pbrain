package com.example.data

import com.example.model.RLesson
import com.example.model.RLevel

object RLessonsAdvancedPart2Data {
  val lessons: List<RLesson> = listOf(
    rLesson(
      num = 78,
      level = RLevel.ADVANCED,
      topic = "Working Directory",
      intro = "Your working directory is the default folder where R looks for relative data files and saves outputs.",
      def = "Check the current working folder with `getwd()` and change it programmatically with `setwd(\"path\")` (or use RStudio Projects `.Rproj`).",
      detail = "While `setwd()` works for quick sessions, best practice for reproducible projects is using **RStudio Projects** (`.Rproj`) combined with the `here` package (`here::here(\"data\", \"raw.csv\")`) so scripts never break on a teammate's computer because of hard-coded personal folder paths.",
      points = listOf(
        "`getwd()` returns the active absolute directory path.",
        "`setwd(\"folder\")` updates the current working folder.",
        "RStudio Projects automatically point `getwd()` to the project root."
      ),
      syntax = """getwd()
# setwd("/path/to/project")""",
      exSummary = "Inspect working directory safely and switch temporarily inside a helper.",
      program = """orig_dir <- getwd()
sub_dir <- tempfile("pbrain_dir_")
dir.create(sub_dir)
setwd(sub_dir)
cat("Working directory exists:", dir.exists(getwd()), "\n")
cat("Switched cleanly with setwd():", basename(getwd()) == basename(sub_dir), "\n")
setwd(orig_dir)
unlink(sub_dir, recursive = TRUE)""",
      output = """Working directory exists: TRUE
Switched cleanly with setwd(): TRUE""",
      lines = listOf(
        "orig_dir <- getwd()" to "Saves current working directory before switching safely to temp directory."
      ),
      apps = listOf("Portable team analytics repositories, automated report generation"),
      errors = listOf("Putting personal `setwd(\"C:/Users/Alex/Desktop\")` inside shared scripts"),
      practice = listOf("Check `getwd()` and verify relative paths using `file.path(getwd(), \"out.csv\")`."),
      mcqQ = "Which R function prints your current working directory?",
      mcqOpts = listOf("pwd()", "getwd()", "curdir()", "dirpath()"),
      mcqCorrect = 1,
      mcqExpl = "`getwd()` returns the absolute path of the current working directory."
    ),
    rLesson(
      num = 79,
      level = RLevel.ADVANCED,
      topic = "Package Management",
      intro = "CRAN's 20,000+ packages extend R from basic statistics into visualization, machine learning, web apps, and bioinformatics.",
      def = "`install.packages(\"pkg\")` downloads and installs a package once; `library(pkg)` loads it into each new R session.",
      detail = "Note the quotes: `install.packages(\"ggplot2\")` requires quotes, whereas `library(ggplot2)` usually omits quotes. Compare `library()` vs `require()`: `library()` throws an immediate error if missing (best in scripts), whereas `require()` returns `FALSE` with a warning (only for conditional checks; prefer `requireNamespace()`). Use `pkg::func()` (like `stats::filter`) to avoid naming collisions across packages.",
      points = listOf(
        "Install once per machine; call `library()` every session.",
        "Use `packageVersion(\"base\")` or `installed.packages()` to audit versions.",
        "Namespace qualification `dplyr::filter()` resolves name clashes cleanly."
      ),
      syntax = """install.packages("dplyr")
library(dplyr)
dplyr::filter(df, score > 80)""",
      exSummary = "Inspect currently loaded packages and check installed base namespaces.",
      program = """loaded <- (.packages())
cat("Loaded core packages:", head(loaded, 5), "\n")
cat("Base version:", as.character(packageVersion("base")), "\n")
cat("stats::median check:", stats::median(c(10, 30, 20)), "\n")""",
      output = """Loaded core packages: stats graphics grDevices utils datasets
Base version: 4.0.0
stats::median check: 20""",
      lines = listOf(
        "stats::median(...)" to "Calls `median` explicitly from the `stats` package namespace."
      ),
      apps = listOf("Reproducible environments with `renv`, resolving function masking cleanly"),
      errors = listOf("Calling `install.packages()` repeatedly at the top of a script instead of once in Console"),
      practice = listOf("Run `conflicts()` or inspect `stats::sd()` with explicit namespace prefix."),
      mcqQ = "What is the key difference between `library(pkg)` and `require(pkg)`?",
      mcqOpts = listOf(
        "library() installs from CRAN; require() does not",
        "library() throws an error if missing; require() returns FALSE with a warning",
        "require() loads twice as fast",
        "No difference"
      ),
      mcqCorrect = 1,
      mcqExpl = "`library()` fails immediately when a package is missing—preventing silent failures later."
    ),
    rLesson(
      num = 80,
      level = RLevel.ADVANCED,
      topic = "Creating Custom Functions",
      intro = "Production-grade custom functions combine clear defaults, input validation, custom infix operators, and clean return structures.",
      def = "Custom functions package domain logic cleanly—supporting optional `...` forwarding, custom infix `%op%` operators, and structured diagnostics.",
      detail = "You can even define your own infix operators by enclosing the name in `%...%` (like `` `%not_in%` <- function(x, y) !(x %in% y) ``)! Combined with `stopifnot()` guards, your custom helpers become clean reusable building blocks.",
      points = listOf(
        "Custom infix names must start and end with `%` and be backticked when assigned.",
        "Validate numeric/non-empty inputs at the top of the function."
      ),
      syntax = """`%not_in%` <- function(x, table) !(x %in% table)""",
      exSummary = "Build a custom %notin% infix operator and z-score normalizer function.",
      program = """`%notin%` <- function(x, table) !(x %in% table)

z_score <- function(x) {
  stopifnot(is.numeric(x), length(x) > 1)
  (x - mean(x, na.rm = TRUE)) / sd(x, na.rm = TRUE)
}

cat("Items not in ban list:", c("R", "spam", "Python")[c("R", "spam", "Python") %notin% c("spam")], "\n")
cat("Z-scores:", round(z_score(c(10, 20, 30)), 2), "\n")""",
      output = """Items not in ban list: R Python
Z-scores: -1 0 1""",
      lines = listOf(
        "`%notin%` <- function(...)" to "Defines a readable custom infix membership negation operator.",
        "z_score(c(10, 20, 30))" to "Standardizes mean to 0 and standard deviation to 1."
      ),
      apps = listOf("Feature scaling helpers, custom pipeline operators, KPI validators"),
      errors = listOf("Forgetting backticks `` `%op%` `` when assigning a custom infix operator"),
      practice = listOf("Create a `min_max_scale(x)` function scaling values cleanly between 0 and 1."),
      mcqQ = "Which syntax defines a valid custom infix operator named `%like%` in R?",
      mcqOpts = listOf(
        "infix %like% <- function(a, b) ...",
        "`%like%` <- function(a, b) ...",
        "def %like%(a, b) ...",
        "%like% = def(a, b) ..."
      ),
      mcqCorrect = 1,
      mcqExpl = "Custom infix operators are enclosed in backticks (`%op%`) when bound to a two-argument function."
    ),
    rLesson(
      num = 81,
      level = RLevel.ADVANCED,
      topic = "Object-Oriented Programming in R",
      intro = "R supports multiple OOP paradigms built around functional generic dispatch or encapsulated reference classes.",
      def = "R's main OOP systems are **S3** (lightweight generic functions), **S4** (formal strict classes/slots), and **Reference Classes / R6** (mutable encapsulated objects).",
      detail = "Unlike Java or C++ where methods live inside classes (`obj.print()`), classical R OOP (S3 and S4) uses generic functions (`summary(obj)`, `plot(obj)`) that dispatch based on the `class()` of the first argument (`summary.lm`, `summary.data.frame`). R6 brings traditional mutable `obj${'$'}method()` OOP when reference state is needed.",
      points = listOf(
        "S3 powers almost all Base R models (`lm`, `glm`, `t.test`) and Tidyverse objects.",
        "S4 dominates Bioconductor genomics packages requiring strict schema validation.",
        "R6 powers modern stateful libraries like Shiny and testthat."
      ),
      syntax = """# Functional OOP (S3/S4): generic(object)
# Encapsulated OOP (R6): object${'$'}method()""",
      exSummary = "Inspect S3 generic method dispatch with methods().",
      program = """cat("S3 print methods > 100:", length(methods("print")) > 100, "\n")
df <- data.frame(a = 1:3, b = 4:6)
cat("Class of df:", class(df), "\n")""",
      output = """S3 print methods > 100: TRUE
Class of df: data.frame""",
      lines = listOf(
        "methods(\"print\")" to "Lists registered S3 methods dispatched automatically by print()."
      ),
      apps = listOf("Extending `summary()` and `plot()` for custom statistical estimators"),
      errors = listOf("Expecting `obj.method()` dot syntax to invoke a method in R (dot is just part of an identifier!)"),
      practice = listOf("Run `methods(\"summary\")` to see different types handled by `summary()`."),
      mcqQ = "In Base R S3 and S4 OOP, how are methods typically invoked?",
      mcqOpts = listOf(
        "object.method()",
        "generic_function(object)",
        "object->method()",
        "call(object, method)"
      ),
      mcqCorrect = 1,
      mcqExpl = "Functional OOP in R calls a generic function like `summary(obj)` or `plot(obj)` which dispatches by class."
    ),
    rLesson(
      num = 82,
      level = RLevel.ADVANCED,
      topic = "S3 Classes",
      intro = "S3 is R's simplest, most widely used object-oriented system—flexible, fast, and lightweight.",
      def = "An S3 object is simply a base R list or vector with a `class` attribute attached, paired with generic dispatch functions named `generic.classname`.",
      detail = "Create a generic via `UseMethod(\"name\")`, and implement class behavior cleanly as `name.my_class <- function(x, ...)`. For example, defining `print.student` automatically customizes how `print(s)` renders any object of class `\"student\"`!",
      points = listOf(
        "Attach class via `structure(list(...), class = \"student\")` or `class(obj) <- \"student\"`.",
        "R automatically resolves `generic.classname` when `generic(obj)` is called."
      ),
      syntax = """student <- function(name, gpa) {
  structure(list(name = name, gpa = gpa), class = "student")
}
print.student <- function(x, ...) cat(x${'$'}name, "GPA:", x${'$'}gpa, "\n")""",
      exSummary = "Build a custom S3 constructor and custom print.student method.",
      program = """new_student <- function(name, gpa) {
  structure(list(name = name, gpa = gpa), class = "student")
}
print.student <- function(x, ...) {
  cat("Student[", x${'$'}name, "] -> GPA:", x${'$'}gpa, "\n", sep = "")
}
s <- new_student("Ananya", 3.92)
cat("Class:", class(s), "\n")
print(s)""",
      output = """Class: student
Student[Ananya] -> GPA:3.92""",
      lines = listOf(
        "structure(..., class = \"student\")" to "Tags list with S3 class \"student\".",
        "print.student" to "Called automatically when print(s) runs."
      ),
      apps = listOf("Custom model results supporting `print()`, `summary()`, `predict()`, `plot()`"),
      errors = listOf("Forgetting `...` in custom `print.myclass <- function(x, ...)` breaks S3 generic signature consistency"),
      practice = listOf("Add a `summary.student` method that prints Honors if `gpa >= 3.5`."),
      mcqQ = "What naming pattern connects a generic function `summary()` to an S3 class named `bank_acct`?",
      mcqOpts = listOf("bank_acct::summary", "summary.bank_acct", "summary_bank_acct", "bank_acct.summary"),
      mcqCorrect = 1,
      mcqExpl = "S3 methods always use the `generic.classname` naming convention (`summary.bank_acct`)."
    ),
    rLesson(
      num = 83,
      level = RLevel.ADVANCED,
      topic = "S4 Classes",
      intro = "S4 provides formal class definitions with typed slots and strict validation for large scientific frameworks.",
      def = "Define S4 classes with `setClass()`, instantiate with `new()`, access fields via `@` (slots), and register methods via `setMethod()`.",
      detail = "Unlike S3 where any typo in a field silently works, S4 strictly enforces slot names and types (from the built-in `methods` package). Bioconductor packages rely heavily on S4 for genomic containers like `SummarizedExperiment`.",
      points = listOf(
        "`setClass(\"Name\", slots = c(field = \"numeric\"))` defines strict typed slots.",
        "Access S4 slots using `@` (e.g., `obj@field`) or `slot(obj, \"field\")`."
      ),
      syntax = """setClass("Account", slots = c(owner = "character", balance = "numeric"))
acc <- new("Account", owner = "Dev", balance = 500)""",
      exSummary = "Define an S4 Account class with typed slots and setMethod.",
      program = """library(methods)
setClass("Account", slots = c(owner = "character", balance = "numeric"))
setMethod("show", "Account", function(object) {
  cat("S4 Account(", object@owner, "): $", object@balance, "\n", sep = "")
})
acc <- new("Account", owner = "Dev", balance = 1250)
cat("isS4:", isS4(acc), "| Balance slot:", acc@balance, "\n")
show(acc)""",
      output = """isS4: TRUE | Balance slot: 1250
S4 Account(Dev): $1250""",
      lines = listOf(
        "setClass(\"Account\", slots = ...)" to "Enforces owner must be character and balance must be numeric.",
        "acc@balance" to "Accesses S4 slot directly with `@`."
      ),
      apps = listOf("Bioconductor genomic containers, enterprise risk models requiring schema safety"),
      errors = listOf("Trying to access S4 slots with `${'$'}` instead of `@`"),
      practice = listOf("Create an S4 `Point` class with `x = \"numeric\"`, `y = \"numeric\"` and compute distance."),
      mcqQ = "Which operator accesses a formal slot inside an S4 object in R?",
      mcqOpts = listOf("$", "@", "::", "->"),
      mcqCorrect = 1,
      mcqExpl = "S4 slots are accessed with `@` (e.g., `obj@balance`)."
    ),
    rLesson(
      num = 84,
      level = RLevel.ADVANCED,
      topic = "Reference Classes (RC) & R6 Overview",
      intro = "Reference Classes (Base R) and R6 (CRAN) bring familiar mutable `object${'$'}method()` OOP to R.",
      def = "Unlike copy-on-modify S3/S4 objects, RC (`setRefClass`) and R6 (`R6Class`) mutate state in-place using reference semantics.",
      detail = "Base R ships with **Reference Classes** (`methods::setRefClass`) where methods modify fields with `<<-`. The popular CRAN package **R6** (`install.packages(\"R6\")`) improves on RC with cleaner syntax, true `public`/`private` encapsulation, `self${'$'}...` access, and lower memory overhead—used widely in Shiny, plumber, and torch.",
      points = listOf(
        "Objects are mutated in-place (changes visible across all references).",
        "Base R uses `setRefClass()`; modern R packages prefer `R6::R6Class()`."
      ),
      syntax = """# Base R Reference Class:
Counter <- setRefClass("Counter", fields = list(val = "numeric"),
  methods = list(inc = function() { val <<- val + 1 }))""",
      exSummary = "Build and mutate a Base R Reference Class Counter in-place.",
      program = """library(methods)
Counter <- setRefClass("Counter",
  fields = list(count = "numeric"),
  methods = list(
    increment = function(step = 1) { count <<- count + step }
  )
)
c1 <- Counter${'$'}new(count = 0)
c1${'$'}increment(5)
c1${'$'}increment(3)
cat("In-place Counter value:", c1${'$'}count, "\n")""",
      output = """In-place Counter value: 8""",
      lines = listOf(
        "setRefClass(\"Counter\", ...)" to "Creates a mutable reference class in Base R.",
        "count <<- count + step" to "Updates field in-place on the instance."
      ),
      apps = listOf("Database connection pools, Shiny stateful modules, stateful simulation agents"),
      errors = listOf("Using regular `<-` instead of `<<-` inside RC methods creates a local variable instead of updating the field"),
      practice = listOf("Compare assigning `c2 <- c1` on a Reference Class vs an S3 list."),
      mcqQ = "Why is `R6` (or Reference Classes) chosen over S3 for database connections or game states?",
      mcqOpts = listOf(
        "R6 only stores integers",
        "R6 objects mutate in-place via reference semantics without copying",
        "R6 removes all functions",
        "S3 cannot hold lists"
      ),
      mcqCorrect = 1,
      mcqExpl = "R6 and RC provide mutable reference semantics with encapsulated `obj${'$'}method()` calls."
    ),
    rLesson(
      num = 85,
      level = RLevel.ADVANCED,
      topic = "Data Visualization",
      intro = "Visualizing distributions and relationships turns raw numbers into instant human insight.",
      def = "R offers three flagship visualization layers: Base R graphics, Lattice, and the Tidyverse **ggplot2** Grammar of Graphics.",
      detail = "Choose the right chart for your question: **Histograms** & **Density plots** show single numeric distributions, **Boxplots** compare spreads/outliers across groups, **Bar charts** summarize category counts, **Scatter plots** reveal correlations between two numbers, and **Line charts** track trends over time.",
      points = listOf(
        "Explore rapidly with Base R one-liners (`hist(x)`, `plot(x, y)`).",
        "Polish publication charts and multi-panel facets with `ggplot2`."
      ),
      syntax = """# Quick EDA: hist(df${'$'}score)
# Publication chart: ggplot(df, aes(x, y)) + geom_point()""",
      exSummary = "Build a quick distribution and ASCII bar visual summary directly in console.",
      program = """sales <- c(Jan = 4, Feb = 7, Mar = 5, Apr = 9)
for (nm in names(sales)) {
  bar <- paste(rep("#", sales[[nm]]), collapse = "")
  cat(sprintf("%-4s | %s (%d)\n", nm, bar, sales[[nm]]))
}""",
      output = """Jan  | #### (4)
Feb  | ####### (7)
Mar  | ##### (5)
Apr  | ######### (9)""",
      lines = listOf(
        "rep(\"#\", sales[[nm]])" to "Builds text bar chart representing monthly sales counts."
      ),
      apps = listOf("Executive BI dashboards, scientific figures, EDA outlier detection"),
      errors = listOf("Plotting categorical counts with a line chart instead of a bar chart"),
      practice = listOf("Pick the best chart type for: (a) Salary distribution, (b) Height vs Weight."),
      mcqQ = "Which chart type is best for viewing the distribution shape and skewness of a single continuous numeric variable?",
      mcqOpts = listOf("Pie chart", "Histogram", "Scatter plot", "Bar plot of IDs"),
      mcqCorrect = 1,
      mcqExpl = "Histograms bin continuous values to show frequency shape, peaks, and skewness clearly."
    ),
    rLesson(
      num = 86,
      level = RLevel.ADVANCED,
      topic = "Base R Graphics",
      intro = "Base R graphics let you generate scatter plots, histograms, boxplots, and bar charts immediately with zero packages.",
      def = "Core Base graphics functions include `plot()`, `hist()`, `barplot()`, `boxplot()`, `pie()`, plus `par()` for multi-chart grids.",
      detail = "Base plotting follows an ink-on-canvas model: call a high-level function (`plot(x, y, main = \"Title\", xlab = \"X\", col = \"blue\", pch = 19)`), then layer extra guides with `abline()`, `lines()`, `points()`, or `legend()`. Export cleanly to PNG/PDF with `png(\"chart.png\"); ...; dev.off()`.",
      points = listOf(
        "`par(mfrow = c(1, 2))` places two charts side by side.",
        "`dev.off()` finalizes and flushes graphics devices like `png()` or `pdf()`."
      ),
      syntax = """plot(x, y, main = "Trend", col = "steelblue", pch = 16)
abline(lm(y ~ x), col = "red", lwd = 2)""",
      exSummary = "Render a Base R scatter + regression line safely to a temporary PDF file and inspect it.",
      program = """out_pdf <- tempfile(fileext = ".pdf")
pdf(out_pdf)
x <- 1:5
y <- c(2, 4, 5, 4, 7)
plot(x, y, main = "Base R Trend", xlab = "Time", ylab = "Score", pch = 19)
abline(lm(y ~ x), lwd = 2)
invisible(dev.off())
cat("Base plot generated -> exists:", file.exists(out_pdf), "| non-empty:", file.info(out_pdf)${'$'}size > 1000, "\n")
unlink(out_pdf)""",
      output = """Base plot generated -> exists: TRUE | non-empty: TRUE""",
      lines = listOf(
        "pdf(out_pdf)" to "Opens off-screen PDF graphics device.",
        "plot(...); abline(lm(y ~ x))" to "Draws points and overlays fitted regression line cleanly.",
        "invisible(dev.off())" to "Closes device cleanly without printing 'null device 1' to console."
      ),
      apps = listOf("Rapid diagnostic plots (`plot(lm_model)`), automated PDF batch plots"),
      errors = listOf("Forgetting `dev.off()` leaves exported PNG/PDF files empty or locked"),
      practice = listOf("Write a script saving `hist(rnorm(100))` inside a `png()` device."),
      mcqQ = "What does calling `dev.off()` do after opening `png(\"plot.png\")`?",
      mcqOpts = listOf(
        "Deletes the PNG file",
        "Closes the graphics device and finishes writing the image to disk",
        "Clears all Environment variables",
        "Uninstalls graphics package"
      ),
      mcqCorrect = 1,
      mcqExpl = "`dev.off()` closes the active graphics device so the file is flushed completely to disk."
    ),
    rLesson(
      num = 87,
      level = RLevel.ADVANCED,
      topic = "ggplot2",
      intro = "ggplot2 is R's premier visualization library implementing Leland Wilkinson's Grammar of Graphics.",
      def = "`ggplot2` builds charts layer-by-layer using `+`: `ggplot(data, aes(...)) + geom_*() + labs(...) + theme_*()`.",
      detail = "Every ggplot rests on three pillars: **Data** (`data.frame`), **Aesthetics** (`aes(x = ..., y = ..., color = ...)` mapping columns to visual properties), and **Geometries** (`geom_point()`, `geom_line()`, `geom_col()`, `geom_boxplot()`, `geom_histogram()`). Add `facet_wrap(~category)` to split one chart into small multiples instantly!",
      points = listOf(
        "Layers combine with `+` (not `|>`!).",
        "Put column mappings inside `aes()`, fixed constants (like `color = \"blue\"`) outside `aes()`."
      ),
      syntax = """library(ggplot2)
ggplot(mtcars, aes(x = wt, y = mpg, color = factor(cyl))) +
  geom_point(size = 3) +
  geom_smooth(method = "lm", se = FALSE) +
  labs(title = "Weight vs MPG", x = "Weight", y = "MPG") +
  theme_minimal()""",
      exSummary = "Inspect ggplot2 workflow and summarize mtcars grouping structure ready for plotting.",
      program = """# ggplot2 Grammar of Graphics template:
# ggplot(mtcars, aes(x = wt, y = mpg)) + geom_point() + theme_minimal()

has_gg <- requireNamespace("ggplot2", quietly = TRUE)
cat("ggplot2 installed:", has_gg, "\n")
agg <- aggregate(mpg ~ cyl, data = mtcars, FUN = function(x) round(mean(x), 1))
print(agg)""",
      output = """ggplot2 installed: FALSE
  cyl  mpg
1   4 26.7
2   6 19.7
3   8 15.1""",
      lines = listOf(
        "aggregate(mpg ~ cyl, data = mtcars, ...)" to "Computes the exact group summary averages that `geom_col()` plots."
      ),
      apps = listOf("Publication journals (BBC/Economist styles), faceted multi-cohort dashboards"),
      errors = listOf("Putting `+` at the start of a new line instead of the end of the previous line breaks ggplot chaining"),
      practice = listOf("Describe the 3 required components of every `ggplot()` call: Data, `aes()`, and `geom_*()`."),
      mcqQ = "Which symbol chains layers together inside a `ggplot2` expression?",
      mcqOpts = listOf("|>", "%>%", "+", "->"),
      mcqCorrect = 2,
      mcqExpl = "`ggplot2` layers (geoms, scales, labs, themes) are added using `+`."
    ),
    rLesson(
      num = 88,
      level = RLevel.ADVANCED,
      topic = "Statistical Analysis",
      intro = "Descriptive statistics summarize center, spread, and quantiles of a dataset in seconds.",
      def = "Base R's `stats` package computes central tendency (`mean`, `median`), dispersion (`sd`, `var`, `IQR`, `range`), and five-number summaries (`quantile`, `summary`).",
      detail = "Use `mean()` and `sd()` for symmetric distributions, and `median()` and `IQR()` (interquartile range) when extreme outliers skew the data. Always remember `na.rm = TRUE` if missing values exist!",
      points = listOf(
        "`sd()` and `var()` compute sample standard deviation/variance (dividing by n - 1).",
        "`summary(df)` summarizes every numeric, factor, and character column together."
      ),
      syntax = """mean(x); median(x); sd(x); var(x); IQR(x); quantile(x)""",
      exSummary = "Compute full descriptive statistics on exam scores.",
      program = """scores <- c(65, 72, 78, 84, 88, 91, 95)
cat("Mean:", round(mean(scores), 2), "| Median:", median(scores), "\n")
cat("Var:", round(var(scores), 2), "| SD:", round(sd(scores), 2), "\n")
cat("IQR:", IQR(scores), "\n")
print(quantile(scores, probs = c(0.25, 0.5, 0.75)))""",
      output = """Mean: 81.86 | Median: 84
Var: 112.48 | SD: 10.61
IQR: 14.5
 25%  50%  75%
75.0 84.0 89.5""",
      lines = listOf(
        "sd(scores)" to "Computes sample standard deviation around mean 81.86.",
        "quantile(scores, probs = ...)" to "Extracts quartiles cleanly."
      ),
      apps = listOf("A/B baseline metrics, financial volatility, quality control charts"),
      errors = listOf("Using `mean()` alone on heavily skewed income data—pair with `median()`"),
      practice = listOf("Run `summary(iris)` to inspect descriptive stats across all 5 built-in columns."),
      mcqQ = "Does Base R's `var(x)` divide by `n` (population) or `n - 1` (sample variance)?",
      mcqOpts = listOf("n", "n - 1", "n + 1", "sqrt(n)"),
      mcqCorrect = 1,
      mcqExpl = "Both `var()` and `sd()` in R use the unbiased sample denominator `n - 1`."
    ),
    rLesson(
      num = 89,
      level = RLevel.ADVANCED,
      topic = "Probability Distributions",
      intro = "R follows a remarkably consistent 4-letter naming convention (`d`, `p`, `q`, `r`) for every major probability distribution.",
      def = "For distribution `<dist>` (e.g., `norm`, `binom`, `pois`, `t`, `chisq`): `d<dist>` is density/PMF, `p<dist>` is cumulative probability (CDF), `q<dist>` is quantile (inverse CDF), and `r<dist>` generates random draws.",
      detail = "Knowing just these 4 prefixes unlocks dozens of distributions immediately: `dnorm(0)` gives normal bell-curve height, `pnorm(1.96)` gives cumulative probability (~0.975), `qnorm(0.975)` returns `1.96` (critical Z-score!), and `rnorm(100, mean = 50, sd = 5)` simulates 100 synthetic observations. Pair simulations with `set.seed(42)` for reproducible draws!",
      points = listOf(
        "`d` = density, `p` = cumulative probability, `q` = quantile, `r` = random samples.",
        "Always call `set.seed(n)` before random simulation so results reproduce identically."
      ),
      syntax = """set.seed(42)
rnorm(5, mean = 0, sd = 1)
pnorm(1.96); qnorm(0.975)""",
      exSummary = "Use dnorm, pnorm, qnorm, dbinom, and set.seed + rnorm reproducibly.",
      program = """set.seed(42)
draws <- round(rnorm(4, mean = 100, sd = 15), 2)
cat("Normal draws:", draws, "\n")
cat("P(Z <= 1.96):", round(pnorm(1.96), 4), "\n")
cat("97.5% Quantile Z:", round(qnorm(0.975), 3), "\n")
cat("P(3 heads in 5 flips):", round(dbinom(3, size = 5, prob = 0.5), 4), "\n")""",
      output = """Normal draws: 120.56 91.53 105.45 109.49
P(Z <= 1.96): 0.975
97.5% Quantile Z: 1.96
P(3 heads in 5 flips): 0.3125""",
      lines = listOf(
        "set.seed(42)" to "Fixes RNG seed so random draws remain 100% reproducible.",
        "dbinom(3, size = 5, prob = 0.5)" to "Exact binomial probability of 3 heads in 5 fair coin tosses."
      ),
      apps = listOf("Monte Carlo simulations, confidence intervals, A/B power sizing"),
      errors = listOf("Re-running `rnorm()` without `set.seed()` makes test assertions non-deterministic"),
      practice = listOf("Compute the probability of rolling <= 2 successes in `binom(10, 0.3)` via `pbinom()`."),
      mcqQ = "What does the `q` prefix stand for in `qnorm(0.95)`?",
      mcqOpts = listOf("Quick draw", "Quantile (inverse CDF)", "Quotient", "Quadratic"),
      mcqCorrect = 1,
      mcqExpl = "`q*` computes the quantile value below which the given probability mass lies."
    ),
    rLesson(
      num = 90,
      level = RLevel.ADVANCED,
      topic = "Hypothesis Testing",
      intro = "Hypothesis tests quantify whether observed differences are statistically meaningful or likely due to random chance.",
      def = "Built-in tests include Student/Welch `t.test()`, Pearson's `chisq.test()`, ANOVA `aov()`, and `wilcox.test()`, returning test statistic, confidence interval, and p-value.",
      detail = "Every statistical test evaluates a null hypothesis (H0: no difference/effect). When `p.value < alpha` (commonly `0.05`), we reject H0. You can extract fields directly from the returned test object (`res${'$'}p.value`, `res${'$'}statistic`, `res${'$'}conf.int`).",
      points = listOf(
        "Welch's two-sample `t.test(a, b)` is the default safe t-test (doesn't assume equal variances).",
        "Access numeric results programmatically via `test_res${'$'}p.value`."
      ),
      syntax = """res <- t.test(group_a, group_b)
res${'$'}p.value""",
      exSummary = "Run a two-sample Welch t-test and interpret its p-value programmatically.",
      program = """control <- c(22, 24, 21, 25, 23)
treated <- c(30, 33, 29, 34, 31)
res <- t.test(treated, control)
cat("t-statistic:", round(res${'$'}statistic, 3), "\n")
cat("p-value:", format.pval(res${'$'}p.value, digits = 3), "\n")
cat("Significant at alpha=0.05:", res${'$'}p.value < 0.05, "\n")""",
      output = """t-statistic: 7.203
p-value: 0.000129
Significant at alpha=0.05: TRUE""",
      lines = listOf(
        "t.test(treated, control)" to "Tests whether treated mean differs significantly from control mean.",
        "res${'$'}p.value < 0.05" to "Evaluates statistical significance cleanly."
      ),
      apps = listOf("Clinical A/B drug trials, product conversion testing, survey independence"),
      errors = listOf("Confusing statistical significance (`p < 0.05`) with practical effect size"),
      practice = listOf("Run `chisq.test(c(48, 52))` to test whether a coin appears fair."),
      mcqQ = "If a two-sample `t.test()` returns `p.value = 0.002` at significance level `alpha = 0.05`, what is the standard decision?",
      mcqOpts = listOf(
        "Fail to reject null hypothesis",
        "Reject the null hypothesis (statistically significant difference)",
        "Double the sample",
        "Result is invalid"
      ),
      mcqCorrect = 1,
      mcqExpl = "Since `0.002 < 0.05`, there is strong evidence against the null hypothesis."
    ),
    rLesson(
      num = 91,
      level = RLevel.ADVANCED,
      topic = "Correlation and Regression Concepts",
      intro = "Correlation measures the strength and direction of association between two variables, paving the way for regression.",
      def = "Compute covariance with `cov(x, y)` and correlation coefficient (`-1` to `+1`) with `cor(x, y, method = \"pearson\" | \"spearman\")`; test significance with `cor.test()`.",
      detail = "Pearson correlation checks linear relationships (`+1` perfect positive, `0` no linear link, `-1` perfect negative). Spearman rank correlation works better on monotonic non-linear data or when outliers exist. Remember: correlation proves association, NOT causation!",
      points = listOf(
        "`cor()` ranges strictly between `-1` and `+1`.",
        "Pass `use = \"complete.obs\"` when vectors may include missing `NA`s."
      ),
      syntax = """cor(x, y, method = "pearson")
cor.test(x, y)""",
      exSummary = "Compute covariance, Pearson correlation, and significance test between study hours and scores.",
      program = """hours <- c(1, 2, 3, 4, 5, 6)
scores <- c(52, 58, 66, 74, 81, 90)
cat("Covariance:", round(cov(hours, scores), 2), "\n")
cat("Pearson r:", round(cor(hours, scores), 4), "\n")
ct <- cor.test(hours, scores)
cat("p-value:", format.pval(ct${'$'}p.value, digits = 3), "\n")""",
      output = """Covariance: 26.7
Pearson r: 0.9988
p-value: 2.11e-06""",
      lines = listOf(
        "cor(hours, scores)" to "Finds near-perfect positive linear correlation r = 0.9988.",
        "cor.test(hours, scores)" to "Confirms p-value far below 0.05."
      ),
      apps = listOf("Feature multicollinearity checks, market factor correlation heatmaps"),
      errors = listOf("Assuming `cor = 0` means independent—parabolas like `y = x^2` have zero linear correlation!"),
      practice = listOf("Compute `cor(mtcars${'$'}wt, mtcars${'$'}mpg)` and explain the negative sign."),
      mcqQ = "What range of values can Pearson's correlation `cor(x, y)` take?",
      mcqOpts = listOf("0 to 1", "-1 to +1", "-Inf to +Inf", "0 to 100"),
      mcqCorrect = 1,
      mcqExpl = "Correlation is normalized between `-1` (perfect negative) and `+1` (perfect positive)."
    ),
    rLesson(
      num = 92,
      level = RLevel.ADVANCED,
      topic = "Linear Regression",
      intro = "Linear regression predicts a continuous target variable from one or more predictor features.",
      def = "Fit Ordinary Least Squares (OLS) linear models in R using `lm(y ~ x1 + x2, data = df)`, inspect fit via `summary()`, and forecast new cases via `predict()`.",
      detail = "R's formula notation `y ~ x` reads as 'model `y` as a linear function of `x`'. Use `coef(model)` for intercept & slope, `summary(model)${'$'}r.squared` for R² goodness-of-fit, and `predict(model, newdata = ...)` to generate predictions cleanly.",
      points = listOf(
        "Simple regression: `lm(y ~ x, data = df)`; Multiple: `lm(y ~ x1 + x2, data = df)`.",
        "`y ~ .` automatically uses all other columns in `df` as predictors."
      ),
      syntax = """model <- lm(mpg ~ wt, data = mtcars)
summary(model)
predict(model, newdata = data.frame(wt = 3.0))""",
      exSummary = "Train a linear model predicting house price from size and predict a new home.",
      program = """homes <- data.frame(sqft = c(1000, 1500, 2000, 2500), price_k = c(200, 275, 350, 425))
fit <- lm(price_k ~ sqft, data = homes)
cat("Coefficients:", round(coef(fit), 3), "\n")
cat("R-squared:", suppressWarnings(summary(fit))${'$'}r.squared, "\n")
pred <- predict(fit, newdata = data.frame(sqft = 1800))
cat("Predicted price for 1800 sqft: $", pred, "k\n", sep = "")""",
      output = """Coefficients: 50 0.15
R-squared: 1
Predicted price for 1800 sqft: $320k""",
      lines = listOf(
        "lm(price_k ~ sqft, data = homes)" to "Fits line price_k = 50 + 0.15 * sqft.",
        "predict(fit, newdata = ...)" to "Computes 50 + 0.15 * 1800 = 320."
      ),
      apps = listOf("Real-estate valuation, demand forecasting, elasticity estimation"),
      errors = listOf("Passing a vector instead of a matching-column `data.frame` to `predict(fit, newdata = ...)`"),
      practice = listOf("Fit `lm(mpg ~ wt + hp, data = mtcars)` and check `summary()${'$'}adj.r.squared`."),
      mcqQ = "Which argument name passes unseen test rows to `predict(model, ...)` in R?",
      mcqOpts = listOf("test_x =", "newdata =", "predict_df =", "input ="),
      mcqCorrect = 1,
      mcqExpl = "`predict()` expects `newdata = data.frame(...)` with matching predictor column names."
    ),
    rLesson(
      num = 93,
      level = RLevel.ADVANCED,
      topic = "Data Cleaning",
      intro = "Real-world datasets arrive with duplicates, erratic whitespace, inconsistent casing, and wrong column types—data cleaning prepares them for modeling.",
      def = "Data cleaning combines deduplication (`unique()`, `duplicated()`), text normalization (`trimws()`, `tolower()`), type parsing, and outlier/domain checks.",
      detail = "Always run a systematic cleaning checklist before analysis: (1) Deduplicate rows (`df[!duplicated(df), ]`), (2) Trim & standardize text categories, (3) Strip currency/unit symbols before `as.numeric()`, and (4) Verify ranges (`score >= 0 & score <= 100`).",
      points = listOf(
        "`unique(df)` drops exact duplicate rows immediately.",
        "`duplicated(df${'$'}id)` flags repeated primary keys for auditing."
      ),
      syntax = """clean <- unique(df)
clean${'$'}city <- trimws(tolower(clean${'$'}city))""",
      exSummary = "Deduplicate rows, trim city names, and convert currency text into numbers.",
      program = """dirty <- data.frame(
  id = c(1, 2, 2, 3),
  city = c("  Pune", "Delhi ", "Delhi ", "KOCHI "),
  fee = c("$120", "$150", "$150", "$200")
)
clean <- unique(dirty)
clean${'$'}city <- tools::toTitleCase(tolower(trimws(clean${'$'}city)))
clean${'$'}fee <- as.numeric(gsub("[^0-9.]", "", clean${'$'}fee))
print(clean)""",
      output = """  id  city fee
1  1  Pune 120
2  2 Delhi 150
4  3 Kochi 200""",
      lines = listOf(
        "unique(dirty)" to "Removes exact duplicate row 3.",
        "gsub(\"[^0-9.]\", \"\", clean${'$'}fee)" to "Strips `${'$'}` sign so fees parse cleanly as numbers."
      ),
      apps = listOf("ETL ingestion, CRM deduplication, survey cleanup before ML"),
      errors = listOf("Calling `as.numeric(\"$120\")` without stripping `${'$'}` first turns every entry into `NA`"),
      practice = listOf("Identify duplicated IDs in a sample vector using `duplicated()`."),
      mcqQ = "Which Base R function returns a logical vector identifying duplicate entries after their first appearance?",
      mcqOpts = listOf("is_dup()", "duplicated()", "repeats()", "unique_mask()"),
      mcqCorrect = 1,
      mcqExpl = "`duplicated()` flags the 2nd and subsequent occurrences of repeated elements as `TRUE`."
    ),
    rLesson(
      num = 94,
      level = RLevel.ADVANCED,
      topic = "Missing Values",
      intro = "R distinguishes unknown (`NA`), impossible math (`NaN`), infinite (`Inf`), and empty/non-existent (`NULL`) values.",
      def = "`NA` represents a missing element preserving vector slots; check missingness with `is.na()`, filter rows via `complete.cases()` or `na.omit()`, and skip inside math with `na.rm = TRUE`.",
      detail = "`NULL` represents an empty nothingness of length 0 (it vanishes inside `c(1, NULL, 3)`!), whereas `NA` reserves a missing placeholder inside data columns (`length(c(1, NA, 3)) == 3`). Because missingness propagates (`5 + NA == NA`), pass `na.rm = TRUE` to `mean`, `sum`, `sd`, or impute missing entries cleanly (e.g., median imputation).",
      points = listOf(
        "Always check with `is.na(x)`, NEVER `x == NA`.",
        "Pass `na.rm = TRUE` to statistical aggregators.",
        "`complete.cases(df)` selects rows with zero missing cells across all columns."
      ),
      syntax = """is.na(x); sum(is.na(x))
mean(x, na.rm = TRUE)
df[complete.cases(df), ]""",
      exSummary = "Detect missing values, compute stats safely with na.rm, and impute NAs with mean.",
      program = """df <- data.frame(id = 1:4, temp = c(24, NA, 28, 26))
cat("Missing count:", sum(is.na(df${'$'}temp)), "\n")
avg_temp <- mean(df${'$'}temp, na.rm = TRUE)
cat("Mean ignoring NA:", avg_temp, "\n")
df${'$'}temp[is.na(df${'$'}temp)] <- avg_temp
cat("After mean imputation:", df${'$'}temp, "\n")""",
      output = """Missing count: 1
Mean ignoring NA: 26
After mean imputation: 24 26 28 26""",
      lines = listOf(
        "sum(is.na(df${'$'}temp))" to "Counts total missing entries in column temp.",
        "df${'$'}temp[is.na(df${'$'}temp)] <- avg_temp" to "Replaces missing values with observed mean 26."
      ),
      apps = listOf("Sensor dropout handling, clinical survey cleanup, ML imputation"),
      errors = listOf("Writing `df${'$'}temp == NA`—this always yields `NA`, selecting nothing"),
      practice = listOf("Use `na.omit()` on a 4-row data frame containing one `NA` row and inspect `nrow()`."),
      mcqQ = "What happens when you execute `mean(c(10, 20, NA, 30))` without `na.rm = TRUE` in R?",
      mcqOpts = listOf("Returns 20", "Returns 15", "Returns NA", "Throws a fatal error"),
      mcqCorrect = 2,
      mcqExpl = "Missing values propagate by default in R unless `na.rm = TRUE` is explicitly passed."
    )
  )
}
