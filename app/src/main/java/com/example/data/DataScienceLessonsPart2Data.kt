package com.example.data

import com.example.model.DsClassificationItem
import com.example.model.DsCodeLanguage
import com.example.model.DsLesson
import com.example.model.DsLessonMcq
import com.example.model.DsLevel
import com.example.model.DsLineExplanation
import com.example.model.DsModule

object DataScienceLessonsPart2Data {

  val lessons: List<DsLesson> = listOf(
    // Topic 11
    DsLesson(
      id = "ds_t_11",
      number = 11,
      module = DsModule.FOUNDATIONS,
      level = DsLevel.BEGINNER,
      topicName = "Data Cleaning",
      introduction = "Real-world datasets arrive with missing fields, duplicate IDs, broken currency symbols, and typos—clean data beats complex models every time.",
      definition = "Data cleaning is the process of detecting and fixing corrupt, missing, duplicated, inconsistent, or irrelevant records before analysis or training.",
      detailedExplanation = "Missing values (NaN / NULL / None) can either be dropped (if few and random) or imputed using mean, median (safer when skewed), or mode for categories. Duplicates inflate revenue or accuracy numbers. String casing ('pune' vs 'Pune ') fragments group-bys. Cleaning builds a reproducible function so fresh data receives identical fixes.",
      classifications = listOf(
        DsClassificationItem("Missing Data Handling", "Drop incomplete rows or impute mean/median/mode/constant.", "Impute skewed salaries using Median."),
        DsClassificationItem("Deduplication", "Remove identical or duplicate primary-key records.", "Drop repeat webhook order events."),
        DsClassificationItem("Standardization & Parsing", "Trim whitespace, unify casing, strip `${'$'}` or `,` from numbers.", "'  BENGALURU ' -> 'bengaluru'.")
      ),
      syntax = """# Python Cleaning Pattern
clean = [val.strip().lower() for val in raw if val is not None]""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """raw_prices = ["$120", " $85 ", None, "$120", "invalid", "$210"]
cleaned = []
for item in raw_prices:
    if item is None:
        continue
    token = item.strip().replace("$", "")
    if token.isdigit():
        cleaned.append(int(token))

unique_sorted = sorted(set(cleaned))
print("Cleaned numeric values:", cleaned)
print("Unique values:", unique_sorted)""",
      secondaryLanguage = DsCodeLanguage.R,
      secondaryCode = """vals <- c(120, NA, 85, 120, 210)
med <- median(vals, na.rm = TRUE)
vals[is.na(vals)] <- med
print(vals)""",
      expectedInput = "Messy list containing `${'$'}`, spaces, None, duplicate `${'$'}120`, and `'invalid'`",
      expectedOutput = """Cleaned numeric values: [120, 85, 120, 210]
Unique values: [85, 120, 210]""",
      stepByStepExplanation = listOf(
        DsLineExplanation("if item is None: continue", "Skips missing null values safely."),
        DsLineExplanation("item.strip().replace('$', '')", "Removes leading/trailing whitespace and currency character."),
        DsLineExplanation("if token.isdigit():", "Prevents crashes from corrupt non-numeric strings like 'invalid'.")
      ),
      realWorldApplications = listOf(
        "Standardizing customer address & phone formats in CRM migrations.",
        "Imputing missing sensor readings in weather stations."
      ),
      advantages = listOf("Improves accuracy, prevents pipeline crashes, and avoids double-counting."),
      disadvantages = listOf("Naive mean imputation artificially shrinks variance and distorts correlations."),
      importantPoints = listOf(
        "Never drop missing values blindly—understand WHY data is missing (MCAR vs MAR vs MNAR).",
        "Use Median instead of Mean imputation when data contains extreme outliers."
      ),
      practiceQuestions = listOf(
        "Compute the median imputation value for `[10, None, 14, 100, 12]` and explain why median beats mean here.",
        "Write code to normalize city strings `[' Delhi', 'delhi ', 'DELHI']` into one clean count."
      ),
      mcq = DsLessonMcq(
        question = "When imputing missing values in a heavily right-skewed income column, which statistic is safer?",
        options = listOf("Mean", "Median", "Minimum", "Range"),
        correctIndex = 1,
        explanation = "Median resists extreme high-income outliers, whereas Mean is pulled upward and misrepresents typical values."
      )
    ),

    // Topic 12
    DsLesson(
      id = "ds_t_12",
      number = 12,
      module = DsModule.FOUNDATIONS,
      level = DsLevel.INTERMEDIATE,
      topicName = "Data Preprocessing",
      introduction = "Machine learning algorithms require numerical tensors on comparable scales, without data leakage between training and test splits.",
      definition = "Data preprocessing converts cleaned raw records into ML-ready matrices through train-test splitting, categorical encoding, feature scaling, and outlier handling.",
      detailedExplanation = "Two algorithms—Distance-based models (KNN, SVM, K-Means) and Gradient Descent models (Neural Nets, Logistic Regression)—break when one feature spans 0..1 and another spans 0..1,000,000. Standardization (Z-score) centers features at mean 0, std 1; Min-Max scales them to [0, 1]. CRITICAL RULE: Always fit scalers/imputers ONLY on the training split, then `.transform()` validation and test splits!",
      classifications = listOf(
        DsClassificationItem("Min-Max Normalization", "Rescales values cleanly into [0, 1]: `(x - min) / (max - min)`.", "Bounded pixel values 0..255 -> 0..1."),
        DsClassificationItem("Standardization (Z-Score)", "Centers at mean 0 and std 1: `(x - mean) / std`.", "Linear models, SVM, PCA, Neural Nets."),
        DsClassificationItem("One-Hot Encoding", "Creates binary 0/1 indicator columns for nominal categories.", "Color={'Red','Blue'} -> is_Red, is_Blue.")
      ),
      syntax = """# Min-Max & One-Hot Preprocessing Rules
scaled = (x - min_train) / (max_train - min_train)""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """ages = [20, 30, 40, 50]
min_a, max_a = min(ages), max(ages)
scaled = [(a - min_a) / (max_a - min_a) for a in ages]

cities = ["Pune", "Delhi", "Pune"]
encoded = [{"Pune": 1 if c == "Pune" else 0, "Delhi": 1 if c == "Delhi" else 0} for c in cities]
print("Min-Max ages:", scaled)
print("One-Hot cities:", encoded)""",
      expectedInput = "Ages [20, 30, 40, 50] and cities ['Pune', 'Delhi', 'Pune']",
      expectedOutput = """Min-Max ages: [0.0, 0.3333333333333333, 0.6666666666666666, 1.0]
One-Hot cities: [{'Pune': 1, 'Delhi': 0}, {'Pune': 0, 'Delhi': 1}, {'Pune': 1, 'Delhi': 0}]""",
      stepByStepExplanation = listOf(
        DsLineExplanation("min_a, max_a = min(ages), max(ages)", "Captures range boundaries (computed on training data in real pipelines)."),
        DsLineExplanation("(a - min_a) / (max_a - min_a)", "Maps smallest age to 0.0 and largest to 1.0 proportionally."),
        DsLineExplanation("encoded = [...]", "Prevents the model from falsely assuming 'Delhi > Pune' numerically.")
      ),
      realWorldApplications = listOf(
        "Preparing tabular user features cleanly inside Scikit-Learn Pipelines before model training."
      ),
      advantages = listOf("Speeds up gradient descent convergence and stops large-unit columns from dominating."),
      disadvantages = listOf("Min-Max is sensitive to extreme outliers; Standardization handles outliers better."),
      importantPoints = listOf(
        "NEVER fit a scaler on the entire dataset before splitting—that leaks test distribution into training (Data Leakage)."
      ),
      practiceQuestions = listOf(
        "Explain why fitting `StandardScaler()` before `train_test_split()` causes data leakage.",
        "Tree models like Decision Trees and Random Forests usually do NOT require feature scaling—why?"
      ),
      mcq = DsLessonMcq(
        question = "To prevent data leakage during preprocessing, when should a feature scaler be fitted?",
        options = listOf(
          "On the entire dataset before splitting",
          "On the test set first",
          "Only on the training split, then applied to test data",
          "Only after deploying to production"
        ),
        correctIndex = 2,
        explanation = "Statistics like mean, std, min, and max must be learned exclusively from the training set so test samples remain truly unseen."
      )
    ),

    // Topic 13
    DsLesson(
      id = "ds_t_13",
      number = 13,
      module = DsModule.FOUNDATIONS,
      level = DsLevel.INTERMEDIATE,
      topicName = "Data Transformation",
      introduction = "Data transformation reshapes skewed distributions, buckets continuous metrics, and pivots long logs into wide analytical summaries.",
      definition = "Data transformation applies mathematical functions (log, Box-Cox, binning) or structural reshaping (pivoting, melting, aggregation) to improve linearity, normality, and interpretability.",
      detailedExplanation = "Real metrics like house prices or website session durations are heavily right-skewed—a tiny fraction of values are 100x larger than the median. Taking `log1p(x)` (`log(1 + x)`) compresses long right tails into nearly bell-shaped curves so linear regression learns multiplicative effects accurately. Structural transformation converts transactional rows (user, month, spend) into pivot summaries.",
      classifications = listOf(
        DsClassificationItem("Log / Power Transform", "Reduces right skewness and stabilizes variance using `log(1 + x)` or `sqrt(x)`.", "House prices or income skewed 10x right."),
        DsClassificationItem("Binning / Discretization", "Groups continuous numbers into meaningful intervals.", "Age -> ['18-25', '26-40', '41+']."),
        DsClassificationItem("Reshaping (Pivot & Melt)", "Switches between long event logs and wide reporting tables.", "Wide matrix: rows=City, cols=Month.")
      ),
      syntax = """import math -> math.log1p(x)   # Safe log(1 + x) even when x = 0""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """import math

incomes = [10, 50, 200, 1000, 10000]
log_vals = [round(math.log1p(v), 2) for v in incomes]
bins = ["High" if v >= 500 else ("Mid" if v >= 50 else "Low") for v in incomes]
print("Log1p transformed:", log_vals)
print("Income tiers:     ", bins)""",
      expectedInput = "Skewed numbers [10, 50, 200, 1000, 10000]",
      expectedOutput = """Log1p transformed: [2.4, 3.93, 5.3, 6.91, 9.21]
Income tiers:      ['Low', 'Mid', 'Mid', 'High', 'High']""",
      stepByStepExplanation = listOf(
        DsLineExplanation("math.log1p(v)", "Compresses a 1000x spread (10..10000) into a smooth 2.4..9.2 scale."),
        DsLineExplanation("bins = [...]", "Discretizes continuous amounts into interpretable business tiers.")
      ),
      realWorldApplications = listOf(
        "Predicting log house prices or log insurance claims to minimize percentage error.",
        "Age-cohort demographic reports built via binning."
      ),
      advantages = listOf("Improves linear model accuracy on multiplicative phenomena and clarifies noisy charts."),
      disadvantages = listOf("Log predictions must be inverted via `expm1()` when reporting dollar/rupee figures."),
      importantPoints = listOf(
        "Use `log1p(x)` instead of `log(x)` so zero values map cleanly to `0` instead of `-infinity`."
      ),
      practiceQuestions = listOf(
        "Why does `math.log1p(0)` succeed while `math.log(0)` raises a ValueError?",
        "Name the inverse Python function used to convert `log1p(y)` predictions back to original scale."
      ),
      mcq = DsLessonMcq(
        question = "Why is `log1p(x)` frequently applied to skewed positive features like house prices?",
        options = listOf(
          "To convert numbers into categorical strings",
          "To compress long right tails and avoid math domain error at x = 0",
          "To delete negative test samples",
          "To double the dataset row count"
        ),
        correctIndex = 1,
        explanation = "`log(1 + x)` pulls extreme upper values inward toward a balanced curve and remains safely defined when x = 0."
      )
    ),

    // Topic 14
    DsLesson(
      id = "ds_t_14",
      number = 14,
      module = DsModule.FOUNDATIONS,
      level = DsLevel.BEGINNER,
      topicName = "Exploratory Data Analysis (EDA)",
      introduction = "EDA is detective work with numbers and plots—inspecting shapes, outliers, anomalies, and relationships before fitting a single model.",
      definition = "Exploratory Data Analysis (EDA) is the systematic initial investigation of datasets using summary statistics (shape, five-number summary, skewness) and visualizations to uncover patterns, anomalies, and modeling hypotheses.",
      detailedExplanation = "Pioneered by John Tukey, EDA protects you from blind assumptions. Two datasets can share the exact same mean and standard deviation (like Anscombe's Quartet!) yet look completely different when plotted. A disciplined EDA checklist inspects: (1) dimensions & column types, (2) missing counts & duplicates, (3) univariate distributions (min, Q1, median, Q3, max), (4) outliers via Interquartile Range (IQR = Q3 - Q1), and (5) bivariate correlations.",
      classifications = listOf(
        DsClassificationItem("Univariate EDA", "Inspects one variable at a time (histogram, boxplot, value counts).", "Examining exam score spread and median."),
        DsClassificationItem("Bivariate EDA", "Explores pairs of variables (scatter plots, grouped boxplots, cross-tabs).", "Study hours vs exam score correlation."),
        DsClassificationItem("Multivariate EDA", "Examines 3+ variables simultaneously (heatmaps, pairplots, hue groupings).", "Correlation matrix across numeric features.")
      ),
      syntax = """# IQR Outlier Detection Bounds
IQR = Q3 - Q1
Lower = Q1 - 1.5 * IQR, Upper = Q3 + 1.5 * IQR""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """nums = sorted([12, 14, 15, 16, 17, 18, 19, 20, 62])
q1 = nums[len(nums) // 4]
med = nums[len(nums) // 2]
q3 = nums[(3 * len(nums)) // 4]
iqr = q3 - q1
upper_fence = q3 + 1.5 * iqr
outliers = [x for x in nums if x > upper_fence]
print(f"Q1={q1}, Median={med}, Q3={q3}, IQR={iqr}")
print(f"Upper Fence={upper_fence}, Outliers={outliers}")""",
      secondaryLanguage = DsCodeLanguage.R,
      secondaryCode = """x <- c(12, 14, 15, 16, 17, 18, 19, 20, 62)
print(summary(x))
cat("IQR:", IQR(x), "\n")""",
      expectedInput = "Sorted dataset [12, 14, 15, 16, 17, 18, 19, 20, 62]",
      expectedOutput = """Q1=15, Median=17, Q3=19, IQR=4
Upper Fence=25.0, Outliers=[62]""",
      stepByStepExplanation = listOf(
        DsLineExplanation("q1, med, q3", "Extracts quartiles from the ordered list."),
        DsLineExplanation("iqr = q3 - q1", "Measures middle 50% spread (19 - 15 = 4)."),
        DsLineExplanation("upper_fence = q3 + 1.5 * iqr", "Computes Tukey's 1.5*IQR rule flagging 62 as an outlier.")
      ),
      realWorldApplications = listOf(
        "Discovering impossible negative ages or test placeholders (-999) before training models.",
        "Detecting sudden revenue spikes or sensor glitches."
      ),
      advantages = listOf("Catches hidden data bugs and reveals strong predictors early."),
      disadvantages = listOf("High-dimensional datasets require automated summary profiles before manual plotting."),
      importantPoints = listOf(
        "Anscombe's Quartet proves summary statistics alone never replace plotting your data.",
        "Tukey's rule flags points outside [Q1 - 1.5*IQR, Q3 + 1.5*IQR] for inspection—not automatic blind deletion."
      ),
      practiceQuestions = listOf(
        "What is Anscombe's Quartet and what lesson does it teach Data Scientists?",
        "Check if value `2` is a lower outlier in the example dataset using `Q1 - 1.5 * IQR`."
      ),
      mcq = DsLessonMcq(
        question = "According to Tukey's standard IQR rule, when is a point flagged as an upper outlier?",
        options = listOf(
          "Greater than Mean",
          "Greater than Q3 + 1.5 * IQR",
          "Greater than Q1",
          "Less than Median"
        ),
        correctIndex = 1,
        explanation = "Values above Q3 + 1.5 * IQR (or below Q1 - 1.5 * IQR) are flagged as statistical outliers for review."
      )
    ),

    // Topic 15
    DsLesson(
      id = "ds_t_15",
      number = 15,
      module = DsModule.MATH_STATS,
      level = DsLevel.BEGINNER,
      topicName = "Mathematics for Data Science",
      introduction = "Three mathematical pillars power Data Science under the hood: Linear Algebra (data representation), Probability & Statistics (uncertainty), and Calculus (optimization).",
      definition = "Mathematics for Data Science supplies the quantitative language to represent tables as vectors/matrices, measure uncertainty with distributions, and minimize model errors via derivatives.",
      detailedExplanation = "You do not need a PhD in pure math to start, but understanding intuition makes debugging models effortless. Linear Algebra turns features into dot products; Calculus calculates gradients (slopes) pointing Gradient Descent downhill toward minimum prediction error; Discrete Math & Information Theory measure entropy and decision tree splits.",
      classifications = listOf(
        DsClassificationItem("Linear Algebra", "Vectors, matrices, eigenvalues for embeddings and PCA.", "Dot product similarity between two user vectors."),
        DsClassificationItem("Differential Calculus", "Partial derivatives & gradients driving model optimization.", "Updating weights w := w - lr * dLoss/dw."),
        DsClassificationItem("Probability & Statistics", "Confidence intervals, Bayes theorem, hypothesis tests.", "Checking if feature lift is real vs luck.")
      ),
      syntax = """# Gradient Descent Single Step Update
w_new = w - learning_rate * gradient""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """# Minimize f(w) = (w - 5)^2 using Gradient Descent
w = 0.0
lr = 0.2
for step in range(1, 6):
    grad = 2 * (w - 5)
    w = w - lr * grad
    print(f"Step {step}: w={w:.3f}, loss={(w-5)**2:.4f}")""",
      expectedInput = "Initial weight w=0.0, learning rate lr=0.2, target minimum at w=5",
      expectedOutput = """Step 1: w=2.000, loss=9.0000
Step 2: w=3.200, loss=3.2400
Step 3: w=3.920, loss=1.1664
Step 4: w=4.352, loss=0.4199
Step 5: w=4.611, loss=0.1512""",
      stepByStepExplanation = listOf(
        DsLineExplanation("grad = 2 * (w - 5)", "Derivative of loss `(w - 5)^2` tells direction and steepness."),
        DsLineExplanation("w = w - lr * grad", "Steps opposite the slope, shrinking error from 25 down to 0.15 in 5 steps.")
      ),
      realWorldApplications = listOf(
        "Every neural network and regression optimizer uses gradient steps internally to learn parameters."
      ),
      advantages = listOf("Intuition for gradients and loss helps diagnose exploding or non-converging models."),
      disadvantages = listOf("Too high a learning rate overshoots the minimum and diverges."),
      importantPoints = listOf(
        "Gradient points uphill; subtracting gradient moves downhill to minimize error."
      ),
      practiceQuestions = listOf(
        "Change `lr = 0.9` or `lr = 1.1` mentally and describe what happens to `w`.",
        "Explain which math branch handles matrix transformation vs optimization slopes."
      ),
      mcq = DsLessonMcq(
        question = "Which mathematical concept drives Gradient Descent to iteratively reduce model loss?",
        options = listOf(
          "Prime factorization",
          "Derivatives / Gradients indicating slope direction",
          "HTML Tag Nesting",
          "String concatenation"
        ),
        correctIndex = 1,
        explanation = "Partial derivatives (gradients) measure how loss changes with each weight so optimization steps downhill."
      )
    ),

    // Topic 16
    DsLesson(
      id = "ds_t_16",
      number = 16,
      module = DsModule.MATH_STATS,
      level = DsLevel.BEGINNER,
      topicName = "Statistics for Data Science",
      introduction = "Statistics separates genuine patterns from random luck using samples, distributions, confidence bounds, and hypothesis tests.",
      definition = "Statistics is the science of collecting, summarizing, and drawing rigorous inferences about a broad population from a smaller observed sample.",
      detailedExplanation = "Descriptive Statistics summarizes the data you hold (mean, percentiles, spread). Inferential Statistics draws conclusions about unseen populations (all users tomorrow) from a sample (today's 2,000 test users) using p-values and confidence intervals. When running an A/B experiment, statistics tells whether a +3% signup bump is a genuine improvement or mere random coin-flip noise.",
      classifications = listOf(
        DsClassificationItem("Descriptive Statistics", "Measures central tendency (mean/median) and dispersion (variance/IQR).", "Mean delivery time = 28.4 minutes."),
        DsClassificationItem("Inferential Statistics", "Tests hypotheses (t-test, chi-square) and estimates confidence intervals.", "95% CI: lift between +1.2% and +4.8% (p = 0.004).")
      ),
      syntax = """# Hypothesis Rule
if p_value < alpha (0.05): reject H0 (statistically significant)""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """def z_test_means(mean1, mean2, sd1, sd2, n1, n2):
    se = ((sd1 ** 2) / n1 + (sd2 ** 2) / n2) ** 0.5
    z = (mean1 - mean2) / se
    return round(z, 2)

z_score = z_test_means(mean1=54.0, mean2=50.0, sd1=8.0, sd2=8.0, n1=100, n2=100)
print("Two-sample Z-statistic:", z_score)
print("Significant at 95% (|z| > 1.96):", abs(z_score) > 1.96)""",
      secondaryLanguage = DsCodeLanguage.R,
      secondaryCode = """group_a <- c(52, 55, 58, 51, 54)
group_b <- c(48, 49, 51, 50, 47)
res <- t.test(group_a, group_b)
print(res${'$'}p.value)""",
      expectedInput = "Two groups of n=100 users with means 54.0 vs 50.0 and sd=8.0",
      expectedOutput = """Two-sample Z-statistic: 3.54
Significant at 95% (|z| > 1.96): True""",
      stepByStepExplanation = listOf(
        DsLineExplanation("se = ...", "Computes standard error of the difference between two group means."),
        DsLineExplanation("z = (mean1 - mean2) / se", "Measures how many standard errors apart the groups lie (3.54)."),
        DsLineExplanation("abs(z_score) > 1.96", "Exceeds the critical 95% threshold (alpha = 0.05), rejecting pure chance.")
      ),
      realWorldApplications = listOf(
        "Product A/B testing for button copy, pricing, and search ranking algorithms.",
        "Clinical vaccine trials validating treatment efficacy against placebo."
      ),
      advantages = listOf("Prevents shipping random noise disguised as product wins."),
      disadvantages = listOf("Large sample sizes can yield tiny p-values for practically trivial differences."),
      importantPoints = listOf(
        "p-value is NOT the probability that the null hypothesis is true—it is P(data this extreme | H0 is true)."
      ),
      practiceQuestions = listOf(
        "Distinguish Descriptive vs Inferential Statistics with one example each.",
        "Run the `z_test_means` calculation mentally with `mean1=51, mean2=50`: is |z| > 1.96?"
      ),
      mcq = DsLessonMcq(
        question = "In a standard 95% two-tailed A/B hypothesis test (alpha = 0.05), when do we reject the null hypothesis?",
        options = listOf(
          "When p-value >= 0.50",
          "When p-value < 0.05",
          "When sample size < 5",
          "When mean equals zero"
        ),
        correctIndex = 1,
        explanation = "If the observed p-value falls below the significance level alpha (typically 0.05), the difference is unlikely due to pure chance."
      )
    ),

    // Topic 17
    DsLesson(
      id = "ds_t_17",
      number = 17,
      module = DsModule.MATH_STATS,
      level = DsLevel.BEGINNER,
      topicName = "Mean, Median and Mode",
      introduction = "Three measures summarize the 'center' of data—picking the wrong one misleads stakeholders when income or latency is skewed.",
      definition = "Mean is the arithmetic sum divided by count; Median is the exact middle value of sorted data; Mode is the most frequently occurring value.",
      detailedExplanation = "In symmetric distributions (like human adult heights), Mean and Median lie close together. In right-skewed distributions (salaries, house prices, API response times), a few billionaires or slow requests pull the Mean dramatically upward while Median captures the typical case accurately. Mode is the only central measure valid for Nominal categories (e.g., most purchased shoe color).",
      classifications = listOf(
        DsClassificationItem("Mean", "Sum / N. Sensitive to extreme outliers.", "Balanced test scores across an average class."),
        DsClassificationItem("Median", "50th percentile middle element. Robust to outliers.", "Household income or delivery ETA."),
        DsClassificationItem("Mode", "Most frequent label or value.", "Best-selling product category.")
      ),
      syntax = """mean = sum(x)/len(x) | median = middle sorted value | mode = max frequency count""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """from collections import Counter

salaries = [35, 38, 40, 42, 42, 45, 500]  # 500 is an outlier
mean_sal = sum(salaries) / len(salaries)
sorted_s = sorted(salaries)
median_sal = sorted_s[len(sorted_s) // 2]
mode_sal = Counter(salaries).most_common(1)[0][0]
print(f"Mean: {mean_sal:.1f}K | Median: {median_sal}K | Mode: {mode_sal}K")""",
      secondaryLanguage = DsCodeLanguage.R,
      secondaryCode = """s <- c(35, 38, 40, 42, 42, 45, 500)
cat("Mean:", mean(s), "Median:", median(s), "\n")""",
      expectedInput = "7 salaries (in K): [35, 38, 40, 42, 42, 45, 500]",
      expectedOutput = "Mean: 106.0K | Median: 42K | Mode: 42K",
      stepByStepExplanation = listOf(
        DsLineExplanation("mean_sal", "Single 500K executive pulls Mean to 106K—over double most workers!"),
        DsLineExplanation("median_sal", "Middle item cleanly stays at 42K, reflecting the typical employee."),
        DsLineExplanation("Counter(...).most_common(1)", "Finds 42K appearing twice (Mode).")
      ),
      realWorldApplications = listOf(
        "Reporting median home prices and P50/P95 web API latencies."
      ),
      advantages = listOf("Simple single-number summaries understood across technical and business teams."),
      disadvantages = listOf("Can hide bimodal (two-peaked) distributions unless paired with spread metrics or plots."),
      importantPoints = listOf(
        "When Mean > Median substantially, the distribution is right-skewed (positive skew)."
      ),
      practiceQuestions = listOf(
        "Why does cloud monitoring report P50 (Median) and P99 latency instead of Average latency?",
        "Update the script to handle even-length lists accurately when computing Median."
      ),
      mcq = DsLessonMcq(
        question = "For the salaries [35, 38, 40, 42, 42, 45, 500], why is Mean (106) much larger than Median (42)?",
        options = listOf(
          "Python rounded incorrectly",
          "The extreme outlier 500 pulls the Mean upward while Median stays robust",
          "Mode is larger than Mean",
          "Sample size is odd"
        ),
        correctIndex = 1,
        explanation = "Arithmetic mean adds every value, so extreme outliers skew it strongly, whereas median depends only on middle rank."
      )
    ),

    // Topic 18
    DsLesson(
      id = "ds_t_18",
      number = 18,
      module = DsModule.MATH_STATS,
      level = DsLevel.INTERMEDIATE,
      topicName = "Probability",
      introduction = "Probability quantifies uncertainty from 0 (impossible) to 1 (certain) and underpins classification, Bayes filtering, and A/B inference.",
      definition = "Probability measures the likelihood of an event occurring, governed by axioms (`0 <= P(E) <= 1`, `P(Sample Space) = 1`), conditional probability `P(A|B)`, and Bayes' Theorem.",
      detailedExplanation = "Conditional probability `P(Spam | 'Free Prize')` asks how likely an email is spam GIVEN it contains the phrase 'Free Prize'. Bayes' Theorem flips conditional directions cleanly: `P(A|B) = P(B|A) * P(A) / P(B)`. Knowing the base rate `P(A)` prevents the common 'base-rate fallacy' where rare diseases with noisy tests yield surprisingly many false positives.",
      classifications = listOf(
        DsClassificationItem("Marginal & Joint Probability", "`P(A)` is single event chance; `P(A and B)` is both occurring together.", "P(Rain) vs P(Rain and Traffic Jam)."),
        DsClassificationItem("Conditional & Bayes", "`P(A|B)` updates belief in A after observing evidence B.", "Medical screening test updating prior disease risk."),
        DsClassificationItem("Probability Distributions", "Binomial (yes/no counts), Poisson (rare arrivals), Normal/Gaussian.", "Customer support calls per hour ~ Poisson.")
      ),
      syntax = """# Bayes Theorem
P(A|B) = (P(B|A) * P(A)) / P(B)""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """# Medical test Bayes example: 1% disease prevalence, 99% sensitivity, 5% false-positive rate
p_disease = 0.01
p_pos_given_dis = 0.99
p_pos_given_healthy = 0.05
p_pos = (p_pos_given_dis * p_disease) + (p_pos_given_healthy * (1 - p_disease))
p_dis_given_pos = (p_pos_given_dis * p_disease) / p_pos
print(f"P(Positive Test) = {p_pos:.4f}")
print(f"P(Disease | Positive Test) = {p_dis_given_pos:.2%}")""",
      expectedInput = "Prevalence=1%, Sensitivity=99%, False positive rate=5%",
      expectedOutput = """P(Positive Test) = 0.0594
P(Disease | Positive Test) = 16.67%""",
      stepByStepExplanation = listOf(
        DsLineExplanation("p_pos = ...", "Law of Total Probability sums true positives and false positives."),
        DsLineExplanation("p_dis_given_pos = ...", "Despite 99% test sensitivity, rare 1% prevalence makes true disease chance 16.67% after one positive test!")
      ),
      realWorldApplications = listOf(
        "Naive Bayes email spam filters and credit risk scoring.",
        "Recommender exploration vs exploitation probabilities."
      ),
      advantages = listOf("Updates predictions rationally as new real-time evidence arrives."),
      disadvantages = listOf("Naive Bayes assumes feature independence, which rarely holds strictly in real text."),
      importantPoints = listOf(
        "Always check the prior base rate `P(A)` before interpreting conditional probabilities."
      ),
      practiceQuestions = listOf(
        "Explain why P(Disease | Positive) was only 16.67% despite a 99% accurate test.",
        "If two coin flips are independent, what is `P(Heads on 1 AND Heads on 2)`?"
      ),
      mcq = DsLessonMcq(
        question = "Bayes' Theorem allows us to compute which probability?",
        options = listOf(
          "Updated posterior probability P(A|B) from likelihood P(B|A) and prior P(A)",
          "Only deterministic DataFrame merges",
          "The square root of the sample size",
          "Only unweighted medians"
        ),
        correctIndex = 0,
        explanation = "Bayes' Theorem computes the posterior probability P(A|B) = P(B|A) * P(A) / P(B)."
      )
    ),

    // Topic 19
    DsLesson(
      id = "ds_t_19",
      number = 19,
      module = DsModule.MATH_STATS,
      level = DsLevel.BEGINNER,
      topicName = "Variance and Standard Deviation",
      introduction = "Two investment portfolios can both average 8% return—yet one swings wildly every year while the other stays steady. Spread metrics measure that volatility.",
      definition = "Variance is the average of squared deviations from the mean; Standard Deviation (sigma or s) is the square root of variance, expressed in the dataset's original units.",
      detailedExplanation = "Because Variance squares errors (e.g., square-rupees or square-seconds), Standard Deviation restores interpretable units. In a Normal (bell) distribution, ~68% of data lies within +/- 1 SD, ~95% within +/- 2 SD, and ~99.7% within +/- 3 SD (Empirical Rule). Sample variance divides by `n - 1` (Bessel's correction) to remain unbiased when estimating population variance from a sample.",
      classifications = listOf(
        DsClassificationItem("Population Variance (sigma^2)", "Divides squared deviations by `N` across the entire population.", "Used when every record is present."),
        DsClassificationItem("Sample Variance (s^2)", "Divides by `n - 1` (Bessel's correction) for unbiased sample inference.", "Default in R `var()` and Pandas `.var(ddof=1)`.")
      ),
      syntax = """# Sample Standard Deviation (ddof=1)
s = sqrt(sum((x_i - mean)^2) / (n - 1))""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """def stats_spread(vals):
    n = len(vals)
    mean = sum(vals) / n
    sample_var = sum((x - mean) ** 2 for x in vals) / (n - 1)
    sample_sd = sample_var ** 0.5
    return mean, sample_var, sample_sd

m, v, sd = stats_spread([10, 12, 14, 16, 18])
print(f"Mean={m:.1f}, Sample Variance={v:.2f}, Sample StdDev={sd:.2f}")""",
      secondaryLanguage = DsCodeLanguage.R,
      secondaryCode = """v <- c(10, 12, 14, 16, 18)
cat("Variance:", var(v), "SD:", sd(v), "\n")""",
      expectedInput = "Sample values [10, 12, 14, 16, 18]",
      expectedOutput = "Mean=14.0, Sample Variance=10.00, Sample StdDev=3.16",
      stepByStepExplanation = listOf(
        DsLineExplanation("sum((x - mean) ** 2)", "Computes total squared distance from mean 14.0 (= 16+4+0+4+16 = 40)."),
        DsLineExplanation("/ (n - 1)", "Divides 40 by 4 (`n - 1`) giving Sample Variance = 10.00."),
        DsLineExplanation("sample_var ** 0.5", "Square root produces Sample Standard Deviation = 3.16 in original units.")
      ),
      realWorldApplications = listOf(
        "Standardizing ML features (Z-score = (x - mean) / sd).",
        "Measuring stock risk volatility and manufacturing defect tolerance."
      ),
      advantages = listOf("Captures dispersion algebraically across all observations cleanly."),
      disadvantages = listOf("Squaring deviations makes Variance/SD sensitive to extreme outliers (use IQR when skewed)."),
      importantPoints = listOf(
        "NumPy defaults to population `ddof=0`, whereas Pandas and R default to sample `ddof=1` (`n - 1`)."
      ),
      practiceQuestions = listOf(
        "Compute the population variance (`ddof=0`) for `[10, 12, 14, 16, 18]`.",
        "If Standard Deviation equals 0, what can you conclude about all values in the dataset?"
      ),
      mcq = DsLessonMcq(
        question = "Why is Standard Deviation often preferred over Variance when explaining spread to non-technical stakeholders?",
        options = listOf(
          "Variance can be negative",
          "Standard Deviation uses the same original units as the data (not squared units)",
          "Standard Deviation ignores the mean",
          "Variance cannot be computed on integers"
        ),
        correctIndex = 1,
        explanation = "Variance is measured in squared units (e.g., meters^2), whereas taking the square root returns Standard Deviation to original units (meters)."
      )
    ),

    // Topic 20
    DsLesson(
      id = "ds_t_20",
      number = 20,
      module = DsModule.MATH_STATS,
      level = DsLevel.INTERMEDIATE,
      topicName = "Correlation and Covariance",
      introduction = "Measuring how two variables move together helps select predictive features and identify redundant multicollinearity.",
      definition = "Covariance measures the directional joint variability of two variables in combined units; Pearson Correlation (r) normalizes covariance onto [-1, +1] to measure linear strength.",
      detailedExplanation = "Covariance magnitude depends on unit scales (changing meters to millimeters inflates covariance 1000x!). Pearson correlation divides covariance by `sd(X) * sd(Y)`, locking `r` cleanly between `-1` (perfect negative line) and `+1` (perfect positive line), with `0` meaning no linear relationship. Note that Spearman rank correlation captures monotonic non-linear curves too.",
      classifications = listOf(
        DsClassificationItem("Pearson Correlation (r)", "Measures linear strength between [-1, +1]; assumes approximate linearity.", "Height vs Weight, Advertising vs Sales."),
        DsClassificationItem("Spearman Rank Correlation", "Computes Pearson on sorted ranks; handles monotonic curved trends & outliers.", "Income rank vs Happiness rank.")
      ),
      syntax = """r = Cov(X, Y) / (SD(X) * SD(Y))   # Always in [-1.0, +1.0]""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """x = [1, 2, 3, 4, 5]          # Study hours
y = [50, 60, 68, 82, 90]     # Exam score
mx, my = sum(x) / len(x), sum(y) / len(y)
cov = sum((xi - mx) * (yi - my) for xi, yi in zip(x, y)) / (len(x) - 1)
sx = (sum((xi - mx) ** 2 for xi in x) / (len(x) - 1)) ** 0.5
sy = (sum((yi - my) ** 2 for yi in y) / (len(y) - 1)) ** 0.5
r = cov / (sx * sy)
print(f"Covariance: {cov:.2f} | Pearson r: {r:.4f}")""",
      secondaryLanguage = DsCodeLanguage.R,
      secondaryCode = """x <- c(1, 2, 3, 4, 5)
y <- c(50, 60, 68, 82, 90)
cat("Cov:", cov(x, y), "Cor:", cor(x, y), "\n")""",
      expectedInput = "Hours x=[1..5] paired with Exam Scores y=[50, 60, 68, 82, 90]",
      expectedOutput = "Covariance: 25.50 | Pearson r: 0.9963",
      stepByStepExplanation = listOf(
        DsLineExplanation("cov = ...", "Positive products `(xi - mx)*(yi - my)` show both grow together."),
        DsLineExplanation("r = cov / (sx * sy)", "Normalizes covariance by product of standard deviations -> +0.9963 near-perfect line.")
      ),
      realWorldApplications = listOf(
        "Detecting highly correlated features (`|r| > 0.9`) to remove multicollinearity in linear regression.",
        "Building portfolio diversification across negatively correlated assets."
      ),
      advantages = listOf("Unit-free [-1, 1] correlation allows fair feature ranking across columns."),
      disadvantages = listOf("Pearson `r = 0` only means no *linear* link—a U-shaped parabola has `r = 0` despite strong dependency!"),
      importantPoints = listOf(
        "High correlation does NOT prove causation.",
        "Watch out for non-linear shapes (`y = x^2` symmetric around 0) where Pearson r ~ 0."
      ),
      practiceQuestions = listOf(
        "Why might two variables have `Covariance = 15,000` while another pair has `Covariance = 2`, yet both have `r = 0.95`?",
        "What does `r = -0.88` indicate about X and Y?"
      ),
      mcq = DsLessonMcq(
        question = "A Pearson correlation coefficient `r = -0.92` between Car Age and Resale Value means:",
        options = listOf(
          "No relationship exists",
          "As Car Age increases, Resale Value decreases strongly along a linear trend",
          "92% of cars have negative age",
          "Calculation error because correlation cannot be negative"
        ),
        correctIndex = 1,
        explanation = "Correlation values near -1.0 represent a strong negative linear relationship: as one rises, the other drops."
      )
    ),

    // Topic 21
    DsLesson(
      id = "ds_t_21",
      number = 21,
      module = DsModule.MATH_STATS,
      level = DsLevel.INTERMEDIATE,
      topicName = "Linear Algebra Basics",
      introduction = "Every table is a matrix, every row or word embedding is a vector, and neural networks are chains of matrix multiplications.",
      definition = "Linear Algebra is the mathematics of vectors, matrices, dot products, matrix transformations, and vector spaces that enable parallel computation in Data Science and AI.",
      detailedExplanation = "A 1D feature list `[age, income, score]` is a vector. Stacking 10,000 customer vectors produces a `10000 x 3` matrix `X`. The dot product `w · x` multiplies matching weights and features in one operation—predicting regression scores or measuring Cosine Similarity between two search embeddings. Dimensionality reduction like PCA decomposes the data matrix via eigenvalues to keep maximum variance in fewer columns.",
      classifications = listOf(
        DsClassificationItem("Vector & Dot Product", "Ordered array of numbers; `sum(a_i * b_i)` measures alignment/projection.", "Weighted prediction score or cosine similarity."),
        DsClassificationItem("Matrix (2D Tensor)", "`m x n` grid representing datasets (`rows = samples`, `cols = features`).", "1000 houses x 12 attributes matrix."),
        DsClassificationItem("Eigenvalues & Eigenvectors", "Principal directions where a transformation stretches space.", "Used in PCA dimensionality reduction.")
      ),
      syntax = """# Matrix-Vector Multiplication Rule
(m x n) matrix * (n x 1) vector -> (m x 1) output""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """def dot(a, b):
    return sum(x * y for x, y in zip(a, b))

user_prefs = [0.9, 0.2, 0.8]
movie_a    = [0.8, 0.1, 0.9]
movie_b    = [0.1, 0.9, 0.1]

score_a = dot(user_prefs, movie_a)
score_b = dot(user_prefs, movie_b)
print(f"Dot match Movie A: {score_a:.2f} | Movie B: {score_b:.2f}")""",
      secondaryLanguage = DsCodeLanguage.R,
      secondaryCode = """u <- c(0.9, 0.2, 0.8)
m <- c(0.8, 0.1, 0.9)
cat("Dot product:", sum(u * m), "\n")""",
      expectedInput = "User preference vector [0.9, 0.2, 0.8] vs two movie embeddings",
      expectedOutput = "Dot match Movie A: 1.46 | Movie B: 0.35",
      stepByStepExplanation = listOf(
        DsLineExplanation("dot(a, b)", "Multiplies element pairs (`0.9*0.8 + 0.2*0.1 + 0.8*0.9 = 1.46`)."),
        DsLineExplanation("score_a vs score_b", "Higher dot alignment identifies Movie A as the stronger match.")
      ),
      realWorldApplications = listOf(
        "Vector similarity search in RAG / Semantic search engines.",
        "Deep learning matrix multiplications accelerated on GPUs/TPUs."
      ),
      advantages = listOf("Vectorized matrix operations execute 50-500x faster than nested Python `for` loops."),
      disadvantages = listOf("Mismatched inner matrix dimensions `(m x n) * (k x p)` when `n != k` raise Shape errors."),
      importantPoints = listOf(
        "To multiply matrix A `(m x n)` by B `(p x q)`, inner dimensions `n` and `p` MUST match, producing `(m x q)`."
      ),
      practiceQuestions = listOf(
        "Compute the dot product of `[2, -1, 4]` and `[3, 5, 1]` by hand.",
        "If Matrix X is `(500, 12)` and weight vector W is `(12, 1)`, what is the shape of `X @ W`?"
      ),
      mcq = DsLessonMcq(
        question = "If Matrix A has shape `(100, 8)` and Matrix B has shape `(8, 3)`, what is the shape of `A @ B`?",
        options = listOf("(8, 8)", "(100, 3)", "(100, 8)", "Multiplication is invalid"),
        correctIndex = 1,
        explanation = "Inner dimensions match (`8 == 8`), leaving outer dimensions `(100, 3)`."
      )
    )
  )
}
