package com.example.data

import com.example.model.RInterviewQuestion

object RInterviewData {

  val categories: List<String> = listOf(
    "All",
    "Basics & Types",
    "Control Flow & Functions",
    "Data Structures",
    "Strings, Regex & Files",
    "OOP & Apply Family",
    "Statistics & Visualization"
  )

  private fun iq(
    num: Int,
    cat: String,
    q: String,
    a: String,
    code: String? = null
  ): RInterviewQuestion = RInterviewQuestion(
    id = "r_iq_${num.toString().padStart(2, '0')}",
    number = num,
    category = cat,
    question = q,
    answer = a,
    codeExample = code
  )

  val questions: List<RInterviewQuestion> = listOf(
    iq(1, "Basics & Types", "What is R and how is it related to the S language?",
      "R is a free, open-source language and environment created by Ross Ihaka and Robert Gentleman at the University of Auckland (1991–1993) as a GNU-licensed implementation inspired by Bell Labs' S language, adding Scheme-style lexical scoping and CRAN package management.",
      """cat("Version:", R.version.string, "\n")"""
    ),
    iq(2, "Basics & Types", "What is the difference between R and RStudio / Posit?",
      "R is the core statistical programming language and runtime engine maintained by the R Core Team. RStudio is a graphical IDE (source editor, console, environment, plots, help) built on top of R by Posit PBC (formerly RStudio PBC). R must be installed first for RStudio to run."
    ),
    iq(3, "Basics & Types", "What is CRAN?",
      "CRAN (Comprehensive R Archive Network) is the official global repository network hosting R binaries, manuals, and over 20,000 community-contributed packages vetted with automated R CMD check tests."
    ),
    iq(4, "Basics & Types", "Why does `class(10)` say \"numeric\" while `typeof(10)` says \"double\"?",
      "`class()` inspects the high-level S3 object class used for method dispatch (`numeric`), while `typeof()` inspects low-level internal C storage mode (`double` 64-bit float vs `integer` 32-bit for `10L`).",
      """cat(class(10), typeof(10), "|", class(10L), typeof(10L), "\n")"""
    ),
    iq(5, "Basics & Types", "Why should you write `TRUE` and `FALSE` instead of `T` and `F`?",
      "`TRUE` and `FALSE` are reserved language keywords that cannot be reassigned, whereas `T` and `F` are ordinary global variables in Base R that can accidentally be overwritten (e.g., `T <- 0`), breaking logical checks."
    ),
    iq(6, "Basics & Types", "Explain R's implicit type coercion hierarchy inside atomic vectors.",
      "Because atomic vectors must hold a single type, `c()` coerces mixed inputs along: `logical -> integer -> numeric (double) -> complex -> character`. Thus `c(TRUE, 5L, \"a\")` turns every element into character.",
      """cat(class(c(TRUE, 5L)), "->", class(c(TRUE, 5L, "a")), "\n")"""
    ),
    iq(7, "Basics & Types", "What is the difference between `<-` and `=` in R?",
      "`<-` is idiomatic for assigning objects anywhere, whereas `=` is standard for passing named arguments inside function calls (`mean(x, na.rm = TRUE)`). Note `f(x <- 5)` assigns `x` in the caller's environment, while `f(x = 5)` binds only parameter `x`."
    ),
    iq(8, "Basics & Types", "How do `print()`, `cat()`, and `sprintf()` differ?",
      "`print()` outputs full R representation with `[1]` vector indices and returns the value invisibly. `cat()` writes clean unquoted text without `[1]` markers. `sprintf()` produces formatted C-style strings like `%.2f`."
    ),
    iq(9, "Basics & Types", "What happens when dividing integers in R (`5L / 2L`)?",
      "`/` always performs floating-point division returning `2.5` (`numeric`/`double`). Use `%/%` for integer floor quotient (`2L`) and `%%` for remainder (`1L`).",
      """cat("Div:", 5L / 2L, "| IntDiv:", 5L %/% 2L, "| Mod:", 5L %% 2L, "\n")"""
    ),
    iq(10, "Basics & Types", "What is the difference between `length(\"hello\")` and `nchar(\"hello\")`?",
      "`length()` counts the number of elements in a vector (`length(\"hello\") == 1`), while `nchar()` counts characters inside each string (`nchar(\"hello\") == 5`)."
    ),
    iq(11, "Control Flow & Functions", "Why does `else` on a new line after `}` fail at top level?",
      "R evaluates complete top-level expressions immediately upon encountering a valid newline after `}`. Placing `} else {` on the same line (or wrapping inside `{}`/a function) keeps the `if-else` statement together."
    ),
    iq(12, "Control Flow & Functions", "Compare `&` vs `&&` and `|` vs `||` in R.",
      "`&` and `|` are vectorized element-wise operators for filtering vectors/columns. `&&` and `||` require scalar length-1 booleans inside `if()` conditions and short-circuit left-to-right."
    ),
    iq(13, "Control Flow & Functions", "What is vectorization and why is it faster than `for` loops in R?",
      "Vectorized operations (`a + b`, `sqrt(x)`, `ifelse()`) dispatch compiled C/Fortran loops directly over contiguous arrays in memory, avoiding R's per-iteration interpreter dispatch overhead."
    ),
    iq(14, "Control Flow & Functions", "What is vector recycling in R?",
      "When operating on vectors of unequal length, R repeats the shorter vector cyclically to match the longer vector's length (e.g., `c(1, 2, 3, 4) + c(10, 20)` yields `11 22 13 24`). If the longer length is not a clean multiple, R emits a warning.",
      """cat(c(1, 2, 3, 4) + c(10, 20), "\n")"""
    ),
    iq(15, "Control Flow & Functions", "How does copy-on-modify work when passing variables into R functions?",
      "R initially shares memory references when passing arguments, then silently creates a fresh copy only if the function modifies the object—preserving caller data immutability while avoiding unnecessary upfront copies."
    ),
    iq(16, "Control Flow & Functions", "What is the purpose of `...` (ellipsis) in R functions?",
      "`...` captures arbitrary extra positional or named arguments so a wrapper function can collect them (`c(...)` / `list(...)`) or forward them cleanly to downstream functions like `plot()` or `mean()`."
    ),
    iq(17, "Control Flow & Functions", "How does `switch()` work for integers vs character strings?",
      "When given an integer `n`, `switch(n, ...)` picks the nth item. When given a character key, `switch(key, a = ..., b = ..., default)` matches the named argument and optionally falls back to a trailing unnamed default."
    ),
    iq(18, "Control Flow & Functions", "Why is `seq_along(x)` preferred over `1:length(x)` inside loops?",
      "If `x` happens to be empty (`length 0`), `1:0` produces `c(1, 0)` causing two erroneous loop iterations! `seq_along(x)` safely returns `integer(0)`, skipping the loop cleanly."
    ),
    iq(19, "Control Flow & Functions", "What does `next` do inside a loop, and how does `repeat` stop?",
      "`next` jumps immediately to the next iteration (equivalent to `continue` in C/Python). `repeat` loops indefinitely until an explicit `break` executes."
    ),
    iq(20, "Control Flow & Functions", "What is the native pipe operator `|>` (R 4.1+) vs Tidyverse `%>%`?",
      "Native `|>` (added in Base R 4.1.0) is built directly into the R parser with zero package overhead (`x |> mean()`). Magrittr's `%>%` requires the `magrittr`/`dplyr` package and adds extra placeholder features (`_` / `.`).",
      """cat(c(4, 9, 16) |> sqrt() |> sum(), "\n")"""
    ),
    iq(21, "Data Structures", "Compare Atomic Vector vs List vs Matrix vs Data Frame.",
      "Atomic Vector (1D, single type), Matrix (2D, single type), List (1D recursive, mixed types/lengths), Data Frame (2D list of equal-length column vectors, allowing mixed column types)."
    ),
    iq(22, "Data Structures", "What happens with negative indexing `v[-1]` in R vs Python?",
      "In Python `v[-1]` gets the last element; in R `v[-1]` EXCLUDES the 1st element and returns everything else! To get the last element in R, use `v[length(v)]` or `tail(v, 1)`."
    ),
    iq(23, "Data Structures", "Explain `my_list[1]` vs `my_list[[1]]` vs `my_list${'$'}name`.",
      "`my_list[1]` preserves the list shell (returning a 1-element list). `my_list[[1]]` and `my_list${'$'}name` peel off the outer container and return the actual inner object."
    ),
    iq(24, "Data Structures", "How are matrices filled by default and how do you preserve matrix dimensions on single-row slices?",
      "Matrices fill column-by-column unless `byrow = TRUE` is passed. Slicing a single row `m[1, ]` drops to a 1D vector by default unless `drop = FALSE` (`m[1, , drop = FALSE]`) is passed."
    ),
    iq(25, "Data Structures", "What are Factors and why can `as.numeric(factor_var)` be a trap?",
      "Factors store categorical strings internally as integer level codes (`1, 2, ...`). Calling `as.numeric()` directly on factor `factor(c(\"100\", \"200\"))` returns `1, 2` instead of `100, 200`! Always call `as.numeric(as.character(f))`."
    ),
    iq(26, "Data Structures", "How do you drop a column cleanly or filter rows in a Base R data frame?",
      "Drop a column with `df${'$'}col <- NULL`. Filter rows with `df[df${'$'}score >= 80, ]` or `subset(df, score >= 80)`. Notice `subset()` also handles `NA` rows cleanly without returning `NA` rows!"
    ),
    iq(27, "Data Structures", "What is the difference between `sort(x)` and `order(x)`?",
      "`sort(x)` returns the sorted values themselves. `order(x)` returns the integer permutation indices needed to rearrange rows or vectors—making `df[order(df${'$'}col), ]` work cleanly.",
      """v <- c(30, 10, 20)
cat("sort:", sort(v), "| order indices:", order(v), "\n")"""
    ),
    iq(28, "Data Structures", "How does Base R `merge()` perform inner vs left vs outer joins?",
      "`merge(x, y, by = \"id\")` is an Inner Join by default. Pass `all.x = TRUE` for Left Join, `all.y = TRUE` for Right Join, or `all = TRUE` for Full Outer Join."
    ),
    iq(29, "Strings, Regex & Files", "Compare `grep()`, `grepl()`, `sub()`, and `gsub()`.",
      "`grep()` returns matching indices (or strings with `value = TRUE`). `grepl()` returns a logical TRUE/FALSE vector. `sub()` replaces the first match per string; `gsub()` replaces all matches."
    ),
    iq(30, "Strings, Regex & Files", "Compare `paste()` vs `paste0()`, and how does `collapse` differ from `sep`?",
      "`paste(..., sep = \" \")` inserts space by default; `paste0(...)` uses empty `\"\"`. `sep` joins corresponding positions across multiple vectors, while `collapse` squashes one vector into a single string."
    ),
    iq(31, "Strings, Regex & Files", "How do `Date`, `POSIXct`, and `POSIXlt` differ in R?",
      "`Date` stores calendar days since 1970-01-01. `POSIXct` (calendar time) stores seconds as a compact numeric timestamp ideal inside data frames. `POSIXlt` stores local time as a 9-field list (sec, min, hour, mon, year...)."
    ),
    iq(32, "Strings, Regex & Files", "Why should `row.names = FALSE` usually be passed to `write.csv()`?",
      "Without `row.names = FALSE`, R writes row index numbers (`1, 2, 3`) as an extra unnamed first column, which loads back as an unwanted `X` column when re-imported."
    ),
    iq(33, "Strings, Regex & Files", "What is the recommended way to read Excel `.xlsx` files and large CSVs in modern R?",
      "Use `readxl::read_excel()` (no Java required) for `.xls`/`.xlsx` workbooks, and `readr::read_csv()` or `data.table::fread()` for multi-hundred-MB CSV files."
    ),
    iq(34, "Strings, Regex & Files", "Why is hardcoding `setwd(\"C:/Users/...\")` discouraged in team R projects?",
      "Absolute personal paths break on collaborators' computers and servers. Instead, organize work inside RStudio Projects (`.Rproj`) paired with `file.path()` or `here::here()`."
    ),
    iq(35, "OOP & Apply Family", "Compare `apply`, `lapply`, `sapply`, `vapply`, `tapply`, and `mapply`.",
      "`apply(X, margin, f)` acts on matrix/array rows (`1`) or cols (`2`). `lapply` maps over a list and always returns a list. `sapply` simplifies when possible; `vapply` requires an explicit `FUN.VALUE` safety template. `tapply` groups vectors by factor; `mapply` zips multiple inputs.",
      """cat(vapply(list(1:2, 10:13), sum, numeric(1)), "\n")"""
    ),
    iq(36, "OOP & Apply Family", "Explain Lexical Scoping in R with an example.",
      "Under lexical scoping, free variables inside a function are looked up in the environment where the function was **defined**, not where it is called—enabling stateful closures and predictable package behavior."
    ),
    iq(37, "OOP & Apply Family", "What is the difference between `<<-` and `<-`?",
      "`<-` assigns strictly in the active local environment; `<<-` walks upward through enclosing parent environments (and eventually `.GlobalEnv`) to update an existing binding."
    ),
    iq(38, "OOP & Apply Family", "Compare `library(pkg)` vs `require(pkg)` vs `pkg::fn()`.",
      "`library()` fails loudly with an error if the package isn't installed (safe for scripts). `require()` warns and returns `FALSE`. `pkg::fn()` calls one function cleanly without attaching the entire package namespace."
    ),
    iq(39, "OOP & Apply Family", "Compare S3 vs S4 vs R6 object systems in R.",
      "S3 uses informal `class` tags and `generic.class` dispatch (powers `lm`, `data.frame`). S4 uses formal `setClass()` typed slots accessed via `@` (used in Bioconductor). R6 provides mutable encapsulated reference objects (`obj${'$'}method()`)."
    ),
    iq(40, "OOP & Apply Family", "How do `try()` and `tryCatch()` handle errors differently?",
      "`try()` catches an error and returns a `'try-error'` object quietly. `tryCatch()` lets you attach dedicated `error`, `warning`, and unconditional `finally` handler functions cleanly."
    ),
    iq(41, "OOP & Apply Family", "Name three core Base R debugging tools and what each does.",
      "`traceback()` inspects the last uncaught error call stack; `browser()` pauses execution interactively to inspect variables; `debug(fn)` triggers line-by-line stepping on future calls to `fn`."
    ),
    iq(42, "Statistics & Visualization", "Distinguish `NA`, `NaN`, `Inf`, and `NULL` in R.",
      "`NA` marks a missing value preserving vector position (`length(NA) == 1`). `NaN` is an undefined math result (`0/0`; `is.na(NaN)` is TRUE). `Inf` is infinity (`1/0`). `NULL` represents an empty nothing (`length(NULL) == 0`).",
      """cat(is.na(NA), is.na(NaN), is.nan(NA), length(NULL), "\n")"""
    ),
    iq(43, "Statistics & Visualization", "Why does `x == NA` always return `NA` and how should you test missingness?",
      "Since `NA` means 'unknown value', comparing two unknowns with `==` produces 'unknown' (`NA`). Always use `is.na(x)` or `complete.cases(df)`."
    ),
    iq(44, "Statistics & Visualization", "Explain the `d`, `p`, `q`, `r` probability distribution naming scheme.",
      "Every R distribution follows: `d*` = density/PMF, `p*` = cumulative CDF probability, `q*` = inverse quantile, and `r*` = random sample generator (e.g., `dnorm`, `pnorm`, `qnorm`, `rnorm`)."
    ),
    iq(45, "Statistics & Visualization", "Why should you call `set.seed()` before `rnorm()` or `sample()`?",
      "`set.seed(n)` locks R's pseudo-random number generator to a deterministic starting state so train/test splits, bootstrap samples, and simulations reproduce identically."
    ),
    iq(46, "Statistics & Visualization", "What does `t.test()` assume by default in R: equal or unequal variance?",
      "Base R's `t.test(x, y)` runs Welch's two-sample t-test by default (`var.equal = FALSE`), which safely handles unequal group variances."
    ),
    iq(47, "Statistics & Visualization", "How do `cov()`, `cor()`, and `lm()` relate to linear modeling?",
      "`cov(x, y)` measures unscaled joint variability, `cor(x, y)` normalizes it between `-1` and `+1`, and `lm(y ~ x, data)` fits least-squares intercept & slope predicting `y` from `x`."
    ),
    iq(48, "Statistics & Visualization", "What are the three core layers of every `ggplot2` graphic?",
      "1) **Data** (`data.frame`), 2) **Aesthetics** (`aes(x = ..., y = ..., color = ...)` mapping columns), and 3) **Geometries** (`geom_point()`, `geom_col()`, `geom_line()`), combined cleanly using `+`."
    ),
    iq(49, "Statistics & Visualization", "Inside `ggplot2::aes()`, what happens if you put `color = \"blue\"` inside `aes()` vs inside `geom_point()`?",
      "Inside `aes(color = \"blue\")`, ggplot treats `\"blue\"` as a categorical label, adding a legend and coloring points salmon-red! Always put constant visual colors outside `aes()`: `geom_point(color = \"blue\")`."
    ),
    iq(50, "Statistics & Visualization", "How does Base R `aggregate()` or `tapply()` compute grouped summaries without external packages?",
      "`tapply(df${'$'}score, df${'$'}dept, mean)` returns a named array of group means; `aggregate(score ~ dept, data = df, mean)` returns a clean ready-to-use `data.frame` grouped by formula."
    )
  )
}
