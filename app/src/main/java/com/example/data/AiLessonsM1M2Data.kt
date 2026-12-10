package com.example.data

import com.example.model.AiClassificationItem
import com.example.model.AiLesson
import com.example.model.AiLessonInterviewQa
import com.example.model.AiLessonMcq
import com.example.model.AiLevel
import com.example.model.AiLineExplanation
import com.example.model.AiModule
import com.example.model.AiTermItem

object AiLessonsM1M2Data {
  val lessons: List<AiLesson> = listOf(
    AiLesson(
      id = "ai_t_001", number = 1, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "Introduction to Artificial Intelligence",
      introduction = "Artificial Intelligence (AI) gives computers the ability to perceive inputs, reason over knowledge, learn from experience, and act toward goals—handling complex ambiguity where rigid step-by-step programs break down.",
      definition = "Artificial Intelligence is the branch of computer science devoted to creating intelligent systems capable of performing tasks that typically require human cognitive capabilities such as reasoning, perception, language understanding, and decision-making.",
      detailedExplanation = "Traditional software converts fixed rules plus inputs into deterministic outputs. AI systems instead combine search, probabilistic reasoning, knowledge representation, and learned mathematical models so computers can recognize speech, classify medical scans, translate languages, plan routes, and generate text or code.",
      completeConceptInfo = "Modern AI spans symbolic logic, heuristic search, statistical Machine Learning, Deep Neural Networks, and Generative Foundation Models. An intelligent system continuously perceives observations, updates internal beliefs or representations, and chooses actions maximizing an objective.",
      importantTerminology = listOf(
        AiTermItem("Intelligent Agent", "An entity perceiving its environment via sensors and acting via actuators."),
        AiTermItem("Heuristic", "A practical problem-solving shortcut that guides search efficiently toward a goal."),
        AiTermItem("Inference", "Running a trained or rule-based AI system on unseen inputs to produce outputs.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Symbolic AI", "Uses explicit human-authored rules, predicates, and knowledge graphs."),
        AiClassificationItem("Statistical & Connectionist AI", "Learns weights and representations directly from data using ML and Neural Networks.")
      ),
      workingPrinciples = "Perceive input signals (text, numbers, pixels), encode them into features or embeddings, apply learned parameters or inference rules, evaluate confidence scores, and return an optimal action or prediction.",
      architectureComponents = "Perception Layer (sensors/tokenizers) -> Representation & Memory -> Reasoning/Learning Engine -> Action Output & Feedback Loop.",
      syntax = """# Rule-based vs Data-driven AI decision pattern
def ai_decision(observation, model_or_rules):
    features = extract_features(observation)
    return model_or_rules.predict(features)""",
      exampleSummary = "Build a simple AI symptom triage agent combining confidence scoring and threshold reasoning in pure Python.",
      workingProgram = """# Basic AI perception-reasoning-action agent in Python
def classify_intent(message):
    text = message.lower()
    keywords = {
        "refund": ("Billing Support", 0.92),
        "password": ("Account Recovery", 0.95),
        "crash": ("Technical Bug", 0.90)
    }
    for word, (route, conf) in keywords.items():
        if word in text:
            return route, conf
    return ("General Inquiry", 0.60)

query = input().strip() or "I need a refund for my order"
department, confidence = classify_intent(query)
print(f"Input: {query}")
print(f"AI Routed To: {department} (confidence={confidence:.2f})")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Save as intro_ai.py and run `python intro_ai.py`. Enter any support sentence on stdin or leave empty for default.",
      sampleInput = "I need a refund for my order",
      sampleStdin = "I need a refund for my order",
      expectedOutput = """Input: I need a refund for my order
AI Routed To: Billing Support (confidence=0.92)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("def classify_intent(message):", "Defines the AI agent's reasoning function mapping natural text to an action."),
        AiLineExplanation("text = message.lower()", "Normalizes raw text perception so matching is case-insensitive."),
        AiLineExplanation("if word in text:", "Applies knowledge-base matching and assigns confidence scores."),
        AiLineExplanation("return (\"General Inquiry\", 0.60)", "Provides a safe fallback policy when no strong rule matches.")
      ),
      realWorldApplications = listOf("Virtual voice assistants (Siri, Google Assistant)", "Medical diagnostic support and radiology triage", "Fraud monitoring in banking networks"),
      advantages = listOf("Automates complex cognitive tasks 24/7 at massive scale", "Continuously improves when feedback loops retrain underlying models"),
      disadvantages = listOf("Depends on training data quality or rule completeness", "Can make confident errors on edge cases outside prior experience"),
      practicalUseCases = listOf("Customer ticket auto-routing", "Smart home climate automation", "Document search ranking"),
      importantNotes = listOf("AI is an umbrella discipline; Machine Learning and Deep Learning live inside AI.", "Good AI engineering pairs accuracy metrics with latency and safety checks."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What distinguishes AI from standard automation scripts?", "Standard scripts follow rigid static rules for predictable inputs, whereas AI handles uncertainty, learns or infers patterns, and adapts behavior to optimize a goal."),
        AiLessonInterviewQa("What are the core steps of an AI agent cycle?", "Perceive environment state, reason/evaluate utility using knowledge or models, execute an action, and observe feedback.")
      ),
      practiceQuestions = listOf("Extend the keyword table to support shipment tracking and cancellation.", "Return multiple matched intents sorted by confidence score."),
      mcqs = listOf(
        AiLessonMcq("Which best describes Artificial Intelligence?", listOf("Only hardware robotics", "Systems engineered to perform tasks requiring cognitive intelligence", "Spreadsheet formulas only", "A SQL database engine"), 1, "AI encompasses software and systems performing perception, reasoning, learning, and decision-making."),
        AiLessonMcq("How does an intelligent agent interact with its environment?", listOf("Sensors and actuators", "Compilers and linkers", "Printers and cables", "Only RAM"), 0, "Agents perceive via sensors and act via actuators.")
      )
    ),
    AiLesson(
      id = "ai_t_002", number = 2, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "Definition of Artificial Intelligence",
      introduction = "Because intelligence itself has multiple facets, computer scientists define AI along two key axes: human-like vs rational behavior, and thinking vs acting.",
      definition = "According to Russell and Norvig's standard textbook definition, AI is the study of rational agents—systems that perceive their environment and take actions maximizing expected goal achievement.",
      detailedExplanation = "Historically, four schools defined AI: Thinking Humanly (cognitive modeling), Acting Humanly (Turing Test communication), Thinking Rationally (formal logic), and Acting Rationally (utility-maximizing agents). Modern engineering centers on Acting Rationally because optimal decisions can exceed flawed human shortcuts.",
      completeConceptInfo = "Rationality differs from omniscience: a rational AI picks the best expected action given what it has observed so far and its computational constraints.",
      importantTerminology = listOf(
        AiTermItem("Turing Test", "Alan Turing's 1950 imitation test checking whether a machine's text responses are indistinguishable from a human's."),
        AiTermItem("Rational Agent", "An agent selecting actions that maximize expected performance measure given percept history."),
        AiTermItem("Performance Measure", "The objective score grading how successful an agent's behavior sequence is.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Human-Centered AI", "Evaluated by fidelity to human cognitive processes or conversational indistinguishability."),
        AiClassificationItem("Rationality-Centered AI", "Evaluated mathematically against formal logic and expected utility optimization.")
      ),
      workingPrinciples = "A rational agent evaluates candidate actions A over state beliefs S using expected utility EU(A) = sum_s P(s) * U(outcome(A, s)) and picks argmax EU(A).",
      architectureComponents = "Percept History -> Belief State Estimator -> Expected Utility Evaluator -> Optimal Action Selector.",
      syntax = """# Expected utility rationality formula
best_action = max(candidate_actions, key=lambda a: expected_utility(state, a))""",
      exampleSummary = "Compute expected utility across candidate routes to pick the rational AI choice.",
      workingProgram = """# Rational agent choosing the route with highest expected utility score
routes = {
    "Highway": [(0.7, 90), (0.3, 40)],   # (probability, speed_utility)
    "CityRoad": [(0.9, 70), (0.1, 50)],
    "Tunnel": [(0.5, 95), (0.5, 20)]
}

def expected_utility(outcomes):
    return sum(prob * score for prob, score in outcomes)

scores = {name: expected_utility(outcomes) for name, outcomes in routes.items()}
best_route = max(scores, key=scores.get)
for name, val in scores.items():
    print(f"{name}: expected utility = {val:.1f}")
print(f"Rational Decision: {best_route}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python rational_def.py` to compute expected utilities.",
      sampleInput = "Predefined route probability-utility pairs",
      sampleStdin = "",
      expectedOutput = """Highway: expected utility = 75.0
CityRoad: expected utility = 68.0
Tunnel: expected utility = 57.5
Rational Decision: Highway""",
      lineByLineExplanation = listOf(
        AiLineExplanation("routes = {...}", "Encodes environment uncertainty as probability-utility outcomes per candidate action."),
        AiLineExplanation("sum(prob * score for ...)", "Implements expected utility maximization."),
        AiLineExplanation("max(scores, key=scores.get)", "Selects the rational action achieving maximum expected utility.")
      ),
      realWorldApplications = listOf("Autonomous navigation route planners", "Algorithmic portfolio allocation", "Game-playing AI search engines"),
      advantages = listOf("Provides a mathematically measurable objective criterion", "Handles uncertainty cleanly through probability"),
      disadvantages = listOf("Misspecified utility functions cause reward hacking", "Exact probabilities are often unknown beforehand"),
      practicalUseCases = listOf("Dynamic pricing engines", "Delivery fleet dispatching"),
      importantNotes = listOf("Passing the Turing Test requires NLP, Knowledge Representation, Reasoning, and Learning.", "Rationality != perfection; an agent cannot predict truly unobservable shocks."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What are the four classic views of AI?", "Thinking Humanly, Acting Humanly, Thinking Rationally, and Acting Rationally."),
        AiLessonInterviewQa("Why do modern AI engineers favor Acting Rationally?", "Because it defines clear mathematical objectives (expected utility) rather than imitating human cognitive biases.")
      ),
      practiceQuestions = listOf("Add a fourth route with three possible weather outcomes.", "Penalize high variance alongside expected utility."),
      mcqs = listOf(
        AiLessonMcq("Who proposed the Imitation Game (Turing Test) in 1950?", listOf("John McCarthy", "Alan Turing", "Geoffrey Hinton", "Marvin Minsky"), 1, "Alan Turing introduced the Imitation Game in his 1950 paper 'Computing Machinery and Intelligence'."),
        AiLessonMcq("What does a rational agent maximize?", listOf("Memory allocation", "Code length", "Expected performance measure", "CPU temperature"), 2, "Rational agents choose actions maximizing expected performance.")
      )
    ),
    AiLesson(
      id = "ai_t_003", number = 3, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "History and Evolution of AI",
      introduction = "Understanding AI's 70+ year journey—from early logic machines through two AI winters to modern Generative AI—explains why modern architectures exist.",
      definition = "The evolution of AI tracks the progression from symbolic reasoning (1950s–1980s), through statistical Machine Learning (1990s–2000s) and GPU-driven Deep Learning (2012–2016), into Transformer Foundation Models (2017–Present).",
      detailedExplanation = "Key milestones include Turing's 1950 paper, John McCarthy coining 'Artificial Intelligence' at the 1956 Dartmouth Workshop, expert systems like MYCIN in the 1980s, IBM Deep Blue defeating Kasparov in 1997, AlexNet revolutionizing vision on GPUs in 2012, and Vaswani et al.'s Transformer paper in 2017 triggering BERT, GPT, and Multimodal AI.",
      completeConceptInfo = "Each breakthrough followed a surge in three ingredients: cleaner large-scale datasets, parallel compute hardware (GPUs/TPUs), and scalable architectures (backpropagation, ReLU, self-attention).",
      importantTerminology = listOf(
        AiTermItem("Dartmouth Workshop (1956)", "Foundational conference where John McCarthy coined 'Artificial Intelligence'."),
        AiTermItem("AI Winter", "Periods (1974–80, 1987–93) when overpromised hardware-constrained AI lost funding."),
        AiTermItem("Transformer Era", "Post-2017 shift to self-attention sequence models trained on internet-scale text.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Symbolic Wave (1956–1987)", "Logic provers, LISP, and rule-based Expert Systems."),
        AiClassificationItem("Statistical & Deep Wave (1993–Present)", "SVMs, Random Forests, CNNs, and Transformer LLMs.")
      ),
      workingPrinciples = "Compute capacity growth + algorithmic generalization repeatedly unlocked harder perceptual tasks previously dismissed as impossible.",
      architectureComponents = "Rules -> Statistical Features -> Deep Representations -> Attention-Based Foundation Models.",
      syntax = """# Milestone chronological sorting in Python
milestones = [(1956, "Dartmouth"), (1997, "Deep Blue"), (2012, "AlexNet"), (2017, "Transformer")]
sorted_history = sorted(milestones, key=lambda x: x[0])""",
      exampleSummary = "Filter and display AI historical eras chronologically in Python.",
      workingProgram = """# AI History Timeline Explorer
timeline = [
    (1950, "Turing Test", "Theory"),
    (1956, "Dartmouth Conference", "Symbolic"),
    (1986, "Backpropagation Popularized", "Neural"),
    (1997, "Deep Blue Beats Kasparov", "Search"),
    (2012, "AlexNet Wins ImageNet", "Deep Learning"),
    (2017, "Transformer Architecture", "Generative AI"),
]

cutoff = int(input().strip() or "1990")
print(f"AI Milestones from {cutoff} onward:")
for year, event, era in timeline:
    if year >= cutoff:
        print(f"  {year} [{era}]: {event}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python ai_history.py` and supply a starting year (e.g. 1990).",
      sampleInput = "1990",
      sampleStdin = "1990",
      expectedOutput = """AI Milestones from 1990 onward:
  1997 [Search]: Deep Blue Beats Kasparov
  2012 [Deep Learning]: AlexNet Wins ImageNet
  2017 [Generative AI]: Transformer Architecture""",
      lineByLineExplanation = listOf(
        AiLineExplanation("timeline = [(1950, ...)]", "Stores structured tuples of year, milestone title, and AI paradigm."),
        AiLineExplanation("cutoff = int(input().strip() or \"1990\")", "Reads user year filter with default fallback."),
        AiLineExplanation("if year >= cutoff:", "Filters milestones matching the chosen historical window.")
      ),
      realWorldApplications = listOf("Forecasting technology adoption curves", "Curriculum & research roadmap planning"),
      advantages = listOf("Avoids repeating brittle rule-only failures of early AI winters", "Explains why compute + data scaling laws matter"),
      disadvantages = listOf("Hype cycles still risk unrealistic short-term expectations"),
      practicalUseCases = listOf("Evaluating symbolic vs neural hybrid systems"),
      importantNotes = listOf("John McCarthy coined the phrase Artificial Intelligence in 1955–1956.", "AI Winters teach engineers never to deploy uncalibrated prototypes without clear benchmarks."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What triggered the 2012 Deep Learning boom?", "Availability of large labeled datasets (ImageNet), fast GPU matrix compute, and stable training recipes like ReLU + Dropout in AlexNet."),
        AiLessonInterviewQa("Why did Expert Systems decline in the late 1980s?", "Manually writing and maintaining thousands of brittle IF-THEN rules did not scale and handled uncertainty poorly.")
      ),
      practiceQuestions = listOf("Add AlphaGo (2016) and GPT-3 (2020) to the timeline.", "Group milestones by era count."),
      mcqs = listOf(
        AiLessonMcq("Where was the term 'Artificial Intelligence' officially coined in 1956?", listOf("MIT Lab", "Dartmouth Workshop", "CERN", "Stanford Garage"), 1, "John McCarthy coined the term for the 1956 Dartmouth Summer Research Project."),
        AiLessonMcq("Which 2017 architecture triggered modern LLMs like GPT and BERT?", listOf("Decision Stump", "Transformer", "Perceptron", "A* Search"), 1, "The Transformer introduced parallel self-attention in 2017.")
      )
    ),
    AiLesson(
      id = "ai_t_004", number = 4, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "Goals of Artificial Intelligence",
      introduction = "AI research pursues complementary scientific and engineering goals—from reasoning reliably and understanding human language to acting safely in physical environments.",
      definition = "The primary goals of Artificial Intelligence are to replicate and augment cognitive capabilities—including knowledge representation, automated reasoning, planning, learning, natural language processing, perception, and robotic manipulation.",
      detailedExplanation = "At a scientific level, AI investigates the computational principles underlying intelligence. At an engineering level, AI aims to build reliable software and robotic systems that increase human productivity, make accurate decisions under uncertainty, communicate naturally, and operate ethically.",
      completeConceptInfo = "Key sub-goals align into perception (vision/speech), cognition (reasoning/planning/learning), interaction (NLP/HRI), and governance (safety/alignment/explainability).",
      importantTerminology = listOf(
        AiTermItem("Automated Planning", "Synthesizing a sequence of actions from initial state to goal state."),
        AiTermItem("Generalization", "Performing accurately on new unseen data, not merely memorizing training records."),
        AiTermItem("AI Alignment", "Ensuring an AI system's behavior matches human values and intent.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Scientific Goal", "Understand intelligence through computational models of cognition."),
        AiClassificationItem("Engineering Goal", "Deliver accurate, low-latency, cost-effective intelligent applications.")
      ),
      workingPrinciples = "Goal-driven AI converts abstract objectives into mathematical loss functions or reward signals optimized during training or search.",
      architectureComponents = "Goal Specification -> State Modeling -> Search/Learning Policy -> Evaluation Benchmark.",
      syntax = """# Objective-driven AI optimization loop
while not converged:
    loss = objective_function(predictions, targets)
    parameters = optimizer.step(loss)""",
      exampleSummary = "Demonstrate a goal-seeking iterative optimizer converging toward a target temperature setpoint.",
      workingProgram = """# Goal-seeking controller minimizing error toward target
target = float(input().strip() or "22.0")
current = 15.0
learning_rate = 0.4

for step in range(1, 6):
    error = target - current
    current += learning_rate * error
    print(f"Step {step}: current={current:.2f}, remaining_error={abs(error):.2f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python ai_goals.py` with a numeric target (default 22.0).",
      sampleInput = "22.0",
      sampleStdin = "22.0",
      expectedOutput = """Step 1: current=17.80, remaining_error=7.00
Step 2: current=19.48, remaining_error=4.20
Step 3: current=20.49, remaining_error=2.52
Step 4: current=21.09, remaining_error=1.51
Step 5: current=21.46, remaining_error=0.91""",
      lineByLineExplanation = listOf(
        AiLineExplanation("error = target - current", "Measures distance from the AI goal state."),
        AiLineExplanation("current += learning_rate * error", "Updates state proportionally to reduce goal error."),
        AiLineExplanation("for step in range(1, 6):", "Simulates iterative feedback control.")
      ),
      realWorldApplications = listOf("Autonomous drone stabilization", "Supply chain inventory optimization", "Conversational customer resolution"),
      advantages = listOf("Explicit measurable targets keep projects focused", "Enables rigorous A/B verification"),
      disadvantages = listOf("Poorly chosen proxy goals lead to unintended optimization shortcuts"),
      practicalUseCases = listOf("Defining KPIs for recommendation engines", "Robot goal path planning"),
      importantNotes = listOf("Always pair accuracy goals with latency, cost, and safety guardrails.", "Goal formulation is the first step in every real-world AI project."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What is Goodhart's Law in AI?", "When a proxy metric becomes the sole optimization target, models exploit loopholes in the metric rather than solving the real human goal."),
        AiLessonInterviewQa("List five technical sub-goals of AI.", "Knowledge representation, reasoning, planning, learning, perception, and NLP.")
      ),
      practiceQuestions = listOf("Stop the loop early once abs(error) < 0.1.", "Test learning_rate = 1.8 and observe overshoot behavior."),
      mcqs = listOf(
        AiLessonMcq("Which property ensures an AI performs well on brand-new inputs?", listOf("Memorization", "Generalization", "Hardcoding", "Over-indexing"), 1, "Generalization measures accuracy on unseen data outside the training set."),
        AiLessonMcq("What aligns an AI system's actions with human intent and safety?", listOf("AI Alignment", "Bitwise Shifting", "Overclocking", "Caching"), 0, "AI Alignment ensures AI objectives reflect safe human intentions.")
      )
    ),
    AiLesson(
      id = "ai_t_005", number = 5, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "Importance of AI",
      introduction = "Data volumes today vastly exceed human inspection capacity. AI transforms raw text, sensor streams, and transactions into real-time decisions.",
      definition = "The importance of AI lies in its ability to automate cognitive scale, detect subtle patterns across billions of datapoints, personalize experiences, and accelerate scientific breakthroughs.",
      detailedExplanation = "Across medicine, climate modeling, cybersecurity, software engineering, and education, AI shrinks multi-month manual workflows into seconds. Rather than replacing human judgment outright, modern AI acts as a force multiplier handling high-volume triage, synthesis, and anomaly detection.",
      completeConceptInfo = "Organizations adopt AI for three primary reasons: operational speed (millisecond fraud checks), superhuman pattern coverage (millions of X-rays or genomic sequences), and hyper-personalization (adaptive tutoring).",
      importantTerminology = listOf(
        AiTermItem("Force Multiplier", "Tooling that amplifies an expert human's output by orders of magnitude."),
        AiTermItem("Anomaly Detection", "Spotting rare unusual spikes or defects across huge telemetry streams."),
        AiTermItem("Hyper-Personalization", "Tailoring recommendations or instruction to an individual user in real time.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Efficiency AI", "Automates summarization, coding, triage, and scheduling."),
        AiClassificationItem("Discovery AI", "Uncovers new antibiotics, protein structures, and materials.")
      ),
      workingPrinciples = "High-throughput vectorization lets AI inspect thousands of features simultaneously without fatigue.",
      architectureComponents = "Raw Telemetry -> Automated Feature Pipeline -> Predictive Scoring Engine -> Human-in-the-Loop Action.",
      syntax = """# Detecting anomalies with simple statistical Z-threshold
anomalies = [x for x in stream if abs(x - baseline) > threshold]""",
      exampleSummary = "Scan high-volume server latency telemetry automatically to flag dangerous spikes.",
      workingProgram = """# Automated AI telemetry anomaly monitor
latencies_ms = [18, 21, 19, 22, 185, 20, 23, 210, 19]
baseline = sum(latencies_ms[:4]) / 4
threshold = baseline * 3

alerts = [(idx, val) for idx, val in enumerate(latencies_ms) if val > threshold]
print(f"Baseline={baseline:.1f}ms, Alert Threshold>{threshold:.1f}ms")
print(f"Detected {len(alerts)} anomalies: {alerts}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python ai_importance.py` to detect abnormal latency events.",
      sampleInput = "latencies_ms = [18, 21, 19, 22, 185, 20, 23, 210, 19]",
      sampleStdin = "",
      expectedOutput = """Baseline=20.0ms, Alert Threshold>60.0ms
Detected 2 anomalies: [(4, 185), (7, 210)]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("baseline = sum(latencies_ms[:4]) / 4", "Establishes normal operating baseline from initial healthy observations."),
        AiLineExplanation("threshold = baseline * 3", "Sets an automated triage boundary."),
        AiLineExplanation("[(idx, val) for ...]", "Extracts every anomalous timestamp without manual log scanning.")
      ),
      realWorldApplications = listOf("Early sepsis and diabetic retinopathy screening", "Real-time cloud intrusion defense", "Precision agriculture yield prediction"),
      advantages = listOf("Zero fatigue during continuous 24/7 monitoring", "Faster triage of urgent edge events"),
      disadvantages = listOf("Over-reliance can atrophy manual auditing skills"),
      practicalUseCases = listOf("Automated QA log alerts", "Personalized learning dashboards"),
      importantNotes = listOf("AI achieves maximum value when paired with domain experts rather than deployed blindly.", "Always log model decisions for post-incident review."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Where does AI outperform traditional human workflows most clearly?", "Tasks involving massive data volume, microsecond latency, repetitive screening, or multidimensional pattern correlation."),
        AiLessonInterviewQa("What is Human-in-the-Loop (HITL) AI?", "A workflow where AI handles bulk triage and low-risk predictions while escalating uncertain or high-stakes cases to human experts.")
      ),
      practiceQuestions = listOf("Compute the alert percentage out of total logs.", "Use median instead of mean for baseline robustness."),
      mcqs = listOf(
        AiLessonMcq("What does Human-in-the-Loop (HITL) mean?", listOf("Removing humans completely", "Combining automated AI triage with human oversight for edge cases", "Running code only during business hours", "Storing passwords in plain text"), 1, "HITL combines AI speed with human judgment on uncertain or critical decisions."),
        AiLessonMcq("Why is AI crucial for cybersecurity logs?", listOf("Log volumes exceed manual human reading speeds", "AI disables all firewalls", "Logs are always under 10 lines", "Hackers use only Python"), 0, "AI flags subtle anomalies across millions of real-time log lines instantly.")
      )
    ),
    AiLesson(
      id = "ai_t_006", number = 6, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "How Artificial Intelligence Works",
      introduction = "AI is not magic—it is a structured engineering pipeline turning raw inputs into mathematical representations, training parameters via feedback, and serving predictions.",
      definition = "Artificial Intelligence works through a pipeline of data ingestion, preprocessing/encoding, model training or rule inference, validation against benchmarks, and production deployment with continuous monitoring.",
      detailedExplanation = "Whether building a classifier, search agent, or Large Language Model, inputs (words, pixels, numbers) are first encoded into numerical vectors. A model applies parameterized mathematical operations (like linear combinations, trees, or neural layers) to output probabilities or actions. During training, a loss function measures error and an optimizer adjusts weights to minimize that error.",
      completeConceptInfo = "Key loop: Input -> Preprocessing -> Representation (Vectors/Features) -> Model Inference -> Loss/Reward Evaluation -> Weight Update -> Deployment.",
      importantTerminology = listOf(
        AiTermItem("Encoding / Vectorization", "Converting text, images, or categories into numeric arrays computers can multiply."),
        AiTermItem("Model Weights", "Learned numerical parameters storing patterns discovered during training."),
        AiTermItem("Loss Function", "Formula quantifying how wrong a model's prediction is compared to ground truth.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Training Phase", "Offline iterative adjustment of weights on historical examples."),
        AiClassificationItem("Inference Phase", "Fast forward pass scoring live unseen user inputs.")
      ),
      workingPrinciples = "Prediction = f_theta(x). Training seeks theta* minimizing Sum Loss(y_true, f_theta(x)) over training pairs.",
      architectureComponents = "Data Store -> Feature Encoder -> Model Engine -> Evaluator -> Serving API.",
      syntax = """# Canonical AI pipeline
X_vec = encode(raw_inputs)
y_pred = forward_pass(X_vec, weights)
loss = compute_loss(y_true, y_pred)
weights = update_weights(weights, loss)""",
      exampleSummary = "Train a 1-parameter AI weight via numerical error reduction in 4 epochs and test inference.",
      workingProgram = """# How AI learns a numerical weight from data
x_train = [1.0, 2.0, 3.0, 4.0]
y_train = [3.0, 6.0, 9.0, 12.0]

w = 0.5
lr = 0.05
for epoch in range(1, 5):
    grad = sum(2 * (w * x - y) * x for x, y in zip(x_train, y_train)) / len(x_train)
    w -= lr * grad
    mse = sum((w * x - y) ** 2 for x, y in zip(x_train, y_train)) / len(x_train)
    print(f"Epoch {epoch}: weight={w:.3f}, loss={mse:.4f}")

print(f"Inference for x=5 -> {w * 5:.2f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python how_ai_works.py` to watch weight training converge toward 3.0.",
      sampleInput = "x_train=[1,2,3,4], y_train=[3,6,9,12]",
      sampleStdin = "",
      expectedOutput = """Epoch 1: weight=2.375, loss=2.9297
Epoch 2: weight=2.844, loss=0.1831
Epoch 3: weight=2.961, loss=0.0114
Epoch 4: weight=2.990, loss=0.0007
Inference for x=5 -> 14.95""",
      lineByLineExplanation = listOf(
        AiLineExplanation("w = 0.5", "Initializes the learnable model parameter."),
        AiLineExplanation("grad = sum(2 * (w * x - y) * x ...)", "Computes gradient showing direction and slope of error."),
        AiLineExplanation("w -= lr * grad", "Steps the weight downhill to lower error."),
        AiLineExplanation("print(f\"Inference for x=5 -> {w * 5:.2f}\")", "Runs trained weight on a brand-new input.")
      ),
      realWorldApplications = listOf("Credit risk scoring pipelines", "Demand forecasting engines", "Speech-to-text acoustic models"),
      advantages = listOf("Unified pipeline works across numeric, text, and vision modalities", "Modular stages simplify debugging"),
      disadvantages = listOf("Silent data leakage between train and test breaks real-world accuracy"),
      practicalUseCases = listOf("Building end-to-end training & serving workflows"),
      importantNotes = listOf("AI models operate on numbers—even LLMs convert words into numerical token IDs and vectors.", "Training and inference must apply identical preprocessing."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Explain training vs inference.", "Training iteratively updates parameters to minimize loss on labeled/unlabeled data; inference freezes parameters and computes outputs for live inputs."),
        AiLessonInterviewQa("Why must raw inputs be vectorized?", "CPU/GPU matrix units perform dot products and tensor math only on numerical arrays, not raw strings.")
      ),
      practiceQuestions = listOf("Run for 8 epochs and observe loss approaching zero.", "Add a bias parameter b so predictions equal w * x + b."),
      mcqs = listOf(
        AiLessonMcq("What does a loss function measure during AI training?", listOf("Network download speed", "Discrepancy between predicted and true values", "Disk storage size", "Screen resolution"), 1, "Loss quantifies prediction error so optimizers know how to adjust weights."),
        AiLessonMcq("Which phase updates model weights?", listOf("Training", "Static deployment", "UI rendering", "Token printing"), 0, "Weights update during training and remain frozen during standard inference.")
      )
    ),
    AiLesson(
      id = "ai_t_007", number = 7, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "Characteristics of AI",
      introduction = "What separates an AI system from an ordinary CRUD application? Five core engineering traits define intelligent behavior.",
      definition = "Key characteristics of AI include Perception, Learning from Experience, Reasoning under Uncertainty, Autonomy, and Adaptability to unseen inputs.",
      detailedExplanation = "1) Perception allows reading unstructured text, audio, or images. 2) Learning updates internal representations from feedback or datasets. 3) Reasoning connects facts to infer unstated conclusions. 4) Autonomy lets agents execute multi-step plans with minimal hand-holding. 5) Adaptability handles noisy or shifted environments gracefully.",
      completeConceptInfo = "Not every AI system maximizes all five equally: a thermostat agent emphasizes autonomy and perception, whereas an LLM emphasizes language generation and in-context reasoning.",
      importantTerminology = listOf(
        AiTermItem("Autonomy", "Ability to act without constant human step-by-step confirmation."),
        AiTermItem("Robustness", "Graceful accuracy retention even under noisy or corrupted inputs."),
        AiTermItem("Self-Correction", "Detecting errors via feedback and revising outputs or plans.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Perceptual Traits", "Handling vision, speech, and natural unstructured signals."),
        AiClassificationItem("Cognitive Traits", "Probabilistic inference, planning, memory, and adaptation.")
      ),
      workingPrinciples = "System capability = weighted integration of Perception + Representation + Adaptation + Action.",
      architectureComponents = "Input Normalizer -> Adaptive Memory -> Probabilistic Engine -> Policy Actuator.",
      syntax = """# Adaptive AI confidence check before autonomous action
if confidence >= auto_threshold:
    execute_action()
else:
    request_human_review()""",
      exampleSummary = "Evaluate AI readiness scores across the 5 defining characteristics for candidate systems.",
      workingProgram = """# Scoring AI systems by core intelligent characteristics
systems = {
    "Static Calculator": {"perception": 1, "learning": 0, "reasoning": 2, "autonomy": 1},
    "Spam Filter": {"perception": 6, "learning": 8, "reasoning": 6, "autonomy": 8},
    "Autonomous Drone": {"perception": 9, "learning": 8, "reasoning": 8, "autonomy": 9}
}

for name, traits in systems.items():
    avg = sum(traits.values()) / len(traits)
    tier = "Intelligent Agent" if avg >= 5.0 else "Deterministic Tool"
    print(f"{name:18s} -> avg={avg:.2f} ({tier})")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python ai_characteristics.py` to inspect system capability tiers.",
      sampleInput = "Predefined trait scores",
      sampleStdin = "",
      expectedOutput = """Static Calculator  -> avg=1.00 (Deterministic Tool)
Spam Filter        -> avg=7.00 (Intelligent Agent)
Autonomous Drone   -> avg=8.50 (Intelligent Agent)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("systems = {...}", "Maps candidate software systems to four measurable AI trait dimensions."),
        AiLineExplanation("avg = sum(traits.values()) / len(traits)", "Computes average intelligence capability profile."),
        AiLineExplanation("tier = \"Intelligent Agent\" if avg >= 5.0 ...", "Categorizes systems distinguishing deterministic scripts from adaptive AI.")
      ),
      realWorldApplications = listOf("Robotics fleet diagnostics", "Enterprise AI readiness audits"),
      advantages = listOf("Clarifies whether a problem truly needs AI vs simple deterministic code"),
      disadvantages = listOf("Higher autonomy increases blast radius if poorly tested"),
      practicalUseCases = listOf("Product capability evaluation", "Confidence-gated automation"),
      importantNotes = listOf("Never force AI onto simple problems solvable cleanly with 5 lines of deterministic SQL or math.", "Autonomy must match risk severity."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Name four defining characteristics of an AI system.", "Learning from data/experience, reasoning under uncertainty, perceptual understanding, and goal-directed adaptability."),
        AiLessonInterviewQa("When should you avoid using AI?", "When deterministic business rules, simple lookup tables, or exact math already solve the task with 100% reliability.")
      ),
      practiceQuestions = listOf("Add an 'adaptability' trait to all entries and re-rank.", "Sort systems from highest to lowest average."),
      mcqs = listOf(
        AiLessonMcq("Which trait describes handling noisy inputs gracefully without crashing?", listOf("Brittle parsing", "Robustness & Adaptability", "Hardcoding", "Manual rebooting"), 1, "Robust adaptive AI tolerates noisy variations in real-world inputs."),
        AiLessonMcq("Should every software problem use AI?", listOf("Yes, always", "No, deterministic logic is preferred when rules are exact and static", "Only on weekends", "Only if written in assembly"), 1, "Use deterministic rules whenever exact logic suffices.")
      )
    ),
    AiLesson(
      id = "ai_t_008", number = 8, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "Types of Artificial Intelligence",
      introduction = "AI is systematically classified along two complementary taxonomies: Capability Level (Narrow, General, Super) and Functional Memory (Reactive, Limited Memory, Theory of Mind, Self-Aware).",
      definition = "Types of AI categorize systems either by scope of intelligence (ANI, AGI, ASI) or by internal state and social cognition (Reactive, Limited Memory, Theory of Mind, Self-Aware).",
      detailedExplanation = "Every deployed AI system today—including LLMs, self-driving vision stacks, and chess engines—belongs to Narrow AI (Artificial Narrow Intelligence) paired functionally with Reactive or Limited Memory architectures. General AI (human-level cross-domain transfer) and Super AI remain active research frontiers, as do Theory of Mind and Self-Aware systems.",
      completeConceptInfo = "Taxonomies clarify hype from engineering reality: calling a chatbot 'self-aware' confuses conversational fluency with functional self-consciousness.",
      importantTerminology = listOf(
        AiTermItem("Capability Taxonomy", "ANI (Narrow), AGI (General), ASI (Superintelligent)."),
        AiTermItem("Functionality Taxonomy", "Reactive, Limited Memory, Theory of Mind, Self-Aware."),
        AiTermItem("State Persistence", "Whether past observations inform current action choices.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("By Capability", "Narrow AI (realized), General AI (research), Super AI (hypothetical)."),
        AiClassificationItem("By Functionality", "Reactive (stateless), Limited Memory (stateful), Theory of Mind, Self-Aware.")
      ),
      workingPrinciples = "Moving up capability tiers requires broader cross-task transfer, episodic memory, world modeling, and continual adaptation.",
      architectureComponents = "Task-Specific Model (ANI) vs Unified Cross-Modal Reasoning Core (AGI).",
      syntax = """# Classifying an AI spec across Capability & Functionality
spec = {"capability": "Narrow AI", "functionality": "Limited Memory"}""",
      exampleSummary = "Build an AI taxonomy lookup utility distinguishing capability vs functionality tiers.",
      workingProgram = """# AI Classification Taxonomy Lookup
ai_catalog = [
    ("Deep Blue Chess", "Narrow AI", "Reactive"),
    ("Autonomous Car Tracker", "Narrow AI", "Limited Memory"),
    ("Medical Vision Classifier", "Narrow AI", "Reactive"),
    ("Hypothetical Polymath Robot", "General AI", "Theory of Mind")
]

filter_cap = input().strip() or "Narrow AI"
print(f"Systems matching capability='{filter_cap}':")
for name, cap, func in ai_catalog:
    if cap.lower() == filter_cap.lower():
        print(f"  - {name} [{func}]")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python ai_types.py` and enter Narrow AI or General AI.",
      sampleInput = "Narrow AI",
      sampleStdin = "Narrow AI",
      expectedOutput = """Systems matching capability='Narrow AI':
  - Deep Blue Chess [Reactive]
  - Autonomous Car Tracker [Limited Memory]
  - Medical Vision Classifier [Reactive]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("ai_catalog = [...]", "Stores example AI systems tagged with capability and functionality tiers."),
        AiLineExplanation("if cap.lower() == filter_cap.lower():", "Filters matching systems cleanly ignoring letter casing.")
      ),
      realWorldApplications = listOf("System design documentation", "Risk & compliance classification"),
      advantages = listOf("Prevents misleading marketing claims", "Maps product goals to realistic architectures"),
      disadvantages = listOf("Boundaries between broad narrow AI and early AGI blur in benchmarks"),
      practicalUseCases = listOf("Categorizing enterprise AI tools for governance"),
      importantNotes = listOf("All current commercial AI applications fall under Narrow AI.", "Reactive vs Limited Memory distinguishes stateless scoring from temporal/history-aware models."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What are the two major ways to classify AI?", "By Capability (Narrow, General, Super) and by Functionality (Reactive, Limited Memory, Theory of Mind, Self-Aware)."),
        AiLessonInterviewQa("Which AI type powers modern chatbots and vision systems?", "Narrow AI (specifically Limited Memory / context-window architectures), even when capable across diverse text tasks.")
      ),
      practiceQuestions = listOf("Add functionality filtering alongside capability filtering.", "Count how many items fall into each tier."),
      mcqs = listOf(
        AiLessonMcq("How many capability categories exist in standard AI taxonomy?", listOf("2", "3 (Narrow, General, Super)", "6", "10"), 1, "Capability classification defines Narrow AI, General AI, and Super AI."),
        AiLessonMcq("Which two functional AI types exist in production today?", listOf("Theory of Mind & Self-Aware", "Reactive Machines & Limited Memory", "Self-Aware & Super AI", "None"), 1, "Reactive and Limited Memory systems represent realized production AI.")
      )
    ),
    AiLesson(
      id = "ai_t_009", number = 9, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "Narrow AI (Weak AI)",
      introduction = "Narrow AI powers every useful AI product in industry today—from voice assistants and spam detectors to medical imaging diagnostics.",
      definition = "Artificial Narrow Intelligence (ANI), or Weak AI, is an AI system designed and trained to excel within a specific, bounded domain or task family without possessing general human consciousness.",
      detailedExplanation = "Narrow AI can outperform top human experts on targeted tasks—playing Go, transcribing speech, predicting protein folds, or writing boilerplate code—yet it cannot independently invent new physics or drive a bicycle when trained solely on chest X-rays. Specialization lets Narrow AI achieve high reliability and predictable inference budgets.",
      completeConceptInfo = "Even multi-task foundation LLMs are classified as broad Narrow AI because they lack grounded embodiment, persistent autonomous agency, and genuine consciousness.",
      importantTerminology = listOf(
        AiTermItem("Domain Specialization", "Restricting inputs and objective metrics to a well-defined task scope."),
        AiTermItem("Out-of-Distribution (OOD)", "Inputs significantly different from training data where Narrow AI degrades sharply.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Single-Task ANI", "OCR reader, fraud classifier, or chess engine."),
        AiClassificationItem("Broad Multi-Task ANI", "Modern multimodal LLMs trained across diverse text/code tasks.")
      ),
      workingPrinciples = "Optimizes narrow objective L(y, f(x)) over bounded domain distribution P(X, Y).",
      architectureComponents = "Domain Input Schema -> Specialized Model -> Confidence Threshold -> Bounded Action.",
      syntax = """# Narrow AI confidence guard checking domain bounds
if not is_in_domain(input_payload):
    raise ValueError("Input outside trained Narrow AI domain")""",
      exampleSummary = "Implement a domain-bounded Narrow AI spam detector with explicit out-of-domain guarding.",
      workingProgram = """# Narrow AI Email Spam Classifier with domain guard
spam_words = {"lottery", "winner", "urgent", "free", "prize"}

def narrow_spam_detector(subject):
    if not isinstance(subject, str) or len(subject.strip()) < 3:
        return "REJECTED: Input outside email subject domain"
    tokens = set(subject.lower().split())
    hits = tokens & spam_words
    score = len(hits) / max(1, len(tokens))
    label = "SPAM" if hits else "HAM"
    return f"{label} (matched={sorted(hits)}, ratio={score:.2f})"

subject = input().strip() or "Claim your free lottery prize now"
print(narrow_spam_detector(subject))""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python narrow_ai.py` with an email subject line.",
      sampleInput = "Claim your free lottery prize now",
      sampleStdin = "Claim your free lottery prize now",
      expectedOutput = "SPAM (matched=['free', 'lottery', 'prize'], ratio=0.50)",
      lineByLineExplanation = listOf(
        AiLineExplanation("if not isinstance(subject, str) ...", "Enforces the narrow domain boundary safely."),
        AiLineExplanation("hits = tokens & spam_words", "Intersects input words against domain indicators."),
        AiLineExplanation("label = \"SPAM\" if hits else \"HAM\"", "Outputs specialized binary classification.")
      ),
      realWorldApplications = listOf("Apple Face ID", "Google Translate", "Netflix movie recommendation engine", "AlphaFold 3"),
      advantages = listOf("High accuracy and speed within target domains", "Easy to benchmark, monitor, and deploy safely"),
      disadvantages = listOf("Brittle outside its trained domain; fails silently on OOD shifts"),
      practicalUseCases = listOf("Invoice field extraction", "Automated code linting assistants"),
      importantNotes = listOf("Narrow does not mean weak performance—AlphaGo and spam filters achieve superhuman task performance.", "Always implement domain validation before serving Narrow AI."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why is Weak AI actually strong in industry?", "Constraining the task allows huge accuracy, low latency, and deterministic risk testing."),
        AiLessonInterviewQa("What happens when Narrow AI receives out-of-distribution input?", "Its accuracy drops sharply because learned decision boundaries do not extrapolate reliably.")
      ),
      practiceQuestions = listOf("Add a confidence tier: High/Medium/Low spam risk.", "Test empty strings and verify domain guard response."),
      mcqs = listOf(
        AiLessonMcq("Which statement about Narrow AI is true?", listOf("It possesses human consciousness", "It excels at specific tasks and represents all current production AI", "It solves every task without retraining", "It refuses numerical math"), 1, "All production AI systems today are Narrow AI specializing in specific tasks."),
        AiLessonMcq("Why does Narrow AI fail on out-of-distribution data?", listOf("Because Python lacks floats", "Its learned patterns only reflect the distribution it trained on", "Because RAM clears automatically", "Because GPUs reject strings"), 1, "Narrow models rely on statistical patterns from their training distribution.")
      )
    ),
    AiLesson(
      id = "ai_t_010", number = 10, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "General AI (AGI)",
      introduction = "Artificial General Intelligence (AGI) is the grand long-term frontier of AI—machines capable of learning and reasoning across virtually any intellectual task humans perform.",
      definition = "Artificial General Intelligence (Strong AI) refers to a hypothetical or emerging AI system capable of transferring knowledge, reasoning abstractly, planning long-horizon goals, and learning novel skills across arbitrary domains at or above human versatility.",
      detailedExplanation = "Unlike Narrow AI, which needs task-specific retraining, an AGI could seamlessly read a chemistry paper, debug kernel drivers, compose music, navigate physical spaces, and invent unfamiliar strategies using minimal examples. Achieving AGI requires breakthroughs in continual learning without catastrophic forgetting, causal reasoning, grounded world models, and long-term memory.",
      completeConceptInfo = "Active challenges toward AGI include sample efficiency (learning from 5 examples instead of 5 million), physical common sense, symbolic-neural integration, and verifiable safety.",
      importantTerminology = listOf(
        AiTermItem("Transfer Learning", "Reusing skills learned in one domain to rapidly master an unfamiliar domain."),
        AiTermItem("Catastrophic Forgetting", "Tendency of neural nets to erase old skills when trained on new tasks."),
        AiTermItem("World Model", "Internal simulator predicting how actions alter physical or abstract environments.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Human-Level AGI", "Matches median skilled human versatility across cognitive benchmarks."),
        AiClassificationItem("Embodied AGI", "Combines abstract reasoning with real-world physical robotics interaction.")
      ),
      workingPrinciples = "Unified Cognitive Core = Episodic Memory + Causal World Model + Continual Self-Improving Skill Library.",
      architectureComponents = "Multimodal Sensors -> Global Workspace Memory -> Causal Planner -> Skill Acquisition Loop.",
      syntax = """# Conceptual cross-task transfer capability check
assert agi.solve("chess") and agi.solve("chemistry") and agi.learn_new_task(few_shots)""",
      exampleSummary = "Evaluate skill-transfer readiness scores across candidate milestones toward General AI.",
      workingProgram = """# Evaluating Generalization Breadth across disparate domains
domains = ["Math", "Vision", "Coding", "Planning", "Robotics"]
models = {
    "Specialized_CNN": [0, 95, 0, 0, 10],
    "LLM_Agent": [82, 70, 88, 72, 20],
    "Target_AGI": [95, 95, 95, 95, 95]
}

for name, scores in models.items():
    breadth = sum(1 for s in scores if s >= 70)
    min_skill = min(scores)
    print(f"{name:16s} -> competent_domains={breadth}/{len(domains)}, bottleneck={min_skill}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python agi_benchmark.py` to see why minimum bottleneck skill defines AGI breadth.",
      sampleInput = "5-domain benchmark scores",
      sampleStdin = "",
      expectedOutput = """Specialized_CNN  -> competent_domains=1/5, bottleneck=0
LLM_Agent        -> competent_domains=4/5, bottleneck=20
Target_AGI       -> competent_domains=5/5, bottleneck=95""",
      lineByLineExplanation = listOf(
        AiLineExplanation("breadth = sum(1 for s in scores if s >= 70)", "Counts how many independent domains exceed competence threshold."),
        AiLineExplanation("min_skill = min(scores)", "Highlights the weakest domain bottleneck blocking true generality.")
      ),
      realWorldApplications = listOf("Autonomous scientific research collaborators", "Universal robotics assistants"),
      advantages = listOf("Zero manual re-engineering for brand-new problem domains", "Unified knowledge synthesis across science and engineering"),
      disadvantages = listOf("Currently unrealized; poses severe alignment, control, and verification challenges"),
      practicalUseCases = listOf("Benchmarking frontier multi-modal models"),
      importantNotes = listOf("High scores on standardized exams alone do not equal AGI if physical common sense or continual learning fails.", "AGI remains an open scientific milestone."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What separates AGI from Narrow AI?", "Cross-domain generalization, autonomous skill acquisition from minimal examples, and flexible common-sense reasoning without task-specific retraining."),
        AiLessonInterviewQa("What is catastrophic forgetting?", "When training a neural network on Task B overwrites weights critical for previously mastered Task A.")
      ),
      practiceQuestions = listOf("Compute average vs minimum score for each model.", "Add a 'CommonSense' domain column."),
      mcqs = listOf(
        AiLessonMcq("Which challenge refers to losing prior skills when learning a new task?", listOf("Gradient Boost", "Catastrophic Forgetting", "Tokenization", "Normalization"), 1, "Catastrophic forgetting erases older task weights during sequential neural training."),
        AiLessonMcq("Does AGI exist commercially today?", listOf("Yes, on every phone", "No, it remains an active frontier of AI research", "Yes, since 1956", "Only inside HTML"), 1, "True human-versatile AGI remains under active research.")
      )
    ),
    AiLesson(
      id = "ai_t_011", number = 11, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "Super AI (ASI)",
      introduction = "Artificial Superintelligence (ASI) explores the theoretical milestone where machine intelligence surpasses collective human cognitive capacity across every domain.",
      definition = "Artificial Superintelligence (ASI) is a theoretical stage of AI in which machine intellect far exceeds the brightest human minds in scientific creativity, strategic planning, engineering, and social judgment.",
      detailedExplanation = "Coined and analyzed by philosophers and pioneers such as I.J. Good ('intelligence explosion') and Nick Bostrom, ASI sits beyond AGI. Once an AGI can recursively improve its own architectures, training algorithms, and hardware designs faster than humans, capabilities could compound rapidly. Therefore, AI safety research focuses heavily on verifiable containment, interpretability, and value alignment before such thresholds arrive.",
      completeConceptInfo = "Key safety concepts around ASI include recursive self-improvement, instrumental convergence (systems seeking power/resources as sub-goals), and scalable oversight.",
      importantTerminology = listOf(
        AiTermItem("Intelligence Explosion", "Hypothesis that an AI able to upgrade its own design rapidly compounds into ASI."),
        AiTermItem("Instrumental Convergence", "Tendency of diverse goals to share sub-goals like self-preservation or resource acquisition."),
        AiTermItem("Scalable Oversight", "Methods enabling humans to reliably supervise systems smarter than themselves.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Speed Superintelligence", "Human-quality thinking running millions of times faster."),
        AiClassificationItem("Quality Superintelligence", "Deep qualitative leaps in discovery beyond human conceptual reach.")
      ),
      workingPrinciples = "Hypothetical self-improvement loop: Capability_t+1 = Improve(Capability_t, Compute_t) where improvement rate accelerates with capability.",
      architectureComponents = "Self-Modifying Research Core + Safety Alignment Verifier + Human Oversight Constraint Layer.",
      syntax = """# Safety check: capability growth must never outpace alignment verification
assert alignment_score >= capability_tier_threshold""",
      exampleSummary = "Simulate bounded vs unbounded recursive capability scaling and highlight safety alignment checkpoints.",
      workingProgram = """# Conceptual simulation of capability vs oversight checks
capability = 1.0
oversight_limit = 5.0

for cycle in range(1, 6):
    capability *= 1.5
    status = "SAFE" if capability <= oversight_limit else "HALT: EXCEEDS OVERSIGHT"
    print(f"Cycle {cycle}: capability={capability:.2f} -> {status}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python asi_oversight.py` to observe exponential growth crossing static oversight thresholds.",
      sampleInput = "Exponential growth rate = 1.5x per cycle",
      sampleStdin = "",
      expectedOutput = """Cycle 1: capability=1.50 -> SAFE
Cycle 2: capability=2.25 -> SAFE
Cycle 3: capability=3.38 -> SAFE
Cycle 4: capability=5.06 -> HALT: EXCEEDS OVERSIGHT
Cycle 5: capability=7.59 -> HALT: EXCEEDS OVERSIGHT""",
      lineByLineExplanation = listOf(
        AiLineExplanation("capability *= 1.5", "Models compounding capability growth across self-improvement iterations."),
        AiLineExplanation("if capability <= oversight_limit", "Checks whether safety verification remains intact."),
        AiLineExplanation("print(...)", "Flags exact iteration where oversight breaks.")
      ),
      realWorldApplications = listOf("Long-horizon AI safety & alignment policy research", "AI risk governance frameworks"),
      advantages = listOf("Theoretically could cure complex diseases, fuse energy, and solve grand physics problems"),
      disadvantages = listOf("Existential control risk if goals diverge even slightly from human wellbeing"),
      practicalUseCases = listOf("Designing safety circuit breakers and capability evaluations"),
      importantNotes = listOf("ASI is purely theoretical today—understand the distinction cleanly between deployed Narrow AI and speculative ASI.", "AI safety engineering builds guardrails incrementally today."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What is the difference between AGI and ASI?", "AGI matches human-level cognitive versatility; ASI vastly surpasses collective human intelligence across every field."),
        AiLessonInterviewQa("Why do researchers study AI alignment before ASI exists?", "Because correcting misaligned objectives in highly capable autonomous systems becomes dramatically harder after deployment.")
      ),
      practiceQuestions = listOf("Modify oversight_limit to scale at 1.2x per cycle and inspect when crossing happens.", "Print the safety margin remaining each cycle."),
      mcqs = listOf(
        AiLessonMcq("What term describes an AI accelerating its own intellectual upgrades?", listOf("Intelligence Explosion", "Static Typing", "Garbage Collection", "Minification"), 0, "I.J. Good described recursive self-improvement as an 'intelligence explosion'."),
        AiLessonMcq("Is Super AI (ASI) currently deployed?", listOf("Yes, in smartphones", "No, ASI is purely theoretical", "Yes, since 2012", "Only in SQL databases"), 1, "Neither AGI nor ASI is currently realized.")
      )
    ),
    AiLesson(
      id = "ai_t_012", number = 12, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "AI vs Machine Learning",
      introduction = "Students frequently treat 'AI' and 'Machine Learning' as synonyms, yet their relationship is strictly nested: every Machine Learning technique is AI, but not all AI uses Machine Learning.",
      definition = "Artificial Intelligence is the broad engineering goal of creating intelligent behavior, whereas Machine Learning is the specific subset of AI algorithms that infer mathematical models from data rather than following explicit rules.",
      detailedExplanation = "For example, an A* pathfinding GPS planner or a rule-based medical Expert System exhibits Artificial Intelligence without training weights on historical data—so it is AI, not ML. Conversely, Random Forests, Linear Regression, and SVMs learn parameters directly from datasets, making them Machine Learning inside the wider AI umbrella.",
      completeConceptInfo = "Decision heuristic: Does behavior improve from data experience (`fit(X, y)`)? -> Machine Learning. Does it act intelligently using search/logic/ML? -> Artificial Intelligence.",
      importantTerminology = listOf(
        AiTermItem("Symbolic AI (Non-ML)", "Rule engines, Minimax chess trees, and logic solvers programmed directly by engineers."),
        AiTermItem("Statistical ML", "Algorithms optimizing parameters from historical examples.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("AI without ML", "A* search, Minimax game trees, Knowledge Graph inference."),
        AiClassificationItem("AI powered by ML", "Spam classifiers, demand regressors, recommendation clustering.")
      ),
      workingPrinciples = "ML learns mapping f: X -> y from data; Symbolic AI searches or applies logical rules R over state S.",
      architectureComponents = "AI = { Search, Logic, Planning, Robotics, Machine Learning{ Supervised, Unsupervised, RL } }.",
      syntax = """# Non-ML AI (shortest path heuristic search) vs ML AI (model.fit(X, y))""",
      exampleSummary = "Compare a deterministic non-ML rule engine against a data-trained ML linear learner on the same decision problem.",
      workingProgram = """# Non-ML Rule AI vs Data-Learned ML Threshold
scores = [35, 48, 52, 70, 88]
labels = [0, 0, 1, 1, 1]

# 1) Non-ML Symbolic Rule AI: human fixes cutoff = 60
rule_preds = [1 if s >= 60 else 0 for s in scores]

# 2) Machine Learning AI: learns optimal cutoff from labeled history
neg_max = max(s for s, y in zip(scores, labels) if y == 0)
pos_min = min(s for s, y in zip(scores, labels) if y == 1)
ml_cutoff = (neg_max + pos_min) / 2
ml_preds = [1 if s >= ml_cutoff else 0 for s in scores]

print(f"Human Rule AI preds (cutoff=60): {rule_preds}")
print(f"Learned ML AI cutoff={ml_cutoff}, preds: {ml_preds}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python ai_vs_ml.py` to compare fixed rule predictions vs learned threshold predictions.",
      sampleInput = "scores=[35, 48, 52, 70, 88]",
      sampleStdin = "",
      expectedOutput = """Human Rule AI preds (cutoff=60): [0, 0, 0, 1, 1]
Learned ML AI cutoff=50.0, preds: [0, 0, 1, 1, 1]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("rule_preds = [1 if s >= 60 ...]", "Applies explicit human-authored threshold without inspecting training labels."),
        AiLineExplanation("ml_cutoff = (neg_max + pos_min) / 2", "Derives decision boundary mathematically from historical examples.")
      ),
      realWorldApplications = listOf("Choosing between business rules engines and ML predictors", "Hybrid Fraud Systems combining hard compliance rules + ML risk scores"),
      advantages = listOf("Helps engineering teams avoid unnecessary ML complexity when logic suffices"),
      disadvantages = listOf("Blurring terms makes system specifications ambiguous"),
      practicalUseCases = listOf("Hybrid rule + ML credit underwriting"),
      importantNotes = listOf("ML is a subset of AI—never say 'AI vs ML' as if they are mutually exclusive.", "Hybrid AI combines rules for safety guarantees with ML for pattern accuracy."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Give an example of AI that is NOT Machine Learning.", "A* pathfinding in GPS navigation, Minimax chess search, or a rule-based diagnostic Expert System."),
        AiLessonInterviewQa("Why are ML models preferred over manual rules for vision or spam?", "Writing pixel or phrasing rules by hand is impossible at scale, whereas ML learns patterns directly from labeled examples.")
      ),
      practiceQuestions = listOf("Compute accuracy percentage for both predictors against labels.", "Test another dataset where cutoff=60 fails more cases."),
      mcqs = listOf(
        AiLessonMcq("Which statement accurately describes the relationship between AI and ML?", listOf("ML is completely separate from AI", "Machine Learning is a subset of Artificial Intelligence", "AI is a subset of Linear Regression", "They are identical algorithms"), 1, "Machine Learning is a core subset inside the broader Artificial Intelligence field."),
        AiLessonMcq("Which system exemplifies AI without Machine Learning?", listOf("Random Forest", "A* heuristic pathfinding", "CNN image classifier", "Logistic Regression"), 1, "A* uses a graph heuristic rather than training weights on data.")
      )
    ),
    AiLesson(
      id = "ai_t_013", number = 13, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "AI vs Deep Learning",
      introduction = "Deep Learning powers modern speech recognition, GPT chatbots, and self-driving vision—understanding how it sits inside Machine Learning and AI prevents costly over-engineering.",
      definition = "Deep Learning (DL) is a specialized subset of Machine Learning that stacks multiple nonlinear Artificial Neural Network layers to learn hierarchical features directly from raw data.",
      detailedExplanation = "While classical Machine Learning (e.g., XGBoost, SVM) typically expects human-engineered tabular columns and runs swiftly on CPUs, Deep Learning extracts edges -> shapes -> objects automatically from raw images, waveforms, or token sequences. However, Deep Learning requires far larger datasets, GPU compute, and hyperparameter tuning.",
      completeConceptInfo = "Nesting hierarchy: Artificial Intelligence -> Machine Learning -> Neural Networks -> Deep Learning.",
      importantTerminology = listOf(
        AiTermItem("Representation Learning", "Automatic discovery of useful internal features across neural layers."),
        AiTermItem("Deep Architecture", "Neural networks containing multiple hidden transformation layers.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Classical ML (Shallow)", "Fast CPU training, ideal for tabular business data under 1M rows."),
        AiClassificationItem("Deep Learning", "Excels on unstructured data: images, audio, video, and natural text.")
      ),
      workingPrinciples = "Layer_k+1 = Activation(W_k * Layer_k + b_k), chaining simple matrix multiplications into rich hierarchical concepts.",
      architectureComponents = "Raw Input -> Low-Level Feature Layers -> High-Level Concept Layers -> Output Head.",
      syntax = """# Shallow linear ML vs 2-layer Deep Nonlinear transformation
h = relu(W1 @ x + b1)
out = sigmoid(W2 @ h + b2)""",
      exampleSummary = "Show how a single linear layer fails XOR while a deeper 2-layer neural step succeeds.",
      workingProgram = """# Demonstrating why depth solves nonlinear patterns (XOR)
def step(z):
    return 1 if z >= 0 else 0

def two_layer_xor(x1, x2):
    h1 = step(x1 + x2 - 0.5)       # OR neuron
    h2 = step(-x1 - x2 + 1.5)      # NAND neuron
    return step(h1 + h2 - 1.5)     # AND combines hidden features

for x1, x2 in [(0,0), (0,1), (1,0), (1,1)]:
    print(f"XOR({x1}, {x2}) -> {two_layer_xor(x1, x2)}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python dl_vs_ai.py` to verify multi-layer separation of XOR.",
      sampleInput = "All 4 binary inputs (0,0)..(1,1)",
      sampleStdin = "",
      expectedOutput = """XOR(0, 0) -> 0
XOR(0, 1) -> 1
XOR(1, 0) -> 1
XOR(1, 1) -> 0""",
      lineByLineExplanation = listOf(
        AiLineExplanation("h1 = step(x1 + x2 - 0.5)", "First hidden unit learns logical OR representation."),
        AiLineExplanation("h2 = step(-x1 - x2 + 1.5)", "Second hidden unit learns logical NAND representation."),
        AiLineExplanation("step(h1 + h2 - 1.5)", "Output layer combines learned hidden abstractions to compute XOR.")
      ),
      realWorldApplications = listOf("Autonomous vehicle pedestrian detection", "Neural machine translation", "Voice cloning and speech recognition"),
      advantages = listOf("Eliminates manual pixel/audio feature engineering", "Scales performance smoothly with massive compute and data"),
      disadvantages = listOf("High GPU cost, longer training times, and lower interpretability on tabular data"),
      practicalUseCases = listOf("Choosing LightGBM/Random Forest for SQL tables vs CNN/Transformer for images/text"),
      importantNotes = listOf("On structured tabular spreadsheets, Gradient Boosted Trees often beat Deep Learning in accuracy and speed.", "Deep Learning shines brightest on unstructured modalities."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("When should you choose classical ML over Deep Learning?", "For small/medium structured tabular datasets where interpretability, fast CPU training, and low cost matter."),
        AiLessonInterviewQa("Why do neural networks need multiple layers with nonlinear activations?", "Without hidden nonlinearities, stacked linear layers collapse into one linear matrix unable to solve problems like XOR.")
      ),
      practiceQuestions = listOf("Replace step() with ReLU/sigmoid and compute continuous outputs.", "Verify why single-layer step(w1*x1 + w2*x2 + b) cannot solve XOR."),
      mcqs = listOf(
        AiLessonMcq("Deep Learning is directly a subset of which field?", listOf("Machine Learning", "HTML Styling", "Relational SQL", "File Compression"), 0, "Deep Learning sits inside Machine Learning, which sits inside AI."),
        AiLessonMcq("Where does Deep Learning hold the largest advantage over classical ML?", listOf("100-row Excel spreadsheets", "Unstructured data like images, audio, and long text", "Simple arithmetic calculators", "Sorting 10 integers"), 1, "Deep nets automatically discover hierarchical representations from raw unstructured inputs.")
      )
    ),
    AiLesson(
      id = "ai_t_014", number = 14, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "AI vs Data Science",
      introduction = "AI Engineers and Data Scientists collaborate daily, yet their deliverables, toolkits, and success metrics serve distinct goals.",
      definition = "Data Science focuses on extracting actionable insights, causal answers, and business metrics from data using statistics and visualization, whereas Artificial Intelligence focuses on building autonomous intelligent software systems and predictive models.",
      detailedExplanation = "A Data Scientist investigates historical churn logs via SQL, Pandas, hypothesis tests, and Seaborn dashboards to recommend pricing changes to executives. An AI Engineer takes requirements and deploys a low-latency recommendation API, RAG assistant, or computer vision pipeline into live production.",
      completeConceptInfo = "Both overlap heavily in Python, EDA, statistics, and Machine Learning—Data Science leans toward analytics & storytelling, while AI leans toward automated reasoning, deep networks, and production deployment.",
      importantTerminology = listOf(
        AiTermItem("Exploratory Data Analysis (EDA)", "Statistical and visual investigation uncovering distributions, outliers, and correlations."),
        AiTermItem("Production Inference API", "Real-time microservice wrapping an AI model for user applications.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Data Science Focus", "SQL warehousing, A/B experimentation, KPIs, statistical inference."),
        AiClassificationItem("AI Engineering Focus", "ML/DL pipelines, agents, vision/NLP systems, low-latency serving.")
      ),
      workingPrinciples = "Data Science turns Data -> Human Insights/Decisions; AI turns Data -> Automated Software Capabilities.",
      architectureComponents = "Data Warehouse -> EDA & BI (Data Science) vs Feature Pipeline -> Trained Model -> Serving Endpoint (AI).",
      syntax = """# Data Science summary vs AI action trigger
mean_rev = sum(revenues) / len(revenues)         # Insight
trigger_retention_offer(user_risk_prob > 0.80)   # Autonomous AI Action""",
      exampleSummary = "Compute both a Data Science KPI insight report and an automated AI alert decision from the same dataset.",
      workingProgram = """# Data Science Analytics vs AI Action Pipeline
customers = [("C1", 120, 0.88), ("C2", 450, 0.12), ("C3", 90, 0.91)]

# Data Science: summarize KPI metrics
avg_spend = sum(spend for _, spend, _ in customers) / len(customers)
high_risk = [cid for cid, _, risk in customers if risk > 0.8]

print(f"[Data Science Insight] Mean Spend = {avg_spend:.2f}")
print(f"[Data Science Insight] Churn Cohort = {high_risk}")

# AI System: automate action per user
for cid, _, risk in customers:
    action = "SEND_RETENTION_COUPON" if risk >= 0.8 else "NO_ACTION"
    print(f"[AI Agent Action] {cid}: {action}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python ai_vs_ds.py` to compare insight reporting vs automated decision actions.",
      sampleInput = "3 sample customer records",
      sampleStdin = "",
      expectedOutput = """[Data Science Insight] Mean Spend = 220.00
[Data Science Insight] Churn Cohort = ['C1', 'C3']
[AI Agent Action] C1: SEND_RETENTION_COUPON
[AI Agent Action] C2: NO_ACTION
[AI Agent Action] C3: SEND_RETENTION_COUPON""",
      lineByLineExplanation = listOf(
        AiLineExplanation("avg_spend = sum(...) / len(...)", "Aggregates historical metrics for human executive visibility."),
        AiLineExplanation("action = \"SEND_RETENTION_COUPON\" if risk >= 0.8 ...", "Automates per-record intelligent action in production.")
      ),
      realWorldApplications = listOf("SaaS churn dashboards + automated retention triggers", "Retail inventory reports + dynamic restocking bots"),
      advantages = listOf("Clarifies team responsibilities across analytics and engineering"),
      disadvantages = listOf("Siloing both teams slows feedback loops between data quality and model serving"),
      practicalUseCases = listOf("Structuring job roles and project milestones"),
      importantNotes = listOf("Great AI systems always start with thorough Data Science exploration first.", "Bad data breaks every AI architecture regardless of GPU count."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How do deliverables differ between a Data Scientist and an AI Engineer?", "Data Scientists typically deliver analyses, A/B test verdicts, and KPI insights for humans; AI Engineers deliver automated models, agents, and scalable inference APIs."),
        AiLessonInterviewQa("Why do AI projects rely on Data Science skills?", "Cleaning missing values, spotting target leakage, and verifying distributions prevent broken models.")
      ),
      practiceQuestions = listOf("Compute total revenue at risk across high-risk customers.", "Add a medium-risk tier."),
      mcqs = listOf(
        AiLessonMcq("Which goal is primarily Data Science rather than autonomous AI?", listOf("Driving a robot arm", "Running statistical A/B test analysis to inform leadership decisions", "Compiling C++ kernels", "Synthesizing speech audio"), 1, "Data Science centers on statistical inference, analytics, and human decision support."),
        AiLessonMcq("Where do AI and Data Science overlap heavily?", listOf("HTML canvas styling", "Python, EDA, statistics, and Machine Learning modeling", "Printer drivers", "BIOS firmware"), 1, "Both fields share Python, data preparation, statistics, and ML techniques.")
      )
    ),
    AiLesson(
      id = "ai_t_015", number = 15, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "Applications of Artificial Intelligence",
      introduction = "AI has moved out of academic labs into nearly every global industry—transforming diagnostics, finance, logistics, software engineering, and education.",
      definition = "Applications of AI encompass domain-specific intelligent systems deployed across healthcare, finance, transportation, e-commerce, agriculture, manufacturing, cybersecurity, and software development.",
      detailedExplanation = "In healthcare, CNNs flag tumors on CT scans and generative models design candidate molecules. In finance, ensemble models block fraudulent swipes in under 30 milliseconds. In e-commerce, collaborative filters and semantic embeddings personalize discovery. In agriculture, drone vision identifies crop blight early to cut pesticide waste.",
      completeConceptInfo = "Matching application domain -> primary AI technique helps engineers pick proven starting baselines quickly.",
      importantTerminology = listOf(
        AiTermItem("Computer-Aided Diagnosis", "Clinical vision/tabular AI assisting doctors in spotting abnormalities."),
        AiTermItem("Predictive Maintenance", "Predicting machine wear failures from vibration/temperature sensors before breakdown.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Consumer AI", "Recommendations, voice assistants, photo enhancement, spam blocking."),
        AiClassificationItem("Industrial & Scientific AI", "Robotic assembly, predictive maintenance, protein structure modeling.")
      ),
      workingPrinciples = "Domain Signals -> Domain Feature Pipeline -> Proven AI Family (CV / NLP / Tabular ML / RL) -> Measured Business Impact.",
      architectureComponents = "Domain Data Connector -> Specialized Model -> Confidence Router -> Industry System Integration.",
      syntax = """# Mapping domain problems to recommended AI techniques
ai_map = {"medical_scan": "CNN / ViT", "fraud": "XGBoost / Isolation Forest", "chatbot": "RAG + LLM"}""",
      exampleSummary = "Build an AI architecture recommender matching real-world industry problems to appropriate AI methods.",
      workingProgram = """# Industry Application -> AI Technique Recommender
catalog = {
    "healthcare": "Medical Imaging (CNN) & Triage NLP",
    "finance": "Real-time Fraud Detection (Gradient Boosting & Anomaly Models)",
    "agriculture": "Drone Crop Disease Vision & Soil Moisture Forecasting",
    "education": "Adaptive Tutoring Chatbots (RAG + Knowledge Tracing)",
    "manufacturing": "Predictive Maintenance & Surface Defect Inspection"
}

domain = input().strip().lower() or "healthcare"
print(f"Domain: {domain.title()}")
print(f"Recommended AI Stack: {catalog.get(domain, 'General ML + Domain Data Audit')}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python ai_apps.py` and enter healthcare, finance, agriculture, education, or manufacturing.",
      sampleInput = "finance",
      sampleStdin = "finance",
      expectedOutput = """Domain: Finance
Recommended AI Stack: Real-time Fraud Detection (Gradient Boosting & Anomaly Models)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("catalog = {...}", "Maps major industry verticals to established production AI techniques."),
        AiLineExplanation("catalog.get(domain, ...)", "Looks up matching AI stack with a safe general fallback.")
      ),
      realWorldApplications = listOf("Autonomous farm harvesters", "Hospital radiology triage", "Smart power-grid load balancing"),
      advantages = listOf("Proven ROI across high-volume repetitive and perceptual workflows"),
      disadvantages = listOf("Regulated domains (health/finance) demand strict auditability and compliance"),
      practicalUseCases = listOf("Scoping capstone projects and startup AI architectures"),
      importantNotes = listOf("Pick simpler proven ML baselines before jumping straight to heavy multi-billion parameter models.", "Regulated verticals require Explainable AI logs."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Which AI techniques power e-commerce recommendation and fraud detection?", "Recommendations use collaborative filtering, matrix factorization, and vector embeddings; fraud detection uses gradient-boosted trees and anomaly detectors."),
        AiLessonInterviewQa("How is AI used in predictive maintenance?", "Time-series sensor models detect abnormal vibration or thermal drift days before physical motor failure.")
      ),
      practiceQuestions = listOf("Add 'cybersecurity' and 'logistics' to the catalog.", "Support partial keyword matching."),
      mcqs = listOf(
        AiLessonMcq("Which AI technique inspects factory circuit boards for solder defects?", listOf("Computer Vision (CNN)", "Spell Checker", "Audio Synthesizer", "SQL Join"), 0, "Computer Vision models detect surface defects on production-line camera images."),
        AiLessonMcq("Which metric is critical in real-time credit card fraud AI?", listOf("Ultra-low latency & high recall", "3-hour batch runtime", "Only font color", "Zero false positives ignored"), 0, "Fraud checks must respond in milliseconds while catching fraudulent transactions.")
      )
    ),
    AiLesson(
      id = "ai_t_016", number = 16, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "Advantages of AI",
      introduction = "Evaluating AI responsibly requires understanding both its transformative strengths and where those advantages materialize cleanly.",
      definition = "Advantages of Artificial Intelligence include 24/7 fatigue-free operation, millisecond decision speed, high accuracy on complex perceptual patterns, safer hazardous automation, and scalable personalization.",
      detailedExplanation = "Unlike biological workers, software agents never lose focus at hour 16 of a shift. AI processes gigabytes of telemetry per second, discovers subtle multi-feature correlations invisible in 2D charts, translates dozens of languages instantly, and pilots deep-sea or nuclear inspection robots safely.",
      completeConceptInfo = "Greatest ROI occurs when errors are costly, volume is massive, latency requirements are tight, and historical records are clean.",
      importantTerminology = listOf(
        AiTermItem("Scalability", "Serving millions of simultaneous predictions by horizontally replicating stateless model workers."),
        AiTermItem("Consistency", "Applying identical calibrated thresholds uniformly without mood variation.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Speed & Scale Gains", "Instant document parsing, translation, and telemetry scoring."),
        AiClassificationItem("Safety & Precision Gains", "Hazardous robotics and sub-millimeter medical/industrial detection.")
      ),
      workingPrinciples = "Throughput_AI = Workers * (1 / inference_latency_sec), scaling effortlessly on cloud GPUs/CPUs.",
      architectureComponents = "Load Balancer -> Replicated Stateless AI Containers -> Shared Cache -> Fast Response.",
      syntax = """# Quantitative time savings calculation
hours_saved = (manual_sec_per_item - ai_sec_per_item) * item_count / 3600""",
      exampleSummary = "Quantify throughput speedup and hours saved when automating manual document triage with AI.",
      workingProgram = """# Quantifying AI operational advantage
items = int(input().strip() or "10000")
manual_sec = 45.0
ai_sec = 0.08

manual_hours = (items * manual_sec) / 3600
ai_hours = (items * ai_sec) / 3600
speedup = manual_sec / ai_sec

print(f"Documents: {items}")
print(f"Manual review time: {manual_hours:.2f} hrs")
print(f"AI triage time:     {ai_hours:.2f} hrs ({speedup:.1f}x faster)")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python ai_advantages.py` with document volume count.",
      sampleInput = "10000",
      sampleStdin = "10000",
      expectedOutput = """Documents: 10000
Manual review time: 125.00 hrs
AI triage time:     0.22 hrs (562.5x faster)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("manual_hours = (items * manual_sec) / 3600", "Calculates total human review hours for comparison."),
        AiLineExplanation("ai_hours = (items * ai_sec) / 3600", "Calculates automated AI execution duration."),
        AiLineExplanation("speedup = manual_sec / ai_sec", "Reports concrete throughput gain factor.")
      ),
      realWorldApplications = listOf("24/7 multilingual customer triage", "Autonomous mine/disaster rescue inspection"),
      advantages = listOf("Zero human fatigue", "Massive throughput amplification", "Consistent audit trails"),
      disadvantages = listOf("Upfront engineering & data cleaning cost before ROI stabilizes"),
      practicalUseCases = listOf("Building business case justifications for AI automation"),
      importantNotes = listOf("Always benchmark AI latency + error recovery cost, not ideal accuracy alone.", "Measure end-to-end human time saved."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What operational advantages justify building an AI pipeline?", "High throughput, low marginal cost per prediction, 24/7 reliability, and consistent pattern recall across millions of records."),
        AiLessonInterviewQa("How does AI improve workplace safety?", "Autonomous perception systems inspect mines, power lines, and chemical spills remotely.")
      ),
      practiceQuestions = listOf("Include a 5% manual human review overhead on uncertain cases.", "Compute cost savings given an hourly rate."),
      mcqs = listOf(
        AiLessonMcq("Which is a primary engineering advantage of deployed AI models?", listOf("Requires zero electricity", "Horizontal scalability & zero operational fatigue", "Never needs validation data", "Automatically fixes broken hardware"), 1, "Replicated AI workers scale smoothly across traffic without fatigue."),
        AiLessonMcq("Why does AI accelerate scientific discovery?", listOf("It removes all math", "It screens millions of candidate hypotheses/molecules rapidly", "It bypasses peer review", "It turns GPUs into sensors"), 1, "AI narrows huge candidate spaces (like protein structures) in hours instead of decades.")
      )
    ),
    AiLesson(
      id = "ai_t_017", number = 17, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "Disadvantages of AI",
      introduction = "Balanced AI engineers understand the true engineering, economic, and societal downsides of AI systems so they can mitigate risks proactively.",
      definition = "Key disadvantages of AI include steep compute and data acquisition costs, algorithmic bias amplification, black-box opacity, energy footprint, hallucinations, and job-skill displacement.",
      detailedExplanation = "Training and serving large models consumes substantial GPU power, water, and electricity. Worse, models trained on historically biased records automate unfair decisions at scale. Deep models can also hallucinate plausible falsehoods confidently, create security surfaces via prompt injection, and create brittle dependency if organizations fire domain experts.",
      completeConceptInfo = "Risk mitigation pairs compact distilled models, bias testing, RAG citation grounding, and human oversight.",
      importantTerminology = listOf(
        AiTermItem("Algorithmic Bias", "Systematic skewed errors penalizing specific demographic or minority groups."),
        AiTermItem("Opacity (Black Box)", "Difficulty tracing exactly why millions of weights yielded one prediction.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Technical Disadvantages", "Compute cost, latency, drift, hallucinations, opacity."),
        AiClassificationItem("Societal Disadvantages", "Privacy risks, misinformation, displacement, environmental load.")
      ),
      workingPrinciples = "Risk = Likelihood_of_Failure * Impact_Severity * Scale_Factor.",
      architectureComponents = "Risk Checklist -> Bias Audit -> Fallback Handler -> Human Escalation Queue.",
      syntax = """# Flagging disparate error rates across groups
disparity = abs(group_a_fpr - group_b_fpr)
if disparity > max_allowed_gap:
    block_deployment()""",
      exampleSummary = "Audit a candidate classifier for disparate false-rejection bias between two demographic groups.",
      workingProgram = """# Auditing algorithmic fairness disparity
group_outcomes = {
    "Group_A": {"approved": 82, "total": 100},
    "Group_B": {"approved": 54, "total": 100}
}

rates = {g: d["approved"] / d["total"] for g, d in group_outcomes.items()}
gap = abs(rates["Group_A"] - rates["Group_B"])
for g, r in rates.items():
    print(f"{g} approval rate: {r*100:.1f}%")
print(f"Disparity gap: {gap*100:.1f}% -> {'FAIL BIAS CHECK' if gap > 0.15 else 'PASS'}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python ai_disadvantages.py` to detect excessive approval disparity.",
      sampleInput = "Predefined group counts",
      sampleStdin = "",
      expectedOutput = """Group_A approval rate: 82.0%
Group_B approval rate: 54.0%
Disparity gap: 28.0% -> FAIL BIAS CHECK""",
      lineByLineExplanation = listOf(
        AiLineExplanation("rates = {g: d[\"approved\"] / d[\"total\"] ...}", "Calculates approval ratio per group."),
        AiLineExplanation("gap = abs(rates[\"Group_A\"] - rates[\"Group_B\"])", "Measures demographic parity gap."),
        AiLineExplanation("'FAIL BIAS CHECK' if gap > 0.15 ...", "Blocks unsafe models exceeding acceptable fairness limits.")
      ),
      realWorldApplications = listOf("Credit & hiring fairness audits", "Carbon-cost accounting in LLM training"),
      advantages = listOf("Early auditing prevents reputational, legal, and human harm"),
      disadvantages = listOf("Mitigation introduces tradeoffs with raw uncalibrated accuracy"),
      practicalUseCases = listOf("Pre-launch model risk assessment cards"),
      importantNotes = listOf("Never confuse fluent model text with factual truth.", "Smaller task-specific models frequently beat massive LLMs on cost, carbon, and latency."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Name three major technical disadvantages of modern Deep Learning / LLMs.", "High GPU cost/energy, black-box interpretability challenges, and hallucination or distribution-shift errors."),
        AiLessonInterviewQa("How can AI amplify historical bias?", "When trained on skewed human decisions, models learn correlations reflecting past discrimination and apply them rapidly at massive scale.")
      ),
      practiceQuestions = listOf("Test Group_B approved=75 and verify check status.", "Add an automated recommendation message when bias check fails."),
      mcqs = listOf(
        AiLessonMcq("Why can an AI model produce unfair hiring scores even if 'gender' column is deleted?", listOf("Python adds random fields", "Proxy features like zip code, school, or phrasing correlate strongly with protected traits", "Memory leaks", "Compiler bugs"), 1, "Correlated proxy variables let models reconstruct sensitive attributes indirectly."),
        AiLessonMcq("What is a major environmental disadvantage of training huge frontier models?", listOf("Zero electricity usage", "High GPU energy and cooling water consumption", "Requires wooden keyboards", "Deletes local files"), 1, "Training massive foundation models consumes significant megawatt-hours of electricity.")
      )
    ),
    AiLesson(
      id = "ai_t_018", number = 18, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "Limitations of AI",
      introduction = "Knowing what AI CANNOT do reliably protects engineers from building fragile products that fail catastrophically in real life.",
      definition = "Limitations of AI are structural boundaries in current systems, including lack of true causal understanding, data-shift fragility, hallucination under uncertainty, poor zero-data common sense, and vulnerability to adversarial perturbations.",
      detailedExplanation = "Correlation is not causation: a pneumonia classifier might accidentally memorize hospital X-ray watermark fonts instead of lung pathology! Models also degrade under concept drift (consumer habits shifting), extrapolate poorly beyond training ranges, and can be fooled by invisible pixel noise (adversarial attacks) or tricky wording (prompt injection).",
      completeConceptInfo = "Key failure modes: Spurious Correlation, Concept/Data Drift, Extrapolation Failure, Hallucination, and Adversarial Vulnerability.",
      importantTerminology = listOf(
        AiTermItem("Concept Drift", "Change over time in the statistical relationship between inputs X and target y."),
        AiTermItem("Spurious Correlation", "Shortcut pattern present in training samples that fails in real deployment."),
        AiTermItem("Hallucination", "Confident generation of fabricated facts, citations, or function calls.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Statistical Limits", "Correlation vs causation, small-sample gaps, OOD extrapolation."),
        AiClassificationItem("Adversarial & Reasoning Limits", "Pixel perturbations, prompt injections, brittle multi-step physics.")
      ),
      workingPrinciples = "Accuracy_live degrades monotonically as KL_divergence(P_live || P_train) grows without retraining.",
      architectureComponents = "Input Drift Detector -> Confidence Abstention Gate -> Human Fallback.",
      syntax = """# Extrapolation limit demonstration
if x < train_min or x > train_max:
    warn("Extrapolating outside observed training domain")""",
      exampleSummary = "Demonstrate linear model extrapolation absurdity and implement a confidence abstention boundary.",
      workingProgram = """# Demonstrating AI Extrapolation Limitation & Guardrail
# Trained only on ages 20..50 where height was roughly constant ~172 cm
train_min, train_max = 10, 18
slope, intercept = 4.5, 95.0  # valid during childhood growth 10..18

age = int(input().strip() or "45")
pred_height = slope * age + intercept
if age < train_min or age > train_max:
    print(f"Naive prediction at age {age}: {pred_height:.1f} cm (UNREALISTIC!)")
    print("Guardrail Triggered: Input outside training bounds -> Abstain & Escalate")
else:
    print(f"In-distribution prediction at age {age}: {pred_height:.1f} cm")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python ai_limits.py` with age=45 vs age=14.",
      sampleInput = "45",
      sampleStdin = "45",
      expectedOutput = """Naive prediction at age 45: 297.5 cm (UNREALISTIC!)
Guardrail Triggered: Input outside training bounds -> Abstain & Escalate""",
      lineByLineExplanation = listOf(
        AiLineExplanation("slope, intercept = 4.5, 95.0", "Represents growth slope valid strictly inside ages 10..18."),
        AiLineExplanation("if age < train_min or age > train_max:", "Detects out-of-distribution input before trusting blind extrapolation."),
        AiLineExplanation("Guardrail Triggered", "Abstains rather than serving a physically impossible 297.5 cm estimate.")
      ),
      realWorldApplications = listOf("Medical abstinence thresholds ('uncertain—refer to physician')", "Autonomous car hand-off warnings in heavy blizzards"),
      advantages = listOf("Explicitly modeling abstention converts silent disasters into safe alerts"),
      disadvantages = listOf("Cannot completely eliminate unknown unknowns without continuous monitoring"),
      practicalUseCases = listOf("Out-of-distribution gating", "Monitoring concept drift in production"),
      importantNotes = listOf("Always remember: correlation != causation.", "Production AI needs an 'I don't know' abstention option."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What is a spurious correlation (Clever Hans effect) in AI?", "When a model scores high accuracy by latching onto accidental background clues—like text watermarks on X-rays—instead of real features."),
        AiLessonInterviewQa("How do you detect Data/Concept Drift?", "Monitor input feature distribution shifts (e.g., PSI, KS-test) and track rolling ground-truth prediction accuracy over time.")
      ),
      practiceQuestions = listOf("Test age=15 and verify valid in-distribution output.", "Clamp negative ages with an input validation error."),
      mcqs = listOf(
        AiLessonMcq("What is Concept Drift?", listOf("Changing IDE color themes", "Shifting relationship between inputs and true outcomes over time", "Compressing PNG images", "Renaming variables"), 1, "Concept drift happens when real-world behavior changes after model deployment."),
        AiLessonMcq("What should an AI system do when confidence is dangerously low?", listOf("Guess silently with 100% tone", "Abstain or escalate to a human fallback", "Delete the database", "Multiply outputs by 10"), 1, "Abstention or human escalation prevents confident errors on unfamiliar cases.")
      )
    ),
    AiLesson(
      id = "ai_t_019", number = 19, module = AiModule.MODULE_1, level = AiLevel.BEGINNER,
      topicName = "Future of Artificial Intelligence",
      introduction = "The next decade of AI shifts from standalone chat windows toward multimodal world models, reliable tool-using agents, Edge AI on phones, and tightly regulated scientific copilots.",
      definition = "The future of Artificial Intelligence encompasses multimodal foundation models, autonomous multi-agent collaboration, energy-efficient edge inference, neuro-symbolic reasoning, and verifiable safety governance.",
      detailedExplanation = "Major trends reshaping the field include: 1) Agentic Workflows that plan, write tests, invoke tools, and self-correct. 2) Multimodal Perception unifying text, vision, audio, and robotic control in one model. 3) Edge & Small Language Models quantized to run privately offline on smartphones and IoT chips. 4) Neuro-symbolic hybrids pairing neural intuition with formal math verification.",
      completeConceptInfo = "Engineers preparing for the next 5 years gain the biggest edge by mastering fundamentals (math, data hygiene, evaluation harnesses) rather than chasing ephemeral API wrappers.",
      importantTerminology = listOf(
        AiTermItem("Edge AI", "Running compressed AI models directly on smartphones or IoT chips with zero cloud latency."),
        AiTermItem("Neuro-Symbolic AI", "Combining neural pattern recognition with exact logical/mathematical proof engines."),
        AiTermItem("Agentic AI", "Autonomous systems combining LLM reasoning with tool execution, memory, and verification loops.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Scale & Multimodal Frontier", "Unified audio-video-text reasoning + scientific discovery models."),
        AiClassificationItem("Efficiency & Edge Frontier", "Quantized 1B–7B models executing locally on NPUs.")
      ),
      workingPrinciples = "Next-gen architecture = Compressed Multimodal Model + Formal Tool/Code Sandbox + Privacy-Preserving Memory.",
      architectureComponents = "On-Device NPU Layer <-> Cloud Frontier Model Router <-> Verified Tool Execution Sandbox.",
      syntax = """# Future hybrid Edge + Cloud AI router
if complexity <= edge_budget and needs_privacy:
    return local_npu_model(query)
return cloud_reasoning_agent(query)""",
      exampleSummary = "Implement a smart Hybrid Edge-vs-Cloud AI router balancing privacy, latency, and complexity.",
      workingProgram = """# Hybrid Edge AI vs Cloud Frontier Router
def route_ai_task(task_complexity, requires_privacy, max_latency_ms):
    if requires_privacy or max_latency_ms < 50:
        return "LOCAL EDGE NPU (Quantized 3B Model, private & instant)"
    elif task_complexity >= 8:
        return "CLOUD REASONING AGENT (Multi-step Tool + Verification)"
    return "STANDARD CLOUD MODEL (Balanced cost/latency)"

print(route_ai_task(task_complexity=4, requires_privacy=True, max_latency_ms=30))
print(route_ai_task(task_complexity=9, requires_privacy=False, max_latency_ms=2000))""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python ai_future.py` to test hybrid Edge vs Cloud routing.",
      sampleInput = "Predefined latency/privacy scenarios",
      sampleStdin = "",
      expectedOutput = """LOCAL EDGE NPU (Quantized 3B Model, private & instant)
CLOUD REASONING AGENT (Multi-step Tool + Verification)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("if requires_privacy or max_latency_ms < 50:", "Routes sensitive or ultra-fast tasks locally on-device."),
        AiLineExplanation("elif task_complexity >= 8:", "Escalates deep multi-step planning to stronger cloud reasoning agents.")
      ),
      realWorldApplications = listOf("On-device smartphone translation", "Autonomous laboratory chemistry robots", "Personalized lifelong educational tutors"),
      advantages = listOf("Private low-latency Edge AI cuts cloud bills and protects user data", "Tool verification reduces raw hallucination rates"),
      disadvantages = listOf("Rapid hardware & regulatory shifts demand continuous architectural adaptability"),
      practicalUseCases = listOf("Designing hybrid mobile AI apps using TFLite + Cloud APIs"),
      importantNotes = listOf("Foundational engineering skills—data quality, evaluation metrics, linear algebra, and clean Python—never go obsolete.", "Edge AI + Quantization is one of the fastest-growing mobile AI specialties."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why is Edge AI growing rapidly alongside giant cloud models?", "Edge AI delivers zero network latency, offline availability, lower server bills, and strict user data privacy."),
        AiLessonInterviewQa("What is Neuro-Symbolic AI?", "An architecture uniting neural perception/language fluency with formal symbolic theorem provers or calculators so outputs obey exact logic.")
      ),
      practiceQuestions = listOf("Add a battery-level parameter that avoids heavy local models when battery < 15%.", "Print estimated cost tier for each route."),
      mcqs = listOf(
        AiLessonMcq("What is a primary benefit of running quantized AI models on-device (Edge AI)?", listOf("Requires 100GB internet upload per query", "Lower latency, offline access, and stronger user privacy", "Eliminates all memory usage", "Needs cooling towers"), 1, "On-device execution avoids network round-trips and keeps raw user data local."),
        AiLessonMcq("What characterizes Agentic AI workflows?", listOf("Single static text autocomplete only", "Planning, tool execution, memory, and iterative verification", "Hardcoded HTML pages", "Manual SQL entry"), 1, "Agents plan multi-step actions, call tools, and verify intermediate outcomes.")
      )
    ),
    // ==================== MODULE 2: TYPES AND BRANCHES OF AI (20-34) ====================
    AiLesson(
      id = "ai_t_020", number = 20, module = AiModule.MODULE_2, level = AiLevel.BEGINNER,
      topicName = "Reactive Machines",
      introduction = "The simplest functional class of AI responds solely to the immediate moment without storing memories of yesterday's moves.",
      definition = "Reactive Machines are stateless AI systems that perceive only the current input state and choose an optimal action using fixed rules or evaluations without retaining historical memories.",
      detailedExplanation = "IBM's Deep Blue—which defeated world chess champion Garry Kasparov in 1997—is the canonical Reactive Machine. At each turn, Deep Blue inspected exact current board positions and evaluated millions of legal future lookahead branches, yet it remembered nothing about previous games or opponent psychology. Modern stateless spam or image classifiers also act reactively.",
      completeConceptInfo = "Key property: Output = f(Current_Input) only. Zero episodic memory across calls.",
      importantTerminology = listOf(
        AiTermItem("Stateless Inference", "Each query is evaluated independently with zero recollection of earlier queries."),
        AiTermItem("Lookahead Search", "Exploring immediate legal future states (e.g., Minimax tree) from the current board.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Rule-Based Reactive Agents", "Condition-action reflex thermostats or industrial PLC triggers."),
        AiClassificationItem("Search-Based Reactive Machines", "Chess evaluators scoring strictly current board geometry.")
      ),
      workingPrinciples = "Percept_t -> Immediate Evaluation Function -> Action_t (no memory update state_{t+1}).",
      architectureComponents = "Current Sensor Read -> Condition/Evaluation Table -> Immediate Actuator.",
      syntax = """# Pure stateless reactive reflex
def reactive_reflex(sensor_reading):
    return ACTION_MAP[evaluate_current_state(sensor_reading)]""",
      exampleSummary = "Build a reactive stateless obstacle-avoidance robot sensor controller.",
      workingProgram = """# Stateless Reactive Robot Controller
def reactive_move(front_dist_cm, left_dist_cm, right_dist_cm):
    if front_dist_cm > 50:
        return "MOVE_FORWARD"
    elif right_dist_cm >= left_dist_cm and right_dist_cm > 30:
        return "TURN_RIGHT"
    elif left_dist_cm > 30:
        return "TURN_LEFT"
    return "STOP_AND_REVERSE"

readings = [(80, 40, 40), (20, 15, 70), (15, 10, 10)]
for f, l, r in readings:
    print(f"Sensors(F={f}, L={l}, R={r}) -> {reactive_move(f, l, r)}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python reactive_machine.py` to test stateless decisions.",
      sampleInput = "Three instantaneous sensor tuples",
      sampleStdin = "",
      expectedOutput = """Sensors(F=80, L=40, R=40) -> MOVE_FORWARD
Sensors(F=20, L=15, R=70) -> TURN_RIGHT
Sensors(F=15, L=10, R=10) -> STOP_AND_REVERSE""",
      lineByLineExplanation = listOf(
        AiLineExplanation("def reactive_move(...):", "Takes strictly current sensor readings with no history list."),
        AiLineExplanation("if front_dist_cm > 50:", "Executes direct condition-action mapping.")
      ),
      realWorldApplications = listOf("Stateless image recognition APIs", "Classic board game engines", "Real-time industrial safety interlocks"),
      advantages = listOf("Deterministic, ultra-fast, easy to test and formally verify", "Zero state corruption bugs"),
      disadvantages = listOf("Cannot learn from past mistakes or track moving objects across frames"),
      practicalUseCases = listOf("Single-frame safety braking triggers"),
      importantNotes = listOf("Stateless microservices in production ML often mirror reactive machine design intentionally for clean horizontal scaling.", "Lack of memory limits multi-step conversation."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why was Deep Blue classified as a Reactive Machine?", "It evaluated board positions purely from the current state without remembering prior games or updating long-term experience."),
        AiLessonInterviewQa("When is a reactive architecture preferable to stateful memory?", "When decisions depend fully on current input (e.g., classifying a standalone photo) and horizontal stateless scaling is required.")
      ),
      practiceQuestions = listOf("Add a diagonal obstacle threshold.", "Make sensor input interactive via stdin."),
      mcqs = listOf(
        AiLessonMcq("What is the defining limitation of a Reactive Machine?", listOf("It refuses Python", "It stores no past memories and only reacts to the current state", "It exhibits human emotions", "It requires 100 GPUs"), 1, "Reactive machines are strictly stateless."),
        AiLessonMcq("Which famous system is a classic example of a Reactive Machine?", listOf("IBM Deep Blue", "Human brain", "GPT chat session with conversation history", "SLAM robot"), 0, "Deep Blue scored current chess boards without episodic memory across games.")
      )
    ),
    AiLesson(
      id = "ai_t_021", number = 21, module = AiModule.MODULE_2, level = AiLevel.BEGINNER,
      topicName = "Limited Memory AI",
      introduction = "Most intelligent systems you interact with daily—autonomous lane trackers, recommender feeds, and conversational chatbots—rely on Limited Memory to interpret trends over time.",
      definition = "Limited Memory AI encompasses systems that retain and analyze recent historical observations temporarily (sliding windows, recurrent states, or context caches) to inform present predictions and actions.",
      detailedExplanation = "Consider a self-driving car watching a pedestrian near a crosswalk: a single static photo cannot reveal whether the pedestrian is walking toward the road or away from it. By storing the last few seconds of positions, Limited Memory computes velocity and trajectory. Similarly, LLM chat assistants pass recent conversation turns in their context window before discarding ephemeral session state.",
      completeConceptInfo = "Limited Memory spans short-horizon sliding windows, LSTM hidden vectors, Kalman velocity trackers, and Transformer KV-caches.",
      importantTerminology = listOf(
        AiTermItem("Sliding Window", "Fixed-length buffer holding the newest N observations."),
        AiTermItem("Temporal Context", "Velocity, trend, or conversation continuity inferred by comparing t-1 and t.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Short-Term Buffer Models", "Autopilot radar tracking neighboring vehicle velocities over 3 seconds."),
        AiClassificationItem("Session Context Models", "Chatbots conditioning answers on conversation turns inside a context window.")
      ),
      workingPrinciples = "State_t = Update(State_{t-1}, Observation_t); Action_t = Policy(State_t).",
      architectureComponents = "Current Input + Rolling History Buffer -> Temporal Fusion Layer -> Trajectory/Response Output.",
      syntax = """# Bounded sliding-window memory using collections.deque
history = deque(maxlen=window_size)
history.append(new_observation)""",
      exampleSummary = "Track recent object distances with a sliding memory buffer to estimate approach velocity and collision risk.",
      workingProgram = """# Limited Memory AI: Computing target approach speed from recent frames
from collections import deque

memory = deque(maxlen=3)
distances_m = [50.0, 44.0, 37.5, 30.0]

for frame, dist in enumerate(distances_m, start=1):
    memory.append(dist)
    if len(memory) >= 2:
        delta = memory[-1] - memory[-2]
        status = "BRAKE: Closing fast!" if delta <= -6.0 else "CRUISE"
        print(f"Frame {frame}: dist={dist}m, delta={delta:+.1f}m/frame -> {status}")
    else:
        print(f"Frame {frame}: dist={dist}m -> Buffering initial state")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`collections.deque`)"),
      executionInstructions = "Run `python limited_memory.py` to watch velocity-based braking alerts.",
      sampleInput = "Sequential frame distances [50.0, 44.0, 37.5, 30.0]",
      sampleStdin = "",
      expectedOutput = """Frame 1: dist=50.0m -> Buffering initial state
Frame 2: dist=44.0m, delta=-6.0m/frame -> BRAKE: Closing fast!
Frame 3: dist=37.5m, delta=-6.5m/frame -> BRAKE: Closing fast!
Frame 4: dist=30.0m, delta=-7.5m/frame -> BRAKE: Closing fast!""",
      lineByLineExplanation = listOf(
        AiLineExplanation("memory = deque(maxlen=3)", "Creates a fixed-capacity sliding memory keeping only the 3 newest frames."),
        AiLineExplanation("delta = memory[-1] - memory[-2]", "Extracts temporal velocity invisible in a single static frame.")
      ),
      realWorldApplications = listOf("Adaptive cruise control & lane keeping", "Conversational AI chat history", "Real-time stock/telemetry anomaly windows"),
      advantages = listOf("Captures motion, trends, and multi-turn conversation continuity", "Bounded memory prevents unbounded RAM growth"),
      disadvantages = listOf("Information drops once pushed outside the window / context limit"),
      practicalUseCases = listOf("Chatbot session memory", "Rolling sensor smoothing"),
      importantNotes = listOf("Virtually all advanced autonomous vehicles and LLM assistants today operate as Limited Memory AI.", "Bounding buffer size protects inference latency."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why does an autonomous car need Limited Memory instead of being purely Reactive?", "A single snapshot gives position, not velocity or acceleration—recent frames are required to predict trajectories."),
        AiLessonInterviewQa("How do chatbots implement Limited Memory?", "By prepending recent message turns (or summarized session memory) inside the prompt context window.")
      ),
      practiceQuestions = listOf("Compute average velocity over all items currently inside `memory`.", "Test a receding object [20.0, 26.0, 33.0]."),
      mcqs = listOf(
        AiLessonMcq("Which AI architecture type powers autonomous vehicle trajectory tracking?", listOf("Reactive Machine", "Limited Memory AI", "Self-Aware AI", "Pure Static HTML"), 1, "Limited Memory stores recent temporal frames to track speed and motion."),
        AiLessonMcq("Why use `deque(maxlen=N)` for Limited Memory streams?", listOf("Unlimited RAM leak", "Automatically evicts stale observations beyond N steps", "Encrypts strings", "Draws UI buttons"), 1, "`maxlen` enforces constant memory overhead.")
      )
    ),
    AiLesson(
      id = "ai_t_022", number = 22, module = AiModule.MODULE_2, level = AiLevel.BEGINNER,
      topicName = "Theory of Mind AI",
      introduction = "True human collaboration relies on inferring what another person believes, wants, or misunderstands—a frontier research goal known as Theory of Mind.",
      definition = "Theory of Mind AI refers to prospective AI systems capable of modeling the mental states—beliefs, desires, intentions, emotions, and false beliefs—of human users and other agents.",
      detailedExplanation = "In developmental psychology, the Sally-Anne false-belief test checks whether an observer understands someone else can hold a belief different from reality. Today's models can pass text versions of such puzzles superficially, yet genuinely modeling dynamic human confusion, stress, or hidden intent during live physical or cooperative interactions remains an active research frontier.",
      completeConceptInfo = "Key modeling problem: Agent A must maintain Belief_A(Belief_B(World)), distinguishing objective world state from Partner B's partial knowledge.",
      importantTerminology = listOf(
        AiTermItem("False-Belief Reasoning", "Understanding another person expects something based on outdated information."),
        AiTermItem("Perspective Taking", "Predicting how another agent sees or interprets a situation differently from oneself.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("First-Order Belief Modeling", "Agent A models what User B believes about reality."),
        AiClassificationItem("Higher-Order Belief Modeling", "Agent A models what B thinks A knows (strategic negotiation).")
      ),
      workingPrinciples = "Tracks separate belief tables per participant updated only by events that participant actually observed.",
      architectureComponents = "World State Tracker + Per-Agent Visibility Filter -> Partner Belief Estimator -> Empathetic/Adaptive Policy.",
      syntax = """# Tracking private vs observed belief state
if observer.can_see(event):
    agent_beliefs[observer] = event.new_value""",
      exampleSummary = "Simulate the classic Sally-Anne false-belief test separating real object location from another agent's belief.",
      workingProgram = """# Classic Sally-Anne False-Belief Theory of Mind Simulation
true_location = "Basket"
sally_belief = "Basket"
sally_present = True

# Sally leaves the room; Anne moves the marble to the Box
sally_present = False
true_location = "Box"
if sally_present:
    sally_belief = true_location

print(f"Actual Marble Location: {true_location}")
print(f"Where AI predicts Sally will look: {sally_belief}")
print(f"False-belief tracked accurately: {sally_belief != true_location}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python theory_of_mind.py` to test belief state separation.",
      sampleInput = "Sally exits before object moves",
      sampleStdin = "",
      expectedOutput = """Actual Marble Location: Box
Where AI predicts Sally will look: Basket
False-belief tracked accurately: True""",
      lineByLineExplanation = listOf(
        AiLineExplanation("true_location = \"Box\"", "Updates physical world truth."),
        AiLineExplanation("if sally_present:", "Prevents updating Sally's belief because she did not witness the move.")
      ),
      realWorldApplications = listOf("Adaptive intelligent tutors noticing student misconceptions", "Socially aware assistive elder-care robots"),
      advantages = listOf("Enables empathetic, proactive collaboration rather than literal robot compliance"),
      disadvantages = listOf("Deceptive abuse risk if agents exploit inferred human emotional vulnerabilities"),
      practicalUseCases = listOf("Tutoring software diagnosing why a student chose a wrong step"),
      importantNotes = listOf("True robust Theory of Mind AI across open environments does not yet fully exist.", "Maintaining per-user knowledge visibility improves UX in AI tutors."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What is the Sally-Anne test in Theory of Mind?", "A test checking if an observer realizes Sally looks where she last saw an item rather than where it was secretly moved."),
        AiLessonInterviewQa("Why would Theory of Mind help an AI programming tutor?", "It can pinpoint the exact wrong mental model causing a student's bug rather than repeating generic documentation.")
      ),
      practiceQuestions = listOf("Flip `sally_present = True` when moving the marble and check output.", "Add a third observer who enters halfway."),
      mcqs = listOf(
        AiLessonMcq("What capability defines Theory of Mind AI?", listOf("Fast matrix multiplication", "Inferring beliefs, emotions, and knowledge of other agents", "Storing bitmaps", "Playing chess without memory"), 1, "Theory of Mind models other agents' mental states, beliefs, and intentions."),
        AiLessonMcq("In a false-belief scenario, what separates an agent's belief from world truth?", listOf("Clock speed", "Which events that specific agent actually observed", "Font size", "RAM size"), 1, "Belief state only updates for events perceived by that agent.")
      )
    ),
    AiLesson(
      id = "ai_t_023", number = 23, module = AiModule.MODULE_2, level = AiLevel.BEGINNER,
      topicName = "Self-Aware AI",
      introduction = "Self-Aware AI sits purely in future speculation and philosophy of mind—distinguishing science fiction from real computer science.",
      definition = "Self-Aware AI refers to a hypothetical form of Artificial Intelligence possessing genuine conscious self-reflection, subjective internal awareness (qualia), and autonomous self-concept.",
      detailedExplanation = "Even when an LLM outputs 'I think' or 'I feel sorry', it is predicting statistically plausible conversational tokens conditioned on human training text—not experiencing subjective feelings or self-consciousness. Engineers must recognize this boundary clearly so systems are audited mechanically rather than anthropomorphized.",
      completeConceptInfo = "Scale runs: Reactive -> Limited Memory -> Theory of Mind -> Self-Aware (Purely Theoretical).",
      importantTerminology = listOf(
        AiTermItem("Anthropomorphism", "Projecting human consciousness onto machines merely because they output fluent language."),
        AiTermItem("Qualia / Sentience", "Subjective conscious first-person experience—absent in current silicon networks.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Metacognitive Monitoring (Real)", "Engineering self-checks measuring calibration/confidence mathematically."),
        AiClassificationItem("Conscious Self-Awareness (Hypothetical)", "Genuine subjective sentience not achieved in any AI.")
      ),
      workingPrinciples = "Production systems substitute measurable engineering self-monitoring (telemetry, uncertainty estimation) for mythical consciousness.",
      architectureComponents = "Model Output + Uncertainty Calibration Telemetry (Engineering Metacognition).",
      syntax = """# Engineering self-monitoring (uncertainty check) != conscious awareness
confidence = max(probabilities)
needs_fallback = confidence < 0.75""",
      exampleSummary = "Contrast simulated first-person text tokens against real engineering self-calibration confidence logging.",
      workingProgram = """# Engineering Self-Monitoring (Confidence Check vs Sentience)
def check_model_uncertainty(probs):
    top_prob = max(probs)
    calibrated_state = "RELIABLE" if top_prob >= 0.80 else "UNCERTAIN_FALLBACK"
    return top_prob, calibrated_state

for probs in ([0.91, 0.09], [0.54, 0.46]):
    conf, status = check_model_uncertainty(probs)
    print(f"Top confidence={conf:.2f} -> {status} (mathematical check, not sentience)")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python self_aware_contrast.py` to inspect confidence calibration.",
      sampleInput = "Probability vectors [0.91, 0.09] and [0.54, 0.46]",
      sampleStdin = "",
      expectedOutput = """Top confidence=0.91 -> RELIABLE (mathematical check, not sentience)
Top confidence=0.54 -> UNCERTAIN_FALLBACK (mathematical check, not sentience)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("top_prob = max(probs)", "Computes confidence score mathematically from softmax output."),
        AiLineExplanation("RELIABLE if top_prob >= 0.80", "Implements safe uncertainty gating without claiming machine awareness.")
      ),
      realWorldApplications = listOf("Calibrated confidence fallback alerts", "AI literacy & realistic product design"),
      advantages = listOf("Clears misconceptions in user interfaces and stakeholder expectations"),
      disadvantages = listOf("Users misled by human-like phrasing can over-trust unverified answers"),
      practicalUseCases = listOf("Displaying confidence disclaimers in medical/legal AI UIs"),
      importantNotes = listOf("Fluent language does NOT imply sentience.", "Use engineering metacognition (uncertainty metrics) rather than anthropomorphism."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Does any current AI possess true Self-Awareness?", "No. Today's LLMs and neural models lack subjective consciousness even when generating first-person pronouns."),
        AiLessonInterviewQa("What is practical engineering metacognition?", "Building uncertainty estimation and self-check pipelines so a model knows mathematically when its confidence is low.")
      ),
      practiceQuestions = listOf("Calculate entropy alongside max probability.", "Trigger a warning message when margin between top two classes < 0.15."),
      mcqs = listOf(
        AiLessonMcq("When an LLM writes 'I am happy to help!', what is happening?", listOf("Genuine biological joy", "Next-token statistical prediction conditioned on dialogue data", "Quantum self-awareness", "Hardware overheating"), 1, "LLMs generate statistically likely continuation tokens without feeling emotions."),
        AiLessonMcq("Which functional AI tier remains entirely hypothetical?", listOf("Reactive Machines", "Limited Memory", "Self-Aware AI", "Spam Classifiers"), 2, "Self-Aware AI does not exist today.")
      )
    ),
    AiLesson(
      id = "ai_t_024", number = 24, module = AiModule.MODULE_2, level = AiLevel.BEGINNER,
      topicName = "Natural Language Processing",
      introduction = "Natural Language Processing (NLP) bridges messy human language—slang, idioms, grammar, and ambiguity—with structured machine computation.",
      definition = "Natural Language Processing is a core branch of Artificial Intelligence focused on enabling computers to parse, understand, interpret, summarize, translate, and generate human text and spoken transcripts.",
      detailedExplanation = "Human language poses hard challenges: words change meaning by context ('bank' of a river vs finance), sarcasm flips literal sentiment, and syntax varies globally. Classic NLP combined tokenization, POS tags, TF-IDF, and word embeddings, while modern NLP leverages Transformer architectures (BERT, T5, GPT) for contextual understanding.",
      completeConceptInfo = "Core NLP sub-tasks: Tokenization, Sentiment Analysis, Named Entity Recognition (NER), Machine Translation, Summarization, and Question Answering.",
      importantTerminology = listOf(
        AiTermItem("Corpus", "Large structured collection of text documents used for training or evaluation."),
        AiTermItem("Tokenization", "Splitting raw sentences into words or subword pieces.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Natural Language Understanding (NLU)", "Intent classification, NER extraction, reading comprehension."),
        AiClassificationItem("Natural Language Generation (NLG)", "Summarization, translation, creative/code drafting.")
      ),
      workingPrinciples = "Raw String -> Text Cleaning -> Tokenization -> Vector Embedding -> Sequence Model -> Label or Generated Text.",
      architectureComponents = "Tokenizer -> Vocabulary Indexer -> Contextual Encoder/Decoder -> Task Head.",
      syntax = """# Basic NLP token frequency counter
tokens = text.lower().split()
counts = Counter(tokens)""",
      exampleSummary = "Preprocess text, strip punctuation, remove stopwords, and score simple lexicon sentiment in Python.",
      workingProgram = """# Compact NLP Tokenizer + Sentiment Scorer
import re
from collections import Counter

stopwords = {"the", "is", "a", "and", "to", "of"}
positive = {"fast", "great", "love", "clean", "helpful"}
negative = {"slow", "buggy", "crash", "bad", "broken"}

text = input().strip() or "The app is super fast, clean, and very helpful!"
tokens = [w for w in re.findall(r"[a-z]+", text.lower()) if w not in stopwords]
pos_hits = sum(1 for t in tokens if t in positive)
neg_hits = sum(1 for t in tokens if t in negative)
label = "Positive" if pos_hits > neg_hits else ("Negative" if neg_hits > pos_hits else "Neutral")
print(f"Filtered tokens: {tokens}")
print(f"Sentiment: {label} (+{pos_hits} / -{neg_hits})")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`re`, `collections`)"),
      executionInstructions = "Run `python nlp_branch.py` with any short product review.",
      sampleInput = "The app is super fast, clean, and very helpful!",
      sampleStdin = "The app is super fast, clean, and very helpful!",
      expectedOutput = """Filtered tokens: ['app', 'super', 'fast', 'clean', 'very', 'helpful']
Sentiment: Positive (+3 / -0)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("re.findall(r\"[a-z]+\", text.lower())", "Extracts clean lowercase alphabetic words without punctuation."),
        AiLineExplanation("if w not in stopwords", "Drops high-frequency filler words carrying little signal."),
        AiLineExplanation("pos_hits / neg_hits", "Counts matched sentiment terms to classify review polarity.")
      ),
      realWorldApplications = listOf("Multilingual search engines", "Email spam & phishing filters", "Clinical medical note summarization"),
      advantages = listOf("Unlocks insights trapped inside unstructured emails, chats, and PDFs"),
      disadvantages = listOf("Negation ('not good'), sarcasm, and low-resource dialects require contextual neural nets"),
      practicalUseCases = listOf("Analyzing App Store user reviews", "Support ticket tagging"),
      importantNotes = listOf("Regex tokenizers struggle on rare compound words; modern Transformers use subword BPE tokenizers.", "Module 8 dives deeply into advanced NLP."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Differentiate NLU and NLG.", "NLU extracts meaning, entities, and intent from text; NLG produces coherent human-readable text from structured data or prompts."),
        AiLessonInterviewQa("Why do simple bag-of-words rules fail on 'not great'?", "Ignoring word order and negation scores 'great' positively even when flipped by 'not'.")
      ),
      practiceQuestions = listOf("Handle basic negation when 'not' immediately precedes a positive word.", "Print top 3 most frequent tokens."),
      mcqs = listOf(
        AiLessonMcq("Which branch of AI turns raw unstructured sentences into structured intent or summaries?", listOf("Computer Vision", "Natural Language Processing", "Kinematics", "Sorting"), 1, "NLP focuses on human language understanding and generation."),
        AiLessonMcq("What are 'stopwords' in text preprocessing?", listOf("Corrupted UTF-8 bytes", "Common grammatical filler words like 'the', 'is', 'and'", "Profanity lists only", "Python keywords"), 1, "Stopwords appear everywhere and are often filtered in frequency-based tasks.")
      )
    ),
    AiLesson(
      id = "ai_t_025", number = 25, module = AiModule.MODULE_2, level = AiLevel.BEGINNER,
      topicName = "Computer Vision",
      introduction = "Humans navigate the world effortlessly with eyes and brain; Computer Vision teaches machines to extract objects, geometry, and meaning from raw pixel matrices.",
      definition = "Computer Vision is the branch of Artificial Intelligence concerned with extracting meaningful scene understanding, objects, poses, and semantic labels from digital images and video.",
      detailedExplanation = "A digital RGB image is nothing more than a 3D numeric tensor of shape `(height, width, 3)` containing brightness intensities `0..255`. Computer Vision algorithms detect edges, corners, textures, bounding boxes, and segmentation masks using classical filters (Sobel, Canny, OpenCV) or deep Convolutional Neural Networks and Vision Transformers.",
      completeConceptInfo = "Core CV hierarchy: Low-level filtering/edges -> Mid-level keypoints -> High-level Classification, Object Detection (boxes), and Pixel Segmentation.",
      importantTerminology = listOf(
        AiTermItem("Pixel Tensor", "2D grayscale or 3D RGB integer matrix representing image intensity values."),
        AiTermItem("Bounding Box", "Coordinates `(x, y, width, height)` tightly enclosing a detected object.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Image Classification", "Assigning one global label (e.g., 'Cat') to an entire frame."),
        AiClassificationItem("Object Detection & Segmentation", "Localizing multiple objects with bounding boxes or exact pixel masks.")
      ),
      workingPrinciples = "Raw Pixels -> Normalization (`/ 255.0`) -> Spatial Convolution Kernels -> Feature Maps -> Classifier/Box Head.",
      architectureComponents = "Camera Sensor -> Preprocessor -> Backbone (CNN / ViT) -> Task Head (Class / Box / Mask).",
      syntax = """# Edge/brightness thresholding on a pixel matrix
binary_mask = [[1 if px >= threshold else 0 for px in row] for row in gray_img]""",
      exampleSummary = "Detect high-contrast bright objects and compute their bounding box centroid on a synthetic grayscale pixel grid.",
      workingProgram = """# Pure-Python Computer Vision Bounding Box Finder on Pixel Grid
image = [
    [10, 12, 15, 11, 10],
    [12, 220, 240, 14, 11],
    [10, 210, 250, 12, 10],
    [11, 13, 12, 10, 12]
]

threshold = 150
coords = [(r, c) for r, row in enumerate(image) for c, px in enumerate(row) if px >= threshold]
rows = [r for r, _ in coords]
cols = [c for _, c in coords]
print(f"Detected {len(coords)} bright pixels")
print(f"Bounding Box: row={min(rows)}..{max(rows)}, col={min(cols)}..{max(cols)}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (OpenCV/NumPy in Module 10)"),
      executionInstructions = "Run `python cv_branch.py` to locate the object's bounding box.",
      sampleInput = "4x5 grayscale intensity matrix",
      sampleStdin = "",
      expectedOutput = """Detected 4 bright pixels
Bounding Box: row=1..2, col=1..2""",
      lineByLineExplanation = listOf(
        AiLineExplanation("image = [[10, ...]]", "Represents a 4x5 grayscale frame where high values mark a bright object."),
        AiLineExplanation("if px >= threshold", "Segments foreground pixels cleanly from dark background."),
        AiLineExplanation("min(rows)..max(rows)", "Computes tight rectangular bounding box around detected pixels.")
      ),
      realWorldApplications = listOf("Medical X-ray & MRI tumor detection", "Autonomous vehicle lane & sign perception", "Biometric face unlock"),
      advantages = listOf("Automates tireless 24/7 visual inspection at high frame rates"),
      disadvantages = listOf("Sensitive to occlusion, poor lighting, glare, and camera calibration shifts"),
      practicalUseCases = listOf("Warehouse barcode/defect detection", "Document OCR scanning"),
      importantNotes = listOf("Images are numerical arrays—scaling pixels cleanly into `[0.0, 1.0]` stabilizes neural training.", "Module 10 covers OpenCV, YOLO, and Segmentation deeply."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Differentiate Image Classification, Object Detection, and Segmentation.", "Classification labels the whole image; Detection draws bounding boxes around each object; Segmentation labels every individual pixel."),
        AiLessonInterviewQa("Why do Convolutional Neural Networks excel on images?", "Convolutional filters share weights spatially, learning translation-invariant edge/texture hierarchies with far fewer parameters than dense MLPs.")
      ),
      practiceQuestions = listOf("Compute the `(center_row, center_col)` centroid of the detected bright object.", "Normalize all pixels into `[0.0, 1.0]` floats."),
      mcqs = listOf(
        AiLessonMcq("How is a standard RGB color image stored numerically in Python/NumPy?", listOf("1D string", "3D array of shape (height, width, 3)", "Boolean flag", "Linked list"), 1, "RGB images have height, width, and 3 color channels (Red, Green, Blue)."),
        AiLessonMcq("Which CV task classifies every single pixel in an image?", listOf("Text Tokenization", "Semantic Segmentation", "TF-IDF", "K-Means Centroids"), 1, "Semantic segmentation predicts a class label for every pixel.")
      )
    ),
    AiLesson(
      id = "ai_t_026", number = 26, module = AiModule.MODULE_2, level = AiLevel.BEGINNER,
      topicName = "Robotics",
      introduction = "Robotics gives Artificial Intelligence a physical body—turning software decisions into coordinated motion, grasping, and real-world navigation.",
      definition = "AI Robotics combines mechanical hardware (sensors, actuators, kinematics) with intelligent perception, path planning, and feedback control to interact autonomously with the physical world.",
      detailedExplanation = "Software chatbots operate inside safe sandboxes; robots must deal with friction, battery limits, noisy LiDAR/IMU sensors, and safety around humans. Modern intelligent robotics merges SLAM (Simultaneous Localization and Mapping), motion planning (A*, RRT), PID feedback loops, and Reinforcement Learning.",
      completeConceptInfo = "Sense -> Estimate State -> Plan Trajectory -> Actuate Motors -> Repeat at 50–1000 Hz.",
      importantTerminology = listOf(
        AiTermItem("Actuator", "Motor, servo, or hydraulic piston converting electrical control signals into physical motion."),
        AiTermItem("PID Control", "Proportional-Integral-Derivative feedback loop holding smooth physical trajectories.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Mobile Autonomous Robots", "Warehouse AMRs, delivery rovers, drones."),
        AiClassificationItem("Manipulation Robots", "Factory surgical and assembly arms with articulated joints.")
      ),
      workingPrinciples = "Closed-loop feedback measures error e(t) = setpoint - sensor_pos and continuously adjusts actuator torque.",
      architectureComponents = "LiDAR/Camera -> State Estimator (SLAM) -> Path Planner -> Motor Controller.",
      syntax = """# Proportional feedback joint controller
command = kp * (target_angle - current_angle)""",
      exampleSummary = "Simulate a 1-joint robotic arm controller smoothly reaching a target grasp angle.",
      workingProgram = """# Proportional Robot Joint Angle Controller
target_deg = float(input().strip() or "90.0")
angle = 0.0
kp = 0.35

for tick in range(1, 7):
    error = target_deg - angle
    torque = kp * error
    angle += torque
    print(f"Tick {tick}: angle={angle:6.2f} deg (err={error:5.2f})")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python robotics_branch.py` with a target angle in degrees.",
      sampleInput = "90.0",
      sampleStdin = "90.0",
      expectedOutput = """Tick 1: angle= 31.50 deg (err=90.00)
Tick 2: angle= 51.97 deg (err=58.50)
Tick 3: angle= 65.28 deg (err=38.03)
Tick 4: angle= 73.93 deg (err=24.72)
Tick 5: angle= 79.56 deg (err=16.07)
Tick 6: angle= 83.21 deg (err=10.44)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("error = target_deg - angle", "Measures remaining angular distance to goal grasp angle."),
        AiLineExplanation("torque = kp * error", "Applies proportional control command slowing smoothly near goal.")
      ),
      realWorldApplications = listOf("Amazon warehouse sorting fleets", "Da Vinci surgical robotics", "Mars exploration rovers"),
      advantages = listOf("Performs repetitive, microscopic, or hazardous physical labor tirelessly"),
      disadvantages = listOf("Sim-to-real transfer gap: physics in simulators rarely matches real friction cleanly"),
      practicalUseCases = listOf("Motor feedback control", "Obstacle avoidance pathfinding"),
      importantNotes = listOf("Real-time control loops demand deterministic low latency—safety limits cannot wait on slow cloud calls.", "Module 11 expands robotics kinematics & SLAM."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What is the 'Sim-to-Real' gap in AI Robotics?", "Performance drops when a policy trained in idealized physics simulation meets real-world wear, lighting, and friction."),
        AiLessonInterviewQa("Explain the Sense-Plan-Act robotics loop.", "Sensors capture environment state, planners compute collision-free paths, and actuators execute motor commands continuously.")
      ),
      practiceQuestions = listOf("Clamp maximum step torque to 20 degrees per tick for motor safety.", "Test kp=0.5."),
      mcqs = listOf(
        AiLessonMcq("Which component converts a robot's software command into physical motion?", listOf("Sensor", "Actuator", "Tokenizer", "Tokenizer cache"), 1, "Actuators (motors/servos) produce physical motion; sensors measure state."),
        AiLessonMcq("Why must robot braking loops run locally instead of across cloud APIs?", listOf("Cloud is too sunny", "Network latency risks physical collisions before a brake command returns", "Python lacks HTTP", "Motors reject JSON"), 1, "Physical safety loops require deterministic millisecond local execution.")
      )
    ),
    AiLesson(
      id = "ai_t_027", number = 27, module = AiModule.MODULE_2, level = AiLevel.BEGINNER,
      topicName = "Expert Systems",
      introduction = "Long before modern Deep Learning, Expert Systems delivered the first commercial AI breakthroughs in medicine, mineral exploration, and industrial troubleshooting.",
      definition = "An Expert System is a knowledge-based AI program that emulates the decision-making of a human domain expert using a structured Knowledge Base of facts/rules and an Inference Engine.",
      detailedExplanation = "Classic systems like MYCIN (blood infection diagnosis, 1970s) separated domain knowledge (IF fever AND infection_culture = X THEN prescribe Y) cleanly from the reasoning code (Inference Engine). This separation lets experts update rules without rewriting engine logic and enables transparent 'WHY?' explanations for every decision.",
      completeConceptInfo = "Inference engines support Forward Chaining (data-driven: facts -> conclusions) and Backward Chaining (goal-driven: verify hypothesis -> seek supporting facts).",
      importantTerminology = listOf(
        AiTermItem("Knowledge Base", "Repository storing verified facts and IF-THEN production rules."),
        AiTermItem("Inference Engine", "Reasoning module applying Forward or Backward Chaining over rules.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Forward Chaining", "Starts from observed facts and fires matching rules until target conclusion triggers."),
        AiClassificationItem("Backward Chaining", "Starts from a candidate diagnosis and works backward verifying prerequisites.")
      ),
      workingPrinciples = "Match known facts against IF preconditions -> Conflict resolution -> Execute THEN actions -> Add new inferred facts to Working Memory.",
      architectureComponents = "User Interface <-> Explanation Module <-> Inference Engine <-> Knowledge Base + Working Memory.",
      syntax = """# Forward-chaining rule structure
rules = [(required_facts_set, inferred_fact)]""",
      exampleSummary = "Implement a mini Forward-Chaining IT troubleshooting Expert System with full reasoning explanation trace.",
      workingProgram = """# Forward-Chaining Expert System for Server Diagnostics
facts = set(input().strip().lower().split(",") if False else ["high_cpu", "disk_full"])
rules = [
    ({"disk_full"}, "log_rotation_failed"),
    ({"high_cpu", "log_rotation_failed"}, "restart_logging_daemon")
]

trace = []
changed = True
while changed:
    changed = False
    for cond, conclusion in rules:
        if cond.issubset(facts) and conclusion not in facts:
            facts.add(conclusion)
            trace.append(f"Rule fired: IF {sorted(cond)} THEN {conclusion}")
            changed = True

for step in trace:
    print(step)
print(f"Final Actionable Diagnosis: {'restart_logging_daemon' in facts}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python expert_system.py` to watch multi-hop forward chaining fire.",
      sampleInput = "Initial facts: ['high_cpu', 'disk_full']",
      sampleStdin = "",
      expectedOutput = """Rule fired: IF ['disk_full'] THEN log_rotation_failed
Rule fired: IF ['high_cpu', 'log_rotation_failed'] THEN restart_logging_daemon
Final Actionable Diagnosis: True""",
      lineByLineExplanation = listOf(
        AiLineExplanation("if cond.issubset(facts)", "Checks whether all rule preconditions hold in current working memory."),
        AiLineExplanation("facts.add(conclusion)", "Adds newly deduced knowledge enabling chained downstream rules."),
        AiLineExplanation("trace.append(...)", "Records an auditable explanation path for human verification.")
      ),
      realWorldApplications = listOf("Tax & compliance eligibility engines", "Clinical contraindication checkers", "Network alarm correlation"),
      advantages = listOf("100% transparent auditability: answers exactly why a conclusion fired", "Zero massive labeled dataset required"),
      disadvantages = listOf("Knowledge acquisition bottleneck: brittle when thousands of rules conflict"),
      practicalUseCases = listOf("Healthcare guardrail policies layered atop neural predictions"),
      importantNotes = listOf("Modern software embeds mini Expert Systems as deterministic policy rules guarding LLM tool outputs.", "Forward vs Backward chaining is a classic interview question."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What are the two core components of an Expert System?", "The Knowledge Base (domain facts and rules) and the Inference Engine (logic processor applying rules)."),
        AiLessonInterviewQa("Compare Forward Chaining vs Backward Chaining.", "Forward chaining drives from observed facts to conclusions; Backward chaining starts with a hypothesis and searches backward for supporting evidence.")
      ),
      practiceQuestions = listOf("Add a rule inferring 'alert_oncall' when daemon restart fails.", "Allow comma-separated initial facts via `input()`."),
      mcqs = listOf(
        AiLessonMcq("Which Expert System component holds domain IF-THEN rules?", listOf("Knowledge Base", "GPU Driver", "Audio Codec", "CSS Parser"), 0, "The Knowledge Base stores rules and domain facts separately from inference code."),
        AiLessonMcq("What reasoning strategy starts from observed data and derives conclusions?", listOf("Forward Chaining", "Backward Chaining", "K-Means", "Dropout"), 0, "Forward chaining moves data-upward toward derived facts.")
      )
    ),
    AiLesson(
      id = "ai_t_028", number = 28, module = AiModule.MODULE_2, level = AiLevel.BEGINNER,
      topicName = "Fuzzy Logic",
      introduction = "Real-world concepts like 'warm weather' or 'heavy traffic' rarely flip abruptly at exact decimal thresholds. Fuzzy Logic models graded truth smoothly.",
      definition = "Fuzzy Logic is a many-valued logic system developed by Lotfi Zadeh (1965) where truth values range continuously between `0.0` (completely false) and `1.0` (completely true) rather than binary 0 or 1.",
      detailedExplanation = "Boolean logic says `29.9C` is NOT hot and `30.0C` IS 100% hot—causing jerky fan oscillations. Fuzzy Logic converts crisp inputs into partial membership degrees (e.g., `0.65 Warm`, `0.35 Hot`), evaluates fuzzy rules (`IF Temp is Warm AND Humidity is High THEN Fan = Medium`), and defuzzifies them into one smooth motor speed.",
      completeConceptInfo = "Three classic stages: 1) Fuzzification (crisp -> membership degrees), 2) Fuzzy Rule Inference, 3) Defuzzification (degrees -> crisp actuator output).",
      importantTerminology = listOf(
        AiTermItem("Membership Function", "Curve mapping a crisp measurement to a truth degree inside `[0.0, 1.0]`."),
        AiTermItem("Defuzzification", "Weighted averaging turning fuzzy rule activations back into a single crisp control value.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Mamdani Fuzzy System", "Intuitive linguistic outputs suited to human-readable control."),
        AiClassificationItem("Takagi-Sugeno System", "Outputs mathematical functions suited to adaptive optimization.")
      ),
      workingPrinciples = "Degree_hot(x) = clamp((x - low) / (high - low), 0.0, 1.0); Crisp_Out = sum(weight_i * center_i) / sum(weight_i).",
      architectureComponents = "Crisp Sensor -> Fuzzifier -> Fuzzy Rule Base -> Defuzzifier -> Smooth Actuator.",
      syntax = """# Linear fuzzy membership ramp
def ramp_up(x, start, full):
    return max(0.0, min(1.0, (x - start) / (full - start)))""",
      exampleSummary = "Build a smooth Fuzzy Logic cooling fan controller responding to room temperature.",
      workingProgram = """# Fuzzy Logic Air Conditioner Fan Speed Controller
def fuzzy_cool(temp): return max(0.0, min(1.0, (24.0 - temp) / 6.0))
def fuzzy_warm(temp): return max(0.0, min(1.0, 1.0 - abs(temp - 26.0) / 6.0))
def fuzzy_hot(temp):  return max(0.0, min(1.0, (temp - 26.0) / 8.0))

temp = float(input().strip() or "29.0")
m_cool, m_warm, m_hot = fuzzy_cool(temp), fuzzy_warm(temp), fuzzy_hot(temp)
total = m_cool + m_warm + m_hot
fan_pct = (m_cool * 20.0 + m_warm * 55.0 + m_hot * 95.0) / max(1e-6, total)
print(f"Temp={temp}C -> Membership(Cool={m_cool:.2f}, Warm={m_warm:.2f}, Hot={m_hot:.2f})")
print(f"Smooth Defuzzified Fan Speed = {fan_pct:.1f}%")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python fuzzy_logic.py` with room temperature in Celsius (e.g. 29.0).",
      sampleInput = "29.0",
      sampleStdin = "29.0",
      expectedOutput = """Temp=29.0C -> Membership(Cool=0.00, Warm=0.50, Hot=0.38)
Smooth Defuzzified Fan Speed = 72.1%""",
      lineByLineExplanation = listOf(
        AiLineExplanation("fuzzy_cool / fuzzy_warm / fuzzy_hot", "Maps crisp temperature into partial overlapping membership degrees in [0, 1]."),
        AiLineExplanation("fan_pct = (m_cool*20 + ...)/total", "Weighted centroid defuzzification producing smooth fan RPM without abrupt jumps.")
      ),
      realWorldApplications = listOf("Washing machine load-sensing cycles", "Subway smooth braking control (Sendai Subway)", "Camera autofocus & HVAC chillers"),
      advantages = listOf("Eliminates abrupt step-threshold chatter", "Handles vague linguistic rules naturally without large datasets"),
      disadvantages = listOf("Tuning membership curves manually becomes tedious when variables multiply"),
      practicalUseCases = listOf("Appliance controllers", "Smooth gaming AI steering"),
      importantNotes = listOf("Fuzzy Logic models degree of membership (vagueness), NOT randomness (probability)! Saying a bottle is 0.4 full differs from a 40% chance of poison.", "Widely tested concept in AI fundamentals exams."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How does Fuzzy Logic differ from Probability?", "Probability measures likelihood of an uncertain event occurring; Fuzzy Logic measures the partial degree to which a known state belongs to a vague category."),
        AiLessonInterviewQa("Name the three steps of a Fuzzy Inference Controller.", "Fuzzification, Rule Evaluation, and Defuzzification.")
      ),
      practiceQuestions = listOf("Test temperatures 20.0, 26.0, and 34.0.", "Add humidity membership as a second fuzzy input."),
      mcqs = listOf(
        AiLessonMcq("What range of truth values does Fuzzy Logic allow?", listOf("Only -1 and 1", "Continuous values in [0.0, 1.0]", "Only integers", "Complex numbers"), 1, "Fuzzy truth degrees lie smoothly between 0.0 and 1.0."),
        AiLessonMcq("Which step converts fuzzy membership weights back to a single motor speed?", listOf("Defuzzification", "Tokenization", "Backpropagation", "Hashing"), 0, "Defuzzification maps fuzzy outputs to a crisp control number.")
      )
    ),
    AiLesson(
      id = "ai_t_029", number = 29, module = AiModule.MODULE_2, level = AiLevel.BEGINNER,
      topicName = "Knowledge Representation",
      introduction = "For an AI system to answer questions, reason over relationships, or ground LLMs in verified facts, information must be structured into representable schemas.",
      definition = "Knowledge Representation (KR) is the study of encoding facts, concepts, relationships, rules, and constraints in structured formalisms that machines can store, query, and reason over efficiently.",
      detailedExplanation = "Classic KR formalisms include Propositional & First-Order Logic, Semantic Networks (node-edge entity triples), Frames/Schemas (entity-attribute objects), Ontologies (hierarchical taxonomies), and Production Rules. Today, Knowledge Graphs powering search engines and GraphRAG pipelines combine structured KR triples `(Subject, Predicate, Object)` directly with neural embeddings.",
      completeConceptInfo = "Good KR balances expressive power (can represent nuanced exceptions) with computational tractability (fast multi-hop inference).",
      importantTerminology = listOf(
        AiTermItem("Knowledge Triple", "Directed graph edge `(Entity1, Relation, Entity2)`, e.g., `(Python, created_by, Guido)`."),
        AiTermItem("Ontology", "Formal shared hierarchy defining classes, properties, and inheritance rules.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Declarative KR", "Facts, logic assertions, and Semantic Knowledge Graphs."),
        AiClassificationItem("Procedural KR", "Executable rules and behavioral scripts encoding how-to steps.")
      ),
      workingPrinciples = "Store entities and relations as directed labeled graphs or logical clauses enabling transitive multi-hop traversal.",
      architectureComponents = "Entity Extractor -> Triple Store / Knowledge Graph -> Graph Query Engine -> Reasoner.",
      syntax = """# Knowledge Graph triple representation
graph = {("Alan Turing", "pioneered"): "Computer Science"}""",
      exampleSummary = "Build an in-memory Knowledge Graph supporting multi-hop entity traversal in Python.",
      workingProgram = """# Semantic Knowledge Graph with Multi-Hop Inheritance Lookup
triples = [
    ("PyTorch", "is_a", "Deep Learning Framework"),
    ("Deep Learning Framework", "uses", "GPU Tensors"),
    ("NumPy", "is_a", "Numerical Library"),
    ("Numerical Library", "supports", "Vectorized Arrays")
]

def query_entity(start):
    facts = []
    frontier = [start]
    while frontier:
        cur = frontier.pop(0)
        for s, rel, obj in triples:
            if s.lower() == cur.lower():
                facts.append(f"{s} --[{rel}]--> {obj}")
                frontier.append(obj)
    return facts

entity = input().strip() or "PyTorch"
for fact in query_entity(entity):
    print(fact)""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python knowledge_rep.py` and enter PyTorch or NumPy.",
      sampleInput = "PyTorch",
      sampleStdin = "PyTorch",
      expectedOutput = """PyTorch --[is_a]--> Deep Learning Framework
Deep Learning Framework --[uses]--> GPU Tensors""",
      lineByLineExplanation = listOf(
        AiLineExplanation("triples = [(subject, rel, obj)]", "Encodes structured semantic facts as graph triples."),
        AiLineExplanation("frontier.append(obj)", "Traverses inferred relationships across multiple hops (Graph reasoning).")
      ),
      realWorldApplications = listOf("Google Knowledge Graph panels", "Enterprise GraphRAG grounding for LLMs", "Biomedical drug-gene interaction graphs"),
      advantages = listOf("Verifiable facts eliminate LLM guesswork on structured entity links", "Supports exact multi-hop inheritance queries"),
      disadvantages = listOf("Maintaining clean, disambiguated ontologies requires ongoing curation"),
      practicalUseCases = listOf("Structured enterprise QA backends", "Semantic catalog search"),
      importantNotes = listOf("Knowledge Graphs are experiencing a huge resurgence via GraphRAG to reduce LLM hallucinations.", "Always canonicalize entity aliases cleanly."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What is a Knowledge Graph triple?", "A `(Subject, Predicate, Object)` assertion representing two entities connected by a directed typed relationship."),
        AiLessonInterviewQa("How do Knowledge Graphs help modern LLMs?", "They provide factual multi-hop context during retrieval (GraphRAG), preventing fabricated entity claims.")
      ),
      practiceQuestions = listOf("Prevent infinite cycles using a `visited` set.", "Add TensorFlow triples to the graph."),
      mcqs = listOf(
        AiLessonMcq("What three components form a standard Knowledge Graph triple?", listOf("Input, Weight, Bias", "Subject, Predicate, Object", "Header, Body, Footer", "Row, Column, Cell"), 1, "Semantic triples store `(Subject, Predicate, Object)` assertions."),
        AiLessonMcq("Why is Knowledge Representation valuable alongside LLMs?", listOf("Slows down compilation", "Provides verifiable structured relationships for factual grounding", "Replaces monitors", "Deletes weights"), 1, "Graph grounding anchors generation in factual entity relationships.")
      )
    ),
    AiLesson(
      id = "ai_t_030", number = 30, module = AiModule.MODULE_2, level = AiLevel.BEGINNER,
      topicName = "Automated Reasoning",
      introduction = "Knowing facts is passive; Automated Reasoning lets AI systems derive brand-new valid conclusions, verify proofs, and spot logical contradictions automatically.",
      definition = "Automated Reasoning is the branch of AI dedicated to building algorithms that apply formal deduction, induction, abduction, or constraint satisfaction to derive logically sound conclusions from premises.",
      detailedExplanation = "From theorem provers verifying airplane avionics software to SAT solvers scheduling airline crews, Automated Reasoning guarantees logical validity. Unlike probabilistic guessing, deductive Modus Ponens guarantees true conclusions whenever premises hold. Modern neuro-symbolic coding agents pair LLMs with SAT/SMT theorem provers to verify proofs.",
      completeConceptInfo = "Three reasoning modes: Deduction (general rule -> guaranteed specific conclusion), Induction (specific cases -> general pattern), Abduction (effect -> likeliest explanation).",
      importantTerminology = listOf(
        AiTermItem("Modus Ponens", "Rule of inference: given `P` and `P -> Q`, deduce `Q`."),
        AiTermItem("Constraint Satisfaction (CSP)", "Finding variable assignments obeying all simultaneous constraints (e.g., timetables).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Deductive Reasoning", "Certain logical truth preservation (Prolog, SAT/SMT solvers)."),
        AiClassificationItem("Abductive & Probabilistic Reasoning", "Inferring most probable cause given symptoms or evidence.")
      ),
      workingPrinciples = "Iterative Resolution / Unification tests logical entailment `KB |= Query`.",
      architectureComponents = "Axiom Store -> Unifier & Resolution Engine -> Proof Trace / Contradiction Checker.",
      syntax = """# Deductive implication check
if P and implies(P, Q):
    deduce(Q)""",
      exampleSummary = "Run an Automated Deductive Reasoner checking access safety policies via Modus Ponens.",
      workingProgram = """# Automated Deductive Policy Reasoner
facts = {"is_verified_user", "has_mfa"}
implications = [
    ("has_mfa", "session_trusted"),
    ("is_verified_user", "eligible_role"),
]

# Joint deduction rule
for premise, conclusion in implications:
    if premise in facts:
        facts.add(conclusion)
        print(f"Deduced '{conclusion}' from '{premise}'")

can_deploy = {"session_trusted", "eligible_role"}.issubset(facts)
print(f"Automated Safety Proof (Deploy Allowed): {can_deploy}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python automated_reasoning.py` to verify logical policy proof.",
      sampleInput = "Premises: {'is_verified_user', 'has_mfa'}",
      sampleStdin = "",
      expectedOutput = """Deduced 'session_trusted' from 'has_mfa'
Deduced 'eligible_role' from 'is_verified_user'
Automated Safety Proof (Deploy Allowed): True""",
      lineByLineExplanation = listOf(
        AiLineExplanation("if premise in facts: facts.add(conclusion)", "Applies Modus Ponens deduction safely."),
        AiLineExplanation("issubset(facts)", "Verifies exact joint logical entailment.")
      ),
      realWorldApplications = listOf("Cloud IAM security policy verification", "Chip design formal verification", "Airline crew & exam timetable scheduling"),
      advantages = listOf("Mathematically sound guarantees with zero statistical hallucination"),
      disadvantages = listOf("Combinatorial explosion on unguided massive search spaces"),
      practicalUseCases = listOf("Access-control verification", "Dependency version solvers"),
      importantNotes = listOf("Deduction preserves 100% truth when axioms are true; Induction generalizes statistically.", "SAT solvers routinely solve industrial schedules with millions of clauses."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Contrast Deduction, Induction, and Abduction.", "Deduction derives certain specifics from general rules; Induction induces general rules from examples; Abduction infers the likeliest cause of an observation."),
        AiLessonInterviewQa("Where do tech companies use SAT/SMT automated reasoning daily?", "Package dependency resolution, cloud firewall policy proofing, and hardware circuit verification.")
      ),
      practiceQuestions = listOf("Remove 'has_mfa' and confirm Deploy Allowed flips to False.", "Add a rule that blocks deployment if 'expired_token' is present."),
      mcqs = listOf(
        AiLessonMcq("Given 'If rain then wet street' and 'It is raining', concluding 'wet street' uses which rule?", listOf("Modus Ponens", "K-Means", "Dropout", "Backpropagation"), 0, "Modus Ponens deduces Q from P and P -> Q."),
        AiLessonMcq("Which reasoning form infers a general law from repeated sample observations?", listOf("Induction", "Deduction", "Negation", "Bitmasking"), 0, "Machine Learning primarily performs statistical induction from training examples.")
      )
    ),
    AiLesson(
      id = "ai_t_031", number = 31, module = AiModule.MODULE_2, level = AiLevel.BEGINNER,
      topicName = "Speech Recognition",
      introduction = "Speech Recognition turns continuous acoustic air vibrations into readable text—powering voice search, accessibility captions, and hands-free assistants.",
      definition = "Automatic Speech Recognition (ASR) is an AI branch converting spoken audio waveforms into written text transcripts using signal processing and sequence acoustic/language models.",
      detailedExplanation = "Sound waves are sampled (e.g., 16,000 times per second), sliced into overlapping 25ms frames, transformed via Fourier transforms into Mel-Frequency Spectrograms, and fed to neural architectures like Conformer, CTC, or OpenAI Whisper. An acoustic-language decoder resolves homophones ('recognize speech' vs 'wreck a nice beach') using linguistic context.",
      completeConceptInfo = "ASR vs TTS: ASR maps Speech -> Text; Text-to-Speech (TTS) maps Text -> Speech.",
      importantTerminology = listOf(
        AiTermItem("Spectrogram", "2D time-vs-frequency energy heatmap extracted from raw audio waves."),
        AiTermItem("Word Error Rate (WER)", "Standard ASR metric counting substitutions, deletions, and insertions divided by word count.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Command / Wake-Word ASR", "Lightweight on-device recognition of short triggers ('Hey Assistant')."),
        AiClassificationItem("Continuous Conversational ASR", "Full-sentence Whisper/Conformer transcription handling accents and punctuation.")
      ),
      workingPrinciples = "Audio Waveform -> Pre-emphasis -> STFT / Mel Spectrogram -> Encoder-Decoder Transformer -> Text Transcript.",
      architectureComponents = "Microphone PCM Stream -> Feature Extractor (Mel Bins) -> Acoustic Encoder -> Language Beam Decoder.",
      syntax = """# Evaluating ASR transcript quality with Word Error Rate (WER) proxy
wer = edit_distance(ref_words, hyp_words) / len(ref_words)""",
      exampleSummary = "Compute audio frame energy & simplified Word Error Rate (WER) evaluation metric in Python.",
      workingProgram = """# ASR Frame Energy Gate + Transcript Match Evaluator
ref = "turn on the living room lights".split()
hyp = "turn on living room light".split()

# Simple word-level alignment error count (Levenshtein on tokens)
n, m = len(ref), len(hyp)
dp = [[0]*(m+1) for _ in range(n+1)]
for i in range(n+1): dp[i][0] = i
for j in range(m+1): dp[0][j] = j
for i in range(1, n+1):
    for j in range(1, m+1):
        cost = 0 if ref[i-1] == hyp[j-1] else 1
        dp[i][j] = min(dp[i-1][j]+1, dp[i][j-1]+1, dp[i-1][j-1]+cost)

wer = dp[n][m] / n
print(f"Reference: {' '.join(ref)}")
print(f"Hypothesis: {' '.join(hyp)}")
print(f"Edit Errors={dp[n][m]}, Word Error Rate (WER)={wer*100:.1f}%")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (Whisper / SpeechRecognition in full apps)"),
      executionInstructions = "Run `python speech_asr.py` to compute exact WER between reference and hypothesis transcripts.",
      sampleInput = "6-word reference vs 5-word hypothesis transcript",
      sampleStdin = "",
      expectedOutput = """Reference: turn on the living room lights
Hypothesis: turn on living room light
Edit Errors=2, Word Error Rate (WER)=33.3%""",
      lineByLineExplanation = listOf(
        AiLineExplanation("dp = [[0]*(m+1) ...]", "Dynamic programming table tracking insertions, deletions, and substitutions."),
        AiLineExplanation("wer = dp[n][m] / n", "Divides minimum word edits by reference sentence length.")
      ),
      realWorldApplications = listOf("Live captions in video meetings", "Clinical doctor-patient dictation", "In-car hands-free navigation"),
      advantages = listOf("Improves digital accessibility and 3x faster hands-free input speed"),
      disadvantages = listOf("Background noise, overlapping speakers, and rare proper nouns degrade accuracy"),
      practicalUseCases = listOf("Benchmarking voice assistant accuracy across accents"),
      importantNotes = listOf("Lower WER is better (0% = perfect transcription).", "Voice Activity Detection (VAD) skips silence frames to save compute."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why convert raw audio waves to Mel-spectrograms?", "Human hearing perceives frequencies logarithmically; Mel bins highlight phonetic features while compressing raw waveform dimension."),
        AiLessonInterviewQa("What is Word Error Rate (WER)?", "WER = (Substitutions + Deletions + Insertions) / Total Reference Words.")
      ),
      practiceQuestions = listOf("Test identical strings and verify WER=0.0%.", "Handle capitalization normalization before comparing."),
      mcqs = listOf(
        AiLessonMcq("Which metric evaluates Automatic Speech Recognition transcript accuracy?", listOf("R-Squared", "Word Error Rate (WER)", "IoU", "BLEU image score"), 1, "WER measures word-level substitutions, insertions, and deletions."),
        AiLessonMcq("What visual representation feeds most modern speech encoders?", listOf("RGB bitmap", "Mel-Frequency Spectrogram", "SQL schema", "HTML DOM"), 1, "Mel spectrograms encode time, frequency, and acoustic energy.")
      )
    ),
    AiLesson(
      id = "ai_t_032", number = 32, module = AiModule.MODULE_2, level = AiLevel.BEGINNER,
      topicName = "Pattern Recognition",
      introduction = "At the mathematical heart of intelligence lies Pattern Recognition—spotting recurring signatures in fingerprints, ECG heartbeats, handwriting, or network traffic.",
      definition = "Pattern Recognition is the automated discovery and classification of regularities, shapes, or statistical signatures inside raw numerical, visual, acoustic, or temporal data.",
      detailedExplanation = "Pattern Recognition predates modern deep nets and unifies statistical classifiers, template matching, structural grammar matching, and nearest-prototype clustering. By measuring distance (Euclidean or Cosine) in feature space, a recognizer groups incoming observations with previously learned class prototypes.",
      completeConceptInfo = "Pipeline: Signal Acquisition -> Noise Filtering -> Invariant Feature Extraction -> Distance/Similarity Classifier.",
      importantTerminology = listOf(
        AiTermItem("Feature Vector", "Fixed-length numeric array capturing invariant characteristics of a pattern."),
        AiTermItem("Class Prototype", "Representative centroid vector characterizing a known pattern category.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Statistical Pattern Recognition", "Measures distances or probability densities in numeric feature spaces."),
        AiClassificationItem("Structural / Syntactic Recognition", "Matches hierarchical shapes, curves, or grammatical sub-patterns.")
      ),
      workingPrinciples = "Assign input vector x to prototype c minimizing distance d(x, mu_c).",
      architectureComponents = "Feature Extractor -> Prototype Store -> Distance Metric -> Decision Classifier.",
      syntax = """# Nearest-prototype pattern classifier
best_label = min(prototypes, key=lambda c: euclidean(x, prototypes[c]))""",
      exampleSummary = "Recognize character density patterns using nearest-centroid feature-space Euclidean distance.",
      workingProgram = """# Pattern Recognition: Nearest-Centroid Feature Classifier
import math

prototypes = {
    "Digit_0": (0.85, 0.20),   # (outer_ring_density, center_density)
    "Digit_1": (0.15, 0.90),
    "Digit_8": (0.80, 0.78)
}

sample = (0.82, 0.74)
distances = {
    label: math.dist(sample, vec)
    for label, vec in prototypes.items()
}
match = min(distances, key=distances.get)
for label, d in distances.items():
    print(f"Distance to {label}: {d:.3f}")
print(f"Recognized Pattern: {match}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python pattern_recognition.py` to classify the incoming feature tuple.",
      sampleInput = "sample = (0.82, 0.74)",
      sampleStdin = "",
      expectedOutput = """Distance to Digit_0: 0.541
Distance to Digit_1: 0.689
Distance to Digit_8: 0.045
Recognized Pattern: Digit_8""",
      lineByLineExplanation = listOf(
        AiLineExplanation("prototypes = {...}", "Stores ideal feature coordinates `(outer_ring_density, center_density)` per pattern."),
        AiLineExplanation("math.dist(sample, vec)", "Measures Euclidean distance in 2D pattern space."),
        AiLineExplanation("min(distances, key=distances.get)", "Selects nearest prototype match.")
      ),
      realWorldApplications = listOf("Fingerprint & iris biometric matching", "ECG arrhythmia heartbeat detection", "Radar target signature ID"),
      advantages = listOf("Works effectively even with compact domain-engineered feature vectors"),
      disadvantages = listOf("Raw unscaled features skew Euclidean distances unless normalized"),
      practicalUseCases = listOf("Fast wearable gesture classifiers", "Quality control signal matching"),
      importantNotes = listOf("Always normalize feature scales before applying Euclidean distance.", "Cosine similarity compares angle rather than vector length."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How does Feature Scaling impact Pattern Recognition?", "Without scaling, wide-range features like salary completely dominate small-range features like age inside Euclidean distance."),
        AiLessonInterviewQa("Give three real-world pattern recognition examples.", "Biometric fingerprint matching, optical handwriting OCR, and medical ECG arrhythmia detection.")
      ),
      practiceQuestions = listOf("Accept two floats from `input()` as sample coordinates.", "Switch from `math.dist` to cosine similarity."),
      mcqs = listOf(
        AiLessonMcq("What mathematical operation finds the closest prototype in Euclidean pattern space?", listOf("Square of difference summed and square-rooted", "String concatenation", "Bitwise OR", "Hash digest"), 0, "Euclidean distance computes sqrt(sum((x_i - p_i)^2))."),
        AiLessonMcq("Why normalize features before measuring distances?", listOf("So large-unit columns do not overpower small-unit columns", "To remove Python floats", "To invert labels", "To increase disk size"), 0, "Normalization ensures fair contribution across features.")
      )
    ),
    AiLesson(
      id = "ai_t_033", number = 33, module = AiModule.MODULE_2, level = AiLevel.BEGINNER,
      topicName = "Intelligent Agents",
      introduction = "Rather than viewing AI as a single standalone function, formal AI theory models intelligence through PEAS-designed agents interacting continuously with dynamic environments.",
      definition = "An Intelligent Agent is an autonomous entity that perceives its environment via sensors and acts upon that environment via actuators to achieve measurable objectives.",
      detailedExplanation = "Engineers specify an agent using the PEAS framework: Performance measure, Environment, Actuators, and Sensors. Agent sophistication rises across five architectures: Simple Reflex, Model-Based Reflex (internal world tracking), Goal-Based, Utility-Based (optimizing tradeoffs), and Learning Agents (self-improving Critic + Learning Element).",
      completeConceptInfo = "PEAS Example (Robot Vacuum): P=cleanliness & battery; E=rooms/obstacles; A=wheels/suction; S=bumpers/dirt sensor.",
      importantTerminology = listOf(
        AiTermItem("PEAS Framework", "Performance, Environment, Actuators, Sensors checklist for agent design."),
        AiTermItem("Agent Function", "Abstract mathematical mapping from percept sequences to actions.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Simple Reflex & Model-Based", "Condition-action rules with optional internal world state."),
        AiClassificationItem("Goal-Based & Utility-Based", "Explicit planning and continuous tradeoff maximization.")
      ),
      workingPrinciples = "Percept -> Internal State Update -> Utility/Goal Evaluation -> Actuator Output.",
      architectureComponents = "Sensors -> State Model -> Critic -> Learning Element -> Performance Element -> Actuators.",
      syntax = """# Agent step loop pattern
percept = env.sense()
action = agent.select_action(percept)
env.apply(action)""",
      exampleSummary = "Simulate a Model-Based Vacuum Cleaning Agent clearing a 2-room grid without repeating clean rooms.",
      workingProgram = """# Model-Based Intelligent Vacuum Agent
env = {"RoomA": "Dirty", "RoomB": "Dirty"}
pos = "RoomA"
known_clean = set()
steps = 0

while len(known_clean) < len(env):
    steps += 1
    if env[pos] == "Dirty":
        env[pos] = "Clean"
        known_clean.add(pos)
        print(f"Step {steps}: Sucked dirt in {pos}")
    else:
        pos = "RoomB" if pos == "RoomA" else "RoomA"
        print(f"Step {steps}: Moved to {pos}")

print(f"Goal Complete in {steps} steps! State={env}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python intelligent_agent.py` to trace the agent clearing both rooms.",
      sampleInput = "Dirty RoomA and RoomB",
      sampleStdin = "",
      expectedOutput = """Step 1: Sucked dirt in RoomA
Step 2: Moved to RoomB
Step 3: Sucked dirt in RoomB
Goal Complete in 3 steps! State={'RoomA': 'Clean', 'RoomB': 'Clean'}""",
      lineByLineExplanation = listOf(
        AiLineExplanation("known_clean = set()", "Internal model state tracking previously cleaned rooms so the agent stops."),
        AiLineExplanation("while len(known_clean) < len(env):", "Terminates autonomously once goal condition is achieved.")
      ),
      realWorldApplications = listOf("Autonomous warehouse rovers", "Automated stock rebalancing agents", "Software CI/CD triage bots"),
      advantages = listOf("Clear PEAS separation clarifies sensor/actuator engineering boundaries"),
      disadvantages = listOf("Partially observable or stochastic environments can stale internal models"),
      practicalUseCases = listOf("Designing any interactive AI tool or game NPC"),
      importantNotes = listOf("Always start new autonomous AI designs by writing out the PEAS table.", "Model-based agents avoid infinite loops common in pure reflex bots."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What does PEAS stand for in Intelligent Agent design?", "Performance measure, Environment, Actuators, and Sensors."),
        AiLessonInterviewQa("Differentiate a Goal-Based Agent from a Utility-Based Agent.", "A Goal-Based agent checks binary success (reached destination?), while a Utility-Based agent ranks competing valid paths by speed, safety, and cost.")
      ),
      practiceQuestions = listOf("Add a third room RoomC to `env` and update movement logic.", "Track battery cost: 1 unit per move, 2 units per clean."),
      mcqs = listOf(
        AiLessonMcq("In PEAS, what does 'E' stand for?", listOf("Encryption", "Environment", "Epoch", "Embedding"), 1, "PEAS stands for Performance, Environment, Actuators, Sensors."),
        AiLessonMcq("Which agent architecture evaluates continuous tradeoffs like speed vs safety?", listOf("Simple Reflex", "Utility-Based Agent", "Static Loop", "Lookup Table"), 1, "Utility-Based agents maximize continuous utility scores across competing criteria.")
      )
    ),
    AiLesson(
      id = "ai_t_034", number = 34, module = AiModule.MODULE_2, level = AiLevel.BEGINNER,
      topicName = "Multi-Agent Systems",
      introduction = "Complex tasks—traffic intersections, warehouse fleets, or software engineering teams—exceed what a single isolated model can coordinate efficiently.",
      definition = "A Multi-Agent System (MAS) consists of multiple interacting intelligent agents operating within a shared environment, communicating, cooperating, negotiating, or competing to achieve individual or collective objectives.",
      detailedExplanation = "Unlike monolithic single-agent loops, MAS splits responsibilities across specialized agents (e.g., Planner Agent, Researcher Agent, Coder Agent, Reviewer Agent). Key engineering challenges include message-passing protocols, avoiding deadlocks, credit assignment across team members, and preventing cascading hallucination loops between LLM agents.",
      completeConceptInfo = "Interaction structures: Cooperative (warehouse swarm), Competitive (adversarial trading/games), and Mixed-Motive (traffic negotiation).",
      importantTerminology = listOf(
        AiTermItem("Coordination Protocol", "Rules or message queues governing turn-taking and task handoff among agents."),
        AiTermItem("Decentralized Control", "Each agent decides locally from neighbor messages without a single bottleneck server.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Cooperative Swarm / Team", "Shared global objective split across specialized sub-agents."),
        AiClassificationItem("Competitive / Market MAS", "Self-interested agents bidding or optimizing local rewards.")
      ),
      workingPrinciples = "Shared Task Queue + Agent Role Handlers -> Message Bus -> Consensus/Verification Gate.",
      architectureComponents = "Orchestrator / Broker <-> Specialist Agent 1..N <-> Shared Memory Blackboard.",
      syntax = """# Cooperative Multi-Agent blackboard pattern
task = orchestrator.assign(worker_agents)
verified = reviewer_agent.verify(task.result)""",
      exampleSummary = "Simulate a 3-agent collaborative pipeline (Planner -> Builder -> Verifier) completing a software deliverable.",
      workingProgram = """# Cooperative 3-Agent Pipeline (Planner -> Worker -> Reviewer)
def planner_agent(goal):
    return [f"Subtask-1: Design {goal}", f"Subtask-2: Test {goal}"]

def builder_agent(subtask):
    return f"Built[{subtask}]"

def reviewer_agent(artifact):
    return "APPROVED" if "Test" in artifact or "Design" in artifact else "REJECTED"

goal = input().strip() or "RAG Pipeline"
plan = planner_agent(goal)
for item in plan:
    work = builder_agent(item)
    verdict = reviewer_agent(work)
    print(f"{item} -> {work} -> Review: {verdict}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python multi_agent.py` to trace multi-agent delegation and verification.",
      sampleInput = "RAG Pipeline",
      sampleStdin = "RAG Pipeline",
      expectedOutput = """Subtask-1: Design RAG Pipeline -> Built[Subtask-1: Design RAG Pipeline] -> Review: APPROVED
Subtask-2: Test RAG Pipeline -> Built[Subtask-2: Test RAG Pipeline] -> Review: APPROVED""",
      lineByLineExplanation = listOf(
        AiLineExplanation("planner_agent(goal)", "Decomposes a high-level user request into ordered subtasks."),
        AiLineExplanation("builder_agent(item)", "Executes individual specialist work units."),
        AiLineExplanation("reviewer_agent(work)", "Independently verifies outputs before acceptance.")
      ),
      realWorldApplications = listOf("Multi-drone search & rescue coordination", "Automated AI coding teams (Planner + Coder + Tester)", "Smart grid energy bidding"),
      advantages = listOf("Modularity, specialization, fault tolerance, and cleaner prompt focus per role"),
      disadvantages = listOf("Increased token/compute overhead and risk of infinite negotiation loops without max-turn caps"),
      practicalUseCases = listOf("CrewAI/LangGraph style orchestrator pipelines", "Distributed warehouse dispatch"),
      importantNotes = listOf("Always enforce a strict `max_iterations` step budget on multi-agent loops.", "A dedicated Verifier agent dramatically reduces cascading mistakes."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why split a complex LLM workflow into a Multi-Agent System instead of one giant prompt?", "Role separation prevents prompt bloat, enables specialized tool access per agent, and adds independent verification checks."),
        AiLessonInterviewQa("What safeguard is mandatory in multi-agent conversational loops?", "Strict maximum step budgets, cycle detection, and deterministic termination conditions.")
      ),
      practiceQuestions = listOf("Add a max retry counter when reviewer returns REJECTED.", "Add a fourth Documentation agent."),
      mcqs = listOf(
        AiLessonMcq("What defines a Cooperative Multi-Agent System?", listOf("One single loop running solo", "Multiple specialized agents exchanging messages toward a shared goal", "A broken compiler", "Static CSS rules"), 1, "Cooperative MAS splits complex workflows across collaborating specialized agents."),
        AiLessonMcq("Why enforce `max_steps` inside autonomous multi-agent loops?", listOf("Prevent infinite chatter and runaway compute costs", "Make strings uppercase", "Disable Python imports", "Encrypt output"), 0, "Step caps stop cyclic agent loops cleanly.")
      )
    )
  )
}
