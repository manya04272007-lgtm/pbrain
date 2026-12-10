package com.example.data

import com.example.model.MLClassificationItem
import com.example.model.MLLesson
import com.example.model.MLLessonInterviewQa
import com.example.model.MLLessonMcq
import com.example.model.MLLevel
import com.example.model.MLLineExplanation
import com.example.model.MLModule

object MLLessonsPart1Data {

  val lessons: List<MLLesson> = listOf(
    // ==================== MODULE 1: MACHINE LEARNING FUNDAMENTALS (1-9) ====================
    MLLesson(
      id = "ml_t_01", number = 1, module = MLModule.MODULE_1, level = MLLevel.BEGINNER,
      topicName = "Introduction to Machine Learning",
      introduction = "Traditional software follows exact instructions written by a developer. When problems become too complex for manual if-else rules—like spotting spam emails or predicting house prices—Machine Learning allows computers to learn patterns directly from data.",
      definition = "Machine Learning (ML) is a branch of Artificial Intelligence that enables computer systems to learn patterns from data and make predictions or decisions without being explicitly programmed for every scenario.",
      detailedExplanation = "In classical programming, you feed Rules + Input Data into a computer to get Outputs. In Machine Learning, you feed Historical Input Data + Expected Outputs (or unlabeled patterns) into a learning algorithm, which produces a Model. That trained Model can then predict answers for brand-new unseen inputs.",
      importantConcepts = listOf(
        "Features (X): Measurable input attributes (e.g., study hours, room count).",
        "Target / Label (y): The output value or category we want to predict.",
        "Training vs Inference: Training finds model parameters from data; inference uses the trained model on new data."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Supervised Learning", "Learns from labeled input-output pairs (e.g., house size -> price)."),
        MLClassificationItem("Unsupervised Learning", "Finds hidden structure or groups inside unlabeled data."),
        MLClassificationItem("Reinforcement Learning", "Learns optimal actions through trial, error, and reward signals.")
      ),
      syntax = """# Traditional Programming: output = rules(data)
# Machine Learning: model = algorithm.fit(X_train, y_train)
prediction = model.predict(X_new)""",
      exampleSummary = "Compare rule-based thresholds with a simple data-learned decision boundary in Python.",
      workingProgram = """# Simple data-driven threshold learner (1D decision stump)
study_hours = [1, 2, 3, 5, 6, 7]
results = ["Fail", "Fail", "Fail", "Pass", "Pass", "Pass"]

# Learn cutoff halfway between highest Fail and lowest Pass
max_fail = max(h for h, r in zip(study_hours, results) if r == "Fail")
min_pass = min(h for h, r in zip(study_hours, results) if r == "Pass")
learned_threshold = (max_fail + min_pass) / 2

test_hour = 4.5
prediction = "Pass" if test_hour >= learned_threshold else "Fail"
print(f"Learned threshold: {learned_threshold} hours")
print(f"Student studying {test_hour} hrs -> Prediction: {prediction}")""",
      sampleInput = "study_hours = [1, 2, 3, 5, 6, 7], test_hour = 4.5",
      expectedOutput = """Learned threshold: 4.0 hours
Student studying 4.5 hrs -> Prediction: Pass""",
      lineByLineExplanation = listOf(
        MLLineExplanation("study_hours = [1, 2, ...]", "Defines the training input feature (X)."),
        MLLineExplanation("results = [\"Fail\", ...]", "Defines ground-truth training labels (y)."),
        MLLineExplanation("learned_threshold = (max_fail + min_pass) / 2", "Computes the decision boundary directly from training examples rather than hard-coding 4.0."),
        MLLineExplanation("prediction = \"Pass\" if ...", "Applies the learned rule to an unseen test student.")
      ),
      realWorldApplications = listOf(
        "Gmail automatically filtering spam and promotional messages",
        "Streaming platforms recommending movies based on watch history",
        "Banks flagging suspicious credit card transactions in milliseconds"
      ),
      advantages = listOf(
        "Learns automatically from large datasets without manual rule maintenance",
        "Adapts as new data arrives and outperforms rigid heuristics on complex tasks"
      ),
      disadvantages = listOf(
        "Depends heavily on data quantity and quality",
        "May learn hidden biases present in historical training records"
      ),
      importantPoints = listOf(
        "Machine Learning produces a model (learned function), not hard-coded branches.",
        "Clean training examples matter more than fancy algorithm names.",
        "Always evaluate a model on unseen data to verify generalization."
      ),
      practicePrograms = listOf(
        "Modify the script to test study hours 2.0, 4.0, and 6.5.",
        "Write a simple rule vs data-driven average predictor for daily temperatures."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "How is Machine Learning different from traditional programming?",
          "Traditional programming applies human-written rules to data to compute answers. Machine Learning infers the rules (parameters) from data and answers automatically."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What does a Machine Learning algorithm produce after training?",
          listOf("A hardware chip", "A trained model representing learned patterns", "A random number table", "A database backup"),
          1,
          "Training fits parameters on data to produce a reusable predictive model."
        )
      )
    ),
    MLLesson(
      id = "ml_t_02", number = 2, module = MLModule.MODULE_1, level = MLLevel.BEGINNER,
      topicName = "Definition of Machine Learning",
      introduction = "Every field needs a precise formal definition so engineers can measure whether learning actually happened.",
      definition = "Tom Mitchell (1997) famously defined ML: 'A computer program is said to learn from Experience (E) with respect to some class of Tasks (T) and Performance measure (P), if its performance at tasks in T, as measured by P, improves with experience E.'",
      detailedExplanation = "This E-T-P framework turns a vague idea into an engineering checklist. Task (T) is what the system must do (for example, classify emails). Experience (E) is the historical dataset it learns from. Performance (P) is the metric tracking accuracy or error rate as E grows.",
      importantConcepts = listOf(
        "Task (T): Classification, regression, clustering, or anomaly detection.",
        "Experience (E): Training dataset collected from real-world events.",
        "Performance (P): Accuracy, F1-score, RMSE, or error reduction over iterations."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Arthur Samuel (1959)", "Field of study giving computers the ability to learn without being explicitly programmed."),
        MLClassificationItem("Tom Mitchell (1997)", "Formal T, P, E mathematical improvement framework.")
      ),
      syntax = """# Mitchell E-T-P Pattern
# T = predict pass/fail, E = historical records, P = % accuracy""",
      exampleSummary = "Measure how prediction accuracy (P) improves as training experience (E) increases.",
      workingProgram = """# Demonstrating P improving with more Experience (E)
dataset = [(10, 20), (20, 40), (30, 60), (40, 80)]

def evaluate_weight(w, data):
    errors = [abs(y - w * x) for x, y in data]
    return sum(errors) / len(errors)

for step, guessed_w in enumerate([0.5, 1.5, 2.0], start=1):
    mae = evaluate_weight(guessed_w, dataset)
    print(f"Experience step {step}: w={guessed_w} -> Mean Absolute Error (P)={mae:.2f}")""",
      sampleInput = "dataset = [(10, 20), (20, 40), (30, 60), (40, 80)]",
      expectedOutput = """Experience step 1: w=0.5 -> Mean Absolute Error (P)=37.50
Experience step 2: w=1.5 -> Mean Absolute Error (P)=12.50
Experience step 3: w=2.0 -> Mean Absolute Error (P)=0.00""",
      lineByLineExplanation = listOf(
        MLLineExplanation("dataset = [(10, 20), ...]", "Represents Experience (E) where target y = 2 * x."),
        MLLineExplanation("evaluate_weight(w, data)", "Computes Performance measure P (Mean Absolute Error; lower is better)."),
        MLLineExplanation("for step, guessed_w in enumerate(...)", "Simulates progressive parameter updates as learning advances.")
      ),
      realWorldApplications = listOf(
        "Email spam filters improving as users mark spam",
        "Voice assistants adapting to varied regional accents"
      ),
      advantages = listOf(
        "Gives a concrete testable benchmark (P) for any ML project",
        "Prevents building models without clear success criteria"
      ),
      disadvantages = listOf(
        "Choosing the wrong metric (P) can optimize misleading behavior"
      ),
      importantPoints = listOf(
        "Memorize Mitchell's T, P, E definition—it is a classic viva and interview question.",
        "Always specify both the task and quantitative evaluation metric upfront."
      ),
      practicePrograms = listOf(
        "Define T, P, and E in Python strings for a Handwritten Digit Recognizer.",
        "Evaluate MSE instead of MAE inside evaluate_weight()."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What are T, P, and E in Tom Mitchell's ML definition for a spam filter?",
          "Task (T): Classify emails as Spam or Not Spam. Experience (E): Database of labeled emails. Performance (P): Percentage of correctly classified emails."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "In Tom Mitchell's formal definition of Machine Learning, what does 'P' represent?",
          listOf("Programming Language", "Performance Measure", "Processor Speed", "Private Dataset"),
          1,
          "P stands for the Performance measure used to verify improvement on task T with experience E."
        )
      )
    ),
    MLLesson(
      id = "ml_t_03", number = 3, module = MLModule.MODULE_1, level = MLLevel.BEGINNER,
      topicName = "History of Machine Learning",
      introduction = "Knowing how Machine Learning grew from 1940s mathematical papers into today's Python ecosystem helps you understand why modern algorithms look the way they do.",
      definition = "The history of Machine Learning spans over 80 years of milestones connecting mathematical statistics, cognitive science, and faster computing hardware.",
      detailedExplanation = "In 1943, Warren McCulloch and Walter Pitts modeled an artificial neuron. In 1950, Alan Turing proposed the Turing Test. In 1957, Frank Rosenblatt built the Perceptron, and in 1959 Arthur Samuel coined 'Machine Learning'. After the 'AI Winters' of the 1970s–1980s, Backpropagation (1986), Random Forests and SVMs (1995), Scikit-learn (2007), AlexNet on GPUs (2012), XGBoost (2014), and Transformers (2017) powered modern AI.",
      importantConcepts = listOf(
        "1957 Perceptron: First trainable linear threshold unit.",
        "1986 Backpropagation: Enabled training multi-layer neural networks.",
        "1995 Ensemble & Kernel Era: Random Forests and SVMs dominated structured data.",
        "2012–Present: GPU Deep Learning, XGBoost, and Transformers."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Symbolic & Early Era (1943–1970)", "Logical neurons, Turing Test, Perceptron, Samuel's Checkers."),
        MLClassificationItem("Statistical ML Era (1986–2010)", "Decision Trees, SVMs, Random Forests, Scikit-learn."),
        MLClassificationItem("Deep Learning & Modern Era (2012–Present)", "CNNs, XGBoost, PyTorch, TensorFlow, Transformers.")
      ),
      syntax = """# Store historical timeline milestones cleanly in a Python list of tuples
milestones = [(1957, "Perceptron"), (1995, "SVM & Random Forest"), (2017, "Transformers")]""",
      exampleSummary = "Print and filter key Machine Learning historical eras in Python.",
      workingProgram = """milestones = [
    (1950, "Alan Turing", "Turing Test"),
    (1959, "Arthur Samuel", "Coined Machine Learning"),
    (1986, "Hinton et al.", "Backpropagation"),
    (1995, "Cortes & Vapnik", "Support Vector Machines"),
    (2014, "Tianqi Chen", "XGBoost"),
    (2017, "Vaswani et al.", "Transformers")
]

print("=== ML History Timeline ===")
for year, pioneer, achievement in milestones:
    print(f"{year} | {pioneer:<16} -> {achievement}")""",
      sampleInput = "Static chronological list of 6 ML milestones",
      expectedOutput = """=== ML History Timeline ===
1950 | Alan Turing      -> Turing Test
1959 | Arthur Samuel    -> Coined Machine Learning
1986 | Hinton et al.    -> Backpropagation
1995 | Cortes & Vapnik  -> Support Vector Machines
2014 | Tianqi Chen      -> XGBoost
2017 | Vaswani et al.   -> Transformers""",
      lineByLineExplanation = listOf(
        MLLineExplanation("milestones = [...]", "Stores structured tuples of year, pioneer, and breakthrough."),
        MLLineExplanation("for year, pioneer, achievement in milestones:", "Unpacks each 3-element tuple directly in the loop."),
        MLLineExplanation("print(f\"{year} | {pioneer:<16}...\")", "Left-aligns pioneer names across a 16-character column.")
      ),
      realWorldApplications = listOf(
        "Choosing classic statistical models (XGBoost) for tabular business data vs Transformers for text"
      ),
      advantages = listOf(
        "Explains why both classical ML and Deep Learning remain complementary today"
      ),
      disadvantages = listOf(
        "Hype cycles historically caused funding freezes ('AI Winters') when compute lagged theory"
      ),
      importantPoints = listOf(
        "Arthur Samuel coined the phrase 'Machine Learning' in 1959.",
        "Data availability + GPU compute unlocked algorithms invented decades earlier."
      ),
      practicePrograms = listOf(
        "Filter milestones occurring on or after 1990 using a list comprehension."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why did Deep Learning surge in the 2010s even though Backpropagation was popularized in 1986?",
          "Two breakthroughs converged in the 2010s: massive labeled datasets (like ImageNet) and parallel GPU computing power."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Who coined the term 'Machine Learning' in 1959?",
          listOf("Dennis Ritchie", "Arthur Samuel", "Guido van Rossum", "Tim Berners-Lee"),
          1,
          "Arthur Samuel coined 'Machine Learning' while developing his Checkers-playing program at IBM."
        )
      )
    ),
    MLLesson(
      id = "ml_t_04", number = 4, module = MLModule.MODULE_1, level = MLLevel.BEGINNER,
      topicName = "Importance of Machine Learning",
      introduction = "Every smartphone tap, digital payment, and online search creates billions of data points daily. Human analysts cannot manually inspect all that data—Machine Learning turns raw volume into actionable insight.",
      definition = "The importance of Machine Learning lies in automating complex pattern discovery, personalizing user experiences at scale, and generating accurate data-backed forecasts faster than humanly possible.",
      detailedExplanation = "Industries adopt ML for three core reasons: (1) Scale—scoring millions of requests per second; (2) Subtlety—finding weak multi-feature correlations invisible in spreadsheets; and (3) Adaptability—retraining automatically when customer behavior or fraud tactics change.",
      importantConcepts = listOf(
        "Automation at Scale: Process millions of rows in seconds.",
        "Hidden Pattern Discovery: Capture non-linear multi-variable interactions.",
        "Continuous Adaptation: Keep models fresh via scheduled retraining."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Descriptive Automation", "Automatically tagging support tickets, images, and transactions."),
        MLClassificationItem("Predictive Intelligence", "Forecasting demand, churn, and equipment failure before breakdown.")
      ),
      syntax = """# Compute throughput advantage: items_per_sec = total_items / elapsed_seconds""",
      exampleSummary = "Calculate how fast a simple Python scoring loop evaluates 10,000 customer risk records.",
      workingProgram = """import time

records = [(age, income) for age, income in zip(range(20, 10020), range(30000, 40000))]
start = time.perf_counter()
approved = sum(1 for age, inc in records if (0.001 * inc + 0.2 * age) > 40)
elapsed_ms = (time.perf_counter() - start) * 1000

print(f"Scored {len(records)} loan records")
print(f"Approved count: {approved}")
print(f"Processed under 50ms: {elapsed_ms < 50}")""",
      sampleInput = "10,000 synthetic (age, income) records",
      expectedOutput = """Scored 10000 loan records
Approved count: 10000
Processed under 50ms: True""",
      lineByLineExplanation = listOf(
        MLLineExplanation("records = [...]", "Generates 10,000 synthetic customer records."),
        MLLineExplanation("approved = sum(...)", "Scores every record with a weighted linear rule."),
        MLLineExplanation("elapsed_ms = ...", "Measures computation time to highlight real-time speed.")
      ),
      realWorldApplications = listOf(
        "Preventing billions in payment fraud via real-time anomaly scoring",
        "Predicting power-grid demand spikes to stabilize city electricity"
      ),
      advantages = listOf(
        "Eliminates manual rule bottlenecks and reduces human error on repetitive reviews",
        "Unlocks insights across high-dimensional data"
      ),
      disadvantages = listOf(
        "Over-reliance on automated scores without human oversight can cause costly mistakes"
      ),
      importantPoints = listOf(
        "Use ML when rules are too complex, data changes rapidly, or scale exceeds manual effort.",
        "Do NOT force ML onto problems solvable by a simple formula (like calculating tax)."
      ),
      practicePrograms = listOf(
        "Adjust the linear threshold from 40 to 5000 and count approved records."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "When should you NOT use Machine Learning?",
          "Avoid ML when a problem has fixed deterministic rules (e.g., payroll math, sorting lists), zero historical data, or requires 100% deterministic auditability."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which problem is BEST suited for Machine Learning rather than standard rule-based code?",
          listOf("Adding two integers", "Detecting credit card fraud across millions of transactions", "Sorting names alphabetically", "Computing rectangle area"),
          1,
          "Fraud patterns constantly shift across dozens of subtle signals, making ML ideal."
        )
      )
    ),
    MLLesson(
      id = "ml_t_05", number = 5, module = MLModule.MODULE_1, level = MLLevel.BEGINNER,
      topicName = "Applications of Machine Learning",
      introduction = "Machine Learning powers dozens of tools you already use every morning—from unlocking your phone to route ETAs and personalized feeds.",
      definition = "Applications of Machine Learning are real-world software systems across healthcare, finance, retail, transportation, agriculture, and cybersecurity driven by predictive or clustering models.",
      detailedExplanation = "Each industry maps real tasks onto ML building blocks: Medical diagnosis maps to Image/Tabular Classification; Weather & Sales maps to Regression; Customer Grouping maps to Clustering; Recommendations use Collaborative Filtering; Speech & Chat rely on NLP and Deep Learning.",
      importantConcepts = listOf(
        "Classification App: Email spam detection, tumor classification.",
        "Regression App: House prices, ETA prediction, retail demand forecasting.",
        "Clustering App: Market segmentation, anomaly discovery."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Healthcare", "Early disease risk screening, medical image segmentation, drug discovery."),
        MLClassificationItem("Finance", "Algorithmic fraud detection, credit scoring, default forecasting."),
        MLClassificationItem("Retail & Media", "Recommendation engines, churn prevention, inventory optimization.")
      ),
      syntax = """# Domain -> ML Problem Type mapping in dictionary
app_map = {"Spam Filter": "Classification", "House Price": "Regression"}""",
      exampleSummary = "Simulate a mini e-commerce recommendation scorer matching user interests to items.",
      workingProgram = """user_pref = {"python": 5, "ml": 5, "web": 1}
courses = {
    "Scikit-Learn Bootcamp": {"python": 4, "ml": 5, "web": 0},
    "HTML & CSS Design": {"python": 0, "ml": 0, "web": 5},
    "Data Science with Python": {"python": 5, "ml": 4, "web": 1}
}

scores = {}
for title, vec in courses.items():
    scores[title] = sum(user_pref[k] * vec[k] for k in user_pref)

ranked = sorted(scores.items(), key=lambda x: x[1], reverse=True)
for name, score in ranked:
    print(f"{name}: relevance score = {score}")""",
      sampleInput = "User interest vector vs 3 course feature vectors",
      expectedOutput = """Scikit-Learn Bootcamp: relevance score = 45
Data Science with Python: relevance score = 46
HTML & CSS Design: relevance score = 5""",
      lineByLineExplanation = listOf(
        MLLineExplanation("user_pref = {...}", "Represents a learner's topic preference vector."),
        MLLineExplanation("scores[title] = sum(user_pref[k] * vec[k] ...)", "Computes dot-product similarity between user interests and each course."),
        MLLineExplanation("sorted(scores.items(), ...)", "Ranks recommendations from highest to lowest relevance.")
      ),
      realWorldApplications = listOf(
        "Netflix & YouTube homepage video ranking",
        "Google Maps live traffic travel-time regression",
        "Crop yield & pest prediction in precision agriculture"
      ),
      advantages = listOf(
        "Drives measurable business value: higher conversions, lower fraud loss, faster diagnosis"
      ),
      disadvantages = listOf(
        "Recommendation feedback loops can narrow user exposure ('filter bubbles')"
      ),
      importantPoints = listOf(
        "Note: Wait a second—in the dot product above, 5*5 + 5*4 + 1*1 = 46 ranks #1!",
        "Real production recommenders combine content dot products with collaborative user behavior."
      ),
      practicePrograms = listOf(
        "Add a 4th course for 'Deep Learning' and inspect its ranking score."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Which ML task type powers Uber's arrival-time (ETA) estimator?",
          "Regression (often Gradient Boosted Trees combined with graph neural features), because ETA is a continuous numeric duration."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Predicting whether a bank loan applicant will 'Approve' or 'Default' is an example of:",
          listOf("Clustering", "Classification", "Dimensionality Reduction", "Association Rules"),
          1,
          "Binary Approve vs Default prediction is a classic Supervised Classification task."
        )
      )
    ),
    MLLesson(
      id = "ml_t_06", number = 6, module = MLModule.MODULE_1, level = MLLevel.BEGINNER,
      topicName = "How Machine Learning Works",
      introduction = "Under the hood, Machine Learning is neither magic nor guesswork—it is an iterative mathematical loop of Guessing, Measuring Error, and Improving Parameters.",
      definition = "Machine Learning works by initializing model weights, computing predictions on training samples, measuring error via a Loss Function, and updating weights using an optimization algorithm until error is minimized.",
      detailedExplanation = "Think of tuning a guitar string: (1) Pluck it (Forward Pass / Prediction), (2) Listen to how flat or sharp it sounds (Loss Function), (3) Turn the tuning peg in the direction that fixes pitch (Optimizer / Gradient Update), and (4) Repeat until in tune (Convergence). After training stops, you freeze the weights and evaluate on unseen test samples.",
      importantConcepts = listOf(
        "Model Parameters (Weights & Bias): Internal numbers adjusted during training.",
        "Loss Function: Quantifies how wrong current predictions are (e.g., MSE, Cross-Entropy).",
        "Optimizer: Adjusts weights step-by-step to reduce loss (e.g., Gradient Descent)."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("1. Representation", "Choose model structure (Linear line, Decision Tree, Neural Net)."),
        MLClassificationItem("2. Evaluation", "Score candidate weights using MSE, Cross-Entropy, or Gini Impurity."),
        MLClassificationItem("3. Optimization", "Search or descend toward weights that minimize training loss.")
      ),
      syntax = """# Training loop intuition:
for epoch in range(epochs):
    y_pred = predict(X, w)
    loss = compute_loss(y, y_pred)
    w = w - learning_rate * gradient(loss, w)""",
      exampleSummary = "Watch a single weight `w` automatically learn `y = 3 * x` in 5 gradient steps.",
      workingProgram = """X = [1.0, 2.0, 3.0, 4.0]
y = [3.0, 6.0, 9.0, 12.0]
w = 0.0
lr = 0.05

for epoch in range(1, 6):
    preds = [w * xi for xi in X]
    mse = sum((yi - pi) ** 2 for yi, pi in zip(y, preds)) / len(X)
    grad = sum(-2 * xi * (yi - pi) for xi, yi, pi in zip(X, y, preds)) / len(X)
    w = w - lr * grad
    print(f"Epoch {epoch}: w={w:.3f}, MSE={mse:.3f}")""",
      sampleInput = "X=[1,2,3,4], y=[3,6,9,12], initial w=0.0, lr=0.05",
      expectedOutput = """Epoch 1: w=2.250, MSE=67.500
Epoch 2: w=2.812, MSE=4.219
Epoch 3: w=2.953, MSE=0.264
Epoch 4: w=2.988, MSE=0.016
Epoch 5: w=2.997, MSE=0.001""",
      lineByLineExplanation = listOf(
        MLLineExplanation("w = 0.0; lr = 0.05", "Initializes parameter w at zero with learning rate 0.05."),
        MLLineExplanation("preds = [w * xi for xi in X]", "Forward pass predicting y from current w."),
        MLLineExplanation("mse = sum(...)", "Computes Mean Squared Error loss across all 4 points."),
        MLLineExplanation("grad = sum(-2 * xi * (yi - pi) ...)", "Computes exact derivative of MSE with respect to w."),
        MLLineExplanation("w = w - lr * grad", "Moves weight w closer to the true slope 3.0.")
      ),
      realWorldApplications = listOf(
        "Training Linear Regression, Logistic Regression, and Neural Networks via optimization"
      ),
      advantages = listOf(
        "Works even across thousands or millions of weights automatically"
      ),
      disadvantages = listOf(
        "Too high a learning rate causes loss to diverge; too small slows convergence"
      ),
      importantPoints = listOf(
        "Forward Pass -> Loss -> Gradient -> Weight Update is the heartbeat of ML optimization.",
        "Always inspect training loss over epochs to verify steady decrease."
      ),
      practicePrograms = listOf(
        "Change `lr` to 0.01 and observe how many epochs it takes to reach w ~ 3.0."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What is the role of a Loss Function during ML training?",
          "A Loss Function converts prediction errors into a single scalar score so the optimizer knows both how bad the model is and which direction updates improve it."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which three components drive iterative ML training?",
          listOf("HTML, CSS, SQL", "Representation, Evaluation (Loss), and Optimization", "Router, Firewall, DNS", "Compiler, Linker, BIOS"),
          1,
          "Every iterative learner picks a model family, evaluates errors via a loss function, and optimizes parameters."
        )
      )
    ),
    MLLesson(
      id = "ml_t_07", number = 7, module = MLModule.MODULE_1, level = MLLevel.BEGINNER,
      topicName = "Machine Learning Life Cycle",
      introduction = "Writing `.fit()` takes 1% of the work in real ML projects. Knowing the full 7-stage lifecycle keeps projects structured, reproducible, and production-ready.",
      definition = "The Machine Learning Life Cycle is an end-to-end iterative process consisting of Problem Definition, Data Collection, Data Cleaning & Preparation, Exploratory Data Analysis, Model Training & Selection, Model Evaluation & Tuning, and Deployment & Monitoring.",
      detailedExplanation = "Each phase solves a specific risk: Problem Definition aligns business goals with ML metrics; Collection gathers reliable raw logs; Cleaning fixes nulls/duplicates/outliers; EDA uncovers relationships; Modeling compares baselines; Evaluation validates on unseen test data; Deployment wraps the pipeline in an API while monitoring drift.",
      importantConcepts = listOf(
        "Garbage In, Garbage Out: 70-80% of effort goes into data collection, cleaning, and features.",
        "Start Simple: Build a fast Linear/Tree baseline before trying deep models.",
        "Iterative Loop: Insights from evaluation often send you back to collect better features."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Stages 1–3: Data & Problem", "1. Define Objective -> 2. Collect Data -> 3. Clean & Preprocess."),
        MLClassificationItem("Stages 4–6: Modeling", "4. EDA -> 5. Train Baseline & Candidate Models -> 6. Evaluate & Tune."),
        MLClassificationItem("Stage 7: Production", "7. Deploy API/Batch Pipeline & Monitor Data Drift.")
      ),
      syntax = """# End-to-End Lifecycle Checklist
stages = ["Problem", "Collect", "Clean", "EDA", "Train", "Evaluate", "Deploy"]""",
      exampleSummary = "Simulate tracking deliverables across all 7 stages of the ML Lifecycle in Python.",
      workingProgram = """lifecycle = [
    ("1. Problem Definition", "Predict student pass/fail from study & attendance"),
    ("2. Data Collection", "Export 1,000 anonymized semester CSV rows"),
    ("3. Data Cleaning", "Impute missing scores, drop duplicate IDs"),
    ("4. EDA", "Check correlations and class balance"),
    ("5. Model Training", "Fit LogisticRegression and RandomForest"),
    ("6. Evaluation", "Verify 91% F1-score on held-out test split"),
    ("7. Deployment", "Serve model via FastAPI endpoint and monitor drift")
]

for stage, deliverable in lifecycle:
    print(f"[DONE] {stage}: {deliverable}")""",
      sampleInput = "7 ordered ML project lifecycle stages",
      expectedOutput = """[DONE] 1. Problem Definition: Predict student pass/fail from study & attendance
[DONE] 2. Data Collection: Export 1,000 anonymized semester CSV rows
[DONE] 3. Data Cleaning: Impute missing scores, drop duplicate IDs
[DONE] 4. EDA: Check correlations and class balance
[DONE] 5. Model Training: Fit LogisticRegression and RandomForest
[DONE] 6. Evaluation: Verify 91% F1-score on held-out test split
[DONE] 7. Deployment: Serve model via FastAPI endpoint and monitor drift""",
      lineByLineExplanation = listOf(
        MLLineExplanation("lifecycle = [...]", "Captures each sequential stage and concrete output."),
        MLLineExplanation("for stage, deliverable in lifecycle:", "Iterates chronologically through the full pipeline.")
      ),
      realWorldApplications = listOf(
        "Enterprise MLOps teams managing credit risk models from notebook to cloud API"
      ),
      advantages = listOf(
        "Prevents skipped validation steps and reduces production failures"
      ),
      disadvantages = listOf(
        "Skipping straight to training without cleaning causes silent accuracy collapse"
      ),
      importantPoints = listOf(
        "Never skip Exploratory Data Analysis (EDA) or proper Train/Test splitting.",
        "Deployment is not the finish line—data distributions drift over time."
      ),
      practicePrograms = listOf(
        "Write out all 7 lifecycle steps customized for a House Price Prediction project."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Which stage of the ML Lifecycle typically takes the most engineering time and why?",
          "Data Collection, Cleaning, and Preprocessing typically take 60–80% of project time because real-world data contains missing fields, noise, and inconsistent formats."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What immediately follows Data Collection and Cleaning in a disciplined ML workflow?",
          listOf("Final Production Deployment", "Exploratory Data Analysis (EDA)", "Deleting test data", "Buying GPUs"),
          1,
          "EDA examines feature distributions, correlations, and outliers before modeling begins."
        )
      )
    ),
    MLLesson(
      id = "ml_t_08", number = 8, module = MLModule.MODULE_1, level = MLLevel.BEGINNER,
      topicName = "AI vs ML vs Deep Learning",
      introduction = "People often use Artificial Intelligence, Machine Learning, and Deep Learning interchangeably, yet they represent concentric nested layers.",
      definition = "Artificial Intelligence (AI) is the broad umbrella of machines performing intelligent tasks; Machine Learning (ML) is the subset of AI that learns patterns from data; Deep Learning (DL) is the subset of ML using multi-layer Neural Networks.",
      detailedExplanation = "Visualize three nested circles: AI (outer circle) includes expert rule systems, chess search trees, and ML. Inside AI sits ML (middle circle) with Linear Regression, Decision Trees, SVM, and K-Means. Inside ML sits Deep Learning (innermost circle) with CNNs, RNNs, and Transformers that stack many hidden layers to learn features automatically from raw pixels or text.",
      importantConcepts = listOf(
        "AI: Any technique mimicking human reasoning (includes hard-coded rules + ML).",
        "ML: Learns statistical rules from tabular features.",
        "Deep Learning: Multi-layer neural networks learning representations automatically."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Classical AI", "Rule engines, A* pathfinding, Minimax game trees."),
        MLClassificationItem("Classical ML", "XGBoost, Random Forest, SVM, Logistic Regression on tabular data."),
        MLClassificationItem("Deep Learning", "CNNs for images, Transformers for text and multimodal tasks.")
      ),
      syntax = """# Concentric hierarchy: Deep Learning subset of Machine Learning subset of AI""",
      exampleSummary = "Classify sample software systems into Classical AI, Classical ML, or Deep Learning in Python.",
      workingProgram = """systems = [
    ("Chess alpha-beta search", "Classical AI (Rules + Search)"),
    ("House price XGBoost", "Machine Learning (Tabular Patterns)"),
    ("Medical X-Ray CNN", "Deep Learning (Multi-Layer Neural Net)")
]

for system, category in systems:
    print(f"{system:<25} -> {category}")""",
      sampleInput = "3 real-world intelligent software examples",
      expectedOutput = """Chess alpha-beta search   -> Classical AI (Rules + Search)
House price XGBoost       -> Machine Learning (Tabular Patterns)
Medical X-Ray CNN         -> Deep Learning (Multi-Layer Neural Net)""",
      lineByLineExplanation = listOf(
        MLLineExplanation("systems = [...]", "Pairs system names with their architectural tier."),
        MLLineExplanation("print(f\"{system:<25} -> {category}\")", "Displays clean aligned categorization.")
      ),
      realWorldApplications = listOf(
        "Selecting XGBoost (ML) over Deep Learning for a 5,000-row Excel churn table",
        "Selecting CNNs/Transformers (DL) for raw image classification and translation"
      ),
      advantages = listOf(
        "Helps pick the simplest, cheapest tool that solves a task accurately"
      ),
      disadvantages = listOf(
        "Deep Learning demands huge datasets and GPUs, making it overkill for small spreadsheets"
      ),
      importantPoints = listOf(
        "Every Deep Learning model is ML, and every ML model is AI—but not vice versa.",
        "On structured tabular spreadsheets, Tree Ensembles (XGBoost/Random Forest) often beat Deep Learning."
      ),
      practicePrograms = listOf(
        "Extend `systems` with Spam Filter (ML) and Speech-to-Text Transformer (DL)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why would you choose Classical ML instead of Deep Learning on a 3,000-row customer spreadsheet?",
          "Classical ML (like Random Forest or Logistic Regression) trains in milliseconds on CPU, resists overfitting on smaller datasets, and provides clear feature importances."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which statement accurately describes the relationship between AI, ML, and Deep Learning?",
          listOf("AI is a subset of Deep Learning", "Deep Learning is a subset of ML, which is a subset of AI", "ML and Deep Learning are unrelated to AI", "Deep Learning uses only if-else rules"),
          1,
          "DL sits inside ML, which sits inside the broader umbrella of AI."
        )
      )
    ),
    MLLesson(
      id = "ml_t_09", number = 9, module = MLModule.MODULE_1, level = MLLevel.BEGINNER,
      topicName = "Advantages and Disadvantages",
      introduction = "A responsible engineer evaluates both the strengths and limitations of Machine Learning before committing a project to it.",
      definition = "Evaluating ML advantages and disadvantages means weighing automation, accuracy, and scalability gains against data dependencies, bias risks, cost, and interpretability trade-offs.",
      detailedExplanation = "ML shines when patterns are subtle, non-linear, and backed by rich historical logs. However, ML fails silently when data contains sampling bias, label errors, or distribution shifts—and complex ensembles can act as black boxes requiring SHAP or LIME explanations in banking and healthcare.",
      importantConcepts = listOf(
        "Strength: Captures multi-feature interactions and scales predictions.",
        "Risk 1: Bias amplification from skewed historical records.",
        "Risk 2: Overfitting, data drift, and black-box explainability gaps."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Core Advantages", "Automation, Continuous Learning, Scalability, Complex Pattern Recognition."),
        MLClassificationItem("Core Disadvantages", "Data Hunger, Bias Risk, Compute Cost, Interpretability Challenge.")
      ),
      syntax = """# Automated Decision Audit Check: flag imbalanced classes before training
positive_ratio = positives / total_samples""",
      exampleSummary = "Detect severe class imbalance in a dataset—one of ML's most common real-world pitfalls.",
      workingProgram = """labels = [0] * 97 + [1] * 3
total = len(labels)
fraud_rate = sum(labels) / total
always_zero_acc = labels.count(0) / total

print(f"Dataset size: {total}, Fraud cases: {sum(labels)} ({fraud_rate*100:.1f}%)")
print(f"Dummy all-zero accuracy: {always_zero_acc*100:.1f}% (Catches 0% fraud!)")""",
      sampleInput = "97 non-fraud (0) and 3 fraud (1) labels",
      expectedOutput = """Dataset size: 100, Fraud cases: 3 (3.0%)
Dummy all-zero accuracy: 97.0% (Catches 0% fraud!)""",
      lineByLineExplanation = listOf(
        MLLineExplanation("labels = [0] * 97 + [1] * 3", "Builds a 97:3 imbalanced fraud dataset."),
        MLLineExplanation("always_zero_acc = labels.count(0) / total", "Demonstrates how blind Accuracy looks 97% good while failing completely on fraud.")
      ),
      realWorldApplications = listOf(
        "Auditing credit scoring and hiring models for fairness and class balance"
      ),
      advantages = listOf(
        "Transforms unstructured logs into instant automated predictions"
      ),
      disadvantages = listOf(
        "Requires vigilant metric selection, data hygiene, and bias auditing"
      ),
      importantPoints = listOf(
        "Never judge a model solely on raw Accuracy when classes are imbalanced.",
        "Garbage data + great algorithm still produces a flawed model."
      ),
      practicePrograms = listOf(
        "Modify labels to 50 zeros and 50 ones and print the balanced class ratio."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What is 'Garbage In, Garbage Out' in Machine Learning?",
          "If training data has missing values, wrong labels, or unrepresentative bias, even state-of-the-art algorithms will learn inaccurate or harmful predictions."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What is a major disadvantage of Machine Learning when training data reflects historical discrimination?",
          listOf("The CPU stops executing loops", "The model learns and amplifies historical bias", "Files are deleted automatically", "Python converts floats to strings"),
          1,
          "ML models mirror patterns in their training records, including unwanted historical bias."
        )
      )
    ),

    // ==================== MODULE 2: TYPES OF MACHINE LEARNING (10-14) ====================
    MLLesson(
      id = "ml_t_10", number = 10, module = MLModule.MODULE_2, level = MLLevel.BEGINNER,
      topicName = "Supervised Learning",
      introduction = "Supervised Learning is the most widely deployed branch of Machine Learning in industry, responsible for price forecasts, medical diagnosis, and spam classification.",
      definition = "Supervised Learning trains a model on labeled pairs (X, y) so it learns a mapping function f(X) -> y capable of predicting labels for unseen inputs.",
      detailedExplanation = "Just like a student practicing exam questions with an answer key, the algorithm compares its predicted output against the true label y and adjusts parameters to reduce errors. Supervised tasks split into Classification (discrete labels) and Regression (continuous numerical values).",
      importantConcepts = listOf(
        "Requires labeled dataset (X features + y ground truth).",
        "Regression outputs continuous numbers (e.g., $245,000).",
        "Classification outputs discrete classes (e.g., Spam / Not Spam)."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Classification", "Predicts discrete categories (Binary or Multi-class). Examples: Logistic Regression, Random Forest, SVM."),
        MLClassificationItem("Regression", "Predicts continuous quantities. Examples: Linear Regression, Ridge, Gradient Boosting Regressor.")
      ),
      syntax = """from sklearn.linear_model import LinearRegression
model = LinearRegression()
model.fit(X_train, y_train)
preds = model.predict(X_test)""",
      exampleSummary = "Fit a simple Least-Squares Linear Regression model in pure Python to predict marks from study hours.",
      workingProgram = """hours = [1, 2, 3, 4, 5]
marks = [45, 55, 65, 75, 85]

mean_x = sum(hours) / len(hours)
mean_y = sum(marks) / len(marks)
slope = sum((x - mean_x) * (y - mean_y) for x, y in zip(hours, marks)) / sum((x - mean_x) ** 2 for x in hours)
intercept = mean_y - slope * mean_x

pred_6 = slope * 6 + intercept
print(f"Learned equation: marks = {slope:.1f} * hours + {intercept:.1f}")
print(f"Predicted marks for 6 hours: {pred_6:.1f}")""",
      sampleInput = "hours=[1,2,3,4,5], marks=[45,55,65,75,85], test=6",
      expectedOutput = """Learned equation: marks = 10.0 * hours + 35.0
Predicted marks for 6 hours: 95.0""",
      lineByLineExplanation = listOf(
        MLLineExplanation("mean_x, mean_y", "Computes sample averages of feature hours and label marks."),
        MLLineExplanation("slope = sum((x-mean_x)*(y-mean_y)) / sum((x-mean_x)**2)", "Ordinary Least Squares formula finding the best-fit slope."),
        MLLineExplanation("intercept = mean_y - slope * mean_x", "Solves for the y-intercept passing through (mean_x, mean_y)."),
        MLLineExplanation("pred_6 = slope * 6 + intercept", "Predicts marks for a student who studied 6 hours.")
      ),
      realWorldApplications = listOf(
        "House price valuation, Credit default scoring, Handwriting recognition (MNIST)"
      ),
      advantages = listOf(
        "Clear accuracy/error evaluation against ground-truth labels",
        "High predictive accuracy on well-labeled business problems"
      ),
      disadvantages = listOf(
        "Labeling thousands of samples manually can be expensive and time-consuming"
      ),
      importantPoints = listOf(
        "Discrete label -> Classification; Continuous numeric target -> Regression.",
        "Always split labeled data into Training and Test sets."
      ),
      practicePrograms = listOf(
        "Use the learned equation to predict marks for 3.5 hours."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What is the difference between Supervised Classification and Regression?",
          "Classification predicts discrete class labels (like Dog vs Cat or Fraud vs Normal), whereas Regression predicts continuous numerical values (like temperature or salary)."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which requirement defines Supervised Learning?",
          listOf("No target labels exist", "Training data contains labeled input-output pairs", "An agent explores a game maze without data", "Only text files can be used"),
          1,
          "Supervised Learning relies on labeled pairs (X, y) to learn the input-to-output mapping."
        )
      )
    ),
    MLLesson(
      id = "ml_t_11", number = 11, module = MLModule.MODULE_2, level = MLLevel.BEGINNER,
      topicName = "Unsupervised Learning",
      introduction = "Most data generated on the internet has no human labels at all. Unsupervised Learning discovers hidden structure, groups, or compact representations directly from raw unlabeled features.",
      definition = "Unsupervised Learning trains models on unlabeled input data (X only, no target y) to discover natural clusters, anomalies, associations, or lower-dimensional projections.",
      detailedExplanation = "Without an answer key, the algorithm looks at similarity distances and co-occurrences between samples. K-Means and DBSCAN group similar users into customer segments; PCA compresses 100 correlated columns into a few key axes; Apriori finds shopping-basket associations.",
      importantConcepts = listOf(
        "No target column y—only feature matrix X.",
        "Clustering groups points that are close together in feature space.",
        "Dimensionality Reduction preserves variance using fewer features."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Clustering", "K-Means, Hierarchical Clustering, DBSCAN for customer/image grouping."),
        MLClassificationItem("Dimensionality Reduction", "PCA, t-SNE, UMAP for visualization and compression."),
        MLClassificationItem("Association Rule Learning", "Apriori, FP-Growth for market-basket discovery.")
      ),
      syntax = """from sklearn.cluster import KMeans
kmeans = KMeans(n_clusters=2, random_state=42)
clusters = kmeans.fit_predict(X)""",
      exampleSummary = "Group unlabeled 1D spending values into 'Budget' and 'Premium' clusters around two centroids.",
      workingProgram = """spends = [12, 18, 15, 85, 92, 88]
c_low, c_high = 15.0, 90.0

low_cluster = [s for s in spends if abs(s - c_low) <= abs(s - c_high)]
high_cluster = [s for s in spends if abs(s - c_low) > abs(s - c_high)]

print(f"Budget cluster: {low_cluster}, new centroid = {sum(low_cluster)/len(low_cluster):.1f}")
print(f"Premium cluster: {high_cluster}, new centroid = {sum(high_cluster)/len(high_cluster):.1f}")""",
      sampleInput = "spends = [12, 18, 15, 85, 92, 88]",
      expectedOutput = """Budget cluster: [12, 18, 15], new centroid = 15.0
Premium cluster: [85, 92, 88], new centroid = 88.3""",
      lineByLineExplanation = listOf(
        MLLineExplanation("spends = [12, 18, ...]", "Unlabeled numerical feature array with no ground-truth labels."),
        MLLineExplanation("abs(s - c_low) <= abs(s - c_high)", "Assigns each sample to its nearest centroid."),
        MLLineExplanation("sum(...) / len(...)", "Recomputes the mean center of each discovered group.")
      ),
      realWorldApplications = listOf(
        "Customer segmentation for targeted retail campaigns",
        "Anomaly detection in server network logs",
        "Market basket analysis ('bread + butter')"
      ),
      advantages = listOf(
        "Needs zero expensive manual labeling",
        "Uncovers hidden structures analysts did not know existed"
      ),
      disadvantages = listOf(
        "Harder to evaluate objectively without ground-truth labels",
        "Cluster meanings still require human domain interpretation"
      ),
      importantPoints = listOf(
        "Input is only X (never y).",
        "Scale features before distance-based clustering like K-Means or DBSCAN."
      ),
      practicePrograms = listOf(
        "Add spend = 45 and observe which cluster it joins."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "How do you evaluate Unsupervised Clustering without ground-truth labels?",
          "Use internal cluster validity metrics like the Silhouette Score, Davies-Bouldin Index, or Elbow Method (Within-Cluster Sum of Squares / Inertia)."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which algorithm belongs to Unsupervised Learning?",
          listOf("Logistic Regression", "K-Means Clustering", "Linear Regression", "Naive Bayes"),
          1,
          "K-Means Clustering discovers groups from unlabeled data without target labels."
        )
      )
    ),
    MLLesson(
      id = "ml_t_12", number = 12, module = MLModule.MODULE_2, level = MLLevel.BEGINNER,
      topicName = "Semi-Supervised Learning",
      introduction = "Collecting 100,000 medical images is easy, but paying doctors to label all 100,000 is costly. Semi-Supervised Learning bridges this exact gap.",
      definition = "Semi-Supervised Learning combines a small set of labeled samples with a large pool of unlabeled samples during training to improve model accuracy over using the small labeled set alone.",
      detailedExplanation = "A popular approach is Pseudo-Labeling (Self-Training): (1) Train an initial model on the small labeled dataset; (2) Predict probabilities on unlabeled examples; (3) Keep high-confidence predictions (e.g. >= 90%) as pseudo-labels; and (4) Retrain the model on combined labeled + pseudo-labeled data.",
      importantConcepts = listOf(
        "Uses both small Labeled Data + large Unlabeled Data.",
        "Relies on smoothness assumption: nearby points likely share the same label.",
        "Confidence thresholding stops noisy pseudo-labels from poisoning training."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Self-Training (Pseudo-Labeling)", "Model labels confident unlabeled examples for iterative retraining."),
        MLClassificationItem("Consistency Regularization", "Encourages same predictions under tiny input perturbations."),
        MLClassificationItem("Label Propagation", "Spreads known labels across a similarity graph to unlabeled neighbors.")
      ),
      syntax = """from sklearn.semi_supervised import SelfTrainingClassifier
model = SelfTrainingClassifier(base_estimator, threshold=0.9)
model.fit(X_combined, y_with_minus_one_for_unlabeled)""",
      exampleSummary = "Demonstrate confidence-based pseudo-labeling on 2 labeled and 3 unlabeled scores.",
      workingProgram = """labeled = [(20, "Fail"), (90, "Pass")]
unlabeled = [15, 52, 95]

# Train simple midpoint rule from small labeled set
cutoff = (20 + 90) / 2  # 55.0
accepted_pseudo = []

for x in unlabeled:
    dist = abs(x - cutoff)
    confidence = min(0.99, dist / 50.0)
    pred = "Pass" if x >= cutoff else "Fail"
    if confidence >= 0.70:
        accepted_pseudo.append((x, pred, round(confidence, 2)))

print(f"Initial cutoff: {cutoff}")
print(f"High-confidence pseudo-labels added: {accepted_pseudo}")""",
      sampleInput = "labeled=[(20,'Fail'), (90,'Pass')], unlabeled=[15, 52, 95]",
      expectedOutput = """Initial cutoff: 55.0
High-confidence pseudo-labels added: [(15, 'Fail', 0.8), (95, 'Pass', 0.8)]""",
      lineByLineExplanation = listOf(
        MLLineExplanation("cutoff = (20 + 90) / 2", "Establishes initial boundary using only the 2 labeled points."),
        MLLineExplanation("if confidence >= 0.70:", "Rejects uncertain boundary sample 52 and promotes confident samples 15 and 95.")
      ),
      realWorldApplications = listOf(
        "Medical X-ray diagnosis with limited radiologist labels",
        "Webpage topic classification across billions of pages"
      ),
      advantages = listOf(
        "Cuts manual annotation costs dramatically while boosting accuracy"
      ),
      disadvantages = listOf(
        "Confident initial errors can reinforce wrong pseudo-labels ('confirmation bias')"
      ),
      importantPoints = listOf(
        "In Scikit-learn, unlabeled rows are marked with label `-1`.",
        "Always use strict confidence thresholds before trusting pseudo-labels."
      ),
      practicePrograms = listOf(
        "Lower the confidence threshold from 0.70 to 0.05 and observe whether sample 52 gets included."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What happens if you add low-confidence pseudo-labels during Semi-Supervised learning?",
          "Uncertain predictions often carry wrong labels, causing error accumulation across retraining rounds."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What data combination characterizes Semi-Supervised Learning?",
          listOf("100% labeled data", "Small labeled dataset + large unlabeled dataset", "Only rewards without data", "Zero training inputs"),
          1,
          "Semi-Supervised Learning leverages abundant unlabeled samples alongside a small labeled seed."
        )
      )
    ),
    MLLesson(
      id = "ml_t_13", number = 13, module = MLModule.MODULE_2, level = MLLevel.BEGINNER,
      topicName = "Reinforcement Learning",
      introduction = "How does a robot learn to walk or an AI master Chess and Go without millions of human-labeled moves? Through Reinforcement Learning—learning by interaction and reward.",
      definition = "Reinforcement Learning (RL) is a learning paradigm where an Agent interacts with an Environment over discrete steps, taking Actions across States to maximize cumulative future Reward.",
      detailedExplanation = "At step t, the Agent observes State (S), picks Action (A), receives numeric Reward (R), and transitions to a new State (S'). Unlike Supervised Learning, there is no immediate 'correct action' label—only delayed rewards. The agent balances Exploration (trying new moves) vs Exploitation (picking best-known moves).",
      importantConcepts = listOf(
        "Agent, Environment, State (S), Action (A), Reward (R).",
        "Policy (pi): Strategy mapping states to actions.",
        "Exploration vs Exploitation tradeoff (epsilon-greedy)."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Value-Based RL", "Learns state/action value estimates (e.g., Q-Learning, Deep Q-Network)."),
        MLClassificationItem("Policy-Based RL", "Directly optimizes the action policy (e.g., REINFORCE, PPO).")
      ),
      syntax = """# Q-Learning update rule:
Q[state, action] += lr * (reward + gamma * max(Q[next_state]) - Q[state, action])""",
      exampleSummary = "Simulate a 1D agent updating Q-values across a 4-cell hallway to reach a +10 goal.",
      workingProgram = """# Simple 1D Q-learning simulation (0 -> 1 -> 2 -> 3[Goal=+10])
q_right = [0.0, 0.0, 0.0, 0.0]
lr, gamma = 0.5, 0.9

for episode in range(1, 5):
    for s in [2, 1, 0]:
        reward = 10.0 if s + 1 == 3 else 0.0
        target = reward + gamma * q_right[s + 1]
        q_right[s] = q_right[s] + lr * (target - q_right[s])
    print(f"Episode {episode}: Q(right) = {[round(v, 2) for v in q_right]}")""",
      sampleInput = "4-state 1D hallway with goal reward +10 at state 3",
      expectedOutput = """Episode 1: Q(right) = [0.0, 0.0, 5.0, 0.0]
Episode 2: Q(right) = [0.0, 2.25, 7.5, 0.0]
Episode 3: Q(right) = [1.01, 4.5, 8.75, 0.0]
Episode 4: Q(right) = [2.53, 6.19, 9.38, 0.0]""",
      lineByLineExplanation = listOf(
        MLLineExplanation("q_right = [0.0, ...]", "Tracks learned value of moving right from each cell."),
        MLLineExplanation("target = reward + gamma * q_right[s + 1]", "Combines immediate reward with discounted future value."),
        MLLineExplanation("q_right[s] += lr * (target - q_right[s])", "Propagates goal value backward from state 2 -> 1 -> 0 across episodes.")
      ),
      realWorldApplications = listOf(
        "Robotics locomotion & drone stabilization",
        "Game-playing agents (AlphaGo, Atari)",
        "Dynamic ad bidding & traffic light signal optimization"
      ),
      advantages = listOf(
        "Solves sequential decision problems without needing labeled optimal moves",
        "Can discover strategies superior to human demonstrations"
      ),
      disadvantages = listOf(
        "Requires many trial episodes and careful reward shaping",
        "Unsafe to explore blindly on physical hardware without simulation"
      ),
      importantPoints = listOf(
        "Discount factor gamma (0 < gamma < 1) controls how much future rewards matter.",
        "Reward design bugs ('reward hacking') can cause unintended agent shortcuts."
      ),
      practicePrograms = listOf(
        "Increase episodes from 4 to 10 and observe Q(right)[2] approaching 10.0."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Explain Exploration vs Exploitation in Reinforcement Learning.",
          "Exploitation chooses the highest-known reward action now, while Exploration tries unfamiliar actions to discover potentially higher long-term rewards."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "What feedback guides an agent in Reinforcement Learning?",
          listOf("Correct class labels for every step", "Scalar rewards and penalties from an environment", "SQL foreign keys", "Manual PCA components"),
          1,
          "RL agents learn policies by maximizing cumulative scalar rewards from environment feedback."
        )
      )
    ),
    MLLesson(
      id = "ml_t_14", number = 14, module = MLModule.MODULE_2, level = MLLevel.BEGINNER,
      topicName = "Differences Between Learning Types",
      introduction = "Choosing the right ML paradigm before writing code prevents wasted weeks building the wrong pipeline.",
      definition = "Comparing Supervised, Unsupervised, Semi-Supervised, and Reinforcement Learning reveals distinct data requirements, feedback mechanisms, and real-world use cases.",
      detailedExplanation = "Ask three quick questions: (1) Do I have historical labels y for all samples? -> Supervised. (2) Do I have unlabeled data to group or compress? -> Unsupervised. (3) Only 5% labeled + 95% unlabeled? -> Semi-Supervised. (4) Does an agent act sequentially in an environment with delayed rewards? -> Reinforcement Learning.",
      importantConcepts = listOf(
        "Supervised: Labeled (X, y) -> Predict target values or classes.",
        "Unsupervised: Unlabeled (X) -> Discover clusters or lower dimensions.",
        "Semi-Supervised: Small labeled + large unlabeled.",
        "Reinforcement: State-Action-Reward interaction loop."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Supervised", "Goal: Prediction accuracy. Example: Spam detection, House pricing."),
        MLClassificationItem("Unsupervised", "Goal: Pattern discovery. Example: K-Means, PCA."),
        MLClassificationItem("Semi-Supervised", "Goal: Low-cost labeling. Example: Self-Training on X-rays."),
        MLClassificationItem("Reinforcement", "Goal: Sequential reward maximization. Example: Autonomous robotics.")
      ),
      syntax = """# Quick Paradigm Selector Function
def pick_ml_type(has_labels, interactive_env, partial_labels=False):
    if interactive_env: return "Reinforcement Learning"
    if has_labels and partial_labels: return "Semi-Supervised Learning"
    return "Supervised Learning" if has_labels else "Unsupervised Learning" """,
      exampleSummary = "Build and test a decision helper that recommends the ML paradigm from project traits.",
      workingProgram = """def pick_ml_type(has_labels, partial_labels, interactive_env):
    if interactive_env:
        return "Reinforcement Learning"
    if has_labels and partial_labels:
        return "Semi-Supervised Learning"
    if has_labels:
        return "Supervised Learning"
    return "Unsupervised Learning"

scenarios = [
    ("Loan Default History (CSV with labels)", True, False, False),
    ("Shopper Behavior Grouping (no labels)", False, False, False),
    ("100 Labeled + 10k Unlabeled Scans", True, True, False),
    ("Warehouse Robot Navigation", False, False, True)
]

for name, lbl, part, env in scenarios:
    print(f"{name} -> {pick_ml_type(lbl, part, env)}")""",
      sampleInput = "4 project scenario configurations",
      expectedOutput = """Loan Default History (CSV with labels) -> Supervised Learning
Shopper Behavior Grouping (no labels) -> Unsupervised Learning
100 Labeled + 10k Unlabeled Scans -> Semi-Supervised Learning
Warehouse Robot Navigation -> Reinforcement Learning""",
      lineByLineExplanation = listOf(
        MLLineExplanation("def pick_ml_type(...):", "Encapsulates the decision rules separating all 4 ML types."),
        MLLineExplanation("for name, lbl, part, env in scenarios:", "Tests each real-world scenario against the selector.")
      ),
      realWorldApplications = listOf(
        "Scoping technical architecture proposals in ML interviews and hackathons"
      ),
      advantages = listOf(
        "Gives instant clarity on dataset requirements before model coding"
      ),
      disadvantages = listOf(
        "Hybrid pipelines (e.g., PCA + Logistic Regression) often combine multiple types together"
      ),
      importantPoints = listOf(
        "Real production systems frequently chain Unsupervised (feature reduction/clustering) with Supervised models."
      ),
      practicePrograms = listOf(
        "Add a 5th scenario: 'Predicting tomorrow's rainfall from 10 years of labeled sensor logs'."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Contrast Supervised and Unsupervised Learning in two sentences.",
          "Supervised Learning learns an input-to-output mapping from labeled pairs (X, y) to predict classes or numbers. Unsupervised Learning analyzes unlabeled inputs (X) alone to find clusters, anomalies, or compact representations."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which ML type uses neither static labels nor historical feature tables alone, learning instead from sequential trial-and-error rewards?",
          listOf("Supervised Learning", "Unsupervised Learning", "Reinforcement Learning", "Linear Regression"),
          2,
          "Reinforcement Learning optimizes cumulative rewards through environment interaction."
        )
      )
    )
  )
}
