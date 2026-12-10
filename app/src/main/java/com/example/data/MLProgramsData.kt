package com.example.data

import com.example.model.MLProgramCategory
import com.example.model.MLStructuredProgram

object MLProgramsData {

  val programs: List<MLStructuredProgram> = listOf(
    MLStructuredProgram(
      id = "ml_p_01", number = 1,
      title = "Threshold Classifier Simulator",
      category = MLProgramCategory.FUNDAMENTALS,
      difficulty = "Beginner",
      problemDescription = "Read a student exam score from stdin and classify Pass/Fail using a learned threshold of 60.",
      sourceCode = """score = float(input().strip())
threshold = 60.0
label = "Pass" if score >= threshold else "Fail"
print(f"Score: {score:.1f} | Prediction: {label}")""",
      requiredInput = "One numeric score",
      sampleStdin = "75",
      expectedOutput = "Score: 75.0 | Prediction: Pass",
      explanation = "Demonstrates a basic learned binary decision threshold separating passing vs failing scores."
    ),
    MLStructuredProgram(
      id = "ml_p_02", number = 2,
      title = "Train-Validation-Test Partitioner",
      category = MLProgramCategory.FUNDAMENTALS,
      difficulty = "Beginner",
      problemDescription = "Read dataset total row count N and output 70% Train, 15% Validation, and remaining Test counts.",
      sourceCode = """n = int(input().strip())
train_n = int(n * 0.70)
val_n = int(n * 0.15)
test_n = n - train_n - val_n
print(f"Total={n} -> Train={train_n}, Val={val_n}, Test={test_n}")""",
      requiredInput = "Integer N (dataset size)",
      sampleStdin = "1000",
      expectedOutput = "Total=1000 -> Train=700, Val=150, Test=150",
      explanation = "Partitions sample counts without losing rounding remainder rows."
    ),
    MLStructuredProgram(
      id = "ml_p_03", number = 3,
      title = "Overfit Gap Detector",
      category = MLProgramCategory.FUNDAMENTALS,
      difficulty = "Beginner",
      problemDescription = "Read Train and Validation percentages and diagnose Underfitting, Overfitting, or Good Fit.",
      sourceCode = """tr, va = map(float, input().split())
gap = tr - va
if tr < 70 and va < 70:
    status = "Underfitting"
elif gap > 12:
    status = "Overfitting"
else:
    status = "Good Fit"
print(f"Train={tr:.1f}% Val={va:.1f}% Gap={gap:.1f}% -> {status}")""",
      requiredInput = "Two floats: train_acc val_acc",
      sampleStdin = "98 76",
      expectedOutput = "Train=98.0% Val=76.0% Gap=22.0% -> Overfitting",
      explanation = "Quantifies generalization gap between seen training accuracy and unseen validation accuracy."
    ),
    MLStructuredProgram(
      id = "ml_p_04", number = 4,
      title = "Vector Dot Product & L2 Norm",
      category = MLProgramCategory.MATH_STATS,
      difficulty = "Beginner",
      problemDescription = "Compute weighted dot product w . x + b and Euclidean norm ||x|| for 2D feature and weight vectors.",
      sourceCode = """import math
w = [0.6, -0.4]
x = [3.0, 4.0]
b = 1.2
dot = sum(wi * xi for wi, xi in zip(w, x))
norm_x = math.hypot(x[0], x[1])
print(f"w.x = {dot:.2f}, w.x+b = {dot+b:.2f}, ||x|| = {norm_x:.2f}")""",
      requiredInput = "None required",
      sampleStdin = "",
      expectedOutput = "w.x = 0.20, w.x+b = 1.40, ||x|| = 5.00",
      explanation = "Linear scores `w . x + b` form the building block of Regression, SVM, and Neural Network layers."
    ),
    MLStructuredProgram(
      id = "ml_p_05", number = 5,
      title = "Cosine Similarity Calculator",
      category = MLProgramCategory.MATH_STATS,
      difficulty = "Intermediate",
      problemDescription = "Compute Cosine Similarity between two numeric embedding vectors.",
      sourceCode = """import math
a = [3.0, 4.0, 0.0]
b = [6.0, 8.0, 0.0]
dot = sum(x * y for x, y in zip(a, b))
norm_a = math.sqrt(sum(x * x for x in a))
norm_b = math.sqrt(sum(y * y for y in b))
cos_sim = dot / (norm_a * norm_b)
print(f"Cosine Similarity: {cos_sim:.4f}")""",
      requiredInput = "None required",
      sampleStdin = "",
      expectedOutput = "Cosine Similarity: 1.0000",
      explanation = "Notice scaled collinear vectors `[3,4,0]` and `[6,8,0]` share identical direction -> similarity 1.0000."
    ),
    MLStructuredProgram(
      id = "ml_p_06", number = 6,
      title = "Descriptive Statistics Engine",
      category = MLProgramCategory.MATH_STATS,
      difficulty = "Beginner",
      problemDescription = "Compute Mean, Median, Population Variance, and Standard Deviation from space-separated numbers.",
      sourceCode = """import math
nums = sorted(float(v) for v in input().split())
n = len(nums)
mean = sum(nums) / n
med = nums[n // 2] if n % 2 else (nums[n // 2 - 1] + nums[n // 2]) / 2
var = sum((x - mean) ** 2 for x in nums) / n
std = math.sqrt(var)
print(f"Mean={mean:.2f}, Median={med:.2f}, Var={var:.2f}, Std={std:.2f}")""",
      requiredInput = "Space-separated numbers",
      sampleStdin = "10 20 30 40 50",
      expectedOutput = "Mean=30.00, Median=30.00, Var=200.00, Std=14.14",
      explanation = "Summarizes central tendency and spread using exact sample values."
    ),
    MLStructuredProgram(
      id = "ml_p_07", number = 7,
      title = "Pearson Correlation (r) Finder",
      category = MLProgramCategory.MATH_STATS,
      difficulty = "Intermediate",
      problemDescription = "Compute Pearson Correlation Coefficient between two equal-length feature lists.",
      sourceCode = """import math
x = [2, 4, 6, 8]
y = [50, 62, 74, 86]
mx, my = sum(x)/len(x), sum(y)/len(y)
cov = sum((a - mx)*(b - my) for a, b in zip(x, y))
sx = math.sqrt(sum((a - mx)**2 for a in x))
sy = math.sqrt(sum((b - my)**2 for b in y))
r = cov / (sx * sy)
print(f"Pearson r = {r:.4f}")""",
      requiredInput = "None required",
      sampleStdin = "",
      expectedOutput = "Pearson r = 1.0000",
      explanation = "Measures perfect linear positive association between x and y."
    ),
    MLStructuredProgram(
      id = "ml_p_08", number = 8,
      title = "1D Gradient Descent Optimizer",
      category = MLProgramCategory.MATH_STATS,
      difficulty = "Intermediate",
      problemDescription = "Minimize L(w) = (w - 5)^2 over 4 gradient descent updates starting from w = 1.0 with lr = 0.25.",
      sourceCode = """w = 1.0
lr = 0.25
for step in range(1, 5):
    loss = (w - 5.0) ** 2
    grad = 2.0 * (w - 5.0)
    print(f"Step {step}: w={w:.4f}, loss={loss:.4f}, grad={grad:.4f}")
    w -= lr * grad""",
      requiredInput = "None required",
      sampleStdin = "",
      expectedOutput = """Step 1: w=1.0000, loss=16.0000, grad=-8.0000
Step 2: w=3.0000, loss=4.0000, grad=-4.0000
Step 3: w=4.0000, loss=1.0000, grad=-2.0000
Step 4: w=4.5000, loss=0.2500, grad=-1.0000""",
      explanation = "Each negative gradient step halves the gap toward minimum `w = 5.0`."
    ),
    MLStructuredProgram(
      id = "ml_p_09", number = 9,
      title = "Class Frequency Counter",
      category = MLProgramCategory.PYTHON_CORE,
      difficulty = "Beginner",
      problemDescription = "Count class label occurrences and print sorted distribution percentages.",
      sourceCode = """labels = input().split()
counts = {}
for lbl in labels:
    counts[lbl] = counts.get(lbl, 0) + 1
for k in sorted(counts):
    pct = counts[k] / len(labels) * 100
    print(f"{k}: {counts[k]} ({pct:.1f}%)")""",
      requiredInput = "Space-separated class names",
      sampleStdin = "spam ham ham spam ham",
      expectedOutput = """ham: 3 (60.0%)
spam: 2 (40.0%)""",
      explanation = "Audits class balance cleanly using Python dictionaries before splitting data."
    ),
    MLStructuredProgram(
      id = "ml_p_10", number = 10,
      title = "Feature Threshold Filter",
      category = MLProgramCategory.PYTHON_CORE,
      difficulty = "Beginner",
      problemDescription = "Filter dataset scores >= 75 using Python list comprehension and compute average of retained items.",
      sourceCode = """scores = [45, 78, 92, 61, 85, 74]
high = [s for s in scores if s >= 75]
avg_high = sum(high) / len(high)
print("Retained:", high)
print(f"Count={len(high)}, Average={avg_high:.2f}")""",
      requiredInput = "None required",
      sampleStdin = "",
      expectedOutput = """Retained: [78, 92, 85]
Count=3, Average=85.00""",
      explanation = "Clean vectorized-style comprehension for rapid data filtering in Python."
    ),
    MLStructuredProgram(
      id = "ml_p_11", number = 11,
      title = "Resilient Feature Parser (Exception Handling)",
      category = MLProgramCategory.PYTHON_CORE,
      difficulty = "Beginner",
      problemDescription = "Parse messy mixed string values into floats safely while tracking invalid row counts.",
      sourceCode = """raw = ["24.5", "N/A", "31.0", "err", "19.5"]
clean, bad = [], 0
for item in raw:
    try:
        clean.append(float(item))
    except ValueError:
        bad += 1
print(f"Valid={clean}, BadCount={bad}")""",
      requiredInput = "None required",
      sampleStdin = "",
      expectedOutput = "Valid=[24.5, 31.0, 19.5], BadCount=2",
      explanation = "Guards production ETL pipelines against malformed sensor strings without crashing."
    ),
    MLStructuredProgram(
      id = "ml_p_12", number = 12,
      title = "Estimator OOP Pattern in Python",
      category = MLProgramCategory.PYTHON_CORE,
      difficulty = "Intermediate",
      problemDescription = "Implement Scikit-learn style `.fit()` and `.predict()` methods in a clean Python MeanRegressor class.",
      sourceCode = """class MeanRegressor:
    def fit(self, y):
        self.mean_ = sum(y) / len(y)
        return self

    def predict(self, n):
        return [round(self.mean_, 2)] * n

reg = MeanRegressor().fit([10, 20, 30, 40])
print("Learned mean_:", reg.mean_)
print("Predictions  :", reg.predict(3))""",
      requiredInput = "None required",
      sampleStdin = "",
      expectedOutput = """Learned mean_: 25.0
Predictions  : [25.0, 25.0, 25.0]""",
      explanation = "Mirrors exact Scikit-learn DummyRegressor `.fit()` / `.predict()` API design."
    ),
    MLStructuredProgram(
      id = "ml_p_13", number = 13,
      title = "Median Missing Value Imputer",
      category = MLProgramCategory.PREPROCESSING,
      difficulty = "Beginner",
      problemDescription = "Impute `None` nulls using training Median without touching test values.",
      sourceCode = """train = [12.0, None, 18.0, 24.0, 30.0]
valid = sorted(v for v in train if v is not None)
med = (valid[1] + valid[2]) / 2
imputed = [med if v is None else v for v in train]
print("Train Median:", med)
print("Imputed Row :", imputed)""",
      requiredInput = "None required",
      sampleStdin = "",
      expectedOutput = """Train Median: 21.0
Imputed Row : [12.0, 21.0, 18.0, 24.0, 30.0]""",
      explanation = "Median resists extreme skewed outliers much better than mean imputation."
    ),
    MLStructuredProgram(
      id = "ml_p_14", number = 14,
      title = "Min-Max Normalization `[0, 1]`",
      category = MLProgramCategory.PREPROCESSING,
      difficulty = "Beginner",
      problemDescription = "Scale numeric inputs into `[0.0, 1.0]` range using training min and max.",
      sourceCode = """vals = [float(v) for v in input().split()]
lo, hi = min(vals), max(vals)
scaled = [round((v - lo) / (hi - lo), 4) for v in vals]
print("Normalized:", scaled)""",
      requiredInput = "Space-separated numbers",
      sampleStdin = "20 40 60 100",
      expectedOutput = "Normalized: [0.0, 0.25, 0.5, 1.0]",
      explanation = "Compresses arbitrary positive numeric scales cleanly into `[0, 1]`."
    ),
    MLStructuredProgram(
      id = "ml_p_15", number = 15,
      title = "Z-Score Standardization Scaler",
      category = MLProgramCategory.PREPROCESSING,
      difficulty = "Intermediate",
      problemDescription = "Standardize features to zero mean and unit population standard deviation.",
      sourceCode = """import math
vals = [float(v) for v in input().split()]
mu = sum(vals) / len(vals)
std = math.sqrt(sum((v - mu)**2 for v in vals) / len(vals))
z_vals = [round((v - mu) / std, 4) for v in vals]
print(f"mu={mu:.2f}, std={std:.4f}")
print("Z-scores:", z_vals)""",
      requiredInput = "Space-separated numbers",
      sampleStdin = "10 20 30",
      expectedOutput = """mu=20.00, std=8.1650
Z-scores: [-1.2247, 0.0, 1.2247]""",
      explanation = "Standardizes features prior to SVM, Logistic Regression, or PCA."
    ),
    MLStructuredProgram(
      id = "ml_p_16", number = 16,
      title = "One-Hot Categorical Encoder",
      category = MLProgramCategory.PREPROCESSING,
      difficulty = "Beginner",
      problemDescription = "Convert nominal string categories into sorted One-Hot binary vectors.",
      sourceCode = """cats = input().split()
vocab = sorted(set(cats))
matrix = [[1 if c == k else 0 for k in vocab] for c in cats]
print("Columns:", vocab)
print("Matrix :", matrix)""",
      requiredInput = "Space-separated categories",
      sampleStdin = "Red Blue Red Green",
      expectedOutput = """Columns: ['Blue', 'Green', 'Red']
Matrix : [[0, 0, 1], [1, 0, 0], [0, 0, 1], [0, 1, 0]]""",
      explanation = "Avoids imposing false numeric ordering on nominal color categories."
    ),
    MLStructuredProgram(
      id = "ml_p_17", number = 17,
      title = "OLS Linear Regression Solver",
      category = MLProgramCategory.SUPERVISED,
      difficulty = "Intermediate",
      problemDescription = "Fit exact slope and intercept on `(X, y)` pairs and predict at target query x.",
      sourceCode = """x = [1, 2, 3, 4, 5]
y = [52, 58, 65, 70, 75]
xm, ym = sum(x)/len(x), sum(y)/len(y)
w = sum((a - xm)*(b - ym) for a, b in zip(x, y)) / sum((a - xm)**2 for a in x)
b = ym - w * xm
q = float(input().strip())
print(f"Model: y = {w:.2f}*x + {b:.2f}")
print(f"Predict({q:.1f}) = {w*q + b:.2f}")""",
      requiredInput = "Query float x",
      sampleStdin = "6",
      expectedOutput = """Model: y = 5.80*x + 46.60
Predict(6.0) = 81.40""",
      explanation = "Closed-form Least Squares parameter estimation from scratch."
    ),
    MLStructuredProgram(
      id = "ml_p_18", number = 18,
      title = "Logistic Regression Sigmoid Scorer",
      category = MLProgramCategory.SUPERVISED,
      difficulty = "Intermediate",
      problemDescription = "Compute linear logit `z`, Sigmoid probability, and binary label for input x.",
      sourceCode = """import math
x = float(input().strip())
z = 1.5 * x - 4.5
prob = 1.0 / (1.0 + math.exp(-z))
pred = 1 if prob >= 0.5 else 0
print(f"z={z:.2f}, P(y=1)={prob:.4f}, Class={pred}")""",
      requiredInput = "Feature value x",
      sampleStdin = "5",
      expectedOutput = "z=3.00, P(y=1)=0.9526, Class=1",
      explanation = "Converts linear boundary distance smoothly into class probabilities."
    ),
    MLStructuredProgram(
      id = "ml_p_19", number = 19,
      title = "Decision Tree Gini Split Gain",
      category = MLProgramCategory.SUPERVISED,
      difficulty = "Intermediate",
      problemDescription = "Measure parent Gini Impurity and weighted impurity reduction after splitting into pure leaves.",
      sourceCode = """def gini(y):
    p = sum(y) / len(y)
    return 1.0 - (p**2 + (1 - p)**2)

parent = [1, 1, 1, 0, 0, 0]
left, right = [0, 0, 0], [1, 1, 1]
gain = gini(parent) - (0.5 * gini(left) + 0.5 * gini(right))
print(f"Parent={gini(parent):.2f}, ChildAvg={0.5*gini(left)+0.5*gini(right):.2f}, Gain={gain:.2f}")""",
      requiredInput = "None required",
      sampleStdin = "",
      expectedOutput = "Parent=0.50, ChildAvg=0.00, Gain=0.50",
      explanation = "Quantifies how CART trees rank candidate feature thresholds."
    ),
    MLStructuredProgram(
      id = "ml_p_20", number = 20,
      title = "K-Nearest Neighbors (`K=3`) Classifier",
      category = MLProgramCategory.SUPERVISED,
      difficulty = "Intermediate",
      problemDescription = "Read query `(x, y)` coordinates and classify using 3 nearest labeled points.",
      sourceCode = """import math
qx, qy = map(float, input().split())
data = [([1, 2], 0), ([2, 3], 0), ([4, 4], 1), ([6, 5], 1), ([7, 7], 1)]
dists = sorted((math.hypot(p[0]-qx, p[1]-qy), lbl) for p, lbl in data)
votes = [lbl for _, lbl in dists[:3]]
pred = 1 if sum(votes) >= 2 else 0
print(f"Top-3 votes={votes} -> Class={pred}")""",
      requiredInput = "Two floats: qx qy",
      sampleStdin = "5 5",
      expectedOutput = "Top-3 votes=[1, 1, 1] -> Class=1",
      explanation = "Lazy instance-based classification using Euclidean proximity."
    ),
    MLStructuredProgram(
      id = "ml_p_21", number = 21,
      title = "Laplace-Smoothed Naive Bayes",
      category = MLProgramCategory.SUPERVISED,
      difficulty = "Intermediate",
      problemDescription = "Compute Spam posterior probability using Bayes Theorem with Laplace word likelihoods.",
      sourceCode = """p_spam, p_ham = 0.4, 0.6
l_spam = {"free": 0.25, "win": 0.20}
l_ham  = {"free": 0.04, "win": 0.05}
num_s = p_spam * l_spam["free"] * l_spam["win"]
num_h = p_ham * l_ham["free"] * l_ham["win"]
post = num_s / (num_s + num_h)
print(f"P(Spam | 'free win') = {post:.4f}")""",
      requiredInput = "None required",
      sampleStdin = "",
      expectedOutput = "P(Spam | 'free win') = 0.9434",
      explanation = "Demonstrates conditional independence multiplication and posterior normalization."
    ),
    MLStructuredProgram(
      id = "ml_p_22", number = 22,
      title = "1D K-Means Clustering & Inertia",
      category = MLProgramCategory.UNSUPERVISED,
      difficulty = "Intermediate",
      problemDescription = "Run K-Means assignment and centroid updates for 2 clusters until convergence.",
      sourceCode = """pts = [2.0, 4.0, 10.0, 12.0]
c1, c2 = 3.0, 9.0
for _ in range(3):
    g1 = [x for x in pts if abs(x - c1) <= abs(x - c2)]
    g2 = [x for x in pts if abs(x - c1) > abs(x - c2)]
    c1, c2 = sum(g1) / len(g1), sum(g2) / len(g2)
wcss = sum((x - c1)**2 for x in g1) + sum((x - c2)**2 for x in g2)
print(f"Centroids: {c1:.1f}, {c2:.1f} | WCSS={wcss:.1f}")""",
      requiredInput = "None required",
      sampleStdin = "",
      expectedOutput = "Centroids: 3.0, 11.0 | WCSS=4.0",
      explanation = "Iterative EM-style centroid optimization minimizing within-cluster variance."
    ),
    MLStructuredProgram(
      id = "ml_p_23", number = 23,
      title = "Closest Pair Merger (Agglomerative Step)",
      category = MLProgramCategory.UNSUPERVISED,
      difficulty = "Intermediate",
      problemDescription = "Find the closest pair of singleton 2D points to merge first in bottom-up clustering.",
      sourceCode = """import math
pts = [("A", 1, 1), ("B", 2, 2), ("C", 8, 9)]
pairs = []
for i in range(len(pts)):
    for j in range(i + 1, len(pts)):
        d = math.hypot(pts[i][1] - pts[j][1], pts[i][2] - pts[j][2])
        pairs.append((round(d, 3), pts[i][0], pts[j][0]))
best = min(pairs)
print(f"First Merge: {best[1]} + {best[2]} at distance {best[0]:.3f}")""",
      requiredInput = "None required",
      sampleStdin = "",
      expectedOutput = "First Merge: A + B at distance 1.414",
      explanation = "Bottom-up linkage merges the minimum-distance pair at height 1.414 on the Dendrogram."
    ),
    MLStructuredProgram(
      id = "ml_p_24", number = 24,
      title = "Market Basket Support, Confidence & Lift",
      category = MLProgramCategory.UNSUPERVISED,
      difficulty = "Intermediate",
      problemDescription = "Mine association rule quality metrics for `{Bread} -> {Butter}` across 5 shopping baskets.",
      sourceCode = """baskets = [{"Bread", "Butter"}, {"Bread", "Milk", "Butter"}, {"Bread", "Eggs"}, {"Milk"}, {"Bread", "Butter"}]
n = len(baskets)
sup_a = sum("Bread" in b for b in baskets) / n
sup_b = sum("Butter" in b for b in baskets) / n
sup_ab = sum({"Bread", "Butter"}.issubset(b) for b in baskets) / n
conf = sup_ab / sup_a
lift = conf / sup_b
print(f"Support={sup_ab:.2f}, Confidence={conf:.2f}, Lift={lift:.4f}")""",
      requiredInput = "None required",
      sampleStdin = "",
      expectedOutput = "Support=0.60, Confidence=0.75, Lift=1.2500",
      explanation = "Lift > 1 confirms genuine positive product affinity beyond random coincidence."
    ),
    MLStructuredProgram(
      id = "ml_p_25", number = 25,
      title = "Confusion Matrix & F1 Evaluator",
      category = MLProgramCategory.EVALUATION,
      difficulty = "Intermediate",
      problemDescription = "Compute TP, FP, FN, TN, Precision, Recall, and F1 Score from binary truth & predictions.",
      sourceCode = """yt = [1, 1, 1, 0, 0, 0, 1, 0]
yp = [1, 0, 1, 0, 1, 0, 1, 0]
tp = sum(a == 1 and b == 1 for a, b in zip(yt, yp))
fp = sum(a == 0 and b == 1 for a, b in zip(yt, yp))
fn = sum(a == 1 and b == 0 for a, b in zip(yt, yp))
tn = sum(a == 0 and b == 0 for a, b in zip(yt, yp))
prec = tp / (tp + fp)
rec = tp / (tp + fn)
f1 = 2 * prec * rec / (prec + rec)
print(f"CM=[[{tn}, {fp}], [{fn}, {tp}]]")
print(f"Prec={prec:.2f}, Rec={rec:.2f}, F1={f1:.2f}")""",
      requiredInput = "None required",
      sampleStdin = "",
      expectedOutput = """CM=[[3, 1], [1, 3]]
Prec=0.75, Rec=0.75, F1=0.75""",
      explanation = "Derives core classification diagnostic counts cleanly without external dependencies."
    ),
    MLStructuredProgram(
      id = "ml_p_26", number = 26,
      title = "Regression MSE, RMSE, MAE & R2",
      category = MLProgramCategory.EVALUATION,
      difficulty = "Intermediate",
      problemDescription = "Evaluate continuous forecasts against ground truth using 4 standard regression metrics.",
      sourceCode = """import math
yt = [10.0, 20.0, 30.0]
yp = [12.0, 18.0, 34.0]
mse = sum((a - b)**2 for a, b in zip(yt, yp)) / len(yt)
mae = sum(abs(a - b) for a, b in zip(yt, yp)) / len(yt)
ym = sum(yt) / len(yt)
r2 = 1.0 - sum((a - b)**2 for a, b in zip(yt, yp)) / sum((a - ym)**2 for a in yt)
print(f"MSE={mse:.2f}, RMSE={math.sqrt(mse):.4f}, MAE={mae:.4f}, R2={r2:.2f}")""",
      requiredInput = "None required",
      sampleStdin = "",
      expectedOutput = "MSE=8.00, RMSE=2.8284, MAE=2.6667, R2=0.88",
      explanation = "Compares error magnitude (MAE/RMSE) alongside variance explained (R2)."
    ),
    MLStructuredProgram(
      id = "ml_p_27", number = 27,
      title = "5-Fold Cross-Validation Summary",
      category = MLProgramCategory.EVALUATION,
      difficulty = "Advanced",
      problemDescription = "Read space-separated fold accuracies and compute CV Mean +/- Std Dev.",
      sourceCode = """import math
folds = [float(v) for v in input().split()]
mean = sum(folds) / len(folds)
std = math.sqrt(sum((f - mean)**2 for f in folds) / len(folds))
print(f"CV Accuracy = {mean*100:.2f}% +/- {std*100:.2f}%")""",
      requiredInput = "Space-separated fold floats",
      sampleStdin = "0.84 0.88 0.86 0.82 0.90",
      expectedOutput = "CV Accuracy = 86.00% +/- 2.83%",
      explanation = "Aggregates cross-validation performance and fold stability together."
    ),
    MLStructuredProgram(
      id = "ml_p_28", number = 28,
      title = "Ensemble Soft vs Hard Voting",
      category = MLProgramCategory.ADVANCED,
      difficulty = "Advanced",
      problemDescription = "Compare Hard majority label votes against Soft probability averaging across 3 diverse models.",
      sourceCode = """probs = [float(p) for p in input().split()]
hard = 1 if sum(1 if p >= 0.5 else 0 for p in probs) > len(probs) / 2 else 0
soft_avg = sum(probs) / len(probs)
soft = 1 if soft_avg >= 0.5 else 0
print(f"Hard Pred={hard} | Soft Avg={soft_avg:.4f} -> Soft Pred={soft}")""",
      requiredInput = "Three floats: probabilities from 3 models",
      sampleStdin = "0.46 0.48 0.90",
      expectedOutput = "Hard Pred=0 | Soft Avg=0.6133 -> Soft Pred=1",
      explanation = "Soft voting leverages high probability certainty when two narrow votes lean opposite."
    ),
    MLStructuredProgram(
      id = "ml_p_29", number = 29,
      title = "Gradient Boosting Residual Shrinkage",
      category = MLProgramCategory.ADVANCED,
      difficulty = "Advanced",
      problemDescription = "Apply a shrunk residual boosting update (`F1 = F0 + lr * h1`) and observe MSE decline.",
      sourceCode = """y = [40.0, 60.0, 80.0]
f0 = [60.0, 60.0, 60.0]
h1 = [-15.0, 0.0, 15.0]
lr = 0.5
f1 = [a + lr * b for a, b in zip(f0, h1)]
mse0 = sum((a - b)**2 for a, b in zip(y, f0)) / 3
mse1 = sum((a - b)**2 for a, b in zip(y, f1)) / 3
print(f"MSE_0={mse0:.2f} -> MSE_1={mse1:.2f} | F1={f1}")""",
      requiredInput = "None required",
      sampleStdin = "",
      expectedOutput = "MSE_0=266.67 -> MSE_1=104.17 | F1=[52.5, 60.0, 67.5]",
      explanation = "Visualizes sequential gradient reduction step-by-step."
    ),
    MLStructuredProgram(
      id = "ml_p_30", number = 30,
      title = "2-Layer Neural Network Forward Pass",
      category = MLProgramCategory.ADVANCED,
      difficulty = "Advanced",
      problemDescription = "Compute forward activations (`ReLU` hidden layer -> `Sigmoid` output) for a 2-input MLP.",
      sourceCode = """import math
x1, x2 = map(float, input().split())
h1 = max(0.0, 0.5 * x1 - 0.2 * x2 + 0.1)
h2 = max(0.0, -0.8 * x1 + 0.1 * x2)
z = 1.5 * h1 - 0.5 * h2 + 0.2
prob = 1.0 / (1.0 + math.exp(-z))
print(f"Hidden=[{h1:.2f}, {h2:.2f}] -> Logit={z:.2f}, P={prob:.4f}")""",
      requiredInput = "Two floats: x1 x2",
      sampleStdin = "1.0 2.0",
      expectedOutput = "Hidden=[0.20, 0.00] -> Logit=0.50, P=0.6225",
      explanation = "Demonstrates matrix dot products + non-linear ReLU & Sigmoid forward flow."
    )
  )
}
