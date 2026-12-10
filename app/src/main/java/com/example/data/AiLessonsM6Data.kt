package com.example.data

import com.example.model.AiClassificationItem
import com.example.model.AiLesson
import com.example.model.AiLessonInterviewQa
import com.example.model.AiLessonMcq
import com.example.model.AiLevel
import com.example.model.AiLineExplanation
import com.example.model.AiModule
import com.example.model.AiTermItem

object AiLessonsM6Data {
  val lessons: List<AiLesson> = listOf(
    // ==================== MODULE 6: MACHINE LEARNING IN AI (78-94) ====================
    AiLesson(
      id = "ai_t_078", number = 78, module = AiModule.MODULE_6, level = AiLevel.INTERMEDIATE,
      topicName = "Machine Learning Fundamentals",
      introduction = "Within Artificial Intelligence, Machine Learning provides the mathematical engines that generalize directly from historical observations without rigid manual rule coding.",
      definition = "Machine Learning inside AI encompasses algorithms optimizing hypothesis functions `f(x; theta)` from training examples `(X, y)` or unlabeled distributions `X` to predict unseen samples accurately.",
      detailedExplanation = "An ML workflow follows crisp lifecycle boundaries: frame business goal as Regression/Classification/Clustering/RL -> split Clean Train/Val/Test -> engineer leak-free features -> benchmark simple baseline -> tune ensemble or linear estimators -> deploy with drift monitoring.",
      completeConceptInfo = "Key framing equation: Task (T) + Data Experience (E) + Metric (P) = Measurable ML Improvement.",
      importantTerminology = listOf(
        AiTermItem("Hypothesis Space", "Family of candidate functions (lines, trees, hyperplanes) searchable by an algorithm."),
        AiTermItem("Inductive Bias", "Assumptions a learner makes to generalize beyond seen samples (e.g., smoothness or linear boundaries).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Parametric Learners", "Fixed parameter count (Linear/Logistic Regression, Neural Nets)."),
        AiClassificationItem("Non-Parametric Learners", "Complexity grows with data (KNN, Decision Trees).")
      ),
      workingPrinciples = "Search Hypothesis Space for parameters minimizing Regularized Empirical Loss on Train data.",
      architectureComponents = "Data Splitter -> Feature Transformer -> Estimator `.fit()` -> Unseen Evaluation.",
      syntax = """# Canonical Scikit-learn workflow
model.fit(X_train, y_train)
preds = model.predict(X_test)""",
      exampleSummary = "Demonstrate a zero-dependency ML baseline classifier benchmarking majority class vs feature threshold.",
      workingProgram = """# Comparing Majority Baseline vs Feature Rule in ML Framing
data = [(1, 0), (2, 0), (4, 1), (5, 1), (6, 1)]
majority_label = 1
base_acc = sum(1 for _, y in data if y == majority_label) / len(data)
learned_acc = sum(1 for x, y in data if (1 if x >= 3 else 0) == y) / len(data)
print(f"Majority Baseline Acc={base_acc*100:.1f}% | Feature Rule Acc={learned_acc*100:.1f}%")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python ml_in_ai_intro.py` to compare baseline vs learned threshold.",
      sampleInput = "5 labeled feature pairs",
      sampleStdin = "",
      expectedOutput = "Majority Baseline Acc=60.0% | Feature Rule Acc=100.0%",
      lineByLineExplanation = listOf(
        AiLineExplanation("base_acc", "Measures dummy constant-prediction baseline every real model must beat."),
        AiLineExplanation("learned_acc", "Evaluates discriminative power added by input feature `x`.")
      ),
      realWorldApplications = listOf("Churn forecasting", "Dynamic pricing engines", "Credit risk modeling"),
      advantages = listOf("Scales across huge datasets without brittle manual `if-else` trees"),
      disadvantages = listOf("Garbage training labels guarantee broken predictions ('garbage in, garbage out')"),
      practicalUseCases = listOf("Framing any business task into clean tabular ML inputs"),
      importantNotes = listOf("Always compute the dummy/majority baseline first—an 85%-accurate fraud detector is useless if 99% of transactions are legitimate!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Compare Parametric vs Non-Parametric ML models.", "Parametric models assume fixed functional shape and constant parameter count regardless of N (Logistic Regression); Non-parametric models scale capacity dynamically with dataset size (KNN, Decision Trees)."),
        AiLessonInterviewQa("What is Inductive Bias?", "Underlying structural assumptions helping an algorithm generalize—such as Linear Regression assuming additive linear relationships.")
      ),
      practiceQuestions = listOf("Test imbalanced labels `[0,0,0,0,1]` to see why majority accuracy reaches 80% silently."),
      mcqs = listOf(
        AiLessonMcq("Which ML model family fixes parameter count regardless of dataset row count?", listOf("Parametric Models (e.g. Linear Regression)", "KNN", "Unlimited-Depth Trees", "Lookup Tables"), 0, "Parametric models hold one weight per input feature regardless of N."),
        AiLessonMcq("Why build a majority-class dummy baseline first?", listOf("Sets minimum accuracy benchmark to ensure the real model actually learns signal", "Speeds up CSS", "Compresses images", "Replaces validation"), 0, "Dummy baselines expose misleading accuracy on skewed datasets.")
      )
    ),
    AiLesson(
      id = "ai_t_079", number = 79, module = AiModule.MODULE_6, level = AiLevel.INTERMEDIATE,
      topicName = "Supervised Learning",
      introduction = "Whenever historical examples carry known ground-truth answers—like tagged spam emails or past house sale prices—Supervised Learning excels.",
      definition = "Supervised Learning trains a mapping function `f: X -> y` from labeled input-output pairs `(x_i, y_i)` to predict discrete categories (Classification) or continuous quantities (Regression) on new data.",
      detailedExplanation = "Human annotators, transaction logs, or physical sensors supply ground-truth labels `y`. During training, predictions `y_hat = f(x)` are compared against `y` via a loss function (Cross-Entropy for classes, MSE for numbers), adjusting parameters to minimize unseen generalization error.",
      completeConceptInfo = "Output type decides model family: Discrete classes -> Classification; Continuous scalars -> Regression.",
      importantTerminology = listOf(
        AiTermItem("Labeled Sample `(X, y)`", "Feature vector paired with verified target answer."),
        AiTermItem("Ground Truth", "Authoritative historical target label used as supervisory teacher.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Classification", "Predicts discrete category (`Spam`/`Ham`, `0..9`)."),
        AiClassificationItem("Regression", "Predicts continuous real value (`Price`, `Temperature`).")
      ),
      workingPrinciples = "Minimize `E[Loss(y, f(x))]` over labeled dataset splits.",
      architectureComponents = "Labeled Corpus -> Train/Test Splitter -> Supervised Estimator -> Held-Out Scorer.",
      syntax = """# Scikit-learn supervised training pattern
clf = LogisticRegression().fit(X_train, y_train)""",
      exampleSummary = "Demonstrate supervised training of a nearest-neighbor tabular classifier from labeled `(feature, class)` pairs.",
      workingProgram = """# Supervised Classification via Labeled Training Pairs
train_X_y = [(10, "Low"), (20, "Low"), (75, "High"), (90, "High")]
query_x = float(input().strip() or "68")
nearest_x, pred_label = min(train_X_y, key=lambda item: abs(item[0] - query_x))
print(f"Query x={query_x} -> Nearest labeled point={nearest_x} -> Supervised Label={pred_label}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python supervised_ai.py` with query score (default 68).",
      sampleInput = "68",
      sampleStdin = "68",
      expectedOutput = "Query x=68.0 -> Nearest labeled point=75 -> Supervised Label=High",
      lineByLineExplanation = listOf(
        AiLineExplanation("train_X_y = [...]", "Stores explicit labeled ground-truth teacher pairs."),
        AiLineExplanation("min(..., key=lambda item: abs(item[0] - query_x))", "Transfers known label from closest training example.")
      ),
      realWorldApplications = listOf("Email spam classification", "Housing price valuation", "Medical image diagnosis"),
      advantages = listOf("Clear quantitative accuracy benchmarks against ground-truth answers"),
      disadvantages = listOf("Requires expensive manual labeling (`y`) for large new domains"),
      practicalUseCases = listOf("Churn prediction, medical triage, credit scoring"),
      importantNotes = listOf("Clean consistent labeling (`y`) often boosts accuracy more than swapping estimators."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Differentiate Classification vs Regression inside Supervised Learning.", "Classification predicts discrete category labels (Fraud/Normal); Regression predicts continuous numbers (Salary, Price).")
      ),
      practiceQuestions = listOf("Add a middle 'Medium' class at `x=45` and `x=50`."),
      mcqs = listOf(
        AiLessonMcq("Predicting tomorrow's exact air temperature in Celsius is which task?", listOf("Classification", "Regression", "Clustering", "Tokenization"), 1, "Continuous numerical prediction is Regression."),
        AiLessonMcq("What makes learning 'Supervised'?", listOf("Requires zero data", "Training pairs include known target labels `y`", "Runs without optimizers", "Uses only K-Means"), 1, "Target labels supervise error correction during training.")
      )
    ),
    AiLesson(
      id = "ai_t_080", number = 80, module = AiModule.MODULE_6, level = AiLevel.INTERMEDIATE,
      topicName = "Unsupervised Learning",
      introduction = "Most data generated globally carries no human labels at all—Unsupervised Learning discovers hidden clusters, compressions, and anomalies automatically.",
      definition = "Unsupervised Learning finds latent groupings (Clustering), lower-dimensional manifolds (PCA), density patterns, or unusual outliers purely from unlabeled inputs `X` without target labels `y`.",
      detailedExplanation = "Without a teacher label `y`, unsupervised models optimize internal structure: grouping similar shoppers into marketing segments (K-Means, DBSCAN), compressing 1,000 correlated sensors into 10 uncorrelated principal axes (PCA), or isolating abnormal fraud packets far from dense clusters.",
      completeConceptInfo = "Key tasks: Clustering (`K-Means`, `DBSCAN`), Dimensionality Reduction (`PCA`, `UMAP`), and Anomaly Detection (`Isolation Forest`).",
      importantTerminology = listOf(
        AiTermItem("Latent Cluster", "Hidden sub-group of similar unlabeled records discovered automatically."),
        AiTermItem("Dimensionality Reduction", "Compressing wide feature tables into compact informative axes.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Clustering", "Grouping customer behaviors or embedding topics."),
        AiClassificationItem("Dimensionality & Anomaly", "PCA compression and outlier isolation.")
      ),
      workingPrinciples = "Minimize intra-cluster variance or reconstruction error over unlabeled features `X`.",
      architectureComponents = "Unlabeled Feature Matrix -> Distance/Variance Optimizer -> Cluster IDs / Compressed Embeddings.",
      syntax = """# Unsupervised clustering pattern (no y passed!)
kmeans.fit(X_unlabeled)
cluster_ids = kmeans.labels_""",
      exampleSummary = "Discover two customer spend segments automatically from unlabeled numeric spending values.",
      workingProgram = """# Unsupervised 2-Cluster Discovery (No Labels Provided!)
spends = [12, 15, 18, 82, 88, 95]
c1, c2 = 15.0, 85.0
for _ in range(3):
    g1 = [x for x in spends if abs(x - c1) <= abs(x - c2)]
    g2 = [x for x in spends if abs(x - c1) > abs(x - c2)]
    c1, c2 = sum(g1) / len(g1), sum(g2) / len(g2)
print(f"Discovered Budget Group (centroid={c1:.1f}): {g1}")
print(f"Discovered Premium Group (centroid={c2:.1f}): {g2}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python unsupervised_ai.py` to discover hidden customer clusters cleanly.",
      sampleInput = "Unlabeled spend vector `[12, 15, 18, 82, 88, 95]`",
      sampleStdin = "",
      expectedOutput = """Discovered Budget Group (centroid=15.0): [12, 15, 18]
Discovered Premium Group (centroid=88.3): [82, 88, 95]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("abs(x - c1) <= abs(x - c2)", "Assigns unlabeled points to closest cluster centroid."),
        AiLineExplanation("c1, c2 = sum(g1)/len(g1), ...", "Re-centers prototypes purely from discovered cluster averages.")
      ),
      realWorldApplications = listOf("E-commerce customer segmentation", "Document topic clustering", "Server log anomaly alerting"),
      advantages = listOf("Eliminates manual data annotation costs completely"),
      disadvantages = listOf("Evaluating quality is subtler without ground-truth test labels (Silhouette score, human inspection)"),
      practicalUseCases = listOf("Exploratory topic discovery before supervised labeling"),
      importantNotes = listOf("Never pass `y` to `kmeans.fit()`—unsupervised learners discover patterns solely from `X`!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Give three major categories of Unsupervised Learning.", "Clustering (K-Means, DBSCAN), Dimensionality Reduction (PCA, t-SNE), and Anomaly Detection (Isolation Forest).")
      ),
      practiceQuestions = listOf("Verify convergence stability with starting centroids `c1=10, c2=90`."),
      mcqs = listOf(
        AiLessonMcq("Which algorithm operates purely on unlabeled inputs `X`?", listOf("Random Forest Classifier", "K-Means Clustering", "Logistic Regression", "XGBoost Regressor"), 1, "K-Means partitions unlabeled points into clusters without target labels."),
        AiLessonMcq("Which unsupervised task compresses 500 correlated features down to 20 uncorrelated ones?", listOf("PCA Dimensionality Reduction", "Softmax", "One-Hot Encoding", "Tokenization"), 0, "PCA projects data onto top orthogonal variance axes.")
      )
    ),
    AiLesson(
      id = "ai_t_081", number = 81, module = AiModule.MODULE_6, level = AiLevel.INTERMEDIATE,
      topicName = "Semi-Supervised Learning",
      introduction = "Annotation budgets are tight—medical radiologists might label 500 X-rays while hospitals store 100,000 unlabeled scans. Semi-Supervised Learning leverages both.",
      definition = "Semi-Supervised Learning combines a small labeled dataset `(X_L, y_L)` with a much larger unlabeled corpus `X_U` to improve generalization far beyond training on the tiny labeled set alone.",
      detailedExplanation = "Popular strategies include Self-Training (Pseudo-Labeling)—where a confident initial classifier labels high-confidence unlabeled items and retrains—and Consistency Regularization/Pretraining, where unsupervised representation models (like BERT or SimCLR) learn domain geometry across unlabeled corpora before fine-tuning on small labeled splits.",
      completeConceptInfo = "Key safeguard in Pseudo-Labeling: Accept synthetic labels ONLY above strict high-confidence cutoffs (e.g., `prob >= 0.90`) to avoid Confirmation Bias.",
      importantTerminology = listOf(
        AiTermItem("Pseudo-Labeling", "Assigning confident predicted labels from Model v1 onto unlabeled samples to expand training data."),
        AiTermItem("Confirmation Bias", "Risk of a model reinforcing its own noisy guesses if confidence thresholds are set too low.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Self-Training / Pseudo-Labeling", "Iterative high-confidence auto-labeling."),
        AiClassificationItem("Pretrain + Fine-Tune", "Unsupervised masked/contrastive pretraining + supervised head.")
      ),
      workingPrinciples = "Train on `L` -> Predict probabilities on `U` -> Promote samples with `max(prob) >= threshold` -> Retrain on `L + HighConf_U`.",
      architectureComponents = "Small Labeled Pool -> Seed Classifier -> Confidence Filter -> Expanded Training Dataset.",
      syntax = """# Pseudo-labeling confidence gate
if conf >= 0.90:
    pseudo_labeled.append((x_unlabeled, pred_class))""",
      exampleSummary = "Demonstrate confidence-gated Pseudo-Labeling expanding a small labeled dataset safely.",
      workingProgram = """# Semi-Supervised Confidence-Gated Pseudo-Labeling
labeled = [(1, 0), (2, 0), (8, 1), (9, 1)]
unlabeled = [1.5, 4.8, 8.7]

def score_point(x):
    p_one = min(1.0, max(0.0, (x - 1.0) / 8.0))
    return (1 if p_one >= 0.5 else 0), max(p_one, 1.0 - p_one)

accepted = []
for u in unlabeled:
    lbl, conf = score_point(u)
    status = "ACCEPTED pseudo-label" if conf >= 0.85 else "SKIPPED (too uncertain)"
    print(f"Unlabeled x={u}: pred={lbl}, conf={conf:.2f} -> {status}")
    if conf >= 0.85:
        accepted.append((u, lbl))
print(f"Expanded Training Size: {len(labeled)} -> {len(labeled) + len(accepted)}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python semi_supervised.py` to observe uncertain point rejection (`x=4.8`) vs confident promotion.",
      sampleInput = "4 labeled + 3 unlabeled items, gate=0.85",
      sampleStdin = "",
      expectedOutput = """Unlabeled x=1.5: pred=0, conf=0.94 -> ACCEPTED pseudo-label
Unlabeled x=4.8: pred=0, conf=0.52 -> SKIPPED (too uncertain)
Unlabeled x=8.7: pred=1, conf=0.96 -> ACCEPTED pseudo-label
Expanded Training Size: 4 -> 6""",
      lineByLineExplanation = listOf(
        AiLineExplanation("if conf >= 0.85:", "Rejects borderline `x=4.8` (`conf=0.52`) to prevent corrupting future retraining rounds."),
        AiLineExplanation("accepted.append((u, lbl))", "Safely grows training pool using high-confidence domain samples.")
      ),
      realWorldApplications = listOf("Medical radiology scan classification", "Web content moderation with millions of unlabeled posts"),
      advantages = listOf("Cuts human labeling cost 5x–20x while lifting accuracy over labeled-only baselines"),
      disadvantages = listOf("Confirmation bias snowballs errors if calibration thresholds aren't validated strictly on clean held-out data"),
      practicalUseCases = listOf("Expanding scarce annotated NLP corpora cleanly"),
      importantNotes = listOf("NEVER add pseudo-labeled records into your Validation/Test evaluation split—keep test labels 100% human-verified!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What prevents Pseudo-Labeling from reinforcing wrong predictions?", "Using high calibrated confidence thresholds (`>= 0.90`), diverse ensemble agreement, and strictly clean human-labeled validation sets.")
      ),
      practiceQuestions = listOf("Lower confidence gate to `0.50` and see noisy `x=4.8` sneak into training data."),
      mcqs = listOf(
        AiLessonMcq("Which data regime pairs 1% human labels with 99% unlabeled samples?", listOf("Reinforcement Learning", "Semi-Supervised Learning", "Pure Supervised", "Static Rule Tree"), 1, "Semi-Supervised Learning extracts gains from large unlabeled data alongside scarce labels."),
        AiLessonMcq("Should pseudo-labeled examples ever enter the Test split?", listOf("Yes", "No, test evaluation must remain strictly clean ground truth", "Only on Fridays", "Only for integers"), 1, "Evaluating on synthetic model guesses invalidates test accuracy.")
      )
    ),
    AiLesson(
      id = "ai_t_082", number = 82, module = AiModule.MODULE_6, level = AiLevel.INTERMEDIATE,
      topicName = "Reinforcement Learning",
      introduction = "How does an AI master Go, balance a quadruped robot, or tune traffic signals when nobody hands it a static answer sheet? By interacting and learning from Rewards.",
      definition = "Reinforcement Learning (RL) is a sequential decision-making paradigm where an Agent observes state `s_t`, selects action `a_t`, receives scalar reward `r_t`, and learns a policy maximizing expected cumulative discounted return.",
      detailedExplanation = "Unlike Supervised Learning, RL receives delayed feedback (`r_t` may arrive 50 moves later at game end!) and faces the Exploration vs Exploitation tradeoff: exploit known good moves or explore uncertain actions that might pay even higher? Q-Learning and Policy Gradients optimize state-action value tables or neural policies inside Markov Decision Processes (MDPs).",
      completeConceptInfo = "MDP Tuple `(S, A, P, R, gamma)`: States, Actions, Transition dynamics, Rewards, and Discount factor `gamma in [0, 1)`.",
      importantTerminology = listOf(
        AiTermItem("Policy `pi(a|s)`", "Agent strategy mapping current state to chosen action probabilities."),
        AiTermItem("Epsilon-Greedy Exploration", "Choosing random exploratory actions with probability `epsilon` and best known action with `1 - epsilon`.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Value-Based RL (Q-Learning / DQN)", "Learns expected return `Q(s, a)` per state-action."),
        AiClassificationItem("Policy-Based & Actor-Critic (PPO)", "Directly optimizes action distributions (used in robotics & LLM RLHF).")
      ),
      workingPrinciples = "Bellman Q-update: `Q(s, a) <- Q(s, a) + alpha * [r + gamma * max_a' Q(s', a') - Q(s, a)]`.",
      architectureComponents = "Environment (State, Reward) <-> Agent Policy (`argmax Q` + Exploration) -> Trajectory Memory.",
      syntax = """# Tabular Q-learning update rule
q[s][a] += alpha * (reward + gamma * max(q[next_s]) - q[s][a])""",
      exampleSummary = "Train a tabular Q-Learning agent navigating a 1D corridor `[0..3]` cleanly toward goal reward at `3`.",
      workingProgram = """# Tabular Q-Learning Agent Solving a 4-State Corridor [0 -> 1 -> 2 -> Goal(3)]
q = {s: {"left": 0.0, "right": 0.0} for s in range(4)}
alpha, gamma = 0.5, 0.9

for episode in range(1, 6):
    s = 0
    while s < 3:
        action = "right"
        next_s = s + 1
        reward = 10.0 if next_s == 3 else -0.5
        best_next = max(q[next_s].values())
        q[s][action] += alpha * (reward + gamma * best_next - q[s][action])
        s = next_s

for s in range(3):
    print(f"State {s} learned Q(right) = {q[s]['right']:.2f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python reinforcement_learning.py` to watch future reward propagate backward from State 2 -> State 0.",
      sampleInput = "4-state corridor, goal reward=+10, step=-0.5",
      sampleStdin = "",
      expectedOutput = """State 0 learned Q(right) = 4.92
State 1 learned Q(right) = 6.99
State 2 learned Q(right) = 9.69""",
      lineByLineExplanation = listOf(
        AiLineExplanation("q[s][action] += alpha * (reward + gamma * best_next - q[s][action])", "Updates expected discounted future reward via Temporal Difference error."),
        AiLineExplanation("State 0 learned Q(right) = 4.92", "Shows delayed goal reward propagating backward to early starting states.")
      ),
      realWorldApplications = listOf("AlphaZero & autonomous robotic locomotion", "LLM alignment via RLHF/PPO", "Data-center cooling optimization"),
      advantages = listOf("Discovers superhuman long-horizon strategies without human labeled demonstrations"),
      disadvantages = listOf("Sample-inefficient: requires thousands/millions of simulated episodes and careful reward shaping"),
      practicalUseCases = listOf("Sequential game/resource control where immediate answers aren't known"),
      importantNotes = listOf("Reward shaping bugs cause weird hacks (e.g., boat agent spinning in circles collecting score tokens instead of finishing race!)."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Explain the Exploration vs Exploitation tradeoff in Reinforcement Learning.", "Exploitation picks the highest-scoring known action for immediate reward; Exploration tests uncertain actions to avoid getting stuck in suboptimal habits."),
        AiLessonInterviewQa("What role does the discount factor `gamma` play?", "`gamma near 0` makes agents shortsighted; `gamma near 0.99` prioritizes long-horizon future rewards.")
      ),
      practiceQuestions = listOf("Run 15 episodes and watch `Q(right)` converge toward theoretical limits.", "Add epsilon-greedy choice using `random.random()`."),
      mcqs = listOf(
        AiLessonMcq("What guides learning in Reinforcement Learning instead of static `(X, y)` ground-truth labels?", listOf("Delayed scalar rewards from an interactive environment", "SQL primary keys", "CSV headers", "HTML tags"), 0, "Agents adapt actions by maximizing cumulative discounted rewards."),
        AiLessonMcq("Setting discount factor `gamma = 0` makes an RL agent:", listOf("Farsighted", "Purely greedy for immediate next-step reward only", "Unable to act", "Supervised"), 1, "`gamma = 0` zeroes out all future rewards beyond immediate `r_t`.")
      )
    ),
    AiLesson(
      id = "ai_t_083", number = 83, module = AiModule.MODULE_6, level = AiLevel.INTERMEDIATE,
      topicName = "Linear Regression",
      introduction = "Linear Regression is the essential starting baseline for every numerical prediction problem—transparent, fast, and mathematically exact.",
      definition = "Linear Regression fits a continuous linear relationship `y_hat = w_1*x_1 + ... + w_d*x_d + b` by minimizing the Mean Squared Error (Residual Sum of Squares) between predictions and targets.",
      detailedExplanation = "Each learned coefficient `w_j` carries clear interpretability: holding other variables constant, increasing `x_j` by 1 unit alters predicted `y` by `w_j`. Closed-form Normal Equations solve tiny datasets instantaneously, while Gradient Descent scales smoothly to massive dimensions. Ridge (L2) and Lasso (L1) prevent exploding weights on correlated inputs.",
      completeConceptInfo = "Key assumptions: Linear relationship, homoscedastic errors, minimal multicollinearity among predictors.",
      importantTerminology = listOf(
        AiTermItem("Ordinary Least Squares (OLS)", "Finding slope/intercept minimizing sum of squared vertical residuals."),
        AiTermItem("R-Squared (`R^2`)", "Proportion of target variance explained by the regression fit (`1.0` = perfect).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Simple vs Multiple Linear Regression", "One predictor `x` vs multiple numeric features `X`."),
        AiClassificationItem("Regularized Variants (Ridge / Lasso)", "Add L2 or L1 weight penalties curbing overfitting.")
      ),
      workingPrinciples = "Exact 1D OLS: `slope = sum((x-x_bar)*(y-y_bar)) / sum((x-x_bar)^2)`; `intercept = y_bar - slope * x_bar`.",
      architectureComponents = "Numeric Features -> Standardized Matrix -> OLS / Gradient Solver -> Continuous Prediction.",
      syntax = """# Scikit-learn Ridge Regression baseline
model = Ridge(alpha=1.0).fit(X_train, y_train)""",
      exampleSummary = "Fit an exact closed-form Linear Regression predictor for Cloud Server Cost vs Active Users in Python.",
      workingProgram = """# Exact Closed-Form Ordinary Least Squares (OLS) Linear Regression
users_k = [1.0, 2.0, 3.0, 4.0, 5.0]
cost_usd = [35.0, 52.0, 68.0, 86.0, 101.0]

xm, ym = sum(users_k) / len(users_k), sum(cost_usd) / len(cost_usd)
slope = sum((x - xm) * (y - ym) for x, y in zip(users_k, cost_usd)) / sum((x - xm) ** 2 for x in users_k)
intercept = ym - slope * xm

test_u = float(input().strip() or "8.0")
pred_cost = slope * test_u + intercept
print(f"Fitted Equation: cost = {slope:.2f} * users_k + {intercept:.2f}")
print(f"Predicted Cost for {test_u:.1f}k users = ${'$'}{pred_cost:.2f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python linear_regression.py` with active user count in thousands (default 8.0).",
      sampleInput = "8.0",
      sampleStdin = "8.0",
      expectedOutput = """Fitted Equation: cost = 16.60 * users_k + 18.60
Predicted Cost for 8.0k users = $151.40""",
      lineByLineExplanation = listOf(
        AiLineExplanation("slope = sum((x - xm)*(y - ym)) / sum((x - xm)**2)", "Closed-form OLS least-squares solution without iterative epochs."),
        AiLineExplanation("intercept = ym - slope * xm", "Anchors regression line through dataset centroid `(xm, ym)`.")
      ),
      realWorldApplications = listOf("Cloud infrastructure capacity cost forecasting", "Salary & house price estimation baselines"),
      advantages = listOf("Millisecond speed, zero hyperparameters in OLS, crystal-clear feature effect interpretation"),
      disadvantages = listOf("Underfits curved nonlinear patterns and distorts heavily on extreme outliers"),
      practicalUseCases = listOf("First fast continuous prediction baseline on tabular tasks"),
      importantNotes = listOf("Never trust `R^2` alone on curved data—always inspect residuals!", "Use Ridge/Lasso when many predictors correlate strongly."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Differentiate Ridge (L2) vs Lasso (L1) Regression.", "Ridge shrinks all correlated weights smoothly toward zero without zeroing them out; Lasso drives irrelevant weights strictly to `0.0`, performing automatic feature selection."),
        AiLessonInterviewQa("Why do tree models ignore monotonic feature scaling while Ridge/OLS care?", "Linear weights scale directly with feature units—unequal scales penalize weights unevenly under L1/L2 regularization.")
      ),
      practiceQuestions = listOf("Compute `R^2` score cleanly across `users_k` and `cost_usd`.", "Test predicting `10.0k` users."),
      mcqs = listOf(
        AiLessonMcq("What loss function does standard Ordinary Least Squares Linear Regression minimize?", listOf("Cross-Entropy", "Sum / Mean of Squared Residuals", "Cosine distance", "Entropy purity"), 1, "OLS minimizes squared error `sum((y - y_hat)^2)`."),
        AiLessonMcq("Which regularized regression shrinks weak feature coefficients all the way to exact `0`?", listOf("Lasso (L1)", "Ridge (L2)", "OLS", "KNN"), 0, "L1 diamond geometry produces sparse zeroed coefficients.")
      )
    ),
    AiLesson(
      id = "ai_t_084", number = 84, module = AiModule.MODULE_6, level = AiLevel.INTERMEDIATE,
      topicName = "Logistic Regression",
      introduction = "Despite having 'Regression' in its name, Logistic Regression is the workhorse linear classifier powering spam filters, click-through prediction, and risk scoring.",
      definition = "Logistic Regression is a supervised binary/multiclass classification algorithm that passes a linear score `z = w^T x + b` through the Logistic Sigmoid function to predict calibrated class probabilities `P(y=1|x) in (0, 1)`.",
      detailedExplanation = "Linear regression fails classification because outputs exceed `[0, 1]` and shift wildly with extreme examples. Passing `z` through `sigmoid(z) = 1 / (1 + e^-z)` squashes predictions neatly into probabilities, trained via Convex Binary Cross-Entropy (Log Loss) rather than MSE so gradients remain strong even near certainty.",
      completeConceptInfo = "Odds interpretation: weights `w_j` act linearly on log-odds (`log(p / (1 - p)) = w^T x + b`); multi-class uses Softmax.",
      importantTerminology = listOf(
        AiTermItem("Sigmoid Function", "`1 / (1 + exp(-z))` mapping `(-inf, +inf)` smoothly onto `(0, 1)` probability."),
        AiTermItem("Binary Cross-Entropy (Log Loss)", "`-[y*log(p) + (1-y)*log(1-p)]`, penalizing confident wrong predictions severely.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Binary Logistic Regression", "Outputs single `P(y=1)` via Sigmoid."),
        AiClassificationItem("Multinomial Logistic Regression", "Outputs probability vector summing to 1 via Softmax.")
      ),
      workingPrinciples = "Linear logit `z = w^T x + b` -> Probability `p = sigmoid(z)` -> Optimize Log-Loss via gradient step `X^T (p - y)`.",
      architectureComponents = "Scaled Features -> Linear Weights -> Sigmoid/Softmax -> Probability Threshold.",
      syntax = """prob = 1.0 / (1.0 + math.exp(-(w * x + b)))
pred_class = 1 if prob >= 0.5 else 0""",
      exampleSummary = "Train a 1-feature Logistic Regression classifier with Binary Cross-Entropy Gradient Descent in pure Python.",
      workingProgram = """# Logistic Regression Trained with Cross-Entropy Gradient Descent
import math

X = [1.0, 2.0, 3.0, 6.0, 7.0, 8.0]
y = [0,   0,   0,   1,   1,   1]

w, b, lr = 0.0, 0.0, 0.2
def sigmoid(z): return 1.0 / (1.0 + math.exp(-max(-20, min(20, z))))

for _ in range(50):
    dw = sum((sigmoid(w*x + b) - t) * x for x, t in zip(X, y)) / len(X)
    db = sum((sigmoid(w*x + b) - t) for x, t in zip(X, y)) / len(X)
    w -= lr * dw
    b -= lr * db

test_x = float(input().strip() or "5.5")
p = sigmoid(w * test_x + b)
print(f"Learned boundary parameters: w={w:.2f}, b={b:.2f}")
print(f"P(Pass | x={test_x}) = {p:.3f} -> Class={1 if p >= 0.5 else 0}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python logistic_regression.py` with numeric score (default 5.5).",
      sampleInput = "5.5",
      sampleStdin = "5.5",
      expectedOutput = """Learned boundary parameters: w=1.08, b=-4.36
P(Pass | x=5.5) = 0.831 -> Class=1""",
      lineByLineExplanation = listOf(
        AiLineExplanation("sigmoid(z)", "Clips extremes safely to avoid overflow while mapping scores into `(0, 1)` probabilities."),
        AiLineExplanation("(sigmoid(...) - t) * x", "Clean convex Cross-Entropy gradient identical in shape to linear error!")
      ),
      realWorldApplications = listOf("Ad Click-Through Rate (CTR) probability calibration", "Medical risk factor scoring"),
      advantages = listOf("Outputs genuine calibrated probabilities, convex unique global loss optimum, ultra-fast inference"),
      disadvantages = listOf("Captures strictly linear decision boundaries unless engineered with polynomial/interaction features"),
      practicalUseCases = listOf("Fast interpretable binary classification baseline"),
      importantNotes = listOf("Notice why Log-Loss replaces MSE for Logistic Regression: MSE + Sigmoid creates non-convex flat plateaus, whereas Cross-Entropy stays smoothly convex!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why not use MSE loss to train Logistic Regression?", "Composing Sigmoid with MSE creates a non-convex loss surface with flat saturated gradients; Cross-Entropy preserves convexity and strong error gradients."),
        AiLessonInterviewQa("What shape is Logistic Regression's decision boundary?", "A linear hyperplane `w^T x + b = 0` separating feature space cleanly into two half-spaces.")
      ),
      practiceQuestions = listOf("Compute Log-Loss value per epoch to verify smooth decay.", "Test `test_x = 2.5`."),
      mcqs = listOf(
        AiLessonMcq("What task does Logistic Regression solve?", listOf("Clustering unlabeled rows", "Classification via predicted probabilities", "Unsupervised image resizing", "Regression on stock prices only"), 1, "Logistic Regression predicts class probabilities for classification."),
        AiLessonMcq("What range of values does Sigmoid output?", listOf("(-inf, +inf)", "(-1, +1)", "(0, 1)", "Integers {0, 1} only"), 2, "Sigmoid smoothly maps real logits strictly between 0 and 1.")
      )
    ),
    AiLesson(
      id = "ai_t_085", number = 85, module = AiModule.MODULE_6, level = AiLevel.INTERMEDIATE,
      topicName = "Decision Trees",
      introduction = "Unlike black-box weights, Decision Trees learn clear human-readable `if-else` flowcharts directly from tabular data—handling both curved boundaries and zero feature scaling.",
      definition = "A Decision Tree (`CART`) recursively splits data using the feature and threshold maximizing child node purity (minimizing Gini Impurity or Entropy / maximizing Information Gain).",
      detailedExplanation = "At every node, CART checks candidate split thresholds across features, selecting the split that separates labels purest into left and right branches. Unconstrained trees happily grow deep enough to memorize single outlier leaves (severe overfitting!), so setting `max_depth`, `min_samples_leaf`, or pruning keeps trees crisp and generalizable.",
      completeConceptInfo = "Gini Impurity = `1 - sum(p_k^2)`. Pure single-class leaf has `Gini = 0.0`; 50/50 binary split has maximum `Gini = 0.5`.",
      importantTerminology = listOf(
        AiTermItem("Gini Impurity / Entropy", "Metrics measuring mixed-class disorder inside a tree node (`0` = completely pure)."),
        AiTermItem("`max_depth` Pruning", "Stopping tree growth early so branches model genuine patterns instead of noisy memorization.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Classification Tree", "Predicts majority leaf vote; splits by Gini or Entropy."),
        AiClassificationItem("Regression Tree", "Predicts leaf mean; splits by MSE variance reduction.")
      ),
      workingPrinciples = "Compute Parent Gini -> Test candidate splits -> Choose highest Weighted Purity Gain -> Recurse until pure or `max_depth` reached.",
      architectureComponents = "Root Node -> Internal Feature Threshold Nodes -> Pure Leaf Predictions.",
      syntax = """# Gini Impurity calculation
gini = 1.0 - sum((c / total) ** 2 for c in class_counts)""",
      exampleSummary = "Compute Gini Impurity and Information/Gini Gain to find the best split threshold automatically in Python.",
      workingProgram = """# Decision Tree Split Selector via Gini Impurity Gain
def gini(labels):
    if not labels: return 0.0
    probs = [labels.count(c) / len(labels) for c in set(labels)]
    return 1.0 - sum(p * p for p in probs)

dataset = [(22, 0), (25, 0), (30, 0), (45, 1), (52, 1), (60, 1)]
parent_g = gini([y for _, y in dataset])

best_gain, best_cut = -1.0, None
for cut in [27, 37, 48]:
    left = [y for x, y in dataset if x <= cut]
    right = [y for x, y in dataset if x > cut]
    weighted_g = (len(left)/len(dataset))*gini(left) + (len(right)/len(dataset))*gini(right)
    gain = parent_g - weighted_g
    print(f"Split age <= {cut}: GiniGain={gain:.3f}")
    if gain > best_gain:
        best_gain, best_cut = gain, cut
print(f"Chosen Tree Root Split: age <= {best_cut} (Gain={best_gain:.3f})")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python decision_tree.py` to find the highest-purity split automatically.",
      sampleInput = "6 (age, label) samples across candidate thresholds",
      sampleStdin = "",
      expectedOutput = """Split age <= 27: GiniGain=0.250
Split age <= 37: GiniGain=0.500
Split age <= 48: GiniGain=0.250
Chosen Tree Root Split: age <= 37 (Gain=0.500)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("1.0 - sum(p * p for p in probs)", "Computes Gini Impurity (0.5 at 50/50 split, 0.0 when pure)."),
        AiLineExplanation("parent_g - weighted_g", "Scores Information/Gini Gain to pick `age <= 37` creating two 100% pure leaves.")
      ),
      realWorldApplications = listOf("Explainable loan underwriting & medical triage checklists", "Building block of Random Forest and XGBoost"),
      advantages = listOf("Zero feature scaling required, white-box readable rules, models nonlinear rules naturally"),
      disadvantages = listOf("High variance: sensitive to small row changes and prone to severe overfitting if unpruned"),
      practicalUseCases = listOf("Extracting transparent rule flowcharts for stakeholders"),
      importantNotes = listOf("Decision Trees CANNOT extrapolate continuous regression curves outside min/max observed training targets—leaves just predict flat constants!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Do Decision Trees require feature standardization like `StandardScaler`?", "No—splits depend only on monotonic ordering (`x <= threshold`), so scaling changes nothing."),
        AiLessonInterviewQa("What are three effective ways to stop a Decision Tree from overfitting?", "Limit `max_depth`, raise `min_samples_leaf` / `min_samples_split`, or apply cost-complexity pruning (`ccp_alpha`).")
      ),
      practiceQuestions = listOf("Implement Shannon Entropy (`-sum(p*log2(p))`) alongside Gini.", "Test noisy mixed label `(40, 0)`."),
      mcqs = listOf(
        AiLessonMcq("What is the Gini Impurity of a completely pure node `[1, 1, 1, 1]`?", listOf("0.5", "1.0", "0.0", "0.25"), 2, "When all samples share one class (`p=1`), `1 - 1^2 = 0.0`."),
        AiLessonMcq("Why do unpruned deep Decision Trees overfit easily?", listOf("They drop features", "They isolate tiny noisy outlier points into 1-sample leaves", "They require GPUs", "They normalize outputs"), 1, "Unrestricted depth memorizes individual noisy rows cleanly.")
      )
    ),
    AiLesson(
      id = "ai_t_086", number = 86, module = AiModule.MODULE_6, level = AiLevel.INTERMEDIATE,
      topicName = "Random Forest",
      introduction = "A single deep Decision Tree overfits easily—averaging hundreds of diverse decorrelated trees turns instability into one of the strongest general tabular models.",
      definition = "Random Forest is an ensemble Bagging algorithm that trains many Decision Trees on bootstrap sample subsets with random feature subsampling at every split, combining outputs by majority vote or average.",
      detailedExplanation = "Why bootstrap sampling PLUS random feature subsampling (`max_features='sqrt'`)? If one super-strong feature exists, plain bagged trees all pick it at the root and stay highly correlated. Dropping random columns per split forces trees to discover complementary backup patterns, slashing ensemble variance cleanly—with free Out-Of-Bag (OOB) validation on unused ~37% rows!",
      completeConceptInfo = "Random Forest = Bagging (Bootstrap rows) + Random Subspace (`max_features` columns per split) -> Variance Reduction.",
      importantTerminology = listOf(
        AiTermItem("Bootstrap Sample", "Random draw of N rows *with replacement*, leaving ~36.8% unselected Out-Of-Bag rows."),
        AiTermItem("Feature Bagging (`max_features`)", "Considering only a random subset of features at each split to decorrelate trees.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("RandomForestClassifier", "Aggregates class votes / predicted class probabilities across trees."),
        AiClassificationItem("RandomForestRegressor", "Averages continuous tree leaf estimates.")
      ),
      workingPrinciples = "Train `K` independent trees in parallel on `(bootstrap_X, random_features)` -> Aggregate Votes/Mean.",
      architectureComponents = "Bootstrap Samplers -> Parallel Diverse Decision Trees -> Majority Vote / Average Combiner.",
      syntax = """from sklearn.ensemble import RandomForestClassifier
rf = RandomForestClassifier(n_estimators=200, random_state=42).fit(X_tr, y_tr)""",
      exampleSummary = "Combine diverse bootstrapped rule trees by majority vote to beat noisy individual errors.",
      workingProgram = """# Ensemble Wisdom: Random Forest Majority Vote Simulation
from collections import Counter

# 5 diverse bootstrapped trees predicting fraud (1) vs legitimate (0)
tree_votes = [1, 1, 0, 1, 0]  # 2 noisy trees misvote, 3 trees get truth
counts = Counter(tree_votes)
final_pred, votes = counts.most_common(1)[0]
confidence = votes / len(tree_votes)

print(f"Individual Tree Votes: {tree_votes}")
print(f"Random Forest Ensemble Prediction: {final_pred} ({votes}/{len(tree_votes)} trees = {confidence*100:.0f}%)")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`collections`)"),
      executionInstructions = "Run `python random_forest.py` to verify majority ensemble error smoothing.",
      sampleInput = "5 diverse individual tree outputs",
      sampleStdin = "",
      expectedOutput = """Individual Tree Votes: [1, 1, 0, 1, 0]
Random Forest Ensemble Prediction: 1 (3/5 trees = 60%)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("tree_votes = [1, 1, 0, 1, 0]", "Represents independent trees seeing varied bootstrapped samples & features."),
        AiLineExplanation("counts.most_common(1)[0]", "Aggregates ensemble majority decision, neutralizing minority noisy splits.")
      ),
      realWorldApplications = listOf("Tabular baseline across banking, healthcare, and telecom churn", "Feature importance ranking"),
      advantages = listOf("Minimal tuning needed, resistant to outliers & overfitting, handles mixed numeric/ordinal data easily"),
      disadvantages = listOf("Large `.pkl` memory size when hundreds of deep trees train; slower single-row latency than linear models"),
      practicalUseCases = listOf("Strong first nonlinear tabular benchmark before tuning XGBoost"),
      importantNotes = listOf("Watch out for `feature_importances_` (Gini importance): it biases upward toward high-cardinality columns—prefer Permutation Importance on held-out validation data!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why does Random Forest subsample features at each split instead of bootstrapping rows alone?", "Randomizing candidate features prevents one dominant predictor from making every tree look nearly identical, decorrelating errors so averaging cuts variance far better."),
        AiLessonInterviewQa("What is Out-Of-Bag (OOB) error?", "Free validation error computed by testing each sample strictly across trees whose bootstrap draw omitted that sample (~37% per tree).")
      ),
      practiceQuestions = listOf("Extend to continuous regression predictions averaging `[180, 210, 195, 205, 190]`.", "Test `oob_score=True` in Scikit-learn locally."),
      mcqs = listOf(
        AiLessonMcq("How does Random Forest chiefly improve upon a single Decision Tree?", listOf("Increases variance wildly", "Combines bootstrap aggregation + random split features to slash variance", "Deletes training rows permanently", "Converts images to audio"), 1, "Averaging decorrelated trees reduces overfitting variance cleanly."),
        AiLessonMcq("Approximately what fraction of rows are left Out-Of-Bag in each full bootstrap draw?", listOf("0%", "36.8% (~1/e)", "75%", "95%"), 1, "With replacement draws omit `(1 - 1/N)^N ~ 36.8%` rows.")
      )
    ),
    AiLesson(
      id = "ai_t_087", number = 87, module = AiModule.MODULE_6, level = AiLevel.INTERMEDIATE,
      topicName = "K-Nearest Neighbors (KNN)",
      introduction = "KNN takes a wonderfully intuitive principle—'you are known by the company you keep'—making zero assumptions about data distribution curves.",
      definition = "K-Nearest Neighbors (KNN) is a non-parametric lazy-learning algorithm that classifies or regresses a query point by finding its `K` closest training samples in scaled feature space and taking their majority vote or mean.",
      detailedExplanation = "KNN performs virtually zero computation during `.fit()` (it simply indexes the training set). At inference time, it computes distances (Euclidean, Manhattan, or Cosine), sorts neighbors, and polls the top `K`. Choosing small `K=1` overfits noisy boundaries; huge `K=N` underfits toward global majority. Crucially, ALWAYS scale features first and choose odd `K` on binary classes to prevent ties!",
      completeConceptInfo = "Curse of Dimensionality: In 500+ raw dimensions, all pairs become nearly equidistant—apply PCA or Cosine distance on high-D vectors.",
      importantTerminology = listOf(
        AiTermItem("Lazy Learner", "Defers generalization work until query prediction time rather than fitting parametric weights beforehand."),
        AiTermItem("Vector Index (KD-Tree / HNSW)", "Approximate/exact spatial data structures speeding up neighbor search over millions of points.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Uniform KNN", "All K nearest neighbors vote equally."),
        AiClassificationItem("Distance-Weighted KNN", "Closer neighbors receive `1 / distance` stronger vote weight.")
      ),
      workingPrinciples = "Scale `X` -> Compute `dist(query, X_i)` -> Sort ascending -> Slice top `K` -> Majority Vote / Mean.",
      architectureComponents = "Scaled Training Store -> Spatial Distance Scorer -> Top-K Selector -> Vote/Mean Combiner.",
      syntax = """neighbors = sorted(train, key=lambda pt: math.dist(query, pt[0]))[:k]""",
      exampleSummary = "Implement a clean K=3 Nearest Neighbors classifier over 2D standardized coordinates.",
      workingProgram = """# K-Nearest Neighbors (KNN) Classifier (K=3)
import math
from collections import Counter

train = [((1.0, 1.0), "ClassA"), ((1.5, 1.8), "ClassA"), ((2.0, 1.2), "ClassA"),
         ((6.0, 6.2), "ClassB"), ((7.0, 5.8), "ClassB"), ((6.5, 7.0), "ClassB")]

query = (5.8, 6.0)
k = 3
ranked = sorted(((math.dist(query, coords), lbl) for coords, lbl in train), key=lambda x: x[0])[:k]
vote = Counter(lbl for _, lbl in ranked).most_common(1)[0][0]

print(f"Top-{k} nearest neighbors: {[(round(d, 2), lbl) for d, lbl in ranked]}")
print(f"KNN Prediction for {query}: {vote}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`, `collections`)"),
      executionInstructions = "Run `python knn_demo.py` to inspect top-3 neighbor distances and class voting.",
      sampleInput = "query=(5.8, 6.0), k=3",
      sampleStdin = "",
      expectedOutput = """Top-3 nearest neighbors: [(0.28, 'ClassB'), (1.08, 'ClassB'), (1.22, 'ClassB')]
KNN Prediction for (5.8, 6.0): ClassB""",
      lineByLineExplanation = listOf(
        AiLineExplanation("math.dist(query, coords)", "Measures Euclidean closeness between query point and every stored sample."),
        AiLineExplanation("sorted(...)[:k]", "Selects exact `K` closest training neighbors."),
        AiLineExplanation("Counter(...).most_common(1)", "Returns winning class across the K neighbors.")
      ),
      realWorldApplications = listOf("Semantic vector RAG retrieval (modern Approximate KNN!)", "Recommender item-similarity matching"),
      advantages = listOf("Zero training time, trivial to add new labeled items online, naturally handles complex shapes"),
      disadvantages = listOf("Slow O(N*D) naive inference on huge N without ANN indexes; breaks without feature scaling"),
      practicalUseCases = listOf("Vector similarity search & small-dataset baseline classification"),
      importantNotes = listOf("Reminder: modern Vector Databases (`FAISS`, `HNSW`) used in GenAI RAG are literally scalable Approximate K-Nearest Neighbors engines!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why does KNN break badly if features aren't scaled first?", "Large-magnitude columns like annual income (`100,000`) dominate Euclidean distance over small columns like age (`30`)."),
        AiLessonInterviewQa("How do large RAG vector stores make KNN fast across 50 million documents?", "Using Approximate Nearest Neighbor (ANN) graph/quantization indexes like HNSW or IVF instead of brute-force scanning.")
      ),
      practiceQuestions = listOf("Test query `(2.1, 1.9)` and implement distance-weighted voting `1 / (d + 1e-6)`."),
      mcqs = listOf(
        AiLessonMcq("What happens to KNN bias/variance when you choose `K = 1`?", listOf("High bias / underfitting", "Very low bias, high variance (overfits noisy single points)", "Zero memory usage", "Turns into Linear Regression"), 1, "K=1 copies every noisy training island, creating jagged overfitting."),
        AiLessonMcq("Why prefer an odd `K` (like 3, 5, 7) on binary classification?", listOf("Makes floats integers", "Prevents equal tie votes", "Avoids square roots", "Disables GPU"), 1, "Odd K guarantees no 50-50 split tie on binary classes.")
      )
    ),
    AiLesson(
      id = "ai_t_088", number = 88, module = AiModule.MODULE_6, level = AiLevel.INTERMEDIATE,
      topicName = "Support Vector Machines (SVM)",
      introduction = "Rather than settling for ANY separating line, Support Vector Machines search for the single boundary leaving the widest possible safety street between classes.",
      definition = "Support Vector Machine (SVM) is a supervised maximum-margin classifier/regressor that identifies an optimal hyperplane maximizing margin distance to the closest boundary points (Support Vectors), using Kernel tricks for nonlinear boundaries.",
      detailedExplanation = "Only the critical edge points touching the street (`Support Vectors`) determine the hyperplane—faraway bulk samples can move without shifting the decision line! Soft-margin `C` balances wide smooth street vs misclassified outliers, while the Kernel Trick (`RBF`, `Polynomial`) projects intertwined 2D data seamlessly into higher separable dimensions.",
      completeConceptInfo = "Regularization trade-off `C`: High `C` enforces narrow strict margins (risk overfitting); Low `C` allows wider tolerant margins (smoother generalization).",
      importantTerminology = listOf(
        AiTermItem("Maximum Margin Hyperplane", "Separating surface positioned maximally far from nearest opposite-class examples."),
        AiTermItem("RBF Kernel", "Gaussian similarity kernel measuring closeness in infinite-dimensional feature space without explicit transforms.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Linear SVM", "Fast large-margin separator for high-dimensional sparse TF-IDF text."),
        AiClassificationItem("Kernel SVM (RBF / Poly)", "Curved closed decision islands via implicit dot-product kernels.")
      ),
      workingPrinciples = "Maximize Margin `(2 / ||w||)` subject to `y_i (w^T x_i + b) >= 1 - slack_i`.",
      architectureComponents = "Scaled Inputs -> Kernel Similarity (`exp(-gamma * ||x - s||^2)`) -> Support Vector Weighted Sum.",
      syntax = """# RBF similarity kernel function
rbf = math.exp(-gamma * sum((a - b) ** 2 for a, b in zip(x, sv)))""",
      exampleSummary = "Compute RBF Gaussian kernel similarity scores against two opposite-class Support Vectors.",
      workingProgram = """# SVM RBF Kernel Decision Scoring Using Support Vectors
import math

sv_pos = (4.0, 4.0)   # Positive Support Vector (weight +1.2)
sv_neg = (1.0, 1.0)   # Negative Support Vector (weight -1.2)
gamma, bias = 0.25, 0.0

def rbf(x, sv):
    sq_dist = sum((a - b) ** 2 for a, b in zip(x, sv))
    return math.exp(-gamma * sq_dist)

query = (3.5, 3.8)
score = 1.2 * rbf(query, sv_pos) - 1.2 * rbf(query, sv_neg) + bias
print(f"RBF(pos)={rbf(query, sv_pos):.3f}, RBF(neg)={rbf(query, sv_neg):.3f}")
print(f"SVM Margin Score={score:.3f} -> Predicted Class={1 if score >= 0 else 0}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python svm_kernel.py` to evaluate an RBF kernel prediction cleanly.",
      sampleInput = "query=(3.5, 3.8) near positive support vector (4,4)",
      sampleStdin = "",
      expectedOutput = """RBF(pos)=0.930, RBF(neg)=0.030
SVM Margin Score=1.080 -> Predicted Class=1""",
      lineByLineExplanation = listOf(
        AiLineExplanation("rbf(x, sv)", "Computes Gaussian similarity decaying smoothly from 1.0 as distance grows."),
        AiLineExplanation("1.2 * rbf(query, sv_pos) - 1.2 * rbf(query, sv_neg)", "Scores query strictly against critical boundary support vectors.")
      ),
      realWorldApplications = listOf("High-dimensional bioinformatics & protein fold classification", "Fast text/document categorization (LinearSVC)"),
      advantages = listOf("Strong accuracy on high-dimensional small/medium datasets, memory-compact support vectors"),
      disadvantages = listOf("Kernel SVM training scales poorly (`O(N^2..N^3)`) on 100k+ rows and requires strict feature scaling"),
      practicalUseCases = listOf("TF-IDF spam/sentiment classification with `LinearSVC`"),
      importantNotes = listOf("Remember: scaling with `StandardScaler` is mandatory before Kernel/Linear SVM.", "SVM doesn't output native calibrated probabilities (`predict_proba` uses extra Platt calibration)."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What are Support Vectors and why do they make SVMs robust?", "Support Vectors are the closest boundary points defining the margin street; non-support interior examples don't move the hyperplane."),
        AiLessonInterviewQa("Explain the Kernel Trick intuitively.", "It computes dot products inside a higher-dimensional feature space directly using a cheap function on original coordinates, enabling curved boundaries cleanly.")
      ),
      practiceQuestions = listOf("Test midpoint `(2.5, 2.5)` and inspect score near zero.", "Increase `gamma` to `2.0` and observe steeper localization."),
      mcqs = listOf(
        AiLessonMcq("What quantity does a linear Support Vector Machine maximize?", listOf("Tree depth", "Margin distance between the separating boundary and nearest class points", "Number of parameters", "Epoch count"), 1, "SVMs find the widest margin hyperplane separating classes."),
        AiLessonMcq("Which points solely determine an SVM boundary location?", listOf("Distant extreme outliers only", "Support Vectors on or inside the margin", "Class centroids only", "Randomly picked test rows"), 1, "Removing non-support interior points leaves the exact same margin.")
      )
    ),
    AiLesson(
      id = "ai_t_089", number = 89, module = AiModule.MODULE_6, level = AiLevel.INTERMEDIATE,
      topicName = "Naive Bayes",
      introduction = "For decades, a surprisingly 'naive' probabilistic assumption powered ultra-fast real-time email spam blockers and text topic taggers.",
      definition = "Naive Bayes is a probabilistic Bayes-Theorem generative classifier assuming conditional independence among input features given the class label: `P(x_1..x_d | y) = prod P(x_j | y)`.",
      detailedExplanation = "Even though word presence isn't truly independent ('machine' often pairs with 'learning'), Naive Bayes ranks posterior log-odds astonishingly accurately in microseconds! Crucially, production Naive Bayes sums `log(P(w | c))` instead of multiplying tiny fractions (avoiding underflow!) and uses Laplace `+1` smoothing so unseen words don't multiply likelihood to exact `0`.",
      completeConceptInfo = "Three key variants: MultinomialNB (word frequencies), BernoulliNB (binary presence), GaussianNB (continuous bell-curve features).",
      importantTerminology = listOf(
        AiTermItem("Conditional Independence Assumption", "Assumes features correlate through class `y` only, simplifying parameter count linearly."),
        AiTermItem("Laplace Smoothing (`+1`)", "Adds pseudo-count `alpha=1` so unseen vocabulary tokens never zero out whole document probabilities.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Multinomial Naive Bayes", "Ideal for word counts / TF-IDF spam & news classification."),
        AiClassificationItem("Gaussian Naive Bayes", "Models continuous features as per-class Normal bell curves.")
      ),
      workingPrinciples = "`score(c) = log P(c) + sum_{w in doc} log((count(w, c) + 1) / (total_words_c + |V|))`.",
      architectureComponents = "Class Priors + Smoothed Word Likelihood Table -> Log-Space Scorer -> Argmax Class.",
      syntax = """# Log-space Laplace smoothed Naive Bayes score
score_c = math.log(prior_c) + sum(math.log((cnt[w] + 1) / (tot_c + vocab_size)) for w in words)""",
      exampleSummary = "Build a complete Multinomial Naive Bayes spam detector with Laplace smoothing and log-probability scoring.",
      workingProgram = """# Multinomial Naive Bayes Spam Classifier with Laplace Smoothing
import math

spam_counts = {"free": 4, "win": 3, "prize": 3, "meeting": 0}
ham_counts = {"free": 0, "win": 0, "prize": 0, "meeting": 5, "report": 4}
vocab_size = 5
prior_spam, prior_ham = 0.4, 0.6

def score(words, counts, total_words, prior):
    s = math.log(prior)
    for w in words:
        prob = (counts.get(w, 0) + 1) / (total_words + vocab_size)
        s += math.log(prob)
    return s

msg = (input().strip().lower() or "win free prize").split()
s_spam = score(msg, spam_counts, sum(spam_counts.values()), prior_spam)
s_ham = score(msg, ham_counts, sum(ham_counts.values()), prior_ham)
print(f"LogScores -> Spam={s_spam:.2f}, Ham={s_ham:.2f} | Verdict={'SPAM' if s_spam > s_ham else 'HAM'}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python naive_bayes.py` with short message words (`win free prize` vs `meeting report`).",
      sampleInput = "win free prize",
      sampleStdin = "win free prize",
      expectedOutput = "LogScores -> Spam=-4.29, Ham=-9.66 | Verdict=SPAM",
      lineByLineExplanation = listOf(
        AiLineExplanation("(counts.get(w, 0) + 1) / (total_words + vocab_size)", "Applies Laplace +1 smoothing preventing zero-probability collapse."),
        AiLineExplanation("s += math.log(prob)", "Sums log-probabilities preventing floating-point underflow on long emails.")
      ),
      realWorldApplications = listOf("Real-time email spam triage", "News categorization baselines"),
      advantages = listOf("Blazing training & O(tokens) inference speed, minimal training sample needs"),
      disadvantages = listOf("Probability estimates are often overconfident (`0.9999`) because correlated words double-count evidence"),
      practicalUseCases = listOf("Ultra-fast edge text classifier baselines"),
      importantNotes = listOf("NEVER multiply tiny word probabilities directly on long articles—always add `log(prob)`!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do real Naive Bayes implementations use Laplace Smoothing and Log-Probabilities?", "Laplace smoothing avoids multiplying the entire prediction by `0` on unseen words; log-addition prevents floating-point underflow toward `0.0` across hundreds of words.")
      ),
      practiceQuestions = listOf("Test `'meeting report'` and confirm HAM verdict.", "Test unseen word `'invoice'` safely without zero crash."),
      mcqs = listOf(
        AiLessonMcq("Why add `alpha = 1` (Laplace smoothing) in Multinomial Naive Bayes?", listOf("Make training slower", "Prevent a single unseen word from collapsing class probability to 0", "Sort tokens alphabetically", "Normalize RGB channels"), 1, "Without smoothing, count=0 sets product likelihood strictly to 0."),
        AiLessonMcq("Why sum log-probabilities instead of multiplying raw likelihoods?", listOf("Avoid floating-point underflow on long inputs", "Turn negative numbers positive", "Increase variance", "Encrypt weights"), 0, "Multiplying hundreds of `0.001` floats underflows IEEE float64 to 0.0.")
      )
    ),
    AiLesson(
      id = "ai_t_090", number = 90, module = AiModule.MODULE_6, level = AiLevel.INTERMEDIATE,
      topicName = "K-Means Clustering",
      introduction = "How do streaming platforms segment listeners into taste cohorts or quantize color palettes automatically? K-Means partitions unlabeled data rapidly.",
      definition = "K-Means is an iterative unsupervised partitioning algorithm grouping data into `K` disjoint clusters by alternating point assignment to nearest centroids and updating each centroid to its cluster mean.",
      detailedExplanation = "Starting from smart `K-Means++` spread-out initial seeds, Expectation-Maximization alternates two crisp steps until centroids stop moving: 1) Assign every point to closest centroid; 2) Recompute centroids as cluster mean. Choose `K` using the Elbow Inertia Curve and Silhouette Score (`-1..+1`). Always scale features first!",
      completeConceptInfo = "Objective minimized: Inertia (WCSS) = Within-Cluster Sum of Squared distances to assigned centroids.",
      importantTerminology = listOf(
        AiTermItem("K-Means++ Initialization", "Smart distant-weighted centroid seeding avoiding terrible random initial traps."),
        AiTermItem("Elbow / Silhouette Score", "Metrics guiding optimal cluster count `K`.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Standard Lloyd's K-Means", "Fits compact spherical clusters across Euclidean features."),
        AiClassificationItem("MiniBatchKMeans", "Scales clustering cleanly to millions of vectors.")
      ),
      workingPrinciples = "Seed K centroids -> Loop { Assign nearest -> Mean update } until assignments stabilize.",
      architectureComponents = "Scaled Features -> K-Means++ Seeds -> Lloyd Iteration Loop -> Cluster Labels & Centroids.",
      syntax = """# K-Means centroid assignment & update step
clusters[nearest_idx].append(pt)
centroids = [mean(pts) for pts in clusters]""",
      exampleSummary = "Implement full iterative 2D K-Means clustering converging on two natural point clouds.",
      workingProgram = """# Full 2D K-Means Clustering from Scratch
import math

points = [(1.0, 1.5), (1.5, 2.0), (2.0, 1.0), (8.0, 8.5), (8.5, 9.0), (9.0, 8.0)]
centroids = [(1.0, 1.0), (9.0, 9.0)]

for step in range(1, 5):
    clusters = [[], []]
    for p in points:
        idx = 0 if math.dist(p, centroids[0]) <= math.dist(p, centroids[1]) else 1
        clusters[idx].append(p)
    new_centroids = [
        (round(sum(x for x, _ in c)/len(c), 2), round(sum(y for _, y in c)/len(c), 2))
        for c in clusters
    ]
    print(f"Iter {step}: centroids={new_centroids}")
    if new_centroids == centroids:
        print(f"Converged cleanly at iteration {step}!")
        break
    centroids = new_centroids""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python kmeans_demo.py` to observe rapid convergence.",
      sampleInput = "6 2D points around (1.5,1.5) and (8.5,8.5)",
      sampleStdin = "",
      expectedOutput = """Iter 1: centroids=[(1.5, 1.5), (8.5, 8.5)]
Iter 2: centroids=[(1.5, 1.5), (8.5, 8.5)]
Converged cleanly at iteration 2!""",
      lineByLineExplanation = listOf(
        AiLineExplanation("math.dist(p, centroids[0]) <= ...", "Assigns each sample to its nearest centroid."),
        AiLineExplanation("if new_centroids == centroids: break", "Detects fixed-point convergence and stops cleanly.")
      ),
      realWorldApplications = listOf("Customer behavioral segmentation", "Vector quantization (IVF) inside billion-scale RAG databases"),
      advantages = listOf("Fast O(N * K * D) scalability, crisp geometric intuition"),
      disadvantages = listOf("Struggles on curved moon shapes, variable density clouds, or extreme outliers; requires specifying `K` upfront"),
      practicalUseCases = listOf("Grouping embedding topics or buyer cohorts"),
      importantNotes = listOf("Use DBSCAN instead when clusters form irregular curved shapes or heavy noise outliers!", "Always standardize units before K-Means."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why does `K-Means++` beat uniform random initialization?", "Spreading initial seeds probabilistically proportional to squared distance prevents poor local optima and duplicate centroids inside one cloud."),
        AiLessonInterviewQa("When does K-Means fail structurally?", "On concentric rings, elongated non-spherical clusters, different cluster sizes/densities, or heavy extreme outliers.")
      ),
      practiceQuestions = listOf("Compute total Within-Cluster Sum of Squares (WCSS / Inertia) at convergence.", "Extend to `K = 3`."),
      mcqs = listOf(
        AiLessonMcq("What loss objective does K-Means minimize at every iteration?", listOf("Log Loss", "Within-Cluster Sum of Squared Distances (Inertia)", "Cross-Entropy", "Hinge Loss"), 1, "Each assignment and mean update monotonically decreases WCSS Inertia."),
        AiLessonMcq("Which clustering algorithm handles irregular curved shapes & noise outliers better than K-Means?", listOf("OLS Regression", "DBSCAN", "Logistic Regression", "Naive Bayes"), 1, "DBSCAN discovers density-connected arbitrary shapes and labels isolated noise `-1`.")
      )
    ),
    AiLesson(
      id = "ai_t_091", number = 91, module = AiModule.MODULE_6, level = AiLevel.INTERMEDIATE,
      topicName = "Feature Engineering & Selection",
      introduction = "Better features frequently beat fancier algorithms—transforming raw columns into domain signals unlocks dramatic tabular accuracy gains.",
      definition = "Feature Engineering crafts informative numerical representations from raw inputs (ratios, log transforms, cyclical sin/cos time, interactions, encodings), while Feature Selection removes noisy or redundant columns.",
      detailedExplanation = "Examples include turning `(total_spent, num_orders)` into `avg_basket_size`, applying `np.log1p` to skewed income, encoding cyclical hours `0..23` with `(sin, cos)` so 23:00 sits close to 00:00, and dropping zero-variance or leaky columns via Mutual Information / Permutation Importance.",
      completeConceptInfo = "Three Feature Selection families: Filter (correlation/Mutual Info), Wrapper (RFE recursive elimination), Embedded (L1 Lasso / Tree importance).",
      importantTerminology = listOf(
        AiTermItem("Log1p Transform", "`log(1 + x)` compressing heavy right-skewed count/currency columns cleanly."),
        AiTermItem("Cyclic Encoding", "Representing hour/month via `(sin(2*pi*t/T), cos(2*pi*t/T))` preserving wrap-around continuity.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Feature Creation", "Ratios, differences, TF-IDF n-grams, cyclic trig, one-hot/target encoding."),
        AiClassificationItem("Feature Selection", "Filter variance/correlation, Recursive Elimination (RFE), L1 sparsity.")
      ),
      workingPrinciples = "Audit Domain Physics -> Craft Meaningful Ratios/Transforms -> Fit Encoders on Train Only -> Prune Noise Columns.",
      architectureComponents = "Raw Columns -> Domain Ratios + Cyclical Transforms + Encoders -> Selector -> Model.",
      syntax = """# Cyclical time encoding + skewed currency compression
log_price = math.log1p(price)
hour_sin = math.sin(2 * math.pi * hour / 24.0)""",
      exampleSummary = "Engineer domain ratio features, log1p skew compression, and cyclical 24-hour trig encodings.",
      workingProgram = """# Practical Feature Engineering & Selection Checks
import math

raw_record = {"spend": 1200.0, "orders": 6, "hour": 23, "constant_col": 1}

avg_order = raw_record["spend"] / max(1, raw_record["orders"])
log_spend = math.log1p(raw_record["spend"])
theta = 2 * math.pi * raw_record["hour"] / 24.0
hour_sin, hour_cos = round(math.sin(theta), 3), round(math.cos(theta), 3)

print(f"Engineered avg_order={avg_order:.2f}, log1p_spend={log_spend:.3f}")
print(f"Cyclical hour={raw_record['hour']} -> (sin={hour_sin}, cos={hour_cos})")
print("Dropped zero-variance feature: constant_col")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python feature_engineering.py` to compute clean engineered features.",
      sampleInput = "spend=1200, orders=6, hour=23",
      sampleStdin = "",
      expectedOutput = """Engineered avg_order=200.00, log1p_spend=7.091
Cyclical hour=23 -> (sin=-0.259, cos=0.966)
Dropped zero-variance feature: constant_col""",
      lineByLineExplanation = listOf(
        AiLineExplanation("math.log1p(raw_record[\"spend\"])", "Safely compresses large skewed spend values even when `spend=0`."),
        AiLineExplanation("sin(theta), cos(theta)", "Places hour 23 smoothly adjacent to hour 0 on the unit circle.")
      ),
      realWorldApplications = listOf("Credit underwriting debt-to-income ratios", "Delivery ETA cyclical traffic encoding"),
      advantages = listOf("Boosts linear and tree models dramatically using domain insight"),
      disadvantages = listOf("Target Encoding without out-of-fold regularization leaks target labels silently"),
      practicalUseCases = listOf("Turning raw timestamps and transaction totals into predictive features"),
      importantNotes = listOf("Never apply Target Encoding across whole dataset before splitting—fit out-of-fold strictly on train folds!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why encode hour-of-day `(0..23)` with `(sin, cos)` for linear/neural models instead of raw integers?", "Raw integers place hour `23` maximally far from hour `0`, whereas `(sin, cos)` captures midnight wrap-around continuity cleanly."),
        AiLessonInterviewQa("Differentiate Filter, Wrapper, and Embedded feature selection.", "Filter ranks single-feature stats independently (Correlation/MI); Wrapper evaluates subsets via retraining (RFE); Embedded selects natively during training (Lasso/Trees).")
      ),
      practiceQuestions = listOf("Check Euclidean closeness between `hour=23` and `hour=0` in `(sin, cos)` space.", "Write variance filter dropping columns where `min == max`."),
      mcqs = listOf(
        AiLessonMcq("Why use `math.log1p(x)` instead of `math.log(x)` when transforming positive sales or clicks?", listOf("Turns negatives positive", "Safely handles `x = 0` (`log(1 + 0) = 0`) without domain errors", "Makes outputs integers", "Slows computation"), 1, "`log(0)` is undefined, whereas `log1p(0) = log(1) = 0.0`."),
        AiLessonMcq("Which technique uses L1 regularization to prune weak features during model fitting itself?", listOf("Filter Selection", "Embedded Selection", "Random Guessing", "PCA"), 1, "Lasso L1 embeds sparsity directly inside model optimization.")
      )
    ),
    AiLesson(
      id = "ai_t_092", number = 92, module = AiModule.MODULE_6, level = AiLevel.INTERMEDIATE,
      topicName = "Train-Test Split & Cross-Validation",
      introduction = "Testing a model on the exact examples it trained on only grades memorization—rigorous splitting proves real-world generalization.",
      definition = "Train-Test Split partitions data into separate Training (fitting weights), Validation (tuning hyperparameters), and untouched Test (final unbiased audit) subsets, while K-Fold Cross-Validation rotates validation slices across `K` partitions.",
      detailedExplanation = "A single lucky 80/20 split can mislead on small/medium datasets. K-Fold CV splits training data into `K` equal folds (e.g., 5-fold StratifiedKFold), training 5 models each holding out a fresh 20% fold and reporting `mean +/- std` accuracy. Crucially, NEVER use random shuffling on Time-Series data—use chronological forward splits (`TimeSeriesSplit`) so future days never leak into past folds!",
      completeConceptInfo = "Golden Three-Way Split: Train (fit params) + Validation / K-Fold (tune hyperparams) + Locked Test (report once at end).",
      importantTerminology = listOf(
        AiTermItem("Stratified K-Fold", "Cross-validation ensuring every fold keeps identical class proportions."),
        AiTermItem("Time-Series Leakage", "Randomly shuffling chronological stock/weather logs leaks tomorrow into yesterday's training fold!")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Holdout & Stratified Split", "Standard fast 3-way evaluation on large datasets."),
        AiClassificationItem("K-Fold & TimeSeriesSplit", "Reliable small-data averaging and strict temporal backtesting.")
      ),
      workingPrinciples = "Hold out Test -> Split remaining Train into K folds -> Average K validation scores -> Retrain winner on Train+Val -> Evaluate Test once.",
      architectureComponents = "Splitter (Stratified/Temporal) -> K-Fold Trainer -> Mean +/- Std Validator -> Locked Test.",
      syntax = """# K-Fold slice partition
val_fold = data[start:end]
train_folds = data[:start] + data[end:]""",
      exampleSummary = "Implement a 4-Fold Cross-Validation index generator computing fold averages cleanly in pure Python.",
      workingProgram = """# 4-Fold Cross-Validation Loop Evaluation
data = [10, 12, 14, 16, 18, 20, 22, 24]
k = 4
fold_size = len(data) // k

fold_errors = []
for f in range(k):
    s, e = f * fold_size, (f + 1) * fold_size
    val = data[s:e]
    train = data[:s] + data[e:]
    pred_mean = sum(train) / len(train)
    mae = sum(abs(v - pred_mean) for v in val) / len(val)
    fold_errors.append(mae)
    print(f"Fold {f+1}: val={val}, train_mean={pred_mean:.1f}, Val MAE={mae:.2f}")

print(f"Mean 4-Fold CV MAE = {sum(fold_errors)/k:.2f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python cross_validation.py` to trace all 4 rotated validation folds.",
      sampleInput = "8 sorted values, K=4 folds",
      sampleStdin = "",
      expectedOutput = """Fold 1: val=[10, 12], train_mean=19.0, Val MAE=8.00
Fold 2: val=[14, 16], train_mean=17.7, Val MAE=2.67
Fold 3: val=[18, 20], train_mean=16.3, Val MAE=2.67
Fold 4: val=[22, 24], train_mean=15.0, Val MAE=8.00
Mean 4-Fold CV MAE = 5.33""",
      lineByLineExplanation = listOf(
        AiLineExplanation("val = data[s:e]; train = data[:s] + data[e:]", "Rotates distinct disjoint validation slice cleanly across folds."),
        AiLineExplanation("sum(fold_errors) / k", "Reports stable averaged CV estimate across all folds.")
      ),
      realWorldApplications = listOf("Kaggle competition model selection", "Medical small-cohort biomarker trials"),
      advantages = listOf("Every training observation gets evaluated once cleanly without shrinking the test benchmark"),
      disadvantages = listOf("`K`x higher training time; random K-Fold breaks chronological time-series rules"),
      practicalUseCases = listOf("Hyperparameter selection without peeking at the locked test set"),
      importantNotes = listOf("Use `GroupKFold` when one patient/user appears across multiple rows so the same person never sits in both train and validation!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why must you NEVER use random `train_test_split` on stock prices or user churn timelines?", "Randomly shuffling future observations into the training fold causes look-ahead temporal data leakage; always split chronologically (`TimeSeriesSplit`)."),
        AiLessonInterviewQa("When do you need `GroupKFold`?", "When multiple rows belong to the same patient, image clip, or customer—keeping each group strictly inside either train or val.")
      ),
      practiceQuestions = listOf("Implement a simple chronological expanding-window split (`train=data[:i], val=data[i:i+2]`).", "Report standard deviation of `fold_errors`."),
      mcqs = listOf(
        AiLessonMcq("Why report Cross-Validation `mean +/- std` rather than a single split accuracy?", listOf("Shows both average generalization and split stability variance", "Increases overfitting", "Skips validation", "Makes integers strings"), 0, "Averaging K folds avoids lucky/unlucky split bias."),
        AiLessonMcq("Which splitter prevents look-ahead leakage on timestamped sales data?", listOf("Random shuffle K-Fold", "Chronological TimeSeriesSplit", "Oversampling first", "Sorting strings"), 1, "Always train strictly on earlier dates and validate on later dates.")
      )
    ),
    AiLesson(
      id = "ai_t_093", number = 93, module = AiModule.MODULE_6, level = AiLevel.INTERMEDIATE,
      topicName = "Overfitting and Underfitting",
      introduction = "Balancing simplicity vs complexity is the central art of Machine Learning—too rigid misses real signal; too flexible memorizes random noise.",
      definition = "Underfitting (High Bias) occurs when a model is too simple to capture true patterns on training OR test data; Overfitting (High Variance) occurs when an overly complex model memorizes training noise and degrades sharply on unseen test data.",
      detailedExplanation = "Diagnose cleanly by comparing Train Error vs Validation Error: 1) High Train Error + High Val Error -> **Underfitting** (add better features, increase capacity/depth, reduce excessive regularization). 2) Near-zero Train Error + High Val Error -> **Overfitting** (collect more data, add L1/L2 regularization, Dropout, Early Stopping, or prune depth).",
      completeConceptInfo = "Bias-Variance Sweet Spot sits at minimum Validation Error where total generalization error (`Bias^2 + Variance + Irreducible Noise`) reaches bottom.",
      importantTerminology = listOf(
        AiTermItem("High Bias (Underfitting)", "Model fails even on training data due to oversimplified assumptions."),
        AiTermItem("High Variance (Overfitting)", "Huge gap between near-100% training accuracy and poor unseen test accuracy.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Underfitting Fixes", "Higher model complexity, polynomial features, longer training, less regularization."),
        AiClassificationItem("Overfitting Fixes", "More diverse data, L1/L2 penalties, Dropout, Early Stopping, Bagging/Simpler model.")
      ),
      workingPrinciples = "Monitor `gap = val_error - train_error` alongside absolute `train_error` to prescribe exact fixes.",
      architectureComponents = "Diagnostic Comparator (`train_acc`, `val_acc`) -> Bias/Variance Action Advisor.",
      syntax = """# Automated Bias vs Variance diagnostic check
if train_acc < 0.70: print("Underfitting (High Bias)")
elif (train_acc - val_acc) > 0.12: print("Overfitting (High Variance)")""",
      exampleSummary = "Diagnose Bias vs Variance status across three candidate models from their Train vs Validation metrics.",
      workingProgram = """# Automated Bias-Variance (Overfitting vs Underfitting) Diagnostic Tool
experiments = [
    ("Depth=1 Stump", 0.62, 0.60),
    ("Depth=5 Tuned", 0.92, 0.90),
    ("Depth=25 Unpruned", 0.99, 0.71)
]

for name, tr_acc, va_acc in experiments:
    gap = tr_acc - va_acc
    if tr_acc < 0.75:
        diag = "UNDERFITTING (High Bias) -> Increase capacity / features"
    elif gap > 0.10:
        diag = "OVERFITTING (High Variance) -> Prune / Regularize / Add Data"
    else:
        diag = "WELL-GENERALIZED (Optimal Sweet Spot!)"
    print(f"{name:18s} | Train={tr_acc:.2f} Val={va_acc:.2f} -> {diag}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python bias_variance.py` to classify underfitting, overfitting, and ideal fit.",
      sampleInput = "3 model accuracy profiles",
      sampleStdin = "",
      expectedOutput = """Depth=1 Stump      | Train=0.62 Val=0.60 -> UNDERFITTING (High Bias) -> Increase capacity / features
Depth=5 Tuned      | Train=0.92 Val=0.90 -> WELL-GENERALIZED (Optimal Sweet Spot!)
Depth=25 Unpruned  | Train=0.99 Val=0.71 -> OVERFITTING (High Variance) -> Prune / Regularize / Add Data""",
      lineByLineExplanation = listOf(
        AiLineExplanation("if tr_acc < 0.75:", "Flags low training fit directly as High Bias underfitting."),
        AiLineExplanation("elif gap > 0.10:", "Flags large train-vs-val divergence cleanly as High Variance overfitting.")
      ),
      realWorldApplications = listOf("Selecting optimal tree depth, epoch count, and Dropout rate during training"),
      advantages = listOf("Gives engineers systematic prescriptions instead of blind trial-and-error guessing"),
      disadvantages = listOf("Huge parameter deep models sometimes show 'Double Descent' beyond classical curves"),
      practicalUseCases = listOf("Reading learning curves cleanly in ML interviews and reviews"),
      importantNotes = listOf("NEVER fix Underfitting by blindly adding more training rows—an underfit linear line on curved data just stays inaccurate! Fix Bias first, then tame Variance."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("If your model scores 65% Train Accuracy and 64% Validation Accuracy, will adding 100,000 more identical rows help?", "No—that indicates High Bias (Underfitting). You need richer features, fewer constraints, or a more expressive model family first."),
        AiLessonInterviewQa("List four proven methods to reduce Overfitting.", "Early Stopping, L1/L2 Weight Regularization, Dropout / Data Augmentation, Ensembling (Bagging), and gathering more diverse training examples.")
      ),
      practiceQuestions = listOf("Evaluate a candidate `(Train=0.95, Val=0.80)` with your threshold.", "Compute RMSE gap diagnostics instead of accuracy."),
      mcqs = listOf(
        AiLessonMcq("Train Accuracy = 99.5%, Test Accuracy = 68.0%. Which issue is occurring?", listOf("Underfitting (High Bias)", "Overfitting (High Variance)", "Zero noise", "Data scaling success"), 1, "Near-perfect training with weak unseen validation signals severe overfitting."),
        AiLessonMcq("Train Accuracy = 58%, Test Accuracy = 57%. Which fix helps most?", listOf("Add heavy Dropout", "Increase model expressiveness / add informative features", "Shrink max_depth further", "Remove features"), 1, "Both train and test failing badly indicates High Bias (Underfitting).")
      )
    ),
    AiLesson(
      id = "ai_t_094", number = 94, module = AiModule.MODULE_6, level = AiLevel.INTERMEDIATE,
      topicName = "Model Evaluation Metrics",
      introduction = "Accuracy alone can lie dangerously on imbalanced classes—evaluating AI safely requires Precision, Recall, F1, Confusion Matrices, ROC-AUC, and RMSE.",
      definition = "Model Evaluation Metrics provide quantitative scorecards tailored to task risk: Classification uses Confusion Matrix (`TP/FP/TN/FN`), Precision, Recall, F1-Score, and ROC-AUC; Regression uses MAE, RMSE, and `R^2`.",
      detailedExplanation = "Suppose 99% of credit card swipes are legitimate. A broken script predicting `'Normal'` for EVERY transaction achieves 99% Accuracy while catching 0% fraud! Precision (`TP/(TP+FP)`) prevents annoying false alarms; Recall (`TP/(TP+FN)`) prevents missing dangerous fraud or cancer cases; `F1` computes their harmonic mean cleanly punishing extreme imbalances.",
      completeConceptInfo = "Metric Guide: Minimize False Alarms -> Precision; Catch All True Cases -> Recall; Harmonic Balance -> F1; Rank Calibration -> ROC-AUC.",
      importantTerminology = listOf(
        AiTermItem("Confusion Matrix", "2x2 table counting True Positives, False Positives, True Negatives, and False Negatives."),
        AiTermItem("Harmonic Mean (`F1`)", "`2 * P * R / (P + R)`—far stricter than arithmetic average when either metric is near zero.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Classification Metrics", "Accuracy, Precision, Recall, F1-Score, ROC-AUC, Log Loss."),
        AiClassificationItem("Regression Metrics", "MAE (outlier-robust average error), RMSE (penalizes big spikes), `R^2`.")
      ),
      workingPrinciples = "Compare `y_true` vs `y_pred` -> Accumulate `(TP, FP, TN, FN)` -> Derive task-aligned Precision/Recall/F1.",
      architectureComponents = "Ground Truth + Predictions -> Confusion Counter -> Metric Formulas -> Threshold Tuner.",
      syntax = """precision = tp / (tp + fp)
recall = tp / (tp + fn)
f1 = 2 * precision * recall / (precision + recall)""",
      exampleSummary = "Compute full Confusion Matrix, Accuracy, Precision, Recall, and F1-Score from raw binary labels.",
      workingProgram = """# Full Binary Classification Evaluation Metrics Calculator
y_true = [1, 1, 1, 0, 0, 0, 0, 0, 1, 0]
y_pred = [1, 1, 0, 0, 0, 1, 0, 0, 1, 0]

tp = sum(1 for t, p in zip(y_true, y_pred) if t == 1 and p == 1)
fp = sum(1 for t, p in zip(y_true, y_pred) if t == 0 and p == 1)
tn = sum(1 for t, p in zip(y_true, y_pred) if t == 0 and p == 0)
fn = sum(1 for t, p in zip(y_true, y_pred) if t == 1 and p == 0)

acc = (tp + tn) / len(y_true)
prec = tp / max(1, tp + fp)
rec = tp / max(1, tp + fn)
f1 = (2 * prec * rec) / max(1e-9, prec + rec)

print(f"Confusion Matrix: TP={tp}, FP={fp}, TN={tn}, FN={fn}")
print(f"Accuracy={acc:.2f} | Precision={prec:.2f} | Recall={rec:.2f} | F1={f1:.2f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python eval_metrics.py` to inspect Confusion Matrix and derived metrics.",
      sampleInput = "10 binary predictions vs ground truth",
      sampleStdin = "",
      expectedOutput = """Confusion Matrix: TP=3, FP=1, TN=5, FN=1
Accuracy=0.80 | Precision=0.75 | Recall=0.75 | F1=0.75""",
      lineByLineExplanation = listOf(
        AiLineExplanation("tp, fp, tn, fn", "Accumulates all 4 quadrants of the Confusion Matrix cleanly."),
        AiLineExplanation("prec = tp / max(1, tp + fp)", "Measures trustworthiness when model predicts positive."),
        AiLineExplanation("rec = tp / max(1, tp + fn)", "Measures coverage fraction caught out of all actual positives.")
      ),
      realWorldApplications = listOf("Clinical cancer screening (high Recall priority)", "Spam blockers (high Precision priority)"),
      advantages = listOf("Exposes class-imbalance illusions invisible to raw Accuracy"),
      disadvantages = listOf("Choosing only F1 without looking at threshold-independent PR-AUC can miss ranking calibration"),
      practicalUseCases = listOf("Evaluating production classifiers fairly before release"),
      importantNotes = listOf("On severe rare-class imbalance (1% positives), prefer **Precision-Recall AUC (PR-AUC)** over ROC-AUC because huge True Negatives inflate ROC-AUC!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("When is Recall vastly more critical than Precision, and vice versa?", "Recall matters most in cancer screening or fraud alerting where missing a positive is dangerous; Precision matters most in spam folders or criminal conviction alerts where false accusations hurt users."),
        AiLessonInterviewQa("Why does `F1` use Harmonic Mean instead of Arithmetic Mean?", "If Recall=1.0 (predict everything Positive) and Precision=0.02, Arithmetic Mean reads 51%, whereas Harmonic Mean drops accurately to 3.9%.")
      ),
      practiceQuestions = listOf("Simulate dummy all-zero predictions on `[0]*9 + [1]` and inspect Recall=0.0 vs Accuracy=0.90!", "Compute Regression MAE & RMSE on `[10, 12], [11, 15]`."),
      mcqs = listOf(
        AiLessonMcq("Which metric measures 'Out of ALL true cancer cases, how many did the AI catch?'", listOf("Precision", "Recall (Sensitivity)", "Specificity", "MAE"), 1, "Recall = TP / (TP + FN) tracks coverage of all true positive cases."),
        AiLessonMcq("Why is F1-Score superior to Accuracy on a 99%-negative fraud dataset?", listOf("F1 ignores negatives and balances Precision vs Recall", "F1 deletes false positives", "Accuracy returns strings", "F1 requires GPUs"), 0, "F1 focuses strictly on positive prediction reliability and coverage.")
      )
    )
  )
}
