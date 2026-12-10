package com.example.data

import com.example.model.MLClassificationItem
import com.example.model.MLLesson
import com.example.model.MLLessonInterviewQa
import com.example.model.MLLessonMcq
import com.example.model.MLLevel
import com.example.model.MLLineExplanation
import com.example.model.MLModule

object MLLessonsPart6Data {

  val lessons: List<MLLesson> = listOf(
    // ==================== MODULE 7: SUPERVISED LEARNING (Part 2: Topics 59-63) ====================
    MLLesson(
      id = "ml_t_59", number = 59, module = MLModule.MODULE_7, level = MLLevel.INTERMEDIATE,
      topicName = "K-Nearest Neighbors",
      introduction = "Birds of a feather flock together. K-Nearest Neighbors predicts an unknown point simply by finding the `K` closest labeled neighbors in feature space.",
      definition = "K-Nearest Neighbors (KNN) is a non-parametric, lazy-learning supervised algorithm that stores training observations and predicts new points via distance-weighted or majority voting among the `K` nearest neighbors.",
      detailedExplanation = "KNN performs almost zero computation during `.fit()` ('lazy learner'). At prediction time, it computes distance (Euclidean `sqrt(sum((x - x_i)^2))` or Manhattan `sum(|x - x_i|)`) from the query point to every stored training row, picks the top `K` smallest distances, and returns majority class (or mean target). Smaller `K` (`K=1`) overfits noise; larger `K` smooths boundaries.",
      importantConcepts = listOf(
        "Feature Scaling Is Mandatory: Distance blows up on unscaled features!",
        "Choosing `K`: Prefer odd `K` (`3, 5, 7`) in binary classification to avoid vote ties; tune via cross-validation.",
        "Curse of Dimensionality: Distance loses contrast when features exceed ~20–50 dimensions."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Uniform vs Distance Weights", "`weights='distance'` gives closer neighbors `1/d` voting power."),
        MLClassificationItem("KD-Tree / Ball-Tree / Brute", "Spatial indexing options inside `KNeighborsClassifier`.")
      ),
      syntax = """from sklearn.pipeline import make_pipeline
from sklearn.preprocessing import StandardScaler
from sklearn.neighbors import KNeighborsClassifier
knn = make_pipeline(StandardScaler(), KNeighborsClassifier(n_neighbors=5))""",
      exampleSummary = "Classify a query point `[5, 5]` using Euclidean distance to 5 labeled points with `K = 3`.",
      workingProgram = """import math

train = [
    ([1, 2], 0),
    ([2, 3], 0),
    ([4, 4], 1),
    ([6, 5], 1),
    ([7, 7], 1)
]
query = [5, 5]
K = 3

distances = []
for pt, label in train:
    d = math.hypot(pt[0] - query[0], pt[1] - query[1])
    distances.append((round(d, 3), label, pt))

distances.sort(key=lambda item: item[0])
nearest = distances[:K]
pred = 1 if sum(lbl for _, lbl, _ in nearest) > K / 2 else 0

print("Nearest 3:", nearest)
print("Predicted class:", pred)""",
      sampleInput = "query=[5, 5], K=3 against 5 labeled 2D points",
      expectedOutput = """Nearest 3: [(1.0, 1, [6, 5]), (1.414, 1, [4, 4]), (2.828, 1, [7, 7])]
Predicted class: 1""",
      lineByLineExplanation = listOf(
        MLLineExplanation("math.hypot(pt[0] - query[0], pt[1] - query[1])", "Computes exact Euclidean distance in 2D."),
        MLLineExplanation("distances.sort(...); distances[:K]", "Sorts neighbors ascending by distance and takes closest K = 3 points.")
      ),
      realWorldApplications = listOf(
        "Small-scale recommender systems, missing-value imputation (`KNNImputer`), anomaly proximity checks"
      ),
      advantages = listOf(
        "Zero training assumption about data shape; adapts effortlessly to arbitrary multi-class boundaries"
      ),
      disadvantages = listOf(
        "Slow inference `O(N * d)` on large datasets and high memory usage storing all training points"
      ),
      importantPoints = listOf(
        "Always wrap KNN inside `make_pipeline(StandardScaler(), KNeighborsClassifier(...))`.",
        "Test `K` values using cross-validation rather than guessing."
      ),
      practicePrograms = listOf(
        "Switch distance metric from Euclidean to Manhattan (`abs(pt[0]-q[0]) + abs(pt[1]-q[1])`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why is KNN called a 'Lazy Learner'?",
          "Unlike Logistic Regression or Neural Nets that fit compact weights during `.fit()` and discard raw rows, KNN memorizes the training set and defers distance computation until `.predict()` is called."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What happens to a KNN classifier as `K` increases from `K = 1` toward `K = N`?",
          listOf("Variance increases and model overfits", "Decision boundary gets smoother and bias increases", "Training time explodes exponentially", "Scaling becomes unnecessary"),
          1,
          "`K = 1` overfits individual points (high variance), while large `K` smooths boundaries (higher bias, lower variance)."
        )
      )
    ),
    MLLesson(
      id = "ml_t_60", number = 60, module = MLModule.MODULE_7, level = MLLevel.INTERMEDIATE,
      topicName = "Support Vector Machine",
      introduction = "Not all lines separating two classes are equally safe—a line hugging one point tightly breaks on minor noise. SVM searches for the widest street between classes!",
      definition = "Support Vector Machine (SVM) is a supervised algorithm that finds the optimal separating hyperplane maximizing the geometric margin between classes, anchored solely by boundary points called Support Vectors.",
      detailedExplanation = "For linearly separable points `w . x + b = 0`, margin width equals `2 / ||w||`. Maximizing the margin minimizes `||w||^2` subject to margin constraints. Hyperparameter `C` controls soft-margin slack (larger `C` narrows the street to avoid training errors; smaller `C` widens the street tolerating noise). When classes are non-linearly tangled (circles/spirals), the **Kernel Trick (`RBF`, `Polynomial`)** implicitly maps data into higher dimensions without computing expensive coordinates.",
      importantConcepts = listOf(
        "Maximum Margin Hyperplane & Support Vectors (points on/inside margin edges).",
        "Kernel Trick (`rbf`, `linear`, `poly`): Separates non-linear boundaries implicitly.",
        "Hyperparameters: `C` (error penalty) and `gamma` (RBF influence radius—high gamma can overfit)."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("SVC (`kernel='linear'` vs `'rbf'`) ", "Linear speed for high-dim text vs RBF curved boundaries for dense features."),
        MLClassificationItem("SVR (Support Vector Regression)", "Fits an epsilon-insensitive tube maximizing points within margin `epsilon`.")
      ),
      syntax = """from sklearn.pipeline import make_pipeline
from sklearn.preprocessing import StandardScaler
from sklearn.svm import SVC
svm_clf = make_pipeline(StandardScaler(), SVC(kernel="rbf", C=1.0, gamma="scale"))""",
      exampleSummary = "Compute signed margin distances `w . x + b` and identify Support Vectors with smallest margin.",
      workingProgram = """import math

# Hyperplane: 1.0*x1 + 1.0*x2 - 4.0 = 0  (||w|| = sqrt(2))
w = [1.0, 1.0]
b = -4.0
norm_w = math.hypot(w[0], w[1])

points = [
    ([1, 1], -1),
    ([1.5, 1.5], -1),  # closer negative support vector
    ([2.5, 2.5], +1),  # closer positive support vector
    ([4, 4], +1)
]

for pt, y in points:
    raw = w[0]*pt[0] + w[1]*pt[1] + b
    geo_margin = (y * raw) / norm_w
    sv_tag = " <- Support Vector" if abs(raw) <= 1.0 else ""
    print(f"Point={pt} (y={y:+d}) -> dist={geo_margin:.3f}{sv_tag}")""",
      sampleInput = "4 points evaluated against separating line x1 + x2 - 4 = 0",
      expectedOutput = """Point=[1, 1] (y=-1) -> dist=1.414
Point=[1.5, 1.5] (y=-1) -> dist=0.707 <- Support Vector
Point=[2.5, 2.5] (y=+1) -> dist=0.707 <- Support Vector
Point=[4, 4] (y=+1) -> dist=2.828""",
      lineByLineExplanation = listOf(
        MLLineExplanation("norm_w = math.hypot(w[0], w[1])", "Normalizes weight vector length (`sqrt(2)`) to convert raw decision value into true Euclidean distance."),
        MLLineExplanation("if abs(raw) <= 1.0", "Flags points sitting on the unit margin edges (`|w.x + b| == 1`), which govern the hyperplane.")
      ),
      realWorldApplications = listOf(
        "High-dimensional bioinformatics gene classification, handwritten digit recognition, compact sensor fault detection"
      ),
      advantages = listOf(
        "Excels in high-dimensional small-to-medium datasets and generalizes strongly via maximum margin"
      ),
      disadvantages = listOf(
        "Kernel matrix training scales roughly `O(N^2)` to `O(N^3)`—slow beyond ~100k rows; requires feature scaling"
      ),
      importantPoints = listOf(
        "Deleting non-support-vector points does NOT change the fitted SVM boundary at all!",
        "Set `probability=True` in `SVC` if you need calibrated `.predict_proba()` (adds internal Platt scaling)."
      ),
      practicePrograms = listOf(
        "Verify why `[2.0, 2.0]` lies directly on the decision boundary (`raw == 0.0`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What is the Kernel Trick in SVM?",
          "A mathematical technique that computes inner products `K(x_i, x_j)` (such as Gaussian RBF `exp(-gamma * ||x_i - x_j||^2)`) directly in original space, achieving the separating power of infinite/high-dimensional spaces without constructing huge transformed feature vectors."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "In an RBF-kernel SVM, what happens when both `C` and `gamma` are set very large?",
          listOf("Severe underfitting", "Tight islands around individual points causing overfitting", "Zero support vectors", "Automatic feature scaling"),
          1,
          "Very high `gamma` shrinks each point's influence radius and high `C` penalizes every training error, overfitting tightly around training data."
        )
      )
    ),
    MLLesson(
      id = "ml_t_61", number = 61, module = MLModule.MODULE_7, level = MLLevel.INTERMEDIATE,
      topicName = "Naive Bayes",
      introduction = "Why can an email spam filter train on 100,000 messages in under a second? Naive Bayes combines Bayes' Theorem with a bold, fast independence assumption.",
      definition = "Naive Bayes is a family of probabilistic classifiers applying Bayes' Theorem `P(y | X) proportional to P(y) * product(P(x_i | y))` under the 'naive' assumption that features are conditionally independent given the class label.",
      detailedExplanation = "Even though word pairs like `'free'` and `'money'` clearly correlate in spam emails, multiplying their individual class likelihoods works surprisingly well for classification ranking! To avoid zero-probability multiplication traps (`P(word | Ham) = 0`), **Laplace Smoothing (`alpha = 1.0`)** adds 1 to every word count. Use `MultinomialNB` for word counts/TF-IDF and `GaussianNB` for continuous bell-shaped numeric data.",
      importantConcepts = listOf(
        "Bayes Rule: Posterior `P(y|X) = P(X|y) * P(y) / P(X)`.",
        "Zero-Frequency Fix: Laplace / Additive Smoothing (`alpha=1`).",
        "Log-Sum Trick: Adds log probabilities to prevent floating-point underflow on long documents."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("MultinomialNB", "Best for text classification with word counts or TF-IDF features."),
        MLClassificationItem("GaussianNB", "Models continuous numerical features assuming Gaussian bell distributions per class."),
        MLClassificationItem("BernoulliNB", "Models binary presence/absence (`0/1`) features.")
      ),
      syntax = """from sklearn.naive_bayes import MultinomialNB
nb = MultinomialNB(alpha=1.0).fit(X_train_counts, y_train)""",
      exampleSummary = "Classify an SMS as Spam or Ham using Multinomial Naive Bayes with Laplace Smoothing (`alpha=1`).",
      workingProgram = """# Priors from training set: 4 Spam, 6 Ham (total 10)
p_spam, p_ham = 0.4, 0.6

# Word likelihoods with Laplace smoothing already applied
likelihood_spam = {"free": 0.25, "win": 0.20, "meeting": 0.02}
likelihood_ham  = {"free": 0.04, "win": 0.05, "meeting": 0.20}

msg_words = ["free", "win"]
score_spam = p_spam
score_ham = p_ham
for w in msg_words:
    score_spam *= likelihood_spam[w]
    score_ham *= likelihood_ham[w]

total = score_spam + score_ham
post_spam = score_spam / total
print(f"Unnormalized: Spam={score_spam:.5f}, Ham={score_ham:.5f}")
print(f"Posterior P(Spam | 'free win') = {post_spam:.4f} -> {'SPAM' if post_spam > 0.5 else 'HAM'}")""",
      sampleInput = "Message words = ['free', 'win']",
      expectedOutput = """Unnormalized: Spam=0.02000, Ham=0.00120
Posterior P(Spam | 'free win') = 0.9434 -> SPAM""",
      lineByLineExplanation = listOf(
        MLLineExplanation("score_spam *= likelihood_spam[w]", "Multiplies prior P(Spam) by independent word likelihoods under the Naive assumption."),
        MLLineExplanation("score_spam / (score_spam + score_ham)", "Normalizes unnormalized numerators so probabilities sum cleanly to 1.0 (0.9434).")
      ),
      realWorldApplications = listOf(
        "Real-time email spam filtering, news topic categorization, fast sentiment baselines"
      ),
      advantages = listOf(
        "Blazing fast O(N*d) training, minimal memory, and surprisingly strong on sparse text vectors"
      ),
      disadvantages = listOf(
        "Raw probabilities can be overconfident when correlated features get multiplied twice"
      ),
      importantPoints = listOf(
        "Never use raw probabilities in long text without taking `log()` sums—multiplying 500 small numbers hits `0.0` underflow!",
        "Always keep `alpha > 0` so an unseen vocabulary word doesn't multiply the entire prediction to zero."
      ),
      practicePrograms = listOf(
        "Evaluate the Naive Bayes Spam posterior for `msg_words = ['meeting']` instead."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why is Laplace Smoothing essential in Multinomial Naive Bayes?",
          "Without smoothing (`alpha = 0`), a single unseen word during inference has likelihood 0, wiping out the entire product of all other valid words (`0 * anything = 0`). Adding `alpha = 1` prevents zero likelihoods."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Why is the Naive Bayes algorithm described as 'Naive'?",
          listOf("It cannot handle multi-class labels", "It assumes all input features are conditionally independent given the class label", "It works only without training labels", "It has zero hyperparameters"),
          1,
          "It assumes conditional independence among features (`P(x1, x2 | y) = P(x1 | y) * P(x2 | y)`), even when features correlate in reality."
        )
      )
    ),
    MLLesson(
      id = "ml_t_62", number = 62, module = MLModule.MODULE_7, level = MLLevel.INTERMEDIATE,
      topicName = "Classification Algorithms",
      introduction = "With Logistic Regression, KNN, SVM, Naive Bayes, Decision Trees, and Random Forests in your toolkit, choosing the right classifier becomes a practical engineering skill.",
      definition = "Classification Algorithms are supervised estimators trained to map input vectors `X` to discrete categorical labels (binary, multi-class, or multi-label).",
      detailedExplanation = "Model selection follows data geometry and constraints: start with **Logistic Regression** (or **MultinomialNB** for sparse text) as a fast linear baseline; step up to **Random Forest / Gradient Boosting** for structured tabular datasets with non-linear interactions; try **RBF SVM** for compact high-dimensional numeric datasets; reserve **KNN** for small local similarity problems.",
      importantConcepts = listOf(
        "Binary (2 classes), Multi-class (1-of-K exclusive), Multi-label (multiple independent tags per item).",
        "Linear vs Non-Linear Decision Boundaries.",
        "Probability Calibration vs Hard Label Predictions (`predict_proba` vs `predict`)."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Linear / Probabilistic", "Logistic Regression, LinearSVC, Naive Bayes."),
        MLClassificationItem("Tree & Ensemble", "Decision Tree, Random Forest, Gradient Boosting / XGBoost."),
        MLClassificationItem("Distance & Kernel", "KNN, RBF SVM.")
      ),
      syntax = """# Multi-model comparison skeleton in Scikit-learn
models = {
    "LogReg": LogisticRegression(max_iter=1000),
    "RF": RandomForestClassifier(random_state=42),
    "SVM": SVC(kernel="rbf")
}""",
      exampleSummary = "Compare binary class decision behavior across Linear Threshold vs KNN local voting on a shared evaluation vector.",
      workingProgram = """y_true = [0, 0, 1, 1, 1]
logreg_preds = [0, 0, 1, 0, 1]  # 4/5 = 80%
rf_preds     = [0, 0, 1, 1, 1]  # 5/5 = 100%

def accuracy(truth, preds):
    return round(sum(t == p for t, p in zip(truth, preds)) / len(truth), 2)

scores = {"LogisticRegression": accuracy(y_true, logreg_preds), "RandomForest": accuracy(y_true, rf_preds)}
best_model = max(scores, key=scores.get)

print("Benchmark Accuracy:", scores)
print("Selected Winner:", best_model)""",
      sampleInput = "True labels=[0,0,1,1,1] vs baseline predictions",
      expectedOutput = """Benchmark Accuracy: {'LogisticRegression': 0.8, 'RandomForest': 1.0}
Selected Winner: RandomForest""",
      lineByLineExplanation = listOf(
        MLLineExplanation("accuracy(truth, preds)", "Evaluates multiple candidate classifiers on the exact same held-out ground truth."),
        MLLineExplanation("max(scores, key=scores.get)", "Selects top-performing classifier objectively.")
      ),
      realWorldApplications = listOf(
        "Production model bake-offs comparing latency, interpretability, and F1/ROC-AUC side by side"
      ),
      advantages = listOf(
        "Benchmarking diverse algorithm families reveals whether data is linearly separable or non-linear"
      ),
      disadvantages = listOf(
        "Comparing algorithms without identical CV folds or preprocessing leaks produces unfair winners"
      ),
      importantPoints = listOf(
        "Always establish a `DummyClassifier(strategy='most_frequent')` baseline before celebrating 85% accuracy on imbalanced data!",
        "Balance accuracy against inference latency and explainability requirements."
      ),
      practicePrograms = listOf(
        "Compute majority-class dummy baseline accuracy for `y_true = [0, 0, 0, 0, 1]` (4/5 = 0.80)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "How do Multi-Class and Multi-Label classification differ?",
          "Multi-Class assigns **exactly one** class from 3+ choices (e.g., Cat vs Dog vs Bird -> Softmax), whereas Multi-Label allows **multiple simultaneous** classes per sample (e.g., movie tagged as both `Action` and `Sci-Fi` -> independent Sigmoids)."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which classifier family requires NO feature scaling and naturally handles mixed non-linear feature interactions out of the box?",
          listOf("K-Nearest Neighbors", "RBF SVM", "Random Forest", "Logistic Regression with L2"),
          2,
          "Tree ensembles like Random Forest split single features via rank thresholds and capture interactions without feature scaling."
        )
      )
    ),
    MLLesson(
      id = "ml_t_63", number = 63, module = MLModule.MODULE_7, level = MLLevel.INTERMEDIATE,
      topicName = "Regression Algorithms",
      introduction = "Predicting tomorrow's temperature, house prices, or server CPU load calls for Regression Algorithms rather than discrete class buckets.",
      definition = "Regression Algorithms are supervised estimators designed to predict continuous real-valued outcomes by modeling relationships between predictors `X` and numeric targets `y`.",
      detailedExplanation = "Linear models (**Linear, Ridge, Lasso**) extrapolate cleanly along learned slopes and perform strongly when relationships are roughly additive. **DecisionTreeRegressor** and **RandomForestRegressor** fit piecewise-constant steps that capture curves easily without scaling—though they cannot extrapolate beyond training min/max values! **SVR** minimizes errors outside an epsilon margin.",
      importantConcepts = listOf(
        "Parametric Linear Regressors: Linear, Polynomial + Ridge (L2), Lasso (L1).",
        "Non-Parametric Regressors: Decision Tree Regressor, Random Forest Regressor, Gradient Boosting Regressor, KNN Regressor, SVR.",
        "Extrapolation Limits: Tree regressors clamp flat outside training bounds."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Linear & Regularized", "Fast, interpretable, supports trend extrapolation."),
        MLClassificationItem("Ensemble Trees (RF / XGBoost)", "Top tabular accuracy on complex non-linear interactions.")
      ),
      syntax = """from sklearn.ensemble import RandomForestRegressor
reg = RandomForestRegressor(n_estimators=100, random_state=42).fit(X_train, y_train)""",
      exampleSummary = "Compare Linear Regression vs Mean Tree Leaf predictions and compute Mean Absolute Error (MAE).",
      workingProgram = """y_actual = [100.0, 150.0, 200.0]
linear_pred = [104.0, 148.0, 196.0]
tree_pred   = [110.0, 140.0, 195.0]

def mae(y, y_hat):
    return round(sum(abs(a - b) for a, b in zip(y, y_hat)) / len(y), 2)

print("Linear Regressor MAE:", mae(y_actual, linear_pred))
print("Tree Regressor   MAE:", mae(y_actual, tree_pred))""",
      sampleInput = "Actual=[100, 150, 200] vs Linear & Tree forecasts",
      expectedOutput = """Linear Regressor MAE: 3.33
Tree Regressor   MAE: 8.33""",
      lineByLineExplanation = listOf(
        MLLineExplanation("sum(abs(a - b) ...)", "Computes average absolute error in original target units.")
      ),
      realWorldApplications = listOf(
        "Ride-share ETA estimation, retail demand forecasting, dynamic hotel pricing"
      ),
      advantages = listOf(
        "Combining linear models (trend) with tree models (non-linear residuals) solves diverse numeric tasks"
      ),
      disadvantages = listOf(
        "Using DecisionTreeRegressor alone on growing time-series trends predicts flat ceilings above training maxima"
      ),
      importantPoints = listOf(
        "Check residual plots (`y - y_hat` vs `y_hat`): random cloud = good fit; U-shape = missing non-linear term!",
        "Try `log1p(y)` target transformation on positive heavy-tailed price targets."
      ),
      practicePrograms = listOf(
        "Compute Root Mean Squared Error (RMSE) for `linear_pred` above (`sqrt((16+4+16)/3)`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why does Random Forest Regressor fail to extrapolate linear upward trends?",
          "Each tree leaf predicts the average of training `y` values inside that leaf. Therefore, no Random Forest prediction can ever exceed the maximum `y` seen in the training set!"
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which regressor shrinks weak irrelevant feature weights strictly to `0.0`, acting as built-in feature selection?",
          listOf("Ridge Regression (L2)", "Lasso Regression (L1)", "K-Nearest Neighbors Regressor", "OLS Linear Regression"),
          1,
          "Lasso applies an L1 penalty (`alpha * sum(|w|)`) whose sharp corners push weak coefficients exactly to zero."
        )
      )
    ),

    // ==================== MODULE 8: UNSUPERVISED LEARNING (Topics 64-68) ====================
    MLLesson(
      id = "ml_t_64", number = 64, module = MLModule.MODULE_8, level = MLLevel.INTERMEDIATE,
      topicName = "K-Means Clustering",
      introduction = "What if you have 50,000 customer records with zero labels and want to discover natural buyer segments? K-Means groups similar points into `K` compact clusters automatically.",
      definition = "K-Means Clustering is a centroid-based unsupervised algorithm that partitions data into `K` non-overlapping spherical clusters by minimizing Within-Cluster Sum of Squares (WCSS / Inertia).",
      detailedExplanation = "K-Means alternates two fast steps until centroids stop moving: (1) **Assignment**: Assign each point to its nearest centroid by Euclidean distance; (2) **Update**: Recompute each centroid as the mean vector of its assigned points. Smart initialization (**K-Means++**) spreads starting centroids apart, and the **Elbow Method** + **Silhouette Score** guide choosing `K`.",
      importantConcepts = listOf(
        "Centroid: Arithmetic mean coordinate of all points inside a cluster.",
        "Inertia (WCSS): Sum of squared distances of samples to their closest cluster center.",
        "Elbow Method & Silhouette Score (`-1` to `+1`): Metrics to pick optimal `K`."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("K-Means++ Initialization", "Spreads initial centroids probabilistically to avoid poor local minima."),
        MLClassificationItem("MiniBatchKMeans", "Updates centroids on small random batches for million-row scalability.")
      ),
      syntax = """from sklearn.cluster import KMeans
km = KMeans(n_clusters=3, init="k-means++", n_init=10, random_state=42)
labels = km.fit_predict(X_scaled)""",
      exampleSummary = "Run one full Assignment + Centroid Update iteration of K-Means (`K=2`) on 4 1D points.",
      workingProgram = """points = [2.0, 4.0, 10.0, 12.0]
c1, c2 = 3.0, 9.0  # initial centroids

for step in range(1, 3):
    cluster1 = [x for x in points if abs(x - c1) <= abs(x - c2)]
    cluster2 = [x for x in points if abs(x - c1) > abs(x - c2)]
    new_c1 = sum(cluster1) / len(cluster1)
    new_c2 = sum(cluster2) / len(cluster2)
    print(f"Iter {step}: C1={cluster1} (mean={new_c1}), C2={cluster2} (mean={new_c2})")
    c1, c2 = new_c1, new_c2

wcss = sum((x - c1) ** 2 for x in cluster1) + sum((x - c2) ** 2 for x in cluster2)
print("Final Inertia (WCSS):", wcss)""",
      sampleInput = "points=[2, 4, 10, 12], initial centroids c1=3.0, c2=9.0",
      expectedOutput = """Iter 1: C1=[2.0, 4.0] (mean=3.0), C2=[10.0, 12.0] (mean=11.0)
Iter 2: C1=[2.0, 4.0] (mean=3.0), C2=[10.0, 12.0] (mean=11.0)
Final Inertia (WCSS): 4.0""",
      lineByLineExplanation = listOf(
        MLLineExplanation("abs(x - c1) <= abs(x - c2)", "Assigns each point to the closer cluster centroid."),
        MLLineExplanation("sum(cluster) / len(cluster)", "Recomputes new centroid mean; notice Iter 2 stabilizes cleanly (converged!)."),
        MLLineExplanation("wcss = sum((x - c)^2)", "Sums squared distances inside both clusters: (1+1) + (1+1) = 4.0.")
      ),
      realWorldApplications = listOf(
        "RFM Customer Segmentation, image color quantization (compressing to K palette colors)"
      ),
      advantages = listOf(
        "Linear `O(N * K * iterations)` speed and dead-simple cluster centroid summaries"
      ),
      disadvantages = listOf(
        "You must pick `K` upfront, it is sensitive to outliers & feature scale, and fails on crescent/ring cluster shapes"
      ),
      importantPoints = listOf(
        "ALWAYS standardize features before K-Means because it relies purely on Euclidean distance.",
        "Inertia drops monotonically as `K` increases toward `N`—look for the bend ('elbow'), not the minimum Inertia!"
      ),
      practicePrograms = listOf(
        "Re-run starting from `c1=2.0, c2=4.0` and verify final clusters converge identically."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why does K-Means fail on non-spherical (e.g. crescent or ring-shaped) clusters?",
          "K-Means partitions space strictly by straight Voronoi distance to single center points, assuming equally sized convex blobs. Density-based clustering like DBSCAN handles arbitrary shapes."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "How does the Elbow Method identify a good cluster count `K` in K-Means?",
          listOf("Where Inertia reaches exact 0.0", "At the inflection bend where Inertia reduction slows sharply", "Always K = sqrt(N)", "Maximum Silhouette = -1"),
          1,
          "Beyond the true cluster count, adding more centroids yields diminishing marginal drops in Inertia, forming a visible 'elbow'."
        )
      )
    ),
    MLLesson(
      id = "ml_t_65", number = 65, module = MLModule.MODULE_8, level = MLLevel.INTERMEDIATE,
      topicName = "Hierarchical Clustering",
      introduction = "Sometimes you want a complete family tree showing how sub-clusters merge into larger groups at different resolutions—without guessing `K` beforehand.",
      definition = "Hierarchical Clustering builds a nested tree of clusters (visualized as a **Dendrogram**) either bottom-up (**Agglomerative**) by merging closest pairs or top-down (**Divisive**) by splitting recursively.",
      detailedExplanation = "Agglomerative Clustering starts with every single sample as its own cluster (`N` clusters), repeatedly merges the two closest clusters using a **Linkage** metric (`single` min distance, `complete` max distance, `average`, or `ward` minimizing variance increase), and halts at `N -> 1`. Cutting the Dendrogram horizontally at any height reveals the desired cluster count.",
      importantConcepts = listOf(
        "Agglomerative (bottom-up) vs Divisive (top-down).",
        "Linkage Criteria: `ward` (compact equal clusters), `single` (handles chains), `complete`, `average`.",
        "Dendrogram: Tree diagram showing merge heights/distances."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Ward Linkage", "Merges clusters yielding smallest increase in total within-cluster variance."),
        MLClassificationItem("Single / Complete / Average", "Measures distance between closest, farthest, or average point pairs across two clusters.")
      ),
      syntax = """from sklearn.cluster import AgglomerativeClustering
agg = AgglomerativeClustering(n_clusters=3, linkage="ward")
labels = agg.fit_predict(X_scaled)""",
      exampleSummary = "Perform 2 bottom-up agglomerative merge steps on 1D points `[1, 2, 7, 10]` tracking pairwise distances.",
      workingProgram = """clusters = [[1.0], [2.0], [7.0], [10.0]]

def avg_dist(c1, c2):
    pairs = [abs(a - b) for a in c1 for b in c2]
    return sum(pairs) / len(pairs)

step = 1
while len(clusters) > 2:
    best_pair = None
    best_d = float("inf")
    for i in range(len(clusters)):
        for j in range(i + 1, len(clusters)):
            d = avg_dist(clusters[i], clusters[j])
            if d < best_d:
                best_d = d
                best_pair = (i, j)
    i, j = best_pair
    merged = clusters[i] + clusters[j]
    print(f"Step {step}: Merge {clusters[i]} & {clusters[j]} (dist={best_d:.2f}) -> {merged}")
    clusters = [c for idx, c in enumerate(clusters) if idx not in (i, j)] + [merged]
    step += 1

print("Remaining 2 clusters:", clusters)""",
      sampleInput = "4 singleton clusters [[1.0], [2.0], [7.0], [10.0]] using average linkage",
      expectedOutput = """Step 1: Merge [1.0] & [2.0] (dist=1.00) -> [1.0, 2.0]
Step 2: Merge [7.0] & [10.0] (dist=3.00) -> [7.0, 10.0]
Remaining 2 clusters: [[1.0, 2.0], [7.0, 10.0]]""",
      lineByLineExplanation = listOf(
        MLLineExplanation("avg_dist(c1, c2)", "Computes average-linkage distance across all cross-cluster point pairs."),
        MLLineExplanation("Merge [1.0] & [2.0] (dist=1.00)", "Fuses the closest pair first, then merges [7.0] & [10.0] (dist=3.00) second.")
      ),
      realWorldApplications = listOf(
        "Biological species/gene phylogeny trees and document taxonomy discovery"
      ),
      advantages = listOf(
        "Dendrogram visualizes nested structure clearly and requires no pre-set `K` during tree construction"
      ),
      disadvantages = listOf(
        "High `O(N^2)`–`O(N^3)` time and memory cost makes it unsuitable beyond ~15k–30k samples"
      ),
      importantPoints = listOf(
        "`Ward` linkage works only with Euclidean distances and produces compact clusters.",
        "Note that `AgglomerativeClustering` in sklearn has `.fit_predict()` (no `.predict()` for new points because clusters aren't defined by centroids)."
      ),
      practicePrograms = listOf(
        "Change `avg_dist` to `min(...)` (`Single Linkage`) and run until 1 root cluster remains."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "How do you pick the number of clusters from a Dendrogram?",
          "Look for the tallest vertical stem interval crossed by no horizontal merges—slicing horizontally across the middle of that longest vertical gap yields the clearest cluster separation."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which Hierarchical Clustering linkage minimizes the increase in within-cluster sum-of-squares variance when merging?",
          listOf("Single linkage", "Complete linkage", "Ward linkage", "Manhattan linkage"),
          2,
          "Ward's method picks the merge pair yielding minimum variance increase."
        )
      )
    ),
    MLLesson(
      id = "ml_t_66", number = 66, module = MLModule.MODULE_8, level = MLLevel.INTERMEDIATE,
      topicName = "DBSCAN",
      introduction = "K-Means forces even obvious noise outliers into clusters and breaks on curved shapes. DBSCAN finds dense neighborhoods of any arbitrary shape and labels stray outliers cleanly as `-1`.",
      definition = "DBSCAN (Density-Based Spatial Clustering of Applications with Noise) groups together closely packed points into clusters based on neighborhood radius (`eps`) and minimum neighbor count (`min_samples`), flagging sparse points as noise.",
      detailedExplanation = "DBSCAN classifies every point into three roles: (1) **Core Point**: has at least `min_samples` neighbors within radius `eps`; (2) **Border Point**: fewer than `min_samples` neighbors inside `eps`, but lies within `eps` of a Core Point; (3) **Noise Point (`label = -1`)**: neither Core nor Border. Clusters grow organically along chains of neighboring Core Points!",
      importantConcepts = listOf(
        "Two Hyperparameters: `eps` (radius) and `min_samples` (density threshold).",
        "Automatically determines cluster count—no `K` parameter!",
        "Built-in Anomaly Detection via label `-1`."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Core / Border / Noise Points", "The three density-connectivity point classifications in DBSCAN."),
        MLClassificationItem("HDBSCAN", "Hierarchical extension handling clusters of varying densities smoothly.")
      ),
      syntax = """from sklearn.cluster import DBSCAN
db = DBSCAN(eps=0.5, min_samples=5).fit(X_scaled)
labels = db.labels_  # -1 indicates noise/outliers""",
      exampleSummary = "Classify 1D points into Core vs Noise using `eps = 1.5` and `min_samples = 3` (including self).",
      workingProgram = """points = [1.0, 2.0, 2.5, 10.0, 11.0, 11.5, 30.0]
eps = 1.5
min_samples = 3

for x in points:
    neighbors = [p for p in points if abs(p - x) <= eps]
    is_core = len(neighbors) >= min_samples
    status = "CORE" if is_core else ("NOISE (-1)" if len(neighbors) == 1 else "BORDER/LOW")
    print(f"x={x:4.1f} -> {len(neighbors)} neighbors {neighbors} -> {status}")""",
      sampleInput = "points=[1.0, 2.0, 2.5, 10.0, 11.0, 11.5, 30.0], eps=1.5, min_samples=3",
      expectedOutput = """x= 1.0 -> 3 neighbors [1.0, 2.0, 2.5] -> CORE
x= 2.0 -> 3 neighbors [1.0, 2.0, 2.5] -> CORE
x= 2.5 -> 3 neighbors [1.0, 2.0, 2.5] -> CORE
x=10.0 -> 3 neighbors [10.0, 11.0, 11.5] -> CORE
x=11.0 -> 3 neighbors [10.0, 11.0, 11.5] -> CORE
x=11.5 -> 3 neighbors [10.0, 11.0, 11.5] -> CORE
x=30.0 -> 1 neighbors [30.0] -> NOISE (-1)""",
      lineByLineExplanation = listOf(
        MLLineExplanation("abs(p - x) <= eps", "Counts points within radius 1.5 including x itself."),
        MLLineExplanation("x=30.0 -> 1 neighbors -> NOISE (-1)", "Isolates outlier `30.0` cleanly rather than stretching a centroid toward it.")
      ),
      realWorldApplications = listOf(
        "Geospatial GPS hotspot detection (Uber pickup zones), spatial anomaly & fraud ring clustering"
      ),
      advantages = listOf(
        "Discovers arbitrary non-spherical cluster shapes, resists noise, and requires zero `K` guessing"
      ),
      disadvantages = listOf(
        "Struggles when clusters have vastly different densities (a single `eps` cannot fit both tight and sparse zones)"
      ),
      importantPoints = listOf(
        "Scale features first so `eps` has uniform meaning across axes.",
        "Tune `eps` using a k-distance elbow plot (`min_samples - 1` nearest neighbor distance sorted)."
      ),
      practicePrograms = listOf(
        "Add `4.0` to `points` and check whether `4.0` becomes a Border point connected via `2.5`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What does label `-1` mean in Scikit-learn `DBSCAN.labels_`?",
          "Label `-1` marks Noise / Outlier points that did not meet the `min_samples` density count and were not within `eps` of any Core point."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which pair of hyperparameters configures Scikit-learn's `DBSCAN`?",
          listOf("n_clusters and random_state", "eps and min_samples", "max_depth and n_estimators", "C and gamma"),
          1,
          "DBSCAN uses neighborhood radius `eps` and minimum point count `min_samples`."
        )
      )
    ),
    MLLesson(
      id = "ml_t_67", number = 67, module = MLModule.MODULE_8, level = MLLevel.INTERMEDIATE,
      topicName = "Principal Component Analysis",
      introduction = "Datasets with hundreds of correlated features slow training, clutter plots, and cause overfitting. PCA compresses data into fewer orthogonal axes while keeping maximum information.",
      definition = "Principal Component Analysis (PCA) is an unsupervised linear dimensionality reduction technique that projects correlated features onto orthogonal Principal Components ordered by maximum captured variance.",
      detailedExplanation = "Imagine a tilted diagonal cigar-shaped cloud of 2D points `(height, weight)`. Rotating axes so PC1 runs lengthwise along the cloud captures ~95% of variance in just ONE number, letting you drop PC2 with minimal loss! Mathematically, PCA centers/standardizes data and computes eigenvectors (directions) and eigenvalues (variance magnitudes) of the covariance matrix.",
      importantConcepts = listOf(
        "Always apply `StandardScaler()` BEFORE PCA—otherwise high-unit columns dominate variance!",
        "Explained Variance Ratio: Percentage of total dataset variance retained per component.",
        "Unsupervised Projection: Ignores target labels `y` completely (unlike LDA)."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Standard Linear PCA", "Projects along orthogonal variance axes (`PCA(n_components=0.95)` keeps 95% variance)."),
        MLClassificationItem("Kernel / Incremental PCA", "Handles non-linear manifolds or datasets larger than RAM.")
      ),
      syntax = """from sklearn.decomposition import PCA
from sklearn.pipeline import make_pipeline
pca_pipe = make_pipeline(StandardScaler(), PCA(n_components=0.95))""",
      exampleSummary = "Compute explained variance ratios from covariance eigenvalues and pick components capturing >= 90% variance.",
      workingProgram = """# Suppose a 4-feature standardized dataset yields sorted eigenvalues:
eigenvalues = [2.60, 1.00, 0.30, 0.10]
total_var = sum(eigenvalues)

cum = 0.0
for idx, val in enumerate(eigenvalues, 1):
    ratio = val / total_var
    cum += ratio
    print(f"PC{idx}: eigenvalue={val:.2f}, var_ratio={ratio*100:.1f}%, cumulative={cum*100:.1f}%")""",
      sampleInput = "Covariance eigenvalues = [2.60, 1.00, 0.30, 0.10]",
      expectedOutput = """PC1: eigenvalue=2.60, var_ratio=65.0%, cumulative=65.0%
PC2: eigenvalue=1.00, var_ratio=25.0%, cumulative=90.0%
PC3: eigenvalue=0.30, var_ratio=7.5%, cumulative=97.5%
PC4: eigenvalue=0.10, var_ratio=2.5%, cumulative=100.0%""",
      lineByLineExplanation = listOf(
        MLLineExplanation("total_var = sum(eigenvalues)", "Sums variance = 4.0 across 4 standardized features."),
        MLLineExplanation("PC1 + PC2 cumulative=90.0%", "Reducing 4D -> 2D preserves 90% of dataset information while halving dimensions.")
      ),
      realWorldApplications = listOf(
        "Compressing high-dimensional embeddings into 2D/3D charts, noise filtering, speeding up SVM/KNN training"
      ),
      advantages = listOf(
        "Removes multicollinearity completely (`PC1..PCk` are orthogonal!) and shrinks storage/training time"
      ),
      disadvantages = listOf(
        "New PC axes are weighted mixtures of original columns, losing direct human interpretability"
      ),
      importantPoints = listOf(
        "Fit `StandardScaler` + `PCA` strictly on `X_train`, then `.transform(X_test)`.",
        "`PCA(n_components=0.95)` automatically selects the fewest components explaining 95% variance."
      ),
      practicePrograms = listOf(
        "Verify why PCA on unstandardized `[age (20..60), salary (30k..200k)]` puts 99.9% weight onto salary unless scaled first."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Is PCA a Feature Selection or Feature Extraction technique?",
          "Feature Extraction—PCA creates brand-new synthetic orthogonal axes by linearly combining all original features rather than picking a subset of raw columns."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which preprocessing step must almost always precede PCA on features with different units (e.g., km vs kg)?",
          listOf("Label Encoding", "StandardScaler Standardization", "One-Hot Encoding targets", "Shuffling"),
          1,
          "Because PCA maximizes variance, unscaled features with huge numeric ranges would unfairly hijack PC1."
        )
      )
    ),
    MLLesson(
      id = "ml_t_68", number = 68, module = MLModule.MODULE_8, level = MLLevel.INTERMEDIATE,
      topicName = "Association Rule Learning",
      introduction = "Supermarkets notice customers buying Diapers and Baby Wipes together, or Milk + Bread + Butter. Association Rule Learning mines those frequent 'If A -> Then B' shopping patterns.",
      definition = "Association Rule Learning is an unsupervised rule-based mining technique that discovers frequent item co-occurrences (`{A} -> {B}`) across transactional baskets using **Support**, **Confidence**, and **Lift**.",
      detailedExplanation = "**Support(A)** measures how common item A is across all baskets (`count(A) / N`). **Confidence(A -> B)** measures conditional probability `P(B | A) = Support(A & B) / Support(A)`. Because popular staple items like Water have high confidence even with random items, **Lift(A -> B) = Confidence(A -> B) / Support(B)** measures true correlation (`Lift > 1.0` = genuine positive association!).",
      importantConcepts = listOf(
        "Support(A & B): Fraction of total transactions containing both A and B.",
        "Confidence(A -> B): Fraction of A-baskets that also contain B.",
        "Lift(A -> B): Ratio above random chance (`> 1` positive, `== 1` independent, `< 1` substitute)."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Apriori Algorithm", "Prunes candidate sets using the downward-closure property (subsets of frequent sets must be frequent)."),
        MLClassificationItem("FP-Growth", "Builds a compact Frequent-Pattern Tree to mine rules much faster without generating candidate combinations.")
      ),
      syntax = """# Rule metrics:
support = count(A & B) / total_tx
confidence = count(A & B) / count(A)
lift = confidence / (count(B) / total_tx)""",
      exampleSummary = "Compute Support, Confidence, and Lift for `{Bread} -> {Butter}` across 5 grocery baskets.",
      workingProgram = """baskets = [
    {"Bread", "Milk", "Butter"},
    {"Bread", "Butter"},
    {"Bread", "Eggs"},
    {"Milk", "Cookies"},
    {"Bread", "Butter", "Milk"}
]
n = len(baskets)

cnt_bread = sum("Bread" in b for b in baskets)
cnt_butter = sum("Butter" in b for b in baskets)
cnt_both = sum({"Bread", "Butter"}.issubset(b) for b in baskets)

support = cnt_both / n
confidence = cnt_both / cnt_bread
lift = confidence / (cnt_butter / n)

print(f"Support(Bread & Butter)  : {support:.2f}")
print(f"Confidence(Bread->Butter): {confidence:.2f}")
print(f"Lift(Bread -> Butter)    : {lift:.4f}")""",
      sampleInput = "5 transaction baskets",
      expectedOutput = """Support(Bread & Butter)  : 0.60
Confidence(Bread->Butter): 0.75
Lift(Bread -> Butter)    : 1.2500""",
      lineByLineExplanation = listOf(
        MLLineExplanation("support = cnt_both / n", "3 of 5 baskets contain both Bread & Butter -> Support = 0.60."),
        MLLineExplanation("confidence = 3 / 4", "3 of 4 Bread baskets also buy Butter -> Confidence = 0.75."),
        MLLineExplanation("lift = 0.75 / 0.60", "Lift = 1.25 (> 1.0), proving Bread and Butter co-occur 25% more often than chance.")
      ),
      realWorldApplications = listOf(
        "E-commerce 'Frequently Bought Together' bundles, store shelf layout optimization, medical diagnosis co-occurrence"
      ),
      advantages = listOf(
        "Produces transparent, actionable business rules directly tied to checkout revenue"
      ),
      disadvantages = listOf(
        "Generates thousands of redundant rules if `min_support` is set too low"
      ),
      importantPoints = listOf(
        "Never judge a rule by Confidence alone—always check `Lift > 1.0` to filter trivial staple-item coincidences.",
        "Prefer **FP-Growth** (`mlxtend.frequent_patterns.fpgrowth`) over Apriori on large retail logs."
      ),
      practicePrograms = listOf(
        "Compute Support, Confidence, and Lift for `{Milk} -> {Bread}` on the same 5 baskets."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why can Confidence mislead you without Lift in Market Basket Analysis?",
          "If 90% of shoppers buy Milk anyway, any random rule `{Toothbrush} -> {Milk}` hits ~90% Confidence despite zero real connection (`Lift ≈ 1.0`). Lift divides by `Support(Milk)` to expose false confidence."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What does a `Lift` value strictly greater than `1.0` mean for rule `{A} -> {B}`?",
          listOf("A and B never appear together", "A and B occur together more often than expected by independent chance", "A and B are mutually exclusive substitutes", "Support is negative"),
          1,
          "Lift > 1 indicates positive association above random baseline independence."
        )
      )
    )
  )
}
