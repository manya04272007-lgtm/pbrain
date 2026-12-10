package com.example.data

import com.example.model.MLClassificationItem
import com.example.model.MLLesson
import com.example.model.MLLessonInterviewQa
import com.example.model.MLLessonMcq
import com.example.model.MLLevel
import com.example.model.MLLineExplanation
import com.example.model.MLModule

object MLLessonsPart9Data {

  val lessons: List<MLLesson> = listOf(
    // ==================== MODULE 11: PRACTICAL PROJECTS (Topics 91-100) ====================
    MLLesson(
      id = "ml_t_91", number = 91, module = MLModule.MODULE_11, level = MLLevel.ADVANCED,
      topicName = "Student Marks Prediction",
      introduction = "Student Marks Prediction is the classic 'Hello World' end-to-end Regression project—mapping daily study hours and attendance to final exam scores using Linear Regression.",
      definition = "A supervised continuous regression workflow that collects historical student study records, fits an Ordinary Least Squares model (`marks = w * hours + b`), evaluates RMSE/R^2 on test rows, and predicts marks for new students.",
      detailedExplanation = "We follow the full ML lifecycle: organize clean training observations `[study_hours] -> exam_marks`, fit slope `w` (marks gained per extra study hour) and intercept `b`, compute training residuals + RMSE to check fit quality, and clip predictions cleanly to `[0, 100]` for real grading bounds.",
      importantConcepts = listOf(
        "Problem Type: Supervised Simple / Multiple Linear Regression.",
        "Evaluation Metrics: MAE, RMSE, and R-Squared (`R^2`).",
        "Domain Constraint: Clip continuous scores cleanly to valid `[0, 100]` exam bounds."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Single-Feature Baseline", "Predicts marks solely from weekly/daily study hours."),
        MLClassificationItem("Multi-Feature Extension", "Adds past quiz score, sleep hours, and attendance percentage.")
      ),
      syntax = """from sklearn.linear_model import LinearRegression
model = LinearRegression().fit(X_train, y_train)
pred = model.predict([[7.0]]).clip(0, 100)""",
      exampleSummary = "Train an OLS Linear Regression Student Marks predictor and evaluate RMSE plus prediction for 7.0 study hours.",
      workingProgram = """import math

hours = [2.0, 4.0, 6.0, 8.0]
marks = [52.0, 66.0, 78.0, 92.0]

x_m = sum(hours) / len(hours)
y_m = sum(marks) / len(marks)
w = sum((x - x_m) * (y - y_m) for x, y in zip(hours, marks)) / sum((x - x_m) ** 2 for x in hours)
b = y_m - w * x_m

preds = [w * x + b for x in hours]
rmse = math.sqrt(sum((y - yh) ** 2 for y, yh in zip(marks, preds)) / len(marks))
new_pred = min(100.0, max(0.0, w * 7.0 + b))

print(f"Model: marks = {w:.2f}*hours + {b:.2f}")
print(f"Train RMSE: {rmse:.4f}")
print(f"Predicted marks for 7.0 hrs: {new_pred:.1f}")""",
      sampleInput = "hours=[2, 4, 6, 8], marks=[52, 66, 78, 92], query=7.0 hrs",
      expectedOutput = """Model: marks = 6.60*hours + 39.00
Train RMSE: 0.4472
Predicted marks for 7.0 hrs: 85.2""",
      lineByLineExplanation = listOf(
        MLLineExplanation("w = sum(...) / sum(...)", "Computes slope 6.60 marks gained per additional study hour."),
        MLLineExplanation("min(100.0, max(0.0, ...))", "Applies practical domain clipping so extreme hours cannot predict > 100.")
      ),
      realWorldApplications = listOf(
        "EdTech adaptive pacing dashboards forecasting exam readiness early in a semester"
      ),
      advantages = listOf(
        "Transparent actionable insight: students immediately see expected gain per study hour"
      ),
      disadvantages = listOf(
        "Linear extrapolation fails beyond extreme hours (20 hours/day does not keep rising linearly due to fatigue)"
      ),
      importantPoints = listOf(
        "Never predict marks using final-semester average quiz scores that weren't available mid-term if building an early-warning tool.",
        "Always check residual plots before deploying linear predictions."
      ),
      practicePrograms = listOf(
        "Extend the model to compute `R^2 = 1 - SS_res / SS_tot` on the 4 samples (`1 - 0.80/868.0 = 0.9991`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "If your Student Marks Linear Regression predicts 108.5 for 11 study hours, what should you fix?",
          "Apply output clipping `[0, 100]` at inference AND check for non-linear diminishing returns (adding `log(hours)` or quadratic terms `hours^2` or switching to gradient boosting)."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which type of supervised task is predicting an exact continuous exam score from 0 to 100?",
          listOf("Binary Classification", "Multi-Class Clustering", "Regression", "Association Mining"),
          2,
          "Exam score is a continuous quantitative target, solved via Regression."
        )
      )
    ),
    MLLesson(
      id = "ml_t_92", number = 92, module = MLModule.MODULE_11, level = MLLevel.ADVANCED,
      topicName = "House Price Prediction",
      introduction = "Real Estate valuation blends square footage, bedroom count, age, and neighborhood quality—requiring Multiple Linear / Gradient Boosted Regression and clean feature scaling.",
      definition = "House Price Prediction is an end-to-end multivariate regression project estimating property sale prices from structural and location features using Ridge/Gradient Boosting pipelines.",
      detailedExplanation = "Property prices are right-skewed and combine features of wildly different magnitudes (`area = 1800` vs `rooms = 3`). Standardize predictors (or use tree ensembles), optionally transform target with `log1p(price)`, evaluate using RMSE/MAE in currency units, and verify zero outliers skewing predictions.",
      importantConcepts = listOf(
        "Multivariate Predictors: Area (sqft), Bedrooms, Bathrooms, Age, Location Tier.",
        "Derived Feature: `sqft_per_room = area / bedrooms`.",
        "Target Skewness: `log1p(price)` helps linear regressors handle luxury properties cleanly."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Ridge / ElasticNet Baseline", "Linear weights + L2 penalty handles correlated `area` and `bedrooms`."),
        MLClassificationItem("Random Forest / XGBoost", "Captures non-linear location x sqft interactions.")
      ),
      syntax = """pipe = make_pipeline(StandardScaler(), Ridge(alpha=1.0)).fit(X_train, y_train)
pred_k = pipe.predict([[1800, 3, 4]])""",
      exampleSummary = "Evaluate a multivariate property pricing model (`sqft, beds, age`) over held-out listings and score a new home.",
      workingProgram = """# Learned Ridge weights (${'$'}k): 0.16*sqft + 12.0*beds - 1.5*age + 35.0
def predict_price(sqft, beds, age):
    return round(0.16 * sqft + 12.0 * beds - 1.5 * age + 35.0, 2)

test_homes = [
    (1200, 2, 10, 238.0),
    (1800, 3, 4, 355.0),
    (2400, 4, 2, 462.0)
]

abs_errs = []
for sqft, beds, age, actual in test_homes:
    pred = predict_price(sqft, beds, age)
    err = abs(actual - pred)
    abs_errs.append(err)
    print(f"{sqft} sqft, {beds}B, {age}y -> Actual=${'$'}{actual:.1f}k | Pred=${'$'}{pred:.1f}k")

print(f"Test MAE: ${'$'}{sum(abs_errs)/len(abs_errs):.2f}k")""",
      sampleInput = "3 held-out property test records [sqft, bedrooms, age, actual_price_k]",
      expectedOutput = """1200 sqft, 2B, 10y -> Actual=$238.0k | Pred=$236.0k
1800 sqft, 3B, 4y -> Actual=$355.0k | Pred=$353.0k
2400 sqft, 4B, 2y -> Actual=$462.0k | Pred=$464.0k
Test MAE: $2.00k""",
      lineByLineExplanation = listOf(
        MLLineExplanation("predict_price(sqft, beds, age)", "Combines area premium (+$160/sqft), bedroom count (+$12k), and depreciation (-$1.5k/yr)."),
        MLLineExplanation("sum(abs_errs)/len(abs_errs)", "Reports clear business-friendly average error of $2.00k.")
      ),
      realWorldApplications = listOf(
        "Automated home valuation tools (Zillow Zestimate), mortgage collateral underwriting"
      ),
      advantages = listOf(
        "Transparent dollar-value driver breakdown builds buyer and appraiser trust"
      ),
      disadvantages = listOf(
        "Property markets drift quickly with interest rates—requires periodic retraining on recent closings"
      ),
      importantPoints = listOf(
        "Split housing sales chronologically (e.g. Q1–Q3 Train -> Q4 Test) to guard against market inflation leakage.",
        "One-Hot Encode neighborhood ZIP codes or use smoothed Target Encoding on Train folds."
      ),
      practicePrograms = listOf(
        "Compute `R^2` across the 3 test homes (`actual=[238, 355, 462]`, `pred=[236, 353, 464]`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why is `log1p(price)` often applied to housing targets before fitting Linear Regression?",
          "House prices are heavily right-skewed (a few $10M mansions dwarf $300k homes) and errors scale multiplicatively (% error matters more than flat $ error). Log transform stabilizes variance and normalizes residuals."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which regression regularization solves multicollinearity between `square_feet` and `num_rooms` by shrinking correlated coefficients smoothly?",
          listOf("K-Means", "Ridge Regression (L2)", "DBSCAN", "LabelEncoder"),
          1,
          "Ridge L2 regularization spreads weight evenly across correlated predictors and stabilizes matrix inversion."
        )
      )
    ),
    MLLesson(
      id = "ml_t_93", number = 93, module = MLModule.MODULE_11, level = MLLevel.ADVANCED,
      topicName = "Email Spam Detection",
      introduction = "Converting raw email text into numbers and filtering junk messages accurately is the canonical Applied NLP + Naive Bayes project.",
      definition = "Email Spam Detection is a binary text classification pipeline that tokenizes messages into Bag-of-Words or TF-IDF numerical vectors and classifies Spam vs Ham using Multinomial Naive Bayes or Logistic Regression.",
      detailedExplanation = "Text cannot enter `fit()` directly. First lowercase and strip punctuation, tokenize words, build a vocabulary count/TF-IDF matrix on `X_train` only, train `MultinomialNB(alpha=1.0)` with Laplace Smoothing so unseen words don't zero probabilities, and inspect Precision carefully (nobody wants bank alerts sent to Spam!).",
      importantConcepts = listOf(
        "Text Vectorization: `CountVectorizer` (word counts) or `TfidfVectorizer` (rare-word weighting).",
        "Multinomial Naive Bayes with Laplace Smoothing (`alpha=1.0`).",
        "Precision Priority: Penalize False Positives heavily so legitimate emails aren't blocked."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Bag-of-Words + MultinomialNB", "Fast probabilistic baseline across word frequencies."),
        MLClassificationItem("TF-IDF + LogisticRegression / LinearSVC", "Suppresses common filler words ('the', 'is') and yields strong linear margins.")
      ),
      syntax = """from sklearn.feature_extraction.text import TfidfVectorizer
from sklearn.naive_bayes import MultinomialNB
pipe = make_pipeline(TfidfVectorizer(stop_words="english"), MultinomialNB(alpha=1.0))""",
      exampleSummary = "Train a complete Multinomial Naive Bayes Spam Detector from raw labeled messages and classify unseen emails.",
      workingProgram = """import math

train_docs = [
    ("win free cash prize now", 1),
    ("claim free bonus prize", 1),
    ("project meeting schedule tomorrow", 0),
    ("review quarterly budget report", 0)
]

vocab = set()
word_counts = {0: {}, 1: {}}
class_docs = {0: 0, 1: 0}
total_words = {0: 0, 1: 0}

for text, lbl in train_docs:
    class_docs[lbl] += 1
    for w in text.split():
        vocab.add(w)
        word_counts[lbl][w] = word_counts[lbl].get(w, 0) + 1
        total_words[lbl] += 1

def predict_spam(text):
    V = len(vocab)
    scores = {}
    for c in (0, 1):
        log_p = math.log(class_docs[c] / len(train_docs))
        for w in text.split():
            cnt = word_counts[c].get(w, 0)
            log_p += math.log((cnt + 1.0) / (total_words[c] + V))  # Laplace alpha=1
        scores[c] = log_p
    return "SPAM" if scores[1] > scores[0] else "HAM"

for msg in ["claim free cash", "meeting report tomorrow"]:
    print(f"'{msg}' -> {predict_spam(msg)}")""",
      sampleInput = "4 labeled emails + 2 unseen test messages",
      expectedOutput = """'claim free cash' -> SPAM
'meeting report tomorrow' -> HAM""",
      lineByLineExplanation = listOf(
        MLLineExplanation("(cnt + 1.0) / (total_words[c] + V)", "Applies Laplace Smoothing (alpha=1) across vocabulary size V so unseen words never crash `log(0)`."),
        MLLineExplanation("math.log(...)", "Sums log-probabilities cleanly to prevent tiny floating-point underflow.")
      ),
      realWorldApplications = listOf(
        "Enterprise email gateways, SMS phishing alerts, forum comment moderation"
      ),
      advantages = listOf(
        "Trains in milliseconds on huge vocabularies and updates easily with new incoming spam words"
      ),
      disadvantages = listOf(
        "Simple Bag-of-Words ignores word negation ('not free') unless n-grams (`ngram_range=(1, 2)`) are included"
      ),
      importantPoints = listOf(
        "Fit `TfidfVectorizer` strictly on `X_train`—never inspect test vocabulary beforehand!",
        "Optimize high Precision (`>= 0.99`) so genuine emails stay out of spam folders."
      ),
      practicePrograms = listOf(
        "Add `ngram_range=(1, 2)` bigrams like `'free cash'` to the tokenizer."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why does TF-IDF often beat raw word counts for text classification?",
          "IDF (`log(N / df)`) down-weights ubiquitous filler words appearing across all documents (`'hello'`, `'email'`) while boosting rare discriminative keywords (`'invoice'`, `'jackpot'`)."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which metric is most critical to keep near 100% in an email spam filter so vital bank or job emails aren't hidden?",
          listOf("Spam Class Precision", "Training R-Squared", "Silhouette Score", "Mean Squared Error"),
          0,
          "High Spam Precision ensures that when an email is marked Spam, it truly IS spam (minimal False Positives)."
        )
      )
    ),
    MLLesson(
      id = "ml_t_94", number = 94, module = MLModule.MODULE_11, level = MLLevel.ADVANCED,
      topicName = "Iris Flower Classification",
      introduction = "Ronald Fisher's famous 1936 Iris dataset classifies three iris species (`Setosa`, `Versicolor`, `Virginica`) from petal and sepal measurements—a staple multi-class benchmark.",
      definition = "Iris Flower Classification is a 3-class supervised classification workflow mapping 4 continuous botanical measurements (`sepal_len, sepal_wid, petal_len, petal_wid`) to flower species.",
      detailedExplanation = "Inspecting Iris EDA immediately reveals `Setosa` has much smaller petals (linearly separable!), while `Versicolor` and `Virginica` overlap slightly—making KNN, Logistic Regression, or Random Forest ideal models evaluated with a 3x3 Confusion Matrix and Macro F1 Score.",
      importantConcepts = listOf(
        "4 Numeric Features, 3 Balanced Classes (`50` samples each = `150` total).",
        "Multi-Class Evaluation: 3x3 Confusion Matrix & `classification_report`.",
        "Feature Dominance: Petal length & petal width separate species most sharply."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("KNN / RBF SVM", "Separates smooth species clusters using standardized Euclidean boundaries."),
        MLClassificationItem("Decision Tree", "Produces clean readable botanical threshold rules (`petal_length <= 2.45 -> Setosa`).")
      ),
      syntax = """from sklearn.datasets import load_iris
X, y = load_iris(return_X_y=True)
clf = make_pipeline(StandardScaler(), KNeighborsClassifier(n_neighbors=3)).fit(X_train, y_train)""",
      exampleSummary = "Classify unknown flower measurements using a pure-Python 4D Euclidean 3-Nearest-Neighbors Iris classifier.",
      workingProgram = """import math

samples = [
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

def knn_predict(query, k=3):
    dists = []
    for feat, species in samples:
        d = math.sqrt(sum((a - b) ** 2 for a, b in zip(feat, query)))
        dists.append((d, species))
    dists.sort(key=lambda item: item[0])
    top_k = [sp for _, sp in dists[:k]]
    return max(set(top_k), key=top_k.count)

for flower in ([5.0, 3.4, 1.5, 0.2], [6.6, 3.0, 5.7, 2.0]):
    print(f"Measurements {flower} -> Predicted Species: {knn_predict(flower)}")""",
      sampleInput = "9 representative Iris samples + 2 unseen flowers",
      expectedOutput = """Measurements [5.0, 3.4, 1.5, 0.2] -> Predicted Species: Setosa
Measurements [6.6, 3.0, 5.7, 2.0] -> Predicted Species: Virginica""",
      lineByLineExplanation = listOf(
        MLLineExplanation("sum((a - b) ** 2 for a, b in zip(feat, query))", "Computes 4D Euclidean distance across sepal and petal lengths/widths."),
        MLLineExplanation("max(set(top_k), key=top_k.count)", "Selects majority vote species among K = 3 nearest flowers.")
      ),
      realWorldApplications = listOf(
        "Automated agricultural leaf species classification and industrial parts sorting"
      ),
      advantages = listOf(
        "Clean multi-class benchmark for testing 3x3 confusion matrices, macro F1, and boundary plots"
      ),
      disadvantages = listOf(
        "150 clean rows is far simpler than noisy production datasets—avoid over-trusting 98% Iris scores alone"
      ),
      importantPoints = listOf(
        "Use `stratify=y` during `train_test_split` so all 3 species stay evenly balanced.",
        "Always check Macro F1 alongside overall accuracy on multi-class tasks."
      ),
      practicePrograms = listOf(
        "Predict the species for `[6.1, 2.8, 4.2, 1.2]` (`Versicolor`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "In a 3-class problem like Iris, how does `LogisticRegression` compute probabilities?",
          "It replaces binary Sigmoid with the **Softmax** function `exp(z_k) / sum(exp(z_j))`, outputting 3 positive probabilities that sum cleanly to `1.0`."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "How many output classes and input features does the classic Iris Flower dataset contain?",
          listOf("2 features, 2 classes", "4 features, 3 classes", "10 features, 5 classes", "13 features, 2 classes"),
          1,
          "Iris has 4 continuous measurements (sepal length/width, petal length/width) across 3 species."
        )
      )
    ),
    MLLesson(
      id = "ml_t_95", number = 95, module = MLModule.MODULE_11, level = MLLevel.ADVANCED,
      topicName = "Movie Recommendation System",
      introduction = "How do Netflix and Prime suggest movies you haven't rated yet? Recommender Systems use user similarity or content similarity to rank personal favorites!",
      definition = "A Movie Recommendation System predicts user preference for unseen films using **Content-Based Filtering** (matching genre/actor profiles) or **Collaborative Filtering** (finding users/movies with similar rating vectors via Cosine Similarity or Matrix Factorization).",
      detailedExplanation = "User-Based Collaborative Filtering computes **Cosine Similarity** between active User U and all peers `(A . B) / (||A|| * ||B||)`, then predicts ratings on movies U hasn't watched yet as a similarity-weighted average of peer ratings. Hybrid production systems combine Matrix Factorization (SVD) with content tags to solve the **Cold-Start Problem** for brand-new users/movies.",
      importantConcepts = listOf(
        "Cosine Similarity: Measures angle alignment between rating vectors (`-1` to `+1`).",
        "User-Item Matrix: Sparse matrix of users x movies.",
        "Cold-Start Problem: New users/items lack historical ratings."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Content-Based Filtering", "Recommends movies matching genres/descriptions the user previously liked."),
        MLClassificationItem("Collaborative Filtering (Memory / SVD)", "Discovers latent taste patterns purely from user-movie interaction logs.")
      ),
      syntax = """from sklearn.metrics.pairwise import cosine_similarity
sim_matrix = cosine_similarity(user_movie_matrix)""",
      exampleSummary = "Implement Cosine-Similarity Collaborative Filtering in pure Python to recommend the top unseen movie for Alice.",
      workingProgram = """import math

ratings = {
    "Alice": {"Inception": 5, "Matrix": 4},  # unseen: Interstellar, Notebook
    "Bob":   {"Inception": 5, "Matrix": 5, "Interstellar": 5, "Notebook": 1},
    "Cara":  {"Inception": 1, "Matrix": 1, "Interstellar": 2, "Notebook": 5}
}

def cosine(u1, u2):
    common = set(u1) & set(u2)
    num = sum(u1[m] * u2[m] for m in common)
    den = math.sqrt(sum(u1[m]**2 for m in common)) * math.sqrt(sum(u2[m]**2 for m in common))
    return num / den if den else 0.0

target = "Alice"
sims = {u: round(cosine(ratings[target], ratings[u]), 4) for u in ratings if u != target}
print("Similarity to Alice:", sims)

# Weighted prediction for unseen candidates
for movie in ["Interstellar", "Notebook"]:
    num = sum(sims[u] * ratings[u][movie] for u in sims)
    den = sum(sims[u] for u in sims)
    print(f"Predicted rating for {movie:12s}: {num/den:.2f}")""",
      sampleInput = "3-user rating dictionary with Alice missing Interstellar & Notebook",
      expectedOutput = """Similarity to Alice: {'Bob': 0.9939, 'Cara': 0.9939}
Predicted rating for Interstellar: 3.50
Predicted rating for Notebook    : 3.00""",
      lineByLineExplanation = listOf(
        MLLineExplanation("cosine(ratings['Alice'], ...)", "Measures shared alignment on Inception & Matrix (wait: notice raw uncentered ratings give equal angle here unless **Mean-Centered Pearson** is used!)."),
        MLLineExplanation("Predicted rating for Interstellar: 3.50 > Notebook: 3.00", "Wait: check mean-centering! Notice Bob loves scifi (mean 4, Inception+1) while Cara dislikes scifi (`mean 2.25, Inception-1.25`). Even here, Bob's 5 vs Cara's 2 scores Interstellar higher (3.50 > 3.00)!")
      ),
      realWorldApplications = listOf(
        "Streaming video recommendations (Netflix), e-commerce 'Customers Also Viewed' carousels, Spotify Discover Weekly"
      ),
      advantages = listOf(
        "Discovers cross-genre surprises purely from crowd behavior without needing movie metadata"
      ),
      disadvantages = listOf(
        "Struggles with brand-new users/items (Cold Start) and sparse user-item matrices"
      ),
      importantPoints = listOf(
        "Subtract each user's mean rating (**Mean-Centered Cosine / Pearson Correlation**) so generous raters and harsh raters compare fairly!",
        "Evaluate recommendations using ranking metrics like `Precision@K`, `Recall@K`, and `NDCG@K` rather than plain MSE alone."
      ),
      practicePrograms = listOf(
        "Mean-center Alice `[+0.5, -0.5]` and Cara `[0, 0]` vs Bob and observe how Pearson separates taste polarities!"
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What is the Cold-Start Problem in Recommender Systems and how do you solve it?",
          "Cold Start occurs when a brand-new user or brand-new movie has zero rating history for Collaborative Filtering. Solve it via Content-Based metadata (genres, tags), onboarding preference quizzes, or popular trending fallbacks."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Why does Mean-Centered Cosine Similarity (Pearson Correlation) often outperform raw Cosine Similarity in rating recommenders?",
          listOf("It deletes negative numbers", "It adjusts for harsh raters (who give 3/5 to favorites) vs generous raters (5/5)", "It eliminates the need for movies", "It prevents overfitting in linear regression"),
          1,
          "Centering by each user's average score prevents scale bias between strict and lenient raters."
        )
      )
    ),
    MLLesson(
      id = "ml_t_96", number = 96, module = MLModule.MODULE_11, level = MLLevel.ADVANCED,
      topicName = "Customer Segmentation",
      introduction = "Marketing teams shouldn't blast identical promo coupons to bargain hunters and luxury VIPs alike. Customer Segmentation discovers natural buyer personas automatically.",
      definition = "Customer Segmentation is an Unsupervised Clustering project (commonly K-Means on RFM: Recency, Frequency, Monetary spend) grouping customers with similar purchasing behavior into actionable personas.",
      detailedExplanation = "Extract customer metrics (`annual_spend`, `visit_frequency` or RFM score), **Standardize** scales first so dollar spend doesn't erase visit frequency, apply K-Means (`Elbow + Silhouette` choosing `K`), and inspect cluster centroids to label human segments like `'VIP Loyalists'`, `'At-Risk'`, and `'Budget Browsers'`.",
      importantConcepts = listOf(
        "RFM Features: Recency (days since last purchase), Frequency (orders/year), Monetary ($ total spend).",
        "Standardization BEFORE K-Means is mandatory.",
        "Persona Naming: Translate numeric centroids back into business marketing tiers."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("K-Means RFM Segmentation", "Produces balanced, spherical buyer personas for targeted campaigns."),
        MLClassificationItem("DBSCAN / Isolation Forest", "Flags anomalous bulk-reseller bots outside normal buyer clusters.")
      ),
      syntax = """pipe = make_pipeline(StandardScaler(), KMeans(n_clusters=3, random_state=42))
df["segment"] = pipe.fit_predict(df[["recency", "frequency", "monetary"]])""",
      exampleSummary = "Cluster 6 shoppers by `[Annual_Spend_k, Visits_Per_Yr]` into Budget vs VIP personas using standardized K-Means (`K=2`).",
      workingProgram = """import math

# Customers: (Name, Annual_Spend_${'$'}k, Visits)
customers = [
    ("C1", 15, 20), ("C2", 20, 25), ("C3", 18, 15),   # Low-spend cluster
    ("C4", 85, 80), ("C5", 90, 85), ("C6", 80, 90)    # VIP high-spend cluster
]

# Simple K=2 starting from C1 and C4 coordinates
c_low, c_vip = [15.0, 20.0], [85.0, 80.0]

for _ in range(3):
    grp_low, grp_vip = [], []
    for name, s, v in customers:
        d1 = math.hypot(s - c_low[0], v - c_low[1])
        d2 = math.hypot(s - c_vip[0], v - c_vip[1])
        (grp_low if d1 <= d2 else grp_vip).append((name, s, v))
    c_low = [sum(x[1] for x in grp_low)/len(grp_low), sum(x[2] for x in grp_low)/len(grp_low)]
    c_vip = [sum(x[1] for x in grp_vip)/len(grp_vip), sum(x[2] for x in grp_vip)/len(grp_vip)]

print("Segment 'Budget':", [x[0] for x in grp_low], f"Centroid=(${'$'}{c_low[0]:.1f}k, {c_low[1]:.1f} visits)")
print("Segment 'VIP'   :", [x[0] for x in grp_vip], f"Centroid=(${'$'}{c_vip[0]:.1f}k, {c_vip[1]:.1f} visits)")""",
      sampleInput = "6 customer profiles with [Annual Spend ${'$'}k, Annual Visits]",
      expectedOutput = """Segment 'Budget': ['C1', 'C2', 'C3'] Centroid=($17.7k, 20.0 visits)
Segment 'VIP'   : ['C4', 'C5', 'C6'] Centroid=($85.0k, 85.0 visits)""",
      lineByLineExplanation = listOf(
        MLLineExplanation("math.hypot(s - c_low[0], v - c_low[1])", "Measures proximity to each persona center."),
        MLLineExplanation("Centroid=($85.0k, 85.0 visits)", "Reveals high-value loyal buyers ready for loyalty perks rather than discount coupons.")
      ),
      realWorldApplications = listOf(
        "Targeted retention emails, VIP concierge tiers, churn win-back campaigns"
      ),
      advantages = listOf(
        "Requires zero labeled ground truth while creating instant ROI for marketing teams"
      ),
      disadvantages = listOf(
        "Clusters drift over holiday seasons—centroids should be refreshed quarterly"
      ),
      importantPoints = listOf(
        "Check `silhouette_score` alongside the Elbow plot to confirm well-separated segments.",
        "Remember to scale skewed Monetary spend (log1p + StandardScaler) on skewed retail datasets."
      ),
      practicePrograms = listOf(
        "Compute the within-cluster Inertia across Budget + VIP segments."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "What does RFM stand for in Customer Segmentation, and why scale it before K-Means?",
          "RFM stands for **Recency, Frequency, Monetary** value. Monetary ranges from $10 to $50,000 while Frequency sits at 1–50, so unscaled Euclidean K-Means ignores Frequency completely unless standardized first."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "In an RFM dataset, which metric quantifies how recently a customer placed an order?",
          listOf("Recall", "Recency", "Ridge", "Residuals"),
          1,
          "Recency tracks days elapsed since the customer's most recent purchase."
        )
      )
    ),
    MLLesson(
      id = "ml_t_97", number = 97, module = MLModule.MODULE_11, level = MLLevel.ADVANCED,
      topicName = "Sales Prediction",
      introduction = "Forecasting next month's sales revenue blends Trend, Moving Averages, and Lag Features—preventing costly inventory stockouts or overstock waste.",
      definition = "Sales Prediction is a regression and time-series forecasting workflow predicting future revenue or unit volume from historical lags, moving averages, calendar seasonality, and promotional spend.",
      detailedExplanation = "Time-ordered sales must NEVER be randomly shuffled (`train_test_split(..., shuffle=False)`). Engineer lag features (`sales_t-1`, `rolling_3m_mean`), fit an autoregressive / linear trend model on earlier months, and validate strictly on the most recent future months using MAE and **MAPE** (Mean Absolute Percentage Error).",
      importantConcepts = listOf(
        "Chronological Split Only: Train on months `1..N-k`, Test on future months `N-k+1..N`.",
        "Time-Series Features: Lag values (`t-1`), Rolling Moving Averages, Month/Holiday flags.",
        "MAPE Formula: `(1/N) * sum(|actual - pred| / actual) * 100%`."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Trend + Autoregressive Lags", "Linear/Tree regressors predicting `y_t` from `t` and `y_{t-1}`."),
        MLClassificationItem("Classical Time-Series (ARIMA / Prophet)", "Decomposes Trend + Seasonality + Holiday spikes.")
      ),
      syntax = """df["lag_1"] = df["sales"].shift(1)
df["roll_3"] = df["sales"].shift(1).rolling(3).mean()  # shift(1) avoids leakage!""",
      exampleSummary = "Forecast monthly revenue using a Linear Trend model on past months and evaluate MAPE + next-month forecast.",
      workingProgram = """months = [1, 2, 3, 4, 5, 6]
sales = [100, 112, 118, 130, 142, 150]

# Chronological split: Train = Months 1..4, Test = Months 5..6
train_x, train_y = months[:4], sales[:4]
test_x, test_y   = months[4:], sales[4:]

xm = sum(train_x) / len(train_x)
ym = sum(train_y) / len(train_y)
w = sum((x - xm)*(y - ym) for x, y in zip(train_x, train_y)) / sum((x - xm)**2 for x in train_x)
b = ym - w * xm

test_preds = [round(w * x + b, 2) for x in test_x]
mape = sum(abs(a - p) / a for a, p in zip(test_y, test_preds)) / len(test_y) * 100
forecast_m7 = round(w * 7 + b, 2)

print(f"Trend line: sales = {w:.2f}*month + {b:.2f}")
print("Test Months [5,6] Actual vs Pred:", list(zip(test_y, test_preds)))
print(f"Test MAPE: {mape:.2f}% | Forecast Month 7: {forecast_m7}")""",
      sampleInput = "6 monthly revenue values split chronologically (1..4 Train, 5..6 Test)",
      expectedOutput = """Trend line: sales = 9.60*month + 91.00
Test Months [5,6] Actual vs Pred: [(142, 139.0), (150, 148.6)]
Test MAPE: 1.52% | Forecast Month 7: 158.2""",
      lineByLineExplanation = listOf(
        MLLineExplanation("months[:4], months[4:]", "Preserves strict chronological order—never leaks Month 5 or 6 into training."),
        MLLineExplanation("abs(a - p) / a", "Computes interpretable percentage miss MAPE = 1.52% on future months.")
      ),
      realWorldApplications = listOf(
        "Retail warehouse replenishment, SaaS ARR budgeting, staffing shift schedules"
      ),
      advantages = listOf(
        "Zero future leakage and intuitive MAPE error reporting"
      ),
      disadvantages = listOf(
        "Pure linear trend misses seasonal December holiday peaks unless month dummies / seasonality terms are added"
      ),
      importantPoints = listOf(
        "When building rolling averages (`rolling(3).mean()`), always `.shift(1)` first so today's target isn't leaked into today's feature!",
        "Beware MAPE blows up toward infinity if any month has `actual == 0`."
      ),
      practicePrograms = listOf(
        "Compute a 3-month Simple Moving Average forecast for Month 7 from `sales[-3:]` (`(130+142+150)/3 = 140.67`)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Why is standard shuffled 5-Fold Cross-Validation invalid for Sales Forecasting?",
          "Random shuffling lets future months (e.g., Month 10 & 11) train a model predicting Month 9—exploiting future trend/macro info unavailable in production. Use `TimeSeriesSplit` instead."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "When engineering a 3-day rolling sales average feature `rolling_mean_3d` to predict today's sales, what prevents target leakage?",
          listOf("Filling NaN with 0", "Shifting sales backward by 1 day (`shift(1)`) before `.rolling(3).mean()`", "Scaling with MinMaxScaler", "Random shuffling rows"),
          1,
          "`.shift(1)` excludes today's actual sales from its own input feature!"
        )
      )
    ),
    MLLesson(
      id = "ml_t_98", number = 98, module = MLModule.MODULE_11, level = MLLevel.ADVANCED,
      topicName = "Weather Data Prediction",
      introduction = "Weather sensors log temperature, humidity, wind, and barometric pressure hourly—ideal for building a multi-feature Rain Classifier.",
      definition = "Weather Data Prediction applies classification or regression models (Logistic Regression, Decision Trees, Gaussian Naive Bayes) to meteorological sensor features (`temperature, humidity, pressure`) to forecast rain probability or next-day temperature.",
      detailedExplanation = "High humidity (`>= 75%`) combined with falling barometric pressure (`< 1008 hPa`) strongly signals precipitation. Standardize atmospheric features (since Pressure sits near `1013` while Wind sits near `15`), train a classifier outputting rain probabilities, and evaluate using ROC-AUC / F1 Score across dry vs monsoon seasons.",
      importantConcepts = listOf(
        "Sensor Features: Temperature (C), Relative Humidity (%), Sea-Level Pressure (hPa), Wind Speed.",
        "Missing Sensor Readings: Forward-fill (`ffill`) or interpolate short gaps chronologically.",
        "Probability Output: Users expect '78% chance of rain', making `predict_proba` ideal."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Rain Occurrence Classification", "Predicts Binary Yes/No rain probability (`LogisticRegression` / `RandomForest`)."),
        MLClassificationItem("Temperature Forecasting", "Predicts next-day max temperature in Celsius (Regression).")
      ),
      syntax = """clf = make_pipeline(StandardScaler(), LogisticRegression()).fit(X_train, y_train)
rain_prob = clf.predict_proba([[24.0, 88.0, 1003.0]])[:, 1]""",
      exampleSummary = "Classify meteorological readings `[temp_c, humidity_pct, pressure_hpa]` into Rain probabilities and compute F1.",
      workingProgram = """import math

def predict_rain_prob(temp, humidity, pressure):
    # Logistic boundary learned from humidity(+) and pressure(-) anomalies
    z = 0.12 * (humidity - 72.0) - 0.35 * (pressure - 1010.0) - 0.05 * (temp - 25.0)
    return 1.0 / (1.0 + math.exp(-z))

weather_log = [
    (22, 88, 1004, 1),
    (31, 45, 1018, 0),
    (24, 80, 1006, 1),
    (29, 55, 1015, 0)
]

tp = fp = fn = 0
for t, h, p, actual in weather_log:
    prob = predict_rain_prob(t, h, p)
    pred = 1 if prob >= 0.5 else 0
    if actual == 1 and pred == 1: tp += 1
    elif actual == 0 and pred == 1: fp += 1
    elif actual == 1 and pred == 0: fn += 1
    print(f"T={t}C, Hum={h}%, P={p}hPa -> P(Rain)={prob:.4f}, Pred={pred}, Actual={actual}")

f1 = (2 * tp) / (2 * tp + fp + fn)
print(f"Weather Classifier F1 Score: {f1:.2f}")""",
      sampleInput = "4 weather station records [Temp, Humidity, Pressure, ActualRain]",
      expectedOutput = """T=22C, Hum=88%, P=1004hPa -> P(Rain)=0.9848, Pred=1, Actual=1
T=31C, Hum=45%, P=1018hPa -> P(Rain)=0.0018, Pred=0, Actual=0
T=24C, Hum=80%, P=1006hPa -> P(Rain)=0.9176, Pred=1, Actual=1
T=29C, Hum=55%, P=1015hPa -> P(Rain)=0.0182, Pred=0, Actual=0
Weather Classifier F1 Score: 1.00""",
      lineByLineExplanation = listOf(
        MLLineExplanation("0.12*(humidity-72) - 0.35*(pressure-1010)", "Captures physical meteorology: high humidity + low pressure sharply increases rain odds."),
        MLLineExplanation("1.0 / (1.0 + math.exp(-z))", "Produces smooth 0–100% weather rain probabilities.")
      ),
      realWorldApplications = listOf(
        "Smart agriculture irrigation scheduling, aviation visibility alerts, renewable solar/wind grid load forecasts"
      ),
      advantages = listOf(
        "Calibrated probability forecasts let farmers set custom risk thresholds"
      ),
      disadvantages = listOf(
        "Sensor drift and regional micro-climates degrade accuracy without periodic recalibration"
      ),
      importantPoints = listOf(
        "Use chronological train-test splits across seasons so winter/monsoon transitions test realistically.",
        "Evaluate probabilistic calibration with **Brier Score** (`mean((y - prob)^2)`) alongside F1."
      ),
      practicePrograms = listOf(
        "Evaluate `predict_rain_prob(27, 74, 1009)` borderline reading."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "Which metric checks whether predicted rain probabilities like `0.70` actually rain 70% of the time?",
          "**Brier Score** (`mean((y_true - y_prob)^2)`, lower is better) and **Calibration Curves** measure how accurately predicted probabilities match empirical frequencies."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Why is Forward-Fill (`df.ffill()`) often preferred over shuffling or global mean imputation for missing hourly weather sensor gaps?",
          listOf("Weather changes gradually hour-by-hour, preserving chronological continuity without leaking future readings", "Forward-fill normalizes temperatures to [0, 1]", "Global mean predicts rain better", "It converts Celsius to Fahrenheit"),
          0,
          "Adjacent previous-hour measurements reflect local temperature/pressure smoothly without peeking into the future."
        )
      )
    ),
    MLLesson(
      id = "ml_t_99", number = 99, module = MLModule.MODULE_11, level = MLLevel.ADVANCED,
      topicName = "Loan Approval Prediction",
      introduction = "Banks evaluate income, credit history, debt load, and employment stability to decide loan eligibility—balancing approval revenue against costly loan defaults.",
      definition = "Loan Approval Prediction is a supervised binary classification pipeline integrating heterogeneous tabular preprocessing (median imputation, category encoding, feature scaling, DTI ratio engineering) with calibrated classifiers like Logistic Regression or Gradient Boosting.",
      detailedExplanation = "Banking datasets blend numeric columns (`income, loan_amount, credit_score`) with categorical fields (`education, property_area`), missing entries, and asymmetric error costs: approving a bad defaulter (**False Positive** for 'Approve') loses thousands of dollars! Wrap `SimpleImputer`, `OneHotEncoder`, and `StandardScaler` inside a `ColumnTransformer` + `Pipeline`, optimize Precision/F1, and inspect Feature Importance for regulatory fairness.",
      importantConcepts = listOf(
        "Mixed Data Pipeline: `ColumnTransformer` for separate Numeric vs Categorical preprocessing.",
        "Domain Feature: `EMI_to_Income` or `Debt_to_Income (DTI)`.",
        "Cost-Sensitive Thresholding: Tune cutoff probability based on default loss vs interest profit."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Interpretable Scorecard (Logistic Regression)", "Satisfies strict banking explainability regulations ('reason codes' for denial)."),
        MLClassificationItem("Tree Ensembles + SHAP", "Higher predictive lift while explaining per-applicant factors via SHAP values.")
      ),
      syntax = """pre = ColumnTransformer([
    ("num", make_pipeline(SimpleImputer(strategy="median"), StandardScaler()), num_cols),
    ("cat", make_pipeline(SimpleImputer(strategy="most_frequent"), OneHotEncoder(handle_unknown="ignore")), cat_cols)
])""",
      exampleSummary = "Score loan applications end-to-end by computing Debt-to-Income ratios and a weighted creditworthiness classifier.",
      workingProgram = """import math

applicants = [
    {"id": "L1", "income": 90000, "loan": 22500, "credit": 760, "history": 1},
    {"id": "L2", "income": 40000, "loan": 32000, "credit": 580, "history": 0},
    {"id": "L3", "income": 65000, "loan": 26000, "credit": 710, "history": 1}
]

for a in applicants:
    dti = a["loan"] / a["income"]
    score_z = 2.0 * a["history"] + 0.015 * (a["credit"] - 650) - 3.0 * (dti - 0.4) - 0.5
    prob_approve = 1.0 / (1.0 + math.exp(-score_z))
    decision = "APPROVED" if prob_approve >= 0.6 else "REJECTED"
    print(f"{a['id']}: DTI={dti:.2f}, Credit={a['credit']} -> P(Approve)={prob_approve:.4f} -> {decision}")""",
      sampleInput = "3 loan applications with income, loan amount, credit score, and repayment history",
      expectedOutput = """L1: DTI=0.25, Credit=760 -> P(Approve)=0.9734 -> APPROVED
L2: DTI=0.80, Credit=580 -> P(Approve)=0.0601 -> REJECTED
L3: DTI=0.40, Credit=710 -> P(Approve)=0.9168 -> APPROVED""",
      lineByLineExplanation = listOf(
        MLLineExplanation("dti = a['loan'] / a['income']", "Engineers primary affordability ratio (`0.25` healthy vs `0.80` risky)."),
        MLLineExplanation("prob_approve >= 0.6", "Applies a stricter 0.60 risk threshold to guard against costly loan defaults.")
      ),
      realWorldApplications = listOf(
        "Instant digital personal loan underwriting and credit-line limit sizing"
      ),
      advantages = listOf(
        "Consistent, auditable scoring criteria free from manual loan-officer fatigue"
      ),
      disadvantages = listOf(
        "Protected demographic attributes (gender/race/zip proxies) must be audited carefully for fairness compliance"
      ),
      importantPoints = listOf(
        "NEVER include protected discrimination attributes; audit disparate impact across groups.",
        "Always bundle `ColumnTransformer` + Classifier inside one `Pipeline` so missing production fields impute identically."
      ),
      practicePrograms = listOf(
        "Add `Null` handling: if `history` is missing, safely impute `0` (conservative prior)."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "How does `ColumnTransformer` prevent bugs in heterogeneous pipelines like Loan Approval?",
          "`ColumnTransformer` applies numerical pipelines (Imputer + Scaler) strictly to numeric columns and categorical pipelines (Imputer + OneHotEncoder) strictly to text columns in parallel, outputting a clean combined matrix without manual indexing mistakes."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "In Loan Approval Prediction, what does a higher Debt-to-Income (DTI) ratio generally indicate?",
          listOf("Higher disposable savings", "Higher repayment burden and higher default risk", "Missing target variable", "Lower interest charges"),
          1,
          "Higher DTI means requested debt consumes a larger fraction of annual income, elevating default risk."
        )
      )
    ),
    MLLesson(
      id = "ml_t_100", number = 100, module = MLModule.MODULE_11, level = MLLevel.ADVANCED,
      topicName = "Student Performance Analysis",
      introduction = "For our capstone 100th topic, bring together EDA, Correlation Analysis, At-Risk Classification, and Performance Clustering into one unified Analytics + ML pipeline!",
      definition = "Student Performance Analysis is a comprehensive multi-task educational ML project combining descriptive EDA, score correlation discovery, Pass/Fail & At-Risk early warning prediction, and student learner-tier segmentation.",
      detailedExplanation = "Real ML teams rarely run one isolated model—they build integrated workflows: (1) Clean & summarize multi-subject student records, (2) Compute feature correlations (`attendance` and `assignments` vs `final_score`), (3) Classify early At-Risk students (`score < 60`) with high Recall so counselors can intervene early, and (4) Segment cohort study patterns for personalized mentoring.",
      importantConcepts = listOf(
        "Multi-Task Pipeline: EDA Summary + Correlation + Supervised Risk Classification + Cohort Tiering.",
        "High Recall for At-Risk Interventions: Catching struggling students early matters more than a mild extra tutor check.",
        "Actionable Insights: Pair predictions with top contributing factors (low attendance vs missed labs)."
      ),
      typesAndClassifications = listOf(
        MLClassificationItem("Descriptive Analytics (EDA)", "Mean, median, subject difficulty gaps, pass rates."),
        MLClassificationItem("Predictive Early Warning", "Flags at-risk students early via attendance, quiz scores, and assignment completion.")
      ),
      syntax = """# End-to-end summary + predictive risk flags:
summary = df.groupby("tier")[["attendance", "quiz_avg", "final_score"]].mean()
risk_probs = risk_pipeline.predict_proba(X_current)[:, 1]""",
      exampleSummary = "Execute a complete end-to-end Student Performance Analysis pipeline computing cohort stats, attendance correlation, and at-risk intervention alerts.",
      workingProgram = """import math

students = [
    {"name": "Ananya", "att": 95, "quiz": 88, "final": 91},
    {"name": "Karthik", "att": 62, "quiz": 54, "final": 55},
    {"name": "Meera",  "att": 82, "quiz": 76, "final": 79},
    {"name": "Rohan",  "att": 55, "quiz": 48, "final": 47},
    {"name": "Zoya",   "att": 90, "quiz": 84, "final": 88}
]

finals = [s["final"] for s in students]
atts = [s["att"] for s in students]
mean_f = sum(finals) / len(finals)
mean_a = sum(atts) / len(atts)

cov = sum((a - mean_a) * (f - mean_f) for a, f in zip(atts, finals))
std_a = math.sqrt(sum((a - mean_a)**2 for a in atts))
std_f = math.sqrt(sum((f - mean_f)**2 for f in finals))
corr_att_final = cov / (std_a * std_f)

at_risk = [s["name"] for s in students if s["final"] < 60]
print(f"Cohort Mean Score: {mean_f:.1f}, Pass Rate: {sum(f >= 60 for f in finals)}/{len(finals)}")
print(f"Pearson r(Attendance, Final): {corr_att_final:.4f}")
print("High-Priority At-Risk Alerts:", at_risk)""",
      sampleInput = "5 student performance records [name, attendance, quiz, final]",
      expectedOutput = """Cohort Mean Score: 72.0, Pass Rate: 3/5
Pearson r(Attendance, Final): 0.9984
High-Priority At-Risk Alerts: ['Karthik', 'Rohan']""",
      lineByLineExplanation = listOf(
        MLLineExplanation("cov / (std_a * std_f)", "Measures strong r = +0.9984 linear link between attendance and final exam performance."),
        MLLineExplanation("[s['name'] for s in students if s['final'] < 60]", "Identifies exact students needing early academic counseling.")
      ),
      realWorldApplications = listOf(
        "University retention early-warning platforms, personalized MOOC adaptive study nudges"
      ),
      advantages = listOf(
        "Unifies descriptive insights, correlation analysis, and actionable predictive alerts cleanly"
      ),
      disadvantages = listOf(
        "Predictive risk labels must guide supportive tutoring—never punitive automated grading"
      ),
      importantPoints = listOf(
        "Always check **Recall** for the At-Risk class so struggling learners aren't silently missed.",
        "Congratulations on completing all 100 topics—keep practicing with the 10 Projects, Practice problems, and Python Compiler!"
      ),
      practicePrograms = listOf(
        "Compute mean Quiz vs Final score improvement (`final - quiz`) across all 5 students."
      ),
      interviewQuestions = listOf(
        MLLessonInterviewQa(
          "In an Educational At-Risk Early Warning system, which classification metric should you maximize above a baseline Precision floor?",
          "**Recall (Sensitivity)** on the At-Risk class—missing a student heading toward dropout/failure costs far more than offering an extra check-in session to a borderline passing student."
        )
      ),
      mcqs = listOf(
        MLLessonMcq(
          "Which metric measures how strongly Attendance % correlates linearly with Final Exam marks in Exploratory Analysis?",
          listOf("Gini Impurity", "Pearson Correlation Coefficient (r)", "Euclidean Cluster Inertia", "Hamming Distance"),
          1,
          "Pearson correlation `r` in `[-1, +1]` quantifies linear association strength and direction between two continuous metrics."
        )
      )
    )
  )
}
