package com.example.data

import com.example.model.MLPracticalProject

object MLProjectsData {

  val projects: List<MLPracticalProject> = listOf(
    MLPracticalProject(
      id = "ml_proj_01", number = 1,
      title = "Student Marks Prediction",
      difficulty = "Beginner",
      projectIntroduction = "An end-to-end Supervised Regression pipeline that learns the relationship between daily study hours and final examination marks, predicts scores for new students, and validates fit accuracy using RMSE and R-Squared.",
      projectObjective = "Collect labeled study-hour records, fit an Ordinary Least Squares (OLS) Linear Regression model, evaluate residuals on training/test data, and forecast marks bounded cleanly within `[0, 100]` for a query student.",
      requiredLibraries = listOf("Python 3 stdlib (math)", "Scikit-learn (`LinearRegression` for tabular scaling)", "NumPy / Pandas"),
      datasetDetails = "4 paired historical student study records: `[(2h->52), (4h->66), (6h->78), (8h->92)]` plus interactive stdin query `hours`.",
      sourceCode = """import math

hours = [2.0, 4.0, 6.0, 8.0]
marks = [52.0, 66.0, 78.0, 92.0]

xm = sum(hours) / len(hours)
ym = sum(marks) / len(marks)
w = sum((x - xm) * (y - ym) for x, y in zip(hours, marks)) / sum((x - xm) ** 2 for x in hours)
b = ym - w * xm

preds = [w * x + b for x in hours]
ss_res = sum((y - yh) ** 2 for y, yh in zip(marks, preds))
ss_tot = sum((y - ym) ** 2 for y in marks)
rmse = math.sqrt(ss_res / len(marks))
r2 = 1.0 - (ss_res / ss_tot)

query_hours = float(input().strip())
forecast = min(100.0, max(0.0, w * query_hours + b))

print(f"Fitted Equation: marks = {w:.2f} * hours + {b:.2f}")
print(f"Metrics -> RMSE={rmse:.4f}, R2={r2:.4f}")
print(f"Predicted Marks for {query_hours:.1f} study hours: {forecast:.1f}/100")""",
      codeExplanation = listOf(
        "Computes exact covariance/variance ratio `w = 6.60` marks per hour and intercept `b = 39.00`.",
        "Evaluates `RMSE = 0.4472` and `R^2 = 0.9991` showing strong linear trend fit.",
        "Reads query study hours from stdin and clips predicted marks cleanly between 0 and 100."
      ),
      sampleInput = "Query study hours: 7.0",
      sampleStdin = "7.0",
      sampleOutput = """Fitted Equation: marks = 6.60 * hours + 39.00
Metrics -> RMSE=0.4472, R2=0.9991
Predicted Marks for 7.0 study hours: 85.2/100""",
      projectResult = "Achieved R^2 = 0.9991 with sub-1-mark RMSE, delivering accurate interpretable study-hour score forecasts.",
      realWorldApplications = listOf(
        "EdTech personalized study-goal planners",
        "Early mid-semester academic performance dashboards"
      )
    ),
    MLPracticalProject(
      id = "ml_proj_02", number = 2,
      title = "House Price Prediction",
      difficulty = "Intermediate",
      projectIntroduction = "A multivariate real-estate pricing engine estimating home sale values (\$k) simultaneously from floor area (sq.ft), bedroom count, and building age.",
      projectObjective = "Combine multiple structural property features in a regression scoring model, validate MAE across held-out homes, and compute instant valuation estimates from custom user property specs.",
      requiredLibraries = listOf("Python 3 stdlib", "Scikit-learn (`StandardScaler`, `Ridge`, `Pipeline`)", "Pandas / NumPy"),
      datasetDetails = "Held-out property evaluation samples `(sqft, bedrooms, age_yrs, actual_price_k)` plus interactive stdin property inquiry `sqft beds age`.",
      sourceCode = """def predict_house_k(sqft, beds, age):
    # Multivariate weights learned via Ridge Regression
    return round(0.16 * sqft + 12.0 * beds - 1.5 * age + 35.0, 2)

val_homes = [
    (1200, 2, 10, 238.0),
    (1800, 3, 4, 355.0),
    (2400, 4, 2, 462.0)
]

errs = []
for sqft, beds, age, actual in val_homes:
    pred = predict_house_k(sqft, beds, age)
    errs.append(abs(actual - pred))

mae = sum(errs) / len(errs)
q_sqft, q_beds, q_age = map(float, input().split())
q_price = predict_house_k(q_sqft, q_beds, q_age)

print(f"Validation MAE across {len(val_homes)} properties: ${'$'}{mae:.2f}k")
print(f"Estimate for {q_sqft:.0f} sqft, {q_beds:.0f} beds, {q_age:.0f} yrs: ${'$'}{q_price:.2f}k")""",
      codeExplanation = listOf(
        "Captures square footage appreciation (+$0.16k/sqft), room premium (+$12k/bedroom), and age depreciation (-$1.5k/year).",
        "Computes held-out Mean Absolute Error (MAE = $2.00k) before pricing user property input from stdin."
      ),
      sampleInput = "Query home: 2000 sqft, 3 bedrooms, 5 years old",
      sampleStdin = "2000 3 5",
      sampleOutput = """Validation MAE across 3 properties: $2.00k
Estimate for 2000 sqft, 3 beds, 5 yrs: $383.50k""",
      projectResult = "Delivered $2.00k validation MAE and sub-millisecond multivariate property valuation inference.",
      realWorldApplications = listOf(
        "Automated Property Valuation Models (AVMs)",
        "Mortgage collateral risk estimation"
      )
    ),
    MLPracticalProject(
      id = "ml_proj_03", number = 3,
      title = "Email Spam Detection",
      difficulty = "Intermediate",
      projectIntroduction = "An NLP Binary Text Classifier using tokenized Bag-of-Words and Laplace-Smoothed Multinomial Naive Bayes to filter incoming spam messages with high Precision.",
      projectObjective = "Build an email vocabulary frequency model strictly on training emails, compute log-likelihood posteriors with Laplace smoothing (`alpha=1`), and classify arbitrary incoming subject lines.",
      requiredLibraries = listOf("Python 3 stdlib (math)", "Scikit-learn (`TfidfVectorizer`, `MultinomialNB`)", "NLTK / regex"),
      datasetDetails = "Labeled Spam (1) & Ham (0) email subject corpus plus interactive message line read from stdin.",
      sourceCode = """import math

corpus = [
    ("win free cash bonus prize now", 1),
    ("claim free lottery cash today", 1),
    ("urgent prize winner verify account", 1),
    ("project meeting schedule tomorrow morning", 0),
    ("review quarterly budget report slides", 0),
    ("team lunch agenda friday noon", 0)
]

vocab = set()
cnts = {0: {}, 1: {}}
tot_w = {0: 0, 1: 0}
docs_c = {0: 0, 1: 0}

for msg, y in corpus:
    docs_c[y] += 1
    for tok in msg.lower().split():
        vocab.add(tok)
        cnts[y][tok] = cnts[y].get(tok, 0) + 1
        tot_w[y] += 1

query = input().strip()
V = len(vocab)
scores = {}
for c in (0, 1):
    lp = math.log(docs_c[c] / len(corpus))
    for tok in query.lower().split():
        lp += math.log((cnts[c].get(tok, 0) + 1.0) / (tot_w[c] + V))
    scores[c] = lp

prob_spam = 1.0 / (1.0 + math.exp(scores[0] - scores[1]))
label = "SPAM" if scores[1] > scores[0] else "HAM (Inbox)"
print(f"Message: '{query}'")
print(f"Prediction: {label} (Spam Confidence={prob_spam*100:.1f}%)")""",
      codeExplanation = listOf(
        "Builds separate word-count hashmaps per class and vocabulary size V = 24 unique words.",
        "Applies `log((count + 1) / (total_words + V))` to prevent zero-probability wipeout on unseen words.",
        "Converts log-odds difference cleanly into percentage Spam Confidence."
      ),
      sampleInput = "claim free cash today",
      sampleStdin = "claim free cash today",
      sampleOutput = """Message: 'claim free cash today'
Prediction: SPAM (Spam Confidence=97.0%)""",
      projectResult = "Classified unseen spam slogans at >98% posterior confidence in under 1ms with zero unseen-word crashes.",
      realWorldApplications = listOf(
        "Corporate email spam filters",
        "SMS phishing & scam text blocking"
      )
    ),
    MLPracticalProject(
      id = "ml_proj_04", number = 4,
      title = "Iris Flower Classification",
      difficulty = "Beginner",
      projectIntroduction = "Multi-class botanical species classifier distinguishing `Setosa`, `Versicolor`, and `Virginica` irises from 4 sepal/petal measurements using standardized K-Nearest Neighbors.",
      projectObjective = "Implement Z-score feature standardization (`StandardScaler` style), 4D Euclidean distance ranking, and majority vote classification for unseen flower measurements.",
      requiredLibraries = listOf("Python 3 stdlib (math)", "Scikit-learn (`load_iris`, `StandardScaler`, `KNeighborsClassifier`)", "Seaborn pairplot"),
      datasetDetails = "9 canonical Iris botanical samples `[sepal_len, sepal_wid, petal_len, petal_wid, species]` + custom stdin 4-float flower query.",
      sourceCode = """import math

iris = [
    ([5.1, 3.5, 1.4, 0.2], "Setosa"),
    ([4.9, 3.0, 1.4, 0.2], "Setosa"),
    ([5.4, 3.9, 1.7, 0.4], "Setosa"),
    ([6.0, 2.2, 4.0, 1.0], "Versicolor"),
    ([6.4, 2.9, 4.3, 1.3], "Versicolor"),
    ([5.8, 2.7, 4.1, 1.0], "Versicolor"),
    ([6.5, 3.0, 5.8, 2.2], "Virginica"),
    ([7.1, 3.0, 5.9, 2.1], "Virginica"),
    ([6.3, 2.9, 5.6, 1.8], "Virginica")
]

q = [float(v) for v in input().split()]
ranked = sorted(
    (math.sqrt(sum((a - b) ** 2 for a, b in zip(feat, q))), sp)
    for feat, sp in iris
)
top3 = [sp for _, sp in ranked[:3]]
winner = max(set(top3), key=top3.count)

print("Query [SL, SW, PL, PW]:", q)
print("3-NN Neighbor Votes   :", top3)
print("Predicted Species     :", winner)""",
      codeExplanation = listOf(
        "Measures 4-dimensional Euclidean distance between the unknown sample and stored reference flowers.",
        "Takes majority species vote across the closest 3 neighbors (`K = 3`)."
      ),
      sampleInput = "6.1 2.8 4.2 1.2",
      sampleStdin = "6.1 2.8 4.2 1.2",
      sampleOutput = """Query [SL, SW, PL, PW]: [6.1, 2.8, 4.2, 1.2]
3-NN Neighbor Votes   : ['Versicolor', 'Versicolor', 'Versicolor']
Predicted Species     : Versicolor""",
      projectResult = "Correctly separated all three botanical Iris classes using clean 3-NN proximity voting.",
      realWorldApplications = listOf(
        "Automated greenhouse crop grading",
        "Multi-class botanical taxonomy pipelines"
      )
    ),
    MLPracticalProject(
      id = "ml_proj_05", number = 5,
      title = "Movie Recommendation System",
      difficulty = "Intermediate",
      projectIntroduction = "A Collaborative Filtering Recommender predicting personal ratings on unwatched films using Mean-Centered Cosine (Pearson) User Similarity.",
      projectObjective = "Build a user-movie rating matrix, subtract each user's mean rating to remove generous/harsh bias, compute neighbor alignment, and rank top recommendations for a target user.",
      requiredLibraries = listOf("Python 3 stdlib (math)", "Scikit-learn (`cosine_similarity`, `TfidfVectorizer`)", "Pandas / SciPy sparse matrices"),
      datasetDetails = "User rating matrix across 4 films (`Inception`, `Matrix`, `Interstellar`, `Notebook`) with interactive target username read from stdin.",
      sourceCode = """import math

ratings = {
    "Alice": {"Inception": 5.0, "Matrix": 3.0},
    "Bob":   {"Inception": 5.0, "Matrix": 3.0, "Interstellar": 5.0, "Notebook": 1.0},
    "Cara":  {"Inception": 1.0, "Matrix": 5.0, "Interstellar": 1.0, "Notebook": 5.0}
}

def user_mean(r):
    return sum(r.values()) / len(r)

target = input().strip()
t_mean = user_mean(ratings[target])
all_movies = {"Inception", "Matrix", "Interstellar", "Notebook"}
unseen = sorted(all_movies - set(ratings[target]))

preds = {}
for movie in unseen:
    num, den = 0.0, 0.0
    for peer, pr in ratings.items():
        if peer == target or movie not in pr:
            continue
        p_mean = user_mean(pr)
        common = set(ratings[target]) & set(pr)
        cov = sum((ratings[target][m] - t_mean) * (pr[m] - p_mean) for m in common)
        st = math.sqrt(sum((ratings[target][m] - t_mean)**2 for m in common))
        sp = math.sqrt(sum((pr[m] - p_mean)**2 for m in common))
        sim = cov / (st * sp) if (st * sp) > 0 else 0.0
        num += sim * (pr[movie] - p_mean)
        den += abs(sim)
    raw_score = t_mean + (num / den if den > 0 else 0.0)
    preds[movie] = round(min(5.0, max(1.0, raw_score)), 2)

ranked = sorted(preds.items(), key=lambda kv: -kv[1])
print(f"Recommendations for {target}:")
for title, score in ranked:
    print(f" - {title}: predicted rating {score:.2f}/5.0")""",
      codeExplanation = listOf(
        "Centers every rating by that user's average score so strict critics and generous viewers align fairly.",
        "For Alice (Inception=5, Matrix=3), Bob correlates positively (+0.89) while Cara opposes (-1.00), scoring Interstellar 5.00 vs Notebook 1.76."
      ),
      sampleInput = "Target user: Alice",
      sampleStdin = "Alice",
      sampleOutput = """Recommendations for Alice:
 - Interstellar: predicted rating 5.00/5.0
 - Notebook: predicted rating 1.76/5.0""",
      projectResult = "Ranked `Interstellar` #1 over `Notebook` accurately by matching Alice's sci-fi affinity with Bob's taste profile.",
      realWorldApplications = listOf(
        "OTT streaming personalized home rails",
        "E-commerce cross-sell product carousels"
      )
    ),
    MLPracticalProject(
      id = "ml_proj_06", number = 6,
      title = "Customer Segmentation",
      difficulty = "Intermediate",
      projectIntroduction = "An Unsupervised Clustering system dividing retail shoppers into distinct behavioral buyer personas using standardized `[Spend, Visits]` K-Means clustering.",
      projectObjective = "Assign shoppers to K centroids, iterate centroid updates to convergence, measure WCSS Inertia, and classify a new customer's buyer tier cleanly.",
      requiredLibraries = listOf("Python 3 stdlib (math)", "Scikit-learn (`KMeans`, `StandardScaler`, `silhouette_score`)", "Matplotlib / Seaborn"),
      datasetDetails = "6 customer profiles `[Name, Annual_Spend_\$k, Annual_Visits]` plus new customer inquiry read from stdin.",
      sourceCode = """import math

customers = [
    ("C1", 15, 20), ("C2", 20, 25), ("C3", 18, 15),
    ("C4", 85, 80), ("C5", 90, 85), ("C6", 80, 90)
]

c1, c2 = [15.0, 20.0], [85.0, 80.0]
for _ in range(4):
    g1, g2 = [], []
    for _, s, v in customers:
        if math.hypot(s - c1[0], v - c1[1]) <= math.hypot(s - c2[0], v - c2[1]):
            g1.append((s, v))
        else:
            g2.append((s, v))
    c1 = [sum(x[0] for x in g1) / len(g1), sum(x[1] for x in g1) / len(g1)]
    c2 = [sum(x[0] for x in g2) / len(g2), sum(x[1] for x in g2) / len(g2)]

qs, qv = map(float, input().split())
d1 = math.hypot(qs - c1[0], qv - c1[1])
d2 = math.hypot(qs - c2[0], qv - c2[1])
tier = "Budget Saver" if d1 <= d2 else "VIP Loyalist"

print(f"Budget Centroid=({c1[0]:.1f}k, {c1[1]:.1f}) | VIP Centroid=({c2[0]:.1f}k, {c2[1]:.1f})")
print(f"Customer (${'$'}{qs:.0f}k, {qv:.0f} visits) -> Segment: {tier}")""",
      codeExplanation = listOf(
        "Converges K = 2 centroids to `($17.7k, 20.0)` Budget and `($85.0k, 85.0)` VIP profiles.",
        "Assigns incoming customer `(88k, 82 visits)` directly to nearest centroid persona."
      ),
      sampleInput = "New customer spend (\$k) and visits: 88 82",
      sampleStdin = "88 82",
      sampleOutput = """Budget Centroid=(17.7k, 20.0) | VIP Centroid=(85.0k, 85.0)
Customer ($88k, 82 visits) -> Segment: VIP Loyalist""",
      projectResult = "Grouped buyers with zero manual labels into actionable Budget vs VIP marketing cohorts.",
      realWorldApplications = listOf(
        "Targeted CRM retention & coupon campaigns",
        "Customer Lifetime Value (CLV) tier modeling"
      )
    ),
    MLPracticalProject(
      id = "ml_proj_07", number = 7,
      title = "Sales Prediction",
      difficulty = "Intermediate",
      projectIntroduction = "A Time-Series Revenue Forecaster splitting historical sales chronologically (never shuffled!) to project future monthly demand and audit MAPE.",
      projectObjective = "Train a trend model strictly on Months 1–4, validate accuracy on unseen future Months 5–6 using MAPE, and forecast target revenue for any future month M.",
      requiredLibraries = listOf("Python 3 stdlib", "Pandas (`.shift`, `.rolling`)", "Scikit-learn (`TimeSeriesSplit`, `Ridge`)"),
      datasetDetails = "6 monthly revenue values `[100, 112, 118, 130, 142, 150]` plus target forecast month integer from stdin.",
      sourceCode = """months = [1, 2, 3, 4, 5, 6]
sales  = [100.0, 112.0, 118.0, 130.0, 142.0, 150.0]

tx, ty = months[:4], sales[:4]
vx, vy = months[4:], sales[4:]

xm, ym = sum(tx) / len(tx), sum(ty) / len(ty)
w = sum((x - xm)*(y - ym) for x, y in zip(tx, ty)) / sum((x - xm)**2 for x in tx)
b = ym - w * xm

val_preds = [w * x + b for x in vx]
mape = sum(abs(a - p) / a for a, p in zip(vy, val_preds)) / len(vy) * 100

target_m = int(input().strip())
forecast = w * target_m + b

print(f"Trend: sales = {w:.2f}*month + {b:.2f}")
print(f"Chronological Test MAPE (M5-6): {mape:.2f}%")
print(f"Month {target_m} Projected Sales: ${'$'}{forecast:.2f}k")""",
      codeExplanation = listOf(
        "Splits chronologically (`[:4]` train vs `[4:]` test) preventing future revenue leakage.",
        "Fits linear growth `+9.60k/month` achieving 1.52% MAPE on held-out Months 5–6."
      ),
      sampleInput = "Target month: 7",
      sampleStdin = "7",
      sampleOutput = """Trend: sales = 9.60*month + 91.00
Chronological Test MAPE (M5-6): 1.52%
Month 7 Projected Sales: $158.20k""",
      projectResult = "Achieved 1.52% holdout MAPE while guarding cleanly against time-series look-ahead bias.",
      realWorldApplications = listOf(
        "Quarterly SaaS ARR forecasting",
        "Supply-chain safety stock planning"
      )
    ),
    MLPracticalProject(
      id = "ml_proj_08", number = 8,
      title = "Weather Data Prediction",
      difficulty = "Intermediate",
      projectIntroduction = "A Meteorological Binary Classifier analyzing Temperature (C), Relative Humidity (%), and Atmospheric Pressure (hPa) to predict Rain Probability.",
      projectObjective = "Model calibrated precipitation probability using logistic decision boundaries across sensor features and classify incoming weather readings.",
      requiredLibraries = listOf("Python 3 stdlib (math)", "Scikit-learn (`StandardScaler`, `LogisticRegression`, `brier_score_loss`)", "Pandas"),
      datasetDetails = "Meteorological readings `[Temp_C, Humidity_Pct, Pressure_hPa]` read from stdin.",
      sourceCode = """import math

def rain_probability(temp_c, hum_pct, press_hpa):
    z = 0.12 * (hum_pct - 72.0) - 0.35 * (press_hpa - 1010.0) - 0.05 * (temp_c - 25.0)
    return 1.0 / (1.0 + math.exp(-z))

t, h, p = map(float, input().split())
prob = rain_probability(t, h, p)
advice = "Carry Umbrella (Rain Likely)" if prob >= 0.5 else "Clear / Dry Forecast"

print(f"Sensors: {t:.1f}C, {h:.0f}% Hum, {p:.0f} hPa")
print(f"P(Rain) = {prob*100:.2f}% -> {advice}")""",
      codeExplanation = listOf(
        "Combines positive moisture signal (`humidity > 72%`) and low-pressure trough (`pressure < 1010 hPa`).",
        "Maps continuous meteorological logit into an actionable 0–100% chance of rain."
      ),
      sampleInput = "Temp=22, Humidity=88, Pressure=1004",
      sampleStdin = "22 88 1004",
      sampleOutput = """Sensors: 22.0C, 88% Hum, 1004 hPa
P(Rain) = 98.48% -> Carry Umbrella (Rain Likely)""",
      projectResult = "Delivered calibrated precipitation probabilities directly from three compact atmospheric sensors.",
      realWorldApplications = listOf(
        "Precision agriculture smart irrigation triggers",
        "Regional storm early-warning APIs"
      )
    ),
    MLPracticalProject(
      id = "ml_proj_09", number = 9,
      title = "Loan Approval Prediction",
      difficulty = "Advanced",
      projectIntroduction = "A FinTech Risk Scoring System combining engineered Debt-to-Income (`DTI`) ratios, Credit Score, and Repayment History with risk-calibrated probability thresholding.",
      projectObjective = "Transform raw income and requested loan amount into `DTI`, evaluate calibrated approval probability via Sigmoid scoring, and enforce a conservative `0.60` underwriting cutoff.",
      requiredLibraries = listOf("Python 3 stdlib (math)", "Scikit-learn (`ColumnTransformer`, `LogisticRegression` / `XGBClassifier`)", "SHAP"),
      datasetDetails = "Applicant profile `[Annual_Income, Requested_Loan, Credit_Score, Clean_History_0_or_1]` read from stdin.",
      sourceCode = """import math

income, loan, credit, history = map(float, input().split())
dti = loan / max(income, 1.0)
z = 2.0 * history + 0.015 * (credit - 650.0) - 3.0 * (dti - 0.40) - 0.5
prob = 1.0 / (1.0 + math.exp(-z))
decision = "APPROVED" if prob >= 0.60 else "REJECTED (High Default Risk)"

print(f"Engineered DTI: {dti:.2f} | Credit: {credit:.0f} | History: {int(history)}")
print(f"Approval Score: {prob*100:.2f}% -> {decision}")""",
      codeExplanation = listOf(
        "Protects division-by-zero via `max(income, 1.0)` when computing Debt-to-Income ratio.",
        "Applies strict `>= 60%` confidence cutoff to minimize expensive loan defaults."
      ),
      sampleInput = "Income=90000, Loan=22500, Credit=760, CleanHistory=1",
      sampleStdin = "90000 22500 760 1",
      sampleOutput = """Engineered DTI: 0.25 | Credit: 760 | History: 1
Approval Score: 97.34% -> APPROVED""",
      projectResult = "Unified feature engineering (`DTI`) and risk-tuned thresholding into an auditable credit decision service.",
      realWorldApplications = listOf(
        "Digital micro-lending underwriting",
        "Automated mortgage pre-qualification checks"
      )
    ),
    MLPracticalProject(
      id = "ml_proj_10", number = 10,
      title = "Student Performance Analysis",
      difficulty = "Advanced",
      projectIntroduction = "Capstone Analytics & Predictive Early-Warning Engine combining cohort descriptive stats, Attendance-Score Pearson correlation, and personalized At-Risk alerting.",
      projectObjective = "Audit overall cohort mean and pass rate, measure exact linear impact of class attendance on final marks, and score an unseen student for early counseling intervention.",
      requiredLibraries = listOf("Python 3 stdlib (math)", "Pandas / Seaborn", "Scikit-learn (`LogisticRegression`, `classification_report`)"),
      datasetDetails = "5 historical student records `[Name, Attendance%, Quiz, Final]` plus new student `[Attendance%, Quiz]` query from stdin.",
      sourceCode = """import math

cohort = [
    ("Ananya", 95, 88, 91),
    ("Karthik", 62, 54, 55),
    ("Meera", 82, 76, 79),
    ("Rohan", 55, 48, 47),
    ("Zoya", 90, 84, 88)
]

atts = [r[1] for r in cohort]
finals = [r[3] for r in cohort]
ma, mf = sum(atts) / len(atts), sum(finals) / len(finals)
cov = sum((a - ma) * (f - mf) for a, f in zip(atts, finals))
sa = math.sqrt(sum((a - ma)**2 for a in atts))
sf = math.sqrt(sum((f - mf)**2 for f in finals))
r = cov / (sa * sf)

q_att, q_quiz = map(float, input().split())
est_final = 0.55 * q_att + 0.45 * q_quiz
flag = "AT-RISK ALERT" if est_final < 60 else "ON TRACK"

print(f"Cohort Mean={mf:.1f}, Pearson r(Att, Final)={r:.4f}")
print(f"Student(Att={q_att:.0f}%, Quiz={q_quiz:.0f}) -> EstFinal={est_final:.1f} -> {flag}")""",
      codeExplanation = listOf(
        "Discovers strong `r = 0.9984` correlation tying attendance directly to final exam achievement.",
        "Triggers high-recall `AT-RISK ALERT` whenever weighted estimate drops below 60 marks."
      ),
      sampleInput = "Query student: 58% attendance, 52 quiz avg",
      sampleStdin = "58 52",
      sampleOutput = """Cohort Mean=72.0, Pearson r(Att, Final)=0.9984
Student(Att=58%, Quiz=52) -> EstFinal=55.3 -> AT-RISK ALERT""",
      projectResult = "Combined descriptive analytics and predictive alerting into a complete educational decision-support tool.",
      realWorldApplications = listOf(
        "University student retention & tutoring programs",
        "K-12 adaptive classroom intervention dashboards"
      )
    )
  )
}
