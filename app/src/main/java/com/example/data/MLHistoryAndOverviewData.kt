package com.example.data

import com.example.model.MLComparisonRow
import com.example.model.MLEvolutionMilestone
import com.example.model.MLHistoryInfo
import com.example.model.MLHistoryTopic

object MLHistoryAndOverviewData {

  val info = MLHistoryInfo(
    introTopics = listOf(
      MLHistoryTopic(
        id = "ml_intro_01",
        number = 1,
        title = "What is Machine Learning?",
        summary = "Machine Learning (ML) is the science of teaching computers to discover patterns from data and improve their predictions through experience, instead of following fixed hand-written rules.",
        keyPoints = listOf(
          "Traditional programming: Rules + Data -> Output. Machine Learning: Data + Expected Output -> Learned Rules (Model).",
          "ML excels where human rules are too complex, such as medical imaging, spam filtering, speech recognition, and product recommendations.",
          "Models generalize from historical training samples to make accurate predictions on unseen test data."
        )
      ),
      MLHistoryTopic(
        id = "ml_intro_02",
        number = 2,
        title = "History & Origins of Machine Learning",
        summary = "From Alan Turing's 1950 'Learning Machine' question and Arthur Samuel's 1959 Checkers program to modern Scikit-learn, XGBoost, and deep neural networks, ML evolved alongside statistics and faster compute.",
        keyPoints = listOf(
          "1957: Frank Rosenblatt built the Perceptron, an early binary linear classifier.",
          "1959: Arthur Samuel coined the term 'Machine Learning' at IBM.",
          "1990s–2020s: Rise of SVMs, Random Forests, Gradient Boosting, GPUs, and Deep Learning."
        )
      ),
      MLHistoryTopic(
        id = "ml_intro_03",
        number = 3,
        title = "Why Python is the #1 Language for ML",
        summary = "Python pairs clean, readable syntax with high-speed C/C++ and CUDA numerical libraries like NumPy, Pandas, Scikit-learn, PyTorch, and TensorFlow.",
        keyPoints = listOf(
          "Rapid prototyping lets students go from dataset loading to trained model in under 20 lines.",
          "Vectorized array math in NumPy avoids slow Python loops.",
          "Massive ecosystem across Jupyter Notebooks, Kaggle, cloud APIs, and production servers."
        )
      ),
      MLHistoryTopic(
        id = "ml_intro_04",
        number = 4,
        title = "Core Machine Learning Workflow",
        summary = "Every successful ML project follows a disciplined cycle: defining the problem, collecting and cleaning data, splitting train/test sets, training candidate models, evaluating metrics, tuning hyperparameters, and deploying.",
        keyPoints = listOf(
          "Data quality beats algorithm complexity: clean features drive reliable models.",
          "Always keep a held-out test set untouched until final evaluation to avoid data leakage.",
          "Monitor production models continuously for data drift and accuracy decay."
        )
      ),
      MLHistoryTopic(
        id = "ml_intro_05",
        number = 5,
        title = "How to Prepare for ML Interviews",
        summary = "Campus and industry ML interviews test three pillars: intuition behind algorithms (Linear Regression, Trees, KNN, SVM, K-Means), evaluation metrics (Precision, Recall, ROC-AUC, MSE), and practical coding in Python.",
        keyPoints = listOf(
          "Explain Bias vs Variance and Regularization (L1 Lasso vs L2 Ridge) with clear examples.",
          "Know when to prefer Precision vs Recall vs F1-Score instead of raw Accuracy.",
          "Be ready to walk through end-to-end projects, including cleaning, splitting, and results."
        )
      )
    ),
    aiMlDlComparison = listOf(
      MLComparisonRow(
        aspect = "Core Scope",
        artificialIntelligence = "Broad field of building machines that simulate human intelligence (reasoning, search, rules, perception).",
        machineLearning = "Subset of AI where algorithms learn patterns directly from data without explicit hard-coded rules.",
        deepLearning = "Subset of ML using multi-layer Artificial Neural Networks to automatically learn hierarchical features."
      ),
      MLComparisonRow(
        aspect = "Feature Engineering",
        artificialIntelligence = "Often uses expert knowledge rules, heuristics, and symbolic logic.",
        machineLearning = "Requires domain-guided feature engineering and scaling on structured/tabular data.",
        deepLearning = "Learns raw features automatically from images, audio, and text."
      ),
      MLComparisonRow(
        aspect = "Data & Compute Need",
        artificialIntelligence = "Works even with rule bases and small search spaces.",
        machineLearning = "Performs well on small to medium tabular datasets on a standard CPU.",
        deepLearning = "Thrives on massive datasets (millions of samples) using GPUs or TPUs."
      ),
      MLComparisonRow(
        aspect = "Interpretability",
        artificialIntelligence = "High (deterministic decision trees and explicit rules).",
        machineLearning = "High to Medium (Linear Regression coefficients, feature importance).",
        deepLearning = "Low ('black-box' multi-million weight matrices requiring explainability tools)."
      )
    ),
    evolutionTimeline = listOf(
      MLEvolutionMilestone(
        year = "1943–1959",
        milestoneName = "Birth of Neural Models & 'Machine Learning'",
        pioneers = "McCulloch, Pitts, Turing, Rosenblatt, Samuel",
        summary = "Theoretical neuron circuits, the Turing Test, the Perceptron classifier, and Samuel's self-improving Checkers program.",
        highlights = listOf(
          "1943: First mathematical model of an artificial neuron.",
          "1957: Perceptron hardware classifier for linearly separable patterns.",
          "1959: Arthur Samuel defines Machine Learning."
        )
      ),
      MLEvolutionMilestone(
        year = "1980s–1990s",
        milestoneName = "Backpropagation, Trees & SVMs",
        pioneers = "Rumelhart, Hinton, Quinlan, Cortes, Vapnik",
        summary = "Statistical learning theory, Decision Trees (ID3/C4.5), Backpropagation, and Support Vector Machines reshaped practical ML.",
        highlights = listOf(
          "1986: Popularization of Backpropagation for multi-layer networks.",
          "1995: Random Forests (Ho) and Support Vector Machines (Cortes & Vapnik)."
        )
      ),
      MLEvolutionMilestone(
        year = "2000s–2015",
        milestoneName = "Scikit-learn, Boosting & ImageNet Breakthrough",
        pioneers = "Cournapeau, Chen, Krizhevsky, Hinton",
        summary = "Unified Python ML APIs, Gradient Boosted Trees (XGBoost), and GPU-accelerated Convolutional Neural Networks.",
        highlights = listOf(
          "2007/2010: Scikit-learn standardizes .fit() / .predict() across algorithms.",
          "2012: AlexNet wins ImageNet by slashing vision error rate with GPUs.",
          "2014: XGBoost dominates structured tabular competitions."
        )
      ),
      MLEvolutionMilestone(
        year = "2017–Present",
        milestoneName = "Transformers, PyTorch & Modern MLOps",
        pioneers = "Vaswani et al., Open Source AI Community",
        summary = "Self-attention Transformers, flexible PyTorch dynamic graphs, automated pipelines, and production MLOps deployment.",
        highlights = listOf(
          "2017: Attention Is All You Need introduces Transformers.",
          "2020s: Multimodal foundation models alongside battle-tested tabular ML."
        )
      )
    ),
    features = listOf(
      "Data-Driven Learning" to "Extracts statistical decision boundaries directly from real observations.",
      "Continuous Improvement" to "Models improve as additional representative training data arrives.",
      "Automation of Complex Decisions" to "Handles high-dimensional inputs impossible to code with manual if-else trees.",
      "Cross-Domain Versatility" to "Applies across healthcare, finance, retail, agriculture, and cybersecurity.",
      "Scalable Inference" to "Trained models score thousands of predictions per second in production APIs."
    ),
    advantages = listOf(
      "Automates repetitive analytical and prediction tasks at massive scale.",
      "Discovers hidden patterns and non-linear interactions humans overlook.",
      "Adapts to evolving trends (fraud patterns, customer behavior) when retrained.",
      "Rich open-source Python ecosystem (Scikit-learn, Pandas, PyTorch) accelerates development."
    ),
    disadvantages = listOf(
      "Requires clean, sufficient, and unbiased training data ('garbage in, garbage out').",
      "Risk of overfitting or memorizing noise when datasets are small or unbalanced.",
      "Complex ensemble and deep models can be difficult to interpret for regulated decisions.",
      "High compute, energy, and engineering cost for large-scale training and MLOps monitoring."
    ),
    applications = listOf(
      "Healthcare & Diagnostics" to "Disease risk scoring, radiology scan detection, patient readmission alerts.",
      "Finance & Banking" to "Credit default prediction, real-time credit card fraud blocking, loan approval.",
      "E-Commerce & Media" to "Personalized product/movie recommendations, dynamic pricing, churn forecasting.",
      "Natural Language & Vision" to "Spam filtering, sentiment analysis, face unlock, autonomous lane detection."
    ),
    whyLearnMl = listOf(
      "Highest-growth engineering career track across Software, Data Science, and AI.",
      "Equips you to turn raw CSV/database records into predictive, high-value products.",
      "Strengthens core math intuition (linear algebra, probability, calculus) and clean Python skills.",
      "Forms the mandatory stepping stone before Deep Learning and Generative AI."
    ),
    pythonAndEnvSetup = listOf(
      "1. Install Python 3.10+" to "Download from python.org (check 'Add Python to PATH' on Windows) and verify with: python --version",
      "2. Create Virtual Environment" to "Isolate project dependencies using: python -m venv ml_env && source ml_env/bin/activate (or ml_env\\Scripts\\activate on Windows).",
      "3. Install Core ML Stack" to "Run: pip install numpy pandas matplotlib seaborn scikit-learn jupyter xgboost",
      "4. Launch Jupyter / VS Code" to "Run `jupyter notebook` or open VS Code with the Python + Jupyter extensions for interactive experiments."
    )
  )
}
