package com.example.data.quizzone

import com.squareup.moshi.JsonClass

enum class QuizZoneDifficulty(
  val label: String,
  val secondsPerQuestion: Int
) {
  EASY("Easy", 45),
  MEDIUM("Medium", 60),
  HARD("Hard", 75)
}

enum class QuizZoneCategoryGroup(val label: String) {
  ALL("All"),
  LANGUAGES("Languages"),
  WEB_AND_DATA("Web & DB"),
  SYSTEMS_AND_CS("Systems & CS"),
  AI_AND_DS("AI & Data Science")
}

enum class QuizZoneCategory(
  val id: String,
  val displayName: String,
  val shortTag: String,
  val subtitle: String,
  val group: QuizZoneCategoryGroup,
  val topics: List<String>
) {
  C_PROGRAMMING(
    id = "c_programming",
    displayName = "C Programming",
    shortTag = "C",
    subtitle = "Pointers, memory layout, structs, preprocessor & UB",
    group = QuizZoneCategoryGroup.LANGUAGES,
    topics = listOf("Basics & Operators", "Pointers & Memory", "Arrays & Strings", "Structs & File I/O", "Storage & Preprocessor")
  ),
  CPP(
    id = "cpp",
    displayName = "C++",
    shortTag = "C++",
    subtitle = "OOP, templates, STL containers, RAII & move semantics",
    group = QuizZoneCategoryGroup.LANGUAGES,
    topics = listOf("OOP & Polymorphism", "Memory & RAII", "STL & Iterators", "Templates & Modern C++", "Value Categories & Semantics")
  ),
  JAVA(
    id = "java",
    displayName = "Java",
    shortTag = "Java",
    subtitle = "JVM internals, OOP, collections, streams & concurrency",
    group = QuizZoneCategoryGroup.LANGUAGES,
    topics = listOf("JVM & Memory", "OOP & Interfaces", "Collections & Generics", "Exceptions & Streams", "Concurrency & Threads")
  ),
  PYTHON(
    id = "python",
    displayName = "Python",
    shortTag = "Python",
    subtitle = "Data model, generators, decorators, async & scoping",
    group = QuizZoneCategoryGroup.LANGUAGES,
    topics = listOf("Core Data Types", "Functions & Scope", "OOP & Dunder Methods", "Iterators & Decorators", "Concurrency & Internals")
  ),
  JAVASCRIPT(
    id = "javascript",
    displayName = "JavaScript",
    shortTag = "JS",
    subtitle = "Event loop, closures, prototypes, promises & ES6+",
    group = QuizZoneCategoryGroup.WEB_AND_DATA,
    topics = listOf("Types & Coercion", "Scope & Closures", "Prototypes & this", "Async & Event Loop", "DOM & ES6+ Patterns")
  ),
  HTML(
    id = "html",
    displayName = "HTML",
    shortTag = "HTML5",
    subtitle = "Semantic markup, forms, accessibility, SEO & browser APIs",
    group = QuizZoneCategoryGroup.WEB_AND_DATA,
    topics = listOf("Semantic Structure", "Forms & Validation", "Accessibility & ARIA", "Media & Meta Tags", "HTML5 APIs & Performance")
  ),
  CSS(
    id = "css",
    displayName = "CSS",
    shortTag = "CSS3",
    subtitle = "Cascade, specificity, Flexbox, Grid, stacking & responsive UI",
    group = QuizZoneCategoryGroup.WEB_AND_DATA,
    topics = listOf("Selectors & Specificity", "Box Model & Positioning", "Flexbox & Grid", "Responsive & Variables", "Animations & Rendering")
  ),
  SQL(
    id = "sql",
    displayName = "SQL",
    shortTag = "SQL",
    subtitle = "Joins, aggregations, window functions, CTEs & query tuning",
    group = QuizZoneCategoryGroup.WEB_AND_DATA,
    topics = listOf("Queries & Filtering", "Joins & Subqueries", "Aggregations & Windowing", "DDL, Constraints & Views", "Indexing & Transactions")
  ),
  DBMS(
    id = "dbms",
    displayName = "DBMS",
    shortTag = "DBMS",
    subtitle = "ACID, normalization, B+ trees, concurrency & recovery",
    group = QuizZoneCategoryGroup.WEB_AND_DATA,
    topics = listOf("Keys & Relational Model", "Normalization & FDs", "Transactions & ACID", "Concurrency & Locking", "Storage & B+ Trees")
  ),
  R_PROGRAMMING(
    id = "r_programming",
    displayName = "R Programming",
    shortTag = "R",
    subtitle = "Vectors, factors, data frames, apply family, ggplot2 & stats",
    group = QuizZoneCategoryGroup.AI_AND_DS,
    topics = listOf("Vectors & Recycling", "Data Frames & Lists", "Apply & Functional R", "Scoping & Environments", "Stats & Visualization")
  ),
  LINUX(
    id = "linux",
    displayName = "Linux",
    shortTag = "Linux",
    subtitle = "Shell commands, permissions, processes, pipes & networking",
    group = QuizZoneCategoryGroup.SYSTEMS_AND_CS,
    topics = listOf("Filesystem & Commands", "Permissions & Users", "Processes & Signals", "Shell Scripting & Text", "Networking & Kernel")
  ),
  DATA_STRUCTURES(
    id = "data_structures",
    displayName = "Data Structures",
    shortTag = "DSA",
    subtitle = "Arrays, trees, graphs, heaps, hashing & complexity analysis",
    group = QuizZoneCategoryGroup.SYSTEMS_AND_CS,
    topics = listOf("Arrays, Stacks & Queues", "Linked Lists & Hashing", "Trees & Heaps", "Graphs & Shortest Paths", "DP, Tries & Complexity")
  ),
  ARTIFICIAL_INTELLIGENCE(
    id = "artificial_intelligence",
    displayName = "Artificial Intelligence",
    shortTag = "AI",
    subtitle = "Search, heuristics, CSP, game playing, logic & MDPs",
    group = QuizZoneCategoryGroup.AI_AND_DS,
    topics = listOf("Agents & Uninformed Search", "Heuristic & A* Search", "Adversarial & CSP", "Logic & Probabilistic AI", "LLMs, RAG & Planning")
  ),
  MACHINE_LEARNING(
    id = "machine_learning",
    displayName = "Machine Learning",
    shortTag = "ML",
    subtitle = "Regression, trees, SVMs, neural nets, bias-variance & metrics",
    group = QuizZoneCategoryGroup.AI_AND_DS,
    topics = listOf("Supervised Learning", "Evaluation & Bias-Variance", "Ensembles & SVMs", "Unsupervised & PCA", "Deep Learning & Optimization")
  ),
  DATA_SCIENCE(
    id = "data_science",
    displayName = "Data Science",
    shortTag = "DS",
    subtitle = "EDA, probability, hypothesis testing, pandas & feature engineering",
    group = QuizZoneCategoryGroup.AI_AND_DS,
    topics = listOf("EDA & Data Cleaning", "Probability & Distributions", "Hypothesis Testing", "Feature Engineering", "Experimentation & Pipelines")
  ),
  COMPUTER_FUNDAMENTALS(
    id = "computer_fundamentals",
    displayName = "Computer Fundamentals",
    shortTag = "CS",
    subtitle = "Number systems, CPU architecture, OS scheduling, memory & networks",
    group = QuizZoneCategoryGroup.SYSTEMS_AND_CS,
    topics = listOf("Binary & Digital Logic", "CPU & Cache Architecture", "OS & Virtual Memory", "Deadlocks & Scheduling", "Computer Networks")
  ),
  CYBER_SECURITY(
    id = "cyber_security",
    displayName = "Cyber Security",
    shortTag = "Sec",
    subtitle = "CIA triad, OWASP, cryptography, Linux hardening & incident response",
    group = QuizZoneCategoryGroup.SYSTEMS_AND_CS,
    topics = listOf("CIA Triad", "Network Security", "Web & OWASP", "Cryptography", "Incident Response")
  ),
  OPERATING_SYSTEMS(
    id = "operating_systems",
    displayName = "Operating Systems",
    shortTag = "OS",
    subtitle = "Processes, threads, scheduling, virtual memory, deadlocks & file systems",
    group = QuizZoneCategoryGroup.SYSTEMS_AND_CS,
    topics = listOf("Processes & Threads", "CPU Scheduling", "Synchronization & Deadlocks", "Memory & Paging", "Storage & File Systems")
  ),
  COMPUTER_NETWORKS(
    id = "computer_networks",
    displayName = "Computer Networks",
    shortTag = "CN",
    subtitle = "OSI/TCP-IP, routing, DNS, HTTP/TLS, sockets & congestion control",
    group = QuizZoneCategoryGroup.SYSTEMS_AND_CS,
    topics = listOf("OSI & TCP/IP", "IP Addressing & Routing", "TCP, UDP & Flow Control", "HTTP, DNS & TLS", "Network Performance")
  );

  companion object {
    private val ALIAS_TO_CATEGORY: Map<String, QuizZoneCategory> = mapOf(
      "c" to C_PROGRAMMING,
      "lang_c" to C_PROGRAMMING,
      "sub_c" to C_PROGRAMMING,
      "c_programming" to C_PROGRAMMING,
      "c++" to CPP,
      "cpp" to CPP,
      "lang_cpp" to CPP,
      "sub_cpp" to CPP,
      "java" to JAVA,
      "lang_java" to JAVA,
      "sub_java" to JAVA,
      "py" to PYTHON,
      "python" to PYTHON,
      "lang_python" to PYTHON,
      "sub_python" to PYTHON,
      "js" to JAVASCRIPT,
      "javascript" to JAVASCRIPT,
      "html" to HTML,
      "html5" to HTML,
      "html_css" to HTML,
      "html/css" to HTML,
      "lang_html_css" to HTML,
      "sub_html_css" to HTML,
      "css" to CSS,
      "css3" to CSS,
      "sql" to SQL,
      "dbms" to DBMS,
      "sql_dbms" to DBMS,
      "r" to R_PROGRAMMING,
      "r_prog" to R_PROGRAMMING,
      "r_programming" to R_PROGRAMMING,
      "sub_r" to R_PROGRAMMING,
      "linux" to LINUX,
      "bash" to LINUX,
      "shell" to LINUX,
      "sub_linux" to LINUX,
      "dsa" to DATA_STRUCTURES,
      "sub_dsa" to DATA_STRUCTURES,
      "data_structures" to DATA_STRUCTURES,
      "ai" to ARTIFICIAL_INTELLIGENCE,
      "sub_ai" to ARTIFICIAL_INTELLIGENCE,
      "artificial_intelligence" to ARTIFICIAL_INTELLIGENCE,
      "ml" to MACHINE_LEARNING,
      "machine_learning" to MACHINE_LEARNING,
      "ds" to DATA_SCIENCE,
      "data_science" to DATA_SCIENCE,
      "cf" to COMPUTER_FUNDAMENTALS,
      "cs" to COMPUTER_FUNDAMENTALS,
      "computer_fundamentals" to COMPUTER_FUNDAMENTALS,
      "cyber" to CYBER_SECURITY,
      "sec" to CYBER_SECURITY,
      "security" to CYBER_SECURITY,
      "cyber_security" to CYBER_SECURITY,
      "os" to OPERATING_SYSTEMS,
      "sub_os" to OPERATING_SYSTEMS,
      "operating_systems" to OPERATING_SYSTEMS,
      "cn" to COMPUTER_NETWORKS,
      "networks" to COMPUTER_NETWORKS,
      "computer_networks" to COMPUTER_NETWORKS
    )

    fun fromId(id: String?): QuizZoneCategory? {
      if (id.isNullOrBlank()) return null
      val trimmed = id.trim()
      val normalized = trimmed.lowercase()
        .replace(Regex("[\\s\\-]+"), "_")
        .replace(Regex("[^a-z0-9_/+]"), "")
        .trim('_')
      return ALIAS_TO_CATEGORY[trimmed.lowercase()]
        ?: ALIAS_TO_CATEGORY[normalized]
        ?: entries.firstOrNull {
          it.id.equals(trimmed, ignoreCase = true) ||
            it.name.equals(trimmed, ignoreCase = true) ||
            it.displayName.equals(trimmed, ignoreCase = true) ||
            it.shortTag.equals(trimmed, ignoreCase = true) ||
            normalizeTopicKey(it.displayName) == normalizeTopicKey(trimmed)
        }
    }
  }
}

/**
 * Normalizes topic and category strings so lookups never fail due to
 * casing, extra whitespace, hyphens, underscores, or punctuation differences.
 */
fun normalizeTopicKey(raw: String?): String {
  if (raw.isNullOrBlank()) return ""
  return raw.trim()
    .lowercase()
    .replace("&", " and ")
    .replace(Regex("[^a-z0-9+*#]+"), " ")
    .trim()
    .replace(Regex("\\s+"), " ")
}

/**
 * Clean, user-facing category model for the simplified Category-Based Quiz Zone.
 * Maps every existing QuizZoneQuestion deterministically with zero loss or duplication.
 */
enum class QuizZoneBrowseCategory(
  val id: String,
  val displayName: String,
  val subtitle: String,
  val isAll: Boolean = false
) {
  ALL_QUESTIONS(
    id = "all",
    displayName = "All Questions",
    subtitle = "Search, filter, and practice every MCQ across all 12 categories",
    isAll = true
  ),
  PROGRAMMING_BASICS(
    id = "programming_basics",
    displayName = "Programming Basics",
    subtitle = "Variables, control flow, pointers, memory, syntax & fundamentals"
  ),
  OOP_CONCEPTS(
    id = "oop_concepts",
    displayName = "OOP Concepts",
    subtitle = "Classes, inheritance, polymorphism, encapsulation & interfaces"
  ),
  DATA_STRUCTURES(
    id = "data_structures",
    displayName = "Data Structures",
    subtitle = "Arrays, strings, linked lists, stacks, queues, trees & graphs"
  ),
  ALGORITHMS(
    id = "algorithms",
    displayName = "Algorithms",
    subtitle = "Sorting, searching, recursion, DP, greedy & heuristic search"
  ),
  DBMS(
    id = "dbms",
    displayName = "DBMS",
    subtitle = "SQL queries, joins, indexing, normalization, ACID & locking"
  ),
  OPERATING_SYSTEMS(
    id = "operating_systems",
    displayName = "Operating Systems",
    subtitle = "Processes, threads, scheduling, virtual memory & Linux systems"
  ),
  COMPUTER_NETWORKS(
    id = "computer_networks",
    displayName = "Computer Networks",
    subtitle = "OSI model, TCP/IP, HTTP/HTTPS, DNS, subnetting & routing"
  ),
  CYBER_SECURITY(
    id = "cyber_security",
    displayName = "Cyber Security",
    subtitle = "Cryptography, AppSec, OWASP, hardening & incident response"
  ),
  R_PROGRAMMING(
    id = "r_programming",
    displayName = "R Programming",
    subtitle = "Vectors, data frames, tidyverse, apply family & ggplot2"
  ),
  WEB_DEVELOPMENT(
    id = "web_development",
    displayName = "Web Development",
    subtitle = "HTML5 semantics, accessibility, CSS Flexbox/Grid & JavaScript"
  ),
  DATA_SCIENCE(
    id = "data_science",
    displayName = "Data Science",
    subtitle = "EDA, probability, hypothesis testing & feature engineering"
  ),
  MACHINE_LEARNING(
    id = "machine_learning",
    displayName = "Machine Learning",
    subtitle = "Supervised/unsupervised ML, deep learning, LLMs & RAG"
  );

  companion object {
    val SUBJECT_CATEGORIES: List<QuizZoneBrowseCategory>
      get() = entries.filter { !it.isAll }

    private val ALIASES: Map<String, QuizZoneBrowseCategory> = mapOf(
      "all" to ALL_QUESTIONS,
      "all_questions" to ALL_QUESTIONS,
      "programming_basics" to PROGRAMMING_BASICS,
      "c" to PROGRAMMING_BASICS,
      "c_programming" to PROGRAMMING_BASICS,
      "cpp" to PROGRAMMING_BASICS,
      "c++" to PROGRAMMING_BASICS,
      "java" to PROGRAMMING_BASICS,
      "python" to PROGRAMMING_BASICS,
      "py" to PROGRAMMING_BASICS,
      "computer_fundamentals" to PROGRAMMING_BASICS,
      "cs" to PROGRAMMING_BASICS,
      "oop" to OOP_CONCEPTS,
      "oop_concepts" to OOP_CONCEPTS,
      "dsa" to DATA_STRUCTURES,
      "data_structures" to DATA_STRUCTURES,
      "algo" to ALGORITHMS,
      "algorithms" to ALGORITHMS,
      "dbms" to DBMS,
      "sql" to DBMS,
      "sql_dbms" to DBMS,
      "os" to OPERATING_SYSTEMS,
      "operating_systems" to OPERATING_SYSTEMS,
      "linux" to OPERATING_SYSTEMS,
      "cn" to COMPUTER_NETWORKS,
      "computer_networks" to COMPUTER_NETWORKS,
      "cyber" to CYBER_SECURITY,
      "cyber_security" to CYBER_SECURITY,
      "r" to R_PROGRAMMING,
      "r_programming" to R_PROGRAMMING,
      "web" to WEB_DEVELOPMENT,
      "web_development" to WEB_DEVELOPMENT,
      "html" to WEB_DEVELOPMENT,
      "css" to WEB_DEVELOPMENT,
      "js" to WEB_DEVELOPMENT,
      "javascript" to WEB_DEVELOPMENT,
      "ds" to DATA_SCIENCE,
      "data_science" to DATA_SCIENCE,
      "ml" to MACHINE_LEARNING,
      "machine_learning" to MACHINE_LEARNING,
      "ai" to MACHINE_LEARNING,
      "artificial_intelligence" to MACHINE_LEARNING
    )

    fun fromId(raw: String?): QuizZoneBrowseCategory? {
      if (raw.isNullOrBlank()) return null
      val trimmed = raw.trim()
      val lower = trimmed.lowercase()
      val slug = lower.replace(Regex("[\\s\\-]+"), "_").trim('_')
      return ALIASES[lower]
        ?: ALIASES[slug]
        ?: entries.firstOrNull {
          it.id.equals(trimmed, ignoreCase = true) ||
            it.name.equals(trimmed, ignoreCase = true) ||
            it.displayName.equals(trimmed, ignoreCase = true) ||
            normalizeTopicKey(it.displayName) == normalizeTopicKey(trimmed)
        }
    }

    private val ALGO_REGEX = Regex(
      "(sort|search|dynamic programming|\\bdp\\b|complexity|big-?o|greedy|backtrack|dijkstra|shortest path|bellman|kruskal|prim|floyd|topo|bfs|dfs|algorithm|binary search|two pointer|sliding window|divide and conquer|recursion|recursive|memoiz|knapsack|lcs)",
      RegexOption.IGNORE_CASE
    )
    private val AI_SEARCH_REGEX = Regex(
      "(search|heuristic|a\\*|minimax|alpha-beta|adversarial|csp|constraint|planning|backtrack|bfs|dfs|uniform cost|greedy|dijkstra)",
      RegexOption.IGNORE_CASE
    )
    private val NETWORK_REGEX = Regex(
      "(network|tcp|udp|http|dns|osi|\\bip\\b|subnet|arp|dhcp|nat)",
      RegexOption.IGNORE_CASE
    )
    private val OS_REGEX = Regex(
      "(operating|virtual memory|deadlock|scheduling|process|thread|page|cpu|cache|\\bos\\b|linux|bash|kernel)",
      RegexOption.IGNORE_CASE
    )
    private val OOP_TOPIC_REGEX = Regex(
      "(oop|object[- ]oriented|class|object|inherit|polymorph|encapsul|abstract|interface|constructor|destructor|virtual|vtable|mro|dunder|magic method|raii|override|overload|diamond|super\\(\\)|getter|setter|enum|solid|design pattern|s3|s4|r6|method dispatch|value categor)",
      RegexOption.IGNORE_CASE
    )
    private val OOP_TEXT_REGEX = Regex(
      "(polymorphism|inheritance|encapsulation|abstraction|abstract class|interface |virtual function|constructor|destructor|vtable|method overriding|method overloading|\\boop\\b)",
      RegexOption.IGNORE_CASE
    )
    private val DS_REGEX = Regex(
      "(array|string|linked list|stack|queue|tree|heap|hash|trie|vector|list|tuple|dict|dictionary|set|collection|stl|generic|container|iterator|pointer|slice|slicing|matrix)",
      RegexOption.IGNORE_CASE
    )

    fun classify(question: QuizZoneQuestion): QuizZoneBrowseCategory {
      val topic = question.topic
      val text = question.questionText
      return when (question.category) {
        QuizZoneCategory.DBMS, QuizZoneCategory.SQL -> DBMS
        QuizZoneCategory.R_PROGRAMMING -> R_PROGRAMMING
        QuizZoneCategory.CYBER_SECURITY -> CYBER_SECURITY
        QuizZoneCategory.COMPUTER_NETWORKS -> COMPUTER_NETWORKS
        QuizZoneCategory.OPERATING_SYSTEMS, QuizZoneCategory.LINUX -> OPERATING_SYSTEMS
        QuizZoneCategory.HTML, QuizZoneCategory.CSS, QuizZoneCategory.JAVASCRIPT -> WEB_DEVELOPMENT
        QuizZoneCategory.DATA_SCIENCE -> DATA_SCIENCE
        QuizZoneCategory.MACHINE_LEARNING -> MACHINE_LEARNING
        QuizZoneCategory.DATA_STRUCTURES ->
          if (ALGO_REGEX.containsMatchIn(topic)) ALGORITHMS else DATA_STRUCTURES
        QuizZoneCategory.ARTIFICIAL_INTELLIGENCE ->
          if (AI_SEARCH_REGEX.containsMatchIn(topic)) ALGORITHMS else MACHINE_LEARNING
        QuizZoneCategory.COMPUTER_FUNDAMENTALS -> when {
          NETWORK_REGEX.containsMatchIn(topic) -> COMPUTER_NETWORKS
          OS_REGEX.containsMatchIn(topic) -> OPERATING_SYSTEMS
          else -> PROGRAMMING_BASICS
        }
        QuizZoneCategory.C_PROGRAMMING,
        QuizZoneCategory.CPP,
        QuizZoneCategory.JAVA,
        QuizZoneCategory.PYTHON -> when {
          OOP_TOPIC_REGEX.containsMatchIn(topic) -> OOP_CONCEPTS
          ALGO_REGEX.containsMatchIn(topic) -> ALGORITHMS
          DS_REGEX.containsMatchIn(topic) -> DATA_STRUCTURES
          OOP_TEXT_REGEX.containsMatchIn(text) -> OOP_CONCEPTS
          else -> PROGRAMMING_BASICS
        }
      }
    }
  }
}

data class QuizZoneQuestion(
  val id: String,
  val category: QuizZoneCategory,
  val topic: String,
  val difficulty: QuizZoneDifficulty,
  val questionText: String,
  val codeSnippet: String? = null,
  val options: List<String>,
  val correctIndex: Int,
  val explanation: String
) {
  init {
    require(options.size == 4) { "Question $id must have exactly 4 options" }
    require(correctIndex in 0..3) { "Question $id must have correctIndex in 0..3" }
  }
}

@JsonClass(generateAdapter = true)
data class QuizZoneAnswerReview(
  val questionId: String,
  val questionNumber: Int,
  val questionText: String,
  val codeSnippet: String?,
  val topic: String,
  val difficultyLabel: String,
  val options: List<String>,
  val selectedIndex: Int?,
  val correctIndex: Int,
  val explanation: String
) {
  val isCorrect: Boolean
    get() = selectedIndex == correctIndex

  val isSkipped: Boolean
    get() = selectedIndex == null
}

@JsonClass(generateAdapter = true)
data class QuizZoneResultRecord(
  val sessionId: String,
  val categoryId: String,
  val categoryName: String,
  val topicFilter: String,
  val difficultyFilterLabel: String,
  val totalQuestions: Int,
  val correctAnswers: Int,
  val incorrectAnswers: Int,
  val unansweredCount: Int,
  val score: Int,
  val percentage: Int,
  val performanceFeedback: String,
  val timeTakenSeconds: Int,
  val timedOut: Boolean = false,
  val completedAtMillis: Long,
  val reviews: List<QuizZoneAnswerReview>
)

@JsonClass(generateAdapter = true)
data class InProgressQuizSession(
  val sessionId: String,
  val categoryId: String,
  val topicFilter: String,
  val difficultyFilterName: String,
  val questionIds: List<String>,
  val currentIndex: Int,
  val selectedAnswers: Map<String, Int>,
  val remainingSeconds: Int,
  val totalDurationSeconds: Int,
  val randomizeQuestions: Boolean,
  val startedAtMillis: Long,
  val savedAtMillis: Long
)

data class QuizZoneCategoryProgress(
  val category: QuizZoneCategory,
  val totalBankQuestions: Int,
  val attemptsCount: Int,
  val bestPercentage: Int,
  val latestPercentage: Int?,
  val uniqueQuestionsAnsweredCount: Int
) {
  val isCompleted: Boolean
    get() = attemptsCount > 0
}
