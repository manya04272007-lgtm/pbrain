// PBrain Complete DSA Visualizer Engine — Exact JS Port of DsaVisualizerEnginePart1/2.kt (All 15 Topics)
const PBrainDsaViz = (() => {
  const TOPIC_ORDER = [
    { id: "ARRAYS", label: "Arrays" },
    { id: "STRINGS", label: "Strings" },
    { id: "LINKED_LISTS", label: "Linked Lists" },
    { id: "STACK", label: "Stack" },
    { id: "QUEUE", label: "Queue" },
    { id: "TREES", label: "Trees" },
    { id: "BINARY_SEARCH_TREES", label: "BST" },
    { id: "GRAPHS", label: "Graphs" },
    { id: "HASH_TABLES", label: "Hash Tables" },
    { id: "SEARCHING_ALGORITHMS", label: "Searching" },
    { id: "SORTING_ALGORITHMS", label: "Sorting" },
    { id: "RECURSION", label: "Recursion" },
    { id: "DYNAMIC_PROGRAMMING", label: "Dynamic Prog" },
    { id: "TIME_COMPLEXITY", label: "Time Complexity" },
    { id: "SPACE_COMPLEXITY", label: "Space Complexity" }
  ];

  function modesFor(topicId) {
    switch (topicId) {
      case "ARRAYS": return ["Insert", "Delete", "Search"];
      case "STRINGS": return ["Traverse", "Reverse", "Compare"];
      case "LINKED_LISTS": return ["Traverse", "Insert", "Delete"];
      case "STACK": return ["Push & Pop Demo"];
      case "QUEUE": return ["Enqueue & Dequeue Demo"];
      case "TREES": return ["Preorder", "Inorder", "Postorder"];
      case "BINARY_SEARCH_TREES": return ["Search BST", "Insert Node", "Delete Node"];
      case "GRAPHS": return ["BFS (Queue)", "DFS (Stack)"];
      case "HASH_TABLES": return ["Insert & Collisions", "Search Key"];
      case "SEARCHING_ALGORITHMS": return ["Binary Search", "Linear Search"];
      case "SORTING_ALGORITHMS": return ["Bubble Sort", "Selection Sort", "Insertion Sort", "Merge Sort", "Quick Sort"];
      case "RECURSION": return ["Factorial Stack", "Fibonacci Tree"];
      case "DYNAMIC_PROGRAMMING": return ["Tabulation (DP Table)", "Memoization (Cache)", "Overlapping Subproblems"];
      case "TIME_COMPLEXITY": return ["Compare Growth Curves"];
      case "SPACE_COMPLEXITY": return ["In-Place O(1) vs Aux O(N)", "Recursion Stack O(N)"];
      default: return [];
    }
  }

  function stepObj(fields) {
    return {
      stepTitle: "",
      explanation: "",
      elements: [],
      secondaryElements: [],
      activeIndices: [],
      compareIndices: [],
      sortedOrFoundIndices: [],
      pointerLabels: {},
      treeNodes: [],
      graphEdges: [],
      activeNodeId: null,
      visitedNodeIds: [],
      auxSequenceLabel: "",
      auxSequenceItems: [],
      hashBuckets: [],
      activeBucketIndex: null,
      hashFormulaText: "",
      callStackFrames: [],
      dpTableValues: [],
      dpSourceIndices: [],
      complexityN: 0,
      complexitySeries: null,
      memoryUnitsLabel: "",
      ...fields
    };
  }

  const SAMPLE_TREE = [
    { id: 1, label: "1", xFraction: 0.50, yFraction: 0.14, parentId: null },
    { id: 2, label: "2", xFraction: 0.28, yFraction: 0.44, parentId: 1 },
    { id: 3, label: "3", xFraction: 0.72, yFraction: 0.44, parentId: 1 },
    { id: 4, label: "4", xFraction: 0.15, yFraction: 0.78, parentId: 2 },
    { id: 5, label: "5", xFraction: 0.40, yFraction: 0.78, parentId: 2 },
    { id: 6, label: "6", xFraction: 0.60, yFraction: 0.78, parentId: 3 },
    { id: 7, label: "7", xFraction: 0.85, yFraction: 0.78, parentId: 3 }
  ];

  const BST_NODES = [
    { id: 50, label: "50", xFraction: 0.50, yFraction: 0.14, parentId: null },
    { id: 30, label: "30", xFraction: 0.27, yFraction: 0.44, parentId: 50 },
    { id: 70, label: "70", xFraction: 0.73, yFraction: 0.44, parentId: 50 },
    { id: 20, label: "20", xFraction: 0.14, yFraction: 0.78, parentId: 30 },
    { id: 40, label: "40", xFraction: 0.39, yFraction: 0.78, parentId: 30 },
    { id: 60, label: "60", xFraction: 0.61, yFraction: 0.78, parentId: 70 },
    { id: 80, label: "80", xFraction: 0.86, yFraction: 0.78, parentId: 70 }
  ];

  function parseIntOr(str, fallback) {
    const n = parseInt(String(str || "").trim(), 10);
    return Number.isFinite(n) ? n : fallback;
  }

  function buildArraySteps(mode, customValue, customTarget) {
    const insertVal = String(parseIntOr(customValue, 42));
    const targetVal = String(parseIntOr(customTarget, 23));
    const base = ["10", "17", "23", "35", "48"];
    if (mode === "Delete") {
      return [
        stepObj({ stepTitle: "Initial Contiguous Array", explanation: `Array holds 5 elements in indices 0..4. Delete index 2 (value ${base[2]}).`, elements: base, activeIndices: [2], pointerLabels: { 2: "DEL" } }),
        stepObj({ stepTitle: "Remove Element at Index 2", explanation: `Value ${base[2]} is removed leaving a temporary gap at index 2.`, elements: ["10", "17", "_", "35", "48"], compareIndices: [2], pointerLabels: { 2: "GAP" } }),
        stepObj({ stepTitle: "Shift Index 3 -> Index 2", explanation: "Elements after deleted index shift left: arr[2] = arr[3] (35).", elements: ["10", "17", "35", "_", "48"], activeIndices: [2], compareIndices: [3], pointerLabels: { 2: "SHIFT" } }),
        stepObj({ stepTitle: "Shift Index 4 -> Index 3", explanation: "arr[3] = arr[4] (48). Logical size shrinks from 5 to 4 in O(N) time.", elements: ["10", "17", "35", "48"], sortedOrFoundIndices: [2, 3] })
      ];
    }
    if (mode === "Search") {
      const steps = [stepObj({ stepTitle: "Start Linear Scan", explanation: `Searching sequentially for target ${targetVal} starting at index 0.`, elements: base, pointerLabels: { 0: "i=0" } })];
      let found = false;
      for (let i = 0; i < base.length; i++) {
        if (base[i] === targetVal) {
          steps.push(stepObj({ stepTitle: `Target Found at Index ${i}`, explanation: `Match! arr[${i}] == ${targetVal} after ${i + 1} comparison(s).`, elements: base, sortedOrFoundIndices: [i], pointerLabels: { [i]: "FOUND" } }));
          found = true; break;
        }
        steps.push(stepObj({ stepTitle: `Compare Index ${i} (${base[i]} != ${targetVal})`, explanation: `arr[${i}] is ${base[i]} != ${targetVal}. Advance pointer.`, elements: base, compareIndices: [i], pointerLabels: { [i]: `i=${i}` } }));
      }
      if (!found) steps.push(stepObj({ stepTitle: "Search Complete — Not Found", explanation: `Checked all ${base.length} elements; ${targetVal} returns -1.`, elements: base }));
      return steps;
    }
    return [
      stepObj({ stepTitle: "Initial Array (Size 5)", explanation: `Insert ${insertVal} at index 2. Elements at indices 2..4 must shift right first.`, elements: base, pointerLabels: { 2: "POS" } }),
      stepObj({ stepTitle: "Allocate Slot & Shift Index 4 -> 5", explanation: "Expand capacity and shift 48 from index 4 to index 5.", elements: ["10", "17", "23", "35", "_", "48"], compareIndices: [4, 5], pointerLabels: { 5: "48->5" } }),
      stepObj({ stepTitle: "Shift Remaining Tail Right", explanation: "Shift 35 -> index 4 and 23 -> index 3 to open index 2.", elements: ["10", "17", "_", "23", "35", "48"], compareIndices: [2, 3, 4], pointerLabels: { 2: "OPEN" } }),
      stepObj({ stepTitle: `Write ${insertVal} at Index 2`, explanation: `Insertion complete! arr[2] = ${insertVal} after O(N) shifting.`, elements: ["10", "17", insertVal, "23", "35", "48"], sortedOrFoundIndices: [2], pointerLabels: { 2: "NEW" } })
    ];
  }

  function buildStringSteps(mode, customValue) {
    const raw = String(customValue || "").trim();
    const word = (raw.length >= 2 && raw.length <= 9 && /[a-zA-Z0-9]/.test(raw)) ? raw : "PBRAIN";
    const chars = [...word];
    if (mode === "Reverse") {
      const m = [...chars];
      const steps = [stepObj({ stepTitle: "Two-Pointer String Reversal", explanation: `Set L=0 and R=${m.length - 1}. Swap inward until L >= R.`, elements: [...m], pointerLabels: { 0: "L", [m.length - 1]: "R" } })];
      let l = 0, r = m.length - 1;
      while (l < r) {
        const a = m[l], b = m[r];
        steps.push(stepObj({ stepTitle: `Compare Indices ${l} & ${r}`, explanation: `Swap '${a}' (${l}) with '${b}' (${r}).`, elements: [...m], compareIndices: [l, r], pointerLabels: { [l]: "L", [r]: "R" } }));
        m[l] = b; m[r] = a;
        steps.push(stepObj({ stepTitle: `Swapped '${a}' <-> '${b}'`, explanation: `Move L -> ${l + 1}, R -> ${r - 1}.`, elements: [...m], sortedOrFoundIndices: [l, r], pointerLabels: { [l]: "L", [r]: "R" } }));
        l++; r--;
      }
      steps.push(stepObj({ stepTitle: `Reversal Complete: "${m.join("")}"`, explanation: "All pairs swapped in O(N) time and O(1) extra space.", elements: [...m], sortedOrFoundIndices: m.map((_, i) => i) }));
      return steps;
    }
    if (mode === "Compare") {
      const targetWord = ("PBRXIN" + "AAAAAA").slice(0, chars.length);
      const second = [...targetWord];
      const steps = [stepObj({ stepTitle: "Lexicographical Comparison", explanation: `Comparing "${chars.join("")}" vs "${second.join("")}".`, elements: chars, secondaryElements: second, pointerLabels: { 0: "i=0" } })];
      for (let i = 0; i < chars.length; i++) {
        const eq = chars[i] === second[i];
        steps.push(stepObj({
          stepTitle: eq ? `Index ${i} Match ('${chars[i]}')` : `Mismatch at Index ${i} ('${chars[i]}' != '${second[i]}')`,
          explanation: eq ? `Advance to index ${i + 1}.` : `First mismatch found at index ${i}! Stop early.`,
          elements: chars, secondaryElements: second,
          sortedOrFoundIndices: Array.from({ length: eq ? i + 1 : i }, (_, k) => k),
          activeIndices: eq ? [] : [i],
          pointerLabels: { [i]: eq ? "OK" : "DIFF" }
        }));
        if (!eq) break;
      }
      return steps;
    }
    const steps = [stepObj({ stepTitle: "String Character Buffer", explanation: `Indexed 0..${chars.length - 1}. Visit each character sequentially.`, elements: chars })];
    chars.forEach((ch, i) => {
      steps.push(stepObj({ stepTitle: `Visit s[${i}] = '${ch}'`, explanation: `Character '${ch}' (ASCII ${ch.charCodeAt(0)}) at index ${i}.`, elements: chars, activeIndices: [i], sortedOrFoundIndices: Array.from({ length: i }, (_, k) => k), pointerLabels: { [i]: `i=${i}` } }));
    });
    return steps;
  }

  function buildLinkedListSteps(mode, customValue) {
    const insertVal = String(parseIntOr(customValue, 25));
    const base = ["10", "20", "30", "40"];
    if (mode === "Insert") {
      return [
        stepObj({ stepTitle: "Initial Singly Linked List", explanation: `HEAD -> 10 -> 20 -> 30 -> 40 -> NULL. Insert ${insertVal} after 20.`, elements: base, pointerLabels: { 0: "HEAD" } }),
        stepObj({ stepTitle: "Traverse to Predecessor (Node 20)", explanation: "Walk from HEAD until current node is 20 (position 1).", elements: base, activeIndices: [1], sortedOrFoundIndices: [0], pointerLabels: { 0: "HEAD", 1: "PREV" } }),
        stepObj({ stepTitle: `Rewire Node [${insertVal} | next]`, explanation: `Set newNode.next = 30, then prev.next = ${insertVal}. O(1) pointer update!`, elements: ["10", "20", insertVal, "30", "40"], activeIndices: [2], sortedOrFoundIndices: [0, 1], pointerLabels: { 0: "HEAD", 2: "NEW" } })
      ];
    }
    if (mode === "Delete") {
      return [
        stepObj({ stepTitle: "Locate Target Node (20)", explanation: "Keep prev at 10 and target at 20.", elements: base, compareIndices: [0], activeIndices: [1], pointerLabels: { 0: "PREV", 1: "DEL" } }),
        stepObj({ stepTitle: "Bypass Deleted Node", explanation: "prev.next = target.next (10 -> 30 -> 40). Node 20 unlinked cleanly.", elements: ["10", "30", "40"], sortedOrFoundIndices: [0, 1], pointerLabels: { 0: "HEAD", 1: "NEXT" } })
      ];
    }
    const steps = [stepObj({ stepTitle: "Start Traversal at HEAD", explanation: "Each node stores [data | next]. Start curr = HEAD.", elements: base, pointerLabels: { 0: "HEAD" } })];
    base.forEach((val, i) => {
      steps.push(stepObj({ stepTitle: `Read Node ${val} & Follow .next`, explanation: i < base.length - 1 ? `Visited ${val}; follow next -> ${base[i + 1]}.` : `Visited tail ${val}; next is NULL.`, elements: base, activeIndices: [i], sortedOrFoundIndices: Array.from({ length: i }, (_, k) => k), pointerLabels: { [i]: "CURR" } }));
    });
    return steps;
  }

  function buildStackSteps(customValue) {
    const pushVal = String(parseIntOr(customValue, 40));
    return [
      stepObj({ stepTitle: "Initial Stack [10, 20, 30]", explanation: "LIFO: items enter and leave ONLY from TOP (30).", elements: ["10", "20", "30"], activeIndices: [2], pointerLabels: { 2: "TOP" } }),
      stepObj({ stepTitle: `Push(${pushVal})`, explanation: `Place ${pushVal} on top in O(1) time.`, elements: ["10", "20", "30", pushVal], sortedOrFoundIndices: [3], pointerLabels: { 3: "TOP (NEW)" } }),
      stepObj({ stepTitle: `Peek() == ${pushVal}`, explanation: `Inspect TOP -> ${pushVal} without removing it.`, elements: ["10", "20", "30", pushVal], activeIndices: [3], pointerLabels: { 3: "PEEK" } }),
      stepObj({ stepTitle: `Pop() -> Removes ${pushVal}`, explanation: `${pushVal} was pushed last, so it pops first (LIFO).`, elements: ["10", "20", "30"], activeIndices: [2], pointerLabels: { 2: "TOP" } }),
      stepObj({ stepTitle: "Pop() -> Removes 30", explanation: "Stack now holds [10, 20] with TOP = 20.", elements: ["10", "20"], activeIndices: [1], pointerLabels: { 1: "TOP" } })
    ];
  }

  function buildQueueSteps(customValue) {
    const enqVal = String(parseIntOr(customValue, 40));
    return [
      stepObj({ stepTitle: "Initial Queue [10, 20, 30]", explanation: "FIFO: enter at REAR, leave from FRONT.", elements: ["10", "20", "30"], activeIndices: [0, 2], pointerLabels: { 0: "FRONT", 2: "REAR" } }),
      stepObj({ stepTitle: `Enqueue(${enqVal})`, explanation: `Add ${enqVal} at REAR in O(1) time.`, elements: ["10", "20", "30", enqVal], sortedOrFoundIndices: [3], pointerLabels: { 0: "FRONT", 3: "REAR" } }),
      stepObj({ stepTitle: "Dequeue() -> Removes 10", explanation: "FIFO rule: 10 arrived first, so it leaves first.", elements: ["20", "30", enqVal], activeIndices: [0], pointerLabels: { 0: "FRONT", 2: "REAR" } }),
      stepObj({ stepTitle: "Dequeue() -> Removes 20", explanation: `Queue leaves [30, ${enqVal}] in arrival order.`, elements: ["30", enqVal], activeIndices: [0], pointerLabels: { 0: "FRONT", 1: "REAR" } })
    ];
  }

  function buildTreeSteps(mode) {
    const order = mode === "Inorder" ? [4, 2, 5, 1, 6, 3, 7] : mode === "Postorder" ? [4, 5, 2, 6, 7, 3, 1] : [1, 2, 4, 5, 3, 6, 7];
    const rule = mode === "Inorder" ? "Left -> Root -> Right" : mode === "Postorder" ? "Left -> Right -> Root" : "Root -> Left -> Right";
    const steps = [stepObj({ stepTitle: `${mode} Traversal (${rule})`, explanation: `Following ${rule} recursively on binary tree root 1.`, treeNodes: SAMPLE_TREE, auxSequenceLabel: `${mode} Order`, auxSequenceItems: [] })];
    const visited = [], seq = [];
    order.forEach(nid => {
      seq.push(String(nid));
      steps.push(stepObj({ stepTitle: `Visit Node ${nid}`, explanation: `${mode} sequence so far: ${seq.join(" -> ")}.`, treeNodes: SAMPLE_TREE, activeNodeId: nid, visitedNodeIds: [...visited], auxSequenceLabel: `${mode} Order`, auxSequenceItems: [...seq] }));
      visited.push(nid);
    });
    return steps;
  }

  function buildBstSteps(mode, customTarget, customValue) {
    if (mode === "Insert Node") {
      const v = Math.max(1, Math.min(99, parseIntOr(customValue, 65)));
      const dir1 = v < 50 ? 30 : 70;
      const leafParent = v < 30 ? 20 : v < 50 ? 40 : v < 70 ? 60 : 80;
      const path = [50, dir1];
      if (v !== 30 && v !== 70) path.push(leafParent);
      const finalNodes = [...BST_NODES];
      if (!BST_NODES.some(n => n.id === v)) {
        const pNode = BST_NODES.find(n => n.id === leafParent);
        finalNodes.push({ id: v, label: String(v), xFraction: Math.max(0.08, Math.min(0.92, pNode.xFraction + (v < leafParent ? -0.07 : 0.07))), yFraction: 0.93, parentId: leafParent });
      }
      const steps = [stepObj({ stepTitle: `BST Insert(${v})`, explanation: `Compare ${v} starting from Root 50.`, treeNodes: BST_NODES, activeNodeId: 50 })];
      const seen = [];
      path.forEach(n => {
        steps.push(stepObj({ stepTitle: `Compare at Node ${n}`, explanation: v < n ? `${v} < ${n} -> LEFT` : `${v} > ${n} -> RIGHT`, treeNodes: BST_NODES, activeNodeId: n, visitedNodeIds: [...seen] }));
        seen.push(n);
      });
      steps.push(stepObj({ stepTitle: `Inserted ${v} Under ${leafParent}`, explanation: `Placed leaf ${v} under ${leafParent} in O(h) time.`, treeNodes: finalNodes, activeNodeId: v, visitedNodeIds: seen }));
      return steps;
    }
    if (mode === "Delete Node") {
      return [
        stepObj({ stepTitle: "BST Delete(30) — Two Children", explanation: "Replace 30 with its Inorder Successor (min of right subtree).", treeNodes: BST_NODES, activeNodeId: 30 }),
        stepObj({ stepTitle: "Find Inorder Successor (40)", explanation: "Smallest value in 30's right subtree is 40.", treeNodes: BST_NODES, activeNodeId: 40, visitedNodeIds: [30] }),
        stepObj({ stepTitle: "Replace 30 with 40 & Relink", explanation: "40 moves into 30's slot keeping 20 < 40 < 50.", treeNodes: [
          { id: 50, label: "50", xFraction: 0.50, yFraction: 0.14, parentId: null },
          { id: 40, label: "40", xFraction: 0.27, yFraction: 0.44, parentId: 50 },
          { id: 70, label: "70", xFraction: 0.73, yFraction: 0.44, parentId: 50 },
          { id: 20, label: "20", xFraction: 0.14, yFraction: 0.78, parentId: 40 },
          { id: 60, label: "60", xFraction: 0.61, yFraction: 0.78, parentId: 70 },
          { id: 80, label: "80", xFraction: 0.86, yFraction: 0.78, parentId: 70 }
        ], activeNodeId: 40, visitedNodeIds: [50] })
      ];
    }
    const t = parseIntOr(customTarget, 60);
    const children = { 50: [30, 70], 30: [20, 40], 70: [60, 80] };
    const steps = [], visited = [];
    let curr = 50;
    while (curr != null) {
      if (curr === t) {
        steps.push(stepObj({ stepTitle: `Found ${t}!`, explanation: `BST lookup succeeded in ${visited.length + 1} step(s).`, treeNodes: BST_NODES, activeNodeId: curr, visitedNodeIds: [...visited] }));
        return steps;
      }
      steps.push(stepObj({ stepTitle: `Compare ${t} at Node ${curr}`, explanation: t < curr ? `${t} < ${curr} -> LEFT` : `${t} > ${curr} -> RIGHT`, treeNodes: BST_NODES, activeNodeId: curr, visitedNodeIds: [...visited] }));
      visited.push(curr);
      const p = children[curr];
      curr = p ? (t < curr ? p[0] : p[1]) : null;
    }
    steps.push(stepObj({ stepTitle: `Reached NULL (${t} Not Found)`, explanation: `${t} does not exist in O(h) time.`, treeNodes: BST_NODES, visitedNodeIds: visited }));
    return steps;
  }

  function buildGraphSteps(mode) {
    const vertices = [
      { id: 0, label: "A", xFraction: 0.50, yFraction: 0.14, parentId: null },
      { id: 1, label: "B", xFraction: 0.22, yFraction: 0.44, parentId: null },
      { id: 2, label: "C", xFraction: 0.78, yFraction: 0.44, parentId: null },
      { id: 3, label: "D", xFraction: 0.16, yFraction: 0.80, parentId: null },
      { id: 4, label: "E", xFraction: 0.50, yFraction: 0.80, parentId: null },
      { id: 5, label: "F", xFraction: 0.84, yFraction: 0.80, parentId: null }
    ];
    const edges = [{ fromId: 0, toId: 1 }, { fromId: 0, toId: 2 }, { fromId: 1, toId: 3 }, { fromId: 1, toId: 4 }, { fromId: 2, toId: 4 }, { fromId: 2, toId: 5 }];
    const adj = { 0: [1, 2], 1: [0, 3, 4], 2: [0, 4, 5], 3: [1], 4: [1, 2], 5: [2] };
    const names = ["A", "B", "C", "D", "E", "F"];
    const steps = [];
    if (mode.startsWith("DFS")) {
      const stack = [0], visited = [];
      while (stack.length) {
        const n = stack.pop();
        if (visited.includes(n)) continue;
        visited.push(n);
        [...(adj[n] || [])].reverse().forEach(nxt => { if (!visited.includes(nxt)) stack.push(nxt); });
        steps.push(stepObj({ stepTitle: `DFS Visit ${names[n]}`, explanation: `Popped ${names[n]} from Stack and pushed unvisited neighbors.`, treeNodes: vertices, graphEdges: edges, activeNodeId: n, visitedNodeIds: [...visited], auxSequenceLabel: "DFS Traversal & Stack", auxSequenceItems: ["Order: " + visited.map(i => names[i]).join("->"), "Stack: " + stack.map(i => names[i]).join(",")] }));
      }
    } else {
      const q = [0], seen = new Set([0]), order = [];
      while (q.length) {
        const n = q.shift();
        order.push(n);
        (adj[n] || []).forEach(nxt => { if (!seen.has(nxt)) { seen.add(nxt); q.push(nxt); } });
        steps.push(stepObj({ stepTitle: `BFS Visit ${names[n]}`, explanation: `Dequeued ${names[n]} (level-by-level) and enqueued neighbors.`, treeNodes: vertices, graphEdges: edges, activeNodeId: n, visitedNodeIds: [...order], auxSequenceLabel: "BFS Order & Queue", auxSequenceItems: ["Order: " + order.map(i => names[i]).join("->"), "Queue: " + q.map(i => names[i]).join(",")] }));
      }
    }
    return steps;
  }

  function buildHashTableSteps(mode, customTarget) {
    const size = 5, keys = [12, 25, 17, 7, 30];
    const buckets = Array.from({ length: size }, () => []);
    if (mode === "Search Key") {
      keys.forEach(k => buckets[k % size].push(String(k)));
      const target = parseIntOr(customTarget, 17);
      const b = ((target % size) + size) % size;
      const chain = buckets[b], found = chain.includes(String(target));
      return [
        stepObj({ stepTitle: `Compute Hash(${target}) = ${b}`, explanation: `Jumps straight to Bucket #${b} in O(1).`, hashBuckets: buckets.map(x => [...x]), activeBucketIndex: b, hashFormulaText: `hash(${target}) = ${target} % ${size} = ${b}` }),
        stepObj({ stepTitle: found ? `Key ${target} Found in Bucket #${b}` : `Key ${target} Not in Bucket #${b}`, explanation: found ? `Matched inside chain ${chain.join(" -> ")}.` : `Chain does not contain ${target}.`, hashBuckets: buckets.map(x => [...x]), activeBucketIndex: b, hashFormulaText: `Bucket[${b}] = ${chain.join(" -> ") || "empty"}` })
      ];
    }
    const steps = [stepObj({ stepTitle: "Empty Hash Table (5 Buckets)", explanation: "Using h(k) = k % 5 with Separate Chaining.", hashBuckets: buckets.map(x => [...x]), hashFormulaText: "h(key) = key % 5" })];
    keys.forEach(k => {
      const idx = k % size, coll = buckets[idx].length > 0;
      buckets[idx].push(String(k));
      steps.push(stepObj({ stepTitle: coll ? `Collision at Bucket #${idx} (${k})` : `Insert ${k} -> Bucket #${idx}`, explanation: coll ? `${k} % 5 = ${idx} appends to existing chain.` : `Placed ${k} cleanly in Bucket #${idx}.`, hashBuckets: buckets.map(x => [...x]), activeBucketIndex: idx, hashFormulaText: `h(${k}) = ${k} % 5 = ${idx}` }));
    });
    return steps;
  }

  function buildSearchSteps(mode, customTarget) {
    const sorted = [4, 9, 15, 23, 31, 42, 56, 68], elems = sorted.map(String), target = parseIntOr(customTarget, 23);
    if (mode === "Linear Search") {
      const steps = [];
      for (let i = 0; i < sorted.length; i++) {
        if (sorted[i] === target) {
          steps.push(stepObj({ stepTitle: `Match Found at Index ${i}`, explanation: `${sorted[i]} == ${target} after ${i + 1} check(s).`, elements: elems, sortedOrFoundIndices: [i], pointerLabels: { [i]: "FOUND" } }));
          return steps;
        }
        steps.push(stepObj({ stepTitle: `Check Index ${i} (${sorted[i]})`, explanation: `${sorted[i]} != ${target}.`, elements: elems, compareIndices: [i], pointerLabels: { [i]: `i=${i}` } }));
      }
      steps.push(stepObj({ stepTitle: `${target} Not Found`, explanation: `Checked all ${sorted.length} elements in O(N).`, elements: elems }));
      return steps;
    }
    const steps = [stepObj({ stepTitle: `Binary Search Setup (Target=${target})`, explanation: `Sorted array. Set L=0, H=${sorted.length - 1}.`, elements: elems, pointerLabels: { 0: "L", [sorted.length - 1]: "H" } })];
    let low = 0, high = sorted.length - 1;
    while (low <= high) {
      const mid = Math.floor((low + high) / 2), v = sorted[mid];
      const pointers = { [low]: "L", [high]: "H", [mid]: "M" };
      if (v === target) {
        steps.push(stepObj({ stepTitle: `Found ${target} at mid=${mid}!`, explanation: `arr[${mid}] == ${target} in O(log N)!`, elements: elems, sortedOrFoundIndices: [mid], pointerLabels: { [mid]: "FOUND" } }));
        return steps;
      }
      const range = Array.from({ length: high - low + 1 }, (_, k) => low + k);
      if (v < target) {
        steps.push(stepObj({ stepTitle: `mid=${mid} (${v} < ${target})`, explanation: `Discard left half; low = ${mid + 1}.`, elements: elems, compareIndices: [mid], activeIndices: range, pointerLabels: pointers }));
        low = mid + 1;
      } else {
        steps.push(stepObj({ stepTitle: `mid=${mid} (${v} > ${target})`, explanation: `Discard right half; high = ${mid - 1}.`, elements: elems, compareIndices: [mid], activeIndices: range, pointerLabels: pointers }));
        high = mid - 1;
      }
    }
    steps.push(stepObj({ stepTitle: `${target} Not Found`, explanation: "low > high; absent in O(log N).", elements: elems }));
    return steps;
  }

  function buildSortingSteps(mode) {
    const arr = [38, 14, 52, 9, 27, 45];
    const steps = [stepObj({ stepTitle: `${mode} — Unsorted Array`, explanation: `Input: [${arr.join(", ")}]`, elements: arr.map(String) })];
    const a = [...arr];
    if (mode === "Selection Sort") {
      const sorted = [];
      for (let i = 0; i < a.length - 1; i++) {
        let minIdx = i;
        for (let j = i + 1; j < a.length; j++) {
          steps.push(stepObj({ stepTitle: `Scan Min in [${i}..${a.length - 1}]`, explanation: `Compare a[${j}]=${a[j]} vs min a[${minIdx}]=${a[minIdx]}.`, elements: a.map(String), compareIndices: [minIdx, j], sortedOrFoundIndices: [...sorted], pointerLabels: { [minIdx]: "MIN", [j]: "j" } }));
          if (a[j] < a[minIdx]) minIdx = j;
        }
        [a[i], a[minIdx]] = [a[minIdx], a[i]];
        sorted.push(i);
        steps.push(stepObj({ stepTitle: `Lock ${a[i]} at Index ${i}`, explanation: `Placed ${a[i]} in slot ${i}.`, elements: a.map(String), sortedOrFoundIndices: [...sorted] }));
      }
      steps.push(stepObj({ stepTitle: "Selection Sort Complete", explanation: `Sorted: [${a.join(", ")}]`, elements: a.map(String), sortedOrFoundIndices: a.map((_, i) => i) }));
    } else if (mode === "Insertion Sort") {
      for (let i = 1; i < a.length; i++) {
        const key = a[i]; let j = i - 1;
        steps.push(stepObj({ stepTitle: `Pick Key = ${key}`, explanation: `Insert into sorted prefix [0..${i - 1}].`, elements: a.map(String), activeIndices: [i], sortedOrFoundIndices: Array.from({ length: i }, (_, k) => k), pointerLabels: { [i]: "KEY" } }));
        while (j >= 0 && a[j] > key) {
          a[j + 1] = a[j]; a[j] = key;
          steps.push(stepObj({ stepTitle: `Shift ${a[j + 1]} Right`, explanation: `${a[j + 1]} > ${key}, shift right.`, elements: a.map(String), compareIndices: [j, j + 1], pointerLabels: { [j]: "KEY" } }));
          j--;
        }
      }
      steps.push(stepObj({ stepTitle: "Insertion Sort Complete", explanation: `Sorted: [${a.join(", ")}]`, elements: a.map(String), sortedOrFoundIndices: a.map((_, i) => i) }));
    } else if (mode === "Merge Sort") {
      const ms = (l, r) => {
        if (l >= r) return;
        const m = Math.floor((l + r) / 2);
        steps.push(stepObj({ stepTitle: `Divide [${l}..${r}] mid=${m}`, explanation: `Split [${a.slice(l, r + 1).join(", ")}].`, elements: a.map(String), activeIndices: Array.from({ length: r - l + 1 }, (_, k) => l + k), pointerLabels: { [l]: "L", [m]: "M", [r]: "R" } }));
        ms(l, m); ms(m + 1, r);
        const merged = []; let i = l, j = m + 1;
        while (i <= m && j <= r) merged.push(a[i] <= a[j] ? a[i++] : a[j++]);
        while (i <= m) merged.push(a[i++]);
        while (j <= r) merged.push(a[j++]);
        merged.forEach((v, k) => { a[l + k] = v; });
        steps.push(stepObj({ stepTitle: `Merged [${l}..${r}]`, explanation: `Result: [${merged.join(", ")}]`, elements: a.map(String), sortedOrFoundIndices: Array.from({ length: r - l + 1 }, (_, k) => l + k) }));
      };
      ms(0, a.length - 1);
    } else if (mode === "Quick Sort") {
      const fixed = [];
      const qs = (l, r) => {
        if (l >= r) { if (l >= 0 && l < a.length) fixed.push(l); return; }
        const piv = a[r];
        steps.push(stepObj({ stepTitle: `Pivot = ${piv} (Index ${r})`, explanation: `Partition [${l}..${r}] around ${piv}.`, elements: a.map(String), activeIndices: [r], sortedOrFoundIndices: [...fixed], pointerLabels: { [r]: "PIVOT" } }));
        let i = l - 1;
        for (let j = l; j < r; j++) if (a[j] <= piv) { i++; [a[i], a[j]] = [a[j], a[i]]; }
        [a[i + 1], a[r]] = [a[r], a[i + 1]];
        const p = i + 1; fixed.push(p);
        steps.push(stepObj({ stepTitle: `Pivot ${piv} Fixed at ${p}`, explanation: `Elements left <= ${piv}, right > ${piv}.`, elements: a.map(String), sortedOrFoundIndices: [...fixed], pointerLabels: { [p]: "FIXED" } }));
        qs(l, p - 1); qs(p + 1, r);
      };
      qs(0, a.length - 1);
      steps.push(stepObj({ stepTitle: "Quick Sort Complete", explanation: `Sorted: [${a.join(", ")}]`, elements: a.map(String), sortedOrFoundIndices: a.map((_, i) => i) }));
    } else {
      const locked = [];
      for (let pass = 0; pass < a.length - 1; pass++) {
        let swapped = false;
        for (let j = 0; j < a.length - 1 - pass; j++) {
          const need = a[j] > a[j + 1];
          steps.push(stepObj({ stepTitle: `Compare ${a[j]} & ${a[j + 1]}`, explanation: need ? `${a[j]} > ${a[j + 1]} -> swap.` : `${a[j]} <= ${a[j + 1]} -> keep.`, elements: a.map(String), compareIndices: [j, j + 1], sortedOrFoundIndices: [...locked] }));
          if (need) { [a[j], a[j + 1]] = [a[j + 1], a[j]]; swapped = true; }
        }
        locked.push(a.length - 1 - pass);
        if (!swapped) break;
      }
      steps.push(stepObj({ stepTitle: "Bubble Sort Complete", explanation: `Sorted: [${a.join(", ")}]`, elements: a.map(String), sortedOrFoundIndices: a.map((_, i) => i) }));
    }
    return steps;
  }

  function buildRecursionSteps(mode) {
    if (mode === "Fibonacci Tree") {
      const tree = [
        { id: 1, label: "f(4)", xFraction: 0.50, yFraction: 0.14, parentId: null },
        { id: 2, label: "f(3)", xFraction: 0.28, yFraction: 0.45, parentId: 1 },
        { id: 3, label: "f(2)", xFraction: 0.72, yFraction: 0.45, parentId: 1 },
        { id: 4, label: "f(2)", xFraction: 0.16, yFraction: 0.78, parentId: 2 },
        { id: 5, label: "f(1)=1", xFraction: 0.39, yFraction: 0.78, parentId: 2 },
        { id: 6, label: "f(1)=1", xFraction: 0.62, yFraction: 0.78, parentId: 3 },
        { id: 7, label: "f(0)=0", xFraction: 0.85, yFraction: 0.78, parentId: 3 }
      ];
      return [
        stepObj({ stepTitle: "Call fib(4) — Push Stack", explanation: "fib(4) spawns fib(3) + fib(2).", treeNodes: tree, activeNodeId: 1, callStackFrames: ["fib(4) -> waiting fib(3)+fib(2)"] }),
        stepObj({ stepTitle: "Recurse Left into fib(3)", explanation: "Stack grows as fib(3) calls fib(2).", treeNodes: tree, activeNodeId: 2, visitedNodeIds: [1], callStackFrames: ["fib(4)", "fib(3) -> waiting fib(2)+fib(1)"] }),
        stepObj({ stepTitle: "Base Case fib(1)=1 & Unwind", explanation: "Returns bubble up left subtree.", treeNodes: tree, activeNodeId: 5, visitedNodeIds: [1, 2, 4], callStackFrames: ["fib(4)", "fib(3) -> returning 2"] }),
        stepObj({ stepTitle: "Return fib(4) = 3", explanation: "fib(3) + fib(2) = 2 + 1 = 3.", treeNodes: tree, activeNodeId: 1, visitedNodeIds: [1, 2, 3, 4, 5, 6, 7], callStackFrames: ["fib(4) -> RETURN 3 (Done)"] })
      ];
    }
    return [
      stepObj({ stepTitle: "Call fact(4)", explanation: "Push fact(4) needing 4 * fact(3).", callStackFrames: ["fact(4) = 4 * fact(3)"] }),
      stepObj({ stepTitle: "Push fact(3) -> fact(2)", explanation: "Each call pushes a frame with local n.", callStackFrames: ["fact(4) = 4 * ?", "fact(3) = 3 * ?", "fact(2) = 2 * fact(1)"] }),
      stepObj({ stepTitle: "Base Case fact(1) == 1", explanation: "Base case stops recursion; unwinding starts.", callStackFrames: ["fact(4)", "fact(3)", "fact(2)", "BASE: fact(1) returns 1"] }),
      stepObj({ stepTitle: "Unwind: fact(2)=2, fact(3)=6", explanation: "Multiply popped returns: 2*1=2, 3*2=6.", callStackFrames: ["fact(4) = 4 * 6", "fact(3) returns 6"] }),
      stepObj({ stepTitle: "Final Return: fact(4) = 24", explanation: "Stack empty; returned 24.", callStackFrames: ["RETURN 24 (Done)"] })
    ];
  }

  function buildDpSteps(mode) {
    if (mode === "Overlapping Subproblems") {
      const tree = [
        { id: 1, label: "fib(4)", xFraction: 0.50, yFraction: 0.14, parentId: null },
        { id: 2, label: "fib(3)", xFraction: 0.28, yFraction: 0.45, parentId: 1 },
        { id: 3, label: "fib(2)*", xFraction: 0.72, yFraction: 0.45, parentId: 1 },
        { id: 4, label: "fib(2)*", xFraction: 0.16, yFraction: 0.78, parentId: 2 },
        { id: 5, label: "fib(1)", xFraction: 0.39, yFraction: 0.78, parentId: 2 },
        { id: 6, label: "fib(1)", xFraction: 0.62, yFraction: 0.78, parentId: 3 },
        { id: 7, label: "fib(0)", xFraction: 0.85, yFraction: 0.78, parentId: 3 }
      ];
      return [
        stepObj({ stepTitle: "Why Naive Recursion Is O(2^N)", explanation: "fib(2)* and fib(1) repeat across branches.", treeNodes: tree, activeNodeId: 4, visitedNodeIds: [3, 4], auxSequenceLabel: "Repeated Subproblems", auxSequenceItems: ["fib(2) computed 2x", "fib(1) computed 3x"] }),
        stepObj({ stepTitle: "DP Idea: Store Once, Reuse Forever", explanation: "Cache fib(2)=1 -> time drops O(2^N) to O(N).", treeNodes: tree, activeNodeId: 3, visitedNodeIds: [1, 2, 3, 4, 5, 6, 7], auxSequenceLabel: "With DP", auxSequenceItems: ["Time drops O(2^N) -> O(N)!"] })
      ];
    }
    if (mode === "Memoization (Cache)") {
      return [
        stepObj({ stepTitle: "Top-Down Cache dp = [?,?,?,?,?]", explanation: "Initialize empty memoization array.", dpTableValues: ["?", "?", "?", "?", "?"] }),
        stepObj({ stepTitle: "Cache dp[0]=0, dp[1]=1, dp[2]=1", explanation: "Store dp[2] = dp[0] + dp[1] = 1.", dpTableValues: ["0", "1", "1", "?", "?"], dpSourceIndices: [0, 1], activeIndices: [2] }),
        stepObj({ stepTitle: "Fill dp[3]=2 & Cache HIT on dp[2]!", explanation: "fib(4) gets instant O(1) cache hit for dp[2]=1.", dpTableValues: ["0", "1", "1", "2", "3"], dpSourceIndices: [2, 3], sortedOrFoundIndices: [0, 1, 2, 3, 4] })
      ];
    }
    const fib = [0, 1, 1, 2, 3, 5];
    const steps = [stepObj({ stepTitle: "Bottom-Up Tabulation Base Cases", explanation: "dp[0]=0, dp[1]=1.", dpTableValues: ["0", "1", "_", "_", "_", "_"], sortedOrFoundIndices: [0, 1] })];
    for (let i = 2; i <= 5; i++) {
      steps.push(stepObj({ stepTitle: `dp[${i}] = dp[${i - 1}] + dp[${i - 2}] = ${fib[i]}`, explanation: `Reuse ${fib[i - 1]} + ${fib[i - 2]} = ${fib[i]}.`, dpTableValues: [0, 1, 2, 3, 4, 5].map(k => k <= i ? String(fib[k]) : "_"), activeIndices: [i], dpSourceIndices: [i - 1, i - 2], sortedOrFoundIndices: Array.from({ length: i }, (_, k) => k) }));
    }
    return steps;
  }

  function buildTimeComplexitySteps(customValue) {
    const maxN = Math.max(8, Math.min(64, parseIntOr(customValue, 16)));
    const pts = [...new Set([4, 8, maxN, Math.min(64, maxN * 2)])];
    return pts.map(n => {
      const logN = Math.max(1, Math.round(Math.log2(n)));
      return stepObj({
        stepTitle: `Operation Count at N = ${n}`,
        explanation: `At N=${n}: O(1)=1, O(log N)=${logN}, O(N)=${n}, O(N log N)=${n * logN}, O(N^2)=${n * n}.`,
        complexityN: n,
        complexitySeries: { "O(1)": 1, "O(log N)": logN, "O(N)": n, "O(N log N)": n * logN, "O(N^2)": n * n }
      });
    });
  }

  function buildSpaceComplexitySteps(mode, customValue) {
    const n = Math.max(4, Math.min(10, parseIntOr(customValue, 5)));
    if (mode.includes("Recursion")) {
      return [
        stepObj({ stepTitle: "Depth 1 -> 1 Stack Frame", explanation: "Recursive call depth 1 uses 1 stack frame.", complexityN: n, callStackFrames: [`frame(n=${n})`], memoryUnitsLabel: "1 stack frame" }),
        stepObj({ stepTitle: `Depth ${n} -> O(N) Call Stack`, explanation: `${n} nested calls hold ${n} stack frames.`, complexityN: n, callStackFrames: Array.from({ length: n }, (_, k) => `frame(n=${n - k})`), memoryUnitsLabel: `${n} active stack frames` }),
        stepObj({ stepTitle: "Iterative Loop -> O(1) Space", explanation: "Rewriting iteratively keeps just 1 accumulator variable.", complexityN: n, callStackFrames: ["loop_acc (1 constant slot)"], memoryUnitsLabel: "1 unit regardless of N" })
      ];
    }
    const elems = Array.from({ length: n }, (_, k) => String((k + 1) * 10));
    return [
      stepObj({ stepTitle: "O(1) In-Place Memory", explanation: `In-place swap uses 1 fixed temp slot across ${n} elements.`, elements: elems, secondaryElements: ["temp"], complexityN: n, memoryUnitsLabel: "Aux memory = 1 unit (O(1))" }),
      stepObj({ stepTitle: "O(N) Auxiliary Array Copy", explanation: `Helper copy duplicates all ${n} slots -> O(N) space.`, elements: elems, secondaryElements: elems, sortedOrFoundIndices: elems.map((_, i) => i), complexityN: n, memoryUnitsLabel: `Aux memory = ${n} units (O(N))` })
    ];
  }

  function buildSteps(topicId, mode, customValue = "", customTarget = "") {
    switch (topicId) {
      case "ARRAYS": return buildArraySteps(mode || "Insert", customValue, customTarget);
      case "STRINGS": return buildStringSteps(mode || "Traverse", customValue);
      case "LINKED_LISTS": return buildLinkedListSteps(mode || "Traverse", customValue);
      case "STACK": return buildStackSteps(customValue);
      case "QUEUE": return buildQueueSteps(customValue);
      case "TREES": return buildTreeSteps(mode || "Preorder");
      case "BINARY_SEARCH_TREES": return buildBstSteps(mode || "Search BST", customTarget, customValue);
      case "GRAPHS": return buildGraphSteps(mode || "BFS (Queue)");
      case "HASH_TABLES": return buildHashTableSteps(mode || "Insert & Collisions", customTarget);
      case "SEARCHING_ALGORITHMS": return buildSearchSteps(mode || "Binary Search", customTarget);
      case "SORTING_ALGORITHMS": return buildSortingSteps(mode || "Bubble Sort");
      case "RECURSION": return buildRecursionSteps(mode || "Factorial Stack");
      case "DYNAMIC_PROGRAMMING": return buildDpSteps(mode || "Tabulation (DP Table)");
      case "TIME_COMPLEXITY": return buildTimeComplexitySteps(customValue);
      case "SPACE_COMPLEXITY": return buildSpaceComplexitySteps(mode || "In-Place O(1) vs Aux O(N)", customValue);
      default: return [];
    }
  }

  // --- Interactive Browser Hub State & DOM Rendering ---
  let activeDsaTab = "visualizers"; // visualizers | notes | practice | graphlab
  let activeTopicId = "ARRAYS";
  let activeMode = "Insert";
  let steps = buildSteps("ARRAYS", "Insert");
  let stepIdx = 0;
  let timer = null;
  let dsaDataset = null;
  let activeNoteTopicId = null;
  let activeNoteDiff = "All";

  function stopPlay() { if (timer) { clearInterval(timer); timer = null; } }

  function renderStepCanvas(step) {
    const parts = [];
    if (step.treeNodes && step.treeNodes.length) {
      const w = 520, h = 230, r = 19, nodeMap = {};
      step.treeNodes.forEach(n => { nodeMap[n.id] = n; });
      const lines = [];
      if (step.graphEdges && step.graphEdges.length) {
        step.graphEdges.forEach(e => {
          const u = nodeMap[e.fromId], v = nodeMap[e.toId];
          if (u && v) lines.push(`<line x1="${u.xFraction * w}" y1="${u.yFraction * h}" x2="${v.xFraction * w}" y2="${v.yFraction * h}" stroke="#94a3b8" stroke-width="2.4" />`);
        });
      } else {
        step.treeNodes.forEach(n => {
          if (n.parentId != null && nodeMap[n.parentId]) {
            const p = nodeMap[n.parentId];
            lines.push(`<line x1="${p.xFraction * w}" y1="${p.yFraction * h}" x2="${n.xFraction * w}" y2="${n.yFraction * h}" stroke="#94a3b8" stroke-width="2.4" />`);
          }
        });
      }
      const circles = step.treeNodes.map(n => {
        const cx = n.xFraction * w, cy = n.yFraction * h;
        const isAct = step.activeNodeId === n.id, isVis = (step.visitedNodeIds || []).includes(n.id);
        const fill = isAct ? "#DBEAFE" : isVis ? "#ECFDF5" : "#FFFFFF";
        const stroke = isAct ? "#2563EB" : isVis ? "#059669" : "#475569";
        return `<g><circle cx="${cx}" cy="${cy}" r="${r}" fill="${fill}" stroke="${stroke}" stroke-width="2.6" /><text x="${cx}" y="${cy + 4}" text-anchor="middle" font-size="11.5" font-weight="800" fill="#0f172a">${escapeHtml(n.label)}</text></g>`;
      }).join("");
      parts.push(`<div class="graph-frame"><svg class="graph-svg" style="aspect-ratio:520/230;" viewBox="0 0 ${w} ${h}"><rect width="${w}" height="${h}" fill="#ffffff"/>${lines.join("")}${circles}</svg></div>`);
    }

    if (step.elements && step.elements.length) {
      const boxes = step.elements.map((val, idx) => {
        const isAct = step.activeIndices.includes(idx);
        const isCmp = step.compareIndices.includes(idx);
        const isOk = step.sortedOrFoundIndices.includes(idx);
        const ptr = step.pointerLabels && step.pointerLabels[idx] ? `<div class="dsa-ptr">${escapeHtml(step.pointerLabels[idx])}</div>` : "";
        const cls = isOk ? "ok" : isCmp ? "cmp" : isAct ? "act" : "";
        const arrow = activeTopicId === "LINKED_LISTS" && idx < step.elements.length - 1 ? `<span style="align-self:center;font-weight:900;color:var(--blue);">→</span>` : "";
        return `<div class="dsa-cell-wrap"><div class="dsa-cell ${cls}"><div class="dsa-cell-val">${escapeHtml(val)}</div><div class="dsa-cell-idx">[${idx}]</div></div>${ptr}</div>${arrow}`;
      }).join("");
      parts.push(`<div class="dsa-boxes-row">${boxes}</div>`);
    }

    if (step.secondaryElements && step.secondaryElements.length) {
      parts.push(`<div class="section-sub" style="font-weight:700;">Secondary / Auxiliary Buffer:</div><div class="dsa-boxes-row">${step.secondaryElements.map((v, i) => `<div class="dsa-cell-wrap"><div class="dsa-cell cmp"><div class="dsa-cell-val">${escapeHtml(v)}</div><div class="dsa-cell-idx">[${i}]</div></div></div>`).join("")}</div>`);
    }

    if (step.hashBuckets && step.hashBuckets.length) {
      parts.push(`<div class="sample-box"><div style="font-weight:800;font-size:0.78rem;margin-bottom:6px;">${escapeHtml(step.hashFormulaText)}</div>${step.hashBuckets.map((b, bi) => `<div style="display:flex;align-items:center;gap:8px;padding:4px 6px;border-radius:8px;${step.activeBucketIndex === bi ? "background:#dbeafe;" : ""}"><strong style="min-width:68px;font-size:0.75rem;">Bucket [${bi}]</strong><span>→ ${b.length ? b.map(x => `<span class="diff-badge done" style="margin-right:4px;">${escapeHtml(x)}</span>`).join("") : "NULL"}</span></div>`).join("")}</div>`);
    }

    if (step.callStackFrames && step.callStackFrames.length) {
      parts.push(`<div class="sample-box"><div style="font-weight:800;font-size:0.78rem;margin-bottom:6px;">Call Stack Frames (Top → Bottom)</div>${[...step.callStackFrames].reverse().map(f => `<div class="dsa-list-item" style="margin-bottom:4px;font-family:monospace;font-size:0.78rem;">${escapeHtml(f)}</div>`).join("")}</div>`);
    }

    if (step.dpTableValues && step.dpTableValues.length) {
      parts.push(`<div class="section-sub" style="font-weight:700;">DP State Table:</div><div class="dsa-boxes-row">${step.dpTableValues.map((v, i) => {
        const cls = step.sortedOrFoundIndices.includes(i) ? "ok" : step.activeIndices.includes(i) ? "act" : step.dpSourceIndices.includes(i) ? "cmp" : "";
        return `<div class="dsa-cell-wrap"><div class="dsa-cell ${cls}"><div class="dsa-cell-val">${escapeHtml(v)}</div><div class="dsa-cell-idx">dp[${i}]</div></div></div>`;
      }).join("")}</div>`);
    }

    if (step.complexitySeries) {
      const entries = Object.entries(step.complexitySeries);
      const maxV = Math.max(1, ...entries.map(([, v]) => v));
      parts.push(`<div class="sample-box"><div style="font-weight:800;font-size:0.78rem;margin-bottom:6px;">Operations Comparison (N = ${step.complexityN})</div>${entries.map(([k, v]) => `<div style="margin-bottom:6px;"><div style="display:flex;justify-content:space-between;font-size:0.74rem;font-weight:700;"><span>${escapeHtml(k)}</span><span>${v} ops</span></div><div class="progress-track"><div class="progress-fill" style="width:${Math.max(4, Math.round((v / maxV) * 100))}%;"></div></div></div>`).join("")}</div>`);
    }

    if (step.auxSequenceItems && step.auxSequenceItems.length) {
      parts.push(`<div class="sample-box"><strong>${escapeHtml(step.auxSequenceLabel)}:</strong> ${step.auxSequenceItems.map(x => `<span class="diff-badge">${escapeHtml(x)}</span>`).join(" ")}</div>`);
    }

    if (step.memoryUnitsLabel) {
      parts.push(`<div class="result-box">Memory Footprint: <strong>${escapeHtml(step.memoryUnitsLabel)}</strong></div>`);
    }

    return parts.join("");
  }

  async function ensureDataset() {
    if (!dsaDataset && typeof PBrainDataLoader !== "undefined") {
      try { dsaDataset = await PBrainDataLoader.loadDsa(); } catch (_) {}
    }
    return dsaDataset;
  }

  function renderVisualizerPanel() {
    const el = document.getElementById("dsaVizHost");
    if (!el) return;
    const modes = modesFor(activeTopicId);
    if (!modes.includes(activeMode)) activeMode = modes[0] || "";
    const curStep = steps[stepIdx] || steps[0];
    const topicDoc = (dsaDataset?.topics || []).find(t => t.id === activeTopicId);

    el.innerHTML = `
      <div class="card">
        <div class="section-head">
          <div><div class="section-title">15 Interactive DSA Visualizers</div><div class="section-sub">Select a data structure or algorithm, enter custom inputs, and step through live animations</div></div>
          <span class="diff-badge">${stepIdx + 1} / ${steps.length} Steps</span>
        </div>
        <div class="h-scroll-chips">${TOPIC_ORDER.map(t => `<button class="chip ${activeTopicId === t.id ? "active" : ""}" onclick="PBrainDsaViz.selectTopic('${t.id}')" type="button">${escapeHtml(t.label)}</button>`).join("")}</div>
        <div class="chip-row">${modes.map(m => `<button class="chip ${activeMode === m ? "active" : ""}" onclick="PBrainDsaViz.selectMode('${escapeHtml(m)}')" type="button">${escapeHtml(m)}</button>`).join("")}</div>
        <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;">
          <input class="search-input" id="dsaVizValInput" style="flex:1;min-width:120px;min-height:38px;" placeholder="Value / N (e.g. 42, PBRAIN, 16)" />
          <input class="search-input" id="dsaVizTargetInput" style="flex:1;min-width:120px;min-height:38px;" placeholder="Target key (e.g. 23, 60)" />
          <button class="btn btn-primary" style="min-height:38px;" onclick="PBrainDsaViz.rebuildFromInputs()" type="button">Apply &amp; Reset</button>
        </div>
        <div class="sample-box">
          <div class="section-head"><strong style="font-size:0.88rem;">${escapeHtml(curStep?.stepTitle || "")}</strong></div>
          <p class="section-sub" style="margin:4px 0 8px;">${escapeHtml(curStep?.explanation || "")}</p>
          ${curStep ? renderStepCanvas(curStep) : ""}
          <div style="display:flex;gap:8px;flex-wrap:wrap;margin-top:10px;">
            <button class="btn btn-outline" onclick="PBrainDsaViz.prev()" ${stepIdx === 0 ? "disabled" : ""} type="button">← Prev</button>
            <button class="btn btn-indigo" onclick="PBrainDsaViz.togglePlay()" type="button">${timer ? "⏸ Pause" : "▶ Auto-Play"}</button>
            <button class="btn btn-outline" onclick="PBrainDsaViz.next()" ${stepIdx >= steps.length - 1 ? "disabled" : ""} type="button">Next →</button>
            <button class="btn btn-outline" onclick="PBrainDsaViz.reset()" type="button">↻ Reset</button>
          </div>
        </div>
        ${topicDoc ? `
          <div class="explain-box"><span>💡</span><div><strong>Definition:</strong> ${escapeHtml(topicDoc.definition || topicDoc.introduction || "")}<br/><strong>Complexity:</strong> Time ${escapeHtml(topicDoc.timeComplexity || "-")} • Space ${escapeHtml(topicDoc.spaceComplexity || "-")}</div></div>
          ${topicDoc.pseudocode ? `<pre class="code-pre">${escapeHtml(topicDoc.pseudocode)}</pre>` : ""}
        ` : ""}
      </div>
    `;
  }

  function renderNotesPanel() {
    const el = document.getElementById("dsaNotesHost");
    if (!el) return;
    if (!dsaDataset) { el.innerHTML = `<div class="card">Loading 13 DSA Notes &amp; 123 Blind75 Sheet questions...</div>`; return; }
    const topics = dsaDataset.notesTopics || [];
    const qs = dsaDataset.notesQuestions || [];
    if (!activeNoteTopicId && topics.length) activeNoteTopicId = topics[0].id;
    const topic = topics.find(t => t.id === activeNoteTopicId) || topics[0];
    const filteredQs = qs.filter(q => (!topic || q.topicId === topic.id) && (activeNoteDiff === "All" || (q.difficulty || "").toLowerCase() === activeNoteDiff.toLowerCase()));

    el.innerHTML = `
      <div class="card">
        <div class="section-title">DSA Complete Notes (13 Topics) &amp; Blind75/NeetCode Sheet (123 Qs)</div>
        <div class="h-scroll-chips">${topics.map(t => `<button class="chip ${topic && topic.id === t.id ? "active" : ""}" onclick="PBrainDsaViz.selectNoteTopic('${t.id}')" type="button">${t.order}. ${escapeHtml(t.title)}</button>`).join("")}</div>
        <div class="chip-row">${["All", "Easy", "Medium", "Hard"].map(d => `<button class="chip ${activeNoteDiff === d ? "active" : ""}" onclick="PBrainDsaViz.setNoteDiff('${d}')" type="button">${d}</button>`).join("")}</div>
      </div>
      ${topic ? `
        <div class="card">
          <div class="section-head"><div><div class="section-title">${escapeHtml(topic.title)}</div><div class="section-sub">${escapeHtml(topic.subtitle || "")}</div></div><span class="diff-badge">${filteredQs.length} Questions</span></div>
          <p style="font-size:0.84rem;color:var(--text-secondary);">${escapeHtml(topic.detailedExplanation || topic.introduction || "")}</p>
          ${topic.importantConcepts?.length ? `<div class="sample-box"><strong>Key Concepts:</strong><ul style="padding-left:18px;font-size:0.8rem;margin-top:4px;">${topic.importantConcepts.map(c => `<li>${escapeHtml(c)}</li>`).join("")}</ul></div>` : ""}
        </div>
      ` : ""}
      <div style="display:flex;flex-direction:column;gap:10px;">
        ${filteredQs.map(q => {
          const langs = Object.keys(q.codeByLanguage || {});
          const firstCode = langs.length ? q.codeByLanguage[langs[0]] : "";
          return `<div class="card">
            <div class="section-head">
              <div><div style="font-weight:800;font-size:0.9rem;">#${q.globalNumber} ${escapeHtml(q.title)}</div><div class="section-sub">Pattern: ${escapeHtml(q.keyIdeaPattern || "-")} • Time: ${escapeHtml(q.timeComplexity || "-")} • Space: ${escapeHtml(q.spaceComplexity || "-")}</div></div>
              <span class="diff-badge">${escapeHtml(q.difficulty)}</span>
            </div>
            <p style="font-size:0.8rem;color:var(--text-secondary);">${escapeHtml(q.problemDescription || "")}</p>
            <div class="sample-box" style="font-size:0.78rem;"><strong>Approach:</strong> ${escapeHtml(q.approach || q.explanation || "")}</div>
            ${firstCode ? `<pre class="code-pre">${escapeHtml(firstCode)}</pre><div style="display:flex;gap:8px;flex-wrap:wrap;">${langs.map(lg => `<button class="btn btn-outline" style="min-height:34px;" onclick="PBrainDsaViz.runNoteCode(${q.globalNumber},'${lg}')" type="button">▶ Run ${lg.toUpperCase()} in Compiler</button>`).join("")}</div>` : ""}
          </div>`;
        }).join("")}
      </div>
    `;
  }

  async function initHub() {
    await ensureDataset();
    renderHub();
  }

  function renderHub() {
    const tabsEl = document.getElementById("dsaHubTabs");
    if (tabsEl) {
      tabsEl.innerHTML = [
        { id: "visualizers", label: "15 Visualizers" },
        { id: "practice", label: "37 Practice Problems" },
        { id: "notes", label: "Notes (13) & Blind75 (123)" },
        { id: "graphlab", label: "Java Graph Lab (5)" }
      ].map(t => `<button class="chip ${activeDsaTab === t.id ? "active" : ""}" onclick="PBrainDsaViz.setTab('${t.id}')" type="button">${t.label}</button>`).join("");
    }
    ["visualizers", "practice", "notes"].forEach(id => {
      const host = document.getElementById(`dsa-tab-${id}`);
      if (host) host.style.display = activeDsaTab === id ? "block" : "none";
    });
    if (activeDsaTab === "visualizers") renderVisualizerPanel();
    if (activeDsaTab === "notes") renderNotesPanel();
    if (activeDsaTab === "practice" && typeof renderDsaPage === "function") renderDsaPage(dsaDataset?.practice);
  }

  return {
    TOPIC_ORDER,
    modesFor,
    buildSteps,
    initHub,
    renderHub,
    getDataset: () => dsaDataset,
    setTab(t) {
      if (t === "graphlab") { stopPlay(); navigateTo("java-algorithms"); return; }
      activeDsaTab = t;
      stopPlay();
      renderHub();
    },
    selectTopic(id) {
      stopPlay();
      activeTopicId = id;
      activeMode = modesFor(id)[0] || "";
      steps = buildSteps(activeTopicId, activeMode);
      stepIdx = 0;
      renderVisualizerPanel();
    },
    selectMode(m) {
      stopPlay();
      activeMode = m;
      this.rebuildFromInputs();
    },
    rebuildFromInputs() {
      stopPlay();
      const v = document.getElementById("dsaVizValInput")?.value || "";
      const t = document.getElementById("dsaVizTargetInput")?.value || "";
      steps = buildSteps(activeTopicId, activeMode, v, t);
      stepIdx = 0;
      renderVisualizerPanel();
    },
    prev() { stopPlay(); stepIdx = Math.max(0, stepIdx - 1); renderVisualizerPanel(); },
    next() { stopPlay(); stepIdx = Math.min(steps.length - 1, stepIdx + 1); renderVisualizerPanel(); },
    reset() { stopPlay(); stepIdx = 0; renderVisualizerPanel(); },
    togglePlay() {
      if (timer) { stopPlay(); renderVisualizerPanel(); return; }
      if (stepIdx >= steps.length - 1) stepIdx = 0;
      timer = setInterval(() => {
        if (stepIdx < steps.length - 1) { stepIdx++; renderVisualizerPanel(); }
        else { stopPlay(); renderVisualizerPanel(); }
      }, 950);
      renderVisualizerPanel();
    },
    selectNoteTopic(id) { activeNoteTopicId = id; renderNotesPanel(); },
    setNoteDiff(d) { activeNoteDiff = d; renderNotesPanel(); },
    runNoteCode(globalNum, langKey) {
      const q = (dsaDataset?.notesQuestions || []).find(x => x.globalNumber === globalNum);
      const code = q?.codeByLanguage?.[langKey];
      if (!code) return;
      const low = String(langKey || "").toLowerCase();
      const mapped = low.includes("py") ? "python" : low.includes("cpp") ? "cpp" : low === "c" ? "c" : "java";
      if (typeof openCompilerWithCode === "function") openCompilerWithCode(mapped, code, q.sampleInput || "");
    }
  };
})();

if (typeof module !== "undefined" && module.exports) {
  module.exports = PBrainDsaViz;
}
