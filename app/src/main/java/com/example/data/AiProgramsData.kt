package com.example.data

import com.example.model.AiLevel
import com.example.model.AiProgramCategory
import com.example.model.AiStructuredProgram

object AiProgramsData {
  val programs: List<AiStructuredProgram> = listOf(
    // 1. FUNDAMENTALS & AGENTS (1-4)
    AiStructuredProgram(
      id = "ai_prog_01", number = 1, title = "Simple Reflex Vacuum Agent",
      category = AiProgramCategory.FUNDAMENTALS_AGENTS, difficulty = AiLevel.BEGINNER,
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      problemDescription = "Simulate a two-room Simple Reflex Intelligent Agent perceiving room state and acting greedily without memory.",
      sourceCode = """rooms = {"A": "DIRTY", "B": "DIRTY"}
loc = "A"
for step in range(1, 5):
    if rooms[loc] == "DIRTY":
        print(f"Step {step}: Room {loc} DIRTY -> SUCK")
        rooms[loc] = "CLEAN"
    else:
        nxt = "B" if loc == "A" else "A"
        print(f"Step {step}: Room {loc} CLEAN -> MOVE to {nxt}")
        loc = nxt
print("Final State:", rooms)""",
      executionInstructions = "Run directly in Python 3 or Judge0 Compiler.",
      requiredInput = "None (uses hardcoded dirty room environment)", sampleStdin = "",
      expectedOutput = """Step 1: Room A DIRTY -> SUCK
Step 2: Room A CLEAN -> MOVE to B
Step 3: Room B DIRTY -> SUCK
Step 4: Room B CLEAN -> MOVE to A
Final State: {'A': 'CLEAN', 'B': 'CLEAN'}""",
      explanation = "Demonstrates condition–action reflex rules mapping current percepts directly to cleaning or switching rooms."
    ),
    AiStructuredProgram(
      id = "ai_prog_02", number = 2, title = "Breadth-First Maze Shortest Path",
      category = AiProgramCategory.FUNDAMENTALS_AGENTS, difficulty = AiLevel.BEGINNER,
      requiredLibraries = listOf("Python 3.10+ (`collections.deque`)"),
      problemDescription = "Find the shortest unweighted step sequence through a grid maze with walls using Breadth-First Search.",
      sourceCode = """from collections import deque

maze = [[0,0,1,0], [1,0,0,0], [0,0,1,0]]
start, goal = (0,0), (2,3)
q = deque([(start, [start])])
seen = {start}
while q:
    (r, c), path = q.popleft()
    if (r, c) == goal:
        print("Shortest Steps:", len(path) - 1, "Path:", path)
        break
    for dr, dc in [(1,0),(-1,0),(0,1),(0,-1)]:
        nr, nc = r + dr, c + dc
        if 0 <= nr < 3 and 0 <= nc < 4 and maze[nr][nc] == 0 and (nr, nc) not in seen:
            seen.add((nr, nc))
            q.append(((nr, nc), path + [(nr, nc)]))""",
      executionInstructions = "Run directly to observe FIFO queue level-by-level maze exploration.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Shortest Steps: 5 Path: [(0, 0), (0, 1), (1, 1), (1, 2), (1, 3), (2, 3)]",
      explanation = "BFS expands all cells at depth `d` before depth `d + 1`, guaranteeing minimum hop count in unweighted graphs."
    ),
    AiStructuredProgram(
      id = "ai_prog_03", number = 3, title = "A* Grid Pathfinder with Heuristic",
      category = AiProgramCategory.FUNDAMENTALS_AGENTS, difficulty = AiLevel.INTERMEDIATE,
      requiredLibraries = listOf("Python 3.10+ (`heapq`)"),
      problemDescription = "Compute minimum-cost route around a wall using A* min-heap priority `f = g + Manhattan_h`.",
      sourceCode = """import heapq
grid = [[0,1,0], [0,1,0], [0,0,0]]
start, goal = (0,0), (0,2)
h = lambda a, b: abs(a[0]-b[0]) + abs(a[1]-b[1])
pq, g = [(h(start, goal), 0, start, [start])], {start: 0}
while pq:
    _, cost, cur, path = heapq.heappop(pq)
    if cur == goal:
        print(f"A* Cost={cost} Path={path}")
        break
    for dr, dc in [(1,0),(-1,0),(0,1),(0,-1)]:
        nr, nc = cur[0]+dr, cur[1]+dc
        if 0 <= nr < 3 and 0 <= nc < 3 and grid[nr][nc] == 0 and cost + 1 < g.get((nr, nc), 99):
            g[(nr, nc)] = cost + 1
            heapq.heappush(pq, (cost + 1 + h((nr, nc), goal), cost + 1, (nr, nc), path + [(nr, nc)]))""",
      executionInstructions = "Run directly in Python 3.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "A* Cost=6 Path=[(0, 0), (1, 0), (2, 0), (2, 1), (2, 2), (1, 2), (0, 2)]",
      explanation = "A* steers frontier exploration cleanly around barriers using admissible Manhattan distance estimates."
    ),
    AiStructuredProgram(
      id = "ai_prog_04", number = 4, title = "Minimax Tic-Tac-Toe Optimal Scorer",
      category = AiProgramCategory.FUNDAMENTALS_AGENTS, difficulty = AiLevel.INTERMEDIATE,
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      problemDescription = "Evaluate near-terminal Tic-Tac-Toe board outcomes optimally via adversarial Minimax search.",
      sourceCode = """def winner(b):
    lines = [(0,1,2),(3,4,5),(6,7,8),(0,3,6),(1,4,7),(2,5,8),(0,4,8),(2,4,6)]
    for x, y, z in lines:
        if b[x] != '.' and b[x] == b[y] == b[z]: return b[x]
    return 'D' if '.' not in b else None

def minimax(b, is_max):
    w = winner(b)
    if w == 'X': return 1
    if w == 'O': return -1
    if w == 'D': return 0
    best = -9 if is_max else 9
    for i in range(9):
        if b[i] == '.':
            b[i] = 'X' if is_max else 'O'
            val = minimax(b, not is_max)
            b[i] = '.'
            best = max(best, val) if is_max else min(best, val)
    return best

board = list("XOXOOX.X.")
print("Best X outcome from current board:", minimax(board, is_max=True))""",
      executionInstructions = "Run in Python 3 to check exact minimax evaluation (`1` = guaranteed win).",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Best X outcome from current board: 1",
      explanation = "Minimax explores alternating maximizing ('X') and minimizing ('O') turns to guarantee optimal game-tree play."
    ),

    // 2. MATH & NUMPY CONCEPTS (5-8)
    AiStructuredProgram(
      id = "ai_prog_05", number = 5, title = "Matrix Multiplication Engine",
      category = AiProgramCategory.MATH_NUMPY, difficulty = AiLevel.BEGINNER,
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      problemDescription = "Multiply two dense 2D matrices representing neural layer inputs `X (2x3)` and weights `W (3x2)`.",
      sourceCode = """A = [[1, 2, 3], [4, 5, 6]]
B = [[7, 8], [9, 1], [2, 3]]
C = [[sum(A[i][k] * B[k][j] for k in range(3)) for j in range(2)] for i in range(2)]
print("Product Matrix A @ B:", C)""",
      executionInstructions = "Run directly to inspect 2x2 output matrix.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Product Matrix A @ B: [[31, 19], [85, 55]]",
      explanation = "Matrix multiplication forms the fundamental linear compute kernel of every dense neural layer and Transformer projection."
    ),
    AiStructuredProgram(
      id = "ai_prog_06", number = 6, title = "Vector Dot Product & Cosine Similarity",
      category = AiProgramCategory.MATH_NUMPY, difficulty = AiLevel.BEGINNER,
      requiredLibraries = listOf("Python 3.10+ (`math`)"),
      problemDescription = "Read two space-separated vectors from stdin and output their Dot Product and Cosine Similarity.",
      sourceCode = """import math
v1 = list(map(float, input().split()))
v2 = list(map(float, input().split()))
dot = sum(a * b for a, b in zip(v1, v2))
mag1 = math.sqrt(sum(a * a for a in v1))
mag2 = math.sqrt(sum(b * b for b in v2))
cos = dot / (mag1 * mag2) if mag1 and mag2 else 0.0
print(f"Dot={dot:.2f}, Cosine={cos:.4f}")""",
      executionInstructions = "Supply two lines of space-separated numbers on stdin.",
      requiredInput = "2 equal-length float vectors on stdin", sampleStdin = "1 2 3\n2 4 6",
      expectedOutput = "Dot=28.00, Cosine=1.0000",
      explanation = "Collinear vectors (`[1,2,3]` and `[2,4,6]`) differ in scale yet share exact `Cosine = 1.0000` direction."
    ),
    AiStructuredProgram(
      id = "ai_prog_07", number = 7, title = "Bayes Theorem Medical Diagnostic",
      category = AiProgramCategory.MATH_NUMPY, difficulty = AiLevel.INTERMEDIATE,
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      problemDescription = "Compute exact Bayesian posterior infection odds from prior rate, test sensitivity, and false-positive rate.",
      sourceCode = """prior, sens, fpr = map(float, input().split())
p_pos = sens * prior + fpr * (1.0 - prior)
posterior = (sens * prior) / p_pos
print(f"Posterior P(Disease | Positive)={posterior:.4f}")""",
      executionInstructions = "Provide `prior sensitivity false_positive_rate` separated by spaces.",
      requiredInput = "prior sens fpr", sampleStdin = "0.01 0.95 0.05",
      expectedOutput = "Posterior P(Disease | Positive)=0.1610",
      explanation = "Demonstrates why even 95%-sensitive tests require base-rate adjustment on rare conditions."
    ),
    AiStructuredProgram(
      id = "ai_prog_08", number = 8, title = "1D Gradient Descent Optimizer",
      category = AiProgramCategory.MATH_NUMPY, difficulty = AiLevel.INTERMEDIATE,
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      problemDescription = "Minimize quadratic loss `L(w) = (w - 4)^2 + 3` iteratively via gradient descent `w <- w - lr * 2*(w - 4)`.",
      sourceCode = """w, lr = 0.0, 0.2
for step in range(1, 6):
    grad = 2 * (w - 4.0)
    w -= lr * grad
    loss = (w - 4.0) ** 2 + 3.0
    print(f"Iter {step}: w={w:.4f}, Loss={loss:.4f}")""",
      executionInstructions = "Run directly to inspect quadratic step convergence.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """Iter 1: w=1.6000, Loss=8.7600
Iter 2: w=2.5600, Loss=5.0736
Iter 3: w=3.1360, Loss=3.7465
Iter 4: w=3.4816, Loss=3.2687
Iter 5: w=3.6890, Loss=3.0967""",
      explanation = "Stepping opposite the derivative slope steadily lowers loss toward minimum `w = 4.0, L = 3.0`."
    ),

    // 3. DATA & VISUALIZATION CONCEPTS (9-12)
    AiStructuredProgram(
      id = "ai_prog_09", number = 9, title = "Mean & Median Null Imputer",
      category = AiProgramCategory.DATA_PANDAS, difficulty = AiLevel.BEGINNER,
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      problemDescription = "Impute missing (`None`) values cleanly using column mean without external dependencies.",
      sourceCode = """ages = [20, 24, None, 28, None, 32]
valid = [x for x in ages if x is not None]
mean_age = round(sum(valid) / len(valid), 1)
cleaned = [mean_age if x is None else x for x in ages]
print("Imputed List:", cleaned)""",
      executionInstructions = "Run directly in Python 3.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Imputed List: [20, 24, 26.0, 28, 26.0, 32]",
      explanation = "Replaces null entries cleanly with observed feature average (remember: in ML pipelines, compute mean strictly on train data!)."
    ),
    AiStructuredProgram(
      id = "ai_prog_10", number = 10, title = "Min-Max & Z-Score Scaler",
      category = AiProgramCategory.DATA_PANDAS, difficulty = AiLevel.BEGINNER,
      requiredLibraries = listOf("Python 3.10+ (`math`)"),
      problemDescription = "Read space-separated numbers and emit Min-Max `[0, 1]` and Z-Score normalized arrays.",
      sourceCode = """import math
vals = list(map(float, input().split()))
lo, hi = min(vals), max(vals)
minmax = [round((v - lo) / (hi - lo), 3) for v in vals]
mean = sum(vals) / len(vals)
std = math.sqrt(sum((v - mean) ** 2 for v in vals) / len(vals))
z = [round((v - mean) / std, 3) for v in vals]
print("MinMax:", minmax)
print("ZScore:", z)""",
      executionInstructions = "Enter numbers on stdin separated by spaces.",
      requiredInput = "Space-separated numeric values", sampleStdin = "10 20 30 40",
      expectedOutput = """MinMax: [0.0, 0.333, 0.667, 1.0]
ZScore: [-1.342, -0.447, 0.447, 1.342]""",
      explanation = "Puts huge-scale columns (income) and tiny-scale columns (ratios) on fair common scales."
    ),
    AiStructuredProgram(
      id = "ai_prog_11", number = 11, title = "One-Hot & Ordinal Encoder",
      category = AiProgramCategory.DATA_PANDAS, difficulty = AiLevel.BEGINNER,
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      problemDescription = "Encode unordered color categories (`Red, Green, Blue`) into binary One-Hot vectors.",
      sourceCode = """cats = ["Red", "Green", "Blue"]
samples = ["Blue", "Red", "Green"]
encoded = [[1 if s == c else 0 for c in cats] for s in samples]
print("One-Hot Encoded:", encoded)""",
      executionInstructions = "Run directly in Python 3.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "One-Hot Encoded: [[0, 0, 1], [1, 0, 0], [0, 1, 0]]",
      explanation = "Prevents models from falsely assuming `'Blue' (2) > 'Red' (0)` ordering."
    ),
    AiStructuredProgram(
      id = "ai_prog_12", number = 12, title = "ASCII Feature Histogram & Variance Check",
      category = AiProgramCategory.DATA_PANDAS, difficulty = AiLevel.INTERMEDIATE,
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      problemDescription = "Render an ASCII distribution bar chart from sensor buckets for rapid CLI EDA.",
      sourceCode = """readings = [12, 14, 15, 22, 23, 25, 28, 35, 36]
bins = {"10-19": 0, "20-29": 0, "30-39": 0}
for v in readings:
    if v < 20: bins["10-19"] += 1
    elif v < 30: bins["20-29"] += 1
    else: bins["30-39"] += 1
for b, cnt in bins.items():
    print(f"{b}: {'*' * cnt} ({cnt})")""",
      executionInstructions = "Run directly to visualize binned frequency counts.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """10-19: *** (3)
20-29: **** (4)
30-39: ** (2)""",
      explanation = "Visualizing bucket histograms exposes skewness and outliers before choosing transformations."
    ),

    // 4. MACHINE LEARNING & SCIKIT-LEARN CONCEPTS (13-17)
    AiStructuredProgram(
      id = "ai_prog_13", number = 13, title = "OLS Simple Linear Regression",
      category = AiProgramCategory.MACHINE_LEARNING, difficulty = AiLevel.INTERMEDIATE,
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      problemDescription = "Fit Ordinary Least Squares slope & intercept from `(x, y)` pairs and predict unseen `x`.",
      sourceCode = """x = [1, 2, 3, 4, 5]
y = [3, 5, 7, 9, 11]
mx, my = sum(x) / len(x), sum(y) / len(y)
m = sum((a - mx) * (b - my) for a, b in zip(x, y)) / sum((a - mx) ** 2 for a in x)
c = my - m * mx
print(f"Model: y = {m:.2f}x + {c:.2f} | Predict(6) = {m*6 + c:.2f}")""",
      executionInstructions = "Run directly in Python 3.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Model: y = 2.00x + 1.00 | Predict(6) = 13.00",
      explanation = "Computes exact closed-form slope covariance/variance and intercept."
    ),
    AiStructuredProgram(
      id = "ai_prog_14", number = 14, title = "Logistic Binary Classifier Sigmoid",
      category = AiProgramCategory.MACHINE_LEARNING, difficulty = AiLevel.INTERMEDIATE,
      requiredLibraries = listOf("Python 3.10+ (`math`)"),
      problemDescription = "Train binary Logistic Regression via cross-entropy gradient steps on separable 1D scores.",
      sourceCode = """import math
sig = lambda z: 1.0 / (1.0 + math.exp(-z))
data = [(1.0, 0), (2.0, 0), (4.0, 1), (5.0, 1)]
w, b, lr = 0.0, 0.0, 0.5
for _ in range(200):
    gw = sum((sig(w*x + b) - y) * x for x, y in data) / len(data)
    gb = sum((sig(w*x + b) - y) for x, y in data) / len(data)
    w -= lr * gw; b -= lr * gb
print(f"Pred(3.0) Prob={sig(w*3.0 + b):.3f} | Pred(4.5) Prob={sig(w*4.5 + b):.3f}")""",
      executionInstructions = "Run directly to observe calibrated binary odds.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Pred(3.0) Prob=0.520 | Pred(4.5) Prob=0.985",
      explanation = "Fits log-odds boundary centered right between failing `2.0` and passing `4.0`."
    ),
    AiStructuredProgram(
      id = "ai_prog_15", number = 15, title = "K-Nearest Neighbors Classifier",
      category = AiProgramCategory.MACHINE_LEARNING, difficulty = AiLevel.BEGINNER,
      requiredLibraries = listOf("Python 3.10+ (`collections`)"),
      problemDescription = "Classify a query point using majority vote over its `k=3` closest Euclidean neighbors.",
      sourceCode = """from collections import Counter
train = [((1, 2), "A"), ((2, 1), "A"), ((6, 7), "B"), ((7, 6), "B"), ((2, 3), "A")]
q = (2.2, 2.5)
k3 = sorted((( ((q[0]-p[0])**2 + (q[1]-p[1])**2), lbl ) for p, lbl in train))[:3]
pred = Counter(lbl for _, lbl in k3).most_common(1)[0][0]
print("Nearest Labels:", [l for _, l in k3], "-> Vote:", pred)""",
      executionInstructions = "Run directly in Python 3.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Nearest Labels: ['A', 'A', 'A'] -> Vote: A",
      explanation = "Instance-based lazy classifier requiring zero explicit parameter fitting."
    ),
    AiStructuredProgram(
      id = "ai_prog_16", number = 16, title = "K-Means 1D Clustering Loop",
      category = AiProgramCategory.MACHINE_LEARNING, difficulty = AiLevel.INTERMEDIATE,
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      problemDescription = "Partition points iteratively into 2 clusters via assignment and centroid recomputation.",
      sourceCode = """pts = [2, 3, 4, 15, 17, 18]
c1, c2 = 2.0, 15.0
for _ in range(5):
    g1 = [p for p in pts if abs(p - c1) <= abs(p - c2)]
    g2 = [p for p in pts if abs(p - c1) > abs(p - c2)]
    c1, c2 = sum(g1) / len(g1), sum(g2) / len(g2)
print(f"Final Centroids=({c1:.2f}, {c2:.2f}) | Clusters={g1}, {g2}")""",
      executionInstructions = "Run directly in Python 3.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Final Centroids=(3.00, 16.67) | Clusters=[2, 3, 4], [15, 17, 18]",
      explanation = "Lloyd's alternating E-M loop converges rapidly to true group centers."
    ),
    AiStructuredProgram(
      id = "ai_prog_17", number = 17, title = "Confusion Matrix Precision/Recall/F1",
      category = AiProgramCategory.MACHINE_LEARNING, difficulty = AiLevel.INTERMEDIATE,
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      problemDescription = "Compute TP, FP, FN, Precision, Recall, and F1 Score from true/predicted binary labels.",
      sourceCode = """y_true = list(map(int, input().split()))
y_pred = list(map(int, input().split()))
tp = sum(t == 1 and p == 1 for t, p in zip(y_true, y_pred))
fp = sum(t == 0 and p == 1 for t, p in zip(y_true, y_pred))
fn = sum(t == 1 and p == 0 for t, p in zip(y_true, y_pred))
prec = tp / (tp + fp) if (tp + fp) else 0.0
rec = tp / (tp + fn) if (tp + fn) else 0.0
f1 = 2 * prec * rec / (prec + rec) if (prec + rec) else 0.0
print(f"TP={tp} FP={fp} FN={fn} | Prec={prec:.2f} Rec={rec:.2f} F1={f1:.2f}")""",
      executionInstructions = "Pass ground truth bits on line 1 and predicted bits on line 2.",
      requiredInput = "2 equal-length 0/1 sequences on stdin", sampleStdin = "1 0 1 1 0\n1 1 1 0 0",
      expectedOutput = "TP=2 FP=1 FN=1 | Prec=0.67 Rec=0.67 F1=0.67",
      explanation = "Evaluates class-specific mistakes accurately beyond raw accuracy."
    ),

    // 5. DEEP LEARNING & PYTORCH/TENSOR CONCEPTS (18-21)
    AiStructuredProgram(
      id = "ai_prog_18", number = 18, title = "Artificial Perceptron AND Gate",
      category = AiProgramCategory.DEEP_LEARNING, difficulty = AiLevel.BEGINNER,
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      problemDescription = "Train a single step-activation artificial neuron via Perceptron weight updates to learn Boolean AND.",
      sourceCode = """w1, w2, b = 0.0, 0.0, 0.0
data = [(0,0,0), (0,1,0), (1,0,0), (1,1,1)]
for _ in range(10):
    for x1, x2, y in data:
        pred = 1 if (w1*x1 + w2*x2 + b) >= 0 else 0
        err = y - pred
        w1 += 0.2 * err * x1; w2 += 0.2 * err * x2; b += 0.2 * err
print("Trained AND:", [1 if (w1*a + w2*c + b) >= 0 else 0 for a, c, _ in data])""",
      executionInstructions = "Run directly in Python 3.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Trained AND: [0, 0, 0, 1]",
      explanation = "Demonstrates Rosenblatt's linear Perceptron convergence on linearly separable Boolean gates."
    ),
    AiStructuredProgram(
      id = "ai_prog_19", number = 19, title = "Numerically Stable Softmax Layer",
      category = AiProgramCategory.DEEP_LEARNING, difficulty = AiLevel.INTERMEDIATE,
      requiredLibraries = listOf("Python 3.10+ (`math`)"),
      problemDescription = "Convert raw class logits from stdin into stabilized probability scores summing to 1.0.",
      sourceCode = """import math
logits = list(map(float, input().split()))
m = max(logits)
exps = [math.exp(z - m) for z in logits]
s = sum(exps)
print("Softmax:", [round(e / s, 4) for e in exps])""",
      executionInstructions = "Pass space-separated logit floats on stdin.",
      requiredInput = "Raw class logits on stdin", sampleStdin = "2.0 1.0 0.1",
      expectedOutput = "Softmax: [0.659, 0.2424, 0.0986]",
      explanation = "Subtracting `max(logits)` prevents `math.exp()` overflow on huge positive logits."
    ),
    AiStructuredProgram(
      id = "ai_prog_20", number = 20, title = "Activation Functions Suite (ReLU/GELU/Tanh)",
      category = AiProgramCategory.DEEP_LEARNING, difficulty = AiLevel.INTERMEDIATE,
      requiredLibraries = listOf("Python 3.10+ (`math`)"),
      problemDescription = "Compare nonlinear activations ReLU, LeakyReLU, Sigmoid, and approximate GELU across input scalars.",
      sourceCode = """import math
relu = lambda x: max(0.0, x)
lrelu = lambda x: x if x > 0 else 0.01 * x
sig = lambda x: 1.0 / (1.0 + math.exp(-x))
gelu = lambda x: 0.5 * x * (1.0 + math.tanh(math.sqrt(2/math.pi)*(x + 0.044715*x**3)))
for v in (-1.5, 0.0, 2.0):
    print(f"x={v:4.1f} | ReLU={relu(v):.2f} LReLU={lrelu(v):.3f} Sig={sig(v):.3f} GELU={gelu(v):.3f}")""",
      executionInstructions = "Run directly in Python 3.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """x=-1.5 | ReLU=0.00 LReLU=-0.015 Sig=0.182 GELU=-0.100
x= 0.0 | ReLU=0.00 LReLU=0.000 Sig=0.500 GELU=0.000
x= 2.0 | ReLU=2.00 LReLU=2.000 Sig=0.881 GELU=1.955""",
      explanation = "Compares smooth Transformer GELU curves against hard piecewise-linear ReLU gating."
    ),
    AiStructuredProgram(
      id = "ai_prog_21", number = 21, title = "Adam Optimizer Update Step",
      category = AiProgramCategory.DEEP_LEARNING, difficulty = AiLevel.ADVANCED,
      requiredLibraries = listOf("Python 3.10+ (`math`)"),
      problemDescription = "Trace 1st/2nd bias-corrected moment buffers (`m_hat`, `v_hat`) in Adam gradient optimization.",
      sourceCode = """import math
w, g = 5.0, 2.0
m, v, b1, b2, lr, eps = 0.0, 0.0, 0.9, 0.999, 0.1, 1e-8
for t in range(1, 4):
    m = b1 * m + (1 - b1) * g
    v = b2 * v + (1 - b2) * (g * g)
    mh = m / (1 - b1 ** t)
    vh = v / (1 - b2 ** t)
    w -= lr * mh / (math.sqrt(vh) + eps)
    print(f"Step {t}: m_hat={mh:.2f}, v_hat={vh:.2f}, updated_w={w:.4f}")""",
      executionInstructions = "Run directly in Python 3.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """Step 1: m_hat=2.00, v_hat=4.00, updated_w=4.9000
Step 2: m_hat=2.00, v_hat=4.00, updated_w=4.8000
Step 3: m_hat=2.00, v_hat=4.00, updated_w=4.7000""",
      explanation = "Bias correction stops initial near-zero momentum/variance states from stalling Step 1."
    ),

    // 6. NLP, RAG & LLMs (22-25)
    AiStructuredProgram(
      id = "ai_prog_22", number = 22, title = "TF-IDF Vector Scoring",
      category = AiProgramCategory.NLP_GENAI, difficulty = AiLevel.INTERMEDIATE,
      requiredLibraries = listOf("Python 3.10+ (`math`, `collections`)"),
      problemDescription = "Compute exact TF-IDF relevance weights across a miniature 3-document corpus highlighting rare domain terms.",
      sourceCode = """import math
from collections import Counter
docs = ["ai builds smart apps", "ai models learn from data", "smart vision reads signs"]
N = len(docs)
toks = [d.split() for d in docs]
df = Counter(w for doc in toks for w in set(doc))
for word in ("ai", "vision"):
    idf = math.log((N + 1) / (df[word] + 1)) + 1.0
    print(f"Term '{word:6}' | df={df[word]}/{N} -> IDF={idf:.3f}")""",
      executionInstructions = "Run directly in Python 3.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = """Term 'ai    ' | df=2/3 -> IDF=1.288
Term 'vision' | df=1/3 -> IDF=1.693""",
      explanation = "Rare discriminative words (`'vision'`) receive strictly higher IDF weights than common words (`'ai'`)."
    ),
    AiStructuredProgram(
      id = "ai_prog_23", number = 23, title = "Scaled Dot-Product Self-Attention",
      category = AiProgramCategory.NLP_GENAI, difficulty = AiLevel.ADVANCED,
      requiredLibraries = listOf("Python 3.10+ (`math`)"),
      problemDescription = "Compute exact Softmax attention weights and contextual weighted-sum vector across 2 token embeddings.",
      sourceCode = """import math
Q0 = [1.0, 0.0]
K = [[1.0, 0.0], [0.0, 1.0]]
V = [[10.0, 0.0], [0.0, 20.0]]
dk = 2.0
scores = [sum(a*b for a, b in zip(Q0, k)) / math.sqrt(dk) for k in K]
exps = [math.exp(s) for s in scores]
w = [e / sum(exps) for e in exps]
out = [round(w[0]*V[0][d] + w[1]*V[1][d], 3) for d in range(2)]
print("Attn Probs:", [round(p, 3) for p in w], "-> Context:", out)""",
      executionInstructions = "Run directly in Python 3.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Attn Probs: [0.67, 0.33] -> Context: [6.698, 6.605]",
      explanation = "Shows how Query–Key cosine alignment dynamically blends Value vectors into contextual token outputs."
    ),
    AiStructuredProgram(
      id = "ai_prog_24", number = 24, title = "BPE Subword Merge Trainer",
      category = AiProgramCategory.NLP_GENAI, difficulty = AiLevel.INTERMEDIATE,
      requiredLibraries = listOf("Python 3.10+ (`collections`)"),
      problemDescription = "Discover the single most frequent adjacent subword character pair for Byte-Pair Encoding tokenization.",
      sourceCode = """from collections import Counter
vocab = {"l o w </w>": 5, "l o w e r </w>": 2, "n e w </w>": 6}
pairs = Counter()
for word, freq in vocab.items():
    syms = word.split()
    for i in range(len(syms) - 1):
        pairs[(syms[i], syms[i+1])] += freq
top_pair, count = pairs.most_common(1)[0]
print(f"Top BPE Merge Pair: {top_pair} (freq={count})")""",
      executionInstructions = "Run directly in Python 3.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Top BPE Merge Pair: ('l', 'o') (freq=7)",
      explanation = "Iterative frequent-pair merging enables LLMs to tokenize rare compound words without out-of-vocabulary unknowns."
    ),
    AiStructuredProgram(
      id = "ai_prog_25", number = 25, title = "Reciprocal Rank Fusion (Hybrid RAG)",
      category = AiProgramCategory.NLP_GENAI, difficulty = AiLevel.ADVANCED,
      requiredLibraries = listOf("Python 3.10+ (`collections`)"),
      problemDescription = "Merge separate BM25 keyword ranks and dense vector ranks seamlessly via Reciprocal Rank Fusion.",
      sourceCode = """from collections import defaultdict
bm25_rank = ["docC", "docA", "docB"]
vec_rank  = ["docA", "docD", "docC"]
rrf = defaultdict(float)
for lst in (bm25_rank, vec_rank):
    for r, doc in enumerate(lst, 1):
        rrf[doc] += 1.0 / (60 + r)
merged = sorted(((round(sc, 5), doc) for doc, sc in rrf.items()), reverse=True)
print("Fused RRF Top Ranking:", merged)""",
      executionInstructions = "Run directly in Python 3.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Fused RRF Top Ranking: [(0.03252, 'docA'), (0.03226, 'docC'), (0.01613, 'docD'), (0.01587, 'docB')]",
      explanation = "Rewards documents ranking strongly across *both* keyword search and semantic embeddings."
    ),

    // 7. COMPUTER VISION & OPENCV CONCEPTS (26-28)
    AiStructuredProgram(
      id = "ai_prog_26", number = 26, title = "2D Box Blur Spatial Kernel",
      category = AiProgramCategory.COMPUTER_VISION, difficulty = AiLevel.BEGINNER,
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      problemDescription = "Apply a 3x3 average smoothing convolution filter across interior pixels of a noisy 5x5 matrix.",
      sourceCode = """img = [[10]*5 for _ in range(5)]
img[2][2] = 100  # noisy hot pixel spike!
out = []
for r in range(1, 4):
    out.append([round(sum(img[r+dr][c+dc] for dr in (-1,0,1) for dc in (-1,0,1)) / 9.0, 1)
                for c in range(1, 4)])
print("Smoothed Center Map:", out)""",
      executionInstructions = "Run directly in Python 3.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Smoothed Center Map: [[20.0, 20.0, 20.0], [20.0, 20.0, 20.0], [20.0, 20.0, 20.0]]",
      explanation = "Local neighborhood averaging dampens isolated intensity spikes cleanly."
    ),
    AiStructuredProgram(
      id = "ai_prog_27", number = 27, title = "Bounding Box IoU Overlap Calculator",
      category = AiProgramCategory.COMPUTER_VISION, difficulty = AiLevel.INTERMEDIATE,
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      problemDescription = "Read two `[x1, y1, x2, y2]` bounding boxes from stdin and compute Intersection over Union.",
      sourceCode = """ax1, ay1, ax2, ay2 = map(float, input().split())
bx1, by1, bx2, by2 = map(float, input().split())
inter = max(0.0, min(ax2, bx2) - max(ax1, bx1)) * max(0.0, min(ay2, by2) - max(ay1, by1))
union = (ax2 - ax1)*(ay2 - ay1) + (bx2 - bx1)*(by2 - by1) - inter
print(f"IoU={inter / union if union else 0.0:.4f}")""",
      executionInstructions = "Pass two lines of 4 coordinates (`x1 y1 x2 y2`).",
      requiredInput = "Two lines of 4 space-separated box coords", sampleStdin = "0 0 10 10\n5 0 15 10",
      expectedOutput = "IoU=0.3333",
      explanation = "Box `[5..10, 0..10]` area 50 divided by total union area 150 gives exact `0.3333` IoU."
    ),
    AiStructuredProgram(
      id = "ai_prog_28", number = 28, title = "Conv2D Tensor Shape & Param Calculator",
      category = AiProgramCategory.COMPUTER_VISION, difficulty = AiLevel.INTERMEDIATE,
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      problemDescription = "Compute output spatial size and exact parameter budget for a PyTorch/Keras `Conv2d` layer.",
      sourceCode = """h, c_in, c_out, k, s, p = map(int, input().split())
h_out = (h + 2 * p - k) // s + 1
params = (k * k * c_in + 1) * c_out
print(f"Out={h_out}x{h_out}x{c_out}, Params={params}")""",
      executionInstructions = "Pass `H_in C_in C_out Kernel Stride Pad` on stdin.",
      requiredInput = "6 integers: H C_in C_out K S P", sampleStdin = "32 3 16 3 1 1",
      expectedOutput = "Out=32x32x16, Params=448",
      explanation = "Quickly validates architecture layer shapes and weight sizes during CNN design."
    ),

    // 8. EXPLAINABILITY & ETHICS (29-30)
    AiStructuredProgram(
      id = "ai_prog_29", number = 29, title = "Disparate Impact Fairness Auditor",
      category = AiProgramCategory.ETHICS_SAFETY, difficulty = AiLevel.INTERMEDIATE,
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      problemDescription = "Check Group A vs Group B hiring selection rates against the EEOC Four-Fifths (`0.80`) fairness rule.",
      sourceCode = """a_approvals, a_total = 40, 50
b_approvals, b_total = 18, 40
rate_a, rate_b = a_approvals / a_total, b_approvals / b_total
di = rate_b / rate_a
print(f"Rate A={rate_a:.2f}, Rate B={rate_b:.2f} | DI Ratio={di:.3f} -> {'FAIL <0.80' if di < 0.80 else 'PASS'}")""",
      executionInstructions = "Run directly in Python 3.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Rate A=0.80, Rate B=0.45 | DI Ratio=0.562 -> FAIL <0.80",
      explanation = "Surfaces disproportionate adverse impact early in CI/CD model fairness checks."
    ),
    AiStructuredProgram(
      id = "ai_prog_30", number = 30, title = "PII Prompt Sanitizer & Guardrail",
      category = AiProgramCategory.ETHICS_SAFETY, difficulty = AiLevel.INTERMEDIATE,
      requiredLibraries = listOf("Python 3.10+ (`re`)"),
      problemDescription = "Scrub sensitive emails and credit-card numbers automatically before prompts leave application boundaries.",
      sourceCode = """import re
raw = "Contact user@example.com or card 4111-2222-3333-4444 urgently."
clean = re.sub(r'[\w.-]+@[\w.-]+', '[REDACTED_EMAIL]', raw)
clean = re.sub(r'\b\d{4}-\d{4}-\d{4}-\d{4}\b', '[REDACTED_CARD]', clean)
print("Safe Prompt:", clean)""",
      executionInstructions = "Run directly in Python 3.",
      requiredInput = "None", sampleStdin = "",
      expectedOutput = "Safe Prompt: Contact [REDACTED_EMAIL] or card [REDACTED_CARD] urgently.",
      explanation = "Enforces deterministic DLP/PII sanitization ahead of third-party LLM API calls."
    )
  )
}
