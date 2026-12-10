package com.example.data

import com.example.model.RPracticalProgram
import com.example.model.RProgramCategory

private fun rProg(
  num: Int,
  title: String,
  cat: RProgramCategory,
  diff: String,
  desc: String,
  code: String,
  output: String,
  expl: String,
  stdin: String = ""
): RPracticalProgram {
  val padded = num.toString().padStart(2, '0')
  return RPracticalProgram(
    id = "r_p_$padded",
    number = num,
    title = title,
    category = cat,
    difficulty = diff,
    problemDescription = desc,
    sourceCode = code,
    sampleStdin = stdin,
    expectedOutput = output,
    explanation = expl
  )
}

object RProgramsData {
  val programs: List<RPracticalProgram> = listOf(
    rProg(1, "Hello World & Version Print", RProgramCategory.BASIC, "Easy",
      "Print a formatted greeting and add two numbers using cat().",
      """cat("Hello, R World!\n")
cat("12 + 30 =", 12 + 30, "\n")""",
      """Hello, R World!
12 + 30 = 42""",
      "cat() concatenates strings and evaluated arithmetic expressions without [1] vector markers."
    ),
    rProg(2, "Swap Two Variables", RProgramCategory.BASIC, "Easy",
      "Swap the numeric values of two variables using a temporary variable.",
      """a <- 15; b <- 42
temp <- a; a <- b; b <- temp
cat("After swap -> a:", a, "b:", b, "\n")""",
      "After swap -> a: 42 b: 15",
      "Uses standard temporary variable exchange without altering types."
    ),
    rProg(3, "Check Data Types & Conversion", RProgramCategory.BASIC, "Easy",
      "Inspect atomic types and convert character input to numeric.",
      """txt <- "98.6"
val <- as.numeric(txt)
whole <- as.integer(val)
cat("Classes:", class(txt), class(val), class(whole), "\n")
cat("Rounded:", round(val), "\n")""",
      """Classes: character numeric integer
Rounded: 99""",
      "as.numeric() parses decimal string while as.integer() truncates toward zero."
    ),
    rProg(4, "All Arithmetic Operators", RProgramCategory.BASIC, "Easy",
      "Compute sum, difference, product, division, integer quotient, remainder, and power.",
      """x <- 23; y <- 5
cat("Add:", x + y, "Sub:", x - y, "Mul:", x * y, "\n")
cat("Div:", x / y, "IntDiv:", x %/% y, "Mod:", x %% y, "Pow:", 2^6, "\n")""",
      """Add: 28 Sub: 18 Mul: 115
Div: 4.6 IntDiv: 4 Mod: 3 Pow: 64""",
      "Demonstrates R-specific %% (modulo), %/% (integer division), and ^ (exponent)."
    ),
    rProg(5, "Celsius to Fahrenheit Converter", RProgramCategory.BASIC, "Easy",
      "Convert a vector of Celsius readings to Fahrenheit.",
      """celsius <- c(0, 20, 37, 100)
fahrenheit <- (celsius * 9 / 5) + 32
cat("Fahrenheit:", fahrenheit, "\n")""",
      "Fahrenheit: 32 68 98.6 212",
      "Applies formula vectorized across all 4 temperatures in one expression."
    ),
    rProg(6, "Simple & Compound Interest", RProgramCategory.BASIC, "Easy",
      "Calculate simple and compound interest rounded to 2 decimal places.",
      """p <- 10000; r <- 0.08; t <- 3
si <- p * r * t
ci <- p * (1 + r)^t - p
cat("Simple Interest:", si, "| Compound Interest:", round(ci, 2), "\n")""",
      "Simple Interest: 2400 | Compound Interest: 2597.12",
      "Exponentiation ^ computes annual compounding cleanly."
    ),
    rProg(7, "Area & Perimeter of Circle", RProgramCategory.BASIC, "Easy",
      "Compute circle area and circumference using built-in constant pi.",
      """r <- 7
area <- pi * r^2
circ <- 2 * pi * r
cat(sprintf("Area = %.2f, Circumference = %.2f\n", area, circ))""",
      "Area = 153.94, Circumference = 43.98",
      "sprintf() formats floating-point geometry output to exact decimal places."
    ),
    rProg(8, "Read Stdin Numbers and Sum", RProgramCategory.BASIC, "Easy",
      "Read space-separated numbers from standard input and compute total and mean.",
      """lines <- readLines(file("stdin"), warn = FALSE)
nums <- as.numeric(strsplit(trimws(lines[1]), "\\s+")[[1]])
cat("Count:", length(nums), "Sum:", sum(nums), "Mean:", mean(nums), "\n")""",
      "Count: 4 Sum: 100 Mean: 25",
      "Reads non-interactive stdin cleanly using readLines(file(\"stdin\")), splits tokens, and parses numeric.",
      stdin = "10 20 30 40"
    ),
    rProg(9, "Complex Number Arithmetic", RProgramCategory.BASIC, "Easy",
      "Add, multiply, and extract modulus of complex numbers.",
      """z1 <- 3 + 4i; z2 <- 1 - 2i
cat("Sum:", as.character(z1 + z2), "| Prod:", as.character(z1 * z2), "| Mod(z1):", Mod(z1), "\n")""",
      "Sum: 4+2i | Prod: 11-2i | Mod(z1): 5",
      "R handles complex arithmetic natively using i."
    ),
    rProg(10, "Even or Odd Classifier", RProgramCategory.CONTROL_FLOW, "Easy",
      "Classify single and vectorized integers as Even or Odd.",
      """nums <- c(11, 24, 37, 48)
labels <- ifelse(nums %% 2 == 0, "Even", "Odd")
cat(paste(nums, labels, sep = ":", collapse = ", "), "\n")""",
      "11:Odd, 24:Even, 37:Odd, 48:Even",
      "Vectorized ifelse() labels every number without writing an explicit loop."
    ),
    rProg(11, "Largest of Three Numbers", RProgramCategory.CONTROL_FLOW, "Easy",
      "Find the largest of three values using if / else if / else.",
      """a <- 45; b <- 89; c <- 62
largest <- if (a >= b && a >= c) {
  a
} else if (b >= c) {
  b
} else {
  c
}
cat("Largest:", largest, "\n")""",
      "Largest: 89",
      "Demonstrates R's value-returning if / else if expression."
    ),
    rProg(12, "Leap Year Checker", RProgramCategory.CONTROL_FLOW, "Easy",
      "Verify whether given years are leap years.",
      """is_leap <- function(y) (y %% 4 == 0 && y %% 100 != 0) || (y %% 400 == 0)
years <- c(1900, 2000, 2024, 2026)
for (yr in years) cat(yr, "->", is_leap(yr), "\n")""",
      """1900 -> FALSE
2000 -> TRUE
2024 -> TRUE
2026 -> FALSE""",
      "Encodes Gregorian leap year divisibility rules using && and ||."
    ),
    rProg(13, "Grade Calculator with Switch & Ladder", RProgramCategory.CONTROL_FLOW, "Easy",
      "Convert score to letter grade and print motivational remark via switch().",
      """score <- 87
grade <- if (score >= 90) "A+" else if (score >= 80) "A" else if (score >= 70) "B" else "C"
msg <- switch(grade, "A+" = "Outstanding", A = "Excellent", B = "Good", "Keep Practicing")
cat("Grade:", grade, "-", msg, "\n")""",
      "Grade: A - Excellent",
      "Combines else-if tier assignment with switch() lookup."
    ),
    rProg(14, "Multiplication Table Generator", RProgramCategory.CONTROL_FLOW, "Easy",
      "Print multiplication table rows using a for loop.",
      """n <- 7
for (i in 1:5) {
  cat(sprintf("%d x %d = %d\n", n, i, n * i))
}""",
      """7 x 1 = 7
7 x 2 = 14
7 x 3 = 21
7 x 4 = 28
7 x 5 = 35""",
      "Iterates 1..5 cleanly using sprintf formatting."
    ),
    rProg(15, "Factorial with While Loop", RProgramCategory.CONTROL_FLOW, "Easy",
      "Compute n! iteratively using a while loop.",
      """n <- 6; fact <- 1; k <- 1
while (k <= n) {
  fact <- fact * k
  k <- k + 1
}
cat("6! =", fact, "\n")""",
      "6! = 720",
      "Multiplies accumulator until counter k exceeds n."
    ),
    rProg(16, "Reverse Digits & Palindrome Check", RProgramCategory.CONTROL_FLOW, "Medium",
      "Reverse an integer mathematically using while, %%, and %/% and check palindrome.",
      """n <- 12321; orig <- n; rev_num <- 0
while (n > 0) {
  rev_num <- rev_num * 10 + (n %% 10)
  n <- n %/% 10
}
cat("Reversed:", rev_num, "| Palindrome:", orig == rev_num, "\n")""",
      "Reversed: 12321 | Palindrome: TRUE",
      "Extracts last digit with %% 10 and shifts via integer division %/% 10."
    ),
    rProg(17, "Fibonacci Sequence Generator", RProgramCategory.CONTROL_FLOW, "Medium",
      "Generate first N Fibonacci numbers into a pre-allocated integer vector.",
      """n <- 8
fib <- numeric(n)
fib[1] <- 0; fib[2] <- 1
for (i in 3:n) fib[i] <- fib[i - 1] + fib[i - 2]
cat("Fibonacci:", fib, "\n")""",
      "Fibonacci: 0 1 1 2 3 5 8 13",
      "Pre-allocates vector with numeric(n) for clean O(n) loop speed."
    ),
    rProg(18, "Prime Number Checker with Break", RProgramCategory.CONTROL_FLOW, "Medium",
      "Determine whether an integer is prime exiting early via break.",
      """is_prime <- function(n) {
  if (n < 2) return(FALSE)
  if (n == 2) return(TRUE)
  for (d in 2:floor(sqrt(n))) {
    if (n %% d == 0) return(FALSE)
  }
  TRUE
}
for (x in c(1, 2, 15, 29)) cat(x, "prime?", is_prime(x), "\n")""",
      """1 prime? FALSE
2 prime? TRUE
15 prime? FALSE
29 prime? TRUE""",
      "Checks divisors only up to sqrt(n) for efficiency."
    ),
    rProg(19, "Skip Multiples with Next Statement", RProgramCategory.CONTROL_FLOW, "Easy",
      "Print numbers 1..12 skipping multiples of 3 using next.",
      """out <- c()
for (i in 1:12) {
  if (i %% 3 == 0) next
  out <- c(out, i)
}
cat("Filtered:", out, "\n")""",
      "Filtered: 1 2 4 5 7 8 10 11",
      "Uses next (R's continue) whenever i %% 3 == 0."
    ),
    rProg(20, "Repeat Loop Sum Until Threshold", RProgramCategory.CONTROL_FLOW, "Easy",
      "Accumulate integers until sum >= 50 using repeat and break.",
      """total <- 0; k <- 1
repeat {
  total <- total + k
  if (total >= 50) break
  k <- k + 1
}
cat("Stopped at k =", k, "| Total =", total, "\n")""",
      "Stopped at k = 10 | Total = 55",
      "Demonstrates repeat loop terminating cleanly when sum crosses 50."
    ),
    rProg(21, "Recursive Factorial & Power", RProgramCategory.FUNCTIONS, "Medium",
      "Implement recursive factorial and fast power calculation.",
      """fact_rec <- function(n) if (n <= 1) 1 else n * Recall(n - 1)
pow_rec <- function(b, e) if (e == 0) 1 else b * Recall(b, e - 1)
cat("7! =", fact_rec(7), "| 3^5 =", pow_rec(3, 5), "\n")""",
      "7! = 5040 | 3^5 = 243",
      "Recall() reliably recurses without hardcoding function name."
    ),
    rProg(22, "GCD via Euclidean Recursion", RProgramCategory.FUNCTIONS, "Medium",
      "Find Greatest Common Divisor of two integers using Euclid's algorithm.",
      """gcd <- function(a, b) if (b == 0) a else Recall(b, a %% b)
cat("GCD(48, 18) =", gcd(48, 18), "\n")
cat("LCM(48, 18) =", (48 * 18) / gcd(48, 18), "\n")""",
      """GCD(48, 18) = 6
LCM(48, 18) = 144""",
      "Uses modulo reduction recursively to find GCD and derive LCM."
    ),
    rProg(23, "Variadic Calculator with Ellipsis", RProgramCategory.FUNCTIONS, "Medium",
      "Accept variable arguments using `...` and return multi-metric list.",
      """analyze <- function(..., round_digits = 2) {
  vals <- c(...)
  list(
    n = length(vals),
    sum = sum(vals),
    mean = round(mean(vals), round_digits)
  )
}
res <- analyze(12, 18, 25, 31)
cat("n:", res${'$'}n, "sum:", res${'$'}sum, "mean:", res${'$'}mean, "\n")""",
      "n: 4 sum: 86 mean: 21.5",
      "Captures variadic inputs into c(...) while providing default rounding option."
    ),
    rProg(24, "Closure Function Factory Counter", RProgramCategory.FUNCTIONS, "Hard",
      "Build a stateful step counter using lexical scoping and <<-.",
      """make_counter <- function(start = 0) {
  val <- start
  function(step = 1) {
    val <<- val + step
    val
  }
}
c1 <- make_counter(10)
cat("Clicks:", c1(), c1(5), c1(), "\n")""",
      "Clicks: 11 16 17",
      "Each closure retains its own private lexical val environment."
    ),
    rProg(25, "Custom Infix Operator", RProgramCategory.FUNCTIONS, "Medium",
      "Create `%between%` infix operator to test inclusive bounds.",
      """`%between%` <- function(x, rng) x >= rng[1] & x <= rng[2]
ages <- c(12, 19, 25, 65)
cat("18..30 mask:", ages %between% c(18, 30), "\n")""",
      "18..30 mask: FALSE TRUE TRUE FALSE",
      "Infix function applies cleanly element-wise across entire vector."
    ),
    rProg(26, "Higher-Order Function Pipeline", RProgramCategory.FUNCTIONS, "Medium",
      "Combine Filter(), Map(), and Reduce() on a numeric list.",
      """nums <- as.list(1:6)
evens <- Filter(function(x) x %% 2 == 0, nums)
squares <- Map(function(x) x^2, evens)
total <- Reduce(`+`, squares)
cat("Sum of even squares:", total, "\n")""",
      "Sum of even squares: 56",
      "2^2 + 4^2 + 6^2 = 4 + 16 + 36 = 56."
    ),
    rProg(27, "Vector Slicing & Exclusion", RProgramCategory.VECTORS_MATRICES, "Easy",
      "Demonstrate positive, range, negative exclusion, and logical indexing.",
      """v <- c(10, 25, 40, 55, 70)
cat("Slice 2..4:", v[2:4], "\n")
cat("Drop 1st & 5th:", v[-c(1, 5)], "\n")
cat("Multiple of 5 & >30:", v[v > 30 & v %% 5 == 0], "\n")""",
      """Slice 2..4: 25 40 55
Drop 1st & 5th: 25 40 55
Multiple of 5 & >30: 40 55 70""",
      "Shows all key Base R vector indexing styles."
    ),
    rProg(28, "Vector Recycling & Z-Scores", RProgramCategory.VECTORS_MATRICES, "Easy",
      "Center and scale a vector by subtracting mean and dividing by sd.",
      """x <- c(10, 20, 30, 40, 50)
centered <- x - mean(x)
cat("Centered:", centered, "| Sum of centered:", sum(centered), "\n")""",
      "Centered: -20 -10 0 10 20 | Sum of centered: 0",
      "mean(x) recycles automatically across all 5 elements."
    ),
    rProg(29, "Set Operations on Vectors", RProgramCategory.VECTORS_MATRICES, "Easy",
      "Compute union, intersection, and asymmetric setdiff between skill vectors.",
      """team_a <- c("R", "Python", "SQL")
team_b <- c("Python", "Java", "R")
cat("Union:", union(team_a, team_b), "\n")
cat("Common:", intersect(team_a, team_b), "\n")
cat("Only A:", setdiff(team_a, team_b), "\n")""",
      """Union: R Python SQL Java
Common: R Python
Only A: SQL""",
      "Base R set operations deduplicate and compare character/numeric vectors."
    ),
    rProg(30, "Sort, Order, Rank & Which", RProgramCategory.VECTORS_MATRICES, "Medium",
      "Inspect sorted values, sort indices, ranks, and positions.",
      """scores <- c(72, 95, 84, 95)
cat("Sorted:", sort(scores), "\n")
cat("Order indices:", order(scores), "\n")
cat("Max index:", which.max(scores), "| All max:", which(scores == max(scores)), "\n")""",
      """Sorted: 72 84 95 95
Order indices: 1 3 2 4
Max index: 2 | All max: 2 4""",
      "which.max() returns first max index; which(x == max(x)) finds ties."
    ),
    rProg(31, "Matrix Creation & Row/Col Sums", RProgramCategory.VECTORS_MATRICES, "Easy",
      "Build a labeled matrix and aggregate rows and columns rapidly.",
      """m <- matrix(c(10, 20, 30, 40, 50, 60), nrow = 2, byrow = TRUE)
cat("Row totals:", rowSums(m), "\n")
cat("Col means:", colMeans(m), "\n")""",
      """Row totals: 60 150
Col means: 25 35 45""",
      "rowSums() and colMeans() compute matrix totals directly."
    ),
    rProg(32, "Matrix Multiplication & Transpose", RProgramCategory.VECTORS_MATRICES, "Medium",
      "Multiply matrices via %*% and inspect transpose t().",
      """A <- matrix(c(1, 2, 3, 4), nrow = 2, byrow = TRUE)
B <- matrix(c(5, 6, 7, 8), nrow = 2, byrow = TRUE)
P <- A %*% B
cat("P[1,]:", P[1, ], "| P[2,]:", P[2, ], "\n")
cat("t(A)[1,]:", t(A)[1, ], "\n")""",
      """P[1,]: 19 22 | P[2,]: 43 50
t(A)[1,]: 1 3""",
      "Demonstrates mathematical dot-product multiplication and transpose."
    ),
    rProg(33, "Solve Linear System Ax = b", RProgramCategory.VECTORS_MATRICES, "Hard",
      "Solve 2x + y = 5 and x + 3y = 10 using solve(A, b).",
      """A <- matrix(c(2, 1, 1, 3), nrow = 2, byrow = TRUE)
b <- c(5, 10)
sol <- solve(A, b)
cat("Solution x =", sol[1], "y =", sol[2], "\n")""",
      "Solution x = 1 y = 3",
      "Check: 2(1) + 3 = 5 and 1 + 3(3) = 10."
    ),
    rProg(34, "3D Array Layer Aggregation", RProgramCategory.VECTORS_MATRICES, "Medium",
      "Create a 2x2x3 array and compute layer sums via apply().",
      """arr <- array(1:12, dim = c(2, 2, 3))
layer_sums <- apply(arr, 3, sum)
cat("Layer sums:", layer_sums, "\n")""",
      "Layer sums: 10 26 42",
      "MARGIN = 3 aggregates across each 2x2 slice in the 3rd dimension."
    ),
    rProg(35, "Heterogeneous List & Double Brackets", RProgramCategory.DATA_STRUCTURES, "Easy",
      "Inspect a named list mixing types and extract inner elements safely.",
      """emp <- list(name = "Kiran", skills = c("R", "SQL"), exp = 4)
cat("Skill 2:", emp${'$'}skills[2], "| Type of emp[[3]]:", class(emp[[3]]), "\n")""",
      "Skill 2: SQL | Type of emp[[3]]: numeric",
      "$ and [[]] unwrap stored components directly."
    ),
    rProg(36, "Frequency Table & Ordered Factors", RProgramCategory.DATA_STRUCTURES, "Easy",
      "Build ordered factor levels and compute frequency counts.",
      """priority <- factor(c("High", "Low", "High", "Med", "Low"),
  levels = c("Low", "Med", "High"), ordered = TRUE)
tbl <- table(priority)
cat("Counts (Low Med High):", tbl, "\n")
cat("High count:", tbl["High"], "\n")""",
      """Counts (Low Med High): 2 1 2
High count: 2""",
      "Explicit levels preserve Low -> Med -> High ordering instead of alphabetical sorting."
    ),
    rProg(37, "Create & Summarize Data Frame", RProgramCategory.DATA_STRUCTURES, "Easy",
      "Construct a student data frame and calculate average score.",
      """df <- data.frame(
  name = c("Asha", "Ben", "Cara"),
  score = c(85, 92, 78)
)
cat("Rows:", nrow(df), "| Top scorer:", df${'$'}name[which.max(df${'$'}score)], "| Mean:", mean(df${'$'}score), "\n")""",
      "Rows: 3 | Top scorer: Ben | Mean: 85",
      "which.max(df${'$'}score) locates row index of top student."
    ),
    rProg(38, "Filter & Sort Data Frame Rows", RProgramCategory.DATA_STRUCTURES, "Medium",
      "Filter employees earning > 60k and sort descending by salary.",
      """emp <- data.frame(
  name = c("Neha", "Raj", "Sara", "Vikram"),
  dept = c("DS", "Ops", "DS", "DS"),
  sal = c(82000, 55000, 94000, 71000)
)
res <- subset(emp, dept == "DS" & sal > 60000)
res <- res[order(-res${'$'}sal), ]
cat("Ranked DS >60k:", res${'$'}name, "\n")""",
      "Ranked DS >60k: Sara Neha Vikram",
      "Combines multi-condition subset() with order(-sal) sorting."
    ),
    rProg(39, "Add Derived Columns & Aggregate by Group", RProgramCategory.DATA_STRUCTURES, "Medium",
      "Add revenue column and group totals by category using aggregate().",
      """orders <- data.frame(
  cat = c("Book", "Pen", "Book", "Pen"),
  price = c(15, 3, 20, 2),
  qty = c(2, 10, 1, 5)
)
orders${'$'}revenue <- orders${'$'}price * orders${'$'}qty
agg <- aggregate(revenue ~ cat, data = orders, sum)
cat(paste(agg${'$'}cat, agg${'$'}revenue, sep = ":", collapse = " | "), "\n")""",
      "Book:50 | Pen:40",
      "aggregate(y ~ group, data, sum) computes SQL GROUP BY sums in Base R."
    ),
    rProg(40, "Merge (SQL Inner & Left Join) Two Data Frames", RProgramCategory.DATA_STRUCTURES, "Medium",
      "Join customers and orders tables using Base R merge().",
      """cust <- data.frame(id = 1:3, name = c("A", "B", "C"))
ord <- data.frame(id = c(1, 3, 1), amt = c(50, 80, 30))
joined <- merge(cust, ord, by = "id", all.x = TRUE)
cat("Joined rows:", nrow(joined), "| B amount:", joined${'$'}amt[joined${'$'}name == "B"], "\n")""",
      "Joined rows: 4 | B amount: NA",
      "all.x = TRUE produces a SQL LEFT JOIN preserving unmatched customer B."
    ),
    rProg(41, "Apply Family Matrix & List Transforms", RProgramCategory.DATA_STRUCTURES, "Medium",
      "Use apply(), sapply(), and tapply() cleanly without loops.",
      """mat <- matrix(1:9, nrow = 3, byrow = TRUE)
cat("Col max (apply):", apply(mat, 2, max), "\n")
cat("List means (sapply):", sapply(list(x = 1:5, y = 10:12), mean), "\n")""",
      """Col max (apply): 7 8 9
List means (sapply): 3 11""",
      "MARGIN = 2 applies max() down every column."
    ),
    rProg(42, "Deduplicate & Impute Missing Values", RProgramCategory.DATA_STRUCTURES, "Medium",
      "Remove duplicate rows and impute numeric NA with column median.",
      """raw <- data.frame(id = c(1, 2, 2, 3), val = c(10, NA, NA, 30))
dedup <- unique(raw)
med <- median(dedup${'$'}val, na.rm = TRUE)
dedup${'$'}val[is.na(dedup${'$'}val)] <- med
cat("Clean IDs:", dedup${'$'}id, "| Imputed vals:", dedup${'$'}val, "\n")""",
      "Clean IDs: 1 2 3 | Imputed vals: 10 20 30",
      "unique() removes repeated rows; is.na() targets missing entries cleanly."
    ),
    rProg(43, "S3 Object Class & Custom Print", RProgramCategory.DATA_STRUCTURES, "Hard",
      "Define an S3 Rectangle class with custom area() and print() methods.",
      """rect <- function(w, h) structure(list(w = w, h = h), class = "rect")
area <- function(x) UseMethod("area")
area.rect <- function(x) x${'$'}w * x${'$'}h
r <- rect(6, 4)
cat("Class:", class(r), "| Area:", area(r), "\n")""",
      "Class: rect | Area: 24",
      "UseMethod() dispatches to area.rect dynamically by object class."
    ),
    rProg(44, "S4 Formal Class with Typed Slots", RProgramCategory.DATA_STRUCTURES, "Hard",
      "Create an S4 Book class and validate typed slot creation.",
      """library(methods)
setClass("Book", slots = c(title = "character", pages = "numeric"))
b <- new("Book", title = "R Guide", pages = 320)
cat("isS4:", isS4(b), "| Title:", b@title, "| Pages:", b@pages, "\n")""",
      "isS4: TRUE | Title: R Guide | Pages: 320",
      "S4 slots enforce strict type contracts at instantiation."
    ),
    rProg(45, "Word Frequency Counter via String Split", RProgramCategory.STRINGS_FILES, "Medium",
      "Tokenize a sentence cleanly and count word occurrences with table().",
      """txt <- tolower("R is fun and R is fast")
words <- strsplit(txt, "\\s+")[[1]]
counts <- table(words)
cat("r count:", counts["r"], "| unique words:", length(counts), "\n")""",
      "r count: 2 | unique words: 5",
      "strsplit() separates whitespace tokens and table() counts unique frequencies."
    ),
    rProg(46, "Regex Pattern Validation & Cleaning", RProgramCategory.STRINGS_FILES, "Medium",
      "Extract numeric prices from currency text and validate SKU codes.",
      """skus <- c("SKU-102", "BAD99", "SKU-450")
cat("Valid SKUs:", skus[grepl("^SKU-[0-9]{3}$", skus)], "\n")
prices <- c("$1,250.50", "$49.00")
clean_nums <- as.numeric(gsub("[^0-9.]", "", prices))
cat("Sum:", sum(clean_nums), "\n")""",
      """Valid SKUs: SKU-102 SKU-450
Sum: 1299.5""",
      "Uses anchored grepl() for SKU pattern and gsub() to strip currency punctuation."
    ),
    rProg(47, "Date Parsing & Elapsed Days", RProgramCategory.STRINGS_FILES, "Easy",
      "Convert strings to Date objects and calculate age/duration in days.",
      """d1 <- as.Date("15-08-2026", format = "%d-%m-%Y")
d2 <- as.Date("2026-10-29")
cat("Days between:", as.numeric(d2 - d1), "| Weekday of d2:", weekdays(d2), "\n")""",
      "Days between: 75 | Weekday of d2: Thursday",
      "Handles both custom format parsing and built-in calendar arithmetic."
    ),
    rProg(48, "Write & Read Temporary CSV File", RProgramCategory.STRINGS_FILES, "Medium",
      "Persist a data frame to CSV without row names and read it back cleanly.",
      """df <- data.frame(city = c("Pune", "Kochi"), temp = c(29, 31))
tmp <- tempfile(fileext = ".csv")
write.csv(df, tmp, row.names = FALSE)
loaded <- read.csv(tmp)
cat("Loaded rows:", nrow(loaded), "| Avg temp:", mean(loaded${'$'}temp), "\n")
unlink(tmp)""",
      "Loaded rows: 2 | Avg temp: 30",
      "Clean round-trip CSV serialization using tempfile() and row.names = FALSE."
    ),
    rProg(49, "Text File Logging & Line Search", RProgramCategory.STRINGS_FILES, "Medium",
      "Write logs to a temp file, append a warning, and grep matching lines.",
      """logf <- tempfile(fileext = ".log")
writeLines(c("INFO Boot ok", "WARN Low memory"), logf)
cat("ERROR Timeout\n", file = logf, append = TRUE)
lines <- readLines(logf)
errs <- grep("WARN|ERROR", lines, value = TRUE)
cat("Alerts:", paste(errs, collapse = " ; "), "\n")
unlink(logf)""",
      "Alerts: WARN Low memory ; ERROR Timeout",
      "Combines writeLines(), append cat(), readLines(), and grep(value = TRUE)."
    ),
    rProg(50, "TryCatch Error Recovery Pipeline", RProgramCategory.STRINGS_FILES, "Medium",
      "Parse mixed inputs cleanly with tryCatch() without crashing on errors.",
      """safe_inv <- function(x) {
  tryCatch({
    val <- suppressWarnings(as.numeric(x))
    if (is.na(val) || val == 0) stop("Invalid divisor")
    1 / val
  }, error = function(e) NA_real_)
}
res <- sapply(c("4", "0", "abc", "2"), safe_inv)
cat("Reciprocals:", res, "\n")""",
      "Reciprocals: 0.25 NA NA 0.5",
      "Catches invalid numeric/zero errors cleanly inside sapply()."
    ),
    rProg(51, "Descriptive Statistics Summary", RProgramCategory.STATISTICS, "Easy",
      "Compute mean, median, variance, standard deviation, and IQR.",
      """x <- c(12, 15, 18, 22, 25, 30, 38)
cat("Mean:", round(mean(x), 2), "Median:", median(x), "\n")
cat("SD:", round(sd(x), 2), "IQR:", IQR(x), "\n")""",
      """Mean: 22.86 Median: 22
SD: 9.03 IQR: 11""",
      "Summarizes both location (mean/median) and spread (SD/IQR)."
    ),
    rProg(52, "Weighted Average & Mode Function", RProgramCategory.STATISTICS, "Medium",
      "Compute weighted grade mean and statistical mode (most frequent element).",
      """marks <- c(80, 90, 70); credits <- c(3, 4, 2)
cat("Weighted Mean:", round(weighted.mean(marks, credits), 2), "\n")
get_mode <- function(v) names(which.max(table(v)))
cat("Mode:", get_mode(c("A", "B", "A", "C", "A")), "\n")""",
      """Weighted Mean: 82.22
Mode: A""",
      "R has weighted.mean() built in; frequency mode uses table() + which.max()."
    ),
    rProg(53, "Normal Distribution & Z-Scores", RProgramCategory.STATISTICS, "Medium",
      "Compute standardized z-scores and cumulative pnorm() tail probability.",
      """cat("P(Z <= 1.96):", round(pnorm(1.96), 4), "\n")
cat("Two-tailed p(|Z| >= 1.96):", round(2 * (1 - pnorm(1.96)), 4), "\n")
cat("99th percentile Z:", round(qnorm(0.99), 3), "\n")""",
      """P(Z <= 1.96): 0.975
Two-tailed p(|Z| >= 1.96): 0.05
99th percentile Z: 2.326""",
      "Uses pnorm() for CDF probabilities and qnorm() for inverse quantiles."
    ),
    rProg(54, "Binomial & Poisson Probabilities", RProgramCategory.STATISTICS, "Medium",
      "Evaluate exact discrete probabilities using dbinom() and ppois().",
      """# Probability of exactly 4 heads in 6 fair tosses
cat("dbinom(4,6,0.5):", round(dbinom(4, 6, 0.5), 4), "\n")
# Probability of <= 2 events when mean lambda = 3
cat("ppois(2, lambda=3):", round(ppois(2, lambda = 3), 4), "\n")""",
      """dbinom(4,6,0.5): 0.2344
ppois(2, lambda=3): 0.4232""",
      "Direct discrete probability modeling in Base stats."
    ),
    rProg(55, "Monte Carlo Pi Estimation", RProgramCategory.STATISTICS, "Hard",
      "Estimate Pi reproducibly with set.seed() and uniform random coordinates.",
      """set.seed(42)
n <- 10000
x <- runif(n, -1, 1); y <- runif(n, -1, 1)
pi_est <- 4 * mean((x^2 + y^2) <= 1)
cat("Estimated Pi (n=10000):", round(pi_est, 4), "\n")""",
      "Estimated Pi (n=10000): 3.1272",
      "Uses vectorized runif() points inside unit circle without any loop."
    ),
    rProg(56, "Two-Sample Welch t-Test", RProgramCategory.STATISTICS, "Medium",
      "Test whether treatment group mean significantly exceeds control group mean.",
      """ctrl <- c(42, 45, 44, 41, 43)
trt <- c(51, 54, 50, 53, 52)
res <- t.test(trt, ctrl)
cat("t:", round(res${'$'}statistic, 3), "p < 0.001:", res${'$'}p.value < 0.001, "\n")""",
      "t: 9 p < 0.001: TRUE",
      "Extracts t-statistic and p-value cleanly from t.test() S3 result."
    ),
    rProg(57, "Chi-Square Goodness of Fit", RProgramCategory.STATISTICS, "Medium",
      "Test if observed die rolls deviate significantly from fair uniform rolls.",
      """rolls <- c(20, 22, 18, 20, 19, 21)
res <- chisq.test(rolls)
cat("Chi-sq:", round(res${'$'}statistic, 3), "| p-value:", round(res${'$'}p.value, 3), "\n")""",
      "Chi-sq: 0.5 | p-value: 0.992",
      "p-value ~0.992 shows zero evidence against a fair die."
    ),
    rProg(58, "Simple Linear Regression & Prediction", RProgramCategory.STATISTICS, "Medium",
      "Fit lm() model on built-in pressure-like points and forecast unseen x.",
      """x <- c(1, 2, 3, 4, 5)
y <- c(3, 5, 7, 9, 11)
m <- lm(y ~ x)
pred <- predict(m, newdata = data.frame(x = c(6, 10)))
cat("Intercept & Slope:", round(coef(m), 2), "\n")
cat("Predictions(6, 10):", pred, "\n")""",
      """Intercept & Slope: 1 2
Predictions(6, 10): 13 21""",
      "lm(y ~ x) recovers exact slope 2 and intercept 1 cleanly."
    ),
    rProg(59, "Correlation Matrix on Built-in mtcars", RProgramCategory.STATISTICS, "Medium",
      "Compute pairwise Pearson correlations among mpg, hp, and wt in mtcars.",
      """sub <- mtcars[, c("mpg", "hp", "wt")]
cm <- round(cor(sub), 3)
print(cm)""",
      """      mpg     hp     wt
mpg  1.000 -0.776 -0.868
hp  -0.776  1.000  0.659
wt  -0.868  0.659  1.000""",
      "Shows strong negative correlation (-0.868) between car weight and MPG."
    ),
    rProg(60, "Train/Test Split + RMSE Evaluation", RProgramCategory.STATISTICS, "Hard",
      "Split mtcars 75/25 reproducibly, train lm(), and compute test RMSE.",
      """set.seed(123)
idx <- sample(seq_len(nrow(mtcars)), size = floor(0.75 * nrow(mtcars)))
train <- mtcars[idx, ]; test <- mtcars[-idx, ]
model <- lm(mpg ~ wt + hp, data = train)
preds <- predict(model, newdata = test)
rmse <- sqrt(mean((test${'$'}mpg - preds)^2))
cat("Train rows:", nrow(train), "Test rows:", nrow(test), "| Test RMSE:", round(rmse, 2), "\n")""",
      "Train rows: 24 Test rows: 8 | Test RMSE: 1.98",
      "Implements complete supervised regression holdout validation workflow in 6 lines."
    )
  )
}
