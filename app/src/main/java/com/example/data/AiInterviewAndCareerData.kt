package com.example.data

import com.example.model.AiCareerRoleInfo
import com.example.model.AiInterviewQuestion

object AiInterviewAndCareerData {
  val interviewQuestions: List<AiInterviewQuestion> = listOf(
    AiInterviewQuestion(
      id = "ai_iq_01", number = 1, category = "AI & ML Core",
      question = "Explain the Bias–Variance Trade-off and how to diagnose each from learning curves.",
      answer = "Bias is error from overly rigid assumptions (underfitting: both Train & Validation accuracy are low). Variance is sensitivity to small noise fluctuations in training rows (overfitting: Train accuracy hits 98% while Validation stalls at 70%). Fix High Bias by adding expressive features or model capacity; fix High Variance via more diverse training data, Regularization (L1/L2/Dropout), or simpler depth."
    ),
    AiInterviewQuestion(
      id = "ai_iq_02", number = 2, category = "AI & ML Core",
      question = "Why does L1 (Lasso) regularization force weights to exact zero while L2 (Ridge) shrinks weights smoothly?",
      answer = "The L1 penalty `|w|` has sharp diamond corners sitting cleanly along the coordinate axes where level curves of MSE loss commonly intersect first (`w_j = 0`). The circular L2 constraint (`w^2`) is smooth everywhere, shrinking small noisy coefficients toward zero without snapping them strictly off."
    ),
    AiInterviewQuestion(
      id = "ai_iq_03", number = 3, category = "AI & ML Core",
      question = "What is Data Leakage and give 3 classic real-world examples?",
      answer = "Leakage occurs when information unavailable at prediction time or holdout test statistics sneak into model training. Classic examples: (1) fitting `StandardScaler`/Imputers before `train_test_split`, (2) applying SMOTE oversampling before CV splitting, (3) feeding post-event columns (e.g., `'loan_collection_call_count'`) into loan origination approval."
    ),
    AiInterviewQuestion(
      id = "ai_iq_04", number = 4, category = "AI & ML Core",
      question = "Compare Bagging (Random Forest) vs Boosting (XGBoost / LightGBM).",
      answer = "Random Forest trains deep, low-bias trees independently in parallel on bootstrap subsets + random feature subsets and averages them to slash Variance. Gradient Boosting trains shallow, high-bias trees sequentially—each fitting the negative loss residuals of prior trees—to systematically reduce Bias while guarded by small learning rates."
    ),
    AiInterviewQuestion(
      id = "ai_iq_05", number = 5, category = "AI & ML Core",
      question = "When should you prefer Precision–Recall AUC (PR-AUC) over ROC-AUC and plain Accuracy?",
      answer = "Under severe class imbalance (like 0.1% payment fraud or rare disease detection). Plain accuracy hits 99.9% by doing nothing; ROC-AUC stays overly flattering because `False Positive Rate = FP / 999,000` stays tiny even with thousands of false customer alarms. PR-AUC focuses squarely on minority Precision vs Recall."
    ),
    AiInterviewQuestion(
      id = "ai_iq_06", number = 6, category = "Math & Probability",
      question = "Why does a 99%-accurate test for a 0.1% rare disease yield mostly false alarms on a positive test?",
      answer = "By Bayes' Theorem (`base-rate neglect`), among 100,000 citizens: ~100 truly sick produce ~99 true positives, while 1% false positives across 99,900 healthy people produce ~999 false alarms! Thus `P(Sick | +) ≈ 99 / 1098 ≈ 9%`, explaining why initial positive screenings trigger secondary confirmatory tests."
    ),
    AiInterviewQuestion(
      id = "ai_iq_07", number = 7, category = "Math & Probability",
      question = "Why must features be standardized before Principal Component Analysis (PCA), KNN, or SVM—but not Decision Trees?",
      answer = "PCA maximizes variance directions and KNN/SVM rely on Euclidean distances (`||x1 - x2||`). An unscaled column like annual income (`$0–$200,000`) numerically crushes age (`18–80`). Decision Trees split single thresholds rank-by-rank (`income <= 50k`), remaining invariant to monotonic rescaling."
    ),
    AiInterviewQuestion(
      id = "ai_iq_08", number = 8, category = "Math & Probability",
      question = "Why is Cosine Similarity often preferred over Euclidean Distance for comparing high-dimensional text/RAG embeddings?",
      answer = "A long 300-word article and a crisp 20-word summary about the same topic differ vastly in vector L2 length (`Euclidean` is huge), whereas their semantic orientation angle stays nearly aligned (`Cosine ~ 1.0`). Normalizing embeddings to unit L2 norm makes dot product, Cosine, and negative squared Euclidean rank identically."
    ),
    AiInterviewQuestion(
      id = "ai_iq_09", number = 9, category = "Math & Probability",
      question = "What is the exact gradient of Softmax + Cross-Entropy Loss with respect to logits `z`?",
      answer = "Remarkably clean: `dL / dz_i = softmax(z)_i - y_true_i` (predicted probability minus one-hot true target). Notice why subtracting `max(z)` before `exp(z)` keeps probabilities identical while protecting against floating-point overflow.",
      codeExample = """import math
logits = [1000.0, 1001.0, 999.0]
m = max(logits)
exps = [math.exp(v - m) for v in logits]
probs = [round(e / sum(exps), 4) for e in exps]
print("Stable Softmax:", probs)"""
    ),
    AiInterviewQuestion(
      id = "ai_iq_10", number = 10, category = "Deep Learning",
      question = "Why do deep networks suffer Vanishing Gradients with Sigmoid activations and how did ReLU + ResNet cure it?",
      answer = "Sigmoid's maximum derivative is only `0.25` (and near 0 in flat tails), so multiplying `0.25` across 20 layers crushes early gradients (`0.25^20 ≈ 1e-12`). ReLU preserves gradient slope `1.0` for active positive units, and ResNet identity skip connections (`y = F(x) + x`) give gradients a `+1` additive highway straight back to early layers."
    ),
    AiInterviewQuestion(
      id = "ai_iq_11", number = 11, category = "Deep Learning",
      question = "Explain Batch Normalization vs Layer Normalization (and RMSNorm in modern LLMs).",
      answer = "BatchNorm normalizes each channel across all samples in a mini-batch—thriving in CNN vision yet breaking with variable-length padded text or batch_size=1. LayerNorm normalizes across the hidden features of each single token independently; RMSNorm skips mean subtraction for ~10–15% faster Llama/Mistral GPU execution."
    ),
    AiInterviewQuestion(
      id = "ai_iq_12", number = 12, category = "Deep Learning",
      question = "How does AdamW improve upon original Adam when applying Weight Decay?",
      answer = "Original Adam coupled L2 weight decay inside the running adaptive gradient buffer `v_t`, unintentionally shrinking decay unevenly on parameters with large historical gradients. AdamW decouples weight decay cleanly directly after the adaptive step (`w -= lr * adam_step + lr * wd * w`)."
    ),
    AiInterviewQuestion(
      id = "ai_iq_13", number = 13, category = "Deep Learning",
      question = "Compare He Initialization vs Xavier (Glorot) Initialization.",
      answer = "Xavier (`Var = 1 / n_in` or `2 / (n_in + n_out)`) preserves activation variance cleanly across symmetric linear/Tanh layers. Because ReLU zeros out the negative half (~50% variance drop), He initialization doubles variance (`Var = 2 / n_in`) so deep signals neither explode nor collapse."
    ),
    AiInterviewQuestion(
      id = "ai_iq_14", number = 14, category = "NLP & Transformers",
      question = "Why does Scaled Dot-Product Attention divide `Q K^T` by `sqrt(d_k)`?",
      answer = "If `q` and `k` vectors have independent unit variance `1`, their `d_k`-element dot product variance equals `d_k`. Without dividing by `sqrt(d_k)`, large logits saturate Softmax close to 0 or 1, causing nearly zero backward attention gradients."
    ),
    AiInterviewQuestion(
      id = "ai_iq_15", number = 15, category = "NLP & Transformers",
      question = "Without Positional Encodings (Sinusoidal / RoPE), what mathematical invariance breaks Transformers on word order?",
      answer = "Self-attention compares every token pair simultaneously regardless of index—making `'Dog bites human'` and `'Human bites dog'` produce identical sets of contextual outputs (permutation equivariance) unless positional encodings inject sequential or relative RoPE order."
    ),
    AiInterviewQuestion(
      id = "ai_iq_16", number = 16, category = "NLP & Transformers",
      question = "How does KV Caching accelerate autoregressive generation, and how does GQA shrink its VRAM footprint?",
      answer = "During token `t`, previously generated tokens `1..t-1` never change their Key/Value projections—caching them turns each new decode step from `O(t^2)` full recomputation into `O(t)` attention against cached vectors. Grouped-Query Attention (GQA) shares fewer KV heads across groups of Query heads, shrinking KV-Cache VRAM 4x–8x."
    ),
    AiInterviewQuestion(
      id = "ai_iq_17", number = 17, category = "GenAI & RAG",
      question = "Walk through how LoRA fine-tunes a 7B model on a consumer GPU without touching all 7B parameters.",
      answer = "LoRA freezes pretrained `W (d x k)` completely and learns two tiny low-rank adapter matrices `A (d x r)` and `B (r x k)` with `r << d` (`r=8..32`), representing `delta_W = (alpha/r) * A @ B`. Optimizer states drop by >99% (and QLoRA loads frozen `W` in 4-bit NF4); at inference, `A @ B` can merge back into `W` with zero latency overhead."
    ),
    AiInterviewQuestion(
      id = "ai_iq_18", number = 18, category = "GenAI & RAG",
      question = "How do you diagnose and fix a RAG system returning inaccurate answers?",
      answer = "Evaluate Retrieval and Synthesis separately (e.g., Context Recall vs Answer Faithfulness): (1) If the golden fact never entered top-K retrieved chunks, improve overlapping semantic chunking, add Hybrid BM25 + Vector search (RRF) for exact part IDs, and add a Cross-Encoder Reranker. (2) If context was retrieved correctly yet ignored/altered, tighten grounding instructions, lower temperature (`0.0–0.2`), and enforce inline citations + abstention fallback."
    ),
    AiInterviewQuestion(
      id = "ai_iq_19", number = 19, category = "GenAI & RAG",
      question = "Explain Temperature, Top-K, and Top-P (Nucleus) decoding sampling.",
      answer = "Temperature `T` scales raw logits `z / T` before Softmax (`T < 1` sharpens toward deterministic facts/code; `T > 1` boosts creative variety). Top-K keeps strictly a fixed count `K` candidate tokens; Top-P dynamically trims the smallest tail outside cumulative probability mass `P` (adapting smoothly between confident singular answers and wide brainstorms)."
    ),
    AiInterviewQuestion(
      id = "ai_iq_20", number = 20, category = "GenAI & RAG",
      question = "Contrast SFT, RLHF (PPO), DPO, and GRPO in LLM post-training.",
      answer = "SFT teaches conversational formatting and domain patterns on curated demonstrations. RLHF optimizes human preference via a separate Reward Model + Actor-Critic PPO (powerful yet complex). DPO optimizes pairwise chosen/rejected preferences directly via closed-form binary loss without training a separate Reward Model. GRPO removes PPO's Value Critic cleanly for verifiable reasoning/math using group average baselines."
    ),
    AiInterviewQuestion(
      id = "ai_iq_21", number = 21, category = "Vision & Robotics",
      question = "Calculate output dimensions and parameters of a Conv2d layer, and explain why MobileNet uses Depthwise Separable Convs.",
      answer = "Spatial size = `floor((W + 2P - K)/S) + 1`; Standard Params = `(K*K*C_in + 1) * C_out`. Standard convolutions filter spatial patterns and mix all channels jointly. Splitting into Depthwise (`K*K` per single channel) + Pointwise (`1x1` across channels) cuts MACs and parameters roughly `~8–9x` for real-time edge speed.",
      codeExample = """h, c_in, c_out, k, s, p = 224, 3, 32, 3, 2, 1
out_hw = (h + 2 * p - k) // s + 1
params = (k * k * c_in + 1) * c_out
print(f"Shape: {out_hw}x{out_hw}x{c_out}, Params: {params}")"""
    ),
    AiInterviewQuestion(
      id = "ai_iq_22", number = 22, category = "Vision & Robotics",
      question = "How do Intersection over Union (IoU) and Non-Maximum Suppression (NMS) clean raw object detector predictions?",
      answer = "Detectors emit dozens of overlapping candidate boxes around one object. NMS sorts same-class detections descending by confidence, keeps the top box, and deletes overlapping duplicates whose `IoU = Area(Inter) / Area(Union)` exceeds a threshold (e.g., `0.45`)."
    ),
    AiInterviewQuestion(
      id = "ai_iq_23", number = 23, category = "Vision & Robotics",
      question = "How does SLAM eliminate accumulated wheel odometry drift indoors without GPS?",
      answer = "Wheel encoders slip slightly every meter, compounding heading errors. SLAM maintains landmark features or laser scan grids and triggers **Loop Closure** whenever revisiting a recognizable hallway—solving global Pose Graph Optimization to distribute residual drift cleanly back across history."
    ),
    AiInterviewQuestion(
      id = "ai_iq_24", number = 24, category = "AI System Design",
      question = "Walk through designing a scalable 10-million-item Recommendation or Enterprise Search feed under a 100ms SLA.",
      answer = "Use a Two-Stage Funnel: Stage 1 (Candidate Generation, ~20ms) queries fast HNSW ANN vector search + BM25/popular cohorts narrowing 10M items down to ~500 candidates. Stage 2 (Ranking & Re-ranking, ~50ms) hydrates user/item real-time attributes from a unified Feature Store (eliminating Training–Serving Skew), scores candidates with a multi-task deep ranker, applies business diversity caps, and logs clicks with position-bias adjustment."
    ),
    AiInterviewQuestion(
      id = "ai_iq_25", number = 25, category = "AI System Design",
      question = "Distinguish Shadow Deployment vs Canary Rollout vs A/B Testing for launching a new AI model.",
      answer = "Shadow Deployment mirrors live traffic asynchronously to the new model solely for silent parity/latency checks with zero user exposure. Canary routes 1–5% of live traffic carefully while monitoring crash/drift alerts. A/B Testing assigns statistically randomized user cohorts to prove causal business KPI lift (CTR, retention)."
    ),
    AiInterviewQuestion(
      id = "ai_iq_26", number = 26, category = "MLOps & Latency",
      question = "Why did Continuous Batching (vLLM PagedAttention) + Speculative Decoding boost LLM serving economics dramatically?",
      answer = "Static batching stalls fast short users waiting for the longest essay in a batch and pre-allocates huge contiguous KV VRAM chunks (~60% waste). PagedAttention swaps non-contiguous virtual KV memory blocks cleanly per step (Continuous Batching). Speculative Decoding lets a tiny fast model draft 5 tokens verified in parallel in 1 big forward pass with identical output distributions."
    ),
    AiInterviewQuestion(
      id = "ai_iq_27", number = 27, category = "MLOps & Latency",
      question = "Contrast Data Drift vs Concept Drift in live model monitoring.",
      answer = "Data Drift changes the input distribution `P(X)` (e.g., inflation doubles loan requests; tracked immediately via PSI before labels arrive). Concept Drift changes the underlying mapping `P(y | X)` (e.g., novel scam techniques or shifted post-pandemic consumer behavior), detectable once delayed outcomes arrive."
    ),
    AiInterviewQuestion(
      id = "ai_iq_28", number = 28, category = "Ethics & Security",
      question = "How does Indirect Prompt Injection differ from classic Jailbreaks, and how do you secure tool-calling AI agents?",
      answer = "Indirect Injection smuggles hidden directives inside external webpages, emails, or RAG PDFs processed by an agent. Because LLMs mix instruction tokens and retrieved context in one window, never rely on prompt rules alone: enforce deterministic least-privilege tool allowlists, parameterized read-only DB schemas, secret scanning, and explicit human UI approval before writes/emails."
    ),
    AiInterviewQuestion(
      id = "ai_iq_29", number = 29, category = "Ethics & Security",
      question = "Contrast Demographic Parity vs Equal Opportunity, and explain SHAP's Efficiency guarantee.",
      answer = "Demographic Parity demands equal overall approval rates `P(pred=1)` across groups; Equal Opportunity demands equal True Positive Rates among truly qualified applicants (`TPR_A = TPR_B`). Game-theoretic SHAP allocates additive credit summing identically to instance score deviation (`base + sum(phi_i) == f(x)`), with TreeSHAP running exact in polynomial time."
    ),
    AiInterviewQuestion(
      id = "ai_iq_30", number = 30, category = "Ethics & Security",
      question = "Why can't Federated Learning (FedAvg) rely on raw gradients alone without Secure Aggregation and Differential Privacy?",
      answer = "Even though raw user images/texts never leave client devices under FedAvg, gradient-inversion attacks can reconstruct crisp patient portraits or typed passwords directly from uploaded per-batch weight deltas. Secure Aggregation masks individual contributions centrally while DP clips and adds noise to prevent single-record memorization."
    )
  )

  val careerRoles: List<AiCareerRoleInfo> = listOf(
    AiCareerRoleInfo(
      title = "Applied AI / GenAI Engineer",
      focusArea = "Production LLM Apps, Hybrid RAG, Tool Agents, Eval Harnesses & Low-Latency APIs",
      coreSkills = listOf("Python", "Hybrid RAG & Vector DBs", "Structured Evals", "Prompt/Safety Guardrails", "FastAPI / Async I/O", "Fine-Tuning LoRA"),
      roadmapStage = "Build cited RAG QA, safety firewalls & latency-budgeted APIs"
    ),
    AiCareerRoleInfo(
      title = "Machine Learning Engineer (MLE)",
      focusArea = "End-to-End Predictive Systems, Feature Engineering, Ranking, Deep Learning & Scalable Serving",
      coreSkills = listOf("Python & DSA", "Scikit-learn / XGBoost", "PyTorch", "Feature Stores", "SQL", "System Design & Shadow/Canary Ops"),
      roadmapStage = "Master tabular pipelines + PyTorch backbones + production SLAs"
    ),
    AiCareerRoleInfo(
      title = "Data Scientist",
      focusArea = "Statistical Modeling, A/B Experimentation, Causal Inference, EDA & Business KPI Strategy",
      coreSkills = listOf("SQL Window Joins", "Probability & Hypothesis Testing", "Pandas / Visualization", "SHAP Explainability", "Metric Design"),
      roadmapStage = "Pair Bayesian/statistical rigor with clean business storytelling"
    ),
    AiCareerRoleInfo(
      title = "MLOps & AI Infrastructure Engineer",
      focusArea = "Distributed GPU Training, Quantized Model Serving (vLLM/ONNX), CI/CD & Drift Telemetry",
      coreSkills = listOf("Docker & Kubernetes", "vLLM / TensorRT / ONNX", "Model Registries (MLflow)", "PSI Drift Monitors", "INT4/FP8 Roofline Ops"),
      roadmapStage = "Optimize GPU throughput, quantization & automated retraining loops"
    ),
    AiCareerRoleInfo(
      title = "Computer Vision & Edge AI Engineer",
      focusArea = "Real-Time Detection, Segmentation, OCR, SLAM Perception & On-Device Mobile NPU Deployment",
      coreSkills = listOf("OpenCV & Geometry", "PyTorch Vision (YOLO/SAM/ViT)", "ONNX / LiteRT (TFLite)", "Kotlin / C++", "Sensor Fusion"),
      roadmapStage = "Deploy quantized real-time vision pipelines smoothly on mobile/edge"
    ),
    AiCareerRoleInfo(
      title = "AI Research Scientist",
      focusArea = "Novel Architectures, Post-Training Alignment, Multimodal World Models & Peer-Reviewed Benchmarks",
      coreSkills = listOf("Linear Algebra & Matrix Calculus", "Custom PyTorch/Triton Kernels", "RL / Diffusion / Reasoning", "Abalation Discipline"),
      roadmapStage = "Reproduce foundational papers from scratch & publish reproducible evaluations"
    )
  )

  val developerSkills: List<Pair<String, List<String>>> = listOf(
    "1. Programming & Core SWE" to listOf("Clean Python (OOP, Iterators, Typing)", "Data Structures (`heapq`, Graphs, HashMaps)", "Git, Unit Tests (`pytest`) & Clean Modularity"),
    "2. Math, Stats & Data" to listOf("Linear Algebra (Dots, Cosine, Projections)", "Bayes Probability & Distributions", "SQL Window Functions, Pandas & Leak-Free Scaling"),
    "3. Modeling & Deep Learning" to listOf("Scikit-learn, XGBoost & Confusion Metrics", "PyTorch Autograd, CNNs, Attention & LoRA", "XAI (SHAP, Permutation Importance, Fairness Audits)"),
    "4. GenAI, Vision & Production" to listOf("Hybrid RRF RAG, Citations & Grounded Refusals", "ONNX / INT4 Quantization, vLLM Roofline & Guardrails", "Docker, APIs & Drift Monitoring (PSI / Eval Suites)")
  )

  val learningRoadmapStages: List<Pair<String, String>> = listOf(
    "Months 1–1.5 (Sprints 1–3) • Python, Math & Data Hygiene" to "Master Python syntax, OOP, vectors/matrices, Bayes probability, SQL, NumPy, Pandas EDA, and leak-free preprocessing.",
    "Months 1.5–3 (Sprints 4–6) • Classical ML & Explainability" to "Build Ridge, Logistic Risk, XGBoost, K-Means, PCA, Confusion Matrices, PR-AUC, and TreeSHAP portfolios cleanly.",
    "Months 3–4.5 (Sprints 7–9) • Deep Learning, NLP, RAG & Vision" to "Code neural nets & backprop, CNNs/YOLO/IoU, Transformers, LoRA, Hybrid RRF RAG QA, and OCR CTC pipelines.",
    "Months 4.5–6 (Sprints 10–12) • Edge Deploy, Safety & Interviews" to "Quantize models (INT8/ONNX), wire safety firewalls, publish 3 clean GitHub capstones with ablations, and drill Coding + System Design!"
  )
}
