package com.example.data

import com.example.model.DsInterviewCategory
import com.example.model.DsInterviewQuestion
import com.example.model.DsLevel

object DataScienceInterviewData {

  val questions: List<DsInterviewQuestion> = listOf(
    DsInterviewQuestion(
      id = "ds_iq_01",
      number = 1,
      category = DsInterviewCategory.STATISTICS,
      level = DsLevel.BEGINNER,
      question = "When should you report Median instead of Mean?",
      answer = "Use Median whenever a numeric distribution is heavily skewed or contains extreme outliers (such as household salaries, house prices, or server p99 latencies), because a single extreme value dramatically pulls the Mean upward while leaving the Median stable."
    ),
    DsInterviewQuestion(
      id = "ds_iq_02",
      number = 2,
      category = DsInterviewCategory.STATISTICS,
      level = DsLevel.BEGINNER,
      question = "Explain the difference between Variance and Standard Deviation.",
      answer = "Variance measures average squared deviation from the mean (`sigma^2`), expressed in squared units (e.g., dollars^2). Standard Deviation is its square root (`sigma`), restoring original interpretable units (dollars or cm)."
    ),
    DsInterviewQuestion(
      id = "ds_iq_03",
      number = 3,
      category = DsInterviewCategory.STATISTICS,
      level = DsLevel.INTERMEDIATE,
      question = "What does the Central Limit Theorem (CLT) state and why does it matter for A/B tests?",
      answer = "CLT guarantees that as sample size grows (typically N >= 30), the distribution of sample MEANS approaches a Normal distribution regardless of the underlying population shape. This justifies t-tests, z-tests, and confidence intervals in product A/B experiments."
    ),
    DsInterviewQuestion(
      id = "ds_iq_04",
      number = 4,
      category = DsInterviewCategory.STATISTICS,
      level = DsLevel.INTERMEDIATE,
      question = "What is the difference between Correlation and Causation?",
      answer = "Correlation (`r`) only measures linear co-movement between two variables. Ice cream sales correlate strongly with drowning incidents, yet neither causes the other—both are driven by a third confounding variable: hot summer weather. Establishing causation requires randomized controlled experiments (A/B tests) or careful causal inference."
    ),
    DsInterviewQuestion(
      id = "ds_iq_05",
      number = 5,
      category = DsInterviewCategory.STATISTICS,
      level = DsLevel.ADVANCED,
      question = "Explain Bayes' Theorem with a practical spam/medical testing example.",
      answer = "Bayes' Theorem updates prior belief into posterior probability after observing evidence: P(A|B) = P(B|A)*P(A) / P(B). Even if a disease test is 99% accurate, when the true disease prevalence P(A) is very rare (0.1%), false positives outnumber true positives unless prior base rate is accounted for."
    ),
    DsInterviewQuestion(
      id = "ds_iq_06",
      number = 6,
      category = DsInterviewCategory.PYTHON_PANDAS,
      level = DsLevel.BEGINNER,
      question = "Why is NumPy dramatically faster than standard Python lists for numeric analytics?",
      answer = "Python lists store pointers to boxed PyObject structs scattered across heap memory and execute type checks every loop step. NumPy `ndarray` stores homogeneous C-type values contiguously in RAM and delegates vectorized loops to compiled C/SIMD routines.",
      codeSnippet = """import numpy as np
a = np.array([10, 20, 30])
print(a * 2)  # Vectorized: [20 40 60]"""
    ),
    DsInterviewQuestion(
      id = "ds_iq_07",
      number = 7,
      category = DsInterviewCategory.PYTHON_PANDAS,
      level = DsLevel.INTERMEDIATE,
      question = "In Pandas, what is the difference between `.loc[]` and `.iloc[]`?",
      answer = "`.loc[]` selects rows and columns by explicit LABELS (and its slice end is INCLUSIVE), whereas `.iloc[]` selects strictly by zero-based INTEGER positions (slice end is EXCLUSIVE).",
      codeSnippet = """df.loc[0:2, "city"]   # includes row label 2
df.iloc[0:2, 0]     # excludes row index 2"""
    ),
    DsInterviewQuestion(
      id = "ds_iq_08",
      number = 8,
      category = DsInterviewCategory.PYTHON_PANDAS,
      level = DsLevel.INTERMEDIATE,
      question = "Compare `pd.merge()` vs `pd.concat()` in Pandas.",
      answer = "`pd.concat()` stacks multiple DataFrames vertically (adding rows) or side-by-side along axes. `pd.merge()` performs relational SQL-style joins (inner, left, outer) matching rows across shared key columns."
    ),
    DsInterviewQuestion(
      id = "ds_iq_09",
      number = 9,
      category = DsInterviewCategory.PYTHON_PANDAS,
      level = DsLevel.INTERMEDIATE,
      question = "How does One-Hot Encoding compare to Ordinal/Label Encoding, and when does each apply?",
      answer = "Ordinal Encoding assigns integers (`Low=0, Med=1, High=2`), which is valid ONLY for naturally ordered categories. For nominal labels like `City = [Delhi, Pune, Goa]`, integer IDs falsely imply `Goa > Delhi`; use One-Hot Encoding binary columns instead."
    ),
    DsInterviewQuestion(
      id = "ds_iq_10",
      number = 10,
      category = DsInterviewCategory.PYTHON_PANDAS,
      level = DsLevel.BEGINNER,
      question = "Why is vectorized NumPy/Pandas execution orders of magnitude faster than a Python `for` loop?",
      answer = "Standard Python loops dispatch dynamic bytecode type checks on every scalar item. Vectorized NumPy/Pandas operations run precompiled contiguous C loops with SIMD CPU instructions across fixed-type memory buffers.",
      codeSnippet = """# Vectorized scaling in Python vs scalar loop
vals = [10, 20, 30, 40]
scaled = [v * 1.1 for v in vals]"""
    ),
    DsInterviewQuestion(
      id = "ds_iq_11",
      number = 11,
      category = DsInterviewCategory.PYTHON_PANDAS,
      level = DsLevel.INTERMEDIATE,
      question = "How do `inner`, `left`, and `outer` merges differ when combining two Pandas DataFrames?",
      answer = "`inner` keeps only keys present in both tables; `left` keeps all rows from the left DataFrame and fills `NaN` for unmatched right rows (ideal for funnel drop-off checks); `outer` retains keys from both sides."
    ),
    DsInterviewQuestion(
      id = "ds_iq_12",
      number = 12,
      category = DsInterviewCategory.PYTHON_PANDAS,
      level = DsLevel.INTERMEDIATE,
      question = "How do you diagnose and prevent unexpected row multiplication after merging DataFrames?",
      answer = "Many-to-many duplicate keys silently inflate row counts (`N * M`). Always assert `df.duplicated('key').sum() == 0` beforehand or pass `validate='many_to_one'` in `pd.merge(...)`."
    ),
    DsInterviewQuestion(
      id = "ds_iq_13",
      number = 13,
      category = DsInterviewCategory.CASE_STUDY,
      level = DsLevel.ADVANCED,
      question = "How does Structured Data differ from Semi-Structured and Unstructured Data in cloud storage?",
      answer = "Structured data obeys strict schemas in CSV/Parquet tables. Semi-structured JSON/XML carries flexible nested keys. Unstructured images, audio, and PDFs reside in Object Storage (S3/GCS) indexed via metadata or vector embeddings."
    ),
    DsInterviewQuestion(
      id = "ds_iq_14",
      number = 14,
      category = DsInterviewCategory.MACHINE_LEARNING,
      level = DsLevel.BEGINNER,
      question = "What is the Bias-Variance Tradeoff?",
      answer = "High Bias (Underfitting) happens when a model is too simple to learn real signal—failing on both train and test data. High Variance (Overfitting) happens when an overly complex model memorizes training noise—scoring high on training yet poorly on unseen test data. Cross-validation and regularization balance both."
    ),
    DsInterviewQuestion(
      id = "ds_iq_15",
      number = 15,
      category = DsInterviewCategory.MACHINE_LEARNING,
      level = DsLevel.INTERMEDIATE,
      question = "Why does raw Accuracy fail on imbalanced datasets like Fraud or Cancer Detection?",
      answer = "If 99% of transactions are legitimate, a trivial model returning `'Legit'` every single time gets 99% accuracy while missing 100% of fraud! Use Confusion Matrix metrics—Precision, Recall, F1, PR-AUC, or ROC-AUC—aligned with false-negative vs false-positive costs."
    ),
    DsInterviewQuestion(
      id = "ds_iq_16",
      number = 16,
      category = DsInterviewCategory.MACHINE_LEARNING,
      level = DsLevel.INTERMEDIATE,
      question = "Explain L1 (Lasso) vs L2 (Ridge) Regularization.",
      answer = "Ridge adds `alpha * sum(w^2)`, shrinking all correlated feature weights smoothly near zero without eliminating them. Lasso adds `alpha * sum(|w|)`, forcing weak/redundant coefficients strictly to `0.0` for automatic feature selection."
    ),
    DsInterviewQuestion(
      id = "ds_iq_17",
      number = 17,
      category = DsInterviewCategory.MACHINE_LEARNING,
      level = DsLevel.INTERMEDIATE,
      question = "What is Data Leakage and how do you prevent it?",
      answer = "Data Leakage happens when information unavailable at prediction time sneaks into training—such as fitting `StandardScaler` on the full dataset before splitting, using a `'refund_date'` column when predicting churn at checkout, or random-shuffling time-series data. Prevent it using chronological/isolated splits and wrapping scalers/encoders inside strict training pipelines."
    ),
    DsInterviewQuestion(
      id = "ds_iq_18",
      number = 18,
      category = DsInterviewCategory.MACHINE_LEARNING,
      level = DsLevel.ADVANCED,
      question = "Compare Bagging (Random Forest) vs Boosting (XGBoost / LightGBM).",
      answer = "Bagging trains many deep trees in parallel on bootstrapped random subsets and averages votes to cut Variance. Boosting builds shallow trees sequentially where every new tree fits the remaining residual errors of prior trees, reducing both Bias and Variance cleanly."
    ),
    DsInterviewQuestion(
      id = "ds_iq_19",
      number = 19,
      category = DsInterviewCategory.DEEP_LEARNING_AI,
      level = DsLevel.ADVANCED,
      question = "Why do Deep Neural Networks require non-linear activations like ReLU?",
      answer = "Without non-linear activation functions between layers, multiplying linear weight matrices repeatedly simplifies algebraically into a single linear hyperplane incapable of solving curved XOR-like boundaries."
    ),
    DsInterviewQuestion(
      id = "ds_iq_20",
      number = 20,
      category = DsInterviewCategory.DEEP_LEARNING_AI,
      level = DsLevel.ADVANCED,
      question = "What is TF-IDF and when do Transformer embeddings beat it?",
      answer = "TF-IDF scores words by document frequency vs rarity (`TF * log(N/df)`). It is super fast for keyword matching & baseline classification, whereas Transformer dense embeddings capture context, negation, and synonyms ('affordable' ~= 'low-cost')."
    ),
    DsInterviewQuestion(
      id = "ds_iq_21",
      number = 21,
      category = DsInterviewCategory.DEEP_LEARNING_AI,
      level = DsLevel.ADVANCED,
      question = "Why is Apache Spark preferred over Hadoop MapReduce and CSVs over Parquet replaced?",
      answer = "Spark executes DAG stages inside distributed cluster memory instead of writing intermediate stages to disk after every step, delivering 10–100x faster analytics. Columnar Parquet compresses cleanly and reads only requested columns rather than scanning entire CSV rows."
    ),
    DsInterviewQuestion(
      id = "ds_iq_22",
      number = 22,
      category = DsInterviewCategory.CASE_STUDY,
      level = DsLevel.INTERMEDIATE,
      question = "Product Case: Daily signups jumped 25% today, yet revenue stayed flat. How do you diagnose why?",
      answer = "Segment signups across dimensions: Acquisition Channel (bot/promo spike vs organic), Geography/Device, Onboarding Funnel completion step-by-step, and Free-to-Paid Conversion lag. Usually a viral campaign or coupon drives low-intent free users without increasing paid activation."
    ),
    DsInterviewQuestion(
      id = "ds_iq_23",
      number = 23,
      category = DsInterviewCategory.CASE_STUDY,
      level = DsLevel.INTERMEDIATE,
      question = "R vs Python: When would a Data Science team pick R over Python or vice versa?",
      answer = "Choose R when deep statistical inference, experimental clinical trials, econometrics, and publication-grade `ggplot2` visualizations dominate. Choose Python when the solution integrates into production microservices, Spark/TensorFlow/PyTorch ML pipelines, and automated web APIs."
    ),
    DsInterviewQuestion(
      id = "ds_iq_24",
      number = 24,
      category = DsInterviewCategory.CASE_STUDY,
      level = DsLevel.ADVANCED,
      question = "Your deployed Churn model dropped from 0.88 F1 in staging to 0.69 F1 four months later. What happened and how do you fix it?",
      answer = "Investigate Data Drift (input distributions shifted due to new pricing plans or demographics) and Concept Drift (relationship between features and churn changed). Audit upstream schema changes, slice recent errors, retrain on recent rolling windows with fresh labels, and set automated distribution alerts."
    )
  )
}
