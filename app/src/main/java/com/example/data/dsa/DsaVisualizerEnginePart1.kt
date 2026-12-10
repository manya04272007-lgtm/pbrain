package com.example.data.dsa

import com.example.model.DsaGraphEdgeUi
import com.example.model.DsaTopicId
import com.example.model.DsaTreeNodeUi
import com.example.model.DsaVisStep

object DsaVisualizerEnginePart1 {

  fun modesFor(topicId: DsaTopicId): List<String> = when (topicId) {
    DsaTopicId.ARRAYS -> listOf("Insert", "Delete", "Search")
    DsaTopicId.STRINGS -> listOf("Traverse", "Reverse", "Compare")
    DsaTopicId.LINKED_LISTS -> listOf("Traverse", "Insert", "Delete")
    DsaTopicId.STACK -> listOf("Push & Pop Demo")
    DsaTopicId.QUEUE -> listOf("Enqueue & Dequeue Demo")
    DsaTopicId.TREES -> listOf("Preorder", "Inorder", "Postorder")
    DsaTopicId.BINARY_SEARCH_TREES -> listOf("Search BST", "Insert Node", "Delete Node")
    DsaTopicId.GRAPHS -> listOf("BFS (Queue)", "DFS (Stack)")
    DsaTopicId.HASH_TABLES -> listOf("Insert & Collisions", "Search Key")
    else -> emptyList()
  }

  fun buildSteps(
    topicId: DsaTopicId,
    mode: String,
    customValue: String,
    customTarget: String
  ): List<DsaVisStep> {
    return when (topicId) {
      DsaTopicId.ARRAYS -> buildArraySteps(mode, customValue, customTarget)
      DsaTopicId.STRINGS -> buildStringSteps(mode, customValue)
      DsaTopicId.LINKED_LISTS -> buildLinkedListSteps(mode, customValue)
      DsaTopicId.STACK -> buildStackSteps(customValue)
      DsaTopicId.QUEUE -> buildQueueSteps(customValue)
      DsaTopicId.TREES -> buildTreeSteps(mode)
      DsaTopicId.BINARY_SEARCH_TREES -> buildBstSteps(mode, customTarget, customValue)
      DsaTopicId.GRAPHS -> buildGraphSteps(mode)
      DsaTopicId.HASH_TABLES -> buildHashTableSteps(mode, customTarget)
      else -> DsaVisualizerEnginePart2.buildSteps(topicId, mode, customValue, customTarget)
    }
  }

  private fun buildArraySteps(mode: String, customValue: String, customTarget: String): List<DsaVisStep> {
    val insertVal = customValue.trim().toIntOrNull()?.toString() ?: "42"
    val targetVal = customTarget.trim().toIntOrNull()?.toString() ?: "23"
    val base = listOf("10", "17", "23", "35", "48")

    return when (mode) {
      "Delete" -> listOf(
        DsaVisStep(
          stepTitle = "Initial Contiguous Array",
          explanation = "Array holds 5 elements in indices 0..4. We want to delete index 2 (value ${base[2]}).",
          elements = base,
          activeIndices = setOf(2),
          pointerLabels = mapOf(2 to "DEL")
        ),
        DsaVisStep(
          stepTitle = "Remove Element at Index 2",
          explanation = "Value ${base[2]} is removed. A temporary gap exists at index 2 until elements shift left.",
          elements = listOf("10", "17", "_", "35", "48"),
          compareIndices = setOf(2),
          pointerLabels = mapOf(2 to "GAP")
        ),
        DsaVisStep(
          stepTitle = "Shift Index 3 -> Index 2",
          explanation = "Elements after the deleted index shift left by 1 position: arr[2] = arr[3] (35).",
          elements = listOf("10", "17", "35", "_", "48"),
          activeIndices = setOf(2),
          compareIndices = setOf(3),
          pointerLabels = mapOf(2 to "SHIFT")
        ),
        DsaVisStep(
          stepTitle = "Shift Index 4 -> Index 3",
          explanation = "Continue shifting left: arr[3] = arr[4] (48). Logical size reduces from 5 to 4 in O(N) time.",
          elements = listOf("10", "17", "35", "48"),
          sortedOrFoundIndices = setOf(2, 3)
        )
      )
      "Search" -> {
        val steps = mutableListOf(
          DsaVisStep(
            stepTitle = "Start Linear Scan",
            explanation = "Searching sequentially for target $targetVal starting from index 0.",
            elements = base,
            pointerLabels = mapOf(0 to "i=0")
          )
        )
        var found = false
        for (i in base.indices) {
          if (base[i] == targetVal) {
            steps += DsaVisStep(
              stepTitle = "Target Found at Index $i",
              explanation = "Match! arr[$i] == $targetVal. Returned index $i after ${i + 1} comparison(s).",
              elements = base,
              sortedOrFoundIndices = setOf(i),
              pointerLabels = mapOf(i to "FOUND")
            )
            found = true
            break
          } else {
            steps += DsaVisStep(
              stepTitle = "Compare Index $i (${base[i]} != $targetVal)",
              explanation = "arr[$i] is ${base[i]}, which does not match $targetVal. Advance pointer i -> ${i + 1}.",
              elements = base,
              compareIndices = setOf(i),
              pointerLabels = mapOf(i to "i=$i")
            )
          }
        }
        if (!found) {
          steps += DsaVisStep(
            stepTitle = "Search Complete — Not Found",
            explanation = "Checked all ${base.size} elements; $targetVal is not in the array (returns -1).",
            elements = base
          )
        }
        steps
      }
      else -> listOf( // Insert
        DsaVisStep(
          stepTitle = "Initial Array (Size 5)",
          explanation = "We want to insert $insertVal at index 2. Elements at indices 2..4 must shift right first.",
          elements = base,
          pointerLabels = mapOf(2 to "POS")
        ),
        DsaVisStep(
          stepTitle = "Allocate Slot & Shift Index 4 -> 5",
          explanation = "Expand capacity and shift 48 from index 4 to index 5.",
          elements = listOf("10", "17", "23", "35", "_", "48"),
          compareIndices = setOf(4, 5),
          pointerLabels = mapOf(5 to "48->5")
        ),
        DsaVisStep(
          stepTitle = "Shift Remaining Tail Right",
          explanation = "Shift 35 -> index 4 and 23 -> index 3 to open index 2.",
          elements = listOf("10", "17", "_", "23", "35", "48"),
          compareIndices = setOf(2, 3, 4),
          pointerLabels = mapOf(2 to "OPEN")
        ),
        DsaVisStep(
          stepTitle = "Write $insertVal at Index 2",
          explanation = "Insertion complete! arr[2] = $insertVal in O(1) write after O(N) shifting.",
          elements = listOf("10", "17", insertVal, "23", "35", "48"),
          sortedOrFoundIndices = setOf(2),
          pointerLabels = mapOf(2 to "NEW")
        )
      )
    }
  }

  private fun buildStringSteps(mode: String, customValue: String): List<DsaVisStep> {
    val word = customValue.trim().takeIf { it.length in 2..9 && it.any { c -> c.isLetterOrDigit() } }
      ?: "PBRAIN"
    val chars = word.map { it.toString() }

    return when (mode) {
      "Reverse" -> {
        val mutable = chars.toMutableList()
        val steps = mutableListOf(
          DsaVisStep(
            stepTitle = "Two-Pointer String Reversal",
            explanation = "Place left pointer L=0 and right pointer R=${mutable.lastIndex}. Swap inward until L >= R.",
            elements = mutable.toList(),
            pointerLabels = mapOf(0 to "L", mutable.lastIndex to "R")
          )
        )
        var l = 0
        var r = mutable.lastIndex
        while (l < r) {
          val a = mutable[l]
          val b = mutable[r]
          steps += DsaVisStep(
            stepTitle = "Compare Indices $l & $r",
            explanation = "About to swap '$a' (index $l) with '$b' (index $r).",
            elements = mutable.toList(),
            compareIndices = setOf(l, r),
            pointerLabels = mapOf(l to "L", r to "R")
          )
          mutable[l] = b
          mutable[r] = a
          steps += DsaVisStep(
            stepTitle = "Swapped '$a' <-> '$b'",
            explanation = "Indices $l and $r are now in reversed order. Move L -> ${l + 1}, R -> ${r - 1}.",
            elements = mutable.toList(),
            sortedOrFoundIndices = setOf(l, r),
            pointerLabels = mapOf(l to "L", r to "R")
          )
          l++
          r--
        }
        steps += DsaVisStep(
          stepTitle = "Reversal Complete: \"${mutable.joinToString("")}\"",
          explanation = "All character pairs swapped in O(N) time and O(1) extra space (on mutable char buffer).",
          elements = mutable.toList(),
          sortedOrFoundIndices = mutable.indices.toSet()
        )
        steps
      }
      "Compare" -> {
        val targetWord = "PBRXIN".take(chars.size).padEnd(chars.size, 'A')
        val second = targetWord.map { it.toString() }
        val steps = mutableListOf(
          DsaVisStep(
            stepTitle = "Lexicographical String Comparison",
            explanation = "Comparing \"${chars.joinToString("")}\" against \"${second.joinToString("")}\" character by character.",
            elements = chars,
            secondaryElements = second,
            pointerLabels = mapOf(0 to "i=0")
          )
        )
        for (i in chars.indices) {
          val equal = chars[i] == second[i]
          steps += DsaVisStep(
            stepTitle = if (equal) "Index $i Match ('${chars[i]}' == '${second[i]}')" else "Mismatch at Index $i ('${chars[i]}' != '${second[i]}')",
            explanation = if (equal) {
              "Characters match at index $i; advance to index ${i + 1}."
            } else {
              "First difference found at index $i! Comparison stops early in O(k) time."
            },
            elements = chars,
            secondaryElements = second,
            sortedOrFoundIndices = if (equal) (0..i).toSet() else (0 until i).toSet(),
            activeIndices = if (equal) emptySet() else setOf(i),
            pointerLabels = mapOf(i to if (equal) "OK" else "DIFF")
          )
          if (!equal) break
        }
        steps
      }
      else -> { // Traverse
        val steps = mutableListOf(
          DsaVisStep(
            stepTitle = "String Character Buffer",
            explanation = "Strings store ${chars.size} characters indexed 0..${chars.lastIndex}. Traversal visits each index sequentially.",
            elements = chars
          )
        )
        for (i in chars.indices) {
          steps += DsaVisStep(
            stepTitle = "Visit s[$i] = '${chars[i]}'",
            explanation = "Read character '${chars[i]}' (ASCII ${chars[i].first().code}) at index $i.",
            elements = chars,
            activeIndices = setOf(i),
            sortedOrFoundIndices = (0 until i).toSet(),
            pointerLabels = mapOf(i to "i=$i")
          )
        }
        steps
      }
    }
  }

  private fun buildLinkedListSteps(mode: String, customValue: String): List<DsaVisStep> {
    val insertVal = customValue.trim().toIntOrNull()?.toString() ?: "25"
    val base = listOf("10", "20", "30", "40")

    return when (mode) {
      "Insert" -> listOf(
        DsaVisStep(
          stepTitle = "Initial Singly Linked List",
          explanation = "HEAD points to 10 -> 20 -> 30 -> 40 -> NULL. Let's insert $insertVal after node 20.",
          elements = base,
          pointerLabels = mapOf(0 to "HEAD")
        ),
        DsaVisStep(
          stepTitle = "Traverse to Predecessor (Node 20)",
          explanation = "Walk pointers from HEAD until current node holds 20 (position 1).",
          elements = base,
          activeIndices = setOf(1),
          sortedOrFoundIndices = setOf(0),
          pointerLabels = mapOf(0 to "HEAD", 1 to "PREV")
        ),
        DsaVisStep(
          stepTitle = "Create New Node [$insertVal | next] & Rewire",
          explanation = "Set newNode.next = prev.next (30), then set prev.next = newNode ($insertVal). No array shifting needed!",
          elements = listOf("10", "20", insertVal, "30", "40"),
          activeIndices = setOf(2),
          sortedOrFoundIndices = setOf(0, 1),
          pointerLabels = mapOf(0 to "HEAD", 2 to "NEW")
        )
      )
      "Delete" -> listOf(
        DsaVisStep(
          stepTitle = "Locate Target Node (20) to Delete",
          explanation = "Traverse from HEAD keeping `prev` at node 10 and `target` at node 20.",
          elements = base,
          compareIndices = setOf(0),
          activeIndices = setOf(1),
          pointerLabels = mapOf(0 to "PREV", 1 to "DEL")
        ),
        DsaVisStep(
          stepTitle = "Bypass Deleted Node: prev.next = target.next",
          explanation = "Node 10 now points directly to Node 30. Node 20 is unlinked and freed.",
          elements = listOf("10", "30", "40"),
          sortedOrFoundIndices = setOf(0, 1),
          pointerLabels = mapOf(0 to "HEAD", 1 to "NEXT")
        )
      )
      else -> {
        val steps = mutableListOf(
          DsaVisStep(
            stepTitle = "Start Linked List Traversal at HEAD",
            explanation = "Every node stores `[data | next]`. Start pointer `curr = HEAD`.",
            elements = base,
            pointerLabels = mapOf(0 to "HEAD")
          )
        )
        for (i in base.indices) {
          steps += DsaVisStep(
            stepTitle = "Read Node ${base[i]} & Follow `.next`",
            explanation = if (i < base.lastIndex) {
              "Visited ${base[i]}. Follow `curr = curr.next` to node ${base[i + 1]}."
            } else {
              "Visited tail node ${base[i]}. Its `.next` pointer is NULL — traversal ends."
            },
            elements = base,
            activeIndices = setOf(i),
            sortedOrFoundIndices = (0 until i).toSet(),
            pointerLabels = mapOf(i to "CURR")
          )
        }
        steps
      }
    }
  }

  private fun buildStackSteps(customValue: String): List<DsaVisStep> {
    val pushVal = customValue.trim().toIntOrNull()?.toString() ?: "40"
    return listOf(
      DsaVisStep(
        stepTitle = "Initial Stack [10, 20, 30]",
        explanation = "LIFO (Last In, First Out): items enter and leave ONLY from TOP. Currently TOP = 30.",
        elements = listOf("10", "20", "30"),
        activeIndices = setOf(2),
        pointerLabels = mapOf(2 to "TOP")
      ),
      DsaVisStep(
        stepTitle = "Push($pushVal)",
        explanation = "Increment TOP and place $pushVal on top of the stack in O(1) time.",
        elements = listOf("10", "20", "30", pushVal),
        sortedOrFoundIndices = setOf(3),
        pointerLabels = mapOf(3 to "TOP (NEW)")
      ),
      DsaVisStep(
        stepTitle = "Peek() == $pushVal",
        explanation = "Inspecting TOP returns the most recently pushed value ($pushVal) without removing it.",
        elements = listOf("10", "20", "30", pushVal),
        activeIndices = setOf(3),
        pointerLabels = mapOf(3 to "PEEK")
      ),
      DsaVisStep(
        stepTitle = "Pop() -> Removes $pushVal (LIFO)",
        explanation = "Because $pushVal was pushed LAST, it is removed FIRST. TOP returns to 30.",
        elements = listOf("10", "20", "30"),
        activeIndices = setOf(2),
        pointerLabels = mapOf(2 to "TOP")
      ),
      DsaVisStep(
        stepTitle = "Pop() -> Removes 30",
        explanation = "Next Pop removes 30. Stack now contains [10, 20] with TOP = 20.",
        elements = listOf("10", "20"),
        activeIndices = setOf(1),
        pointerLabels = mapOf(1 to "TOP")
      )
    )
  }

  private fun buildQueueSteps(customValue: String): List<DsaVisStep> {
    val enqueueVal = customValue.trim().toIntOrNull()?.toString() ?: "40"
    return listOf(
      DsaVisStep(
        stepTitle = "Initial Queue [10, 20, 30]",
        explanation = "FIFO (First In, First Out): elements join at REAR and leave from FRONT.",
        elements = listOf("10", "20", "30"),
        activeIndices = setOf(0, 2),
        pointerLabels = mapOf(0 to "FRONT", 2 to "REAR")
      ),
      DsaVisStep(
        stepTitle = "Enqueue($enqueueVal) at REAR",
        explanation = "Add $enqueueVal at the back of the queue in O(1) time. REAR moves to $enqueueVal.",
        elements = listOf("10", "20", "30", enqueueVal),
        sortedOrFoundIndices = setOf(3),
        pointerLabels = mapOf(0 to "FRONT", 3 to "REAR")
      ),
      DsaVisStep(
        stepTitle = "Dequeue() -> Removes 10 from FRONT",
        explanation = "FIFO rule: 10 arrived FIRST, so it leaves FIRST! FRONT shifts to 20.",
        elements = listOf("20", "30", enqueueVal),
        activeIndices = setOf(0),
        pointerLabels = mapOf(0 to "FRONT", 2 to "REAR")
      ),
      DsaVisStep(
        stepTitle = "Dequeue() -> Removes 20 from FRONT",
        explanation = "Removing 20 leaves [30, $enqueueVal] waiting cleanly in arrival order.",
        elements = listOf("30", enqueueVal),
        activeIndices = setOf(0),
        pointerLabels = mapOf(0 to "FRONT", 1 to "REAR")
      )
    )
  }

  private val sampleBinaryTree = listOf(
    DsaTreeNodeUi(1, "1", 0.50f, 0.14f, null),
    DsaTreeNodeUi(2, "2", 0.28f, 0.44f, 1),
    DsaTreeNodeUi(3, "3", 0.72f, 0.44f, 1),
    DsaTreeNodeUi(4, "4", 0.15f, 0.78f, 2),
    DsaTreeNodeUi(5, "5", 0.40f, 0.78f, 2),
    DsaTreeNodeUi(6, "6", 0.60f, 0.78f, 3),
    DsaTreeNodeUi(7, "7", 0.85f, 0.78f, 3)
  )

  private fun buildTreeSteps(mode: String): List<DsaVisStep> {
    val order = when (mode) {
      "Inorder" -> listOf(4, 2, 5, 1, 6, 3, 7)
      "Postorder" -> listOf(4, 5, 2, 6, 7, 3, 1)
      else -> listOf(1, 2, 4, 5, 3, 6, 7) // Preorder
    }
    val ruleDesc = when (mode) {
      "Inorder" -> "Left -> Root -> Right"
      "Postorder" -> "Left -> Right -> Root"
      else -> "Root -> Left -> Right"
    }
    val steps = mutableListOf(
      DsaVisStep(
        stepTitle = "$mode Traversal ($ruleDesc)",
        explanation = "Binary tree with Root 1 and Leaves 4, 5, 6, 7. Following $ruleDesc recursively.",
        treeNodes = sampleBinaryTree,
        auxSequenceLabel = "$mode Order",
        auxSequenceItems = emptyList()
      )
    )
    val visited = mutableSetOf<Int>()
    val sequence = mutableListOf<String>()
    order.forEach { nodeId ->
      sequence += nodeId.toString()
      steps += DsaVisStep(
        stepTitle = "Visit Node $nodeId",
        explanation = "Processed node $nodeId under $mode rule ($ruleDesc). Output so far: ${sequence.joinToString(" -> ")}.",
        treeNodes = sampleBinaryTree,
        activeNodeId = nodeId,
        visitedNodeIds = visited.toSet(),
        auxSequenceLabel = "$mode Order",
        auxSequenceItems = sequence.toList()
      )
      visited += nodeId
    }
    return steps
  }

  private fun buildBstSteps(mode: String, customTarget: String, customValue: String): List<DsaVisStep> {
    val bstNodes = listOf(
      DsaTreeNodeUi(50, "50", 0.50f, 0.14f, null),
      DsaTreeNodeUi(30, "30", 0.27f, 0.44f, 50),
      DsaTreeNodeUi(70, "70", 0.73f, 0.44f, 50),
      DsaTreeNodeUi(20, "20", 0.14f, 0.78f, 30),
      DsaTreeNodeUi(40, "40", 0.39f, 0.78f, 30),
      DsaTreeNodeUi(60, "60", 0.61f, 0.78f, 70),
      DsaTreeNodeUi(80, "80", 0.86f, 0.78f, 70)
    )

    return when (mode) {
      "Insert Node" -> {
        val v = customValue.trim().toIntOrNull()?.coerceIn(1, 99) ?: 65
        val path = mutableListOf(50)
        val dir1 = if (v < 50) 30 else 70
        path += dir1
        val leafParent = when {
          v < 30 -> 20
          v < 50 -> 40
          v < 70 -> 60
          else -> 80
        }
        if (v != 30 && v != 70) path += leafParent
        val finalNodes = bstNodes.toMutableList()
        if (bstNodes.none { it.id == v }) {
          val parentNode = bstNodes.first { it.id == leafParent }
          val offset = if (v < leafParent) -0.07f else 0.07f
          finalNodes += DsaTreeNodeUi(
            id = v,
            label = v.toString(),
            xFraction = (parentNode.xFraction + offset).coerceIn(0.08f, 0.92f),
            yFraction = 0.94f,
            parentId = leafParent
          )
        }
        val steps = mutableListOf(
          DsaVisStep(
            stepTitle = "BST Insert($v)",
            explanation = "BST invariant: Left child < Node < Right child. Compare $v from Root 50.",
            treeNodes = bstNodes,
            activeNodeId = 50
          )
        )
        val seen = mutableSetOf<Int>()
        path.forEach { n ->
          val cmp = if (v < n) "$v < $n -> branch LEFT" else "$v > $n -> branch RIGHT"
          steps += DsaVisStep(
            stepTitle = "Compare at Node $n",
            explanation = cmp,
            treeNodes = bstNodes,
            activeNodeId = n,
            visitedNodeIds = seen.toSet()
          )
          seen += n
        }
        steps += DsaVisStep(
          stepTitle = "Inserted $v Under $leafParent",
          explanation = "Placed new leaf $v under $leafParent in O(h) height steps.",
          treeNodes = finalNodes,
          activeNodeId = v,
          visitedNodeIds = seen
        )
        steps
      }
      "Delete Node" -> listOf(
        DsaVisStep(
          stepTitle = "BST Delete(30) — Node With Two Children",
          explanation = "Node 30 has left child 20 and right child 40. Replace 30 with its Inorder Successor (min of right subtree).",
          treeNodes = bstNodes,
          activeNodeId = 30
        ),
        DsaVisStep(
          stepTitle = "Find Inorder Successor (40)",
          explanation = "Smallest value in 30's right subtree is 40.",
          treeNodes = bstNodes,
          activeNodeId = 40,
          visitedNodeIds = setOf(30)
        ),
        DsaVisStep(
          stepTitle = "Replace 30 with 40 & Relink",
          explanation = "40 moves into 30's slot preserving BST order: 20 < 40 < 50.",
          treeNodes = listOf(
            DsaTreeNodeUi(50, "50", 0.50f, 0.14f, null),
            DsaTreeNodeUi(40, "40", 0.27f, 0.44f, 50),
            DsaTreeNodeUi(70, "70", 0.73f, 0.44f, 50),
            DsaTreeNodeUi(20, "20", 0.14f, 0.78f, 40),
            DsaTreeNodeUi(60, "60", 0.61f, 0.78f, 70),
            DsaTreeNodeUi(80, "80", 0.86f, 0.78f, 70)
          ),
          activeNodeId = 40,
          visitedNodeIds = setOf(50)
        )
      )
      else -> {
        val t = customTarget.trim().toIntOrNull() ?: 60
        val steps = mutableListOf<DsaVisStep>()
        var currId: Int? = 50
        val visited = mutableSetOf<Int>()
        val children = mapOf(50 to (30 to 70), 30 to (20 to 40), 70 to (60 to 80))
        while (currId != null) {
          val n = currId
          if (n == t) {
            steps += DsaVisStep(
              stepTitle = "Found $t!",
              explanation = "Visited node == $t. BST lookup succeeded in ${visited.size + 1} step(s) instead of scanning all 7 nodes!",
              treeNodes = bstNodes,
              activeNodeId = n,
              visitedNodeIds = visited.toSet()
            )
            break
          }
          val branchText = if (t < n) "$t < $n -> go LEFT" else "$t > $n -> go RIGHT"
          steps += DsaVisStep(
            stepTitle = "Compare $t at Node $n",
            explanation = branchText,
            treeNodes = bstNodes,
            activeNodeId = n,
            visitedNodeIds = visited.toSet()
          )
          visited += n
          val pair = children[n]
          currId = if (pair == null) null else if (t < n) pair.first else pair.second
        }
        if (steps.isEmpty() || steps.last().activeNodeId != t) {
          steps += DsaVisStep(
            stepTitle = "Reached NULL ($t Not Found)",
            explanation = "Fell off the BST leaf path; $t does not exist in O(h) time.",
            treeNodes = bstNodes,
            visitedNodeIds = visited
          )
        }
        steps
      }
    }
  }

  private fun buildGraphSteps(mode: String): List<DsaVisStep> {
    val vertices = listOf(
      DsaTreeNodeUi(0, "A", 0.50f, 0.14f),
      DsaTreeNodeUi(1, "B", 0.22f, 0.44f),
      DsaTreeNodeUi(2, "C", 0.78f, 0.44f),
      DsaTreeNodeUi(3, "D", 0.16f, 0.80f),
      DsaTreeNodeUi(4, "E", 0.50f, 0.80f),
      DsaTreeNodeUi(5, "F", 0.84f, 0.80f)
    )
    val edges = listOf(
      DsaGraphEdgeUi(0, 1),
      DsaGraphEdgeUi(0, 2),
      DsaGraphEdgeUi(1, 3),
      DsaGraphEdgeUi(1, 4),
      DsaGraphEdgeUi(2, 4),
      DsaGraphEdgeUi(2, 5)
    )
    val adj = mapOf(
      0 to listOf(1, 2),
      1 to listOf(0, 3, 4),
      2 to listOf(0, 4, 5),
      3 to listOf(1),
      4 to listOf(1, 2),
      5 to listOf(2)
    )
    val names = mapOf(0 to "A", 1 to "B", 2 to "C", 3 to "D", 4 to "E", 5 to "F")
    val steps = mutableListOf<DsaVisStep>()

    if (mode.startsWith("DFS")) {
      val stack = ArrayDeque<Int>()
      stack.addLast(0)
      val visited = linkedSetOf<Int>()
      while (stack.isNotEmpty()) {
        val node = stack.removeLast()
        if (visited.contains(node)) continue
        visited += node
        val neighbors = adj[node].orEmpty().asReversed()
        neighbors.forEach { nxt -> if (!visited.contains(nxt)) stack.addLast(nxt) }
        steps += DsaVisStep(
          stepTitle = "DFS Visit ${names[node]}",
          explanation = "Popped ${names[node]} from Stack, marked visited, and pushed unvisited neighbors.",
          treeNodes = vertices,
          graphEdges = edges,
          activeNodeId = node,
          visitedNodeIds = visited.toSet(),
          auxSequenceLabel = "DFS Traversal & Stack",
          auxSequenceItems = listOf("Order: " + visited.joinToString("->") { names[it] ?: "" }, "Stack: " + stack.joinToString(",") { names[it] ?: "" })
        )
      }
    } else {
      val queue = ArrayDeque<Int>()
      val seen = mutableSetOf(0)
      queue.addLast(0)
      val order = mutableListOf<Int>()
      while (queue.isNotEmpty()) {
        val node = queue.removeFirst()
        order += node
        adj[node].orEmpty().forEach { nxt ->
          if (seen.add(nxt)) queue.addLast(nxt)
        }
        steps += DsaVisStep(
          stepTitle = "BFS Visit ${names[node]}",
          explanation = "Dequeued ${names[node]} (level-by-level) and enqueued newly discovered neighbors.",
          treeNodes = vertices,
          graphEdges = edges,
          activeNodeId = node,
          visitedNodeIds = order.toSet(),
          auxSequenceLabel = "BFS Order & Queue",
          auxSequenceItems = listOf("Order: " + order.joinToString("->") { names[it] ?: "" }, "Queue: " + queue.joinToString(",") { names[it] ?: "" })
        )
      }
    }
    return steps
  }

  private fun buildHashTableSteps(mode: String, customTarget: String): List<DsaVisStep> {
    val size = 5
    val keys = listOf(12, 25, 17, 7, 30)
    val buckets = MutableList(size) { mutableListOf<String>() }

    return if (mode == "Search Key") {
      keys.forEach { k -> buckets[k % size] += k.toString() }
      val target = customTarget.trim().toIntOrNull() ?: 17
      val bucket = ((target % size) + size) % size
      val chain = buckets[bucket]
      val found = chain.contains(target.toString())
      listOf(
        DsaVisStep(
          stepTitle = "Compute Hash($target) = $target % $size = $bucket",
          explanation = "Instead of scanning every element, the hash function jumps directly to Bucket #$bucket in O(1).",
          hashBuckets = buckets.map { it.toList() },
          activeBucketIndex = bucket,
          hashFormulaText = "hash($target) = $target % $size = $bucket"
        ),
        DsaVisStep(
          stepTitle = if (found) "Key $target Found in Bucket #$bucket" else "Key $target Not Present in Bucket #$bucket",
          explanation = if (found) {
            "Scanned short chain ${chain.joinToString(" -> ")} inside Bucket #$bucket and matched $target."
          } else {
            "Checked Bucket #$bucket (${chain.ifEmpty { listOf("EMPTY") }.joinToString(" -> ")}); key $target was not found."
          },
          hashBuckets = buckets.map { it.toList() },
          activeBucketIndex = bucket,
          hashFormulaText = "Bucket[$bucket] = ${chain.joinToString(" -> ").ifBlank { "empty" }}"
        )
      )
    } else {
      val steps = mutableListOf(
        DsaVisStep(
          stepTitle = "Empty Hash Table (5 Buckets)",
          explanation = "Using hash function h(k) = k % 5. Collisions at the same bucket are resolved by Separate Chaining.",
          hashBuckets = buckets.map { it.toList() },
          hashFormulaText = "h(key) = key % 5"
        )
      )
      keys.forEach { k ->
        val idx = k % size
        val hadCollision = buckets[idx].isNotEmpty()
        buckets[idx] += k.toString()
        steps += DsaVisStep(
          stepTitle = if (hadCollision) "Collision at Bucket #$idx for Key $k!" else "Insert Key $k -> Bucket #$idx",
          explanation = if (hadCollision) {
            "$k % 5 = $idx collides with existing chain. Appended $k to Bucket #$idx linked chain!"
          } else {
            "Computed $k % 5 = $idx. Placed $k directly into empty Bucket #$idx in O(1) time."
          },
          hashBuckets = buckets.map { it.toList() },
          activeBucketIndex = idx,
          hashFormulaText = "h($k) = $k % 5 = $idx"
        )
      }
      steps
    }
  }
}
