package com.example.model

import androidx.compose.ui.graphics.Color

enum class DsaCourseTab(val label: String) {
  HOME("Visual Home"),
  TOPIC_DETAIL("Topic Guide"),
  NOTES("Learning Notes"),
  PRACTICE("Practice Zone")
}

enum class DsaTopicId(
  val title: String,
  val shortDescription: String,
  val difficulty: String,
  val categoryHint: String,
  val accentColor: Color
) {
  ARRAYS(
    title = "Arrays",
    shortDescription = "Indexed contiguous memory elements with O(1) random access.",
    difficulty = "Beginner",
    categoryHint = "Linear DS",
    accentColor = Color(0xFF2563EB)
  ),
  STRINGS(
    title = "Strings",
    shortDescription = "Character sequences with traversal, reversal, and pattern matching.",
    difficulty = "Beginner",
    categoryHint = "Text & Memory",
    accentColor = Color(0xFF0891B2)
  ),
  LINKED_LISTS(
    title = "Linked Lists",
    shortDescription = "Dynamic chain of nodes connected via next pointers.",
    difficulty = "Beginner",
    categoryHint = "Pointer DS",
    accentColor = Color(0xFF7C3AED)
  ),
  STACK(
    title = "Stack",
    shortDescription = "LIFO container supporting push, pop, and top peek operations.",
    difficulty = "Beginner",
    categoryHint = "LIFO Linear",
    accentColor = Color(0xFF4F46E5)
  ),
  QUEUE(
    title = "Queue",
    shortDescription = "FIFO structure with front dequeue and rear enqueue operations.",
    difficulty = "Beginner",
    categoryHint = "FIFO Linear",
    accentColor = Color(0xFF059669)
  ),
  TREES(
    title = "Trees",
    shortDescription = "Hierarchical parent-child nodes with recursive traversals.",
    difficulty = "Intermediate",
    categoryHint = "Hierarchical",
    accentColor = Color(0xFF0D9488)
  ),
  BINARY_SEARCH_TREES(
    title = "Binary Search Trees",
    shortDescription = "Ordered binary trees enabling fast logarithmic lookup.",
    difficulty = "Intermediate",
    categoryHint = "Ordered Tree",
    accentColor = Color(0xFF16A34A)
  ),
  GRAPHS(
    title = "Graphs",
    shortDescription = "Vertices and edges explored via BFS queue and DFS stack.",
    difficulty = "Intermediate",
    categoryHint = "Network DS",
    accentColor = Color(0xFFD97706)
  ),
  HASH_TABLES(
    title = "Hash Tables",
    shortDescription = "Key-to-bucket mapping using hash functions and collision chaining.",
    difficulty = "Intermediate",
    categoryHint = "Lookup DS",
    accentColor = Color(0xFF9333EA)
  ),
  SEARCHING_ALGORITHMS(
    title = "Searching Algorithms",
    shortDescription = "Linear scan vs Binary Search interval halving.",
    difficulty = "Beginner",
    categoryHint = "Algorithms",
    accentColor = Color(0xFF2563EB)
  ),
  SORTING_ALGORITHMS(
    title = "Sorting Algorithms",
    shortDescription = "Bubble, Selection, Insertion, Merge, and Quick Sort step-by-step.",
    difficulty = "Intermediate",
    categoryHint = "Algorithms",
    accentColor = Color(0xFFE11D48)
  ),
  RECURSION(
    title = "Recursion",
    shortDescription = "Self-calling functions with base cases and call-stack unwinding.",
    difficulty = "Intermediate",
    categoryHint = "Problem Solving",
    accentColor = Color(0xFF6366F1)
  ),
  DYNAMIC_PROGRAMMING(
    title = "Dynamic Programming",
    shortDescription = "Overlapping subproblems solved via Memoization and Tabulation.",
    difficulty = "Advanced",
    categoryHint = "Optimization",
    accentColor = Color(0xFFDB2777)
  ),
  TIME_COMPLEXITY(
    title = "Time Complexity",
    shortDescription = "Big-O operation growth across input size N.",
    difficulty = "Beginner",
    categoryHint = "Analysis",
    accentColor = Color(0xFF0284C7)
  ),
  SPACE_COMPLEXITY(
    title = "Space Complexity",
    shortDescription = "Auxiliary array memory and call-stack footprint analysis.",
    difficulty = "Beginner",
    categoryHint = "Analysis",
    accentColor = Color(0xFF0F766E)
  );

  val id: String
    get() = name.lowercase()
}

data class DsaLanguageExample(
  val language: CompilerLanguage,
  val code: String
)

data class DsaTopicContent(
  val id: DsaTopicId,
  val introduction: String,
  val definition: String,
  val features: List<String>,
  val types: List<String>,
  val advantages: List<String>,
  val disadvantages: List<String>,
  val applications: List<String>,
  val workingPrinciple: String,
  val visualDemoCaption: String,
  val algorithmSteps: List<String>,
  val pseudocode: String,
  val timeComplexity: String,
  val spaceComplexity: String,
  val programmingExamples: List<DsaLanguageExample>,
  val relatedPracticeCategory: DsaPracticeCategory? = null
)

enum class DsaPracticeCategory(val label: String) {
  ARRAYS("Arrays"),
  STRINGS("Strings"),
  LINKED_LISTS("Linked Lists"),
  STACK("Stack"),
  QUEUE("Queue"),
  TREES("Trees"),
  GRAPHS("Graphs"),
  SEARCHING_SORTING("Searching & Sorting")
}

enum class DsaDifficulty(val label: String) {
  BEGINNER("Beginner"),
  INTERMEDIATE("Intermediate"),
  ADVANCED("Advanced")
}

data class DsaTestCase(
  val name: String,
  val stdin: String,
  val expectedOutput: String
)

data class DsaPracticeProblem(
  val id: String,
  val number: Int,
  val title: String,
  val category: DsaPracticeCategory,
  val difficulty: DsaDifficulty,
  val description: String,
  val sampleInput: String,
  val expectedOutput: String,
  val testCases: List<DsaTestCase>,
  val starterCodeByLanguage: Map<CompilerLanguage, String>,
  val solutionCodeByLanguage: Map<CompilerLanguage, String>,
  val explanation: String
)

enum class DsaVisSpeed(val label: String, val delayMillis: Long) {
  SLOW("0.5x", 1300L),
  NORMAL("1x", 750L),
  FAST("2x", 350L)
}

data class DsaTreeNodeUi(
  val id: Int,
  val label: String,
  val xFraction: Float,
  val yFraction: Float,
  val parentId: Int? = null
)

data class DsaGraphEdgeUi(
  val from: Int,
  val to: Int
)

/**
 * Unified, immutable snapshot of any step across all 15 DSA visualizers.
 */
data class DsaVisStep(
  val stepTitle: String,
  val explanation: String,
  // Linear / Array / Sort / Search / String / Stack / Queue
  val elements: List<String> = emptyList(),
  val secondaryElements: List<String> = emptyList(),
  val activeIndices: Set<Int> = emptySet(),
  val compareIndices: Set<Int> = emptySet(),
  val sortedOrFoundIndices: Set<Int> = emptySet(),
  val pointerLabels: Map<Int, String> = emptyMap(),
  // Trees / BST / Graphs / Recursion Tree
  val treeNodes: List<DsaTreeNodeUi> = emptyList(),
  val graphEdges: List<DsaGraphEdgeUi> = emptyList(),
  val activeNodeId: Int? = null,
  val visitedNodeIds: Set<Int> = emptySet(),
  val highlightedEdge: Pair<Int, Int>? = null,
  val auxSequenceLabel: String = "",
  val auxSequenceItems: List<String> = emptyList(),
  // Hash table buckets (bucketIndex -> items)
  val hashBuckets: List<List<String>> = emptyList(),
  val activeBucketIndex: Int? = null,
  val hashFormulaText: String = "",
  // Recursion & Space stack frames / DP table
  val callStackFrames: List<String> = emptyList(),
  val dpTableValues: List<String> = emptyList(),
  val dpSourceIndices: Set<Int> = emptySet(),
  // Complexity visualizers
  val complexityN: Int = 16,
  val complexitySeries: Map<String, Int> = emptyMap(),
  val memoryUnitsLabel: String = ""
)

data class DsaVisualizerUiState(
  val topicId: DsaTopicId = DsaTopicId.ARRAYS,
  val modeOptions: List<String> = emptyList(),
  val selectedMode: String = "",
  val customValueInput: String = "42",
  val customTargetInput: String = "23",
  val steps: List<DsaVisStep> = emptyList(),
  val currentStepIndex: Int = 0,
  val isPlaying: Boolean = false,
  val speed: DsaVisSpeed = DsaVisSpeed.NORMAL
) {
  val currentStep: DsaVisStep
    get() = steps.getOrNull(currentStepIndex)
      ?: DsaVisStep(stepTitle = "Ready", explanation = "Press Start or Next Step to inspect.")
}
