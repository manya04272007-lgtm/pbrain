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

  const DSA_NOTES_GUIDES = {
    howToUse: "For each topic, make sure you are comfortable with every item in Know before you start, then solve the questions top to bottom. They are ordered roughly from warm-up to hardest and repeat across Blind 75, NeetCode 150, Striver's SDE sheet, FAANG, and service-company interviews.",
    suggestedOrder: "Suggested order: Arrays & Hashing -> Two Pointers -> Sliding Window -> Stack -> Binary Search -> Linked List -> Trees -> Heap -> Backtracking -> Graphs -> Dynamic Programming -> Greedy/Intervals -> Tries/Bits.",
    finalChecklist: [
      "Explain brute force first, then optimise and state time/space complexity.",
      "Dry-run your code on a small example and an edge case (empty, single element, duplicates, negatives).",
      "Revise patterns, not just answers: the same idea solves many of these questions.",
      "Total questions in this sheet: 123."
    ]
  };

  // --- Interactive Browser Hub State & DOM Rendering ---
  let activeDsaTab = "home"; // home | lessons | visualizers | practice | notes | graphlab
  let visualizerViewMode = "directory"; // directory | topic
  let vizDirSearch = "";
  let lessonViewMode = "directory"; // directory | lesson
  let activeLessonId = null;
  let lessonModuleFilter = "ALL"; // ALL | 1..14
  let lessonLevelFilter = "ALL"; // ALL | BEGINNER | INTERMEDIATE | ADVANCED
  let lessonSearchQuery = "";
  let lessonCodeLang = "c"; // c | cpp | java | python
  let dsaLessonsDataset = null;
  const lessonQuizChoiceById = {};
  const lessonShowPracticeById = {};
  let activeTopicId = "ARRAYS";
  let activeMode = "Insert";
  let steps = buildSteps("ARRAYS", "Insert");
  let stepIdx = 0;
  let timer = null;
  let playSpeedMs = 950;
  let lastValInput = "";
  let lastTargetInput = "";
  let exampleLang = "C";
  let dsaDataset = null;
  let activeNoteTopicId = null;
  let activeNoteDiff = "All";
  let notesSearchQuery = "";
  let notesBookmarkedOnly = false;
  let notesChecklistExpanded = false;
  let notesRunnableLang = "C";
  const noteQuestionLangById = {};
  const vizRunState = {};

  function stopPlay() { if (timer) { clearInterval(timer); timer = null; } }

  function ensureDsaState() {
    if (typeof appState === "undefined") {
      return {
        completedDsaLessonIds: [],
        completedDsaTopicIds: [],
        solvedDsaNumbers: [],
        completedDsaNotesTopicIds: [],
        completedDsaNotesQuestionIds: [],
        bookmarkedDsaNotesQuestionIds: []
      };
    }
    if (!Array.isArray(appState.completedDsaLessonIds)) appState.completedDsaLessonIds = [];
    if (!Array.isArray(appState.completedDsaTopicIds)) appState.completedDsaTopicIds = [];
    if (!Array.isArray(appState.solvedDsaNumbers)) appState.solvedDsaNumbers = [];
    if (!Array.isArray(appState.completedDsaNotesTopicIds)) appState.completedDsaNotesTopicIds = [];
    if (!Array.isArray(appState.completedDsaNotesQuestionIds)) appState.completedDsaNotesQuestionIds = [];
    if (!Array.isArray(appState.bookmarkedDsaNotesQuestionIds)) appState.bookmarkedDsaNotesQuestionIds = [];
    return appState;
  }

  function markTopicExplored(id) {
    const st = ensureDsaState();
    if (id && !st.completedDsaTopicIds.includes(id)) {
      st.completedDsaTopicIds.push(id);
      if (typeof saveAppState === "function") saveAppState();
      if (typeof renderProgressAndProfile === "function") renderProgressAndProfile();
      if (typeof renderHomeStats === "function") renderHomeStats();
    }
  }

  function notifyDsaRouteSync(mode = false) {
    if (typeof window === "undefined") return;
    if (mode === "back" && typeof window.syncPBrainUrlHashBackOrReplace === "function") {
      window.syncPBrainUrlHashBackOrReplace();
    } else if (mode === true && typeof window.syncPBrainUrlHashPush === "function") {
      window.syncPBrainUrlHashPush();
    } else if (typeof window.syncPBrainUrlHash === "function") {
      window.syncPBrainUrlHash();
    }
  }

  function mapNoteLangToCompiler(langKey) {
    const low = String(langKey || "").toLowerCase();
    if (low.includes("py")) return "python";
    if (low.includes("cpp") || low.includes("c++")) return "cpp";
    if (low === "c") return "c";
    return "java";
  }

  function formatLangLabel(langKey) {
    const low = String(langKey || "").toLowerCase();
    if (low === "cpp" || low === "c++") return "C++";
    if (low === "c") return "C";
    if (low.includes("py")) return "Python";
    if (low.includes("java")) return "Java";
    return String(langKey || "").toUpperCase();
  }

  function matchLangEntry(list, desired) {
    if (!Array.isArray(list) || !list.length) return null;
    const target = mapNoteLangToCompiler(desired);
    return list.find(item => mapNoteLangToCompiler(item.language) === target) || list[0];
  }

  function renderProgressStrip() {
    const host = document.getElementById("dsaProgressStripHost");
    if (!host) return;
    const st = ensureDsaState();
    const totalLessons = (dsaLessonsDataset?.lessons || []).length || 100;
    const lessonsDone = st.completedDsaLessonIds.length;
    const totalTopics = TOPIC_ORDER.length;
    const topicsDone = st.completedDsaTopicIds.length;
    const totalProblems = (dsaDataset?.practice || []).length || 37;
    const solvedCount = st.solvedDsaNumbers.length;
    const masteryPct = Math.min(100, Math.round((
      (lessonsDone / Math.max(1, totalLessons)) * 0.45 +
      (topicsDone / Math.max(1, totalTopics)) * 0.25 +
      (solvedCount / Math.max(1, totalProblems)) * 0.30
    ) * 100));

    host.innerHTML = `
      <div class="dsa-mastery-strip">
        <div class="section-head">
          <strong style="font-size:0.82rem;">DSA Mastery: ${masteryPct}% Complete</strong>
          <span class="section-sub" style="font-weight:700;">Lessons: ${lessonsDone}/${totalLessons} • Visualizers: ${topicsDone}/${totalTopics} • Solved: ${solvedCount}/${totalProblems}</span>
        </div>
        <div class="progress-track"><div class="progress-fill" style="width:${masteryPct}%;background:linear-gradient(90deg,#312E81,#4F46E5);"></div></div>
      </div>
    `;
  }

  function renderHomePanel() {
    const host = document.getElementById("dsaHomeHost");
    if (!host) return;
    const st = ensureDsaState();
    const lessonsList = dsaLessonsDataset?.lessons || [];
    const totalLessons = lessonsList.length || 100;
    const totalProblems = (dsaDataset?.practice || []).length || 37;
    const totalNotesTopics = (dsaDataset?.notesTopics || []).length || 13;
    const totalSheetQs = (dsaDataset?.notesQuestions || []).length || 123;
    const topicDocs = dsaDataset?.topics || [];

    const nextLesson = lessonsList.find(l => !st.completedDsaLessonIds.includes(l.id)) || lessonsList[0];
    const nextTopic = TOPIC_ORDER.find(t => !st.completedDsaTopicIds.includes(t.id)) || TOPIC_ORDER[0];
    const nextLessonLabel = nextLesson ? `Continue Lesson #${nextLesson.number}` : `Start ${totalLessons} Lessons`;

    host.innerHTML = `
      <div style="display:flex;flex-direction:column;gap:14px;">
        <div class="course-hero-banner" style="--hero-bg:#312E81;--hero-bg-end:#4F46E5;">
          <div class="course-hero-top">
            <span class="course-hero-pill">Data Structures &amp; Algorithms • 14 Modules</span>
            <span class="course-hero-emblem" aria-hidden="true">DSA</span>
          </div>
          <h2 class="course-hero-title">Master DSA: ${totalLessons} Lessons + Live Visualizers</h2>
          <p class="course-hero-sub">Progress through ${totalLessons} complete lessons across 14 modules with diagrams, C/C++/Java/Python code, practice Qs, MCQ quizzes, ${TOPIC_ORDER.length} animated visualizers, ${totalProblems} problems, and ${totalSheetQs} Blind-75 patterns.</p>
          <div class="course-hero-metrics">
            <span class="course-hero-metric">${totalLessons} Lessons</span>
            <span class="course-hero-metric">14 Modules</span>
            <span class="course-hero-metric">${TOPIC_ORDER.length} Visualizers</span>
            <span class="course-hero-metric">${totalProblems} Problems</span>
          </div>
          <div class="course-hero-cta-row">
            <button class="course-continue-btn" onclick="${nextLesson ? `PBrainDsaViz.openLesson('${escapeHtml(nextLesson.id)}')` : "PBrainDsaViz.setTab('lessons')"}" type="button">▶ ${escapeHtml(nextLessonLabel)}</button>
            <button class="course-hero-ghost-btn" onclick="PBrainDsaViz.setTab('lessons')" type="button">📘 Browse All ${totalLessons} Lessons</button>
          </div>
        </div>

        <div class="course-section-heading"><span>Learning Workspace</span><span class="section-sub">Everything inside the DSA Course Hub</span></div>
        <div class="workspace-tiles-grid">
          <button class="workspace-tile" onclick="PBrainDsaViz.setTab('lessons')" type="button">
            <span class="workspace-tile-icon" style="background:#EEF2FF;color:#4F46E5;">📘</span>
            <span class="workspace-tile-copy">
              <strong class="workspace-tile-title">${totalLessons} Structured Lessons</strong>
              <span class="workspace-tile-sub">${st.completedDsaLessonIds.length}/${totalLessons} done • 14 modules, quizzes &amp; 4-lang code</span>
            </span>
            <span class="workspace-tile-arrow">→</span>
          </button>
          <button class="workspace-tile" onclick="PBrainDsaViz.openTopicVisualizer('${nextTopic.id}')" type="button">
            <span class="workspace-tile-icon" style="background:#EEF2FF;color:#4338CA;">🎬</span>
            <span class="workspace-tile-copy">
              <strong class="workspace-tile-title">${TOPIC_ORDER.length} Visual Topics</strong>
              <span class="workspace-tile-sub">${st.completedDsaTopicIds.length}/${TOPIC_ORDER.length} studied • Interactive dry runs</span>
            </span>
            <span class="workspace-tile-arrow">→</span>
          </button>
          <button class="workspace-tile" onclick="PBrainDsaViz.setTab('practice')" type="button">
            <span class="workspace-tile-icon" style="background:#EEF2FF;color:#4F46E5;">⚡</span>
            <span class="workspace-tile-copy">
              <strong class="workspace-tile-title">${totalProblems} Practice Problems</strong>
              <span class="workspace-tile-sub">${st.solvedDsaNumbers.length}/${totalProblems} solved • C, C++, Java &amp; Python</span>
            </span>
            <span class="workspace-tile-arrow">→</span>
          </button>
          <button class="workspace-tile" onclick="PBrainDsaViz.setTab('notes')" type="button">
            <span class="workspace-tile-icon" style="background:#ECFDF5;color:#047857;">📚</span>
            <span class="workspace-tile-copy">
              <strong class="workspace-tile-title">${totalNotesTopics} Notes &amp; Blind-75</strong>
              <span class="workspace-tile-sub">${totalSheetQs} interview patterns &amp; code</span>
            </span>
            <span class="workspace-tile-arrow">→</span>
          </button>
          <button class="workspace-tile" onclick="PBrainDsaViz.setTab('graphlab')" type="button">
            <span class="workspace-tile-icon" style="background:#FEF3C7;color:#92400E;">🔗</span>
            <span class="workspace-tile-copy">
              <strong class="workspace-tile-title">5 Graph Visual Labs</strong>
              <span class="workspace-tile-sub">BFS, DFS, Dijkstra, Prim &amp; Kruskal</span>
            </span>
            <span class="workspace-tile-arrow">→</span>
          </button>
        </div>

        <div class="card">
          <div class="section-head">
            <div><div class="section-title">15 Interactive Visual Topics</div><div class="section-sub">Click any topic card to launch live animations, custom input dry runs, and 14-section study notes</div></div>
            <span class="diff-badge done">${st.completedDsaTopicIds.length}/${TOPIC_ORDER.length} Studied</span>
          </div>
          <div class="dsa-topic-cards-grid">
            ${TOPIC_ORDER.map((t, idx) => {
              const doc = topicDocs.find(x => x.id === t.id);
              const modes = modesFor(t.id);
              const isDone = st.completedDsaTopicIds.includes(t.id);
              return `
                <button class="quick-tile" style="text-align:left;${isDone ? "border-color:#10B981;" : ""}" onclick="PBrainDsaViz.openTopicVisualizer('${t.id}')" type="button">
                  <div style="display:flex;justify-content:space-between;align-items:center;width:100%;">
                    <span class="tile-badge" style="background:#EFF6FF;color:#1D4ED8;">#${idx + 1}</span>
                    <span class="diff-badge ${isDone ? "done" : ""}">${isDone ? "✓ Studied" : `${modes.length} modes`}</span>
                  </div>
                  <span class="tile-title">${escapeHtml(t.label)}</span>
                  <span class="tile-sub">${escapeHtml((doc && (doc.timeComplexity || doc.definition)) || modes.slice(0, 2).join(" • "))}</span>
                </button>`;
            }).join("")}
          </div>
        </div>
      </div>
    `;
  }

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
    if (!dsaLessonsDataset && typeof PBrainDataLoader !== "undefined" && typeof PBrainDataLoader.loadDsaLessons === "function") {
      try { dsaLessonsDataset = await PBrainDataLoader.loadDsaLessons(); } catch (_) {}
    }
    return dsaDataset;
  }

  function getDsaModulesMeta(lessons) {
    const map = new Map();
    lessons.forEach(l => {
      if (!map.has(l.moduleNumber)) {
        map.set(l.moduleNumber, { number: l.moduleNumber, name: l.module, count: 0 });
      }
      map.get(l.moduleNumber).count++;
    });
    return Array.from(map.values()).sort((a, b) => a.number - b.number);
  }

  function filterDsaLessons(lessons) {
    const q = lessonSearchQuery.trim().toLowerCase();
    return lessons.filter(l => {
      if (lessonModuleFilter !== "ALL" && String(l.moduleNumber) !== String(lessonModuleFilter)) return false;
      if (lessonLevelFilter !== "ALL" && String(l.level || "").toUpperCase() !== String(lessonLevelFilter).toUpperCase()) return false;
      if (q) {
        const hay = `${l.number} ${l.title} ${l.module} ${l.summary} ${(l.keyConcepts || []).join(" ")}`.toLowerCase();
        if (!hay.includes(q)) return false;
      }
      return true;
    });
  }

  function renderLessonDetailHtml(lesson, allLessons, st) {
    const idx = allLessons.findIndex(x => x.id === lesson.id);
    const prevLesson = idx > 0 ? allLessons[idx - 1] : null;
    const nextLesson = idx >= 0 && idx < allLessons.length - 1 ? allLessons[idx + 1] : null;
    const isDone = st.completedDsaLessonIds.includes(lesson.id);
    const chosenQuiz = lessonQuizChoiceById[lesson.id];
    const hasQuizChoice = chosenQuiz !== undefined && chosenQuiz !== null;
    const showAns = !!lessonShowPracticeById[lesson.id];
    const codeText = (lesson.codeExamples && lesson.codeExamples[lessonCodeLang]) || "";
    const langLabels = { c: "C", cpp: "C++", java: "Java", python: "Python" };
    const vizMeta = TOPIC_ORDER.find(t => t.id === lesson.visualizerTopicId);

    const practiceHtml = (lesson.practiceQuestions || []).map((pq, pIdx) => `
      <div class="dsa-l-qa-item">
        <div class="dsa-l-qa-q"><strong>Q${pIdx + 1}:</strong> ${escapeHtml(pq.question)}</div>
        ${showAns ? `<div class="dsa-l-qa-a"><strong>Answer:</strong> ${escapeHtml(pq.answer)}</div>` : ""}
      </div>
    `).join("");

    const quizHtml = lesson.quiz ? `
      <div class="dsa-l-section-card" data-testid="dsa_lesson_quiz">
        <div class="dsa-l-sec-head">
          <h3>Knowledge Check Quiz</h3>
          <span class="diff-badge ${hasQuizChoice ? (chosenQuiz === lesson.quiz.correctIndex ? "done" : "") : ""}">
            ${hasQuizChoice ? (chosenQuiz === lesson.quiz.correctIndex ? "✓ Correct!" : "Try Again") : "1 Question"}
          </span>
        </div>
        <p class="dsa-l-quiz-q">${escapeHtml(lesson.quiz.question)}</p>
        <div class="dsa-l-quiz-options">
          ${(lesson.quiz.options || []).map((opt, oIdx) => {
            const selected = hasQuizChoice && chosenQuiz === oIdx;
            const isCorrect = oIdx === lesson.quiz.correctIndex;
            const cls = hasQuizChoice
              ? (isCorrect ? "is-correct" : (selected ? "is-wrong" : ""))
              : "";
            return `<button class="dsa-l-quiz-opt ${cls}" data-testid="dsa_quiz_opt_${oIdx}" onclick="PBrainDsaViz.selectLessonQuizAnswer('${escapeHtml(lesson.id)}', ${oIdx})" type="button">
              <span class="dsa-l-quiz-letter">${String.fromCharCode(65 + oIdx)}</span>
              <span>${escapeHtml(opt)}</span>
            </button>`;
          }).join("")}
        </div>
        ${hasQuizChoice ? `
          <div class="dsa-l-quiz-feedback ${chosenQuiz === lesson.quiz.correctIndex ? "ok" : "warn"}">
            <strong>${chosenQuiz === lesson.quiz.correctIndex ? "Correct!" : "Not quite."}</strong>
            ${escapeHtml(lesson.quiz.explanation || "")}
          </div>` : ""}
      </div>` : "";

    return `
      <div class="dsa-l-detail-shell" data-testid="dsa_lesson_detail_${escapeHtml(lesson.id)}">
        <div class="dsa-l-detail-topbar">
          <button class="btn btn-outline" data-testid="dsa_lesson_back_btn" onclick="PBrainDsaViz.backToLessonDirectory()" type="button">← Back to ${allLessons.length} Lessons</button>
          <div style="display:flex;gap:8px;flex-wrap:wrap;">
            ${vizMeta ? `<button class="btn btn-outline" onclick="PBrainDsaViz.openTopicVisualizer('${escapeHtml(vizMeta.id)}')" type="button">🎬 Open ${escapeHtml(vizMeta.label)} Visualizer</button>` : ""}
            <button class="btn ${isDone ? "btn-emerald" : "btn-primary"}" data-testid="dsa_lesson_complete_btn" onclick="PBrainDsaViz.toggleLessonCompleted('${escapeHtml(lesson.id)}')" type="button">${isDone ? "✓ Completed" : "Mark Complete"}</button>
          </div>
        </div>

        <div class="dsa-l-hero-card">
          <div class="dsa-l-meta-row">
            <span class="dsa-l-pill">Module ${lesson.moduleNumber} • ${escapeHtml(lesson.module)}</span>
            <span class="dsa-l-pill">Lesson #${lesson.number} of ${allLessons.length}</span>
            <span class="dsa-l-pill level-${escapeHtml(String(lesson.level || "BEGINNER").toLowerCase())}">${escapeHtml(lesson.level || "BEGINNER")}</span>
          </div>
          <h2 class="dsa-l-title">${escapeHtml(lesson.title)}</h2>
          <p class="dsa-l-summary">${escapeHtml(lesson.summary)}</p>
        </div>

        <div class="dsa-l-section-card">
          <h3>1. Beginner-Friendly Explanation &amp; Concept Breakdown</h3>
          <p class="dsa-l-body">${escapeHtml(lesson.detailedExplanation)}</p>
          <ul class="dsa-detail-bullets">${(lesson.keyConcepts || []).map(c => `<li>${escapeHtml(c)}</li>`).join("")}</ul>
        </div>

        <div class="dsa-l-section-card">
          <div class="dsa-l-sec-head">
            <h3>2. Visual Illustration &amp; Interactive Diagram</h3>
            ${vizMeta ? `<button class="top-pill-btn accent" onclick="PBrainDsaViz.openTopicVisualizer('${escapeHtml(vizMeta.id)}')" type="button">Launch Live ${escapeHtml(vizMeta.label)} Visualizer →</button>` : ""}
          </div>
          <pre class="dsa-l-diagram">${escapeHtml(lesson.diagramAscii)}</pre>
          <p class="section-sub" style="margin-top:6px;">${escapeHtml(lesson.diagramCaption || "")}</p>
        </div>

        <div class="dsa-l-grid-2">
          <div class="dsa-l-section-card">
            <h3>3. Real-World Examples</h3>
            <ul class="dsa-detail-bullets">${(lesson.realWorldExamples || []).map(e => `<li>${escapeHtml(e)}</li>`).join("")}</ul>
          </div>
          <div class="dsa-l-section-card">
            <h3>4. Algorithm Steps</h3>
            <ol class="dsa-l-steps">${(lesson.algorithmSteps || []).map(s => `<li>${escapeHtml(s)}</li>`).join("")}</ol>
          </div>
        </div>

        <div class="dsa-l-section-card">
          <h3>5. Pseudocode</h3>
          <pre class="dsa-l-code">${escapeHtml(lesson.pseudocode)}</pre>
        </div>

        <div class="dsa-l-section-card">
          <div class="dsa-l-sec-head">
            <h3>6. Working Code Examples</h3>
            <div style="display:flex;gap:6px;flex-wrap:wrap;align-items:center;">
              ${["c", "cpp", "java", "python"].map(lg => `<button class="chip ${lessonCodeLang === lg ? "active" : ""}" onclick="PBrainDsaViz.setLessonCodeLang('${lg}')" type="button">${langLabels[lg]}</button>`).join("")}
              <button class="top-pill-btn accent" onclick="PBrainDsaViz.openLessonCodeInCompiler('${escapeHtml(lesson.id)}')" type="button">▶ Open in Compiler</button>
            </div>
          </div>
          <pre class="dsa-l-code">${escapeHtml(codeText)}</pre>
        </div>

        <div class="dsa-l-section-card">
          <h3>7. Step-by-Step Code Explanation</h3>
          <ol class="dsa-l-steps">${(lesson.codeExplanation || []).map(s => `<li>${escapeHtml(s)}</li>`).join("")}</ol>
        </div>

        <div class="dsa-l-section-card">
          <h3>8. Time &amp; Space Complexity</h3>
          <div class="dsa-l-complexity-row">
            <div class="dsa-l-cx-box">
              <span class="dsa-l-cx-label">Time Complexity</span>
              <strong class="dsa-l-cx-val">${escapeHtml(lesson.timeComplexity)}</strong>
            </div>
            <div class="dsa-l-cx-box">
              <span class="dsa-l-cx-label">Space Complexity</span>
              <strong class="dsa-l-cx-val">${escapeHtml(lesson.spaceComplexity)}</strong>
            </div>
          </div>
          ${lesson.complexityNote ? `<p class="section-sub" style="margin-top:8px;">${escapeHtml(lesson.complexityNote)}</p>` : ""}
        </div>

        <div class="dsa-l-grid-2">
          <div class="dsa-l-section-card">
            <h3>9. Common Mistakes</h3>
            <ul class="dsa-detail-bullets">${(lesson.commonMistakes || []).map(m => `<li>${escapeHtml(m)}</li>`).join("")}</ul>
          </div>
          <div class="dsa-l-section-card">
            <h3>10. Key Points to Remember</h3>
            <ul class="dsa-detail-bullets">${(lesson.keyPoints || []).map(p => `<li>${escapeHtml(p)}</li>`).join("")}</ul>
          </div>
        </div>

        <div class="dsa-l-section-card">
          <div class="dsa-l-sec-head">
            <h3>11. Practice Questions (${(lesson.practiceQuestions || []).length})</h3>
            <button class="top-pill-btn" onclick="PBrainDsaViz.toggleLessonPracticeAnswers('${escapeHtml(lesson.id)}')" type="button">${showAns ? "Hide Answers" : "Show Answers"}</button>
          </div>
          ${practiceHtml}
        </div>

        ${quizHtml}

        <div class="dsa-l-nav-footer">
          <button class="btn btn-outline" ${prevLesson ? "" : "disabled"} onclick="${prevLesson ? `PBrainDsaViz.openLesson('${escapeHtml(prevLesson.id)}')` : ""}" type="button">← ${prevLesson ? `Lesson #${prevLesson.number}` : "Start"}</button>
          <button class="btn ${isDone ? "btn-emerald" : "btn-primary"}" onclick="PBrainDsaViz.toggleLessonCompleted('${escapeHtml(lesson.id)}')" type="button">${isDone ? "✓ Completed" : "Mark Complete"}</button>
          <button class="btn btn-outline" ${nextLesson ? "" : "disabled"} onclick="${nextLesson ? `PBrainDsaViz.openLesson('${escapeHtml(nextLesson.id)}')` : ""}" type="button">${nextLesson ? `Lesson #${nextLesson.number}` : "Finished"} →</button>
        </div>
      </div>
    `;
  }

  function renderLessonsPanel() {
    const el = document.getElementById("dsaLessonsHost");
    if (!el) return;
    const st = ensureDsaState();
    const lessons = dsaLessonsDataset?.lessons || [];
    if (!lessons.length) {
      el.innerHTML = `<div class="card"><div class="section-title">Loading 100 DSA Lessons...</div><p class="section-sub">Preparing all 14 modules, code examples, diagrams, and quizzes.</p></div>`;
      return;
    }

    if (lessonViewMode === "lesson" && activeLessonId) {
      const activeLesson = lessons.find(x => x.id === activeLessonId) || lessons[0];
      el.innerHTML = renderLessonDetailHtml(activeLesson, lessons, st);
      return;
    }

    const activeEl = typeof document !== "undefined" ? document.activeElement : null;
    const focusId = activeEl && activeEl.id ? activeEl.id : null;
    const focusSelStart = focusId && typeof activeEl.selectionStart === "number" ? activeEl.selectionStart : null;

    const modules = getDsaModulesMeta(lessons);
    const filtered = filterDsaLessons(lessons);
    const doneCount = st.completedDsaLessonIds.length;
    const hasFilter = lessonModuleFilter !== "ALL" || lessonLevelFilter !== "ALL" || !!lessonSearchQuery.trim();
    const useArt = typeof PBrainCLessonArt !== "undefined" && PBrainCLessonArt.renderLessonCardHtml && PBrainCLessonArt.renderSectionHeroHtml;

    const moduleChipsHtml = `
      <div class="dsa-l-module-strip" role="tablist" aria-label="DSA Lesson Modules">
        <button class="chip ${lessonModuleFilter === "ALL" ? "active" : ""}" data-testid="dsa_mod_chip_ALL" onclick="PBrainDsaViz.setLessonModuleFilter('ALL')" type="button">All Modules (${lessons.length})</button>
        ${modules.map(m => `
          <button class="chip ${String(lessonModuleFilter) === String(m.number) ? "active" : ""}" data-testid="dsa_mod_chip_${m.number}" onclick="PBrainDsaViz.setLessonModuleFilter('${m.number}')" type="button">${m.number}. ${escapeHtml(m.name)} (${m.count})</button>
        `).join("")}
      </div>`;

    const levelBarHtml = `
      <div class="dsa-l-filter-row">
        <div class="chip-row">
          ${[
            { k: "ALL", label: "All Levels" },
            { k: "BEGINNER", label: "Beginner" },
            { k: "INTERMEDIATE", label: "Intermediate" },
            { k: "ADVANCED", label: "Advanced" }
          ].map(lv => `<button class="c-lvl-pill ${lessonLevelFilter === lv.k ? "active" : ""}" data-testid="dsa_lvl_pill_${lv.k}" onclick="PBrainDsaViz.setLessonLevelFilter('${lv.k}')" type="button">${lv.label}</button>`).join("")}
        </div>
        <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;">
          <span class="diff-badge done">${doneCount}/${lessons.length} Completed</span>
          ${hasFilter ? `<button class="top-pill-btn" data-testid="dsa_lessons_reset_btn" onclick="PBrainDsaViz.resetLessonFilters()" type="button">Reset Filters</button>` : ""}
        </div>
      </div>`;

    const cardsHtml = filtered.length
      ? (useArt
          ? `<div class="c-lesson-cards-grid" data-testid="dsa_lessons_directory">
              ${filtered.map(l => {
                const done = st.completedDsaLessonIds.includes(l.id);
                return PBrainCLessonArt.renderLessonCardHtml({
                  courseKey: "dsa",
                  item: { id: l.id, title: l.title, topicName: l.module },
                  idx: Math.max(0, l.number - 1),
                  accent: "#4F46E5",
                  badgeText: `MOD ${l.moduleNumber} • #${l.number} • ${l.level}`,
                  title: l.title,
                  isDone: done,
                  dataTestId: `dsa_lesson_card_${l.id}`,
                  dataId: l.id,
                  onClick: `PBrainDsaViz.openLesson('${escapeHtml(l.id)}')`
                });
              }).join("")}
            </div>`
          : `<div class="topics-directory-grid" data-testid="dsa_lessons_directory">
              ${filtered.map(l => {
                const done = st.completedDsaLessonIds.includes(l.id);
                return `<button class="topic-directory-card ${done ? "is-done" : ""}" data-testid="dsa_lesson_card_${escapeHtml(l.id)}" onclick="PBrainDsaViz.openLesson('${escapeHtml(l.id)}')" type="button">
                  <div class="topic-dir-card-top">
                    <span class="topic-dir-num" style="background:${done ? "#059669" : "#4F46E5"};">#${l.number}</span>
                    <span class="diff-badge ${done ? "done" : ""}">${done ? "✓ Done" : escapeHtml(l.level)}</span>
                  </div>
                  <div class="topic-dir-title">${escapeHtml(l.title)}</div>
                  <div class="topic-dir-preview">${escapeHtml(l.summary)}</div>
                </button>`;
              }).join("")}
            </div>`)
      : `<div class="card">
          <div class="section-title">No Matching DSA Lessons</div>
          <p class="section-sub">Adjust your search, module, or difficulty filter to explore all ${lessons.length} lessons.</p>
          <button class="btn btn-outline" style="align-self:flex-start;" onclick="PBrainDsaViz.resetLessonFilters()" type="button">Reset Filters</button>
        </div>`;

    el.innerHTML = `
      <div style="display:flex;flex-direction:column;gap:14px;">
        ${useArt
          ? PBrainCLessonArt.renderSectionHeroHtml({
              testId: "dsa_100_lessons_header",
              badgeText: "DSA • 14 MODULES",
              heading: `Data Structures & Algorithms – ${lessons.length} Lessons`,
              subtitle: `${hasFilter ? `Showing ${filtered.length} of ${lessons.length} lessons • ` : ""}Complete curriculum with diagrams, C/C++/Java/Python code, quizzes & live visualizers (${doneCount}/${lessons.length} completed)`,
              searchId: "dsaLessonSearchInput",
              searchName: "pbrain_dsa_100_lesson_search",
              searchValue: lessonSearchQuery,
              searchPlaceholder: `Search ${lessons.length} DSA lessons...`,
              onSearch: "PBrainDsaViz.setLessonSearch(this.value)",
              hasFilter,
              onReset: "PBrainDsaViz.resetLessonFilters()"
            })
          : `<div class="card">
              <div class="section-title">Data Structures &amp; Algorithms – ${lessons.length} Lessons</div>
              <input class="search-input" id="dsaLessonSearchInput" value="${escapeHtml(lessonSearchQuery)}" placeholder="Search ${lessons.length} DSA lessons..." oninput="PBrainDsaViz.setLessonSearch(this.value)" />
            </div>`}
        <div class="card" style="display:flex;flex-direction:column;gap:10px;">
          ${moduleChipsHtml}
          ${levelBarHtml}
        </div>
        ${cardsHtml}
        <div class="c-lessons-footer-bar">
          <span class="c-lessons-range-pill">${filtered.length ? `1–${filtered.length} of ${lessons.length}` : `0 of ${lessons.length}`}</span>
        </div>
      </div>
    `;

    if (focusId === "dsaLessonSearchInput") {
      const inp = document.getElementById("dsaLessonSearchInput");
      if (inp) {
        inp.focus();
        if (focusSelStart !== null && typeof inp.setSelectionRange === "function") inp.setSelectionRange(focusSelStart, focusSelStart);
      }
    }
  }

  function renderBullets(items) {
    if (!Array.isArray(items) || !items.length) return "";
    return `<ul class="dsa-detail-bullets">${items.map(x => `<li>${escapeHtml(x)}</li>`).join("")}</ul>`;
  }

  function ensureVizRunnerState(topicId, langKey, defaultCode, forceReset) {
    const key = `${topicId}__${langKey}`;
    if (forceReset || !vizRunState[key]) {
      vizRunState[key] = {
        key,
        code: defaultCode || "",
        running: false,
        res: null
      };
    }
    return vizRunState[key];
  }

  function renderVisualizerPanel() {
    const el = document.getElementById("dsaVizHost");
    if (!el) return;
    const st = ensureDsaState();
    const activeEl = typeof document !== "undefined" ? document.activeElement : null;
    const focusId = activeEl && activeEl.id ? activeEl.id : null;
    const focusSelStart = focusId && typeof activeEl.selectionStart === "number" ? activeEl.selectionStart : null;

    if (visualizerViewMode === "directory") {
      const q = vizDirSearch.trim().toLowerCase();
      const filtered = TOPIC_ORDER.filter(t => {
        if (!q) return true;
        const doc = (dsaDataset?.topics || []).find(x => x.id === t.id);
        return `${t.label} ${doc?.definition || ""} ${doc?.introduction || ""}`.toLowerCase().includes(q);
      });
      const doneCount = st.completedDsaTopicIds.length;
      const useArt = typeof PBrainCLessonArt !== "undefined" && PBrainCLessonArt.renderLessonCardHtml && PBrainCLessonArt.renderSectionHeroHtml;
      if (useArt) {
        el.innerHTML = `
          <div style="display:flex;flex-direction:column;gap:14px;">
            ${PBrainCLessonArt.renderSectionHeroHtml({
              testId: "dsa_lessons_header",
              badgeText: "DSA",
              heading: `Data Structures & Algorithms – ${TOPIC_ORDER.length} Topics`,
              subtitle: `${q ? `Showing ${filtered.length} of ${TOPIC_ORDER.length} topics • ` : ""}Interactive visualizers, 14-section guides & multi-language code (${doneCount}/${TOPIC_ORDER.length} studied)`,
              searchId: "dsaVizDirSearchInput",
              searchName: "pbrain_dsa_topic_search",
              searchValue: vizDirSearch,
              searchPlaceholder: `Search ${TOPIC_ORDER.length} DSA topics...`,
              onSearch: "PBrainDsaViz.setVizDirSearch(this.value)",
              hasFilter: !!q,
              onReset: "PBrainDsaViz.setVizDirSearch('')"
            })}
            ${filtered.length ? `
              <div class="c-lesson-cards-grid" data-testid="dsa_topics_directory">
                ${filtered.map((t, idx) => {
                  const origIdx = TOPIC_ORDER.findIndex(x => x.id === t.id);
                  const resolvedIdx = origIdx >= 0 ? origIdx : idx;
                  const done = st.completedDsaTopicIds.includes(t.id);
                  return PBrainCLessonArt.renderLessonCardHtml({
                    courseKey: "dsa",
                    item: { id: t.id, title: t.label, topicName: t.label },
                    idx: resolvedIdx,
                    accent: "#4F46E5",
                    badgeText: `DSA • TOPIC #${resolvedIdx + 1}`,
                    title: t.label,
                    isDone: done,
                    dataTestId: `dsa_topic_card_${t.id}`,
                    dataId: t.id,
                    onClick: `PBrainDsaViz.openTopicVisualizer('${escapeHtml(t.id)}')`
                  });
                }).join("")}
              </div>
              <div class="c-lessons-footer-bar">
                <span class="c-lessons-range-pill">${`1–${filtered.length} of ${TOPIC_ORDER.length}`}</span>
              </div>` : `
              <div class="card">
                <div class="section-title">No Matching DSA Topics</div>
                <p class="section-sub">Clear your search to view all ${TOPIC_ORDER.length} interactive DSA topics.</p>
                <button class="btn btn-outline" style="align-self:flex-start;" onclick="PBrainDsaViz.setVizDirSearch('')" type="button">Reset Filters</button>
              </div>`}
          </div>
        `;
      } else {
        el.innerHTML = `
          <div style="display:flex;flex-direction:column;gap:12px;">
            <div class="card">
              <div class="section-head" style="flex-wrap:wrap;gap:8px;">
                <div>
                  <div class="section-title">Data Structures &amp; Algorithms — All ${TOPIC_ORDER.length} Topics</div>
                  <div class="section-sub">Select any DSA topic to open its full-page learning guide, interactive visualizer &amp; multi-language code runner</div>
                </div>
                <span class="diff-badge done">${doneCount} / ${TOPIC_ORDER.length} Studied</span>
              </div>
              <input class="search-input" id="dsaVizDirSearchInput" style="margin-top:6px;" value="${escapeHtml(vizDirSearch)}" placeholder="Search ${TOPIC_ORDER.length} DSA topics..." oninput="PBrainDsaViz.setVizDirSearch(this.value)" />
            </div>
            <div class="topics-directory-grid" data-testid="dsa_topics_directory">
              ${filtered.map((t, idx) => {
                const doc = (dsaDataset?.topics || []).find(x => x.id === t.id);
                const done = st.completedDsaTopicIds.includes(t.id);
                const modes = modesFor(t.id);
                return `
                  <button class="topic-directory-card ${done ? "is-done" : ""}" data-testid="dsa_topic_card_${escapeHtml(t.id)}" onclick="PBrainDsaViz.openTopicVisualizer('${escapeHtml(t.id)}')" type="button">
                    <div class="topic-dir-card-top">
                      <span class="topic-dir-num" style="background:${done ? "#059669" : "#4F46E5"};">#${idx + 1}</span>
                      <div class="topic-dir-badges">
                        <span class="diff-badge">${modes.length} Modes</span>
                        <span class="diff-badge ${done ? "done" : ""}">${done ? "✓ Studied" : "Open →"}</span>
                      </div>
                    </div>
                    <div class="topic-dir-title">${escapeHtml(t.label)}</div>
                    <div class="topic-dir-preview">${escapeHtml(doc?.definition || doc?.introduction || `${modes.join(" • ")}`)}</div>
                    <div class="topic-dir-meta-pills">
                      <span class="topic-mini-pill">14 Sections</span>
                      <span class="topic-mini-pill plot">Live Animation</span>
                      <span class="topic-mini-pill">C / C++ / Java / Py</span>
                    </div>
                  </button>`;
              }).join("")}
            </div>
          </div>
        `;
      }
      if (focusId === "dsaVizDirSearchInput") {
        const inp = document.getElementById(focusId);
        if (inp) {
          inp.focus();
          if (focusSelStart !== null && typeof inp.setSelectionRange === "function") inp.setSelectionRange(focusSelStart, focusSelStart);
        }
      }
      return;
    }

    const modes = modesFor(activeTopicId);
    if (!modes.includes(activeMode)) activeMode = modes[0] || "";
    const curStep = steps[stepIdx] || steps[0];
    const topicIdx = Math.max(0, TOPIC_ORDER.findIndex(t => t.id === activeTopicId));
    const topicMeta = TOPIC_ORDER[topicIdx] || TOPIC_ORDER[0];
    const prevMeta = topicIdx > 0 ? TOPIC_ORDER[topicIdx - 1] : null;
    const nextMeta = topicIdx < TOPIC_ORDER.length - 1 ? TOPIC_ORDER[topicIdx + 1] : null;
    const topicDoc = (dsaDataset?.topics || []).find(t => t.id === activeTopicId) || null;
    const isTopicDone = st.completedDsaTopicIds.includes(activeTopicId);

    const exList = Array.isArray(topicDoc?.programmingExamples) ? topicDoc.programmingExamples : [];
    const activeEx = matchLangEntry(exList, exampleLang);
    const activeExCompiler = mapNoteLangToCompiler(activeEx?.language || exampleLang);
    const rState = activeEx ? ensureVizRunnerState(activeTopicId, activeExCompiler, activeEx.code || "", false) : null;
    const exOutText = rState && !rState.running && rState.res ? PBrainCompiler.formatResult(rState.res) : "";

    const speedOptions = [
      { ms: 1400, label: "Slow" },
      { ms: 950, label: "Normal" },
      { ms: 500, label: "Fast" }
    ];

    const liveVizBlock = `
      <div class="dsa-detail-section-card" data-testid="dsa_section_visual_demonstration">
        <div class="section-head">
          <div class="dsa-detail-section-title">9. Visual Demonstration</div>
          <span class="diff-badge">${stepIdx + 1} / ${steps.length} Steps</span>
        </div>
        ${topicDoc?.visualDemoCaption ? `<p class="section-sub" style="margin-bottom:6px;">${escapeHtml(topicDoc.visualDemoCaption)}</p>` : ""}
        <div class="chip-row">${modes.map(m => `<button class="chip ${activeMode === m ? "active" : ""}" onclick="PBrainDsaViz.selectMode('${escapeHtml(m)}')" type="button">${escapeHtml(m)}</button>`).join("")}</div>
        <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;margin:8px 0;">
          <input class="search-input" id="dsaVizValInput" style="flex:1;min-width:120px;min-height:38px;" value="${escapeHtml(lastValInput)}" placeholder="Value / N (e.g. 42, PBRAIN, 16)" />
          <input class="search-input" id="dsaVizTargetInput" style="flex:1;min-width:120px;min-height:38px;" value="${escapeHtml(lastTargetInput)}" placeholder="Target key (e.g. 23, 60)" />
          <button class="btn btn-primary" style="min-height:38px;" onclick="PBrainDsaViz.rebuildFromInputs()" type="button">Apply &amp; Reset</button>
        </div>
        <div class="sample-box">
          <div class="section-head"><strong style="font-size:0.88rem;">${escapeHtml(curStep?.stepTitle || "")}</strong></div>
          <p class="section-sub" style="margin:4px 0 8px;">${escapeHtml(curStep?.explanation || "")}</p>
          ${curStep ? renderStepCanvas(curStep) : ""}
          <div style="display:flex;gap:8px;flex-wrap:wrap;align-items:center;justify-content:space-between;margin-top:10px;">
            <div style="display:flex;gap:8px;flex-wrap:wrap;">
              <button class="btn btn-outline" onclick="PBrainDsaViz.prev()" ${stepIdx === 0 ? "disabled" : ""} type="button">← Prev Step</button>
              <button class="btn btn-indigo" onclick="PBrainDsaViz.togglePlay()" type="button">${timer ? "⏸ Pause" : "▶ Auto-Play"}</button>
              <button class="btn btn-outline" onclick="PBrainDsaViz.next()" ${stepIdx >= steps.length - 1 ? "disabled" : ""} type="button">Next Step →</button>
              <button class="btn btn-outline" onclick="PBrainDsaViz.reset()" type="button">↻ Reset</button>
            </div>
            <div class="chip-row" aria-label="Animation Speed">
              <span class="section-sub" style="font-weight:700;">Speed:</span>
              ${speedOptions.map(sp => `<button class="chip ${playSpeedMs === sp.ms ? "active" : ""}" onclick="PBrainDsaViz.setSpeed(${sp.ms})" type="button">${sp.label}</button>`).join("")}
            </div>
          </div>
        </div>
      </div>
    `;

    const fourteenSectionsHtml = topicDoc ? `
      <div class="dsa-detail-section-card" data-testid="dsa_section_introduction">
        <div class="dsa-detail-section-title">1. Introduction</div>
        <p class="dsa-detail-body">${escapeHtml(topicDoc.introduction || "")}</p>
      </div>
      <div class="dsa-detail-section-card" data-testid="dsa_section_definition">
        <div class="dsa-detail-section-title">2. Definition</div>
        <p class="dsa-detail-body">${escapeHtml(topicDoc.definition || "")}</p>
      </div>
      <div class="dsa-detail-section-card" data-testid="dsa_section_features">
        <div class="dsa-detail-section-title">3. Features</div>
        ${renderBullets(topicDoc.features)}
      </div>
      <div class="dsa-detail-section-card" data-testid="dsa_section_types">
        <div class="dsa-detail-section-title">4. Types</div>
        ${renderBullets(topicDoc.types)}
      </div>
      <div class="dsa-detail-section-card" data-testid="dsa_section_advantages">
        <div class="dsa-detail-section-title" style="color:var(--accent-emerald-text);">5. Advantages</div>
        ${renderBullets(topicDoc.advantages)}
      </div>
      <div class="dsa-detail-section-card" data-testid="dsa_section_disadvantages">
        <div class="dsa-detail-section-title" style="color:var(--accent-amber-text);">6. Disadvantages</div>
        ${renderBullets(topicDoc.disadvantages)}
      </div>
      <div class="dsa-detail-section-card" data-testid="dsa_section_applications">
        <div class="dsa-detail-section-title">7. Applications</div>
        ${renderBullets(topicDoc.applications)}
      </div>
      <div class="dsa-detail-section-card" data-testid="dsa_section_working_principle">
        <div class="dsa-detail-section-title">8. Working Principle</div>
        <p class="dsa-detail-body">${escapeHtml(topicDoc.workingPrinciple || "")}</p>
      </div>
      ${liveVizBlock}
      <div class="dsa-detail-section-card" data-testid="dsa_section_algorithm">
        <div class="dsa-detail-section-title">10. Algorithm</div>
        <ol class="dsa-detail-ol">${(topicDoc.algorithmSteps || []).map(line => `<li>${escapeHtml(line)}</li>`).join("")}</ol>
      </div>
      <div class="dsa-detail-section-card" data-testid="dsa_section_pseudocode">
        <div class="dsa-detail-section-title">11. Pseudocode</div>
        <pre class="code-pre">${escapeHtml(String(topicDoc.pseudocode || "").trim())}</pre>
      </div>
      <div class="grid-2">
        <div class="dsa-detail-section-card" data-testid="dsa_section_time_complexity">
          <div class="dsa-detail-section-title" style="color:var(--accent-cyan-text);">12. Time Complexity</div>
          <p class="dsa-complexity-mono">${escapeHtml(topicDoc.timeComplexity || "-")}</p>
        </div>
        <div class="dsa-detail-section-card" data-testid="dsa_section_space_complexity">
          <div class="dsa-detail-section-title" style="color:var(--accent-teal-text);">13. Space Complexity</div>
          <p class="dsa-complexity-mono">${escapeHtml(topicDoc.spaceComplexity || "-")}</p>
        </div>
      </div>
      <div class="dsa-detail-section-card" data-testid="dsa_section_programming_examples">
        <div class="section-head" style="flex-wrap:wrap;gap:8px;">
          <div class="dsa-detail-section-title">14. Interactive Programming Examples &amp; Execution</div>
          <div class="chip-row">
            ${["C", "CPP", "JAVA", "PYTHON"].map(lg => {
              const matched = matchLangEntry(exList, lg);
              const active = activeEx && matched && activeEx.language === matched.language;
              return `<button class="chip ${active ? "active" : ""}" onclick="PBrainDsaViz.setExampleLang('${lg}')" type="button">${formatLangLabel(lg)}</button>`;
            }).join("")}
          </div>
        </div>
        ${activeEx && rState ? `
          <div class="practice-editor-shell" style="margin-top:8px;">
            <div class="practice-editor-head">
              <span>${escapeHtml(topicMeta.label)} • ${escapeHtml(formatLangLabel(activeEx.language))}</span>
              <span class="practice-editor-meta">Editable Topic Sandbox</span>
            </div>
            <textarea id="dsaTopicCodeEditor" class="practice-code-textarea" style="min-height:200px;" spellcheck="false" oninput="PBrainDsaViz.onTopicCodeInput(this.value)">${escapeHtml(rState.code)}</textarea>
          </div>
          <div class="practice-action-row" style="margin-top:8px;">
            <button class="btn btn-primary practice-run-btn" ${rState.running ? "disabled" : ""} onclick="PBrainDsaViz.runTopicExampleInline()" type="button">
              ${rState.running ? `⏳ Running ${escapeHtml(formatLangLabel(activeEx.language))}...` : `▶ Run ${escapeHtml(formatLangLabel(activeEx.language))} Code`}
            </button>
            <button class="btn btn-outline practice-reset-btn" onclick="PBrainDsaViz.resetTopicExampleInline()" type="button">↺ Reset</button>
            <button class="btn btn-outline practice-reset-btn" onclick="PBrainDsaViz.runTopicExample()" type="button">Open in Full Compiler →</button>
          </div>
          ${rState.running ? `<div class="sample-box" style="margin-top:8px;">⏳ Executing ${escapeHtml(formatLangLabel(activeEx.language))} program...</div>` : ""}
          ${rState.res ? `
            <div class="practice-console-card ${rState.res.success ? "is-success" : "is-error"}" style="margin-top:8px;" data-testid="dsa_topic_actual_output">
              <div class="practice-console-head">
                <span class="practice-status-pill ${rState.res.success ? "is-success" : "is-error"}">${rState.res.success ? "✓ Executed Successfully" : "⚠ Execution Error"}</span>
                <span class="practice-console-lang">${escapeHtml(formatLangLabel(activeEx.language))}</span>
              </div>
              <pre class="practice-console-text ${rState.res.success ? "" : "is-error"}">${escapeHtml(exOutText || (rState.res.success ? "(Finished with empty stdout)" : "Execution failed."))}</pre>
              <div id="dsaTopicVisualHost" class="visual-host"></div>
            </div>` : ""}
        ` : `<div class="section-sub">Loading multi-language examples...</div>`}
      </div>
      <button class="btn btn-primary" style="width:100%;min-height:48px;font-weight:800;" onclick="PBrainDsaViz.openPracticeForActiveTopic()" type="button">
        ⚡ Solve ${escapeHtml(topicMeta.label)} Practice Exercises →
      </button>
    ` : liveVizBlock;

    el.innerHTML = `
      <div class="topic-full-page" data-testid="dsa_topic_full_page">
        <div class="topic-nav-bar">
          <div class="topic-nav-left">
            <button class="btn btn-outline" style="min-height:42px;" onclick="PBrainDsaViz.backToTopicDirectory()" type="button">← All ${TOPIC_ORDER.length} Topics</button>
            <div class="topic-nav-crumbs">
              <span class="diff-badge">DSA</span>
              <span class="section-sub" style="font-weight:700;">Topic ${topicIdx + 1} of ${TOPIC_ORDER.length}</span>
            </div>
          </div>
          <div class="topic-nav-actions">
            <button class="btn ${isTopicDone ? "btn-emerald" : "btn-outline"}" style="min-height:42px;" onclick="PBrainDsaViz.toggleTopicStudied('${activeTopicId}')" type="button">${isTopicDone ? "✓ Completed" : "✓ Mark as Completed"}</button>
            <button class="btn btn-outline" style="min-height:42px;" ${!prevMeta ? "disabled" : ""} onclick="PBrainDsaViz.stepVisualizerTopic(-1)" type="button">← Previous Topic</button>
            <button class="btn btn-primary" style="min-height:42px;" ${!nextMeta ? "disabled" : ""} onclick="PBrainDsaViz.stepVisualizerTopic(1)" type="button">Next Topic →</button>
          </div>
        </div>

        <div class="card">
          <div class="section-head" style="flex-wrap:wrap;gap:8px;">
            <div>
              <span class="diff-badge">Complete 14-Section DSA Guide &amp; Live Visualizer</span>
              <h2 class="topic-page-title" style="margin-top:6px;">${topicIdx + 1}. ${escapeHtml(topicMeta.label)}</h2>
            </div>
            <span class="diff-badge ${isTopicDone ? "done" : ""}">${isTopicDone ? "✓ Studied" : "In Study"}</span>
          </div>
        </div>

        ${fourteenSectionsHtml}

        <div class="topic-footer-nav">
          <button class="btn btn-outline" style="min-height:46px;" onclick="PBrainDsaViz.backToTopicDirectory()" type="button">← All ${TOPIC_ORDER.length} Topics</button>
          <div class="topic-footer-center">
            <button class="btn btn-outline" style="min-height:46px;" ${!prevMeta ? "disabled" : ""} onclick="PBrainDsaViz.stepVisualizerTopic(-1)" type="button">← Previous${prevMeta ? `: ${escapeHtml(prevMeta.label)}` : ""}</button>
            <button class="btn ${isTopicDone ? "btn-emerald" : "btn-outline"}" style="min-height:46px;" onclick="PBrainDsaViz.toggleTopicStudied('${activeTopicId}')" type="button">${isTopicDone ? "✓ Completed" : "✓ Mark as Completed"}</button>
            <button class="btn btn-primary" style="min-height:46px;" ${!nextMeta ? "disabled" : ""} onclick="PBrainDsaViz.stepVisualizerTopic(1)" type="button">Next${nextMeta ? `: ${escapeHtml(nextMeta.label)}` : ""} →</button>
          </div>
        </div>
      </div>
    `;

    if (rState && !rState.running && rState.res && !rState.res.isHtmlPreview && typeof PBrainVisuals !== "undefined") {
      const dvh = document.getElementById("dsaTopicVisualHost");
      if (dvh) PBrainVisuals.renderExecutionVisuals(dvh, rState.res);
    }
  }

  function renderNoteQuestionCard(q, st) {
    const langs = Object.keys(q.codeByLanguage || {});
    const chosenLang = (noteQuestionLangById[q.id] && langs.includes(noteQuestionLangById[q.id]))
      ? noteQuestionLangById[q.id]
      : (langs[0] || "");
    const activeCode = chosenLang ? (q.codeByLanguage[chosenLang] || "") : "";
    const isSolved = st.completedDsaNotesQuestionIds.includes(q.id);
    const isBookmarked = st.bookmarkedDsaNotesQuestionIds.includes(q.id);

    return `
      <article class="card dsa-note-q-card ${isSolved ? "is-solved" : ""}" data-testid="dsa_notes_q_${escapeHtml(q.id)}">
        <div class="section-head" style="gap:8px;flex-wrap:wrap;">
          <div style="flex:1;min-width:200px;">
            <div style="font-weight:800;font-size:0.92rem;">#${q.globalNumber} ${escapeHtml(q.title)}</div>
            <div class="section-sub">Pattern: ${escapeHtml(q.keyIdeaPattern || "-")} • Time: ${escapeHtml(q.timeComplexity || "-")} • Space: ${escapeHtml(q.spaceComplexity || "-")}</div>
          </div>
          <div style="display:flex;gap:6px;align-items:center;flex-wrap:wrap;">
            <span class="diff-badge">${escapeHtml(q.difficulty || "")}</span>
            <button class="btn ${isBookmarked ? "btn-indigo" : "btn-outline"}" style="min-height:36px;padding:4px 10px;font-size:0.75rem;" onclick="PBrainDsaViz.toggleNoteQuestionBookmark('${escapeHtml(q.id)}')" type="button">${isBookmarked ? "★ Saved" : "☆ Save"}</button>
            <button class="btn ${isSolved ? "btn-emerald" : "btn-outline"}" style="min-height:36px;padding:4px 10px;font-size:0.75rem;" onclick="PBrainDsaViz.toggleNoteQuestionSolved('${escapeHtml(q.id)}')" type="button">${isSolved ? "✓ Solved" : "Mark Solved"}</button>
          </div>
        </div>
        <p style="font-size:0.82rem;color:var(--text-secondary);">${escapeHtml(q.problemDescription || "")}</p>
        <div class="sample-box" style="font-size:0.78rem;"><strong>Approach:</strong> ${escapeHtml(q.approach || q.explanation || "")}</div>
        ${Array.isArray(q.algorithmSteps) && q.algorithmSteps.length ? `
          <details>
            <summary style="cursor:pointer;font-size:0.78rem;font-weight:700;color:var(--blue);">Step-by-Step Algorithm (${q.algorithmSteps.length} steps)</summary>
            <ol class="dsa-detail-ol" style="margin-top:6px;">${q.algorithmSteps.map(s => `<li>${escapeHtml(s)}</li>`).join("")}</ol>
          </details>
        ` : ""}
        ${(q.sampleInput || q.expectedOutput) ? `
          <div class="sample-box" style="font-size:0.76rem;">
            ${q.sampleInput ? `<div><strong>Sample Input:</strong> <code>${escapeHtml(q.sampleInput)}</code></div>` : ""}
            ${q.expectedOutput ? `<div><strong>Expected Output:</strong> <code>${escapeHtml(q.expectedOutput)}</code></div>` : ""}
          </div>
        ` : ""}
        ${langs.length ? `
          <div style="display:flex;justify-content:space-between;align-items:center;gap:8px;flex-wrap:wrap;">
            <div class="chip-row">
              ${langs.map(lg => `<button class="chip ${chosenLang === lg ? "active" : ""}" onclick="PBrainDsaViz.setNoteQuestionLang('${escapeHtml(q.id)}','${escapeHtml(lg)}')" type="button">${escapeHtml(formatLangLabel(lg))}</button>`).join("")}
            </div>
            <button class="btn btn-primary" style="min-height:36px;font-size:0.76rem;" onclick="PBrainDsaViz.runNoteCode(${q.globalNumber},'${escapeHtml(chosenLang)}')" type="button">▶ Run ${escapeHtml(formatLangLabel(chosenLang))} in Compiler</button>
          </div>
          <pre class="code-pre">${escapeHtml(activeCode)}</pre>
        ` : ""}
      </article>
    `;
  }

  function filterNotesQuestions(qs, topicId, st) {
    const query = notesSearchQuery.trim().toLowerCase();
    return qs.filter(item => {
      const matchTopic = !topicId || item.topicId === topicId;
      const matchDiff = activeNoteDiff === "All" || String(item.difficulty || "").toLowerCase() === activeNoteDiff.toLowerCase();
      const matchBookmark = !notesBookmarkedOnly || st.bookmarkedDsaNotesQuestionIds.includes(item.id);
      const matchQuery = !query ||
        String(item.title || "").toLowerCase().includes(query) ||
        String(item.keyIdeaPattern || "").toLowerCase().includes(query) ||
        String(item.problemDescription || "").toLowerCase().includes(query) ||
        String(item.approach || "").toLowerCase().includes(query) ||
        String(item.globalNumber || "") === query;
      return matchTopic && matchDiff && matchBookmark && matchQuery;
    });
  }

  function renderNotesPanel() {
    const el = document.getElementById("dsaNotesHost");
    if (!el) return;
    if (!dsaDataset) { el.innerHTML = `<div class="card">Loading 13 DSA Notes &amp; 123 Blind75 Sheet questions...</div>`; return; }

    const activeEl = typeof document !== "undefined" ? document.activeElement : null;
    const wasSearchFocused = activeEl && activeEl.id === "dsaNotesSearchInput";
    const selStart = wasSearchFocused ? activeEl.selectionStart : null;

    const st = ensureDsaState();
    const topics = dsaDataset.notesTopics || [];
    const qs = dsaDataset.notesQuestions || [];
    if (!activeNoteTopicId && topics.length) activeNoteTopicId = topics[0].id;
    const topicIdx = Math.max(0, topics.findIndex(t => t.id === activeNoteTopicId));
    const topic = topics[topicIdx] || topics[0];
    const prevTopic = topicIdx > 0 ? topics[topicIdx - 1] : null;
    const nextTopic = topicIdx < topics.length - 1 ? topics[topicIdx + 1] : null;

    const hasGlobalFilter = notesSearchQuery.trim().length > 0 || activeNoteDiff !== "All" || notesBookmarkedOnly;
    const globalMatches = hasGlobalFilter ? filterNotesQuestions(qs, null, st) : [];
    const topicQs = topic ? filterNotesQuestions(qs, topic.id, st) : [];
    const totalDoneQs = st.completedDsaNotesQuestionIds.length;
    const totalDoneTopics = st.completedDsaNotesTopicIds.length;
    const bookmarkedCount = st.bookmarkedDsaNotesQuestionIds.length;
    const progPct = Math.min(100, Math.round((totalDoneQs / Math.max(1, qs.length)) * 100));

    const topicDone = topic ? st.completedDsaNotesTopicIds.includes(topic.id) : false;
    const topicAllQs = topic ? qs.filter(x => x.topicId === topic.id) : [];
    const topicSolvedCount = topicAllQs.filter(x => st.completedDsaNotesQuestionIds.includes(x.id)).length;
    const activeRunnable = topic ? matchLangEntry(topic.runnableExamples || [], notesRunnableLang) : null;

    el.innerHTML = `
      <div style="display:flex;flex-direction:column;gap:12px;">
        <div class="card">
          <div class="section-head" style="flex-wrap:wrap;gap:8px;">
            <div>
              <span class="diff-badge" style="margin-bottom:4px;display:inline-block;">DSA NOTES &amp; INTERVIEW PREPARATION</span>
              <div class="section-title">Most Repeated DSA Interview Questions (${topics.length} Topics • ${qs.length} Qs)</div>
            </div>
            <button class="btn btn-primary iv-touch-btn" data-testid="dsa_open_interview_mcq" onclick="openCampusInterviewCategory('dsa', 'all')" type="button">🧩 DSA Interview MCQs (50 Qs) →</button>
          </div>
          <p style="font-size:0.8rem;color:var(--text-secondary);line-height:1.45;">${escapeHtml(DSA_NOTES_GUIDES.howToUse)}</p>
          <div class="sample-box" style="font-size:0.76rem;color:var(--blue);font-weight:600;margin-top:6px;">${escapeHtml(DSA_NOTES_GUIDES.suggestedOrder)}</div>
        </div>

        <div class="card">
          <div class="section-head">
            <strong style="font-size:0.86rem;">Interview Prep Progress: ${totalDoneQs} / ${qs.length} Questions</strong>
            <span class="section-sub" style="font-weight:700;color:var(--blue);">${totalDoneTopics}/${topics.length} Topics • ${bookmarkedCount} Saved</span>
          </div>
          <div class="progress-track"><div class="progress-fill" style="width:${progPct}%;background:linear-gradient(90deg,#2563EB,#059669);"></div></div>
          <div style="display:flex;gap:8px;margin-top:8px;flex-wrap:wrap;align-items:center;">
            <input class="search-input" id="dsaNotesSearchInput" style="flex:1;min-width:210px;" value="${escapeHtml(notesSearchQuery)}" placeholder="Search ${qs.length} questions, patterns, or topics..." oninput="PBrainDsaViz.setNotesSearch(this.value)" />
            ${notesSearchQuery ? `<button class="btn btn-outline" style="min-height:38px;" onclick="PBrainDsaViz.setNotesSearch('')" type="button">Clear</button>` : ""}
          </div>
          <div class="chip-row" style="margin-top:8px;">
            ${["All", "Easy", "Medium", "Hard"].map(d => `<button class="chip ${activeNoteDiff === d ? "active" : ""}" onclick="PBrainDsaViz.setNoteDiff('${d}')" type="button">${d}</button>`).join("")}
            <button class="chip ${notesBookmarkedOnly ? "active" : ""}" onclick="PBrainDsaViz.toggleNotesBookmarkedOnly()" type="button">★ Bookmarked (${bookmarkedCount})</button>
          </div>
          <div class="h-scroll-chips" style="margin-top:8px;">
            ${topics.map(t => {
              const tDone = st.completedDsaNotesTopicIds.includes(t.id);
              return `<button class="chip ${topic && topic.id === t.id ? "active" : ""}" onclick="PBrainDsaViz.selectNoteTopic('${t.id}')" type="button">${tDone ? "✓ " : ""}${t.order}. ${escapeHtml(t.title)}</button>`;
            }).join("")}
          </div>
        </div>

        ${hasGlobalFilter ? `
          <div class="card">
            <div class="section-head">
              <div class="section-title">Matching Questions (${globalMatches.length})</div>
              <span class="section-sub">Filtered across all ${qs.length} Blind-75 &amp; Sheet problems</span>
            </div>
          </div>
          ${globalMatches.length
            ? globalMatches.map(q => renderNoteQuestionCard(q, st)).join("")
            : `<div class="card"><div class="section-sub">No matching interview questions found. Try clearing your search, difficulty, or bookmark filter.</div></div>`}
        ` : (topic ? `
          <div class="card">
            <div class="section-head" style="flex-wrap:wrap;gap:8px;">
              <div>
                <div class="section-sub" style="color:var(--blue);font-weight:800;">Topic ${topic.order} of ${topics.length} • Solved ${topicSolvedCount}/${topicAllQs.length}</div>
                <div class="section-title">${topic.order}. ${escapeHtml(topic.title)}</div>
                <div class="section-sub">${escapeHtml(topic.subtitle || "")}</div>
              </div>
              <div style="display:flex;gap:6px;flex-wrap:wrap;align-items:center;">
                <button class="btn btn-outline" style="min-height:36px;" ${prevTopic ? "" : "disabled"} onclick="${prevTopic ? `PBrainDsaViz.selectNoteTopic('${prevTopic.id}')` : ""}" type="button">← Prev</button>
                <button class="btn btn-outline" style="min-height:36px;" ${nextTopic ? "" : "disabled"} onclick="${nextTopic ? `PBrainDsaViz.selectNoteTopic('${nextTopic.id}')` : ""}" type="button">Next →</button>
                <button class="btn ${topicDone ? "btn-emerald" : "btn-outline"}" style="min-height:36px;" onclick="PBrainDsaViz.toggleNoteTopicCompleted('${topic.id}')" type="button">${topicDone ? "✓ Topic Completed" : "Mark Topic Completed"}</button>
              </div>
            </div>
            ${Array.isArray(topic.knowBeforeYouStart) && topic.knowBeforeYouStart.length ? `
              <div class="sample-box" style="margin-top:8px;">
                <strong style="color:var(--blue);">Know Before You Start (Checklist)</strong>
                ${renderBullets(topic.knowBeforeYouStart)}
              </div>
            ` : ""}
            ${(topic.diagramType || topic.diagramCaption) ? `
              <div class="explain-box" style="margin-top:8px;"><span>🗺️</span><div><strong>Diagram (${escapeHtml(topic.diagramType || "Concept")}):</strong> ${escapeHtml(topic.diagramCaption || "")}</div></div>
            ` : ""}
            ${topic.introduction ? `<p style="font-size:0.84rem;color:var(--text-secondary);margin-top:8px;"><strong>Introduction:</strong> ${escapeHtml(topic.introduction)}</p>` : ""}
            ${topic.definition ? `<p style="font-size:0.84rem;color:var(--text-secondary);margin-top:4px;"><strong>Definition:</strong> ${escapeHtml(topic.definition)}</p>` : ""}
            ${topic.howItWorks ? `<p style="font-size:0.82rem;color:var(--text-secondary);margin-top:4px;"><strong>How It Works:</strong> ${escapeHtml(topic.howItWorks)}</p>` : ""}
            ${topic.detailedExplanation ? `<p style="font-size:0.82rem;color:var(--text-secondary);margin-top:4px;">${escapeHtml(topic.detailedExplanation)}</p>` : ""}
            ${topic.importantConcepts?.length ? `<div class="sample-box" style="margin-top:6px;"><strong>Important Concepts:</strong>${renderBullets(topic.importantConcepts)}</div>` : ""}
            <div class="grid-2" style="margin-top:6px;">
              ${topic.advantages?.length ? `<div class="sample-box"><strong style="color:var(--accent-emerald-text);">Advantages</strong>${renderBullets(topic.advantages)}</div>` : ""}
              ${topic.applications?.length ? `<div class="sample-box"><strong>Applications</strong>${renderBullets(topic.applications)}</div>` : ""}
            </div>
            ${topic.syntaxSummary ? `<div style="margin-top:6px;"><strong style="font-size:0.78rem;">Syntax Summary</strong><pre class="code-pre">${escapeHtml(topic.syntaxSummary)}</pre></div>` : ""}
            <div class="grid-2" style="margin-top:6px;">
              ${topic.timeComplexity ? `<div class="sample-box"><strong>Time Complexity:</strong> <code>${escapeHtml(topic.timeComplexity)}</code></div>` : ""}
              ${topic.spaceComplexity ? `<div class="sample-box"><strong>Space Complexity:</strong> <code>${escapeHtml(topic.spaceComplexity)}</code></div>` : ""}
            </div>
            ${topic.interviewPrepNotes ? `<div class="explain-box" style="margin-top:6px;"><span>🎯</span><div><strong>Interview Prep Notes:</strong> ${escapeHtml(topic.interviewPrepNotes)}</div></div>` : ""}
            ${Array.isArray(topic.runnableExamples) && topic.runnableExamples.length ? `
              <div class="sample-box" style="margin-top:8px;">
                <div class="section-head" style="flex-wrap:wrap;gap:8px;">
                  <strong>Topic Runnable Example</strong>
                  <div style="display:flex;gap:6px;flex-wrap:wrap;">
                    ${topic.runnableExamples.map(ex => {
                      const active = activeRunnable && activeRunnable.language === ex.language;
                      return `<button class="chip ${active ? "active" : ""}" onclick="PBrainDsaViz.setNotesRunnableLang('${escapeHtml(ex.language)}')" type="button">${escapeHtml(formatLangLabel(ex.language))}</button>`;
                    }).join("")}
                    ${activeRunnable ? `<button class="btn btn-primary" style="min-height:34px;font-size:0.74rem;" onclick="PBrainDsaViz.runTopicRunnableExample()" type="button">▶ Run Example</button>` : ""}
                  </div>
                </div>
                ${activeRunnable ? `
                  <p class="section-sub" style="margin:6px 0;">${escapeHtml(activeRunnable.problemStatement || "")}</p>
                  <pre class="code-pre">${escapeHtml(activeRunnable.sourceCode || "")}</pre>
                  ${(activeRunnable.sampleInput || activeRunnable.expectedOutput) ? `<div class="section-sub" style="margin-top:4px;"><strong>Input:</strong> <code>${escapeHtml(activeRunnable.sampleInput || "(none)")}</code> • <strong>Expected:</strong> <code>${escapeHtml(activeRunnable.expectedOutput || "")}</code></div>` : ""}
                ` : ""}
              </div>
            ` : ""}
          </div>
          <div style="display:flex;flex-direction:column;gap:10px;">
            ${topicQs.map(q => renderNoteQuestionCard(q, st)).join("")}
          </div>
        ` : "")}

        <div class="card" data-testid="dsa_notes_final_checklist_card">
          <div class="section-head" style="cursor:pointer;" onclick="PBrainDsaViz.toggleNotesChecklist()">
            <div class="section-title" style="color:var(--blue);">Final Checklist Before Interviews</div>
            <span class="diff-badge">${notesChecklistExpanded ? "▲ Collapse" : "▼ Expand"}</span>
          </div>
          ${notesChecklistExpanded ? `<div style="margin-top:8px;">${renderBullets(DSA_NOTES_GUIDES.finalChecklist)}</div>` : ""}
        </div>
      </div>
    `;

    if (wasSearchFocused) {
      const inp = document.getElementById("dsaNotesSearchInput");
      if (inp) {
        inp.focus();
        if (selStart !== null) inp.setSelectionRange(selStart, selStart);
      }
    }
  }

  async function initHub() {
    await ensureDataset();
    renderHub();
  }

  function renderHub() {
    renderProgressStrip();
    const lessonsCount = (dsaLessonsDataset?.lessons || []).length || 100;
    const tabsEl = document.getElementById("dsaHubTabs");
    if (tabsEl) {
      tabsEl.innerHTML = [
        { id: "home", label: "Home" },
        { id: "lessons", label: `${lessonsCount} Lessons` },
        { id: "visualizers", label: "15 Visualizers" },
        { id: "practice", label: "37 DSA Practice" },
        { id: "notes", label: "Notes (13) & Blind75 (123)" },
        { id: "graphlab", label: "Java Graph Lab (5)" }
      ].map(t => `<button class="chip ${activeDsaTab === t.id ? "active" : ""}" onclick="PBrainDsaViz.setTab('${t.id}')" type="button">${t.label}</button>`).join("");
    }
    ["home", "lessons", "visualizers", "practice", "notes"].forEach(id => {
      const host = document.getElementById(`dsa-tab-${id}`);
      if (host) host.style.display = activeDsaTab === id ? "block" : "none";
    });
    if (activeDsaTab === "home") renderHomePanel();
    if (activeDsaTab === "lessons") renderLessonsPanel();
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
    async openCourseHome() {
      stopPlay();
      activeDsaTab = "home";
      visualizerViewMode = "directory";
      lessonViewMode = "directory";
      await ensureDataset();
      renderHub();
      notifyDsaRouteSync();
    },
    getDataset: () => dsaDataset,
    getLessonsDataset: () => dsaLessonsDataset,
    getState: () => ({
      activeDsaTab,
      lessonViewMode,
      activeLessonId,
      lessonModuleFilter,
      lessonLevelFilter,
      visualizerViewMode,
      activeTopicId,
      activeMode,
      activeNoteTopicId
    }),
    setTab(t, showDirectory) {
      if (t === "graphlab") { stopPlay(); navigateTo("java-algorithms"); return; }
      activeDsaTab = ["home", "lessons", "visualizers", "practice", "notes"].includes(t) ? t : "home";
      if (activeDsaTab === "lessons" && showDirectory !== false) {
        lessonViewMode = "directory";
      }
      if (activeDsaTab === "visualizers" && showDirectory !== false) {
        visualizerViewMode = "directory";
      }
      if (activeDsaTab === "practice" && showDirectory !== false && typeof setDsaPracticeViewMode === "function") {
        setDsaPracticeViewMode("directory");
      }
      stopPlay();
      renderHub();
      notifyDsaRouteSync(true);
    },
    openLesson(id) {
      stopPlay();
      const lessons = dsaLessonsDataset?.lessons || [];
      const found = lessons.find(l => l.id === id) || lessons[0];
      if (!found) return;
      activeLessonId = found.id;
      lessonViewMode = "lesson";
      activeDsaTab = "lessons";
      const vp = typeof document !== "undefined" ? document.getElementById("mainViewport") : null;
      if (vp) vp.scrollTop = 0;
      renderHub();
      notifyDsaRouteSync(true);
    },
    backToLessonDirectory() {
      stopPlay();
      activeDsaTab = "lessons";
      lessonViewMode = "directory";
      const vp = typeof document !== "undefined" ? document.getElementById("mainViewport") : null;
      if (vp) vp.scrollTop = 0;
      renderHub();
      notifyDsaRouteSync("back");
    },
    setLessonModuleFilter(mod) {
      lessonModuleFilter = mod === undefined || mod === null ? "ALL" : String(mod);
      renderLessonsPanel();
    },
    setLessonLevelFilter(lvl) {
      lessonLevelFilter = lvl ? String(lvl).toUpperCase() : "ALL";
      renderLessonsPanel();
    },
    setLessonSearch(q) {
      lessonSearchQuery = q || "";
      renderLessonsPanel();
    },
    resetLessonFilters() {
      lessonModuleFilter = "ALL";
      lessonLevelFilter = "ALL";
      lessonSearchQuery = "";
      renderLessonsPanel();
    },
    setLessonCodeLang(lg) {
      lessonCodeLang = ["c", "cpp", "java", "python"].includes(lg) ? lg : "c";
      renderLessonsPanel();
    },
    openLessonCodeInCompiler(id) {
      const lesson = (dsaLessonsDataset?.lessons || []).find(l => l.id === id);
      const code = lesson?.codeExamples?.[lessonCodeLang];
      if (code && typeof openCompilerWithCode === "function") {
        openCompilerWithCode(lessonCodeLang, code, "");
      }
    },
    selectLessonQuizAnswer(id, optionIdx) {
      lessonQuizChoiceById[id] = Number(optionIdx);
      renderLessonsPanel();
    },
    toggleLessonPracticeAnswers(id) {
      lessonShowPracticeById[id] = !lessonShowPracticeById[id];
      renderLessonsPanel();
    },
    toggleLessonCompleted(id) {
      const st = ensureDsaState();
      if (st.completedDsaLessonIds.includes(id)) {
        st.completedDsaLessonIds = st.completedDsaLessonIds.filter(x => x !== id);
      } else {
        st.completedDsaLessonIds.push(id);
        if (typeof recordActivity === "function") recordActivity(`Completed DSA Lesson: ${id}`);
      }
      if (typeof saveAppState === "function") saveAppState();
      renderProgressStrip();
      renderLessonsPanel();
    },
    setVizDirSearch(q) {
      vizDirSearch = q || "";
      renderVisualizerPanel();
    },
    backToTopicDirectory() {
      stopPlay();
      activeDsaTab = "visualizers";
      visualizerViewMode = "directory";
      const vp = typeof document !== "undefined" ? document.getElementById("mainViewport") : null;
      if (vp) vp.scrollTop = 0;
      renderHub();
      notifyDsaRouteSync("back");
    },
    stepVisualizerTopic(delta) {
      const idx = Math.max(0, TOPIC_ORDER.findIndex(t => t.id === activeTopicId));
      const nextIdx = Math.max(0, Math.min(TOPIC_ORDER.length - 1, idx + delta));
      if (TOPIC_ORDER[nextIdx]) this.openTopicVisualizer(TOPIC_ORDER[nextIdx].id);
    },
    openTopicVisualizer(id) {
      stopPlay();
      const matchedTopic = TOPIC_ORDER.find(t => t.id.toLowerCase() === String(id || "").trim().toLowerCase());
      activeTopicId = matchedTopic ? matchedTopic.id : (id || "ARRAYS");
      activeMode = modesFor(activeTopicId)[0] || "";
      steps = buildSteps(activeTopicId, activeMode);
      stepIdx = 0;
      visualizerViewMode = "topic";
      activeDsaTab = "visualizers";
      const vp = typeof document !== "undefined" ? document.getElementById("mainViewport") : null;
      if (vp) vp.scrollTop = 0;
      renderHub();
      notifyDsaRouteSync(true);
    },
    toggleTopicStudied(id) {
      const st = ensureDsaState();
      if (st.completedDsaTopicIds.includes(id)) {
        st.completedDsaTopicIds = st.completedDsaTopicIds.filter(x => x !== id);
      } else {
        st.completedDsaTopicIds.push(id);
      }
      if (typeof saveAppState === "function") saveAppState();
      renderProgressStrip();
      renderVisualizerPanel();
    },
    selectTopic(id) {
      this.openTopicVisualizer(id);
    },
    selectMode(m) {
      stopPlay();
      activeMode = m;
      this.rebuildFromInputs();
    },
    setSpeed(ms) {
      playSpeedMs = Number(ms) || 950;
      if (timer) {
        stopPlay();
        this.togglePlay();
      } else {
        renderVisualizerPanel();
      }
    },
    setExampleLang(lg) {
      exampleLang = lg || "C";
      renderVisualizerPanel();
    },
    onTopicCodeInput(val) {
      const topicDoc = (dsaDataset?.topics || []).find(t => t.id === activeTopicId);
      const ex = matchLangEntry(topicDoc?.programmingExamples || [], exampleLang);
      const langKey = mapNoteLangToCompiler(ex?.language || exampleLang);
      const rState = ensureVizRunnerState(activeTopicId, langKey, ex?.code || "", false);
      if (rState) rState.code = val;
    },
    resetTopicExampleInline() {
      const topicDoc = (dsaDataset?.topics || []).find(t => t.id === activeTopicId);
      const ex = matchLangEntry(topicDoc?.programmingExamples || [], exampleLang);
      const langKey = mapNoteLangToCompiler(ex?.language || exampleLang);
      ensureVizRunnerState(activeTopicId, langKey, ex?.code || "", true);
      renderVisualizerPanel();
    },
    async runTopicExampleInline() {
      const topicDoc = (dsaDataset?.topics || []).find(t => t.id === activeTopicId);
      const ex = matchLangEntry(topicDoc?.programmingExamples || [], exampleLang);
      if (!ex) return;
      const langKey = mapNoteLangToCompiler(ex.language || exampleLang);
      const rState = ensureVizRunnerState(activeTopicId, langKey, ex.code || "", false);
      if (!rState || rState.running) return;
      const ed = typeof document !== "undefined" ? document.getElementById("dsaTopicCodeEditor") : null;
      if (ed) rState.code = ed.value;
      rState.running = true;
      rState.res = null;
      renderVisualizerPanel();
      try {
        rState.res = await PBrainCompiler.execute(langKey, rState.code, "");
        if (rState.res && rState.res.success && typeof recordActivity === "function") {
          recordActivity(`Ran DSA ${formatLangLabel(ex.language)} topic example (${activeTopicId})`);
        }
      } catch (e) {
        rState.res = { success: false, stdout: "", stderr: (e && e.message) || String(e), runtimeError: (e && e.message) || String(e) };
      }
      rState.running = false;
      renderVisualizerPanel();
    },
    runTopicExample() {
      const topicDoc = (dsaDataset?.topics || []).find(t => t.id === activeTopicId);
      const ex = matchLangEntry(topicDoc?.programmingExamples || [], exampleLang);
      if (!ex || typeof openCompilerWithCode !== "function") return;
      const langKey = mapNoteLangToCompiler(ex.language || exampleLang);
      const rState = ensureVizRunnerState(activeTopicId, langKey, ex.code || "", false);
      openCompilerWithCode(langKey, (rState && rState.code) || ex.code || "", "");
    },
    openPracticeForActiveTopic() {
      const topicDoc = (dsaDataset?.topics || []).find(t => t.id === activeTopicId);
      const cat = topicDoc?.relatedPracticeCategory || "All";
      if (typeof openDsaCat === "function") openDsaCat(cat);
      else this.setTab("practice");
    },
    rebuildFromInputs() {
      stopPlay();
      const vEl = document.getElementById("dsaVizValInput");
      const tEl = document.getElementById("dsaVizTargetInput");
      if (vEl) lastValInput = vEl.value;
      if (tEl) lastTargetInput = tEl.value;
      steps = buildSteps(activeTopicId, activeMode, lastValInput, lastTargetInput);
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
      }, playSpeedMs);
      renderVisualizerPanel();
    },
    selectNoteTopic(id) {
      activeNoteTopicId = id;
      renderNotesPanel();
      notifyDsaRouteSync(true);
    },
    setNoteDiff(d) { activeNoteDiff = d; renderNotesPanel(); },
    setNotesSearch(q) { notesSearchQuery = q || ""; renderNotesPanel(); },
    toggleNotesBookmarkedOnly() { notesBookmarkedOnly = !notesBookmarkedOnly; renderNotesPanel(); },
    toggleNotesChecklist() { notesChecklistExpanded = !notesChecklistExpanded; renderNotesPanel(); },
    setNotesRunnableLang(lg) { notesRunnableLang = lg || "C"; renderNotesPanel(); },
    setNoteQuestionLang(qId, lg) { noteQuestionLangById[qId] = lg; renderNotesPanel(); },
    toggleNoteTopicCompleted(topicId) {
      const st = ensureDsaState();
      if (st.completedDsaNotesTopicIds.includes(topicId)) {
        st.completedDsaNotesTopicIds = st.completedDsaNotesTopicIds.filter(x => x !== topicId);
      } else {
        st.completedDsaNotesTopicIds.push(topicId);
        if (typeof recordActivity === "function") recordActivity(`Completed DSA Notes Topic: ${topicId}`);
      }
      if (typeof saveAppState === "function") saveAppState();
      renderNotesPanel();
    },
    toggleNoteQuestionSolved(qId) {
      const st = ensureDsaState();
      if (st.completedDsaNotesQuestionIds.includes(qId)) {
        st.completedDsaNotesQuestionIds = st.completedDsaNotesQuestionIds.filter(x => x !== qId);
      } else {
        st.completedDsaNotesQuestionIds.push(qId);
        if (typeof recordActivity === "function") recordActivity(`Solved Blind-75 Sheet Question: ${qId}`);
      }
      if (typeof saveAppState === "function") saveAppState();
      renderNotesPanel();
    },
    toggleNoteQuestionBookmark(qId) {
      const st = ensureDsaState();
      if (st.bookmarkedDsaNotesQuestionIds.includes(qId)) {
        st.bookmarkedDsaNotesQuestionIds = st.bookmarkedDsaNotesQuestionIds.filter(x => x !== qId);
      } else {
        st.bookmarkedDsaNotesQuestionIds.push(qId);
      }
      if (typeof saveAppState === "function") saveAppState();
      renderNotesPanel();
    },
    runTopicRunnableExample() {
      const topics = dsaDataset?.notesTopics || [];
      const topic = topics.find(t => t.id === activeNoteTopicId) || topics[0];
      const ex = matchLangEntry(topic?.runnableExamples || [], notesRunnableLang);
      if (!ex || typeof openCompilerWithCode !== "function") return;
      openCompilerWithCode(mapNoteLangToCompiler(ex.language), ex.sourceCode || "", ex.sampleInput || "");
    },
    runNoteCode(globalNum, langKey) {
      const q = (dsaDataset?.notesQuestions || []).find(x => x.globalNumber === globalNum);
      const code = q?.codeByLanguage?.[langKey];
      if (!code) return;
      if (typeof openCompilerWithCode === "function") openCompilerWithCode(mapNoteLangToCompiler(langKey), code, q.sampleInput || "");
    }
  };
})();

if (typeof module !== "undefined" && module.exports) {
  module.exports = PBrainDsaViz;
}

