package com.example.data

import com.example.model.AiClassificationItem
import com.example.model.AiLesson
import com.example.model.AiLessonInterviewQa
import com.example.model.AiLessonMcq
import com.example.model.AiLevel
import com.example.model.AiLineExplanation
import com.example.model.AiModule
import com.example.model.AiTermItem

object AiLessonsM3M4Data {
  val lessons: List<AiLesson> = listOf(
    // ==================== MODULE 3: MATHEMATICS FOR AI (35-48) ====================
    AiLesson(
      id = "ai_t_035", number = 35, module = AiModule.MODULE_3, level = AiLevel.BEGINNER,
      topicName = "Mathematics Fundamentals",
      introduction = "Every AI prediction, neural weight update, and probability estimate rests on four pillars of applied mathematics.",
      definition = "Mathematics Fundamentals for AI unite Linear Algebra (data representation), Probability & Statistics (uncertainty and inference), Calculus (optimization gradients), and Discrete/Boolean Logic (reasoning).",
      detailedExplanation = "Images, sentences, and tables become vectors and matrices in Linear Algebra. Real-world sensor noise demands Probability and Statistics. Training neural weights uses Calculus derivatives inside Gradient Descent. Logical search, decision rules, and circuit gates rely on Boolean Algebra and Graph Theory.",
      completeConceptInfo = "You do not need pure abstract proofs to build AI—focus on geometric intuition, matrix shapes, probability rules, and chain-rule derivatives.",
      importantTerminology = listOf(
        AiTermItem("Mathematical Model", "Equation `y_hat = f(x; theta)` mapping numeric inputs to predictions."),
        AiTermItem("Vector Space", "Coordinate space where data samples act as points or directional arrows.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Continuous Math", "Linear algebra, multivariable calculus, probability densities."),
        AiClassificationItem("Discrete Math", "Boolean algebra, combinatorics, graph theory.")
      ),
      workingPrinciples = "Encode raw data -> Transform via Linear Algebra -> Measure fit via Statistics/Loss -> Optimize via Calculus.",
      architectureComponents = "Data Tensors (Linear Algebra) -> Likelihood Model (Probability) -> Gradient Engine (Calculus).",
      syntax = """# Weighted linear AI score formula
score = sum(w * x for w, x in zip(weights, features)) + bias""",
      exampleSummary = "Combine dot-product scoring, probability normalization (sigmoid), and threshold logic in one foundational script.",
      workingProgram = """# Combining Linear Math + Probability + Logic in AI
import math

features = [2.0, 1.5]
weights = [0.8, 1.2]
bias = -1.0

z = sum(w * x for w, x in zip(weights, features)) + bias
prob = 1.0 / (1.0 + math.exp(-z))
decision = prob >= 0.5
print(f"Linear score z={z:.2f}, Probability={prob:.4f}, Active={decision}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python math_fundamentals.py` to trace score -> probability -> boolean verdict.",
      sampleInput = "features=[2.0, 1.5], weights=[0.8, 1.2], bias=-1.0",
      sampleStdin = "",
      expectedOutput = "Linear score z=2.40, Probability=0.9168, Active=True",
      lineByLineExplanation = listOf(
        AiLineExplanation("z = sum(w * x ... ) + bias", "Applies Linear Algebra dot product plus bias offset."),
        AiLineExplanation("prob = 1.0 / (1.0 + math.exp(-z))", "Maps unbounded score into `[0, 1]` probability via logistic function."),
        AiLineExplanation("decision = prob >= 0.5", "Applies Boolean decision threshold.")
      ),
      realWorldApplications = listOf("Logistic regression risk models", "Single artificial neuron forward passes"),
      advantages = listOf("Demystifies AI architectures as clear composable math blocks"),
      disadvantages = listOf("Skipping math foundations leads to fragile blind hyperparameter guessing"),
      practicalUseCases = listOf("Debugging exploding neural activations or misaligned tensor shapes"),
      importantNotes = listOf("Check tensor shapes first whenever neural code crashes.", "Logistic sigmoid turns real scores into probabilities smoothly."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Which four math subjects form the core foundation of AI?", "Linear Algebra, Probability & Statistics, Differential Calculus, and Discrete/Boolean Logic."),
        AiLessonInterviewQa("Why does a single neuron rely on both linear algebra and calculus?", "Linear algebra computes `W*x + b` rapidly during inference; calculus computes gradients for weight updates during training.")
      ),
      practiceQuestions = listOf("Test negative features `[-2.0, -1.0]` and inspect probability.", "Compute `1 - prob` for the negative class."),
      mcqs = listOf(
        AiLessonMcq("Which math branch handles multi-dimensional arrays and transformations in AI?", listOf("Linear Algebra", "Euclidean Geometry proofs only", "Roman Numerals", "Trigonometric tables only"), 0, "Linear algebra defines vectors, matrices, dot products, and transformations."),
        AiLessonMcq("Which math branch supplies gradients to train neural networks?", listOf("Differential Calculus", "Number theory primes", "Boolean tables", "Set notation"), 0, "Calculus derivatives guide optimizer weight updates.")
      )
    ),
    AiLesson(
      id = "ai_t_036", number = 36, module = AiModule.MODULE_3, level = AiLevel.BEGINNER,
      topicName = "Linear Algebra",
      introduction = "GPUs achieve their extraordinary AI speed because neural layers and embeddings run almost entirely on Linear Algebra operations.",
      definition = "Linear Algebra is the study of vectors, matrices, tensors, linear transformations, dot products, eigenvalues, and vector spaces used to represent and compute AI data efficiently.",
      detailedExplanation = "Every word embedding in GPT, every pixel patch in Vision Transformers, and every feature row in Scikit-learn is processed as a vector or matrix. Operations like dot product measure semantic similarity; matrix multiplication `Y = XW` projects features into hidden spaces; SVD and eigendecomposition compress redundant dimensions (PCA).",
      completeConceptInfo = "Key concepts: Vector norms, Cosine similarity, Matrix multiplication, Transpose, Determinant, Inverse, Eigenvalues/SVD.",
      importantTerminology = listOf(
        AiTermItem("Dot Product", "Sum of elementwise products measuring alignment between two vectors."),
        AiTermItem("Cosine Similarity", "Normalized dot product measuring directional similarity regardless of vector magnitude.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Vector Transformations", "Scaling, rotating, and projecting embeddings."),
        AiClassificationItem("Matrix Decompositions", "SVD and Eigen-decomposition powering PCA dimensionality reduction.")
      ),
      workingPrinciples = "Cosine(u, v) = (u . v) / (||u|| * ||v||), ranging from -1 (opposite) to +1 (identical direction).",
      architectureComponents = "Input Matrix X -> Linear Projection Matrix W -> Transformed Embedding Space Y.",
      syntax = """# Cosine similarity between two AI embeddings
cos_sim = dot(u, v) / (norm(u) * norm(v))""",
      exampleSummary = "Measure semantic similarity between AI embedding vectors using pure-Python dot product and cosine similarity.",
      workingProgram = """# Linear Algebra: Cosine Similarity for AI Embeddings
import math

def dot(a, b): return sum(x * y for x, y in zip(a, b))
def norm(a): return math.sqrt(sum(x * x for x in a))
def cosine_sim(a, b): return dot(a, b) / (norm(a) * norm(b))

vec_king = [0.90, 0.85, 0.10]
vec_queen = [0.88, 0.86, 0.12]
vec_banana = [0.05, 0.10, 0.95]

print(f"Similarity(king, queen)  = {cosine_sim(vec_king, vec_queen):.4f}")
print(f"Similarity(king, banana) = {cosine_sim(vec_king, vec_banana):.4f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python linear_algebra.py` to compare embedding alignment.",
      sampleInput = "3D word embedding vectors",
      sampleStdin = "",
      expectedOutput = """Similarity(king, queen)  = 0.9997
Similarity(king, banana) = 0.2194""",
      lineByLineExplanation = listOf(
        AiLineExplanation("dot(a, b)", "Computes inner product measuring shared directional magnitude."),
        AiLineExplanation("norm(a)", "Computes L2 Euclidean vector length."),
        AiLineExplanation("cosine_sim(a, b)", "Normalizes dot product into [-1, 1] semantic similarity score.")
      ),
      realWorldApplications = listOf("RAG semantic document search", "Attention Q * K^T similarity in Transformers", "Face recognition matching"),
      advantages = listOf("Maps abstract meaning (words/images) directly onto fast vector arithmetic"),
      disadvantages = listOf("High-dimensional curse of dimensionality weakens naive Euclidean distances"),
      practicalUseCases = listOf("Ranking nearest embeddings in vector search"),
      importantNotes = listOf("Cosine similarity ignores document length, making it ideal for comparing short queries to long paragraphs.", "In Transformer Attention, `Q @ K.T` is literally batched dot products!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do RAG search systems prefer Cosine Similarity over Euclidean Distance for text embeddings?", "Cosine focuses on semantic angle/topic alignment while normalizing away length differences across sentences."),
        AiLessonInterviewQa("What geometric meaning does a dot product have?", "It equals `||a|| * ||b|| * cos(theta)`, peaking when two vectors point in the exact same direction.")
      ),
      practiceQuestions = listOf("Compute L1 (Manhattan) norm alongside L2 norm.", "Verify cosine similarity of two orthogonal vectors like `[1, 0]` and `[0, 1]`."),
      mcqs = listOf(
        AiLessonMcq("What cosine similarity indicates two embedding vectors point in the exact same direction?", listOf("0.0", "-1.0", "+1.0", "0.5"), 2, "cos(0 degrees) = +1.0 indicates identical direction."),
        AiLessonMcq("Why is Linear Algebra critical to Transformer Attention?", listOf("Attention matches Queries and Keys via matrix dot products", "It renders PNG icons", "It parses JSON", "It manages disk permissions"), 0, "Self-attention computes scaled dot products `Q @ K.T`.")
      )
    ),
    AiLesson(
      id = "ai_t_037", number = 37, module = AiModule.MODULE_3, level = AiLevel.BEGINNER,
      topicName = "Scalars and Vectors",
      introduction = "Data enters AI systems in structured numerical containers starting from rank-0 Scalars and rank-1 Vectors.",
      definition = "A Scalar is a single numeric magnitude (rank-0 tensor), whereas a Vector is an ordered 1D array of numbers representing a feature record, embedding point, or direction in n-dimensional space (rank-1 tensor).",
      detailedExplanation = "A learning rate (`0.001`), temperature (`36.6`), or loss value (`0.14`) is a Scalar. A house's `[area_sqft, bedrooms, age_years]` or a token's 768-float embedding is a Vector. Key vector norms include L1 (Manhattan sum of absolute values) used in sparsity/Lasso, and L2 (Euclidean length) used in Ridge regularization and unit normalization.",
      completeConceptInfo = "Tensor Rank Ladder: Rank 0 = Scalar, Rank 1 = Vector, Rank 2 = Matrix, Rank 3+ = High-order Tensor.",
      importantTerminology = listOf(
        AiTermItem("Unit Vector", "Vector scaled by its L2 norm so its length equals exactly `1.0`."),
        AiTermItem("L1 / L2 Norm", "Standard ways to measure vector size (`sum(|x|)` vs `sqrt(sum(x^2))`).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Dense Vector", "Mostly non-zero floats (e.g., neural embeddings)."),
        AiClassificationItem("Sparse Vector", "Mostly zeros (e.g., one-hot or Bag-of-Words vectors).")
      ),
      workingPrinciples = "Vector addition `u + v` translates state; Scalar multiplication `c * v` stretches or flips magnitude.",
      architectureComponents = "Raw Record -> Feature Vector x in R^d -> Normalized Unit Vector.",
      syntax = """# Normalizing a feature vector to unit L2 length
unit_v = [x / l2_norm for x in v]""",
      exampleSummary = "Compute L1 norm, L2 norm, scalar scaling, and unit vector normalization cleanly in Python.",
      workingProgram = """# Scalars, Vectors, Norms, and Unit Normalization
import math

scalar_lr = 0.5
vec = [3.0, -4.0]

l1_norm = sum(abs(x) for x in vec)
l2_norm = math.sqrt(sum(x * x for x in vec))
scaled = [scalar_lr * x for x in vec]
unit_vec = [round(x / l2_norm, 4) for x in vec]

print(f"Vector={vec}, L1={l1_norm}, L2={l2_norm:.2f}")
print(f"Scaled by {scalar_lr}: {scaled}")
print(f"Unit Normalized: {unit_vec}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python scalars_vectors.py` to inspect vector norms and normalization.",
      sampleInput = "scalar=0.5, vector=[3.0, -4.0]",
      sampleStdin = "",
      expectedOutput = """Vector=[3.0, -4.0], L1=7.0, L2=5.00
Scaled by 0.5: [1.5, -2.0]
Unit Normalized: [0.6, -0.8]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("l1_norm = sum(abs(x) ...)", "Computes Manhattan distance from origin."),
        AiLineExplanation("l2_norm = math.sqrt(sum(x*x ...))", "Computes standard Pythagorean vector length (3-4-5 triangle -> 5.0)."),
        AiLineExplanation("x / l2_norm", "Produces unit vector whose L2 norm equals 1.0.")
      ),
      realWorldApplications = listOf("L2 normalizing sentence embeddings before vector DB indexing", "Feature weight regularization"),
      advantages = listOf("Vectorization enables parallel SIMD/GPU math over thousands of dimensions"),
      disadvantages = listOf("Dense 4096-D vectors consume substantial RAM when storing millions of records"),
      practicalUseCases = listOf("Normalizing user embeddings cleanly"),
      importantNotes = listOf("If a vector equals `[0, 0]`, guard against division by zero during unit normalization.", "L1 regularization encourages zero weights (sparsity); L2 shrinks weights smoothly."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Differentiate L1 norm and L2 norm.", "L1 sums absolute values `sum(|x_i|)` promoting sparse weights; L2 takes `sqrt(sum(x_i^2))` measuring shortest straight-line length."),
        AiLessonInterviewQa("Why normalize embeddings to unit vectors?", "When vectors have length 1, dot product equals cosine similarity directly, speeding up retrieval.")
      ),
      practiceQuestions = listOf("Compute dot product between `unit_vec` and itself to verify `1.0`.", "Handle all-zero vector safely."),
      mcqs = listOf(
        AiLessonMcq("What is the L2 norm of vector `[3, 4]`?", listOf("7", "5", "12", "1"), 1, "sqrt(3^2 + 4^2) = sqrt(25) = 5."),
        AiLessonMcq("A single learning rate float like `0.001` is mathematically a:", listOf("Matrix", "Scalar", "3D Tensor", "Graph"), 1, "A scalar is a single rank-0 number.")
      )
    ),
    AiLesson(
      id = "ai_t_038", number = 38, module = AiModule.MODULE_3, level = AiLevel.BEGINNER,
      topicName = "Matrices",
      introduction = "Datasets of N samples with D features and neural network weight layers are stored and multiplied as 2D grids called Matrices.",
      definition = "A Matrix is a 2-dimensional rectangular array of numbers arranged in `m` rows and `n` columns, written as an `m x n` rank-2 tensor.",
      detailedExplanation = "In AI pipelines, rows typically denote observations (training examples or tokens) and columns denote features or latent channels. Special matrices appear everywhere: Identity Matrix `I` (diagonal ones preserving any vector), Diagonal Matrix (scaling axes independently), Symmetric Matrix (covariance matrices `A = A^T`), and Orthogonal Matrix (rotations preserving length).",
      completeConceptInfo = "Matrix Transpose `A^T` swaps rows and columns, converting `(m x n)` into `(n x m)` so inner dimensions align cleanly for multiplication.",
      importantTerminology = listOf(
        AiTermItem("Shape `(m, n)`", "Row count `m` followed by column count `n`."),
        AiTermItem("Identity Matrix `I`", "Square matrix with `1` on main diagonal and `0` elsewhere (`A @ I = A`).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Square & Identity Matrices", "Same row and column count (`n x n`), used in covariance & skip connections."),
        AiClassificationItem("Rectangular Feature/Weight Matrices", "Map `d_in` inputs to `d_out` neural activations.")
      ),
      workingPrinciples = "Element `(i, j)` of transpose `A^T` equals `A[j][i]`.",
      architectureComponents = "Batch Input `(N, D_in)` x Weight Matrix `(D_in, D_out)` -> Output `(N, D_out)`.",
      syntax = """# Transpose a matrix via zip(*M)
transposed = [list(col) for col in zip(*matrix)]""",
      exampleSummary = "Construct a batch feature matrix, compute its transpose, and inspect shapes & diagonal elements.",
      workingProgram = """# Matrices: Shape Inspection, Identity & Transpose
X = [
    [1.0, 2.0, 3.0],   # Sample 1
    [4.0, 5.0, 6.0]    # Sample 2
]

rows, cols = len(X), len(X[0])
X_T = [list(col) for col in zip(*X)]
identity_3 = [[1 if i == j else 0 for j in range(3)] for i in range(3)]

print(f"Matrix X shape: ({rows}, {cols})")
print(f"Transpose X^T shape: ({len(X_T)}, {len(X_T[0])}) -> {X_T}")
print(f"3x3 Identity: {identity_3}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python matrices.py` to inspect shape transposition and identity creation.",
      sampleInput = "2x3 matrix X",
      sampleStdin = "",
      expectedOutput = """Matrix X shape: (2, 3)
Transpose X^T shape: (3, 2) -> [[1.0, 4.0], [2.0, 5.0], [3.0, 6.0]]
3x3 Identity: [[1, 0, 0], [0, 1, 0], [0, 0, 1]]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("len(X), len(X[0])", "Reads `(rows, cols)` dimensions matching NumPy `.shape`."),
        AiLineExplanation("[list(col) for col in zip(*X)]", "Transposes rows and columns concisely in Python.")
      ),
      realWorldApplications = listOf("Tabular dataset batches", "Linear layer parameter weights", "Image correlation matrices"),
      advantages = listOf("Batches thousands of training predictions into single vectorized operations"),
      disadvantages = listOf("Mismatched inner shapes throw the most frequent Deep Learning runtime errors"),
      practicalUseCases = listOf("Reshaping input batches cleanly before dense layers"),
      importantNotes = listOf("Rows = Samples, Columns = Features is the standard ML table convention.", "`(A^T)^T = A` and `(AB)^T = B^T A^T`."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What is the transpose of a `(4, 7)` matrix?", "A `(7, 4)` matrix obtained by flipping rows into columns."),
        AiLessonInterviewQa("What role does the Identity matrix play in Residual Networks (ResNet)?", "Skip connections effectively add an identity pass `x + F(x)` so gradients flow cleanly through deep layers.")
      ),
      practiceQuestions = listOf("Check if a given square matrix is symmetric (`M == M^T`).", "Extract main diagonal elements cleanly."),
      mcqs = listOf(
        AiLessonMcq("If matrix A has shape `(5, 3)`, what is the shape of `A^T`?", listOf("(5, 3)", "(3, 5)", "(8, 1)", "(15, 1)"), 1, "Transposing swaps row and column counts."),
        AiLessonMcq("What characterizes an Identity matrix `I`?", listOf("All zeros", "1s on the main diagonal and 0s everywhere else", "All negative integers", "Must have 2 rows and 3 cols"), 1, "Identity matrices are square with diagonal 1s.")
      )
    ),
    AiLesson(
      id = "ai_t_039", number = 39, module = AiModule.MODULE_3, level = AiLevel.BEGINNER,
      topicName = "Matrix Operations",
      introduction = "A neural network layer forward pass is literally Matrix Multiplication plus vector bias broadcasting.",
      definition = "Matrix Operations encompass elementwise addition/Hadamard product, scalar multiplication, Matrix Multiplication (`A @ B`), Inversion (`A^-1`), and Determinant calculation.",
      detailedExplanation = "Matrix Multiplication `(m x k) @ (k x n)` requires matching inner dimensions `k` and produces `(m x n)` outputs—Crucially, `A @ B != B @ A` in general! Elementwise Hadamard product `A * B` (used in LSTM gates and attention masks) keeps exact matching shapes instead.",
      completeConceptInfo = "Distinguish `A @ B` (matrix product linking inputs to neurons) from `A * B` (elementwise gating mask).",
      importantTerminology = listOf(
        AiTermItem("Inner Dimension Rule", "To multiply `(m x k)` by `(p x n)`, `k` MUST equal `p`."),
        AiTermItem("Hadamard Product", "Element-by-element multiplication of equal-sized matrices (`*` in NumPy).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Matrix Multiplication (`@`)", "Computes row-by-column dot products powering neural transformations."),
        AiClassificationItem("Elementwise Ops (`+`, `*`)", "Apply residuals, biases, dropouts, and gating masks.")
      ),
      workingPrinciples = "`C[i][j] = sum_{t=0}^{k-1} A[i][t] * B[t][j]`.",
      architectureComponents = "Input Batch `(B, D_in)` @ Weight `(D_in, D_out)` + Bias `(D_out)` -> Activations `(B, D_out)`.",
      syntax = """# Matrix multiplication in Python/NumPy
C = [[sum(A[i][t] * B[t][j] for t in range(len(B))) for j in range(len(B[0]))] for i in range(len(A))]""",
      exampleSummary = "Implement pure-Python Matrix Multiplication simulating a dense neural linear layer on a batch of 2 inputs.",
      workingProgram = """# Pure-Python Matrix Multiplication: Batch (2x3) @ Weights (3x2)
def matmul(A, B):
    if len(A[0]) != len(B):
        raise ValueError("Inner dimensions must match!")
    return [
        [sum(A[i][k] * B[k][j] for k in range(len(B))) for j in range(len(B[0]))]
        for i in range(len(A))
    ]

X = [[1, 2, 0], [0, 1, 3]]           # 2 samples, 3 features
W = [[1, 0], [2, -1], [0, 4]]         # 3 inputs -> 2 outputs
Y = matmul(X, W)
print(f"Input (2x3) @ Weights (3x2) -> Output ({len(Y)}x{len(Y[0])}): {Y}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python matrix_ops.py` to compute the neural linear layer batch output.",
      sampleInput = "X(2x3) and W(3x2)",
      sampleStdin = "",
      expectedOutput = "Input (2x3) @ Weights (3x2) -> Output (2x2): [[5, -2], [2, 11]]",
      lineByLineExplanation = listOf(
        AiLineExplanation("if len(A[0]) != len(B):", "Enforces compatible inner dimension `k` before multiplying."),
        AiLineExplanation("sum(A[i][k] * B[k][j] ...)", "Computes dot product of row i of X with column j of W.")
      ),
      realWorldApplications = listOf("All linear/dense layers in PyTorch & TensorFlow", "GPU tensor-core parallel GEMM kernels"),
      advantages = listOf("Processes entire training batches in one vectorized hardware instruction"),
      disadvantages = listOf("Naive triple loop is O(n^3); production uses BLAS/CUDA kernels via NumPy/PyTorch"),
      practicalUseCases = listOf("Debugging `mat1 and mat2 shapes cannot be multiplied` runtime bugs"),
      importantNotes = listOf("Never multiply matrices without checking inner shapes `(m, k) @ (k, n) -> (m, n)`.", "Matrix multiplication is associative `(AB)C = A(BC)` but NOT commutative (`AB != BA`)."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Can you multiply a `(4, 3)` matrix by a `(4, 2)` matrix?", "No, unless transposed first: `(4, 3)` requires second matrix rows = `3`. Using `A.T @ B` gives `(3, 4) @ (4, 2) -> (3, 2)`."),
        AiLessonInterviewQa("What is the difference between `@` and `*` in NumPy/PyTorch?", "`@` performs matrix multiplication (`matmul`); `*` performs elementwise Hadamard multiplication with broadcasting.")
      ),
      practiceQuestions = listOf("Add a bias vector `[1, -1]` to every row of `Y`.", "Implement elementwise Hadamard product of two `2x2` matrices."),
      mcqs = listOf(
        AiLessonMcq("Multiplying a `(10, 64)` batch by a `(64, 128)` weight matrix yields what shape?", listOf("(64, 64)", "(10, 128)", "(128, 10)", "Invalid shapes"), 1, "Outer dimensions remain: `(10, 64) @ (64, 128) -> (10, 128)`."),
        AiLessonMcq("Is matrix multiplication commutative (`A @ B == B @ A`)?", listOf("Always True", "Generally False (order matters)", "True only for prime numbers", "True for strings"), 1, "Order changes dimensions and products: `A @ B != B @ A` generally.")
      )
    ),
    AiLesson(
      id = "ai_t_040", number = 40, module = AiModule.MODULE_3, level = AiLevel.BEGINNER,
      topicName = "Probability Theory",
      introduction = "Because real-world sensors are noisy and future outcomes uncertain, AI expresses belief and confidence numerically through Probability.",
      definition = "Probability Theory quantifies uncertainty between `0.0` (impossible) and `1.0` (certain), providing Conditional Probability and Bayes' Theorem to update beliefs when new evidence arrives.",
      detailedExplanation = "Joint probability `P(A, B)` tracks events co-occurring; Conditional probability `P(A | B)` narrows sample space given evidence `B`. Bayes' Theorem `P(H | E) = P(E | H) * P(H) / P(E)` powers spam filters (Naive Bayes), medical diagnostics, and Kalman robotic localization by combining prior probability with likelihood of new observations.",
      completeConceptInfo = "Sum rule: probabilities across exhaustive mutually exclusive outcomes always sum to `1.0` (Softmax enforces this for neural classifiers).",
      importantTerminology = listOf(
        AiTermItem("Prior `P(H)`", "Initial probability belief before inspecting new evidence."),
        AiTermItem("Posterior `P(H|E)`", "Updated belief after incorporating observed evidence `E` via Bayes' rule.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Discrete Distributions", "Bernoulli (coin flip), Categorical (multi-class classification)."),
        AiClassificationItem("Continuous Distributions", "Gaussian (Normal bell curve), Uniform.")
      ),
      workingPrinciples = "Bayes' Update: Posterior = (Likelihood * Prior) / Evidence.",
      architectureComponents = "Prior Belief + Observed Likelihood -> Bayes Updater -> Calibrated Posterior.",
      syntax = """# Bayes Theorem formula
posterior = (likelihood * prior) / ((likelihood * prior) + (false_pos * (1 - prior)))""",
      exampleSummary = "Calculate true disease probability after a positive test using Bayes' Theorem in Python.",
      workingProgram = """# Bayes' Theorem Medical Screening Calculator
prior_disease = 0.01          # 1% base prevalence
sensitivity = 0.95            # P(+test | disease)
false_positive_rate = 0.05    # P(+test | healthy)

evidence_pos = (sensitivity * prior_disease) + (false_positive_rate * (1 - prior_disease))
posterior = (sensitivity * prior_disease) / evidence_pos

print(f"Prior disease rate:     {prior_disease*100:.1f}%")
print(f"P(Positive Test):       {evidence_pos*100:.2f}%")
print(f"Posterior P(Disease|+): {posterior*100:.2f}% (counterintuitive base-rate effect!)")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python probability_bayes.py` to observe base-rate posterior calculation.",
      sampleInput = "Prior=1%, Sensitivity=95%, False Positive=5%",
      sampleStdin = "",
      expectedOutput = """Prior disease rate:     1.0%
P(Positive Test):       5.90%
Posterior P(Disease|+): 16.10% (counterintuitive base-rate effect!)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("evidence_pos = ...", "Applies law of total probability across sick and healthy populations."),
        AiLineExplanation("posterior = (sensitivity * prior_disease) / evidence_pos", "Applies Bayes' Theorem cleanly.")
      ),
      realWorldApplications = listOf("Naive Bayes email spam filters", "Bayesian robot SLAM localization", "Rare-event medical/fraud screening"),
      advantages = listOf("Principled mathematical framework preventing false-alarm panic on rare classes"),
      disadvantages = listOf("Exact Bayes inference across huge networks can be intractable without approximations"),
      practicalUseCases = listOf("Evaluating classifier precision on imbalanced datasets"),
      importantNotes = listOf("Base-rate neglect explains why 95%-accurate tests on 1% rare fraud still produce mostly false alarms unless confirmed.", "Independence assumption `P(A,B)=P(A)P(B)` fails on correlated events."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("State Bayes' Theorem and define each term.", "`P(A|B) = P(B|A)*P(A) / P(B)`: Posterior equals Likelihood times Prior divided by Evidence."),
        AiLessonInterviewQa("Why do probabilities of rare fraud events surprise naive accuracy metrics?", "With 0.5% fraud rate, false positives from the 99.5% normal traffic outweigh true hits unless precision is high.")
      ),
      practiceQuestions = listOf("Re-run with `prior_disease = 0.20` and compare posterior.", "Check how lowering `false_positive_rate` to `0.005` boosts posterior."),
      mcqs = listOf(
        AiLessonMcq("In Bayes' Theorem, what is `P(H)` before observing evidence?", listOf("Posterior", "Prior", "Likelihood", "Residual"), 1, "`P(H)` is the prior probability before evidence is observed."),
        AiLessonMcq("Mutually exclusive exhaustive outcome probabilities must always sum to:", listOf("0.0", "0.5", "1.0", "100.0 (as probabilities)"), 2, "Total probability across all possible mutually exclusive events equals 1.0.")
      )
    ),
    AiLesson(
      id = "ai_t_041", number = 41, module = AiModule.MODULE_3, level = AiLevel.BEGINNER,
      topicName = "Statistics",
      introduction = "Statistics lets AI engineers explore dataset distributions, detect anomalies, compare model variants reliably, and guard against misleading coincidences.",
      definition = "Statistics is the science of collecting, summarizing, visualizing, and drawing reliable inferences from empirical sample data—covering both Descriptive Statistics and Inferential Statistics.",
      detailedExplanation = "Before feeding columns into models, Descriptive Statistics summarizes center, spread, and skew so missing spikes or corrupted outliers don't ruin training. Inferential Statistics uses confidence intervals, p-values, and A/B hypothesis tests to confirm whether Model B genuinely outperformed Model A or got lucky on a small test slice.",
      completeConceptInfo = "Key check: Descriptive stats inspect raw distributions; Inferential stats validate model differences statistically.",
      importantTerminology = listOf(
        AiTermItem("Population vs Sample", "Entire universe of records vs the observed subset collected for training/testing."),
        AiTermItem("Hypothesis Test / A-B Test", "Statistical check deciding whether an observed accuracy gain exceeds random chance.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Descriptive Statistics", "Summaries like percentiles, min/max, mean, variance, skewness."),
        AiClassificationItem("Inferential Statistics", "Confidence intervals, hypothesis testing, regression inference.")
      ),
      workingPrinciples = "Compare sample summary metrics against sampling variance to separate signal from noise.",
      architectureComponents = "Raw Sample -> Summary Percentiles & Outlier Scan -> Clean Dataset -> A/B Validation.",
      syntax = """# Summary quantiles helper
sorted_vals = sorted(data)
q50 = sorted_vals[len(sorted_vals) // 2]""",
      exampleSummary = "Build an automated dataset statistical summary inspector (min, max, range, quartiles, IQR outliers).",
      workingProgram = """# Descriptive Statistics & Outlier Inspector for AI Datasets
values = sorted([12, 15, 14, 16, 15, 18, 17, 99])  # 99 is extreme outlier
n = len(values)
q1 = values[n // 4]
median = (values[n // 2 - 1] + values[n // 2]) / 2 if n % 2 == 0 else values[n // 2]
q3 = values[(3 * n) // 4]
iqr = q3 - q1
upper_fence = q3 + 1.5 * iqr
outliers = [v for v in values if v > upper_fence]

print(f"Sorted={values}")
print(f"Q1={q1}, Median={median}, Q3={q3}, IQR={iqr}, UpperFence={upper_fence}")
print(f"Detected Outliers: {outliers}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python statistics_ai.py` to detect outliers via IQR.",
      sampleInput = "values = [12, 15, 14, 16, 15, 18, 17, 99]",
      sampleStdin = "",
      expectedOutput = """Sorted=[12, 14, 15, 15, 16, 17, 18, 99]
Q1=15, Median=15.5, Q3=18, IQR=3, UpperFence=22.5
Detected Outliers: [99]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("iqr = q3 - q1", "Measures middle 50% spread immune to extreme spikes."),
        AiLineExplanation("upper_fence = q3 + 1.5 * iqr", "Standard Tukey outlier boundary flagging `99`.")
      ),
      realWorldApplications = listOf("Exploratory Data Analysis before ML modeling", "Online recommender A/B experiment verification"),
      advantages = listOf("Prevents garbage-in outliers from biasing regression slopes"),
      disadvantages = listOf("Large sample sizes can make tiny meaningless gains look 'statistically significant'"),
      practicalUseCases = listOf("Automated feature quality pipelines before training"),
      importantNotes = listOf("Always inspect dataset histograms and quantiles before calling `.fit()`.", "Check practical business impact alongside p-values."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Differentiate Descriptive and Inferential Statistics.", "Descriptive summarizes observed data properties; Inferential generalizes conclusions and uncertainty intervals from a sample to a broader population."),
        AiLessonInterviewQa("Why use IQR to detect outliers instead of mean + std alone?", "Extreme outliers inflate mean and standard deviation themselves, hiding mild anomalies, whereas IQR relies on robust quartiles.")
      ),
      practiceQuestions = listOf("Add `lower_fence = q1 - 1.5 * iqr` check.", "Calculate percentage of records flagged as outliers."),
      mcqs = listOf(
        AiLessonMcq("What does Interquartile Range (IQR) equal?", listOf("Max - Min", "Q3 - Q1", "Mean / Median", "Standard Deviation squared"), 1, "IQR = Q3 - Q1 measures the middle 50% spread."),
        AiLessonMcq("Which branch tests whether Model B beats Model A reliably beyond random luck?", listOf("Inferential Statistics", "Image Cropping", "HTML Markup", "Lexical Parsing"), 0, "Inferential statistics governs hypothesis tests and confidence intervals.")
      )
    ),
    AiLesson(
      id = "ai_t_042", number = 42, module = AiModule.MODULE_3, level = AiLevel.BEGINNER,
      topicName = "Mean, Median and Mode",
      introduction = "Knowing which single 'average' summarizes your column correctly prevents silent bugs during missing-value imputation and KPI reporting.",
      definition = "Mean (arithmetic average), Median (exact middle sorted value), and Mode (most frequent value) are the three primary measures of central tendency in data analysis and AI preprocessing.",
      detailedExplanation = "The Mean uses every value and minimizes squared error, making it ideal for symmetric Gaussian distributions—but a single billionaire skews mean income wildly! The Median resists outliers cleanly, making it preferred for skewed home prices, latency, and salaries. The Mode handles categorical columns like city names or blood types where arithmetic fails.",
      completeConceptInfo = "Missing-value imputation guide: Symmetric numeric -> Mean; Skewed numeric -> Median; Categorical strings -> Mode.",
      importantTerminology = listOf(
        AiTermItem("Skewed Distribution", "Asymmetric data with long tails where Mean pulls away from Median."),
        AiTermItem("Imputation", "Replacing missing `NaN/None` entries with summary statistics before training.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Numeric Averages", "Mean (sensitive to outliers) vs Median (outlier-robust)."),
        AiClassificationItem("Categorical Average", "Mode (highest-frequency discrete category).")
      ),
      workingPrinciples = "Mean = sum(x)/n; Median = middle element(s) of sorted(x); Mode = argmax count(x).",
      architectureComponents = "Raw Column (with None/NaN) -> Central Tendency Selector -> Imputed Clean Vector.",
      syntax = """# Built-in statistics module support
import statistics
m, med, mod = statistics.mean(nums), statistics.median(nums), statistics.mode(cats)""",
      exampleSummary = "Compare Mean vs Median on skewed salary data and apply Mode imputation to missing categories.",
      workingProgram = """# Mean, Median, Mode for AI Data Imputation
import statistics

salaries_k = [45, 50, 52, 55, 58, 60, 480]  # 480k outlier
cities = ["BLR", "HYD", "BLR", "PUN", "BLR"]

mean_sal = statistics.mean(salaries_k)
median_sal = statistics.median(salaries_k)
mode_city = statistics.mode(cities)

print(f"Salaries (k): {salaries_k}")
print(f"Mean={mean_sal:.1f}k (skewed by outlier!) vs Median={median_sal:.1f}k (robust)")
print(f"Mode city for categorical imputation: {mode_city}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`statistics`)"),
      executionInstructions = "Run `python central_tendency.py` to see why Median beats Mean on skewed numbers.",
      sampleInput = "salaries_k with 480k outlier + cities list",
      sampleStdin = "",
      expectedOutput = """Salaries (k): [45, 50, 52, 55, 58, 60, 480]
Mean=114.3k (skewed by outlier!) vs Median=55.0k (robust)
Mode city for categorical imputation: BLR""",
      lineByLineExplanation = listOf(
        AiLineExplanation("statistics.mean(salaries_k)", "Distorted up to 114.3k because of one executive salary."),
        AiLineExplanation("statistics.median(salaries_k)", "Remains stable at 55.0k reflecting typical employees."),
        AiLineExplanation("statistics.mode(cities)", "Finds most frequent city label for categorical imputation.")
      ),
      realWorldApplications = listOf("Missing feature imputation in Scikit-learn (`SimpleImputer`)", "Monitoring p50 median API latency instead of skewed averages"),
      advantages = listOf("Zero-cost preprocessing rules for clean feature matrices"),
      disadvantages = listOf("Blindly imputing training+test together causes data leakage—compute stats on train split only!"),
      practicalUseCases = listOf("Handling `None` values safely in Pandas/NumPy"),
      importantNotes = listOf("ALWAYS fit Mean/Median/Mode strictly on `X_train`, then reuse those values on `X_test`.", "For bimodal data, check distributions visually rather than relying on one number."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("When do you impute missing values with Median instead of Mean?", "When numeric columns contain heavy skewness or extreme outliers (like income, house prices, or server latencies)."),
        AiLessonInterviewQa("Which central tendency measure works on categorical strings like country codes?", "Mode (the most frequently occurring category) or an explicit `'Unknown'` token.")
      ),
      practiceQuestions = listOf("Replace `None` values inside `[10, None, 12, 14, 100]` using median.", "Handle ties with `statistics.multimode`."),
      mcqs = listOf(
        AiLessonMcq("Which average is most resistant to extreme outlier values?", listOf("Mean", "Median", "Sum", "Range"), 1, "Median depends only on middle rank position, ignoring extreme tail magnitude."),
        AiLessonMcq("Which statistic imputes missing values in a categorical 'City' column?", listOf("Variance", "Standard Deviation", "Mode", "Derivative"), 2, "Mode picks the most common category label.")
      )
    ),
    AiLesson(
      id = "ai_t_043", number = 43, module = AiModule.MODULE_3, level = AiLevel.BEGINNER,
      topicName = "Variance and Standard Deviation",
      introduction = "Two datasets can share an identical mean while behaving completely differently—one rock-steady, the other wildly unpredictable.",
      definition = "Variance measures the average squared deviation from the mean, and Standard Deviation is its square root—expressing typical spread in the original feature units.",
      detailedExplanation = "In Machine Learning, Standard Deviation powers Z-score Standardization `(x - mean) / std` so features on different scales (age vs income) stabilize gradient descent. Meanwhile, Model Variance diagnoses overfitting: a high-variance model changes predictions wildly across slightly different training subsets.",
      completeConceptInfo = "Variance = `(1/N) * sum((x_i - mu)^2)`; Std = `sqrt(Variance)`. (Sample variance divides by `N - 1` Bessel correction).",
      importantTerminology = listOf(
        AiTermItem("Z-Score", "`(x - mu) / sigma`, counting how many standard deviations a value sits from the mean."),
        AiTermItem("Zero-Variance Feature", "Constant column carrying zero predictive information (safe to drop).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Population Variance (`ddof=0`)", "Divides by `N` across complete sets or ML standardization."),
        AiClassificationItem("Sample Variance (`ddof=1`)", "Divides by `N - 1` when estimating unseen population variance from a sample.")
      ),
      workingPrinciples = "High variance -> widely scattered points; Low variance -> tightly clustered points around the mean.",
      architectureComponents = "Feature Vector -> Fit (mu, sigma) on Train -> Transform `(x - mu) / sigma`.",
      syntax = """# Z-score feature standardization
z = (x - mu) / sigma""",
      exampleSummary = "Compute Variance, Standard Deviation, and Z-score standardization from scratch in Python.",
      workingProgram = """# Variance, Standard Deviation & Z-Score Standardization
import math

data = [10.0, 12.0, 14.0, 16.0, 18.0]
mu = sum(data) / len(data)
variance = sum((x - mu) ** 2 for x in data) / len(data)
std_dev = math.sqrt(variance)
z_scores = [round((x - mu) / std_dev, 2) for x in data]

print(f"Mean={mu:.2f}, Variance={variance:.2f}, StdDev={std_dev:.2f}")
print(f"Z-scores: {z_scores}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python variance_std.py` to compute spread and standardized Z-scores.",
      sampleInput = "[10.0, 12.0, 14.0, 16.0, 18.0]",
      sampleStdin = "",
      expectedOutput = """Mean=14.00, Variance=8.00, StdDev=2.83
Z-scores: [-1.41, -0.71, 0.0, 0.71, 1.41]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("variance = sum((x - mu) ** 2 ...) / len(data)", "Averages squared deviations so positive and negative gaps don't cancel."),
        AiLineExplanation("std_dev = math.sqrt(variance)", "Returns spread back to original units."),
        AiLineExplanation("(x - mu) / std_dev", "Centers data to mean 0 and unit standard deviation.")
      ),
      realWorldApplications = listOf("`StandardScaler` preprocessing before SVM, KNN, PCA, and Neural Nets", "Anomaly flagging when `|z| > 3`"),
      advantages = listOf("Standardization accelerates gradient descent convergence dramatically"),
      disadvantages = listOf("Sensitive to extreme outliers just like the Mean"),
      practicalUseCases = listOf("Scaling heterogeneous features cleanly before training"),
      importantNotes = listOf("If `std_dev == 0`, the column is constant—skip division and drop the feature!", "Remember `Z`-standardization centers mean at 0 with std 1."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why take the square root of Variance to report Standard Deviation?", "Variance has squared units (like dollars squared); Standard Deviation brings spread back to intuitive original units."),
        AiLessonInterviewQa("Why do SVM, KNN, and Neural Nets perform much better after Z-score standardization?", "Unscaled large features distort distance calculations and create elongated loss valleys slowing gradient descent.")
      ),
      practiceQuestions = listOf("Compute sample standard deviation dividing by `len(data) - 1`.", "Flag any Z-score whose absolute value exceeds 1.0."),
      mcqs = listOf(
        AiLessonMcq("If dataset Variance equals `16.0`, what is its Standard Deviation?", listOf("256.0", "8.0", "4.0", "2.0"), 2, "Standard Deviation is sqrt(16.0) = 4.0."),
        AiLessonMcq("What mean and std does a Z-score standardized column have?", listOf("Mean=1, Std=0", "Mean=0, Std=1", "Mean=100, Std=10", "Undefined"), 1, "Z-standardization shifts mean to 0 and scales std to 1.")
      )
    ),
    AiLesson(
      id = "ai_t_044", number = 44, module = AiModule.MODULE_3, level = AiLevel.BEGINNER,
      topicName = "Calculus Fundamentals",
      introduction = "Linear Algebra runs AI models forward; Calculus teaches AI models how to learn backward by measuring how tiny weight tweaks alter total error.",
      definition = "Calculus Fundamentals for AI focus on Differential Calculus—rates of change (derivatives), partial derivatives across multiple variables, gradients, and the Chain Rule driving neural Backpropagation.",
      detailedExplanation = "Training an AI model is minimizing a hilly Loss landscape `L(w1, w2, ...)` over millions of weights. Calculus tells us the exact local slope along each axis (`dL/dw_i`). Even when functions chain ten layers deep—`L(sigma(W2 * relu(W1 * x)))`—the Chain Rule decomposes total sensitivity cleanly layer by layer backward.",
      completeConceptInfo = "Key intuition: Positive slope means increasing `w` increases error -> step DOWN (decrease `w`). Negative slope -> step UP (increase `w`).",
      importantTerminology = listOf(
        AiTermItem("Partial Derivative", "Rate of change of multi-variable loss with respect to ONE weight while holding others fixed."),
        AiTermItem("Chain Rule", "`dL/dx = (dL/dy) * (dy/dx)`, multiplying local derivatives backward through layered computations.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Single-Variable Calculus", "Slopes on 1D curves `f'(x)`."),
        AiClassificationItem("Multivariable Vector Calculus", "Gradient vectors `nabla L` and Jacobians across neural layers.")
      ),
      workingPrinciples = "Numerical sensitivity check: `df/dx ~ (f(x + h) - f(x - h)) / (2h)` validates analytical autograd engines.",
      architectureComponents = "Forward Computation Graph -> Local Derivative Operators -> Chain-Rule Backward Accumulator.",
      syntax = """# Numerical central-difference slope check
approx_grad = (f(x + 1e-5) - f(x - 1e-5)) / (2e-5)""",
      exampleSummary = "Verify exact analytical calculus derivative against finite-difference approximation on a loss curve.",
      workingProgram = """# Calculus Fundamentals: Exact Derivative vs Finite-Difference Verification
def loss_fn(w):
    return (w - 3.0) ** 2 + 2.0

def exact_derivative(w):
    return 2.0 * (w - 3.0)

w = float(input().strip() or "5.0")
h = 1e-5
numeric_deriv = (loss_fn(w + h) - loss_fn(w - h)) / (2 * h)
exact_deriv = exact_derivative(w)
print(f"At w={w}: Loss={loss_fn(w):.2f}")
print(f"Exact dL/dw={exact_deriv:.5f}, Numerical={numeric_deriv:.5f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python calculus_ai.py` with any float weight (e.g. 5.0).",
      sampleInput = "5.0",
      sampleStdin = "5.0",
      expectedOutput = """At w=5.0: Loss=6.00
Exact dL/dw=4.00000, Numerical=4.00000""",
      lineByLineExplanation = listOf(
        AiLineExplanation("loss_fn(w)", "Models a convex parabolic loss surface minimized at `w = 3.0`."),
        AiLineExplanation("(loss_fn(w + h) - loss_fn(w - h)) / (2 * h)", "Central finite difference matching exact calculus slope `4.0`.")
      ),
      realWorldApplications = listOf("PyTorch Autograd & TensorFlow GradientTape automatic differentiation", "Physics-informed neural networks"),
      advantages = listOf("Pinpoints exact steepest descent direction even across billions of weights"),
      disadvantages = listOf("Vanishing or exploding chained derivatives stall overly deep naive networks"),
      practicalUseCases = listOf("Gradient checking custom neural layers during unit tests"),
      importantNotes = listOf("Chain rule is the mathematical engine behind Backpropagation.", "Minimum occurs where slope `dL/dw == 0`."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why is the Calculus Chain Rule fundamental to Deep Learning?", "Neural nets compose nested layer functions; the Chain Rule propagates error gradients backward from output loss to early weights."),
        AiLessonInterviewQa("How do AI engineers unit-test custom analytical gradients?", "By comparing analytical derivatives against central finite-difference approximations `(f(x+h)-f(x-h))/(2h)`.")
      ),
      practiceQuestions = listOf("Evaluate slope at `w=3.0` and verify derivative is `0.0`.", "Implement chain rule for `g(f(x))` where `f(x)=2x` and `g(u)=u^2`."),
      mcqs = listOf(
        AiLessonMcq("What does a gradient of `0` indicate on a smooth loss curve minimum?", listOf("Maximum speed", "Stationary point where slope flattens out", "Syntax error", "Negative variance"), 1, "At a local/global minimum, tangent slope equals zero."),
        AiLessonMcq("Which calculus rule allows Backpropagation to pass gradients through stacked neural layers?", listOf("Simpson's Rule", "Chain Rule", "Pythagorean Theorem", "L'Hopital's Rule only"), 1, "The Chain Rule differentiates composite layer functions cleanly.")
      )
    ),
    AiLesson(
      id = "ai_t_045", number = 45, module = AiModule.MODULE_3, level = AiLevel.BEGINNER,
      topicName = "Derivatives",
      introduction = "A single Derivative tells you two decisive things at any point on a curve: which way error is sloping, and how steeply.",
      definition = "A Derivative `df/dx` represents the instantaneous rate of change (tangent slope) of function `f` as input `x` changes by an infinitesimal amount.",
      detailedExplanation = "In AI optimization, derivatives of loss with respect to weights determine update size, while derivatives of activation functions (`ReLU'(x) = 1 if x > 0 else 0`, `sigmoid'(x) = s*(1-s)`) control whether gradient signals propagate strongly or vanish toward zero across deep layers.",
      completeConceptInfo = "Key derivative rules for AI: Power rule `d(x^n)/dx = n*x^(n-1)`, Sum rule, Product rule, and Chain rule.",
      importantTerminology = listOf(
        AiTermItem("Tangent Slope", "Instantaneous tilt of the curve at one exact point."),
        AiTermItem("Vanishing Gradient", "Activation derivative shrinking near `0` (e.g. saturated sigmoid) so early layers stop learning.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("First Derivative", "Slope direction guiding Gradient Descent."),
        AiClassificationItem("Second Derivative (Curvature / Hessian)", "Measures steepness curvature used in Newton/Adam adaptive scaling.")
      ),
      workingPrinciples = "If `dL/dw > 0`, increasing `w` raises error -> move LEFT; if `dL/dw < 0`, move RIGHT.",
      architectureComponents = "Activation Output s -> Local Derivative `ds/dz` -> Downstream Gradient Multiplier.",
      syntax = """# Sigmoid & ReLU activation derivatives
sig_deriv = s * (1.0 - s)
relu_deriv = 1.0 if z > 0 else 0.0""",
      exampleSummary = "Compare Sigmoid vs ReLU derivatives across positive and large inputs to explain Vanishing Gradients.",
      workingProgram = """# Activation Derivatives: Why ReLU beats Sigmoid in deep nets
import math

def sigmoid(z): return 1.0 / (1.0 + math.exp(-z))

for z in [-5.0, 0.0, 5.0]:
    s = sigmoid(z)
    sig_grad = s * (1.0 - s)
    relu_grad = 1.0 if z > 0 else 0.0
    print(f"z={z:5.1f} -> Sigmoid'={sig_grad:.4f}, ReLU'={relu_grad:.1f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python derivatives_ai.py` to observe Sigmoid saturation near `0.0066` at `z=5.0`.",
      sampleInput = "z values [-5.0, 0.0, 5.0]",
      sampleStdin = "",
      expectedOutput = """z= -5.0 -> Sigmoid'=0.0066, ReLU'=0.0
z=  0.0 -> Sigmoid'=0.2500, ReLU'=0.0
z=  5.0 -> Sigmoid'=0.0066, ReLU'=1.0""",
      lineByLineExplanation = listOf(
        AiLineExplanation("sig_grad = s * (1.0 - s)", "Maxes out at only `0.25` when `z=0`, shrinking rapidly below `0.01` at extremes."),
        AiLineExplanation("relu_grad = 1.0 if z > 0 else 0.0", "Preserves gradient magnitude `1.0` cleanly without shrinking for active positive neurons.")
      ),
      realWorldApplications = listOf("Avoiding vanishing gradients in 100-layer deep architectures", "Smooth MSE/Cross-Entropy gradient computation"),
      advantages = listOf("Provides exact direction & sensitivity scaling per parameter"),
      disadvantages = listOf("Non-differentiable corners (like ReLU at 0) need subgradient conventions"),
      practicalUseCases = listOf("Diagnosing dead neurons (`ReLU'=0`) or saturated sigmoids"),
      importantNotes = listOf("Notice Sigmoid's derivative maxes at `0.25`—multiplying `0.25` across 10 layers yields `0.25^10 = 9.5e-7`, vanishing gradient!", "ReLU's derivative of `1.0` solved that bottleneck."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Explain mathematically why Sigmoid causes Vanishing Gradients.", "Because `sigmoid'(z) = s(1-s) <= 0.25`; multiplying small derivatives across many layers shrinks early gradients exponentially toward zero."),
        AiLessonInterviewQa("What is the Dying ReLU problem?", "When large negative bias pushes a neuron permanently into `z < 0`, where `ReLU'(z) == 0`, preventing any further gradient updates.")
      ),
      practiceQuestions = listOf("Add LeakyReLU derivative `0.01` for `z <= 0` and verify non-zero gradient.", "Test `z=10.0` on sigmoid derivative."),
      mcqs = listOf(
        AiLessonMcq("What is the maximum value of the Sigmoid derivative `s(1 - s)`?", listOf("1.0", "0.5", "0.25", "2.0"), 2, "At z=0, s=0.5 so s*(1-s) = 0.25."),
        AiLessonMcq("Why does ReLU help prevent vanishing gradients for positive activations?", listOf("Its derivative equals a constant `1.0`", "Its output is binary", "It sorts arrays", "It averages inputs"), 0, "Derivative 1.0 propagates gradients cleanly without exponential decay.")
      )
    ),
    AiLesson(
      id = "ai_t_046", number = 46, module = AiModule.MODULE_3, level = AiLevel.BEGINNER,
      topicName = "Gradient Descent",
      introduction = "Gradient Descent is the workhorse optimization algorithm behind Linear Regression, Logistic Regression, and every massive neural LLM.",
      definition = "Gradient Descent is an iterative first-order optimization algorithm that finds model parameters minimizing a loss function by repeatedly stepping opposite the gradient direction: `theta = theta - learning_rate * grad`.",
      detailedExplanation = "Imagine blindfolded hiking down a foggy mountain valley: feel the slope beneath your feet (`gradient`) and take a step downhill (`- gradient`). Step size (`learning rate`) is crucial—too tiny takes forever; too huge leaps wildly out of the valley and diverges! Three variants trade speed vs noise: Batch GD (whole dataset), Stochastic GD (1 sample), and Mini-Batch GD (32–256 samples, the GPU sweet spot).",
      completeConceptInfo = "Update Equation: `w_new = w_old - alpha * (dLoss / dw)`.",
      importantTerminology = listOf(
        AiTermItem("Learning Rate (`alpha`)", "Hyperparameter controlling step size downhill each iteration."),
        AiTermItem("Mini-Batch", "Small subset (e.g., 32/64 samples) balancing GPU parallelism with noisy escape from sharp saddles.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Batch Gradient Descent", "Exact full-dataset gradient per step—smooth but slow on millions of rows."),
        AiClassificationItem("SGD & Mini-Batch GD", "Fast frequent noisy updates powering modern Deep Learning.")
      ),
      workingPrinciples = "Initialize weights -> Forward pass -> Compute loss gradient -> Update weights opposite gradient -> Repeat until convergence.",
      architectureComponents = "Parameter Tensor + Gradient Buffer + Learning Rate Scheduler -> Iterative Step Loop.",
      syntax = """# Core gradient descent weight update
for epoch in range(epochs):
    grad = compute_gradient(weights, X, y)
    weights = weights - learning_rate * grad""",
      exampleSummary = "Fit a linear slope from scratch with Gradient Descent and observe loss converge cleanly.",
      workingProgram = """# Gradient Descent minimizing Mean Squared Error f(w) = mean((w*x - y)^2)
X = [1.0, 2.0, 3.0, 4.0]
y = [2.5, 5.0, 7.5, 10.0]

w = 0.0
lr = float(input().strip() or "0.08")
for step in range(1, 6):
    preds = [w * x for x in X]
    mse = sum((p - t) ** 2 for p, t in zip(preds, y)) / len(X)
    grad = sum(2 * (p - t) * x for p, t, x in zip(preds, y, X)) / len(X)
    w -= lr * grad
    print(f"Step {step}: MSE={mse:.4f} -> updated w={w:.4f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python gradient_descent.py` with learning rate (try `0.08`, then `0.3` to see divergence!).",
      sampleInput = "0.08",
      sampleStdin = "0.08",
      expectedOutput = """Step 1: MSE=46.8750 -> updated w=3.0000
Step 2: MSE=1.8750 -> updated w=2.4000
Step 3: MSE=0.0750 -> updated w=2.5200
Step 4: MSE=0.0030 -> updated w=2.4960
Step 5: MSE=0.0001 -> updated w=2.5008""",
      lineByLineExplanation = listOf(
        AiLineExplanation("grad = sum(2 * (p - t) * x ...) / len(X)", "Analytical MSE gradient showing error slope with respect to `w`."),
        AiLineExplanation("w -= lr * grad", "Subtracts scaled gradient to descend toward true slope `2.5`.")
      ),
      realWorldApplications = listOf("Training virtually all deep neural networks and LLMs", "Fine-tuning LoRA adapters"),
      advantages = listOf("Scales cleanly to billions of weights using O(parameters) memory per step"),
      disadvantages = listOf("Non-convex neural losses contain saddle points and require careful learning-rate schedules"),
      practicalUseCases = listOf("Debugging diverging training loss by reducing `lr` by 10x"),
      importantNotes = listOf("Why subtract the gradient? Gradient points steeply UPHILL; subtracting moves DOWNHILL!", "Feature normalization is essential so gradient valleys stay circular rather than narrow canyons."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Compare Batch, Stochastic (SGD), and Mini-Batch Gradient Descent.", "Batch uses all samples per update (stable, slow); SGD uses 1 sample (fast, noisy); Mini-Batch uses 32-512 samples (GPU-efficient best balance)."),
        AiLessonInterviewQa("What happens if the learning rate is too high vs too low?", "Too high overshoots the minimum causing NaN/diverging loss; too low creeps painfully slowly or stalls in flat plateaus.")
      ),
      practiceQuestions = listOf("Try `lr = 0.25` and watch loss explode!", "Add early stopping when `mse < 0.001`."),
      mcqs = listOf(
        AiLessonMcq("Why does Gradient Descent SUBTRACT `learning_rate * gradient`?", listOf("Gradient points uphill toward higher loss, so subtracting steps downhill", "Subtraction runs faster in hardware", "It makes weights negative always", "It removes bias"), 0, "Negative gradient points in the direction of steepest error reduction."),
        AiLessonMcq("Which GD variant is standard for training modern neural networks on GPUs?", listOf("1-sample CPU loop only", "Mini-Batch Gradient Descent", "Manual guessing", "Full-dataset infinite exact matrix inverse"), 1, "Mini-batches maximize GPU vectorized throughput while preserving helpful stochasticity.")
      )
    ),
    AiLesson(
      id = "ai_t_047", number = 47, module = AiModule.MODULE_3, level = AiLevel.BEGINNER,
      topicName = "Optimization Techniques",
      introduction = "Vanilla Gradient Descent struggles inside narrow ravines and flat plateaus; modern AI relies on smart optimizers like Momentum, RMSProp, and Adam.",
      definition = "AI Optimization Techniques accelerate and stabilize convergence via velocity Momentum, per-parameter adaptive step scaling (RMSProp, Adam), Learning Rate Scheduling, and Gradient Clipping.",
      detailedExplanation = "Momentum accumulates an exponential moving average of past gradients (like a heavy ball rolling downhill smoothly through bumps). RMSProp scales each weight's step inversely by its recent squared gradient size. Adam unites Momentum + RMSProp (`AdamW` adds decoupled weight decay, the default optimizer for LLMs and Transformers).",
      completeConceptInfo = "Also vital: Warmup + Cosine Decay Learning Rate Schedules and Gradient Norm Clipping preventing sudden spikes.",
      importantTerminology = listOf(
        AiTermItem("AdamW", "Adaptive Moment Estimation with decoupled Weight Decay—the modern Deep Learning standard."),
        AiTermItem("Gradient Clipping", "Capping gradient norm to prevent exploding parameter explosions in RNNs/Transformers.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Velocity Methods", "SGD + Momentum, Nesterov Accelerated Gradient."),
        AiClassificationItem("Adaptive Moment Methods", "AdaGrad, RMSProp, Adam, AdamW.")
      ),
      workingPrinciples = "Momentum: `v = beta * v + grad; w -= lr * v`, dampening sideways oscillation while speeding straight valleys.",
      architectureComponents = "Gradient Input -> Moving First/Second Moments `(m, v)` -> Bias Correction -> Clipped Weight Step.",
      syntax = """# Momentum update step
velocity = beta * velocity + grad
w -= lr * velocity""",
      exampleSummary = "Compare Vanilla GD vs Momentum GD converging cleanly toward `w = 4.0`.",
      workingProgram = """# Momentum Optimization Acceleration Example
def grad_fn(w): return 2.0 * (w - 4.0)

w_gd, w_mom, v = 0.0, 0.0, 0.0
lr, beta = 0.1, 0.7

for step in range(1, 6):
    w_gd -= lr * grad_fn(w_gd)
    v = beta * v + grad_fn(w_mom)
    w_mom -= lr * v
    print(f"Step {step}: Vanilla GD w={w_gd:.3f} | Momentum w={w_mom:.3f} (target=4.0)")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python optimization.py` to compare convergence speed.",
      sampleInput = "target w=4.0, lr=0.1, beta=0.7",
      sampleStdin = "",
      expectedOutput = """Step 1: Vanilla GD w=0.800 | Momentum w=0.800 (target=4.0)
Step 2: Vanilla GD w=1.440 | Momentum w=2.000 (target=4.0)
Step 3: Vanilla GD w=1.952 | Momentum w=3.240 (target=4.0)
Step 4: Vanilla GD w=2.362 | Momentum w=4.260 (target=4.0)
Step 5: Vanilla GD w=2.689 | Momentum w=4.922 (target=4.0)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("v = beta * v + grad", "Accumulates prior step momentum along consistent slope direction."),
        AiLineExplanation("w_mom -= lr * v", "Reaches target neighborhood noticeably faster than plain GD.")
      ),
      realWorldApplications = listOf("AdamW training Transformers/GPT", "Cosine annealing schedulers in ResNet/YOLO"),
      advantages = listOf("Drastically faster convergence and robustness across sparse gradients"),
      disadvantages = listOf("Adam stores extra `m` and `v` tensors per weight, tripling optimizer memory footprint"),
      practicalUseCases = listOf("Choosing AdamW `lr=3e-4` as strong Transformer default baseline"),
      importantNotes = listOf("Memory cost matters in LLMs: Adam optimizer states take 2x model weight memory in FP32.", "Use Cosine LR decay with linear warmup on deep models."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What two ideas does the Adam optimizer combine?", "Momentum (exponential moving average of past gradients) and RMSProp (adaptive per-parameter scaling using squared gradients)."),
        AiLessonInterviewQa("Why does AdamW outperform original Adam with L2 penalty?", "AdamW decouples weight decay from adaptive gradient scaling, producing better regularization.")
      ),
      practiceQuestions = listOf("Test lower `lr=0.05` with Momentum to reduce overshoot past `4.0`.", "Add simple gradient clipping `max(-2.0, min(2.0, grad))`."),
      mcqs = listOf(
        AiLessonMcq("Which optimizer combines Momentum and RMSProp adaptive scaling?", listOf("Vanilla SGD", "Adam / AdamW", "K-Means", "Bubble Sort"), 1, "Adam tracks first (mean) and second (uncentered variance) moments."),
        AiLessonMcq("Why apply Gradient Clipping during deep training?", listOf("Increase RAM consumption", "Prevent exploding gradient spikes from corrupting weights", "Delete biases", "Make strings lowercase"), 1, "Clipping bounds maximum gradient norm safely.")
      )
    ),
    AiLesson(
      id = "ai_t_048", number = 48, module = AiModule.MODULE_3, level = AiLevel.BEGINNER,
      topicName = "Boolean Algebra",
      introduction = "Before deep neural nets, George Boole's algebra of True/False logic founded digital hardware gates, Expert Systems, and modern safety guardrails.",
      definition = "Boolean Algebra is a branch of discrete mathematics operating over binary truth values (`True/1`, `False/0`) using logical operators `AND`, `OR`, `NOT`, `XOR`, and De Morgan's Laws.",
      detailedExplanation = "In AI, Boolean logic powers symbolic rule engines, decision tree splits (`age > 25 AND income >= 50k`), safety guardrails, SQL/vector metadata pre-filters, and the historical realization by Minsky & Papert (1969) that a single linear neuron cannot separate `XOR` without hidden layers.",
      completeConceptInfo = "De Morgan's Laws: `NOT (A AND B) == (NOT A) OR (NOT B)`, and `NOT (A OR B) == (NOT A) AND (NOT B)`—vital for simplifying complex rule conditions cleanly.",
      importantTerminology = listOf(
        AiTermItem("Linear Separability", "Whether one straight line can separate True vs False classes (possible for AND/OR, impossible for XOR)."),
        AiTermItem("Truth Table", "Exhaustive mapping of every input boolean combination to output truth.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Basic Gates", "AND, OR, NOT."),
        AiClassificationItem("Composite / Universal Gates", "NAND, NOR, XOR, XNOR.")
      ),
      workingPrinciples = "Logical expressions combine atomic binary predicates into exact deterministic safety/routing conditions.",
      architectureComponents = "Predicate Evaluators -> Boolean Guardrail Expression -> Deterministic Allow/Block Gate.",
      syntax = """# Safety policy combining De Morgan's Boolean rules
allow = is_authenticated and (not is_blocked and not rate_limited)""",
      exampleSummary = "Print a full Boolean truth table verifying `AND`, `OR`, `XOR`, and De Morgan's Law equivalence.",
      workingProgram = """# Boolean Algebra Truth Table & De Morgan's Verification
print("A | B | AND | OR | XOR | DeMorgan Equal")
for a in [False, True]:
    for b in [False, True]:
        demorgan_ok = (not (a and b)) == ((not a) or (not b))
        xor_val = (a != b)
        print(f"{int(a)} | {int(b)} |  {int(a and b)}  |  {int(a or b)} |  {int(xor_val)}  | {demorgan_ok}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python boolean_algebra.py` to inspect all logic gates and De Morgan verification.",
      sampleInput = "All 4 binary (A, B) combinations",
      sampleStdin = "",
      expectedOutput = """A | B | AND | OR | XOR | DeMorgan Equal
0 | 0 |  0  |  0 |  0  | True
0 | 1 |  0  |  1 |  1  | True
1 | 0 |  0  |  1 |  1  | True
1 | 1 |  1  |  1 |  0  | True""",
      lineByLineExplanation = listOf(
        AiLineExplanation("(not (a and b)) == ((not a) or (not b))", "Verifies De Morgan's Law across every binary row."),
        AiLineExplanation("xor_val = (a != b)", "Computes Exclusive-OR truth value.")
      ),
      realWorldApplications = listOf("Metadata hybrid vector search filters", "LLM output safety guardrails", "Decision Tree split predicates"),
      advantages = listOf("Zero ambiguity, nanosecond evaluation, provably verifiable"),
      disadvantages = listOf("Too rigid alone for fuzzy perception like photos or noisy speech"),
      practicalUseCases = listOf("Writing clean security & content safety rule filters"),
      importantNotes = listOf("The inability of a single Perceptron to solve `XOR` proved multi-layer networks were mandatory.", "Use De Morgan's laws to simplify double-negated `if` conditions cleanly."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why was the `XOR` Boolean gate famous in AI history?", "A single-layer linear Perceptron cannot draw one straight line separating XOR `(0,1),(1,0)` from `(0,0),(1,1)`, motivating multi-layer neural networks."),
        AiLessonInterviewQa("State De Morgan's two laws.", "`not (A and B) == (not A) or (not B)` and `not (A or B) == (not A) and (not B)`.")
      ),
      practiceQuestions = listOf("Verify the second De Morgan Law `not (a or b) == (not a) and (not b)`.", "Add `NAND` and `XNOR` columns."),
      mcqs = listOf(
        AiLessonMcq("Which Boolean gate is NOT linearly separable by a single straight line?", listOf("AND", "OR", "XOR", "NOT"), 2, "XOR requires at least two decision boundaries (a hidden layer)."),
        AiLessonMcq("What is `not (A and B)` equivalent to by De Morgan's Law?", listOf("(not A) and (not B)", "(not A) or (not B)", "A or B", "A xor B"), 1, "Negating AND flips it into OR of negated operands.")
      )
    ),
    // ==================== MODULE 4: PROGRAMMING FOR AI (49-62) ====================
    AiLesson(
      id = "ai_t_049", number = 49, module = AiModule.MODULE_4, level = AiLevel.BEGINNER,
      topicName = "Introduction to AI Programming",
      introduction = "Writing AI software differs fundamentally from ordinary CRUD apps—you write data pipelines, probabilistic evaluators, and reproducible training harnesses.",
      definition = "AI Programming is the practice of engineering deterministic preprocessing pipelines, randomized-seed reproducible training scripts, evaluation benchmarks, and low-latency inference services.",
      detailedExplanation = "In standard web development, `2 + 2` always gives `4`. In AI programming, weight initialization, mini-batch shuffling, and LLM decoding involve randomness, floating-point drift, and messy unseen inputs. Professional AI code enforces fixed random seeds (`seed=42`), isolates train/test pipelines, validates input schemas, and separates config from model code.",
      completeConceptInfo = "Golden rule of AI coding: Make experiments reproducible, data-leakage-free, and measurably benchmarked before adding complexity.",
      importantTerminology = listOf(
        AiTermItem("Reproducibility Seed", "Fixed integer initializing random number generators so runs match identically."),
        AiTermItem("Pipeline Separation", "Never leaking test set statistics into training preprocessing.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Experimentation Scripts / Notebooks", "Rapid EDA, visual plotting, hyperparameter sweeps."),
        AiClassificationItem("Production Modules", "Typed, logged, unit-tested Python packages & APIs.")
      ),
      workingPrinciples = "Set Seed -> Load & Validate Schema -> Split Train/Test -> Fit Pipeline on Train -> Evaluate Held-out Test.",
      architectureComponents = "Config Constants -> Deterministic Preprocessor -> Seeded Model Trainer -> Metrics Reporter.",
      syntax = """# Enforcing reproducible AI experiments
import random
random.seed(42)""",
      exampleSummary = "Create a reproducible seeded train/test splitter validating input schemas safely.",
      workingProgram = """# Reproducible AI Experiment Skeleton with Fixed Random Seed
import random

def split_dataset(records, test_ratio=0.25, seed=42):
    if not records:
        raise ValueError("Dataset cannot be empty!")
    data = list(records)
    rng = random.Random(seed)
    rng.shuffle(data)
    cut = max(1, int(len(data) * (1.0 - test_ratio)))
    return data[:cut], data[cut:]

samples = [("doc1", 1), ("doc2", 0), ("doc3", 1), ("doc4", 0), ("doc5", 1), ("doc6", 0), ("doc7", 1), ("doc8", 0)]
train, test = split_dataset(samples)
print(f"Seeded Train ({len(train)}): {train}")
print(f"Seeded Test  ({len(test)}): {test}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`random`)"),
      executionInstructions = "Run `python ai_prog_intro.py` twice and confirm outputs remain 100% identical.",
      sampleInput = "8 labeled documents, seed=42",
      sampleStdin = "",
      expectedOutput = """Seeded Train (6): [('doc4', 0), ('doc2', 0), ('doc6', 0), ('doc3', 1), ('doc5', 1), ('doc8', 0)]
Seeded Test  (2): [('doc7', 1), ('doc1', 1)]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("rng = random.Random(seed)", "Isolates a seeded RNG instance without mutating global random state."),
        AiLineExplanation("data = list(records)", "Copies caller list cleanly to avoid surprising side-effect mutations.")
      ),
      realWorldApplications = listOf("Reproducible Kaggle & research pipelines", "Automated CI validation for ML models"),
      advantages = listOf("Eliminates mysterious 'works differently every run' debugging nightmares"),
      disadvantages = listOf("GPU floating-point non-determinism still requires framework deterministic flags when exact match needed"),
      practicalUseCases = listOf("Writing clean unit-testable AI data loaders"),
      importantNotes = listOf("Always copy input collections or use pure transforms when preparing splits.", "Lock seeds (`random`, `numpy`, `torch`) at script startup."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do AI engineers pass explicit random seeds like `seed=42`?", "Weight initialization, shuffling, and train-test splits use randomness; fixed seeds guarantee reproducible debugging and fair A/B comparison."),
        AiLessonInterviewQa("What makes debugging AI code harder than normal CRUD bugs?", "Broken ML code often runs without throwing exceptions—silently outputting plausible yet wrong numbers due to data leakage or misaligned labels.")
      ),
      practiceQuestions = listOf("Verify calling `split_dataset` with `seed=99` yields a different reproducible split.", "Assert `len(train) + len(test) == len(samples)`."),
      mcqs = listOf(
        AiLessonMcq("Why set an explicit `seed` before shuffling training datasets?", listOf("Make CPU clock faster", "Guarantee identical reproducible splits across runs", "Encrypt columns", "Convert ints to strings"), 1, "Seeds make pseudo-random shuffles repeatable for testing and comparison."),
        AiLessonMcq("Which bug commonly produces silent AI accuracy failures without crashing?", listOf("IndentationError", "Training/Test Data Leakage", "ZeroDivisionError", "ImportError"), 1, "Leaking future or test statistics inflates validation scores silently.")
      )
    ),
    AiLesson(
      id = "ai_t_050", number = 50, module = AiModule.MODULE_4, level = AiLevel.BEGINNER,
      topicName = "Python for AI",
      introduction = "Python dominates Artificial Intelligence globally—not because pure Python loops are fastest, but because it glues C++/CUDA tensor engines with effortless readability.",
      definition = "Python for AI leverages Python's clean high-level syntax, rich scientific ecosystem (NumPy, PyTorch, Scikit-learn, Transformers), and native C/CUDA extension bindings for interactive prototyping and production serving.",
      detailedExplanation = "Pure Python `for` loops iterate object references dynamically, which is slow across millions of floats. Instead, AI libraries implement heavy matrix math inside compiled C, C++, Fortran, and CUDA kernels while exposing friendly Python APIs. Python list comprehensions, generators, type hints, and context managers make AI orchestration remarkably concise.",
      completeConceptInfo = "Idiomatic AI Python favors vectorized library ops + comprehensions + type annotations over manual nested index loops.",
      importantTerminology = listOf(
        AiTermItem("List Comprehension", "Compact expression `[expr for item in seq if cond]` building transformed data lists cleanly."),
        AiTermItem("C-Extension Binding", "Python wrapping native compiled C/CUDA arrays (like NumPy `ndarray` and PyTorch `Tensor`).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Idiomatic Python Orchestration", "Loading JSON, streaming API responses, data validation."),
        AiClassificationItem("Vectorized Library Kernels", "Offloading matrix math to NumPy/PyTorch.")
      ),
      workingPrinciples = "Express high-level logic in clean Python; offload numeric bulk loops to vectorized tensor arrays.",
      architectureComponents = "Python Script (Control & I/O) -> C/CUDA Native Libraries (Fast Math).",
      syntax = """# Pythonic comprehension + zip pairing predictions with ground truth
correct = sum(1 for p, y in zip(preds, labels) if p == y)""",
      exampleSummary = "Demonstrate Pythonic comprehensions, `zip`, `enumerate`, and accuracy calculation cleanly.",
      workingProgram = """# Idiomatic Python Features Used Daily in AI
predictions = ["Cat", "Dog", "Bird", "Cat", "Dog"]
ground_truth = ["Cat", "Cat", "Bird", "Cat", "Dog"]

correct = sum(1 for p, y in zip(predictions, ground_truth) if p == y)
accuracy = correct / len(ground_truth)
mismatches = [(idx, p, y) for idx, (p, y) in enumerate(zip(predictions, ground_truth)) if p != y]

print(f"Accuracy: {accuracy*100:.1f}% ({correct}/{len(ground_truth)})")
print(f"Error Audit (idx, pred, actual): {mismatches}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python python_for_ai.py` to see `zip`, `enumerate`, and comprehensions in error analysis.",
      sampleInput = "5 sample predictions vs ground truth labels",
      sampleStdin = "",
      expectedOutput = """Accuracy: 80.0% (4/5)
Error Audit (idx, pred, actual): [(1, 'Dog', 'Cat')]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("zip(predictions, ground_truth)", "Pairs aligned prediction and true label elements without manual index variables."),
        AiLineExplanation("enumerate(...)", "Attaches sample index automatically to pinpoint exact misclassified items.")
      ),
      realWorldApplications = listOf("Data preprocessing scripts", "Model error-audit dashboards", "FastAPI LLM microservices"),
      advantages = listOf("Unmatched ecosystem across ML, Deep Learning, NLP, and Vision"),
      disadvantages = listOf("Pure Python tight numeric loops are slow unless vectorized in NumPy/C++"),
      practicalUseCases = listOf("Auditing misclassified validation records concisely"),
      importantNotes = listOf("Prefer `zip()` and `enumerate()` over `for i in range(len(arr)):`.", "Always isolate project packages inside virtual environments (`venv` or `conda`)."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("If Python is slower than C++, why does nearly all AI run on Python?", "Heavy numeric kernels in NumPy, PyTorch, and TensorFlow run in compiled C++/CUDA underneath, using Python only as readable orchestration glue."),
        AiLessonInterviewQa("What does `zip()` do in AI evaluation code?", "It iterates parallel sequences like `y_true` and `y_pred` simultaneously in pairs.")
      ),
      practiceQuestions = listOf("Add a confidence list and print errors sorted by highest wrong confidence.", "Compute accuracy using `mean` from `statistics`."),
      mcqs = listOf(
        AiLessonMcq("Why can PyTorch/NumPy process millions of floats swiftly despite Python's interpreter overhead?", listOf("Python turns strings into HTML", "Underlying tensor arrays execute in compiled C/C++/CUDA kernels", "CPUs skip floating point", "RAM expands dynamically"), 1, "Native compiled extensions execute the heavy numerical loops."),
        AiLessonMcq("Which built-in Python function pairs predictions and true labels cleanly in one loop?", listOf("split()", "zip()", "ord()", "hex()"), 1, "`zip(y_pred, y_true)` yields aligned pairs cleanly.")
      )
    ),
    AiLesson(
      id = "ai_t_051", number = 51, module = AiModule.MODULE_4, level = AiLevel.BEGINNER,
      topicName = "AI Programming Fundamentals",
      introduction = "Clean AI code organizes hyperparameters, data schemas, model forward logic, and logging into modular, testable components.",
      definition = "AI Programming Fundamentals encompass clean configuration management, deterministic preprocessing, typed data structures (`dataclass` / `NamedTuple`), input validation, and structured metric logging.",
      detailedExplanation = "Hardcoding magic numbers (`lr=0.001`, `epochs=10`) inside nested functions makes tuning brittle. Using typed config dataclasses, pure transformation functions, and explicit sanity checks (checking empty inputs, NaNs, or division by zero) turns fragile notebook experiments into reliable software.",
      completeConceptInfo = "Structure every AI script into: Config -> Clean Preprocessor -> Model/Logic -> Metric Evaluator.",
      importantTerminology = listOf(
        AiTermItem("Hyperparameters", "External training settings chosen by engineers (`learning_rate`, `max_depth`, `top_k`)."),
        AiTermItem("`dataclass` Config", "Clean Python class holding typed parameters with defaults.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Parameters (Learned)", "Weights/biases optimized from data."),
        AiClassificationItem("Hyperparameters (Configured)", "Settings chosen before training starts.")
      ),
      workingPrinciples = "Separate immutable hyperparameters cleanly from learnable parameters and runtime input payloads.",
      architectureComponents = "TrainerConfig -> Preprocessor -> ModelRunner -> EvaluationReport.",
      syntax = """from dataclasses import dataclass
@dataclass
class AIConfig:
    learning_rate: float = 0.01
    epochs: int = 100""",
      exampleSummary = "Design a clean dataclass-driven AI normalization & scoring pipeline with NaN/empty guards.",
      workingProgram = """# Clean AI Programming Pattern with Dataclass Config & Guardrails
from dataclasses import dataclass

@dataclass
class ModelConfig:
    threshold: float = 0.65
    weights: tuple = (0.6, 0.4)

def predict_risk(features, cfg: ModelConfig):
    if len(features) != len(cfg.weights):
        raise ValueError(f"Expected {len(cfg.weights)} features, got {len(features)}")
    score = sum(w * x for w, x in zip(cfg.weights, features))
    return score, ("HIGH_RISK" if score >= cfg.threshold else "LOW_RISK")

cfg = ModelConfig()
score, label = predict_risk((0.8, 0.5), cfg)
print(f"Score={score:.2f}, Verdict={label}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`dataclasses`)"),
      executionInstructions = "Run `python ai_fundamentals_prog.py` to test typed config inference.",
      sampleInput = "features=(0.8, 0.5)",
      sampleStdin = "",
      expectedOutput = "Score=0.68, Verdict=HIGH_RISK",
      lineByLineExplanation = listOf(
        AiLineExplanation("@dataclass class ModelConfig:", "Centralizes threshold and weights cleanly instead of scattering magic numbers."),
        AiLineExplanation("if len(features) != len(cfg.weights):", "Fails loudly with an informative error if input shape mismatches.")
      ),
      realWorldApplications = listOf("HuggingFace `TrainingArguments` configs", "Production microservice request validators"),
      advantages = listOf("Clean configs make experiment logging and A/B hyperparameter sweeps trivial"),
      disadvantages = listOf("Slightly more boilerplate upfront compared to quick throwaway lines"),
      practicalUseCases = listOf("Structuring clean PyTorch/Scikit-learn project repositories"),
      importantNotes = listOf("Learn to distinguish Parameters (learned by `fit()`) vs Hyperparameters (passed by developer).", "Fail loudly on mismatched feature lengths instead of silent wrong `zip` truncation."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Differentiate Model Parameters from Hyperparameters.", "Parameters are learned automatically from training data (weights, split thresholds); Hyperparameters are configured before training (learning rate, k in KNN, tree depth)."),
        AiLessonInterviewQa("Why check `len(features) == expected` before `zip()`?", "Python `zip()` silently stops at the shortest iterable without raising an error, hiding corrupted payloads.")
      ),
      practiceQuestions = listOf("Create a config with `threshold=0.75` and test `(0.8, 0.5)` again.", "Add NaN check `math.isnan(x)` inside `predict_risk`."),
      mcqs = listOf(
        AiLessonMcq("Which of the following is a Hyperparameter rather than a learned weight?", listOf("Regression slope m", "Neural bias b", "Learning rate alpha", "Word embedding value"), 2, "Learning rate is chosen by the engineer prior to training."),
        AiLessonMcq("Why guard feature vector lengths before using Python `zip()`?", listOf("zip() crashes on equal lengths", "zip() silently drops extra elements when lengths differ", "zip() deletes floats", "zip() reverses strings"), 1, "Silent length mismatch bugs hide corrupted inputs unless explicitly validated.")
      )
    ),
    AiLesson(
      id = "ai_t_052", number = 52, module = AiModule.MODULE_4, level = AiLevel.BEGINNER,
      topicName = "Variables and Data Types",
      introduction = "Selecting the right numeric, boolean, and string types directly controls AI memory footprint, precision, and model compatibility.",
      definition = "Python Variables bind names dynamically to typed runtime objects—primarily `int`, `float`, `bool`, and `str` in basic logic, scaling up to `float32`, `float16`, and `int8` tensors in Deep Learning.",
      detailedExplanation = "AI calculations mix integers (token IDs, class labels `0/1`, pixel `0..255`), floats (probabilities, weights, losses), booleans (dropout masks, padding masks), and strings (raw prompts, document IDs). Understanding type casting (`float(input())`) and precision (`float32` vs `int8` quantization) keeps memory efficient.",
      completeConceptInfo = "Watch integer vs float division (`/` yields float `2.5`; `//` yields floor int `2`) and dynamic string-to-number casting from `input()`.",
      importantTerminology = listOf(
        AiTermItem("Type Casting", "Explicitly converting `str -> float/int/bool` before numeric AI arithmetic."),
        AiTermItem("Floating-Point Precision", "Bit width (`64-bit`, `32-bit`, `16-bit`) determining accuracy and GPU VRAM footprint.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Scalar Python Types", "`int`, `float`, `bool`, `str`."),
        AiClassificationItem("Tensor Precision Types", "`float32`, `bfloat16`, `int8` (quantized Edge AI).")
      ),
      workingPrinciples = "Python variables hold typed object references inspected anytime via `type(var)` and converted via `int()`, `float()`, `bool()`.",
      architectureComponents = "Raw Input String -> Type Parser (`float`/`int`) -> Validated Numeric Tensor.",
      syntax = """epochs: int = 20
learning_rate: float = 0.001
use_gpu: bool = True
model_name: str = "resnet18" """,
      exampleSummary = "Inspect dynamic types, cast raw text inputs safely, and compare FP32 vs INT8 memory footprint.",
      workingProgram = """# AI Variables, Type Casting & Memory Footprint Calculator
model_name = "MiniGPT-7B"         # str
params_billion = 7.0              # float
layers = 32                       # int
is_quantized = True               # bool

bytes_per_param = 1 if is_quantized else 4  # INT8=1 byte vs FP32=4 bytes
vram_gb = params_billion * bytes_per_param

print(f"Model={model_name} ({type(model_name).__name__}), Layers={layers} ({type(layers).__name__})")
print(f"Quantized={is_quantized} -> Estimated Weights VRAM = {vram_gb:.1f} GB")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python variables_types.py` to see AI data types and VRAM footprint math.",
      sampleInput = "7B model quantized INT8",
      sampleStdin = "",
      expectedOutput = """Model=MiniGPT-7B (str), Layers=32 (int)
Quantized=True -> Estimated Weights VRAM = 7.0 GB""",
      lineByLineExplanation = listOf(
        AiLineExplanation("params_billion = 7.0", "Stores model scale as floating-point parameter count."),
        AiLineExplanation("bytes_per_param = 1 if is_quantized else 4", "Demonstrates how switching dtype from FP32 to INT8 cuts VRAM 4x.")
      ),
      realWorldApplications = listOf("Parsing JSON inference API schemas", "Calculating GPU VRAM requirements before loading LLMs"),
      advantages = listOf("Type hints + explicit parsing catch silent string-math bugs early"),
      disadvantages = listOf("Dynamic typing can allow unintended `int + str` mismatches unless guarded"),
      practicalUseCases = listOf("LLM VRAM sizing checks", "CSV numeric column parsing"),
      importantNotes = listOf("Python `input()` ALWAYS returns a `str`—cast via `int()` or `float()` before math!", "Quantizing weights from `float32` (4B) to `int8` (1B) saves 75% RAM."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How much RAM do weights alone occupy for a 7B parameter model in FP16 (2 bytes) vs INT8 (1 byte)?", "~14 GB in FP16 vs ~7 GB in INT8 (before adding KV-cache/activations)."),
        AiLessonInterviewQa("Why does `input() + 5` raise `TypeError` in Python?", "`input()` returns a `str`; numeric operations require explicit `int(val)` or `float(val)` conversion.")
      ),
      practiceQuestions = listOf("Flip `is_quantized = False` and compare FP32 VRAM.", "Compute VRAM for BF16 (`2` bytes per parameter)."),
      mcqs = listOf(
        AiLessonMcq("What data type does Python's `input()` function always return?", listOf("int", "float", "str", "bool"), 2, "`input()` always returns a string until explicitly cast."),
        AiLessonMcq("Converting weights from 32-bit float (`float32`) to 8-bit integer (`int8`) reduces weight storage by:", listOf("10%", "25%", "75% (4x smaller)", "0%"), 2, "4 bytes down to 1 byte achieves a 4x (75%) memory reduction.")
      )
    ),
    AiLesson(
      id = "ai_t_053", number = 53, module = AiModule.MODULE_4, level = AiLevel.BEGINNER,
      topicName = "Operators",
      introduction = "From power exponents in Mean Squared Error to logical `and`/`or` filter masks and matrix `@`, Python operators express AI formulas concisely.",
      definition = "Python Operators perform arithmetic (`+`, `-`, `*`, `/`, `//`, `**`, `%`), comparisons (`==`, `>=`, `<`), logical combinations (`and`, `or`, `not`), membership checks (`in`), and matrix multiplication (`@`).",
      detailedExplanation = "Exponentiation `**` computes squared errors `(y - y_hat) ** 2` and Euclidean roots `** 0.5`. Modulo `%` logs progress every `k` epochs (`if epoch % 10 == 0`). Membership `in` checks vocabulary presence (`token in vocab`), and logical operators build clean threshold gates.",
      completeConceptInfo = "Operator precedence follows math rules: `**` binds tighter than unary `-` and `*`, `/`, before `+`, `-`, comparisons, and `not` -> `and` -> `or`.",
      importantTerminology = listOf(
        AiTermItem("Floor Division (`//`)", "Divides and truncates toward negative infinity—essential for batch count calculations."),
        AiTermItem("Membership (`in`)", "O(1) fast lookup inside Python `set` or `dict` vocabularies.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Arithmetic & Power", "`+`, `-`, `*`, `/`, `//`, `%`, `**`."),
        AiClassificationItem("Comparison & Logical", "`>=`, `!=`, `and`, `or`, `not`, `in`.")
      ),
      workingPrinciples = "Combine concise arithmetic and logical expressions with parentheses whenever readability could be ambiguous.",
      architectureComponents = "Arithmetic Error Metrics + Batch Index Modulo + Membership Vocabulary Filters.",
      syntax = """batches = (total_samples + batch_size - 1) // batch_size  # Ceiling division
rmse = (mse ** 0.5)""",
      exampleSummary = "Compute training batch counts, RMSE via `** 0.5`, and vocabulary coverage using Python operators.",
      workingProgram = """# Essential Python Operators in AI Pipelines
total_samples, batch_size = 100, 32
num_batches = (total_samples + batch_size - 1) // batch_size
last_batch_rem = total_samples % batch_size

mse = 12.25
rmse = mse ** 0.5

vocab = {"ai", "model", "train"}
word = "model"
in_vocab = word in vocab and rmse < 5.0

print(f"Batches={num_batches}, Remainder={last_batch_rem}, RMSE={rmse:.2f}")
print(f"Token valid & low error: {in_vocab}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python operators_ai.py` to test arithmetic, floor division, modulo, and membership.",
      sampleInput = "100 samples, batch size 32, mse 12.25",
      sampleStdin = "",
      expectedOutput = """Batches=4, Remainder=4, RMSE=3.50
Token valid & low error: True""",
      lineByLineExplanation = listOf(
        AiLineExplanation("(total_samples + batch_size - 1) // batch_size", "Ceiling division ensuring final partial batch of 4 samples isn't dropped silently."),
        AiLineExplanation("mse ** 0.5", "Computes square root cleanly without importing extra libraries."),
        AiLineExplanation("word in vocab and rmse < 5.0", "Combines membership lookup with threshold logic.")
      ),
      realWorldApplications = listOf("Mini-batch epoch pagination", "Periodic checkpoint saving every `epoch % 5 == 0`"),
      advantages = listOf("Expressive concise math right inside core Python syntax"),
      disadvantages = listOf("Using `==` instead of `math.isclose()` on floating point results can fail due to binary rounding"),
      practicalUseCases = listOf("Calculating exact batch loop bounds and periodic logging triggers"),
      importantNotes = listOf("Never write `0.1 + 0.2 == 0.3` for floats—use `abs(a - b) < 1e-6` or `math.isclose()`!", "Set membership `in` is vastly faster than scanning lists linearly."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Compare `/` vs `//` in Python 3.", "`/` always returns true float division (`5 / 2 == 2.5`), while `//` performs floor integer division (`5 // 2 == 2`)."),
        AiLessonInterviewQa("Why check `x in my_set` instead of `x in my_list` for a 50,000-word AI vocabulary?", "Set membership uses hash lookup `O(1)` instant speed instead of scanning 50,000 list items `O(n)`.")
      ),
      practiceQuestions = listOf("Check why `0.1 + 0.2 == 0.3` returns `False` and fix using `abs(...) < 1e-9`.", "Log every `epoch % 3 == 0`."),
      mcqs = listOf(
        AiLessonMcq("What does `17 // 5` evaluate to in Python 3?", listOf("3.4", "3", "2", "4"), 1, "Floor division drops the fractional remainder to yield integer 3."),
        AiLessonMcq("Which operator checks if an epoch is an exact multiple of 10?", listOf("epoch ** 10 == 0", "epoch % 10 == 0", "epoch // 10 == 0", "epoch & 10"), 1, "Modulo `%` returns division remainder 0 on exact multiples.")
      )
    ),
    AiLesson(
      id = "ai_t_054", number = 54, module = AiModule.MODULE_4, level = AiLevel.BEGINNER,
      topicName = "Conditional Statements",
      introduction = "AI systems constantly branch on probability thresholds, safety flags, device availability (GPU vs CPU), and fallback routing using conditional control flow.",
      definition = "Conditional Statements (`if`, `elif`, `else`, and ternary expressions) allow AI programs to select mutually exclusive decision branches based on runtime predictions, metrics, or validation states.",
      detailedExplanation = "In AI, decision thresholds turn raw model probabilities into actions: `>= 0.85` auto-approves, `0.45..0.85` escalates to human review, `< 0.45` declines. Conditionals also govern Early Stopping (`if val_loss > best_loss: patience_counter += 1`) and hardware fallback (`device = 'cuda' if available else 'cpu'`).",
      completeConceptInfo = "Order `elif` branches from strictest/highest threshold downward cleanly so broader ranges don't shadow narrow tiers.",
      importantTerminology = listOf(
        AiTermItem("Decision Threshold", "Probability cutoff separating classification classes or escalation tiers."),
        AiTermItem("Guard Clause", "Early `if invalid: return` check keeping core logic flat and readable.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Multi-Tier Policy Branching", "`if / elif / else` routing confidence bands."),
        AiClassificationItem("Ternary Conditional Expression", "`label = 'POS' if p >= 0.5 else 'NEG'`.")
      ),
      workingPrinciples = "Evaluate predicates sequentially top-to-bottom; execute the first true branch and skip remaining `elif/else` blocks.",
      architectureComponents = "Model Probability -> Confidence Band Router -> Auto / Review / Reject Handler.",
      syntax = """if confidence >= 0.85:
    route = "AUTO_APPROVE"
elif confidence >= 0.50:
    route = "HUMAN_REVIEW"
else:
    route = "AUTO_REJECT" """,
      exampleSummary = "Implement a 3-tier AI content moderation confidence router driven by user probability input.",
      workingProgram = """# Conditional AI Confidence Triage Router
prob = float(input().strip() or "0.72")

if not (0.0 <= prob <= 1.0):
    action = "INVALID: Probability must be within [0.0, 1.0]"
elif prob >= 0.85:
    action = "HIGH CONFIDENCE: Auto-Flag & Block"
elif prob >= 0.50:
    action = "UNCERTAIN BAND: Escalate to Human Moderator"
else:
    action = "SAFE: Auto-Publish Content"

print(f"Risk Probability={prob:.2f} -> {action}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python conditionals_ai.py` and test `0.90`, `0.72`, `0.20`, and `1.5`.",
      sampleInput = "0.72",
      sampleStdin = "0.72",
      expectedOutput = "Risk Probability=0.72 -> UNCERTAIN BAND: Escalate to Human Moderator",
      lineByLineExplanation = listOf(
        AiLineExplanation("if not (0.0 <= prob <= 1.0):", "Validates bounds upfront via chained comparison."),
        AiLineExplanation("elif prob >= 0.85: ... elif prob >= 0.50:", "Orders thresholds highest-to-lowest cleanly.")
      ),
      realWorldApplications = listOf("Spam & content safety moderation gates", "Early stopping in neural training loops", "Medical risk triage tiers"),
      advantages = listOf("Turns black-box probability scores into safe business workflows"),
      disadvantages = listOf("Static thresholds may need tuning as precision/recall priorities shift"),
      practicalUseCases = listOf("Human-in-the-loop escalation routing"),
      importantNotes = listOf("Python supports clean chained comparisons like `0.0 <= prob <= 1.0`.", "Always check boundary values (`0.50`, `0.85`) cleanly."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why avoid hardcoding `0.5` as the permanent probability threshold for all AI classifiers?", "High-risk tasks like cancer screening need lower thresholds (e.g., `0.2`) to maximize Recall, while spam blocking needs higher precision (`0.8`)."),
        AiLessonInterviewQa("What happens if you write `elif prob >= 0.50` BEFORE `elif prob >= 0.85`?", "All probabilities `>= 0.85` satisfy `>= 0.50` first, making the `0.85` branch unreachable dead code.")
      ),
      practiceQuestions = listOf("Add a custom exception or boundary clamp when input is invalid.", "Read threshold dynamically as a second parameter."),
      mcqs = listOf(
        AiLessonMcq("What happens in `if x >= 0.5: A() elif x >= 0.8: B()` when `x = 0.9`?", listOf("B() runs", "Both A() and B() run", "Only A() runs and B() is unreachable", "SyntaxError"), 2, "`0.9 >= 0.5` matches first, skipping subsequent `elif` branches."),
        AiLessonMcq("Which check lowers false-negative misses in critical medical AI?", listOf("Lower decision threshold with human review band", "Set threshold to 1.0", "Remove else branch", "Use integer division"), 0, "A lower alert threshold flags borderline suspicious cases for review.")
      )
    ),
    AiLesson(
      id = "ai_t_055", number = 55, module = AiModule.MODULE_4, level = AiLevel.BEGINNER,
      topicName = "Loops",
      introduction = "Machine Learning models never learn in one shot—`for` and `while` loops drive every epoch, mini-batch scan, and convergence check.",
      definition = "Loops (`for` for finite sequences/epochs, `while` for condition-driven iteration with `break`/`continue`) automate repeated dataset passes and iterative convergence algorithms.",
      detailedExplanation = "Inside AI training, an outer `for epoch` loop iterates passes over the training set, while an inner loop steps across mini-batches. Algorithms like K-Means or Newton optimization use `while` loops that `break` once centroid drift falls below tolerance `1e-4` (or hit a `max_iters` safety guard).",
      completeConceptInfo = "Always guard `while` convergence loops with a `max_iters` counter so noisy oscillating updates never hang infinitely.",
      importantTerminology = listOf(
        AiTermItem("Epoch", "One complete pass across every sample in the training dataset."),
        AiTermItem("Convergence Criterion", "Stopping rule (`abs(loss_prev - loss_now) < tol`) terminating `while` optimization safely.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Definite `for` Loops", "Epochs, cross-validation folds, layer stacks."),
        AiClassificationItem("Indefinite `while` Loops", "Convergence optimization with `max_iters` + Early Stopping `break`.")
      ),
      workingPrinciples = "Iterate step -> evaluate convergence delta -> `break` early on patience exhaustion or target precision.",
      architectureComponents = "Epoch Loop (with Early Stopping) -> Batch Loop -> Gradient Accumulator.",
      syntax = """for epoch in range(1, max_epochs + 1):
    loss = train_step()
    if loss < target_loss:
        break""",
      exampleSummary = "Simulate an iterative training loop featuring Early Stopping when validation loss fails to improve.",
      workingProgram = """# AI Training Loop with Early Stopping Patience
val_losses = [0.92, 0.71, 0.58, 0.59, 0.61, 0.65]
best_loss = float("inf")
patience = 2
stale_epochs = 0

for epoch, loss in enumerate(val_losses, start=1):
    if loss < best_loss:
        best_loss = loss
        stale_epochs = 0
        print(f"Epoch {epoch}: loss={loss:.2f} (New Best!)")
    else:
        stale_epochs += 1
        print(f"Epoch {epoch}: loss={loss:.2f} (No improvement {stale_epochs}/{patience})")
        if stale_epochs >= patience:
            print(f"Early Stopping triggered at Epoch {epoch}! Best={best_loss:.2f}")
            break""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python loops_early_stop.py` to trace patience-based Early Stopping.",
      sampleInput = "val_losses=[0.92, 0.71, 0.58, 0.59, 0.61, 0.65], patience=2",
      sampleStdin = "",
      expectedOutput = """Epoch 1: loss=0.92 (New Best!)
Epoch 2: loss=0.71 (New Best!)
Epoch 3: loss=0.58 (New Best!)
Epoch 4: loss=0.59 (No improvement 1/2)
Epoch 5: loss=0.61 (No improvement 2/2)
Early Stopping triggered at Epoch 5! Best=0.58""",
      lineByLineExplanation = listOf(
        AiLineExplanation("best_loss = float(\"inf\")", "Initializes best tracked loss to infinity so Epoch 1 always improves."),
        AiLineExplanation("if stale_epochs >= patience: break", "Halts training before overfitting worsens.")
      ),
      realWorldApplications = listOf("Keras/PyTorch EarlyStopping callbacks", "K-Means clustering convergence loops"),
      advantages = listOf("Early stopping saves GPU compute and prevents memorization overfitting automatically"),
      disadvantages = listOf("Unbounded `while True` loops without safety caps risk hangs on oscillating loss"),
      practicalUseCases = listOf("Implementing custom convergence criteria cleanly"),
      importantNotes = listOf("Never mutate a list you are actively looping over—iterate over a copy or build a new filtered list.", "Always cap `while` optimization loops with `max_iters`."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What is an Epoch vs a Batch Iteration?", "One Epoch visits the entire dataset once; if dataset=1000 and batch_size=100, each epoch executes 10 batch iterations."),
        AiLessonInterviewQa("Why use `patience` > 1 in Early Stopping?", "Noisy mini-batches sometimes cause validation loss to wiggle up slightly for 1 epoch before dropping significantly further.")
      ),
      practiceQuestions = listOf("Use `continue` to skip invalid `None` loss entries.", "Track which epoch achieved `best_loss`."),
      mcqs = listOf(
        AiLessonMcq("If training data has 1,000 samples and mini-batch size is 250, how many iterations equal 1 Epoch?", listOf("1", "4", "250", "1000"), 1, "1000 / 250 = 4 batch iterations per full pass (1 epoch)."),
        AiLessonMcq("Which statement exits an AI training loop immediately upon Early Stopping?", listOf("continue", "break", "pass", "yield"), 1, "`break` terminates the enclosing loop cleanly.")
      )
    ),
    AiLesson(
      id = "ai_t_056", number = 56, module = AiModule.MODULE_4, level = AiLevel.BEGINNER,
      topicName = "Functions",
      introduction = "Reusable, well-tested Python functions turn sprawling scripts into clean modular AI components—activation helpers, tokenizers, metrics, and scorers.",
      definition = "Python Functions (`def`) encapsulate parameterized reusable logic with default arguments, multiple tuple returns, docstrings, and first-class functional passing (`lambda`, callbacks).",
      detailedExplanation = "In AI libraries like PyTorch and Scikit-learn, loss functions, activation functions (`relu`, `softmax`), and preprocessing transforms are passed around as pure functions. Watch out for Python's classic gotcha: never use mutable `[]` or `{}` as a default parameter (`def add(item, cache=None):`), because defaults persist across calls!",
      completeConceptInfo = "Best practice: Write pure helper functions taking inputs and returning outputs without hidden global side effects.",
      importantTerminology = listOf(
        AiTermItem("Pure Function", "Output depends solely on input parameters with zero hidden global mutation."),
        AiTermItem("Callback / Higher-Order Function", "Passing a custom metric or activation function directly as an argument.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Named `def` Functions", "Documented, multi-line metrics, activations, and preprocessors."),
        AiClassificationItem("Anonymous `lambda` Functions", "Inline sort keys like `key=lambda x: x[1]` for top-k ranking.")
      ),
      workingPrinciples = "Inputs -> Validated Pure Computation -> Typed Output Tuple/Scalar.",
      architectureComponents = "Preprocessing Fn -> Model Forward Fn -> Metric Scoring Fn.",
      syntax = """def softmax(logits: list[float]) -> list[float]:
    exps = [math.exp(x - max(logits)) for x in logits]
    s = sum(exps)
    return [e / s for e in exps]""",
      exampleSummary = "Write numerically stable `softmax()` and `top_k_predictions()` reusable AI functions.",
      workingProgram = """# Numerically Stable Softmax & Top-K Selector Functions
import math

def softmax(logits):
    shift = max(logits)
    exps = [math.exp(x - shift) for x in logits]
    total = sum(exps)
    return [e / total for e in exps]

def top_k(labels, probs, k=2):
    ranked = sorted(zip(labels, probs), key=lambda pair: pair[1], reverse=True)
    return ranked[:k]

classes = ["Cat", "Dog", "Fox", "Wolf"]
raw_logits = [1.2, 3.5, 0.4, 2.8]
probs = softmax(raw_logits)
print("Top-2:", [(lbl, round(p, 3)) for lbl, p in top_k(classes, probs, k=2)])""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python functions_ai.py` to test stable Softmax and Top-K ranking.",
      sampleInput = "raw_logits=[1.2, 3.5, 0.4, 2.8]",
      sampleStdin = "",
      expectedOutput = "Top-2: [('Dog', 0.619), ('Wolf', 0.307)]",
      lineByLineExplanation = listOf(
        AiLineExplanation("shift = max(logits)", "Subtracts max logit before `exp()` to prevent floating overflow (`exp(1000)` crash!)."),
        AiLineExplanation("key=lambda pair: pair[1]", "Uses a lambda function to sort `(label, probability)` pairs descending.")
      ),
      realWorldApplications = listOf("Neural multi-class Softmax output layers", "LLM Top-K / Top-P token sampling"),
      advantages = listOf("Unit testable, reusable, eliminates duplicate metric formulas"),
      disadvantages = listOf("Mutable default argument bugs (`def fn(arr=[])`) corrupt shared histories silently"),
      practicalUseCases = listOf("Building clean metric modules (`precision`, `recall`, `f1`)"),
      importantNotes = listOf("Subtracting `max(logits)` before `exp()` is standard numerical stabilization—mathematically identical output, zero overflow!", "Always use `cache=None` instead of `cache=[]` in function signatures."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why subtract `max(logits)` inside `softmax()`?", "Large positive logits like `exp(800)` overflow IEEE float64 (`OverflowError`), whereas subtracting `max(logits)` keeps all exponents `<= 0` cleanly."),
        AiLessonInterviewQa("Explain the Python mutable default argument trap.", "Default lists/dicts are created once when `def` executes, so mutating them inside the function leaks state across future calls.")
      ),
      practiceQuestions = listOf("Write an `argmax(probs)` function returning the winning class index.", "Verify `sum(softmax(raw_logits))` equals `1.0`."),
      mcqs = listOf(
        AiLessonMcq("Why subtract `max(logits)` before `math.exp` in Softmax?", listOf("Invert probabilities", "Prevent exponential floating-point overflow cleanly", "Sort labels alphabetically", "Speed up strings"), 1, "Shifting logits keeps exponents `<= 0` while yielding identical probabilities."),
        AiLessonMcq("Which default parameter signature is safe in Python?", listOf("def log(items=[]):", "def log(items=None):", "def log(cache={}):", "None of these"), 1, "Use `None` and initialize inside the function body.")
      )
    ),
    AiLesson(
      id = "ai_t_057", number = 57, module = AiModule.MODULE_4, level = AiLevel.BEGINNER,
      topicName = "Object-Oriented Programming",
      introduction = "Frameworks like PyTorch (`nn.Module`) and Scikit-learn (`BaseEstimator`) wrap stateful weights, preprocessors, and inference steps inside Python classes.",
      definition = "Object-Oriented Programming (OOP) organizes code into classes bundling persistent attributes (learned weights, scalers) and methods (`fit`, `predict`, `forward`) with inheritance and polymorphism.",
      detailedExplanation = "Notice Scikit-learn's universal Estimator pattern: every classifier or scaler implements `.fit(X, y)` to store learned parameters in `self`, and `.predict(X)` or `.transform(X)` to apply them cleanly to test data. Similarly, PyTorch models subclass `nn.Module` and override `forward(self, x)`.",
      completeConceptInfo = "Key OOP win for AI: Encapsulating fitted training statistics (`self.mean_`, `self.std_`) prevents training/test leakage automatically!",
      importantTerminology = listOf(
        AiTermItem("Encapsulation (`self`)", "Storing fitted model parameters safely inside each model instance."),
        AiTermItem("Estimator API (`fit`/`predict`)", "Consistent object interface shared across diverse ML models.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Stateful Transformers (`StandardScaler`)", "Store `mean`/`std` during `fit`, reuse during `transform`."),
        AiClassificationItem("Predictive Estimators (`nn.Module`)", "Store layers/weights, run `forward`/`predict`.")
      ),
      workingPrinciples = "Instantiate Model -> Call `.fit(train)` storing learned state -> Call `.predict(test)` without refitting.",
      architectureComponents = "Class BaseModel -> Subclass LinearRegressor / Classifier -> Instance Weights & Methods.",
      syntax = """class SimpleScaler:
    def fit(self, data): ...
    def transform(self, data): ...""",
      exampleSummary = "Build a Scikit-learn style `MiniStandardScaler` class implementing `fit()`, `transform()`, and `fit_transform()`.",
      workingProgram = """# Scikit-Learn Style OOP Transformer Class
import math

class MiniStandardScaler:
    def __init__(self):
        self.mean_ = None
        self.std_ = None

    def fit(self, data):
        self.mean_ = sum(data) / len(data)
        var = sum((x - self.mean_) ** 2 for x in data) / len(data)
        self.std_ = math.sqrt(var) or 1.0
        return self

    def transform(self, data):
        if self.mean_ is None:
            raise RuntimeError("Call fit() before transform()!")
        return [round((x - self.mean_) / self.std_, 3) for x in data]

scaler = MiniStandardScaler().fit([10.0, 20.0, 30.0])
print("Train Scaled:", scaler.transform([10.0, 20.0, 30.0]))
print("Test Scaled (using train stats!):", scaler.transform([25.0, 35.0]))""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python oop_ai.py` to test stateful `fit()` followed by unseen `transform()`.",
      sampleInput = "Train=[10,20,30], Test=[25,35]",
      sampleStdin = "",
      expectedOutput = """Train Scaled: [-1.225, 0.0, 1.225]
Test Scaled (using train stats!): [0.612, 1.837]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("self.mean_, self.std_", "Stores fitted training statistics securely inside object instance."),
        AiLineExplanation("if self.mean_ is None:", "Guards against calling `transform` prior to `fit`."),
        AiLineExplanation("scaler.transform([25.0, 35.0])", "Reuses training mean/std accurately on unseen test records.")
      ),
      realWorldApplications = listOf("PyTorch `torch.nn.Module` neural architectures", "Scikit-learn custom `Pipeline` transformers"),
      advantages = listOf("Clean separation of training state (`fit`) and production serving (`predict`/`transform`)"),
      disadvantages = listOf("Deep inheritance hierarchies can obscure tensor flow—prefer shallow clean composition"),
      practicalUseCases = listOf("Packaging custom feature extractors for production pipelines"),
      importantNotes = listOf("Why does Scikit-learn trail learned attributes with `_` (e.g., `self.mean_`)? Convention marking parameters learned ONLY after `.fit()`!", "Prefer composition over deep inheritance chains."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why does Scikit-learn separate `.fit(X_train)` and `.transform(X_test)`?", "So scaling statistics learned strictly from training data are frozen and reused on validation/test sets, preventing data leakage."),
        AiLessonInterviewQa("What method do custom PyTorch neural networks override inside `nn.Module`?", "`forward(self, x)` defining forward tensor computation while PyTorch builds the backward autograd graph automatically.")
      ),
      practiceQuestions = listOf("Add `fit_transform(self, data)` method to `MiniStandardScaler`.", "Add `inverse_transform(self, z_data)` restoring original scale."),
      mcqs = listOf(
        AiLessonMcq("In Scikit-learn convention, what does a trailing underscore like `coef_` indicate?", listOf("Syntax error", "Attribute learned from data during `.fit()`", "Private C++ pointer", "Constant hyperparameter"), 1, "Trailing underscores mark attributes populated after calling `.fit()`."),
        AiLessonMcq("Why must `scaler.fit()` run ONLY on `X_train` and NOT `X_test`?", listOf("Test data lacks floats", "Prevent test-set distribution leakage into training scaling", "fit() deletes test files", "It saves 1 line"), 1, "Fitting on combined train+test leaks unseen test statistics.")
      )
    ),
    AiLesson(
      id = "ai_t_058", number = 58, module = AiModule.MODULE_4, level = AiLevel.BEGINNER,
      topicName = "Lists and Dictionaries",
      introduction = "Every tokenized prompt, NLP vocabulary table, JSON API payload, and confusion counter runs on Python Lists and Dictionaries.",
      definition = "A Python `list` is an ordered, mutable dynamic array storing feature sequences or batches, while a `dict` is an O(1) hash map storing key-value lookups like token-to-ID vocabularies, hyperparameters, and model metrics.",
      detailedExplanation = "Before training any NLP model or LLM, text words convert to integer IDs via a `vocab: dict[str, int]` and reverse back via `id_to_token: dict[int, str]`. Similarly, structured LLM function calls and dataset records arrive as nested `dict` and `list` JSON trees.",
      completeConceptInfo = "Time complexity awareness: `list` indexing `arr[i]` is O(1) and membership `x in list` is O(n); `dict` key lookup `d[key]` is average O(1)!",
      importantTerminology = listOf(
        AiTermItem("Vocabulary Mapping (`stoi` / `itos`)", "Dictionaries mapping string tokens <-> integer indices for embedding lookup."),
        AiTermItem("`defaultdict` / `Counter`", "Standard dictionary helpers avoiding manual key-missing initialization boilerplate.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Ordered Sequence (`list`)", "Batches, token sequences, epoch loss histories."),
        AiClassificationItem("Key-Value Index (`dict`)", "Token vocabularies, label encoders, JSON tool schemas.")
      ),
      workingPrinciples = "Hash keys once for instant O(1) lookup rather than linear array scanning.",
      architectureComponents = "Raw Tokens List -> `word_to_id` Dict -> Integer Token Sequence -> Model Embedding Table.",
      syntax = """vocab = {word: idx for idx, word in enumerate(sorted(set(words)))}
token_ids = [vocab.get(w, vocab["<UNK>"]) for w in sentence.split()]""",
      exampleSummary = "Build an NLP vocabulary encoder/decoder (`encode` / `decode`) handling unknown out-of-vocabulary words safely.",
      workingProgram = """# NLP Vocabulary Mapping with Lists and Dictionaries
corpus = ["ai learns patterns", "python powers ai models"]
words = sorted({w for doc in corpus for w in doc.split()})
vocab = {"<UNK>": 0, **{w: idx for idx, w in enumerate(words, start=1)}}
inv_vocab = {idx: w for w, idx in vocab.items()}

text = input().strip().lower() or "ai powers future models"
encoded = [vocab.get(w, 0) for w in text.split()]
decoded = " ".join(inv_vocab[i] for i in encoded)

print("Vocab:", vocab)
print(f"Input: '{text}' -> IDs: {encoded} -> Decoded: '{decoded}'")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python lists_dicts_ai.py` and enter words to see encoding & `<UNK>` handling.",
      sampleInput = "ai powers future models",
      sampleStdin = "ai powers future models",
      expectedOutput = """Vocab: {'<UNK>': 0, 'ai': 1, 'learns': 2, 'models': 3, 'patterns': 4, 'powers': 5, 'python': 6}
Input: 'ai powers future models' -> IDs: [1, 5, 0, 3] -> Decoded: 'ai powers <UNK> models'""",
      lineByLineExplanation = listOf(
        AiLineExplanation("{w: idx for idx, w in enumerate(words, start=1)}", "Dictionary comprehension assigning integer IDs while reserving `0` for `<UNK>`."),
        AiLineExplanation("vocab.get(w, 0)", "Safely maps unseen word `'future'` to `<UNK>` index `0` instead of crashing with `KeyError`.")
      ),
      realWorldApplications = listOf("LLM Tokenizer vocabularies", "Label encoding categorical columns", "Parsing JSON REST payloads"),
      advantages = listOf("O(1) instant dictionary lookup scales to 100k+ token vocabularies"),
      disadvantages = listOf("Dictionary keys must be immutable hashable types (`str`, `int`, `tuple`, never `list`)"),
      practicalUseCases = listOf("Building token encoders and counting class imbalances"),
      importantNotes = listOf("Prefer `.get(key, default)` over `d[key]` on untrusted user inputs or out-of-vocab words.", "Never slice huge lists inside tight loops unnecessarily."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How do you prevent `KeyError` when encoding unseen test words in NLP?", "Reserve an `<UNK>` (unknown) token ID and look up words via `vocab.get(word, unk_id)`."),
        AiLessonInterviewQa("What is the average time complexity of `vocab[word]` vs scanning a list?", "Dictionary hash lookup is O(1) constant time, whereas list scanning is O(n) linear time.")
      ),
      practiceQuestions = listOf("Count word frequencies using `collections.Counter`.", "Add `<PAD>` token at index `0` and `<UNK>` at index `1`."),
      mcqs = listOf(
        AiLessonMcq("Which dictionary method safely avoids `KeyError` when a token is missing?", listOf("vocab.find(k)", "vocab.get(k, unk_id)", "vocab.pop_all()", "vocab.index(k)"), 1, "`.get(key, default)` returns the fallback default cleanly."),
        AiLessonMcq("Which Python data type can serve as a dictionary key?", listOf("list", "dict", "tuple of strings/ints", "set"), 2, "Only immutable hashable types like `str`, `int`, and `tuple` can be dict keys.")
      )
    ),
    AiLesson(
      id = "ai_t_059", number = 59, module = AiModule.MODULE_4, level = AiLevel.BEGINNER,
      topicName = "File Handling",
      introduction = "Datasets arrive in CSV/JSONL files and trained weights must save to disk—safe, streaming file I/O keeps AI workflows fast and leak-free.",
      definition = "File Handling in Python uses context managers (`with open(...) as f:`) and standard serializers (`json`, `csv`, `pathlib`) to safely read datasets, write experiment logs, and persist model configs.",
      detailedExplanation = "Using `with open(...)` guarantees files flush and close automatically even if exceptions occur mid-read. For large AI corpora (gigabytes of text), iterating line-by-line (`for line in f:`) streams JSONL records cleanly in constant memory instead of loading entire files with `.read()` and crashing RAM!",
      completeConceptInfo = "JSON Lines (`.jsonl` — one JSON object per line) is the standard format for LLM fine-tuning and evaluation datasets.",
      importantTerminology = listOf(
        AiTermItem("Context Manager (`with`)", "Guarantees safe automatic file handle closure upon block exit."),
        AiTermItem("JSONL Format", "Newline-delimited JSON objects ideal for streaming large training corpora.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Streaming Text/JSONL", "Reads huge corpora one record at a time (`O(1)` RAM)."),
        AiClassificationItem("Structured Serialization", "JSON metadata configs vs binary safetensors weights.")
      ),
      workingPrinciples = "Stream line -> Parse JSON/CSV -> Yield cleaned sample -> Auto-close file handle cleanly.",
      architectureComponents = "`pathlib.Path` -> `with open(..., encoding='utf-8')` -> Streaming Parser.",
      syntax = """# Safe UTF-8 JSONL streaming reader
with open(path, "r", encoding="utf-8") as f:
    for line in f:
        record = json.loads(line)""",
      exampleSummary = "Parse multi-line JSONL training records using `io.StringIO` / context manager without loading raw disk bloat.",
      workingProgram = """# Safe Streaming JSONL Dataset Parser (using with-context manager)
import io
import json

jsonl_stream = io.StringIO(
    '{"prompt": "Define AI", "label": "fundamentals"}\n'
    '{"prompt": "Explain ReLU", "label": "deep_learning"}\n'
    '{"prompt": "Define RAG", "label": "genai"}\n'
)

counts = {}
with jsonl_stream as f:
    for line in f:
        item = json.loads(line)
        lbl = item["label"]
        counts[lbl] = counts.get(lbl, 0) + 1
        print(f"Loaded [{lbl}]: {item['prompt']}")

print("Category Counts:", counts)""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`json`, `io`)"),
      executionInstructions = "Run `python file_handling_ai.py` to stream structured JSONL training pairs.",
      sampleInput = "3-line JSONL dataset stream",
      sampleStdin = "",
      expectedOutput = """Loaded [fundamentals]: Define AI
Loaded [deep_learning]: Explain ReLU
Loaded [genai]: Define RAG
Category Counts: {'fundamentals': 1, 'deep_learning': 1, 'genai': 1}""",
      lineByLineExplanation = listOf(
        AiLineExplanation("with jsonl_stream as f:", "Uses context-manager pattern ensuring clean resource release."),
        AiLineExplanation("for line in f: item = json.loads(line)", "Parses one record per line in constant RAM rather than loading giant arrays.")
      ),
      realWorldApplications = listOf("Loading Hugging Face / OpenAI fine-tuning `.jsonl` corpora", "Saving model hyperparams `config.json`"),
      advantages = listOf("Prevents out-of-memory crashes on huge datasets and prevents file descriptor leaks"),
      disadvantages = listOf("NEVER load untrusted `pickle` weights from unknown sources—`pickle` allows arbitrary code execution!"),
      practicalUseCases = listOf("Converting raw logs into clean `.jsonl` instruction pairs"),
      importantNotes = listOf("CRITICAL Security Rule: Prefer `safetensors` or `json` over Python `pickle` when loading external AI weights (`pickle` can run arbitrary malicious payloads)!", "Always pass `encoding='utf-8'` explicitly for multilingual text."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do LLM fine-tuning pipelines prefer `.jsonl` over a single giant `.json` array?", "`.jsonl` lets workers stream line-by-line or seek byte offsets in parallel without parsing an entire multi-GB JSON array into RAM."),
        AiLessonInterviewQa("Why is `safetensors` replacing legacy Python `pickle` `.pt` weights?", "Loading untrusted `pickle` files can execute arbitrary code on your machine; `safetensors` stores strictly validated numeric tensor buffers safely.")
      ),
      practiceQuestions = listOf("Filter and skip empty lines safely (`if not line.strip(): continue`).", "Serialize `counts` back out via `json.dumps`."),
      mcqs = listOf(
        AiLessonMcq("Why is `with open(path, encoding='utf-8') as f:` preferred over manual `open()` + `close()`?", listOf("Makes text bold", "Guarantees automatic closing even if an error interrupts reading", "Compresses images", "Runs on GPU"), 1, "Context managers ensure clean file closure under exceptions."),
        AiLessonMcq("Which AI weight format prevents arbitrary code execution vulnerabilities found in legacy `pickle`?", listOf("safetensors", "raw .exe", "zip bomb", "eval() strings"), 0, "`safetensors` strictly parses pure numeric buffers without running pickled opcodes.")
      )
    ),
    AiLesson(
      id = "ai_t_060", number = 60, module = AiModule.MODULE_4, level = AiLevel.BEGINNER,
      topicName = "Exception Handling",
      introduction = "Live AI systems face corrupted images, rate-limited LLM APIs, malformed JSON responses, and missing features—exception handling keeps services resilient.",
      definition = "Exception Handling uses `try`, `except`, `else`, `finally`, and custom `raise` assertions to catch specific runtime anomalies gracefully without crashing inference servers.",
      detailedExplanation = "Never swallow errors silently with bare `except:`! Always catch specific exceptions (`ValueError`, `ZeroDivisionError`, `json.JSONDecodeError`, `TimeoutError`), log context cleanly, and return structured fallbacks or retry transient network failures with exponential backoff.",
      completeConceptInfo = "Key AI pattern: Validate raw LLM JSON outputs inside `try/except json.JSONDecodeError` and trigger retry/repair cleanly.",
      importantTerminology = listOf(
        AiTermItem("Specific Exception Catch", "Handling exact error types (`except ValueError:`) without hiding keyboard interrupts or bugs."),
        AiTermItem("Graceful Degradation", "Returning a safe fallback prediction or abstention message instead of HTTP 500 crashes.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Input/Schema Errors", "`ValueError`, `KeyError`, `TypeError` caught at API ingress."),
        AiClassificationItem("Runtime/External Errors", "`JSONDecodeError`, `TimeoutError`, `ZeroDivisionError`.")
      ),
      workingPrinciples = "`try:` risky operation -> `except SpecificErr:` handle & recover -> `else:` run on clean success -> `finally:` cleanup always.",
      architectureComponents = "Incoming Payload -> Schema Validator -> Safe `try/except` Inference -> Structured Fallback.",
      syntax = """try:
    parsed = json.loads(llm_reply)
except json.JSONDecodeError as err:
    parsed = repair_or_fallback(llm_reply, err)""",
      exampleSummary = "Safely parse unpredictable model JSON strings and handle division/value anomalies cleanly.",
      workingProgram = """# Resilient AI Output Parser with Specific Exception Handling
import json

def parse_ai_response(raw_text):
    try:
        data = json.loads(raw_text)
        score = float(data["confidence"])
    except (json.JSONDecodeError, KeyError, ValueError) as exc:
        return {"status": "FALLBACK", "reason": type(exc).__name__, "confidence": 0.0}
    else:
        return {"status": "OK", "intent": data.get("intent", "unknown"), "confidence": score}

for sample in ['{"intent": "search", "confidence": 0.94}', '{bad_json', '{"intent": "chat"}']:
    print(parse_ai_response(sample))""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`json`)"),
      executionInstructions = "Run `python exceptions_ai.py` to test resilient JSON & schema fallback handling.",
      sampleInput = "3 sample payloads (valid, broken JSON, missing key)",
      sampleStdin = "",
      expectedOutput = """{'status': 'OK', 'intent': 'search', 'confidence': 0.94}
{'status': 'FALLBACK', 'reason': 'JSONDecodeError', 'confidence': 0.0}
{'status': 'FALLBACK', 'reason': 'KeyError', 'confidence': 0.0}""",
      lineByLineExplanation = listOf(
        AiLineExplanation("except (json.JSONDecodeError, KeyError, ValueError) as exc:", "Catches exact parsing/schema issues rather than using a dangerous blanket `except:`."),
        AiLineExplanation("return {\"status\": \"FALLBACK\", ...}", "Degrades gracefully with clear error metadata.")
      ),
      realWorldApplications = listOf("Parsing LLM structured tool outputs safely", "Handling API rate limits (HTTP 429) & GPU OOM fallbacks"),
      advantages = listOf("Prevents single bad user input or malformed packet from crashing batch jobs"),
      disadvantages = listOf("Overly broad `except Exception: pass` hides real bugs during development"),
      practicalUseCases = listOf("Writing production-grade inference wrappers"),
      importantNotes = listOf("NEVER write empty `except: pass`—at minimum log the exception type and message.", "In batch data loaders, count skipped corrupt rows cleanly."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why is bare `except:` considered bad practice in Python?", "It silently catches `KeyboardInterrupt`, `SystemExit`, and unexpected typos (`NameError`), masking real failures."),
        AiLessonInterviewQa("How do you make LLM JSON-mode parsers reliable in production?", "Wrap parsing in `try/except json.JSONDecodeError` plus schema validation (Pydantic), with bounded retry or safe fallback.")
      ),
      practiceQuestions = listOf("Clamp confidence outside `[0.0, 1.0]` by raising `ValueError`.", "Track total fallback counts across a batch."),
      mcqs = listOf(
        AiLessonMcq("Which `try` block clause runs ONLY when NO exception occurred?", listOf("finally", "except", "else", "raise"), 2, "The `else` block runs exclusively if the `try` suite completes cleanly."),
        AiLessonMcq("What happens if an LLM omits expected quotes inside a JSON reply?", listOf("Python compiles anyway", "json.loads raises JSONDecodeError which should be caught safely", "RAM deletes itself", "It converts to float"), 1, "Malformed JSON triggers `json.JSONDecodeError`.")
      )
    ),
    AiLesson(
      id = "ai_t_061", number = 61, module = AiModule.MODULE_4, level = AiLevel.BEGINNER,
      topicName = "Working with Libraries",
      introduction = "Modern AI engineering leverages Python's vast modular library ecosystem rather than reinventing linear algebra or tokenization from scratch.",
      definition = "Working with Libraries covers organizing reusable modules (`import`, `from ... import ...`), managing isolated virtual environments (`venv`), pinning reproducible `requirements.txt` versions, and inspecting installed packages.",
      detailedExplanation = "Importing libraries consistently—like `import numpy as np`, `import pandas as pd`, `import torch.nn as nn`—keeps code idiomatic across every team worldwide. Equally critical: installing packages inside a dedicated virtual environment prevents version collisions (like TensorFlow vs PyTorch CUDA mismatches) from breaking OS tools.",
      completeConceptInfo = "Key workflow: `python -m venv .venv` -> activate -> `pip install numpy scikit-learn` -> `pip freeze > requirements.txt`.",
      importantTerminology = listOf(
        AiTermItem("Virtual Environment (`venv`)", "Isolated directory holding project-specific Python binaries and library versions."),
        AiTermItem("Module Aliasing", "Standard shorthand names like `np`, `pd`, `plt`, `sns`, `F` (`torch.nn.functional`).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Standard Library", "Built-in modules (`math`, `json`, `statistics`, `collections`, `re`)."),
        AiClassificationItem("Third-Party AI Packages", "PyPI ecosystem (`numpy`, `pandas`, `scikit-learn`, `torch`, `transformers`).")
      ),
      workingPrinciples = "Isolate Environment -> Pin Exact Dependency Versions -> Import Only Needed Symbols Cleanly.",
      architectureComponents = "Project Root -> `.venv/` + `requirements.txt` -> Modular `src/` Imports.",
      syntax = """import math
from collections import Counter
from statistics import mean, stdev""",
      exampleSummary = "Demonstrate clean standard-library imports (`math`, `collections`, `statistics`) building an AI TF-style text analyzer.",
      workingProgram = """# Combining Multiple Python Standard Libraries Cleanly
import math
from collections import Counter
from statistics import mean

docs = [
    "machine learning builds predictive ai models",
    "deep learning trains neural networks for ai"
]
counts = Counter(word for doc in docs for word in doc.split())
lengths = [len(doc.split()) for doc in docs]

print("Top 3 Words:", counts.most_common(3))
print(f"Mean Doc Length={mean(lengths):.1f}, Log2 Vocab={math.log2(len(counts)):.2f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`, `collections`, `statistics`)"),
      executionInstructions = "Run `python working_libraries.py` to inspect clean multi-module composition.",
      sampleInput = "2 sample AI sentences",
      sampleStdin = "",
      expectedOutput = """Top 3 Words: [('learning', 2), ('ai', 2), ('machine', 1)]
Mean Doc Length=6.5, Log2 Vocab=3.46""",
      lineByLineExplanation = listOf(
        AiLineExplanation("from collections import Counter", "Imports specialized frequency histogram class cleanly."),
        AiLineExplanation("counts.most_common(3)", "Returns highest-frequency terms without writing manual sorting dictionaries.")
      ),
      realWorldApplications = listOf("Dockerizing reproducible AI microservices", "Multi-team notebook dependency sharing"),
      advantages = listOf("Eliminates 'works on my laptop' dependency crashes across deployments"),
      disadvantages = listOf("Wildcard `from mod import *` pollutes namespaces and causes subtle name shadowing"),
      practicalUseCases = listOf("Setting up every new Python AI repository cleanly"),
      importantNotes = listOf("Never name your script `numpy.py` or `torch.py`! Doing so shadows the real installed library during `import`.", "Pin package versions before sharing projects."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What bug occurs if you save your file as `random.py` or `torch.py`?", "Python searches the current working directory first on `sys.path`, importing your own script instead of the real library (circular import error)."),
        AiLessonInterviewQa("Why are virtual environments mandatory in AI projects?", "Different AI projects often require incompatible versions of NumPy, CUDA, or Transformers; `venv` isolates them cleanly.")
      ),
      practiceQuestions = listOf("Print unique vocabulary count `len(counts)`.", "Check package presence gracefully using `try: import numpy as np except ImportError:`."),
      mcqs = listOf(
        AiLessonMcq("Why should you NEVER name your Python file `math.py` or `sklearn.py`?", listOf("OS bans those filenames", "It shadows the real installed module on `import`", "Python runs 10x slower", "Strings turn into bytes"), 1, "Local filenames take precedence on `sys.path`, shadowing official packages."),
        AiLessonMcq("Why avoid `from library import *` in production AI code?", listOf("Pollutes global scope and hides where symbols originate", "Prevents numeric division", "Deletes virtual environments", "Slows hardware GPUs"), 0, "Explicit imports preserve readability and prevent accidental name collisions.")
      )
    ),
    AiLesson(
      id = "ai_t_062", number = 62, module = AiModule.MODULE_4, level = AiLevel.BEGINNER,
      topicName = "AI Programming Best Practices",
      introduction = "Bridging notebook prototypes to dependable production AI systems requires engineering discipline around vectorization, leakage, logging, and testing.",
      definition = "AI Programming Best Practices encompass zero train/test data leakage, vectorized tensor computation, reproducible random seeds, structured evaluation logging, edge-case unit tests, and decoupled inference code.",
      detailedExplanation = "Top mistakes junior AI developers make: fitting scalers on the whole dataset before splitting, leaving magic hardcoded paths (`C:/Users/me/data.csv`), silently returning NaNs, and ignoring inference latency. Applying clean modular functions, relative paths, assert checks on shapes/NaNs, and fast baseline models first ensures trustworthy systems.",
      completeConceptInfo = "Checklist: 1) Baseline first, 2) Fixed seeds, 3) Strict split-before-fit, 4) NaN/shape assertions, 5) Modular inference function.",
      importantTerminology = listOf(
        AiTermItem("Data Leakage", "Inadvertently exposing validation/test distribution or future target clues during training."),
        AiTermItem("Vectorization", "Replacing slow Python loops with batched array math for 10x–100x speedups.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Correctness Practices", "Leakage prevention, unit tests, schema validation."),
        AiClassificationItem("Performance & Maintainability", "Vectorization, config separation, structured metric tracking.")
      ),
      workingPrinciples = "Split First -> Validate Shapes & NaNs -> Fit Strictly on Train -> Log Baseline Metrics -> Iterate.",
      architectureComponents = "Assert Schema -> Clean Split -> Seeded Pipeline -> Reproducible Evaluation Log.",
      syntax = """# Sanity-check tensor output for NaN/Inf bugs before saving
assert all(math.isfinite(v) for v in predictions), "Non-finite prediction detected!" """,
      exampleSummary = "Run an automated AI pipeline health validator verifying zero leakage, finite outputs, and shape alignment.",
      workingProgram = """# AI Best-Practice Pipeline Integrity Validator
import math

def validate_ai_batch(train_ids, test_ids, predictions):
    overlap = set(train_ids) & set(test_ids)
    assert not overlap, f"Data Leakage! Overlapping IDs: {overlap}"
    assert len(predictions) == len(test_ids), "Prediction count mismatch!"
    assert all(math.isfinite(p) for p in predictions), "NaN/Inf in predictions!"
    return f"ALL CHECKS PASSED: {len(test_ids)} clean test predictions verified."

print(validate_ai_batch(["id1", "id2", "id3"], ["id4", "id5"], [0.81, 0.14]))""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python best_practices_ai.py` to execute automated leakage and finiteness checks.",
      sampleInput = "Clean disjoint train/test IDs + finite predictions",
      sampleStdin = "",
      expectedOutput = "ALL CHECKS PASSED: 2 clean test predictions verified.",
      lineByLineExplanation = listOf(
        AiLineExplanation("overlap = set(train_ids) & set(test_ids)", "Verifies zero duplicate sample leakage between train and test sets."),
        AiLineExplanation("all(math.isfinite(p) ...)", "Catches silent `NaN` or `inf` numerical explosions immediately.")
      ),
      realWorldApplications = listOf("CI/CD quality gates for ML repositories", "Automated pre-deployment sanity suites"),
      advantages = listOf("Catches silent accuracy corruption before models ever ship to users"),
      disadvantages = listOf("Requires discipline during fast exploratory prototyping"),
      practicalUseCases = listOf("Writing automated smoke tests for every AI training repo"),
      importantNotes = listOf("Always build a simple baseline (e.g., Logistic Regression or heuristic) first before jumping to complex deep models!", "Check `set(train_ids) & set(test_ids)` on every dataset pipeline."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What is the single most destructive silent bug in tabular ML pipelines?", "Train-test Data Leakage (for instance fitting scalers/imputers before splitting, or including future target proxy columns)."),
        AiLessonInterviewQa("Why build a simple fast baseline before training a huge Transformer?", "It verifies your data pipeline end-to-end, spots label bugs instantly, and sets an accuracy/latency benchmark complex models must actually beat.")
      ),
      practiceQuestions = listOf("Test passing `float('nan')` or overlapping `'id2'` to verify assertion errors trigger loudly.", "Add probability range check `0.0 <= p <= 1.0`."),
      mcqs = listOf(
        AiLessonMcq("When should missing-value medians and feature scalers be computed?", listOf("On the entire dataset before splitting", "Strictly on the training split, then applied to test", "On the test set only", "Randomly per row"), 1, "Always fit preprocessing statistics strictly on `X_train`."),
        AiLessonMcq("Which check catches exploding gradients producing corrupted `NaN` predictions?", listOf("len(preds) > 0", "all(math.isfinite(p) for p in preds)", "type(preds) == list", "str(preds)"), 1, "`math.isfinite()` returns `False` for both `NaN` and `+/-Infinity`.")
      )
    )
  )
}
