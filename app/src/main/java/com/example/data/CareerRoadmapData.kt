package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.CompilerLanguage

data class RoadmapMilestone(
  val id: String,
  val title: String,
  val summary: String,
  val estimatedHours: String,
  val skills: List<String>,
  val compilerLanguage: CompilerLanguage? = null,
  val courseTopicId: String? = null,
  val searchPrompt: String
)

data class RoadmapStage(
  val id: String,
  val stageNumber: Int,
  val title: String,
  val subtitle: String,
  val milestones: List<RoadmapMilestone>
)

data class CareerRoadmapPath(
  val id: String,
  val title: String,
  val badge: String,
  val summary: String,
  val estimatedWeeks: String,
  val accentColor: Color,
  val defaultLanguage: CompilerLanguage,
  val stages: List<RoadmapStage>
) {
  val totalMilestones: Int
    get() = stages.sumOf { it.milestones.size }
}

object CareerRoadmapRepository {

  val paths: List<CareerRoadmapPath> = listOf(
    CareerRoadmapPath(
      id = "full_stack",
      title = "Full Stack Developer",
      badge = "Web & Backend",
      summary = "Master semantic UI, async JavaScript, scalable backend APIs, relational databases, and production deployment.",
      estimatedWeeks = "16 Weeks",
      accentColor = Color(0xFF2563EB),
      defaultLanguage = CompilerLanguage.JAVASCRIPT,
      stages = listOf(
        RoadmapStage(
          id = "fs_stage_1",
          stageNumber = 1,
          title = "Frontend Foundations",
          subtitle = "Accessible markup, responsive CSS layouts, and interactive DOM logic",
          milestones = listOf(
            RoadmapMilestone(
              id = "fs_html_css",
              title = "Semantic HTML5 & Modern CSS Grid/Flexbox",
              summary = "Build accessible page structures, responsive layouts, forms, and design tokens without layout shifts.",
              estimatedHours = "14 hrs",
              skills = listOf("HTML5", "Flexbox", "CSS Grid", "ARIA"),
              compilerLanguage = null,
              courseTopicId = "lang_html_css",
              searchPrompt = "Latest CSS Grid subgrid, container queries, and HTML5 semantic best practices"
            ),
            RoadmapMilestone(
              id = "fs_js_async",
              title = "Modern JavaScript (ES6+) & Async Runtime",
              summary = "Understand closures, event loop microtasks, Promises, async/await, and modular state transformations.",
              estimatedHours = "18 hrs",
              skills = listOf("ES6+", "Promises", "Fetch API", "Node.js"),
              compilerLanguage = CompilerLanguage.JAVASCRIPT,
              courseTopicId = null,
              searchPrompt = "Current ECMAScript latest standard features and Node.js LTS async best practices"
            )
          )
        ),
        RoadmapStage(
          id = "fs_stage_2",
          stageNumber = 2,
          title = "Backend Services & Persistence",
          subtitle = "Typed backend APIs, authentication, and caching architectures",
          milestones = listOf(
            RoadmapMilestone(
              id = "fs_java_backend",
              title = "Java 25 LTS & REST API Architecture",
              summary = "Design object-oriented controllers, immutable DTO records, validation pipelines, and clean exception handlers.",
              estimatedHours = "22 hrs",
              skills = listOf("Java 25", "Records", "REST APIs", "Auth"),
              compilerLanguage = CompilerLanguage.JAVA,
              courseTopicId = "lang_java",
              searchPrompt = "Java 25 LTS features and modern REST API backend architecture best practices"
            ),
            RoadmapMilestone(
              id = "fs_api_testing",
              title = "API Caching, Security & Integration Testing",
              summary = "Implement rate limiting, JWT session validation, structured JSON contracts, and automated regression suites.",
              estimatedHours = "14 hrs",
              skills = listOf("REST Validation", "Caching", "JWT", "Testing"),
              compilerLanguage = CompilerLanguage.PYTHON,
              courseTopicId = "lang_python",
              searchPrompt = "Modern REST API caching strategies, rate limiting, and integration testing practices"
            )
          )
        ),
        RoadmapStage(
          id = "fs_stage_3",
          stageNumber = 3,
          title = "Production Engineering",
          subtitle = "Linux operations, automated testing, and performance diagnostics",
          milestones = listOf(
            RoadmapMilestone(
              id = "fs_linux_deploy",
              title = "Linux Shell, Reverse Proxies & CI Checks",
              summary = "Configure process supervisors, environment secrets, TLS termination, and reproducible test suites.",
              estimatedHours = "12 hrs",
              skills = listOf("Linux", "Processes", "CI/CD", "Security"),
              compilerLanguage = CompilerLanguage.GO,
              courseTopicId = "linux",
              searchPrompt = "Modern CI/CD pipeline hardening and OWASP Top 10 web security essentials"
            )
          )
        )
      )
    ),
    CareerRoadmapPath(
      id = "ai_engineer",
      title = "AI Engineer",
      badge = "ML & GenAI",
      summary = "Go from Python scientific computing and neural architectures to Search-grounded Gemini agents and evaluation.",
      estimatedWeeks = "18 Weeks",
      accentColor = Color(0xFF7C3AED),
      defaultLanguage = CompilerLanguage.PYTHON,
      stages = listOf(
        RoadmapStage(
          id = "ai_stage_1",
          stageNumber = 1,
          title = "Python & Applied Mathematics",
          subtitle = "Vectorized computing, probability, and reproducible data pipelines",
          milestones = listOf(
            RoadmapMilestone(
              id = "ai_python_core",
              title = "Python Data Structures & Algorithmic Fluency",
              summary = "Master comprehensions, generators, type hints, numerical processing, and clean experiment scripts.",
              estimatedHours = "16 hrs",
              skills = listOf("Python 3", "Type Hints", "Generators", "Algorithms"),
              compilerLanguage = CompilerLanguage.PYTHON,
              courseTopicId = "lang_python",
              searchPrompt = "Latest Python LTS performance improvements and type annotation best practices"
            ),
            RoadmapMilestone(
              id = "ai_stat_r",
              title = "Statistical Inference & Exploratory Modeling",
              summary = "Analyze distributions, hypothesis tests, bias-variance trade-offs, and regression diagnostics.",
              estimatedHours = "14 hrs",
              skills = listOf("Probability", "Distributions", "R Stats", "Evaluation"),
              compilerLanguage = CompilerLanguage.R,
              courseTopicId = "r_programming",
              searchPrompt = "Essential statistical tests and bias-variance diagnostics in machine learning"
            )
          )
        ),
        RoadmapStage(
          id = "ai_stage_2",
          stageNumber = 2,
          title = "Machine Learning & Deep Learning",
          subtitle = "Supervised models, gradient optimization, and Transformer blocks",
          milestones = listOf(
            RoadmapMilestone(
              id = "ai_ml_models",
              title = "Classical ML Pipelines & Cross-Validation",
              summary = "Train decision trees, ensembles, SVMs, and feature scalers without data leakage.",
              estimatedHours = "20 hrs",
              skills = listOf("Scikit-Learn", "Cross-Validation", "Ensembles", "AUC/F1"),
              compilerLanguage = CompilerLanguage.PYTHON,
              courseTopicId = "machine_learning",
              searchPrompt = "Modern tabular machine learning best practices and cross-validation pitfalls"
            ),
            RoadmapMilestone(
              id = "ai_transformers",
              title = "Neural Networks & Self-Attention Architecture",
              summary = "Understand backpropagation, normalization layers, multi-head attention, embeddings, and quantization.",
              estimatedHours = "22 hrs",
              skills = listOf("PyTorch", "Transformers", "Attention", "Embeddings"),
              compilerLanguage = CompilerLanguage.PYTHON,
              courseTopicId = "ai",
              searchPrompt = "Latest transformer efficiency techniques like grouped-query attention and quantization"
            )
          )
        ),
        RoadmapStage(
          id = "ai_stage_3",
          stageNumber = 3,
          title = "Applied GenAI & Grounded Systems",
          subtitle = "Tool calling, Search Grounding, voice interfaces, and guardrails",
          milestones = listOf(
            RoadmapMilestone(
              id = "ai_rag_grounding",
              title = "Search Grounding, Structured JSON & Eval Harnesses",
              summary = "Reduce hallucinations with Google Search grounding, schema validation, and automated benchmark suites.",
              estimatedHours = "16 hrs",
              skills = listOf("Search Grounding", "Tool Calling", "JSON Schema", "Evals"),
              compilerLanguage = CompilerLanguage.PYTHON,
              courseTopicId = "ai",
              searchPrompt = "Best practices for LLM Search Grounding, RAG evaluation, and structured outputs"
            )
          )
        )
      )
    ),
    CareerRoadmapPath(
      id = "systems_dsa",
      title = "Systems & DSA Engineer",
      badge = "Core CS",
      summary = "Build rock-solid memory discipline, C/C++ internals, algorithmic problem solving, and Linux systems fluency.",
      estimatedWeeks = "14 Weeks",
      accentColor = Color(0xFF059669),
      defaultLanguage = CompilerLanguage.CPP,
      stages = listOf(
        RoadmapStage(
          id = "sys_stage_1",
          stageNumber = 1,
          title = "Low-Level Memory & Pointers",
          subtitle = "Stack vs heap layout, pointer arithmetic, and RAII",
          milestones = listOf(
            RoadmapMilestone(
              id = "sys_c_pointers",
              title = "C Pointers, Structs & Heap Lifecycle",
              summary = "Eliminate dangling pointers, buffer overflows, and leaks using manual allocation discipline.",
              estimatedHours = "18 hrs",
              skills = listOf("C23", "Pointers", "malloc/free", "Bitwise"),
              compilerLanguage = CompilerLanguage.C,
              courseTopicId = "lang_c",
              searchPrompt = "C23 language standard highlights and C memory safety static analysis tools"
            ),
            RoadmapMilestone(
              id = "sys_cpp_stl",
              title = "Modern C++ STL, Move Semantics & Complexity",
              summary = "Leverage vectors, hash maps, priority queues, smart pointers, and zero-overhead abstractions.",
              estimatedHours = "20 hrs",
              skills = listOf("C++20/23", "STL", "Smart Pointers", "Graphs"),
              compilerLanguage = CompilerLanguage.CPP,
              courseTopicId = "lang_cpp",
              searchPrompt = "Modern C++ STL container performance guarantees and C++23 features"
            )
          )
        ),
        RoadmapStage(
          id = "sys_stage_2",
          stageNumber = 2,
          title = "Algorithms & OS Internals",
          subtitle = "Graph traversal, dynamic programming, concurrency, and Linux",
          milestones = listOf(
            RoadmapMilestone(
              id = "sys_dsa_dp",
              title = "Trees, Shortest Paths & Dynamic Programming",
              summary = "Solve campus and FAANG coding problems methodically with state transitions and invariants.",
              estimatedHours = "24 hrs",
              skills = listOf("DP", "BFS/DFS", "Dijkstra", "Tries"),
              compilerLanguage = CompilerLanguage.CPP,
              courseTopicId = "dsa",
              searchPrompt = "Most common technical interview patterns for graphs and dynamic programming"
            ),
            RoadmapMilestone(
              id = "sys_linux_os",
              title = "Linux Processes, Signals & Virtual Memory",
              summary = "Debug syscalls, pipes, file descriptors, threads, and scheduling bottlenecks.",
              estimatedHours = "14 hrs",
              skills = listOf("Linux", "POSIX", "Concurrency", "Profiling"),
              compilerLanguage = CompilerLanguage.C,
              courseTopicId = "linux",
              searchPrompt = "Linux POSIX threads synchronization best practices and perf profiling basics"
            )
          )
        )
      )
    ),
    CareerRoadmapPath(
      id = "data_scientist",
      title = "Data Scientist",
      badge = "Analytics & R",
      summary = "Transform raw datasets into statistical insights, clean visualizations, and predictive models using R and Python.",
      estimatedWeeks = "12 Weeks",
      accentColor = Color(0xFFD97706),
      defaultLanguage = CompilerLanguage.R,
      stages = listOf(
        RoadmapStage(
          id = "ds_stage_1",
          stageNumber = 1,
          title = "Data Wrangling & R Computing",
          subtitle = "Vectorized R operations, data frames, and SQL aggregation",
          milestones = listOf(
            RoadmapMilestone(
              id = "ds_r_core",
              title = "R Vectors, Factors & Data Frames",
              summary = "Perform clean missing-value handling, vectorized filtering, and grouped summaries in R.",
              estimatedHours = "14 hrs",
              skills = listOf("R 4.x", "Data Frames", "Factors", "NA Safety"),
              compilerLanguage = CompilerLanguage.R,
              courseTopicId = "r_programming",
              searchPrompt = "Current stable R release features and tidy data wrangling best practices"
            ),
            RoadmapMilestone(
              id = "ds_eda_viz",
              title = "Exploratory Analytics & Feature Engineering",
              summary = "Uncover outliers, correlations, and domain features using Python and R.",
              estimatedHours = "16 hrs",
              skills = listOf("EDA", "Normalization", "SQL Windows", "Outliers"),
              compilerLanguage = CompilerLanguage.PYTHON,
              courseTopicId = "data_science",
              searchPrompt = "Best practices for exploratory data analysis and handling imbalanced datasets"
            )
          )
        )
      )
    )
  )

  fun findById(pathId: String?): CareerRoadmapPath {
    return paths.firstOrNull { it.id == pathId } ?: paths.first()
  }
}
