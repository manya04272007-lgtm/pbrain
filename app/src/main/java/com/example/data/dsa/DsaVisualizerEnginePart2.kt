package com.example.data.dsa

import com.example.model.DsaGraphEdgeUi
import com.example.model.DsaTopicId
import com.example.model.DsaTreeNodeUi
import com.example.model.DsaVisStep
import kotlin.math.ln
import kotlin.math.roundToInt

object DsaVisualizerEnginePart2 {

  fun modesFor(topicId: DsaTopicId): List<String> = when (topicId) {
    DsaTopicId.SEARCHING_ALGORITHMS -> listOf("Binary Search", "Linear Search")
    DsaTopicId.SORTING_ALGORITHMS -> listOf("Bubble Sort", "Selection Sort", "Insertion Sort", "Merge Sort", "Quick Sort")
    DsaTopicId.RECURSION -> listOf("Factorial Stack", "Fibonacci Tree")
    DsaTopicId.DYNAMIC_PROGRAMMING -> listOf("Tabulation (DP Table)", "Memoization (Cache)", "Overlapping Subproblems")
    DsaTopicId.TIME_COMPLEXITY -> listOf("Compare Growth Curves")
    DsaTopicId.SPACE_COMPLEXITY -> listOf("In-Place O(1) vs Aux O(N)", "Recursion Stack O(N)")
    else -> emptyList()
  }

  fun buildSteps(
    topicId: DsaTopicId,
    mode: String,
    customValue: String,
    customTarget: String
  ): List<DsaVisStep> {
    return when (topicId) {
      DsaTopicId.SEARCHING_ALGORITHMS -> buildSearchSteps(mode, customTarget)
      DsaTopicId.SORTING_ALGORITHMS -> buildSortingSteps(mode)
      DsaTopicId.RECURSION -> buildRecursionSteps(mode)
      DsaTopicId.DYNAMIC_PROGRAMMING -> buildDpSteps(mode)
      DsaTopicId.TIME_COMPLEXITY -> buildTimeComplexitySteps(customValue)
      DsaTopicId.SPACE_COMPLEXITY -> buildSpaceComplexitySteps(mode, customValue)
      else -> emptyList()
    }
  }

  private fun buildSearchSteps(mode: String, customTarget: String): List<DsaVisStep> {
    val sorted = listOf(4, 9, 15, 23, 31, 42, 56, 68)
    val elems = sorted.map { it.toString() }
    val target = customTarget.trim().toIntOrNull() ?: 23

    if (mode == "Linear Search") {
      val steps = mutableListOf<DsaVisStep>()
      for (i in sorted.indices) {
        if (sorted[i] == target) {
          steps += DsaVisStep(
            stepTitle = "Match Found at Index $i",
            explanation = "Linear Search checked index $i: ${sorted[i]} == $target after ${i + 1} comparison(s).",
            elements = elems,
            sortedOrFoundIndices = setOf(i),
            pointerLabels = mapOf(i to "FOUND")
          )
          return steps
        }
        steps += DsaVisStep(
          stepTitle = "Check Index $i (${sorted[i]})",
          explanation = "${sorted[i]} != $target. Move forward sequentially to index ${i + 1}.",
          elements = elems,
          compareIndices = setOf(i),
          pointerLabels = mapOf(i to "i=$i")
        )
      }
      steps += DsaVisStep(
        stepTitle = "$target Not Found",
        explanation = "Scanned all ${sorted.size} elements sequentially in O(N) time.",
        elements = elems
      )
      return steps
    }

    val steps = mutableListOf(
      DsaVisStep(
        stepTitle = "Binary Search Setup (Target = $target)",
        explanation = "Array is sorted. Initialize low=0, high=${sorted.lastIndex}. Each comparison cuts search space in HALF.",
        elements = elems,
        pointerLabels = mapOf(0 to "L", sorted.lastIndex to "H")
      )
    )
    var low = 0
    var high = sorted.lastIndex
    while (low <= high) {
      val mid = (low + high) / 2
      val v = sorted[mid]
      val pointers = mutableMapOf<Int, String>().apply {
        put(low, "L")
        put(high, "H")
        put(mid, "M")
      }
      if (v == target) {
        steps += DsaVisStep(
          stepTitle = "Found $target at mid=$mid!",
          explanation = "arr[$mid] == $target! Binary Search succeeded in O(log N) steps.",
          elements = elems,
          sortedOrFoundIndices = setOf(mid),
          pointerLabels = mapOf(mid to "FOUND")
        )
        return steps
      } else if (v < target) {
        steps += DsaVisStep(
          stepTitle = "mid=$mid (val=$v < $target)",
          explanation = "Since $v < $target, discard left half [0..$mid] and set low = ${mid + 1}.",
          elements = elems,
          compareIndices = setOf(mid),
          activeIndices = (low..high).toSet(),
          pointerLabels = pointers
        )
        low = mid + 1
      } else {
        steps += DsaVisStep(
          stepTitle = "mid=$mid (val=$v > $target)",
          explanation = "Since $v > $target, discard right half [$mid..$high] and set high = ${mid - 1}.",
          elements = elems,
          compareIndices = setOf(mid),
          activeIndices = (low..high).toSet(),
          pointerLabels = pointers
        )
        high = mid - 1
      }
    }
    steps += DsaVisStep(
      stepTitle = "Search Space Exhausted ($target Not Found)",
      explanation = "low > high, confirming $target is absent in O(log N) comparisons.",
      elements = elems
    )
    return steps
  }

  private fun buildSortingSteps(mode: String): List<DsaVisStep> {
    val arr = intArrayOf(38, 14, 52, 9, 27, 45)
    val steps = mutableListOf(
      DsaVisStep(
        stepTitle = "$mode — Initial Unsorted Array",
        explanation = "Input array: [${arr.joinToString(", ")}]. Press Next or Start to animate every comparison and swap.",
        elements = arr.map { it.toString() }
      )
    )

    when (mode) {
      "Selection Sort" -> {
        val a = arr.copyOf()
        val sorted = mutableSetOf<Int>()
        for (i in 0 until a.size - 1) {
          var minIdx = i
          for (j in i + 1 until a.size) {
            steps += DsaVisStep(
              stepTitle = "Scan for Minimum in [$i..${a.lastIndex}]",
              explanation = "Comparing candidate a[$j]=${a[j]} against current min a[$minIdx]=${a[minIdx]}.",
              elements = a.map { it.toString() },
              compareIndices = setOf(minIdx, j),
              sortedOrFoundIndices = sorted.toSet(),
              pointerLabels = mapOf(minIdx to "MIN", j to "j")
            )
            if (a[j] < a[minIdx]) minIdx = j
          }
          if (minIdx != i) {
            val tmp = a[i]
            a[i] = a[minIdx]
            a[minIdx] = tmp
          }
          sorted += i
          steps += DsaVisStep(
            stepTitle = "Lock Minimum ${a[i]} at Index $i",
            explanation = "Placed ${a[i]} into its permanent sorted slot $i.",
            elements = a.map { it.toString() },
            sortedOrFoundIndices = sorted.toSet()
          )
        }
        sorted += a.lastIndex
        steps += DsaVisStep(
          stepTitle = "Selection Sort Complete",
          explanation = "Sorted array: [${a.joinToString(", ")}] in O(N^2) time and O(1) space.",
          elements = a.map { it.toString() },
          sortedOrFoundIndices = sorted.toSet()
        )
      }
      "Insertion Sort" -> {
        val a = arr.copyOf()
        for (i in 1 until a.size) {
          val key = a[i]
          var j = i - 1
          steps += DsaVisStep(
            stepTitle = "Pick Key = $key (Index $i)",
            explanation = "Insert key $key into already-sorted prefix [0..${i - 1}].",
            elements = a.map { it.toString() },
            activeIndices = setOf(i),
            sortedOrFoundIndices = (0 until i).toSet(),
            pointerLabels = mapOf(i to "KEY")
          )
          while (j >= 0 && a[j] > key) {
            a[j + 1] = a[j]
            a[j] = key
            steps += DsaVisStep(
              stepTitle = "Shift ${a[j + 1]} Right",
              explanation = "${a[j + 1]} > $key, so shift ${a[j + 1]} right by one position.",
              elements = a.map { it.toString() },
              compareIndices = setOf(j, j + 1),
              pointerLabels = mapOf(j to "KEY")
            )
            j--
          }
        }
        steps += DsaVisStep(
          stepTitle = "Insertion Sort Complete",
          explanation = "All elements inserted in sorted order: [${a.joinToString(", ")}].",
          elements = arr.sortedArray().map { it.toString() },
          sortedOrFoundIndices = a.indices.toSet()
        )
      }
      "Merge Sort" -> {
        val a = arr.copyOf()
        fun mergeSort(l: Int, r: Int) {
          if (l >= r) return
          val m = (l + r) / 2
          steps += DsaVisStep(
            stepTitle = "Divide [$l..$r] at mid=$m",
            explanation = "Split subarray [${a.slice(l..r).joinToString(", ")}] into left [$l..$m] and right [${m + 1}..$r].",
            elements = a.map { it.toString() },
            activeIndices = (l..r).toSet(),
            pointerLabels = mapOf(l to "L", m to "M", r to "R")
          )
          mergeSort(l, m)
          mergeSort(m + 1, r)
          val merged = mutableListOf<Int>()
          var i = l
          var j = m + 1
          while (i <= m && j <= r) {
            if (a[i] <= a[j]) merged += a[i++] else merged += a[j++]
          }
          while (i <= m) merged += a[i++]
          while (j <= r) merged += a[j++]
          merged.forEachIndexed { offset, value -> a[l + offset] = value }
          steps += DsaVisStep(
            stepTitle = "Merged Sorted Segment [$l..$r]",
            explanation = "Merged result: [${merged.joinToString(", ")}] written back into positions $l..$r.",
            elements = a.map { it.toString() },
            sortedOrFoundIndices = (l..r).toSet()
          )
        }
        mergeSort(0, a.lastIndex)
      }
      "Quick Sort" -> {
        val a = arr.copyOf()
        val fixed = mutableSetOf<Int>()
        fun quickSort(l: Int, r: Int) {
          if (l >= r) {
            if (l in a.indices) fixed += l
            return
          }
          val pivot = a[r]
          steps += DsaVisStep(
            stepTitle = "Choose Pivot = $pivot (Index $r)",
            explanation = "Partition subarray [$l..$r] so elements <= $pivot sit on the left and > $pivot sit on the right.",
            elements = a.map { it.toString() },
            activeIndices = setOf(r),
            sortedOrFoundIndices = fixed.toSet(),
            pointerLabels = mapOf(r to "PIVOT")
          )
          var i = l - 1
          for (j in l until r) {
            if (a[j] <= pivot) {
              i++
              val tmp = a[i]; a[i] = a[j]; a[j] = tmp
            }
          }
          val tmp = a[i + 1]; a[i + 1] = a[r]; a[r] = tmp
          val p = i + 1
          fixed += p
          steps += DsaVisStep(
            stepTitle = "Pivot $pivot Placed at Index $p",
            explanation = "Pivot $pivot is now in its final position $p! Recursively sort left [$l..${p - 1}] and right [${p + 1}..$r].",
            elements = a.map { it.toString() },
            sortedOrFoundIndices = fixed.toSet(),
            pointerLabels = mapOf(p to "FIXED")
          )
          quickSort(l, p - 1)
          quickSort(p + 1, r)
        }
        quickSort(0, a.lastIndex)
        steps += DsaVisStep(
          stepTitle = "Quick Sort Complete",
          explanation = "Sorted array: [${a.joinToString(", ")}] in O(N log N) average time.",
          elements = a.map { it.toString() },
          sortedOrFoundIndices = a.indices.toSet()
        )
      }
      else -> { // Bubble Sort
        val a = arr.copyOf()
        val locked = mutableSetOf<Int>()
        for (pass in 0 until a.size - 1) {
          var swapped = false
          for (j in 0 until a.size - 1 - pass) {
            val needSwap = a[j] > a[j + 1]
            steps += DsaVisStep(
              stepTitle = "Compare ${a[j]} and ${a[j + 1]}",
              explanation = if (needSwap) {
                "${a[j]} > ${a[j + 1]} -> swap them so larger value bubbles right."
              } else {
                "${a[j]} <= ${a[j + 1]} -> already in order, no swap."
              },
              elements = a.map { it.toString() },
              compareIndices = setOf(j, j + 1),
              sortedOrFoundIndices = locked.toSet()
            )
            if (needSwap) {
              val tmp = a[j]; a[j] = a[j + 1]; a[j + 1] = tmp
              swapped = true
            }
          }
          locked += (a.size - 1 - pass)
          if (!swapped) break
        }
        steps += DsaVisStep(
          stepTitle = "Bubble Sort Complete",
          explanation = "Sorted result: [${a.joinToString(", ")}].",
          elements = a.map { it.toString() },
          sortedOrFoundIndices = a.indices.toSet()
        )
      }
    }
    return steps
  }

  private fun buildRecursionSteps(mode: String): List<DsaVisStep> {
    if (mode == "Fibonacci Tree") {
      val tree = listOf(
        DsaTreeNodeUi(1, "f(4)", 0.50f, 0.14f, null),
        DsaTreeNodeUi(2, "f(3)", 0.28f, 0.45f, 1),
        DsaTreeNodeUi(3, "f(2)", 0.72f, 0.45f, 1),
        DsaTreeNodeUi(4, "f(2)", 0.16f, 0.78f, 2),
        DsaTreeNodeUi(5, "f(1)=1", 0.39f, 0.78f, 2),
        DsaTreeNodeUi(6, "f(1)=1", 0.62f, 0.78f, 3),
        DsaTreeNodeUi(7, "f(0)=0", 0.85f, 0.78f, 3)
      )
      return listOf(
        DsaVisStep(
          stepTitle = "Call fib(4) — Push Stack Frame",
          explanation = "fib(4) is not a base case (n > 1), so it spawns recursive calls fib(3) + fib(2).",
          treeNodes = tree,
          activeNodeId = 1,
          callStackFrames = listOf("fib(4) -> waiting fib(3)+fib(2)")
        ),
        DsaVisStep(
          stepTitle = "Recurse Left into fib(3)",
          explanation = "Stack grows downward as fib(3) calls fib(2) -> fib(1) + fib(0).",
          treeNodes = tree,
          activeNodeId = 2,
          visitedNodeIds = setOf(1),
          callStackFrames = listOf("fib(4)", "fib(3) -> waiting fib(2)+fib(1)")
        ),
        DsaVisStep(
          stepTitle = "Hit Base Case fib(1) = 1 & Unwind",
          explanation = "Base condition n <= 1 stops infinite recursion! fib(2)=1+0=1, fib(3)=1+1=2, returning upward.",
          treeNodes = tree,
          activeNodeId = 5,
          visitedNodeIds = setOf(1, 2, 4),
          callStackFrames = listOf("fib(4)", "fib(3) -> returning 2")
        ),
        DsaVisStep(
          stepTitle = "Evaluate Right Subtree & Return fib(4) = 3",
          explanation = "Notice fib(2) was recomputed twice! Final sum returns fib(3)+fib(2) = 2 + 1 = 3.",
          treeNodes = tree,
          activeNodeId = 1,
          visitedNodeIds = setOf(1, 2, 3, 4, 5, 6, 7),
          callStackFrames = listOf("fib(4) -> RETURN 3 (Stack empty)")
        )
      )
    }

    return listOf(
      DsaVisStep(
        stepTitle = "Call fact(4)",
        explanation = "Push fact(4): needs 4 * fact(3) before it can return.",
        callStackFrames = listOf("fact(4) = 4 * fact(3)")
      ),
      DsaVisStep(
        stepTitle = "Call fact(3) -> fact(2)",
        explanation = "Each recursive call adds a new stack frame storing its local variable `n`.",
        callStackFrames = listOf("fact(4) = 4 * ?", "fact(3) = 3 * ?", "fact(2) = 2 * fact(1)")
      ),
      DsaVisStep(
        stepTitle = "Base Case Reached: fact(1) == 1",
        explanation = "Base condition `if (n <= 1) return 1` stops deeper calls. Unwinding begins!",
        callStackFrames = listOf("fact(4)", "fact(3)", "fact(2)", "BASE: fact(1) returns 1")
      ),
      DsaVisStep(
        stepTitle = "Unwind Stack: fact(2)=2, fact(3)=6",
        explanation = "Frames pop cleanly from Top to Bottom multiplying returned values: 2*1=2, 3*2=6.",
        callStackFrames = listOf("fact(4) = 4 * 6", "fact(3) returns 6")
      ),
      DsaVisStep(
        stepTitle = "Final Return: fact(4) = 24",
        explanation = "Top frame completes 4 * 6 = 24 and call stack is empty.",
        callStackFrames = listOf("RETURN 24 (Done)")
      )
    )
  }

  private fun buildDpSteps(mode: String): List<DsaVisStep> {
    if (mode == "Overlapping Subproblems") {
      val tree = listOf(
        DsaTreeNodeUi(1, "fib(4)", 0.50f, 0.14f, null),
        DsaTreeNodeUi(2, "fib(3)", 0.28f, 0.45f, 1),
        DsaTreeNodeUi(3, "fib(2)*", 0.72f, 0.45f, 1),
        DsaTreeNodeUi(4, "fib(2)*", 0.16f, 0.78f, 2),
        DsaTreeNodeUi(5, "fib(1)", 0.39f, 0.78f, 2),
        DsaTreeNodeUi(6, "fib(1)", 0.62f, 0.78f, 3),
        DsaTreeNodeUi(7, "fib(0)", 0.85f, 0.78f, 3)
      )
      return listOf(
        DsaVisStep(
          stepTitle = "Why Naive Recursion Is Slow O(2^N)",
          explanation = "Without DP, fib(2)* and fib(1) appear in multiple branches and get recalculated from scratch.",
          treeNodes = tree,
          activeNodeId = 4,
          visitedNodeIds = setOf(3, 4),
          auxSequenceLabel = "Repeated Subproblems",
          auxSequenceItems = listOf("fib(2) computed 2x", "fib(1) computed 3x")
        ),
        DsaVisStep(
          stepTitle = "DP Idea: Store Once, Reuse Forever",
          explanation = "Save fib(2)=1 on first computation so every duplicate call resolves in O(1) time!",
          treeNodes = tree,
          activeNodeId = 3,
          visitedNodeIds = setOf(1, 2, 3, 4, 5, 6, 7),
          auxSequenceLabel = "With DP",
          auxSequenceItems = listOf("Time drops O(2^N) -> O(N)!")
        )
      )
    }

    if (mode == "Memoization (Cache)") {
      return listOf(
        DsaVisStep(
          stepTitle = "Top-Down Memoization: dp = [?, ?, ?, ?, ?]",
          explanation = "Initialize cache array with empty slots for n = 0..4.",
          dpTableValues = listOf("?", "?", "?", "?", "?")
        ),
        DsaVisStep(
          stepTitle = "Compute Base & Cache dp[0]=0, dp[1]=1, dp[2]=1",
          explanation = "Left recursion fills dp[0], dp[1], and stores dp[2] = 0 + 1 = 1.",
          dpTableValues = listOf("0", "1", "1", "?", "?"),
          dpSourceIndices = setOf(0, 1),
          activeIndices = setOf(2)
        ),
        DsaVisStep(
          stepTitle = "Fill dp[3] = 2 & Cache HIT on dp[2]!",
          explanation = "When fib(4) asks for fib(2), it gets cache HIT dp[2]=1 immediately without recursing!",
          dpTableValues = listOf("0", "1", "1", "2", "3"),
          dpSourceIndices = setOf(2, 3),
          sortedOrFoundIndices = setOf(0, 1, 2, 3, 4)
        )
      )
    }

    // Tabulation bottom-up
    val steps = mutableListOf(
      DsaVisStep(
        stepTitle = "Bottom-Up Tabulation Base Cases",
        explanation = "Initialize dp[0] = 0 and dp[1] = 1 in a 1D table of size 6.",
        dpTableValues = listOf("0", "1", "_", "_", "_", "_"),
        sortedOrFoundIndices = setOf(0, 1)
      )
    )
    val fib = intArrayOf(0, 1, 1, 2, 3, 5)
    for (i in 2..5) {
      val table = (0..5).map { idx -> if (idx <= i) fib[idx].toString() else "_" }
      steps += DsaVisStep(
        stepTitle = "dp[$i] = dp[${i - 1}] + dp[${i - 2}] = ${fib[i]}",
        explanation = "Reusing previously solved cells dp[${i - 1}]=${fib[i - 1]} and dp[${i - 2}]=${fib[i - 2]} -> ${fib[i]}.",
        dpTableValues = table,
        activeIndices = setOf(i),
        dpSourceIndices = setOf(i - 1, i - 2),
        sortedOrFoundIndices = (0 until i).toSet()
      )
    }
    return steps
  }

  private fun buildTimeComplexitySteps(customValue: String): List<DsaVisStep> {
    val maxN = customValue.trim().toIntOrNull()?.coerceIn(8, 64) ?: 16
    val checkpoints = listOf(4, 8, maxN, (maxN * 2).coerceAtMost(64)).distinct()
    return checkpoints.map { n ->
      val logN = (ln(n.toDouble()) / ln(2.0)).roundToInt().coerceAtLeast(1)
      DsaVisStep(
        stepTitle = "Operation Count at Input Size N = $n",
        explanation = "At N=$n: O(1)=1 ops, O(log N)=$logN ops, O(N)=$n ops, O(N log N)=${n * logN} ops, O(N^2)=${n * n} ops.",
        complexityN = n,
        complexitySeries = linkedMapOf(
          "O(1)" to 1,
          "O(log N)" to logN,
          "O(N)" to n,
          "O(N log N)" to (n * logN),
          "O(N^2)" to (n * n)
        )
      )
    }
  }

  private fun buildSpaceComplexitySteps(mode: String, customValue: String): List<DsaVisStep> {
    val n = customValue.trim().toIntOrNull()?.coerceIn(4, 10) ?: 5
    return if (mode.contains("Recursion")) {
      listOf(
        DsaVisStep(
          stepTitle = "Depth 1 -> 1 Stack Frame",
          explanation = "Recursive function depth 1 uses 1 frame on the call stack.",
          complexityN = n,
          callStackFrames = listOf("frame(n=$n)"),
          memoryUnitsLabel = "1 stack frame allocated"
        ),
        DsaVisStep(
          stepTitle = "Depth $n -> O(N) Call Stack Footprint",
          explanation = "Even without extra arrays, $n active recursive calls hold $n stack frames -> O(N) space!",
          complexityN = n,
          callStackFrames = (n downTo 1).map { "frame(n=$it)" },
          memoryUnitsLabel = "$n stack frames active simultaneously"
        ),
        DsaVisStep(
          stepTitle = "Tail / Iterative Loop -> O(1) Space",
          explanation = "Rewriting the recursion as an iterative loop uses just 1 constant variable -> O(1) space.",
          complexityN = n,
          callStackFrames = listOf("loop_acc (constant 1 slot)"),
          memoryUnitsLabel = "1 variable regardless of N"
        )
      )
    } else {
      val inputElems = (1..n).map { (it * 10).toString() }
      listOf(
        DsaVisStep(
          stepTitle = "O(1) In-Place Memory",
          explanation = "In-place swap uses 1 fixed `temp` slot, while input array size stays $n.",
          elements = inputElems,
          secondaryElements = listOf("temp"),
          complexityN = n,
          memoryUnitsLabel = "Aux memory = 1 unit (Constant)"
        ),
        DsaVisStep(
          stepTitle = "O(N) Auxiliary Array Copy",
          explanation = "Allocating a helper copy (like Merge Sort buffer) duplicates all $n slots -> O(N) extra space.",
          elements = inputElems,
          secondaryElements = inputElems,
          sortedOrFoundIndices = inputElems.indices.toSet(),
          complexityN = n,
          memoryUnitsLabel = "Aux memory = $n units (Linear in N)"
        )
      )
    }
  }
}
