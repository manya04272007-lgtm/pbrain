package com.example.data

import com.example.model.MLClassificationItem
import com.example.model.MLLesson
import com.example.model.MLLessonInterviewQa
import com.example.model.MLLessonMcq
import com.example.model.MLLevel
import com.example.model.MLLineExplanation
import com.example.model.MLModule

object MLLessonsPart8Data {

  val lessons: List<MLLesson> = listOf(
    // ==================== MODULE 10: ADVANCED MACHINE LEARNING (Topics 82-90) ====================
    MLLesson(
      id = "ml_t_82", number = 82, module = MLModule.MODULE_10, level = MLLevel.ADVANCED,
      topicName = "Ensemble Learning",
      introduction = "Why do Kaggle grandmasters and production tabular systems rarely rely on a single standalone algorithm? Combining diverse models outperforms almost any individual learner!",
      definition = "Ensemble Learning is a machine learning paradigm that trains multiple base learners ('weak' or diverse models) and aggregates their outputs—via voting, averaging, or meta-learning—to achieve higher accuracy and robustness.",
      detailedExplanation = "If 3 independent classifiers each have 70% accuracy, majority voting reaches `P(>=2 right) = 3*(0.7^2*0.3) + 0.7^3 = 78.4%`! Ensemble techniques succeed only when base models exhibit **Diversity** (making mistakes on different samples) through **Bagging** (parallel bootstrap), **Boosting** (sequential residual correction), or **Stacking** (meta-learner).",
      importantConcepts = listOf(
        "Three Main Families: Bagging (variance drop), Boosting (bias drop), Stacking (blending heterogeneous models).",
        "Soft Voting (averaging probabilities) usually beats Hard Voting (counting class labels).",
        "Condorcet Jury Theorem: Independent errors cancel as ensemble size grows."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Voting / Averaging", "`VotingClassifier` combining Logistic Regression + Random Forest + SVM."),
        MLClassificationItem("Stacking (`StackingClassifier`)", "Trains a meta-model on out-of-fold predictions of diverse base models.")
      ),
      syntax = """from sklearn.ensemble import VotingClassifier
vote = VotingClassifier([("lr", lr), ("rf", rf), ("gb", gb)], voting="soft")""",
      exampleSummary = "Compare Soft Voting (probability average) vs Hard Voting across 3 diverse classifiers on a borderline case.",
      workingProgram = """# Class 1 predicted probabilities from [LogReg, RandomForest, SVM]
probs = [0.46, 0.48, 0.90]  # LogReg & RF lean slightly 0; SVM is 90% confident 1!

hard_votes = [1 if p >= 0.5 else 0 for p in probs]
hard_pred = 1 if sum(hard_votes) >= 2 else 0

soft_avg = sum(probs) / len(probs)
soft_pred = 1 if soft_avg >= 0.5 else 0

print(f"Hard votes={hard_votes} -> Pred={hard_pred}")
print(f"Soft avg={soft_avg:.4f} -> Pred={soft_pred}")""",
      sampleInput = "Model probabilities [0.46, 0.48, 0.90] for positive class",
      expectedOutput = """Hard votes=[0, 0, 1] -> Pred=0
Soft avg=0.6133 -> Pred=1""",
      lineByLineExplanation = listOf(
        MLLineExplanation("hard_votes=[0, 0, 1]", "Hard voting ignores probability confidence, voting 0 by two narrow 46%/48% calls."),
        MLLineExplanation("soft_avg=0.6133", "Soft voting preserves calibrated confidence (0.90 pushes average over 0.50 -> Class 1).")
      ),
      realWorldApplications = listOf(
        "Netflix Prize winning ensembles, production credit risk scoring blends"
      ),
      advantages = listOf(
        "Consistently boosts test accuracy and guards against single-model quirks"
      ),
      disadvantages = listOf(
        "Higher inference latency, larger memory footprint, and reduced interpretability"
      ),
      importantPoints = listOf(
        "Always check that base models in a Voting/Stacking ensemble aren't near-identical clones—mix linear + tree + distance models!",
        "Stacking requires `cross_val` out-of-fold base predictions so the meta-model doesn't leak training targets."
      ),
      practicePrograms = listOf(
        "Verify Condorcet accuracy `3*(0.7**2)*0.3 + (0.7**3)` for 3 independent 70% classifiers (`0.784`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Compare Voting vs Stacking ensembles.",
          "Voting averages or takes majority votes across base models with fixed/manual weights, whereas **Stacking** trains a supervised Meta-Learner (e.g. Ridge/Logistic Regression) on out-of-fold base predictions to learn optimal blending weights automatically."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which condition is essential for an Ensemble of classifiers to beat its individual member models?",
          listOf("All base models must make identical errors", "Base models should perform better than random guessing and make diverse/uncorrelated errors", "Every base model must be unscaled Linear Regression", "Training data must have zero features"),
          1,
          "Wisdom of the crowd requires base learners better than random (>50% binary) whose errors are diverse so mistakes cancel out."
        )
      )
    ),
    MLLesson(
      id = "ml_t_83", number = 83, module = MLModule.MODULE_10, level = MLLevel.ADVANCED,
      topicName = "Bagging",
      introduction = "Deep Decision Trees have low bias yet bounce unpredictably whenever a few training rows change. Bagging tames that variance cleanly through parallel bootstrap averaging.",
      definition = "Bagging (**Bootstrap Aggregating**) trains multiple copies of the same base estimator independently in parallel on bootstrapped training datasets (sampled WITH replacement) and averages or votes their predictions.",
      detailedExplanation = "Given `N` training samples, each bootstrap draw samples `N` items with replacement (`N` draws), leaving ~`63.2%` unique rows in-bag and ~`36.8%` out-of-bag (**OOB**). Because individual high-variance models (deep trees) swing in opposite directions across draws, averaging `B` trees cuts variance without raising bias—and runs embarrassingly in parallel across CPU cores.",
      importantConcepts = listOf(
        "Bootstrap Sample: Random sampling of size `N` WITH replacement.",
        "Parallel Independence: Tree 5 does NOT depend on Tree 4 (unlike Boosting!).",
        "Primarily reduces **Variance** of unstable high-variance base learners."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("BaggingClassifier / BaggingRegressor", "Wraps any estimator (`DecisionTree`, `KNN`, etc.) with bootstrap sampling."),
        MLClassificationItem("Pasting (`bootstrap=False`)", "Samples rows WITHOUT replacement instead of bootstrapping.")
      ),
      syntax = """from sklearn.ensemble import BaggingClassifier
from sklearn.tree import DecisionTreeClassifier
bag = BaggingClassifier(estimator=DecisionTreeClassifier(), n_estimators=100, oob_score=True, n_jobs=-1)""",
      exampleSummary = "Simulate deterministic bootstrap draws with replacement and inspect unique vs Out-Of-Bag (OOB) sample coverage.",
      workingProgram = """import random

rng = random.Random(42)
dataset = list(range(10))  # 10 rows indexed 0..9
boot = [rng.choice(dataset) for _ in range(len(dataset))]
in_bag = sorted(set(boot))
oob = sorted(set(dataset) - set(boot))

print("Bootstrap sample:", boot)
print(f"Unique in-bag ({len(in_bag)}/10):", in_bag)
print(f"Out-Of-Bag    ({len(oob)}/10):", oob)""",
      sampleInput = "10 training indices sampled with replacement (seed=42)",
      expectedOutput = """Bootstrap sample: [1, 0, 4, 3, 3, 2, 1, 8, 1, 9]
Unique in-bag (7/10): [0, 1, 2, 3, 4, 8, 9]
Out-Of-Bag    (3/10): [5, 6, 7]""",
      lineByLineExplanation = listOf(
        MLLineExplanation("[rng.choice(dataset) for _ in range(10)]", "Draws 10 items with replacement—notice index `1` appears 3 times while `5, 6, 7` never appear."),
        MLLineExplanation("Out-Of-Bag (3/10): [5, 6, 7]", "Held-out rows `[5, 6, 7]` can validate this tree cleanly for free!")
      ),
      realWorldApplications = listOf(
        "Stabilizing noisy decision-tree pipelines on small/medium sensor or financial datasets"
      ),
      advantages = listOf(
        "Cuts variance sharply, parallelizes cleanly across CPU cores, and offers built-in OOB validation"
      ),
      disadvantages = listOf(
        "Helps very little on low-variance/high-bias learners (bagging Linear Regression barely changes anything)"
      ),
      importantPoints = listOf(
        "Notice Bagging fits deep high-variance base models, whereas Boosting fits shallow high-bias weak learners.",
        "Increasing `n_estimators` in Bagging generally stabilizes accuracy without overfitting."
      ),
      practicePrograms = listOf(
        "Compute average unique coverage across 100 random bootstraps of size `N=1000` (approaches ~63.2%)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why doesn't Bagging help Linear Regression very much compared to Decision Trees?",
          "Linear Regression is a low-variance, structured parametric model—resampling rows slightly produces nearly identical planes. Decision Trees have greedy non-linear splits with high variance, so averaging diverse bootstrap trees delivers huge stability gains."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which key statistical benefit does Bagging provide?",
          listOf("Turns parallel models into sequential residual learners", "Reduces Variance by averaging diverse bootstrap models", "Eliminates missing values automatically", "Forces 100% training precision"),
          1,
          "Bagging targets high-variance models by averaging parallel bootstrapped predictors."
        )
      )
    ),
    MLLesson(
      id = "ml_t_84", number = 84, module = MLModule.MODULE_10, level = MLLevel.ADVANCED,
      topicName = "Boosting",
      introduction = "What if instead of independent trees voting at once, every new tree specifically studies the mistakes the previous team got wrong? That is the genius of **Boosting**.",
      definition = "Boosting is a sequential ensemble technique that converts weak learners (like shallow 1-level Decision Stumps) into a strong model by training each new learner to focus on previous learners' errors.",
      detailedExplanation = "In **AdaBoost (Adaptive Boosting)**, every misclassified training sample receives higher sample weight (`w_i`) before training the next stump, while well-performing stumps earn larger voting alpha (`alpha_m`). **Gradient Boosting** generalizes this to any differentiable loss by fitting each tree to negative gradients (residuals). Unlike Bagging, Boosting runs sequentially and reduces **Bias**!",
      importantConcepts = listOf(
        "Sequential Correction: Model `t` depends directly on mistakes of `1..t-1`.",
        "Weak Learner: Model just slightly better than random (e.g., `max_depth=1` stump or `max_depth=3`).",
        "Targets **Bias** reduction—can overfit if `n_estimators` is too high without shrinkage (`learning_rate`)."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("AdaBoost", "Re-weights misclassified observations iteratively."),
        MLClassificationItem("Gradient Boosting / XGBoost / LightGBM", "Fits trees sequentially to loss residuals/gradients.")
      ),
      syntax = """from sklearn.ensemble import AdaBoostClassifier
ada = AdaBoostClassifier(n_estimators=100, learning_rate=0.5, random_state=42)""",
      exampleSummary = "Trace one AdaBoost weighting round showing misclassified sample weights rising while accurate samples shrink.",
      workingProgram = """import math

# 4 samples starting with equal weight 0.25 each; Stump 1 gets sample 2 WRONG
weights = [0.25, 0.25, 0.25, 0.25]
correct = [True, True, False, True]

err = sum(w for w, ok in zip(weights, correct) if not ok)  # 0.25
alpha = 0.5 * math.log((1 - err) / err)

updated = []
for w, ok in zip(weights, correct):
    updated.append(w * math.exp(-alpha if ok else +alpha))

total = sum(updated)
normalized = [round(w / total, 4) for w in updated]

print(f"Stump error={err:.2f}, voting alpha={alpha:.4f}")
print("Re-weighted samples:", normalized)""",
      sampleInput = "4 equal-weighted rows with 1 misclassification at index 2",
      expectedOutput = """Stump error=0.25, voting alpha=0.5493
Re-weighted samples: [0.1667, 0.1667, 0.5, 0.1667]""",
      lineByLineExplanation = listOf(
        MLLineExplanation("alpha = 0.5 * math.log((1 - err) / err)", "Computes Stump 1's voting authority (0.5493) from weighted error 0.25."),
        MLLineExplanation("[0.1667, 0.1667, 0.5, 0.1667]", "Triples the missed sample's weight to 0.50 so Stump 2 concentrates heavily on fixing it!")
      ),
      realWorldApplications = listOf(
        "Viola-Jones real-time face detection cascades, structured churn & credit scoring"
      ),
      advantages = listOf(
        "Produces top-tier predictive accuracy on tabular datasets by driving down bias"
      ),
      disadvantages = listOf(
        "Sensitive to mislabeled outliers (especially AdaBoost) and trains sequentially rather than purely in parallel"
      ),
      importantPoints = listOf(
        "Lower `learning_rate` (e.g. `0.05–0.1`) paired with Early Stopping prevents Boosting from overfitting.",
        "Bagging vs Boosting: Bagging = parallel + deep trees + cuts Variance; Boosting = sequential + shallow trees + cuts Bias."
      ),
      practicePrograms = listOf(
        "Compute `alpha` when a stronger stump achieves `err = 0.10` (`0.5 * ln(9) ≈ 1.0986`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Key differences between Bagging and Boosting?",
          "(1) **Execution**: Bagging builds independent models in parallel; Boosting builds models sequentially correcting earlier mistakes. (2) **Base Learner**: Bagging uses deep low-bias trees; Boosting uses shallow high-bias trees. (3) **Goal**: Bagging lowers Variance; Boosting lowers Bias."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What happens to training weights of misclassified samples between consecutive AdaBoost rounds?",
          listOf("They are deleted", "Their weights increase so the next weak learner prioritizes them", "Their weights drop to zero", "All samples reset to equal 1/N"),
          1,
          "AdaBoost increases weights on missed examples and decreases weights on correctly solved ones."
        )
      )
    ),
    MLLesson(
      id = "ml_t_85", number = 85, module = MLModule.MODULE_10, level = MLLevel.ADVANCED,
      topicName = "Gradient Boosting",
      introduction = "Instead of tweaking sample weights like AdaBoost, Gradient Boosting turns functional optimization into additive residual chasing—winning structured-data benchmarks worldwide.",
      definition = "Gradient Boosting builds an additive ensemble `F_M(x) = F_0(x) + eta * sum(h_m(x))` sequentially where each new shallow regression tree `h_m` predicts the **pseudo-residuals** (negative gradient of the loss function) left by all prior trees.",
      detailedExplanation = "Under MSE loss, the negative gradient equals the literal residual `r = y - y_hat`! Start with a constant baseline `F_0 = mean(y)`. Tree 1 fits `r_1 = y - F_0`, adding `lr * Tree_1(x)` (`lr = 0.1` shrinkage) to prevent overshooting. Tree 2 fits the smaller remaining residuals `r_2 = y - F_1`, sculpting closer and closer to `y` across 100–1,000 trees.",
      importantConcepts = listOf(
        "Residual Fitting: New tree targets `y - F_{m-1}(x)` (for MSE).",
        "Learning Rate (`eta` / shrinkage): Scales each tree's step (`0.01..0.1`) for smoother generalization.",
        "Stochastic Gradient Boosting (`subsample=0.8`): Trains each tree on 80% rows to prevent overfitting."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("GradientBoostingClassifier / Regressor", "Classic sklearn sequential residual tree booster."),
        MLClassificationItem("HistGradientBoosting", "Histogram-binning acceleration (inspired by LightGBM) built right into sklearn for large datasets.")
      ),
      syntax = """from sklearn.ensemble import HistGradientBoostingRegressor
gbr = HistGradientBoostingRegressor(learning_rate=0.05, max_iter=300, early_stopping=True)""",
      exampleSummary = "Step through Gradient Boosting manually: constant baseline `F0` -> fit residual tree `h1` -> damped update `F1 = F0 + lr * h1`.",
      workingProgram = """y = [40.0, 60.0, 80.0]
f0 = [sum(y) / len(y)] * len(y)  # Baseline prediction: [60, 60, 60]
residuals_0 = [yi - fi for yi, fi in zip(y, f0)]

# Suppose Tree 1 predicts smoothed residuals: [-15.0, 0.0, +15.0]
tree1_pred = [-15.0, 0.0, 15.0]
lr = 0.5
f1 = [fi + lr * hi for fi, hi in zip(f0, tree1_pred)]

mse_0 = sum((yi - fi) ** 2 for yi, fi in zip(y, f0)) / len(y)
mse_1 = sum((yi - fi) ** 2 for yi, fi in zip(y, f1)) / len(y)

print("Baseline F0 :", f0, f"MSE={mse_0:.2f}")
print("Residuals 0 :", residuals_0)
print("Updated  F1 :", f1, f"MSE={mse_1:.2f}")""",
      sampleInput = "Targets y=[40, 60, 80], baseline F0=60, lr=0.5",
      expectedOutput = """Baseline F0 : [60.0, 60.0, 60.0] MSE=266.67
Residuals 0 : [-20.0, 0.0, 20.0]
Updated  F1 : [52.5, 60.0, 67.5] MSE=104.17""",
      lineByLineExplanation = listOf(
        MLLineExplanation("residuals_0 = [yi - fi ...]", "Captures exact errors `[-20, 0, +20]` left by the mean baseline."),
        MLLineExplanation("f1 = [fi + lr * hi ...]", "Nudges predictions toward true values using `lr=0.5`, slicing MSE from 266.67 down to 104.17 in one step.")
      ),
      realWorldApplications = listOf(
        "Click-through ad ranking, surge pricing, credit underwriting, and demand forecasting"
      ),
      advantages = listOf(
        "Flexible across custom losses (MSE, Huber, Log Loss, Quantile) and unmatched tabular accuracy"
      ),
      disadvantages = listOf(
        "Can overfit noisy labels if boosted too many rounds without `early_stopping`"
      ),
      importantPoints = listOf(
        "Smaller `learning_rate` (e.g., `0.03`) needs proportionally more trees (`n_estimators`) paired with validation Early Stopping.",
        "Always check feature scaling is NOT needed—Gradient Boosting uses decision trees internally."
      ),
      practicePrograms = listOf(
        "Compute the new remaining residuals `y - f1` after Step 1 (`[-12.5, 0.0, +12.5]`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "How does Shrinkage (`learning_rate`) improve Gradient Boosting?",
          "Multiplying every tree's contribution by a small `learning_rate` (0.05–0.1) prevents any single tree from overfitting noisy residuals, allowing hundreds of small gentle corrections that generalize much better."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Under Mean Squared Error loss, what target values does each new tree fit in Gradient Boosting Regression?",
          listOf("The original feature means", "The pseudo-residuals `(y - current_prediction)`", "Random bootstrap class labels", "PCA eigenvectors"),
          1,
          "For MSE `(1/2)*(y - F)^2`, the negative gradient is literally `y - F(x)`—the remaining residual error."
        )
      )
    ),
    MLLesson(
      id = "ml_t_86", number = 86, module = MLModule.MODULE_10, level = MLLevel.ADVANCED,
      topicName = "XGBoost",
      introduction = "For nearly a decade, XGBoost (Extreme Gradient Boosting) has dominated competitive tabular machine learning—turning Gradient Boosting into an ultra-fast, regularized powerhouse.",
      definition = "XGBoost is a scalable, regularized Gradient Boosting library introducing second-order (Newton/Hessian) tree optimization, built-in L1/L2 leaf regularization, native sparse/NaN routing, and parallelized split finding.",
      detailedExplanation = "Classic Gradient Boosting uses only first derivatives and builds splits naively. XGBoost optimizes a regularized objective `Loss + gamma*T + 0.5*lambda*sum(w_j^2)` using both first (`g_i`) and second (`h_i`) gradients! Leaf weights compute directly as `w* = -sum(g_i) / (sum(h_i) + lambda)`, while sparsity-aware splits learn automatically whether `NaN` rows go Left or Right.",
      importantConcepts = listOf(
        "Regularization (`reg_lambda` L2, `reg_alpha` L1, `gamma` min split gain): Built directly into tree leaf scoring!",
        "Column Subsampling (`colsample_bytree`) & Row Subsampling (`subsample`): Borrowed from Random Forest for speed & anti-overfitting.",
        "Native `NaN` Handling: Learns default Left/Right direction for missing values per split."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("XGBClassifier / XGBRegressor", "Scikit-learn compatible wrapper (`eval_metric='logloss'`, `early_stopping_rounds`)."),
        MLClassificationItem("Peers: LightGBM & CatBoost", "Leaf-wise fast histograms (LightGBM) and symmetric native-categorical trees (CatBoost).")
      ),
      syntax = """from xgboost import XGBClassifier
xgb = XGBClassifier(n_estimators=500, learning_rate=0.05, max_depth=5, subsample=0.8, reg_lambda=1.0)
xgb.fit(X_train, y_train, eval_set=[(X_val, y_val)], verbose=False)""",
      exampleSummary = "Compute XGBoost's exact regularized optimal leaf weight `w* = -sum(g) / (sum(h) + lambda)` and leaf similarity score.",
      workingProgram = """# Suppose for MSE loss on 3 samples reaching a leaf:
# residuals (y_hat - y) give gradient g_i; second derivative h_i = 1.0 per sample
gradients = [-2.0, -4.0, -2.0]   # sum(g) = -8.0
hessians = [1.0, 1.0, 1.0]       # sum(h) = 3.0
reg_lambda = 1.0                 # L2 penalty on leaf weights

G = sum(gradients)
H = sum(hessians)
optimal_weight = -G / (H + reg_lambda)
similarity_score = (G ** 2) / (H + reg_lambda)

print(f"G={G}, H={H}, lambda={reg_lambda}")
print(f"Optimal Leaf Weight w* = {optimal_weight:.2f}")
print(f"Leaf Similarity Score  = {similarity_score:.2f}")""",
      sampleInput = "Leaf gradients=[-2, -4, -2], hessians=[1, 1, 1], reg_lambda=1.0",
      expectedOutput = """G=-8.0, H=3.0, lambda=1.0
Optimal Leaf Weight w* = 2.00
Leaf Similarity Score  = 16.00""",
      lineByLineExplanation = listOf(
        MLLineExplanation("-G / (H + reg_lambda)", "Shrinks leaf adjustment cleanly (`8.0 / (3 + 1) = 2.00` instead of unregularized `2.67`)."),
        MLLineExplanation("(G ** 2) / (H + reg_lambda)", "XGBoost picks candidate feature splits maximizing Gain = `Sim(L) + Sim(R) - Sim(Parent) - gamma`.")
      ),
      realWorldApplications = listOf(
        "Enterprise fraud scoring, churn propensity models, tabular healthcare & insurance underwriting"
      ),
      advantages = listOf(
        "Unmatched tabular benchmark accuracy, handles `NaN` natively, histogram GPU/multi-core speed"
      ),
      disadvantages = listOf(
        "Many tuning knobs (`max_depth`, `min_child_weight`, `subsample`, `colsample_bytree`, `lambda`, `gamma`)"
      ),
      importantPoints = listOf(
        "Set `tree_method='hist'` for massive speedups on datasets > 10k rows.",
        "XGBoost outperforms Deep Learning on most structured tabular datasets under ~10M rows."
      ),
      practicePrograms = listOf(
        "Increase `reg_lambda` from `1.0` to `5.0` and verify how optimal leaf weight shrinks from `2.00` to `1.00`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What makes XGBoost faster and less prone to overfitting than traditional `GradientBoostingClassifier`?",
          "XGBoost introduces built-in L1/L2/gamma leaf regularization, exact second-order Taylor approximations (`g` and `h`), column subsampling (`colsample_bytree`), missing-value default routing, and block-parallelized histogram split finding."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "How does XGBoost treat missing (`NaN`) numerical values during training?",
          listOf("Crashes with ValueError unless SimpleImputer runs first", "Drops entire columns containing any NaN", "Learns an optimal default branch direction (Left or Right) per split", "Replaces NaN with -9999 always"),
          2,
          "Sparsity-aware split finding evaluates putting missing entries Left vs Right at every split and stores the higher-gain default direction."
        )
      )
    ),
    MLLesson(
      id = "ml_t_87", number = 87, module = MLModule.MODULE_10, level = MLLevel.ADVANCED,
      topicName = "Feature Engineering",
      introduction = "'Applied Machine Learning is basically Feature Engineering.' — Andrew Ng. Clever domain features turn weak linear models into winners without changing algorithms.",
      definition = "Feature Engineering is the creative, domain-driven process of creating, transforming, combining, or selecting informative predictors from raw columns to reveal patterns clearly to ML models.",
      detailedExplanation = "Examples: converting raw `dob` into `age`, turning GPS `(lat, lon)` into `distance_to_city_center`, deriving financial ratios like `debt_to_income = loan / income`, extracting `day_of_week` + cyclical sin/cos from timestamps, and creating group aggregations (`user_avg_spend_30d`). After generation, **Feature Selection** (`SelectKBest`, Lasso, RF Importance, Permutation Importance) drops noisy redundant features.",
      importantConcepts = listOf(
        "Domain Ratios & Interactions (`price_per_sqft = price / sqft`, `bmi = weight / height^2`).",
        "Temporal Features (`hour`, `is_weekend`, rolling lag means).",
        "Feature Selection: Filter (correlation/Mutual Info), Wrapper (RFE), Embedded (Lasso/RF Importance)."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Domain & Mathematical Features", "Ratios, differences, counts, and interaction terms."),
        MLClassificationItem("Selection Methods", "Filter (`mutual_info_classif`), Wrapper (`RFECV`), Embedded (`Lasso` / Tree importance).")
      ),
      syntax = """df["debt_to_income"] = df["loan_amount"] / (df["income"] + 1e-6)
df["is_weekend"] = df["day_of_week"].isin([5, 6]).astype(int)""",
      exampleSummary = "Engineer domain ratio features (`bmi` and `income_per_person`) from raw patient/loan attributes cleanly.",
      workingProgram = """applicants = [
    {"name": "Asha", "loan": 24000, "income": 80000, "dependents": 3},
    {"name": "Ravi", "loan": 45000, "income": 60000, "dependents": 0}
]

for app in applicants:
    dti = round(app["loan"] / app["income"], 3)
    per_capita_inc = round(app["income"] / (1 + app["dependents"]), 2)
    risk_flag = "HIGH" if dti > 0.5 else "LOW"
    print(f"{app['name']}: DTI={dti}, Income/Person=${'$'}{per_capita_inc}, Risk={risk_flag}")""",
      sampleInput = "2 raw loan applications [loan, income, dependents]",
      expectedOutput = """Asha: DTI=0.3, Income/Person=$20000.0, Risk=LOW
Ravi: DTI=0.75, Income/Person=$60000.0, Risk=HIGH""",
      lineByLineExplanation = listOf(
        MLLineExplanation("app['loan'] / app['income']", "Computes Debt-To-Income ratio—far more predictive of default than loan or income separately!"),
        MLLineExplanation("1 + app['dependents']", "Safely divides income across household size without zero-division errors.")
      ),
      realWorldApplications = listOf(
        "Banking credit risk ratios (`utilization`, `DTI`), e-commerce cart abandonment velocity features"
      ),
      advantages = listOf(
        "Often yields larger accuracy leaps than hyperparameter tuning alone"
      ),
      disadvantages = listOf(
        "Poorly engineered target aggregations leak future info if computed across the full dataset before splitting!"
      ),
      importantPoints = listOf(
        "Always check for division-by-zero (`+ 1e-6` or `+ 1` where natural).",
        "Beware **Target Leakage**: never build a feature using post-event columns unavailable at prediction time!"
      ),
      practicePrograms = listOf(
        "Add cyclical encoding `sin(2*pi*hour/24)` for `hour = 6` (`1.0`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Give two ways to validate whether a newly engineered feature actually helps your model.",
          "(1) Compare 5-fold Cross-Validation metric with vs without the feature, and (2) Inspect Permutation Importance on the validation fold (never trust raw Gini impurity importance alone on high-cardinality columns)."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which of the following is an example of dangerous Target Leakage in Feature Engineering?",
          listOf("Dividing loan_amount by annual_income", "Using 'late_fee_charged' to predict whether a brand-new applicant will default next year", "Extracting month from application_date", "Applying log1p to salary"),
          1,
          "`late_fee_charged` only exists AFTER default/late payment has already happened—it won't exist at application decision time!"
        )
      )
    ),
    MLLesson(
      id = "ml_t_88", number = 88, module = MLModule.MODULE_10, level = MLLevel.ADVANCED,
      topicName = "Model Deployment",
      introduction = "A model sitting inside a Jupyter Notebook creates zero business value. Model Deployment wraps preprocessing + trained estimator into reliable APIs or edge binaries serving real users.",
      definition = "Model Deployment is the engineering workflow of serializing a trained ML pipeline (e.g., `joblib`/`ONNX`/`TFLite`), exposing inference via REST/gRPC APIs (FastAPI, Docker) or on-device runtimes, and monitoring drift in production.",
      detailedExplanation = "Never deploy a bare `model.pkl` without its scaler/encoder—serialize the full Scikit-learn `Pipeline` with `joblib.dump(pipeline, 'model_v1.joblib')` so inference takes raw inputs identically to training! Wrap `.predict()` inside a typed FastAPI schema validating input fields, containerize with Docker, and log prediction distributions to spot **Data Drift** (input shifts) and **Concept Drift** (world changes).",
      importantConcepts = listOf(
        "Artifact Serialization: `joblib`, `ONNX` (cross-platform), `TFLite / LiteRT` (Android edge).",
        "Serving Patterns: Real-time REST API (`FastAPI`), Batch Scoring (`nightly SQL job`), On-Device Mobile.",
        "Post-Deploy Monitoring: Data Drift, Concept Drift, p99 Latency, Error Rates."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Real-Time Microservice", "FastAPI + Uvicorn + Docker answering HTTP POST `/predict` in milliseconds."),
        MLClassificationItem("Batch & Edge Deployment", "Scheduled overnight predictions in data warehouses, or offline TFLite/LiteRT inside Android apps.")
      ),
      syntax = """import joblib
joblib.dump(full_pipeline, "churn_pipeline_v1.joblib")
loaded_pipe = joblib.load("churn_pipeline_v1.joblib")
pred = loaded_pipe.predict(raw_request_df)""",
      exampleSummary = "Simulate an end-to-end production JSON inference handler validating schema inputs and logging predictions.",
      workingProgram = """import json

# Simulated serialized production model weights (Logistic boundary)
MODEL_ARTIFACT = {"version": "1.2.0", "weights": {"age": 0.04, "tenure": -0.25}, "bias": 0.5}

def predict_endpoint(payload_json):
    req = json.loads(payload_json)
    for field in ("age", "tenure"):
        if field not in req or not isinstance(req[field], (int, float)):
            return {"status": 400, "error": f"Invalid field: {field}"}
    z = (MODEL_ARTIFACT["weights"]["age"] * req["age"]
         + MODEL_ARTIFACT["weights"]["tenure"] * req["tenure"]
         + MODEL_ARTIFACT["bias"])
    churn_risk = round(1.0 / (1.0 + 2.718281828 ** (-z)), 4)
    return {"status": 200, "model_version": MODEL_ARTIFACT["version"], "churn_prob": churn_risk}

print(predict_endpoint('{"age": 30, "tenure": 12}'))
print(predict_endpoint('{"age": "bad"}'))""",
      sampleInput = "Valid JSON payload and malformed missing-tenure payload",
      expectedOutput = """{'status': 200, 'model_version': '1.2.0', 'churn_prob': 0.2142}
{'status': 400, 'error': 'Invalid field: age'}""",
      lineByLineExplanation = listOf(
        MLLineExplanation("if field not in req or not isinstance...", "Defensive input validation prevents silent NaN crashes in production APIs."),
        MLLineExplanation("'model_version': MODEL_ARTIFACT['version']", "Logs exact artifact version alongside prediction for auditing and rollbacks.")
      ),
      realWorldApplications = listOf(
        "Real-time FastAPI fraud gateways, Android on-device smart reply & camera OCR via TFLite"
      ),
      advantages = listOf(
        "Pipeline serialization prevents training-serving skew between notebook code and production servers"
      ),
      disadvantages = listOf(
        "Unmonitored deployed models silently decay over months as customer behavior shifts (Drift)"
      ),
      importantPoints = listOf(
        "Always save the **entire Pipeline** (`imputer + encoder + scaler + model`), never just the model alone!",
        "Data Drift = `P(X)` shifts (older customers signing up); Concept Drift = `P(y|X)` shifts (inflation alters loan risk)."
      ),
      practicePrograms = listOf(
        "Add latency timing (`time.perf_counter()`) inside `predict_endpoint`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What is Training-Serving Skew and how do you prevent it?",
          "Training-Serving Skew happens when production preprocessing computes features differently than training notebooks (e.g., scaling with new means or mismatched category mappings). Prevent it by bundling all preprocessing + model in one versioned Pipeline / Feature Store."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What is 'Concept Drift' in a deployed Machine Learning system?",
          listOf("The Docker container runs out of RAM", "The relationship between input features X and target y changes over time (e.g., consumer buying shifts after inflation)", "Python upgrades from 3.10 to 3.12", "JSON keys change order"),
          1,
          "Concept Drift means the underlying conditional mapping `P(y | X)` has changed in the real world, requiring model retraining."
        )
      )
    ),
    MLLesson(
      id = "ml_t_89", number = 89, module = MLModule.MODULE_10, level = MLLevel.ADVANCED,
      topicName = "Neural Networks Introduction",
      introduction = "When inputs are raw pixels, waveforms, or intricate non-linear textures, hand-crafting features breaks down. Artificial Neural Networks learn layered representations automatically!",
      definition = "An Artificial Neural Network (ANN / Multi-Layer Perceptron) is a layered graph of interconnected computational units (**Perceptrons / Neurons**) that apply affine transforms `z = W*x + b` followed by non-linear **Activation Functions** (`ReLU`, `Sigmoid`, `Softmax`) trained via **Backpropagation**.",
      detailedExplanation = "Without non-linear activation functions like **ReLU** (`max(0, z)`), stacking 10 linear layers collapses algebraically into a single linear matrix! ReLU bends space layer by layer so early layers detect simple edges/trends and deeper layers compose complex patterns. **Forward Propagation** computes predictions; **Backpropagation** applies the calculus Chain Rule backward from the loss to update every weight.",
      importantConcepts = listOf(
        "Layers: Input Layer -> Hidden Layers (feature extractors) -> Output Layer.",
        "Activations: `ReLU` (hidden default), `Sigmoid` (binary prob), `Softmax` (multi-class probs).",
        "Training Loop: Forward Pass -> Loss -> Backpropagation -> Optimizer Step (`Adam` / `SGD`)."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Single Perceptron", "Linear binary gate (`w.x + b >= 0`); cannot solve XOR alone."),
        MLClassificationItem("Multi-Layer Perceptron (MLP)", "1+ hidden non-linear layers—universal function approximator.")
      ),
      syntax = """from sklearn.neural_network import MLPClassifier
mlp = MLPClassifier(hidden_layer_sizes=(64, 32), activation="relu", max_iter=300)""",
      exampleSummary = "Execute a complete forward pass through a 2-input -> 2-ReLU-hidden -> 1-Sigmoid-output Neural Network.",
      workingProgram = """import math

def relu(z):
    return max(0.0, z)

def sigmoid(z):
    return 1.0 / (1.0 + math.exp(-z))

x = [1.0, 2.0]
# Hidden Layer (2 neurons)
h1 = relu(0.5 * x[0] - 0.2 * x[1] + 0.1)   # ReLU(0.2) = 0.2
h2 = relu(-0.8 * x[0] + 0.1 * x[1] + 0.0)  # ReLU(-0.6) = 0.0

# Output Layer (1 neuron)
z_out = 1.5 * h1 - 0.5 * h2 + 0.2          # 0.3 + 0.2 = 0.5
prob = sigmoid(z_out)

print(f"Hidden activations: h1={h1:.2f}, h2={h2:.2f}")
print(f"Output logit={z_out:.2f}, Probability={prob:.4f}")""",
      sampleInput = "Input x = [1.0, 2.0] through 2-2-1 Neural Network",
      expectedOutput = """Hidden activations: h1=0.20, h2=0.00
Output logit=0.50, Probability=0.6225""",
      lineByLineExplanation = listOf(
        MLLineExplanation("relu(-0.8 * x[0] + 0.1 * x[1] + 0.0)", "Negative pre-activation `-0.6` is zeroed out cleanly by `ReLU` (`max(0, z)`)."),
        MLLineExplanation("sigmoid(z_out)", "Maps output score `0.50` into probability `0.6225`.")
      ),
      realWorldApplications = listOf(
        "Tabular fraud risk neural scorers, embedding models, speech acoustic front-ends"
      ),
      advantages = listOf(
        "Universal non-linear approximators capable of learning multi-level representations end-to-end"
      ),
      disadvantages = listOf(
        "Require larger datasets, feature scaling, careful tuning, and sacrifice easy rule interpretability"
      ),
      importantPoints = listOf(
        "ALWAYS standardize/normalize numeric inputs before feeding them into Neural Networks!",
        "Never use linear activation (`f(z) = z`) in hidden layers—otherwise depth adds zero non-linear power."
      ),
      practicePrograms = listOf(
        "Implement `tanh(z)` or Leaky ReLU (`z if z > 0 else 0.01 * z`) for `z = -0.6`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why are non-linear Activation Functions like ReLU mandatory in hidden layers?",
          "Linear combinations of linear functions remain strictly linear (`W2*(W1*x) = W_combined*x`). Non-linear activations (`ReLU`, `GELU`, `tanh`) allow neural networks to approximate curved boundaries and solve non-linear tasks like XOR."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What output activation function and loss pair is standard for a 5-class exclusive image classifier?",
          listOf("Sigmoid + MSE", "Softmax + Categorical Cross-Entropy", "ReLU + MAE", "Linear + Gini"),
          1,
          "Softmax normalizes 5 class logits into probabilities summing to 1.0, paired cleanly with Cross-Entropy loss."
        )
      )
    ),
    MLLesson(
      id = "ml_t_90", number = 90, module = MLModule.MODULE_10, level = MLLevel.ADVANCED,
      topicName = "Deep Learning Introduction",
      introduction = "Deep Learning scales neural networks from 1 hidden layer to dozens or hundreds of specialized layers—powering modern Computer Vision, Speech, and Large Language Models.",
      definition = "Deep Learning is a specialized branch of Machine Learning utilizing deep multi-layer neural architectures (**CNNs, RNNs/LSTMs, Transformers**) trained end-to-end on large datasets using GPU acceleration.",
      detailedExplanation = "Instead of humans manually designing edge detectors or grammar rules, Deep Learning discovers **hierarchical features** automatically: CNN Layer 1 detects edges -> Layer 3 detects eyes/wheels -> Final layers recognize faces/cars! Regularizers like **Dropout** (randomly zeroing neurons during training), **Batch/Layer Normalization**, and **Residual Skip Connections** (`x + F(x)`) make deep 100-layer networks trainable without vanishing gradients.",
      importantConcepts = listOf(
        "Convolutional Neural Networks (CNNs): Translation-invariant spatial filters for images & video.",
        "Transformers (Self-Attention): Parallel sequence context for text, audio, and multimodal LLMs.",
        "Transfer Learning: Fine-tuning pretrained foundation backbones (`ResNet`, `BERT`) on small custom datasets."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("CNNs (Vision)", "Convolutional kernels + pooling layers extract spatial hierarchies."),
        MLClassificationItem("RNNs / LSTMs (Sequences)", "Recurrent hidden states step sequentially through time/audio."),
        MLClassificationItem("Transformers (Attention)", "Global self-attention connects any tokens in O(1) path length.")
      ),
      syntax = """# Conceptual PyTorch Deep Residual / MLP Block:
# model = nn.Sequential(nn.Linear(128, 64), nn.BatchNorm1d(64), nn.ReLU(), nn.Dropout(0.2), nn.Linear(64, 2))""",
      exampleSummary = "Demonstrate a 1D Convolution filter sliding across pixel intensities (the core operation inside CNN Deep Learning).",
      workingProgram = """# Edge-detection kernel [-1, 0, +1] sliding across a 1D pixel strip
pixels = [10, 10, 10, 90, 90, 90]
kernel = [-1, 0, 1]

feature_map = []
for i in range(len(pixels) - len(kernel) + 1):
    window = pixels[i : i + 3]
    val = sum(p * k for p, k in zip(window, kernel))
    feature_map.append(max(0, val))  # ReLU activation!

print("Input pixels :", pixels)
print("Conv+ReLU map:", feature_map, "<- sharp spike detects the dark-to-bright edge!")""",
      sampleInput = "6 pixels [10,10,10,90,90,90] convolved with [-1,0,1]",
      expectedOutput = """Input pixels : [10, 10, 10, 90, 90, 90]
Conv+ReLU map: [0, 80, 80, 0] <- sharp spike detects the dark-to-bright edge!""",
      lineByLineExplanation = listOf(
        MLLineExplanation("sum(p * k for p, k in zip(window, kernel))", "Computes dot product at each stride: flat `[10,10,10]` gives `0`; transition `[10,10,90]` spikes to `+80`!"),
        MLLineExplanation("max(0, val)", "Applies ReLU after convolution, highlighting edge boundaries automatically.")
      ),
      realWorldApplications = listOf(
        "Medical MRI tumor segmentation, autonomous driving perception, voice assistants, and LLMs"
      ),
      advantages = listOf(
        "Eliminates manual feature engineering on raw images, audio, and unstructured text; improves smoothly with massive data"
      ),
      disadvantages = listOf(
        "Data-hungry, GPU-intensive, harder to explain decisions; classical XGBoost still often beats DL on small/medium tabular data"
      ),
      importantPoints = listOf(
        "Use **Transfer Learning** (`fine-tuning pretrained weights`) rather than training CNNs/Transformers from random scratch on small datasets!",
        "Remember: `Dropout` is active during `.train()` and automatically disabled during `.eval()`."
      ),
      practicePrograms = listOf(
        "Compute the output width formula `((W - K + 2*P) // S) + 1` for `W=28, K=3, P=0, S=1` (`26`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "When should you pick XGBoost/Random Forest vs Deep Learning?",
          "Use **XGBoost / Random Forest** for structured tabular CSV/SQL tables (faster, fewer samples needed, strong accuracy). Use **Deep Learning** for unstructured modalities (images, audio, video, raw text) or massive multi-million row multimodal streams."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which Deep Learning architecture introduced Self-Attention to process entire text sequences in parallel, replacing sequential RNN bottlenecks?",
          listOf("K-Means", "Transformer", "Naive Bayes", "Apriori"),
          1,
          "Introduced in 'Attention Is All You Need' (2017), Transformers power modern NLP and Foundation Models."
        )
      )
    )
  )
}
