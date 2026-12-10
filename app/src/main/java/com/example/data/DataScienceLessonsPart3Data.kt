package com.example.data

import com.example.model.DsClassificationItem
import com.example.model.DsCodeLanguage
import com.example.model.DsLesson
import com.example.model.DsLessonMcq
import com.example.model.DsLevel
import com.example.model.DsLineExplanation
import com.example.model.DsModule

object DataScienceLessonsPart3Data {

  val lessons: List<DsLesson> = listOf(
    // Topic 22
    DsLesson(
      id = "ds_t_22",
      number = 22,
      module = DsModule.PROGRAMMING_VIZ,
      level = DsLevel.BEGINNER,
      topicName = "Python for Data Science",
      introduction = "Python is the #1 universal programming language in Data Science because of its clean syntax, massive library ecosystem, and seamless deployment from notebook to API.",
      definition = "Python for Data Science leverages lists, dictionaries, comprehensions, virtual environments, and C-accelerated packages (NumPy, Pandas, Scikit-Learn, PyTorch) to ingest, transform, analyze, and deploy models.",
      detailedExplanation = "Python is dynamically typed and readable like pseudocode, while heavy loops delegate underneath to compiled C/Fortran code inside NumPy and Pandas. Essential built-ins for every Data Scientist include list/dict comprehensions, `zip()`, `enumerate()`, `collections.Counter`, lambda expressions, and JSON/CSV standard libraries.",
      classifications = listOf(
        DsClassificationItem("Core Built-ins", "Lists, tuples, dicts, sets, list comprehensions, `Counter`.", "Fast frequency counting and record mapping."),
        DsClassificationItem("Data & Array Stack", "NumPy (arrays), Pandas (DataFrames), Polars, SciPy.", "High-speed tabular analytics."),
        DsClassificationItem("ML & AI Stack", "Scikit-Learn, XGBoost, PyTorch, TensorFlow.", "Predictive modeling and deep learning.")
      ),
      syntax = """# Pythonic Comprehension & Dictionary Grouping
squares = [x * x for x in data if x > 0]""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """records = [("India", 120), ("USA", 95), ("India", 80), ("UK", 60)]
totals = {}
for country, sales in records:
    totals[country] = totals.get(country, 0) + sales

top_country = max(totals.items(), key=lambda kv: kv[1])
print("Sales by country:", totals)
print("Top market:", top_country)""",
      expectedInput = "4 sales tuples across India, USA, UK",
      expectedOutput = """Sales by country: {'India': 200, 'USA': 95, 'UK': 60}
Top market: ('India', 200)""",
      stepByStepExplanation = listOf(
        DsLineExplanation("totals.get(country, 0) + sales", "Safely accumulates grouped totals without KeyError."),
        DsLineExplanation("max(totals.items(), key=lambda kv: kv[1])", "Ranks countries by revenue value using a concise lambda key.")
      ),
      realWorldApplications = listOf(
        "Automating daily ETL CSV downloads, cleaning reports, and sending Slack summaries.",
        "Building REST APIs with FastAPI serving trained Scikit-Learn classifiers."
      ),
      advantages = listOf("Gentle learning curve, rich PyData libraries, works across analytics and web backends."),
      disadvantages = listOf("Pure Python `for` loops are slow on millions of elements—use vectorized NumPy/Pandas instead."),
      importantPoints = listOf(
        "Prefer vectorized library operations or built-in `sum()`/`map()` over manual nested loops on large datasets."
      ),
      practiceQuestions = listOf(
        "Use a list comprehension to double all values > 50 in `[20, 60, 45, 90]`.",
        "Sort the `totals` dictionary from highest sales to lowest."
      ),
      mcq = DsLessonMcq(
        question = "Why can Python process millions of table rows rapidly even though Python itself is an interpreted language?",
        options = listOf(
          "Python ignores memory limits",
          "Libraries like NumPy and Pandas delegate math loops to pre-compiled C/C++ kernels",
          "Python converts all code to HTML5",
          "Loops run backwards faster"
        ),
        correctIndex = 1,
        explanation = "NumPy and Pandas execute array operations inside compiled C backends, avoiding Python interpreter loop overhead."
      )
    ),

    // Topic 23
    DsLesson(
      id = "ds_t_23",
      number = 23,
      module = DsModule.PROGRAMMING_VIZ,
      level = DsLevel.BEGINNER,
      topicName = "R Programming for Data Science",
      introduction = "R was engineered from the ground up by statisticians for exploratory analysis, statistical modeling, and publication-grade ggplot2 charts.",
      definition = "R for Data Science combines native vectorized statistics, `data.frame` / Tidyverse (`dplyr`, `tidyr`, `ggplot2`) pipelines, and CRAN packages for rapid statistical inference.",
      detailedExplanation = "In R, almost everything is a vector indexed starting at 1. Adding two columns requires zero loops: `bmi <- weight / height^2`. Built-in formulas like `lm(price ~ sqft + beds, data = homes)` and `t.test()` express statistical hypotheses in one readable line. RStudio / Posit IDE provides dedicated Console, Environment, Plots, and RMarkdown reports.",
      classifications = listOf(
        DsClassificationItem("Base R & Vectors", "1-based vectors, matrices, factors, `mean()`, `sd()`, `summary()`, `lm()`.", "Instant one-line statistical summaries."),
        DsClassificationItem("Tidyverse Ecosystem", "`dplyr` (`filter`, `mutate`, `summarise`), `ggplot2` Grammar of Graphics.", "Readable piped workflows `%>%` or `|>`.")
      ),
      syntax = """# R Pipeline & Linear Model Syntax
df |> subset(score >= 80) |> summary()
model <- lm(y ~ x1 + x2, data = df)""",
      primaryLanguage = DsCodeLanguage.R,
      primaryCode = """students <- data.frame(
  name = c("Asha", "Vikram", "Neha", "Rohan"),
  dept = factor(c("DS", "CS", "DS", "CS")),
  score = c(92, 78, 88, 84)
)
students${'$'}passed <- students${'$'}score >= 80
ds_only <- subset(students, dept == "DS")
print(ds_only)
cat("DS Mean Score:", mean(ds_only${'$'}score), "\n")""",
      secondaryLanguage = DsCodeLanguage.PYTHON,
      secondaryCode = """# Equivalent logic in standard Python dictionaries
students = [{"name":"Asha","dept":"DS","score":92}, {"name":"Neha","dept":"DS","score":88}]
print("DS Mean:", sum(s["score"] for s in students) / len(students))""",
      expectedInput = "4 student records across DS and CS departments",
      expectedOutput = """  name dept score passed
1 Asha   DS    92   TRUE
3 Neha   DS    88   TRUE
DS Mean Score: 90""",
      stepByStepExplanation = listOf(
        DsLineExplanation("data.frame(...)", "Creates a columnar statistical table natively in Base R."),
        DsLineExplanation("students${'$'}passed <- students${'$'}score >= 80", "Applies a vectorized comparison across all rows without a loop."),
        DsLineExplanation("subset(students, dept == 'DS')", "Filters rows matching the DS department cleanly.")
      ),
      realWorldApplications = listOf(
        "Clinical trial biostatistics, econometric modeling, and reproducible RMarkdown academic papers."
      ),
      advantages = listOf("First-class statistical tests, CRAN ecosystem (>20,000 packages), and unmatched `ggplot2` graphics."),
      disadvantages = listOf("All objects live in RAM by default (unless using `data.table` / `arrow`), less common for web micro-services."),
      importantPoints = listOf(
        "R vector indices start at `1`, unlike Python/Java/C++ which start at `0`.",
        "Use `na.rm = TRUE` in functions like `mean(x, na.rm = TRUE)` when missing values (`NA`) exist."
      ),
      practiceQuestions = listOf(
        "Compute the mean and standard deviation of `c(15, 22, NA, 18, 25)` safely in R.",
        "Filter `students` in R for rows where `score >= 85`."
      ),
      mcq = DsLessonMcq(
        question = "In Base R, what happens if you run `mean(c(10, 20, NA, 30))` without `na.rm = TRUE`?",
        options = listOf("It returns 20", "It returns NA", "It skips 30", "It throws a compiler syntax error"),
        correctIndex = 1,
        explanation = "By default in R, `NA` propagates through reductions like `mean()` unless you explicitly specify `na.rm = TRUE`."
      )
    ),

    // Topic 24
    DsLesson(
      id = "ds_t_24",
      number = 24,
      module = DsModule.PROGRAMMING_VIZ,
      level = DsLevel.BEGINNER,
      topicName = "Tabular Grouping & Aggregation",
      introduction = "Turning raw transaction logs into cohort totals, group averages, and ranked leaderboards is a daily Data Science foundation.",
      definition = "Split-Apply-Combine aggregation groups records by a categorical key (such as region or product tier), computes summary statistics per bucket, and sorts or ranks the resulting groups.",
      detailedExplanation = "Whether using Python `collections.defaultdict`, Pandas `groupby()`, or R `aggregate()`, grouping splits rows into buckets by key, applies reductions (`sum`, `count`, `mean`), filters summary buckets exceeding a threshold, and sorts results cleanly.",
      classifications = listOf(
        DsClassificationItem("Row vs Group Filtering", "Filter raw records before grouping, or filter group totals afterward.", "Keep orders > $50 or regions > $500."),
        DsClassificationItem("Group Reductions", "Compute `count`, `sum`, `mean`, and `max` per category bucket.", "Calculate average revenue per city."),
        DsClassificationItem("Windowed Ranking", "Assign dense ranks within partitions without collapsing rows.", "Rank top 3 products inside each category.")
      ),
      syntax = """# Split-Apply-Combine in Python
grouped = defaultdict(list)
for row in orders: grouped[row['region']].append(row['amount'])""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """from collections import defaultdict

orders = [("West", 250), ("East", 400), ("West", 350), ("East", 120)]
buckets = defaultdict(list)
for region, amount in orders:
    buckets[region].append(amount)

summary = []
for region, vals in buckets.items():
    total = sum(vals)
    if total > 500:
        summary.append((region, len(vals), total, round(total / len(vals), 1)))

for row in sorted(summary, key=lambda x: x[2], reverse=True):
    print(row)""",
      secondaryLanguage = DsCodeLanguage.R,
      secondaryCode = """orders <- data.frame(region = c("West", "East", "West", "East"), amount = c(250, 400, 350, 120))
agg <- aggregate(amount ~ region, data = orders, FUN = sum)
print(agg[order(-agg${'$'}amount), ])""",
      expectedInput = "4 regional order rows across West (250, 350) and East (400, 120)",
      expectedOutput = """('West', 2, 600, 300.0)
('East', 2, 520, 260.0)""",
      stepByStepExplanation = listOf(
        DsLineExplanation("buckets[region].append(amount)", "Splits raw orders into regional lists by key."),
        DsLineExplanation("if total > 500", "Filters aggregated group summaries by threshold."),
        DsLineExplanation("sorted(..., reverse=True)", "Sorts highest earning regions first.")
      ),
      realWorldApplications = listOf(
        "Computing Monthly Active Users (MAU), churn cohorts, and customer lifetime value dashboards."
      ),
      advantages = listOf("Produces clean cohort summaries ready for charts and predictive features."),
      disadvantages = listOf("Very large unindexed Python loops can be slow—vectorize with NumPy/Pandas or R for millions of rows."),
      importantPoints = listOf(
        "Filter noisy rows early before accumulating large in-memory group dictionaries."
      ),
      practiceQuestions = listOf(
        "How does Split-Apply-Combine work on multi-key groups like `(region, year)`?",
        "Modify the Python code to also include the maximum single order per region."
      ),
      mcq = DsLessonMcq(
        question = "In the Split-Apply-Combine pattern, what does the 'Split' phase perform?",
        options = listOf(
          "Drops all numeric columns permanently",
          "Partitions rows into groups sharing the same category key",
          "Encodes strings into binary PNG pixels",
          "Randomly shuffles target labels"
        ),
        correctIndex = 1,
        explanation = "Split groups rows by key (such as region or category), Apply computes a summary function per group, and Combine merges results."
      )
    ),

    // Topic 25
    DsLesson(
      id = "ds_t_25",
      number = 25,
      module = DsModule.PROGRAMMING_VIZ,
      level = DsLevel.INTERMEDIATE,
      topicName = "NumPy",
      introduction = "NumPy (`ndarray`) provides contiguous, C-speed numerical arrays and broadcasting rules that serve as the foundation for Pandas, Scikit-Learn, and SciPy.",
      definition = "NumPy (Numerical Python) is a library providing multi-dimensional homogeneous array objects (`ndarray`), vectorized math operators, broadcasting, random generators, and linear algebra (`np.linalg`).",
      detailedExplanation = "A Python `list` holds pointers to scattered heap objects, making math slow. A NumPy array stores numbers tightly side-by-side in memory with uniform `dtype` (e.g. `float64`, `int32`), allowing SIMD vectorized math without `for` loops. Broadcasting automatically expands compatible shapes—adding a 1D column-means vector `(3,)` to every row of a `(100, 3)` matrix automatically.",
      classifications = listOf(
        DsClassificationItem("Vectorization", "Element-wise operations across whole arrays without Python loops.", "`arr * 1.18 + 50` updates 1M items in ~1 ms."),
        DsClassificationItem("Broadcasting", "Aligns trailing dimensions when combining arrays of different shapes.", "`X - X.mean(axis=0)` centers every feature column."),
        DsClassificationItem("Axis Reductions", "`axis=0` collapses down rows (column metric); `axis=1` collapses across columns (row metric).", "`scores.mean(axis=0)` computes subject averages.")
      ),
      syntax = """import numpy as np
arr = np.array([[1, 2], [3, 4]])
arr.shape | arr.dtype | arr.mean(axis=0) | A @ B""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """# NumPy Vectorized Centering Concept (Standard Python mirror for portability)
# With NumPy installed:
# import numpy as np
# X = np.array([[10.0, 200.0], [20.0, 300.0], [30.0, 400.0]])
# centered = X - X.mean(axis=0)

X = [[10.0, 200.0], [20.0, 300.0], [30.0, 400.0]]
col_means = [sum(row[j] for row in X) / len(X) for j in range(len(X[0]))]
centered = [[row[j] - col_means[j] for j in range(len(X[0]))] for row in X]
print("Column means (axis=0):", col_means)
print("Centered matrix:", centered)""",
      expectedInput = "3x2 matrix [[10, 200], [20, 300], [30, 400]]",
      expectedOutput = """Column means (axis=0): [20.0, 300.0]
Centered matrix: [[-10.0, -100.0], [0.0, 0.0], [10.0, 100.0]]""",
      stepByStepExplanation = listOf(
        DsLineExplanation("X.mean(axis=0)", "Averages vertically down rows to yield one mean per feature column `[20.0, 300.0]`."),
        DsLineExplanation("X - X.mean(axis=0)", "NumPy broadcasts `[20.0, 300.0]` across all 3 rows instantaneously.")
      ),
      realWorldApplications = listOf(
        "Image normalization (`pixels / 255.0`), cosine similarity, and PCA covariance matrices."
      ),
      advantages = listOf("Tiny memory footprint and 50x-200x faster array arithmetic than standard Python lists."),
      disadvantages = listOf("Homogeneous dtype rule: storing strings inside a float array casts everything to strings."),
      importantPoints = listOf(
        "Remember: `axis=0` operates along rows (produces per-column results); `axis=1` operates across columns (per-row results)."
      ),
      practiceQuestions = listOf(
        "What does `arr.shape` return for a matrix with 4 rows and 5 columns?",
        "How does `np.where(arr > 0, arr, 0)` implement a ReLU threshold cleanly?"
      ),
      mcq = DsLessonMcq(
        question = "In a 2D NumPy matrix `M` of shape `(100, 5)`, what does `M.mean(axis=0)` return?",
        options = listOf(
          "A single scalar average of all 500 elements",
          "5 column means (shape `(5,)`)",
          "100 row means (shape `(100,)`)",
          "A ValueError because axis=0 is invalid"
        ),
        correctIndex = 1,
        explanation = "`axis=0` collapses down the row dimension, returning one mean for each of the 5 columns."
      )
    ),

    // Topic 26
    DsLesson(
      id = "ds_t_26",
      number = 26,
      module = DsModule.PROGRAMMING_VIZ,
      level = DsLevel.INTERMEDIATE,
      topicName = "Pandas",
      introduction = "Pandas is the daily workhorse for tabular Data Science—reading CSV/Excel/Parquet tables and cleaning, filtering, joining, and summarizing datasets cleanly.",
      definition = "Pandas is a Python library built atop NumPy offering labeled 1D `Series` and 2D tabular `DataFrame` objects with expressive relational indexing, grouping, and time-series utilities.",
      detailedExplanation = "Real business tables mix integers, strings, booleans, and timestamps. Pandas aligns columns cleanly by label, supports `.loc[]` (label indexing) vs `.iloc[]` (integer position indexing), handles nulls (`isna()`, `fillna()`, `dropna()`), merges tables (`pd.merge`), and computes multi-metric `.groupby().agg()` summaries in chained readable pipelines.",
      classifications = listOf(
        DsClassificationItem("Selection (.loc vs .iloc)", "`.loc[row_cond, cols]` uses names/boolean masks; `.iloc[0:5, 0:2]` uses integer offsets.", "Select rows where `revenue > 500`."),
        DsClassificationItem("Split-Apply-Combine", "`df.groupby('city')['sales'].agg(['count', 'mean', 'sum'])` computes grouped KPIs.", "Compute regional average order value."),
        DsClassificationItem("Joins & Merge", "`pd.merge(orders, users, on='user_id', how='left')` combines related tables cleanly.", "Enrich orders with customer tier.")
      ),
      syntax = """df = pd.read_csv("sales.csv")
summary = df[df["amount"] > 0].groupby("city")["amount"].agg(["count", "mean"])""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """# Pandas GroupBy & Filter Semantics demonstrated with standard Python
rows = [
    {"city": "Pune", "plan": "Pro", "fee": 900},
    {"city": "Delhi", "plan": "Free", "fee": 0},
    {"city": "Pune", "plan": "Pro", "fee": 1100},
]
# Equivalent to: df[df["fee"] > 0].groupby("city")["fee"].mean()
paid = [r for r in rows if r["fee"] > 0]
from collections import defaultdict
grouped = defaultdict(list)
for r in paid:
    grouped[r["city"]].append(r["fee"])
for city, fees in grouped.items():
    print(f"City={city}, PaidCount={len(fees)}, AvgFee={sum(fees)/len(fees):.1f}")""",
      expectedInput = "3 subscription rows with city, plan, fee",
      expectedOutput = "City=Pune, PaidCount=2, AvgFee=1000.0",
      stepByStepExplanation = listOf(
        DsLineExplanation("[r for r in rows if r['fee'] > 0]", "Mirrors Pandas boolean mask `df[df['fee'] > 0]` removing free tier."),
        DsLineExplanation("grouped[city].append(fee)", "Mirrors `groupby('city')` aggregation into counts and means.")
      ),
      realWorldApplications = listOf(
        "Auditing million-row CSV exports, building cohort tables, and prepping clean feature matrices for Scikit-Learn."
      ),
      advantages = listOf("Expressive high-level indexing, missing-value semantics, CSV/Excel/Parquet/JSON I/O."),
      disadvantages = listOf("High memory usage (3-5x raw CSV size) on 10GB+ files—switch to Polars, DuckDB, or Spark."),
      importantPoints = listOf(
        "In Pandas chaining conditions, wrap clauses in parentheses and use `&`, `|`, `~` instead of Python `and`/`or`/`not`.",
        "Avoid `df.iterrows()` loops; prefer vectorized operations, `.assign()`, or `.map()`."
      ),
      practiceQuestions = listOf(
        "Compare `df.loc[0:2]` vs `df.iloc[0:2]`—which includes index `2`?",
        "Write the Pandas command to replace nulls in `df['age']` with the median age."
      ),
      mcq = DsLessonMcq(
        question = "In Pandas, what is the key difference between `.loc` and `.iloc`?",
        options = listOf(
          "`.loc` is label-based (inclusive bounds), whereas `.iloc` is integer-position based (exclusive end)",
          "`.iloc` only works on strings",
          "`.loc` deletes rows automatically",
          "Both are strictly identical"
        ),
        correctIndex = 0,
        explanation = "`.loc` selects using index/column labels, while `.iloc` uses 0-based integer positions following standard Python slicing."
      )
    ),

    // Topic 27
    DsLesson(
      id = "ds_t_27",
      number = 27,
      module = DsModule.PROGRAMMING_VIZ,
      level = DsLevel.INTERMEDIATE,
      topicName = "Matplotlib",
      introduction = "Matplotlib is Python's foundational plotting engine—controlling every pixel of lines, bars, subplots, annotations, and publication exports.",
      definition = "Matplotlib (`matplotlib.pyplot`) is a 2D/3D plotting library offering both quick stateful scripting (`plt.plot`) and crisp object-oriented Figure/Axes layouts (`fig, ax = plt.subplots()`).",
      detailedExplanation = "Understanding Figure vs Axes unlocks full control: the Figure is the blank canvas/window (`figsize`), and Axes are individual coordinate subplots inside it. Mastering Matplotlib helps you customize Seaborn, Pandas `.plot()`, and Scikit-Learn curve charts cleanly with legends, gridlines, annotations, and high-DPI exports (`fig.savefig('chart.png', dpi=300)`).",
      classifications = listOf(
        DsClassificationItem("Pyplot State Interface", "`plt.plot()`, `plt.title()`, `plt.show()` — fast for single quick exploratory charts.", "Single quick loss curve."),
        DsClassificationItem("Object-Oriented API", "`fig, ax = plt.subplots(1, 2)` — explicit handles for clean multi-panel dashboards.", "Side-by-side training loss and accuracy.")
      ),
      syntax = """import matplotlib.pyplot as plt
fig, ax = plt.subplots(figsize=(8, 4))
ax.plot(x, y, marker='o', label='Revenue')
ax.set(title='Monthly Trend', xlabel='Month', ylabel='USD')
ax.legend(); plt.tight_layout(); plt.show()""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """# Structured Trend Summary + ASCII Preview (matches Matplotlib ax.plot concept)
months = ["Jan", "Feb", "Mar", "Apr"]
sales  = [120, 155, 140, 190]
for m, s in zip(months, sales):
    bars = "*" * (s // 15)
    print(f"{m}: {bars:<14} ({s})")""",
      expectedInput = "4 months paired with revenue [120, 155, 140, 190]",
      expectedOutput = """Jan: ********       (120)
Feb: **********     (155)
Mar: *********      (140)
Apr: ************   (190)""",
      stepByStepExplanation = listOf(
        DsLineExplanation("fig, ax = plt.subplots()", "Separates the outer canvas (`fig`) from plot coordinates (`ax`)."),
        DsLineExplanation("ax.set(title=..., xlabel=..., ylabel=...)", "Labels axes clearly so every reader understands units immediately.")
      ),
      realWorldApplications = listOf(
        "Plotting ML learning curves, confusion matrices, and executive KPI decks."
      ),
      advantages = listOf("Total fine-grained control over every axis, tick, spine, font, and export resolution."),
      disadvantages = listOf("Requires verbose boilerplate for multi-group statistical charts compared to Seaborn."),
      importantPoints = listOf(
        "Always call `plt.tight_layout()` before saving or showing subplots so axis titles do not overlap."
      ),
      practiceQuestions = listOf(
        "What is the difference between a Matplotlib `Figure` and an `Axes` object?",
        "Write an OO Matplotlib snippet to draw two charts side-by-side (`1 row, 2 columns`)."
      ),
      mcq = DsLessonMcq(
        question = "Why is the Object-Oriented pattern `fig, ax = plt.subplots()` preferred over plain `plt.*` in complex notebooks?",
        options = listOf(
          "It skips labeling axes",
          "It gives explicit references to manage multiple subplots cleanly without global state ambiguity",
          "It runs exclusively in R",
          "It hides legends permanently"
        ),
        correctIndex = 1,
        explanation = "Using `fig` and `ax` handles prevents accidental mutations to the wrong plot when building multi-panel figures."
      )
    ),

    // Topic 28
    DsLesson(
      id = "ds_t_28",
      number = 28,
      module = DsModule.PROGRAMMING_VIZ,
      level = DsLevel.INTERMEDIATE,
      topicName = "Seaborn",
      introduction = "Seaborn builds atop Matplotlib to turn Pandas DataFrames into publication-ready statistical charts with confidence bands and color groupings in one line.",
      definition = "Seaborn is a high-level statistical data visualization library in Python tightly integrated with Pandas DataFrames for distributions, categorical comparisons, regressions, and heatmaps.",
      detailedExplanation = "Where Matplotlib draws raw `x`/`y` coordinates manually, Seaborn understands column names directly: `sns.boxplot(data=df, x='dept', y='salary', hue='gender')` automatically computes quartiles, whisker fences, colors by subgroup, and builds a legend! Other signature plots include `histplot` with KDE curves, `heatmap` for correlation matrices, and `pairplot` for whole-dataset bivariate scanning.",
      classifications = listOf(
        DsClassificationItem("Relational Plots", "`scatterplot`, `lineplot` (with automatic 95% CI shaded bands).", "Revenue trend over time across regions."),
        DsClassificationItem("Distribution Plots", "`histplot(kde=True)`, `kdeplot`, `ecdfplot`.", "Exam score bell shape & skew check."),
        DsClassificationItem("Categorical & Matrix Plots", "`boxplot`, `violinplot`, `countplot`, `heatmap(annot=True)`.", "Feature correlation matrix heatmap.")
      ),
      syntax = """import seaborn as sns
sns.boxplot(data=df, x="department", y="salary", hue="level")
sns.heatmap(df.corr(numeric_only=True), annot=True, cmap="coolwarm")""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """# Statistical Grouping Logic behind sns.boxplot / heatmap
data = [("Eng", 90), ("Eng", 110), ("Eng", 100), ("Sales", 60), ("Sales", 80)]
from collections import defaultdict
groups = defaultdict(list)
for dept, sal in data:
    groups[dept].append(sal)
for dept, vals in groups.items():
    s = sorted(vals)
    print(f"{dept}: min={s[0]}, median={s[len(s)//2]}, max={s[-1]}")""",
      secondaryLanguage = DsCodeLanguage.R,
      secondaryCode = """# Equivalent ggplot2 Grammar of Graphics in R:
# ggplot(df, aes(x = dept, y = salary, fill = dept)) + geom_boxplot()
print("ggplot2 uses aes(x, y, fill) + geom_boxplot()")""",
      expectedInput = "Grouped salaries for Eng [90, 100, 110] and Sales [60, 80]",
      expectedOutput = """Eng: min=90, median=100, max=110
Sales: min=60, median=80, max=80""",
      stepByStepExplanation = listOf(
        DsLineExplanation("data=df, x=..., y=..., hue=...", "Seaborn maps DataFrame columns directly to visual axes and colors."),
        DsLineExplanation("annot=True", "Prints exact correlation numbers inside each `sns.heatmap` cell.")
      ),
      realWorldApplications = listOf(
        "Generating correlation heatmaps during feature selection and error-distribution audits."
      ),
      advantages = listOf("One-line statistical aggregations, attractive themes, and seamless Pandas integration."),
      disadvantages = listOf("Static images only—use Plotly/Altair if end users need interactive hover tooltips."),
      importantPoints = listOf(
        "Always check `sns.heatmap(corr, annot=True, vmin=-1, vmax=1, cmap='coolwarm')` with centered `-1..1` color bounds."
      ),
      practiceQuestions = listOf(
        "Which Seaborn function visualizes pairwise scatter plots and histograms across all numeric DataFrame columns?",
        "Explain the `hue` parameter in Seaborn charts."
      ),
      mcq = DsLessonMcq(
        question = "Which Seaborn plot is ideal for visually inspecting correlation coefficients across all numeric variables at once?",
        options = listOf("sns.countplot()", "sns.heatmap() on the correlation matrix", "Pie chart", "Line plot"),
        correctIndex = 1,
        explanation = "`sns.heatmap(df.corr(numeric_only=True), annot=True)` color-codes positive and negative feature correlations clearly."
      )
    ),

    // Topic 29
    DsLesson(
      id = "ds_t_29",
      number = 29,
      module = DsModule.PROGRAMMING_VIZ,
      level = DsLevel.BEGINNER,
      topicName = "DataFrames",
      introduction = "The DataFrame—a 2D labeled grid where columns can hold different types—is the universal table abstraction across Pandas, R, Polars, and PySpark.",
      definition = "A DataFrame is a two-dimensional, size-mutable, tabular data structure with labeled axes (rows and columns) supporting heterogeneous column types (int, float, string, bool, datetime).",
      detailedExplanation = "Think of a DataFrame like a programmable spreadsheet table stored efficiently in columnar blocks inside RAM. Each column is a Series (`df['col']`) sharing a common row index. Understanding DataFrame properties (`.shape`, `.dtypes`, `.columns`, `.info()`, `.describe()`) lets you inspect any unfamiliar dataset within 10 seconds.",
      classifications = listOf(
        DsClassificationItem("Row Index & Column Axis", "Every row has an index label (`0, 1, 2...` or dates); every column has a typed Series.", "df.index, df.columns."),
        DsClassificationItem("Cross-Language Standard", "Exists identically in R (`data.frame`), Python (`pd.DataFrame`), Polars, and Spark.", "Easy cross-team conceptual portability.")
      ),
      syntax = """# Core Inspection Commands
df.shape   # (rows, cols)
df.info()  # Null counts & dtypes
df.describe() # Count, mean, std, min, 25%, 50%, 75%, max""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """table = [
    {"id": 1, "name": "Laptop", "price": 75000, "in_stock": True},
    {"id": 2, "name": "Mouse",  "price": 1200,  "in_stock": True},
    {"id": 3, "name": "Monitor","price": 18500, "in_stock": False},
]
n_rows = len(table)
n_cols = len(table[0])
in_stock_names = [row["name"] for row in table if row["in_stock"]]
print(f"Shape: ({n_rows}, {n_cols}) | Columns: {list(table[0].keys())}")
print("Available products:", in_stock_names)""",
      secondaryLanguage = DsCodeLanguage.R,
      secondaryCode = """products <- data.frame(
  id = 1:3,
  name = c("Laptop", "Mouse", "Monitor"),
  price = c(75000, 1200, 18500),
  in_stock = c(TRUE, TRUE, FALSE)
)
str(products)
print(subset(products, in_stock == TRUE)${'$'}name)""",
      expectedInput = "3 product rows with 4 heterogeneous columns (int, str, int, bool)",
      expectedOutput = """Shape: (3, 4) | Columns: ['id', 'name', 'price', 'in_stock']
Available products: ['Laptop', 'Mouse']""",
      stepByStepExplanation = listOf(
        DsLineExplanation("n_rows, n_cols", "Mirrors `df.shape` returning `(rows, columns)`."),
        DsLineExplanation("in_stock_names = [...]", "Mirrors `df.loc[df['in_stock'], 'name']` filtering boolean masks.")
      ),
      realWorldApplications = listOf(
        "Unifying customer transactions, product catalogs, and marketing clicks inside tabular feature stores."
      ),
      advantages = listOf("Mixed column types + aligned label indexing prevent positional column shift bugs."),
      disadvantages = listOf("Standard Pandas DataFrames run single-threaded in RAM—use Polars/Spark if exceeding memory."),
      importantPoints = listOf(
        "Always check `df.info()` and `df.head()` right after loading any dataset to verify types and nulls."
      ),
      practiceQuestions = listOf(
        "Why is a DataFrame better suited for mixed analytics tables than a raw 2D NumPy matrix?",
        "What does `df.describe()` exclude by default unless `include='all'` is passed?"
      ),
      mcq = DsLessonMcq(
        question = "How does a DataFrame differ fundamentally from a plain 2D NumPy array?",
        options = listOf(
          "DataFrames cannot store numbers",
          "DataFrames support labeled columns with mixed data types (e.g., strings + floats + dates)",
          "DataFrames have only 1 column",
          "NumPy arrays automatically render HTML"
        ),
        correctIndex = 1,
        explanation = "2D NumPy arrays require one uniform dtype across all cells, whereas DataFrames support per-column dtypes with named headers."
      )
    ),

    // Topic 30
    DsLesson(
      id = "ds_t_30",
      number = 30,
      module = DsModule.PROGRAMMING_VIZ,
      level = DsLevel.INTERMEDIATE,
      topicName = "Data Manipulation",
      introduction = "Data manipulation reshapes raw transactional logs into clean feature tables through filtering, deriving metrics, sorting, joining, and window aggregations.",
      definition = "Data manipulation encompasses all programmatic operations—filtering rows, creating calculated columns (`mutate`/`assign`), sorting, merging/joining, and pivoting—needed to prepare analysis-ready datasets.",
      detailedExplanation = "Real analysis rarely reads a single clean file. You must join `users` with `sessions`, derive `conversion_rate = purchases / visits`, sort top performers, compute rolling 7-day averages, and handle missing join keys without dropping valid rows (`how='left'`). Writing readable chained transformations (Method Chaining in Pandas / Pipe `|>` in R dplyr) prevents spaghetti variables like `df1, df2, df_final_v3`.",
      classifications = listOf(
        DsClassificationItem("Row & Column Transforms", "`filter`/`query`, `assign`/`mutate`, `sort_values`, `drop_duplicates`.", "Add profit_margin = (rev - cost) / rev."),
        DsClassificationItem("Relational Joins", "`inner`, `left`, `right`, `outer` merges on matching keys.", "Left join keeps all users even with 0 orders."),
        DsClassificationItem("Aggregation & Pivot", "`groupby` + `agg` + `pivot_table` summaries.", "Matrix of Region x Category revenue.")
      ),
      syntax = """# Method Chaining Pattern
clean_df = (df.dropna(subset=["id"])
              .assign(total=lambda d: d["qty"] * d["price"])
              .sort_values("total", ascending=False))""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """orders = [
    {"id": 1, "qty": 2, "price": 500},
    {"id": 2, "qty": 5, "price": 150},
    {"id": 3, "qty": 1, "price": 1200},
]
enriched = sorted(
    [{**o, "total": o["qty"] * o["price"]} for o in orders],
    key=lambda x: x["total"],
    reverse=True
)
for row in enriched:
    print(row)""",
      secondaryLanguage = DsCodeLanguage.R,
      secondaryCode = """orders <- data.frame(id = 1:3, qty = c(2, 5, 1), price = c(500, 150, 1200))
orders${'$'}total <- orders${'$'}qty * orders${'$'}price
print(orders[order(-orders${'$'}total), ])""",
      expectedInput = "3 order dictionaries with quantity and unit price",
      expectedOutput = """{'id': 3, 'qty': 1, 'price': 1200, 'total': 1200}
{'id': 1, 'qty': 2, 'price': 500, 'total': 1000}
{'id': 2, 'qty': 5, 'price': 150, 'total': 750}""",
      stepByStepExplanation = listOf(
        DsLineExplanation("{**o, 'total': o['qty'] * o['price']}", "Derives computed column `total` non-destructively (like `.assign()`)."),
        DsLineExplanation("sorted(..., reverse=True)", "Ranks highest revenue orders at top cleanly.")
      ),
      realWorldApplications = listOf(
        "Calculating user cohort retention matrices and profit-margin reports every morning."
      ),
      advantages = listOf("Non-destructive method chains keep workflows reproducible and easy to debug."),
      disadvantages = listOf("Many-to-many accidental key duplicates in joins can silently multiply row counts!"),
      importantPoints = listOf(
        "Always check `df.shape` BEFORE and AFTER a merge/join to catch unexpected row explosions from duplicate keys."
      ),
      practiceQuestions = listOf(
        "When merging `customers` (1000 rows) with `orders` (5000 rows), what happens if you use `inner` vs `left` join when some customers never ordered?",
        "Add a `discount_10pct` computed field to each order in the Python snippet."
      ),
      mcq = DsLessonMcq(
        question = "Why should you always check row count before and after performing a Pandas `merge()`?",
        options = listOf(
          "Merges always reverse column order",
          "Duplicate join keys can silently create a Cartesian row explosion",
          "Merges convert integers to booleans",
          "Sorting fails after merging"
        ),
        correctIndex = 1,
        explanation = "If the join column is unexpectedly non-unique on both sides, a many-to-many join multiplies matching rows and inflates sums."
      )
    ),

    // Topic 31
    DsLesson(
      id = "ds_t_31",
      number = 31,
      module = DsModule.PROGRAMMING_VIZ,
      level = DsLevel.BEGINNER,
      topicName = "Data Visualization",
      introduction = "Great data visualization communicates complex insights accurately in 3 seconds—poor charts distort scales and confuse executives.",
      definition = "Data visualization is the visual encoding of quantitative and categorical information using spatial position, length, color, and size to accelerate human pattern recognition.",
      detailedExplanation = "Human eyes judge aligned bar lengths and 2D positions far more accurately than pie slice angles or 3D tilted volumes. Every ethical chart obeys three design laws: (1) Maximize data-ink ratio—remove 3D shadows and decorative clutter; (2) Bar charts MUST start their Y-axis at ZERO (truncating a bar chart from 95 to 100 exaggerates a 2% bump into looking like 400%!); (3) Use colorblind-safe palettes and direct clear titles conveying the takeaway.",
      classifications = listOf(
        DsClassificationItem("Pre-Attentive Encodings", "Position (most accurate), Length, Slope, Color Hue, Area.", "Encode your primary metric with Position/Length."),
        DsClassificationItem("Ethical Scale Rules", "Zero baselines on Bar Charts; honest aspect ratios on Line Charts.", "Never truncate Bar Y-axis to exaggerate tiny dips."),
        DsClassificationItem("Accessibility", "Viridis/Cividis/Okabe-Ito palettes readable by color-vision-deficient viewers.", "Never rely on red vs green alone without labels.")
      ),
      syntax = """# Visual Integrity Checklist
Title = Key Takeaway | Labels = Units Included | Bar Y-Axis Starts at 0""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """# Comparing true ratio vs misleading truncated baseline perception
a_val, b_val = 98.0, 99.0
true_pct_diff = ((b_val - a_val) / a_val) * 100
fake_bar_height_a = a_val - 97.5  # Misleading zoom starting at 97.5
fake_bar_height_b = b_val - 97.5
print(f"True lift: +{true_pct_diff:.2f}%")
print(f"Truncated bar illusion: B looks {fake_bar_height_b / fake_bar_height_a:.1f}x taller than A!")""",
      expectedInput = "Values 98.0 and 99.0 on zero baseline vs truncated 97.5 baseline",
      expectedOutput = """True lift: +1.02%
Truncated bar illusion: B looks 3.0x taller than A!""",
      stepByStepExplanation = listOf(
        DsLineExplanation("true_pct_diff", "Measures actual improvement (+1.02%)."),
        DsLineExplanation("fake_bar_height_b / fake_bar_height_a", "Shows how truncating a bar baseline makes a 1% gain falsely look 3x larger.")
      ),
      realWorldApplications = listOf(
        "Executive KPI dashboards, interactive journalism graphics, and model error diagnostics."
      ),
      advantages = listOf("Reveals clusters, trends, and anomalies invisible in raw tables."),
      disadvantages = listOf("Overloaded dual-Y-axis or 3D pie charts actively deceive audiences."),
      importantPoints = listOf(
        "Start Bar Charts at 0. Line Charts MAY zoom when small absolute changes matter—if annotated clearly."
      ),
      practiceQuestions = listOf(
        "Why do data visualization experts generally discourage 3D pie charts?",
        "Name three things every chart should display before you share it with stakeholders."
      ),
      mcq = DsLessonMcq(
        question = "Which visualization mistake artificially exaggerates small differences in bar lengths?",
        options = listOf(
          "Sorting bars descending",
          "Truncating the bar chart vertical Y-axis so it does not start at zero",
          "Adding data labels above bars",
          "Using horizontal bars for long category names"
        ),
        correctIndex = 1,
        explanation = "Bar charts encode magnitude via bar length from zero; starting the axis above zero distorts relative bar ratios."
      )
    ),

    // Topic 32
    DsLesson(
      id = "ds_t_32",
      number = 32,
      module = DsModule.PROGRAMMING_VIZ,
      level = DsLevel.BEGINNER,
      topicName = "Charts and Graphs",
      introduction = "Choosing the right chart family immediately answers the viewer's question—never force time trends into a pie chart or relationships into bars.",
      definition = "Charts and graphs map analytical goals—Comparison, Distribution, Relationship, Composition, or Trend Over Time—to specialized visual geometries.",
      detailedExplanation = "Use this decision matrix on every project: (1) Comparing categories -> Bar / Horizontal Bar Chart; (2) Tracking change over continuous time -> Line Chart; (3) Inspecting numeric distribution shape -> Histogram / KDE; (4) Comparing spread & outliers across groups -> Boxplot / Violin Plot; (5) Checking relationship between two continuous variables -> Scatter Plot; (6) Viewing 2D matrix correlations or cohorts -> Heatmap.",
      classifications = listOf(
        DsClassificationItem("Bar vs Histogram", "Bar compares discrete categories (gaps between bars); Histogram bins continuous numbers (no gaps).", "Bar: Revenue by Country | Histogram: Customer Age distribution."),
        DsClassificationItem("Line vs Scatter", "Line connects ordered sequence points over time; Scatter plots unpaired `(x, y)` correlations.", "Line: Daily stock price | Scatter: Height vs Weight."),
        DsClassificationItem("Boxplot & Heatmap", "Boxplot shows Q1/Median/Q3 + outliers; Heatmap color-encodes a 2D table.", "Boxplot: Salary by Role | Heatmap: Correlation matrix.")
      ),
      syntax = """Goal -> Chart Selection
Trend=Line | Category=Bar | Distribution=Histogram/Box | Correlation=Scatter/Heatmap""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """chart_guide = {
    "Trend over months": "Line Chart",
    "Revenue across 6 cities": "Horizontal Bar Chart",
    "Distribution of exam marks": "Histogram / Boxplot",
    "Study hours vs marks": "Scatter Plot",
    "Pairwise feature correlations": "Annotated Heatmap",
}
for goal, chart in chart_guide.items():
    print(f"{goal:<32} -> {chart}")""",
      expectedInput = "5 analytical goals mapped to optimal chart types",
      expectedOutput = """Trend over months                -> Line Chart
Revenue across 6 cities          -> Horizontal Bar Chart
Distribution of exam marks       -> Histogram / Boxplot
Study hours vs marks             -> Scatter Plot
Pairwise feature correlations    -> Annotated Heatmap""",
      stepByStepExplanation = listOf(
        DsLineExplanation("chart_guide = {...}", "Provides an exact cheat sheet pairing question intent with visual geometry.")
      ),
      realWorldApplications = listOf(
        "Building executive BI views in Tableau, Power BI, Matplotlib, Seaborn, and R ggplot2."
      ),
      advantages = listOf("Matching chart geometry to question eliminates viewer confusion."),
      disadvantages = listOf("Pie charts become unreadable past ~4 slices—switch to sorted horizontal bars."),
      importantPoints = listOf(
        "Never use a Line Chart for unordered nominal categories (e.g., Apple -> Banana -> Cherry); lines falsely imply continuity."
      ),
      practiceQuestions = listOf(
        "Which chart best displays 15 countries' GDP side-by-side without tilted overlapping text labels?",
        "How does a Histogram visually and conceptually differ from a Bar Chart?"
      ),
      mcq = DsLessonMcq(
        question = "You want to examine whether Marketing Spend has a positive relationship with Weekly Sales across 120 stores. Which chart is best?",
        options = listOf("Pie Chart", "Scatter Plot", "Word Cloud", "Stacked Area of 1 store"),
        correctIndex = 1,
        explanation = "A Scatter Plot plots paired continuous variables (X = Spend, Y = Sales) to reveal linear, curved, or outlier patterns."
      )
    )
  )
}
