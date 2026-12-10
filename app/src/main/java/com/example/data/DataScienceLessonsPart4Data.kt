package com.example.data

import com.example.model.DsClassificationItem
import com.example.model.DsCodeLanguage
import com.example.model.DsLesson
import com.example.model.DsLessonMcq
import com.example.model.DsLevel
import com.example.model.DsLineExplanation
import com.example.model.DsModule

object DataScienceLessonsPart4Data {

  val lessons: List<DsLesson> = listOf(
    // Topic 33
    DsLesson(
      id = "ds_t_33",
      number = 33,
      module = DsModule.ML_AI_PROJECTS,
      level = DsLevel.INTERMEDIATE,
      topicName = "Introduction to Machine Learning",
      introduction = "Machine Learning shifts programming from manually writing `if-else` rules to teaching algorithms generalizable patterns directly from historical examples.",
      definition = "Machine Learning (ML) is a subfield of AI where statistical algorithms learn patterns from experience (`Data`) to improve performance (`Metric`) on a task (`Prediction`) without explicit rule coding.",
      detailedExplanation = "Tom Mitchell formalized ML cleanly: a program learns from Experience `E` on Task `T` measured by Performance `P`. Every ML workflow balances Model Capacity against Generalization: an underfit model is too simple to capture signal; an overfit model memorizes noise in training data and fails on new test users. Controlling bias-variance trade-offs via train/validation splits is the heart of applied ML.",
      classifications = listOf(
        DsClassificationItem("Supervised Learning", "Learns mapping `X -> y` using labeled historical answers.", "Spam classification, price prediction."),
        DsClassificationItem("Unsupervised Learning", "Finds hidden structure inside unlabeled `X` inputs.", "Customer segmentation, PCA compression."),
        DsClassificationItem("Reinforcement Learning", "Agent learns policies via trial, environment state, and reward signals.", "Game playing, robotics navigation.")
      ),
      syntax = """# Classic ML API Lifecycle (Scikit-Learn Style)
model.fit(X_train, y_train)
preds = model.predict(X_test)""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """# Simple Nearest-Threshold Learner from data (fit + predict pattern)
train_hours = [1, 2, 3, 6, 7, 8]
train_pass  = [0, 0, 0, 1, 1, 1]
threshold = (max(h for h, p in zip(train_hours, train_pass) if p == 0) +
             min(h for h, p in zip(train_hours, train_pass) if p == 1)) / 2
test_hours = [2.5, 4.5, 5.0]
preds = [1 if h >= threshold else 0 for h in test_hours]
print(f"Learned decision boundary: {threshold} hrs")
print("Test predictions:", preds)""",
      expectedInput = "Training hours & pass/fail labels -> predict for [2.5, 4.5, 5.0]",
      expectedOutput = """Learned decision boundary: 4.5 hrs
Test predictions: [0, 1, 1]""",
      stepByStepExplanation = listOf(
        DsLineExplanation("threshold = ...", "Fits a boundary midway between highest Fail (3) and lowest Pass (6) -> 4.5."),
        DsLineExplanation("preds = [...]", "Applies learned boundary cleanly to unseen test inputs.")
      ),
      realWorldApplications = listOf(
        "Credit approval, medical risk triage, content moderation, and demand forecasting."
      ),
      advantages = listOf("Discovers subtle multi-feature rules human programmers could never hand-code."),
      disadvantages = listOf("Needs sufficient clean representative data; vulnerable to dataset shift."),
      importantPoints = listOf(
        "Use simple business rules first when 3 `if` statements achieve 98% accuracy cleanly; adopt ML when patterns are too nuanced."
      ),
      practiceQuestions = listOf(
        "Explain the difference between Underfitting (High Bias) and Overfitting (High Variance).",
        "Identify whether predicting tomorrow's temperature from weather history is Supervised or Unsupervised."
      ),
      mcq = DsLessonMcq(
        question = "When a model achieves 99% accuracy on training data but only 58% accuracy on unseen test data, what happened?",
        options = listOf("Underfitting", "Overfitting", "Perfect generalization", "Data normalization"),
        correctIndex = 1,
        explanation = "Overfitting occurs when a model memorizes noise specific to the training set instead of learning patterns that generalize."
      )
    ),

    // Topic 34
    DsLesson(
      id = "ds_t_34",
      number = 34,
      module = DsModule.ML_AI_PROJECTS,
      level = DsLevel.INTERMEDIATE,
      topicName = "Supervised Learning",
      introduction = "Supervised Learning trains on paired inputs and known target answers `(X, y)` to predict categories or continuous quantities on new inputs.",
      definition = "Supervised Learning is the ML paradigm where models learn a function mapping input features `X` to known ground-truth labels `y` by minimizing a prediction loss function.",
      detailedExplanation = "If `y` represents discrete categories ('Fraud' / 'Legit', 'Cat' / 'Dog'), the task is Classification. If `y` is a continuous quantity ($420,000 home price, 24.6 C), the task is Regression. Supervised models require careful human or system-logged labeling, balanced splits, and leak-free evaluation against ground truth.",
      classifications = listOf(
        DsClassificationItem("Regression (Continuous Target)", "Predicts numerical quantities (MSE, RMSE, MAE metrics).", "Linear Regression, Ridge, Gradient Boosting Regressor."),
        DsClassificationItem("Classification (Discrete Class)", "Predicts category probabilities or labels (Accuracy, F1, ROC-AUC).", "Logistic Regression, Random Forest, XGBoost.")
      ),
      syntax = """# Supervised Formula: y_hat = f(X; weights)
loss = mean((y_true - y_pred)^2)   # Minimize loss via fit()""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """# Supervised prediction error computation (MAE vs MSE)
y_true = [100, 150, 200]
y_pred = [110, 140, 220]
errors = [abs(t - p) for t, p in zip(y_true, y_pred)]
mae = sum(errors) / len(errors)
mse = sum((t - p) ** 2 for t, p in zip(y_true, y_pred)) / len(y_true)
print(f"MAE: {mae:.2f} | MSE: {mse:.2f} | RMSE: {mse**0.5:.2f}")""",
      expectedInput = "Actual targets [100, 150, 200] vs predictions [110, 140, 220]",
      expectedOutput = "MAE: 13.33 | MSE: 200.00 | RMSE: 14.14",
      stepByStepExplanation = listOf(
        DsLineExplanation("mae = ...", "Mean Absolute Error averages raw absolute misses `(10 + 10 + 20) / 3 = 13.33`."),
        DsLineExplanation("mse = ...", "Mean Squared Error penalizes larger misses `(100 + 100 + 400) / 3 = 200.00`.")
      ),
      realWorldApplications = listOf(
        "House price valuation, churn prediction, spam filtering, and ETA delivery estimation."
      ),
      advantages = listOf("Clear accuracy metrics and strong predictive reliability when quality labels exist."),
      disadvantages = listOf("Labeling thousands of ground-truth targets can be expensive and slow."),
      importantPoints = listOf(
        "Always inspect whether target labels are already imbalanced before choosing supervised training losses."
      ),
      practiceQuestions = listOf(
        "Classify into Regression or Classification: (a) Email spam check, (b) Predicting house square-foot price.",
        "Why does RMSE penalize large single mistakes more heavily than MAE?"
      ),
      mcq = DsLessonMcq(
        question = "Which requirement strictly defines a Supervised Learning task?",
        options = listOf(
          "No target variable is known beforehand",
          "Training examples are paired with known ground-truth target labels `y`",
          "Only text data can be used",
          "It runs without mathematical loss functions"
        ),
        correctIndex = 1,
        explanation = "Supervised learning relies on input-target pairs `(X, y)` so models can measure and minimize error against known answers."
      )
    ),

    // Topic 35
    DsLesson(
      id = "ds_t_35",
      number = 35,
      module = DsModule.ML_AI_PROJECTS,
      level = DsLevel.INTERMEDIATE,
      topicName = "Unsupervised Learning",
      introduction = "When datasets lack target labels, Unsupervised Learning discovers hidden customer segments, anomalous patterns, and compact low-dimensional representations.",
      definition = "Unsupervised Learning trains on unlabeled input features `X` alone to discover inherent groupings (Clustering), lower-dimensional structure (PCA), or rare anomalies.",
      detailedExplanation = "Marketing teams often hold millions of behavioral logs without pre-assigned persona tags. Unsupervised K-Means clustering groups shoppers with similar frequency and spend into distinct segments ('Bargain Hunters', 'VIP Subscribers'). Similarly, Principal Component Analysis (PCA) projects 100 correlated features into 5 orthogonal summary components while preserving maximum variance.",
      classifications = listOf(
        DsClassificationItem("Clustering", "Groups similar unlabeled data points together.", "K-Means, Hierarchical, DBSCAN."),
        DsClassificationItem("Dimensionality Reduction", "Compresses high-dimensional correlated features into fewer axes.", "PCA, t-SNE, UMAP."),
        DsClassificationItem("Anomaly Detection", "Isolates rare out-of-distribution events cleanly.", "Isolation Forest, One-Class SVM.")
      ),
      syntax = """# Unsupervised fit (No y labels passed!)
clusters = KMeans(n_clusters=3).fit_predict(X_scaled)""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """# Simple 1D PCA Variance & Segment Intuition (No labels y)
spend = [15, 22, 18, 95, 110, 102]
centroid_low = sum(x for x in spend if x < 50) / 3
centroid_high = sum(x for x in spend if x >= 50) / 3
labels = ["Budget" if abs(x - centroid_low) < abs(x - centroid_high) else "VIP" for x in spend]
print("Centroids:", round(centroid_low, 1), round(centroid_high, 1))
print("Discovered segments:", labels)""",
      expectedInput = "Unlabeled customer spend list [15, 22, 18, 95, 110, 102]",
      expectedOutput = """Centroids: 18.3 102.3
Discovered segments: ['Budget', 'Budget', 'Budget', 'VIP', 'VIP', 'VIP']""",
      stepByStepExplanation = listOf(
        DsLineExplanation("centroid_low, centroid_high", "Learns representative centers directly from raw unlabeled spending."),
        DsLineExplanation("labels = [...]", "Assigns each customer to its nearest center cleanly.")
      ),
      realWorldApplications = listOf(
        "Market segmentation, news topic discovery, gene clustering, and sensor intrusion detection."
      ),
      advantages = listOf("Requires zero manual target labeling; uncovers unexpected structure."),
      disadvantages = listOf("Harder to evaluate objectively because no ground-truth label exists—requires domain inspection."),
      importantPoints = listOf(
        "Always scale features (`StandardScaler`) before distance-based K-Means or variance-based PCA."
      ),
      practiceQuestions = listOf(
        "Give two business use cases for Clustering and one for Dimensionality Reduction (PCA).",
        "Why do distance-based clustering algorithms break if `Age (18-70)` and `Salary (30000-200000)` are left unscaled?"
      ),
      mcq = DsLessonMcq(
        question = "Which algorithm is an example of Unsupervised Dimensionality Reduction?",
        options = listOf("Logistic Regression", "Principal Component Analysis (PCA)", "Decision Tree Classifier", "Linear Regression"),
        correctIndex = 1,
        explanation = "PCA compresses high-dimensional unlabeled features onto orthogonal directions of maximum variance."
      )
    ),

    // Topic 36
    DsLesson(
      id = "ds_t_36",
      number = 36,
      module = DsModule.ML_AI_PROJECTS,
      level = DsLevel.INTERMEDIATE,
      topicName = "Classification",
      introduction = "Classification predicts which discrete category an observation belongs to—such as Churn vs Stay, Spam vs Inbox, or Disease Stage A/B/C.",
      definition = "Classification is a supervised learning task that outputs discrete class labels or calibrated probabilities over finite categories via decision boundaries.",
      detailedExplanation = "Binary classification predicts 2 outcomes (`0` or `1`, e.g., Logistic Regression using the sigmoid `1 / (1 + e^-z)` function mapping linear scores into `(0, 1)` probabilities). Multiclass classification selects 1 among 3+ classes (`Softmax` probabilities). Multilabel lets an image carry multiple tags simultaneously (`[Outdoor, Sunset, Beach]`).",
      classifications = listOf(
        DsClassificationItem("Binary Classification", "Exactly 2 mutually exclusive outcomes (0 vs 1).", "Fraud vs Legitimate transaction."),
        DsClassificationItem("Multiclass Classification", "1 chosen category out of 3+ classes via Softmax.", "Handwritten digit 0..9 recognition."),
        DsClassificationItem("Common Algorithms", "Logistic Regression, KNN, Naive Bayes, SVM, Random Forest, Gradient Boosting.", "Logistic Regression gives fast calibrated probabilities.")
      ),
      syntax = """# Logistic Regression Sigmoid Probability
P(y=1 | x) = 1 / (1 + exp(-(w*x + b)))""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """import math

def predict_proba(z):
    return 1.0 / (1.0 + math.exp(-z))

logits = [-2.0, 0.0, 1.5, 3.0]
for z in logits:
    prob = predict_proba(z)
    label = 1 if prob >= 0.5 else 0
    print(f"z={z:>4} -> P(y=1)={prob:.3f} -> Class={label}")""",
      expectedInput = "Linear model logits [-2.0, 0.0, 1.5, 3.0]",
      expectedOutput = """z=-2.0 -> P(y=1)=0.119 -> Class=0
z= 0.0 -> P(y=1)=0.500 -> Class=1
z= 1.5 -> P(y=1)=0.818 -> Class=1
z= 3.0 -> P(y=1)=0.953 -> Class=1""",
      stepByStepExplanation = listOf(
        DsLineExplanation("1.0 / (1.0 + math.exp(-z))", "Sigmoid squashes unbounded scores (-inf..+inf) smoothly into valid probability [0, 1]."),
        DsLineExplanation("label = 1 if prob >= 0.5 else 0", "Applies classification threshold 0.5.")
      ),
      realWorldApplications = listOf(
        "Medical diagnostics, spam filtering, customer churn alerts, and sentiment classification."
      ),
      advantages = listOf("Outputs calibrated probabilities enabling risk-weighted thresholds."),
      disadvantages = listOf("Accuracy alone misleads on imbalanced datasets (e.g., 99% accuracy by always predicting 'No Fraud'!)."),
      importantPoints = listOf(
        "Despite its name, Logistic Regression is a Classification algorithm, NOT a regression algorithm."
      ),
      practiceQuestions = listOf(
        "What output probability does Sigmoid produce when `z = 0`?",
        "Why is Logistic Regression trained with Log Loss (Binary Cross-Entropy) instead of plain Mean Squared Error?"
      ),
      mcq = DsLessonMcq(
        question = "Which activation function converts raw linear scores (`-inf` to `+inf`) into a binary probability between 0 and 1 in Logistic Regression?",
        options = listOf("Modulo", "Sigmoid", "Factorial", "Square Root"),
        correctIndex = 1,
        explanation = "The sigmoid function `1 / (1 + e^-z)` maps every real score smoothly into `(0, 1)`."
      )
    ),

    // Topic 37
    DsLesson(
      id = "ds_t_37",
      number = 37,
      module = DsModule.ML_AI_PROJECTS,
      level = DsLevel.INTERMEDIATE,
      topicName = "Regression",
      introduction = "Regression predicts continuous numerical values—estimating housing prices, crop yield, ad ROI, or server CPU load.",
      definition = "Regression is a supervised learning method that models the functional relationship between input features `X` and a continuous numeric target `y` by minimizing residual errors.",
      detailedExplanation = "Simple Linear Regression fits `y = m*x + b` via Ordinary Least Squares (OLS) minimizing the sum of squared residuals. Multiple Linear Regression extends to multiple predictors (`y = b0 + b1*x1 + b2*x2 + ...`). Regularized versions—Ridge (L2 penalty) and Lasso (L1 penalty, shrinks weak weights to zero)—prevent overfitting when features are correlated. `R^2` (Coefficient of Determination) measures the fraction of variance explained.",
      classifications = listOf(
        DsClassificationItem("Simple & Multiple Linear", "Interpretable linear weighted sum of predictors.", "Salary ~ Experience + Education."),
        DsClassificationItem("Ridge (L2) & Lasso (L1)", "Penalizes large weights to fight overfitting and multicollinearity.", "Lasso sets irrelevant feature weights to 0."),
        DsClassificationItem("Polynomial & Tree Regressors", "Captures non-linear curved patterns cleanly.", "Random Forest Regressor, Gradient Boosting.")
      ),
      syntax = """# Closed-Form Simple Linear Regression Slope (OLS)
m = sum((x_i - mean_x)*(y_i - mean_y)) / sum((x_i - mean_x)^2)
b = mean_y - m * mean_x""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """# Closed-form Linear Regression fit + prediction (House Size vs Price in Lakhs)
sqft = [600, 800, 1000, 1200, 1400]
price = [30, 42, 50, 62, 70]
mx, my = sum(sqft) / len(sqft), sum(price) / len(price)
m = sum((x - mx) * (y - my) for x, y in zip(sqft, price)) / sum((x - mx) ** 2 for x in sqft)
b = my - m * mx
pred_1100 = m * 1100 + b
print(f"Fitted Line: price = {m:.4f}*sqft + {b:.2f}")
print(f"Predicted Price (1100 sqft): {pred_1100:.2f} Lakhs")""",
      secondaryLanguage = DsCodeLanguage.R,
      secondaryCode = """sqft <- c(600, 800, 1000, 1200, 1400)
price <- c(30, 42, 50, 62, 70)
model <- lm(price ~ sqft)
print(predict(model, data.frame(sqft = 1100)))""",
      expectedInput = "5 pairs of house area (sqft) & price (Lakhs)",
      expectedOutput = """Fitted Line: price = 0.0500*sqft + 0.80
Predicted Price (1100 sqft): 55.80 Lakhs""",
      stepByStepExplanation = listOf(
        DsLineExplanation("m = ...", "Computes Ordinary Least Squares slope (0.05 Lakhs per sqft)."),
        DsLineExplanation("b = my - m * mx", "Ensures the regression line passes through centroid `(mean_x, mean_y)`."),
        DsLineExplanation("pred_1100", "Forecasts 55.80 Lakhs cleanly for an unseen 1100 sqft home.")
      ),
      realWorldApplications = listOf(
        "Real estate valuation, electricity demand estimation, dynamic airline pricing."
      ),
      advantages = listOf("Fast closed-form/convex fit; coefficients directly show marginal impact of each feature."),
      disadvantages = listOf("Extrapolating linear lines far outside training range often produces unrealistic predictions."),
      importantPoints = listOf(
        "Check residual plots (`actual - predicted`) for curved patterns or heteroscedasticity (fan shapes).",
        "`Adjusted R^2` penalizes useless extra features whereas plain `R^2` never decreases when adding columns."
      ),
      practiceQuestions = listOf(
        "Explain the difference between Ridge (L2) and Lasso (L1) regularization.",
        "Why is `R^2` insufficient alone without inspecting residuals?"
      ),
      mcq = DsLessonMcq(
        question = "Which regularization technique can shrink weak feature coefficients all the way to EXACTLY zero, performing automatic feature selection?",
        options = listOf("Ridge (L2)", "Lasso (L1)", "K-Means", "Min-Max Scaling"),
        correctIndex = 1,
        explanation = "Lasso's L1 penalty (`alpha * sum(|w|)`) drives unhelpful weights strictly to zero."
      )
    ),

    // Topic 38
    DsLesson(
      id = "ds_t_38",
      number = 38,
      module = DsModule.ML_AI_PROJECTS,
      level = DsLevel.INTERMEDIATE,
      topicName = "Clustering",
      introduction = "Clustering groups similar unlabeled objects together so points inside a cluster resemble one another far more than points across other clusters.",
      definition = "Clustering is an unsupervised learning technique that partitions data into cohesive subgroups based on distance or density similarity without predefined labels.",
      detailedExplanation = "K-Means iteratively places `K` centroids, assigns points to nearest centroid, and recalculates centroid means until convergence; choose `K` via the Elbow Method (inertia plot) and Silhouette Score (`-1` to `+1`). Unlike K-Means (which forces spherical clusters and assigns every outlier), DBSCAN clusters arbitrary shapes by point density and flags sparse noise cleanly.",
      classifications = listOf(
        DsClassificationItem("K-Means (Centroid)", "Fast partitioning into K spherical clusters; requires picking K upfront.", "Customer RFM segments."),
        DsClassificationItem("Hierarchical (Agglomerative)", "Builds a tree dendrogram merging closest clusters bottom-up.", "Taxonomy / gene similarity trees."),
        DsClassificationItem("DBSCAN (Density-Based)", "Finds arbitrary shaped clusters and isolates outlier noise automatically.", "Geospatial hotspot clustering.")
      ),
      syntax = """# Iterative K-Means Cycle
1. Init K centroids -> 2. Assign nearest points -> 3. Recompute centroid means -> Repeat""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """# One full K-Means update iteration in 1D
points = [2, 4, 5, 20, 22, 25]
c1, c2 = 3.0, 21.0
for step in range(2):
    g1 = [p for p in points if abs(p - c1) <= abs(p - c2)]
    g2 = [p for p in points if abs(p - c1) > abs(p - c2)]
    c1, c2 = sum(g1) / len(g1), sum(g2) / len(g2)
    print(f"Iter {step+1}: C1={c1:.2f} {g1} | C2={c2:.2f} {g2}")""",
      expectedInput = "Points [2, 4, 5, 20, 22, 25] with initial centers 3.0 & 21.0",
      expectedOutput = """Iter 1: C1=3.67 [2, 4, 5] | C2=22.33 [20, 22, 25]
Iter 2: C1=3.67 [2, 4, 5] | C2=22.33 [20, 22, 25]""",
      stepByStepExplanation = listOf(
        DsLineExplanation("abs(p - c1) <= abs(p - c2)", "Assigns every point to its nearest centroid."),
        DsLineExplanation("sum(g1) / len(g1)", "Shifts each centroid to cluster mean; stops when assignments stabilize.")
      ),
      realWorldApplications = listOf(
        "Delivery zone hub planning, shopper persona segmentation, document topic grouping."
      ),
      advantages = listOf("K-Means scales linearly to huge datasets with simple interpretation."),
      disadvantages = listOf("K-Means fails on crescent-shaped clusters and gets pulled by extreme outliers."),
      importantPoints = listOf(
        "Use `Silhouette Score` (closer to +1 = tighter, better-separated clusters) alongside the Elbow plot when selecting K."
      ),
      practiceQuestions = listOf(
        "Why does DBSCAN handle irregular shapes and noisy outliers better than K-Means?",
        "What happens in the Elbow plot as K increases up to N (total data points)?"
      ),
      mcq = DsLessonMcq(
        question = "Which metric evaluates how similar an object is to its own cluster compared to other clusters, ranging from -1 to +1?",
        options = listOf("MSE", "Silhouette Score", "Log Loss", "R-Squared"),
        correctIndex = 1,
        explanation = "Silhouette Score near +1 indicates well-matched points far from neighboring clusters."
      )
    ),

    // Topic 39
    DsLesson(
      id = "ds_t_39",
      number = 39,
      module = DsModule.ML_AI_PROJECTS,
      level = DsLevel.INTERMEDIATE,
      topicName = "Decision Trees",
      introduction = "Decision Trees split data hierarchically using crisp readable `if-else` feature questions, forming the building blocks of Random Forests and XGBoost.",
      definition = "A Decision Tree is a supervised non-parametric model that recursively splits datasets into purer subsets by maximizing Information Gain (reducing Gini Impurity or Entropy).",
      detailedExplanation = "At every node, the tree searches features and thresholds to find the cleanest split. Gini Impurity equals `1 - sum(p_k^2)` (`0.0` = 100% pure single class, `0.5` = 50/50 split). Unconstrained trees grow deep until every single noisy point gets its own leaf (severe overfitting!). Pruning via `max_depth` and `min_samples_leaf` keeps trees generalizable—and combining hundreds of trees yields Random Forests and Gradient Boosted Trees.",
      classifications = listOf(
        DsClassificationItem("Gini Impurity vs Entropy", "Gini `1 - sum(p^2)` is slightly faster than Entropy `-sum(p log2 p)` and gives nearly identical trees.", "Both equal 0 on pure nodes."),
        DsClassificationItem("Tree Ensembles", "Random Forest averages diverse bagged trees; XGBoost/LightGBM sequentially correct residual errors.", "State-of-the-art on tabular Data Science.")
      ),
      syntax = """# Gini Impurity Formula
Gini = 1 - (p_0^2 + p_1^2)""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """def gini(counts):
    total = sum(counts)
    return 1.0 - sum((c / total) ** 2 for c in counts if total > 0)

pure_node = [10, 0]
mixed_node = [5, 5]
split_node = [8, 2]
print(f"Pure [10,0]  Gini = {gini(pure_node):.2f}")
print(f"Mixed [5,5]  Gini = {gini(mixed_node):.2f}")
print(f"Split [8,2]  Gini = {gini(split_node):.2f}")""",
      expectedInput = "Class counts inside pure [10, 0], mixed [5, 5], and skewed [8, 2] leaf nodes",
      expectedOutput = """Pure [10,0]  Gini = 0.00
Mixed [5,5]  Gini = 0.50
Split [8,2]  Gini = 0.32""",
      stepByStepExplanation = listOf(
        DsLineExplanation("1.0 - sum((c / total) ** 2)", "Computes probability of misclassifying a random item if labeled by distribution."),
        DsLineExplanation("Pure = 0.00, Mixed = 0.50", "Tree splits pick features reducing weighted child Gini maximally.")
      ),
      realWorldApplications = listOf(
        "Auditable credit underwriting rules and Random Forest / XGBoost tabular Kaggle winners."
      ),
      advantages = listOf("Zero feature scaling required, handles non-linear boundaries, easily visualizable rules."),
      disadvantages = listOf("Single deep trees have high variance—small data changes flip splits completely."),
      importantPoints = listOf(
        "Always constrain tree depth (`max_depth`, `min_samples_leaf`) or use ensembles (Random Forest / LightGBM)."
      ),
      practiceQuestions = listOf(
        "Compute the Gini Impurity of a binary node with 6 positives and 4 negatives.",
        "How does a Random Forest reduce the overfitting weakness of a single Decision Tree?"
      ),
      mcq = DsLessonMcq(
        question = "For a binary classification node, what Gini Impurity value represents a 100% pure single-class leaf?",
        options = listOf("1.0", "0.5", "0.0", "-1.0"),
        correctIndex = 2,
        explanation = "When `p = 1.0` for one class and `0.0` for all others, `1 - (1^2 + 0^2) = 0.0`."
      )
    ),

    // Topic 40
    DsLesson(
      id = "ds_t_40",
      number = 40,
      module = DsModule.ML_AI_PROJECTS,
      level = DsLevel.INTERMEDIATE,
      topicName = "Model Training and Testing",
      introduction = "Never grade your exam with the same questions you studied—proper Train/Validation/Test splits and Cross-Validation verify real-world accuracy.",
      definition = "Model training fits internal parameters on training records, validation tunes hyperparameters cleanly, and testing evaluates final unbiased performance on held-out unseen records.",
      detailedExplanation = "A 3-way split isolates Training (~70%), Validation (~15% for tuning learning rates/depths), and final Test (~15%, touched ONCE!). When datasets are small or medium, K-Fold Cross-Validation divides training data into `K` folds (commonly 5 or 10), training on K-1 folds and validating on the remaining fold repeatedly. Time Series data MUST split strictly chronologically (past trains future—never random shuffle!).",
      classifications = listOf(
        DsClassificationItem("Holdout Split", "Simple Train/Val/Test partition (use Stratified split for imbalanced labels).", "70% Train / 15% Val / 15% Test."),
        DsClassificationItem("K-Fold Cross-Validation", "Averages validation scores across K rotating folds for reliable estimates.", "5-fold StratifiedKFold CV."),
        DsClassificationItem("Time-Based Split", "Chronological split ensuring future rows never leak into past training.", "Train Jan–Sep -> Test Oct–Dec.")
      ),
      syntax = """# 5-Fold Cross Validation Loop Concept
for val_fold in folds[0..4]: train on remaining 4 folds, score on val_fold""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """data = list(range(1, 11))
k = 5
fold_size = len(data) // k
for fold in range(k):
    start, end = fold * fold_size, (fold + 1) * fold_size
    val = data[start:end]
    train = data[:start] + data[end:]
    print(f"Fold {fold+1}: Train={train} | Val={val}")""",
      expectedInput = "10 sorted samples split across 5 folds",
      expectedOutput = """Fold 1: Train=[3, 4, 5, 6, 7, 8, 9, 10] | Val=[1, 2]
Fold 2: Train=[1, 2, 5, 6, 7, 8, 9, 10] | Val=[3, 4]
Fold 3: Train=[1, 2, 3, 4, 7, 8, 9, 10] | Val=[5, 6]
Fold 4: Train=[1, 2, 3, 4, 5, 6, 9, 10] | Val=[7, 8]
Fold 5: Train=[1, 2, 3, 4, 5, 6, 7, 8] | Val=[9, 10]""",
      stepByStepExplanation = listOf(
        DsLineExplanation("val = data[start:end]", "Holds out each 20% chunk once cleanly."),
        DsLineExplanation("train = data[:start] + data[end:]", "Trains on the remaining 80%, guaranteeing every sample is validated once.")
      ),
      realWorldApplications = listOf(
        "Selecting hyperparameters via GridSearchCV without overfitting the final test set."
      ),
      advantages = listOf("Eliminates lucky/unlucky single test-split variance via fold averaging."),
      disadvantages = listOf("Trains the model K times, increasing compute duration K-fold."),
      importantPoints = listOf(
        "Never randomly shuffle Time Series data before splitting—future trends will leak into training!"
      ),
      practiceQuestions = listOf(
        "Explain the difference between a Validation Set and a Test Set.",
        "Why is Stratified K-Fold important when positive cases represent only 3% of records?"
      ),
      mcq = DsLessonMcq(
        question = "When forecasting next month's retail demand, why should you NOT use random K-Fold shuffling?",
        options = listOf(
          "Random shuffling makes numbers negative",
          "It leaks future temporal information into past training folds",
          "K-Fold only supports text columns",
          "It lowers CPU clock frequency"
        ),
        correctIndex = 1,
        explanation = "Time-series validation must respect chronological order (train on past, test on future) to prevent look-ahead leakage."
      )
    ),

    // Topic 41
    DsLesson(
      id = "ds_t_41",
      number = 41,
      module = DsModule.ML_AI_PROJECTS,
      level = DsLevel.INTERMEDIATE,
      topicName = "Model Evaluation",
      introduction = "Accuracy lies when classes are imbalanced—evaluating with Confusion Matrix, Precision, Recall, F1, ROC-AUC, and RMSE protects production safety.",
      definition = "Model evaluation measures prediction quality on unseen test sets using task-specific metrics aligned with false-positive and false-negative business costs.",
      detailedExplanation = "Suppose 99% of credit-card swipes are genuine and 1% are fraud. A broken model predicting 'Genuine' every single time achieves 99% accuracy yet catches ZERO fraud! Inspect the Confusion Matrix `(TP, FP, FN, TN)`: Precision = `TP / (TP + FP)` (when we raise an alert, how often are we right?); Recall = `TP / (TP + FN)` (out of all real frauds, how many did we catch?); F1 is their harmonic mean; ROC-AUC ranks positive vs negative predictions across all probability thresholds.",
      classifications = listOf(
        DsClassificationItem("Precision", "`TP / (TP + FP)`. Critical when false alarms are costly (spam filter blocking real job offers).", "Keep false positives minimal."),
        DsClassificationItem("Recall (Sensitivity)", "`TP / (TP + FN)`. Critical when missing positives is dangerous (cancer screening, fraud).", "Catch almost every positive case."),
        DsClassificationItem("F1-Score & ROC-AUC", "F1 = `2*P*R/(P+R)` balances both; ROC-AUC evaluates threshold-free ranking.", "Compare classifiers cleanly on imbalanced classes.")
      ),
      syntax = """Precision = TP / (TP + FP) | Recall = TP / (TP + FN) | F1 = 2 * P * R / (P + R)""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """tp, fp, fn, tn = 40, 10, 5, 945
accuracy = (tp + tn) / (tp + fp + fn + tn)
precision = tp / (tp + fp)
recall = tp / (tp + fn)
f1 = 2 * precision * recall / (precision + recall)
print(f"Accuracy:  {accuracy:.3f}")
print(f"Precision: {precision:.3f} | Recall: {recall:.3f} | F1: {f1:.3f}")""",
      expectedInput = "Confusion counts: TP=40, FP=10, FN=5, TN=945",
      expectedOutput = """Accuracy:  0.985
Precision: 0.800 | Recall: 0.889 | F1: 0.842""",
      stepByStepExplanation = listOf(
        DsLineExplanation("precision = 40 / (40 + 10)", "Out of 50 positive predictions, 40 were true -> 0.800 Precision."),
        DsLineExplanation("recall = 40 / (40 + 5)", "Out of 45 actual positives, 40 were caught -> 0.889 Recall."),
        DsLineExplanation("f1 = ...", "Harmonic mean equals 0.842—far more honest than raw 98.5% accuracy.")
      ),
      realWorldApplications = listOf(
        "Optimizing high-recall medical triage and high-precision spam classification."
      ),
      advantages = listOf("Confusion Matrix metrics reflect asymmetric dollar/health impact of different error types."),
      disadvantages = listOf("Fixed threshold metrics ignore probability calibration—also check Log Loss / Brier Score."),
      importantPoints = listOf(
        "Always check Precision + Recall (or PR-AUC) alongside Accuracy whenever one class is <20% of data."
      ),
      practiceQuestions = listOf(
        "Which metric (Precision or Recall) matters more in screening passengers for dangerous prohibited items at airport security?",
        "Why is F1-Score a harmonic mean rather than a simple arithmetic average of Precision and Recall?"
      ),
      mcq = DsLessonMcq(
        question = "In screening for a life-threatening disease where missing a sick patient is far worse than ordering a follow-up test, which metric should you prioritize maximizing?",
        options = listOf("True Negatives only", "Recall (Sensitivity)", "Execution Speed", "R-Squared"),
        correctIndex = 1,
        explanation = "Maximizing Recall `TP / (TP + FN)` minimizes dangerous False Negatives (missed patients)."
      )
    )
  )
}
