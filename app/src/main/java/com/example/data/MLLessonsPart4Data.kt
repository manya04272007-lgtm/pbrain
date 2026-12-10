package com.example.data

import com.example.model.MLClassificationItem
import com.example.model.MLLesson
import com.example.model.MLLessonInterviewQa
import com.example.model.MLLessonMcq
import com.example.model.MLLevel
import com.example.model.MLLineExplanation
import com.example.model.MLModule

object MLLessonsPart4Data {

  val lessons: List<MLLesson> = listOf(
    // ==================== MODULE 5: MACHINE LEARNING LIBRARIES (36-42) ====================
    MLLesson(
      id = "ml_t_36", number = 36, module = MLModule.MODULE_5, level = MLLevel.INTERMEDIATE,
      topicName = "NumPy",
      introduction = "NumPy is the numerical engine underneath Pandas, Scikit-learn, SciPy, and PyTorch. Understanding NumPy arrays unlocks vectorized math at C speed.",
      definition = "NumPy (Numerical Python) is the foundational Python library providing homogeneous N-dimensional arrays (`ndarray`), broadcasting, linear algebra, and random sampling.",
      detailedExplanation = "Unlike Python lists that store scattered pointers, a NumPy `ndarray` packs numbers contiguously in RAM so vectorized math (`a * 2`, `X @ w`) executes up to 50x–100x faster without Python loops.",
      importantConcepts = listOf(
        "Vectorization: Compute element-wise math across entire arrays without `for` loops.",
        "Broadcasting: Automatically aligns arrays of compatible shapes (e.g., `X - X.mean(axis=0)`).",
        "Shape & Axis: `axis=0` collapses rows (column-wise stats); `axis=1` collapses columns (row-wise)."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Array Creation", "np.array(), np.zeros(), np.ones(), np.arange(), np.linspace()."),
        MLClassificationItem("Math & Linear Algebra", "np.mean(), np.std(), np.dot(), X @ W, np.linalg.inv().")
      ),
      syntax = """import numpy as np
arr = np.array([[1.0, 2.0], [3.0, 4.0]])
col_means = arr.mean(axis=0)""",
      exampleSummary = "Standardize a 2D feature matrix along columns (`axis=0`) using NumPy broadcasting.",
      workingProgram = """import numpy as np

X = np.array([[10.0, 100.0],
              [20.0, 200.0],
              [30.0, 300.0]])

means = X.mean(axis=0)
stds = X.std(axis=0)
X_scaled = (X - means) / stds

print("Column means:", means.tolist())
print("Column stds:", np.round(stds, 2).tolist())
print("Scaled matrix:\n", np.round(X_scaled, 2))""",
      sampleInput = "3x2 matrix X = [[10,100], [20,200], [30,300]]",
      expectedOutput = """Column means: [20.0, 200.0]
Column stds: [8.16, 81.65]
Scaled matrix:
 [[-1.22 -1.22]
 [ 0.    0.  ]
 [ 1.22  1.22]]""",
      lineByLineExplanation = listOf(
        MLLineExplanation("X.mean(axis=0)", "Computes column averages across rows -> [20.0, 200.0]."),
        MLLineExplanation("(X - means) / stds", "Broadcasts 1D column stats across every row in X simultaneously.")
      ),
      realWorldApplications = listOf(
        "Image pixel tensor normalization (`img / 255.0`)",
        "Custom gradient descent & cosine similarity matrix computations"
      ),
      advantages = listOf(
        "C-speed vectorized performance and minimal memory footprint"
      ),
      disadvantages = listOf(
        "Fixed single data type per array—use Pandas for mixed text + numeric tables"
      ),
      importantPoints = listOf(
        "Memorize `axis=0` (down columns) vs `axis=1` (across rows).",
        "Set `np.random.seed(42)` or use `np.random.default_rng(42)` for reproducible experiments."
      ),
      practicePrograms = listOf(
        "Compute the dot product of `np.array([2, 3])` and `np.array([4, 5])` using `np.dot`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What is Broadcasting in NumPy?",
          "Broadcasting lets NumPy perform arithmetic between arrays of different shapes by virtually stretching dimensions of size 1 without copying extra memory."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What does `arr.mean(axis=0)` compute on a 2D array with shape (100, 4)?",
          listOf("A single global mean scalar", "4 column means across all 100 rows", "100 row means", "Transposes the array"),
          1,
          "`axis=0` aggregates vertically down rows, returning one mean per column (4 values)."
        )
      )
    ),
    MLLesson(
      id = "ml_t_37", number = 37, module = MLModule.MODULE_5, level = MLLevel.INTERMEDIATE,
      topicName = "Pandas",
      introduction = "Real-world ML datasets arrive as messy CSVs, Excel sheets, or SQL tables with mixed strings and missing values. Pandas makes loading, inspecting, and cleaning tabular data effortless.",
      definition = "Pandas is a high-level Python data manipulation library centered on 1D `Series` and 2D labeled `DataFrame` tables.",
      detailedExplanation = "Pandas lets you load CSVs in one line (`pd.read_csv`), inspect missing counts (`df.isna().sum()`), fill nulls (`fillna`), aggregate metrics (`groupby`), encode categories (`get_dummies`), and export clean `X` and `y` arrays directly into Scikit-learn.",
      importantConcepts = listOf(
        "DataFrame: Labeled 2D table with named columns and row index.",
        "`df.loc[]` (label-based) vs `df.iloc[]` (integer position-based).",
        "`df.groupby()`, `df.fillna()`, and `pd.get_dummies()`."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Series", "1D labeled array representing a single feature or target column."),
        MLClassificationItem("DataFrame", "2D heterogeneous spreadsheet-like data structure.")
      ),
      syntax = """import pandas as pd
df = pd.read_csv("students.csv")
df["score"] = df["score"].fillna(df["score"].median())""",
      exampleSummary = "Create a Pandas DataFrame with missing scores, impute median, and compute group averages.",
      workingProgram = """import pandas as pd

df = pd.DataFrame({
    "dept": ["CS", "CS", "EC", "EC"],
    "score": [85.0, None, 72.0, 88.0]
})
df["score"] = df["score"].fillna(df["score"].median())
dept_avg = df.groupby("dept")["score"].mean().round(2)

print("Cleaned DataFrame:\n", df)
print("Average by Dept:\n", dept_avg.to_dict())""",
      sampleInput = "4-row DataFrame with one missing CS score",
      expectedOutput = """Cleaned DataFrame:
   dept  score
0   CS   85.0
1   CS   85.0
2   EC   72.0
3   EC   88.0
Average by Dept:
 {'CS': 85.0, 'EC': 80.0}""",
      lineByLineExplanation = listOf(
        MLLineExplanation("df[\"score\"].median()", "Finds median of [85.0, 72.0, 88.0] which is 85.0."),
        MLLineExplanation(".fillna(...)", "Replaces the None/NaN cell with 85.0."),
        MLLineExplanation("df.groupby(\"dept\")[\"score\"].mean()", "Calculates mean score separately for CS and EC.")
      ),
      realWorldApplications = listOf(
        "Loading, joining, and cleaning multi-column datasets prior to ML training"
      ),
      advantages = listOf(
        "Expressive SQL-like groupby/merge operations plus built-in missing-value tools"
      ),
      disadvantages = listOf(
        "Single-machine RAM limits—use Polars or Spark for 50GB+ datasets"
      ),
      importantPoints = listOf(
        "Always inspect `df.info()` and `df.describe()` when loading a new CSV.",
        "Avoid chained assignment warnings (`df.loc[mask, col] = val` cleanly)."
      ),
      practicePrograms = listOf(
        "Filter rows where `score >= 80` and print their count using `len(df[df['score'] >= 80])`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What is the difference between `.loc` and `.iloc` in Pandas?",
          "`.loc` selects rows/columns by label names (inclusive end slice), whereas `.iloc` selects strictly by integer zero-based positions (exclusive end slice)."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which Pandas method replaces `NaN` missing values in a column?",
          listOf("df.dropna()", "df.fillna()", "df.groupby()", "df.rename()"),
          1,
          "`.fillna(value)` fills missing entries, whereas `.dropna()` deletes rows/columns containing nulls."
        )
      )
    ),
    MLLesson(
      id = "ml_t_38", number = 38, module = MLModule.MODULE_5, level = MLLevel.INTERMEDIATE,
      topicName = "Matplotlib",
      introduction = "A single visualization often reveals data errors or regression trends that a thousand summary rows hide. Matplotlib is Python's foundational plotting engine.",
      definition = "Matplotlib (`matplotlib.pyplot`) is a comprehensive 2D plotting library in Python for producing line charts, scatter plots, histograms, bar charts, and training loss curves.",
      detailedExplanation = "In ML workflows, Matplotlib plots Training vs Validation Loss curves to spot overfitting, Scatter Plots to inspect linear trends and clusters, and Histograms to check feature skewness before scaling.",
      importantConcepts = listOf(
        "Pyplot State API (`plt.plot`, `plt.scatter`, `plt.hist`, `plt.bar`).",
        "Object-Oriented API (`fig, ax = plt.subplots()`) for multi-chart dashboards.",
        "Always add titles, axis labels, and legends."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Line Plot (`plt.plot`)", "Tracks training/validation loss over epochs."),
        MLClassificationItem("Scatter Plot (`plt.scatter`)", "Shows correlation, clusters, and regression fit lines."),
        MLClassificationItem("Histogram (`plt.hist`)", "Reveals skewed vs bell-shaped distributions.")
      ),
      syntax = """import matplotlib.pyplot as plt
plt.plot(epochs, train_loss, label="Train")
plt.xlabel("Epoch"); plt.ylabel("Loss"); plt.legend(); plt.show()""",
      exampleSummary = "Configure a Training vs Validation Loss line plot and verify its plotted values.",
      workingProgram = """import matplotlib
matplotlib.use("Agg")  # headless rendering safe for servers
import matplotlib.pyplot as plt

epochs = [1, 2, 3, 4]
train_loss = [0.80, 0.55, 0.35, 0.22]
val_loss = [0.82, 0.58, 0.42, 0.48]

fig, ax = plt.subplots(figsize=(6, 4))
ax.plot(epochs, train_loss, marker="o", label="Train Loss")
ax.plot(epochs, val_loss, marker="s", label="Val Loss")
ax.set_title("Learning Curve Check")
ax.set_xlabel("Epoch")
ax.set_ylabel("Loss")
ax.legend()

print("Line count on axis:", len(ax.get_lines()))
print("Chart title:", ax.get_title())
print("Gap at epoch 4:", round(val_loss[-1] - train_loss[-1], 2))""",
      sampleInput = "epochs=[1,2,3,4], train_loss vs val_loss",
      expectedOutput = """Line count on axis: 2
Chart title: Learning Curve Check
Gap at epoch 4: 0.26""",
      lineByLineExplanation = listOf(
        MLLineExplanation("matplotlib.use(\"Agg\")", "Selects non-GUI backend so scripts run safely in headless terminals or servers."),
        MLLineExplanation("fig, ax = plt.subplots()", "Creates figure and axes objects cleanly."),
        MLLineExplanation("ax.plot(...)", "Plots both curves on the same axes with markers and labels.")
      ),
      realWorldApplications = listOf(
        "Diagnosing overfitting (train loss falling while validation loss rises)",
        "Plotting ROC curves and Confusion Matrices"
      ),
      advantages = listOf(
        "Total fine-grained control over every chart element"
      ),
      disadvantages = listOf(
        "Verbose styling compared to high-level libraries like Seaborn"
      ),
      importantPoints = listOf(
        "Plot Train and Validation loss together after every neural net run.",
        "Call `plt.tight_layout()` before `savefig()` so labels aren't clipped."
      ),
      practicePrograms = listOf(
        "Plot a scatter chart of `study_hours = [1,2,3,4]` vs `marks = [45,55,68,82]` using `ax.scatter()`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "How can a Matplotlib learning curve reveal Overfitting?",
          "If Training Loss keeps dropping toward zero while Validation Loss reaches a minimum and starts climbing back up, the model is overfitting."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which Matplotlib chart best reveals the relationship and outliers between two continuous features?",
          listOf("Pie chart", "Scatter plot", "Bar chart", "Stacked area"),
          1,
          "Scatter plots display paired (x, y) observations directly, exposing linear/non-linear trends and outliers."
        )
      )
    ),
    MLLesson(
      id = "ml_t_39", number = 39, module = MLModule.MODULE_5, level = MLLevel.INTERMEDIATE,
      topicName = "Seaborn",
      introduction = "Built directly on top of Matplotlib, Seaborn creates publication-quality statistical visualizations—heatmaps, boxplots, pairplots—Directly from Pandas DataFrames in a single line.",
      definition = "Seaborn is a high-level statistical data visualization library in Python tightly integrated with Pandas DataFrames and Matplotlib.",
      detailedExplanation = "Before modeling, ML engineers run two instant Seaborn checks: `sns.heatmap(df.corr(numeric_only=True), annot=True)` to inspect collinearity and target correlations, and `sns.boxplot(...)` / `sns.pairplot(...)` to visualize class separability and outliers.",
      importantConcepts = listOf(
        "`sns.heatmap()`: Color-coded correlation & confusion matrix viewer.",
        "`sns.boxplot()` & `sns.violinplot()`: Visualize quartiles and outliers across categories.",
        "`sns.pairplot(df, hue='target')`: Multi-feature scatter matrix."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Distribution Plots", "histplot, kdeplot, boxplot, violinplot."),
        MLClassificationItem("Relational & Matrix Plots", "scatterplot, pairplot, heatmap.")
      ),
      syntax = """import seaborn as sns
sns.heatmap(df.corr(numeric_only=True), annot=True, cmap="coolwarm")""",
      exampleSummary = "Compute a DataFrame correlation matrix and render an annotated Seaborn heatmap object.",
      workingProgram = """import pandas as pd
import matplotlib
matplotlib.use("Agg")
import seaborn as sns

df = pd.DataFrame({
    "hours": [2, 4, 6, 8],
    "attendance": [60, 75, 85, 95],
    "score": [50, 68, 82, 94]
})
corr = df.corr().round(2)
ax = sns.heatmap(corr, annot=True, cmap="Blues")

print("Correlation with score:")
print(corr["score"].to_dict())
print("Heatmap title ready:", ax is not None)""",
      sampleInput = "3-column student DataFrame",
      expectedOutput = """Correlation with score:
{'hours': 1.0, 'attendance': 1.0, 'score': 1.0}
Heatmap title ready: True""",
      lineByLineExplanation = listOf(
        MLLineExplanation("df.corr().round(2)", "Computes pairwise Pearson correlations across numeric columns."),
        MLLineExplanation("sns.heatmap(corr, annot=True)", "Draws colored tiles with exact correlation numbers annotated inside each cell.")
      ),
      realWorldApplications = listOf(
        "Rapid Exploratory Data Analysis (EDA) notebooks before feature selection",
        "Annotated Confusion Matrix visualizations"
      ),
      advantages = listOf(
        "Clean statistical defaults and native DataFrame column mapping (`x='col', hue='label'`)"
      ),
      disadvantages = listOf(
        "Pairplots become slow on datasets with more than ~15–20 columns"
      ),
      importantPoints = listOf(
        "Notice `df.corr(numeric_only=True)` avoids crashes in Pandas 2+ when string columns exist.",
        "Seaborn plots return a standard Matplotlib `Axes` object you can customize."
      ),
      practicePrograms = listOf(
        "Draw a `sns.boxplot(data=df, y='score')` in Python and check its quartiles."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why is `sns.heatmap(df.corr(), annot=True)` a must-run EDA chart?",
          "It highlights strong predictors correlated with the target and exposes redundant multicollinear feature pairs in seconds."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which Seaborn function generates a grid comparing every pair of numeric features colored by class?",
          listOf("sns.lineplot()", "sns.pairplot()", "sns.barplot()", "sns.rugplot()"),
          1,
          "`sns.pairplot(df, hue='label')` plots scatter pairs and diagonal distributions automatically."
        )
      )
    ),
    MLLesson(
      id = "ml_t_40", number = 40, module = MLModule.MODULE_5, level = MLLevel.INTERMEDIATE,
      topicName = "Scikit-learn",
      introduction = "Scikit-learn is the crown jewel of classical Machine Learning in Python, giving dozens of algorithms one clean, unified API.",
      definition = "Scikit-learn (`sklearn`) is an open-source Python library providing production-ready algorithms for Supervised/Unsupervised ML, preprocessing, model selection, pipelines, and evaluation metrics.",
      detailedExplanation = "Once you learn `model.fit(X_train, y_train)`, `model.predict(X_test)`, and `model.score(X_test, y_test)`, you can swap between `LogisticRegression`, `RandomForestClassifier`, `SVC`, and `KNeighborsClassifier` without rewriting your pipeline. Pairing preprocessing + model inside `Pipeline([...])` prevents data leakage.",
      importantConcepts = listOf(
        "Estimator API: `.fit()`, `.predict()`, `.predict_proba()`, `.transform()`.",
        "`train_test_split`, `cross_val_score`, `GridSearchCV`.",
        "`Pipeline`: Chains scalers + models safely so CV folds never leak test stats."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Supervised Modules", "linear_model, tree, ensemble, neighbors, svm, naive_bayes."),
        MLClassificationItem("Preprocessing & Selection", "preprocessing (StandardScaler), model_selection, pipeline, metrics.")
      ),
      syntax = """from sklearn.pipeline import make_pipeline
from sklearn.preprocessing import StandardScaler
from sklearn.linear_model import LogisticRegression
pipe = make_pipeline(StandardScaler(), LogisticRegression()).fit(X_train, y_train)""",
      exampleSummary = "Train a complete Scikit-learn `Pipeline` on synthetic student scores and evaluate test accuracy.",
      workingProgram = """import numpy as np
from sklearn.pipeline import make_pipeline
from sklearn.preprocessing import StandardScaler
from sklearn.linear_model import LogisticRegression

X_train = np.array([[1, 50], [2, 55], [6, 85], [8, 92]])
y_train = np.array([0, 0, 1, 1])
X_test = np.array([[1.5, 52], [7, 88]])

pipe = make_pipeline(StandardScaler(), LogisticRegression())
pipe.fit(X_train, y_train)
preds = pipe.predict(X_test)
print("Predictions:", preds.tolist())""",
      sampleInput = "4 training samples [hours, attendance], 2 test samples",
      expectedOutput = """Predictions: [0, 1]""",
      lineByLineExplanation = listOf(
        MLLineExplanation("make_pipeline(StandardScaler(), LogisticRegression())", "Bundles scaling and classifier into one leak-proof estimator."),
        MLLineExplanation("pipe.fit(X_train, y_train)", "Fits scaler mean/std then trains Logistic Regression weights."),
        MLLineExplanation("pipe.predict(X_test)", "Automatically scales X_test using train stats and predicts [0, 1].")
      ),
      realWorldApplications = listOf(
        "Fraud risk scoring, churn models, pricing engines across nearly all Python tabular workflows"
      ),
      advantages = listOf(
        "Consistent, thoroughly tested APIs with rich cross-validation and pipeline tools"
      ),
      disadvantages = listOf(
        "CPU-only—not designed for Deep Learning GPU training (use PyTorch/TensorFlow)"
      ),
      importantPoints = listOf(
        "Always wrap scalers and encoders inside `Pipeline` or `ColumnTransformer` before cross-validation.",
        "Pass 2D arrays `(n_samples, n_features)` for X, and 1D `(n_samples,)` for y."
      ),
      practicePrograms = listOf(
        "Swap `LogisticRegression()` with `RandomForestClassifier(random_state=42)` in the Pipeline."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why is `sklearn.pipeline.Pipeline` considered a best practice?",
          "Pipeline prevents data leakage by ensuring preprocessing steps (`SimpleImputer`, `StandardScaler`, PCA) fit strictly inside each training fold before transforming validation/test folds."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which method trains a Scikit-learn estimator on features `X` and labels `y`?",
          listOf(".compile(X, y)", ".fit(X, y)", ".execute(X, y)", ".run(X, y)"),
          1,
          "Every supervised Scikit-learn model learns parameters via `.fit(X, y)`."
        )
      )
    ),
    MLLesson(
      id = "ml_t_41", number = 41, module = MLModule.MODULE_5, level = MLLevel.INTERMEDIATE,
      topicName = "TensorFlow",
      introduction = "When datasets grow into millions of images, audio waveforms, or sequences, Scikit-learn reaches its limit—Deep Learning frameworks like TensorFlow take over.",
      definition = "TensorFlow is an open-source end-to-end Deep Learning platform developed by Google Brain, featuring GPU/TPU acceleration and the high-level `tf.keras` neural network API.",
      detailedExplanation = "TensorFlow models multi-layer neural architectures concisely via `keras.Sequential([...])`, optimizes differentiable tensors automatically with `GradientTape` or `model.compile(optimizer='adam', loss=...)`, and deploys seamlessly to servers (TF Serving), browsers (TF.js), or mobile devices (TFLite / LiteRT).",
      importantConcepts = listOf(
        "Tensors: GPU-accelerated multi-dimensional numerical arrays.",
        "`tf.keras.Sequential`: Clean layer-stacking API (`Dense`, `Conv2D`, `Dropout`).",
        "Deployment Ecosystem: TensorFlow Lite / LiteRT for Android & Edge."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("tf.keras Sequential API", "Best for clean stack-of-layers neural networks."),
        MLClassificationItem("tf.keras Functional / Subclassing", "Multi-input, skip-connection, and research architectures.")
      ),
      syntax = """import tensorflow as tf
model = tf.keras.Sequential([
    tf.keras.layers.Dense(16, activation="relu", input_shape=(4,)),
    tf.keras.layers.Dense(1, activation="sigmoid")
])""",
      exampleSummary = "Inspect how Keras structures input-hidden-output neural layers and counts trainable parameters.",
      workingProgram = """# Parameter math for a 2-layer Keras Dense architecture:
# Input(4) -> Dense(8, ReLU) -> Dense(1, Sigmoid)
in_features = 4
hidden_units = 8
out_units = 1

layer1_params = (in_features * hidden_units) + hidden_units  # weights + biases
layer2_params = (hidden_units * out_units) + out_units
total_params = layer1_params + layer2_params

print(f"Dense(8) params : {layer1_params} (4*8 weights + 8 bias)")
print(f"Dense(1) params : {layer2_params} (8*1 weights + 1 bias)")
print(f"Total trainable : {total_params}")""",
      sampleInput = "Network topology: Input(4) -> Dense(8) -> Dense(1)",
      expectedOutput = """Dense(8) params : 40 (4*8 weights + 8 bias)
Dense(1) params : 9 (8*1 weights + 1 bias)
Total trainable : 49""",
      lineByLineExplanation = listOf(
        MLLineExplanation("(in_features * hidden_units) + hidden_units", "Computes exact parameter count (weights matrix + bias vector) in Keras Dense layer 1."),
        MLLineExplanation("total_params = layer1_params + layer2_params", "Matches `model.summary()` total trainable parameters = 49.")
      ),
      realWorldApplications = listOf(
        "On-device Android vision & speech models via TensorFlow Lite / LiteRT",
        "Large-scale recommendation & ranking neural nets at enterprise scale"
      ),
      advantages = listOf(
        "Mature production serving (TF Serving, TFLite mobile deployment, TensorBoard)"
      ),
      disadvantages = listOf(
        "Lower-level custom loops can feel slightly heavier than PyTorch for research prototyping"
      ),
      importantPoints = listOf(
        "Use `tf.keras` for quick, clean neural network builds.",
        "`model.compile(optimizer='adam', loss='binary_crossentropy', metrics=['accuracy'])` sets up training."
      ),
      practicePrograms = listOf(
        "Calculate total parameters if `hidden_units` increases from 8 to 16."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What are the three steps of training a Keras model in TensorFlow?",
          "(1) Define architecture layers (`Sequential`/`Model`), (2) `.compile()` with optimizer, loss, and metrics, and (3) `.fit(X, y, epochs=...)`."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "How many trainable parameters are in a Dense layer with 5 input features and 4 neurons (including biases)?",
          listOf("9", "20", "24", "25"),
          2,
          "5 * 4 weights + 4 bias values = 24 parameters."
        )
      )
    ),
    MLLesson(
      id = "ml_t_42", number = 42, module = MLModule.MODULE_5, level = MLLevel.INTERMEDIATE,
      topicName = "PyTorch",
      introduction = "PyTorch has become the top choice of AI researchers, universities, and modern generative AI teams thanks to its Pythonic dynamic execution.",
      definition = "PyTorch is an open-source Deep Learning framework developed by Meta AI built around GPU-enabled `torch.Tensor` objects, dynamic computational graphs (Autograd), and `torch.nn` modules.",
      detailedExplanation = "PyTorch behaves just like standard Python—you can set breakpoints, inspect tensor shapes mid-forward pass, and build dynamic loops naturally. Its training cycle follows five explicit steps: `optimizer.zero_grad()`, `loss = criterion(model(X), y)`, `loss.backward()`, `optimizer.step()`.",
      importantConcepts = listOf(
        "Dynamic Computation Graph: Built on-the-fly during each forward pass.",
        "Autograd (`requires_grad=True`): Tracks operations for `.backward()` gradients.",
        "`nn.Module`: Base class for all custom neural networks."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("torch.Tensor", "GPU-capable NumPy-like multi-dimensional array."),
        MLClassificationItem("torch.nn & optim", "Neural layers (`nn.Linear`, `nn.ReLU`) and optimizers (`Adam`, `SGD`).")
      ),
      syntax = """# Classic 5-line PyTorch training step:
optimizer.zero_grad()
preds = model(X)
loss = criterion(preds, y)
loss.backward()
optimizer.step()""",
      exampleSummary = "Walk through the exact 1-step gradient calculation and update performed by PyTorch Autograd.",
      workingProgram = """# Simulating PyTorch Autograd on L = (w * x - y)^2 for x=2, y=10, w=3.0
x, y = 2.0, 10.0
w = 3.0
lr = 0.1

# Forward pass
y_hat = w * x                  # 6.0
loss = (y_hat - y) ** 2        # (-4)^2 = 16.0
# Backward pass: dL/dw = 2 * (y_hat - y) * x
grad_w = 2 * (y_hat - y) * x   # 2 * (-4) * 2 = -16.0
# Optimizer step
w_updated = w - lr * grad_w    # 3.0 - 0.1*(-16) = 4.6

print(f"Forward: y_hat={y_hat}, loss={loss}")
print(f"Backward: w.grad={grad_w}")
print(f"Step: w_new={w_updated}")""",
      sampleInput = "x=2.0, y=10.0, initial w=3.0, lr=0.1",
      expectedOutput = """Forward: y_hat=6.0, loss=16.0
Backward: w.grad=-16.0
Step: w_new=4.6""",
      lineByLineExplanation = listOf(
        MLLineExplanation("y_hat = w * x; loss = ...", "Mirrors PyTorch forward pass building the autograd expression."),
        MLLineExplanation("grad_w = 2 * (y_hat - y) * x", "Equivalent to `loss.backward()` storing gradient inside `w.grad`."),
        MLLineExplanation("w_updated = w - lr * grad_w", "Equivalent to `optimizer.step()` updating parameter `w`.")
      ),
      realWorldApplications = listOf(
        "HuggingFace Transformers, PyTorch Lightning, Vision & Multimodal LLMs"
      ),
      advantages = listOf(
        "Intuitive Pythonic debugging and overwhelming dominance in AI research"
      ),
      disadvantages = listOf(
        "Requires writing explicit training loops (unless wrapped in PyTorch Lightning)"
      ),
      importantPoints = listOf(
        "Never forget `optimizer.zero_grad()` before `loss.backward()`—otherwise PyTorch accumulates gradients across steps!",
        "Switch between `model.train()` and `model.eval()` (+ `with torch.no_grad():`) when evaluating."
      ),
      practicePrograms = listOf(
        "Run a second PyTorch gradient step starting from `w = 4.6` and check the new loss."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why must you call `optimizer.zero_grad()` in PyTorch?",
          "PyTorch accumulates gradients into `.grad` by default (useful for gradient accumulation across micro-batches). Calling `zero_grad()` clears previous step gradients before computing fresh ones."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "In PyTorch, what context manager disables gradient tracking during inference to save memory?",
          listOf("with torch.enable_grad():", "with torch.no_grad():", "with torch.zero_grad():", "with torch.backward():"),
          1,
          "`with torch.no_grad():` turns off autograd graph construction during evaluation/inference."
        )
      )
    ),

    // ==================== MODULE 6: DATA PREPROCESSING (Part 1: Topics 43-47) ====================
    MLLesson(
      id = "ml_t_43", number = 43, module = MLModule.MODULE_6, level = MLLevel.INTERMEDIATE,
      topicName = "Data Collection",
      introduction = "A model is only as trustworthy as the data it feeds on. Knowing how to source, audit, and sample data cleanly starts every successful ML system.",
      definition = "Data Collection is the systematic process of gathering raw, relevant, and representative observations from databases, CSV files, APIs, sensors, or public repositories to solve a defined ML task.",
      detailedExplanation = "Engineers pull structured data from SQL warehouses/CSVs, semi-structured data from REST JSON APIs, or benchmark datasets (`sklearn.datasets`, Kaggle, UCI). Crucial checks during collection include Sample Bias (does data represent real users?), Label Quality, and Privacy/Compliance (anonymizing PII).",
      importantConcepts = listOf(
        "Internal Sources: SQL Databases, App Event Logs, Transaction CSVs.",
        "External Sources: Public Open Data (UCI, Kaggle), REST APIs, IoT Sensors.",
        "Sampling Bias: Unrepresentative data causes severe failure in production."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Primary Data Collection", "Collected directly via surveys, telemetry, or sensors for your problem."),
        MLClassificationItem("Secondary Data Collection", "Reused from open repositories (Kaggle, UCI, data.gov).")
      ),
      syntax = """# Stratified or random sampling check during data collection
from sklearn.datasets import load_iris
data = load_iris(as_frame=True).frame""",
      exampleSummary = "Audit freshly collected records for sample count, schema completeness, and label coverage.",
      workingProgram = """collected_records = [
    {"id": 1, "age": 22, "hours": 6, "label": "Pass"},
    {"id": 2, "age": 21, "hours": 2, "label": "Fail"},
    {"id": 3, "age": 23, "hours": 7, "label": "Pass"},
    {"id": 4, "age": 20, "hours": 5, "label": "Pass"}
]

label_counts = {}
for rec in collected_records:
    lbl = rec["label"]
    label_counts[lbl] = label_counts.get(lbl, 0) + 1

print("Collected rows:", len(collected_records))
print("Class distribution:", label_counts)""",
      sampleInput = "4 student survey dictionaries",
      expectedOutput = """Collected rows: 4
Class distribution: {'Pass': 3, 'Fail': 1}""",
      lineByLineExplanation = listOf(
        MLLineExplanation("collected_records = [...]", "Simulates JSON records gathered from an API or survey."),
        MLLineExplanation("label_counts[lbl] = ...", "Audits class balance immediately upon ingestion.")
      ),
      realWorldApplications = listOf(
        "Gathering telemetry logs for predictive maintenance in manufacturing"
      ),
      advantages = listOf(
        "Representative multi-source data produces robust real-world generalization"
      ),
      disadvantages = listOf(
        "Web scraping or combining inconsistent databases introduces schema drift and legal constraints"
      ),
      importantPoints = listOf(
        "Never leak future information into features during collection (e.g., collecting post-churn cancellation email as a churn predictor).",
        "Remove Personally Identifiable Information (emails, SSNs) before training."
      ),
      practicePrograms = listOf(
        "Verify whether every collected dictionary contains all required keys `{'id', 'age', 'hours', 'label'}`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What is Sampling Bias during Data Collection?",
          "Sampling Bias occurs when your collected training dataset does not accurately reflect the real population the deployed model will score (e.g., training only on weekend shoppers to predict weekday traffic)."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which risk arises if you collect training images exclusively in bright daylight for a camera that runs at night?",
          listOf("Zero variance", "Sampling / Domain Bias", "Gradient explosion", "String encoding error"),
          1,
          "Daylight-only training data misrepresents real nighttime inputs, causing distribution shift / sampling bias."
        )
      )
    ),
    MLLesson(
      id = "ml_t_44", number = 44, module = MLModule.MODULE_6, level = MLLevel.INTERMEDIATE,
      topicName = "Data Cleaning",
      introduction = "Raw real-world datasets almost always contain typos, whitespace inconsistencies, impossible ages (`-5` or `999`), and mixed units. Data Cleaning fixes them before modeling.",
      definition = "Data Cleaning is the process of detecting and correcting or removing corrupt, inaccurate, inconsistent, irrelevant, or malformed records from a dataset.",
      detailedExplanation = "Key cleaning steps include trimming extra spaces (`' Delhi '` -> `'Delhi'`), standardizing text casing (`'yes'`, `'YES'` -> `'yes'`), fixing data types (`'$1,200'` -> `1200.0`), capping impossible values (negative price), and dropping uninformative ID columns.",
      importantConcepts = listOf(
        "String Standardization: Strip whitespace and normalize capitalization.",
        "Type Parsing: Remove currency symbols (`\$`, `,`) before float casting.",
        "Range Validation: Flag impossible sensor spikes or negative ages."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Structural Cleaning", "Fixing typos, capitalization, inconsistent date formats, and currency strings."),
        MLClassificationItem("Noise & Outlier Filtering", "Capping or removing impossible sensor errors using domain bounds / IQR.")
      ),
      syntax = """df["city"] = df["city"].str.strip().str.title()
df["price"] = df["price"].str.replace("$", "", regex=False).astype(float)""",
      exampleSummary = "Clean messy city names, currency strings, and invalid negative ages in pure Python.",
      workingProgram = """raw_rows = [
    {"city": "  pune ", "salary": "$50,000", "age": 24},
    {"city": "PUNE", "salary": "$60,000", "age": -3},
    {"city": "delhi", "salary": "$55,000", "age": 28}
]

cleaned = []
for r in raw_rows:
    city = r["city"].strip().title()
    salary = int(r["salary"].replace("$", "").replace(",", ""))
    age = r["age"]
    if 18 <= age <= 100:
        cleaned.append({"city": city, "salary": salary, "age": age})

for item in cleaned:
    print(item)""",
      sampleInput = "3 messy employee dictionaries with whitespace, currency signs, and age=-3",
      expectedOutput = """{'city': 'Pune', 'salary': 50000, 'age': 24}
{'city': 'Delhi', 'salary': 55000, 'age': 28}""",
      lineByLineExplanation = listOf(
        MLLineExplanation("r[\"city\"].strip().title()", "Normalizes '  pune ' and 'PUNE' uniformly to 'Pune'."),
        MLLineExplanation("int(r[\"salary\"].replace(...))", "Strips formatting symbols to extract integer salary."),
        MLLineExplanation("if 18 <= age <= 100:", "Filters out invalid record with age = -3.")
      ),
      realWorldApplications = listOf(
        "Preparing raw e-commerce order spreadsheets for sales forecasting models"
      ),
      advantages = listOf(
        "Often boosts downstream model accuracy more than swapping ML algorithms"
      ),
      disadvantages = listOf(
        "Requires domain rules so valid rare events aren't accidentally discarded as noise"
      ),
      importantPoints = listOf(
        "Clean text variations (`'NY'`, `'New York'`) before One-Hot Encoding to avoid duplicate sparse columns.",
        "Log how many rows were dropped or altered for auditability."
      ),
      practicePrograms = listOf(
        "Extend the cleaner to replace invalid age (< 18) with default 25 instead of dropping the row."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What happens if you pass inconsistent strings `'Male'`, `'male'`, `' Male '` directly to an encoder?",
          "The encoder treats them as 3 separate categories instead of 1, splitting training signal and hurting accuracy."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which Python string chain converts `'  bengaluru '` cleanly into `'Bengaluru'`?",
          listOf(".lower().split()", ".strip().title()", ".replace(' ', '_')", ".encode()"),
          1,
          "`.strip()` removes leading/trailing spaces and `.title()` capitalizes the first letter."
        )
      )
    ),
    MLLesson(
      id = "ml_t_45", number = 45, module = MLModule.MODULE_6, level = MLLevel.INTERMEDIATE,
      topicName = "Handling Missing Values",
      introduction = "Almost every algorithm in Scikit-learn raises `ValueError: Input contains NaN` if you forget to handle missing cells first.",
      definition = "Handling Missing Values is the technique of identifying `None`/`NaN` gaps in features and resolving them via deletion or statistical/model-based imputation.",
      detailedExplanation = "Missing data falls into MCAR (missing completely at random), MAR, or MNAR. Small gaps (< 5% rows) can be dropped (`dropna`), numeric columns are imputed with Mean (symmetric) or Median (skewed), and categorical columns use Mode (`most_frequent`). Note: fit the imputer ONLY on `X_train`!",
      importantConcepts = listOf(
        "Drop rows/cols when missing rate is extreme (> 60% column null) or sparse.",
        "Mean/Median Imputation for numeric columns; Mode for categorical columns.",
        "Fit `SimpleImputer` on training set only to avoid test data leakage."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Deletion (`dropna`)", "Drops incomplete rows or mostly empty columns."),
        MLClassificationItem("Simple Imputation", "Replaces nulls with Train Mean, Median, Mode, or Constant."),
        MLClassificationItem("KNN / Iterative Imputation", "Predicts missing values from similar neighboring rows.")
      ),
      syntax = """from sklearn.impute import SimpleImputer
imp = SimpleImputer(strategy="median")
X_train = imp.fit_transform(X_train)
X_test = imp.transform(X_test)""",
      exampleSummary = "Implement leak-free Median Imputation fitting on training data and transforming test data.",
      workingProgram = """train_ages = [22, None, 25, 29, 30]
test_ages = [None, 27]

valid_train = sorted(a for a in train_ages if a is not None)
n = len(valid_train)
train_median = (valid_train[n // 2] if n % 2 else (valid_train[n//2 - 1] + valid_train[n//2]) / 2)

clean_train = [train_median if a is None else a for a in train_ages]
clean_test = [train_median if a is None else a for a in test_ages]

print("Learned train median:", train_median)
print("Imputed train:", clean_train)
print("Imputed test :", clean_test)""",
      sampleInput = "train=[22, None, 25, 29, 30], test=[None, 27]",
      expectedOutput = """Learned train median: 27.0
Imputed train: [22, 27.0, 25, 29, 30]
Imputed test : [27.0, 27]""",
      lineByLineExplanation = listOf(
        MLLineExplanation("valid_train = sorted(...)", "Collects non-null training values [22, 25, 29, 30]."),
        MLLineExplanation("train_median = ...", "Averages the two middle values (25 + 29) / 2 = 27.0."),
        MLLineExplanation("clean_test = [train_median ...]", "Applies training median to test data—never leaking test distribution.")
      ),
      realWorldApplications = listOf(
        "Handling blank fields in healthcare patient forms and loan applications"
      ),
      advantages = listOf(
        "Preserves valuable dataset rows instead of discarding whole records for one missing field"
      ),
      disadvantages = listOf(
        "Mean/Median imputation reduces feature variance and ignores correlations across columns"
      ),
      importantPoints = listOf(
        "Sometimes 'Missingness' itself carries signal—add a binary `col_was_missing` indicator column when helpful!",
        "Tree models like XGBoost handle `NaN` natively by learning optimal missing-branch routing."
      ),
      practicePrograms = listOf(
        "Compute Mean imputation instead of Median for `train_ages`."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why should you compute Mean/Median AFTER `train_test_split` rather than on the full dataset?",
          "Computing imputation statistics across the combined dataset leaks test-set distribution info into training, yielding overly optimistic evaluation metrics."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which `SimpleImputer` strategy works on text categorical columns like `['Red', None, 'Blue', 'Red']`?",
          listOf("strategy='mean'", "strategy='median'", "strategy='most_frequent'", "strategy='variance'"),
          2,
          "`most_frequent` selects the categorical Mode ('Red')."
        )
      )
    ),
    MLLesson(
      id = "ml_t_46", number = 46, module = MLModule.MODULE_6, level = MLLevel.INTERMEDIATE,
      topicName = "Removing Duplicate Data",
      introduction = "Duplicate rows silently corrupt Machine Learning: they bias class counts and, worse, let identical samples land in both Train and Test splits!",
      definition = "Removing Duplicate Data is the deduplication step that identifies and drops identical or key-repeated records before train-test splitting.",
      detailedExplanation = "If the same user transaction appears 3 times due to a retry bug, putting 2 copies in Train and 1 in Test creates fake near-100% test accuracy. Always inspect `df.duplicated().sum()` and drop duplicates on full rows or unique entity keys (`subset=['user_id', 'timestamp']`) BEFORE `train_test_split`.",
      importantConcepts = listOf(
        "Exact Duplicates: Every column matches (`df.drop_duplicates()`).",
        "Subset Duplicates: Same key ID (`df.drop_duplicates(subset=['email'])`).",
        "Order Matters: Always deduplicate BEFORE train-test splitting."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Exact Row Deduplication", "Removes identical copies keeping first or last entry."),
        MLClassificationItem("Entity-Key Deduplication", "Keeps latest record per unique ID (`keep='last'`).")
      ),
      syntax = """print("Duplicates:", df.duplicated().sum())
df = df.drop_duplicates(keep="first")""",
      exampleSummary = "Detect and remove duplicate records by full row tuple in Python while preserving original order.",
      workingProgram = """records = [
    ("u1", "laptop", 1200),
    ("u2", "mouse", 25),
    ("u1", "laptop", 1200),  # duplicate retry
    ("u3", "keyboard", 75)
]

seen = set()
unique_records = []
for rec in records:
    if rec not in seen:
        seen.add(rec)
        unique_records.append(rec)

print("Original count:", len(records))
print("Removed duplicates:", len(records) - len(unique_records))
print("Clean records:", unique_records)""",
      sampleInput = "4 purchase tuples containing 1 exact duplicate",
      expectedOutput = """Original count: 4
Removed duplicates: 1
Clean records: [('u1', 'laptop', 1200), ('u2', 'mouse', 25), ('u3', 'keyboard', 75)]""",
      lineByLineExplanation = listOf(
        MLLineExplanation("seen = set()", "Tracks already-seen immutable record tuples in O(1) lookup time."),
        MLLineExplanation("if rec not in seen:", "Preserves the first occurrence and skips identical repeats.")
      ),
      realWorldApplications = listOf(
        "Preventing skewed click-through rates from duplicate web ad logs"
      ),
      advantages = listOf(
        "Stops artificial inflation of validation accuracy caused by repeated samples"
      ),
      disadvantages = listOf(
        "Dropping valid repeated observations blindly (e.g., identical sensor readings over time) removes genuine frequency"
      ),
      importantPoints = listOf(
        "Always check whether identical feature rows are true duplicates vs legitimately identical transactions (use transaction IDs!)."
      ),
      practicePrograms = listOf(
        "Deduplicate keeping only one latest record per `user_id` (`rec[0]`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why is removing duplicates AFTER `train_test_split` a serious mistake?",
          "If duplicates are split first, exact duplicates can appear in both Train and Test sets—causing severe data leakage before you drop within splits."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which Pandas method drops duplicate rows from a DataFrame?",
          listOf("df.unique()", "df.drop_duplicates()", "df.remove_nulls()", "df.distinct()"),
          1,
          "`df.drop_duplicates()` removes exact or subset-matched duplicate rows."
        )
      )
    ),
    MLLesson(
      id = "ml_t_47", number = 47, module = MLModule.MODULE_6, level = MLLevel.INTERMEDIATE,
      topicName = "Data Transformation",
      introduction = "Skewed numbers like incomes ranging from $20k to $5M violate linear model assumptions. Data Transformation reshapes distributions into cleaner, model-friendly scales.",
      definition = "Data Transformation applies mathematical functions (Log, Square Root, Box-Cox, Polynomial, Binning) to modify feature shape, reduce skewness, or capture non-linear curves.",
      detailedExplanation = "Right-skewed features (house prices, website traffic, salaries) compress nicely under `log(1 + x)` (`np.log1p`), making relationships more linear and reducing outlier leverage. Meanwhile, Polynomial Features (`x, x^2`) let Linear Regression fit curves.",
      importantConcepts = listOf(
        "Log Transform (`log1p`): Compresses heavy right tails; handles zero safely (`log(1+0)=0`).",
        "Binning / Discretization: Groups continuous ages into brackets `[0-18, 19-35, 36+]`).",
        "Polynomial Transform: Generates interaction terms like `x1 * x2` and `x1^2`."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Variance-Stabilizing Transforms", "Log (`np.log1p`), Square Root, Box-Cox / Yeo-Johnson."),
        MLClassificationItem("Expansion & Discretization", "PolynomialFeatures, KBinsDiscretizer.")
      ),
      syntax = """import numpy as np
df["log_income"] = np.log1p(df["income"])  # safe log(1 + x)""",
      exampleSummary = "Compare raw skewed salaries vs `math.log1p(x)` compressed values in Python.",
      workingProgram = """import math

incomes = [20000, 40000, 80000, 1000000]
log_incomes = [round(math.log1p(x), 2) for x in incomes]

raw_ratio = incomes[-1] / incomes[0]
log_ratio = log_incomes[-1] / log_incomes[0]

print("Raw incomes :", incomes)
print("Log1p scale :", log_incomes)
print(f"Max/Min ratio dropped from {raw_ratio:.1f}x to {log_ratio:.2f}x")""",
      sampleInput = "incomes = [20000, 40000, 80000, 1000000]",
      expectedOutput = """Raw incomes : [20000, 40000, 80000, 1000000]
Log1p scale : [9.9, 10.6, 11.29, 13.82]
Max/Min ratio dropped from 50.0x to 1.40x""",
      lineByLineExplanation = listOf(
        MLLineExplanation("math.log1p(x)", "Computes natural log of (1 + x) accurately even when x = 0."),
        MLLineExplanation("raw_ratio vs log_ratio", "Shows how a 50x income gap shrinks cleanly to 1.40x after log transform.")
      ),
      realWorldApplications = listOf(
        "Predicting skewed targets like House Prices or Insurance Claims (`log1p(y)` -> predict -> `expm1`)"),
      advantages = listOf(
        "Improves linear regression R^2 and tames extreme positive skewness"
      ),
      disadvantages = listOf(
        "Standard `log(x)` fails on negative or zero numbers unless shifted or using Yeo-Johnson"
      ),
      importantPoints = listOf(
        "Use `np.log1p(x)` forward and `np.expm1(pred)` when inverting predictions back to dollars!",
        "Tree models (Random Forest, XGBoost) are invariant to monotonic transforms like log, whereas Linear models benefit greatly."
      ),
      practicePrograms = listOf(
        "Verify `round(math.expm1(math.log1p(40000)), 1)` recovers 40000.0 cleanly."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why use `np.log1p(x)` instead of `np.log(x)` in ML preprocessing?",
          "`log(0)` is undefined (`-inf`), whereas `log1p(x) = log(1 + x)` maps 0 safely to 0.0 and maintains floating-point accuracy for tiny x."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which transformation best reduces extreme right-skewness in positive numeric columns like Salary?",
          listOf("Squaring x^2", "Log transformation (`log1p(x)`)", "One-Hot Encoding", "Mode Imputation"),
          1,
          "Logarithmic scaling compresses large positive tails into near-symmetric distributions."
        )
      )
    )
  )
}
