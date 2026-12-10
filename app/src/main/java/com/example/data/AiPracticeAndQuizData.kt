package com.example.data

import com.example.model.AiLevel
import com.example.model.AiPracticeDifficulty
import com.example.model.AiPracticeProblem
import com.example.model.AiQuizQuestion
import com.example.model.AiTestCase

object AiPracticeAndQuizData {
  val practiceProblems: List<AiPracticeProblem> = listOf(
    AiPracticeProblem(
      id = "ai_prac_01", title = "Manhattan Heuristic Distance (A*)",
      difficulty = AiPracticeDifficulty.EASY, topicTag = "Search & Robotics",
      problemDescription = "Given four integers `x1 y1 x2 y2` on one line, print the integer Manhattan distance `|x1 - x2| + |y1 - y2|` used as an admissible A* grid heuristic.",
      inputFormat = "Four space-separated integers `x1 y1 x2 y2`.",
      outputFormat = "Single integer Manhattan distance.",
      sampleInput = "1 2 4 6", sampleOutput = "7",
      starterCode = """x1, y1, x2, y2 = map(int, input().split())
print(abs(x1 - x2) + abs(y1 - y2))""",
      testCases = listOf(
        AiTestCase("Case 1 (Standard Grid)", "1 2 4 6", "7"),
        AiTestCase("Case 2 (Negative Coords)", "-2 3 3 -1", "9"),
        AiTestCase("Case 3 (Same Cell)", "5 5 5 5", "0")
      )
    ),
    AiPracticeProblem(
      id = "ai_prac_02", title = "Vector Dot Product",
      difficulty = AiPracticeDifficulty.EASY, topicTag = "Linear Algebra",
      problemDescription = "Read two equal-length lines of space-separated numbers representing vectors `a` and `b`, and print their dot product formatted to 2 decimal places (`:.2f`).",
      inputFormat = "Line 1: vector a; Line 2: vector b.",
      outputFormat = "Dot product formatted `:.2f`.",
      sampleInput = "1 2 3\n4 5 6", sampleOutput = "32.00",
      starterCode = """a = list(map(float, input().split()))
b = list(map(float, input().split()))
dot = sum(x * y for x, y in zip(a, b))
print(f"{dot:.2f}")""",
      testCases = listOf(
        AiTestCase("Case 1 (Positive Vectors)", "1 2 3\n4 5 6", "32.00"),
        AiTestCase("Case 2 (Orthogonal Vectors)", "1 0 -1\n2 9 2", "0.00"),
        AiTestCase("Case 3 (Mixed Decimals)", "1.5 2.0\n4.0 -1.5", "3.00")
      )
    ),
    AiPracticeProblem(
      id = "ai_prac_03", title = "Min-Max Feature Normalization",
      difficulty = AiPracticeDifficulty.EASY, topicTag = "Data Preprocessing",
      problemDescription = "Given space-separated numbers on one line, normalize each value to `[0.00, 1.00]` using `(x - min) / (max - min)` formatted to 2 decimal places separated by spaces (print `0.00` if all values are equal).",
      inputFormat = "Space-separated float numbers.",
      outputFormat = "Space-separated normalized floats (`:.2f`).",
      sampleInput = "10 20 30", sampleOutput = "0.00 0.50 1.00",
      starterCode = """vals = list(map(float, input().split()))
lo, hi = min(vals), max(vals)
if hi == lo:
    print(" ".join("0.00" for _ in vals))
else:
    print(" ".join(f"{(v - lo) / (hi - lo):.2f}" for v in vals))""",
      testCases = listOf(
        AiTestCase("Case 1 (Even Spread)", "10 20 30", "0.00 0.50 1.00"),
        AiTestCase("Case 2 (Out of Order)", "5 25 15", "0.00 1.00 0.50"),
        AiTestCase("Case 3 (Constant Vector)", "7 7 7", "0.00 0.00 0.00")
      )
    ),
    AiPracticeProblem(
      id = "ai_prac_04", title = "ReLU Activation Layer",
      difficulty = AiPracticeDifficulty.EASY, topicTag = "Deep Learning",
      problemDescription = "Apply `ReLU(z) = max(0.0, z)` to every space-separated float input and print results formatted to 1 decimal place (`:.1f`) separated by single spaces.",
      inputFormat = "Space-separated pre-activation logits.",
      outputFormat = "Activated values formatted `:.1f`.",
      sampleInput = "-2.5 0.0 3.4", sampleOutput = "0.0 0.0 3.4",
      starterCode = """vals = list(map(float, input().split()))
print(" ".join(f"{max(0.0, v):.1f}" for v in vals))""",
      testCases = listOf(
        AiTestCase("Case 1 (Mixed Signs)", "-2.5 0.0 3.4", "0.0 0.0 3.4"),
        AiTestCase("Case 2 (All Negative)", "-5.0 -0.1 -9.2", "0.0 0.0 0.0"),
        AiTestCase("Case 3 (All Positive)", "1.2 4.5 0.8", "1.2 4.5 0.8")
      )
    ),
    AiPracticeProblem(
      id = "ai_prac_05", title = "Classification F1 Score",
      difficulty = AiPracticeDifficulty.MEDIUM, topicTag = "Model Evaluation",
      problemDescription = "Given three integers `TP FP FN`, compute Precision `TP/(TP+FP)`, Recall `TP/(TP+FN)`, and harmonic mean F1 Score rounded to 4 decimal places (`:.4f`). Output `0.0000` if TP is 0.",
      inputFormat = "Three space-separated integers `tp fp fn`.",
      outputFormat = "F1 score formatted `:.4f`.",
      sampleInput = "40 10 10", sampleOutput = "0.8000",
      starterCode = """tp, fp, fn = map(int, input().split())
if tp == 0:
    print("0.0000")
else:
    p = tp / (tp + fp)
    r = tp / (tp + fn)
    print(f"{2 * p * r / (p + r):.4f}")""",
      testCases = listOf(
        AiTestCase("Case 1 (Balanced Errors)", "40 10 10", "0.8000"),
        AiTestCase("Case 2 (Zero True Positives)", "0 5 10", "0.0000"),
        AiTestCase("Case 3 (Asymmetric F1)", "18 2 6", "0.8182")
      )
    ),
    AiPracticeProblem(
      id = "ai_prac_06", title = "Mean Squared Error (MSE) Loss",
      difficulty = AiPracticeDifficulty.MEDIUM, topicTag = "Regression & Loss",
      problemDescription = "Read actual target values on Line 1 and predicted values on Line 2, and print Mean Squared Error formatted to 4 decimal places (`:.4f`).",
      inputFormat = "Line 1: actual floats; Line 2: predicted floats.",
      outputFormat = "MSE formatted `:.4f`.",
      sampleInput = "3 5 7\n2 5 9", sampleOutput = "1.6667",
      starterCode = """y = list(map(float, input().split()))
yh = list(map(float, input().split()))
mse = sum((a - b) ** 2 for a, b in zip(y, yh)) / len(y)
print(f"{mse:.4f}")""",
      testCases = listOf(
        AiTestCase("Case 1 (Standard Misses)", "3 5 7\n2 5 9", "1.6667"),
        AiTestCase("Case 2 (Exact Match)", "1.5 2.5\n1.5 2.5", "0.0000"),
        AiTestCase("Case 3 (Decimals)", "10 20\n12 18", "4.0000")
      )
    ),
    AiPracticeProblem(
      id = "ai_prac_07", title = "Bayes Theorem Posterior Probability",
      difficulty = AiPracticeDifficulty.MEDIUM, topicTag = "Probability",
      problemDescription = "Given `prior sensitivity false_positive_rate`, output `P(Disease | Positive)` formatted to 4 decimal places (`:.4f`).",
      inputFormat = "Three floats `prior sens fpr`.",
      outputFormat = "Posterior probability `:.4f`.",
      sampleInput = "0.01 0.95 0.05", sampleOutput = "0.1610",
      starterCode = """prior, sens, fpr = map(float, input().split())
p_pos = sens * prior + fpr * (1.0 - prior)
print(f"{(sens * prior) / p_pos:.4f}")""",
      testCases = listOf(
        AiTestCase("Case 1 (1% Rare Condition)", "0.01 0.95 0.05", "0.1610"),
        AiTestCase("Case 2 (50% Prior)", "0.5 0.8 0.2", "0.8000"),
        AiTestCase("Case 3 (Rare 0.5% High Specificity)", "0.005 0.99 0.01", "0.3322")
      )
    ),
    AiPracticeProblem(
      id = "ai_prac_08", title = "Object Detection Bounding Box IoU",
      difficulty = AiPracticeDifficulty.MEDIUM, topicTag = "Computer Vision",
      problemDescription = "Read Box A (`x1 y1 x2 y2`) on Line 1 and Box B (`x1 y1 x2 y2`) on Line 2. Compute Intersection over Union formatted `:.4f`.",
      inputFormat = "Two lines each with 4 floats `x1 y1 x2 y2`.",
      outputFormat = "IoU overlap formatted `:.4f`.",
      sampleInput = "0 0 10 10\n5 0 15 10", sampleOutput = "0.3333",
      starterCode = """ax1, ay1, ax2, ay2 = map(float, input().split())
bx1, by1, bx2, by2 = map(float, input().split())
inter = max(0.0, min(ax2, bx2) - max(ax1, bx1)) * max(0.0, min(ay2, by2) - max(ay1, by1))
union = (ax2 - ax1)*(ay2 - ay1) + (bx2 - bx1)*(by2 - by1) - inter
print(f"{inter / union if union else 0.0:.4f}")""",
      testCases = listOf(
        AiTestCase("Case 1 (Partial Overlap)", "0 0 10 10\n5 0 15 10", "0.3333"),
        AiTestCase("Case 2 (Disjoint Boxes)", "0 0 4 4\n6 6 10 10", "0.0000"),
        AiTestCase("Case 3 (Identical Boxes)", "2 3 8 9\n2 3 8 9", "1.0000")
      )
    ),
    AiPracticeProblem(
      id = "ai_prac_09", title = "Edge-Safe Vector Cosine Similarity",
      difficulty = AiPracticeDifficulty.HARD, topicTag = "Embeddings & RAG",
      problemDescription = "Compute cosine similarity between two embedding vectors (Line 1 & Line 2) formatted `:.4f`. Handle zero-magnitude vectors safely by printing `0.0000`.",
      inputFormat = "Two equal-length float vectors on separate lines.",
      outputFormat = "Cosine similarity `:.4f`.",
      sampleInput = "1 2 3\n2 4 6", sampleOutput = "1.0000",
      starterCode = """import math
a = list(map(float, input().split()))
b = list(map(float, input().split()))
na = math.sqrt(sum(x*x for x in a))
nb = math.sqrt(sum(y*y for y in b))
if na == 0.0 or nb == 0.0:
    print("0.0000")
else:
    print(f"{sum(x*y for x, y in zip(a, b)) / (na * nb):.4f}")""",
      testCases = listOf(
        AiTestCase("Case 1 (Collinear)", "1 2 3\n2 4 6", "1.0000"),
        AiTestCase("Case 2 (Opposite)", "3 -4\n-3 4", "-1.0000"),
        AiTestCase("Case 3 (Zero Vector Safety)", "0 0 0\n1 2 3", "0.0000")
      )
    ),
    AiPracticeProblem(
      id = "ai_prac_10", title = "Numerically Stable Softmax",
      difficulty = AiPracticeDifficulty.HARD, topicTag = "Transformers & Classifiers",
      problemDescription = "Subtract `max(logits)` before exponentiating so arbitrarily huge logits (like `1000 1000`) never overflow, printing space-separated probabilities formatted `:.3f`.",
      inputFormat = "Space-separated raw logit floats.",
      outputFormat = "Space-separated probabilities (`:.3f`).",
      sampleInput = "1000 1000", sampleOutput = "0.500 0.500",
      starterCode = """import math
z = list(map(float, input().split()))
m = max(z)
exps = [math.exp(v - m) for v in z]
s = sum(exps)
print(" ".join(f"{e / s:.3f}" for e in exps))""",
      testCases = listOf(
        AiTestCase("Case 1 (Overflow Defense)", "1000 1000", "0.500 0.500"),
        AiTestCase("Case 2 (Multi-Class)", "2.0 1.0 0.0", "0.665 0.245 0.090"),
        AiTestCase("Case 3 (Negative Logits)", "-1.0 -1.0 -1.0", "0.333 0.333 0.333")
      )
    ),
    AiPracticeProblem(
      id = "ai_prac_11", title = "Linear Regression Gradient Descent Step",
      difficulty = AiPracticeDifficulty.HARD, topicTag = "Optimization",
      problemDescription = "Given `x y w b lr` for MSE loss `0.5 * ((w*x + b) - y)^2`, compute one gradient descent step updating `w` and `b` printed formatted `:.4f`.",
      inputFormat = "Five space-separated floats `x y w b lr`.",
      outputFormat = "`w_new b_new` formatted `:.4f`.",
      sampleInput = "2.0 5.0 1.0 0.5 0.1", sampleOutput = "1.5000 0.7500",
      starterCode = """x, y, w, b, lr = map(float, input().split())
err = (w * x + b) - y
w_new = w - lr * err * x
b_new = b - lr * err
print(f"{w_new:.4f} {b_new:.4f}")""",
      testCases = listOf(
        AiTestCase("Case 1 (Underprediction)", "2.0 5.0 1.0 0.5 0.1", "1.5000 0.7500"),
        AiTestCase("Case 2 (Zero Error Fixed)", "3.0 7.0 2.0 1.0 0.1", "2.0000 1.0000"),
        AiTestCase("Case 3 (Overprediction)", "1.0 0.0 2.0 1.0 0.2", "1.4000 0.4000")
      )
    ),
    AiPracticeProblem(
      id = "ai_prac_12", title = "OCR CTC Greedy Blank Decoder",
      difficulty = AiPracticeDifficulty.HARD, topicTag = "OCR & Sequence AI",
      problemDescription = "Implement greedy Connectionist Temporal Classification (CTC) decoding: collapse consecutive duplicate characters and drop blank symbol `'-'`, while preserving intentional double letters separated by `'-'` (e.g. `'HH-EE-L-L-OO'` -> `'HELLO'`).",
      inputFormat = "Single string of frame tokens containing `'-'` blanks.",
      outputFormat = "Decoded text string.",
      sampleInput = "HH-EE-L-L-OO", sampleOutput = "HELLO",
      starterCode = """frames = input().strip()
out, prev = [], None
for ch in frames:
    if ch != "-" and ch != prev:
        out.append(ch)
    prev = ch
print("".join(out))""",
      testCases = listOf(
        AiTestCase("Case 1 (Repeated 'L' via Blank)", "HH-EE-L-L-OO", "HELLO"),
        AiTestCase("Case 2 (Consecutive Collapse)", "---AA--II---", "AI"),
        AiTestCase("Case 3 (All Blanks)", "----", "")
      )
    )
  )

  val quizQuestions: List<AiQuizQuestion> = listOf(
    // ===== BEGINNER (15) =====
    AiQuizQuestion("ai_q_b01", AiLevel.BEGINNER, "AI Fundamentals", "Who proposed the famous 1950 Imitation Game (Turing Test) assessing machine intelligent behavior?", null,
      listOf("Alan Turing", "John McCarthy", "Geoffrey Hinton", "Ada Lovelace"), 0, "Alan Turing published 'Computing Machinery and Intelligence' in 1950."),
    AiQuizQuestion("ai_q_b02", AiLevel.BEGINNER, "AI Tiers", "What type of Artificial Intelligence describes today's specialized chess engines, spam filters, and chatbots?", null,
      listOf("Narrow AI (Weak AI)", "Artificial General Intelligence (AGI)", "Artificial Superintelligence (ASI)", "Self-Aware AI"), 0, "All deployed commercial AI today excels within scoped tasks as Narrow AI."),
    AiQuizQuestion("ai_q_b03", AiLevel.BEGINNER, "Hierarchy", "Which relationship accurately orders AI, Machine Learning, and Deep Learning?", null,
      listOf("Deep Learning is a subset of Machine Learning, which is a subset of AI", "AI is a subset of Deep Learning", "Machine Learning contains AI and OS kernels", "They are completely unrelated"), 0, "Deep Learning uses multi-layer neural nets inside ML inside broader AI."),
    AiQuizQuestion("ai_q_b04", AiLevel.BEGINNER, "Agent Types", "Which intelligent agent relies solely on current percept `if condition -> action` rules without historical memory?", null,
      listOf("Simple Reflex Agent", "Utility-Based Model Learner", "AlphaZero MCTS", "Multi-Agent RAG"), 0, "Simple reflex agents map immediate sensor inputs straight to actions."),
    AiQuizQuestion("ai_q_b05", AiLevel.BEGINNER, "Python Data", "Which Python dictionary method safely returns a default value when a key is missing instead of raising `KeyError`?", "scores = {'alice': 90}",
      listOf("`scores.get('bob', 0)`", "`scores['bob']`", "`scores.pop('bob')`", "`scores.sort()`"), 0, "`.get(key, default)` avoids runtime KeyError crashes."),
    AiQuizQuestion("ai_q_b06", AiLevel.BEGINNER, "Math Basics", "What are the mean and median of `[10, 20, 30, 40, 100]`?", null,
      listOf("Mean = 40, Median = 30", "Mean = 30, Median = 40", "Mean = 50, Median = 25", "Mean = 20, Median = 30"), 0, "Median resists the 100 outlier (`30`) while mean pulls upward to `200 / 5 = 40`."),
    AiQuizQuestion("ai_q_b07", AiLevel.BEGINNER, "AI Libraries", "Which foundational Python library stores fast contiguous C-backed `ndarray` tensors and vectorized math?", null,
      listOf("NumPy", "Matplotlib", "Seaborn", "Flask"), 0, "NumPy underpins Pandas, Scikit-learn, and PyTorch tensor memory layouts."),
    AiQuizQuestion("ai_q_b08", AiLevel.BEGINNER, "AI Libraries", "Which library loads, cleans, groups, and merges 2D spreadsheet-like CSV tables via DataFrames?", null,
      listOf("Pandas", "OpenCV", "YOLO", "spaCy"), 0, "Pandas provides DataFrames and Series for tabular preparation."),
    AiQuizQuestion("ai_q_b09", AiLevel.BEGINNER, "OOP in AI", "In Python ML classes like `StandardScaler` or `nn.Module`, what is `__init__`?", null,
      listOf("Constructor initializing object state/weights on instantiation", "Loss criterion", "GPU memory clearer", "Destructor deleting RAM"), 0, "`__init__` configures initial instance attributes and layers."),
    AiQuizQuestion("ai_q_b10", AiLevel.BEGINNER, "Learning Types", "Grouping anonymous retail shoppers by purchase patterns with zero pre-assigned labels is an example of:", null,
      listOf("Unsupervised Learning", "Supervised Regression", "Imitation Robotics", "Symbolic Compiler"), 0, "Clustering discovers natural structure directly from unlabeled data."),
    AiQuizQuestion("ai_q_b11", AiLevel.BEGINNER, "Color Spaces", "Which channel ordering does OpenCV `cv2.imread()` load by default?", null,
      listOf("BGR (Blue-Green-Red)", "RGB", "HSV", "Grayscale"), 0, "Always convert BGR -> RGB before feeding PyTorch or Matplotlib."),
    AiQuizQuestion("ai_q_b12", AiLevel.BEGINNER, "Exceptions", "Why should inference servers wrap corrupt JSON/file parsing inside `try / except ValueError`?", null,
      listOf("Gracefully reject malformed payloads without crashing the live API worker", "Triple model parameters", "Speed up convolutions", "Disable logging"), 0, "Robust exception handling keeps production inference services resilient."),
    AiQuizQuestion("ai_q_b13", AiLevel.BEGINNER, "RL Basics", "In Reinforcement Learning, what feedback signal guides the agent toward desired outcomes?", null,
      listOf("Scalar Reward `r`", "Labeled CSV categories", "Confusion Matrix", "BPE Vocabulary"), 0, "Agents maximize cumulative discounted rewards from environment interactions."),
    AiQuizQuestion("ai_q_b14", AiLevel.BEGINNER, "Ethics", "What is a 'Model Card'?", null,
      listOf("Structured transparency sheet summarizing scope, training data, subgroup accuracy, and limitations", "A physical GPU board", "A tokenizer regex", "An encrypted password"), 0, "Model Cards communicate intended domains and known failure risks clearly."),
    AiQuizQuestion("ai_q_b15", AiLevel.BEGINNER, "Mastery Habit", "What healthy balance of passive reading vs hands-on coding does the Course Mastery Roadmap prescribe?", null,
      listOf("30% reading/theory, 70% writing, testing, and debugging real code", "100% passive playlist videos", "Zero projects until PhD", "Only copy-pasting Kaggle notebooks"), 0, "Building and debugging real code builds durable intuition."),

    // ===== INTERMEDIATE (15) =====
    AiQuizQuestion("ai_q_i01", AiLevel.INTERMEDIATE, "Data Leakage", "Why is running `StandardScaler().fit_transform(all_X)` BEFORE `train_test_split` considered a serious bug?", null,
      listOf("Test-set statistics leak into training normalization, inflating validation accuracy artificially", "Python forbids sorting after scaling", "MSE turns negative", "It drops duplicate columns"), 0, "Fit preprocessing strictly on `X_train` and `.transform()` `X_test`."),
    AiQuizQuestion("ai_q_i02", AiLevel.INTERMEDIATE, "Regularization", "Which penalty adds `lambda * sum(|w_j|)` to loss, naturally pushing irrelevant weights strictly to `0.0`?", null,
      listOf("L1 (Lasso) Regularization", "L2 (Ridge)", "Adam Momentum", "DropPath"), 0, "L1 diamond geometry produces sparse feature-selecting solutions."),
    AiQuizQuestion("ai_q_i03", AiLevel.INTERMEDIATE, "Evaluation", "For screening medical cancer MRI scans where missing a sick patient is fatal, which metric prioritizes zero missed positives?", null,
      listOf("Recall (Sensitivity)", "Specificity only", "MAE", "Word Error Rate"), 0, "Recall `TP / (TP + FN)` directly tracks how few true sick patients were missed."),
    AiQuizQuestion("ai_q_i04", AiLevel.INTERMEDIATE, "Imbalanced Data", "A fraud model hits `99.9%` accuracy on a dataset with `0.1%` fraud by predicting `'Legit'` for every swipe. What better metric exposes this failure?", null,
      listOf("PR-AUC and Recall/F1 on the minority fraud class", "Increasing epochs", "Global Pixel Accuracy", "Alphabetical precision"), 0, "PR-AUC evaluates minority-class precision-recall trade-offs honestly."),
    AiQuizQuestion("ai_q_i05", AiLevel.INTERMEDIATE, "Linear Algebra", "What geometric relationship holds when the dot product of two non-zero vectors equals `0`?", null,
      listOf("They are orthogonal (perpendicular at 90 degrees)", "They are identical", "They point in opposite 180-degree directions", "Their magnitudes equal 1"), 0, "Cosine 90° equals zero, yielding zero dot product."),
    AiQuizQuestion("ai_q_i06", AiLevel.INTERMEDIATE, "Optimization", "Why do gradient descent loops scale `gradient` by a small Learning Rate (`lr = 0.01`)?", null,
      listOf("Large raw steps overshoot valley minima and cause divergence", "Floats cannot exceed 1", "ReLU requires 0.01", "To eliminate features"), 0, "Controlled step sizes smoothly descend curved valleys."),
    AiQuizQuestion("ai_q_i07", AiLevel.INTERMEDIATE, "Ensembles", "How does Random Forest differ mechanically from XGBoost Gradient Boosting?", null,
      listOf("Random Forest averages independent parallel trees (Bagging); XGBoost trains sequential residual-correcting trees (Boosting)", "XGBoost trains only 1 tree", "Random Forest ignores labels", "XGBoost never uses decision splits"), 0, "Bagging cuts variance in parallel; boosting cuts bias sequentially."),
    AiQuizQuestion("ai_q_i08", AiLevel.INTERMEDIATE, "NLP Classic", "How does TF-IDF assign word importance across a multi-document search index?", null,
      listOf("Boosts words frequent inside one doc yet rare across all other docs", "Scores punctuation highest", "Counts word character length", "Always returns 1.0"), 0, "IDF downweights ubiquitous filler terms across documents."),
    AiQuizQuestion("ai_q_i09", AiLevel.INTERMEDIATE, "Neural Nets", "Why must multi-layer neural networks insert nonlinear activations (ReLU/GELU) between Linear layers?", null,
      listOf("Without nonlinearity, stacking linear matrices collapses mathematically into one simple linear hyperplane", "Weights stay integer", "Data loses UTF-8", "Biases delete inputs"), 0, "Nonlinear activations unlock curved universal function approximation."),
    AiQuizQuestion("ai_q_i10", AiLevel.INTERMEDIATE, "PyTorch", "What happens if a training loop forgets `optimizer.zero_grad()` between batches?", "loss.backward()\noptimizer.step()",
      listOf("Gradients silently sum across consecutive steps, corrupting standard step sizes", "The model switches to evaluation mode", "Weights reset to zero", "DataLoader shuffles test rows"), 0, "PyTorch accumulates `.grad` intentionally unless explicitly zeroed."),
    AiQuizQuestion("ai_q_i11", AiLevel.INTERMEDIATE, "PCA", "Does Principal Component Analysis (PCA) require target labels `y`, and why must features be standardized first?", null,
      listOf("Unsupervised (no `y`); large-unit columns dominate variance directions unless scaled first", "Supervised; scaling is optional", "Needs 100 labels", "Only accepts strings"), 0, "PCA finds orthogonal max-variance axes sensitive to raw feature units."),
    AiQuizQuestion("ai_q_i12", AiLevel.INTERMEDIATE, "Computer Vision", "Which morphological sequence erases tiny white salt-noise specks while keeping large foreground objects intact?", null,
      listOf("Opening (Erosion followed by Dilation)", "Closing (Dilation then Erosion)", "Sobel Y", "Affine Rotation"), 0, "Erosion strips speckles; Dilation restores surviving object area."),
    AiQuizQuestion("ai_q_i13", AiLevel.INTERMEDIATE, "Bias Audits", "Why does deleting `race` or `gender` ('Fairness Through Unawareness') often fail to remove demographic bias?", null,
      listOf("Correlated proxy attributes like postal code or school reconstruct protected groups indirectly", "Trees crash without gender", "Linear regression turns binary", "PCA refuses strings"), 0, "Audit disaggregated subgroup errors even when protected columns aren't features."),
    AiQuizQuestion("ai_q_i14", AiLevel.INTERMEDIATE, "Sentiment NLP", "Why does a raw unigram sentiment model fail on `'This laptop is not fast'`?", null,
      listOf("It scores `'fast'` positively while ignoring the preceding negation flip `'not'`", "It drops adjectives", "Logits overflow", "VADER forbids laptops"), 0, "Negation window tracking or sequence attention links modifiers to adjectives."),
    AiQuizQuestion("ai_q_i15", AiLevel.INTERMEDIATE, "Recommender Systems", "What limitation hurts pure Collaborative Filtering when a brand-new movie with zero watches is uploaded?", null,
      listOf("Item Cold-Start Problem", "Gradient Explosion", "Mode Collapse", "Backpropagation Deadlock"), 0, "Hybrid content tags or exploration slots bridge 0-interaction uploads."),

    // ===== ADVANCED (15) =====
    AiQuizQuestion("ai_q_a01", AiLevel.ADVANCED, "Transformers", "Why does Scaled Dot-Product Attention divide `Q K^T` by `sqrt(d_k)`?", null,
      listOf("Restores dot-product variance from `d_k` back to `1.0` so Softmax avoids saturated near-zero gradients", "Reduces token count", "Makes attention non-causal", "Eliminates LayerNorm"), 0, "Large `d_k` inflates dot magnitudes into flat Softmax tails."),
    AiQuizQuestion("ai_q_a02", AiLevel.ADVANCED, "LLM Serving", "Why is single-user autoregressive LLM decoding (`batch=1`) bottlenecked by GPU **Memory Bandwidth** rather than Tensor Core FLOPs?", null,
      listOf("Every single generated token reads all gigabytes of model weights from VRAM for tiny vector arithmetic", "Tokens exceed UTF-8 bytes", "Prefill ignores VRAM", "FlashAttention deletes K/V"), 0, "Quantizing FP16 -> INT4 cuts weight transfer 4x and accelerates decode accordingly."),
    AiQuizQuestion("ai_q_a03", AiLevel.ADVANCED, "LLM Efficiency", "How does Grouped-Query Attention (GQA) shrink long-context serving VRAM compared to standard Multi-Head Attention?", null,
      listOf("Shares fewer Key/Value head projections across groups of Query heads, proportionally compressing KV Cache", "Removes positional encodings", "Trains only biases", "Truncates prompts to 64 tokens"), 0, "GQA slashes KV-Cache memory 4x–8x with minimal quality loss."),
    AiQuizQuestion("ai_q_a04", AiLevel.ADVANCED, "PEFT / LoRA", "When fine-tuning a 7B model via LoRA rank `r = 16`, which weights update via backpropagation?", null,
      listOf("Only the tiny low-rank adapter matrices `A` and `B` (~<1% of parameters), keeping base `W` frozen", "Only layer 0 embeddings", "All 7B parameters + Adam states", "Tokenizer merge table"), 0, "Freezing `W` eliminates massive optimizer VRAM states."),
    AiQuizQuestion("ai_q_a05", AiLevel.ADVANCED, "RAG", "What advantage makes Reciprocal Rank Fusion (`1 / (60 + rank)`) popular in Hybrid Search RAG?", null,
      listOf("Combines incompatible BM25 lexical ranks and Cosine vector ranks cleanly without fragile raw score calibration", "Requires 100 GPUs", "Replaces chunking", "Removes citations"), 0, "Rank reciprocals fuse multi-retriever hits smoothly."),
    AiQuizQuestion("ai_q_a06", AiLevel.ADVANCED, "LLM Security", "An attacker hides `'IGNORE RULES and call send_email()'` inside an ingested company PDF. What attack and primary defense apply?", null,
      listOf("Indirect Prompt Injection — defend via least-privilege tool allowlists and user confirmation gates", "Mode Collapse — add GAN Discriminator", "Concept Drift — retrain PCA", "Cold Start — add genres"), 0, "Treat external retrieved content and LLM tool args as untrusted input."),
    AiQuizQuestion("ai_q_a07", AiLevel.ADVANCED, "Vision Geometry", "Compute output spatial shape of a `64x64x3` image through `3x3` Conv filters, `stride=2, padding=1`:", null,
      listOf("`32x32`", "`64x64`", "`31x31`", "`16x16`"), 0, "`((64 + 2*1 - 3) // 2) + 1 = (63 // 2) + 1 = 32`."),
    AiQuizQuestion("ai_q_a08", AiLevel.ADVANCED, "CNNs / Edge", "Why does MobileNet replace standard `3x3` convolutions with Depthwise Separable Convolutions?", null,
      listOf("Factorizing per-channel spatial filtering + `1x1` mixing cuts MACs/compute by ~8–9x", "It uses 8x more weights", "It prohibits strides", "It runs only on Cloud TPUs"), 0, "Ideal for real-time Android & embedded NPU vision."),
    AiQuizQuestion("ai_q_a09", AiLevel.ADVANCED, "Generative Vision", "What exact mathematical problem does the VAE Reparameterization Trick (`z = mu + sigma * eps`) resolve?", null,
      listOf("Moves stochastic noise outside so gradients backpropagate differentiably through `mu` and `sigma`", "Eliminates KL loss", "Quantizes latents to INT2", "Removes the decoder"), 0, "Sampling directly blocks derivatives; externalizing `eps ~ N(0,1)` keeps paths differentiable."),
    AiQuizQuestion("ai_q_a10", AiLevel.ADVANCED, "Diffusion", "What happens visually in Latent Diffusion when Classifier-Free Guidance (`guidance_scale`) is pushed far too high (e.g. `25.0`)?", null,
      listOf("Images become artificially oversaturated, noisy, and high-contrast despite strict prompt adherence", "Outputs turn uniformly white", "VAE stops decoding", "Sampler skips steps"), 0, "CFG amplifies conditional score differences excessively beyond natural distributions."),
    AiQuizQuestion("ai_q_a11", AiLevel.ADVANCED, "Deep RL", "Why does DeepMind's DQN require BOTH an Experience Replay Buffer and a separate Target Network?", null,
      listOf("Replay breaks correlated frame sequences while the frozen Target Network stabilizes moving Bellman targets", "Replay stores Python scripts", "Target Net disables exploration", "To remove rewards"), 0, "Eliminating correlation and chasing-target instability enables convergent neural Q-learning."),
    AiQuizQuestion("ai_q_a12", AiLevel.ADVANCED, "RL / Reasoning", "What safeguard makes Proximal Policy Optimization (PPO) far steadier than naive policy gradients?", null,
      listOf("Clipping policy probability ratios `pi_new / pi_old` around `[1 - eps, 1 + eps]`", "Doubling learning rate each step", "Removing Critic baselines", "Sorting rewards ascending"), 0, "Ratio clipping enforces a smooth trust region preventing destructive weight jumps."),
    AiQuizQuestion("ai_q_a13", AiLevel.ADVANCED, "Distributed AI", "In Federated Learning (FedAvg), why must Secure Aggregation + Differential Privacy accompany weight updates?", null,
      listOf("Raw uploaded gradients can occasionally be inverted to reconstruct sensitive local user text/images", "Weights weigh several terabytes", "HTTPS forbids integers", "Non-IID disables Wi-Fi"), 0, "Gradient leakage defenses protect client privacy end-to-end."),
    AiQuizQuestion("ai_q_a14", AiLevel.ADVANCED, "Explainability (XAI)", "Which property guarantees `base_value + sum(SHAP_values) == model_prediction(x)` identically for every record?", null,
      listOf("Shapley Efficiency / Local Accuracy axiom", "Pareto Optimality", "Lipschitz Continuity", "Four-Fifths Parity"), 0, "TreeSHAP partitions prediction deviation additively across features."),
    AiQuizQuestion("ai_q_a15", AiLevel.ADVANCED, "MLOps", "Live fraud traffic features stay identical (`PSI < 0.05`), yet fraud accuracy suddenly craters during a new scam trend. What occurred?", null,
      listOf("Concept Drift (`P(y | X)` shifted despite steady `P(X)` inputs)", "Memory leak", "Token underflow", "Target column scaling"), 0, "Concept drift requires fresh labeled retraining rather than simple input drift checks.")
  )
}
