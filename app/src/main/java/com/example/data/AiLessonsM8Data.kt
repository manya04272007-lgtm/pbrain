package com.example.data

import com.example.model.AiClassificationItem
import com.example.model.AiLesson
import com.example.model.AiLessonInterviewQa
import com.example.model.AiLessonMcq
import com.example.model.AiLevel
import com.example.model.AiLineExplanation
import com.example.model.AiModule
import com.example.model.AiTermItem

object AiLessonsM8Data {
  val lessons: List<AiLesson> = listOf(
    // ==================== MODULE 8: NATURAL LANGUAGE PROCESSING (113-127) ====================
    AiLesson(
      id = "ai_t_113", number = 113, module = AiModule.MODULE_8, level = AiLevel.INTERMEDIATE,
      topicName = "Introduction to Natural Language Processing",
      introduction = "Natural Language Processing transforms messy human prose, ambiguity, idioms, and context into computable machine representations.",
      definition = "NLP combines computational linguistics, statistical models, and Deep Transformers to parse, embed, classify, translate, retrieve, and generate human text and speech.",
      detailedExplanation = "Classic NLP flows linearly: Clean Raw Text -> Tokenize -> Normalize (Lemma/Stem) -> Vectorize (BoW/TF-IDF) -> Classify. Modern Neural NLP passes subword token IDs through pretrained contextual encoders (BERT/RoBERTa) or autoregressive decoders (GPT/T5) to resolve polysemy ('apple' fruit vs company) dynamically.",
      completeConceptInfo = "Evolution: Bag-of-Words -> TF-IDF -> Static Word2Vec -> Bidirectional BERT -> Decoder Foundation LLMs.",
      importantTerminology = listOf(
        AiTermItem("Polysemy", "Single word carrying distinct meanings by context (e.g., 'python' snake vs language)."),
        AiTermItem("Morphology", "Word formation from stems, prefixes, and suffixes ('un-believ-able').")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Lexical & Syntactic NLP", "Tokenization, POS tagging, NER, dependency trees."),
        AiClassificationItem("Semantic & Generative NLP", "Embeddings, QA, translation, summarization.")
      ),
      workingPrinciples = "Normalize Unicode -> Tokenize -> Vectorize/Embed -> Sequence Classification or Generation.",
      architectureComponents = "Raw Text -> Tokenizer -> Linguistic/Neural Encoder -> Task Head.",
      syntax = """# Clean NLP preprocessing + lexical diversity score
tokens = re.findall(r"[a-z]+", text.lower())
ttr = len(set(tokens)) / max(1, len(tokens))""",
      exampleSummary = "Measure lexical diversity (Type-Token Ratio) and basic structural sentence statistics on raw prose.",
      workingProgram = """# NLP Text Statistics & Lexical Diversity Inspector
import re

text = input().strip() or "AI enables computers to understand text and language naturally."
tokens = re.findall(r"[a-z]+", text.lower())
unique = set(tokens)
ttr = len(unique) / max(1, len(tokens))
print(f"Words={len(tokens)}, Unique={len(unique)}, Lexical Diversity (TTR)={ttr:.2f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`re`)"),
      executionInstructions = "Run `python nlp_intro.py` with any English sentence.",
      sampleInput = "AI enables computers to understand text and language naturally.",
      sampleStdin = "AI enables computers to understand text and language naturally.",
      expectedOutput = "Words=9, Unique=9, Lexical Diversity (TTR)=1.00",
      lineByLineExplanation = listOf(
        AiLineExplanation("re.findall(r\"[a-z]+\", text.lower())", "Extracts lowercase word tokens discarding punctuation."),
        AiLineExplanation("len(unique) / max(1, len(tokens))", "Calculates Type-Token Ratio richness metric.")
      ),
      realWorldApplications = listOf("Semantic enterprise search", "Support email auto-tagging", "Voice transcription cleanup"),
      advantages = listOf("Unlocks automation over 80% of enterprise knowledge stored in unstructured text"),
      disadvantages = listOf("Sarcasm, domain jargon, and low-resource dialects still pose tricky edge cases"),
      practicalUseCases = listOf("Document complexity & readability scoring"),
      importantNotes = listOf("Always inspect sample real inputs before writing regex cleaning—removing punctuation blindly breaks `'C++'`, `'e-mail'`, and `'don't'`!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why is human language harder for AI than structured SQL tables?", "Because natural language exhibits polysemy, sarcasm, ellipsis, coreference ambiguity, and rich long-range context dependencies.")
      ),
      practiceQuestions = listOf("Preserve contractions like `'don't'` in the regex pattern.", "Compute average word character length."),
      mcqs = listOf(
        AiLessonMcq("What linguistic challenge occurs when one word ('bank' or 'bat') holds unrelated meanings depending on sentence context?", listOf("Quantization", "Polysemy", "Overfitting", "Gradient Clipping"), 1, "Polysemy requires contextual embeddings to resolve word sense."),
        AiLessonMcq("Which sequence correctly traces NLP evolution chronologically?", listOf("GPT -> TF-IDF -> ASCII", "BoW/TF-IDF -> Word2Vec -> Contextual Transformers", "RNN -> Bag-of-Words -> Binary", "LSTM -> Rule Stump -> BoW"), 1, "NLP progressed from sparse BoW/TF-IDF to dense static Word2Vec to contextual Transformers.")
      )
    ),
    AiLesson(
      id = "ai_t_114", number = 114, module = AiModule.MODULE_8, level = AiLevel.INTERMEDIATE,
      topicName = "Text Preprocessing and Cleaning",
      introduction = "Raw scraped text contains HTML tags, broken whitespace, smart quotes, emojis, and case noise—tailoring cleanup to the downstream model avoids deleting useful clues.",
      definition = "Text Preprocessing normalizes Unicode encoding (`NFKC`), collapses stray whitespace/HTML markup, and selectively standardizes casing, numbers, or punctuation suited to classical ML vs Transformer tokenizers.",
      detailedExplanation = "Important nuance: Classical Bag-of-Words / TF-IDF benefits from lowercasing, HTML stripping, and contraction normalization. Modern **BERT/GPT Transformers** ALREADY expect natural mixed casing and punctuation (upper case `'Apple'` vs `'apple'` aids NER, `'!'` signals excitement!), so over-aggressive stripping hurts pretrained LLMs!",
      completeConceptInfo = "Preprocess carefully by target model: TF-IDF -> clean/stem heavily; Pretrained Transformers -> keep natural casing/punctuation, only fix broken HTML/encoding.",
      importantTerminology = listOf(
        AiTermItem("Unicode Normalization (`unicodedata`)", "Collapsing visually identical accented/full-width variants (`NFKC`) consistently."),
        AiTermItem("Destructive vs Lossless Cleaning", "Dropping casing helps small TF-IDF; preserving punctuation helps Transformers.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Structural Sanitization", "HTML unescaping, URL stripping, whitespace collapse."),
        AiClassificationItem("Lexical Normalization", "Lowercasing, accent folding, domain synonym mapping.")
      ),
      workingPrinciples = "`unicodedata.normalize('NFKC', raw)` -> Strip HTML tags -> Collapse multi-spaces -> Optional casing.",
      architectureComponents = "Raw Text -> HTML/Regex Sanitizer -> Unicode Normalizer -> Clean Corpus.",
      syntax = """import html, re, unicodedata
clean = re.sub(r"\s+", " ", html.unescape(re.sub(r"<[^>]+>", " ", raw))).strip()""",
      exampleSummary = "Clean noisy HTML-wrapped user feedback containing entities and irregular spacing safely.",
      workingProgram = """# Production-Safe Text Cleaning Pipeline
import html
import re
import unicodedata

raw = "  <p>Great&amp;fast AI tool!!   Visit https://example.com  </p>\n"
step1 = unicodedata.normalize("NFKC", html.unescape(raw))
step2 = re.sub(r"<[^>]+>", " ", step1)
step3 = re.sub(r"https?://\S+", "[URL]", step2)
cleaned = re.sub(r"\s+", " ", step3).strip()

print("Cleaned Output:", cleaned)""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`html`, `re`, `unicodedata`)"),
      executionInstructions = "Run `python text_clean.py` to normalize messy HTML text into clean uniform prose.",
      sampleInput = "HTML string with &amp; entity, URL, and extra spaces",
      sampleStdin = "",
      expectedOutput = "Cleaned Output: Great&fast AI tool!! Visit [URL]",
      lineByLineExplanation = listOf(
        AiLineExplanation("html.unescape(raw)", "Decodes HTML entities like `&amp;` cleanly before tag removal."),
        AiLineExplanation("re.sub(r\"https?://\\S+\", \"[URL]\", ...)", "Replaces noisy URLs with canonical `[URL]` token instead of fragmented domain garbage.")
      ),
      realWorldApplications = listOf("Preparing web crawls for RAG document chunking", "Sanitizing noisy support tickets"),
      advantages = listOf("Prevents vocabulary bloat from HTML tags and URL hashes"),
      disadvantages = listOf("Blindly stripping symbols breaks code snippets, math formulas, and emotion cues (`!!!`)"),
      practicalUseCases = listOf("Pre-ingestion cleaners for vector search PDFs and web pages"),
      importantNotes = listOf("Do NOT lowercase or strip punctuation when feeding pretrained `bert-base-cased` or LLM prompts!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("When can aggressive text cleaning actually HURT model accuracy?", "Removing capitalization harms Named Entity Recognition (`US` vs `us`), stripping punctuation erases sentiment/code structure, and deleting `'not'` in stopwords flips `'not happy'` to `'happy'`!")
      ),
      practiceQuestions = listOf("Also normalize email addresses to `[EMAIL]` cleanly.", "Handle missing `None` string safely."),
      mcqs = listOf(
        AiLessonMcq("Why should you keep natural capitalization and punctuation before feeding a pretrained GPT/BERT-Cased model?", listOf("Pretrained subword tokenizers use casing/punctuation as valuable NER & syntactic cues", "Transformers reject lowercase strings", "Lowercasing takes 10 minutes", "UTF-8 deletes spaces"), 0, "Casing distinguishes entities (`Apple` vs `apple`) and punctuation guides sentence breaks."),
        AiLessonMcq("Which standard module resolves visual Unicode mismatches cleanly via `NFKC`?", listOf("unicodedata", "math", "random", "csv"), 0, "`unicodedata.normalize('NFKC', text)` canonicalizes equivalent characters.")
      )
    ),
    AiLesson(
      id = "ai_t_115", number = 115, module = AiModule.MODULE_8, level = AiLevel.INTERMEDIATE,
      topicName = "Tokenization",
      introduction = "Neural networks multiply integers and floats, never raw text—Tokenization slices sentences into numbered units forming the gateway of every NLP model.",
      definition = "Tokenization segments character strings into discrete units—words, characters, or frequency-learned subwords (BPE / WordPiece / SentencePiece)—mapped to integer IDs.",
      detailedExplanation = "Pure **Word tokenization** blows up vocabulary size (`'run'`, `'running'`, `'runner'` all need separate slots!) and fails completely on typos/new words (`<UNK>`). **Character tokenization** shrinks vocab to ~100 chars yet creates super-long sequences hard for Attention. **Subword tokenization (BPE / WordPiece)** hits the sweet spot: common words stay intact (`'apple'`), rare compounds split into reusable parts (`'un'` + `'believ'` + `'able'`).",
      completeConceptInfo = "Rule of thumb: 100 English tokens ~ 75 words. Numbers, spaces, and non-English scripts often split into extra tokens!",
      importantTerminology = listOf(
        AiTermItem("Out-of-Vocabulary (OOV)", "Unseen word absent from fixed word vocab—solved cleanly by Subword fallbacks."),
        AiTermItem("WordPiece / BPE", "Data-driven subword merging building compact ~32k–128k token dictionaries.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Rule/Whitespace Tokenizers", "Fast simple word splitters (`str.split`, Regex)."),
        AiClassificationItem("Subword Statistical Tokenizers", "Byte-Pair Encoding (GPT/LLaMA), WordPiece (BERT), Unigram/SentencePiece.")
      ),
      workingPrinciples = "Scan corpus pairs -> Iteratively merge highest-frequency adjacent symbol pair -> Emit compact subword vocab.",
      architectureComponents = "Normalizer -> Pre-tokenizer -> Subword Merge Table -> Integer ID Sequence.",
      syntax = """# Subword-aware whitespace+suffix splitting concept
tokens = regex_split(text)
ids = [vocab[t] for t in tokens]""",
      exampleSummary = "Demonstrate one iterative Byte-Pair Encoding (BPE) symbol merge learning frequent subwords from character streams.",
      workingProgram = """# Mini Byte-Pair Encoding (BPE) Subword Merge Step
from collections import Counter

word_freqs = {"l o w": 5, "l o w e r": 2, "n e w": 6, "w i d e": 3}
pair_counts = Counter()
for word, freq in word_freqs.items():
    syms = word.split()
    for i in range(len(syms) - 1):
        pair_counts[(syms[i], syms[i + 1])] += freq

best_pair, best_freq = pair_counts.most_common(1)[0]
print("Top Adjacent Symbol Pair Frequencies:", pair_counts.most_common(3))
print(f"BPE Merges Most Frequent Pair: '{best_pair[0]}' + '{best_pair[1]}' -> '{''.join(best_pair)}' (count={best_freq})")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`collections`)"),
      executionInstructions = "Run `python tokenization_bpe.py` to watch BPE select `'l o'` (`freq=7`) for merging.",
      sampleInput = "4 frequency-weighted character-split words",
      sampleStdin = "",
      expectedOutput = """Top Adjacent Symbol Pair Frequencies: [(('l', 'o'), 7), (('o', 'w'), 7), (('e', 'w'), 6)]
BPE Merges Most Frequent Pair: 'l' + 'o' -> 'lo' (count=7)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("pair_counts[(syms[i], syms[i+1])] += freq", "Tallies global corpus frequency of every adjacent symbol pair."),
        AiLineExplanation("pair_counts.most_common(1)[0]", "Selects top pair to compress into a single reusable subword token.")
      ),
      realWorldApplications = listOf("OpenAI `tiktoken` (GPT), SentencePiece (LLaMA/Gemma), WordPiece (BERT)"),
      advantages = listOf("Zero true OOV failures when byte fallback is active + compact vocabularies"),
      disadvantages = listOf("Subword fragmentation hurts character-level tasks like counting `'r'` in `'strawberry'` or spelling!"),
      practicalUseCases = listOf("Estimating LLM context usage and API token billing"),
      importantNotes = listOf("Remember why LLMs struggle counting exact letters in a word: they don't see raw characters—they see merged integer chunk IDs like `'straw'` + `'berry'`!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why do all modern LLMs use Subword Tokenizers (BPE/SentencePiece) instead of Word or Character tokenizers?", "Word vocabularies explode and hit `<UNK>` on rare words; character sequences explode Transformer `O(N^2)` context length. Subwords balance ~50k vocab size cleanly with zero OOV."),
        AiLessonInterviewQa("Why do LLMs sometimes fail simple character-reversal or letter-counting puzzles?", "Because tokens group multiple letters (e.g. `'berry'`) into one opaque embedding vector, hiding individual internal letters.")
      ),
      practiceQuestions = listOf("Write a second merge pass replacing `'l o'` with `'lo'` cleanly across `word_freqs`.", "Handle UTF-8 emojis safely."),
      mcqs = listOf(
        AiLessonMcq("How does Byte-Pair Encoding (BPE) construct its vocabulary?", listOf("Randomly picks dictionary nouns", "Iteratively merges the most frequent adjacent character/subword pairs in a corpus", "Splits strictly on commas only", "Hashes entire paragraphs into 1 token"), 1, "BPE merges top-frequency adjacent pairs greedily up to target vocab size."),
        AiLessonMcq("Approximately how many English words equal 100 LLM subword tokens?", listOf("10 words", "~75 words", "500 words", "1,000 words"), 1, "Standard rule of thumb: ~1 token equals ~0.75 English words.")
      )
    ),
    AiLesson(
      id = "ai_t_116", number = 116, module = AiModule.MODULE_8, level = AiLevel.INTERMEDIATE,
      topicName = "Stemming and Lemmatization",
      introduction = "When building classical keyword search or TF-IDF document models, `'automate'`, `'automated'`, `'automating'` should match the same root concept instead of fragmenting counts.",
      definition = "Stemming applies heuristic suffix-stripping rules to truncate inflected words rapidly to rough stems, whereas Lemmatization uses morphological dictionaries and Part-of-Speech context to output true base dictionary lemmas.",
      detailedExplanation = "Comparing `'studies'` and `'better'`: Porter Stemmer cuts `'studies' -> 'studi'` and leaves `'better'` untouched (`'better'`). A POS-aware Lemmatizer resolves `'studies'` -> `'study'` and `'better'` (adjective) -> `'good'`! Use fast Stemmers in high-speed search indexing where human display isn't needed; use Lemmatizers when readable normalized keywords matter.",
      completeConceptInfo = "Key input for accurate Lemmatization: **Part-of-Speech tag** (`'saw'` as NOUN stays `'saw'`; `'saw'` as VERB becomes `'see'`!).",
      importantTerminology = listOf(
        AiTermItem("Over-Stemming vs Under-Stemming", "Chopping unrelated words together (`'university'` & `'universe' -> 'univers'`) vs failing to unite `'alumnus'`/`'alumni'`."),
        AiTermItem("Canonical Lemma", "Valid dictionary headword factoring POS context.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Rule Stemmers", "Porter, Snowball, Lancaster (fastest -> cleanest heuristics)."),
        AiClassificationItem("Dictionary Lemmatizers", "spaCy Lemma lookup, NLTK WordNetLemmatizer.")
      ),
      workingPrinciples = "Check POS tag -> Consult dictionary inflection map -> Return root base form cleanly.",
      architectureComponents = "Token + POS Tag -> Morphological Table / Suffix Rules -> Canonical Root.",
      syntax = """# POS-aware dictionary lemma lookup
lemma = lemma_table.get((word, pos), fallback_stem(word))""",
      exampleSummary = "Compare suffix-rule stemming vs POS-aware dictionary lemmatization across tricky English words.",
      workingProgram = """# Comparing Rule Stemming vs POS-Aware Lemmatization
lemma_dict = {
    ("better", "ADJ"): "good",
    ("studies", "NOUN"): "study",
    ("saw", "VERB"): "see",
    ("saw", "NOUN"): "saw",
    ("running", "VERB"): "run"
}

def simple_stem(w):
    for suf in ("ing", "ies", "es", "s"):
        if w.endswith(suf) and len(w) > len(suf) + 2:
            return w[:-len(suf)] + ("i" if suf == "ies" else "")
    return w

pairs = [("studies", "NOUN"), ("better", "ADJ"), ("saw", "VERB"), ("running", "VERB")]
for word, pos in pairs:
    print(f"Word='{word}' ({pos:4s}) -> Stem='{simple_stem(word)}' | Lemma='{lemma_dict.get((word, pos), word)}'")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python stem_vs_lemma.py` to see `'studies' -> 'studi'` vs `'study'` and `'saw'` POS disambiguation.",
      sampleInput = "4 POS-tagged test tokens",
      sampleStdin = "",
      expectedOutput = """Word='studies' (NOUN) -> Stem='studi' | Lemma='study'
Word='better' (ADJ ) -> Stem='better' | Lemma='good'
Word='saw' (VERB) -> Stem='saw' | Lemma='see'
Word='running' (VERB) -> Stem='runn' | Lemma='run'""",
      lineByLineExplanation = listOf(
        AiLineExplanation("simple_stem(w)", "Demonstrates rule-based suffix trimming producing truncated stems like `'studi'` and `'runn'`."),
        AiLineExplanation("lemma_dict.get((word, pos), word)", "Demonstrates accurate vocabulary + POS normalization (`'saw' VERB -> 'see'`).")
      ),
      realWorldApplications = listOf("Keyword search inverted index reduction", "Topic modeling word clustering"),
      advantages = listOf("Compresses sparse TF-IDF vocabulary sizes significantly on small datasets"),
      disadvantages = listOf("Usually UNNECESSARY (and sometimes harmful!) before modern pretrained BERT/GPT subword tokenizers"),
      practicalUseCases = listOf("Cleaning bag-of-words search terms cleanly"),
      importantNotes = listOf("Never feed stemmed mangled gibberish like `'studi'` into a pretrained LLM/BERT—pretrained Transformers know `'studies'` directly!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why does Lemmatization need a Part-of-Speech (POS) tag for highest accuracy?", "Identical surface forms map to different roots by grammar role: `'meeting'` as a noun stays `'meeting'`, while `'meeting'` as a verb becomes `'meet'`."),
        AiLessonInterviewQa("Should you apply Stemming before calling OpenAI/HuggingFace BERT?", "No—modern Transformers use subword vocabularies trained on natural English prose; mangled stems fall outside natural subword merges.")
      ),
      practiceQuestions = listOf("Handle `'leaves'` (`NOUN -> leaf` vs `VERB -> leave`).", "Add Snowball-style double-consonant cleanup (`'runn' -> 'run'`)."),
      mcqs = listOf(
        AiLessonMcq("Which statement accurately distinguishes Lemmatization from Stemming?", listOf("Stemming runs slower", "Lemmatization uses vocabulary & POS context to output real base words", "Stemming translates French", "Lemmatization strips vowels randomly"), 1, "Lemmatization returns true dictionary words; stemming chops suffixes blindly."),
        AiLessonMcq("Should you run PorterStemmer before tokenizing inputs for BERT or GPT?", listOf("Yes always", "No—pretrained subword tokenizers expect natural unmangled words", "Only on uppercase text", "Only in CSVs"), 1, "Stemming degrades natural words expected by pretrained Transformer vocabularies.")
      )
    ),
    AiLesson(
      id = "ai_t_117", number = 117, module = AiModule.MODULE_8, level = AiLevel.INTERMEDIATE,
      topicName = "Stop Words and POS Tagging",
      introduction = "Not every word carries equal meaning—filtering high-frequency glue words and tagging grammatical roles clarifies who did what in a sentence.",
      definition = "Stop Words are ultra-common functional words (`the`, `is`, `at`, `of`) often filtered in keyword models, while Part-of-Speech (POS) Tagging labels every token's syntactic category (`NOUN`, `VERB`, `ADJ`, `PROPN`).",
      detailedExplanation = "Watch out for standard stopword lists in Sentiment Analysis: built-in English stopword sets often include `'not'`, `'no'`, `'nor'`, `'against'`! Stripping `'not'` turns `'not bad'` straight into `'bad'` and wrecks sentiment classifiers! Meanwhile, POS tagging (via HMMs, BiLSTMs, or Transformers) unlocks downstream NER, chunking (`ADJ + NOUN` noun phrases), and keyword extraction.",
      completeConceptInfo = "Key rule: Keep negation words (`no`, `not`, `never`, `neither`) OUT of stopword deletion lists during sentiment tasks!",
      importantTerminology = listOf(
        AiTermItem("Negation Whitelisting", "Excluding `'not'`, `'no'`, `'never'` from stopword lists so polarity doesn't invert."),
        AiTermItem("Universal POS Tags", "Standardized labels (`NOUN`, `VERB`, `ADJ`, `ADV`, `PROPN`, `PRON`, `ADP`).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Stopword Filtering", "Useful in keyword frequency / BM25 / Topic Modeling (LDA)."),
        AiClassificationItem("POS Sequence Tagging", "Assigns syntactic role per token inside context.")
      ),
      workingPrinciples = "Tokenize sentence -> Apply context-preserving filter (keep negations!) -> Assign POS tags -> Extract Noun/Adjective phrases.",
      architectureComponents = "Sentence Tokens -> Negation-Safe Stopword Filter -> POS Sequence Tagger -> Phrase Extractor.",
      syntax = """safe_stops = DEFAULT_STOPS - {"not", "no", "never", "nor"}
kept = [w for w in tokens if w not in safe_stops]""",
      exampleSummary = "Extract informative `(ADJ, NOUN)` phrases via simplified POS tags while explicitly protecting negation tokens.",
      workingProgram = """# Negation-Safe Stopword Filtering + Simple POS Noun-Phrase Extractor
stops = {"the", "is", "a", "an", "and", "of", "not", "very"} - {"not"}  # Protect negation!
pos_lex = {"product": "NOUN", "screen": "NOUN", "bright": "ADJ", "not": "ADV", "cheap": "ADJ"}

tagged = [("The", "DET"), ("screen", "NOUN"), ("is", "AUX"), ("not", "ADV"), ("bright", "ADJ")]
filtered = [(w.lower(), tag) for w, tag in tagged if w.lower() not in stops]
key_terms = [w for w, tag in filtered if tag in ("NOUN", "ADJ", "ADV")]

print("Filtered Tokens with POS:", filtered)
print("Preserved Sentiment/Entity Terms:", key_terms)""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python stopwords_pos.py` to confirm `'not'` stays preserved while `'the'`/`'is'` drop cleanly.",
      sampleInput = "The screen is not bright",
      sampleStdin = "",
      expectedOutput = """Filtered Tokens with POS: [('screen', 'NOUN'), ('not', 'ADV'), ('bright', 'ADJ')]
Preserved Sentiment/Entity Terms: ['screen', 'not', 'bright']""",
      lineByLineExplanation = listOf(
        AiLineExplanation("stops = {...} - {\"not\"}", "Subtracts negation marker from removal set so `'not bright'` preserves meaning."),
        AiLineExplanation("if tag in (\"NOUN\", \"ADJ\", \"ADV\")", "Extracts high-signal content words using POS tags.")
      ),
      realWorldApplications = listOf("Aspect-based review mining ('bright screen', 'noisy fan')", "Topic modeling corpus cleanup"),
      advantages = listOf("Removes background clutter cleanly when negations are guarded"),
      disadvantages = listOf("Blindly deleting domain words ('it' = Information Technology!) corrupts specialized technical corpora"),
      practicalUseCases = listOf("Building clean aspect-sentiment extractors"),
      importantNotes = listOf("Notice the IT classic: lowercasing `'IT'` turns Information Technology into stopword `'it'`—always audit domain stopwords!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Give a concrete example where standard NLTK stopword removal breaks an NLP classifier.", "Removing `'not'` flips `'not good'` into `'good'`; lowercasing `'IT'` (tech sector) collapses it into stopword `'it'`."),
        AiLessonInterviewQa("How does POS tagging help extract product features from reviews?", "Matching consecutive `ADJ + NOUN` or `NOUN + NOUN` patterns extracts phrases like `'battery life'` and `'crisp display'`.")
      ),
      practiceQuestions = listOf("Add domain-specific stopwords (`'laptop'`, `'review'`) cleanly.", "Print bigrams `(filtered[i][0], filtered[i+1][0])`."),
      mcqs = listOf(
        AiLessonMcq("Which words should NEVER be stripped blindly during Sentiment Analysis stopword removal?", listOf("Determiners like 'the'", "Negations like 'not', 'no', 'never'", "Conjunctions like 'and'", "Articles like 'a'"), 1, "Stripping negation inverts sentence sentiment polarity completely."),
        AiLessonMcq("Which syntactic role pairs with `NOUN` to describe product attributes (`fast charger`)?", listOf("ADJ (Adjective)", "DET", "PUNCT", "INTJ"), 0, "Adjectives modify nouns to describe product traits.")
      )
    ),
    AiLesson(
      id = "ai_t_118", number = 118, module = AiModule.MODULE_8, level = AiLevel.INTERMEDIATE,
      topicName = "Named Entity Recognition (NER)",
      introduction = "Turning raw news articles, medical notes, or invoices into structured database rows starts with pinpointing exactly which spans name People, Companies, Dates, and Amounts.",
      definition = "Named Entity Recognition (NER) is a sequence-labeling NLP task locating contiguous text spans and categorizing them into predefined entity classes (`PERSON`, `ORG`, `GPE/LOC`, `DATE`, `MONEY`).",
      detailedExplanation = "How do models label multi-word entities like `'New York Times'` without blurring two back-to-back entities? Using **BIO Tagging** (`B-ORG` = Beginning, `I-ORG` = Inside, `O` = Outside)! Modern Transformer token classifiers (BERT/RoBERTa NER + spaCy transformers) resolve ambiguous names like `'Apple'` (ORG vs fruit) using full sentence context.",
      completeConceptInfo = "Evaluate NER strictly with **Span-Level Entity F1** (`seqeval`) requiring BOTH exact start/end boundaries AND exact label match—token-level accuracy inflates from majority `'O'` tokens!",
      importantTerminology = listOf(
        AiTermItem("BIO / IOB2 Scheme", "`B-` starts an entity, `I-` continues inside it, `O` marks non-entity words."),
        AiTermItem("Entity-Level F1", "Strict metric demanding full span boundary match plus category accuracy.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Rule / Pattern NER", "Regex + Gazeteers matching dates, emails, SSNs, invoice IDs cleanly."),
        AiClassificationItem("Contextual Neural NER", "BiLSTM-CRF or Fine-Tuned BERT/spaCy predicting ambiguous proper entities.")
      ),
      workingPrinciples = "Tokenize -> Predict BIO tag per token -> Merge adjacent `B-X, I-X...` into unified `(text, label)` entity spans.",
      architectureComponents = "Tokenizer -> Encoder (BERT/spaCy) -> Token Classification Head -> BIO Span Decoder.",
      syntax = """# Decoding BIO tags into contiguous entity spans
# ["B-ORG", "I-ORG", "O", "B-GPE"] -> [("Google AI", "ORG"), ("London", "GPE")]""",
      exampleSummary = "Implement a complete BIO Tag Span Decoder converting token-level `B-/I-/O` predictions into structured entity records.",
      workingProgram = """# NER BIO-Tag Span Decoder (B- / I- / O -> Structured Entities)
tokens = ["OpenAI", "partnered", "with", "Microsoft", "Corp", "in", "Seattle"]
bio_tags = ["B-ORG", "O", "O", "B-ORG", "I-ORG", "O", "B-GPE"]

entities = []
cur_words, cur_type = [], None
for tok, tag in zip(tokens, bio_tags):
    if tag.startswith("B-"):
        if cur_words:
            entities.append((" ".join(cur_words), cur_type))
        cur_words, cur_type = [tok], tag[2:]
    elif tag.startswith("I-") and cur_type == tag[2:]:
        cur_words.append(tok)
    else:
        if cur_words:
            entities.append((" ".join(cur_words), cur_type))
        cur_words, cur_type = [], None
if cur_words:
    entities.append((" ".join(cur_words), cur_type))

print("Decoded Entities:", entities)""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python ner_bio_decoder.py` to reconstruct multi-word `'Microsoft Corp'` from BIO tags.",
      sampleInput = "7 BIO-tagged sentence tokens",
      sampleStdin = "",
      expectedOutput = "Decoded Entities: [('OpenAI', 'ORG'), ('Microsoft Corp', 'ORG'), ('Seattle', 'GPE')]",
      lineByLineExplanation = listOf(
        AiLineExplanation("if tag.startswith(\"B-\"):", "Flushes any previous entity span and starts a fresh entity."),
        AiLineExplanation("elif tag.startswith(\"I-\") and cur_type == tag[2:]:", "Extends multi-token entities like `Microsoft` + `Corp`.")
      ),
      realWorldApplications = listOf("Contract/invoice field extraction", "HIPAA clinical PII redaction before LLM inference", "Knowledge Graph construction"),
      advantages = listOf("Extracts queryable structured tables automatically from raw documents"),
      disadvantages = listOf("Subword tokenizers split names (`Micro` + `##soft`), requiring careful tag alignment onto wordpieces"),
      practicalUseCases = listOf("Redacting sensitive user names cleanly before LLM logging"),
      importantNotes = listOf("Always evaluate NER with entity-level span F1 (`seqeval`) rather than raw per-token accuracy because 85%+ of tokens are `'O'`!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why does NER use BIO tagging (`B-`, `I-`, `O`) instead of plain single tags like `ORG`?", "If two distinct organizations sit adjacent (`'Google Microsoft'`), `B-ORG B-ORG` cleanly separates them whereas `ORG ORG` blurs them into one entity!"),
        AiLessonInterviewQa("Why is raw token-level accuracy misleading for NER?", "Most words in English prose are non-entities (`O`), so predicting `O` everywhere scores ~85%+ accuracy while failing to extract a single entity.")
      ),
      practiceQuestions = listOf("Add adjacent `B-PER B-PER` case `'Alice Bob'` to confirm clean separation.", "Mask extracted entities in original text."),
      mcqs = listOf(
        AiLessonMcq("In NER BIO tagging, what separates two consecutive person names `'Alice Bob'` into two entities?", listOf("Both tagged `I-PER`", "`B-PER` starts each distinct entity", "Adding commas", "Lowercasing"), 1, "A new `B-` prefix always signals beginning a brand-new entity span."),
        AiLessonMcq("Which metric evaluates NER accurately without being inflated by abundant `'O'` tokens?", listOf("Token accuracy", "Entity Span-Level F1", "MSE", "Silhouette Score"), 1, "Span-level Precision/Recall/F1 demands exact entity boundary and type matches.")
      )
    ),
    AiLesson(
      id = "ai_t_119", number = 119, module = AiModule.MODULE_8, level = AiLevel.INTERMEDIATE,
      topicName = "Bag of Words (BoW)",
      introduction = "Turning variable-length paragraphs into fixed-width numeric vectors cleanly for Logistic Regression or Naive Bayes starts with Bag of Words.",
      definition = "Bag of Words (BoW) represents each text document as a fixed-length vector counting exact occurrences of every vocabulary word, completely discarding word order and grammar.",
      detailedExplanation = "Given vocabulary `[ai, learns, python, vision]` (size `|V|=4`), `'python ai ai'` maps to `[2, 0, 1, 0]`. Adding **N-grams** (`ngram_range=(1, 2)` captures `'not good'` alongside `'not'` and `'good'`) recovers short local phrase order without needing deep sequence models. Limit vocabulary with `min_df` / `max_features` to curb sparse memory bloat.",
      completeConceptInfo = "Key limitation: `'dog bites man'` and `'man bites dog'` yield IDENTICAL unigram Bag-of-Words vectors!",
      importantTerminology = listOf(
        AiTermItem("Document-Term Matrix", "Sparse `(num_docs x vocab_size)` matrix holding word frequencies per document."),
        AiTermItem("N-grams (`bigrams`)", "Adjacent `N`-word sequences preserving local phrases like `'machine learning'` or `'not working'`.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Unigram Count BoW", "Counts single words independently (`ngram_range=(1,1)`)."),
        AiClassificationItem("N-gram Binary/Count BoW", "Includes bigrams/trigrams (`ngram_range=(1,2)`) to preserve negation/phrases.")
      ),
      workingPrinciples = "Fit Vocabulary from Train Docs -> Map each doc to vector `[count(w) for w in vocab]` -> Feed Classifier.",
      architectureComponents = "Corpus -> Vocabulary Builder (`max_features`) -> Sparse Matrix Encoder -> Linear/NB Classifier.",
      syntax = """vec = [words.count(term) for term in vocab]""",
      exampleSummary = "Build a multi-document Bag-of-Words vectorizer and extract bigrams preserving local phrases.",
      workingProgram = """# Bag-of-Words + Bigram Vectorizer from Scratch
docs = ["not good support", "good fast support"]
vocab = sorted({w for d in docs for w in d.split()})

for doc in docs:
    tokens = doc.split()
    bow_vec = [tokens.count(term) for term in vocab]
    bigrams = [f"{tokens[i]}_{tokens[i+1]}" for i in range(len(tokens) - 1)]
    print(f"Doc='{doc:18s}' -> Vocab={vocab} -> BoW={bow_vec} | Bigrams={bigrams}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python bag_of_words.py` to inspect vector counts and bigrams.",
      sampleInput = "2 short reviews",
      sampleStdin = "",
      expectedOutput = """Doc='not good support  ' -> Vocab=['fast', 'good', 'not', 'support'] -> BoW=[0, 1, 1, 1] | Bigrams=['not_good', 'good_support']
Doc='good fast support ' -> Vocab=['fast', 'good', 'not', 'support'] -> BoW=[1, 1, 0, 1] | Bigrams=['good_fast', 'fast_support']""",
      lineByLineExplanation = listOf(
        AiLineExplanation("[tokens.count(term) for term in vocab]", "Creates fixed-length numerical count representation per document."),
        AiLineExplanation("f\"{tokens[i]}_{tokens[i+1]}\"", "Extracts bigrams capturing crucial negation pair `'not_good'`.")
      ),
      realWorldApplications = listOf("Fast baseline spam/topic classifiers (`CountVectorizer + MultinomialNB`)", "Lexical keyword matching"),
      advantages = listOf("Extremely fast training & inference on CPU, easy feature inspection"),
      disadvantages = listOf("Ignores semantics (`'car'` and `'automobile'` have zero similarity!) and overweights long verbose documents unless normalized"),
      practicalUseCases = listOf("Lightning-fast linear NLP baseline before fine-tuning Transformers"),
      importantNotes = listOf("Use `scipy.sparse` matrices (default in `sklearn.CountVectorizer`) instead of dense `.toarray()` on big vocabularies—a 50k vocab across 100k docs blows past 40GB RAM if converted dense!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("What are the two biggest weaknesses of unigram Bag of Words?", "1) Discards word order (`'not happy'` misses negation context without bigrams); 2) Treats synonyms like `'buy'` and `'purchase'` as completely orthogonal zero-overlap features."),
        AiLessonInterviewQa("Why shouldn't you call `.toarray()` blindly on a huge Scikit-learn `CountVectorizer` output?", "Most entries are `0` (99%+ sparse); converting to dense NumPy arrays wastes gigabytes of RAM.")
      ),
      practiceQuestions = listOf("Compute cosine similarity between the two BoW vectors.", "Restrict vocabulary to `top 3` most common tokens."),
      mcqs = listOf(
        AiLessonMcq("What happens to word order in standard unigram Bag of Words?", listOf("Encoded with sine waves", "Completely discarded", "Sorted by verb tense", "Preserved exactly"), 1, "Unigram BoW treats documents purely as unordered word multisets."),
        AiLessonMcq("Which addition helps Bag of Words recognize phrases like `'not good'` cleanly?", listOf("Lowering vocab size to 2", "Bigrams (`ngram_range=(1, 2)`)", "Removing all vowels", "Dropping spaces"), 1, "Bigrams explicitly add `'not good'` as an informative feature token.")
      )
    ),
    AiLesson(
      id = "ai_t_120", number = 120, module = AiModule.MODULE_8, level = AiLevel.INTERMEDIATE,
      topicName = "TF-IDF Vectorization",
      introduction = "In plain Bag of Words, common filler words like `'report'` or `'system'` dominate document vectors—TF-IDF boosts rare distinguishing keywords automatically.",
      definition = "TF-IDF (`Term Frequency - Inverse Document Frequency`) weights words proportionally to how often they appear in one document (`TF`) while penalizing words appearing across nearly every document in the corpus (`IDF = log(N / df)`).",
      detailedExplanation = "Consider 1,000 IT tickets: `'ticket'` appears in 950 of them (`IDF ~ 0.05`, tiny weight!), whereas `'kubernetes'` appears in 12 (`IDF ~ 4.4`, strong discriminating weight!). Pairing `TfidfVectorizer(ngram_range=(1,2))` with `LinearSVC` or `LogisticRegression` yields surprisingly competitive fast baselines—and powers Hybrid Lexical+Vector RAG search (BM25 / TF-IDF)!",
      completeConceptInfo = "Smooth IDF formula (Scikit-learn): `IDF(t) = log((1 + N) / (1 + df(t))) + 1`; `TF-IDF = TF * IDF` followed by L2 row normalization.",
      importantTerminology = listOf(
        AiTermItem("Document Frequency (`df`)", "Count of corpus documents containing term `t` at least once."),
        AiTermItem("Hybrid Search (BM25 + Dense)", "Combining TF-IDF/BM25 exact keyword scores with neural semantic embeddings for superior RAG retrieval.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Standard TF-IDF", "Corpus-wide term weighting + L2 length normalization."),
        AiClassificationItem("BM25 (Okapi BM25)", "Length-saturated TF-IDF successor powering Elasticsearch & RAG lexical retrieval.")
      ),
      workingPrinciples = "Compute normalized `TF(t, d)` -> Multiply rareness factor `IDF(t)` -> Normalize vector L2.",
      architectureComponents = "Tokenizer -> Term Frequency Matrix -> Fit IDF on Train Docs -> L2 Normalized Sparse Vectors.",
      syntax = """# Smooth TF-IDF calculation
tf = doc.count(term) / len(doc)
idf = math.log((1 + N) / (1 + df)) + 1.0
tfidf = tf * idf""",
      exampleSummary = "Compute exact smoothed TF-IDF scores distinguishing rare signal keywords from ubiquitous filler words across 3 docs.",
      workingProgram = """# Smoothed TF-IDF Vectorizer from Scratch
import math

docs = [
    ["ai", "model", "learns", "patterns"],
    ["ai", "model", "trains", "weights"],
    ["ai", "vision", "detects", "edges"]
]
N = len(docs)

def tfidf_score(term, doc):
    tf = doc.count(term) / len(doc)
    df = sum(1 for d in docs if term in d)
    idf = math.log((1 + N) / (1 + df)) + 1.0
    return tf * idf

for w in ["ai", "patterns"]:
    print(f"Doc0 TF-IDF('{w:8s}') = {tfidf_score(w, docs[0]):.4f}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python tfidf_demo.py` to watch rare `'patterns'` outscore ubiquitous `'ai'` in Doc 0.",
      sampleInput = "3 AI corpus documents comparing 'ai' (df=3) vs 'patterns' (df=1)",
      sampleStdin = "",
      expectedOutput = """Doc0 TF-IDF('ai      ') = 0.2500
Doc0 TF-IDF('patterns') = 0.4233""",
      lineByLineExplanation = listOf(
        AiLineExplanation("df = sum(1 for d in docs if term in d)", "Counts how many documents contain the target term."),
        AiLineExplanation("math.log((1 + N) / (1 + df)) + 1.0", "Downweights `'ai'` (`df=3 -> idf=1.0`) while amplifying distinguishing `'patterns'` (`df=1 -> idf=1.693`).")
      ),
      realWorldApplications = listOf("Keyword + Exact-Match RAG Hybrid Search", "Lightning-fast document duplicate & spam detection"),
      advantages = listOf("Outperforms raw BoW cleanly, handles rare model IDs/part numbers better than dense embeddings alone"),
      disadvantages = listOf("Still lacks semantic synonym understanding (`'doctor'` vs `'physician'` zero match)"),
      practicalUseCases = listOf("Pairing BM25/TF-IDF with vector search so product SKUs & error codes match exactly"),
      importantNotes = listOf("Why do top RAG search teams keep BM25/TF-IDF alongside neural embeddings? Because dense embeddings blur exact serial codes like `'ERR_4092_B'`, whereas TF-IDF/BM25 nails exact lexical hits!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why does TF-IDF still remain irreplaceable alongside modern LLM embeddings in RAG?", "Neural embeddings capture paraphrases well but often fuzz exact product IDs, acronyms, and rare proper nouns; TF-IDF / BM25 preserves exact lexical signal."),
        AiLessonInterviewQa("Why fit `TfidfVectorizer` strictly on `X_train` and NOT train+test combined?", "Computing IDF document frequencies across test emails leaks future test vocabulary distribution into training weighting.")
      ),
      practiceQuestions = listOf("L2-normalize all TF-IDF scores for `docs[0]`.", "Inspect IDF value when `df == 0` with smoothing."),
      mcqs = listOf(
        AiLessonMcq("If word `'invoice'` appears in 999 out of 1,000 billing emails, its IDF weight becomes:", listOf("Extremely large", "Very small (near minimum)", "Negative infinity", "Equal to word length"), 1, "Ubiquitous words occurring in almost every document receive low IDF weights."),
        AiLessonMcq("Why combine BM25/TF-IDF with semantic vector search in RAG?", listOf("Double compute bills", "TF-IDF/BM25 catches exact serial numbers & acronyms while embeddings catch synonyms", "Remove Unicode", "Drop stopwords twice"), 1, "Hybrid search combines exact lexical matches and conceptual semantic similarity.")
      )
    ),
    AiLesson(
      id = "ai_t_121", number = 121, module = AiModule.MODULE_8, level = AiLevel.INTERMEDIATE,
      topicName = "Word Embeddings (Word2Vec & GloVe)",
      introduction = "Sparse one-hot vectors treat `'cat'` and `'kitten'` as unrelated orthogonal strangers—Dense Word Embeddings map similar words next to each other in geometric meaning space.",
      definition = "Word Embeddings (`Word2Vec`, `GloVe`, `FastText`) learn compact low-dimensional dense vectors (`50..300` dims) from word co-occurrence in large unlabeled corpora so semantically related words cluster closely.",
      detailedExplanation = "Trained via the Distributional Hypothesis ('you shall know a word by the company it keeps'), **Word2Vec** uses shallow neural prediction (`CBOW`: context -> center word; `Skip-gram`: center -> neighbors). **GloVe** factorizes global co-occurrence log-counts cleanly, while **FastText** averages character n-grams to handle typos & unseen compounds! Famously, linear geometry emerges: `vec('King') - vec('Man') + vec('Woman') ~ vec('Queen')`.",
      completeConceptInfo = "Crucial Limitation: Word2Vec assigns ONE static vector per word string (`'bank'` gets a muddy average of river + finance regardless of sentence!). Transformers solved this with Contextual Embeddings.",
      importantTerminology = listOf(
        AiTermItem("Skip-Gram vs CBOW", "Skip-gram predicts context neighbors from center word (better for rare words); CBOW predicts center from context (faster)."),
        AiTermItem("Negative Sampling", "Speed trick updating only a handful of random wrong words instead of normalizing a 100k-word Softmax.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Static Word Vectors", "Word2Vec, GloVe, FastText (subword-aware)."),
        AiClassificationItem("Contextual Embeddings (Next Lesson)", "BERT/GPT compute fresh vectors per occurrence in context.")
      ),
      workingPrinciples = "Maximize cosine similarity between co-occurring target-context word pairs while pushing random negative pairs apart.",
      architectureComponents = "Corpus Sliding Window -> Lookup Embedding Table `(V x D)` -> Negative-Sampling Dot Loss.",
      syntax = """# Analogy vector arithmetic: target = king - man + woman
analogy_vec = [k - m + w for k, m, w in zip(king, man, woman)]""",
      exampleSummary = "Execute classic Word2Vec semantic analogy vector arithmetic (`King - Man + Woman -> Queen`) using Cosine Similarity.",
      workingProgram = """# Word Embedding Vector Arithmetic: King - Man + Woman ~ Queen
import math

vocab = {
    "King":  [0.90, 0.90, 0.10],   # [royalty, male_axis, fruit]
    "Man":   [0.10, 0.90, 0.10],
    "Woman": [0.10, 0.10, 0.10],
    "Queen": [0.90, 0.10, 0.10],
    "Apple": [0.05, 0.10, 0.95]
}

def cos(a, b):
    return sum(x*y for x, y in zip(a, b)) / (math.hypot(*a) * math.hypot(*b))

query = [k - m + w for k, m, w in zip(vocab["King"], vocab["Man"], vocab["Woman"])]
ranked = sorted(((cos(query, v), word) for word, v in vocab.items() if word not in {"King","Man","Woman"}), reverse=True)
print("Analogy Query Vector:", [round(x, 2) for x in query])
print("Closest Embedding Matches:", [(w, round(s, 4)) for s, w in ranked])""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python word_embeddings.py` to see geometric analogy `Queen` rank `#1`.",
      sampleInput = "3D semantic word vectors",
      sampleStdin = "",
      expectedOutput = """Analogy Query Vector: [0.9, 0.1, 0.1]
Closest Embedding Matches: [('Queen', 1.0), ('Apple', 0.2194)]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("k - m + w", "Subtracts `'male'` component and adds `'female'` component while preserving `'royalty'`."),
        AiLineExplanation("cos(query, v)", "Matches resulting vector cleanly to `'Queen'` (`1.0000`).")
      ),
      realWorldApplications = listOf("Fast CPU query expansion", "Product/item2vec e-commerce session recommendations"),
      advantages = listOf("Compact dense semantics, handles synonyms cleanly, trains fast without GPUs via Negative Sampling"),
      disadvantages = listOf("Static one-vector-per-word cannot separate homonyms (`'Apple'` tech vs `'apple'` fruit)"),
      practicalUseCases = listOf("Lightweight synonym similarity lookup"),
      importantNotes = listOf("Remember FastText's superpower: by summing character 3-gram vectors (`<wh`, `whe`, `her`, `ere>`), FastText computes reasonable embeddings even for misspelled or brand-new words!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Compare Word2Vec, GloVe, and FastText.", "Word2Vec trains predictive shallow context windows; GloVe factorizes global co-occurrence ratios; FastText represents words via character n-grams to handle OOV/typos cleanly."),
        AiLessonInterviewQa("What fundamental flaw of Word2Vec did BERT/Contextual Embeddings solve?", "Static lookup assigns one frozen vector to `'bank'` regardless of whether a sentence mentions river erosion or savings interest.")
      ),
      practiceQuestions = listOf("Add `'Prince'` and `'Princess'` vectors and test `Prince - Man + Woman`.", "Check cosine similarity between `'Man'` and `'Woman'`."),
      mcqs = listOf(
        AiLessonMcq("Which static embedding method builds word vectors from character n-grams to handle unseen typos?", listOf("Word2Vec CBOW", "FastText", "TF-IDF", "CountVectorizer"), 1, "FastText decomposes words into character n-gram subwords."),
        AiLessonMcq("What is the main limitation of static Word2Vec embeddings?", listOf("They only hold integers", "Polysemous words like 'bat' share one single frozen vector across contexts", "They require 100 GPUs", "Cannot use cosine similarity"), 1, "Static lookup ignores surrounding words at inference time.")
      )
    ),
    AiLesson(
      id = "ai_t_122", number = 122, module = AiModule.MODULE_8, level = AiLevel.INTERMEDIATE,
      topicName = "Contextual Embeddings",
      introduction = "Unlike static dictionary lookup tables, Contextual Embeddings compute a brand-new dynamic vector for every word conditioned dynamically on surrounding context.",
      definition = "Contextual Embeddings are dynamic dense token/sentence representations generated by deep bidirectional or autoregressive encoders (ELMo, BERT, RoBERTa, E5, BGE) where vector coordinates shift based on full sentence meaning.",
      detailedExplanation = "Inside BERT, `'bank'` passes through Self-Attention across neighboring words `'deposited cash at the bank'` vs `'sat along the river bank'`. After 12 Transformer attention layers, the output vector for `'bank'` shifts cleanly toward Finance in sentence 1 and Geography in sentence 2! Mean-pooling token states (Sentence-Transformers) yields rich paragraph vectors for RAG semantic search.",
      completeConceptInfo = "Why Sentence-Transformers (`all-MiniLM`, `bge-base`) beat raw `[CLS]` BERT vectors out-of-the-box: raw BERT isn't trained with contrastive sentence similarity unless fine-tuned with Siamese cosine loss!",
      importantTerminology = listOf(
        AiTermItem("Context-Dependent Disambiguation", "Dynamic self-attention shift resolving polysemy per sentence."),
        AiTermItem("Mean Pooling", "Averaging non-padding hidden token vectors to form fixed-size sentence embeddings.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Token-Level Contextual States", "Used for NER, QA span extraction, masked fill."),
        AiClassificationItem("Pooled Sentence/Document Embeddings", "Used for semantic clustering and Vector DB RAG retrieval.")
      ),
      workingPrinciples = "Tokenize Sentence -> Multi-Layer Self-Attention Blending -> Context-Specific Output Matrix `(T x D)` -> Mean Pool -> L2 Normalize.",
      architectureComponents = "Subword Embeddings + PosEnc -> Bidirectional Self-Attention Stack -> Mean Pooler -> Unit Embedding.",
      syntax = """# Attention-weighted contextual shift concept
emb_sentence = mean_pool(transformer_hidden_states, attention_mask)""",
      exampleSummary = "Demonstrate how self-attention contextualizes identical word `'apple'` differently near `'pie'` vs `'iphone'`.",
      workingProgram = """# Simulating Contextual Embedding Shift via Self-Attention Blending
import math

base_apple = [0.50, 0.50]   # Ambiguous static prior [tech, food]
ctx_iphone = [0.95, 0.05]
ctx_pie    = [0.05, 0.95]

def attend_blend(word_vec, ctx_vec, alpha=0.65):
    blended = [(1 - alpha) * w + alpha * c for w, c in zip(word_vec, ctx_vec)]
    norm = math.hypot(*blended)
    return [round(x / norm, 3) for x in blended]

print("Static 'apple':", base_apple)
print("Contextual 'apple' in 'Apple released iphone':", attend_blend(base_apple, ctx_iphone))
print("Contextual 'apple' in 'Baked warm apple pie': ", attend_blend(base_apple, ctx_pie))""",
      requiredLibraries = listOf("Python 3.10+ Standard Library (`math`)"),
      executionInstructions = "Run `python contextual_embeddings.py` to observe identical `'apple'` diverging cleanly into Tech vs Food coordinates.",
      sampleInput = "Same base vector blended with 2 distinct contexts",
      sampleStdin = "",
      expectedOutput = """Static 'apple': [0.5, 0.5]
Contextual 'apple' in 'Apple released iphone': [0.961, 0.275]
Contextual 'apple' in 'Baked warm apple pie':  [0.275, 0.961]""",
      lineByLineExplanation = listOf(
        AiLineExplanation("attend_blend(base_apple, ctx_iphone)", "Shifts ambiguous base representation strongly toward tech axis `[0.961, 0.275]`."),
        AiLineExplanation("x / norm", "Applies L2 unit normalization standard in semantic embedding models.")
      ),
      realWorldApplications = listOf("Semantic RAG retrieval (`text-embedding`, `BGE`, `MiniLM`)", "Duplicate bug/ticket clustering"),
      advantages = listOf("Resolves homonyms cleanly, transfers zero-shot phrasing semantics across whole sentences"),
      disadvantages = listOf("Significantly higher GPU/latency cost than simple Word2Vec dictionary indexing"),
      practicalUseCases = listOf("Generating dense vector index embeddings for PDF search assistants"),
      importantNotes = listOf("Notice why raw un-tuned BERT `[CLS]` vectors behave poorly for cosine search: always use Contrastive/Siamese sentence embedding checkpoints (e.g., `sentence-transformers` or `bge`)!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How do Sentence-Transformers produce high-quality sentence embeddings compared to raw pretrained BERT?", "They train Siamese twin encoders with Contrastive Loss on NLI/similarity pairs and apply attention-masked mean pooling instead of raw BERT `[CLS]` tokens.")
      ),
      practiceQuestions = listOf("Compute cosine similarity between the two contextual `'apple'` vectors above.", "Implement `mean_pool(token_vecs)` over a list of 3 token vectors."),
      mcqs = listOf(
        AiLessonMcq("What separates BERT/Sentence-Transformer embeddings from Word2Vec?", listOf("BERT produces dynamic context-sensitive vectors per occurrence", "BERT has only 2 dimensions", "Word2Vec uses attention layers", "BERT outputs strings only"), 0, "Self-attention adapts every token vector dynamically to surrounding words."),
        AiLessonMcq("Which pooling strategy averages hidden token states across valid non-padding positions?", listOf("Max Pixel Pool", "Attention-Masked Mean Pooling", "Random Drop", "Hash Bucket"), 1, "Mean pooling across non-pad tokens summarizes full sentence semantics cleanly.")
      )
    ),
    AiLesson(
      id = "ai_t_123", number = 123, module = AiModule.MODULE_8, level = AiLevel.INTERMEDIATE,
      topicName = "Sentiment Analysis",
      introduction = "Every product review, tweet, and customer support chat hides emotional urgency—Sentiment Analysis turns qualitative opinions into actionable scores automatically.",
      definition = "Sentiment Analysis (Opinion Mining) classifies the emotional polarity (`Positive`, `Neutral`, `Negative`) or fine-grained emotional/aspect stance expressed inside text.",
      detailedExplanation = "Engineering approaches form a ladder: 1) **Lexicon Rules (VADER)**: fast keyword scoring + punctuation/negation amplifiers (`'GREAT!!'` boosts intensity, `'not'` flips sign); 2) **TF-IDF + Logistic Regression**: strong supervised domain accuracy in milliseconds; 3) **Fine-Tuned RoBERTa/DistilBERT**: handles complex sarcasm, subtle contrast (`'Screen shines, though battery dies hourly'`), and **Aspect-Based Sentiment**.",
      completeConceptInfo = "Always guard Negation scopes (`not`, `never`, `hardly`) and Contrast clauses (`'Good X, BUT terrible Y'` weights the post-`but` clause strongly!).",
      importantTerminology = listOf(
        AiTermItem("Polarity vs Subjectivity", "Positive/Negative tone vs factual-vs-opinionated phrasing."),
        AiTermItem("Aspect-Based Sentiment (ABSA)", "Extracting separate sentiment per product feature (Screen=Pos, Battery=Neg).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Document / Sentence Polarity", "Global Pos / Neu / Neg tag."),
        AiClassificationItem("Aspect-Based Sentiment", "Fine-grained target-attribute opinions.")
      ),
      workingPrinciples = "Tokenize -> Handle negation/intensifier modifiers -> Score lexicon or neural classifier -> Output Class + Polarity Score.",
      architectureComponents = "Text Normalizer -> Negation Scope Marker -> TF-IDF / Transformer Head -> Sentiment Verdict.",
      syntax = """# Negation-flip sentiment accumulator
if prev_token in NEGATORS: weight = -weight""",
      exampleSummary = "Build a negation-aware and intensifier-aware sentiment analyzer handling `'not great!'` accurately.",
      workingProgram = """# Negation & Intensifier-Aware Sentiment Analyzer
lexicon = {"great": 2.0, "clean": 1.5, "helpful": 1.5, "slow": -1.5, "broken": -2.5}
negators = {"not", "never", "hardly"}
boosters = {"very", "extremely", "super"}

def analyze_sentiment(text):
    words = text.lower().replace("!", "").split()
    total = 0.0
    for i, w in enumerate(words):
        if w in lexicon:
            val = lexicon[w]
            if i > 0 and words[i - 1] in boosters:
                val *= 1.5
            if i > 0 and words[i - 1] in negators or (i > 1 and words[i - 2] in negators):
                val *= -1.0
            total += val
    label = "Positive" if total > 0.3 else ("Negative" if total < -0.3 else "Neutral")
    return total, label

for s in ["Super helpful and clean!", "The system is not great"]:
    sc, lbl = analyze_sentiment(s)
    print(f"'{s}' -> Score={sc:+.2f} ({lbl})")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python sentiment_demo.py` to test negation flipping (`'not great' -> -2.0`).",
      sampleInput = "Two test reviews with booster and negation",
      sampleStdin = "",
      expectedOutput = """'Super helpful and clean!' -> Score=+3.75 (Positive)
'The system is not great' -> Score=-2.00 (Negative)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("if i > 0 and words[i - 1] in boosters: val *= 1.5", "Amplifies intensity words preceded by `'super'` or `'very'`."),
        AiLineExplanation("words[i - 1] in negators ... val *= -1.0", "Correctly flips `'not great'` negative instead of scoring `'great'` blindly positive.")
      ),
      realWorldApplications = listOf("Real-time support ticket urgency routing", "Brand monitoring across app store reviews"),
      advantages = listOf("Fast automated triage over millions of customer messages"),
      disadvantages = listOf("Sarcasm ('Oh awesome, crashed again!') requires deep contextual Transformers + domain examples"),
      practicalUseCases = listOf("Prioritizing angry high-urgency customer support tickets"),
      importantNotes = listOf("Watch class imbalance in reviews: most e-commerce datasets are 80% 5-star! Optimize macro-F1 so rare 1-star complaints aren't missed."),
      interviewQuestions = listOf(
        AiLessonInterviewQa("How does Macro-F1 help evaluate a skewed 85%-Positive review classifier?", "Macro-F1 averages F1 equally across Positive, Neutral, and Negative classes, exposing poor performance on minority Neutral/Negative reviews."),
        AiLessonInterviewQa("Why do simple bag-of-words rules fail sarcasm and contrast?", "Because `'Yeah right, amazing battery that lasted 10 minutes'` contains positive words used ironically.")
      ),
      practiceQuestions = listOf("Test custom sentence via `input()`.", "Handle exclamation emphasis (`text.count('!')`) cleanly."),
      mcqs = listOf(
        AiLessonMcq("In Aspect-Based Sentiment Analysis of `'Camera is crisp, battery is terrible'`, what outputs are produced?", listOf("Global Neutral only", "Camera: Positive, Battery: Negative", "Camera: Negative", "Spam"), 1, "ABSA assigns distinct sentiment per named entity/aspect."),
        AiLessonMcq("Why evaluate imbalanced Pos/Neu/Neg sentiment using Macro-F1?", listOf("Weights minority Negative/Neutral performance equally alongside dominant Positive reviews", "Drops negative examples", "Replaces confusion matrix", "Speeds CPU"), 0, "Macro averaging prevents majority classes from hiding minority failure.")
      )
    ),
    AiLesson(
      id = "ai_t_124", number = 124, module = AiModule.MODULE_8, level = AiLevel.INTERMEDIATE,
      topicName = "Text Classification & Topic Modeling",
      introduction = "From routing support tickets into labeled departments (Supervised) to discovering emerging themes across unlabelled research papers (Unsupervised), NLP organizes massive archives effortlessly.",
      definition = "Text Classification assigns predefined target categories `(Billing, Technical, Account)` using supervised models, while Topic Modeling (`LDA`, `BERTopic`) discovers hidden latent topic clusters across unlabeled corpora.",
      detailedExplanation = "For labeled tickets, TF-IDF + LogisticRegression/LinearSVC or fine-tuned DistilBERT achieves stellar accuracy swiftly. When nobody knows the categories beforehand (100,000 unlabeled customer emails), **Latent Dirichlet Allocation (LDA)** models documents as mixtures of word distributions, while modern **BERTopic** clusters dense sentence embeddings with UMAP+HDBSCAN and labels clusters via class-TF-IDF!",
      completeConceptInfo = "Key decision: Known fixed labels -> Supervised Classification; Unknown emergent themes -> Topic Modeling.",
      importantTerminology = listOf(
        AiTermItem("Latent Dirichlet Allocation (LDA)", "Probabilistic generative topic model treating docs as topic mixtures and topics as word mixtures."),
        AiTermItem("BERTopic", "Modern neural topic model uniting Transformer embeddings + clustering + c-TF-IDF keyword labels.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Multi-Class vs Multi-Label Text Classification", "1 category per doc vs multiple simultaneous tags."),
        AiClassificationItem("Generative vs Embedding Topic Models", "LDA vs BERTopic.")
      ),
      workingPrinciples = "Supervised: TF-IDF/BERT -> Classifier; Unsupervised Topics: Embed Docs -> Cluster -> Extract top topic keywords.",
      architectureComponents = "Corpus -> Vectorizer/Embedder -> Classifier or Topic Clusterer -> Tag Labels.",
      syntax = """# Multi-class prototype text classification by keyword/centroid match
best_topic = max(topic_profiles, key=lambda t: similarity(doc_vec, topic_profiles[t]))""",
      exampleSummary = "Build a multi-topic document classifier matching normalized word profiles against support departments.",
      workingProgram = """# Support Ticket Text Classification by Prototype Similarity
topic_keywords = {
    "Billing": {"invoice", "refund", "charge", "card", "payment"},
    "Security": {"password", "login", "locked", "mfa", "token"},
    "Technical": {"crash", "error", "timeout", "latency", "bug"}
}

ticket = (input().strip().lower() or "error timeout crash on api login").split()
scores = {
    topic: len(set(ticket) & kws)
    for topic, kws in topic_keywords.items()
}
ranked = sorted(scores.items(), key=lambda x: x[1], reverse=True)
print("Topic Match Scores:", ranked)
print("Assigned Primary Queue:", ranked[0][0])""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python topic_classifier.py` with a sample ticket sentence.",
      sampleInput = "error timeout crash on api login",
      sampleStdin = "error timeout crash on api login",
      expectedOutput = """Topic Match Scores: [('Technical', 3), ('Security', 1), ('Billing', 0)]
Assigned Primary Queue: Technical""",
      lineByLineExplanation = listOf(
        AiLineExplanation("len(set(ticket) & kws)", "Counts domain cue overlaps per queue profile."),
        AiLineExplanation("sorted(scores.items(), ...)", "Ranks primary and secondary queues cleanly.")
      ),
      realWorldApplications = listOf("Automated customer helpdesk ticket routing", "Discovering trending bug clusters in app feedback"),
      advantages = listOf("Eliminates manual sorting across millions of incoming messages"),
      disadvantages = listOf("LDA struggles on tiny 5-word tweets where word co-occurrences are too sparse (BERTopic solves this cleanly)"),
      practicalUseCases = listOf("Support routing + unlabeled product feedback discovery"),
      importantNotes = listOf("Watch multi-label tickets ('crash after payment'): allow predicting multiple tags via Sigmoid probabilities rather than forcing single-class Softmax!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why does BERTopic often outperform traditional LDA on short social media posts or chat snippets?", "Short snippets lack rich per-document word co-occurrences for LDA; BERTopic leverages pretrained semantic embeddings so `'crash'` and `'frozen app'` cluster together cleanly.")
      ),
      practiceQuestions = listOf("Output ALL topics scoring `>= 1` for multi-label support tagging.", "Add IDF weights so rare cues count higher."),
      mcqs = listOf(
        AiLessonMcq("Which modeling approach discovers unknown latent themes in 50,000 unlabeled documents?", listOf("Logistic Regression", "Topic Modeling (LDA / BERTopic)", "Linear Regression", "Sigmoid Classifier"), 1, "Topic modeling uncovers latent clusters without pre-existing labels."),
        AiLessonMcq("If a single support email can belong to BOTH 'Billing' and 'Bug' simultaneously, which problem framing fits?", listOf("Multi-Label Classification", "K-Means", "Regression", "Linear Binary Only"), 0, "Multi-label allows multiple simultaneous positive tags via independent sigmoids.")
      )
    ),
    AiLesson(
      id = "ai_t_125", number = 125, module = AiModule.MODULE_8, level = AiLevel.INTERMEDIATE,
      topicName = "Machine Translation",
      introduction = "Bridging thousands of global languages requires preserving meaning across completely reordered grammar—not substituting words one-by-one.",
      definition = "Neural Machine Translation (NMT) uses Sequence-to-Sequence Encoder-Decoder Transformers (or multilingual LLMs) with Cross-Attention and Beam Search to translate source text cleanly into fluent target languages.",
      detailedExplanation = "Word-for-word rules break immediately when translating Subject-Verb-Object English (`I ate food`) into Subject-Object-Verb Kannada/Japanese or idiomatic phrases. Modern NMT encodes source text into contextual representations (`Encoder`), attends selectively over source tokens (`Cross-Attention`), and decodes fluently target-by-target (`Decoder`) using Beam Search rather than short-sighted greedy picking! Quality benchmarks use **BLEU** and neural semantic **COMET** scores.",
      completeConceptInfo = "Why Beam Search (width `k=4`) beats Greedy Decoding: a slightly lower first word sometimes unlocks a vastly higher-probability grammatically natural sentence!",
      importantTerminology = listOf(
        AiTermItem("Encoder-Decoder Cross-Attention", "Mechanism allowing target language decoder tokens to query relevant source sentence words dynamically."),
        AiTermItem("BLEU / COMET Score", "N-gram overlap precision metric (BLEU) and learned semantic translation benchmark (COMET).")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Bilingual NMT", "Dedicated high-precision translation pair (NLLB, MarianMT)."),
        AiClassificationItem("Multilingual / Zero-Shot LLM Translation", "Shared cross-lingual weights translating dozens of languages.")
      ),
      workingPrinciples = "Encode Source -> Attend via Cross-Attention -> Decode target tokens with Beam Search (`k=4`) -> Score via BLEU/COMET.",
      architectureComponents = "Source Tokenizer -> Encoder -> Cross-Attention Decoder -> Beam Search -> Target Text.",
      syntax = """# BLEU unigram precision proxy calculation
matches = sum(min(hyp.count(w), ref.count(w)) for w in set(hyp))
bleu_1 = matches / max(1, len(hyp))""",
      exampleSummary = "Compare candidate NMT translations cleanly via Clipped Unigram Precision (core BLEU building block).",
      workingProgram = """# Machine Translation Clipped Unigram Precision (BLEU Building Block)
ref = "the cat sat on the mat".split()
hyp_good = "the cat is on the mat".split()
hyp_cheat = "the the the the the the".split()  # Naive precision trap!

def clipped_precision(hyp, ref):
    clipped = sum(min(hyp.count(w), ref.count(w)) for w in set(hyp))
    return clipped / max(1, len(hyp))

print(f"Good Translation Precision:  {clipped_precision(hyp_good, ref):.3f}")
print(f"Repeated-Word Trap Clipped:  {clipped_precision(hyp_cheat, ref):.3f} (stopped 'the' spam!)")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python machine_translation.py` to see why BLEU clips repeated token counts against reference frequency.",
      sampleInput = "Reference vs valid hypothesis vs repeated-word trap",
      sampleStdin = "",
      expectedOutput = """Good Translation Precision:  0.833
Repeated-Word Trap Clipped:  0.333 (stopped 'the' spam!)""",
      lineByLineExplanation = listOf(
        AiLineExplanation("min(hyp.count(w), ref.count(w))", "Clips repeated hypothesis matches at max reference occurrence (`'the'` capped at 2 instead of 6!)."),
        AiLineExplanation("clipped / max(1, len(hyp))", "Prevents degenerative models gaming precision by spamming `'the'` repeatedly.")
      ),
      realWorldApplications = listOf("Real-time global captions & website localization", "Cross-lingual customer support"),
      advantages = listOf("Preserves complex word-order reordering and context idioms far better than phrase tables"),
      disadvantages = listOf("Low-resource languages and idiomatic humor still lose nuance; BLEU penalizes valid synonyms unless paired with COMET"),
      practicalUseCases = listOf("Benchmarking translation pipelines reliably"),
      importantNotes = listOf("Notice why BLEU also adds a Brevity Penalty: without it, outputting just one matching word `'the'` would score `1.000` unigram precision!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Why does BLEU use Clipped Precision + Brevity Penalty?", "Clipped precision prevents repeating common words (`'the the the'`) from inflating scores; Brevity Penalty stops ultra-short 1-word outputs from scoring 100% precision."),
        AiLessonInterviewQa("Compare Greedy Decoding vs Beam Search in Sequence Generation.", "Greedy picks only top-1 next token locally at every step; Beam Search tracks top `K` running candidate paths simultaneously to avoid dead-end sentences.")
      ),
      practiceQuestions = listOf("Implement a simple Brevity Penalty `min(1.0, math.exp(1 - len(ref)/len(hyp)))`.", "Add bigram precision check."),
      mcqs = listOf(
        AiLessonMcq("Why does Neural Machine Translation often use Beam Search instead of Greedy decoding?", listOf("Drops attention", "Tracks top-K full phrase sequences to avoid locally trapped phrasing", "Turns strings to ints", "Reduces vocab size"), 1, "Beam search balances cumulative sequence log-probability over multiple branches."),
        AiLessonMcq("What flaw of raw BLEU score do semantic neural metrics like COMET solve?", listOf("Exact n-gram BLEU unfairly penalizes valid synonyms like 'sofa' vs 'couch'", "BLEU checks audio only", "BLEU requires images", "COMET ignores words"), 0, "Learned embedding metrics credit valid paraphrases instead of literal string matches.")
      )
    ),
    AiLesson(
      id = "ai_t_126", number = 126, module = AiModule.MODULE_8, level = AiLevel.INTERMEDIATE,
      topicName = "Question Answering Systems",
      introduction = "Search engines hand users 10 blue links; Question Answering (QA) pinpoints or synthesizes the exact verified answer straight from enterprise documents.",
      definition = "Question Answering Systems parse natural language questions and return exact extracted text spans (Extractive QA) or grounded synthesized answers (Generative / RAG QA) backed by retrieved passages.",
      detailedExplanation = "Classic **Extractive QA** (SQuAD-style BERT) reads `(Question, Passage)` and predicts start & end token indices highlighting the literal answer substring inside the source text—impossible to hallucinate words not present! Modern **Open-Domain / RAG QA** first retrieves top-K passages via BM25 + Embeddings, optionally reranks with a Cross-Encoder, and asks an LLM to synthesize an answer with inline citations.",
      completeConceptInfo = "Key QA Metrics: Exact Match (`EM`), Token `F1` overlap for Extractive QA; Faithfulness & Context Recall for Generative RAG QA.",
      importantTerminology = listOf(
        AiTermItem("Extractive vs Abstractive QA", "Highlighting exact substring from passage vs synthesizing fluent rephrased answers."),
        AiTermItem("Two-Stage Retriever-Reader", "Fast Bi-Encoder retrieval across 1M docs -> Precise Cross-Encoder / LLM Reader on top 5 docs.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("Closed-Book QA", "Answering strictly from parametric weights (prone to stale facts/hallucination)."),
        AiClassificationItem("Open-Book / RAG QA", "Grounding answers dynamically in freshly retrieved passages.")
      ),
      workingPrinciples = "Encode Question -> Retrieve Top-K Passages -> Score/Extract Span or Generate Grounded Answer with Citations.",
      architectureComponents = "Query -> Retriever (BM25 + Dense Vector) -> Reranker -> Reader / Grounded Synthesizer.",
      syntax = """# Extractive QA token-level F1 score
common = len(set(pred_tokens) & set(gold_tokens))
f1 = 2 * common / (len(pred_tokens) + len(gold_tokens))""",
      exampleSummary = "Build a Retriever-Extractor QA demo retrieving the best matching passage and extracting the exact answer sentence cleanly.",
      workingProgram = """# Open-Book Retriever + Extractive Sentence QA System
docs = [
    ("doc_1", "TensorFlow Lite runs quantized neural networks offline on Android mobile chips."),
    ("doc_2", "PyTorch uses dynamic autograd graphs preferred in AI research labs."),
    ("doc_3", "Cross-validation evaluates k disjoint folds to reduce split variance.")
]

question = input().strip().lower() or "how does tensorflow run offline on android"
q_words = set(question.split()) - {"how", "does", "on", "to", "a", "the"}

best_id, best_text, hits = max(
    ((did, txt, len(q_words & set(txt.lower().replace(".", "").split()))) for did, txt in docs),
    key=lambda x: x[2]
)
print(f"Matched Passage [{best_id}] (overlap={hits}):")
print(f"Answer: {best_text}")""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python qa_system.py` with any question matching the mini knowledge base.",
      sampleInput = "how does tensorflow run offline on android",
      sampleStdin = "how does tensorflow run offline on android",
      expectedOutput = """Matched Passage [doc_1] (overlap=3):
Answer: TensorFlow Lite runs quantized neural networks offline on Android mobile chips.""",
      lineByLineExplanation = listOf(
        AiLineExplanation("q_words = set(question.split()) - {...}", "Extracts content keywords from user query ignoring question helper words."),
        AiLineExplanation("max(..., key=lambda x: x[2])", "Retrieves highest-overlap passage cleanly and returns cited grounding source.")
      ),
      realWorldApplications = listOf("Internal company HR/policy assistants", "Medical literature synthesis tools", "Customer FAQ bots"),
      advantages = listOf("Reduces fabricated facts via live source retrieval + verifiable citations"),
      disadvantages = listOf("Garbage retrieval guarantees garbage answers ('retriever bottleneck')"),
      practicalUseCases = listOf("Evaluating Extractive QA Exact-Match and Token-F1"),
      importantNotes = listOf("Why pair a fast **Bi-Encoder** retriever with a slower **Cross-Encoder** reranker? Bi-Encoders precompute vectors offline in milliseconds (`O(1)` lookup); Cross-Encoders inspect Query+Doc together with full cross-attention for top precision on the top 20 results!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("Compare Bi-Encoder vs Cross-Encoder in Question Answering retrieval pipelines.", "Bi-Encoders embed query and docs separately so millions of vectors search swiftly; Cross-Encoders concatenate `[Query, Doc]` for full deep attention, giving far sharper relevance on top candidates."),
        AiLessonInterviewQa("Differentiate Extractive QA vs Generative RAG QA.", "Extractive QA predicts literal `(start, end)` indices inside retrieved text (zero hallucination, rigid wording); Generative QA synthesizes fluent answers across multiple chunks (flexible, requires groundedness checks).")
      ),
      practiceQuestions = listOf("Return `'No reliable answer found'` when `hits == 0` (abstention threshold!).", "Implement Token F1 grading between predicted and gold answer strings."),
      mcqs = listOf(
        AiLessonMcq("Why does Extractive BERT QA virtually never hallucinate brand-new entities?", listOf("Outputs only `(start, end)` index bounds highlighting words already inside the passage", "Downloads Wikipedia live", "Uses K-Means", "Deletes verbs"), 0, "Extractive models copy substrings directly from the retrieved context."),
        AiLessonMcq("Which retriever architecture runs full cross-attention jointly over `[Query + Passage]` pairs?", listOf("Bi-Encoder", "Cross-Encoder Reranker", "One-Hot Hash", "TF Counter"), 1, "Cross-Encoders score joint pairs accurately as a stage-2 reranker.")
      )
    ),
    AiLesson(
      id = "ai_t_127", number = 127, module = AiModule.MODULE_8, level = AiLevel.INTERMEDIATE,
      topicName = "Speech Recognition and Synthesis",
      introduction = "Completing the voice AI loop, Automatic Speech Recognition (ASR) turns spoken audio into text while Text-to-Speech (TTS) gives AI natural expressive voices.",
      definition = "Speech Recognition (ASR) transcribes acoustic speech frames into text via models like Whisper/Conformer, while Speech Synthesis (TTS) converts written text into natural neural audio waveforms via acoustic synthesizers and vocoders (FastSpeech, VITS, HiFi-GAN).",
      detailedExplanation = "A modern conversational voice pipeline chains **VAD** (Voice Activity Detection detecting when human starts/stops speaking) -> **Streaming ASR** (Whisper/Conformer mapping Mel spectrograms to tokens using CTC or Encoder-Decoder attention) -> **LLM Reasoning** -> **Neural TTS** (predicting Mel spectrogram prosody/pitch + Vocoder reconstructing smooth 24kHz wave samples)!",
      completeConceptInfo = "Key UX KPI: End-to-end **Time-to-First-Audio** (`< 500ms` feels natural conversational flow; waiting 4 seconds feels robotic!).",
      importantTerminology = listOf(
        AiTermItem("CTC (Connectionist Temporal Classification)", "Alignment-free ASR loss handling variable speaking speeds (fast vs slow pronunciation) cleanly."),
        AiTermItem("Neural Vocoder (HiFi-GAN)", "Converts predicted acoustic Mel-spectrograms cleanly into audible time-domain sound waves.")
      ),
      typesAndClassifications = listOf(
        AiClassificationItem("ASR (Speech-to-Text)", "Conformer-CTC, OpenAI Whisper."),
        AiClassificationItem("TTS (Text-to-Speech)", "Two-stage Text -> Mel -> Vocoder, or unified End-to-End audio tokenizers.")
      ),
      workingPrinciples = "ASR: Waveform -> STFT Mel -> Encoder-Decoder -> Text. TTS: Text -> Phoneme Duration/Pitch -> Vocoder -> Audio PCM.",
      architectureComponents = "Mic -> VAD -> ASR -> Text Pipeline -> TTS Acoustic + Vocoder -> Speaker.",
      syntax = """# CTC repeated-blank collapse rule: "h-hh--ee-l-l-o" -> "hello"
# Collapse adjacent duplicates first, then drop '-' blank symbols!""",
      exampleSummary = "Implement the exact **CTC Greedy Decoder** rule collapsing repeated acoustic frames while preserving double letters like `'ll'` in `'hello'`.",
      workingProgram = """# Exact CTC Speech Recognition Path Decoder (Audio Frame -> Text)
# Notice: '-' blank separates intentional double letters like 'l' + '-' + 'l' -> 'll'!
raw_ctc_frames = ["h", "h", "-", "e", "l", "l", "-", "l", "o", "o"]

decoded = []
prev = None
for frame in raw_ctc_frames:
    if frame != prev and frame != "-":
        decoded.append(frame)
    prev = frame

print("Raw ASR Frame Sequence:", "".join(raw_ctc_frames))
print("Collapsed CTC Transcript:", "".join(decoded))""",
      requiredLibraries = listOf("Python 3.10+ Standard Library"),
      executionInstructions = "Run `python speech_ctc_tts.py` to trace how CTC blanks preserve `'ll'` in `'hello'` cleanly.",
      sampleInput = "raw_ctc_frames = ['h','h','-','e','l','l','-','l','o','o']",
      sampleStdin = "",
      expectedOutput = """Raw ASR Frame Sequence: hh-ell-loo
Collapsed CTC Transcript: hello""",
      lineByLineExplanation = listOf(
        AiLineExplanation("if frame != prev and frame != \"-\":", "Collapses consecutive duplicate acoustic slices unless separated by CTC blank `-`."),
        AiLineExplanation("prev = frame", "Updates previous symbol to blank `-`, allowing the second `'l'` to emit cleanly!")
      ),
      realWorldApplications = listOf("Realtime voice assistants & audiobooks", "Multilingual live dubbing & accessibility readers"),
      advantages = listOf("Streaming chunked ASR + TTS reaches conversational sub-second latency"),
      disadvantages = listOf("Voice cloning misuse raises deepfake impersonation risks requiring cryptographic audio watermarks"),
      practicalUseCases = listOf("Building voice-first mobile apps and subtitle generators"),
      importantNotes = listOf("CRITICAL CTC Detail: Always collapse consecutive duplicates FIRST (before deleting `-` blanks)—if you delete `-` blanks first, `'ll'` merges falsely into `'l'`!"),
      interviewQuestions = listOf(
        AiLessonInterviewQa("In CTC Speech Recognition, why can't you strip `-` blanks BEFORE collapsing repeated letters?", "Because blank `-` is specifically inserted between consecutive identical phonemes (`l - l`) so repeated `'l'` becomes `'ll'` instead of collapsing into single `'l'` ('helo')!"),
        AiLessonInterviewQa("What role does a Vocoder play in modern Neural Text-to-Speech?", "Acoustic TTS models predict compressed frequency spectrograms; the Neural Vocoder (e.g. HiFi-GAN) synthesizes crisp phase-coherent raw sound waveforms.")
      ),
      practiceQuestions = listOf("Decode `'b-b-oo-k--k-ee-p-e-r'` -> `'bookkeeper'` cleanly!", "Test adding silence padding blanks at start and end."),
      mcqs = listOf(
        AiLessonMcq("What does the CTC blank token `'-'` decode to in `'l-l'` vs `'ll'`?", listOf("Space character", "`'l-l'` outputs double `'ll'`; `'ll'` collapses to single `'l'`", "Deletes both letters", "End of file"), 1, "CTC blanks separate genuine consecutive duplicate characters."),
        AiLessonMcq("What outputs the raw audible audio waveform from a predicted Mel-spectrogram in TTS?", listOf("Neural Vocoder", "TF-IDF", "Stemming", "BPE Tokenizer"), 0, "Vocoders reconstruct smooth audio PCM samples from Mel spectrograms.")
      )
    )
  )
}
