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
        .replace("-", "_")
        .replace(" ", "_")
      return ALIAS_TO_CATEGORY[trimmed.lowercase()]
        ?: ALIAS_TO_CATEGORY[normalized]
        ?: entries.firstOrNull {
          it.id.equals(trimmed, ignoreCase = true) ||
            it.name.equals(trimmed, ignoreCase = true) ||
            it.displayName.equals(trimmed, ignoreCase = true) ||
            it.shortTag.equals(trimmed, ignoreCase = true)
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
