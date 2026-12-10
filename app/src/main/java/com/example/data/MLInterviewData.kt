package com.example.data

import com.example.model.MLInterviewQuestion

object MLInterviewData {

  val categories: List<String> = listOf(
    "All",
    "Fundamentals",
    "Math & Stats",
    "Preprocessing",
    "Supervised ML",
    "Unsupervised ML",
    "Evaluation & Tuning",
    "Ensembles & Deployment"
  )

  val questions: List<MLInterviewQuestion> = listOf(
    MLInterviewQuestion(
      id = "ml_iq_01", number = 1, category = "Fundamentals",
      question = "Explain AI vs Machine Learning vs Deep Learning concisely.",
      answer = "AI is the broad umbrella of machines performing intelligent tasks (including symbolic rules). Machine Learning is a subset of AI that learns statistical patterns directly from data instead of hand-coded rules. Deep Learning is a specialized subset of ML using multi-layer artificial neural networks to learn hierarchical representations directly from raw images, audio, or text."
    ),
    MLInterviewQuestion(
      id = "ml_iq_02", number = 2, category = "Fundamentals",
      question = "Compare Supervised, Unsupervised, Semi-Supervised, and Reinforcement Learning.",
      answer = "Supervised uses labeled `(X, y)` pairs (Regression/Classification). Unsupervised finds clusters, latent factors, or anomalies on unlabeled `X`. Semi-Supervised leverages small labeled seed sets alongside large unlabeled pools (pseudo-labeling). Reinforcement Learning optimizes sequential action policies through environment rewards and penalties."
    ),
    MLInterviewQuestion(
      id = "ml_iq_03", number = 3, category = "Fundamentals",
      question = "Walk through the end-to-end Machine Learning Life Cycle.",
      answer = "1) Problem framing & success metrics -> 2) Data collection -> 3) EDA, cleaning & Train/Val/Test split -> 4) Feature engineering & leak-free preprocessing pipeline -> 5) Baseline + candidate model training -> 6) CV & hyperparameter tuning -> 7) Frozen holdout test audit -> 8) Deployment, monitoring, and drift retraining."
    ),
    MLInterviewQuestion(
      id = "ml_iq_04", number = 4, category = "Fundamentals",
      question = "Parametric vs Non-Parametric ML models — what is the difference?",
      answer = "Parametric models (Linear/Logistic Regression) assume a fixed mathematical form with a constant parameter count regardless of dataset size `N` (fast inference, higher bias risk). Non-parametric models (KNN, Decision Trees, RBF SVM) let effective complexity grow flexibly with data `N` (lower bias, higher variance risk)."
    ),
    MLInterviewQuestion(
      id = "ml_iq_05", number = 5, category = "Math & Stats",
      question = "Why do ML practitioners often prefer Median over Mean for salary or house-price summaries?",
      answer = "The Mean shifts sharply toward extreme high-value outliers (e.g., one billionaire inflates mean neighborhood wealth). The Median reflects the true 50th-percentile typical observation unaffected by tail extremes.",
      codeExample = """vals = [40, 45, 50, 55, 1000]
mean = sum(vals) / len(vals)
med = sorted(vals)[len(vals) // 2]
print(f"Mean={mean}, Median={med}")"""
    ),
    MLInterviewQuestion(
      id = "ml_iq_06", number = 6, category = "Math & Stats",
      question = "Correlation vs Causation — why does it matter in ML feature selection?",
      answer = "Correlation (`r`) measures linear statistical co-movement, not cause-and-effect (confounders like summer heat drive both ice-cream sales and drowning incidents). A pure predictive model can leverage correlated proxies, whereas causal intervention decisions (pricing, medical treatment) fail if you mistake correlation for causation."
    ),
    MLInterviewQuestion(
      id = "ml_iq_07", number = 7, category = "Math & Stats",
      question = "How does Learning Rate control Gradient Descent convergence?",
      answer = "Weight updates use `w = w - lr * grad`. If `lr` is too small, convergence crawls through thousands of tiny steps or stalls; if `lr` is too large, steps overshoot the loss valley and diverge toward infinity/NaN.",
      codeExample = """w, lr = 0.0, 0.2
for step in range(4):
    grad = 2 * (w - 5.0)
    w -= lr * grad
    print(f"Step {step+1}: w={w:.3f}")"""
    ),
    MLInterviewQuestion(
      id = "ml_iq_08", number = 8, category = "Math & Stats",
      question = "What is the Cosine Similarity vs Euclidean Distance intuition?",
      answer = "Euclidean Distance measures straight-line magnitude difference between coordinates, sensitive to scale/length. Cosine Similarity measures only the angle between vector directions (`-1` to `+1`), ideal for sparse text embeddings or user preferences of varying scale."
    ),
    MLInterviewQuestion(
      id = "ml_iq_09", number = 9, category = "Preprocessing",
      question = "When should you choose One-Hot Encoding vs Ordinal Encoding?",
      answer = "Use One-Hot Encoding for nominal unordered categories (`Red`, `Blue`, `Pune`) so linear/distance estimators never invent fake arithmetic relationships. Use Ordinal Encoding strictly when categories carry genuine rank order (`Low < Medium < High`)."
    ),
    MLInterviewQuestion(
      id = "ml_iq_10", number = 10, category = "Preprocessing",
      question = "Which ML algorithms require Feature Scaling and which do not?",
      answer = "Distance, margin, projection, and gradient models (**KNN, K-Means, SVM, PCA, Linear/Logistic with regularization, Neural Nets**) require feature scaling. Tree-based models (**Decision Tree, Random Forest, XGBoost**) compare single-feature split thresholds and are completely scale-invariant."
    ),
    MLInterviewQuestion(
      id = "ml_iq_11", number = 11, category = "Preprocessing",
      question = "Standardization (`StandardScaler`) vs Normalization (`MinMaxScaler`) — when to pick each?",
      answer = "`MinMaxScaler` compresses data into fixed `[0, 1]` bounds (ideal for image pixels and bounded neural inputs without wild outliers). `StandardScaler` centers data at `mean=0, std=1` without hard bounds, preserving outlier scale cleanly for SVM, PCA, and Logistic/Ridge Regression."
    ),
    MLInterviewQuestion(
      id = "ml_iq_12", number = 12, category = "Preprocessing",
      question = "What is Data Leakage? Give two common real-world causes.",
      answer = "Data Leakage happens when information outside training features—either future post-event outcomes (`late_fee_charged` predicting loan default) or validation/test set distribution stats (`StandardScaler().fit_transform(X_all)` before `train_test_split`)—creeps into training, inflating CV metrics that collapse in production."
    ),
    MLInterviewQuestion(
      id = "ml_iq_13", number = 13, category = "Supervised ML",
      question = "Why does Logistic Regression minimize Binary Cross-Entropy instead of MSE?",
      answer = "Pairing non-linear Sigmoid with MSE yields a non-convex loss landscape containing flat regions with tiny gradients that stall optimization. Pairing Sigmoid with Log Loss (Cross-Entropy) yields a strictly convex surface with steep corrective gradients for confident errors."
    ),
    MLInterviewQuestion(
      id = "ml_iq_14", number = 14, category = "Supervised ML",
      question = "Explain the L1 (Lasso) vs L2 (Ridge) regularization difference geometrically and practically.",
      answer = "L2 (`lambda * sum(w^2)`) shrinks correlated coefficients smoothly toward zero without forcing exact sparsity, stabilizing collinear features (multicollinearity). L1 (`lambda * sum(|w|)`) enforces a diamond constraint whose sharp axes snap weak feature weights to exact `0.0`, performing automatic feature selection."
    ),
    MLInterviewQuestion(
      id = "ml_iq_15", number = 15, category = "Supervised ML",
      question = "Compare Gini Impurity and Entropy in Decision Trees.",
      answer = "Gini (`1 - sum(p^2)`) ranges `[0, 0.5]` binary while Entropy (`-sum(p*log2(p))`) ranges `[0, 1]`. Both select identical splits ~98% of the time; Gini avoids logarithmic computations so it runs faster as Scikit-learn's default."
    ),
    MLInterviewQuestion(
      id = "ml_iq_16", number = 16, category = "Supervised ML",
      question = "Why are Support Vector Machines resilient to non-Support-Vector points, and what is the Kernel Trick?",
      answer = "SVM's decision boundary depends exclusively on boundary Support Vectors sitting on/inside the margin edges; distant interior points exert zero pull. The Kernel Trick evaluates similarity inner products (`RBF`, `Poly`) implicitly in higher-dimensional space without explicitly materializing huge feature expansions."
    ),
    MLInterviewQuestion(
      id = "ml_iq_17", number = 17, category = "Supervised ML",
      question = "What happens when `K` is too small vs too large in K-Nearest Neighbors?",
      answer = "Tiny `K` (`K=1`) makes jagged decision boundaries memorizing noisy outliers (High Variance / Overfitting). Very large `K` averages across huge neighborhoods ignoring local nuance (High Bias / Underfitting)."
    ),
    MLInterviewQuestion(
      id = "ml_iq_18", number = 18, category = "Unsupervised ML",
      question = "How do K-Means, Hierarchical Clustering, and DBSCAN differ in assumptions?",
      answer = "K-Means assumes spherical convex clusters with pre-chosen `K` (fast `O(N*K)`). Hierarchical builds a full multi-resolution Dendrogram without setting `K` upfront (`O(N^2)` memory). DBSCAN detects arbitrary dense shapes automatically and labels sparse outliers `-1` without `K`."
    ),
    MLInterviewQuestion(
      id = "ml_iq_19", number = 19, category = "Unsupervised ML",
      question = "When should PCA be applied, and why must you scale before running it?",
      answer = "Apply PCA when numerous numeric predictors are correlated to compress storage, remove collinearity, or visualize 2D/3D embeddings while retaining e.g. 95% variance. Standardizing beforehand is critical because PCA maximizes raw variance—unscaled large-unit columns (salary in cents) otherwise dominate PC1."
    ),
    MLInterviewQuestion(
      id = "ml_iq_20", number = 20, category = "Evaluation & Tuning",
      question = "Define Precision, Recall, F1 Score, and explain the Precision-Recall Tradeoff.",
      answer = "`Precision = TP/(TP+FP)` measures trustworthiness of positive predictions; `Recall = TP/(TP+FN)` measures capture rate of true positives; `F1 = 2PR/(P+R)` is their harmonic mean. Raising the probability threshold lifts Precision while sacrificing Recall, and lowering it boosts Recall at Precision's expense.",
      codeExample = """tp, fp, fn = 30, 10, 5
prec = tp / (tp + fp)
rec = tp / (tp + fn)
f1 = 2 * prec * rec / (prec + rec)
print(f"P={prec:.2f}, R={rec:.2f}, F1={f1:.4f}")"""
    ),
    MLInterviewQuestion(
      id = "ml_iq_21", number = 21, category = "Evaluation & Tuning",
      question = "Why is ROC-AUC sometimes misleading on 99:1 imbalanced data compared to PR-AUC?",
      answer = "ROC plots TPR vs FPR (`FP / (FP + TN)`). Because `TN` is massive (`99,000`), adding 1,000 False Positives barely nudges FPR (`0.01`) while Precision plunges below `50%`! Precision-Recall AUC ignores `TN`, spotlighting rare positive class quality honestly."
    ),
    MLInterviewQuestion(
      id = "ml_iq_22", number = 22, category = "Evaluation & Tuning",
      question = "Diagnose High Bias vs High Variance using Train and Validation curves.",
      answer = "High Bias (Underfitting) leaves BOTH Training and Validation errors unacceptably high with a narrow gap—fix via higher model capacity or richer features. High Variance (Overfitting) shows tiny Training error alongside steep Validation error (wide gap)—fix via more data, regularization, pruning, or ensembling."
    ),
    MLInterviewQuestion(
      id = "ml_iq_23", number = 23, category = "Evaluation & Tuning",
      question = "GridSearchCV vs RandomizedSearchCV — how do you pick?",
      answer = "Use `GridSearchCV` only on compact 2–3 parameter discrete spaces where every combination matters. Prefer `RandomizedSearchCV` (or Bayesian Optuna) for 4+ continuous parameters because random trials explore far more unique values of the few sensitive hyperparameters under equal compute budgets."
    ),
    MLInterviewQuestion(
      id = "ml_iq_24", number = 24, category = "Ensembles & Deployment",
      question = "Compare Random Forest (Bagging) vs XGBoost (Gradient Boosting).",
      answer = "Random Forest trains independent deep trees in parallel on bootstrap row/feature subsets to cut **Variance**—hard to overfit by adding trees. XGBoost trains regularized shallow trees sequentially against second-order gradients/residuals to slash **Bias**, generally topping tabular accuracy when tuned with Early Stopping."
    ),
    MLInterviewQuestion(
      id = "ml_iq_25", number = 25, category = "Ensembles & Deployment",
      question = "How do you diagnose and mitigate Data Drift vs Concept Drift in production?",
      answer = "Track feature distributions (`PSI`, KS-test) to detect **Data Drift** (`P(X)` shifting as user demographics change) and monitor delayed ground-truth metrics / human labels to spot **Concept Drift** (`P(y|X)` shifting after market shocks). Mitigate via automated alerting, scheduled retraining windows, and shadow A/B rollouts."
    ),
    MLInterviewQuestion(
      id = "ml_iq_26", number = 26, category = "Ensembles & Deployment",
      question = "How do you serialize a Scikit-learn workflow cleanly without Training-Serving Skew?",
      answer = "Bundle every step (`ColumnTransformer`, `SimpleImputer`, `OneHotEncoder`, `StandardScaler`, and estimator) inside a single Scikit-learn `Pipeline`, serialize the full pipeline (`joblib.dump` or `ONNX`), and validate request JSON schemas at inference time."
    )
  )
}
