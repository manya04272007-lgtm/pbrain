package com.example.data

import com.example.model.DsClassificationItem
import com.example.model.DsCodeLanguage
import com.example.model.DsLesson
import com.example.model.DsLessonMcq
import com.example.model.DsLevel
import com.example.model.DsLineExplanation
import com.example.model.DsModule

object DataScienceLessonsPart5Data {

  val lessons: List<DsLesson> = listOf(
    // Topic 42
    DsLesson(
      id = "ds_t_42",
      number = 42,
      module = DsModule.ML_AI_PROJECTS,
      level = DsLevel.INTERMEDIATE,
      topicName = "Feature Engineering",
      introduction = "Often better features beat fancier algorithms—Feature Engineering turns raw domain signals into informative columns that ML models can learn easily.",
      definition = "Feature Engineering is the craft of creating, selecting, combining, and transforming domain variables from raw data to boost model accuracy and generalization.",
      detailedExplanation = "Even top gradient boosting models struggle if dates remain plain strings (`'2025-11-02'`) or ratios stay implicit (`total_spend` and `visits` instead of `spend_per_visit`). Domain feature extraction derives behavioral ratios, rolling 7-day averages, cyclical `sin/cos(hour)` encodings, polynomial interaction terms, and target-leak-free aggregations. Feature Selection then removes redundant noisy predictors using variance thresholds, correlation checks, L1 Lasso sparsity, or Permutation Importance.",
      classifications = listOf(
        DsClassificationItem("Feature Creation", "Ratios, domain differences, time deltas, aggregation counts.", "`spend_per_visit = total_spend / visits`."),
        DsClassificationItem("Feature Extraction", "Extracting structured signals from dates, text, or PCA.", "Day-of-week, TF-IDF keywords, `is_weekend`."),
        DsClassificationItem("Feature Selection", "Dropping redundant/noisy columns via Filter, Wrapper (RFE), or Embedded (Lasso/Tree Importance).", "Removes collinearity and speeds training.")
      ),
      syntax = """# Domain Interaction & Time Feature Creation
spend_per_order = total_spend / max(order_count, 1)
is_weekend = 1 if weekday in (5, 6) else 0""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """users = [
    {"name": "Asha", "orders": 4, "spend": 2400, "days_since_last": 3},
    {"name": "Dev", "orders": 1, "spend": 1200, "days_since_last": 45}
]
engineered = []
for u in users:
    avg_basket = u["spend"] / u["orders"]
    loyalty_score = round(u["orders"] / (u["days_since_last"] + 1), 3)
    engineered.append({
        "name": u["name"],
        "avg_basket": avg_basket,
        "loyalty_score": loyalty_score
    })
for row in engineered:
    print(row)""",
      expectedInput = "Raw customer metrics: orders, total spend, and days_since_last",
      expectedOutput = """{'name': 'Asha', 'avg_basket': 600.0, 'loyalty_score': 1.0}
{'name': 'Dev', 'avg_basket': 1200.0, 'loyalty_score': 0.022}""",
      stepByStepExplanation = listOf(
        DsLineExplanation("avg_basket = u[\"spend\"] / u[\"orders\"]", "Captures average order value separately from order frequency."),
        DsLineExplanation("u[\"orders\"] / (u[\"days_since_last\"] + 1)", "Combines recency and frequency (+1 prevents division by zero) into a clean loyalty signal.")
      ),
      realWorldApplications = listOf(
        "Credit default risk ratios (debt-to-income), churn RFM scores, e-commerce session conversion velocity."
      ),
      advantages = listOf("Frequently produces the largest single jump in real-world tabular model accuracy."),
      disadvantages = listOf("Careless group aggregations computed across Train+Test cause severe Data Leakage."),
      importantPoints = listOf(
        "Any target-based or group aggregation statistic must be fitted strictly on training folds inside your Pipeline."
      ),
      practiceQuestions = listOf(
        "Why is `debt / annual_income` much more informative for loan underwriting than `debt` alone?",
        "Name the 3 families of Feature Selection: Filter, Wrapper, and Embedded."
      ),
      mcq = DsLessonMcq(
        question = "Why is `spend_per_order = total_spend / order_count` considered an engineered domain feature?",
        options = listOf(
          "It deletes training labels permanently",
          "It combines two raw attributes into a clearer behavioral rate signal",
          "It replaces SQL databases",
          "It turns classification into unsupervised clustering"
        ),
        correctIndex = 1,
        explanation = "Ratios expose meaningful intensity/efficiency patterns that linear or shallow tree models might otherwise miss."
      )
    ),

    // Topic 43
    DsLesson(
      id = "ds_t_43",
      number = 43,
      module = DsModule.ML_AI_PROJECTS,
      level = DsLevel.ADVANCED,
      topicName = "Artificial Intelligence",
      introduction = "Artificial Intelligence is the broad science of building computer systems capable of reasoning, perception, planning, and decision-making.",
      definition = "Artificial Intelligence (AI) is the overarching computer science discipline focused on creating intelligent agents that perceive environments, reason over knowledge, learn from data, and take goal-directed actions.",
      detailedExplanation = "Understanding hierarchy prevents confusion: AI is the broadest umbrella (since 1956 Dartmouth Workshop), encompassing rule-based Expert Systems, search algorithms, planning, Machine Learning (statistical learning from data), Deep Learning (multi-layer neural representations), and modern Generative AI / Large Language Models. Data Scientists use narrow AI daily for fraud triage, product recommendations, forecasting, and autonomous decision engines.",
      classifications = listOf(
        DsClassificationItem("ANI (Narrow AI)", "Specialized intelligence excelling at focused tasks.", "Spam detection, chess engines, LLM copilots, face unlock."),
        DsClassificationItem("AGI (General AI)", "Theoretical AI matching human breadth across arbitrary domains.", "Still an active research frontier."),
        DsClassificationItem("Rule-Based vs Learning AI", "Symbolic expert `if-else` rules vs ML/DL learned weights.", "Modern AI fuses both (safety rules + learned weights).")
      ),
      syntax = """# AI Hierarchy: Artificial Intelligence -> Machine Learning -> Deep Learning -> GenAI
action = argmax_{a} ExpectedUtility(state, a)""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """# Utility-based AI Decision Agent scoring candidate actions
candidates = [
    {"action": "Offer_10pct_Discount", "retain_prob": 0.72, "profit_if_stay": 80},
    {"action": "Send_Free_Guide", "retain_prob": 0.45, "profit_if_stay": 100},
    {"action": "Do_Nothing", "retain_prob": 0.20, "profit_if_stay": 100}
]
best = max(candidates, key=lambda c: c["retain_prob"] * c["profit_if_stay"])
for c in candidates:
    eu = c["retain_prob"] * c["profit_if_stay"]
    print(f"{c['action']:<22} Expected Value = ${'$'}{eu:.2f}")
print("Chosen Optimal Action:", best["action"])""",
      expectedInput = "Candidate retention actions with stay probability & net profit",
      expectedOutput = """Offer_10pct_Discount   Expected Value = $57.60
Send_Free_Guide        Expected Value = $45.00
Do_Nothing             Expected Value = $20.00
Chosen Optimal Action: Offer_10pct_Discount""",
      stepByStepExplanation = listOf(
        DsLineExplanation("retain_prob * profit_if_stay", "Computes Expected Utility combining ML probability prediction with business economics."),
        DsLineExplanation("max(candidates, ...)", "Selects the rational optimal decision automatically.")
      ),
      realWorldApplications = listOf(
        "Autonomous route planning, smart voice assistants, automated diagnostic triage, algorithmic trading."
      ),
      advantages = listOf("Automates complex high-frequency perception and decision workflows 24/7."),
      disadvantages = listOf("Requires ethical governance for bias mitigation, hallucinations, privacy, and explainability."),
      importantPoints = listOf(
        "Deep Learning is a subset of Machine Learning, and Machine Learning is a subset of Artificial Intelligence."
      ),
      practiceQuestions = listOf(
        "Draw or describe the nested relationship between AI, Machine Learning, Deep Learning, and Generative AI.",
        "Give two concrete examples of Narrow AI currently deployed in production."
      ),
      mcq = DsLessonMcq(
        question = "Which concentric relationship accurately reflects modern Computer Science terminology?",
        options = listOf(
          "Machine Learning contains AI",
          "AI contains Machine Learning, which contains Deep Learning",
          "Deep Learning contains SQL and Statistics",
          "AI and Machine Learning are completely unrelated"
        ),
        correctIndex = 1,
        explanation = "Deep Learning is a neural subset of Machine Learning, which itself sits inside the broader field of Artificial Intelligence."
      )
    ),

    // Topic 44
    DsLesson(
      id = "ds_t_44",
      number = 44,
      module = DsModule.ML_AI_PROJECTS,
      level = DsLevel.ADVANCED,
      topicName = "Deep Learning",
      introduction = "Deep Learning automates feature discovery on messy images, audio, and language by stacking many non-linear neural layers trained end-to-end.",
      definition = "Deep Learning is a branch of Machine Learning that uses multi-layered artificial neural networks to learn hierarchical data representations directly from raw inputs.",
      detailedExplanation = "Classical ML needs engineers to manually extract edges in images or n-grams in text. Deep Learning learns hierarchy automatically: early CNN layers detect edges/colors, middle layers recognize eyes/wheels, and deeper layers classify faces or cars. Training runs in iterative loops—Forward Pass (predict), Loss Calculation (Cross-Entropy/MSE), Backpropagation (chain-rule gradients), and Optimizer Weight Update (SGD / Adam).",
      classifications = listOf(
        DsClassificationItem("CNNs (Convolutional Neural Nets)", "Spatial filters for images, medical X-rays, and video.", "Tumor segmentation, license-plate OCR."),
        DsClassificationItem("RNNs / LSTMs", "Recurrent sequential memory over ordered timesteps.", "Speech audio and time-series trajectories."),
        DsClassificationItem("Transformers", "Parallel Self-Attention over global context.", "LLMs (BERT, GPT, Gemini), Whisper, Vision Transformers.")
      ),
      syntax = """# Core PyTorch-Style Training Loop Concept
y_hat = model(X_batch)          # 1. Forward Pass
loss = criterion(y_hat, y)      # 2. Loss Calculation
loss.backward()                 # 3. Backprop Gradients
optimizer.step()                # 4. Update Weights""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """# 1-Parameter Gradient Descent Intuition (Learning w to match y = 3*x)
x_data = [1.0, 2.0, 3.0, 4.0]
y_data = [3.0, 6.0, 9.0, 12.0]
w, lr = 0.5, 0.05
for epoch in range(1, 5):
    preds = [w * x for x in x_data]
    loss = sum((p - y) ** 2 for p, y in zip(preds, y_data)) / len(y_data)
    grad = sum(2 * (w * x - y) * x for x, y in zip(x_data, y_data)) / len(y_data)
    w = w - lr * grad
    print(f"Epoch {epoch}: Loss={loss:.4f} -> Updated w={w:.4f}")""",
      expectedInput = "Target pairs y = 3*x with initial weight w=0.5, learning rate=0.05",
      expectedOutput = """Epoch 1: Loss=46.8750 -> Updated w=2.3750
Epoch 2: Loss=2.9297 -> Updated w=2.8438
Epoch 3: Loss=0.1831 -> Updated w=2.9609
Epoch 4: Loss=0.0114 -> Updated w=2.9902""",
      stepByStepExplanation = listOf(
        DsLineExplanation("loss = ...", "Measures Mean Squared Prediction Error at current weight `w`."),
        DsLineExplanation("grad = ...", "Derivative `d(Loss)/dw` tells which direction increases loss."),
        DsLineExplanation("w = w - lr * grad", "Steps opposite the gradient; `w` rapidly converges toward true slope `3.0`.")
      ),
      realWorldApplications = listOf(
        "Radiology scan diagnosis, autonomous lane perception, machine translation, speech-to-text."
      ),
      advantages = listOf("Excels on unstructured images, speech, video, and language without manual feature hand-coding."),
      disadvantages = listOf("Needs large training datasets, GPU/TPU accelerators, and is less transparent on small tabular CSVs than XGBoost."),
      importantPoints = listOf(
        "On medium-sized tabular spreadsheets (<100k rows), Gradient Boosted Trees (XGBoost/LightGBM) usually outperform Deep Learning with far less compute."
      ),
      practiceQuestions = listOf(
        "Explain the 4 steps executed in every Deep Learning training iteration.",
        "Why might XGBoost be chosen over a deep neural network for a 20-column banking CSV?"
      ),
      mcq = DsLessonMcq(
        question = "Which algorithm computes the exact gradient of the loss with respect to every neural network weight via the calculus chain rule?",
        options = listOf("K-Means Clustering", "Backpropagation", "SQL Inner Join", "IQR Clipping"),
        correctIndex = 1,
        explanation = "Backpropagation propagates error gradients backward layer by layer so optimizers like Adam/SGD can update weights."
      )
    ),

    // Topic 45
    DsLesson(
      id = "ds_t_45",
      number = 45,
      module = DsModule.ML_AI_PROJECTS,
      level = DsLevel.ADVANCED,
      topicName = "Neural Networks",
      introduction = "Artificial Neural Networks connect weighted neurons and non-linear activation functions to approximate virtually any complex mathematical mapping.",
      definition = "An Artificial Neural Network (ANN / MLP) is a computational graph of interconnected artificial neurons organized in Input, Hidden, and Output layers where each neuron computes an activated weighted sum.",
      detailedExplanation = "Without non-linear activation functions (`ReLU`, `GELU`, `Sigmoid`, `Softmax`), stacking 100 linear layers collapses mathematically into ONE linear equation! Passing each neuron's pre-activation `z = sum(w_i * x_i) + b` through `ReLU(z) = max(0, z)` unlocks curved, non-linear decision boundaries. Output layers use `Sigmoid` for binary probability, `Softmax` for multiclass distributions summing to 1.0, and `Linear` for unbounded regression.",
      classifications = listOf(
        DsClassificationItem("ReLU: max(0, z)", "Fast default hidden activation; prevents vanishing positive gradients.", "Hidden layers in MLPs and CNNs."),
        DsClassificationItem("Sigmoid: 1 / (1 + e^-z)", "Maps output into (0, 1) probability.", "Binary output node."),
        DsClassificationItem("Softmax: exp(z_i) / sum(exp(z))", "Normalizes K raw logits into probabilities summing to 1.0.", "Multiclass output layer.")
      ),
      syntax = """# Single Artificial Neuron Forward Pass
z = w1*x1 + w2*x2 + bias
a = max(0.0, z)   # ReLU activation""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """import math

def relu(z):
    return max(0.0, z)

def softmax(logits):
    exps = [math.exp(z) for z in logits]
    total = sum(exps)
    return [round(e / total, 3) for e in exps]

x = [0.8, 0.2]
w_hidden = [[1.5, -0.5], [-1.0, 0.4]]
b_hidden = [0.1, -0.2]
h = [relu(w[0]*x[0] + w[1]*x[1] + b) for w, b in zip(w_hidden, b_hidden)]
probs = softmax([2.0 * h[0] - 0.5 * h[1], 0.3 * h[0] + 1.2 * h[1]])
print("Hidden ReLU activations:", [round(v, 3) for v in h])
print("Output Softmax probs:", probs, "| Sum:", round(sum(probs), 2))""",
      expectedInput = "2 input features [0.8, 0.2] flowing through 2 hidden ReLU neurons to 2 Softmax outputs",
      expectedOutput = """Hidden ReLU activations: [1.2, 0.0]
Output Softmax probs: [0.885, 0.115] | Sum: 1.0""",
      stepByStepExplanation = listOf(
        DsLineExplanation("relu(...)", "Neuron 1 activates (`1.2`), while Neuron 2 clamps negative pre-activation `-0.92` cleanly to `0.0`."),
        DsLineExplanation("softmax(...)", "Converts final layer logits into a valid probability distribution summing strictly to `1.0`.")
      ),
      realWorldApplications = listOf(
        "Click-through rate prediction, speech recognition, handwriting classification, neural embeddings."
      ),
      advantages = listOf("Universal function approximators capable of capturing highly non-linear interactions."),
      disadvantages = listOf("Susceptible to vanishing gradients, sensitive hyperparameter tuning, and overfitting without Dropout / BatchNorm."),
      importantPoints = listOf(
        "Non-linear activation functions (`ReLU`, `GELU`, `Tanh`) are mandatory between hidden layers—otherwise deep networks collapse to single linear regression."
      ),
      practiceQuestions = listOf(
        "What happens if you build a 5-layer neural network with NO activation functions between layers?",
        "Which output activation should be paired with Multi-Class Cross-Entropy Loss?"
      ),
      mcq = DsLessonMcq(
        question = "Why are non-linear activation functions like ReLU essential inside hidden layers of a neural network?",
        options = listOf(
          "To sort dataset rows alphabetically",
          "So multiple stacked layers can learn non-linear curved patterns instead of collapsing into a single linear transform",
          "To delete missing NaN cells in CSV files",
          "To avoid using bias parameters"
        ),
        correctIndex = 1,
        explanation = "A composition of linear matrix multiplications is still strictly linear; non-linearities give neural nets expressive power."
      )
    ),

    // Topic 46
    DsLesson(
      id = "ds_t_46",
      number = 46,
      module = DsModule.ML_AI_PROJECTS,
      level = DsLevel.ADVANCED,
      topicName = "Natural Language Processing",
      introduction = "Natural Language Processing (NLP) enables machines to clean, tokenize, represent numerically, classify, search, and generate human text.",
      definition = "Natural Language Processing (NLP) is an AI & Data Science discipline focused on converting unstructured human text into structured numerical representations for tasks like sentiment analysis, named entity extraction, search, and generation.",
      detailedExplanation = "Machines compute on vectors, not raw words. Traditional NLP tokenizes text into lowercase words, strips stopwords (`the`, `is`), normalizes lemmas (`running -> run`), and encodes documents via Bag-of-Words or TF-IDF (`Term Frequency * Inverse Document Frequency`, down-weighting overly common words). Modern NLP builds dense semantic Embeddings and Transformer Attention models that understand context ('Apple launched a phone' vs 'ate a red apple').",
      classifications = listOf(
        DsClassificationItem("Preprocessing & Normalization", "Tokenization, stopword filtering, stemming/lemmatization.", "`['Data', 'Science!'] -> ['data', 'science']`."),
        DsClassificationItem("Lexical Representations", "Bag-of-Words counts & TF-IDF importance weights.", "Fast baseline for ticket routing and spam."),
        DsClassificationItem("Semantic Embeddings & Transformers", "Dense vector embeddings, BERT classification, LLM RAG pipelines.", "Understands synonyms and multi-sentence context.")
      ),
      syntax = """# Classic NLP Text-to-Numeric Pipeline
tokens = clean_tokenize(doc) -> tf_idf_matrix = vectorizer.fit_transform(docs)""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """import re
from collections import Counter

STOPWORDS = {"the", "is", "a", "and", "to", "for", "of"}
reviews = [
    "The data science course is clear and super helpful!",
    "Great course for learning SQL and Python analytics."
]

def tokenize(text):
    words = re.findall(r"[a-z]+", text.lower())
    return [w for w in words if w not in STOPWORDS]

vocab_counts = Counter()
for i, rev in enumerate(reviews, 1):
    toks = tokenize(rev)
    vocab_counts.update(toks)
    print(f"Review {i} tokens:", toks)
print("Top frequent keywords:", vocab_counts.most_common(3))""",
      expectedInput = "Two raw user review sentences containing punctuation and stopwords",
      expectedOutput = """Review 1 tokens: ['data', 'science', 'course', 'clear', 'super', 'helpful']
Review 2 tokens: ['great', 'course', 'learning', 'sql', 'python', 'analytics']
Top frequent keywords: [('course', 2), ('data', 1), ('science', 1)]""",
      stepByStepExplanation = listOf(
        DsLineExplanation("re.findall(r\"[a-z]+\", text.lower())", "Normalizes casing and strips punctuation cleanly into alphabetic words."),
        DsLineExplanation("if w not in STOPWORDS", "Drops filler words (`the`, `is`, `and`) so real topic signal stands out."),
        DsLineExplanation("vocab_counts.most_common(3)", "Produces term-frequency counts ready for TF-IDF or sentiment modeling.")
      ),
      realWorldApplications = listOf(
        "Support ticket triage, product review sentiment dashboards, spam detection, and RAG document search."
      ),
      advantages = listOf("Unlocks insights inside millions of PDFs, emails, reviews, and chat logs automatically."),
      disadvantages = listOf("Sarcasm, slang, domain jargon, and multilingual code-switching remain tricky without strong contextual embeddings."),
      importantPoints = listOf(
        "Use TF-IDF + Logistic Regression as a remarkably fast, strong baseline before jumping straight to heavy Transformers for simple text classification."
      ),
      practiceQuestions = listOf(
        "Explain the difference between Stemming and Lemmatization with an example.",
        "Why does TF-IDF assign lower weight to words that appear in 95% of all documents?"
      ),
      mcq = DsLessonMcq(
        question = "In TF-IDF weighting, what happens to the score of a word like `'report'` if it appears inside almost EVERY document in a corpus?",
        options = listOf(
          "Its IDF weight shrinks near 0 because it fails to distinguish documents",
          "Its IDF score becomes infinite",
          "It automatically translates into SQL",
          "It gets duplicated three times"
        ),
        correctIndex = 0,
        explanation = "Inverse Document Frequency (`log(N / df)`) penalizes ubiquitous words so rare topic-defining terms carry stronger weight."
      )
    ),

    // Topic 47
    DsLesson(
      id = "ds_t_47",
      number = 47,
      module = DsModule.ML_AI_PROJECTS,
      level = DsLevel.ADVANCED,
      topicName = "Big Data",
      introduction = "When datasets grow into terabytes or millions of events per second, Big Data architectures distribute storage and parallel computation across clusters.",
      definition = "Big Data refers to datasets whose Volume, Velocity, or Variety exceed single-machine RAM/disk limits, requiring distributed storage and parallel compute frameworks like Apache Spark.",
      detailedExplanation = "Big Data is famously characterized by the 5 Vs: Volume (terabytes/petabytes), Velocity (real-time streaming), Variety (tables + JSON + video), Veracity (noise/trust), and Value (actionable ROI). Instead of moving gigabytes over the network to one laptop, MapReduce and Apache Spark push computation out to worker nodes storing partitioned Parquet data. Spark keeps intermediate data in distributed cluster RAM, running 10–100x faster than legacy disk-bound Hadoop MapReduce.",
      classifications = listOf(
        DsClassificationItem("Batch Processing (Apache Spark / BigQuery)", "Processes huge historical datasets in scheduled parallel jobs.", "Nightly churn scoring across 50M users."),
        DsClassificationItem("Stream Processing (Kafka + Flink/Spark Streaming)", "Processes live incoming events within milliseconds.", "Real-time credit-card fraud blocking."),
        DsClassificationItem("Distributed Formats (Parquet / Delta Lake)", "Columnar compressed storage enabling fast analytical column pruning.", "S3 / GCS Data Lakehouses.")
      ),
      syntax = """# PySpark Distributed Aggregation Pattern
spark.read.parquet("s3://events/").groupBy("country").agg({"revenue": "sum"})""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """# MapReduce / Distributed Word-Frequency Intuition across 2 Partitions
partition_1 = ["click view purchase", "view cart"]
partition_2 = ["purchase click", "view purchase"]

def map_partition(lines):
    return [(word, 1) for line in lines for word in line.split()]

def shuffle_and_reduce(mapped_items):
    counts = {}
    for key, val in mapped_items:
        counts[key] = counts.get(key, 0) + val
    return counts

all_mapped = map_partition(partition_1) + map_partition(partition_2)
print("Reduced Event Counts:", shuffle_and_reduce(all_mapped))""",
      expectedInput = "Two parallel log partitions recording user clickstream events",
      expectedOutput = "Reduced Event Counts: {'click': 2, 'view': 3, 'purchase': 3, 'cart': 1}",
      stepByStepExplanation = listOf(
        DsLineExplanation("map_partition(lines)", "Each worker node independently emits `(event_name, 1)` pairs locally."),
        DsLineExplanation("shuffle_and_reduce", "Groups matching keys together and aggregates distributed sums cleanly.")
      ),
      realWorldApplications = listOf(
        "Clickstream personalization at e-commerce giants, IoT telemetry, telecom call-detail analytics."
      ),
      advantages = listOf("Horizontal scalability—handle 10x data by adding cluster nodes."),
      disadvantages = listOf("High network shuffle overhead and infrastructure complexity if a dataset actually fits in single-node DuckDB/Polars/Pandas!"),
      importantPoints = listOf(
        "Always choose columnar storage (`Parquet`) over raw text `CSV` for Big Data pipelines—it shrinks storage 5–10x and reads only queried columns."
      ),
      practiceQuestions = listOf(
        "List and explain the 5 Vs of Big Data.",
        "Why does Apache Spark generally run dramatically faster than traditional Hadoop MapReduce?"
      ),
      mcq = DsLessonMcq(
        question = "Which Big Data V describes the speed at which real-time sensor, clickstream, or payment events arrive continuously?",
        options = listOf("Volume", "Velocity", "Variety", "Veracity"),
        correctIndex = 1,
        explanation = "Velocity captures ingestion and processing speed (real-time streams vs batch dumps)."
      )
    ),

    // Topic 48
    DsLesson(
      id = "ds_t_48",
      number = 48,
      module = DsModule.ML_AI_PROJECTS,
      level = DsLevel.ADVANCED,
      topicName = "Time Series Analysis",
      introduction = "Time Series Analysis forecasts ordered future values—like retail sales, electricity load, and server traffic—by modeling trend, seasonality, and lags.",
      definition = "Time Series Analysis analyzes sequentially time-indexed observations `y(t)` to decompose Trend, Seasonality, and Noise components and forecast future horizons.",
      detailedExplanation = "Unlike standard tabular rows, time-series points depend strictly on past values (autocorrelation!). Decomposing a series reveals long-term Trend (steady growth), repeating Seasonality (December shopping spikes or weekday peaks), Cyclical waves, and irregular Noise. Rolling moving averages smooth noisy fluctuations, while Lag features (`y_{t-1}`, `y_{t-7}`) let ARIMA, Prophet, or LightGBM predict tomorrow accurately. Stationarity (stable mean & variance over time) is key for classical ARIMA models.",
      classifications = listOf(
        DsClassificationItem("Moving Average & Exponential Smoothing", "Smooths random jitter using weighted recent history.", "7-day rolling revenue average."),
        DsClassificationItem("ARIMA / SARIMA", "Auto-Regressive Integrated Moving Average (adds seasonal terms in SARIMA).", "Econometric & utility demand."),
        DsClassificationItem("ML Lag Models & Prophet", "Regresses on calendar flags + lagged values (`lag_1`, `lag_7`).", "Multi-store retail SKU forecasting.")
      ),
      syntax = """# 3-Day Simple Moving Average (SMA) & Lag-1 Feature
sma_t = (y[t] + y[t-1] + y[t-2]) / 3
lag_1[t] = y[t-1]""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """# Daily App Signups: Compute 3-Day Moving Average & Lag-1 Table
signups = [100, 120, 110, 140, 160, 150]
for t in range(len(signups)):
    lag_1 = signups[t - 1] if t > 0 else None
    sma_3 = round(sum(signups[t - 2:t + 1]) / 3, 1) if t >= 2 else None
    print(f"Day {t+1}: Actual={signups[t]} | Lag1={lag_1} | 3-Day SMA={sma_3}")""",
      expectedInput = "6 chronological daily signup counts [100, 120, 110, 140, 160, 150]",
      expectedOutput = """Day 1: Actual=100 | Lag1=None | 3-Day SMA=None
Day 2: Actual=120 | Lag1=100 | 3-Day SMA=None
Day 3: Actual=110 | Lag1=120 | 3-Day SMA=110.0
Day 4: Actual=140 | Lag1=110 | 3-Day SMA=123.3
Day 5: Actual=160 | Lag1=140 | 3-Day SMA=136.7
Day 6: Actual=150 | Lag1=160 | 3-Day SMA=150.0""",
      stepByStepExplanation = listOf(
        DsLineExplanation("signups[t - 1] if t > 0 else None", "Creates strict past lag feature with no future look-ahead."),
        DsLineExplanation("sum(signups[t - 2:t + 1]) / 3", "Computes causal 3-day trailing average smooth trend cleanly.")
      ),
      realWorldApplications = listOf(
        "Warehouse inventory stocking, cloud server autoscaling, hospital ER staffing, solar power forecasting."
      ),
      advantages = listOf("Captures calendar periodicity and momentum patterns invisible to unordered snapshots."),
      disadvantages = listOf("Sudden structural breaks (e.g., pandemic lockdowns) invalidate purely historical patterns."),
      importantPoints = listOf(
        "Use chronological Walk-Forward Cross-Validation (never random shuffling) when evaluating forecasting models."
      ),
      practiceQuestions = listOf(
        "Distinguish between Trend and Seasonality in a retail sales time series.",
        "Why is Stationarity required before fitting standard ARMA/ARIMA models?"
      ),
      mcq = DsLessonMcq(
        question = "Which component of a time series captures predictable repeating spikes every weekend or every December?",
        options = listOf("White Noise", "Seasonality", "Data Leakage", "Multicollinearity"),
        correctIndex = 1,
        explanation = "Seasonality represents fixed-period repeating cycles driven by calendars, weather, or weekly habits."
      )
    ),

    // Topic 49
    DsLesson(
      id = "ds_t_49",
      number = 49,
      module = DsModule.ML_AI_PROJECTS,
      level = DsLevel.ADVANCED,
      topicName = "Data Science Tools",
      introduction = "Modern Data Scientists rely on an integrated toolchain spanning Notebooks, Version Control, Databases, ML Libraries, BI Dashboards, and Experiment Tracking.",
      definition = "The Data Science toolchain is the cohesive stack of coding environments, compute engines, tracking platforms, and visualization software used to build reproducible analytics and ML systems.",
      detailedExplanation = "Instead of writing isolated throwaway scripts, professionals manage interactive exploration in JupyterLab / Google Colab / VS Code or RStudio (Posit), track code in Git/GitHub, query warehouses with SQL (PostgreSQL, BigQuery, Snowflake), run tabular ML with Scikit-Learn and XGBoost or Deep Learning with PyTorch, track metrics in MLflow, and deliver self-service executive views in Tableau, Power BI, or Streamlit.",
      classifications = listOf(
        DsClassificationItem("IDEs & Notebooks", "JupyterLab, VS Code, Google Colab, Posit RStudio.", "Interactive exploration + markdown storytelling."),
        DsClassificationItem("ML / DL Frameworks", "Scikit-Learn, XGBoost, LightGBM, PyTorch, TensorFlow.", "Classical ML & neural networks."),
        DsClassificationItem("BI & MLOps Platforms", "Power BI, Tableau, Streamlit, Docker, MLflow, Git.", "Interactive dashboards & reproducible model serving.")
      ),
      syntax = """# Modern End-to-End Tool Stack Flow
SQL Warehouse -> Python/Jupyter EDA -> Scikit-Learn/PyTorch -> MLflow -> FastAPI/Streamlit""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """# Simple Local Experiment Tracker Dictionary (MLflow Concept)
experiments = [
    {"run": "baseline_logreg", "max_depth": None, "val_f1": 0.78},
    {"run": "rf_depth_6", "max_depth": 6, "val_f1": 0.85},
    {"run": "xgb_depth_5", "max_depth": 5, "val_f1": 0.89}
]
winner = max(experiments, key=lambda r: r["val_f1"])
for exp in experiments:
    print(f"{exp['run']:<16} | depth={str(exp['max_depth']):<4} | val_f1={exp['val_f1']}")
print(f"Promote to Production Registry: {winner['run']} (F1={winner['val_f1']})")""",
      expectedInput = "3 experiment run logs with hyperparameters and validation F1 scores",
      expectedOutput = """baseline_logreg  | depth=None | val_f1=0.78
rf_depth_6       | depth=6    | val_f1=0.85
xgb_depth_5      | depth=5    | val_f1=0.89
Promote to Production Registry: xgb_depth_5 (F1=0.89)""",
      stepByStepExplanation = listOf(
        DsLineExplanation("experiments = [...]", "Models structured parameter & metric logging just like MLflow/Weights & Biases."),
        DsLineExplanation("max(..., key=...)", "Selects the winning artifact systematically for deployment.")
      ),
      realWorldApplications = listOf(
        "Reproducible enterprise ML pipelines across healthcare, fintech, and SaaS analytics teams."
      ),
      advantages = listOf("Standardized open-source tools eliminate 'works on my laptop' failures."),
      disadvantages = listOf("Tool overload—always master core SQL, Python, Stats, and Git deeply before chasing every shiny tool."),
      importantPoints = listOf(
        "Always pin exact package versions (`requirements.txt` / `uv.lock`) and random seeds so every teammate reproduces identical model metrics."
      ),
      practiceQuestions = listOf(
        "When would you choose Power BI / Tableau over Matplotlib, and vice versa?",
        "Why is Docker or `requirements.txt` critical when deploying a trained model into production?"
      ),
      mcq = DsLessonMcq(
        question = "Which category of tools specifically manages tracking experiment parameters, validation metrics, and versioned model artifacts?",
        options = listOf("Experiment Tracking / MLOps (e.g., MLflow)", "CSS Flexbox", "HTML Favicon", "Pie Charts"),
        correctIndex = 0,
        explanation = "MLflow and similar MLOps registries log runs, parameters, metrics, and packaged models reproducibly."
      )
    ),

    // Topic 50
    DsLesson(
      id = "ds_t_50",
      number = 50,
      module = DsModule.ML_AI_PROJECTS,
      level = DsLevel.ADVANCED,
      topicName = "Real-World Data Science Projects",
      introduction = "A strong Data Science portfolio solves real business pain end-to-end—connecting clean SQL/Python ingestion, honest evaluation, and measurable business ROI.",
      definition = "A complete Real-World Data Science Project integrates problem framing, cleaning, EDA, feature engineering, baseline + tuned modeling, honest evaluation, and actionable communication or deployment.",
      detailedExplanation = "Recruiters and stakeholders care far less about achieving 99% on clean toy datasets than seeing how you handle messy nulls, leakage traps, cost-sensitive metrics, and concrete business impact. Always start with a simple fast baseline (e.g., majority class or Logistic Regression), iterate with engineered domain features, log ablations honestly, inspect error slices (false positives & false negatives), and present ROI in clear dollar or time saved metrics.",
      classifications = listOf(
        DsClassificationItem("Churn & Retention Engine", "Predict subscription drop-off 14 days early with targeted retention ROI.", "SQL cohort extract + XGBoost + Recall@Top10%."),
        DsClassificationItem("Real-Time Fraud Guardrail", "Score payment velocity anomalies under 50ms latency.", "Class imbalance + PR-AUC + threshold tuning."),
        DsClassificationItem("Demand & Inventory Forecaster", "Predict store-SKU demand to prevent stockouts and spoilage.", "Time-based CV + lag features + MAE/RMSE.")
      ),
      syntax = """# Production Project Blueprint Checklist
1. Frame KPI -> 2. Leak-Free Split -> 3. Simple Baseline -> 4. Feature + Model Iteration -> 5. Monitor""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """# End-to-End Customer Churn Risk Scoring & Retention ROI Simulator
customers = [
    {"id": "C101", "tenure_mo": 2, "tickets": 4, "monthly_fee": 50},
    {"id": "C102", "tenure_mo": 36, "tickets": 0, "monthly_fee": 80},
    {"id": "C103", "tenure_mo": 5, "tickets": 3, "monthly_fee": 65}
]
# Heuristic Risk Score simulating deployed Classifier Probabilities
for c in customers:
    risk = min(0.95, round(0.15 * c["tickets"] + (0.35 if c["tenure_mo"] < 6 else 0.05), 2))
    action = "PRIORITY_CALL" if risk >= 0.65 else "NORMAL_EMAIL"
    expected_saved_rev = round(risk * c["monthly_fee"] * 6, 1) if action == "PRIORITY_CALL" else 0.0
    print(f"{c['id']} | Risk={risk:.2f} | Action={action:<13} | 6m At-Risk Rev=${'$'}{expected_saved_rev}")""",
      expectedInput = "3 live customer profiles scored for churn probability & 6-month revenue impact",
      expectedOutput = """C101 | Risk=0.95 | Action=PRIORITY_CALL | 6m At-Risk Rev=$285.0
C102 | Risk=0.05 | Action=NORMAL_EMAIL  | 6m At-Risk Rev=$0.0
C103 | Risk=0.80 | Action=PRIORITY_CALL | 6m At-Risk Rev=$312.0""",
      stepByStepExplanation = listOf(
        DsLineExplanation("risk = ...", "Transforms raw behavioral attributes (support tickets + short tenure) into calibrated risk scores."),
        DsLineExplanation("action = \"PRIORITY_CALL\" if risk >= 0.65", "Maps probability scores onto a concrete operational business decision threshold."),
        DsLineExplanation("expected_saved_rev", "Quantifies business value—connecting model math directly to revenue preservation.")
      ),
      realWorldApplications = listOf(
        "SaaS retention automation, hospital readmission reduction, retail supply-chain optimization."
      ),
      advantages = listOf("Demonstrates complete full-stack Data Science ownership beyond isolated Kaggle notebooks."),
      disadvantages = listOf("Deployed models degrade over time due to Concept/Data Drift unless monitored continuously."),
      importantPoints = listOf(
        "Always document problem framing, baseline comparison, metric choice, and post-deployment monitoring plan in every portfolio README."
      ),
      practiceQuestions = listOf(
        "Design an end-to-end Fraud Detection project mentioning split strategy, class imbalance handling, metric choice, and deployment latency.",
        "What is Data Drift and how can you detect it after deploying a model?"
      ),
      mcq = DsLessonMcq(
        question = "Why should every real-world Data Science project begin by building a simple fast Baseline Model before trying complex ensembles?",
        options = listOf(
          "Baselines verify pipeline integrity and prove whether complex models actually deliver meaningful gain",
          "Baselines always have 100% accuracy",
          "Complex models cannot read CSV files",
          "Baselines remove the need for test sets"
        ),
        correctIndex = 0,
        explanation = "A simple baseline sanity-checks your data pipeline, detects bugs early, and provides an honest benchmark for ROI."
      )
    )
  )
}
