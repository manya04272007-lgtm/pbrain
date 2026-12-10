package com.example.data

import com.example.model.AiComparisonRow
import com.example.model.AiCourseOverviewInfo
import com.example.model.AiEvolutionMilestone
import com.example.model.AiHistoryTopic

object AiOverviewData {

  val info = AiCourseOverviewInfo(
    introTopics = listOf(
      AiHistoryTopic(
        id = "ai_over_01",
        number = 1,
        title = "What is Artificial Intelligence?",
        summary = "Artificial Intelligence (AI) is the science and engineering of building machines capable of perception, reasoning, learning, language understanding, planning, and autonomous action.",
        keyPoints = listOf(
          "Encompasses symbolic logic, heuristic search, statistical Machine Learning, Deep Neural Networks, and Generative Foundation Models.",
          "An AI agent perceives its environment through sensors (text, images, audio, telemetry) and acts through actuators (API calls, text, motor commands) to maximize goals.",
          "Powers everyday technologies from web search and translation to autonomous robotics and scientific discovery."
        )
      ),
      AiHistoryTopic(
        id = "ai_over_02",
        number = 2,
        title = "From Rule-Based Systems to Foundation Models",
        summary = "AI evolved from 1950s symbolic theorem provers and 1980s Expert Systems into statistical Machine Learning, 2012 GPU-powered Deep Learning, and modern Transformer Foundation Models.",
        keyPoints = listOf(
          "Classical GOFAI used explicit human-authored IF-THEN rules; modern AI learns representations automatically from massive data.",
          "The 2017 Transformer architecture unlocked parallel sequence modeling, giving rise to GPT, BERT, vision transformers, and multimodal agents.",
          "Agentic AI combines LLMs with Retrieval-Augmented Generation (RAG), tools, and planning loops."
        )
      ),
      AiHistoryTopic(
        id = "ai_over_03",
        number = 3,
        title = "Python Ecosystem for AI Development",
        summary = "Python serves as the universal orchestration language for AI, bridging fast C++/CUDA tensor kernels with expressive readable scripts.",
        keyPoints = listOf(
          "Core Numeric Stack: NumPy (n-dimensional arrays), Pandas (dataframes), Matplotlib/Seaborn (visual diagnostics).",
          "ML & DL Frameworks: Scikit-learn (classical ML), PyTorch & TensorFlow/Keras (neural networks & autograd).",
          "NLP, GenAI & Vision: NLTK, spaCy, Hugging Face Transformers, and OpenCV."
        )
      ),
      AiHistoryTopic(
        id = "ai_over_04",
        number = 4,
        title = "Responsible AI & Engineering Rigor",
        summary = "Production AI systems demand rigorous evaluation, bias auditing, privacy protection, explainability, and safety guardrails.",
        keyPoints = listOf(
          "Evaluate generative models on groundedness, toxicity, latency, cost, and hallucination rates—not only fluency.",
          "Use SHAP/LIME, fairness metrics, differential privacy, and federated training when deploying high-stakes systems.",
          "Maintain strict data hygiene and holdout validation splits to prevent overfitting and data leakage."
        )
      )
    ),
    paradigmComparison = listOf(
      AiComparisonRow(
        aspect = "Scope & Definition",
        artificialIntelligence = "Broadest discipline: any machine exhibiting human-like intelligence (rules, search, ML, robotics).",
        machineLearning = "Subset of AI where algorithms learn patterns from experience/data without explicit programming.",
        deepLearning = "Subset of ML using multi-layer Artificial Neural Networks for end-to-end representation learning.",
        dataScience = "Interdisciplinary field extracting insights & business value via statistics, SQL, EDA, and ML."
      ),
      AiComparisonRow(
        aspect = "Feature Engineering",
        artificialIntelligence = "May use hand-crafted ontologies, logical predicates, or learned features.",
        machineLearning = "Often relies on domain-crafted tabular features (scaling, encoding, interactions).",
        deepLearning = "Learns hierarchical features automatically from raw pixels, waveforms, or token sequences.",
        dataScience = "Focuses heavily on feature cleaning, aggregation, visualization, and causal interpretation."
      ),
      AiComparisonRow(
        aspect = "Compute & Data Needs",
        artificialIntelligence = "Varies from lightweight heuristic trees to cluster-scale foundation models.",
        machineLearning = "Effective on medium datasets (thousands to millions of rows) on standard CPUs.",
        deepLearning = "Thrives on huge unstructured datasets and GPU/TPU tensor acceleration.",
        dataScience = "Runs across SQL warehouses, notebooks, Spark clusters, and BI dashboards."
      ),
      AiComparisonRow(
        aspect = "Typical Outputs",
        artificialIntelligence = "Decisions, actions, plans, autonomous behaviors, synthesized text/images.",
        machineLearning = "Predictions, classifications, clusters, risk scores.",
        deepLearning = "Embeddings, bounding boxes, translations, generated media, policy values.",
        dataScience = "Executive reports, KPI metrics, A/B test verdicts, forecasting pipelines."
      )
    ),
    evolutionTimeline = listOf(
      AiEvolutionMilestone(
        year = "1950–1956",
        milestoneName = "Birth of Artificial Intelligence",
        pioneers = "Alan Turing, John McCarthy, Marvin Minsky",
        summary = "Turing proposed the Imitation Game (1950); McCarthy coined 'Artificial Intelligence' at the 1956 Dartmouth Workshop.",
        highlights = listOf("Formal search algorithms (Logic Theorist)", "Early neural Perceptron (Frank Rosenblatt, 1957)")
      ),
      AiEvolutionMilestone(
        year = "1980–1997",
        milestoneName = "Expert Systems & Statistical ML",
        pioneers = "Edward Feigenbaum, Vladimir Vapnik, Yann LeCun",
        summary = "Commercial Expert Systems modeled medical/industrial rules before yielding to SVMs, Decision Trees, and IBM Deep Blue (1997).",
        highlights = listOf("Backpropagation popularized (1986)", "LeNet CNN reads handwritten digits", "Support Vector Machines mature")
      ),
      AiEvolutionMilestone(
        year = "2012–2016",
        milestoneName = "The Deep Learning Revolution",
        pioneers = "Geoffrey Hinton, Alex Krizhevsky, Demis Hassabis",
        summary = "AlexNet crushed ImageNet on GPUs (2012), and DeepMind's AlphaGo defeated Go world champion Lee Sedol (2016).",
        highlights = listOf("ReLU + Dropout + GPU training", "ResNet, Word2Vec, Seq2Seq Attention")
      ),
      AiEvolutionMilestone(
        year = "2017–Present",
        milestoneName = "Transformers, Generative AI & Agents",
        pioneers = "Vaswani et al., Modern Open & Frontier Labs",
        summary = "'Attention Is All You Need' launched BERT, GPT, Diffusion image models, RAG architectures, and autonomous AI agents.",
        highlights = listOf("Zero/Few-shot reasoning & Chain-of-Thought", "Multimodal vision-audio-text models", "Tool-using Agentic workflows")
      )
    ),
    pillarsOfAi = listOf(
      "Search & Planning" to "BFS, DFS, A* heuristic search, Minimax, Alpha-Beta pruning, and Monte Carlo Tree Search.",
      "Reasoning & Knowledge" to "Propositional logic, ontologies, knowledge graphs, Bayesian networks, and fuzzy logic.",
      "Learning & Adaptation" to "Supervised, Unsupervised, Self-Supervised, Deep Learning, and Reinforcement Learning.",
      "Perception & Language" to "Computer Vision (CNNs, YOLO, ViT) and Natural Language Processing (Transformers, RAG, ASR).",
      "Action & Ethics" to "Robotics kinematics, autonomous navigation, explainability, fairness, and AI governance."
    ),
    advantages = listOf(
      "Automates repetitive cognitive & perceptual workflows at massive scale 24/7.",
      "Discovers subtle nonlinear patterns invisible to manual human analysis.",
      "Accelerates medicine, climate science, coding productivity, and personalized education.",
      "Operates safely in hazardous environments via autonomous robotics and inspection drones."
    ),
    disadvantages = listOf(
      "High training compute, energy usage, and specialized GPU hardware requirements for large models.",
      "Black-box opacity makes auditing decisions harder without Explainable AI tools.",
      "Vulnerable to dataset bias, hallucinations, prompt injection, and adversarial inputs.",
      "Significant labor market transition and data privacy/copyright challenges."
    ),
    applications = listOf(
      "Healthcare & Biotech" to "Radiology diagnostics, protein folding (AlphaFold), triage chatbots, drug discovery.",
      "Software & Engineering" to "Code assistants, automated bug detection, intelligent log anomaly triage.",
      "Finance & Security" to "Real-time fraud scoring, algorithmic risk hedging, SOC threat hunting.",
      "Autonomous Mobility & Robotics" to "Warehouse picking robots, LiDAR-vision fusion, surgical robotics.",
      "Education & Enterprise" to "Adaptive tutoring assistants, semantic RAG search, document summarization."
    ),
    pythonAndToolsSetup = listOf(
      "Python 3.10+" to "Use isolated virtual environments: `python -m venv ai_env && source ai_env/bin/activate`.",
      "Core Data & ML" to "`pip install numpy pandas matplotlib seaborn scikit-learn` for tabular and mathematical workflows.",
      "Deep Learning & Vision" to "`pip install torch torchvision tensorflow opencv-python` with CUDA GPU support when available.",
      "NLP & GenAI" to "`pip install nltk spacy transformers sentence-transformers` plus vector stores like FAISS/Chroma.",
      "Interactive Notebooks" to "JupyterLab or Google Colab for rapid experimentation and GPU-backed prototyping."
    )
  )
}
