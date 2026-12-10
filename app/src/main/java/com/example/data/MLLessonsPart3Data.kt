package com.example.data

import com.example.model.MLClassificationItem
import com.example.model.MLLesson
import com.example.model.MLLessonInterviewQa
import com.example.model.MLLessonMcq
import com.example.model.MLLevel
import com.example.model.MLLineExplanation
import com.example.model.MLModule

object MLLessonsPart3Data {

  val lessons: List<MLLesson> = listOf(
    // ==================== MODULE 4: PYTHON FOR MACHINE LEARNING (25-35) ====================
    MLLesson(
      id = "ml_t_25", number = 25, module = MLModule.MODULE_4, level = MLLevel.BEGINNER,
      topicName = "Introduction to Python",
      introduction = "Python is the universal language of Machine Learning pipelines, data preprocessing, model training, and production APIs.",
      definition = "Python is a high-level, interpreted, dynamically typed programming language created by Guido van Rossum (1991) prized for clean indentation-based readability and vast scientific libraries.",
      detailedExplanation = "While Python's pure interpreter runs slower than C++, ML libraries like NumPy, Scikit-learn, and PyTorch execute heavy numerical loops in compiled C/C++/CUDA under the hood—giving ML engineers fast C-level performance with concise Python syntax.",
      importantConcepts = listOf(
        "Indentation (4 spaces) defines code blocks instead of curly braces `{}`.",
        "Dynamic Typing: Variables bind directly to objects without type declarations.",
        "Scientific Stack: Seamless C/Fortran bindings power ML speed."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Python Script (.py)", "Automated batch scripts, APIs, and training jobs."),
        MLClassificationItem("Jupyter Notebook (.ipynb)", "Interactive cell-by-cell exploration and visualization.")
      ),
      syntax = """# Display Python runtime details
import sys
print("Python ready:", sys.version_info.major)""",
      exampleSummary = "Create and score a mini dataset dictionary using clean Python f-strings.",
      workingProgram = """model_name = "LinearRegression"
samples = 150
r2_score = 0.914

print(f"Model   : {model_name}")
print(f"Samples : {samples}")
print(f"R2 Score: {r2_score:.2f}")""",
      sampleInput = "model_name='LinearRegression', samples=150, r2_score=0.914",
      expectedOutput = """Model   : LinearRegression
Samples : 150
R2 Score: 0.91""",
      lineByLineExplanation = listOf(
        MLLineExplanation("model_name = \"LinearRegression\"", "Binds a string variable without explicit type keyword."),
        MLLineExplanation("print(f\"R2 Score: {r2_score:.2f}\")", "Uses an f-string format specifier `.2f` for 2 decimal places.")
      ),
      realWorldApplications = listOf(
        "End-to-end Scikit-learn, PyTorch, and FastAPI model serving scripts"
      ),
      advantages = listOf(
        "Beginner-friendly syntax and unmatched ecosystem of pre-built ML packages"
      ),
      disadvantages = listOf(
        "Pure Python nested `for` loops over millions of pixels are slow without NumPy vectorization"
      ),
      importantPoints = listOf(
        "Always prefer vectorized NumPy/Pandas calls over manual Python loops on large arrays.",
        "Consistent 4-space indentation prevents `IndentationError`."
      ),
      practicePrograms = listOf(
        "Print your name, target ML algorithm, and accuracy percentage using f-strings."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "If Python is slower than C++, why is it the top language for Machine Learning?",
          "Python acts as a clean glue interface around C/C++/CUDA kernels in NumPy, TensorFlow, and PyTorch, delivering high-speed computation with fast developer productivity."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "How does Python define code blocks inside functions, loops, and conditionals?",
          listOf("Curly braces { }", "begin ... end keywords", "Consistent indentation (spaces)", "Semicolons at every line"),
          2,
          "Python uses whitespace indentation rather than braces or begin/end blocks."
        )
      )
    ),
    MLLesson(
      id = "ml_t_26", number = 26, module = MLModule.MODULE_4, level = MLLevel.BEGINNER,
      topicName = "Variables and Data Types",
      introduction = "ML datasets hold integers (age), floats (accuracy), booleans (is_spam), and strings (city). Mapping Python types cleanly prevents preprocessing crashes.",
      definition = "A Variable is a named reference to an object in memory; Python's core scalar data types are `int`, `float`, `str`, `bool`, and `NoneType`.",
      detailedExplanation = "Python is dynamically typed—so `learning_rate = 0.01` automatically receives type `float`. Explicit casting (`int()`, `float()`, `str()`) turns raw CSV strings read from files into numbers ready for ML models.",
      importantConcepts = listOf(
        "`int`: whole counts (epochs, n_estimators).",
        "`float`: continuous measurements (learning_rate, loss).",
        "`bool`: True/False flags (fit_intercept=True).",
        "`str` and `None`: categorical text and missing placeholder."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Numeric Types", "int (100), float (0.001), complex (1+2j)."),
        MLClassificationItem("Boolean & Text", "bool (True/False), str ('Iris-setosa')."),
        MLClassificationItem("NoneType", "Represents missing or uninitialized value `None`.")
      ),
      syntax = """epochs = 50             # int
lr = 0.001              # float
model = "RandomForest"  # str
early_stop = True       # bool""",
      exampleSummary = "Inspect types and parse string CSV values safely into floats for model scoring.",
      workingProgram = """raw_hours = "4.5"
raw_passed = "1"

hours = float(raw_hours)
passed = bool(int(raw_passed))
bias = None

print("hours:", hours, type(hours).__name__)
print("passed:", passed, type(passed).__name__)
print("bias is None:", bias is None)""",
      sampleInput = "raw_hours='4.5', raw_passed='1'",
      expectedOutput = """hours: 4.5 float
passed: True bool
bias is None: True""",
      lineByLineExplanation = listOf(
        MLLineExplanation("float(raw_hours)", "Parses string '4.5' into floating-point 4.5."),
        MLLineExplanation("bool(int(raw_passed))", "Converts '1' -> 1 -> True (remember bool('0') is True, so convert int first!)."),
        MLLineExplanation("bias is None", "Uses identity operator `is` as standard PEP 8 check for None.")
      ),
      realWorldApplications = listOf(
        "Parsing raw string columns from CSV/JSON APIs into clean numeric types"
      ),
      advantages = listOf(
        "Concise variable creation speeds up exploratory coding"
      ),
      disadvantages = listOf(
        "Accidental string-vs-float mismatches trigger `TypeError` at runtime"
      ),
      importantPoints = listOf(
        "Use `type(var)` or `isinstance(var, float)` to verify data types.",
        "Always check `x is None` instead of `x == None`."
      ),
      practicePrograms = listOf(
        "Convert raw string `'0'` safely into `False` using `bool(int('0'))`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What does `bool('0')` return in Python, and why is it a bug risk?",
          "`bool('0')` returns `True` because any non-empty string is truthy in Python. Convert `'0'` to `int('0')` before casting to `bool`."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which expression accurately parses string `'0'` to boolean `False`?",
          listOf("bool('0')", "bool(int('0'))", "str(0)", "float('0')"),
          1,
          "int('0') becomes 0, and bool(0) evaluates to False."
        )
      )
    ),
    MLLesson(
      id = "ml_t_27", number = 27, module = MLModule.MODULE_4, level = MLLevel.BEGINNER,
      topicName = "Operators",
      introduction = "Calculating loss formulas, splitting dataset ratios, and filtering rows all rely on Python's arithmetic, comparison, logical, and membership operators.",
      definition = "Operators are special symbols in Python performing arithmetic (`+`, `-`, `*`, `/`, `//`, `**`, `%`), comparison (`==`, `!=`, `<`, `>`), logical (`and`, `or`, `not`), and membership (`in`, `not in`) operations.",
      detailedExplanation = "Pay special attention in ML to `/` (true float division: `3 / 2 == 1.5`), `//` (floor division for index splits: `100 // 5 == 20`), and `**` (exponentiation for squared error `(y - pred) ** 2`, NEVER `^` which is bitwise XOR!).",
      importantConcepts = listOf(
        "`**` computes powers (e.g., `error ** 2`), whereas `^` is bitwise XOR.",
        "`//` computes integer floor division for batch counts.",
        "`and` / `or` combine multi-column filtering rules cleanly."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Arithmetic", "+, -, *, / (float), // (floor), % (modulo), ** (power)."),
        MLClassificationItem("Relational & Logical", "==, !=, <, <=, >, >=, and, or, not."),
        MLClassificationItem("Membership & Identity", "in, not in, is, is not.")
      ),
      syntax = """mse = (actual - pred) ** 2
n_batches = total_rows // batch_size""",
      exampleSummary = "Calculate batch count, squared error, and eligibility rule filters using Python operators.",
      workingProgram = """total_rows = 105
batch_size = 32
full_batches = total_rows // batch_size
remainder = total_rows % batch_size

actual, pred = 80.0, 75.0
sq_err = (actual - pred) ** 2
eligible = (actual >= 50) and (sq_err <= 30)

print(f"Full batches={full_batches}, Remainder={remainder}")
print(f"Squared Error={sq_err}, Eligible={eligible}")""",
      sampleInput = "total_rows=105, batch_size=32, actual=80.0, pred=75.0",
      expectedOutput = """Full batches=3, Remainder=9
Squared Error=25.0, Eligible=True""",
      lineByLineExplanation = listOf(
        MLLineExplanation("total_rows // batch_size", "Computes 105 // 32 = 3 full mini-batches."),
        MLLineExplanation("total_rows % batch_size", "Finds 9 leftover samples in the final partial batch."),
        MLLineExplanation("(actual - pred) ** 2", "Computes (5.0)^2 = 25.0 using exponentiation `**`.")
      ),
      realWorldApplications = listOf(
        "Batch sizing in DataLoaders and filtering clean records in preprocessing"
      ),
      advantages = listOf(
        "Readable English logical keywords (`and`, `or`, `not`, `in`) minimize bugs"
      ),
      disadvantages = listOf(
        "Using `^` by mistake for squaring produces silent wrong numbers"
      ),
      importantPoints = listOf(
        "Always use `** 2` for squaring, never `^ 2`.",
        "Use `&` and `|` with parentheses in Pandas/NumPy boolean masks, `and`/`or` for Python scalars."
      ),
      practicePrograms = listOf(
        "Compute cube of residual error (10 - 7) ** 3."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What is the difference between `/` and `//` in Python 3?",
          "`/` performs true floating-point division (5 / 2 == 2.5), while `//` performs floor integer division (5 // 2 == 2)."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which Python expression correctly computes x squared?",
          listOf("x ^ 2", "x ** 2", "x // 2", "x % 2"),
          1,
          "In Python, `**` is the exponentiation operator; `^` is bitwise XOR."
        )
      )
    ),
    MLLesson(
      id = "ml_t_28", number = 28, module = MLModule.MODULE_4, level = MLLevel.BEGINNER,
      topicName = "Conditional Statements",
      introduction = "From threshold classification decisions to early-stopping triggers, conditional branching controls intelligent workflow choices.",
      definition = "Conditional statements (`if`, `elif`, `else`) evaluate boolean expressions to execute different code branches based on data values or metrics.",
      detailedExplanation = "In ML pipelines, conditionals map predicted probabilities to labels (e.g., `if prob >= 0.5`), bucket continuous credit scores into risk tiers, or choose validation strategies dynamically based on dataset size.",
      importantConcepts = listOf(
        "`if` checks primary condition; `elif` chains mutually exclusive cases; `else` catches remaining cases.",
        "Ternary conditional expression: `'Spam' if prob >= 0.5 else 'Ham'`."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Simple if-else", "Binary threshold classifier (Pass/Fail, Fraud/Normal)."),
        MLClassificationItem("if-elif-else Ladder", "Multi-tier bucketing (Low, Medium, High Risk).")
      ),
      syntax = """if score >= 0.8:
    tier = "High"
elif score >= 0.5:
    tier = "Medium"
else:
    tier = "Low" """,
      exampleSummary = "Convert model output probability into actionable loan risk decisions using an if-elif-else ladder.",
      workingProgram = """default_probs = [0.12, 0.45, 0.82]

for p in default_probs:
    if p >= 0.70:
        action = "Reject (High Risk)"
    elif p >= 0.35:
        action = "Manual Review"
    else:
        action = "Auto-Approve"
    print(f"Default Prob={p:.2f} -> {action}")""",
      sampleInput = "default_probs = [0.12, 0.45, 0.82]",
      expectedOutput = """Default Prob=0.12 -> Auto-Approve
Default Prob=0.45 -> Manual Review
Default Prob=0.82 -> Reject (High Risk)""",
      lineByLineExplanation = listOf(
        MLLineExplanation("if p >= 0.70:", "Routes high-risk applicants directly to rejection."),
        MLLineExplanation("elif p >= 0.35:", "Catches borderline cases for human review."),
        MLLineExplanation("else:", "Auto-approves low-risk probabilities below 0.35.")
      ),
      realWorldApplications = listOf(
        "Probability decision thresholds in medical triage and fraud engines"
      ),
      advantages = listOf(
        "Clean readable business rules layered on top of probabilistic ML outputs"
      ),
      disadvantages = listOf(
        "Deeply nested conditionals reduce code maintainability—prefer flat `elif` ladders"
      ),
      importantPoints = listOf(
        "Order threshold checks from highest to lowest (or lowest to highest) consistently.",
        "Classification thresholds do NOT always have to stay at 0.5—tune them for Precision/Recall!"
      ),
      practicePrograms = listOf(
        "Write an `if-elif-else` grader converting numeric exam score 0-100 into Grade A/B/C/F."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "How do conditional thresholds help tune Precision vs Recall in binary classification?",
          "Raising a decision threshold from 0.5 to 0.8 increases Precision (fewer false alarms) while lowering Recall, whereas lowering it catches more positives."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which keyword in Python chains an alternate condition when the initial `if` evaluates to False?",
          listOf("elseif", "elif", "otherwise", "case"),
          1,
          "Python uses `elif` (short for else if) for chained conditional checks."
        )
      )
    ),
    MLLesson(
      id = "ml_t_29", number = 29, module = MLModule.MODULE_4, level = MLLevel.BEGINNER,
      topicName = "Loops",
      introduction = "Training epochs, k-fold validation splits, and hyperparameter grid searches all iterate repeatedly using Python loops.",
      definition = "Loops (`for` and `while`) repeatedly execute a block of code either over items of a sequence (`for`) or until a stopping condition turns False (`while`).",
      detailedExplanation = "`for` loops iterate cleanly over datasets, epochs `range(1, epochs+1)`, or paired lists via `zip()` and `enumerate()`. `while` loops power convergence algorithms where you keep updating parameters until improvement drops below tolerance (`tol`). Also know Python List Comprehensions for concise transformations.",
      importantConcepts = listOf(
        "`for` + `enumerate()` yields `(index, value)` cleanly.",
        "`for` + `zip(y_true, y_pred)` pairs true and predicted items side-by-side.",
        "`break` exits early (used in Early Stopping); `continue` skips invalid rows."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("for Loop", "Definite iteration across sequences, ranges, or epochs."),
        MLClassificationItem("while Loop", "Condition-driven iteration until convergence tolerance."),
        MLClassificationItem("List Comprehension", "Compact `[expr for item in seq if cond]` pattern.")
      ),
      syntax = """for actual, pred in zip(y_true, y_pred):
    total_err += abs(actual - pred)""",
      exampleSummary = "Simulate an Early Stopping training loop using `enumerate`, `break`, and `continue`.",
      workingProgram = """epoch_losses = [0.95, 0.72, 0.55, 0.548, 0.549]
best_loss = float("inf")

for epoch, loss in enumerate(epoch_losses, start=1):
    improvement = best_loss - loss
    if epoch > 1 and improvement < 0.01:
        print(f"Epoch {epoch}: loss={loss:.3f} (no gain -> Early Stop!)")
        break
    best_loss = loss
    print(f"Epoch {epoch}: loss={loss:.3f} (saved best)")""",
      sampleInput = "epoch_losses = [0.95, 0.72, 0.55, 0.548, 0.549]",
      expectedOutput = """Epoch 1: loss=0.950 (saved best)
Epoch 2: loss=0.720 (saved best)
Epoch 3: loss=0.550 (saved best)
Epoch 4: loss=0.548 (no gain -> Early Stop!)""",
      lineByLineExplanation = listOf(
        MLLineExplanation("enumerate(epoch_losses, start=1)", "Tracks 1-based epoch count alongside loss value."),
        MLLineExplanation("if epoch > 1 and improvement < 0.01: break", "Halts training early once improvement stalls, preventing overfitting.")
      ),
      realWorldApplications = listOf(
        "Epoch training loops in PyTorch and hyperparameter cross-validation loops"
      ),
      advantages = listOf(
        "Clean iterator protocol (`zip`, `enumerate`, list comprehensions) avoids off-by-one index bugs"
      ),
      disadvantages = listOf(
        "Iterating element-by-element over giant matrices in pure Python is slow compared to NumPy"
      ),
      importantPoints = listOf(
        "Never write `for i in range(len(arr))` when `for item in arr:` or `enumerate()` works cleaner.",
        "Always ensure `while` loops move toward termination to avoid infinite loops."
      ),
      practicePrograms = listOf(
        "Use `zip(y_true, y_pred)` to count how many predictions match true labels."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What does `zip(X, y)` do in a Machine Learning loop?",
          "`zip()` pairs each element from X with the corresponding element at the same position in y so you can process sample-label pairs together cleanly."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which built-in Python function returns both the index and element while looping over a list?",
          listOf("range()", "enumerate()", "zip()", "len()"),
          1,
          "enumerate(iterable) yields pairs of (index, element)."
        )
      )
    ),
    MLLesson(
      id = "ml_t_30", number = 30, module = MLModule.MODULE_4, level = MLLevel.BEGINNER,
      topicName = "Functions",
      introduction = "Reusable Python functions keep preprocessing, evaluation metrics, and prediction pipelines modular and bug-free.",
      definition = "A Function in Python is a reusable named block defined with `def` (or an anonymous `lambda`) that accepts input parameters, performs work, and optionally returns computed values.",
      detailedExplanation = "Good ML code splits tasks into focused functions like `clean_data(df)`, `compute_rmse(y_true, y_pred)`, and `evaluate_model(model, X_test, y_test)`. Functions support default arguments (`threshold=0.5`), keyword arguments, and multiple return values packed as tuples.",
      importantConcepts = listOf(
        "`def` defines named reusable logic; `return` hands back outputs.",
        "Default & keyword parameters make configs readable (`split_data(data, test_ratio=0.2)`).",
        "`lambda` functions create concise one-line keys for sorting or Pandas `.apply()`."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("User-Defined Function (def)", "Standard modular multi-line function with docstring."),
        MLClassificationItem("Lambda Function", "Anonymous one-line function `lambda x: x ** 2`.")
      ),
      syntax = """def compute_mae(y_true, y_pred):
    errors = [abs(a - p) for a, p in zip(y_true, y_pred)]
    return sum(errors) / len(errors)""",
      exampleSummary = "Write a reusable metric function returning both MAE and MSE together.",
      workingProgram = """def regression_metrics(y_true, y_pred):
    n = len(y_true)
    mae = sum(abs(a - p) for a, p in zip(y_true, y_pred)) / n
    mse = sum((a - p) ** 2 for a, p in zip(y_true, y_pred)) / n
    return mae, mse

actual = [10, 20, 30]
predicted = [12, 18, 33]
mae_val, mse_val = regression_metrics(actual, predicted)
print(f"MAE={mae_val:.2f}, MSE={mse_val:.2f}")""",
      sampleInput = "actual=[10, 20, 30], predicted=[12, 18, 33]",
      expectedOutput = """MAE=2.33, MSE=5.67""",
      lineByLineExplanation = listOf(
        MLLineExplanation("def regression_metrics(y_true, y_pred):", "Encapsulates error computation in a reusable function."),
        MLLineExplanation("return mae, mse", "Returns both metrics as a tuple unpacked cleanly by the caller.")
      ),
      realWorldApplications = listOf(
        "Custom Scikit-learn transformer helpers and evaluation metric wrappers"
      ),
      advantages = listOf(
        "Avoids duplicated metric formulas across notebooks and scripts"
      ),
      disadvantages = listOf(
        "Beware Python's mutable default parameter trap (`def f(x=[])` shares one list across calls!)"
      ),
      importantPoints = listOf(
        "Always use `None` instead of `[]` or `{}` as a default parameter value.",
        "Return computed objects rather than mutating globals silently."
      ),
      practicePrograms = listOf(
        "Add RMSE (`math.sqrt(mse)`) as a 3rd returned value from `regression_metrics`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What is wrong with `def add_feature(name, cols=[])` in Python?",
          "Default mutable objects like `[]` are created once when the function is defined, so every subsequent call mutates the same shared list. Use `cols=None` instead."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which keyword creates a short one-line anonymous function in Python?",
          listOf("func", "lambda", "inline", "def"),
          1,
          "`lambda args: expression` creates an anonymous inline function."
        )
      )
    ),
    MLLesson(
      id = "ml_t_31", number = 31, module = MLModule.MODULE_4, level = MLLevel.BEGINNER,
      topicName = "Lists, Tuples and Dictionaries",
      introduction = "Python's three primary built-in containers organize dataset records, fixed shapes, and labeled configuration maps.",
      definition = "A List (`[]`) is ordered and mutable; a Tuple (`()`) is ordered and immutable; a Dictionary (`{k: v}`) is an O(1) hash map storing key-value pairs.",
      detailedExplanation = "In ML scripts, Lists store collected metric histories (`loss_history.append(loss)`), Tuples hold fixed image dimensions or matrix shapes `(28, 28, 3)` and `(X_train, X_test)` splits, and Dictionaries store hyperparameters (`params = {'max_depth': 5, 'n_estimators': 100}`) or category-to-integer label encodings.",
      importantConcepts = listOf(
        "List `[]`: Mutable ordered sequence supporting slicing `arr[:3]` and comprehensions.",
        "Tuple `()`: Immutable ordered sequence used for matrix shapes and unpacking.",
        "Dictionary `{}`: Fast O(1) key lookup for configs and label maps."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("List (Mutable)", "Stores dynamic collections of rows, losses, predictions."),
        MLClassificationItem("Tuple (Immutable)", "Guarantees fixed dimensions `(rows, cols)` won't change accidentally."),
        MLClassificationItem("Dictionary (Key-Value)", "Maps feature names, class labels, or hyperparameters in O(1) time.")
      ),
      syntax = """label_map = {"Fail": 0, "Pass": 1}
shape = (100, 5)
history = [0.8, 0.5, 0.3]""",
      exampleSummary = "Encode categorical labels with a Dictionary, store scores in a List, and pack dataset shape as a Tuple.",
      workingProgram = """raw_labels = ["Cat", "Dog", "Cat", "Bird"]
encoder = {"Cat": 0, "Dog": 1, "Bird": 2}
encoded = [encoder[lbl] for lbl in raw_labels]

dataset_shape = (len(raw_labels), 3)
print("Encoded classes:", encoded)
print("Fixed shape tuple:", dataset_shape)
print("Lookup 'Unknown':", encoder.get("Fox", -1))""",
      sampleInput = "raw_labels = ['Cat', 'Dog', 'Cat', 'Bird']",
      expectedOutput = """Encoded classes: [0, 1, 0, 2]
Fixed shape tuple: (4, 3)
Lookup 'Unknown': -1""",
      lineByLineExplanation = listOf(
        MLLineExplanation("encoder = {\"Cat\": 0, ...}", "Dictionary mapping text labels into integer IDs."),
        MLLineExplanation("[encoder[lbl] for lbl in raw_labels]", "Builds a new Python list of encoded integers."),
        MLLineExplanation("encoder.get(\"Fox\", -1)", "Safely retrieves a fallback `-1` without raising `KeyError`.")
      ),
      realWorldApplications = listOf(
        "Hyperparameter grids (`param_grid = {'C': [0.1, 1, 10]}`)",
        "Word-to-index token vocabularies in NLP"
      ),
      advantages = listOf(
        "Dictionaries give instant O(1) token/label lookup regardless of size"
      ),
      disadvantages = listOf(
        "Python lists store pointers to boxed objects, using more memory than dense NumPy arrays"
      ),
      importantPoints = listOf(
        "Use `dict.get(key, default)` to safely handle unseen categories at test time.",
        "Remember: single-element tuples need a trailing comma: `(42,)`."
      ),
      practicePrograms = listOf(
        "Invert `encoder` into a `decoder` dictionary mapping `{0: 'Cat', ...}`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "When should you prefer a Tuple over a List in Python?",
          "Use a Tuple when data must remain constant (such as tensor shapes or RGB color constants) or when using the sequence as a dictionary key."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which Python container prevents modification after creation and is commonly used for array `.shape`?",
          listOf("List", "Dictionary", "Tuple", "Set"),
          2,
          "Tuples are immutable ordered sequences, making them ideal for fixed shapes like `(150, 4)`."
        )
      )
    ),
    MLLesson(
      id = "ml_t_32", number = 32, module = MLModule.MODULE_4, level = MLLevel.BEGINNER,
      topicName = "Sets",
      introduction = "Finding unique categories in a messy column or comparing training vs test IDs for accidental overlap takes one instant operation with Sets.",
      definition = "A Set (`{a, b}` or `set()`) is an unordered collection of unique hashable elements supporting fast O(1) membership checks and mathematical set algebra (`union`, `intersection`, `difference`).",
      detailedExplanation = "In ML data auditing, Sets instantly extract distinct categorical labels (`set(df['city'])`), count vocabulary size in NLP bag-of-words, and verify zero data leakage between `train_ids` and `test_ids` using `train_ids.intersection(test_ids)`.",
      importantConcepts = listOf(
        "Automatically deduplicates items.",
        "`x in my_set` runs in O(1) average time vs O(N) in a List.",
        "Operators: `|` union, `&` intersection, `-` difference."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("set", "Mutable collection of unique elements."),
        MLClassificationItem("frozenset", "Immutable hashable set usable as dictionary key.")
      ),
      syntax = """unique_labels = set(labels)
overlap = set(train_ids) & set(test_ids)""",
      exampleSummary = "Audit dataset uniqueness and check for train-test ID leakage using Python Sets.",
      workingProgram = """train_ids = {101, 102, 103, 104}
test_ids = {104, 105, 106}

leakage = train_ids & test_ids
all_unique = sorted(train_ids | test_ids)
train_only = sorted(train_ids - test_ids)

print("Unique classes count:", len(set(["A", "B", "A", "C"])))
print("Train/Test ID overlap (leakage!):", leakage)
print("Clean train-only IDs:", train_only)""",
      sampleInput = "train_ids={101,102,103,104}, test_ids={104,105,106}",
      expectedOutput = """Unique classes count: 3
Train/Test ID overlap (leakage!): {104}
Clean train-only IDs: [101, 102, 103]""",
      lineByLineExplanation = listOf(
        MLLineExplanation("train_ids & test_ids", "Finds shared ID 104 present in both splits (data leakage)."),
        MLLineExplanation("train_ids - test_ids", "Removes overlapping test ID 104 cleanly from training IDs.")
      ),
      realWorldApplications = listOf(
        "Validating zero user/patient overlap between train and test splits",
        "Measuring Jaccard similarity between text documents"
      ),
      advantages = listOf(
        "Fastest clean way to deduplicate items or compute intersections"
      ),
      disadvantages = listOf(
        "Sets are unordered and do not support index access like `s[0]`"
      ),
      importantPoints = listOf(
        "Create an empty set with `set()`, NEVER `{}` (which creates an empty dictionary!)."
      ),
      practicePrograms = listOf(
        "Compute Jaccard similarity `len(a & b) / len(a | b)` for two word sets."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "How do you create an empty set vs an empty dictionary in Python?",
          "`set()` creates an empty set, whereas `{}` creates an empty dictionary."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which Set operation checks whether any user ID appears in BOTH `train_ids` and `test_ids`?",
          listOf("train_ids - test_ids", "train_ids & test_ids", "train_ids + test_ids", "train_ids[0]"),
          1,
          "Set intersection (`&`) returns elements present in both sets."
        )
      )
    ),
    MLLesson(
      id = "ml_t_33", number = 33, module = MLModule.MODULE_4, level = MLLevel.BEGINNER,
      topicName = "File Handling",
      introduction = "Machine Learning pipelines constantly read raw CSV/JSON logs and save trained models or prediction reports to disk.",
      definition = "File Handling in Python lets programs open, read, parse, and write external files cleanly using context managers (`with open(...) as f:`).",
      detailedExplanation = "Always wrap file I/O inside a `with` block so Python automatically closes file handles even if an error occurs. Python's built-in `csv` and `json` modules handle tabular logs and model metadata cleanly without external dependencies.",
      importantConcepts = listOf(
        "`with open(path, mode, encoding='utf-8') as f:` prevents leaked file handles.",
        "Modes: `'r'` read, `'w'` overwrite write, `'a'` append.",
        "`csv.DictReader` parses headered rows as clean dictionaries."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Text & CSV Files", "Human-readable tables parsed via `open()` or `csv` module."),
        MLClassificationItem("JSON Files", "Structured model configs & hyperparameters parsed via `json`."),
        MLClassificationItem("Binary Model Files", "Serialized weights saved via `pickle` or `joblib` (`'wb'`/`'rb'`).")
      ),
      syntax = """with open("data.csv", "r", encoding="utf-8") as f:
    for line in f:
        print(line.strip())""",
      exampleSummary = "Parse an in-memory CSV string stream using `io.StringIO` and `csv.DictReader` just like reading a file.",
      workingProgram = """import csv
import io

csv_text = "student,hours,score\nAsha,6,88\nRavi,3,54\nMeera,8,95"
reader = csv.DictReader(io.StringIO(csv_text))

scores = []
for row in reader:
    score = int(row["score"])
    scores.append(score)
    print(f"{row['student']} studied {row['hours']}h -> {score}")

print(f"Average score from CSV: {sum(scores)/len(scores):.1f}")""",
      sampleInput = "3-row CSV text with columns: student, hours, score",
      expectedOutput = """Asha studied 6h -> 88
Ravi studied 3h -> 54
Meera studied 8h -> 95
Average score from CSV: 79.0""",
      lineByLineExplanation = listOf(
        MLLineExplanation("io.StringIO(csv_text)", "Simulates an open text file stream cleanly in memory."),
        MLLineExplanation("csv.DictReader(...)", "Reads each row as a dictionary keyed by column header name."),
        MLLineExplanation("int(row[\"score\"])", "Casts CSV text string into an integer for averaging.")
      ),
      realWorldApplications = listOf(
        "Streaming large log files line-by-line that don't fit into RAM",
        "Exporting model metrics JSON reports during automated training runs"
      ),
      advantages = listOf(
        "Zero external dependencies required for lightweight CSV/JSON parsing"
      ),
      disadvantages = listOf(
        "Manual row loops are slower than `pandas.read_csv()` for multi-megabyte tables"
      ),
      importantPoints = listOf(
        "Always specify `encoding='utf-8'` when reading text datasets.",
        "Only load trusted `.pkl`/`.joblib` files—never unpickle untrusted user uploads."
      ),
      practicePrograms = listOf(
        "Filter and print only students whose CSV `score` is >= 80."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why is `with open(...)` safer than calling `f = open(...)` and `f.close()` manually?",
          "The `with` context manager guarantees the file descriptor closes automatically even if an exception occurs mid-read or mid-write."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which file open mode adds new rows to the end of an existing log file without erasing prior contents?",
          listOf("'w'", "'r'", "'a'", "'x'"),
          2,
          "`'a'` opens a file in append mode, preserving existing content."
        )
      )
    ),
    MLLesson(
      id = "ml_t_34", number = 34, module = MLModule.MODULE_4, level = MLLevel.BEGINNER,
      topicName = "Exception Handling",
      introduction = "Real-world datasets contain corrupted strings, missing files, or zero-division edge cases. Exception Handling keeps your ML pipeline resilient instead of crashing.",
      definition = "Exception Handling uses `try`, `except`, `else`, and `finally` blocks to catch and recover gracefully from runtime errors.",
      detailedExplanation = "Catch specific exception types (`ValueError`, `ZeroDivisionError`, `FileNotFoundError`) rather than bare `except:` blocks that mask bugs. In ML APIs, exception handling validates bad JSON payloads and returns clear HTTP 400 errors rather than crashing the server.",
      importantConcepts = listOf(
        "`try`: Code that might fail.",
        "`except SpecificError`: Recovery handler.",
        "`finally`: Cleanup that always executes (closing DB/file resources)."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("ValueError", "Invalid conversion (e.g., `float('N/A')` in a numeric column)."),
        MLClassificationItem("ZeroDivisionError", "Division by zero (e.g., Precision when TP + FP == 0)."),
        MLClassificationItem("KeyError / FileNotFoundError", "Missing dictionary column key or dataset path.")
      ),
      syntax = """try:
    val = float(raw)
except ValueError:
    val = fallback_median""",
      exampleSummary = "Clean dirty numeric sensor strings into valid floats with fallback `None` using `try-except`.",
      workingProgram = """raw_readings = ["24.5", "N/A", "26.0", "err", "25.5"]
cleaned = []

for item in raw_readings:
    try:
        cleaned.append(float(item))
    except ValueError:
        print(f"Skipping corrupted value: '{item}'")

avg_temp = sum(cleaned) / len(cleaned) if cleaned else 0.0
print(f"Clean readings: {cleaned}, Mean={avg_temp:.2f}")""",
      sampleInput = "raw_readings = ['24.5', 'N/A', '26.0', 'err', '25.5']",
      expectedOutput = """Skipping corrupted value: 'N/A'
Skipping corrupted value: 'err'
Clean readings: [24.5, 26.0, 25.5], Mean=25.33""",
      lineByLineExplanation = listOf(
        MLLineExplanation("try: cleaned.append(float(item))", "Attempts converting each reading to float."),
        MLLineExplanation("except ValueError:", "Logs and safely skips non-numeric entries instead of crashing the script.")
      ),
      realWorldApplications = listOf(
        "Production FastAPI prediction endpoints rejecting malformed inputs cleanly",
        "Fault-tolerant ETL pipelines ingesting dirty IoT sensor feeds"
      ),
      advantages = listOf(
        "Prevents single corrupted rows from aborting multi-hour batch jobs"
      ),
      disadvantages = listOf(
        "Overly broad `except Exception:` can silently hide logical bugs"
      ),
      importantPoints = listOf(
        "Always catch the narrowest exception class possible.",
        "Raise explicit `ValueError` when validating invalid hyperparameters (e.g., `k <= 0`)."
      ),
      practicePrograms = listOf(
        "Write a `safe_divide(a, b)` helper handling `ZeroDivisionError` and returning `0.0`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why is a bare `except:` considered bad practice in Python ML code?",
          "Bare `except:` catches everything—including KeyboardInterrupt and typo errors—silently hiding real bugs."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which exception is raised when attempting `float('missing')` during data cleaning?",
          listOf("TypeError", "ValueError", "IndexError", "ZeroDivisionError"),
          1,
          "Passing a non-numeric string to `float()` raises `ValueError`."
        )
      )
    ),
    MLLesson(
      id = "ml_t_35", number = 35, module = MLModule.MODULE_4, level = MLLevel.BEGINNER,
      topicName = "Object-Oriented Programming Basics",
      introduction = "Why do Scikit-learn estimators and PyTorch models feel so clean and consistent? Because every estimator is built as a Python Class with `.fit()` and `.predict()` methods.",
      definition = "Object-Oriented Programming (OOP) organizes data (attributes) and behavior (methods) into reusable `class` blueprints instantiated as objects.",
      detailedExplanation = "When you create `scaler = StandardScaler()`, the `scaler` object stores learned `mean_` and `std_` inside `self` during `.fit(X)` so `.transform(X_test)` reuses those exact training statistics later without data leakage.",
      importantConcepts = listOf(
        "`class` and `__init__`: Blueprint and constructor initializing instance attributes.",
        "`self`: Reference to the specific model object storing learned state.",
        "Scikit-learn Pattern: `.fit()`, `.transform()`, `.predict()` methods."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Encapsulation", "Bundles weights/means inside a model object cleanly."),
        MLClassificationItem("Inheritance", "Allows custom Scikit-learn transformers by subclassing `BaseEstimator`."),
        MLClassificationItem("Polymorphism", "Different models expose identical `.fit()` and `.predict()` interfaces.")
      ),
      syntax = """class SimpleMeanClassifier:
    def fit(self, X, y): ...
    def predict(self, X): ...""",
      exampleSummary = "Build a miniature Scikit-learn-style `MinMaxNormalizer` class with `.fit()` and `.transform()` methods.",
      workingProgram = """class MinMaxNormalizer:
    def __init__(self):
        self.min_val = None
        self.max_val = None

    def fit(self, data):
        self.min_val = min(data)
        self.max_val = max(data)
        return self

    def transform(self, data):
        span = self.max_val - self.min_val
        return [round((x - self.min_val) / span, 2) for x in data]

scaler = MinMaxNormalizer().fit([10, 20, 30, 40, 50])
print("Train scaled:", scaler.transform([10, 30, 50]))
print("Test scaled :", scaler.transform([25, 45]))""",
      sampleInput = "Train=[10, 20, 30, 40, 50], Test=[25, 45]",
      expectedOutput = """Train scaled: [0.0, 0.5, 1.0]
Test scaled : [0.38, 0.88]""",
      lineByLineExplanation = listOf(
        MLLineExplanation("def __init__(self):", "Initializes empty state attributes `min_val` and `max_val`."),
        MLLineExplanation("def fit(self, data):", "Learns min and max strictly from training data."),
        MLLineExplanation("def transform(self, data):", "Applies saved training bounds to scale unseen test numbers consistently.")
      ),
      realWorldApplications = listOf(
        "Custom Scikit-learn Pipeline Transformers & PyTorch `nn.Module` neural classes"
      ),
      advantages = listOf(
        "Prevents test-set data leakage by cleanly separating `.fit()` from `.transform()`"
      ),
      disadvantages = listOf(
        "Over-engineered class hierarchies add complexity for simple 10-line scripts"
      ),
      importantPoints = listOf(
        "Every Scikit-learn estimator follows OOP polymorphism: `.fit()` learns parameters, `.predict()` / `.transform()` applies them."
      ),
      practicePrograms = listOf(
        "Add a `fit_transform(self, data)` convenience method to `MinMaxNormalizer`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why does Scikit-learn separate `.fit()` and `.transform()` as object methods?",
          "To prevent data leakage: `.fit(X_train)` memorizes statistics like mean and std inside the object so `.transform(X_test)` uses training statistics only."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "In a Python class, what does the `self` parameter inside a method refer to?",
          listOf("The parent module file", "The specific object instance calling the method", "A global variable", "The return type"),
          1,
          "`self` binds to the current instance so methods can store and read instance attributes like `self.weights`."
        )
      )
    )
  )
}
