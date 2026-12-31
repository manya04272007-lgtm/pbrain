// PBrain Complete Mind Fresh Engine — Exact JS Port of MindFreshBankPart1/2/3.kt (15 Categories, ~1,534 Questions) + Mini-Games
const PBrainMindFresh = (() => {
  const CATEGORIES = [
    { id: "LOGIC_PUZZLES", title: "Logic Puzzles", subtitle: "Deduction, knights, truth & scheduling", accent: "#16A34A" },
    { id: "NUMBER_PUZZLES", title: "Number Puzzles", subtitle: "Digits, divisibility & number tricks", accent: "#2563EB" },
    { id: "MATH_BRAIN_TEASERS", title: "Math Brain Teasers", subtitle: "Rates, clocks, ages & ratios", accent: "#7C3AED" },
    { id: "PATTERN_RECOGNITION", title: "Pattern Recognition", subtitle: "Letter-number & geometric growth", accent: "#0891B2" },
    { id: "RIDDLES", title: "Riddles", subtitle: "Tech, science & clever lateral riddles", accent: "#E11D48" },
    { id: "MEMORY_CHALLENGES", title: "Memory Challenges", subtitle: "Working memory, sequences & match grid", accent: "#4F46E5" },
    { id: "MISSING_NUMBER_PUZZLES", title: "Missing Number Puzzles", subtitle: "Cross grids, triangles & circles", accent: "#D97706" },
    { id: "CODING_LOGIC_PUZZLES", title: "Coding Logic Puzzles", subtitle: "Trace loops, bits, recursion & complexity", accent: "#0F766E" },
    { id: "IQ_CHALLENGES", title: "IQ Challenges", subtitle: "Analogies, directions, calendars & logic", accent: "#9333EA" },
    { id: "DAILY_BRAIN_CHALLENGE", title: "Daily Brain Challenge", subtitle: "Fresh daily timed mix for bonus rewards", accent: "#EA580C" },
    { id: "SEQUENCE_PUZZLES", title: "Sequence Puzzles", subtitle: "Recurrence rules & next-term prediction", accent: "#0284C7" },
    { id: "ODD_ONE_OUT", title: "Odd One Out", subtitle: "Spot the hidden outlier across properties", accent: "#BE123C" },
    { id: "CRITICAL_THINKING", title: "Critical Thinking", subtitle: "Assumptions, flaws, validity & evidence", accent: "#1D4ED8" },
    { id: "MATHEMATICAL_REASONING", title: "Mathematical Reasoning", subtitle: "Bounds, invariants & combinatorics", accent: "#059669" },
    { id: "VISUAL_PUZZLES", title: "Visual Puzzles", subtitle: "3D cubes, grids, mirrors & geometry", accent: "#6D28D9" }
  ];

  // Deterministic seed hash & PRNG matching Kotlin id.hashCode deterministic shuffling
  function hashStr(s) {
    let h = 0;
    for (let i = 0; i < s.length; i++) h = (Math.imul(31, h) + s.charCodeAt(i)) | 0;
    return h;
  }

  function shuffleDeterministic(arr, seedStr) {
    const out = [...arr];
    let s = (hashStr(seedStr) >>> 0) || 1;
    for (let i = out.length - 1; i > 0; i--) {
      s = (Math.imul(1664525, s) + 1013904223) >>> 0;
      const j = s % (i + 1);
      [out[i], out[j]] = [out[j], out[i]];
    }
    return out;
  }

  function numericWrongs(correct, offsets = [-4, 3, 7, -2, 5, 9]) {
    const out = [];
    for (const o of offsets) {
      const v = String(correct + o);
      if (v !== String(correct) && !out.includes(v)) out.push(v);
      if (out.length === 3) break;
    }
    return out;
  }

  function buildMcq(id, category, difficulty, prompt, correctAnswer, wrongAnswers, explanation) {
    const corr = String(correctAnswer).trim();
    const wrongs = [];
    for (const w of wrongAnswers) {
      const wt = String(w).trim();
      if (wt && wt.toLowerCase() !== corr.toLowerCase() && !wrongs.includes(wt)) wrongs.push(wt);
      if (wrongs.length === 3) break;
    }
    let filler = 1;
    while (wrongs.length < 3) {
      const num = /^-?\d+$/.test(corr) ? String(parseInt(corr, 10) + filler * 3 + 1) : `${corr} (alt ${filler})`;
      if (num.toLowerCase() !== corr.toLowerCase() && !wrongs.includes(num)) wrongs.push(num);
      filler++;
    }
    const combined = shuffleDeterministic([corr, ...wrongs], id);
    const correctIndex = Math.max(0, combined.indexOf(corr));
    return { id, category, difficulty, prompt: prompt.trim(), options: combined, correctIndex, explanation: explanation.trim() };
  }

  function diffOf(i) { return i % 3 === 0 ? "Easy" : i % 3 === 1 ? "Medium" : "Hard"; }

  function genLogicPuzzles() {
    const list = [];
    const curated = [
      ["Three switches stand outside a closed room containing 1 incandescent bulb. You enter only once. How do you identify the bulb switch?", "Leave Switch 1 on 5 minutes then turn off, turn Switch 2 on, enter and check light/heat", ["Flip all 3 switches together and guess", "Toggle Switch 1 rapidly 10 times", "Open door with switches half-pressed"], "Heat differentiates Switch 1 (off & warm) from Switch 3 (off & cold), while Switch 2 is lit."],
      ["If all servers in Cluster A run Linux, and Node-4 is in Cluster A, which statement MUST hold?", "Node-4 runs Linux", ["All Linux machines belong to Cluster A", "Node-4 runs Windows", "Cluster A has zero servers"], "Universal membership in Cluster A transfers directly to Node-4."],
      ["You have a 5L jug and a 3L jug with unlimited water. Minimum target state: leave exactly 4L in the 5L jug. Strategy:", "Fill 5L jug -> pour 3L into 3L jug -> empty 3L -> pour 2L -> refill 5L -> top up 3L", ["Fill 3L twice into 5L jug", "Fill both jugs halfway by eye", "Empty both jugs cleanly"], "5 -> 2 leftover -> move 2 into 3L -> pouring 1L from fresh 5L leaves 4L cleanly."],
      ["Knight always tells truth; Knave always lies. X says: 'Y is a Knave.' Y says: 'We are both the same type.' What are X and Y?", "X is a Knight and Y is a Knave", ["Both are Knights", "Both are Knaves", "X is a Knave and Y is a Knight"], "If Y were Knight, both would be Knights, contradicting X calling Y Knave."],
      ["In a race, overtaking the runner currently in 2nd place leaves you in what position?", "2nd place", ["1st place", "3rd place", "Last place"], "You take the 2nd runner's spot—you have not overtaken 1st place yet."],
      ["Five developers (A, B, C, D, E) sit in a row. A is left of B; C is right of D; B is left of D; E is left of A. Who sits in the middle?", "B", ["A", "D", "E"], "Order left to right: E, A, B, D, C — B is middle."],
      ["If statement 'If tests pass, deploy succeeds' is TRUE, and deploy FAILED, what is logically guaranteed?", "Tests did NOT pass", ["Tests still passed", "Deploy succeeded silently", "Staging crashed only"], "Modus Tollens: (P -> Q) and !Q forces !P."],
      ["A farmer must cross a wolf, goat, and cabbage across a river 1 at a time. Which item goes across FIRST?", "The goat", ["The wolf", "The cabbage", "Go empty-handed first"], "Moving the goat leaves wolf + cabbage harmlessly together."]
    ];
    curated.forEach(([q, a, w, e], i) => list.push(buildMcq(`lp_cur_${i}`, "LOGIC_PUZZLES", "Medium", q, a, w, e)));
    const namesSets = [["Arjun", "Bhavna", "Chirag", "Diya", "Eshan"], ["Farah", "Gaurav", "Hina", "Ishan", "Jaya"], ["Kabir", "Lakshmi", "Manav", "Neha", "Omkar"], ["Priya", "Rohan", "Sana", "Tarun", "Uma"]];
    const metrics = ["algorithm runtime", "code clarity score", "memory footprint", "debugging speed", "accuracy score"];
    for (let idx = 0; idx < 92; idx++) {
      const names = namesSets[idx % namesSets.length];
      const ordered = [0, 1, 2, 3, 4].map(k => names[(k + (idx % 5)) % 5]);
      const diff = diffOf(idx);
      if (idx % 4 === 0) {
        const rank = idx % 5, rw = ["1st (highest)", "2nd", "3rd", "4th", "5th (lowest)"][rank];
        list.push(buildMcq(`lp_rank_${idx}`, "LOGIC_PUZZLES", diff, `Rank deduction (#${idx + 1}): Ordered by ${metrics[Math.floor(idx / 4) % 5]}. ${ordered[0]} beats ${ordered[1]}; ${ordered[1]} beats ${ordered[2]}; ${ordered[2]} beats ${ordered[3]}; ${ordered[3]} beats ${ordered[4]}. Who ranks ${rw}?`, ordered[rank], ordered.filter(x => x !== ordered[rank]).slice(0, 3), `Chain: ${ordered.join(" > ")}.`));
      } else if (idx % 4 === 1) {
        const [a, b, c] = ordered, tA = idx % 2 === 0;
        const st = tA ? `${a} always speaks truth. ${b} lies whenever ${a} is right. ${c} agrees with ${b}.` : `${a} is lying today. Anyone agreeing with a liar lies. ${b} says '${a} tells truth', and ${c} contradicts ${b}.`;
        const ans = tA ? `${c} is making a false claim` : `${c} speaks the truth`;
        const wr = tA ? [`${b} and ${c} both speak truth`, `${a} is lying too`, `${b} speaks truth independently`] : [`${b} speaks truth`, `${c} is lying too`, `Both ${a} and ${b} tell the truth`];
        list.push(buildMcq(`lp_truth_${idx}`, "LOGIC_PUZZLES", diff, `Truth-table deduction (#${idx + 1}): ${st} Which holds?`, ans, wr, `Trace truth values consistently -> ${ans}.`));
      } else if (idx % 4 === 2) {
        const days = ["Monday", "Tuesday", "Wednesday", "Thursday"], td = (idx % 3) + 1;
        list.push(buildMcq(`lp_sched_${idx}`, "LOGIC_PUZZLES", diff, `Lab schedule (#${idx + 1}): Runs ${days[0]}-${days[3]} for ${ordered.slice(0, 4).join(", ")}. ${ordered[0]} on ${days[0]}. ${ordered[2]} right after ${ordered[1]}. ${ordered[3]} last on ${days[3]}. Who presents on ${days[td]}?`, ordered[td], ordered.filter((_, i) => i !== td && i < 4).slice(0, 3), `Schedule: ${days.map((d, i) => `${d}=${ordered[i]}`).join(", ")}.`));
      } else {
        list.push(buildMcq(`lp_culprit_${idx}`, "LOGIC_PUZZLES", diff, `Badge puzzle (#${idx + 1}): One of (${ordered.slice(0, 4).join(", ")}) pushed hotfix #${(idx % 6) + 2}, and ONLY ONE tells the truth. ${ordered[0]}: '${ordered[1]} did it'. ${ordered[1]}: '${ordered[3]} did it'. ${ordered[2]}: 'I did not'. ${ordered[3]}: '${ordered[1]} is lying'. Who pushed it?`, ordered[2], [ordered[0], ordered[1], ordered[3]], `Only ${ordered[2]} makes ${ordered[3]}'s statement uniquely truthful.`));
      }
    }
    return list;
  }

  function genNumberPuzzles() {
    const list = [];
    for (let i = 0; i < 102; i++) {
      const diff = diffOf(i);
      if (i % 5 === 0) {
        const a = 12 + (i % 25), b = 5 + ((i * 3) % 14), big = Math.max(a, b);
        list.push(buildMcq(`np_sp_${i}`, "NUMBER_PUZZLES", diff, `Two positive integers sum to ${a + b} and multiply to ${a * b}. What is the LARGER integer?`, big, numericWrongs(big), `${a} + ${b} = ${a + b} and ${a} * ${b} = ${a * b}.`));
      } else if (i % 5 === 1) {
        const d1 = (i % 7) + 2, d2 = ((i + 3) % 7) + 1, num = d1 * 10 + d2, rev = d2 * 10 + d1;
        list.push(buildMcq(`np_rev_${i}`, "NUMBER_PUZZLES", diff, `Two-digit number has digit sum ${d1 + d2}. Subtracting reversed digits gives ${num - rev}. Original number?`, num, [rev, num + 9, Math.max(10, num - 9)], `9(a-b) = ${num - rev} -> ${num}.`));
      } else if (i % 5 === 2) {
        const mb = [7, 9, 11, 13][i % 4], mult = 10 + (i % 18), rem = (i % (mb - 1)) + 1, tgt = mult * mb + rem, ans = mb - rem;
        list.push(buildMcq(`np_div_${i}`, "NUMBER_PUZZLES", diff, `Smallest positive integer to ADD to ${tgt} so result divides evenly by ${mb}?`, ans, numericWrongs(ans, [1, 2, -1, 3, 4]).filter(x => parseInt(x, 10) > 0), `${tgt} % ${mb} = ${rem}; add ${ans}.`));
      } else if (i % 5 === 3) {
        const n = (i % 15) + 4;
        list.push(buildMcq(`np_cons_${i}`, "NUMBER_PUZZLES", diff, `Sum of 3 consecutive integers is ${3 * n}. SMALLEST of the three?`, n - 1, numericWrongs(n - 1, [1, 2, -2, 3]), `Middle = ${n}, so ${n - 1}, ${n}, ${n + 1}.`));
      } else {
        const baseVal = (i % 30) + 15, c = (i % 7) + 3, ans = baseVal + c;
        list.push(buildMcq(`np_sq_${i}`, "NUMBER_PUZZLES", diff, `Add ${baseVal} to positive square root of ${c * c}:`, ans, numericWrongs(ans), `sqrt(${c * c})=${c}, ${baseVal}+${c}=${ans}.`));
      }
    }
    return list;
  }

  function genMathTeasers() {
    const list = [];
    for (let i = 0; i < 102; i++) {
      const diff = diffOf(i);
      if (i % 5 === 0) {
        const p = (i % 14) + 5, hs = p * (p - 1) / 2;
        list.push(buildMcq(`mbt_hs_${i}`, "MATH_BRAIN_TEASERS", diff, `Meetup of ${p} students: each shakes hands with every other once. Total handshakes?`, hs, numericWrongs(hs, [-p, p, -5, 5]), `n*(n-1)/2 = ${hs}.`));
      } else if (i % 5 === 1) {
        const h = (i % 11) + 1, m = [10, 20, 30, 40][i % 4];
        const raw = Math.abs(30 * h + 0.5 * m - 6 * m), ang = Math.floor(Math.min(raw, 360 - raw));
        list.push(buildMcq(`mbt_clk_${i}`, "MATH_BRAIN_TEASERS", diff, `Smaller angle between clock hands at ${h}:${m}?`, `${ang}°`, [`${(ang + 15) % 180}°`, `${Math.abs(ang - 10)}°`, `${(ang + 30) % 180}°`], `Hour=${30 * h + m / 2}°, Minute=${6 * m}° -> ${ang}°.`));
      } else if (i % 5 === 2) {
        const child = 8 + (i % 10), parent = child + 24 + (i % 6), y = parent - 2 * child, tY = Math.abs(y);
        const txt = y >= 0 ? `Mentor is ${parent} yrs old and student is ${child}. In how many years will mentor be TWICE student's age?` : `Mentor is ${parent} and student is ${child}. Years ago mentor was twice student's age?`;
        list.push(buildMcq(`mbt_age_${i}`, "MATH_BRAIN_TEASERS", diff, txt, `${tY} years`, [`${tY + 2} years`, `${Math.max(1, tY - 2)} years`, `${tY + 5} years`], `Age gap ${parent - child} -> ${tY} years.`));
      } else if (i % 5 === 3) {
        const tot = 100 + (i % 25) * 10, dc = 80 + (i % 10) * 10, ball = (tot - dc) / 2;
        list.push(buildMcq(`mbt_cost_${i}`, "MATH_BRAIN_TEASERS", diff, `Notebook + pen cost ${tot} units. Notebook costs ${dc} MORE than pen. Pen cost?`, ball, [tot - dc, ball + 10, ball + 5], `2p + ${dc} = ${tot} -> p = ${ball}.`));
      } else {
        const s1 = 30 + (i % 4) * 10, s2 = s1 * 2, avg = Math.floor((2 * s1 * s2) / (s1 + s2));
        list.push(buildMcq(`mbt_spd_${i}`, "MATH_BRAIN_TEASERS", diff, `Drive at ${s1} km/h and return same route at ${s2} km/h. Average speed?`, `${avg} km/h`, [`${(s1 + s2) / 2} km/h`, `${avg + 4} km/h`, `${Math.max(10, avg - 4)} km/h`], `Harmonic mean 2*v1*v2/(v1+v2) = ${avg} km/h.`));
      }
    }
    return list;
  }

  function genPatternRecognition() {
    const list = [];
    for (let i = 0; i < 102; i++) {
      const diff = diffOf(i);
      if (i % 4 === 0) {
        const step = (i % 4) + 2, sc = 65 + (i % 6), n0 = 2 + (i % 5), ns = 3 + (i % 4);
        const c = k => String.fromCharCode(sc + step * k);
        const ans = `${c(3)}${n0 + ns * 3}`;
        list.push(buildMcq(`pat_alpha_${i}`, "PATTERN_RECOGNITION", diff, `Alphanumeric pattern: ${c(0)}${n0}, ${c(1)}${n0 + ns}, ${c(2)}${n0 + ns * 2}, ?`, ans, [`${String.fromCharCode(sc + step * 3 + 1)}${n0 + ns * 3}`, `${c(3)}${n0 + ns * 3 + 2}`, `${String.fromCharCode(sc + step * 2 + 1)}${n0 + ns * 4}`], `+${step} letters, +${ns} number -> ${ans}.`));
      } else if (i % 4 === 1) {
        const base = (i % 7) + 2, off = (i % 5) + 1, t1 = base, t2 = t1 * 2 + off, t3 = t2 * 2 + off, t4 = t3 * 2 + off;
        list.push(buildMcq(`pat_mult_${i}`, "PATTERN_RECOGNITION", diff, `Hidden growth pattern: ${t1}, ${t2}, ${t3}, ?`, t4, numericWrongs(t4, [-off, off, 3, -3]), `Rule: cur*2+${off} -> ${t4}.`));
      } else if (i % 4 === 2) {
        const k = (i % 8) + 3, t5 = 25 * k;
        list.push(buildMcq(`pat_sqscale_${i}`, "PATTERN_RECOGNITION", diff, `Scaled squares: ${k}, ${4 * k}, ${9 * k}, ${16 * k}, ?`, t5, numericWrongs(t5, [-k, k, -5, 10]), `${k} * 5^2 = ${t5}.`));
      } else {
        const a = (i % 5) + 4, b = (i % 4) + 2, p4 = (a + 3) * (b + 3);
        list.push(buildMcq(`pat_rect_${i}`, "PATTERN_RECOGNITION", diff, `Factor pattern: ${a}*${b}=${a * b}, ${a + 1}*${b + 1}=${(a + 1) * (b + 1)}, ${a + 2}*${b + 2}=${(a + 2) * (b + 2)}. Term #4?`, p4, numericWrongs(p4, [-4, 4, -2, 6]), `${a + 3}*${b + 3}=${p4}.`));
      }
    }
    return list;
  }

  function genRiddles() {
    const list = [];
    const cur = [
      ["I have keys with no locks, space without rooms, and you can enter yet never step inside. What am I?", "A Keyboard", ["A Database Trigger", "A Router Cable", "A Monitor Stand"], "Keyboards have Enter, Spacebar, and keys!"],
      ["I always start at 0 in C/Java/Python, and stepping one past my limit causes chaos. What am I?", "An Array Index", ["A Boolean Flag", "A Constant Literal", "A Garbage Collector"], "Zero-based array indexing."],
      ["The more you take away from me, the larger I become. What am I?", "A Hole", ["A Stack Frame", "A Mountain Peak", "A Hard Drive"], "Removing dirt makes a hole bigger."],
      ["I speak without a mouth and hear without ears. I have no body, yet come alive with wind. What am I?", "An Echo", ["A Compass", "A Thermometer", "A Firewall"], "Sound waves reflect back as an echo."],
      ["I follow you in the sun, vanish in pitch darkness, and cannot be picked up. What am I?", "Your Shadow", ["An Algorithm", "A Mirror", "A Cache Line"], "Opaque object blocks light."],
      ["What is so fragile that merely saying its name breaks it?", "Silence", ["A Glass Server", "A Light Bulb", "A Promise"], "Speaking breaks silence."],
      ["What has cities, mountains, and water, yet zero people, trees, or fish?", "A Map", ["A Binary Tree", "A Globe Factory", "A Weather Radar"], "Symbolic geography."],
      ["Why did the developer leave the restaurant right after checking the menu?", "Because they didn't get arrays (a raise)", ["Soup was recursive", "No Wi-Fi", "Forgot semicolons"], "Classic pun."],
      ["I contain hundreds of branches yet grow zero leaves or bark. Developers merge onto me daily. What am I?", "A Git Repository", ["A River Delta", "A Solar Panel", "A Coral Reef"], "Git tracks branches and commits."],
      ["Which English word sounds the same even after removing 4 of its 5 letters?", "Queue", ["Stack", "Float", "Print"], "'Queue' stripped of 'ueue' is 'Q'."],
      ["I compress huge secrets into one-way fingerprints that can never be reversed cleanly. What am I?", "A Cryptographic Hash Function", ["An Encryption Key", "A Zip Archive", "A Loop Counter"], "SHA-256 produces irreversible digests."]
    ];
    cur.forEach(([q, a, w, e], i) => list.push(buildMcq(`rid_cur_${i}`, "RIDDLES", "Easy", q, a, w, e)));
    const concepts = [
      ["Stack", "LIFO data structure where the last item pushed is popped first", ["Queue", "Hash Set", "Linked List"]],
      ["Queue", "FIFO lineup where earliest arriving item is served first", ["Binary Heap", "Stack", "Trie"]],
      ["Binary Search", "Halves sorted search space every comparison in O(log N)", ["Linear Scan", "Bubble Sort", "DFS"]],
      ["Compiler", "Translates source code files into machine instructions before run", ["RAM Module", "DNS Resolver", "Display Driver"]],
      ["Pointer / Reference", "Stores memory address of another value", ["Literal Int", "Print Call", "Comment"]],
      ["Recursion", "Solves tasks by calling a smaller instance down to base case", ["Iteration Only", "Hashing", "Multiplexing"]],
      ["DNS", "Phonebook turning domain names into IP addresses", ["CSS Stylesheet", "GPU Shader", "L1 Cache"]],
      ["Mutex Lock", "Allows only one thread into a critical section at a time", ["Broadcast Radio", "Hash Collision", "Float Overflow"]],
      ["Firewall", "Inspects network traffic deciding which packets pass or drop", ["Text Editor", "Battery Gauge", "Touchscreen"]],
      ["Garbage Collector", "Automatically sweeps unreachable heap objects at runtime", ["Syntax Checker", "Font Renderer", "Mouse Driver"]]
    ];
    const tones = ["CS Riddle — What am I?", "Developer Logic Clue:", "Tech Mind Twister:", "Engineering Riddle:"];
    let g = 0;
    while (list.length < 104) {
      const [ans, clue, w] = concepts[g % concepts.length];
      list.push(buildMcq(`rid_gen_${g}`, "RIDDLES", diffOf(g), `${tones[(g / concepts.length | 0) % tones.length]} (#${g + 1}) ${clue}.`, ans, w, `Matches ${ans}: ${clue}.`));
      g++;
    }
    return list;
  }

  function genMemoryChallenges() {
    const list = [];
    const pool = ["Binary", "Vertex", "Kotlin", "Lambda", "Matrix", "Packet", "Thread", "Kernel", "Tensor", "Vector", "Socket", "Signal"];
    for (let i = 0; i < 102; i++) {
      const diff = diffOf(i);
      if (i % 4 === 0) {
        const len = 5 + (i % 3), digits = Array.from({ length: len }, (_, k) => ((i * 7 + k * 3) % 9) + 1), pos = (i % len) + 1, ans = digits[len - pos];
        list.push(buildMcq(`mem_rev_${i}`, "MEMORY_CHALLENGES", diff, `Working Memory (#${i + 1}): Reverse [${digits.join("-")}]. What is digit #${pos} from LEFT?`, ans, numericWrongs(ans, [1, 2, -1, 3]).filter(x => +x >= 1 && +x <= 9), `Reversed: [${[...digits].reverse().join("-")}], pos ${pos} = ${ans}.`));
      } else if (i % 4 === 1) {
        const sub = [0, 1, 2, 3].map(k => pool[(i + k * 3) % pool.length]), sorted = [...sub].sort(), pr = i % 4, rl = ["1st", "2nd", "3rd", "4th"][pr];
        list.push(buildMcq(`mem_sort_${i}`, "MEMORY_CHALLENGES", diff, `Sort [${sub.join(", ")}] alphabetically. Which word is ${rl}?`, sorted[pr], sub.filter(w => w !== sorted[pr]).slice(0, 3), `Sorted: ${sorted.join(" < ")}.`));
      } else if (i % 4 === 2) {
        const s = (i % 9) + 3, add = (i % 5) + 4, mul = (i % 2) + 2, sub = (i % 4) + 1, res = (s + add) * mul - sub;
        list.push(buildMcq(`mem_chain_${i}`, "MEMORY_CHALLENGES", diff, `Register Trace (#${i + 1}): Start ${s}, +${add}, *${mul}, -${sub}. Final value?`, res, numericWrongs(res), `(${s}+${add})*${mul}-${sub} = ${res}.`));
      } else {
        const w1 = pool[i % pool.length], w2 = pool[(i + 1) % pool.length], cnt = w1.length + w2.length;
        list.push(buildMcq(`mem_len_${i}`, "MEMORY_CHALLENGES", diff, `Dual-Focus Recall (#${i + 1}): Pair '${w1}', '${w2}'. Combined letter count?`, cnt, numericWrongs(cnt, [-2, -1, 1, 2]), `${w1.length} + ${w2.length} = ${cnt}.`));
      }
    }
    return list;
  }

  function genMissingNumbers() {
    const list = [];
    for (let i = 0; i < 102; i++) {
      const diff = diffOf(i);
      if (i % 4 === 0) {
        const a = (i % 8) + 2, b = (i % 6) + 3, c = (i % 7) + 4, d = (i % 5) + 2, e = (i % 6) + 5, f = (i % 4) + 3, miss = e * f + 1;
        list.push(buildMcq(`mn_tri_${i}`, "MISSING_NUMBER_PUZZLES", diff, `Triangle Rule (#${i + 1}): (${a}, ${b} -> ${a * b + 1}), (${c}, ${d} -> ${c * d + 1}), (${e}, ${f} -> ?). Find '?':`, miss, numericWrongs(miss), `left*right + 1 = ${miss}.`));
      } else if (i % 4 === 1) {
        const rs = 24 + (i % 15) * 2, v1 = (i % 9) + 4, v2 = (i % 7) + 5, miss = rs - v1 - v2;
        list.push(buildMcq(`mn_grid_${i}`, "MISSING_NUMBER_PUZZLES", diff, `Magic Row (#${i + 1}): Rows sum to ${rs}. Row [${v1}, ?, ${v2}]: find '?':`, miss, numericWrongs(miss), `${rs} - (${v1}+${v2}) = ${miss}.`));
      } else if (i % 4 === 2) {
        const x1 = (i % 6) + 2, y1 = (i % 5) + 3, x3 = x1 + 2, y3 = y1 + 2, miss = x3 * x3 + y3;
        list.push(buildMcq(`mn_sq_${i}`, "MISSING_NUMBER_PUZZLES", diff, `Circle Center (#${i + 1}): (${x1},${y1}->${x1 * x1 + y1}), (${x1 + 1},${y1 + 1}->${(x1 + 1) ** 2 + y1 + 1}), (${x3},${y3}->?). Find '?':`, miss, numericWrongs(miss), `top^2 + bottom = ${miss}.`));
      } else {
        const a = (i % 9) + 6, b = (i % 5) + 2, m = a + 5, n = b + 2, miss = m * 2 - n;
        list.push(buildMcq(`mn_cross_${i}`, "MISSING_NUMBER_PUZZLES", diff, `Cross-Bar (#${i + 1}): [${a}|${b}->${a * 2 - b}], [${a + 3}|${b + 1}->${(a + 3) * 2 - (b + 1)}], [${m}|${n}->?]. Find '?':`, miss, numericWrongs(miss), `(Left*2)-Right = ${miss}.`));
      }
    }
    return list;
  }

  function genCodingLogic() {
    const list = [];
    for (let i = 0; i < 102; i++) {
      const diff = diffOf(i);
      if (i % 5 === 0) {
        const n = (i % 8) + 4, st = (i % 3) + 1; let sum = 0;
        for (let x = st; x < st + n; x++) if (x % 2 === 0) sum += x;
        list.push(buildMcq(`cl_loop_${i}`, "CODING_LOGIC_PUZZLES", diff, `Trace Python (#${i + 1}): s=0; for x in range(${st}, ${st + n}): if x%2==0: s+=x; print(s)`, sum, numericWrongs(sum, [-2, 2, 4, -4]).map(x => String(Math.max(0, +x))), `Even numbers in [${st},${st + n}) sum to ${sum}.`));
      } else if (i % 5 === 1) {
        const a = (i % 12) + 5, b = (i % 7) + 2, r = a & b;
        list.push(buildMcq(`cl_bit_${i}`, "CODING_LOGIC_PUZZLES", diff, `Bitwise AND (#${i + 1}): What is (${a} & ${b})?`, r, [a | b, a ^ b, a + b], `${a} & ${b} = ${r}.`));
      } else if (i % 5 === 2) {
        const k = (i % 6) + 3; const f = v => (v <= 1 ? 1 : v + f(v - 2)); const ans = f(k);
        list.push(buildMcq(`cl_rec_${i}`, "CODING_LOGIC_PUZZLES", diff, `Recursion (#${i + 1}): def f(n): return 1 if n<=1 else n+f(n-2). Output of f(${k})?`, ans, numericWrongs(ans), `f(${k}) = ${ans}.`));
      } else if (i % 5 === 3) {
        const x = (i % 9) + 2, sh = (i % 3) + 1, ans = x << sh;
        list.push(buildMcq(`cl_shl_${i}`, "CODING_LOGIC_PUZZLES", diff, `Left Shift (#${i + 1}): What does ${x} << ${sh} produce?`, ans, [x + sh, x * sh, ans + x], `${x} * 2^${sh} = ${ans}.`));
      } else {
        const mn = (i % 6) + 5, raw = (i % 20) + 17, ans = Math.floor(raw / mn) + (raw % mn);
        list.push(buildMcq(`cl_divmod_${i}`, "CODING_LOGIC_PUZZLES", diff, `In Python (#${i + 1}): what is (${raw} // ${mn}) + (${raw} % ${mn})?`, ans, numericWrongs(ans), `${Math.floor(raw / mn)} + ${raw % mn} = ${ans}.`));
      }
    }
    return list;
  }

  function genIqChallenges() {
    const list = [], wk = ["Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"], wds = ["CODE", "DATA", "NODE", "HASH", "BYTE", "SORT"];
    for (let i = 0; i < 102; i++) {
      const diff = diffOf(i);
      if (i % 4 === 0) {
        const n = (i % 7) + 3, e = (i % 6) + 4;
        list.push(buildMcq(`iq_dir_${i}`, "IQ_CHALLENGES", diff, `Direction IQ (#${i + 1}): Walk ${n} km North, turn right ${e} km East, turn right ${n} km South. Distance & direction from start?`, `${e} km East`, [`${n + e} km North`, `${e} km West`, `${e + n} km South`], `North/South cancel leaving ${e} km East.`));
      } else if (i % 4 === 1) {
        const s = i % 7, da = (i % 45) + 10, res = wk[(s + da) % 7];
        list.push(buildMcq(`iq_cal_${i}`, "IQ_CHALLENGES", diff, `Calendar IQ (#${i + 1}): Today is ${wk[s]}. Day after ${da} days?`, res, wk.filter(d => d !== res).slice(0, 3), `${da} % 7 = ${da % 7} days ahead -> ${res}.`));
      } else if (i % 4 === 2) {
        const a = (i % 8) + 2, b = a * a + a, c = a + 3, ans = c * c + c;
        list.push(buildMcq(`iq_ana_${i}`, "IQ_CHALLENGES", diff, `Number Analogy (#${i + 1}): ${a} : ${b} :: ${c} : ?`, ans, numericWrongs(ans), `n -> n^2 + n => ${c}^2 + ${c} = ${ans}.`));
      } else {
        const sh = (i % 4) + 1, w = wds[i % wds.length], tw = wds[(i + 1) % wds.length];
        const enc = s => [...s].map(ch => String.fromCharCode(65 + ((ch.charCodeAt(0) - 65 + sh) % 26))).join("");
        const ans = enc(tw);
        list.push(buildMcq(`iq_cipher_${i}`, "IQ_CHALLENGES", diff, `Cipher IQ (#${i + 1}): '${w}' -> '${enc(w)}'. How is '${tw}' encoded?`, ans, [[...tw].reverse().join(""), tw, w], `Caesar shift +${sh} -> ${ans}.`));
      }
    }
    return list;
  }

  function genDailyChallenge() {
    const list = [];
    for (let i = 0; i < 102; i++) {
      const diff = diffOf(i);
      if (i % 3 === 0) {
        const n = (i % 12) + 8, sum = n * (n + 1) / 2;
        list.push(buildMcq(`dbc_sum_${i}`, "DAILY_BRAIN_CHALLENGE", diff, `Daily Sprint (#${i + 1}): Sum 1..${n}:`, sum, numericWrongs(sum, [-n, n, 2, -2]), `n*(n+1)/2 = ${sum}.`));
      } else if (i % 3 === 1) {
        const base = (i % 5) + 3, avg = base + 6;
        list.push(buildMcq(`dbc_avg_${i}`, "DAILY_BRAIN_CHALLENGE", diff, `Daily Sprint (#${i + 1}): Average of [${base}, ${base + 4}, ${base + 8}, ${base + 12}]?`, avg, numericWrongs(avg, [-2, 2, 4]), `Middle mean = ${avg}.`));
      } else {
        const items = (i % 9) + 12, probes = Math.ceil(Math.log2(items));
        list.push(buildMcq(`dbc_bs_${i}`, "DAILY_BRAIN_CHALLENGE", diff, `Daily Sprint (#${i + 1}): Worst-case Binary Search probes on ${items} sorted items?`, `${probes} comparisons`, [`${probes + 3} comparisons`, `${Math.floor(items / 2)} comparisons`, `${Math.max(1, probes - 1)} comparisons`], `ceil(log2(${items})) = ${probes}.`));
      }
    }
    return list;
  }

  function genSequences() {
    const list = [];
    for (let i = 0; i < 102; i++) {
      const diff = diffOf(i);
      if (i % 4 === 0) {
        const a = (i % 8) + 2, b = (i % 6) + 3, s = [a, b, a + b, a + 2 * b, 2 * a + 3 * b], nxt = s[3] + s[4];
        list.push(buildMcq(`seq_fib_${i}`, "SEQUENCE_PUZZLES", diff, `Predict next term (#${i + 1}): ${s.join(", ")}, ?`, nxt, numericWrongs(nxt), `${s[3]} + ${s[4]} = ${nxt}.`));
      } else if (i % 4 === 1) {
        const s = (i % 10) + 5, g = (i % 4) + 2, t1 = s, t2 = t1 + g, t3 = t2 + g * 2, t4 = t3 + g * 3, nxt = t4 + g * 4;
        list.push(buildMcq(`seq_step_${i}`, "SEQUENCE_PUZZLES", diff, `Growing gaps (#${i + 1}): ${t1}, ${t2}, ${t3}, ${t4}, ?`, nxt, numericWrongs(nxt), `+${g * 4} -> ${nxt}.`));
      } else if (i % 4 === 2) {
        const off = (i % 7) + 1, nxt = 125 + off;
        list.push(buildMcq(`seq_cube_${i}`, "SEQUENCE_PUZZLES", diff, `Cube series (#${i + 1}): ${[1, 8, 27, 64].map(x => x + off).join(", ")}, ?`, nxt, numericWrongs(nxt), `5^3 + ${off} = ${nxt}.`));
      } else {
        const init = (i % 5) + 3, r = 2 + (i % 2), terms = [init, init * r, init * r * r, init * r ** 3], nxt = init * r ** 4;
        list.push(buildMcq(`seq_geo_${i}`, "SEQUENCE_PUZZLES", diff, `Geometric (#${i + 1}): ${terms.join(", ")}, ?`, nxt, numericWrongs(nxt, [-r * 2, r * 2, 10]), `x${r} -> ${nxt}.`));
      }
    }
    return list;
  }

  function genOddOneOut() {
    const list = [];
    const primes = [[[11, 13, 17], 15, "15 = 3*5 (composite)"], [[23, 29, 31], 27, "27 = 3^3"], [[41, 43, 47], 49, "49 = 7^2"], [[59, 61, 67], 63, "63 = 7*9"]];
    const squares = [[[16, 25, 36], 48, "48 is not a square"], [[64, 81, 100], 110, "110 is not a square"], [[9, 144, 169], 150, "150 is not a square"], [[4, 225, 256], 240, "240 is not a square"]];
    const tech = [[["Stack", "Queue", "Linked List"], "Compiler", "Compiler is a tool; others are data structures"], [["Python", "Kotlin", "C++"], "Linux", "Linux is an OS kernel"], [["ggplot2", "Matplotlib", "Seaborn"], "Dijkstra", "Dijkstra is shortest-path"], [["RAM", "L1 Cache", "Register"], "HTTPS", "HTTPS is a protocol"]];
    for (let i = 0; i < 102; i++) {
      const diff = diffOf(i);
      if (i % 4 === 0) { const [n, o, r] = primes[i % primes.length]; list.push(buildMcq(`odd_prime_${i}`, "ODD_ONE_OUT", diff, `Odd non-prime in [${[...n, o].join(", ")}]:`, o, n, r)); }
      else if (i % 4 === 1) { const [n, o, r] = squares[i % squares.length]; list.push(buildMcq(`odd_sq_${i}`, "ODD_ONE_OUT", diff, `Non-square outlier in [${[...n, o].join(", ")}]:`, o, n, r)); }
      else if (i % 4 === 2) { const [g, o, r] = tech[i % tech.length]; list.push(buildMcq(`odd_tech_${i}`, "ODD_ONE_OUT", diff, `Concept outlier in [${[...g, o].join(", ")}]:`, o, g, r)); }
      else { const f = (i % 6) + 3, o = f * 4 + 1; list.push(buildMcq(`odd_mult_${i}`, "ODD_ONE_OUT", diff, `Not a multiple of ${f} in [${f * 2}, ${o}, ${f * 5}, ${f * 7}]:`, o, [f * 2, f * 5, f * 7], `${o} leaves remainder 1 mod ${f}.`)); }
    }
    return list;
  }

  function genCriticalThinking() {
    const scenarios = [
      ["A city sees ice-cream sales & drowning rise together and bans ice cream.", "Ignoring a confounding variable (summer heat drives both)", "Correlation does not imply causation."],
      ["A team surveys ONLY 5-star reviewers and claims zero bugs exist.", "Severe selection / survivorship bias in the sample", "Satisfied reviewers exclude affected users."],
      ["'Either DB or DNS is slow. DNS is 2ms (fast), so DB MUST be slow.'", "Yes — Disjunctive Syllogism (A or B, not A -> B)", "Valid deduction under premise."],
      ["Model hits 99% accuracy where 99% of users never buy.", "Accuracy paradox on severely imbalanced classes", "Always predicting negative hits 99%."],
      ["Startup boasts 'Revenue grew 100%' without mentioning $50 base.", "Missing absolute baseline hides trivial scale", "Tiny denominators inflate percentages."],
      ["Rule: 'Every senior engineer passed exam.' Rahul passed -> Rahul is senior?", "No — Converse fallacy (necessary, not sufficient)", "Others can pass too."],
      ["After launching Feature X Monday, CPU spiked 40%. Definitely Feature X?", "Only if traffic & cron jobs stayed controlled", "Confounders on Monday could drive load."],
      ["Ad claims '9/10 users loved B' from an internal 10-person employee poll.", "Tiny unrepresentative sample + confirmation bias", "N=10 non-blinded colleagues lacks validity."],
      ["5 happy-path unit tests pass, so zero bugs can exist?", "Tests show handled paths, not absence of edge-case defects", "Boundary & race conditions remain."]
    ];
    return Array.from({ length: 102 }, (_, i) => {
      const [s, a, e] = scenarios[i % scenarios.length];
      return buildMcq(`ct_case_${i}`, "CRITICAL_THINKING", diffOf(i), `${s}${i >= scenarios.length ? ` [Case #${i + 1}]` : ""} — Evaluate:`, a, ["Sample exceeds population", "Deterministically proves causation", "Adds Big-O overhead"], e);
    });
  }

  function genMathReasoning() {
    const list = [];
    for (let i = 0; i < 102; i++) {
      const diff = diffOf(i);
      if (i % 4 === 0) { const r = (i % 5) + 3, b = (i % 4) + 2; list.push(buildMcq(`mr_prob_${i}`, "MATHEMATICAL_REASONING", diff, `Pigeonhole (#${i + 1}): ${r} red, ${b} blue tokens. Blindfolded draws to GUARANTEE 2 same color?`, "3 draws", ["2 draws", `${r + 1} draws`, `${r + b} draws`], "With 2 colors, 3rd draw guarantees a match.")); }
      else if (i % 4 === 1) { const e = (i % 7) + 4, v = 1 << e; list.push(buildMcq(`mr_log_${i}`, "MATHEMATICAL_REASONING", diff, `Exact value of log2(${v})?`, e, numericWrongs(e, [-1, 1, 2]), `2^${e} = ${v}.`)); }
      else if (i % 4 === 2) { const n = (i % 6) + 5, c = n * (n - 1) / 2; list.push(buildMcq(`mr_comb_${i}`, "MATHEMATICAL_REASONING", diff, `Distinct 2-person pairs from ${n} students?`, `${c} pairs`, [`${n * n} pairs`, `${n * (n - 1)} pairs`, `${c + n} pairs`], `C(${n},2) = ${c}.`)); }
      else { const p = 20 + (i % 5) * 10, b = 200 + (i % 6) * 50, af = b + b * p / 100; list.push(buildMcq(`mr_pct_${i}`, "MATHEMATICAL_REASONING", diff, `Increase ${b} req/s by ${p}%:`, `${af} req/s`, [`${af + 25} req/s`, `${b + p} req/s`, `${af - 20} req/s`], `${b} * ${1 + p / 100} = ${af}.`)); }
    }
    return list;
  }

  function genVisualPuzzles() {
    const list = [];
    for (let i = 0; i < 102; i++) {
      const diff = diffOf(i);
      if (i % 4 === 0) {
        const n = (i % 5) + 3, e2 = 12 * (n - 2), f1 = 6 * (n - 2) * (n - 2);
        if (i % 2 === 0) list.push(buildMcq(`vis_cube2_${i}`, "VISUAL_PUZZLES", diff, `Painted ${n}x${n}x${n} cube sliced into unit cubes. Cubes painted on EXACTLY 2 faces?`, e2, numericWrongs(e2, [-4, 4, 8]), `12*(${n}-2) = ${e2}.`));
        else list.push(buildMcq(`vis_cube1_${i}`, "VISUAL_PUZZLES", diff, `Painted ${n}x${n}x${n} cube sliced. Cubes painted on ONLY 1 face?`, f1, numericWrongs(f1, [-6, 6, 12]), `6*(${n}-2)^2 = ${f1}.`));
      } else if (i % 4 === 1) {
        const cols = (i % 4) + 2; let sq = 0; for (let k = 1; k <= cols; k++) sq += k * k;
        list.push(buildMcq(`vis_sqgrid_${i}`, "VISUAL_PUZZLES", diff, `Count ALL squares (1x1, 2x2, ...) inside a ${cols}x${cols} grid:`, sq, [cols * cols, sq + cols, Math.max(1, sq - 1)], `Sum k^2 = ${sq}.`));
      } else if (i % 4 === 2) {
        const h = (i % 10) + 1, m = [15, 20, 30, 45][i % 4], tot = 720 - (h * 60 + m), mh = Math.floor(tot / 60) || 12, mm = tot % 60;
        const pad = n => String(n).padStart(2, "0"), ans = `${mh}:${pad(mm)}`;
        list.push(buildMcq(`vis_mirror_${i}`, "VISUAL_PUZZLES", diff, `Analog clock reads ${h}:${pad(m)}. Mirror reflection time?`, ans, [`${12 - h}:${pad(m)}`, `${h}:${pad(60 - m)}`, `${(mh % 12) + 1}:${pad(mm)}`], `12:00 - ${h}:${pad(m)} = ${ans}.`));
      } else {
        const s = (i % 6) + 5, d = s * (s - 3) / 2;
        list.push(buildMcq(`vis_poly_${i}`, "VISUAL_PUZZLES", diff, `Interior diagonals in a convex ${s}-sided polygon?`, d, numericWrongs(d, [-2, 3, 5]), `n*(n-3)/2 = ${d}.`));
      }
    }
    return list;
  }

  let bankCache = null;
  function getCategoryQuestions(catId) {
    if (!bankCache) {
      bankCache = {
        LOGIC_PUZZLES: genLogicPuzzles(),
        NUMBER_PUZZLES: genNumberPuzzles(),
        MATH_BRAIN_TEASERS: genMathTeasers(),
        PATTERN_RECOGNITION: genPatternRecognition(),
        RIDDLES: genRiddles(),
        MEMORY_CHALLENGES: genMemoryChallenges(),
        MISSING_NUMBER_PUZZLES: genMissingNumbers(),
        CODING_LOGIC_PUZZLES: genCodingLogic(),
        IQ_CHALLENGES: genIqChallenges(),
        DAILY_BRAIN_CHALLENGE: genDailyChallenge(),
        SEQUENCE_PUZZLES: genSequences(),
        ODD_ONE_OUT: genOddOneOut(),
        CRITICAL_THINKING: genCriticalThinking(),
        MATHEMATICAL_REASONING: genMathReasoning(),
        VISUAL_PUZZLES: genVisualPuzzles()
      };
    }
    return catId ? (bankCache[catId] || []) : bankCache;
  }

  // --- Interactive UI State ---
  const icons = ["{ }", "</>", "0/1", "R()", "AI", "C++", "DSA", "⚡"];
  let activeTab = "categories"; // categories | challenge | memory | memes
  let selectedCatId = "LOGIC_PUZZLES";
  let selectedDiff = "All";
  let challengeQs = [];
  let qIdx = 0;
  let picked = {};
  let answeredMap = {};
  let submitted = false;
  let sessionPoints = 0;
  let totalTimeSec = 150;
  let remainingSec = 150;
  let challengeTimer = null;
  let batchNum = 1;
  let cards = [], openIdx = [], moves = 0, binaryTarget = 13, focusLeft = 60, focusTimer = null;

  function diffMeta(d) {
    if (d === "Easy") return { label: "Easy", pts: 10, sec: 180 };
    if (d === "Hard") return { label: "Hard", pts: 25, sec: 120 };
    return { label: d || "Medium", pts: 15, sec: 150 };
  }

  function formatTimer(secs) {
    const s = Math.max(0, Number(secs) || 0);
    return `${String(Math.floor(s / 60)).padStart(2, "0")}:${String(s % 60).padStart(2, "0")}`;
  }

  function stopChallengeTimer() {
    if (challengeTimer) {
      clearInterval(challengeTimer);
      challengeTimer = null;
    }
  }

  function updateChallengeTimerDom() {
    const el = document.getElementById("mfChallengeTimer");
    if (!el) return;
    const low = remainingSec <= 20;
    el.textContent = `⏱ ${formatTimer(remainingSec)}`;
    el.style.background = low ? "#fef2f2" : "#eff6ff";
    el.style.color = low ? "#dc2626" : "#2563eb";
  }

  function startChallengeTimer() {
    stopChallengeTimer();
    challengeTimer = setInterval(() => {
      if (activeTab !== "challenge" || submitted) {
        stopChallengeTimer();
        return;
      }
      remainingSec = Math.max(0, remainingSec - 1);
      updateChallengeTimerDom();
      if (remainingSec <= 0) {
        finishChallenge();
      }
    }, 1000);
  }

  function finishChallenge() {
    if (submitted) return;
    stopChallengeTimer();
    submitted = true;
    let score = 0;
    challengeQs.forEach(q => { if (picked[q.id] === q.correctIndex) score++; });
    const pct = challengeQs.length ? Math.round((score / challengeQs.length) * 100) : 0;
    const speedBonus = pct >= 60 && remainingSec > 20 ? 15 : 0;
    const dailyBonus = selectedCatId === "DAILY_BRAIN_CHALLENGE" ? 25 : 0;
    const totalPts = sessionPoints + speedBonus + dailyBonus;
    if (typeof appState !== "undefined") {
      appState.quizScore += totalPts;
      if (typeof recordActivity === "function") recordActivity(`Mind Fresh (${selectedCatId}): ${score}/${challengeQs.length} (+${totalPts} pts)`);
    }
    render();
  }

  function resetMemory() {
    cards = [...icons, ...icons].sort(() => Math.random() - 0.5).map((sym, i) => ({ id: i, sym, open: false, matched: false }));
    openIdx = []; moves = 0;
  }

  function getModuleMeta() {
    if (activeTab === "riddles") {
      return { title: "Coding Riddles Arena", sub: "238+ Interactive Coding Challenges • 6 Categories • 5 Tiers" };
    }
    if (activeTab === "memory") {
      return { title: "Picture Memory Game", sub: "76 Unique Picture Cards • 7 Categories • 4 Difficulties" };
    }
    if (activeTab === "missingwords") {
      return { title: "Find the Missing Words", sub: "Interactive Word Search • 52 Levels" };
    }
    if (activeTab === "memes") {
      return { title: "Dev Memes", sub: "Just for Fun • 32 Funny Programming Pictures" };
    }
    if (activeTab === "challenge") {
      const cat = CATEGORIES.find(c => c.id === selectedCatId) || CATEGORIES[0];
      return { title: cat.title, sub: cat.subtitle };
    }
    return { title: "Mind Fresh Zone", sub: "15 Categories • 1,530+ Puzzles & Games" };
  }

  function syncParentHeaderAndHash(pushHistory) {
    const meta = getModuleMeta();
    const titleEl = document.getElementById("topBarTitle");
    const subEl = document.getElementById("topBarSubtitle");
    if (typeof appState === "undefined" || appState.currentPage === "mind-fresh") {
      if (titleEl) titleEl.textContent = meta.title;
      if (subEl) subEl.textContent = meta.sub;
    }
    if (typeof window !== "undefined") {
      if (pushHistory && typeof window.syncPBrainUrlHashPush === "function") {
        window.syncPBrainUrlHashPush();
      } else if (typeof window.syncPBrainUrlHash === "function") {
        window.syncPBrainUrlHash();
      }
    }
  }

  function scrollViewportTop() {
    const vp = document.getElementById("mainViewport");
    if (vp) vp.scrollTop = 0;
  }

  function render() {
    const bank = getCategoryQuestions();
    const isHub = activeTab === "categories";
    const dashHeader = document.getElementById("mfDashboardHeader");
    const modBar = document.getElementById("mfModuleBar");
    const meta = getModuleMeta();

    // Hide the 15-category dashboard header completely whenever an individual module is active
    if (dashHeader) dashHeader.style.display = isHub ? "block" : "none";
    const topTitleEl = document.getElementById("topBarTitle");
    const topSubEl = document.getElementById("topBarSubtitle");
    if (typeof appState === "undefined" || appState.currentPage === "mind-fresh") {
      if (topTitleEl) topTitleEl.textContent = meta.title;
      if (topSubEl) topSubEl.textContent = meta.sub;
    }
    if (modBar) {
      if (isHub) {
        modBar.style.display = "none";
        modBar.innerHTML = "";
      } else {
        modBar.style.display = "flex";
        modBar.innerHTML = `
          <button type="button" class="mf-mod-back-btn" onclick="PBrainMindFresh.openHub(true)" aria-label="Back to Mind Fresh Hub">← Mind Fresh</button>
          <div class="mf-mod-titles">
            <div class="mf-mod-title">${escapeHtml(meta.title)}</div>
            <div class="mf-mod-sub">${escapeHtml(meta.sub)}</div>
          </div>
          ${activeTab === "challenge" ? `<span class="diff-badge">${escapeHtml(selectedDiff)}</span>` : ""}
        `;
      }
    }

    const tabsEl = document.getElementById("mfTabChips");
    if (tabsEl && isHub) {
      tabsEl.innerHTML = [
        { id: "categories", label: "All 15 Categories" },
        { id: "riddles", label: "Coding Riddles Arena" },
        { id: "memory", label: "Picture Memory Game" },
        { id: "missingwords", label: "Find the Missing Words" },
        { id: "memes", label: "Dev Memes" }
      ].map(t => `<button class="chip ${activeTab === t.id ? "active" : ""}" onclick="PBrainMindFresh.setTab('${t.id}')" type="button">${t.label}</button>`).join("");
    }

    // Show STRICTLY the single active module panel — hide every sibling panel
    ["categories", "riddles", "missingwords", "challenge", "memory", "memes"].forEach(id => {
      const el = document.getElementById(`mf-panel-${id}`);
      if (el) el.style.display = activeTab === id ? "block" : "none";
    });

    // Render ONLY the active module to prevent cross-module content or DOM leakage
    if (activeTab === "categories") {
      const catHost = document.getElementById("mf-panel-categories");
      if (catHost) {
        catHost.innerHTML = `
          <div class="mf-hub-launchers" style="margin-bottom:14px;">
            <button class="mf-launcher-card" style="--lc:#4338ca;" onclick="PBrainMindFresh.setTab('memory')" type="button">
              <span class="mf-launcher-icon">🎮</span>
              <div><strong>Picture Memory Game</strong><span>76 cards • 7 themes • 4 levels</span></div>
            </button>
            <button class="mf-launcher-card" style="--lc:#0891b2;" onclick="PBrainMindFresh.setTab('riddles')" type="button">
              <span class="mf-launcher-icon">⚡</span>
              <div><strong>Coding Riddles Arena</strong><span>238+ challenges • 3D arena</span></div>
            </button>
            <button class="mf-launcher-card" style="--lc:#059669;" onclick="PBrainMindFresh.setTab('missingwords')" type="button">
              <span class="mf-launcher-icon">🔍</span>
              <div><strong>Find the Missing Words</strong><span>52 word-grid levels</span></div>
            </button>
            <button class="mf-launcher-card" style="--lc:#7c3aed;" onclick="PBrainMindFresh.setTab('memes')" type="button">
              <span class="mf-launcher-icon">😄</span>
              <div><strong>Dev Memes Gallery</strong><span>32 funny coding memes</span></div>
            </button>
          </div>
          <div class="card" style="margin-bottom:12px;">
            <div class="section-head">
              <div><div class="section-title">15 Mind Fresh Brain Categories</div><div class="section-sub">Tap any category to open its dedicated challenge screen</div></div>
              <div class="chip-row">${["All", "Easy", "Medium", "Hard"].map(d => `<button class="chip ${selectedDiff === d ? "active" : ""}" onclick="PBrainMindFresh.setDiff('${d}')" type="button">${d}</button>`).join("")}</div>
            </div>
            <div class="grid-3">${CATEGORIES.map(c => {
              const count = (bank[c.id] || []).length;
              return `<button class="quick-tile" onclick="PBrainMindFresh.startCategory('${c.id}')" type="button">
                <span class="tile-badge" style="background:${c.accent}18;color:${c.accent};">${count}</span>
                <span class="tile-title">${escapeHtml(c.title)}</span>
                <span class="tile-sub">${escapeHtml(c.subtitle)}</span>
              </button>`;
            }).join("")}</div>
          </div>
        `;
      }
    } else if (activeTab === "riddles") {
      if (typeof PBrainRiddlesArena !== "undefined" && PBrainRiddlesArena.render) {
        PBrainRiddlesArena.render("mf-panel-riddles");
      }
    } else if (activeTab === "missingwords") {
      if (typeof PBrainMissingWords !== "undefined") {
        PBrainMissingWords.render();
      }
    } else if (activeTab === "challenge") {
      const chHost = document.getElementById("mf-panel-challenge");
      if (chHost) {
        if (!challengeQs.length) challengeQs = (bank[selectedCatId] || []).slice(0, 10);
        const cat = CATEGORIES.find(c => c.id === selectedCatId) || CATEGORIES[0];
        const dm = diffMeta(selectedDiff);
        const memoryGameLink = selectedCatId === "MEMORY_CHALLENGES"
          ? `<div class="sample-box" style="display:flex;justify-content:space-between;align-items:center;gap:10px;flex-wrap:wrap;margin-bottom:10px;">
              <span style="font-size:0.82rem;font-weight:700;">Want to play the 3D Picture Memory Card Game?</span>
              <button class="btn btn-primary btn-sm" onclick="PBrainMindFresh.setTab('memory')" type="button">Open Picture Memory →</button>
            </div>`
          : "";
        if (!submitted) {
          const q = challengeQs[qIdx];
          const isAnswered = !!answeredMap[q.id];
          const pickedOi = picked[q.id];
          const isRight = isAnswered && pickedOi === q.correctIndex;
          const lowTime = remainingSec <= 20;
          chHost.innerHTML = `${memoryGameLink}<div class="card">
            <div class="section-head" style="gap:8px;flex-wrap:wrap;">
              <div>
                <div class="section-title">${escapeHtml(cat.title)} — Q${qIdx + 1}/${challengeQs.length}</div>
                <div class="section-sub">${escapeHtml(q.difficulty)} • Batch #${batchNum}</div>
              </div>
              <div style="display:flex;align-items:center;gap:8px;flex-wrap:wrap;">
                <span id="mfChallengeTimer" style="display:inline-flex;align-items:center;padding:5px 10px;border-radius:10px;font-weight:800;font-size:0.82rem;background:${lowTime ? "#fef2f2" : "#eff6ff"};color:${lowTime ? "#dc2626" : "#2563eb"};">⏱ ${formatTimer(remainingSec)}</span>
                <span style="display:inline-flex;align-items:center;padding:5px 10px;border-radius:10px;font-weight:800;font-size:0.82rem;background:#ecfdf5;color:#059669;">+${sessionPoints} pts</span>
              </div>
            </div>
            <div class="chip-row" style="margin-bottom:8px;">${["All", "Easy", "Medium", "Hard"].map(d => {
              const info = diffMeta(d);
              return `<button class="chip ${selectedDiff === d ? "active" : ""}" onclick="PBrainMindFresh.setDiff('${d}');PBrainMindFresh.startCategory('${cat.id}', false)" type="button">${d}${d === "All" ? "" : ` (${info.sec}s • +${info.pts})`}</button>`;
            }).join("")}</div>
            <div class="progress-track"><div class="progress-fill" style="width:${Math.round(((qIdx + 1) / challengeQs.length) * 100)}%;background:${cat.accent};"></div></div>
            <div style="font-weight:700;font-size:0.95rem;line-height:1.45;margin:10px 0;">${escapeHtml(q.prompt)}</div>
            <div style="display:flex;flex-direction:column;gap:8px;">${q.options.map((o, oi) => {
              const isSelected = pickedOi === oi;
              const isCorrectOpt = oi === q.correctIndex;
              let optStyle = "justify-content:flex-start;text-align:left;";
              let cls = "btn btn-outline";
              if (isAnswered) {
                if (isCorrectOpt) {
                  optStyle += "background:#ecfdf5;border-color:#059669;color:#065f46;font-weight:700;";
                } else if (isSelected && !isCorrectOpt) {
                  optStyle += "background:#fef2f2;border-color:#dc2626;color:#991b1b;font-weight:700;";
                }
              } else if (isSelected) {
                cls = "btn btn-indigo";
              }
              const mark = isAnswered ? (isCorrectOpt ? " ✓" : (isSelected ? " ✕" : "")) : "";
              return `<button class="${cls}" style="${optStyle}" onclick="PBrainMindFresh.pick(${oi})" type="button" ${isAnswered ? "disabled" : ""}>${String.fromCharCode(65 + oi)}. ${escapeHtml(o)}${mark}</button>`;
            }).join("")}</div>
            ${isAnswered ? `<div class="sample-box" style="margin-top:10px;border-left:4px solid ${isRight ? "#059669" : "#dc2626"};background:${isRight ? "#ecfdf5" : "#fef2f2"};">
              <div style="font-weight:800;font-size:0.84rem;color:${isRight ? "#065f46" : "#991b1b"};">${isRight ? `Correct! +${dm.pts} Points` : `Incorrect — Correct answer: ${escapeHtml(q.options[q.correctIndex])}`}</div>
              <div style="font-size:0.8rem;margin-top:4px;">${escapeHtml(q.explanation)}</div>
            </div>` : ""}
            <div style="display:flex;justify-content:space-between;gap:8px;flex-wrap:wrap;margin-top:12px;">
              <button class="btn btn-outline" onclick="PBrainMindFresh.finishChallenge()" type="button">End</button>
              <div style="display:flex;gap:8px;">
                ${qIdx > 0 ? `<button class="btn btn-outline" onclick="PBrainMindFresh.prevQ()" type="button">← Prev</button>` : ""}
                ${!isAnswered
                  ? `<button class="btn btn-primary" onclick="PBrainMindFresh.submitAnswer()" type="button" ${pickedOi == null ? "disabled" : ""}>Submit Answer</button>`
                  : `<button class="btn btn-primary" onclick="PBrainMindFresh.nextQ()" type="button">${qIdx === challengeQs.length - 1 ? "View Score & Rewards" : "Next Puzzle →"}</button>`}
              </div>
            </div>
          </div>`;
        } else {
          let score = 0;
          challengeQs.forEach(q => { if (picked[q.id] === q.correctIndex) score++; });
          const pct = challengeQs.length ? Math.round((score / challengeQs.length) * 100) : 0;
          const timeUsed = Math.max(0, totalTimeSec - remainingSec);
          const speedBonus = pct >= 60 && remainingSec > 20 ? 15 : 0;
          const dailyBonus = selectedCatId === "DAILY_BRAIN_CHALLENGE" ? 25 : 0;
          const totalPts = sessionPoints + speedBonus + dailyBonus;
          chHost.innerHTML = `${memoryGameLink}<div class="card">
            <div class="section-head">
              <div>
                <div class="section-title">${escapeHtml(cat.title)} Complete! ${pct}% (${score}/${challengeQs.length})</div>
                <div class="section-sub">Reward: +${totalPts} Brain Points • Time: ${timeUsed}s${speedBonus ? " (includes +15 speed bonus)" : ""}${dailyBonus ? " (includes +25 daily bonus)" : ""}</div>
              </div>
              <div style="display:flex;gap:8px;flex-wrap:wrap;">
                <button class="btn btn-outline" onclick="PBrainMindFresh.openHub(true)" type="button">← Mind Fresh Hub</button>
                <button class="btn btn-primary" onclick="PBrainMindFresh.startCategory('${cat.id}', false)" type="button">Next Batch</button>
              </div>
            </div>
            ${challengeQs.map((q, idx) => {
              const ok = picked[q.id] === q.correctIndex;
              return `<div class="sample-box" style="border-left:4px solid ${ok ? "#059669" : "#e11d48"};">
                <div style="font-weight:700;font-size:0.84rem;">${idx + 1}. ${escapeHtml(q.prompt)}</div>
                <div class="section-sub" style="margin:4px 0;">Picked: <strong>${picked[q.id] != null ? escapeHtml(q.options[picked[q.id]]) : "Skipped"}</strong> | Correct: <strong>${escapeHtml(q.options[q.correctIndex])}</strong></div>
                <div style="font-size:0.78rem;">${escapeHtml(q.explanation)}</div>
              </div>`;
            }).join("")}
          </div>`;
        }
      }
    } else if (activeTab === "memory") {
      if (typeof PBrainMemory !== "undefined" && PBrainMemory.render && document.getElementById("mfMemoryHost")) {
        PBrainMemory.render("mfMemoryHost");
      } else {
        if (!cards.length) resetMemory();
        const mv = document.getElementById("mfMovesBadge");
        if (mv) mv.textContent = `Moves: ${moves}`;
        const mg = document.getElementById("mfMemoryGrid");
        if (mg) {
          mg.innerHTML = cards.map((c, idx) =>
            `<button class="memory-tile ${c.matched ? "matched" : c.open ? "open" : ""}" onclick="PBrainMindFresh.flip(${idx})" type="button">${(c.open || c.matched) ? escapeHtml(c.sym) : "?"}</button>`
          ).join("");
        }
      }
      const bp = document.getElementById("mfBinaryPrompt");
      if (bp) bp.textContent = `Convert Decimal ${binaryTarget} to Binary:`;
      const fb = document.getElementById("mfFocusBadge");
      if (fb) fb.textContent = `${focusLeft}s`;
    } else if (activeTab === "memes") {
      const memesEl = document.getElementById("mfMemesList");
      if (memesEl) {
        if (typeof PBrainDevMemes !== "undefined" && PBrainDevMemes.render) {
          PBrainDevMemes.render("mfMemesList");
        } else {
          const memes = (typeof MIND_FRESH_DATA !== "undefined" && MIND_FRESH_DATA.memes) || [
            { title: "Works on My Machine™", setup: "QA: \"The app crashes immediately on launch!\"", punchline: "Dev: \"Weird, it runs cleanly on localhost with 14 environment variables I forgot to document.\"", tag: "Deployment" },
            { title: "Semicolon Hide & Seek", setup: "Spent 3 hours debugging a compiler error in C++.", punchline: "Turns out line 42 was missing a single `;` that broke line 118.", tag: "C / C++" },
            { title: "Documentation Paradox", setup: "Me 6 months ago: \"This code is so clean it doesn't even need comments!\"", punchline: "Me today: \"Who wrote this ancient dark magic and how does it work?!\"", tag: "Clean Code" },
            { title: "CSS Centering", setup: "Backend Logic: 20 minutes.\nDatabase Indexing: 15 minutes.", punchline: "Centering a `<div>` vertically and horizontally: 2 hours and 11 StackOverflow tabs.", tag: "HTML & CSS" }
          ];
          memesEl.innerHTML = memes.map(m =>
            `<div class="card"><div class="section-head"><div style="font-weight:800;font-size:0.9rem;">${escapeHtml(m.title)}</div><span class="diff-badge">${escapeHtml(m.tag)}</span></div>
            <p style="font-size:0.8rem;color:var(--text-secondary);white-space:pre-line;">${escapeHtml(m.setup)}</p>
            <div class="sample-box" style="font-weight:700;font-size:0.82rem;">${escapeHtml(m.punchline)}</div></div>`
          ).join("");
        }
      }
    }
  }

  return {
    CATEGORIES,
    getCategoryQuestions,
    getModuleMeta,
    getState() {
      return { activeTab, selectedCatId, selectedDiff, isChallengeActive: activeTab === "challenge" };
    },
    render,
    openHub(pushHistory = true) {
      stopChallengeTimer();
      activeTab = "categories";
      render();
      scrollViewportTop();
      syncParentHeaderAndHash(pushHistory);
    },
    setTab(t, pushHistory = true) {
      const allowed = ["categories", "riddles", "missingwords", "challenge", "memory", "memes"];
      if (t !== "challenge") stopChallengeTimer();
      activeTab = allowed.includes(t) ? t : "categories";
      render();
      scrollViewportTop();
      syncParentHeaderAndHash(pushHistory);
    },
    setDiff(d) { selectedDiff = d; render(); },
    startCategory(catId, pushHistory = true) {
      const validCat = CATEGORIES.find(c => c.id === catId);
      if (!validCat) {
        stopChallengeTimer();
        activeTab = "categories";
        render();
        syncParentHeaderAndHash(pushHistory);
        return;
      }
      if (catId === "RIDDLES" && typeof PBrainRiddlesArena !== "undefined" && PBrainRiddlesArena.render && document.getElementById("mf-panel-riddles")) {
        stopChallengeTimer();
        activeTab = "riddles";
        render();
        scrollViewportTop();
        syncParentHeaderAndHash(pushHistory);
        return;
      }
      if (selectedCatId === catId && activeTab === "challenge" && submitted) batchNum += 1;
      else batchNum = 1;
      selectedCatId = catId;
      const pool = getCategoryQuestions(catId).filter(q => selectedDiff === "All" || q.difficulty === selectedDiff);
      challengeQs = shuffleDeterministic(pool.length ? pool : getCategoryQuestions(catId), `${catId}_${Date.now()}`).slice(0, 10);
      const dm = diffMeta(selectedDiff);
      qIdx = 0; picked = {}; answeredMap = {}; submitted = false;
      sessionPoints = 0; totalTimeSec = dm.sec; remainingSec = dm.sec;
      activeTab = "challenge";
      render();
      startChallengeTimer();
      scrollViewportTop();
      syncParentHeaderAndHash(pushHistory);
    },
    pick(oi) {
      const q = challengeQs[qIdx];
      if (!q || answeredMap[q.id]) return;
      picked[q.id] = oi;
      render();
    },
    submitAnswer() {
      const q = challengeQs[qIdx];
      if (!q || answeredMap[q.id] || picked[q.id] == null) return;
      answeredMap[q.id] = true;
      if (picked[q.id] === q.correctIndex) {
        sessionPoints += diffMeta(selectedDiff).pts;
      }
      render();
    },
    prevQ() { qIdx = Math.max(0, qIdx - 1); render(); },
    nextQ() {
      if (qIdx < challengeQs.length - 1) { qIdx++; render(); return; }
      finishChallenge();
    },
    finishChallenge,
    stopChallengeTimer,
    resetMemory() {
      if (typeof PBrainMemory !== "undefined" && PBrainMemory.newGame) {
        PBrainMemory.newGame();
      } else {
        resetMemory();
        render();
      }
    },
    flip(idx) {
      if (openIdx.length >= 2 || cards[idx].open || cards[idx].matched) return;
      cards[idx].open = true; openIdx.push(idx); render();
      if (openIdx.length === 2) {
        moves++;
        const [a, b] = openIdx;
        if (cards[a].sym === cards[b].sym) {
          cards[a].matched = cards[b].matched = true; openIdx = [];
          if (cards.every(c => c.matched) && typeof recordActivity === "function") recordActivity(`Cleared Memory Grid in ${moves} moves`);
          render();
        } else {
          setTimeout(() => { cards[a].open = cards[b].open = false; openIdx = []; render(); }, 500);
        }
      }
    },
    checkBinary() {
      const val = document.getElementById("mfBinaryInput").value.trim();
      const msg = document.getElementById("mfBinaryMsg");
      if (val === binaryTarget.toString(2)) {
        msg.style.color = "#059669"; msg.textContent = `✓ Exact! ${binaryTarget} = ${val}₂`;
        if (typeof recordActivity === "function") recordActivity(`Binary Blitz: ${binaryTarget} = ${val}`);
        setTimeout(() => { binaryTarget = Math.floor(Math.random() * 63) + 1; document.getElementById("mfBinaryInput").value = ""; render(); }, 650);
      } else {
        msg.style.color = "#d97706"; msg.textContent = `Hint: ${binaryTarget} takes ${binaryTarget.toString(2).length} binary digits.`;
      }
    },
    toggleFocusTimer() {
      if (focusTimer) { clearInterval(focusTimer); focusTimer = null; document.getElementById("mfFocusBtn").textContent = "Resume 60s Reset"; return; }
      document.getElementById("mfFocusBtn").textContent = "Pause Timer";
      focusTimer = setInterval(() => {
        focusLeft--;
        if (focusLeft <= 0) { clearInterval(focusTimer); focusTimer = null; focusLeft = 60; document.getElementById("mfFocusBtn").textContent = "Start 60s Reset"; if (typeof recordActivity === "function") recordActivity("Completed Mind Fresh 60s focus timer"); }
        render();
      }, 1000);
    }
  };
})();

if (typeof module !== "undefined" && module.exports) {
  module.exports = PBrainMindFresh;
}
