package com.example.data

import com.example.model.DsClassificationItem
import com.example.model.DsCodeLanguage
import com.example.model.DsLesson
import com.example.model.DsLessonMcq
import com.example.model.DsLevel
import com.example.model.DsLineExplanation
import com.example.model.DsModule

object DataScienceLessonsPart1Data {

  val lessons: List<DsLesson> = listOf(
    // Topic 1
    DsLesson(
      id = "ds_t_01",
      number = 1,
      module = DsModule.FOUNDATIONS,
      level = DsLevel.BEGINNER,
      topicName = "Introduction to Data Science",
      introduction = "Data Science turns raw, scattered numbers, logs, text, and events into actionable decisions, forecasts, and automated intelligence.",
      definition = "Data Science is the scientific study of collecting, cleaning, analyzing, visualizing, and modeling structured and unstructured data using statistics, computer programming, and domain expertise.",
      detailedExplanation = "Traditional software follows fixed rules written by humans (if age > 18 -> approve). Data Science discovers rules and patterns directly from historical data. For instance, an e-commerce platform examines millions of orders, page views, and return rates to predict delivery delays or recommend products. It combines three pillars: (1) Mathematics & Statistics for rigor, (2) Coding in Python and R for scale, and (3) Business Understanding so numbers solve a real problem.",
      classifications = listOf(
        DsClassificationItem("Descriptive Analytics", "Summarizes what already happened using KPIs, averages, and dashboards.", "Monthly sales totaled $420K (+12% MoM)."),
        DsClassificationItem("Diagnostic Analytics", "Drills down to explain why an outcome occurred.", "Cart abandonment spiked 18% due to slow payment checkout."),
        DsClassificationItem("Predictive Analytics", "Uses statistical and ML models to forecast future outcomes.", "Customer churn score = 0.81 probability next month."),
        DsClassificationItem("Prescriptive Analytics", "Recommends the best action under business constraints.", "Offer a 10% loyalty coupon to high-risk, high-value users.")
      ),
      syntax = """# Analytics Pyramid Workflow in Python
raw_data -> clean_records -> summary_metrics -> predictive_model -> decision""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """revenue = [1200, 1450, 980, 1620, 1750]
total_sales = sum(revenue)
avg_order = total_sales / len(revenue)
above_avg = [r for r in revenue if r > avg_order]
print(f"Total: {total_sales}, Average: {avg_order:.1f}")
print("High-value orders:", above_avg)""",
      secondaryLanguage = DsCodeLanguage.R,
      secondaryCode = """revenue <- c(1200, 1450, 980, 1620, 1750)
cat("Total:", sum(revenue), "Average:", mean(revenue), "\n")
print(revenue[revenue > mean(revenue)])""",
      expectedInput = "5 daily revenue values: [1200, 1450, 980, 1620, 1750]",
      expectedOutput = """Total: 7000, Average: 1400.0
High-value orders: [1450, 1620, 1750]""",
      stepByStepExplanation = listOf(
        DsLineExplanation("revenue = [...]", "Stores raw transaction amounts in a Python list."),
        DsLineExplanation("total_sales = sum(revenue)", "Aggregates total revenue across all 5 orders (Descriptive)."),
        DsLineExplanation("avg_order = total_sales / len(revenue)", "Computes arithmetic mean (1400.0) as benchmark."),
        DsLineExplanation("above_avg = [r for r in revenue if r > avg_order]", "Filters out high-value orders above 1400.0 for targeted insight.")
      ),
      realWorldApplications = listOf(
        "Streaming platforms recommending movies tailored to viewing history.",
        "Hospitals predicting patient readmission risk from electronic health records.",
        "Banks flagging suspicious credit-card transactions within milliseconds."
      ),
      advantages = listOf(
        "Replaces guesswork with measurable, reproducible evidence.",
        "Automates decisions across millions of users simultaneously."
      ),
      disadvantages = listOf(
        "Garbage In, Garbage Out: biased or incomplete data leads to wrong decisions.",
        "Privacy and compliance risks if personal data is mishandled."
      ),
      importantPoints = listOf(
        "Always start with a clear business question before picking an algorithm.",
        "A simple, clean statistical summary often beats a complex model on messy data."
      ),
      practiceQuestions = listOf(
        "List one real example each for Descriptive, Diagnostic, Predictive, and Prescriptive analytics in a college library system.",
        "Modify the Python snippet to also print the percentage of orders that exceeded 1400."
      ),
      mcq = DsLessonMcq(
        question = "Which type of analytics focuses on answering 'What is likely to happen next?'",
        options = listOf("Descriptive Analytics", "Predictive Analytics", "Diagnostic Analytics", "Data Storage"),
        correctIndex = 1,
        explanation = "Predictive analytics uses historical patterns, probability, and ML models to forecast future outcomes."
      )
    ),

    // Topic 2
    DsLesson(
      id = "ds_t_02",
      number = 2,
      module = DsModule.FOUNDATIONS,
      level = DsLevel.BEGINNER,
      topicName = "Fundamentals of Data Science",
      introduction = "Strong Data Science rests on data quality, scientific hypothesis testing, reproducibility, and measurable validation metrics.",
      definition = "The fundamentals of Data Science comprise the core pillars—data representation, exploratory statistics, algorithmic modeling, validation against unseen data, and clear communication.",
      detailedExplanation = "Beginners often assume Data Science is purely running `.fit()` on a neural network. In practice, ~70-80% of real project effort goes into verifying data definitions, testing assumptions with hypotheses, avoiding data leakage, and selecting an evaluation metric aligned with business cost. Every fundamental workflow separates signal (true repeatable pattern) from noise (random variation).",
      classifications = listOf(
        DsClassificationItem("Signal vs Noise", "Signal is the meaningful relationship; noise is random measurement fluctuation.", "Sales rising every December = signal; one rainy Tuesday dip = noise."),
        DsClassificationItem("Correlation vs Causation", "Two variables moving together does not automatically prove one caused the other.", "Ice cream sales and sunburns correlate via summer temperature (confounder)."),
        DsClassificationItem("Generalization", "Ability of insights or models to hold true on fresh unseen samples.", "High accuracy on new test users rather than memorized training logs.")
      ),
      syntax = """# Hypothesis & Metric Verification Pattern
1. Form testable hypothesis (H0 vs H1)
2. Split historical vs unseen validation data
3. Compute baseline benchmark before complex models""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """baseline_accuracy = 0.72
model_accuracy = 0.86
lift = ((model_accuracy - baseline_accuracy) / baseline_accuracy) * 100
print(f"Baseline: {baseline_accuracy:.2%}")
print(f"Model:    {model_accuracy:.2%}")
print(f"Relative improvement: +{lift:.1f}%")""",
      secondaryLanguage = DsCodeLanguage.R,
      secondaryCode = """baseline <- 0.72
model <- 0.86
lift <- ((model - baseline) / baseline) * 100
cat(sprintf("Relative lift: +%.1f%%\n", lift))""",
      expectedInput = "Baseline accuracy 0.72, Model accuracy 0.86",
      expectedOutput = """Baseline: 72.00%
Model:    86.00%
Relative improvement: +19.4%""",
      stepByStepExplanation = listOf(
        DsLineExplanation("baseline_accuracy = 0.72", "Establishes a simple rule-based benchmark before trusting a model."),
        DsLineExplanation("lift = ((model_accuracy - baseline_accuracy) / baseline_accuracy) * 100", "Quantifies relative gain over baseline (+19.4%)."),
        DsLineExplanation("print(...)", "Formats decimals cleanly as stakeholder-ready percentages.")
      ),
      realWorldApplications = listOf(
        "Comparing a new checkout design against the existing checkout baseline via A/B tests.",
        "Benchmarking any ML classifier against simple majority-class guessing."
      ),
      advantages = listOf(
        "Prevents deploying complex systems that perform worse than simple rules."
      ),
      disadvantages = listOf(
        "Skipping hypothesis discipline wastes weeks optimizing irrelevant metrics."
      ),
      importantPoints = listOf(
        "Always establish a simple baseline first.",
        "Distinguish statistical significance from practical business impact."
      ),
      practiceQuestions = listOf(
        "Give a real-world example where correlation does NOT imply causation.",
        "Write a formula that checks if a new model beats a 65% baseline by at least 10 percentage points."
      ),
      mcq = DsLessonMcq(
        question = "Why is establishing a simple baseline critical before building complex ML models?",
        options = listOf(
          "It guarantees zero outliers in the raw data",
          "It provides a reference point to measure whether added complexity actually helps",
          "It replaces the need for test data",
          "It automatically removes duplicate SQL rows"
        ),
        correctIndex = 1,
        explanation = "Without a baseline benchmark, you cannot verify whether an expensive ML model improves upon simple heuristics."
      )
    ),

    // Topic 3
    DsLesson(
      id = "ds_t_03",
      number = 3,
      module = DsModule.FOUNDATIONS,
      level = DsLevel.BEGINNER,
      topicName = "History of Data Science",
      introduction = "Data Science grew over six decades from theoretical mathematical statistics into large-scale computational discovery.",
      definition = "The history of Data Science traces the convergence of statistical theory, database engineering, open-source scientific libraries, and cheap cloud computing.",
      detailedExplanation = "In 1962, statistician John Tukey urged statisticians to embrace practical computer-driven 'data analysis'. Peter Naur used the term 'Data Science' in 1974 to describe data processing workflows. In 2001, William S. Cleveland mapped Data Science as an independent academic field merging computing and statistics. Between 2008 and 2012, tech giants hired the first modern Data Scientists (D.J. Patil, Jeff Hammerbacher), powered by NumPy, Pandas, R CRAN, Hadoop, and scikit-learn. Today, cloud warehouses and deep neural foundation models extend analytics to petabyte and multimodal scales.",
      classifications = listOf(
        DsClassificationItem("1960s–1970s (Roots)", "John Tukey's Exploratory Data Analysis & Peter Naur's Data Science term.", "Boxplots, stem-leaf plots, early FORTRAN data routines."),
        DsClassificationItem("1990s–2000s (Formalization)", "KDD (Knowledge Discovery in Databases) & W. Cleveland's 2001 paper.", "R 1.0 (2000), NumPy (2006), Pandas (2008)."),
        DsClassificationItem("2010s–Present (Scale & AI)", "Big Data Spark clusters, GPUs, AutoML & GenAI analytics.", "Distributed SQL lakes, PyTorch, Foundation LLMs.")
      ),
      syntax = """# Timeline Milestones
1962 Tukey -> 1974 Naur -> 2001 Cleveland -> 2008 Pandas/NumPy Era -> 2020s Cloud & AI""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """milestones = [
    (1962, "John Tukey: Exploratory Data Analysis"),
    (1974, "Peter Naur: Coined 'Data Science'"),
    (2001, "William Cleveland: Independent Field"),
    (2008, "Wes McKinney: Started Pandas"),
]
for year, event in milestones:
    print(f"[{year}] {event}")""",
      expectedInput = "4 historical Data Science milestone tuples",
      expectedOutput = """[1962] John Tukey: Exploratory Data Analysis
[1974] Peter Naur: Coined 'Data Science'
[2001] William Cleveland: Independent Field
[2008] Wes McKinney: Started Pandas""",
      stepByStepExplanation = listOf(
        DsLineExplanation("milestones = [...]", "Stores chronological (year, description) tuples cleanly."),
        DsLineExplanation("for year, event in milestones:", "Unpacks each pair in order."),
        DsLineExplanation("print(...)", "Prints a clean historical timeline.")
      ),
      realWorldApplications = listOf(
        "Understanding why modern Pandas/R APIs inherit vector and data-frame designs from Tukey and S/R."
      ),
      advantages = listOf("Helps learners connect statistical concepts with modern software tooling."),
      disadvantages = listOf("Older tools like fixed on-prem warehouses struggle without modern cloud separation of storage and compute."),
      importantPoints = listOf(
        "John Tukey pioneered Exploratory Data Analysis (EDA) and coined the word 'bit'.",
        "Pandas was created by Wes McKinney in 2008 for financial panel data analysis."
      ),
      practiceQuestions = listOf(
        "Explain the contributions of John Tukey and William S. Cleveland to Data Science.",
        "Name three key open-source tools released between 2000 and 2012."
      ),
      mcq = DsLessonMcq(
        question = "Who published the landmark 1962 paper advocating practical computer-driven data analysis alongside math statistics?",
        options = listOf("Wes McKinney", "John Tukey", "Guido van Rossum", "Tim Berners-Lee"),
        correctIndex = 1,
        explanation = "John Tukey's 1962 work 'The Future of Data Analysis' laid the intellectual foundation for Exploratory Data Analysis and Data Science."
      )
    ),

    // Topic 4
    DsLesson(
      id = "ds_t_04",
      number = 4,
      module = DsModule.FOUNDATIONS,
      level = DsLevel.BEGINNER,
      topicName = "Applications of Data Science",
      introduction = "Data Science powers personalization, medical triage, supply chain routing, cybersecurity, and financial risk scoring worldwide.",
      definition = "Applications of Data Science are real-world systems that convert domain telemetry into forecasts, classifications, recommendations, or anomaly alerts.",
      detailedExplanation = "Across industries, identical mathematical patterns solve very different problems: Logistic Regression detects both credit-card fraud in banking and tumor risk in radiology; Time Series Forecasting schedules electricity grid load and retail warehouse inventory; NLP classifies customer support tickets and summarizes legal documents.",
      classifications = listOf(
        DsClassificationItem("Healthcare", "Disease risk prediction, medical imaging segmentation, drug discovery.", "Detecting diabetic retinopathy from retinal scans."),
        DsClassificationItem("E-Commerce & Media", "Recommendation engines, dynamic pricing, churn prevention.", "Suggesting complementary laptop accessories at checkout."),
        DsClassificationItem("Finance & Fintech", "Real-time fraud alerts, credit scoring, algorithmic risk control.", "Blocking anomalous foreign ATM withdrawal patterns."),
        DsClassificationItem("Logistics & Transport", "ETA prediction, route optimization, predictive fleet maintenance.", "Minimizing fuel burn across 500 delivery vans.")
      ),
      syntax = """# Rule + Score Risk Application Example
risk_score = 0.4 * unusual_location + 0.6 * high_amount_ratio""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """transactions = [
    {"id": "TX101", "amount": 450, "foreign": False},
    {"id": "TX102", "amount": 9200, "foreign": True},
    {"id": "TX103", "amount": 1800, "foreign": False},
]
for tx in transactions:
    score = (0.6 if tx["foreign"] else 0.1) + min(tx["amount"] / 10000, 0.4)
    flag = "ALERT" if score >= 0.7 else "OK"
    print(f"{tx['id']} -> Score: {score:.2f} [{flag}]")""",
      expectedInput = "3 sample card transactions with amount and foreign flag",
      expectedOutput = """TX101 -> Score: 0.14 [OK]
TX102 -> Score: 1.00 [ALERT]
TX103 -> Score: 0.28 [OK]""",
      stepByStepExplanation = listOf(
        DsLineExplanation("score = ...", "Combines foreign location risk weight with normalized transaction amount."),
        DsLineExplanation("flag = \"ALERT\" if score >= 0.7 else \"OK\"", "Applies an actionable decision threshold for fraud analysts.")
      ),
      realWorldApplications = listOf(
        "UPI and card networks evaluating fraud scores in under 50 milliseconds.",
        "Ride-hailing apps matching drivers and forecasting surge demand per city zone."
      ),
      advantages = listOf("Improves accuracy, lowers operational cost, and scales personalized user experiences."),
      disadvantages = listOf("Requires strict bias auditing in high-stakes areas like lending, hiring, and healthcare."),
      importantPoints = listOf(
        "Decision thresholds (e.g., 0.7 vs 0.9) balance false alarms against missed fraud cases."
      ),
      practiceQuestions = listOf(
        "Design input features for predicting student exam dropout risk.",
        "Raise the alert threshold in the code from 0.7 to 0.95 and check which transactions trigger."
      ),
      mcq = DsLessonMcq(
        question = "In a fraud detection system, what does a risk probability threshold control?",
        options = listOf(
          "Database hard-drive partition size",
          "The trade-off between catching fraud and avoiding false alarms on genuine customers",
          "CPU clock speed",
          "HTML page font color"
        ),
        correctIndex = 1,
        explanation = "Lowering the threshold catches more fraud (higher recall) but also increases false alarms on genuine users."
      )
    ),

    // Topic 5
    DsLesson(
      id = "ds_t_05",
      number = 5,
      module = DsModule.FOUNDATIONS,
      level = DsLevel.BEGINNER,
      topicName = "Data Science Life Cycle",
      introduction = "A structured iterative methodology—often based on CRISP-DM or OSEMN—prevents ad-hoc analysis from failing in production.",
      definition = "The Data Science Life Cycle is a repeatable six-phase framework spanning Problem Framing, Data Collection, Cleaning, EDA, Modeling, Evaluation, and Deployment/Monitoring.",
      detailedExplanation = "Unlike linear software waterfalls, the Data Science Life Cycle loops backwards frequently. During EDA you may discover broken sensor timestamps, sending you back to Data Collection. After Model Evaluation you might realize a metric doesn't reflect revenue loss, forcing a revisit to Problem Framing. Following CRISP-DM keeps stakeholders aligned at every gate.",
      classifications = listOf(
        DsClassificationItem("1. Business Understanding", "Clarify objective, target variable, success KPI, and constraints.", "Reduce telecom churn by 15% over Q3."),
        DsClassificationItem("2. Data Acquisition & Storage", "Ingest raw CSV, SQL warehouse tables, and API streams.", "Join customer profile table with billing logs."),
        DsClassificationItem("3. Data Preparation (Cleaning + EDA)", "Fix nulls, types, duplicates, and inspect statistical distributions.", "Remove duplicate IDs and impute median tenure."),
        DsClassificationItem("4. Modeling & Validation", "Split train/val/test, train models, tune hyperparameters.", "Compare Logistic Regression vs Gradient Boosting."),
        DsClassificationItem("5. Deployment & Monitoring", "Serve predictions via API/batch and track data drift over time.", "Log weekly prediction distribution shifts.")
      ),
      syntax = """# CRISP-DM Iterative Loop
Business Goal <-> Data Understanding -> Data Prep -> Modeling -> Evaluation -> Deployment""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """stages = [
    ("1. Problem Framing", 100),
    ("2. Collection & SQL", 100),
    ("3. Cleaning & EDA", 85),
    ("4. Modeling & Eval", 60),
    ("5. Deployment", 20),
]
for stage, pct in stages:
    bar = "#" * (pct // 10) + "-" * (10 - pct // 10)
    print(f"{stage:<22} [{bar}] {pct}%")""",
      expectedInput = "5 lifecycle stage names and completion percentages",
      expectedOutput = """1. Problem Framing     [##########] 100%
2. Collection & SQL    [##########] 100%
3. Cleaning & EDA      [########--] 85%
4. Modeling & Eval     [######----] 60%
5. Deployment          [##--------] 20%""",
      stepByStepExplanation = listOf(
        DsLineExplanation("stages = [...]", "Represents project progress across each CRISP-DM phase."),
        DsLineExplanation("bar = ...", "Renders an ASCII progress meter per stage.")
      ),
      realWorldApplications = listOf(
        "Enterprise AI teams gating model launches on offline validation + shadow-traffic monitoring."
      ),
      advantages = listOf("Reduces wasted modeling effort on ill-defined questions."),
      disadvantages = listOf("Can stall if teams treat phases rigidly instead of iterating fast on an MVP baseline."),
      importantPoints = listOf(
        "CRISP-DM stands for Cross-Industry Standard Process for Data Mining.",
        "Deployment is not the finish line: data drift degrades models over time."
      ),
      practiceQuestions = listOf(
        "Explain why evaluation might force a team back to Step 1 (Business Understanding).",
        "Map each step of building a spam filter onto the 5 lifecycle phases."
      ),
      mcq = DsLessonMcq(
        question = "Why is the Data Science Life Cycle described as iterative rather than strictly one-way?",
        options = listOf(
          "Because SQL queries always fail twice",
          "Discoveries during EDA or evaluation frequently require revisiting data prep or problem framing",
          "Models delete training data after each epoch",
          "Deployment must happen before collecting data"
        ),
        correctIndex = 1,
        explanation = "New findings during cleaning, EDA, or evaluation naturally feed back into earlier steps for refinement."
      )
    ),

    // Topic 6
    DsLesson(
      id = "ds_t_06",
      number = 6,
      module = DsModule.FOUNDATIONS,
      level = DsLevel.BEGINNER,
      topicName = "Data Scientist Roles and Responsibilities",
      introduction = "Modern data teams split responsibilities among Data Engineers, Data Analysts, Data Scientists, and ML Engineers.",
      definition = "A Data Scientist is responsible for formulating analytical hypotheses, exploring complex datasets, training and validating statistical/ML models, and communicating actionable findings.",
      detailedExplanation = "Beginners often confuse data roles. A Data Engineer builds reliable pipelines (Airflow, Spark, SQL warehouses). A Data Analyst tracks KPIs, builds BI dashboards, and explains historical performance. A Data Scientist builds predictive models, A/B experiments, and statistical inferences. An ML Engineer hardens models into low-latency microservices with CI/CD.",
      classifications = listOf(
        DsClassificationItem("Data Engineer", "ETL/ELT pipelines, cloud warehouses, streaming schemas.", "Python, SQL, Spark, Kafka, Airflow."),
        DsClassificationItem("Data Analyst", "BI reporting, cohort analysis, executive dashboards.", "SQL, Excel, Tableau/Power BI, Python/R."),
        DsClassificationItem("Data Scientist", "Hypothesis testing, EDA, predictive modeling, storytelling.", "Python, R, SQL, Scikit-Learn, Stats."),
        DsClassificationItem("Machine Learning Engineer", "Model serving APIs, latency scaling, monitoring, MLOps.", "PyTorch, Docker, FastAPI, Kubernetes.")
      ),
      syntax = """# Role Matrix Check
Data Engineer (Ingest & Store) -> Analyst/Scientist (Analyze & Model) -> ML Engineer (Serve & Monitor)""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """role_skills = {
    "Data Analyst": ["SQL", "BI Dashboards", "A/B Reporting"],
    "Data Scientist": ["Python/R", "Statistics", "ML Modeling"],
    "Data Engineer": ["ETL", "Warehouses", "Spark"],
}
for role, skills in role_skills.items():
    print(f"{role}: {', '.join(skills)}")""",
      expectedInput = "Dictionary mapping 3 core data roles to primary skill sets",
      expectedOutput = """Data Analyst: SQL, BI Dashboards, A/B Reporting
Data Scientist: Python/R, Statistics, ML Modeling
Data Engineer: ETL, Warehouses, Spark""",
      stepByStepExplanation = listOf(
        DsLineExplanation("role_skills = {...}", "Maps each data team role to its signature responsibilities."),
        DsLineExplanation("', '.join(skills)", "Formats skill lists clearly for career comparison.")
      ),
      realWorldApplications = listOf("Aligning job applications and resume projects with the target team role."),
      advantages = listOf("Clear ownership avoids bottlenecks between raw ingestion and production ML."),
      disadvantages = listOf("In small startups, one generalist Data Scientist may wear all four hats."),
      importantPoints = listOf(
        "Strong SQL and clear stakeholder storytelling are mandatory across ALL data roles."
      ),
      practiceQuestions = listOf(
        "Compare the daily work of a Data Analyst vs a Data Scientist vs a Data Engineer.",
        "Which role focuses most on containerized API latency and model drift monitoring?"
      ),
      mcq = DsLessonMcq(
        question = "Which role primarily focuses on building scalable ETL pipelines and maintaining reliable data warehouses?",
        options = listOf("UI Designer", "Data Engineer", "SEO Specialist", "Frontend QA"),
        correctIndex = 1,
        explanation = "Data Engineers build and maintain ingestion pipelines, schemas, and data warehouse infrastructure."
      )
    ),

    // Topic 7
    DsLesson(
      id = "ds_t_07",
      number = 7,
      module = DsModule.FOUNDATIONS,
      level = DsLevel.BEGINNER,
      topicName = "Types of Data",
      introduction = "Choosing the right chart, summary statistic, or ML encoding depends completely on the mathematical type of your variable.",
      definition = "Data types classify measurements into Qualitative (Categorical: Nominal, Ordinal) and Quantitative (Numerical: Discrete, Continuous) scales.",
      detailedExplanation = "Taking an arithmetic mean of Postal Zip Codes (which are numeric labels, not quantities) is meaningless! Nominal categories have no order (City: Delhi, Pune). Ordinal categories have meaningful rank but unequal gaps (Rating: Low, Medium, High). Discrete numerical variables take countable integers (bug count = 0, 1, 2). Continuous variables take any real number on an interval (temperature = 36.75 C).",
      classifications = listOf(
        DsClassificationItem("Nominal (Categorical)", "Unordered labels or groups; summarize using mode or bar counts.", "Blood Group (A, B, AB, O), Country."),
        DsClassificationItem("Ordinal (Categorical)", "Ordered ranks where intervals are not strictly equal.", "Course Grade (A, B, C), T-Shirt Size (S, M, L)."),
        DsClassificationItem("Discrete (Numerical)", "Countable whole numbers with gaps between values.", "Orders per customer, defect count."),
        DsClassificationItem("Continuous (Numerical)", "Measurable values over an unbroken real interval.", "Height (cm), latency (ms), salary.")
      ),
      syntax = """# Variable Type Mapping
Nominal -> Mode / One-Hot | Ordinal -> Median / Rank Encode | Continuous -> Mean / StdDev""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """schema = {
    "city": "Nominal",
    "satisfaction": "Ordinal",
    "items_in_cart": "Discrete",
    "checkout_seconds": "Continuous",
}
for col, dtype in schema.items():
    metric = "Mode" if dtype == "Nominal" else ("Median" if dtype == "Ordinal" else "Mean/Std")
    print(f"{col:<18} | {dtype:<10} | Metric: {metric}")""",
      secondaryLanguage = DsCodeLanguage.R,
      secondaryCode = """grade <- factor(c("Medium", "Low", "High"),
                levels = c("Low", "Medium", "High"),
                ordered = TRUE)
print(grade)
print(min(grade))""",
      expectedInput = "4 dataset columns spanning Nominal, Ordinal, Discrete, Continuous",
      expectedOutput = """city               | Nominal    | Metric: Mode
satisfaction       | Ordinal    | Metric: Median
items_in_cart      | Discrete   | Metric: Mean/Std
checkout_seconds   | Continuous | Metric: Mean/Std""",
      stepByStepExplanation = listOf(
        DsLineExplanation("schema = {...}", "Categorizes four e-commerce columns by measurement scale."),
        DsLineExplanation("metric = ...", "Matches each scale to its statistically valid central-tendency metric.")
      ),
      realWorldApplications = listOf(
        "Choosing histograms for continuous columns vs count plots for nominal categories.",
        "Encoding ordinal ratings numerically without breaking order."
      ),
      advantages = listOf("Prevents invalid math (like averaging IDs or colors)."),
      disadvantages = listOf("Misidentifying numeric IDs as continuous features causes subtle ML model bugs."),
      importantPoints = listOf(
        "Customer IDs and ZIP codes contain digits but are Nominal, NOT numerical quantities."
      ),
      practiceQuestions = listOf(
        "Classify: Phone Number, Exam Marks (0-100), Star Rating (1-5), Number of Siblings.",
        "In R, what parameter converts a categorical `factor()` into an ordinal variable?"
      ),
      mcq = DsLessonMcq(
        question = "A survey collects shirt sizes ('S', 'M', 'L', 'XL'). Which data type is this?",
        options = listOf("Continuous Numerical", "Nominal Categorical", "Ordinal Categorical", "Discrete Numerical"),
        correctIndex = 2,
        explanation = "Shirt sizes are categories with a natural order from smallest to largest, making them Ordinal."
      )
    ),

    // Topic 8
    DsLesson(
      id = "ds_t_08",
      number = 8,
      module = DsModule.FOUNDATIONS,
      level = DsLevel.BEGINNER,
      topicName = "Structured and Unstructured Data",
      introduction = "Real-world organizations store around 20% of data in neat SQL rows and 80% as text, images, audio, and nested JSON logs.",
      definition = "Structured data conforms to a rigid predefined tabular schema (rows and columns), whereas unstructured data lacks a fixed tabular schema; semi-structured data uses flexible tags/keys like JSON and XML.",
      detailedExplanation = "Relational databases (PostgreSQL, MySQL) store structured tables with enforced data types and fast SQL indexing. Semi-structured formats (JSON, YAML, CSV logs) carry self-describing field names without requiring identical columns in every object. Unstructured files—emails, support transcripts, medical X-rays, videos—require NLP embeddings, OCR, or Computer Vision to transform them into numerical vectors before classical ML can use them.",
      classifications = listOf(
        DsClassificationItem("Structured Data", "Fixed schema rows & columns in RDBMS / Spreadsheets.", "SQL `users(id INT, email VARCHAR)` table."),
        DsClassificationItem("Semi-Structured Data", "Self-describing hierarchical tags or key-value keys.", "REST API JSON payload `{user: 'Ana', tags: ['ML']}`."),
        DsClassificationItem("Unstructured Data", "Free-form files with no predefined tabular schema.", "PDFs, MP3 audio, JPEG photos, chat logs.")
      ),
      syntax = """# Parsing Semi-Structured JSON into Structured Fields
import json -> json.loads(raw_text) -> extract flat columns""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """import json

raw_log = '{"event":"search","user_id":42,"terms":["pandas","eda"]}'
parsed = json.loads(raw_log)
print("User ID:", parsed["user_id"])
print("First term:", parsed["terms"][0])
print("Term count:", len(parsed["terms"]))""",
      expectedInput = "JSON log string with nested 'terms' array",
      expectedOutput = """User ID: 42
First term: pandas
Term count: 2""",
      stepByStepExplanation = listOf(
        DsLineExplanation("import json", "Loads Python's standard JSON parser."),
        DsLineExplanation("parsed = json.loads(raw_log)", "Converts semi-structured JSON string into a Python dictionary."),
        DsLineExplanation("parsed['terms'][0]", "Extracts the nested search keyword into a flat field.")
      ),
      realWorldApplications = listOf(
        "Flattening clickstream JSON logs into warehouse tables for BI dashboards.",
        "Extracting key metrics from unstructured PDF invoices via OCR + NLP."
      ),
      advantages = listOf("Structured data enables fast SQL joins; unstructured data holds rich customer nuance."),
      disadvantages = listOf("Unstructured data needs heavy storage and specialized feature extraction (NLP/CNN)."),
      importantPoints = listOf(
        "Semi-structured formats (JSON, Parquet, Avro) bridge raw logs and analytical tables."
      ),
      practiceQuestions = listOf(
        "Give two examples each of structured, semi-structured, and unstructured data in an e-learning app.",
        "Parse a JSON string containing a nested price dictionary and compute a discounted total."
      ),
      mcq = DsLessonMcq(
        question = "Which category best describes an API response formatted as nested JSON objects?",
        options = listOf("Purely Binary", "Semi-Structured Data", "Fixed SQL Table", "Unreadable Metadata"),
        correctIndex = 1,
        explanation = "JSON uses self-describing keys and nested hierarchy without enforcing a rigid database table schema, making it semi-structured."
      )
    ),

    // Topic 9
    DsLesson(
      id = "ds_t_09",
      number = 9,
      module = DsModule.FOUNDATIONS,
      level = DsLevel.BEGINNER,
      topicName = "Data Collection",
      introduction = "High-performing analytics starts with reliable, unbiased, legally compliant data acquisition from internal and external sources.",
      definition = "Data collection is the systematic process of gathering raw observations from primary (experiments, surveys, sensors) and secondary (databases, APIs, public datasets) sources.",
      detailedExplanation = "Reliable collection guards against sampling bias—where the collected group does not represent the real population (for example, surveying only mobile app power users to estimate satisfaction for all users). Common engineering methods include SQL extracts, paginated REST API ingestion with rate-limit backoff, IoT telemetry streams, and Kaggle/UCI open repositories. Always record provenance (where, when, and how data was sampled).",
      classifications = listOf(
        DsClassificationItem("Primary Sources", "First-hand data collected for your specific study.", "In-app A/B checkout experiment, user survey."),
        DsClassificationItem("Secondary Sources", "Existing datasets collected previously for another purpose.", "Public census CSV, World Bank API, CRM database."),
        DsClassificationItem("Sampling Methods", "Random, Stratified (preserves class ratios), Cluster, Systematic.", "Stratified sample ensures rural & urban representation.")
      ),
      syntax = """# CSV Parsing / API Ingestion Pattern
import csv, io -> csv.DictReader(stream)""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """import csv, io

raw_csv = "student,city,score\nAsha,Pune,91\nRavi,Delhi,84\nMaya,Pune,95"
reader = csv.DictReader(io.StringIO(raw_csv))
rows = list(reader)
print("Rows collected:", len(rows))
pune_scores = [int(r["score"]) for r in rows if r["city"] == "Pune"]
print("Pune scores:", pune_scores)""",
      secondaryLanguage = DsCodeLanguage.R,
      secondaryCode = """df <- read.csv(text = "student,city,score\nAsha,Pune,91\nRavi,Delhi,84")
print(nrow(df))
print(df${'$'}student)""",
      expectedInput = "CSV text stream with 3 student rows",
      expectedOutput = """Rows collected: 3
Pune scores: [91, 95]""",
      stepByStepExplanation = listOf(
        DsLineExplanation("csv.DictReader(io.StringIO(raw_csv))", "Streams structured CSV text row-by-row using header column names."),
        DsLineExplanation("pune_scores = [...]", "Casts string score column to integer and filters by city.")
      ),
      realWorldApplications = listOf(
        "Ingesting daily weather API JSON feeds for retail demand forecasting.",
        "Sampling imbalanced fraud labels carefully via stratified sampling."
      ),
      advantages = listOf("Automated ingestion pipelines provide fresh, repeatable snapshots."),
      disadvantages = listOf("Selection bias or API schema changes can silently corrupt downstream charts."),
      importantPoints = listOf(
        "Always respect API terms of service, robots.txt, and user consent/GDPR before collecting external data.",
        "CSV files store all fields as text initially—always validate numeric types on read."
      ),
      practiceQuestions = listOf(
        "Why is Stratified Sampling preferred over Simple Random Sampling when 98% of transactions are genuine and 2% are fraud?",
        "Extend the CSV snippet to compute the average score across all rows."
      ),
      mcq = DsLessonMcq(
        question = "Why is Stratified Sampling useful when collecting training samples from an imbalanced dataset?",
        options = listOf(
          "It deletes all minority rows",
          "It preserves exact subgroup/class proportions in the sample",
          "It converts text into images",
          "It removes the need for SQL databases"
        ),
        correctIndex = 1,
        explanation = "Stratified sampling draws samples proportionally from each subgroup so rare classes are properly represented."
      )
    ),

    // Topic 10
    DsLesson(
      id = "ds_t_10",
      number = 10,
      module = DsModule.FOUNDATIONS,
      level = DsLevel.BEGINNER,
      topicName = "Data Storage",
      introduction = "Choosing the right storage format—CSV, JSON Lines, Feather, or columnar Parquet—determines pipeline read speed and cloud cost.",
      definition = "Data storage systems organize, compress, and serve datasets safely for structured tabular streams, hierarchical logs, or analytical object lakes.",
      detailedExplanation = "CSV and JSON Lines are universal interchange formats readable across every programming language, while Apache Parquet stores tabular data column-by-column so SUM/AVG scans read only required columns quickly with strong compression. Cloud Object Stores (Amazon S3, GCS) hold raw JSON, images, and Parquet datasets cheaply at petabyte scale.",
      classifications = listOf(
        DsClassificationItem("Row Formats (CSV / JSONL)", "Human-readable interchange formats great for ingestion APIs.", "orders_export.csv, telemetry.jsonl"),
        DsClassificationItem("Columnar Formats (Parquet / ORC)", "Compressed typed columns built for massive aggregations.", "analytics_events.parquet"),
        DsClassificationItem("Object Lakes & Versioned Tables", "Cloud storage combining multi-format files with Iceberg/Delta manifests.", "Cloud S3/GCS + Apache Iceberg / Delta.")
      ),
      syntax = """# Structured JSON & Tabular Serialization in Python
raw_rows -> json.dumps(...) -> sum(r['visits'] for r in records)""",
      primaryLanguage = DsCodeLanguage.PYTHON,
      primaryCode = """import json

records = [{"day": "Mon", "visits": 120}, {"day": "Tue", "visits": 180}]
serialized = json.dumps(records)
loaded = json.loads(serialized)
total = sum(row["visits"] for row in loaded)
print("Stored total visits:", total)""",
      secondaryLanguage = DsCodeLanguage.R,
      secondaryCode = """df <- data.frame(day = c("Mon", "Tue"), visits = c(120, 180))
cat("Stored total visits:", sum(df${'$'}visits), "\n")""",
      expectedInput = "Two daily telemetry records serialized and aggregated in memory",
      expectedOutput = "Stored total visits: 300",
      stepByStepExplanation = listOf(
        DsLineExplanation("json.dumps(records)", "Serializes structured Python dictionaries cleanly into JSON text."),
        DsLineExplanation("json.loads(serialized)", "Deserializes stored payloads back into typed records."),
        DsLineExplanation("sum(row['visits'] ...)", "Aggregates tabular metrics directly over loaded records.")
      ),
      realWorldApplications = listOf(
        "Streaming mobile telemetry into compressed Apache Parquet partitions on cloud object storage."
      ),
      advantages = listOf("Columnar formats like Parquet compress analytics data up to 5-10x smaller than CSV."),
      disadvantages = listOf("Unorganized Data Lakes turn into unsearchable 'Data Swamps' without metadata catalogs."),
      importantPoints = listOf(
        "Prefer JSON Lines (.jsonl) over nested JSON arrays when streaming log batches.",
        "Prefer Parquet over CSV for large tabular datasets to keep data types and reduce file size."
      ),
      practiceQuestions = listOf(
        "Explain one major advantage of columnar Parquet files over plain CSV files.",
        "Filter the Python records list to sum visits only where `visits > 150`."
      ),
      mcq = DsLessonMcq(
        question = "Which columnar file format is widely preferred over CSV in Data Science for fast compression and schema preservation?",
        options = listOf("Apache Parquet", "Plain TXT", "BMP Image", "HTML Table"),
        correctIndex = 0,
        explanation = "Apache Parquet stores data column-by-column with schema metadata and high compression, making analytics dramatically faster than CSV."
      )
    )
  )
}
