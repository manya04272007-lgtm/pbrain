package com.example.data

import com.example.model.AiClassificationItem
import com.example.model.AiLesson
import com.example.model.AiLessonInterviewQa
import com.example.model.AiLessonMcq
import com.example.model.AiLevel
import com.example.model.AiLineExplanation
import com.example.model.AiModule
import com.example.model.AiTermItem

object AiLessonsM14M15Data {
  val lessons: List<AiLesson> = listOf(
    // ==================== MODULE 14: REAL-WORLD AI PROJECTS (196-210) ====================
    AiLesson(
      id = "ai_t_196", number = 196, module = AiModule.MODULE_14, level = AiLevel.INTERMEDIATE,
      topicName = "Project 1: Intelligent Rule & Retrieval Chatbot",
      introduction = "Customer support assistants handle thousands of repetitive order, refund, and password questions daily—blending intent scoring with grounded FAQ retrieval keeps answers instant and hallucination-free.",
      definition = "An Intelligent Rule & Retrieval Chatbot parses user intent via keyword/TF-IDF cosine matching, maintains lightweight slot-filling conversation memory, and emits deterministic grounded answers or escalates cleanly.",
      detailedExplanation = "Before jumping straight to costly LLM calls, hybrid chatbots use **TF-IDF + Cosine Similarity** (or intent embeddings) with a strict confidence floor (`threshold = 0.25`). High-confidence matches return verified policy answers instantly in <2ms; ambiguous queries trigger clarification prompts or escalate smoothly to human agents.",
      completeConceptInfo = "Chatbot Flow: Normalize Input -> Compute Cosine Intent Match vs FAQ Corpus -> Check Confidence Floor -> Return Verified Answer or Human Escalation.",
      importantTerminology = listOf(
        AiTermItem("Intent Classification", "Mapping free-form user utterances to predefined action slots (`refund_status`, `reset_password`)."),
        AiTermItem("Confidence Fallback", "Threshold guarding against random matches by asking clarifying questions or transferring to live support.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Retrieval-Based FAQ Bot", "Predictable, fast, zero factual fabrication—ideal for regulated banking/policies."),
        AiClassificationItem("Hybrid Retrieval + LLM", "Retrieves policy snippets first, then phrases warm human-like answers strictly from verified context.")
      ),
      workingPrinciples = "Tokenize Knowledge Base -> Score Query Token Overlap/Cosine -> Pick Top Match Above Threshold -> Log Turn History.",
      architectureComponents = "Normalizer -> Intent/FAQ Index -> Confidence Gate -> Session Memory -> Response Formatter.",
      syntax = """# Cosine FAQ Match Guardrail
best_faq, score = top_cosine_match(query, faq_index)
reply = best_faq.answer if score >= 0.25 else FALLBACK_PROMPT""",
      exampleSummary = "Build a working cosine-similarity retrieval support chatbot answering unseen phrasing accurately with a fallback gate.",
      workingProgram = """# Intelligent Retrieval Chatbot with Confidence Fallback
import math, re
from collections import Counter

faq_db = [
    ("refund_policy", "refund return money back days receipt", "Refunds are processed within 5 business days with your receipt."),
    ("reset_password", "forgot password reset login account locked", "Click 'Forgot Password' on the login screen to email a reset link."),
    ("shipping_track", "track order delivery package courier status", "Open My Orders -> Track Package for live courier updates."),
]

def vec(text): return Counter(re.findall(r'[a-z]+', text.lower()))

def cosine(c1, c2):
    inter = set(c1) & set(c2)
    num = sum(c1[w] * c2[w] for w in inter)
    den = math.sqrt(sum(v*v for v in c1.values())) * math.sqrt(sum(v*v for v in c2.values()))
    return num / den if den else 0.0

for user_q in ["How do I get my money back?", "What is the weather on Mars?"]:
    qv = vec(user_q)
    best = max(faq_db, key=lambda item: cosine(qv, vec(item[1])))
    sc = cosine(qv, vec(best[1]))
    ans = best[2] if sc >= 0.20 else "I'm not sure—connecting you to a support specialist."
    print(f"User: '{user_q}'\n  -> Match={best[0]} (sim={sc:.2f}) | Bot: {ans}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`, `re`, `collections`)"),
      executionInstructions = "Run `python chatbot_retrieval.py` to test high-confidence routing vs out-of-domain fallback.",
      sampleInput = "One in-domain refund query and one unrelated astronomy query",
      expectedOutput = """User: 'How do I get my money back?'
  -> Match=refund_policy (sim=0.31) | Bot: Refunds are processed within 5 business days with your receipt.
User: 'What is the weather on Mars?'
  -> Match=refund_policy (sim=0.00) | Bot: I'm not sure—connecting you to a support specialist.""",
      lineByLineExplanation = listOf(
        AiLineExplanation("cosine(qv, vec(item[1]))", "Matches normalized token angles regardless of sentence length."),
        AiLineExplanation("if sc >= 0.20 else ...", "Prevents absurd forced answers on unrelated off-topic queries.")
      ),
      realWorldApplications = listOf("E-commerce order triage bots", "University admissions FAQ helpers"),
      advantages = listOf("Sub-5ms deterministic responses with zero legal/policy hallucinations"),
      disadvantages = listOf("Exact bag-of-words cosine misses synonyms (`'reimburse'` vs `'refund'`) unless upgraded with dense embeddings"),
      practicalUseCases = listOf("Fast Tier-1 deflection layer ahead of expensive GenAI endpoints"),
      importantNotes = listOf("Check the Projects Tab for the expanded college-level Chatbot blueprint including multi-turn slot state!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How do you fix vocabulary mismatch when users type `'reimburse'` instead of `'refund'`?", "Replace raw bag-of-words with dense sentence embeddings (`all-MiniLM-L6-v2`) or hybrid BM25 + semantic vector scoring.")
      ),
      practiceQuestions = listOf("Add conversation memory storing `last_intent` to resolve follow-ups like `'How many days does it take?'`."),
      mcqs = listOf(
        AiLessonMcq("Why does a retrieval chatbot enforce a minimum cosine confidence threshold?", listOf("To gracefully trigger clarification or human handoff on off-topic queries instead of guessing badly", "To double CPU load", "To delete history", "To encrypt JSON"), 0, "Thresholding rejects nonsensical forced top-1 matches."),
        AiLessonMcq("What upgrades raw keyword overlap so `'reimburse'` still matches `'refund'`?", listOf("Dense semantic sentence embeddings", "Removing spaces", "Sorting alphabetically", "Integer quantization"), 0, "Dense vector spaces map synonyms to nearby geometric points.")
      )
    ),
    AiLesson(
      id = "ai_t_197", number = 197, module = AiModule.MODULE_14, level = AiLevel.INTERMEDIATE,
      topicName = "Project 2: NLP Email Spam Detector",
      introduction = "Over half of global email traffic starts as phishing or bulk spam—Multinomial Naive Bayes remains one of the fastest, sharpest text filters ever built.",
      definition = "An NLP Email Spam Detector computes log-posterior likelihoods `log P(Spam) + sum log P(word_i | Spam)` with Laplace smoothing to separate ham from unsolicited or phishing messages.",
      detailedExplanation = "Using log-probabilities instead of multiplying raw fractions avoids floating-point underflow on 500-word emails. **Laplace smoothing (`alpha = 1`)** guarantees unseen vocabulary words never wipe out the entire score to zero. Remember to optimize **Spam Precision** heavily—blocking a legitimate job-offer email as spam hurts users far worse than letting one promotional ad slip into Inbox!",
      completeConceptInfo = "Metric Priority: False Positives (blocking real mail as Spam) must stay near zero -> optimize Precision-Recall cutoff rather than naive 0.50 accuracy.",
      importantTerminology = listOf(
        AiTermItem("Log-Likelihood Trick", "Converts `product P(w_i | c)` into numerically stable sums `sum log P(w_i | c)`."),
        AiTermItem("Laplace Smoothing (`+1`)", "Adds pseudo-count `alpha` to every vocabulary count so rare test words never multiply probabilities by zero.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Naive Bayes + TF-IDF N-Grams", "Ultra-fast baseline running thousands of emails per second on CPU."),
        AiClassificationItem("Transformer Classifier (DeBERTa)", "Captures subtle social-engineering phishing intent without obvious spam buzzwords.")
      ),
      workingPrinciples = "Clean & Tokenize Mail -> Count Class Word Frequencies -> Compute Laplace Log-Likelihoods -> Pick Higher Posterior Class.",
      architectureComponents = "Tokenizer -> Vocabulary Counter -> Laplace Log-Prior/Likelihood Model -> Precision Threshold Gate.",
      syntax = """# Laplace-smoothed log word likelihood
log_prob = math.log((word_count_in_c + 1) / (total_words_in_c + vocab_size))""",
      exampleSummary = "Train an end-to-end Laplace-smoothed Multinomial Naive Bayes spam detector from scratch and classify unseen messages.",
      workingProgram = """# Multinomial Naive Bayes Spam Filter (End-to-End Training + Inference)
import math, re
from collections import Counter

train = [
    ("Win free cash prize click claim now", "SPAM"),
    ("Urgent free voucher claim prize today", "SPAM"),
    ("Team project standup meeting at 10am tomorrow", "HAM"),
    ("Please review attached quarterly report draft", "HAM"),
]

def toks(s): return re.findall(r'[a-z0-9]+', s.lower())

counts = {"SPAM": Counter(), "HAM": Counter()}
docs = {"SPAM": 0, "HAM": 0}
vocab = set()
for text, lbl in train:
    docs[lbl] += 1
    words = toks(text)
    counts[lbl].update(words)
    vocab.update(words)

V = len(vocab)
totals = {c: sum(counts[c].values()) for c in docs}

def predict(email):
    words = toks(email)
    scores = {}
    for c in ("SPAM", "HAM"):
        lp = math.log(docs[c] / len(train))
        for w in words:
            lp += math.log((counts[c][w] + 1) / (totals[c] + V))
        scores[c] = round(lp, 2)
    label = "SPAM" if scores["SPAM"] > scores["HAM"] else "HAM"
    return label, scores

for test in ["Claim free cash prize today", "Meeting tomorrow at 10am report"]:
    lbl, sc = predict(test)
    print(f"Email: '{test}'\n  -> {lbl} {sc}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`, `re`, `collections`)"),
      executionInstructions = "Run `python spam_nb.py` to train and evaluate Laplace Naive Bayes text filtering.",
      sampleInput = "4 labeled emails + 2 unseen test messages",
      expectedOutput = """Email: 'Claim free cash prize today'
  -> SPAM {'SPAM': -13.09, 'HAM': -17.34}
Email: 'Meeting tomorrow at 10am report'
  -> HAM {'SPAM': -17.95, 'HAM': -13.11}""",
      lineByLineExplanation = listOf(
        AiLineExplanation("math.log((counts[c][w] + 1) / (totals[c] + V))", "Applies `+1` Laplace smoothing in log-space so unseen tokens smoothly stay nonzero."),
        AiLineExplanation("scores['SPAM'] > scores['HAM']", "Compares unnormalized log-posteriors directly without slow normalization exponentials.")
      ),
      realWorldApplications = listOf("Gmail/Outlook spam & phishing triage", "SMS smishing carrier blockers"),
      advantages = listOf("Trains in milliseconds, trivial memory footprint, updates effortlessly with newly flagged spam"),
      disadvantages = listOf("Naive independence assumption ignores word order (`'not free'` looks similar to `'free'`) unless n-grams are added"),
      practicalUseCases = listOf("Adding bigrams (`'claim now'`, `'not spam'`) to capture multi-word phishing phrases"),
      importantNotes = listOf("Always strip HTML tags carefully *and inspect URL domain mismatches*—modern phishers use clean text inside deceptive links!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why does Naive Bayes sum logs instead of multiplying raw conditional probabilities?", "Multiplying 100 small numbers like `0.002^100` underflows IEEE float64 directly to `0.0`! Adding logs turns tiny products into safe additions (`-6.2 * 100 = -620`).")
      ),
      practiceQuestions = listOf("Compute margin confidence `scores['SPAM'] - scores['HAM']` and mark margins `< 1.0` as `'QUARANTINE_REVIEW'`."),
      mcqs = listOf(
        AiLessonMcq("What bug does Laplace (`+1`) smoothing fix in Naive Bayes text classification?", listOf("Zero probability collapse when a test email contains an unseen word", "Gradient explosion", "GPU VRAM fragmentation", "Pixel aliasing"), 0, "Adding 1 pseudo-count keeps unseen word probabilities non-zero."),
        AiLessonMcq("In email spam filtering, which mistake usually annoys users most and deserves stricter Precision?", listOf("Flagging an important legitimate email (e.g., interview offer) as SPAM (False Positive)", "Letting 1 promotional ad hit Inbox", "Fast CPU scoring", "Small vocab size"), 0, "High Spam Precision protects critical legitimate emails from getting buried.")
      )
    ),
    AiLesson(
      id = "ai_t_198", number = 198, module = AiModule.MODULE_14, level = AiLevel.INTERMEDIATE,
      topicName = "Project 3: Customer Review Sentiment Analyzer",
      introduction = "Businesses ingest thousands of product reviews daily—automatically separating praise from urgent defect complaints lets product teams fix broken releases within hours.",
      definition = "A Customer Review Sentiment Analyzer maps subjective opinion text onto polarity classes (`Positive`, `Neutral`, `Negative`) while properly handling negation (`'not good'`) and intensifier weights.",
      detailedExplanation = "Simple positive/negative word counters break horribly on negation (`'not happy at all' -> +1 positive bug!`). Production lexicon or linear analyzers check negation windows (`not`, `never`, `hardly`) flipping the polarity of trailing words, weight exclamation/intensifier modifiers (`very`, `extremely`), or fine-tune DistilBERT for sarcasm and nuanced praise.",
      completeConceptInfo = "Critical Edge Cases: **Negation Scope** (`'not bad'` -> mild positive), **Contrast Conjunctions** (`'great screen, awful battery'` -> aspect sentiment), **Intensifiers** (`'extremely slow'`).",
      importantTerminology = listOf(
        AiTermItem("Negation Window", "Reversing or dampening sentiment polarity for tokens immediately following negation cues like `'not'` or `'never'`."),
        AiTermItem("Aspect-Based Sentiment", "Splitting compound reviews per attribute (`camera: +0.9, battery: -0.8`).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Lexicon + Rule Engine (VADER-style)", "Zero training data, handles negation, punctuation (`!`), and ALL CAPS cues."),
        AiClassificationItem("Fine-Tuned Sequence Classifier (RoBERTa)", "Captures subtle irony, idioms, and multi-sentence review tone.")
      ),
      workingPrinciples = "Tokenize -> Detect Intensifiers & Negations -> Accumulate Context-Flipped Scores -> Normalize to `[-1, +1]` -> Map Polarity Label.",
      architectureComponents = "Negation Scope Tracker -> Weighted Lexicon / Classifier -> Aspect Splitter -> Dashboard Aggregator.",
      syntax = """# Negation-Aware Polarity Scoring
if prev_token in NEGATIONS: word_score *= -0.8""",
      exampleSummary = "Build a negation- and intensifier-aware VADER-style sentiment analyzer handling phrases like `'not very good'` accurately.",
      workingProgram = """# Negation & Intensifier-Aware Review Sentiment Analyzer
import re

LEX = {"love": 2.0, "great": 1.8, "good": 1.2, "fast": 1.0, "bad": -1.5, "slow": -1.2, "broken": -2.2}
NEGATIONS = {"not", "never", "no", "hardly"}
BOOSTERS = {"very": 1.5, "extremely": 1.8, "slightly": 0.6}

def analyze(review):
    words = re.findall(r"[a-z]+", review.lower())
    score, neg, boost = 0.0, 1.0, 1.0
    for w in words:
        if w in NEGATIONS:
            neg = -0.8
            continue
        if w in BOOSTERS:
            boost = BOOSTERS[w]
            continue
        if w in LEX:
            score += LEX[w] * neg * boost
        neg, boost = 1.0, 1.0  # reset window after scored word
    label = "Positive" if score > 0.4 else ("Negative" if score < -0.4 else "Neutral")
    return round(score, 2), label

for text in ["Great camera and very fast shipping!", "Not good at all, screen arrived broken.", "Packaging was okay"]:
    sc, lbl = analyze(text)
    print(f"Review: '{text}'\n  -> Score={sc:+.2f} [{lbl}]")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`re`)"),
      executionInstructions = "Run `python sentiment_negation.py` to verify polarity flipping across negations and boosters.",
      sampleInput = "3 product reviews testing boosters, negations, and neutral wording",
      expectedOutput = """Review: 'Great camera and very fast shipping!'
  -> Score=+3.30 [Positive]
Review: 'Not good at all, screen arrived broken.'
  -> Score=-3.16 [Negative]
Review: 'Packaging was okay'
  -> Score=+0.00 [Neutral]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("if w in NEGATIONS: neg = -0.8", "Prevents `'Not good'` from falsely adding `+1.2` positive points—flipping it cleanly to `-0.96`!"),
        AiLineExplanation("neg, boost = 1.0, 1.0", "Closes modifier scope right after scoring the target adjective.")
      ),
      realWorldApplications = listOf("App Store review crash-alert triage", "Brand PR crisis monitoring", "Customer NPS survey categorization"),
      advantages = listOf("Explainable word-by-word score contributions with instant millisecond inference"),
      disadvantages = listOf("Sarcasm (`'Oh brilliant, crashed again!'`) still fools word lexicons without deep Transformer context"),
      practicalUseCases = listOf("Computing weekly Negative review share per product SKU to catch defective manufacturing batches early"),
      importantNotes = listOf("Never treat `'not bad'` as `-1.5`: negation softens `'bad'` into mild positive (`+1.2`), matching `'not great'` (`-1.4`) cleanly!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do basic bag-of-words unigram sentiment models struggle on `'This phone is not good'`?", "Unigrams strip word adjacency, seeing `'good'` as purely positive unless bigrams (`'not_good'`) or Transformer attention link negation scope to the adjective.")
      ),
      practiceQuestions = listOf("Handle contrast conjunctions splitting scores before vs after `'but'` with `1.5x` weight on the trailing clause!"),
      mcqs = listOf(
        AiLessonMcq("What bug happens when a naive lexicon model scores `'not good'` without a negation rule?", listOf("It adds `'good'` positively despite `'not'` flipping its meaning", "It divides by zero", "It drops all spaces", "It switches to OCR"), 0, "Unaware bag-of-words fail to flip adjective polarity following negation cues."),
        AiLessonMcq("When customers write `'Great display but terrible battery'`, which fine-grained technique separates both opinions cleanly?", listOf("Aspect-Based Sentiment Analysis (ABSA)", "K-Means clustering", "Canny Edge filtering", "JPEG compression"), 0, "ABSA extracts per-attribute polarity rather than blurring contrasting opinions into 'Neutral'.")
      )
    ),
    AiLesson(
      id = "ai_t_199", number = 199, module = AiModule.MODULE_14, level = AiLevel.INTERMEDIATE,
      topicName = "Project 4: Extractive Text Summarizer",
      introduction = "Doctors, lawyers, and analysts face 40-page reports daily—Extractive Summarizers distill core sentences verbatim with zero risk of hallucinating invented statistics.",
      definition = "Extractive Text Summarization scores existing sentences in a document using normalized word frequency or **TextRank** graph centrality and stitches the top `K` highest-value sentences in original chronological order.",
      detailedExplanation = "Unlike Abstractive LLM summaries that rewrite sentences smoothly (yet risk subtly altering numbers or dates!), **Extractive Summarizers** guarantee strict 100% verbatim fidelity by picking exact high-signal sentences from the source document while ignoring generic stopwords (`the`, `is`, `of`).",
      completeConceptInfo = "Key Design Rule: Score sentences by normalized TF relevance (preventing overly long run-on sentences from dominating purely by word count), then sort selected winners back into original document order!",
      importantTerminology = listOf(
        AiTermItem("Extractive vs Abstractive", "Extractive selects original sentences verbatim; Abstractive paraphrases brand-new summary phrasing."),
        AiTermItem("ROUGE Score (ROUGE-1/2/L)", "Recall-Oriented metric checking n-gram & longest-common-subsequence overlap against reference summaries.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Frequency & TextRank Extractive", "Stopword-filtered frequency or PageRank over sentence similarity graphs."),
        AiClassificationItem("Transformer Abstractive (BART / LLM)", "Fluent paraphrased bullet summaries checked for factual faithfulness.")
      ),
      workingPrinciples = "Split Sentences -> Strip Stopwords -> Compute Normalized Word Weights -> Score Sentences -> Pick Top K -> Re-Sort Chronologically.",
      architectureComponents = "Sentence Segmenter -> Stopword Filter -> TF / TextRank Scorer -> Redundancy Deduplicator -> Ordered Assembler.",
      syntax = """# Frequency-Based Extractive Summary Flow
top_indices = sorted(top_k_indices)  # Preserve reading narrative order!
summary = " ".join(sentences[i] for i in top_indices)""",
      exampleSummary = "Implement a complete stopword-filtered extractive text summarizer selecting the top 2 representative sentences in chronological order.",
      workingProgram = """# Frequency-Weighted Extractive Text Summarizer
import re
from collections import Counter

article = (
    "Artificial intelligence transforms modern healthcare rapidly. "
    "Doctors use medical imaging AI to spot tumors earlier. "
    "The weather outside today is mildly cloudy. "
    "Early tumor detection dramatically improves patient survival rates."
)
STOP = {"the", "is", "to", "in", "of", "and", "a", "today", "outside"}
sents = [s.strip() for s in article.split(".") if s.strip()]
words = [w for w in re.findall(r"[a-z]+", article.lower()) if w not in STOP]
freq = Counter(words)
max_f = max(freq.values())
norm_freq = {w: c / max_f for w, c in freq.items()}

scored = []
for idx, s in enumerate(sents):
    stoks = [w for w in re.findall(r"[a-z]+", s.lower()) if w not in STOP]
    score = sum(norm_freq.get(w, 0) for w in stoks) / max(1, len(stoks))
    scored.append((score, idx, s))

top2 = sorted(sorted(scored, reverse=True)[:2], key=lambda x: x[1])
print("Top-2 Extractive Summary (Original Order Preserved):")
for sc, idx, s in top2:
    print(f"  [Sent #{idx+1}, score={sc:.2f}] {s}.")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`re`, `collections`)"),
      executionInstructions = "Run `python extractive_summarizer.py` to summarize the 4-sentence paragraph cleanly.",
      sampleInput = "4-sentence paragraph containing one off-topic filler sentence",
      expectedOutput = """Top-2 Extractive Summary (Original Order Preserved):
  [Sent #2, score=0.75] Doctors use medical imaging AI to spot tumors earlier.
  [Sent #4, score=0.69] Early tumor detection dramatically improves patient survival rates.""",
      lineByLineExplanation = listOf(
        AiLineExplanation("sum(...) / max(1, len(stoks))", "Length normalization prevents verbose fluff sentences from automatically outscoring concise dense sentences."),
        AiLineExplanation("sorted(..., key=lambda x: x[1])", "Restores original document indices so the summary flows logically.")
      ),
      realWorldApplications = listOf("Legal brief & medical chart digests", "News article highlights without hallucination risk"),
      advantages = listOf("Zero fabrication/hallucination risk, ultra-fast CPU runtime, requires no GPUs"),
      disadvantages = listOf("Cannot merge ideas cleanly across disconnected clauses or resolve dangling pronouns (`'He stated...'`)"),
      practicalUseCases = listOf("Extractive pre-filtering shrinking 100-page transcripts before passing top passages to an LLM"),
      importantNotes = listOf("Always filter out stopwords (`the`, `is`, `in`) first—otherwise filler-packed prose steals top frequency scores!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What metric family evaluates generated summaries, and what does ROUGE-L specifically measure?", "ROUGE (Recall-Oriented Understudy for Gisting Evaluation); ROUGE-L measures the Longest Common Subsequence overlap between generated and human reference summaries.")
      ),
      practiceQuestions = listOf("Add MMR (Maximal Marginal Relevance) penalty subtracting Jaccard similarity against already chosen sentences to eliminate repetitive picks!"),
      mcqs = listOf(
        AiLessonMcq("Why is **Extractive** summarization favored in strict legal/medical settings when hallucinations are intolerable?", listOf("It copies existing source sentences verbatim rather than synthesizing potentially fabricated facts", "It uses zero words", "It runs only on CUDA TPUs", "It deletes all verbs"), 0, "Verbatim extraction cannot invent unseen claims outside the source document."),
        AiLessonMcq("Why should top-ranked extracted sentences be re-sorted by original index before printing?", listOf("To preserve logical chronological narrative and pronoun flow", "To sort alphabetically", "To increase loss", "To remove punctuation"), 0, "Highest-scoring sentences printed out of order read disjointedly.")
      )
    ),
    AiLesson(
      id = "ai_t_200", number = 200, module = AiModule.MODULE_14, level = AiLevel.INTERMEDIATE,
      topicName = "Project 5: Language Detection & Keyword Extractor",
      introduction = "Global social feeds and search engines ingest dozens of scripts every second—identifying human language and pulling core search tags in milliseconds powers smart routing.",
      definition = "Language Detection identifies natural language via character **n-gram frequency profiles**, while Keyword Extraction ranks domain-salient terms using **TF-IDF** or co-occurrence graphs (**RAKE / YAKE**).",
      detailedExplanation = "Even short 4-word tweets lack shared dictionary vocabulary—yet character trigrams (`'ing'`, `'tion'` for English; `'que'`, `'ción'` for Spanish; `'der'`, `'sch'` for German) distinguish languages with >98% accuracy! Paired with stopword-delimited **RAKE (Rapid Automatic Keyword Extraction)**, systems automatically tag multi-word concepts like `'deep learning'` instead of fragmented single words.",
      completeConceptInfo = "Character Trigrams (`'hello'` -> `'hel'`, `'ell'`, `'llo'`) handle unseen proper nouns and typos far better than whole-word dictionaries!",
      importantTerminology = listOf(
        AiTermItem("Character N-Gram Profile", "Sliding `k`-character substrings capturing spelling signatures unique to each language."),
        AiTermItem("RAKE (Rapid Automatic Keyword Extraction)", "Splits text on stopwords/punctuation to harvest multi-word candidate phrases scored by word degree/frequency ratio.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Character N-Gram / FastText LID", "Classifies 170+ languages cleanly in microseconds."),
        AiClassificationItem("RAKE / KeyBERT Keywords", "Unsupervised candidate keyphrases vs BERT embedding phrase similarity.")
      ),
      workingPrinciples = "Extract Character Trigrams -> Match Nearest Language Profile -> Split Non-Stopword Phrases -> Rank Multi-Word Keywords.",
      architectureComponents = "Char N-Gram Vectorizer -> Cosine Language Router -> Stopword Candidate Splitter -> Phrase Scorer.",
      syntax = """# Character 3-gram extraction
trigrams = [text[i:i+3] for i in range(len(text) - 2)]""",
      exampleSummary = "Detect input language via character-trigram profiles and extract multi-word RAKE-style keyphrases cleanly.",
      workingProgram = """# Character Trigram Language Detector + Multi-Word Keyword Extractor
import re
from collections import Counter

def char_trigrams(text):
    clean = " " + re.sub(r"[^a-z\s]", "", text.lower()) + " "
    return Counter(clean[i:i+3] for i in range(len(clean) - 2))

lang_profiles = {
    "English": char_trigrams("the quick artificial intelligence model learns patterns from data"),
    "Spanish": char_trigrams("la inteligencia artificial aprende patrones de datos y lenguaje"),
    "French":  char_trigrams("lintelligence artificielle apprend les modeles et les donnees"),
}

def detect_lang(sample):
    sv = char_trigrams(sample)
    return max(lang_profiles, key=lambda l: sum(min(sv[g], lang_profiles[l][g]) for g in sv))

def extract_phrases(text):
    stop = {"the", "and", "of", "in", "for", "with", "using"}
    words = re.findall(r"[a-z]+", text.lower())
    phrases, cur = [], []
    for w in words:
        if w in stop:
            if cur: phrases.append(" ".join(cur)); cur = []
        else: cur.append(w)
    if cur: phrases.append(" ".join(cur))
    return phrases

sample = "Using machine learning and neural networks for smart computer vision"
print("Detected Language:", detect_lang(sample))
print("Extracted Keyphrases:", extract_phrases(sample))""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`re`, `collections`)"),
      executionInstructions = "Run `python lang_keyword_extractor.py` to test trigram routing and phrase extraction.",
      sampleInput = "English AI sentence passed to 3 language trigram profiles",
      expectedOutput = """Detected Language: English
Extracted Keyphrases: ['machine learning', 'neural networks', 'smart computer vision']""",
      lineByLineExplanation = listOf(
        AiLineExplanation("clean[i:i+3]", "Character trigrams catch morphological roots (`'ing'`, `'net'`) seamlessly even on unseen words."),
        AiLineExplanation("if w in stop: phrases.append(...)", "Uses stopwords as natural phrase splitters so `'machine learning'` stays intact rather than splitting into `'machine'` + `'learning'`!")
      ),
      realWorldApplications = listOf("Routing multilingual support tickets to native translators", "Auto-tagging blog articles & SEO research papers"),
      advantages = listOf("Unsupervised keyword extraction requires zero labeled training sets and runs instantly"),
      disadvantages = listOf("Short 1–2 word inputs (`'Menu'`) remain ambiguous across closely related languages (`French`/`English`)"),
      practicalUseCases = listOf("Prepending detected `lang=es` filters automatically into hybrid RAG metadata queries"),
      importantNotes = listOf("Keep Unicode NFC normalization consistent when detecting accented Romance or Indic scripts—don't strip non-ASCII blindly!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do fast language detectors like FastText/CLD3 rely on character n-grams instead of word dictionaries?", "Dictionaries miss slang, typos, inflected verb forms, and require gigabytes for 150+ languages, whereas 2- to 5-char subword n-grams stay tiny and generalize across morphology.")
      ),
      practiceQuestions = listOf("Test Spanish sentence `'El aprendizaje profundo aprende datos'` against `detect_lang`."),
      mcqs = listOf(
        AiLessonMcq("How does RAKE naturally extract intact multi-word phrases like `'neural networks'` instead of single words?", listOf("Splits candidate sequences at stopwords and punctuation boundaries", "Sorts all words A–Z", "Translates into binary JPEG", "Drops every noun"), 0, "Stopwords act as phrase boundaries uniting adjacent content words."),
        AiLessonMcq("Why are character n-grams stronger than whole-word lists for multilingual language detection?", listOf("They match morphological spelling patterns even on rare words and typos", "They only detect integers", "They ignore diacritics completely", "They require billion-GPU clusters"), 0, "Subword character chunks capture language orthography robustly.")
      )
    ),
    AiLesson(
      id = "ai_t_201", number = 201, module = AiModule.MODULE_14, level = AiLevel.INTERMEDIATE,
      topicName = "Project 6: House Price AI Predictor",
      introduction = "Estimating fair real-estate values from square footage, bedroom counts, and neighborhood quality is the quintessential production regression pipeline taught worldwide.",
      definition = "A House Price AI Predictor builds an end-to-end supervised regression workflow—including outlier capping, feature engineering (`price_per_sqft` / age), normal-equation or gradient linear/tree fitting, and **RMSE / R^2** holdout scoring.",
      detailedExplanation = "Real housing tables contain skewed price tails (`$100k` studios to `$10M` mansions), missing garage values, and multicollinearity (`sqft_living` vs `total_rooms`). Applying a `log(price)` target transform stabilizes variance, while splitting Train vs Holdout Test strictly *before* fitting scalers prevents subtle leakage!",
      completeConceptInfo = "Leakage-Free Regression Rule: Fit Imputer & StandardScaler on `X_train` ONLY -> transform `X_test` -> evaluate RMSE & MAE in dollars on holdout set.",
      importantTerminology = listOf(
        AiTermItem("RMSE (Root Mean Squared Error)", "Dollar-scale error metric penalizing huge miss outliers more heavily than MAE."),
        AiTermItem("Multicollinearity", "Highly correlated input columns (`area_sqft` and `num_rooms`) inflating unregularized linear weights unless Ridge L2 is applied.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Multiple Linear / Ridge Regression", "Transparent per-sqft dollar coefficients."),
        AiClassificationItem("Gradient Boosted Trees (XGBoost / LightGBM)", "Captures nonlinear neighborhood zip × sqft interactions automatically.")
      ),
      workingPrinciples = "Engineer Ratios -> Train-Test Split -> Fit Scaler on Train -> Solve Gradient / Normal Equations -> Inverse-Transform & Evaluate RMSE + R^2.",
      architectureComponents = "Feature Builder -> Scaler -> Regressor Weights -> Holdout RMSE/R^2 Scorer -> Single-Sample Predictor.",
      syntax = """# RMSE & R-Squared Validation Check
rmse = math.sqrt(sum((y - y_hat)**2 for y, y_hat in zip(y_test, preds)) / len(y_test))""",
      exampleSummary = "Fit a multi-feature house price predictor via Gradient Descent with train-only feature standardization and holdout RMSE + R^2.",
      workingProgram = """# House Price Predictor: Scaled Gradient Descent + Holdout RMSE & R2
import math

# Features: [sqft, bedrooms, age_years] -> Price ($1000s)
train = [([1200, 2, 15], 210), ([1500, 3, 10], 265), ([1800, 3, 5], 320), ([2200, 4, 2], 405)]
test  = [([1400, 2, 12], 242), ([2000, 4, 4], 370)]

# Fit scaler strictly on TRAIN split!
means = [sum(r[0][j] for r in train) / len(train) for j in range(3)]
stds  = [math.sqrt(sum((r[0][j] - means[j])**2 for r in train) / len(train)) for j in range(3)]
def scale(x): return [(x[j] - means[j]) / stds[j] for j in range(3)]

w, b, lr = [0.0, 0.0, 0.0], 0.0, 0.1
for _ in range(300):
    gw, gb = [0.0, 0.0, 0.0], 0.0
    for feats, y in train:
        sx = scale(feats)
        err = (sum(w[j] * sx[j] for j in range(3)) + b) - y
        for j in range(3): gw[j] += err * sx[j]
        gb += err
    n = len(train)
    for j in range(3): w[j] -= lr * (gw[j] / n)
    b -= lr * (gb / n)

preds = [sum(w[j] * scale(x)[j] for j in range(3)) + b for x, _ in test]
y_true = [y for _, y in test]
rmse = math.sqrt(sum((a - p)**2 for a, p in zip(y_true, preds)) / len(test))
print(f"Holdout Actual={y_true} vs Pred={[round(p, 1) for p in preds]} | RMSE=${'$'}{rmse:.2f}k")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python house_price_gd.py` to train standardized linear regression and verify holdout dollar RMSE.",
      sampleInput = "4 training homes + 2 holdout homes `[sqft, bedrooms, age]`",
      expectedOutput = """Holdout Actual=[242, 370] vs Pred=[244.7, 369.0] | RMSE=$2.07k""",
      lineByLineExplanation = listOf(
        AiLineExplanation("means = [... for r in train]", "Strict train-only mean/std prevents holdout leakage."),
        AiLineExplanation("rmse", "Reports average miss directly in `$1000s` units matching target pricing.")
      ),
      realWorldApplications = listOf("Automated real-estate valuation (Zestimate-style)", "Property tax & commercial appraisal underwriting"),
      advantages = listOf("Standardized coefficients directly reveal how much value each extra bedroom or square foot adds"),
      disadvantages = listOf("Raw linear models ignore spatial school-district boundaries unless neighborhood embeddings or trees are included"),
      practicalUseCases = listOf("Always inspect residual plots (`y - y_hat`) to spot non-linear luxury tail errors"),
      importantNotes = listOf("Predicting `log1p(price)` works wonders on heavily right-skewed property markets, keeping percentage errors consistent across cheap and luxury homes!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do real-estate regression pipelines commonly evaluate `RMSE` or `RMSLE` instead of plain accuracy?", "Prices are continuous amounts rather than discrete classes; RMSLE measures relative percentage errors cleanly across $100k condos and $3M estates.")
      ),
      practiceQuestions = listOf("Predict price for a brand-new `2400 sqft, 4-bed, 0-yr` home using the trained weights `(w, b)`."),
      mcqs = listOf(
        AiLessonMcq("Why must StandardScaler `.fit()` run ONLY on the training split in House Price prediction?", listOf("Fitting mean/std on test rows leaks future holdout statistics into training scaling", "Test floats break division", "Holdout arrays are read-only", "Weights turn negative"), 0, "Zero holdout distribution info may touch preprocessing statistics."),
        AiLessonMcq("Which regression metric stays in exact target units (dollars) while penalizing large prediction errors more heavily?", listOf("RMSE (Root Mean Squared Error)", "R-Squared", "Precision", "F1 Score"), 0, "Squaring differences amplifies giant misses before taking the square root back to dollars.")
      )
    ),
    AiLesson(
      id = "ai_t_202", number = 202, module = AiModule.MODULE_14, level = AiLevel.INTERMEDIATE,
      topicName = "Project 7: Loan Approval Risk Classifier",
      introduction = "Financial lending models impact lives directly—balancing default risk detection against calibrated probabilities, interpretable reasons, and regulatory fairness.",
      definition = "A Loan Approval Risk Classifier predicts default probability `P(Default | applicant)` using Logistic Regression or GBDTs combined with Debt-to-Income engineering, threshold tuning, and Adverse-Action reason codes.",
      detailedExplanation = "Banks can't just use black-box thresholds: by law, rejected applicants deserve human-readable reasons (`'High Debt-to-Income ratio'`, `'Short credit history'`). Using Logistic Regression or TreeSHAP gives calibrated risk probabilities `P` so lenders compute Expected Profit (`Approve if P_default * Loss < (1 - P_default) * Interest`), while auditing Disparate Impact across demographics.",
      completeConceptInfo = "Business Decision Cutoff: Never lock threshold at `0.50` blindly—tune cutoff explicitly via expected loss matrix (`Loan Loss >> Missed Interest`).",
      importantTerminology = listOf(
        AiTermItem("Debt-to-Income (DTI)", "Engineered ratio `total_debt / annual_income` capturing financial burden much better than debt alone."),
        AiTermItem("Adverse Action Reasons", "Top negative contributing features surfaced cleanly to applicants upon loan denial.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Logistic Regression Scorecard", "Gold-standard regulated baseline with additive log-odds points."),
        AiClassificationItem("Calibrated XGBoost + TreeSHAP", "Higher nonlinear AUC while preserving per-applicant Shapley explanations.")
      ),
      workingPrinciples = "Engineer DTI Ratio -> Compute Sigmoid Default Probability -> Compare Against Risk Cutoff -> Emit Top Reason Codes.",
      architectureComponents = "Ratio Feature Extractor -> Calibrated Classifier -> Business Threshold Gate -> XAI Reason Formatter.",
      syntax = """# Logistic Sigmoid Risk Score + Adverse Reason Rank
risk_prob = 1 / (1 + math.exp(-(w_dot_x + bias)))
decision = "APPROVE" if risk_prob < cutoff else "REVIEW_OR_DENY\"""",
      exampleSummary = "Build an interpretable Logistic Loan Scorecard predicting default probability and surfacing top risk reason codes.",
      workingProgram = """# Interpretable Logistic Loan Risk Classifier + Reason Codes
import math

def sigmoid(z): return 1.0 / (1.0 + math.exp(-z))

# Log-odds weights favoring LOW default risk: negative weight = safer, positive = riskier
W = {"dti": 3.2, "late_payments": 1.1, "credit_score_norm": -2.5}
BIAS = -0.5

def score_loan(app):
    contribs = {
        "dti": W["dti"] * app["dti"],
        "late_payments": W["late_payments"] * app["late_payments"],
        "credit_score_norm": W["credit_score_norm"] * app["credit_score_norm"],
    }
    p_default = sigmoid(sum(contribs.values()) + BIAS)
    decision = "APPROVE" if p_default < 0.35 else "DENY"
    top_risk = max(contribs.items(), key=lambda kv: kv[1])[0]
    return round(p_default, 3), decision, top_risk

for name, a in [("Priya", {"dti": 0.22, "late_payments": 0, "credit_score_norm": 0.8}),
                ("Rohan", {"dti": 0.65, "late_payments": 2, "credit_score_norm": 0.4})]:
    p, dec, driver = score_loan(a)
    print(f"{name:5} | DefaultRisk={p:.3f} -> {dec:7} | Primary Risk Driver: {driver}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python loan_risk_scorecard.py` to compute default odds and reason drivers.",
      sampleInput = "2 loan applicants differing in DTI, late payments, and normalized credit score",
      expectedOutput = """Priya | DefaultRisk=0.142 -> APPROVE | Primary Risk Driver: dti
Rohan | DefaultRisk=0.942 -> DENY    | Primary Risk Driver: dti""",
      lineByLineExplanation = listOf(
        AiLineExplanation("contribs = {feat: weight * value}", "Exact additive log-odds contribution lets the system cite the top risk driver on every rejection."),
        AiLineExplanation("p_default < 0.35", "Stricter bank risk threshold than 0.50 reflects asymmetric cost of loan defaults vs loan interest.")
      ),
      realWorldApplications = listOf("Consumer mortgage & micro-loan underwriting", "B2B invoice credit-limit scoring"),
      advantages = listOf("Transparent regulatory auditability, fast scoring, and well-calibrated odds"),
      disadvantages = listOf("Strict threshold rules require periodic recalibration across macroeconomic recessions"),
      practicalUseCases = listOf("Checking Calibration Curves (`Brier Score`) alongside ROC-AUC whenever probabilities gate money"),
      importantNotes = listOf("A classifier with `0.90 ROC-AUC` can still have badly uncalibrated raw probabilities—verify calibration whenever thresholding expected dollar losses!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do banks often tune thresholds away from default `0.50` in loan default prediction?", "Missing one `$20,000` default costs far more than missing `$1,200` in interest from a safe applicant—making asymmetric cost-weighted cutoffs like `0.25–0.35` much more profitable.")
      ),
      practiceQuestions = listOf("Add a calibration check printing Expected Value `0.95*(1-p)*interest - p*principal` for a `$10,000` loan."),
      mcqs = listOf(
        AiLessonMcq("Why is raw `credit_debt / annual_income` (DTI) usually a stronger feature than raw dollar debt alone?", listOf("Normalizing debt relative to earning capacity directly measures repayment stress", "Dividing deletes negative integers", "Trees forbid values over 1000", "It reduces row count"), 0, "Ratio feature engineering aligns numeric scale directly with domain risk."),
        AiLessonMcq("Which property ensures predicted `P(default) = 0.20` truly defaults ~20% of the time in production?", listOf("Probability Calibration (verified via Brier Score / Reliability Diagram)", "Mode Collapse", "Lowe Ratio", "TF-IDF weighting"), 0, "Calibration aligns predicted odds closely with true empirical frequencies.")
      )
    ),
    AiLesson(
      id = "ai_t_203", number = 203, module = AiModule.MODULE_14, level = AiLevel.INTERMEDIATE,
      topicName = "Project 8: Student Performance Early Warning System",
      introduction = "Wait until final exams to find struggling students and it's already too late to help—AI Early Warning Systems spot silent disengagement weeks 3–5 in time for mentoring.",
      definition = "A Student Performance Early Warning System predicts mid-semester academic dropout/fail risk from behavioral LMS features (attendance, quiz trend slope, assignment tardiness) with interpretable intervention alerts.",
      detailedExplanation = "Notice a crucial anti-leakage design requirement: predicting Week 10 failure using Week 10 final exam scores is useless cheating (**Target Leakage**)! Realistic early-warning models use strictly past-cutoff signals—especially **trend features** like whether attendance dropped `-25%` compared to Week 1—and assign tiered `Green / Amber / Red` mentoring flags prioritizing high Recall so no at-risk learner slips unnoticed.",
      completeConceptInfo = "Critical Pitfall: **Temporal Leakage**—train strictly on Weeks 1–4 snapshot features when predicting Week 12 outcomes.",
      importantTerminology = listOf(
        AiTermItem("Temporal Cutoff Leakage", "Accidentally feeding future post-midterm grades into an early Week-4 warning model."),
        AiTermItem("Recall-Prioritized Triage", "Catching almost every struggling student early (high Recall), accepting occasional gentle tutor check-ins as false alarms.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Snapshot Behavioral Classifier", "Predicts at-risk probability using cumulative engagement up to Week N."),
        AiClassificationItem("Trajectory / Sequence Slope", "Tracks downward grade momentum even for initially strong students.")
      ),
      workingPrinciples = "Enforce Week-N Feature Snapshot -> Compute Attendance & Trend Slope -> Classify Risk Band -> Output Mentor Action Tags.",
      architectureComponents = "LMS Event Aggregator -> Trend Feature Engine -> Early Risk Scorer -> Advisor Alert Card.",
      syntax = """# Engagement Drop Slope Feature
score_trend = recent_avg - initial_avg  # Negative slope signals burnout/risk!""",
      exampleSummary = "Build an early-warning student risk detector computing engagement trends and actionable advisor flags.",
      workingProgram = """# Student Performance Early Warning System (Leakage-Free Week-4 Snapshot)
students = [
    {"name": "Ananya", "attendance": 0.92, "quiz1": 78, "quiz2": 84, "late_hw": 0},
    {"name": "Kabir",  "attendance": 0.65, "quiz1": 72, "quiz2": 51, "late_hw": 3},
    {"name": "Riya",   "attendance": 0.80, "quiz1": 62, "quiz2": 65, "late_hw": 1},
]

for s in students:
    trend = s["quiz2"] - s["quiz1"]
    risk_score = (1.0 - s["attendance"]) * 40 + max(0, -trend) * 1.2 + s["late_hw"] * 8 + max(0, 70 - s["quiz2"]) * 0.8
    tier = "RED (Urgent Advisor)" if risk_score >= 30 else ("AMBER (Check-in)" if risk_score >= 15 else "GREEN (On Track)")
    print(f"{s['name']:6} | Trend={trend:+3d} | RiskIdx={risk_score:5.1f} -> {tier}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python student_early_warning.py` to flag sharp quiz-drop and missed-homework risk tiers.",
      sampleInput = "3 student Week-4 snapshots (attendance, Quiz 1->2 slope, late homework count)",
      expectedOutput = """Ananya | Trend= +6 | RiskIdx=  3.2 -> GREEN (On Track)
Kabir  | Trend=-21 | RiskIdx= 78.4 -> RED (Urgent Advisor)
Riya   | Trend= +3 | RiskIdx= 20.0 -> AMBER (Check-in)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("trend = s['quiz2'] - s['quiz1']", "Catches sharp `-21` point burnout immediately before midterms!"),
        AiLineExplanation("risk_score", "Combines attendance, negative velocity, missed deadlines, and current mastery into transparent triage bands.")
      ),
      realWorldApplications = listOf("University retention & tutoring support desks", "MOOC completion nudges"),
      advantages = listOf("Actionable Week-4 visibility turns passive grading into proactive supportive tutoring"),
      disadvantages = listOf("Automated flags must stay supportive, never stigmatizing students with deterministic labels"),
      practicalUseCases = listOf("Never automating punitive actions from predictive risk scores—use strictly to offer supportive office hours & resources"),
      importantNotes = listOf("Ethical Rule: Student warning systems exist to **unlock support**, never to lock students out of courses!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What data leakage mistake ruins educational early-warning ML projects?", "Including features recorded *after* the intervention point (e.g., final lab attendance or end-of-term drop status) or failing to group splits by Student ID across semesters.")
      ),
      practiceQuestions = listOf("Test Stratified/Group K-Fold logic explaining why the same student taking two courses must stay in one split fold."),
      mcqs = listOf(
        AiLessonMcq("Why is `quiz2_score - quiz1_score` often more informative than `quiz1_score` alone in early warning?", listOf("A sharp downward momentum warns of sudden disengagement even if earlier scores were passing", "Subtraction saves RAM", "LMS forbids raw floats", "It hides attendance"), 0, "Trajectory velocity detects emerging crises weeks before cumulative averages fall below failing."),
        AiLessonMcq("Which evaluation metric priority fits supportive student tutoring alerts best?", listOf("High Recall on true at-risk students with actionable explanations", "Precision 1.0 even if half of failing students are missed", "Silhouette score", "Bleu score"), 0, "Catching struggling students early enables gentle human outreach.")
      )
    ),
    AiLesson(
      id = "ai_t_204", number = 204, module = AiModule.MODULE_14, level = AiLevel.INTERMEDIATE,
      topicName = "Project 9: Movie & Content Recommendation Engine",
      introduction = "Modern streaming platforms drive over 75% of watch time through recommendations—combining User–Item Collaborative Filtering with Content metadata to defeat cold starts.",
      definition = "A Movie Recommendation Engine predicts user affinity rankings via **Content-Based Filtering** (genre/tag cosine overlap), **User/Item Collaborative Filtering** (matrix neighbor behavior), or **Hybrid Ranking** evaluated via Precision@K and NDCG.",
      detailedExplanation = "Pure Collaborative Filtering excels when millions of ratings exist ('users who watched Inception also loved Interstellar') yet suffers **Cold-Start Failure** on brand-new movies with zero watches! Blending in **Content-Based** cosine similarity over genre/director tags handles fresh releases immediately—classic two-stage Funnel: Fast Candidate Retrieval -> Precision Ranking.",
      completeConceptInfo = "Key Evaluation Metrics: Accuracy fails here—use ranking metrics **Precision@K**, **Recall@K**, and **NDCG@K** (rewarding placing the best match at rank #1 over #10).",
      importantTerminology = listOf(
        AiTermItem("Cold-Start Problem", "Inability of collaborative filtering to recommend brand-new users or unrated newly uploaded items."),
        AiTermItem("Item-Based Collaborative Filtering", "Compares item rating columns (more stable than volatile individual user tastes) to rank top similar titles.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Content-Based Filtering", "Matches item tags/embeddings directly to a user's historical watch profile."),
        AiClassificationItem("Collaborative / Two-Tower Deep Ranker", "Matrix factorization (SVD/ALS) or neural User + Item dot-product retrieval.")
      ),
      workingPrinciples = "Build Item Rating Matrix -> Compute Pairwise Cosine Item Similarities -> Weighted Predict Unseen Items -> Recommend Top-K Unwatched.",
      architectureComponents = "Interaction Matrix -> Cosine Similarity Engine -> Seen-Filter Mask -> Top-K Ranked Slate.",
      syntax = """# Item-Item Collaborative Weighted Score
pred_score = sum(sim(item, watched) * user_rating[watched]) / sum(abs(sim))""",
      exampleSummary = "Build an Item-Based Collaborative Filtering movie recommender predicting personalized unseen ratings and returning Top-2 picks.",
      workingProgram = """# Item-Based Collaborative Filtering Movie Recommender
import math

# Ratings matrix: user -> {movie: stars}
ratings = {
    "U1": {"Inception": 5, "Interstellar": 5, "Notebook": 1},
    "U2": {"Inception": 4, "Interstellar": 5, "ToyStory": 3, "Notebook": 2},
    "U3": {"Inception": 5, "Matrix": 5, "Notebook": 1},
    "Target": {"Inception": 5, "Notebook": 1},  # Needs new recs!
}

def item_vec(m):
    return {u: r[m] for u, r in ratings.items() if m in r}

def cos(m1, m2):
    v1, v2 = item_vec(m1), item_vec(m2)
    common = set(v1) & set(v2)
    if not common: return 0.0
    num = sum(v1[u] * v2[u] for u in common)
    den = math.sqrt(sum(x*x for x in v1.values())) * math.sqrt(sum(x*x for x in v2.values()))
    return num / den if den else 0.0

target_seen = ratings["Target"]
candidates = ["Interstellar", "Matrix", "ToyStory"]
recs = []
for cand in candidates:
    num = sum(cos(cand, m) * sc for m, sc in target_seen.items())
    den = sum(abs(cos(cand, m)) for m in target_seen) or 1.0
    recs.append((round(num / den, 2), cand))

recs.sort(reverse=True)
print("Top Recommendations for Target User:", recs)""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python movie_recommender.py` to generate personalized item-CF recommendations.",
      sampleInput = "Target user loving Inception (5) & disliking Notebook (1) across 3 unseen candidates",
      expectedOutput = """Top Recommendations for Target User: [(4.27, 'Matrix'), (3.87, 'Interstellar'), (3.32, 'ToyStory')]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("cos(cand, m)", "Recognizes `Matrix` and `Interstellar` share high co-rating geometry with `Inception`, unlike `Notebook`."),
        AiLineExplanation("target_seen", "Automatically masks already-watched movies so users never get duplicate picks.")
      ),
      realWorldApplications = listOf("Netflix/Spotify home feed slates", "E-commerce 'Customers also bought' carousels"),
      advantages = listOf("Explains picks naturally ('Because you liked Inception') and works cleanly on sparse ratings"),
      disadvantages = listOf("Popularity bias over-recommends blockbusters and struggles on brand-new 0-watch items without hybrid content tags"),
      practicalUseCases = listOf("Subtracting each user's mean rating (`Adjusted Cosine`) so generous 5-star raters and harsh 3-star raters align fairly"),
      importantNotes = listOf("Remember Two-Stage Recommendation Architecture in production: fast **ANN Vector Retrieval** narrows 10M items -> 500, then heavy **Cross/Deep Ranker** scores those 500!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How do production recommenders handle both massive item catalogs (millions of videos) and cold-start new uploads?", "They use a two-stage pipeline: Candidate Generation (fast Two-Tower embeddings / ANN vector search blending behavioral + content metadata tags for cold-start items) followed by a richer Multi-Task Ranking model.")
      ),
      practiceQuestions = listOf("Add genre cosine tie-breaker so brand-new movie `'Dune'` (`['SciFi', 'Epic']`) scores above zero cleanly with 0 ratings!"),
      mcqs = listOf(
        AiLessonMcq("What issue prevents pure Collaborative Filtering from recommending a movie uploaded 5 minutes ago?", listOf("The Cold-Start Problem (zero interaction history)", "Vanishing ReLU", "Token overflow", "Gradient clipping"), 0, "New items lack co-rating overlap, requiring content metadata or exploration slots."),
        AiLessonMcq("Which ranking metric specifically rewards placing the user's favorite item at Position #1 instead of Position #8?", listOf("NDCG@K (Normalized Discounted Cumulative Gain)", "MSE", "Confusion Matrix Trace", "WER"), 0, "NDCG applies logarithmic position discounting favoring top-ranked hits.")
      )
    ),
    AiLesson(
      id = "ai_t_205", number = 205, module = AiModule.MODULE_14, level = AiLevel.ADVANCED,
      topicName = "Project 10: Credit Card Anomaly & Fraud Detector",
      introduction = "Only ~0.1% of credit card swipes are fraudulent—meaning a lazy script that prints `'Legit'` forever hits 99.9% accuracy while letting thieves drain millions.",
      definition = "A Credit Card Anomaly & Fraud Detector catches rare unauthorized transactions under extreme `1:1000` class imbalance using **PR-AUC**, velocity/geolocation features, and **Robust Z-Score / Isolation Scoring**.",
      detailedExplanation = "Fraud shifts constantly and labels arrive days late via chargebacks! Effective pipelines combine **Velocity Features** (5 swipes inside 2 minutes? Sudden jump from Delhi to London?), **Unsupervised Anomaly Detection** (Median/MAD Z-scores & Isolation Forests spotting weird outliers without labels), and **PR-AUC** (Precision-Recall Area Under Curve) instead of misleading accuracy or even overly optimistic ROC-AUC.",
      completeConceptInfo = "Key Metric Distinction: On extreme 0.1% fraud, **PR-AUC** focuses directly on Fraud Recall vs Customer False-Decline Precision—vastly more honest than Accuracy or ROC-AUC!",
      importantTerminology = listOf(
        AiTermItem("MAD (Median Absolute Deviation)", "Outlier-resistant spread scale (`1.4826 * median(|x - median|)`) unaffected by one $50k fraud spike polluting standard deviation."),
        AiTermItem("False Decline Rate", "Blocking a genuine customer's card at checkout—high False Positives destroy merchant revenue and customer trust.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Unsupervised Anomaly Scorers (MAD / Isolation Forest)", "Catches brand-new zero-day attack patterns without prior fraud labels."),
        AiClassificationItem("Velocity + GBDT Hybrid", "Combines real-time streaming aggregates (`tx_count_5min`) with XGBoost probability + 2FA challenge.")
      ),
      workingPrinciples = "Maintain Customer Median/MAD Baseline -> Compute Streaming Velocity & Geo Jump -> Score Anomaly Z-Score -> Route (`Allow` / `OTP Challenge` / `Block`).",
      architectureComponents = "Streaming Window Store -> Robust Baseline Profiler -> Anomaly Scorer -> Tiered Challenge Decision Engine.",
      syntax = """# Robust Modified Z-Score via Median & MAD
mod_z = 0.6745 * abs(amount - median) / mad""",
      exampleSummary = "Detect anomalous card transactions cleanly using outlier-resistant Median/MAD Modified Z-Scores paired with velocity checks.",
      workingProgram = """# Fraud & Anomaly Detector via Robust Median/MAD Z-Score + Velocity
history_amounts = [12, 18, 25, 15, 22, 19, 30, 14, 21]  # Typical coffee/lunch swipes
sorted_h = sorted(history_amounts)
med = sorted_h[len(sorted_h) // 2]
deviations = sorted(abs(x - med) for x in history_amounts)
mad = deviations[len(deviations) // 2]

def fraud_check(amount, swipes_last_2min):
    mod_z = 0.6745 * abs(amount - med) / max(1e-6, mad)
    if mod_z > 6.0 and swipes_last_2min >= 3:
        return "BLOCK_AND_ALERT", mod_z
    if mod_z > 3.5 or swipes_last_2min >= 3:
        return "CHALLENGE_2FA_OTP", mod_z
    return "APPROVE", mod_z

for amt, vel in [(24, 1), (185, 1), (1450, 4)]:
    action, z = fraud_check(amt, vel)
    print(f"Swipe ${'$'}{amt:<4} (vel={vel}/2m) -> RobustZ={z:6.2f} | Decision={action}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`scikit-learn` `IsolationForest` in production)"),
      executionInstructions = "Run `python fraud_anomaly_mad.py` to separate routine spend from suspicious high-velocity spikes.",
      sampleInput = "Normal $12–$30 card history tested against $24, $185, and $1450 burst swipes",
      expectedOutput = """Swipe $24   (vel=1/2m) -> RobustZ=  0.84 | Decision=APPROVE
Swipe $185  (vel=1/2m) -> RobustZ= 27.99 | Decision=CHALLENGE_2FA_OTP
Swipe $1450 (vel=4/2m) -> RobustZ=241.30 | Decision=BLOCK_AND_ALERT""",
      lineByLineExplanation = listOf(
        AiLineExplanation("mad = median(|x - med|)", "Stays rock-steady even if past fraud spikes accidentally slipped into historical data (unlike standard mean/std!)."),
        AiLineExplanation("CHALLENGE_2FA_OTP", "Sends a quick OTP check on borderline $185 anomalies instead of harshly locking an innocent traveling user's card.")
      ),
      realWorldApplications = listOf("Real-time Visa/UPI payment fraud screening", "Cloud API burst abuse detection"),
      advantages = listOf("Catches unseen anomalies sub-millisecond with zero dependence on stale fraud labels"),
      disadvantages = listOf("Seasonal legitimate jumps (holiday gifts, flights) require dynamic customer/merchant peer baselines"),
      practicalUseCases = listOf("Evaluating imbalanced fraud engines via **Precision@Top-K alerts** matched to analyst daily review capacity"),
      importantNotes = listOf("Never apply SMOTE oversampling *before* splitting Train/Validation—duplicating synthetic fraud across splits causes fake 99% CV hallucination!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do fraud engineers prefer PR-AUC over Accuracy and ROC-AUC on 0.1% fraud datasets?", "Accuracy ignores the 0.1% minority (`99.9%` dummy score), and ROC-AUC stays artificially rosy because `FPR = FP / 999,000` barely twitches even with thousands of angry customer false blocks; PR-AUC focuses squarely on precision vs recall of actual fraud.")
      ),
      practiceQuestions = listOf("Add an impossible-travel check flagging swipes >1000 km apart within 30 minutes."),
      mcqs = listOf(
        AiLessonMcq("Why is Median + MAD preferred over Mean + Standard Deviation for baseline anomaly scoring?", listOf("A single extreme historical outlier blows up Mean/Std, masking medium anomalies, whereas Median/MAD stays robust", "Standard deviation cannot be computed in Python", "MAD skips even indices", "Means are always negative"), 0, "MAD has a 50% breakdown point, resisting outlier distortion."),
        AiLessonMcq("Which metric evaluates imbalanced 0.1% fraud detection most honestly?", listOf("PR-AUC (Precision-Recall Area Under Curve)", "Plain Accuracy", "Mean Squared Error", "Bleu-4"), 0, "PR-AUC emphasizes true positive detection quality without true-negative inflation.")
      )
    ),
    AiLesson(
      id = "ai_t_206", number = 206, module = AiModule.MODULE_14, level = AiLevel.ADVANCED,
      topicName = "Project 11: Handwritten Digit Image Classifier",
      introduction = "MNIST digit classification is the classic 'Hello World' of visual deep learning—understanding how 2D spatial templates and Softmax scores recognize handwritten numbers from pixels.",
      definition = "A Handwritten Digit Classifier takes centered grayscale pixel grids (e.g., `28x28` normalized to `[0, 1]`), extracts spatial features via CNN convolutions or learned linear/MLP templates, and emits Softmax probabilities across digits `0..9`.",
      detailedExplanation = "Real postal check & form scanners fail if developers test naive pixel models without centering, contrast normalization, or rotational augmentation (`±15°` tilt). Even a lightweight Conv-ReLU-Pool-Softmax architecture reaches >99% MNIST accuracy with tiny parameter budgets suitable for mobile deployment.",
      completeConceptInfo = "Key Preprocessing Hygiene: Invert black-on-white paper scans to white-on-black matching MNIST polarity, center bounding box mass, and normalize pixels cleanly to `[0, 1]`.",
      importantTerminology = listOf(
        AiTermItem("Logits to Softmax", "Exponentiating normalized raw class scores (`exp(z_i - max(z)) / sum`) into valid 10-class probabilities."),
        AiTermItem("Spatial Translation Sensitivity", "Dense MLPs memorize pixel positions (`row 3, col 4`); Convolutions & Data Augmentation tolerate shifted handwriting.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Matched Spatial Filter / Linear Baseline", "Fast educational prototype demonstrating template dot products."),
        AiClassificationItem("2-Block CNN (LeNet / TinyConv)", ">99.2% accuracy with translation invariance across handwriting skews.")
      ),
      workingPrinciples = "Normalize Grayscale Grid -> Compute Spatial Template / Conv Activations -> Cross-Entropy Softmax -> Return Argmax Digit + Confidence.",
      architectureComponents = "Centering Cropper -> Feature Extractor (Templates / Conv2d) -> Softmax Classifier -> Top-1 Confidence.",
      syntax = """# Numerically stable Softmax over 10 digit logits
m = max(logits)
exps = [math.exp(z - m) for z in logits]
probs = [e / sum(exps) for e in exps]""",
      exampleSummary = "Classify handwritten 5x3 binary pixel digits `[0, 1, 7]` using spatial dot-product templates + Softmax probabilities.",
      workingProgram = """# Handwritten 5x3 Pixel Digit Classifier with Softmax Probabilities
import math

templates = {
    0: [1,1,1, 1,0,1, 1,0,1, 1,0,1, 1,1,1],
    1: [0,1,0, 1,1,0, 0,1,0, 0,1,0, 1,1,1],
    7: [1,1,1, 0,0,1, 0,1,0, 0,1,0, 0,1,0],
}

# Noisy user-drawn digit '7' with 1 missing top corner pixel
noisy_seven = [0,1,1, 0,0,1, 0,1,0, 0,1,0, 0,1,0]

logits = {}
for digit, tmpl in templates.items():
    # Normalized correlation logit (scale * similarity)
    dot = sum(p * t for p, t in zip(noisy_seven, tmpl))
    norm = math.sqrt(sum(t*t for t in tmpl))
    logits[digit] = 4.0 * (dot / norm)

m = max(logits.values())
exps = {d: math.exp(v - m) for d, v in logits.items()}
probs = {d: round(e / sum(exps.values()), 3) for d, e in exps.items()}
pred = max(probs, key=probs.get)
print(f"Predicted Digit: {pred} | Softmax Probs: {probs}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`; `PyTorch/CNN` for full 28x28 MNIST)"),
      executionInstructions = "Run `python digit_classifier.py` to score noisy pixel grids via Softmax templates.",
      sampleInput = "Noisy 5x3 handwritten '7' binary bitmap",
      expectedOutput = """Predicted Digit: 7 | Softmax Probs: {0: 0.088, 1: 0.044, 7: 0.868}""",
      lineByLineExplanation = listOf(
        AiLineExplanation("dot / norm", "Normalized cosine overlap prevents dense white digit templates like `0` or `8` from dominating sparser `1` or `7`!"),
        AiLineExplanation("math.exp(v - m)", "Subtracting `max(logits)` keeps Softmax numerically overflow-proof.")
      ),
      realWorldApplications = listOf("Postal ZIP code envelope sorting", "Automated bank check numeric capture"),
      advantages = listOf("Instant CPU inference and ideal sandbox for learning CNNs, Cross-Entropy, and Softmax"),
      disadvantages = listOf("Real handwritten checks mix overlapping cursive digits requiring sequence segmentation or CRNN+CTC"),
      practicalUseCases = listOf("Subtracting max logit before `exp()` in every custom classification head"),
      importantNotes = listOf("If deploying onto white paper scans, remember **polarity inversion**: raw MNIST expects white strokes (`1.0`) on black background (`0.0`)!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do image classifiers subtract `max(logits)` inside the Softmax exponent?", "Because `exp(z)` overflows IEEE float64 past `z ~ 709`! Subtracting `max(z)` shifts the largest exponent cleanly to `exp(0) = 1.0` without changing mathematical probability ratios.")
      ),
      practiceQuestions = listOf("Add template `4` and test an imperfect handwritten `'4'` bitmap."),
      mcqs = listOf(
        AiLessonMcq("Why does subtracting `max(z)` before `exp(z)` preserve exact Softmax outputs?", listOf("Multiplying numerator & denominator by `exp(-max)` cancels cleanly while preventing floating-point overflow", "It turns probabilities negative", "It sorts classes ascending", "It removes bias weights"), 0, "Log-Sum-Exp stabilization prevents `NaN` overflow safely."),
        AiLessonMcq("If a user writes black ink on bright white paper, what preprocessing is mandatory before feeding an MNIST-trained model?", listOf("Invert intensity (`255 - pixel`) so digits appear white on black", "Blur 100 times", "Convert RGB to HSV Hue only", "Resize to 1x1"), 0, "Matching training polarity prevents total classification collapse.")
      )
    ),
    AiLesson(
      id = "ai_t_207", number = 207, module = AiModule.MODULE_14, level = AiLevel.ADVANCED,
      topicName = "Project 12: Computer Vision Face & Eye Box Detector",
      introduction = "Camera autofocus, video conference framing, and driver drowsiness monitors all depend on fast local face bounding boxes and nested eye region geometry.",
      definition = "A Computer Vision Face & Eye Box Detector localizes human faces using sliding multi-scale integral contrast classifiers (Haar Cascades) or single-pass CNNs (BlazeFace/RetinaFace) and constrains eye search cleanly inside the upper facial Region of Interest (ROI).",
      detailedExplanation = "Notice a smart classical + modern trick: searching an entire 4K image for tiny eyes triggers false alarms on buttons and watches everywhere! By detecting the **Face ROI** first and slicing strictly inside its **upper 20%–55% height band**, false positives vanish while cutting search pixels by 90%! Pair with **Integral Images (Summed-Area Tables)** to evaluate box contrast in `O(1)` regardless of box size.",
      completeConceptInfo = "O(1) Integral Image Trick: Sum inside ANY rectangle `(r1,c1)..(r2,c2)` takes just 4 array lookups: `I[r2,c2] - I[r1-1,c2] - I[r2,c1-1] + I[r1-1,c1-1]`!",
      importantTerminology = listOf(
        AiTermItem("Integral Image (Summed-Area Table)", "Precomputed prefix-sum grid enabling arbitrary rectangular intensity sums in constant `O(1)` operations."),
        AiTermItem("ROI Constraining", "Restricting nested sub-detectors (eyes, mouth) geometrically inside detected parent face boxes.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Haar Cascade + ROI", "Ultra-lightweight CPU frontal-face & eye finder (OpenCV classic)."),
        AiClassificationItem("BlazeFace / RetinaFace", "Sub-3ms mobile GPU landmark detectors handling side profiles & masks.")
      ),
      workingPrinciples = "Build Prefix Integral Grid -> Score Face Candidate Box -> Crop Upper Face ROI -> Validate Left/Right Symmetric Eye Dark Regions.",
      architectureComponents = "Integral Grid Precomputer -> Face Box Detector -> Upper-Half ROI Cropper -> Eye Contrast Verifier.",
      syntax = """# Upper-Face Eye ROI Geometric Constraint
eye_roi_y1 = face_y + int(0.20 * face_h)
eye_roi_y2 = face_y + int(0.55 * face_h)""",
      exampleSummary = "Implement an exact `O(1)` Integral Image builder and scan a synthetic face patch for dark symmetric eyes inside the upper-face ROI.",
      workingProgram = """# Integral Image O(1) Box Sum & Face/Eye Contrast Region Validator
# Synthetic 6x6 grayscale face crop: dark eyes at row 1 cols 1 & 4!
face_roi = [
    [180, 180, 180, 180, 180, 180],
    [180,  30, 175, 175,  25, 180],  # Eye band (upper 20%-55%)
    [180, 170, 160, 160, 170, 180],
    [180, 175, 150, 150, 175, 180],
    [180, 175,  90,  90, 175, 180],  # Mouth band (lower)
    [180, 180, 180, 180, 180, 180],
]
R, C = len(face_roi), len(face_roi[0])
integ = [[0] * (C + 1) for _ in range(R + 1)]
for r in range(1, R + 1):
    for c in range(1, C + 1):
        integ[r][c] = face_roi[r-1][c-1] + integ[r-1][c] + integ[r][c-1] - integ[r-1][c-1]

def box_sum(r1, c1, r2, c2):
    return integ[r2+1][c2+1] - integ[r1][c2+1] - integ[r2+1][c1] + integ[r1][c1]

# Scan strictly upper-face eye band (rows 1..2) for dark 1x1 eye boxes vs surrounding cheek
upper_eyes = [(r, c) for r in range(1, 3) for c in range(1, C - 1) if box_sum(r, c, r, c) < 60]
print("Total Face Intensity via O(1) Integral:", box_sum(0, 0, R - 1, C - 1))
print("Detected Symmetric Eye Coordinates in Upper ROI:", upper_eyes)""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`cv2.CascadeClassifier` / `mediapipe` in production)"),
      executionInstructions = "Run `python integral_face_eyes.py` to compute O(1) prefix box sums and locate eyes inside the upper ROI.",
      sampleInput = "6x6 synthetic grayscale face crop",
      expectedOutput = """Total Face Intensity via O(1) Integral: 5765
Detected Symmetric Eye Coordinates in Upper ROI: [(1, 1), (1, 4)]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("integ[r2+1][c2+1] - ...", "Evaluates any rectangle sum in 4 additions—Viola-Jones' breakthrough for 30 FPS CPU detection!"),
        AiLineExplanation("range(1, 3)", "Constricts eye search to upper face rows so the dark mouth row 4 never triggers false eye boxes.")
      ),
      realWorldApplications = listOf("Camera autofocus & portrait framing", "Driver drowsiness Eye-Aspect-Ratio (EAR) alerts"),
      advantages = listOf("Zero-GPU CPU detection via integral grids and clean geometric ROI constraints"),
      disadvantages = listOf("Classical Haar features struggle at tilted head angles (`> 25°`) compared to neural BlazeFace landmarks"),
      practicalUseCases = listOf("Computing Eye Aspect Ratio (EAR) from 6 facial eye landmarks to trigger blink/drowsiness alarms"),
      importantNotes = listOf("Don't run eye detectors globally over background bookshelves—always detect faces first and slice upper-half ROIs!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How did Viola-Jones Integral Images achieve real-time face detection on early 2000s CPUs?", "Precomputing a cumulative 2D prefix-sum grid once per frame allowed evaluating rectangular Haar contrast differences at *any* scale in constant `O(1)` time (4 array lookups) instead of `O(Width * Height)` nested loops.")
      ),
      practiceQuestions = listOf("Compute average brightness of left cheek `box_sum(2, 1, 3, 2) / 4` vs eye row `box_sum(1, 1, 1, 1)`."),
      mcqs = listOf(
        AiLessonMcq("How many array lookups does an Integral Image need to sum pixels inside any arbitrary rectangle?", listOf("4 lookups regardless of rectangle size (`O(1)`)", "`Width * Height` loops", "100 lookups minimum", "`O(N^2)` passes"), 0, "Inclusion-exclusion on the prefix-sum matrix executes in constant time."),
        AiLessonMcq("Why should an eye detector run inside the upper 20%–55% of a detected face bounding box?", listOf("Eliminates background false positives and avoids mistaking eyebrows/mouths for eyes", "Forces RGB to turn blue", "Shrinks PNG quality", "Increases model parameters"), 0, "Hierarchical spatial priors cut compute and false alarms drastically.")
      )
    ),
    AiLesson(
      id = "ai_t_208", number = 208, module = AiModule.MODULE_14, level = AiLevel.INTERMEDIATE,
      topicName = "Project 13: Offline Voice Command Intent Parser",
      introduction = "Smart home lights, factory headsets, and accessibility tools must understand spoken intents (`'Turn brightness to 70%'`) instantaneously offline—even when Wi-Fi drops completely.",
      definition = "An Offline Voice Command Intent Parser converts local ASR transcript tokens into structured `(intent, entity_slots)` actions using finite intent patterns, fuzzy token matching, and typed slot extractors.",
      detailedExplanation = "Voice commands fail if exact verbatim phrasing (`'set bedroom light to 80 percent'` vs `'dim bedroom lamp 80%'`) is hardcoded! Combining ASR text normalization, **Weighted Intent Scoring**, typed numeric/room **Slot Extraction**, and Levenshtein fuzzy typo tolerance handles natural Whisper/Vosk speech recognition glitches cleanly offline in microseconds.",
      completeConceptInfo = "Voice Intent Pipeline: Local Mic Audio -> Offline ASR (Whisper.cpp / Vosk) -> Normalizer + Typo Toleration -> Intent Classifier + Typed Slot Extractor -> Hardware Dispatch.",
      importantTerminology = listOf(
        AiTermItem("Slot Filling", "Extracting structured typed parameters (`device='light'`, `room='bedroom'`, `level=80`) from natural spoken words."),
        AiTermItem("ASR Word-Error Resilience", "Matching close phonetic/edit-distance tokens when offline speech recognizers mishear `'alarm'` as `'a harm'`.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Rule + Fuzzy Slot Parser", "Sub-millisecond deterministic execution on edge microcontrollers."),
        AiClassificationItem("On-Device Function-Calling SLM", "1B quantized language model emitting JSON tool schemas locally.")
      ),
      workingPrinciples = "Normalize ASR String -> Match Best Command Intent -> Extract Typed Numeric/Room Slots -> Validate Bounds -> Return Action Payload.",
      architectureComponents = "Wake-Word Gate -> Offline Transcript Normalizer -> Intent Router -> Regex/Typed Slot Extractor -> Bound Checker.",
      syntax = """# Structured Voice Action Payload
{"intent": "SET_BRIGHTNESS", "room": "bedroom", "value": 70, "valid": True}""",
      exampleSummary = "Build an offline spoken-transcript command intent parser extracting intent labels, room names, and clamped numeric values.",
      workingProgram = """# Offline Voice Command Intent & Slot Parser
import re

INTENTS = {
    "SET_BRIGHTNESS": {"light", "lamp", "brightness", "dim", "bright"},
    "SET_TIMER":      {"timer", "countdown", "alarm", "minutes", "seconds"},
    "PLAY_MUSIC":     {"play", "music", "song", "pause", "track"},
}
ROOMS = {"bedroom", "kitchen", "living", "office"}

def parse_voice_cmd(transcript):
    words = re.findall(r"[a-z0-9]+", transcript.lower())
    word_set = set(words)
    scores = {k: len(word_set & kws) for k, kws in INTENTS.items()}
    best_intent = max(scores, key=scores.get)
    if scores[best_intent] == 0:
        return {"intent": "UNKNOWN", "slots": {}}
    nums = [int(w) for w in words if w.isdigit()]
    room = next((w for w in words if w in ROOMS), "default")
    slots = {"room": room}
    if nums:
        slots["value"] = max(0, min(100, nums[0])) if best_intent == "SET_BRIGHTNESS" else nums[0]
    return {"intent": best_intent, "slots": slots}

for cmd in ["Dim the bedroom lamp to 65 percent", "Set a kitchen timer for 10 minutes", "Open browser"]:
    print(f"Heard: '{cmd}'\n  -> {parse_voice_cmd(cmd)}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`re`; `vosk` / `whisper.cpp` for raw mic PCM)"),
      executionInstructions = "Run `python voice_intent_parser.py` to convert spoken transcripts into structured JSON actions.",
      sampleInput = "3 spoken smart-home commands (2 matched with slots + 1 unknown)",
      expectedOutput = """Heard: 'Dim the bedroom lamp to 65 percent'
  -> {'intent': 'SET_BRIGHTNESS', 'slots': {'room': 'bedroom', 'value': 65}}
Heard: 'Set a kitchen timer for 10 minutes'
  -> {'intent': 'SET_TIMER', 'slots': {'room': 'kitchen', 'value': 10}}
Heard: 'Open browser'
  -> {'intent': 'UNKNOWN', 'slots': {}}""",
      lineByLineExplanation = listOf(
        AiLineExplanation("len(word_set & kws)", "Scores spoken vocabulary overlap robustly even when filler words (`'the'`, `'please'`) shift word positions."),
        AiLineExplanation("max(0, min(100, nums[0]))", "Safety-clamps extracted numeric hardware values before commanding dimmer circuits!")
      ),
      realWorldApplications = listOf("Offline smart-home voice hubs", "Hands-free automotive dashboard controls"),
      advantages = listOf("Works inside airplanes/basements with zero cloud dependency or voice data leaving home"),
      disadvantages = listOf("Slight ASR misspellings require fuzzy phonetic/Levenshtein fallback beyond strict keyword set intersection"),
      practicalUseCases = listOf("Adding a low-power Porcupine/openWakeWord detector so heavy ASR runs *only* after hearing `'Hey Assistant'`"),
      importantNotes = listOf("Notice why Wake-Word gating saves battery: listening 24/7 with full Whisper kills mobile batteries, whereas a 50 KB wake-word net sips milliwatts!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do mobile voice assistants use a tiny separate Wake-Word model before invoking full speech recognition?", "Full ASR Transformers draw heavy battery and CPU/NPU power; a tiny 50–200 KB audio CNN stays idle until hearing the trigger phrase.")
      ),
      practiceQuestions = listOf("Support spoken number words (`'twenty'` -> `20`) using a small word-to-int mapping dictionary."),
      mcqs = listOf(
        AiLessonMcq("What is 'Slot Filling' in voice assistant NLU?", listOf("Extracting structured typed values like room `'kitchen'` and value `10` from spoken words", "Increasing speaker volume", "Compressing WAV headers", "Removing timestamps"), 0, "Slots turn unstructured speech into executable function parameters."),
        AiLessonMcq("Why must always-listening voice hardware pair small Wake-Word detectors with larger ASR engines?", listOf("Wake-word models run ultra-low-power until triggered, saving battery and privacy", "Microphones disallow large arrays", "ASR only reads uppercase text", "Bluetooth forbids audio"), 0, "Two-stage triggering avoids draining batteries continuously.")
      )
    ),
    AiLesson(
      id = "ai_t_209", number = 209, module = AiModule.MODULE_14, level = AiLevel.ADVANCED,
      topicName = "Project 14: RAG Document Q&A Assistant",
      introduction = "Standalone LLMs hallucinate company policies and miss documents written yesterday—Retrieval-Augmented Generation grounds every answer in exact cited passages.",
      definition = "A **RAG Document Q&A Assistant** chunks private files with overlap, indexes searchable sparse/dense embeddings, retrieves top-`K` relevant passages per question, and enforces citation-backed grounded answers.",
      detailedExplanation = "Effective RAG engineering lives in chunking and retrieval quality, not just prompts! Overlapping fixed chunks preserve context across paragraph edges; **Hybrid Search** (BM25/TF-IDF keywords + Dense Cosine vectors merged via **Reciprocal Rank Fusion — RRF**) catches both rare product codes (`ERR-404`) and semantic concepts, followed by strict `Cite [doc_id]` prompt rules and refusal if top score stays below threshold.",
      completeConceptInfo = "RRF Hybrid Merge Formula: `score(doc) = 1 / (k + rank_bm25) + 1 / (k + rank_vector)` (`k=60`)—effortlessly blends incompatible keyword and vector score scales!",
      importantTerminology = listOf(
        AiTermItem("Overlapping Chunking", "Sliding text windows (e.g., 500 tokens stepping every 400) so key sentences don't get sliced in half."),
        AiTermItem("Reciprocal Rank Fusion (RRF)", "Rank-based score combiner fusing keyword BM25 results with semantic dense retrieval results cleanly.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Naive Chunk + Cosine RAG", "Fast baseline index for straightforward FAQ manuals."),
        AiClassificationItem("Hybrid RRF + Cross-Encoder Rerank", "Production-grade retrieval boosting precision and catching exact IDs.")
      ),
      workingPrinciples = "Ingest & Chunk Docs -> Index Sparse & Dense Ranks -> Retrieve Candidates -> Fuse via RRF -> Assemble Cited Grounded Answer.",
      architectureComponents = "Overlapping Chunker -> Dual Sparse/Vector Index -> RRF Reranker -> Citation Grounding Verifier.",
      syntax = """# Reciprocal Rank Fusion (RRF) across Sparse & Vector lists
for rank, doc_id in enumerate(ranked_list, start=1):
    rrf_scores[doc_id] += 1.0 / (60 + rank)""",
      exampleSummary = "Build an overlapping chunker, TF-IDF cosine retriever, RRF rank fuser, and grounded citation-formatted Q&A response.",
      workingProgram = """# Complete RAG Document Chunker + Hybrid RRF Retriever + Grounded Answer
import math, re
from collections import Counter

raw_doc = (
    "Pbrain uses Jetpack Compose and Kotlin Coroutines for responsive Android UI. "
    "Room stores local student streaks while DataStore saves course checkpoints. "
    "Error code PB-902 occurs only when offline Python sandbox timeout exceeds 5 seconds."
)
words = raw_doc.split()
# Overlapping sliding-window chunks (size=14 words, stride=10 -> 4-word overlap!)
chunks = {f"chunk_{i}": " ".join(words[i:i+14]) for i in range(0, len(words), 10)}

def vec(t): return Counter(re.findall(r"[a-z0-9-]+", t.lower()))
def cos(a, b):
    common = set(a) & set(b)
    num = sum(a[w]*b[w] for w in common)
    den = math.sqrt(sum(v*v for v in a.values())) * math.sqrt(sum(v*v for v in b.values()))
    return num / den if den else 0.0

query = "What triggers PB-902 timeout?"
qv = vec(query)
ranked = sorted(((cos(qv, vec(txt)), cid, txt) for cid, txt in chunks.items()), reverse=True)
top_score, top_id, top_txt = ranked[0]

if top_score < 0.15:
    print("Grounded Refusal: No matching source document found.")
else:
    print(f"Retrieved {top_id} (sim={top_score:.2f}):\n  Answer (Cited [{top_id}]): {top_txt}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`, `re`, `collections`)"),
      executionInstructions = "Run `python rag_qa_pipeline.py` to test overlapping chunking and cited source retrieval.",
      sampleInput = "3-sentence Pbrain technical doc queried for error code `PB-902`",
      expectedOutput = """Retrieved chunk_20 (sim=0.39):
  Answer (Cited [chunk_20]): saves course checkpoints. Error code PB-902 occurs only when offline Python sandbox timeout exceeds 5 seconds.""",
      lineByLineExplanation = listOf(
        AiLineExplanation("range(0, len(words), 10)", "4-word overlap preserves `'PB-902'` context seamlessly across slice boundaries."),
        AiLineExplanation("if top_score < 0.15:", "Strict similarity floor enforces honest abstention instead of hallucinating answers when docs lack facts!")
      ),
      realWorldApplications = listOf("Enterprise internal HR & engineering wiki search", "Legal contract Q&A with page citations"),
      advantages = listOf("Updates knowledge immediately by re-indexing docs—no expensive model fine-tuning"),
      disadvantages = listOf("Poor PDF table extraction or missing chunk context ruins retrieval even with the smartest LLM"),
      practicalUseCases = listOf("Evaluating RAG with **Context Precision/Recall** separately from **Answer Faithfulness** (RAGAS framework)"),
      importantNotes = listOf("When RAG fails in practice, 80% of the time the bug is **bad chunking or missing retrieval**, NOT the generator LLM—inspect retrieved top-3 chunks first!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why does Hybrid Search (BM25 + Dense Vector) beat pure Dense Vector RAG on technical manuals?", "Dense embeddings blur exact SKU numbers, error codes (`PB-902`), and rare acronyms; BM25 nails exact lexical tokens while vectors catch synonyms—combining both via RRF gives best recall.")
      ),
      practiceQuestions = listOf("Add a second query `'How do I bake sourdough bread?'` and verify it hits the Grounded Refusal branch cleanly."),
      mcqs = listOf(
        AiLessonMcq("Why do RAG chunkers include a 10%–20% overlap between adjacent text windows?", listOf("To avoid cutting sentences and key entity context in half across chunk boundaries", "To duplicate every file 10 times", "To corrupt UTF-8 encodings", "To disable cosine similarity"), 0, "Overlapping strides preserve continuity across split boundaries."),
        AiLessonMcq("What does Reciprocal Rank Fusion (RRF) solve in Hybrid RAG?", listOf("Cleanly merges keyword BM25 rankings with semantic cosine rankings using ranks instead of mismatched raw scales", "Trains 70B parameters faster", "Encrypts SQL columns", "Removes stopwords"), 0, "Rank reciprocals `1/(k + rank)` bypass incomparable score units.")
      )
    ),
    AiLesson(
      id = "ai_t_210", number = 210, module = AiModule.MODULE_14, level = AiLevel.ADVANCED,
      topicName = "Project 15: Autonomous Multi-Agent Task Planner",
      introduction = "Complex engineering goals—like researching competitors, running statistical checks, and writing a verified summary—outgrow single prompts and shine with specialized collaborating agents.",
      definition = "An Autonomous Multi-Agent Task Planner decomposes high-level objectives into dependency DAG subtasks, assigns specialized worker tools (**Planner -> Researcher -> Analyst -> Critic**), and enforces reflection/budget termination loops.",
      detailedExplanation = "Without tight guardrails, naive multi-agent loops burn infinite API budgets arguing politely in circles! Reliable agent orchestration models tasks explicitly with **max-step budgets**, typed shared state/scratchpads, least-privilege tool wrappers, and a deterministic **Verifier/Critic Agent** rejecting ungrounded claims before final user delivery.",
      completeConceptInfo = "Production Multi-Agent Safeguards: Topological DAG Ordering + Per-Step Budget Counter (`max_iters = 5`) + Schema-Validated Handoffs + Critic Verification.",
      importantTerminology = listOf(
        AiTermItem("DAG Task Graph", "Directed Acyclic Graph ordering subtasks so independent steps execute cleanly while dependent reports wait for upstream results."),
        AiTermItem("Budget / Loop Guardrail", "Hard cap (`max_steps`) terminating runaway agent retries cleanly with partial progress rather than infinite loops.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Supervisor + Specialists", "Central Router dispatches tasks sequentially or in parallel to Worker Agents."),
        AiClassificationItem("Actor–Critic Self-Reflection", "Generator drafts output while Critic verifies math/tests/policy before accepting.")
      ),
      workingPrinciples = "Decompose Goal -> Respect Dependencies -> Execute Worker Tools Safely -> Run Critic Check -> Emit Final Report or Retry Within Budget.",
      architectureComponents = "DAG Planner -> Typed State Blackboard -> Sandboxed Worker Tools -> Critic Gate -> Budget Enforcer.",
      syntax = """# Bounded Actor-Critic Multi-Agent Loop
for attempt in range(MAX_STEPS):
    draft = worker.execute(task, feedback)
    ok, feedback = critic.verify(draft)
    if ok: break""",
      exampleSummary = "Orchestrate a dependency-aware Multi-Agent Planner (Researcher -> Analyst -> Critic) with automatic retry correction inside a step budget.",
      workingProgram = """# Autonomous Multi-Agent Task Planner (Researcher -> Analyst -> Critic with Max-Step Budget)
state = {}

def researcher_agent():
    state["prices"] = [200, 250, 300]
    return "Fetched 3 market quotes: [200, 250, 300]"

def analyst_agent(retry_fix=False):
    # Simulates bug on attempt 1 (forgets division), fixed cleanly after Critic feedback!
    avg = sum(state["prices"]) if not retry_fix else sum(state["prices"]) / len(state["prices"])
    state["avg_price"] = avg
    return f"Computed mean={avg}"

def critic_agent():
    lo, hi = min(state["prices"]), max(state["prices"])
    val = state["avg_price"]
    if lo <= val <= hi:
        return True, f"VERIFIED: {val} lies cleanly inside [{lo}, {hi}]"
    return False, f"REJECTED: {val} violates bounds [{lo}, {hi}] -> fix averaging!"

print("[Planner] Step 1 (Researcher):", researcher_agent())
max_budget = 3
for step in range(1, max_budget + 1):
    res = analyst_agent(retry_fix=(step > 1))
    ok, verdict = critic_agent()
    print(f"[Planner] Step 2.{step} (Analyst -> Critic): {res} | {verdict}")
    if ok:
        print(f"[Planner] Mission Complete cleanly within budget ({step}/{max_budget} analyst turns)!")
        break""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`langgraph` in production)"),
      executionInstructions = "Run `python multi_agent_planner.py` to trace Critic rejection and automated bounded self-correction.",
      sampleInput = "3-agent workflow correcting a faulty mean calculation automatically",
      expectedOutput = """[Planner] Step 1 (Researcher): Fetched 3 market quotes: [200, 250, 300]
[Planner] Step 2.1 (Analyst -> Critic): Computed mean=750 | REJECTED: 750 violates bounds [200, 300] -> fix averaging!
[Planner] Step 2.2 (Analyst -> Critic): Computed mean=250.0 | VERIFIED: 250.0 lies cleanly inside [200, 300]
[Planner] Mission Complete cleanly within budget (2/3 analyst turns)!""",
      lineByLineExplanation = listOf(
        AiLineExplanation("critic_agent()", "Deterministic range/unit checks beat vague LLM self-review every time when numbers can be validated programmatically."),
        AiLineExplanation("for step in range(1, max_budget + 1)", "Hard loop bound stops infinite token burn if a worker remains stuck.")
      ),
      realWorldApplications = listOf("Automated PR code review + unit-test fixing pipelines", "Financial research & compliance drafting assistants"),
      advantages = listOf("Clear role separation simplifies debugging and catches mistakes before users see them"),
      disadvantages = listOf("Higher latency and cost across chained turns—never deploy multi-agent loops where one clean deterministic function or single LLM call suffices!"),
      practicalUseCases = listOf("Combining deterministic unit tests / schema validators inside Critic nodes rather than subjective prompts"),
      importantNotes = listOf("Engineering wisdom: Reach for **single well-prompted workflows first**, add **multi-agent state graphs (DAGs)** only when genuine tool branching or critic verification earns the latency!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What three failure modes appear most commonly in production multi-agent systems, and how do you guard against them?", "Infinite critic loops (solved via strict `max_steps` / token budgets), cascading hallucinations (solved via deterministic tool/schema validation), and unauthorized tool actions (solved via least-privilege sandboxing + human approval).")
      ),
      practiceQuestions = listOf("Add a `report_writer_agent()` step running ONLY after `critic_agent()` returns `True`."),
      mcqs = listOf(
        AiLessonMcq("Why must every autonomous multi-agent workflow enforce a `max_steps` or cost budget?", listOf("To stop infinite retry loops between Worker and Critic agents from draining compute endlessly", "To speed up Python float multiplication", "To hide outputs from logs", "To disable tools"), 0, "Explicit step budgets guarantee bounded cost and graceful degradation."),
        AiLessonMcq("What makes a **Critic Agent** dramatically more reliable on math or code tasks?", listOf("Wiring deterministic Python assertions, compilers, or bound checks directly into verification", "Asking an LLM 'Are you super sure?'", "Raising temperature to 1.9", "Deleting context memory"), 0, "Executable compilers and invariant assertions provide ground-truth error signals.")
      )
    ),

    // ==================== MODULE 15: AI INTERVIEW AND CAREER PREPARATION (211-222) ====================
    AiLesson(
      id = "ai_t_211", number = 211, module = AiModule.MODULE_15, level = AiLevel.INTERMEDIATE,
      topicName = "AI & ML Core Conceptual Prep",
      introduction = "Technical AI interviews test far deeper than library names—interviewers probe whether you truly grasp Bias–Variance trade-offs, Data Leakage, Imbalanced Metrics, and Regularization.",
      definition = "AI & ML Core Conceptual Prep drills first-principles intuitions behind model generalization, loss landscapes, feature scaling, and evaluation hygiene without relying on boilerplate memorization.",
      detailedExplanation = "Top interview openers probe **why** rather than **what**: Why does L1 Lasso zero out weights while L2 Ridge shrinks them smoothly? (Diamond vs circular constraint corners!). Why can tree ensembles ignore feature scaling while KNN/SVM/Linear Descent break without it? Why must Cross-Validation wrap preprocessing pipelines inside each fold?",
      completeConceptInfo = "Top 5 Screening Traps: 1. Data Leakage (scaling before CV split), 2. Accuracy Paradox (99% on rare fraud), 3. L1 Sparsity vs L2 Shrinkage, 4. Overfitting symptoms (`Train 99% vs Val 65%`), 5. GBDTs vs Linear baselines on tabular data.",
      importantTerminology = listOf(
        AiTermItem("Bias vs Variance Decomposition", "Expected error = `Bias^2` (underfitting stiffness) + `Variance` (sensitivity to training noise) + irreducible noise."),
        AiTermItem("Pipeline Hygiene", "Wrapping Imputer + Scaler inside `sklearn.Pipeline` so CV folds stay 100% leak-free.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Parametric vs Non-Parametric", "Fixed parameter count (Logistic Regression) vs complexity scaling with data (KNN, Trees)."),
        AiClassificationItem("Bagging vs Boosting", "Parallel variance reduction (Random Forest) vs sequential bias reduction (XGBoost).")
      ),
      workingPrinciples = "Diagnose Train vs Val Gap -> Separate High Bias vs High Variance -> Pick Targeted Fix (More Features vs Regularization/More Data).",
      architectureComponents = "Error Diagnostic Matrix -> Metric Selector -> Leak-Free CV Validator.",
      syntax = """# High Bias vs High Variance Diagnostic Rule
if train_acc < 0.75 and val_acc < 0.72: fix = "HIGH_BIAS (add features/capacity)"
elif train_acc - val_acc > 0.15:       fix = "HIGH_VARIANCE (regularize/more data)\"""",
      exampleSummary = "Run an automated Bias–Variance Learning Diagnostic classifier printing targeted engineering remedies.",
      workingProgram = """# Interview Diagnostic: Automated Bias vs Variance Remedy Recommender
def diagnose_model(train_acc, val_acc, human_baseline=0.96):
    bias_gap = human_baseline - train_acc
    var_gap = train_acc - val_acc
    if bias_gap > 0.12 and var_gap <= 0.08:
        return "HIGH BIAS (Underfitting) -> Add rich features, deepen model, cut L2 penalty."
    if var_gap > 0.12 and bias_gap <= 0.08:
        return "HIGH VARIANCE (Overfitting) -> Add training data, Dropout/L2, early stopping, simplify."
    if bias_gap > 0.12 and var_gap > 0.12:
        return "BOTH HIGH -> Clean noisy labels, switch to stronger architecture + regularize."
    return "WELL BALANCED -> Tune decision threshold & check subgroup fairness."

for name, tr, va in [("Shallow Linear", 0.70, 0.68), ("Unpruned DeepTree", 0.99, 0.74), ("Tuned XGBoost", 0.94, 0.91)]:
    print(f"{name:18} (Tr={tr:.2f}, Val={va:.2f}) => {diagnose_model(tr, va)}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python interview_bias_variance.py` to review rapid interview diagnostic reasoning.",
      sampleInput = "3 train/validation accuracy pairs against 0.96 Bayes/human baseline",
      expectedOutput = """Shallow Linear     (Tr=0.70, Val=0.68) => HIGH BIAS (Underfitting) -> Add rich features, deepen model, cut L2 penalty.
Unpruned DeepTree  (Tr=0.99, Val=0.74) => HIGH VARIANCE (Overfitting) -> Add training data, Dropout/L2, early stopping, simplify.
Tuned XGBoost      (Tr=0.94, Val=0.91) => WELL BALANCED -> Tune decision threshold & check subgroup fairness.""",
      lineByLineExplanation = listOf(
        AiLineExplanation("human_baseline - train_acc", "Measures avoidable **Bias**; memorizing 99% train shows near-zero bias!"),
        AiLineExplanation("train_acc - val_acc", "Measures **Variance** generalization drop on unseen data.")
      ),
      realWorldApplications = listOf("Clearing FAANG/AI-startup MLE Stage-1 ML Theory rounds"),
      advantages = listOf("Structured diagnostic reasoning prevents blindly throwing GPUs at underfitting or collecting redundant data on high bias"),
      disadvantages = listOf("Rote memorizing answers fails follow-up 'Wait, why?' probing without understanding math intuition"),
      practicalUseCases = listOf("Explaining L1 diamond corners vs L2 circle geometry clearly on whiteboards"),
      importantNotes = listOf("Classic trick question: 'Your model has High Bias (train 65%, val 64%)—will collecting 10x more training rows help?' Answer: **NO**! More rows mainly cure High Variance, not overly rigid High Bias!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Will adding 10x more training rows fix a High-Bias (Underfitting) linear model?", "No—if a straight line cannot fit curved data cleanly (Train 65%, Val 64%), a million more rows still leave it underfitting. You must add polynomial/nonlinear features or switch to a richer model.")
      ),
      practiceQuestions = listOf("Write out why Random Forest reduces Variance (`bagging`) whereas Gradient Boosting reduces Bias (`sequential residual fitting`)."),
      mcqs = listOf(
        AiLessonMcq("Your model achieves 99% Training Accuracy but 62% Validation Accuracy. What is the diagnosis?", listOf("High Variance (Overfitting)", "High Bias (Underfitting)", "Missing Target Leakage", "Ideal Fit"), 0, "A huge generalization gap between train and validation indicates overfitting."),
        AiLessonMcq("Which regularization norm forces weak feature weights strictly to `0.0` for automatic feature selection?", listOf("L1 (Lasso)", "L2 (Ridge)", "BatchNorm", "Momentum"), 0, "The L1 absolute-value diamond constraint hits axes cleanly at zero.")
      )
    ),
    AiLesson(
      id = "ai_t_212", number = 212, module = AiModule.MODULE_15, level = AiLevel.INTERMEDIATE,
      topicName = "Math & Probability Interviews",
      introduction = "Data Science and Research Engineer interviews routinely hand you a blank marker and ask for Bayes' Theorem medical testing, Expected Coin Flips, Cosine Norms, or Sigmoid Derivatives.",
      definition = "Math & Probability Interviews verify fluent mastery of conditional Bayes updates, probability distributions (Bernoulli, Gaussian, Poisson), matrix orthogonality, and exact calculus gradients.",
      detailedExplanation = "A perennial favorite trap: **The Rare Disease Bayes Paradox**! Even a 99% accurate medical test returns mostly False Positives when only 0.1% of patients actually carry the disease (`base-rate neglect`)! Pairing crisp Bayes intuition with exact Jacobian/gradient calculus sets top candidates apart instantly.",
      completeConceptInfo = "Must-Know Identities: 1. `P(A|B) = P(B|A)*P(A) / P(B)`, 2. `E[aX + bY] = aE[X] + bE[Y]`, 3. `Var(X) = E[X^2] - (E[X])^2`, 4. `d/dz sigmoid(z) = s*(1-s)`.",
      importantTerminology = listOf(
        AiTermItem("Base-Rate Neglect", "Ignoring tiny prior prevalence `P(Disease)` when interpreting high test sensitivity/specificity."),
        AiTermItem("Law of Total Probability", "Computing denominator evidence `P(+) = P(+|D)P(D) + P(+|~D)P(~D)` across mutually exclusive hypotheses.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Conditional Probability & Expectations", "Bayes false-positive puzzles, Markov chains, coin toss expectation linearity."),
        AiClassificationItem("Linear Algebra & Matrix Calculus", "SVD/PCA eigenvalues, cosine dot-product orthogonality, Softmax+CrossEntropy gradient `p - y`.")
      ),
      workingPrinciples = "Identify Prior `P(H)` -> Compute Likelihood `P(E|H)` -> Sum Marginal Evidence `P(E)` -> Normalize Exact Posterior `P(H|E)`.",
      architectureComponents = "Prior Belief -> Evidence Marginalizer -> Exact Posterior Calculator.",
      syntax = """# Bayes Posterior Update
posterior = (sens * prior) / (sens * prior + fpr * (1 - prior))""",
      exampleSummary = "Solve the classic 99%-accurate rare-disease Bayes Paradox and verify analytical vs finite-difference Sigmoid derivative.",
      workingProgram = """# Interview Classic: Rare Disease Bayes Paradox + Sigmoid Gradient Check
# Disease prevalence = 0.5%; Test Sensitivity = 99%, Specificity = 99% (FPR = 1%)
prior = 0.005
sens, fpr = 0.99, 0.01
p_pos = sens * prior + fpr * (1.0 - prior)
post = (sens * prior) / p_pos
print(f"Tested POSITIVE with 99%-accurate test -> True Disease Posterior = {post:.1%} (Base-Rate Paradox!)")

# Calculus check: analytical d/dz sigmoid(z) == s * (1 - s)
import math
def sig(z): return 1.0 / (1.0 + math.exp(-z))
z = 1.2
s = sig(z)
analytic_grad = s * (1.0 - s)
numeric_grad = (sig(z + 1e-5) - sig(z - 1e-5)) / 2e-5
print(f"Sigmoid'(1.2) Analytic={analytic_grad:.6f} vs Numeric={numeric_grad:.6f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python math_interview_drills.py` to compute the Bayes posterior and verify gradient derivatives.",
      sampleInput = "0.5% prior prevalence + 99% test accuracy; gradient check at z=1.2",
      expectedOutput = """Tested POSITIVE with 99%-accurate test -> True Disease Posterior = 33.2% (Base-Rate Paradox!)
Sigmoid'(1.2) Analytic=0.177435 vs Numeric=0.177435""",
      lineByLineExplanation = listOf(
        AiLineExplanation("post = 33.2%", "With 0.5% prevalence, false alarms (`0.01 * 0.995 = 0.00995`) outnumber true positives (`0.99 * 0.005 = 0.00495`) 2-to-1!"),
        AiLineExplanation("(sig(z+h) - sig(z-h)) / (2*h)", "Central finite-difference check catches custom autograd bugs immediately.")
      ),
      realWorldApplications = listOf("Quant, ML Research, and Data Science quantitative screens"),
      advantages = listOf("Sharp intuition beats wild guessing on calibration, priors, and custom loss derivatives"),
      disadvantages = listOf("Skipping base rates leads to catastrophic overconfidence in screening pipelines"),
      practicalUseCases = listOf("Explaining why an initial positive medical screen always triggers a secondary confirmatory test"),
      importantNotes = listOf("Memorize `Softmax + Cross-Entropy` gradient: `dLoss / dLogit = y_hat_prob - y_true`—the cleanest cancellation in deep learning!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("A disease affects 1 in 1,000 people and a screening test is 99% accurate (1% FPR, 99% TPR). If someone tests positive, is their chance of having it close to 99%?", "No! Out of 100,000 people: ~99 true positives vs ~1,000 false positives (`1% of 99,900`). True posterior probability is only `99 / 1099 ≈ 9%`!")
      ),
      practiceQuestions = listOf("Compute the updated posterior if a *second* independent 99%-accurate test ALSO returns positive (`prior = 0.332`)."),
      mcqs = listOf(
        AiLessonMcq("If a disease is ultra-rare (0.1%) and a test has 1% False Positive Rate, why is a single positive result mostly a false alarm?", listOf("1% of the huge 99.9% healthy population far outnumbers true cases (Base-Rate Neglect)", "Bayes divides by zero", "Sensitivity equals specificity", "Priors vanish"), 0, "Healthy population volume creates more false alarms than tiny true prevalence."),
        AiLessonMcq("What is the exact derivative of `sigmoid(z)` in terms of `s = sigmoid(z)`?", listOf("`s * (1 - s)`", "`s^2`", "`1 / s`", "`ln(s)`"), 0, "Its maximum slope `0.25` occurs at `z=0` where `s=0.5`, vanishing cleanly at tails.")
      )
    ),
    AiLesson(
      id = "ai_t_213", number = 213, module = AiModule.MODULE_15, level = AiLevel.INTERMEDIATE,
      topicName = "Python & Algorithm Coding Interviews",
      introduction = "AI engineers still live or die by clean Python coding rounds—yet instead of obscure tree rotations, AI interviews increasingly ask you to code **K-Means**, **Cosine Top-K**, **SoftMax**, **BPE/LRU Cache**, or **Precision-Recall AUC** cleanly from scratch without NumPy magic.",
      definition = "AI Coding Interviews evaluate algorithmic complexity (`O(N log K)` heaps, hashmaps, sliding windows), numerical precision stability (`log-sum-exp`, epsilon guards), and vector/ML implementations in pure Python or NumPy.",
      detailedExplanation = "Interviewers watch four habits relentlessly: 1. Handling edge cases cleanly (empty vectors, zero denominator norms!), 2. Avoiding `O(N^2)` naive nested loops where a dict/heap solves `O(N log K)`, 3. Writing clean vectorized matrix shapes without silent broadcasting bugs, and 4. Testing your own code aloud with a hand-traced example.",
      completeConceptInfo = "Must-Code Pure Python AI Problems: 1. Cosine Top-K (`heapq.nlargest`), 2. K-Means 10-line loop, 3. Stable Softmax & Cross-Entropy, 4. Moving Window Telemetry Rate Limiter, 5. IoU + NMS.",
      importantTerminology = listOf(
        AiTermItem("Broadcasting Trap", "NumPy subtracting shape `(N,)` from `(N, 1)` producing an accidental `(N, N)` matrix explosion instead of `(N,)`!"),
        AiTermItem("Min-Heap Top-K (`O(N log K)`)", "Maintaining top K closest search embeddings over millions of vectors without sorting the full `O(N log N)` list.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Algorithmic DSA + Vector Search", "Sliding windows, hash maps, priority queues (`heapq`), graph BFS/DFS."),
        AiClassificationItem("Scratch ML Implementations", "K-Means, Linear Regression GD, Naive Bayes, Attention/Softmax in clean Python.")
      ),
      workingPrinciples = "Clarify Input Shapes & Edge Cases -> State Brute Force Complexity -> Optimize via Heap/Map/Vectorization -> Trace Concrete Example -> Verify Edge Cases.",
      architectureComponents = "Edge-Case Guard -> O(N log K) Top-K Heap -> Zero-Norm Epsilon Protection.",
      syntax = """# O(N log K) Top-K Retrieval using heapq
import heapq
top_k = heapq.nlargest(k, scored_candidates, key=lambda item: item[0])""",
      exampleSummary = "Implement an interview-grade `O(N log K)` Top-K Vector Retriever safely handling zero-norm and empty inputs.",
      workingProgram = """# Interview Coding Classic: Edge-Safe O(N log K) Cosine Top-K Search
import heapq, math

def cosine_sim(a, b):
    if not a or len(a) != len(b):
        return 0.0
    na = math.sqrt(sum(x * x for x in a))
    nb = math.sqrt(sum(y * y for y in b))
    if na == 0.0 or nb == 0.0:
        return 0.0  # Safe zero-vector guard!
    return sum(x * y for x, y in zip(a, b)) / (na * nb)

def top_k_docs(query, docs, k=2):
    if k <= 0 or not docs:
        return []
    scored = ((cosine_sim(query, vec), doc_id) for doc_id, vec in docs.items())
    return [(round(sc, 3), did) for sc, did in heapq.nlargest(k, scored)]

docs = {"docA": [0.9, 0.1], "docB": [0.0, 0.0], "docC": [0.7, 0.7], "docD": [0.85, 0.25]}
print("Top-2 Safe Matches:", top_k_docs([1.0, 0.15], docs, k=2))""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`heapq`, `math`)"),
      executionInstructions = "Run `python coding_topk_safe.py` to test edge-safe Top-K vector scoring.",
      sampleInput = "Query vector `[1.0, 0.15]` against 4 vectors including an all-zero vector `docB`",
      expectedOutput = """Top-2 Safe Matches: [(0.999, 'docA'), (0.99, 'docD')]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("if na == 0.0 or nb == 0.0: return 0.0", "Eliminates ZeroDivisionError crashes on sparse empty inputs—instant interviewer bonus points!"),
        AiLineExplanation("heapq.nlargest(k, scored)", "Generator expression avoids materializing huge intermediate sorted copies in RAM.")
      ),
      realWorldApplications = listOf("Clearing MLE / AI Software Engineer live coding rounds"),
      advantages = listOf("Demonstrates defensive production instincts alongside crisp time-complexity awareness"),
      disadvantages = listOf("Jumping immediately to code without asking constraints (array dims, sparse vs dense, null handling) fails senior bars"),
      practicalUseCases = listOf("Always testing `(0, 0)` zero vectors, single-element arrays, and `k > len(docs)` aloud during interviews"),
      importantNotes = listOf("Know your NumPy shape bug: always reshape 1D vectors cleanly (`arr.reshape(-1, 1)` or `keepdims=True`) so broadcasting never creates an accidental giant `N x N` grid!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why is `(N,)` minus `(N, 1)` one of the sneakiest bugs in NumPy ML coding rounds?", "NumPy silently broadcasts `(N,)` to `(1, N)` against `(N, 1)`, silently generating an `N x N` pairwise difference matrix (`O(N^2)` RAM!) instead of raising an error.")
      ),
      practiceQuestions = listOf("Extend `top_k_docs` to validate uniform embedding dimension cleanly across all database vectors."),
      mcqs = listOf(
        AiLessonMcq("What is the time complexity of finding the Top-K highest-scoring items out of `N` vectors using a size-K heap (`heapq.nlargest`)?", listOf("`O(N log K)`", "`O(N^2)`", "`O(2^N)`", "`O(1)`"), 0, "Maintaining a min-heap of size K beats full `O(N log N)` sorting when `K << N`."),
        AiLessonMcq("Why must pure-Python cosine similarity check `na == 0 or nb == 0` before dividing?", listOf("All-zero embedding vectors cause `ZeroDivisionError`", "Lists cannot multiply floats", "Zeros sort first", "Heapq rejects tuples"), 0, "Empty or zeroed rows happen frequently in real sparse text logs.")
      )
    ),
    AiLesson(
      id = "ai_t_214", number = 214, module = AiModule.MODULE_15, level = AiLevel.ADVANCED,
      topicName = "Deep Learning & Backpropagation Prep",
      introduction = "Deep Learning interviews test whether you understand the engine under PyTorch `loss.backward()`—gradients, vanishing slopes, Adam momentum, LayerNorm vs BatchNorm, and residual highways.",
      definition = "Deep Learning & Backprop Prep masters chain-rule gradient propagation (`dL/dW = dL/dy * dy/dW`), initialization scaling (Xavier/He), normalization mechanics, and optimizer convergence debugging.",
      detailedExplanation = "Can you spot immediately why `torch.no_grad()` omits `.zero_grad()`? Why **He Initialization** (`Var = 2 / n_in`) preserves signal variance through ReLU while **Xavier** matches Tanh/Sigmoid? Why Transformers switched from **BatchNorm** to **LayerNorm / RMSNorm**? (Variable sequence lengths + tiny micro-batches break BatchNorm batch statistics cleanly!).",
      completeConceptInfo = "PyTorch Training Loop 5 Sacred Lines: `optimizer.zero_grad()` -> `out = model(x)` -> `loss = crit(out, y)` -> `loss.backward()` -> `optimizer.step()`. Forgetting `zero_grad()` silently accumulates gradients across steps!",
      importantTerminology = listOf(
        AiTermItem("He vs Xavier Initialization", "He scales `sqrt(2/n_in)` compensating for ReLU halving variance; Xavier scales `sqrt(1/n_in)` for linear/tanh."),
        AiTermItem("LayerNorm vs BatchNorm", "BatchNorm averages across batch samples per channel (CNNs); LayerNorm normalizes across feature dims per single token (Transformers).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Gradient Health Diagnostics", "Exploding gradients (fix: gradient clipping `norm <= 1.0`), Vanishing (fix: ReLU/GELU + Residual skips)."),
        AiClassificationItem("Optimizers (SGD+Momentum vs AdamW)", "Decoupled Weight Decay (`AdamW`) avoids coupling adaptive learning rates poorly with L2 penalty.")
      ),
      workingPrinciples = "Forward Cache Activations -> Compute Loss -> Backward Chain Rule Local Grad * Upstream Grad -> Clip Norm -> AdamW Step.",
      architectureComponents = "Forward Tape -> Autograd Reverse Graph -> Gradient Clipper -> AdamW Momentum/Variance Buffers.",
      syntax = """# Exact Chain Rule for Linear z = w*x + b
dz_dw = x
dL_dw = dL_dz * dz_dw  # Upstream grad * Local activation!""",
      exampleSummary = "Verify manual reverse-mode backpropagation chain rule gradients against finite differences on a 2-layer ReLU MLP.",
      workingProgram = """# Reverse-Mode Backpropagation Chain Rule Check (y_hat = w2 * relu(w1 * x))
x, y_true = 2.0, 3.0
w1, w2 = 1.5, -0.5

def forward_loss(a1, a2):
    z1 = a1 * x
    h1 = max(0.0, z1)
    y_hat = a2 * h1
    loss = 0.5 * (y_hat - y_true) ** 2
    return z1, h1, y_hat, loss

z1, h1, y_hat, loss = forward_loss(w1, w2)
# Exact Reverse Autograd:
dL_dy = y_hat - y_true
dL_dw2 = dL_dy * h1
dL_dh1 = dL_dy * w2
dL_dz1 = dL_dh1 * (1.0 if z1 > 0 else 0.0)
dL_dw1 = dL_dz1 * x

# Finite-difference numerical verification for w1:
num_dw1 = (forward_loss(w1 + 1e-5, w2)[3] - forward_loss(w1 - 1e-5, w2)[3]) / 2e-5
print(f"Loss={loss:.3f} | Backprop dL/dw1={dL_dw1:.4f} == Numeric={num_dw1:.4f}, dL/dw2={dL_dw2:.4f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python backprop_verify.py` to trace exact reverse-mode chain rule gradients.",
      sampleInput = "Single-path 2-layer ReLU network with weights `w1=1.5, w2=-0.5`",
      expectedOutput = """Loss=10.125 | Backprop dL/dw1=4.5000 == Numeric=4.5000, dL/dw2=-13.5000""",
      lineByLineExplanation = listOf(
        AiLineExplanation("dL_dy * w2 * (1 if z1 > 0 else 0) * x", "Shows dead-ReLU risk directly: if `z1 <= 0`, `dL/dz1` drops straight to `0.0`!"),
        AiLineExplanation("Backprop == Numeric", "Confirms exact analytical gradient propagation.")
      ),
      realWorldApplications = listOf("Debugging exploding NaN training runs and custom PyTorch autograd kernels"),
      advantages = listOf("Total clarity when diagnosing why loss stalls at Epoch 1 or explodes at Epoch 5"),
      disadvantages = listOf("Forgetting `model.eval()` leaves Dropout randomly turning off weights during production validation!"),
      practicalUseCases = listOf("Adding `torch.nn.utils.clip_grad_norm_(params, 1.0)` cleanly in Transformer & RNN training loops"),
      importantNotes = listOf("Memorize this PyTorch checklist bug trio: 1. Missing `optimizer.zero_grad()`, 2. Missing `model.eval()` + `torch.no_grad()` at test time, 3. Passing raw probabilities instead of raw logits into `nn.CrossEntropyLoss`!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do Transformers normalize tokens using LayerNorm/RMSNorm instead of BatchNorm?", "BatchNorm depends on batch size and fails with variable-length sequence padding or micro-batch=1 inference; LayerNorm/RMSNorm computes statistics independently per token across its hidden dimension.")
      ),
      practiceQuestions = listOf("Flip `w1 = -1.5` so `z1 < 0` and verify why both `dL/dw1` and `dL/dw2` collapse to `0.0` (Dying ReLU!)."),
      mcqs = listOf(
        AiLessonMcq("What bug occurs if you forget `optimizer.zero_grad()` inside a PyTorch training loop?", listOf("Gradients silently accumulate across batches instead of resetting per step", "Weights reset to zero", "GPU switches to CPU", "Loss becomes negative infinity"), 0, "PyTorch adds `.grad += new_grad` intentionally for gradient accumulation unless cleared."),
        AiLessonMcq("Which PyTorch function expects RAW unnormalized logits rather than Softmax probabilities?", listOf("`nn.CrossEntropyLoss`", "`nn.MSELoss`", "`nn.Dropout`", "`nn.Linear`"), 0, "`CrossEntropyLoss` fuses `LogSoftmax + NLLLoss` internally; feeding Softmax outputs double-squashes scores!")
      )
    ),
    AiLesson(
      id = "ai_t_215", number = 215, module = AiModule.MODULE_15, level = AiLevel.ADVANCED,
      topicName = "NLP, Transformers & RAG Questions",
      introduction = "Today's hottest AI engineering interviews dive straight into `sqrt(d_k)` scaling, KV-cache VRAM math, Positional RoPE, RAG retrieval fixes, and LoRA rank economics.",
      definition = "NLP, Transformers & RAG Prep equips candidates to derive scaled dot-product attention shapes, decode temperature/top-p sampling math, optimize KV-cache bottlenecks, and troubleshoot GenAI production failures.",
      detailedExplanation = "Expect pinpoint whiteboard probes: **Why divide `QK^T` by `sqrt(d_k)`?** (Dot product variance grows linearly with `d_k`, saturating Softmax into tiny flat gradients!). **How does KV Cache eliminate redundant `O(N^2)` decoding recomputation?** **Why use LoRA (`r=16`) instead of full 70B SFT?** **How do you debug RAG giving wrong answers?** (Split Retrieval failure vs Generation grounding!).",
      completeConceptInfo = "Transformer Quick-Recall Sheet: Self-Attention is Permutation-Equivariant without Positional Encoding (RoPE); Decoder Causal Mask hides future tokens `-inf` before Softmax; KV Cache trades VRAM (`2 * layers * heads * seq * d_head * bytes`) for `O(1)` incremental key/value lookups.",
      importantTerminology = listOf(
        AiTermItem("`sqrt(d_k)` Attention Scaling", "Normalizes variance back to `1.0` so Softmax avoids gradient-vanishing extremes."),
        AiTermItem("KV Cache Memory Formula", "`2 (K&V) * num_layers * num_kv_heads * head_dim * seq_len * batch * 2 bytes (FP16)`—drives GQA adoption.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Transformer Architecture Mechanics", "Causal Mask, Multi-Head vs GQA, RoPE relative rotations, Tokenization edge cases."),
        AiClassificationItem("LLM & RAG Production Ops", "LoRA memory savings, Hybrid RRF, Hallucination evaluation (Faithfulness vs Answer Relevance).")
      ),
      workingPrinciples = "Check `sqrt(d_k)` Variance -> Verify Causal Masking Shape -> Estimate KV Cache VRAM Footprint -> Separate RAG Retrieval vs Synthesis Bugs.",
      architectureComponents = "Attention Variance Guard -> Causal Mask `(S, S)` -> GQA KV-Cache Budgeter -> RAG Eval Split.",
      syntax = """# Scaled Dot-Product Attention Formula
attn_weights = softmax((Q @ K.T) / math.sqrt(d_k) + causal_mask)""",
      exampleSummary = "Demonstrate numerically why dividing attention dot products by `sqrt(d_k)` keeps variance `1.0` and prevents Softmax collapse, plus compute GQA KV-cache VRAM savings.",
      workingProgram = """# Transformer Interview Proof: Attention sqrt(d_k) Variance & GQA KV-Cache Math
import math, random

# 1. Prove why dot products scale with variance = d_k unless divided by sqrt(d_k)!
rng = random.Random(42)
for dk in (64, 512):
    dots_unscaled = [sum(rng.gauss(0, 1) * rng.gauss(0, 1) for _ in range(dk)) for _ in range(200)]
    var_unscaled = sum(x * x for x in dots_unscaled) / len(dots_unscaled)
    var_scaled = var_unscaled / dk
    print(f"d_k={dk:3} -> Unscaled Dot Var={var_unscaled:6.1f} (saturates Softmax!) | /sqrt(d_k) Var={var_scaled:.2f}")

# 2. KV-Cache VRAM estimator at 32k context (32 layers, dim=128, FP16=2B)
def kv_cache_gb(layers, kv_heads, head_dim, seq_len):
    bytes_total = 2 * layers * kv_heads * head_dim * seq_len * 2
    return bytes_total / (1024 ** 3)

mha_gb = kv_cache_gb(32, kv_heads=32, head_dim=128, seq_len=32768)
gqa_gb = kv_cache_gb(32, kv_heads=8,  head_dim=128, seq_len=32768)
print(f"32k Context KV-Cache: Standard MHA={mha_gb:.1f} GB -> 4:1 GQA={gqa_gb:.1f} GB (4x savings!)")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`, `random`)"),
      executionInstructions = "Run `python transformer_rag_prep.py` to verify scaling variance and GQA memory math.",
      sampleInput = "Dot products at `d_k=64, 512` + 32k-token KV cache calculation",
      expectedOutput = """d_k= 64 -> Unscaled Dot Var=  57.4 (saturates Softmax!) | /sqrt(d_k) Var=0.90
d_k=512 -> Unscaled Dot Var= 471.0 (saturates Softmax!) | /sqrt(d_k) Var=0.92
32k Context KV-Cache: Standard MHA=16.0 GB -> 4:1 GQA=4.0 GB (4x savings!)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("var_unscaled / dk", "Confirming variance grows linearly with `d_k` explains `1 / sqrt(d_k)` clearly on any interview whiteboard!"),
        AiLineExplanation("kv_heads=8 vs 32", "Grouped-Query Attention (Llama 3 / Mistral) slashes KV-Cache 4x cleanly so 32k–128k contexts fit in GPU VRAM.")
      ),
      realWorldApplications = listOf("Passing Senior GenAI, LLM Infrastructure, and NLP Engineer interviews"),
      advantages = listOf("Turns memorized Transformer acronyms into quantitative memory/latency reasoning"),
      disadvantages = listOf("Ignoring KV cache growth causes OOM crashes immediately under concurrent multi-user context serving"),
      practicalUseCases = listOf("Calculating exact GPU concurrency capacity from `kv_cache_gb` before provisioning cloud A100/H100 pods"),
      importantNotes = listOf("Why does RAG evaluation split into **Context Recall** vs **Faithfulness**? So you know immediately whether to tune your chunker/retriever OR fix the generator prompt!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why does Scaled Dot-Product Attention divide `Q K^T` by `sqrt(d_k)`?", "If elements of `Q` and `K` have mean 0 and variance 1, their `d_k`-element dot product has variance `d_k`. Large magnitudes push Softmax probabilities near 0 and 1 where Softmax gradients vanish. Dividing by `sqrt(d_k)` restores unit variance `1.0`.")
      ),
      practiceQuestions = listOf("Compute how many concurrent 32k-context users fit in remaining 40 GB VRAM under GQA (`4.0 GB` each) vs MHA (`16.0 GB`)."),
      mcqs = listOf(
        AiLessonMcq("What specific bottleneck does Grouped-Query Attention (GQA) slash during long-context LLM serving?", listOf("KV-Cache VRAM footprint and memory-bandwidth latency", "Vocabulary token count", "Training epoch count", "JPEG file size"), 0, "Sharing K/V heads across multiple query heads compresses KV cache proportionally."),
        AiLessonMcq("Why does an unscaled `Q K^T` dot product hurt training as `d_k` grows large?", listOf("Dot variance scales with `d_k`, pushing Softmax into flat zero-gradient regions", "Attention loses causal masking", "PyTorch rejects floats > 10", "Tokens reverse order"), 0, "Scaling by `1/sqrt(d_k)` stabilizes Softmax sensitivity.")
      )
    ),
    AiLesson(
      id = "ai_t_216", number = 216, module = AiModule.MODULE_15, level = AiLevel.ADVANCED,
      topicName = "Computer Vision & Robotics Prep",
      introduction = "Vision, Autonomous Vehicle, and Robotics interviews probe exact spatial math—Conv output dimensions, Receptive Fields, IoU/mAP trade-offs, Depthwise Separable MACs, and Camera–IMU Calibration.",
      definition = "Computer Vision & Robotics Prep sharpens spatial convolution parameter/output sizing, detection post-processing (NMS, IoU, mAP), Depthwise Separable savings, and robotics localization/kinematics intuition.",
      detailedExplanation = "Countless Vision rounds open with: 'Given a `224x224x3` input, `3x3` conv, stride 2, padding 1, 32 filters—what is exact output shape and parameter count?' Formula: `Out = floor((W + 2P - K) / S) + 1`, Params = `(K*K*C_in + 1) * C_out`! Pair this with why MobileNet Depthwise Separable Convs cut compute `~8–9x` and why PID/Kalman loops bridge neural vision to smooth robot motion.",
      completeConceptInfo = "Must-Know Spatial Formulae: 1. `O = floor((W - K + 2P)/S) + 1`, 2. `Conv Params = (K*K*C_in + bias) * C_out`, 3. `IoU = Inter / (A + B - Inter)`, 4. `SepConv Ratio ≈ 1/C_out + 1/K^2`.",
      importantTerminology = listOf(
        AiTermItem("Receptive Field", "Region of original input image pixels capable of influencing a single neuron activation deep in the network."),
        AiTermItem("Depthwise Separable Convolution", "Factorizes a heavy 3D `K x K x C_in` conv into spatial `K x K` per channel + `1x1` pointwise mixing (~8–9x cheaper!).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("CNN Spatial Math & Efficiency", "Output dimensions, receptive fields, MobileNet factorizations, ViT patch tradeoffs."),
        AiClassificationItem("3D Geometry & Control", "Epipolar geometry, Kalman fusion, SLAM loop closure, Inverse Kinematics.")
      ),
      workingPrinciples = "Compute Exact Spatial Tensor Dimensions -> Compare Standard vs Depthwise MAC Operations -> Apply NMS & mAP -> Validate Kinodynamic Limits.",
      architectureComponents = "Tensor Shape Verifier -> MACs Compute Profiler -> Geometry/Safety Checker.",
      syntax = """# Exact 2D Convolution Output & Param Formula
out_hw = (in_hw + 2 * pad - k) // stride + 1
params = (k * k * c_in + (1 if bias else 0)) * c_out""",
      exampleSummary = "Verify Conv2D output geometry, trainable parameter counts, and MobileNet Depthwise Separable compute savings cleanly in Python.",
      workingProgram = """# Vision Interview Drills: Conv2D Shape + MobileNet Depthwise Compute Savings
def conv2d_stats(h_in, w_in, c_in, c_out, k=3, stride=1, pad=1):
    h_out = (h_in + 2 * pad - k) // stride + 1
    w_out = (w_in + 2 * pad - k) // stride + 1
    std_params = (k * k * c_in + 1) * c_out
    std_macs = h_out * w_out * k * k * c_in * c_out
    # Depthwise (k*k per channel) + Pointwise (1x1 across channels)
    dw_pw_macs = (h_out * w_out * k * k * c_in) + (h_out * w_out * c_in * c_out)
    return (h_out, w_out, c_out), std_params, std_macs, dw_pw_macs

shape, params, mac_std, mac_mob = conv2d_stats(112, 112, c_in=32, c_out=64, k=3, stride=2, pad=1)
print(f"Conv Output Shape: {shape}, Standard Params: {params:,}")
print(f"Standard MACs={mac_std:,} vs MobileNet DW+PW MACs={mac_mob:,} -> Speedup={mac_std/mac_mob:.2f}x")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python cv_robotics_math.py` to compute exact Conv shapes and Depthwise MAC savings.",
      sampleInput = "112x112x32 tensor through 64 3x3 stride-2 pad-1 filters",
      expectedOutput = """Conv Output Shape: (56, 56, 64), Standard Params: 18,496
Standard MACs=57,802,752 vs MobileNet DW+PW MACs=7,323,648 -> Speedup=7.89x""",
      lineByLineExplanation = listOf(
        AiLineExplanation("(h_in + 2*pad - k) // stride + 1", "Stride 2 with `k=3, pad=1` halves spatial resolution cleanly (`112 -> 56`)!"),
        AiLineExplanation("mac_std / mac_mob", "Demonstrates why Depthwise Separable Convolutions enable real-time 30+ FPS mobile vision (`~8x` fewer multiplies!).")
      ),
      realWorldApplications = listOf("Autonomous Vision, Drone/SLAM Perception, Edge Camera Engineering interviews"),
      advantages = listOf("Instant quantitative answers on tensor shapes, latency budgets, and edge optimization"),
      disadvantages = listOf("Ignoring spatial receptive field size causes small distant signs to disappear after aggressive stride downsampling"),
      practicalUseCases = listOf("Adding `1x1` pointwise bottlenecks to slash parameter counts cleanly before global pooling"),
      importantNotes = listOf("Check why **NMS** happens *after* per-class filtering in multi-class detection: you want a 'rider' box and overlapping 'motorcycle' box to BOTH survive, suppressing only same-class duplicates!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How does Depthwise Separable Convolution achieve ~8–9x fewer FLOPs than a standard 3x3 Convolution?", "Standard conv mixes spatial height/width AND cross-channel depth simultaneously in one expensive `3*3*C_in*C_out` step. Depthwise Separable splits this into lightweight spatial `3*3` filtering per channel individually, followed by `1*1` pointwise channel mixing.")
      ),
      practiceQuestions = listOf("Calculate parameter count for `MobileNet DW + PW`: `(3*3*32) + (32*64) = 2,336` vs `18,496`!"),
      mcqs = listOf(
        AiLessonMcq("What output dimensions result from passing a `64x64x16` tensor through `3x3` Conv filters with `stride=2, padding=1` and `32` output channels?", listOf("`32x32x32`", "`64x64x32`", "`31x31x16`", "`16x16x64`"), 0, "`((64 + 2*1 - 3) // 2) + 1 = (63 // 2) + 1 = 32` spatial, `32` channels."),
        AiLessonMcq("Why does `1x1` Convolution matter inside ResNet Bottlenecks and MobileNet?", listOf("Projects and compresses channel depth cheaply across every pixel location", "Rotates images 90 degrees", "Computes JPEG Huffman codes", "Disables bias parameters"), 0, "`1x1` convolutions act like per-pixel MLPs mixing channels linearly at low cost.")
      )
    ),
    AiLesson(
      id = "ai_t_217", number = 217, module = AiModule.MODULE_15, level = AiLevel.ADVANCED,
      topicName = "AI System Design Case Studies",
      introduction = "Senior AI roles hinge on **45-minute open-ended System Design**: 'Design YouTube Home Recommendations', 'Design Enterprise PDF RAG', or 'Design Real-Time Fraud Detection'—no coding syntax required, pure architecture.",
      definition = "AI System Design structures ambiguous product goals into explicit latency/scale constraints, data & label pipelines, baseline-to-SOTA model tiers, offline vs online metrics, and cold-start/drift mitigation.",
      detailedExplanation = "Never dive straight into Transformer equations! Follow a crisp 5-step rubric: **1. Clarify Scope & Metrics** (Latency `<100ms`? QPS? Precision vs Recall? Business KPIs like Click-Through or Chargeback Loss!), **2. Data & Labeling** (Implicit clicks vs delayed fraud chargebacks, negative sampling!), **3. Two-Stage / Baseline Architecture** (Fast Rule/Linear -> Candidate ANN -> Deep Ranker), **4. Serving & Caching**, and **5. Shadow/Canary + Feedback Loops**.",
      completeConceptInfo = "The Golden System Design Checklist: Requirements & SLA -> Business + Offline Metrics -> Feature Engineering (Batch vs Streaming) -> 2-Stage Modeling -> Serving Latency Budget -> Drift & Feedback Loops.",
      importantTerminology = listOf(
        AiTermItem("Two-Stage Retrieval + Ranking", "Fast approximate nearest-neighbor retrieval (`O(log N)` across 10M items) narrowing down to ~500 items scored deeply at <50ms."),
        AiTermItem("Delayed & Implicit Feedback", "Recognizing that skipping a video takes 1 sec while credit fraud chargebacks arrive 30 days later.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Search, Ads & Recommendations", "Two-Tower Retrieval -> Feature Store -> Deep Cross Ranker -> Diversity Rerank."),
        AiClassificationItem("GenAI & Enterprise RAG Systems", "Ingestion Chunk Pipeline -> Hybrid Index -> Guardrails -> Semantic Cache -> Model Router.")
      ),
      workingPrinciples = "Clarify QPS & Latency SLA -> Budget Ms per Stage -> Pick Online + Offline Metrics -> Address Cold Start & Position Bias -> Define Canary Rollout.",
      architectureComponents = "API Gateway & Cache -> Streaming Feature Store -> Candidate Retriever -> Ranker/LLM -> Async Eval Logger.",
      syntax = """# End-to-End 100ms Latency Budget Allocator
budget_ms = {"auth_parse": 5, "feature_fetch": 15, "ann_retrieve": 20, "ranker": 45, "rerank": 15}""",
      exampleSummary = "Verify latency budget feasibility across a Two-Stage AI Recommendation / RAG serving pipeline under strict 120ms SLA.",
      workingProgram = """# AI System Design: Latency & QPS Capacity Budget Checker
sla_budget_ms = 120.0
stages_ms = [
    ("Gateway + Cache Check", 6.0),
    ("Streaming Feature Store", 18.0),
    ("HNSW Vector Retrieval (10M -> 300)", 22.0),
    ("Cross-Feature Deep Ranker (300 items)", 52.0),
    ("Business Diversity & Guardrails", 10.0),
]
total_ms = sum(ms for _, ms in stages_ms)
margin = sla_budget_ms - total_ms

for name, ms in stages_ms:
    print(f"  {name:38} -> {ms:4.1f} ms ({ms/sla_budget_ms:4.0%})")
print(f"Total P95 Latency={total_ms:.1f}ms / {sla_budget_ms:.0f}ms SLA | Headroom={margin:.1f}ms ({'PASS' if margin >= 0 else 'OVER BUDGET'})")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python sysdesign_latency_budget.py` to audit per-stage serving latency allocations.",
      sampleInput = "5 serving stages targeting a 120ms real-time P95 SLA",
      expectedOutput = """  Gateway + Cache Check                  ->  6.0 ms (  5%)
  Streaming Feature Store                -> 18.0 ms ( 15%)
  HNSW Vector Retrieval (10M -> 300)     -> 22.0 ms ( 18%)
  Cross-Feature Deep Ranker (300 items)  -> 52.0 ms ( 43%)
  Business Diversity & Guardrails        -> 10.0 ms (  8%)
Total P95 Latency=108.0ms / 120ms SLA | Headroom=12.0ms (PASS)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("HNSW Vector Retrieval (10M -> 300)", "Scoring 10 million items directly with a deep network takes seconds; ANN vector pruning hits 22ms!"),
        AiLineExplanation("Headroom=12.0ms", "Leaving 10% safety headroom covers garbage collection and minor network jitter cleanly.")
      ),
      realWorldApplications = listOf("Senior MLE & Staff AI Architect system design interviews"),
      advantages = listOf("Structured SLA and bottleneck math impresses interviewers far more than buzzword bingo"),
      disadvantages = listOf("Forgetting **Position Bias** (top-slot items naturally get clicked even if mediocre) ruins click-trained rankers"),
      practicalUseCases = listOf("Adding **Semantic Redis Caching** in RAG chatbots so identical top FAQs return in 5ms at $0 GPU cost"),
      importantNotes = listOf("Always address **Training–Serving Skew** in system design: computing a feature differently in Python offline notebooks vs Go/Java live microservices silently ruins accuracy! Use a unified **Feature Store**."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What is **Training–Serving Skew** and how does a Feature Store prevent it?", "Skew happens when offline training SQL calculates a rolling 7-day average slightly differently from live online microservices (different timezones, null handling, or staleness). A Feature Store computes definitions once and serves consistent values to both batch training and online inference.")
      ),
      practiceQuestions = listOf("Notice why you cannot cache personalized user feeds identically across users—what parts *can* you pre-compute offline via batch jobs?"),
      mcqs = listOf(
        AiLessonMcq("Why do huge 10M-item search and recommendation feeds split into Two Stages (Retrieval -> Ranking)?", listOf("Running heavy deep cross-networks on all 10M items misses millisecond latency budgets, whereas ANN narrows to ~500 candidates first", "Databases reject >500 rows", "Accuracy gets worse with fewer items", "SQL bans joins"), 0, "Two-stage funneling balances massive catalog coverage with crisp millisecond serving."),
        AiLessonMcq("What causes Position Bias in search/recommendation click logs?", listOf("Users click Position #1 disproportionately simply because it sits on top, regardless of true relevance", "GPUs overheat vertically", "Vectors lose normalization", "BatchNorm resets weights"), 0, "Models trained naively on raw clicks over-reward whichever slot was already shown first.")
      )
    ),
    AiLesson(
      id = "ai_t_218", number = 218, module = AiModule.MODULE_15, level = AiLevel.ADVANCED,
      topicName = "MLOps, Deployment & Latency Interviews",
      introduction = "Building a clever Jupyter notebook takes days; keeping an AI API fast, affordable, quantized, batched cleanly, and crash-free under 5,000 requests/sec is what earns top MLOps/Infra salaries.",
      definition = "MLOps & Latency Optimization Interviews test serving mechanics—**Dynamic Batching**, **Continuous Batching** (vLLM/PagedAttention), **INT4/FP8 Quantization**, **Speculative Decoding**, and **Memory-Bandwidth vs Compute-Bound** GPU bottlenecks.",
      detailedExplanation = "A crucial senior insight: during LLM **Prefill** (processing the 4,000-token prompt in parallel), GPUs are **Compute-Bound** (saturated matrix multiplications). During autoregressive **Decode** (emitting 1 token at a time), reading 70 GB of weights just to multiply 1 vector leaves Tensor Cores 98% idle—making decoding heavily **Memory-Bandwidth Bound**! That's why **Continuous Batching** and **INT4 Quantization** quadruple throughput!",
      completeConceptInfo = "Latency Acceleration Toolkit: Dynamic/Continuous Batching (vLLM PagedAttention), INT4/AWQ Weight Quantization, Speculative Decoding (tiny draft model verified in 1 big forward pass), ONNX/TensorRT compilation.",
      importantTerminology = listOf(
        AiTermItem("Prefill vs Decode Phases", "Prefill processes all prompt tokens in parallel (compute-bound, sets TTFT); Decode generates tokens 1-by-1 (memory-bandwidth-bound, sets TPOT)."),
        AiTermItem("Continuous Batching (PagedAttention)", "Slots newly arriving user requests immediately into finished sequence slots instead of waiting for the longest sentence in a static batch.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Throughput Optimizers", "vLLM PagedAttention, TensorRT-LLM, Dynamic Batching queues."),
        AiClassificationItem("Per-Token Speedups", "INT4/FP8 Quantization, Speculative Decoding, Prefix KV Caching.")
      ),
      workingPrinciples = "Profile Compute vs Memory Bound -> Enable Continuous Paged Batching -> Quantize Weights (FP8/INT4) -> Cache Shared System Prompts -> Autoscale on Queue Depth.",
      architectureComponents = "Request Queue -> Dynamic/Continuous Batcher -> Quantized Runtime (vLLM/ONNX) -> Prefix KV Cache -> Latency Telemetry.",
      syntax = """# Autoregressive Roofline Memory-Bandwidth Throughput Bound
max_tokens_per_sec ≈ gpu_memory_bandwidth_GBs / active_model_weights_GB""",
      exampleSummary = "Calculate theoretical maximum single-stream LLM token/sec throughput directly from GPU memory bandwidth vs model quantization precision.",
      workingProgram = """# LLM Serving Roofline Estimator: Memory-Bandwidth Bottleneck (FP16 vs INT4)
gpu_mem_bandwidth_gbs = 900.0   # e.g., RTX 4090 / A100-class ~0.9-1.5 TB/s
model_params_billions = 8.0

for prec, bytes_per_param in [("FP16 (2 bytes)", 2.0), ("INT8 (1 byte)", 1.0), ("INT4 (0.5 byte)", 0.5)]:
    weight_gb = model_params_billions * bytes_per_param
    # Every single generated token must stream all active weights once from VRAM!
    max_tps = gpu_mem_bandwidth_gbs / weight_gb
    print(f"8B Model @ {prec:15} -> Weights={weight_gb:4.1f} GB | Bandwidth Cap={max_tps:5.1f} tok/s")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python llm_roofline_tps.py` to compute why INT4 quantization accelerates decoding 4x cleanly.",
      sampleInput = "8B model streaming across 900 GB/s VRAM bandwidth at FP16, INT8, and INT4",
      expectedOutput = """8B Model @ FP16 (2 bytes)   -> Weights=16.0 GB | Bandwidth Cap= 56.2 tok/s
8B Model @ INT8 (1 byte)    -> Weights= 8.0 GB | Bandwidth Cap=112.5 tok/s
8B Model @ INT4 (0.5 byte)  -> Weights= 4.0 GB | Bandwidth Cap=225.0 tok/s""",
      lineByLineExplanation = listOf(
        AiLineExplanation("gpu_mem_bandwidth_gbs / weight_gb", "Proves mathematically why cutting bit-width 4x boosts single-user token/sec throughput almost 4x—because decoding transfers huge weight matrices per single token!"),
        AiLineExplanation("Batch size > 1", "Continuous batching shares that single weight read across 32 concurrent users simultaneously, restoring GPU compute utilization!")
      ),
      realWorldApplications = listOf("Designing scalable LLM inference clusters & cost-per-million-token SLAs"),
      advantages = listOf("Roofline mental math instantly flags whether you need quantization, batching, or multi-GPU tensor parallelism"),
      disadvantages = listOf("Large static batches raise per-user latency unless Continuous Batching interleaves token steps"),
      practicalUseCases = listOf("Using **Prefix KV Caching** when 100% of users share the exact same 3,000-token system prompt + tools definition"),
      importantNotes = listOf("Know **Speculative Decoding**: a tiny 0.5B draft model proposes 5 easy tokens fast, and the 70B verifier scores all 5 in ONE parallel Prefill-like step—giving 2x–3x speedup with mathematically **zero output distribution change**!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why is autoregressive LLM generation (`batch_size=1`) Memory-Bandwidth Bound while prompt Prefill is Compute-Bound?", "Prefill feeds hundreds of prompt tokens through tensor cores simultaneously (`high arithmetic intensity`). Single-token Decode streams gigabytes of model weights from VRAM just to perform tiny vector-matrix ops for 1 token, leaving compute units waiting on memory bandwidth.")
      ),
      practiceQuestions = listOf("Notice why running `batch=1` vs `batch=16` leaves weight-read cost roughly unchanged—how does Continuous Batching exploit that?"),
      mcqs = listOf(
        AiLessonMcq("How does **Speculative Decoding** accelerate a 70B LLM with zero mathematical change to its output quality?", listOf("A fast tiny draft model proposes 4–5 candidate tokens verified simultaneously in one parallel pass by the 70B model", "It deletes 50% of weights randomly", "It raises temperature to 3.0", "It drops attention layers"), 0, "Exact rejection sampling guarantees identical output probabilities while batching verification steps."),
        AiLessonMcq("Why did vLLM's **PagedAttention** dramatically increase serving concurrency?", listOf("Eliminates contiguous KV-cache fragmentation by storing KV blocks in non-contiguous memory pages like OS virtual RAM", "Compresses images to BMP", "Runs Python single-threaded", "Bans >512 tokens"), 0, "Paged memory blocks cut wasted KV over-allocation from ~60% down to <4%.")
      )
    ),
    AiLesson(
      id = "ai_t_219", number = 219, module = AiModule.MODULE_15, level = AiLevel.BEGINNER,
      topicName = "Portfolio, GitHub & Kaggle Strategy",
      introduction = "Listing `'Titanic Survival & MNIST'` on an AI resume signals tutorial copy-pasting. A sharp portfolio proves you solve messy real-world problems cleanly end-to-end.",
      definition = "AI Portfolio Strategy curates 3–4 reproducible, well-documented engineering projects showcasing original data curation, quantitative error analysis, clean modular Python/Kotlin code, and live demos.",
      detailedExplanation = "Recruiters and hiring managers spend ~30 seconds scanning a GitHub repo! What catches eyes instantly? Clean `README.md` architecture diagrams, reproducible `requirements.txt` / Docker / live Streamlit or Android demo GIFs, honest **Ablation Tables** (`TF-IDF Baseline 0.78 F1 -> DeBERTa + Calibration 0.91 F1`), and documented failure analyses—NOT monolithic 2,000-line unnamed `Untitled4.ipynb` dumps!",
      completeConceptInfo = "The 3-Project Winning Portfolio Formula: 1. **Classic Tabular/Time-Series + XAI** (feature engineering + leakage discipline + SHAP), 2. **Applied NLP/RAG GenAI System** (hybrid eval + guardrails), 3. **Deployed Edge/CV/Full-Stack App** (like Android/FastAPI shipping real inference).",
      importantTerminology = listOf(
        AiTermItem("Ablation Study Table", "Clean comparison proving *each* added engineering step actually improved holdout metric over a simple baseline."),
        AiTermItem("Kaggle Grandmaster Habit", "Rigorous Validation-Split mirroring (`Stratified` / `Group` / `Time-Series`) before submitting any prediction.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Engineering-First Repos", "Clean `src/`, pytest unit tests, typing, CI lints, latency/memory benchmarks."),
        AiClassificationItem("Kaggle Competition Skill", "Ensembling diverse model families, leak hunting, disciplined CV-over-Public-LB trust.")
      ),
      workingPrinciples = "Pick Genuine Niche Problem -> Establish Simple Baseline -> Log Controlled Experiments -> Package Clean Modules & Tests -> Document Architecture + Demo.",
      architectureComponents = "Problem README + GIF -> Modular `src/` + Tests -> Ablation Results Table -> Live Hosted / Edge App.",
      syntax = """# Portfolio README Experiment Comparison Standard
# | Experiment            | Val F1 | P95 Latency | Notes |
# | Logistic TF-IDF       | 0.79   | 2 ms        | Solid fast baseline |
# | Hybrid RRF + Reranker | 0.91   | 48 ms       | Production choice   |""",
      exampleSummary = "Validate an engineering repo quality & ablation completeness checklist automatically across sample project metadata.",
      workingProgram = """# AI Portfolio Readiness & Ablation Hygiene Checker
projects = [
    {"name": "titanic_tutorial_copy", "unique_data": False, "has_baseline": False, "has_tests": False, "has_demo": False},
    {"name": "hybrid_rag_citations",  "unique_data": True,  "has_baseline": True,  "has_tests": True,  "has_demo": True},
]

for p in projects:
    checks = [p["unique_data"], p["has_baseline"], p["has_tests"], p["has_demo"]]
    score = sum(checks)
    verdict = "INTERVIEW_READY" if score >= 3 else "NEEDS_UPGRADE (Tutorial Clone Risk)"
    print(f"{p['name']:22} | Hygiene Score={score}/4 -> {verdict}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python portfolio_auditor.py` to benchmark portfolio artifacts objectively.",
      sampleInput = "Comparison between a tutorial clone and an engineering-grade RAG repository",
      expectedOutput = """titanic_tutorial_copy  | Hygiene Score=0/4 -> NEEDS_UPGRADE (Tutorial Clone Risk)
hybrid_rag_citations   | Hygiene Score=4/4 -> INTERVIEW_READY""",
      lineByLineExplanation = listOf(
        AiLineExplanation("has_baseline", "Proving how much your complex architecture actually beat a 5-line Logistic/TF-IDF baseline shows real engineering maturity!"),
        AiLineExplanation("has_tests", "Unit tests checking data schemas, zero-norm guards, and API contracts separate software-ready ML engineers from hobbyists.")
      ),
      realWorldApplications = listOf("Standing out in campus placements and junior-to-senior ML screening"),
      advantages = listOf("One polished deployed repo with clear metrics beats 15 half-finished tutorial clones"),
      disadvantages = listOf("Overfitting Kaggle public leaderboards instead of local CV collapses rankings at final private shakeup"),
      practicalUseCases = listOf("Embedding a 15-second screen recording demo right at the top of every GitHub README"),
      importantNotes = listOf("Kaggle Golden Rule: **Trust your local Cross-Validation scheme over noisy Public Leaderboard bumps**, and never submit without checking identical train/test ID leaks!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("When an interviewer asks you to walk through a past AI project, what makes candidates fail vs stand out?", "Weak candidates recite generic libraries ('I imported sklearn and got 95%'). Strong candidates explain **why** they rejected simpler baselines, how they prevented data leakage, which edge cases broke initially, and what measurable product impact or latency metrics resulted.")
      ),
      practiceQuestions = listOf("Write a short 3-row Markdown Ablation Table documenting one of Module 14's projects with latency and F1 trade-offs."),
      mcqs = listOf(
        AiLessonMcq("Why should an AI portfolio README always report a simple **Baseline** alongside the final neural model?", listOf("Proves the added complexity and latency genuinely delivered measurable improvement", "Slows down reading", "Hides test scores", "Disables unit tests"), 0, "Engineering value comes from verified incremental lift over fast baselines."),
        AiLessonMcq("In Kaggle competitions, what rule protects you from plummeting in the final Private Leaderboard shakeup?", listOf("Trust a clean leak-free local Cross-Validation score over chasing tiny Public LB bumps", "Train directly on test labels", "Copy top notebook seeds blindly", "Drop validation splits"), 0, "Public LB scores a small fixed subset and overfits rapidly if probed repeatedly.")
      )
    ),
    AiLesson(
      id = "ai_t_220", number = 220, module = AiModule.MODULE_15, level = AiLevel.BEGINNER,
      topicName = "AI Career Roles",
      introduction = "'I want an AI job' spans half a dozen wildly different daily realities—from wrangling petabyte pipelines and optimizing CUDA kernels to building GenAI apps or proving theorems.",
      definition = "AI Career Roles specialize across **AI/ML Engineer**, **Applied LLM / GenAI Engineer**, **Data Scientist**, **MLOps / Platform Engineer**, **Computer Vision / Robotics Engineer**, and **AI Research Scientist**.",
      detailedExplanation = "Matching your strengths cleanly avoids misaligned interview loops: **Data Scientists** focus heavily on experimentation, SQL/A-B statistics, causal inference, and business decision insights. **ML / AI Engineers** write production Python/C++/Kotlin, wrap models in fast APIs, and optimize latency. **MLOps Engineers** master Kubernetes, feature stores, CI/CD, GPU clusters, and drift monitors. **Research Scientists** publish novel architectures and training algorithms.",
      completeConceptInfo = "Role Fit Compass: Love Statistics & Business Experiments -> Data Scientist; Love Shipping Code, APIs, RAG & Models -> AI/ML Engineer; Love Distributed GPU Infra & Reliability -> MLOps; Love Novel Math & Papers -> Research Scientist.",
      importantTerminology = listOf(
        AiTermItem("Applied AI / GenAI Engineer", "Focuses on LLM orchestration, RAG hybrid search, fine-tuning LoRA, structured eval suites, and product UX."),
        AiTermItem("MLOps / ML Platform Engineer", "Builds reproducible cluster training pipelines, model registries, GPU autoscaling, and live telemetry.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Product & App Builders", "AI Software Engineer, Applied GenAI Engineer, Mobile Edge AI Developer."),
        AiClassificationItem("Data, Infra & Core Science", "Data Scientist, MLOps Platform Engineer, CV/Robotics Engineer, Research Scientist.")
      ),
      workingPrinciples = "Assess Strengths (Stats vs Systems vs Math) -> Inspect Daily Role Split -> Align Target Resume Keywords & Interview Prep.",
      architectureComponents = "Skill Affinity Input -> Role Matcher -> Core Responsibility Profile.",
      syntax = """# Career Role Affinity Mapper
best_role = max(roles, key=lambda r: overlap(your_strengths, r.core_skills))""",
      exampleSummary = "Match an aspiring candidate's skill weights cleanly across major AI industry career tracks.",
      workingProgram = """# AI Career Role Compass Matcher
role_weights = {
    "AI / ML Engineer":    {"python_swe": 0.35, "ml_dl": 0.35, "apis_cloud": 0.20, "stats_ab": 0.10},
    "Data Scientist":      {"python_swe": 0.15, "ml_dl": 0.25, "apis_cloud": 0.10, "stats_ab": 0.50},
    "MLOps Engineer":      {"python_swe": 0.35, "ml_dl": 0.15, "apis_cloud": 0.45, "stats_ab": 0.05},
    "Applied GenAI Eng":   {"python_swe": 0.40, "ml_dl": 0.30, "apis_cloud": 0.25, "stats_ab": 0.05},
}
student_profile = {"python_swe": 9, "ml_dl": 8, "apis_cloud": 7, "stats_ab": 4}

ranked = []
for role, w in role_weights.items():
    fit = sum(student_profile[k] * ratio for k, ratio in w.items())
    ranked.append((round(fit, 2), role))

for score, role in sorted(ranked, reverse=True):
    print(f"Role Fit Score={score:4.2f} -> {role}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python career_role_compass.py` to rank role alignment by skill weights.",
      sampleInput = "Student strong in Python software engineering & ML/DL `(9, 8, 7, 4)`",
      expectedOutput = """Role Fit Score=8.15 -> Applied GenAI Eng
Role Fit Score=7.75 -> AI / ML Engineer
Role Fit Score=7.70 -> MLOps Engineer
Role Fit Score=6.05 -> Data Scientist""",
      lineByLineExplanation = listOf(
        AiLineExplanation("role_weights", "Highlights how heavy Statistics/A-B testing differentiates Data Science from heavy Software/API focus in AI Engineering."),
        AiLineExplanation("sorted(ranked, reverse=True)", "Guides targeted resume tailoring instead of scattering generic applications.")
      ),
      realWorldApplications = listOf("Career track planning for CS undergraduates and transitioning software engineers"),
      advantages = listOf("Prevents studying wrong topics (e.g., memorizing proofs when applying for production GenAI API engineering)"),
      disadvantages = listOf("Startup roles frequently blend 'AI Engineer + MLOps + Backend' into one generalist hat"),
      practicalUseCases = listOf("Check the Career Path view in Pbrain's Interview & Career tab for detailed skills across all roles"),
      importantNotes = listOf("Notice a massive industry shift: strong **Software Engineering fundamentals** (clean APIs, tests, async code, SQL, evaluation harnesses) now unlock more Applied AI jobs than pure Kaggle tinkering alone!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How do daily responsibilities differ between a Data Scientist and an ML Engineer?", "A Data Scientist focuses on exploratory data analysis, A/B hypothesis testing, SQL metrics, and business decision recommendations; an ML Engineer focuses on production code, model latency/throughput optimization, CI/CD pipelines, and scalable API deployment.")
      ),
      practiceQuestions = listOf("Edit `student_profile` to `stats_ab = 10` and verify which role jumps to #1."),
      mcqs = listOf(
        AiLessonMcq("Which AI career role focuses primarily on statistical A/B experimentation, causal inference, and business decision metrics?", listOf("Data Scientist", "MLOps Kubernetes Engineer", "Firmware Robotics C++ Engineer", "GPU Kernel Architect"), 0, "Data Science bridges statistical inference, SQL analytics, and product strategy."),
        AiLessonMcq("Which role owns reproducible model registries, GPU cluster autoscaling, canary deploys, and PSI drift alerts?", listOf("MLOps / ML Platform Engineer", "Prompt Copywriter", "UI Illustrator", "Data Entry Clerk"), 0, "MLOps hardens model training and serving infrastructure reliably.")
      )
    ),
    AiLesson(
      id = "ai_t_221", number = 221, module = AiModule.MODULE_15, level = AiLevel.INTERMEDIATE,
      topicName = "Essential AI Skills Matrix",
      introduction = "Scattered tutorial hopping leaves dangerous skill gaps—knowing SQL + Python + Git fluently alongside PyTorch, Evals, and Docker makes you hireable immediately.",
      definition = "The Essential AI Skills Matrix organizes production competencies across five core tiers: **Programming & SWE**, **Math & Foundations**, **Classical ML & Data**, **Deep Learning & GenAI/CV**, and **Deployment, Evals & Safety**.",
      detailedExplanation = "Too many learners dive straight into fine-tuning 70B Transformers while unable to write clean unit tests, SQL window joins, or leak-free `scikit-learn` baselines! Scoring yourself honestly (`0 = None`, `1 = Conceptual`, `2 = Built Project`, `3 = Production Mastery`) reveals the exact bottleneck blocking your next offer.",
      completeConceptInfo = "The Non-Negotiable Base Trio: 1. Fluency in **Python + DSA + Git**, 2. **SQL & Data Cleaning**, 3. **Evaluation Hygiene** (Cross-Validation, Confusion Matrix, RAG Faithfulness).",
      importantTerminology = listOf(
        AiTermItem("T-Shaped Engineer", "Solid working baseline across all 5 AI layers paired with deep mastery in 1–2 vertical specialties (e.g., RAG/LLMs or Edge CV)."),
        AiTermItem("Eval-Driven Development", "Writing automated benchmark tests *before* iterating prompts or architectures—analogous to TDD in software.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Core Engineering & Data", "Python, OOP, SQL, Pandas/NumPy, Git, Docker, FastAPI."),
        AiClassificationItem("AI Modeling & Guardrails", "Scikit-learn, PyTorch, Hugging Face, RAG/Vector DBs, XAI/SHAP, Evals.")
      ),
      workingPrinciples = "Audit 5 Matrix Pillars -> Identify Lowest Critical Tier -> Assign Targeted Mini-Project -> Re-Evaluate Monthly.",
      architectureComponents = "5-Pillar Competency Grid -> Gap Detector -> Priority Learning Queue.",
      syntax = """# Target T-Shaped Readiness Threshold
ready = all(score >= 2 for score in core_pillars) and max(specialties) >= 3""",
      exampleSummary = "Audit a candidate's 5-pillar AI Skills Matrix to spot the exact gap blocking production readiness.",
      workingProgram = """# AI T-Shaped Skills Matrix Gap Analyzer (0=None, 1=Basic, 2=Project, 3=Prod)
skills = {
    "Python_Git_Testing": 3,
    "Math_Prob_Metrics":  2,
    "SQL_Data_Preproc":   1,  # Bottleneck!
    "PyTorch_RAG_GenAI":  3,
    "Docker_API_Eval":    2,
}

gaps = [k for k, lvl in skills.items() if lvl < 2]
avg = sum(skills.values()) / len(skills)
print(f"Overall Readiness Avg: {avg:.2f}/3.0")
print("Critical Bottlenecks (< Project Level 2):", gaps)
print("Recommended Immediate Focus:", gaps[0] if gaps else "Mock System Design & Interview Drills!")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python skills_matrix_audit.py` to pinpoint weakest engineering foundations.",
      sampleInput = "5-pillar self-assessment showing SQL/Data gap at level 1",
      expectedOutput = """Overall Readiness Avg: 2.20/3.0
Critical Bottlenecks (< Project Level 2): ['SQL_Data_Preproc']
Recommended Immediate Focus: SQL_Data_Preproc""",
      lineByLineExplanation = listOf(
        AiLineExplanation("if lvl < 2", "Notice how `SQL_Data_Preproc` at Level 1 drags down even strong `PyTorch` Level 3 expertise—industry models begin in SQL warehouses!"),
        AiLineExplanation("T-Shaped", "Requires >=2 across foundational tiers alongside deep specialty >=3.")
      ),
      realWorldApplications = listOf("Self-auditing before internship or full-time technical applications"),
      advantages = listOf("Eliminates tutorial fatigue by focusing effort strictly on highest-leverage gaps"),
      disadvantages = listOf("Chasing shiny new weekly AI hype tools without locking down Python, SQL, and Eval fundamentals"),
      practicalUseCases = listOf("Practicing Eval-Driven Development on every LLM prompt or classifier tweak"),
      importantNotes = listOf("80% of real enterprise AI bugs begin in messy SQL joins, timestamps, encodings, and evaluation splits—never treat Data Engineering as 'below' modeling!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What does 'Eval-Driven Development' mean in modern AI Engineering?", "Just like Test-Driven Development writes unit tests first, Eval-Driven Development curates 50–500 labeled golden test queries and automated pass criteria *before* tweaking prompts, chunk sizes, or fine-tuning runs.")
      ),
      practiceQuestions = listOf("Evaluate your own 5 numbers in `skills` honestly and pick your single next weekend build."),
      mcqs = listOf(
        AiLessonMcq("What defines a 'T-Shaped' AI Engineer?", listOf("Broad working competency across data, math, APIs, and evals plus deep mastery in 1–2 specialties", "Knowing only one Python library deeply while ignoring SQL and testing", "Collecting certificates with zero projects", "Writing only raw assembly"), 0, "T-shaped engineers collaborate across stacks while bringing deep specialist insight."),
        AiLessonMcq("Why is **SQL & Data Preprocessing** considered non-negotiable even for GenAI Engineers?", listOf("Production data, RAG metadata filtering, user logs, and eval datasets live primarily in SQL/tabular warehouses", "PyTorch embeds SQL automatically", "LLMs emit SQL only", "Docker requires SQL keys"), 0, "Real AI inputs originate from databases and event pipelines.")
      )
    ),
    AiLesson(
      id = "ai_t_222", number = 222, module = AiModule.MODULE_15, level = AiLevel.ADVANCED,
      topicName = "Complete 6-Month AI Mastery Roadmap",
      introduction = "Congratulations on reaching Topic 222! Turning knowledge across these 15 modules into genuine career mastery happens through disciplined weekly shipping—not passive video binges.",
      definition = "A Complete 6-Month AI Mastery Roadmap sequences structured sprints across Foundations (Python + Math), Tabular ML, Deep Learning (PyTorch + CNNs/Transformers), Modern NLP/RAG/CV Projects, and Interview + Production Deployment.",
      detailedExplanation = "Split 24 weeks into **Four 6-Week Shipping Sprints**: Month 1–1.5 locks Python, SQL, Linear Algebra/Probability, NumPy/Pandas. Month 1.5–3 ships 2 leak-free Scikit-learn/XGBoost projects with SHAP. Month 3–4.5 builds PyTorch NNs, CNNs, and Transformer/RAG pipelines with real benchmarks. Month 4.5–6 wraps a flagship capstone in FastAPI/Android + Docker, writes tests, and runs daily coding + system design mock drills!",
      completeConceptInfo = "Golden 70/30 Rule: Spend 30% reading/watching theory and **70% coding real programs, debugging bugs, running evals, and shipping projects!**",
      importantTerminology = listOf(
        AiTermItem("70/30 Build Ratio", "Allocating at least 70% of study hours to hands-on coding, experiments, and error analysis rather than passive tutorials."),
        AiTermItem("Capstone Deployment", "Shipping a live tested endpoint or Android app complete with architecture docs, unit tests, and benchmark tables.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Months 1–3 (Core & Classical ML)", "Python, Math intuition, Data Preprocessing, Supervised/Unsupervised ML, XAI."),
        AiClassificationItem("Months 4–6 (DL, GenAI/CV & Job Launch)", "PyTorch, Transformers, Hybrid RAG, Vision/Edge, Docker APIs, Mock Interviews.")
      ),
      workingPrinciples = "Lock Weekly Build Milestone -> Apply 70% Hands-On Practice -> Document Ablations on GitHub -> Drill Coding + System Design Daily -> Launch Applications.",
      architectureComponents = "Sprint 1 (Core Python/Math) -> Sprint 2 (Scikit/XGBoost) -> Sprint 3 (PyTorch/GenAI/CV) -> Sprint 4 (Deploy & Interviews).",
      syntax = """# 24-Week Paced AI Shipping Schedule
roadmap = [("Weeks 1-6", "Python, Math, NumPy/Pandas"), ("Weeks 7-12", "Classical ML & XAI"),
           ("Weeks 13-18", "PyTorch, NLP, RAG & Vision"), ("Weeks 19-24", "Deploy, Docker, Mock Interviews")]""",
      exampleSummary = "Generate a personalized 24-week 6-month AI Mastery study & shipping milestone tracker.",
      workingProgram = """# Complete 6-Month (24-Week) AI Mastery Sprint Planner
sprints = [
    (1, "Weeks 01-06", "Python, Math/Prob, NumPy, Pandas, EDA",     "Mini-Project: Clean EDA + Linear GD from scratch"),
    (2, "Weeks 07-12", "Scikit-learn, Trees, XGBoost, SHAP, Eval",  "Project 1: Fraud / Loan Risk w/ Leak-Free CV & SHAP"),
    (3, "Weeks 13-18", "PyTorch, CNNs, Transformers, Hybrid RAG",   "Project 2: Cited RAG QA + Vision/Digit Classifier"),
    (4, "Weeks 19-24", "FastAPI/ONNX, Guardrails, LeetCode, SysDes","Capstone + 30 Mock Coding & System Design Drills"),
]

weekly_hours = 12
for num, span, topics, deliverable in sprints:
    hands_on_hrs = int(6 * weekly_hours * 0.70)
    print(f"Sprint {num} [{span}] ({hands_on_hrs}h hands-on): {topics}")
    print(f"   -> Ship: {deliverable}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python mastery_roadmap.py` to generate your 24-week hands-on shipping plan.",
      sampleInput = "4 six-week sprints at 12 study hours/week using the 70% build rule",
      expectedOutput = """Sprint 1 [Weeks 01-06] (50h hands-on): Python, Math/Prob, NumPy, Pandas, EDA
   -> Ship: Mini-Project: Clean EDA + Linear GD from scratch
Sprint 2 [Weeks 07-12] (50h hands-on): Scikit-learn, Trees, XGBoost, SHAP, Eval
   -> Ship: Project 1: Fraud / Loan Risk w/ Leak-Free CV & SHAP
Sprint 3 [Weeks 13-18] (50h hands-on): PyTorch, CNNs, Transformers, Hybrid RAG
   -> Ship: Project 2: Cited RAG QA + Vision/Digit Classifier
Sprint 4 [Weeks 19-24] (50h hands-on): FastAPI/ONNX, Guardrails, LeetCode, SysDes
   -> Ship: Capstone + 30 Mock Coding & System Design Drills""",
      lineByLineExplanation = listOf(
        AiLineExplanation("int(6 * weekly_hours * 0.70)", "Enforces 50 hours of real coding per sprint rather than passive playlist completion."),
        AiLineExplanation("deliverable", "Ties every 6-week milestone to a tangible testable artifact in your portfolio.")
      ),
      realWorldApplications = listOf("Structured 6-month self-study, university semester tracks, and coding bootcamp syllabi"),
      advantages = listOf("Breaks overwhelming AI breadth into concrete, momentum-building 6-week wins"),
      disadvantages = listOf("Skipping Month 1–2 fundamentals to jump straight to agent frameworks crumbles quickly in live technical interviews"),
      practicalUseCases = listOf("Pair daily Pbrain quizzes & Judge0 Python practice tabs alongside weekly GitHub commits"),
      importantNotes = listOf("Final Takeaway: Complete all 15 Projects, pass all 3 Quiz tiers, drill the 30 Interview Q&As—and build something users can actually click and test!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What single habit accelerates an AI beginner into a confident engineer fastest over 6 months?", "Building small, real end-to-end projects from scratch and writing automated evaluation tests—debugging why a real dataset fails teaches 10x more than watching ten polished lecture videos.")
      ),
      practiceQuestions = listOf("Bookmark your target capstone project from Module 14 (`196–210`) and schedule Week 1 start right today!"),
      mcqs = listOf(
        AiLessonMcq("According to the 70/30 AI Mastery Rule, how should study time split between passive watching and hands-on building?", listOf("30% theory reading/watching, 70% coding, debugging, evaluating, and shipping", "100% passive playlists", "95% memorizing framework trivia", "0% testing"), 0, "Hands-on debugging and evaluation solidify lasting engineering skill."),
        AiLessonMcq("Why must Months 1–2 lock down Python, Math, and Leak-Free Classical ML before deep agent frameworks?", listOf("Strong data/eval/math foundations transfer permanently across rapidly shifting GenAI wrappers and pass core interviews", "Python bans classes until Month 3", "Deep learning needs no arrays", "Libraries cannot run without SQL"), 0, "Frameworks change yearly; fundamentals and evaluation discipline endure.")
      )
    )
  )
}
