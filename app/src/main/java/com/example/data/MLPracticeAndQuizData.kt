package com.example.data

import com.example.model.MLLevel
import com.example.model.MLPracticeDifficulty
import com.example.model.MLPracticeProblem
import com.example.model.MLQuizQuestion
import com.example.model.MLTestCase

object MLPracticeAndQuizData {

  val practiceProblems: List<MLPracticeProblem> = listOf(
    MLPracticeProblem(
      id = "ml_prac_01",
      title = "Mean & Median Summary",
      difficulty = MLPracticeDifficulty.EASY,
      topicTag = "Math & Stats",
      problemDescription = "Read space-separated numbers from standard input and print their arithmetic Mean and Median rounded to 2 decimal places as `mean median`.",
      inputFormat = "Space-separated floats or integers on one line.",
      outputFormat = "`<mean> <median>` rounded to 2 decimal places.",
      sampleInput = "10 20 30 40",
      sampleOutput = "25.00 25.00",
      starterCode = """nums = sorted(float(x) for x in input().split())
n = len(nums)
mean = sum(nums) / n
med = nums[n // 2] if n % 2 else (nums[n // 2 - 1] + nums[n // 2]) / 2.0
print(f"{mean:.2f} {med:.2f}")""",
      testCases = listOf(
        MLTestCase("Test 1 (Even length)", "10 20 30 40", "25.00 25.00"),
        MLTestCase("Test 2 (Outlier skew)", "10 20 30 100", "40.00 25.00"),
        MLTestCase("Test 3 (Odd unsorted)", "50 10 30", "30.00 30.00")
      )
    ),
    MLPracticeProblem(
      id = "ml_prac_02",
      title = "Min-Max Feature Normalization",
      difficulty = MLPracticeDifficulty.EASY,
      topicTag = "Preprocessing",
      problemDescription = "Read space-separated numbers and scale each value into `[0.0, 1.0]` using `(x - min) / (max - min)`. Print values space-separated to 2 decimal places (print `0.00` if all inputs are equal).",
      inputFormat = "Space-separated floats.",
      outputFormat = "Space-separated normalized values formatted to 2 decimal places.",
      sampleInput = "10 20 30 50",
      sampleOutput = "0.00 0.25 0.50 1.00",
      starterCode = """vals = [float(x) for x in input().split()]
lo, hi = min(vals), max(vals)
span = hi - lo
res = ["0.00" if span == 0 else f"{(v - lo) / span:.2f}" for v in vals]
print(" ".join(res))""",
      testCases = listOf(
        MLTestCase("Test 1 (Standard)", "10 20 30 50", "0.00 0.25 0.50 1.00"),
        MLTestCase("Test 2 (Negatives)", "-10 0 10", "0.00 0.50 1.00"),
        MLTestCase("Test 3 (Constant zero span)", "5 5 5", "0.00 0.00 0.00")
      )
    ),
    MLPracticeProblem(
      id = "ml_prac_03",
      title = "Vector Dot Product + Bias",
      difficulty = MLPracticeDifficulty.EASY,
      topicTag = "Linear Algebra",
      problemDescription = "Read integer dimension N, followed by N weights, N features, and scalar bias b. Print `round(w.x + b, 2)`.",
      inputFormat = "Line 1: N\nLine 2: N floats (weights)\nLine 3: N floats (features)\nLine 4: float bias",
      outputFormat = "Single value formatted to 2 decimal places.",
      sampleInput = "3\n0.5 1.0 -0.5\n4 2 6\n1.0",
      sampleOutput = "2.00",
      starterCode = """n = int(input().strip())
w = [float(x) for x in input().split()][:n]
x = [float(x) for x in input().split()][:n]
b = float(input().strip())
out = sum(wi * xi for wi, xi in zip(w, x)) + b
print(f"{out:.2f}")""",
      testCases = listOf(
        MLTestCase("Test 1 (3D vector)", "3\n0.5 1.0 -0.5\n4 2 6\n1.0", "2.00"),
        MLTestCase("Test 2 (2D vector)", "2\n2.0 3.0\n5.0 4.0\n-2.0", "20.00"),
        MLTestCase("Test 3 (Zero weights)", "2\n0 0\n10 20\n3.5", "3.50")
      )
    ),
    MLPracticeProblem(
      id = "ml_prac_04",
      title = "Euclidean Distance Calculator",
      difficulty = MLPracticeDifficulty.EASY,
      topicTag = "KNN & Clustering",
      problemDescription = "Given two lines of equal-length space-separated floats representing vectors P and Q, print their Euclidean distance rounded to 4 decimal places.",
      inputFormat = "Line 1: vector P\nLine 2: vector Q",
      outputFormat = "Single float rounded to 4 decimal places.",
      sampleInput = "1 2\n4 6",
      sampleOutput = "5.0000",
      starterCode = """import math
p = [float(v) for v in input().split()]
q = [float(v) for v in input().split()]
dist = math.sqrt(sum((a - b) ** 2 for a, b in zip(p, q)))
print(f"{dist:.4f}")""",
      testCases = listOf(
        MLTestCase("Test 1 (3-4-5 triangle)", "1 2\n4 6", "5.0000"),
        MLTestCase("Test 2 (Identical points)", "3 7 9\n3 7 9", "0.0000"),
        MLTestCase("Test 3 (3D points)", "0 0 0\n1 2 2", "3.0000")
      )
    ),
    MLPracticeProblem(
      id = "ml_prac_05",
      title = "Z-Score Standardization",
      difficulty = MLPracticeDifficulty.MEDIUM,
      topicTag = "Preprocessing",
      problemDescription = "Read space-separated numbers and print population Z-scores `(x - mean) / std` to 2 decimal places (`0.00` if std == 0).",
      inputFormat = "Space-separated floats.",
      outputFormat = "Space-separated standardized scores to 2 decimal places.",
      sampleInput = "10 20 30",
      sampleOutput = "-1.22 0.00 1.22",
      starterCode = """import math
vals = [float(x) for x in input().split()]
mu = sum(vals) / len(vals)
std = math.sqrt(sum((x - mu) ** 2 for x in vals) / len(vals))
out = ["0.00" if std == 0 else f"{(x - mu) / std:.2f}" for x in vals]
print(" ".join(out))""",
      testCases = listOf(
        MLTestCase("Test 1 (Symmetric)", "10 20 30", "-1.22 0.00 1.22"),
        MLTestCase("Test 2 (Pair)", "0 10", "-1.00 1.00"),
        MLTestCase("Test 3 (Constant)", "7 7 7", "0.00 0.00 0.00")
      )
    ),
    MLPracticeProblem(
      id = "ml_prac_06",
      title = "Sigmoid Activation Function",
      difficulty = MLPracticeDifficulty.MEDIUM,
      topicTag = "Logistic Regression & NN",
      problemDescription = "Read logit z from stdin and print `sigmoid(z)` to 4 decimal places followed by predicted binary label (`1` if `>= 0.5` else `0`).",
      inputFormat = "Single float z.",
      outputFormat = "`<prob> <label>`",
      sampleInput = "0.0",
      sampleOutput = "0.5000 1",
      starterCode = """import math
z = float(input().strip())
p = 1.0 / (1.0 + math.exp(-z))
lbl = 1 if p >= 0.5 else 0
print(f"{p:.4f} {lbl}")""",
      testCases = listOf(
        MLTestCase("Test 1 (Origin boundary)", "0.0", "0.5000 1"),
        MLTestCase("Test 2 (Positive)", "3.0", "0.9526 1"),
        MLTestCase("Test 3 (Negative)", "-3.0", "0.0474 0")
      )
    ),
    MLPracticeProblem(
      id = "ml_prac_07",
      title = "Decision Tree Gini Impurity",
      difficulty = MLPracticeDifficulty.MEDIUM,
      topicTag = "Decision Trees",
      problemDescription = "Read binary labels `0` and `1` separated by spaces and print node Gini Impurity `1 - p0^2 - p1^2` rounded to 4 decimal places.",
      inputFormat = "Space-separated 0/1 labels.",
      outputFormat = "Float rounded to 4 decimal places.",
      sampleInput = "1 1 0 0",
      sampleOutput = "0.5000",
      starterCode = """labels = [int(x) for x in input().split()]
p1 = sum(labels) / len(labels)
p0 = 1.0 - p1
gini = 1.0 - (p0 ** 2 + p1 ** 2)
print(f"{gini:.4f}")""",
      testCases = listOf(
        MLTestCase("Test 1 (50/50 Split)", "1 1 0 0", "0.5000"),
        MLTestCase("Test 2 (Pure Leaf)", "1 1 1 1", "0.0000"),
        MLTestCase("Test 3 (3/4 Positive)", "1 1 1 0", "0.3750")
      )
    ),
    MLPracticeProblem(
      id = "ml_prac_08",
      title = "Precision, Recall & F1 Score",
      difficulty = MLPracticeDifficulty.MEDIUM,
      topicTag = "Model Evaluation",
      problemDescription = "Read two lines of equal-length 0/1 predictions (`y_true` then `y_pred`) and print `precision recall f1` to 4 decimal places (using 0.0 when denominator is 0).",
      inputFormat = "Line 1: space-separated y_true\nLine 2: space-separated y_pred",
      outputFormat = "`<precision> <recall> <f1>`",
      sampleInput = "1 0 1 0 1 0\n1 1 1 0 0 0",
      sampleOutput = "0.6667 0.6667 0.6667",
      starterCode = """yt = [int(x) for x in input().split()]
yp = [int(x) for x in input().split()]
tp = sum(a == 1 and b == 1 for a, b in zip(yt, yp))
fp = sum(a == 0 and b == 1 for a, b in zip(yt, yp))
fn = sum(a == 1 and b == 0 for a, b in zip(yt, yp))
prec = tp / (tp + fp) if (tp + fp) else 0.0
rec = tp / (tp + fn) if (tp + fn) else 0.0
f1 = (2 * prec * rec / (prec + rec)) if (prec + rec) else 0.0
print(f"{prec:.4f} {rec:.4f} {f1:.4f}")""",
      testCases = listOf(
        MLTestCase("Test 1 (Balanced error)", "1 0 1 0 1 0\n1 1 1 0 0 0", "0.6667 0.6667 0.6667"),
        MLTestCase("Test 2 (Perfect)", "1 0 1\n1 0 1", "1.0000 1.0000 1.0000"),
        MLTestCase("Test 3 (Zero TP)", "1 1 0\n0 0 1", "0.0000 0.0000 0.0000")
      )
    ),
    MLPracticeProblem(
      id = "ml_prac_09",
      title = "OLS Slope & Intercept Fit",
      difficulty = MLPracticeDifficulty.HARD,
      topicTag = "Linear Regression",
      problemDescription = "Read space-separated X values on line 1 and Y values on line 2, fit Simple Linear Regression, and print `w b` rounded to 2 decimal places.",
      inputFormat = "Line 1: N floats (X)\nLine 2: N floats (Y)",
      outputFormat = "`<slope> <intercept>`",
      sampleInput = "1 2 3 4 5\n52 58 65 70 75",
      sampleOutput = "5.80 46.60",
      starterCode = """xs = [float(v) for v in input().split()]
ys = [float(v) for v in input().split()]
xm, ym = sum(xs) / len(xs), sum(ys) / len(ys)
w = sum((x - xm)*(y - ym) for x, y in zip(xs, ys)) / sum((x - xm)**2 for x in xs)
b = ym - w * xm
print(f"{w:.2f} {b:.2f}")""",
      testCases = listOf(
        MLTestCase("Test 1 (Study Marks)", "1 2 3 4 5\n52 58 65 70 75", "5.80 46.60"),
        MLTestCase("Test 2 (Exact y=2x+1)", "0 1 2 3\n1 3 5 7", "2.00 1.00"),
        MLTestCase("Test 3 (Negative slope)", "1 2 3\n10 7 4", "-3.00 13.00")
      )
    ),
    MLPracticeProblem(
      id = "ml_prac_10",
      title = "Regression MSE, RMSE & MAE",
      difficulty = MLPracticeDifficulty.HARD,
      topicTag = "Regression Evaluation",
      problemDescription = "Read `y_true` and `y_pred` on two lines and print `MSE RMSE MAE` rounded to 4 decimal places.",
      inputFormat = "Line 1: actual values\nLine 2: predicted values",
      outputFormat = "`<MSE> <RMSE> <MAE>`",
      sampleInput = "10 20 30\n12 18 34",
      sampleOutput = "8.0000 2.8284 2.6667",
      starterCode = """import math
yt = [float(v) for v in input().split()]
yp = [float(v) for v in input().split()]
mse = sum((a - b) ** 2 for a, b in zip(yt, yp)) / len(yt)
mae = sum(abs(a - b) for a, b in zip(yt, yp)) / len(yt)
rmse = math.sqrt(mse)
print(f"{mse:.4f} {rmse:.4f} {mae:.4f}")""",
      testCases = listOf(
        MLTestCase("Test 1 (Non-uniform err)", "10 20 30\n12 18 34", "8.0000 2.8284 2.6667"),
        MLTestCase("Test 2 (Zero error)", "5 10 15\n5 10 15", "0.0000 0.0000 0.0000"),
        MLTestCase("Test 3 (Equal abs err)", "10 20\n13 17", "9.0000 3.0000 3.0000")
      )
    ),
    MLPracticeProblem(
      id = "ml_prac_11",
      title = "Cosine Similarity Search",
      difficulty = MLPracticeDifficulty.HARD,
      topicTag = "Recommender & NLP",
      problemDescription = "Compute Cosine Similarity between two non-zero vectors on two lines and print rounded to 4 decimal places.",
      inputFormat = "Line 1: vector A\nLine 2: vector B",
      outputFormat = "Float rounded to 4 decimal places.",
      sampleInput = "3 4\n6 8",
      sampleOutput = "1.0000",
      starterCode = """import math
a = [float(v) for v in input().split()]
b = [float(v) for v in input().split()]
dot = sum(x * y for x, y in zip(a, b))
na = math.sqrt(sum(x * x for x in a))
nb = math.sqrt(sum(y * y for y in b))
print(f"{dot / (na * nb):.4f}")""",
      testCases = listOf(
        MLTestCase("Test 1 (Aligned)", "3 4\n6 8", "1.0000"),
        MLTestCase("Test 2 (Orthogonal)", "1 0\n0 1", "0.0000"),
        MLTestCase("Test 3 (Opposite)", "2 -2\n-1 1", "-1.0000")
      )
    ),
    MLPracticeProblem(
      id = "ml_prac_12",
      title = "2-Neuron ReLU Hidden + Sigmoid Out",
      difficulty = MLPracticeDifficulty.HARD,
      topicTag = "Neural Networks",
      problemDescription = "Read floats `x1 x2`, run `h1=ReLU(0.5*x1 - 0.2*x2 + 0.1)`, `h2=ReLU(-0.8*x1 + 0.1*x2)`, `prob=Sigmoid(1.5*h1 - 0.5*h2 + 0.2)`, and print `prob` to 4 decimal places.",
      inputFormat = "Two floats: x1 x2",
      outputFormat = "Probability formatted to 4 decimal places.",
      sampleInput = "1.0 2.0",
      sampleOutput = "0.6225",
      starterCode = """import math
x1, x2 = map(float, input().split())
h1 = max(0.0, 0.5 * x1 - 0.2 * x2 + 0.1)
h2 = max(0.0, -0.8 * x1 + 0.1 * x2)
z = 1.5 * h1 - 0.5 * h2 + 0.2
prob = 1.0 / (1.0 + math.exp(-z))
print(f"{prob:.4f}")""",
      testCases = listOf(
        MLTestCase("Test 1 (x=[1,2])", "1.0 2.0", "0.6225"),
        MLTestCase("Test 2 (x=[0,0])", "0.0 0.0", "0.5866"),
        MLTestCase("Test 3 (Negative x1)", "-2.0 0.0", "0.3543")
      )
    )
  )

  val quizQuestions: List<MLQuizQuestion> = listOf(
    // ===== BEGINNER (15 Questions) =====
    MLQuizQuestion("ml_q_01", MLLevel.BEGINNER, "Fundamentals", "Who coined the term 'Machine Learning' in 1959 while developing a self-learning checkers program?", options = listOf("Arthur Samuel", "Geoffrey Hinton", "Alan Turing", "Andrew Ng"), correctIndex = 0, explanation = "Arthur Samuel coined 'Machine Learning' at IBM in 1959."),
    MLQuizQuestion("ml_q_02", MLLevel.BEGINNER, "Fundamentals", "How does Machine Learning differ from traditional hard-coded software?", options = listOf("ML requires manual if/else rules for every edge case", "ML discovers rules/patterns from historical examples automatically", "ML cannot process numeric arrays", "ML eliminates the need for data"), correctIndex = 1, explanation = "Traditional programming inputs rules + data -> answers; ML inputs data + answers -> learned rules."),
    MLQuizQuestion("ml_q_03", MLLevel.BEGINNER, "AI vs ML vs DL", "Which nested hierarchy is strictly accurate?", options = listOf("DL contains ML, which contains AI", "AI contains ML, which contains Deep Learning", "ML is completely separate from AI", "Deep Learning replaces Python"), correctIndex = 1, explanation = "Artificial Intelligence > Machine Learning > Deep Learning."),
    MLQuizQuestion("ml_q_04", MLLevel.BEGINNER, "Learning Types", "Which learning type predicts house prices from past labeled `(features, sale_price)` pairs?", options = listOf("Unsupervised Clustering", "Reinforcement Learning", "Supervised Regression", "Dimensionality Reduction"), correctIndex = 2, explanation = "Labeled continuous targets require Supervised Regression."),
    MLQuizQuestion("ml_q_05", MLLevel.BEGINNER, "Learning Types", "Grouping anonymous website shoppers into behavior segments WITHOUT target labels uses:", options = listOf("Unsupervised Learning", "Logistic Regression", "Supervised Classification", "Linear Regression"), correctIndex = 0, explanation = "Clustering discovers natural groupings on unlabeled data."),
    MLQuizQuestion("ml_q_06", MLLevel.BEGINNER, "Learning Types", "An autonomous agent earning cumulative rewards and penalties by navigating a maze uses:", options = listOf("PCA", "Reinforcement Learning", "Naive Bayes", "K-Means"), correctIndex = 1, explanation = "Reinforcement Learning trains policies via trial, environment state, and scalar rewards."),
    MLQuizQuestion("ml_q_07", MLLevel.BEGINNER, "Math & Stats", "Which central tendency metric resists extreme billion-dollar outlier distortion in income datasets?", options = listOf("Arithmetic Mean", "Median", "Range", "Sum"), correctIndex = 1, explanation = "The Median depends on middle rank order rather than extreme outlier magnitudes."),
    MLQuizQuestion("ml_q_08", MLLevel.BEGINNER, "Math & Stats", "What is the dot product of vectors `[2, 3]` and `[4, -1]`?", options = listOf("5", "8", "11", "14"), correctIndex = 0, explanation = "2*4 + 3*(-1) = 8 - 3 = 5."),
    MLQuizQuestion("ml_q_09", MLLevel.BEGINNER, "Math & Stats", "Variance of a feature `[5, 5, 5, 5]` equals:", options = listOf("5.0", "1.0", "0.0", "2.5"), correctIndex = 2, explanation = "All observations match the mean identically, so squared deviations equal 0.0."),
    MLQuizQuestion("ml_q_10", MLLevel.BEGINNER, "Calculus & GD", "Gradient Descent updates weights in which direction relative to the loss gradient?", options = listOf("Same direction as gradient", "Opposite (negative) direction of gradient", "Orthogonal 90 degrees", "Random uniform direction"), correctIndex = 1, explanation = "Since gradient points steepest uphill, subtracting `lr * grad` moves downhill toward minimum loss."),
    MLQuizQuestion("ml_q_11", MLLevel.BEGINNER, "Python Core", "Which Python data structure guarantees unique elements with `O(1)` membership lookup?", options = listOf("list", "tuple", "set", "str"), correctIndex = 2, explanation = "Python `set` stores hash-indexed unique elements cleanly."),
    MLQuizQuestion("ml_q_12", MLLevel.BEGINNER, "Python Core", "What is the output of `[x * 2 for x in [1, 2, 3] if x > 1]`?", options = listOf("[2, 4, 6]", "[4, 6]", "[2]", "[1, 2, 3]"), correctIndex = 1, explanation = "Filters values > 1 (`2, 3`) and doubles them -> `[4, 6]`."),
    MLQuizQuestion("ml_q_13", MLLevel.BEGINNER, "Python Core", "Which keyword block ensures cleanup code runs regardless of whether an exception occurred?", options = listOf("catch", "finally", "retry", "assert"), correctIndex = 1, explanation = "`finally` always executes after `try`/`except` finishes."),
    MLQuizQuestion("ml_q_14", MLLevel.BEGINNER, "ML Lifecycle", "Which phase consumes the majority of time in most real-world tabular ML projects?", options = listOf("Calling `.predict()`", "Data collection, cleaning, EDA & preprocessing", "Printing `accuracy_score`", "Choosing IDE fonts"), correctIndex = 1, explanation = "Preparing clean, leak-free features typically takes 60%–80% of project effort."),
    MLQuizQuestion("ml_q_15", MLLevel.BEGINNER, "Python OOP", "In Scikit-learn estimator design, what does `.fit(X, y)` typically return so chaining works?", options = listOf("Predicted array", "self", "MSE float", "None"), correctIndex = 1, explanation = "Returning `self` lets callers chain `.fit(X, y).predict(X_test)` cleanly."),

    // ===== INTERMEDIATE (15 Questions) =====
    MLQuizQuestion("ml_q_16", MLLevel.INTERMEDIATE, "Libraries", "In NumPy, what does `matrix.mean(axis=0)` aggregate?", options = listOf("Averages each row horizontally", "Averages vertically down each column", "Finds global single average", "Flips array axes"), correctIndex = 1, explanation = "`axis=0` collapses row dimension, returning column means."),
    MLQuizQuestion("ml_q_17", MLLevel.INTERMEDIATE, "Libraries", "Which Pandas method selects rows by zero-based integer index rather than label names?", options = listOf(".loc[]", ".iloc[]", ".groupby()", ".fillna()"), correctIndex = 1, explanation = "`.iloc[]` stands for integer location."),
    MLQuizQuestion("ml_q_18", MLLevel.INTERMEDIATE, "Libraries", "Which Seaborn chart visually displays pairwise correlation values annotated inside colored cells?", options = listOf("sns.boxplot()", "sns.heatmap(df.corr(), annot=True)", "sns.lineplot()", "sns.countplot()"), correctIndex = 1, explanation = "Annotated heatmaps expose strong predictors and multicollinearity fast."),
    MLQuizQuestion("ml_q_19", MLLevel.INTERMEDIATE, "Preprocessing", "Why must `SimpleImputer` and `StandardScaler` fit ONLY on `X_train` before transforming `X_test`?", options = listOf("Faster execution only", "Fitting on `X_test` leaks test distribution stats into preprocessing", "Python raises syntax error otherwise", "X_test has no columns"), correctIndex = 1, explanation = "Leak-free validation demands freezing train statistics before seeing test rows."),
    MLQuizQuestion("ml_q_20", MLLevel.INTERMEDIATE, "Preprocessing", "When encoding nominal unordered cities `['Pune', 'Delhi', 'Mumbai']` for Logistic Regression, use:", options = listOf("OneHotEncoder", "Target integer 0/1/2", "MinMaxScaler", "Random hash strings"), correctIndex = 0, explanation = "One-Hot Encoding prevents imposing artificial `Delhi < Mumbai < Pune` ordering."),
    MLQuizQuestion("ml_q_21", MLLevel.INTERMEDIATE, "Preprocessing", "What is the Z-score of `30` if training mean is `20` and population std is `5`?", options = listOf("1.0", "2.0", "5.0", "10.0"), correctIndex = 1, explanation = "(30 - 20) / 5 = 2.0."),
    MLQuizQuestion("ml_q_22", MLLevel.INTERMEDIATE, "Preprocessing", "Which preprocessing step protects class ratios identically across `y_train` and `y_test`?", options = listOf("shuffle=False", "stratify=y", "StandardScaler", "PCA"), correctIndex = 1, explanation = "`train_test_split(..., stratify=y)` preserves minority class ratios."),
    MLQuizQuestion("ml_q_23", MLLevel.INTERMEDIATE, "Supervised ML", "Logistic Regression maps linear logits `z` into `(0, 1)` probabilities using:", options = listOf("ReLU", "Sigmoid", "Gini", "Euclidean distance"), correctIndex = 1, explanation = "`1 / (1 + exp(-z))` outputs valid binary probabilities."),
    MLQuizQuestion("ml_q_24", MLLevel.INTERMEDIATE, "Supervised ML", "What is the Gini Impurity of a completely homogeneous node containing 40 zeros and 0 ones?", options = listOf("0.0", "0.25", "0.5", "1.0"), correctIndex = 0, explanation = "`1 - (1^2 + 0^2) = 0.0` for any pure node."),
    MLQuizQuestion("ml_q_25", MLLevel.INTERMEDIATE, "Supervised ML", "Which algorithm requires NO feature scaling because splits test single-feature rank thresholds?", options = listOf("Decision Tree & Random Forest", "KNN", "RBF SVM", "K-Means"), correctIndex = 0, explanation = "Monotonic positive scaling never changes threshold order along an axis."),
    MLQuizQuestion("ml_q_26", MLLevel.INTERMEDIATE, "Supervised ML", "In `SVC(kernel='rbf', C=...)`, what role does the Kernel Trick play?", options = listOf("Deletes missing cells", "Implicitly projects non-linearly separable data into higher dimensions efficiently", "Balances imbalanced classes", "Reduces tree depth"), correctIndex = 1, explanation = "Kernels evaluate inner products in high-dimensional space without explicit coordinate expansion."),
    MLQuizQuestion("ml_q_27", MLLevel.INTERMEDIATE, "Supervised ML", "Why is Laplace Smoothing (`alpha > 0`) used in Multinomial Naive Bayes?", options = listOf("Compresses images", "Prevents unseen test words from multiplying class probability to 0", "Replaces Gradient Descent", "Scales text vectors to [0, 1]"), correctIndex = 1, explanation = "Adding alpha avoids `0 * product = 0` wipeout on out-of-vocabulary words."),
    MLQuizQuestion("ml_q_28", MLLevel.INTERMEDIATE, "Unsupervised ML", "Which clustering algorithm automatically isolates sparse anomalies with label `-1`?", options = listOf("K-Means", "DBSCAN", "PCA", "Ridge Regression"), correctIndex = 1, explanation = "DBSCAN marks low-density outliers cleanly as `-1`."),
    MLQuizQuestion("ml_q_29", MLLevel.INTERMEDIATE, "Unsupervised ML", "Principal Component Analysis (PCA) chooses orthogonal axes that sequentially maximize:", options = listOf("Class labels", "Captured variance", "Missing values", "Euclidean Inertia"), correctIndex = 1, explanation = "PC1 points along maximum dataset variance, PC2 orthogonal with next highest variance, etc."),
    MLQuizQuestion("ml_q_30", MLLevel.INTERMEDIATE, "Unsupervised ML", "Which Market Basket metric proves `{Bread} -> {Butter}` occurs more often than independent chance?", options = listOf("Lift > 1.0", "Confidence == 0", "Support < 0", "Silhouette == -1"), correctIndex = 0, explanation = "`Lift = Confidence(A->B) / Support(B) > 1` indicates true positive co-occurrence."),

    // ===== ADVANCED (15 Questions) =====
    MLQuizQuestion("ml_q_31", MLLevel.ADVANCED, "Validation", "Why must `TimeSeriesSplit` replace random K-Fold when forecasting daily retail sales?", options = listOf("Random K-Fold leaks future dates into training folds", "TimeSeriesSplit removes NaN faster", "K-Fold only accepts strings", "StandardScaler crashes on dates"), correctIndex = 0, explanation = "Forecasting must always train strictly on past observations and validate on future dates."),
    MLQuizQuestion("ml_q_32", MLLevel.ADVANCED, "Diagnostics", "A deep model scores 99.6% on Train and 64.0% on Validation. What is happening?", options = listOf("High Bias / Underfitting", "High Variance / Overfitting", "Target leakage free", "Zero variance"), correctIndex = 1, explanation = "Massive Train vs Validation gap indicates memorizing training noise (Overfitting)."),
    MLQuizQuestion("ml_q_33", MLLevel.ADVANCED, "Diagnostics", "Which metric ensemble family targets **Variance** reduction primarily by averaging parallel models?", options = listOf("Bagging / Random Forest", "AdaBoost", "XGBoost", "Gradient Boosting"), correctIndex = 0, explanation = "Bagging stabilizes high-variance deep trees; Boosting shrinks Bias sequentially."),
    MLQuizQuestion("ml_q_34", MLLevel.ADVANCED, "Metrics", "On 990 legitimate and 10 fraud records, a blind dummy predicting all legitimate scores Accuracy =", options = listOf("1.0%", "50.0%", "99.0%", "0.0%"), correctIndex = 2, explanation = "990/1000 = 99.0% Accuracy while catching zero fraud (Accuracy Paradox)!"),
    MLQuizQuestion("ml_q_35", MLLevel.ADVANCED, "Metrics", "In cancer tumor screening where missing a real case (FN) is far costlier than a re-test (FP), maximize:", options = listOf("Recall (Sensitivity)", "Accuracy only", "Training R-Squared", "Mean Absolute Error"), correctIndex = 0, explanation = "Recall = TP / (TP + FN) measures how completely real positive cases are caught."),
    MLQuizQuestion("ml_q_36", MLLevel.ADVANCED, "Metrics", "Why is F1 Score defined as the Harmonic Mean rather than Arithmetic Mean of Precision and Recall?", options = listOf("Simpler subtraction", "Harmonic Mean heavily penalizes models where either Precision or Recall is very low", "Works on regression RMSE", "Always exceeds 1.0"), correctIndex = 1, explanation = "A dummy classifier with Recall=1.0, Precision=0.02 gets F1=0.039 instead of 0.51."),
    MLQuizQuestion("ml_q_37", MLLevel.ADVANCED, "Metrics", "For predictions `[12, 18]` against ground truth `[10, 20]`, what is the MSE?", options = listOf("2.0", "4.0", "8.0", "16.0"), correctIndex = 1, explanation = "Errors = [-2, +2], squared = [4, 4], average = 4.0."),
    MLQuizQuestion("ml_q_38", MLLevel.ADVANCED, "Tuning", "Why does `RandomizedSearchCV` often find stronger hyperparameters faster than `GridSearchCV`?", options = listOf("Skips cross-validation completely", "Tests many distinct values along the few sensitive dimensions rather than repeating grid combinations", "Ignores continuous parameters", "Trains zero trees"), correctIndex = 1, explanation = "Budget goes cleanly toward diverse samples along influential parameters instead of redundant grid points."),
    MLQuizQuestion("ml_q_39", MLLevel.ADVANCED, "Ensembles", "In Gradient Boosting Regression under MSE loss, what does each sequential tree fit?", options = listOf("Raw target labels unmodified", "Pseudo-residuals `(y - F_{m-1}(x))` left by prior trees", "PCA components", "Test feature means"), correctIndex = 1, explanation = "Negative MSE gradient equals residual error `y - y_hat`."),
    MLQuizQuestion("ml_q_40", MLLevel.ADVANCED, "Ensembles", "Which innovation gives XGBoost built-in protection against unpruned leaf memorization?", options = listOf("L1 (`reg_alpha`) & L2 (`reg_lambda`) leaf weight penalties + `gamma` pruning", "Mandatory MinMaxScaler", "Zero learning rate", "Dropping validation folds"), correctIndex = 0, explanation = "XGBoost optimizes second-order Taylor loss plus explicit complexity regularization on leaf weights."),
    MLQuizQuestion("ml_q_41", MLLevel.ADVANCED, "Feature Eng", "Creating `churn_feature = customer_cancellation_reason_email` to predict future churn is an example of:", options = listOf("Valid PCA", "Target Leakage", "Stratification", "Regularization"), correctIndex = 1, explanation = "Using post-event cancellation artifacts leaks future target knowledge unavailable before churn."),
    MLQuizQuestion("ml_q_42", MLLevel.ADVANCED, "Deployment", "To eliminate training-serving skew when deploying a Scikit-learn model, serialize:", options = listOf("Only raw estimator weights without scaler", "The entire fitted `Pipeline` (`ColumnTransformer` + estimator)", "Only test predictions", "Unfitted Python code strings"), correctIndex = 1, explanation = "Saving the complete `Pipeline` guarantees identical transformations in production."),
    MLQuizQuestion("ml_q_43", MLLevel.ADVANCED, "Deployment", "When incoming input features keep identical distributions yet `P(y | X)` changes due to macroeconomic shifts, this is:", options = listOf("Data Encoding error", "Concept Drift", "Underfitting only", "Gradient exploding"), correctIndex = 1, explanation = "Concept Drift occurs when the relationship between features and target evolves over time."),
    MLQuizQuestion("ml_q_44", MLLevel.ADVANCED, "Neural Nets", "What would happen to a 5-layer Neural Network if every layer used purely linear activation `f(z) = z`?", options = listOf("Doubles GPU speed", "Collapses mathematically to a single linear transformation incapable of curved boundaries", "Turns into Random Forest", "Automatically prevents overfitting"), correctIndex = 1, explanation = "Compositions of linear matrices remain linear; non-linearities like ReLU unlock expressive depth."),
    MLQuizQuestion("ml_q_45", MLLevel.ADVANCED, "Deep Learning", "How does `Dropout(0.3)` behave differently between `.train()` and `.eval()` in PyTorch/Keras?", options = listOf("Randomly zeros 30% neurons during training; stays disabled (all neurons active scaled) during inference", "Deletes weights permanently on `.eval()`", "Doubles batch size at inference", "Runs only on CSV text"), correctIndex = 0, explanation = "Dropout regularizes training co-adaptation and turns off cleanly during evaluation.")
  )
}
