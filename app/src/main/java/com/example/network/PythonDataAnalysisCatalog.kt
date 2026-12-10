package com.example.network

import com.example.model.LanguageQuickSample

internal object PythonDataAnalysisCatalog {

  val supportedLibraries: List<MlPythonLibraryInfo> = listOf(
    MlPythonLibraryInfo(
      displayName = "NumPy",
      rootModule = "numpy",
      verifiedVersion = "2.0.2",
      availability = MlLibraryAvailability.VERIFIED_CLOUD,
      pipCommand = "pip install numpy",
      environmentNote = "Fast N-D arrays, broadcasting, linear algebra & numerical computing (Python for ML 3.12.5)."
    ),
    MlPythonLibraryInfo(
      displayName = "Pandas",
      rootModule = "pandas",
      verifiedVersion = "2.2.3",
      availability = MlLibraryAvailability.VERIFIED_CLOUD,
      pipCommand = "pip install pandas",
      environmentNote = "DataFrames, cleaning, groupby aggregations, CSV/JSON/Excel parsing & neat Pbrain table preview."
    ),
    MlPythonLibraryInfo(
      displayName = "SciPy",
      rootModule = "scipy",
      verifiedVersion = "1.15.2",
      availability = MlLibraryAvailability.VERIFIED_CLOUD,
      pipCommand = "pip install scipy",
      environmentNote = "Statistical tests (ttest, pearsonr, chi2), distributions, regression & optimization."
    ),
    MlPythonLibraryInfo(
      displayName = "Statsmodels",
      rootModule = "statsmodels",
      verifiedVersion = "Custom Env",
      availability = MlLibraryAvailability.LOCAL_OR_CUSTOM_ENV,
      pipCommand = "pip install statsmodels",
      environmentNote = "OLS, ANOVA & ARIMA formulas. Not pre-installed on public extra-ce.judge0.com; use a custom Judge0 backend, local Python, or scipy.stats / sklearn on cloud."
    ),
    MlPythonLibraryInfo(
      displayName = "Matplotlib",
      rootModule = "matplotlib",
      additionalModules = setOf("pylab"),
      verifiedVersion = "3.10.7",
      availability = MlLibraryAvailability.VERIFIED_CLOUD,
      pipCommand = "pip install matplotlib",
      environmentNote = "Multi-figure charts on headless Agg backend; supports plt.show(), subplots & plt.savefig('/tmp/...')."
    ),
    MlPythonLibraryInfo(
      displayName = "Seaborn",
      rootModule = "seaborn",
      verifiedVersion = "0.13.2",
      availability = MlLibraryAvailability.VERIFIED_CLOUD,
      pipCommand = "pip install seaborn",
      environmentNote = "Statistical heatmaps, boxplots, pairplots & distributions rendered directly inside Pbrain."
    ),
    MlPythonLibraryInfo(
      displayName = "Plotly",
      rootModule = "plotly",
      verifiedVersion = "6.0.0",
      availability = MlLibraryAvailability.VERIFIED_CLOUD,
      pipCommand = "pip install plotly",
      environmentNote = "Interactive charts via plotly.express & graph_objects rendered in Pbrain's interactive Plotly viewer."
    ),
    MlPythonLibraryInfo(
      displayName = "Scikit-learn",
      rootModule = "sklearn",
      additionalModules = setOf("scikit-learn"),
      verifiedVersion = "1.6.1",
      availability = MlLibraryAvailability.VERIFIED_CLOUD,
      pipCommand = "pip install scikit-learn",
      environmentNote = "Built-in datasets, pipelines, train/test split, classification, regression & clustering."
    ),
    MlPythonLibraryInfo(
      displayName = "OpenPyXL",
      rootModule = "openpyxl",
      verifiedVersion = "3.1.5",
      availability = MlLibraryAvailability.VERIFIED_CLOUD,
      pipCommand = "pip install openpyxl",
      environmentNote = "Create, read & manipulate .xlsx Excel workbooks and pd.read_excel(..., engine='openpyxl')."
    ),
    MlPythonLibraryInfo(
      displayName = "CSV (Stdlib)",
      rootModule = "csv",
      verifiedVersion = "1.0",
      availability = MlLibraryAvailability.VERIFIED_CLOUD,
      pipCommand = "# Built-in Python standard library",
      environmentNote = "csv.reader & csv.DictReader for inline StringIO, /tmp/*.csv & stdin CSV datasets.",
      requiresExtraCeRuntime = false
    ),
    MlPythonLibraryInfo(
      displayName = "JSON (Stdlib)",
      rootModule = "json",
      verifiedVersion = "2.0.9",
      availability = MlLibraryAvailability.VERIFIED_CLOUD,
      pipCommand = "# Built-in Python standard library",
      environmentNote = "json.loads / dumps & nested record flattening with pd.json_normalize().",
      requiresExtraCeRuntime = false
    ),
    MlPythonLibraryInfo(
      displayName = "PyTorch",
      rootModule = "torch",
      additionalModules = setOf("torchvision"),
      verifiedVersion = "2.0.0+cpu",
      availability = MlLibraryAvailability.VERIFIED_LIGHTWEIGHT,
      pipCommand = "pip install torch",
      environmentNote = "Auto-routed to Python for ML 3.11.2 CPU runtime; tensors, autograd & compact torch.nn models."
    ),
    MlPythonLibraryInfo(
      displayName = "TensorFlow",
      rootModule = "tensorflow",
      additionalModules = setOf("keras"),
      verifiedVersion = "2.12.0",
      availability = MlLibraryAvailability.VERIFIED_LIGHTWEIGHT,
      pipCommand = "pip install tensorflow",
      environmentNote = "Auto-routed to Python for ML 3.11.2 for compact tf.keras/tensor models (256 MB cloud cap)."
    )
  )

  val datasetLoadingGuides: List<Pair<String, String>> = listOf(
    "DataFrames & Neat Tables (Pandas)" to
      "print(df) or display(df) renders DataFrames both in console stdout and as a scrollable striped Pbrain table card.",
    "CSV Files & Inline Datasets" to
      "Use csv.DictReader or pd.read_csv(io.StringIO(csv_text)), write to /tmp/data.csv, or paste CSV in Custom Input (stdin).",
    "Excel Workbooks (.xlsx via OpenPyXL)" to
      "Save or load .xlsx files in /tmp/ (e.g. df.to_excel('/tmp/report.xlsx', index=False) and pd.read_excel('/tmp/report.xlsx')).",
    "JSON & API Payloads" to
      "Parse records with json.loads(...) or pd.read_json(io.StringIO(...)) without needing external network requests.",
    "Interactive Plotly & Matplotlib/Seaborn" to
      "Call fig.show() with plotly.express / graph_objects for interactive charts, or plt.show() for Matplotlib/Seaborn PNG figures."
  )

  val verifiedMlSamples: List<LanguageQuickSample> = listOf(
    LanguageQuickSample(
      title = "NumPy Stats",
      code = """import numpy as np

scores = np.array([78, 85, 92, 88, 95], dtype=float)
weights = np.array([[2.0, 1.0], [1.0, 3.0]])
print("NumPy:", np.__version__)
print("Mean:", round(float(scores.mean()), 2), "Std:", round(float(scores.std()), 2))
print("Det:", round(float(np.linalg.det(weights)), 2))"""
    ),
    LanguageQuickSample(
      title = "Pandas DataFrame",
      code = """import io
import pandas as pd

csv_data = ""${'"'}student,dept,hours,score
Asha,CS,2,58
Ravi,CS,4,74
Meera,AI,6,88
Kiran,AI,8,96
Divya,DS,5,82""${'"'}
df = pd.read_csv(io.StringIO(csv_data))
df["grade"] = df["score"].apply(lambda s: "A" if s >= 85 else ("B" if s >= 70 else "C"))
print("Cleaned Student Scores:")
print(df)
print("Department Means:")
print(df.groupby("dept")[["hours", "score"]].mean().round(2))
print("Correlation:", round(float(df["hours"].corr(df["score"])), 4))"""
    ),
    LanguageQuickSample(
      title = "Matplotlib Plot",
      code = """import os
import matplotlib.pyplot as plt
import numpy as np

x = np.linspace(0, 10, 50)
y = 2.5 * x + 4.0
plt.figure(figsize=(6, 4))
plt.plot(x, y, color="#2563EB", linewidth=2.5, label="y = 2.5x + 4")
plt.title("Linear Trend")
plt.xlabel("x")
plt.ylabel("y")
plt.grid(alpha=0.3)
plt.legend()
plt.savefig("/tmp/trend.png", dpi=100)
plt.show()
print("Backend:", plt.get_backend(), "| Saved PNG bytes:", os.path.getsize("/tmp/trend.png"))"""
    ),
    LanguageQuickSample(
      title = "Seaborn Multi-Plot",
      code = """import matplotlib.pyplot as plt
import seaborn as sns
import pandas as pd

df = pd.DataFrame({
    "group": ["Model A"] * 5 + ["Model B"] * 5,
    "accuracy": [81, 84, 83, 86, 85, 88, 91, 90, 93, 92],
    "latency_ms": [24, 26, 25, 29, 27, 19, 21, 20, 22, 21]
})
plt.figure(figsize=(5.5, 3.6))
sns.boxplot(data=df, x="group", y="accuracy", hue="group", legend=False)
plt.title("Seaborn Model Accuracy")
plt.show()

plt.figure(figsize=(5.5, 3.6))
sns.scatterplot(data=df, x="latency_ms", y="accuracy", hue="group", s=90)
plt.title("Latency vs Accuracy")
plt.show()
print("Seaborn:", sns.__version__, "| Rendered 2 figures")"""
    ),
    LanguageQuickSample(
      title = "Plotly Interactive",
      code = """import pandas as pd
import plotly.express as px

df = pd.DataFrame({
    "Quarter": ["Q1", "Q2", "Q3", "Q4"],
    "Users_K": [18, 29, 44, 63],
    "Revenue_K": [42, 68, 95, 138]
})
fig = px.bar(
    df,
    x="Quarter",
    y="Revenue_K",
    color="Users_K",
    title="Interactive Quarterly Growth (Plotly)",
    text="Revenue_K"
)
fig.show()
print("Plotly:", px.__package__, "| Interactive figure ready")"""
    ),
    LanguageQuickSample(
      title = "SciPy Stats",
      code = """import numpy as np
from scipy import stats

control = np.array([71, 74, 69, 73, 72, 75])
variant = np.array([82, 85, 80, 86, 84, 88])
t_stat, p_val = stats.ttest_ind(variant, control)
slope, intercept, r_val, _, _ = stats.linregress([1, 2, 3, 4, 5], [2.1, 4.0, 6.2, 7.9, 10.1])
print(f"Welch/Ind t={t_stat:.4f}, p={p_val:.6f}")
print(f"Linear Fit: y = {slope:.3f}x + {intercept:.3f} (R^2={r_val**2:.4f})")"""
    ),
    LanguageQuickSample(
      title = "Excel (OpenPyXL)",
      code = """import openpyxl
import pandas as pd

wb = openpyxl.Workbook()
ws = wb.active
ws.title = "Sales"
ws.append(["Region", "Units", "Revenue"])
ws.append(["North", 120, 4800])
ws.append(["South", 155, 6200])
ws.append(["West", 140, 5600])
wb.save("/tmp/sales_report.xlsx")

df = pd.read_excel("/tmp/sales_report.xlsx", engine="openpyxl")
df["AvgPrice"] = (df["Revenue"] / df["Units"]).round(2)
print("OpenPyXL:", openpyxl.__version__)
print(df)"""
    ),
    LanguageQuickSample(
      title = "CSV & JSON",
      code = """import csv
import io
import json
import pandas as pd

raw_json = '[{"city":"Bengaluru","temp":27,"aqi":54},{"city":"Mysuru","temp":25,"aqi":38}]'
records = json.loads(raw_json)
buf = io.StringIO()
writer = csv.DictWriter(buf, fieldnames=["city", "temp", "aqi"])
writer.writeheader()
writer.writerows(records)

buf.seek(0)
df = pd.read_csv(buf)
print("JSON records:", len(records))
print(df)"""
    ),
    LanguageQuickSample(
      title = "Scikit-learn Iris",
      code = """from sklearn.datasets import load_iris
from sklearn.model_selection import train_test_split
from sklearn.linear_model import LogisticRegression
from sklearn.metrics import accuracy_score

iris = load_iris()
X_train, X_test, y_train, y_test = train_test_split(
    iris.data, iris.target, test_size=0.25, random_state=42
)
model = LogisticRegression(max_iter=300).fit(X_train, y_train)
preds = model.predict(X_test)
print("Dataset shape:", iris.data.shape)
print("Test Accuracy:", round(float(accuracy_score(y_test, preds)), 4))"""
    ),
    LanguageQuickSample(
      title = "PyTorch NN",
      code = """import torch
import torch.nn as nn

torch.manual_seed(0)
x = torch.tensor([[1.0], [2.0], [3.0], [4.0]])
y = torch.tensor([[3.0], [5.0], [7.0], [9.0]])
model = nn.Linear(1, 1)
loss_fn = nn.MSELoss()
opt = torch.optim.SGD(model.parameters(), lr=0.05)

for _ in range(150):
    opt.zero_grad()
    loss = loss_fn(model(x), y)
    loss.backward()
    opt.step()

pred = model(torch.tensor([[5.0]])).item()
print("PyTorch:", torch.__version__, "| Final Loss:", round(loss.item(), 4))
print("Pred for x=5:", round(pred, 2))"""
    ),
    LanguageQuickSample(
      title = "TensorFlow Linear",
      code = """import os
os.environ["TF_CPP_MIN_LOG_LEVEL"] = "3"
import tensorflow as tf

w = tf.Variable(0.5)
b = tf.Variable(0.0)
x = tf.constant([1.0, 2.0, 3.0, 4.0])
y = tf.constant([2.0, 4.0, 6.0, 8.0])
for _ in range(30):
    with tf.GradientTape() as tape:
        loss = tf.reduce_mean(tf.square(w * x + b - y))
    dw, db = tape.gradient(loss, [w, b])
    w.assign_sub(0.1 * dw)
    b.assign_sub(0.1 * db)
print("TensorFlow:", tf.__version__, "| Pred for x=5:", round(float(w * 5.0 + b), 2))"""
    ),
    LanguageQuickSample(
      title = "Dataset (stdin CSV)",
      code = """import io
import sys
import pandas as pd
from sklearn.linear_model import LinearRegression

raw = sys.stdin.read().strip()
df = pd.read_csv(io.StringIO(raw))
model = LinearRegression().fit(df[["area"]], df["price"])
print("Rows loaded:", len(df))
print(df)
print("Pred for 1500 sq.ft:", round(float(model.predict(pd.DataFrame({"area": [1500]}))[0]), 2))""",
      stdin = "area,price\n800,45\n1000,55\n1200,65\n1800,95\n"
    )
  )
}
