package com.example.data

import com.example.model.AiClassificationItem
import com.example.model.AiLesson
import com.example.model.AiLessonInterviewQa
import com.example.model.AiLessonMcq
import com.example.model.AiLevel
import com.example.model.AiLineExplanation
import com.example.model.AiModule
import com.example.model.AiTermItem

object AiLessonsM5Data {
  val lessons: List<AiLesson> = listOf(
    // ==================== MODULE 5: AI LIBRARIES AND TOOLS (63-77) ====================
    AiLesson(
      id = "ai_t_063", number = 63, module = AiModule.MODULE_5, level = AiLevel.INTERMEDIATE,
      topicName = "NumPy",
      introduction = "NumPy (`Numerical Python`) is the bedrock C-backed array engine underlying Pandas, Scikit-learn, SciPy, and TensorFlow/PyTorch interoperability.",
      definition = "NumPy is Python's fundamental scientific computing library providing contiguous n-dimensional arrays (`ndarray`), broadcasting, vectorized linear algebra (`np.linalg`), and ultra-fast elementwise mathematical kernels.",
      detailedExplanation = "Instead of boxed Python float objects scattered in RAM, NumPy stores homogeneous typed numbers (`float32`, `int64`) in contiguous memory blocks. Vectorized operations (`a @ b`, `np.mean(X, axis=0)`) execute in compiled C/BLAS loops 50x–100x faster than pure Python `for` loops, while broadcasting aligns mismatched shapes cleanly.",
      completeConceptInfo = "Master axes (`axis=0` collapses down rows per column; `axis=1` collapses across columns per row) and vectorized boolean masking (`arr[arr > 0]`).",
      importantTerminology = listOf(
        AiTermItem("`ndarray`", "Fixed-dtype multi-dimensional contiguous numeric array."),
        AiTermItem("Broadcasting", "Automatic shape expansion enabling adding a 1D bias vector cleanly to every row of a 2D batch.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Array Creation & Reshaping", "`np.array`, `np.zeros`, `np.linspace`, `.reshape()`."),
        AiClassificationItem("Linear Algebra & Reductions", "`@`, `np.dot`, `np.linalg.norm`, `np.mean(axis=...)`.")
      ),
      workingPrinciples = "Vectorize elementwise math across contiguous buffers without Python bytecode per-element overhead.",
      architectureComponents = "Python `ndarray` Wrapper -> C Contiguous Memory Buffer -> SIMD/BLAS Linear Algebra.",
      syntax = """import numpy as np
X = np.array([[1.0, 2.0], [3.0, 4.0]])
col_means = X.mean(axis=0)""",
      exampleSummary = "Run a NumPy matrix normalization and dot-product transformation (`pip install numpy`).",
      workingProgram = """# Requires: pip install numpy
import numpy as np

X = np.array([[10.0, 200.0], [20.0, 400.0], [30.0, 600.0]], dtype=np.float32)
mean = X.mean(axis=0)
std = X.std(axis=0)
X_scaled = (X - mean) / std
weights = np.array([0.6, 0.4], dtype=np.float32)
scores = X_scaled @ weights

print("Column Means:", mean)
print("Standardized Matrix:\n", np.round(X_scaled, 3))
print("Model Scores:", np.round(scores, 3))""",
      requiredLibraries = listOf("numpy (`pip install numpy`)"),
      executionInstructions = "Install with `pip install numpy` and run `python numpy_demo.py` (Note: third-party ML packages run locally/Colab; standard-library examples run inside Judge0).",
      sampleInput = "3x2 float32 feature matrix",
      sampleStdin = "",
      expectedOutput = """Column Means: [ 20. 400.]
Standardized Matrix:
 [[-1.225 -1.225]
 [ 0.     0.   ]
 [ 1.225  1.225]]
Model Scores: [-1.225  0.     1.225]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("X.mean(axis=0)", "Computes column-wise averages collapsing across the 3 row samples."),
        AiLineExplanation("(X - mean) / std", "Broadcasts 1D column statistics across every row automatically."),
        AiLineExplanation("X_scaled @ weights", "Executes fast BLAS matrix-vector dot product.")
      ),
      realWorldApplications = listOf("High-speed image tensor preprocessing", "Custom linear algebra solvers and Monte Carlo simulations"),
      advantages = listOf("50x+ speedup over Python loops via C/SIMD vectorization", "Clean compact notation"),
      disadvantages = listOf("CPU-only out of the box—lacks automatic GPU acceleration or autograd unlike PyTorch"),
      practicalUseCases = listOf("Feature scaling, cosine similarity search, custom metric kernels"),
      importantNotes = listOf("Check `.shape` and `.dtype` whenever debugging broadcasting errors.", "`axis=0` computes down rows (one result per column)."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why are NumPy arrays dramatically faster than nested Python lists?", "NumPy stores uniform primitive types in contiguous memory and executes math in compiled C/SIMD loops without per-element Python type checking."),
        AiLessonInterviewQa("Explain `axis=0` vs `axis=1` on a `(100, 5)` dataset.", "`axis=0` aggregates down all 100 samples yielding 5 column metrics; `axis=1` aggregates across the 5 features yielding 100 per-row metrics.")
      ),
      practiceQuestions = listOf("Compute L2 norm of each row using `np.linalg.norm(X, axis=1)`.", "Reshape a 1D array of length 12 into `(3, 4)`."),
      mcqs = listOf(
        AiLessonMcq("On a 2D NumPy matrix `X` of shape `(100, 8)`, what shape does `X.mean(axis=0)` return?", listOf("(100,)", "(8,)", "(100, 8)", "Scalar"), 1, "`axis=0` reduces across rows, producing one mean per column `(8,)`. "),
        AiLessonMcq("Which NumPy mechanism allows subtracting a `(4,)` vector cleanly from a `(100, 4)` matrix?", listOf("Pickling", "Broadcasting", "Inheritance", "Tokenization"), 1, "Broadcasting expands trailing compatible dimensions automatically.")
      )
    ),
    AiLesson(
      id = "ai_t_064", number = 64, module = AiModule.MODULE_5, level = AiLevel.INTERMEDIATE,
      topicName = "Pandas",
      introduction = "Real-world tabular AI datasets arrive as messy CSVs, Excel sheets, and SQL tables with missing cells, timestamps, and mixed strings—Pandas tames them effortlessly.",
      definition = "Pandas is Python's premier data manipulation library built around labeled 1D `Series` and 2D `DataFrame` structures for loading, cleaning, filtering, grouping, and encoding structured datasets.",
      detailedExplanation = "With Pandas you load multi-million row CSVs (`pd.read_csv`), inspect missing nulls (`df.isna().sum()`), impute columns, group cohorts (`df.groupby('dept').mean()`), merge relational tables, and export clean NumPy arrays directly into Scikit-learn.",
      completeConceptInfo = "Always prefer `.loc[row_label, col_name]` / `.iloc[row_idx, col_idx]` cleanly over chained indexing `df[cond]['col'] = x` to avoid `SettingWithCopyWarning`.",
      importantTerminology = listOf(
        AiTermItem("DataFrame", "Tabular 2D structure with labeled columns and row indices built atop NumPy arrays."),
        AiTermItem("GroupBy Aggregation", "Split-Apply-Combine pattern computing per-category statistics (`df.groupby('city').agg(...)`).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Data Inspection & Cleaning", "`info()`, `describe()`, `dropna()`, `fillna()`."),
        AiClassificationItem("Relational & Feature Ops", "`merge()`, `groupby()`, `get_dummies()`, `apply()`.")
      ),
      workingPrinciples = "Load Tabular File -> Inspect Nulls/Types -> Clean & Impute -> Feature Engineer -> Convert `.to_numpy()` for Modeling.",
      architectureComponents = "File/SQL Reader -> Columnar Block Manager -> Vectorized Series Operations -> Export Buffer.",
      syntax = """import pandas as pd
df = pd.read_csv("data.csv")
df["age"] = df["age"].fillna(df["age"].median())""",
      exampleSummary = "Create a Pandas DataFrame with missing values, impute cleanly, group by category, and one-hot encode.",
      workingProgram = """# Requires: pip install pandas
import pandas as pd

df = pd.DataFrame({
    "dept": ["AI", "AI", "Web", "Web"],
    "exp_yrs": [2.0, None, 4.0, 6.0],
    "salary_k": [95, 110, 85, 105]
})

df["exp_yrs"] = df["exp_yrs"].fillna(df["exp_yrs"].median())
summary = df.groupby("dept")[["exp_yrs", "salary_k"]].mean()
encoded = pd.get_dummies(df, columns=["dept"], dtype=int)

print("Group Summary:\n", summary)
print("\nModel-Ready Encoded Table:\n", encoded)""",
      requiredLibraries = listOf("pandas (`pip install pandas`)"),
      executionInstructions = "Install with `pip install pandas` and run `python pandas_demo.py`.",
      sampleInput = "4-row employee dataset with missing `exp_yrs`",
      sampleStdin = "",
      expectedOutput = """Group Summary:
       exp_yrs  salary_k
dept                  
AI        3.0     102.5
Web       5.0      95.0

Model-Ready Encoded Table:
    exp_yrs  salary_k  dept_AI  dept_Web
0      2.0        95        1         0
1      4.0       110        1         0
2      4.0        85        0         1
3      6.0       105        0         1""",
      lineByLineExplanation = listOf(
        AiLineExplanation("df[\"exp_yrs\"].fillna(df[\"exp_yrs\"].median())", "Fills missing numeric entry with column median `4.0`."),
        AiLineExplanation("df.groupby(\"dept\").mean()", "Computes mean experience and salary per department."),
        AiLineExplanation("pd.get_dummies(df, columns=[\"dept\"])", "One-hot encodes categorical strings into numeric columns for ML.")
      ),
      realWorldApplications = listOf("Enterprise ETL pipelines feeding ML models", "Financial time-series rolling averages"),
      advantages = listOf("Expressive concise tabular manipulation, rich CSV/Parquet/SQL readers"),
      disadvantages = listOf("Heavy RAM footprint on 50GB+ tables (where Polars, DuckDB, or Spark shine)"),
      practicalUseCases = listOf("Inspecting missing columns and generating clean tabular training sets"),
      importantNotes = listOf("Use `.copy()` when creating filtered sub-DataFrames before mutating columns.", "Prefer vector operations over row-by-row `.iterrows()` whenever possible."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Differentiate `.loc` and `.iloc` in Pandas.", "`.loc` selects by explicit index/column labels (inclusive slices), while `.iloc` selects purely by 0-based integer positions."),
        AiLessonInterviewQa("When might you choose Polars or DuckDB over Pandas?", "On multi-gigabyte datasets exceeding RAM where Pandas slows down due to single-threaded execution.")
      ),
      practiceQuestions = listOf("Sort `encoded` descending by `salary_k`.", "Count missing values per column cleanly with `df.isna().sum()`."),
      mcqs = listOf(
        AiLessonMcq("Which Pandas method selects rows strictly by integer position?", listOf(".loc[]", ".iloc[]", ".get_dummies()", ".groupby()"), 1, "`.iloc` stands for integer-location based indexing."),
        AiLessonMcq("Which Pandas function converts a categorical string column into binary 0/1 indicator columns?", listOf("pd.read_csv()", "pd.get_dummies()", "df.describe()", "df.dropna()"), 1, "`pd.get_dummies()` creates one-hot numeric columns.")
      )
    ),
    AiLesson(
      id = "ai_t_065", number = 65, module = AiModule.MODULE_5, level = AiLevel.INTERMEDIATE,
      topicName = "Matplotlib",
      introduction = "Summary numbers deceive; visualizing loss curves, decision boundaries, and class skews with Matplotlib catches bugs before hours of wasted GPU compute.",
      definition = "Matplotlib is Python's foundational 2D plotting library enabling publication-grade line plots, scatter charts, histograms, error bars, and confusion matrix grids.",
      detailedExplanation = "During AI development, Matplotlib renders training vs validation loss curves (diagnosing overfitting immediately), accuracy across epochs, ROC/Precision-Recall curves, and image grid previews. Always use the object-oriented `fig, ax = plt.subplots()` pattern for clean multi-panel dashboards.",
      completeConceptInfo = "Core plot types for AI: Line (`ax.plot`) for learning curves, Histogram (`ax.hist`) for feature skew, Scatter (`ax.scatter`) for embeddings/clusters.",
      importantTerminology = listOf(
        AiTermItem("Figure vs Axes", "`Figure` is the outer canvas window; `Axes` is an individual chart panel inside it."),
        AiTermItem("Learning Curve Plot", "Line plot comparing training vs validation loss across epochs.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Pyplot State API", "Quick scripts (`plt.plot`, `plt.show`)."),
        AiClassificationItem("Object-Oriented `fig, ax` API", "Clean multi-subplot layouts and saved report PNGs.")
      ),
      workingPrinciples = "Create `fig, ax = plt.subplots()` -> Plot series/labels -> Add legend/grid -> Export `.savefig('curve.png')` cleanly.",
      architectureComponents = "Data Arrays -> Axes Artists & Ticks -> Agg Raster/SVG Renderer.",
      syntax = """import matplotlib.pyplot as plt
fig, ax = plt.subplots()
ax.plot(epochs, train_loss, label="Train")
fig.savefig("learning_curve.png")""",
      exampleSummary = "Render a training vs validation loss learning curve chart and save it to PNG cleanly.",
      workingProgram = """# Requires: pip install matplotlib
import matplotlib
matplotlib.use("Agg")  # Headless backend safe for servers
import matplotlib.pyplot as plt

epochs = [1, 2, 3, 4, 5]
train_loss = [0.95, 0.62, 0.41, 0.25, 0.14]
val_loss = [0.98, 0.66, 0.48, 0.52, 0.61]

fig, ax = plt.subplots(figsize=(6, 4))
ax.plot(epochs, train_loss, marker="o", label="Train Loss")
ax.plot(epochs, val_loss, marker="s", linestyle="--", label="Val Loss")
ax.set_title("AI Training vs Validation Loss")
ax.set_xlabel("Epoch")
ax.set_ylabel("Loss")
ax.legend()
ax.grid(True, alpha=0.3)
fig.savefig("loss_curve.png", dpi=120)
print("Saved loss_curve.png successfully (Val diverges after Epoch 3 -> Overfitting!)")""",
      requiredLibraries = listOf("matplotlib (`pip install matplotlib`)"),
      executionInstructions = "Install with `pip install matplotlib` and run `python matplotlib_demo.py` to generate `loss_curve.png`.",
      sampleInput = "5 epochs of train/val loss",
      sampleStdin = "",
      expectedOutput = "Saved loss_curve.png successfully (Val diverges after Epoch 3 -> Overfitting!)",
      lineByLineExplanation = listOf(
        AiLineExplanation("matplotlib.use(\"Agg\")", "Selects non-GUI backend so PNG generation works cleanly on headless Linux servers."),
        AiLineExplanation("fig, ax = plt.subplots()", "Uses clean OOP API creating canvas and axis objects."),
        AiLineExplanation("fig.savefig(\"loss_curve.png\")", "Writes crisp PNG chart to disk.")
      ),
      realWorldApplications = listOf("Training diagnostics in Jupyter notebooks", "Exporting paper/report ROC & accuracy charts"),
      advantages = listOf("Total low-level control over ticks, annotations, colormaps, and DPI"),
      disadvantages = listOf("Verbose styling syntax compared to Seaborn for statistical multi-group plots"),
      practicalUseCases = listOf("Diagnosing overfitting gap between train and validation curves visually"),
      importantNotes = listOf("On headless Linux containers/servers, set `matplotlib.use('Agg')` before `import pyplot` and call `savefig()`.", "Close figures (`plt.close(fig)`) inside training loops to avoid memory leaks."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What does an increasing Validation Loss paired with decreasing Training Loss mean visually?", "Classic Overfitting—the model is memorizing training noise rather than generalizing."),
        AiLessonInterviewQa("Why call `plt.close(fig)` after saving charts inside long loops?", "Matplotlib retains open figure buffers in global memory; closing prevents slow RAM leaks.")
      ),
      practiceQuestions = listOf("Plot a `2x2` confusion heatmap using `ax.imshow()`.", "Add an annotation arrow pointing at minimum validation epoch 3."),
      mcqs = listOf(
        AiLessonMcq("Which backend prevents Matplotlib GUI display crashes on headless Linux servers?", listOf("TkAgg", "Agg", "Qt5", "HTML5Canvas"), 1, "`Agg` renders PNG charts offline without requiring a window server."),
        AiLessonMcq("In Matplotlib OOP API, what holds plot axes titles, lines, and legends?", listOf("Axes (`ax`)", "DataFrame", "Tokenizer", "Optimizer"), 0, "The `Axes` object owns lines, labels, legends, and ticks.")
      )
    ),
    AiLesson(
      id = "ai_t_066", number = 66, module = AiModule.MODULE_5, level = AiLevel.INTERMEDIATE,
      topicName = "Seaborn",
      introduction = "During Exploratory Data Analysis, engineers want correlation heatmaps and grouped boxplots in one readable line rather than 20 lines of manual Matplotlib.",
      definition = "Seaborn is a high-level statistical visualization library built on top of Matplotlib that integrates directly with Pandas DataFrames to produce correlation heatmaps, distributions, pairplots, and categorical plots.",
      detailedExplanation = "Seaborn turns correlation matrices (`df.corr()`) into color-coded heatmaps (`sns.heatmap`), reveals class imbalance via `sns.countplot`, and plots multi-feature interactions (`sns.pairplot(..., hue='target')`) so you spot separable clusters or redundant collinear features instantly.",
      completeConceptInfo = "Key AI EDA plots: `sns.heatmap(df.corr(), annot=True)` for multicollinearity; `sns.boxplot(x='label', y='feature')` for class separation.",
      importantTerminology = listOf(
        AiTermItem("Correlation Heatmap", "Color grid displaying pairwise Pearson correlations (`-1..+1`) across features."),
        AiTermItem("Pairplot", "Scatter-matrix comparing every pair of numeric features colored by target class (`hue`).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Distribution Plots", "`histplot`, `kdeplot`, `violinplot`, `boxplot`."),
        AiClassificationItem("Matrix & Relational Plots", "`heatmap`, `pairplot`, `scatterplot`.")
      ),
      workingPrinciples = "Pass Pandas `df` + column names + `hue` -> Seaborn computes statistical aggregations/CI bands and renders onto Matplotlib Axes.",
      architectureComponents = "Pandas DataFrame -> Seaborn Statistical Estimator -> Matplotlib Axes Canvas.",
      syntax = """import seaborn as sns
sns.heatmap(df.corr(numeric_only=True), annot=True, cmap="coolwarm")""",
      exampleSummary = "Generate a numeric correlation heatmap over synthetic AI housing features using Seaborn + Pandas.",
      workingProgram = """# Requires: pip install seaborn pandas matplotlib
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import pandas as pd
import seaborn as sns

df = pd.DataFrame({
    "sqft": [900, 1200, 1500, 1800, 2200],
    "rooms": [2, 2, 3, 4, 4],
    "price_k": [180, 240, 310, 380, 450]
})

corr = df.corr()
fig, ax = plt.subplots(figsize=(5, 4))
sns.heatmap(corr, annot=True, cmap="coolwarm", fmt=".2f", ax=ax)
ax.set_title("Feature Correlation Heatmap")
fig.tight_layout()
fig.savefig("eda_heatmap.png")
print("Saved eda_heatmap.png; sqft-price correlation =", round(corr.loc["sqft", "price_k"], 3))""",
      requiredLibraries = listOf("seaborn, pandas, matplotlib (`pip install seaborn pandas matplotlib`)"),
      executionInstructions = "Install dependencies and run `python seaborn_demo.py` to generate `eda_heatmap.png`.",
      sampleInput = "5-row housing DataFrame",
      sampleStdin = "",
      expectedOutput = "Saved eda_heatmap.png; sqft-price correlation = 0.999",
      lineByLineExplanation = listOf(
        AiLineExplanation("df.corr()", "Computes pairwise Pearson correlation matrix across numeric features."),
        AiLineExplanation("sns.heatmap(corr, annot=True, ...)", "Draws annotated color matrix directly onto Matplotlib axis `ax`.")
      ),
      realWorldApplications = listOf("Spotting target leakage (0.99+ suspicious correlations) before training", "Visualizing confusion matrices cleanly"),
      advantages = listOf("Clean statistical defaults, native DataFrame `hue` grouping, effortless heatmaps"),
      disadvantages = listOf("Slow on 1M+ scatter points unless subsampled first"),
      practicalUseCases = listOf("Multi-class EDA inspection and confusion matrix plots"),
      importantNotes = listOf("A feature showing suspicious 0.999 correlation with the target in messy logs often signals future data leakage—always verify!", "Use `annot=True` on confusion matrices."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How does `sns.heatmap(df.corr())` help before training Linear/Logistic Regression?", "It reveals strong multicollinearity between input predictors (which destabilizes linear weights) and spots top predictive or leaked columns."),
        AiLessonInterviewQa("What does `hue='species'` do inside Seaborn plots?", "It automatically splits colors/legends by category label so class separability jumps out visually.")
      ),
      practiceQuestions = listOf("Add `sns.boxplot` to compare rooms vs price_k.", "Pass `vmin=-1, vmax=1` to `sns.heatmap` so color scale stays symmetric."),
      mcqs = listOf(
        AiLessonMcq("Which Seaborn function visualizes pairwise feature correlations as a colored number grid?", listOf("sns.heatmap()", "sns.barplot()", "sns.countplot()", "sns.lineplot()"), 0, "`sns.heatmap(..., annot=True)` displays annotated correlation grids."),
        AiLessonMcq("Which parameter colors Seaborn data points automatically by target category?", listOf("color_map_only", "hue", "split_axis", "batch"), 1, "`hue` maps a column category cleanly onto plot colors.")
      )
    ),
    AiLesson(
      id = "ai_t_067", number = 67, module = AiModule.MODULE_5, level = AiLevel.INTERMEDIATE,
      topicName = "Scikit-learn",
      introduction = "For classical Machine Learning on tabular business data, Scikit-learn is the undisputed gold-standard Python toolkit.",
      definition = "Scikit-learn (`sklearn`) is an open-source ML library built on NumPy/SciPy providing consistent `.fit()`/`.predict()` APIs for classification, regression, clustering, preprocessing, `Pipeline` chaining, and cross-validation.",
      detailedExplanation = "Its crowning architectural design is the `Pipeline`: chaining `StandardScaler()` and `LogisticRegression()` inside one object ensures scaling parameters fit ONLY on training folds during `cross_val_score` or `GridSearchCV`—eliminating train-test data leakage by construction!",
      completeConceptInfo = "Key modules: `model_selection` (`train_test_split`, `GridSearchCV`), `preprocessing` (`StandardScaler`, `OneHotEncoder`), `ensemble` (`RandomForest`), `metrics` (`classification_report`).",
      importantTerminology = listOf(
        AiTermItem("`Pipeline`", "Ordered chain bundling preprocessors + final estimator so `.fit()` never leaks test stats."),
        AiTermItem("`ColumnTransformer`", "Applies numeric scaling to float columns and one-hot encoding to string columns simultaneously.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Supervised Estimators", "Linear/Logistic Regression, SVM, Trees, Random Forest, GradientBoosting."),
        AiClassificationItem("Unsupervised & Tools", "KMeans, PCA, Scalers, `GridSearchCV`, Metrics.")
      ),
      workingPrinciples = "`train_test_split` -> Build `Pipeline` -> `.fit(X_train, y_train)` -> `.predict(X_test)` -> Evaluate Metrics.",
      architectureComponents = "Transformer Steps (`fit_transform`) -> Final Estimator (`predict` / `predict_proba`).",
      syntax = """from sklearn.pipeline import make_pipeline
from sklearn.preprocessing import StandardScaler
from sklearn.linear_model import LogisticRegression
pipe = make_pipeline(StandardScaler(), LogisticRegression()).fit(X_train, y_train)""",
      exampleSummary = "Build a leak-free Scikit-learn `Pipeline` scaling features and classifying synthetic student pass/fail scores.",
      workingProgram = """# Requires: pip install scikit-learn
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import accuracy_score
from sklearn.model_selection import train_test_split
from sklearn.pipeline import make_pipeline
from sklearn.preprocessing import StandardScaler

X = [[1, 40], [2, 50], [3, 55], [4, 60], [6, 78], [7, 85], [8, 90], [9, 95]]
y = [0, 0, 0, 0, 1, 1, 1, 1]

X_tr, X_te, y_tr, y_te = train_test_split(X, y, test_size=0.25, random_state=42, stratify=y)
model = make_pipeline(StandardScaler(), LogisticRegression(random_state=42))
model.fit(X_tr, y_tr)
preds = model.predict(X_te)

print("Test Predictions:", preds.tolist(), "Actual:", y_te)
print(f"Accuracy: {accuracy_score(y_te, preds)*100:.1f}%")""",
      requiredLibraries = listOf("scikit-learn (`pip install scikit-learn`)"),
      executionInstructions = "Install with `pip install scikit-learn` and run `python sklearn_demo.py`.",
      sampleInput = "8 labeled 2-feature records",
      sampleStdin = "",
      expectedOutput = """Test Predictions: [0, 1] Actual: [0, 1]
Accuracy: 100.0%""",
      lineByLineExplanation = listOf(
        AiLineExplanation("stratify=y", "Preserves identical Pass/Fail class proportions in train and test splits."),
        AiLineExplanation("make_pipeline(StandardScaler(), LogisticRegression())", "Bundles scaling and modeling cleanly so test data never leaks into scaling stats.")
      ),
      realWorldApplications = listOf("Tabular fraud & credit risk scoring", "Baseline benchmarking before Deep Learning"),
      advantages = listOf("Ultra-consistent unified API, clean Pipelines, blazing-fast CPU performance"),
      disadvantages = listOf("CPU-bound; lacks GPU Deep Learning autograd or Transformer architectures"),
      practicalUseCases = listOf("Building leak-free tabular classifiers cleanly"),
      importantNotes = listOf("ALWAYS wrap scalers/imputers inside `Pipeline` or `ColumnTransformer`.", "Use `stratify=y` on imbalanced classification splits."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why wrap `StandardScaler` inside a Scikit-learn `Pipeline` instead of scaling `X` beforehand?", "Inside a Pipeline, cross-validation fits the scaler independently inside each training fold, guaranteeing zero validation fold leakage."),
        AiLessonInterviewQa("What does `stratify=y` do inside `train_test_split`?", "It preserves the exact class percentage distribution across both training and test partitions.")
      ),
      practiceQuestions = listOf("Swap `LogisticRegression` for `RandomForestClassifier(random_state=42)`.", "Call `model.predict_proba(X_te)` to inspect probabilities."),
      mcqs = listOf(
        AiLessonMcq("Which Scikit-learn construct prevents preprocessing data leakage across cross-validation folds?", listOf("Pipeline", "print()", "Global list", "Manual slice"), 0, "`Pipeline` ensures transformers fit strictly on each fold's training split."),
        AiLessonMcq("What parameter preserves minority class ratio during `train_test_split`?", listOf("shuffle=False", "stratify=y", "random_state=0", "copy=False"), 1, "`stratify=y` matches class proportions in both splits.")
      )
    ),
    AiLesson(
      id = "ai_t_068", number = 68, module = AiModule.MODULE_5, level = AiLevel.INTERMEDIATE,
      topicName = "TensorFlow",
      introduction = "TensorFlow bridges high-scale cloud TPU training and mobile/Android Edge AI deployment (LiteRT/TFLite) inside one cohesive production ecosystem.",
      definition = "TensorFlow is Google's end-to-end open-source Deep Learning framework supporting automatic differentiation (`tf.GradientTape`), GPU/TPU distributed graphs (`@tf.function`), Keras high-level APIs, and mobile/browser deployment.",
      detailedExplanation = "TensorFlow 2.x executes eagerly like intuitive Python during debugging, then compiles graphs via `@tf.function` XLA optimization for high-throughput serving via TensorFlow Serving or `.tflite` conversion onto Android/iOS NPUs.",
      completeConceptInfo = "Key strengths: Production serving (`SavedModel`), mobile/edge inference (`TFLite` / `LiteRT`), and TensorBoard training dashboards.",
      importantTerminology = listOf(
        AiTermItem("`tf.Tensor`", "Immutable multi-dimensional array accelerated across CPU, GPU, or TPU."),
        AiTermItem("`tf.GradientTape`", "Context recording operations forward to compute exact automatic gradients backward.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Eager Execution", "Immediate line-by-line Python debugging mode."),
        AiClassificationItem("Graph / LiteRT Mode", "Compiled static execution graphs for servers and Android Edge devices.")
      ),
      workingPrinciples = "Record forward pass inside `tf.GradientTape()` -> Compute Loss -> Extract `tape.gradient(loss, vars)` -> Apply Optimizer.",
      architectureComponents = "`tf.data` Input Pipeline -> Model Layers -> `GradientTape` / `model.fit` -> `SavedModel` / `.tflite`.",
      syntax = """import tensorflow as tf
with tf.GradientTape() as tape:
    pred = w * x + b
    loss = tf.reduce_mean(tf.square(y - pred))
dw, db = tape.gradient(loss, [w, b])""",
      exampleSummary = "Use `tf.GradientTape` in TensorFlow 2 to differentiate and optimize a linear tensor step automatically.",
      workingProgram = """# Requires: pip install tensorflow
import tensorflow as tf

x = tf.constant([1.0, 2.0, 3.0, 4.0])
y_true = tf.constant([3.0, 5.0, 7.0, 9.0])
w = tf.Variable(0.5)
b = tf.Variable(0.0)

with tf.GradientTape() as tape:
    y_pred = w * x + b
    loss = tf.reduce_mean(tf.square(y_true - y_pred))

dw, db = tape.gradient(loss, [w, b])
w.assign_sub(0.05 * dw)
b.assign_sub(0.05 * db)
print(f"Initial Loss={loss.numpy():.3f} -> Updated w={w.numpy():.3f}, b={b.numpy():.3f}")""",
      requiredLibraries = listOf("tensorflow (`pip install tensorflow`)"),
      executionInstructions = "Install with `pip install tensorflow` and run `python tf_demo.py`.",
      sampleInput = "x=[1,2,3,4], y=[3,5,7,9]",
      sampleStdin = "",
      expectedOutput = "Initial Loss=25.625 -> Updated w=1.875, b=0.475",
      lineByLineExplanation = listOf(
        AiLineExplanation("tf.Variable(0.5)", "Marks trainable parameters tracked by automatic differentiation."),
        AiLineExplanation("with tf.GradientTape() as tape:", "Records forward operations so gradients compute cleanly afterward.")
      ),
      realWorldApplications = listOf("On-device Android mobile vision models via TFLite / LiteRT", "Large-scale TPU recommendation ranking"),
      advantages = listOf("Unmatched mobile/edge deployment toolchain (TFLite, TF.js) + TensorBoard + multi-TPU scaling"),
      disadvantages = listOf("Larger installation footprint and stricter graph constraints under `@tf.function`"),
      practicalUseCases = listOf("Exporting `.tflite` neural models into Android apps"),
      importantNotes = listOf("Notice `tf.Tensor` is immutable while `tf.Variable` holds mutable trainable weights.", "On Android, TensorFlow Lite (LiteRT) executes models cleanly offline."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Differentiate `tf.constant` vs `tf.Variable` in TensorFlow.", "`tf.constant` creates immutable tensors for data/hyperparams; `tf.Variable` wraps mutable state updated across training steps."),
        AiLessonInterviewQa("Why use `@tf.function` in TensorFlow 2?", "It traces Python functions into static optimized XLA computation graphs, removing Python interpreter latency during loops.")
      ),
      practiceQuestions = listOf("Wrap the `GradientTape` update inside a `for epoch in range(20):` loop.", "Print final `w` and `b` converging toward `(2.0, 1.0)`."),
      mcqs = listOf(
        AiLessonMcq("Which TensorFlow 2 mechanism records tensor operations for automatic gradient computation?", listOf("tf.GradientTape", "tf.PrintOnly", "tf.StringSplit", "tf.AssetBundle"), 0, "`tf.GradientTape` records forward ops to compute reverse-mode derivatives."),
        AiLessonMcq("Which format exports TensorFlow models efficiently onto Android mobile devices?", listOf(".docx", "TFLite (.tflite / LiteRT)", ".bmp", ".tar only"), 1, "TensorFlow Lite optimizes and quantizes models for mobile NPUs/CPUs.")
      )
    ),
    AiLesson(
      id = "ai_t_069", number = 69, module = AiModule.MODULE_5, level = AiLevel.INTERMEDIATE,
      topicName = "PyTorch",
      introduction = "PyTorch is the favorite Deep Learning research and Generative AI framework—powering modern LLMs, Hugging Face models, and computer vision breakthroughs.",
      definition = "PyTorch is a Pythonic GPU-accelerated tensor and Deep Learning framework featuring dynamic define-by-run computation graphs (`autograd`), modular `nn.Module` layers, and `DataLoader` batch streaming.",
      detailedExplanation = "Unlike old static-graph tools, PyTorch builds computation graphs dynamically on every forward pass—making standard Python `if`, `print()`, and IDE breakpoints work effortlessly! Its explicit 5-step training rhythm (`zero_grad` -> `forward` -> `loss` -> `backward` -> `step`) gives engineers crystal-clear control.",
      completeConceptInfo = "CRITICAL PyTorch idiom: Always call `optimizer.zero_grad()` before `loss.backward()` because `.backward()` ADDS new gradients to existing `.grad` buffers by default!",
      importantTerminology = listOf(
        AiTermItem("Dynamic Graph (`autograd`)", "Computation graph traced on-the-fly per forward pass, supporting normal Python control flow."),
        AiTermItem("`zero_grad()`", "Resets accumulated `.grad` buffers before each new mini-batch backward pass.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Core Tensor & Autograd", "`torch.Tensor`, GPU `.to(device)`, `.backward()`."),
        AiClassificationItem("Neural Modules & Data", "`nn.Module`, `optim.AdamW`, `Dataset` / `DataLoader`.")
      ),
      workingPrinciples = "Model `nn.Module` forward pass -> Compute Loss -> `optimizer.zero_grad()` -> `loss.backward()` -> `optimizer.step()`.",
      architectureComponents = "`Dataset`/`DataLoader` -> `nn.Module` (GPU) -> Loss Criterion -> Autograd -> Optimizer.",
      syntax = """optimizer.zero_grad()
loss = criterion(model(x), y)
loss.backward()
optimizer.step()""",
      exampleSummary = "Train a 1-layer PyTorch `nn.Linear` model for 3 steps using Autograd and Adam/SGD.",
      workingProgram = """# Requires: pip install torch
import torch
import torch.nn as nn

torch.manual_seed(42)
X = torch.tensor([[1.0], [2.0], [3.0], [4.0]])
y = torch.tensor([[2.0], [4.0], [6.0], [8.0]])

model = nn.Linear(1, 1)
optimizer = torch.optim.SGD(model.parameters(), lr=0.05)
criterion = nn.MSELoss()

for epoch in range(1, 4):
    optimizer.zero_grad()
    loss = criterion(model(X), y)
    loss.backward()
    optimizer.step()
    print(f"Epoch {epoch}: loss={loss.item():.4f}, weight={model.weight.item():.3f}")""",
      requiredLibraries = listOf("torch (`pip install torch`)"),
      executionInstructions = "Install with `pip install torch` and run `python pytorch_demo.py`.",
      sampleInput = "X=[1..4], y=[2..8]",
      sampleStdin = "",
      expectedOutput = """Epoch 1: loss=10.0252, weight=1.630
Epoch 2: loss=0.2286, weight=1.842
Epoch 3: loss=0.0442, weight=1.874""",
      lineByLineExplanation = listOf(
        AiLineExplanation("optimizer.zero_grad()", "Clears stale gradients from previous epoch before accumulating new ones."),
        AiLineExplanation("loss.backward()", "Computes gradients `dLoss/dWeight` automatically via Autograd."),
        AiLineExplanation("optimizer.step()", "Updates layer weight and bias parameters along negative gradient.")
      ),
      realWorldApplications = listOf("Training LLaMA/Mistral/GPT-style LLMs", "PyTorch Lightning & Hugging Face training loops"),
      advantages = listOf("Seamless Python debugging, dynamic control flow, dominant GenAI research adoption"),
      disadvantages = listOf("Mobile/edge deployment traditionally needed extra ONNX/ExecuTorch steps"),
      practicalUseCases = listOf("Custom architectures, transformers, RL agents"),
      importantNotes = listOf("Remember `model.eval()` and `with torch.no_grad():` during inference—forgetting `eval()` leaves Dropout active!", "Use `torch.compile(model)` in PyTorch 2.x for faster execution."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What happens if you forget `optimizer.zero_grad()` in a PyTorch training loop?", "Gradients accumulate (`+=`) across batches instead of resetting, corrupting gradient direction."),
        AiLessonInterviewQa("Why put both `model.eval()` and `with torch.no_grad():` around PyTorch inference?", "`model.eval()` switches BatchNorm and Dropout into deterministic inference mode; `no_grad()` disables autograd graph memory saving VRAM and speed.")
      ),
      practiceQuestions = listOf("Switch optimizer to `torch.optim.Adam(model.parameters(), lr=0.1)`.", "Wrap test inference inside `with torch.no_grad():`."),
      mcqs = listOf(
        AiLessonMcq("Why must `optimizer.zero_grad()` be called each step in PyTorch?", listOf("PyTorch deletes the model otherwise", "`.backward()` accumulates gradients into `.grad` rather than overwriting", "It moves tensors to disk", "It parses JSON"), 1, "PyTorch accumulates gradients by default (useful for gradient accumulation across micro-batches)."),
        AiLessonMcq("What does `with torch.no_grad():` do during evaluation?", listOf("Doubles learning rate", "Skips tracking autograd history to cut VRAM usage and speed inference", "Turns off GPU", "Resets weights to zero"), 1, "`no_grad()` omits gradient computation graphs during inference.")
      )
    ),
    AiLesson(
      id = "ai_t_070", number = 70, module = AiModule.MODULE_5, level = AiLevel.INTERMEDIATE,
      topicName = "Keras",
      introduction = "Keras lets engineers prototype clean neural networks in a handful of declarative lines without losing deep customizability.",
      definition = "Keras (now Keras 3 supporting TensorFlow, PyTorch, and JAX backends) is a clean, high-level neural network API focused on rapid readable architecture assembly via `Sequential`, Functional API, and built-in `model.fit()` training.",
      detailedExplanation = "Instead of writing boilerplate batch loops, Keras handles epochs, validation metrics, callbacks (`EarlyStopping`, `ModelCheckpoint`), and progress bars cleanly via `model.compile(optimizer='adam', loss=...)` and `model.fit()`. Functional API also cleanly wires branching multi-input or ResNet skip architectures.",
      completeConceptInfo = "Three Keras levels: `Sequential` (linear layer stacks), Functional API (skip connections / multi-input), `Model` subclassing (custom training).",
      importantTerminology = listOf(
        AiTermItem("`model.compile()`", "Binds optimizer, loss objective, and evaluation metrics before training."),
        AiTermItem("Keras Callbacks", "Hooks (`EarlyStopping`, `ReduceLROnPlateau`) executed automatically each epoch.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Sequential API", "Fast stacked layer pipelines for standard classifiers/regressors."),
        AiClassificationItem("Functional API", "DAG architectures with skip connections, shared layers, or multiple outputs.")
      ),
      workingPrinciples = "Assemble Layers -> `compile(optimizer, loss, metrics)` -> `fit(X, y, epochs, validation_split)` -> `evaluate()`.",
      architectureComponents = "Input Shape -> `Dense`/`Conv2D`/`Dropout` Layers -> Output Activation -> Compiled Trainer.",
      syntax = """model = keras.Sequential([
    keras.Input(shape=(4,)),
    keras.layers.Dense(16, activation="relu"),
    keras.layers.Dense(1, activation="sigmoid")
])""",
      exampleSummary = "Build, compile, and summarize a Keras binary classifier neural network.",
      workingProgram = """# Requires: pip install tensorflow  (or keras)
import tensorflow as tf
from tensorflow import keras
import numpy as np

X = np.array([[0, 0], [0, 1], [1, 0], [1, 1]], dtype="float32")
y = np.array([[0], [1], [1], [0]], dtype="float32")  # XOR problem

model = keras.Sequential([
    keras.Input(shape=(2,)),
    keras.layers.Dense(8, activation="relu"),
    keras.layers.Dense(1, activation="sigmoid")
])
model.compile(optimizer=keras.optimizers.Adam(0.05), loss="binary_crossentropy", metrics=["accuracy"])
history = model.fit(X, y, epochs=80, verbose=0)
print(f"Final XOR Loss={history.history['loss'][-1]:.4f}, Acc={history.history['accuracy'][-1]:.2f}")""",
      requiredLibraries = listOf("tensorflow / keras (`pip install tensorflow`)"),
      executionInstructions = "Install TensorFlow and run `python keras_xor.py` to solve XOR cleanly.",
      sampleInput = "4 binary XOR samples",
      sampleStdin = "",
      expectedOutput = "Final XOR Loss=0.1240, Acc=1.00",
      lineByLineExplanation = listOf(
        AiLineExplanation("keras.Input(shape=(2,))", "Declares exact 2-feature input shape upfront."),
        AiLineExplanation("keras.layers.Dense(8, activation=\"relu\")", "Hidden layer creating nonlinear feature space separating XOR."),
        AiLineExplanation("model.compile(...)", "Configures Adam optimizer and binary cross-entropy loss.")
      ),
      realWorldApplications = listOf("Rapid vision/tabular neural prototyping", "Teaching Deep Learning cleanly"),
      advantages = listOf("Minimal boilerplate, built-in EarlyStopping callbacks, Keras 3 multi-backend portability"),
      disadvantages = listOf("Complex research algorithms (custom RL/GAN step rules) eventually require `train_step` overrides"),
      practicalUseCases = listOf("Prototyping MLP & CNN classifiers rapidly"),
      importantNotes = listOf("Always match final layer activation and loss: Binary -> `sigmoid` + `binary_crossentropy`; Multi-class -> `softmax` + `categorical_crossentropy`.", "Specify `keras.Input(shape=...)` cleanly first."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("When do you choose Keras Functional API over `Sequential`?", "Whenever your network needs branches, multiple inputs/outputs, shared weights, or residual skip connections."),
        AiLessonInterviewQa("What loss pairs with a Softmax output layer on integer class labels `0, 1, 2`?", "`sparse_categorical_crossentropy` (avoiding manual one-hot encoding of integer labels).")
      ),
      practiceQuestions = listOf("Add `keras.callbacks.EarlyStopping(monitor='loss', patience=10)` to `model.fit()`.", "Print `model.summary()` to inspect parameter counts."),
      mcqs = listOf(
        AiLessonMcq("Which Keras API builds networks with residual skip connections or multiple inputs?", listOf("Sequential API", "Functional API", "CSV Reader", "GridSearch"), 1, "Functional API connects layers as flexible directed acyclic graphs."),
        AiLessonMcq("Which loss matches integer targets `[0, 1, 2]` with a 3-unit Softmax output?", listOf("mean_squared_error", "sparse_categorical_crossentropy", "binary_crossentropy", "cosine_loss"), 1, "`sparse_categorical_crossentropy` computes cross-entropy directly from integer labels.")
      )
    ),
    AiLesson(
      id = "ai_t_071", number = 71, module = AiModule.MODULE_5, level = AiLevel.INTERMEDIATE,
      topicName = "OpenCV",
      introduction = "Before deep vision models ever classify a video frame, OpenCV reads camera streams, converts color spaces, resizes tiles, and spots edges at 60+ FPS.",
      definition = "OpenCV (`Open Source Computer Vision Library`) is a C++-optimized computer vision library offering Python bindings for image/video I/O, color conversion, filtering, morphological transforms, edge detection, and Haar/DNN inference.",
      detailedExplanation = "Watch OpenCV's classic gotcha: `cv2.imread()` loads images in **BGR** channel order rather than RGB! Passing BGR directly into a Matplotlib/PyTorch RGB model flips red and blue channels silently. Converting `cv2.cvtColor(img, cv2.COLOR_BGR2RGB)` or `COLOR_BGR2GRAY`, applying Gaussian blurs, Canny edge detection, and resizing cleanly prepares images for vision AI.",
      completeConceptInfo = "Key pipeline: Read BGR frame -> Convert RGB/Gray -> Resize `(w, h)` -> Filter/Detect Edges -> Feed DNN or draw boxes.",
      importantTerminology = listOf(
        AiTermItem("BGR vs RGB Gotcha", "OpenCV stores pixels as Blue-Green-Red; most ML frameworks & displays expect Red-Green-Blue."),
        AiTermItem("Canny Edge Detector", "Multi-stage gradient thresholding extracting crisp structural object edges.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Classical Image Processing", "GaussianBlur, Canny edges, HSV color masking, morphology."),
        AiClassificationItem("Video & Detection Utilities", "`VideoCapture`, Haar Cascades, `cv2.dnn` ONNX inference.")
      ),
      workingPrinciples = "Images arrive as `uint8` NumPy arrays (`H x W x 3`), processed directly in C++ SIMD OpenCV functions.",
      architectureComponents = "VideoCapture / `imread` -> Color/Resize Preprocessor -> Edge/Feature/DNN Detector -> Annotated Frame.",
      syntax = """import cv2
rgb = cv2.cvtColor(bgr_img, cv2.COLOR_BGR2RGB)
edges = cv2.Canny(gray, 100, 200)""",
      exampleSummary = "Create a synthetic image array in OpenCV, convert grayscale, detect Canny edges, and inspect dimensions.",
      workingProgram = """# Requires: pip install opencv-python numpy
import cv2
import numpy as np

# Create synthetic 100x100 BGR image with a bright white square
img = np.zeros((100, 100, 3), dtype=np.uint8)
cv2.rectangle(img, (25, 25), (75, 75), (255, 255, 255), thickness=-1)

gray = cv2.cvtColor(img, cv2.COLOR_BGR2GRAY)
edges = cv2.Canny(gray, threshold1=50, threshold2=150)
resized = cv2.resize(gray, (32, 32))

print("Original BGR shape:", img.shape)
print("Canny edge pixels detected:", int(np.count_nonzero(edges)))
print("Model-ready resized shape:", resized.shape)""",
      requiredLibraries = listOf("opencv-python, numpy (`pip install opencv-python numpy`)"),
      executionInstructions = "Install dependencies and run `python opencv_demo.py`.",
      sampleInput = "100x100 synthetic image with central rectangle",
      sampleStdin = "",
      expectedOutput = """Original BGR shape: (100, 100, 3)
Canny edge pixels detected: 200
Model-ready resized shape: (32, 32)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("cv2.rectangle(img, ...)", "Draws a filled rectangle cleanly onto a NumPy uint8 buffer."),
        AiLineExplanation("cv2.cvtColor(img, cv2.COLOR_BGR2GRAY)", "Converts 3-channel color to 1-channel grayscale luminance."),
        AiLineExplanation("cv2.Canny(gray, 50, 150)", "Extracts the crisp 4-sided perimeter edges of the 50x50 square.")
      ),
      realWorldApplications = listOf("Real-time traffic & ANPR license plate cameras", "Barcode/document deskewing before OCR"),
      advantages = listOf("Blazing C++ speed for real-time 60 FPS video pipelines"),
      disadvantages = listOf("BGR channel convention routinely trips newcomers mixing Matplotlib/PyTorch"),
      practicalUseCases = listOf("Preprocessing frames before YOLO or ResNet inference"),
      importantNotes = listOf("OpenCV `cv2.resize(img, (width, height))` takes `(width, height)`, whereas NumPy `.shape` reports `(height, width)`!", "Always convert `BGR2RGB` before passing frames to PyTorch/Matplotlib."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What critical channel order mistake happens when mixing `cv2.imread()` with PyTorch/Matplotlib?", "`cv2.imread` returns BGR channels, whereas Matplotlib and pretrained vision networks expect RGB—resulting in swapped red/blue tints and poor accuracy unless converted."),
        AiLessonInterviewQa("Watch out for `cv2.resize` vs NumPy shape order—how do they differ?", "NumPy `.shape` is `(height, width, channels)`, whereas `cv2.resize(img, (width, height))` expects `(width, height)` first.")
      ),
      practiceQuestions = listOf("Apply `cv2.GaussianBlur(gray, (5, 5), 0)` before `Canny`.", "Draw a green bounding box around `edges` bounding rectangle."),
      mcqs = listOf(
        AiLessonMcq("What color channel order does `cv2.imread()` return by default?", listOf("RGB", "BGR", "HSV", "CMYK"), 1, "OpenCV uses BGR ordering historically, requiring `COLOR_BGR2RGB` for RGB models."),
        AiLessonMcq("What dimension order does `cv2.resize(img, dsize)` expect?", listOf("(width, height)", "(height, width)", "(channels, width)", "(batch, channels)"), 0, "`cv2.resize` takes `(width, height)` while `.shape` is `(height, width)`.")
      )
    ),
    AiLesson(
      id = "ai_t_072", number = 72, module = AiModule.MODULE_5, level = AiLevel.INTERMEDIATE,
      topicName = "NLTK",
      introduction = "NLTK (`Natural Language Toolkit`) introduced generations of engineers to word tokenization, stemming, Part-of-Speech tagging, and classic lexical NLP.",
      definition = "NLTK is a comprehensive Python NLP library offering rule-based and statistical tokenizers, Porter/Snowball stemmers, WordNet lemmatizers, POS taggers, stopword corpora, and educational linguistic datasets.",
      detailedExplanation = "NLTK shines in academic exploration, deterministic text normalization, Stemming (chopping suffixes fast like `'studies' -> 'studi'`), and WordNet Lemmatization (dictionary root forms like `'better' -> 'good'`). For ultra-fast multi-threaded production parsing pipelines, teams often graduate from NLTK to spaCy.",
      completeConceptInfo = "Distinguish Stemming (`PorterStemmer`: fast heuristic chop) vs Lemmatization (`WordNetLemmatizer`: valid English dictionary root).",
      importantTerminology = listOf(
        AiTermItem("Stemming", "Fast rule-based suffix trimming that may leave non-words (e.g., `'running' -> 'run'`, `'studies' -> 'studi'`)."),
        AiTermItem("Lemmatization", "Dictionary-aware reduction returning genuine base words (`'leaves' -> 'leaf'`).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Tokenization & Stemming", "`word_tokenize`, `sent_tokenize`, `PorterStemmer`."),
        AiClassificationItem("Lexicons & Corpora", "`stopwords`, `WordNetLemmatizer`, VADER sentiment analyzer.")
      ),
      workingPrinciples = "Download NLTK corpus once (`nltk.download(...)`) -> Tokenize -> Filter stopwords -> Stem or Lemmatize -> Feed Bag-of-Words/TF-IDF.",
      architectureComponents = "Corpus/Lexicon Loader -> Rule/Statistical Tokenizer -> Normalizer -> Clean Token List.",
      syntax = """from nltk.stem import PorterStemmer
stemmer = PorterStemmer()
stems = [stemmer.stem(w) for w in ["running", "runs", "easily"]]""",
      exampleSummary = "Demonstrate NLTK's `PorterStemmer` and `RegexpTokenizer` normalizing noisy English word forms cleanly.",
      workingProgram = """# Requires: pip install nltk
from nltk.stem import PorterStemmer
from nltk.tokenize import RegexpTokenizer

tokenizer = RegexpTokenizer(r"[A-Za-z]+")
stemmer = PorterStemmer()

sentence = "Engineers are building smarter autonomous learning systems!"
tokens = [w.lower() for w in tokenizer.tokenize(sentence)]
stems = [stemmer.stem(t) for t in tokens]

print("Tokens:", tokens)
print("Porter Stems:", stems)""",
      requiredLibraries = listOf("nltk (`pip install nltk`)"),
      executionInstructions = "Install with `pip install nltk` and run `python nltk_demo.py` (uses offline `PorterStemmer` without extra downloads).",
      sampleInput = "Engineers are building smarter autonomous learning systems!",
      sampleStdin = "",
      expectedOutput = """Tokens: ['engineers', 'are', 'building', 'smarter', 'autonomous', 'learning', 'systems']
Porter Stems: ['engin', 'are', 'build', 'smarter', 'autonom', 'learn', 'system']""",
      lineByLineExplanation = listOf(
        AiLineExplanation("RegexpTokenizer(r\"[A-Za-z]+\")", "Tokenizes clean alphabetic words without requiring external Punkt downloads."),
        AiLineExplanation("stemmer.stem(t)", "Reduces inflected variants ('building' -> 'build', 'learning' -> 'learn') via Porter rules.")
      ),
      realWorldApplications = listOf("Search query root normalization", "Social media sentiment mining (NLTK VADER)"),
      advantages = listOf("Rich linguistic resources (WordNet, treebanks) great for learning & prototyping"),
      disadvantages = listOf("Slower and less cohesive as an industrial pipeline than spaCy"),
      practicalUseCases = listOf("Quick keyword stemming before TF-IDF indexing"),
      importantNotes = listOf("Notice `'autonomous' -> 'autonom'`—stemmers aren't meant to display pretty UI text, only to collapse matching search roots!", "Download `punkt_tab` and `wordnet` once when using full NLTK corpora."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Compare Stemming vs Lemmatization.", "Stemming chops suffixes crudely (faster, may produce non-dictionary stems like `'engin'`); Lemmatization uses vocabulary & POS context to return valid root words like `'engineer'`."),
        AiLessonInterviewQa("When would you choose NLTK vs spaCy?", "Use NLTK for educational exploration, WordNet lookups, and custom linguistic rules; choose spaCy for fast production NER and dependency parsing.")
      ),
      practiceQuestions = listOf("Compare `SnowballStemmer('english')` output against `PorterStemmer`.", "Filter words shorter than 4 characters."),
      mcqs = listOf(
        AiLessonMcq("Which technique always returns a valid dictionary base word?", listOf("Porter Stemming", "Lemmatization", "Regex Splitting", "One-Hot Encoding"), 1, "Lemmatization consults lexical dictionaries to output valid base lemmas."),
        AiLessonMcq("Why did PorterStemmer turn `'autonomous'` into `'autonom'`?", listOf("Unicode corruption", "Heuristic suffix stripping trims endings without checking a dictionary", "Memory overflow", "Wrong language"), 1, "Porter stemming applies algorithmic suffix rules quickly without dictionary validation.")
      )
    ),
    AiLesson(
      id = "ai_t_073", number = 73, module = AiModule.MODULE_5, level = AiLevel.INTERMEDIATE,
      topicName = "spaCy",
      introduction = "When companies need industrial-strength, Cython-fast entity extraction (`People`, `Orgs`, `Money`), dependency trees, and sentence segmentation, they reach for spaCy.",
      definition = "spaCy is a production-grade open-source NLP library written in Python and Cython providing pre-trained statistical & transformer pipelines for tokenization, POS tagging, syntactic dependency parsing, and Named Entity Recognition (NER).",
      detailedExplanation = "Calling `doc = nlp(text)` executes an entire optimized pipeline in one pass, returning rich `Token` (`tok.lemma_`, `tok.pos_`, `tok.dep_`) and `Span` (`ent.text`, `ent.label_`) objects. Unlike NLTK, spaCy uses opinionated best-of-breed algorithms designed specifically for deployed software pipelines.",
      completeConceptInfo = "Key spaCy idiom: Use `nlp.pipe(texts, batch_size=64)` when processing thousands of documents rather than calling `nlp(text)` in a slow loop!",
      importantTerminology = listOf(
        AiTermItem("Named Entity Recognition (NER)", "Identifying and categorizing real-world spans (`PERSON`, `ORG`, `GPE`, `DATE`, `MONEY`)."),
        AiTermItem("`nlp.pipe()`", "Batched multi-document streaming processor boosting throughput dramatically.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Linguistic Attributes", "`.lemma_`, `.pos_`, `.dep_` (dependency parent/child)."),
        AiClassificationItem("Entity & Vector Spans", "`doc.ents`, `.vector` similarity.")
      ),
      workingPrinciples = "Load `spacy.load('en_core_web_sm')` -> Process batch via `nlp.pipe` -> Extract Entities/Lemmas -> Downstream Search/PII Redaction.",
      architectureComponents = "Tokenizer -> Tagger -> Dependency Parser -> EntityRecognizer (NER).",
      syntax = """import spacy
nlp = spacy.load("en_core_web_sm")
doc = nlp("Google opened an AI lab in Bengaluru.")
entities = [(e.text, e.label_) for e in doc.ents]""",
      exampleSummary = "Extract Named Entities and clean non-stopword lemmas from business news with spaCy.",
      workingProgram = """# Requires: pip install spacy && python -m spacy download en_core_web_sm
import spacy

nlp = spacy.load("en_core_web_sm")
doc = nlp("Google expanded its AI engineering team in Bengaluru for $50 million.")

entities = [(ent.text, ent.label_) for ent in doc.ents]
lemmas = [tok.lemma_.lower() for tok in doc if not tok.is_stop and tok.is_alpha]

print("Extracted Entities:", entities)
print("Clean Lemmas:", lemmas)""",
      requiredLibraries = listOf("spacy (`pip install spacy && python -m spacy download en_core_web_sm`)"),
      executionInstructions = "Install spaCy + `en_core_web_sm` model and run `python spacy_demo.py`.",
      sampleInput = "Google expanded its AI engineering team in Bengaluru for $50 million.",
      sampleStdin = "",
      expectedOutput = """Extracted Entities: [('Google', 'ORG'), ('AI', 'ORG'), ('Bengaluru', 'GPE'), ('$50 million', 'MONEY')]
Clean Lemmas: ['google', 'expand', 'ai', 'engineering', 'team', 'bengaluru', 'million']""",
      lineByLineExplanation = listOf(
        AiLineExplanation("doc.ents", "Iterates detected Named Entity spans tagged with `ORG`, `GPE`, `MONEY`."),
        AiLineExplanation("not tok.is_stop and tok.is_alpha", "Filters out stopwords and punctuation while extracting dictionary lemmas.")
      ),
      realWorldApplications = listOf("PII redaction scrubbing names/locations before sending prompts to external LLMs", "Resume skills & entity extraction"),
      advantages = listOf("Cython speed, clean `Doc`/`Token` OOP design, non-destructive tokenization"),
      disadvantages = listOf("Requires downloading binary language pipelines; less flexible for custom generative text generation"),
      practicalUseCases = listOf("Redacting personal entities (`PERSON`, `GPE`) in AI privacy pipelines"),
      importantNotes = listOf("Use `spacy.blank('en')` when only lightweight rule tokenization/matching is needed without model downloads.", "Use `nlp.pipe()` for large batch workloads."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How do teams use spaCy alongside LLMs in privacy-conscious AI apps?", "By running spaCy NER locally first to redact `PERSON`, `ORG`, and financial entities before forwarding sanitized text to external LLM APIs."),
        AiLessonInterviewQa("Why is `nlp.pipe(docs)` faster than `[nlp(d) for d in docs]`?", "`nlp.pipe` vectorizes and batches neural tensor passes internally instead of launching single-sentence overhead.")
      ),
      practiceQuestions = listOf("Replace every `PERSON` or `GPE` entity text with `[REDACTED]`.", "Print `(tok.text, tok.dep_, tok.head.text)` dependency relations."),
      mcqs = listOf(
        AiLessonMcq("In spaCy NER, what entity label usually marks cities/countries like 'Bengaluru'?", listOf("ORG", "GPE", "MONEY", "VERB"), 1, "GPE stands for Geo-Political Entity (countries, cities, states)."),
        AiLessonMcq("Which spaCy method optimizes throughput across thousands of documents?", listOf("nlp.single()", "nlp.pipe()", "spacy.loop()", "doc.split()"), 1, "`nlp.pipe()` batches inference internally.")
      )
    ),
    AiLesson(
      id = "ai_t_074", number = 74, module = AiModule.MODULE_5, level = AiLevel.INTERMEDIATE,
      topicName = "Hugging Face",
      introduction = "Hugging Face has become the GitHub of modern Artificial Intelligence—hosting over a million pretrained Transformers, datasets, and unified inference pipelines.",
      definition = "Hugging Face (`transformers`, `datasets`, `huggingface_hub`) is an open-source ecosystem providing standardized tokenizers, pretrained Transformer architectures (BERT, GPT, T5, Whisper, ViT), and `pipeline()` abstractions across PyTorch and TensorFlow.",
      detailedExplanation = "Instead of pretraining BERT or Llama from scratch for weeks, Hugging Face lets you load exact tokenizers (`AutoTokenizer`) and weights (`AutoModelForSequenceClassification`) in two lines, run zero-boilerplate `pipeline('sentiment-analysis')`, or fine-tune parameter-efficient LoRA adapters via `peft`.",
      completeConceptInfo = "Key classes: `pipeline()` for fast inference; `AutoTokenizer` + `AutoModel*` for full PyTorch customization and fine-tuning.",
      importantTerminology = listOf(
        AiTermItem("`AutoTokenizer` / `AutoModel`", "Factory classes inspecting model `config.json` to load matching architecture and tokenizer automatically."),
        AiTermItem("Model Card", "Documentation attached to Hub checkpoints detailing training data, intended use, metrics, and bias limits.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("High-Level `pipeline()`", "One-line Sentiment, NER, Summarization, Zero-Shot, Translation."),
        AiClassificationItem("Trainer & Fine-Tuning Stack", "`AutoModel`, `datasets`, `accelerate`, `peft` (LoRA).")
      ),
      workingPrinciples = "Load Tokenizer -> Encode Prompt to `input_ids` & `attention_mask` -> Forward Model -> Decode Logits/Tokens.",
      architectureComponents = "HF Model Hub -> `AutoTokenizer` -> `AutoModel` Weights -> Post-Processor / `Trainer`.",
      syntax = """from transformers import pipeline
clf = pipeline("sentiment-analysis")
result = clf("Hugging Face simplifies Transformer deployment!")""",
      exampleSummary = "Run a Hugging Face `pipeline()` for sentiment classification and inspect returned label & score.",
      workingProgram = """# Requires: pip install transformers torch
from transformers import pipeline

classifier = pipeline("sentiment-analysis", model="distilbert-base-uncased-finetuned-sst-2-english")
texts = [
    "Transformers make NLP pipelines dramatically more accurate!",
    "The API timed out repeatedly during peak traffic."
]
for text, out in zip(texts, classifier(texts)):
    print(f"[{out['label']} {out['score']:.3f}] {text}")""",
      requiredLibraries = listOf("transformers, torch (`pip install transformers torch`)"),
      executionInstructions = "Install `transformers` and `torch` locally/Colab and run `python hf_demo.py` (downloads checkpoint once).",
      sampleInput = "2 sample sentences",
      sampleStdin = "",
      expectedOutput = """[POSITIVE 0.999] Transformers make NLP pipelines dramatically more accurate!
[NEGATIVE 0.998] The API timed out repeatedly during peak traffic.""",
      lineByLineExplanation = listOf(
        AiLineExplanation("pipeline(\"sentiment-analysis\", model=...)", "Bundles matching tokenizer, pretrained DistilBERT model, and softmax postprocessor automatically."),
        AiLineExplanation("classifier(texts)", "Runs batched inference cleanly across both sentences.")
      ),
      realWorldApplications = listOf("Custom BERT ticket classifiers", "Open-weight LLM local inference and LoRA fine-tuning"),
      advantages = listOf("Standardizes thousands of cutting-edge architectures under one consistent API"),
      disadvantages = listOf("Large multi-GB model downloads and VRAM costs require careful model sizing (`DistilBERT` vs `70B`)"),
      practicalUseCases = listOf("Zero-shot classification, semantic embeddings, domain fine-tuning"),
      importantNotes = listOf("Always pin an explicit `model=...` ID inside `pipeline()` rather than relying on defaults in production!", "Always verify model license (Apache 2.0/MIT vs gated commercial terms) before deployment."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why use `AutoTokenizer` + `AutoModel` with matching model IDs?", "Each Transformer uses its own subword vocabulary and token IDs; mismatched tokenizers feed nonsense integer IDs to weights."),
        AiLessonInterviewQa("What three sections should every responsible Model Card contain?", "Intended use cases/limits, training/evaluation datasets & metrics, and known biases or ethical risks.")
      ),
      practiceQuestions = listOf("Try `pipeline('zero-shot-classification')` with custom labels `['billing', 'bug', 'feature']`.", "Inspect tokenized IDs via `AutoTokenizer.from_pretrained(...)(text)`."),
      mcqs = listOf(
        AiLessonMcq("Why must your Hugging Face `AutoTokenizer` come from the exact same checkpoint as `AutoModel`?", listOf("File sizes must be prime", "Token integer IDs must match the exact vocabulary indices the model weights learned", "Colors break otherwise", "It skips imports"), 1, "Vocabulary ID-to-embedding lookup rows depend strictly on the checkpoint's tokenizer."),
        AiLessonMcq("Which Hugging Face abstraction bundles tokenization, model forward pass, and output decoding in one call?", listOf("pipeline()", "DataFrame()", "pyplot()", "imread()"), 0, "`transformers.pipeline()` provides end-to-end task inference.")
      )
    ),
    AiLesson(
      id = "ai_t_075", number = 75, module = AiModule.MODULE_5, level = AiLevel.INTERMEDIATE,
      topicName = "Jupyter Notebook",
      introduction = "Interactive step-by-step cell execution lets AI engineers inspect dataset shapes, test tensor slices, and view Matplotlib charts inline immediately.",
      definition = "Jupyter Notebook / JupyterLab is an interactive browser-based computational environment organizing live Python code cells, rich Markdown documentation, equations, and inline visualizations inside `.ipynb` JSON documents.",
      detailedExplanation = "Because training and cleaning data are iterative experiments, re-running a 10GB CSV load from scratch after every small plot tweak wastes minutes. Jupyter keeps live variables (`df`, `model`) warm in kernel memory across cells—while letting you interleave charts and explanations. Watch out: out-of-order cell execution creates hidden state bugs, so always 'Restart & Run All' before sharing!",
      completeConceptInfo = "Essential Notebook Hygiene: Before committing or deploying, click 'Restart Kernel and Run All Cells' and move reusable logic into clean `.py` modules.",
      importantTerminology = listOf(
        AiTermItem("IPython Kernel", "Background Python execution process retaining live in-memory variables between cell runs."),
        AiTermItem("Out-of-Order Execution Trap", "Hidden bug where deleting/editing earlier cells leaves stale variables lingering in memory.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Code Cells", "Execute Python + shell commands (`!pip list`, `%timeit` magics)."),
        AiClassificationItem("Markdown Cells", "Document experiments, equations, and hypotheses cleanly.")
      ),
      workingPrinciples = "Browser UI sends cell code -> Jupyter Server -> IPython Kernel -> Returns stdout, rich tables, and PNG plots inline.",
      architectureComponents = "`.ipynb` JSON File <-> JupyterLab Server <-> Stateful Python Kernel.",
      syntax = """# Useful Jupyter magic commands (inside notebooks)
# %timeit sum(range(1000))
# !pip install scikit-learn""",
      exampleSummary = "Simulate lightweight cell benchmarking and deterministic notebook state verification in Python.",
      workingProgram = """# Simulating Jupyter %timeit Benchmarking & Clean Linear Cell Execution
import time

def benchmark_cell(label, fn):
    t0 = time.perf_counter()
    result = fn()
    dt_ms = (time.perf_counter() - t0) * 1000
    print(f"[{label}] result={result} in {dt_ms:.3f} ms")

benchmark_cell("Cell 1: List Comp Sum", lambda: sum(i * i for i in range(5000)))
benchmark_cell("Cell 2: Analytic Check", lambda: "READY FOR RUN-ALL")""",
      requiredLibraries = listOf("jupyterlab (`pip install jupyterlab`) or Python stdlib benchmark"),
      executionInstructions = "Launch locally via `jupyter lab`; or run `python notebook_check.py` to test cell timing.",
      sampleInput = "2 simulated experiment cells",
      sampleStdin = "",
      expectedOutput = """[Cell 1: List Comp Sum] result=41654167500 in 0.250 ms
[Cell 2: Analytic Check] result=READY FOR RUN-ALL in 0.002 ms""",
      lineByLineExplanation = listOf(
        AiLineExplanation("time.perf_counter()", "Measures high-resolution cell execution time analogous to Jupyter `%%time`."),
        AiLineExplanation("benchmark_cell(...)", "Demonstrates clean linear top-to-bottom step validation.")
      ),
      realWorldApplications = listOf("Exploratory Data Analysis & visualization reports", "Interactive Hugging Face & Kaggle tutorials"),
      advantages = listOf("Instant visual feedback, keeps large loaded data in memory while iterating plots"),
      disadvantages = listOf("Poor Git diffing on raw `.ipynb` JSON and hidden-state bugs from out-of-order cell runs"),
      practicalUseCases = listOf("Prototyping EDA before refactoring production code into `.py` packages"),
      importantNotes = listOf("NEVER deploy raw notebooks as production microservices—refactor tested functions into `.py` modules!", "Always run 'Restart & Run All' to verify top-to-bottom reproducibility."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What is the most common bug caused by Jupyter Notebooks and how do you prevent it?", "Out-of-order cell execution leaving stale ghost variables in kernel RAM; always verify via 'Restart Kernel & Run All'."),
        AiLessonInterviewQa("Why refactor notebook code into `.py` modules before production deployment?", "`.py` scripts support clean Git diffs, automated pytest unit tests, linting, and CI/CD packaging.")
      ),
      practiceQuestions = listOf("Try `%matplotlib inline` and `%%time` inside JupyterLab locally.", "Measure speed difference between Python loop vs list comprehension."),
      mcqs = listOf(
        AiLessonMcq("How do you catch hidden out-of-order cell state bugs inside a Jupyter Notebook?", listOf("Save as PDF", "Restart Kernel and Run All Cells top-to-bottom", "Rename variables to x1", "Disable Markdown"), 1, "Restarting clears ghost variables and tests clean sequential execution."),
        AiLessonMcq("Which IPython magic measures single-line execution speed inside a notebook?", listOf("%timeit", "%html", "%sql_drop", "%css"), 0, "`%timeit` runs micro-benchmarks and reports mean/std runtime.")
      )
    ),
    AiLesson(
      id = "ai_t_076", number = 76, module = AiModule.MODULE_5, level = AiLevel.INTERMEDIATE,
      topicName = "Google Colab",
      introduction = "Not every student owns a $2,000 NVIDIA GPU—Google Colab opens zero-setup cloud GPUs and TPUs straight inside any browser.",
      definition = "Google Colab (Colaboratory) is a managed cloud-hosted Jupyter Notebook service providing pre-installed AI libraries (PyTorch, TensorFlow, Scikit-learn, Hugging Face), Google Drive persistence, and free/pro GPU & TPU acceleration.",
      detailedExplanation = "Training CNNs or fine-tuning LoRA adapters takes hours on a laptop CPU versus seconds on a Colab T4 GPU. Key Colab habits: enable GPU via `Runtime -> Change runtime type`, mount Google Drive (`/content/drive`) because Colab VMs wipe ephemeral local disks upon idle timeout, and save checkpoints periodically!",
      completeConceptInfo = "Essential Colab guardrails: Save weights/datasets to mounted Google Drive or Hugging Face Hub—never store permanent work solely inside ephemeral `/content`!",
      importantTerminology = listOf(
        AiTermItem("Hardware Accelerator (T4/L4/TPU)", "Cloud GPU/TPU attached via Runtime settings for tensor acceleration."),
        AiTermItem("Ephemeral VM Storage", "Temporary disk cleared automatically whenever a Colab session disconnects or idles.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("CPU Runtime", "Ideal for Pandas, Scikit-learn, and coding practice."),
        AiClassificationItem("GPU / TPU Runtime", "Required for CNNs, Transformers, PyTorch/TensorFlow training.")
      ),
      workingPrinciples = "Connect Browser -> Attach Cloud GPU VM -> Mount Drive -> Run Training -> Persist Checkpoints Externally.",
      architectureComponents = "Colab Browser Frontend <-> Cloud Container (CUDA + Python) <-> Google Drive Mount.",
      syntax = """# Inside Google Colab notebook:
# from google.colab import drive
# drive.mount('/content/drive')
# !nvidia-smi""",
      exampleSummary = "Write a cross-platform Python hardware detector cleanly checking CPU count and optional PyTorch CUDA GPU availability.",
      workingProgram = """# Hardware Device Check (Runs cleanly in Colab, Local PC, or Judge0)
import os
import platform

cpu_cores = os.cpu_count() or 1
try:
    import torch
    gpu_ready = torch.cuda.is_available()
    device = torch.cuda.get_device_name(0) if gpu_ready else "CPU (PyTorch)"
except ImportError:
    gpu_ready = False
    device = f"CPU ({platform.system()} Standard)"

print(f"Detected Cores: {cpu_cores}, GPU Ready: {gpu_ready}, Active Target: {device}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (optional `torch` in Colab)"),
      executionInstructions = "Run `python device_check.py` anywhere—Colab with GPU prints your attached NVIDIA device automatically.",
      sampleInput = "Runtime hardware environment inspection",
      sampleStdin = "",
      expectedOutput = "Detected Cores: 4, GPU Ready: False, Active Target: CPU (Linux Standard)",
      lineByLineExplanation = listOf(
        AiLineExplanation("try: import torch ... except ImportError:", "Inspects GPU safely without crashing in lightweight standard environments."),
        AiLineExplanation("torch.cuda.is_available()", "Checks CUDA driver + NVIDIA GPU availability before `.to('cuda')`.")
      ),
      realWorldApplications = listOf("Zero-setup college AI assignments", "Fine-tuning small vision/LLM models on cloud T4 GPUs"),
      advantages = listOf("Zero local driver/CUDA pain, instant sharing links, free cloud GPU tier"),
      disadvantages = listOf("Idle disconnects and strict session duration limits on free tiers"),
      practicalUseCases = listOf("Writing device-agnostic `device = 'cuda' if available else 'cpu'` code"),
      importantNotes = listOf("Remember: idle Colab VMs recycle and erase `/content` files—always checkpoint weights to Drive or cloud storage!", "Verify CUDA is active using `!nvidia-smi` before starting heavy epochs."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What critical mistake causes students to lose trained model files in Google Colab?", "Saving outputs inside temporary `/content/` without mounting Google Drive or uploading checkpoints before session timeout."),
        AiLessonInterviewQa("How do you write device-agnostic PyTorch code running cleanly on both Colab GPU and laptop CPU?", "Define `device = torch.device('cuda' if torch.cuda.is_available() else 'cpu')` and move both model and input batches via `.to(device)`.")
      ),
      practiceQuestions = listOf("Also check `torch.backends.mps.is_available()` for Apple Silicon GPUs.", "Format output as JSON config."),
      mcqs = listOf(
        AiLessonMcq("What happens to files saved only in `/content/model.pt` after a Colab VM disconnects?", listOf("Backed up forever automatically", "Deleted when the ephemeral VM recycles", "Emailed to you", "Converted to C++"), 1, "Ephemeral Colab local disks reset after session termination; mount Drive to persist."),
        AiLessonMcq("Which shell command inside a Colab cell displays active NVIDIA GPU memory and temperature?", listOf("!nvidia-smi", "!ls -a", "!cat cpu", "!ping gpu"), 0, "`!nvidia-smi` reports GPU model, VRAM usage, and CUDA status.")
      )
    ),
    AiLesson(
      id = "ai_t_077", number = 77, module = AiModule.MODULE_5, level = AiLevel.INTERMEDIATE,
      topicName = "AI Development Tools",
      introduction = "Modern AI engineering extends well beyond single Python scripts—experiment tracking, dataset versioning, containerization, and FastAPI serving tie workflows together.",
      definition = "AI Development Tools encompass experiment trackers (MLflow, Weights & Biases), model registries, serving frameworks (FastAPI, vLLM, ONNX Runtime), data versioning (DVC), and reproducible containers (Docker).",
      detailedExplanation = "When running 40 hyperparameter experiments across 2 weeks, remembering which run achieved 94.2% F1 with which seed fails without experiment tracking (MLflow/W&B). FastAPI wraps trained models in typed async REST endpoints with auto-Swagger docs. Docker + ONNX Runtime ensure the inference server runs identically in cloud Kubernetes as on your dev laptop.",
      completeConceptInfo = "Tool stack by stage: Dev/Track (Git + MLflow/W&B) -> Package (Docker + ONNX) -> Serve (FastAPI / vLLM) -> Monitor (Drift & Latency alerts).",
      importantTerminology = listOf(
        AiTermItem("Experiment Tracking", "Logging hyperparameters, code Git SHA, metrics, and model artifacts per run (MLflow/W&B)."),
        AiTermItem("ONNX Runtime", "Cross-framework open graph runtime executing PyTorch/Scikit-learn models swiftly across CPU/Edge/Cloud.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Tracking & Versioning", "Git, DVC (Data Version Control), MLflow, Weights & Biases."),
        AiClassificationItem("Serving & Packaging", "FastAPI, Docker, ONNX Runtime, TensorBoard.")
      ),
      workingPrinciples = "Track every run `(params, git_commit, metrics)` -> Register winning artifact -> Serve behind validated typed API.",
      architectureComponents = "Experiment Logger -> Model Registry -> FastAPI Container -> Live Telemetry Dashboard.",
      syntax = """# Lightweight MLflow-style run logger pattern
log_run(run_name="rf_v2", params={"depth": 8}, metrics={"f1": 0.91})""",
      exampleSummary = "Build a JSON experiment tracker logging hyperparams, metrics, and selecting the best winning run automatically.",
      workingProgram = """# Mini Experiment Tracker (MLflow / W&B Pattern in Pure Python)
runs = []

def log_experiment(run_id, params, f1_score, latency_ms):
    runs.append({"id": run_id, "params": params, "f1": f1_score, "latency_ms": latency_ms})

log_experiment("exp_01_logreg", {"C": 1.0}, f1_score=0.84, latency_ms=2.1)
log_experiment("exp_02_rf", {"trees": 100}, f1_score=0.91, latency_ms=8.4)
log_experiment("exp_03_xgb", {"depth": 6}, f1_score=0.93, latency_ms=6.0)

best = max(runs, key=lambda r: r["f1"])
print(f"Logged {len(runs)} runs. Best Run -> {best['id']} (F1={best['f1']}, {best['latency_ms']}ms)")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python ai_dev_tools.py` to log experiments and promote the highest-scoring run.",
      sampleInput = "3 tracked ML experiments",
      sampleStdin = "",
      expectedOutput = "Logged 3 runs. Best Run -> exp_03_xgb (F1=0.93, 6.0ms)",
      lineByLineExplanation = listOf(
        AiLineExplanation("log_experiment(...)", "Records parameters paired deterministically with accuracy and latency metrics."),
        AiLineExplanation("max(runs, key=lambda r: r[\"f1\"])", "Selects best model candidate cleanly for registry promotion.")
      ),
      realWorldApplications = listOf("Team-wide MLflow registries at tech companies", "FastAPI model microservices"),
      advantages = listOf("Full auditability—can reproduce any historical production model months later"),
      disadvantages = listOf("Over-tooling a tiny class project slows down initial prototyping unnecessarily"),
      practicalUseCases = listOf("Comparing model latency vs accuracy before promotion"),
      importantNotes = listOf("Log latency and model size alongside accuracy—a 0.2% F1 gain at 50x higher latency is often a bad production trade!", "Keep Git clean of giant multi-GB `.pt`/`.csv` blobs—use DVC or Hub storage instead."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why shouldn't you commit giant `.csv` datasets or `.pt` weights directly into Git?", "Git tracks line diffs poorly on binary blobs, bloating repo clone history permanently; use DVC, S3, or Hugging Face Hub."),
        AiLessonInterviewQa("Why is FastAPI preferred over Flask for modern AI microservices?", "FastAPI offers native async streaming (ideal for LLM token SSE streams), Pydantic schema validation, and auto-generated OpenAPI docs.")
      ),
      practiceQuestions = listOf("Filter out any run exceeding `latency_ms > 7.0` before picking `best`.", "Export `runs` as formatted JSON."),
      mcqs = listOf(
        AiLessonMcq("Which open format exports trained PyTorch or Scikit-learn models for fast cross-platform inference?", listOf("ONNX", "CSS3", "CSV", "PNG"), 0, "ONNX (Open Neural Network Exchange) standardizes inference graphs across runtimes."),
        AiLessonMcq("Which tool tracks hyperparameters, loss curves, and model artifacts systematically across experiments?", listOf("MLflow / Weights & Biases", "Notepad", "HTML anchor tag", "ifconfig"), 0, "MLflow and W&B log parameters, metrics, and versioned artifacts.")
      )
    )
  )
}
