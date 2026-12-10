package com.example.data

import com.example.model.RLesson
import com.example.model.RLevel

object RLessonsIntermediatePart2Data {
  val lessons: List<RLesson> = listOf(
    rLesson(
      num = 44,
      level = RLevel.INTERMEDIATE,
      topic = "Vectors",
      intro = "Vectors are the most fundamental building block of R—even a single number is a 1-element vector.",
      def = "An atomic vector is a 1-dimensional ordered sequence where every element shares the exact same data type.",
      detail = "Homogeneity (same data type across all elements) enables R to perform ultra-fast C-level vectorized math across millions of observations at once. You inspect vector count with `length(v)` and type with `typeof(v)`.",
      points = listOf(
        "Every element in an atomic vector must share one type.",
        "Vectorized functions (`sqrt`, `+`, `*`, `sum`, `mean`) apply cleanly without loops."
      ),
      syntax = """v <- c(10, 20, 30, 40)
length(v)""",
      exSummary = "Create a vector, inspect its length, and run vectorized math.",
      program = """prices <- c(100, 200, 350)
taxed <- prices * 1.18
cat("Length:", length(prices), "| Taxed prices:", taxed, "\n")""",
      output = """Length: 3 | Taxed prices: 118 236 413""",
      lines = listOf(
        "prices <- c(100, 200, 350)" to "Creates 3-element numeric vector.",
        "prices * 1.18" to "Multiplies every price by 1.18 automatically."
      ),
      apps = listOf("Sensor streams, salary columns, probability weights"),
      errors = listOf("Mixing character + numbers silently turns numbers into strings"),
      practice = listOf("Create a vector of 4 temperatures in Celsius and convert all to Fahrenheit."),
      mcqQ = "Can a single atomic vector in R hold both true numbers and text strings without conversion?",
      mcqOpts = listOf(
        "Yes, each element keeps its own type",
        "No, R automatically coerces all elements to a single common type (character)",
        "Only if created with vec()",
        "Only in RStudio"
      ),
      mcqCorrect = 1,
      mcqExpl = "Atomic vectors are strictly homogeneous; mixed inputs coerce to the richest type (`character`)."
    ),
    rLesson(
      num = 45,
      level = RLevel.INTERMEDIATE,
      topic = "Vector Creation",
      intro = "R gives multiple concise ways to construct vectors manually, sequentially, or by repetition.",
      def = "Vectors are created using `c()`, range colon `:`, `seq()`, `rep()`, or named constructor `numeric(n)` / `character(n)`.",
      detail = "Use `c(...)` for explicit values, `1:10` for unit steps, `seq(from, to, by)` or `length.out` for decimal or fixed-count intervals, and `rep(val, times)` or `each` for patterns. Named vectors (`c(math = 90, cs = 95)`) even let you index elements by label!",
      points = listOf(
        "`seq(0, 1, length.out = 5)` -> `0 0.25 0.5 0.75 1`.",
        "`numeric(5)` allocates five zeros cleanly before a loop."
      ),
      syntax = """c(1, 2, 3); 1:5
seq(0, 1, by = 0.25)
rep(1:2, each = 2)""",
      exSummary = "Construct vectors using c(), :, seq(), rep(), and named keys.",
      program = """v1 <- c(math = 92, science = 88)
v2 <- seq(0, 1, length.out = 5)
v3 <- rep(c("A", "B"), each = 2)
cat("Named science:", v1["science"], "\n")
cat("Seq:", v2, "\n")
cat("Rep each:", v3, "\n")""",
      output = """Named science: 88
Seq: 0 0.25 0.5 0.75 1
Rep each: A A B B""",
      lines = listOf(
        "seq(0, 1, length.out = 5)" to "Generates 5 evenly spaced points from 0 to 1.",
        "rep(c(\"A\", \"B\"), each = 2)" to "Repeats each element twice before moving to next."
      ),
      apps = listOf("Grid generation, test group labels, pre-allocation"),
      errors = listOf("Mixing up `times` vs `each` in `rep()`"),
      practice = listOf("Build a countdown vector `10:1` and an evenly spaced 6-point vector from 0 to 100."),
      mcqQ = "What does `rep(c(1, 2), each = 3)` return?",
      mcqOpts = listOf("1 2 1 2 1 2", "1 1 1 2 2 2", "3 6", "1 2 3"),
      mcqCorrect = 1,
      mcqExpl = "`each = 3` repeats each individual element three times in a row."
    ),
    rLesson(
      num = 46,
      level = RLevel.INTERMEDIATE,
      topic = "Vector Indexing",
      intro = "Vector indexing extracts, omits, slices, or modifies specific elements using square brackets `[]`.",
      def = "R supports 4 indexing styles inside `v[...]`: positive integers, negative integers (exclusion), logical masks, and character names.",
      detail = "Remember R starts at index `1`! `v[c(1, 3)]` picks the 1st and 3rd items. Negative indices EXCLUDE positions: `v[-1]` returns everything EXCEPT the first item! Logical indexing `v[v > 20]` extracts every item passing the condition.",
      points = listOf(
        "1-based indexing: first item is `v[1]`, last item is `v[length(v)]`.",
        "Negative index `v[-2]` drops element 2 (it does NOT count from the end like Python!).",
        "Logical vector `v[v >= 50]` selects all matching items."
      ),
      syntax = """v[1]; v[2:4]; v[-1]; v[v > 10]""",
      exSummary = "Extract, exclude, filter, and modify vector elements via indexing.",
      program = """v <- c(15, 42, 8, 60, 29)
cat("First:", v[1], "| Slice 2..4:", v[2:4], "\n")
cat("Without 3rd:", v[-3], "\n")
cat("Over 25:", v[v > 25], "\n")""",
      output = """First: 15 | Slice 2..4: 42 8 60
Without 3rd: 15 42 60 29
Over 25: 42 60 29""",
      lines = listOf(
        "v[-3]" to "Excludes the 3rd element (8) cleanly.",
        "v[v > 25]" to "Keeps only elements where condition is TRUE."
      ),
      apps = listOf("Outlier removal, train/test splitting, subgroup extraction"),
      errors = listOf("Assuming `v[-1]` returns the last element like Python—in R `v[-1]` removes element 1!"),
      practice = listOf("Drop the 2nd and 4th items from `c(10, 20, 30, 40, 50)` using `v[-c(2, 4)]`."),
      mcqQ = "What does `v <- c(10, 20, 30); v[-1]` return in R?",
      mcqOpts = listOf("30", "10", "20 30", "Error"),
      mcqCorrect = 2,
      mcqExpl = "Negative index `-1` excludes the first element, leaving `20 30`."
    ),
    rLesson(
      num = 47,
      level = RLevel.INTERMEDIATE,
      topic = "Vector Operations",
      intro = "Vector operations let you transform, combine, sort, deduplicate, and aggregate datasets cleanly without loops.",
      def = "Vector operations apply arithmetic, relational checks, sorting, set operations, and summaries directly across all items.",
      detail = "Essential operations include `sort(v)`, `order(v)`, `unique(v)`, `which(cond)` (indices of TRUE items), `any()`, `all()`, `union()`, `intersect()`, and `setdiff()`.",
      points = listOf(
        "`which(v > 50)` returns the exact index positions matching a rule.",
        "`any(...)` checks if at least one is TRUE; `all(...)` checks if every element is TRUE."
      ),
      syntax = """sort(v); unique(v); which(v > 10)
any(v > 90); all(v > 0)""",
      exSummary = "Sort, deduplicate, find matching positions, and run set checks.",
      program = """nums <- c(40, 10, 40, 25, 90)
cat("Sorted:", sort(nums), "\n")
cat("Unique:", unique(nums), "\n")
cat("Indices > 30:", which(nums > 30), "\n")
cat("Any > 80:", any(nums > 80), "| All > 0:", all(nums > 0), "\n")""",
      output = """Sorted: 10 25 40 40 90
Unique: 40 10 25 90
Indices > 30: 1 3 5
Any > 80: TRUE | All > 0: TRUE""",
      lines = listOf(
        "which(nums > 30)" to "Returns 1, 3, 5 where values exceed 30.",
        "unique(nums)" to "Removes duplicate 40 while keeping order."
      ),
      apps = listOf("De-duplicating IDs, validating constraints, ranking values"),
      errors = listOf("Confusing `sort(v)` (sorted values) with `order(v)` (sorting indices)"),
      practice = listOf("Find the common items between two tag vectors using `intersect()`."),
      mcqQ = "Which function returns the integer positions (indices) where a condition is TRUE?",
      mcqOpts = listOf("where()", "which()", "find()", "pos()"),
      mcqCorrect = 1,
      mcqExpl = "`which(condition)` returns the 1-based positions of TRUE entries."
    ),
    rLesson(
      num = 48,
      level = RLevel.INTERMEDIATE,
      topic = "Vector Recycling",
      intro = "Vector recycling automatically stretches shorter vectors to match longer ones during element-wise operations.",
      def = "When two vectors of unequal length are paired in an operation, R repeats elements of the shorter vector cyclically to match the longer vector's length.",
      detail = "Adding a single scalar (`c(1, 2, 3) + 10`) works via recycling `10` three times! If the longer length is a clean multiple of the shorter length (`4` and `2`), recycling succeeds silently. If NOT a clean multiple (e.g., `5` and `2`), R still recycles—but prints a warning `longer object length is not a multiple of shorter object length`!",
      points = listOf(
        "Clean multiples (`c(1,2,3,4) + c(10, 20)` -> `11 22 13 24`) recycle silently.",
        "Non-multiples raise a warning—often indicating a bug!"
      ),
      syntax = """c(1, 2, 3, 4) + c(10, 100)  # -> 11, 102, 13, 104""",
      exSummary = "Demonstrate clean alternating vector recycling.",
      program = """a <- c(1, 2, 3, 4)
b <- c(10, 100)
res <- a + b
cat("Recycled sum:", res, "\n")""",
      output = """Recycled sum: 11 102 13 104""",
      lines = listOf("a + b" to "R expands b into c(10, 100, 10, 100) and adds pairwise."),
      apps = listOf("Subtracting a single mean from an entire column (`x - mean(x)`), alternating weights"),
      errors = listOf("Unintended mismatched vector lengths causing silent/warned recycling bugs"),
      practice = listOf("Multiply `c(1, 2, 3, 4, 5, 6)` by `c(1, -1)` to flip alternating signs."),
      mcqQ = "What does `c(10, 20, 30, 40) + c(1, 2)` produce in R?",
      mcqOpts = listOf("11 22", "11 22 31 42", "Error", "11 22 30 40"),
      mcqCorrect = 1,
      mcqExpl = "R recycles `c(1, 2)` to `c(1, 2, 1, 2)` giving `11 22 31 42`."
    ),
    rLesson(
      num = 49,
      level = RLevel.INTERMEDIATE,
      topic = "Matrices",
      intro = "Matrices store 2-dimensional rectangular grids where every cell holds the same atomic data type.",
      def = "A matrix is an atomic vector equipped with a 2D `dim` attribute (`nrow` rows × `ncol` columns).",
      detail = "Just like vectors, matrices are homogeneous (usually numeric for linear algebra, statistics, confusion matrices, or image pixels). You inspect dimensions with `dim(m)`, `nrow(m)`, and `ncol(m)`.",
      points = listOf(
        "Matrices fill **column-wise** by default unless `byrow = TRUE` is given.",
        "Use `nrow()`, `ncol()`, `dim()` to inspect matrix dimensions."
      ),
      syntax = """m <- matrix(1:6, nrow = 2, ncol = 3)""",
      exSummary = "Create a 2x3 numeric matrix and verify dimensions.",
      program = """m <- matrix(1:6, nrow = 2, ncol = 3, byrow = TRUE)
print(m)
cat("Rows:", nrow(m), "Cols:", ncol(m), "\n")""",
      output = """     [,1] [,2] [,3]
[1,]    1    2    3
[2,]    4    5    6
Rows: 2 Cols: 3""",
      lines = listOf(
        "byrow = TRUE" to "Fills row 1 (1, 2, 3) before row 2 (4, 5, 6)."
      ),
      apps = listOf("Linear algebra, distance matrices, confusion matrices"),
      errors = listOf("Forgetting `byrow = TRUE` fills downward by columns first"),
      practice = listOf("Compare `matrix(1:4, 2, 2)` with `byrow = FALSE` vs `byrow = TRUE`."),
      mcqQ = "In what order does `matrix(1:6, nrow = 2, ncol = 3)` fill values by default?",
      mcqOpts = listOf("Row by row", "Column by column", "Diagonally", "Randomly"),
      mcqCorrect = 1,
      mcqExpl = "Base R fills matrices column-by-column unless `byrow = TRUE` is specified."
    ),
    rLesson(
      num = 50,
      level = RLevel.INTERMEDIATE,
      topic = "Matrix Creation",
      intro = "Matrices can be constructed from vectors with `matrix()` or assembled from existing rows and columns using `rbind()` and `cbind()`.",
      def = "`matrix(data, nrow, ncol, byrow, dimnames)` creates new matrices; `rbind()` stacks vectors as rows and `cbind()` attaches vectors as columns.",
      detail = "Adding meaningful `rownames()` and `colnames()` makes matrix summaries readable and lets you slice cells by label just like named vectors.",
      points = listOf(
        "`rbind()` binds rows vertically; `cbind()` binds columns side-by-side.",
        "`diag(n)` builds an n×n identity matrix immediately."
      ),
      syntax = """cbind(col1, col2)
rbind(row1, row2)
diag(3)""",
      exSummary = "Combine vectors with cbind() and label rows/columns.",
      program = """q1 <- c(120, 150)
q2 <- c(140, 175)
sales <- cbind(Q1 = q1, Q2 = q2)
rownames(sales) <- c("North", "South")
print(sales)""",
      output = """       Q1  Q2
North 120 140
South 150 175""",
      lines = listOf(
        "cbind(Q1 = q1, Q2 = q2)" to "Joins two column vectors side by side with column titles.",
        "rownames(sales) <- ..." to "Assigns human-readable region row names."
      ),
      apps = listOf("Assembling feature matrices, identity/covariance matrices"),
      errors = listOf("Binding vectors of incompatible lengths produces recycling warnings"),
      practice = listOf("Create a 3×3 identity matrix with `diag(3)` and inspect it."),
      mcqQ = "Which function stacks vectors vertically as rows of a matrix?",
      mcqOpts = listOf("cbind()", "rbind()", "rowstack()", "append()"),
      mcqCorrect = 1,
      mcqExpl = "`rbind()` (row bind) combines inputs vertically as matrix rows."
    ),
    rLesson(
      num = 51,
      level = RLevel.INTERMEDIATE,
      topic = "Matrix Indexing",
      intro = "Matrix indexing uses `[row, col]` coordinates to pinpoint individual cells, full rows, or full columns.",
      def = "Access matrix elements using `m[i, j]`; leave either slot blank (`m[i, ]` or `m[, j]`) to select an entire row or column.",
      detail = "By default, selecting a single row or column drops its 2D shape down to a 1D vector. Pass `drop = FALSE` (`m[1, , drop = FALSE]`) if you want to preserve matrix structure.",
      points = listOf(
        "`m[2, 3]` -> cell at row 2, column 3.",
        "`m[1, ]` -> entire row 1; `m[, 2]` -> entire column 2.",
        "Negative indices `m[-1, ]` exclude rows or columns."
      ),
      syntax = """m[row_idx, col_idx]
m[1, ]; m[, 2]""",
      exSummary = "Extract specific cell, entire row, and sub-matrix slices.",
      program = """m <- matrix(1:9, nrow = 3, byrow = TRUE)
cat("Row 2 Col 3:", m[2, 3], "\n")
cat("Row 1:", m[1, ], "\n")
cat("Col 2:", m[, 2], "\n")""",
      output = """Row 2 Col 3: 6
Row 1: 1 2 3
Col 2: 2 5 8""",
      lines = listOf(
        "m[2, 3]" to "Fetches cell at row 2, column 3 (value 6).",
        "m[, 2]" to "Empty row index returns all rows of column 2."
      ),
      apps = listOf("Extracting sub-grids, correlation subsets, modifying single matrix cells"),
      errors = listOf("Forgetting the comma inside `m[2]` accesses linear vector index 2 instead of row 2!"),
      practice = listOf("Extract the bottom-right 2×2 sub-matrix from a 3×3 matrix `m[2:3, 2:3]`."),
      mcqQ = "How do you select the entire 2nd column of matrix `m`?",
      mcqOpts = listOf("m[2, ]", "m[, 2]", "m[2]", "m.col(2)"),
      mcqCorrect = 1,
      mcqExpl = "In `[row, col]`, leaving the row blank (`m[, 2]`) picks all rows of column 2."
    ),
    rLesson(
      num = 52,
      level = RLevel.INTERMEDIATE,
      topic = "Matrix Operations",
      intro = "R separates element-wise matrix arithmetic from true linear-algebra matrix operations.",
      def = "Use `*` for element-wise multiplication and `%*%` for true matrix multiplication; use `t()` for transpose and `solve()` for matrix inverse.",
      detail = "Fast row/column aggregations `rowSums()`, `colSums()`, `rowMeans()`, and `colMeans()` summarize matrices in C-speed without loops.",
      points = listOf(
        "`A * B` multiplies matching positions; `A %*% B` performs dot-product matrix multiplication.",
        "`t(A)` transposes rows and columns.",
        "`rowSums(A)` and `colMeans(A)` compute totals and averages rapidly."
      ),
      syntax = """A %*% B
t(A); solve(A); rowSums(A); colMeans(A)""",
      exSummary = "Compute element-wise vs matrix product, transpose, and row/column totals.",
      program = """A <- matrix(c(1, 2, 3, 4), nrow = 2, byrow = TRUE)
B <- matrix(c(2, 0, 1, 2), nrow = 2, byrow = TRUE)
cat("Element-wise A*B row1:", (A * B)[1, ], "\n")
cat("Matrix product A%*%B row1:", (A %*% B)[1, ], "\n")
cat("Row sums:", rowSums(A), "| Col means:", colMeans(A), "\n")""",
      output = """Element-wise A*B row1: 2 0
Matrix product A%*%B row1: 4 4
Row sums: 3 7 | Col means: 2 3""",
      lines = listOf(
        "A * B" to "Multiplies each entry pairwise (1*2=2, 2*0=0).",
        "A %*% B" to "Row 1 dot cols of B: (1*2+2*1=4, 1*0+2*2=4)."
      ),
      apps = listOf("Least-squares normal equations, neural layer transformations, image filters"),
      errors = listOf("Multiplying non-conformable matrices where `ncol(A) != nrow(B)`"),
      practice = listOf("Check `A %*% solve(A)` on an invertible 2×2 matrix to obtain the identity matrix."),
      mcqQ = "Which operator performs true linear-algebra matrix multiplication in R?",
      mcqOpts = listOf("*", "**", "%*%", "matmul()"),
      mcqCorrect = 2,
      mcqExpl = "`%*%` computes matrix multiplication; `*` multiplies element-by-element."
    ),
    rLesson(
      num = 53,
      level = RLevel.INTERMEDIATE,
      topic = "Arrays",
      intro = "Arrays generalize matrices from 2 dimensions into 3 or more homogeneous dimensions.",
      def = "An array is created with `array(data, dim = c(rows, cols, layers, ...))` to hold multi-dimensional tables or tensors.",
      detail = "While matrices have `[row, col]`, a 3D array uses `[row, col, slice]`. Arrays fill column-first within slice 1, then slice 2, and so on—widely used in RGB images (height × width × 3 channels) or time-series cubes.",
      points = listOf(
        "All elements must share one atomic type.",
        "Index a 3D array with `arr[r, c, layer]`."
      ),
      syntax = """arr <- array(1:12, dim = c(2, 3, 2))""",
      exSummary = "Create a 2x3x2 3D array and slice element and layer.",
      program = """arr <- array(1:12, dim = c(2, 3, 2))
cat("Dimensions:", dim(arr), "\n")
cat("Layer 2, Row 1, Col 2:", arr[1, 2, 2], "\n")
print(arr[, , 2])""",
      output = """Dimensions: 2 3 2
Layer 2, Row 1, Col 2: 9
     [,1] [,2] [,3]
[1,]    7    9   11
[2,]    8   10   12""",
      lines = listOf(
        "dim = c(2, 3, 2)" to "2 rows, 3 columns, 2 layers.",
        "arr[, , 2]" to "Displays all rows and columns of layer 2."
      ),
      apps = listOf("Multi-channel image tensors, spatial climate grids, 3D contingency tables"),
      errors = listOf("Mismatching number of subscripts inside `arr[...]` vs `length(dim(arr))`"),
      practice = listOf("Build a `c(2, 2, 3)` array and calculate `sum(arr[, , 1])`."),
      mcqQ = "How do you access an entire 2nd layer (slice) of a 3D array `arr`?",
      mcqOpts = listOf("arr[2]", "arr[, 2]", "arr[, , 2]", "arr[2, , ]"),
      mcqCorrect = 2,
      mcqExpl = "In a 3D array `[row, col, slice]`, leaving row & col empty selects slice 2: `arr[, , 2]`."
    ),
    rLesson(
      num = 54,
      level = RLevel.INTERMEDIATE,
      topic = "Lists",
      intro = "Lists are R's Swiss-army container able to store elements of completely different types and lengths together.",
      def = "A `list` is an ordered collection of heterogeneous R objects—vectors, strings, matrices, data frames, or even nested lists.",
      detail = "Unlike atomic vectors that force mixed types into characters, `list(name = \"Asha\", scores = c(90, 95), active = TRUE)` keeps every element's native type intact. In fact, statistical models (`lm()`) and data frames themselves are built as specialized lists underneath!",
      points = listOf(
        "Created with `list(...)`, optionally giving keys to components.",
        "Elements can vary freely in data type and length."
      ),
      syntax = """student <- list(name = "Riya", age = 21, marks = c(85, 92))""",
      exSummary = "Store mixed numeric, text, vector, and logical objects in one list.",
      program = """profile <- list(
  name = "Riya",
  age = 21L,
  scores = c(85, 92, 89),
  verified = TRUE
)
cat("Name:", profile${'$'}name, "| Mean score:", mean(profile${'$'}scores), "\n")
cat("Classes:", sapply(profile, class), "\n")""",
      output = """Name: Riya | Mean score: 88.66667
Classes: character integer numeric logical""",
      lines = listOf(
        "list(...)" to "Keeps character, integer, numeric vector, and logical uncoerced.",
        "profile${'$'}scores" to "Extracts the numeric vector component by name."
      ),
      apps = listOf("JSON API responses, complex model return objects, configuration bundles"),
      errors = listOf("Expecting `mean(list(1, 2, 3))` to work directly—unlist or `sapply` first"),
      practice = listOf("Create a named list storing a matrix, a vector, and a string."),
      mcqQ = "What makes an R `list` different from an atomic vector `c()`?",
      mcqOpts = listOf(
        "Lists are 2-dimensional grids only",
        "Lists can hold mixed data types and varying element lengths without coercion",
        "Lists cannot hold numbers",
        "Lists start at index 0"
      ),
      mcqCorrect = 1,
      mcqExpl = "Lists are recursive/heterogeneous containers preserving each member's original type and length."
    ),
    rLesson(
      num = 55,
      level = RLevel.INTERMEDIATE,
      topic = "List Indexing",
      intro = "Knowing the difference between single brackets `[]` and double brackets `[[]]`/`$` avoids the #1 list confusion in R.",
      def = "`my_list[i]` returns a sub-list (still wrapped in a list container), whereas `my_list[[i]]` or `my_list${'$'}name` extracts the raw inner object itself.",
      detail = "Think of a train of cargo cars: `train[1]` gives you the 1st train car (still a train!), while `train[[1]]` opens the car and hands you the cargo inside! You can append new keys with `lst${'$'}new_key <- val` or delete one via `lst${'$'}old_key <- NULL`.",
      points = listOf(
        "`[]` preserves list wrapper (`class(x[1]) == \"list\"`).",
        "`[[]]` or `$` unwraps the actual element inside."
      ),
      syntax = """lst[1]      # sub-list
lst[[1]]    # actual element
lst${'$'}key     # actual element by name""",
      exSummary = "Compare classes and access behavior of [], [[]], and $.",
      program = """bag <- list(title = "R Notes", nums = c(10, 20, 30))
sub <- bag[2]
raw <- bag[[2]]
cat("Class of bag[2]:", class(sub), "\n")
cat("Class of bag[[2]]:", class(raw), "| Sum:", sum(raw), "\n")
cat("Via $:", bag${'$'}title, "| Nested item 2:", bag${'$'}nums[2], "\n")""",
      output = """Class of bag[2]: list
Class of bag[[2]]: numeric | Sum: 60
Via $: R Notes | Nested item 2: 20""",
      lines = listOf(
        "bag[2]" to "Remains a 1-element list.",
        "bag[[2]]" to "Extracts the raw numeric vector so sum() works."
      ),
      apps = listOf("Navigating nested JSON/XML data, reading coefficients via `model${'$'}coefficients`"),
      errors = listOf("Calling `sum(bag[2])` throws `invalid 'type' (list) of argument`—use `bag[[2]]`!"),
      practice = listOf("Add a `year = 2026` entry to a list and remove an existing entry with `<- NULL`."),
      mcqQ = "If `x <- list(a = c(1, 2, 3))`, what does `class(x[1])` return?",
      mcqOpts = listOf("numeric", "integer", "list", "vector"),
      mcqCorrect = 2,
      mcqExpl = "Single-bracket indexing `x[1]` on a list always returns a sub-list (`\"list\"`)."
    ),
    rLesson(
      num = 56,
      level = RLevel.INTERMEDIATE,
      topic = "Factors",
      intro = "Factors represent categorical variables with a fixed set of valid categories called levels.",
      def = "A `factor` stores categorical text labels internally as compact integers mapped to a lookup table of `levels`.",
      detail = "Factors tell statistical models (`lm`, `glm`) and charts (`ggplot2`) to treat strings like `\"Low\"`, `\"Medium\"`, `\"High\"` as discrete categories rather than free-form text. Use `ordered = TRUE` with explicit `levels = c(\"Low\", \"Medium\", \"High\")` so ordinal rankings sort logically instead of alphabetically!",
      points = listOf(
        "Inspect categories with `levels(f)` and counts with `table(f)`.",
        "Ordinal factors support comparisons (`f[1] < f[2]`) when `ordered = TRUE`."
      ),
      syntax = """sizes <- factor(c("M", "S", "L", "M"),
  levels = c("S", "M", "L"), ordered = TRUE)""",
      exSummary = "Create an ordered factor, count frequencies with table(), and compare levels.",
      program = """grades <- factor(c("Medium", "High", "Low", "Medium"),
  levels = c("Low", "Medium", "High"), ordered = TRUE)
cat("Levels:", levels(grades), "\n")
print(table(grades))
cat("Is Low < High?", grades[3] < grades[2], "\n")""",
      output = """Levels: Low Medium High
grades
   Low Medium   High
     1      2      1
Is Low < High? TRUE""",
      lines = listOf(
        "ordered = TRUE" to "Enables meaningful comparisons Low < Medium < High.",
        "table(grades)" to "Counts frequency of each factor level."
      ),
      apps = listOf("Regression dummy encoding, ordered bar charts, survey Likert scales"),
      errors = listOf("Calling `as.numeric(factor(c(\"10\", \"20\")))` returns internal level codes 1, 2 instead of 10, 20—use `as.numeric(as.character(f))`!"),
      practice = listOf("Create a factor for weekdays and summarize counts with `table()`."),
      mcqQ = "How should you safely convert a numeric-looking factor `f <- factor(c(\"10\", \"50\"))` back to numbers `10` and `50`?",
      mcqOpts = listOf(
        "as.numeric(f)",
        "as.numeric(as.character(f))",
        "as.integer(f)",
        "levels(f)"
      ),
      mcqCorrect = 1,
      mcqExpl = "`as.numeric(f)` returns underlying integer codes (1, 2). Convert `as.character(f)` first!"
    ),
    rLesson(
      num = 57,
      level = RLevel.INTERMEDIATE,
      topic = "Data Frames",
      intro = "Data frames are R's core spreadsheet-like table structure used in almost every data analysis workflow.",
      def = "A `data.frame` is a 2-dimensional table stored internally as a named list of equal-length column vectors.",
      detail = "Each column represents one variable (with its own homogeneous type—numeric, character, logical, factor) and each row represents one observation. Inspect datasets quickly with `head()`, `tail()`, `str()`, `summary()`, `nrow()`, `ncol()`, and `names()`.",
      points = listOf(
        "Columns can have different types, unlike matrices.",
        "Access columns via `df${'$'}col_name`, `df[[\"col_name\"]]`, or `df[, \"col_name\"]`."
      ),
      syntax = """str(df); summary(df); head(df, 3)""",
      exSummary = "Inspect a data frame's structure, column stats, and dimensions.",
      program = """df <- data.frame(
  id = 1:3,
  name = c("Ananya", "Rohan", "Kabir"),
  score = c(88, 94, 79)
)
cat("Rows:", nrow(df), "Cols:", ncol(df), "\n")
cat("Average Score:", mean(df${'$'}score), "\n")
print(df)""",
      output = """Rows: 3 Cols: 3
Average Score: 87
  id   name score
1  1 Ananya    88
2  2  Rohan    94
3  3  Kabir    79""",
      lines = listOf(
        "mean(df${'$'}score)" to "Extracts the numeric score column vector and computes its mean."
      ),
      apps = listOf("Tabular datasets, SQL result sets, CSV imports, regression inputs"),
      errors = listOf("Passing vectors of unequal lengths into `data.frame()` unless evenly divisible"),
      practice = listOf("Build a 4-row product data frame and run `summary()` on it."),
      mcqQ = "What happens if column vectors passed to `data.frame()` have different types?",
      mcqOpts = listOf(
        "R coerces all columns to character like a matrix",
        "Each column keeps its own data type independently",
        "R throws an error",
        "Numeric columns become logical"
      ),
      mcqCorrect = 1,
      mcqExpl = "Unlike matrices, each column in a `data.frame` retains its own independent type."
    ),
    rLesson(
      num = 58,
      level = RLevel.INTERMEDIATE,
      topic = "Data Frame Creation",
      intro = "Data frames can be constructed directly from vectors, converted from matrices/lists, or loaded from files.",
      def = "`data.frame(col1 = v1, col2 = v2, ...)` builds a table column-by-column; `as.data.frame()` converts matrices or named lists.",
      detail = "Since R 4.0.0, `stringsAsFactors` defaults to `FALSE`, keeping text columns as plain `character` instead of factors unless you explicitly pass `factor()` or `stringsAsFactors = TRUE`. Always verify equal row lengths across all columns.",
      points = listOf(
        "`data.frame(...)` assigns clean column headers directly.",
        "`as.data.frame(mat)` converts numeric matrices into tables."
      ),
      syntax = """students <- data.frame(
  name = c("Diya", "Arjun"),
  gpa = c(9.1, 8.7)
)""",
      exSummary = "Create a data frame from vectors and verify column classes.",
      program = """employees <- data.frame(
  emp_id = 101:103,
  dept = c("Data", "Eng", "Data"),
  salary = c(72000, 85000, 76000)
)
cat("Column classes:", sapply(employees, class), "\n")
print(employees)""",
      output = """Column classes: integer character numeric
  emp_id dept salary
1    101 Data  72000
2    102  Eng  85000
3    103 Data  76000""",
      lines = listOf(
        "sapply(employees, class)" to "Inspects the type of each column cleanly."
      ),
      apps = listOf("Structuring survey results, synthetic unit-test tables"),
      errors = listOf("Accidentally leaving out `c(...)` when creating multi-row columns"),
      practice = listOf("Create a data frame of 3 cities with population and coastal logical flags."),
      mcqQ = "Starting in R 4.0.0, what is the default class of string columns passed to `data.frame()`?",
      mcqOpts = listOf("factor", "character", "logical", "list"),
      mcqCorrect = 1,
      mcqExpl = "R 4.0.0 changed `stringsAsFactors` default to `FALSE`, keeping strings as `character`."
    ),
    rLesson(
      num = 59,
      level = RLevel.INTERMEDIATE,
      topic = "Adding and Removing Columns",
      intro = "Feature engineering constantly adds derived columns and drops unused or sensitive columns from tables.",
      def = "Add columns with `df${'$'}new_col <- expr`, `df[[\"new\"]] <- expr`, or `cbind()`; remove columns by assigning `NULL` (`df${'$'}col <- NULL`) or negative column selection (`df[, -idx]`).",
      detail = "Adding derived columns (e.g., `df${'$'}bmi <- df${'$'}weight / df${'$'}height^2`) runs completely vectorized across every row in one line. Dropping columns with `df${'$'}temp <- NULL` removes them immediately in place.",
      points = listOf(
        "`df${'$'}total <- df${'$'}price * df${'$'}qty` computes new columns vectorized.",
        "`df${'$'}temp <- NULL` deletes column `temp` cleanly."
      ),
      syntax = """df${'$'}new_col <- df${'$'}a + df${'$'}b
df${'$'}old_col <- NULL""",
      exSummary = "Compute a bonus column and remove a temporary column cleanly.",
      program = """staff <- data.frame(name = c("Meera", "Dev"), base = c(50000, 60000))
staff${'$'}bonus <- staff${'$'}base * 0.10
staff${'$'}temp <- c(1, 2)
staff${'$'}temp <- NULL
print(staff)""",
      output = """   name  base bonus
1 Meera 50000  5000
2   Dev 60000  6000""",
      lines = listOf(
        "staff${'$'}bonus <- staff${'$'}base * 0.10" to "Appends calculated 10% bonus column.",
        "staff${'$'}temp <- NULL" to "Drops the temporary column cleanly."
      ),
      apps = listOf("Feature engineering, removing PII columns before exporting reports"),
      errors = listOf("Adding a column vector whose length doesn't match `nrow(df)`"),
      practice = listOf("Add a `passed <- score >= 60` boolean column to a student table."),
      mcqQ = "Which assignment cleanly deletes a column named `notes` from data frame `df`?",
      mcqOpts = listOf("df${'$'}notes <- NA", "df${'$'}notes <- NULL", "delete(df${'$'}notes)", "rm(df${'$'}notes)"),
      mcqCorrect = 1,
      mcqExpl = "Assigning `NULL` to `df${'$'}notes` removes that column completely from `df`."
    ),
    rLesson(
      num = 60,
      level = RLevel.INTERMEDIATE,
      topic = "Filtering and Sorting Data",
      intro = "Filtering keeps rows matching criteria, while sorting ranks records from top to bottom.",
      def = "Filter rows using logical brackets `df[cond, ]` or `subset(df, cond)`, and sort rows using `df[order(df${'$'}col), ]`.",
      detail = "Remember the comma in `df[df${'$'}score >= 80, ]`—rows before the comma, columns after! Passing `-df${'$'}score` or `decreasing = TRUE` to `order()` sorts descending. Multi-column sorting works effortlessly with `order(df${'$'}dept, -df${'$'}score)`.",
      points = listOf(
        "`subset(df, score >= 80 & age < 25)` avoids repeating `df$`.",
        "`order()` returns sorted row positions to rearrange `df`."
      ),
      syntax = """df[df${'$'}score >= 80, ]
subset(df, dept == "Data")
df[order(-df${'$'}score), ]""",
      exSummary = "Filter passing students and sort highest-to-lowest score.",
      program = """df <- data.frame(
  name = c("Ali", "Bea", "Che", "Diya"),
  score = c(72, 95, 64, 88)
)
top <- subset(df, score >= 70)
ranked <- top[order(-top${'$'}score), ]
print(ranked)""",
      output = """  name score
2  Bea    95
4 Diya    88
1  Ali    72""",
      lines = listOf(
        "subset(df, score >= 70)" to "Keeps rows where score is at least 70.",
        "top[order(-top${'$'}score), ]" to "Orders remaining rows descending by score."
      ),
      apps = listOf("Leaderboards, cohort extraction, top-N customer reports"),
      errors = listOf("Calling `sort(df)` directly instead of `df[order(df${'$'}col), ]`"),
      practice = listOf("Filter products costing < $50 and sort ascending by price."),
      mcqQ = "How do you sort data frame `df` in descending order of column `salary`?",
      mcqOpts = listOf(
        "sort(df${'$'}salary)",
        "df[order(-df${'$'}salary), ]",
        "order(df, desc = TRUE)",
        "df[sort(df${'$'}salary), ]"
      ),
      mcqCorrect = 1,
      mcqExpl = "`order(-df${'$'}salary)` produces descending row indices to reorder `df`."
    )
  )
}
