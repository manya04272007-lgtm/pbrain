package com.example.data

import com.example.model.MLClassificationItem
import com.example.model.MLLesson
import com.example.model.MLLessonInterviewQa
import com.example.model.MLLessonMcq
import com.example.model.MLLevel
import com.example.model.MLLineExplanation
import com.example.model.MLModule

object MLLessonsPart7Data {

  val lessons: List<MLLesson> = listOf(
    // ==================== MODULE 9: MODEL EVALUATION (Topics 69-81) ====================
    MLLesson(
      id = "ml_t_69", number = 69, module = MLModule.MODULE_9, level = MLLevel.ADVANCED,
      topicName = "Model Training",
      introduction = "Fitting an ML model means feeding labeled `(X_train, y_train)` data to an optimization engine so internal parameters adjust step by step until prediction errors shrink.",
      definition = "Model Training is the computational process where an algorithm estimates optimal weights, split thresholds, or neural parameters from training data by minimizing a defined loss function.",
      detailedExplanation = "During `.fit(X_train, y_train)`, parametric models (Linear/Logistic Regression, Neural Networks) tune weight vectors iteratively via Gradient Descent or analytical closed-form equations, whereas non-parametric tree models search best feature thresholds greedily. Tracking loss curves per iteration verifies healthy convergence without numerical instability.",
      importantConcepts = listOf(
        "Objective / Loss Function: Guides parameter updates (MSE, Log Loss).",
        "Convergence: Stopping when loss change drops below tolerance (`tol`) or epochs complete.",
        "Training Error vs Generalization Error: Low training loss alone does not prove real-world readiness."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Batch / Closed-Form Training", "Solves weights over full matrix at once (OLS Normal Equation, Tree splits)."),
        MLClassificationItem("Iterative / Mini-Batch Training", "Updates weights across epochs (SGD, Adam, XGBoost boosting rounds).")
      ),
      syntax = """model.fit(X_train, y_train)
train_score = model.score(X_train, y_train)""",
      exampleSummary = "Simulate iterative Gradient Descent Model Training minimizing MSE loss across 4 epochs.",
      workingProgram = """x_data = [1.0, 2.0, 3.0]
y_data = [2.0, 4.0, 6.0]  # true w = 2.0
w = 0.0
lr = 0.1

for epoch in range(1, 5):
    preds = [w * x for x in x_data]
    mse = sum((yh - y) ** 2 for yh, y in zip(preds, y_data)) / len(y_data)
    grad = sum(2 * (w * x - y) * x for x, y in zip(x_data, y_data)) / len(y_data)
    print(f"Epoch {epoch}: w={w:.4f}, train_mse={mse:.4f}")
    w -= lr * grad""",
      sampleInput = "Target y = 2*x, initial w = 0.0, lr = 0.1",
      expectedOutput = """Epoch 1: w=0.0000, train_mse=18.6667
Epoch 2: w=1.8667, train_mse=0.0830
Epoch 3: w=1.9911, train_mse=0.0004
Epoch 4: w=1.9994, train_mse=0.0000""",
      lineByLineExplanation = listOf(
        MLLineExplanation("mse = sum((yh - y) ** 2 ...)", "Measures current average squared mistake across all training rows."),
        MLLineExplanation("w -= lr * grad", "Moves parameter toward optimal `w = 2.0` each epoch as MSE plunges 18.67 -> 0.00.")
      ),
      realWorldApplications = listOf(
        "Training demand-forecasting and NLP classification models on historical enterprise datasets"
      ),
      advantages = listOf(
        "Monitoring epoch loss lets engineers spot diverging learning rates early"
      ),
      disadvantages = listOf(
        "Over-training too many epochs without early stopping memorizes training noise"
      ),
      importantPoints = listOf(
        "Set `random_state` cleanly for reproducible weight initialization and shuffling.",
        "Always save fitted preprocessing scalers/encoders right alongside trained model weights."
      ),
      practicePrograms = listOf(
        "Change `lr = 0.5` above and observe whether training diverges instead of shrinking MSE."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What should you check first if training loss stays flat or shoots to `NaN`?",
          "Check learning rate (too high causes NaN explosion; too tiny stalls), inspect unscaled features or NaN/Inf inputs, and verify target labels match loss function format."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "If your training loss diverges rapidly toward infinity/NaN during iterative optimization, what is the first fix to try?",
          listOf("Increase learning rate 10x", "Decrease learning rate and check feature scaling", "Remove all validation data", "Convert classification labels to text"),
          1,
          "Too-large learning rates overshoot loss valleys exponentially; reducing `lr` and scaling features stabilizes steps."
        )
      )
    ),
    MLLesson(
      id = "ml_t_70", number = 70, module = MLModule.MODULE_9, level = MLLevel.ADVANCED,
      topicName = "Model Testing",
      introduction = "A model's score on training data only proves memory. Model Testing measures how well the frozen model generalizes to completely unseen real-world cases.",
      definition = "Model Testing is the final evaluation phase where a fully trained and tuned model generates predictions on a strictly isolated holdout Test Set (`X_test, y_test`) to estimate production performance.",
      detailedExplanation = "The golden rule of Model Testing: **the test set may be evaluated only ONCE after final model & hyperparameter selection is frozen**. Using test accuracy to repeatedly tweak thresholds or choose between algorithms leaks test information into modeling choices and yields overly optimistic error estimates.",
      importantConcepts = listOf(
        "Strict Isolation: Never call `.fit()` or `.fit_transform()` on `X_test`.",
        "Only `.predict()` / `.transform()` runs on test rows.",
        "Subgroup Testing: Check error rates across important user segments, not just one global average."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Offline Holdout Testing", "Measuring metrics on held-out `X_test, y_test` before shipping."),
        MLClassificationItem("Shadow / A-B Online Testing", "Comparing live production model decisions against legacy rules on real user traffic.")
      ),
      syntax = """# Final locked evaluation only after all tuning finishes
y_test_pred = best_pipeline.predict(X_test)
print(classification_report(y_test, y_test_pred))""",
      exampleSummary = "Evaluate a frozen trained model `y_hat = 2.0 * x` on unseen test data using MAE and R-squared checks.",
      workingProgram = """# Frozen model learned from Train: y_hat = 2.0 * x + 1.0
def predict(x):
    return 2.0 * x + 1.0

X_test = [5.0, 7.0, 9.0]
y_test = [11.2, 14.8, 19.5]

preds = [predict(x) for x in X_test]
errors = [round(abs(y - yh), 2) for y, yh in zip(y_test, preds)]
mae = sum(errors) / len(errors)

print("Test predictions:", preds)
print("Absolute errors :", errors)
print(f"Final Holdout Test MAE: {mae:.3f}")""",
      sampleInput = "Frozen predictor evaluated on 3 unseen test samples",
      expectedOutput = """Test predictions: [11.0, 15.0, 19.0]
Absolute errors : [0.2, 0.2, 0.5]
Final Holdout Test MAE: 0.300""",
      lineByLineExplanation = listOf(
        MLLineExplanation("predict(x)", "Runs inference strictly with frozen parameters learned earlier."),
        MLLineExplanation("mae = sum(errors) / len(errors)", "Reports realistic unseen error = 0.300 without touching model weights.")
      ),
      realWorldApplications = listOf(
        "Pre-deployment quality gates checking medical screening specificity before FDA/clinical trials"
      ),
      advantages = listOf(
        "Provides an honest, uninflated forecast of accuracy before live launch"
      ),
      disadvantages = listOf(
        "Re-running tweaks repeatedly against the test set silently turns it into a tainted validation set"
      ),
      importantPoints = listOf(
        "Compare Train Score vs Test Score side by side (`Train=99%, Test=68%` screams overfitting!).",
        "Check Latency (`ms/sample`) and memory footprint during testing alongside accuracy."
      ),
      practicePrograms = listOf(
        "Check max worst-case test error (`max(errors)`) in addition to mean error."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why is tuning hyperparameters directly against the Test Set a critical mistake?",
          "Repeatedly picking settings that score highest on `X_test` fits hyperparameters to quirks of that exact test sample, overstating real-world performance when new unseen data arrives."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which method call on `StandardScaler` is strictly forbidden on `X_test`?",
          listOf("scaler.transform(X_test)", "scaler.fit_transform(X_test)", "scaler.inverse_transform(preds)", "None of these"),
          1,
          "Calling `.fit_transform(X_test)` recomputes new mean/std from test rows instead of reusing training statistics—causing test leakage and inconsistent scaling."
        )
      )
    ),
    MLLesson(
      id = "ml_t_71", number = 71, module = MLModule.MODULE_9, level = MLLevel.ADVANCED,
      topicName = "Model Validation",
      introduction = "If you cannot tune hyperparameters on the Test Set, where DO you tune learning rate, `max_depth`, and algorithm choice? On the Validation Set!",
      definition = "Model Validation is the intermediate tuning and model-selection step using a separate Validation subset (or Cross-Validation folds) carved exclusively from the training data to choose architectures and hyperparameters without touching the Test Set.",
      detailedExplanation = "Professional workflows split data three ways: **Train (60–70%) -> Validation (15–20%) -> Test (15–20%)**. You train candidate models (`RandomForest(max_depth=5)`, `max_depth=10`, `max_depth=20`) on Train, rank them on Validation, pick the single winner (`max_depth=10`), optionally retrain on Train+Val, and verify once on Test.",
      importantConcepts = listOf(
        "Three-Way Split: Train (fit weights) -> Validation (tune hyperparameters) -> Test (final unbiased audit).",
        "Validation Curves: Plotting Train vs Validation score across `max_depth` or `C`.",
        "Early Stopping: Halting neural net / boosting epochs when Validation Loss stops improving."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Holdout Validation Split", "Fast single Train/Val split best on large 100k+ row datasets."),
        MLClassificationItem("K-Fold Cross-Validation", "Rotates validation folds K times on small/medium datasets.")
      ),
      syntax = """# 60% Train / 20% Val / 20% Test split:
X_tv, X_test, y_tv, y_test = train_test_split(X, y, test_size=0.2, random_state=42)
X_train, X_val, y_train, y_val = train_test_split(X_tv, y_tv, test_size=0.25, random_state=42)""",
      exampleSummary = "Compare 3 candidate `max_depth` settings using Train vs Validation accuracy to pick the best generalizing depth.",
      workingProgram = """candidates = [
    {"max_depth": 2,  "train_acc": 0.72, "val_acc": 0.71},
    {"max_depth": 6,  "train_acc": 0.91, "val_acc": 0.89},
    {"max_depth": 20, "train_acc": 1.00, "val_acc": 0.78}
]

best = max(candidates, key=lambda c: c["val_acc"])
for c in candidates:
    gap = round(c["train_acc"] - c["val_acc"], 2)
    print(f"depth={c['max_depth']:2d} | train={c['train_acc']:.2f} | val={c['val_acc']:.2f} | gap={gap:.2f}")

print("Selected best hyperparameter:", best["max_depth"])""",
      sampleInput = "Validation scores for DecisionTree depths 2, 6, and 20",
      expectedOutput = """depth= 2 | train=0.72 | val=0.71 | gap=0.01
depth= 6 | train=0.91 | val=0.89 | gap=0.02
depth=20 | train=1.00 | val=0.78 | gap=0.22
Selected best hyperparameter: 6""",
      lineByLineExplanation = listOf(
        MLLineExplanation("depth= 2 (0.72 / 0.71)", "Low on both train and validation -> Underfitting."),
        MLLineExplanation("depth=20 (1.00 / 0.78)", "Perfect train score, large 0.22 drop on validation -> Overfitting."),
        MLLineExplanation("max(candidates, key=lambda c: c['val_acc'])", "Picks `depth=6` maximizing validation accuracy (0.89) before touching test data.")
      ),
      realWorldApplications = listOf(
        "Selecting XGBoost learning rate and Early Stopping round count on a held-out validation month"
      ),
      advantages = listOf(
        "Keeps the final Test Set pristine while catching overfitting during hyperparameter search"
      ),
      disadvantages = listOf(
        "Carving out a static Validation split shrinks training size on tiny datasets—use Cross-Validation there"
      ),
      importantPoints = listOf(
        "When doing a 60/20/20 split in two calls: first split `test_size=0.2`, then split the remaining 80% with `test_size=0.25` (`0.25 * 0.80 = 0.20`!).",
        "Validation scores guide Early Stopping in PyTorch, Keras, and XGBoost."
      ),
      practicePrograms = listOf(
        "Verify why splitting 80% with `test_size=0.20` yields 16% overall validation instead of 20%."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Explain the distinct purpose of Training, Validation, and Test sets.",
          "Training fits model parameters (weights); Validation selects hyperparameters, architectures, and stopping epochs; Test provides one final unbiased generalization score on unseen data."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which dataset role is specifically used to monitor Early Stopping and pick `max_depth` before final testing?",
          listOf("Test Set", "Validation Set", "Production Log", "Random Seed"),
          1,
          "The Validation Set guards against overfitting while tuning models, preserving Test Set integrity."
        )
      )
    ),
    MLLesson(
      id = "ml_t_72", number = 72, module = MLModule.MODULE_9, level = MLLevel.ADVANCED,
      topicName = "Overfitting and Underfitting",
      introduction = "Two classic enemies stalk every ML engineer: building a model too simple to learn the pattern (**Underfitting**), or too complex so it memorizes noise (**Overfitting**).",
      definition = "Underfitting occurs when a model lacks sufficient capacity to capture underlying structure (poor train and test scores). Overfitting occurs when a model memorizes training noise and idiosyncrasies (excellent train score, poor test score).",
      detailedExplanation = "Think of polynomial curve fitting: a degree-1 straight line underfits a parabola; a degree-2 curve captures the sweet spot (**Good Fit**); a degree-15 wiggle threads every noisy training dot perfectly (`Train MSE ≈ 0`) while exploding wildly between points (`Test MSE >> 0`). Remedies differ completely: add capacity/features for underfitting; add data, regularization, pruning, or dropout for overfitting.",
      importantConcepts = listOf(
        "Underfitting Signals: Both Train & Val accuracy low -> raise complexity, reduce regularization, engineer better features.",
        "Overfitting Signals: Train very high, Val much lower -> get more data, add L1/L2 penalty, prune `max_depth`, add Dropout/Early Stopping.",
        "Sweet Spot: Minimum Validation Error where both train and val generalize cleanly."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Underfitting Remedies", "Deeper models, polynomial/interaction features, lower penalty `alpha` / larger `C`, train longer."),
        MLClassificationItem("Overfitting Remedies", "More training data, cross-validation, L1/L2 regularization, Dropout, `max_depth` limit, feature selection.")
      ),
      syntax = """# Fix overfitting in DecisionTreeClassifier:
tree = DecisionTreeClassifier(max_depth=5, min_samples_leaf=10)
# Fix overfitting in Ridge Regression:
ridge = Ridge(alpha=10.0)""",
      exampleSummary = "Diagnose Underfitting, Good Fit, and Overfitting automatically from Train vs Test accuracies.",
      workingProgram = """models = [
    ("Degree 1 Linear",     0.64, 0.62),
    ("Degree 2 Quadratic",  0.93, 0.91),
    ("Degree 15 Wiggly",    0.99, 0.68)
]

for name, train_acc, val_acc in models:
    gap = train_acc - val_acc
    if train_acc < 0.75 and val_acc < 0.75:
        diagnosis = "UNDERFITTING (Too simple)"
    elif gap > 0.15:
        diagnosis = "OVERFITTING (Memorized noise)"
    else:
        diagnosis = "GOOD FIT (Generalizes well)"
    print(f"{name:18s} -> Train={train_acc:.2f}, Val={val_acc:.2f} => {diagnosis}")""",
      sampleInput = "Train vs Val accuracies for polynomial degrees 1, 2, and 15",
      expectedOutput = """Degree 1 Linear    -> Train=0.64, Val=0.62 => UNDERFITTING (Too simple)
Degree 2 Quadratic -> Train=0.93, Val=0.91 => GOOD FIT (Generalizes well)
Degree 15 Wiggly   -> Train=0.99, Val=0.68 => OVERFITTING (Memorized noise)""",
      lineByLineExplanation = listOf(
        MLLineExplanation("train_acc < 0.75 and val_acc < 0.75", "Both scores lag behind human/baseline performance -> Underfitting."),
        MLLineExplanation("gap > 0.15", "99% train vs 68% validation reveals classic Overfitting.")
      ),
      realWorldApplications = listOf(
        "Diagnosing why an image classifier gets 99.8% on lab photos yet fails on smartphone uploads"
      ),
      advantages = listOf(
        "Clear Train-vs-Val gap diagnostics eliminate guesswork when choosing next modeling actions"
      ),
      disadvantages = listOf(
        "Confusing overfitting with underfitting wastes days applying the wrong fix (e.g., adding more data won't fix a flat linear model underfitting curved data)"
      ),
      importantPoints = listOf(
        "Always inspect **Learning Curves** (Train/Val score vs training sample count) to see whether adding more data will help!",
        "Never add Dropout/Regularization when your model is already Underfitting."
      ),
      practicePrograms = listOf(
        "Classify `(train=0.96, val=0.94)` vs `(train=0.96, val=0.71)` using the diagnostic function."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Your Random Forest has 99.9% Training Accuracy and 74% Validation Accuracy. Name 3 concrete fixes.",
          "(1) Limit tree complexity (`max_depth=6..10`, raise `min_samples_leaf=5..20`), (2) Drop noisy/high-cardinality leaking features, or (3) Collect more diverse training samples."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "If a model achieves 99.5% on Training data and 65.0% on Validation data, which remedy directly helps?",
          listOf("Increase polynomial degree from 2 to 10", "Decrease regularization strength", "Apply stronger regularization / prune tree depth / add more data", "Remove validation set"),
          2,
          "99.5% train vs 65% validation is severe overfitting—regularization, pruning, and more training data reduce variance."
        )
      )
    ),
    MLLesson(
      id = "ml_t_73", number = 73, module = MLModule.MODULE_9, level = MLLevel.ADVANCED,
      topicName = "Bias and Variance",
      introduction = "Bias and Variance give mathematical precision to Underfitting and Overfitting—showing why total prediction error can always be decomposed into three fundamental pieces.",
      definition = "In statistical learning theory, expected prediction error equals `Bias^2 + Variance + Irreducible Error`, where **Bias** is error from overly simplistic assumptions and **Variance** is sensitivity to fluctuations in the training sample.",
      detailedExplanation = "Picture throwing darts at a bullseye: **Low Bias + Low Variance** hits tight inside the bullseye center. **High Bias + Low Variance** clusters tightly together far off-center (consistently wrong linear model). **Low Bias + High Variance** scatters wildly around the bullseye (deep unpruned trees). The **Bias-Variance Tradeoff** balances model complexity to minimize `Bias^2 + Variance`.",
      importantConcepts = listOf(
        "High Bias = Underfitting (model misses true shape).",
        "High Variance = Overfitting (predictions swing wildly across different training folds).",
        "Irreducible Error: Inherent label/measurement noise no model can remove."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Bagging (e.g., Random Forest)", "Reduces **Variance** by averaging many low-bias deep trees."),
        MLClassificationItem("Boosting (e.g., XGBoost / Gradient Boosting)", "Reduces **Bias** sequentially by fitting residuals with shallow weak learners.")
      ),
      syntax = """# Total Error = Bias^2 + Variance + Irreducible Noise
total_mse = bias_sq + variance + noise_var""",
      exampleSummary = "Measure Empirical Bias^2 and Variance of repeated model predictions around a true target `y = 10.0`.",
      workingProgram = """true_y = 10.0

# 4 models trained on different random samples predicting at the same test point x
# Model A (Linear simple): consistently predicts ~7.0 -> High Bias, Low Variance
preds_A = [7.1, 6.9, 7.0, 7.0]
# Model B (Complex deep tree): fluctuates widely -> Low Bias, High Variance
preds_B = [6.0, 14.0, 8.0, 12.0]

def bias_var(preds, truth):
    mean_p = sum(preds) / len(preds)
    bias_sq = (mean_p - truth) ** 2
    var = sum((p - mean_p) ** 2 for p in preds) / len(preds)
    return round(bias_sq, 3), round(var, 3), round(bias_sq + var, 3)

print("Simple Model A (Bias^2, Var, Total):", bias_var(preds_A, true_y))
print("Complex Model B (Bias^2, Var, Total):", bias_var(preds_B, true_y))""",
      sampleInput = "4 cross-sample predictions around true_y = 10.0",
      expectedOutput = """Simple Model A (Bias^2, Var, Total): (9.0, 0.005, 9.005)
Complex Model B (Bias^2, Var, Total): (0.0, 10.0, 10.0)""",
      lineByLineExplanation = listOf(
        MLLineExplanation("(mean_p - truth) ** 2", "Model A averages 7.0 when truth is 10.0 -> huge Bias^2 = 9.0, tiny Variance = 0.005."),
        MLLineExplanation("sum((p - mean_p) ** 2) / 4", "Model B averages right on 10.0 (Bias^2 = 0.0) yet bounces [6..14] -> huge Variance = 10.0.")
      ),
      realWorldApplications = listOf(
        "Deciding between Random Forest (variance reduction) vs Gradient Boosting (bias reduction)"
      ),
      advantages = listOf(
        "Unifies model complexity selection, regularization, and ensemble theory under one equation"
      ),
      disadvantages = listOf(
        "Modern overparameterized Deep Neural Networks exhibit 'double descent' beyond classical U-shaped curves"
      ),
      importantPoints = listOf(
        "Bagging targets **Variance**; Boosting targets **Bias**.",
        "Adding more training samples helps cure High Variance far more than High Bias."
      ),
      practicePrograms = listOf(
        "Evaluate a balanced ensemble `[9.5, 10.5, 9.8, 10.2]` (`Bias^2 = 0.0, Var = 0.145`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Which ensemble family reduces Variance primarily, and which reduces Bias?",
          "Bagging (Random Forest) averages deep low-bias trees in parallel to slash **Variance**. Boosting (AdaBoost, Gradient Boosting, XGBoost) trains shallow weak learners sequentially on residual errors to slash **Bias**."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "A model has `Bias^2 = 0.02` and `Variance = 12.40` across bootstrap resamples. Which describes this model?",
          listOf("High Bias / Underfitting", "High Variance / Overfitting", "Ideal Irreducible Error only", "Constant predictor"),
          1,
          "Tiny bias with huge variance means predictions jump drastically with sample changes—classic Overfitting."
        )
      )
    ),
    MLLesson(
      id = "ml_t_74", number = 74, module = MLModule.MODULE_9, level = MLLevel.ADVANCED,
      topicName = "Accuracy",
      introduction = "Accuracy is the first classification metric everyone learns—and the first trap that fools beginners on imbalanced datasets!",
      definition = "Accuracy is the fraction of total predictions that a classifier gets completely right: `(TP + TN) / (TP + TN + FP + FN)`.",
      detailedExplanation = "On balanced classes (50% Dogs, 50% Cats), Accuracy gives a clear headline score. However, imagine fraud detection where only 0.5% of credit card swipes are fraudulent (`995 legitimate, 5 fraud`). A useless dummy model predicting `'Legitimate'` 100% of the time scores **99.5% Accuracy** while catching **ZERO** fraud! Always inspect class counts and Precision/Recall alongside Accuracy.",
      importantConcepts = listOf(
        "Formula: `Correct Predictions / Total Predictions`.",
        "Accuracy Paradox: High accuracy on skewed datasets masks total failure on the rare minority class.",
        "Baseline Check: Always compare against majority-class accuracy."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Standard Accuracy", "`accuracy_score(y_true, y_pred)` — best for balanced classes."),
        MLClassificationItem("Balanced Accuracy", "Averages recall across every class so rare classes count equally (`balanced_accuracy_score`).")
      ),
      syntax = """from sklearn.metrics import accuracy_score, balanced_accuracy_score
acc = accuracy_score(y_true, y_pred)
bal_acc = balanced_accuracy_score(y_true, y_pred)""",
      exampleSummary = "Demonstrate the Accuracy Paradox where an all-zero dummy classifier gets 90% accuracy on imbalanced labels.",
      workingProgram = """y_true = [0]*9 + [1]          # 90% negative, 10% positive fraud
dummy_preds = [0]*10         # blindly predicts 0 always!
smart_preds = [0]*9 + [1]    # catches the positive too (example with 1 FP):
smart_preds2 = [0]*8 + [1, 1]

def acc(y, p):
    return sum(a == b for a, b in zip(y, p)) / len(y)

print(f"Dummy all-zero accuracy : {acc(y_true, dummy_preds)*100:.1f}% (caught 0/1 fraud!)")
print(f"Smart detector accuracy : {acc(y_true, smart_preds2)*100:.1f}% (caught 1/1 fraud!)")""",
      sampleInput = "10 samples with 9 class-0 and 1 class-1",
      expectedOutput = """Dummy all-zero accuracy : 90.0% (caught 0/1 fraud!)
Smart detector accuracy : 90.0% (caught 1/1 fraud!)""",
      lineByLineExplanation = listOf(
        MLLineExplanation("acc(y_true, dummy_preds)", "Scores 90.0% without detecting a single positive fraud event."),
        MLLineExplanation("acc(y_true, smart_preds2)", "Also scores 90.0%, proving Accuracy alone cannot distinguish a blind dummy from a useful detector!")
      ),
      realWorldApplications = listOf(
        "Balanced digit classification (MNIST), multi-class topic tagging with equal sample quotas"
      ),
      advantages = listOf(
        "Dead-simple intuitive percentage understood by all non-technical stakeholders on balanced datasets"
      ),
      disadvantages = listOf(
        "Deeply misleading on imbalanced medical, fraud, or churn datasets and ignores False Positive vs False Negative costs"
      ),
      importantPoints = listOf(
        "Use `balanced_accuracy_score` or `F1 / PR-AUC` whenever class proportions deviate far from 50/50.",
        "Always check baseline majority accuracy before praising a 92% score."
      ),
      practicePrograms = listOf(
        "Compute Balanced Accuracy `(Recall_class0 + Recall_class1) / 2` for `dummy_preds` (`(1.0 + 0.0)/2 = 0.50`) vs `smart_preds2` (`(8/9 + 1.0)/2 = 0.944`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What is the Accuracy Paradox?",
          "On severely imbalanced data (e.g., 99% negative, 1% positive), a trivial classifier that ignores inputs and always predicts negative achieves 99% Accuracy while having 0% Recall on the critical positive class."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "On a dataset with 980 healthy patients and 20 cancer cases, a model predicts 'Healthy' for everyone. What is its Accuracy?",
          listOf("2.0%", "50.0%", "98.0%", "0.0%"),
          2,
          "It gets all 980 healthy patients right out of 1,000 -> 980/1000 = 98.0% Accuracy, yet misses 100% of cancer cases!"
        )
      )
    ),
    MLLesson(
      id = "ml_t_75", number = 75, module = MLModule.MODULE_9, level = MLLevel.ADVANCED,
      topicName = "Precision",
      introduction = "Suppose a spam filter flags 10 emails as Spam, and 4 of those were actually urgent bank alerts! Users hate False Positives—and **Precision** measures exactly that.",
      definition = "Precision (Positive Predictive Value) measures the proportion of predicted positives that are truly positive: `Precision = TP / (TP + FP)`.",
      detailedExplanation = "Precision answers: **'When the model shouts POSITIVE, how often can we trust it?'** Optimize Precision whenever False Positives carry steep business cost: blocking an innocent customer's card during checkout, sending vital job-offer emails to Spam, or recommending irrelevant products.",
      importantConcepts = listOf(
        "Formula: `TP / (TP + FP)`.",
        "Raising classification probability threshold (`0.5 -> 0.8`) usually increases Precision while lowering Recall.",
        "Set `zero_division=0` in `precision_score` when a model makes zero positive predictions."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Binary Precision", "Accuracy among positive predictions for target class 1."),
        MLClassificationItem("Macro vs Micro Precision", "Equal average across classes (Macro) vs pooled global counts (Micro) in multi-class problems.")
      ),
      syntax = """from sklearn.metrics import precision_score
prec = precision_score(y_true, y_pred, pos_label=1, zero_division=0)""",
      exampleSummary = "Compute Precision cleanly from True Positives and False Positives.",
      workingProgram = """y_true = [1, 0, 1, 0, 1, 0]
y_pred = [1, 1, 1, 0, 0, 0]

tp = sum(t == 1 and p == 1 for t, p in zip(y_true, y_pred))
fp = sum(t == 0 and p == 1 for t, p in zip(y_true, y_pred))
precision = tp / (tp + fp) if (tp + fp) > 0 else 0.0

print(f"TP={tp}, FP={fp}")
print(f"Precision = {tp}/{tp+fp} = {precision:.4f}")""",
      sampleInput = "y_true=[1,0,1,0,1,0], y_pred=[1,1,1,0,0,0]",
      expectedOutput = """TP=2, FP=1
Precision = 2/3 = 0.6667""",
      lineByLineExplanation = listOf(
        MLLineExplanation("tp = sum(t == 1 and p == 1 ...)", "Model flagged 3 positive alarms total: 2 were truly positive (TP=2) and 1 was a false alarm (FP=1)."),
        MLLineExplanation("tp / (tp + fp)", "Precision = 2 / 3 = 0.6667 (66.7% of alerts are genuine).")
      ),
      realWorldApplications = listOf(
        "Email spam folders (avoiding lost legitimate emails) and child-safe content filtering"
      ),
      advantages = listOf(
        "Measures alarm trustworthiness cleanly regardless of how many True Negatives exist"
      ),
      disadvantages = listOf(
        "Can be gamed trivially by predicting positive ONLY on 1 ultra-obvious sample (`TP=1, FP=0 -> Precision=100%` while missing 999 cases!)"
      ),
      importantPoints = listOf(
        "Never optimize Precision alone without tracking Recall—predicting 1 sure case achieves 1.00 Precision!",
        "Precision + Recall together give the full positive-class picture."
      ),
      practicePrograms = listOf(
        "Show why raising threshold from `0.5` to `0.9` with predictions `[1, 0, 0, 0, 0, 0]` pushes Precision from 0.6667 to 1.0000."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Give a real-world scenario where Precision matters MORE than Recall.",
          "Spam detection or blocking suspicious credit cards mid-payment: false alarms frustrate customers immediately by hiding real emails or declining valid payments, whereas a slightly missed spam email only causes mild annoyance."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "A spam model predicted 50 emails as Spam; 40 were actually Spam and 10 were valid work emails. What is its Precision?",
          listOf("0.20", "0.75", "0.80", "0.90"),
          2,
          "Precision = TP / (TP + FP) = 40 / (40 + 10) = 40 / 50 = 0.80."
        )
      )
    ),
    MLLesson(
      id = "ml_t_76", number = 76, module = MLModule.MODULE_9, level = MLLevel.ADVANCED,
      topicName = "Recall",
      introduction = "In cancer screening or terrorist threat detection, missing ONE true positive case can be fatal. **Recall** focuses purely on catching as many real positives as possible.",
      definition = "Recall (Sensitivity / True Positive Rate) measures the fraction of all actual positive cases successfully caught by the model: `Recall = TP / (TP + FN)`.",
      detailedExplanation = "Recall answers: **'Out of all truly positive cases in reality, what share did we catch?'** Lowering the classification threshold (`0.5 -> 0.25`) flags more borderline cases, raising Recall at the cost of lower Precision (Precision-Recall Tradeoff).",
      importantConcepts = listOf(
        "Formula: `TP / (TP + FN)`.",
        "Also called **Sensitivity** in medicine and **True Positive Rate (TPR)** on ROC curves.",
        "Optimizing Recall minimizes **False Negatives**."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Recall (TPR)", "Fraction of actual positives detected: `TP / (TP + FN)`."),
        MLClassificationItem("Specificity (TNR)", "Fraction of actual negatives cleared correctly: `TN / (TN + FP)`.")
      ),
      syntax = """from sklearn.metrics import recall_score
rec = recall_score(y_true, y_pred, pos_label=1)""",
      exampleSummary = "Calculate Recall from True Positives and False Negatives on the same binary diagnostic predictions.",
      workingProgram = """y_true = [1, 0, 1, 0, 1, 0]  # 3 actual positives
y_pred = [1, 1, 1, 0, 0, 0]  # caught 2, missed 1 (index 4)

tp = sum(t == 1 and p == 1 for t, p in zip(y_true, y_pred))
fn = sum(t == 1 and p == 0 for t, p in zip(y_true, y_pred))
recall = tp / (tp + fn) if (tp + fn) > 0 else 0.0

print(f"TP={tp}, FN={fn}")
print(f"Recall = {tp}/{tp+fn} = {recall:.4f}")""",
      sampleInput = "y_true=[1,0,1,0,1,0], y_pred=[1,1,1,0,0,0]",
      expectedOutput = """TP=2, FN=1
Recall = 2/3 = 0.6667""",
      lineByLineExplanation = listOf(
        MLLineExplanation("fn = sum(t == 1 and p == 0 ...)", "Counts actual positive sample missed by the model (FN=1)."),
        MLLineExplanation("tp / (tp + fn)", "Recall = 2 / 3 = 0.6667.")
      ),
      realWorldApplications = listOf(
        "Disease tumor screening, jet engine failure sensors, credit-card fraud prevention"
      ),
      advantages = listOf(
        "Directly protects against catastrophic missed detections (False Negatives)"
      ),
      disadvantages = listOf(
        "Can be gamed trivially by predicting `'Positive'` on EVERY input (`Recall = 100%`, Precision awful!)"
      ),
      importantPoints = listOf(
        "Tune threshold on Validation Precision-Recall curves to hit your target Recall floor (e.g., 95% fraud catch rate).",
        "Remember the Precision-Recall seesaw: pushing threshold down lifts Recall and lowers Precision."
      ),
      practicePrograms = listOf(
        "Compute Specificity `TN / (TN + FP)` alongside Recall for the same `y_true` and `y_pred`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Give a clear example where Recall should be prioritized over Precision.",
          "Malignant tumor screening or airplane component crack inspection: a False Positive only triggers a cheap follow-up test, whereas a False Negative (missing a real tumor or crack) costs lives."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Out of 25 actual fraud transactions, a model detected 20 and missed 5. What is its Recall?",
          listOf("0.20", "0.75", "0.80", "0.85"),
          2,
          "Recall = TP / (TP + FN) = 20 / (20 + 5) = 20 / 25 = 0.80."
        )
      )
    ),
    MLLesson(
      id = "ml_t_77", number = 77, module = MLModule.MODULE_9, level = MLLevel.ADVANCED,
      topicName = "F1 Score",
      introduction = "How do you score a model with ONE balanced number when Precision is 0.99 and Recall is 0.05? Ordinary averages lie (`0.52`)—you need the Harmonic Mean (**F1 Score**).",
      definition = "F1 Score is the **Harmonic Mean** of Precision and Recall: `F1 = 2 * (Precision * Recall) / (Precision + Recall)`, reaching 1.0 only when BOTH Precision and Recall are high.",
      detailedExplanation = "Why Harmonic Mean instead of Arithmetic Mean `(P + R)/2`? Because Harmonic Mean heavily punishes extreme imbalance! A dummy predicting all 1s might have Recall = 1.0 and Precision = 0.02: Arithmetic Mean looks okay at `0.51`, whereas F1 plunges to `0.039`, exposing the useless classifier immediately. Generalized `F_beta` weights Recall `beta` times as strongly (`F2` favors Recall; `F0.5` favors Precision).",
      importantConcepts = listOf(
        "Formula: `F1 = 2*P*R / (P + R) = 2*TP / (2*TP + FP + FN)`.",
        "Always falls closer to the smaller of Precision or Recall.",
        "Standard primary metric for imbalanced classification benchmarks."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Binary F1 Score", "Equal harmonic weight on positive Precision and Recall."),
        MLClassificationItem("Macro / Weighted / Micro F1", "Multi-class aggregation variants across labels.")
      ),
      syntax = """from sklearn.metrics import f1_score
f1 = f1_score(y_true, y_pred)""",
      exampleSummary = "Compare F1 Score (Harmonic Mean) against Arithmetic Mean across balanced vs skewed Precision/Recall pairs.",
      workingProgram = """def compare_means(p, r):
    arith = (p + r) / 2
    f1 = (2 * p * r) / (p + r)
    print(f"P={p:.2f}, R={r:.2f} -> ArithMean={arith:.4f}, F1={f1:.4f}")

compare_means(0.80, 0.60)
compare_means(1.00, 0.02)""",
      sampleInput = "Pairs (P=0.80, R=0.60) and imbalanced dummy (P=1.00, R=0.02)",
      expectedOutput = """P=0.80, R=0.60 -> ArithMean=0.7000, F1=0.6857
P=1.00, R=0.02 -> ArithMean=0.5100, F1=0.0392""",
      lineByLineExplanation = listOf(
        MLLineExplanation("(2 * p * r) / (p + r)", "Yields 0.6857 when P=0.80, R=0.60 and collapses cleanly to 0.0392 when R drops to 0.02.")
      ),
      realWorldApplications = listOf(
        "Named Entity Recognition (NER), imbalanced fraud & medical F1 leaderboards"
      ),
      advantages = listOf(
        "Prevents models from gaming either Precision or Recall in isolation"
      ),
      disadvantages = listOf(
        "Assumes False Positives and False Negatives carry equal cost (use `F_beta` when one matters more)"
      ),
      importantPoints = listOf(
        "Recall F1 ignores True Negatives completely—use ROC-AUC or MCC if TN quality matters equally.",
        "For multi-class imbalanced targets, report `macro F1` (treats all classes equally) alongside `weighted F1`."
      ),
      practicePrograms = listOf(
        "Compute `F2 = (1 + 2^2) * P * R / (2^2 * P + R)` emphasizing Recall twice as heavily."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why does F1 Score use the Harmonic Mean instead of the Arithmetic Mean?",
          "Arithmetic Mean lets a degenerate classifier with `Precision=0.01, Recall=1.00` hide behind a `0.505` average. Harmonic Mean pulls sharply toward the lower metric (`0.0198`), forcing high performance on BOTH Precision and Recall."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What is the F1 Score when Precision = 0.80 and Recall = 0.80?",
          listOf("0.64", "0.80", "1.00", "1.60"),
          1,
          "2 * 0.80 * 0.80 / (0.80 + 0.80) = 1.28 / 1.60 = 0.80."
        )
      )
    ),
    MLLesson(
      id = "ml_t_78", number = 78, module = MLModule.MODULE_9, level = MLLevel.ADVANCED,
      topicName = "Confusion Matrix",
      introduction = "A single accuracy number hides WHICH mistakes a classifier makes. The Confusion Matrix lays every hit and miss bare in one crystal-clear grid.",
      definition = "A Confusion Matrix is an `N x N` summary table comparing actual ground-truth classes (rows) against predicted classes (columns), exposing TP, TN, FP, and FN counts directly.",
      detailedExplanation = "In binary classification (`0 = Negative`, `1 = Positive`): Top-Left = **TN**, Top-Right = **FP** (Type I error), Bottom-Left = **FN** (Type II error), Bottom-Right = **TP**. Every single classification metric—Accuracy, Precision, Recall, Specificity, and F1—derives directly from these 4 numbers! Multi-class matrices reveal which classes get confused (e.g., `3` misread as `8`).",
      importantConcepts = listOf(
        "TP (True Positive), TN (True Negative).",
        "FP (False Positive / Type I Error), FN (False Negative / Type II Error).",
        "All sums add to total test sample count: `TP + TN + FP + FN == N`."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Binary Confusion Matrix (2x2)", "Directly computes Accuracy, Precision, Recall, Specificity, F1."),
        MLClassificationItem("Multi-Class Confusion Matrix (KxK)", "Diagonal cells show correct counts; off-diagonals expose pair confusion.")
      ),
      syntax = """from sklearn.metrics import confusion_matrix, ConfusionMatrixDisplay
cm = confusion_matrix(y_true, y_pred)""",
      exampleSummary = "Build a 2x2 Confusion Matrix from scratch and derive Accuracy, Precision, and Recall directly from its 4 cells.",
      workingProgram = """y_true = [1, 1, 1, 0, 0, 0, 1, 0]
y_pred = [1, 0, 1, 0, 1, 0, 1, 0]

tn = sum(t == 0 and p == 0 for t, p in zip(y_true, y_pred))
fp = sum(t == 0 and p == 1 for t, p in zip(y_true, y_pred))
fn = sum(t == 1 and p == 0 for t, p in zip(y_true, y_pred))
tp = sum(t == 1 and p == 1 for t, p in zip(y_true, y_pred))

print("Confusion Matrix [[TN, FP], [FN, TP]]:")
print(f"[[{tn}, {fp}], [{fn}, {tp}]]")
print(f"Accuracy={(tp+tn)/len(y_true):.2f}, Precision={tp/(tp+fp):.2f}, Recall={tp/(tp+fn):.2f}")""",
      sampleInput = "8 binary ground truth and predicted labels",
      expectedOutput = """Confusion Matrix [[TN, FP], [FN, TP]]:
[[3, 1], [1, 3]]
Accuracy=0.75, Precision=0.75, Recall=0.75""",
      lineByLineExplanation = listOf(
        MLLineExplanation("[[tn, fp], [fn, tp]]", "Matches Scikit-learn's exact `confusion_matrix` layout where row 0 = actual 0, row 1 = actual 1."),
        MLLineExplanation("Precision=3/4=0.75, Recall=3/4=0.75", "All key metrics compute directly from the 4 matrix cells.")
      ),
      realWorldApplications = listOf(
        "Debugging multi-class vision/OCR classifiers (`0` vs `O`, `5` vs `S`)"
      ),
      advantages = listOf(
        "Instant X-ray of exactly which class pairs are failing and whether errors are FP or FN"
      ),
      disadvantages = listOf(
        "Becomes visually huge (`1000 x 1000`) when there are hundreds of classes"
      ),
      importantPoints = listOf(
        "In Scikit-learn (`confusion_matrix(y_true, y_pred)`), Row = Actual, Column = Predicted (`cm[0][1]` is FP, `cm[1][0]` is FN).",
        "Type I Error = False Positive; Type II Error = False Negative."
      ),
      practicePrograms = listOf(
        "Compute False Positive Rate `FP / (FP + TN)` from the matrix `[[3, 1], [1, 3]]` (`1/4 = 0.25`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Map Type I and Type II errors onto a Confusion Matrix.",
          "Type I Error is a **False Positive (FP)** (wrongly rejecting a true negative / false alarm), and Type II Error is a **False Negative (FN)** (failing to catch a true positive)."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "In Scikit-learn's `confusion_matrix(y_true, y_pred)` layout `[[50, 5], [10, 35]]`, how many False Negatives occurred?",
          listOf("50", "5", "10", "35"),
          2,
          "Row 1 (actual positive) has FN = 10 predicted as negative and TP = 35 predicted as positive."
        )
      )
    ),
    MLLesson(
      id = "ml_t_79", number = 79, module = MLModule.MODULE_9, level = MLLevel.ADVANCED,
      topicName = "Mean Squared Error",
      introduction = "Classification counts right vs wrong labels, whereas Regression measures HOW FAR numeric predictions missed the target. **MSE** is the backbone loss and evaluation metric of Regression.",
      definition = "Mean Squared Error (MSE) measures the average squared difference between predicted values and actual targets: `MSE = (1/N) * sum((y_i - y_hat_i)^2)`, with `RMSE = sqrt(MSE)` restoring original units.",
      detailedExplanation = "Squaring errors ensures positive and negative misses never cancel out (`+5` and `-5` don't average to `0`) and heavily penalizes huge wild mistakes (`10^2 = 100`, vs `2^2 = 4`). Use **MSE** as a smooth differentiable training loss, **RMSE** when communicating dollar/meter error size to stakeholders, and **MAE** (`|y - y_hat|`) when outliers shouldn't dominate.",
      importantConcepts = listOf(
        "MSE: Average squared error `(y - y_hat)^2` (squared units!).",
        "RMSE: `sqrt(MSE)` (same unit as target `y`, e.g. Dollars).",
        "MAE: `(1/N) * sum(|y - y_hat|)` — linear error weighting, outlier-robust."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("MSE / RMSE", "Penalizes large outlier errors quadratically; smooth gradient everywhere."),
        MLClassificationItem("MAE & R-Squared", "Median-aligned robust error (MAE) and variance-explained score (`R^2 <= 1.0`).")
      ),
      syntax = """from sklearn.metrics import mean_squared_error, root_mean_squared_error, r2_score
mse = mean_squared_error(y_test, preds)
rmse = root_mean_squared_error(y_test, preds)""",
      exampleSummary = "Compute MSE, RMSE, and MAE from actual vs predicted numbers in Python.",
      workingProgram = """import math

y_true = [10, 20, 30]
y_pred = [12, 18, 34]

sq_errors = [(y - yh) ** 2 for y, yh in zip(y_true, y_pred)]
abs_errors = [abs(y - yh) for y, yh in zip(y_true, y_pred)]

mse = sum(sq_errors) / len(y_true)
rmse = math.sqrt(mse)
mae = sum(abs_errors) / len(y_true)

print(f"MSE  = {mse:.4f}")
print(f"RMSE = {rmse:.4f}")
print(f"MAE  = {mae:.4f}")""",
      sampleInput = "y_true=[10, 20, 30], y_pred=[12, 18, 34]",
      expectedOutput = """MSE  = 8.0000
RMSE = 2.8284
MAE  = 2.6667""",
      lineByLineExplanation = listOf(
        MLLineExplanation("(y - yh) ** 2", "Squares errors [-2, 2, -4] -> [4, 4, 16], averaging to MSE = 24 / 3 = 8.0."),
        MLLineExplanation("math.sqrt(mse)", "Takes square root -> RMSE = 2.8284 (> MAE 2.6667 due to the -4 error penalty).")
      ),
      realWorldApplications = listOf(
        "Optimizing housing valuation, electricity demand, and delivery ETA models"
      ),
      advantages = listOf(
        "Differentiable convex loss everywhere—ideal for gradient optimization"
      ),
      disadvantages = listOf(
        "Very sensitive to single extreme outlier data points (e.g. a $100M mansion error squares to astronomical loss)"
      ),
      importantPoints = listOf(
        "Mathematical invariant: `RMSE >= MAE` ALWAYS!",
        "Check `R^2` alongside RMSE: a great RMSE of $50k means nothing if houses only cost $60k."
      ),
      practicePrograms = listOf(
        "Compute `R^2 = 1 - SS_res / SS_tot` for `y_true=[10, 20, 30]`, `y_pred=[12, 18, 34]` (`1 - 24/200 = 0.88`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "When would you choose MAE over RMSE/MSE as your primary regression metric?",
          "Choose **MAE** when your dataset contains corrupt outliers you don't want distorting the model, or when every dollar/minute of error costs the business linearly; choose **RMSE** when large rare misses are disproportionately dangerous."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "For predictions on values `y = [10, 20]` yielding `y_hat = [13, 16]`, what is the MSE?",
          listOf("3.5", "7.0", "12.5", "25.0"),
          2,
          "Errors are -3 and +4 -> squared errors are 9 and 16 -> MSE = (9 + 16) / 2 = 12.5."
        )
      )
    ),
    MLLesson(
      id = "ml_t_80", number = 80, module = MLModule.MODULE_9, level = MLLevel.ADVANCED,
      topicName = "Cross Validation",
      introduction = "A lucky or unlucky single random Train/Val split can mislead you completely on datasets with 500–5,000 rows. Cross Validation tests every slice fairly!",
      definition = "K-Fold Cross Validation splits the training set into `K` equal folds (typically `K = 5` or `10`), trains `K` separate times using `K-1` folds for training and 1 held-out fold for validation, and averages all `K` validation scores.",
      detailedExplanation = "Each sample gets to act as validation exactly once and training `K-1` times, reporting both **Mean Score** and **Standard Deviation** (stability!). In imbalanced classification, **StratifiedKFold** guarantees identical class ratios inside every fold. Remember: wrap all scalers/imputers inside `Pipeline` so preprocessing runs strictly inside each fold!",
      importantConcepts = listOf(
        "Standard K-Fold (`K=5` or `K=10`) vs StratifiedKFold (classification default in sklearn!).",
        "TimeSeriesSplit: Expanding chronological window for time-ordered series (no future leakage!).",
        "GroupKFold: Keeps same patient/user inside one fold only."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("StratifiedKFold", "Default for classification—preserves class frequencies per fold."),
        MLClassificationItem("LOOCV (Leave-One-Out)", "K = N; maximal training data, huge compute cost, high variance per fold.")
      ),
      syntax = """from sklearn.model_selection import cross_val_score
scores = cross_val_score(pipeline, X_train, y_train, cv=5, scoring="f1")
print(scores.mean(), scores.std())""",
      exampleSummary = "Simulate 5-fold cross-validation score aggregation computing mean accuracy and stability standard deviation.",
      workingProgram = """import math

fold_accuracies = [0.84, 0.88, 0.86, 0.82, 0.90]
k = len(fold_accuracies)

mean_cv = sum(fold_accuracies) / k
std_cv = math.sqrt(sum((s - mean_cv) ** 2 for s in fold_accuracies) / k)

print("5-Fold Accuracies:", fold_accuracies)
print(f"CV Summary: {mean_cv*100:.2f}% +/- {std_cv*100:.2f}%")""",
      sampleInput = "5 validation fold accuracies [0.84, 0.88, 0.86, 0.82, 0.90]",
      expectedOutput = """5-Fold Accuracies: [0.84, 0.88, 0.86, 0.82, 0.90]
CV Summary: 86.00% +/- 2.83%""",
      lineByLineExplanation = listOf(
        MLLineExplanation("sum(fold_accuracies) / k", "Averages 5 unseen fold evaluations = 0.8600."),
        MLLineExplanation("std_cv", "Quantifies fold-to-fold variance (+/- 2.83%) so you spot unstable models.")
      ),
      realWorldApplications = listOf(
        "Kaggle competitions, medical tabular studies, and reliable hyperparameter selection"
      ),
      advantages = listOf(
        "Uses 100% of training rows for validation without wasting a large static chunk"
      ),
      disadvantages = listOf(
        "Trains `K` models instead of 1—5x or 10x slower for giant neural networks"
      ),
      importantPoints = listOf(
        "NEVER run `StandardScaler().fit_transform(X)` BEFORE `cross_val_score`—wrap it in `make_pipeline`!",
        "Run CV exclusively inside `X_train`—keep `X_test` untouched until the end."
      ),
      practicePrograms = listOf(
        "Generate 5 sequential fold index slices from a list of 15 items using Python slicing."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why must preprocessing like `StandardScaler` or `SMOTE` happen INSIDE each Cross-Validation loop rather than before splitting folds?",
          "Scaling or oversampling the entire dataset before K-Fold leaks validation-fold statistics (or synthetic copies of validation points) into training folds, artificially inflating CV accuracy."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which CV splitter must be used instead of shuffled K-Fold when forecasting daily retail sales from past months?",
          listOf("StratifiedKFold", "TimeSeriesSplit", "LeaveOneOut", "RepeatedKFold"),
          1,
          "`TimeSeriesSplit` enforces chronological ordering so validation folds always occur strictly AFTER training folds."
        )
      )
    ),
    MLLesson(
      id = "ml_t_81", number = 81, module = MLModule.MODULE_9, level = MLLevel.ADVANCED,
      topicName = "Hyperparameter Tuning",
      introduction = "Weights are learned automatically by `.fit()`. Settings like `n_estimators`, `max_depth`, `learning_rate`, and `C` must be chosen beforehand—and Hyperparameter Tuning automates finding the best combination.",
      definition = "Hyperparameter Tuning is the systematic search (using Cross-Validation) over model configuration parameters not learned directly from training weights to maximize validation generalization.",
      detailedExplanation = "**GridSearchCV** evaluates every Cartesian combination exhaustively (great for small 2–3 parameter grids). **RandomizedSearchCV** samples random configurations across continuous ranges—discovering strong setups exponentially faster when only 2 of 6 hyperparameters matter. **Bayesian Optimization (Optuna)** learns from past trials to focus promising zones.",
      importantConcepts = listOf(
        "Parameters (learned internally: slope `w`, splits) vs Hyperparameters (external dials: `C`, `max_depth`, `k`).",
        "Grid Search: Exhaustive (`3 x 4 x 5 = 60` CV runs).",
        "Random Search / Optuna: Scales gracefully to 5+ hyperparameters."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("GridSearchCV", "Evaluates every exact value combination in `param_grid`."),
        MLClassificationItem("RandomizedSearchCV", "Samples `n_iter` random candidates—usually beats Grid Search per GPU/CPU hour!"),
        MLClassificationItem("Bayesian Search (Optuna)", "Uses surrogate probability models (TPE) to propose smarter next trials.")
      ),
      syntax = """from sklearn.model_selection import GridSearchCV
grid = GridSearchCV(
    RandomForestClassifier(random_state=42),
    param_grid={"max_depth": [4, 8, 12], "n_estimators": [100, 200]},
    cv=5, scoring="roc_auc", n_jobs=-1
).fit(X_train, y_train)""",
      exampleSummary = "Run a deterministic hyperparameter grid sweep over `(C, gamma)` scores and extract best configuration.",
      workingProgram = """# Simulated 5-fold CV accuracy scores across a 2x3 hyperparameter grid
grid_results = [
    {"C": 0.1,  "kernel": "linear", "cv_acc": 0.81},
    {"C": 1.0,  "kernel": "linear", "cv_acc": 0.84},
    {"C": 0.1,  "kernel": "rbf",    "cv_acc": 0.83},
    {"C": 1.0,  "kernel": "rbf",    "cv_acc": 0.91},
    {"C": 10.0, "kernel": "rbf",    "cv_acc": 0.89},
    {"C": 10.0, "kernel": "linear", "cv_acc": 0.84}
]

total_fits = len(grid_results) * 5  # 6 configs * 5 folds
best_cfg = max(grid_results, key=lambda r: r["cv_acc"])

print("Total cross-val fits run:", total_fits)
print("Best Hyperparameters    :", best_cfg)""",
      sampleInput = "6 hyperparameter combinations x 5 CV folds",
      expectedOutput = """Total cross-val fits run: 30
Best Hyperparameters    : {'C': 1.0, 'kernel': 'rbf', 'cv_acc': 0.91}""",
      lineByLineExplanation = listOf(
        MLLineExplanation("len(grid_results) * 5", "Shows why GridSearch multiplies quickly (`6 configs * 5 folds = 30 model trainings`)."),
        MLLineExplanation("max(grid_results, ...)", "Selects `{'C': 1.0, 'kernel': 'rbf'}` achieving highest 0.91 CV accuracy.")
      ),
      realWorldApplications = listOf(
        "Automated tuning of XGBoost `learning_rate`, `max_depth`, and `subsample` before production release"
      ),
      advantages = listOf(
        "Replaces manual trial-and-error guessing with reproducible, CV-validated model selection"
      ),
      disadvantages = listOf(
        "Combinatorial explosion: 5 hyperparameters with 5 choices each = 3,125 x 5 = 15,625 fits!"
      ),
      importantPoints = listOf(
        "Inside a `Pipeline`, prefix parameter names with the step name + double underscore (`'svc__C': [0.1, 1, 10]`).",
        "After tuning finishes, inspect `grid.best_estimator_` on `X_test`."
      ),
      practicePrograms = listOf(
        "Calculate total fits required for a 4x3x5 grid using 10-fold cross-validation (`600`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why does Randomized Search often outperform Grid Search on the same compute budget?",
          "Most datasets have only 1–2 super-sensitive hyperparameters. With 25 runs, a 5x5 Grid only tries 5 distinct values of the critical parameter (repeating them on 5 useless combos), whereas 25 random trials test 25 unique values!"
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "How many total model trainings does `GridSearchCV` execute for `param_grid={'n_estimators': [50, 100, 200], 'max_depth': [3, 5]}` with `cv=5`?",
          listOf("5", "6", "15", "30"),
          3,
          "3 values * 2 values = 6 combinations * 5 CV folds = 30 total trainings (+1 final refit if `refit=True`)."
        )
      )
    )
  )
}
