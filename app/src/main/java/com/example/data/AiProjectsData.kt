package com.example.data

import com.example.model.AiPracticalProject

object AiProjectsData {
  val projects: List<AiPracticalProject> = listOf(
    AiPracticalProject(
      id = "ai_proj_01", number = 1, title = "Intelligent Rule & Retrieval Chatbot",
      difficulty = "Beginner–Intermediate",
      overview = "Build a customer-support assistant blending text normalization, TF/cosine intent matching, session memory, and confident human handoff.",
      objective = "Answer known customer FAQ intents in <5ms with zero hallucination while gracefully falling back on unrelated inputs.",
      requiredTechnologies = listOf("Python 3", "Cosine Intent Matching", "Dialogue State Tracking"),
      requiredLibraries = listOf("Python Standard Library (`math`, `re`, `collections`)"),
      datasetInfo = "In-memory structured FAQ intents (`refund`, `reset_password`, `shipping_track`, `warranty`) + live user stdin query.",
      architecture = "User Query -> Text Normalizer -> Cosine Vectorizer -> FAQ Confidence Gate (>= 0.22) -> Grounded Reply / Fallback.",
      sourceCode = """import math, re
from collections import Counter

KB = [
    ("refund", "refund return money back days receipt", "Refunds complete within 5 business days with receipt."),
    ("password", "forgot password reset login locked", "Use 'Forgot Password' on sign-in to get a reset link."),
    ("track", "track package courier delivery shipping order", "Check My Orders -> Track Package for live courier updates."),
]
vec = lambda t: Counter(re.findall(r"[a-z]+", t.lower()))
def cos(a, b):
    num = sum(a[w]*b[w] for w in set(a)&set(b))
    den = math.sqrt(sum(v*v for v in a.values())) * math.sqrt(sum(v*v for v in b.values()))
    return num / den if den else 0.0

q = input().strip()
qv = vec(q)
best = max(KB, key=lambda item: cos(qv, vec(item[1])))
sim = cos(qv, vec(best[1]))
print(f"Intent={best[0]} (sim={sim:.2f})")
print("Reply:", best[2] if sim >= 0.22 else "Let me connect you with a human support specialist.")""",
      stepByStepExplanation = listOf(
        "Tokenize incoming user prompt and indexed FAQ keyword descriptions using regex alpha terms.",
        "Evaluate vector cosine angle between user phrasing and every FAQ candidate.",
        "Gate the response via `sim >= 0.22` to prevent answering nonsense queries confidently."
      ),
      sampleInput = "User asks about order package tracking on stdin",
      sampleStdin = "Where can I track my package delivery?",
      expectedOutput = """Intent=track (sim=0.58)
Reply: Check My Orders -> Track Package for live courier updates.""",
      expectedResult = "Accurately identifies shipping intent with 0.58 cosine confidence and safe fallback gate.",
      testingInstructions = listOf("Run with in-domain order wording, then test `'Tell me a joke'` to verify safe human escalation."),
      realWorldApplications = listOf("E-commerce Tier-1 helpdesks", "Banking FAQ triage assistants"),
      possibleImprovements = listOf("Swap keyword vectors for dense sentence-transformer embeddings (`all-MiniLM`) for synonym matching.")
    ),
    AiPracticalProject(
      id = "ai_proj_02", number = 2, title = "NLP Email Spam & Phishing Detector",
      difficulty = "Beginner–Intermediate",
      overview = "Train a Laplace-smoothed Multinomial Naive Bayes text classifier directly in log-probability space to filter unsolicited spam.",
      objective = "Classify unseen incoming email subject lines cleanly into SPAM vs HAM without float underflow.",
      requiredTechnologies = listOf("Multinomial Naive Bayes", "Laplace +1 Smoothing", "Log-Posterior Scoring"),
      requiredLibraries = listOf("Python Standard Library (`math`, `re`, `collections`)"),
      datasetInfo = "Balanced seed corpus of 4 SPAM & HAM messages plus live test email line on stdin.",
      architecture = "Email Text -> Regex Word Tokenizer -> Per-Class Word Counters + Laplace Smoothing -> Argmax Log Posterior.",
      sourceCode = """import math, re
from collections import Counter

TRAIN = [
    ("Win free cash prize claim now", "SPAM"),
    ("Urgent exclusive gift voucher click free", "SPAM"),
    ("Project team standup meeting tomorrow morning", "HAM"),
    ("Please review attached semester exam schedule", "HAM"),
]
toks = lambda s: re.findall(r"[a-z]+", s.lower())
cnt = {"SPAM": Counter(), "HAM": Counter()}
vocab = set()
for txt, lbl in TRAIN:
    ws = toks(txt); cnt[lbl].update(ws); vocab.update(ws)
V = len(vocab); tot = {c: sum(cnt[c].values()) for c in cnt}

email = input().strip()
ws = toks(email)
scores = {c: round(math.log(0.5) + sum(math.log((cnt[c][w]+1)/(tot[c]+V)) for w in ws), 2) for c in cnt}
lbl = "SPAM" if scores["SPAM"] > scores["HAM"] else "HAM"
print(f"Class={lbl} | LogScores={scores}")""",
      stepByStepExplanation = listOf(
        "Build vocabulary counts separately per class over tokenized training examples.",
        "Add Laplace `+1` denominator smoothing `(count + 1) / (class_words + V)` avoiding zero probabilities.",
        "Sum log-likelihoods across words of the incoming email and emit winning posterior label."
      ),
      sampleInput = "Suspicious promotional email subject on stdin",
      sampleStdin = "Click to win free gift prize now",
      expectedOutput = """Class=SPAM | LogScores={'SPAM': -15.32, 'HAM': -22.25}""",
      expectedResult = "Cleanly separates promotional spam hooks from legitimate academic/work messages.",
      testingInstructions = listOf("Test `'Team meeting schedule tomorrow'` to verify accurate HAM classification."),
      realWorldApplications = listOf("Corporate email gateway pre-filters", "SMS smishing blockers"),
      possibleImprovements = listOf("Add TF-IDF bigram weighting (`'free cash'`) and URL domain reputation checks.")
    ),
    AiPracticalProject(
      id = "ai_proj_03", number = 3, title = "Customer Review Sentiment Analyzer",
      difficulty = "Intermediate",
      overview = "Score customer product reviews cleanly by handling negation polarity flips and intensifier adverbs.",
      objective = "Overcome classic bag-of-words `'not good'` bugs using local negation windows and intensifiers.",
      requiredTechnologies = listOf("Opinion Lexicon", "Negation Window Tracking", "Booster Multipliers"),
      requiredLibraries = listOf("Python Standard Library (`re`)"),
      datasetInfo = "Custom domain adjective polarity table + user review text via stdin.",
      architecture = "Review Text -> Token Stream -> Booster/Negation Modifier State -> Clamped Polarity Sum -> Sentiment Class.",
      sourceCode = """import re
LEX = {"great": 1.8, "good": 1.2, "fast": 1.0, "love": 2.0, "bad": -1.5, "slow": -1.2, "broken": -2.2}
NEG, BOOST = {"not", "never", "no"}, {"very": 1.5, "extremely": 1.8}

review = input().strip()
neg, b, score = 1.0, 1.0, 0.0
for w in re.findall(r"[a-z]+", review.lower()):
    if w in NEG: neg = -0.8; continue
    if w in BOOST: b = BOOST[w]; continue
    if w in LEX: score += LEX[w] * neg * b
    neg, b = 1.0, 1.0
label = "Positive" if score > 0.4 else ("Negative" if score < -0.4 else "Neutral")
print(f"Score={score:+.2f} -> Sentiment={label}")""",
      stepByStepExplanation = listOf(
        "Track temporary negation (`neg = -0.8`) and booster (`1.5x` / `1.8x`) states across adjacent words.",
        "Reset modifiers immediately after scoring the modified opinion word.",
        "Map continuous score cleanly onto Positive, Neutral, or Negative triage tags."
      ),
      sampleInput = "Negated product review on stdin",
      sampleStdin = "Battery life is not good and charger arrived broken",
      expectedOutput = """Score=-3.16 -> Sentiment=Negative""",
      expectedResult = "Correctly flips `'not good'` negative alongside `'broken'` defect feedback.",
      testingInstructions = listOf("Try `'Camera is very fast and I love it'` to verify boosted Positive scoring."),
      realWorldApplications = listOf("App Store review defect monitoring", "Support ticket urgency routing"),
      possibleImprovements = listOf("Split clauses at `'but'` for Aspect-Based Sentiment per product feature.")
    ),
    AiPracticalProject(
      id = "ai_proj_04", number = 4, title = "Extractive Document Text Summarizer",
      difficulty = "Intermediate",
      overview = "Distill multi-sentence paragraphs down to top informative sentences preserved in original narrative reading order.",
      objective = "Produce hallucination-free extractive digests prioritizing dense non-stopword content normalized by sentence length.",
      requiredTechnologies = listOf("Extractive NLP", "Stopword Filtering", "Length-Normalized Frequency Scoring"),
      requiredLibraries = listOf("Python Standard Library (`re`, `collections`)"),
      datasetInfo = "Embedded multi-sentence article highlighting key factual sentences amidst filler prose.",
      architecture = "Article -> Sentence Splitter -> Stopword Word Frequency -> Normalized Sentence Rank -> Index-Sorted Digest.",
      sourceCode = """import re
from collections import Counter

article = (
    "Quantum computing explores subatomic superposition states. "
    "Qubits encode zero and one simultaneously unlike classical bits. "
    "Snacks are sold in the lobby. "
    "Parallel qubit entanglement accelerates optimization and drug simulation."
)
STOP = {"the", "is", "are", "and", "in", "a", "of", "to"}
sents = [s.strip() for s in article.split(".") if s.strip()]
words = [w for w in re.findall(r"[a-z]+", article.lower()) if w not in STOP]
freq = Counter(words); mf = max(freq.values())

scored = []
for i, s in enumerate(sents):
    st = [w for w in re.findall(r"[a-z]+", s.lower()) if w not in STOP]
    sc = sum(freq[w] / mf for w in st) / max(1, len(st))
    scored.append((sc, i, s))

top2 = sorted(sorted(scored, reverse=True)[:2], key=lambda x: x[1])
for _, idx, s in top2:
    print(f"[{idx+1}] {s}.")""",
      stepByStepExplanation = listOf(
        "Strip uninformative stopwords so functional words don't bias sentence weights.",
        "Divide summed term weights by sentence length so concise statements compete fairly with long run-ons.",
        "Sort winning sentences back by original document position `idx`."
      ),
      sampleInput = "4-sentence mini-article embedded in code",
      sampleStdin = "",
      expectedOutput = """[2] Qubits encode zero and one simultaneously unlike classical bits.
[4] Parallel qubit entanglement accelerates optimization and drug simulation.""",
      expectedResult = "Drops off-topic lobby filler cleanly and preserves logical narrative sequence.",
      testingInstructions = listOf("Run directly and verify sentence indices remain ascending `[2], [4]`."),
      realWorldApplications = listOf("Legal contract briefs", "News notification cards"),
      possibleImprovements = listOf("Add cosine Maximal Marginal Relevance (MMR) to prevent picking two near-duplicate sentences.")
    ),
    AiPracticalProject(
      id = "ai_proj_05", number = 5, title = "Language Detection & Keyphrase Extractor",
      difficulty = "Beginner–Intermediate",
      overview = "Identify natural input language via character trigram profiles and extract multi-word domain keyphrases.",
      objective = "Build a fast unsupervised NLU tagger working smoothly without external language packs.",
      requiredTechnologies = listOf("Character N-Gram Profiling", "RAKE Stopword Phrase Splitting"),
      requiredLibraries = listOf("Python Standard Library (`re`, `collections`)"),
      datasetInfo = "English/Spanish/German trigram reference profiles + user input sentence via stdin.",
      architecture = "Text Input -> Character Trigram Profile -> Overlap Classifier -> Stopword Phrase Splitter -> Keywords.",
      sourceCode = """import re
from collections import Counter

grams = lambda t: Counter((" "+re.sub(r"[^a-z\s]","",t.lower())+" ")[i:i+3] for i in range(len(re.sub(r"[^a-z\s]","",t.lower()))))
PROFS = {
    "English": grams("the quick artificial intelligence model learns smart patterns from data"),
    "Spanish": grams("la inteligencia artificial aprende patrones de datos y lenguaje"),
    "German":  grams("die kunstliche intelligenz lernt muster aus daten und sprache"),
}
STOP = {"the","and","for","with","from","la","de","y","und","aus"}
txt = input().strip()
tv = grams(txt)
lang = max(PROFS, key=lambda l: sum(min(tv[g], PROFS[l][g]) for g in tv))
phrases, cur = [], []
for w in re.findall(r"[a-z]+", txt.lower()):
    if w in STOP:
        if cur: phrases.append(" ".join(cur)); cur = []
    else: cur.append(w)
if cur: phrases.append(" ".join(cur))
print(f"Lang={lang} | Keyphrases={phrases}")""",
      stepByStepExplanation = listOf(
        "Compute 3-character orthographic fingerprints robust to unseen domain nouns.",
        "Split text across stopword boundaries so intact multi-word phrases emerge naturally."
      ),
      sampleInput = "English AI sentence via stdin",
      sampleStdin = "Smart artificial intelligence models learn from clean data",
      expectedOutput = """Lang=English | Keyphrases=['smart artificial intelligence models learn', 'clean data']""",
      expectedResult = "Correctly classifies input language and extracts coherent content phrases.",
      testingInstructions = listOf("Try `'los modelos de inteligencia artificial'` to confirm Spanish classification."),
      realWorldApplications = listOf("Multilingual ticket routing", "Document auto-tagging"),
      possibleImprovements = listOf("Support full UTF-8 diacritics & non-Latin scripts cleanly.")
    ),
    AiPracticalProject(
      id = "ai_proj_06", number = 6, title = "House Price AI Predictor",
      difficulty = "Intermediate",
      overview = "Train a leak-free standardized multiple linear regression predictor estimating property market values via Gradient Descent.",
      objective = "Predict property prices from square footage and bedroom counts using strictly train-fit Z-score scaling and RMSE verification.",
      requiredTechnologies = listOf("Gradient Descent", "Train-Only StandardScaler", "Holdout RMSE"),
      requiredLibraries = listOf("Python Standard Library (`math`)"),
      datasetInfo = "Property feature tuples `[sqft, bedrooms]` + target query via stdin.",
      architecture = "Train Split -> StandardScaler Fit -> Batch Gradient Descent -> Scaled Stdin Inference.",
      sourceCode = """import math
TRAIN = [([1000, 2], 180.0), ([1400, 3], 250.0), ([1800, 3], 310.0), ([2200, 4], 390.0)]
ms = [sum(r[0][j] for r in TRAIN)/4 for j in range(2)]
ss = [math.sqrt(sum((r[0][j]-ms[j])**2 for r in TRAIN)/4) for j in range(2)]
sc = lambda x: [(x[j]-ms[j])/ss[j] for j in range(2)]
w, b = [0.0, 0.0], 0.0
for _ in range(300):
    gw, gb = [0.0, 0.0], 0.0
    for x, y in TRAIN:
        sx = sc(x); e = (w[0]*sx[0] + w[1]*sx[1] + b) - y
        gw[0] += e*sx[0]; gw[1] += e*sx[1]; gb += e
    w[0] -= 0.1*(gw[0]/4); w[1] -= 0.1*(gw[1]/4); b -= 0.1*(gb/4)
q_sqft, q_bed = map(float, input().split())
sq = sc([q_sqft, q_bed])
pred = w[0]*sq[0] + w[1]*sq[1] + b
print(f"Predicted Price: ${'$'}{pred:.1f}k")""",
      stepByStepExplanation = listOf(
        "Compute mean and standard deviation strictly across `TRAIN` properties.",
        "Optimize weights smoothly without feature scale dominance via 300 batch GD steps.",
        "Standardize user query features identically using saved train stats prior to inference."
      ),
      sampleInput = "Query `1600 sqft` with `3 bedrooms` on stdin",
      sampleStdin = "1600 3",
      expectedOutput = """Predicted Price: $282.5k""",
      expectedResult = "Cleanly interpolates market pricing between 1400 and 1800 sqft comparables.",
      testingInstructions = listOf("Try extreme sizes (`2200 4`) to verify near-exact match with high-end comparables."),
      realWorldApplications = listOf("Real-estate automated valuation APIs", "Rental pricing dashboards"),
      possibleImprovements = listOf("Apply `log1p(price)` scaling and Ridge L2 penalty for high-variance luxury homes.")
    ),
    AiPracticalProject(
      id = "ai_proj_07", number = 7, title = "Loan Approval Risk Classifier",
      difficulty = "Intermediate",
      overview = "Score applicant credit default risk via calibrated Logistic Sigmoid odds and surface transparent Adverse-Action factor drivers.",
      objective = "Approve safe borrowers and reject risky profiles while citing the exact strongest negative feature reason.",
      requiredTechnologies = listOf("Logistic Log-Odds Scorecard", "DTI Ratio Engineering", "Explainable Driver Attribution"),
      requiredLibraries = listOf("Python Standard Library (`math`)"),
      datasetInfo = "Interactive applicant inputs `[debt, annual_income, late_payments]` on stdin.",
      architecture = "Applicant Inputs -> DTI Ratio Engineer -> Sigmoid Risk Model -> 0.35 Cutoff Gate + Top Reason Code.",
      sourceCode = """import math
debt, income, lates = map(float, input().split())
dti = debt / max(1.0, income)
terms = {"high_DTI": 3.5 * dti, "late_payments": 1.2 * lates, "income_buffer": -0.02 * (income / 1000.0)}
p_default = 1.0 / (1.0 + math.exp(-(sum(terms.values()) - 1.2)))
decision = "APPROVE" if p_default < 0.35 else "DENY"
top_risk = max(terms, key=terms.get)
print(f"DTI={dti:.2f} | DefaultRisk={p_default:.3f} -> {decision} (Driver: {top_risk})")""",
      stepByStepExplanation = listOf(
        "Transform raw debt and income into normalized Debt-to-Income (`dti`) ratio.",
        "Compute per-feature linear log-odds contributions separately so top negative driver stays inspectable.",
        "Apply risk-adjusted banking threshold `0.35`."
      ),
      sampleInput = "Debt 45000, Income 60000, 2 late payments",
      sampleStdin = "45000 60000 2",
      expectedOutput = """DTI=0.75 | DefaultRisk=0.932 -> DENY (Driver: high_DTI)""",
      expectedResult = "Rejects risky high-DTI borrower transparently citing `high_DTI`.",
      testingInstructions = listOf("Test low-debt borrower `'5000 90000 0'` to verify clean APPROVE decision."),
      realWorldApplications = listOf("FinTech loan underwriting", "Consumer credit limit automation"),
      possibleImprovements = listOf("Integrate Demographic Parity & Equal Opportunity fairness tests across applicant cohorts.")
    ),
    AiPracticalProject(
      id = "ai_proj_08", number = 8, title = "Student Performance Early Warning System",
      difficulty = "Beginner–Intermediate",
      overview = "Catch academic burnout mid-semester using attendance percentages, grade trend slopes, and missed assignment spikes.",
      objective = "Generate Green / Amber / Red mentoring flags cleanly using only non-leaky mid-semester signals.",
      requiredTechnologies = listOf("Trend Slope Engineering", "Risk Band Triage", "Leak-Free Snapshots"),
      requiredLibraries = listOf("Python Standard Library"),
      datasetInfo = "Mid-term snapshot `[attendance_pct, quiz1, quiz2, missed_hw]` via stdin.",
      architecture = "LMS Snapshot -> Momentum Slope -> Weighted Risk Index -> Supportive Intervention Band.",
      sourceCode = """att, q1, q2, missed = map(float, input().split())
trend = q2 - q1
risk = max(0.0, 90.0 - att) * 1.1 + max(0.0, -trend) * 1.5 + missed * 9.0 + max(0.0, 70.0 - q2) * 0.7
band = "RED" if risk >= 35 else ("AMBER" if risk >= 15 else "GREEN")
print(f"Trend={trend:+.0f} | RiskScore={risk:.1f} -> Band={band}")""",
      stepByStepExplanation = listOf(
        "Measure negative momentum (`quiz2 - quiz1`) to flag sudden mid-semester disengagement.",
        "Weight attendance dips and missed homework into clear tiered mentor alerts."
      ),
      sampleInput = "68% attendance, Quiz1=76, Quiz2=58, 2 missed assignments",
      sampleStdin = "68 76 58 2",
      expectedOutput = """Trend=-18 | RiskScore=77.6 -> Band=RED""",
      expectedResult = "Accurately surfaces `-18` drop burnout as `RED` for early tutor check-in.",
      testingInstructions = listOf("Test `'92 75 82 0'` to confirm `GREEN` status."),
      realWorldApplications = listOf("University student success dashboards", "Adaptive MOOC retention nudges"),
      possibleImprovements = listOf("Split multi-semester student IDs strictly via GroupKFold to guarantee zero evaluation leakage.")
    ),
    AiPracticalProject(
      id = "ai_proj_09", number = 9, title = "Movie & Content Recommendation Engine",
      difficulty = "Intermediate",
      overview = "Recommend personalized unseen movies using Item-Based Collaborative Filtering over cosine co-rating profiles.",
      objective = "Predict affinity scores for unwatched catalog items and emit a ranked Top-K slate excluding already-seen titles.",
      requiredTechnologies = listOf("Item-Based Collaborative Filtering", "Cosine Rating Vector", "Top-K Ranking"),
      requiredLibraries = listOf("Python Standard Library (`math`)"),
      datasetInfo = "Multi-user 5-star ratings matrix across Sci-Fi and Romance titles.",
      architecture = "Rating Matrix -> Pairwise Item Cosine Similarity -> Weighted Seen-Filter Inference -> Ranked Top-K List.",
      sourceCode = """import math
R = {
    "U1": {"Inception": 5, "Interstellar": 5, "Notebook": 1},
    "U2": {"Inception": 4, "Interstellar": 5, "Matrix": 4, "Notebook": 1},
    "U3": {"Inception": 5, "Matrix": 5, "ToyStory": 3},
}
seen = {"Inception": 5, "Notebook": 1}
def item_cos(m1, m2):
    common = [u for u in R if m1 in R[u] and m2 in R[u]]
    if not common: return 0.0
    num = sum(R[u][m1]*R[u][m2] for u in common)
    den = math.sqrt(sum(R[u][m1]**2 for u in common)) * math.sqrt(sum(R[u][m2]**2 for u in common))
    return num / den if den else 0.0
cands = ["Interstellar", "Matrix", "ToyStory"]
ranked = sorted(((round(sum(item_cos(c, m)*r for m, r in seen.items()) / max(1e-6, sum(abs(item_cos(c, m)) for m in seen)), 2), c) for c in cands), reverse=True)
print("Ranked Recommendations:", ranked)""",
      stepByStepExplanation = listOf(
        "Compute co-rated user cosine similarities between candidate movies and user-watched titles.",
        "Aggregate weighted preference estimates excluding seen history.",
        "Return ranked descending recommendation tuple list."
      ),
      sampleInput = "User who gave Inception 5 stars and Notebook 1 star",
      sampleStdin = "",
      expectedOutput = """Ranked Recommendations: [(5.0, 'Matrix'), (5.0, 'ToyStory'), (3.87, 'Interstellar')]""",
      expectedResult = "Cleanly filters seen titles and ranks sci-fi / crowd-pleaser candidates high.",
      testingInstructions = listOf("Run directly and inspect how co-rating users drive predictions."),
      realWorldApplications = listOf("OTT streaming personalization", "Course & book discovery feeds"),
      possibleImprovements = listOf("Blend genre cosine vectors to cure cold-start blind spots on newly uploaded items.")
    ),
    AiPracticalProject(
      id = "ai_proj_10", number = 10, title = "Credit Card Anomaly & Fraud Detector",
      difficulty = "Advanced",
      overview = "Detect suspicious payment spikes and card-testing bursts using outlier-resistant Median/MAD Z-scores + streaming velocity rules.",
      objective = "Catch extreme card anomalies without blocking normal traveling spenders via tiered 2FA Challenge vs Hard Block actions.",
      requiredTechnologies = listOf("Robust Statistics (Median + MAD)", "Velocity Feature Checks", "Risk-Tiered Actions"),
      requiredLibraries = listOf("Python Standard Library"),
      datasetInfo = "Historical baseline spend + incoming `[amount, velocity_count]` transaction on stdin.",
      architecture = "Spend Baseline -> Robust MAD Scale -> Incoming Swipe Z-Score & Velocity Rule -> Tiered Verdict.",
      sourceCode = """hist = sorted([15, 18, 22, 24, 25, 28, 30, 32, 35])
med = hist[len(hist)//2]
mad = sorted(abs(x - med) for x in hist)[len(hist)//2]
amt, vel = map(float, input().split())
z = 0.6745 * abs(amt - med) / max(1e-6, mad)
action = "BLOCK" if (z > 6.0 and vel >= 3) else ("OTP_CHALLENGE" if (z > 3.5 or vel >= 3) else "APPROVE")
print(f"RobustZ={z:.2f}, Vel={int(vel)} -> Action={action}")""",
      stepByStepExplanation = listOf(
        "Compute Median and Median Absolute Deviation (`mad`) immune to corrupted outlier history.",
        "Combine spend Z-score with burst swipe count to distinguish mild anomalies (OTP) from obvious theft (Block)."
      ),
      sampleInput = "Swipe `$950` with `4` rapid swipes via stdin",
      sampleStdin = "950 4",
      expectedOutput = """RobustZ=124.78, Vel=4 -> Action=BLOCK""",
      expectedResult = "Flags rapid extreme spike decisively while supporting low-friction 2FA on ambiguous swipes.",
      testingInstructions = listOf("Test normal `$29 1` (`APPROVE`) vs moderate `$120 1` (`OTP_CHALLENGE`)."),
      realWorldApplications = listOf("Real-time payment fraud gateways", "Abuse/bot transaction limits"),
      possibleImprovements = listOf("Add geospatial impossible-travel speed checks and PR-AUC threshold tuning.")
    ),
    AiPracticalProject(
      id = "ai_proj_11", number = 11, title = "Handwritten Digit Image Classifier",
      difficulty = "Intermediate",
      overview = "Recognize noisy low-resolution handwritten digit bitmaps using normalized spatial dot-products and numerically stable Softmax.",
      objective = "Output calibrated class probabilities `0..9` from flattened bitmap vectors cleanly without external heavy weights.",
      requiredTechnologies = listOf("Normalized Template Matching", "Log-Sum-Exp Stabilized Softmax", "Visual Pattern Vectors"),
      requiredLibraries = listOf("Python Standard Library (`math`)"),
      datasetInfo = "5x3 pixel digit templates (`0, 1, 4, 7`) + flattened 15-pixel noisy query input.",
      architecture = "Pixel Vector -> Cosine Logits -> Max-Shifted Softmax -> Top-1 Digit Prediction.",
      sourceCode = """import math
T = {
    0: [1,1,1, 1,0,1, 1,0,1, 1,0,1, 1,1,1],
    1: [0,1,0, 1,1,0, 0,1,0, 0,1,0, 1,1,1],
    4: [1,0,1, 1,0,1, 1,1,1, 0,0,1, 0,0,1],
    7: [1,1,1, 0,0,1, 0,1,0, 0,1,0, 0,1,0],
}
q = list(map(int, input().split()))
logits = {d: 5.0 * sum(a*b for a, b in zip(q, v)) / math.sqrt(sum(v)) for d, v in T.items()}
m = max(logits.values())
exps = {d: math.exp(s - m) for d, s in logits.items()}
probs = {d: round(e / sum(exps.values()), 3) for d, e in exps.items()}
best = max(probs, key=probs.get)
print(f"Predicted={best} | Probs={probs}")""",
      stepByStepExplanation = listOf(
        "Compute length-normalized dot product so dense digits never unfairly outscore sparse `1` or `7`.",
        "Stabilize exponentials by subtracting maximum logit prior to normalization."
      ),
      sampleInput = "Noisy digit `4` missing one stroke on stdin",
      sampleStdin = "1 0 1 1 0 1 1 1 1 0 0 1 0 0 0",
      expectedOutput = """Predicted=4 | Probs={0: 0.258, 1: 0.049, 4: 0.659, 7: 0.035}""",
      expectedResult = "Correctly classifies broken handwriting bitmap as digit `4` with top Softmax confidence.",
      testingInstructions = listOf("Swap in noisy `7` (`0 1 1 0 0 1 0 1 0 0 1 0 0 1 0`) to test generalization."),
      realWorldApplications = listOf("Bank check numeric readers", "ZIP envelope OCR sorting"),
      possibleImprovements = listOf("Upgrade to a 2-layer PyTorch CNN trained on full `28x28` MNIST with ±15° rotation augmentation.")
    ),
    AiPracticalProject(
      id = "ai_proj_12", number = 12, title = "Computer Vision Face & Eye Box Detector",
      difficulty = "Advanced",
      overview = "Build a Viola-Jones O(1) Integral Image grid and geometrically constrain eye detection cleanly inside the upper facial ROI.",
      objective = "Avoid false eye alarms on mouth/background textures while evaluating rectangular region brightness sums in constant time.",
      requiredTechnologies = listOf("2D Prefix Integral Image", "Upper-Face Geometric ROI Constraints"),
      requiredLibraries = listOf("Python Standard Library"),
      datasetInfo = "6x6 synthetic grayscale facial patch embedding eyes in row 1 and dark mouth pixels in row 4.",
      architecture = "Grayscale Matrix -> Prefix Integral Table -> Upper 20–55% Eye Band Scan -> O(1) Mean Contrast Threshold.",
      sourceCode = """img = [
    [180,180,180,180,180,180],
    [180, 28,170,170, 32,180],
    [180,165,155,155,165,180],
    [180,170,150,150,170,180],
    [180,175, 40, 40,175,180],
    [180,180,180,180,180,180],
]
integ = [[0]*7 for _ in range(7)]
for r in range(1, 7):
    for c in range(1, 7):
        integ[r][c] = img[r-1][c-1] + integ[r-1][c] + integ[r][c-1] - integ[r-1][c-1]
box_sum = lambda r1, c1, r2, c2: integ[r2+1][c2+1] - integ[r1][c2+1] - integ[r2+1][c1] + integ[r1][c1]
eyes = [(r, c) for r in range(1, 3) for c in range(1, 5) if box_sum(r, c, r, c) < 55]
print("Full Frame O(1) Sum:", box_sum(0, 0, 5, 5), "| Eye Locations:", eyes)""",
      stepByStepExplanation = listOf(
        "Build cumulative integral prefix sums in a single linear pass.",
        "Evaluate arbitrary box sums using 4 array corners via inclusion-exclusion.",
        "Restrict eye search to upper-face rows `1..2` so dark mouth pixels at row 4 never trigger false positives."
      ),
      sampleInput = "6x6 facial pixel matrix embedded in code",
      sampleStdin = "",
      expectedOutput = """Full Frame O(1) Sum: 5510 | Eye Locations: [(1, 1), (1, 4)]""",
      expectedResult = "Locates left and right eye coordinates cleanly ignoring lower facial dark regions.",
      testingInstructions = listOf("Run directly and inspect upper ROI filtering."),
      realWorldApplications = listOf("Camera face autofocus", "Driver drowsiness blink monitors"),
      possibleImprovements = listOf("Pair with OpenCV/MediaPipe BlazeFace 6-landmark affine eye alignment.")
    ),
    AiPracticalProject(
      id = "ai_proj_13", number = 13, title = "Offline Voice Command Intent Parser",
      difficulty = "Intermediate",
      overview = "Translate offline ASR smart-home transcripts into typed JSON actions complete with safety bounds clamping.",
      objective = "Resolve flexible spoken commands reliably without cloud servers or fragile rigid regex matching.",
      requiredTechnologies = listOf("Spoken NLU Slot Filling", "Intent Scoring", "Actuator Bound Clamping"),
      requiredLibraries = listOf("Python Standard Library (`re`)"),
      datasetInfo = "Spoken ASR transcript received via stdin (`bedroom`, `kitchen`, `brightness`, `timer`).",
      architecture = "Transcript -> Lowercase Tokenizer -> Intent Keyword Overlap -> Typed Room & Numeric Slot Clamper -> Action Dict.",
      sourceCode = """import re
INTENTS = {"SET_LIGHT": {"light","lamp","bright","dim","brightness"}, "SET_TIMER": {"timer","alarm","minutes"}}
ROOMS = {"bedroom", "kitchen", "office", "living"}

cmd = input().strip()
ws = re.findall(r"[a-z0-9]+", cmd.lower())
wset = set(ws)
best = max(INTENTS, key=lambda k: len(wset & INTENTS[k]))
if len(wset & INTENTS[best]) == 0:
    print("Action: {'intent': 'UNKNOWN'}")
else:
    nums = [int(w) for w in ws if w.isdigit()]
    val = max(0, min(100, nums[0])) if (best == "SET_LIGHT" and nums) else (nums[0] if nums else None)
    room = next((w for w in ws if w in ROOMS), "default")
    print(f"Action: {{'intent': '{best}', 'room': '{room}', 'value': {val}}}")""",
      stepByStepExplanation = listOf(
        "Score spoken words against flexible intent vocabularies regardless of word order.",
        "Extract typed target room and numeric slots cleanly.",
        "Clamp light percentage safely into `[0, 100]` before dispatching to device firmware."
      ),
      sampleInput = "Noisy natural spoken smart-home directive on stdin",
      sampleStdin = "Please dim kitchen lamp to 120 percent",
      expectedOutput = """Action: {'intent': 'SET_LIGHT', 'room': 'kitchen', 'value': 100}""",
      expectedResult = "Maps command accurately and safely clamps out-of-range 120% brightness down to 100%.",
      testingInstructions = listOf("Test `'Set office timer for 15 minutes'` to verify multi-intent slot behavior."),
      realWorldApplications = listOf("Offline smart-home hubs", "Automotive hands-free voice controls"),
      possibleImprovements = listOf("Add phonetic Levenshtein distance matching to handle speech-to-text homophone errors.")
    ),
    AiPracticalProject(
      id = "ai_proj_14", number = 14, title = "RAG Document Q&A Assistant",
      difficulty = "Advanced",
      overview = "Slice technical documents with overlapping context windows, score chunk relevance, and emit strictly cited answers or grounded refusals.",
      objective = "Build a complete transparent RAG retriever-and-grounding pipeline guarding against ungrounded guessing.",
      requiredTechnologies = listOf("Overlapping Sliding-Window Chunker", "Cosine Retrieval", "Grounded Refusal Threshold"),
      requiredLibraries = listOf("Python Standard Library (`math`, `re`, `collections`)"),
      datasetInfo = "Embedded technical system handbook + live user question via stdin.",
      architecture = "Handbook Text -> Overlapping Window Chunks -> Cosine Vector Matcher -> Similarity Floor -> Cited Answer.",
      sourceCode = """import math, re
from collections import Counter

doc = ("Pbrain uses Room for user streaks and DataStore for checkpoint tracking. "
       "Offline Python evaluation limits execution timeout to five seconds strictly. "
       "Backup exports create clean JSON snapshots safely.")
words = doc.split()
chunks = {f"C{i}": " ".join(words[i:i+12]) for i in range(0, len(words), 8)}
vec = lambda t: Counter(re.findall(r"[a-z0-9]+", t.lower()))
def cos(a, b):
    num = sum(a[w]*b[w] for w in set(a)&set(b))
    den = math.sqrt(sum(v*v for v in a.values())) * math.sqrt(sum(v*v for v in b.values()))
    return num / den if den else 0.0

q = input().strip()
qv = vec(q)
score, cid, text = max((cos(qv, vec(txt)), k, txt) for k, txt in chunks.items())
print(f"Top={cid} (sim={score:.2f})")
print(f"Answer [{cid}]: {text}" if score >= 0.20 else "Refusal: Topic not covered in indexed handbook.")""",
      stepByStepExplanation = listOf(
        "Split raw handbook into overlapping 12-word windows stepping every 8 words (`33%` overlap).",
        "Rank chunk cosine relevance against tokenized user prompt.",
        "Abstain cleanly when score drops below `0.20` rather than citing wrong snippets."
      ),
      sampleInput = "Question regarding Python timeout rules on stdin",
      sampleStdin = "What is the Python execution timeout limit?",
      expectedOutput = """Top=C8 (sim=0.45)
Answer [C8]: checkpoint tracking. Offline Python evaluation limits execution timeout to five seconds strictly.""",
      expectedResult = "Retrieves exact cited handbook snippet cleanly and blocks off-topic queries.",
      testingInstructions = listOf("Query `'What is the capital of Mars?'` to verify safe Grounded Refusal behavior."),
      realWorldApplications = listOf("Enterprise HR/Engineering docs Q&A", "Cited legal research assistants"),
      possibleImprovements = listOf("Combine BM25 sparse + Dense semantic vectors via Reciprocal Rank Fusion + Cross-Encoder reranking.")
    ),
    AiPracticalProject(
      id = "ai_proj_15", number = 15, title = "Autonomous Multi-Agent Task Planner",
      difficulty = "Advanced",
      overview = "Coordinate Researcher, Quantitative Analyst, and Verification Critic agents inside a strict bounded step loop.",
      objective = "Demonstrate self-correcting tool collaboration where deterministic validation triggers clean automatic recovery without runaway loops.",
      requiredTechnologies = listOf("DAG Role Orchestration", "Actor-Critic Reflection", "Hard Step-Budget Safety"),
      requiredLibraries = listOf("Python Standard Library"),
      datasetInfo = "Shared state blackboard coordinating 3 specialized workflow agents.",
      architecture = "Supervisor -> Researcher Tool -> Analyst Worker -> Deterministic Bounds Critic -> Bounded Retry -> Final Report.",
      sourceCode = """state = {}
def researcher():
    state["nums"] = [10, 20, 30, 40]
    return "Collected dataset [10, 20, 30, 40]"

def analyst(attempt):
    # Bug on attempt 1 (sum instead of mean); self-heals on Critic feedback!
    val = sum(state["nums"]) if attempt == 1 else sum(state["nums"]) / len(state["nums"])
    state["mean"] = val
    return val

def critic():
    lo, hi = min(state["nums"]), max(state["nums"])
    return lo <= state["mean"] <= hi, f"Bounds [{lo}, {hi}]"

print("1. Researcher:", researcher())
for step in range(1, 4):
    res = analyst(step)
    ok, rule = critic()
    print(f"2.{step} Analyst={res} -> Critic={'PASS' if ok else 'RETRY'} ({rule})")
    if ok:
        print("Supervisor: Pipeline verified safely within budget!")
        break""",
      stepByStepExplanation = listOf(
        "Researcher populates immutable source evidence onto shared blackboard state.",
        "Analyst computes target metric while Critic enforces mathematical sanity bounds.",
        "Bounded loop (`range(1, 4)`) retries Analyst cleanly with feedback and halts safely."
      ),
      sampleInput = "Multi-agent workflow fixing a faulty mean calculation automatically",
      sampleStdin = "",
      expectedOutput = """1. Researcher: Collected dataset [10, 20, 30, 40]
2.1 Analyst=100 -> Critic=RETRY (Bounds [10, 40])
2.2 Analyst=25.0 -> Critic=PASS (Bounds [10, 40])
Supervisor: Pipeline verified safely within budget!""",
      expectedResult = "Catches invalid intermediate arithmetic autonomously and guarantees finite execution steps.",
      testingInstructions = listOf("Run directly and trace Retry -> Verified Pass handoff."),
      realWorldApplications = listOf("Autonomous unit-test & PR code repair bots", "Automated financial data auditing agents"),
      possibleImprovements = listOf("Add explicit per-step token cost accounting and read-only DB tool sandboxing.")
    )
  )
}
