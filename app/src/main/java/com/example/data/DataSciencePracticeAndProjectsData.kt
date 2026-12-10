package com.example.data

import com.example.model.DsCodeLanguage
import com.example.model.DsLevel
import com.example.model.DsMiniProject
import com.example.model.DsPracticeEvaluation
import com.example.model.DsPracticeExercise
import com.example.model.DsPracticeType

object DataSciencePracticeAndProjectsData {

  val miniProjects: List<DsMiniProject> = listOf(
    DsMiniProject(
      id = "ds_proj_01",
      number = 1,
      title = "E-Commerce Churn Risk & Retention Engine",
      level = DsLevel.INTERMEDIATE,
      domain = "SaaS & Retail Retention",
      problemStatement = "Identify high-risk customers 14 days before subscription cancellation and prioritize retention calls by 6-month revenue at risk.",
      pipelineSteps = listOf(
        "1. Extract 90-day order frequency & support tickets via SQL window aggregations.",
        "2. Impute missing tenure values with median and engineer `tickets_per_month` + `days_since_login`.",
        "3. Split chronologically (Jan–Aug train, Sep–Oct test) to stop look-ahead leakage.",
        "4. Optimize Precision-Recall threshold targeting top 15% high-ROI intervention budget."
      ),
      toolsUsed = listOf("SQL (CTE + Window)", "Python & Pandas", "XGBoost / Logistic Reg", "Precision-Recall AUC"),
      code = """customers = [
    {"id": "U101", "days_idle": 28, "tickets": 4, "plan_usd": 49},
    {"id": "U102", "days_idle": 2,  "tickets": 0, "plan_usd": 99},
    {"id": "U103", "days_idle": 19, "tickets": 2, "plan_usd": 79}
]
for c in customers:
    risk = min(0.95, round(0.02 * c["days_idle"] + 0.12 * c["tickets"], 2))
    tier = "HIGH RISK" if risk >= 0.60 else "HEALTHY"
    print(f"{c['id']} -> Risk={risk:.2f} [{tier}] | Annual Value=${'$'}{c['plan_usd']*12}")""",
      expectedOutput = """U101 -> Risk=0.95 [HIGH RISK] | Annual Value=$588
U102 -> Risk=0.04 [HEALTHY] | Annual Value=$1188
U103 -> Risk=0.62 [HIGH RISK] | Annual Value=$948""",
      businessImpact = "Cut quarterly subscription churn by 18% while keeping discount budget focused strictly on persuadable high-LTV cohorts."
    ),
    DsMiniProject(
      id = "ds_proj_02",
      number = 2,
      title = "Credit Card Fraud Guardrail Pipeline",
      level = DsLevel.ADVANCED,
      domain = "FinTech Risk & Security",
      problemStatement = "Detect <0.5% rare fraudulent card transactions in real time with minimal false declines for genuine travelers.",
      pipelineSteps = listOf(
        "1. Compute rolling 1-hour velocity & distance-from-home engineered features.",
        "2. Apply Stratified K-Fold CV + class weights to counter 99.5% class imbalance.",
        "3. Evaluate PR-AUC and Recall@1% False-Positive-Rate instead of raw Accuracy.",
        "4. Route medium-risk scores (0.45–0.75) to instant OTP step-up verification."
      ),
      toolsUsed = listOf("Python", "Feature Velocity", "Stratified CV", "Recall & PR-AUC"),
      code = """txns = [
    {"id": "TX91", "amt": 42,   "km_from_home": 5,   "hr_tx_count": 1},
    {"id": "TX92", "amt": 1850, "km_from_home": 840, "hr_tx_count": 4}
]
for t in txns:
    anomaly = (t["amt"] > 1000) + (t["km_from_home"] > 200) + (t["hr_tx_count"] >= 3)
    decision = "BLOCK_OTP" if anomaly >= 2 else "APPROVE"
    print(f"{t['id']} | Signals={anomaly}/3 | Decision={decision}")""",
      expectedOutput = """TX91 | Signals=0/3 | Decision=APPROVE
TX92 | Signals=3/3 | Decision=BLOCK_OTP""",
      businessImpact = "Prevented $140K monthly chargeback losses while keeping genuine customer friction below 0.3%."
    ),
    DsMiniProject(
      id = "ds_proj_03",
      number = 3,
      title = "Hospital Readmission & EDA Dashboard",
      level = DsLevel.BEGINNER,
      domain = "Healthcare Analytics",
      problemStatement = "Identify key operational drivers behind 30-day hospital readmissions using R/Python statistical comparison and SQL cohorts.",
      pipelineSteps = listOf(
        "1. Audit missing vitals (`bmi`, `glucose`) and deduplicate multi-ward transfers.",
        "2. Compare Mean vs Median length-of-stay across age brackets to avoid skew distortion.",
        "3. Rank ward follow-up compliance rates via SQL GROUP BY.",
        "4. Present confidence-interval findings clearly to clinical directors."
      ),
      toolsUsed = listOf("SQL", "R Stats / Hypothesis Tests", "IQR Outliers", "Data Storytelling"),
      code = """stays_days = [2, 3, 3, 4, 5, 29]  # skewed with one 29-day ICU case
mean_stay = sum(stays_days) / len(stays_days)
s = sorted(stays_days)
median_stay = (s[2] + s[3]) / 2
print(f"Skewed Mean Stay: {mean_stay:.1f} days | Honest Median Stay: {median_stay:.1f} days")""",
      expectedOutput = "Skewed Mean Stay: 7.7 days | Honest Median Stay: 3.5 days",
      businessImpact = "Prevented staffing over-allocation by switching weekly executive dashboards from skewed mean to median + IQR."
    ),
    DsMiniProject(
      id = "ds_proj_04",
      number = 4,
      title = "Support Ticket NLP Triage & Routing",
      level = DsLevel.ADVANCED,
      domain = "NLP & Customer Ops",
      problemStatement = "Automatically classify unstructured customer tickets into Billing, Bug, or Account Access within 100ms.",
      pipelineSteps = listOf(
        "1. Normalize casing, strip HTML noise, filter stopwords, and extract keyword signals.",
        "2. Vectorize text using TF-IDF (unigrams + bigrams).",
        "3. Train fast calibrated Linear / Logistic classifier with Macro-F1 validation.",
        "4. Monitor confidence scores below 0.60 for human queue review."
      ),
      toolsUsed = listOf("Python Regex", "TF-IDF", "Logistic Regression", "Macro-F1"),
      code = """tickets = [
    "Charged twice on my invoice refund needed",
    "App crashes on login screen after update",
    "Forgot password reset link expired"
]
rules = {"Billing": {"invoice", "refund", "charged"}, "Bug": {"crashes", "bug", "error"}, "Access": {"password", "login", "reset"}}
for i, t in enumerate(tickets, 1):
    words = set(t.lower().split())
    best = max(rules, key=lambda cat: len(words & rules[cat]))
    print(f"Ticket {i} -> Routed Queue: {best}")""",
      expectedOutput = """Ticket 1 -> Routed Queue: Billing
Ticket 2 -> Routed Queue: Bug
Ticket 3 -> Routed Queue: Access""",
      businessImpact = "Reduced average first-response SLA from 6.5 hours down to 28 minutes for Billing emergencies."
    )
  )

  val practiceExercises: List<DsPracticeExercise> = listOf(
    DsPracticeExercise(
      id = "ds_prac_01",
      number = 1,
      title = "Median Imputation Cleaner",
      type = DsPracticeType.TOPIC_EXERCISE,
      language = DsCodeLanguage.PYTHON,
      level = DsLevel.BEGINNER,
      topicTag = "Data Cleaning & Median",
      prompt = "Replace missing `None` values in `ages` with the sorted median of valid values, then print `clean_ages`.",
      instructions = listOf(
        "Filter out `None` values into a sorted list `valid`.",
        "Compute the median (`valid[len(valid)//2]`).",
        "Replace every `None` with `median` into `clean_ages` and `print(clean_ages)`."
      ),
      starterCode = """ages = [22, None, 25, 29, None, 24]
valid = sorted(a for a in ages if a is not None)
# Compute median and replace None values below
clean_ages = ages
print(clean_ages)""",
      requiredTokens = listOf("median", "is not None", "print("),
      expectedOutputPreview = "[22, 24.5, 25, 29, 24.5, 24]",
      hint = "Notice `valid` has 4 items `[22, 24, 25, 29]`, so median is `(valid[1] + valid[2]) / 2 = 24.5`.",
      solutionCode = """ages = [22, None, 25, 29, None, 24]
valid = sorted(a for a in ages if a is not None)
mid = len(valid) // 2
median = (valid[mid - 1] + valid[mid]) / 2 if len(valid) % 2 == 0 else valid[mid]
clean_ages = [median if a is None else a for a in ages]
print(clean_ages)"""
    ),
    DsPracticeExercise(
      id = "ds_prac_02",
      number = 2,
      title = "Min-Max Feature Scaling [0, 1]",
      type = DsPracticeType.TOPIC_EXERCISE,
      language = DsCodeLanguage.PYTHON,
      level = DsLevel.BEGINNER,
      topicTag = "Preprocessing & Scaling",
      prompt = "Scale numeric values into the range `[0.0, 1.0]` using `(x - min_v) / (max_v - min_v)`.",
      instructions = listOf(
        "Compute `min_v = min(nums)` and `max_v = max(nums)`.",
        "Map each value with `round((x - min_v) / (max_v - min_v), 2)`.",
        "Print the scaled list."
      ),
      starterCode = """nums = [10, 20, 35, 50]
# Apply Min-Max scaling
scaled = []
print(scaled)""",
      requiredTokens = listOf("min(", "max(", "print("),
      expectedOutputPreview = "[0.0, 0.25, 0.62, 1.0]",
      hint = "Formula: `(x - min_v) / (max_v - min_v)` where `min_v=10` and `max_v=50`.",
      solutionCode = """nums = [10, 20, 35, 50]
min_v, max_v = min(nums), max(nums)
scaled = [round((x - min_v) / (max_v - min_v), 2) for x in nums]
print(scaled)"""
    ),
    DsPracticeExercise(
      id = "ds_prac_03",
      number = 3,
      title = "Python Category Revenue Leaderboard",
      type = DsPracticeType.TOPIC_EXERCISE,
      language = DsCodeLanguage.PYTHON,
      level = DsLevel.INTERMEDIATE,
      topicTag = "Python Grouping & Sorting",
      prompt = "Group `sales` records by `category`, compute total revenue per category, and sort descending.",
      instructions = listOf(
        "Accumulate revenue totals per `category` using a dictionary.",
        "Sort the grouped pairs with `sorted(..., reverse=True)`.",
        "Print each category and its total revenue."
      ),
      starterCode = """sales = [("Cloud", 500), ("AI", 900), ("Cloud", 700)]
totals = {}""",
      requiredTokens = listOf("totals", "sorted", "reverse=True", "print"),
      expectedOutputPreview = """Cloud | 1200
AI | 900""",
      hint = "Loop `for cat, rev in sales: totals[cat] = totals.get(cat, 0) + rev`, then sort `totals.items()` by value.",
      solutionCode = """sales = [("Cloud", 500), ("AI", 900), ("Cloud", 700)]
totals = {}
for cat, rev in sales:
    totals[cat] = totals.get(cat, 0) + rev

for cat, total in sorted(totals.items(), key=lambda kv: kv[1], reverse=True):
    print(f"{cat} | {total}")"""
    ),
    DsPracticeExercise(
      id = "ds_prac_04",
      number = 4,
      title = "Precision, Recall & F1 Calculator",
      type = DsPracticeType.ML_CHALLENGE,
      language = DsCodeLanguage.PYTHON,
      level = DsLevel.INTERMEDIATE,
      topicTag = "Model Evaluation",
      prompt = "Given `tp=30, fp=10, fn=20`, compute and print Precision, Recall, and F1 Score.",
      instructions = listOf(
        "Compute `precision = tp / (tp + fp)`.",
        "Compute `recall = tp / (tp + fn)`.",
        "Compute `f1 = 2 * precision * recall / (precision + recall)` and print all three rounded."
      ),
      starterCode = """tp, fp, fn = 30, 10, 20
# Compute precision, recall, f1 below
""",
      requiredTokens = listOf("tp + fp", "tp + fn", "precision + recall", "print("),
      expectedOutputPreview = "Precision: 0.75 | Recall: 0.60 | F1: 0.67",
      hint = "F1 is `2 * precision * recall / (precision + recall)`.",
      solutionCode = """tp, fp, fn = 30, 10, 20
precision = tp / (tp + fp)
recall = tp / (tp + fn)
f1 = 2 * precision * recall / (precision + recall)
print(f"Precision: {precision:.2f} | Recall: {recall:.2f} | F1: {f1:.2f}")"""
    ),
    DsPracticeExercise(
      id = "ds_prac_05",
      number = 5,
      title = "Gini Impurity Node Split Check",
      type = DsPracticeType.ML_CHALLENGE,
      language = DsCodeLanguage.PYTHON,
      level = DsLevel.ADVANCED,
      topicTag = "Decision Trees",
      prompt = "Implement `gini(pos, neg)` returning `1 - (p_pos^2 + p_neg^2)` and evaluate `[9, 1]` vs `[5, 5]`.",
      instructions = listOf(
        "Inside `gini(pos, neg)`, divide each count by `total = pos + neg`.",
        "Return `1.0 - ((pos / total) ** 2 + (neg / total) ** 2)`.",
        "Print `round(gini(9, 1), 3)` and `round(gini(5, 5), 3)`."
      ),
      starterCode = """def gini(pos, neg):
    total = pos + neg
    return 0.0

print(gini(9, 1), gini(5, 5))""",
      requiredTokens = listOf("** 2", "1.0 -", "gini(9, 1)", "print("),
      expectedOutputPreview = "0.18 0.5",
      hint = "Square both class proportions `(pos / total) ** 2 + (neg / total) ** 2` and subtract from `1.0`.",
      solutionCode = """def gini(pos, neg):
    total = pos + neg
    return round(1.0 - ((pos / total) ** 2 + (neg / total) ** 2), 3)

print(gini(9, 1), gini(5, 5))"""
    ),
    DsPracticeExercise(
      id = "ds_prac_06",
      number = 6,
      title = "R Vector Standard Deviation & Summary",
      type = DsPracticeType.TOPIC_EXERCISE,
      language = DsCodeLanguage.R,
      level = DsLevel.BEGINNER,
      topicTag = "R Statistics",
      prompt = "Given vector `temps <- c(28, 30, 29, 35, 28)`, print its `mean()`, `median()`, and `sd()`.",
      instructions = listOf(
        "Keep vector `temps <- c(28, 30, 29, 35, 28)`.",
        "Print mean, median, and sample standard deviation rounded to 2 decimals."
      ),
      starterCode = """temps <- c(28, 30, 29, 35, 28)
# Print mean, median, and sd below
""",
      requiredTokens = listOf("mean(", "median(", "sd("),
      expectedOutputPreview = "Mean: 30 | Median: 29 | SD: 2.92",
      hint = "Use `cat(\"Mean:\", mean(temps), \"Median:\", median(temps), \"SD:\", round(sd(temps), 2), \"\\n\")`.",
      solutionCode = """temps <- c(28, 30, 29, 35, 28)
cat("Mean:", mean(temps), "| Median:", median(temps), "| SD:", round(sd(temps), 2), "\n")"""
    )
  )

  fun evaluatePracticeAttempt(
    exercise: DsPracticeExercise,
    submittedCode: String
  ): DsPracticeEvaluation {
    val cleanCode = submittedCode.trim()
    if (cleanCode.isEmpty()) {
      return DsPracticeEvaluation(
        exerciseId = exercise.id,
        passed = false,
        summary = "Code editor is empty. Write your solution first.",
        passedChecks = emptyList(),
        missingChecks = listOf("Add non-empty ${exercise.language.label} code.")
      )
    }

    val passed = mutableListOf<String>()
    val missing = mutableListOf<String>()

    exercise.requiredTokens.forEach { token ->
      if (cleanCode.contains(token, ignoreCase = false)) {
        passed.add("Includes required construct: `$token`")
      } else {
        missing.add("Missing required logic/syntax: `$token`")
      }
    }

    val allPassed = missing.isEmpty()
    val summary = if (allPassed) {
      "All ${passed.size} solution checks passed! Try running it in Live Runner to verify output."
    } else {
      "Passed ${passed.size}/${passed.size + missing.size} checks — complete the remaining requirements."
    }
    return DsPracticeEvaluation(
      exerciseId = exercise.id,
      passed = allPassed,
      summary = summary,
      passedChecks = passed,
      missingChecks = missing
    )
  }
}
