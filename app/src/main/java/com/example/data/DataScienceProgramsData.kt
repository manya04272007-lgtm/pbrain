package com.example.data

import com.example.model.DsCodeLanguage
import com.example.model.DsLevel
import com.example.model.DsLineExplanation
import com.example.model.DsPracticalProgram
import com.example.model.DsProgramCategory

object DataScienceProgramsData {

  val programs: List<DsPracticalProgram> = listOf(
    DsPracticalProgram(
      id = "ds_prog_01",
      number = 1,
      title = "Revenue Metrics & Missing Filter (Python Core)",
      language = DsCodeLanguage.PYTHON,
      category = DsProgramCategory.PYTHON_CORE,
      level = DsLevel.BEGINNER,
      aim = "Clean missing order amounts and compute total, average, and peak city revenue in pure Python.",
      code = """orders = [
    {"city": "Delhi", "amt": 450},
    {"city": "Pune", "amt": None},
    {"city": "Pune", "amt": 950},
    {"city": "Delhi", "amt": 600}
]
clean = [o for o in orders if o["amt"] is not None]
by_city = {}
for o in clean:
    by_city[o["city"]] = by_city.get(o["city"], 0) + o["amt"]
print("Valid records:", len(clean))
print("City revenue:", by_city)
print("Top city:", max(by_city, key=by_city.get))""",
      sampleInput = "4 raw dictionary order records including one None value",
      expectedOutput = """Valid records: 3
City revenue: {'Delhi': 1050, 'Pune': 950}
Top city: Delhi""",
      stepByStepExplanation = listOf(
        DsLineExplanation("o[\"amt\"] is not None", "Safely filters out null rows before summation."),
        DsLineExplanation("by_city.get(..., 0) + o[\"amt\"]", "Groups and accumulates revenue per city like SQL GROUP BY.")
      ),
      realWorldUse = "Fast ETL validation scripts before loading daily orders into an analytics database.",
      commonMistakes = listOf("Forgetting `is not None` causes a TypeError when adding `int + None`."),
      practiceTask = "Add a discount filter ignoring orders below 500 before aggregating."
    ),
    DsPracticalProgram(
      id = "ds_prog_02",
      number = 2,
      title = "Z-Score Standardization & Outlier Check",
      language = DsCodeLanguage.PYTHON,
      category = DsProgramCategory.NUMPY_PANDAS,
      level = DsLevel.BEGINNER,
      aim = "Compute sample mean, standard deviation, and Z-scores to spot outliers (|Z| > 2).",
      code = """values = [20, 22, 21, 19, 23, 85]
mean = sum(values) / len(values)
std = (sum((x - mean) ** 2 for x in values) / len(values)) ** 0.5
for v in values:
    z = (v - mean) / std
    flag = " <- OUTLIER" if abs(z) > 2.0 else ""
    print(f"val={v:>2} | z={z:>6.2f}{flag}")""",
      sampleInput = "Sensor readings [20, 22, 21, 19, 23, 85]",
      expectedOutput = """val=20 | z= -0.50
val=22 | z= -0.41
val=21 | z= -0.46
val=19 | z= -0.54
val=23 | z= -0.37
val=85 | z=  2.28 <- OUTLIER""",
      stepByStepExplanation = listOf(
        DsLineExplanation("std = ...", "Calculates standard spread across all readings."),
        DsLineExplanation("(v - mean) / std", "Centers values around 0 in standard-deviation units.")
      ),
      realWorldUse = "Standard preprocessing prior to K-Means, PCA, and Logistic Regression.",
      commonMistakes = listOf("Computing Z-scores across combined train+test leaks test distribution statistics."),
      practiceTask = "Clip outlier `85` to the median and observe how the Z-scores stabilize."
    ),
    DsPracticalProgram(
      id = "ds_prog_03",
      number = 3,
      title = "IQR Fence & Median Imputation Pipeline",
      language = DsCodeLanguage.PYTHON,
      category = DsProgramCategory.NUMPY_PANDAS,
      level = DsLevel.INTERMEDIATE,
      aim = "Handle missing values with Median Imputation and detect extremes using Tukey's IQR rule.",
      code = """raw = [42, None, 48, 50, 45, 52, 190]
valid = sorted(x for x in raw if x is not None)
median = (valid[len(valid)//2 - 1] + valid[len(valid)//2]) / 2 if len(valid) % 2 == 0 else valid[len(valid)//2]
imputed = sorted(median if x is None else x for x in raw)
q1 = imputed[len(imputed) // 4]
q3 = imputed[(3 * len(imputed)) // 4]
iqr = q3 - q1
upper = q3 + 1.5 * iqr
print("Median imputed:", median)
print("Upper IQR Fence:", upper)
print("Flagged extremes:", [x for x in imputed if x > upper])""",
      sampleInput = "Skewed latency list with None and extreme spike 190",
      expectedOutput = """Median imputed: 49.0
Upper IQR Fence: 59.5
Flagged extremes: [190]""",
      stepByStepExplanation = listOf(
        DsLineExplanation("median = ...", "Avoids letting `190` inflate the fill value unlike mean imputation."),
        DsLineExplanation("upper = q3 + 1.5 * iqr", "Computes Tukey's non-parametric upper anomaly threshold cleanly.")
      ),
      realWorldUse = "Cleaning skewed delivery latency, income, and response-time tables.",
      commonMistakes = listOf("Using mean imputation when extreme spikes distort the average."),
      practiceTask = "Compute the lower IQR fence `q1 - 1.5 * iqr` too and filter all clean values."
    ),
    DsPracticalProgram(
      id = "ds_prog_04",
      number = 4,
      title = "Pearson Correlation & Covariance Calculator",
      language = DsCodeLanguage.PYTHON,
      category = DsProgramCategory.VIZ_STATS,
      level = DsLevel.INTERMEDIATE,
      aim = "Compute Covariance and Pearson Correlation `r` from scratch between Study Hours and Exam Score.",
      code = """hours = [2, 4, 6, 8, 10]
score = [55, 65, 76, 84, 95]
mx, my = sum(hours)/len(hours), sum(score)/len(score)
cov_num = sum((x - mx)*(y - my) for x, y in zip(hours, score))
cov = cov_num / (len(hours) - 1)
denom = (sum((x - mx)**2 for x in hours) * sum((y - my)**2 for y in score)) ** 0.5
r = cov_num / denom
print(f"Sample Covariance: {cov:.2f}")
print(f"Pearson r: {r:.4f}")""",
      sampleInput = "Paired lists of hours [2..10] and scores [55..95]",
      expectedOutput = """Sample Covariance: 50.00
Pearson r: 0.9988""",
      stepByStepExplanation = listOf(
        DsLineExplanation("cov = cov_num / (n - 1)", "Captures joint upward movement in raw unit product."),
        DsLineExplanation("r = cov_num / denom", "Normalizes covariance into bounded `[-1, +1]` scale.")
      ),
      realWorldUse = "Feature selection, multicollinearity audits, and EDA correlation heatmaps.",
      commonMistakes = listOf("Inferring causation from high `r` when a confounding variable drives both."),
      practiceTask = "Reverse `score` order and verify Pearson `r` turns negative."
    ),
    DsPracticalProgram(
      id = "ds_prog_05",
      number = 5,
      title = "ASCII Bar Chart & Frequency EDA Summary",
      language = DsCodeLanguage.PYTHON,
      category = DsProgramCategory.VIZ_STATS,
      level = DsLevel.BEGINNER,
      aim = "Summarize categorical counts and visualize proportions clearly in terminal output.",
      code = """channels = ["Organic", "Ads", "Organic", "Referral", "Organic", "Ads", "Social"]
counts = {}
for c in channels:
    counts[c] = counts.get(c, 0) + 1
total = len(channels)
for ch, cnt in sorted(counts.items(), key=lambda x: -x[1]):
    bar = "#" * (cnt * 4)
    pct = cnt * 100 / total
    print(f"{ch:<10} | {bar:<12} | {cnt} ({pct:.1f}%)")""",
      sampleInput = "7 user acquisition channel logs",
      expectedOutput = """Organic    | ############ | 3 (42.9%)
Ads        | ########     | 2 (28.6%)
Referral   | ####         | 1 (14.3%)
Social     | ####         | 1 (14.3%)""",
      stepByStepExplanation = listOf(
        DsLineExplanation("sorted(..., key=lambda x: -x[1])", "Sorts bars tallest-first just like best-practice bar charts."),
        DsLineExplanation("\"#\" * (cnt * 4)", "Renders proportional horizontal visual bars cleanly.")
      ),
      realWorldUse = "Quick CLI EDA frequency checks inside remote Linux servers.",
      commonMistakes = listOf("Sorting categories alphabetically instead of descending frequency."),
      practiceTask = "Group channels with count == 1 into an `'Other'` bucket."
    ),
    DsPracticalProgram(
      id = "ds_prog_06",
      number = 6,
      title = "Matrix Multiplication & Cosine Similarity",
      language = DsCodeLanguage.PYTHON,
      category = DsProgramCategory.VIZ_STATS,
      level = DsLevel.INTERMEDIATE,
      aim = "Compute Dot Product and Cosine Similarity—the core math behind vector embeddings & recommendations.",
      code = """def cosine_sim(a, b):
    dot = sum(x * y for x, y in zip(a, b))
    na = sum(x * x for x in a) ** 0.5
    nb = sum(y * y for y in b) ** 0.5
    return dot / (na * nb)

doc_ml = [3, 2, 0]
doc_ai = [4, 3, 0]
doc_cook = [0, 0, 5]
print(f"ML vs AI Similarity:   {cosine_sim(doc_ml, doc_ai):.4f}")
print(f"ML vs Cook Similarity: {cosine_sim(doc_ml, doc_cook):.4f}")""",
      sampleInput = "3 word-frequency vectors for ML, AI, and Cooking",
      expectedOutput = """ML vs AI Similarity:   0.9965
ML vs Cook Similarity: 0.0000""",
      stepByStepExplanation = listOf(
        DsLineExplanation("dot / (na * nb)", "Measures the angle cosine between vectors regardless of document length.")
      ),
      realWorldUse = "Semantic search, RAG document retrieval, and movie recommendation engines.",
      commonMistakes = listOf("Dividing by zero if an embedding vector has all zeros."),
      practiceTask = "Test a hybrid vector `[2, 1, 2]` and check its similarity to `doc_ml`."
    ),
    DsPracticalProgram(
      id = "ds_prog_07",
      number = 7,
      title = "R Vectorized Data Frame Summary & Grouping",
      language = DsCodeLanguage.R,
      category = DsProgramCategory.R_ANALYTICS,
      level = DsLevel.BEGINNER,
      aim = "Create an R Data Frame, compute revenue per unit vectorized, and summarize by category.",
      code = """sales <- data.frame(
  category = c("Book", "Tech", "Book", "Tech"),
  units = c(10, 4, 5, 6),
  price = c(200, 1500, 220, 1400)
)
sales${'$'}revenue <- sales${'$'}units * sales${'$'}price
totals <- tapply(sales${'$'}revenue, sales${'$'}category, sum)
print(sales)
print(totals)""",
      sampleInput = "4 product rows across Book and Tech categories",
      expectedOutput = """  category units price revenue
1     Book    10   200    2000
2     Tech     4  1500    6000
3     Book     5   220    1100
4     Tech     6  1400    8400
 Book  Tech 
 3100 14400 """,
      stepByStepExplanation = listOf(
        DsLineExplanation("sales${'$'}revenue <- sales${'$'}units * sales${'$'}price", "Multiplies entire vector columns in one fast C-backed operation."),
        DsLineExplanation("tapply(..., sum)", "Groups revenue totals cleanly by category factor.")
      ),
      realWorldUse = "R exploratory reporting and biostatistics subgroup tables.",
      commonMistakes = listOf("Using slow `for` row loops when vectorized `df${'$'}a * df${'$'}b` executes cleanly."),
      practiceTask = "Add `mean` per category using `tapply(sales${'$'}revenue, sales${'$'}category, mean)`."
    ),
    DsPracticalProgram(
      id = "ds_prog_08",
      number = 8,
      title = "R Linear Regression & Hypothesis Prediction",
      language = DsCodeLanguage.R,
      category = DsProgramCategory.R_ANALYTICS,
      level = DsLevel.INTERMEDIATE,
      aim = "Fit an OLS regression model `lm()` in R and predict scores for new study hours.",
      code = """hours <- c(1, 2, 3, 4, 5, 6)
score <- c(52, 59, 65, 72, 78, 86)
fit <- lm(score ~ hours)
cat("Intercept & Slope:\n")
print(round(coef(fit), 2))
pred <- predict(fit, data.frame(hours = c(7, 8)))
cat("Predicted for 7 and 8 hrs:", round(pred, 2), "\n")""",
      sampleInput = "6 pairs of study hours & exam scores",
      expectedOutput = """Intercept & Slope:
(Intercept)       hours 
      45.20        6.74 
Predicted for 7 and 8 hrs: 92.4 99.14 """,
      stepByStepExplanation = listOf(
        DsLineExplanation("lm(score ~ hours)", "Fits linear formula `score = b0 + b1 * hours` via least squares."),
        DsLineExplanation("predict(fit, ...)", "Applies trained coefficients to unseen test Data Frame.")
      ),
      realWorldUse = "Academic research modeling, A/B elasticity tests, and econometric forecasting.",
      commonMistakes = listOf("Mismatched column name inside `data.frame(...)` during `predict()`."),
      practiceTask = "Print `summary(fit)${'$'}r.squared` to inspect variance explained."
    ),
    DsPracticalProgram(
      id = "ds_prog_09",
      number = 9,
      title = "Regional Revenue Grouping & Filtering in Python",
      language = DsCodeLanguage.PYTHON,
      category = DsProgramCategory.NUMPY_PANDAS,
      level = DsLevel.BEGINNER,
      aim = "Aggregate regional order revenue, count orders, and filter high-value regions cleanly.",
      code = """from collections import defaultdict

orders = [("North", 400), ("South", 900), ("North", 750), ("East", 250)]
groups = defaultdict(list)
for region, amt in orders:
    groups[region].append(amt)

filtered = [
    (reg, len(vals), sum(vals), round(sum(vals) / len(vals), 1))
    for reg, vals in groups.items()
    if sum(vals) >= 800
]
for reg, cnt, rev, avg_r in sorted(filtered, key=lambda r: r[2], reverse=True):
    print(f"{reg} | {cnt} | {rev} | {avg_r}")""",
      sampleInput = "4 sales orders across North, South, and East",
      expectedOutput = """North | 2 | 1150 | 575.0
South | 1 | 900 | 900.0""",
      stepByStepExplanation = listOf(
        DsLineExplanation("defaultdict(list)", "Buckets order amounts cleanly by region key."),
        DsLineExplanation("if sum(vals) >= 800", "Filters out low-revenue buckets after aggregation (excludes East=250).")
      ),
      realWorldUse = "Daily analytics dashboards and KPI reporting directly inside ETL pipelines.",
      commonMistakes = listOf("Filtering individual orders before computing regional totals instead of filtering aggregated group sums."),
      practiceTask = "Change the threshold to 200 to inspect all three regions."
    ),
    DsPracticalProgram(
      id = "ds_prog_10",
      number = 10,
      title = "Department Salary Ranking & Grouping in R",
      language = DsCodeLanguage.R,
      category = DsProgramCategory.R_ANALYTICS,
      level = DsLevel.ADVANCED,
      aim = "Rank employees cleanly inside each department while preserving individual rows in R.",
      code = """emp <- data.frame(
  name = c("Asha", "Vikram", "Nina", "Raj"),
  dept = c("ML", "ML", "Data", "Data"),
  salary = c(120, 135, 110, 125)
)
emp${'$'}dept_rank <- ave(-emp${'$'}salary, emp${'$'}dept, FUN = function(x) rank(x, ties.method = "min"))
emp_sorted <- emp[order(emp${'$'}dept, emp${'$'}dept_rank), ]
print(emp_sorted)""",
      sampleInput = "4 employees across ML and Data departments",
      expectedOutput = """    name dept salary dept_rank
4    Raj Data    125         1
3   Nina Data    110         2
2 Vikram   ML    135         1
1   Asha   ML    120         2""",
      stepByStepExplanation = listOf(
        DsLineExplanation("ave(-emp${'$'}salary, emp${'$'}dept, ...)", "Applies partitioned ranking within each department while keeping all rows."),
        DsLineExplanation("order(emp${'$'}dept, emp${'$'}dept_rank)", "Sorts cleanly by department and intra-department rank.")
      ),
      realWorldUse = "Cohort analysis, top-N-per-category reports, and salary band audits.",
      commonMistakes = listOf("Forgetting negative sign `-emp${'$'}salary` when ranking highest salary as rank 1."),
      practiceTask = "Filter `emp_sorted[emp_sorted${'$'}dept_rank == 1, ]` to print only department leads."
    ),
    DsPracticalProgram(
      id = "ds_prog_11",
      number = 11,
      title = "Classification Confusion Matrix & F1 Evaluator",
      language = DsCodeLanguage.PYTHON,
      category = DsProgramCategory.ML_DEEP_AI,
      level = DsLevel.INTERMEDIATE,
      aim = "Compute TP, FP, FN, TN, Accuracy, Precision, Recall, and F1 from binary predictions.",
      code = """y_true = [1, 0, 1, 1, 0, 0, 1, 0]
y_pred = [1, 0, 1, 0, 1, 0, 1, 0]
tp = sum(1 for t, p in zip(y_true, y_pred) if t == 1 and p == 1)
fp = sum(1 for t, p in zip(y_true, y_pred) if t == 0 and p == 1)
fn = sum(1 for t, p in zip(y_true, y_pred) if t == 1 and p == 0)
tn = sum(1 for t, p in zip(y_true, y_pred) if t == 0 and p == 0)
prec = tp / (tp + fp)
rec = tp / (tp + fn)
f1 = 2 * prec * rec / (prec + rec)
print(f"TP={tp}, FP={fp}, FN={fn}, TN={tn}")
print(f"Precision={prec:.3f} | Recall={rec:.3f} | F1={f1:.3f}")""",
      sampleInput = "8 ground truth labels & classifier predictions",
      expectedOutput = """TP=3, FP=1, FN=1, TN=3
Precision=0.750 | Recall=0.750 | F1=0.750""",
      stepByStepExplanation = listOf(
        DsLineExplanation("tp, fp, fn, tn", "Tallies every confusion matrix quadrant cleanly."),
        DsLineExplanation("2 * prec * rec / (prec + rec)", "Harmonic mean punishes models that sacrifice either Precision or Recall.")
      ),
      realWorldUse = "Validating medical, fraud, and churn binary classifiers before launch.",
      commonMistakes = listOf("Relying solely on accuracy when positive examples are rare."),
      practiceTask = "Guard divisions against `tp + fp == 0` when testing all-zero baselines."
    ),
    DsPracticalProgram(
      id = "ds_prog_12",
      number = 12,
      title = "Single-Feature Gradient Descent Trainer",
      language = DsCodeLanguage.PYTHON,
      category = DsProgramCategory.ML_DEEP_AI,
      level = DsLevel.ADVANCED,
      aim = "Train slope `w` and intercept `b` iteratively using Mean Squared Error gradients.",
      code = """X = [1.0, 2.0, 3.0, 4.0]
y = [5.0, 7.0, 9.0, 11.0]  # true: 2*x + 3
w, b, lr = 0.0, 0.0, 0.05
n = len(X)
for step in range(1, 201):
    preds = [w * xi + b for xi in X]
    dw = sum(2 * (p - yi) * xi for p, xi, yi in zip(preds, X, y)) / n
    db = sum(2 * (p - yi) for p, yi in zip(preds, y)) / n
    w -= lr * dw
    b -= lr * db
    if step in (1, 50, 200):
        mse = sum((p - yi) ** 2 for p, yi in zip(preds, y)) / n
        print(f"Step {step:>3}: w={w:.3f}, b={b:.3f}, mse={mse:.4f}")""",
      sampleInput = "Synthetic linear series `y = 2x + 3`",
      expectedOutput = """Step   1: w=2.250, b=0.800, mse=69.0000
Step  50: w=2.288, b=2.152, mse=0.1195
Step 200: w=2.032, b=2.907, mse=0.0014""",
      stepByStepExplanation = listOf(
        DsLineExplanation("dw, db", "Partial derivatives of MSE with respect to weight `w` and bias `b`."),
        DsLineExplanation("w -= lr * dw; b -= lr * db", "Simultaneous gradient updates converge smoothly toward `(w=2, b=3)`.")
      ),
      realWorldUse = "Core optimization loop inside PyTorch, TensorFlow, and large-scale linear models.",
      commonMistakes = listOf("Setting learning rate `lr` too large (`0.5`), causing weights to explode to `inf`."),
      practiceTask = "Run 500 steps and inspect how close `w` and `b` get to `(2.000, 3.000)`."
    )
  )
}
