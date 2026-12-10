package com.example.data

import com.example.model.MLClassificationItem
import com.example.model.MLLesson
import com.example.model.MLLessonInterviewQa
import com.example.model.MLLessonMcq
import com.example.model.MLLevel
import com.example.model.MLLineExplanation
import com.example.model.MLModule

object MLLessonsPart5Data {

  val lessons: List<MLLesson> = listOf(
    // ==================== MODULE 6: DATA PREPROCESSING (Part 2: Topics 48-53) ====================
    MLLesson(
      id = "ml_t_48", number = 48, module = MLModule.MODULE_6, level = MLLevel.INTERMEDIATE,
      topicName = "Data Encoding",
      introduction = "Machine Learning models perform matrix multiplication and distance math on numbers—they cannot directly multiply text categories like `'Red'`, `'Pune'`, or `'Bachelor'`. Data Encoding converts categories cleanly into numbers.",
      definition = "Data Encoding is the preprocessing technique of converting categorical text/object features into numerical representations suitable for ML algorithms without injecting false mathematical ordering.",
      detailedExplanation = "Choosing the right encoder depends on whether categories have an inherent rank. Ordinal features (`'Low' < 'Medium' < 'High'`) map naturally to integers `0, 1, 2` via `OrdinalEncoder`. Nominal unordered features (`'Red'`, `'Green'`, `'Blue'`) should use `OneHotEncoder` (creating binary 0/1 indicator columns) so linear/distance models don't wrongly assume `Blue > Red` or `Red + Blue = 2 * Green`.",
      importantConcepts = listOf(
        "Label Encoding: Assigns integer IDs `0..K-1` (use for target `y`, or tree splits).",
        "Ordinal Encoding: Preserves explicit rank order (`Low=0, Med=1, High=2`).",
        "One-Hot Encoding (`drop_first=True` / `OneHotEncoder`): Binary dummy columns for nominal classes."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("One-Hot Encoding", "Creates separate 0/1 column per category; prevents artificial rank assumptions."),
        MLClassificationItem("Ordinal / Label Encoding", "Maps each category to a single integer index."),
        MLClassificationItem("Target / Frequency Encoding", "Replaces high-cardinality categories (e.g., 500 ZIP codes) with category frequency or smoothed target mean computed strictly inside Train folds.")
      ),
      syntax = """from sklearn.preprocessing import OneHotEncoder, OrdinalEncoder
ohe = OneHotEncoder(sparse_output=False, handle_unknown="ignore")""",
      exampleSummary = "Convert unordered city labels into One-Hot binary vectors and ordered grades into Ordinal integers in Python.",
      workingProgram = """cities = ["Pune", "Delhi", "Pune", "Mumbai"]
unique_cities = sorted(set(cities))  # ['Delhi', 'Mumbai', 'Pune']

one_hot = []
for city in cities:
    row = [1 if city == c else 0 for c in unique_cities]
    one_hot.append(row)

grade_map = {"Low": 0, "Medium": 1, "High": 2}
grades = ["Low", "High", "Medium"]
ordinal = [grade_map[g] for g in grades]

print("Columns:", unique_cities)
print("One-Hot matrix:", one_hot)
print("Ordinal grades:", ordinal)""",
      sampleInput = "cities=['Pune', 'Delhi', 'Pune', 'Mumbai'], grades=['Low', 'High', 'Medium']",
      expectedOutput = """Columns: ['Delhi', 'Mumbai', 'Pune']
One-Hot matrix: [[0, 0, 1], [1, 0, 0], [0, 0, 1], [0, 1, 0]]
Ordinal grades: [0, 2, 1]""",
      lineByLineExplanation = listOf(
        MLLineExplanation("unique_cities = sorted(set(cities))", "Extracts distinct nominal categories deterministically in alphabetical order."),
        MLLineExplanation("[1 if city == c else 0 ...]", "Produces a binary indicator vector with exactly one `1` per row."),
        MLLineExplanation("grade_map[g]", "Preserves true rank order (`Low=0 < Medium=1 < High=2`) for ordinal data.")
      ),
      realWorldApplications = listOf(
        "Encoding payment method, device OS, and country columns in churn & fraud pipelines"
      ),
      advantages = listOf(
        "Allows linear, neural, and tree estimators to consume categorical attributes cleanly"
      ),
      disadvantages = listOf(
        "One-Hot Encoding explodes column dimensionality (`curse of dimensionality`) on columns with thousands of unique IDs"
      ),
      importantPoints = listOf(
        "Always pass `handle_unknown='ignore'` in Scikit-learn `OneHotEncoder` so unseen test categories don't crash production.",
        "For Linear Regression with intercept, drop one redundant dummy column (`drop='first'`) to avoid multicollinearity (Dummy Variable Trap)."
      ),
      practicePrograms = listOf(
        "Implement Frequency Encoding on `['A', 'B', 'A', 'C', 'A', 'B']` mapping each letter to its count."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What is the Dummy Variable Trap?",
          "When all K One-Hot columns sum to 1 (`x1 + x2 + ... + xK = 1`), exact linear dependence arises with the intercept term, making matrix inversion unstable in unregularized linear regression. Dropping 1 column (`drop='first'`) solves it."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which encoding is safest for an unordered nominal feature like `Country = ['India', 'Japan', 'Brazil']` fed into Logistic Regression?",
          listOf("Label Encoding (0, 1, 2)", "One-Hot Encoding", "Min-Max Scaling", "Mean Imputation"),
          1,
          "One-Hot Encoding avoids implying `Brazil < India < Japan` or meaningless arithmetic between integers."
        )
      )
    ),
    MLLesson(
      id = "ml_t_49", number = 49, module = MLModule.MODULE_6, level = MLLevel.INTERMEDIATE,
      topicName = "Feature Scaling",
      introduction = "Suppose a dataset has `age` (20–60) and `annual_salary` (300,000–2,000,000). Without Feature Scaling, distance calculations and gradient steps become completely dominated by salary digits.",
      definition = "Feature Scaling brings numerical features onto comparable numerical ranges so no single large-magnitude feature overpowers distance metrics or slows gradient descent convergence.",
      detailedExplanation = "Distance-based models (KNN, K-Means, RBF SVM) compute Euclidean distance `sqrt(dx1^2 + dx2^2)`. A difference of 10,000 in salary squares to 100,000,000 while a huge 20-year age difference squares to only 400! Meanwhile, Gradient Descent oscillates down elongated loss valleys on unscaled features, whereas scaled contours form circles allowing fast direct convergence.",
      importantConcepts = listOf(
        "Algorithms Requiring Scaling: KNN, K-Means, SVM, PCA, Logistic/Linear Regression with regularization, Neural Networks.",
        "Algorithms Invariant to Scaling: Decision Trees, Random Forest, XGBoost, LightGBM (they only compare single-feature thresholds).",
        "Leakage Rule: Always `.fit(X_train)` and `.transform(X_test)` separately!"
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Min-Max Normalization", "Bounds features strictly to [0, 1]."),
        MLClassificationItem("Z-Score Standardization", "Centers mean at 0 with standard deviation 1."),
        MLClassificationItem("RobustScaler", "Uses Median and IQR (`Q3 - Q1`); ideal when extreme outliers exist.")
      ),
      syntax = """from sklearn.preprocessing import StandardScaler
scaler = StandardScaler()
X_train_scaled = scaler.fit_transform(X_train)
X_test_scaled = scaler.transform(X_test)""",
      exampleSummary = "Demonstrate how salary completely dominates unscaled Euclidean distance between two customers until scaling is applied.",
      workingProgram = """import math

# Customer features: [Age, Salary]
p1 = [25, 40000]
p2 = [55, 40200]  # Very different age (+30 yrs), tiny salary diff (+200)

raw_dist = math.hypot(p2[0] - p1[0], p2[1] - p1[1])
age_contrib_pct = ((p2[0] - p1[0]) ** 2 / (raw_dist ** 2)) * 100

# Scaled using ranges: Age range = 40, Salary range = 100000
scaled_d_age = (p2[0] - p1[0]) / 40.0
scaled_d_sal = (p2[1] - p1[1]) / 100000.0
scaled_dist = math.hypot(scaled_d_age, scaled_d_sal)

print(f"Unscaled distance: {raw_dist:.2f} (Age weight: {age_contrib_pct:.2f}%)")
print(f"Scaled distance  : {scaled_dist:.4f} (d_age={scaled_d_age}, d_sal={scaled_d_sal})")""",
      sampleInput = "p1=[25, 40000], p2=[55, 40200]",
      expectedOutput = """Unscaled distance: 202.24 (Age weight: 2.20%)
Scaled distance  : 0.7500 (d_age=0.75, d_sal=0.002)""",
      lineByLineExplanation = listOf(
        MLLineExplanation("raw_dist = math.hypot(...)", "Shows tiny 200 salary change eclipsing a 30-year age difference (Age contributes just 2.2%)."),
        MLLineExplanation("scaled_d_age = 30 / 40.0", "Restores balanced contribution where the big age difference drives distance (0.75).")
      ),
      realWorldApplications = listOf(
        "Combining sensor telemetry (Volts `0..5` with RPM `500..8000`) for SVM fault detection"
      ),
      advantages = listOf(
        "Speeds up Gradient Descent convergence and puts KNN/SVM features on equal footing"
      ),
      disadvantages = listOf(
        "Adds slight inverse-transform step when interpreting linear coefficients in original units"
      ),
      importantPoints = listOf(
        "Never scale target `y` in classification (`0/1`), and remember you don't need to scale features for tree ensembles.",
        "Always check outliers before picking MinMaxScaler vs RobustScaler."
      ),
      practicePrograms = listOf(
        "Compute Robust scaling `(x - median) / IQR` for `[10, 12, 14, 16, 100]`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Which ML algorithms do NOT require Feature Scaling and why?",
          "Tree-based models (Decision Trees, Random Forests, XGBoost) split one feature at a time using rank thresholds (`x <= t`), which never change under monotonic positive rescaling."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which family of algorithms is naturally invariant to Feature Scaling?",
          listOf("K-Nearest Neighbors (KNN)", "Support Vector Machines (SVM)", "Random Forest & Decision Trees", "K-Means Clustering"),
          2,
          "Tree splits depend only on relative feature ordering, not absolute units or scales."
        )
      )
    ),
    MLLesson(
      id = "ml_t_50", number = 50, module = MLModule.MODULE_6, level = MLLevel.INTERMEDIATE,
      topicName = "Normalization",
      introduction = "When neural networks ingest pixel brightness `[0..255]` or bounded bounded inputs are required, Normalization compresses values neatly into `[0, 1]`.",
      definition = "Normalization (Min-Max Scaling) rescales each feature linearly into a fixed bounded interval, typically `[0, 1]`, using `x_norm = (x - x_min) / (x_max - x_min)`.",
      detailedExplanation = "Normalization preserves zero-to-one interpretability and maintains relative spacing within non-negative bounds. In Computer Vision, dividing image pixels by `255.0` normalizes inputs into `[0, 1]`. Note that a single massive outlier raises `x_max`, squeezing all normal points into a narrow sliver near `0`.",
      importantConcepts = listOf(
        "Formula: `x' = (x - min) / (max - min)`.",
        "Custom range `[a, b]`: `a + x' * (b - a)`.",
        "Sensitive to extreme outliers because `min` and `max` shift easily."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Min-Max `[0, 1]`", "Default `MinMaxScaler(feature_range=(0, 1))`."),
        MLClassificationItem("Unit Vector Normalization (`L2` Norm)", "Scales each sample row vector to unit length 1 (`Normalizer()`), common in NLP TF-IDF and cosine similarity.")
      ),
      syntax = """from sklearn.preprocessing import MinMaxScaler
scaler = MinMaxScaler(feature_range=(0, 1))
X_train_norm = scaler.fit_transform(X_train)""",
      exampleSummary = "Normalize test feature values using min and max learned strictly from training observations.",
      workingProgram = """train_vals = [10.0, 20.0, 30.0, 50.0]
test_vals = [15.0, 40.0]

x_min = min(train_vals)
x_max = max(train_vals)
span = x_max - x_min

train_norm = [round((x - x_min) / span, 4) for x in train_vals]
test_norm = [round((x - x_min) / span, 4) for x in test_vals]

print(f"Train min={x_min}, max={x_max}")
print("Normalized train:", train_norm)
print("Normalized test :", test_norm)""",
      sampleInput = "train=[10, 20, 30, 50], test=[15, 40]",
      expectedOutput = """Train min=10.0, max=50.0
Normalized train: [0.0, 0.25, 0.5, 1.0]
Normalized test : [0.125, 0.75]""",
      lineByLineExplanation = listOf(
        MLLineExplanation("span = x_max - x_min", "Computes width of training feature range: 50.0 - 10.0 = 40.0."),
        MLLineExplanation("(x - x_min) / span", "Maps min -> 0.0, max -> 1.0, and test value 40 -> (40-10)/40 = 0.75.")
      ),
      realWorldApplications = listOf(
        "Normalizing RGB pixels `0..255 -> 0.0..1.0` for CNN image classifiers"
      ),
      advantages = listOf(
        "Guarantees strict bounded range `[0, 1]` and preserves exact zeros for sparse data if `min == 0`"
      ),
      disadvantages = listOf(
        "Distorted heavily by outliers—a single value 100x larger compresses normal data near zero"
      ),
      importantPoints = listOf(
        "Unseen test samples larger than `x_max` can legally output values > 1.0 under fitted `MinMaxScaler`.",
        "Use `MinMaxScaler` for bounded/uniform data & neural inputs; prefer `StandardScaler` when outliers exist."
      ),
      practicePrograms = listOf(
        "Rescale `[10, 20, 30, 50]` into `[-1.0, 1.0]` range using `2 * x_norm - 1`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What happens to Min-Max Normalization if a test sample exceeds the training maximum?",
          "Because `x_min` and `x_max` are frozen from `X_train`, a larger test value produces a normalized number slightly above `1.0`. You never refit on test data!"
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What is the Min-Max normalized value of `25` for a column whose training min is `10` and max is `60`?",
          listOf("0.25", "0.30", "0.40", "0.50"),
          1,
          "(25 - 10) / (60 - 10) = 15 / 50 = 0.30."
        )
      )
    ),
    MLLesson(
      id = "ml_t_51", number = 51, module = MLModule.MODULE_6, level = MLLevel.INTERMEDIATE,
      topicName = "Standardization",
      introduction = "In Classical ML (Logistic Regression, SVM, Ridge, Lasso, PCA), Z-score Standardization is the default workhorse scaler because it handles outliers far better than Min-Max.",
      definition = "Standardization (Z-Score Scaling) centers a feature to zero mean and scales it to unit variance using `z = (x - mean) / std`.",
      detailedExplanation = "Standardization subtracts the training mean (`mu`) and divides by the training standard deviation (`sigma`). Values above the mean become positive, values below become negative, and ~95% of normally distributed points fall in `[-2, +2]`. Unlike Min-Max, standardization does not squeeze normal observations into `[0, 0.01]` if a single extreme outlier exists.",
      importantConcepts = listOf(
        "Formula: `z = (x - mu) / sigma`.",
        "Resulting stats on Train set: `mean(z) == 0.0`, `std(z) == 1.0`.",
        "Required before PCA and L1/L2 Regularized Regression so penalties treat all coefficients fairly."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Population Z-Score (`StandardScaler`)", "Divides by population std (`ddof=0`), which Scikit-learn `StandardScaler` uses."),
        MLClassificationItem("Sample Z-Score (`ddof=1`)", "Used in small-sample statistical hypothesis testing.")
      ),
      syntax = """from sklearn.preprocessing import StandardScaler
scaler = StandardScaler()
X_train_z = scaler.fit_transform(X_train)
X_test_z = scaler.transform(X_test)""",
      exampleSummary = "Fit `mean` and `std` on training scores and compute standardized Z-scores for both train and test values.",
      workingProgram = """import math

train = [10.0, 20.0, 30.0]
test = [15.0, 40.0]

mu = sum(train) / len(train)
var = sum((x - mu) ** 2 for x in train) / len(train)  # ddof=0 like sklearn StandardScaler
sigma = math.sqrt(var)

train_z = [round((x - mu) / sigma, 4) for x in train]
test_z = [round((x - mu) / sigma, 4) for x in test]

print(f"mu={mu}, sigma={sigma:.4f}")
print("Train Z:", train_z)
print("Test Z :", test_z)""",
      sampleInput = "train=[10, 20, 30], test=[15, 40]",
      expectedOutput = """mu=20.0, sigma=8.1650
Train Z: [-1.2247, 0.0, 1.2247]
Test Z : [-0.6124, 2.4495]""",
      lineByLineExplanation = listOf(
        MLLineExplanation("mu = sum(train) / len(train)", "Learns training center = 20.0."),
        MLLineExplanation("sigma = math.sqrt(var)", "Learns population std = sqrt(66.6667) = 8.1650."),
        MLLineExplanation("(x - mu) / sigma", "Maps 20 -> 0.0 and 40 -> +2.4495 standard deviations above mean.")
      ),
      realWorldApplications = listOf(
        "Preprocessing tabular features prior to SVM, PCA, Ridge/Lasso, and Logistic Regression"
      ),
      advantages = listOf(
        "Unbounded range preserves outlier visibility while keeping bulk data around `[-2, 2]`"
      ),
      disadvantages = listOf(
        "Sparse inputs lose their exact zeros (`with_mean=False` needed for sparse TF-IDF matrices)"
      ),
      importantPoints = listOf(
        "Distinguish Standardization (`(x - mean)/std`, unbounded, mean=0, std=1) from Normalization (`(x - min)/(max - min)`, `[0, 1]`).",
        "Check `sigma == 0` for constant features before dividing."
      ),
      practicePrograms = listOf(
        "Standardize `[50, 60, 70, 80, 90]` and verify that the standardized values sum to `0.0`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Normalization vs Standardization: When should you choose each?",
          "Choose Normalization (`MinMaxScaler`) when bounds `[0, 1]` are required (pixel values, sigmoid outputs) or data has no extreme outliers; choose Standardization (`StandardScaler`) for algorithms assuming zero-centered variance (PCA, SVM, Ridge/Lasso, Logistic Regression) or when outliers exist."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "After applying `StandardScaler` to a training column, what are its new mean and standard deviation?",
          listOf("Mean = 0.5, Std = 0.5", "Mean = 0, Std = 1", "Mean = 1, Std = 0", "Min = 0, Max = 1"),
          1,
          "Z-score standardization centers data at mean = 0 and scales variance/std to 1."
        )
      )
    ),
    MLLesson(
      id = "ml_t_52", number = 52, module = MLModule.MODULE_6, level = MLLevel.INTERMEDIATE,
      topicName = "Train-Test Split",
      introduction = "A student who memorizes exact homework answers gets 100% on homework and fails the final exam. Train-Test Split tests your model on questions it has never seen.",
      definition = "Train-Test Split partitions a labeled dataset into disjoint subsets: a Training set to fit model parameters and a held-out Testing set to measure unbiased generalization performance.",
      detailedExplanation = "Common split ratios are `80/20` (large data `70/30` or `90/10` on millions of rows). Always shuffle before splitting ordered tables, pass `random_state=42` for reproducibility, and use `stratify=y` in imbalanced classification so rare classes appear in matching proportions in both splits.",
      importantConcepts = listOf(
        "Holdout Split: `X_train, X_test, y_train, y_test = train_test_split(X, y, test_size=0.2, random_state=42)`.",
        "Stratification (`stratify=y`): Preserves identical class percentages in train and test.",
        "Time-Series Rule: NEVER shuffle time series randomly—split chronologically (past = train, future = test)!"
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Random Split", "Shuffles rows uniformly; default for independent regression data."),
        MLClassificationItem("Stratified Split", "Maintains class ratio across splits; mandatory for imbalanced classification."),
        MLClassificationItem("Chronological / Group Split", "Prevents future leakage in time series or same-patient leakage across splits.")
      ),
      syntax = """from sklearn.model_selection import train_test_split
X_tr, X_te, y_tr, y_te = train_test_split(
    X, y, test_size=0.2, stratify=y, random_state=42
)""",
      exampleSummary = "Perform a reproducible stratified split on imbalanced binary labels `[0, 1]` and verify class ratios.",
      workingProgram = """import random

data = [(i, 1 if i >= 8 else 0) for i in range(10)]  # 8 zeros, 2 ones (20% positive)
zeros = [row for row in data if row[1] == 0]
ones = [row for row in data if row[1] == 1]

rng = random.Random(42)
rng.shuffle(zeros)
rng.shuffle(ones)

test = zeros[:2] + ones[:1]   # wait: 2 zeros? 20% of 8 ~ 2? Actually 8*0.25=2, wait 3/10=30%, let's use 10 samples or 20%!
# Wait let's use 20 samples so exact 80/20 stratified split is cleanly 16 train / 4 test!
data20 = [(i, 1 if i >= 15 else 0) for i in range(20)]  # 15 zeros (75%), 5 ones (25%)
z20 = [r for r in data20 if r[1] == 0]
o20 = [r for r in data20 if r[1] == 1]
rng2 = random.Random(42)
rng2.shuffle(z20)
rng2.shuffle(o20)

test_set = z20[:3] + o20[:1]    # 3 zeros, 1 one = 4 items (25% positive!)
train_set = z20[3:] + o20[1:]   # 12 zeros, 4 ones = 16 items (25% positive!)

print(f"Train size: {len(train_set)}, positives: {sum(y for _, y in train_set)}/{len(train_set)}")
print(f"Test  size: {len(test_set)}, positives: {sum(y for _, y in test_set)}/{len(test_set)}")""",
      sampleInput = "20 samples (15 zeros, 5 ones -> 25% positive class)",
      expectedOutput = """Train size: 16, positives: 4/16
Test  size: 4, positives: 1/4""",
      lineByLineExplanation = listOf(
        MLLineExplanation("random.Random(42)", "Fixes RNG seed so train/test memberships match identically every run."),
        MLLineExplanation("z20[:3] + o20[:1]", "Draws 20% from each class separately, preserving the exact 25% positive rate in both Train and Test.")
      ),
      realWorldApplications = listOf(
        "Evaluating medical cancer classifiers where only 5% of scans are positive"
      ),
      advantages = listOf(
        "Simple, fast unbiased estimate of generalization accuracy on unseen data"
      ),
      disadvantages = listOf(
        "On tiny datasets (< 500 rows), a single random split can have noisy variance—use K-Fold Cross-Validation"
      ),
      importantPoints = listOf(
        "Touch the test set ONLY at final evaluation—use Train/Validation (or CV) while tuning hyperparameters.",
        "For grouped entities (multiple rows per hospital patient), use `GroupShuffleSplit` so one patient doesn't appear in both Train and Test."
      ),
      practicePrograms = listOf(
        "Write a chronological 80/20 split without shuffling for daily stock prices `[100..109]`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "When should you NOT use random `train_test_split`?",
          "(1) Time-series forecasting (random shuffle leaks future trends into training), and (2) Grouped data like multiple photos of the same person (must group-split by `person_id`)."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What does `stratify=y` guarantee inside `train_test_split(X, y, test_size=0.2, stratify=y)`?",
          listOf("Removes duplicate rows", "Keeps identical class proportions in train and test sets", "Scales features to [0, 1]", "Fills NaN values"),
          1,
          "Stratification preserves the target class distribution across both training and testing splits."
        )
      )
    ),
    MLLesson(
      id = "ml_t_53", number = 53, module = MLModule.MODULE_6, level = MLLevel.INTERMEDIATE,
      topicName = "Exploratory Data Analysis",
      introduction = "Jumping straight into `model.fit()` without looking at your data first is flying blind. Exploratory Data Analysis (EDA) reveals hidden traps—imbalance, outliers, leaks, and missing codes—before training begins.",
      definition = "Exploratory Data Analysis (EDA) is the investigative phase of summarizing a dataset's distributions, missingness, correlations, outliers, and target relationships using descriptive statistics and plots.",
      detailedExplanation = "A structured EDA checklist examines: (1) Shape & dtypes (`df.shape`, `df.info()`), (2) Target distribution (`value_counts(normalize=True)`), (3) Univariate stats (`describe()`, histograms, IQR outlier check), (4) Missing pattern (`isna().sum()`), and (5) Bivariate relationships (`corr()`, group means, scatterplots). Always do deep EDA primarily on the training split!",
      importantConcepts = listOf(
        "Univariate Analysis: Single-column mean, median, skewness, IQR.",
        "Bivariate / Multivariate Analysis: Feature vs Target correlations & scatterplots.",
        "IQR Outlier Rule: Values outside `[Q1 - 1.5 * IQR, Q3 + 1.5 * IQR]`."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Non-Graphical EDA", "Summary tables, quartiles, correlation coefficients, null counts."),
        MLClassificationItem("Graphical EDA", "Histograms, boxplots, pairplots, correlation heatmaps.")
      ),
      syntax = """print(df.shape, df.isna().sum())
print(df.describe().T)
print(df["target"].value_counts(normalize=True))""",
      exampleSummary = "Run an automated pure-Python EDA summary computing count, nulls, min, median, max, and IQR outlier boundaries.",
      workingProgram = """scores = [45, 52, 55, 58, 60, 62, 65, 99]  # sorted 8 scores
n = len(scores)
q1 = (scores[1] + scores[2]) / 2   # 53.5
q3 = (scores[5] + scores[6]) / 2   # 63.5
iqr = q3 - q1
upper_fence = q3 + 1.5 * iqr
outliers = [x for x in scores if x > upper_fence]

print(f"Count={n}, Min={min(scores)}, Max={max(scores)}")
print(f"Q1={q1}, Q3={q3}, IQR={iqr}, UpperFence={upper_fence}")
print("Detected high outliers:", outliers)""",
      sampleInput = "Sorted scores = [45, 52, 55, 58, 60, 62, 65, 99]",
      expectedOutput = """Count=8, Min=45, Max=99
Q1=53.5, Q3=63.5, IQR=10.0, UpperFence=78.5
Detected high outliers: [99]""",
      lineByLineExplanation = listOf(
        MLLineExplanation("iqr = q3 - q1", "Computes Interquartile Range = 63.5 - 53.5 = 10.0."),
        MLLineExplanation("upper_fence = q3 + 1.5 * iqr", "Establishes Tukey boxplot upper bound = 78.5, flagging 99 as an outlier.")
      ),
      realWorldApplications = listOf(
        "Discovering sentinel error codes like `age = 999` or `-1` hiding as valid integers in hospital datasets"
      ),
      advantages = listOf(
        "Catches data leaks, unit mismatches, and severe class imbalance before wasting GPU hours"
      ),
      disadvantages = listOf(
        "Manual charting becomes tedious on datasets with 500+ columns (use automated profiling reports)"
      ),
      importantPoints = listOf(
        "Compare Mean vs Median: if `Mean >> Median`, the column is right-skewed and may benefit from `log1p`.",
        "Check target correlation + domain plausibility together—correlation never guarantees causation."
      ),
      practicePrograms = listOf(
        "Compute the lower outlier fence `Q1 - 1.5 * IQR` on `[12, 48, 50, 52, 55, 58, 60, 64]`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "How do you detect Outliers numerically during EDA?",
          "Using either the IQR rule (`< Q1 - 1.5*IQR` or `> Q3 + 1.5*IQR`) for skewed data, or Z-score (`|z| > 3`) for roughly bell-shaped Gaussian data."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Using Tukey's IQR outlier rule with Q1 = 20 and Q3 = 40, above what upper threshold is a value flagged as an outlier?",
          listOf("50", "60", "70", "80"),
          2,
          "IQR = 40 - 20 = 20. Upper fence = Q3 + 1.5 * IQR = 40 + 30 = 70."
        )
      )
    ),

    // ==================== MODULE 7: SUPERVISED LEARNING (Part 1: Topics 54-58) ====================
    MLLesson(
      id = "ml_t_54", number = 54, module = MLModule.MODULE_7, level = MLLevel.INTERMEDIATE,
      topicName = "Linear Regression",
      introduction = "Simple Linear Regression is the foundational predictive algorithm of Supervised Learning—fitting a straight line through data points to predict continuous outcomes.",
      definition = "Linear Regression models a continuous target `y` as a linear function of an input feature `x`: `y_hat = w * x + b`, learning slope `w` and intercept `b` by minimizing Mean Squared Error (Ordinary Least Squares).",
      detailedExplanation = "Ordinary Least Squares (OLS) finds exact closed-form parameters where sum of squared vertical errors `(y_i - (w*x_i + b))^2` is minimized: `w = sum((x_i - x_bar)*(y_i - y_bar)) / sum((x_i - x_bar)^2)` and `b = y_bar - w * x_bar`. It is fast, convex (unique global optimum), and directly interpretable (`w` is change in `y` per +1 unit of `x`).",
      importantConcepts = listOf(
        "Equation: `y_hat = w * x + b` (`coef_` and `intercept_` in Scikit-learn).",
        "Loss Function: Mean Squared Error (MSE).",
        "Key Assumptions: Linearity, independent errors, homoscedasticity (constant residual variance)."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Simple Linear Regression", "Predicts `y` using one single feature `x`."),
        MLClassificationItem("Ridge / Lasso Regression", "Adds L2 (`w^2`) or L1 (`|w|`) penalty to prevent large noisy weights.")
      ),
      syntax = """from sklearn.linear_model import LinearRegression
model = LinearRegression().fit(X_train, y_train)
print(model.coef_, model.intercept_)""",
      exampleSummary = "Fit Ordinary Least Squares Simple Linear Regression from scratch and predict exam score for 6 study hours.",
      workingProgram = """hours = [1, 2, 3, 4, 5]
scores = [52, 58, 65, 70, 75]

x_mean = sum(hours) / len(hours)
y_mean = sum(scores) / len(scores)

num = sum((x - x_mean) * (y - y_mean) for x, y in zip(hours, scores))
den = sum((x - x_mean) ** 2 for x in hours)

w = num / den
b = y_mean - w * x_mean
pred_6 = w * 6 + b

print(f"Slope (w): {w:.2f}, Intercept (b): {b:.2f}")
print(f"Predicted score for 6 hours: {pred_6:.1f}")""",
      sampleInput = "hours=[1,2,3,4,5], scores=[52,58,65,70,75]",
      expectedOutput = """Slope (w): 5.80, Intercept (b): 46.60
Predicted score for 6 hours: 81.4""",
      lineByLineExplanation = listOf(
        MLLineExplanation("w = num / den", "Computes Cov(X, y) / Var(X) = 58 / 10 = 5.80 marks per extra hour."),
        MLLineExplanation("b = y_mean - w * x_mean", "Finds intercept 64 - 5.8 * 3 = 46.60 so the best-fit line passes through (x_mean, y_mean)."),
        MLLineExplanation("pred_6 = w * 6 + b", "Predicts 5.8 * 6 + 46.6 = 81.4 for x = 6.")
      ),
      realWorldApplications = listOf(
        "Forecasting advertising ROI vs spend, salary progression vs years of experience"
      ),
      advantages = listOf(
        "Instant training, mathematically interpretable slopes, and zero hyperparameter tuning needed"
      ),
      disadvantages = listOf(
        "Underfits curved/non-linear patterns and pulls sharply toward extreme outliers because MSE squares large errors"
      ),
      importantPoints = listOf(
        "Remember: MSE gives zero weight to direction of sign and penalizes large residuals quadratically.",
        "Avoid extrapolating far outside the training feature range (`hours = 50` would wrongly predict 336 marks!)."
      ),
      practicePrograms = listOf(
        "Compute the residuals `[y - (w*x + b)]` and verify that their sum is approximately `0.0`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why does Linear Regression minimize Mean Squared Error instead of Mean Absolute Error by default?",
          "MSE is smooth and strictly convex everywhere, yielding a fast closed-form calculus solution (Normal Equation), whereas MAE (`|y - y_hat|`) is non-differentiable at zero."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "In `y = 5.8 * x + 46.6` predicting marks from study hours `x`, what does `5.8` represent?",
          listOf("Minimum possible marks", "Predicted increase in marks per +1 additional study hour", "Correlation squared", "Standard error"),
          1,
          "The slope weight `w` tells how much `y` changes on average for a one-unit increase in `x`."
        )
      )
    ),
    MLLesson(
      id = "ml_t_55", number = 55, module = MLModule.MODULE_7, level = MLLevel.INTERMEDIATE,
      topicName = "Multiple Linear Regression",
      introduction = "House prices don't depend on square footage alone—bedrooms, city zone, and age all matter together. Multiple Linear Regression combines multiple predictors simultaneously.",
      definition = "Multiple Linear Regression extends linear regression to `p` input features: `y_hat = w_1*x_1 + w_2*x_2 + ... + w_p*x_p + b`, solving `w = (X^T X)^(-1) X^T y` or Gradient Descent.",
      detailedExplanation = "Each coefficient `w_j` captures the partial effect of feature `x_j` while holding all other features constant. When two predictors are strongly correlated (Multicollinearity, e.g. area in sq.ft and area in sq.m), individual weights become unstable (`w_1=+1000, w_2=-999`). Use Variance Inflation Factor (VIF) or Ridge Regression (`alpha * ||w||^2`) to stabilize weights.",
      importantConcepts = listOf(
        "Vector Form: `y_hat = X @ w + b`.",
        "Adjusted R-Squared: Penalizes adding useless noise features (unlike plain R-Squared).",
        "Multicollinearity: High correlation between input features distorts coefficient interpretation."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Unregularized OLS", "`LinearRegression()` minimizing plain sum of squared errors."),
        MLClassificationItem("Regularized Multiple Regression", "Ridge (L2 shrinks weights smoothly), Lasso (L1 zeros weak features), ElasticNet (both).")
      ),
      syntax = """from sklearn.linear_model import Ridge
model = Ridge(alpha=1.0).fit(X_train_scaled, y_train)
pred = model.predict(X_test_scaled)""",
      exampleSummary = "Evaluate Multiple Linear Regression predictions with 3 features `[sqft, rooms, age]` and inspect Adjusted R2.",
      workingProgram = """# Fitted model: price_k = 0.15 * sqft + 12.0 * rooms - 1.5 * age + 40.0
weights = [0.15, 12.0, -1.5]
bias = 40.0

houses = [
    [1200, 3, 5],   # expected: 180 + 36 - 7.5 + 40 = 248.5
    [1800, 4, 2]    # expected: 270 + 48 - 3.0 + 40 = 355.0
]

for idx, feat in enumerate(houses, 1):
    y_hat = sum(w * x for w, x in zip(weights, feat)) + bias
    print(f"House {idx} features={feat} -> Predicted Price=${'$'}{y_hat:.1f}k")""",
      sampleInput = "House 1=[1200 sqft, 3 rooms, 5 yrs], House 2=[1800 sqft, 4 rooms, 2 yrs]",
      expectedOutput = """House 1 features=[1200, 3, 5] -> Predicted Price=$248.5k
House 2 features=[1800, 4, 2] -> Predicted Price=$355.0k""",
      lineByLineExplanation = listOf(
        MLLineExplanation("sum(w * x for w, x in zip(...)) + bias", "Computes dot product `w . x + b` across multiple features."),
        MLLineExplanation("- 1.5 * age", "Negative slope reduces predicted price by $1.5k per year of building age, holding size/rooms fixed.")
      ),
      realWorldApplications = listOf(
        "Real estate valuation, SaaS revenue modeling from marketing channels, energy load forecasting"
      ),
      advantages = listOf(
        "Quantifies the unique marginal contribution of every predictor simultaneously"
      ),
      disadvantages = listOf(
        "Degrades under severe multicollinearity unless Ridge/Lasso regularization or feature dropping is applied"
      ),
      importantPoints = listOf(
        "Always check **Adjusted R^2** instead of raw R^2 when adding new features—raw R^2 never decreases even on random noise.",
        "Standardize features first before comparing coefficient magnitudes `|w_j|`."
      ),
      practicePrograms = listOf(
        "Compute Adjusted R^2 given `R2 = 0.85`, `n = 50` samples, `k = 5` features using `1 - (1 - R2) * (n - 1) / (n - k - 1)`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What is the difference between R-Squared and Adjusted R-Squared?",
          "R-Squared always increases or stays flat whenever you add any new column—even pure random noise. Adjusted R-Squared penalizes extra predictors `(k)` so it drops if a new feature doesn't improve fit beyond chance."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which issue occurs when two input features in Multiple Linear Regression are nearly identical copies of each other?",
          listOf("Underfitting", "Multicollinearity", "Class imbalance", "Gradient vanishing"),
          1,
          "Multicollinearity destabilizes weight estimates `(X^T X)^(-1)` when predictor columns are linearly dependent."
        )
      )
    ),
    MLLesson(
      id = "ml_t_56", number = 56, module = MLModule.MODULE_7, level = MLLevel.INTERMEDIATE,
      topicName = "Logistic Regression",
      introduction = "Despite its name, Logistic Regression is a **Classification** algorithm—converting linear scores into calibrated probabilities between 0 and 1.",
      definition = "Logistic Regression models the probability `P(y=1 | x)` by passing a linear combination `z = w . x + b` through the Sigmoid function `sigma(z) = 1 / (1 + e^(-z))` and minimizing Binary Cross-Entropy (Log Loss).",
      detailedExplanation = "If we used Linear Regression for spam detection (`0` or `1`), predictions could overshoot into `1.8` or `-0.4`. Wrapping `z` inside the S-shaped Sigmoid curve squashes any real number smoothly into `(0, 1)`. Predictions `>= 0.5` classify as `1` (or you can shift threshold to `0.3` for high-recall fraud alerts). For 3+ classes, Multinomial Logistic Regression replaces Sigmoid with Softmax.",
      importantConcepts = listOf(
        "Sigmoid Formula: `p = 1 / (1 + exp(-z))` where `z = w . x + b`.",
        "Log-Odds (Logit): `log(p / (1 - p)) = w . x + b`.",
        "Loss Function: Binary Cross-Entropy `-[y*log(p) + (1-y)*log(1-p)]`."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Binary Logistic Regression", "Outputs probability for two mutually exclusive classes (0 or 1)."),
        MLClassificationItem("Multinomial (Softmax) Logistic Regression", "Extends probabilities across K classes summing to 1.0.")
      ),
      syntax = """from sklearn.linear_model import LogisticRegression
clf = LogisticRegression(C=1.0, max_iter=1000).fit(X_train, y_train)
probs = clf.predict_proba(X_test)[:, 1]""",
      exampleSummary = "Evaluate Logistic Regression probability scores and binary decisions using the Sigmoid function.",
      workingProgram = """import math

def sigmoid(z):
    return 1.0 / (1.0 + math.exp(-z))

# Fitted boundary: z = 1.5 * hours - 4.5
for hours in [1, 3, 5]:
    z = 1.5 * hours - 4.5
    prob = sigmoid(z)
    label = 1 if prob >= 0.5 else 0
    print(f"Hours={hours} -> z={z:+.1f}, P(Pass)={prob:.4f}, Pred={label}")""",
      sampleInput = "hours = [1, 3, 5], boundary z = 1.5*hours - 4.5",
      expectedOutput = """Hours=1 -> z=-3.0, P(Pass)=0.0474, Pred=0
Hours=3 -> z=+0.0, P(Pass)=0.5000, Pred=1
Hours=5 -> z=+3.0, P(Pass)=0.9526, Pred=1""",
      lineByLineExplanation = listOf(
        MLLineExplanation("1.0 / (1.0 + math.exp(-z))", "Squashes z in (-inf, +inf) strictly into probability range (0, 1)."),
        MLLineExplanation("z = +0.0 -> P = 0.5000", "The exact decision boundary occurs where z = 0 (`1.5*3 - 4.5 = 0`).")
      ),
      realWorldApplications = listOf(
        "Credit default risk scoring, medical disease odds estimation, click-through rate (CTR) ad prediction"
      ),
      advantages = listOf(
        "Outputs well-calibrated probabilities, trains fast, and yields interpretable log-odds weights"
      ),
      disadvantages = listOf(
        "Assumes a linear decision boundary unless non-linear feature interactions are engineered"
      ),
      importantPoints = listOf(
        "Regularization hyperparameter `C` is the **inverse** of penalty strength (`smaller C = stronger regularization`).",
        "Always scale input features before training Logistic Regression with default L2 penalty."
      ),
      practicePrograms = listOf(
        "Implement Binary Cross-Entropy loss `-(y*math.log(p) + (1-y)*math.log(1-p))` for `y=1, p=0.9526`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why does Logistic Regression use Binary Cross-Entropy instead of MSE as its loss function?",
          "Combining Sigmoid with MSE creates a non-convex wavy surface with flat local minima that stall Gradient Descent, whereas Binary Cross-Entropy makes the optimization strictly convex with steep gradients for confident wrong predictions."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "In Scikit-learn's `LogisticRegression(C=0.01)` vs `C=100`, which applies stronger regularization to reduce overfitting?",
          listOf("C = 100", "C = 0.01", "Both are identical", "C controls tree depth"),
          1,
          "`C = 1 / lambda` in Scikit-learn, so smaller `C` (`0.01`) enforces stronger shrinkage penalty."
        )
      )
    ),
    MLLesson(
      id = "ml_t_57", number = 57, module = MLModule.MODULE_7, level = MLLevel.INTERMEDIATE,
      topicName = "Decision Tree",
      introduction = "Humans make decisions using step-by-step rules: `'Is Fever > 101? -> If yes, check Cough'`. Decision Trees learn those exact rules straight from data.",
      definition = "A Decision Tree is a non-parametric supervised algorithm that recursively partitions data into purer subsets by picking feature thresholds that maximize impurity reduction (Gini Index or Entropy).",
      detailedExplanation = "At every node, CART inspects every feature and threshold, choosing the split that yields the purest child groups. **Gini Impurity** `1 - sum(p_i^2)` reaches `0.0` when a node contains 100% one class and `0.5` for a 50/50 binary split. Without depth limits (`max_depth`, `min_samples_leaf`), trees memorize every noisy outlier and severely overfit.",
      importantConcepts = listOf(
        "Root Node, Internal Decision Nodes, and Terminal Leaf Nodes.",
        "Split Criteria: Gini Impurity (default in sklearn), Entropy / Information Gain, or MSE Variance (regression).",
        "Pruning / Stopping: `max_depth`, `min_samples_split`, `min_samples_leaf`, `ccp_alpha`."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("DecisionTreeClassifier", "Minimizes Gini Impurity or Entropy across class leaves."),
        MLClassificationItem("DecisionTreeRegressor", "Minimizes MSE variance and predicts leaf average value.")
      ),
      syntax = """from sklearn.tree import DecisionTreeClassifier
tree = DecisionTreeClassifier(max_depth=4, min_samples_leaf=5, random_state=42)
tree.fit(X_train, y_train)""",
      exampleSummary = "Compute Gini Impurity before and after splitting a student dataset on `hours >= 5`.",
      workingProgram = """def gini_impurity(labels):
    total = len(labels)
    if total == 0:
        return 0.0
    p1 = sum(labels) / total
    p0 = 1.0 - p1
    return round(1.0 - (p0 ** 2 + p1 ** 2), 4)

# Dataset: [1, 1, 1, 0, 0, 0] -> Left [0, 0, 0], Right [1, 1, 1]
parent = [1, 1, 1, 0, 0, 0]
left_child = [0, 0, 0]    # hours < 5
right_child = [1, 1, 1]   # hours >= 5

g_parent = gini_impurity(parent)
weighted_children = (len(left_child)/6)*gini_impurity(left_child) + (len(right_child)/6)*gini_impurity(right_child)
gain = round(g_parent - weighted_children, 4)

print("Parent Gini      :", g_parent)
print("Child Weighted   :", round(weighted_children, 4))
print("Impurity Gain    :", gain)""",
      sampleInput = "6 samples split cleanly into [0,0,0] and [1,1,1]",
      expectedOutput = """Parent Gini      : 0.5
Child Weighted   : 0.0
Impurity Gain    : 0.5""",
      lineByLineExplanation = listOf(
        MLLineExplanation("1.0 - (p0 ** 2 + p1 ** 2)", "Computes Gini = 0.5 for balanced 50/50 split and 0.0 for pure leaf."),
        MLLineExplanation("g_parent - weighted_children", "Information/Gini gain = 0.5—a perfect split!")
      ),
      realWorldApplications = listOf(
        "Auditable credit underwriting rules and clinical triage flowcharts"
      ),
      advantages = listOf(
        "Easy to visualize (`export_text`), handles non-linear boundaries, and requires zero feature scaling"
      ),
      disadvantages = listOf(
        "Single deep trees have high variance—small training perturbations completely change the top split"
      ),
      importantPoints = listOf(
        "Always constrain `max_depth` or `min_samples_leaf` so the tree cannot memorize single training points.",
        "Trees naturally model non-linear interactions (`AND` conditions along root-to-leaf paths)."
      ),
      practicePrograms = listOf(
        "Compute Gini Impurity for an imbalanced node containing 9 positives and 1 negative."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Gini Impurity vs Entropy: Which should you use in Decision Trees?",
          "Both produce nearly identical trees (~98% agreement), though Gini Impurity (`1 - sum(p^2)`) skips computing logarithms so it runs slightly faster—making it Scikit-learn's default."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What is the Gini Impurity of a completely pure leaf node where all 50 samples belong to Class 1?",
          listOf("0.0", "0.25", "0.5", "1.0"),
          0,
          "When `p1 = 1.0` and `p0 = 0.0`, `Gini = 1 - (1^2 + 0^2) = 0.0`."
        )
      )
    ),
    MLLesson(
      id = "ml_t_58", number = 58, module = MLModule.MODULE_7, level = MLLevel.INTERMEDIATE,
      topicName = "Random Forest",
      introduction = "A single Decision Tree overfits easily. What happens if you train 200 slightly different trees on random subsets and let them vote together? Variance collapses and accuracy soars!",
      definition = "Random Forest is a Bagging ensemble algorithm that builds many independent Decision Trees using Bootstrapped samples and random feature subsets at each split, combining predictions via majority vote (classification) or average (regression).",
      detailedExplanation = "If one super-strong feature exists, plain bagged trees all pick it at the root, making trees correlated. Random Forest solves this via **Feature Subsampling** (`max_features='sqrt'` for classification): each split only sees a random handful of features, forcing diverse trees that cancel each other's errors when averaged. Leftover ~36.8% unused samples per tree provide free **Out-of-Bag (OOB)** validation.",
      importantConcepts = listOf(
        "Bootstrap Aggregation (Bagging): Sampling `N` rows WITH replacement per tree.",
        "Feature Randomness (`max_features`): Decorrelates individual trees.",
        "Feature Importance: Tracks average impurity reduction per column across the forest."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("RandomForestClassifier", "Aggregates class votes (`predict_proba` averages tree class ratios)."),
        MLClassificationItem("RandomForestRegressor", "Averages numeric predictions across all trees.")
      ),
      syntax = """from sklearn.ensemble import RandomForestClassifier
rf = RandomForestClassifier(n_estimators=200, max_depth=8, oob_score=True, random_state=42)
rf.fit(X_train, y_train)""",
      exampleSummary = "Aggregate predictions from 5 diverse decision trees using classification voting and regression averaging.",
      workingProgram = """# 5 individual tree predictions for a single test customer
tree_class_preds = [1, 1, 0, 1, 1]
tree_price_preds = [245.0, 252.0, 240.0, 260.0, 253.0]

votes_for_1 = sum(tree_class_preds)
rf_class = 1 if votes_for_1 > len(tree_class_preds) / 2 else 0
rf_prob = votes_for_1 / len(tree_class_preds)
rf_reg = sum(tree_price_preds) / len(tree_price_preds)

print(f"Classification vote: {votes_for_1}/5 -> Pred={rf_class} (P={rf_prob:.2f})")
print(f"Regression average : ${'$'}{rf_reg:.1f}k")""",
      sampleInput = "5 tree class votes [1,1,0,1,1] and price estimates [245,252,240,260,253]",
      expectedOutput = """Classification vote: 4/5 -> Pred=1 (P=0.80)
Regression average : $250.0k""",
      lineByLineExplanation = listOf(
        MLLineExplanation("votes_for_1 / len(tree_class_preds)", "Majority vote selects Class 1 with 80% ensemble agreement."),
        MLLineExplanation("sum(tree_price_preds) / 5", "Averaging cancels individual tree errors cleanly to $250.0k.")
      ),
      realWorldApplications = listOf(
        "Strong out-of-the-box baseline for tabular fraud detection, healthcare readmission, and churn models"
      ),
      advantages = listOf(
        "Dramatically reduces overfitting compared to single Decision Trees and tolerates noisy features well"
      ),
      disadvantages = listOf(
        "Larger RAM/latency footprint than a single tree and cannot extrapolate regression values outside training min/max"
      ),
      importantPoints = listOf(
        "Increasing `n_estimators` reduces variance smoothly without causing overfitting (though returns diminish).",
        "Use `n_jobs=-1` in Scikit-learn to parallelize tree building across all CPU cores."
      ),
      practicePrograms = listOf(
        "Compute the out-of-bag probability `(1 - 1/N)^N` when `N = 1000` (`(1 - 1/1000)**1000` ~ `0.3677`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "How does Random Forest differ from standard Bagging of Decision Trees?",
          "Plain Bagging only samples rows with replacement. Random Forest adds a second layer of randomness—selecting a random subset of features (`max_features`) at every single split—so dominant features don't make every tree look alike."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Approximately what percentage of training rows are left out of each tree's bootstrap sample and available for Out-Of-Bag (OOB) validation?",
          listOf("10%", "36.8%", "50%", "63.2%"),
          1,
          "As N grows, `(1 - 1/N)^N -> 1/e ≈ 36.8%` of rows are omitted per bootstrap sample."
        )
      )
    )
  )
}
