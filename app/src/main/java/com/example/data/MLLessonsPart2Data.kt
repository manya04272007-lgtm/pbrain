package com.example.data

import com.example.model.MLClassificationItem
import com.example.model.MLLesson
import com.example.model.MLLessonInterviewQa
import com.example.model.MLLessonMcq
import com.example.model.MLLevel
import com.example.model.MLLineExplanation
import com.example.model.MLModule

object MLLessonsPart2Data {

  val lessons: List<MLLesson> = listOf(
    // ==================== MODULE 3: MATHEMATICS FOR MACHINE LEARNING (15-24) ====================
    MLLesson(
      id = "ml_t_15", number = 15, module = MLModule.MODULE_3, level = MLLevel.BEGINNER,
      topicName = "Linear Algebra",
      introduction = "Datasets are tables of numbers, images are pixel grids, and neural networks multiply weight arrays—every single one relies on Linear Algebra.",
      definition = "Linear Algebra is the branch of mathematics dealing with vectors, matrices, linear transformations, dot products, eigenvalues, and systems of linear equations.",
      detailedExplanation = "In Machine Learning, a single training sample is a feature vector, an entire dataset is a feature matrix X, and linear model predictions `y = Xw + b` are fast matrix-vector multiplications. Principal Component Analysis (PCA) uses eigenvalues and eigenvectors to find directions of maximum spread.",
      importantConcepts = listOf(
        "Vector Space & Norm: Measures magnitude/length of a feature point.",
        "Dot Product: Measures similarity and computes linear weighted sums.",
        "Eigenvalues / Eigenvectors: Core math powering PCA dimensionality reduction."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Vectors (1D)", "Ordered numeric lists representing one data point or weight array."),
        MLClassificationItem("Matrices (2D)", "Rows x Columns tables representing datasets or transformations."),
        MLClassificationItem("Tensors (N-D)", "General multi-dimensional arrays used in RGB images and Deep Learning.")
      ),
      syntax = """import numpy as np
y_pred = X @ w + b  # Matrix-vector multiplication + bias""",
      exampleSummary = "Compute linear model predictions for two students using a dot product in pure Python.",
      workingProgram = """weights = [0.6, 0.4]  # [study_hours_weight, attendance_weight]
bias = 5.0
students = [[8, 90], [4, 70]]

for idx, features in enumerate(students, start=1):
    score = sum(w * x for w, x in zip(weights, features)) + bias
    print(f"Student {idx} features={features} -> linear score={score:.1f}")""",
      sampleInput = "weights=[0.6, 0.4], bias=5.0, students=[[8, 90], [4, 70]]",
      expectedOutput = """Student 1 features=[8, 90] -> linear score=45.8
Student 2 features=[4, 70] -> linear score=35.4""",
      lineByLineExplanation = listOf(
        MLLineExplanation("weights = [0.6, 0.4]", "Defines model weight vector w."),
        MLLineExplanation("sum(w * x for w, x in zip(weights, features)) + bias", "Computes the affine dot product w·x + b.")
      ),
      realWorldApplications = listOf(
        "Cosine similarity ranking in search engines and vector databases",
        "Image rotation, compression (SVD), and PCA feature reduction"
      ),
      advantages = listOf(
        "Enables vectorized hardware acceleration across millions of values at once"
      ),
      disadvantages = listOf(
        "Non-invertible (singular) feature matrices break standard unregularized OLS equations"
      ),
      importantPoints = listOf(
        "Linear Algebra turns loops into vectorized matrix operations (`@` in Python/NumPy).",
        "Multicollinear columns create near-singular matrices—use Ridge regularization or PCA."
      ),
      practicePrograms = listOf(
        "Add a 3rd student [10, 95] and compute their linear score."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why is the Dot Product so central in Machine Learning?",
          "Every linear layer, logistic regressor, and cosine similarity metric computes weighted combinations of features using dot products."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "In Python / NumPy, which operator performs matrix multiplication between compatible 2D arrays A and B?",
          listOf("A @ B", "A + B", "A % B", "A // B"),
          0,
          "The `@` operator performs matrix multiplication (unlike `*` which multiplies element-wise)."
        )
      )
    ),
    MLLesson(
      id = "ml_t_16", number = 16, module = MLModule.MODULE_3, level = MLLevel.BEGINNER,
      topicName = "Scalars and Vectors",
      introduction = "Before working with tables or tensors, you must clearly distinguish a single number (scalar) from an ordered list of measurements (vector).",
      definition = "A Scalar is a single real number (rank-0 quantity) such as temperature 36.6 or learning rate 0.01. A Vector is a 1D ordered array of numbers (rank-1 quantity) representing a point in feature space.",
      detailedExplanation = "Think of a student described by `[age=20, gpa=8.5, attendance=92]`. That ordered list is a 3-dimensional feature vector. Vectors support addition, scalar scaling, L2 Euclidean norm (length), and dot product.",
      importantConcepts = listOf(
        "Scalar: 0D single value (e.g., bias b = 2.5).",
        "Vector: 1D ordered array (e.g., x = [3, 4]).",
        "L2 Norm (Magnitude): sqrt(sum(v_i^2)); L1 Norm: sum(|v_i|)."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Row Vector", "1 x n horizontal array of values."),
        MLClassificationItem("Column Vector", "n x 1 vertical array of values (standard in ML math)."),
        MLClassificationItem("Unit Vector", "Vector scaled to have L2 length equal to 1.0.")
      ),
      syntax = """# Dot product: sum(a * b for a, b in zip(v1, v2))
# L2 norm: math.sqrt(sum(x * x for x in v))""",
      exampleSummary = "Compute vector L2 magnitude, scalar multiplication, and dot product in Python.",
      workingProgram = """import math

v1 = [3.0, 4.0]
v2 = [1.0, 2.0]
alpha = 2.0  # scalar

scaled = [alpha * x for x in v1]
dot_prod = sum(a * b for a, b in zip(v1, v2))
l2_norm = math.sqrt(sum(x ** 2 for x in v1))

print(f"Scalar * v1 = {scaled}")
print(f"Dot product v1 . v2 = {dot_prod}")
print(f"L2 Norm of v1 = {l2_norm:.1f}")""",
      sampleInput = "v1=[3.0, 4.0], v2=[1.0, 2.0], scalar=2.0",
      expectedOutput = """Scalar * v1 = [6.0, 8.0]
Dot product v1 . v2 = 11.0
L2 Norm of v1 = 5.0""",
      lineByLineExplanation = listOf(
        MLLineExplanation("scaled = [alpha * x for x in v1]", "Multiplies every vector coordinate by the scalar 2.0."),
        MLLineExplanation("dot_prod = sum(a * b ...)", "Computes 3*1 + 4*2 = 11.0."),
        MLLineExplanation("l2_norm = math.sqrt(sum(x ** 2 ...))", "Computes sqrt(3^2 + 4^2) = 5.0.")
      ),
      realWorldApplications = listOf(
        "Word embeddings (Word2Vec / sentence vectors) for semantic search",
        "Measuring Euclidean distance between feature vectors in KNN"
      ),
      advantages = listOf(
        "Clean geometric representation of multi-feature samples"
      ),
      disadvantages = listOf(
        "High-dimensional vectors suffer from distance concentration ('curse of dimensionality')"
      ),
      importantPoints = listOf(
        "Vector dot product returns a single scalar number.",
        "Normalize vectors to unit length when direction matters more than magnitude (Cosine Similarity)."
      ),
      practicePrograms = listOf(
        "Compute the L1 (Manhattan) norm of v1 = [3.0, -4.0, 2.0]."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What does a dot product of 0 between two non-zero vectors mean geometrically?",
          "It means the two vectors are orthogonal (90 degrees perpendicular), sharing zero directional alignment."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What is the L2 norm (Euclidean length) of the vector [3, 4]?",
          listOf("7", "5", "12", "1"),
          1,
          "sqrt(3^2 + 4^2) = sqrt(9 + 16) = sqrt(25) = 5."
        )
      )
    ),
    MLLesson(
      id = "ml_t_17", number = 17, module = MLModule.MODULE_3, level = MLLevel.BEGINNER,
      topicName = "Matrices",
      introduction = "When you stack hundreds of customer vectors together into rows and columns, you get a Matrix—the primary spreadsheet structure of Machine Learning.",
      definition = "A Matrix is a rectangular 2-dimensional array of numbers arranged in m rows and n columns, denoted as shape (m, n).",
      detailedExplanation = "In ML, dataset matrix X typically has shape `(n_samples, n_features)` where each row is one sample and each column is one feature. Key operations include Transpose (`A^T`, swapping rows and columns), Matrix Multiplication (`(m, k) @ (k, n) -> (m, n)`), Identity Matrix (`I`), and Inverse (`A^-1`).",
      importantConcepts = listOf(
        "Shape Compatibility: Inner dimensions must match for A @ B -> (m, k) @ (k, n).",
        "Transpose (A^T): Flips shape (m, n) into (n, m).",
        "Identity Matrix (I): Diagonal 1s, acts like multiplying by 1."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Square Matrix", "Equal rows and columns (n x n), such as Covariance and Confusion Matrices."),
        MLClassificationItem("Diagonal & Identity", "Zero off-diagonal entries; Identity has all 1s on diagonal."),
        MLClassificationItem("Symmetric Matrix", "Equals its own transpose (A == A^T), e.g., correlation matrix.")
      ),
      syntax = """# Matrix transpose in pure Python:
transposed = [list(row) for row in zip(*matrix)]""",
      exampleSummary = "Transpose a 2x3 dataset matrix and perform a 2x3 @ 3x1 matrix multiplication in Python.",
      workingProgram = """X = [
    [1, 2, 3],
    [4, 5, 6]
]
W = [
    [10],
    [20],
    [30]
]

X_T = [list(col) for col in zip(*X)]
product = [
    [sum(X[i][k] * W[k][j] for k in range(3)) for j in range(1)]
    for i in range(2)
]
print("X shape: (2, 3), Transpose X^T:", X_T)
print("X @ W result:", product)""",
      sampleInput = "Matrix X (2x3) and weight column matrix W (3x1)",
      expectedOutput = """X shape: (2, 3), Transpose X^T: [[1, 4], [2, 5], [3, 6]]
X @ W result: [[140], [320]]""",
      lineByLineExplanation = listOf(
        MLLineExplanation("zip(*X)", "Pairs elements across rows vertically to compute transpose X^T in one line."),
        MLLineExplanation("sum(X[i][k] * W[k][j] ...)", "Computes dot product of row i of X with column j of W.")
      ),
      realWorldApplications = listOf(
        "Batch forward propagation in neural networks",
        "Confusion matrices and covariance matrices in model diagnostics"
      ),
      advantages = listOf(
        "Allows batching thousands of samples into a single CPU/GPU operation"
      ),
      disadvantages = listOf(
        "Dimension mismatches are one of the most frequent runtime bugs in ML code"
      ),
      importantPoints = listOf(
        "Unlike scalar math, matrix multiplication is NOT commutative: `A @ B != B @ A`.",
        "Verify shapes early using `.shape` in NumPy/Pandas."
      ),
      practicePrograms = listOf(
        "Build a 3x3 Identity matrix in Python using a nested list comprehension."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "If matrix A has shape (5, 3) and matrix B has shape (3, 2), what is the shape of A @ B?",
          "The resulting shape is (5, 2) because the inner dimension 3 cancels out."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What is the shape of the transpose of a (100, 8) feature matrix?",
          listOf("(100, 8)", "(8, 100)", "(8, 8)", "(108, 1)"),
          1,
          "Transposing swaps rows and columns, turning (100, 8) into (8, 100)."
        )
      )
    ),
    MLLesson(
      id = "ml_t_18", number = 18, module = MLModule.MODULE_3, level = MLLevel.BEGINNER,
      topicName = "Probability",
      introduction = "Machine Learning models rarely make 100% certain guesses—instead, classifiers output calibrated probabilities like '87% Spam' or '12% Default Risk'.",
      definition = "Probability measures the likelihood of an event occurring on a scale from 0 (impossible) to 1 (certain). Conditional Probability P(A|B) and Bayes' Theorem form the backbone of probabilistic ML.",
      detailedExplanation = "Bayes' Theorem `P(A|B) = P(B|A) * P(A) / P(B)` lets a model update its belief (Posterior) after seeing new evidence (Likelihood) starting from prior rates (Prior). Naive Bayes classifiers and Logistic Regression predict class probabilities rather than blind guesses.",
      importantConcepts = listOf(
        "0 <= P(E) <= 1 and probabilities over all outcomes sum to 1.",
        "Conditional Probability P(A|B): Probability of A given B already occurred.",
        "Bayes' Theorem: Updates prior belief using observed evidence."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Marginal Probability P(A)", "Probability of a single event without conditions."),
        MLClassificationItem("Joint Probability P(A, B)", "Probability of both A and B happening together."),
        MLClassificationItem("Conditional Probability P(A|B)", "Probability of A given knowledge that B happened.")
      ),
      syntax = """# Bayes Theorem:
p_a_given_b = (p_b_given_a * p_a) / p_b""",
      exampleSummary = "Use Bayes' Theorem in Python to calculate true spam probability given the keyword 'FREE'.",
      workingProgram = """p_spam = 0.20          # 20% of all emails are spam
p_ham = 0.80
p_free_given_spam = 0.75
p_free_given_ham = 0.05

p_free = (p_free_given_spam * p_spam) + (p_free_given_ham * p_ham)
p_spam_given_free = (p_free_given_spam * p_spam) / p_free

print(f"P(FREE) = {p_free:.3f}")
print(f"P(Spam | 'FREE') = {p_spam_given_free*100:.1f}%")""",
      sampleInput = "Prior P(Spam)=0.20, P('FREE'|Spam)=0.75, P('FREE'|Ham)=0.05",
      expectedOutput = """P(FREE) = 0.190
P(Spam | 'FREE') = 78.9%""",
      lineByLineExplanation = listOf(
        MLLineExplanation("p_free = ...", "Law of Total Probability computing overall rate of the word 'FREE'."),
        MLLineExplanation("p_spam_given_free = ...", "Applies Bayes' rule to update spam probability from 20% to 78.9%.")
      ),
      realWorldApplications = listOf(
        "Medical test false-positive probability calculation",
        "Naive Bayes text classification and ROC threshold tuning"
      ),
      advantages = listOf(
        "Quantifies prediction uncertainty so high-risk errors can trigger human review"
      ),
      disadvantages = listOf(
        "Naive independence assumptions can over-estimate extreme confidence scores"
      ),
      importantPoints = listOf(
        "Posterior = (Likelihood * Prior) / Evidence.",
        "Rare base rates (low Prior) heavily affect posterior probability—even for accurate tests."
      ),
      practicePrograms = listOf(
        "Lower p_spam prior to 0.02 (rare spam) and see how P(Spam | 'FREE') changes."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Explain Bayes' Theorem simply.",
          "Bayes' Theorem tells you how to update your prior probability of a hypothesis H after observing new evidence E: P(H|E) = P(E|H) * P(H) / P(E)."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "If two events A and B are independent, what is P(A and B)?",
          listOf("P(A) + P(B)", "P(A) * P(B)", "P(A) / P(B)", "1 - P(A)"),
          1,
          "For independent events, joint probability equals the product P(A) * P(B)."
        )
      )
    ),
    MLLesson(
      id = "ml_t_19", number = 19, module = MLModule.MODULE_3, level = MLLevel.BEGINNER,
      topicName = "Statistics",
      introduction = "Statistics is the lens through which we inspect raw data before trusting any Machine Learning model.",
      definition = "Statistics is the discipline of collecting, summarizing, analyzing, and drawing reliable inferences from numerical datasets.",
      detailedExplanation = "Statistics splits into Descriptive Statistics (summarizing observed features using averages, spread, quantiles, and correlations) and Inferential Statistics (testing hypotheses and estimating population parameters from a sample using confidence intervals and p-values).",
      importantConcepts = listOf(
        "Descriptive Stats: Mean, Median, Variance, IQR.",
        "Inferential Stats: Hypothesis tests, p-value, Confidence Intervals.",
        "Population vs Sample: Always avoid overfitting to small biased samples."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Descriptive Statistics", "Summarizes what is inside the current dataset (center, spread, percentiles)."),
        MLClassificationItem("Inferential Statistics", "Tests whether patterns hold across the broader unseen population.")
      ),
      syntax = """import statistics
min_v, max_v, mean_v = min(data), max(data), statistics.mean(data)""",
      exampleSummary = "Generate a quick 5-number summary (min, Q1, median, Q3, max) + mean in Python.",
      workingProgram = """import statistics

scores = sorted([55, 62, 68, 70, 74, 78, 82, 88, 95])
n = len(scores)
q1 = scores[n // 4]
median = statistics.median(scores)
q3 = scores[(3 * n) // 4]

print(f"Min={scores[0]}, Q1={q1}, Median={median}, Q3={q3}, Max={scores[-1]}")
print(f"Mean={statistics.mean(scores):.2f}, IQR={q3 - q1}")""",
      sampleInput = "scores = [55, 62, 68, 70, 74, 78, 82, 88, 95]",
      expectedOutput = """Min=55, Q1=68, Median=74, Q3=88, Max=95
Mean=74.67, IQR=20""",
      lineByLineExplanation = listOf(
        MLLineExplanation("scores = sorted([...])", "Orders the data to compute positional quartiles."),
        MLLineExplanation("IQR = q3 - q1", "Interquartile Range measures spread of the middle 50% of values.")
      ),
      realWorldApplications = listOf(
        "A/B testing two ML recommendation models on live users",
        "Detecting outlier anomalies using the 1.5 * IQR rule"
      ),
      advantages = listOf(
        "Provides rigorous guardrails against fooling yourself with random noise"
      ),
      disadvantages = listOf(
        "Summary statistics alone can mask bimodal or skewed distributions unless plotted"
      ),
      importantPoints = listOf(
        "Always check spread and quantiles alongside averages.",
        "A low p-value (< 0.05) indicates an observed difference is unlikely under the null hypothesis."
      ),
      practicePrograms = listOf(
        "Detect whether 150 would be an outlier using Q3 + 1.5 * IQR."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What is the Interquartile Range (IQR) and why is it useful in ML preprocessing?",
          "IQR = Q3 - Q1 measures the spread of the middle 50% of data and is used to detect extreme outliers robustly without distortion."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which branch of statistics draws conclusions about a large population from a smaller observed sample?",
          listOf("Descriptive Statistics", "Inferential Statistics", "String Formatting", "Syntax Analysis"),
          1,
          "Inferential Statistics tests hypotheses and generalizes from samples to populations."
        )
      )
    ),
    MLLesson(
      id = "ml_t_20", number = 20, module = MLModule.MODULE_3, level = MLLevel.BEGINNER,
      topicName = "Mean, Median and Mode",
      introduction = "When handling missing values in a dataset, choosing between Mean, Median, or Mode depends directly on column type and outliers.",
      definition = "Mean is the arithmetic average, Median is the middle value of sorted data, and Mode is the most frequently occurring value.",
      detailedExplanation = "Mean uses every value so a single billionaire skews average salary upward. Median ignores extreme outliers, making it ideal for skewed numeric data like house prices or income. Mode works on categorical strings like `'City'` or `'Gender'` where averaging makes no sense.",
      importantConcepts = listOf(
        "Mean: Best for symmetric numeric features without extreme outliers.",
        "Median: Robust center for skewed numeric columns (income, price).",
        "Mode: Best imputation statistic for categorical columns."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Mean (Arithmetic)", "Sum of all numbers divided by count."),
        MLClassificationItem("Median (50th Percentile)", "Middle item (or average of two middle items) after sorting."),
        MLClassificationItem("Mode", "Value appearing with highest frequency.")
      ),
      syntax = """import statistics
m, med, mod = statistics.mean(x), statistics.median(x), statistics.mode(x)""",
      exampleSummary = "Compare how a single extreme salary outlier shifts Mean vs Median in Python.",
      workingProgram = """import statistics

salaries = [35000, 38000, 40000, 42000, 500000]
cities = ["Bengaluru", "Pune", "Bengaluru", "Delhi"]

print(f"Mean Salary   : {statistics.mean(salaries):.1f} (skewed by 500k)")
print(f"Median Salary : {statistics.median(salaries):.1f} (robust center)")
print(f"Mode City     : {statistics.mode(cities)}")""",
      sampleInput = "salaries=[35k, 38k, 40k, 42k, 500k], cities=['Bengaluru', 'Pune', 'Bengaluru', 'Delhi']",
      expectedOutput = """Mean Salary   : 131000.0 (skewed by 500k)
Median Salary : 40000.0 (robust center)
Mode City     : Bengaluru""",
      lineByLineExplanation = listOf(
        MLLineExplanation("statistics.mean(salaries)", "Computes 131,000, heavily pulled upward by 500,000."),
        MLLineExplanation("statistics.median(salaries)", "Picks 40,000, unaffected by the extreme tail."),
        MLLineExplanation("statistics.mode(cities)", "Identifies 'Bengaluru' as the most frequent category.")
      ),
      realWorldApplications = listOf(
        "Missing value imputation (`SimpleImputer(strategy='median')` / `'most_frequent'`)",
        "Reporting typical house prices and salaries"
      ),
      advantages = listOf(
        "Simple, fast O(n) / O(n log n) imputation statistics"
      ),
      disadvantages = listOf(
        "Blind mean imputation shrinks variance and distorts skewed features"
      ),
      importantPoints = listOf(
        "Mean > Median usually signals positive (right) skew.",
        "Use Median for skewed numbers and Mode for text categories."
      ),
      practicePrograms = listOf(
        "Replace 500000 with 45000 and compare Mean and Median again."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "When filling missing values in a House Price column, why prefer Median over Mean?",
          "House prices are typically right-skewed by luxury mansions, so the Median represents a typical home without inflation from outliers."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which measure of central tendency is best for filling missing values in a categorical 'City' column?",
          listOf("Mean", "Median", "Mode", "Standard Deviation"),
          2,
          "Categories cannot be averaged or ordered numerically, so Mode (most frequent) is used."
        )
      )
    ),
    MLLesson(
      id = "ml_t_21", number = 21, module = MLModule.MODULE_3, level = MLLevel.BEGINNER,
      topicName = "Variance and Standard Deviation",
      introduction = "Two classes can have the exact same average score of 70—one tightly clustered at 68–72, another scattered from 20 to 100. Variance and Standard Deviation capture that spread.",
      definition = "Variance is the average squared distance of values from the mean. Standard Deviation (sigma) is the square root of variance, returning spread in the original measurement units.",
      detailedExplanation = "In Machine Learning, Standard Deviation powers Z-Score Standardization `(x - mean) / std` so features measured in tiny decimals (0.01) and huge thousands (50,000) sit on the same scale. Variance also plays a central role in PCA (maximizing retained variance) and Bias-Variance analysis.",
      importantConcepts = listOf(
        "Population Variance: divide by N; Sample Variance (Bessel's correction): divide by N - 1.",
        "Standard Deviation = sqrt(Variance) -> same units as the data.",
        "Zero-variance features carry zero predictive information and can be dropped."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Population Variance (sigma^2)", "Divides squared deviations by N (used by NumPy default ddof=0)."),
        MLClassificationItem("Sample Variance (s^2)", "Divides squared deviations by N - 1 (used by Pandas/statistics.stdev).")
      ),
      syntax = """# Population variance & std:
var = sum((x - mean) ** 2 for x in data) / len(data)
std = math.sqrt(var)""",
      exampleSummary = "Calculate Population Variance, Standard Deviation, and Z-score scaling in Python.",
      workingProgram = """import math

nums = [10, 12, 14, 16, 18]
mean = sum(nums) / len(nums)
pop_var = sum((x - mean) ** 2 for x in nums) / len(nums)
pop_std = math.sqrt(pop_var)
z_scores = [round((x - mean) / pop_std, 2) for x in nums]

print(f"Mean={mean}, Variance={pop_var:.2f}, Std={pop_std:.2f}")
print(f"Z-scores={z_scores}")""",
      sampleInput = "nums = [10, 12, 14, 16, 18]",
      expectedOutput = """Mean=14.0, Variance=8.00, Std=2.83
Z-scores=[-1.41, -0.71, 0.0, 0.71, 1.41]""",
      lineByLineExplanation = listOf(
        MLLineExplanation("pop_var = sum((x - mean) ** 2 ...)/len(nums)", "Averages squared deviations from mean 14.0: (16+4+0+4+16)/5 = 8.0."),
        MLLineExplanation("pop_std = math.sqrt(pop_var)", "Computes sqrt(8.0) = 2.83."),
        MLLineExplanation("(x - mean) / pop_std", "Standardizes values to zero mean and unit standard deviation.")
      ),
      realWorldApplications = listOf(
        "Feature standardization (`StandardScaler`) for SVM, KNN, and Logistic Regression",
        "Anomaly detection (> 3 standard deviations from mean)"
      ),
      advantages = listOf(
        "Essential scale metric across nearly every statistical and ML preprocessing pipeline"
      ),
      disadvantages = listOf(
        "Squaring makes variance sensitive to extreme outliers"
      ),
      importantPoints = listOf(
        "Remember: `np.std(x)` uses ddof=0 while `pd.Series(x).std()` uses ddof=1.",
        "Always save `mean` and `std` from training data to transform test data cleanly."
      ),
      practicePrograms = listOf(
        "Compute sample standard deviation (dividing by len(nums) - 1) and compare with 2.83."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why take the square root of Variance to get Standard Deviation?",
          "Variance is measured in squared units (e.g., dollars squared), whereas Standard Deviation converts spread back into original units (dollars)."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "If a constant value [5, 5, 5, 5] has identical entries, what is its Variance?",
          listOf("5", "1", "0", "25"),
          2,
          "Zero spread from the mean produces a variance of 0."
        )
      )
    ),
    MLLesson(
      id = "ml_t_22", number = 22, module = MLModule.MODULE_3, level = MLLevel.BEGINNER,
      topicName = "Correlation",
      introduction = "How do you know which features strongly move with your target variable—or which two features duplicate each other?",
      definition = "Correlation is a dimensionless statistical metric ranging from -1 to +1 that measures the strength and direction of a relationship between two numerical variables.",
      detailedExplanation = "Pearson Correlation (r) measures linear relationships: +1 means perfect positive rise together (study hours & marks), -1 means perfect inverse movement (speed & travel time), and 0 means no linear relationship. Spearman correlation handles monotonic curved ranks.",
      importantConcepts = listOf(
        "Range: -1.0 <= r <= +1.0.",
        "High feature-target correlation helps predictions; high feature-feature correlation causes multicollinearity.",
        "Correlation != Causation: two trends moving together may share a hidden third cause."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Pearson Correlation (r)", "Measures strength of linear relationship between continuous variables."),
        MLClassificationItem("Spearman Rank Correlation", "Measures monotonic relationship using ranked positions, robust to outliers.")
      ),
      syntax = """# Pearson r = cov(X, Y) / (std(X) * std(Y))""",
      exampleSummary = "Compute exact Pearson Correlation Coefficient r between advertising spend and product sales.",
      workingProgram = """import math

ad_spend = [1, 2, 3, 4, 5]
sales = [10, 20, 30, 40, 50]

mx = sum(ad_spend) / len(ad_spend)
my = sum(sales) / len(sales)
num = sum((x - mx) * (y - my) for x, y in zip(ad_spend, sales))
den = math.sqrt(sum((x - mx) ** 2 for x in ad_spend) * sum((y - my) ** 2 for y in sales))
r = num / den

print(f"Pearson Correlation r = {r:.2f}")""",
      sampleInput = "ad_spend=[1,2,3,4,5], sales=[10,20,30,40,50]",
      expectedOutput = """Pearson Correlation r = 1.00""",
      lineByLineExplanation = listOf(
        MLLineExplanation("num = sum((x - mx) * (y - my) ...)", "Computes numerator proportional to covariance."),
        MLLineExplanation("den = math.sqrt(...)", "Divides by product of standard deviations to bound r within [-1, 1].")
      ),
      realWorldApplications = listOf(
        "Exploratory Data Analysis heatmaps (`df.corr()`)",
        "Feature selection by dropping redundant highly correlated columns"
      ),
      advantages = listOf(
        "Fast, standardized -1 to +1 score comparing any pair of numeric columns"
      ),
      disadvantages = listOf(
        "Pearson r = 0 does NOT rule out strong U-shaped non-linear relationships like y = x^2"
      ),
      importantPoints = listOf(
        "Inspect scatter plots too—Anscombe's Quartet shows identical r can come from completely different shapes.",
        "Correlation never proves causation on its own."
      ),
      practicePrograms = listOf(
        "Reverse `sales` to [50, 40, 30, 20, 10] and confirm Pearson r equals -1.00."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "If Pearson correlation between X and Y is 0, are X and Y guaranteed independent?",
          "No. Pearson r only detects linear correlation; a symmetric relationship like y = x^2 around x in [-2, 2] gives r = 0 despite perfect deterministic dependence."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What does a Pearson Correlation coefficient of r = -0.92 indicate?",
          listOf("No relationship", "Strong negative linear relationship", "Strong positive linear relationship", "A calculation bug"),
          1,
          "Values close to -1 indicate a strong inverse linear relationship."
        )
      )
    ),
    MLLesson(
      id = "ml_t_23", number = 23, module = MLModule.MODULE_3, level = MLLevel.BEGINNER,
      topicName = "Calculus Basics",
      introduction = "How does a Machine Learning model know whether increasing a weight slightly makes predictions better or worse? Calculus provides the compass.",
      definition = "Differential Calculus studies rates of change through derivatives and gradients, telling optimization algorithms which direction reduces model error fastest.",
      detailedExplanation = "A derivative `df/dx` measures the slope of a function at a single point. When a model has multiple weights `w1, w2`, Partial Derivatives measure how loss changes when nudging one weight while holding others fixed. Collecting all partial derivatives creates the Gradient vector pointing uphill—so we step in the opposite (`-gradient`) downhill direction.",
      importantConcepts = listOf(
        "Derivative: Instantaneous slope at a point; 0 at local minima/maxima.",
        "Partial Derivative: Sensitivity of multi-variable loss to one specific weight.",
        "Chain Rule: Propagates errors backward layer-by-layer in Neural Networks."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Ordinary Derivative (df/dx)", "Rate of change for single-parameter functions."),
        MLClassificationItem("Gradient Vector (nabla f)", "Vector of partial derivatives for multi-parameter ML models.")
      ),
      syntax = """# Numerical derivative approximation (finite difference):
slope = (f(x + eps) - f(x - eps)) / (2 * eps)""",
      exampleSummary = "Verify analytical vs numerical derivatives of a quadratic loss curve `L(w) = (w - 3)^2`.",
      workingProgram = """def loss(w):
    return (w - 3.0) ** 2

def exact_grad(w):
    return 2.0 * (w - 3.0)

def numeric_grad(w, eps=1e-5):
    return (loss(w + eps) - loss(w - eps)) / (2 * eps)

for w in [0.0, 3.0, 5.0]:
    print(f"w={w}: exact={exact_grad(w):.3f}, numeric={numeric_grad(w):.3f}")""",
      sampleInput = "w values [0.0, 3.0, 5.0] for L(w) = (w - 3)^2",
      expectedOutput = """w=0.0: exact=-6.000, numeric=-6.000
w=3.0: exact=0.000, numeric=0.000
w=5.0: exact=4.000, numeric=4.000""",
      lineByLineExplanation = listOf(
        MLLineExplanation("exact_grad(w) = 2 * (w - 3)", "Power rule derivative of (w - 3)^2."),
        MLLineExplanation("numeric_grad(w)", "Central finite-difference check commonly used to unit-test backpropagation."),
        MLLineExplanation("w=3.0 -> 0.000", "Slope vanishes at the global minimum w = 3.0.")
      ),
      realWorldApplications = listOf(
        "Automatic differentiation (Autograd) inside PyTorch & TensorFlow",
        "Gradient check verification when implementing custom loss layers"
      ),
      advantages = listOf(
        "Gives exact directional guidance even across millions of parameters"
      ),
      disadvantages = listOf(
        "Non-convex functions have saddle points and local minima where gradient = 0"
      ),
      importantPoints = listOf(
        "The Chain Rule makes Deep Learning backpropagation possible.",
        "At a smooth minimum, the gradient equals zero."
      ),
      practicePrograms = listOf(
        "Check the derivative of L(w) = (2*w - 4)^2 at w = 2.0."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What is the Chain Rule and why does Deep Learning depend on it?",
          "The Chain Rule computes the derivative of nested composite functions f(g(x)) as f'(g(x)) * g'(x), allowing neural nets to pass loss gradients backward from the final layer to earlier layers."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "If the derivative dL/dw at the current weight w is +4.0, which way should Gradient Descent move w to reduce loss L?",
          listOf("Increase w further", "Decrease w (move opposite to the positive slope)", "Set w to infinity", "Freeze w unchanged"),
          1,
          "A positive slope means L increases as w rises, so reducing L requires subtracting lr * gradient."
        )
      )
    ),
    MLLesson(
      id = "ml_t_24", number = 24, module = MLModule.MODULE_3, level = MLLevel.BEGINNER,
      topicName = "Gradient Descent",
      introduction = "Gradient Descent is the workhorse optimization algorithm behind Linear Regression, Logistic Regression, Gradient Boosting, and large Neural Networks.",
      definition = "Gradient Descent is an iterative first-order optimization algorithm that finds model parameters minimizing a differentiable loss function by repeatedly stepping opposite to the gradient.",
      detailedExplanation = "Picture standing blindfolded on a foggy hill trying to reach the valley floor. At each step, you feel the slope beneath your feet (gradient) and take a stride (learning rate `eta`) downhill: `w := w - eta * dL/dw`. Variants trade off speed and stability: Batch GD uses all rows, SGD uses 1 row, and Mini-Batch GD uses small chunks like 32 or 64 rows.",
      importantConcepts = listOf(
        "Update Formula: w_new = w_old - learning_rate * gradient.",
        "Learning Rate (eta): Controls step size per update.",
        "Variants: Batch GD, Stochastic GD (SGD), Mini-Batch GD, Adam."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Batch Gradient Descent", "Computes exact gradient over entire dataset; stable but slow on millions of rows."),
        MLClassificationItem("Stochastic Gradient Descent (SGD)", "Updates weights after 1 random sample; noisy but very fast."),
        MLClassificationItem("Mini-Batch GD", "Best of both worlds using batches of 32–256 rows (standard in DL).")
      ),
      syntax = """# Mini-batch or full-batch update:
w = w - learning_rate * dw
b = b - learning_rate * db""",
      exampleSummary = "Minimize `L(w) = (w - 4)^2` starting at `w = 0` over 6 Gradient Descent steps.",
      workingProgram = """w = 0.0
lr = 0.2

for step in range(1, 7):
    grad = 2.0 * (w - 4.0)
    w = w - lr * grad
    loss = (w - 4.0) ** 2
    print(f"Step {step}: w={w:.4f}, loss={loss:.4f}")""",
      sampleInput = "Initial w=0.0, learning_rate=0.2, target minimum=4.0",
      expectedOutput = """Step 1: w=1.6000, loss=5.7600
Step 2: w=2.5600, loss=2.0736
Step 3: w=3.1360, loss=0.7465
Step 4: w=3.4816, loss=0.2687
Step 5: w=3.6890, loss=0.0967
Step 6: w=3.8134, loss=0.0348""",
      lineByLineExplanation = listOf(
        MLLineExplanation("grad = 2.0 * (w - 4.0)", "Evaluates loss slope at current weight."),
        MLLineExplanation("w = w - lr * grad", "Steps 20% of the negative gradient downhill."),
        MLLineExplanation("loss = (w - 4.0) ** 2", "Confirms monotonic reduction from 16.0 down to 0.0348.")
      ),
      realWorldApplications = listOf(
        "Training Logistic Regression, Neural Nets, and Recommendation Matrix Factorization"
      ),
      advantages = listOf(
        "Scales to millions of parameters and streaming mini-batches where closed-form matrix inversion fails"
      ),
      disadvantages = listOf(
        "Sensitive to feature scaling and learning-rate tuning"
      ),
      importantPoints = listOf(
        "Always scale features (StandardScaler) before Gradient Descent so error bowls stay symmetric.",
        "If loss explodes (`NaN` or growing), lower the learning rate."
      ),
      practicePrograms = listOf(
        "Test `lr = 1.1` on the script above and observe oscillation/divergence!"
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Compare Batch GD, SGD, and Mini-Batch Gradient Descent.",
          "Batch GD computes gradients using all N samples (smooth, slow). SGD updates per 1 sample (noisy, fast). Mini-Batch updates per k samples like 32 or 64, offering fast GPU vectorization and smooth convergence."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What typically happens if the Learning Rate in Gradient Descent is set much too high?",
          listOf("The model converges in 1 epoch accurately", "Updates overshoot the minimum and loss oscillates or diverges", "Python raises a SyntaxError", "Training data doubles"),
          1,
          "Oversized steps bounce past the valley floor, causing instability or divergence."
        )
      )
    )
  )
}
